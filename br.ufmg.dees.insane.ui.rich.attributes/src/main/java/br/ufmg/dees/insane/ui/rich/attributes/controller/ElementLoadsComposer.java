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

import br.ufmg.dees.insane.analysismodel.Plane;
import br.ufmg.dees.insane.analysismodel.Plate;
import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.draw.Draw;
import br.ufmg.dees.insane.commons.draw.ElementLineLoadDraw;
import br.ufmg.dees.insane.commons.draw.LoadDraw;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.visualizable.ElementLoadVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.ui.rich.attributes.view.AttributesView;
import br.ufmg.dees.insane.ui.rich.attributes.view.AttributesViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.DomainAreaLoad;
import br.ufmg.dees.insane.util.loads.DomainLineLoad;
import br.ufmg.dees.insane.util.loads.DomainLoad;
import br.ufmg.dees.insane.util.loads.DomainPontualLoad;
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
 * The class compose the element loads.
 * 
 * @author Samuel Silva Penna,Debora Coelho Cordeiro, Fernanda Mello, Tulio
 *         Antunes
 * @since 13 November 2009 Last Update: December 2012.
 */
public class ElementLoadsComposer implements Composable {

  private IView view;
  private ArrayList<Draw> loadDraw = new ArrayList<Draw>();
  private AttributesViewState attributesViewState;
  private LinkedList<Edge> edges;
  private LinkedList<Face> faces;
  private ElementLoadVisualizable elementLoadVisualizable;
  private Combinable combinable;

  /**
   * The Constructor method for this class.
   */
  public ElementLoadsComposer() {

  }

  /**
   * The Constructor method for this class.
   * 
   * @param view The view
   * @param model the model
   */
  public ElementLoadsComposer(IView view, HalfEdgeDataStructure model) {
    this.view = view;
    this.combinable = ((InternalInterface) ((AttributesView) view).getParent()).getCombinable();
    this.edges = model.getEdgesList();
    this.faces = model.getFacesList();

    try {
      this.attributesViewState = ((AttributesViewState) view.getViewState());
      this.elementLoadVisualizable = attributesViewState.getElementLoadVisualizable();
    } catch (ClassCastException e) {
      this.attributesViewState = ((AttributesViewState) view.getViewState());
      this.elementLoadVisualizable = attributesViewState.getElementLoadVisualizable();
    }
  }

  /** {@inheritDoc} */

  public void compose() {
    if (this.elementLoadVisualizable.isOn()) {
      elementLoadsCompose();
    }
    if (this.elementLoadVisualizable.isAxisOn()) {

      Edge edge = new Edge();
      Iterator<Edge> itr = this.edges.iterator();
      while (itr.hasNext()) {
        edge = itr.next();

        double[][] m = {
            { edge.getVStart().getCoords().getX(), edge.getVStart().getCoords().getY(),
                edge.getVStart().getCoords().getZ() },
            { edge.getVEnd().getCoords().getX(), edge.getVEnd().getCoords().getY(),
                edge.getVEnd().getCoords().getZ() } };
        IMatrix matrix = new IMatrix(m);
        IMatrix rot = combinable.getRotationMatrix(matrix);
        IPoint3d v1 = new IPoint3d(edge.getVStart().getCoords().getX(), edge.getVStart().getCoords().getY(),
            edge.getVStart().getCoords().getZ());

        LoadDraw draw1 = new LoadDraw.DXA(v1, view, null, rot);
        draw1.setRepresents(edges);
        draw1.setOrientation(1);
        draw1.setLabelOn(false);

        loadDraw.add(draw1);

        LoadDraw draw2 = new LoadDraw.DYA(v1, view, null, rot);
        draw2.setRepresents(edges);
        draw2.setOrientation(1);
        draw2.setLabelOn(false);

        loadDraw.add(draw2);

        LoadDraw draw3 = new LoadDraw.DZA(v1, view, null, rot);
        draw3.setRepresents(edges);
        draw3.setOrientation(1);
        draw3.setLabelOn(false);

        loadDraw.add(draw3);
      }
    }
  }

