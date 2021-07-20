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

import br.ufmg.dees.insane.model.meshfreemodel.basisfunctions.RadialBasisFunctions;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * A class representing a shape function for radial point interpolation methods (RPIM).
 * @author Lapo Gori
 * @since june 2017
 *
 */
public class RPimShape extends MeshfreeShape {

  /**
   * Construct an empty PIM shape function.
   */
  public RPimShape() {
  }

  @Override
  public IMatrix getShapeFunction(IPoint3d point, ArrayList<MeshfreeNode> supportNodes) {

    //Initialization of the 1-row matrix of shape functions
    IMatrix sf = new IMatrix(1, supportNodes.size()); 
    
    //Setting the number of basis functions and the order of the radial basis
    this.getBasisFunction().setnBasisFunctions(supportNodes.size());
    
    //Setting the centers of the radial basis functions
    ((RadialBasisFunctions) this.getBasisFunction()).setCenters(supportNodes);

    //Initialization of the vector of shape functions
    IVector aux = new IVector(supportNodes.size());

    //Computing the moment matrix and its inverse
    IMatrix pqInv = this.computeMomentMatrix(supportNodes).inverseJama();

    //The vector containing the basis functions evaluated at the informed point
    IVector p = this.getBasisFunction().getBasisFunctions(point);

    //Evaluation of the shape functions vector
    aux.mul(p, pqInv);
    
    //Setting the vector aux into the first row of the matrix sf
    sf.setRow(0, aux);
    
    return sf;
  }

  @Override
  public IMatrix getShapeFunctionAndDerivative(IPoint3d point, ArrayList<MeshfreeNode> supportNodes) {

    //Setting the number of basis functions and the order of the polynomial basis
    this.getBasisFunction().setnBasisFunctions(supportNodes.size());
    
    //Setting the centers of the radial basis functions
    ((RadialBasisFunctions) this.getBasisFunction()).setCenters(supportNodes);

    //Computing the moment matrix and its inverse
    IMatrix pqInv = this.computeMomentMatrix(supportNodes).inverseJama();

    //The shape functions vector
    IVector aux = this.getBasisFunction().getBasisFunctions(point);
    IVector aux2 = new IVector(aux.getSize());
    aux2.mul(aux, pqInv);

    //The shape derivatives matrix
    IMatrix aux3 = this.getBasisFunction().getDerivedBasisFunctions(point);
    aux3.transpose(); //number of columns equals to the number of nodes
    aux3.mul(pqInv);

    //Initialization of the matrix containing the shape functions and their derivatives
    IMatrix sf = new IMatrix(aux3.getNumRow() + 1, supportNodes.size());

    //Setting the values in the matrix
    sf.setRow(0, aux2);
    aux3.copySubMatrix(0, 0, aux3.getNumRow(), supportNodes.size(), 1, 0, sf);


    return sf;
  }


  /**
   * Computes the moment matrix for the informed support nodes.
   * @param supportNodes the support nodes at which the basis functions are evaluated
   * @return the moment matrix
   */
  protected IMatrix computeMomentMatrix(ArrayList<MeshfreeNode> supportNodes) {

    //Initialization of the moment matrix
    IMatrix pq = new IMatrix(supportNodes.size(), this.getBasisFunction().getnBasisFunctions());

    //Loop over the support nodes
    ListIterator<MeshfreeNode> nodes = supportNodes.listIterator();
    int counter = 0; // A counter for the rows of the matrix
    while (nodes.hasNext()) {
      IPoint3d point = nodes.next().getPoint();

      //Evaluation of the basis functions at the considered node
      IVector aux = this.getBasisFunction().getBasisFunctions(point);
      //Setting the basis functions in the matrix
      pq.setRow(counter, aux);

      counter++;
    }

    return pq;
  }

}
