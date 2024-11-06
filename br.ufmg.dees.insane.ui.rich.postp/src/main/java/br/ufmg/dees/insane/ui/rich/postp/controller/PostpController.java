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
import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.model.postp.PostpModel;
import br.ufmg.dees.insane.ui.rich.postp.GeneralInternalInterfacePostp;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpView;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import com.jogamp.opengl.GLAutoDrawable;

import java.awt.Point;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;

/**
 * The controller for this application.
 * 
 * @author Penna, Samuel & Pitangueira, Roque
 * @since April 2008
 */

public class PostpController extends Controller {

  private PostpView view;

  private HalfEdgeDataStructure model;
  private PostpModel postpModel;
  private LinkedList<Vertex> vertices;
  // private LinkedList<Vertex> gaussVertex;

  private RestraintsComposer restraintsComposer;
  private RestraintsStateComposer restraintsStateComposer;
  private FacesComposer facesComposer;
  private LayersComposer layersComposer;
  private MaterialsComposer materialsComposer;
  private FacesStateComposer facesStateComposer;
  private ContoursNodalResultsComposer contoursNodalResultsComposer;
  private ContoursNodalLayersResultsComposer contoursNodalLayersResultsComposer;
  private ContoursElementLayersResultsComposer contoursElementsLayersResultsComposer;
  private ContoursElementResultsComposer contoursElementsResultsComposer;
  private DiagramsComposer diagramsComposer;
  private InfluenceLineComposer influenceLineComposer;
  // private NodalLoadsComposer nodalLoadsComposer;
  private EdgesComposer edgesComposer;
  private EdgesStateComposer edgesStateComposer;
  private BoundaryEdgesComposer boundaryComposer;
  private VerticesComposer verticesComposer;
  private VerticesStateComposer verticesStateComposer;
  private DegenerationComposer degenerationComposer;
  private CrackDirectionComposer crackDirectionComposer;
  private ModalAnalysisComposer modalAnalysisComposer;
  // private ElementValuesComposer elementValuesComposer;
  // private MeshTriangleComposer meshTriangleComposer;
  private ScaleColorsComposer scaleColorsComposer;
  private CrackPathComposer crackPathComposer;

  private ArrayList<Vertex> visibleVerticesList = new ArrayList<Vertex>();
  private ArrayList<Face> visibleFacesList = new ArrayList<Face>();
  private ArrayList<Edge> visibleEdgesList = new ArrayList<Edge>();

  private String key = "";
  private String keyDiagram = "";
  private LinkedList<Double> resLimits = new LinkedList<Double>();

  private GeneralInternalInterfacePostp intFrame;

  private NumberFormat numberFormat;

  /**
   * The Default Constructor.
   */
  public PostpController() {
    setUpFormat();
  }

  /**
   * The constructor of this class.
   * 
   * @param vs The view of this class.
   */
  public PostpController(PostpView vs) {
    this.view = vs;
    setUpFormat();

  }

