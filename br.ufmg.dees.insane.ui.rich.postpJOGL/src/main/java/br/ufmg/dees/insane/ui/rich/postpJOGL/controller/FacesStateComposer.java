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

import java.awt.Color;
import java.awt.Point;
import java.util.ArrayList;
import java.util.LinkedList;

import javax.media.opengl.GL;
import javax.media.opengl.GLAutoDrawable;
import javax.media.opengl.glu.GLU;
import javax.media.opengl.glu.GLUtessellator;
import javax.media.opengl.glu.GLUtessellatorCallback;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.jogl.IViewJOGL;
import br.ufmg.dees.insane.commons.visualizable.FaceStateVisualizable;
import br.ufmg.dees.insane.commons.visualizable.FaceVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.drawJOGL.Draw;
import br.ufmg.dees.insane.drawJOGL.FaceDraw;
import br.ufmg.dees.insane.drawJOGL.LineDraw;
import br.ufmg.dees.insane.geometry.computationalGeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.postpJOGL.view.MeshVisualizable;
import br.ufmg.dees.insane.ui.rich.postpJOGL.view.PostpJOGLView;
import br.ufmg.dees.insane.ui.rich.postpJOGL.view.PostpViewStateJOGL;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

import com.sun.opengl.util.GLUT;

/**
 * The class compose the faces state.
 * @author Samuel Silva Penna
 * @since September 2007
 */
public class FacesStateComposer implements Composable {

	private IViewJOGL view;
	private ArrayList<Draw> faceOnMeshStateDraw = new ArrayList<Draw>();
	private ArrayList<Draw> faceOnMeshStateDraw2 = new ArrayList<Draw>();
	private HalfEdgeDataStructure modelFemMesh;
	private LinkedList<Face> faces;
	private FaceStateVisualizable faceStateVisualizable;
	private FaceVisualizable faceVisualizable;
	private MeshVisualizable meshVisualizable;
	private int startList;
	private GLU glu;
	private GLUT glut = new GLUT();
	public static final String FACES_STATE_COMPOSER = "FACES_STATE_COMPOSER";

	/**
	 * The Constructor method for this class.
	 */
	public FacesStateComposer() {

	}

	/**
	 * The Constructor method for this class.
	 * @param view The view.
	 * @param model The model.
	 */
	public FacesStateComposer(PostpJOGLView view, HalfEdgeDataStructure model) {
		this.view = (PostpJOGLView) view;
		this.modelFemMesh = model;
		this.faceStateVisualizable = ((PostpViewStateJOGL) view.getViewStateJOGL()).getFaceStateVisualizable();
		this.faceVisualizable = ((PostpViewStateJOGL) view.getViewStateJOGL()).getFaceVisualizable();
		this.meshVisualizable = ((PostpViewStateJOGL) view.getViewStateJOGL()).getMeshVisualizable();
		this.faces = model.getFaces();
	}

	/** {@inheritDoc} */
	public synchronized void compose() {
		if (meshVisualizable.isMeshStateOnOff() && !this.view.getViewStateJOGL().isInAction()) {
			if (((PostpJOGLController) ((IViewJOGL) view).getControllerJOGL()).getVisibleFacesList().size() == 0) {
				facesCompose();
			} else {
				facesComposeSelection();
			}
		}
	}

