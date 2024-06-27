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
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

/**
 * A class representing an analysis model for a micromorphic continuum in a
 * plane state.
 * 
 * @author Leandro Lopes
 * @since 02/03/2019, last modified March 2019
 */
public abstract class MicromorphicMediaPlane extends MicromorphicMedia {

  private static final long serialVersionUID = 1L;

  protected static final double ZERO = 0.000000001;

  /**
   * Constructs an analysis model for a micromorphic continuum in a plane state.
   */
  public MicromorphicMediaPlane() {
    super();
  }

  @Override
  public double getIntegrationFactor(IVector n, IMatrix cN, GeometricProperties gps) {
    return (gps.getThickness());
  }

  @Override
  public int getDominion() {
    return 2;
  }

  @Override
  public IMatrix modifyInternalVariablesOperator(IMatrix e, IMatrix p) {
    return e;
  }

  /**
   * Returns the inverse of jacobian matrix.
   * 
   * @param a
   *          The jacobian matrix.
   * @return the inverse of jacobian matrix.
   */
  public IMatrix invertJacobian(IMatrix a) {
    IMatrix b = new IMatrix(2, 2);
    b.setElement(0, 0, a.getElement(1, 1));
    b.setElement(0, 1, -1.0 * a.getElement(1, 0));
    b.setElement(1, 0, -1.0 * a.getElement(0, 1));
    b.setElement(1, 1, a.getElement(0, 0));
    b.transpose();
    b.setScale(1.0 / a.determinantLu());
    return b;
  }

  @Override
  public IMatrix getRotationMatrix(IMatrix dl, IMatrix cN) {
    IMatrix r = new IMatrix(3, 3);
    r.setIdentity();
    return r;
  }

  /**
   * Returns the rotation matrix of an edge in a frame in the space.
   * 
   * @param cN
   *          The matrix containing nodal coordinates in cartesian system.
   * @return The rotation matrix of an edge for the type of AnalysisModel.
   */
  public IMatrix getEdgeRotationMatrix(IMatrix cN) {
    // Calculating element length, cos and sin
    IPoint3d point1 = new IPoint3d(cN.getElement(0, 0), cN.getElement(0, 1), cN.getElement(0, 2));
    IPoint3d point2 = new IPoint3d(cN.getElement(1, 0), cN.getElement(1, 1), cN.getElement(1, 2));
    double l = point1.distance(point2);
    double sin = (cN.getElement(1, 1) - cN.getElement(0, 1)) / l;
    double cos = (cN.getElement(1, 0) - cN.getElement(0, 0)) / l;

    // "Default" transformation matrix
    IMatrix t = new IMatrix(3, 3);
    t.setElement(0, 0, cos);
    t.setElement(0, 1, sin);
    t.setElement(1, 0, -sin);
    t.setElement(1, 1, cos);
    t.setElement(2, 2, 1.0);
    return t;
  }

  @Override
  public IMatrix getTranslationMatrix(IMatrix dl, IMatrix cN) {
    IMatrix r = new IMatrix(3, 3);
    return r;
  }

  @Override
  public StringPointValues getDofLabels() {
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dx");
    spv.addPointValue("Dy");
    spv.addPointValue("Phixx");
    spv.addPointValue("Phiyy");
    spv.addPointValue("Phixy");
    spv.addPointValue("Phiyx");
    return spv;
  }

  @Override
  public int getDofIndex(String s, int nDof) {
    if (s.trim().equals("Dx")) {
      return 0;
    } else if (s.trim().equals("Dy")) {
      return 1;
    } else if (s.trim().equals("Phixx")) {
      return 2;
    } else if (s.trim().equals("Phiyy")) {
      return 3;
    } else if (s.trim().equals("Phixy")) {
      return 4;
    } else if (s.trim().equals("Phiyx")) {
      return 5;
    } else {
      return -1;
    }
  }

  @Override
  public boolean containsDofLabel(String s) {
    boolean b = false;
    if (s.trim().equals("Dx") || s.trim().equals("Dy") || s.trim().equals("Phixx") || s.trim().equals("Phiyy")
        || s.trim().equals("Phixy") || s.trim().equals("Phiyx")) {
      b = true;
    }
    return b;
  }

  @Override
  public int getNumberOfMacroDof(int n) {
    return 2 * n;
  }

