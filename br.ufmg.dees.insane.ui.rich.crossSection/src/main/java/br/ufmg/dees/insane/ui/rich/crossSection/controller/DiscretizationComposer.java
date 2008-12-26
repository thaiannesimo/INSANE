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
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.materialMedia.materialPoint.MaterialPoint;
import br.ufmg.dees.insane.ui.rich.crossSection.model.DiscreteCrossSectionModel;
import br.ufmg.dees.insane.ui.rich.crossSection.view.DiscreteCrossSectionViewState;
import br.ufmg.dees.insane.ui.rich.crossSection.view.DiscretizationVisualizable;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.IPolygon;

import com.sun.opengl.util.GLUT;

	/**
	 * @author deboracordeiro
	 * @since 2008	 
	 */
public class DiscretizationComposer implements Composable {
	

	private ArrayList<PolygonDraw> polyList;
	private DiscretizationVisualizable discretizationVisualizable;
	private DiscreteCrossSectionModel discreteCrossSection;
	private DrawingAreaJOGL da;
	private IViewJOGL view;
	private GLUT glut = new GLUT();

	/**
	 * The Constructor method for this class.
	 * @param view the view
	 * @param discreteCrossSection the discrete cross section model
	 */
	public DiscretizationComposer(IViewJOGL view, DiscreteCrossSectionModel discreteCrossSection) {
		this.discretizationVisualizable = ((DiscreteCrossSectionViewState) view.getViewStateJOGL()).getDiscretizationVisualizable();
		this.discreteCrossSection = discreteCrossSection;
		this.view = view;
		this.da = view.getDrawingAreaJOGL();
	}

//	public void compose() {
//		polyList = new ArrayList<PolygonDraw>();
//		for (int i = 0; i < discreteCrossSection.getPolyList().size(); i++) {
//			ArrayList<IPoint3d> pList = discreteCrossSection.getPolyList().get(i).getPointsList();
//			PolygonDraw pD = new PolygonDraw(pList, view);
//			pD.setRepresents(discreteCrossSection.getPolyList().get(i));
//			polyList.add(pD);
//		}
//	}

	public boolean contains(IPoint3d p3d) {
		// TODO Auto-generated method stub
		return false;
	}

	public void display(GLAutoDrawable drawable) {
		GL gl = drawable.getGL();
	
		Point p = new Point(view.getDrawingAreaJOGL().getViewPoint());
						
		ArrayList<MaterialPoint> matPointList = discreteCrossSection.getDg().getMaterialPoints();
		
		for (int l = 0; l < polyList.size(); l++) {
			PolygonDraw pD = polyList.get(l);
			IPolygon ipol = (IPolygon) pD.getRepresents();
			if (((DiscreteCrossSectionController) this.view.getControllerJOGL()).getSelectedPolygonList().contains(ipol)) {
				pD.setColorB(discretizationVisualizable.getColorSelectionB());
				pD.setColorL(discretizationVisualizable.getColorSelectionL());
				pD.draw(gl);	
			} else {
				if (matPointList.get(l).getMaterial() != null) {
					pD.setColorB(discretizationVisualizable.getColorBodyList().get(matPointList.get(l).getMaterial().getLabel()));
					pD.setColorL(discretizationVisualizable.getColorLine());
					pD.draw(gl);
				} else {
					pD.setColorB(Color.RED);
					pD.setColorL(discretizationVisualizable.getColorLine());
					pD.draw(gl);
				}		
			}	
				double dx = discreteCrossSection.getDg().getMaterialPoint(l).getVolume().getDx();
				double dy = discreteCrossSection.getDg().getMaterialPoint(l).getVolume().getDy();
						
				if (pD.contains(p)) {
					gl.glRasterPos3d((discreteCrossSection.getDg().getMaterialPoint(l).getPoint().getX() - dx / 3) , (discreteCrossSection.getDg().getMaterialPoint(l).getPoint().getY() - dy / 3), discreteCrossSection.getDg().getMaterialPoint(l).getPoint().getZ());
					glut.glutBitmapString(GLUT.BITMAP_HELVETICA_10, "" + l);	
				
				}
		}
			
	}

	public String getLabel() {
		// TODO Auto-generated method stub
		return null;
	}

	public Visualizable getVisualizable() {
		return discretizationVisualizable;
	}

	public boolean isOn() {
		return true;
	}

	public void select(Point p) {
		if (discretizationVisualizable.isSelectable()) {
		
			for (int i = 0; i < polyList.size(); i++) {
			PolygonDraw draw = polyList.get(i);
				if (draw.contains(p)) {
					((DiscreteCrossSectionController) this.view.getControllerJOGL()).getSelectedPolygonList().add((IPolygon) draw.getRepresents());
				}
			}	
		da.display();
		} 
		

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
	 * @return the discretizationVisualizable
	 */
	public DiscretizationVisualizable getDiscretizationVisualizable() {
		return discretizationVisualizable;
	}

	/**
	 * @param discretizationVisualizable the discretizationVisualizable to set
	 */
	public void setDiscretizationVisualizable(DiscretizationVisualizable discretizationVisualizable) {
		this.discretizationVisualizable = discretizationVisualizable;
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
	public void setDiscreteCrossSection(DiscreteCrossSectionModel discreteCrossSection) {
		this.discreteCrossSection = discreteCrossSection;
	}

	public void deSelectAll() {
		// TODO Auto-generated method stub
		
	}

	public void compose() {
		// TODO Auto-generated method stub
		
	}

}
