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
import br.ufmg.dees.insane.drawJOGL.FaceDraw;
import br.ufmg.dees.insane.drawJOGL.LineDraw;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.Composable;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.GeoJOGLView;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.GeoJOGLViewState;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.PolygonVisualizable;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * This class composes a face.
 * @author Vilela, Carlos Henrique Belém
 * @since 17 out 2008
 */
public class FacesComposer implements Composable {

	
	private ArrayList<FaceDraw> facesList;
	private PolygonVisualizable polygonVisualizable;
	private HalfEdgeDataStructure dataStructure;
	private GeoJOGLView view;
	
	/**
	 * @param view the view
	 * @param dataStructure the data structure
	 */
	public FacesComposer(GeoJOGLView view, HalfEdgeDataStructure dataStructure) {
		this.view = view;
		this.polygonVisualizable = ((GeoJOGLViewState) view.getViewStateJOGL()).getPolygonVisualizable();
		this.dataStructure = dataStructure;
	}
	
	/** {@inheritDoc} */
	public void compose() {
		facesList = new ArrayList<FaceDraw>();
		LinkedList<Face> fList = dataStructure.getPlanarSubdivision().getFaceList();
		
		for (int i = 0; i < fList.size(); i++) {
			// defines the type of edge to be composed
			Curve shapeCurve = fList.get(i).getLoopList().get(0).getHalfEdgeList().get(0).getEdge().getShapeCurve();
			// composes a regular face
			if (shapeCurve == null) {
				LinkedList<Vertex> vList = new LinkedList<Vertex>();
				for (int ii = 0; ii < fList.get(i).getLoopList().size(); ii++) {
					for (int iii = 0; iii < fList.get(i).getLoopList().get(ii).getHalfEdgeList().size(); iii++) {
						Vertex vertex = fList.get(i).getLoopList().get(ii).getHalfEdgeList().get(iii).getVertex();
						vList.add(vertex);
					}
				}
				FaceDraw fD = new FaceDraw(vList);
				facesList.add(fD);
			// composes a circular face
			} else if (shapeCurve instanceof Circle) {
				LinkedList<Vertex> vList = new LinkedList<Vertex>();
				Circle auxCurve = (Circle) shapeCurve;
				int np = auxCurve.getAuxiliarPoints().length;
				for (int a = 0; a < (np - 1); a++) {
					Vertex vertex = new Vertex("", auxCurve.getAuxiliarPoints()[a]);
					vList.add(vertex);
				}
				FaceDraw fD = new FaceDraw(vList);
				facesList.add(fD);
			}
		}
	}	
	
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
		
		for (int i = 0; i < facesList.size(); i++) {
			FaceDraw fD = facesList.get(i);
			fD.draw(gl);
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

	public void deSelectAll() {
		// TODO Auto-generated method stub
		
	}

}
