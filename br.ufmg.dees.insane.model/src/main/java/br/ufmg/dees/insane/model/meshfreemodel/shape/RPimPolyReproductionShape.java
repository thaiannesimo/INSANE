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
import br.ufmg.dees.insane.model.meshfreemodel.basisfunctions.RadialBasisFunctions;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * A class representing radial point interpolation shape functions (RPIM) 
 * with polynomial reproduction.
 * @author Lapo Gori
 * @since september 2017
 *
 */
public class RPimPolyReproductionShape extends MeshfreeShape {

  /**
   * The polynomial basis.
   */
  private BasisFunctions polynomialBasis;
  
  /**
   * The number of polynomial terms.
   */
  private int numPolynomialTerms;
  
  /**
   * Default constructor.
   */
  public RPimPolyReproductionShape() {
  }

  @Override
  public IMatrix getShapeFunction(IPoint3d point, ArrayList<MeshfreeNode> supportNodes) {
    
    //Setting the number of basis functions and the order of the radial basis
    this.getBasisFunction().setnBasisFunctions(supportNodes.size());
    
    //Setting the centers of the radial basis functions
    ((RadialBasisFunctions) this.getBasisFunction()).setCenters(supportNodes);
    
    //Setting the number of basis functions in the polynomial basis
    this.getPolynomialBasis().setnBasisFunctions(this.numPolynomialTerms);
    
    //Computing the inverse of the radial moment matrix, Rq^(-1)
//    IMatrix rqInv = this.computeRadialMomentMatrix(supportNodes).pseudoInverse();
    IMatrix rqInv = this.computeRadialMomentMatrix(supportNodes).inverseJama();
    
    //Computing the polynomial moment matrix Pm and its transpose Pm^T
    IMatrix pm = this.computePolynomialMomentMatrix(supportNodes);
    IMatrix pmT = pm.transpose3();
    
    //Computing the auxiliary product Pm^T Rq^(-1)
    IMatrix aux1 = pmT.mul2(rqInv);
    
    //Computing the matrix Sb = ( Pm^T Rq^(-1) Pm )^(-1) Pm^T Rq^(-1)
    IMatrix sb = aux1.mul2(pm);
//    sb = sb.pseudoInverse();
    sb = sb.inverseJama();
    sb.mul(aux1);
    
    //Computing the matrix Sa = Rq^(-1) - Rq^(-1) Pm Sb
    IMatrix aux2 = rqInv.mul2(pm);
    aux2.mul(sb);
    IMatrix sa = rqInv.sub2(aux2);
    
    //The vector containing the radial basis functions evaluated at the informed point
    IVector rBasis = this.getBasisFunction().getBasisFunctions(point);
    
    //The vector containing the polynomial basis functions evaluated at the informed point
    IVector pBasis = this.getPolynomialBasis().getBasisFunctions(point);
    
    //Initialization of the vector of shape functions
    IVector sfVector = new IVector(supportNodes.size());
    
    //Evaluating the shape functions vector
    IVector auxSf1 = new IVector(supportNodes.size());
    auxSf1.mul(rBasis, sa);
    
    IVector auxSf2 = new IVector(supportNodes.size());
    auxSf2.mul(pBasis, sb);
    
    sfVector.add(auxSf1, auxSf2);
    
    //Initialization of the 1-row matrix of shape functions
    IMatrix sf = new IMatrix(1, supportNodes.size()); 
    
    //Setting the vector aux into the first row of the matrix sf
    sf.setRow(0, sfVector);
    
    return sf;
  }

