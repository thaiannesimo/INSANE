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
import br.ufmg.dees.insane.drawJOGL.PointDraw;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.Composable;
import br.ufmg.dees.insane.ui.rich.crossSection.model.DiscreteCrossSectionModel;
import br.ufmg.dees.insane.ui.rich.crossSection.view.DiscreteCrossSectionView;
import br.ufmg.dees.insane.ui.rich.crossSection.view.DiscreteCrossSectionViewState;
import br.ufmg.dees.insane.ui.rich.crossSection.view.MaterialPointVisualizable;
import br.ufmg.dees.insane.util.geometricProperties.IGeometricPoint;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**This is the material point composer. 
* @author Débora Cordeiro
* @since 2008
*/

public class MaterialPointComposer implements Composable {

	private ArrayList<PointDraw> pointDrawList;
	private MaterialPointVisualizable materialPointVisualizable;
	private DiscreteCrossSectionModel model;
	

	
	/**
	 * The Constructor method for this class.
	 * @param view the view
	 * @param model the discrete model
   	 */ 
	public MaterialPointComposer(DiscreteCrossSectionView view, DiscreteCrossSectionModel model) {
		this.materialPointVisualizable = ((DiscreteCrossSectionViewState) view.getViewStateJOGL()).getMatPVisualizable();
		this.model = model;
	}

	public void compose() {

		pointDrawList = new ArrayList<PointDraw>();
		ArrayList<IPoint3d> pList = new ArrayList<IPoint3d>();
		ArrayList<IGeometricPoint> geoPList = model.getDg().getGeometricPoints();
		
		for (int i = 0; i < geoPList.size(); i++) {
			IPoint3d p = geoPList.get(i).getPoint();
			PointDraw pD = new PointDraw(p);
			pointDrawList.add(pD);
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

	public void select(Point arg0) {
		// TODO Auto-generated method stub

	}

	public void selectAll() {
		// TODO Auto-generated method stub

	}

	public void display(GLAutoDrawable drawable) {
		GL gl = drawable.getGL();

		for (int i = 0; i < pointDrawList.size(); i++) {
			PointDraw pD = pointDrawList.get(i);
			pD.setColor(Color.green);
			pD.draw(gl);
		}
	}

	public boolean isOn() {
		return false;
	}

	public void setIsOn(boolean arg0) {
		// TODO Auto-generated method stub

	}

	public void unSelectAll() {
		// TODO Auto-generated method stub

	}

	public void setVisualizable(Visualizable arg0) {

	}

	public Visualizable getVisualizable() {
		// TODO Auto-generated method stub
		return materialPointVisualizable;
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
