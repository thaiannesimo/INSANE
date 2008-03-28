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
package br.ufmg.dees.insane.ui.rich.postp.controller;

import java.awt.Graphics2D;
import java.awt.Point;
import java.util.ArrayList;
import java.util.LinkedList;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.visualizable.FaceStateVisualizable;
import br.ufmg.dees.insane.commons.visualizable.FaceVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.FaceDraw;
import br.ufmg.dees.insane.draw.StringDraw;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.postp.view.MeshVisualizable;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpView;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/**
 * The class compose the faces state.
 * @author Samuel Silva Penna
 * @since September 2007
 */
public class FacesStateComposer implements Composable {

	private IView view;
	private ArrayList<Draw> faceOnMeshStateDraw = new ArrayList<Draw>();
	private HalfEdgeDataStructure modelFemMesh;
	private FaceStateVisualizable faceStateVisualizable;
	private FaceVisualizable faceVisualizable;
	private MeshVisualizable meshVisualizable;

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
	public FacesStateComposer(IView view, HalfEdgeDataStructure model) {
		this.view = view;
		this.modelFemMesh = model;
		this.faceStateVisualizable = ((PostpViewState) view.getViewState()).getFaceStateVisualizable();
		this.faceVisualizable = ((PostpViewState) view.getViewState()).getFaceVisualizable();
		this.meshVisualizable = ((PostpViewState) view.getViewState()).getMeshVisualizable();
	}

	/** {@inheritDoc} */
	@Override
	public synchronized void compose() {
		if (meshVisualizable.isMeshStateOnOff() && !this.view.getViewState().isInAction()) {
			if (((PostpController) view.getController()).getVisibleFacesList().size() == 0) {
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
				ArrayList<IPoint3d> deformedFacePoints = new ArrayList<IPoint3d>();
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

					double x = (v.getCoords().getX() + ((Double) v.getValue(keyX)).doubleValue()) * meshVisualizable.getXScale();
					double y = (v.getCoords().getY() + ((Double) v.getValue(keyY)).doubleValue()) * meshVisualizable.getYScale();
					double z = (v.getCoords().getZ() + ((Double) v.getValue(keyZ)).doubleValue()) * meshVisualizable.getZScale();

					deformedFacePoints.add(new IPoint3d(x, y, z));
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
			if (((PostpController) view.getController()).getVisibleFacesList().contains(face)) {
				LinkedList<Vertex> verticesList = this.modelFemMesh.getVerticesFace(face);
				ArrayList<IPoint3d> deformedFacePoints = new ArrayList<IPoint3d>();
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

					double x = (v.getCoords().getX() + ((Double) v.getValue(keyX)).doubleValue()) * meshVisualizable.getXScale();
					double y = (v.getCoords().getY() + ((Double) v.getValue(keyY)).doubleValue()) * meshVisualizable.getYScale();
					double z = (v.getCoords().getZ() + ((Double) v.getValue(keyZ)).doubleValue()) * meshVisualizable.getZScale();

					deformedFacePoints.add(new IPoint3d(x, y, z));
				}
				FaceDraw draw = new FaceDraw(deformedFacePoints, this.view, face);
				this.faceOnMeshStateDraw.add(draw);
			}
		}

	}

	/** {@inheritDoc} */
	@Override
	public synchronized void draw(Graphics2D g) {
		if (faceStateVisualizable.isOn() && meshVisualizable.isMeshStateOnOff() && !this.view.getViewState().isInAction()) {
			Draw draw;
			LinkedList<Face> faces = this.modelFemMesh.getFacesList();
			// Drawing the faces state
			if (meshVisualizable.isMeshStateOnOff()) {
				for (int k = 0; k < this.faceOnMeshStateDraw.size(); k++) {
					FaceDraw face = ((FaceDraw) this.faceOnMeshStateDraw.get(k));
					face.setFillColor(this.faceStateVisualizable.getColor());
					if (this.faceStateVisualizable.getFillType().equals("NONE")) {
						face.setFillType((byte) 1);
					}
					if (this.faceStateVisualizable.getFillType().equals("Transparent")) {
						face.setFillType((byte) 2);
						face.setIntensity(this.faceStateVisualizable.getIntensity());
					}
					if (this.faceStateVisualizable.getFillType().equals("Opaque")) {
						face.setFillType((byte) 3);
					}

					(face).setFillOn(true);
					face.draw(g);
				}

				// drawing the faces labels
				if (this.faceStateVisualizable.isLabelOn()) {
					for (int k = 0; k < faces.size(); k++) {
						if (faceStateVisualizable.isLabelOn()) {
							Face face = faces.get(k);
							StringDraw label = new StringDraw();
							Point locT = ((PostpView) this.view).getDrawingArea().getViewPoint(center(face)[0], center(face)[1]);
							label.setString(face.getId());
							label.setCentre(locT);
							label.setLocation(locT);
							label.setFontType(faceStateVisualizable.getLabelFontType());
							label.setFontSize(faceStateVisualizable.getLabelSize());
							label.setFontStyle(faceStateVisualizable.getLabelStyle());
							draw = label;
							g.setColor(faceStateVisualizable.getLabelColor());
							draw.draw(g);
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
	@Override
	public void select(Point p) {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc} */
	@Override
	public void selectAll() {
		// TODO Auto-generated method stub

	}

	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return FacesStateComposer.FACES_COMPOSER;
	}

	/** {@inheritDoc} */
	@Override
	public boolean contains(IPoint3d arg0) {
		// TODO Auto-generated method stub
		return false;
	}

	/** {@inheritDoc} */
	@Override
	public void deSelectAll() {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc} */
	@Override
	public Visualizable getVisualizable() {
		// TODO Auto-generated method stub
		return faceStateVisualizable;
	}

	/** {@inheritDoc} */
	@Override
	public void setVisualizable(Visualizable visualizable) {
		this.faceStateVisualizable = (FaceStateVisualizable) visualizable;

	}

}
