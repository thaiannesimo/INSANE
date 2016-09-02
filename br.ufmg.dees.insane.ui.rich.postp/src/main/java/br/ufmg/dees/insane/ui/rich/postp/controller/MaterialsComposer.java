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

package br.ufmg.dees.insane.ui.rich.postp.controller;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.draw.Draw;
import br.ufmg.dees.insane.commons.draw.FaceDraw;
import br.ufmg.dees.insane.commons.draw.LineDraw;
import br.ufmg.dees.insane.commons.draw.TessellatorCallBackFunction;
import br.ufmg.dees.insane.commons.visualizable.MaterialsVisualizable;
import br.ufmg.dees.insane.commons.visualizable.SelectionVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.ui.rich.postp.view.MeshVisualizable;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpView;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import com.jogamp.opengl.GL2;
import com.jogamp.opengl.GLAutoDrawable;
import com.jogamp.opengl.glu.GLU;
import com.jogamp.opengl.glu.GLUtessellator;
import com.jogamp.opengl.util.gl2.GLUT;

import java.awt.Color;
import java.awt.Point;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.ListIterator;

/**
 * The class compose the faces.
 * 
 * @author Samuel Silva Penna
 * @since September 2007
 */
public class MaterialsComposer implements Composable {

  /* The view */
  private PostpView view;

  /* Halfedge model data */
  private HalfEdgeDataStructure modelFemMesh;
  private LinkedList<Face> faces;
  private MaterialsVisualizable materialsVisualizable;
  private MeshVisualizable meshVisualizable;

  /* Internal variables */
  private LinkedList<Face> selectedFaces = new LinkedList<Face>();
  private ArrayList<Draw> facesDraw = new ArrayList<Draw>();
  private ArrayList<Draw> facesDraw2 = new ArrayList<Draw>();

  /* Jogl Variables */
  private int startList;
  private GLUT glut = new GLUT();

  public static final String MATERIALS_COMPOSER = "MATERIALS_COMPOSER";

  /**
   * The Constructor method for this class.
   */
  public MaterialsComposer() {

  }

  /**
   * The Constructor method for this class.
   * 
   * @param view The view
   * @param model The model
   */
  public MaterialsComposer(PostpView view, HalfEdgeDataStructure model) {
    this.view = view;
    this.modelFemMesh = model;
    this.faces = model.getFacesList();
    this.materialsVisualizable = ((PostpViewState) view.getViewState()).getMaterialsVisualizable();
    this.meshVisualizable = ((PostpViewState) view.getViewState()).getMeshVisualizable();
  }

  /** {@inheritDoc} */
  public synchronized void compose() {
    if (meshVisualizable.isMeshOnOff() && !(this.view.getViewState().isInAction())) {
      if (((PostpController) view.getController()).getVisibleFacesList().size() == 0) {
        facesCompose();
      } else {
        facesComposeSelection();
      }
    }
  }

  /**
   * The method compose the faces.
   */
  private synchronized void facesCompose() {
    facesDraw = new ArrayList<Draw>();
    facesDraw2 = new ArrayList<Draw>();
    // LinkedList<Face> faces = this.modelFemMesh.getFacesList();
    for (int k = 0; k < faces.size(); k++) {
      Face face = faces.get(k);

      boolean isLine = false;
      String aux = (String) face.getPlanarSubdivision().getValue("AnalysisModel");
      if (aux.trim().equals("TimoshenkoSpaceFrame")) {
        isLine = true;
      } else if (aux.trim().equals("EulerSpaceFrame")) {
        isLine = true;
      } else if (aux.trim().equals("LineStretch")) {
        isLine = true;
      } else if (aux.trim().equals("PlaneTruss")) {
        isLine = true;
      } else if (aux.trim().equals("Beam")) {
        isLine = true;
      } else if (aux.trim().equals("Grid")) {
        isLine = true;
      } else if (aux.trim().equals("PlaneFrame")) {
        isLine = true;
      } else if (aux.trim().equals("SpaceTruss")) {
        isLine = true;
      } else if (aux.trim().equals("SpaceFrame")) {
        isLine = true;
      } else if (aux.trim().equals("Line_1D")) {
        isLine = true;
      } else if (aux.trim().equals("Line_2D")) {
        isLine = true;
      } else if (aux.trim().equals("Line_3D")) {
        isLine = true;
      } else if (aux.trim().equals("HeatTransfer_1D")) {
        isLine = true;
      }

      LinkedList<Vertex> verticesList = this.modelFemMesh.getVertices(face);
      if (!materialsVisualizable.getInvisibleList().contains(face)) {
        if (!isLine) {
          Vertex v1 = verticesList.get(0);
          Vertex v2 = verticesList.get(1);
          Vertex v3 = verticesList.get(verticesList.size() - 1);
          double[] normal = ComputationalGeometry.crossProductSpaceNormalized(v3, v1, v2);
          FaceDraw draw = new FaceDraw(verticesList, this.view, face);
          draw.setNormal(normal);

          String degLabel = (String) face.getPlanarSubdivision().getValue("ElmDegenerations");
          this.view.getViewState().getMaterialsVisualizable().addColor(degLabel);

          draw.setColor(this.view.getViewState().getMaterialsVisualizable().getColor(degLabel));

          this.facesDraw.add(draw);
        } else {
          LineDraw line = new LineDraw(verticesList.get(0).getCoords(),
              verticesList.get(1).getCoords());
          line.setColor(new Color(0, 0, 255));
          this.facesDraw2.add(line);
        }

        // ExtrudedFaceDraw draw = new ExtrudedFaceDraw(verticesList, this.view,
        // face);
        // this.facesDraw.add(daraw);

      }

    }
  }