	/**
	 * The method compose the faces.
	 */
	private synchronized void facesCompose() {
		String keyX = meshVisualizable.getXKey();
		String keyY = meshVisualizable.getYKey();
		String keyZ = meshVisualizable.getZKey();
		this.faceOnMeshStateDraw = new ArrayList<Draw>();
		this.faceOnMeshStateDraw2 = new ArrayList<Draw>();

		for (int k = 0; k < faces.size(); k++) {
			Face face = faces.get(k);
			
			boolean isLine = false;
			String aux = (String) face.getPlanarSubdivision().getValue("AnalysisModel");
			if (aux.trim().equals("TimoshenkoSpaceFrame")) {
				isLine = true;
			} else if (aux.trim().equals("EulerSpaceFrame")) {
				isLine = true;
			} else if (aux.trim().equals("LineStretch")) {
				isLine = true;
			} else if (aux.trim().equals("PlaneTruss")) {
				isLine = true;
			} else if (aux.trim().equals("Beam")) {
				isLine = true;
			} else if (aux.trim().equals("Grid")) {
				isLine = true;
			} else if (aux.trim().equals("PlaneFrame")) {
				isLine = true;
			} else if (aux.trim().equals("SpaceTruss")) {
				isLine = true;
			} else if (aux.trim().equals("SpaceFrame")) {
				isLine = true;
			} else if (aux.trim().equals("Line_1D")) {
				isLine = true;
			} else if (aux.trim().equals("Line_2D")) {
				isLine = true;
			} else if (aux.trim().equals("Line_3D")) {
				isLine = true;
			} else if (aux.trim().equals("HeatTransfer_1D")) {
				isLine = true;
			}

			LinkedList<Vertex> verticesList = this.modelFemMesh.getVerticesFace(face);
			LinkedList<Vertex> deformedFacePoints = new LinkedList<Vertex>();
			for (int j = 0; j < verticesList.size(); j++) {
				Vertex v = verticesList.get(j);

				double valueX = 0.0;
				double valueY = 0.0;
				double valueZ = 0.0;

				if (v.getValues().containsKey(keyX)) {
					valueX = (Double) v.getValue(keyX);
				}
				if (v.getValues().containsKey(keyY)) {
					valueY = (Double) v.getValue(keyY);
				}
				if (v.getValues().containsKey(keyZ)) {
					valueZ = (Double) v.getValue(keyZ);
				}

				double x = v.getCoords().getX() + valueX * meshVisualizable.getXScale();
				double y = v.getCoords().getY() + valueY * meshVisualizable.getYScale();
				double z = v.getCoords().getZ() + valueZ * meshVisualizable.getZScale();

				deformedFacePoints.add(new Vertex(v.getId(), new IPoint3d(x, y, z)));
			}
			
			if (!faceVisualizable.getInvisibleList().contains(face)) {
				if (!isLine) {
					if (verticesList.size() > 1) {
						Vertex v1 = deformedFacePoints.get(0);
						Vertex v2 = deformedFacePoints.get(1);
						Vertex v3 = deformedFacePoints.get(deformedFacePoints.size() - 1);
						double[] normal = ComputationalGeometry.crossProductSpaceNormalized(v3, v1, v2);
						FaceDraw draw = new FaceDraw(verticesList, this.view, face);
						draw.setNormal(normal);
						this.faceOnMeshStateDraw.add(draw);
					}
				} else {
					LineDraw line = new LineDraw(deformedFacePoints.get(0).getCoords(), deformedFacePoints.get(1).getCoords());
					line.setColor(new Color(0, 0, 255));
					this.faceOnMeshStateDraw2.add(line);
				}

			}

		}
	}


	/**
	 * Compose the faces.
	 */
	private synchronized void facesComposeSelection() {
		String keyX = meshVisualizable.getXKey();
		String keyY = meshVisualizable.getYKey();
		String keyZ = meshVisualizable.getZKey();
		this.faceOnMeshStateDraw = new ArrayList<Draw>();
		this.faceOnMeshStateDraw2 = new ArrayList<Draw>();

		for (int k = 0; k < faces.size(); k++) {
			Face face = faces.get(k);
			
			boolean isLine = false;
			String aux = (String) face.getPlanarSubdivision().getValue("AnalysisModel");
			if (aux.trim().equals("TimoshenkoSpaceFrame")) {
				isLine = true;
			} else if (aux.trim().equals("EulerSpaceFrame")) {
				isLine = true;
			} else if (aux.trim().equals("LineStretch")) {
				isLine = true;
			} else if (aux.trim().equals("PlaneTruss")) {
				isLine = true;
			} else if (aux.trim().equals("Beam")) {
				isLine = true;
			} else if (aux.trim().equals("Grid")) {
				isLine = true;
			} else if (aux.trim().equals("PlaneFrame")) {
				isLine = true;
			} else if (aux.trim().equals("SpaceTruss")) {
				isLine = true;
			} else if (aux.trim().equals("SpaceFrame")) {
				isLine = true;
			} else if (aux.trim().equals("Line_1D")) {
				isLine = true;
			} else if (aux.trim().equals("Line_2D")) {
				isLine = true;
			} else if (aux.trim().equals("Line_3D")) {
				isLine = true;
			} else if (aux.trim().equals("HeatTransfer_1D")) {
				isLine = true;
			}

			LinkedList<Vertex> verticesList = this.modelFemMesh.getVerticesFace(face);
			LinkedList<Vertex> deformedFacePoints = new LinkedList<Vertex>();
			for (int j = 0; j < verticesList.size(); j++) {
				Vertex v = verticesList.get(j);

				double valueX = 0.0;
				double valueY = 0.0;
				double valueZ = 0.0;

				if (v.getValues().containsKey(keyX)) {
					valueX = (Double) v.getValue(keyX);
				}
				if (v.getValues().containsKey(keyY)) {
					valueY = (Double) v.getValue(keyY);
				}
				if (v.getValues().containsKey(keyZ)) {
					valueZ = (Double) v.getValue(keyZ);
				}

				double x = v.getCoords().getX() + valueX * meshVisualizable.getXScale();
				double y = v.getCoords().getY() + valueY * meshVisualizable.getYScale();
				double z = v.getCoords().getZ() + valueZ * meshVisualizable.getZScale();

				deformedFacePoints.add(new Vertex(v.getId(), new IPoint3d(x, y, z)));
			}
			
			if (!faceVisualizable.getInvisibleList().contains(face)) {
				if (!isLine) {
					if (verticesList.size() > 1) {
						Vertex v1 = deformedFacePoints.get(0);
						Vertex v2 = deformedFacePoints.get(1);
						Vertex v3 = deformedFacePoints.get(deformedFacePoints.size() - 1);
						double[] normal = ComputationalGeometry.crossProductSpaceNormalized(v3, v1, v2);
						FaceDraw draw = new FaceDraw(verticesList, this.view, face);
						draw.setNormal(normal);
						this.faceOnMeshStateDraw.add(draw);
					}
				} else {
					LineDraw line = new LineDraw(deformedFacePoints.get(0).getCoords(), deformedFacePoints.get(1).getCoords());
					line.setColor(new Color(0, 0, 255));
					this.faceOnMeshStateDraw2.add(line);
				}

			}

		}
	}

