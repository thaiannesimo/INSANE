/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */

package br.ufmg.dees.insane.commons.controller.composers;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.draw.FaceDraw;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.view.jogl.ViewState;
import br.ufmg.dees.insane.commons.visualizable.FaceVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Group;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Loop;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.L3Curve;
import br.ufmg.dees.insane.util.geometry.L4Curve;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import com.jogamp.opengl.GL;
import com.jogamp.opengl.GL2;
import com.jogamp.opengl.GLAutoDrawable;
import com.jogamp.opengl.glu.GLU;
import com.jogamp.opengl.glu.GLUtessellator;
import com.jogamp.opengl.glu.GLUtessellatorCallback;
import com.jogamp.opengl.util.gl2.GLUT;

import java.awt.Point;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;

/**
 * This class composes a face.
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 17 October 2008
 */
public class FacesComposer implements Composable {

  private HalfEdgeDataStructure dataStructure;
  private IView view;
  private Controller controller;
  private FaceVisualizable faceVisualizable;
  private ArrayList<FaceDraw> facesDrawList;
  private ArrayList<FaceDraw> holesList;
  private LinkedList<Face> facesList;
  private LinkedList<Loop> loopList;
  private GLUT glut = new GLUT();
  private GLU glu;
  private int startList;
  public static final String FACES_COMPOSER = "FACES_COMPOSER";
  private HashMap<String, boolean[]> isHoleCirc = new HashMap<String, boolean[]>();

  /**
   * @param view the view
   * @param dataStructure the data structure
   */
  public FacesComposer(IView view, HalfEdgeDataStructure dataStructure) {
    this.view = view;
    this.faceVisualizable = ((ViewState) view.getViewState()).getFaceVisualizable();
    this.controller = (Controller) ((IView) this.view).getController();
    this.dataStructure = dataStructure;
  }

  /** {@inheritDoc} */
  public void compose() {
    if (dataStructure.getVerticesList().size() != 1) {
      facesDrawList = new ArrayList<FaceDraw>();
      holesList = new ArrayList<FaceDraw>();
      facesList = dataStructure.getFacesList();
      loopList = new LinkedList<Loop>();
      LinkedList<Vertex> vList;

      for (int i = 0; i < facesList.size(); i++) {
        if (!faceVisualizable.getInvisibleList().contains(facesList.get(i))) {
          vList = new LinkedList<Vertex>();
          loopList = (LinkedList<Loop>) facesList.get(i).getLoopList();

          // the main faces
          LinkedList<HalfEdge> heList = (LinkedList<HalfEdge>) loopList.get(0).getHalfEdgeList();
          makeVerticesList(vList, heList);
          FaceDraw fD = new FaceDraw(vList, this.view, facesList.get(i));
          facesDrawList.add(fD);

          Vertex v1 = vList.get(0);
          Vertex v2 = vList.get(1);
          Vertex v3 = vList.get(vList.size() - 1);
          double[] normal = ComputationalGeometry.crossProductSpaceNormalized(v1, v2, v3);
          fD.setNormal(normal);

        } // end of "if Invisible"
      } // end of "for i"

      for (int i = 0; i < facesList.size(); i++) {
        String id = facesList.get(i).getId();
        if (!faceVisualizable.getInvisibleList().contains(facesList.get(i))) {
          // vList = new LinkedList<Vertex>();
          LinkedList<HalfEdge> heList;
          loopList = (LinkedList<Loop>) facesList.get(i).getLoopList();

          // the holes
          boolean[] a = new boolean[loopList.size()];
          for (int ii = 1; ii < loopList.size(); ii++) {
            vList = new LinkedList<Vertex>();
            heList = (LinkedList<HalfEdge>) loopList.get(ii).getHalfEdgeList();
            if (((LinkedList<HalfEdge>) loopList.get(ii).getHalfEdgeList()).get(0).getEdge()
                .getShapeCurve() instanceof Circle) {
              a[ii - 1] = true;
            } else {
              a[ii - 1] = false;
            }
            makeVerticesList(vList, heList);
            FaceDraw hD = new FaceDraw(vList, this.view, facesList.get(i));
            holesList.add(hD);
          } // end of "for ii"
          isHoleCirc.put(id, a);
        } // end of "if "Invisible"
      } // end of "for i"
    } // end of "if"
  }

