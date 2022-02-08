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

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.geometry.computationalgeometry.triangulation.ConstrainedDelaunay;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Loop;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.model.postp.PostpModel;
import br.ufmg.dees.insane.model.postp.StepPostp;
import br.ufmg.dees.insane.ui.rich.postp.Contour;
import br.ufmg.dees.insane.ui.rich.postp.ContourCalculator;
import br.ufmg.dees.insane.ui.rich.postp.view.ContoursNodalResultsVisualizable;
import br.ufmg.dees.insane.ui.rich.postp.view.MeshVisualizable;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;
import br.ufmg.dees.insane.ui.rich.postp.view.ScaleColorsVisualizable;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import com.jogamp.opengl.GL2;
import com.jogamp.opengl.GLAutoDrawable;

import java.awt.Color;
import java.awt.Point;
import java.util.ArrayList;
import java.util.LinkedList;

/**
 * The class compose the contours nodal results.
 * 
 * @author Samuel Silva Penna
 * @since December 2008
 */
public class ContoursNodalResultsComposer implements Composable {

  public static final String CONTOURS_NODAL_RESULTS = "CONTOURS_NODAL_RESULTS";
  private HalfEdgeDataStructure modelFemMesh;
  private IView view;
  private LinkedList<Double> resLimits = new LinkedList<Double>();
  private ArrayList<LinkedList<Contour>> contours = new ArrayList<LinkedList<Contour>>();
  private ArrayList<LinkedList<Contour>> contoursOnMeshState = new ArrayList<LinkedList<Contour>>();
  private PostpViewState postpViewState;
  private MeshVisualizable meshvisualizable;
  private ScaleColorsVisualizable scaleColorsState;
  private ContoursNodalResultsVisualizable nodalsPlotContoursState;
  private String key = "";

  /**
   * The Constructor method for this class.
   */
  public ContoursNodalResultsComposer() {

  }

