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
import br.ufmg.dees.insane.commons.visualizable.ElementLoadVisualizable;
import br.ufmg.dees.insane.commons.visualizable.NodalLoadVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.ElementAreaLoadDraw;
import br.ufmg.dees.insane.draw.ElementLoadDraw;
import br.ufmg.dees.insane.draw.NodalLoadDraw;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshElementLoad;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshLoading;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshPointLoad;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;
import br.ufmg.dees.insane.util.scalarFunction.IValue;

/**
 * The area loads composer for the Mesh model.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 27/10/2007
 * @version 10/01/2008
 */

// ****************************************************************************
public class ElementAreaLoadsComposer implements Composable {

	private IView					view;
	private MeshPrepModel			meshPrepModel;
	private ArrayList<Draw>			elemPointLoadsDrawList;
	private ArrayList<Draw>			elemAreaLoadsDrawList;
	private ArrayList<Draw> 		elementValuesDrawList;
	private ElementLoadVisualizable	elementLoadVisualizable;
	public static final String		ELEMAREALOADS_COMPOSER	= "ELEMAREALOADS_COMPOSER";

// ****************************************************************************

	/** The default constructor. */
	public ElementAreaLoadsComposer() {
	}

// ****************************************************************************

	/** 
	 * This constructor receives the view and the meshModel.
	 * @param view The IView
	 * @param mdl The MeshPrepModel
	 */
	public ElementAreaLoadsComposer(IView view, MeshPrepModel mdl) {
		this.view = view;
		this.meshPrepModel = mdl;
		this.elementLoadVisualizable  = view.getViewState().getElementLoadVisualizable();
	}

// ****************************************************************************

	/** {@inheritDoc} */
	@SuppressWarnings("unchecked")
	public void compose() {
		elemPointLoadsDrawList = new ArrayList<Draw>();
		elemAreaLoadsDrawList  = new ArrayList<Draw>();
		elementValuesDrawList  = new ArrayList<Draw>();

		PlanarSubdivision plnSub = meshPrepModel.getDataStructure().getPlanarSubdivision();

		ListIterator<Face> itr1 = plnSub.getFaceList().listIterator();
		while (itr1.hasNext()) {
			Face face = itr1.next();
			this.makeAreaLoadsDraw(face.getId(), face);
		}
	}
	
// ****************************************************************************
	
	/**
	 * Makes the line loads draw list.
	 * @param face The face
	 * @param idElem The id of the element.
	 */
	private void makeAreaLoadsDraw(String idElem, Face face) {
		ArrayList<MeshLoading> loadingList = meshPrepModel.getLoadingList();
		
		int nLoads = loadingList.size();
		for (int i = 0; i < nLoads; i++) {
			MeshLoading loading = loadingList.get(i);
			
			if (loading.getIsVisible()) {
				ArrayList<MeshElementLoad> elemAreaLoadList = loading.getElmAreaLoads().get(idElem);
				
				if (elemAreaLoadList != null) {
					int nElemLoads = elemAreaLoadList.size();
					
					for (int j = 0; j < nElemLoads; j++) {
						MeshElementLoad elemAreaLoad = elemAreaLoadList.get(j);
						ArrayList<MeshPointLoad> mplList = elemAreaLoad.getPointLoadsList();
						
						if (mplList.size() >= 3) {
							ArrayList<IPoint3d> points3dList = new ArrayList<IPoint3d>();
							NodalLoadVisualizable nodalLoadVisualizable = view.getViewState().getNodalLoadVisualizable();
							
							if (nodalLoadVisualizable.isCoordsOn()) {
								// Composing the point loads at the vertex.
								for (int k = 0; k < mplList.size(); k++) {
									IPoint3d p3d = mplList.get(k).getCoord();
									points3dList.add(p3d);
									DoublePointValues dpv = mplList.get(k).getLoads();
									composePointLoad(loading, p3d, dpv, face);
								}  // end of for k
								
								
								// Composing a polygon that fills the area load.
								ElementAreaLoadDraw draw = new ElementAreaLoadDraw(points3dList, this.view, elemAreaLoad);
								draw.setIntensity(0.2f);
								draw.setFillColor(loading.getColor());
								draw.setCoordsOn(nodalLoadVisualizable.isCoordsOn());
								draw.setCoordsSize(nodalLoadVisualizable.getCoordsSize());
								elemAreaLoadsDrawList.add(draw);
							} else {
								// Composing the mapping loads.
								if (elementLoadVisualizable.isOn()) {
									ArrayList<IValue> valueList = elemAreaLoad.getLoadValues();
									if (valueList != null) {
										for (int m = 0; m < valueList.size(); m++) {
											IValue value = valueList.get(m);
											ElementLoadDraw draw2 = new ElementLoadDraw(value, this.view);
											draw2.setLoadColor(loading.getColor());
											draw2.setAngles(elemAreaLoad.getAngles());
											elementValuesDrawList.add(draw2);
										}	
									}
								}

							} // end of >> if/else (pointLoadVisualizable.isCoordsOn()) {
						} // end of >>  if (mplList.size() >= 3)
					} // end of >>  for (int j = 0; j < nElemLoads; j++) 
				} // end of >> if (elemAreaLoadList != null)
			} // end of >> if (loading.getIsVisible())
		} // end of >>  for (int i = 0; i < nLoads; i++) 
	}

// ****************************************************************************

