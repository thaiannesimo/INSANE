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
 * A class representing an analysis model for a micromorphic continuum in a
 * plane stress state.
 * 
 * @author Leandro Lopes
 * @since 28/02/2019, last modified February 2019
 */
public class MicromorphicMediaPlaneStress extends MicromorphicMediaPlane {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs an analysis model for a micromorphic continuum in a plane stress
   * state.
   */
  public MicromorphicMediaPlaneStress() {
    super();
  }

  @Override
  public String getLabel() {
    return this.getClass().getSimpleName();
  }

  @Override // Energetically active.
  public int getNumberOfRelativeDeformationComponents() {
    return 4;
  }

  @Override // Energetically active.
  public int getNumberOfMicrodeformationComponents() {
    return 4;
  }

  @Override // Energetically active.
  public int getNumberOfMicrodeformationGradientComponents() {
    return 8;
  }

  @Override
  public Tensor getRelativeDeformationTensor(IVector v) {
    Tensor epsilon = new Tensor(2, 2);
    epsilon.setValue(1, 1, v.getElement(0));
    epsilon.setValue(2, 2, v.getElement(1));
    epsilon.setValue(1, 2, v.getElement(2));
    epsilon.setValue(2, 1, v.getElement(3));
    return epsilon;
  }

  @Override
  public Tensor getMicrodeformationTensor(IVector v) {
    Tensor e = new Tensor(2, 2);
    e.setValue(1, 1, v.getElement(4));
    e.setValue(2, 2, v.getElement(5));
    e.setValue(1, 2, v.getElement(6));
    e.setValue(2, 1, v.getElement(7));
    return e;
  }

  @Override
  public Tensor getMicrodeformationGradientTensor(IVector v) {
    Tensor gamma = new Tensor(3, 2);
    gamma.setValue(1, 1, 1, v.getElement(8));
    gamma.setValue(2, 2, 1, v.getElement(9));
    gamma.setValue(1, 2, 2, v.getElement(10));
    gamma.setValue(2, 1, 2, v.getElement(11));
    gamma.setValue(2, 2, 2, v.getElement(12));
    gamma.setValue(1, 1, 2, v.getElement(13));
    gamma.setValue(2, 1, 1, v.getElement(14));
    gamma.setValue(1, 2, 1, v.getElement(15));
    return gamma;
  }

  @Override
  public int getNumberOfStressComponents() {
    return 4;
  }

  @Override
  public int getNumberOfMicrostressAverageComponents() {
    return 4;
  }

  @Override
  public int getNumberOfStressMomentComponents() {
    return 8;
  }

  @Override
  public IVector getDualInternalVariablesVector(Tensor t, Tensor s, Tensor m) {
    IVector dualInternalVariables = new IVector(16);
    dualInternalVariables.setElement(0, t.getValue(1, 1));
    dualInternalVariables.setElement(1, t.getValue(2, 2));
    dualInternalVariables.setElement(2, t.getValue(1, 2));
    dualInternalVariables.setElement(3, t.getValue(2, 1));
    dualInternalVariables.setElement(4, s.getValue(1, 1));
    dualInternalVariables.setElement(5, s.getValue(2, 2));
    dualInternalVariables.setElement(6, s.getValue(1, 2));
    dualInternalVariables.setElement(7, s.getValue(2, 1));
    dualInternalVariables.setElement(8, m.getValue(1, 1, 1));
    dualInternalVariables.setElement(9, m.getValue(1, 2, 2));
    dualInternalVariables.setElement(10, m.getValue(2, 1, 2));
    dualInternalVariables.setElement(11, m.getValue(2, 2, 1));
    dualInternalVariables.setElement(12, m.getValue(2, 2, 2));
    dualInternalVariables.setElement(13, m.getValue(2, 1, 1));
    dualInternalVariables.setElement(14, m.getValue(1, 2, 1));
    dualInternalVariables.setElement(15, m.getValue(1, 1, 2));
    return dualInternalVariables;
  }

