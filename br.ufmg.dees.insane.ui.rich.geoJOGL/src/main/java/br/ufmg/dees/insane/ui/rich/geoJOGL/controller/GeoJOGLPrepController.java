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
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Locale;

import javax.media.opengl.GL;
import javax.media.opengl.GLAutoDrawable;

import br.ufmg.dees.insane.drawingAreaJOGL.controller.Composable;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.ControllerJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorKE;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorKF;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorKV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.GeoJOGLView;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * The geometric controller for the Data Structure.
 * @author Vilela, Carlos Henrique Belem
 * @since 21 out 2008 
 */

public class GeoJOGLPrepController extends ControllerJOGL {

	// ****************************************************************************
	
	private VertexComposer vertexComposer;
	private EdgesComposer edgesComposer;
	private FacesComposer facesComposer;
	private GeoJOGLView view;
	private GLAutoDrawable drawable;
	private NumberFormat numberFormat;
	private HalfEdgeDataStructure dataStructure = new HalfEdgeDataStructure();
	private ArrayList<Composable> composers = this.getComposers();
    private ArrayList<Vertex> selectedVerticesList = new ArrayList<Vertex>();
    private ArrayList<Edge> selectedEdgesList = new ArrayList<Edge>();
    private ArrayList<Face> selectedFacesList = new ArrayList<Face>();
	
	// ****************************************************************************
	
	/**
	 * The default constructor.
	 * @param dataStructure the Data Structure
	 */
	public GeoJOGLPrepController(HalfEdgeDataStructure dataStructure) {
		 setUpFormat();
	}

	/**
	 * The constructor method geoJOGLController, initializes IView. 
	 * @param vs a IView
	 */
	public GeoJOGLPrepController(GeoJOGLView vs) {
		this.view = vs;
		 setUpFormat();
	 }

	// ****************************************************************************
	
	/** {@inheritDoc} */
	public synchronized void init() {
		this.clearComposers();
		
		facesComposer = new FacesComposer((GeoJOGLView) view, dataStructure);
		facesComposer.getVisualizable().setIsOn(true);
		this.getComposers().add(facesComposer);
		
		edgesComposer = new EdgesComposer((GeoJOGLView) view, dataStructure);
		edgesComposer.getVisualizable().setIsOn(true);
		this.getComposers().add(edgesComposer);
		
		vertexComposer = new VertexComposer((GeoJOGLView) view, dataStructure);
		vertexComposer.getVisualizable().setIsOn(true);
		this.getComposers().add(vertexComposer);
	
	}
	
	// ****************************************************************************
	
	/**
	 * The method gets the GeoJOGLView.
	 * @return the GeoJOGLView 
	 */
	public IViewJOGL getView() {
		return this.view;
	}

	// ****************************************************************************
	
	/**
	 * The method sets the GeoJOGLView. 
	 * @param newView a new GeoJOGLView 
	 */
	public void setView(GeoJOGLView newView) {
		this.view = newView;
	}
	
	// ****************************************************************************
	
	/** {@inheritDoc} */
	public void add(Object obj) {

	}
	
	// ****************************************************************************
	
	/** {@inheritDoc} */
	public void remove(Object obj) {
		HalfEdgeDataStructure mdlDataStructure = dataStructure;

		if (obj instanceof Vertex) {
			EulerOperatorKV op1 = new EulerOperatorKV(mdlDataStructure);
			Vertex aux = (Vertex) obj;
			op1.removeVertex(dataStructure.getPlanarSubdivision(), aux.getId());

		}

		if (obj instanceof Edge) {
			EulerOperatorKE op2 = new EulerOperatorKE(mdlDataStructure);
			Edge aux = (Edge) obj;
			op2.removeEdge(dataStructure.getPlanarSubdivision(), aux.getId());

		}

		if (obj instanceof Face) {
			EulerOperatorKF op3 = new EulerOperatorKF(mdlDataStructure);
			Face aux = (Face) obj;
			op3.removeFace(dataStructure.getPlanarSubdivision(), aux.getId());

		}

		this.renumerate(obj);
		this.compose();

	}