	/** {@inheritDoc} */
	public void display(GLAutoDrawable dr) {
		if (faceStateVisualizable.isOn() && !(this.view.getViewStateJOGL().isInAction())) {
			facesDraw(dr);
		}
	}

	/**
	 * The method draws the faces.
	 * @param dr the jogl drawable.
	 */
	private synchronized void facesDraw(GLAutoDrawable dr) {
		GL gl = dr.getGL();

		LinkedList<Face> faces = this.modelFemMesh.getFacesList();
		for (int k = 0; k < this.faceOnMeshStateDraw.size(); k++) {
			FaceDraw face = ((FaceDraw) this.faceOnMeshStateDraw.get(k));

			// if (selectedFaces.contains(face.getRepresents())) {
			// face.setColor(this.view.getViewStateJOGL().getSelectionVisualizable().getFaceSelectedColor());
			// } else {
			face.setColor(faceStateVisualizable.getColor());
			// }

			gl.glPolygonMode(GL.GL_FRONT_AND_BACK, GL.GL_FILL);
			gl.glEnable(GL.GL_POLYGON_OFFSET_FILL);
			gl.glPolygonOffset(0.5f, 0.5f);
			face.setIntensity(faceStateVisualizable.getIntensity());
			face.setBlend(faceStateVisualizable.isBlend());
			face.draw(gl);
			gl.glDisable(GL.GL_POLYGON_OFFSET_FILL);
		}

		// drawing the faces labels
		if (this.faceVisualizable.isLabelOn()) {
			for (int k = 0; k < faces.size(); k++) {
				if (faceVisualizable.isLabelOn()) {
					Face face = faces.get(k);
					double[] center = center(face);
					gl.glRasterPos3f((float) center[0], (float) center[1], (float) center[2]);
					glut.glutBitmapString(GLUT.BITMAP_HELVETICA_10, face.getId());
				}
			}
		}
	}