  /** {@inheritDoc} */
  public void display(GLAutoDrawable dr) {
    if (this.faceVisualizable.getRequiredTesselator()) {
      facesDrawT(dr);
    } else {
      facesDraw(dr);
    }
  }

  /**
   * The method draws the faces.
   * 
   * @param drawable the jogl drawable.
   */
  public void facesDrawT(GLAutoDrawable drawable) {
    if (!(this.view.getViewState().isInAction())) {
      GL2 gl = drawable.getGL().getGL2();

      glu = new GLU();
      TessellCallBack tessCallback = new TessellCallBack(gl, glu);
      startList = gl.glGenLists(facesDrawList.size());
      GLUtessellator tobj = GLU.gluNewTess();
      Face f;

      gl.glEnable(GL.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(1f, 1f);

      for (int i = 0; i < facesDrawList.size(); i++) {
        FaceDraw fD = facesDrawList.get(i);
        f = (Face) fD.getRepresents();

        if (controller.getSelectedFacesList().contains(f)) {
          fD.setSelected(true);
          fD.setColor(view.getViewState().getSelectionVisualizable().getFaceSelectedColor());
        } else {
          fD.setColor(faceVisualizable.getColor());
        }

        gl.glColor3d(255, 255, 255);

        LinkedList<Vertex> faceVList = fD.getVerticesList();
        LinkedList<double[]> coordsList = new LinkedList<double[]>();
        for (int j = 0; j < faceVList.size(); j++) {
          coordsList.add(faceVList.get(j).getCoords().getCoords());
        }

        GLU.gluTessCallback(tobj, GLU.GLU_TESS_VERTEX, tessCallback); // glVertex3dv);
        GLU.gluTessCallback(tobj, GLU.GLU_TESS_BEGIN, tessCallback); // beginCallback);
        GLU.gluTessCallback(tobj, GLU.GLU_TESS_END, tessCallback); // endCallback);
        GLU.gluTessCallback(tobj, GLU.GLU_TESS_ERROR, tessCallback); // errorCallback);
        // glu.gluTessCallback(tobj, GLU.GLU_TESS_COMBINE, tessCallback); //
        // combineCallback);

        GLU.gluTessProperty(tobj, GLU.GLU_TESS_WINDING_RULE, GLU.GLU_TESS_WINDING_NONZERO);

        gl.glNewList(startList + i, GL2.GL_COMPILE);
        gl.glShadeModel(GL2.GL_FLAT);

        // start the face
        GLU.gluTessBeginPolygon(tobj, null);

        // draw the outer contour
        GLU.gluTessBeginContour(tobj);
        for (int a = 0; a < coordsList.size(); a++) {
          GLU.gluTessVertex(tobj, coordsList.get(a), 0, coordsList.get(a));
        }
        GLU.gluTessEndContour(tobj);

        // the holes
        int counter = 0;
        for (int z = 0; z < holesList.size(); z++) {
          // verify if hole belongs to this face
          if (((Face) holesList.get(z).getRepresents()).getId().trim() == f.getId().trim()) {

            FaceDraw hD = holesList.get(z);
            // LinkedList<Vertex> holeVList =
            // dataStructure.getVerticesFace(f);
            LinkedList<Vertex> holeVList = hD.getVerticesList();
            LinkedList<double[]> holeCoordsList = new LinkedList<double[]>();

            if (isHoleCirc.get(f.getId())[counter]) {
              for (int j = (holeVList.size() - 1); j > 0; j--) {
                holeCoordsList.add(holeVList.get(j).getCoords().getCoords());
              }
            } else {
              for (int j = 0; j < holeVList.size(); j++) {
                holeCoordsList.add(holeVList.get(j).getCoords().getCoords());
              }
            }

            // draw the hole
            GLU.gluTessBeginContour(tobj);
            for (int w = 0; w < holeCoordsList.size(); w++) {
              GLU.gluTessVertex(tobj, holeCoordsList.get(w), 0, holeCoordsList.get(w));
            }
            GLU.gluTessEndContour(tobj);
            counter++;
          }
        }

        // finish the face
        GLU.gluTessEndPolygon(tobj); // AQUI
        gl.glEndList();
        GLU.gluDeleteTess(tobj);

        gl.glEnable(GL2.GL_LIGHT0); // Enable Default Light
        gl.glEnable(GL2.GL_LIGHTING); // Enable Lighting
        gl.glEnable(GL2.GL_COLOR_MATERIAL);

        float[] colorsB = new float[3];
        if (!faceVisualizable.isOpaqueColors()) {
          gl.glNormal3d(0, 0, 1);
          fD.getColor().getRGBColorComponents(colorsB);

          gl.glColor4f(colorsB[0], colorsB[1], colorsB[2], faceVisualizable.getIntensity());
          gl.glCallList(startList + i);
        } else {

          gl.glNormal3d(0, 0, 1);
          fD.getColor().getRGBColorComponents(colorsB);

          gl.glColor3f(colorsB[0], colorsB[1], colorsB[2]);
          gl.glCallList(startList + i);

        }

        gl.glDisable(GL2.GL_LIGHT0); // Disable Default Light
        gl.glDisable(GL2.GL_LIGHTING); // Disable Lighting
        gl.glDisable(GL2.GL_COLOR_MATERIAL);

        gl.glDisable(GL2.GL_POLYGON_OFFSET_FILL);

        gl.glFlush();

        // drawing the faces labels
        if (this.getVisualizable().isLabelOn()) {

          // getting delta value
          IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
          Point auxView = this.view.getDrawingArea().getViewUnity(aux);
          Point auxView2 = new Point(auxView.x + 10, auxView.y + 10);
          IPoint3d aux2 = new IPoint3d(this.view.getDrawingArea().getWorldUnity(auxView2));
          double delta = aux2.distance(aux) * 2;

          this.getVisualizable().setLabelColor(faceVisualizable.getColor());

          HalfEdge edge = f.getLoopList().get(0).getHalfEdgeList().get(0);
          Curve curve = edge.getEdge().getShapeCurve();

          double[] center = center(f);
          gl.glColor3i(255, 255, 255);

          if (curve instanceof Circle) {
            gl.glRasterPos3f((float) ((((Circle) curve).getCenter().getX() + ((Circle) curve).getRadius() + delta / 4)),
                (float) ((((Circle) curve).getCenter().getY() + ((Circle) curve).getRadius() + delta / 4)),
                (float) ((((Circle) curve).getCenter().getZ())));
            glut.glutBitmapString(faceVisualizable.getFontOpenGL(), f.getId());
          } else if (curve instanceof Arc) {
            int pos = Math.abs(((Arc) curve).getAuxiliarPoints().length / 2);
            gl.glRasterPos3f((float) ((((Arc) curve).getAuxiliarPoints()[pos]).getX() + delta),
                (float) ((((Arc) curve).getAuxiliarPoints()[pos]).getY() + delta),
                (float) (((Arc) curve).getAuxiliarPoints()[pos]).getZ());
            glut.glutBitmapString(faceVisualizable.getFontOpenGL(), f.getId());
          } else if (curve instanceof QuadraticCurve) {
            curve.setNParts(100);
            int pos = Math.abs(((QuadraticCurve) curve).getDiscrete().length / 2);
            gl.glRasterPos3f((float) ((((QuadraticCurve) curve).getDiscrete()[pos]).getX() + delta),
                (float) ((((QuadraticCurve) curve).getDiscrete()[pos]).getY() + delta),
                (float) (((QuadraticCurve) curve).getDiscrete()[pos]).getZ());
            glut.glutBitmapString(faceVisualizable.getFontOpenGL(), f.getId());
          } else if (curve instanceof CubicCurve) {
            curve.setNParts(100);
            int pos = Math.abs(((CubicCurve) curve).getDiscrete().length / 2);
            gl.glRasterPos3f((float) ((((CubicCurve) curve).getDiscrete()[pos]).getX() + delta),
                (float) ((((CubicCurve) curve).getDiscrete()[pos]).getY() + delta),
                (float) (((CubicCurve) curve).getDiscrete()[pos]).getZ());
            glut.glutBitmapString(faceVisualizable.getFontOpenGL(), f.getId());
          } else if (curve instanceof L3Curve) {
            curve.setNParts(100);
            int pos = Math.abs(((L3Curve) curve).getDiscrete().length / 2);
            gl.glRasterPos3f((float) ((((L3Curve) curve).getDiscrete()[pos]).getX() + delta),
                (float) ((((L3Curve) curve).getDiscrete()[pos]).getY() + delta),
                (float) (((L3Curve) curve).getDiscrete()[pos]).getZ());
            glut.glutBitmapString(faceVisualizable.getFontOpenGL(), f.getId());
          } else if (curve instanceof L4Curve) {
            curve.setNParts(100);
            int pos = Math.abs(((L4Curve) curve).getDiscrete().length / 2);
            gl.glRasterPos3f((float) ((((L4Curve) curve).getDiscrete()[pos]).getX() + delta),
                (float) ((((L4Curve) curve).getDiscrete()[pos]).getY() + delta),
                (float) (((L4Curve) curve).getDiscrete()[pos]).getZ());
            glut.glutBitmapString(faceVisualizable.getFontOpenGL(), f.getId());
          } else if (curve instanceof Group) {
            curve.setNParts(100);
            int pos = Math.abs(((Group) curve).getDiscrete().length / 2);
            gl.glRasterPos3f((float) ((((Group) curve).getDiscrete()[pos]).getX() + delta),
                (float) ((((Group) curve).getDiscrete()[pos]).getY() + delta),
                (float) (((Group) curve).getDiscrete()[pos]).getZ());
            glut.glutBitmapString(faceVisualizable.getFontOpenGL(), f.getId());
          } else {
            // gl.glRasterPos3f((float) ((((edge.getVertex().getCoords().getX()
            // + delta)))),
            // (float) ((((edge.getVertex().getCoords().getY() + delta)))),
            // (float)
            // (((edge.getVertex().getCoords().getZ()))));
            gl.glRasterPos3f((float) center[0], (float) center[1], (float) center[2]);
            glut.glutBitmapString(faceVisualizable.getFontOpenGL(), f.getId());

          }
        }
      }
    }
  }

  /**
   * The method draws the faces.
   * 
   * @param drawable the jogl drawable.
   */
  public void facesDraw(GLAutoDrawable drawable) {
    if (!(this.view.getViewState().isInAction())) {
      GL2 gl = drawable.getGL().getGL2();

      gl.glEnable(GL2.GL_DEPTH_TEST);
      for (int k = 0; k < this.facesDrawList.size(); k++) {
        FaceDraw face = ((FaceDraw) this.facesDrawList.get(k));
        Face f = (Face) face.getRepresents();

        if (controller.getSelectedFacesList().contains(f)) {
          face.setColor(this.view.getViewState().getSelectionVisualizable().getFaceSelectedColor());
        } else {
          face.setColor(faceVisualizable.getColor());
        }

        gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
        gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
        gl.glPolygonOffset(0.6f, 0.6f);
        face.setIntensity(faceVisualizable.getIntensity());
        face.setBlend(faceVisualizable.isBlend());
        face.draw(gl);
        gl.glDisable(GL2.GL_POLYGON_OFFSET_FILL);

        // drawing the faces labels
        if (this.faceVisualizable.isLabelOn()) {
          double[] center = center(f);
          gl.glColor3i(255, 255, 255);
          gl.glRasterPos3f((float) center[0], (float) center[1], (float) center[2]);
          gl.glEnable(GL2.GL_DEPTH_TEST);
          glut.glutBitmapString(faceVisualizable.getFontOpenGL(), f.getId());
          gl.glDisable(GL2.GL_DEPTH_TEST);
        }
      }
      gl.glDisable(GL2.GL_DEPTH_TEST);
    }
  }

  /** {@inheritDoc} */
  public boolean contains(IPoint3d arg0) {
    // TODO Auto-generated method stub
    return false;
  }

  /** {@inheritDoc} */
  public String getLabel() {
    return FACES_COMPOSER;
  }

  /** {@inheritDoc} */
  public void select(Point p) {
    if (faceVisualizable.isSelectable()) {
      for (int i = 0; i < facesDrawList.size(); i++) {
        FaceDraw draw = facesDrawList.get(i);
        if (draw.contains(p) & !controller.getSelectedFacesList().contains((Face) draw.getRepresents())) {
          controller.getSelectedFacesList().add((Face) draw.getRepresents());
        } // end of "if (draw.contains(p))"
      } // end of "for i"

      for (int i = 0; i < holesList.size(); i++) {
        FaceDraw draw = holesList.get(i);
        if (draw.contains(p)) {
          controller.getSelectedFacesList().remove((Face) draw.getRepresents());
        } // end of "if (draw.contains(p))"
      } // end of "for i"
    } // end of "if"
  }

  /** {@inheritDoc} */
  public void select(IPoint3d p) {
    if (faceVisualizable.isSelectable()) {
      for (int i = 0; i < facesDrawList.size(); i++) {
        FaceDraw draw = facesDrawList.get(i);
        if (draw.contains(p) & !controller.getSelectedFacesList().contains((Face) draw.getRepresents())) {
          controller.getSelectedFacesList().add((Face) draw.getRepresents());
        } else if (draw.contains(p) & controller.getSelectedFacesList().contains((Face) draw.getRepresents())) {
          controller.getSelectedFacesList().remove((Face) draw.getRepresents());
        }
      } // end of "for i"

      for (int i = 0; i < holesList.size(); i++) {
        FaceDraw draw = holesList.get(i);
        if (draw.contains(p)) {
          controller.getSelectedFacesList().remove((Face) draw.getRepresents());
        } // end of "if (draw.contains(p))"
      } // end of "for i"
    } // end of "if"
  }

  /** {@inheritDoc} */
  public void selectAll() {
    if (faceVisualizable.isSelectable()) {
      for (int i = 0; i < facesDrawList.size(); i++) {
        FaceDraw draw = facesDrawList.get(i);
        if (!controller.getSelectedFacesList().contains((Face) draw.getRepresents())) {
          controller.getSelectedFacesList().add((Face) draw.getRepresents());
        }
      }
    }
  }

  /**
   * The method return the center's coordinates of the face passed as parameter.
   * 
   * @param f the face.
   * @return the coordinates.
   */
  public double[] center(Face f) {
    LinkedList<Vertex> verticesList = new LinkedList<Vertex>();
    verticesList = this.dataStructure.getVertices(f);
    double x = 0;
    double y = 0;
    double z = 0;
    for (int i = 0; i < verticesList.size(); i++) {
      IMatrix m = new IMatrix(4, 4);
      m = this.view.getViewState().getGeoTransform().getMatrix();
      IMatrix pt = new IMatrix(1, 4);
      pt.setElement(0, 0, (verticesList.get(i)).getCoords().getX());
      pt.setElement(0, 1, (verticesList.get(i)).getCoords().getY());
      pt.setElement(0, 2, (verticesList.get(i)).getCoords().getZ());
      pt.setElement(0, 3, 1);
      pt.mul(m);
      x += pt.getElement(0, 0);
      y += pt.getElement(0, 1);
      z += pt.getElement(0, 2);
    }
    double[] d = new double[3];
    d[0] = x / verticesList.size();
    d[1] = y / verticesList.size();
    d[2] = z / verticesList.size();
    return d;
  }

  /** {@inheritDoc} */
  public boolean isOn() {
    return this.view.getViewState().getFaceVisualizable().isOn();
  }

  /** {@inheritDoc} */
  public void setIsOn(boolean isOn) {
    this.view.getViewState().getFaceVisualizable().setIsOn(isOn);
  }

  /** {@inheritDoc} */
  public Visualizable getVisualizable() {
    return faceVisualizable;
  }

  /** {@inheritDoc} */
  public void setVisualizable(Visualizable arg0) {

  }

  /**
   * @return the data structure
   */
  public HalfEdgeDataStructure getDataStructure() {
    return dataStructure;
  }

  /**
   * @param dataStructure the data structure to set
   */
  public void setDataStructure(HalfEdgeDataStructure dataStructure) {
    this.dataStructure = dataStructure;
  }

  /** {@inheritDoc} */
  public void deSelectAll() {
    controller.setSelectedFacesList(new ArrayList<Face>());
  }

  /**
   * Makes the vertices list.
   * 
   * @param vList the list of vertices of the loop
   * @param heList the list of half-edges of the loop
   */
  private void makeVerticesList(LinkedList<Vertex> vList, LinkedList<HalfEdge> heList) {
    for (int iii = 0; iii < heList.size(); iii++) {

      // defines the type of face to be composed, based on the type of
      // edge
      Curve shapeCurve = heList.get(iii).getEdge().getShapeCurve();

      // composes a regular face
      if (shapeCurve == null) {
        Vertex vertex = heList.get(iii).getVertex();
        vList.add(vertex);

        // composes a circular face
      } else if (shapeCurve instanceof Circle) {
        Circle auxCurve = (Circle) shapeCurve;
        Vertex vertex1 = new Vertex("", auxCurve.getPStart());
        vList.add(vertex1);
        int np = auxCurve.getAuxiliarPoints().length;
        for (int b = 0; b < (np - 1); b++) {
          Vertex vertex = new Vertex("", auxCurve.getAuxiliarPoints()[b]);
          vList.add(vertex);
        }
        Vertex vertex2 = new Vertex("", auxCurve.getPStart());
        vList.add(vertex2);

        // composes a face with an arc
      } else if (shapeCurve instanceof Arc) {
        Arc auxCurve = (Arc) shapeCurve;
        Vertex vertex1 = new Vertex("", auxCurve.getStart());
        vList.add(vertex1);
        int np = auxCurve.getAuxiliarPoints().length;
        for (int b = 0; b < (np - 1); b++) {
          Vertex vertex = new Vertex("", auxCurve.getAuxiliarPoints()[b]);
          vList.add(vertex);
        }
        Vertex vertex2 = new Vertex("", auxCurve.getEnd());
        vList.add(vertex2);

        // composes a face with a quadratic curve
      } else if (shapeCurve instanceof QuadraticCurve) {
        QuadraticCurve auxCurve = (QuadraticCurve) shapeCurve;
        Vertex vertex1 = new Vertex("", auxCurve.getPIni());
        if (!vertex1.getCoords().equals(heList.get(iii).getVertex().getCoords())) {
          Vertex vertex2 = new Vertex("", auxCurve.getPEnd());
          vList.add(vertex2);
          auxCurve.setNParts(100);
          int np = auxCurve.getDiscrete().length;
          for (int b = (np - 1); b > 0; b--) {
            Vertex vertex = new Vertex("", auxCurve.getDiscrete()[b]);
            vList.add(vertex);
          }
          vList.add(vertex1);
        } else {
          vList.add(vertex1);
          auxCurve.setNParts(100);
          int np = auxCurve.getDiscrete().length;
          for (int b = 0; b < (np - 1); b++) {
            Vertex vertex = new Vertex("", auxCurve.getDiscrete()[b]);
            vList.add(vertex);
          }
          Vertex vertex2 = new Vertex("", auxCurve.getPEnd());
          vList.add(vertex2);
        }

        // composes a face with a cubic curve
      } else if (shapeCurve instanceof CubicCurve) {
        CubicCurve auxCurve = (CubicCurve) shapeCurve;
        Vertex vertex1 = new Vertex("", auxCurve.getPIni());
        if (!vertex1.getCoords().equals(heList.get(iii).getVertex().getCoords())) {
          Vertex vertex2 = new Vertex("", auxCurve.getPEnd());
          vList.add(vertex2);
          auxCurve.setNParts(100);
          int np = auxCurve.getDiscrete().length;
          for (int b = (np - 1); b > 0; b--) {
            Vertex vertex = new Vertex("", auxCurve.getDiscrete()[b]);
            vList.add(vertex);
          }
          vList.add(vertex1);
        } else {
          vList.add(vertex1);
          auxCurve.setNParts(100);
          int np = auxCurve.getDiscrete().length;
          for (int b = 0; b < (np - 1); b++) {
            Vertex vertex = new Vertex("", auxCurve.getDiscrete()[b]);
            vList.add(vertex);
          }
          Vertex vertex2 = new Vertex("", auxCurve.getPEnd());
          vList.add(vertex2);
        }

        // composes a face with a l3 curve
      } else if (shapeCurve instanceof L3Curve) {
        L3Curve auxCurve = (L3Curve) shapeCurve;
        Vertex vertex1 = new Vertex("", auxCurve.getPIni());
        if (!vertex1.getCoords().equals(heList.get(iii).getVertex().getCoords())) {
          Vertex vertex2 = new Vertex("", auxCurve.getPEnd());
          vList.add(vertex2);
          auxCurve.setNParts(100);
          int np = auxCurve.getDiscrete().length;
          for (int b = (np - 2); b > 0; b--) {
            Vertex vertex = new Vertex("", auxCurve.getDiscrete()[b]);
            vList.add(vertex);
          }
          vList.add(vertex1);
        } else {
          vList.add(vertex1);
          auxCurve.setNParts(100);
          int np = auxCurve.getDiscrete().length;
          for (int b = 0; b < (np - 2); b++) {
            Vertex vertex = new Vertex("", auxCurve.getDiscrete()[b]);
            vList.add(vertex);
          }
          Vertex vertex2 = new Vertex("", auxCurve.getPEnd());
          vList.add(vertex2);
        }

        // composes a face with a l4 curve
      } else if (shapeCurve instanceof L4Curve) {
        L4Curve auxCurve = (L4Curve) shapeCurve;
        Vertex vertex1 = new Vertex("", auxCurve.getPIni());
        if (!vertex1.getCoords().equals(heList.get(iii).getVertex().getCoords())) {
          Vertex vertex2 = new Vertex("", auxCurve.getPEnd());
          vList.add(vertex2);
          auxCurve.setNParts(100);
          int np = auxCurve.getDiscrete().length;
          for (int b = (np - 2); b > 0; b--) {
            Vertex vertex = new Vertex("", auxCurve.getDiscrete()[b]);
            vList.add(vertex);
          }
          vList.add(vertex1);
        } else {
          vList.add(vertex1);
          auxCurve.setNParts(100);
          int np = auxCurve.getDiscrete().length;
          for (int b = 0; b < (np - 2); b++) {
            Vertex vertex = new Vertex("", auxCurve.getDiscrete()[b]);
            vList.add(vertex);
          }
          Vertex vertex2 = new Vertex("", auxCurve.getPEnd());
          vList.add(vertex2);
        }

        // composes a face with a group
      } else if (shapeCurve instanceof Group) {
        Group auxCurve = (Group) shapeCurve;
        Vertex vertex1 = new Vertex("", auxCurve.getPIni());
        if (!vertex1.getCoords().equals(heList.get(iii).getVertex().getCoords())) {
          Vertex vertex2 = new Vertex("", auxCurve.getPEnd());
          vList.add(vertex2);
          auxCurve.setNParts(100);
          int np = auxCurve.getDiscrete().length;
          for (int b = (np - 2); b > 0; b--) {
            Vertex vertex = new Vertex("", auxCurve.getDiscrete()[b]);
            vList.add(vertex);
          }
          vList.add(vertex1);
        } else {
          vList.add(vertex1);
          auxCurve.setNParts(100);
          int np = auxCurve.getDiscrete().length;
          for (int b = 0; b < (np - 2); b++) {
            Vertex vertex = new Vertex("", auxCurve.getDiscrete()[b]);
            vList.add(vertex);
          }
          Vertex vertex2 = new Vertex("", auxCurve.getPEnd());
          vList.add(vertex2);
        }
      } // end of "if / else if"

    } // end of "for iii"
  }

  /**
   * Tessellator callback implemenation with all the callback routines. You
   * could use GLUtesselatorCallBackAdapter instead. But
   */
  class TessellCallBack implements GLUtessellatorCallback {
    private GL2 gl;

    // private GLU glu;

    /**
     * 
     * @param gl gl
     * @param glu glu
     */
    public TessellCallBack(GL2 gl, GLU glu) {
      this.gl = gl;
      // this.glu = glu;
    }

    /**
     * 
     * @param type type
     */
    public void begin(int type) {
      gl.glBegin(type);
    }

    /**
     * 
     */
    public void end() {
      gl.glEnd();
    }

    /**
     * 
     * @param vertexData vertexData
     */
    public void vertex(Object vertexData) {
      double[] pointer;
      if (vertexData instanceof double[]) {
        pointer = (double[]) vertexData;
        if (pointer.length == 6) {
          gl.glColor3dv(pointer, 3);
        }
        gl.glVertex3dv(pointer, 0);

      }
    }

    /**
     * 
     * @param vertexData vertexData
     * @param polygonData polygonData
     */
    public void vertexData(Object vertexData, Object polygonData) {

    }

    /**
     * CombineCallback is used to create a new vertex when edges intersect.
     * coordinate location is trivial to calculate, but weight[4] may be used to
     * average color, normal, or texture coordinate data. In this program, color
     * is weighted.
     * 
     * @param coords coords
     * @param data Object[] data
     * @param weight weight
     * @param outData Object[] outData
     */
    public void combine(double[] coords, Object[] data, float[] weight, Object[] outData) {
      double[] vertex = new double[6];

      vertex[0] = coords[0];
      vertex[1] = coords[1];
      vertex[2] = coords[2];

      for (int i = 3; i < 6; i++) {
        vertex[i] = weight[0] * ((double[]) data[0])[i] + weight[1] * ((double[]) data[1])[i]
            + weight[2] * ((double[]) data[2])[i] + weight[3] * ((double[]) data[3])[i];
      }
      outData[0] = vertex;

    }

    /**
     * @param coords coords
     * @param data Object[] data
     * @param weight weight
     * @param outData Object[] outData
     * @param polygonData the polygonData
     */
    public void combineData(double[] coords, Object[] data, float[] weight, Object[] outData, Object polygonData) {

    }

    /**
     * @param errnum the number of the error
     */
    public void error(int errnum) {
      // String estring;
      //
      // estring = glu.gluErrorString(errnum);
      // System.err.println("Tessellation Error: " + estring);
      // System.exit(0);
    }

    /**
     * @param type type
     * @param polygonData polygonData
     */
    public void beginData(int type, Object polygonData) {

    }

    /**
     * @param polygonData polygonData
     */
    public void endData(Object polygonData) {
    }

    /**
     * @param boundaryEdge the boundary edge
     */
    public void edgeFlag(boolean boundaryEdge) {
    }

    /**
     * @param boundaryEdge the boundary edge
     * @param polygonData polygonData
     */
    public void edgeFlagData(boolean boundaryEdge, Object polygonData) {
    }

    /**
     * @param errnum the number of the error
     * @param polygonData polygonData
     */
    public void errorData(int errnum, Object polygonData) {
    }
  } // tessellCallBack

  /** {@inheritDoc} */
  public void removeAll() {
    // TODO Auto-generated method stub
  }

}
