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
import java.awt.FontMetrics;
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
import br.ufmg.dees.insane.draw.StringLoadDraw;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshLoading;
import br.ufmg.dees.insane.ui.rich.prep.view.InquiryView;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;

/**
 * The vertex composer for the Mesh/FEM model.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 02/10/2007
 * @version 20/10/2007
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
		nodalLoadsDrawList = new ArrayList<NodalLoadDraw>();

		PlanarSubdivision plnSub = meshPrepModel.getDataStructure().getPlanarSubdivision();

		ArrayList<MeshLoading> loadingList = meshPrepModel.getLoadingList();

		ListIterator<Vertex> itrNode = plnSub.getVertexList().listIterator();
		while (itrNode.hasNext()) {
			Vertex node = itrNode.next();

			int nl = loadingList.size();
			for (int i = 0; i < nl; i++) {
				MeshLoading loading = loadingList.get(i);
				Color loadColor = loading.getColor();
				
				if (loading.getIsVisible()) {
					DoublePointValues dpv = (DoublePointValues) loading.getNodalValues(node);

					if (dpv != null) {
						double fx = dpv.getDoublePointValue(0);
						double fy = dpv.getDoublePointValue(1);
						double fz = dpv.getDoublePointValue(2);
						double mx = dpv.getDoublePointValue(3);
						double my = dpv.getDoublePointValue(4);
						double mz = dpv.getDoublePointValue(5);
						
						IPoint3d p3d = node.getCoords();

						if (fx != 0) {
							NodalLoadDraw draw = new NodalLoadDraw.FX(p3d, this.view, "Fx= " + fx);
							draw.setLabelAngle(0);
							draw.setLoadColor(loadColor);
							if (dpv.getDoublePointValue(0) > 0) {
								draw.setAngle(0);
							} else {
								draw.setAngle(Math.PI);
							}
							nodalLoadsDrawList.add(draw);
						}
						if (fy != 0) {
							NodalLoadDraw draw = new NodalLoadDraw.FY(p3d, this.view, "Fy= " + fy);
							draw.setLabelAngle(Math.PI / 2);
							draw.setLoadColor(loadColor);
							if (dpv.getDoublePointValue(1) > 0) {
								draw.setAngle(0);
							} else {
								draw.setAngle(Math.PI);
							}
							nodalLoadsDrawList.add(draw);
						}
						if (fz != 0) {
							NodalLoadDraw draw = new NodalLoadDraw.FZ(p3d, this.view, "Fz= " + fz);
							draw.setLabelAngle(0);
							draw.setLoadColor(loadColor);
							if (dpv.getDoublePointValue(2) > 0) {
								draw.setAngle(0);
							} else {
								draw.setAngle(Math.PI);
							}
							nodalLoadsDrawList.add(draw);
						}
						if (mx != 0) {
							NodalLoadDraw draw = new NodalLoadDraw.MX(p3d, this.view, "Mx= " + mx);
							draw.setLabelAngle(0);
							draw.setLoadColor(loadColor);
							if (dpv.getDoublePointValue(3) > 0) {
								draw.setAngle(0);
							} else {
								draw.setAngle(Math.PI);
							}
							nodalLoadsDrawList.add(draw);
						}
						if (my != 0) {
							NodalLoadDraw draw = new NodalLoadDraw.MY(p3d, this.view, "My= " + my);
							draw.setLabelAngle(Math.PI / 2);
							draw.setLoadColor(loadColor);
							if (dpv.getDoublePointValue(4) > 0) {
								draw.setAngle(0);
							} else {
								draw.setAngle(Math.PI);
							}
							nodalLoadsDrawList.add(draw);
						}
						if (mz != 0) {
							NodalLoadDraw draw = new NodalLoadDraw.MZ(p3d, this.view, "Mz= " + mz);
							draw.setLabelAngle(0);
							draw.setLoadColor(loadColor);
							if (dpv.getDoublePointValue(5) > 0) {
								draw.setAngle(0);
							} else {
								draw.setAngle(Math.PI);
							}
							nodalLoadsDrawList.add(draw);
						}
					} // if dpv != null
				} // if loading is visible
			} // for
		} // While
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void draw(Graphics2D g) {
		ListIterator<NodalLoadDraw> itr = nodalLoadsDrawList.listIterator();
		while (itr.hasNext()) {
			NodalLoadDraw nodeLoadDraw = (NodalLoadDraw) itr.next();
			nodeLoadDraw.draw(g);
			
			// Drawing the label
			String loadTxt = (String) nodeLoadDraw.getRepresents();
			StringLoadDraw strLoad = new StringLoadDraw();
			strLoad.setString(loadTxt);
			Point po = InquiryView.getPointTransformed(this.view, nodeLoadDraw.getVo());
			strLoad.setCentre(po);
			
			if (nodeLoadDraw.getAngle() == 0) {
				FontMetrics metrics = g.getFontMetrics();
				int txtWidth = metrics.stringWidth(loadTxt);
				strLoad.setLocation(new Point(po.x - (17 + txtWidth), po.y + 15));
			} else {
				strLoad.setLocation(new Point(po.x + 17, po.y + 15));
			}

			strLoad.setLabelOn(nodalLoadVisualizable.isLabelOn());
			strLoad.setFontSize(nodalLoadVisualizable.getLabelSize());
			strLoad.setStrColor(nodeLoadDraw.getLoadColor());
			strLoad.setAngle(nodeLoadDraw.getLabelAngle());
			strLoad.draw(g);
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
