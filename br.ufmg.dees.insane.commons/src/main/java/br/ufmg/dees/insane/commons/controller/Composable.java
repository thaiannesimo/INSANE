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

package br.ufmg.dees.insane.commons.controller;

import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import com.jogamp.opengl.GLAutoDrawable;

import java.awt.Point;

/**
 * An auxiliary interface for the controller classes of the insane system.
 * 
 * @author Penna, Samuel & Pitanguiera, Roque
 * @since October 2008
 */
public interface Composable {

  /**
   * Returns the compose label.
   * @return The compose label
   */
  public String getLabel();

  /**
   * Composes a set of draws representing part of the graphical insane system.
   */
  public void compose();

  /**
   * Draws the draw set into the java openGl graphics.
   * @param drawable The JOGL Graphics
   */
  public void display(GLAutoDrawable drawable);

  /**
   * Selects the draws that contains a given point.
   * @param p The given point
   */
  public void select(Point p);

  /**
   * Selects the draws that contains a given point.
   * @param p The given point
   */
  public void select(IPoint3d p);

  /**
   * Selects all the draw objects of the compose.
   */
  public void selectAll();

  /**
   * Deselects all the draw objects of the compose.
   */
  public void deSelectAll();

  /**
   * Remove all items from the draws list and the model.
   */
  public void removeAll();

  /**
   * Verifies if any draw contains a given point.
   * @param p3d The given point
   * @return true if contains and false if else
   */
  public boolean contains(IPoint3d p3d);

  /**
   * Sets the view characteristics of the compose.
   * @param visualizable A object representing the view characteristic of the compose
   */
  public void setVisualizable(Visualizable visualizable);

  /**
   * Gets the view characteristics of the compose.
   * @return A object representing the view characteristic of the compose
   */
  public Visualizable getVisualizable();

  /**
   * isOn.
   * @return true or false.
   */
  public boolean isOn();

  /**
   * setIsOn.
   * @param isOn set if the composable is on or off.
   */
  public void setIsOn(boolean isOn);

  /**
   * Sets dataStructure.
   * @param dataStructure the dataStructure to set
   */
  public void setDataStructure(HalfEdgeDataStructure dataStructure);

  /**
   * Returns HalfEdgeDataStructure.
   * @return HalfEdgeDataStructure
   */
  public HalfEdgeDataStructure getDataStructure();

}