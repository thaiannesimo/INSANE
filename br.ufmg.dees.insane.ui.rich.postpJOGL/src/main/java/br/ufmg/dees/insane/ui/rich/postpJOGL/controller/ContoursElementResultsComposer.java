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

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.jogl.IViewJOGL;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Solid;
import br.ufmg.dees.insane.ui.rich.postpJOGL.Contour;
import br.ufmg.dees.insane.ui.rich.postpJOGL.ContourCalculator;
import br.ufmg.dees.insane.ui.rich.postpJOGL.view.ContoursElementsResultsVisualizable;
import br.ufmg.dees.insane.ui.rich.postpJOGL.view.PostpViewStateJOGL;
import br.ufmg.dees.insane.ui.rich.postpJOGL.view.ScaleColorsVisualizable;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * The class compose the contours of elements results.
 * @author Samuel Silva Penna
 * @since December 2008
 */
public class ContoursElementResultsComposer implements Composable {

	private IViewJOGL view;
	public static final String CONTOURS_ELMENTS_RESULTS = "CONTOURS_ELMENTS_RESULTS";
	private HalfEdgeDataStructure modelFemMesh;
	private String key = "";
	private LinkedList<Double> resLimits = new LinkedList<Double>();
	private ArrayList<LinkedList<Contour>> contours = new ArrayList<LinkedList<Contour>>();
	private PostpViewStateJOGL postpViewState;
	private ContoursElementsResultsVisualizable elementsPlotContoursVisualizable;
	private ScaleColorsVisualizable scaleColorsVisualizable;

	// private GeometricTransformation geoTransform;

	/**
	 * The Constructor method for this class.
	 */
	public ContoursElementResultsComposer() {

	}

	/**
	 * The Constructor method for this class.
	 * @param view The view.
	 * @param modelFemMesh The model mesh.
	 */
	public ContoursElementResultsComposer(IViewJOGL view, HalfEdgeDataStructure modelFemMesh) {
		this.view = view;
		this.postpViewState = ((PostpViewStateJOGL) view.getViewStateJOGL());
		this.scaleColorsVisualizable = ((PostpViewStateJOGL) view.getViewStateJOGL()).getScaleColorsViewState();
		this.elementsPlotContoursVisualizable = ((PostpViewStateJOGL) view.getViewStateJOGL()).getElementsPlotContoursViewState();
		this.modelFemMesh = modelFemMesh;
	}

	/** {@inheritDoc} */
	public void compose() {
//		if (this.elementsPlotContoursVisualizable.isOn() && !this.view.getViewStateJOGL().isInAction()) {
//			if (this.elementsPlotContoursVisualizable.isContourOnOff()) {
//				this.key = this.elementsPlotContoursVisualizable.getKeyValue();
//				if (this.elementsPlotContoursVisualizable.isTriangulateWithNodesOnOff()) {
//					contoursElementResultsCompose();
//				}
//				if (this.elementsPlotContoursVisualizable.isTriangulateOnOff()) {
//					contoursGaussResultsCompose();
//				}
//				if (this.elementsPlotContoursVisualizable.isNodalContoursOn()) {
//					contoursNodeResultsCompose();
//				}
//			}
//		}
		if (this.elementsPlotContoursVisualizable.isContourOnOff() && !this.view.getViewStateJOGL().isInAction()) {
			if (this.elementsPlotContoursVisualizable.isOn()) {
				this.key = this.elementsPlotContoursVisualizable.getKeyValue();
				contourElementsDiscontinuousCompose();
			}
		}
	}
	
