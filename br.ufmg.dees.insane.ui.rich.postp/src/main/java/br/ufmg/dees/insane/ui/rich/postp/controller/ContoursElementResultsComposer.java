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
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Locale;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.GeometricTransformation;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.draw.FaceDraw;
import br.ufmg.dees.insane.geometry.computationalGeometry.triangulation.Delaunay;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.postp.GeoPostpModel;
import br.ufmg.dees.insane.model.postp.PostpModel;
import br.ufmg.dees.insane.model.postp.StepPostp;
import br.ufmg.dees.insane.ui.rich.postp.InternalInterfacePostp;
import br.ufmg.dees.insane.ui.rich.postp.view.Contour;
import br.ufmg.dees.insane.ui.rich.postp.view.ContourCalculator;
import br.ufmg.dees.insane.ui.rich.postp.view.ContoursElementsResultsVisualizable;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpView;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;
import br.ufmg.dees.insane.ui.rich.postp.view.ScaleColorsVisualizable;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/**
 * The class compose the contours of elements results.
 * @author Samuel Silva Penna
 * @since September 2007
 */
public class ContoursElementResultsComposer implements Composable {

	private IView view;
	public static final String CONTOURS_ELMENTS_RESULTS = "CONTOURS_ELMENTS_RESULTS";

	private HalfEdgeDataStructure modelFemMesh;
	private HalfEdgeDataStructure modelDegenerationMesh;
	private String key = "";
	private LinkedList<Double> resLimits = new LinkedList<Double>();
	private ArrayList<LinkedList<Contour>> contours = new ArrayList<LinkedList<Contour>>();
	private LinkedList<HalfEdgeDataStructure> trianglesHalfEdgesList = new LinkedList<HalfEdgeDataStructure>();
	private PostpViewState postpViewState;
	private ContoursElementsResultsVisualizable elementsPlotContoursVisualizable;
	private ScaleColorsVisualizable scaleColorsVisualizable;
	private GeometricTransformation geoTransform;

	/**
	 * The Constructor method for this class.
	 */
	public ContoursElementResultsComposer() {

	}

	/**
	 * The Constructor method for this class.
	 * @param view The view.
	 * @param modelFemMesh The model mesh.
	 * @param modelDegenerationMesh the degeneration mesh.
	 */
	public ContoursElementResultsComposer(IView view, HalfEdgeDataStructure modelFemMesh, HalfEdgeDataStructure modelDegenerationMesh) {
		this.view = view;
		this.postpViewState = ((PostpViewState) view.getViewState());
		this.scaleColorsVisualizable = ((PostpViewState) view.getViewState()).getScaleColorsViewState();
		this.elementsPlotContoursVisualizable = ((PostpViewState) view.getViewState()).getElementsPlotContoursViewState();
		this.modelFemMesh = modelFemMesh;
		this.modelDegenerationMesh = modelDegenerationMesh;
		this.geoTransform = view.getViewState().getGeoTransform();
	}

	/** {@inheritDoc} */
	@Override
	public void compose() {
		if (this.elementsPlotContoursVisualizable.isOn() && !this.view.getViewState().isInAction()) {

			if (this.elementsPlotContoursVisualizable.isContourOnOff()) {
				this.key = this.elementsPlotContoursVisualizable.getKeyValue();
				if (this.elementsPlotContoursVisualizable.isTriangulateWithNodesOnOff()) {
					contoursElementResultsCompose();
				}
				if (this.elementsPlotContoursVisualizable.isTriangulateOnOff()) {
					contoursGaussResultsCompose();
				}
				if (this.elementsPlotContoursVisualizable.isNodalContoursOn()) {
					contoursNodeResultsCompose();
				}
			}
		}
		if (this.elementsPlotContoursVisualizable.isDiscontinuosContourOnOff() && !this.view.getViewState().isInAction()) {
			if (this.elementsPlotContoursVisualizable.isOn()) {
				this.key = this.elementsPlotContoursVisualizable.getKeyValue();
				contourElementsDiscontinuousCompose();
			}
		}

	}

