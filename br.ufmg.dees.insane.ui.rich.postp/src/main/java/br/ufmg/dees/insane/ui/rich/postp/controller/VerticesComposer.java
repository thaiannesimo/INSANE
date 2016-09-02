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
import br.ufmg.dees.insane.commons.draw.PointDraw;
import br.ufmg.dees.insane.commons.view.jogl.DrawingArea;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.visualizable.VertexVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import com.jogamp.opengl.GL2;
import com.jogamp.opengl.GLAutoDrawable;
import com.jogamp.opengl.util.gl2.GLUT;

import java.awt.Point;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.ListIterator;
import java.util.Locale;

/**
 * The class compose the vertices.
 * 
 * @author Samuel Silva Penna
 * @since September 2007
 */
public class VerticesComposer implements Composable {

  private IView view;
  private DrawingArea da;
  private PostpController controller;
  private ArrayList<Draw> verticesDraw = new ArrayList<Draw>();
  private ArrayList<Draw> selectedVerticesDraw = new ArrayList<Draw>();
  private LinkedList<Vertex> selectedVertex = new LinkedList<Vertex>();
  public static final String VERTICES_COMPOSER = "VERTICES_COMPOSER";
  private LinkedList<Vertex> vertices;
  private VertexVisualizable vertexVisualizable;
  private GLUT glut = new GLUT();

  /**
   * The Constructor method for this class.
   */
  public VerticesComposer() {

  }

  /**
   * The Constructor method for this class.
   * 
   * @param view the view.
   * @param model model
   */
  public VerticesComposer(IView view, HalfEdgeDataStructure model) {
    this.view = (IView) view;
    da = this.view.getDrawingArea();
    controller = (PostpController) this.view.getController();
    this.vertices = model.getVerticesList();
    this.vertexVisualizable = ((PostpViewState) this.view.getViewState()).getVertexVisualizable();
  }

  /** {@inheritDoc} */

  public synchronized void compose() {
    if (vertexVisualizable.isOn() && !(this.view.getViewState().isInAction())) {
      if (((PostpController) ((IView) view).getController()).getVisibleVerticesList().size() == 0) {
        composeVerticesDraw();
      } else {
        composeVerticesSelection();
      }
    }
  }

  /**
   * The method compose the vertices.
   */
  private synchronized void composeVerticesDraw() {
    verticesDraw = new ArrayList<Draw>();
    for (int i = 0; i < vertices.size(); i++) {
      if (!vertexVisualizable.getInvisibleList().contains(vertices.get(i))) {
        IPoint3d coords = vertices.get(i).getCoords();
        PointDraw pD = new PointDraw(coords, (IView) this.view, vertices.get(i));
        pD.setSize(this.view.getViewState().getVertexVisualizable().getMarkSize());
        verticesDraw.add(pD);
      }
    }
  }

  /**
   * The method compose the vertices.
   */
  private synchronized void composeVerticesSelection() {
    selectedVerticesDraw = new ArrayList<Draw>();
    ArrayList<Vertex> visibleVerticesList = controller.getVisibleVerticesList();
    for (int i = 0; i < visibleVerticesList.size(); i++) {
      Vertex vertex = visibleVerticesList.get(i);
      if (((PostpController) ((IView) view).getController()).getVisibleVerticesList()
          .contains(vertex)) {
        IPoint3d coords = vertex.getCoords();
        PointDraw pD = new PointDraw(coords, (IView) this.view, vertex);
        pD.setSize(this.view.getViewState().getVertexVisualizable().getMarkSize());
        selectedVerticesDraw.add(pD);
      }
    }
  }

  /** {@inheritDoc} */
  public void display(GLAutoDrawable drawable) {
    if (vertexVisualizable.isOn() && !(this.view.getViewState().isInAction())) {
      drawVertices(drawable);
    }
  }

