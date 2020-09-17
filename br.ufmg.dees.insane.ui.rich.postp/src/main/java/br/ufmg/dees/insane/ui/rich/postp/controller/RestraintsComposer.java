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
import br.ufmg.dees.insane.commons.draw.RestraintsDraw;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.visualizable.RestraintsVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import com.jogamp.opengl.GL;
import com.jogamp.opengl.GL2;
import com.jogamp.opengl.GLAutoDrawable;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.ListIterator;

/**
 * The class compose the edges.
 * 
 * @author Samuel Silva Penna
 * @since September 2007
 */
public class RestraintsComposer implements Composable {

  private IView view;
  private ArrayList<Draw> restraintsDraw = new ArrayList<Draw>();
  public static final String RESTRAINTS_COMPOSER = "RESTRAINTS_COMPOSER";
  private LinkedList<Vertex> vertices;
  private PostpViewState postpViewState;
  private RestraintsVisualizable restraintsVisualizable;

  /**
   * The Constructor method for this class.
   */
  public RestraintsComposer() {

  }

  /**
   * The Constructor method for this class.
   * 
   * @param view The view
   * @param model model
   */
  public RestraintsComposer(IView view, HalfEdgeDataStructure model) {
    this.view = view;
    this.postpViewState = ((PostpViewState) view.getViewState());
    this.restraintsVisualizable = ((PostpViewState) view.getViewState()).getRestraintsVisualizable();
    this.vertices = model.getVerticesList();
  }

  @Override

  public void compose() {
    if (this.restraintsVisualizable.isOn() && !(this.view.getViewState().isInAction())) {
      if (((PostpController) ((IView) view).getController()).getVisibleVerticesList().size() == 0) {
        restraintsCompose();
      } else {
        restraintsComposeSelection();
      }
    }
  }

  /**
   * The method compose the restraints.
   */
  private void restraintsCompose() {
    restraintsDraw = new ArrayList<Draw>();
    Vertex vertex = new Vertex();

    Iterator<Vertex> itr = this.vertices.iterator();
    while (itr.hasNext()) {
      vertex = itr.next();
      if (!postpViewState.getVertexVisualizable().getInvisibleList().contains(vertex)) {
        boolean rdx = false;
        boolean rdy = false;
        boolean rdz = false;
        boolean rrx = false;
        boolean rry = false;
        boolean rrz = false;

        // adding supports and springs
        if (vertex.getValues().containsKey("RESTRAINTS-Dx")) {
          rdx = (Boolean) vertex.getValue("RESTRAINTS-Dx");
        }
        if (vertex.getValues().containsKey("RESTRAINTS-Dy")) {
          rdy = (Boolean) vertex.getValue("RESTRAINTS-Dy");
        }
        if (vertex.getValues().containsKey("RESTRAINTS-Dz")) {
          rdz = (Boolean) vertex.getValue("RESTRAINTS-Dz");
        }

        if (vertex.getValues().containsKey("RESTRAINTS-Rx")) {
          rrx = (Boolean) vertex.getValue("RESTRAINTS-Rx");
        }

        if (vertex.getValues().containsKey("RESTRAINTS-Ry")) {
          rry = (Boolean) vertex.getValue("RESTRAINTS-Ry");
        }
        if (vertex.getValues().containsKey("RESTRAINTS-Rz")) {
          rrz = (Boolean) vertex.getValue("RESTRAINTS-Rz");
        }

        // Restraints DX
        if (rdx) {
          Draw draw = new RestraintsDraw.Dx(vertex.getCoords(), this.view, vertex);
          draw.setRepresents(vertex);
          restraintsDraw.add(draw);
        }

        // Restraints DY
        if (rdy) {
          Draw draw = new RestraintsDraw.Dy(vertex.getCoords(), this.view, vertex);
          draw.setRepresents(vertex);
          restraintsDraw.add(draw);
        }

        // Restraints DZ
        if (rdz) {
          Draw draw = new RestraintsDraw.Dz(vertex.getCoords(), this.view, vertex);
          draw.setRepresents(vertex);
          restraintsDraw.add(draw);
        }

        // Restraint RX
        if (rrx) {
          Draw draw;
          if (((String) this.view.getController().getModel().getValue("GlobalAnalysisModel"))
              .equals("ReissnerMindlinPlate")) {
            draw = new RestraintsDraw.RxPlate(vertex.getCoords(), this.view, vertex);
          } else {
            draw = new RestraintsDraw.Rx(vertex.getCoords(), this.view, vertex);
          }
          draw.setRepresents(vertex);
          restraintsDraw.add(draw);
        }

        // Restraint RY
        if (rry) {
          Draw draw;
          if (((String) this.view.getController().getModel().getValue("GlobalAnalysisModel"))
              .equals("ReissnerMindlinPlate")) {
            draw = new RestraintsDraw.RyPlate(vertex.getCoords(), this.view, vertex);
          } else {
            draw = new RestraintsDraw.Ry(vertex.getCoords(), this.view, vertex);
          }
          draw.setRepresents(vertex);
          restraintsDraw.add(draw);
        }

        // Restraint RZ
        if (rrz) {
          Draw draw = new RestraintsDraw.Rz(vertex.getCoords(), this.view, vertex);
          draw.setRepresents(vertex);
          restraintsDraw.add(draw);
        }
      }

    } // end loop of vertices
  }

