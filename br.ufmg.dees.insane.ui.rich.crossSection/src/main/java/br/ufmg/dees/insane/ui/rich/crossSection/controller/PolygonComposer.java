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
import br.ufmg.dees.insane.drawJOGL.PolygonDraw;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.Composable;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.crossSection.model.CrossSectionGeometricModel;
import br.ufmg.dees.insane.ui.rich.crossSection.view.CrossSectionView;
import br.ufmg.dees.insane.ui.rich.crossSection.view.CrossSectionViewState;
import br.ufmg.dees.insane.ui.rich.crossSection.view.PolygonVisualizable;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**This is the polygon composer. 
* @author Debora Cordeiro
* @since 2008
*/

public class PolygonComposer implements Composable {

	private ArrayList<PolygonDraw> polyList;
	private PolygonVisualizable polygonVisualizable;
	private CrossSectionGeometricModel crossSection;
	
	/**
	 * The Constructor method for this class.
	 * @param view the view
	 * @param crossSection the cross section model
   	 */ 
	public PolygonComposer(CrossSectionView view, CrossSectionGeometricModel crossSection) {
		this.polygonVisualizable = ((CrossSectionViewState) view.getViewStateJOGL()).getPolygonVisualizable();
		this.crossSection = crossSection;
	}

	public void compose() {
		polyList = new ArrayList<PolygonDraw>();
		//ArrayList<IPoint3d> pList = crossSection.getPointList();
		LinkedList<Vertex> vList = crossSection.getDataStructure().getPlanarSubdivision().getVertexList();
		PolygonDraw pD = new PolygonDraw(vList, crossSection);
		polyList.add(pD);

	}

	public boolean contains(IPoint3d arg0) {
		// TODO Auto-generated method stub
		return false;
	}

	public String getLabel() {
		// TODO Auto-generated method stub
		return null;
	}

	public void select(Point arg0) {
		// TODO Auto-generated method stub

	}

	public void selectAll() {
		// TODO Auto-generated method stub

	}

	public void display(GLAutoDrawable drawable) {
		GL gl = drawable.getGL();
		
		for (int i = 0; i < polyList.size(); i++) {
			PolygonDraw pD = polyList.get(i);
			pD.setColorB(polygonVisualizable.getColorBody());
			pD.setColorL(polygonVisualizable.getColorLine());
			pD.draw(gl);
		}
		
//		gl.glPushMatrix();
//		gl.glRotatef(45, 0, 0, 1);
//		gl.glPopMatrix();
		
		//gl.glMatrixMode(GL.GL_MODELVIEW);
	   // gl.glLoadIdentity();                   
	    //gl.glClear(GL.GL_COLOR_BUFFER_BIT);
	   // gl.glRotatef(45, 0, 0, 1);
	    
	    //gl.glTranslatef(-100.0f, -30.0f, 0.0f);
	    //gl.glScalef(1.5f, 0.5f, 1.0f);
		//System.out.println(polyList.size());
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
	 * @return the crossSection
	 */
	public CrossSectionGeometricModel getCrossSection() {
		return crossSection;
	}

	/**
	 * @param crossSection the crossSection to set
	 */
	public void setCrossSection(CrossSectionGeometricModel crossSection) {
		this.crossSection = crossSection;
	}
}
