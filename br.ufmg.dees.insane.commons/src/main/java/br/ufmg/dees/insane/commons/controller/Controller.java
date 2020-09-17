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

package br.ufmg.dees.insane.commons.controller;

import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Group;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.L3Curve;
import br.ufmg.dees.insane.util.geometry.L4Curve;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import com.jogamp.opengl.GLAutoDrawable;

import java.awt.Point;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

/**
 * A interface defining a model controller.
 * 
 * @author Penna, Samuel & Pitangueira, Roque & Cordeiro, Debora & Vilela, Carlos
 * @since april 2005
 * @version fev 2009
 */
public abstract class Controller {

  private IView view;
  private ArrayList<Composable> composers = new ArrayList<Composable>();

  private Vertex barycenter = new Vertex("", new IPoint3d(0.0, 0.0, 0.0));
  private HalfEdgeDataStructure dataStructure = new HalfEdgeDataStructure();
  private LinkedList<Vertex> vertices = new LinkedList<Vertex>();

  private ArrayList<Object> selections = new ArrayList<Object>();
  private ArrayList<Vertex> selectedVerticesList = new ArrayList<Vertex>();
  private ArrayList<Edge> selectedEdgesList = new ArrayList<Edge>();
  private ArrayList<Face> selectedFacesList = new ArrayList<Face>();
  
  private ArrayList<Edge> selectedBarsList = new ArrayList<Edge>();

  /** Controls the calculation of the limits. */
  private boolean first = true;
  private Rectangle2D.Double limits = null;

  /**
   * Initialize all composers of this controller.
   */
  public abstract void init();

  /**
   * Adds a Draw to the draws list and the necessary part to the model.
   * 
   * @param obj The object to be added
   */
  public abstract void add(Object obj);

  /**
   * Receives a Draw object and removes it from the draws list and removes the
   * referent part of the model.
   * 
   * @param obj The object to be removed
   */
  public abstract void remove(Object obj);

  /**
   * Remove all items from the draws list and the model.
   */
  public abstract void removeAll();

  /**
   * Removes all the selected draw in the list and the referent part of the model.
   * @return The list of selected draws
   */
  public abstract List<ArrayList<Object>> removeSelection();

  /**
   * Returns true if there is any selected draw in the list.
   * @return true if there is any selected draw in the list
   */
  public abstract boolean isSelected();

  /**
   * Returns the draw that contains the given point.
   * @param po The given point
   * @return The draw that contains the given point
   */
  public abstract Object get(Point2D po);

  /**
   * Selects a draw that contains the given point.
   * @param p The given point
   */
  public void select(IPoint3d p) {
    Iterator<Composable> it = this.composers.iterator();
    while (it.hasNext()) {
      it.next().select(p);
    }
  }

  /**
   * Selects all draw in the draws list.
   */
  public void selectAll() {
    Iterator<Composable> it = this.composers.iterator();
    while (it.hasNext()) {
      it.next().selectAll();
    }
  }

  /**
   * Deselects all draw in the draws list.
   */
  public void deSelectAll() {
    Iterator<Composable> it = this.composers.iterator();
    while (it.hasNext()) {
      it.next().deSelectAll();
    }
  }

  /**
   * Returns true if some draw of the list contains the given point.
   * @param p3d The given point
   * @return true if some draw of the list contains the given point
   */
  public boolean contains(IPoint3d p3d) {
    boolean b = false;
    Iterator<Composable> it = composers.iterator();
    while (it.hasNext()) {
      it.next().contains(p3d);
    }
    return b;
  }

  /**
   * Creates all drawings necessary to display the model.
   */
  public synchronized void compose() {
    Iterator<Composable> it = composers.iterator();
    while (it.hasNext()) {
      Composable composable = it.next();
      if (composable.getVisualizable().isOn()) {
        composable.compose();
      }
    }
  }

  /**
   * Draw the composed model - The draws list.
   * @param dr The JOGL Graphics.
   */
  public synchronized void display(GLAutoDrawable dr) {
    Iterator<Composable> it = composers.iterator();
    while (it.hasNext()) {
      Composable composable = it.next();
      if (composable.getVisualizable().isOn()) {
        composable.display(dr);
      }
    }
  }