  @Override
  public String[] getInternalVariablesLabels() {
    String[] dLabels = { "Epsilon_xx", "Epsilon_yy", "Epsilon_xy", "Epsilon_yx", "e_xx", "e_yy", "e_xy", "e_yx",
        "Gamma_xxx", "Gamma_yyx", "Gamma_xyy", "Gamma_yxy", "Gamma_yyy", "Gamma_xxy", "Gamma_yxx", "Gamma_xyx" };
    return dLabels;
  }

  @Override
  public String[] getDualInternalVariablesLabels() {
    String[] dLabels = { "t_xx", "t_yy", "t_xy", "t_yx", "s_xx", "s_yy", "s_xy", "s_yx", "m_xxx", "m_xyy", "m_yxy",
        "m_yyx", "m_yyy", "m_yxx", "m_xyx", "m_xxy" };
    return dLabels;
  }

  @Override // Considering the same discretization for macro and micromotion
  public IMatrix getStateVariablesOperator(IMatrix d, IVector n, IMatrix c) {
    IMatrix stateVariablesOperator = new IMatrix(6, 6 * (n.getSize()));
    for (int i = 0; i < (n.getSize()); i++) {
      for (int j = 0; j < 6; j++) {
        stateVariablesOperator.setElement(j, (6 * i) + j, n.getElement(i));
      }
    }
    return stateVariablesOperator;
  }

  @Override
  public IMatrix getMacromotionStateVariablesOperator(IVector n) {
    IMatrix matrixN = new IMatrix(2, 2 * (n.getSize()));
    for (int i = 0; i < (n.getSize()); i++) {
      for (int j = 0; j < 2; j++) {
        matrixN.setElement(j, (2 * i) + j, n.getElement(i));
      }
    }
    return matrixN;
  }

  @Override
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
   * Gets the rearrangement matrix accordingly to the plane stress state.
   * 
   * @return The rearrangement matrix accordingly to the plane stress state.
   */
  public IMatrix getRearrangementMatrix() {
    IMatrix matrixM = new IMatrix(4, 4);
    matrixM.setElement(0, 0, 1.0);
    matrixM.setElement(1, 1, 1.0);
    matrixM.setElement(2, 3, 1.0);
    matrixM.setElement(3, 2, 1.0);
    return matrixM;
  }

  @Override
  public IMatrix getTransposedMicromotionStateVariablesOperator(IVector n) {
    IMatrix matrixM = this.getRearrangementMatrix();
    IMatrix matrixNbar = this.getMicromotionStateVariablesOperator(n);
    IMatrix matrixNtbar = matrixM.mul2(matrixNbar);
    return matrixNtbar;
  }

  /**
   * Mounts the "transposed" micromotion's state variable operator matrix
   * accordingly to the plane stress state.
   * 
   * @param matrixNbar
   *          The micromotion's state variable operator matrix.
   * 
   * @return The "transposed" micromotion's state variable operator matrix
   *         accordingly to the plane stress state.
   */
  public IMatrix getTransposedMicromotionStateVariablesOperator(IMatrix matrixNbar) {
    IMatrix matrixM = this.getRearrangementMatrix();
    IMatrix matrixNtbar = matrixM.mul2(matrixNbar);
    return matrixNtbar;
  }

  @Override
  public IMatrix getSymmetricMicromotionStateVariablesOperator(IVector n) {
    IMatrix matrixNbar = this.getMicromotionStateVariablesOperator(n);
    IMatrix matrixNtbar = this.getTransposedMicromotionStateVariablesOperator(matrixNbar);
    IMatrix matrixNsbar = matrixNbar.add2(matrixNtbar).scale2(0.5);
    return matrixNsbar;
  }

  @Override
  public IMatrix getMacromotionInternalVariablesOperator(IMatrix dL, IMatrix cN) {
    int nNos = dL.getNumCol();
    IMatrix dG = new IMatrix(2, dL.getNumCol());
    IMatrix matrixLuN = new IMatrix(4, (2 * nNos));
    IMatrix j1 = this.invertJacobian(this.getJacobian(dL, cN));
    dG.mul(j1, dL);
    for (int i = 0; i < nNos; i++) {
      matrixLuN.setElement(0, ((2 * i) + 0), dG.getElement(0, i));
      matrixLuN.setElement(1, ((2 * i) + 1), dG.getElement(1, i));
      matrixLuN.setElement(2, ((2 * i) + 0), dG.getElement(1, i));
      matrixLuN.setElement(3, ((2 * i) + 1), dG.getElement(0, i));
    }
    IMatrix matrixBu = this.getRearrangementMatrix().mul2(matrixLuN);
    return matrixBu;
  }