	/**
	 * The method compose the elements contours discontinuous results.
	 */
	@SuppressWarnings("unchecked")
	private void contourElementsDiscontinuousCompose() {
		contours = new ArrayList<LinkedList<Contour>>();
		LinkedList<Face> polygons = new LinkedList<Face>();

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
		
		this.scaleColorsVisualizable.setScaleMax(max);
		this.scaleColorsVisualizable.setScaleMin(min);
		
		if (this.scaleColorsVisualizable.getSpecifiedMax() != null) {
			if (max > this.scaleColorsVisualizable.getSpecifiedMax()) {
				max = this.scaleColorsVisualizable.getSpecifiedMax();
			}
		}
		if (this.scaleColorsVisualizable.getSpecifiedMin() != null) {
			if (min < this.scaleColorsVisualizable.getSpecifiedMin()) {
				min = this.scaleColorsVisualizable.getSpecifiedMin();
			}
		}

		for (int i = 0; i < modelFemMesh.getSolidsList().size(); i++) {
			Solid solid = modelFemMesh.getSolidsList().get(i);
			polygons = solid.getFacesList();
			
			for (int k = 0; k < polygons.size(); k++) {
				Face t = polygons.get(k);
				
				boolean isLine = false;
				String aux = (String) solid.getValue("AnalysisModel");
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
				
				Loop loop = t.getLoopList().get(0);
				ContourCalculator.setDigits(((PostpViewStateJOGL) this.view.getViewStateJOGL()).getFracDigits());
				ContourCalculator calc = new ContourCalculator(this.scaleColorsVisualizable.getColorsPalette(), max, min, isLine);
				resLimits = calc.getRespLimits();
				for (int j = 0; j < loop.getHalfEdgeList().size(); j++) {
					HalfEdge he = loop.getHalfEdgeList().get(j);
					calc.addVertex(he.getVertex().getCoords(), ((ArrayList<Double>) solid.getValue(key)).get(j));
				}
				calc.end();
				LinkedList<Contour> contoursList = new LinkedList<Contour>();
				contoursList = calc.getContoursMap();
				contours.add(contoursList);
			}
		}
		((PostpJOGLController) ((IViewJOGL) this.view).getControllerJOGL()).setResLimits(resLimits);
	}

//	/**
//	 * Compute the contours values of node results for elements values.
//	 */
//	private void contoursNodeResultsCompose() {
//		contours = new ArrayList<LinkedList<Contour>>();
//		LinkedList<Face> faces = new LinkedList<Face>();
//		faces = modelFemMesh.getFacesList();
//		double min;
//		double max;
//
//		if (this.postpViewState.getScaleColorsViewState().isCurrentStep()) {
//			min = this.findMinNodeValue();
//			max = this.findMaxNodeValue();
//		} else if (this.postpViewState.getScaleColorsViewState().isAllSteps()) {
//			min = this.findMinNodeValueGlobal();
//			max = this.findMaxNodeValueGlobal();
//		} else {
//			min = this.findMinNodeValue();
//			max = this.findMaxNodeValue();
//		}
//
//		for (int k = 0; k < faces.size(); k++) {
//			Face t = faces.get(k);
//			Loop loop = t.getLoopList().get(0);
//			ContourCalculator.setDigits(((PostpViewStateJOGL) this.view.getViewStateJOGL()).getFracDigits());
//			ContourCalculator calc = new ContourCalculator(scaleColorsVisualizable.getColorsPalette(), max, min);
//			this.resLimits = calc.getRespLimits();
//			for (int j = 0; j < loop.getHalfEdgeList().size(); j++) {
//				HalfEdge he = loop.getHalfEdgeList().get(j);
//				calc.addVertex(he.getVertex().getCoords(), (Double) he.getVertex().getValue(key));
//			}
//			calc.end();
//			LinkedList<Contour> contoursList = new LinkedList<Contour>();
//			contoursList = calc.getContoursMap();
//			contours.add(contoursList);
//		}
//		((PostpJOGLController) ((IViewJOGL) this.view).getControllerJOGL()).setResLimits(resLimits);
//	}
//
//	/**
//	 * Compute the contours values of Gauss results for elements values.
//	 */
//	private void contoursGaussResultsCompose() {
//		contours = new ArrayList<LinkedList<Contour>>();
//		// creating a polygon list
//		this.triangulateGaussPoints();
//		LinkedList<Face> facesTriangle = new LinkedList<Face>();
//
//		double min;
//		double max;
//
//		if (this.postpViewState.getScaleColorsViewState().isCurrentStep()) {
//			min = this.findMinGaussValue();
//			max = this.findMaxGaussValue();
//		} else if (this.postpViewState.getScaleColorsViewState().isAllSteps()) {
//			min = this.findMinGaussGlobalValue();
//			max = this.findMaxGaussGlobalValue();
//		} else {
//			min = this.findMinGaussValue();
//			max = this.findMaxGaussValue();
//		}
//
//		for (int i = 0; i < this.trianglesHalfEdgesList.size(); i++) {
//			HalfEdgeDataStructure triangulation = trianglesHalfEdgesList.get(i);
//			facesTriangle = triangulation.getFacesList();
//			for (int k = 0; k < facesTriangle.size(); k++) {
//				Face t = facesTriangle.get(k);
//				Loop loop = t.getLoopList().get(0);
//				ContourCalculator.setDigits(((PostpViewStateJOGL) this.view.getViewStateJOGL()).getFracDigits());
//				ContourCalculator calc = new ContourCalculator(this.scaleColorsVisualizable.getColorsPalette(), max, min);
//				this.resLimits = calc.getRespLimits();
//				for (int j = 0; j < loop.getHalfEdgeList().size(); j++) {
//					HalfEdge he = loop.getHalfEdgeList().get(j);
//					calc.addVertex(he.getVertex().getCoords(), (Double) he.getVertex().getValue(key));
//				}
//				calc.end();
//				LinkedList<Contour> contoursList = new LinkedList<Contour>();
//				contoursList = calc.getContoursMap();
//				contours.add(contoursList);
//			}
//			((PostpJOGLController) ((IViewJOGL) this.view).getControllerJOGL()).setResLimits(resLimits);
//		}
//	}
//
//	/**
//	 * Compute the contours values of node and Gauss results for elements values.
//	 */
//	private void contoursElementResultsCompose() {
//		contours = new ArrayList<LinkedList<Contour>>();
//		// creating a polygon list
//		this.triangulate();
//		LinkedList<Face> facesTriangle = new LinkedList<Face>();
//
//		double min;
//		double max;
//
//		if (this.postpViewState.getScaleColorsViewState().isCurrentStep()) {
//			min = this.findMinValue();
//			max = this.findMaxValue();
//		} else if (this.postpViewState.getScaleColorsViewState().isAllSteps()) {
//			min = this.findMinValueGlobal();
//			max = this.findMaxValueGlobal();
//		} else {
//			min = this.findMinValue();
//			max = this.findMaxValue();
//		}
//
//		for (int i = 0; i < this.trianglesHalfEdgesList.size(); i++) {
//			HalfEdgeDataStructure triangulation = trianglesHalfEdgesList.get(i);
//			facesTriangle = triangulation.getFacesList();
//			for (int k = 0; k < facesTriangle.size(); k++) {
//				Face t = facesTriangle.get(k);
//				Loop loop = t.getLoopList().get(0);
//				ContourCalculator.setDigits(((PostpViewStateJOGL) this.view.getViewStateJOGL()).getFracDigits());
//				ContourCalculator calc = new ContourCalculator(this.scaleColorsVisualizable.getColorsPalette(), max, min);
//				this.resLimits = calc.getRespLimits();
//				for (int j = 0; j < loop.getHalfEdgeList().size(); j++) {
//					HalfEdge he = loop.getHalfEdgeList().get(j);
//					calc.addVertex(he.getVertex().getCoords(), (Double) he.getVertex().getValue(key));
//				}
//				calc.end();
//				LinkedList<Contour> contoursList = new LinkedList<Contour>();
//				contoursList = calc.getContoursMap();
//				contours.add(contoursList);
//			}
//			((PostpJOGLController) ((IViewJOGL) this.view).getControllerJOGL()).setResLimits(resLimits);
//		}
//	}
//
//
//	/**
//	 * The method create a triangles mesh (gauss and nodes points).
//	 */
//	public void triangulate() {
//		trianglesHalfEdgesList = new LinkedList<HalfEdgeDataStructure>();
//		NumberFormat f;
//		f = NumberFormat.getNumberInstance(Locale.UK);
//		f.setMaximumFractionDigits(5);
//		HalfEdgeDataStructure fem = modelFemMesh;
//		HalfEdgeDataStructure gauss = modelDegenerationMesh;
//		LinkedList<Face> faces = modelFemMesh.getFacesList();
//		for (int i = 0; i < faces.size(); i++) {
//			LinkedList<Vertex> vertices = new LinkedList<Vertex>();
//			// adding the first vertex of fem mesh of this face i.
//			Face faceFem = new Face((fem.getFacesList().get(i)).getId(), (fem.getFacesList().get(i)).getLoopList().get(0));
//			Vertex vertexAuxFem = fem.getVerticesFace(faceFem).get(0);
//			IPoint3d pfem = new IPoint3d(new Double(f.format((vertexAuxFem).getCoords().getX())), new Double(f.format((vertexAuxFem).getCoords().getY())), new Double(f.format((vertexAuxFem).getCoords().getZ())));
//			Vertex vfem = new Vertex(vertexAuxFem.getId(), pfem);
//			vfem.setValues((vertexAuxFem).getValues());
//			vertices.add(vfem);
//
//			// adding the first vertex of gauss mesh of this face i.
//			Face faceGauss = new Face((gauss.getFacesList().get(i)).getId(), (gauss.getFacesList().get(i)).getLoopList().get(0));
//			Vertex vertexAuxGauss = gauss.getVerticesFace(faceGauss).get(gauss.getVerticesFace(faceGauss).size() - 1);
//			IPoint3d pGauss = new IPoint3d(new Double(f.format((vertexAuxGauss).getCoords().getX())), new Double(f.format((vertexAuxGauss).getCoords().getY())), new Double(f.format((vertexAuxGauss).getCoords().getZ())));
//			Vertex vgauss = new Vertex(vertexAuxGauss.getId(), pGauss);
//			vgauss.setValues((vertexAuxGauss).getValues());
//			vertices.add(vgauss);
//
//			// adding the others vertices of the fem mesh
//			Face face = fem.getFacesList().get(i);
//			for (int j = 1; j < fem.getVerticesFace(face).size(); j++) {
//				LinkedList<Vertex> aux = new LinkedList<Vertex>();
//				aux = fem.getVerticesFace(face);
//				IPoint3d p = new IPoint3d(new Double(f.format((aux.get(j)).getCoords().getX())), new Double(f.format((aux.get(j)).getCoords().getY())), new Double(f.format((aux.get(j)).getCoords().getZ())));
//				Vertex v = new Vertex((aux.get(j)).getId(), p);
//				v.setValues((aux.get(j)).getValues());
//				vertices.add(v);
//			}
//
//			// adding the others vertices of the gauss mesh
//			face = gauss.getFacesList().get(i);
//			for (int j = 0; j < gauss.getVerticesFace(face).size() - 1; j++) {
//				LinkedList<Vertex> aux = new LinkedList<Vertex>();
//				aux = fem.getVerticesFace(face);
//				IPoint3d p = new IPoint3d(new Double(f.format((aux.get(j)).getCoords().getX())), new Double(f.format((aux.get(j)).getCoords().getY())), new Double(f.format((aux.get(j)).getCoords().getZ())));
//				Vertex v = new Vertex((aux.get(j)).getId(), p);
//				v.setValues((aux.get(j)).getValues());
//				vertices.add(v);
//			}
//			Delaunay del = new Delaunay(vertices);
//			del.compute();
//			trianglesHalfEdgesList.add(del.fillHalfEdge());
//		}
//	}
//
//	/**
//	 * The method create a triangles mesh only in gauss points of each element.
//	 */
//	public void triangulateGaussPoints() {
//		trianglesHalfEdgesList = new LinkedList<HalfEdgeDataStructure>();
//		NumberFormat f;
//		f = NumberFormat.getNumberInstance(Locale.UK);
//		f.setMaximumFractionDigits(5);
//		HalfEdgeDataStructure fem = modelFemMesh;
//		HalfEdgeDataStructure gauss = modelDegenerationMesh;
//		LinkedList<Face> faces = modelFemMesh.getFacesList();
//		for (int i = 0; i < faces.size(); i++) {
//			LinkedList<Vertex> vertices = new LinkedList<Vertex>();
//			// adding the first vertex of gauss mesh of this face i.
//			Face faceGauss = new Face((gauss.getFacesList().get(i)).getId(), (gauss.getFacesList().get(i)).getLoopList().get(0));
//			Vertex vertexAuxGauss = gauss.getVerticesFace(faceGauss).get(gauss.getVerticesFace(faceGauss).size() - 1);
//			IPoint3d pGauss = new IPoint3d(new Double(f.format((vertexAuxGauss).getCoords().getX())), new Double(f.format((vertexAuxGauss).getCoords().getY())), new Double(f.format((vertexAuxGauss).getCoords().getZ())));
//			Vertex vgauss = new Vertex(vertexAuxGauss.getId(), pGauss);
//			vgauss.setValues((vertexAuxGauss).getValues());
//			vertices.add(vgauss);
//
//			// adding the others vertices of the gauss mesh
//			Face face = gauss.getFacesList().get(i);
//			for (int j = 0; j < gauss.getVerticesFace(face).size() - 1; j++) {
//				LinkedList<Vertex> aux = new LinkedList<Vertex>();
//				aux = fem.getVerticesFace(face);
//				IPoint3d p = new IPoint3d(new Double(f.format((aux.get(j)).getCoords().getX())), new Double(f.format((aux.get(j)).getCoords().getY())), new Double(f.format((aux.get(j)).getCoords().getZ())));
//				Vertex v = new Vertex((aux.get(j)).getId(), p);
//				v.setValues((aux.get(j)).getValues());
//				vertices.add(v);
//			}
//			Delaunay del = new Delaunay(vertices);
//			del.compute();
//			trianglesHalfEdgesList.add(del.fillHalfEdge());
//		}
//	}

