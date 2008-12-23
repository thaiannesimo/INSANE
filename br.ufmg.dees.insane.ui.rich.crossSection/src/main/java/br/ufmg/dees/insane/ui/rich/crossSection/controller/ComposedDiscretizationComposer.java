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
package br.ufmg.dees.insane.ui.rich.crossSection.controller;

import java.awt.Color;
import java.awt.Point;
import java.util.ArrayList;

import javax.media.opengl.GL;
import javax.media.opengl.GLAutoDrawable;

import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.drawJOGL.PolygonDraw;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.Composable;
import br.ufmg.dees.insane.drawingAreaJOGL.view.DrawingAreaJOGL;
import br.ufmg.dees.insane.materialMedia.materialPoint.MaterialPoint;
import br.ufmg.dees.insane.ui.rich.crossSection.model.DiscreteCrossSectionModel;
import br.ufmg.dees.insane.ui.rich.crossSection.view.ComposedVisualizable;
import br.ufmg.dees.insane.ui.rich.crossSection.view.DiscreteCrossSectionView;
import br.ufmg.dees.insane.ui.rich.crossSection.view.DiscreteCrossSectionViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.IPolygon;

/**
 * This is the discretization composer for a cross section composed of different materials. 
 * @author Debora Cordeiro
 * @since November 2008
 */

public class ComposedDiscretizationComposer implements Composable {

	private ArrayList<PolygonDraw> polyList;
	private ComposedVisualizable composedVisualizable;
	private DiscreteCrossSectionModel model;
	private DiscreteCrossSectionView view;
	private DrawingAreaJOGL da;
	
	/**
	 * The constructor.
	 * @param view the view
	 * @param model the discrete composed cross section model
	 */
	public ComposedDiscretizationComposer(DiscreteCrossSectionView view, DiscreteCrossSectionModel model) {
		this.composedVisualizable = ((DiscreteCrossSectionViewState) view.getViewStateJOGL()).getComposedVisualizable();
		this.model = model;
		this.da = view.getDrawingAreaJOGL();
		this.view = view;
	}
	
	/**
	 * This method composes the polygons draw list.
	 */
	public void compose() {
		polyList = new ArrayList<PolygonDraw>();
		for (int j = 0; j < model.getDg().getMaterialPoints().size(); j++) {
			//ArrayList<IPoint3d> pList = model.getPolyList().get(j).getPointsList();
			//PolygonDraw pD = new PolygonDraw(pList);
			//pD.setView(view);
			//pD.setRepresents(model.getPolyList().get(j));
			//polyList.add(pD);
		}
	
	}

	public boolean contains(IPoint3d p3d) {
		// TODO Auto-generated method stub
		return false;
	}
	
	/** {@inheritDoc} */
	public void display(GLAutoDrawable drawable) {

		GL gl = drawable.getGL();
		ArrayList<MaterialPoint> matPointList = model.getDg().getMaterialPoints();
		for (int l = 0; l < polyList.size(); l++) {
			PolygonDraw pD = polyList.get(l);
			IPolygon ipol = (IPolygon) pD.getRepresents();
			if (((DiscreteCrossSectionController) this.view.getControllerJOGL()).getSelectedPolygonList().contains(ipol)) {
				pD.setColorB(composedVisualizable.getColorSelectionB());
				pD.setColorL(composedVisualizable.getColorSelectionL());
				pD.draw(gl);	
			} else {
				if (matPointList.get(l).getMaterial() != null) {
					pD.setColorB(composedVisualizable.getColorBodyList().get(matPointList.get(l).getMaterial().getLabel()));
					pD.setColorL(composedVisualizable.getColorLine());
					pD.draw(gl);
				} else {
					pD.setColorB(Color.RED);
					pD.setColorL(composedVisualizable.getColorLine());
					pD.draw(gl);
				}			
			}
		}
		
//		GL gl = drawable.getGL();
//		ArrayList<MaterialPoint> matPointList = model.getDg().getMaterialPoints();
//		for (int l = 0; l < polyList.size(); l++) {
//			PolygonDraw pD = polyList.get(l);
//			
//			if (matPointList.get(l).getMaterial() != null) {
//				pD.setColorB(composedVisualizable.getColorBodyList().get(matPointList.get(l).getMaterial().getLabel()));
//				pD.setColorL(composedVisualizable.getColorLine());
//				pD.draw(gl);
//			} else {
//				pD.setColorB(Color.RED);
//				pD.setColorL(composedVisualizable.getColorLine());
//				pD.draw(gl);
//			}
//		}
		
//		for (int i = 0; i < polyList.size(); i++) {
//			PolygonDraw pD = polyList.get(i);
//			
//			IPolygon ipol = (IPolygon) pD.getRepresents();
//			if (((DiscreteCrossSectionController) this.view.getControllerJOGL()).getSelectedPolygonList().contains(ipol)) {
//				pD.setSelected(true);
//				pD.setColorB(discretizationVisualizable.getColorSelectionB());
//				pD.setColorB(discretizationVisualizable.getColorSelectionL());
//			} else {
//				pD.setColorB(discretizationVisualizable.getColorBody());
//				pD.setColorL(discretizationVisualizable.getColorLine());
//			}
	}
	
	public String getLabel() {
		// TODO Auto-generated method stub
		return null;
	}

	public Visualizable getVisualizable() {
		return composedVisualizable;
	}

	public boolean isOn() {
		return true;
	}

	public void select(Point p) {
//		if (composedVisualizable.isSelectable()) {
//			for (int i = 0; i < polyList.size(); i++) {
//			PolygonDraw draw = polyList.get(i);
//				//Qual contains vai ser chamado aqui? o do draw ou o do IDraw/LDraw/etc..
//				if (draw.contains(p)) {
//					draw.setColorB(composedVisualizable.getColorSelectionB());
//					draw.setColorB(composedVisualizable.getColorSelectionL());
//					draw.setSelected(true);
//				}
//			}			
//		} 
//		da.recompose();
	}

	public void selectAll() {
		// TODO Auto-generated method stub

	}

	public void setIsOn(boolean isOn) {
		// TODO Auto-generated method stub

	}

	public void setVisualizable(Visualizable visualizable) {
		// TODO Auto-generated method stub

	}

	public void unSelectAll() {
		// TODO Auto-generated method stub

	}
	
	public void deSelectAll() {
		// TODO Auto-generated method stub
		
	}

	
	/**
	 * @return the composedVisualizable
	 */
	public ComposedVisualizable getComposedVisualizable() {
		return composedVisualizable;
	}

	/**
	 * @param composedVisualizable the composedVisualizable to set
	 */
	public void setComposedVisualizable(ComposedVisualizable composedVisualizable) {
		this.composedVisualizable = composedVisualizable;
	}

	/**
	 * @return the model
	 */
	public DiscreteCrossSectionModel getModel() {
		return model;
	}

	/**
	 * @param model the model to set
	 */
	public void setModel(DiscreteCrossSectionModel model) {
		this.model = model;
	}

	

}