  @Override
  public int getNumberOfMicroDof(int n) {
    return 4 * n;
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
     * size 16x16 (EPT and EPD) containing the constitutive matrixes A, E, B e C as
     * input.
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

              row = 0; // C111

            } else if (b == 8 && v == 2) {

              row = 1; // C221

            } else if (b == 7 && v == 5) {

              row = 2; // C122

            } else if (b == 8 && v == 4) {

              row = 3; // C212

            } else if (b == 8 && v == 5) {

              row = 4; // C222

            } else if (b == 7 && v == 4) {

              row = 5; // C112

            } else if (b == 8 && v == 1) {

              row = 6; // C211

            } else if (b == 7 && v == 2) {

              row = 7; // C121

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
    // System.out.println(s.toString());

    return s;

  }

  @Override
  public IMatrix reduceToMatrix(Tensor tensor) {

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
    IMatrix matrixB = new IMatrix(4, 4);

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

    IMatrix matrixC = new IMatrix(8, 8);

    row = 0;
    column = 0;

    for (int b = 7; b <= 8; b++) {

      for (int v = 1; v <= 5; v++) {

        for (int i = 7; i <= 8; i++) {

          for (int j = 1; j <= 5; j++) {

            // set row for the constitutive matrix C
            if (b == 7 && v == 1) {

              row = 0; // C111

            } else if (b == 8 && v == 2) {

              row = 1; // C221

            } else if (b == 7 && v == 5) {

              row = 2; // C122

            } else if (b == 8 && v == 4) {

              row = 3; // C212

            } else if (b == 8 && v == 5) {

              row = 4; // C222

            } else if (b == 7 && v == 4) {

              row = 5; // C112

            } else if (b == 8 && v == 1) {

              row = 6; // C211

            } else if (b == 7 && v == 2) {

              row = 7; // C121

            }

            // set column for the constitutive matrix C
            if (i == 7 && j == 1) {

              column = 0; // C_ _ _111

            } else if (i == 8 && j == 4) {

              column = 1; // C_ _ _221

            } else if (i == 8 && j == 2) {

              column = 2; // C_ _ _122

            } else if (i == 7 && j == 5) {

              column = 3; // C_ _ _212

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
              matrixC.setElement(row, column, tensor.getValue(b, v, i, j));
            } else if (i <= 8 && j >= 4 && j <= 5 && v != 3) {
              matrixC.setElement(row, column, tensor.getValue(b, v, i, j));
            }

          }
        }
      }
    }

    // set the constitutive matrixes on the 16x16 matrix
    
    IMatrix s = new IMatrix(16, 16);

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

    tensor.setElement(0, 0, a.getElement(0)); // Epsilon_xx
    tensor.setElement(1, 1, a.getElement(1)); // Epsilon_yy
    tensor.setElement(0, 1, a.getElement(2)); // Epsilon_xy
    tensor.setElement(1, 0, a.getElement(3)); // Epsilon_yx
    tensor.setElement(3, 3, a.getElement(4)); // e_xx
    tensor.setElement(4, 4, a.getElement(5)); // e_yy
    tensor.setElement(3, 4, a.getElement(6)); // e_xy
    tensor.setElement(4, 3, a.getElement(7)); // e_yx
    tensor.setElement(6, 0, a.getElement(8)); // Gamma_xxx
    tensor.setElement(7, 3, a.getElement(9)); // Gamma_yyx
    tensor.setElement(7, 1, a.getElement(10)); // Gamma_xyy
    tensor.setElement(6, 4, a.getElement(11)); // Gamma_yxy
    tensor.setElement(7, 4, a.getElement(12)); // Gamma_yyy
    tensor.setElement(6, 1, a.getElement(13)); // Gamma_xxy
    tensor.setElement(6, 3, a.getElement(14)); // Gamma_yxx
    tensor.setElement(7, 0, a.getElement(15)); // Gamma_xyx

    return tensor;
  }
  
