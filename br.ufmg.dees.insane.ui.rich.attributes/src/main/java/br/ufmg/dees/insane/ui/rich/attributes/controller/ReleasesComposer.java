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
import br.ufmg.dees.insane.commons.draw.ReleaseDraw;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.visualizable.ReleasesVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.ui.rich.attributes.view.AttributesView;
import br.ufmg.dees.insane.ui.rich.attributes.view.AttributesViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import com.jogamp.opengl.GL2;
import com.jogamp.opengl.GLAutoDrawable;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.ListIterator;

/**
 * This class composes the elements releases.
 * 
 * @author Debora Cordeiro
 * @since September 2009
 */
public class ReleasesComposer implements Composable {

  private IView view;
  private ArrayList<ReleaseDraw> releasesDraw = new ArrayList<ReleaseDraw>();
  public static final String RELEASES_COMPOSER = "RELEASES_COMPOSER";
  private LinkedList<Edge> edges;
  private AttributesViewState attributesViewState;
  private AttributesViewState meshViewState;
  private ReleasesVisualizable releasesVisualizable;
  private Combinable combinable;

  /**
   * The Constructor method for this class.
   */
  public ReleasesComposer() {

  }

  /**
   * The Constructor method for this class.
   * 
   * @param view The view
   * @param model the model
   */
  public ReleasesComposer(IView view, HalfEdgeDataStructure model) {
    this.view = view;
    try {
      this.meshViewState = ((AttributesViewState) view.getViewState());
      this.releasesVisualizable = meshViewState.getReleasesVisualizable();
      this.combinable = ((AttributesView) view).getParent().getCombinable();
    } catch (ClassCastException e) {
      this.attributesViewState = ((AttributesViewState) view.getViewState());
      this.releasesVisualizable = attributesViewState.getReleasesVisualizable();
      this.combinable = ((AttributesView) view).getParent().getCombinable();
    }
    this.edges = model.getEdgesList();
  }

  /** {@inheritDoc} */

  public void compose() {
    // if (this.releasesVisualizable.isOn() && !this.viewState.isInAction()) {
    // if (((MeshJOGLPrepController) ((IViewJOGL)
    // view).getControllerJOGL()).getVisibleVerticesList().size() == 0) {
    // restraintsCompose();
    // } else {
    // restraintsComposeSelection();
    // }
    // }
    if (this.releasesVisualizable.isOn()) {
      releasesCompose();
    }
  }

