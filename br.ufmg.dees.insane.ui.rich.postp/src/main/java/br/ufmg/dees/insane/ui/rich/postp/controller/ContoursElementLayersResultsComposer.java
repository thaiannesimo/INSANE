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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Loop;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Solid;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.ui.rich.postp.Contour;
import br.ufmg.dees.insane.ui.rich.postp.ContourCalculator;
import br.ufmg.dees.insane.ui.rich.postp.view.ContoursElementsResultsVisualizable;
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
 * The class compose the contours of elements results.
 * 
 * @author Samuel Silva Penna
 * @since December 2008
 */
public class ContoursElementLayersResultsComposer implements Composable {

  private IView view;
  public static final String CONTOURS_ELEMENTS_RESULTS = "CONTOURS_ELEMENTS_RESULTS";
  private HalfEdgeDataStructure modelFemMesh;
  private String key = "";
  private LinkedList<Double> resLimits = new LinkedList<Double>();
  private ArrayList<LinkedList<Contour>> contours = new ArrayList<LinkedList<Contour>>();
  // private PostpViewStateJOGL postpViewState;
  private ContoursElementsResultsVisualizable elementsPlotContoursVisualizable;
  private ScaleColorsVisualizable scaleColorsVisualizable;

  /**
   * The Constructor method for this class.
   */
  public ContoursElementLayersResultsComposer() {

  }

  /**
   * The Constructor method for this class.
   * 
   * @param view The view.
   * @param modelFemMesh The model mesh.
   */
  public ContoursElementLayersResultsComposer(IView view, HalfEdgeDataStructure modelFemMesh) {
    this.view = view;
    // this.postpViewState = ((PostpViewStateJOGL) view.getViewStateJOGL());
    this.scaleColorsVisualizable = ((PostpViewState) view.getViewState()).getScaleColorsViewState();
    this.elementsPlotContoursVisualizable = ((PostpViewState) view.getViewState())
        .getElementsPlotContoursViewState();
    this.modelFemMesh = modelFemMesh;
  }

