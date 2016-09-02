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
import br.ufmg.dees.insane.commons.draw.PreStrainDraw;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.visualizable.PreStrainVisualizable;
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
 * The class compose the edges.
 * 
 * @author Samuel Silva Penna, Tulio Antunes.
 * @since March 2013
 */
public class PreStrainComposer implements Composable {

  private IView view;
  private ArrayList<PreStrainDraw> preStrainDraw = new ArrayList<PreStrainDraw>();
  public static final String PRE_STRAIN_COMPOSER = "PRE_STRAIN_COMPOSER";
  private LinkedList<Edge> edges;
  private AttributesViewState attributesViewState;
  private AttributesViewState meshViewState;
  private PreStrainVisualizable preStrainVisualizable;
  private Combinable combinable;

  /**
   * The Constructor method for this class.
   */

  /**
   * The Constructor method for this class.
   * 
   * @param view The view
   * @param model model
   */
  public PreStrainComposer(IView view, HalfEdgeDataStructure model) {
    this.view = view;
    try {
      this.meshViewState = ((AttributesViewState) view.getViewState());
      this.preStrainVisualizable = meshViewState.getPreStrainVisualizable();
      this.combinable = ((AttributesView) view).getParent().getCombinable();
    } catch (ClassCastException e) {
      this.attributesViewState = ((AttributesViewState) view.getViewState());
      this.preStrainVisualizable = attributesViewState.getPreStrainVisualizable();
      this.combinable = ((AttributesView) view).getParent().getCombinable();
    }
    this.edges = model.getEdgesList();
  }

  /** {@inheritDoc} */

  public void compose() {
    if (this.preStrainVisualizable.isOn()) {
      preStrainCompose();
    }
  }