  @Override
  public synchronized void init() {
    this.clearComposers();

    restraintsComposer = new RestraintsComposer(this.view, this.model);
    this.addComposer(restraintsComposer);

    restraintsStateComposer = new RestraintsStateComposer(this.view, this.model);
    this.addComposer(restraintsStateComposer);

    facesComposer = new FacesComposer(this.view, this.model);
    this.addComposer(facesComposer);

    layersComposer = new LayersComposer(this.view, this.model);
    this.addComposer(layersComposer);

    materialsComposer = new MaterialsComposer(this.view, this.model);
    this.addComposer(materialsComposer);

    contoursNodalResultsComposer = new ContoursNodalResultsComposer(this.view, this.model);
    this.addComposer(contoursNodalResultsComposer);

    contoursNodalLayersResultsComposer = new ContoursNodalLayersResultsComposer(this.view, this.model);
    this.addComposer(contoursNodalLayersResultsComposer);

    contoursElementsLayersResultsComposer = new ContoursElementLayersResultsComposer(this.view, this.model);
    this.addComposer(contoursElementsLayersResultsComposer);

    contoursElementsResultsComposer = new ContoursElementResultsComposer(this.view, this.model);
    this.addComposer(contoursElementsResultsComposer);

    diagramsComposer = new DiagramsComposer(this.view, this.model);
    this.addComposer(diagramsComposer);

    influenceLineComposer = new InfluenceLineComposer(this.view, this.postpModel);
    this.addComposer(influenceLineComposer);

    edgesComposer = new EdgesComposer(this.view, this.model);
    this.addComposer(edgesComposer);
    
//    boundaryComposer = new BoundaryEdgesComposer(this.view, this.model);
//    this.addComposer(boundaryComposer);

    verticesComposer = new VerticesComposer(this.view, this.model);
    this.addComposer(verticesComposer);

    modalAnalysisComposer = new ModalAnalysisComposer(this.view, this.model);
    modalAnalysisComposer.reset();
    this.addComposer(modalAnalysisComposer);

    degenerationComposer = new DegenerationComposer(this.view, this.model);
    this.addComposer(degenerationComposer);
    
    crackDirectionComposer = new CrackDirectionComposer(this.view, this.model);
    this.addComposer(crackDirectionComposer);


    // nodalLoadsComposer = new NodalLoadsComposer(this.view, this.model);
    // this.addComposer(nodalLoadsComposer);

    // elementValuesComposer = new ElementValuesComposer(this.view,
    // this.modelFemMesh);
    // this.addComposer(elementValuesComposer);

    facesStateComposer = new FacesStateComposer(this.view, this.model);
    this.addComposer(facesStateComposer);

    edgesStateComposer = new EdgesStateComposer(this.view, this.model);
    this.addComposer(edgesStateComposer);

    verticesStateComposer = new VerticesStateComposer(this.view, this.model);
    this.addComposer(verticesStateComposer);

    scaleColorsComposer = new ScaleColorsComposer(this.view, this.model);
    this.addComposer(scaleColorsComposer);

    crackPathComposer = new CrackPathComposer(this.view, this.model);
    this.addComposer(crackPathComposer);
  }

  @Override
  public IView getView() {
    return this.view;
  }

  @Override
  public void add(Object arg0) {
    // TODO Auto-generated method stub

  }

  /**
   * Set up the format.
   */
  private void setUpFormat() {
    numberFormat = NumberFormat.getNumberInstance(Locale.UK);
    numberFormat.setMaximumFractionDigits(10);
  }

  @Override
  public void compose() {

    boolean temp = true;
    boolean reset = false;
    if (this.view.getViewState().isInAction()) {
      temp = this.view.getViewState().getEdgeVisualizable().isOn();
      this.view.getViewState().getEdgeVisualizable().setIsOn(true);
      reset = true;
    }

    Iterator<Composable> it = this.getComposers().iterator();
    while (it.hasNext()) {
      Composable composable = it.next();
      if (composable.getVisualizable().isOn()) {
        composable.compose();
      }
    }

    if (reset) {
      this.view.getViewState().getEdgeVisualizable().setIsOn(temp);
      reset = false;
    }

  }

  @Override
  public synchronized void display(GLAutoDrawable drawable) {
    boolean temp = true;
    boolean reset = false;
    if (this.view.getViewState().isInAction()) {
      temp = this.view.getViewState().getEdgeVisualizable().isOn();
      this.view.getViewState().getEdgeVisualizable().setIsOn(true);
      reset = true;
    }

    // axisDrawGlobal(drawable);
    Iterator<Composable> it = this.getComposers().iterator();
    while (it.hasNext()) {
      Composable composable = it.next();
      if (composable.getVisualizable().isOn()) {
        composable.display(drawable);
      }
    }

    if (reset) {
      this.view.getViewState().getEdgeVisualizable().setIsOn(temp);
      reset = false;
    }

  }

  @Override
  public void fit() {
    Rectangle2D.Double limits = findMinMax();

    double maxX = limits.width;
    double minX = limits.x;
    double maxY = limits.height;
    double minY = limits.y;

    // sets the appropriate scale
    double limX = 1.05 * Math.abs(maxX - minX);
    if (limX < 1) {
      limX = 1;
    }
    double limY = 1.05 * Math.abs(maxY - minY);
    double limZ = 50 * limX;
    double oX = 0.0;
    double oY = 0.0;
    double oZ = 0.0;

    this.view.getViewState().setLimits(oX, oY, oZ, limX, limY, limZ);
    ((IView) this.view).getDrawingArea().setLimits(oX, oY, oZ, limX, limY, limZ);
    this.view.getViewState().setLimitsHasChanged(true);

  }

