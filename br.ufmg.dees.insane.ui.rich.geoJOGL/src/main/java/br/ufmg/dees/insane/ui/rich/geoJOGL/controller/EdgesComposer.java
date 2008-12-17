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

package br.ufmg.dees.insane.ui.rich.geoJOGL.controller;

import java.awt.Point;
import java.util.ArrayList;
import java.util.LinkedList;

import javax.media.opengl.GL;
import javax.media.opengl.GLAutoDrawable;

import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.drawJOGL.LineDraw;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.Composable;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.GeoJOGLView;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.GeoJOGLViewState;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.PolygonVisualizable;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;

import com.sun.opengl.util.GLUT;

/**
 * This class composes an edge.
 * @author Vilela, Carlos Henrique Belém
 * @since 17 out 2008
 */
public class EdgesComposer implements Composable {

	private ArrayList<LineDraw> edgesList;
	private PolygonVisualizable polygonVisualizable;
	private HalfEdgeDataStructure dataStructure;
	private GeoJOGLView view;
	private GLUT glut = new GLUT();
	private LinkedList<Edge> eList;

	/**
	 * @param view the view
	 * @param dataStructure the data structure
	 */
	public EdgesComposer(GeoJOGLView view, HalfEdgeDataStructure dataStructure) {
		this.view = view;
		this.polygonVisualizable = ((GeoJOGLViewState) view.getViewStateJOGL()).getPolygonVisualizable();
		this.dataStructure = dataStructure;
	}

	/** {@inheritDoc} */
	public void compose() {
		edgesList = new ArrayList<LineDraw>();
		eList = this.dataStructure.getEdgesList();
		for (int i = 0; i < eList.size(); i++) {
			
			// defines the type of edge to be composed
			Curve shapeCurve = eList.get(i).getShapeCurve();
			
			// composes a straight line
			if (shapeCurve == null) {
				IPoint3d coord1 = eList.get(i).getVStart().getCoords();
				IPoint3d coord2 = eList.get(i).getVEnd().getCoords();
				LineDraw lD = new LineDraw(coord1, coord2, this.view, eList.get(i));
				edgesList.add(lD);	
			
			// composes a circle
			} else if (shapeCurve instanceof Circle) {
				Circle auxCurve = (Circle) shapeCurve;
				int np = auxCurve.getAuxiliarPoints().length;
				for (int a = 0; a < (np - 1); a++) {
					IPoint3d coord1 = auxCurve.getAuxiliarPoints()[a];
					IPoint3d coord2 = auxCurve.getAuxiliarPoints()[a + 1];
					LineDraw lD = new LineDraw(coord1, coord2, this.view, eList.get(i));
					edgesList.add(lD);
				}
				IPoint3d coord1 = auxCurve.getAuxiliarPoints()[0];
				IPoint3d coord2 = auxCurve.getAuxiliarPoints()[np - 1];
				LineDraw lD = new LineDraw(coord1, coord2, this.view, eList.get(i));
				edgesList.add(lD);
			
			// composes an arc
			} else if (shapeCurve instanceof Arc) {
				Arc auxCurve = (Arc) shapeCurve;
				int np = auxCurve.getAuxiliarPoints().length;
				IPoint3d coordS = auxCurve.getStart();
				IPoint3d coord0 = auxCurve.getAuxiliarPoints()[0];
				LineDraw lDs = new LineDraw(coordS, coord0, this.view, eList.get(i));
				edgesList.add(lDs);
				for (int a = 0; a < (np - 1); a++) {
					IPoint3d coord1 = auxCurve.getAuxiliarPoints()[a];
					IPoint3d coord2 = auxCurve.getAuxiliarPoints()[a + 1];
					LineDraw lD = new LineDraw(coord1, coord2, this.view, eList.get(i));
					edgesList.add(lD);
				}
				IPoint3d coordN = auxCurve.getAuxiliarPoints()[np - 1];
				IPoint3d coordE = auxCurve.getEnd();
				LineDraw lDe = new LineDraw(coordN, coordE, this.view, eList.get(i));
				edgesList.add(lDe);
			
			// composes a quadratic curve	
			} else if (shapeCurve instanceof QuadraticCurve) {
				QuadraticCurve auxCurve = (QuadraticCurve) shapeCurve;
				auxCurve.setNParts(100);
				int np = auxCurve.getDiscrete().length;
				
				for (int a = 0; a < (np - 1); a++) {
					IPoint3d coord1 = auxCurve.getDiscrete()[a];
					IPoint3d coord2 = auxCurve.getDiscrete()[a + 1];
					LineDraw lD = new LineDraw(coord1, coord2, this.view, eList.get(i));
					edgesList.add(lD);
				}

			// composes a cubic curve	
			} else if (shapeCurve instanceof CubicCurve) {
				CubicCurve auxCurve = (CubicCurve) shapeCurve;
				auxCurve.setNParts(100);
				int np = auxCurve.getDiscrete().length;
				
				for (int a = 0; a < (np - 1); a++) {
					IPoint3d coord1 = auxCurve.getDiscrete()[a];
					IPoint3d coord2 = auxCurve.getDiscrete()[a + 1];
					LineDraw lD = new LineDraw(coord1, coord2, this.view, eList.get(i));
					edgesList.add(lD);
				}	
				
			} // end of "if/else"
			
		} // end of "for i"
		
	} // end of "compose"
	
