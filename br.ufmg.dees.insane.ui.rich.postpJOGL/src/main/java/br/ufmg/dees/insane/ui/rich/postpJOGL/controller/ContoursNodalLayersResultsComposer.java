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
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.postpJOGL.Contour;
import br.ufmg.dees.insane.ui.rich.postpJOGL.ContourCalculator;
import br.ufmg.dees.insane.ui.rich.postpJOGL.view.ContoursNodalResultsVisualizable;
import br.ufmg.dees.insane.ui.rich.postpJOGL.view.PostpViewStateJOGL;
import br.ufmg.dees.insane.ui.rich.postpJOGL.view.ScaleColorsVisualizable;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * The class compose the contours nodal results.
 * 
 * @author Samuel Silva Penna
 * @since December 2008
 */
public class ContoursNodalLayersResultsComposer implements Composable {

	public static final String CONTOURS_NODAL_RESULTS = "CONTOURS_NODAL_RESULTS";
	private HalfEdgeDataStructure modelFemMesh;
	private IViewJOGL view;
	private LinkedList<Double> resLimits = new LinkedList<Double>();
	private ArrayList<LinkedList<Contour>> contours = new ArrayList<LinkedList<Contour>>();
	private ArrayList<LinkedList<Contour>> contoursOnMeshState = new ArrayList<LinkedList<Contour>>();
	private PostpViewStateJOGL postpViewState;
	private ScaleColorsVisualizable scaleColorsVisualizable;
	private ContoursNodalResultsVisualizable nodalsPlotContoursState;
	private String key = "";

	/**
	 * The Constructor method for this class.
	 */
	public ContoursNodalLayersResultsComposer() {

	}

	/**
	 * The Constructor method for this class.
	 * 
	 * @param view The view.
	 * @param modelFemMesh The model mesh.
	 */
	public ContoursNodalLayersResultsComposer(IViewJOGL view, HalfEdgeDataStructure modelFemMesh) {
		this.view = view;
		this.postpViewState = ((PostpViewStateJOGL) view.getViewStateJOGL());
		this.scaleColorsVisualizable = ((PostpViewStateJOGL) view.getViewStateJOGL()).getScaleColorsViewState();
		this.nodalsPlotContoursState = ((PostpViewStateJOGL) view.getViewStateJOGL()).getNodalsPlotContoursViewState();
		this.modelFemMesh = modelFemMesh;
	}

	/** {@inheritDoc} */
	public void compose() {
		// drawing the nodal plot contours
		if (this.nodalsPlotContoursState.isContourOnOff() && !this.view.getViewStateJOGL().isInAction()) {
			this.key = this.nodalsPlotContoursState.getKeyValue();
			contourElementsDiscontinuousCompose();
		}
		// drawing the nodal plot contours on deformed shape
		if (this.nodalsPlotContoursState.isContourMeshStateOnOff() && !this.view.getViewStateJOGL().isInAction()) {
			this.key = this.nodalsPlotContoursState.getKeyValue();
			contourElementsDiscontinuousCompose();
		}
	}

