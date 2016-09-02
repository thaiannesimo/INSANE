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
import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.ui.rich.crosssection.model.DiscreteCrossSectionModel;
import br.ufmg.dees.insane.ui.rich.crosssection.view.DiscreteCrossSectionView;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import com.jogamp.opengl.GL;
import com.jogamp.opengl.GLAutoDrawable;

import java.awt.Point;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D.Double;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * The controller for the InternalInterfaceDiscreteCrossSection .
 * 
 * @author debora cordeiro
 * @since 2008
 *
 */
public class DiscreteCrossSectionController extends Controller {

  private DiscreteCrossSectionView view;

  private DiscreteCrossSectionModel model;

  private DiscretizationComposer discretizationComposer;

  private CentroidComposer centroidComposer;

  private MaterialPointComposer materialPointComposer;

  private GLAutoDrawable drawable;

  /**
   * The Constructor method for this class.
   * 
   * @param vs the {@link DiscreteCrossSectionView}
   */
  public DiscreteCrossSectionController(DiscreteCrossSectionView vs) {
    this.view = vs;

  }

  /** {@inheritDoc} */
  @Override
  public void add(Object obj) {
    // TODO Auto-generated method stub

  }

  /** {@inheritDoc} */
  @Override
  public void compose() {

    Iterator<Composable> it = this.getComposers().iterator();
    while (it.hasNext()) {
      Composable composable = it.next();
      if (composable.getVisualizable().isOn()) {
        composable.compose();
      }
    }

  }

  /** {@inheritDoc} */
  @Override
  public boolean contains(IPoint3d po) {
    // TODO Auto-generated method stub
    return false;
  }

  /** {@inheritDoc} */
  @Override
  public void display(GLAutoDrawable drawable) {
    this.drawable = drawable;
    GL gl = drawable.getGL();

    /* clear all pixels */
    gl.glClear(GL.GL_COLOR_BUFFER_BIT);
    gl.glClear(GL.GL_COLOR_BUFFER_BIT | GL.GL_DEPTH_BUFFER_BIT);
    gl.glDepthFunc(GL.GL_LEQUAL);
    gl.glEnable(GL.GL_DEPTH_TEST);

    Iterator<Composable> it = this.getComposers().iterator();
    while (it.hasNext()) {
      Composable composable = it.next();
      if (composable.getVisualizable().isOn()) {
        composable.display(drawable);
      }
    }

  }

  /** {@inheritDoc} */
  @Override
  public Object get(Point2D po) {
    // TODO Auto-generated method stub
    return null;
  }

  /** {@inheritDoc} */
  @Override
  public void init() {
    discretizationComposer = new DiscretizationComposer(view, this.model);
    this.getComposers().add(discretizationComposer);

    materialPointComposer = new MaterialPointComposer(view, this.model);
    this.getComposers().add(materialPointComposer);

    centroidComposer = new CentroidComposer(view, model);
    this.getComposers().add(centroidComposer);

  }

  /** {@inheritDoc} */
  @SuppressWarnings("unchecked")
  @Override
  public void fit() {
    ArrayList<IPoint3d> pointsList = ((ArrayList<IPoint3d>) model.getMap().get("Points"));

    double maxX = calculeMaxX(pointsList);
    double minX = calculeMinX(pointsList);
    double maxY = calculeMaxY(pointsList);
    double minY = calculeMinY(pointsList);

    // sets the appropriate scale
    double limX = 1.05 * Math.abs(maxX - minX);
    double limY = 1.05 * Math.abs(maxY - minY);
    double limZ = 50;
    double oX = 1.05 * maxX - limX / 2;
    double oY = 1.05 * maxX - limY / 2;
    double oZ = 0.0;

    this.view.getViewState().setLimits(oX, oY, oZ, limX, limY, limZ);
    this.view.getViewState().setLimitsHasChanged(true);

  }

  /** {@inheritDoc} */
  @Override
  public boolean isSelected() {
    // TODO Auto-generated method stub
    return false;
  }

  /** {@inheritDoc} */
  @Override
  public Point pick(Point p) {
    // TODO Auto-generated method stub
    return null;
  }

  /** {@inheritDoc} */
  @Override
  public void remove(Object obj) {
    // TODO Auto-generated method stub

  }

  /** {@inheritDoc} */
  @Override
  public void removeAll() {
    // TODO Auto-generated method stub

  }

