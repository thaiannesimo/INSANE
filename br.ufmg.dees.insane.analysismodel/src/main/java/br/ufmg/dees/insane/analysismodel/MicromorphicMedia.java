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
 * @since 02/03/2019, last modified January 2025
 */
public abstract class MicromorphicMedia extends GeneralizedContinuum {

  private static final long serialVersionUID = 1L;
  
  @Override
  public int getNumberOfDof(int n) {
    return this.getNumberOfMacroDof(n) + this.getNumberOfMicroDof(n);
  }
  
  /**
   * Returns the number of macromotion's degrees of freedom.
   * 
   * @param n The number of nodes of macromotion's discretization.
   * 
   * @return The number of macromotion's degrees of freedom.
   */
  public abstract int getNumberOfMacroDof(int n);
  
  /**
   * Returns the number of micromotion's degrees of freedom.
   * 
   * @param n The number of nodes of micromotion's discretization.
   * 
   * @return The number of micromotion's degrees of freedom.
   */
  public abstract int getNumberOfMicroDof(int n);
  
  /**
   * Gets the total number of macro degrees of freedom (initial and enriched by GFEM) 
   */
  public abstract int getNumberOfMacroDof(int n, int dof);
  
  /**
   * Gets the total number of micro degrees of freedom (initial and enriched by GFEM) 
   */
  public abstract int getNumberOfMicroDof(int n, int dof);
  
  @Override // Energetically active.
  public int getNumberOfInternalVariables() {
    return this.getNumberOfRelativeDeformationComponents() + this.getNumberOfMicrodeformationComponents() + this.getNumberOfMicrodeformationGradientComponents();
  }
  
  /**
   * Returns the number of relative deformation components according to the analysis model.
   * 
   * @return The number of relative deformation components according to the analysis model.
   */
  public abstract int getNumberOfRelativeDeformationComponents();
  
  /**
   * Returns the number of microdeformation components according to the analysis model.
   * 
   * @return The number of microdeformation components according to the analysis model.
   */  
  public abstract int getNumberOfMicrodeformationComponents();
  
  /**
   * Returns the number of microdeformation gradient components according to the analysis model.
   * 
   * @return The number of microdeformation gradient components according to the analysis model.
   */  
  public abstract int getNumberOfMicrodeformationGradientComponents();
  
  /**
   * Mounts the relative deformation tensor accordingly to the analysis model.
   * 
   * @param v = [epsilon, e, gamma] or [epsilon, phi, gamma] A vector with all internal variable according to the analysis model.
   * 
   * @return The relative deformation tensor accordingly to the analysis model.
   */
  public abstract Tensor getRelativeDeformationTensor(IVector v);
  
  /**
   * Mounts the relative deformation matrix accordingly to the analysis model.
   * 
   * @param v = [epsilon, e, gamma] or [epsilon, phi, gamma] A vector with all internal variable according to the analysis model.
   * 
   * @return The relative deformation matrix accordingly to the analysis model.
   * 
   * @author Pamela Reges (January, 2025)
   */
  public abstract IMatrix getRelativeDeformationMatrix(IVector v);
  
  /**
   * Mounts the microdeformation tensor accordingly to the analysis model.
   * Note: Also applicable to microdisplacement gradient tensor (phi_ij).
   * 
   * @param v = [epsilon, e, gamma] or [epsilon, phi, gamma] A vector with all internal variables according to the analysis model.
   * 
   * @return The microdeformation tensor accordingly to the analysis model.
   */
  public abstract Tensor getMicrodeformationTensor(IVector v);
  
  /**
   * Mounts the microdeformation gradient tensor accordingly to the analysis model.
   * 
   * @param v = [epsilon, e, gamma] or [epsilon, phi, gamma] A vector with all internal variables according to the analysis model.
   * 
   * @return The microdeformation gradient tensor accordingly to the analysis model.
   */
  public abstract Tensor getMicrodeformationGradientTensor(IVector v);
  
  @Override
  public int getNumberOfDualInternalVariables() {
    return this.getNumberOfStressComponents() + this.getNumberOfMicrostressAverageComponents() + this.getNumberOfStressMomentComponents();
  }
  
