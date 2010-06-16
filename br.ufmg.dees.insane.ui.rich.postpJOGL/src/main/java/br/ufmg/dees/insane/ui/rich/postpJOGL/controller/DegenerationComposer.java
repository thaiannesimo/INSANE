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
import java.util.Locale;

import javax.media.opengl.GL;
import javax.media.opengl.GLAutoDrawable;

import br.ufmg.dees.insane.commons.visualizable.DegenerationVisualizable;
import br.ufmg.dees.insane.commons.visualizable.VertexVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.drawJOGL.Draw;
import br.ufmg.dees.insane.drawJOGL.PointDraw;
import br.ufmg.dees.insane.drawJOGL.VertexDraw;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.Composable;
import br.ufmg.dees.insane.drawingAreaJOGL.view.DrawingAreaJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.PlanarSubdivision;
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
	private DrawingAreaJOGL da;
	private PostpJOGLController	controller;
	private ArrayList<Draw> degenerationDraw = new ArrayList<Draw>();
	public static final String DEGENERATION_COMPOSER = "DEGENERATION_COMPOSER";
	private LinkedList<PlanarSubdivision> solidsList;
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
	public DegenerationComposer(IViewJOGL view, HalfEdgeDataStructure model) {
		this.view = view;
		da = this.view.getDrawingAreaJOGL();
		controller = (PostpJOGLController)this.view.getControllerJOGL();
		this.solidsList = model.getSolidList();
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
	@SuppressWarnings("unchecked")
	private void composeDegenenrationDraw() {
		degenerationDraw = new ArrayList<Draw>();
		for(int i = 0;i<solidsList.size();i++){
			PlanarSubdivision solid = solidsList.get(i);
			LinkedList<Vertex> vList = (LinkedList<Vertex>)solid.getValue("DegenerationsPoints"); 
			for(int j=0;j<vList.size();j++){
				Vertex v = vList.get(j);
				VertexDraw point = new VertexDraw(v.getCoords(), this.view, v);
				degenerationDraw.add(point);
			}
		}
	}

	/**
	 * The method compose the degeneration draw.
	 */
	@SuppressWarnings("unchecked")
	private void composeDegenenrationSelection() {
		degenerationDraw = new ArrayList<Draw>();
		for (int i = 0; i < solidsList.size(); i++) {
			PlanarSubdivision solid = solidsList.get(i);
			LinkedList<Vertex> vList = (LinkedList<Vertex>) solid.getValue("DegenerationsPoints");
			for (int j = 0; j < vList.size(); j++) {
				Vertex v = vList.get(j);
				if (((PostpJOGLController) ((IViewJOGL) view).getControllerJOGL()).getVisibleVerticesList().contains(v)) {
					VertexDraw point = new VertexDraw(v.getCoords(), this.view, v);
					degenerationDraw.add(point);
				}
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
	 * Auxiliar method.
	 * @param drawable drawable.
	 */
	private void degenerationsDraw(GLAutoDrawable drawable) {
		double delta = ((IViewJOGL) this.view).getViewStateJOGL().getGeneralVisualizable().getDrawUnit()/2.0;
		GL gl = drawable.getGL();
		for (int i = 0; i < degenerationDraw.size(); i++) {
			VertexDraw pD = (VertexDraw) degenerationDraw.get(i);
			Vertex v = (Vertex) pD.getRepresents();
			if (controller.getSelectedVerticesList().contains(v)) {
				pD.setSelected(true);
				pD.setSize(5);
				pD.setColor(view.getViewStateJOGL().getSelectionVisualizable().getVertexSelectedColor());
				pD.draw(gl);
			}else{
				pD.setColor(degenerationVisualizable.getColor());
				pD.setSize(5);
				pD.draw(gl);
			}
		
			if (this.getVisualizable().isLabelOn()) {
				gl.glRasterPos3f((float) (v.getCoords().getX() - delta), (float) (v.getCoords().getY() - delta), (float) (v.getCoords().getZ()));
				glut.glutBitmapString(degenerationVisualizable.getFontOpenGL(), ((Vertex) degenerationDraw.get(i).getRepresents()).getId());
			}

			if (((DegenerationVisualizable) this.getVisualizable()).isCoordsOn()) {
				float x = (float) (v.getCoords().getX());
				float y = (float) (v.getCoords().getY());
				float z = (float) (v.getCoords().getZ());

				NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.UK);
				numberFormat.setMaximumFractionDigits(3);

				gl.glRasterPos3f((float) (x + delta), (float) (y + delta), (float) z);
				glut.glutBitmapString(degenerationVisualizable.getFontOpenGL(), "" + "(" + numberFormat.format(x) + ", " + numberFormat.format(y) + ", " + numberFormat.format(z) + ")");
			}
		}
	}
	
//	/**
//	 * The method draws the degeneration.
//	 * @param dr The jogl graphics.
//	 */
//	private void degenerationsDraw(GLAutoDrawable dr) {
//		GL gl = dr.getGL();
//		
//		nf = NumberFormat.getNumberInstance();
//		// Drawing the gaussMarks
//		for (int i = 0; i < this.degenerationDraw.size(); i++) {
//			VertexDraw gaussMark = ((VertexDraw) degenerationDraw.get(i));
//			Vertex dg = (Vertex)gaussMark.getRepresents();
//			gaussMark.setColor(degenerationVisualizable.getColor());
//
//			if (degenerationVisualizable.isLabelOn() & !degenerationVisualizable.isCoordsOn()) {
//				gaussMark.setLabelColor(degenerationVisualizable.getLabelColor());
//				String lb = dg.getId();
////				gaussMark.setLabelOn(true);
////				gaussMark.setLabel(lb);
////				gaussMark.setLabelFont(degenerationVisualizable.getLabelFontType());
////				gaussMark.setLabelSize(degenerationVisualizable.getLabelSize());
////				gaussMark.setLabelStyle(degenerationVisualizable.getLabelStyle());
//				
//				gl.glRasterPos3f((float) dg.getCoords().getX(), (float) dg.getCoords().getY(), (float) dg.getCoords().getZ());
//				glut.glutBitmapString(GLUT.BITMAP_HELVETICA_10, lb);
//				
//			}
//			if (!degenerationVisualizable.isLabelOn() & degenerationVisualizable.isCoordsOn()) {
//				gaussMark.setLabelColor(degenerationVisualizable.getLabelColor());
//				String lb = ("(" + nf.format((dg.getCoords()).getX()) + ";" + nf.format((dg.getCoords()).getY()) + ")");
////				gaussMark.setLabelOn(true);
////				gaussMark.setLabel(lb);
////				gaussMark.setLabelFont(degenerationVisualizable.getLabelFontType());
////				gaussMark.setLabelSize(degenerationVisualizable.getLabelSize());
////				gaussMark.setLabelStyle(degenerationVisualizable.getLabelStyle());
//				
//				gl.glRasterPos3f((float) dg.getCoords().getX(), (float) dg.getCoords().getY(), (float) dg.getCoords().getZ());
//				glut.glutBitmapString(GLUT.BITMAP_HELVETICA_10, lb);
//			}
//			if (degenerationVisualizable.isLabelOn() & degenerationVisualizable.isCoordsOn()) {
//				gaussMark.setLabelColor(degenerationVisualizable.getLabelColor());
//				String lb = dg.getId() + " - " + "(" + nf.format((dg.getCoords()).getX()) + ";" + nf.format((dg.getCoords()).getY()) + ")";
////				gaussMark.setLabelOn(true);
////				gaussMark.setLabel(lb);
////				gaussMark.setLabelFont(degenerationVisualizable.getLabelFontType());
////				gaussMark.setLabelSize(degenerationVisualizable.getLabelSize());
////				gaussMark.setLabelStyle(degenerationVisualizable.getLabelStyle());
//				
//				gl.glRasterPos3f((float) dg.getCoords().getX(), (float) dg.getCoords().getY(), (float) dg.getCoords().getZ());
//				glut.glutBitmapString(GLUT.BITMAP_HELVETICA_10, lb);
//			}
//			gaussMark.draw(gl);
//		}
//
//	}

	/** {@inheritDoc} */
	public void select(IPoint3d p) {
		if (degenerationVisualizable.isSelectable()) {
			for (int i = 0; i < degenerationDraw.size(); i++) {
				VertexDraw draw = (VertexDraw) degenerationDraw.get(i);
				if (draw.contains(p) && !controller.getSelectedVerticesList().contains((Vertex) draw.getRepresents())) {
					controller.getSelectedVerticesList().add((Vertex) draw.getRepresents());
					controller.getSelection().add((Vertex) draw.getRepresents());
				} else if (draw.contains(p) && controller.getSelectedVerticesList().contains((Vertex) draw.getRepresents())) {
					controller.getSelectedVerticesList().remove((Vertex) draw.getRepresents());
					controller.getSelection().remove((Vertex) draw.getRepresents());
				}
			} // end of "for"
			da.recompose();
		} // end of "if"
	}
	
	/** {@inheritDoc} */
	public void select(Point p) {
		if (degenerationVisualizable.isSelectable()) {
			for (int i = 0; i < degenerationDraw.size(); i++) {
				VertexDraw draw = (VertexDraw)degenerationDraw.get(i);
				if (draw.contains(p) & !controller.getSelectedVerticesList().contains((Vertex) draw.getRepresents())) {
					controller.getSelectedVerticesList().add((Vertex) draw.getRepresents());
				} // end of "if"
			} // end of "for"
		da.recompose();
		} //end of "if"
	}

	/** {@inheritDoc} */
	public void selectAll() {
		if (degenerationVisualizable.isSelectable()) {
			for (int i = 0; i < degenerationDraw.size(); i++) {
				VertexDraw draw = (VertexDraw) degenerationDraw.get(i);
				if (!controller.getSelectedVerticesList().contains((Vertex) draw.getRepresents())) {
					controller.getSelectedVerticesList().add((Vertex) draw.getRepresents());
				}
			}
			da.recompose();
		}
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

}
