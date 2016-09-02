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
import br.ufmg.dees.insane.commons.draw.LineDraw;
import br.ufmg.dees.insane.commons.visualizable.EdgeVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.ui.rich.postp.view.MeshVisualizable;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpView;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import com.jogamp.opengl.GL2;
import com.jogamp.opengl.GLAutoDrawable;

import java.awt.Color;
import java.awt.Point;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.ListIterator;

/**
 * The class compose the edges.
 * 
 * @author Samuel Penna
 * @since September 2008
 */
public class EdgesComposer implements Composable {

  private PostpView view;
  private ArrayList<LineDraw> edgesDraw = new ArrayList<LineDraw>();
  private LinkedList<Edge> edges;
  private EdgeVisualizable edgeVisualizable;
  private MeshVisualizable meshVisualizable;

  public static final String EDGES_COMPOSER = "EDGES_COMPOSER";

  /**
   * The Default constructor.
   */
  public EdgesComposer() {

  }

  /**
   * The Constructor method for this class.
   * 
   * @param view The view of this controller.
   * @param model model.
   */
  public EdgesComposer(PostpView view, HalfEdgeDataStructure model) {
    this.view = view;
    this.edges = model.getEdgesList();
    this.edgeVisualizable = view.getViewState().getEdgeVisualizable();
    this.meshVisualizable = ((PostpViewState) view.getViewState()).getMeshVisualizable();
  }

  /** {@inheritDoc} */

  public synchronized void compose() {
    if (meshVisualizable.isMeshOnOff()) {
      if (((PostpController) view.getController()).getVisibleEdgesList().size() == 0) {
        edgesCompose();
      } else {
        edgesComposeSelection();
      }
    }
  }

  /**
   * Compose edges.
   */
  private synchronized void edgesCompose() {
    edgesDraw = new ArrayList<LineDraw>();
    for (int i = 0; i < this.edges.size(); i++) {
      Edge edge = this.edges.get(i);

      boolean cntrl = edge.getLeftHalfEdge().getLoop().getFace().getPlanarSubdivision().getValues()
          .containsKey("info");
      if (cntrl) {
        String info = (String) edge.getLeftHalfEdge().getLoop().getFace().getPlanarSubdivision()
            .getValue("info");
        if (info.equals("Reinforcement_Bar")) {
          LineDraw line = new LineDraw(edge.getVStart().getCoords(), edge.getVEnd().getCoords(),
              this.view, edge);
          line.setWidth(3.0f);
          line.setStippled(true);
          line.setColor(new Color(200, 0, 0));
          this.edgesDraw.add(line);
        }
      } else {
        if (!edgeVisualizable.getInvisibleList().contains(edge)) {
          LineDraw line = new LineDraw(edge.getVStart().getCoords(), edge.getVEnd().getCoords(),
              this.view, edge);
          line.setColor(this.edgeVisualizable.getColor());
          ((LineDraw) line).setWidth(this.edgeVisualizable.getWidth());
          ((LineDraw) line).setIntensity(this.edgeVisualizable.getIntensity());
          ((LineDraw) line).setBlend(this.edgeVisualizable.isBlend());
          edgesDraw.add(line);
        }
      }
    }
  }

  /**
   * Compose edges.
   */
  private synchronized void edgesComposeSelection() {
    edgesDraw = new ArrayList<LineDraw>();
    for (int i = 0; i < this.edges.size(); i++) {
      Edge edge = this.edges.get(i);
      if (((PostpController) view.getController()).getVisibleEdgesList().contains(edge)) {
        LineDraw line = new LineDraw(edge.getVStart().getCoords(), edge.getVEnd().getCoords());
        edgesDraw.add(line);
      }
    }
  }

