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

package br.ufmg.dees.insane.ui.rich.crosssection.controller;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.draw.FaceDraw;
import br.ufmg.dees.insane.commons.view.jogl.DrawingArea;
import br.ufmg.dees.insane.commons.visualizable.FaceVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Loop;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.ui.rich.crosssection.model.CrossSectionGeometricModel;
import br.ufmg.dees.insane.ui.rich.crosssection.view.CrossSectionView;
import br.ufmg.dees.insane.ui.rich.crosssection.view.CrossSectionViewState;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;

import com.jogamp.opengl.GL2;
import com.jogamp.opengl.GLAutoDrawable;
import com.jogamp.opengl.glu.GLU;
import com.jogamp.opengl.glu.GLUtessellator;
import com.jogamp.opengl.glu.GLUtessellatorCallback;
import com.jogamp.opengl.util.gl2.GLUT;

import java.awt.Color;
import java.awt.Point;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;

/**
 * This class composes a face.
 * 
 * @author Vilela, Carlos Henrique Belem & Cordeiro, Debora Coelho
 * @since 01 Jan 2009
 */
public class FacesComposerCs implements Composable {

  private CrossSectionGeometricModel crossSection;
  private DrawingArea da;
  private CrossSectionView view;
  private CrossSectionController controller;
  private FaceVisualizable faceVisualizable;
  private ArrayList<FaceDraw> facesList;
  private ArrayList<FaceDraw> holesList;
  private LinkedList<Face> fList;
  private LinkedList<Loop> loopList;
  private GLUT glut = new GLUT();
  private GLU glu;
  private int startList;
  public static final String FACES_COMPOSER = "FACES_COMPOSER";
  private HashMap<String, boolean[]> isHoleCirc = new HashMap<String, boolean[]>();

  /**
   * the constructor.
   * 
   * @param view the view
   * @param crossSection the cross section
   */
  public FacesComposerCs(CrossSectionView view, CrossSectionGeometricModel crossSection) {
    this.view = view;
    this.faceVisualizable = ((CrossSectionViewState) view.getViewState()).getFaceVisualizable();
    this.da = (DrawingArea) ((CrossSectionView) this.view).getDrawingArea();
    this.controller = (CrossSectionController) ((CrossSectionView) this.view).getController();
    this.crossSection = crossSection;

  }

