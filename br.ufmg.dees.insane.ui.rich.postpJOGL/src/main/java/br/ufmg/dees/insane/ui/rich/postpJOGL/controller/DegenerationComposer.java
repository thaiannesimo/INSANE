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

import java.awt.Point;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.ListIterator;

import javax.media.opengl.GL;
import javax.media.opengl.GLAutoDrawable;

import br.ufmg.dees.insane.commons.visualizable.DegenerationVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.drawJOGL.Draw;
import br.ufmg.dees.insane.drawJOGL.PointDraw;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.Composable;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.postpJOGL.view.PostpViewState;
import br.ufmg.dees.insane.ui.rich.postpJOGL.view.PostpViewStateJOGL;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import com.sun.opengl.util.GLUT;

/**
 * The class compose the degenerations.
 * @author Samuel Silva Penna
 * @since September 2007
 */
public class DegenerationComposer implements Composable {

	private IViewJOGL view;
	private ArrayList<Draw> degenerationDraw = new ArrayList<Draw>();
	public static final String DEGENERATION_COMPOSER = "DEGENERATION_COMPOSER";
	private LinkedList<Vertex> degenerations;
	private DegenerationVisualizable degenerationVisualizable;
	private GLUT glut = new GLUT();
	private NumberFormat nf;

	/**
	 * The Default constructor.
	 */
	public DegenerationComposer() {

	}

	/**
	 * The constructor method for the degeneration view.
	 * @param view The view of this controller
	 * @param vertices The vertices list that is associated with the degeneration.
	 */
	public DegenerationComposer(IViewJOGL view, LinkedList<Vertex> vertices) {
		this.view = view;
		this.degenerations = vertices;
		this.degenerationVisualizable = ((PostpViewStateJOGL) view.getViewStateJOGL()).getDegenerationVisualizable();
	}

	/** {@inheritDoc} */

	public void compose() {
		if (degenerationVisualizable.isOn()) {
			if (((PostpJOGLController) ((IViewJOGL) view).getControllerJOGL()).getVisibleVerticesList().size() == 0) {
				composeDegenenrationDraw();
			} else {
				composeDegenenrationSelection();
			}
		}
	}

	/**
	 * The method compose the degeneration draw.
	 */
	private void composeDegenenrationDraw() {
		degenerationDraw = new ArrayList<Draw>();
		// IMatrix m = view.getViewState().getGeoTransform().getMatrix();
		for (int i = 0; i < this.degenerations.size(); i++) {
			Vertex dg = this.degenerations.get(i);
			if (!degenerationVisualizable.getInvisibleList().contains(dg)) {
				PointDraw point = new PointDraw(dg.getCoords(), this.view, dg.getCoords());
				degenerationDraw.add(point);

			}
		}
	}

	/**
	 * The method compose the degeneration draw.
	 */
	private void composeDegenenrationSelection() {
		degenerationDraw = new ArrayList<Draw>();
		// IMatrix m = view.getViewState().getGeoTransform().getMatrix();
		for (int i = 0; i < this.degenerations.size(); i++) {
			Vertex dg = this.degenerations.get(i);
			if (((PostpJOGLController) ((IViewJOGL) view).getControllerJOGL()).getVisibleVerticesList().contains(dg)) {
				PointDraw point = new PointDraw(dg.getCoords(), this.view, dg.getCoords());
				degenerationDraw.add(point);
			}
		}
	}

	/** {@inheritDoc} */
	public void display(GLAutoDrawable dr) {
		if (this.degenerationVisualizable.isOn() && !this.view.getViewState().isInAction()) {
			degenerationsDraw(dr);
		}
	}