  /**
   * Returns the number of stress components according to the analysis model.
   * 
   * @return The number of stress components according to the analysis model.
   */   
  public abstract int getNumberOfStressComponents();
  
  /**
   * Returns the number of microstress average components according to the analysis model.
   * 
   * @return The number of microstress average components according to the analysis model.
   */   
  public abstract int getNumberOfMicrostressAverageComponents();
  
  /**
   * Returns the number of stress moment components according to the analysis model.
   * 
   * @return The number of stress moment components according to the analysis model.
   */    
  public abstract int getNumberOfStressMomentComponents();
  
  /**
   * Reduces the tensors "t", "s" and "m" to a vector containing dual internal variables, only with the energetically active variables.
   * 
   * @param t The tensor containing stress components of the point.
   * @param s The tensor containing microstress average components of the point.
   * @param m The tensor containing stress moment components of the point.
   * 
   * @return The vector containing dual internal variables, only with the energetically active variables.
   */ 
  public abstract IVector getDualInternalVariablesVector(Tensor t, Tensor s, Tensor m);
   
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
  
  @Override // Considering the same discretization for macro and micromotion
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    int nNos = d.getNumCol();
    int nDofByNode = this.getNumberOfDof(1);
    int nMacroDofByNode = this.getNumberOfMacroDof(1);
    int nMicroDofByNode = this.getNumberOfMicroDof(1);
    
    int nInternalVariables = this.getNumberOfInternalVariables();
    int nRelativeDeformationComponents = this.getNumberOfRelativeDeformationComponents();
    int nMicrodeformationComponents = this.getNumberOfMicrodeformationComponents();
    int nMicrodeformationGradientComponents = this.getNumberOfMicrodeformationGradientComponents();
    
    IMatrix b = new IMatrix(nInternalVariables, (nDofByNode * nNos));
        
    IMatrix matrixBu = this.getMacromotionInternalVariablesOperator(d, c);
    IMatrix matrixNtbar = this.getTransposedMicromotionStateVariablesOperator(n);
    IMatrix matrixNsbar = this.getSymmetricMicromotionStateVariablesOperator(n);
    IMatrix matrixBphi = this.getMicromotionInternalVariablesOperator(d, c);
     
    IMatrix matrixBuByNode = new IMatrix(nRelativeDeformationComponents, nMacroDofByNode);
    IMatrix matrixNtbarByNode = new IMatrix(nRelativeDeformationComponents, nMicroDofByNode);
    IMatrix matrixNsbarByNode = new IMatrix(nMicrodeformationComponents, nMicroDofByNode);
    IMatrix matrixBphiByNode = new IMatrix(nMicrodeformationGradientComponents, nMicroDofByNode);
    
    for (int i = 0; i < nNos; i++) {
      matrixBu.copySubMatrix(0, i * nMacroDofByNode, nRelativeDeformationComponents, nMacroDofByNode, 0, 0, matrixBuByNode);
      matrixNtbar.copySubMatrix(0, i * nMicroDofByNode, nRelativeDeformationComponents, nMicroDofByNode, 0, 0, matrixNtbarByNode);
      matrixNsbar.copySubMatrix(0, i * nMicroDofByNode, nMicrodeformationComponents, nMicroDofByNode, 0, 0, matrixNsbarByNode);
      matrixBphi.copySubMatrix(0, i * nMicroDofByNode, nMicrodeformationGradientComponents, nMicroDofByNode, 0, 0, matrixBphiByNode);
      
      matrixNtbarByNode.negate();
      
      b.set(matrixBuByNode, 0, i * nDofByNode);
      b.set(matrixNtbarByNode, 0, nMacroDofByNode + i * nDofByNode);
      b.set(matrixNsbarByNode, nRelativeDeformationComponents, nMacroDofByNode + i * nDofByNode);
      b.set(matrixBphiByNode, (nRelativeDeformationComponents + nMicrodeformationComponents), nMacroDofByNode + i * nDofByNode);
    }
    