  /**
   * The Constructor method for this class.
   * 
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
  }

  @Override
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

    if (((PostpController) view.getController()).getVisibleFacesList().size() == 0) {
      faces = modelFemMesh.getFacesList();
    } else {
      // faces = ((PostpJOGLController)
      // view.getControllerJOGL()).getVisibleFacesList();
    }
    
    if(this.postpViewState.getNodalsPlotContoursViewState().isInterpolatedOnOff()) {
      ConstrainedDelaunay triangulation = new ConstrainedDelaunay(modelFemMesh.getVerticesList());
      triangulation.compute();
      triangulation.applyBoundaryRestrictions(modelFemMesh.getOuterVertices());
      triangulation.fillHalfEdge();
      faces = triangulation.getHalfEdge().getFacesList();
    }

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

    this.scaleColorsState.setScaleMax(max);
    this.scaleColorsState.setScaleMin(min);

    if (this.scaleColorsState.getSpecifiedMax() != null) {
      if (max > this.scaleColorsState.getSpecifiedMax()) {
        max = this.scaleColorsState.getSpecifiedMax();
      }
    }
    if (this.scaleColorsState.getSpecifiedMin() != null) {
      if (min < this.scaleColorsState.getSpecifiedMin()) {
        min = this.scaleColorsState.getSpecifiedMin();
      }
    }

    for (int k = 0; k < faces.size(); k++) {
      Face t = faces.get(k);

      boolean isLine = false;
      
      if(  t.getSolid()!=null && t.getSolid().getValues()!=null &&t.getSolid().getValues().containsKey("AnalysisModel") && t.getSolid().getValues().containsKey("Shape")) {
      String aux = (String) t.getSolid().getValue("AnalysisModel");
      String aux1 = (String) t.getSolid().getValue("Shape");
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
      } else if (aux.trim().equals("Line1D")) {
        isLine = true;
      } else if (aux.trim().equals("GFemLine1D")) {
        isLine = true;
      } else if (aux.trim().equals("Line2D")) {
        isLine = true;
      } else if (aux.trim().equals("Line3D")) {
        isLine = true;
      } else if (aux.trim().equals("HeatTransfer1D")) {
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
      }

      if (!postpViewState.getFaceVisualizable().getInvisibleList().contains(t)) {
        Loop loop = t.getLoopList().get(0);
        ContourCalculator.setDigits(((PostpViewState) this.view.getViewState()).getFracDigits());
        ContourCalculator calc = new ContourCalculator(this.scaleColorsState.getColorsPalette(), max, min, isLine);
        this.resLimits = calc.getRespLimits();
        for (int j = 0; j < loop.getHalfEdgeList().size(); j++) {
          HalfEdge he = loop.getHalfEdgeList().get(j);

          double value = 0.0;
          if (he.getVertex().getValues().containsKey(key)) {
            value = ((Double) he.getVertex().getValue(key)).doubleValue();
            if (this.scaleColorsState.getSpecifiedMax() != null) {
              if (value > this.scaleColorsState.getSpecifiedMax()) {
                value = this.scaleColorsState.getSpecifiedMax();
              }
            }
            if (this.scaleColorsState.getSpecifiedMin() != null) {
              if (value < this.scaleColorsState.getSpecifiedMin()) {
                value = this.scaleColorsState.getSpecifiedMin();
              }
            }
            Vertex v = he.getVertex();
            IPoint3d p = v.getCoords();
            calc.addVertex(p, value);
          }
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

    this.scaleColorsState.setScaleMax(max);
    this.scaleColorsState.setScaleMin(min);

    if (this.scaleColorsState.getSpecifiedMax() != null) {
      if (max > this.scaleColorsState.getSpecifiedMax()) {
        max = this.scaleColorsState.getSpecifiedMax();
      }
    }
    if (this.scaleColorsState.getSpecifiedMin() != null) {
      if (min < this.scaleColorsState.getSpecifiedMin()) {
        min = this.scaleColorsState.getSpecifiedMin();
      }
    }

    // run trough the selected list
    for (int k = 0; k < faces.size(); k++) {
      Face t = modelFemMesh.getFace(faces.get(k).getId());

      boolean isLine = false;
      String aux = (String) t.getSolid().getValue("AnalysisModel");
      String aux1 = (String) t.getSolid().getValue("Shape");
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
      ContourCalculator.setDigits(((PostpViewState) this.view.getViewState()).getFracDigits());
      ContourCalculator calc = new ContourCalculator(this.scaleColorsState.getColorsPalette(), max, min, isLine);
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
   * The method compose the nodal results contours.
   */
  private void contoursNodalResultsOnMeshStateCompose() {
    contours = new ArrayList<LinkedList<Contour>>();
    LinkedList<Face> faces = new LinkedList<Face>();

    if (((PostpController) view.getController()).getVisibleFacesList().size() == 0) {
      faces = modelFemMesh.getFacesList();
    } else {
      // faces = ((PostpJOGLController)
      // view.getControllerJOGL()).getVisibleFacesList();
    }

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

    this.scaleColorsState.setScaleMax(max);
    this.scaleColorsState.setScaleMin(min);

    if (this.scaleColorsState.getSpecifiedMax() != null) {
      if (max > this.scaleColorsState.getSpecifiedMax()) {
        max = this.scaleColorsState.getSpecifiedMax();
      }
    }
    if (this.scaleColorsState.getSpecifiedMin() != null) {
      if (min < this.scaleColorsState.getSpecifiedMin()) {
        min = this.scaleColorsState.getSpecifiedMin();
      }
    }

    for (int k = 0; k < faces.size(); k++) {
      Face t = faces.get(k);

      boolean isLine = false;
      String aux = (String) t.getSolid().getValue("AnalysisModel");
      String aux1 = (String) t.getSolid().getValue("Shape");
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

      if (!postpViewState.getFaceVisualizable().getInvisibleList().contains(t)) {
        Loop loop = t.getLoopList().get(0);
        ContourCalculator.setDigits(((PostpViewState) this.view.getViewState()).getFracDigits());
        ContourCalculator calc = new ContourCalculator(this.scaleColorsState.getColorsPalette(), max, min, isLine);
        this.resLimits = calc.getRespLimits();
        for (int j = 0; j < loop.getHalfEdgeList().size(); j++) {
          HalfEdge he = loop.getHalfEdgeList().get(j);

          double value = 0.0;
          if (he.getVertex().getValues().containsKey(key)) {
            value = ((Double) he.getVertex().getValue(key)).doubleValue();
          } else {
            he.getVertex().getValues().put(key, 0.0);
          }
          if (this.scaleColorsState.getSpecifiedMax() != null) {
            if (value > this.scaleColorsState.getSpecifiedMax()) {
              value = this.scaleColorsState.getSpecifiedMax();
            }
          }
          if (this.scaleColorsState.getSpecifiedMin() != null) {
            if (value < this.scaleColorsState.getSpecifiedMin()) {
              value = this.scaleColorsState.getSpecifiedMin();
            }
          }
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
          double x = v.getCoords().getX()
              + ((Double) v.getValue(meshvisualizable.getXKey())).doubleValue() * meshvisualizable.getXScale();
          double y = v.getCoords().getY()
              + ((Double) v.getValue(meshvisualizable.getYKey())).doubleValue() * meshvisualizable.getYScale();
          double z = v.getCoords().getZ()
              + ((Double) v.getValue(meshvisualizable.getZKey())).doubleValue() * meshvisualizable.getZScale();
          IPoint3d p = new IPoint3d(x, y, z);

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

    this.scaleColorsState.setScaleMax(max);
    this.scaleColorsState.setScaleMin(min);

    if (this.scaleColorsState.getSpecifiedMax() != null) {
      if (max > this.scaleColorsState.getSpecifiedMax()) {
        max = this.scaleColorsState.getSpecifiedMax();
      }
    }
    if (this.scaleColorsState.getSpecifiedMin() != null) {
      if (min < this.scaleColorsState.getSpecifiedMin()) {
        min = this.scaleColorsState.getSpecifiedMin();
      }
    }

    // run trough the selected list
    for (int k = 0; k < faces.size(); k++) {
      Face t = modelFemMesh.getFace(faces.get(k).getId());

      boolean isLine = false;
      String aux = (String) t.getSolid().getValue("AnalysisModel");
      String aux1 = (String) t.getSolid().getValue("Shape");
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

      ContourCalculator.setDigits(((PostpViewState) this.view.getViewState()).getFracDigits());

      if (this.scaleColorsState.getSpecifiedMax() != null) {
        if (max > this.scaleColorsState.getSpecifiedMax()) {
          max = this.scaleColorsState.getSpecifiedMax();
        }
      }
      if (this.scaleColorsState.getSpecifiedMin() != null) {
        if (min < this.scaleColorsState.getSpecifiedMin()) {
          min = this.scaleColorsState.getSpecifiedMin();
        }
      }

      Loop loop = t.getLoopList().get(0);
      ContourCalculator calc = new ContourCalculator(this.scaleColorsState.getColorsPalette(), max, min, isLine);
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
        
        double[] coords = new double[3];
        coords[0] = v.getCoords().getX()
            + ((Double) v.getValue(meshvisualizable.getXKey())).doubleValue() * meshvisualizable.getXScale();
        coords[1] = v.getCoords().getY()
            + ((Double) v.getValue(meshvisualizable.getYKey())).doubleValue() * meshvisualizable.getYScale();
        coords[2] = v.getCoords().getZ()
            + ((Double) v.getValue(meshvisualizable.getZKey())).doubleValue() * meshvisualizable.getZScale();
        
        double value = 0.0;
        if (v.getValues().containsKey(key)) {
          value = ((Double) v.getValue(key)).doubleValue();
        }
        if (this.scaleColorsState.getSpecifiedMax() != null) {
          if (value > this.scaleColorsState.getSpecifiedMax()) {
            value = this.scaleColorsState.getSpecifiedMax();
          }
        }
        if (this.scaleColorsState.getSpecifiedMin() != null) {
          if (value < this.scaleColorsState.getSpecifiedMin()) {
            value = this.scaleColorsState.getSpecifiedMin();
          }
        }
        
        IPoint3d p = new IPoint3d(coords);
        calc.addVertex(p, value);
      }
      calc.end();
      LinkedList<Contour> contoursList = new LinkedList<Contour>();
      contoursList = calc.getContoursMap();
      contoursOnMeshState.add(contoursList);
    }
    ((PostpController) this.view.getController()).setResLimits(resLimits);
  }

  @Override
  public void display(GLAutoDrawable drawable) {
    GL2 gl = drawable.getGL().getGL2();
    gl.glEnable(GL2.GL_DEPTH_TEST);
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

            gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
            gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
            gl.glPolygonOffset(inc, inc);
            gl.glBegin(GL2.GL_POLYGON);
            float[] colorsB = new float[3];
            Color color = (this.scaleColorsState.getColorsPalette().get(contour.getLevel()));
            color.getRGBColorComponents(colorsB);
            gl.glColor3f(colorsB[0], colorsB[1], colorsB[2]);
            for (int i = 0; i < contour.getContoursVertices().size(); i++) {
              IPoint3d p = contour.getContoursVertices().get(i);
              gl.glVertex3d(p.getX(), p.getY(), p.getZ());
            }
            gl.glEnd();
            gl.glFlush();
            gl.glDisable(GL2.GL_POLYGON_OFFSET_FILL);
            inc -= 0.001;
          }
        }

        // This "for" is in regressive way
        // Unidimensional Faces
        for (int j = (contoursList.size() - 2); j > 0; j--) {
          Contour contour = contoursList.get(j - 1);
          if (contour.isLine()) {

            gl.glLineWidth(((PostpViewState) this.view.getViewState()).getRangeWidth());
            gl.glEnable(GL2.GL_LINE_SMOOTH);
            gl.glBegin(GL2.GL_LINES);
            gl.glEnable(GL2.GL_LINE_WIDTH);
            float[] colorsB = new float[3];
            Color color = (this.scaleColorsState.getColorsPalette().get(contour.getLevel()));
            color.getRGBColorComponents(colorsB);
            gl.glColor3f(colorsB[0], colorsB[1], colorsB[2]);

            int size = contour.getContoursVertices().size();
            for (int i = 0; i < size; i++) {
              IPoint3d p = contour.getContoursVertices().get(i);
              gl.glVertex3d(p.getX(), p.getY(), p.getZ());
            }
            gl.glDisable(GL2.GL_LINE_WIDTH);
            gl.glEnd();
            gl.glDisable(GL2.GL_LINE_SMOOTH);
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

          gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
          gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
          gl.glPolygonOffset(inc, inc);

          gl.glBegin(GL2.GL_POLYGON);
          float[] colorsB = new float[3];
          Color color = (this.scaleColorsState.getColorsPalette().get(contour.getLevel()));
          color.getRGBColorComponents(colorsB);
          gl.glColor3f(colorsB[0], colorsB[1], colorsB[2]);
          for (int i = 0; i < contour.getContoursVertices().size(); i++) {
            IPoint3d p = contour.getContoursVertices().get(i);
            gl.glVertex3d(p.getX(), p.getY(), p.getZ());
          }
          gl.glEnd();
          gl.glFlush();
          gl.glDisable(GL2.GL_POLYGON_OFFSET_FILL);
          inc -= 0.001;
        }

        // This "for" is in regressive way
        // Unidimensional Faces
        for (int j = (contoursList.size() - 2); j > 0; j--) {
          Contour contour = contoursList.get(j - 1);
          if (contour.isLine()) {

            gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
            gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
            gl.glPolygonOffset(inc, inc);
            gl.glLineWidth(((PostpViewState) this.view.getViewState()).getRangeWidth());
            gl.glBegin(GL2.GL_LINE_STRIP);
            float[] colorsB = new float[3];
            Color color = (this.scaleColorsState.getColorsPalette().get(contour.getLevel()));
            color.getRGBColorComponents(colorsB);
            gl.glColor3f(colorsB[0], colorsB[1], colorsB[2]);

            for (int i = 0; i < contour.getContoursVertices().size(); i++) {
              IPoint3d p = contour.getContoursVertices().get(i);
              gl.glVertex3d(p.getX(), p.getY(), p.getZ());
            }
            gl.glEnd();
            gl.glFlush();
            gl.glDisable(GL2.GL_POLYGON_OFFSET_FILL);
            inc -= 0.001;
          }
        }

      }
    }
  }

  /**
   * The method return the max node value.
   * 
   * @return The max node Value.
   */
  private double findMaxNodeValue() {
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
   * 
   * @return The min node Value.
   */
  private double findMinNodeValue() {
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

  /**
   * The method return the max node value.
   * 
   * @return The max node Value.
   */
  private double findMaxNodeValueGlobal() {
    double vMax;
    if ((this.modelFemMesh.getVerticesList().get(0)).getValues().containsKey(key)) {
      vMax = (Double) (this.modelFemMesh.getVerticesList().get(0)).getValue(key);
    } else {
      vMax = 0.0;
    }

    PostpModel postp = (((PostpController) this.view.getController()).getIntFrame()).getPostpModel();
    for (int j = 0; j < postp.getModelList().size(); j++) {
      HalfEdgeDataStructure he = ((StepPostp) postp.getModelList().get(j)).getModel();
      for (int i = 0; i < he.getVerticesList().size(); i++) {
        double aux = 0.0;
        if ((he.getVerticesList().get(i)).valuesContainsKey(key)) {
          aux = (Double) (he.getVerticesList().get(i)).getValue(key);
        }
        if (vMax < aux) {
          vMax = aux;
        }
      }

    }
    return vMax;
  }

  /**
   * The method return the min node value.
   * 
   * @return The min node Value.
   */
  private double findMinNodeValueGlobal() {
    double vMin;
    if ((this.modelFemMesh.getVerticesList().get(0)).getValues().containsKey(key)) {
      vMin = (Double) (this.modelFemMesh.getVerticesList().get(0)).getValue(key);
    } else {
      vMin = 0.0;
    }

    PostpModel postp = (((PostpController) this.view.getController()).getIntFrame()).getPostpModel();
    for (int j = 0; j < postp.getModelList().size(); j++) {
      HalfEdgeDataStructure he = ((StepPostp) postp.getModelList().get(j)).getModel();
      for (int i = 0; i < he.getVerticesList().size(); i++) {
        double aux = 0.0;
        if ((he.getVerticesList().get(i)).valuesContainsKey(key)) {
          aux = (Double) (he.getVerticesList().get(i)).getValue(key);
        }
        if (vMin > aux) {
          vMin = aux;
        }
      }

    }
    return vMin;
  }

  /**
   * The method return the max node value.
   * 
   * @return The max node Value.
   */
  private double findMaxNodeValueSelection() {
    double vMax;
    if ((((PostpController) this.view.getController()).getVisibleVerticesList().get(0)).getValues().containsKey(key)) {
      vMax = (Double) modelFemMesh
          .getVertex((((PostpController) this.view.getController()).getVisibleVerticesList().get(0)).getId())
          .getValue(key);
    } else {
      vMax = 0.0;
    }
    for (int i = 0; i < ((PostpController) this.view.getController()).getVisibleVerticesList().size(); i++) {
      double aux = 0.0;
      if ((((PostpController) this.view.getController()).getVisibleVerticesList().get(i)).valuesContainsKey(key)) {
        aux = (Double) (((PostpController) this.view.getController()).getVisibleVerticesList().get(i)).getValue(key);
      }
      if (vMax < aux) {
        vMax = aux;
      }
    }
    return vMax;
  }

  /**
   * The method return the min node value.
   * 
   * @return The min node Value.
   */
  private double findMinNodeValueSelection() {
    double vMin;
    if ((((PostpController) this.view.getController()).getVisibleVerticesList().get(0)).getValues().containsKey(key)) {
      vMin = (Double) modelFemMesh
          .getVertex((((PostpController) this.view.getController()).getVisibleVerticesList().get(0)).getId())
          .getValue(key);
    } else {
      vMin = 0.0;
    }
    for (int i = 0; i < ((PostpController) this.view.getController()).getVisibleVerticesList().size(); i++) {
      double aux = 0.0;
      if ((((PostpController) this.view.getController()).getVisibleVerticesList().get(i)).valuesContainsKey(key)) {
        aux = (Double) (((PostpController) this.view.getController()).getVisibleVerticesList().get(i)).getValue(key);
      }
      if (vMin > aux) {
        vMin = aux;
      }
    }
    return vMin;
  }

  /**
   * The method return the max node value.
   * 
   * @return The max node Value.
   */
  private double findMaxNodeValueGlobalSelection() {
    double vMax;
    if ((this.modelFemMesh.getVerticesList().get(0)).getValues().containsKey(key)) {
      vMax = (Double) (this.modelFemMesh.getVerticesList().get(0)).getValue(key);
    } else {
      vMax = 0.0;
    }

    PostpModel postp = (((PostpController) this.view.getController()).getIntFrame()).getPostpModel();
    for (int j = 0; j < postp.getModelList().size(); j++) {
      HalfEdgeDataStructure he = ((StepPostp) postp.getModelList().get(j)).getModel();
      for (int i = 0; i < he.getVerticesList().size(); i++) {
        Vertex v = (he.getVerticesList().get(i));
        if (((PostpController) this.view.getController()).getVisibleVerticesList().contains(v)) {
          double aux = 0.0;
          if (v.valuesContainsKey(key)) {
            aux = (Double) v.getValue(key);
          }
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
   * 
   * @return The min node Value.
   */
  private double findMinNodeValueGlobalSelection() {
    double vMin;
    if ((this.modelFemMesh.getVerticesList().get(0)).getValues().containsKey(key)) {
      vMin = (Double) (this.modelFemMesh.getVerticesList().get(0)).getValue(key);
    } else {
      vMin = 0.0;
    }

    PostpModel postp = (((PostpController) this.view.getController()).getIntFrame()).getPostpModel();
    for (int j = 0; j < postp.getModelList().size(); j++) {
      HalfEdgeDataStructure he = ((StepPostp) postp.getModelList().get(j)).getModel();
      for (int i = 0; i < he.getVerticesList().size(); i++) {
        Vertex v = (he.getVerticesList().get(i));
        if (((PostpController) this.view.getController()).getVisibleVerticesList().contains(v)) {
          double aux = 0.0;
          if (v.valuesContainsKey(key)) {
            aux = (Double) v.getValue(key);
          }
          if (vMin > aux) {
            vMin = aux;
          }
        }
      }

    }
    return vMin;
  }

  @Override
  public void select(Point arg0) {
    // TODO Auto-generated method stub
  }

  @Override
  public void select(IPoint3d p) {
    // TODO Auto-generated method stub
  }

  @Override
  public void selectAll() {
    // TODO Auto-generated method stub
  }

  @Override
  public String getLabel() {
    return ContoursNodalResultsComposer.CONTOURS_NODAL_RESULTS;
  }

  @Override
  public boolean contains(IPoint3d arg0) {
    // TODO Auto-generated method stub
    return false;
  }

  @Override
  public void deSelectAll() {
    // TODO Auto-generated method stub
  }

  @Override
  public Visualizable getVisualizable() {
    // TODO Auto-generated method stub
    return nodalsPlotContoursState;
  }

  @Override
  public void setVisualizable(Visualizable visualizable) {
    this.nodalsPlotContoursState = (ContoursNodalResultsVisualizable) visualizable;

  }

  @Override
  public boolean isOn() {
    return postpViewState.getNodalsPlotContoursViewState().isContourOnOff();
  }

  @Override
  public void setIsOn(boolean isOn) {
    postpViewState.getNodalsPlotContoursViewState().setContourOnOff(isOn);
  }

  @Override
  public void removeAll() {
    // TODO Auto-generated method stub
  }

  @Override
  public HalfEdgeDataStructure getDataStructure() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void setDataStructure(HalfEdgeDataStructure dataStructure) {
    // TODO Auto-generated method stub
  }

}
