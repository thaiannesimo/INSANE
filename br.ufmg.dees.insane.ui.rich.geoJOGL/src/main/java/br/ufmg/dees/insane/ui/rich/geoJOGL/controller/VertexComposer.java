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

import java.awt.Color;
import java.awt.Point;
import java.util.ArrayList;
import java.util.LinkedList;

import javax.media.opengl.GL;
import javax.media.opengl.GLAutoDrawable;

import br.ufmg.dees.insane.commons.visualizable.VertexVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.drawJOGL.PointDraw;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.Composable;
import br.ufmg.dees.insane.drawingAreaJOGL.view.DrawingAreaJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.GeoJOGLView;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.GeoJOGLViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import com.sun.opengl.util.GLUT;

/**
 * This class composes a vertex.
 * @author Vilela, Carlos Henrique Belem
 * @since 17 out 2008
 */
public class VertexComposer implements Composable {

	private HalfEdgeDataStructure 	dataStructure;
	private DrawingAreaJOGL 		da;
	private GeoJOGLView 			view;
	private GeoJOGLPrepController	controller;
	private VertexVisualizable 		vertexVisualizable;
	private ArrayList<PointDraw> 	vertexList;
	private LinkedList<Vertex> 		vList;
	private GLUT 					glut = new GLUT();
	public static final String		VERTEX_COMPOSER	= "VERTEX_COMPOSER";
		
	// ****************************************************************************
	
	/**
	 * This is the default constructor.
	 * @param view the view
	 * @param dataStructure the Data Structure
	 */
	public VertexComposer(GeoJOGLView view, HalfEdgeDataStructure dataStructure) {
		this.view = view;
		this.vertexVisualizable = ((GeoJOGLViewState) view.getViewStateJOGL()).getVertexVisualizable();
		this.da = (DrawingAreaJOGL) ((GeoJOGLView) this.view).getDrawingAreaJOGL();
		this.controller = (GeoJOGLPrepController) ((GeoJOGLView) this.view).getControllerJOGL();
		this.dataStructure = dataStructure;
	}
	
	// ****************************************************************************
	
	/** {@inheritDoc} */
	public void compose() {
		vertexList = new ArrayList<PointDraw>();
		vList = this.dataStructure.getVerticesList();
		for (int i = 0; i < vList.size(); i++) {
			IPoint3d coords = vList.get(i).getCoords();
			PointDraw pD = new PointDraw(coords, this.view, vList.get(i));
			vertexList.add(pD);
		}
	}

	// ****************************************************************************
	
	/** {@inheritDoc} */
	public boolean contains(IPoint3d arg0) {
		// TODO Auto-generated method stub
		return false;
	}

	// ****************************************************************************
	
	/** {@inheritDoc} */
	public String getLabel() {
		return VertexComposer.VERTEX_COMPOSER;
	}

	// ****************************************************************************
	
	/** {@inheritDoc} */
	public void select(Point p) {
		if (vertexVisualizable.isSelectable()) {
			
			for (int i = 0; i < vertexList.size(); i++) {
			PointDraw draw = vertexList.get(i);
				if (draw.contains(p) & !controller.getSelectedVerticesList().contains((Vertex) draw.getRepresents())) {
					controller.getSelectedVerticesList().add((Vertex) draw.getRepresents());
				} // end of "if"
			} // end of "for"
		da.recompose();
		} //end of "if"
	}

	// ****************************************************************************
	
	/** {@inheritDoc} */
	public void selectAll() {
		if (vertexVisualizable.isSelectable()) {
			
			for (int i = 0; i < vertexList.size(); i++) {
			PointDraw draw = vertexList.get(i);
				if (!controller.getSelectedVerticesList().contains((Vertex) draw.getRepresents())) {
					controller.getSelectedVerticesList().add((Vertex) draw.getRepresents());
				}
			}	
		da.recompose();
		}
	}

	// ****************************************************************************
	
	/** {@inheritDoc} */
	public void display(GLAutoDrawable drawable) {
		GL gl = drawable.getGL();
		
		for (int i = 0; i < vertexList.size(); i++) {
			PointDraw pD = vertexList.get(i);
			Vertex v = (Vertex) pD.getRepresents();
			
			if (controller.getSelectedVerticesList().contains(v)) {
				pD.setSelected(true);
				pD.setColor(Color.RED);
			} else if (vertexVisualizable.isCtrlPtsOn()) {
				if (v.isCtrlVertex() && dataStructure.getEdges(v).isEmpty()) {
					pD.setSize(1);
					pD.setColor(vertexVisualizable.getCtrlPtsColor());	
				} else {
					pD.setColor(vertexVisualizable.getColor());
				}
			} else if (!vertexVisualizable.isCtrlPtsOn()) {
				if (v.isCtrlVertex() && dataStructure.getEdges(v).isEmpty()) {
					pD.setColor(Color.BLACK);
					//vertexList.remove(pD);
				} else {
					pD.setColor(vertexVisualizable.getColor());
				}
			}
			
			pD.draw(gl);
			
			if (this.getVisualizable().isLabelOn()) {
				gl.glRasterPos3f((float) (vertexList.get(i).getPoint().getX() + 0.5),
						(float) (vertexList.get(i).getPoint().getY() + 0.5),
						(float) (vertexList.get(i).getPoint().getZ() + 0.5));
				glut.glutBitmapString(GLUT.BITMAP_HELVETICA_10, ((Vertex) vertexList.get(i).getRepresents()).getId());	
			}
			
		}
		
	}

	// ****************************************************************************
	
	/** {@inheritDoc} */
	public boolean isOn() {
		return true;
	}

	// ****************************************************************************
	
	/** {@inheritDoc} */
	public void setIsOn(boolean arg0) {
		// TODO Auto-generated method stub
		
	}

	// ****************************************************************************
	
	/** {@inheritDoc} */
	public void unSelectAll() {
		// TODO Auto-generated method stub
		
	}

	// ****************************************************************************
	
	/** {@inheritDoc} */
	public Visualizable getVisualizable() {
		return vertexVisualizable;
	}

	// ****************************************************************************
	
	/** {@inheritDoc} */
	public void setVisualizable(Visualizable arg0) {
		
		
	}

	// ****************************************************************************
	
	/**
	 * @return the Data Structure
	 */
	public HalfEdgeDataStructure getDataStructure() {
		return dataStructure;
	}

	// ****************************************************************************
	
	/**
	 * @param dataStructure the Data Structure to set
	 */
	public void setDataStructure(HalfEdgeDataStructure dataStructure) {
		this.dataStructure = dataStructure;
	}

	// ****************************************************************************
	
	/** {@inheritDoc} */
	public void deSelectAll() {
		controller.getSelectedVerticesList().clear();
		da.recompose();
	}

	// ****************************************************************************
	
	/**
	 * Return the vertexList.
	 * @return the vertexList
	 */
	public ArrayList<PointDraw> getVertexList() {
		return vertexList;
	}

	/** {@inheritDoc} */
	public void removeAll() {
		// TODO Auto-generated method stub
		
	}

	// ****************************************************************************

}
