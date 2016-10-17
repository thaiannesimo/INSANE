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
import br.ufmg.dees.insane.commons.draw.SpringDraw;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.visualizable.SpringsVisualizable;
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
 * The class compose the springs.
 * 
 * @author Samuel Silva Penna, Debora cordeiro
 * @since September 2009
 */
public class SpringsComposer implements Composable {

  private IView view;
  private ArrayList<SpringDraw> springsDraw = new ArrayList<SpringDraw>();
  public static final String SPRINGS_COMPOSER = "SPRINGS_COMPOSER";
  private LinkedList<Vertex> vertices;
  private AttributesViewState attributesViewState;
  private AttributesViewState meshViewState;
  private SpringsVisualizable springsVisualizable;

  /**
   * The Constructor method for this class.
   */
  public SpringsComposer() {

  }

  /**
   * The Constructor method for this class.
   * 
   * @param view The view
   * @param model the model
   */
  public SpringsComposer(IView view, HalfEdgeDataStructure model) {
    this.view = view;
    try {
      this.meshViewState = ((AttributesViewState) view.getViewState());
      this.springsVisualizable = meshViewState.getSpringsVisualizable();
    } catch (ClassCastException e) {
      this.attributesViewState = ((AttributesViewState) view.getViewState());
      this.springsVisualizable = attributesViewState.getSpringsVisualizable();
    }
    this.vertices = model.getVerticesList();
  }

  /** {@inheritDoc} */

  public void compose() {
    // if (this.springsVisualizable.isOn() && !this.viewState.isInAction()) {
    // if (((MeshJOGLPrepController) ((IViewJOGL)
    // view).getControllerJOGL()).getVisibleVerticesList().size() == 0) {
    // restraintsCompose();
    // } else {
    // restraintsComposeSelection();
    // }
    // }
    if (this.springsVisualizable.isOn()) {
      springsCompose();
    }
  }

  /**
   * The method compose the String.
   */
  private void springsCompose() {
    // ViewStateJOGL viewState;
    //
    // try {
    // viewState = meshViewState;
    // } catch (NullPointerException e) {
    // viewState = attributesViewState;
    // }

    springsDraw = new ArrayList<SpringDraw>();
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

      // adding supports and springs
      if (vertex.getValues().containsKey("SPRING-Dx")) {
        rdx = (Double) vertex.getValue("SPRING-Dx");
      }
      if (vertex.getValues().containsKey("SPRING-Dy")) {
        rdy = (Double) vertex.getValue("SPRING-Dy");
      }
      if (vertex.getValues().containsKey("SPRING-Dz")) {
        rdz = (Double) vertex.getValue("SPRING-Dz");
      }

      if (vertex.getValues().containsKey("SPRING-Rx")) {
        rrx = (Double) vertex.getValue("SPRING-Rx");
      }

      if (vertex.getValues().containsKey("SPRING-Ry")) {
        rry = (Double) vertex.getValue("SPRING-Ry");
      }
      if (vertex.getValues().containsKey("SPRING-Rz")) {
        rrz = (Double) vertex.getValue("SPRING-Rz");
      }

      // SPRING DX
      if (rdx != 0.0) {
        SpringDraw draw = new SpringDraw.DX(vertex.getCoords(), this.view, vertex);
        draw.setRepresents(vertex);
        springsDraw.add(draw);
      }

      // SPRING DY
      if (rdy != 0.0) {
        SpringDraw draw = new SpringDraw.DY(vertex.getCoords(), this.view, vertex);
        draw.setRepresents(vertex);
        springsDraw.add(draw);
      }

      // SPRING DZ
      if (rdz != 0.0) {
        SpringDraw draw = new SpringDraw.DZ(vertex.getCoords(), this.view, vertex);
        draw.setRepresents(vertex);
        springsDraw.add(draw);
      }

      // SPRING RX
      if (rrx != 0.0) {
        SpringDraw draw;
        if (((AttributesController) this.view.getController()).getIntFrame().getCombinable()
            .getAnalysisModel() instanceof Plate) {
          draw = new SpringDraw.RXPlate(vertex.getCoords(), this.view, vertex);
        } else {
          draw = new SpringDraw.RX(vertex.getCoords(), this.view, vertex);
        }
        draw.setRepresents(vertex);
        springsDraw.add(draw);
      }

      // SPRING RY
      if (rry != 0.0) {
        SpringDraw draw;
        if (((AttributesController) this.view.getController()).getIntFrame().getCombinable()
            .getAnalysisModel() instanceof Plate) {
          draw = new SpringDraw.RYPlate(vertex.getCoords(), this.view, vertex);
        } else {
          draw = new SpringDraw.RY(vertex.getCoords(), this.view, vertex);
        }
        draw.setRepresents(vertex);
        springsDraw.add(draw);
      }

      // SPRING RZ
      if (rrz != 0.0) {
        SpringDraw draw = new SpringDraw.RZ(vertex.getCoords(), this.view, vertex);
        draw.setRepresents(vertex);
        springsDraw.add(draw);
      }
      // }

    } // end loop of vertices
  }

  /** {@inheritDoc} */
  public void display(GLAutoDrawable dr) {
    if (!(this.view.getViewState().isInAction())) {
      GL2 gl = dr.getGL().getGL2();
      // Draws supports
      SpringDraw draw;
      ListIterator<SpringDraw> sts = springsDraw.listIterator();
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
    return SpringsComposer.SPRINGS_COMPOSER;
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
    return springsVisualizable;
  }

  /** {@inheritDoc} */
  public void setVisualizable(Visualizable visualizable) {
    this.springsVisualizable = (SpringsVisualizable) visualizable;
  }

  /** {@inheritDoc} */
  public boolean isOn() {
    return this.springsVisualizable.isOn();
  }

  /** {@inheritDoc} */
  public void setIsOn(boolean isOn) {
    this.springsVisualizable.setIsOn(isOn);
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