  @Override
  public synchronized Rectangle2D.Double findMinMax() {
    IMatrix pt = new IMatrix(1, 4);

    double xMin = ((vertices.get(0)).getCoords()).getX();
    double yMin = ((vertices.get(0)).getCoords()).getY();
    double xMax = ((vertices.get(0)).getCoords()).getX();
    double yMax = ((vertices.get(0)).getCoords()).getY();

    for (int i = 0; i < vertices.size(); i++) {
      pt.setElement(0, 0, ((vertices.get(i)).getCoords()).getX());
      pt.setElement(0, 1, ((vertices.get(i)).getCoords()).getY());
      pt.setElement(0, 2, ((vertices.get(i)).getCoords()).getZ());
      pt.setElement(0, 3, 1);

      if (pt.getElement(0, 0) <= xMin) {
        xMin = pt.getElement(0, 0);
      }
      if (pt.getElement(0, 1) <= yMin) {
        yMin = pt.getElement(0, 1);
      }
      if (pt.getElement(0, 0) >= xMax) {
        xMax = pt.getElement(0, 0);
      }
      if (pt.getElement(0, 1) >= yMax) {
        yMax = pt.getElement(0, 1);
      }
    }
    yMin -= 0.000005;
    yMax += 0.000005;
    xMin -= 0.000005;
    xMax += 0.000005;

    Rectangle2D.Double limits = new Rectangle2D.Double(xMin, yMin, xMax, yMax);
    return limits;
  }

  @Override
  public boolean contains(IPoint3d arg0) {
    // TODO Auto-generated method stub
    return false;
  }

  @Override
  public Object get(Point2D arg0) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public boolean isSelected() {
    // TODO Auto-generated method stub
    return false;
  }

  @Override
  public Point pick(Point arg0) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void remove(Object arg0) {
    // TODO Auto-generated method stub

  }

  @Override
  public void removeAll() {
    // TODO Auto-generated method stub

  }

  /**
   * Select the object with the specified point.
   * 
   * @param p the specified point.
   */
  public void select(Point2D p) {

  }

  @Override
  public void selectAll() {
    // TODO Auto-generated method stub

  }

  @Override
  public void setView(IView view) {
    this.view = (PostpView) view;
  }

  /**
   * Return the HalfEdgeDataStructure.
   * 
   * @return the model the HalfEdgeDataStructure.
   */
  public HalfEdgeDataStructure getModel() {
    return model;
  }

  /**
   * The method set the half-edge models of this controller.
   * 
   * @param model model.
   */
  public synchronized void setModel(HalfEdgeDataStructure model) {
    this.model = model;
    Iterator<Composable> it = this.getComposers().iterator();
    while (it.hasNext()) {
      Composable composable = it.next();
      if (composable.getVisualizable().isOn()) {
        composable.setDataStructure(model);
      }
    }
    // this.gaussVertex = modelDegenerationMesh.getVerticesList();
    this.vertices = model.getVerticesList();
    this.setBarycenter(ComputationalGeometry.barycentre(this.vertices));
    this.init();
  }

  /**
   * Returns the intFrame.
   * @return the intFrame
   */
  public GeneralInternalInterfacePostp getIntFrame() {
    return intFrame;
  }

  /**
   * Sets the intFrame.
   * @param intFrame the intFrame to set
   */
  public void setIntFrame(GeneralInternalInterfacePostp intFrame) {
    this.intFrame = intFrame;
  }

  @Override
  public void clearComposers() {
    this.getComposers().clear();
  }

  @Override
  public void addComposer(Composable c) {
    this.getComposers().add(c);
  }

  @Override
  public void removeComposer(String label) {
    Iterator<Composable> it = this.getComposers().iterator();
    while (it.hasNext()) {
      Composable c = it.next();
      if (c.getLabel().trim().equals(label)) {
        this.getComposers().remove(c);
        break;
      }
    }
  }

  /**
   * The method return the getFacesComposer.
   * 
   * @return the facesComposer
   */
  public FacesComposer getFacesComposer() {
    return facesComposer;
  }

  /**
   * The method sets the FacesComposer.
   * 
   * @param facesComposer the facesComposer to set
   */
  public void setFacesComposer(FacesComposer facesComposer) {
    this.facesComposer = facesComposer;
  }

  /**
   * The method return the getKey.
   * 
   * @return the key
   */
  public String getKey() {
    return key;
  }

