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
import br.ufmg.dees.insane.commons.draw.VertexDraw;
import br.ufmg.dees.insane.commons.view.jogl.DrawingArea;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.visualizable.DegenerationVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Solid;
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
 * The class compose the degenerations.
 * 
 * @author Samuel Silva Penna
 * @since September 2007
 */
public class DegenerationComposer implements Composable {

  private IView view;
  private DrawingArea da;
  private PostpController controller;
  private ArrayList<Draw> degenerationDraw = new ArrayList<Draw>();
  public static final String DEGENERATION_COMPOSER = "DEGENERATION_COMPOSER";
  private LinkedList<Solid> solidsList;
  private DegenerationVisualizable degenerationVisualizable;
  private GLUT glut = new GLUT();

  /**
   * The Default constructor.
   */
  public DegenerationComposer() {

  }

  /**
   * The constructor method for the degeneration view.
   * 
   * @param view The view of this controller
   * @param model model..
   */
  public DegenerationComposer(IView view, HalfEdgeDataStructure model) {
    this.view = view;
    da = this.view.getDrawingArea();
    controller = (PostpController) this.view.getController();
    this.solidsList = model.getSolidsList();
    this.degenerationVisualizable = ((PostpViewState) view.getViewState())
        .getDegenerationVisualizable();
  }

  /** {@inheritDoc} */
  public void compose() {
    if (degenerationVisualizable.isOn()) {
      if (((PostpController) ((IView) view).getController()).getVisibleVerticesList().size() == 0) {
        composeDegenenrationDraw();
      } else {
        composeDegenenrationSelection();
      }
    }
  }

  /**
   * The method compose the degeneration draw.
   */
  @SuppressWarnings("unchecked")
  private void composeDegenenrationDraw() {
    degenerationDraw = new ArrayList<Draw>();
    for (int i = 0; i < solidsList.size(); i++) {
      Solid solid = solidsList.get(i);
      LinkedList<Vertex> vList = (LinkedList<Vertex>) solid.getValue("DegenerationsPoints");
      for (int j = 0; j < vList.size(); j++) {
        Vertex v = vList.get(j);
        VertexDraw point = new VertexDraw(v.getCoords(), this.view, v);
        degenerationDraw.add(point);
      }
    }
  }

  /**
   * The method compose the degeneration draw.
   */
  @SuppressWarnings("unchecked")
  private void composeDegenenrationSelection() {
    degenerationDraw = new ArrayList<Draw>();
    for (int i = 0; i < solidsList.size(); i++) {
      Solid solid = solidsList.get(i);
      LinkedList<Vertex> vList = (LinkedList<Vertex>) solid.getValue("DegenerationsPoints");
      for (int j = 0; j < vList.size(); j++) {
        Vertex v = vList.get(j);
        if (((PostpController) ((IView) view).getController()).getVisibleVerticesList()
            .contains(v)) {
          VertexDraw point = new VertexDraw(v.getCoords(), this.view, v);
          degenerationDraw.add(point);
        }
      }
    }
  }

  /** {@inheritDoc} */
  public void display(GLAutoDrawable dr) {
    if (this.degenerationVisualizable.isOn() && !this.view.getViewState().isInAction()) {
      degenerationsDraw(dr);
    }
  }

  /**
   * Auxiliar method.
   * 
   * @param drawable drawable.
   */
  private void degenerationsDraw(GLAutoDrawable drawable) {
    double delta = ((IView) this.view).getViewState().getGeneralVisualizable().getDrawUnit() / 2.0;
    GL2 gl = drawable.getGL().getGL2();
    for (int i = 0; i < degenerationDraw.size(); i++) {
      VertexDraw pD = (VertexDraw) degenerationDraw.get(i);
      Vertex v = (Vertex) pD.getRepresents();
      if (controller.getSelectedVerticesList().contains(v)) {
        pD.setSelected(true);
        pD.setSize(5);
        pD.setColor(view.getViewState().getSelectionVisualizable().getVertexSelectedColor());
        pD.draw(gl);
      } else {
        pD.setColor(degenerationVisualizable.getColor());
        pD.setSize(5);
        pD.draw(gl);
      }

      if (this.getVisualizable().isLabelOn()) {
        gl.glRasterPos3f((float) (v.getCoords().getX() - delta),
            (float) (v.getCoords().getY() - delta), (float) (v.getCoords().getZ()));
        glut.glutBitmapString(degenerationVisualizable.getFontOpenGL(),
            ((Vertex) degenerationDraw.get(i).getRepresents()).getId());
      }

      if (((DegenerationVisualizable) this.getVisualizable()).isCoordsOn()) {
        float x = (float) (v.getCoords().getX());
        float y = (float) (v.getCoords().getY());
        float z = (float) (v.getCoords().getZ());

        NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.UK);
        numberFormat.setMaximumFractionDigits(3);

        gl.glRasterPos3f((float) (x + delta), (float) (y + delta), (float) z);
        glut.glutBitmapString(degenerationVisualizable.getFontOpenGL(),
            "" + "(" + numberFormat.format(x) + ", " + numberFormat.format(y) + ", "
                + numberFormat.format(z) + ")");
      }
    }
  }

  /** {@inheritDoc} */
  public void select(IPoint3d p) {
    if (degenerationVisualizable.isSelectable()) {
      for (int i = 0; i < degenerationDraw.size(); i++) {
        VertexDraw draw = (VertexDraw) degenerationDraw.get(i);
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
  public void select(Point p) {
    if (degenerationVisualizable.isSelectable()) {
      for (int i = 0; i < degenerationDraw.size(); i++) {
        VertexDraw draw = (VertexDraw) degenerationDraw.get(i);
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
    if (degenerationVisualizable.isSelectable()) {
      for (int i = 0; i < degenerationDraw.size(); i++) {
        VertexDraw draw = (VertexDraw) degenerationDraw.get(i);
        if (!controller.getSelectedVerticesList().contains((Vertex) draw.getRepresents())) {
          controller.getSelectedVerticesList().add((Vertex) draw.getRepresents());
        }
      }
      da.recompose();
    }
  }

  /** {@inheritDoc} */
  public String getLabel() {
    return DegenerationComposer.DEGENERATION_COMPOSER;
  }

  /** {@inheritDoc} */
  public boolean contains(IPoint3d arg0) {
    // TODO Auto-generated method stub
    return false;
  }

  /** {@inheritDoc} */
  public void deSelectAll() {
    ArrayList<Object> selections = ((IView) this.view).getController().getSelections();
    ListIterator<Draw> pts = degenerationDraw.listIterator();
    while (pts.hasNext()) {
      Draw draw = pts.next();
      draw.setSelected(false);
    }
    selections.clear();
  }

  /** {@inheritDoc} */
  public Visualizable getVisualizable() {
    return degenerationVisualizable;
  }

  /** {@inheritDoc} */
  public void setVisualizable(Visualizable visualizable) {
    this.degenerationVisualizable = (DegenerationVisualizable) visualizable;
  }

  /** {@inheritDoc} */
  public boolean isOn() {
    return degenerationVisualizable.isOn();
  }

  /** {@inheritDoc} */
  public void setIsOn(boolean isOn) {
    degenerationVisualizable.setIsOn(isOn);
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