	/** {@inheritDoc} */
	public void facesDrawT(GLAutoDrawable drawable) {
		GL gl = drawable.getGL();
		float[] colorsB = new float[3];

		glu = new GLU();
		TessellCallBack tessCallback = new TessellCallBack(gl, glu);
		gl.glClearColor(0.0f, 0.0f, 0.0f, 0.0f);
		startList = gl.glGenLists(faceOnMeshStateDraw.size());
		GLUtessellator tobj;

		for (int i = 0; i < faceOnMeshStateDraw.size(); i++) {
			tobj = glu.gluNewTess();
			FaceDraw fD = (FaceDraw) faceOnMeshStateDraw.get(i);
			// Face f = (Face) fD.getRepresents();
			fD.setColor(faceStateVisualizable.getColor());

			LinkedList<Vertex> faceVList = fD.getVerticesList();
			LinkedList<double[]> coordsList = new LinkedList<double[]>();
			for (int j = 0; j < faceVList.size(); j++) {

				double[] temp = new double[3];
				temp[0] = faceVList.get(j).getCoords().getCoords()[0];
				temp[1] = faceVList.get(j).getCoords().getCoords()[1];
				temp[2] = faceVList.get(j).getCoords().getCoords()[2];

				coordsList.add(temp);
			}

			glu.gluTessCallback(tobj, GLU.GLU_TESS_VERTEX, tessCallback); // glVertex3dv);
			glu.gluTessCallback(tobj, GLU.GLU_TESS_BEGIN, tessCallback); // beginCallback);
			glu.gluTessCallback(tobj, GLU.GLU_TESS_END, tessCallback); // endCallback);
			glu.gluTessCallback(tobj, GLU.GLU_TESS_ERROR, tessCallback); // errorCallback);
			// glu.gluTessCallback(tobj, GLU.GLU_TESS_COMBINE, tessCallback); // combineCallback);

			glu.gluTessProperty(tobj, GLU.GLU_TESS_WINDING_RULE, GLU.GLU_TESS_WINDING_ODD);

			gl.glNewList(startList + i, GL.GL_COMPILE);
			// gl.glShadeModel(GL.GL_FLAT);

			// start the face
			glu.gluTessBeginPolygon(tobj, null);

			// draw the outer contour
			glu.gluTessBeginContour(tobj);
			for (int a = 0; a < coordsList.size(); a++) {
				glu.gluTessVertex(tobj, coordsList.get(a), 0, coordsList.get(a));
			}
			glu.gluTessEndContour(tobj);

			// finish the face
			glu.gluTessEndPolygon(tobj);
			gl.glEndList();
			glu.gluDeleteTess(tobj);

			fD.getColor().getRGBColorComponents(colorsB);

			gl.glColor3f(colorsB[0], colorsB[1], colorsB[2]);
			gl.glCallList(startList + i);
			gl.glFlush();

		}
	}

	// /** {@inheritDoc} */
	// public void display(GLAutoDrawable dr) {
	// GL gl = dr.getGL();
	// if (faceStateVisualizable.isOn() && meshVisualizable.isMeshStateOnOff() &&
	// !this.view.getViewState().isInAction()) {
	// LinkedList<Face> faces = this.modelFemMesh.getFacesList();
	// // Drawing the faces state
	// if (meshVisualizable.isMeshStateOnOff()) {
	// for (int k = 0; k < this.faceOnMeshStateDraw.size(); k++) {
	// FaceDraw face = ((FaceDraw) this.faceOnMeshStateDraw.get(k));
	// face.setColor(faceStateVisualizable.getColor());
	// face.setBasePoint(this.view.getViewStateJOGL().getBasePoint());
	// gl.glPolygonMode(GL.GL_FRONT_AND_BACK, GL.GL_FILL);
	// gl.glEnable(GL.GL_POLYGON_OFFSET_FILL);
	// gl.glPolygonOffset(0.75f, 0.75f);
	// face.draw(gl);
	// gl.glDisable(GL.GL_POLYGON_OFFSET_FILL);
	// }
	//
	// // drawing the faces labels
	// if (this.faceStateVisualizable.isLabelOn()) {
	// for (int k = 0; k < faces.size(); k++) {
	// if (faceStateVisualizable.isLabelOn()) {
	// Face face = faces.get(k);
	// double[] center = center(face);
	// gl.glRasterPos3f((float) center[0], (float) center[1], (float) center[2]);
	// glut.glutBitmapString(GLUT.BITMAP_HELVETICA_10, face.getId());
	// }
	// }
	// }
	// }
	// }
	// }

	/**
	 * The method return the center's coordinates of the face passed as parameter.
	 * @param f the face.
	 * @return the coordinates.
	 */
	public double[] center(Face f) {
		LinkedList<Vertex> verticesList = new LinkedList<Vertex>();
		verticesList = this.modelFemMesh.getVerticesFace(f);
		double x = 0;
		double y = 0;
		for (int i = 0; i < verticesList.size(); i++) {
			IMatrix m = new IMatrix(4, 4);
			m = this.view.getViewStateJOGL().getGeoTransform().getMatrix();
			IMatrix pt = new IMatrix(1, 4);
			pt.setElement(0, 0, (verticesList.get(i)).getCoords().getX());
			pt.setElement(0, 1, (verticesList.get(i)).getCoords().getY());
			pt.setElement(0, 2, (verticesList.get(i)).getCoords().getZ());
			pt.setElement(0, 3, 1);
			pt.mul(m);
			x += pt.getElement(0, 0);
			y += pt.getElement(0, 1);
		}
		double[] d = new double[2];
		d[0] = x / verticesList.size();
		d[1] = y / verticesList.size();
		return d;
	}

