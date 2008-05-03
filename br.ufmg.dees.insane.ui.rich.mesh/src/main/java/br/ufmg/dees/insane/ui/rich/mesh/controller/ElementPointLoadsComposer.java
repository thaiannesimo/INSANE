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

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.visualizable.NodalLoadVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.NodalLoadDraw;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshLoading;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshPointLoad;
import br.ufmg.dees.insane.ui.rich.prep.view.InquiryView;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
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
		if (nodalLoadVisualizable.isOn()) {
			elemPointLoadsDrawList = new ArrayList<Draw>();

			PlanarSubdivision plnSub = meshPrepModel.getDataStructure().getPlanarSubdivision();

			// Composing the loads applied on elements.
			ListIterator<Face> itr = plnSub.getFaceList().listIterator();
			while (itr.hasNext()) {
				Face face = itr.next();
				this.makePointLoadsDraw(face);
			}	
		}
	}
	
// ****************************************************************************
	
	/**
	 * Makes the plane point loads draw list.
	 * @param face The element.
	 */
	private void makePointLoadsDraw(Face face) {
		ArrayList<MeshLoading> loadingList = meshPrepModel.getLoadingList();
		
		int nl = loadingList.size();
		for (int i = 0; i < nl; i++) {
			MeshLoading loading = loadingList.get(i);
			
			if (loading.getIsVisible()) {
				ArrayList<MeshPointLoad> mplList = loading.getElmPointLoad(face.getId());
				
				if (mplList != null) {
					for (int j = 0; j < mplList.size(); j++) {
						DoublePointValues dpv = mplList.get(j).getLoads();
						IPoint3d pt = mplList.get(j).getGlobalCoords();
						composePointLoad(loading, pt, dpv, face);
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
	 * @param face The element.
	 */
	@SuppressWarnings("unchecked")
	private void composePointLoad(MeshLoading loading, IPoint3d pt, DoublePointValues dpv, Face face) {

    	ArrayList<String> incidence = (ArrayList<String>) face.getValue("INCIDENCE");
    	Vertex v1 = meshPrepModel.getDataStructure().getVertex(incidence.get(0));
    	Vertex v2 = meshPrepModel.getDataStructure().getVertex(incidence.get(1));
    	String am = ((String) face.getValue("ANALYSISMODEL"));
		AnalysisModel anModel = AnalysisModel.createInstance(am);
    	StringPointValues dofLabels = (anModel.getDOFLabels());
    	
    	double[] angles = {0, 0, 0};
    	double angleTxt = 0;
    	
    	if (face.getValues().containsKey("PTLOAD-ANGLES")) {
    		angles = (double[]) face.getValue("PTLOAD-ANGLES");
    		Point p1 = InquiryView.getPointTransformed(view, v1.getCoords());
    		Point p2 = InquiryView.getPointTransformed(view, v2.getCoords());
    		double angleElem = InquiryView.getAngleElem(p1, p2);
    		if (angleElem == 90.0) {
    			angleElem = angleElem * -1; 
    		}
    		angleTxt = Math.toRadians(angleElem);
    	}
    	
		Color loadColor = loading.getColor();
		IPoint3d p3d = pt;

		for (int i = 0; i < dofLabels.getSize(); i++) {
			String dof = dofLabels.getStringPointValue(i);
			
			if (dof.equalsIgnoreCase("Dx")) {
				double fx = dpv.getDoublePointValue(i);
				if (fx != 0) {
					NodalLoadDraw draw = new NodalLoadDraw.FX(p3d, this.view, fx);
					draw.setLabel("Fx = " + fx);
					draw.setLabelAngle(angleTxt);
					draw.setLabelColor(loadColor);
					draw.setLoadColor(loadColor);
					draw.setLabelOn(nodalLoadVisualizable.isLabelOn());
					draw.setLabelSize(nodalLoadVisualizable.getLabelSize());
					draw.setCoordsOn(nodalLoadVisualizable.isCoordsOn());
					draw.setCoordsSize(nodalLoadVisualizable.getCoordsSize());
					draw.setAngles(angles);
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
					draw.setLabelAngle(angleTxt + Math.PI / 2);
					draw.setLabelColor(loadColor);
					draw.setLoadColor(loadColor);
					draw.setLabelOn(nodalLoadVisualizable.isLabelOn());
					draw.setLabelSize(nodalLoadVisualizable.getLabelSize());
					draw.setCoordsOn(nodalLoadVisualizable.isCoordsOn());
					draw.setCoordsSize(nodalLoadVisualizable.getCoordsSize());
					draw.setAngles(angles);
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
					draw.setLabelAngle(angleTxt);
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
					elemPointLoadsDrawList.add(draw);	
				}
			}
			if (dof.equalsIgnoreCase("Rx")) {
				double mx = dpv.getDoublePointValue(i);
				if (mx != 0) {
					NodalLoadDraw draw = new NodalLoadDraw.MX(p3d, this.view, mx);
					draw.setLabel("Mx = " + mx);
					draw.setLabelAngle(angleTxt);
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
					elemPointLoadsDrawList.add(draw);
				}
			}
			if (dof.equalsIgnoreCase("Ry")) {
				double my = dpv.getDoublePointValue(i);
				if (my != 0) {
					NodalLoadDraw draw = new NodalLoadDraw.MY(p3d, this.view, my);
					draw.setLabel("My = " + my);
					draw.setLabelAngle(angleTxt  + Math.PI / 2);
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
					elemPointLoadsDrawList.add(draw);
				}
			}
			if (dof.equalsIgnoreCase("Rz")) {
				double mz = dpv.getDoublePointValue(i);
				if (mz != 0) {
					NodalLoadDraw draw = new NodalLoadDraw.MZ(p3d, this.view, mz);
					draw.setLabel("Mz = " + mz);
					draw.setLabelAngle(angleTxt);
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
					elemPointLoadsDrawList.add(draw);	
				}
			}
		}
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void draw(Graphics2D g) {
		if (nodalLoadVisualizable.isOn()) {
			ListIterator<Draw> sts = elemPointLoadsDrawList.listIterator();
			while (sts.hasNext()) {
				NodalLoadDraw pointLoadDraw = (NodalLoadDraw) sts.next();
				pointLoadDraw.draw(g);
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
