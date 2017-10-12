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

package br.ufmg.dees.insane.model.mfreemodel.shape;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.mfreemodel.basis.BasisFunction;
import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;

/**
 * A class representing a Mesh Free nodal shape.
 *
 * @author Ramon Silva, Roque Pitangueira
 * @since April 2008, last modified May 2009
 *
 */

public abstract class MfreeShape {

  /** Every MLS shape function has one basis function. */
  private BasisFunction bf;

  /**
   * Get the basis function.
   * 
   * @return This basis function.
   */
  public BasisFunction getBf() {
    return bf;
  }

  /**
   * Set the basis function.
   * 
   * @param bf The basis function.
   */
  public void setBf(BasisFunction bf) {
    this.bf = bf;
  }

  /**
   * Returns the IMatrix containing the values of shape function and their first
   * derivatives evaluated at xq. Storage is like this: 1st row: shape function,
   * 2nd row: d()/dx, 3rd row: d()/dy, 4th row: d()/dz
   * 
   * @param xq The IVector containing the Cartesian coordinates of the point of
   *          interest xq.
   * @param nodes A subset of mesh free nodes of the MfreeModel stored in an
   *          ArrayList.
   * @return The IMatrix containing the values of shape function and their first
   *         derivatives evaluated at xq.
   */
  // public abstract IMatrix getShapeFunction(IPoint3d xq, ArrayList<MfreeNode>
  // nodes);

  /**
   * Returns the IMatrix containing the values of shape function and their first
   * derivatives evaluated at xq. Storage is like this: 1st row: shape function,
   * 2nd row: d()/dx, 3rd row: d()/dy, 4th row: d()/dz
   * 
   * @param xq The IVector containing the Cartesian coordinates of the point of
   *          interest xq.
   * @param nodes A subset of mesh free nodes of the MfreeModel stored in an
   *          ArrayList.
   * @param elem A coupling finite element.
   * @return The IMatrix containing the values of shape function and their first
   *         derivatives evaluated at xq.
   */
  public abstract IMatrix getShapeFunction(IPoint3d xq, ArrayList<MfreeNode> nodes, Element elem);

  /**
   * Returns only the shape function of the node availed at point xq using the
   * node support domain. This method does not calculate the derivatives and
   * does not uses coupling elements. So it is not valid when the coupling
   * method is adopted.
   * 
   * @param xq The IPoint3d containing the Cartesian coordinates of the point of
   *          interest xq.
   * @param node The MfreeNode in question
   * @return The shape function of the node availed at xq using the node support
   *         domain
   */
  public abstract double getShapeFunctionOnly(IPoint3d xq, MfreeNode node);

  // /**
  // * Returns the IMatrix containing the values of shape function and their
  // first derivatives
  // * evaluated at xq. Storage is like this:
  // * 1st row: shape function, 2nd row: d()/dx, 3rd row: d()/dy, 4th row:
  // d()/dz
  // * @param xq The IVector containing the Cartesian coordinates of the point
  // of interest xq.
  // * @param nodes A subset of mesh free nodes of the MfreeModel stored in an
  // ArrayList.
  // * @param elements A list of coupling finite elements.
  // * @return The IMatrix containing the values of shape function and their
  // first derivatives
  // * evaluated at xq.
  // */
  // public abstract IMatrix getShapeFunction(IPoint3d xq, ArrayList<MfreeNode>
  // nodes, ArrayList<Element> elements);

  /**
   * Returns the IVector containing the values of shape function evaluated at
   * xq.
   * 
   * @param xq The IVector containing the Cartesian coordinates of the point of
   *          interest xq.
   * @param nodes A subset of mesh free nodes of the MfreeModel stored in an
   *          ArrayList.
   * @param couplingElement A coupling finite element.
   * @return The IVector containing the values of shape function evaluated at
   *         xq.
   */
  public abstract IVector getShapeFunctionOnly(IPoint3d xq, ArrayList<MfreeNode> nodes, Element couplingElement);