  /**
   * Auxiliar method.
   * 
   * @param dr drawable.
   */
  private void drawVertices(GLAutoDrawable dr) {
    double delta = ((IView) this.view).getViewState().getGeneralVisualizable().getDrawUnit()
        / 200.0;
    GL2 gl = dr.getGL().getGL2();
    for (int i = 0; i < verticesDraw.size(); i++) {
      PointDraw pD = (PointDraw) verticesDraw.get(i);
      Vertex v = (Vertex) pD.getRepresents();
      if (controller.getSelectedVerticesList().contains(v)) {
        pD.setSelected(true);
        pD.setSize(this.view.getViewState().getVertexVisualizable().getMarkSize());
        pD.setColor(view.getViewState().getSelectionVisualizable().getVertexSelectedColor());
        pD.draw(gl);
      } else {
        pD.setColor(vertexVisualizable.getColor());
        pD.setSize(this.view.getViewState().getVertexVisualizable().getMarkSize());
        pD.draw(gl);
      }

      if (this.getVisualizable().isLabelOn()
          && !((VertexVisualizable) this.getVisualizable()).isCoordsOn()) {
        gl.glRasterPos3f((float) (v.getCoords().getX() - delta),
            (float) (v.getCoords().getY() - delta), (float) (v.getCoords().getZ()));
        glut.glutBitmapString(vertexVisualizable.getFontOpenGL(),
            ((Vertex) verticesDraw.get(i).getRepresents()).getId());
      }

      if (!this.getVisualizable().isLabelOn()
          && ((VertexVisualizable) this.getVisualizable()).isCoordsOn()) {
        float x = (float) (v.getCoords().getX());
        float y = (float) (v.getCoords().getY());
        float z = (float) (v.getCoords().getZ());

        NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.UK);
        numberFormat.setMaximumFractionDigits(3);

        gl.glRasterPos3f((float) (x + delta), (float) (y + delta), (float) z);
        glut.glutBitmapString(vertexVisualizable.getFontOpenGL(), "" + "(" + numberFormat.format(x)
            + ", " + numberFormat.format(y) + ", " + numberFormat.format(z) + ")");

      }

      if (this.getVisualizable().isLabelOn()
          && ((VertexVisualizable) this.getVisualizable()).isCoordsOn()) {
        float x = (float) (v.getCoords().getX());
        float y = (float) (v.getCoords().getY());
        float z = (float) (v.getCoords().getZ());

        NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.UK);
        numberFormat.setMaximumFractionDigits(3);

        gl.glRasterPos3f((float) (x + delta), (float) (y + delta), (float) z);
        glut.glutBitmapString(vertexVisualizable.getFontOpenGL(),
            ((Vertex) verticesDraw.get(i).getRepresents()).getId() + "" + "-" + "("
                + numberFormat.format(x) + ", " + numberFormat.format(y) + ", "
                + numberFormat.format(z) + ")");
      }
    }
  }

  /** {@inheritDoc} */
  public void select(Point p) {
    if (vertexVisualizable.isSelectable()) {
      for (int i = 0; i < verticesDraw.size(); i++) {
        PointDraw draw = (PointDraw) verticesDraw.get(i);
        if (draw.contains(p)
            & !controller.getSelectedVerticesList().contains((Vertex) draw.getRepresents())) {
          controller.getSelectedVerticesList().add((Vertex) draw.getRepresents());
        } // end of "if"
      } // end of "for"
      da.recompose();
    } // end of "if"
  }

  /** {@inheritDoc} */
  public void selectAll() {
    if (vertexVisualizable.isSelectable()) {
      for (int i = 0; i < verticesDraw.size(); i++) {
        PointDraw draw = (PointDraw) verticesDraw.get(i);
        if (!controller.getSelectedVerticesList().contains((Vertex) draw.getRepresents())) {
          controller.getSelectedVerticesList().add((Vertex) draw.getRepresents());
        }
      }
      da.recompose();
    }
  }

  /** {@inheritDoc} */
  public String getLabel() {
    return VerticesComposer.VERTICES_COMPOSER;
  }

  /** {@inheritDoc} */
  public boolean contains(IPoint3d arg0) {
    // TODO Auto-generated method stub
    return false;
  }

  /** {@inheritDoc} */
  public void deSelectAll() {
    controller.getSelectedVerticesList().clear();
    da.recompose();
  }

  /**
   * @return true or false
   */
  public boolean isSelected() {
    Draw draw;
    ListIterator<Draw> vtx = verticesDraw.listIterator();
    while (vtx.hasNext()) {
      draw = vtx.next();
      if (draw.isSelected()) {
        return true;
      }
    }
    return false;
  }

  /** {@inheritDoc} */
  public Visualizable getVisualizable() {
    // TODO Auto-generated method stub
    return vertexVisualizable;
  }

  /** {@inheritDoc} */
  public void setVisualizable(Visualizable visualizable) {
    this.vertexVisualizable = (VertexVisualizable) visualizable;
  }

  /**
   * The method return the getSelectedVertex.
   * 
   * @return the selectedVertex
   */
  public LinkedList<Vertex> getSelectedVertex() {
    return selectedVertex;
  }

  /**
   * The method sets the LinkedList.
   * 
   * @param selectedVertex the selectedVertex to set
   */
  public void setSelectedVertex(LinkedList<Vertex> selectedVertex) {
    this.selectedVertex = selectedVertex;
  }

  /** {@inheritDoc} */
  public HalfEdgeDataStructure getDataStructure() {
    // TODO Auto-generated method stub
    return null;
  }

  /** {@inheritDoc} */
  public boolean isOn() {
    return this.vertexVisualizable.isOn();
  }

  /** {@inheritDoc} */
  public void removeAll() {
    // TODO Auto-generated method stub
  }

  /** {@inheritDoc} */
  public void select(IPoint3d p) {
    if (vertexVisualizable.isSelectable()) {
      for (int i = 0; i < verticesDraw.size(); i++) {
        PointDraw draw = (PointDraw) verticesDraw.get(i);
        if (draw.contains(p)
            && !controller.getSelectedVerticesList().contains((Vertex) draw.getRepresents())) {
          controller.getSelectedVerticesList().add((Vertex) draw.getRepresents());
          controller.getSelections().add((Vertex) draw.getRepresents());
        } else if (draw.contains(p)
            && controller.getSelectedVerticesList().contains((Vertex) draw.getRepresents())) {
          controller.getSelectedVerticesList().remove((Vertex) draw.getRepresents());
          controller.getSelections().remove((Vertex) draw.getRepresents());
        }
      } // end of "for"
      da.recompose();
    } // end of "if"
  }

  /** {@inheritDoc} */
  public void setDataStructure(HalfEdgeDataStructure dataStructure) {
    // TODO Auto-generated method stub
  }

  /** {@inheritDoc} */
  public void setIsOn(boolean isOn) {
    // TODO Auto-generated method stub
  }

}
