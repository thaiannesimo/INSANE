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

import java.awt.Point;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.ListIterator;

import br.ufmg.dees.insane.analysisModel.Plate;
import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.draw.Draw;
import br.ufmg.dees.insane.commons.draw.NodalLoadDraw;
import br.ufmg.dees.insane.commons.view.jogl.IViewJOGL;
import br.ufmg.dees.insane.commons.visualizable.NodalLoadVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.attributes.view.AttributesViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import com.jogamp.opengl.GL2;
import com.jogamp.opengl.GLAutoDrawable;

/**
 * The class compose the edges.
 * @author Samuel Silva Penna
 * @since September 2007
 */
public class NodalLoadsComposer implements Composable {

	private IViewJOGL view;
	private ArrayList<Draw> nodalLoadsDraw = new ArrayList<Draw>();
	public static final String NODAL_LOADS_COMPOSER = "NODAL_LOADS_COMPOSER";
	private LinkedList<Vertex> vertices;
	private AttributesViewState attributesViewState;
	private NodalLoadVisualizable nodalLoadsVisualizable;

	/**
	 * The Constructor method for this class.
	 */
	public NodalLoadsComposer() {

	}

	/**
	 * The Constructor method for this class.
	 * @param view The view
	 * @param model model
	 */
	public NodalLoadsComposer(IViewJOGL view, HalfEdgeDataStructure model) {
		this.view = view;
		this.attributesViewState = ((AttributesViewState) view.getViewStateJOGL());
		this.nodalLoadsVisualizable = ((AttributesViewState) view.getViewStateJOGL()).getNodalLoadVisualizable();
		this.vertices = model.getVerticesList();
	}

	/** {@inheritDoc} */

	public void compose() {
		if (this.nodalLoadsVisualizable.isOn() && !this.attributesViewState.isInAction()) {
			// if (((AttributesViewState) ((IViewJOGL)
			// view).getControllerJOGL()).getVisibleVerticesList().size() == 0) {
			nodalLoadsCompose();
			// } else {
			// nodalLoadsComposeSelection();
			// }
		}
	}