	/** {@inheritDoc} */
	public void display(GLAutoDrawable drawable) {
		GL gl = drawable.getGL();
		if (!this.view.getViewStateJOGL().isInAction()) {
			if (this.elementsPlotContoursVisualizable.isOn()) {
//				if (this.elementsPlotContoursVisualizable.isContourOnOff()) {
//					drawContours(gl);
//				}
//				if (this.elementsPlotContoursVisualizable.isDiscontinuosContourOnOff()) {
					drawDiscontinuousContours(gl);
//				}
			}
		}
	}

//	/**
//	 * @param gl jogl Graphic library.
//	 */
//	private void drawContours(GL gl) {
//
//		// IMatrix m = geoTransform.getMatrix();
//		for (int k = 0; k < this.contours.size(); k++) {
//			LinkedList<Contour> contoursList = new LinkedList<Contour>();
//			contoursList = this.contours.get(k);
//			float inc = 1.0f;
//			// This "for" is in regressive way
//			for (int j = (contoursList.size() - 2); j > 0; j--) {
//				Contour contour = contoursList.get(j - 1);
//				Color color = (this.scaleColorsVisualizable.getColorsPalette().get(j - 1));
//
//				gl.glPolygonMode(GL.GL_FRONT_AND_BACK, GL.GL_FILL);
//				gl.glEnable(GL.GL_POLYGON_OFFSET_FILL);
//				gl.glPolygonOffset(inc, inc);
//				
//				gl.glBegin(GL.GL_POLYGON);
//				float[] colorsB = new float[3];
//				color.getRGBColorComponents(colorsB);
//				gl.glColor3f(colorsB[0], colorsB[1], colorsB[2]);
//				for (int i = 0; i < contour.getContoursVertices().size(); i++) {
//					IPoint3d p = contour.getContoursVertices().get(i);
//					gl.glVertex3d(p.getX(), p.getY(), p.getZ());
//				}
//				gl.glEnd();
//				gl.glFlush();
//				gl.glDisable(GL.GL_POLYGON_OFFSET_FILL);
//				inc -= 0.01;
//			}
//		}
//
//		if (this.elementsPlotContoursVisualizable.isTriangleMeshOn() && !this.postpViewState.isInAction()) {
//			drawTriangulation(gl);
//		}
//	}

