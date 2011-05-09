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

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Polygon;
import java.util.ArrayList;
import java.util.LinkedList;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.GeometricTransformation;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.postp.oldPostpModel.OldGeoPostpModel;
import br.ufmg.dees.insane.model.postp.oldPostpModel.OldPointModel;
import br.ufmg.dees.insane.model.postp.oldPostpModel.OldPostpModel;
import br.ufmg.dees.insane.ui.rich.postp.view.Contour;
import br.ufmg.dees.insane.ui.rich.postp.view.ContourCalculator;
import br.ufmg.dees.insane.ui.rich.postp.view.ContoursNodalResultsVisualizable;
import br.ufmg.dees.insane.ui.rich.postp.view.MeshVisualizable;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpView;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;
import br.ufmg.dees.insane.ui.rich.postp.view.ScaleColorsVisualizable;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/**
 * The class compose the contours nodal results.
 * @author Samuel Silva Penna
 * @since September 2007
 */
public class ContoursNodalResultsComposer implements Composable {

	private IView view;
	public static final String CONTOURS_NODAL_RESULTS = "CONTOURS_NODAL_RESULTS";

	private HalfEdgeDataStructure modelFemMesh;
	private String key = "";
	private LinkedList<Double> resLimits = new LinkedList<Double>();
	private ArrayList<LinkedList<Contour>> contours = new ArrayList<LinkedList<Contour>>();
	private ArrayList<LinkedList<Contour>> contoursOnMeshState = new ArrayList<LinkedList<Contour>>();
	private PostpViewState postpViewState;
	private MeshVisualizable meshvisualizable;
	private ScaleColorsVisualizable scaleColorsState;
	private ContoursNodalResultsVisualizable nodalsPlotContoursState;
	private GeometricTransformation geoTransform;

	/**
	 * The Constructor method for this class.
	 */
	public ContoursNodalResultsComposer() {

	}

	/**
	 * The Constructor method for this class.
	 * @param view The view.
	 * @param modelFemMesh The model mesh.
	 */
	public ContoursNodalResultsComposer(IView view, HalfEdgeDataStructure modelFemMesh) {
		this.view = view;
		this.postpViewState = ((PostpViewState) view.getViewState());
		this.scaleColorsState = ((PostpViewState) view.getViewState()).getScaleColorsViewState();
		this.nodalsPlotContoursState = ((PostpViewState) view.getViewState()).getNodalsPlotContoursViewState();
		this.meshvisualizable = ((PostpViewState) view.getViewState()).getMeshVisualizable();
		this.modelFemMesh = modelFemMesh;
		this.geoTransform = view.getViewState().getGeoTransform();
	}

	/** {@inheritDoc} */

	public void compose() {
		// drawing the nodal plot contours
		if (this.nodalsPlotContoursState.isContourOnOff() && !this.view.getViewState().isInAction()) {
			this.key = this.nodalsPlotContoursState.getKeyValue();
			if (((PostpController) view.getController()).getVisibleFacesList().size() == 0) {
				contoursNodalResultsCompose();
			} else {
				contoursNodalResultsComposeSelection();
			}
		}
		// drawing the nodal plot contours on deformed shape
		if (this.nodalsPlotContoursState.isContourMeshStateOnOff() && !this.view.getViewState().isInAction()) {
			this.key = this.nodalsPlotContoursState.getKeyValue();
			if (((PostpController) view.getController()).getVisibleFacesList().size() == 0) {
				contoursNodalResultsOnMeshStateCompose();
			} else {
				contoursNodalResultsOnMeshStateComposeSelection();
			}
		}
	}

