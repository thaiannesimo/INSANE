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

package br.ufmg.dees.insane.analysismodel;

import br.ufmg.dees.insane.util.geometricproperties.GeometricProperties;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * A class representing a generic BemAnalysisModel. Temporary.
 * 
 * @author Filipe Emanuel
 * @since September 2011
 */

public abstract class BemAnalysisModel extends AnalysisModel {

  private static final long serialVersionUID = 1L;

  @Override
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getDualInternalVariablesOperator(IMatrix e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix modifyDualInternalVariablesOperator(IMatrix e, GeometricProperties gps) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector modifyDualInternalVariablesVector(IVector s, GeometricProperties gps) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getStateVariablesOperator(IMatrix d, IVector n, IMatrix c) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public int getNumberOfInternalVariables() {
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public int getNumberOfDualInternalVariables() {
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public String[] getInternalVariablesLabels() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public String[] getDualInternalVariablesLabels() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public int getDominion() {
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public StringPointValues getDOFLabels() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<StringPointValues> getDOFLabels(int n) {
    ArrayList<StringPointValues> al = new ArrayList<StringPointValues>();
    StringPointValues spv = this.getDOFLabels();
    for (int i = 0; i < n; i++) {
      al.add(i, spv);
    }
    return al;
  }

  @Override
  public int getNumberOfDOF(int n) {
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public int getDOFindex(String s, int nDOF) {
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public boolean containsDOFlabel(String d) {
    // TODO Auto-generated method stub
    return false;
  }

  /**
   * Returns the stress recovery terms due to prescribed initial stresses. Used
   * for the local recovery approach. (YET TO EVALUATE THE POSSIBILITY OF A
   * BETTER WAY)
   * 
   * @param vNormal A vector containing the normal direction cosines of the
   *          surface at the field point.
   * @param matValues A IMatrix containing the material properties values.
   * @return The matrix containing the stress recovery terms coefficients.
   */
  public IMatrix getStressRecoveryInitialStressTerms(IVector vNormal, IMatrix matValues) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the stress recovery terms due to prescribed initial strains. Used
   * for the local recovery approach. (YET TO EVALUATE THE POSSIBILITY OF A
   * BETTER WAY)
   * 
   * @param vNormal A vector containing the normal direction cosines of the
   *          surface at the field point.
   * @param matValues A IMatrix containing the material properties values.
   * @return The matrix containing the stress recovery terms coefficients.
   */
  public IMatrix getStressRecoveryInitialStrainTerms(IVector vNormal, IMatrix matValues) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the strain recovery terms due to prescribed initial stresses. Used
   * for the local recovery approach. (YET TO EVALUATE THE POSSIBILITY OF A
   * BETTER WAY)
   * 
   * @param vNormal A vector containing the normal direction cosines of the
   *          surface at the field point.
   * @param matValues A IMatrix containing the material properties values.
   * @return The matrix containing the stress recovery terms coefficients.
   */
  public IMatrix getStrainRecoveryInitialStressTerms(IVector vNormal, IMatrix matValues) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the strain recovery terms due to prescribed initial strains. Used
   * for the local recovery approach. (YET TO EVALUATE THE POSSIBILITY OF A
   * BETTER WAY)
   * 
   * @param vNormal A vector containing the normal direction cosines of the
   *          surface at the field point.
   * @param matValues A IMatrix containing the material properties values.
   * @return The matrix containing the stress recovery terms coefficients.
   */
  public IMatrix getStrainRecoveryInitialStrainTerms(IVector vNormal, IMatrix matValues) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  // ----------------------------------------------- //
  // (* Displacement gradient evaluation methods. *) //
  // ----------------------------------------------- //

  /**
   * Get the displacement gradient A matrix in local coordinates.
   * 
   * @param matValues A HashMap containing the material properties values.
   * @return The displacement gradient A matrix.
   */
  public IMatrix getDisplacementGradientAMatrix(HashMap<String, Double> matValues) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Get the displacement gradient B matrix in local coordinates.
   * 
   * @param matValues A HashMap containing the material properties values.
   * @param dl A matrix containing local derivatives of shape functions.
   * @param cN A matrix containing the nodal coordinates in Cartesian system.
   * @return The displacement gradient B matrix.
   */
  public IMatrix getDisplacementGradientBMatrix(HashMap<String, Double> matValues, IMatrix dl, IMatrix cN) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Get the displacement gradient C matrix in local coordinates.
   * 
   * @param matValues A HashMap containing the material properties values.
   * @return The displacement gradient C matrix.
   */
  public IMatrix getDisplacementGradientCMatrix(HashMap<String, Double> matValues) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Get the T matrix which relates the stress with the displacement gradient.
   * 
   * @param matValues A HashMap containing the material properties values.
   * @return The T matrix.
   */
  public IMatrix getDisplacementGradientTStressMatrix(HashMap<String, Double> matValues) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Get the T matrix which relates the strain with the displacement gradient.
   * 
   * @return The T matrix.
   */
  public IMatrix getDisplacementGradientTStrainMatrix() {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Get the X matrix which relates the displacements with the displacement
   * gradient.
   * 
   * @param x A array with the Cartesian coordinates.
   * @return The X matrix.
   */
  public IMatrix getDisplacementGradientXMatrix(double[] x) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Get the N matrix which relates the stress with the tractions. Used with the
   * displacement gradient.
   * 
   * @param n A IVector with the outward normal components.
   * @return The N matrix.
   */
  public IMatrix getDisplacementGradientNMatrix(IVector n) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Get the L rotation matrix. Used with the displacement gradient.
   * 
   * @param dl A matrix containing local derivatives of shape functions.
   * @param cN A matrix containing the nodal coordinates in Cartesian system.
   * @param n A IVector with the outward normal components.
   * @return The L matrix.
   */
  public IMatrix getLocalSystemRotationLMatrix(IMatrix dl, IMatrix cN, IVector n) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  // ----------------------------------------------- //
  // ----------------------------------------------- //
  // ----------------------------------------------- //

  /**
   * Reduce the given tensor to the vector format.
   * 
   * @param e The tensor to be reduced.
   * @return A vector.
   */
  public IVector reduceToVector(Tensor e) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Get the mSymGrad matrix which represents the symmetric part of a gradient
   * vector v.
   * 
   * @param v An IVector: the gradient of an scalar function.
   * @return The mSymGrad matrix.
   */
  public IMatrix getSymmetricPartOfAGradientVectorAsMatrix(IVector v) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Get the mGrad matrix which represents a gradient vector v.
   * 
   * @param v An IVector: the gradient of an scalar function.
   * @return The mGrad matrix.
   */
  public IMatrix getGradientVectorAsMatrix(IVector v) {
    throw new UnsupportedOperationException("Operation not supported");
  }

}
