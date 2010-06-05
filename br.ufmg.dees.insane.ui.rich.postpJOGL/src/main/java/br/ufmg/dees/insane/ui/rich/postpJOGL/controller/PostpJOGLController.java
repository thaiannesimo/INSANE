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
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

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

	private RestraintsComposer restraintsComposer;
	private RestraintsStateComposer restraintsStateComposer;
	private FacesComposer facesComposer;
	private FacesStateComposer facesStateComposer;
	private ContoursNodalResultsComposer contoursNodalResultsComposer;
	private ContoursElementResultsComposer contoursElementResultsComposer;
	private DiagramsComposer diagramsComposer;
	private NodalLoadsComposer nodalLoadsComposer;
	private EdgesComposer edgesComposer;
	private EdgesStateComposer edgesStateComposer;
	private VerticesComposer verticesComposer;
	// private VerticesStateComposer verticesStateComposer;
	private DegenerationComposer degenerationComposer;
	// private ModalAnalysisComposer modalAnalysisComposer;
	// private ElementValuesComposer elementValuesComposer;
	// private MeshTriangleComposer meshTriangleComposer;
	private ScaleColorsComposer scaleColorsComposer;

	private ArrayList<Vertex> visibleVerticesList = new ArrayList<Vertex>();
	private ArrayList<Face> visibleFacesList = new ArrayList<Face>();
	private ArrayList<Edge> visibleEdgesList = new ArrayList<Edge>();

	private String key = "";
	private String keyDiagram = "";
	private LinkedList<Double> resLimits = new LinkedList<Double>();

	private InternalInterfacePostpJOGL intFrame;

	private NumberFormat numberFormat;

	/**
	 * The Default Constructor.
	 */
	public PostpJOGLController() {
		setUpFormat();
	}

	/**
	 * The constructor of this class.
	 * @param vs The view of this class.
	 */
	public PostpJOGLController(PostpJOGLView vs) {
		this.view = vs;
		setUpFormat();

	}

	/** {@inheritDoc} */
	@Override
	public synchronized void init() {
		this.clearComposers();

		restraintsComposer = new RestraintsComposer(this.view, this.vertices);
		this.addComposer(restraintsComposer);

		restraintsStateComposer = new RestraintsStateComposer(this.view, this.vertices);
		this.addComposer(restraintsStateComposer);

		facesComposer = new FacesComposer(this.view, this.modelFemMesh);
		this.addComposer(facesComposer);

		contoursNodalResultsComposer = new ContoursNodalResultsComposer(this.view, this.modelFemMesh);
		this.addComposer(contoursNodalResultsComposer);

		contoursElementResultsComposer = new ContoursElementResultsComposer(this.view, this.modelFemMesh, this.modelDegenerationMesh);
		this.addComposer(contoursElementResultsComposer);

		diagramsComposer = new DiagramsComposer(this.view, this.modelFemMesh);
		this.addComposer(diagramsComposer);

		edgesComposer = new EdgesComposer(this.view, this.edges);
		this.addComposer(edgesComposer);

		verticesComposer = new VerticesComposer(this.view, this.vertices);
		this.addComposer(verticesComposer);

		// modalAnalysisComposer = new ModalAnalysisComposer(this.view,
		// this.modelFemMesh);
		// modalAnalysisComposer.reset();
		// this.addComposer(modalAnalysisComposer);

		degenerationComposer = new DegenerationComposer(this.view, this.gaussVertex);
		this.addComposer(degenerationComposer);

		nodalLoadsComposer = new NodalLoadsComposer(this.view, this.vertices);
		this.addComposer(nodalLoadsComposer);

		// elementValuesComposer = new ElementValuesComposer(this.view,
		// this.modelFemMesh);
		// this.addComposer(elementValuesComposer);

		edgesStateComposer = new EdgesStateComposer(this.view, this.edges);
		this.addComposer(edgesStateComposer);

		// verticesStateComposer = new VerticesStateComposer(this.view,
		// this.vertices);
		// this.addComposer(verticesStateComposer);

		facesStateComposer = new FacesStateComposer(this.view, this.modelFemMesh);
		this.addComposer(facesStateComposer);

		// meshTriangleComposer = new MeshTriangleComposer(this.view,
		// this.modelFemMesh,
		// this.modelDegenerationMesh);
		// meshTriangleComposer.getVisualizable().setIsOn(false);
		// this.addComposer(meshTriangleComposer);

		scaleColorsComposer = new ScaleColorsComposer(this.view, this.modelFemMesh);
		this.addComposer(scaleColorsComposer);
	}

	/** {@inheritDoc} */
	@Override
	public IViewJOGL getView() {
		return this.view;
	}

	/** {@inheritDoc} */
	@Override
	public void add(Object arg0) {
		// TODO Auto-generated method stub

	}

	/**
	 * Set up the format.
	 */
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
		//axisDrawGlobal(drawable);
		Iterator<Composable> it = this.getComposers().iterator();
		while (it.hasNext()) {
			Composable composable = it.next();
			if (composable.getVisualizable().isOn()) {
				composable.display(drawable);
			}
		}
		