	/**
	 * The method compose the nodal results contours.
	 */
	private void contoursNodalResultsCompose() {
		contours = new ArrayList<LinkedList<Contour>>();
		LinkedList<Face> faces = new LinkedList<Face>();
		faces = modelFemMesh.getFacesList();

		double min;
		double max;

		if (this.postpViewState.getScaleColorsViewState().isCurrentStep()) {
			min = this.findMinNodeValue();
			max = this.findMaxNodeValue();
		} else if (this.postpViewState.getScaleColorsViewState().isAllSteps()) {
			min = this.findMinNodeValueGlobal();
			max = this.findMaxNodeValueGlobal();
		} else {
			min = this.findMinNodeValue();
			max = this.findMaxNodeValue();
		}

		if (this.scaleColorsState.getEspecifiedMax() != null) {
			if (max > this.scaleColorsState.getEspecifiedMax()) {
				max = this.scaleColorsState.getEspecifiedMax();
			}
		}
		if (this.scaleColorsState.getEspecifiedMin() != null) {
			if (min < this.scaleColorsState.getEspecifiedMin()) {
				min = this.scaleColorsState.getEspecifiedMin();
			}
		}

		for (int k = 0; k < faces.size(); k++) {
			Face t = faces.get(k);
			if (!postpViewState.getFaceVisualizable().getInvisibleList().contains(t)) {
				Loop loop = t.getLoopList().get(0);
				ContourCalculator.setDigits(((PostpViewState) this.view.getViewState()).getFracDigits());
				ContourCalculator calc = new ContourCalculator(this.scaleColorsState.getColorsPalette(), max, min);
				this.resLimits = calc.getRespLimits();
				for (int j = 0; j < loop.getHalfEdgeList().size(); j++) {
					HalfEdge he = loop.getHalfEdgeList().get(j);

					double value = 0.0;
					if (he.getVertex().getValues().containsKey(key)) {
						value = ((Double) he.getVertex().getValue(key)).doubleValue();
					}
					if (this.scaleColorsState.getEspecifiedMax() != null) {
						if (value > this.scaleColorsState.getEspecifiedMax()) {
							value = this.scaleColorsState.getEspecifiedMax();
						}
					}
					if (this.scaleColorsState.getEspecifiedMin() != null) {
						if (value < this.scaleColorsState.getEspecifiedMin()) {
							value = this.scaleColorsState.getEspecifiedMin();
						}
					}
					calc.addVertex(he.getVertex().getCoords(), value);
				}
				calc.end();
				LinkedList<Contour> contoursList = new LinkedList<Contour>();
				contoursList = calc.getContoursMap();

				contours.add(contoursList);
			}
		}
		((PostpController) this.view.getController()).setResLimits(resLimits);
	}

	/**
	 * The method compose the nodal results contours.
	 */
	private void contoursNodalResultsComposeSelection() {
		contours = new ArrayList<LinkedList<Contour>>();
		ArrayList<Face> faces = new ArrayList<Face>();
		faces = ((PostpController) view.getController()).getVisibleFacesList();

		double min;
		double max;

		if (this.postpViewState.getScaleColorsViewState().isCurrentStep()) {
			min = this.findMinNodeValueSelection();
			max = this.findMaxNodeValueSelection();
		} else if (this.postpViewState.getScaleColorsViewState().isAllSteps()) {
			min = this.findMinNodeValueGlobalSelection();
			max = this.findMaxNodeValueGlobalSelection();
		} else {
			min = this.findMinNodeValueSelection();
			max = this.findMaxNodeValueSelection();
		}

		// run trough the selected list
		for (int k = 0; k < faces.size(); k++) {
			Face t = modelFemMesh.getFace(faces.get(k).getId());
			Loop loop = t.getLoopList().get(0);
			ContourCalculator.setDigits(((PostpViewState) this.view.getViewState()).getFracDigits());
			ContourCalculator calc = new ContourCalculator(this.scaleColorsState.getColorsPalette(), max, min);
			this.resLimits = calc.getRespLimits();
			for (int j = 0; j < loop.getHalfEdgeList().size(); j++) {
				HalfEdge he = loop.getHalfEdgeList().get(j);
				double value = 0.0;
				if (he.getVertex().getValues().containsKey(key)) {
					value = ((Double) he.getVertex().getValue(key)).doubleValue();
				}
				calc.addVertex(he.getVertex().getCoords(), value);
			}
			calc.end();
			LinkedList<Contour> contoursList = new LinkedList<Contour>();
			contoursList = calc.getContoursMap();
			contours.add(contoursList);
		}
		((PostpController) this.view.getController()).setResLimits(resLimits);
	}

