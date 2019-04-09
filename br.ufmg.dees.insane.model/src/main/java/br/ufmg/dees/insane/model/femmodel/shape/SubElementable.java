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

package br.ufmg.dees.insane.model.femmodel.shape;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.util.ArrayList;

/**
 * An interface for elements that can be divided in subelements and boundaries.
 */
public interface SubElementable {

  /**
   * Get the shape of the sub-element of a given element.
   * 
   * @return The shape of the sub-element.
   */
  public Shape getSubElementShape();

  /**
   * Get an array of nodes natural coordinates for the creation of the
   * sub-elements of the shape.
   * 
   * @param n The reference incidence.
   * @param lb The shift parameter.
   * @return Array with the nodes numbers.
   */
  public ArrayList<double[][]> getSubElementsNodesNaturalCoordinates(int n, double[] lb);

  /**
   * Get an array of nodes natural coordinates for the creation of the
   * sub-elements for a constant element.
   * 
   * @return Array with the nodes numbers.
   */
  public ArrayList<double[][]> getSubElementsNodesNaturalCoordinatesForConstElem();
  
  /**
   * Get the shape of the boundary of a given element.
   * 
   * @return The shape of the boundary.
   */
  public Shape getBoundaryShape();

  /**
   * Get an array of nodes natural coordinates for the creation of the outer
   * boundary elements of the shape.
   * 
   * @param n The reference incidence.
   * @param lb The shift parameter.
   * @return Array with the nodes numbers.
   */
  public ArrayList<double[][]> getOuterBoundaryNodesNaturalCoordinates(int n, double[] lb);

  /**
   * Get an array of nodes natural coordinates for the creation of the outer
   * boundary elements for a constant element.
   * 
   * @return Array with the nodes numbers.
   */
  public ArrayList<double[][]> getOuterBoundaryNodesNaturalCoordinatesForConstElem();

  /**
   * Get an IMatrix containing nodal coordinates of this shape in natural
   * system. This method consider the lambda parameters of discontinuous
   * elements.
   * 
   * @param lb The shift parameter.
   * @return An IMatrix.
   */
  public IMatrix getNaturalNodalCoords(double[] lb);

  /**
   * Get an double array containing nodal natural coordinates specifically used
   * during weakly and strongly singular integration procedures.
   * 
   * @param n The reference incidence.
   * @param lb The shift parameter.
   * @return A double array.
   */
  public double[] getNaturalCoordsArrayToMakeSubElements(int n, double[] lb);

}
