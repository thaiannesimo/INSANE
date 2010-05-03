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
package br.ufmg.dees.insane.ui.rich.meshJOGL.controller;

import java.awt.Point;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.ListIterator;

import javax.media.opengl.GL;
import javax.media.opengl.GLAutoDrawable;

import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.visualizable.NodalLoadVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.drawJOGL.NodalLoadDraw;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.Composable;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.ui.rich.meshJOGL.view.AttributesView;
import br.ufmg.dees.insane.ui.rich.meshJOGL.view.AttributesViewState;
import br.ufmg.dees.insane.ui.rich.meshJOGL.view.MeshJOGLViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.loads.LoadCombinationUtil;
import br.ufmg.dees.insane.util.loads.LoadingUtil;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;

/**
 * The class compose the nodal loads.
 * @author Samuel Silva Penna, Carlos Henrique Belem Vilela, Debora Coelho
 *         Cordeiro
 * @since 13 November 2009
 */
public class NodalLoadsComposer implements Composable {

	private IViewJOGL view;
	private ArrayList<NodalLoadDraw> nodalLoadDraw = new ArrayList<NodalLoadDraw>();
	public static final String NODAL_LOADS_COMPOSER = "NODAL_LOADS_COMPOSER";
	private AttributesViewState attributesViewState;
	private LinkedList<Vertex> vertices;
	private MeshJOGLViewState meshViewState;
	private NodalLoadVisualizable nodalLoadVisualizable;
	private Combinable combinable;
	// private ArrayList<String> dof;

	/**
	 * The Constructor method for this class.
	 */
	public NodalLoadsComposer() {

	}

	/**
	 * The Constructor method for this class.
	 * @param view The view
	 */
	public NodalLoadsComposer(IViewJOGL view) {
		this.view = view;
		this.combinable = ((InternalInterface) ((AttributesView) view).getParent()).getCombinable();
		// this.dof = combinable.getAnalysisModelDOFLabels().getPointValue();

		this.vertices = new LinkedList<Vertex>();

		try {
			this.meshViewState = ((MeshJOGLViewState) view.getViewStateJOGL());
			this.nodalLoadVisualizable = meshViewState.getNodalLoadVisualizable();
		} catch (ClassCastException e) {
			this.attributesViewState = ((AttributesViewState) view.getViewStateJOGL());
			this.nodalLoadVisualizable = attributesViewState.getNodalLoadVisualizable();
		}

	}

	/** {@inheritDoc} */

	public void compose() {

		if (this.nodalLoadVisualizable.isOn()) {
			nodalLoadsCompose();
		}
	}

