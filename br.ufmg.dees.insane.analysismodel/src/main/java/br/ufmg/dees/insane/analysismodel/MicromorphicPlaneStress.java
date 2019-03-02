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
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.io.Serializable;

/**
 * A class representing MicromorphicPlaneStress.
 * @author Leandro Lopes
 * @since 28/02/2019, last modified February 2019
 */
public class MicromorphicPlaneStress extends PlaneStress implements Serializable {

  private static final long serialVersionUID = 1L;
  
  /**
   * Constructs a micromorphic plane stress analysis model.
   */
  public MicromorphicPlaneStress() {
    super();
  }
  
  @Override
  public String getLabel() {
    return this.getClass().getSimpleName();
  }
  
  @Override
  public StringPointValues getDofLabels() {
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("d_u1");
    spv.addPointValue("d_u2");
    spv.addPointValue("d_phi11");
    spv.addPointValue("d_phi22");
    spv.addPointValue("d_phi12");
    spv.addPointValue("d_phi21");
    return spv;
  }
  
  @Override
  public int getNumberOfDof(int n) {
    return (2 + 4) * n;
  }
  
  @Override // Energetically active.
  public int getNumberOfInternalVariables() {
    return 4 + 4 + 8;
  }
  
  @Override
  public int getNumberOfDualInternalVariables() {
    return 4 + 4 + 8;
  }
  
  @Override
  public String[] getInternalVariablesLabels() {
    String[] dLabels = {"Epsilon_11", "Epsilon_22", "Epsilon_12", "Epsilon_21", "e_11", "e_22", "e_12", "e_21", "Gamma_111", "Gamma_221", "Gamma_122", "Gamma_212", "Gamma_222", "Gamma_112", "Gamma_211", "Gamma_121"};
    return dLabels;
  }

  @Override
  public String[] getDualInternalVariablesLabels() {
    String[] dLabels = {"t_11", "t_22", "t_12", "t_21", "s_11", "s_22", "s_12", "s_21", "m_111", "m_122", "m_212", "m_221", "m_222", "m_211", "m_121", "m_112"};
    return dLabels;
  }
  
  /**
   * Mounts the macromotion's state variable operator matrix accordingly to the plane stress case.
   * 
   * @param n The vector containing macromotion's shape functions in natural coordinates.
   * 
   * @return The macromotion's state variable operator matrix accordingly to the plane stress case.
   */
  public IMatrix getMacromotionStateVariablesOperator(IVector n) {
    IMatrix matrixN = new IMatrix(2, 2 * (n.getSize()));
    for (int i = 0; i < (n.getSize()); i++) {
      for (int j = 0; j < 2; j++) {
        matrixN.setElement(j, (2 * i) + j, n.getElement(i));
      }
    }
    return matrixN;
  }
  
  /**
   * Mounts the micromotion's state variable operator matrix accordingly to the plane stress case.
   * 
   * @param n The vector containing micromotion's shape functions in natural coordinates.
   * 
   * @return The micromotion's state variable operator matrix accordingly to the plane stress case.
   */
  public IMatrix getMicromotionStateVariablesOperator(IVector n) {
    IMatrix matrixNbar = new IMatrix(4, 4 * (n.getSize()));
    for (int i = 0; i < (n.getSize()); i++) {
      for (int j = 0; j < 4; j++) {
        matrixNbar.setElement(j, (4 * i) + j, n.getElement(i));
      }
    }
    return matrixNbar;
  }
    
  /**
   * Gets the rearrangement matrix accordingly to the plane stress case.
   * 
   * @return The rearrangement matrix accordingly to the plane stress case.
   */  
  public IMatrix getRearrangementMatrix() {
    IMatrix matrixM = new IMatrix(4, 4);
    matrixM.setElement(0, 0, 1.0);
    matrixM.setElement(1, 1, 1.0);
    matrixM.setElement(2, 3, 1.0);
    matrixM.setElement(3, 2, 1.0);
    return matrixM;
  }
  
