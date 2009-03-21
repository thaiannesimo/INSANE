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
import java.util.ArrayList;
import java.util.LinkedList;

import javax.media.opengl.GL;
import javax.media.opengl.GLAutoDrawable;

import br.ufmg.dees.insane.commons.visualizable.FaceStateVisualizable;
import br.ufmg.dees.insane.commons.visualizable.FaceVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.drawJOGL.Draw;
import br.ufmg.dees.insane.drawJOGL.FaceDraw;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.Composable;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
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
	private HalfEdgeDataStructure modelFemMesh;
	private FaceStateVisualizable faceStateVisualizable;
	private FaceVisualizable faceVisualizable;
	private MeshVisualizable meshVisualizable;
	private GLUT glut = new GLUT();

	public static final String FACES_COMPOSER = "FACES_COMPOSER";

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
	public FacesStateComposer(IViewJOGL view, HalfEdgeDataStructure model) {
		this.view = (PostpJOGLView) view;
		this.modelFemMesh = model;
		this.faceStateVisualizable = ((PostpViewStateJOGL) view.getViewStateJOGL()).getFaceStateVisualizable();
		this.faceVisualizable = ((PostpViewStateJOGL) view.getViewStateJOGL()).getFaceVisualizable();
		this.meshVisualizable = ((PostpViewStateJOGL) view.getViewStateJOGL()).getMeshVisualizable();
	}

	/** {@inheritDoc} */
	public synchronized void compose() {
		if (meshVisualizable.isMeshStateOnOff() && !this.view.getViewState().isInAction()) {
			if (((PostpJOGLController) ((IViewJOGL) view).getControllerJOGL()).getVisibleFacesList().size() == 0) {
				facesCompose();
			} else {
				facesComposeSelection();
			}
		}
	}

	/**
	 * Compose the faces.
	 */
	private synchronized void facesCompose() {
		String keyX = meshVisualizable.getXKey();
		String keyY = meshVisualizable.getYKey();
		String keyZ = meshVisualizable.getZKey();
		this.faceOnMeshStateDraw = new ArrayList<Draw>();

		LinkedList<Face> faces = this.modelFemMesh.getFacesList();
		for (int k = 0; k < faces.size(); k++) {
			Face face = faces.get(k);
			if (!faceVisualizable.getInvisibleList().contains(face)) {
				LinkedList<Vertex> verticesList = this.modelFemMesh.getVerticesFace(face);
				LinkedList<Vertex> deformedFacePoints = new LinkedList<Vertex>();
				for (int j = 0; j < verticesList.size(); j++) {
					Vertex v = verticesList.get(j);
					if (v.getValue(keyX) == null) {
						v.setValue(keyX, new Double(0));
					}
					if (v.getValue(keyY) == null) {
						v.setValue(keyY, new Double(0));
					}
					if (v.getValue(keyZ) == null) {
						v.setValue(keyZ, new Double(0));
					}

					double x = v.getCoords().getX() + (((Double) v.getValue(keyX)).doubleValue()) * meshVisualizable.getXScale();
					double y = v.getCoords().getY() + (((Double) v.getValue(keyY)).doubleValue()) * meshVisualizable.getYScale();
					double z = v.getCoords().getZ() + (((Double) v.getValue(keyZ)).doubleValue()) * meshVisualizable.getZScale();

					deformedFacePoints.add(new Vertex(v.getId(), new IPoint3d(x, y, z)));
				}
				FaceDraw draw = new FaceDraw(deformedFacePoints, this.view, face);
				this.faceOnMeshStateDraw.add(draw);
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

		LinkedList<Face> faces = this.modelFemMesh.getFacesList();
		for (int k = 0; k < faces.size(); k++) {
			Face face = faces.get(k);
			if (((PostpJOGLController) ((IViewJOGL) view).getControllerJOGL()).getVisibleFacesList().contains(face)) {
				LinkedList<Vertex> verticesList = this.modelFemMesh.getVerticesFace(face);
				LinkedList<Vertex> deformedFacePoints = new LinkedList<Vertex>();
				for (int j = 0; j < verticesList.size(); j++) {
					Vertex v = verticesList.get(j);
					if (v.getValue(keyX) == null) {
						v.setValue(keyX, new Double(0));
					}
					if (v.getValue(keyY) == null) {
						v.setValue(keyY, new Double(0));
					}
					if (v.getValue(keyZ) == null) {
						v.setValue(keyZ, new Double(0));
					}

					double x = v.getCoords().getX() + (((Double) v.getValue(keyX)).doubleValue()) * meshVisualizable.getXScale();
					double y = v.getCoords().getY() + (((Double) v.getValue(keyY)).doubleValue()) * meshVisualizable.getYScale();
					double z = v.getCoords().getZ() + (((Double) v.getValue(keyZ)).doubleValue()) * meshVisualizable.getZScale();

					deformedFacePoints.add(new Vertex(v.getId(), new IPoint3d(x, y, z)));
				}
				FaceDraw draw = new FaceDraw(deformedFacePoints, this.view, face);
				this.faceOnMeshStateDraw.add(draw);
			}
		}
	}

	/** {@inheritDoc} */
	public void display(GLAutoDrawable dr) {
		GL gl = dr.getGL();
		if (faceStateVisualizable.isOn() && meshVisualizable.isMeshStateOnOff() && !this.view.getViewState().isInAction()) {
			LinkedList<Face> faces = this.modelFemMesh.getFacesList();
			// Drawing the faces state
			if (meshVisualizable.isMeshStateOnOff()) {
				for (int k = 0; k < this.faceOnMeshStateDraw.size(); k++) {
					FaceDraw face = ((FaceDraw) this.faceOnMeshStateDraw.get(k));
					face.setColor(faceStateVisualizable.getColor());
					face.setBasePoint(this.view.getViewStateJOGL().getBasePoint());
					gl.glPolygonMode(GL.GL_FRONT_AND_BACK, GL.GL_FILL);
					gl.glEnable(GL.GL_POLYGON_OFFSET_FILL);
					gl.glPolygonOffset(0.75f, 0.75f);
					face.draw(gl);
					gl.glDisable(GL.GL_POLYGON_OFFSET_FILL);
				}

				// drawing the faces labels
				if (this.faceStateVisualizable.isLabelOn()) {
					for (int k = 0; k < faces.size(); k++) {
						if (faceStateVisualizable.isLabelOn()) {
							Face face = faces.get(k);
							double[] center = center(face);
							gl.glRasterPos3f((float) center[0], (float) center[1], (float) center[2]);
							glut.glutBitmapString(GLUT.BITMAP_HELVETICA_10, face.getId());
						}
					}
				}
			}
		}
	}

	/**
	 * The method return the center's coordinates of the face passed as parameter.
	 * @param f the face.
	 * @return the coordinates.
	 */
	private double[] center(Face f) {
		LinkedList<Vertex> verticesList = new LinkedList<Vertex>();
		verticesList = this.modelFemMesh.getVerticesFace(f);
		double x = 0;
		double y = 0;
		double z = 0;
		for (int i = 0; i < verticesList.size(); i++) {
			IMatrix m = new IMatrix(4, 4);
			m = this.view.getViewState().getGeoTransform().getMatrix();
			IMatrix pt = new IMatrix(1, 4);
			pt.setElement(0, 0, (verticesList.get(i)).getCoords().getX());
			pt.setElement(0, 1, (verticesList.get(i)).getCoords().getY());
			pt.setElement(0, 2, (verticesList.get(i)).getCoords().getZ());
			pt.setElement(0, 3, 1);
			pt.mul(m);
			x += pt.getElement(0, 0);
			y += pt.getElement(0, 1);
			z += pt.getElement(0, 2);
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
		return FacesStateComposer.FACES_COMPOSER;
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

}