	/**
	 * Composes the elemPointLoadsDrawList to each MeshPointLoad. 
	 * @param loading The current MeshLoading
	 * @param pt A IPoint3d
	 * @param face The element
	 * @param dpv The DoublePointValues
	 */
	@SuppressWarnings("unchecked")
	private void composePointLoad(MeshLoading loading, IPoint3d pt, DoublePointValues dpv, Face face) {
		NodalLoadVisualizable nodalLoadVisualizable = view.getViewState().getNodalLoadVisualizable();
		
		double[] angles = {0, 0, 0};
		Color loadColor = loading.getColor();
		IPoint3d p3d = pt;

    	//ArrayList<String> incidence = (ArrayList<String>) face.getValue("INCIDENCE");
    	//Vertex v1 = meshPrepModel.getDataStructure().getVertex(incidence.get(0));
		//StringPointValues dofLabels = ((StringPointValues) v1.getValue("DOF_LABELS"));
    	
		String am = ((String) face.getValue("ANALYSISMODEL"));
		AnalysisModel anModel = AnalysisModel.createInstance(am);
    	StringPointValues dofLabels = (anModel.getDOFLabels());

		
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
					draw.setLabelAngle(Math.PI / 2);
					draw.setLabelColor(loadColor);
					draw.setLoadColor(loadColor);
					draw.setLabelOn(nodalLoadVisualizable.isLabelOn());
					draw.setLabelSize(nodalLoadVisualizable.getLabelSize());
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
					draw.setLabelAngle(0);
					draw.setLabelColor(loadColor);
					draw.setLoadColor(loadColor);
					draw.setLabelOn(nodalLoadVisualizable.isLabelOn());
					draw.setLabelSize(nodalLoadVisualizable.getLabelSize());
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
					draw.setLabelColor(loadColor);
					draw.setLoadColor(loadColor);
					draw.setLabelOn(nodalLoadVisualizable.isLabelOn());
					draw.setLabelSize(nodalLoadVisualizable.getLabelSize());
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
					draw.setLabelColor(loadColor);
					draw.setLoadColor(loadColor);
					draw.setLabelOn(nodalLoadVisualizable.isLabelOn());
					draw.setLabelSize(nodalLoadVisualizable.getLabelSize());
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
					draw.setLabelColor(loadColor);
					draw.setLoadColor(loadColor);
					draw.setLabelOn(nodalLoadVisualizable.isLabelOn());
					draw.setLabelSize(nodalLoadVisualizable.getLabelSize());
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
		ListIterator<Draw> itr1 = elemPointLoadsDrawList.listIterator();
		while (itr1.hasNext()) {
			NodalLoadDraw pointLoadsDraw = (NodalLoadDraw) itr1.next();
			pointLoadsDraw.draw(g);
		}

		ListIterator<Draw> itr2 = elemAreaLoadsDrawList.listIterator();
		while (itr2.hasNext()) {
			ElementAreaLoadDraw areaLoadDraw = (ElementAreaLoadDraw) itr2.next();
			areaLoadDraw.draw(g);
		}

		if (elementLoadVisualizable.isOn()) {
			ListIterator<Draw> itr3 = elementValuesDrawList.listIterator();
			while (itr3.hasNext()) {
				ElementLoadDraw mappingLoadDraw = (ElementLoadDraw) itr3.next();
				mappingLoadDraw.draw(g);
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
		return ElementAreaLoadsComposer.ELEMAREALOADS_COMPOSER;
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
	public ArrayList<Draw> getElemAreaLoadsDrawList() {
		return elemPointLoadsDrawList;
	}

	/** {@inheritDoc} */
	public Visualizable getVisualizable() {
		return elementLoadVisualizable;
	}

	/** {@inheritDoc} */
	public void setVisualizable(Visualizable visualizable) {
		this.elementLoadVisualizable = (ElementLoadVisualizable) visualizable;

	}

// ****************************************************************************
}