  /**
   * The method compose the restraints.
   */
  private void preStrainCompose() {
    preStrainDraw = new ArrayList<PreStrainDraw>();
    Edge edge = new Edge();

    Iterator<Edge> itr = this.edges.iterator();
    while (itr.hasNext()) {
      edge = itr.next();
      double[][] m = {
          { edge.getVStart().getCoords().getX(), edge.getVStart().getCoords().getY(),
              edge.getVStart().getCoords().getZ() },
          { edge.getVEnd().getCoords().getX(), edge.getVEnd().getCoords().getY(),
              edge.getVEnd().getCoords().getZ() } };
      IMatrix matrix = new IMatrix(m);
      // if
      // (!attributesViewState.getVertexVisualizable().getInvisibleList().contains(vertices))
      // {
      double rdxi = 0.0;
      double rdyi = 0.0;
      double rdzi = 0.0;
      double rrxi = 0.0;
      double rryi = 0.0;
      double rrzi = 0.0;

      double rdxf = 0.0;
      double rdyf = 0.0;
      double rdzf = 0.0;
      double rrxf = 0.0;
      double rryf = 0.0;
      double rrzf = 0.0;

      if (edge.getValues().containsKey("PreStrain-Dx-I")) {
        rdxi = (Double) edge.getValue("PreStrain-Dx-I");
      }
      if (edge.getValues().containsKey("PreStrain-Dy-I")) {
        rdyi = (Double) edge.getValue("PreStrain-Dy-I");
      }
      if (edge.getValues().containsKey("PreStrain-Dz-I")) {
        rdzi = (Double) edge.getValue("PreStrain-Dz-I");
      }

      if (edge.getValues().containsKey("PreStrain-Rx-I")) {
        rrxi = (Double) edge.getValue("PreStrain-Rx-I");
      }

      if (edge.getValues().containsKey("PreStrain-Ry-I")) {
        rryi = (Double) edge.getValue("PreStrain-Ry-I");
      }
      if (edge.getValues().containsKey("PreStrain-Rz-I")) {
        rrzi = (Double) edge.getValue("PreStrain-Rz-I");
      }

      if (rdxi > 0.0) {
        PreStrainDraw draw = new PreStrainDraw.DXP(edge, this.view, edge);
        draw.setRepresents(edge);
        draw.setM(combinable.getRotationMatrix(matrix));
        preStrainDraw.add(draw);
      }

      if (rdxi < 0.0) {
        PreStrainDraw draw = new PreStrainDraw.DXP(edge, this.view, edge);
        draw.setRepresents(edge);
        draw.setM(combinable.getRotationMatrix(matrix));
        preStrainDraw.add(draw);
      }

      // PREDISPLACEMENT DY
      if (rdyi > 0.0) {
        PreStrainDraw draw = new PreStrainDraw.DYP(edge, this.view, edge);
        draw.setRepresents(edge);
        draw.setM(combinable.getRotationMatrix(matrix));
        preStrainDraw.add(draw);
      }

      if (rdyi < 0.0) {
        PreStrainDraw draw = new PreStrainDraw.DYN(edge, this.view, edge);
        draw.setRepresents(edge);
        draw.setM(combinable.getRotationMatrix(matrix));
        preStrainDraw.add(draw);
      }

      // PREDISPLACEMENT DZ
      if (rdzi > 0.0) {
        PreStrainDraw draw = new PreStrainDraw.DZP(edge, this.view, edge);
        draw.setRepresents(edge);
        draw.setM(combinable.getRotationMatrix(matrix));
        preStrainDraw.add(draw);
      }

      if (rdzi < 0.0) {
        PreStrainDraw draw = new PreStrainDraw.DZN(edge, this.view, edge);
        draw.setRepresents(edge);
        draw.setM(combinable.getRotationMatrix(matrix));
        preStrainDraw.add(draw);
      }

      // PREDISPLACEMENT RX
      if (rrxi > 0.0) {
        PreStrainDraw draw = new PreStrainDraw.RXP(edge, this.view, edge);
        draw.setRepresents(edge);
        draw.setM(combinable.getRotationMatrix(matrix));
        preStrainDraw.add(draw);
      }

      if (rrxi < 0.0) {
        PreStrainDraw draw = new PreStrainDraw.RXN(edge, this.view, edge);
        draw.setRepresents(edge);
        draw.setM(combinable.getRotationMatrix(matrix));
        preStrainDraw.add(draw);
      }

      // PREDISPLACEMENT RY
      if (rryi > 0.0) {
        PreStrainDraw draw = new PreStrainDraw.RYP(edge, this.view, edge);
        draw.setRepresents(edge);
        draw.setM(combinable.getRotationMatrix(matrix));
        preStrainDraw.add(draw);
      }

      if (rryi < 0.0) {
        PreStrainDraw draw = new PreStrainDraw.RYN(edge, this.view, edge);
        draw.setRepresents(edge);
        draw.setM(combinable.getRotationMatrix(matrix));
        preStrainDraw.add(draw);
      }

      // PREDISPLACEMENT RZ
      if (rrzi > 0.0) {
        PreStrainDraw draw = new PreStrainDraw.RZP(edge, this.view, edge);
        draw.setRepresents(edge);
        draw.setM(combinable.getRotationMatrix(matrix));
        preStrainDraw.add(draw);
      }

      if (rrzi < 0.0) {
        PreStrainDraw draw = new PreStrainDraw.RZN(edge, this.view, edge);
        draw.setRepresents(edge);
        draw.setM(combinable.getRotationMatrix(matrix));
        preStrainDraw.add(draw);
      }

      if (edge.getValues().containsKey("PreStrain-Dx-F")) {
        rdxf = (Double) edge.getValue("PreStrain-Dx-F");
      }
      if (edge.getValues().containsKey("PreStrain-Dy-F")) {
        rdyf = (Double) edge.getValue("PreStrain-Dy-F");
      }
      if (edge.getValues().containsKey("PreStrain-Dz-F")) {
        rdzf = (Double) edge.getValue("PreStrain-Dz-F");
      }

      if (edge.getValues().containsKey("PreStrain-Rx-F")) {
        rrxf = (Double) edge.getValue("PreStrain-Rx-F");
      }

      if (edge.getValues().containsKey("PreStrain-Ry-F")) {
        rryf = (Double) edge.getValue("PreStrain-Ry-F");
      }
      if (edge.getValues().containsKey("PreStrain-Rz-F")) {
        rrzf = (Double) edge.getValue("PreStrain-Rz-F");
      }

      if (rdxf > 0.0) {
        PreStrainDraw draw = new PreStrainDraw.DXPF(edge, this.view, edge);
        draw.setRepresents(edge);
        draw.setM(combinable.getRotationMatrix(matrix));
        preStrainDraw.add(draw);
      }

      if (rdxf < 0.0) {
        PreStrainDraw draw = new PreStrainDraw.DXNF(edge, this.view, edge);
        draw.setRepresents(edge);
        draw.setM(combinable.getRotationMatrix(matrix));
        preStrainDraw.add(draw);
      }

      // PREDISPLACEMENT DY
      if (rdyf > 0.0) {
        PreStrainDraw draw = new PreStrainDraw.DYPF(edge, this.view, edge);
        draw.setRepresents(edge);
        draw.setM(combinable.getRotationMatrix(matrix));
        preStrainDraw.add(draw);
      }

      if (rdyf < 0.0) {
        PreStrainDraw draw = new PreStrainDraw.DYNF(edge, this.view, edge);
        draw.setRepresents(edge);
        draw.setM(combinable.getRotationMatrix(matrix));
        preStrainDraw.add(draw);
      }

      // PREDISPLACEMENT DZ
      if (rdzf > 0.0) {
        PreStrainDraw draw = new PreStrainDraw.DZPF(edge, this.view, edge);
        draw.setRepresents(edge);
        draw.setM(combinable.getRotationMatrix(matrix));
        preStrainDraw.add(draw);
      }

      if (rdzf < 0.0) {
        PreStrainDraw draw = new PreStrainDraw.DZNF(edge, this.view, edge);
        draw.setRepresents(edge);
        draw.setM(combinable.getRotationMatrix(matrix));
        preStrainDraw.add(draw);
      }

      // PREDISPLACEMENT RX
      if (rrxf > 0.0) {
        PreStrainDraw draw = new PreStrainDraw.RXPF(edge, this.view, edge);
        draw.setRepresents(edge);
        draw.setM(combinable.getRotationMatrix(matrix));
        preStrainDraw.add(draw);
      }

      if (rrxf < 0.0) {
        PreStrainDraw draw = new PreStrainDraw.RXNF(edge, this.view, edge);
        draw.setRepresents(edge);
        draw.setM(combinable.getRotationMatrix(matrix));
        preStrainDraw.add(draw);
      }

      // PREDISPLACEMENT RY
      if (rryf > 0.0) {
        PreStrainDraw draw = new PreStrainDraw.RYPF(edge, this.view, edge);
        draw.setRepresents(edge);
        draw.setM(combinable.getRotationMatrix(matrix));
        preStrainDraw.add(draw);
      }

      if (rryf < 0.0) {
        PreStrainDraw draw = new PreStrainDraw.RYNF(edge, this.view, edge);
        draw.setRepresents(edge);
        draw.setM(combinable.getRotationMatrix(matrix));
        preStrainDraw.add(draw);
      }

      // PREDISPLACEMENT RZ
      if (rrzf > 0.0) {
        PreStrainDraw draw = new PreStrainDraw.RZPF(edge, this.view, edge);
        draw.setRepresents(edge);
        draw.setM(combinable.getRotationMatrix(matrix));
        preStrainDraw.add(draw);
      }

      if (rrzf < 0.0) {
        PreStrainDraw draw = new PreStrainDraw.RZNF(edge, this.view, edge);
        draw.setRepresents(edge);
        draw.setM(combinable.getRotationMatrix(matrix));
        preStrainDraw.add(draw);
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
    return PreStrainComposer.PRE_STRAIN_COMPOSER;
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
    return preStrainVisualizable;
  }

  /** {@inheritDoc} */
  public void setVisualizable(Visualizable visualizable) {
    this.preStrainVisualizable = (PreStrainVisualizable) visualizable;
  }

  /** {@inheritDoc} */
  public boolean isOn() {
    return this.preStrainVisualizable.isOn();
  }

  /** {@inheritDoc} */
  public void setIsOn(boolean isOn) {
    this.preStrainVisualizable.setIsOn(isOn);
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

  /** {@inheritDoc} */
  public void display(GLAutoDrawable dr) {
    if (!(this.view.getViewState().isInAction())) {
      GL2 gl = dr.getGL().getGL2();
      PreStrainDraw draw;
      ListIterator<PreStrainDraw> sts = preStrainDraw.listIterator();
      while (sts.hasNext()) {
        draw = sts.next();
        draw.draw(gl);
      }
    }
  }
}