	/**
	 * Compute the contours values of node results for elements values.
	 */
	private void contoursNodeResultsCompose() {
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
		
		for (int k = 0; k < faces.size(); k++) {
			Face t = faces.get(k);
			Loop loop = t.getLoopList().get(0);
			ContourCalculator.setDigits(((PostpViewState) this.view.getViewState()).getFracDigits());
			ContourCalculator calc = new ContourCalculator(scaleColorsVisualizable.getColorsPalette(), max, min);
			this.resLimits = calc.getRespLimits();
			for (int j = 0; j < loop.getHalfEdgeList().size(); j++) {
				HalfEdge he = loop.getHalfEdgeList().get(j);
				calc.addVertex(he.getVertex().getCoords(), (Double) he.getVertex().getValue(key));
			}
			calc.end();
			LinkedList<Contour> contoursList = new LinkedList<Contour>();
			contoursList = calc.getContoursMap();
			contours.add(contoursList);
		}
		((PostpController) this.view.getController()).setResLimits(resLimits);
	}

	/**
	 * Compute the contours values of Gauss results for elements values.
	 */
	private void contoursGaussResultsCompose() {
		contours = new ArrayList<LinkedList<Contour>>();
		// creating a polygon list
		this.triangulateGaussPoints();
		LinkedList<Face> facesTriangle = new LinkedList<Face>();

		double min;
		double max;

		if (this.postpViewState.getScaleColorsViewState().isCurrentStep()) {
			min = this.findMinGaussValue();
			max = this.findMaxGaussValue();
		} else if (this.postpViewState.getScaleColorsViewState().isAllSteps()) {
			min = this.findMinGaussGlobalValue();
			max = this.findMaxGaussGlobalValue();
		} else {
			min = this.findMinGaussValue();
			max = this.findMaxGaussValue();
		}

		for (int i = 0; i < this.trianglesHalfEdgesList.size(); i++) {
			HalfEdgeDataStructure triangulation = trianglesHalfEdgesList.get(i);
			facesTriangle = triangulation.getFacesList();
			for (int k = 0; k < facesTriangle.size(); k++) {
				Face t = facesTriangle.get(k);
				Loop loop = t.getLoopList().get(0);
				ContourCalculator.setDigits(((PostpViewState) this.view.getViewState()).getFracDigits());
				ContourCalculator calc = new ContourCalculator(this.scaleColorsVisualizable.getColorsPalette(), max, min);
				this.resLimits = calc.getRespLimits();
				for (int j = 0; j < loop.getHalfEdgeList().size(); j++) {
					HalfEdge he = loop.getHalfEdgeList().get(j);
					calc.addVertex(he.getVertex().getCoords(), (Double) he.getVertex().getValue(key));
				}
				calc.end();
				LinkedList<Contour> contoursList = new LinkedList<Contour>();
				contoursList = calc.getContoursMap();
				contours.add(contoursList);
			}
			((PostpController) this.view.getController()).setResLimits(resLimits);
		}
	}

	/**
	 * Compute the contours values of node and Gauss results for elements
	 * values.
	 */
	private void contoursElementResultsCompose() {
		contours = new ArrayList<LinkedList<Contour>>();
		// creating a polygon list
		this.triangulate();
		LinkedList<Face> facesTriangle = new LinkedList<Face>();

		double min;
		double max;

		if (this.postpViewState.getScaleColorsViewState().isCurrentStep()) {
			min = this.findMinValue();
			max = this.findMaxValue();
		} else if (this.postpViewState.getScaleColorsViewState().isAllSteps()) {
			min = this.findMinValueGlobal();
			max = this.findMaxValueGlobal();
		} else {
			min = this.findMinValue();
			max = this.findMaxValue();
		}

		for (int i = 0; i < this.trianglesHalfEdgesList.size(); i++) {
			HalfEdgeDataStructure triangulation = trianglesHalfEdgesList.get(i);
			facesTriangle = triangulation.getFacesList();
			for (int k = 0; k < facesTriangle.size(); k++) {
				Face t = facesTriangle.get(k);
				Loop loop = t.getLoopList().get(0);
				ContourCalculator.setDigits(((PostpViewState) this.view.getViewState()).getFracDigits());
				ContourCalculator calc = new ContourCalculator(this.scaleColorsVisualizable.getColorsPalette(), max, min);
				this.resLimits = calc.getRespLimits();
				for (int j = 0; j < loop.getHalfEdgeList().size(); j++) {
					HalfEdge he = loop.getHalfEdgeList().get(j);
					calc.addVertex(he.getVertex().getCoords(), (Double) he.getVertex().getValue(key));
				}
				calc.end();
				LinkedList<Contour> contoursList = new LinkedList<Contour>();
				contoursList = calc.getContoursMap();
				contours.add(contoursList);
			}
			((PostpController) this.view.getController()).setResLimits(resLimits);
		}

	}