	/**
	 * @param gl jogl Graphic library.
	 */
	private void drawDiscontinuousContours(GL gl) {
		for (int k = 0; k < this.contours.size(); k++) {
			LinkedList<Contour> contoursList = new LinkedList<Contour>();
			contoursList = this.contours.get(k);
			float inc = 1.0f;
			// This "for" is in regressive way
			for (int j = (contoursList.size() - 2); j > 0; j--) {
				Contour contour = contoursList.get(j - 1);
				Color color = (this.scaleColorsVisualizable.getColorsPalette().get(j - 1));

				gl.glPolygonMode(GL.GL_FRONT_AND_BACK, GL.GL_FILL);
				gl.glEnable(GL.GL_POLYGON_OFFSET_FILL);
				gl.glPolygonOffset(inc, inc);
				
				gl.glBegin(GL.GL_POLYGON);
				float[] colorsB = new float[3];
				color.getRGBColorComponents(colorsB);
				gl.glColor3f(colorsB[0], colorsB[1], colorsB[2]);
				for (int i = 0; i < contour.getContoursVertices().size(); i++) {
					IPoint3d p = contour.getContoursVertices().get(i);
					gl.glVertex3d(p.getX(), p.getY(), p.getZ());
				}
				gl.glEnd();
				gl.glFlush();
				gl.glDisable(GL.GL_POLYGON_OFFSET_FILL);
				inc -= 0.01;
			}
			
			// This "for" is in regressive way
			// Unidimensional Faces
			for (int j = (contoursList.size() - 2); j > 0; j--) {
				Contour contour = contoursList.get(j - 1);
				if (contour.isLine()) {
					Color color = (this.scaleColorsVisualizable.getColorsPalette().get(j - 1));

					gl.glPolygonMode(GL.GL_FRONT_AND_BACK, GL.GL_FILL);
					gl.glEnable(GL.GL_POLYGON_OFFSET_FILL);
					gl.glPolygonOffset(inc, inc);
					gl.glLineWidth(((PostpViewStateJOGL) this.view.getViewStateJOGL()).getRangeWidth());
					gl.glBegin(GL.GL_LINES);
					float[] colorsB = new float[3];
					color.getRGBColorComponents(colorsB);
					gl.glColor3f(colorsB[0], colorsB[1], colorsB[2]);

					for (int i = 0; i < contour.getContoursVertices().size(); i++) {
						IPoint3d p = contour.getContoursVertices().get(i);
						gl.glVertex3d(p.getX(), p.getY(), p.getZ());
					}
					gl.glEnd();
					gl.glFlush();
					gl.glDisable(GL.GL_POLYGON_OFFSET_FILL);
					inc -= 0.01;
				}
			}
		}
	}

//	/**
//	 * @param gl jogl Graphic library.
//	 */
//	private synchronized void drawTriangulation(GL gl) {
//		LinkedList<Face> tfaces = new LinkedList<Face>();
//		LinkedList<Vertex> verticesList = new LinkedList<Vertex>();
//		// Drawing the faces
//		ArrayList<IPoint3d> facePoints = new ArrayList<IPoint3d>();
//		int cont = 0;
//		for (int i = 0; i < trianglesHalfEdgesList.size(); i++) {
//			HalfEdgeDataStructure triangulation = trianglesHalfEdgesList.get(i);
//			tfaces = triangulation.getFacesList();
//			for (int k = 0; k < tfaces.size(); k++) {
//				verticesList = new LinkedList<Vertex>();
//				verticesList = triangulation.getVerticesFace(tfaces.get(k));
//				facePoints = new ArrayList<IPoint3d>();
//				for (int j = 0; j < verticesList.size(); j++) {
//					facePoints.add(verticesList.get(j).getCoords());
//				}
//				// FaceDraw face = new FaceDraw(facePoints, this.view, tfaces.get(k));
//				// face.setFillType((byte) 1);
//				// face.setFillOn(false);
//				// face.setBoundaryOn(true);
//				// g.setStroke(new BasicStroke((float) 2.0, BasicStroke.CAP_ROUND,
//				// BasicStroke.JOIN_ROUND));
//				// face.draw(g);
//				cont++;
//				if (cont == 36) {
//					cont = 0;
//				}
//			}
//		}
//	}
//
//	/**
//	 * The method return the max node value.
//	 * @return The max node value
//	 */
//	private double findMaxNodeValue() {
//		double vMax = 0;
//		if ((this.modelFemMesh.getVerticesList().get(0)).getValues().containsKey(key)) {
//			vMax = (Double) (this.modelFemMesh.getVerticesList().get(0)).getValue(key);
//		} else {
//			vMax = (Double) (this.modelFemMesh.getVerticesList().get(1)).getValue(key);
//		}
//		for (int i = 0; i < this.modelFemMesh.getVerticesList().size(); i++) {
//			if ((this.modelFemMesh.getVerticesList().get(i)).valuesContainsKey(key)) {
//				double aux = (Double) (this.modelFemMesh.getVerticesList().get(i)).getValue(key);
//				if (vMax < aux) {
//					vMax = aux;
//				}
//			}
//		}
//		return vMax;
//	}
//
//	/**
//	 * The method return the min node value.
//	 * @return The min node value
//	 */
//	private double findMinNodeValue() {
//		double vMin = 0;
//		if ((this.modelFemMesh.getVerticesList().get(0)).getValues().containsKey(key)) {
//			vMin = (Double) (this.modelFemMesh.getVerticesList().get(0)).getValue(key);
//		} else {
//			vMin = (Double) (this.modelFemMesh.getVerticesList().get(1)).getValue(key);
//		}
//		for (int i = 0; i < this.modelFemMesh.getVerticesList().size(); i++) {
//			if ((this.modelFemMesh.getVerticesList().get(i)).valuesContainsKey(key)) {
//				double aux = (Double) (this.modelFemMesh.getVerticesList().get(i)).getValue(key);
//				if (vMin > aux) {
//					vMin = aux;
//				}
//			}
//		}
//		return vMin;
//	}
// 
//	/**
//	 * The method return the max node value.
//	 * @return The max node Value.
//	 */
//	private double findMaxNodeValueGlobal() {
//		double vMax = 0;
//		if ((this.modelFemMesh.getVerticesList().get(0)).getValues().containsKey(key)) {
//			vMax = (Double) (this.modelFemMesh.getVerticesList().get(0)).getValue(key);
//		} else {
//			vMax = (Double) (this.modelFemMesh.getVerticesList().get(1)).getValue(key);
//		}
//
//		PostpModel postp = (((PostpJOGLController) ((IViewJOGL) this.view).getControllerJOGL()).getIntFrame()).getPostpModel();
//		for (int j = 0; j < postp.getStepList().size(); j++) {
//			GeoPostpModel geoPostpModel = (postp.getStepList().get(j)).getGeoPostpModelList().get(0);
//			for (int i = 0; i < geoPostpModel.getPoints().size(); i++) {
//				if ((geoPostpModel.getPoints().get(i)).getValues().containsKey(key)) {
//					double aux = (Double) (geoPostpModel.getPoints().get(i)).getValue(key);
//					if (vMax < aux) {
//						vMax = aux;
//					}
//				}
//			}
//
//		}
//		return vMax;
//	}
//
//	/**
//	 * The method return the min node value.
//	 * @return The min node Value.
//	 */
//	private double findMinNodeValueGlobal() {
//		double vMin = 0;
//		if ((this.modelFemMesh.getVerticesList().get(0)).getValues().containsKey(key)) {
//			vMin = (Double) (this.modelFemMesh.getVerticesList().get(0)).getValue(key);
//		} else {
//			vMin = (Double) (this.modelFemMesh.getVerticesList().get(1)).getValue(key);
//		}
//
//		PostpModel postp = (((PostpJOGLController) ((IViewJOGL) this.view).getControllerJOGL()).getIntFrame()).getPostpModel();
//		for (int j = 0; j < postp.getStepList().size(); j++) {
//			GeoPostpModel geoPostpModel = (postp.getStepList().get(j)).getGeoPostpModelList().get(0);
//			for (int i = 0; i < geoPostpModel.getPoints().size(); i++) {
//				if ((geoPostpModel.getPoints().get(i)).getValues().containsKey(key)) {
//					double aux = (Double) (geoPostpModel.getPoints().get(i)).getValue(key);
//					if (vMin > aux) {
//						vMin = aux;
//					}
//				}
//			}
//		}
//		return vMin;
//	}
//
//	/**
//	 * The method return the max node value.
//	 * @return The max node value
//	 */
//	private double findMaxValueGlobal() {
//		double vMax = 0;
//		if ((this.modelFemMesh.getVerticesList().get(0)).getValues().containsKey(key)) {
//			vMax = (Double) (this.modelFemMesh.getVerticesList().get(0)).getValue(key);
//		} else {
//			vMax = (Double) (this.modelFemMesh.getVerticesList().get(1)).getValue(key);
//		}
//
//		PostpModel postp = (((PostpJOGLController) ((IViewJOGL) this.view).getControllerJOGL()).getIntFrame()).getPostpModel();
//
//		for (int j = 0; j < postp.getStepList().size(); j++) {
//			GeoPostpModel geoPostpModel = (postp.getStepList().get(j)).getGeoPostpModelList().get(0);
//			for (int i = 0; i < geoPostpModel.getPoints().size(); i++) {
//				if ((geoPostpModel.getPoints().get(i)).getValues().containsKey(key)) {
//					double aux = (Double) (geoPostpModel.getPoints().get(i)).getValue(key);
//					if (vMax < aux) {
//						vMax = aux;
//					}
//				}
//			}
//		}
//
//		for (int j = 0; j < postp.getStepList().size(); j++) {
//			GeoPostpModel geoPostpModel = (postp.getStepList().get(j)).getGeoPostpModelList().get(1);
//			for (int i = 0; i < geoPostpModel.getPoints().size(); i++) {
//				if ((geoPostpModel.getPoints().get(i)).getValues().containsKey(key)) {
//					double aux = (Double) (geoPostpModel.getPoints().get(i)).getValue(key);
//					if (vMax < aux) {
//						vMax = aux;
//					}
//				}
//			}
//		}
//
//		// for (int i = 0; i < this.modelFemMesh.getVerticesList().size(); i++) {
//		// if ((this.modelFemMesh.getVerticesList().get(i)).valuesContainsKey(key)) {
//		// double aux = (Double) (this.modelFemMesh.getVerticesList().get(i)).getValue(key);
//		// if (vMax < aux) {
//		// vMax = aux;
//		// }
//		// }
//		// }
//		return vMax;
//	}
//
//	/**
//	 * The method return the min node value.
//	 * @return The min node value
//	 */
//	private double findMinValueGlobal() {
//		double vMin = 0;
//		if ((this.modelFemMesh.getVerticesList().get(0)).getValues().containsKey(key)) {
//			vMin = (Double) (this.modelFemMesh.getVerticesList().get(0)).getValue(key);
//		} else {
//			vMin = (Double) (this.modelFemMesh.getVerticesList().get(1)).getValue(key);
//		}
//
//		PostpModel postp = (((PostpJOGLController) ((IViewJOGL) this.view).getControllerJOGL()).getIntFrame()).getPostpModel();
//		for (int j = 0; j < postp.getStepList().size(); j++) {
//			GeoPostpModel geoPostpModel = (postp.getStepList().get(j)).getGeoPostpModelList().get(0);
//			for (int i = 0; i < geoPostpModel.getPoints().size(); i++) {
//				if ((geoPostpModel.getPoints().get(i)).getValues().containsKey(key)) {
//					double aux = (Double) (geoPostpModel.getPoints().get(i)).getValue(key);
//					if (vMin > aux) {
//						vMin = aux;
//					}
//				}
//			}
//		}
//
//		for (int j = 0; j < postp.getStepList().size(); j++) {
//			GeoPostpModel geoPostpModel = (postp.getStepList().get(j)).getGeoPostpModelList().get(1);
//			for (int i = 0; i < geoPostpModel.getPoints().size(); i++) {
//				if ((geoPostpModel.getPoints().get(i)).getValues().containsKey(key)) {
//					double aux = (Double) (geoPostpModel.getPoints().get(i)).getValue(key);
//					if (vMin > aux) {
//						vMin = aux;
//					}
//				}
//			}
//		}
//		return vMin;
//	}
//
//	/**
//	 * The method return the max gauss value.
//	 * @return The max gauss value
//	 */
//	private double findMaxGaussValue() {
//		double vMax = 0;
//		if ((this.modelDegenerationMesh.getVerticesList().get(0)).getValues().containsKey(key)) {
//			vMax = (Double) (this.modelDegenerationMesh.getVerticesList().get(0)).getValue(key);
//		} else {
//			vMax = (Double) (this.modelDegenerationMesh.getVerticesList().get(1)).getValue(key);
//		}
//		for (int i = 0; i < this.modelDegenerationMesh.getVerticesList().size(); i++) {
//			if ((this.modelDegenerationMesh.getVerticesList().get(i)).getValues().containsKey(key)) {
//				if (vMax < (Double) (this.modelDegenerationMesh.getVerticesList().get(i)).getValue(key)) {
//					vMax = (Double) (this.modelDegenerationMesh.getVerticesList().get(i)).getValue(key);
//				}
//			}
//		}
//		return vMax;
//	}
//
//	/**
//	 * The method return the min gauss value.
//	 * @return The min gauss value
//	 */
//	private double findMinGaussValue() {
//		double vMin = 0;
//		if ((this.modelDegenerationMesh.getVerticesList().get(0)).getValues().containsKey(key)) {
//			vMin = (Double) (this.modelDegenerationMesh.getVerticesList().get(0)).getValue(key);
//		} else {
//			vMin = (Double) (this.modelDegenerationMesh.getVerticesList().get(1)).getValue(key);
//		}
//		for (int i = 0; i < this.modelDegenerationMesh.getVerticesList().size(); i++) {
//			if ((this.modelDegenerationMesh.getVerticesList().get(i)).valuesContainsKey(key)) {
//				double aux = (Double) (this.modelDegenerationMesh.getVerticesList().get(i)).getValue(key);
//				if (vMin > aux) {
//					vMin = aux;
//				}
//			}
//		}
//		return vMin;
//	}
//
//	/**
//	 * The method return the max gauss value.
//	 * @return The max gauss value
//	 */
//	private double findMaxGaussGlobalValue() {
//		double vMax = 0;
//		if ((this.modelDegenerationMesh.getVerticesList().get(0)).getValues().containsKey(key)) {
//			vMax = (Double) (this.modelDegenerationMesh.getVerticesList().get(0)).getValue(key);
//		} else {
//			vMax = (Double) (this.modelDegenerationMesh.getVerticesList().get(1)).getValue(key);
//		}
//		PostpModel postp = (((PostpJOGLController) ((IViewJOGL) this.view).getControllerJOGL()).getIntFrame()).getPostpModel();
//		for (int j = 0; j < postp.getStepList().size(); j++) {
//			GeoPostpModel geoPostpModel = (postp.getStepList().get(j)).getGeoPostpModelList().get(1);
//			for (int i = 0; i < geoPostpModel.getPoints().size(); i++) {
//				if ((geoPostpModel.getPoints().get(i)).getValues().containsKey(key)) {
//					double aux = (Double) (geoPostpModel.getPoints().get(i)).getValue(key);
//					if (vMax < aux) {
//						vMax = aux;
//					}
//				}
//			}
//		}
//		return vMax;
//	}
//
//	/**
//	 * The method return the min gauss value.
//	 * @return The min gauss value
//	 */
//	private double findMinGaussGlobalValue() {
//		double vMin = 0;
//		if ((this.modelDegenerationMesh.getVerticesList().get(0)).getValues().containsKey(key)) {
//			vMin = (Double) (this.modelDegenerationMesh.getVerticesList().get(0)).getValue(key);
//		} else {
//			vMin = (Double) (this.modelDegenerationMesh.getVerticesList().get(1)).getValue(key);
//		}
//		PostpModel postp = (((PostpJOGLController) ((IViewJOGL) this.view).getControllerJOGL()).getIntFrame()).getPostpModel();
//		for (int j = 0; j < postp.getStepList().size(); j++) {
//			GeoPostpModel geoPostpModel = (postp.getStepList().get(j)).getGeoPostpModelList().get(1);
//			for (int i = 0; i < geoPostpModel.getPoints().size(); i++) {
//				if ((geoPostpModel.getPoints().get(i)).getValues().containsKey(key)) {
//					double aux = (Double) (geoPostpModel.getPoints().get(i)).getValue(key);
//					if (vMin > aux) {
//						vMin = aux;
//					}
//				}
//			}
//		}
//		return vMin;
//	}
//
//	/**
//	 * The method return the max value.
//	 * @return The max value
//	 */
//	private double findMaxValue() {
//		double vMax = 0;
//		if ((this.modelDegenerationMesh.getVerticesList().get(0)).getValues().containsKey(key)) {
//			vMax = (Double) (this.modelDegenerationMesh.getVerticesList().get(0)).getValue(key);
//		} else {
//			vMax = (Double) (this.modelDegenerationMesh.getVerticesList().get(1)).getValue(key);
//		}
//		for (int i = 0; i < this.modelDegenerationMesh.getVerticesList().size(); i++) {
//			if ((this.modelDegenerationMesh.getVerticesList().get(i)).getValues().containsKey(key)) {
//				if (vMax < (Double) (this.modelDegenerationMesh.getVerticesList().get(i)).getValue(key)) {
//					vMax = (Double) (this.modelDegenerationMesh.getVerticesList().get(i)).getValue(key);
//				}
//			}
//		}
//
//		for (int i = 0; i < this.modelFemMesh.getVerticesList().size(); i++) {
//			if ((this.modelFemMesh.getVerticesList().get(i)).getValues().containsKey(key)) {
//				if (vMax < (Double) (this.modelFemMesh.getVerticesList().get(i)).getValue(key)) {
//					vMax = (Double) (this.modelFemMesh.getVerticesList().get(i)).getValue(key);
//				}
//			}
//		}
//		return vMax;
//	}
//
//	/**
//	 * The method return the min value.
//	 * @return The min value
//	 */
//	private double findMinValue() {
//		double vMin = 0;
//		if ((this.modelDegenerationMesh.getVerticesList().get(0)).getValues().containsKey(key)) {
//			vMin = (Double) (this.modelDegenerationMesh.getVerticesList().get(0)).getValue(key);
//		} else {
//			vMin = (Double) (this.modelDegenerationMesh.getVerticesList().get(1)).getValue(key);
//		}
//		for (int i = 0; i < this.modelDegenerationMesh.getVerticesList().size(); i++) {
//			if ((this.modelDegenerationMesh.getVerticesList().get(i)).valuesContainsKey(key)) {
//				double aux = (Double) (this.modelDegenerationMesh.getVerticesList().get(i)).getValue(key);
//				if (vMin > aux) {
//					vMin = aux;
//				}
//			}
//		}
//
//		for (int i = 0; i < this.modelFemMesh.getVerticesList().size(); i++) {
//			if ((this.modelFemMesh.getVerticesList().get(i)).valuesContainsKey(key)) {
//				double aux = (Double) (this.modelFemMesh.getVerticesList().get(i)).getValue(key);
//				if (vMin > aux) {
//					vMin = aux;
//				}
//			}
//		}
//		return vMin;
//	}
	