	// ****************************************************************************
	
	/** Renumerate all faces, edges and vertex of the Planar Subdivision. */
	public void renumElements() {
		HalfEdgeDataStructure mdlDataStructure = dataStructure;
		int cont;

		// Renumerate Vertex
		Vertex v;
		cont = 1;
		ListIterator<Vertex> itrV = mdlDataStructure.getPlanarSubdivision().getVertexList().listIterator();
		while (itrV.hasNext()) {
			v = itrV.next();
			v.setId("" + cont);
			cont++;
		}

		// Renumerate Edges
		Edge edge;
		cont = 1;
		ListIterator<Edge> itrE = mdlDataStructure.getPlanarSubdivision().getEdgeList().listIterator();
		while (itrE.hasNext()) {
			edge = itrE.next();
			edge.setId("" + cont);
			edge.getLeftHalfEdge().setId("he" + cont + "L");
			edge.getRightHalfEdge().setId("he" + cont + "R");
			cont++;
		}

		// Renumerate Faces
		Face face;
		cont = 1;
		ListIterator<Face> itrF = mdlDataStructure.getPlanarSubdivision().getFaceList().listIterator();
		while (itrF.hasNext()) {
			face = itrF.next();
			face.setIndex("R" + cont);
			for (int i = 0; i < face.getLoopList().size(); i++) {
				Loop loop = face.getLoopList().get(i);
				loop.setId("L" + i + "-R" + cont);
			}
			cont++;
		}
	}

	// ****************************************************************************
	
	/** 
	 * Renumber all faces, edges and vertex of the Planar Subdivision.
	 * @param obj An object.
	 */
	public void renumerate(Object obj) {
		HalfEdgeDataStructure mdlDataStructure = dataStructure;
		int cont;

		// Renumerate Vertex
		if (obj instanceof Vertex) {
			Vertex v;
			cont = 1;
			ListIterator<Vertex> itrV = mdlDataStructure.getPlanarSubdivision().getVertexList().listIterator();
			while (itrV.hasNext()) {
				v = itrV.next();
				v.setId("" + cont);
				cont++;
			}
		}

		// Renumerate Edges
		if (obj instanceof Edge) {
			Edge edge;
			cont = 1;
			ListIterator<Edge> itrE = mdlDataStructure.getPlanarSubdivision().getEdgeList().listIterator();
			while (itrE.hasNext()) {
				edge = itrE.next();
				edge.setId("" + cont);
				edge.getLeftHalfEdge().setId("he" + cont + "L");
				edge.getRightHalfEdge().setId("he" + cont + "R");
				cont++;
			}
		}

		// Renumerate Face
		if (obj instanceof Face) {
			Face face;
			cont = 1;
			ListIterator<Face> itrF = mdlDataStructure.getPlanarSubdivision().getFaceList().listIterator();
			while (itrF.hasNext()) {
				face = itrF.next();
				face.setIndex("F" + cont);
				for (int i = 0; i < face.getLoopList().size(); i++) {
					Loop loop = face.getLoopList().get(i);
					loop.setId("L" + i + "-F" + cont);
				}
				cont++;
			}
		}

	}

	// ****************************************************************************	

	/** 
	 * Sets up the number format. 
	 */
	private void setUpFormat() {
		numberFormat = NumberFormat.getNumberInstance(Locale.UK);
		numberFormat.setMaximumFractionDigits(10);
	}
	 
	// ****************************************************************************
	
	/** {@inheritDoc} */
	public void compose() {
		
		Iterator<Composable> it = this.getComposers().iterator();
		while (it.hasNext()) {
			Composable composable = it.next();
			if (composable.getVisualizable().isOn()) {
				composable.compose();
			}
		}
	} //end of compose

	// ****************************************************************************
	