    return b;
  }
  
  /**
   * Returns the gradient displacement Operator matrix related to analysis model type (matrix Bu).
   * @param d The matrix containing local derivates of shape functions.
   * @param d2 The matrix containing local second derivates of shape functions.
   * @param n The vector containing shape functions in natural coordinates.
   * @param c The matrix containing nodal coordinates in cartesian system.
   * @return The matrix representing the transformation between internal
   *         variable and state variable (usually indicated as B)
   * @author Pamela Reges (January, 2025)
   */
  public IMatrix getGradientDisplacementOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    int nNos = d.getNumCol();
    int nDofByNode = this.getNumberOfDof(1);
    int nMacroDofByNode = this.getNumberOfMacroDof(1);
    
    int nInternalVariables = this.getNumberOfInternalVariables();
    int nRelativeDeformationComponents = this.getNumberOfRelativeDeformationComponents();
    
    IMatrix b = new IMatrix(nInternalVariables, (nDofByNode * nNos));
        
    IMatrix matrixBu = this.getMacromotionInternalVariablesOperator(d, c);
     
    IMatrix matrixBuByNode = new IMatrix(nRelativeDeformationComponents, nMacroDofByNode);
    
    for (int i = 0; i < nNos; i++) {
      matrixBu.copySubMatrix(0, i * nMacroDofByNode, nRelativeDeformationComponents, nMacroDofByNode, 0, 0, matrixBuByNode);
      
      b.set(matrixBuByNode, 0, i * nDofByNode);

    }    
    return b;
  }
  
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
  
  @Override
  public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
    IMatrix transf = new IMatrix(cN.getNumRow() * this.getNumberOfDof(1), cN.getNumRow() * this.getNumberOfDof(1));
    transf.setIdentity();
    return transf;
  }
  
  /**
   * Returns the constitutive modulus A_klmn.
   * 
   * @param lambda Elastic parameter of a micromorphic linear elastic isotropic solid
   * @param mu Elastic parameter of a micromorphic linear elastic isotropic solid
   * @param kappa Elastic parameter of a micromorphic linear elastic isotropic solid
   * 
   * @return The constitutive modulus A_klmn.
   */
  public Tensor getAklmnTensor(double lambda, double mu, double kappa) {
    
    Tensor tensorAklmn = new Tensor(4, 3);
    
    double value = 0.0;
    
    for (int k = 1; k <= 3; k++) {
      
      for (int l = 1; l <= 3; l++) {
        
        for (int m = 1; m <= 3; m++) {
          
          for (int n = 1; n <= 3; n++) {
            
            value = lambda * Tensor.kroneckerDelta(k, l) * Tensor.kroneckerDelta(m, n) + (mu + kappa) * Tensor.kroneckerDelta(k, m) * Tensor.kroneckerDelta(l, n) + mu * Tensor.kroneckerDelta(k, n) * Tensor.kroneckerDelta(l, m);
            
            tensorAklmn.setValue(k, l, m, n, value);
            
          }
        
        }
      
      }
      
    }
        
    return tensorAklmn;
  }
  
  /**
   * Returns the constitutive modulus A_klmn in the matrix format.
   * 
   * @param lambda Elastic parameter of a micromorphic linear elastic isotropic solid
   * @param mu Elastic parameter of a micromorphic linear elastic isotropic solid
   * @param kappa Elastic parameter of a micromorphic linear elastic isotropic solid
   * 
   * @return The constitutive modulus A_klmn in the matrix format.
   */
  public IMatrix getAklmnMatrixFormat(double lambda, double mu, double kappa) {
    
    Tensor tensorAklmn = this.getAklmnTensor(lambda, mu, kappa);
    
    IMatrix matrixAklmn = new IMatrix(9, 9);
    
    int row = 0;
    int column = 0;
    for (int k = 1; k <= 3; k++) {
      
      for (int l = 1; l <= 3; l++) {
        
        for (int m = 1; m <= 3; m++) {
          
          for (int n = 1; n <= 3; n++) {
            
            // Set row
            if (k == 1 && l == 1) {
              
              row = 0;
              
            } else if (k == 2 && l == 2) {
              
              row = 1;
              
            } else if (k == 3 && l == 3) {
              
              row = 2;
              
            } else if (k == 2 && l == 3) {
              
              row = 3;
              
            } else if (k == 3 && l == 2) {
              
              row = 4;
              
            } else if (k == 3 && l == 1) {
              
              row = 5;
              
            } else if (k == 1 && l == 3) {
              
              row = 6;
              
            } else if (k == 1 && l == 2) {
              
              row = 7;
              
            } else if (k == 2 && l == 1) {
              
              row = 8;
              
            }
            
            // Set column
            if (m == 1 && n == 1) {
              
              column = 0;
              
            } else if (m == 2 && n == 2) {
              
              column = 1;
              
            } else if (m == 3 && n == 3) {
              
              column = 2;
              
            } else if (m == 2 && n == 3) {
              
              column = 3;
              
            } else if (m == 3 && n == 2) {
              
              column = 4;
              
            } else if (m == 3 && n == 1) {
              
              column = 5;
              
            } else if (m == 1 && n == 3) {
              
              column = 6;
              
            } else if (m == 1 && n == 2) {
              
              column = 7;
              
            } else if (m == 2 && n == 1) {
              
              column = 8;
              
            }
            
            // Set value
            matrixAklmn.setElement(row, column, tensorAklmn.getValue(k, l, m, n));
           
          }
        
        }
      
      }
      
    }
    
    return matrixAklmn;
  }
  
  /**
   * Returns the constitutive modulus E_klmn.
   * 
   * @param lambda Elastic parameter of a micromorphic linear elastic isotropic solid
   * @param mu Elastic parameter of a micromorphic linear elastic isotropic solid
   * @param nu Elastic parameter of a micromorphic linear elastic isotropic solid
   * @param sigma Elastic parameter of a micromorphic linear elastic isotropic solid
   * 
   * @return The constitutive modulus E_klmn.
   */ 
  public Tensor getEklmnTensor(double lambda, double mu, double nu, double sigma) {
    
    Tensor tensorEklmn = new Tensor(4, 3);
    
    double value = 0.0;
    
    for (int k = 1; k <= 3; k++) {
      
      for (int l = 1; l <= 3; l++) {
        
        for (int m = 1; m <= 3; m++) {
          
          for (int n = 1; n <= 3; n++) {
            
            value = (lambda + nu) * Tensor.kroneckerDelta(k, l) * Tensor.kroneckerDelta(m, n) + (mu + sigma) * (Tensor.kroneckerDelta(k, m) * Tensor.kroneckerDelta(l, n) + Tensor.kroneckerDelta(k, n) * Tensor.kroneckerDelta(l, m));
            
            tensorEklmn.setValue(k, l, m, n, value);
            
          }
        
        }
      
      }
      
    }    
    
    return tensorEklmn;
  }
  
  /**
   * Returns the constitutive modulus E_klmn in the matrix format.
   * 
   * @param lambda Elastic parameter of a micromorphic linear elastic isotropic solid
   * @param mu Elastic parameter of a micromorphic linear elastic isotropic solid
   * @param nu Elastic parameter of a micromorphic linear elastic isotropic solid
   * @param sigma Elastic parameter of a micromorphic linear elastic isotropic solid
   * 
   * @return The constitutive modulus E_klmn in the matrix format.
   */ 
  public IMatrix getEklmnMatrixFormat(double lambda, double mu, double nu, double sigma) {
    
    Tensor tensorEklmn = this.getEklmnTensor(lambda, mu, nu, sigma);
    
    IMatrix matrixEklmn = new IMatrix(9, 9);
    
    int row = 0;
    int column = 0;
    for (int k = 1; k <= 3; k++) {
      
      for (int l = 1; l <= 3; l++) {
        
        for (int m = 1; m <= 3; m++) {
          
          for (int n = 1; n <= 3; n++) {
            
            // Set row
            if (k == 1 && l == 1) {
              
              row = 0;
              
            } else if (k == 2 && l == 2) {
              
              row = 1;
              
            } else if (k == 3 && l == 3) {
              
              row = 2;
              
            } else if (k == 2 && l == 3) {
              
              row = 3;
              
            } else if (k == 3 && l == 2) {
              
              row = 4;
              
            } else if (k == 3 && l == 1) {
              
              row = 5;
              
            } else if (k == 1 && l == 3) {
              
              row = 6;
              
            } else if (k == 1 && l == 2) {
              
              row = 7;
              
            } else if (k == 2 && l == 1) {
              
              row = 8;
              
            }
            
            // Set column
            if (m == 1 && n == 1) {
              
              column = 0;
              
            } else if (m == 2 && n == 2) {
              
              column = 1;
              
            } else if (m == 3 && n == 3) {
              
              column = 2;
              
            } else if (m == 2 && n == 3) {
              
              column = 3;
              
            } else if (m == 3 && n == 2) {
              
              column = 4;
              
            } else if (m == 3 && n == 1) {
              
              column = 5;
              
            } else if (m == 1 && n == 3) {
              
              column = 6;
              
            } else if (m == 1 && n == 2) {
              
              column = 7;
              
            } else if (m == 2 && n == 1) {
              
              column = 8;
              
            }
            
            // Set value
            matrixEklmn.setElement(row, column, tensorEklmn.getValue(k, l, m, n));
           
          }
        
        }
      
      }
      
    }
    
    return matrixEklmn;
  }
  
  /**
   * Returns the constitutive modulus B_klmn.
   * 
   * @param lambda Elastic parameter of a micromorphic linear elastic isotropic solid
   * @param mu Elastic parameter of a micromorphic linear elastic isotropic solid
   * @param nu Elastic parameter of a micromorphic linear elastic isotropic solid
   * @param sigma Elastic parameter of a micromorphic linear elastic isotropic solid
   * @param tau Elastic parameter of a micromorphic linear elastic isotropic solid
   * @param eta Elastic parameter of a micromorphic linear elastic isotropic solid
   * 
   * @return The constitutive modulus B_klmn.
   */  
  public Tensor getBklmnTensor(double lambda, double mu, double nu, double sigma, double tau, double eta) {
    
    Tensor tensorBklmn = new Tensor(4, 3);
    
    double value = 0.0;
    
    for (int k = 1; k <= 3; k++) {
      
      for (int l = 1; l <= 3; l++) {
        
        for (int m = 1; m <= 3; m++) {
          
          for (int n = 1; n <= 3; n++) {
            
            value = (lambda + 2 * nu + tau) * Tensor.kroneckerDelta(k, l) * Tensor.kroneckerDelta(m, n) + (mu + 2 * sigma + eta) * (Tensor.kroneckerDelta(k, m) * Tensor.kroneckerDelta(l, n) + Tensor.kroneckerDelta(k, n) * Tensor.kroneckerDelta(l, m));
            
            tensorBklmn.setValue(k, l, m, n, value);
            
          }
        
        }
      
      }
      
    }
    
    return tensorBklmn;
  }
  
  /**
   * Returns the constitutive modulus B_klmn in the matrix format.
   * 
   * @param lambda Elastic parameter of a micromorphic linear elastic isotropic solid
   * @param mu Elastic parameter of a micromorphic linear elastic isotropic solid
   * @param nu Elastic parameter of a micromorphic linear elastic isotropic solid
   * @param sigma Elastic parameter of a micromorphic linear elastic isotropic solid
   * @param tau Elastic parameter of a micromorphic linear elastic isotropic solid
   * @param eta Elastic parameter of a micromorphic linear elastic isotropic solid
   * 
   * @return The constitutive modulus B_klmn in the matrix format.
   */ 
  public IMatrix getBklmnMatrixFormat(double lambda, double mu, double nu, double sigma, double tau, double eta) {
    
    Tensor tensorBklmn = this.getBklmnTensor(lambda, mu, nu, sigma, tau, eta);
    
    IMatrix matrixBklmn = new IMatrix(9, 9);
    
    int row = 0;
    int column = 0;
    for (int k = 1; k <= 3; k++) {
      
      for (int l = 1; l <= 3; l++) {
        
        for (int m = 1; m <= 3; m++) {
          
          for (int n = 1; n <= 3; n++) {
            
            // Set row
            if (k == 1 && l == 1) {
              
              row = 0;
              
            } else if (k == 2 && l == 2) {
              
              row = 1;
              
            } else if (k == 3 && l == 3) {
              
              row = 2;
              
            } else if (k == 2 && l == 3) {
              
              row = 3;
              
            } else if (k == 3 && l == 2) {
              
              row = 4;
              
            } else if (k == 3 && l == 1) {
              
              row = 5;
              
            } else if (k == 1 && l == 3) {
              
              row = 6;
              
            } else if (k == 1 && l == 2) {
              
              row = 7;
              
            } else if (k == 2 && l == 1) {
              
              row = 8;
              
            }
            
            // Set column
            if (m == 1 && n == 1) {
              
              column = 0;
              
            } else if (m == 2 && n == 2) {
              
              column = 1;
              
            } else if (m == 3 && n == 3) {
              
              column = 2;
              
            } else if (m == 2 && n == 3) {
              
              column = 3;
              
            } else if (m == 3 && n == 2) {
              
              column = 4;
              
            } else if (m == 3 && n == 1) {
              
              column = 5;
              
            } else if (m == 1 && n == 3) {
              
              column = 6;
              
            } else if (m == 1 && n == 2) {
              
              column = 7;
              
            } else if (m == 2 && n == 1) {
              
              column = 8;
              
            }
            
            // Set value
            matrixBklmn.setElement(row, column, tensorBklmn.getValue(k, l, m, n));
           
          }
        
        }
      
      }
      
    }
    
    return matrixBklmn;
  }
  
  /**
   * Returns the constitutive modulus C_klmnpq.
   * 
   * @param tau1 Elastic parameter of a micromorphic linear elastic isotropic solid
   * @param tau2 Elastic parameter of a micromorphic linear elastic isotropic solid
   * @param tau3 Elastic parameter of a micromorphic linear elastic isotropic solid
   * @param tau4 Elastic parameter of a micromorphic linear elastic isotropic solid
   * @param tau5 Elastic parameter of a micromorphic linear elastic isotropic solid
   * @param tau6 Elastic parameter of a micromorphic linear elastic isotropic solid
   * @param tau7 Elastic parameter of a micromorphic linear elastic isotropic solid
   * @param tau8 Elastic parameter of a micromorphic linear elastic isotropic solid
   * @param tau9 Elastic parameter of a micromorphic linear elastic isotropic solid
   * @param tau10 Elastic parameter of a micromorphic linear elastic isotropic solid
   * @param tau11 Elastic parameter of a micromorphic linear elastic isotropic solid
   * 
   * @return The constitutive modulus C_klmnpq.
   */ 
  public Tensor getCklmnpqTensor(double tau1, double tau2, double tau3, double tau4, double tau5, double tau6, double tau7, double tau8, double tau9, double tau10, double tau11) {
    
    Tensor tensorCklmnpq = new Tensor(6, 3);
    
    double value = 0.0;
    
    for (int k = 1; k <= 3; k++) {
      
      for (int l = 1; l <= 3; l++) {
        
        for (int m = 1; m <= 3; m++) {
          
          for (int n = 1; n <= 3; n++) {
            
            for (int p = 1; p <= 3; p++) {
              
              for (int q = 1; q <= 3; q++) {
                
                value = tau1 * (Tensor.kroneckerDelta(k, l) * Tensor.kroneckerDelta(m, n) * Tensor.kroneckerDelta(p, q) + Tensor.kroneckerDelta(k, q) * Tensor.kroneckerDelta(l, m) * Tensor.kroneckerDelta(n, p)) + tau2 * (Tensor.kroneckerDelta(k, l) * Tensor.kroneckerDelta(m, p) * Tensor.kroneckerDelta(n, q) + Tensor.kroneckerDelta(k, m) * Tensor.kroneckerDelta(l, q) * Tensor.kroneckerDelta(n, p)) 
                
                      + tau3 * Tensor.kroneckerDelta(k, l) * Tensor.kroneckerDelta(m, q) * Tensor.kroneckerDelta(n, p) + tau4 * Tensor.kroneckerDelta(k, n) * Tensor.kroneckerDelta(l, m) * Tensor.kroneckerDelta(p, q) + tau5 * (Tensor.kroneckerDelta(k, m) * Tensor.kroneckerDelta(l, n) * Tensor.kroneckerDelta(p, q) + Tensor.kroneckerDelta(k, p) * Tensor.kroneckerDelta(l, m) * Tensor.kroneckerDelta(n, q))
                      
                      + tau6 * Tensor.kroneckerDelta(k, m) * Tensor.kroneckerDelta(l, p) * Tensor.kroneckerDelta(n, q) + tau7 * Tensor.kroneckerDelta(k, n) * Tensor.kroneckerDelta(l, p) * Tensor.kroneckerDelta(m, q) + tau8 * (Tensor.kroneckerDelta(k, p) * Tensor.kroneckerDelta(l, q) * Tensor.kroneckerDelta(m, n) + Tensor.kroneckerDelta(k, q) * Tensor.kroneckerDelta(l, n) * Tensor.kroneckerDelta(m, p))
                      
                      + tau9 * Tensor.kroneckerDelta(k, n) * Tensor.kroneckerDelta(l, q) * Tensor.kroneckerDelta(m, p) + tau10 * Tensor.kroneckerDelta(k, p) * Tensor.kroneckerDelta(l, n) * Tensor.kroneckerDelta(m, q) + tau11 * Tensor.kroneckerDelta(k, q) * Tensor.kroneckerDelta(l, p) * Tensor.kroneckerDelta(m, n);
                                     
                tensorCklmnpq.setValue(k, l, m, n, p, q, value);
                
              }
              
            }
            
          }
        
        }
      
      }
      
    }
    
    return tensorCklmnpq;
  }
  
  /**
   * Returns the constitutive modulus C_klmnpq in the matrix format.
   * 
   * @param tau1 Elastic parameter of a micromorphic linear elastic isotropic solid
   * @param tau2 Elastic parameter of a micromorphic linear elastic isotropic solid
   * @param tau3 Elastic parameter of a micromorphic linear elastic isotropic solid
   * @param tau4 Elastic parameter of a micromorphic linear elastic isotropic solid
   * @param tau5 Elastic parameter of a micromorphic linear elastic isotropic solid
   * @param tau6 Elastic parameter of a micromorphic linear elastic isotropic solid
   * @param tau7 Elastic parameter of a micromorphic linear elastic isotropic solid
   * @param tau8 Elastic parameter of a micromorphic linear elastic isotropic solid
   * @param tau9 Elastic parameter of a micromorphic linear elastic isotropic solid
   * @param tau10 Elastic parameter of a micromorphic linear elastic isotropic solid
   * @param tau11 Elastic parameter of a micromorphic linear elastic isotropic solid
   * 
   * @return The constitutive modulus C_klmnpq in the matrix format.
   */ 
  public IMatrix getCklmnpqMatrixFormat(double tau1, double tau2, double tau3, double tau4, double tau5, double tau6, double tau7, double tau8, double tau9, double tau10, double tau11) {
    
    Tensor tensorCklmnpq = this.getCklmnpqTensor(tau1, tau2, tau3, tau4, tau5, tau6, tau7, tau8, tau9, tau10, tau11);
    
    IMatrix matrixCklmnpq = new IMatrix(27, 27);
    
    int row = 0;
    int column = 0;
    for (int k = 1; k <= 3; k++) {
      
      for (int l = 1; l <= 3; l++) {
        
        for (int m = 1; m <= 3; m++) {
          
          for (int n = 1; n <= 3; n++) {
            
            for (int p = 1; p <= 3; p++) {
              
              for (int q = 1; q <= 3; q++) {
                
                // Set row
                if (k == 1 && l == 1 && m == 1) {
                  
                  row = 0;
                  
                } else if (k == 1 && l == 2 && m == 2) {
                  
                  row = 1;
                  
                } else if (k == 2 && l == 1 && m == 2) {
                  
                  row = 2;
                  
                } else if (k == 2 && l == 2 && m == 1) {
                  
                  row = 3;
                  
                } else if (k == 1 && l == 3 && m == 3) {
                  
                  row = 4;
                  
                } else if (k == 3 && l == 1 && m == 3) {
                  
                  row = 5;
                  
                } else if (k == 3 && l == 3 && m == 1) {
                  
                  row = 6;
                  
                } else if (k == 2 && l == 2 && m == 2) {
                  
                  row = 7;
                  
                } else if (k == 2 && l == 1 && m == 1) {
                  
                  row = 8;
                  
                } else if (k == 1 && l == 2 && m == 1) {
                  
                  row = 9;
                  
                } else if (k == 1 && l == 1 && m == 2) {
                  
                  row = 10;
                  
                } else if (k == 2 && l == 3 && m == 3) {
                  
                  row = 11;
                  
                } else if (k == 3 && l == 2 && m == 3) {
                  
                  row = 12;
                  
                } else if (k == 3 && l == 3 && m == 2) {
                  
                  row = 13;
                  
                } else if (k == 3 && l == 3 && m == 3) {
                  
                  row = 14;
                  
                } else if (k == 3 && l == 1 && m == 1) {
                  
                  row = 15;
                  
                } else if (k == 1 && l == 3 && m == 1) {
                  
                  row = 16;
                  
                } else if (k == 1 && l == 1 && m == 3) {
                  
                  row = 17;
                  
                } else if (k == 3 && l == 2 && m == 2) {
                  
                  row = 18;
                  
                } else if (k == 2 && l == 3 && m == 2) {
                  
                  row = 19;
                  
                } else if (k == 2 && l == 2 && m == 3) {
                  
                  row = 20;
                  
                } else if (k == 1 && l == 2 && m == 3) {
                  
                  row = 21;
                  
                } else if (k == 1 && l == 3 && m == 2) {
                  
                  row = 22;
                  
                } else if (k == 2 && l == 3 && m == 1) {
                  
                  row = 23;
                  
                } else if (k == 2 && l == 1 && m == 3) {
                  
                  row = 24;
                  
                } else if (k == 3 && l == 1 && m == 2) {
                  
                  row = 25;
                  
                } else if (k == 3 && l == 2 && m == 1) {
                  
                  row = 26;
                  
                }
                
                // Set column
                if (n == 1 && p == 1 && q == 1) {
                  
                  column = 0;
                  
                } else if (n == 2 && p == 2 && q == 1) {
                  
                  column = 1;
                  
                } else if (n == 1 && p == 2 && q == 2) {
                  
                  column = 2;
                  
                } else if (n == 2 && p == 1 && q == 2) {
                  
                  column = 3;
                  
                } else if (n == 3 && p == 3 && q == 1) {
                  
                  column = 4;
                  
                } else if (n == 1 && p == 3 && q == 3) {
                  
                  column = 5;
                  
                } else if (n == 3 && p == 1 && q == 3) {
                  
                  column = 6;
                  
                } else if (n == 2 && p == 2 && q == 2) {
                  
                  column = 7;
                  
                } else if (n == 1 && p == 1 && q == 2) {
                  
                  column = 8;
                  
                } else if (n == 2 && p == 1 && q == 1) {
                  
                  column = 9;
                  
                } else if (n == 1 && p == 2 && q == 1) {
                  
                  column = 10;
                  
                } else if (n == 3 && p == 3 && q == 2) {
                  
                  column = 11;
                  
                } else if (n == 2 && p == 3 && q == 3) {
                  
                  column = 12;
                  
                } else if (n == 3 && p == 2 && q == 3) {
                  
                  column = 13;
                  
                } else if (n == 3 && p == 3 && q == 3) {
                  
                  column = 14;
                  
                } else if (n == 1 && p == 1 && q == 3) {
                  
                  column = 15;
                  
                } else if (n == 3 && p == 1 && q == 1) {
                  
                  column = 16;
                  
                } else if (n == 1 && p == 3 && q == 1) {
                  
                  column = 17;
                  
                } else if (n == 2 && p == 2 && q == 3) {
                  
                  column = 18;
                  
                } else if (n == 3 && p == 2 && q == 2) {
                  
                  column = 19;
                  
                } else if (n == 2 && p == 3 && q == 2) {
                  
                  column = 20;
                  
                } else if (n == 2 && p == 3 && q == 1) {
                  
                  column = 21;
                  
                } else if (n == 3 && p == 2 && q == 1) {
                  
                  column = 22;
                  
                } else if (n == 3 && p == 1 && q == 2) {
                  
                  column = 23;
                  
                } else if (n == 1 && p == 3 && q == 2) {
                  
                  column = 24;
                  
                } else if (n == 1 && p == 2 && q == 3) {
                  
                  column = 25;
                  
                } else if (n == 2 && p == 1 && q == 3) {
                  
                  column = 26;
                  
                }
                
                // Set value
                matrixCklmnpq.setElement(row, column, tensorCklmnpq.getValue(l, m, k, n, p, q));
                
              }
              
            }
            
          }
        
        }
      
      }
      
    }
    
    return matrixCklmnpq;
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