  //
  // /**
  // * Returns the IVector containing the values of shape function evaluated at
  // xq.
  // * @param xq The IVector containing the Cartesian coordinates of the point
  // of interest xq.
  // * @param nodes A subset of mesh free nodes of the MfreeModel stored in an
  // ArrayList.
  // * @param couplingElements A list of coupling finite elements.
  // * @return The IVector containing the values of shape function evaluated at
  // xq.
  // */
  // public abstract IVector getShapeFunctionOnly(IPoint3d xq,
  // ArrayList<MfreeNode> nodes, ArrayList<Element> couplingElements);
  //
  // /**
  // * Returns the IMatrix containing the values of shape function and their
  // first derivatives
  // * evaluated at xq. Storage is like this:
  // * 1st row: shape function, 2nd row: d()/dx, 3rd row: d()/dy, 4th row:
  // d()/dz
  // * @param xq The IVector containing the Cartesian coordinates of the point
  // of interest xq.
  // * @param nodes A subset of mesh free nodes of the MfreeModel stored in a
  // TreeSet.
  // * @return The IMatrix containing the values of shape function and their
  // first derivatives
  // * evaluated at xq.
  // */
  // public abstract IMatrix getShapeFunction(IPoint3d xq, TreeSet<MfreeNode>
  // nodes);
  //
  // /**
  // * Returns the IMatrix containing the values of the shape function first
  // derivative evaluated at xq.
  // * @param xq The array containing the Cartesian coordinates at which the
  // derived shape function will be evaluated.
  // * @param nodes The array containing all nodes in the MfreeModel.
  // * @return The IMatrix containing the values of the derived shape function
  // evaluated at xq.
  // */
  // public abstract IMatrix getShapeFunctionFirstDerivative(IPoint3d xq,
  // ArrayList<MfreeNode> nodes);

  /**
   * Sets the PU shape (for Hp Cloud model).
   * 
   * @param oldShape The PU shape to be set.
   */
  public void setOriginalShape(MfreeShape oldShape) {
    // TODO Auto-generated method stub

  }

  /**
   * Returns the OriginalShape (PU shape from original MFree Shape).
   * 
   * @return The OriginalShape (PU shape from original MFree Shape).
   */
  public MfreeShape getOriginalShape() {
    return null;
  }

  /**
   * Returns the IMatrix containing the values of shape function and their first
   * derivatives evaluated at xq. Storage is like this: 1st row: shape function,
   * 2nd row: d()/dx, 3rd row: d()/dy, 4th row: d()/dz
   * 
   * @param xq The IVector containing the Cartesian coordinates of the point of
   *          interest xq.
   * @param nodesOfInfluenceDomain A subset of mesh free nodes of the MfreeModel
   *          stored in an ArrayList.
   * @param elem A coupling finite element.
   * @param parametric a parametric element
   * @param analysisModel a type for analysis model: plane stress or plane
   *          strain
   * @return The IMatrix containing the values of shape function and their first
   *         derivatives evaluated at xq.
   */
  public abstract IMatrix getShapeFunction(IPoint3d xq, ArrayList<MfreeNode> nodesOfInfluenceDomain, Element elem,
      ParametricElement parametric, AnalysisModel analysisModel);

  /**
   * Returns the IMatrix containing the values of shape function and their first
   * derivatives evaluated at xq. Storage is like this: 1st row: shape function,
   * 2nd row: d()/dx, 3rd row: d()/dy, 4th row: d()/dz
   * 
   * @param xq The IVector containing the Cartesian coordinates of the point of
   *          interest xq.
   * @param nodesOfInfluenceDomain A subset of mesh free nodes of the MfreeModel
   *          stored in an ArrayList.
   * @param elem A coupling finite element.
   * @param parametric a parametric element
   * @param analysisModel a type for analysis model: plane stress or plane
   *          strain
   * @return The IMatrix containing the values of shape function and their first
   *         derivatives evaluated at xq.
   */
  public abstract IMatrix getShapeFunctionOnly(IPoint3d xq, ArrayList<MfreeNode> nodesOfInfluenceDomain, Element elem,
      ParametricElement parametric, AnalysisModel analysisModel);

}