  @Override
  public IMatrix getMicromotionInternalVariablesOperator(IMatrix dL, IMatrix cN) {
    int nNos = dL.getNumCol();
    IMatrix dG = new IMatrix(2, dL.getNumCol());
    IMatrix matrixBphi = new IMatrix(8, (4 * nNos));
    IMatrix j1 = this.invertJacobian(this.getJacobian(dL, cN));
    dG.mul(j1, dL);
    for (int i = 0; i < nNos; i++) {
      matrixBphi.setElement(0, ((4 * i) + 0), dG.getElement(0, i));
      matrixBphi.setElement(1, ((4 * i) + 1), dG.getElement(0, i));
      matrixBphi.setElement(2, ((4 * i) + 2), dG.getElement(1, i));
      matrixBphi.setElement(3, ((4 * i) + 3), dG.getElement(1, i));
      matrixBphi.setElement(4, ((4 * i) + 1), dG.getElement(1, i));
      matrixBphi.setElement(5, ((4 * i) + 0), dG.getElement(1, i));
      matrixBphi.setElement(6, ((4 * i) + 3), dG.getElement(0, i));
      matrixBphi.setElement(7, ((4 * i) + 2), dG.getElement(0, i));
    }
    return matrixBphi;
  }

  @Override
  public IMatrix getDualInternalVariablesOperator(IMatrix e) {

    double lambda = e.getElement(0, 0);
    double mu = e.getElement(0, 1);
    double kappa = e.getElement(0, 2);
    double nu = e.getElement(0, 3);
    double sigma = e.getElement(0, 4);
    double tau = e.getElement(0, 5);
    double eta = e.getElement(0, 6);
    double tau1 = e.getElement(0, 7);
    double tau2 = e.getElement(0, 8);
    double tau3 = e.getElement(0, 9);
    double tau4 = e.getElement(0, 10);
    double tau5 = e.getElement(0, 11);
    double tau6 = e.getElement(0, 12);
    double tau7 = e.getElement(0, 13);
    double tau8 = e.getElement(0, 14);
    double tau9 = e.getElement(0, 15);
    double tau10 = e.getElement(0, 16);
    double tau11 = e.getElement(0, 17);

    Tensor tensorAklmn = super.getAklmnTensor(lambda, mu, kappa);
    Tensor tensorEklmn = super.getEklmnTensor(lambda, mu, nu, sigma);
    Tensor tensorBklmn = super.getBklmnTensor(lambda, mu, nu, sigma, tau, eta);
    Tensor tensorCklmnpq = super.getCklmnpqTensor(tau1, tau2, tau3, tau4, tau5, tau6, tau7, tau8, tau9, tau10, tau11);

    // Constitutive modulus planeStressAklmn, planeStressEklmn and
    // planeStressBklmn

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

    IMatrix constitutiveModule = new IMatrix(16, 16);

    constitutiveModule.set(auxSub11, 0, 0);
    constitutiveModule.setRow(7, constitutiveModule.getRowInVectorForm(6));
    constitutiveModule.setColumn(7, constitutiveModule.getColumn(6));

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

    constitutiveModule.set(auxSub11, 8, 8);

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

    constitutiveModule.set(auxSub11, 12, 12);

    // Return constitutive module

    constitutiveModule.add(constitutiveModule.transpose3());

    constitutiveModule.scale(0.5);

    return constitutiveModule;
  }

  //////////////////////////////////////////////////////////////////////////////////////
  /*
   * Methods that guarantee the communication with the constitutive models
   * framework
   */
  //////////////////////////////////////////////////////////////////////////////////////

  // Constitutive Operators