  /**
   * The method compose the String.
   */
  private void releasesCompose() {
    // ViewStateJOGL viewState;
    //
    // try {
    // viewState = meshViewState;
    // } catch (NullPointerException e) {
    // viewState = attributesViewState;
    // }

    releasesDraw = new ArrayList<ReleaseDraw>();
    Edge edge = new Edge();

    Iterator<Edge> itr = this.edges.iterator();
    while (itr.hasNext()) {
      edge = itr.next();
      double[][] m = {
          { edge.getVStart().getCoords().getX(), edge.getVStart().getCoords().getY(),
              edge.getVStart().getCoords().getZ() },
          { edge.getVEnd().getCoords().getX(), edge.getVEnd().getCoords().getY(), edge.getVEnd().getCoords().getZ() } };
      IMatrix matrix = new IMatrix(m);

      // if (!viewState.getedgeVisualizable().getInvisibleList().contains(edge))
      // {
      boolean rdxi = false;
      boolean rdyi = false;
      boolean rdzi = false;
      boolean rrxi = false;
      boolean rryi = false;
      boolean rrzi = false;

      boolean rdxf = false;
      boolean rdyf = false;
      boolean rdzf = false;
      boolean rrxf = false;
      boolean rryf = false;
      boolean rrzf = false;

      // adding releases
      if (edge.getValues().containsKey("RELEASE-Dx-I")) {
        rdxi = (Boolean) edge.getValue("RELEASE-Dx-I");
      }

      if (edge.getValues().containsKey("RELEASE-Dy-I")) {
        rdyi = (Boolean) edge.getValue("RELEASE-Dy-I");
      }

      if (edge.getValues().containsKey("RELEASE-Dz-I")) {
        rdzi = (Boolean) edge.getValue("RELEASE-Dz-I");
      }

      if (edge.getValues().containsKey("RELEASE-Rx-I")) {
        rrxi = (Boolean) edge.getValue("RELEASE-Rx-I");
      }

      if (edge.getValues().containsKey("RELEASE-Ry-I")) {
        rryi = (Boolean) edge.getValue("RELEASE-Ry-I");
      }

      if (edge.getValues().containsKey("RELEASE-Rz-I")) {
        rrzi = (Boolean) edge.getValue("RELEASE-Rz-I");
      }

      // RELEASE DX
      if (rdxi) {
        ReleaseDraw draw = new ReleaseDraw.DXI(edge, this.view, edge);
        draw.setRepresents(edge);
        draw.setM(combinable.getRotationMatrix(matrix));
        releasesDraw.add(draw);
      }

      // RELEASE DY
      if (rdyi) {
        ReleaseDraw draw = new ReleaseDraw.DYI(edge, this.view, edge);
        draw.setRepresents(edge);
        draw.setM(combinable.getRotationMatrix(matrix));
        releasesDraw.add(draw);
      }

      // RELEASE DZ
      if (rdzi) {
        ReleaseDraw draw = new ReleaseDraw.DZI(edge, this.view, edge);
        draw.setRepresents(edge);
        draw.setM(combinable.getRotationMatrix(matrix));
        draw.setAngles(combinable.getRotationAngles(matrix));
        releasesDraw.add(draw);
      }

      // RELEASE RX
      if (rrxi) {
        ReleaseDraw draw = new ReleaseDraw.RXI(edge, this.view, edge);
        draw.setRepresents(edge);
        draw.setM(combinable.getRotationMatrix(matrix));
        draw.setAngles(combinable.getRotationAngles(matrix));
        releasesDraw.add(draw);
      }

      // RELEASE RY
      if (rryi) {
        ReleaseDraw draw = new ReleaseDraw.RYI(edge, this.view);
        draw.setRepresents(edge);
        draw.setM(combinable.getRotationMatrix(matrix));
        draw.setAngles(combinable.getRotationAngles(matrix));
        releasesDraw.add(draw);
      }

      // RELEASE RZ
      if (rrzi) {
        ReleaseDraw draw = new ReleaseDraw.RZI(edge, this.view, edge);
        draw.setRepresents(edge);
        draw.setM(combinable.getRotationMatrix(matrix));
        releasesDraw.add(draw);
      }

      // adding releases
      if (edge.getValues().containsKey("RELEASE-Dx-F")) {
        rdxf = (Boolean) edge.getValue("RELEASE-Dx-F");
      }

      if (edge.getValues().containsKey("RELEASE-Dy-F")) {
        rdyf = (Boolean) edge.getValue("RELEASE-Dy-F");
      }

      if (edge.getValues().containsKey("RELEASE-Dz-F")) {
        rdzf = (Boolean) edge.getValue("RELEASE-Dz-F");
      }

      if (edge.getValues().containsKey("RELEASE-Rx-F")) {
        rrxf = (Boolean) edge.getValue("RELEASE-Rx-F");
      }

      if (edge.getValues().containsKey("RELEASE-Ry-F")) {
        rryf = (Boolean) edge.getValue("RELEASE-Ry-F");
      }

      if (edge.getValues().containsKey("RELEASE-Rz-F")) {
        rrzf = (Boolean) edge.getValue("RELEASE-Rz-F");
      }

      // RELEASE DX
      if (rdxf) {
        ReleaseDraw draw = new ReleaseDraw.DXF(edge, this.view, edge);
        draw.setRepresents(edge);
        draw.setM(combinable.getRotationMatrix(matrix));
        releasesDraw.add(draw);
      }

      // RELEASE DY
      if (rdyf) {
        ReleaseDraw draw = new ReleaseDraw.DYF(edge, this.view, edge);
        draw.setRepresents(edge);
        draw.setM(combinable.getRotationMatrix(matrix));
        releasesDraw.add(draw);
      }

      // RELEASE DZ
      if (rdzf) {
        ReleaseDraw draw = new ReleaseDraw.DZF(edge, this.view, edge);
        draw.setRepresents(edge);
        draw.setM(combinable.getRotationMatrix(matrix));
        draw.setAngles(combinable.getRotationAngles(matrix));
        releasesDraw.add(draw);
      }

      // RELEASE RX
      if (rrxf) {
        ReleaseDraw draw = new ReleaseDraw.RXF(edge, this.view, edge);
        draw.setRepresents(edge);
        draw.setM(combinable.getRotationMatrix(matrix));
        draw.setAngles(combinable.getRotationAngles(matrix));
        releasesDraw.add(draw);
      }

      // RELEASE RY
      if (rryf) {
        ReleaseDraw draw = new ReleaseDraw.RYF(edge, this.view);
        draw.setRepresents(edge);
        draw.setM(combinable.getRotationMatrix(matrix));
        draw.setAngles(combinable.getRotationAngles(matrix));
        releasesDraw.add(draw);
      }

      // RELEASE RZ
      if (rrzf) {
        ReleaseDraw draw = new ReleaseDraw.RZF(edge, this.view, edge);
        draw.setRepresents(edge);
        draw.setM(combinable.getRotationMatrix(matrix));
        releasesDraw.add(draw);
      }
      // }

    }
  }

  /** {@inheritDoc} */
  public void display(GLAutoDrawable dr) {
    if (!(this.view.getViewState().isInAction())) {
      GL2 gl = dr.getGL().getGL2();
      ReleaseDraw draw;
      ListIterator<ReleaseDraw> sts = releasesDraw.listIterator();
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
    return ReleasesComposer.RELEASES_COMPOSER;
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
    return releasesVisualizable;
  }

  /** {@inheritDoc} */
  public void setVisualizable(Visualizable visualizable) {
    this.releasesVisualizable = (ReleasesVisualizable) visualizable;
  }

  /** {@inheritDoc} */
  public boolean isOn() {
    return this.releasesVisualizable.isOn();
  }

  /** {@inheritDoc} */
  public void setIsOn(boolean isOn) {
    this.releasesVisualizable.setIsOn(isOn);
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
