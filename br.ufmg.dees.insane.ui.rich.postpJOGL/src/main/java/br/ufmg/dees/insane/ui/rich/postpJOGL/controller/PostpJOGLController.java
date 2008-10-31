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
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;

import javax.media.opengl.GL;
import javax.media.opengl.GLAutoDrawable;

import br.ufmg.dees.insane.drawingAreaJOGL.controller.Composable;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.ControllerJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.computationalGeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.postpJOGL.InternalInterfacePostpJOGL;
import br.ufmg.dees.insane.ui.rich.postpJOGL.view.PostpJOGLView;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * The controller for this application.
 * @author Penna, Samuel & Pitangueira, Roque
 * @since April 2008
 */

public class PostpJOGLController extends ControllerJOGL {

	private PostpJOGLView view;

	private HalfEdgeDataStructure modelFemMesh;
	private HalfEdgeDataStructure modelDegenerationMesh;

	private LinkedList<Face> faces;
	private LinkedList<Edge> edges;
	private LinkedList<Vertex> vertices;
	private LinkedList<Vertex> gaussVertex;

	// private RestraintsComposer restraintsComposer;
	// private RestraintsStateComposer restraintsStateComposer;
	private FacesComposer facesComposer;
	// private FacesStateComposer facesStateComposer;
	// private ContoursNodalResultsComposer contoursNodalResultsComposer;
	// private ContoursElementResultsComposer contoursElementResultsComposer;
	// private DiagramsComposer diagramsComposer;
	// private NodalLoadsComposer nodalLoadsComposer;
	private EdgesComposer edgesComposer;
	// private EdgesStateComposer edgesStateComposer;
	// private VerticesComposer verticesComposer;
	// private VerticesStateComposer verticesStateComposer;
	// private DegenerationComposer degenerationComposer;
	// private ModalAnalysisComposer modalAnalysisComposer;
	// private ElementValuesComposer elementValuesComposer;
	// private MeshTriangleComposer meshTriangleComposer;

	private ArrayList<Vertex> visibleVerticesList = new ArrayList<Vertex>();
	private ArrayList<Face> visibleFacesList = new ArrayList<Face>();
	private ArrayList<Edge> visibleEdgesList = new ArrayList<Edge>();

	private Vertex barycenter;

	private String key = "";
	private String keyDiagram = "";
	private LinkedList<Double> resLimits = new LinkedList<Double>();

	private InternalInterfacePostpJOGL intFrame;

	private NumberFormat numberFormat;

	public PostpJOGLController() {
		setUpFormat();
	}

	public PostpJOGLController(PostpJOGLView vs) {
		this.view = vs;
		setUpFormat();

	}

	/** {@inheritDoc} */
	@Override
	public synchronized void init() {
		this.clearComposers();

		// restraintsComposer = new RestraintsComposer(this.view, this.vertices);
		// this.addComposer(restraintsComposer);
		//
		// restraintsStateComposer = new RestraintsStateComposer(this.view, this.vertices);
		// this.addComposer(restraintsStateComposer);
		//
		facesComposer = new FacesComposer(this.view, this.modelFemMesh);
		this.addComposer(facesComposer);
		//
		// contoursNodalResultsComposer = new ContoursNodalResultsComposer(this.view,
		// this.modelFemMesh);
		// this.addComposer(contoursNodalResultsComposer);
		//
		// contoursElementResultsComposer = new ContoursElementResultsComposer(this.view,
		// this.modelFemMesh, this.modelDegenerationMesh);
		// this.addComposer(contoursElementResultsComposer);
		//		
		// diagramsComposer = new DiagramsComposer(this.view, this.modelFemMesh);
		// this.addComposer(diagramsComposer);
		//
		edgesComposer = new EdgesComposer(this.view, this.edges);
		this.addComposer(edgesComposer);
		//
		// verticesComposer = new VerticesComposer(this.view, this.vertices);
		// this.addComposer(verticesComposer);
		//
		// modalAnalysisComposer = new ModalAnalysisComposer(this.view, this.modelFemMesh);
		// modalAnalysisComposer.reset();
		// this.addComposer(modalAnalysisComposer);
		//
		// degenerationComposer = new DegenerationComposer(this.view, this.gaussVertex);
		// this.addComposer(degenerationComposer);
		//
		// nodalLoadsComposer = new NodalLoadsComposer(this.view, this.vertices);
		// this.addComposer(nodalLoadsComposer);
		//
		// elementValuesComposer = new ElementValuesComposer(this.view, this.modelFemMesh);
		// this.addComposer(elementValuesComposer);
		//
		// edgesStateComposer = new EdgesStateComposer(this.view, this.edges);
		// this.addComposer(edgesStateComposer);
		//
		// verticesStateComposer = new VerticesStateComposer(this.view, this.vertices);
		// this.addComposer(verticesStateComposer);
		//
		// facesStateComposer = new FacesStateComposer(this.view, this.modelFemMesh);
		// this.addComposer(facesStateComposer);
		//
		// meshTriangleComposer = new MeshTriangleComposer(this.view, this.modelFemMesh,
		// this.modelDegenerationMesh);
		// meshTriangleComposer.getVisualizable().setIsOn(false);
		// this.addComposer(meshTriangleComposer);

	}