  /**
   * fit method.
   */
  public void fit() {
    if (first) {
      first = false;
      limits = findMinMax();
    }

    double maxX = limits.width;
    double minX = limits.x;
    double maxY = limits.height;
    double minY = limits.y;

    // sets the appropriate scale
    double limX = 1.05 * Math.abs(maxX - minX);
    if (limX < 1) {
      limX = 1;
    }
    double limY = 1.05 * Math.abs(maxY - minY);
    double limZ = 50 * limX;
    double oX = 0.0;
    double oY = 0.0;
    double oZ = 0.0;

    this.getView().getViewState().setLimits(oX, oY, oZ, limX, limY, limZ);
    ((IView) this.getView()).getDrawingArea().setLimits(oX, oY, oZ, limX, limY, limZ);
    this.getView().getViewState().setLimitsHasChanged(true);

  }

  /**
   * findMinMax method.
   * @return MinMax
   */
  public synchronized Rectangle2D.Double findMinMax() {
    IMatrix pt = new IMatrix(1, 4);

    double xMin = ((vertices.get(0)).getCoords()).getX();
    double yMin = ((vertices.get(0)).getCoords()).getY();
    double xMax = ((vertices.get(0)).getCoords()).getX();
    double yMax = ((vertices.get(0)).getCoords()).getY();

    for (int i = 0; i < vertices.size(); i++) {
      pt.setElement(0, 0, ((vertices.get(i)).getCoords()).getX());
      pt.setElement(0, 1, ((vertices.get(i)).getCoords()).getY());
      pt.setElement(0, 2, ((vertices.get(i)).getCoords()).getZ());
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

  /**
   * Returns the location of a draw that contains the given point.
   * @param p The given point
   * @return The location of a draw that contains the given point.
   */
  public abstract Point pick(Point p);

  /**
   * Returns the location of the barycenter of the model.
   * @return The location of the barycenter of the model.
   */
  public abstract Vertex computeBarycenter();

  /**
   * Gets the location of the barycenter of the model.
   * @return The location of the barycenter of the model.
   */
  public Vertex getBarycenter() {
    return this.barycenter;
  }

  /**
   * Sets the location of the barycenter of the model.
   * @param barycenter The location of the barycenter of the model.
   */
  public void setBarycenter(Vertex barycenter) {
    this.barycenter = barycenter;
  }

  /**
   * Clears all composers of the controller.
   */
  public void clearComposers() {
    this.composers.clear();
  }

  /**
   * adds a composer into the controller.
   * @param c The composer to be added
   */
  public void addComposer(Composable c) {
    this.composers.add(c);
  }

  /**
   * Removes a composer from the controller.
   * @param label The composer label
   */
  public void removeComposer(String label) {
    Composable composable;
    Iterator<Composable> it = composers.iterator();
    while (it.hasNext()) {
      composable = it.next();
      if (composable.getLabel().trim().equals(label)) {
        composers.remove(composable);
      }
    }
  }

  /**
   * Gets the view of the controller.
   * @return The view of the controller
   */
  public IView getView() {
    return view;
  }

  /**
   * Sets the view of the controller.
   * @param view The view of to be set
   */
  public void setView(IView view) {
    this.view = view;
  }

  /**
   * Gets a composer.
   * @param label The composer label
   * @return The composer with the given label
   */
  public Composable getComposer(String label) {
    Composable composable;
    Iterator<Composable> it = composers.iterator();
    while (it.hasNext()) {
      composable = it.next();
      if (composable.getLabel().trim().equals(label)) {
        return composable;
      }
    }
    return null;
  }

  /**
   * Gets all the composers of the controller.
   * @return A list with all the composers of the controller
   */
  public ArrayList<Composable> getComposers() {
    return composers;
  }

  /**
   * Sets all the composers of the controller.
   * @param composers A list with all the composers to be set
   */
  public void setComposers(ArrayList<Composable> composers) {
    this.composers = composers;
  }

  /**
   * Returns the selections.
   * @return the selections
   */
  public ArrayList<Object> getSelections() {
    this.selections.add(selectedEdgesList);
    this.selections.add(selectedFacesList);
    this.selections.add(selectedVerticesList);
    return selections;
  }

  /**
   * Sets the selections.
   * @param selections the selections to set
   */
  public void setSelections(ArrayList<Object> selections) {
    this.selections = selections;
  }

  /**
   * Returns the dataStructure.
   * @return the dataStructure
   */
  public HalfEdgeDataStructure getModel() {
    return dataStructure;
  }

  /**
   * Sets the dataStructure.
   * @param dataStructure the dataStructure to set
   */
  public void setModel(HalfEdgeDataStructure dataStructure) {
    this.dataStructure = dataStructure;

    Iterator<Composable> it = composers.iterator();
    while (it.hasNext()) {
      Composable composable = it.next();
      if (composable.getVisualizable().isOn()) {
        composable.setDataStructure(dataStructure);
      }
    }
  }

  /**
   * Returns the list of selected vertices.
   * @return the list of selected vertices
   */
  public ArrayList<Vertex> getSelectedVerticesList() {
    return selectedVerticesList;
  }

  /**
   * Sets the list of selected vertices.
   * @param selectedVerticesList the list of selected vertices to set
   */
  public void setSelectedVerticesList(ArrayList<Vertex> selectedVerticesList) {
    this.selectedVerticesList = selectedVerticesList;
  }

  /**
   * Returns the list of selected edges.
   * @return the list of selected edges
   */
  public ArrayList<Edge> getSelectedEdgesList() {
    return selectedEdgesList;
  }

  /**
   * Sets the list of selected edges.
   * @param selectedEdgesList the list of selected edges to set
   */
  public void setSelectedEdgesList(ArrayList<Edge> selectedEdgesList) {
    this.selectedEdgesList = selectedEdgesList;
  }

  /**
   * Returns the list of selected faces.
   * @return the list of selected faces
   */
  public ArrayList<Face> getSelectedFacesList() {
    return selectedFacesList;
  }

  /**
   * Sets the list of selected faces.
   * @param selectedFacesList the list of selected faces to set
   */
  public void setSelectedFacesList(ArrayList<Face> selectedFacesList) {
    this.selectedFacesList = selectedFacesList;
  }
 
  /**
   * Return the list of selected steel reinforcing bars
   * @return The list of selected bars
   */
  public ArrayList<Edge> getSelectedBarsList() {
    return selectedBarsList;
  }

  /**
   * Set the list of selected steel reinforcing bars
   * @param selectedBarsList The list of selected bars
   */
  public void setSelectedBarsList(ArrayList<Edge> selectedBarsList) {
    this.selectedBarsList = selectedBarsList;
  }

  /**
   * This method gets all the points.
   * @return pointsList the list
   */
  public ArrayList<IPoint3d> getAllPointsList() {
    ArrayList<IPoint3d> pointsList = new ArrayList<IPoint3d>();

    for (int i = 0; i < this.getModel().getEdgesList().size(); i++) {
      Edge edge = this.getModel().getEdgesList().get(i);

      if (edge.getShapeCurve() != null) {
        if (edge.getShapeCurve() instanceof Circle) {

          IPoint3d pCenter = ((Circle) edge.getShapeCurve()).getCenter();
          double r = ((Circle) edge.getShapeCurve()).getRadius();

          pointsList.add(pCenter);
          pointsList.add(new IPoint3d(pCenter.getX() - r, pCenter.getY(), pCenter.getZ()));
          pointsList.add(new IPoint3d(pCenter.getX(), pCenter.getY() + r, pCenter.getZ()));
          pointsList.add(new IPoint3d(pCenter.getX() + r, pCenter.getY(), pCenter.getZ()));
          pointsList.add(new IPoint3d(pCenter.getX(), pCenter.getY() - r, pCenter.getZ()));

        } else {

          if (edge.getShapeCurve() instanceof Arc) {
            pointsList.add(((Arc) edge.getShapeCurve()).getStart());
            pointsList.add(((Arc) edge.getShapeCurve()).getEnd());
            pointsList.add(((Arc) edge.getShapeCurve()).getCenter());
            pointsList.add(((Arc) edge.getShapeCurve())
                .getAuxiliarPoints()[((Arc) edge.getShapeCurve()).getAuxiliarPoints().length / 2]);
          }

          if (edge.getShapeCurve() instanceof QuadraticCurve) {
            pointsList.add(((QuadraticCurve) edge.getShapeCurve()).getPIni());
            pointsList.add(((QuadraticCurve) edge.getShapeCurve()).getPEnd());
            pointsList.add(((QuadraticCurve) edge.getShapeCurve()).getControlPoint());

          }

          if (edge.getShapeCurve() instanceof CubicCurve) {
            pointsList.add(((CubicCurve) edge.getShapeCurve()).getPIni());
            pointsList.add(((CubicCurve) edge.getShapeCurve()).getPEnd());
            pointsList.add(((CubicCurve) edge.getShapeCurve()).getControlPoint1());
            pointsList.add(((CubicCurve) edge.getShapeCurve()).getControlPoint2());

          }

          if (edge.getShapeCurve() instanceof L3Curve) {
            pointsList.add(((L3Curve) edge.getShapeCurve()).getPIni());
            pointsList.add(((L3Curve) edge.getShapeCurve()).getPEnd());
            pointsList.add(((L3Curve) edge.getShapeCurve()).getP2());

          }

          if (edge.getShapeCurve() instanceof L4Curve) {
            pointsList.add(((L4Curve) edge.getShapeCurve()).getPIni());
            pointsList.add(((L4Curve) edge.getShapeCurve()).getPEnd());
            pointsList.add(((L4Curve) edge.getShapeCurve()).getP2());
            pointsList.add(((L4Curve) edge.getShapeCurve()).getP3());

          }

          if (edge.getShapeCurve() instanceof Group) {
            pointsList.add(((CubicCurve) edge.getShapeCurve()).getPIni());
            pointsList.add(((CubicCurve) edge.getShapeCurve()).getPEnd());

          }
        }
      }

    }

    for (int i = 0; i < this.getModel().getVerticesList().size(); i++) {
      if (!pointsList.contains(this.getModel().getVerticesList().get(i).getCoords())) {
        pointsList.add(this.getModel().getVerticesList().get(i).getCoords());
      }
    }

    return pointsList;
  }

  /**
   * Calculates the maxX.
   * @param pointList the points list.
   * @return maxX the maximum x.
   */
  public double calculeMaxX(ArrayList<IPoint3d> pointList) {
    double maxX = pointList.get(0).getX();
    for (int i = 0; i < pointList.size(); i++) {
      if (pointList.get(i).getX() >= maxX) {
        maxX = pointList.get(i).getX();
      }
    }
    return maxX;
  }

  /**
   * Calculates the maxY.
   * @param pointList the points list.
   * @return maxY the maximum y.
   */
  public double calculeMaxY(ArrayList<IPoint3d> pointList) {
    double maxY = pointList.get(0).getY();
    for (int i = 0; i < pointList.size(); i++) {
      if (pointList.get(i).getY() >= maxY) {
        maxY = pointList.get(i).getY();
      }
    }
    return maxY;
  }

  /**
   * Calculates the maxZ.
   * @param pointList the points list.
   * @return maxZ the maximum z.
   */
  public double calculeMaxZ(ArrayList<IPoint3d> pointList) {
    double maxZ = pointList.get(0).getZ();
    for (int i = 0; i < pointList.size(); i++) {
      if (pointList.get(i).getZ() >= maxZ) {
        maxZ = pointList.get(i).getZ();
      }
    }
    return maxZ;
  }

  /**
   * Calculates the minX. 
   * @param pointList the points list.
   * @return minX the minimum x.
   */
  public double calculeMinX(ArrayList<IPoint3d> pointList) {
    double minX = pointList.get(0).getX();
    for (int i = 0; i < pointList.size(); i++) {
      if (pointList.get(i).getX() <= minX) {
        minX = pointList.get(i).getX();
      }
    }
    return minX;
  }

  /**
   * Calculates the minY.
   * @param pointList the points list.
   * @return minY the minimum y.
   */
  public double calculeMinY(ArrayList<IPoint3d> pointList) {
    double minY = pointList.get(0).getY();
    for (int i = 0; i < pointList.size(); i++) {
      if (pointList.get(i).getY() <= minY) {
        minY = pointList.get(i).getY();
      }
    }
    return minY;
  }

  /**
   * Calculates the minZ.
   * @param pointList the points list.
   * @return minZ the minimum z.
   */
  public double calculeMinZ(ArrayList<IPoint3d> pointList) {
    double minZ = pointList.get(0).getZ();
    for (int i = 0; i < pointList.size(); i++) {
      if (pointList.get(i).getZ() <= minZ) {
        minZ = pointList.get(i).getZ();
      }
    }
    return minZ;
  }

  /**
   * Returns the data structure vertices list.
   * @return the data structure vertices list.
   */
  public LinkedList<Vertex> getVertices() {
    return vertices;
  }

  /**
   * Set the data structure vertices list.
   * @param vertices vertices list.
   */
  public void setVertices(LinkedList<Vertex> vertices) {
    this.vertices = vertices;
  }

  /**
   * Returns the boolean.
   * @return the first the boolean.
   */
  public boolean isFirst() {
    return first;
  }

  /**
   * Sets the boolean to first.
   * @param first the first to set
   */
  public void setFirst(boolean first) {
    this.first = first;
  }

}