  /**
   * Mounts the "transposed" micromotion's state variable operator matrix accordingly to the plane stress case.
   * 
   * @param n The vector containing micromotion's shape functions in natural coordinates.
   * 
   * @return The "transposed" micromotion's state variable operator matrix accordingly to the plane stress case.
   */
  public IMatrix getTransposedMicromotionStateVariablesOperator(IVector n) {
    IMatrix matrixM = this.getRearrangementMatrix();
    IMatrix matrixNbar = this.getMicromotionStateVariablesOperator(n);
    IMatrix matrixNtbar = matrixM.mul2(matrixNbar);
    return matrixNtbar;
  }
  
  /**
   * Mounts the "transposed" micromotion's state variable operator matrix accordingly to the plane stress case.
   * 
   * @param matrixNbar The micromotion's state variable operator matrix.
   * 
   * @return The "transposed" micromotion's state variable operator matrix accordingly to the plane stress case.
   */
  public IMatrix getTransposedMicromotionStateVariablesOperator(IMatrix matrixNbar) {
    IMatrix matrixM = this.getRearrangementMatrix();
    IMatrix matrixNtbar = matrixM.mul2(matrixNbar);
    return matrixNtbar;
  }
  
  /**
   * Mounts the "symmetric" micromotion's state variable operator matrix accordingly to the plane stress case.
   * 
   * @param n The vector containing micromotion's shape functions in natural coordinates.
   * 
   * @return The "symmetric" micromotion's state variable operator matrix accordingly to the plane stress case.
   */
  public IMatrix getSymmetricMicromotionStateVariablesOperator(IVector n) {
    IMatrix matrixNbar = this.getMicromotionStateVariablesOperator(n);
    IMatrix matrixNtbar = this.getTransposedMicromotionStateVariablesOperator(matrixNbar);
    IMatrix matrixNsbar = matrixNbar.add2(matrixNtbar).scale2(0.5);
    return matrixNsbar;
  }
  
  /**
   * Returns the macromotion's internal variable operator matrix related to the plane stress case.
   * 
   * @param dL The matrix containing local derivates of macromotion's shape functions.
   * @param cN The matrix containing macromotion's nodal coordinates in cartesian system.
   * 
   * @return The matrix representing the transformation between somes internal variable and macromotion's state variable (B_u)
   */
  public IMatrix getMacromotionInternalVariablesOperator(IMatrix dL, IMatrix cN) {
    int nNos = dL.getNumCol();
    IMatrix dG = new IMatrix(2, dL.getNumCol());
    IMatrix operatorLuN = new IMatrix(4, (2 * nNos));
    IMatrix j1 = this.invertJacobian(this.getJacobian(dL, cN));
    dG.mul(j1, dL);
    for (int i = 0; i < nNos; i++) {
      operatorLuN.setElement(0, ((2 * i) + 0), dG.getElement(0, i));
      operatorLuN.setElement(1, ((2 * i) + 1), dG.getElement(1, i));
      operatorLuN.setElement(2, ((2 * i) + 0), dG.getElement(1, i));
      operatorLuN.setElement(3, ((2 * i) + 1), dG.getElement(0, i));
    }
    IMatrix operatorBu = this.getRearrangementMatrix().mul2(operatorLuN);     
    return operatorBu;
  }
  