  @Override
  public IVector getActiveInternalVariablesVector(IMatrix a) {
    
    /*
     * Returns the vetor taking the 16 non-zero values from the strain matrix
     */
    
    IVector vector = new IVector(16);
    
    vector.setElement(0, a.getElement(0, 0)); // Epsilon_xx
    vector.setElement(1, a.getElement(1, 1)); // Epsilon_yy
    vector.setElement(2, a.getElement(0, 1)); // Epsilon_xy
    vector.setElement(3, a.getElement(1, 0)); // Epsilon_yx
    vector.setElement(4, a.getElement(3, 3)); // e_xx
    vector.setElement(5, a.getElement(4, 4)); // e_yy
    vector.setElement(6, a.getElement(3, 4)); // e_xy
    vector.setElement(7, a.getElement(4, 3)); // e_yx
    vector.setElement(8, a.getElement(6, 0)); // Gamma_xxx
    vector.setElement(9, a.getElement(7, 3)); // Gamma_yyx
    vector.setElement(10, a.getElement(7, 1)); // Gamma_xyy
    vector.setElement(11, a.getElement(6, 4)); // Gamma_yxy
    vector.setElement(12, a.getElement(7, 4)); // Gamma_yyy
    vector.setElement(13, a.getElement(6, 1)); // Gamma_xxy
    vector.setElement(14, a.getElement(6, 3)); // Gamma_yxx
    vector.setElement(15, a.getElement(7, 0)); // Gamma_xyx
     
    return vector;
  }
  
  @Override
  public IVector getActiveDualInternalVariablesVector(IMatrix a) {
    
    /*
     * Returns the vetor taking the 16 non-zero values from the stress matrix
     */
    
    IVector vector = new IVector(16);
    
    vector.setElement(0, a.getElement(0, 0)); // t_xx
    vector.setElement(1, a.getElement(1, 1)); // t_yy
    vector.setElement(2, a.getElement(0, 1)); // t_xy
    vector.setElement(3, a.getElement(1, 0)); // t_yx
    vector.setElement(4, a.getElement(3, 3)); // s_xx
    vector.setElement(5, a.getElement(4, 4)); // s_yy
    vector.setElement(6, a.getElement(3, 4)); // s_xy
    vector.setElement(7, a.getElement(4, 3)); // s_yx
    vector.setElement(8, a.getElement(6, 0)); // m_xxx
    vector.setElement(9, a.getElement(7, 3)); // m_yyx
    vector.setElement(10, a.getElement(7, 1)); // m_xyy
    vector.setElement(11, a.getElement(6, 4)); // m_yxy
    vector.setElement(12, a.getElement(7, 4)); // m_yyy
    vector.setElement(13, a.getElement(6, 1)); // m_xxy
    vector.setElement(14, a.getElement(6, 3)); // m_yxx
    vector.setElement(15, a.getElement(7, 0)); // m_xyx
     
    return vector;
  }
  
  //////////////////////////////////////////////////////////////////////////////////////
  /*
   * Transformation Matrices
   */
  //////////////////////////////////////////////////////////////////////////////////////
  
  @Override
  public IMatrix getStrainTransformationMatrix(IMatrix eigenVectors) {

    IMatrix te = new IMatrix(3, 3);
    te.setElement(0, 0, eigenVectors.getElement(0, 0) * eigenVectors.getElement(0, 0));
    te.setElement(0, 1, eigenVectors.getElement(0, 1) * eigenVectors.getElement(0, 1));
    te.setElement(0, 2, eigenVectors.getElement(0, 0) * eigenVectors.getElement(0, 1));

    te.setElement(1, 0, eigenVectors.getElement(1, 0) * eigenVectors.getElement(1, 0));
    te.setElement(1, 1, eigenVectors.getElement(1, 1) * eigenVectors.getElement(1, 1));
    te.setElement(1, 2, eigenVectors.getElement(1, 0) * eigenVectors.getElement(1, 1));

    te.setElement(2, 0, 2.0 * eigenVectors.getElement(0, 0) * eigenVectors.getElement(1, 0));
    te.setElement(2, 1, 2.0 * eigenVectors.getElement(0, 1) * eigenVectors.getElement(1, 1));
    te.setElement(2, 2, eigenVectors.getElement(0, 0) * eigenVectors.getElement(1, 1) + eigenVectors.getElement(1, 0) * eigenVectors.getElement(0, 1));

    return te;
  }
  