  @Override
  public Tensor getDualInternalVariablesOperatorTensor(IMatrix e) {
    
    /*
     * Returns the fourth-order generalized constitutive tensor with dimension 9
     * for the micromorphic continuum with the constitutive grouped matrix with
     * size 16x16 (EPT) containing the constitutive matrixes A, E, B e C as input.
     */
    
    Tensor s = new Tensor(4, 9);
    
    IMatrix matrixA = e.getMatrix(0, 0, 4, 4);
    IMatrix matrixE = e.getMatrix(0, 4, 4, 8);
    IMatrix matrixB = e.getMatrix(4, 4, 8, 8);
    IMatrix matrixC = e.getMatrix(8, 8, 16, 16);

    // Setting the first sub-tensor
    int row = 0;
    int column = 0;

    for (int b = 1; b <= 2; b++) {

      for (int v = 1; v <= 2; v++) {

        for (int i = 1; i <= 5; i++) {

          for (int j = 1; j <= 5; j++) {

            // set row for the constitutive matrixes A and E
            if (b == 1 && v == 1) {

              row = 0;

            } else if (b == 2 && v == 2) {

              row = 1;

            } else if (b == 1 && v == 2) {

              row = 2;

            } else if (b == 2 && v == 1) {

              row = 3;

            }

            // set column for the constitutive matrixes A and E
            if (i == 1 && j == 1 || i == 4 && j == 4) {

              column = 0;

            } else if (i == 2 && j == 2 || i == 5 && j == 5) {

              column = 1;

            } else if (i == 1 && j == 2 || i == 4 && j == 5) {

              column = 2;

            } else if (i == 2 && j == 1 || i == 5 && j == 4) {

              column = 3;

            }
            
            // set value
            if (i <= 2 && j <= 2) {
              s.setValue(b, v, i, j, matrixA.getElement(row, column));
            } else if (i >= 4 && i <= 5 && j >= 4 && j <= 5) {
              s.setValue(b, v, i, j, matrixE.getElement(row, column));
            }
          }
        }
      }
    }
    
    // Setting the second subtensor
    int rowE = 0;
    int columnE = 0;
    int rowB = 0;
    int columnB = 0;

    for (int b = 4; b <= 5; b++) {

      for (int v = 4; v <= 5; v++) {

        for (int i = 1; i <= 5; i++) {

          for (int j = 1; j <= 5; j++) {
            
            // set row for the constitutive matrix B and column for E
            if (b == 4 && v == 4) {

              columnE = 0;
              rowB = 0;

            } else if (b == 5 && v == 5) {
              
              columnE = 1;
              rowB = 1;
              
            } else if (b == 4 && v == 5) {
              
              columnE = 2;
              rowB = 2;
              
            } else if (b == 5 && v == 4) {
              
              columnE = 3;
              rowB = 3;
              
            }
            
            // set row for the constitutive matrix E and column for B
            if (i == 1 && j == 1 || i == 4 && j == 4) {

              rowE = 0;
              columnB = 0;

            } else if (i == 2 && j == 2 || i == 5 && j == 5) {

              rowE = 1;
              columnB = 1;
              
            } else if (i == 1 && j == 2 || i == 4 && j == 5) {
              
              rowE = 2;
              columnB = 2;
              
            } else if (i == 2 && j == 1 || i == 5 && j == 4) {
              
              rowE = 3;
              columnB = 3;
              
            }
            
            // set value
            if (i <= 2 && j <= 2) {
              s.setValue(b, v, i, j, matrixE.getElement(rowE, columnE));
            } else if (i >= 4 && i <= 5 && j >= 4 && j <= 5) {
              s.setValue(b, v, i, j, matrixB.getElement(rowB, columnB));
            } 
            
          }
        }
      }
    }

    // Setting the third subtensor

    row = 0;
    column = 0;

    for (int b = 7; b <= 8; b++) {

      for (int v = 1; v <= 5; v++) {

        for (int i = 7; i <= 8; i++) {

          for (int j = 1; j <= 5; j++) {

            // set row for the constitutive matrix C
            if (b == 7 && v == 1) {

              row = 0; //C111
              
            } else if (b == 8 && v == 2) {
              
              row = 1; //C221
              
            } else if (b == 7 && v == 5) {
              
              row = 2; //C122
              
            } else if (b == 8 && v == 4) {
              
              row = 3; //C212
              
            } else if (b == 8 && v == 5) {
              
              row = 4; //C222
              
            } else if (b == 7 && v == 4) {
              
              row = 5; //C112
              
            } else if (b == 8 && v == 1) {
              
              row = 6; //C211
              
            } else if (b == 7 && v == 2) {
              
              row = 7; //C121
              
            }
            
            // set column for the constitutive matrix C
            if (i == 7 && j == 1) {

              column = 0;

            } else if (i == 8 && j == 4) {

              column = 1;

            } else if (i == 8 && j == 2) {

              column = 2;

            } else if (i == 7 && j == 5) {

              column = 3;

            } else if (i == 8 && j == 5) {

              column = 4;

            } else if (i == 7 && j == 2) {

              column = 5;

            } else if (i == 7 && j == 4) {

              column = 6;

            } else if (i == 8 && j == 1) {

              column = 7;

            }
            
            // set value
            if (i <= 8 && j <= 2 && v != 3) {
              s.setValue(b, v, i, j, matrixC.getElement(row, column));
            } else if (i <= 8 && j >= 4 && j <= 5 && v != 3) {
              s.setValue(b, v, i, j, matrixC.getElement(row, column));
            }
         
          }
        }
      }
    }
    // imprime o tensor constitutivo para conferência
    //System.out.println(s.toString());
    
    return s;
    
  }
  