  /** {@inheritDoc} */
  public void compose() {
    if (this.elementsPlotContoursVisualizable.isContourOnOff()
        && !this.view.getViewState().isInAction()) {
      if (this.elementsPlotContoursVisualizable.isOn()) {
        this.key = this.elementsPlotContoursVisualizable.getKeyValue();
        contourElementsDiscontinuousCompose();
      }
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
            ContourCalculator
                .setDigits(((PostpViewState) this.view.getViewState()).getFracDigits());
            ContourCalculator calc = new ContourCalculator(
                this.scaleColorsVisualizable.getColorsPalette(), max, min, isLine);
            resLimits = calc.getRespLimits();
            for (int l = 0; l < loop.getHalfEdgeList().size(); l++) {
              HalfEdge he = loop.getHalfEdgeList().get(l);
              if (he.getVertex().getValues().containsKey(key)) {
                @SuppressWarnings("unchecked")
                ArrayList<Double> auxList = (ArrayList<Double>) layer.getValue(key);
                double value = (Double) auxList.get(l);
                Vertex v = he.getVertex();
                calc.addVertex(v.getCoords(), value);
              }
            }
            calc.end();
            LinkedList<Contour> contoursList = new LinkedList<Contour>();
            contoursList = calc.getContoursMap();
            contours.add(contoursList);
          }
        }
      }
    }
    ((PostpController) ((IView) this.view).getController()).setResLimits(resLimits);
  }

  /** {@inheritDoc} */
  public void display(GLAutoDrawable drawable) {
    GL2 gl = drawable.getGL().getGL2();
    if (!this.view.getViewState().isInAction()) {
      if (this.elementsPlotContoursVisualizable.isOn()) {
        drawDiscontinuousContours(gl);
      }
    }
  }

  /**
   * @param gl jogl Graphic library.
   */
  private void drawDiscontinuousContours(GL2 gl) {
    for (int k = 0; k < this.contours.size(); k++) {
      LinkedList<Contour> contoursList = new LinkedList<Contour>();
      contoursList = this.contours.get(k);
      float inc = 1.0f;
      // This "for" is in regressive way
      for (int j = (contoursList.size() - 2); j > 0; j--) {
        Contour contour = contoursList.get(j - 1);
        Color color = (this.scaleColorsVisualizable.getColorsPalette().get(j - 1));

        gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
        gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
        gl.glPolygonOffset(inc, inc);

        gl.glBegin(GL2.GL_POLYGON);
        float[] colorsB = new float[3];
        color.getRGBColorComponents(colorsB);
        gl.glColor3f(colorsB[0], colorsB[1], colorsB[2]);
        for (int i = 0; i < contour.getContoursVertices().size(); i++) {
          IPoint3d p = contour.getContoursVertices().get(i);
          gl.glVertex3d(p.getX(), p.getY(), p.getZ());
        }
        gl.glEnd();
        gl.glFlush();
        gl.glDisable(GL2.GL_POLYGON_OFFSET_FILL);
        inc -= 0.01;
      }

      // This "for" is in regressive way
      // Unidimensional Faces
      for (int j = (contoursList.size() - 2); j > 0; j--) {
        Contour contour = contoursList.get(j - 1);
        if (contour.isLine()) {
          Color color = (this.scaleColorsVisualizable.getColorsPalette().get(j - 1));

          gl.glPolygonMode(GL2.GL_FRONT_AND_BACK, GL2.GL_FILL);
          gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
          gl.glPolygonOffset(inc, inc);
          gl.glLineWidth(((PostpViewState) this.view.getViewState()).getRangeWidth());
          gl.glBegin(GL2.GL_LINES);
          float[] colorsB = new float[3];
          color.getRGBColorComponents(colorsB);
          gl.glColor3f(colorsB[0], colorsB[1], colorsB[2]);

          for (int i = 0; i < contour.getContoursVertices().size(); i++) {
            IPoint3d p = contour.getContoursVertices().get(i);
            gl.glVertex3d(p.getX(), p.getY(), p.getZ());
          }
          gl.glEnd();
          gl.glFlush();
          gl.glDisable(GL2.GL_POLYGON_OFFSET_FILL);
          inc -= 0.01;
        }
      }
    }
  }

  /**
   * The method return the max node value.
   * 
   * @return The max node Value.
   */
  private double findMinValue() {
    double vMin = 0.0;
    LinkedList<Solid> solids = this.modelFemMesh.getSolidsList();

    for (int m = 0; m < solids.size(); m++) {
      Solid solidAux = solids.get(m);
      if (solidAux.getValues().containsKey("LayersList")) {
        LinkedList<Solid> solidsList = ((HalfEdgeDataStructure) solidAux.getValue("LayersList"))
            .getSolidsList();

        // inicializando o vMin com o primeiro valor existente na lista.
        for (int i = 0; i < solidsList.size(); i++) {
          Solid solid = solidsList.get(i);
          if (solid.valuesContainsKey(key)) {
            @SuppressWarnings("unchecked")
            ArrayList<Double> values = (ArrayList<Double>) solid.getValue(key);
            vMin = values.get(0);
            break;
          }

        }

        // calculando o vMin
        for (int i = 0; i < solidsList.size(); i++) {
          Solid solid = solidsList.get(i);
          double aux = 0.0;

          if (solid.valuesContainsKey(key)) {
            @SuppressWarnings("unchecked")
            ArrayList<Double> values = (ArrayList<Double>) solid.getValue(key);
            for (int j = 0; j < values.size(); j++) {
              aux = values.get(j);
              if (vMin > aux) {
                vMin = aux;
              }
            }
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
  private double findMaxValue() {
    double vMax = 0.0;
    LinkedList<Solid> solids = this.modelFemMesh.getSolidsList();

    for (int m = 0; m < solids.size(); m++) {
      Solid solidAux = solids.get(m);
      if (solidAux.getValues().containsKey("LayersList")) {
        LinkedList<Solid> solidsList = ((HalfEdgeDataStructure) solidAux.getValue("LayersList"))
            .getSolidsList();

        // inicializando o vMax com o primeiro valor existente na lista.
        for (int i = 0; i < solidsList.size(); i++) {
          Solid solid = solidsList.get(i);
          if (solid.valuesContainsKey(key)) {
            @SuppressWarnings("unchecked")
            ArrayList<Double> values = (ArrayList<Double>) solid.getValue(key);
            vMax = values.get(0);
            break;
          }
        }

        // calculando o vMax
        for (int i = 0; i < solidsList.size(); i++) {
          Solid solid = solidsList.get(i);
          double aux = 0.0;
          if (solid.valuesContainsKey(key)) {
            @SuppressWarnings("unchecked")
            ArrayList<Double> values = (ArrayList<Double>) solid.getValue(key);
            for (int j = 0; j < values.size(); j++) {
              aux = values.get(j);
              if (vMax < aux) {
                vMax = aux;
              }
            }
          }
        }
      }
    }

    return vMax;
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
    return ContoursElementLayersResultsComposer.CONTOURS_ELEMENTS_RESULTS;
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
