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

import java.awt.Point;
import java.util.ArrayList;
import java.util.LinkedList;

import javax.media.opengl.GL;
import javax.media.opengl.GLAutoDrawable;

import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.drawJOGL.CDraw;
import br.ufmg.dees.insane.drawJOGL.CrossSectionDraw;
import br.ufmg.dees.insane.drawJOGL.IDraw;
import br.ufmg.dees.insane.drawJOGL.LDraw;
import br.ufmg.dees.insane.drawJOGL.PolygonDraw;
import br.ufmg.dees.insane.drawJOGL.TDraw;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.Composable;
import br.ufmg.dees.insane.drawingAreaJOGL.view.DrawingAreaJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.crossSection.model.CCrossSectionGeometricModel;
import br.ufmg.dees.insane.ui.rich.crossSection.model.CrossSectionGeometricModel;
import br.ufmg.dees.insane.ui.rich.crossSection.model.GenericPolygonCrossSectionGeometricModel;
import br.ufmg.dees.insane.ui.rich.crossSection.model.ICrossSectionGeometricModel;
import br.ufmg.dees.insane.ui.rich.crossSection.model.LCrossSectionGeometricModel;
import br.ufmg.dees.insane.ui.rich.crossSection.model.RectangularCrossSectionGeometricModel;
import br.ufmg.dees.insane.ui.rich.crossSection.model.TCrossSectionGeometricModel;
import br.ufmg.dees.insane.ui.rich.crossSection.view.CrossSectionView;
import br.ufmg.dees.insane.ui.rich.crossSection.view.CrossSectionViewState;
import br.ufmg.dees.insane.ui.rich.crossSection.view.PolygonVisualizable;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**This is the ILCT composer. 
* @author Débora Cordeiro
* @since 2008
*/

public class CrossSectionComposer implements Composable {

	private ArrayList<CrossSectionDraw> polyList;
	private PolygonVisualizable polygonVisualizable;
	private CrossSectionGeometricModel crossSection;
	private DrawingAreaJOGL da;
	private IViewJOGL view;
	/**
	 * The Constructor method for this class.
	 * @param view the view
	 * @param crossSection the cross section model
   	 */ 
	public CrossSectionComposer(CrossSectionView view, CrossSectionGeometricModel crossSection) {
		this.polygonVisualizable = ((CrossSectionViewState) view.getViewStateJOGL()).getPolygonVisualizable();
		this.da = view.getDrawingAreaJOGL();
		this.crossSection = crossSection;
		this.view = view;
	}

	public void compose() {
								
		polyList = new ArrayList<CrossSectionDraw>();
		LinkedList<Vertex> verticesList = crossSection.getDataStructure().getVerticesList();
		
//		if (crossSection instanceof CircularCrossSectionGeometricModel) {
//			
//			CrossSectionDraw pD = new PolygonDraw(crossSection.getAuxPointsList(), crossSection);
//			pD.setView(view);
//			polyList.add(pD);
//			
//		}
		
		if (crossSection instanceof RectangularCrossSectionGeometricModel) {
			CrossSectionDraw pD = new PolygonDraw(verticesList, crossSection);
			pD.setView(view);
			polyList.add(pD);
			
		}
		
		if (crossSection instanceof ICrossSectionGeometricModel) {
			CrossSectionDraw pD = new IDraw(verticesList, crossSection);
			pD.setView(view);
			polyList.add(pD);
			
		}
		
		if (crossSection instanceof LCrossSectionGeometricModel) {
			CrossSectionDraw pD = new LDraw(verticesList, crossSection);
			pD.setView(view);
			polyList.add(pD);
			
		}
		
		if (crossSection instanceof TCrossSectionGeometricModel) {
			CrossSectionDraw pD = new TDraw(verticesList, crossSection);
			pD.setView(view);
			polyList.add(pD);
		
		}
		
		if (crossSection instanceof CCrossSectionGeometricModel) {
			CrossSectionDraw pD = new CDraw(verticesList, crossSection);
			pD.setView(view);
			polyList.add(pD);
			
		}
		
		if (crossSection instanceof GenericPolygonCrossSectionGeometricModel) {
			CrossSectionDraw pD = new PolygonDraw(verticesList, crossSection);
			pD.setView(view);
			polyList.add(pD);
			
		}
		
	}

	public boolean contains(IPoint3d arg0) {
		// TODO Auto-generated method stub
		return false;
	}

	public String getLabel() {
		// TODO Auto-generated method stub
		return null;
	}
	
	/**
	 * Selects the draws that contains a given point.
	 * @param p The given point
	 */
	public void select(Point p) {
	
		if (polygonVisualizable.isSelectable()) {
			
			for (int i = 0; i < polyList.size(); i++) {
			CrossSectionDraw draw = polyList.get(i);
				if (draw.contains(p)) {
					((CrossSectionController) this.view.getControllerJOGL()).getSelectedCrossSectionList().add((CrossSectionGeometricModel) draw.getRepresents());
				}
			}	
		da.display();
		} 
		
		
	}

	public void selectAll() {
		
	}

	public void display(GLAutoDrawable drawable) {
		GL gl = drawable.getGL();
		
		for (int i = 0; i < polyList.size(); i++) {
			CrossSectionDraw pD = polyList.get(i);
			CrossSectionGeometricModel ipol = (CrossSectionGeometricModel) pD.getRepresents();
				if (((CrossSectionController) this.view.getControllerJOGL()).getSelectedCrossSectionList().contains(ipol)) {
					pD.setSelected(true);
					pD.setColorB(polygonVisualizable.getColorSelectionB());
					pD.setColorB(polygonVisualizable.getColorSelectionL());
				} else {
					pD.setColorB(polygonVisualizable.getColorBody());
					pD.setColorL(polygonVisualizable.getColorLine());
				}
					
			pD.draw(gl);
		}
		
	}
	
	
	public boolean isOn() {
		return true;
	}

	public void setIsOn(boolean arg0) {
		// TODO Auto-generated method stub

	}

	public void unSelectAll() {
		// TODO Auto-generated method stub

	}

	public Visualizable getVisualizable() {
		return polygonVisualizable;
	}

	public void setVisualizable(Visualizable arg0) {

	}

	public void deSelectAll() {
		// TODO Auto-generated method stub
		
	}

	/**
	 * @return the iCrossSection
	 */
	public CrossSectionGeometricModel getCrossSection() {
		return crossSection;
	}

	/**
	 * @param crossSection the iCrossSection to set
	 */
	public void setCrossSection(CrossSectionGeometricModel crossSection) {
		this.crossSection = crossSection;
	}
		

	public void removeAll() {
		// TODO Auto-generated method stub
		
	}
	
	/**
	 * Sets the crossSection's data structure
	 * @param dataStructure the {@link HalfEdgeDataStructure}
	 */
	public void setDataStructure(HalfEdgeDataStructure dataStructure) {
		this.crossSection.setDataStructure(dataStructure);
		
	}
	
	/**
	 * Gets the crossSection's data structure.
	 * @return this.crossSection.getDataStructure()
	 */
	public HalfEdgeDataStructure getDataStructure() {
		return this.crossSection.getDataStructure();
	}

}