  /**
   * The method compose the restraints.
   */
  private void restraintsComposeSelection() {
    restraintsDraw = new ArrayList<Draw>();
    Vertex vertex = new Vertex();

    Iterator<Vertex> itr = this.vertices.iterator();
    while (itr.hasNext()) {
      vertex = itr.next();
      if (((PostpController) ((IView) view).getController()).getVisibleVerticesList().contains(vertex)) {
        boolean rdx = false;
        boolean rdy = false;
        boolean rdz = false;
        boolean rrx = false;
        boolean rry = false;
        boolean rrz = false;

        // adding supports and springs
        if (vertex.getValues().containsKey("RESTRAINTS-Dx")) {
          rdx = (Boolean) vertex.getValue("RESTRAINTS-Dx");
        }
        if (vertex.getValues().containsKey("RESTRAINTS-Dy")) {
          rdy = (Boolean) vertex.getValue("RESTRAINTS-Dy");
        }
        if (vertex.getValues().containsKey("RESTRAINTS-Dz")) {
          rdz = (Boolean) vertex.getValue("RESTRAINTS-Dz");
        }

        if (vertex.getValues().containsKey("RESTRAINTS-Rx")) {
          rrx = (Boolean) vertex.getValue("RESTRAINTS-Rx");
        }

        if (vertex.getValues().containsKey("RESTRAINTS-Ry")) {
          rry = (Boolean) vertex.getValue("RESTRAINTS-Ry");
        }
        if (vertex.getValues().containsKey("RESTRAINTS-Rz")) {
          rrz = (Boolean) vertex.getValue("RESTRAINTS-Rz");
        }

        // Restraints DX
        if (rdx) {
          Draw draw = new RestraintsDraw.Dx(vertex.getCoords(), this.view, vertex);
          draw.setRepresents(vertex);
          restraintsDraw.add(draw);
        }

        // Restraints DY
        if (rdy) {
          Draw draw = new RestraintsDraw.Dy(vertex.getCoords(), this.view, vertex);
          draw.setRepresents(vertex);
          restraintsDraw.add(draw);
        }

        // Restraints DZ
        if (rdz) {
          Draw draw = new RestraintsDraw.Dz(vertex.getCoords(), this.view, vertex);
          draw.setRepresents(vertex);
          restraintsDraw.add(draw);
        }

        // Restraint RX
        if (rrx) {
          Draw draw = new RestraintsDraw.Rx(vertex.getCoords(), this.view, vertex);
          draw.setRepresents(vertex);
          restraintsDraw.add(draw);
        }

        // Restraint RY
        if (rry) {
          Draw draw = new RestraintsDraw.Ry(vertex.getCoords(), this.view, vertex);
          draw.setRepresents(vertex);
          restraintsDraw.add(draw);
        }

        // Restraint RZ
        if (rrz) {
          Draw draw = new RestraintsDraw.Rz(vertex.getCoords(), this.view, vertex);
          draw.setRepresents(vertex);
          restraintsDraw.add(draw);
        }
      }

    } // end loop of vertices
  }

  @Override
  public void display(GLAutoDrawable dr) {
    GL2 gl = dr.getGL().getGL2();
    gl.glEnable(GL.GL_DEPTH_TEST);
    if (this.restraintsVisualizable.isOn() && !(this.view.getViewState().isInAction())) {
      // Draws supports
      Draw draw;
      ListIterator<Draw> sts = restraintsDraw.listIterator();
      while (sts.hasNext()) {
        draw = sts.next();
        draw.draw(gl);
      }
    }
    gl.glDisable(GL.GL_DEPTH_TEST);
  }

  @Override
  public void select(Point arg0) {
    // TODO Auto-generated method stub
  }

  @Override
  public void select(IPoint3d p) {
    // TODO Auto-generated method stub
  }
  
  @Override
  public void selectAll() {

  }

  @Override
  public String getLabel() {
    return RestraintsComposer.RESTRAINTS_COMPOSER;
  }

  @Override
  public boolean contains(IPoint3d arg0) {
    // TODO Auto-generated method stub
    return false;
  }

  @Override
  public void deSelectAll() {
    // TODO Auto-generated method stub
  }

  @Override
  public Visualizable getVisualizable() {
    return restraintsVisualizable;
  }

  @Override
  public void setVisualizable(Visualizable visualizable) {
    this.restraintsVisualizable = (RestraintsVisualizable) visualizable;
  }

  @Override
  public boolean isOn() {
    return this.restraintsVisualizable.isOn();
  }

  @Override
  public void setIsOn(boolean isOn) {
    this.restraintsVisualizable.setIsOn(isOn);
  }

  @Override
  public void removeAll() {
    // TODO Auto-generated method stub
  }

  @Override
  public HalfEdgeDataStructure getDataStructure() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void setDataStructure(HalfEdgeDataStructure dataStructure) {
    // TODO Auto-generated method stub
  }

}