	/**
	 * The method compose the contours nodal results on mesh state.
	 */
	private void contoursNodalResultsOnMeshStateCompose() {
		contoursOnMeshState = new ArrayList<LinkedList<Contour>>();
		LinkedList<Face> faces = new LinkedList<Face>();
		faces = modelFemMesh.getFacesList();

		double min;
		double max;

		if (this.postpViewState.getScaleColorsViewState().isCurrentStep()) {
			min = this.findMinNodeValue();
			max = this.findMaxNodeValue();
		} else if (this.postpViewState.getScaleColorsViewState().isAllSteps()) {
			min = this.findMinNodeValueGlobal();
			max = this.findMaxNodeValueGlobal();
		} else {
			min = this.findMinNodeValue();
			max = this.findMaxNodeValue();
		}

		for (int k = 0; k < faces.size(); k++) {
			Face t = faces.get(k);
			if (!postpViewState.getFaceVisualizable().getInvisibleList().contains(t)) {
				Loop loop = t.getLoopList().get(0);
				ContourCalculator.setDigits(((PostpViewState) this.view.getViewState()).getFracDigits());

				if (this.scaleColorsState.getEspecifiedMax() != null) {
					if (max > this.scaleColorsState.getEspecifiedMax()) {
						max = this.scaleColorsState.getEspecifiedMax();
					}
				}
				if (this.scaleColorsState.getEspecifiedMin() != null) {
					if (min < this.scaleColorsState.getEspecifiedMin()) {
						min = this.scaleColorsState.getEspecifiedMin();
					}
				}

				ContourCalculator calc = new ContourCalculator(this.scaleColorsState.getColorsPalette(), max, min);
				resLimits = calc.getRespLimits();
				for (int j = 0; j < loop.getHalfEdgeList().size(); j++) {
					HalfEdge he = loop.getHalfEdgeList().get(j);
					Vertex v = he.getVertex();
					if (((Double) v.getValue(meshvisualizable.getXKey())) == null) {
						v.setValue(meshvisualizable.getXKey(), new Double(0));
					}
					if (((Double) v.getValue(meshvisualizable.getYKey())) == null) {
						v.setValue(meshvisualizable.getYKey(), new Double(0));
					}
					if (((Double) v.getValue(meshvisualizable.getZKey())) == null) {
						v.setValue(meshvisualizable.getZKey(), new Double(0));
					}
					double x = v.getCoords().getX() + ((Double) v.getValue(meshvisualizable.getXKey())).doubleValue() * meshvisualizable.getXScale();
					double y = v.getCoords().getY() + ((Double) v.getValue(meshvisualizable.getYKey())).doubleValue() * meshvisualizable.getYScale();
					double z = v.getCoords().getZ() + ((Double) v.getValue(meshvisualizable.getZKey())).doubleValue() * meshvisualizable.getZScale();
					IPoint3d p = new IPoint3d(x, y, z);

					double value = 0.0;
					if (v.getValues().containsKey(key)) {
						value = ((Double) v.getValue(key)).doubleValue();
					}
					if (this.scaleColorsState.getEspecifiedMax() != null) {
						if (value > this.scaleColorsState.getEspecifiedMax()) {
							value = this.scaleColorsState.getEspecifiedMax();
						}
					}
					if (this.scaleColorsState.getEspecifiedMin() != null) {
						if (value < this.scaleColorsState.getEspecifiedMin()) {
							value = this.scaleColorsState.getEspecifiedMin();
						}
					}

					calc.addVertex(p, value);
				}
				calc.end();
				LinkedList<Contour> contoursList = new LinkedList<Contour>();
				contoursList = calc.getContoursMap();
				contoursOnMeshState.add(contoursList);
			}
		}
		((PostpController) this.view.getController()).setResLimits(resLimits);
	}