  /**
   * The method sets the String.
   * 
   * @param key the key to set
   */
  public void setKey(String key) {
    this.key = key;
  }

  /**
   * The method return the getResLimits.
   * 
   * @return the resLimits
   */
  public LinkedList<Double> getResLimits() {
    return resLimits;
  }

  /**
   * The method sets the LinkedList.
   * 
   * @param resLimits the resLimits to set
   */
  public void setResLimits(LinkedList<Double> resLimits) {
    this.resLimits = resLimits;
  }

  /**
   * Returns the visibleVerticesList.
   * @return the visibleVerticesList
   */
  public ArrayList<Vertex> getVisibleVerticesList() {
    return visibleVerticesList;
  }

  /**
   * Sets the visibleVerticesList.
   * @param visibleVerticesList the visibleVerticesList to set
   */
  public void setVisibleVerticesList(ArrayList<Vertex> visibleVerticesList) {
    this.visibleVerticesList = visibleVerticesList;
  }

  /**
   * Returns the visibleFacesList.
   * @return the visibleFacesList
   */
  public ArrayList<Face> getVisibleFacesList() {
    return visibleFacesList;
  }

  /**
   * Sets the visibleFacesList.
   * @param visibleFacesList the visibleFacesList to set
   */
  public void setVisibleFacesList(ArrayList<Face> visibleFacesList) {
    this.visibleFacesList = visibleFacesList;
  }

  /**
   * Returns the visibleEdgesList.
   * @return the visibleEdgesList
   */
  public ArrayList<Edge> getVisibleEdgesList() {
    return visibleEdgesList;
  }

  /**
   * Sets the visibleEdgesList.
   * @param visibleEdgesList the visibleEdgesList to set
   */
  public void setVisibleEdgesList(ArrayList<Edge> visibleEdgesList) {
    this.visibleEdgesList = visibleEdgesList;
  }

  /**
   * Return the String.
   * 
   * @return the keyDiagram the String.
   */
  public String getKeyDiagram() {
    return keyDiagram;
  }

  /**
   * Set the String to keyDiagram.
   * 
   * @param keyDiagram the keyDiagram to set
   */
  public void setKeyDiagram(String keyDiagram) {
    this.keyDiagram = keyDiagram;
  }

  @Override
  public Vertex computeBarycenter() {
    this.setBarycenter(ComputationalGeometry.barycentre(this.vertices));
    return this.getBarycenter();
  }

  @Override
  public List<ArrayList<Object>> removeSelection() {
    // TODO Auto-generated method stub
    return null;
  }

  /**
   * Return the ModalAnalysisComposer.
   * 
   * @return the modalAnalysisComposer the ModalAnalysisComposer.
   */
  public ModalAnalysisComposer getModalAnalysisComposer() {
    return modalAnalysisComposer;
  }

  /**
   * Set the ModalAnalysisComposer to modalAnalysisComposer.
   * 
   * @param modalAnalysisComposer the modalAnalysisComposer to set
   */
  public void setModalAnalysisComposer(ModalAnalysisComposer modalAnalysisComposer) {
    this.modalAnalysisComposer = modalAnalysisComposer;
  }

  /**
   * getPostpModel.
   * @return postpmodel.
   */
  public PostpModel getPostpModel() {
    return postpModel;
  }

  /**
   * Sets postpModel.
   * @param postpModel postpmodel
   */
  public void setPostpModel(PostpModel postpModel) {
    this.postpModel = postpModel;
  }

