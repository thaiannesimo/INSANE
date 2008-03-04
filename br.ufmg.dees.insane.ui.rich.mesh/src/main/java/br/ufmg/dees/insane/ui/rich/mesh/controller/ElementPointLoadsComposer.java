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
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.NodalLoadDraw;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshLoading;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshPointLoad;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/**
 * The framed element pointLoads composer for the Mesh model.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 27/10/2007
 * @version 10/01/2008
 */

// ****************************************************************************
public class ElementPointLoadsComposer implements Composable {

	private IView					view;
	private MeshPrepModel			meshPrepModel;
	private ArrayList<Draw>			elemPointLoadsDrawList;
	private NodalLoadVisualizable	nodalLoadVisualizable;
	private StringPointValues 		dofLabels;
	public static final String		ELEMPTLOADS_COMPOSER	= "ELEMPTLOADS_COMPOSER";

// ****************************************************************************

	/** The default constructor. */
	public ElementPointLoadsComposer() {
	}

// ****************************************************************************

	/** 
	 * This constructor receives the view and the meshModel.
	 * @param view The IView
	 * @param mdl The MeshPrepModel
	 */
	public ElementPointLoadsComposer(IView view, MeshPrepModel mdl) {
		this.view = view;
		this.meshPrepModel = mdl;
		this.nodalLoadVisualizable = view.getViewState().getNodalLoadVisualizable();
	}

// ****************************************************************************

	/** {@inheritDoc} */
	@SuppressWarnings("unchecked")
	public void compose() {
		elemPointLoadsDrawList = new ArrayList<Draw>();

		PlanarSubdivision plnSub = meshPrepModel.getDataStructure().getPlanarSubdivision();

		// Composing the loads applied on boundaries of plane elements.
		ListIterator<Edge> itr1 = plnSub.getEdgeList().listIterator();
		while (itr1.hasNext()) {
			Edge elem = itr1.next();
			Vertex v1 = elem.getVStart();
        	dofLabels = ((StringPointValues) v1.getValue("DOF_LABELS"));
			this.makePlanePointLoadsDraw(elem.getId());
		} 
		
		// Composing the loads applied on elements.
		ListIterator<Face> itr2 = plnSub.getFaceList().listIterator();
		while (itr2.hasNext()) {
			Face elem = itr2.next();
        	ArrayList<String> incidence = (ArrayList<String>) elem.getValue("INCIDENCE");
        	Vertex v1 = meshPrepModel.getDataStructure().getVertex(incidence.get(0));
        	dofLabels = ((StringPointValues) v1.getValue("DOF_LABELS"));
			this.makePlanePointLoadsDraw(elem.getId());
		}
	}
	
// ****************************************************************************
	
	/**
	 * Makes the plane point loads draw list.
	 * @param idElem The id of the element.
	 */
	private void makePlanePointLoadsDraw(String idElem) {
		ArrayList<MeshLoading> loadingList = meshPrepModel.getLoadingList();
		
		int nl = loadingList.size();
		for (int i = 0; i < nl; i++) {
			MeshLoading loading = loadingList.get(i);
			
			if (loading.getIsVisible()) {
				ArrayList<MeshPointLoad> mplList = loading.getElmPointLoad(idElem);
				
				if (mplList != null) {
					int id = 0;
					for (int j = 0; j < mplList.size(); j++) {
						id = j + 1;
						DoublePointValues dpv = mplList.get(j).getLoads();
						IPoint3d pt = mplList.get(j).getCoord();
						composePointLoad(loading, pt, dpv, id);
					}  // end of for j
				} // end if (mplList != null)
			} // end if (loading.getIsVisible())
		} 
	}

// ****************************************************************************

	/**
	 * Composes the elemPointLoadsDrawList to each MeshPointLoad. 
	 * @param loading The current MeshLoading
	 * @param pt A IPoint3d
	 * @param dpv The DoublePointValues
	 * @param id The id of the point load.
	 */
	private void composePointLoad(MeshLoading loading, IPoint3d pt, DoublePointValues dpv, int id) {

		Color loadColor = loading.getColor();
		IPoint3d p3d = pt;

		for (int i = 0; i < dofLabels.getSize(); i++) {
			String dof = dofLabels.getStringPointValue(i);
			
			if (dof.equalsIgnoreCase("Dx")) {
				double fx = dpv.getDoublePointValue(i);
				if (fx != 0) {
					NodalLoadDraw draw = new NodalLoadDraw.FX(p3d, this.view, fx);
					draw.setLabel("Fx = " + fx);
					draw.setLabelAngle(0);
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
					elemPointLoadsDrawList.add(draw);
				}
			}
			if (dof.equalsIgnoreCase("Dy")) {
				double fy = dpv.getDoublePointValue(i);
				if (fy != 0) {
					NodalLoadDraw draw = new NodalLoadDraw.FY(p3d, this.view, fy);
					draw.setLabel("Fy = " + fy);
					draw.setLabelAngle(Math.PI / 2);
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
					elemPointLoadsDrawList.add(draw);
				}
			}
			if (dof.equalsIgnoreCase("Dz")) {
				double fz = dpv.getDoublePointValue(i);
				if (fz != 0) {
					NodalLoadDraw draw = new NodalLoadDraw.FZ(p3d, this.view, fz);
					draw.setLabel("Fz = " + fz);
					draw.setLabelAngle(0);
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
					elemPointLoadsDrawList.add(draw);	
				}
			}
			if (dof.equalsIgnoreCase("Rx")) {
				double mx = dpv.getDoublePointValue(i);
				if (mx != 0) {
					NodalLoadDraw draw = new NodalLoadDraw.MX(p3d, this.view, mx);
					draw.setLabel("Mx = " + mx);
					draw.setLabelAngle(0);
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
					elemPointLoadsDrawList.add(draw);
				}
			}
			if (dof.equalsIgnoreCase("Ry")) {
				double my = dpv.getDoublePointValue(i);
				if (my != 0) {
					NodalLoadDraw draw = new NodalLoadDraw.MY(p3d, this.view, my);
					draw.setLabel("My = " + my);
					draw.setLabelAngle(Math.PI / 2);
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
					elemPointLoadsDrawList.add(draw);
				}
			}
			if (dof.equalsIgnoreCase("Rz")) {
				double mz = dpv.getDoublePointValue(i);
				if (mz != 0) {
					NodalLoadDraw draw = new NodalLoadDraw.MZ(p3d, this.view, mz);
					draw.setLabel("Mz = " + mz);
					draw.setLabelAngle(0);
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
					elemPointLoadsDrawList.add(draw);	
				}
			}
		}
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void draw(Graphics2D g) {
		ListIterator<Draw> sts = elemPointLoadsDrawList.listIterator();
		while (sts.hasNext()) {
			NodalLoadDraw pointLoadDraw = (NodalLoadDraw) sts.next();
			pointLoadDraw.draw(g);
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
	public void unSelectAll() {
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public String getLabel() {
		return ElementPointLoadsComposer.ELEMPTLOADS_COMPOSER;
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
	public ArrayList<Draw> getElemPointLoadsDrawList() {
		return elemPointLoadsDrawList;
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