//		GL gl = drawable.getGL();
//		gl.glPolygonMode(GL.GL_BACK_LEFT, GL.GL_FILL);
//		gl.glBegin(GL.GL_POLYGON);
//
//		float[] colors = new float[3];
//		Color.white.getRGBColorComponents(colors);
//		gl.glColor4f(colors[0], colors[1], colors[2], 0.4f);
//		gl.glVertex3d(0,0,0);
//		gl.glVertex3d(10,0,0);
//		
//		gl.glVertex3d(5,5,0);
//		gl.glVertex3d(5,-10,0);
//		gl.glVertex3d(0,0,0);
//		gl.glEnd();
		
	}

	/** {@inheritDoc} */
	@Override
	public void fit() {
		Rectangle2D.Double limits = findMinMax();

		double maxX = limits.width;
		double minX = limits.x;
		double maxY = limits.height;
		double minY = limits.y;

		// sets the appropriate scale
		double limX = 1.05 * Math.abs(maxX - minX);
		double limY = 1.05 * Math.abs(maxY - minY);
		double limZ = 50 * limX;
		double oX = 0.0;
		double oY = 0.0;
		double oZ = 0.0;

		this.view.getViewStateJOGL().setLimits(oX, oY, oZ, limX, limY, limZ);
		((IViewJOGL) this.view).getDrawingAreaJOGL().setLimits(oX, oY, oZ, limX, limY, limZ);
		this.view.getViewStateJOGL().setLimitsHasChanged(true);

	}

	/** {@inheritDoc} */
	@Override
	public synchronized Rectangle2D.Double findMinMax() {
		IMatrix pt = new IMatrix(1, 4);

		double xMin = ((this.vertices.get(0)).getCoords()).getX();
		double yMin = ((this.vertices.get(0)).getCoords()).getY();
		double xMax = ((this.vertices.get(0)).getCoords()).getX();
		double yMax = ((this.vertices.get(0)).getCoords()).getY();

		for (int i = 0; i < this.vertices.size(); i++) {
			pt.setElement(0, 0, ((this.vertices.get(i)).getCoords()).getX());
			pt.setElement(0, 1, ((this.vertices.get(i)).getCoords()).getY());
			pt.setElement(0, 2, ((this.vertices.get(i)).getCoords()).getZ());
			pt.setElement(0, 3, 1);

			if (pt.getElement(0, 0) <= xMin) {
				xMin = pt.getElement(0, 0);
			}
			if (pt.getElement(0, 1) <= yMin) {
				yMin = pt.getElement(0, 1);
			}
			if (pt.getElement(0, 0) >= xMax) {
				xMax = pt.getElement(0, 0);
			}
			if (pt.getElement(0, 1) >= yMax) {
				yMax = pt.getElement(0, 1);
			}
		}
		yMin -= 0.000005;
		yMax += 0.000005;
		xMin -= 0.000005;
		xMax += 0.000005;

		Rectangle2D.Double limits = new Rectangle2D.Double(xMin, yMin, xMax, yMax);
		return limits;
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
		return super.getSelection();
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

	/**
	 * Select the object with the specified point.
	 * @param p the specified point.
	 */
	public void select(Point2D p) {

	}

	/** {@inheritDoc} */
	@Override
	public void selectAll() {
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
			this.setBarycenter(ComputationalGeometry.barycentre(this.vertices));
		} else {
			this.modelFemMesh = heModelList.get(0);
			this.modelDegenerationMesh = heModelList.get(0);
			this.gaussVertex = modelDegenerationMesh.getVerticesList();
			this.edges = modelFemMesh.getEdgesList();
			this.vertices = modelFemMesh.getVerticesList();
			this.faces = modelFemMesh.getFacesList();
			this.setBarycenter(ComputationalGeometry.barycentre(this.vertices));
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
	 * The method return the getFacesComposer.
	 * @return the facesComposer
	 */
	public FacesComposer getFacesComposer() {
		return facesComposer;
	}

	/**
	 * The method sets the FacesComposer.
	 * @param facesComposer the facesComposer to set
	 */
	public void setFacesComposer(FacesComposer facesComposer) {
		this.facesComposer = facesComposer;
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

	/**
	 * Return the String.
	 * @return the keyDiagram the String.
	 */
	public String getKeyDiagram() {
		return keyDiagram;
	}

	/**
	 * Set the String to keyDiagram.
	 * @param keyDiagram the keyDiagram to set
	 */
	public void setKeyDiagram(String keyDiagram) {
		this.keyDiagram = keyDiagram;
	}

	/** {@inheritDoc} */
	@Override
	public Vertex computeBarycenter() {
		this.setBarycenter(ComputationalGeometry.barycentre(this.vertices));
		return this.getBarycenter();
	}

	/** {@inheritDoc} */
	@Override
	public List<ArrayList<Object>> removeSelection() {
		// TODO Auto-generated method stub
		return null;
	}

//	/**
//	 * @param dr GLAutoDrawable.
//	 */
//	private void axisDrawGlobal(GLAutoDrawable dr) {
//		GL gl = dr.getGL();
//
//		// getting delta value
//		IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
//		Point auxView = this.view.getDrawingAreaJOGL().getViewUnity(aux);
//		Point auxView2 = new Point(auxView.x + 10, auxView.y + 10);
//		IPoint3d aux2 = new IPoint3d(this.view.getDrawingAreaJOGL().getWorldUnity(auxView2));
//		double deltaY = 35.0 * aux2.distance(aux);
//		double deltaX = 1.2 * deltaY / 35.0;
//
//		// getting delta value
//		aux = new IPoint3d(this.view.getDrawingAreaJOGL().getWidth(), 0.0, 0.0);
//		auxView = this.view.getDrawingAreaJOGL().getViewUnity(aux);
//		auxView2 = new Point(0, 0);
//		aux2 = new IPoint3d(this.view.getDrawingAreaJOGL().getWorldUnity(auxView2));
//		double width = aux2.getX();
//
//		// getting delta value
//		aux = new IPoint3d(0.0, this.view.getDrawingAreaJOGL().getHeight(), 0.0);
//		auxView = this.view.getDrawingAreaJOGL().getViewUnity(aux);
//		auxView2 = new Point(0, 0);
//		aux2 = new IPoint3d(this.view.getDrawingAreaJOGL().getWorldUnity(auxView2));
//		double heigth = aux2.getY();
//
//		double delta = 2 * deltaX;
//
//		double positionX = 0.97 * width;
//		double positionY = -0.94 * heigth;
//		double positionZ = this.view.getDrawingAreaJOGL().getLimits()[4];
//
//		GLU glu = new GLU();
//		gl.glEnable(GL.GL_LIGHT0);
//		gl.glEnable(GL.GL_LIGHTING); // Enable Lighting
//		gl.glEnable(GL.GL_COLOR_MATERIAL);
//
//		GLUquadric quadric = glu.gluNewQuadric();
//		glu.gluQuadricTexture(quadric, true);
//
//		gl.glPushMatrix();
//		gl.glLoadIdentity();
//
//		// X AXIS
//		// draw Cone
//		gl.glColor3d(0.0, 0.0, 1.0);
//
//		gl.glPushMatrix();
//		gl.glTranslated(positionX + deltaX, positionY, positionZ);
//		gl.glRotated(90.0, 0.0, 1.0, 0.0);
//		glu.gluCylinder(quadric, 0.1 * delta, 0.0, 0.5 * delta, 12, 3);
//		gl.glPopMatrix();
//
//		// draw Cylinder
//		gl.glPushMatrix();
//		gl.glTranslated(positionX, positionY, positionZ);
//		gl.glRotated(90.0, 0.0, 1.0, 0.0);
//		glu.gluCylinder(quadric, 0.05 * delta, 0.05 * delta, 0.5 * delta, 12, 3);
//		gl.glPopMatrix();
//
//		// Y AXIS
//		// draw Cone
//		gl.glColor3d(1.0, 0.0, 0.0);
//
//		gl.glPushMatrix();
//		gl.glTranslated(positionX, positionY + deltaX, positionZ);
//		gl.glRotated(-90.0, 1.0, 0.0, 0.0);
//		glu.gluCylinder(quadric, 0.1 * delta, 0.0, 0.5 * delta, 12, 3);
//		gl.glPopMatrix();
//
//		// draw Cylinder
//		gl.glPushMatrix();
//		gl.glTranslated(positionX, positionY, positionZ);
//		gl.glRotated(-90.0, 1.0, 0.0, 0.0);
//		glu.gluCylinder(quadric, 0.05 * delta, 0.05 * delta, 0.5 * delta, 12, 3);
//		gl.glPopMatrix();
//
//		// Z AXIS
//		// draw Cone
//		gl.glColor3d(0.0, 1.0, 0.0);
//
//		gl.glPushMatrix();
//		gl.glTranslated(positionX - 0.375 * deltaX, positionY - 0.55 * deltaX, positionZ);
//		gl.glRotated(-45.0, 0.0, 1.0, 0.0);
//		gl.glRotated(45.0, 1.0, 0.0, 0.0);
//		glu.gluCylinder(quadric, 0.1 * delta, 0.0, 0.5 * delta, 12, 3);
//		gl.glPopMatrix();
//
//		// draw Cylinder
//		gl.glPushMatrix();
//		gl.glTranslated(positionX, positionY, positionZ - 1.5 * deltaX);
//		gl.glRotated(-45.0, 0.0, 1.0, 0.0);
//		gl.glRotated(45.0, 1.0, 0.0, 0.0);
//		glu.gluCylinder(quadric, 0.05 * delta, 0.05 * delta, 0.5 * delta, 12, 3);
//		gl.glPopMatrix();
//
//		gl.glPopMatrix();
//		gl.glEnable(GL.GL_DEPTH_TEST);
//
//		gl.glDisable(GL.GL_LIGHT0); // Enable Default Light
//		gl.glDisable(GL.GL_LIGHTING); // Enable Lighting
//
//	}

}
