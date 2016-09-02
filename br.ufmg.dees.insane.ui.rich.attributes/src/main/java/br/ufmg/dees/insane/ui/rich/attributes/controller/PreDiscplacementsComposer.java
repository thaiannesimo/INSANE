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

import br.ufmg.dees.insane.analysismodel.Plate;
import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.draw.PreDisplacementDraw;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.visualizable.PreDisplacementsVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.ui.rich.attributes.view.AttributesViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import com.jogamp.opengl.GL2;
import com.jogamp.opengl.GLAutoDrawable;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.ListIterator;

/**
 * The class compose the preDisplacements.
 * 
 * @author Samuel Silva Penna, Debora cordeiro
 * @since September 2009
 */
public class PreDiscplacementsComposer implements Composable {

  private IView view;
  private ArrayList<PreDisplacementDraw> preDisplacementsDraw = new ArrayList<PreDisplacementDraw>();
  public static final String PREDISPLACEMENTS_COMPOSER = "PREDISPLACEMENTS_COMPOSER";
  private LinkedList<Vertex> vertices;
  private AttributesViewState attributesViewState;
  private AttributesViewState meshViewState;
  private PreDisplacementsVisualizable preDisplacementsVisualizable;

  /**
   * The Constructor method for this class.
   */
  public PreDiscplacementsComposer() {

  }

  /**
   * The Constructor method for this class.
   * 
   * @param view The view
   * @param model the model
   */
  public PreDiscplacementsComposer(IView view, HalfEdgeDataStructure model) {
    this.view = view;
    try {
      this.meshViewState = ((AttributesViewState) view.getViewState());
      this.preDisplacementsVisualizable = meshViewState.getPreDisplacementsVisualizable();
    } catch (ClassCastException e) {
      this.attributesViewState = ((AttributesViewState) view.getViewState());
      this.preDisplacementsVisualizable = attributesViewState.getPreDisplacementsVisualizable();
    }
    this.vertices = model.getVerticesList();
  }

  /** {@inheritDoc} */

  public void compose() {
    // if (this.preDisplacementsVisualizable.isOn() &&
    // !this.viewState.isInAction()) {
    // if (((MeshJOGLPrepController) ((IViewJOGL)
    // view).getControllerJOGL()).getVisibleVerticesList().size() == 0) {
    // restraintsCompose();
    // } else {
    // restraintsComposeSelection();
    // }
    // }
    if (this.preDisplacementsVisualizable.isOn()) {
      preDisplacementsCompose();
    }
  }