	/**
	 * The method return the max dicontinuos value.
	 * @return The max dicontinuos value
	 */
	@SuppressWarnings("unchecked")
	private double findMaxDiscontinuosGlobalValue() {
		double vMax = 0;

		for (int k = 0; k < this.modelFemMesh.getSolidsList().size(); k++) {
			Solid solid = this.modelFemMesh.getSolidsList().get(k);
			for (int i = 0; i < solid.getFacesList().size(); i++) {
				Face face = solid.getFacesList().get(i);
				if (face.getValues().containsKey(key)) {
					for (int j = 0; j < ((ArrayList<Double>) face.getValue(key)).size(); j++) {
						double value = ((ArrayList<Double>) face.getValue(key)).get(j);
						if (vMax < value) {
							vMax = value;
						}
					}
				} else {
//					face.getValues().put(key,new Double(0.0));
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
		for (int k = 0; k < this.modelFemMesh.getSolidsList().size(); k++) {
			Solid solid = this.modelFemMesh.getSolidsList().get(k);

			for (int i = 0; i < solid.getFacesList().size(); i++) {
				Face face = solid.getFacesList().get(i);
				if (face.getValues().containsKey(key)) {
					for (int j = 0; j < ((ArrayList<Double>) face.getValue(key)).size(); j++) {
						double value = ((ArrayList<Double>) face.getValue(key)).get(j);
						if (vMin > value) {
							vMin = value;
						}
					}
				} else {
					// face.getValues().put(key,new Double(0.0));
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
		for (int i = 0; i < this.modelFemMesh.getSolidsList().size(); i++) {
			Solid solid = this.modelFemMesh.getSolidsList().get(i);
			if (solid.getValues().containsKey(key)) {
				for (int j = 0; j < ((ArrayList<Double>) solid.getValue(key)).size(); j++) {
					double value = ((ArrayList<Double>) solid.getValue(key)).get(j);
					if (vMax < value) {
						vMax = value;
					}
				}
			} else {
				// solid.getValues().put(key,new Double(0.0));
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
		for (int i = 0; i < this.modelFemMesh.getSolidsList().size(); i++) {
			Solid solid = this.modelFemMesh.getSolidsList().get(i);
			if (solid.getValues().containsKey(key)) {
				for (int j = 0; j < ((ArrayList<Double>) solid.getValue(key)).size(); j++) {
					double value = ((ArrayList<Double>) solid.getValue(key)).get(j);
					if (vMin > value) {
						vMin = value;
					}
				}
			} else {
				// solid.getValues().put(key,new Double(0.0));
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
		return ContoursElementResultsComposer.CONTOURS_ELMENTS_RESULTS;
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
		return elementsPlotContoursVisualizable;
	}

	/** {@inheritDoc} */
	public void setVisualizable(Visualizable visualizable) {
		this.elementsPlotContoursVisualizable = (ContoursElementsResultsVisualizable) visualizable;
	}

	/** {@inheritDoc} */
	public boolean isOn() {
		// TODO Auto-generated method stub
		return elementsPlotContoursVisualizable.isOn();
	}

	/** {@inheritDoc} */
	public void setIsOn(boolean isOn) {
		elementsPlotContoursVisualizable.setIsOn(isOn);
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
	
}