  /** {@inheritDoc} */
  public void display(GLAutoDrawable drawable) {
    GL2 gl = drawable.getGL().getGL2();
    if (this.edgeVisualizable.isOn()) {
      LineDraw draw;
      ListIterator<LineDraw> sts = edgesDraw.listIterator();
      while (sts.hasNext()) {
        draw = sts.next();
        // draw.setColor(this.edgeVisualizable.getColor());
        // ((LineDraw) draw).setWidth(this.edgeVisualizable.getWidth());
        // ((LineDraw) draw).setIntensity(this.edgeVisualizable.getIntensity());
        // ((LineDraw) draw).setBlend(this.edgeVisualizable.isBlend());

        if (view.getController().getSelectedEdgesList().contains(draw.getRepresents())) {
          draw.setSelected(true);
          draw.setColor(view.getViewState().getSelectionVisualizable().getEdgeSelectedColor());
          draw.setWidth(edgeVisualizable.getWidth());
        } else {
          draw.setColor(edgeVisualizable.getColor());
          draw.setWidth(edgeVisualizable.getWidth());
        }
        draw.draw(gl);
      }
    }
  }

  /** {@inheritDoc} */
  public void select(Point p) {
    // if (edgeVisualizable.isSelectable()) {
    for (int i = 0; i < edgesDraw.size(); i++) {
      LineDraw draw = edgesDraw.get(i);
      if (draw.contains(p) & !this.view.getController().getSelectedEdgesList()
          .contains((Edge) draw.getRepresents())) {
        this.view.getController().getSelectedEdgesList().add((Edge) draw.getRepresents());
        this.view.getController().getSelections().add((Edge) draw.getRepresents());
      } else if (draw.contains(p) & this.view.getController().getSelectedEdgesList()
          .contains((Edge) draw.getRepresents())) {
        this.view.getController().getSelectedEdgesList().remove((Edge) draw.getRepresents());
        this.view.getController().getSelections().remove((Edge) draw.getRepresents());
      }
    } // end of "for"
    this.view.getDrawingArea().recompose();
    // } // end of "if"
  }

  /** {@inheritDoc} */
  public void select(IPoint3d p) {
    // if (edgeVisualizable.isSelectable()) {

    for (int i = 0; i < edgesDraw.size(); i++) {
      LineDraw draw = edgesDraw.get(i);

      if (draw.contains(p) & !this.view.getController().getSelectedEdgesList()
          .contains((Edge) draw.getRepresents())) {
        this.view.getController().getSelectedEdgesList().add((Edge) draw.getRepresents());
        this.view.getController().getSelections().add((Edge) draw.getRepresents());
      } else if (draw.contains(p) & this.view.getController().getSelectedEdgesList()
          .contains((Edge) draw.getRepresents())) {
        this.view.getController().getSelectedEdgesList().remove((Edge) draw.getRepresents());
        this.view.getController().getSelections().remove((Edge) draw.getRepresents());
      }
    } // end of "for"
    this.view.getDrawingArea().recompose();
    // } // end of "if"
  }

  /** {@inheritDoc} */
  public void selectAll() {
    // if (edgeVisualizable.isSelectable()) {

    for (int i = 0; i < edgesDraw.size(); i++) {
      LineDraw draw = edgesDraw.get(i);
      if (!this.view.getController().getSelectedEdgesList().contains((Edge) draw.getRepresents())) {
        this.view.getController().getSelectedEdgesList().add((Edge) draw.getRepresents());
      }
    } // end of "for"
    this.view.getDrawingArea().recompose();
    // } // end of "if"
  }

  /** {@inheritDoc} */

  public String getLabel() {
    return EdgesComposer.EDGES_COMPOSER;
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
    return edgeVisualizable;
  }

  /** {@inheritDoc} */

  public void setVisualizable(Visualizable visualizable) {
    this.edgeVisualizable = (EdgeVisualizable) visualizable;

  }

  /** {@inheritDoc} */
  public boolean isOn() {
    return false;
  }

  /** {@inheritDoc} */
  public void setIsOn(boolean arg0) {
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

}