  /**
   * The method compose the faces.
   */
  private synchronized void facesComposeSelection() {
    facesDraw = new ArrayList<Draw>();
    // LinkedList<Face> faces = this.modelFemMesh.getFacesList();
    for (int k = 0; k < faces.size(); k++) {
      Face face = faces.get(k);
      if (((PostpController) view.getController()).getVisibleFacesList().contains(face)) {
        LinkedList<Vertex> verticesList = this.modelFemMesh.getVertices(face);
        FaceDraw draw = new FaceDraw(verticesList, this.view, face);
        this.facesDraw.add(draw);
      }
    }
  }

  /** {@inheritDoc} */
  public void display(GLAutoDrawable dr) {
    if (materialsVisualizable.isOn() && !(this.view.getViewState().isInAction())) {
      facesDraw(dr);
    }
  }

  /**
   * The method draws the faces.
   * 
   * @param dr the jogl drawable.
   */
  public void facesDrawT(GLAutoDrawable dr) {
    SelectionVisualizable selectionVisualizable = view.getViewState().getSelectionVisualizable();

    GL2 gl = dr.getGL().getGL2();
    float[] colorsB = new float[3];

    TessellatorCallBackFunction tessCallback = new TessellatorCallBackFunction(gl);
    gl.glClearColor(0.0f, 0.0f, 0.0f, 0.0f);
    startList = gl.glGenLists(facesDraw.size());
    GLUtessellator tobj;

    for (int i = 0; i < facesDraw.size(); i++) {
      tobj = GLU.gluNewTess();
      FaceDraw fD = (FaceDraw) facesDraw.get(i);
      Face f = (Face) fD.getRepresents();

      if (this.getSelectedFaces().contains(f)) {
        fD.setSelected(true);
        fD.setColor(selectionVisualizable.getFaceSelectedColor());
      } else {
        fD.setColor(materialsVisualizable.getColor());
      }

      LinkedList<Vertex> faceVList = fD.getVerticesList();
      LinkedList<double[]> coordsList = new LinkedList<double[]>();
      for (int j = 0; j < faceVList.size(); j++) {

        double[] temp = new double[3];
        temp[0] = faceVList.get(j).getCoords().getCoords()[0]
            - ((PostpView) this.view).getController().getBarycenter().getCoords().getX();
        temp[1] = faceVList.get(j).getCoords().getCoords()[1]
            - ((PostpView) this.view).getController().getBarycenter().getCoords().getY();
        temp[2] = faceVList.get(j).getCoords().getCoords()[2]
            - ((PostpView) this.view).getController().getBarycenter().getCoords().getZ();

        coordsList.add(temp);
      }

      GLU.gluTessCallback(tobj, GLU.GLU_TESS_VERTEX, tessCallback); // glVertex3dv);
      GLU.gluTessCallback(tobj, GLU.GLU_TESS_BEGIN, tessCallback); // beginCallback);
      GLU.gluTessCallback(tobj, GLU.GLU_TESS_END, tessCallback); // endCallback);
      GLU.gluTessCallback(tobj, GLU.GLU_TESS_ERROR, tessCallback); // errorCallback);
      // glu.gluTessCallback(tobj, GLU.GLU_TESS_COMBINE, tessCallback); //
      // combineCallback);

      GLU.gluTessProperty(tobj, GLU.GLU_TESS_WINDING_RULE, GLU.GLU_TESS_WINDING_ODD);

      gl.glNewList(startList + i, GL2.GL_COMPILE);
      // gl.glShadeModel(GL2.GL_FLAT);

      // start the face
      GLU.gluTessBeginPolygon(tobj, null);

      // draw the outer contour
      GLU.gluTessBeginContour(tobj);
      for (int a = 0; a < coordsList.size(); a++) {
        GLU.gluTessVertex(tobj, coordsList.get(a), 0, coordsList.get(a));
      }
      GLU.gluTessEndContour(tobj);

      // finish the face
      GLU.gluTessEndPolygon(tobj);
      gl.glEndList();
      GLU.gluDeleteTess(tobj);

      // fD.getColor().getRGBColorComponents(colorsB);
      //
      // gl.glColor3f(colorsB[0], colorsB[1], colorsB[2]);
      // gl.glCallList(startList + i);

      gl.glEnable(GL2.GL_LIGHT0); // Enable Default Light
      gl.glEnable(GL2.GL_LIGHTING); // Enable Lighting
      gl.glEnable(GL2.GL_COLOR_MATERIAL);

      if (!materialsVisualizable.isOpaqueColors()) {
        gl.glNormal3d(0, 0, 1);
        fD.getColor().getRGBColorComponents(colorsB);

        gl.glColor3f(colorsB[0], colorsB[1], colorsB[2]);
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

    }
  }

  /**
   * The method draws the faces.
   * 
   * @param dr the jogl drawable.
   */
  private synchronized void facesDraw(GLAutoDrawable dr) {
    GL2 gl = dr.getGL().getGL2();

    gl.glEnable(GL2.GL_DEPTH_TEST);
    for (int k = 0; k < this.facesDraw.size(); k++) {
      FaceDraw face = ((FaceDraw) this.facesDraw.get(k));

      // if (selectedFaces.contains(face.getRepresents())) {
      // face.setColor(this.view.getViewStateJOGL().getSelectionVisualizable().getFaceSelectedColor());
      // } else {
      // face.setColor(faceVisualizable.getColor());
      // }

      gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
      gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
      gl.glPolygonOffset(0.6f, 0.6f);
      // double[] factor = new double[10];
      // gl.glGetDoublev(GL2.GL_POLYGON_OFFSET_FACTOR,factor,0);
      face.setIntensity(materialsVisualizable.getIntensity());
      face.draw(gl);
      gl.glDisable(GL2.GL_POLYGON_OFFSET_FILL);
      // this.view.getViewStateJOGL().getEdgeVisualizable().setOffSetFactor(factor[0]);
    }
    gl.glDisable(GL2.GL_DEPTH_TEST);

    // for (int k = 0; k < this.facesDraw.size(); k++) {
    //
    // // if (selectedFaces.contains(face.getRepresents())) {
    // //
    // face.setColor(this.view.getViewStateJOGL().getSelectionVisualizable().getFaceSelectedColor());
    // // } else {
    // // face.setColor(faceVisualizable.getColor());
    // // }
    //
    // Draw draw;
    // ListIterator<Draw> sts = facesDraw2.listIterator();
    // while (sts.hasNext()) {
    // draw = sts.next();
    // draw.setColor(new Color(0, 0, 255));
    // ((LineDraw) draw).setWidth(1);
    // draw.draw(gl);
    // }
    //
    // }

    // LinkedList<Face> faces = this.modelFemMesh.getFacesList();
    // for (int k = 0; k < this.facesDraw.size(); k++) {
    // ExtrudedFaceDraw face = ((ExtrudedFaceDraw) this.facesDraw.get(k));
    //
    // if (selectedFaces.contains(face.getRepresents())) {
    // face.setColor(this.view.getViewStateJOGL().getSelectionVisualizable().getFaceSelectedColor());
    // } else {
    // face.setColor(faceVisualizable.getColor());
    // }
    //
    // gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
    // gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
    // gl.glPolygonOffset(1f, 1f);
    // face.draw(gl);
    // gl.glDisable(GL2.GL_POLYGON_OFFSET_FILL);
    //
    // }

    // getting delta value
    IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
    Point auxView = ((PostpView) this.view).getDrawingArea().getViewUnity(aux);
    Point auxView2 = new Point(auxView.x + 10, auxView.y + 10);
    IPoint3d aux2 = new IPoint3d(((PostpView) this.view).getDrawingArea().getWorldUnity(auxView2));
    double delta = aux2.distance(aux);
    ((PostpViewState) ((PostpView) this.view).getViewState()).setDelta(delta);

    // drawing the faces labels
    if (this.materialsVisualizable.isLabelOn()) {
      for (int k = 0; k < faces.size(); k++) {
        if (materialsVisualizable.isLabelOn()) {
          Face face = faces.get(k);
          double[] center = center(face);
          // center[2]+=(float)((PostpViewStateJOGL)((PostpJOGLView)
          // this.view).getViewStateJOGL()).getDelta();

          gl.glColor3i(255, 255, 255);
          gl.glRasterPos3f((float) center[0], (float) center[1], (float) center[2]);
          gl.glEnable(GL2.GL_DEPTH_TEST);
          glut.glutBitmapString(materialsVisualizable.getFontOpenGL(), face.getId());
          gl.glDisable(GL2.GL_DEPTH_TEST);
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
    verticesList = this.modelFemMesh.getVertices(f);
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
  public void select(IPoint3d p) {
    Draw draw;
    if (((PostpViewState) view.getViewState()).getFaceVisualizable().isSelectable()) {
      ListIterator<Draw> fcs = facesDraw.listIterator();
      while (fcs.hasNext()) {
        draw = fcs.next();
        Face aux = (Face) ((FaceDraw) draw).getRepresents();
        if (((FaceDraw) draw).contains(p)) {
          if (selectedFaces.contains(aux)) {
            selectedFaces.remove(aux);
            return;
          } else {
            selectedFaces.add(aux);
            return;
          }
        }
      }
      this.view.getDrawingArea().recompose();
    }
  }

  /** {@inheritDoc} */
  public void selectAll() {
    ListIterator<Face> fcs = modelFemMesh.getFacesList().listIterator();
    while (fcs.hasNext()) {
      Face aux = fcs.next();
      selectedFaces.add(aux);
    }
    this.view.getDrawingArea().recompose();
  }

  /** {@inheritDoc} */
  public boolean contains(IPoint3d arg0) {
    // TODO Auto-generated method stub
    return false;
  }

  /** {@inheritDoc} */
  public void removeAll() {
    this.facesDraw = new ArrayList<Draw>();
  }

  /** {@inheritDoc} */
  public Visualizable getVisualizable() {
    return materialsVisualizable;
  }

  /** {@inheritDoc} */
  public String getLabel() {
    return MaterialsComposer.MATERIALS_COMPOSER;
  }

  /** {@inheritDoc} */
  public void setVisualizable(Visualizable visualizable) {
    this.materialsVisualizable = (MaterialsVisualizable) visualizable;
  }

  /**
   * The method return the getSelectedFaces.
   * 
   * @return the selectedFaces
   */
  public LinkedList<Face> getSelectedFaces() {
    return selectedFaces;
  }

  /**
   * The method sets the LinkedList.
   * 
   * @param selectedFaces the selectedFaces to set
   */
  public void setSelectedFaces(LinkedList<Face> selectedFaces) {
    this.selectedFaces = selectedFaces;
  }

  /** {@inheritDoc} */
  public boolean isOn() {
    return this.materialsVisualizable.isOn();
  }

  /** {@inheritDoc} */
  public void setIsOn(boolean isOn) {
    this.materialsVisualizable.setIsOn(isOn);
  }

  /** {@inheritDoc} */
  public HalfEdgeDataStructure getDataStructure() {
    return this.modelFemMesh;
  }

  /** {@inheritDoc} */
  public void setDataStructure(HalfEdgeDataStructure dataStructure) {
    this.modelFemMesh = dataStructure;
  }

  /** {@inheritDoc} */
  public void deSelectAll() {
    // TODO Auto-generated method stub
  }

  /** {@inheritDoc} */
  public void select(Point p) {
    // TODO Auto-generated method stub
  }

}