	public void setModel() {

	}

	/** {@inheritDoc} */
	@Override
	public IViewJOGL getView() {
		return this.view;
	}

	/**
	 * The method get LearnView
	 * @param newView a new LearnView
	 */
	public void setView(PostpJOGLView newView) {
		this.view = newView;
	}

	/** {@inheritDoc} */
	@Override
	public void add(Object arg0) {
		// TODO Auto-generated method stub

	}

	private void setUpFormat() {
		numberFormat = NumberFormat.getNumberInstance(Locale.UK);
		numberFormat.setMaximumFractionDigits(10);
	}

	/** {@inheritDoc} */
	@Override
	public void compose() {

		Iterator<Composable> it = this.getComposers().iterator();
		while (it.hasNext()) {
			Composable composable = it.next();
			if (composable.getVisualizable().isOn()) {
				composable.compose();
			}
		}

	}// end of compose

	/** {@inheritDoc} */
	@Override
	public boolean contains(Point2D arg0) {
		// TODO Auto-generated method stub
		return false;
	}

	/** {@inheritDoc} */
	@Override
	public boolean contains(IPoint3d arg0) {
		// TODO Auto-generated method stub
		return false;
	}

	/** {@inheritDoc} */
	@Override
	public void display(GLAutoDrawable drawable) {
		GL gl = drawable.getGL();

		/* clear all pixels */
		gl.glClear(GL.GL_COLOR_BUFFER_BIT);
		gl.glClear(GL.GL_COLOR_BUFFER_BIT | GL.GL_DEPTH_BUFFER_BIT);
		gl.glDepthFunc(GL.GL_LEQUAL);
		gl.glEnable(GL.GL_DEPTH_TEST);

		if (this.view.getViewStateJOGL().isTranslating()) {
			this.view.getViewStateJOGL().setTranslating(false);
			float xMov = (float) this.view.getViewStateJOGL().getMovX();
			float yMov = (float) this.view.getViewStateJOGL().getMovY();
			float zMov = (float) this.view.getViewStateJOGL().getMovZ();
			// gl.glLoadIdentity();

			System.out.println("x: " + xMov + " y: " + yMov + " z:" + zMov);

			System.out.println("aergsaerg");

			gl.glTranslatef(xMov, yMov, zMov);
			// gl.glFlush();
		}

		Iterator<Composable> it = this.getComposers().iterator();
		while (it.hasNext()) {
			Composable composable = it.next();
			if (composable.getVisualizable().isOn()) {
				composable.display(drawable);
			}
		}

		if (this.view.getViewStateJOGL().isLimitsHasChanged()) {
			this.view.getViewStateJOGL().setLimitsHasChanged(false);
			// double dimX = this.view.getViewStateJOGL().getLimits()[3];
			// double dimY = this.view.getViewStateJOGL().getLimits()[4];
			// double dimZ = this.view.getViewStateJOGL().getLimits()[5];
			double[] limits = this.view.getViewStateJOGL().getLimits();
			this.view.getDrawingAreaJOGL().setLimits(limits[0], limits[1], limits[2], limits[3], limits[4], limits[5]);
			// this.view.getDrawingAreaJOGL().setLimits(dimX, dimY, dimZ);
			// this.setlimits(gl, dimX,dimY, dimZ);
			this.view.getDrawingAreaJOGL().init(drawable);

		}

		// gl.glBegin(GL.GL_POINTS);
		// gl.glColor3f(1.0f, 1.0f, 1.0f);
		// gl.glVertex3d(0.0, 0.0, 0.0);
		// gl.glEnd();
		// gl.glFlush();

		/* clear the modeling stack matrix */
		// gl.glPushMatrix();
		// gl.glLoadIdentity();
		// gl.glRotatef(20, 0, 0, 1);
		// gl.glRotatef(45, 1, 0, 1);
		// gl.glRotatef(20, 0, 1, 1);
		//			    
		// gl.glBegin(GL.GL_LINE);
		// gl.glColor3f(0.0f, 1.0f, 0.0f);
		// gl.glVertex3d(0.0, 0.0, 0.0);
		// gl.glVertex3d(0.0, 10.0, 0.0);
		// gl.glEnd();
		//				
		// gl.glBegin(GL.GL_LINE);
		// gl.glColor3f(0.0f, 1.0f, 0.0f);
		// gl.glVertex3d(0.0, 0.0, 0.0);
		// gl.glVertex3d(10.0, 0.0, 0.0);
		// gl.glEnd();
		// gl.glPopMatrix();
		// gl.glFlush();
	}

