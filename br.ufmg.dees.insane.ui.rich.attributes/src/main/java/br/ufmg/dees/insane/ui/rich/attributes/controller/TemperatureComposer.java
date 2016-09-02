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
package br.ufmg.dees.insane.ui.rich.attributes.controller;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.draw.Draw;
import br.ufmg.dees.insane.commons.draw.TemperatureDraw;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.visualizable.TemperatureVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.ui.rich.attributes.view.AttributesView;
import br.ufmg.dees.insane.ui.rich.attributes.view.AttributesViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.loads.DomainLoad;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.loads.Loading;

import com.jogamp.opengl.GL2;
import com.jogamp.opengl.GLAutoDrawable;

import java.awt.Point;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.ListIterator;

/**
 * The class compose the nodal loads.
 * 
 * @author Samuel Silva Penna,Debora Coelho Cordeiro, Fernanda Mello, Tulio
 *         Antunes
 * @since 13 November 2009 Last Update: December 2012.
 */
public class TemperatureComposer implements Composable {

  private IView view;
  private ArrayList<Draw> temperatureDraw = new ArrayList<Draw>();
  private AttributesViewState attributesViewState;
  private LinkedList<Edge> edges;
  private TemperatureVisualizable temperatureVisualizable;
  private Combinable combinable;

  /**
   * The Constructor method for this class.
   */
  public TemperatureComposer() {

  }

  /**
   * The Constructor method for this class.
   * 
   * @param view The view
   * @param model the model
   */
  public TemperatureComposer(IView view, HalfEdgeDataStructure model) {
    this.view = view;
    this.combinable = ((InternalInterface) ((AttributesView) view).getParent()).getCombinable();
    this.edges = model.getEdgesList();

    try {
      this.attributesViewState = ((AttributesViewState) view.getViewState());
      this.temperatureVisualizable = attributesViewState.getTemperatureVisualizable();

    } catch (ClassCastException e) {
      this.attributesViewState = ((AttributesViewState) view.getViewState());
      this.temperatureVisualizable = attributesViewState.getTemperatureVisualizable();
    }

  }

  /** {@inheritDoc} */

  public void compose() {
    // if (this.nodalLoadVisualizable.isOn() &&
    // !this.viewState.isInAction()) {
    // if (((MeshJOGLPrepController) ((IViewJOGL)
    // view).getControllerJOGL()).getVisibleVerticesList().size() == 0) {
    // restraintsCompose();
    // } else {
    // restraintsComposeSelection();
    // }
    // }
    if (this.temperatureVisualizable.isOn()) {
      temperatureCompose();
    }

  }