  /** {@inheritDoc} */
  @Override
  public List<ArrayList<Object>> removeSelection() {
    // TODO Auto-generated method stub
    return null;
  }

  /** {@inheritDoc} */
  @Override
  public void selectAll() {
    // TODO Auto-generated method stub

  }

  /**
   * @return the view
   */
  @Override
  public DiscreteCrossSectionView getView() {
    return view;
  }

  /**
   * @param view the view to set
   */
  public void setView(DiscreteCrossSectionView view) {
    this.view = view;
  }

  /**
   * @return the model
   */
  public DiscreteCrossSectionModel getDiscreteCrossSectionModel() {
    return model;
  }

  /**
   * @param model the model to set
   */
  public void setModel(DiscreteCrossSectionModel model) {
    this.model = model;
    this.setBarycenter(computeBarycenter());
  }

  /**
   * @return the discretizationComposer
   */
  public DiscretizationComposer getDiscretizationComposer() {
    return discretizationComposer;
  }

  /**
   * @param discretizationComposer the discretizationComposer to set
   */
  public void setDiscretizationComposer(DiscretizationComposer discretizationComposer) {
    this.discretizationComposer = discretizationComposer;
  }

  /**
   * @return the materialPointComposer
   */
  public MaterialPointComposer getMaterialPointComposer() {
    return materialPointComposer;
  }

  /**
   * @param materialPointComposer the materialPointComposer to set
   */
  public void setMaterialPointComposer(MaterialPointComposer materialPointComposer) {
    this.materialPointComposer = materialPointComposer;
  }

  /**
   * @return the drawable
   */
  public GLAutoDrawable getDrawable() {
    return drawable;
  }

  /**
   * @param drawable the drawable to set
   */
  public void setDrawable(GLAutoDrawable drawable) {
    this.drawable = drawable;
  }

  /** {@inheritDoc} */
  @Override
  public Vertex computeBarycenter() {
    ArrayList<Vertex> vList = new ArrayList<Vertex>();
    for (int i = 0; i < this.model.getDiscreteDataStructure().getFacesList().size(); i++) {
      vList.add(new Vertex("",
          this.model.getDiscreteDataStructure().getFacesList().get(i).getValue("point")));
    }

    this.setBarycenter(ComputationalGeometry.barycentre(vList));

    return this.getBarycenter();
  }

  /** {@inheritDoc} */
  @Override
  public Double findMinMax() {
    // TODO Auto-generated method stub
    return null;
  }

  /**
   * Calculates the maxX.
   * 
   * @param pointList the points list.
   * @return maxX the maximum x.
   */
  public double calculeMaxX(ArrayList<IPoint3d> pointList) {
    double maxX = pointList.get(0).getX();
    for (int i = 0; i < pointList.size(); i++) {

      if (pointList.get(i).getX() >= maxX) {

        maxX = pointList.get(i).getX();

      } // end of if
    } // end of for
    return maxX;
  } // end of cauculeMaxX

  /**
   * Calculates the maxY.
   * 
   * @param pointList the points list.
   * @return maxY the maximum y.
   */
  public double calculeMaxY(ArrayList<IPoint3d> pointList) {
    double maxY = pointList.get(0).getY();
    for (int i = 0; i < pointList.size(); i++) {

      if (pointList.get(i).getY() >= maxY) {

        maxY = pointList.get(i).getY();

      } // end of if
    } // end of for
    return maxY;
  } // end of cauculeMaxY

  /**
   * Calculates the minX.
   * 
   * @param pointList the points list.
   * @return minX the minimum x.
   */
  public double calculeMinX(ArrayList<IPoint3d> pointList) {
    double minX = pointList.get(0).getX();
    for (int i = 0; i < pointList.size(); i++) {

      if (pointList.get(i).getX() <= minX) {

        minX = pointList.get(i).getX();

      } // end of if
    } // end of for

    return minX;
  } // end of cauculeMinX

  /**
   * Calculates the minY.
   * 
   * @param pointList the points list.
   * @return minY the minimum y.
   */
  public double calculeMinY(ArrayList<IPoint3d> pointList) {
    double minY = pointList.get(0).getY();
    for (int i = 0; i < pointList.size(); i++) {

      if (pointList.get(i).getY() <= minY) {

        minY = pointList.get(i).getY();

      } // end of if
    } // end of for

    return minY;
  } // end of cauculeMinY
}