	/**
	 * The method compose the NODAL LOADS.
	 */
	private void nodalLoadsCompose() {
		try {
			LoadingUtil loading = null;
			LoadCombinationUtil loadCombinationUtil = null;

			for (int f = 0; f < combinable.getLoadCombinations().size(); f++) {
				if (combinable.getLoadCombinations().get(f).getLabel().equals(((MeshJOGLController) view.getControllerJOGL()).getVisibleLoadCombination())) {
					loadCombinationUtil = combinable.getLoadCombinations().get(f);

					for (int u = 0; u < loadCombinationUtil.getLoadCasesList().size(); u++) {
						if (u == 1) {
							System.out.println("1");
						}
						
						if (((MeshJOGLController) view.getControllerJOGL()).getVisibleLoads().get(loadCombinationUtil.getLabel()).contains(loadCombinationUtil.getLoadCasesList().get(u).getLabel())) {
							loading = loadCombinationUtil.getLoadCasesList().get(u).getLoading();
							ArrayList<String> directions = combinable.getAnalysisModelDOFLabels().getPointValue();

							HashMap<String, DoublePointValues> map = loading.getNodalLoads();
							ArrayList<String> list = new ArrayList<String>();
							list.addAll(map.keySet());

							for (int j = 0; j < list.size(); j++) {
								vertices.add(view.getControllerJOGL().getDataStructure().getVertex(list.get(j)));
							}

							nodalLoadDraw = new ArrayList<NodalLoadDraw>();
							Vertex vertex = new Vertex();

							Iterator<Vertex> itr = this.vertices.iterator();
							while (itr.hasNext()) {
								vertex = itr.next();
								DoublePointValues values = map.get(vertex.getId());
								HashMap<String, Double> vdMap = new HashMap<String, Double>();
								for (int i = 0; i < directions.size(); i++) {
									vdMap.put(directions.get(i), values.getPointValue(i));
								}

								// if
								// (!viewState.getVertexVisualizable().getInvisibleList().contains(vertex))
								// {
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
									NodalLoadDraw draw = new NodalLoadDraw.DX(vertex.getCoords(), this.view, vertex);
									if (rdx > 0) {
										draw.setOrientation(1);
										draw.setLabelOn(false);

									} else if (rdx < 0) {
										draw.setOrientation(-1);
										draw.setLabelOn(false);

									}
									nodalLoadDraw.add(draw);
								}

								// RESTRAINT DY
								if (rdy != 0.0) {
									NodalLoadDraw draw = new NodalLoadDraw.DY(vertex.getCoords(), this.view, vertex);
									if (rdy > 0) {
										draw.setOrientation(1);
										draw.setLabelOn(false);

									} else if (rdy < 0) {
										draw.setOrientation(-1);
										draw.setLabelOn(false);

									}
									nodalLoadDraw.add(draw);
								}

								// RESTRAINT DZ
								if (rdz != 0.0) {
									NodalLoadDraw draw = new NodalLoadDraw.DZ(vertex.getCoords(), this.view, vertex);
									if (rdz > 0) {
										draw.setOrientation(1);
										draw.setLabelOn(false);

									} else if (rdz < 0) {
										draw.setOrientation(-1);
										draw.setLabelOn(false);

									}
									nodalLoadDraw.add(draw);
								}

								// Restraint RX
								if (rrx != 0.0) {
									NodalLoadDraw draw = new NodalLoadDraw.RX(vertex.getCoords(), this.view, vertex);
									if (rrx > 0) {
										draw.setOrientation(1);
										draw.setLabelOn(false);

									} else if (rrx < 0) {
										draw.setOrientation(-1);
										draw.setLabelOn(false);

									}
									nodalLoadDraw.add(draw);
								}

								// Restraint RY
								if (rry != 0.0) {
									NodalLoadDraw draw = new NodalLoadDraw.RY(vertex.getCoords(), this.view, vertex);
									if (rry > 0) {
										draw.setOrientation(1);
										draw.setLabelOn(false);

									} else if (rry < 0) {
										draw.setOrientation(-1);
										draw.setLabelOn(false);

									}
									nodalLoadDraw.add(draw);
								}

								// Restraint RZ
								if (rrz != 0.0) {
									NodalLoadDraw draw = new NodalLoadDraw.RZ(vertex.getCoords(), this.view, vertex);
									if (rrz > 0) {
										draw.setOrientation(1);
										draw.setLabelOn(false);

									} else if (rrz < 0) {
										draw.setOrientation(-1);
										draw.setLabelOn(false);

									}
									nodalLoadDraw.add(draw);
								}
							}
						}
					}
				}

			}

		} catch (NullPointerException e) {
			// TODO: handle exception
		}

	}

	/** {@inheritDoc} */
	public void display(GLAutoDrawable dr) {
		GL gl = dr.getGL();
		// gl.glEnable(GL.GL_BLEND);
		// gl.glBlendFunc(GL.GL_SRC_ALPHA, GL.GL_ONE);
		// if (this.nodalLoadVisualizable.isOn() &&
		// !this.view.getViewState().isInAction()) {
		// Draws supports
		NodalLoadDraw draw;
		ListIterator<NodalLoadDraw> sts = nodalLoadDraw.listIterator();
		while (sts.hasNext()) {
			draw = sts.next();
			draw.draw(gl);
		}
		// }
		gl.glDisable(GL.GL_BLEND);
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
		return nodalLoadVisualizable;
	}

	/** {@inheritDoc} */
	public void setVisualizable(Visualizable visualizable) {
		this.nodalLoadVisualizable = (NodalLoadVisualizable) visualizable;
	}

	/** {@inheritDoc} */
	public boolean isOn() {
		return this.nodalLoadVisualizable.isOn();
	}

	/** {@inheritDoc} */
	public void setIsOn(boolean isOn) {
		this.nodalLoadVisualizable.setIsOn(isOn);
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
