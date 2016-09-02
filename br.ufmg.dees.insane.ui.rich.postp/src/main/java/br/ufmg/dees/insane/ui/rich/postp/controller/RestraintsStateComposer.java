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
import br.ufmg.dees.insane.commons.visualizable.RestraintsStateVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.ui.rich.postp.view.MeshVisualizable;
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
public class RestraintsStateComposer implements Composable {

  private IView view;
  private ArrayList<Draw> restraintsOnMeshStateDraw = new ArrayList<Draw>();
  public static final String RESTRAINTS_STATE_COMPOSER = "RESTRAINTS_STATE_COMPOSER";
  private LinkedList<Vertex> vertices;
  private PostpViewState postpViewState;
  private RestraintsStateVisualizable restraintsStateVisualizable;
  private MeshVisualizable meshVisualizable;

  /**
   * The Constructor method for this class.
   */
  public RestraintsStateComposer() {

  }

  /**
   * The Constructor method for this class.
   * 
   * @param view The view
   * @param model model
   */
  public RestraintsStateComposer(IView view, HalfEdgeDataStructure model) {
    this.view = view;
    this.postpViewState = ((PostpViewState) view.getViewState());
    this.restraintsStateVisualizable = ((PostpViewState) view.getViewState())
        .getRestraintsStateVisualizable();
    this.meshVisualizable = ((PostpViewState) view.getViewState()).getMeshVisualizable();
    this.vertices = model.getVerticesList();
  }

  /** {@inheritDoc} */
  public void compose() {
    if (this.meshVisualizable.isMeshStateOnOff() && this.restraintsStateVisualizable.isOn()
        && !(this.view.getViewState().isInAction())) {
      if (((PostpController) ((IView) view).getController()).getVisibleVerticesList().size() == 0) {
        restraintsOnMeshStateCompose();
      } else {
        restraintsOnMeshStateComposeSelection();
      }
    }
  }