	/**
	 * The method compose the elements contours discontinuous results.
	 */
	private void contourElementsDiscontinuousCompose() {
		contours = new ArrayList<LinkedList<Contour>>();
		LinkedList<Face> polygons = new LinkedList<Face>();

		double min = this.findMinValue();
		double max = this.findMaxValue();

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

			if (solid.getValues().containsKey("LayersList")) {
				HalfEdgeDataStructure model = (HalfEdgeDataStructure) solid.getValue("LayersList");

				for (int j = 0; j < model.getSolidsList().size(); j++) {
					Solid layer = model.getSolidsList().get(j);
					if (layer.valuesContainsKey(key)) {
						polygons = layer.getFacesList();

						for (int k = 0; k < polygons.size(); k++) {
							Face t = polygons.get(k);

							boolean isLine = false;
							String aux = (String) t.getPlanarSubdivision().getValue("AnalysisModel");
							String aux1 = (String) t.getPlanarSubdivision().getValue("Shape");
							if (aux.trim().equals("TimoshenkoSpaceFrame")) {
								isLine = true;
							} else if (aux.trim().equals("GFemTimoSpaceFrame")) {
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
							} else if (aux.trim().equals("GFemLine_1D")) {
								isLine = true;
							} else if (aux.trim().equals("Line_2D")) {
								isLine = true;
							} else if (aux.trim().equals("Line_3D")) {
								isLine = true;
							} else if (aux.trim().equals("HeatTransfer_1D")) {
								isLine = true;
							} else if (aux1.trim().equals("BL3") && aux.trim().equals("BemPlaneStrain")) {
								isLine = true;
							} else if (aux1.trim().equals("BL2") && aux.trim().equals("BemPlaneStrain")) {
								isLine = true;
							} else if (aux1.trim().equals("BL3") && aux.trim().equals("BemPlaneStress")) {
								isLine = true;
							} else if (aux1.trim().equals("BL2") && aux.trim().equals("BemPlaneStress")) {
								isLine = true;
							} else if (aux1.trim().equals("BL2") && aux.trim().equals("BemHeatTransfer2D")) {
								isLine = true;
							} else if (aux1.trim().equals("BL3") && aux.trim().equals("BemHeatTransfer2D")) {
								isLine = true;
							} 

							Loop loop = t.getLoopList().get(0);
							ContourCalculator.setDigits(((PostpViewStateJOGL) this.view.getViewStateJOGL()).getFracDigits());
							ContourCalculator calc = new ContourCalculator(this.scaleColorsVisualizable.getColorsPalette(), max, min, isLine);
							resLimits = calc.getRespLimits();
							for (int l = 0; l < loop.getHalfEdgeList().size(); l++) {
								HalfEdge he = loop.getHalfEdgeList().get(l);
								double value = (Double) he.getVertex().getValue(key);
								Vertex v = he.getVertex();
								calc.addVertex(v.getCoords(), value);
							}
							calc.end();
							LinkedList<Contour> contoursList = new LinkedList<Contour>();
							contoursList = calc.getContoursMap();
							contours.add(contoursList);
						}
						((PostpJOGLController) ((IViewJOGL) this.view).getControllerJOGL()).setResLimits(resLimits);
					}
				}
			}
		}

	}

	
	/** {@inheritDoc} */
	public void display(GLAutoDrawable drawable) {
		GL gl = drawable.getGL();
		gl.glEnable(GL.GL_DEPTH_TEST);
		if (this.nodalsPlotContoursState.isContourOnOff() && !this.postpViewState.isInAction()) {
			for (int k = 0; k < this.contours.size(); k++) {
				LinkedList<Contour> contoursList = new LinkedList<Contour>();
				contoursList = this.contours.get(k);
				float inc = 1.0f;

				// This "for" is in regressive way
				// Bidimensional faces
				for (int j = (contoursList.size() - 2); j > 0; j--) {
					Contour contour = contoursList.get(j - 1);
					if (!contour.isLine()) {
						Color color = (this.scaleColorsVisualizable.getColorsPalette().get(contour.getLevel()));
						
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
						inc -= 0.001;
					}
				}

				// This "for" is in regressive way
				// Unidimensional Faces
				for (int j = (contoursList.size() - 2); j > 0; j--) {
					Contour contour = contoursList.get(j - 1);
					if (contour.isLine()) {
						Color color = (this.scaleColorsVisualizable.getColorsPalette().get(contour.getLevel()));
						
						gl.glLineWidth(((PostpViewStateJOGL) this.view.getViewStateJOGL()).getRangeWidth());
						gl.glEnable(GL.GL_LINE_SMOOTH);
						gl.glBegin(GL.GL_LINES);
						gl.glEnable(GL.GL_LINE_WIDTH);
						float[] colorsB = new float[3];
						color.getRGBColorComponents(colorsB);
						gl.glColor3f(colorsB[0], colorsB[1], colorsB[2]);

						int size = contour.getContoursVertices().size();
						for (int i = 0; i < size; i++) {
							IPoint3d p = contour.getContoursVertices().get(i);
							gl.glVertex3d(p.getX(), p.getY(), p.getZ());
						}
						gl.glDisable(GL.GL_LINE_WIDTH);
						gl.glEnd();
						gl.glDisable(GL.GL_LINE_SMOOTH);
						gl.glFlush();
					}
				}
			}
		} else if (this.nodalsPlotContoursState.isContourMeshStateOnOff() && !this.postpViewState.isInAction()) {
			for (int k = 0; k < this.contoursOnMeshState.size(); k++) {
				LinkedList<Contour> contoursList = new LinkedList<Contour>();
				contoursList = this.contoursOnMeshState.get(k);
				float inc = 0.75f;
				// This "for" is in regressive way
				// Bidimensional faces
				for (int j = (contoursList.size() - 2); j > 0; j--) {
					Contour contour = contoursList.get(j - 1);
					Color color = (this.scaleColorsVisualizable.getColorsPalette().get(contour.getLevel()));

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
					inc -= 0.001;
				}

				// This "for" is in regressive way
				// Unidimensional Faces
				for (int j = (contoursList.size() - 2); j > 0; j--) {
					Contour contour = contoursList.get(j - 1);
					if (contour.isLine()) {
						Color color = (this.scaleColorsVisualizable.getColorsPalette().get(contour.getLevel()));

						gl.glPolygonMode(GL.GL_FRONT_AND_BACK, GL.GL_FILL);
						gl.glEnable(GL.GL_POLYGON_OFFSET_FILL);
						gl.glPolygonOffset(inc, inc);
						gl.glLineWidth(((PostpViewStateJOGL) this.view.getViewStateJOGL()).getRangeWidth());
						gl.glBegin(GL.GL_LINE_STRIP);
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
						inc -= 0.001;
					}
				}

			}
		}
	}
	
	/**
	 * The method return the max node value.
	 * @return The max node Value.
	 */
	private double findMaxValue() {
		double vMax = 0.0;
		Vertex v = null;
		for (int i = 0; i < this.modelFemMesh.getVerticesList().size(); i++) {
			v = this.modelFemMesh.getVerticesList().get(i);
			if (!postpViewState.getVertexVisualizable().getInvisibleList().contains(v)) {
				break;
			}
		}

		if (v == null) {
			v = this.modelFemMesh.getVerticesList().get(0);
		}

		for (int i = 0; i < this.modelFemMesh.getVerticesList().size(); i++) {
			v = this.modelFemMesh.getVerticesList().get(i);
			if (v.valuesContainsKey(key)) {
				vMax = (Double) v.getValue(key);
				break;
			} 
		}
		
		for (int i = 0; i < this.modelFemMesh.getVerticesList().size(); i++) {
			double aux = 0.0;
			v = this.modelFemMesh.getVerticesList().get(i);
			if (!postpViewState.getVertexVisualizable().getInvisibleList().contains(v)) {
				if ((this.modelFemMesh.getVerticesList().get(i)).valuesContainsKey(key)) {
					aux = (Double) (this.modelFemMesh.getVerticesList().get(i)).getValue(key);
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
	private double findMinValue() {
		double vMin = 0.0;
		Vertex v = null;
		for (int i = 0; i < this.modelFemMesh.getVerticesList().size(); i++) {
			v = this.modelFemMesh.getVerticesList().get(i);
			if (!postpViewState.getVertexVisualizable().getInvisibleList().contains(v)) {
				break;
			}
		}

		if (v == null) {
			v = this.modelFemMesh.getVerticesList().get(0);
		}
		
		for (int i = 0; i < this.modelFemMesh.getVerticesList().size(); i++) {
			v = this.modelFemMesh.getVerticesList().get(i);
			if (v.valuesContainsKey(key)) {
				vMin = (Double) v.getValue(key);
				break;
			} 
		}

		for (int i = 0; i < this.modelFemMesh.getVerticesList().size(); i++) {
			double aux = 0.0;
			v = this.modelFemMesh.getVerticesList().get(i);
			if (!postpViewState.getVertexVisualizable().getInvisibleList().contains(v)) {
				if (v.valuesContainsKey(key)) {
					aux = (Double) v.getValue(key);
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
		return ContoursNodalLayersResultsComposer.CONTOURS_NODAL_RESULTS;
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

	/** {@inheritDoc} */
	public boolean isOn() {
		return postpViewState.getNodalsPlotContoursViewState().isContourOnOff();
	}

	/** {@inheritDoc} */
	public void setIsOn(boolean isOn) {
		postpViewState.getNodalsPlotContoursViewState().setContourOnOff(isOn);
	}

	/** {@inheritDoc} */
	public void unSelectAll() {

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