	/** {@inheritDoc} */
	public void select(Point p) {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc} */
	public void selectAll() {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc} */
	public String getLabel() {
		return FacesStateComposer.FACES_STATE_COMPOSER;
	}

	/** {@inheritDoc} */
	public boolean contains(IPoint3d arg0) {
		// TODO Auto-generated method stub
		return false;
	}

	/** {@inheritDoc} */
	public void deSelectAll() {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc} */
	public Visualizable getVisualizable() {
		return faceStateVisualizable;
	}

	/** {@inheritDoc} */
	public void setVisualizable(Visualizable visualizable) {
		this.faceStateVisualizable = (FaceStateVisualizable) visualizable;
	}

	/** {@inheritDoc} */
	public boolean isOn() {
		// TODO Auto-generated method stub
		return faceStateVisualizable.isOn();
	}

	/** {@inheritDoc} */
	public void setIsOn(boolean isOn) {
		faceStateVisualizable.setIsOn(isOn);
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

	/**
	 * Tessellator callback implemenation with all the callback routines. You could use
	 * GLUtesselatorCallBackAdapter instead. But
	 */
	class TessellCallBack implements GLUtessellatorCallback {
		private GL gl;

		// private GLU glu;

		/**
		 * 
		 * @param gl gl
		 * @param glu glu
		 */
		public TessellCallBack(GL gl, GLU glu) {
			this.gl = gl;
			// this.glu = glu;
		}

		/**
		 * 
		 * @param type type
		 */
		public void begin(int type) {
			gl.glBegin(type);
		}

		/**
		 * 
		 */
		public void end() {
			gl.glEnd();
		}

		/**
		 * 
		 * @param vertexData vertexData
		 */
		public void vertex(Object vertexData) {
			double[] pointer;
			if (vertexData instanceof double[]) {
				pointer = (double[]) vertexData;
				if (pointer.length == 6) {
					gl.glColor3dv(pointer, 3);
				}
				gl.glVertex3dv(pointer, 0);

			}
		}

		/**
		 * 
		 * @param vertexData vertexData
		 * @param polygonData polygonData
		 */
		public void vertexData(Object vertexData, Object polygonData) {

		}

		/**
		 * CombineCallback is used to create a new vertex when edges intersect. coordinate location
		 * is trivial to calculate, but weight[4] may be used to average color, normal, or texture
		 * coordinate data. In this program, color is weighted.
		 * @param coords coords
		 * @param data Object[] data
		 * @param weight weight
		 * @param outData Object[] outData
		 */
		public void combine(double[] coords, Object[] data, float[] weight, Object[] outData) {
			double[] vertex = new double[6];

			vertex[0] = coords[0];
			vertex[1] = coords[1];
			vertex[2] = coords[2];

			for (int i = 3; i < 6; i++) {
				vertex[i] = weight[0] * ((double[]) data[0])[i] + weight[1] * ((double[]) data[1])[i] + weight[2] * ((double[]) data[2])[i] + weight[3] * ((double[]) data[3])[i];
			}
			outData[0] = vertex;

		}

		/**
		 * @param coords coords
		 * @param data Object[] data
		 * @param weight weight
		 * @param outData Object[] outData
		 * @param polygonData the polygonData
		 */
		public void combineData(double[] coords, Object[] data, float[] weight, Object[] outData, Object polygonData) {

		}

		/**
		 * @param errnum the number of the error
		 */
		public void error(int errnum) {
			// String estring;
			//
			// estring = glu.gluErrorString(errnum);
			// System.err.println("Tessellation Error: " + estring);
			// System.exit(0);
		}

		/**
		 * @param type type
		 * @param polygonData polygonData
		 */
		public void beginData(int type, Object polygonData) {

		}

		/**
		 * @param polygonData polygonData
		 */
		public void endData(Object polygonData) {
		}

		/**
		 * @param boundaryEdge the boundary edge
		 */
		public void edgeFlag(boolean boundaryEdge) {
		}

		/**
		 * @param boundaryEdge the boundary edge
		 * @param polygonData polygonData
		 */
		public void edgeFlagData(boolean boundaryEdge, Object polygonData) {
		}

		/**
		 * @param errnum the number of the error
		 * @param polygonData polygonData
		 */
		public void errorData(int errnum, Object polygonData) {
		}
	} // tessellCallBack

}
