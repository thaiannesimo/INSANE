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

package br.ufmg.dees.insane.commons.controller.composers;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.visualizable.AxisVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import com.jogamp.opengl.GLAutoDrawable;

import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;

/**
 * AxisComposer is a class responsible to compose the axis.
 * 
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque & Vilela, Carlos
 * @since 5 August 2009
 */
public class AxisComposer implements Composable {

  private IView view;
  private AxisVisualizable axisVisualizable;
  // private ArrayList<Draw> axis = new ArrayList<Draw>();
  public static final String AXIS_COMPOSER = "AXIS_COMPOSER";

  /**
   * The Constructor method for this class.
   * 
   * @param view The view
   */
  public AxisComposer(IView view) {
    this.view = view;
    this.axisVisualizable = view.getViewState().getAxisVisualizable();
  }

  /** {@inheritDoc} */
  public void compose() {
    // axis = new ArrayList<Draw>();
    // double x, y, z;
    //
    // if (view.getViewStateJOGL().getAxisAtBaricenter()) {
    // x = view.getControllerJOGL().getBarycenter().getCoords().getX();
    // y = view.getControllerJOGL().getBarycenter().getCoords().getY();
    // z = view.getControllerJOGL().getBarycenter().getCoords().getZ();
    // } else {
    // x = view.getViewStateJOGL().getAxisXPosition();
    // y = view.getViewStateJOGL().getAxisYPosition();
    // z = view.getViewStateJOGL().getAxisZPosition();
    // }
    //
    // IPoint3d pt = new IPoint3d(x, y, z);
    //
    // AxisDrawLocal axisDraw = new AxisDrawLocal(pt, this.view, pt);
    // axis.add(axisDraw);
  }

  /** {@inheritDoc} */
  public void draw(Graphics2D g) {
    // ListIterator<Draw> pts = axis.listIterator();
    // while (pts.hasNext()) {
    // AxisDrawLocal ed = (AxisDrawLocal) pts.next();
    // ed.setScale(view.getViewState().getAxisMarkSize());
    // ed.draw(g);
    // }

  }

  /** {@inheritDoc} */
  public void select(Point p) {
  }

  /** {@inheritDoc} */
  public void selectAll() {
  }

  /**
   * Verifies if any draw contains a given point.
   * 
   * @param p2d The given point
   * @return true if contains and false if else
   */
  public boolean contains(Point2D p2d) {
    return false;
  }

  /** {@inheritDoc} */
  public String getLabel() {
    return AxisComposer.AXIS_COMPOSER;
  }

  /** {@inheritDoc} */
  public boolean contains(IPoint3d arg0) {
    return false;
  }

  /** {@inheritDoc} */
  public void deSelectAll() {
  }

  /** {@inheritDoc} */
  public Visualizable getVisualizable() {
    return axisVisualizable;
  }

  /** {@inheritDoc} */
  public void setVisualizable(Visualizable visualizable) {
    this.axisVisualizable = (AxisVisualizable) visualizable;
  }

  /** {@inheritDoc} */
  public void display(GLAutoDrawable drawable) {

  }

  /** {@inheritDoc} */
  public HalfEdgeDataStructure getDataStructure() {
    return null;
  }

  /** {@inheritDoc} */
  public boolean isOn() {
    return false;
  }

  /** {@inheritDoc} */
  public void removeAll() {
  }

  /** {@inheritDoc} */
  public void select(IPoint3d p) {

  }

  /** {@inheritDoc} */
  public void setDataStructure(HalfEdgeDataStructure dataStructure) {

  }

  /** {@inheritDoc} */
  public void setIsOn(boolean isOn) {

  }

  /**
   * Return the IViewJOGL.
   * 
   * @return the view the IViewJOGL.
   */
  public IView getView() {
    return view;
  }

  /**
   * Set the IViewJOGL to view.
   * 
   * @param view the view to set
   */
  public void setView(IView view) {
    this.view = view;
  }
}