  @Override
  public IMatrix getShapeFunctionAndDerivative(IPoint3d point, ArrayList<MeshfreeNode> supportNodes) {
    
    //Setting the number of basis functions and the order of the radial basis
    this.getBasisFunction().setnBasisFunctions(supportNodes.size());
    
    //Setting the centers of the radial basis functions
    ((RadialBasisFunctions) this.getBasisFunction()).setCenters(supportNodes);
    
    //Setting the number of basis functions in the polynomial basis
    this.getPolynomialBasis().setnBasisFunctions(this.numPolynomialTerms);
    
    //Computing the inverse of the radial moment matrix, Rq^(-1)
//    IMatrix rqInv = this.computeRadialMomentMatrix(supportNodes).pseudoInverse();
    IMatrix rqInv = this.computeRadialMomentMatrix(supportNodes).inverseJama();
    
    //Computing the polynomial moment matrix Pm and its transpose Pm^T
    IMatrix pm = this.computePolynomialMomentMatrix(supportNodes);
    IMatrix pmT = pm.transpose3();
    
    //Computing the auxiliary product Pm^T Rq^(-1)
    IMatrix aux1 = pmT.mul2(rqInv);
    
    //Computing the matrix Sb = ( Pm^T Rq^(-1) Pm )^(-1) Pm^T Rq^(-1)
    IMatrix sb = aux1.mul2(pm);
//    sb = sb.pseudoInverse();
    sb = sb.inverseJama();
    sb.mul(aux1);
    
    //Computing the matrix Sa = Rq^(-1) - Rq^(-1) Pm Sb
    IMatrix aux2 = rqInv.mul2(pm);
    aux2.mul(sb);
    IMatrix sa = rqInv.sub2(aux2);
    
    //The vector containing the radial basis functions evaluated at the informed point
    IVector rBasis = this.getBasisFunction().getBasisFunctions(point);
    
    //The vector containing the polynomial basis functions evaluated at the informed point
    IVector pBasis = this.getPolynomialBasis().getBasisFunctions(point);
    
    //Initialization of the vector of shape functions
    IVector sfVector = new IVector(supportNodes.size());
    
    //Evaluating the shape functions vector
    IVector auxSf1 = new IVector(supportNodes.size());
    auxSf1.mul(rBasis, sa);
    IVector auxSf2 = new IVector(supportNodes.size());
    auxSf2.mul(pBasis, sb); 
    sfVector.add(auxSf1, auxSf2);
    
    //Evaluating the shape functions derivatives matrix
    IMatrix auxSfDer1 = this.getBasisFunction().getDerivedBasisFunctions(point);
    auxSfDer1.transpose();
    auxSfDer1.mul(sa);

    IMatrix auxSfDer2 = this.getPolynomialBasis().getDerivedBasisFunctions(point);
    auxSfDer2.transpose();
    auxSfDer2.mul(sb);
    
    IMatrix sfDer = auxSfDer1.add2(auxSfDer2);
    sfDer.add(auxSfDer1, auxSfDer2);
    
    //Initialization of the matrix containing the shape functions and their derivatives
    IMatrix sf = new IMatrix(sfDer.getNumRow() + 1, supportNodes.size());
    
    //Setting the values in the matrix
    sf.setRow(0, sfVector);
    sfDer.copySubMatrix(0, 0, sfDer.getNumRow(), supportNodes.size(), 1, 0, sf);
    
    return sf;
    
  }

  /**
   * Computes the moment matrix of radial basis functions for the informed support nodes.
   * @param supportNodes a list of support nodes
   * @return the moment matrix associated to the radial basis functions
   */
  private IMatrix computeRadialMomentMatrix(ArrayList<MeshfreeNode> supportNodes) {
    
    //Initialization of the moment matrix
    IMatrix rq = new IMatrix(supportNodes.size(), this.getBasisFunction().getnBasisFunctions());

    //Loop over the support nodes
    ListIterator<MeshfreeNode> nodes = supportNodes.listIterator();
    int counter = 0; // A counter for the rows of the matrix
    while (nodes.hasNext()) {
      IPoint3d point = nodes.next().getPoint();

      //Evaluation of the basis functions at the considered node
      IVector aux = this.getBasisFunction().getBasisFunctions(point);
      //Setting the basis functions in the matrix
      rq.setRow(counter, aux);

      counter++;
    }

    return rq;
  }
  
  /**
   * Computes the moment matrix of polynomial basis functions for the informed support nodes. 
   * This is a rectangular matrix n x m, with n number of support nodes and m number of 
   * polynomial terms.
   * @param supportNodes a list of support nodes
   * @return the moment matrix associated to the polynomial basis
   */
  private IMatrix computePolynomialMomentMatrix(ArrayList<MeshfreeNode> supportNodes) {
    //Initialization of the matrix
    IMatrix pm = new IMatrix(supportNodes.size(), this.numPolynomialTerms);
    
    //A counter for the rows of the matrix
    int counter = 0;
    
    //Loop over the support nodes
    ListIterator<MeshfreeNode> nodesList = supportNodes.listIterator();
    MeshfreeNode node;
    IVector p;
    while (nodesList.hasNext()) {
      //The current node
      node = nodesList.next();
      
      //Evaluation of the polynomial basis function at the current node
      p = this.getPolynomialBasis().getBasisFunctions(node.getPoint());
      
      //Setting the row of the matrix
      pm.setRow(counter, p);
      
      //Updating the counter
      counter++;
    }
    
    return pm;
  }
  
  /**
   * Return the polynomial basis of this shape function.
   * @return the polynomial basis
   */
  public BasisFunctions getPolynomialBasis() {
    return polynomialBasis;
  }

  /**
   * Set the polynomial basis of this shape function.
   * @param polynomialBasis the polynomial basis to set
   */
  public void setPolynomialBasis(BasisFunctions polynomialBasis) {
    this.polynomialBasis = polynomialBasis;
  }

  /**
   * Returns the number of polynomial terms.
   * @return the number of polynomial terms
   */
  public int getNumPolynomialTerms() {
    return numPolynomialTerms;
  }

  /**
   * Set the number of polynomial terms.
   * @param numPolynomialTerms the number of polynomial terms to set
   */
  public void setNumPolynomialTerms(int numPolynomialTerms) {
    this.numPolynomialTerms = numPolynomialTerms;
  }

}