  /**
   * Returns the micromotion's internal variable operator matrix related to the plane stress case.
   * 
   * @param dL The matrix containing local derivates of micromotion's shape functions.
   * @param cN The matrix containing micromotion's nodal coordinates in cartesian system.
   * 
   * @return The matrix representing the transformation between somes internal variable and micromotion's state variable (B_phi)
   */
  public IMatrix getMicromotionInternalVariablesOperator(IMatrix dL, IMatrix cN) {
    int nNos = dL.getNumCol();
    IMatrix dG = new IMatrix(2, dL.getNumCol());
    IMatrix operatorBphi = new IMatrix(8, (4 * nNos));
    IMatrix j1 = this.invertJacobian(this.getJacobian(dL, cN));
    dG.mul(j1, dL);
    for (int i = 0; i < nNos; i++) {
      operatorBphi.setElement(0, ((4 * i) + 0), dG.getElement(0, i));
      operatorBphi.setElement(1, ((4 * i) + 1), dG.getElement(0, i));
      operatorBphi.setElement(2, ((4 * i) + 2), dG.getElement(1, i));
      operatorBphi.setElement(3, ((4 * i) + 3), dG.getElement(1, i));
      operatorBphi.setElement(4, ((4 * i) + 1), dG.getElement(1, i));
      operatorBphi.setElement(5, ((4 * i) + 0), dG.getElement(1, i));
      operatorBphi.setElement(6, ((4 * i) + 3), dG.getElement(0, i));
      operatorBphi.setElement(7, ((4 * i) + 2), dG.getElement(0, i));
    }
    return operatorBphi;
  }
  
  /**
   * Mounts the micromorphic constitutive modulus accordingly to the plane stress case.
   * 
   * @param tensorAklmn the constitutive modulus A_klmn of a micromorphic linear elastic isotropic material
   * @param tensorEklmn the constitutive modulus E_klmn of a micromorphic linear elastic isotropic material
   * @param tensorBklmn the constitutive modulus B_klmn of a micromorphic linear elastic isotropic material
   * @param tensorCklmnpq the constitutive modulus C_klmnpq of a micromorphic linear elastic isotropic material
   * 
   * @return The micromorphic constitutive modulus accordingly to the plane stress case.
   */
  public IMatrix[] getDualInternalVariablesOperator(Tensor tensorAklmn, Tensor tensorEklmn, Tensor tensorBklmn, Tensor tensorCklmnpq) {
   
    // Constitutive modulus planeStressAklmn, planeStressEklmn and planeStressBklmn
    
    IMatrix aux = new IMatrix(9, 9);
     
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
              
            } else if (k == 1 && l == 2) {
              
              row = 2;
              
            } else if (k == 2 && l == 1) {
              
              row = 3;
              
            } else if (k == 3 && l == 3) {
              
              row = 7;
              
            } else {
              
              continue;
              
            }
            
            // Set column
            if (m == 1 && n == 1) {
              
              column = 0;
              
            } else if (m == 2 && n == 2) {
              
              column = 1;
              
            } else if (m == 1 && n == 2) {
              
              column = 2;
              
            } else if (m == 2 && n == 1) {
              
              column = 3;
              
            } else if (m == 3 && n == 3) {
              
              column = 7;
              
            } else {
              
              continue;
              
            }
            