	/** 
	 * Searches if the model already contains a specified 2d point.
	 * @param p2d A Point2D.
	 * @return true or false.
	 */
	public boolean contains(Point2D p2d) {
		return false;
	}
	
	// ****************************************************************************
	
	/** 
	 * Searches if the model already contains a specified 3d point.
	 * @param p3d A IPoint3d.
	 * @return true or false.
	 */
	public boolean contains(IPoint3d p3d) {
		IPoint3d pt;
		PlanarSubdivision plnSub = dataStructure.getPlanarSubdivision();
		ListIterator<Vertex> itr = plnSub.getVertexList().listIterator();
		while (itr.hasNext()) {
			pt = (itr.next()).getCoords();
			if ((pt.getX() == p3d.getX()) & (pt.getY() == p3d.getY()) & (pt.getZ() == p3d.getZ())) {
				return true;
			}
		}

		return false;
	}
	
	// ****************************************************************************
	
	/** {@inheritDoc} */
	public void display(GLAutoDrawable drawable) {
		this.drawable = drawable;
		GL gl = drawable.getGL();

		/* clear all pixels  */
		gl.glClear(GL.GL_COLOR_BUFFER_BIT);
		gl.glClear(GL.GL_COLOR_BUFFER_BIT | GL.GL_DEPTH_BUFFER_BIT);
		gl.glDepthFunc(GL.GL_LEQUAL);
		gl.glEnable(GL.GL_DEPTH_TEST);

		Iterator<Composable> it = this.getComposers().iterator();
		while (it.hasNext()) {
			Composable composable = it.next();
			if (composable.getVisualizable().isOn()) {
				composable.display(drawable);
				
			}
		}

		if (((GeoJOGLView) this.view).getViewStateJOGL().isLimitsHasChanged()) {
			((GeoJOGLView) this.view).getViewStateJOGL().setLimitsHasChanged(false);
//			double dimX = this.view.getViewStateJOGL().getLimits()[3];
//			double dimY = this.view.getViewStateJOGL().getLimits()[4];
//			double dimZ = this.view.getViewStateJOGL().getLimits()[5];
			double[] limits = ((GeoJOGLView) this.view).getViewStateJOGL().getLimits();
			((GeoJOGLView) this.view).getDrawingAreaJOGL().setLimits(limits[0], limits[1], limits[2], limits[3], limits[4], limits[5]);
			//this.view.getDrawingAreaJOGL().setLimits(dimX, dimY, dimZ);
			//this.setlimits(gl, dimX,dimY, dimZ);
			((GeoJOGLView) this.view).getDrawingAreaJOGL().init(drawable);

		}
		
		/* clear the modeling stack matrix */
//	    gl.glPushMatrix();
//		        gl.glLoadIdentity();
//			    gl.glRotatef(20, 0, 0, 1);
//			    gl.glRotatef(45, 1, 0, 1);
//			    gl.glRotatef(20, 0, 1, 1);
//			    
//			    gl.glBegin(GL.GL_LINE);
//				gl.glColor3f(0.0f, 1.0f, 0.0f);
//				gl.glVertex3d(0.0, 0.0, 0.0);
//				gl.glVertex3d(0.0, 10.0, 0.0);
//				gl.glEnd();
//				
//				gl.glBegin(GL.GL_LINE);
//				gl.glColor3f(0.0f, 1.0f, 0.0f);
//				gl.glVertex3d(0.0, 0.0, 0.0);
//				gl.glVertex3d(10.0, 0.0, 0.0);
//				gl.glEnd();
//		gl.glPopMatrix();
//		gl.glFlush();	    
	}
	