	/**
	 * The method compose the elements contours discontinuous results.
	 */
	@SuppressWarnings("unchecked")
	private void contourElementsDiscontinuousCompose() {

		contours = new ArrayList<LinkedList<Contour>>();
		LinkedList<Face> polygons = new LinkedList<Face>();
		HalfEdgeDataStructure triangulation = modelFemMesh;
		polygons = triangulation.getFacesList();

		double min;
		double max;

		if (this.postpViewState.getScaleColorsViewState().isCurrentStep()) {
			min = this.findMinDiscontinuosValue();
			max = this.findMaxDiscontinuosValue();
		} else if (this.postpViewState.getScaleColorsViewState().isAllSteps()) {
			min = this.findMinDiscontinuosGlobalValue();
			max = this.findMaxDiscontinuosGlobalValue();
		} else {
			min = this.findMinDiscontinuosValue();
			max = this.findMaxDiscontinuosValue();
		}

		for (int k = 0; k < polygons.size(); k++) {
			Face t = polygons.get(k);
			Loop loop = t.getLoopList().get(0);
			ContourCalculator.setDigits(((PostpViewState) this.view.getViewState()).getFracDigits());
			ContourCalculator calc = new ContourCalculator(this.scaleColorsVisualizable.getColorsPalette(), max, min);
			resLimits = calc.getRespLimits();
			for (int j = 0; j < loop.getHalfEdgeList().size(); j++) {
				HalfEdge he = loop.getHalfEdgeList().get(j);
				calc.addVertex(he.getVertex().getCoords(), ((ArrayList<Double>) t.getValue(key)).get(j));
			}
			calc.end();
			LinkedList<Contour> contoursList = new LinkedList<Contour>();
			contoursList = calc.getContoursMap();
			contours.add(contoursList);
		}
		((PostpController) this.view.getController()).setResLimits(resLimits);
	}