  @Override
  public IMatrix getCompliance(IMatrix e) {
    IMatrix auxSub11 = new IMatrix(7, 7);
    e.copySubMatrix(0, 0, 7, 7, 0, 0, auxSub11);

    IMatrix auxSub12 = new IMatrix(7, 8);
    e.copySubMatrix(0, 8, 7, 8, 0, 0, auxSub12);

    IMatrix auxSub21 = new IMatrix(8, 7);
    e.copySubMatrix(8, 0, 8, 7, 0, 0, auxSub21);

    IMatrix auxSub22 = new IMatrix(8, 8);
    e.copySubMatrix(8, 8, 8, 8, 0, 0, auxSub22);

    IMatrix constitutiveModule = new IMatrix(15, 15);    
    constitutiveModule.set(auxSub11, 0, 0);
    constitutiveModule.set(auxSub12, 0, 7);
    constitutiveModule.set(auxSub21, 7, 0);
    constitutiveModule.set(auxSub22, 7, 7);
    
    IMatrix aux = constitutiveModule.pseudoInverse();
    
    auxSub11.setZero();
    aux.copySubMatrix(0, 0, 7, 7, 0, 0, auxSub11);

    auxSub12.setZero();
    aux.copySubMatrix(0, 7, 7, 8, 0, 0, auxSub12);

    auxSub21.setZero();
    aux.copySubMatrix(7, 0, 8, 7, 0, 0, auxSub21);

    auxSub22.setZero();
    aux.copySubMatrix(7, 7, 8, 8, 0, 0, auxSub22);
    
    IMatrix compliance = new IMatrix(16,16);
    
    compliance.set(auxSub11, 0, 0);
    compliance.set(auxSub12, 0, 8);
    compliance.set(auxSub21, 8, 0);
    compliance.set(auxSub22, 8, 8);   
    compliance.setRow(7, compliance.getRowInVectorForm(6));
    compliance.setColumn(7, compliance.getColumn(6));
    
    return compliance;
  }
  
  public Tensor getComplianceTensor(IMatrix e) {
    return this.getDualInternalVariablesOperatorTensor(e);
  }
  
  /////////////////////////////////////////////////////////////////////////////////////////////////
  // parte adicionada para análise de localizações (copia do método na classe plane que existe no branch do Fioresi)
  /////////////////////////////////////////////////////////////////////////////////////////////////
  @Override
  public Tensor getDualInternalVariablesOperatorTensorExpanded(Tensor s) {
    
    //IMatrix matrix = this.reduceToMatrix(s);
    //System.out.println(matrix);
    
    //int[] row = {1,1,1,1};
    //int[] col = {3,3,3,3};
    //System.out.println(s.getSubTensor(row, col));
    
    // crop tensor A from the generalized micromorphic constitutive tensor 
    
    //System.out.println(s);
    
//    Tensor a = new Tensor(4, 3);
//    
//    for (int b = 1; b <= 2; b++) {
//      
//      for (int v = 1; v <= 2; v++) {
//
//        for (int i = 1; i <= 2; i++) {
//
//          for (int j = 1; j <= 2; j++) {
//            
//            a.setValue(b, v, i, j, s.getValue(b, v, i, j));
//            
//          }
//        }
//      }
//    }
//    
//    double aux1 = a.getValue(1, 1, 1, 1);
//    double aux2 = a.getValue(1, 1, 2, 2);
//    double aux3 = a.getValue(1, 2, 1, 2);
//    a.setValue(3, 3, 3, 3, aux1);
//    a.setValue(1, 1, 3, 3, aux2);
//    a.setValue(2, 2, 3, 3, aux2);
//    a.setValue(3, 3, 1, 1, aux2);
//    a.setValue(3, 3, 2, 2, aux2);
//    a.setValue(1, 3, 1, 3, aux3);
//    a.setValue(1, 3, 3, 1, aux3);
//    a.setValue(2, 3, 2, 3, aux3);
//    a.setValue(2, 3, 3, 2, aux3);
//    a.setValue(3, 1, 1, 3, aux3);
//    a.setValue(3, 1, 3, 1, aux3);
//    a.setValue(3, 2, 2, 3, aux3);
//    a.setValue(3, 2, 3, 2, aux3);
//    return a;
    
    double a = s.getValue(1, 1, 1, 1);
    double b = s.getValue(1, 1, 2, 2);
    double c = s.getValue(1, 2, 1, 2);
    s.setValue(3, 3, 3, 3, a);
    s.setValue(1, 1, 3, 3, b);
    s.setValue(2, 2, 3, 3, b);
    s.setValue(3, 3, 1, 1, b);
    s.setValue(3, 3, 2, 2, b);
    s.setValue(1, 3, 1, 3, c);
    s.setValue(1, 3, 3, 1, c);
    s.setValue(2, 3, 2, 3, c);
    s.setValue(2, 3, 3, 2, c);
    s.setValue(3, 1, 1, 3, c);
    s.setValue(3, 1, 3, 1, c);
    s.setValue(3, 2, 2, 3, c);
    s.setValue(3, 2, 3, 2, c);
    
    //System.out.println(s.getSubTensor(row, col));
    return s;
  }

}