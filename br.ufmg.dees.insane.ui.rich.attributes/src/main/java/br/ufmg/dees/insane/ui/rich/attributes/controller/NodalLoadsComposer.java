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

import br.ufmg.dees.insane.analysismodel.Plate;
import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.draw.Draw;
import br.ufmg.dees.insane.commons.draw.NodalLoadDraw;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.visualizable.NodalLoadVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.ui.rich.attributes.view.AttributesView;
import br.ufmg.dees.insane.ui.rich.attributes.view.AttributesViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.loads.Loading;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;

import com.jogamp.opengl.GL2;
import com.jogamp.opengl.GLAutoDrawable;

import java.awt.Point;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.ListIterator;

/**
 * The class compose the edges.
 * 
 * @author Samuel Silva Penna, Leandro Lopes da Silva
 * @since September 2007
 */
public class NodalLoadsComposer implements Composable {

  private IView view;
  private ArrayList<Draw> nodalLoadsDraw = new ArrayList<Draw>();
  private AttributesViewState attributesViewState;
  private LinkedList<Vertex> vertices;
  private LinkedList<Edge> edges;
  private NodalLoadVisualizable nodalLoadsVisualizable;
  private Combinable combinable;
  public static final String NODAL_LOADS_COMPOSER = "NODAL_LOADS_COMPOSER";

  /**
   * The Constructor method for this class.
   */
  public NodalLoadsComposer() {

  }

  /**
   * The Constructor method for this class.
   * 
   * @param view The view
   * @param model model
   */
  public NodalLoadsComposer(IView view, HalfEdgeDataStructure model) {
    this.view = view;
    this.combinable = ((InternalInterface) ((AttributesView) view).getParent()).getCombinable();
    this.vertices = model.getVerticesList();
    this.edges = model.getEdgesList();
    this.attributesViewState = ((AttributesViewState) view.getViewState());
    this.nodalLoadsVisualizable = attributesViewState.getNodalLoadVisualizable();
  }

  /** {@inheritDoc} */

  public void compose() {
    if (this.nodalLoadsVisualizable.isOn() && !this.attributesViewState.isInAction()) {
      nodalLoadsCompose();
    }
  }