	/**
	 * The method create a triangles mesh (gauss and nodes points).
	 */
	public void triangulate() {
		trianglesHalfEdgesList = new LinkedList<HalfEdgeDataStructure>();
		NumberFormat f;
		f = NumberFormat.getNumberInstance(Locale.UK);
		f.setMaximumFractionDigits(5);
		HalfEdgeDataStructure fem = modelFemMesh;
		HalfEdgeDataStructure gauss = modelDegenerationMesh;
		LinkedList<Face> faces = modelFemMesh.getFacesList();
		for (int i = 0; i < faces.size(); i++) {
			LinkedList<Vertex> vertices = new LinkedList<Vertex>();
			// adding the first vertex of fem mesh of this face i.
			Face faceFem = new Face((fem.getFacesList().get(i)).getId(), (fem.getFacesList().get(i)).getLoopList().get(0));
			Vertex vertexAuxFem = fem.getVerticesFace(faceFem).get(0);
			IPoint3d pfem = new IPoint3d(new Double(f.format((vertexAuxFem).getCoords().getX())), new Double(f.format((vertexAuxFem).getCoords().getY())), new Double(f.format((vertexAuxFem).getCoords().getZ())));
			Vertex vfem = new Vertex(vertexAuxFem.getId(), pfem);
			vfem.setValues((vertexAuxFem).getValues());
			vertices.add(vfem);

			// adding the first vertex of gauss mesh of this face i.
			Face faceGauss = new Face((gauss.getFacesList().get(i)).getId(), (gauss.getFacesList().get(i)).getLoopList().get(0));
			Vertex vertexAuxGauss = gauss.getVerticesFace(faceGauss).get(gauss.getVerticesFace(faceGauss).size() - 1);
			IPoint3d pGauss = new IPoint3d(new Double(f.format((vertexAuxGauss).getCoords().getX())), new Double(f.format((vertexAuxGauss).getCoords().getY())), new Double(f.format((vertexAuxGauss).getCoords().getZ())));
			Vertex vgauss = new Vertex(vertexAuxGauss.getId(), pGauss);
			vgauss.setValues((vertexAuxGauss).getValues());
			vertices.add(vgauss);

			// adding the others vertices of the fem mesh
			Face face = fem.getFacesList().get(i);
			for (int j = 1; j < fem.getVerticesFace(face).size(); j++) {
				LinkedList<Vertex> aux = new LinkedList<Vertex>();
				aux = fem.getVerticesFace(face);
				IPoint3d p = new IPoint3d(new Double(f.format((aux.get(j)).getCoords().getX())), new Double(f.format((aux.get(j)).getCoords().getY())), new Double(f.format((aux.get(j)).getCoords().getZ())));
				Vertex v = new Vertex((aux.get(j)).getId(), p);
				v.setValues((aux.get(j)).getValues());
				vertices.add(v);
			}

			// adding the others vertices of the gauss mesh
			face = gauss.getFacesList().get(i);
			for (int j = 0; j < gauss.getVerticesFace(face).size() - 1; j++) {
				LinkedList<Vertex> aux = new LinkedList<Vertex>();
				aux = fem.getVerticesFace(face);
				IPoint3d p = new IPoint3d(new Double(f.format((aux.get(j)).getCoords().getX())), new Double(f.format((aux.get(j)).getCoords().getY())), new Double(f.format((aux.get(j)).getCoords().getZ())));
				Vertex v = new Vertex((aux.get(j)).getId(), p);
				v.setValues((aux.get(j)).getValues());
				vertices.add(v);
			}
			Delaunay del = new Delaunay(vertices);
			del.compute();
			trianglesHalfEdgesList.add(del.fillHalfEdge());
		}
	}

	/**
	 * The method create a triangles mesh only in gauss points of each element.
	 */
	public void triangulateGaussPoints() {
		trianglesHalfEdgesList = new LinkedList<HalfEdgeDataStructure>();
		NumberFormat f;
		f = NumberFormat.getNumberInstance(Locale.UK);
		f.setMaximumFractionDigits(5);
		HalfEdgeDataStructure fem = modelFemMesh;
		HalfEdgeDataStructure gauss = modelDegenerationMesh;
		LinkedList<Face> faces = modelFemMesh.getFacesList();
		for (int i = 0; i < faces.size(); i++) {
			LinkedList<Vertex> vertices = new LinkedList<Vertex>();
			// adding the first vertex of gauss mesh of this face i.
			Face faceGauss = new Face((gauss.getFacesList().get(i)).getId(), (gauss.getFacesList().get(i)).getLoopList().get(0));
			Vertex vertexAuxGauss = gauss.getVerticesFace(faceGauss).get(gauss.getVerticesFace(faceGauss).size() - 1);
			IPoint3d pGauss = new IPoint3d(new Double(f.format((vertexAuxGauss).getCoords().getX())), new Double(f.format((vertexAuxGauss).getCoords().getY())), new Double(f.format((vertexAuxGauss).getCoords().getZ())));
			Vertex vgauss = new Vertex(vertexAuxGauss.getId(), pGauss);
			vgauss.setValues((vertexAuxGauss).getValues());
			vertices.add(vgauss);

			// adding the others vertices of the gauss mesh
			Face face = gauss.getFacesList().get(i);
			for (int j = 0; j < gauss.getVerticesFace(face).size() - 1; j++) {
				LinkedList<Vertex> aux = new LinkedList<Vertex>();
				aux = fem.getVerticesFace(face);
				IPoint3d p = new IPoint3d(new Double(f.format((aux.get(j)).getCoords().getX())), new Double(f.format((aux.get(j)).getCoords().getY())), new Double(f.format((aux.get(j)).getCoords().getZ())));
				Vertex v = new Vertex((aux.get(j)).getId(), p);
				v.setValues((aux.get(j)).getValues());
				vertices.add(v);
			}
			Delaunay del = new Delaunay(vertices);
			del.compute();
			trianglesHalfEdgesList.add(del.fillHalfEdge());
		}
	}

