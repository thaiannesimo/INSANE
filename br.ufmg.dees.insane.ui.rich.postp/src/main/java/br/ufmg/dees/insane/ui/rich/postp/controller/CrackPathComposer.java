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
import br.ufmg.dees.insane.commons.visualizable.CrackPathVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Solid;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpView;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import com.jogamp.opengl.GL2;
import com.jogamp.opengl.GLAutoDrawable;

import java.awt.Point;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.ListIterator;

/**
 * The class compose the cracks.
 * 
 * @author Samuel Penna & Leandro Lopes
 * @since September 2008
 */
public class CrackPathComposer implements Composable {

  private PostpView view;
  private ArrayList<LineDraw> crackPathDraw = new ArrayList<LineDraw>();
  private LinkedList<Solid> solidsList;
  private LinkedList<Edge> cracks = new LinkedList<Edge>();
  private CrackPathVisualizable crackPathVisualizable;

  public static final String CRACK_PATH_COMPOSER = "CRACK_PATH_COMPOSER";

  /**
   * The Default constructor.
   */
  public CrackPathComposer() {

  }

  /**
   * The Constructor method for this class.
   * 
   * @param view The view of this controller.
   * @param model model.
   */
  @SuppressWarnings("unchecked")
  public CrackPathComposer(PostpView view, HalfEdgeDataStructure model) {
    this.view = view;
    this.solidsList = model.getSolidsList();
    for (int i = 0; i < solidsList.size(); i++) {
      if (solidsList.get(i).getValues().containsKey("ElementCrackPropagation")) {
        cracks.add(new Edge(
            ((LinkedList<Vertex>) solidsList.get(i).getValue("ElementCrackPropagation")).get(0),
            ((LinkedList<Vertex>) solidsList.get(i).getValue("ElementCrackPropagation")).get(
                ((LinkedList<Vertex>) solidsList.get(i).getValue("ElementCrackPropagation")).size()
                    - 1)));
      }
    }
    if (model.getValues().containsKey("DiscontinuitiesList")) {
      ArrayList<String> keys = new ArrayList<String>();
      keys.addAll(
          ((HashMap<String, LinkedList<Vertex>>) model.getValues().get("DiscontinuitiesList"))
              .keySet());
      LinkedList<Vertex> pathPoints;
      for (int i = 0; i < keys.size(); i++) {
        pathPoints = ((HashMap<String, LinkedList<Vertex>>) model.getValues()
            .get("DiscontinuitiesList")).get(keys.get(i));
        for (int j = 0; j < pathPoints.size() - 1; j++) {
          cracks.add(new Edge(pathPoints.get(j), pathPoints.get(j + 1)));
        }
      }
    }
    this.crackPathVisualizable = view.getViewState().getCrackPathVisualizable();
  }

  /** {@inheritDoc} */
  public synchronized void compose() {
    if (crackPathVisualizable.isOn()) {
      crackPathCompose();
    }
  }

  /**
   * Compose cracks.
   */
  private synchronized void crackPathCompose() {
    crackPathDraw = new ArrayList<LineDraw>();
    for (int i = 0; i < this.cracks.size(); i++) {
      Edge edge = this.cracks.get(i);

      LineDraw line = new LineDraw(edge.getVStart().getCoords(), edge.getVEnd().getCoords(),
          this.view, edge);
      line.setColor(this.crackPathVisualizable.getColor());
      ((LineDraw) line).setWidth(this.crackPathVisualizable.getWidth());
      ((LineDraw) line).setIntensity(this.crackPathVisualizable.getIntensity());
      ((LineDraw) line).setBlend(this.crackPathVisualizable.isBlend());
      crackPathDraw.add(line);
    }
  }

  /** {@inheritDoc} */
  public void display(GLAutoDrawable drawable) {
    GL2 gl = drawable.getGL().getGL2();
    if (this.crackPathVisualizable.isOn() && !(this.view.getViewState().isInAction())) {
      LineDraw draw;
      ListIterator<LineDraw> sts = crackPathDraw.listIterator();
      while (sts.hasNext()) {
        draw = sts.next();
        draw.setColor(crackPathVisualizable.getColor());
        draw.setWidth(crackPathVisualizable.getWidth());
        draw.draw(gl);
      }
    }
  }

  /** {@inheritDoc} */
  public void select(Point p) {
    if (crackPathVisualizable.isSelectable()) {
      for (int i = 0; i < crackPathDraw.size(); i++) {
        LineDraw draw = crackPathDraw.get(i);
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
    } // end of "if"
  }

  /** {@inheritDoc} */
  public void select(IPoint3d p) {
    if (crackPathVisualizable.isSelectable()) {
      for (int i = 0; i < crackPathDraw.size(); i++) {
        LineDraw draw = crackPathDraw.get(i);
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
    } // end of "if"
  }

  /** {@inheritDoc} */
  public void selectAll() {
    if (crackPathVisualizable.isSelectable()) {
      for (int i = 0; i < crackPathDraw.size(); i++) {
        LineDraw draw = crackPathDraw.get(i);
        if (!this.view.getController().getSelectedEdgesList()
            .contains((Edge) draw.getRepresents())) {
          this.view.getController().getSelectedEdgesList().add((Edge) draw.getRepresents());
        }
      } // end of "for"
      this.view.getDrawingArea().recompose();
    } // end of "if"
  }

  /** {@inheritDoc} */

  public String getLabel() {
    return CrackPathComposer.CRACK_PATH_COMPOSER;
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
    return crackPathVisualizable;
  }

  /** {@inheritDoc} */

  public void setVisualizable(Visualizable visualizable) {
    this.crackPathVisualizable = (CrackPathVisualizable) visualizable;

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