	/** {@inheritDoc} */
	@Override
	public void fit() {
		// double maxX = calculeMaxX(model.getPointList());
		// double minX = calculeMinX(model.getPointList());
		// double maxY = calculeMaxY(model.getPointList());
		// double minY = calculeMinY(model.getPointList());
		//		
		// //sets the appropriate scale
		// double limX = Math.abs(maxX - minX);
		// double limY = Math.abs(maxY - minY);
		// double limZ = 50;
		// double oX = maxX - limX / 2;
		// double oY = maxX - limY / 2;
		// double oZ = 0.0;
		//		
		// System.out.println("limX: " + limX + " limY: " + limY);
		// System.out.println("maxX: " + maxX + " maxY: " + maxY);
		// System.out.println("minX: " + minX + " minY:" + minY);
		// System.out.println("ox: " + oX + " oy: " + oY);
		//		
		// this.view.getViewStateJOGL().setLimits(oX, oY, oZ, limX, limY, limZ);
		// //this.view.getViewStateJOGL().setLimits(minX, minY, oZ, limX, limY, limZ);
		// this.view.getViewStateJOGL().setLimitsHasChanged(true);
	}

	public double calculeMaxX(ArrayList<IPoint3d> pointList) {
		double maxX = pointList.get(0).getX();
		for (int i = 0; i < pointList.size(); i++) {

			if (pointList.get(i).getX() >= maxX) {

				maxX = pointList.get(i).getX();

			}// end of if
		}// end of for
		System.out.println("maxX:" + maxX);
		return maxX;
	}// end of cauculeMaxX

	public double calculeMaxY(ArrayList<IPoint3d> pointList) {
		double maxY = pointList.get(0).getY();
		for (int i = 0; i < pointList.size(); i++) {

			if (pointList.get(i).getY() >= maxY) {

				maxY = pointList.get(i).getY();

			}// end of if
		}// end of for
		System.out.println("maxY:" + maxY);
		return maxY;
	}// end of cauculeMaxY

	public double calculeMinX(ArrayList<IPoint3d> pointList) {
		double minX = pointList.get(0).getX();
		for (int i = 0; i < pointList.size(); i++) {

			if (pointList.get(i).getX() <= minX) {

				minX = pointList.get(i).getX();

			}// end of if
		}// end of for
		System.out.println("minX:" + minX);
		return minX;
	}// end of cauculeMinX

