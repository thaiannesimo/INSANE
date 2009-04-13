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
package br.ufmg.dees.insane.ui.rich.postpJOGL.controller;

import java.awt.Graphics2D;
import java.awt.Point;

import javax.media.opengl.GLAutoDrawable;

import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.Composable;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * The class compose the faces.
 * @author Samuel Silva Penna
 * @since September 2007
 */
public class ScaleColorsComposer implements Composable {

	//private IView view;
	private Visualizable visualizable;

	public static final String SCALE_COLORS_COMPOSER = "SCALE_COLORS_COMPOSER";

	/**
	 * The Constructor method for this class.
	 */
	public ScaleColorsComposer() {

	}

	/**
	 * The Constructor method for this class.
	 * @param view The view
	 * @param model The model
	 */
	public ScaleColorsComposer(IView view, HalfEdgeDataStructure model) {
		//this.view = view;
	}

	/** {@inheritDoc} */
	public synchronized void compose() {

	}

	
	/** {@inheritDoc} */
	public synchronized void draw(Graphics2D g) {
		
	}

	/** {@inheritDoc} */
	public void display(GLAutoDrawable drawable) {
		// TODO Auto-generated method stub
		
	}
	

	

	/** {@inheritDoc} */
	public void select(Point p) {
		
	}

	/** {@inheritDoc} */
	
	public void selectAll() {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc} */
	
	public String getLabel() {
		return ScaleColorsComposer.SCALE_COLORS_COMPOSER;
	}

	/** {@inheritDoc} */
	
	public boolean contains(IPoint3d arg0) {
		// TODO Auto-generated method stub
		return false;
	}

	/** {@inheritDoc} */
	
	public void deSelectAll() {
		
	}

	/** {@inheritDoc} */
	
	public Visualizable getVisualizable() {
		// TODO Auto-generated method stub
		return visualizable;
	}

	/** {@inheritDoc} */
	
	public void setVisualizable(Visualizable visualizable) {
		this.visualizable =  visualizable;
	}
	
	/** {@inheritDoc} */
	public HalfEdgeDataStructure getDataStructure() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public boolean isOn() {
		// TODO Auto-generated method stub
		return false;
	}

	/** {@inheritDoc} */
	public void removeAll() {
		// TODO Auto-generated method stub
		
	}

	/** {@inheritDoc} */
	public void select(IPoint3d p) {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc} */
	public void setDataStructure(HalfEdgeDataStructure dataStructure) {
		// TODO Auto-generated method stub
		
	}

	/** {@inheritDoc} */
	public void setIsOn(boolean isOn) {
		// TODO Auto-generated method stub
		
	}

	/** {@inheritDoc} */
	public void unSelectAll() {
		// TODO Auto-generated method stub
		
	}

}