	/** {@inheritDoc} */
	public boolean contains(IPoint3d arg0) {
		// TODO Auto-generated method stub
		return false;
	}

	/** {@inheritDoc} */
	public String getLabel() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public void select(Point arg0) {
		// TODO Auto-generated method stub

	}

	/** {@inheritDoc} */
	public void selectAll() {
		// TODO Auto-generated method stub

	}

	/** {@inheritDoc} */
	public void display(GLAutoDrawable drawable) {
		GL gl = drawable.getGL();

		for (int i = 0; i < edgesList.size(); i++) {
			LineDraw lD = edgesList.get(i);
			lD.draw(gl);
			
			if (((Edge) edgesList.get(i).getRepresents()).getShapeCurve() == null) {
				gl.glRasterPos3f((float) (((edgesList.get(i).getPi().getX() + edgesList.get(i).getPf().getX()) / 2) + 0.5),
						(float) (((edgesList.get(i).getPi().getY() + edgesList.get(i).getPf().getY()) / 2) + 0.5),
						(float) (((edgesList.get(i).getPi().getZ() + edgesList.get(i).getPf().getZ()) / 2) + 0.5));
				glut.glutBitmapString(GLUT.BITMAP_HELVETICA_10, ((Edge) edgesList.get(i).getRepresents()).getId());	
			} else if (((Edge) edgesList.get(i).getRepresents()).getShapeCurve() instanceof Arc) {
				int size = ((Arc) ((Edge) edgesList.get(i).getRepresents()).getShapeCurve()).getNParts();
				gl.glRasterPos3f((float) (((edgesList.get(size).getPi().getX() + edgesList.get(size).getPf().getX()) / 2) + 0.5),
						(float) (((edgesList.get(size).getPi().getY() + edgesList.get(size).getPf().getY()) / 2) + 0.5),
						(float) (((edgesList.get(size).getPi().getZ() + edgesList.get(size).getPf().getZ()) / 2) + 0.5));
				glut.glutBitmapString(GLUT.BITMAP_HELVETICA_10, ((Edge) edgesList.get(size).getRepresents()).getId());
			} else if (((Edge) edgesList.get(i).getRepresents()).getShapeCurve() instanceof QuadraticCurve) {
				int size = 50;
				gl.glRasterPos3f((float) (((edgesList.get(size).getPi().getX() + edgesList.get(size).getPf().getX()) / 2) + 0.5),
						(float) (((edgesList.get(size).getPi().getY() + edgesList.get(size).getPf().getY()) / 2) + 0.5),
						(float) (((edgesList.get(size).getPi().getZ() + edgesList.get(size).getPf().getZ()) / 2) + 0.5));
				glut.glutBitmapString(GLUT.BITMAP_HELVETICA_10, ((Edge) edgesList.get(size).getRepresents()).getId());
			} else if (((Edge) edgesList.get(i).getRepresents()).getShapeCurve() instanceof CubicCurve) {
				int size = 25;
				gl.glRasterPos3f((float) (((edgesList.get(size).getPi().getX() + edgesList.get(size).getPf().getX()) / 2) + 0.5),
						(float) (((edgesList.get(size).getPi().getY() + edgesList.get(size).getPf().getY()) / 2) + 0.5),
						(float) (((edgesList.get(size).getPi().getZ() + edgesList.get(size).getPf().getZ()) / 2) + 0.5));
				glut.glutBitmapString(GLUT.BITMAP_HELVETICA_10, ((Edge) edgesList.get(size).getRepresents()).getId());
			} else {
				int size = 50;
				gl.glRasterPos3f((float) (((edgesList.get(size).getPi().getX() + edgesList.get(size).getPf().getX()) / 2) + 0.5),
						(float) (((edgesList.get(size).getPi().getY() + edgesList.get(size).getPf().getY()) / 2) + 0.5),
						(float) (((edgesList.get(size).getPi().getZ() + edgesList.get(size).getPf().getZ()) / 2) + 0.5));
				glut.glutBitmapString(GLUT.BITMAP_HELVETICA_10, ((Edge) edgesList.get(size).getRepresents()).getId());
			}
			
		}
	}

	/** {@inheritDoc} */
	public boolean isOn() {
		return true;
	}

	/** {@inheritDoc} */
	public void setIsOn(boolean arg0) {
		// TODO Auto-generated method stub

	}

	/** {@inheritDoc} */
	public void unSelectAll() {
		// TODO Auto-generated method stub

	}

	/** {@inheritDoc} */
	public Visualizable getVisualizable() {
		return polygonVisualizable;
	}

	/** {@inheritDoc} */
	public void setVisualizable(Visualizable arg0) {

	}

	/**
	 * @return the data structure
	 */
	public HalfEdgeDataStructure getDataStructure() {
		return dataStructure;
	}

	/**
	 * @param dataStructure the data structure to set
	 */
	public void setDataStructure(HalfEdgeDataStructure dataStructure) {
		this.dataStructure = dataStructure;
	}

	/** {@inheritDoc} */
	public void deSelectAll() {
		// TODO Auto-generated method stub
		
	}

}