  // /**
  // * @param dr GLAutoDrawable.
  // */
  // private void axisDrawGlobal(GLAutoDrawable dr) {
  // GL gl = dr.getGL();
  //
  // // getting delta value
  // IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
  // Point auxView = this.view.getDrawingAreaJogl().getViewUnity(aux);
  // Point auxView2 = new Point(auxView.x + 10, auxView.y + 10);
  // IPoint3d aux2 = new
  // IPoint3d(this.view.getDrawingAreaJogl().getWorldUnity(auxView2));
  // double deltaY = 35.0 * aux2.distance(aux);
  // double deltaX = 1.2 * deltaY / 35.0;
  //
  // // getting delta value
  // aux = new IPoint3d(this.view.getDrawingAreaJogl().getWidth(), 0.0, 0.0);
  // auxView = this.view.getDrawingAreaJogl().getViewUnity(aux);
  // auxView2 = new Point(0, 0);
  // aux2 = new
  // IPoint3d(this.view.getDrawingAreaJogl().getWorldUnity(auxView2));
  // double width = aux2.getX();
  //
  // // getting delta value
  // aux = new IPoint3d(0.0, this.view.getDrawingAreaJogl().getHeight(), 0.0);
  // auxView = this.view.getDrawingAreaJogl().getViewUnity(aux);
  // auxView2 = new Point(0, 0);
  // aux2 = new
  // IPoint3d(this.view.getDrawingAreaJogl().getWorldUnity(auxView2));
  // double heigth = aux2.getY();
  //
  // double delta = 2 * deltaX;
  //
  // double positionX = 0.97 * width;
  // double positionY = -0.94 * heigth;
  // double positionZ = this.view.getDrawingAreaJogl().getLimits()[4];
  //
  // GLU glu = new GLU();
  // gl.glEnable(GL.GL_LIGHT0);
  // gl.glEnable(GL.GL_LIGHTING); // Enable Lighting
  // gl.glEnable(GL.GL_COLOR_MATERIAL);
  //
  // GLUquadric quadric = glu.gluNewQuadric();
  // glu.gluQuadricTexture(quadric, true);
  //
  // gl.glPushMatrix();
  // gl.glLoadIdentity();
  //
  // // X AXIS
  // // draw Cone
  // gl.glColor3d(0.0, 0.0, 1.0);
  //
  // gl.glPushMatrix();
  // gl.glTranslated(positionX + deltaX, positionY, positionZ);
  // gl.glRotated(90.0, 0.0, 1.0, 0.0);
  // glu.gluCylinder(quadric, 0.1 * delta, 0.0, 0.5 * delta, 12, 3);
  // gl.glPopMatrix();
  //
  // // draw Cylinder
  // gl.glPushMatrix();
  // gl.glTranslated(positionX, positionY, positionZ);
  // gl.glRotated(90.0, 0.0, 1.0, 0.0);
  // glu.gluCylinder(quadric, 0.05 * delta, 0.05 * delta, 0.5 * delta, 12, 3);
  // gl.glPopMatrix();
  //
  // // Y AXIS
  // // draw Cone
  // gl.glColor3d(1.0, 0.0, 0.0);
  //
  // gl.glPushMatrix();
  // gl.glTranslated(positionX, positionY + deltaX, positionZ);
  // gl.glRotated(-90.0, 1.0, 0.0, 0.0);
  // glu.gluCylinder(quadric, 0.1 * delta, 0.0, 0.5 * delta, 12, 3);
  // gl.glPopMatrix();
  //
  // // draw Cylinder
  // gl.glPushMatrix();
  // gl.glTranslated(positionX, positionY, positionZ);
  // gl.glRotated(-90.0, 1.0, 0.0, 0.0);
  // glu.gluCylinder(quadric, 0.05 * delta, 0.05 * delta, 0.5 * delta, 12, 3);
  // gl.glPopMatrix();
  //
  // // Z AXIS
  // // draw Cone
  // gl.glColor3d(0.0, 1.0, 0.0);
  //
  // gl.glPushMatrix();
  // gl.glTranslated(positionX - 0.375 * deltaX, positionY - 0.55 * deltaX,
  // positionZ);
  // gl.glRotated(-45.0, 0.0, 1.0, 0.0);
  // gl.glRotated(45.0, 1.0, 0.0, 0.0);
  // glu.gluCylinder(quadric, 0.1 * delta, 0.0, 0.5 * delta, 12, 3);
  // gl.glPopMatrix();
  //
  // // draw Cylinder
  // gl.glPushMatrix();
  // gl.glTranslated(positionX, positionY, positionZ - 1.5 * deltaX);
  // gl.glRotated(-45.0, 0.0, 1.0, 0.0);
  // gl.glRotated(45.0, 1.0, 0.0, 0.0);
  // glu.gluCylinder(quadric, 0.05 * delta, 0.05 * delta, 0.5 * delta, 12, 3);
  // gl.glPopMatrix();
  //
  // gl.glPopMatrix();
  // gl.glEnable(GL.GL_DEPTH_TEST);
  //
  // gl.glDisable(GL.GL_LIGHT0); // Enable Default Light
  // gl.glDisable(GL.GL_LIGHTING); // Enable Lighting
  //
  // }

}