	// ****************************************************************************
	
//	/**
//	 * Sets the limits.
//	 * @param gl the OpenGL variable
//	 * @param xDim the 'X' dimension
//	 * @param yDim the 'Y' dimension
//	 * @param zDim the 'Z' dimension
//	 */
//	private void setlimits(GL gl, double xDim, double yDim, double zDim) {
//		double xMin = 0.0;
//		double xMax = 0.0;
//		double yMin = 0.0;
//		double yMax = 0.0;
//		double zMin = 0.0;
//		double zMax = 0.0;
//		
//		if (xDim / 2 > yDim / 2) {
//			xMin = -xDim / 2;
//			xMax = xDim / 2;
//			yMin = -xDim / 2;
//			yMax = xDim / 2;
//			zMin = -zDim / 2;
//			zMax = zDim / 2;
//			((GeoJOGLView) this.view).getDrawingAreaJOGL().setZoom(new Rectangle2D.Double(xMin, yMin, xDim, xDim));
//		} else {
//			xMin = -yDim / 2;
//			xMax = yDim / 2;
//			yMin = -yDim / 2;
//			yMax = yDim / 2;
//			zMin = -zDim / 2;
//			zMax = zDim / 2;
//			((GeoJOGLView) this.view).getDrawingAreaJOGL().setZoom(new Rectangle2D.Double(xMin, yMin, yDim, yDim));
//		}
//		
//		int w = ((GeoJOGLView) this.view).getDrawingAreaJOGL().getBounds().width;
//		int h = ((GeoJOGLView) this.view).getDrawingAreaJOGL().getBounds().height;
//		if (w <= h) {
//			gl.glOrtho(xMin, xMax,
//					   yMin * h / w,
//					   yMax * h / w,
//					   zMin, zMax);
//		System.out.println("Passou Ortho");
//		System.out.println("1 - " + "xMin: " + xMin + " xMax: " + xMax);
//		System.out.println("1 - " + "yMin: " + yMin + " yMax: " + yMax);
//		
//		
//		} else {
//			gl.glOrtho(xMin * w / h,
//					   xMax * w / h,
//					   yMin, yMax, zMin, zMax);
//			
//			System.out.println("Passou Ortho");
//			System.out.println("2 - " + "xMin: " + xMin + " xMax: " + xMax);
//			System.out.println("2 - " + "yMin: " + yMin + " yMax: " + yMax);
//		}
//	}

	// ****************************************************************************
	
	/** {@inheritDoc} */
	public void fit() {
		
	}

	// ****************************************************************************

	/** {@inheritDoc} */
	public synchronized Rectangle2D.Double findMinMax() {

		return null;
	}

	// ****************************************************************************
	
	/** {@inheritDoc} */
	public Object get(Point2D arg0) {
		// TODO Auto-generated method stub
		return null;
	}
	
	// ****************************************************************************
	
	/** {@inheritDoc} */
	public ArrayList<Object> getSelection() {
		// TODO Auto-generated method stub
		return null;
	}
	
	// ****************************************************************************
	
	/** {@inheritDoc} */
	public boolean isSelected() {
		// TODO Auto-generated method stub
		return false;
	}
	
	// ****************************************************************************
	
	/** {@inheritDoc} */
	public Point pick(Point arg0) {
		// TODO Auto-generated method stub
		return null;
	}
	
	// ****************************************************************************
	
	/** {@inheritDoc} */
	public void removeAll() {
		// TODO Auto-generated method stub

	}
	
	// ****************************************************************************
	
	/** {@inheritDoc} */
	public List<ArrayList<Object>> removeSelection() {
		// TODO Auto-generated method stub
		return null;
	}
	
	// ****************************************************************************
	
	/** {@inheritDoc} */
	public void select(IPoint3d p) {
		Iterator<Composable> it = this.composers.iterator();
		while (it.hasNext()) {
			it.next().select(new Point((int) Math.abs(p.getX()), (int) Math.abs(p.getY())));
		}
	}
	
	// ****************************************************************************
	
	/** {@inheritDoc} */
	public void select(Point2D p) {
		Iterator<Composable> it = this.composers.iterator();
		while (it.hasNext()) {
			it.next().select((Point) p);
		}
	}
	
	// ****************************************************************************
	
	/** {@inheritDoc} */
	public void select(Point p) {
		Iterator<Composable> it = this.composers.iterator();
		while (it.hasNext()) {
			it.next().select(p);
		}
	}
	
