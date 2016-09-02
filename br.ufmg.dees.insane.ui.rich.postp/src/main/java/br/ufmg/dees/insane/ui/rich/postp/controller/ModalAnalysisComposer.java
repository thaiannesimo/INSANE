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
import br.ufmg.dees.insane.commons.draw.Draw;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.ui.rich.postp.view.MeshVisualizable;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import com.jogamp.opengl.GLAutoDrawable;

import java.awt.Point;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.ListIterator;

/**
 * The class compose the modal analysis results.
 * 
 * @author Samuel Silva Penna
 * @since September 2007
 */
public class ModalAnalysisComposer implements Composable {

  private IView view;
  private ArrayList<Draw> verticesStateDraw = new ArrayList<Draw>();
  private ArrayList<Draw> edgesOnMeshStateDraw = new ArrayList<Draw>();
  public static final String EDGES_COMPOSER = "EDGES_COMPOSER";
  private LinkedList<Edge> edges;
  private LinkedList<Vertex> vertices;
  // private PostpViewState postpViewState;

  private MeshVisualizable meshVisualizable;

  private double param = 1.0;
  private double delta = -0.1;
  private int cont = 0;

  /**
   * The Constructor method for this class.
   */
  public ModalAnalysisComposer() {

  }

  /**
   * The Constructor method for this class.
   * 
   * @param view the view
   * @param model the mopdel
   */
  public ModalAnalysisComposer(IView view, HalfEdgeDataStructure model) {
    this.view = (IView) view;
    this.edges = model.getEdgesList();
    this.vertices = model.getVerticesList();
    // this.postpViewState = ((PostpViewState) view.getViewState());
    this.meshVisualizable = ((PostpViewState) this.view.getViewState()).getMeshVisualizable();
  }

  /** {@inheritDoc} */

  public void compose() {

  }

  /**
   * The method compose the vertices.
   * 
   * @param param the scale parameter
   */
  private void composeVertices(double param) {
    String keyX = meshVisualizable.getXKey();
    String keyY = meshVisualizable.getYKey();
    String keyZ = meshVisualizable.getZKey();
    verticesStateDraw = new ArrayList<Draw>();
    IMatrix m = view.getViewState().getGeoTransform().getMatrix();
    for (int i = 0; i < this.vertices.size(); i++) {
      Vertex vertex = this.vertices.get(i);

      if ((Double) vertex.getValue(keyX) == null) {
        vertex.setValue(keyX, new Double(0));
      }
      if ((Double) vertex.getValue(keyY) == null) {
        vertex.setValue(keyY, new Double(0));
      }
      if ((Double) vertex.getValue(keyZ) == null) {
        vertex.setValue(keyZ, new Double(0));
      }

      double x = vertex.getCoords().getX()
          + (((Double) vertex.getValue(keyX)).doubleValue() * meshVisualizable.getXScale() * param);
      double y = vertex.getCoords().getY()
          + (((Double) vertex.getValue(keyY)).doubleValue() * meshVisualizable.getYScale() * param);
      double z = vertex.getCoords().getZ()
          + (((Double) vertex.getValue(keyZ)).doubleValue() * meshVisualizable.getZScale() * param);

      IMatrix pt = new IMatrix(1, 4);
      pt.setElement(0, 0, x);
      pt.setElement(0, 1, y);
      pt.setElement(0, 2, z);
      pt.setElement(0, 3, 1);
      pt.mul(m);
      // Point p = ((IViewJOGL)
      // this.view).getDrawingAreaJOGL().getViewPoint(pt.getElement(0,
      // 0), pt.getElement(0, 1));

      // MarkDraw point = new MarkDraw(p, "POINT", 2, (byte) 1, (byte) 10);
      // verticesStateDraw.add(point);
    }
  }

