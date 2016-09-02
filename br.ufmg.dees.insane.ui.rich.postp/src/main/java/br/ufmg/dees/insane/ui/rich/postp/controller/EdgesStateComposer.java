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
import br.ufmg.dees.insane.commons.draw.LineDraw;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.visualizable.EdgeStateVisualizable;
import br.ufmg.dees.insane.commons.visualizable.EdgeVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.ui.rich.postp.view.MeshVisualizable;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import com.jogamp.opengl.GL2;
import com.jogamp.opengl.GLAutoDrawable;

import java.awt.Point;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.ListIterator;

/**
 * The class compose the edges.
 * 
 * @author Samuel Silva Penna
 * @since September 2007
 */
public class EdgesStateComposer implements Composable {

  private IView view;
  private ArrayList<Draw> edgesOnMeshStateDraw = new ArrayList<Draw>();
  private LinkedList<Edge> edges;
  private EdgeStateVisualizable edgeStateVisualizable;
  private EdgeVisualizable edgeVisualizable;
  private MeshVisualizable meshVisualizable;

  public static final String EDGES_COMPOSER = "EDGES_COMPOSER";

  /**
   * The Default constructor.
   */
  public EdgesStateComposer() {

  }

  /**
   * The Constructor method for this class.
   * 
   * @param view The view of this controller.
   * @param model model.
   */
  public EdgesStateComposer(IView view, HalfEdgeDataStructure model) {
    this.view = view;
    this.edges = model.getEdgesList();
    this.edgeStateVisualizable = view.getViewState().getEdgeStateVisualizable();
    this.edgeVisualizable = view.getViewState().getEdgeVisualizable();
    this.meshVisualizable = ((PostpViewState) view.getViewState()).getMeshVisualizable();
  }

  /** {@inheritDoc} */
  public synchronized void compose() {
    if (this.edgeStateVisualizable.isOn() && meshVisualizable.isMeshStateOnOff()
        && !this.view.getViewState().isInAction()) {
      if (((PostpController) view.getController()).getVisibleEdgesList().size() == 0) {
        edgesCompose();
      } else {
        edgesComposeSelection();
      }
    }
  }

  /**
   * Compose the edges.
   */
  private synchronized void edgesCompose() {
    String keyX = meshVisualizable.getXKey();
    String keyY = meshVisualizable.getYKey();
    String keyZ = meshVisualizable.getZKey();
    edgesOnMeshStateDraw = new ArrayList<Draw>();

    for (int i = 0; i < this.edges.size(); i++) {
      Edge edge = this.edges.get(i);
      if (!edgeVisualizable.getInvisibleList().contains(edge)) {
        Vertex v1 = edge.getVStart();
        Vertex v2 = edge.getVEnd();

        double value1X = 0.0;
        double value1Y = 0.0;
        double value1Z = 0.0;
        double value2X = 0.0;
        double value2Y = 0.0;
        double value2Z = 0.0;

        if (v1.getValues().containsKey(keyX)) {
          value1X = (Double) v1.getValue(keyX);
        }
        if (v1.getValues().containsKey(keyY)) {
          value1Y = (Double) v1.getValue(keyY);
        }
        if (v1.getValues().containsKey(keyZ)) {
          value1Z = (Double) v1.getValue(keyZ);
        }

        if (v2.getValues().containsKey(keyX)) {
          value2X = (Double) v2.getValue(keyX);
        }
        if (v2.getValues().containsKey(keyY)) {
          value2Y = (Double) v2.getValue(keyY);
        }
        if (v2.getValues().containsKey(keyZ)) {
          value2Z = (Double) v2.getValue(keyZ);
        }

        double x1 = v1.getCoords().getX() + value1X * meshVisualizable.getXScale();
        double y1 = v1.getCoords().getY() + value1Y * meshVisualizable.getYScale();
        double z1 = v1.getCoords().getZ() + value1Z * meshVisualizable.getZScale();

        double x2 = v2.getCoords().getX() + value2X * meshVisualizable.getXScale();
        double y2 = v2.getCoords().getY() + value2Y * meshVisualizable.getYScale();
        double z2 = v2.getCoords().getZ() + value2Z * meshVisualizable.getZScale();

        LineDraw line = new LineDraw(new IPoint3d(x1, y1, z1), new IPoint3d(x2, y2, z2), this.view,
            edge);
        edgesOnMeshStateDraw.add(line);
      }
    }
  }

