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

package br.ufmg.dees.insane.ui.rich.attributes.controller;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.draw.LineDraw;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.visualizable.CrackPathVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.ui.rich.attributes.view.AttributesView;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import com.jogamp.opengl.GLAutoDrawable;

import java.awt.Point;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.ListIterator;

/**
 * The class compose the discontinuities.
 * 
 * @author Samuel Penna & Leandro Lopes
 * @since May 2015
 */
public class DiscontinuityComposer implements Composable {

  private IView view;
  private ArrayList<LineDraw> discontinuityDraw = new ArrayList<LineDraw>();
  private LinkedList<Edge> discontinuities = new LinkedList<Edge>();
  private CrackPathVisualizable discontinuityVisualizable;
  private Combinable combinable;

  public static final String DISCONTINUITY_COMPOSER = "DISCONTINUITY_COMPOSER";

  /**
   * The Default constructor.
   */
  public DiscontinuityComposer() {

  }

  /**
   * The Constructor method for this class.
   * 
   * @param view The view of this controller.
   * @param model model.
   */
  public DiscontinuityComposer(IView view, HalfEdgeDataStructure model) {
    this.view = view;
    this.combinable = ((InternalInterface) ((AttributesView) view).getParent()).getCombinable();
    this.discontinuityVisualizable = view.getViewState().getCrackPathVisualizable();
  }

  /** {@inheritDoc} */
  public synchronized void compose() {
    if (discontinuityVisualizable.isOn()) {
      discontinuities.clear();
      Vertex firstPoint;
      Vertex lastPoint;
      for (int i = 0; i < combinable.getDiscontinuitiesKeys().size(); i++) {
        firstPoint = combinable.getDiscontinuityMap().get(combinable.getDiscontinuitiesKeys().get(i)).get(0);
        lastPoint = combinable.getDiscontinuityMap().get(combinable.getDiscontinuitiesKeys().get(i))
            .get(combinable.getDiscontinuityMap().get(combinable.getDiscontinuitiesKeys().get(i)).size() - 1);
        discontinuities.add(new Edge(firstPoint, lastPoint));
      }
      discontinuityCompose();
    }
  }

  /**
   * Compose cracks.
   */
  private synchronized void discontinuityCompose() {
    discontinuityDraw = new ArrayList<LineDraw>();
    for (int i = 0; i < this.discontinuities.size(); i++) {
      Edge edge = this.discontinuities.get(i);

      LineDraw line = new LineDraw(edge.getVStart().getCoords(), edge.getVEnd().getCoords(), this.view, edge);
      line.setColor(this.discontinuityVisualizable.getColor());
      ((LineDraw) line).setWidth(this.discontinuityVisualizable.getWidth());
      ((LineDraw) line).setIntensity(this.discontinuityVisualizable.getIntensity());
      ((LineDraw) line).setBlend(this.discontinuityVisualizable.isBlend());
      discontinuityDraw.add(line);
    }
  }

  /** {@inheritDoc} */
  public void display(GLAutoDrawable gl) {
    if (this.discontinuityVisualizable.isOn() && !(this.view.getViewState().isInAction())) {
      LineDraw draw;
      ListIterator<LineDraw> sts = discontinuityDraw.listIterator();
      while (sts.hasNext()) {
        draw = sts.next();
        draw.setColor(discontinuityVisualizable.getColor());
        draw.setWidth(discontinuityVisualizable.getWidth());
        draw.draw(gl.getGL().getGL2());
      }
    }
  }

  /** {@inheritDoc} */
  public void select(Point p) {
    if (discontinuityVisualizable.isSelectable()) {
      for (int i = 0; i < discontinuityDraw.size(); i++) {
        LineDraw draw = discontinuityDraw.get(i);
        if (draw.contains(p)
            & !this.view.getController().getSelectedEdgesList().contains((Edge) draw.getRepresents())) {
          this.view.getController().getSelectedEdgesList().add((Edge) draw.getRepresents());
          this.view.getController().getSelections().add((Edge) draw.getRepresents());
        } else if (draw.contains(p)
            & this.view.getController().getSelectedEdgesList().contains((Edge) draw.getRepresents())) {
          this.view.getController().getSelectedEdgesList().remove((Edge) draw.getRepresents());
          this.view.getController().getSelections().remove((Edge) draw.getRepresents());
        }
      } // end of "for"
      this.view.getDrawingArea().recompose();
    } // end of "if"
  }

  /** {@inheritDoc} */
  public void select(IPoint3d p) {
    if (discontinuityVisualizable.isSelectable()) {
      for (int i = 0; i < discontinuityDraw.size(); i++) {
        LineDraw draw = discontinuityDraw.get(i);
        if (draw.contains(p)
            & !this.view.getController().getSelectedEdgesList().contains((Edge) draw.getRepresents())) {
          this.view.getController().getSelectedEdgesList().add((Edge) draw.getRepresents());
          this.view.getController().getSelections().add((Edge) draw.getRepresents());
        } else if (draw.contains(p)
            & this.view.getController().getSelectedEdgesList().contains((Edge) draw.getRepresents())) {
          this.view.getController().getSelectedEdgesList().remove((Edge) draw.getRepresents());
          this.view.getController().getSelections().remove((Edge) draw.getRepresents());
        }
      } // end of "for"
      this.view.getDrawingArea().recompose();
    } // end of "if"
  }

  /** {@inheritDoc} */
  public void selectAll() {
    if (discontinuityVisualizable.isSelectable()) {
      for (int i = 0; i < discontinuityDraw.size(); i++) {
        LineDraw draw = discontinuityDraw.get(i);
        if (!this.view.getController().getSelectedEdgesList().contains((Edge) draw.getRepresents())) {
          this.view.getController().getSelectedEdgesList().add((Edge) draw.getRepresents());
        }
      } // end of "for"
      this.view.getDrawingArea().recompose();
    } // end of "if"
  }

  /** {@inheritDoc} */

  public String getLabel() {
    return DiscontinuityComposer.DISCONTINUITY_COMPOSER;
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
    return discontinuityVisualizable;
  }

  /** {@inheritDoc} */

  public void setVisualizable(Visualizable visualizable) {
    this.discontinuityVisualizable = (CrackPathVisualizable) visualizable;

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