	/**
	 * The method compose the contours nodal results on mesh state.
	 */
	private void contoursNodalResultsOnMeshStateComposeSelection() {
		contoursOnMeshState = new ArrayList<LinkedList<Contour>>();
		ArrayList<Face> faces = new ArrayList<Face>();
		faces = ((PostpController) view.getController()).getVisibleFacesList();

		double min;
		double max;

		if (this.postpViewState.getScaleColorsViewState().isCurrentStep()) {
			min = this.findMinNodeValueSelection();
			max = this.findMaxNodeValueSelection();
		} else if (this.postpViewState.getScaleColorsViewState().isAllSteps()) {
			min = this.findMinNodeValueGlobalSelection();
			max = this.findMaxNodeValueGlobalSelection();
		} else {
			min = this.findMinNodeValueSelection();
			max = this.findMaxNodeValueSelection();
		}

		// run trough the selected list
		for (int k = 0; k < faces.size(); k++) {
			Face t = modelFemMesh.getFace(faces.get(k).getId());
			Loop loop = t.getLoopList().get(0);
			ContourCalculator.setDigits(((PostpViewState) this.view.getViewState()).getFracDigits());

			if (this.scaleColorsState.getEspecifiedMax() != null) {
				if (max > this.scaleColorsState.getEspecifiedMax()) {
					max = this.scaleColorsState.getEspecifiedMax();
				}
			}
			if (this.scaleColorsState.getEspecifiedMin() != null) {
				if (min < this.scaleColorsState.getEspecifiedMin()) {
					min = this.scaleColorsState.getEspecifiedMin();
				}
			}

			ContourCalculator calc = new ContourCalculator(this.scaleColorsState.getColorsPalette(), max, min);
			resLimits = calc.getRespLimits();
			for (int j = 0; j < loop.getHalfEdgeList().size(); j++) {
				HalfEdge he = loop.getHalfEdgeList().get(j);
				Vertex v = he.getVertex();
				if (((Double) v.getValue(meshvisualizable.getXKey())) == null) {
					v.setValue(meshvisualizable.getXKey(), new Double(0));
				}
				if (((Double) v.getValue(meshvisualizable.getYKey())) == null) {
					v.setValue(meshvisualizable.getYKey(), new Double(0));
				}
				if (((Double) v.getValue(meshvisualizable.getZKey())) == null) {
					v.setValue(meshvisualizable.getZKey(), new Double(0));
				}
				double x = v.getCoords().getX() + ((Double) v.getValue(meshvisualizable.getXKey())).doubleValue() * meshvisualizable.getXScale();
				double y = v.getCoords().getY() + ((Double) v.getValue(meshvisualizable.getYKey())).doubleValue() * meshvisualizable.getYScale();
				double z = v.getCoords().getZ() + ((Double) v.getValue(meshvisualizable.getZKey())).doubleValue() * meshvisualizable.getZScale();
				IPoint3d p = new IPoint3d(x, y, z);

				double value = 0.0;
				if (v.getValues().containsKey(key)) {
					value = ((Double) v.getValue(key)).doubleValue();
				}
				if (this.scaleColorsState.getEspecifiedMax() != null) {
					if (value > this.scaleColorsState.getEspecifiedMax()) {
						value = this.scaleColorsState.getEspecifiedMax();
					}
				}
				if (this.scaleColorsState.getEspecifiedMin() != null) {
					if (value < this.scaleColorsState.getEspecifiedMin()) {
						value = this.scaleColorsState.getEspecifiedMin();
					}
				}

				calc.addVertex(p, value);
			}
			calc.end();
			LinkedList<Contour> contoursList = new LinkedList<Contour>();
			contoursList = calc.getContoursMap();
			contoursOnMeshState.add(contoursList);
		}
		((PostpController) this.view.getController()).setResLimits(resLimits);
	}

	/** {@inheritDoc} */