	public double calculeMinY(ArrayList<IPoint3d> pointList) {
		double minY = pointList.get(0).getY();
		for (int i = 0; i < pointList.size(); i++) {

			if (pointList.get(i).getY() <= minY) {

				minY = pointList.get(i).getY();

			}// end of if
		}// end of for
		System.out.println("minY:" + minY);
		return minY;
	}// end of cauculeMinY

	public synchronized Rectangle2D.Double findMinMax() {

		return null;
	}

	/** {@inheritDoc} */
	@Override
	public Object get(Point2D arg0) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public ArrayList<Object> getSelection() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public boolean isSelected() {
		// TODO Auto-generated method stub
		return false;
	}

	/** {@inheritDoc} */
	@Override
	public Point pick(Point arg0) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public void remove(Object arg0) {
		// TODO Auto-generated method stub

	}

	/** {@inheritDoc} */
	@Override
	public void removeAll() {
		// TODO Auto-generated method stub

	}

	/** {@inheritDoc} */
	@Override
	public List<Object> removeSelection() {
		// TODO Auto-generated method stub
		return null;
	}

	public void select(Point2D p) {

	}

	/** {@inheritDoc} */
	@Override
	public void selectAll() {
		// TODO Auto-generated method stub

	}

	/** {@inheritDoc} */
	@Override
	public void unSelectAll() {
		// TODO Auto-generated method stub

	}

	/** {@inheritDoc} */
	@Override
	public void setView(IViewJOGL view) {
		this.view = (PostpJOGLView) view;
	}

	/** {@inheritDoc} */
	@Override
	public void select(Point p) {
		// TODO Auto-generated method stub

	}

	/**
	 * The method set the half-edge models of this controller.
	 * @param heModelList The list of the models.
	 */
	public synchronized void setModel(ArrayList<HalfEdgeDataStructure> heModelList) {
		if (heModelList.size() == 2) {
			this.modelFemMesh = heModelList.get(0);
			this.modelDegenerationMesh = heModelList.get(1);
			this.gaussVertex = modelDegenerationMesh.getVerticesList();
			this.edges = modelFemMesh.getEdgesList();
			this.vertices = modelFemMesh.getVerticesList();
			this.faces = modelFemMesh.getFacesList();
			this.barycenter = ComputationalGeometry.barycentre(this.vertices);
		} else {
			this.modelFemMesh = heModelList.get(0);
			this.modelDegenerationMesh = heModelList.get(0);
			this.gaussVertex = modelDegenerationMesh.getVerticesList();
			this.edges = modelFemMesh.getEdgesList();
			this.vertices = modelFemMesh.getVerticesList();
			this.faces = modelFemMesh.getFacesList();
			this.barycenter = ComputationalGeometry.barycentre(this.vertices);
		}
	}

	/**
	 * @return the intFrame
	 */
	public InternalInterfacePostpJOGL getIntFrame() {
		return intFrame;
	}

	/**
	 * @param intFrame the intFrame to set
	 */
	public void setIntFrame(InternalInterfacePostpJOGL intFrame) {
		this.intFrame = intFrame;
	}

	/**
	 * @return the faces
	 */
	public LinkedList<Face> getFaces() {
		return faces;
	}

	/**
	 * @param faces the faces to set
	 */
	public void setFaces(LinkedList<Face> faces) {
		this.faces = faces;
	}

	/**
	 * @return the edges
	 */
	public LinkedList<Edge> getEdges() {
		return edges;
	}

	/**
	 * @param edges the edges to set
	 */
	public void setEdges(LinkedList<Edge> edges) {
		this.edges = edges;
	}

	/**
	 * @return the vertices
	 */
	public LinkedList<Vertex> getVertices() {
		return vertices;
	}

	/**
	 * @param vertices the vertices to set
	 */
	public void setVertices(LinkedList<Vertex> vertices) {
		this.vertices = vertices;
	}