	/**
	 * The method compose the restraints.
	 */
	private void nodalLoadsCompose() {
		nodalLoadsDraw = new ArrayList<Draw>();

		Iterator<Vertex> itr = this.vertices.iterator();
		while (itr.hasNext()) {
			Vertex vertices = itr.next();
			if (!attributesViewState.getVertexVisualizable().getInvisibleList().contains(vertices)) {
				boolean nLFx = false;
				boolean nLFy = false;
				boolean nLFz = false;
				boolean nLMx = false;
				boolean nLMy = false;
				boolean nLMz = false;

				if (vertices.getValues().containsKey("Force-Dx")) {
					if (((Double) vertices.getValue("Force-Dx")) != 0.0) {
						nLFx = true;
					}
				}
				if (vertices.getValues().containsKey("Force-Dy")) {
					if (((Double) vertices.getValue("Force-Dy")) != 0.0) {
						nLFy = true;
					}
				}
				if (vertices.getValues().containsKey("Force-Dz")) {
					if (((Double) vertices.getValue("Force-Dz")) != 0.0) {
						nLFz = true;
					}
				}
				if (vertices.getValues().containsKey("Force-Rx")) {
					if (((Double) vertices.getValue("Force-Rx")) != 0.0) {
						nLMx = true;
					}
				}
				if (vertices.getValues().containsKey("Force-Ry")) {
					if (((Double) vertices.getValue("Force-Ry")) != 0.0) {
						nLMy = true;
					}
				}
				if (vertices.getValues().containsKey("Force-Rz")) {
					if (((Double) vertices.getValue("Force-Rz")) != 0.0) {
						nLMz = true;
					}
				}

				// Nodal Load DX
				if (nLFx) {
					Draw draw = new NodalLoadDraw.DX(vertices.getCoords(), this.view, vertices);
					draw.setRepresents(vertices);
					if (((Double) vertices.getValue("Force-Dx")) > 0) {
						draw.setOrientation(1);
						draw.setLabelOn(false);
						draw.setLabel("" + (vertices.getValue("Force-Dx")));

					} else if (((Double) vertices.getValue("Force-Dx")) < 0) {
						draw.setOrientation(-1);
						draw.setLabelOn(false);
						draw.setLabel("" + (vertices.getValue("Force-Dx")));
					}
					nodalLoadsDraw.add(draw);
				}

				// Nodal Load DY
				if (nLFy) {
					Draw draw = new NodalLoadDraw.DY(vertices.getCoords(), this.view, vertices);
					draw.setRepresents(vertices);
					if (((Double) vertices.getValue("Force-Dy")) > 0) {
						draw.setOrientation(1);
						draw.setLabelOn(false);
						draw.setLabel("" + (vertices.getValue("Force-Dy")));
					} else if (((Double) vertices.getValue("Force-Dy")) < 0) {
						draw.setOrientation(-1);
						draw.setLabelOn(false);
						draw.setLabel("" + (vertices.getValue("Force-Dy")));
					}
					nodalLoadsDraw.add(draw);
				}
				if (nLFz) {
					Draw draw = new NodalLoadDraw.DZ(vertices.getCoords(), this.view, vertices);
					draw.setRepresents(vertices);
					if (((Double) vertices.getValue("Force-Dz")) > 0) {
						draw.setOrientation(1);
						draw.setLabelOn(false);
						draw.setLabel("" + (vertices.getValue("Force-Dz")));
					} else if (((Double) vertices.getValue("Force-Dz")) < 0) {
						draw.setOrientation(-1);
						draw.setLabelOn(false);
						draw.setLabel("" + (vertices.getValue("Force-Dz")));
					}
					nodalLoadsDraw.add(draw);
				}
				if (nLMx) {
					Draw draw;
					if (((AttributesController) this.view.getControllerJOGL()).getIntFrame().getCombinable().getAnalysisModel() instanceof Plate) {
						draw = new NodalLoadDraw.RXPlate(vertices.getCoords(), this.view, vertices);
					} else {
						draw = new NodalLoadDraw.RX(vertices.getCoords(), this.view, vertices);
					}
					draw.setRepresents(vertices);
					if (((Double) vertices.getValue("Force-Rx")) > 0) {
						draw.setOrientation(1);
					} else if (((Double) vertices.getValue("Force-Rx")) < 0) {
						draw.setOrientation(-1);
					}
					nodalLoadsDraw.add(draw);
				}
				if (nLMy) {
					Draw draw;
					if (((AttributesController) this.view.getControllerJOGL()).getIntFrame().getCombinable().getAnalysisModel() instanceof Plate) {
						draw = new NodalLoadDraw.RYPlate(vertices.getCoords(), this.view, vertices);
					} else {
						draw = new NodalLoadDraw.RY(vertices.getCoords(), this.view, vertices);
					}
					draw.setRepresents(vertices);
					if (((Double) vertices.getValue("Force-Ry")) > 0) {
						draw.setOrientation(1);
					} else if (((Double) vertices.getValue("Force-Ry")) < 0) {
						draw.setOrientation(-1);
					}
					nodalLoadsDraw.add(draw);
				}
				if (nLMz) {
					Draw draw = new NodalLoadDraw.RZ(vertices.getCoords(), this.view, vertices);
					draw.setRepresents(vertices);
					if (((Double) vertices.getValue("Force-Rz")) > 0) {
						draw.setOrientation(1);
					} else if (((Double) vertices.getValue("Force-Rz")) < 0) {
						draw.setOrientation(-1);
					}
					nodalLoadsDraw.add(draw);
				}
			}
		} // end loop of vertices
	}

	/** {@inheritDoc} */
	public void display(GLAutoDrawable dr) {
		GL2 gl = dr.getGL().getGL2();
		if (this.nodalLoadsVisualizable.isOn() && !this.view.getViewStateJOGL().isInAction()) {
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