  /**
   * The method compose the restraints.
   */
  private void nodalLoadsCompose() {
    try {
      LoadCombination loadCombinationUtil = null;

      // the directions
      ArrayList<String> directions = combinable.getAnalysisModelDOFLabels().getPointValue();

      for (int f = 0; f < combinable.getLoadCombinations().size(); f++) {
        if (combinable.getLoadCombinations().get(f).getLabel()
            .equals(((AttributesViewState) view.getViewState()).getVisibleLoadCombination())) {
          loadCombinationUtil = combinable.getLoadCombinations().get(f);
          nodalLoadsDraw = new ArrayList<Draw>();
          for (int u = 0; u < loadCombinationUtil.getLoadCasesList().size(); u++) {
            Loading loading;
            if (((AttributesViewState) view.getViewState()).getVisibleLoads()
                .get(loadCombinationUtil.getLabel())
                .contains(loadCombinationUtil.getLoadCasesList().get(u).getLabel())) {
              loading = loadCombinationUtil.getLoadCasesList().get(u).getLoading();

              HashMap<String, DoublePointValues> map = loading.getNodalLoads();
              ArrayList<String> list = new ArrayList<String>();
              list.addAll(map.keySet());

              Vertex vertex = new Vertex();

              Iterator<Vertex> itr = this.vertices.iterator();
              while (itr.hasNext()) {
                vertex = itr.next();

                // loads of the current vertex
                if (map.get(vertex.getId()) != null) {
                  if (!attributesViewState.getVertexVisualizable().getInvisibleList()
                      .contains(vertex)) {

                    DoublePointValues value = map.get(vertex.getId());

                    HashMap<String, Double> vdMap = new HashMap<String, Double>();

                    for (int i = 0; i < directions.size(); i++) {
                      vdMap.put(directions.get(i), value.getDoublePointValue(i));
                    }
                    double rdx = 0.0;
                    double rdy = 0.0;
                    double rdz = 0.0;
                    double rrx = 0.0;
                    double rry = 0.0;
                    double rrz = 0.0;

                    if (vdMap.containsKey("Dx")) {
                      rdx = vdMap.get("Dx");
                    }

                    if (vdMap.containsKey("Dy")) {
                      rdy = vdMap.get("Dy");
                    }

                    if (vdMap.containsKey("Dz")) {
                      rdz = vdMap.get("Dz");
                    }

                    if (vdMap.containsKey("Rx")) {
                      rrx = vdMap.get("Rx");
                    }

                    if (vdMap.containsKey("Ry")) {
                      rry = vdMap.get("Ry");
                    }

                    if (vdMap.containsKey("Rz")) {
                      rrz = vdMap.get("Rz");
                    }

                    // RESTRAINT DX
                    if (rdx != 0.0) {
                      Draw draw = new NodalLoadDraw.DX(vertex.getCoords(), this.view, vertex);
                      draw.setRepresents(vertex);

                      if (rdx > 0) {
                        draw.setOrientation(1);
                        draw.setLabelOn(false);
                        draw.setLabel("" + rdx);

                      } else if (rdx < 0) {
                        draw.setOrientation(-1);
                        draw.setLabelOn(false);
                        draw.setLabel("" + rdx);

                      }
                      nodalLoadsDraw.add(draw);
                    }

                    // RESTRAINT DY
                    if (rdy != 0.0) {
                      Draw draw = new NodalLoadDraw.DY(vertex.getCoords(), this.view, vertex);
                      draw.setRepresents(vertex);

                      if (rdy > 0) {
                        draw.setOrientation(1);
                        draw.setLabelOn(false);
                        draw.setLabel("" + rdy);

                      } else if (rdy < 0) {
                        draw.setOrientation(-1);
                        draw.setLabelOn(false);
                        draw.setLabel("" + rdy);

                      }

                      nodalLoadsDraw.add(draw);
                    }

                    // RESTRAINT DZ
                    if (rdz != 0.0) {
                      Draw draw = new NodalLoadDraw.DZ(vertex.getCoords(), this.view, vertex);
                      draw.setRepresents(vertex);

                      if (rdz > 0) {
                        draw.setOrientation(1);
                        draw.setLabelOn(false);
                        draw.setLabel("" + rdz);

                      } else if (rdz < 0) {
                        draw.setOrientation(-1);
                        draw.setLabelOn(false);
                        draw.setLabel("" + rdz);

                      }
                      nodalLoadsDraw.add(draw);
                    }

                    // Restraint RX
                    if (rrx != 0.0) {
                      Draw draw;
                      if (((AttributesController) this.view.getController()).getIntFrame()
                          .getCombinable().getAnalysisModel() instanceof Plate) {
                        draw = new NodalLoadDraw.RXPlate(vertex.getCoords(), this.view, vertex);
                      } else {
                        draw = new NodalLoadDraw.RX(vertex.getCoords(), this.view, vertex);
                      }
                      draw.setRepresents(vertex);

                      if (rrx > 0) {
                        draw.setOrientation(1);
                        draw.setLabelOn(false);
                        draw.setLabel("" + rrx);

                      } else if (rrx < 0) {
                        draw.setOrientation(-1);
                        draw.setLabelOn(false);
                        draw.setLabel("" + rrx);

                      }
                      nodalLoadsDraw.add(draw);
                    }

                    // Restraint RY
                    if (rry != 0.0) {
                      Draw draw;
                      if (((AttributesController) this.view.getController()).getIntFrame()
                          .getCombinable().getAnalysisModel() instanceof Plate) {
                        draw = new NodalLoadDraw.RYPlate(vertex.getCoords(), this.view, vertex);
                      } else {
                        draw = new NodalLoadDraw.RY(vertex.getCoords(), this.view, vertex);
                      }
                      draw.setRepresents(vertex);

                      if (rry > 0) {
                        draw.setOrientation(1);
                        draw.setLabelOn(false);
                        draw.setLabel("" + rry);

                      } else if (rry < 0) {
                        draw.setOrientation(-1);
                        draw.setLabelOn(false);
                        draw.setLabel("" + rry);

                      }
                      nodalLoadsDraw.add(draw);
                    }

                    // Restraint RZ
                    if (rrz != 0.0) {
                      Draw draw = new NodalLoadDraw.RZ(vertex.getCoords(), this.view, vertex);
                      draw.setRepresents(vertex);

                      if (rrz > 0) {
                        draw.setOrientation(1);
                        draw.setLabelOn(false);
                        draw.setLabel("" + rrz);

                      } else if (rrz < 0) {
                        draw.setOrientation(-1);
                        draw.setLabelOn(false);
                        draw.setLabel("" + rrz);

                      }
                      nodalLoadsDraw.add(draw);
                    }
                  }
                }
              } // end loop of vertices

              HashMap<String, DoublePointValues> mapEN = loading.getInitialEquivalentNodalLoads();
              ArrayList<String> listEN = new ArrayList<String>();
              listEN.addAll(mapEN.keySet());

              Edge edge = new Edge();

              Iterator<Edge> itrEN = this.edges.iterator();
              while (itrEN.hasNext()) {
                edge = itrEN.next();

                // loads of the current edge
                if (mapEN.get(edge.getId() + "-I") != null) {
                  vertex = edge.getVStart();

                  if (!attributesViewState.getVertexVisualizable().getInvisibleList()
                      .contains(vertex)) {

                    DoublePointValues value = mapEN.get(edge.getId() + "-I");

                    HashMap<String, Double> vdMap = new HashMap<String, Double>();

                    for (int i = 0; i < directions.size(); i++) {
                      vdMap.put(directions.get(i), value.getDoublePointValue(i));
                    }
                    double rdx = 0.0;
                    double rdy = 0.0;
                    double rdz = 0.0;
                    double rrx = 0.0;
                    double rry = 0.0;
                    double rrz = 0.0;

                    if (vdMap.containsKey("Dx")) {
                      rdx = vdMap.get("Dx");
                    }

                    if (vdMap.containsKey("Dy")) {
                      rdy = vdMap.get("Dy");
                    }

                    if (vdMap.containsKey("Dz")) {
                      rdz = vdMap.get("Dz");
                    }

                    if (vdMap.containsKey("Rx")) {
                      rrx = vdMap.get("Rx");
                    }

                    if (vdMap.containsKey("Ry")) {
                      rry = vdMap.get("Ry");
                    }

                    if (vdMap.containsKey("Rz")) {
                      rrz = vdMap.get("Rz");
                    }

                    // RESTRAINT DX
                    if (rdx != 0.0) {
                      Draw draw = new NodalLoadDraw.DX(vertex.getCoords(), this.view, vertex);
                      draw.setRepresents(vertex);

                      if (rdx > 0) {
                        draw.setOrientation(1);
                        draw.setLabelOn(false);
                        draw.setLabel("" + rdx);

                      } else if (rdx < 0) {
                        draw.setOrientation(-1);
                        draw.setLabelOn(false);
                        draw.setLabel("" + rdx);

                      }
                      nodalLoadsDraw.add(draw);
                    }

                    // RESTRAINT DY
                    if (rdy != 0.0) {
                      Draw draw = new NodalLoadDraw.DY(vertex.getCoords(), this.view, vertex);
                      draw.setRepresents(vertex);

                      if (rdy > 0) {
                        draw.setOrientation(1);
                        draw.setLabelOn(false);
                        draw.setLabel("" + rdy);

                      } else if (rdy < 0) {
                        draw.setOrientation(-1);
                        draw.setLabelOn(false);
                        draw.setLabel("" + rdy);

                      }

                      nodalLoadsDraw.add(draw);
                    }

                    // RESTRAINT DZ
                    if (rdz != 0.0) {
                      Draw draw = new NodalLoadDraw.DZ(vertex.getCoords(), this.view, vertex);
                      draw.setRepresents(vertex);

                      if (rdz > 0) {
                        draw.setOrientation(1);
                        draw.setLabelOn(false);
                        draw.setLabel("" + rdz);

                      } else if (rdz < 0) {
                        draw.setOrientation(-1);
                        draw.setLabelOn(false);
                        draw.setLabel("" + rdz);

                      }
                      nodalLoadsDraw.add(draw);
                    }

                    // Restraint RX
                    if (rrx != 0.0) {
                      Draw draw;
                      if (((AttributesController) this.view.getController()).getIntFrame()
                          .getCombinable().getAnalysisModel() instanceof Plate) {
                        draw = new NodalLoadDraw.RXPlate(vertex.getCoords(), this.view, vertex);
                      } else {
                        draw = new NodalLoadDraw.RX(vertex.getCoords(), this.view, vertex);
                      }
                      draw.setRepresents(vertex);

                      if (rrx > 0) {
                        draw.setOrientation(1);
                        draw.setLabelOn(false);
                        draw.setLabel("" + rrx);

                      } else if (rrx < 0) {
                        draw.setOrientation(-1);
                        draw.setLabelOn(false);
                        draw.setLabel("" + rrx);

                      }
                      nodalLoadsDraw.add(draw);
                    }

                    // Restraint RY
                    if (rry != 0.0) {
                      Draw draw;
                      if (((AttributesController) this.view.getController()).getIntFrame()
                          .getCombinable().getAnalysisModel() instanceof Plate) {
                        draw = new NodalLoadDraw.RYPlate(vertex.getCoords(), this.view, vertex);
                      } else {
                        draw = new NodalLoadDraw.RY(vertex.getCoords(), this.view, vertex);
                      }
                      draw.setRepresents(vertex);

                      if (rry > 0) {
                        draw.setOrientation(1);
                        draw.setLabelOn(false);
                        draw.setLabel("" + rry);

                      } else if (rry < 0) {
                        draw.setOrientation(-1);
                        draw.setLabelOn(false);
                        draw.setLabel("" + rry);

                      }
                      nodalLoadsDraw.add(draw);
                    }

                    // Restraint RZ
                    if (rrz != 0.0) {
                      Draw draw = new NodalLoadDraw.RZ(vertex.getCoords(), this.view, vertex);
                      draw.setRepresents(vertex);

                      if (rrz > 0) {
                        draw.setOrientation(1);
                        draw.setLabelOn(false);
                        draw.setLabel("" + rrz);

                      } else if (rrz < 0) {
                        draw.setOrientation(-1);
                        draw.setLabelOn(false);
                        draw.setLabel("" + rrz);

                      }
                      nodalLoadsDraw.add(draw);
                    }
                  }
                }
                if (mapEN.get(edge.getId() + "-F") != null) {
                  vertex = edge.getVEnd();

                  if (!attributesViewState.getVertexVisualizable().getInvisibleList()
                      .contains(vertex)) {

                    DoublePointValues value = mapEN.get(edge.getId() + "-F");

                    HashMap<String, Double> vdMap = new HashMap<String, Double>();

                    for (int i = 0; i < directions.size(); i++) {
                      vdMap.put(directions.get(i), value.getDoublePointValue(i));
                    }
                    double rdx = 0.0;
                    double rdy = 0.0;
                    double rdz = 0.0;
                    double rrx = 0.0;
                    double rry = 0.0;
                    double rrz = 0.0;

                    if (vdMap.containsKey("Dx")) {
                      rdx = vdMap.get("Dx");
                    }

                    if (vdMap.containsKey("Dy")) {
                      rdy = vdMap.get("Dy");
                    }

                    if (vdMap.containsKey("Dz")) {
                      rdz = vdMap.get("Dz");
                    }

                    if (vdMap.containsKey("Rx")) {
                      rrx = vdMap.get("Rx");
                    }

                    if (vdMap.containsKey("Ry")) {
                      rry = vdMap.get("Ry");
                    }

                    if (vdMap.containsKey("Rz")) {
                      rrz = vdMap.get("Rz");
                    }

                    // RESTRAINT DX
                    if (rdx != 0.0) {
                      Draw draw = new NodalLoadDraw.DX(vertex.getCoords(), this.view, vertex);
                      draw.setRepresents(vertex);

                      if (rdx > 0) {
                        draw.setOrientation(1);
                        draw.setLabelOn(false);
                        draw.setLabel("" + rdx);

                      } else if (rdx < 0) {
                        draw.setOrientation(-1);
                        draw.setLabelOn(false);
                        draw.setLabel("" + rdx);

                      }
                      nodalLoadsDraw.add(draw);
                    }

                    // RESTRAINT DY
                    if (rdy != 0.0) {
                      Draw draw = new NodalLoadDraw.DY(vertex.getCoords(), this.view, vertex);
                      draw.setRepresents(vertex);

                      if (rdy > 0) {
                        draw.setOrientation(1);
                        draw.setLabelOn(false);
                        draw.setLabel("" + rdy);

                      } else if (rdy < 0) {
                        draw.setOrientation(-1);
                        draw.setLabelOn(false);
                        draw.setLabel("" + rdy);

                      }

                      nodalLoadsDraw.add(draw);
                    }

                    // RESTRAINT DZ
                    if (rdz != 0.0) {
                      Draw draw = new NodalLoadDraw.DZ(vertex.getCoords(), this.view, vertex);
                      draw.setRepresents(vertex);

                      if (rdz > 0) {
                        draw.setOrientation(1);
                        draw.setLabelOn(false);
                        draw.setLabel("" + rdz);

                      } else if (rdz < 0) {
                        draw.setOrientation(-1);
                        draw.setLabelOn(false);
                        draw.setLabel("" + rdz);

                      }
                      nodalLoadsDraw.add(draw);
                    }

                    // Restraint RX
                    if (rrx != 0.0) {
                      Draw draw;
                      if (((AttributesController) this.view.getController()).getIntFrame()
                          .getCombinable().getAnalysisModel() instanceof Plate) {
                        draw = new NodalLoadDraw.RXPlate(vertex.getCoords(), this.view, vertex);
                      } else {
                        draw = new NodalLoadDraw.RX(vertex.getCoords(), this.view, vertex);
                      }
                      draw.setRepresents(vertex);

                      if (rrx > 0) {
                        draw.setOrientation(1);
                        draw.setLabelOn(false);
                        draw.setLabel("" + rrx);

                      } else if (rrx < 0) {
                        draw.setOrientation(-1);
                        draw.setLabelOn(false);
                        draw.setLabel("" + rrx);

                      }
                      nodalLoadsDraw.add(draw);
                    }

                    // Restraint RY
                    if (rry != 0.0) {
                      Draw draw;
                      if (((AttributesController) this.view.getController()).getIntFrame()
                          .getCombinable().getAnalysisModel() instanceof Plate) {
                        draw = new NodalLoadDraw.RYPlate(vertex.getCoords(), this.view, vertex);
                      } else {
                        draw = new NodalLoadDraw.RY(vertex.getCoords(), this.view, vertex);
                      }
                      draw.setRepresents(vertex);

                      if (rry > 0) {
                        draw.setOrientation(1);
                        draw.setLabelOn(false);
                        draw.setLabel("" + rry);

                      } else if (rry < 0) {
                        draw.setOrientation(-1);
                        draw.setLabelOn(false);
                        draw.setLabel("" + rry);

                      }
                      nodalLoadsDraw.add(draw);
                    }

                    // Restraint RZ
                    if (rrz != 0.0) {
                      Draw draw = new NodalLoadDraw.RZ(vertex.getCoords(), this.view, vertex);
                      draw.setRepresents(vertex);

                      if (rrz > 0) {
                        draw.setOrientation(1);
                        draw.setLabelOn(false);
                        draw.setLabel("" + rrz);

                      } else if (rrz < 0) {
                        draw.setOrientation(-1);
                        draw.setLabelOn(false);
                        draw.setLabel("" + rrz);

                      }
                      nodalLoadsDraw.add(draw);
                    }
                  }
                }
              } // end loop of edges
            }
          }
        }
      }
    } catch (Exception e) {
    }
  }

  /** {@inheritDoc} */
  public void display(GLAutoDrawable dr) {
    GL2 gl = dr.getGL().getGL2();
    if (this.nodalLoadsVisualizable.isOn() && !this.view.getViewState().isInAction()) {
      // Draws supports
      Draw draw;
      ListIterator<Draw> sts = nodalLoadsDraw.listIterator();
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
  public String getLabel() {
    return NodalLoadsComposer.NODAL_LOADS_COMPOSER;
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
  public Visualizable getVisualizable() {
    return nodalLoadsVisualizable;
  }

  /** {@inheritDoc} */
  public void setVisualizable(Visualizable visualizable) {
    this.nodalLoadsVisualizable = (NodalLoadVisualizable) visualizable;
  }

  /** {@inheritDoc} */
  public boolean isOn() {
    return this.nodalLoadsVisualizable.isOn();
  }

  /** {@inheritDoc} */
  public void setIsOn(boolean isOn) {
    this.nodalLoadsVisualizable.setIsOn(isOn);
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

}