  @Override
  public IMatrix reduceToMatrix(Tensor tensor) {

    IMatrix s = new IMatrix(16, 16);

    /*
     * Reduces a fourth-order generalized tensor with dimension equal to 9 to a
     * 16 x 16 matrix containing the constitutive matrixes A, E, B e C.
     */

    // definition of the matrixes A and E
    IMatrix matrixA = new IMatrix(4, 4);
    IMatrix matrixE = new IMatrix(4, 4);

    int row = 0;
    int column = 0;
    
    for (int b = 1; b <= 2; b++) {

      for (int v = 1; v <= 2; v++) {

        for (int i = 1; i <= 5; i++) {

          for (int j = 1; j <= 5; j++) {

            // set row for the constitutive matrixes A and E
            if (b == 1 && v == 1) {

              row = 0;

            } else if (b == 2 && v == 2) {

              row = 1;

            } else if (b == 1 && v == 2) {

              row = 2;

            } else if (b == 2 && v == 1) {

              row = 3;

            }

            // set column for the constitutive matrixes A and E
            if (i == 1 && j == 1 || i == 4 && j == 4) {

              column = 0;

            } else if (i == 2 && j == 2 || i == 5 && j == 5) {

              column = 1;

            } else if (i == 1 && j == 2 || i == 4 && j == 5) {

              column = 2;

            } else if (i == 2 && j == 1 || i == 5 && j == 4) {

              column = 3;

            }
            
            // set value
            if (i <= 2 && j <= 2) {
              matrixA.setElement(row, column, tensor.getValue(b, v, i, j));
            } else if (i >= 4 && i <= 5 && j >= 4 && j <= 5) {
              matrixE.setElement(row, column, tensor.getValue(b, v, i, j));
            }
          }
        }
      }
    }
    
    // definition of the matrix B
    IMatrix matrixB = new IMatrix(4,4);

    row = 0;
    column = 0;
    
    for (int b = 4; b <= 5; b++) {

      for (int v = 4; v <= 5; v++) {

        for (int i = 4; i <= 5; i++) {

          for (int j = 4; j <= 5; j++) {
            
            // set row for the constitutive matrix B
            if (b == 4 && v == 4) {

              row = 0;

            } else if (b == 5 && v == 5) {
              
              row = 1;
              
            } else if (b == 4 && v == 5) {
              
              row = 2;
              
            } else if (b == 5 && v == 4) {
              
              row = 3;
              
            }
            
            // set column for the constitutive matrix B
            if (i == 1 && j == 1 || i == 4 && j == 4) {

              column = 0;

            } else if (i == 2 && j == 2 || i == 5 && j == 5) {

              column = 1;
              
            } else if (i == 1 && j == 2 || i == 4 && j == 5) {
              
              column = 2;
              
            } else if (i == 2 && j == 1 || i == 5 && j == 4) {
              
              column = 3;
              
            }
            
            // set value
            matrixB.setElement(row, column, tensor.getValue(b, v, i, j));
            
          }
        }
      }
    }

    // Definition of the matrix C
    
    IMatrix matrixC = new IMatrix(8,8);

    row = 0;
    column = 0;
    
    for (int b = 7; b <= 8; b++) {

      for (int v = 1; v <= 5; v++) {

        for (int i = 7; i <= 8; i++) {

          for (int j = 1; j <= 5; j++) {

            // set row for the constitutive matrix C
            if (b == 7 && v == 1) {

              row = 0; //C111
              
            } else if (b == 8 && v == 2) {
              
              row = 1; //C221
              
            } else if (b == 7 && v == 5) {
              
              row = 2; //C122
              
            } else if (b == 8 && v == 4) {
              
              row = 3; //C212
              
            } else if (b == 8 && v == 5) {
              
              row = 4; //C222
              
            } else if (b == 7 && v == 4) {
              
              row = 5; //C112
              
            } else if (b == 8 && v == 1) {
              
              row = 6; //C211
              
            } else if (b == 7 && v == 2) {
              
              row = 7; //C121
              
            }
            
            // set column for the constitutive matrix C
            if (i == 7 && j == 1) {

              column = 0;

            } else if (i == 8 && j == 4) {

              column = 1;

            } else if (i == 8 && j == 2) {

              column = 2;

            } else if (i == 7 && j == 5) {

              column = 3;

            } else if (i == 8 && j == 5) {

              column = 4;

            } else if (i == 7 && j == 2) {

              column = 5;

            } else if (i == 7 && j == 4) {

              column = 6;

            } else if (i == 8 && j == 1) {

              column = 7;

            }
            
            // set value
            if (i <= 8 && j <= 2) {
              matrixC.setElement(row, column, tensor.getValue(b, v, i, j));
            } else if (i <= 8 && j >= 4 && j <= 5) {
              matrixC.setElement(row, column, tensor.getValue(b, v, i, j));
            }
         
          }
        }
      }
    }
    
    // set the constitutive matrixes on the 16x16 matrix
    
    s.set(matrixA, 0, 0);
   
    s.set(matrixE, 0, 4);
    
    IMatrix matrixEt = matrixE.transpose3();
    s.set(matrixEt, 4, 0);
    
    s.set(matrixB, 4, 4);
    
    s.set(matrixC, 8, 8);
        
    return s;

  }
  
