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

import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.visualizable.ElementLoadVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.ElementLineLoadDraw;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshElementLoad;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshLoading;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.scalarFunction.IValue;

/**
 * The line loads composer for the Mesh model.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 09/01/2008
 * @version 15/01/2008
 */
public class ElementLineLoadsComposer implements Composable {

	private IView					view;
	private MeshPrepModel			meshPrepModel;
	private ArrayList<Draw> 		elementValuesDrawList;
	private ElementLoadVisualizable	elementLoadVisualizable;
	public static final String		LINELOADS_COMPOSER	= "LINELOADS_COMPOSER";

// ****************************************************************************

	/** The default constructor. */
	public ElementLineLoadsComposer() {
	}

// ****************************************************************************

	/** 
	 * This constructor receives the view and the meshModel.
	 * @param view The IView.
	 * @param mdl The MeshPrepModel.
	 */
	public ElementLineLoadsComposer(IView view, MeshPrepModel mdl) {
		this.view = view;
		this.meshPrepModel = mdl;
		this.elementLoadVisualizable = view.getViewState().getElementLoadVisualizable();
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void compose() {
		if (elementLoadVisualizable.isOn()) {
			elementValuesDrawList  = new ArrayList<Draw>();
			
			PlanarSubdivision plnSub = meshPrepModel.getDataStructure().getPlanarSubdivision();
			
			// Composing the loads applied on elements.
			ListIterator<Face> itr1 = plnSub.getFaceList().listIterator();
			while (itr1.hasNext()) {
				Face face = itr1.next();
				this.makeLineLoadsDraw(face.getId());
			}
		}
	}

// ****************************************************************************
	
	/**
	 * Makes the line loads draw list.
	 * @param idElem The id of the element.
	 */
	private void makeLineLoadsDraw(String idElem) {
		ArrayList<MeshLoading> loadingList = meshPrepModel.getLoadingList();
		
		int nLoads = loadingList.size();
		for (int i = 0; i < nLoads; i++) {
			MeshLoading loading = loadingList.get(i);
			
			if (loading.getIsVisible()) {
				ArrayList<MeshElementLoad> elemLoadList = loading.getElmLineLoads().get(idElem);

				if (elemLoadList != null) {
					
					int nElemLoads = elemLoadList.size();
					for (int j = 0; j < nElemLoads; j++) {
						MeshElementLoad elemLoad = elemLoadList.get(j);
						
						// Composing the mapping loads.
						ArrayList<IValue> valueList = elemLoad.getLoadValues();
						
						if (valueList != null) {
							for (int m = 0; m < valueList.size(); m++) {
								IValue value = valueList.get(m);
								ElementLineLoadDraw draw = new ElementLineLoadDraw(value, this.view);
								draw.setLabelOn(false);
								//draw.setLabelOn(lineLoadVisualizable.isLabelOn());
								draw.setLabelSize(elementLoadVisualizable.getLabelSize());
								draw.setLoadColor(loading.getColor());
								draw.setAngles(elemLoad.getAngles());
								elementValuesDrawList.add(draw);
							}	
						}
						//if (pointLoadVisualizable.isCoordsOn()) {	
					} // end of >>  for (int j = 0; j < nElemLoads; j++) 
				} // end of >> if (elemLoadList != null)
			} // end of if (loading.getIsVisible())
		} // end of >>  for (int i = 0; i < nLoads; i++)
	}
	
// ****************************************************************************

	/** {@inheritDoc} */
	public void draw(Graphics2D g) {
	
		if (elementLoadVisualizable.isOn()) {
			ListIterator<Draw> itr = elementValuesDrawList.listIterator();
			while (itr.hasNext()) {
				ElementLineLoadDraw mappingLoadDraw = (ElementLineLoadDraw) itr.next();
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
		return ElementLineLoadsComposer.LINELOADS_COMPOSER;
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

	/**
	 * Verifies if contains a 3d point.
	 * @param p3d The IPoint3d.
	 * @return false
	 */
	public boolean contains(IPoint3d p3d) {
		return false;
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
