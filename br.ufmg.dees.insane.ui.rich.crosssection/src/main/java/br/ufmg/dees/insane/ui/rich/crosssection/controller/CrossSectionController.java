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
import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.visualizable.FaceVisualizable;
import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.ui.rich.crosssection.model.CrossSectionGeometricModel;
import br.ufmg.dees.insane.ui.rich.crosssection.model.GenericPolygonCrossSectionGeometricModel;
import br.ufmg.dees.insane.ui.rich.crosssection.model.RectangularCrossSectionGeometricModel;
import br.ufmg.dees.insane.ui.rich.crosssection.view.CrossSectionView;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import com.jogamp.opengl.GLAutoDrawable;

import java.awt.Point;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

/**
 * The controller for this application.
 * 
 * @author Penna, Samuel & Pitangueira, Roque & Cordeiro,Debora
 * @since April 2008
 */

public class CrossSectionController extends Controller {

  private CrossSectionView view;

  private CrossSectionGeometricModel model;

  private EdgesComposerCs edgesComposer;

  private FacesComposerCs facesComposer;

  private VertexComposerCs verticesComposer;

  private CentroidComposer centroidComposer;

  private GLAutoDrawable drawable;

  private NumberFormat numberFormat;

  private boolean showAxis = true;

  private boolean alreadyHasCs = false;

  /**
   * The constructor of this class.
   * 
   */
  public CrossSectionController() {
    setUpFormat();
  }

  /**
   * The constructor of this class.
   * 
   * @param vs the view.
   */
  public CrossSectionController(CrossSectionView vs) {
    this.view = vs;
    super.setView(vs);
    setUpFormat();

  }

  @Override
  public synchronized void init() {
    this.clearComposers();

    facesComposer = new FacesComposerCs(view, model);
    this.getComposers().add(facesComposer);

    ((FaceVisualizable) facesComposer.getVisualizable()).getColorBodyList().put("colorCrossSection",
        ((FaceVisualizable) facesComposer.getVisualizable()).getColor());

    edgesComposer = new EdgesComposerCs(view, model);
    this.getComposers().add(edgesComposer);

    verticesComposer = new VertexComposerCs(view, model);
    this.getComposers().add(verticesComposer);

    centroidComposer = new CentroidComposer(view, model);
    this.getComposers().add(centroidComposer);
  }

  /**
   * Sets an empty model in every composer.
   */
  public void clearCs() {
    // Setting an empty model in all composers
    CrossSectionGeometricModel clearCs = new GenericPolygonCrossSectionGeometricModel();
    this.setCrossSection(clearCs);
    this.getEdgesComposer().setCrossSection(clearCs);
    this.getVertexComposer().setCrossSection(clearCs);
    this.getFacesComposer().setCrossSection(clearCs);
    this.getCentroidComposer().setCrossSection(clearCs);

    // Clearing the draw lists
    removeAll();
  }

  @Override
  public IView getView() {
    return this.view;
  }

  /**
   * The method get LearnView .
   * 
   * @param newView a new LearnView
   */
  public void setView(CrossSectionView newView) {
    this.view = newView;
  }

  @Override
  public void setView(IView view) {
    this.view = (CrossSectionView) view;
  }

  @Override
  public void add(Object arg0) {
    // TODO Auto-generated method stub

  }

  /**
   * The method setUpFormat.
   */
  private void setUpFormat() {
    numberFormat = NumberFormat.getNumberInstance(Locale.UK);
    numberFormat.setMaximumFractionDigits(10);
  }

  @Override
  public void compose() {

    Iterator<Composable> it = this.getComposers().iterator();
    while (it.hasNext()) {
      Composable composable = it.next();
      if (composable.getVisualizable().isOn()) {
        composable.compose();
      }
    }

  } // end of compose

  @Override
  public boolean contains(IPoint3d arg0) {
    // TODO Auto-generated method stub
    return false;
  }

  @Override
  public void display(GLAutoDrawable drawable) {
    this.drawable = drawable;

    // computeBarycenter();

    /* clear all pixels */
    // gl.glClear(GL.GL_COLOR_BUFFER_BIT);
    // gl.glClear(GL.GL_COLOR_BUFFER_BIT | GL.GL_DEPTH_BUFFER_BIT);
    // gl.glDepthFunc(GL.GL_LEQUAL);
    // gl.glEnable(GL.GL_DEPTH_TEST);

    Iterator<Composable> it = this.getComposers().iterator();
    while (it.hasNext()) {
      Composable composable = it.next();
      if (composable.getVisualizable().isOn()) {
        composable.display(drawable);
      }
    }
    if (showAxis) {
      //does nothing
    }
  }

  
  