  @Override
  public void compose() {
    controller.setCrossSection(crossSection);
    if (this.crossSection.getDataStructure().getVerticesList().size() != 1) {
      facesList = new ArrayList<FaceDraw>();
      holesList = new ArrayList<FaceDraw>();
      fList = this.crossSection.getDataStructure().getFacesList();
      loopList = new LinkedList<Loop>();
      LinkedList<Vertex> vList;

      for (int i = 0; i < fList.size(); i++) {
        if (!faceVisualizable.getInvisibleList().contains(fList.get(i))) {
          vList = new LinkedList<Vertex>();
          LinkedList<HalfEdge> heList;
          loopList = (LinkedList<Loop>) fList.get(i).getLoopList();

          // the main faces
          heList = (LinkedList<HalfEdge>) loopList.get(0).getHalfEdgeList();

          makeVerticesList(vList, heList);

          FaceDraw fD = new FaceDraw(vList, this.view, fList.get(i));
          facesList.add(fD);

          Vertex v1 = vList.get(0);
          Vertex v2 = vList.get(1);
          Vertex v3 = vList.get(vList.size() - 1);
          double[] normal = ComputationalGeometry.crossProductSpaceNormalized(v1, v2, v3);
          fD.setNormal(normal);

        }
      } // end of "for i"

      for (int i = 0; i < fList.size(); i++) {
        String id = fList.get(i).getId();
        if (!faceVisualizable.getInvisibleList().contains(fList.get(i))) {
          // vList = new LinkedList<Vertex>();
          LinkedList<HalfEdge> heList;
          loopList = (LinkedList<Loop>) fList.get(i).getLoopList();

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
            FaceDraw hD = new FaceDraw(vList, this.view, fList.get(i));
            holesList.add(hD);
          } // end of "for ii"
          isHoleCirc.put(id, a);
        }

      } // end of "for i"

    } // end of "if"

  }

  @Override
  public boolean contains(IPoint3d arg0) {
    // TODO Auto-generated method stub
    return false;
  }

  @Override
  public String getLabel() {

    return FACES_COMPOSER;
  }

  @Override
  public void select(Point p) {
    if (faceVisualizable.isSelectable()) {

      for (int i = 0; i < facesList.size(); i++) {
        FaceDraw draw = facesList.get(i);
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

      da.recompose();
    } // end of "if"
  }

  @Override
  public void select(IPoint3d p) {
    if (faceVisualizable.isSelectable()) {

      for (int i = 0; i < facesList.size(); i++) {
        FaceDraw draw = facesList.get(i);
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

      da.recompose();
    } // end of "if"
  }

  @Override
  public void selectAll() {

    for (int i = 0; i < facesList.size(); i++) {
      FaceDraw draw = facesList.get(i);
      if (!controller.getSelectedFacesList().contains((Face) draw.getRepresents())) {
        controller.getSelectedFacesList().add((Face) draw.getRepresents());
      }
    }
    da.recompose();

  }

  @Override
  public void display(GLAutoDrawable drawable) {
    GL2 gl = drawable.getGL().getGL2();
    float[] colorsB = new float[3];

    glu = new GLU();
    TessellCallBack tessCallback = new TessellCallBack(gl, glu);
    startList = gl.glGenLists(facesList.size());
    GLUtessellator tobj = GLU.gluNewTess();
    Face f;

    // getting delta value
    IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
    Point auxView = this.view.getDrawingArea().getViewUnity(aux);
    Point auxView2 = new Point(auxView.x + 10, auxView.y + 10);
    IPoint3d aux2 = new IPoint3d(this.view.getDrawingArea().getWorldUnity(auxView2));
    double delta = aux2.distance(aux) * 2;

    gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
    gl.glPolygonOffset(1f, 1f);

    for (int i = 0; i < facesList.size(); i++) {
      FaceDraw fD = facesList.get(i);
      f = (Face) fD.getRepresents();

      if (((CrossSectionController) this.view.getController()).getSelectedFacesList().contains(f)) {
        fD.setSelected(true);
        fD.setColor(view.getViewState().getSelectionVisualizable().getFaceSelectedColor());
      } else {
        if (f.getValue("materialLabel") != null) {
          fD.setColor(faceVisualizable.getColorBodyList().get(f.getValue("materialLabel")));

        } else {
          fD.setColor(faceVisualizable.getColor());

        }

        gl.glColor3d(255, 255, 255);

        if (this.getVisualizable().isLabelOn()) {
          this.getVisualizable().setLabelColor(Color.WHITE);

          HalfEdge edge = f.getLoopList().get(0).getHalfEdgeList().get(0);
          Curve curve = edge.getEdge().getShapeCurve();

          if (curve instanceof Circle) {
            gl.glRasterPos3f((float) ((((Circle) curve).getCenter().getX() + ((Circle) curve).getRadius() + delta / 4)),
                (float) ((((Circle) curve).getCenter().getY() + ((Circle) curve).getRadius() + delta / 4)),
                (float) ((((Circle) curve).getCenter().getZ())));
            glut.glutBitmapString(GLUT.BITMAP_HELVETICA_10, f.getId());
          } else if (curve instanceof Arc) {
            int pos = Math.abs(((Arc) curve).getAuxiliarPoints().length / 2);
            gl.glRasterPos3f((float) ((((Arc) curve).getAuxiliarPoints()[pos]).getX() + delta),
                (float) ((((Arc) curve).getAuxiliarPoints()[pos]).getY() + delta),
                (float) (((Arc) curve).getAuxiliarPoints()[pos]).getZ());
            glut.glutBitmapString(GLUT.BITMAP_HELVETICA_10, f.getId());
          } else if (curve instanceof QuadraticCurve) {
            curve.setNParts(100);
            int pos = Math.abs(((QuadraticCurve) curve).getDiscrete().length / 2);
            gl.glRasterPos3f((float) ((((QuadraticCurve) curve).getDiscrete()[pos]).getX() + delta),
                (float) ((((QuadraticCurve) curve).getDiscrete()[pos]).getY() + delta),
                (float) (((QuadraticCurve) curve).getDiscrete()[pos]).getZ());
            glut.glutBitmapString(GLUT.BITMAP_HELVETICA_10, f.getId());
          } else if (curve instanceof CubicCurve) {
            curve.setNParts(100);
            int pos = Math.abs(((CubicCurve) curve).getDiscrete().length / 2);
            gl.glRasterPos3f((float) ((((CubicCurve) curve).getDiscrete()[pos]).getX() + delta),
                (float) ((((CubicCurve) curve).getDiscrete()[pos]).getY() + delta),
                (float) (((CubicCurve) curve).getDiscrete()[pos]).getZ());
            glut.glutBitmapString(GLUT.BITMAP_HELVETICA_10, f.getId());
          } else {
            gl.glRasterPos3f((float) ((((edge.getVertex().getCoords().getX() + delta)))),
                (float) ((((edge.getVertex().getCoords().getY() + delta)))),
                (float) (((edge.getVertex().getCoords().getZ()))));
            glut.glutBitmapString(GLUT.BITMAP_HELVETICA_10, f.getId());

          }
        }
      }

      LinkedList<Vertex> faceVList = fD.getVerticesList();
      LinkedList<double[]> coordsList = new LinkedList<double[]>();
      for (int j = 0; j < faceVList.size(); j++) {
        coordsList.add(faceVList.get(j).getCoords().getCoords());
      }
      // System.out.println("coordsList size: " + coordsList.size());

      GLU.gluTessCallback(tobj, GLU.GLU_TESS_VERTEX, tessCallback); // glVertex3dv);
      GLU.gluTessCallback(tobj, GLU.GLU_TESS_BEGIN, tessCallback); // beginCallback);
      GLU.gluTessCallback(tobj, GLU.GLU_TESS_END, tessCallback); // endCallback);
      GLU.gluTessCallback(tobj, GLU.GLU_TESS_ERROR, tessCallback); // errorCallback);
      // glu.gluTessCallback(tobj, GLU.GLU_TESS_COMBINE, tessCallback); //
      // combineCallback);

      crossSection.getDataStructure().getEdgesFromLoop(f.getLoopList().getFirst());

      // System.out.println("halfedges# face " + i + "= " +
      // f.getLoopList().getFirst().getHalfEdgeList().size());

      GLU.gluTessProperty(tobj, GLU.GLU_TESS_WINDING_RULE, GLU.GLU_TESS_WINDING_POSITIVE);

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
      GLU.gluTessEndPolygon(tobj);
      gl.glEndList();
      GLU.gluDeleteTess(tobj);

      //
      gl.glEnable(GL2.GL_LIGHT0); // Enable Default Light
      gl.glEnable(GL2.GL_LIGHTING); // Enable Lighting
      gl.glEnable(GL2.GL_COLOR_MATERIAL);
      //
      gl.glNormal3d(0, 0, 1);
      fD.getColor().getRGBColorComponents(colorsB);

      gl.glColor3f(colorsB[0], colorsB[1], colorsB[2]);
      gl.glCallList(startList + i);

      gl.glDisable(GL2.GL_LIGHT0); // Enable Default Light
      gl.glDisable(GL2.GL_LIGHTING); // Enable Lighting
      gl.glDisable(GL2.GL_COLOR_MATERIAL);

      gl.glDisable(GL2.GL_POLYGON_OFFSET_FILL);

      gl.glFlush();

    }

  }

  @Override
  public boolean isOn() {
    return true;
  }

  @Override
  public void setIsOn(boolean arg0) {
    // TODO Auto-generated method stub

  }

  public void unSelectAll() {
    // TODO Auto-generated method stub

  }

  @Override
  public Visualizable getVisualizable() {
    return faceVisualizable;
  }

  @Override
  public void setVisualizable(Visualizable arg0) {

  }

  @Override
  public void deSelectAll() {
    controller.getSelectedFacesList().clear();
    da.recompose();
  }

  /**
   * Makes the vertices list.
   * 
   * @param vList the list of vertices of the loop
   * @param heList the list of half-edges of the loop
   */
  private void makeVerticesList(LinkedList<Vertex> vList, LinkedList<HalfEdge> heList) {
    int size = heList.size();
    // System.out.println("Size: " + size);

    for (int iii = 0; iii < size; iii++) {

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

      } // end of "if / else if"

    } // end of "for iii"
  }

  @Override
  public void removeAll() {
    // TODO Auto-generated method stub

  }

  @Override
  public HalfEdgeDataStructure getDataStructure() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void setDataStructure(HalfEdgeDataStructure dataStructure) {
    // TODO Auto-generated method stub

  }

  /**
   * Returns the crossSection.
   * @return the crossSection
   */
  public CrossSectionGeometricModel getCrossSection() {
    return crossSection;
  }

  /**
   * Sets the crossSection.
   * @param crossSection the crossSection to set
   */
  public void setCrossSection(CrossSectionGeometricModel crossSection) {
    this.crossSection = crossSection;
    this.controller.setCrossSection(crossSection);
  }

  /**
   * Tessellator callback implemenation with all the callback routines. You
   * could use GLUtesselatorCallBackAdapter instead. But
   */
  class TessellCallBack implements GLUtessellatorCallback {
    private GL2 gl;

    // private GLU glu;

    /**
     * Constructor.
     * @param gl gl
     * @param glu glu
     */
    public TessellCallBack(GL2 gl, GLU glu) {
      this.gl = gl;
      // this.glu = glu;
    }

    /**
     * begin method.
     * @param type type
     */
    public void begin(int type) {
      gl.glBegin(type);
    }

    /**
     * end method.
     */
    public void end() {
      gl.glEnd();
    }

    /**
     * vertex method.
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
     * vertexData method.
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
     * combineData method.
     * @param coords coords
     * @param data Object[] data
     * @param weight weight
     * @param outData Object[] outData
     * @param polygonData the polygonData
     */
    public void combineData(double[] coords, Object[] data, float[] weight, Object[] outData, Object polygonData) {

    }

    /**
     * error method.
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
     * beginData method.
     * @param type type
     * @param polygonData polygonData
     */
    public void beginData(int type, Object polygonData) {

    }

    /**
     * endData method.
     * @param polygonData polygonData
     */
    public void endData(Object polygonData) {
    }

    /**
     * edgeFlag method.
     * @param boundaryEdge the boundary edge
     */
    public void edgeFlag(boolean boundaryEdge) {
    }

    /**
     * edgeFlagData method.
     * @param boundaryEdge the boundary edge
     * @param polygonData polygonData
     */
    public void edgeFlagData(boolean boundaryEdge, Object polygonData) {
    }

    /**
     * errorData method.
     * @param errnum the number of the error
     * @param polygonData polygonData
     */
    public void errorData(int errnum, Object polygonData) {
    }
  } // tessellCallBack

}