	public void draw(Graphics2D g) {
		if (this.nodalsPlotContoursState.isContourOnOff() && !this.postpViewState.isInAction()) {
			IMatrix m = geoTransform.getMatrix();
			for (int k = 0; k < this.contours.size(); k++) {
				LinkedList<Contour> contoursList = new LinkedList<Contour>();
				contoursList = this.contours.get(k);
				for (int j = 0; j < contoursList.size() - 2; j++) {
					Contour contour = contoursList.get(j);
					int[] ax = new int[contour.getContoursVertices().size()];
					int[] ay = new int[contour.getContoursVertices().size()];
					for (int i = 0; i < contour.getContoursVertices().size(); i++) {
						IMatrix pt = new IMatrix(1, 4);
						IMatrix ptL = new IMatrix(1, 4);
						pt.setElement(0, 0, (contour.getContoursVertices().get(i)).getX());
						pt.setElement(0, 1, (contour.getContoursVertices().get(i)).getY());
						pt.setElement(0, 2, (contour.getContoursVertices().get(i)).getZ());
						pt.setElement(0, 3, 1);
						pt.mul(m);
						ptL = pt;
						ax[i] = ((PostpView) this.view).getDrawingArea().getViewPoint(ptL.getElement(0, 0), ptL.getElement(0, 1)).x;
						ay[i] = ((PostpView) this.view).getDrawingArea().getViewPoint(ptL.getElement(0, 0), ptL.getElement(0, 1)).y;
					}
					Polygon s = new Polygon(ax, ay, contour.getContoursVertices().size());
					Color color = (this.scaleColorsState.getColorsPalette().get(j));
					g.setColor(color);
					g.setStroke(new BasicStroke((float) ((PostpViewState) this.view.getViewState()).getRangeWidth(), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
					if (!this.scaleColorsState.isTransparent()) {
						g.draw(s);
					}
					g.fill(s);
				}
			}
		}

		if (this.nodalsPlotContoursState.isContourMeshStateOnOff() && !this.postpViewState.isInAction()) {
			IMatrix m = geoTransform.getMatrix();
			for (int k = 0; k < this.contoursOnMeshState.size(); k++) {
				LinkedList<Contour> contoursList = new LinkedList<Contour>();
				contoursList = this.contoursOnMeshState.get(k);
				for (int j = 0; j < contoursList.size() - 2; j++) {
					Contour contour = contoursList.get(j);
					int[] ax = new int[contour.getContoursVertices().size()];
					int[] ay = new int[contour.getContoursVertices().size()];
					for (int i = 0; i < contour.getContoursVertices().size(); i++) {
						IMatrix pt = new IMatrix(1, 4);
						IMatrix ptL = new IMatrix(1, 4);
						pt.setElement(0, 0, (contour.getContoursVertices().get(i)).getX());
						pt.setElement(0, 1, (contour.getContoursVertices().get(i)).getY());
						pt.setElement(0, 2, (contour.getContoursVertices().get(i)).getZ());
						pt.setElement(0, 3, 1);
						pt.mul(m);
						ptL = pt;
						ax[i] = ((PostpView) this.view).getDrawingArea().getViewPoint(ptL.getElement(0, 0), ptL.getElement(0, 1)).x;
						ay[i] = ((PostpView) this.view).getDrawingArea().getViewPoint(ptL.getElement(0, 0), ptL.getElement(0, 1)).y;
					}
					Polygon s = new Polygon(ax, ay, contour.getContoursVertices().size());
					Color color = (this.scaleColorsState.getColorsPalette().get(j));
					g.setColor(color);
					g.setStroke(new BasicStroke((float) ((PostpViewState) this.view.getViewState()).getRangeWidth(), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
					if (!this.scaleColorsState.isTransparent()) {
						g.draw(s);
					}
					g.fill(s);
				}
			}
		}
	}

	/**
	 * The method return the max node value.
	 * @return The max node Value.
	 */
	private double findMaxNodeValue() {
		double vMax = 0;
		if ((this.modelFemMesh.getVerticesList().get(0)).getValues().containsKey(key)) {
			vMax = (Double) (this.modelFemMesh.getVerticesList().get(0)).getValue(key);
		} else {
			vMax = (Double) (this.modelFemMesh.getVerticesList().get(1)).getValue(key);
		}
		for (int i = 0; i < this.modelFemMesh.getVerticesList().size(); i++) {
			if ((this.modelFemMesh.getVerticesList().get(i)).valuesContainsKey(key)) {
				double aux = (Double) (this.modelFemMesh.getVerticesList().get(i)).getValue(key);
				if (vMax < aux) {
					vMax = aux;
				}
			}
		}
		return vMax;
	}

	/**
	 * The method return the min node value.
	 * @return The min node Value.
	 */
	private double findMinNodeValue() {
		double vMin = 0;
		if ((this.modelFemMesh.getVerticesList().get(0)).getValues().containsKey(key)) {
			vMin = (Double) (this.modelFemMesh.getVerticesList().get(0)).getValue(key);
		} else {
			vMin = (Double) (this.modelFemMesh.getVerticesList().get(1)).getValue(key);
		}
		for (int i = 0; i < this.modelFemMesh.getVerticesList().size(); i++) {
			if ((this.modelFemMesh.getVerticesList().get(i)).valuesContainsKey(key)) {
				double aux = (Double) (this.modelFemMesh.getVerticesList().get(i)).getValue(key);
				if (vMin > aux) {
					vMin = aux;
				}
			}
		}
		return vMin;
	}

	/**
	 * The method return the max node value.
	 * @return The max node Value.
	 */
	private double findMaxNodeValueGlobal() {
		double vMax = 0;
		if ((this.modelFemMesh.getVerticesList().get(0)).getValues().containsKey(key)) {
			vMax = (Double) (this.modelFemMesh.getVerticesList().get(0)).getValue(key);
		} else {
			vMax = (Double) (this.modelFemMesh.getVerticesList().get(1)).getValue(key);
		}

		OldPostpModel postp = (((PostpController) this.view.getController()).getIntFrame()).getPostpModel();
		for (int j = 0; j < postp.getStepList().size(); j++) {
			OldGeoPostpModel geoPostpModel = (postp.getStepList().get(j)).getGeoPostpModelList().get(0);
			for (int i = 0; i < geoPostpModel.getPoints().size(); i++) {
				if ((geoPostpModel.getPoints().get(i)).getValues().containsKey(key)) {
					double aux = (Double) (geoPostpModel.getPoints().get(i)).getValue(key);
					if (vMax < aux) {
						vMax = aux;
					}
				}
			}

		}

		return vMax;
	}

	/**
	 * The method return the min node value.
	 * @return The min node Value.
	 */
	private double findMinNodeValueGlobal() {
		double vMin = 0;
		if ((this.modelFemMesh.getVerticesList().get(0)).getValues().containsKey(key)) {
			vMin = (Double) (this.modelFemMesh.getVerticesList().get(0)).getValue(key);
		} else {
			vMin = (Double) (this.modelFemMesh.getVerticesList().get(1)).getValue(key);
		}

		OldPostpModel postp = (((PostpController) this.view.getController()).getIntFrame()).getPostpModel();
		for (int j = 0; j < postp.getStepList().size(); j++) {
			OldGeoPostpModel geoPostpModel = (postp.getStepList().get(j)).getGeoPostpModelList().get(0);
			for (int i = 0; i < geoPostpModel.getPoints().size(); i++) {
				if ((geoPostpModel.getPoints().get(i)).getValues().containsKey(key)) {
					double aux = (Double) (geoPostpModel.getPoints().get(i)).getValue(key);
					if (vMin > aux) {
						vMin = aux;
					}
				}
			}
		}

		return vMin;
	}

	/**
	 * The method return the max node value.
	 * @return The max node Value.
	 */
	private double findMaxNodeValueSelection() {
		double vMax = 0;
		if ((((PostpController) this.view.getController()).getVisibleVerticesList().get(0)).getValues().containsKey(key)) {
			vMax = (Double) modelFemMesh.getVertex((((PostpController) this.view.getController()).getVisibleVerticesList().get(0)).getId()).getValue(key);
		} else {
			vMax = (Double) modelFemMesh.getVertex((((PostpController) this.view.getController()).getVisibleVerticesList().get(1)).getId()).getValue(key);
		}
		for (int i = 0; i < ((PostpController) this.view.getController()).getVisibleVerticesList().size(); i++) {
			if ((((PostpController) this.view.getController()).getVisibleVerticesList().get(i)).valuesContainsKey(key)) {
				double aux = (Double) (((PostpController) this.view.getController()).getVisibleVerticesList().get(i)).getValue(key);
				if (vMax < aux) {
					vMax = aux;
				}
			}
		}
		return vMax;
	}

	/**
	 * The method return the min node value.
	 * @return The min node Value.
	 */
	private double findMinNodeValueSelection() {
		double vMin = 0;
		if ((((PostpController) this.view.getController()).getVisibleVerticesList().get(0)).getValues().containsKey(key)) {
			vMin = (Double) modelFemMesh.getVertex((((PostpController) this.view.getController()).getVisibleVerticesList().get(0)).getId()).getValue(key);
		} else {
			vMin = (Double) modelFemMesh.getVertex((((PostpController) this.view.getController()).getVisibleVerticesList().get(1)).getId()).getValue(key);
		}
		for (int i = 0; i < ((PostpController) this.view.getController()).getVisibleVerticesList().size(); i++) {
			if ((((PostpController) this.view.getController()).getVisibleVerticesList().get(i)).valuesContainsKey(key)) {
				double aux = (Double) (((PostpController) this.view.getController()).getVisibleVerticesList().get(i)).getValue(key);
				if (vMin > aux) {
					vMin = aux;
				}
			}
		}
		return vMin;
	}

	/**
	 * The method return the max node value.
	 * @return The max node Value.
	 */
	private double findMaxNodeValueGlobalSelection() {
		double vMax;
		if ((((PostpController) this.view.getController()).getVisibleVerticesList().get(0)).getValues().containsKey(key)) {
			vMax = (Double) (((PostpController) this.view.getController()).getVisibleVerticesList().get(0)).getValue(key);
		} else {
			vMax = (Double) (((PostpController) this.view.getController()).getVisibleVerticesList().get(1)).getValue(key);
		}
		OldPostpModel postp = (((PostpController) this.view.getController()).getIntFrame()).getPostpModel();
		for (int j = 0; j < postp.getStepList().size(); j++) {
			OldGeoPostpModel geoPostpModel = (postp.getStepList().get(j)).getGeoPostpModelList().get(0);
			for (int i = 0; i < ((PostpController) this.view.getController()).getVisibleVerticesList().size(); i++) {
				Vertex temp = (((PostpController) this.view.getController()).getVisibleVerticesList().get(i));
				OldPointModel pm = geoPostpModel.getPointModel(temp.getId());
				if (pm.getValues().containsKey(key)) {
					double aux = (Double) pm.getValue(key);
					if (vMax < aux) {
						vMax = aux;
					}
				}
			}
		}
		return vMax;
	}

	/**
	 * The method return the min node value.
	 * @return The min node Value.
	 */
	private double findMinNodeValueGlobalSelection() {
		double vMin;
		if ((((PostpController) this.view.getController()).getVisibleVerticesList().get(0)).getValues().containsKey(key)) {
			vMin = (Double) (((PostpController) this.view.getController()).getVisibleVerticesList().get(0)).getValue(key);
		} else {
			vMin = (Double) (((PostpController) this.view.getController()).getVisibleVerticesList().get(1)).getValue(key);
		}
		OldPostpModel postp = (((PostpController) this.view.getController()).getIntFrame()).getPostpModel();
		for (int j = 0; j < postp.getStepList().size(); j++) {
			OldGeoPostpModel geoPostpModel = (postp.getStepList().get(j)).getGeoPostpModelList().get(0);
			for (int i = 0; i < ((PostpController) this.view.getController()).getVisibleVerticesList().size(); i++) {
				Vertex temp = (((PostpController) this.view.getController()).getVisibleVerticesList().get(i));
				OldPointModel pm = geoPostpModel.getPointModel(temp.getId());
				if (pm.getValues().containsKey(key)) {
					double aux = (Double) pm.getValue(key);
					if (vMin > aux) {
						vMin = aux;
					}
				}
			}
		}
		return vMin;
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

	public String getLabel() {
		return ContoursNodalResultsComposer.CONTOURS_NODAL_RESULTS;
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
		// TODO Auto-generated method stub
		return nodalsPlotContoursState;
	}

	/** {@inheritDoc} */

	public void setVisualizable(Visualizable visualizable) {
		this.nodalsPlotContoursState = (ContoursNodalResultsVisualizable) visualizable;

	}

}
