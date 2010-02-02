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
package br.ufmg.dees.insane.ui.rich.meshJOGL.controller;

import java.awt.Point;
import java.awt.geom.Point2D;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Locale;

import javax.media.opengl.GL;
import javax.media.opengl.GLAutoDrawable;

import br.ufmg.dees.insane.commons.visualizable.VertexVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.drawJOGL.PointDraw;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.Composable;
import br.ufmg.dees.insane.drawingAreaJOGL.view.DrawingAreaJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import com.sun.opengl.util.GLUT;

/**
 * The vertex composer for the Mesh/FEM model (OpenGL).
 * @author Vilela, Carlos Henrique Belem
 * @since 28 July 2009
 */
public class NodesComposer implements Composable {

	private DrawingAreaJOGL			da;
	private IViewJOGL				view;
	private MeshJOGLController	controller;
	private HalfEdgeDataStructure	meshModel;
	private ArrayList<PointDraw>	pointsDrawList;
	private GLUT 					glut = new GLUT();
	private VertexVisualizable		vertexVisualizable;
	public static final String		NODES_COMPOSER	= "VERTEX_COMPOSER";

// ****************************************************************************

	/** The default constructor. */
	public NodesComposer() {
	}

// ****************************************************************************

	/**
	 * Default constructor.
	 * @param view The view.
	 * @param meshModel the data structure of the model
	 */
	public NodesComposer(IViewJOGL view, HalfEdgeDataStructure meshModel) {
		this.view = view;
		this.da = view.getDrawingAreaJOGL();
		this.controller = (MeshJOGLController) view.getControllerJOGL();
		this.meshModel = meshModel;
		this.vertexVisualizable = (view.getViewStateJOGL()).getVertexVisualizable();
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void compose() {
		pointsDrawList = new ArrayList<PointDraw>();
		LinkedList<Vertex> vList = this.meshModel.getVerticesList();
		
		for (int i = 0; i < vList.size(); i++) {
			if (!vertexVisualizable.getInvisibleList().contains(vList.get(i))) {
				if (vList.get(i).isCtrlVertex()) {
					if (vertexVisualizable.isCtrlPtsOn()) {
						IPoint3d coords = vList.get(i).getCoords();
						PointDraw pD = new PointDraw(coords, this.view, vList.get(i));
						pointsDrawList.add(pD);
					}
				} else {
					IPoint3d coords = vList.get(i).getCoords();
					PointDraw pD = new PointDraw(coords, this.view, vList.get(i));
					pointsDrawList.add(pD);
				}
			}
		}
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void select(Point p) {
		if (vertexVisualizable.isSelectable()) {
			
			for (int i = 0; i < pointsDrawList.size(); i++) {
			PointDraw draw = pointsDrawList.get(i);
				if (draw.contains(p) & !controller.getSelectedVerticesList().contains((Vertex) draw.getRepresents())) {
					controller.getSelectedVerticesList().add((Vertex) draw.getRepresents());
				} // end of "if"
			} // end of "for"
		da.recompose();
		} //end of "if"
	}
	
	/** {@inheritDoc} */
	public void select(IPoint3d p) {
		if (vertexVisualizable.isSelectable()) {
			
			for (int i = 0; i < pointsDrawList.size(); i++) {
			PointDraw draw = pointsDrawList.get(i);
				if (draw.contains(p) & !controller.getSelectedVerticesList().contains((Vertex) draw.getRepresents())) {
					controller.getSelectedVerticesList().add((Vertex) draw.getRepresents());
				}  else if (draw.contains(p) & controller.getSelectedVerticesList().contains((Vertex) draw.getRepresents())) {
					controller.getSelectedVerticesList().remove((Vertex) draw.getRepresents());
				}
			} // end of "for"
		da.recompose();
		} //end of "if"
	}

// ****************************************************************************
	
	/** {@inheritDoc} */
	public void selectAll() {
		if (vertexVisualizable.isSelectable()) {
			
			for (int i = 0; i < pointsDrawList.size(); i++) {
			PointDraw draw = pointsDrawList.get(i);
				if (!controller.getSelectedVerticesList().contains((Vertex) draw.getRepresents())) {
					controller.getSelectedVerticesList().add((Vertex) draw.getRepresents());
				}
			}	
		da.recompose();
		}
	}

	/** {@inheritDoc} */
	public void deSelectAll() {
		controller.getSelectedVerticesList().clear();
		da.recompose();
	}
	
// ****************************************************************************

	/** {@inheritDoc} */
	public void display(GLAutoDrawable drawable) {
		IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
		Point auxView = da.getViewUnity(aux);
		Point auxView2 = new Point(auxView.x + 10, auxView.y + 10);
		IPoint3d aux2 = new IPoint3d(da.getWorldUnity(auxView2));
		double delta = aux2.distance(aux);
		
		GL gl = drawable.getGL();
		
		for (int i = 0; i < pointsDrawList.size(); i++) {
			PointDraw pD = pointsDrawList.get(i);
			Vertex v = (Vertex) pD.getRepresents();
			
			if (controller.getSelectedVerticesList().contains(v)) {
				pD.setSelected(true);
				pD.setColor(view.getViewStateJOGL().getSelectionVisualizable().getVertexSelectedColor());
			} else if (vertexVisualizable.isCtrlPtsOn()) {
				if (v.isCtrlVertex() && meshModel.getEdges(v).isEmpty()) {
					pD.setSize(1);
					pD.setColor(vertexVisualizable.getCtrlPtsColor());	
				} else {
					pD.setColor(vertexVisualizable.getColor());
				}
			} else if (!vertexVisualizable.isCtrlPtsOn()) {
				if (v.isCtrlVertex() && meshModel.getEdges(v).isEmpty()) {
					pointsDrawList.remove(pD);
				} else {
					pD.setColor(vertexVisualizable.getColor());
				}
			}
			
			pD.draw(gl);
			
			if (this.getVisualizable().isLabelOn()) {
				gl.glRasterPos3f((float) (pointsDrawList.get(i).getPoint().getX() - delta),
						(float) (pointsDrawList.get(i).getPoint().getY() - delta),
						(float) (pointsDrawList.get(i).getPoint().getZ()));
				glut.glutBitmapString(vertexVisualizable.getFontOpenGL(), ((Vertex) pointsDrawList.get(i).getRepresents()).getId());	
			}
			
			if (((VertexVisualizable) this.getVisualizable()).isCoordsOn()) {
				float x = (float) (v.getCoords().getX());
				float y = (float) (v.getCoords().getY());
				float z = (float) (v.getCoords().getZ());
				
				NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.UK);
				numberFormat.setMaximumFractionDigits(3);
				
				gl.glRasterPos3f((float) (x + delta), (float) (y + delta), (float) z);
				glut.glutBitmapString(vertexVisualizable.getFontOpenGL(), "" + "(" + numberFormat.format(x) + ", " + numberFormat.format(y) + ", " + numberFormat.format(z) + ")");
							
			}
			
		}
		
	}
	
// ****************************************************************************


	/** {@inheritDoc} */
	public String getLabel() {
		return NodesComposer.NODES_COMPOSER;
	}

// ****************************************************************************

	/**
	 * Verifies if contains a 2d point.
	 * @param p2d The 2d point.
	 * @return false.
	 */
	public boolean contains(Point2D p2d) {
		return false;
	}

// ****************************************************************************

	/**
	 * Verifies if contains a 3d point.
	 * @param p3d The IPoint3d.
	 * @return false
	 */
	public boolean contains(IPoint3d p3d) {
		return false;
	}

// ****************************************************************************

	/**
	 * @return the pointsDrawList
	 */
	public ArrayList<PointDraw> getPointsDrawList() {
		return pointsDrawList;
	}

	/** {@inheritDoc} */
	public Visualizable getVisualizable() {
		return vertexVisualizable;
	}

	/** {@inheritDoc} */
	public void setVisualizable(Visualizable visualizable) {
		this.vertexVisualizable = (VertexVisualizable) visualizable;

	}

	/** {@inheritDoc}*/
	public HalfEdgeDataStructure getDataStructure() {
		return meshModel;
	}

	/** {@inheritDoc} */
	public boolean isOn() {
		return true;
	}

	/** {@inheritDoc}*/
	public void removeAll() {
		// TODO Auto-generated method stub
		
	}

	/** {@inheritDoc}*/
	public void setDataStructure(HalfEdgeDataStructure meshModel) {
		this.meshModel = meshModel;
	}

	/** {@inheritDoc}*/
	public void setIsOn(boolean isOn) {
		// TODO Auto-generated method stub
		
	}

	/** {@inheritDoc}*/
	public void unSelectAll() {
		// TODO Auto-generated method stub
		
	}

// ****************************************************************************
}