  /**
   * The method compose the restraints on mesh state.
   */
  private void restraintsOnMeshStateCompose() {
    restraintsOnMeshStateDraw = new ArrayList<Draw>();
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

        double dxv = 0.0;
        double dyv = 0.0;
        double dzv = 0.0;

        double xv = 0.0;
        double yv = 0.0;
        double zv = 0.0;

        if (vertex.getKeys().contains(meshVisualizable.getXKey())) {
          dxv = ((Double) vertex.getValue(meshVisualizable.getXKey())).doubleValue()
              * meshVisualizable.getXScale();
        }
        if (vertex.getKeys().contains(meshVisualizable.getYKey())) {
          dyv = ((Double) vertex.getValue(meshVisualizable.getYKey())).doubleValue()
              * meshVisualizable.getYScale();
        }
        if (vertex.getKeys().contains(meshVisualizable.getZKey())) {
          dzv = ((Double) vertex.getValue(meshVisualizable.getZKey())).doubleValue()
              * meshVisualizable.getZScale();
        }

        xv = vertex.getCoords().getX() + dxv;
        yv = vertex.getCoords().getY() + dyv;
        zv = vertex.getCoords().getZ() + dzv;

        // Restraints DX
        if (rdx) {
          Draw draw = new RestraintsDraw.DX(new IPoint3d(xv, yv, zv), this.view, vertex);
          draw.setRepresents(vertex);
          restraintsOnMeshStateDraw.add(draw);
        }

        // Restraints DY
        if (rdy) {
          Draw draw = new RestraintsDraw.DY(new IPoint3d(xv, yv, zv), this.view, vertex);
          draw.setRepresents(vertex);
          restraintsOnMeshStateDraw.add(draw);
        }

        // Restraints DZ
        if (rdz) {
          Draw draw = new RestraintsDraw.DZ(new IPoint3d(xv, yv, zv), this.view, vertex);
          draw.setRepresents(vertex);
          restraintsOnMeshStateDraw.add(draw);
        }

        // Restraint RX
        if (rrx) {
          Draw draw = new RestraintsDraw.RX(new IPoint3d(xv, yv, zv), this.view, vertex);
          draw.setRepresents(vertex);
          restraintsOnMeshStateDraw.add(draw);
        }

        // Restraint RY
        if (rry) {
          Draw draw = new RestraintsDraw.RY(new IPoint3d(xv, yv, zv), this.view, vertex);
          draw.setRepresents(vertex);
          restraintsOnMeshStateDraw.add(draw);
        }

        // Restraint RZ
        if (rrz) {
          Draw draw = new RestraintsDraw.RZ(new IPoint3d(xv, yv, zv), this.view, vertex);
          draw.setRepresents(vertex);
          restraintsOnMeshStateDraw.add(draw);
        }
      }

    } // end loop of vertices

  }

  /**
   * The method compose the restraints on mesh state.
   */
  private void restraintsOnMeshStateComposeSelection() {
    restraintsOnMeshStateDraw = new ArrayList<Draw>();
    Vertex vertex = new Vertex();
    if (((PostpController) ((IView) view).getController()).getVisibleVerticesList()
        .contains(vertex)) {
      Iterator<Vertex> itr = this.vertices.iterator();
      while (itr.hasNext()) {
        vertex = itr.next();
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

        double dxv = 0.0;
        double dyv = 0.0;
        double dzv = 0.0;

        double xv = 0.0;
        double yv = 0.0;
        double zv = 0.0;

        if (vertex.getKeys().contains(meshVisualizable.getXKey())) {
          dxv = ((Double) vertex.getValue(meshVisualizable.getXKey())).doubleValue()
              * meshVisualizable.getXScale();
        }
        if (vertex.getKeys().contains(meshVisualizable.getYKey())) {
          dyv = ((Double) vertex.getValue(meshVisualizable.getYKey())).doubleValue()
              * meshVisualizable.getYScale();
        }
        if (vertex.getKeys().contains(meshVisualizable.getZKey())) {
          dzv = ((Double) vertex.getValue(meshVisualizable.getZKey())).doubleValue()
              * meshVisualizable.getZScale();
        }

        xv = vertex.getCoords().getX() + dxv;
        yv = vertex.getCoords().getY() + dyv;
        zv = vertex.getCoords().getZ() + dzv;

        // Restraints DX
        if (rdx) {
          Draw draw = new RestraintsDraw.DX(new IPoint3d(xv, yv, zv), this.view, vertex);
          draw.setRepresents(vertex);
          restraintsOnMeshStateDraw.add(draw);
        }

        // Restraints DY
        if (rdy) {
          Draw draw = new RestraintsDraw.DY(new IPoint3d(xv, yv, zv), this.view, vertex);
          draw.setRepresents(vertex);
          restraintsOnMeshStateDraw.add(draw);
        }

        // Restraints DZ
        if (rdz) {
          Draw draw = new RestraintsDraw.DZ(new IPoint3d(xv, yv, zv), this.view, vertex);
          draw.setRepresents(vertex);
          restraintsOnMeshStateDraw.add(draw);
        }

        // Restraint RX
        if (rrx) {
          Draw draw = new RestraintsDraw.RX(new IPoint3d(xv, yv, zv), this.view, vertex);
          draw.setRepresents(vertex);
          restraintsOnMeshStateDraw.add(draw);
        }

        // Restraint RY
        if (rry) {
          Draw draw = new RestraintsDraw.RY(new IPoint3d(xv, yv, zv), this.view, vertex);
          draw.setRepresents(vertex);
          restraintsOnMeshStateDraw.add(draw);
        }

        // Restraint RZ
        if (rrz) {
          Draw draw = new RestraintsDraw.RZ(new IPoint3d(xv, yv, zv), this.view, vertex);
          draw.setRepresents(vertex);
          restraintsOnMeshStateDraw.add(draw);
        }
      }

    } // end loop of vertices

  }

  /** {@inheritDoc} */
  public void display(GLAutoDrawable dr) {
    GL2 gl = dr.getGL().getGL2();
    gl.glEnable(GL.GL_DEPTH_TEST);
    if (this.restraintsStateVisualizable.isOn() && !(this.view.getViewState().isInAction())) {
      // Draws supports
      Draw draw;
      ListIterator<Draw> sts = restraintsOnMeshStateDraw.listIterator();
      while (sts.hasNext()) {
        draw = sts.next();
        draw.draw(gl);
      }
    }
    gl.glDisable(GL.GL_DEPTH_TEST);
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
    return RestraintsStateComposer.RESTRAINTS_STATE_COMPOSER;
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
    return restraintsStateVisualizable;
  }

  /** {@inheritDoc} */
  public void setVisualizable(Visualizable visualizable) {
    this.restraintsStateVisualizable = (RestraintsStateVisualizable) visualizable;
  }

  /** {@inheritDoc} */
  public boolean isOn() {
    return restraintsStateVisualizable.isOn();
  }

  /** {@inheritDoc} */
  public void setIsOn(boolean isOn) {
    restraintsStateVisualizable.setIsOn(isOn);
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
