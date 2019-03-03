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

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

/**
 * A class representing an analysis model for a micromorphic continuum.
 * @author Leandro Lopes
 * @since 02/03/2019, last modified March 2019
 */
public abstract class MicromorphicMedia extends GeneralizedContinuum {

  private static final long serialVersionUID = 1L;
   
  /**
   * Mounts the macromotion's state variable operator matrix accordingly to the analysis model.
   * 
   * @param n The vector containing macromotion's shape functions in natural coordinates.
   * 
   * @return The macromotion's state variable operator matrix accordingly to the analysis model.
   */
  public abstract IMatrix getMacromotionStateVariablesOperator(IVector n);
  
  /**
   * Mounts the micromotion's state variable operator matrix accordingly to the analysis model.
   * 
   * @param n The vector containing micromotion's shape functions in natural coordinates.
   * 
   * @return The micromotion's state variable operator matrix accordingly to the analysis model.
   */
  public abstract IMatrix getMicromotionStateVariablesOperator(IVector n);
  
  /**
   * Mounts the "transposed" micromotion's state variable operator matrix accordingly to the analysis model.
   * 
   * @param n The vector containing micromotion's shape functions in natural coordinates.
   * 
   * @return The "transposed" micromotion's state variable operator matrix accordingly to the analysis model.
   */
  public abstract IMatrix getTransposedMicromotionStateVariablesOperator(IVector n);
  
  /**
   * Mounts the "symmetric" micromotion's state variable operator matrix accordingly to the analysis model.
   * 
   * @param n The vector containing micromotion's shape functions in natural coordinates.
   * 
   * @return The "symmetric" micromotion's state variable operator matrix accordingly to the analysis model.
   */
  public abstract IMatrix getSymmetricMicromotionStateVariablesOperator(IVector n);
  
  /**
   * Returns the macromotion's internal variable operator matrix related to the analysis model.
   * 
   * @param dL The matrix containing local derivates of macromotion's shape functions.
   * @param cN The matrix containing macromotion's nodal coordinates in cartesian system.
   * 
   * @return The matrix representing the transformation between somes internal variable and macromotion's state variable (B_u)
   */
  public abstract IMatrix getMacromotionInternalVariablesOperator(IMatrix dL, IMatrix cN);
  
  /**
   * Returns the micromotion's internal variable operator matrix related to the analysis model.
   * 
   * @param dL The matrix containing local derivates of micromotion's shape functions.
   * @param cN The matrix containing micromotion's nodal coordinates in cartesian system.
   * 
   * @return The matrix representing the transformation between somes internal variable and micromotion's state variable (B_phi)
   */
  public abstract IMatrix getMicromotionInternalVariablesOperator(IMatrix dL, IMatrix cN);
  
  /**
   * Mounts the micromorphic constitutive modulus accordingly to the analysis model.
   * 
   * @param tensorAklmn The constitutive modulus A_klmn of a micromorphic linear elastic isotropic material
   * @param tensorEklmn The constitutive modulus E_klmn of a micromorphic linear elastic isotropic material
   * @param tensorBklmn The constitutive modulus B_klmn of a micromorphic linear elastic isotropic material
   * @param tensorCklmnpq The constitutive modulus C_klmnpq of a micromorphic linear elastic isotropic material
   * 
   * @return The micromorphic constitutive modulus accordingly to the analysis model.
   */
  public abstract IMatrix[] getDualInternalVariablesOperators(Tensor tensorAklmn, Tensor tensorEklmn, Tensor tensorBklmn, Tensor tensorCklmnpq);
  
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
  public IMatrix getStateVariablesOperator(IMatrix d, IVector n, IMatrix c) {
    // TODO Auto-generated method stub
    return null;
  }
  
  @Override
  public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
    // TODO Auto-generated method stub
    return null;
  }
  
  @Override
  public IMatrix getGeneralizedStressTransformationMatrix(IMatrix rotationVectors) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getGeneralizedStressTransformationMatrix(IMatrix rotationVectors, int n) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getGeneralizedStrainTransformationMatrix(IMatrix rotationVectors) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getGeneralizedStrainTransformationMatrix(IMatrix rotationVectors, int n) {
    // TODO Auto-generated method stub
    return null;
  }

}