	/**
	 * The method draws the degeneration.
	 * @param dr The jogl graphics.
	 */
	private void degenerationsDraw(GLAutoDrawable dr) {
		GL gl = dr.getGL();
		
		nf = NumberFormat.getNumberInstance();
		// Drawing the gaussMarks
		for (int i = 0; i < this.degenerationDraw.size(); i++) {
			Vertex dg = this.degenerations.get(i);
			PointDraw gaussMark = ((PointDraw) degenerationDraw.get(i));
			gaussMark.setColor(degenerationVisualizable.getColor());

			if (degenerationVisualizable.isLabelOn() & !degenerationVisualizable.isCoordsOn()) {
				gaussMark.setLabelColor(degenerationVisualizable.getLabelColor());
				String lb = dg.getId();
//				gaussMark.setLabelOn(true);
//				gaussMark.setLabel(lb);
//				gaussMark.setLabelFont(degenerationVisualizable.getLabelFontType());
//				gaussMark.setLabelSize(degenerationVisualizable.getLabelSize());
//				gaussMark.setLabelStyle(degenerationVisualizable.getLabelStyle());
				
				gl.glRasterPos3f((float) dg.getCoords().getX(), (float) dg.getCoords().getY(), (float) dg.getCoords().getZ());
				glut.glutBitmapString(GLUT.BITMAP_HELVETICA_10, lb);
				
			}
			if (!degenerationVisualizable.isLabelOn() & degenerationVisualizable.isCoordsOn()) {
				gaussMark.setLabelColor(degenerationVisualizable.getLabelColor());
				String lb = ("(" + nf.format((dg.getCoords()).getX()) + ";" + nf.format((dg.getCoords()).getY()) + ")");
//				gaussMark.setLabelOn(true);
//				gaussMark.setLabel(lb);
//				gaussMark.setLabelFont(degenerationVisualizable.getLabelFontType());
//				gaussMark.setLabelSize(degenerationVisualizable.getLabelSize());
//				gaussMark.setLabelStyle(degenerationVisualizable.getLabelStyle());
				
				gl.glRasterPos3f((float) dg.getCoords().getX(), (float) dg.getCoords().getY(), (float) dg.getCoords().getZ());
				glut.glutBitmapString(GLUT.BITMAP_HELVETICA_10, lb);
			}
			if (degenerationVisualizable.isLabelOn() & degenerationVisualizable.isCoordsOn()) {
				gaussMark.setLabelColor(degenerationVisualizable.getLabelColor());
				String lb = dg.getId() + " - " + "(" + nf.format((dg.getCoords()).getX()) + ";" + nf.format((dg.getCoords()).getY()) + ")";
//				gaussMark.setLabelOn(true);
//				gaussMark.setLabel(lb);
//				gaussMark.setLabelFont(degenerationVisualizable.getLabelFontType());
//				gaussMark.setLabelSize(degenerationVisualizable.getLabelSize());
//				gaussMark.setLabelStyle(degenerationVisualizable.getLabelStyle());
				
				gl.glRasterPos3f((float) dg.getCoords().getX(), (float) dg.getCoords().getY(), (float) dg.getCoords().getZ());
				glut.glutBitmapString(GLUT.BITMAP_HELVETICA_10, lb);
			}
			gaussMark.setBasePoint(this.view.getViewStateJOGL().getBasePoint());
			gaussMark.draw(gl);
		}

	}

	/** {@inheritDoc} */
	public void select(Point p) {
		ArrayList<Object> selections = ((IViewJOGL) this.view).getControllerJOGL().getSelection();
		Draw draw;
		int index;
		if (((PostpViewState) view.getViewState()).getDegenerationVisualizable().isSelectable()) {
			ListIterator<Draw> vtx = degenerationDraw.listIterator();
			while (vtx.hasNext()) {
				draw = vtx.next();
				if (draw.contains(p)) {
					if (draw.isSelected()) {
						draw.setSelected(false);
						index = selections.indexOf(draw.getRepresents());
						selections.remove(index);
						return;
					} else {
						draw.setSelected(true);
						selections.add(draw.getRepresents());
						return;
					}
				}
			}
			((IViewJOGL) this.view).getDrawingAreaJOGL().recompose();
		}
	}

	/** {@inheritDoc} */
	public void selectAll() {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc} */
	public String getLabel() {
		return DegenerationComposer.DEGENERATION_COMPOSER;
	}

	/** {@inheritDoc} */
	public boolean contains(IPoint3d arg0) {
		// TODO Auto-generated method stub
		return false;
	}

	/** {@inheritDoc} */
	public void deSelectAll() {
		ArrayList<Object> selections = ((IViewJOGL) this.view).getControllerJOGL().getSelection();
		ListIterator<Draw> pts = degenerationDraw.listIterator();
		while (pts.hasNext()) {
			Draw draw = pts.next();
			draw.setSelected(false);
		}
		selections.clear();
	}

	/** {@inheritDoc} */
	public Visualizable getVisualizable() {
		return degenerationVisualizable;
	}

	/** {@inheritDoc} */
	public void setVisualizable(Visualizable visualizable) {
		this.degenerationVisualizable = (DegenerationVisualizable) visualizable;
	}

	/** {@inheritDoc} */
	public boolean isOn() {
		return degenerationVisualizable.isOn();
	}

	/** {@inheritDoc} */
	public void setIsOn(boolean isOn) {
		degenerationVisualizable.setIsOn(isOn);
	}

	/** {@inheritDoc} */
	public void unSelectAll() {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc} */
	public void removeAll() {
		// TODO Auto-generated method stub
	}
	
	/** {@inheritDoc} */
	public HalfEdgeDataStructure getDataStructure() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public void setDataStructure(HalfEdgeDataStructure dataStructure) {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc} */
	public void select(IPoint3d p) {
		// TODO Auto-generated method stub
	}

}
