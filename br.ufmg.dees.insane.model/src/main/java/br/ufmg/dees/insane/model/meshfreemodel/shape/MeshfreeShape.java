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

package br.ufmg.dees.insane.model.meshfreemodel.shape;

import br.ufmg.dees.insane.model.meshfreemodel.basisfunctions.BasisFunctions;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.util.ArrayList;

/**
 * A class representing a shape function for a meshfree method.
 * @author Lapo Gori
 * @since june 2017
 *
 */
public abstract class MeshfreeShape {

  /**
   * The label of this shape function.
   */
  private String label;

  /**
   * The basis function associated to this meshfree shape function.
   */
  private BasisFunctions basisFunction;

  /**
   * Construct an empty meshfree shape function.
   */
  public MeshfreeShape() {
  }

  /**
   * Returns a 1-row matrix containing the values of the shape functions 
   * at the informed point for the informed support nodes. The shape 
   * functions are ordered as the support nodes.
   * @param point the point at which the shape functions are evaluated
   * @param supportNodes the support nodes for which the shape functions are constructed
   * @return the 1-row matrix containing the shape functions
   */
  public abstract IMatrix getShapeFunction(IPoint3d point, ArrayList<MeshfreeNode> supportNodes);

  /**
   * Returns a matrix containing both the shape functions and their derivatives, 
   * evaluated at the informed point for the informed support nodes. The first row 
   * of the matrix contains the shape functions, ordered as the support nodes. The 
   * other rows contains the shape functions first derivative. 
   * @param point the point at which the shape functions and their derivatives are evaluated
   * @param supportNodes the support nodes for which the shape functions and their derivatives are constructed
   * @return the matrix containing the shape functions and their derivatives
   */
  public abstract IMatrix getShapeFunctionAndDerivative(IPoint3d point, ArrayList<MeshfreeNode> supportNodes);

  /**
   * Return the label of this hape function.
   * @return the label
   */
  public String getLabel() {
    return label;
  }

  /**
   * Set the label of this shape function.
   * @param label the label to set
   */
  public void setLabel(String label) {
    this.label = label;
  }

  /**
   * Returns the basis function associated to this shape function.
   * @return the basis function associated to this shape function
   */
  public BasisFunctions getBasisFunction() {
    return basisFunction;
  }

  /**
   * Set the basis function associated to this shape function.
   * @param basisFunction the basis function to set
   */
  public void setBasisFunction(BasisFunctions basisFunction) {
    this.basisFunction = basisFunction;
  }

  /**
   * Creates an instance of this class according to the informed string.
   * @param st the string defining the subclass
   * @return the subclass associated to the informed label
   */
  public static MeshfreeShape createInstance(String st) {

    if (st.equals(AlphaPimShape.class.getSimpleName())) {
      return new AlphaPimShape();
    }
    if (st.equals(PimShape.class.getSimpleName())) {
      return new PimShape();
    }
    if (st.equals(RPimShape.class.getSimpleName())) {
      return new RPimShape();
    }
    if (st.equals(RPimPolyReproductionShape.class.getSimpleName())) {
      return new RPimPolyReproductionShape();
    }
    return null;

  }

}