  /**
   * The method compose the ELEMENTS LOADS.
   */
  private void elementLoadsCompose() {
    try {

      LoadCombination loadCombinationUtil = null;

      // the directions
      ArrayList<String> directions = combinable.getAnalysisModelDOFLabels().getPointValue();

      for (int f = 0; f < combinable.getLoadCombinations().size(); f++) {
        if (combinable.getLoadCombinations().get(f).getLabel()
            .equals(((AttributesViewState) view.getViewState()).getVisibleLoadCombination())) {
          loadCombinationUtil = combinable.getLoadCombinations().get(f);
          loadDraw = new ArrayList<Draw>();
          for (int u = 0; u < loadCombinationUtil.getLoadCasesList().size(); u++) {
            Loading loading;
            if (((AttributesViewState) view.getViewState()).getVisibleLoads().get(loadCombinationUtil.getLabel())
                .contains(loadCombinationUtil.getLoadCasesList().get(u).getLabel())) {
              loading = loadCombinationUtil.getLoadCasesList().get(u).getLoading();

              HashMap<String, ArrayList<DomainLoad>> map = loading.getElementLoads();
              ArrayList<String> list = new ArrayList<String>();
              list.addAll(map.keySet());

              Edge edge = new Edge();
              Face face = new Face();

              // scale factor
              double delta = 2 * ((IView) view).getViewState().getGeneralVisualizable().getDrawUnit();
              double max = ((AttributesViewState) view.getViewState()).getAbsMaxLoadValue();
              double scaleFactor = 2 * delta / max;

              Iterator<Edge> edgeIterator = this.edges.iterator();
              while (edgeIterator.hasNext()) {
                edge = edgeIterator.next();

                // rotation matrix
                double[][] m = {
                    { edge.getVStart().getCoords().getX(), edge.getVStart().getCoords().getY(),
                        edge.getVStart().getCoords().getZ() },
                    { edge.getVEnd().getCoords().getX(), edge.getVEnd().getCoords().getY(),
                        edge.getVEnd().getCoords().getZ() } };
                IMatrix matrix = new IMatrix(m);
                IMatrix rot = combinable.getRotationMatrix(matrix);

                // loads of the current edge

                if (map.get(edge.getId()) != null) {

                  ArrayList<DomainLoad> values = map.get(edge.getId());

                  for (int g = 0; g < values.size(); g++) {

                    if (values.get(g) instanceof DomainPontualLoad) {

                      IPoint3d vo = this.toGlobal(new IPoint3d(values.get(g).getList().get(0).getCoord().getX(),
                          values.get(g).getList().get(0).getCoord().getY(),
                          values.get(g).getList().get(0).getCoord().getZ()), rot, edge);

                      HashMap<String, Double> vdMap = new HashMap<String, Double>();

                      for (int i = 0; i < directions.size(); i++) {
                        vdMap.put(directions.get(i), values.get(g).getList().get(0).getLoad(i));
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
                        LoadDraw draw = new LoadDraw.DX(vo, view, null, rot);
                        draw.setRepresents(edges);

                        if (rdx > 0) {
                          draw.setOrientation(1);
                          draw.setLabelOn(false);

                        } else if (rdx < 0) {
                          draw.setOrientation(-1);
                          draw.setLabelOn(false);

                        }
                        loadDraw.add(draw);
                      }

                      // RESTRAINT DY
                      if (rdy != 0.0) {
                        LoadDraw draw = new LoadDraw.DY(vo, view, null, rot);
                        draw.setRepresents(edges);

                        if (rdy > 0) {
                          draw.setOrientation(1);
                          draw.setLabelOn(false);

                        } else if (rdy < 0) {
                          draw.setOrientation(-1);
                          draw.setLabelOn(false);

                        }

                        loadDraw.add(draw);
                      }

                      // RESTRAINT DZ
                      if (rdz != 0.0) {
                        LoadDraw draw = new LoadDraw.DZ(vo, view, null, rot);
                        draw.setRepresents(edges);

                        if (rdz > 0) {
                          draw.setOrientation(1);
                          draw.setLabelOn(false);

                        } else if (rdz < 0) {
                          draw.setOrientation(-1);
                          draw.setLabelOn(false);

                        }
                        loadDraw.add(draw);
                      }

                      // Restraint RX
                      if (rrx != 0.0) {
                        LoadDraw draw;
                        if (((AttributesController) this.view.getController()).getIntFrame().getCombinable()
                            .getAnalysisModel() instanceof Plate) {
                          draw = new LoadDraw.RXPlate(vo, view, null, rot);
                        } else {
                          draw = new LoadDraw.RX(vo, view, null, rot);
                        }
                        draw.setRepresents(edges);

                        if (rrx > 0) {
                          draw.setOrientation(1);
                          draw.setLabelOn(false);

                        } else if (rrx < 0) {
                          draw.setOrientation(-1);
                          draw.setLabelOn(false);

                        }
                        loadDraw.add(draw);
                      }

                      // Restraint RY
                      if (rry != 0.0) {
                        LoadDraw draw;
                        if (((AttributesController) this.view.getController()).getIntFrame().getCombinable()
                            .getAnalysisModel() instanceof Plate) {
                          draw = new LoadDraw.RYPlate(vo, view, null, rot);
                        } else {
                          draw = new LoadDraw.RY(vo, view, null, rot);
                        }
                        draw.setRepresents(edges);

                        if (rry > 0) {
                          draw.setOrientation(1);
                          draw.setLabelOn(false);

                        } else if (rry < 0) {
                          draw.setOrientation(-1);
                          draw.setLabelOn(false);

                        }
                        loadDraw.add(draw);
                      }

                      // Restraint RZ
                      if (rrz != 0.0) {
                        LoadDraw draw = new LoadDraw.RZ(vo, view, null, rot);
                        draw.setRepresents(edges);

                        if (rrz > 0) {
                          draw.setOrientation(1);
                          draw.setLabelOn(false);

                        } else if (rrz < 0) {
                          draw.setOrientation(-1);
                          draw.setLabelOn(false);

                        }
                        loadDraw.add(draw);
                      }

                    } else if (values.get(g) instanceof DomainLineLoad) {

                      // list with all the X
                      ArrayList<Double> listXLocal = new ArrayList<Double>();

                      // list with all the points that have a load to be draw
                      ArrayList<IPoint3d> listVo = new ArrayList<IPoint3d>();

                      IPoint3d va = new IPoint3d(values.get(g).getList().get(0).getCoord());
                      IPoint3d vb = new IPoint3d(values.get(g).getList().get(1).getCoord());

                      listVo.add(this.toGlobal(new IPoint3d(va.getX(), va.getY(), va.getZ()), rot, edge));
                      listXLocal.add(va.getX());

                      double vax = va.getX();
                      double length = Math.abs(vb.getX() - vax);
                      int size = (int) (length / delta);
                      if (size < 2) {
                        size = 2;
                      }
                      double delta1 = length / size;

                      for (int i = 1; i < size; i++) {
                        IPoint3d vLocal = new IPoint3d(vax + i * delta1, va.getY(), va.getZ());
                        listXLocal.add(vLocal.getX());
                        IPoint3d vo = this.toGlobal(vLocal, rot, edge);
                        listVo.add(vo);
                      }

                      IPoint3d vLocal = new IPoint3d(vb.getX(), vb.getY(), vb.getZ());
                      listXLocal.add(vLocal.getX());
                      IPoint3d vo = this.toGlobal(vLocal, rot, edge);
                      listVo.add(vo);

                      HashMap<String, Double> vdMapA = new HashMap<String, Double>();
                      HashMap<String, Double> vdMapB = new HashMap<String, Double>();

                      for (int i = 0; i < directions.size(); i++) {
                        vdMapA.put(directions.get(i), values.get(g).getList().get(0).getLoad(i));
                        vdMapB.put(directions.get(i), values.get(g).getList().get(1).getLoad(i));
                      }

                      double rdxa = 0.0;
                      double rdya = 0.0;
                      double rdza = 0.0;
                      double rrxa = 0.0;
                      double rrya = 0.0;
                      double rrza = 0.0;

                      double rdxb = 0.0;
                      double rdyb = 0.0;
                      double rdzb = 0.0;
                      double rrxb = 0.0;
                      double rryb = 0.0;
                      double rrzb = 0.0;

                      if (vdMapA.containsKey("Dx")) {
                        rdxa = vdMapA.get("Dx");
                        rdxb = vdMapB.get("Dx");
                      }

                      if (vdMapA.containsKey("Dy")) {
                        rdya = vdMapA.get("Dy");
                        rdyb = vdMapB.get("Dy");
                      }

                      if (vdMapA.containsKey("Dz")) {
                        rdza = vdMapA.get("Dz");
                        rdzb = vdMapB.get("Dz");
                      }

                      if (vdMapA.containsKey("Rx")) {
                        rrxa = vdMapA.get("Rx");
                        rrxb = vdMapB.get("Rx");
                      }

                      if (vdMapA.containsKey("Ry")) {
                        rrya = vdMapA.get("Ry");
                        rryb = vdMapB.get("Ry");
                      }

                      if (vdMapA.containsKey("Rz")) {
                        rrza = vdMapA.get("Rz");
                        rrzb = vdMapB.get("Rz");
                      }

                      // RESTRAINT DX
                      if (rdxa != 0.0 || rdxb != 0.0) {
                        ElementLineLoadDraw draw = new ElementLineLoadDraw.DX(listVo, listXLocal, view, null, rot,
                            scaleFactor, rdxa, rdxb, length);
                        if (rdxa > 0) {
                          draw.setOrientation(1);
                          draw.setLabelOn(false);

                        } else if (rdxa < 0) {
                          draw.setOrientation(-1);
                          draw.setLabelOn(false);

                        }
                        loadDraw.add(draw);
                      }

                      // RESTRAINT DY
                      if (rdya != 0.0 || rdyb != 0.0) {
                        ElementLineLoadDraw draw = new ElementLineLoadDraw.DY(listVo, listXLocal, view, null, rot,
                            scaleFactor, rdya, rdyb, length);

                        if (rdya > 0) {
                          draw.setOrientation(1);
                          draw.setLabelOn(false);

                        } else if (rdya < 0) {
                          draw.setOrientation(-1);
                          draw.setLabelOn(false);

                        }

                        loadDraw.add(draw);
                      }

                      // RESTRAINT DZ
                      if (rdza != 0.0 || rdzb != 0.0) {
                        ElementLineLoadDraw draw = new ElementLineLoadDraw.DZ(listVo, listXLocal, view, null, rot,
                            scaleFactor, rdza, rdzb, length);
                        if (rdza > 0) {
                          draw.setOrientation(1);
                          draw.setLabelOn(false);

                        } else if (rdza < 0) {
                          draw.setOrientation(-1);
                          draw.setLabelOn(false);

                        }
                        loadDraw.add(draw);
                      }

                      // Restraint RX
                      if (rrxa != 0.0 || rrxb != 0.0) {
                        ElementLineLoadDraw draw;
                        if (((AttributesController) this.view.getController()).getIntFrame().getCombinable()
                            .getAnalysisModel() instanceof Plate) {
                          draw = new ElementLineLoadDraw.RXPlate(listVo, listXLocal, view, null, rot, scaleFactor, rrxa,
                              rrxb, length);
                        } else {
                          draw = new ElementLineLoadDraw.RX(listVo, listXLocal, view, null, rot, scaleFactor, rrxa,
                              rrxb, length);
                        }

                        if (rrxa > 0) {
                          draw.setOrientation(1);
                          draw.setLabelOn(false);

                        } else if (rrxa < 0) {
                          draw.setOrientation(-1);
                          draw.setLabelOn(false);

                        }
                        loadDraw.add(draw);
                      }

                      // Restraint RY
                      if (rrya != 0.0 || rryb != 0.0) {
                        ElementLineLoadDraw draw;
                        if (((AttributesController) this.view.getController()).getIntFrame().getCombinable()
                            .getAnalysisModel() instanceof Plate) {
                          draw = new ElementLineLoadDraw.RYPlate(listVo, listXLocal, view, null, rot, scaleFactor, rrya,
                              rryb, length);
                        } else {
                          draw = new ElementLineLoadDraw.RY(listVo, listXLocal, view, null, rot, scaleFactor, rrya,
                              rryb, length);
                        }

                        if (rrya > 0) {
                          draw.setOrientation(1);
                          draw.setLabelOn(false);
                        } else if (rrya < 0) {
                          draw.setOrientation(-1);
                          draw.setLabelOn(false);
                        }
                        loadDraw.add(draw);
                      }

                      // Restraint RZ
                      if (rrza != 0.0 || rrzb != 0.0) {
                        ElementLineLoadDraw draw = new ElementLineLoadDraw.RZ(listVo, listXLocal, view, null, rot,
                            scaleFactor, rrza, rrzb, length);
                        if (rrza > 0) {
                          draw.setOrientation(1);
                          draw.setLabelOn(false);

                        } else if (rrza < 0) {
                          draw.setOrientation(-1);
                          draw.setLabelOn(false);

                        }
                        loadDraw.add(draw);

                      }
                    }
                  }
                }
              }

              Iterator<Face> faceIterator = this.faces.iterator();
              while (faceIterator.hasNext()) {
                face = faceIterator.next();
                double delta1 = delta;
                double heigth = 3 * ((IView) view).getViewState().getGeneralVisualizable().getDrawUnit();

                // Calculating the area of the face - Only one point Gauss is
                // required
                if (face.getLoopList().get(0).getHalfEdgeList().size() == 4) {
                  IMatrix dl = new IMatrix(2, 4);
                  IMatrix cn = new IMatrix(4, 2);
                  IMatrix j = new IMatrix(2, 2);
                  double detJ;
                  double area;

                  dl.setElement(0, 0, -0.25);
                  dl.setElement(0, 1, 0.25);
                  dl.setElement(0, 2, 0.25);
                  dl.setElement(0, 3, -0.25);
                  dl.setElement(1, 0, -0.25);
                  dl.setElement(1, 1, -0.25);
                  dl.setElement(1, 2, 0.25);
                  dl.setElement(1, 3, 0.25);

                  cn.setElement(0, 0,
                      face.getLoopList().get(0).getHalfEdgeList().get(0).getVertex().getCoords().getX());
                  cn.setElement(0, 1,
                      face.getLoopList().get(0).getHalfEdgeList().get(0).getVertex().getCoords().getY());
                  cn.setElement(1, 0,
                      face.getLoopList().get(0).getHalfEdgeList().get(1).getVertex().getCoords().getX());
                  cn.setElement(1, 1,
                      face.getLoopList().get(0).getHalfEdgeList().get(1).getVertex().getCoords().getY());
                  cn.setElement(2, 0,
                      face.getLoopList().get(0).getHalfEdgeList().get(2).getVertex().getCoords().getX());
                  cn.setElement(2, 1,
                      face.getLoopList().get(0).getHalfEdgeList().get(2).getVertex().getCoords().getY());
                  cn.setElement(3, 0,
                      face.getLoopList().get(0).getHalfEdgeList().get(3).getVertex().getCoords().getX());
                  cn.setElement(3, 1,
                      face.getLoopList().get(0).getHalfEdgeList().get(3).getVertex().getCoords().getY());

                  j.mul(dl, cn);
                  detJ = j.determinantLU();

                  area = 2 * 2 * detJ;

                  delta1 = (0.2 * Math.pow(area, 0.5)) / 4;

                  heigth = 0.5 * 0.2 * Math.pow(area, 0.5);
                } else if (face.getLoopList().get(0).getHalfEdgeList().size() == 3) {
                  IMatrix dl = new IMatrix(2, 4);
                  IMatrix cn = new IMatrix(4, 2);
                  IMatrix j = new IMatrix(2, 2);
                  double detJ;
                  double area;

                  dl.setElement(0, 0, -0.25);
                  dl.setElement(0, 1, 0.25);
                  dl.setElement(0, 2, 0.25);
                  dl.setElement(0, 3, -0.25);
                  dl.setElement(1, 0, -0.25);
                  dl.setElement(1, 1, -0.25);
                  dl.setElement(1, 2, 0.25);
                  dl.setElement(1, 3, 0.25);

                  cn.setElement(0, 0,
                      face.getLoopList().get(0).getHalfEdgeList().get(0).getVertex().getCoords().getX());
                  cn.setElement(0, 1,
                      face.getLoopList().get(0).getHalfEdgeList().get(0).getVertex().getCoords().getY());
                  cn.setElement(1, 0,
                      face.getLoopList().get(0).getHalfEdgeList().get(1).getVertex().getCoords().getX());
                  cn.setElement(1, 1,
                      face.getLoopList().get(0).getHalfEdgeList().get(1).getVertex().getCoords().getY());
                  cn.setElement(2, 0,
                      face.getLoopList().get(0).getHalfEdgeList().get(2).getVertex().getCoords().getX()
                          + face.getLoopList().get(0).getHalfEdgeList().get(1).getVertex().getCoords().getX()
                          - face.getLoopList().get(0).getHalfEdgeList().get(0).getVertex().getCoords().getX());
                  cn.setElement(2, 1,
                      face.getLoopList().get(0).getHalfEdgeList().get(2).getVertex().getCoords().getY()
                          + face.getLoopList().get(0).getHalfEdgeList().get(1).getVertex().getCoords().getY()
                          - face.getLoopList().get(0).getHalfEdgeList().get(0).getVertex().getCoords().getY());
                  cn.setElement(3, 0,
                      face.getLoopList().get(0).getHalfEdgeList().get(2).getVertex().getCoords().getX());
                  cn.setElement(3, 1,
                      face.getLoopList().get(0).getHalfEdgeList().get(2).getVertex().getCoords().getY());

                  j.mul(dl, cn);
                  detJ = j.determinantLU();

                  area = 2 * 2 * detJ;

                  delta1 = (0.1 * Math.pow(area, 0.5)) / 4;

                  heigth = 0.5 * 0.2 * Math.pow(area, 0.5);
                }

                // rotation matrix
                IMatrix rot = new IMatrix(3, 3);
                rot.setIdentity();

                // loads of the current face

                if (map.get(face.getId()) != null) {

                  ArrayList<DomainLoad> values = map.get(face.getId());

                  for (int g = 0; g < values.size(); g++) {

                    if (values.get(g) instanceof DomainAreaLoad) {

                      IPoint3d vi = this.center(face);
                      vi.setX(vi.getX() - 2 * delta1);
                      vi.setY(vi.getY() - 2 * delta1);

                      HashMap<String, Double> vdMap = new HashMap<String, Double>();

                      for (int i = 0; i < directions.size(); i++) {
                        vdMap.put(directions.get(i), values.get(g).getList().get(0).getLoad(i));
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
                        for (int i = 0; i < 5; i++) {
                          for (int j = 0; j < 5; j++) {
                            IPoint3d vo = new IPoint3d(vi.getX() + i * delta1, vi.getY() + j * delta1, vi.getZ());

                            LoadDraw draw = new LoadDraw.DX(vo, view, null, rot);
                            draw.setRepresents(faces);
                            draw.setDelta(heigth);

                            if (rdx > 0) {
                              draw.setOrientation(1);
                              draw.setLabelOn(false);

                            } else if (rdx < 0) {
                              draw.setOrientation(-1);
                              draw.setLabelOn(false);

                            }
                            loadDraw.add(draw);
                          }
                        }
                      }

                      // RESTRAINT DY
                      if (rdy != 0.0) {
                        for (int i = 0; i < 5; i++) {
                          for (int j = 0; j < 5; j++) {
                            IPoint3d vo = new IPoint3d(vi.getX() + i * delta1, vi.getY() + j * delta1, vi.getZ());

                            LoadDraw draw = new LoadDraw.DY(vo, view, null, rot);
                            draw.setRepresents(faces);
                            draw.setDelta(heigth);

                            if (rdy > 0) {
                              draw.setOrientation(1);
                              draw.setLabelOn(false);

                            } else if (rdy < 0) {
                              draw.setOrientation(-1);
                              draw.setLabelOn(false);

                            }

                            loadDraw.add(draw);
                          }
                        }
                      }

                      // RESTRAINT DZ
                      if (rdz != 0.0) {
                        for (int i = 0; i < 5; i++) {
                          for (int j = 0; j < 5; j++) {
                            IPoint3d vo = new IPoint3d(vi.getX() + i * delta1, vi.getY() + j * delta1, vi.getZ());

                            LoadDraw draw = new LoadDraw.DZ(vo, view, null, rot);
                            draw.setRepresents(faces);
                            draw.setDelta(heigth);

                            if (rdz > 0) {
                              draw.setOrientation(1);
                              draw.setLabelOn(false);

                            } else if (rdz < 0) {
                              draw.setOrientation(-1);
                              draw.setLabelOn(false);

                            }
                            loadDraw.add(draw);
                          }
                        }
                      }

                      // Restraint RX
                      if (rrx != 0.0) {
                        for (int i = 0; i < 5; i++) {
                          for (int j = 0; j < 5; j++) {
                            IPoint3d vo = new IPoint3d(vi.getX() + i * delta1, vi.getY() + j * delta1, vi.getZ());

                            LoadDraw draw;
                            if (((AttributesController) this.view.getController()).getIntFrame().getCombinable()
                                .getAnalysisModel() instanceof Plate) {
                              draw = new LoadDraw.RXPlate(vo, view, null, rot);
                            } else {
                              draw = new LoadDraw.RX(vo, view, null, rot);
                            }
                            draw.setRepresents(faces);
                            draw.setDelta(heigth);

                            if (rrx > 0) {
                              draw.setOrientation(1);
                              draw.setLabelOn(false);

                            } else if (rrx < 0) {
                              draw.setOrientation(-1);
                              draw.setLabelOn(false);

                            }
                            loadDraw.add(draw);
                          }
                        }
                      }

                      // Restraint RY
                      if (rry != 0.0) {
                        for (int i = 0; i < 5; i++) {
                          for (int j = 0; j < 5; j++) {
                            IPoint3d vo = new IPoint3d(vi.getX() + i * delta1, vi.getY() + j * delta1, vi.getZ());

                            LoadDraw draw;
                            if (((AttributesController) this.view.getController()).getIntFrame().getCombinable()
                                .getAnalysisModel() instanceof Plate) {
                              draw = new LoadDraw.RYPlate(vo, view, null, rot);
                            } else {
                              draw = new LoadDraw.RY(vo, view, null, rot);
                            }
                            draw.setRepresents(faces);
                            draw.setDelta(heigth);

                            if (rry > 0) {
                              draw.setOrientation(1);
                              draw.setLabelOn(false);

                            } else if (rry < 0) {
                              draw.setOrientation(-1);
                              draw.setLabelOn(false);

                            }
                            loadDraw.add(draw);
                          }
                        }
                      }

                      // Restraint RZ
                      if (rrz != 0.0) {
                        for (int i = 0; i < 5; i++) {
                          for (int j = 0; j < 5; j++) {
                            IPoint3d vo = new IPoint3d(vi.getX() + i * delta1, vi.getY() + j * delta1, vi.getZ());

                            LoadDraw draw = new LoadDraw.RZ(vo, view, null, rot);
                            draw.setRepresents(faces);
                            draw.setDelta(heigth);

                            if (rrz > 0) {
                              draw.setOrientation(1);
                              draw.setLabelOn(false);

                            } else if (rrz < 0) {
                              draw.setOrientation(-1);
                              draw.setLabelOn(false);

                            }
                            loadDraw.add(draw);
                          }
                        }
                      }
                    }
                  }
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
      ListIterator<Draw> sts = loadDraw.listIterator();

      while (sts.hasNext()) {
        draw = sts.next();
        draw.draw(gl);
      }
    }
  }

  /**
   * Transforms a point from local to global coordinate system.
   * 
   * @param p A point in local coordinate system
   * @param rot local rotation matrix
   * @param edge edge
   * @return The point in global coordinate system.
   */
  public IPoint3d toGlobal(IPoint3d p, IMatrix rot, Edge edge) {
    if (combinable.getAnalysisModel() instanceof Plane || combinable.getAnalysisModel() instanceof Plate) {
      double[][] m = {
          { edge.getVStart().getCoords().getX(), edge.getVStart().getCoords().getY(),
              edge.getVStart().getCoords().getZ() },
          { edge.getVEnd().getCoords().getX(), edge.getVEnd().getCoords().getY(), edge.getVEnd().getCoords().getZ() } };
      IMatrix matrix = new IMatrix(m);
      if (combinable.getAnalysisModel() instanceof Plane) {
        rot = ((Plane) combinable.getAnalysisModel()).getEdgeRotationMatrix(matrix);
      } else if (combinable.getAnalysisModel() instanceof Plate) {
        rot = ((Plate) combinable.getAnalysisModel()).getEdgeRotationMatrix(matrix);
      }
    }
    IVector pVector = p.toVector();
    IPoint3d initialNode = edge.getVStart().getCoords();
    IMatrix rotation = new IMatrix(rot.getMatrix());
    rotation.transpose();
    IVector temp = new IVector(pVector.getSize());
    temp.mul(rotation, pVector);
    temp.add(initialNode.toVector());
    return (new IPoint3d(temp.getElement(0), temp.getElement(1), temp.getElement(2)));
  }

  /**
   * The method return the center's coordinates of the face passed as parameter.
   * 
   * @param f the face.
   * @return the coordinates.
   */
  public IPoint3d center(Face f) {
    LinkedList<Vertex> verticesList = new LinkedList<Vertex>();
    for (int i = 0; i < f.getLoopList().get(0).getHalfEdgeList().size(); i++) {
      verticesList.add(f.getLoopList().get(0).getHalfEdgeList().get(i).getVertex());
    }
    double x = 0;
    double y = 0;
    double z = 0;
    for (int i = 0; i < verticesList.size(); i++) {
      // IMatrix m = new IMatrix(4, 4);
      // m = this.view.getViewStateJOGL().getGeoTransform().getMatrix();
      IMatrix pt = new IMatrix(1, 4);
      pt.setElement(0, 0, (verticesList.get(i)).getCoords().getX());
      pt.setElement(0, 1, (verticesList.get(i)).getCoords().getY());
      pt.setElement(0, 2, (verticesList.get(i)).getCoords().getZ());
      pt.setElement(0, 3, 1);
      // pt.mul(m);
      x += pt.getElement(0, 0);
      y += pt.getElement(0, 1);
      z += pt.getElement(0, 2);
    }
    return (new IPoint3d(x / verticesList.size(), y / verticesList.size(), z / verticesList.size()));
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
    this.elementLoadVisualizable = (ElementLoadVisualizable) visualizable;
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.commons.controller.Composable#getVisualizable()
   * @return visualizable
   */
  public Visualizable getVisualizable() {

    return elementLoadVisualizable;
  }

}