  /**
   * The method compose the NODAL LOADS.
   */
  private void temperatureCompose() {
    try {

      LoadCombination loadCombinationUtil = null;
      // the directions

      for (int f = 0; f < combinable.getLoadCombinations().size(); f++) {
        if (combinable.getLoadCombinations().get(f).getLabel()
            .equals(((AttributesViewState) view.getViewState()).getVisibleLoadCombination())) {
          loadCombinationUtil = combinable.getLoadCombinations().get(f);
          temperatureDraw = new ArrayList<Draw>();
          for (int u = 0; u < loadCombinationUtil.getLoadCasesList().size(); u++) {
            Loading loading;
            if (((AttributesViewState) view.getViewState()).getVisibleLoads()
                .get(loadCombinationUtil.getLabel())
                .contains(loadCombinationUtil.getLoadCasesList().get(u).getLabel())) {
              loading = loadCombinationUtil.getLoadCasesList().get(u).getLoading();

              HashMap<String, ArrayList<DomainLoad>> map = loading.getElementLoads();
              ArrayList<String> list = new ArrayList<String>();
              list.addAll(map.keySet());

              // for (int j = 0; j < list.size(); j++) {
              // edges.add(view.getControllerJOGL().getDataStructure().getEdge(list.get(j)));
              // }

              Edge edge = new Edge();

              Iterator<Edge> itr = this.edges.iterator();
              while (itr.hasNext()) {
                edge = itr.next();

                // rotation matrix
                double[][] m = {
                    { edge.getVStart().getCoords().getX(), edge.getVStart().getCoords().getY(),
                        edge.getVStart().getCoords().getZ() },
                    { edge.getVEnd().getCoords().getX(), edge.getVEnd().getCoords().getY(),
                        edge.getVEnd().getCoords().getZ() } };
                IMatrix matrix = new IMatrix(m);
                IMatrix rot = combinable.getRotationMatrix(matrix);

                // loads of the current edge

                IPoint3d vo = new IPoint3d(
                    (edge.getVStart().getCoords().getX() + edge.getVEnd().getCoords().getX()) / 2,
                    (edge.getVStart().getCoords().getY() + edge.getVEnd().getCoords().getY()) / 2,
                    (edge.getVStart().getCoords().getZ() + edge.getVEnd().getCoords().getZ()) / 2);

                double ts = 0.0;
                double tm = 0.0;
                double ti = 0.0;

                if (edge.getValues().containsKey("Temperature-Ts")) {
                  ts = (Double) edge.getValue("Temperature-Ts");
                }

                if (edge.getValues().containsKey("Temperature-Tm")) {
                  tm = (Double) edge.getValue("Temperature-Tm");
                }

                if (edge.getValues().containsKey("Temperature-Ti")) {
                  ti = (Double) edge.getValue("Temperature-Ti");
                }

                // TS
                if (ts != 0.0) {
                  TemperatureDraw draw = new TemperatureDraw.DXP(vo, view, null, rot);
                  draw.setRepresents(edges);
                  draw.setOrientation(1);
                  draw.setLabelOn(false);
                  temperatureDraw.add(draw);
                }

                // TM
                if (tm != 0.0) {
                  TemperatureDraw draw = new TemperatureDraw.DXP(vo, view, null, rot);
                  draw.setRepresents(edges);
                  draw.setOrientation(1);
                  draw.setLabelOn(false);
                  temperatureDraw.add(draw);
                }

                // TI
                if (ti != 0.0) {
                  TemperatureDraw draw = new TemperatureDraw.DXP(vo, view, null, rot);
                  draw.setRepresents(edges);
                  draw.setOrientation(1);
                  draw.setLabelOn(false);
                  temperatureDraw.add(draw);
                }

              }

            }
          }

        }
      }

    } catch (Exception e) {

    }

  }

  /** {@inheritDoc} */
  public void display(GLAutoDrawable dr) {
    if (!(this.view.getViewState().isInAction())) {
      GL2 gl = dr.getGL().getGL2();
      // Draws supports
      Draw draw;
      ListIterator<Draw> sts = temperatureDraw.listIterator();

      while (sts.hasNext()) {
        draw = sts.next();
        draw.draw(gl);
      }
    }
  }

  /** {@inheritDoc} */
  public void select(Point arg0) {
    // TODO Auto-generated method stub
  }

  /** {@inheritDoc} */
  public void selectAll() {

  }

  /** {@inheritDoc} */
  public boolean contains(IPoint3d arg0) {
    // TODO Auto-generated method stub
    return false;
  }

  /** {@inheritDoc} */
  public void deSelectAll() {
    // TODO Auto-generated method stub
  }

  /** {@inheritDoc} */
  public void unSelectAll() {
    // TODO Auto-generated method stub

  }

  /** {@inheritDoc} */
  public void removeAll() {
    // TODO Auto-generated method stub
  }

  /** {@inheritDoc} */
  public HalfEdgeDataStructure getDataStructure() {
    // TODO Auto-generated method stub
    return null;
  }

  /** {@inheritDoc} */
  public void setDataStructure(HalfEdgeDataStructure dataStructure) {
    // TODO Auto-generated method stub
  }

  /** {@inheritDoc} */
  public void select(IPoint3d p) {
    // TODO Auto-generated method stub
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.commons.controller.Composable#getLabel()
   * @return label
   */
  public String getLabel() {
    // TODO Auto-generated method stub
    return null;
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.commons.controller.Composable#isOn()
   * @return true or false
   */
  public boolean isOn() {
    // TODO Auto-generated method stub
    return false;
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.commons.controller.Composable#setIsOn(boolean)
   * @param isOn true or false
   */
  public void setIsOn(boolean isOn) {
    // TODO Auto-generated method stub

  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.commons.controller.Composable#setVisualizable(br.ufmg.dees.insane.commons.visualizable.Visualizable)
   * @param visualizable visualizable
   */
  public void setVisualizable(Visualizable visualizable) {
    this.temperatureVisualizable = (TemperatureVisualizable) visualizable;
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.commons.controller.Composable#getVisualizable()
   * @return visualizable
   */
  public Visualizable getVisualizable() {

    return temperatureVisualizable;
  }

}