	// ****************************************************************************
	
	/** {@inheritDoc} */
	public void selectAll() {
		Iterator<Composable> it = this.composers.iterator();
		while (it.hasNext()) {
			it.next().selectAll();
		}
	}
	
	// ****************************************************************************
	
	/** {@inheritDoc} */
	public void unSelectAll() {
		Iterator<Composable> it = this.composers.iterator();
		while (it.hasNext()) {
			it.next().deSelectAll();
		}
	}

	// ****************************************************************************
	
	/** {@inheritDoc} */
	public void setView(IViewJOGL view) {
		this.view = (GeoJOGLView) view;
	}

	// ****************************************************************************
	
	/**
	 * @return the Data Structure
	 */
	public HalfEdgeDataStructure getDataStructure() {
		return dataStructure;
	}

	/**
	 * @param dataStructure the Data Structure to set
	 */
	public void setDataStructure(HalfEdgeDataStructure dataStructure) {
		this.dataStructure = dataStructure;
	}

	// ****************************************************************************
	
	/**
	 * @return the Vertex Composer
	 */
	public VertexComposer getVertexComposer() {
		return vertexComposer;
	}

	/**
	 * @param vertexComposer the Vertex Composer to set
	 */
	public void setVertexComposer(VertexComposer vertexComposer) {
		this.vertexComposer = vertexComposer;
	}

	// ****************************************************************************
	
	/**
	 * @return the Edges Composer
	 */
	public EdgesComposer getEdgesComposer() {
		return edgesComposer;
	}

	/**
	 * @param edgesComposer the Edges Composer to set
	 */
	public void setEdgesComposer(EdgesComposer edgesComposer) {
		this.edgesComposer = edgesComposer;
	}

	// ****************************************************************************
	
	/**
	 * @return the Faces Composer
	 */
	public FacesComposer getFacesComposer() {
		return facesComposer;
	}

	/**
	 * @param facesComposer the Faces Composer to set
	 */
	public void setFacesComposer(FacesComposer facesComposer) {
		this.facesComposer = facesComposer;
	}
	
	// ****************************************************************************
	
	/**
	 * @return the drawable
	 */
	public GLAutoDrawable getDrawable() {
		return drawable;
	}

	// ****************************************************************************
	
	/**
	 * @param drawable the drawable to set
	 */
	public void setDrawable(GLAutoDrawable drawable) {
		this.drawable = drawable;
	}

	// ****************************************************************************
	
	/** {@inheritDoc} */
	@Override
	public Vertex computeBarycenter() {
		// TODO Auto-generated method stub
		return null;
	}
	
	// ****************************************************************************
	
	/**
	 * @return the list of selected vertices
	 */
	public ArrayList<Vertex> getSelectedVerticesList() {
		return selectedVerticesList;
	}

	/**
	 * @param selectedVerticesList the list of selected vertices to set
	 */
	public void setSelectedVerticesList(ArrayList<Vertex> selectedVerticesList) {
		this.selectedVerticesList = selectedVerticesList;
	}

	// ****************************************************************************
	
	/**
	 * @return the list of selected edges
	 */
	public ArrayList<Edge> getSelectedEdgesList() {
		return selectedEdgesList;
	}

	/**
	 * @param selectedEdgesList the list of selected edges to set
	 */
	public void setSelectedEdgesList(ArrayList<Edge> selectedEdgesList) {
		this.selectedEdgesList = selectedEdgesList;
	}

	// ****************************************************************************
	
	/**
	 * @return the list of selected faces
	 */
	public ArrayList<Face> getSelectedFacesList() {
		return selectedFacesList;
	}

	/**
	 * @param selectedFacesList the list of selected faces to set
	 */
	public void setSelectedFacesList(ArrayList<Face> selectedFacesList) {
		this.selectedFacesList = selectedFacesList;
	}

	// ****************************************************************************

} // end of this class
