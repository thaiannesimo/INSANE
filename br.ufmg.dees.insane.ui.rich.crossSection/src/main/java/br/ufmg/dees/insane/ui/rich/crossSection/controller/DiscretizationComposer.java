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

import javax.media.opengl.GL;
import javax.media.opengl.GLAutoDrawable;

import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.drawJOGL.PolygonDraw;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.Composable;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.ui.rich.crossSection.model.DiscreteCrossSectionModel;
import br.ufmg.dees.insane.ui.rich.crossSection.view.DiscreteCrossSectionViewState;
import br.ufmg.dees.insane.ui.rich.crossSection.view.MaterialPointVisualizable;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

public class DiscretizationComposer implements Composable{

	
	private ArrayList<PolygonDraw> polyList;
	private MaterialPointVisualizable matPointVisualizable;
	private DiscreteCrossSectionModel discreteCrossSection;
		

	/**
	 * @param polyList
	 * @param matPointVisualizable
	 * @param discreteCrossSection
	 */
	public DiscretizationComposer(IViewJOGL view,
			DiscreteCrossSectionModel discreteCrossSection) {
		this.matPointVisualizable = ((DiscreteCrossSectionViewState)view.getViewStateJOGL()).getMatPVisualizable();
		this.discreteCrossSection = discreteCrossSection;
	}

	
	public void compose() {
		polyList = new ArrayList<PolygonDraw>();
		for(int i = 0; i < discreteCrossSection.getPolyList().size(); i++){
			ArrayList<IPoint3d> PList = discreteCrossSection.getPolyList().get(i).getPointsList();
			PolygonDraw PD = new PolygonDraw(PList);
			polyList.add(PD);
		}
	}
	
	
	public boolean contains(IPoint3d p3d) {
		// TODO Auto-generated method stub
		return false;
	}

	
	public void display(GLAutoDrawable drawable) {
        GL gl = drawable.getGL();
		
		for (int i = 0; i < polyList.size(); i++) {
			
			PolygonDraw PD = polyList.get(i);
			PD.setColorB(matPointVisualizable.getColorBody());
			PD.setColorL(matPointVisualizable.getColorLine());
			PD.draw(gl);
			
		}
	}

	
	public String getLabel() {
		// TODO Auto-generated method stub
		return null;
	}

	
	public Visualizable getVisualizable() {
		return matPointVisualizable;
	}

	
	public boolean isOn() {
		return true;
	}

	
	public void select(Point p) {
		// TODO Auto-generated method stub
		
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
	
	/**
	 * @return the polyList
	 */
	public ArrayList<PolygonDraw> getPolyList() {
		return polyList;
	}

	/**
	 * @param polyList the polyList to set
	 */
	public void setPolyList(ArrayList<PolygonDraw> polyList) {
		this.polyList = polyList;
	}

	/**
	 * @return the matPointVisualizable
	 */
	public MaterialPointVisualizable getMatPointVisualizable() {
		return matPointVisualizable;
	}

	/**
	 * @param matPointVisualizable the matPointVisualizable to set
	 */
	public void setMatPointVisualizable(
			MaterialPointVisualizable matPointVisualizable) {
		this.matPointVisualizable = matPointVisualizable;
	}

	/**
	 * @return the discreteCrossSection
	 */
	public DiscreteCrossSectionModel getDiscreteCrossSection() {
		return discreteCrossSection;
	}

	/**
	 * @param discreteCrossSection the discreteCrossSection to set
	 */
	public void setDiscreteCrossSection(
			DiscreteCrossSectionModel discreteCrossSection) {
		this.discreteCrossSection = discreteCrossSection;
	}
	

}