            // Set value
            aux.setElement(row, column, tensorAklmn.getValue(k, l, m, n));
           
          }
        
        }
      
      }
      
    }
    
    for (int k = 1; k <= 3; k++) {
      
      for (int l = 1; l <= 3; l++) {
        
        for (int m = 1; m <= 3; m++) {
          
          for (int n = 1; n <= 3; n++) {
            
            // Set row
            if (k == 1 && l == 1) {
              
              row = 0;
              
            } else if (k == 2 && l == 2) {
              
              row = 1;
              
            } else if (k == 1 && l == 2) {
              
              row = 2;
              
            } else if (k == 2 && l == 1) {
              
              row = 3;
              
            } else if (k == 3 && l == 3) {
              
              row = 7;
              
            } else {
              
              continue;
              
            }
            
            // Set column
            if (m == 1 && n == 1) {
              
              column = 4;
              
            } else if (m == 2 && n == 2) {
              
              column = 5;
              
            } else if (m == 1 && n == 2) {
              
              column = 6;
              
            } else if (m == 3 && n == 3) {
              
              column = 8;
              
            } else {
              
              continue;
              
            }
            
            // Set value
            aux.setElement(row, column, tensorEklmn.getValue(k, l, m, n));
           
          }
        
        }
      
      }
      
    }
    
    for (int k = 1; k <= 3; k++) {
      
      for (int l = 1; l <= 3; l++) {
        
        for (int m = 1; m <= 3; m++) {
          
          for (int n = 1; n <= 3; n++) {
            
            // Set row
            if (k == 1 && l == 1) {
              
              row = 4;
              
            } else if (k == 2 && l == 2) {
              
              row = 5;
              
            } else if (k == 1 && l == 2) {
              
              row = 6;
              
            } else if (k == 3 && l == 3) {
              
              row = 8;
              
            } else {
              
              continue;
              
            }
            
            // Set column
            if (m == 1 && n == 1) {
              
              column = 0;
              
            } else if (m == 2 && n == 2) {
              
              column = 1;
              
            } else if (m == 1 && n == 2) {
              
              column = 2;
              
            } else if (m == 2 && n == 1) {
              
              column = 3;
              
            } else if (m == 3 && n == 3) {
              
              column = 7;
              
            } else {
              
              continue;
              
            }
            
            // Set value
            aux.setElement(row, column, tensorEklmn.getValue(m, n, k, l));
           
          }
        
        }
      
      }
      
    }
    
    for (int k = 1; k <= 3; k++) {
      
      for (int l = 1; l <= 3; l++) {
        
        for (int m = 1; m <= 3; m++) {
          
          for (int n = 1; n <= 3; n++) {
            
            // Set row
            if (k == 1 && l == 1) {
              
              row = 4;
              
            } else if (k == 2 && l == 2) {
              
              row = 5;
              
            } else if (k == 1 && l == 2) {
              
              row = 6;
              
            } else if (k == 3 && l == 3) {
              
              row = 8;
              
            } else {
              
              continue;
              
            }
            
            // Set column
            if (m == 1 && n == 1) {
              
              column = 4;
              
            } else if (m == 2 && n == 2) {
              
              column = 5;
              
            } else if (m == 1 && n == 2) {
              
              column = 6;
              
            } else if (m == 3 && n == 3) {
              
              column = 8;
              
            } else {
              
              continue;
              
            }
            
            // Set value
            aux.setElement(row, column, tensorBklmn.getValue(k, l, m, n));
           
          }
        
        }
      
      }
      
    }
    
    IMatrix auxSub11 = new IMatrix(7, 7);
    aux.copySubMatrix(0, 0, 7, 7, 0, 0, auxSub11);
    
    IMatrix auxSub12 = new IMatrix(7, 2);
    aux.copySubMatrix(0, 7, 7, 2, 0, 0, auxSub12);
    
    IMatrix auxSub21 = new IMatrix(2, 7);
    aux.copySubMatrix(7, 0, 2, 7, 0, 0, auxSub21);
    
    IMatrix auxSub22 = new IMatrix(2, 2);
    aux.copySubMatrix(7, 7, 2, 2, 0, 0, auxSub22);
    
    auxSub11.add(auxSub12.mul2(auxSub22.pseudoInverse().mul2(auxSub21.scale2(-1))));
    
    IMatrix planeStressAklmn = new IMatrix(4, 4);    
    auxSub11.copySubMatrix(0, 0, 4, 4, 0, 0, planeStressAklmn);
    
    IMatrix planeStressEklmn = new IMatrix(4, 4);
    auxSub11.copySubMatrix(0, 4, 4, 3, 0, 0, planeStressEklmn);
    planeStressEklmn.setColumn(3, planeStressEklmn.getColumn(2));
    
    IMatrix planeStressBklmn = new IMatrix(4, 4);
    auxSub11.copySubMatrix(4, 4, 3, 3, 0, 0, planeStressBklmn);
    planeStressBklmn.setRow(3, planeStressBklmn.getRowInVectorForm(2));
    planeStressBklmn.setColumn(3, planeStressBklmn.getColumn(2));
    
    // Constitutive module planeStressCklmnpq

    aux = new IMatrix(7, 7);
    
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
                  
                } else {
                  
                  continue;
                  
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
                  
                } else {
                  
                  continue;
                  
                }
                
                // Set value
                aux.setElement(row, column, tensorCklmnpq.getValue(l, m, k, n, p, q));
                
              }
              
            }
            
          }
        
        }
      
      }
      
    }
    
    auxSub11 = new IMatrix(4, 4);
    aux.copySubMatrix(0, 0, 4, 4, 0, 0, auxSub11);    
    
    auxSub12 = new IMatrix(4, 3);
    aux.copySubMatrix(0, 4, 4, 3, 0, 0, auxSub12);    
    
    auxSub21 = new IMatrix(3, 4);
    aux.copySubMatrix(4, 0, 3, 4, 0, 0, auxSub21);    
    
    auxSub22 = new IMatrix(3, 3);
    aux.copySubMatrix(4, 4, 3, 3, 0, 0, auxSub22);
    
    auxSub11.add(auxSub12.mul2(auxSub22.pseudoInverse().mul2(auxSub21.scale2(-1))));
        
    IMatrix planeStressCklmnpq = new IMatrix(8, 8);
    
    planeStressCklmnpq.add(auxSub11, 0, 0);
    
    aux.setZero();
    
    for (int k = 1; k <= 3; k++) {
      
      for (int l = 1; l <= 3; l++) {
        
        for (int m = 1; m <= 3; m++) {
          
          for (int n = 1; n <= 3; n++) {
            
            for (int p = 1; p <= 3; p++) {
              
              for (int q = 1; q <= 3; q++) {
                
                // Set row
                if (k == 2 && l == 2 && m == 2) {
                  
                  row = 0;
                  
                } else if (k == 2 && l == 1 && m == 1) {
                  
                  row = 1;
                  
                } else if (k == 1 && l == 2 && m == 1) {
                  
                  row = 2;
                  
                } else if (k == 1 && l == 1 && m == 2) {
                  
                  row = 3;
                  
                } else if (k == 2 && l == 3 && m == 3) {
                  
                  row = 4;
                  
                } else if (k == 3 && l == 2 && m == 3) {
                  
                  row = 5;
                  
                } else if (k == 3 && l == 3 && m == 2) {
                  
                  row = 6;
                  
                } else {
                  
                  continue;
                  
                }
                
                // Set column
                if (n == 2 && p == 2 && q == 2) {
                  
                  column = 0;
                  
                } else if (n == 1 && p == 1 && q == 2) {
                  
                  column = 1;
                  
                } else if (n == 2 && p == 1 && q == 1) {
                  
                  column = 2;
                  
                } else if (n == 1 && p == 2 && q == 1) {
                  
                  column = 3;
                  
                } else if (n == 3 && p == 3 && q == 2) {
                  
                  column = 4;
                  
                } else if (n == 2 && p == 3 && q == 3) {
                  
                  column = 5;
                  
                } else if (n == 3 && p == 2 && q == 3) {
                  
                  column = 6;
                  
                } else {
                  
                  continue;
                  
                }
                
                // Set value
                aux.setElement(row, column, tensorCklmnpq.getValue(l, m, k, n, p, q));
                
              }
              
            }
            
          }
        
        }
      
      }
      
    }
    
    auxSub11.setZero();
    aux.copySubMatrix(0, 0, 4, 4, 0, 0, auxSub11);    
    
    auxSub12.setZero();
    aux.copySubMatrix(0, 4, 4, 3, 0, 0, auxSub12);    
    
    auxSub21.setZero();
    aux.copySubMatrix(4, 0, 3, 4, 0, 0, auxSub21);    
    
    auxSub22.setZero();
    aux.copySubMatrix(4, 4, 3, 3, 0, 0, auxSub22);
    
    auxSub11.add(auxSub12.mul2(auxSub22.pseudoInverse().mul2(auxSub21.scale2(-1))));
    
    planeStressCklmnpq.add(auxSub11, 4, 4);
        
    // Return constitutive modulus    
        
    IMatrix[] constitutiveModulus = {planeStressAklmn, planeStressEklmn, planeStressBklmn, planeStressCklmnpq};
    
    return constitutiveModulus;
  }
  
}