  @Override
  public synchronized Rectangle2D.Double findMinMax() {
    RectangularCrossSectionGeometricModel cS = (RectangularCrossSectionGeometricModel) this.model;
    double yMin = cS.getH() - (1.0 / 100) * cS.getB();
    double yMax = cS.getH() + (1.0 / 100) * cS.getB();
    double xMin = cS.getB() - (1.0 / 100) * cS.getB();
    double xMax = cS.getB() + (1.0 / 100) * cS.getB();
    Rectangle2D.Double limits = new Rectangle2D.Double(xMin, yMin, xMax, yMax);
    return limits;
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
    Iterator<Composable> it = this.getComposers().iterator();
    while (it.hasNext()) {
      Composable composable = it.next();
      composable.removeAll();
    }
  }

  @Override
  public List<ArrayList<Object>> removeSelection() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void selectAll() {
    Iterator<Composable> it = this.getComposers().iterator();
    while (it.hasNext()) {
      it.next().selectAll();
    }
  }

  @Override
  public HalfEdgeDataStructure getModel() {
    return model.getDataStructure();
  }

  @Override
  public void setModel(HalfEdgeDataStructure dataStructure) {
    this.model.setDataStructure(dataStructure);

    Iterator<Composable> it = this.getComposers().iterator();
    while (it.hasNext()) {
      Composable composable = it.next();
      if (composable.getVisualizable().isOn()) {
        composable.setDataStructure(dataStructure);
      }
    }
  }

  /**
   * Returns the crossSection.
   * @return the crossSection
   */
  public CrossSectionGeometricModel getCrossSection() {
    return model;
  }

  /**
   * Sets the crossSection.
   * @param model the crossSection to set
   */
  public void setCrossSection(CrossSectionGeometricModel model) {
    this.model = model;
  }

  /**
   * Returns the drawable.
   * @return the drawable
   */
  public GLAutoDrawable getDrawable() {
    return drawable;
  }

  /**
   * Sets the drawable.
   * @param drawable the drawable to set
   */
  public void setDrawable(GLAutoDrawable drawable) {
    this.drawable = drawable;
  }

  @Override
  public Vertex computeBarycenter() {
    ArrayList<Vertex> vList = new ArrayList<Vertex>();
    for (int i = 0; i < this.model.getAllPointsList().size(); i++) {
      vList.add(new Vertex("", this.model.getAllPointsList().get(i)));
    }

    this.setBarycenter(ComputationalGeometry.barycentre(vList));

    return this.getBarycenter();
  }

  /**
   * Returns the edgesComposer.
   * @return the edgesComposer
   */
  public EdgesComposerCs getEdgesComposer() {
    return edgesComposer;
  }

  /**
   * Sets the edgesComposer.
   * @param edgesComposer the edgesComposer to set
   */
  public void setEdgesComposer(EdgesComposerCs edgesComposer) {
    this.edgesComposer = edgesComposer;
  }

  /**
   * Returns the facesComposer.
   * @return the facesComposer
   */
  public FacesComposerCs getFacesComposer() {
    return facesComposer;
  }

  /**
   * Sets the facesComposer.
   * @param facesComposer the facesComposer to set
   */
  public void setFacesComposer(FacesComposerCs facesComposer) {
    this.facesComposer = facesComposer;
  }

  /**
   * Returns the verticesComposer.
   * @return the verticesComposer
   */
  public VertexComposerCs getVertexComposer() {
    return verticesComposer;
  }

  /**
   * Sets the verticesComposer.
   * @param verticesComposer the verticesComposer to set
   */
  public void setVertexComposer(VertexComposerCs verticesComposer) {
    this.verticesComposer = verticesComposer;
  }

  /**
   * Returns the showAxis.
   * @return the showAxis
   */
  public boolean isShowAxis() {
    return showAxis;
  }

  /**
   * Sets the showAxis.
   * @param showAxis the showAxis to set
   */
  public void setShowAxis(boolean showAxis) {
    this.showAxis = showAxis;
  }

  /**
   * Returns the alreadyHasCS.
   * @return the alreadyHasCS
   */
  public boolean isAlreadyHasCs() {
    return alreadyHasCs;
  }

  /**
   * Sets the alreadyHasCS.
   * @param alreadyHasCs the alreadyHasCS to set
   */
  public void setAlreadyHasCs(boolean alreadyHasCs) {
    this.alreadyHasCs = alreadyHasCs;
  }

  /**
   * Returns the centroidComposer.
   * @return the centroidComposer
   */
  public CentroidComposer getCentroidComposer() {
    return centroidComposer;
  }

  /**
   * Sets he centroidComposer.
   * @param centroidComposer the centroidComposer to set
   */
  public void setCentroidComposer(CentroidComposer centroidComposer) {
    this.centroidComposer = centroidComposer;
  }

}
