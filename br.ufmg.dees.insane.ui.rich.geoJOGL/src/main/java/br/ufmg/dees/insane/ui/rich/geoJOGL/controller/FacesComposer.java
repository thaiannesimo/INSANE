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
import br.ufmg.dees.insane.drawJOGL.PolygonDraw;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.Composable;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.GeoJOGLView;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.GeoJOGLViewState;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.PolygonVisualizable;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * This class composes a face.
 * @author Vilela, Carlos Henrique Belém
 * @since 17 out 2008
 */
public class FacesComposer implements Composable {

	
	private ArrayList<PolygonDraw> facesList;
	private PolygonVisualizable polygonVisualizable;
	private HalfEdgeDataStructure dataStructure;
	private ArrayList<String> verticesIDs;
//	private ArrayList<String> edgesIDs;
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
//		IPoint3d coordStart = this.dataStructure.getVertex(vertexStartID).getCoords();
//		IPoint3d coordEnd = this.dataStructure.getVertex(vertexEndID).getCoords();
//		Vertex vStart = this.dataStructure.getVertex(coordStart);
//		Vertex vEnd = this.dataStructure.getVertex(coordEnd);
//		LinkedList<Edge> eList = this.dataStructure.getEdgesList();
//		Edge aux = new Edge(vStart, vEnd);
//		eList.add(aux);
//		edgesList = new ArrayList<LineDraw>();
		
		LinkedList<Vertex> vList = new LinkedList<Vertex>();
		for (int i = 0; i < verticesIDs.size(); i++) {
			Vertex aux = this.dataStructure.getVertex(verticesIDs.get(i));
			vList.add(aux);
		}
		
//		LinkedList<Face> fList = this.dataStructure.getFacesList();
//		String id = new String();
//		Loop loop = new Loop();
//		Face aux = new Face(id, loop);
//		fList.add(aux);
				
		ArrayList<PolygonDraw> facesList = new ArrayList<PolygonDraw>();
		facesList = new ArrayList<PolygonDraw>();
		for (int i = 0; i < vList.size(); i++) {
			ArrayList<IPoint3d> pList = new ArrayList<IPoint3d>();
			pList.add(vList.get(i).getCoords());
			PolygonDraw pD = new PolygonDraw(pList);
			facesList.add(pD);		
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
			PolygonDraw pD = facesList.get(i);
			pD.draw(gl);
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

}