	/** {@inheritDoc} */
	@Override
	public void draw(Graphics2D g) {
		if (!this.view.getViewState().isInAction()) {
			if (this.elementsPlotContoursVisualizable.isOn()) {
				if (this.elementsPlotContoursVisualizable.isContourOnOff()) {
					drawContours(g);
				}
				if (this.elementsPlotContoursVisualizable.isDiscontinuosContourOnOff()) {
					drawDiscontinuousContours(g);
				}
			}
		}
	}

	/**
	 * Auxilar draw method.
	 * @param g java Graphic's 2d
	 */
	private void drawContours(Graphics2D g) {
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
				Color color = (scaleColorsVisualizable.getColorsPalette().get(j));
				g.setColor(color);
				g.setStroke(new BasicStroke((float) ((PostpViewState) this.view.getViewState()).getRangeWidth(), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				if (!scaleColorsVisualizable.isTransparent()) {
					g.draw(s);
				}
				g.fill(s);
			}
		}

		if (this.elementsPlotContoursVisualizable.isTriangleMeshOn() && !this.postpViewState.isInAction()) {
			drawTriangulation(g);
		}
	}

	/**
	 * Auxilar draw method.
	 * @param g java Graphic's 2d
	 */
	private void drawDiscontinuousContours(Graphics2D g) {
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
				Color color = (scaleColorsVisualizable.getColorsPalette().get(j));
				g.setColor(color);
				g.setStroke(new BasicStroke((float) ((PostpViewState) this.view.getViewState()).getRangeWidth(), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				if (!scaleColorsVisualizable.isTransparent()) {
					g.draw(s);
				}
				g.fill(s);
			}
		}
	}