  /**
   * Compose the edges.
   */
  private synchronized void edgesComposeSelection() {
    String keyX = meshVisualizable.getXKey();
    String keyY = meshVisualizable.getYKey();
    String keyZ = meshVisualizable.getZKey();
    edgesOnMeshStateDraw = new ArrayList<Draw>();

    for (int i = 0; i < this.edges.size(); i++) {
      Edge edge = this.edges.get(i);
      if (((PostpController) view.getController()).getVisibleEdgesList().contains(edge)) {
        Vertex v1 = edge.getVStart();
        Vertex v2 = edge.getVEnd();

        double value1X = 0.0;
        double value1Y = 0.0;
        double value1Z = 0.0;
        double value2X = 0.0;
        double value2Y = 0.0;
        double value2Z = 0.0;

        if (v1.getValues().containsKey(keyX)) {
          value1X = (Double) v1.getValue(keyX);
        }
        if (v1.getValues().containsKey(keyY)) {
          value1Y = (Double) v1.getValue(keyY);
        }
        if (v1.getValues().containsKey(keyZ)) {
          value1Z = (Double) v1.getValue(keyZ);
        }

        if (v2.getValues().containsKey(keyX)) {
          value2X = (Double) v2.getValue(keyX);
        }
        if (v2.getValues().containsKey(keyY)) {
          value2Y = (Double) v2.getValue(keyY);
        }
        if (v2.getValues().containsKey(keyZ)) {
          value2Z = (Double) v2.getValue(keyZ);
        }

        double x1 = v1.getCoords().getX() + value1X * meshVisualizable.getXScale();
        double y1 = v1.getCoords().getY() + value1Y * meshVisualizable.getYScale();
        double z1 = v1.getCoords().getZ() + value1Z * meshVisualizable.getZScale();

        double x2 = v2.getCoords().getX() + value2X * meshVisualizable.getXScale();
        double y2 = v2.getCoords().getY() + value2Y * meshVisualizable.getYScale();
        double z2 = v2.getCoords().getZ() + value2Z * meshVisualizable.getZScale();

        LineDraw line = new LineDraw(new IPoint3d(x1, y1, z1), new IPoint3d(x2, y2, z2), this.view,
            edge);
        edgesOnMeshStateDraw.add(line);
      }
    }
  }

  /** {@inheritDoc} */
  public void display(GLAutoDrawable dr) {
    GL2 gl = dr.getGL().getGL2();
    if (this.edgeStateVisualizable.isOn() && meshVisualizable.isMeshStateOnOff()
        && !this.view.getViewState().isInAction()) {
      Draw draw;
      ListIterator<Draw> sts = edgesOnMeshStateDraw.listIterator();
      while (sts.hasNext()) {
        draw = sts.next();
        ((LineDraw) draw).setColor(this.edgeStateVisualizable.getColor());
        ((LineDraw) draw).setWidth(this.edgeStateVisualizable.getWidth());
        ((LineDraw) draw).setIntensity(this.edgeStateVisualizable.getIntensity());
        ((LineDraw) draw).setBlend(this.edgeStateVisualizable.isBlend());
        draw.draw(gl);
      }
    }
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
    return EdgesStateComposer.EDGES_COMPOSER;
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
    return edgeStateVisualizable;
  }

  /** {@inheritDoc} */
  public void setVisualizable(Visualizable visualizable) {
    this.edgeStateVisualizable = (EdgeStateVisualizable) visualizable;
  }

  /** {@inheritDoc} */
  public boolean isOn() {
    return this.view.getViewState().getEdgeStateVisualizable().isOn();
  }

  /** {@inheritDoc} */
  public void setIsOn(boolean isOn) {
    this.view.getViewState().getEdgeStateVisualizable().setIsOn(isOn);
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