  /**
   * The method compose the String.
   */
  private void preDisplacementsCompose() {
    // ViewStateJOGL viewState;
    //
    // try {
    // viewState = meshViewState;
    // } catch (NullPointerException e) {
    // viewState = attributesViewState;
    // }
    preDisplacementsDraw = new ArrayList<PreDisplacementDraw>();
    Vertex vertex = new Vertex();

    Iterator<Vertex> itr = this.vertices.iterator();
    while (itr.hasNext()) {
      vertex = itr.next();
      // if
      // (!viewState.getVertexVisualizable().getInvisibleList().contains(vertex))
      // {
      double rdx = 0.0;
      double rdy = 0.0;
      double rdz = 0.0;
      double rrx = 0.0;
      double rry = 0.0;
      double rrz = 0.0;

      // adding supports and preDisplacements
      if (vertex.getValues().containsKey("PREDISPLACEMENT-Dx")) {
        rdx = (Double) vertex.getValue("PREDISPLACEMENT-Dx");
      }
      if (vertex.getValues().containsKey("PREDISPLACEMENT-Dy")) {
        rdy = (Double) vertex.getValue("PREDISPLACEMENT-Dy");
      }
      if (vertex.getValues().containsKey("PREDISPLACEMENT-Dz")) {
        rdz = (Double) vertex.getValue("PREDISPLACEMENT-Dz");
      }

      if (vertex.getValues().containsKey("PREDISPLACEMENT-Rx")) {
        rrx = (Double) vertex.getValue("PREDISPLACEMENT-Rx");
      }

      if (vertex.getValues().containsKey("PREDISPLACEMENT-Ry")) {
        rry = (Double) vertex.getValue("PREDISPLACEMENT-Ry");
      }
      if (vertex.getValues().containsKey("PREDISPLACEMENT-Rz")) {
        rrz = (Double) vertex.getValue("PREDISPLACEMENT-Rz");
      }

      // PREDISPLACEMENT DX
      if (rdx > 0.0) {
        PreDisplacementDraw draw = new PreDisplacementDraw.DXP(vertex.getCoords(), this.view,
            vertex);
        draw.setRepresents(vertex);
        preDisplacementsDraw.add(draw);
      }

      if (rdx < 0.0) {
        PreDisplacementDraw draw = new PreDisplacementDraw.DXN(vertex.getCoords(), this.view,
            vertex);
        draw.setRepresents(vertex);
        preDisplacementsDraw.add(draw);
      }

      // PREDISPLACEMENT DY
      if (rdy > 0.0) {
        PreDisplacementDraw draw = new PreDisplacementDraw.DYP(vertex.getCoords(), this.view,
            vertex);
        draw.setRepresents(vertex);
        preDisplacementsDraw.add(draw);
      }

      if (rdy < 0.0) {
        PreDisplacementDraw draw = new PreDisplacementDraw.DYN(vertex.getCoords(), this.view,
            vertex);
        draw.setRepresents(vertex);
        preDisplacementsDraw.add(draw);
      }

      // PREDISPLACEMENT DZ
      if (rdz > 0.0) {
        PreDisplacementDraw draw = new PreDisplacementDraw.DZP(vertex.getCoords(), this.view,
            vertex);
        draw.setRepresents(vertex);
        preDisplacementsDraw.add(draw);
      }

      if (rdz < 0.0) {
        PreDisplacementDraw draw = new PreDisplacementDraw.DZN(vertex.getCoords(), this.view,
            vertex);
        draw.setRepresents(vertex);
        preDisplacementsDraw.add(draw);
      }

      // PREDISPLACEMENT RX
      if (rrx > 0.0) {
        PreDisplacementDraw draw;
        if (((AttributesController) this.view.getController()).getIntFrame().getCombinable()
            .getAnalysisModel() instanceof Plate) {
          draw = new PreDisplacementDraw.RXPlateP(vertex.getCoords(), this.view, vertex);
        } else {
          draw = new PreDisplacementDraw.RXP(vertex.getCoords(), this.view, vertex);
        }
        draw.setRepresents(vertex);
        preDisplacementsDraw.add(draw);
      }

      if (rrx < 0.0) {
        PreDisplacementDraw draw;
        if (((AttributesController) this.view.getController()).getIntFrame().getCombinable()
            .getAnalysisModel() instanceof Plate) {
          draw = new PreDisplacementDraw.RXPlateN(vertex.getCoords(), this.view, vertex);
        } else {
          draw = new PreDisplacementDraw.RXN(vertex.getCoords(), this.view, vertex);
        }
        draw.setRepresents(vertex);
        preDisplacementsDraw.add(draw);
      }

      // PREDISPLACEMENT RY
      if (rry > 0.0) {
        PreDisplacementDraw draw;
        if (((AttributesController) this.view.getController()).getIntFrame().getCombinable()
            .getAnalysisModel() instanceof Plate) {
          draw = new PreDisplacementDraw.RYPlateP(vertex.getCoords(), this.view, vertex);
        } else {
          draw = new PreDisplacementDraw.RYP(vertex.getCoords(), this.view, vertex);
        }
        draw.setRepresents(vertex);
        preDisplacementsDraw.add(draw);
      }

      if (rry < 0.0) {
        PreDisplacementDraw draw;
        if (((AttributesController) this.view.getController()).getIntFrame().getCombinable()
            .getAnalysisModel() instanceof Plate) {
          draw = new PreDisplacementDraw.RYPlateN(vertex.getCoords(), this.view, vertex);
        } else {
          draw = new PreDisplacementDraw.RYN(vertex.getCoords(), this.view, vertex);
        }
        draw.setRepresents(vertex);
        preDisplacementsDraw.add(draw);
      }

      // PREDISPLACEMENT RZ
      if (rrz > 0.0) {
        PreDisplacementDraw draw = new PreDisplacementDraw.RZP(vertex.getCoords(), this.view,
            vertex);
        draw.setRepresents(vertex);
        preDisplacementsDraw.add(draw);
      }

      if (rrz < 0.0) {
        PreDisplacementDraw draw = new PreDisplacementDraw.RZN(vertex.getCoords(), this.view,
            vertex);
        draw.setRepresents(vertex);
        preDisplacementsDraw.add(draw);
      }
      // }

    } // end loop of vertices
  }

  /** {@inheritDoc} */
  public void display(GLAutoDrawable dr) {
    if (!(this.view.getViewState().isInAction())) {
      GL2 gl = dr.getGL().getGL2();
      PreDisplacementDraw draw;
      ListIterator<PreDisplacementDraw> sts = preDisplacementsDraw.listIterator();
      while (sts.hasNext()) {
        draw = sts.next();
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

  }

  /** {@inheritDoc} */
  public String getLabel() {
    return PreDiscplacementsComposer.PREDISPLACEMENTS_COMPOSER;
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
    return preDisplacementsVisualizable;
  }

  /** {@inheritDoc} */
  public void setVisualizable(Visualizable visualizable) {
    this.preDisplacementsVisualizable = (PreDisplacementsVisualizable) visualizable;
  }

  /** {@inheritDoc} */
  public boolean isOn() {
    return this.preDisplacementsVisualizable.isOn();
  }

  /** {@inheritDoc} */
  public void setIsOn(boolean isOn) {
    this.preDisplacementsVisualizable.setIsOn(isOn);
  }

  /** {@inheritDoc} */
  public void unSelectAll() {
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

  /** {@inheritDoc} */
  public void select(IPoint3d p) {
    // TODO Auto-generated method stub
  }

}