  // Tensors and Vectors of Internal Variables

  @Override
  public IMatrix getActiveInternalVariablesTensor(IVector a) {

    /*
     * Returns the 9 x 9 matrix taking the values from the strain vector
     */
    
    IMatrix tensor = new IMatrix(9, 9);
    
    tensor.setElement(0, 0, a.getElement(0)); //Epsilon_xx
    tensor.setElement(1, 1, a.getElement(1)); //Epsilon_yy
    tensor.setElement(0, 1, a.getElement(2)); //Epsilon_xy
    tensor.setElement(1, 0, a.getElement(3)); //Epsilon_yx
    tensor.setElement(3, 3, a.getElement(4)); //e_xx
    tensor.setElement(4, 4, a.getElement(5)); //e_yy
    tensor.setElement(3, 4, a.getElement(6)); //e_xy
    tensor.setElement(4, 3, a.getElement(7)); //e_yx
    tensor.setElement(6, 0, a.getElement(8)); //Gamma_xxx
    tensor.setElement(7, 3, a.getElement(9)); //Gamma_yyx
    tensor.setElement(7, 1, a.getElement(10)); //Gamma_xyy
    tensor.setElement(6, 4, a.getElement(11)); //Gamma_yxy
    tensor.setElement(7, 4, a.getElement(12)); //Gamma_yyy
    tensor.setElement(6, 1, a.getElement(13)); //Gamma_xxy
    tensor.setElement(6, 3, a.getElement(14)); //Gamma_yxx
    tensor.setElement(7, 0, a.getElement(15)); //Gamma_xyx
    
    return tensor;

  }

}