	/**
	 * @return the gaussVertex
	 */
	public LinkedList<Vertex> getGaussVertex() {
		return gaussVertex;
	}

	/**
	 * @param gaussVertex the gaussVertex to set
	 */
	public void setGaussVertex(LinkedList<Vertex> gaussVertex) {
		this.gaussVertex = gaussVertex;
	}

	/**
	 * @return the barycenter
	 */
	public Vertex getBarycenter() {
		return barycenter;
	}

	/**
	 * @param barycenter the barycenter to set
	 */
	public void setBarycenter(Vertex barycenter) {
		this.barycenter = barycenter;
	}

	/** {@inheritDoc} */
	@Override
	public void clearComposers() {
		this.getComposers().clear();
	}

	/** {@inheritDoc} */
	@Override
	public void addComposer(Composable c) {
		this.getComposers().add(c);
	}

	/** {@inheritDoc} */
	@Override
	public void removeComposer(String label) {
		Iterator<Composable> it = this.getComposers().iterator();
		while (it.hasNext()) {
			Composable c = it.next();
			if (c.getLabel().trim().equals(label)) {
				this.getComposers().remove(c);
				break;
			}
		}
	}

	/**
	 * The method return the getModelFemMesh.
	 * @return the modelFemMesh
	 */
	public HalfEdgeDataStructure getModelFemMesh() {
		return modelFemMesh;
	}

	/**
	 * The method sets the HalfEdgeDataStructure.
	 * @param modelFemMesh the modelFemMesh to set
	 */
	public void setModelFemMesh(HalfEdgeDataStructure modelFemMesh) {
		this.modelFemMesh = modelFemMesh;
	}

	/**
	 * The method return the getModelDegenerationMesh.
	 * @return the modelDegenerationMesh
	 */
	public HalfEdgeDataStructure getModelDegenerationMesh() {
		return modelDegenerationMesh;
	}

	/**
	 * The method sets the HalfEdgeDataStructure.
	 * @param modelDegenerationMesh the modelDegenerationMesh to set
	 */
	public void setModelDegenerationMesh(HalfEdgeDataStructure modelDegenerationMesh) {
		this.modelDegenerationMesh = modelDegenerationMesh;
	}

	/**
	 * The method return the getKey.
	 * @return the key
	 */
	public String getKey() {
		return key;
	}

	/**
	 * The method sets the String.
	 * @param key the key to set
	 */
	public void setKey(String key) {
		this.key = key;
	}

	/**
	 * The method return the getResLimits.
	 * @return the resLimits
	 */
	public LinkedList<Double> getResLimits() {
		return resLimits;
	}

	/**
	 * The method sets the LinkedList.
	 * @param resLimits the resLimits to set
	 */
	public void setResLimits(LinkedList<Double> resLimits) {
		this.resLimits = resLimits;
	}

	/**
	 * @return the visibleVerticesList
	 */
	public ArrayList<Vertex> getVisibleVerticesList() {
		return visibleVerticesList;
	}

	/**
	 * @param visibleVerticesList the visibleVerticesList to set
	 */
	public void setVisibleVerticesList(ArrayList<Vertex> visibleVerticesList) {
		this.visibleVerticesList = visibleVerticesList;
	}

	/**
	 * @return the visibleFacesList
	 */
	public ArrayList<Face> getVisibleFacesList() {
		return visibleFacesList;
	}

	/**
	 * @param visibleFacesList the visibleFacesList to set
	 */
	public void setVisibleFacesList(ArrayList<Face> visibleFacesList) {
		this.visibleFacesList = visibleFacesList;
	}

	/**
	 * @return the visibleEdgesList
	 */
	public ArrayList<Edge> getVisibleEdgesList() {
		return visibleEdgesList;
	}

	/**
	 * @param visibleEdgesList the visibleEdgesList to set
	 */
	public void setVisibleEdgesList(ArrayList<Edge> visibleEdgesList) {
		this.visibleEdgesList = visibleEdgesList;
	}

}
