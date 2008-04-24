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
package br.ufmg.dees.insane.ui.rich.mesh.controller;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.visualizable.NodalLoadVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.draw.NodalLoadDraw;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshLoading;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/**
 * The vertex composer for the Mesh/FEM model.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 02/10/2007
 * @version 08/03/2008
 */
public class NodalLoadsComposer implements Composable {

	private IView						view;
	private MeshPrepModel				meshPrepModel;
	private ArrayList<NodalLoadDraw>	nodalLoadsDrawList;
	private NodalLoadVisualizable		nodalLoadVisualizable;
	public static final String			NODELOADS_COMPOSER	= "NODELOADS_COMPOSER";

// ****************************************************************************

	/** The default constructor. */
	public NodalLoadsComposer() {
	}

// ****************************************************************************

	/** 
	 * This constructor receives the view and the meshModel.
	 * @param view The IView.
	 * @param mdl The MeshPrepModel.
	 */
	public NodalLoadsComposer(IView view, MeshPrepModel mdl) {
		this.view = view;
		this.meshPrepModel = mdl;
		this.nodalLoadVisualizable = view.getViewState().getNodalLoadVisualizable();
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void compose() {
		if (nodalLoadVisualizable.isOn()) {
			nodalLoadsDrawList = new ArrayList<NodalLoadDraw>();

			PlanarSubdivision plnSub = meshPrepModel.getDataStructure().getPlanarSubdivision();

			ArrayList<MeshLoading> loadingList = meshPrepModel.getLoadingList();

			ListIterator<Vertex> itrNode = plnSub.getVertexList().listIterator();
			while (itrNode.hasNext()) {
				Vertex node = itrNode.next();
				IPoint3d p3d = node.getCoords();
				StringPointValues dofLabels = ((StringPointValues) node.getValue("DOF_LABELS"));

				int nl = loadingList.size();
				for (int k = 0; k < nl; k++) {
					MeshLoading loading = loadingList.get(k);
					Color loadColor = loading.getColor();
					DoublePointValues dpv = (DoublePointValues) loading.getNodalValues(node);
					
					if (dpv != null &&  loading.getIsVisible()) {
						
						for (int i = 0; i < dofLabels.getSize(); i++) {
							String dof = dofLabels.getStringPointValue(i);
							
							if (dof.equalsIgnoreCase("Dx")) {
								double fx = dpv.getDoublePointValue(i);
								if (fx != 0) {
									NodalLoadDraw draw = new NodalLoadDraw.FX(p3d, this.view, fx);
									draw.setLabel("Fx = " + fx);
									draw.setLabelAngle(0);
									draw.setLabelColor(loadColor);
									draw.setLoadColor(loadColor);
									draw.setLabelOn(nodalLoadVisualizable.isLabelOn());
									draw.setLabelSize(nodalLoadVisualizable.getLabelSize());
									draw.setCoordsOn(nodalLoadVisualizable.isCoordsOn());
									draw.setCoordsSize(nodalLoadVisualizable.getCoordsSize());
									if (fx > 0) {
										draw.setAngle(0);
									} else {
										draw.setAngle(Math.PI);
									}
									nodalLoadsDrawList.add(draw);
								}
							}
							if (dof.equalsIgnoreCase("Dy")) {
								double fy = dpv.getDoublePointValue(i);
								if (fy != 0) {
									NodalLoadDraw draw = new NodalLoadDraw.FY(p3d, this.view, fy);
									draw.setLabel("Fy = " + fy);
									draw.setLabelAngle(Math.PI / 2);
									draw.setLabelColor(loadColor);
									draw.setLoadColor(loadColor);
									draw.setLabelOn(nodalLoadVisualizable.isLabelOn());
									draw.setLabelSize(nodalLoadVisualizable.getLabelSize());
									draw.setCoordsOn(nodalLoadVisualizable.isCoordsOn());
									draw.setCoordsSize(nodalLoadVisualizable.getCoordsSize());
									if (fy > 0) {
										draw.setAngle(0);
									} else {
										draw.setAngle(Math.PI);
									}
									nodalLoadsDrawList.add(draw);
								}
							}
							if (dof.equalsIgnoreCase("Dz")) {
								double fz = dpv.getDoublePointValue(i);
								if (fz != 0) {
									NodalLoadDraw draw = new NodalLoadDraw.FZ(p3d, this.view, fz);
									draw.setLabel("Fz = " + fz);
									draw.setLabelAngle(0);
									draw.setLabelColor(loadColor);
									draw.setLoadColor(loadColor);
									draw.setLabelOn(nodalLoadVisualizable.isLabelOn());
									draw.setLabelSize(nodalLoadVisualizable.getLabelSize());
									draw.setCoordsOn(nodalLoadVisualizable.isCoordsOn());
									draw.setCoordsSize(nodalLoadVisualizable.getCoordsSize());
									if (fz > 0) {
										draw.setAngle(0);
									} else {
										draw.setAngle(Math.PI);
									}
									nodalLoadsDrawList.add(draw);	
								}
							}
							if (dof.equalsIgnoreCase("Rx")) {
								double mx = dpv.getDoublePointValue(i);
								if (mx != 0) {
									NodalLoadDraw draw = new NodalLoadDraw.MX(p3d, this.view, mx);
									draw.setLabel("Mx = " + mx);
									draw.setLabelAngle(0);
									draw.setLabelColor(loadColor);
									draw.setLoadColor(loadColor);
									draw.setLabelOn(nodalLoadVisualizable.isLabelOn());
									draw.setLabelSize(nodalLoadVisualizable.getLabelSize());
									draw.setCoordsOn(nodalLoadVisualizable.isCoordsOn());
									draw.setCoordsSize(nodalLoadVisualizable.getCoordsSize());
									if (mx > 0) {
										draw.setAngle(0);
									} else {
										draw.setAngle(Math.PI);
									}
									nodalLoadsDrawList.add(draw);
								}
							}
							if (dof.equalsIgnoreCase("Ry")) {
								double my = dpv.getDoublePointValue(i);
								if (my != 0) {
									NodalLoadDraw draw = new NodalLoadDraw.MY(p3d, this.view, my);
									draw.setLabel("My = " + my);
									draw.setLabelAngle(Math.PI / 2);
									draw.setLabelColor(loadColor);
									draw.setLoadColor(loadColor);
									draw.setLabelOn(nodalLoadVisualizable.isLabelOn());
									draw.setLabelSize(nodalLoadVisualizable.getLabelSize());
									draw.setCoordsOn(nodalLoadVisualizable.isCoordsOn());
									draw.setCoordsSize(nodalLoadVisualizable.getCoordsSize());
									if (my > 0) {
										draw.setAngle(0);
									} else {
										draw.setAngle(Math.PI);
									}
									nodalLoadsDrawList.add(draw);
								}
							}
							if (dof.equalsIgnoreCase("Rz")) {
								double mz = dpv.getDoublePointValue(i);
								if (mz != 0) {
									NodalLoadDraw draw = new NodalLoadDraw.MZ(p3d, this.view, mz);
									draw.setLabel("Mz = " + mz);
									draw.setLabelAngle(0);
									draw.setLabelColor(loadColor);
									draw.setLoadColor(loadColor);
									draw.setLabelOn(nodalLoadVisualizable.isLabelOn());
									draw.setLabelSize(nodalLoadVisualizable.getLabelSize());
									draw.setCoordsOn(nodalLoadVisualizable.isCoordsOn());
									draw.setCoordsSize(nodalLoadVisualizable.getCoordsSize());
									if (mz > 0) {
										draw.setAngle(0);
									} else {
										draw.setAngle(Math.PI);
									}
									nodalLoadsDrawList.add(draw);	
								}
							}
						}					
					} // if loading is visible
				} // for
			} // While
		}
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void draw(Graphics2D g) {
		if (nodalLoadVisualizable.isOn()) {
			ListIterator<NodalLoadDraw> itr = nodalLoadsDrawList.listIterator();
			while (itr.hasNext()) {
				NodalLoadDraw nodeLoadDraw = (NodalLoadDraw) itr.next();
				nodeLoadDraw.draw(g);
			}
		}
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void select(Point p) {
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void selectAll() {
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void deSelectAll() {
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public String getLabel() {
		return NodalLoadsComposer.NODELOADS_COMPOSER;
	}

// ****************************************************************************

	/**
	 * Verifies if contains a 2d point.
	 * @param p2d The Point2D.
	 * @return false
	 */
	public boolean contains(Point2D p2d) {
		return false;
	}

// ****************************************************************************

	/**
	 * Verifies if contains a 3d point.
	 * @param p3d The IPoint3d.
	 * @return false
	 */
	public boolean contains(IPoint3d p3d) {
		return false;
	}

// ****************************************************************************

	/**
	 * @return the restraintsDrawList
	 */
	public ArrayList<NodalLoadDraw> getNodalLoadsDrawList() {
		return nodalLoadsDrawList;
	}

	/** {@inheritDoc} */
	public Visualizable getVisualizable() {
		return nodalLoadVisualizable;
	}

	/** {@inheritDoc} */
	public void setVisualizable(Visualizable visualizable) {
		this.nodalLoadVisualizable = (NodalLoadVisualizable) visualizable;

	}

// ****************************************************************************
}
