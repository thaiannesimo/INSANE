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
import br.ufmg.dees.insane.drawJOGL.PointDraw;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.Composable;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.ui.rich.crossSection.model.DiscreteCrossSectionModel;
import br.ufmg.dees.insane.ui.rich.crossSection.view.DiscreteCrossSectionView;
import br.ufmg.dees.insane.ui.rich.crossSection.view.DiscreteCrossSectionViewState;
import br.ufmg.dees.insane.ui.rich.crossSection.view.MaterialPointVisualizable;
import br.ufmg.dees.insane.util.geometricProperties.IGeometricPoint;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import com.sun.opengl.util.GLUT;

/**This is the material point composer. 
* @author Débora Cordeiro
* @since 2008
*/

public class MaterialPointComposer implements Composable {

	private ArrayList<PointDraw> pointDrawList;
	private MaterialPointVisualizable materialPointVisualizable;
	private DiscreteCrossSectionModel model;
	private IViewJOGL view;
	private GLUT glut = new GLUT();
	
	/**
	 * The Constructor method for this class.
	 * @param view the view
	 * @param model the discrete model
   	 */ 
	public MaterialPointComposer(DiscreteCrossSectionView view, DiscreteCrossSectionModel model) {
		this.view = view;
		this.materialPointVisualizable = ((DiscreteCrossSectionViewState) view.getViewStateJOGL()).getMaterialPointVisualizable();
		this.model = model;
	}

	public void compose() {

		pointDrawList = new ArrayList<PointDraw>();
		
		ArrayList<IGeometricPoint> geoPList = model.getDg().getGeometricPoints();
		
		for (int i = 0; i < geoPList.size(); i++) {
			IPoint3d p = geoPList.get(i).getPoint();
			PointDraw pD = new PointDraw(p);
			pD.setRepresents(p);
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
		//view.getDrawingAreaJOGL().getGraphics().setColor(Color.red);
		for (int i = 0; i < pointDrawList.size(); i++) {
			PointDraw pD = pointDrawList.get(i);
			pD.setColor(materialPointVisualizable.getColor());
			pD.draw(gl);		
			//view.getDrawingAreaJOGL().getGraphics().drawString("Qualquer coisa", 100, 100);
			gl.glRasterPos3f((float) ((IPoint3d) pD.getRepresents()).getX(), (float) ((IPoint3d) pD.getRepresents()).getY(), (float) ((IPoint3d) pD.getRepresents()).getZ());
			glut.glutBitmapString(GLUT.BITMAP_HELVETICA_10, "" + i);
		}
		//System.out.println(view.getDrawingAreaJOGL().getGraphics());
		
//		TextRenderer renderer = new TextRenderer(new Font("SansSerif", Font.BOLD, 12));
//		renderer.setColor(1.0f, 0.2f, 0.2f, 0.8f);
//	    renderer.draw("center", 0, 0);
// 		renderer.beginRendering(drawable.getWidth(), drawable.getHeight());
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
		return materialPointVisualizable;
	}

	public boolean isOn() {
		// TODO Auto-generated method stub
		return false;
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

	public void deSelectAll() {
		// TODO Auto-generated method stub
		
	}

	



}