  /**
   * The method compose the edges.
   * 
   * @param param the scale parameter
   */
  private void composeEdges(double param) {
    String keyX = meshVisualizable.getXKey();
    String keyY = meshVisualizable.getYKey();
    String keyZ = meshVisualizable.getZKey();
    edgesOnMeshStateDraw = new ArrayList<Draw>();
    for (int i = 0; i < this.edges.size(); i++) {
      Edge edge = this.edges.get(i);
      Vertex v1 = edge.getVStart();
      Vertex v2 = edge.getVEnd();

      if (v1.getValue(keyX) == null) {
        v1.setValue(keyX, new Double(0));
      }
      if (v1.getValue(keyY) == null) {
        v1.setValue(keyY, new Double(0));
      }
      if (v1.getValue(keyZ) == null) {
        v1.setValue(keyZ, new Double(0));
      }

      if (v2.getValue(keyX) == null) {
        v2.setValue(keyX, new Double(0));
      }
      if (v2.getValue(keyY) == null) {
        v2.setValue(keyY, new Double(0));
      }
      if (v2.getValue(keyZ) == null) {
        v2.setValue(keyZ, new Double(0));
      }

      // double x1 = v1.getCoords().getX() + ((Double)
      // v1.getValue(keyX)).doubleValue() *
      // meshVisualizable.getXScale() * param;
      // double y1 = v1.getCoords().getY() + ((Double)
      // v1.getValue(keyY)).doubleValue() *
      // meshVisualizable.getYScale() * param;
      // double z1 = v1.getCoords().getZ() + ((Double)
      // v1.getValue(keyZ)).doubleValue() *
      // meshVisualizable.getZScale() * param;
      //
      // double x2 = v2.getCoords().getX() + ((Double)
      // v2.getValue(keyX)).doubleValue() *
      // meshVisualizable.getXScale() * param;
      // double y2 = v2.getCoords().getY() + ((Double)
      // v2.getValue(keyY)).doubleValue() *
      // meshVisualizable.getYScale() * param;
      // double z2 = v2.getCoords().getZ() + ((Double)
      // v2.getValue(keyZ)).doubleValue() *
      // meshVisualizable.getZScale() * param;

      // LineDraw line = new LineDraw(new IPoint3d(x1, y1, z1), new IPoint3d(x2,
      // y2, z2),
      // this.view, edge);
      // edgesOnMeshStateDraw.add(line);
    }
  }

  /** {@inheritDoc} */

  public void display(GLAutoDrawable drawable) {
    if (((PostpViewState) this.view.getViewState()).isAnimationActiveted()) {
      composeVertices(param);
      composeEdges(param);
      drawEdges(drawable);
      drawVertices(drawable);
      param += delta;
      if (cont == 20) {
        delta = delta * -1;
        cont = 0;
      }
      cont++;
    } else {
      param = 1.0;
      composeVertices(param);
      composeEdges(param);
      // drawEdges(g);
      // drawVertices(g);
    }
  }

  /**
   * The method draws the vertices.
   * 
   * @param drawable drawable gl.
   */
  private void drawVertices(GLAutoDrawable drawable) {
    // VertexVisualizable vertexVisualizable =
    // this.postpViewState.getVertexVisualizable();
    // VertexStateVisualizable vertexStateVisualizable =
    // this.postpViewState.getVertexStateVisualizable();
    for (int i = 0; i < this.verticesStateDraw.size(); i++) {
      // MarkDraw point = ((MarkDraw) verticesStateDraw.get(i));
      // point.setMarkColor(vertexStateVisualizable.getColor());
      // point.setSize(new Dimension(vertexVisualizable.getMarkSize(),
      // vertexVisualizable.getMarkSize()));
      // point.setType(vertexVisualizable.getMarkType());
      // point.draw(g);
    }
  }

  /**
   * The method draws the vertices.
   * 
   * @param drawable drawable gl.
   */
  private void drawEdges(GLAutoDrawable drawable) {
    // EdgeStateVisualizable edgeVisualizable =
    // this.postpViewState.getEdgeStateVisualizable();
    // Draw draw;
    ListIterator<Draw> sts = edgesOnMeshStateDraw.listIterator();
    while (sts.hasNext()) {
      // draw = sts.next();
      // ((LineDraw) draw).setColor(edgeVisualizable.getColor());
      // ((LineDraw) draw).setWidth(edgeVisualizable.getWidth());
      // draw.draw(g);
    }
  }

  /**
   * The method reset the values used to animate the modal vibration.
   */
  public void reset() {
    param = 1.0;
    delta = -0.1;
    cont = 0;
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
    return ModalAnalysisComposer.EDGES_COMPOSER;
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
    return meshVisualizable;
  }

  /** {@inheritDoc} */

  public void setVisualizable(Visualizable visualizable) {
    this.meshVisualizable = (MeshVisualizable) visualizable;

  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.commons.controller.Composable#getDataStructure()
   * @return heds
   */
  public HalfEdgeDataStructure getDataStructure() {
    // TODO Auto-generated method stub
    return null;
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.commons.controller.Composable#isOn()
   * @return true or false
   */
  public boolean isOn() {
    // TODO Auto-generated method stub
    return false;
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.commons.controller.Composable#removeAll()
   */
  public void removeAll() {
    // TODO Auto-generated method stub

  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.commons.controller.Composable#select(br.ufmg.dees.insane.util.geometry.IPoint3d)
   * @param p ip3d
   */
  public void select(IPoint3d p) {
    // TODO Auto-generated method stub

  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.commons.controller.Composable#setDataStructure(br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure)
   * @param dataStructure heds
   */
  public void setDataStructure(HalfEdgeDataStructure dataStructure) {
    // TODO Auto-generated method stub

  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.commons.controller.Composable#setIsOn(boolean)
   * @param isOn true or false
   */
  public void setIsOn(boolean isOn) {
    // TODO Auto-generated method stub

  }

}