	/**
	 * The method draws the triangulation.
	 * @param g The java graphics 2D.
	 */
	private synchronized void drawTriangulation(Graphics2D g) {
		LinkedList<Face> tfaces = new LinkedList<Face>();
		LinkedList<Vertex> verticesList = new LinkedList<Vertex>();
		// Drawing the faces
		ArrayList<IPoint3d> facePoints = new ArrayList<IPoint3d>();
		int cont = 0;
		for (int i = 0; i < trianglesHalfEdgesList.size(); i++) {
			HalfEdgeDataStructure triangulation = trianglesHalfEdgesList.get(i);
			tfaces = triangulation.getFacesList();
			for (int k = 0; k < tfaces.size(); k++) {
				verticesList = new LinkedList<Vertex>();
				verticesList = triangulation.getVerticesFace(tfaces.get(k));
				facePoints = new ArrayList<IPoint3d>();
				for (int j = 0; j < verticesList.size(); j++) {
					facePoints.add(verticesList.get(j).getCoords());
				}
				FaceDraw face = new FaceDraw(facePoints, this.view, tfaces.get(k));
				face.setFillType((byte) 1);
				face.setFillOn(false);
				face.setBoundaryOn(true);
				g.setStroke(new BasicStroke((float) 2.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				face.draw(g);
				cont++;
				if (cont == 36) {
					cont = 0;
				}
			}
		}
	}

	/**
	 * The method return the max node value.
	 * @return The max node value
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
	 * @return The min node value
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

		PostpModel postp = ((InternalInterfacePostp) ((PostpController) this.view.getController()).getIntFrame()).getPostpModel();
		for (int j = 0; j < postp.getStepList().size(); j++) {
			GeoPostpModel geoPostpModel = ((StepPostp) postp.getStepList().get(j)).getGeoPostpModelList().get(0);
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

		PostpModel postp = ((InternalInterfacePostp) ((PostpController) this.view.getController()).getIntFrame()).getPostpModel();
		for (int j = 0; j < postp.getStepList().size(); j++) {
			GeoPostpModel geoPostpModel = ((StepPostp) postp.getStepList().get(j)).getGeoPostpModelList().get(0);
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
	 * @return The max node value
	 */
	private double findMaxValueGlobal() {
		double vMax = 0;
		if ((this.modelFemMesh.getVerticesList().get(0)).getValues().containsKey(key)) {
			vMax = (Double) (this.modelFemMesh.getVerticesList().get(0)).getValue(key);
		} else {
			vMax = (Double) (this.modelFemMesh.getVerticesList().get(1)).getValue(key);
		}

		PostpModel postp = ((InternalInterfacePostp) ((PostpController) this.view.getController()).getIntFrame()).getPostpModel();

		for (int j = 0; j < postp.getStepList().size(); j++) {
			GeoPostpModel geoPostpModel = ((StepPostp) postp.getStepList().get(j)).getGeoPostpModelList().get(0);
			for (int i = 0; i < geoPostpModel.getPoints().size(); i++) {
				if ((geoPostpModel.getPoints().get(i)).getValues().containsKey(key)) {
					double aux = (Double) (geoPostpModel.getPoints().get(i)).getValue(key);
					if (vMax < aux) {
						vMax = aux;
					}
				}
			}

		}

		for (int j = 0; j < postp.getStepList().size(); j++) {
			GeoPostpModel geoPostpModel = ((StepPostp) postp.getStepList().get(j)).getGeoPostpModelList().get(1);
			for (int i = 0; i < geoPostpModel.getPoints().size(); i++) {
				if ((geoPostpModel.getPoints().get(i)).getValues().containsKey(key)) {
					double aux = (Double) (geoPostpModel.getPoints().get(i)).getValue(key);
					if (vMax < aux) {
						vMax = aux;
					}
				}
			}

		}

		//		for (int i = 0; i < this.modelFemMesh.getVerticesList().size(); i++) {
		//			if ((this.modelFemMesh.getVerticesList().get(i)).valuesContainsKey(key)) {
		//				double aux = (Double) (this.modelFemMesh.getVerticesList().get(i)).getValue(key);
		//				if (vMax < aux) {
		//					vMax = aux;
		//				}
		//			}
		//		}
		return vMax;
	}

	/**
	 * The method return the min node value.
	 * @return The min node value
	 */
	private double findMinValueGlobal() {
		double vMin = 0;
		if ((this.modelFemMesh.getVerticesList().get(0)).getValues().containsKey(key)) {
			vMin = (Double) (this.modelFemMesh.getVerticesList().get(0)).getValue(key);
		} else {
			vMin = (Double) (this.modelFemMesh.getVerticesList().get(1)).getValue(key);
		}

		PostpModel postp = ((InternalInterfacePostp) ((PostpController) this.view.getController()).getIntFrame()).getPostpModel();
		for (int j = 0; j < postp.getStepList().size(); j++) {
			GeoPostpModel geoPostpModel = ((StepPostp) postp.getStepList().get(j)).getGeoPostpModelList().get(0);
			for (int i = 0; i < geoPostpModel.getPoints().size(); i++) {
				if ((geoPostpModel.getPoints().get(i)).getValues().containsKey(key)) {
					double aux = (Double) (geoPostpModel.getPoints().get(i)).getValue(key);
					if (vMin > aux) {
						vMin = aux;
					}
				}
			}
		}

		for (int j = 0; j < postp.getStepList().size(); j++) {
			GeoPostpModel geoPostpModel = ((StepPostp) postp.getStepList().get(j)).getGeoPostpModelList().get(1);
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
	 * The method return the max gauss value.
	 * @return The max gauss value
	 */
	private double findMaxGaussValue() {
		double vMax = 0;
		if ((this.modelDegenerationMesh.getVerticesList().get(0)).getValues().containsKey(key)) {
			vMax = (Double) (this.modelDegenerationMesh.getVerticesList().get(0)).getValue(key);
		} else {
			vMax = (Double) (this.modelDegenerationMesh.getVerticesList().get(1)).getValue(key);
		}
		for (int i = 0; i < this.modelDegenerationMesh.getVerticesList().size(); i++) {
			if ((this.modelDegenerationMesh.getVerticesList().get(i)).getValues().containsKey(key)) {
				if (vMax < (Double) (this.modelDegenerationMesh.getVerticesList().get(i)).getValue(key)) {
					vMax = (Double) (this.modelDegenerationMesh.getVerticesList().get(i)).getValue(key);
				}
			}
		}
		return vMax;
	}

	/**
	 * The method return the min gauss value.
	 * @return The min gauss value
	 */
	private double findMinGaussValue() {
		double vMin = 0;
		if ((this.modelDegenerationMesh.getVerticesList().get(0)).getValues().containsKey(key)) {
			vMin = (Double) (this.modelDegenerationMesh.getVerticesList().get(0)).getValue(key);
		} else {
			vMin = (Double) (this.modelDegenerationMesh.getVerticesList().get(1)).getValue(key);
		}
		for (int i = 0; i < this.modelDegenerationMesh.getVerticesList().size(); i++) {
			if ((this.modelDegenerationMesh.getVerticesList().get(i)).valuesContainsKey(key)) {
				double aux = (Double) (this.modelDegenerationMesh.getVerticesList().get(i)).getValue(key);
				if (vMin > aux) {
					vMin = aux;
				}
			}
		}
		return vMin;
	}

	/**
	 * The method return the max gauss value.
	 * @return The max gauss value
	 */
	private double findMaxGaussGlobalValue() {
		double vMax = 0;
		if ((this.modelDegenerationMesh.getVerticesList().get(0)).getValues().containsKey(key)) {
			vMax = (Double) (this.modelDegenerationMesh.getVerticesList().get(0)).getValue(key);
		} else {
			vMax = (Double) (this.modelDegenerationMesh.getVerticesList().get(1)).getValue(key);
		}

		PostpModel postp = ((InternalInterfacePostp) ((PostpController) this.view.getController()).getIntFrame()).getPostpModel();
		for (int j = 0; j < postp.getStepList().size(); j++) {
			GeoPostpModel geoPostpModel = ((StepPostp) postp.getStepList().get(j)).getGeoPostpModelList().get(1);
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
	 * The method return the min gauss value.
	 * @return The min gauss value
	 */
	private double findMinGaussGlobalValue() {
		double vMin = 0;
		if ((this.modelDegenerationMesh.getVerticesList().get(0)).getValues().containsKey(key)) {
			vMin = (Double) (this.modelDegenerationMesh.getVerticesList().get(0)).getValue(key);
		} else {
			vMin = (Double) (this.modelDegenerationMesh.getVerticesList().get(1)).getValue(key);
		}

		PostpModel postp = ((InternalInterfacePostp) ((PostpController) this.view.getController()).getIntFrame()).getPostpModel();
		for (int j = 0; j < postp.getStepList().size(); j++) {
			GeoPostpModel geoPostpModel = ((StepPostp) postp.getStepList().get(j)).getGeoPostpModelList().get(1);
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
	 * The method return the max dicontinuos value.
	 * @return The max dicontinuos value
	 */
	@SuppressWarnings("unchecked")
	private double findMaxDiscontinuosGlobalValue() {
		double vMax = 0;
		PostpModel postp = ((InternalInterfacePostp) ((PostpController) this.view.getController()).getIntFrame()).getPostpModel();
		for (int j = 0; j < postp.getStepList().size(); j++) {
			GeoPostpModel geoPostpModel = ((StepPostp) postp.getStepList().get(j)).getGeoPostpModelList().get(0);
			for (int i = 0; i < geoPostpModel.getPatches().size(); i++) {
				if ((geoPostpModel.getPatches().get(i)).getValues().containsKey(key)) {
					ArrayList<Double> temp = (ArrayList<Double>) (geoPostpModel.getPatches().get(i)).getValue(key);
					for (int k = 0; k < temp.size(); k++) {
						double aux = (Double) temp.get(k);
						if (vMax < aux) {
							vMax = aux;
						}
					}
				}
			}
		}
		return vMax;
	}

	/**
	 * The method return the min dicontinuos value.
	 * @return The min dicontinuos value
	 */
	@SuppressWarnings("unchecked")
	private double findMinDiscontinuosGlobalValue() {
		double vMin = 0;
		PostpModel postp = ((InternalInterfacePostp) ((PostpController) this.view.getController()).getIntFrame()).getPostpModel();
		for (int j = 0; j < postp.getStepList().size(); j++) {
			GeoPostpModel geoPostpModel = ((StepPostp) postp.getStepList().get(j)).getGeoPostpModelList().get(0);
			for (int i = 0; i < geoPostpModel.getPatches().size(); i++) {
				if ((geoPostpModel.getPatches().get(i)).getValues().containsKey(key)) {
					ArrayList<Double> temp = (ArrayList<Double>) (geoPostpModel.getPatches().get(i)).getValue(key);
					for (int k = 0; k < temp.size(); k++) {
						double aux = (Double) temp.get(k);
						if (vMin > aux) {
							vMin = aux;
						}
					}
				}
			}
		}
		return vMin;
	}

	/**
	 * The method return the max dicontinuos value.
	 * @return The max dicontinuos value
	 */
	@SuppressWarnings("unchecked")
	private double findMaxDiscontinuosValue() {
		double vMax = 0;
		for (int i = 0; i < this.modelFemMesh.getFacesList().size(); i++) {
			Face face = this.modelFemMesh.getFacesList().get(i);
			for (int j = 0; j < ((ArrayList<Double>) face.getValue(key)).size(); j++) {
				double value = ((ArrayList<Double>) face.getValue(key)).get(j);
				if (vMax < value) {
					vMax = value;
				}
			}
		}

		return vMax;
	}

	/**
	 * The method return the min dicontinuos value.
	 * @return The min dicontinuos value
	 */
	@SuppressWarnings("unchecked")
	private double findMinDiscontinuosValue() {
		double vMin = 0;
		for (int i = 0; i < this.modelFemMesh.getFacesList().size(); i++) {
			Face face = this.modelFemMesh.getFacesList().get(i);
			for (int j = 0; j < ((ArrayList<Double>) face.getValue(key)).size(); j++) {
				double value = ((ArrayList<Double>) face.getValue(key)).get(j);
				if (vMin > value) {
					vMin = value;
				}
			}
		}
		return vMin;
	}

	/**
	 * The method return the max value.
	 * @return The max value
	 */
	private double findMaxValue() {
		double vMax = 0;
		if ((this.modelDegenerationMesh.getVerticesList().get(0)).getValues().containsKey(key)) {
			vMax = (Double) (this.modelDegenerationMesh.getVerticesList().get(0)).getValue(key);
		} else {
			vMax = (Double) (this.modelDegenerationMesh.getVerticesList().get(1)).getValue(key);
		}
		for (int i = 0; i < this.modelDegenerationMesh.getVerticesList().size(); i++) {
			if ((this.modelDegenerationMesh.getVerticesList().get(i)).getValues().containsKey(key)) {
				if (vMax < (Double) (this.modelDegenerationMesh.getVerticesList().get(i)).getValue(key)) {
					vMax = (Double) (this.modelDegenerationMesh.getVerticesList().get(i)).getValue(key);
				}
			}
		}

		for (int i = 0; i < this.modelFemMesh.getVerticesList().size(); i++) {
			if ((this.modelFemMesh.getVerticesList().get(i)).getValues().containsKey(key)) {
				if (vMax < (Double) (this.modelFemMesh.getVerticesList().get(i)).getValue(key)) {
					vMax = (Double) (this.modelFemMesh.getVerticesList().get(i)).getValue(key);
				}
			}
		}

		return vMax;
	}

	/**
	 * The method return the min value.
	 * @return The min value
	 */
	private double findMinValue() {
		double vMin = 0;
		if ((this.modelDegenerationMesh.getVerticesList().get(0)).getValues().containsKey(key)) {
			vMin = (Double) (this.modelDegenerationMesh.getVerticesList().get(0)).getValue(key);
		} else {
			vMin = (Double) (this.modelDegenerationMesh.getVerticesList().get(1)).getValue(key);
		}
		for (int i = 0; i < this.modelDegenerationMesh.getVerticesList().size(); i++) {
			if ((this.modelDegenerationMesh.getVerticesList().get(i)).valuesContainsKey(key)) {
				double aux = (Double) (this.modelDegenerationMesh.getVerticesList().get(i)).getValue(key);
				if (vMin > aux) {
					vMin = aux;
				}
			}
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

	/** {@inheritDoc} */
	@Override
	public void select(Point arg0) {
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
		return ContoursElementResultsComposer.CONTOURS_ELMENTS_RESULTS;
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
		return elementsPlotContoursVisualizable;
	}

	/** {@inheritDoc} */
	@Override
	public void setVisualizable(Visualizable visualizable) {
		this.elementsPlotContoursVisualizable = (ContoursElementsResultsVisualizable) visualizable;
	}

}
