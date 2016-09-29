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

package br.ufmg.dees.insane.util.linearalgebra;

import java.io.Serializable;
import java.util.Arrays;

/**
 * Represented tensors as matrix. The tensor representation follows.
<<<<<<< HEAD
 * <P>
 * 
 * Second order: Tij
 * <P>
 * <P>
 * [ t11 t12 t13 ] 
 * [ t21 t22 t23 ] 
 * [ t31 t32 t33 ]
 * <P>
 * Third order: Tijk
 * <P>
 * <P>
 * [ t111 t112 t113 | t211 t212 t213 | t311 t312 t313 ]
 * [ t121 t122 t123 | t221 t222 t223 | t321 t322 t323 ]
 * [ t131 t132 t133 | t231 t232 t233 | t331 t332 t333 ]
 * <P>
 * Fourth order: Tijkl
 * <P>
 * <P>
 * [ t1111 t1112 t1113 | t1211 t1212 t1213 | t1311 t1312 t1313 ]
 * [ t1121 t1122 t1123 | t1221 t1222 t1223 | t1321 t1322 t1323 ]
 * [ t1131 t1132 t1133 | t1231 t1232 t1233 | t1331 t1332 t1333 ]
 * [-------------------|-------------------|-------------------]
 * [ t2111 t2112 t2113 | t2211 t2212 t2213 | t2311 t2312 t2313 ]
 * [ t2121 t2122 t2123 | t2221 t2222 t2223 | t2321 t2322 t2323 ]
 * [ t2131 t2132 t2133 | t2231 t2232 t2233 | t2331 t2332 t2333 ]
 * [-------------------|-------------------|-------------------]
 * [ t3111 t3112 t3113 | t3211 t3212 t3213 | t3311 t3312 t3313 ]
 * [ t3121 t3122 t3123 | t3221 t3222 t3223 | t3321 t3322 t3323 ]
 * [ t3131 t3132 t3133 | t3231 t3232 t3233 | t3331 t3332 t3333 ]
 * <P>
 * Row and column numbering begins with zero. In the operations with tensors,
 * the indices of the first tensor are ijkl and the indices of the second tensor
 * are mnop.
 * <P>
=======
 * 
 * <P>Second order:<br> 
 * Tij<br>
 * [ t11 t12 t13 ]<br>
 * [ t21 t22 t23 ]<br>
 * [ t31 t32 t33 ]<br>
 * 
 * <P>Third order: 
 * Tijk<br>
 * [ t111 t112 t113 | t211 t212 t213 | t311 t312 t313 ]<br>
 * [ t121 t122 t123 | t221 t222 t223 | t321 t322 t323 ]<br>
 * [ t131 t132 t133 | t231 t232 t233 | t331 t332 t333 ]<br>
 * 
 * <P>Fourth order:
 * Tijkl<br>
 * [ t1111 t1112 t1113 | t1211 t1212 t1213 | t1311 t1312 t1313 ]<br>
 * [ t1121 t1122 t1123 | t1221 t1222 t1223 | t1321 t1322 t1323 ]<br>
 * [ t1131 t1132 t1133 | t1231 t1232 t1233 | t1331 t1332 t1333 ]<br>
 * [-------------------|-------------------|-------------------]<br>
 * [ t2111 t2112 t2113 | t2211 t2212 t2213 | t2311 t2312 t2313 ]<br>
 * [ t2121 t2122 t2123 | t2221 t2222 t2223 | t2321 t2322 t2323 ]<br>
 * [ t2131 t2132 t2133 | t2231 t2232 t2233 | t2331 t2332 t2333 ]<br>
 * [-------------------|-------------------|-------------------]<br>
 * [ t3111 t3112 t3113 | t3211 t3212 t3213 | t3311 t3312 t3313 ]<br>
 * [ t3121 t3122 t3123 | t3221 t3222 t3223 | t3321 t3322 t3323 ]<br>
 * [ t3131 t3132 t3133 | t3231 t3232 t3233 | t3331 t3332 t3333 ]<br>
 * 
 * <P>Row and column numbering begins with zero. In the operations with tensors,
 * the indices of the first tensor are ijkl and the indices of the second tensor
 * are mnop.
>>>>>>> refs/heads/style
 * 
 * @author Jamile Fuina, Samuel Penna, Anderson Renato Vobornik Wolenski
 * @since 22/04/2008
 * @version 27/11/2012, last modification april 2016
 */
public class Tensor implements Serializable {

  private static final long serialVersionUID = 1L;
  private int order;
  private IMatrix tensor;

  /**
   * Defines the range of variation of each index. It is an array with a number
   * of elements equal to the order of the tensor.
   */
  // private int dimension = 3;
  private int[] dimension;

  //////////////////////////////////////////////////////////////////////////////////////////
  /*
   * CONSTRUCTORS
   */
  //////////////////////////////////////////////////////////////////////////////////////////

  /**
   * Constructs a new Tensor and copies the initial values from the parameter
   * tensor.
   * 
   * @param tensor
   *          the source of the initial values of the new Tensor
   */
  public Tensor(Tensor tensor) {
    this.setOrder(tensor.getOrder());
    this.setDimension(tensor.getDimension());
    this.initTensor(tensor.getOrder(), tensor.getDimension());
    this.tensor = new IMatrix(tensor.getTensor());
  }

  /**
   * Constructs a new Tensor with the indicated order.
   * 
   * @param order
   *          the order of the constructed tensor.
   */
  public Tensor(int order) {
    this.setOrder(order);
    this.initTensor(order);
  }

  /**
   * Constructs a zero order Tensor with the parameter value.
   * 
   * @param t0
   *          the element of the constructed tensor.
   */
  public Tensor(double t0) {
    this.initTensor(0);
    this.tensor.setElement(0, 0, t0);
  }

  /**
   * Constructs a new Tensor with the indicated order.
   * 
   * @param order
   *          the order of the constructed tensor.
   */
  private void initTensor(int order) {

    int[] dim;

    switch (order) {
<<<<<<< HEAD
    case 0:
      this.tensor = new IMatrix(1, 1);
      dim = new int[1];
      dim[0] = 1;
      this.setDimension(dim);
      break;
    case 1:
      this.tensor = new IMatrix(3, 1);
      dim = new int[1];
      dim[0] = 3;
      this.setDimension(dim);
      break;
    case 2:
      this.tensor = new IMatrix(3, 3);
      dim = new int[2];
      dim[0] = 3;
      dim[1] = 3;
      this.setDimension(dim);
      break;
    case 3:
      this.tensor = new IMatrix(3, 9);
      dim = new int[3];
      dim[0] = 3;
      dim[1] = 3;
      dim[2] = 3;
      this.setDimension(dim);
      break;
    case 4:
      this.tensor = new IMatrix(9, 9);
      dim = new int[4];
      dim[0] = 3;
      dim[1] = 3;
      dim[2] = 3;
      dim[3] = 3;
      this.setDimension(dim);
      break;
    case 5:
      this.tensor = new IMatrix(9, 27);
      dim = new int[5];
      dim[0] = 3;
      dim[1] = 3;
      dim[2] = 3;
      dim[3] = 3;
      dim[4] = 3;
      this.setDimension(dim);
      break;
    case 6:
      this.tensor = new IMatrix(27, 27);
      dim = new int[6];
      dim[0] = 3;
      dim[1] = 3;
      dim[2] = 3;
      dim[3] = 3;
      dim[4] = 3;
      dim[5] = 3;
      this.setDimension(dim);
      break;
    default:
      break;
    }
  }

  /**
   * Constructs a new Tensor with the indicated order and dimension.
   * 
   * @param order
   *          the order of the constructed tensor
   * @param dim
   *          the dimension of this tensor
   */
  public Tensor(int order, int dim) {
    this.setOrder(order);
    // this.setDimension(dim);
    this.initTensor(order, dim);
  }

  /**
   * Constructs a new tensor with the indicated order and dimension.
   * 
   * @param order
   *          the order of the constructed tensor, that informs the number of
   *          indexes
   * @param dimension
   *          the dimension of the constructed tensor, that informs the range of
   *          variation of each index
   */
  private void initTensor(int order, int dimension) {

    int[] dim;

    switch (order) {
    case 0:
      this.tensor = new IMatrix(1, 1);
      dim = new int[1];
      dim[0] = 1;
      this.setDimension(dim);
      break;
    case 1:
      this.tensor = new IMatrix(dimension, 1);
      dim = new int[1];
      dim[0] = dimension;
      this.setDimension(dim);
      break;
    case 2:
      this.tensor = new IMatrix(dimension, dimension);
      dim = new int[2];
      dim[0] = dimension;
      dim[1] = dimension;
      this.setDimension(dim);
      break;
    case 3:
      this.tensor = new IMatrix(dimension, dimension * dimension);
      dim = new int[3];
      dim[0] = dimension;
      dim[1] = dimension;
      dim[2] = dimension;
      this.setDimension(dim);
      break;
    case 4:
      this.tensor = new IMatrix(dimension * dimension, dimension * dimension);
      dim = new int[4];
      dim[0] = dimension;
      dim[1] = dimension;
      dim[2] = dimension;
      dim[3] = dimension;
      this.setDimension(dim);
      break;
    case 5:
      this.tensor = new IMatrix(dimension * dimension, dimension * dimension * dimension);
      dim = new int[5];
      dim[0] = dimension;
      dim[1] = dimension;
      dim[2] = dimension;
      dim[3] = dimension;
      dim[4] = dimension;
      this.setDimension(dim);
      break;
    case 6:
      this.tensor = new IMatrix(dimension * dimension * dimension, dimension * dimension * dimension);
      dim = new int[6];
      dim[0] = dimension;
      dim[1] = dimension;
      dim[2] = dimension;
      dim[3] = dimension;
      dim[4] = dimension;
      dim[5] = dimension;
      this.setDimension(dim);
      break;
    default:
      break;
    }
  }

  /**
   * Constructs a new tensor with the indicated order and set of dimensions, one
   * for each index.
   * 
   * @param order
   *          The order of this tensor.
   * @param dimension
   *          The array of dimensions.
   */
  public Tensor(int order, int[] dimension) {
    this.setOrder(order);
    this.setDimension(dimension);
    this.initTensor(order, dimension);
  }

  /**
   * Constructs a new tensor with the indicated order and set of dimensions, one
   * for each index.
   * 
   * @param order
   *          The order of the constructed tensor, that informs the number of
   *          indexes
   * @param dimension
   *          The array of dimensions of the constructed tensor, that informs
   *          the range of variation of each index
   */
  private void initTensor(int order, int[] dimension) {

    // Dimension of the first index.
    int dimI;
    // Dimension of the second index.
    int dimJ;
    // Dimension of the third index.
    int dimK;
    // Dimension of the fourth index.
    int dimL;
    // Dimension of the fifth index.
    int dimM;
    // Dimension of the sixth index.
    int dimN;

    switch (order) {
    case 0:
      this.tensor = new IMatrix(1, 1);
      break;
    case 1:
      dimI = dimension[0];
      this.tensor = new IMatrix(dimI, 1);
      break;
    case 2:
      dimI = dimension[0];
      dimJ = dimension[1];
      this.tensor = new IMatrix(dimI, dimJ);
      break;
    case 3: // Aijk
      dimI = dimension[0];
      dimJ = dimension[1];
      dimK = dimension[2];
      this.tensor = new IMatrix(dimJ, dimI * dimK);
      break;
    case 4: // Aijkl
      dimI = dimension[0];
      dimJ = dimension[1];
      dimK = dimension[2];
      dimL = dimension[3];
      this.tensor = new IMatrix(dimI * dimK, dimJ * dimL);
      break;
    case 5: // Aijklm
      dimI = dimension[0];
      dimJ = dimension[1];
      dimK = dimension[2];
      dimL = dimension[3];
      dimM = dimension[4];
      this.tensor = new IMatrix(dimJ * dimL, dimK * dimM * dimI);
      break;
    case 6: // Aijklmn
      dimI = dimension[0];
      dimJ = dimension[1];
      dimK = dimension[2];
      dimL = dimension[3];
      dimM = dimension[4];
      dimN = dimension[5];
      this.tensor = new IMatrix(dimI * dimK * dimM, dimJ * dimL * dimN);
      break;
    default:
      break;
    }
  }

  //////////////////////////////////////////////////////////////////////////////////////////
  /*
   * TOTAL CONTRACTION OPERATIONS
   */
  //////////////////////////////////////////////////////////////////////////////////////////

  /**
   * Returns the contractions between this first order tensor with another first
   * order tensor C = Ai Bi resulting in a zero order tensor.
   * 
   * The Unit Testing was performed in this method. (5-OK!!!!) Its method is
   * equal the method iDOTi
   * 
   * @param b
   *          The first order tensor.
   * @return The zero order tensor.
   */
  public Tensor iDOTi(Tensor b) {
    return this.iDOTi(this, b);
    // int dimI = this.getDimension()[0];
    // Tensor t = new Tensor(0, dimI);
    // double c = 0;
    // for (int i = 1; i < dimI + 1; i++) {
    // c += this.getValue(i) * b.getValue(i);
    // }
    // t.setValue(c);
    // return t;
  }
  // public Tensor iDOTi(Tensor t1) {
  // Tensor t0 = new Tensor(0);
  // double value = 0.0;
  // for (int p = 1; p <= 3; p++) {
  // value += this.getValue(p) * t1.getValue(p);
  // }
  // t0.setValue(value);
  // return t0;
  // }

  /**
   * Performs the tensor contraction C = Ai Bi. The Unit Testing was performed
   * in this method.
   * 
   * @param a
   *          a first order tensor
   * @param b
   *          a first order tensor
   * @return a zero order tensor
   */
  public Tensor iDOTi(Tensor a, Tensor b) {
    int dimI = a.getDimension()[0];
    Tensor t = new Tensor(Math.abs(a.getOrder() - b.getOrder()), dimI);
    double c = 0;
    for (int i = 1; i < dimI + 1; i++) {
      c += a.getValue(i) * b.getValue(i);
    }
    t.setValue(c);
    return t;
  }

  /**
   * Performs the tensor contraction Cj = Ai Bij, where A is this tensor. The
   * Unit Testing was performed in this method.
   * 
   * @param b
   *          a second order tensor
   * @return a first order tensor
   */
  public Tensor iDOTij(Tensor b) {
    return this.iDOTij(this, b);
    // int dimI = b.getDimension()[0];
    // int dimJ = b.getDimension()[1];
    // int[] dim = {dimJ};
    // Tensor t = new Tensor(1, dim);
    // for (int j = 1; j < dimJ + 1; j++) {
    // double c = 0;
    // for (int i = 1; i < dimI + 1; i++) {
    // c += this.getValue(i) * b.getValue(i, j);
    // }
    // t.setValue(j, c);
    // }
    // return t;
  }

  /**
   * Performs the tensor contraction Cj = Ai Bij. The Unit Testing was performed
   * in this method.
   * 
   * @param a
   *          a first order tensor
   * @param b
   *          a second order tensor
   * @return a first order tensor
   */
  public Tensor iDOTij(Tensor a, Tensor b) {
    int dimI = b.getDimension()[0];
    int dimJ = b.getDimension()[1];
    int[] dim = { dimJ };
    Tensor t = new Tensor(1, dim);
    for (int j = 1; j < dimJ + 1; j++) {
      double c = 0;
      for (int i = 1; i < dimI + 1; i++) {
        c += a.getValue(i) * b.getValue(i, j);
      }
      t.setValue(j, c);
    }
    return t;
  }

  /**
   * Returns the scalar product of a first order tensor (this) with another one
   * of third order Cjk = Ai Bijk resulting in a second order tensor.
   * 
   * @param b
   *          The third order tensor.
   * @return the second order tensor.
   */
  public Tensor iDOTijk(Tensor b) {
    return this.iDOTijk(this, b);
    // int dimI = b.getDimension()[0];
    // int dimJ = b.getDimension()[1];
    // int dimK = b.getDimension()[2];
    // int[] dim = {dimJ, dimK};
    // Tensor t = new Tensor(2, dim);
    // for (int j = 1; j < dimJ + 1; j++) {
    // for (int k = 1; k < dimK + 1; k++) {
    // double c = 0;
    // for (int i = 1; i < dimI + 1; i++) {
    // c += this.getValue(i) * b.getValue(i, j, k);
    // }
    // t.setValue(j, k, c);
    // }
    // }
    // return t;
  }

  /**
   * Performs the tensor contraction Cjk = Ai Bijk. The Unit Testing was
   * performed in this method.
   * 
   * @param a
   *          a first order tensor
   * @param b
   *          a second order tensor
   * @return a second order tensor
   */
  public Tensor iDOTijk(Tensor a, Tensor b) {
    int dimI = b.getDimension()[0];
    int dimJ = b.getDimension()[1];
    int dimK = b.getDimension()[2];
    int[] dim = { dimJ, dimK };
    Tensor t = new Tensor(2, dim);
    for (int j = 1; j < dimJ + 1; j++) {
      for (int k = 1; k < dimK + 1; k++) {
        double c = 0;
        for (int i = 1; i < dimI + 1; i++) {
          c += a.getValue(i) * b.getValue(i, j, k);
        }
        t.setValue(j, k, c);
      }
    }
    return t;
  }

  /**
   * Returns the scalar product of this first order tensor with another one of
   * fourth order Cjkl = Ai Bijkl resulting in a third order tensor.
   * 
   * @param b
   *          The fourth order tensor.
   * @return the third order tensor.
   */
  public Tensor iDOTijkl(Tensor b) {
    return this.iDOTijkl(this, b);
    // int dim = this.getDimension();
    // Tensor t = new Tensor(Math.abs(this.getOrder() - b.getOrder()), dim);
    // for (int j = 1; j < dim + 1; j++) {
    // for (int k = 1; k < dim + 1; k++) {
    // for (int l = 1; l < dim + 1; l++) {
    // double c = 0;
    // for (int i = 1; i < dim + 1; i++) {
    // c += this.getValue(i) * b.getValue(i, j, k, l);
    // }
    // t.setValue(j, k, l, c);
    // }
    // }
    // }
    // return t;
  }
  // public Tensor iDOTimno(Tensor m1, Tensor m2) {
  // IMatrix a = new IMatrix(3, 9);
  // a.setElement(0, 0, m1.getElement(0, 0));
  // a.setElement(1, 1, m1.getElement(0, 0));
  // a.setElement(2, 2, m1.getElement(0, 0));
  // a.setElement(0, 3, m1.getElement(1, 0));
  // a.setElement(1, 4, m1.getElement(1, 0));
  // a.setElement(2, 5, m1.getElement(1, 0));
  // a.setElement(0, 6, m1.getElement(2, 0));
  // a.setElement(1, 7, m1.getElement(2, 0));
  // a.setElement(2, 8, m1.getElement(2, 0));
  // IMatrix b = new IMatrix(m2.getTensor());
  // IMatrix ab = new IMatrix(3, 9);
  // ab.mul(a, b);
  // return this.toTensor(ab);
  // }

  /**
   * Performs the tensor contraction Cjkl = Ai Bijkl. The Unit Testing was
   * performed in this method.
   * 
   * @param a
   *          a first order tensor
   * @param b
   *          a fourth order tensor
   * @return a third order tensor
   */
  public Tensor iDOTijkl(Tensor a, Tensor b) {
    int dimI = b.getDimension()[0];
    int dimJ = b.getDimension()[1];
    int dimK = b.getDimension()[2];
    int dimL = b.getDimension()[3];
    int[] dim = { dimJ, dimK, dimL };
    Tensor t = new Tensor(3, dim);
    for (int j = 1; j < dimJ + 1; j++) {
      for (int k = 1; k < dimK + 1; k++) {
        for (int l = 1; l < dimL + 1; l++) {
          double c = 0;
          for (int i = 1; i < dimI + 1; i++) {
            c += a.getValue(i) * b.getValue(i, j, k, l);
          }
          t.setValue(j, k, l, c);
        }
      }
    }
    return t;
  }

  /**
   * Returns the scalar product of this second order tensor with another one of
   * first order Ci = Aij Bj resulting in a first order tensor.
   * 
   * @param b
   *          The first order tensor.
   * @return the first order tensor.
   */
  public Tensor ijDOTj(Tensor b) {
    return this.ijDOTj(this, b);
    // int dim = this.getDimension();
    // Tensor t = new Tensor(Math.abs(this.getOrder() - b.getOrder()), dim);
    // for (int i = 1; i < dim + 1; i++) {
    // double c = 0;
    // for (int j = 1; j < dim + 1; j++) {
    // c += this.getValue(i, j) * b.getValue(j);
    // }
    // t.setValue(i, c);
    // }
    // return t;
  }

  /**
   * Performs the tensor contraction Ci = Aij Bj. The Unit Testing was performed
   * in this method.
   * 
   * @param a
   *          a second order tensor
   * @param b
   *          a first order tensor
   * @return a first order tensor
   */
  public Tensor ijDOTj(Tensor a, Tensor b) {
    int dimI = a.getDimension()[0];
    int dimJ = a.getDimension()[1];
    int[] dim = { dimI };
    Tensor t = new Tensor(1, dim);
    for (int i = 1; i < dimI + 1; i++) {
      double c = 0;
      for (int j = 1; j < dimJ + 1; j++) {
        c += a.getValue(i, j) * b.getValue(j);
      }
      t.setValue(i, c);
    }
    return t;
  }

  /**
   * Returns the scalar product of a second order tensor (this) with another one
   * of second order C = Aij Bij resulting in a zero order tensor.
   * 
   * @param b
   *          The second order tensor.
   * @return the zero order tensor.
   */
  public Tensor ijDOTij(Tensor b) {
    return this.ijDOTij(this, b);
    // int dim = this.getDimension();
    // Tensor t = new Tensor(Math.abs(this.getOrder() - b.getOrder()), dim);
    // double c = 0;
    // for (int i = 1; i < dim + 1; i++) {
    // for (int j = 1; j < dim + 1; j++) {
    // c += this.getValue(i, j) * b.getValue(i, j);
    // }
    // }
    // t.setValue(c);
    // return t;
  }

  /**
   * Performs the tensor contraction C = Aij Bij. The Unit Testing was performed
   * in this method.
   * 
   * @param a
   *          a second order tensor
   * @param b
   *          a second order tensor
   * @return a zero order tensor
   */
  public Tensor ijDOTij(Tensor a, Tensor b) {
    int dimI = a.getDimension()[0];
    int dimJ = a.getDimension()[1];
    int[] dim = { 1 };
    Tensor t = new Tensor(0, dim);
    double c = 0;
    for (int i = 1; i < dimI + 1; i++) {
      for (int j = 1; j < dimJ + 1; j++) {
        c += a.getValue(i, j) * b.getValue(i, j);
      }
    }
    t.setValue(c);
    return t;
  }

  /**
   * Performs the tensor contraction Ck = Aij Bijk, where Aij is this tensor The
   * Unit Testing was performed in this method.
   * 
   * @param b
   *          a third order tensor
   * @return a first order tensor
   */
  public Tensor ijDOTijk(Tensor b) {
    return this.ijDOTijk(this, b);
    // int dim = this.getDimension();
    // Tensor t = new Tensor(Math.abs(this.getOrder() - b.getOrder()), dim);
    // for (int k = 1; k < dim + 1; k++) {
    // double c = 0;
    // for (int i = 1; i < dim + 1; i++) {
    // for (int j = 1; j < dim + 1; j++) {
    // c += this.getValue(i, j) * b.getValue(i, j, k);
    // }
    // }
    // t.setValue(k, c);
    // }
    // return t;
  }

  /**
   * Performs the tensor contraction Ck = Aij Bijk. The Unit Testing was
   * performed in this method.
   * 
   * @param a
   *          a second order tensor
   * @param b
   *          a third order tensor
   * @return a first order tensor
   */
  public Tensor ijDOTijk(Tensor a, Tensor b) {
    int dimI = b.getDimension()[0];
    int dimJ = b.getDimension()[1];
    int dimK = b.getDimension()[2];
    int[] dim = { dimK };
    Tensor t = new Tensor(1, dim);
    for (int k = 1; k < dimK + 1; k++) {
      double c = 0;
      for (int i = 1; i < dimI + 1; i++) {
        for (int j = 1; j < dimJ + 1; j++) {
          c += a.getValue(i, j) * b.getValue(i, j, k);
        }
      }
      t.setValue(k, c);
    }
    return t;
  }

  /**
   * Performs the tensor contraction Ckl = Aij Bijkl, where Aij is this tensor.
   * The Unit Testing was performed in this method.
   * 
   * @param b
   *          a fourth order tensor
   * @return a third order tensor
   */
  public Tensor ijDOTijkl(Tensor b) {
    return this.ijDOTijkl(this, b);
    // int dim = this.getDimension();
    // Tensor t = new Tensor(Math.abs(this.getOrder() - b.getOrder()), dim);
    // for (int k = 1; k < dim + 1; k++) {
    // for (int l = 1; l < dim + 1; l++) {
    // double c = 0;
    // for (int i = 1; i < dim + 1; i++) {
    // for (int j = 1; j < dim + 1; j++) {
    // c += this.getValue(i, j) * b.getValue(i, j, k, l);
    // }
    // }
    // t.setValue(k, l, c);
    // }
    // }
    // return t;
  }

  /**
   * Performs the tensor contraction Ckl = Aij Bijkl. The Unit Testing was
   * performed in this method.
   * 
   * @param a
   *          a second order tensor
   * @param b
   *          a fourth order tensor
   * @return a third order tensor
   */
  public Tensor ijDOTijkl(Tensor a, Tensor b) {
    int dimI = b.getDimension()[0];
    int dimJ = b.getDimension()[1];
    int dimK = b.getDimension()[2];
    int dimL = b.getDimension()[3];
    int[] dim = { dimK, dimL };
    Tensor t = new Tensor(2, dim);
    for (int k = 1; k < dimK + 1; k++) {
      for (int l = 1; l < dimL + 1; l++) {
        double c = 0;
        for (int i = 1; i < dimI + 1; i++) {
          for (int j = 1; j < dimJ + 1; j++) {
            c += a.getValue(i, j) * b.getValue(i, j, k, l);
          }
        }
        t.setValue(k, l, c);
      }
    }
    return t;
  }

  /**
   * This method return the result of a dot product between this second order
   * tensor and a sixth order tensor Rijkl = Pnm x Qnmijkl resulting in a fourth
   * order tensor.
   * 
   * @param b
   *          a sixth order tensor.
   * @return a sixth order tensor.
   */
  public Tensor nmDOTnmijkl(Tensor b) {
    return this.nmDOTnmijkl(this, b);
    // Tensor r = new Tensor(4);
    // int p = 0;
    // int q = 0;
    // for (int n = 0; n < 9; n++) {
    // p = n;
    // for (int m = 0; m < 9; m++) {
    // q = m;
    // for (int i = 0; i < 3; i++) {
    // for (int j = 0; j < 3; j++) {
    // double aux1 = r.getElement(n, m);
    // double aux2 = this.getElement(i, j);
    // double aux3 = m2.getElement(p, q);
    // r.setElement(n, m, aux1 + aux2 * aux3);
    // q += 9;
    // }
    // p += 9;
    // q = m;
    // }
    // p = n;
    // }
    // p = 0;
    // }
    // return r;
  }

  /**
   * Returns the dot product between a second order tensor and a sixth order
   * tensor Cijkl = Anm Bnmijkl reusulting in a fourth ordert tensor.
   * 
   * @param a
   *          The second order tensor
   * @param b
   *          The sixth order tensor
   * @return A fourth order tensor
   */
  public Tensor nmDOTnmijkl(Tensor a, Tensor b) {

    int dimN = b.getDimension()[0];
    int dimM = b.getDimension()[1];
    int dimI = b.getDimension()[2];
    int dimJ = b.getDimension()[3];
    int dimK = b.getDimension()[4];
    int dimL = b.getDimension()[5];

    int[] dim = { dimI, dimJ, dimK, dimL };

    Tensor r = new Tensor(4, dim);

    for (int i = 1; i < dimI + 1; i++) {
      for (int j = 1; j < dimJ + 1; j++) {
        for (int k = 1; k < dimK + 1; k++) {
          for (int l = 1; l < dimL + 1; l++) {
            double c = 0;
            for (int n = 1; n < dimN + 1; n++) {
              for (int m = 1; m < dimM + 1; m++) {
                c += a.getValue(n, m) * b.getValue(n, m, i, j, k, l);
              }
            }
            r.setValue(i, j, k, l, c);
          }
        }
      }
    }

    return r;

  }

  /**
   * Performs the tensor contraction Cij = Aijk Bk, where Aijk is this tensor.
   * The Unit Testing was performed in this method.
   * 
   * @param b
   *          a first order tensor
   * @return a second order tensor
   */
  public Tensor ijkDOTk(Tensor b) {
    return this.ijkDOTk(this, b);
    // int dim = this.getDimension();
    // Tensor t = new Tensor(Math.abs(this.getOrder() - b.getOrder()), dim);
    // for (int i = 1; i < dim + 1; i++) {
    // for (int j = 1; j < dim + 1; j++) {
    // double c = 0;
    // for (int k = 1; k < dim + 1; k++) {
    // c += this.getValue(i, j, k) * b.getValue(k);
    // }
    // t.setValue(i, j, c);
    // }
    // }
    // return t;
  }

  /**
   * Performs the tensor contraction Cij = Aijk Bk. The Unit Testing was
   * performed in this method.
   * 
   * @param a
   *          a third order tensor
   * @param b
   *          a first order tensor
   * @return a second order tensor
   */
  public Tensor ijkDOTk(Tensor a, Tensor b) {
    int dimI = a.getDimension()[0];
    int dimJ = a.getDimension()[1];
    int dimK = a.getDimension()[2];
    int[] dim = { dimI, dimJ };
    Tensor t = new Tensor(2, dim);
    for (int i = 1; i < dimI + 1; i++) {
      for (int j = 1; j < dimJ + 1; j++) {
        double c = 0;
        for (int k = 1; k < dimK + 1; k++) {
          c += a.getValue(i, j, k) * b.getValue(k);
        }
        t.setValue(i, j, c);
      }
    }
    return t;
  }

  /**
   * Performs the tensor contraction Ci = Aijk Bjk, where Aijk is this tensor.
   * The Unit Testing was performed in this method.
   * 
   * @param b
   *          a second order tensor
   * @return a first order tensor
   */
  public Tensor ijkDOTjk(Tensor b) {
    return this.ijkDOTjk(this, b);
    // int dim = this.getDimension();
    // Tensor t = new Tensor(Math.abs(this.getOrder() - b.getOrder()), dim);
    // for (int i = 1; i < dim + 1; i++) {
    // double c = 0;
    // for (int j = 1; j < dim + 1; j++) {
    // for (int k = 1; k < dim + 1; k++) {
    // c += this.getValue(i, j, k) * b.getValue(j, k);
    // }
    // }
    // t.setValue(i, c);
    // }
    // return t;
  }

  /**
   * Performs the tensor contraction Ci = Aijk Bjk. The Unit Testing was
   * performed in this method.
   * 
   * @param a
   *          a third order tensor
   * @param b
   *          a second order tensor
   * @return a first order tensor
   */
  public Tensor ijkDOTjk(Tensor a, Tensor b) {
    int dimI = a.getDimension()[0];
    int dimJ = a.getDimension()[1];
    int dimK = a.getDimension()[2];
    int[] dim = { dimI };
    Tensor t = new Tensor(1, dim);
    for (int i = 1; i < dimI + 1; i++) {
      double c = 0;
      for (int j = 1; j < dimJ + 1; j++) {
        for (int k = 1; k < dimK + 1; k++) {
          c += a.getValue(i, j, k) * b.getValue(j, k);
        }
      }
      t.setValue(i, c);
    }
    return t;
  }

  /**
   * Performs the tensor product C = Aijk Bijk, where Aijk is this tensor. The
   * Unit Testing was performed in this method.
   * 
   * @param b
   *          a third order tensor
   * @return a zero order tensor
   */
  public Tensor ijkDOTijk(Tensor b) {
    return this.ijkDOTijk(this, b);
    // int dim = this.getDimension();
    // Tensor t = new Tensor(Math.abs(this.getOrder() - b.getOrder()), dim);
    // double c = 0;
    // for (int i = 1; i < dim + 1; i++) {
    // for (int j = 1; j < dim + 1; j++) {
    // for (int k = 1; k < dim + 1; k++) {
    // c += this.getValue(i, j, k) * b.getValue(i, j, k);
    // }
    // }
    // }
    // t.setValue(c);
    // return t;
  }

  /**
   * Performs the tensor product C = Aijk Bijk. The Unit Testing was performed
   * in this method.
   * 
   * @param a
   *          a third order tensor
   * @param b
   *          a third order tensor
   * @return a zero order tensor
   */
  public Tensor ijkDOTijk(Tensor a, Tensor b) {
    int dimI = a.getDimension()[0];
    int dimJ = a.getDimension()[1];
    int dimK = a.getDimension()[2];
    int[] dim = { 1 };
    Tensor t = new Tensor(0, dim);
    double c = 0;
    for (int i = 1; i < dimI + 1; i++) {
      for (int j = 1; j < dimJ + 1; j++) {
        for (int k = 1; k < dimK + 1; k++) {
          c += a.getValue(i, j, k) * b.getValue(i, j, k);
        }
      }
    }
    t.setValue(c);
    return t;
  }

  /**
   * Performs the tensor contraction Cl = Aijk Bijkl, where Aijk is this tensor.
   * The Unit Testing was performed in this method.
   * 
   * @param b
   *          a fourth order tensor
   * @return a first order tensor
   */
  public Tensor ijkDOTijkl(Tensor b) {
    return this.ijkDOTijkl(this, b);
    // int dim = this.getDimension();
    // Tensor t = new Tensor(Math.abs(this.getOrder() - b.getOrder()), dim);
    // for (int l = 1; l < dim + 1; l++) {
    // double c = 0;
    // for (int i = 1; i < dim + 1; i++) {
    // for (int j = 1; j < dim + 1; j++) {
    // for (int k = 1; k < dim + 1; k++) {
    // c += this.getValue(i, j, k) * b.getValue(i, j, k, l);
    // }
    // }
    // }
    // t.setValue(l, c);
    // }
    // return t;
  }

  /**
   * Performs the tensor contraction Cl = Aijk Bijkl. The Unit Testing was
   * performed in this method.
   * 
   * @param a
   *          a third order tensor
   * @param b
   *          a fourth order tensor
   * @return a first order tensor
   */
  public Tensor ijkDOTijkl(Tensor a, Tensor b) {
    int dimI = b.getDimension()[0];
    int dimJ = b.getDimension()[1];
    int dimK = b.getDimension()[2];
    int dimL = b.getDimension()[3];
    int[] dim = { dimL };
    Tensor t = new Tensor(1, dim);
    for (int l = 1; l < dimL + 1; l++) {
      double c = 0;
      for (int i = 1; i < dimI + 1; i++) {
        for (int j = 1; j < dimJ + 1; j++) {
          for (int k = 1; k < dimK + 1; k++) {
            c += a.getValue(i, j, k) * b.getValue(i, j, k, l);
          }
        }
      }
      t.setValue(l, c);
    }
    return t;
  }

  /**
   * Returns the contractions between this fourth order tensor with another
   * first order tensor Cijk = Aijkl Cl resulting in a TRANSPOSED third order
   * tensor.
   * 
   * The Unit Testing was performed in this method. (4-OK!!!!)
   * 
   * @param t1
   *          The first order tensor.
   * @return The transpose third order tensor.
   */
  public Tensor ijklDOT2l(Tensor t1) {
    Tensor t3 = new Tensor(3);
    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        for (int k = 1; k <= 3; k++) {
          double value = 0.0;
          for (int l = 1; l <= 3; l++) {
            value += this.getValue(i, j, k, l) * t1.getValue(l);
          }
          t3.setValue(k, i, j, value);
        }
      }
    }
    return t3;
  }

  /**
   * Returns the scalar product of this fourth order tensor with another one of
   * first order Cijk = Aijkl Cl resulting in a third order tensor.
   * 
   * @param b
   *          The first order tensor.
   * @return the third order tensor.
   */
  public Tensor ijklDOTl(Tensor b) {
    return this.ijklDOTl(this, b);
  }

  /**
   * Returns the scalar product of a fourth order tensor with another one of
   * first order Cijk = Aijkl Cl resulting in a third order tensor.
   * 
   * @param a
   *          The fourth order tensor.
   * @param b
   *          The first order tensor.
   * @return the third order tensor.
   */
  public Tensor ijklDOTl(Tensor a, Tensor b) {
    int dimI = a.getDimension()[0];
    int dimJ = a.getDimension()[1];
    int dimK = a.getDimension()[2];
    int dimL = a.getDimension()[3];
    int[] dim = { dimI, dimJ, dimK };
    Tensor t = new Tensor(3, dim);
    for (int i = 1; i < dimI + 1; i++) {
      for (int j = 1; j < dimJ + 1; j++) {
        for (int k = 1; k < dimK + 1; k++) {
          double c = 0;
          for (int l = 1; l < dimL + 1; l++) {
            c += a.getValue(i, j, k, l) * b.getValue(l);
          }
          t.setValue(i, j, k, c);
        }
      }
    }
    return t;
  }

  /**
   * Returns the scalar product of a fourth order tensor with another one of
   * second order Cij = Aijkl Bkl resulting in a second order tensor.
   * 
   * @param b
   *          The second third order tensor.
   * @return The second order tensor.
   */
  public Tensor ijklDOTkl(Tensor b) {
    return this.ijklDOTkl(this, b);
    // int dim = this.getDimension();
    // Tensor t = new Tensor(Math.abs(this.getOrder() - b.getOrder()), dim);
    // for (int i = 1; i < dim + 1; i++) {
    // for (int j = 1; j < dim + 1; j++) {
    // double c = 0;
    // for (int k = 1; k < dim + 1; k++) {
    // for (int l = 1; l < dim + 1; l++) {
    // c += this.getValue(i, j, k, l) * b.getValue(k, l);
    // }
    // }
    // t.setValue(i, j, c);
    // }
    // }
    // return t;
  }

  /**
   * Performs the tensor contraction Cij = Aijkl Bkl. The Unit Testing was
   * performed in this method.
   * 
   * @param a
   *          a fourth order tensor
   * @param b
   *          a second order tensor
   * @return a second order tensor
   */
  public Tensor ijklDOTkl(Tensor a, Tensor b) {
    int dimI = a.getDimension()[0];
    int dimJ = a.getDimension()[1];
    int dimK = a.getDimension()[2];
    int dimL = a.getDimension()[3];
    int[] dim = { dimI, dimJ };
    Tensor t = new Tensor(2, dim);
    for (int i = 1; i < dimI + 1; i++) {
      for (int j = 1; j < dimJ + 1; j++) {
        double c = 0;
        for (int k = 1; k < dimK + 1; k++) {
          for (int l = 1; l < dimL + 1; l++) {
            c += a.getValue(i, j, k, l) * b.getValue(k, l);
          }
        }
        t.setValue(i, j, c);
      }
    }
    return t;
  }

  /**
   * Performs the tensor contraction Ci = Aijkl Bjkl, where Aijkl is this
   * tensor. The Unit Testing was performed in this method.
   * 
   * @param b
   *          a third order tensor
   * @return a first order tensor
   */
  public Tensor ijklDOTjkl(Tensor b) {
    return this.ijklDOTjkl(this, b);
    // int dim = this.getDimension();
    // Tensor t = new Tensor(Math.abs(this.getOrder() - b.getOrder()), dim);
    // for (int i = 1; i < dim + 1; i++) {
    // double c = 0;
    // for (int j = 1; j < dim + 1; j++) {
    // for (int k = 1; k < dim + 1; k++) {
    // for (int l = 1; l < dim + 1; l++) {
    // c += this.getValue(i, j, k, l) * b.getValue(j, k, l);
    // }
    // }
    // }
    // t.setValue(i, c);
    // }
    // return t;
  }

  /**
   * Performs the tensor contraction Ci = Aijkl Bjkl. The Unit Testing was
   * performed in this method.
   * 
   * @param a
   *          a fourth order tensor
   * @param b
   *          a third order tensor
   * @return a first order tensor
   */
  public Tensor ijklDOTjkl(Tensor a, Tensor b) {
    int dimI = a.getDimension()[0];
    int dimJ = a.getDimension()[1];
    int dimK = a.getDimension()[2];
    int dimL = a.getDimension()[3];
    int[] dim = { dimI };
    Tensor t = new Tensor(1, dim);
    for (int i = 1; i < dimI + 1; i++) {
      double c = 0;
      for (int j = 1; j < dimJ + 1; j++) {
        for (int k = 1; k < dimK + 1; k++) {
          for (int l = 1; l < dimL + 1; l++) {
            c += a.getValue(i, j, k, l) * b.getValue(j, k, l);
          }
        }
      }
      t.setValue(i, c);
    }
    return t;
  }

  /**
   * Performs the tensor contraction C = Aijkl Bijkl, where Aijkl is this
   * tensor. The Unit Testing was performed in this method.
   * 
   * @param b
   *          a fourth order tensor
   * @return a zero order tensor
   */
  public Tensor ijklDOTijkl(Tensor b) {
    return this.ijklDOTijkl(this, b);
    // int dim = this.getDimension();
    // Tensor t = new Tensor(Math.abs(this.getOrder() - b.getOrder()), dim);
    // double c = 0;
    // for (int i = 1; i < dim + 1; i++) {
    // for (int j = 1; j < dim + 1; j++) {
    // for (int k = 1; k < dim + 1; k++) {
    // for (int l = 1; l < dim + 1; l++) {
    // c += this.getValue(i, j, k, l) * b.getValue(i, j, k, l);
    // }
    // }
    // }
    // }
    // t.setValue(c);
    // return t;
  }

  /**
   * Performs the tensor contraction C = Aijkl Bijkl. The Unit Testing was
   * performed in this method.
   * 
   * @param a
   *          a fourth order tensor
   * @param b
   *          a fourth order tensor
   * @return a zero order tensor
   */
  public Tensor ijklDOTijkl(Tensor a, Tensor b) {
    int dimI = a.getDimension()[0];
    int dimJ = a.getDimension()[1];
    int dimK = a.getDimension()[2];
    int dimL = a.getDimension()[3];
    int[] dim = { 1 };
    Tensor t = new Tensor(0, dim);
    double c = 0;
    for (int i = 1; i < dimI + 1; i++) {
      for (int j = 1; j < dimJ + 1; j++) {
        for (int k = 1; k < dimK + 1; k++) {
          for (int l = 1; l < dimL + 1; l++) {
            c += a.getValue(i, j, k, l) * b.getValue(i, j, k, l);
          }
        }
      }
    }
    t.setValue(c);
    return t;
  }

  // END OF TOTAL CONTRACTIONS OPERATIONS
  //////////////////////////////////////////////////////////////////////////////////////////

  //////////////////////////////////////////////////////////////////////////////////////////
  /*
   * PARTIAL CONTRACTION OPERATIONS
   */
  //////////////////////////////////////////////////////////////////////////////////////////

  // TODO

  // END OF PARTIAL CONTRACTIONS OPERATIONS
  //////////////////////////////////////////////////////////////////////////////////////////

  //////////////////////////////////////////////////////////////////////////////////////////
  /*
   * TENSORIAL PRODUCTS
   */
  //////////////////////////////////////////////////////////////////////////////////////////

  // TODO

  /**
   * This method return the result of a product between two second order tensors
   * Cijkl = Aij x Bkl resulting in a fourth order tensor.
   * 
   * @param b
   *          The second order tensor.
   * @return The fourth order tensor.
   */
  public Tensor ijVECkl(Tensor b) {
    int dimI = this.getDimension()[0];
    int dimJ = this.getDimension()[1];
    int dimK = b.getDimension()[0];
    int dimL = b.getDimension()[1];
    int[] dim = { dimI, dimJ, dimK, dimL };

    Tensor t = new Tensor(4, dim);
    for (int i = 1; i < dimI + 1; i++) {
      for (int j = 1; j < dimJ + 1; j++) {
        for (int k = 1; k < dimK + 1; k++) {
          for (int l = 1; l < dimL + 1; l++) {
            t.setValue(i, j, k, l, this.getValue(i, j) * b.getValue(k, l));
          }
        }
      }
    }
    return t;
    // Tensor r = new Tensor(4);
    // for (int i = 1; i <= 3; i++) {
    // for (int j = 1; j <= 3; j++) {
    // for (int k = 1; k <= 3; k++) {
    // for (int l = 1; l <= 3; l++) {
    // double value = this.getValue(i, j) * m2.getValue(k, l);
    // r.setValue(i, j, k, l, value);
    // }
    // }
    // }
    // }
    // return r;
  }

  // /**
  // * Perform the tensorial product between this tensor and the informed one,
  // e.g.
  // * Cijkl = Aij x Bkl. Works only for two second order tensors!
  // * The Unit Testing was performed in this method.
  // * @param b the informed tensor
  // * @return the tensorial product between this tensor and the informed one
  // */
  // public Tensor tensProd(Tensor b) {
  // int dimI = this.getDimension()[0];
  // int dimJ = this.getDimension()[1];
  // int dimK = b.getDimension()[0];
  // int dimL = b.getDimension()[1];
  // int[] dim = {dimI, dimJ, dimK, dimL};
  //
  // Tensor t = new Tensor(4, dim);
  // for (int i = 1; i < dimI + 1; i++) {
  // for (int j = 1; j < dimJ + 1; j++) {
  // for (int k = 1; k < dimK + 1; k++) {
  // for (int l = 1; l < dimL + 1; l++) {
  // t.setValue(i, j, k, l, this.getValue(i, j) * b.getValue(k, l));
  // }
  // }
  // }
  // }
  // return t;
  // }

  /**
   * This method return the result of a product between two third order tensors
   * Rmnijkl = Pmij x Qnkl resulting in a sixth order tensor.
   * 
   * @param b
   *          a third order tensor.
   * @return a sixth order tensor.
   */
  public Tensor mijVECnkl(Tensor b) {

    int dimM = this.getDimension()[0];
    int dimI = this.getDimension()[1];
    int dimJ = this.getDimension()[2];
    int dimN = b.getDimension()[0];
    int dimK = b.getDimension()[1];
    int dimL = b.getDimension()[2];

    int[] dim = { dimM, dimN, dimI, dimJ, dimK, dimL };
    Tensor tn = new Tensor(6, dim);

    for (int m = 1; m < dimM + 1; m++) {
      for (int n = 1; n < dimN + 1; n++) {
        for (int i = 1; i < dimI + 1; i++) {
          for (int j = 1; j < dimJ + 1; j++) {
            for (int k = 1; k < dimK + 1; k++) {
              for (int l = 1; l < dimL + 1; l++) {
                tn.setValue(m, n, i, j, k, l, this.getValue(m, i, j) * b.getValue(n, k, l));
              }
            }
          }
        }
      }
    }
    return tn;
    // Tensor r = new Tensor(6);
    // IMatrix p1 = this.thirdOrderToVector(1);
    // IMatrix p2 = this.thirdOrderToVector(2);
    // IMatrix p3 = this.thirdOrderToVector(3);
    //
    // IMatrix q1 = m2.thirdOrderToVector(1);
    // IMatrix q2 = m2.thirdOrderToVector(2);
    // IMatrix q3 = m2.thirdOrderToVector(3);
    // q1.transpose();
    // q2.transpose();
    // q3.transpose();
    //
    // IMatrix aux = new IMatrix(27, 27);
    // aux.setZero();
    // int l = 0;
    // int c = 0;
    // int contC = 0;
    // int contL = 0;
    // for (int i = 0; i < 9; i++) {
    // for (int j = 0; j < 9; j++) {
    // aux.setElement(l + 3 * contL, c + 3 * contC, p1.getElement(i, 0) *
    // q1.getElement(0, j));
    // aux.setElement(l + 3 * contL, c + 3 * contC + 9, p1.getElement(i, 0) *
    // q2.getElement(0, j));
    // aux.setElement(l + 3 * contL, c + 3 * contC + 18, p1.getElement(i, 0) *
    // q3.getElement(0, j));
    //
    // aux.setElement(l + 3 * contL + 9, c + 3 * contC, p2.getElement(i, 0) *
    // q1.getElement(0, j));
    // aux.setElement(l + 3 * contL + 9, c + 3 * contC + 9, p2.getElement(i, 0)
    // * q2.getElement(0, j));
    // aux.setElement(l + 3 * contL + 9, c + 3 * contC + 18, p2.getElement(i, 0)
    // * q3.getElement(0, j));
    //
    // aux.setElement(l + 3 * contL + 18, c + 3 * contC, p3.getElement(i, 0) *
    // q1.getElement(0, j));
    // aux.setElement(l + 3 * contL + 18, c + 3 * contC + 9, p3.getElement(i, 0)
    // * q2.getElement(0, j));
    // aux.setElement(l + 3 * contL + 18, c + 3 * contC + 18, p3.getElement(i,
    // 0) * q3.getElement(0, j));
    //
    // if (c == 2) {
    // c = 0;
    // if (l == 2) {
    // l = 0;
    // } else {
    // l += 1;
    // }
    // } else {
    // c += 1;
    // }
    // }
    // if (contC == 2) {
    // contC = 0;
    // if (contL == 2) {
    // contL = 0;
    // } else {
    // contL++;
    // }
    // } else {
    // contC++;
    // }
    // }
    // r.setTensor(aux);
    //
    // return r;
  }

  /**
   * . Cmnijkl = Amij x Bnkl
   * 
   * @param b
   * @return
   */
  public Tensor testVec(Tensor b) {

    int dimM = this.getDimension()[0];
    int dimI = this.getDimension()[1];
    int dimJ = this.getDimension()[2];
    int dimN = b.getDimension()[0];
    int dimK = b.getDimension()[1];
    int dimL = b.getDimension()[2];

    int[] dim = { dimM, dimN, dimI, dimJ, dimK, dimL };
    Tensor tn = new Tensor(6, dim);

    for (int m = 1; m < dimM; m++) {
      for (int n = 1; n < dimN; n++) {
        for (int i = 1; i < dimI; i++) {
          for (int j = 1; j < dimJ; j++) {
            for (int k = 1; k < dimK; k++) {
              for (int l = 1; l < dimL; l++) {
                tn.setValue(m, n, i, j, k, l, this.getValue(m, i, j) * b.getValue(n, k, l));
              }
            }
          }
        }
      }
    }
    return tn;
  }

  // END OF TENSORIAL PRODUCTS
  //////////////////////////////////////////////////////////////////////////////////////////

  //////////////////////////////////////////////////////////////////////////////////////////
  /*
   * SET AND GET VALUES
   */
  //////////////////////////////////////////////////////////////////////////////////////////

  /**
   * Set a value in a zero order tensor: T = [...].
   * 
   * @param value
   *          the value to be set
   */
  public void setValue(double value) {
    this.tensor.setElement(0, 0, value);
  }

  /**
   * Set a value in a specified position in a first order tensor: Ti =
   * [...|...|...].
   * 
   * @param i
   *          position i=1,2,3;
   * @param value
   *          value
   */
  public void setValue(int i, double value) {
    this.tensor.setElement(i - 1, 0, value);
  }

  /**
   * Set a value in a specified position in a second order tensor (Tij).
   * 
   * @param i
   *          position i = 1,2,3;
   * @param j
   *          position j = 1,2,3;
   * @param value
   *          value.
   */
  public void setValue(int i, int j, double value) {
    this.tensor.setElement(i - 1, j - 1, value);
  }

  /**
   * Set a value in a specified position in a third order tensor (Tnij).
   * Modified for extended tensor definition.
   * 
   * @param n
   *          position n = 1,2,...;
   * @param i
   *          position i = 1,2,...;
   * @param j
   *          position j = 1,2,...;
   * @param value
   *          value.
   */
  public void setValue(int n, int i, int j, double value) {
    // int dimN = this.getDimension()[0];
    // int dimI = this.getDimension()[1];
    int dimJ = this.getDimension()[2];

    int contN = (n - 1) * dimJ;

    // int contN = 0;
    // if (this.dimension == 0) {
    // if (n == 1) {
    // contN = 0;
    // } else if (n == 2) {
    // contN = 3;
    // } else if (n == 3) {
    // contN = 6;
    // }
    // } else {
    // contN = (n - 1) * this.dimension;
    // }
    this.tensor.setElement(i - 1, (j - 1) + contN, value);
  }

  /**
   * Set a value in a specified position in a fourth order tensor (Tijkl).
   * Modified for extended tensor definition.
   * 
   * @param i
   *          position i = 1,2,...;
   * @param j
   *          position j = 1,2,...;
   * @param k
   *          position k = 1,2,...;
   * @param l
   *          position l = 1,2,...;
   * @param value
   *          value.
   */
  public void setValue(int i, int j, int k, int l, double value) {

    int dimK = this.getDimension()[2];
    int dimL = this.getDimension()[3];

    int contI = (i - 1) * dimK;
    int contJ = (j - 1) * dimL;

    // int contI = 0;
    // int contJ = 0;
    // if (this.dimension == 0) {
    // if (i == 1) {
    // contI = 0;
    // } else if (i == 2) {
    // contI = 3;
    // } else if (i == 3) {
    // contI = 6;
    // }
    // if (j == 1) {
    // contJ = 0;
    // } else if (j == 2) {
    // contJ = 3;
    // } else if (j == 3) {
    // contJ = 6;
    // }
    // } else {
    // contI = (i - 1) * this.dimension;
    // contJ = (j - 1) * this.dimension;
    // }
    this.tensor.setElement((k - 1) + contI, (l - 1) + contJ, value);
  }

  /**
   * Set a value in a specified position in a fifth order tensor (Tnijkl).
   * 
   * @param n
   *          index.
   * @param i
   *          position n = 1,2,3;
   * @param j
   *          position j = 1,2,3;
   * @param k
   *          position k = 1,2,3;
   * @param l
   *          position l = 1,2,3;
   * @param value
   *          value.
   */
  public void setValue(int n, int i, int j, int k, int l, double value) {
    int dimN = this.getDimension()[0];
    int dimI = this.getDimension()[1];
    int dimJ = this.getDimension()[2];
    int dimK = this.getDimension()[3];
    int dimL = this.getDimension()[4];

    int contI = (i - 1) * dimK;
    int contJ = (j - 1) * dimL;
    int contN = (n - 1) * dimL * dimJ;
    // int contN = 0;
    // if (n == 1) {
    // contN = 0;
    // } else if (n == 2) {
    // contN = 9;
    // } else if (n == 3) {
    // contN = 18;
    // }
    // int contI = 0;
    // if (i == 1) {
    // contI = 0;
    // } else if (i == 2) {
    // contI = 3;
    // } else if (i == 3) {
    // contI = 6;
    // }
    // int contJ = 0;
    // if (j == 1) {
    // contJ = 0;
    // } else if (j == 2) {
    // contJ = 3;
    // } else if (j == 3) {
    // contJ = 6;
    // }
    this.tensor.setElement((k - 1) + contI, (l - 1) + contJ + contN, value);
  }

  /**
   * Set a value in a specified position in a sixth order tensor (Tnmijkl).
   * 
   * @param n
   *          position n = 1,2,3;
   * @param m
   *          position m = 1,2,3;
   * @param i
   *          position i = 1,2,3;
   * @param j
   *          position j = 1,2,3;
   * @param k
   *          position k = 1,2,3;
   * @param l
   *          position l = 1,2,3;
   * @param value
   *          value.
   */
  public void setValue(int n, int m, int i, int j, int k, int l, double value) {

    int dimN = this.getDimension()[0];
    int dimM = this.getDimension()[1];
    int dimI = this.getDimension()[2];
    int dimJ = this.getDimension()[3];
    int dimK = this.getDimension()[4];
    int dimL = this.getDimension()[5];

    int contI = (i - 1) * dimK;
    int contJ = (j - 1) * dimL;
    int contN = (n - 1) * dimI * dimK;
    int contM = (m - 1) * dimJ * dimL;

    // int contN = 0;
    // if (n == 1) {
    // contN = 0;
    // } else if (n == 2) {
    // contN = 9;
    // } else if (n == 3) {
    // contN = 18;
    // }
    // int contM = 0;
    // if (m == 1) {
    // contM = 0;
    // } else if (m == 2) {
    // contM = 9;
    // } else if (m == 3) {
    // contM = 18;
    // }
    // int contI = 0;
    // if (i == 1) {
    // contI = 0;
    // } else if (i == 2) {
    // contI = 3;
    // } else if (i == 3) {
    // contI = 6;
    // }
    // int contJ = 0;
    // if (j == 1) {
    // contJ = 0;
    // } else if (j == 2) {
    // contJ = 3;
    // } else if (j == 3) {
    // contJ = 6;
    // }
    this.tensor.setElement((k - 1) + contI + contN, (l - 1) + contJ + contM, value);
  }

  /**
   * Return a value of an order zero tensor.
   * 
   * @return value.
   */
  public double getValue() {
    return this.tensor.getElement(0, 0);
  }

  /**
   * Return a value in a specified position.
   * 
   * @param i
   *          index
   * @return value
   */
  public double getValue(int i) {
    return this.tensor.getElement(i - 1, 0);
  }

  /**
   * Return a value in a specified position.
   * 
   * @param i
   *          index
   * @param j
   *          index
   * @return value.
   */
  public double getValue(int i, int j) {
    return this.tensor.getElement(i - 1, j - 1);
  }

  /**
   * Return a value in a specified position. Modified for extended tensor
   * definition.
   * 
   * @param n
   *          index
   * @param i
   *          index
   * @param j
   *          index
   * @return value.
   * 
   */
  public double getValue(int n, int i, int j) {

    int dimJ = this.getDimension()[2];
    int contN = (n - 1) * dimJ;

    // int contN = 0;
    // if (this.dimension == 0) {
    // if (n == 1) {
    // contN = 0;
    // } else if (n == 2) {
    // contN = 3;
    // } else if (n == 3) {
    // contN = 6;
    // }
    // } else {
    // contN = (n - 1) * this.dimension;
    // }
    return this.tensor.getElement(i - 1, (j - 1) + contN);
  }

  /**
   * Return a value in a specified position. Modified for extended tensor
   * definition.
   * 
   * @param i
   *          index
   * @param j
   *          index
   * @param k
   *          index
   * @param l
   *          index
   * @return value.
   */
  public double getValue(int i, int j, int k, int l) {

    int dimK = this.getDimension()[2];
    int dimL = this.getDimension()[3];

    int contI = (i - 1) * dimK;
    int contJ = (j - 1) * dimL;
    // int contI = 0;
    // int contJ = 0;
    // if (this.dimension == 0) {
    // if (i == 1) {
    // contI = 0;
    // } else if (i == 2) {
    // contI = 3;
    // } else if (i == 3) {
    // contI = 6;
    // }
    // if (j == 1) {
    // contJ = 0;
    // } else if (j == 2) {
    // contJ = 3;
    // } else if (j == 3) {
    // contJ = 6;
    // }
    // } else {
    // contI = (i - 1) * this.dimension;
    // contJ = (j - 1) * this.dimension;
    // }
    return this.tensor.getElement((k - 1) + contI, (l - 1) + contJ);
  }

  /**
   * Return a value in a specified position. (Modified)
   * 
   * @param n
   *          index
   * @param i
   *          index
   * @param j
   *          index
   * @param k
   *          index
   * @param l
   *          index
   * @return value
   */
  public double getValue(int n, int i, int j, int k, int l) {

    int dimN = this.getDimension()[0];
    int dimI = this.getDimension()[1];
    int dimJ = this.getDimension()[2];
    int dimK = this.getDimension()[3];
    int dimL = this.getDimension()[4];

    int contI = (i - 1) * dimK;
    int contJ = (j - 1) * dimL;
    int contN = (n - 1) * dimL * dimJ;

    // int contN = 0;
    // if (n == 1) {
    // contN = 0;
    // } else if (n == 2) {
    // contN = 9;
    // } else if (n == 3) {
    // contN = 18;
    // }
    // int contI = 0;
    // if (i == 1) {
    // contI = 0;
    // } else if (i == 2) {
    // contI = 3;
    // } else if (i == 3) {
    // contI = 6;
    // }
    // int contJ = 0;
    // if (j == 1) {
    // contJ = 0;
    // } else if (j == 2) {
    // contJ = 3;
    // } else if (j == 3) {
    // contJ = 6;
    // }
    return this.tensor.getElement((k - 1) + contI, (l - 1) + contJ + contN);
  }

  /**
   * Return a value in a specified position.
   * 
   * @param n
   *          index
   * @param m
   *          index
   * @param i
   *          index
   * @param j
   *          index
   * @param k
   *          index
   * @param l
   *          index
   * @return value.
   */
  public double getValue(int n, int m, int i, int j, int k, int l) {

    int dimN = this.getDimension()[0];
    int dimM = this.getDimension()[1];
    int dimI = this.getDimension()[2];
    int dimJ = this.getDimension()[3];
    int dimK = this.getDimension()[4];
    int dimL = this.getDimension()[5];

    int contI = (i - 1) * dimK;
    int contJ = (j - 1) * dimL;
    int contN = (n - 1) * dimI * dimK;
    int contM = (m - 1) * dimJ * dimL;

    // int contN = 0;
    // if (n == 1) {
    // contN = 0;
    // } else if (n == 2) {
    // contN = 9;
    // } else if (n == 3) {
    // contN = 18;
    // }
    // int contM = 0;
    // if (m == 1) {
    // contM = 0;
    // } else if (m == 2) {
    // contM = 9;
    // } else if (m == 3) {
    // contM = 18;
    // }
    // int contI = 0;
    // if (i == 1) {
    // contI = 0;
    // } else if (i == 2) {
    // contI = 3;
    // } else if (i == 3) {
    // contI = 6;
    // }
    // int contJ = 0;
    // if (j == 1) {
    // contJ = 0;
    // } else if (j == 2) {
    // contJ = 3;
    // } else if (j == 3) {
    // contJ = 6;
    // }
    return this.tensor.getElement((k - 1) + contI + contN, (l - 1) + contJ + contM);
  }

  // END OF SET AND GET VALUES
  //////////////////////////////////////////////////////////////////////////////////////////

  //////////////////////////////////////////////////////////////////////////////////////////
  /*
   * SUM OF TENSORS
   */
  //////////////////////////////////////////////////////////////////////////////////////////

  /**
   * Returns the sum of this tensor and t2.
   * 
   * @param t2
   *          the second tensor
   * @return the sum of this tensor and t2.
   */
  public final Tensor add2(Tensor t2) {
    IMatrix aux1 = new IMatrix(this.tensor);
    IMatrix aux2 = new IMatrix(t2.getTensor());
    IMatrix aux3 = new IMatrix(aux1.getNumRow(), aux1.getNumCol());
    aux3.add(aux1, aux2);
    return this.toTensor(aux3, this.getOrder(), this.getDimension());
  }

  /**
   * Returns the difference of this tensor and t2. ONLY SECOND ORDER TENSORS!
   * 
   * @param t2
   *          the second tensor
   * @return the difference of this tensor and t2.
   */
  public final Tensor sub3(Tensor t2) {
    Tensor r = new Tensor(t2.getOrder(), t2.getDimension());
    for (int i = 0; i < r.getNumRow(); i++) {
      for (int j = 0; j < r.getNumCol(); j++) {
        double value = this.getElement(i, j) - t2.getElement(i, j);
        r.setElement(i, j, value);
      }
    }
    return r;
  }

  /**
   * Sets the value of this tensor to the sum of this tensor and t2.
   * 
   * @param t2
   *          the second tensor
   */
  public final void add(Tensor t2) {
    IMatrix aux1 = new IMatrix(this.getTensor());
    IMatrix aux2 = new IMatrix(t2.getTensor());
    this.tensor.add(aux1, aux2);
  }

  /**
   * Sets the value of this tensor to the difference of this tensor and t2.
   * 
   * @param t2
   *          the second tensor
   */
  public final void sub2(Tensor t2) {
    IMatrix aux1 = new IMatrix(this.tensor);
    IMatrix aux2 = new IMatrix(t2.getTensor());
    this.tensor.sub(aux1, aux2);
  }

  /**
   * Negates the value of this tensor: this = -this.
   */
  public final void negate() {
    this.tensor.negate();
  }

  /**
   * Sets the value of this tensor equal to the negation of the Tensor
   * parameter.
   * 
   * @param t1
   *          The source tensor.
   * @return the negation of the tensor t1.
   */
  public final Tensor negate(Tensor t1) {
    IMatrix aux1 = new IMatrix(t1.getTensor());
    aux1.negate();
    return this.toTensor(aux1);
  }

  /**
   * Returns the difference of tensors t1 and t2.
   * 
   * @param t1
   *          the first tensor
   * @param t2
   *          the second tensor
   * @return the difference of tensors t1 and t2.
   */
  public final Tensor sub(Tensor t1, Tensor t2) {
    IMatrix aux1 = new IMatrix(t1.getTensor());
    IMatrix aux2 = new IMatrix(t2.getTensor());
    IMatrix aux3 = new IMatrix(this.getNumRow(t1), this.getNumCol(t1));
    aux3.sub(aux1, aux2);
    return this.toTensor(aux3, t1.getOrder(), t1.getDimension());
  }

  /**
   * Places the matrix values into this tensor.
   * 
   * @param m
   *          the matrix.
   * @return the tensor.
   */
  private Tensor toTensor(IMatrix m) {
    Tensor t = null;
    if (m.getNumRow() == 1 && m.getNumCol() == 1) {
      t = new Tensor(0);
      t.setElement(0, 0, m.getElement(0, 0));
    } else if (m.getNumRow() == 3 && m.getNumCol() == 1) {
      t = new Tensor(1);
      t.setElement(0, 0, m.getElement(0, 0));
      t.setElement(1, 0, m.getElement(1, 0));
      t.setElement(2, 0, m.getElement(2, 0));
    } else if (m.getNumRow() == 3 && m.getNumCol() == 3) {
      t = new Tensor(2);
      for (int i = 0; i < 3; i++) {
        for (int j = 0; j < 3; j++) {
          t.setElement(i, j, m.getElement(i, j));
        }
      }
    } else if (m.getNumRow() == 9 && m.getNumCol() == 1) {
      t = new Tensor(2);
      int cont = 0;
      for (int i = 0; i < 3; i++) {
        for (int j = 0; j < 3; j++) {
          t.setElement(i, j, m.getElement(cont, 0));
          cont++;
        }
      }
    } else if (m.getNumRow() == 3 && m.getNumCol() == 9) {
      t = new Tensor(3);
      for (int i = 0; i < 3; i++) {
        for (int j = 0; j < 9; j++) {
          t.setElement(i, j, m.getElement(i, j));
        }
      }
    } else if (m.getNumRow() == 9 && m.getNumCol() == 3) {
      t = new Tensor(3);
      m.transpose();
      for (int i = 0; i < 3; i++) {
        for (int j = 0; j < 9; j++) {
          t.setElement(i, j, m.getElement(i, j));
        }
      }
    } else if (m.getNumRow() == 9 && m.getNumCol() == 9) {
      t = new Tensor(4);
      for (int i = 0; i < 9; i++) {
        for (int j = 0; j < 9; j++) {
          t.setElement(i, j, m.getElement(i, j));
        }
      }
    }
    return t;
  }

  /**
   * Place the matrix values in a tensor with specified order and dimension.
   * 
   * @param mat
   *          the matrix to be placed in a tensor
   * @param ord
   *          the order of the tensor
   * @param dim
   *          the dimension the tensor
   * @return the new tensor
   */
  private Tensor toTensor(IMatrix mat, int ord, int[] dim) {
    Tensor t = new Tensor(ord, dim);
    t.setTensor(mat);
    return t;
  }

  // END OF SUM OF TENSORS
  //////////////////////////////////////////////////////////////////////////////////////////

  /**
   * Returns the scalar product of a third order tensor with another one of
   * third order, resulting in a fourth order tensor. PS: If some of the third
   * order tensors will be transposed, these will not have to be transposed
   * before calling the method.
   * 
   * @param m2
   *          The second third order tensor.
   * @return the fourth order tensor.
   */
  public Tensor ijkDOTimn(Tensor m2) {
    Tensor m = new Tensor(4);
    m.setZero();
    int a = 1;
    int b = 1;
    int c = 0;
    int d = 0;
    for (int i = 1; i < 10; i++) {
      c = c + 1;
      if (c == 4) {
        c = 1;
        a = a + 1;
        if (a == 4) {
          a = 1;
        }
      }
      for (int j = 1; j < 10; j++) {
        d = d + 1;
        if (d == 4) {
          d = 1;
          b = b + 1;
          if (b == 4) {
            b = 1;
          }
        }
        double aux = 0.0;
        for (int k = 1; k < 4; k++) {
          aux = aux + this.getElement(a - 1, b - 1 + (k - 1) * 3) * m2.getElement(c - 1, d - 1 + (k - 1) * 3);

        }
        m.setElement(i - 1, j - 1, aux);
      }
    }
    return m;
  }

  /**
   * Returns the scalar product of a third order tensor (this) with another one
   * of first order, resulting in a second order tensor.
   * 
   * @param m2
   *          The first order tensor.
   * @return the second order tensor.
   */
  public Tensor ijkDOTi(Tensor m2) {
    IMatrix a = new IMatrix(this.tensor);
    IMatrix b = new IMatrix(9, 3);
    b.setElement(0, 0, m2.getElement(0, 0));
    b.setElement(1, 1, m2.getElement(0, 0));
    b.setElement(2, 2, m2.getElement(0, 0));
    b.setElement(3, 0, m2.getElement(1, 0));
    b.setElement(4, 1, m2.getElement(1, 0));
    b.setElement(5, 2, m2.getElement(1, 0));
    b.setElement(6, 0, m2.getElement(2, 0));
    b.setElement(7, 1, m2.getElement(2, 0));
    b.setElement(8, 2, m2.getElement(2, 0));
    IMatrix ab = new IMatrix(3, 3);
    ab.mul(a, b);
    return this.toTensor(ab);
  }

  /**
   * Returns the scalar product of a transpose third order tensor (this) with
   * another one of first order, resulting in a second order tensor.
   * 
   * PS: The third order tensor (this) does not have to be transposed.
   * 
   * @param m2
   *          The first order tensor.
   * @return the second order tensor.
   */
  public Tensor ijkTransposeDOTi(Tensor m2) {
    return m2.iDOTijk(this);
  }

  /**
   * Return the order this tensor.
   * 
   * @return order the order this tensor.
   */
  public int getOrder() {
    return order;
  }

  /**
   * @param order
   *          the order to set
   */
  public void setOrder(int order) {
    this.order = order;
  }

  /**
   * Retrieves the value at the specified row and column of this tensor.
   * 
   * @param row
   *          the row number to be retrieved (zero indexed)
   * @param column
   *          the column number to be retrieved (zero indexed)
   * @return the value at the indexed element
   */
  public final double getElement(int row, int column) {
    return this.tensor.getElement(row, column);
  }

  /**
   * Modifies the value at the specified row and column of this tensor.
   * 
   * @param row
   *          the row number to be modified (zero indexed)
   * @param column
   *          the column number to be modified (zero indexed)
   * @param value
   *          the new tensor element value
   */
  public final void setElement(int row, int column, double value) {
    this.tensor.setElement(row, column, value);
  }

  /**
   * Returns the fourth order symmetric identity tensor.
   * 
   * The Unit Testing was performed in this method. (OK!!!!)
   * 
   * @return the fourth order symmetric identity tensor.
   */
  public Tensor symmetricIdentity() {
    Tensor iSym = new Tensor(4);
    iSym.setZero();
    iSym.setValue(1, 1, 1, 1, 1.0);
    iSym.setValue(2, 2, 2, 2, 1.0);
    iSym.setValue(3, 3, 3, 3, 1.0);
    iSym.setValue(1, 2, 2, 1, 0.5);
    iSym.setValue(2, 1, 1, 2, 0.5);
    iSym.setValue(3, 1, 1, 3, 0.5);
    iSym.setValue(1, 2, 1, 2, 0.5);
    iSym.setValue(2, 1, 2, 1, 0.5);
    iSym.setValue(3, 1, 3, 1, 0.5);
    iSym.setValue(1, 3, 1, 3, 0.5);
    iSym.setValue(2, 3, 2, 3, 0.5);
    iSym.setValue(3, 2, 3, 2, 0.5);
    iSym.setValue(1, 3, 3, 1, 0.5);
    iSym.setValue(2, 3, 3, 2, 0.5);
    iSym.setValue(3, 2, 2, 3, 0.5);
    return iSym;
  }

  /**
   * Returns the fourth order antisymmetric identity tensor.
   * 
   * @return the fourth order antisymmetric identity tensor.
   */
  public Tensor antiSymmetricIdentity() {
    Tensor iAntiSym = new Tensor(4);
    iAntiSym.setElement(0, 4, 0.5);
    iAntiSym.setElement(0, 8, 0.5);
    iAntiSym.setElement(1, 3, -0.5);
    iAntiSym.setElement(2, 6, -0.5);
    iAntiSym.setElement(3, 1, -0.5);
    iAntiSym.setElement(4, 0, 0.5);
    iAntiSym.setElement(4, 8, 0.5);
    iAntiSym.setElement(5, 7, -0.5);
    iAntiSym.setElement(6, 2, -0.5);
    iAntiSym.setElement(7, 5, -0.5);
    iAntiSym.setElement(8, 0, 0.5);
    iAntiSym.setElement(8, 4, 0.5);
    return iAntiSym;
  }

  /**
   * Returns the kronecker product between the this tensor and the tensor t2.
   * The kronecker product creates higher dimensional objects.
   * 
   * @param t2
   *          The second tensor.
   * @return The kronecker product.
   */
  public Tensor kroneckerProduct(Tensor t2) {
    IMatrix aux1 = new IMatrix(this.tensor);
    IMatrix aux2 = new IMatrix(t2.getTensor());
    IMatrix aux3 = aux1.kroneckerProduct(aux2);
    return this.toTensor(aux3);
  }

  /**
   * Returns the number of colmuns of the tensor t1.
   * 
   * @param t1
   *          The tensor for which if it desires to know the number of columns
   *          when this is represented as a matrix.
   * @return number of columns of the tensor t1.
   */
  private int getNumCol(Tensor t1) {
    return t1.getTensor().getNumCol();
  }

  /**
   * Returns the number of rows of the tensor t1.
   * 
   * @param t1
   *          The tensor for which if it desires to know the line number when
   *          this is represented as a matrix.
   * @return number of rows of the tensor t1.
   */
  private int getNumRow(Tensor t1) {
    return t1.getTensor().getNumRow();
  }

  /**
   * Returns the number of colmuns of this tensor.
   * 
   * @return number of columns of this tensor.
   */
  public int getNumCol() {
    return this.tensor.getNumCol();
  }

  /**
   * Returns the number of rows of this tensor.
   * 
   * @return number of rows of this tensor.
   */
  public int getNumRow() {
    return this.tensor.getNumRow();
  }

  /**
   * Returns the value of the scalar multiplication of the scale factor with the
   * this tensor.
   * 
   * @param s
   *          The scalar value
   * @return The value of the scalar multiplication of the scale factor with the
   *         this tensor.
   */
  public Tensor scale(double s) {
    this.tensor.scale(s);
    return this;
  }

  /**
   * Returns the value of the scalar multiplication of the scale factor with the
   * this tensor.
   * 
   * @param s
   *          The scalar value
   * @return The value of the scalar multiplication of the scale factor with the
   *         this tensor.
   */
  public Tensor scale2(double s) {
    Tensor r = new Tensor(this.getOrder(), this.getDimension());
    r.setTensor(this.getTensor());
    r.scale(s);
    return r;
  }

  /**
   * Returns all the values of the tensor t1 to zero.
   * 
   * @param t1
   *          the tensor that will be zeroed.
   * @return all the values of the tensor t1 to zero.
   */
  public Tensor setZero(Tensor t1) {
    t1.getTensor().setZero();
    return t1;
  }

  /**
   * Returns all the values of the tensor t1 to zero.
   */
  public final void setZero() {
    this.getTensor().setZero();
  }

  /**
   * This method return the result of a product between two second order tensor
   * resulting in a fourth order tensor: Rijkl = Pij x Qkl.
   * 
   * @param m2
   *          a second order tensor.
   * @return a fourth order tensor.
   */
  public Tensor ijVECklSYM(Tensor m2) {
    Tensor r = new Tensor(4);
    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        for (int k = 1; k <= 3; k++) {
          for (int l = 1; l <= 3; l++) {
            double value = 0.5 * (this.getValue(i, k) * m2.getValue(j, l) + this.getValue(i, l) * m2.getValue(j, k));
            r.setValue(i, j, k, l, value);
          }
        }
      }
    }
    return r;
  }

  /**
   * This method return the result of a product between two second order tensor
   * resulting in a fourth order tensor: Rijkl = Pij x Qkl.
   * 
   * @param m2
   *          a second order tensor.
   * @return a fourth order tensor.
   */
  public Tensor ikDOTkj(Tensor m2) {
    Tensor r = new Tensor(2);
    for (int i = 0; i < this.getNumRow(); i++) {
      for (int j = 0; j < this.getNumCol(); j++) {
        for (int k = 0; k < this.getNumRow(); k++) {
          r.setElement(i, j, r.getElement(i, j) + this.getElement(i, k) * m2.getElement(k, j));
        }
      }
    }
    return r;
  }

  /**
   * This method return the result of a product between two fourth order tensor
   * resulting in a fourth order tensor: Rijkl = Pijnm x Qnmkl.
   * 
   * @param t
   *          a fourth order tensor.
   * @return a fourth order tensor.
   */
  public Tensor ijnmDOTnmkl(Tensor t) {
    Tensor r = new Tensor(4);
    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        for (int k = 1; k <= 3; k++) {
          for (int l = 1; l <= 3; l++) {
            double value = 0.0;
            for (int n = 1; n <= 3; n++) {
              for (int m = 1; m <= 3; m++) {
                value += this.getValue(i, j, n, m) * t.getValue(n, m, k, l);
              }
            }
            r.setValue(i, j, k, l, value);
          }
        }
      }
    }
    return r;
  }

  /**
   * This method return the result of a dot product between a fifth order tensor
   * and a second order tensor resulting in a third order tensor: Rmij = Pmijkl
   * x Qkl.
   * 
   * @param m2
   *          a third order tensor.
   * @return a third order tensor.
   */
  public Tensor mijklDOTkl(Tensor m2) {
    Tensor r = new Tensor(3);
    IMatrix aux = new IMatrix(3, 9);
    aux.setZero();
    for (int a = 0; a < 3; a++) {
      for (int b = 0; b < 3; b++) {
        double v1 = 0.0;
        double v2 = 0.0;
        double v3 = 0.0;
        for (int c = 0; c < 3; c++) {
          for (int d = 0; d < 3; d++) {
            v1 = v1 + this.getElement(3 * a + c, 3 * b + d) * m2.getElement(c, d);
            v2 = v2 + this.getElement(3 * a + c, 3 * b + d + 9) * m2.getElement(c, d);
            v3 = v3 + this.getElement(3 * a + c, 3 * b + d + 18) * m2.getElement(c, d);
          }
        }
        aux.setElement(a, b, v1);
        aux.setElement(a, b + 3, v2);
        aux.setElement(a, b + 6, v3);
      }
    }
    r.setTensor(aux);
    return r;
  }

  /**
   * This method return the result of a dot product between a second order
   * tensor and a sixth order tensor resulting in a fourth order tensor: Rijkl =
   * Pnm x Qnmijkl.
   * 
   * @param m2
   *          a sixth order tensor.
   * @return a sixth order tensor.
   */
  public Tensor ijklpqDOTmpq(Tensor m2) {
    Tensor r = new Tensor(5);

    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        for (int k = 1; k <= 3; k++) {
          for (int l = 1; l <= 3; l++) {
            for (int n = 1; n <= 3; n++) {
              double value = 0.0;
              for (int p = 1; p <= 3; p++) {
                for (int q = 1; q <= 3; q++) {
                  value += this.getValue(i, j, k, l) * m2.getValue(n, p, q);
                }
              }
              r.setValue(n, i, j, k, l, value);
            }
          }
        }
      }
    }
    return r;
  }

  /**
   * This method return the result of a dot product between a second order
   * tensor and a sixth order tensor resulting in a fourth order tensor: Rijkl =
   * Pnm x Qnmijkl.
   * 
   * @param m2
   *          a sixth order tensor.
   * @return a sixth order tensor.
   */
  public Tensor pqijklDOTpq(Tensor m2) {
    Tensor r = new Tensor(4);
    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        for (int k = 1; k <= 3; k++) {
          for (int l = 1; l <= 3; l++) {
            double value = 0.0;
            for (int p = 1; p <= 3; p++) {
              for (int q = 1; q <= 3; q++) {
                value += this.getValue(p, q, i, j, k, l) * m2.getValue(p, q);
                r.setValue(i, j, k, l, value);
              }
            }
          }
        }
      }
    }
    return r;
  }

  /**
   * This method return the result of a kronecker product between a fourth order
   * tensor and a second order tensor resulting in a sixth order tensor: Rnmijkl
   * = Qijkl x Pnm.
   * 
   * @param p
   *          a second order tensor.
   * @return r sixth order tensor.
   */
  public Tensor ijklVECnm(Tensor p) {
    Tensor r = new Tensor(6);
    int row = 0;
    int col = 0;
    for (int n = 0; n < 3; n++) {
      for (int m = 0; m < 3; m++) {
        for (int i = 0; i < this.getNumRow(); i++) {
          for (int j = 0; j < this.getNumCol(); j++) {
            r.setElement(i + row, j + col, this.getElement(i, j) * p.getElement(n, m));
          }
        }
        col += 9;
        if (col == r.getNumCol()) {
          col = 0;
        }
      }
      row += 9;
    }
    return r;
  }

  /**
   * @param p
   *          tensor
   * @return tensor.
   */
  public Tensor ikVECjl(Tensor p) {
    Tensor r = new Tensor(4);
    for (int i = 1; i <= 3; i++) {
      for (int k = 1; k <= 3; k++) {
        for (int j = 1; j <= 3; j++) {
          for (int l = 1; l <= 3; l++) {
            r.setValue(i, j, k, l, this.getValue(i, k) * p.getValue(j, l));
          }
        }
      }
    }
    return r;
  }

  /**
   * @param p
   *          tensor
   * @return tensor.
   */
  public Tensor ilVECjk(Tensor p) {
    Tensor r = new Tensor(4);
    for (int i = 1; i <= 3; i++) {
      for (int k = 1; k <= 3; k++) {
        for (int j = 1; j <= 3; j++) {
          for (int l = 1; l <= 3; l++) {
            r.setValue(i, j, k, l, this.getValue(i, l) * p.getValue(j, k));
          }
        }
      }
    }
    return r;
  }

  /**
   * This method return the result of a kronecker product between two tensors.
   * 
   * @param p
   *          a second order tensor.
   * @return r the result tensor.
   */
  public Tensor kronecker(Tensor p) {
    Tensor r = new Tensor(this.getOrder() * p.getOrder());
    int row = 0;
    int col = 0;
    for (int n = 0; n < p.getNumRow(); n++) {
      for (int m = 0; m < p.getNumCol(); m++) {
        for (int i = 0; i < this.getNumRow(); i++) {
          for (int j = 0; j < this.getNumCol(); j++) {
            r.setElement(i + row, j + col, this.getElement(i, j) * p.getElement(n, m));
          }
        }
        col += this.getNumCol();
        if (col == r.getNumCol()) {
          col = 0;
        }
      }
      row += 9;
    }
    return r;
  }

  /**
   * This method transform a second order tensor in a column matrix in
   * accordance with the tensor definition. Enter the tensor T: [t11 t12 t13] T
   * = [t21 t22 t23] [t31 t32 t33] returns the column matrix v: [t11] [t12]
   * [t13] [t21] v = [t22] [t23] [t31] [t32] [t33]
   * 
   * @return a column matrix.
   */
  public IMatrix secondOrderToVector() {
    IMatrix r = new IMatrix(9, 1);
    r.setZero();
    if (this.order == 2) {
      r.setElement(0, 0, this.getElement(0, 0));
      r.setElement(1, 0, this.getElement(0, 1));
      r.setElement(2, 0, this.getElement(0, 2));
      r.setElement(3, 0, this.getElement(1, 0));
      r.setElement(4, 0, this.getElement(1, 1));
      r.setElement(5, 0, this.getElement(1, 2));
      r.setElement(6, 0, this.getElement(2, 0));
      r.setElement(7, 0, this.getElement(2, 1));
      r.setElement(8, 0, this.getElement(2, 2));
    } else {
      return null;
    }
    return r;
  }

  /**
   * This method transform a "sub" second order tensor of a third order tensor
   * in a column matrix in accordance with the tensor definition. Enter the
   * tensor third order Tmij:
   * 
   * n=1 n=2 n=3 ______________ ______________ ______________ [ t111 t112 t113 |
   * t211 t212 t213 | t311 t312 t313 ] T = [ t121 t122 t123 | t221 t222 t223 |
   * t321 t322 t323 ] [ t131 t132 t133 | t231 t232 t233 | t331 t332 t333 ]
   * 
   * Returns the column matrix v respective to the parameter n:
   * 
   * if n = 1 if n = 2 if n = 3 [t111] [t211] [t311] [t112] [t212] [t312] [t113]
   * [t213] [t313] [t121] [t221] [t321] v = [t122] ; v = [t222] ; v = [t322] ;
   * [t123] [t223] [t323] [t131] [t231] [t331] [t132] [t232] [t332] [t133]
   * [t233] [t333]
   * 
   * @param n
   *          index
   * @return a column matrix.
   */
  public IMatrix thirdOrderToVector(int n) {
    IMatrix r = new IMatrix(9, 1);
    r.setZero();
    if (this.order == 3) {
      r.setElement(0, 0, this.getElement(0, 0 + 3 * n - 3));
      r.setElement(1, 0, this.getElement(0, 1 + 3 * n - 3));
      r.setElement(2, 0, this.getElement(0, 2 + 3 * n - 3));
      r.setElement(3, 0, this.getElement(1, 0 + 3 * n - 3));
      r.setElement(4, 0, this.getElement(1, 1 + 3 * n - 3));
      r.setElement(5, 0, this.getElement(1, 2 + 3 * n - 3));
      r.setElement(6, 0, this.getElement(2, 0 + 3 * n - 3));
      r.setElement(7, 0, this.getElement(2, 1 + 3 * n - 3));
      r.setElement(8, 0, this.getElement(2, 2 + 3 * n - 3));
    } else {
      return null;
    }
    return r;
  }

  /**
   * Return the IMatrix.
   * 
   * @return the tensor the IMatrix.
   */
  public IMatrix getTensor() {
    return tensor;
  }

  /**
   * Set the IMatrix to tensor.
   * 
   * @param tensor
   *          the tensor to set
   */
  public void setTensor(IMatrix tensor) {
    int numRow = tensor.getNumRow();
    int numCol = tensor.getNumCol();
    for (int i = 0; i < numRow; i++) {
      for (int j = 0; j < numCol; j++) {
        this.tensor.setElement(i, j, tensor.getElement(i, j));
      }
    }
  }

  // ------------------------------------------------------------------------------------------------------------------------------------------------------------------------
  // New tensorial operations used for Microplanes Unified Models
  // ------------------------------------------------------------------------------------------------------------------------------------------------------------------------

  /**
   * Returns the sum between one second order tensor and other second order
   * tensor.
   * 
   * @param tensor2
   *          The second order tensor.
   * @return The second order tensor.
   */
  public Tensor ijADDij(Tensor tensor2) {
    Tensor t2 = new Tensor(4);
    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        double value = 0.0;
        value = this.getValue(i, j) + tensor2.getValue(i, j);
        t2.setValue(i, j, value);
      }
    }
    return t2;
  }

  /**
   * Returns the sum between one fourth order tensor and other fourth order
   * tensor.
   * 
   * @param tensor4
   *          The fourth order tensor.
   * @return The fourth order tensor.
   */
  public Tensor ijklADDijkl(Tensor tensor4) {

    int dimI = this.getDimension()[0];
    int dimJ = this.getDimension()[0];
    int dimK = this.getDimension()[0];
    int dimL = this.getDimension()[0];

    int[] dim = this.getDimension();

    Tensor t4 = new Tensor(4, dim);
    for (int i = 1; i <= dimI; i++) {
      for (int j = 1; j <= dimJ; j++) {
        for (int k = 1; k <= dimK; k++) {
          for (int l = 1; l <= dimL; l++) {
            double value = 0.0;
            value = this.getValue(i, j, k, l) + tensor4.getValue(i, j, k, l);
            t4.setValue(i, j, k, l, value);
          }
        }
      }
    }
    return t4;
  }

  /**
   * Returns the sum between one fourth order tensor and other fourth order
   * tensor.
   * 
   * @param tensor4
   *          The fourth order tensor.
   * @param otherTensor
   *          The fourth order tensor.
   */
  public final void ijklADDijkl(Tensor tensor4, Tensor otherTensor) {
    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        for (int k = 1; k <= 3; k++) {
          for (int l = 1; l <= 3; l++) {
            double value = 0.0;
            value = tensor4.getValue(i, j, k, l) + otherTensor.getValue(i, j, k, l);
            tensor4.setValue(i, j, k, l, value);
          }
        }
      }
    }
  }

  // End Temporary Methods -------------------------------

  /**
   * Returns the contractions between a third order tensor with another third
   * order tensor, resulting in a fourth order tensor.
   * 
   * The Unit Testing was performed in this method. (1-OK!!!!)
   * 
   * @param t3
   *          The third order tensor.
   * @return The fourth order tensor.
   */
  public Tensor pijDOTpkl(Tensor t3) {
    Tensor t4 = new Tensor(4);
    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        for (int k = 1; k <= 3; k++) {
          for (int l = 1; l <= 3; l++) {
            double value = 0.0;
            for (int p = 1; p <= 3; p++) {
              value += this.getValue(p, i, j) * t3.getValue(p, k, l);
            }
            t4.setValue(i, j, k, l, value);
          }
        }
      }
    }
    return t4;
  }

  /**
   * Returns the contractions between a third order tensor with another first
   * order tensor, resulting in a second order tensor.
   * 
   * Unit testing performed in this method. (2-OK!!!!)
   * 
   * @param t1
   *          The first order tensor.
   * @return The second order tensor.
   */
  public Tensor pijDOTp(Tensor t1) {
    Tensor t2 = new Tensor(2);
    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        double value = 0.0;
        for (int p = 1; p <= 3; p++) {
          value += this.getValue(p, i, j) * t1.getValue(p);
        }
        t2.setValue(i, j, value);
      }
    }
    return t2;
  }

  /**
   * Returns the contractions between a first order tensor with another third
   * order tensor, resulting in a second order tensor.
   * 
   * Unit testing performed in this method. (OK!!!!)
=======
      case 0:
        this.tensor = new IMatrix(1, 1);
        dim = new int[1];
        dim[0] = 1;
        this.setDimension(dim);
        break;
      case 1:
        this.tensor = new IMatrix(3, 1);
        dim = new int[1];
        dim[0] = 3;
        this.setDimension(dim);
        break;
      case 2:
        this.tensor = new IMatrix(3, 3);
        dim = new int[2];
        dim[0] = 3;
        dim[1] = 3;
        this.setDimension(dim);
        break;
      case 3:
        this.tensor = new IMatrix(3, 9);
        dim = new int[3];
        dim[0] = 3;
        dim[1] = 3;
        dim[2] = 3;
        this.setDimension(dim);
        break;
      case 4:
        this.tensor = new IMatrix(9, 9);
        dim = new int[4];
        dim[0] = 3;
        dim[1] = 3;
        dim[2] = 3;
        dim[3] = 3;
        this.setDimension(dim);
        break;
      case 5:
        this.tensor = new IMatrix(9, 27);
        dim = new int[5];
        dim[0] = 3;
        dim[1] = 3;
        dim[2] = 3;
        dim[3] = 3;
        dim[4] = 3;
        this.setDimension(dim);
        break;
      case 6:
        this.tensor = new IMatrix(27, 27);
        dim = new int[6];
        dim[0] = 3;
        dim[1] = 3;
        dim[2] = 3;
        dim[3] = 3;
        dim[4] = 3;
        dim[5] = 3;
        this.setDimension(dim);
        break;
      default:
        break;
    }
  }

  /**
   * Constructs a new Tensor with the indicated order and dimension.
   * 
   * @param order
   *          the order of the constructed tensor
   * @param dim
   *          the dimension of this tensor
   */
  public Tensor(int order, int dim) {
    this.setOrder(order);
    // this.setDimension(dim);
    this.initTensor(order, dim);
  }

  /**
   * Constructs a new tensor with the indicated order and dimension.
   * 
   * @param order
   *          the order of the constructed tensor, that informs the number of
   *          indexes
   * @param dimension
   *          the dimension of the constructed tensor, that informs the range of
   *          variation of each index
   */
  private void initTensor(int order, int dimension) {

    int[] dim;

    switch (order) {
      case 0:
        this.tensor = new IMatrix(1, 1);
        dim = new int[1];
        dim[0] = 1;
        this.setDimension(dim);
        break;
      case 1:
        this.tensor = new IMatrix(dimension, 1);
        dim = new int[1];
        dim[0] = dimension;
        this.setDimension(dim);
        break;
      case 2:
        this.tensor = new IMatrix(dimension, dimension);
        dim = new int[2];
        dim[0] = dimension;
        dim[1] = dimension;
        this.setDimension(dim);
        break;
      case 3:
        this.tensor = new IMatrix(dimension, dimension * dimension);
        dim = new int[3];
        dim[0] = dimension;
        dim[1] = dimension;
        dim[2] = dimension;
        this.setDimension(dim);
        break;
      case 4:
        this.tensor = new IMatrix(dimension * dimension, dimension * dimension);
        dim = new int[4];
        dim[0] = dimension;
        dim[1] = dimension;
        dim[2] = dimension;
        dim[3] = dimension;
        this.setDimension(dim);
        break;
      case 5:
        this.tensor = new IMatrix(dimension * dimension, dimension * dimension * dimension);
        dim = new int[5];
        dim[0] = dimension;
        dim[1] = dimension;
        dim[2] = dimension;
        dim[3] = dimension;
        dim[4] = dimension;
        this.setDimension(dim);
        break;
      case 6:
        this.tensor = new IMatrix(dimension * dimension * dimension, dimension * dimension * dimension);
        dim = new int[6];
        dim[0] = dimension;
        dim[1] = dimension;
        dim[2] = dimension;
        dim[3] = dimension;
        dim[4] = dimension;
        dim[5] = dimension;
        this.setDimension(dim);
        break;
      default:
        break;
    }
  }

  /**
   * Constructs a new tensor with the indicated order and set of dimensions, one
   * for each index.
   * 
   * @param order
   *          The order of this tensor.
   * @param dimension
   *          The array of dimensions.
   */
  public Tensor(int order, int[] dimension) {
    this.setOrder(order);
    this.setDimension(dimension);
    this.initTensor(order, dimension);
  }

  /**
   * Constructs a new tensor with the indicated order and set of dimensions, one
   * for each index.
   * 
   * @param order
   *          The order of the constructed tensor, that informs the number of
   *          indexes
   * @param dimension
   *          The array of dimensions of the constructed tensor, that informs
   *          the range of variation of each index
   */
  private void initTensor(int order, int[] dimension) {

    // Dimension of the first index.
    int dimI;
    // Dimension of the second index.
    int dimJ;
    // Dimension of the third index.
    int dimK;
    // Dimension of the fourth index.
    int dimL;
    // Dimension of the fifth index.
    int dimM;
    // Dimension of the sixth index.
    int dimN;

    switch (order) {
      case 0:
        this.tensor = new IMatrix(1, 1);
        break;
      case 1:
        dimI = dimension[0];
        this.tensor = new IMatrix(dimI, 1);
        break;
      case 2:
        dimI = dimension[0];
        dimJ = dimension[1];
        this.tensor = new IMatrix(dimI, dimJ);
        break;
      case 3: // Aijk
        dimI = dimension[0];
        dimJ = dimension[1];
        dimK = dimension[2];
        this.tensor = new IMatrix(dimJ, dimI * dimK);
        break;
      case 4: // Aijkl
        dimI = dimension[0];
        dimJ = dimension[1];
        dimK = dimension[2];
        dimL = dimension[3];
        this.tensor = new IMatrix(dimI * dimK, dimJ * dimL);
        break;
      case 5: // Aijklm
        dimI = dimension[0];
        dimJ = dimension[1];
        dimK = dimension[2];
        dimL = dimension[3];
        dimM = dimension[4];
        this.tensor = new IMatrix(dimJ * dimL, dimK * dimM * dimI);
        break;
      case 6: // Aijklmn
        dimI = dimension[0];
        dimJ = dimension[1];
        dimK = dimension[2];
        dimL = dimension[3];
        dimM = dimension[4];
        dimN = dimension[5];
        this.tensor = new IMatrix(dimI * dimK * dimM, dimJ * dimL * dimN);
        break;
      default:
        break;
    }
  }

  //////////////////////////////////////////////////////////////////////////////////////////
  /*
   * TOTAL CONTRACTION OPERATIONS
   */
  //////////////////////////////////////////////////////////////////////////////////////////

  /**
   * Returns the contractions between this first order tensor with another first
   * order tensor C = Ai Bi resulting in a zero order tensor.
   * 
   * <P>The Unit Testing was performed in this method. (5-OK!!!!) Its method is
   * equal the method iDOTi
   * 
   * @param b
   *          The first order tensor.
   * @return The zero order tensor.
   */
  public Tensor iDOTi(Tensor b) {
    return this.iDOTi(this, b);
    // int dimI = this.getDimension()[0];
    // Tensor t = new Tensor(0, dimI);
    // double c = 0;
    // for (int i = 1; i < dimI + 1; i++) {
    // c += this.getValue(i) * b.getValue(i);
    // }
    // t.setValue(c);
    // return t;
  }
  // public Tensor iDOTi(Tensor t1) {
  // Tensor t0 = new Tensor(0);
  // double value = 0.0;
  // for (int p = 1; p <= 3; p++) {
  // value += this.getValue(p) * t1.getValue(p);
  // }
  // t0.setValue(value);
  // return t0;
  // }

  /**
   * Performs the tensor contraction C = Ai Bi. The Unit Testing was performed
   * in this method.
   * 
   * @param a
   *          a first order tensor
   * @param b
   *          a first order tensor
   * @return a zero order tensor
   */
  public Tensor iDOTi(Tensor a, Tensor b) {
    int dimI = a.getDimension()[0];
    Tensor t = new Tensor(Math.abs(a.getOrder() - b.getOrder()), dimI);
    double c = 0;
    for (int i = 1; i < dimI + 1; i++) {
      c += a.getValue(i) * b.getValue(i);
    }
    t.setValue(c);
    return t;
  }

  /**
   * Performs the tensor contraction Cj = Ai Bij, where A is this tensor. The
   * Unit Testing was performed in this method.
   * 
   * @param b
   *          a second order tensor
   * @return a first order tensor
   */
  public Tensor iDOTij(Tensor b) {
    return this.iDOTij(this, b);
    // int dimI = b.getDimension()[0];
    // int dimJ = b.getDimension()[1];
    // int[] dim = {dimJ};
    // Tensor t = new Tensor(1, dim);
    // for (int j = 1; j < dimJ + 1; j++) {
    // double c = 0;
    // for (int i = 1; i < dimI + 1; i++) {
    // c += this.getValue(i) * b.getValue(i, j);
    // }
    // t.setValue(j, c);
    // }
    // return t;
  }

  /**
   * Performs the tensor contraction Cj = Ai Bij. The Unit Testing was performed
   * in this method.
   * 
   * @param a
   *          a first order tensor
   * @param b
   *          a second order tensor
   * @return a first order tensor
   */
  public Tensor iDOTij(Tensor a, Tensor b) {
    int dimI = b.getDimension()[0];
    int dimJ = b.getDimension()[1];
    int[] dim = { dimJ };
    Tensor t = new Tensor(1, dim);
    for (int j = 1; j < dimJ + 1; j++) {
      double c = 0;
      for (int i = 1; i < dimI + 1; i++) {
        c += a.getValue(i) * b.getValue(i, j);
      }
      t.setValue(j, c);
    }
    return t;
  }

  /**
   * Returns the scalar product of a first order tensor (this) with another one
   * of third order Cjk = Ai Bijk resulting in a second order tensor.
   * 
   * @param b
   *          The third order tensor.
   * @return the second order tensor.
   */
  public Tensor iDOTijk(Tensor b) {
    return this.iDOTijk(this, b);
    // int dimI = b.getDimension()[0];
    // int dimJ = b.getDimension()[1];
    // int dimK = b.getDimension()[2];
    // int[] dim = {dimJ, dimK};
    // Tensor t = new Tensor(2, dim);
    // for (int j = 1; j < dimJ + 1; j++) {
    // for (int k = 1; k < dimK + 1; k++) {
    // double c = 0;
    // for (int i = 1; i < dimI + 1; i++) {
    // c += this.getValue(i) * b.getValue(i, j, k);
    // }
    // t.setValue(j, k, c);
    // }
    // }
    // return t;
  }

  /**
   * Performs the tensor contraction Cjk = Ai Bijk. The Unit Testing was
   * performed in this method.
   * 
   * @param a
   *          a first order tensor
   * @param b
   *          a second order tensor
   * @return a second order tensor
   */
  public Tensor iDOTijk(Tensor a, Tensor b) {
    int dimI = b.getDimension()[0];
    int dimJ = b.getDimension()[1];
    int dimK = b.getDimension()[2];
    int[] dim = { dimJ, dimK };
    Tensor t = new Tensor(2, dim);
    for (int j = 1; j < dimJ + 1; j++) {
      for (int k = 1; k < dimK + 1; k++) {
        double c = 0;
        for (int i = 1; i < dimI + 1; i++) {
          c += a.getValue(i) * b.getValue(i, j, k);
        }
        t.setValue(j, k, c);
      }
    }
    return t;
  }

  /**
   * Returns the scalar product of this first order tensor with another one of
   * fourth order Cjkl = Ai Bijkl resulting in a third order tensor.
   * 
   * @param b
   *          The fourth order tensor.
   * @return the third order tensor.
   */
  public Tensor iDOTijkl(Tensor b) {
    return this.iDOTijkl(this, b);
    // int dim = this.getDimension();
    // Tensor t = new Tensor(Math.abs(this.getOrder() - b.getOrder()), dim);
    // for (int j = 1; j < dim + 1; j++) {
    // for (int k = 1; k < dim + 1; k++) {
    // for (int l = 1; l < dim + 1; l++) {
    // double c = 0;
    // for (int i = 1; i < dim + 1; i++) {
    // c += this.getValue(i) * b.getValue(i, j, k, l);
    // }
    // t.setValue(j, k, l, c);
    // }
    // }
    // }
    // return t;
  }
  // public Tensor iDOTimno(Tensor m1, Tensor m2) {
  // IMatrix a = new IMatrix(3, 9);
  // a.setElement(0, 0, m1.getElement(0, 0));
  // a.setElement(1, 1, m1.getElement(0, 0));
  // a.setElement(2, 2, m1.getElement(0, 0));
  // a.setElement(0, 3, m1.getElement(1, 0));
  // a.setElement(1, 4, m1.getElement(1, 0));
  // a.setElement(2, 5, m1.getElement(1, 0));
  // a.setElement(0, 6, m1.getElement(2, 0));
  // a.setElement(1, 7, m1.getElement(2, 0));
  // a.setElement(2, 8, m1.getElement(2, 0));
  // IMatrix b = new IMatrix(m2.getTensor());
  // IMatrix ab = new IMatrix(3, 9);
  // ab.mul(a, b);
  // return this.toTensor(ab);
  // }

  /**
   * Performs the tensor contraction Cjkl = Ai Bijkl. The Unit Testing was
   * performed in this method.
   * 
   * @param a
   *          a first order tensor
   * @param b
   *          a fourth order tensor
   * @return a third order tensor
   */
  public Tensor iDOTijkl(Tensor a, Tensor b) {
    int dimI = b.getDimension()[0];
    int dimJ = b.getDimension()[1];
    int dimK = b.getDimension()[2];
    int dimL = b.getDimension()[3];
    int[] dim = { dimJ, dimK, dimL };
    Tensor t = new Tensor(3, dim);
    for (int j = 1; j < dimJ + 1; j++) {
      for (int k = 1; k < dimK + 1; k++) {
        for (int l = 1; l < dimL + 1; l++) {
          double c = 0;
          for (int i = 1; i < dimI + 1; i++) {
            c += a.getValue(i) * b.getValue(i, j, k, l);
          }
          t.setValue(j, k, l, c);
        }
      }
    }
    return t;
  }

  /**
   * Returns the scalar product of this second order tensor with another one of
   * first order Ci = Aij Bj resulting in a first order tensor.
   * 
   * @param b
   *          The first order tensor.
   * @return the first order tensor.
   */
  public Tensor ijDOTj(Tensor b) {
    return this.ijDOTj(this, b);
    // int dim = this.getDimension();
    // Tensor t = new Tensor(Math.abs(this.getOrder() - b.getOrder()), dim);
    // for (int i = 1; i < dim + 1; i++) {
    // double c = 0;
    // for (int j = 1; j < dim + 1; j++) {
    // c += this.getValue(i, j) * b.getValue(j);
    // }
    // t.setValue(i, c);
    // }
    // return t;
  }

  /**
   * Performs the tensor contraction Ci = Aij Bj. The Unit Testing was performed
   * in this method.
   * 
   * @param a
   *          a second order tensor
   * @param b
   *          a first order tensor
   * @return a first order tensor
   */
  public Tensor ijDOTj(Tensor a, Tensor b) {
    int dimI = a.getDimension()[0];
    int dimJ = a.getDimension()[1];
    int[] dim = { dimI };
    Tensor t = new Tensor(1, dim);
    for (int i = 1; i < dimI + 1; i++) {
      double c = 0;
      for (int j = 1; j < dimJ + 1; j++) {
        c += a.getValue(i, j) * b.getValue(j);
      }
      t.setValue(i, c);
    }
    return t;
  }

  /**
   * Returns the scalar product of a second order tensor (this) with another one
   * of second order C = Aij Bij resulting in a zero order tensor.
   * 
   * @param b
   *          The second order tensor.
   * @return the zero order tensor.
   */
  public Tensor ijDOTij(Tensor b) {
    return this.ijDOTij(this, b);
    // int dim = this.getDimension();
    // Tensor t = new Tensor(Math.abs(this.getOrder() - b.getOrder()), dim);
    // double c = 0;
    // for (int i = 1; i < dim + 1; i++) {
    // for (int j = 1; j < dim + 1; j++) {
    // c += this.getValue(i, j) * b.getValue(i, j);
    // }
    // }
    // t.setValue(c);
    // return t;
  }

  /**
   * Performs the tensor contraction C = Aij Bij. The Unit Testing was performed
   * in this method.
   * 
   * @param a
   *          a second order tensor
   * @param b
   *          a second order tensor
   * @return a zero order tensor
   */
  public Tensor ijDOTij(Tensor a, Tensor b) {
    int dimI = a.getDimension()[0];
    int dimJ = a.getDimension()[1];
    int[] dim = { 1 };
    Tensor t = new Tensor(0, dim);
    double c = 0;
    for (int i = 1; i < dimI + 1; i++) {
      for (int j = 1; j < dimJ + 1; j++) {
        c += a.getValue(i, j) * b.getValue(i, j);
      }
    }
    t.setValue(c);
    return t;
  }

  /**
   * Performs the tensor contraction Ck = Aij Bijk, where Aij is this tensor The
   * Unit Testing was performed in this method.
   * 
   * @param b
   *          a third order tensor
   * @return a first order tensor
   */
  public Tensor ijDOTijk(Tensor b) {
    return this.ijDOTijk(this, b);
    // int dim = this.getDimension();
    // Tensor t = new Tensor(Math.abs(this.getOrder() - b.getOrder()), dim);
    // for (int k = 1; k < dim + 1; k++) {
    // double c = 0;
    // for (int i = 1; i < dim + 1; i++) {
    // for (int j = 1; j < dim + 1; j++) {
    // c += this.getValue(i, j) * b.getValue(i, j, k);
    // }
    // }
    // t.setValue(k, c);
    // }
    // return t;
  }

  /**
   * Performs the tensor contraction Ck = Aij Bijk. The Unit Testing was
   * performed in this method.
   * 
   * @param a
   *          a second order tensor
   * @param b
   *          a third order tensor
   * @return a first order tensor
   */
  public Tensor ijDOTijk(Tensor a, Tensor b) {
    int dimI = b.getDimension()[0];
    int dimJ = b.getDimension()[1];
    int dimK = b.getDimension()[2];
    int[] dim = { dimK };
    Tensor t = new Tensor(1, dim);
    for (int k = 1; k < dimK + 1; k++) {
      double c = 0;
      for (int i = 1; i < dimI + 1; i++) {
        for (int j = 1; j < dimJ + 1; j++) {
          c += a.getValue(i, j) * b.getValue(i, j, k);
        }
      }
      t.setValue(k, c);
    }
    return t;
  }

  /**
   * Performs the tensor contraction Ckl = Aij Bijkl, where Aij is this tensor.
   * The Unit Testing was performed in this method.
   * 
   * @param b
   *          a fourth order tensor
   * @return a third order tensor
   */
  public Tensor ijDOTijkl(Tensor b) {
    return this.ijDOTijkl(this, b);
    // int dim = this.getDimension();
    // Tensor t = new Tensor(Math.abs(this.getOrder() - b.getOrder()), dim);
    // for (int k = 1; k < dim + 1; k++) {
    // for (int l = 1; l < dim + 1; l++) {
    // double c = 0;
    // for (int i = 1; i < dim + 1; i++) {
    // for (int j = 1; j < dim + 1; j++) {
    // c += this.getValue(i, j) * b.getValue(i, j, k, l);
    // }
    // }
    // t.setValue(k, l, c);
    // }
    // }
    // return t;
  }

  /**
   * Performs the tensor contraction Ckl = Aij Bijkl. The Unit Testing was
   * performed in this method.
   * 
   * @param a
   *          a second order tensor
   * @param b
   *          a fourth order tensor
   * @return a third order tensor
   */
  public Tensor ijDOTijkl(Tensor a, Tensor b) {
    int dimI = b.getDimension()[0];
    int dimJ = b.getDimension()[1];
    int dimK = b.getDimension()[2];
    int dimL = b.getDimension()[3];
    int[] dim = { dimK, dimL };
    Tensor t = new Tensor(2, dim);
    for (int k = 1; k < dimK + 1; k++) {
      for (int l = 1; l < dimL + 1; l++) {
        double c = 0;
        for (int i = 1; i < dimI + 1; i++) {
          for (int j = 1; j < dimJ + 1; j++) {
            c += a.getValue(i, j) * b.getValue(i, j, k, l);
          }
        }
        t.setValue(k, l, c);
      }
    }
    return t;
  }

  /**
   * This method return the result of a dot product between this second order
   * tensor and a sixth order tensor Rijkl = Pnm x Qnmijkl resulting in a fourth
   * order tensor.
   * 
   * @param b
   *          a sixth order tensor.
   * @return a sixth order tensor.
   */
  public Tensor nmDOTnmijkl(Tensor b) {
    return this.nmDOTnmijkl(this, b);
    // Tensor r = new Tensor(4);
    // int p = 0;
    // int q = 0;
    // for (int n = 0; n < 9; n++) {
    // p = n;
    // for (int m = 0; m < 9; m++) {
    // q = m;
    // for (int i = 0; i < 3; i++) {
    // for (int j = 0; j < 3; j++) {
    // double aux1 = r.getElement(n, m);
    // double aux2 = this.getElement(i, j);
    // double aux3 = m2.getElement(p, q);
    // r.setElement(n, m, aux1 + aux2 * aux3);
    // q += 9;
    // }
    // p += 9;
    // q = m;
    // }
    // p = n;
    // }
    // p = 0;
    // }
    // return r;
  }

  /**
   * Returns the dot product between a second order tensor and a sixth order
   * tensor Cijkl = Anm Bnmijkl reusulting in a fourth ordert tensor.
   * 
   * @param a
   *          The second order tensor
   * @param b
   *          The sixth order tensor
   * @return A fourth order tensor
   */
  public Tensor nmDOTnmijkl(Tensor a, Tensor b) {

    int dimN = b.getDimension()[0];
    int dimM = b.getDimension()[1];
    int dimI = b.getDimension()[2];
    int dimJ = b.getDimension()[3];
    int dimK = b.getDimension()[4];
    int dimL = b.getDimension()[5];

    int[] dim = { dimI, dimJ, dimK, dimL };

    Tensor r = new Tensor(4, dim);

    for (int i = 1; i < dimI + 1; i++) {
      for (int j = 1; j < dimJ + 1; j++) {
        for (int k = 1; k < dimK + 1; k++) {
          for (int l = 1; l < dimL + 1; l++) {
            double c = 0;
            for (int n = 1; n < dimN + 1; n++) {
              for (int m = 1; m < dimM + 1; m++) {
                c += a.getValue(n, m) * b.getValue(n, m, i, j, k, l);
              }
            }
            r.setValue(i, j, k, l, c);
          }
        }
      }
    }

    return r;

  }

  /**
   * Performs the tensor contraction Cij = Aijk Bk, where Aijk is this tensor.
   * The Unit Testing was performed in this method.
   * 
   * @param b
   *          a first order tensor
   * @return a second order tensor
   */
  public Tensor ijkDOTk(Tensor b) {
    return this.ijkDOTk(this, b);
    // int dim = this.getDimension();
    // Tensor t = new Tensor(Math.abs(this.getOrder() - b.getOrder()), dim);
    // for (int i = 1; i < dim + 1; i++) {
    // for (int j = 1; j < dim + 1; j++) {
    // double c = 0;
    // for (int k = 1; k < dim + 1; k++) {
    // c += this.getValue(i, j, k) * b.getValue(k);
    // }
    // t.setValue(i, j, c);
    // }
    // }
    // return t;
  }

  /**
   * Performs the tensor contraction Cij = Aijk Bk. The Unit Testing was
   * performed in this method.
   * 
   * @param a
   *          a third order tensor
   * @param b
   *          a first order tensor
   * @return a second order tensor
   */
  public Tensor ijkDOTk(Tensor a, Tensor b) {
    int dimI = a.getDimension()[0];
    int dimJ = a.getDimension()[1];
    int dimK = a.getDimension()[2];
    int[] dim = { dimI, dimJ };
    Tensor t = new Tensor(2, dim);
    for (int i = 1; i < dimI + 1; i++) {
      for (int j = 1; j < dimJ + 1; j++) {
        double c = 0;
        for (int k = 1; k < dimK + 1; k++) {
          c += a.getValue(i, j, k) * b.getValue(k);
        }
        t.setValue(i, j, c);
      }
    }
    return t;
  }

  /**
   * Performs the tensor contraction Ci = Aijk Bjk, where Aijk is this tensor.
   * The Unit Testing was performed in this method.
   * 
   * @param b
   *          a second order tensor
   * @return a first order tensor
   */
  public Tensor ijkDOTjk(Tensor b) {
    return this.ijkDOTjk(this, b);
    // int dim = this.getDimension();
    // Tensor t = new Tensor(Math.abs(this.getOrder() - b.getOrder()), dim);
    // for (int i = 1; i < dim + 1; i++) {
    // double c = 0;
    // for (int j = 1; j < dim + 1; j++) {
    // for (int k = 1; k < dim + 1; k++) {
    // c += this.getValue(i, j, k) * b.getValue(j, k);
    // }
    // }
    // t.setValue(i, c);
    // }
    // return t;
  }

  /**
   * Performs the tensor contraction Ci = Aijk Bjk. The Unit Testing was
   * performed in this method.
   * 
   * @param a
   *          a third order tensor
   * @param b
   *          a second order tensor
   * @return a first order tensor
   */
  public Tensor ijkDOTjk(Tensor a, Tensor b) {
    int dimI = a.getDimension()[0];
    int dimJ = a.getDimension()[1];
    int dimK = a.getDimension()[2];
    int[] dim = { dimI };
    Tensor t = new Tensor(1, dim);
    for (int i = 1; i < dimI + 1; i++) {
      double c = 0;
      for (int j = 1; j < dimJ + 1; j++) {
        for (int k = 1; k < dimK + 1; k++) {
          c += a.getValue(i, j, k) * b.getValue(j, k);
        }
      }
      t.setValue(i, c);
    }
    return t;
  }

  /**
   * Performs the tensor product C = Aijk Bijk, where Aijk is this tensor. The
   * Unit Testing was performed in this method.
   * 
   * @param b
   *          a third order tensor
   * @return a zero order tensor
   */
  public Tensor ijkDOTijk(Tensor b) {
    return this.ijkDOTijk(this, b);
    // int dim = this.getDimension();
    // Tensor t = new Tensor(Math.abs(this.getOrder() - b.getOrder()), dim);
    // double c = 0;
    // for (int i = 1; i < dim + 1; i++) {
    // for (int j = 1; j < dim + 1; j++) {
    // for (int k = 1; k < dim + 1; k++) {
    // c += this.getValue(i, j, k) * b.getValue(i, j, k);
    // }
    // }
    // }
    // t.setValue(c);
    // return t;
  }

  /**
   * Performs the tensor product C = Aijk Bijk. The Unit Testing was performed
   * in this method.
   * 
   * @param a
   *          a third order tensor
   * @param b
   *          a third order tensor
   * @return a zero order tensor
   */
  public Tensor ijkDOTijk(Tensor a, Tensor b) {
    int dimI = a.getDimension()[0];
    int dimJ = a.getDimension()[1];
    int dimK = a.getDimension()[2];
    int[] dim = { 1 };
    Tensor t = new Tensor(0, dim);
    double c = 0;
    for (int i = 1; i < dimI + 1; i++) {
      for (int j = 1; j < dimJ + 1; j++) {
        for (int k = 1; k < dimK + 1; k++) {
          c += a.getValue(i, j, k) * b.getValue(i, j, k);
        }
      }
    }
    t.setValue(c);
    return t;
  }

  /**
   * Performs the tensor contraction Cl = Aijk Bijkl, where Aijk is this tensor.
   * The Unit Testing was performed in this method.
   * 
   * @param b
   *          a fourth order tensor
   * @return a first order tensor
   */
  public Tensor ijkDOTijkl(Tensor b) {
    return this.ijkDOTijkl(this, b);
    // int dim = this.getDimension();
    // Tensor t = new Tensor(Math.abs(this.getOrder() - b.getOrder()), dim);
    // for (int l = 1; l < dim + 1; l++) {
    // double c = 0;
    // for (int i = 1; i < dim + 1; i++) {
    // for (int j = 1; j < dim + 1; j++) {
    // for (int k = 1; k < dim + 1; k++) {
    // c += this.getValue(i, j, k) * b.getValue(i, j, k, l);
    // }
    // }
    // }
    // t.setValue(l, c);
    // }
    // return t;
  }

  /**
   * Performs the tensor contraction Cl = Aijk Bijkl. The Unit Testing was
   * performed in this method.
   * 
   * @param a
   *          a third order tensor
   * @param b
   *          a fourth order tensor
   * @return a first order tensor
   */
  public Tensor ijkDOTijkl(Tensor a, Tensor b) {
    int dimI = b.getDimension()[0];
    int dimJ = b.getDimension()[1];
    int dimK = b.getDimension()[2];
    int dimL = b.getDimension()[3];
    int[] dim = { dimL };
    Tensor t = new Tensor(1, dim);
    for (int l = 1; l < dimL + 1; l++) {
      double c = 0;
      for (int i = 1; i < dimI + 1; i++) {
        for (int j = 1; j < dimJ + 1; j++) {
          for (int k = 1; k < dimK + 1; k++) {
            c += a.getValue(i, j, k) * b.getValue(i, j, k, l);
          }
        }
      }
      t.setValue(l, c);
    }
    return t;
  }

  /**
   * Returns the contractions between this fourth order tensor with another
   * first order tensor Cijk = Aijkl Cl resulting in a TRANSPOSED third order
   * tensor.
   * 
   * <P>The Unit Testing was performed in this method. (4-OK!!!!)
   * 
   * @param t1
   *          The first order tensor.
   * @return The transpose third order tensor.
   */
  public Tensor ijklDOT2l(Tensor t1) {
    Tensor t3 = new Tensor(3);
    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        for (int k = 1; k <= 3; k++) {
          double value = 0.0;
          for (int l = 1; l <= 3; l++) {
            value += this.getValue(i, j, k, l) * t1.getValue(l);
          }
          t3.setValue(k, i, j, value);
        }
      }
    }
    return t3;
  }

  /**
   * Returns the scalar product of this fourth order tensor with another one of
   * first order Cijk = Aijkl Cl resulting in a third order tensor.
   * 
   * @param b
   *          The first order tensor.
   * @return the third order tensor.
   */
  public Tensor ijklDOTl(Tensor b) {
    return this.ijklDOTl(this, b);
  }

  /**
   * Returns the scalar product of a fourth order tensor with another one of
   * first order Cijk = Aijkl Cl resulting in a third order tensor.
   * 
   * @param a
   *          The fourth order tensor.
   * @param b
   *          The first order tensor.
   * @return the third order tensor.
   */
  public Tensor ijklDOTl(Tensor a, Tensor b) {
    int dimI = a.getDimension()[0];
    int dimJ = a.getDimension()[1];
    int dimK = a.getDimension()[2];
    int dimL = a.getDimension()[3];
    int[] dim = { dimI, dimJ, dimK };
    Tensor t = new Tensor(3, dim);
    for (int i = 1; i < dimI + 1; i++) {
      for (int j = 1; j < dimJ + 1; j++) {
        for (int k = 1; k < dimK + 1; k++) {
          double c = 0;
          for (int l = 1; l < dimL + 1; l++) {
            c += a.getValue(i, j, k, l) * b.getValue(l);
          }
          t.setValue(i, j, k, c);
        }
      }
    }
    return t;
  }

  /**
   * Returns the scalar product of a fourth order tensor with another one of
   * second order Cij = Aijkl Bkl resulting in a second order tensor.
   * 
   * @param b
   *          The second third order tensor.
   * @return The second order tensor.
   */
  public Tensor ijklDOTkl(Tensor b) {
    return this.ijklDOTkl(this, b);
    // int dim = this.getDimension();
    // Tensor t = new Tensor(Math.abs(this.getOrder() - b.getOrder()), dim);
    // for (int i = 1; i < dim + 1; i++) {
    // for (int j = 1; j < dim + 1; j++) {
    // double c = 0;
    // for (int k = 1; k < dim + 1; k++) {
    // for (int l = 1; l < dim + 1; l++) {
    // c += this.getValue(i, j, k, l) * b.getValue(k, l);
    // }
    // }
    // t.setValue(i, j, c);
    // }
    // }
    // return t;
  }

  /**
   * Performs the tensor contraction Cij = Aijkl Bkl. The Unit Testing was
   * performed in this method.
   * 
   * @param a
   *          a fourth order tensor
   * @param b
   *          a second order tensor
   * @return a second order tensor
   */
  public Tensor ijklDOTkl(Tensor a, Tensor b) {
    int dimI = a.getDimension()[0];
    int dimJ = a.getDimension()[1];
    int dimK = a.getDimension()[2];
    int dimL = a.getDimension()[3];
    int[] dim = { dimI, dimJ };
    Tensor t = new Tensor(2, dim);
    for (int i = 1; i < dimI + 1; i++) {
      for (int j = 1; j < dimJ + 1; j++) {
        double c = 0;
        for (int k = 1; k < dimK + 1; k++) {
          for (int l = 1; l < dimL + 1; l++) {
            c += a.getValue(i, j, k, l) * b.getValue(k, l);
          }
        }
        t.setValue(i, j, c);
      }
    }
    return t;
  }

  /**
   * Performs the tensor contraction Ci = Aijkl Bjkl, where Aijkl is this
   * tensor. The Unit Testing was performed in this method.
   * 
   * @param b
   *          a third order tensor
   * @return a first order tensor
   */
  public Tensor ijklDOTjkl(Tensor b) {
    return this.ijklDOTjkl(this, b);
    // int dim = this.getDimension();
    // Tensor t = new Tensor(Math.abs(this.getOrder() - b.getOrder()), dim);
    // for (int i = 1; i < dim + 1; i++) {
    // double c = 0;
    // for (int j = 1; j < dim + 1; j++) {
    // for (int k = 1; k < dim + 1; k++) {
    // for (int l = 1; l < dim + 1; l++) {
    // c += this.getValue(i, j, k, l) * b.getValue(j, k, l);
    // }
    // }
    // }
    // t.setValue(i, c);
    // }
    // return t;
  }

  /**
   * Performs the tensor contraction Ci = Aijkl Bjkl. The Unit Testing was
   * performed in this method.
   * 
   * @param a
   *          a fourth order tensor
   * @param b
   *          a third order tensor
   * @return a first order tensor
   */
  public Tensor ijklDOTjkl(Tensor a, Tensor b) {
    int dimI = a.getDimension()[0];
    int dimJ = a.getDimension()[1];
    int dimK = a.getDimension()[2];
    int dimL = a.getDimension()[3];
    int[] dim = { dimI };
    Tensor t = new Tensor(1, dim);
    for (int i = 1; i < dimI + 1; i++) {
      double c = 0;
      for (int j = 1; j < dimJ + 1; j++) {
        for (int k = 1; k < dimK + 1; k++) {
          for (int l = 1; l < dimL + 1; l++) {
            c += a.getValue(i, j, k, l) * b.getValue(j, k, l);
          }
        }
      }
      t.setValue(i, c);
    }
    return t;
  }

  /**
   * Performs the tensor contraction C = Aijkl Bijkl, where Aijkl is this
   * tensor. The Unit Testing was performed in this method.
   * 
   * @param b
   *          a fourth order tensor
   * @return a zero order tensor
   */
  public Tensor ijklDOTijkl(Tensor b) {
    return this.ijklDOTijkl(this, b);
    // int dim = this.getDimension();
    // Tensor t = new Tensor(Math.abs(this.getOrder() - b.getOrder()), dim);
    // double c = 0;
    // for (int i = 1; i < dim + 1; i++) {
    // for (int j = 1; j < dim + 1; j++) {
    // for (int k = 1; k < dim + 1; k++) {
    // for (int l = 1; l < dim + 1; l++) {
    // c += this.getValue(i, j, k, l) * b.getValue(i, j, k, l);
    // }
    // }
    // }
    // }
    // t.setValue(c);
    // return t;
  }

  /**
   * Performs the tensor contraction C = Aijkl Bijkl. The Unit Testing was
   * performed in this method.
   * 
   * @param a
   *          a fourth order tensor
   * @param b
   *          a fourth order tensor
   * @return a zero order tensor
   */
  public Tensor ijklDOTijkl(Tensor a, Tensor b) {
    int dimI = a.getDimension()[0];
    int dimJ = a.getDimension()[1];
    int dimK = a.getDimension()[2];
    int dimL = a.getDimension()[3];
    int[] dim = { 1 };
    Tensor t = new Tensor(0, dim);
    double c = 0;
    for (int i = 1; i < dimI + 1; i++) {
      for (int j = 1; j < dimJ + 1; j++) {
        for (int k = 1; k < dimK + 1; k++) {
          for (int l = 1; l < dimL + 1; l++) {
            c += a.getValue(i, j, k, l) * b.getValue(i, j, k, l);
          }
        }
      }
    }
    t.setValue(c);
    return t;
  }

  // END OF TOTAL CONTRACTIONS OPERATIONS
  //////////////////////////////////////////////////////////////////////////////////////////

  //////////////////////////////////////////////////////////////////////////////////////////
  /*
   * PARTIAL CONTRACTION OPERATIONS
   */
  //////////////////////////////////////////////////////////////////////////////////////////

  // TODO

  // END OF PARTIAL CONTRACTIONS OPERATIONS
  //////////////////////////////////////////////////////////////////////////////////////////

  //////////////////////////////////////////////////////////////////////////////////////////
  /*
   * TENSORIAL PRODUCTS
   */
  //////////////////////////////////////////////////////////////////////////////////////////

  // TODO

  /**
   * This method return the result of a product between two second order tensors
   * Cijkl = Aij x Bkl resulting in a fourth order tensor.
   * 
   * @param b
   *          The second order tensor.
   * @return The fourth order tensor.
   */
  public Tensor ijVECkl(Tensor b) {
    int dimI = this.getDimension()[0];
    int dimJ = this.getDimension()[1];
    int dimK = b.getDimension()[0];
    int dimL = b.getDimension()[1];
    int[] dim = { dimI, dimJ, dimK, dimL };

    Tensor t = new Tensor(4, dim);
    for (int i = 1; i < dimI + 1; i++) {
      for (int j = 1; j < dimJ + 1; j++) {
        for (int k = 1; k < dimK + 1; k++) {
          for (int l = 1; l < dimL + 1; l++) {
            t.setValue(i, j, k, l, this.getValue(i, j) * b.getValue(k, l));
          }
        }
      }
    }
    return t;
    // Tensor r = new Tensor(4);
    // for (int i = 1; i <= 3; i++) {
    // for (int j = 1; j <= 3; j++) {
    // for (int k = 1; k <= 3; k++) {
    // for (int l = 1; l <= 3; l++) {
    // double value = this.getValue(i, j) * m2.getValue(k, l);
    // r.setValue(i, j, k, l, value);
    // }
    // }
    // }
    // }
    // return r;
  }

  // /**
  // * Perform the tensorial product between this tensor and the informed one,
  // e.g.
  // * Cijkl = Aij x Bkl. Works only for two second order tensors!
  // * The Unit Testing was performed in this method.
  // * @param b the informed tensor
  // * @return the tensorial product between this tensor and the informed one
  // */
  // public Tensor tensProd(Tensor b) {
  // int dimI = this.getDimension()[0];
  // int dimJ = this.getDimension()[1];
  // int dimK = b.getDimension()[0];
  // int dimL = b.getDimension()[1];
  // int[] dim = {dimI, dimJ, dimK, dimL};
  //
  // Tensor t = new Tensor(4, dim);
  // for (int i = 1; i < dimI + 1; i++) {
  // for (int j = 1; j < dimJ + 1; j++) {
  // for (int k = 1; k < dimK + 1; k++) {
  // for (int l = 1; l < dimL + 1; l++) {
  // t.setValue(i, j, k, l, this.getValue(i, j) * b.getValue(k, l));
  // }
  // }
  // }
  // }
  // return t;
  // }

  /**
   * This method return the result of a product between two third order tensors
   * Rmnijkl = Pmij x Qnkl resulting in a sixth order tensor.
   * 
   * @param b
   *          a third order tensor.
   * @return a sixth order tensor.
   */
  public Tensor mijVECnkl(Tensor b) {

    int dimM = this.getDimension()[0];
    int dimI = this.getDimension()[1];
    int dimJ = this.getDimension()[2];
    int dimN = b.getDimension()[0];
    int dimK = b.getDimension()[1];
    int dimL = b.getDimension()[2];

    int[] dim = { dimM, dimN, dimI, dimJ, dimK, dimL };
    Tensor tn = new Tensor(6, dim);

    for (int m = 1; m < dimM + 1; m++) {
      for (int n = 1; n < dimN + 1; n++) {
        for (int i = 1; i < dimI + 1; i++) {
          for (int j = 1; j < dimJ + 1; j++) {
            for (int k = 1; k < dimK + 1; k++) {
              for (int l = 1; l < dimL + 1; l++) {
                tn.setValue(m, n, i, j, k, l, this.getValue(m, i, j) * b.getValue(n, k, l));
              }
            }
          }
        }
      }
    }
    return tn;
    // Tensor r = new Tensor(6);
    // IMatrix p1 = this.thirdOrderToVector(1);
    // IMatrix p2 = this.thirdOrderToVector(2);
    // IMatrix p3 = this.thirdOrderToVector(3);
    //
    // IMatrix q1 = m2.thirdOrderToVector(1);
    // IMatrix q2 = m2.thirdOrderToVector(2);
    // IMatrix q3 = m2.thirdOrderToVector(3);
    // q1.transpose();
    // q2.transpose();
    // q3.transpose();
    //
    // IMatrix aux = new IMatrix(27, 27);
    // aux.setZero();
    // int l = 0;
    // int c = 0;
    // int contC = 0;
    // int contL = 0;
    // for (int i = 0; i < 9; i++) {
    // for (int j = 0; j < 9; j++) {
    // aux.setElement(l + 3 * contL, c + 3 * contC, p1.getElement(i, 0) *
    // q1.getElement(0, j));
    // aux.setElement(l + 3 * contL, c + 3 * contC + 9, p1.getElement(i, 0) *
    // q2.getElement(0, j));
    // aux.setElement(l + 3 * contL, c + 3 * contC + 18, p1.getElement(i, 0) *
    // q3.getElement(0, j));
    //
    // aux.setElement(l + 3 * contL + 9, c + 3 * contC, p2.getElement(i, 0) *
    // q1.getElement(0, j));
    // aux.setElement(l + 3 * contL + 9, c + 3 * contC + 9, p2.getElement(i, 0)
    // * q2.getElement(0, j));
    // aux.setElement(l + 3 * contL + 9, c + 3 * contC + 18, p2.getElement(i, 0)
    // * q3.getElement(0, j));
    //
    // aux.setElement(l + 3 * contL + 18, c + 3 * contC, p3.getElement(i, 0) *
    // q1.getElement(0, j));
    // aux.setElement(l + 3 * contL + 18, c + 3 * contC + 9, p3.getElement(i, 0)
    // * q2.getElement(0, j));
    // aux.setElement(l + 3 * contL + 18, c + 3 * contC + 18, p3.getElement(i,
    // 0) * q3.getElement(0, j));
    //
    // if (c == 2) {
    // c = 0;
    // if (l == 2) {
    // l = 0;
    // } else {
    // l += 1;
    // }
    // } else {
    // c += 1;
    // }
    // }
    // if (contC == 2) {
    // contC = 0;
    // if (contL == 2) {
    // contL = 0;
    // } else {
    // contL++;
    // }
    // } else {
    // contC++;
    // }
    // }
    // r.setTensor(aux);
    //
    // return r;
  }

  /**
   * . Cmnijkl = Amij x Bnkl
   * 
   * @param b
   * @return
   */
  public Tensor testVec(Tensor b) {

    int dimM = this.getDimension()[0];
    int dimI = this.getDimension()[1];
    int dimJ = this.getDimension()[2];
    int dimN = b.getDimension()[0];
    int dimK = b.getDimension()[1];
    int dimL = b.getDimension()[2];

    int[] dim = { dimM, dimN, dimI, dimJ, dimK, dimL };
    Tensor tn = new Tensor(6, dim);

    for (int m = 1; m < dimM; m++) {
      for (int n = 1; n < dimN; n++) {
        for (int i = 1; i < dimI; i++) {
          for (int j = 1; j < dimJ; j++) {
            for (int k = 1; k < dimK; k++) {
              for (int l = 1; l < dimL; l++) {
                tn.setValue(m, n, i, j, k, l, this.getValue(m, i, j) * b.getValue(n, k, l));
              }
            }
          }
        }
      }
    }
    return tn;
  }

  // END OF TENSORIAL PRODUCTS
  //////////////////////////////////////////////////////////////////////////////////////////

  //////////////////////////////////////////////////////////////////////////////////////////
  /*
   * SET AND GET VALUES
   */
  //////////////////////////////////////////////////////////////////////////////////////////

  /**
   * Set a value in a zero order tensor: T = [...].
   * 
   * @param value
   *          the value to be set
   */
  public void setValue(double value) {
    this.tensor.setElement(0, 0, value);
  }

  /**
   * Set a value in a specified position in a first order tensor: Ti =
   * [...|...|...].
   * 
   * @param i
   *          position i=1,2,3;
   * @param value
   *          value
   */
  public void setValue(int i, double value) {
    this.tensor.setElement(i - 1, 0, value);
  }

  /**
   * Set a value in a specified position in a second order tensor (Tij).
   * 
   * @param i
   *          position i = 1,2,3;
   * @param j
   *          position j = 1,2,3;
   * @param value
   *          value.
   */
  public void setValue(int i, int j, double value) {
    this.tensor.setElement(i - 1, j - 1, value);
  }

  /**
   * Set a value in a specified position in a third order tensor (Tnij).
   * Modified for extended tensor definition.
   * 
   * @param n
   *          position n = 1,2,...;
   * @param i
   *          position i = 1,2,...;
   * @param j
   *          position j = 1,2,...;
   * @param value
   *          value.
   */
  public void setValue(int n, int i, int j, double value) {
    // int dimN = this.getDimension()[0];
    // int dimI = this.getDimension()[1];
    int dimJ = this.getDimension()[2];

    int contN = (n - 1) * dimJ;

    // int contN = 0;
    // if (this.dimension == 0) {
    // if (n == 1) {
    // contN = 0;
    // } else if (n == 2) {
    // contN = 3;
    // } else if (n == 3) {
    // contN = 6;
    // }
    // } else {
    // contN = (n - 1) * this.dimension;
    // }
    this.tensor.setElement(i - 1, (j - 1) + contN, value);
  }

  /**
   * Set a value in a specified position in a fourth order tensor (Tijkl).
   * Modified for extended tensor definition.
   * 
   * @param i
   *          position i = 1,2,...;
   * @param j
   *          position j = 1,2,...;
   * @param k
   *          position k = 1,2,...;
   * @param l
   *          position l = 1,2,...;
   * @param value
   *          value.
   */
  public void setValue(int i, int j, int k, int l, double value) {

    int dimK = this.getDimension()[2];
    int dimL = this.getDimension()[3];

    int contI = (i - 1) * dimK;
    int contJ = (j - 1) * dimL;

    // int contI = 0;
    // int contJ = 0;
    // if (this.dimension == 0) {
    // if (i == 1) {
    // contI = 0;
    // } else if (i == 2) {
    // contI = 3;
    // } else if (i == 3) {
    // contI = 6;
    // }
    // if (j == 1) {
    // contJ = 0;
    // } else if (j == 2) {
    // contJ = 3;
    // } else if (j == 3) {
    // contJ = 6;
    // }
    // } else {
    // contI = (i - 1) * this.dimension;
    // contJ = (j - 1) * this.dimension;
    // }
    this.tensor.setElement((k - 1) + contI, (l - 1) + contJ, value);
  }

  /**
   * Set a value in a specified position in a fifth order tensor (Tnijkl).
   * 
   * @param n
   *          index.
   * @param i
   *          position n = 1,2,3;
   * @param j
   *          position j = 1,2,3;
   * @param k
   *          position k = 1,2,3;
   * @param l
   *          position l = 1,2,3;
   * @param value
   *          value.
   */
  public void setValue(int n, int i, int j, int k, int l, double value) {
    int dimN = this.getDimension()[0];
    int dimI = this.getDimension()[1];
    int dimJ = this.getDimension()[2];
    int dimK = this.getDimension()[3];
    int dimL = this.getDimension()[4];

    int contI = (i - 1) * dimK;
    int contJ = (j - 1) * dimL;
    int contN = (n - 1) * dimL * dimJ;
    // int contN = 0;
    // if (n == 1) {
    // contN = 0;
    // } else if (n == 2) {
    // contN = 9;
    // } else if (n == 3) {
    // contN = 18;
    // }
    // int contI = 0;
    // if (i == 1) {
    // contI = 0;
    // } else if (i == 2) {
    // contI = 3;
    // } else if (i == 3) {
    // contI = 6;
    // }
    // int contJ = 0;
    // if (j == 1) {
    // contJ = 0;
    // } else if (j == 2) {
    // contJ = 3;
    // } else if (j == 3) {
    // contJ = 6;
    // }
    this.tensor.setElement((k - 1) + contI, (l - 1) + contJ + contN, value);
  }

  /**
   * Set a value in a specified position in a sixth order tensor (Tnmijkl).
   * 
   * @param n
   *          position n = 1,2,3;
   * @param m
   *          position m = 1,2,3;
   * @param i
   *          position i = 1,2,3;
   * @param j
   *          position j = 1,2,3;
   * @param k
   *          position k = 1,2,3;
   * @param l
   *          position l = 1,2,3;
   * @param value
   *          value.
   */
  public void setValue(int n, int m, int i, int j, int k, int l, double value) {

    int dimN = this.getDimension()[0];
    int dimM = this.getDimension()[1];
    int dimI = this.getDimension()[2];
    int dimJ = this.getDimension()[3];
    int dimK = this.getDimension()[4];
    int dimL = this.getDimension()[5];

    int contI = (i - 1) * dimK;
    int contJ = (j - 1) * dimL;
    int contN = (n - 1) * dimI * dimK;
    int contM = (m - 1) * dimJ * dimL;

    // int contN = 0;
    // if (n == 1) {
    // contN = 0;
    // } else if (n == 2) {
    // contN = 9;
    // } else if (n == 3) {
    // contN = 18;
    // }
    // int contM = 0;
    // if (m == 1) {
    // contM = 0;
    // } else if (m == 2) {
    // contM = 9;
    // } else if (m == 3) {
    // contM = 18;
    // }
    // int contI = 0;
    // if (i == 1) {
    // contI = 0;
    // } else if (i == 2) {
    // contI = 3;
    // } else if (i == 3) {
    // contI = 6;
    // }
    // int contJ = 0;
    // if (j == 1) {
    // contJ = 0;
    // } else if (j == 2) {
    // contJ = 3;
    // } else if (j == 3) {
    // contJ = 6;
    // }
    this.tensor.setElement((k - 1) + contI + contN, (l - 1) + contJ + contM, value);
  }

  /**
   * Return a value of an order zero tensor.
   * 
   * @return value.
   */
  public double getValue() {
    return this.tensor.getElement(0, 0);
  }

  /**
   * Return a value in a specified position.
   * 
   * @param i
   *          index
   * @return value
   */
  public double getValue(int i) {
    return this.tensor.getElement(i - 1, 0);
  }

  /**
   * Return a value in a specified position.
   * 
   * @param i
   *          index
   * @param j
   *          index
   * @return value.
   */
  public double getValue(int i, int j) {
    return this.tensor.getElement(i - 1, j - 1);
  }

  /**
   * Return a value in a specified position. Modified for extended tensor
   * definition.
   * 
   * @param n
   *          index
   * @param i
   *          index
   * @param j
   *          index
   * @return value.
   * 
   */
  public double getValue(int n, int i, int j) {

    int dimJ = this.getDimension()[2];
    int contN = (n - 1) * dimJ;

    // int contN = 0;
    // if (this.dimension == 0) {
    // if (n == 1) {
    // contN = 0;
    // } else if (n == 2) {
    // contN = 3;
    // } else if (n == 3) {
    // contN = 6;
    // }
    // } else {
    // contN = (n - 1) * this.dimension;
    // }
    return this.tensor.getElement(i - 1, (j - 1) + contN);
  }

  /**
   * Return a value in a specified position. Modified for extended tensor
   * definition.
   * 
   * @param i
   *          index
   * @param j
   *          index
   * @param k
   *          index
   * @param l
   *          index
   * @return value.
   */
  public double getValue(int i, int j, int k, int l) {

    int dimK = this.getDimension()[2];
    int dimL = this.getDimension()[3];

    int contI = (i - 1) * dimK;
    int contJ = (j - 1) * dimL;
    // int contI = 0;
    // int contJ = 0;
    // if (this.dimension == 0) {
    // if (i == 1) {
    // contI = 0;
    // } else if (i == 2) {
    // contI = 3;
    // } else if (i == 3) {
    // contI = 6;
    // }
    // if (j == 1) {
    // contJ = 0;
    // } else if (j == 2) {
    // contJ = 3;
    // } else if (j == 3) {
    // contJ = 6;
    // }
    // } else {
    // contI = (i - 1) * this.dimension;
    // contJ = (j - 1) * this.dimension;
    // }
    return this.tensor.getElement((k - 1) + contI, (l - 1) + contJ);
  }

  /**
   * Return a value in a specified position. (Modified)
   * 
   * @param n
   *          index
   * @param i
   *          index
   * @param j
   *          index
   * @param k
   *          index
   * @param l
   *          index
   * @return value
   */
  public double getValue(int n, int i, int j, int k, int l) {

    int dimN = this.getDimension()[0];
    int dimI = this.getDimension()[1];
    int dimJ = this.getDimension()[2];
    int dimK = this.getDimension()[3];
    int dimL = this.getDimension()[4];

    int contI = (i - 1) * dimK;
    int contJ = (j - 1) * dimL;
    int contN = (n - 1) * dimL * dimJ;

    // int contN = 0;
    // if (n == 1) {
    // contN = 0;
    // } else if (n == 2) {
    // contN = 9;
    // } else if (n == 3) {
    // contN = 18;
    // }
    // int contI = 0;
    // if (i == 1) {
    // contI = 0;
    // } else if (i == 2) {
    // contI = 3;
    // } else if (i == 3) {
    // contI = 6;
    // }
    // int contJ = 0;
    // if (j == 1) {
    // contJ = 0;
    // } else if (j == 2) {
    // contJ = 3;
    // } else if (j == 3) {
    // contJ = 6;
    // }
    return this.tensor.getElement((k - 1) + contI, (l - 1) + contJ + contN);
  }

  /**
   * Return a value in a specified position.
   * 
   * @param n
   *          index
   * @param m
   *          index
   * @param i
   *          index
   * @param j
   *          index
   * @param k
   *          index
   * @param l
   *          index
   * @return value.
   */
  public double getValue(int n, int m, int i, int j, int k, int l) {

    int dimN = this.getDimension()[0];
    int dimM = this.getDimension()[1];
    int dimI = this.getDimension()[2];
    int dimJ = this.getDimension()[3];
    int dimK = this.getDimension()[4];
    int dimL = this.getDimension()[5];

    int contI = (i - 1) * dimK;
    int contJ = (j - 1) * dimL;
    int contN = (n - 1) * dimI * dimK;
    int contM = (m - 1) * dimJ * dimL;

    // int contN = 0;
    // if (n == 1) {
    // contN = 0;
    // } else if (n == 2) {
    // contN = 9;
    // } else if (n == 3) {
    // contN = 18;
    // }
    // int contM = 0;
    // if (m == 1) {
    // contM = 0;
    // } else if (m == 2) {
    // contM = 9;
    // } else if (m == 3) {
    // contM = 18;
    // }
    // int contI = 0;
    // if (i == 1) {
    // contI = 0;
    // } else if (i == 2) {
    // contI = 3;
    // } else if (i == 3) {
    // contI = 6;
    // }
    // int contJ = 0;
    // if (j == 1) {
    // contJ = 0;
    // } else if (j == 2) {
    // contJ = 3;
    // } else if (j == 3) {
    // contJ = 6;
    // }
    return this.tensor.getElement((k - 1) + contI + contN, (l - 1) + contJ + contM);
  }

  // END OF SET AND GET VALUES
  //////////////////////////////////////////////////////////////////////////////////////////

  //////////////////////////////////////////////////////////////////////////////////////////
  /*
   * SUM OF TENSORS
   */
  //////////////////////////////////////////////////////////////////////////////////////////

  /**
   * Returns the sum of this tensor and t2.
   * 
   * @param t2
   *          the second tensor
   * @return the sum of this tensor and t2.
   */
  public final Tensor add2(Tensor t2) {
    IMatrix aux1 = new IMatrix(this.tensor);
    IMatrix aux2 = new IMatrix(t2.getTensor());
    IMatrix aux3 = new IMatrix(aux1.getNumRow(), aux1.getNumCol());
    aux3.add(aux1, aux2);
    return this.toTensor(aux3, this.getOrder(), this.getDimension());
  }

  /**
   * Returns the difference of this tensor and t2. ONLY SECOND ORDER TENSORS!
   * 
   * @param t2
   *          the second tensor
   * @return the difference of this tensor and t2.
   */
  public final Tensor sub3(Tensor t2) {
    Tensor r = new Tensor(t2.getOrder(), t2.getDimension());
    for (int i = 0; i < r.getNumRow(); i++) {
      for (int j = 0; j < r.getNumCol(); j++) {
        double value = this.getElement(i, j) - t2.getElement(i, j);
        r.setElement(i, j, value);
      }
    }
    return r;
  }

  /**
   * Sets the value of this tensor to the sum of this tensor and t2.
   * 
   * @param t2
   *          the second tensor
   */
  public final void add(Tensor t2) {
    IMatrix aux1 = new IMatrix(this.getTensor());
    IMatrix aux2 = new IMatrix(t2.getTensor());
    this.tensor.add(aux1, aux2);
  }

  /**
   * Sets the value of this tensor to the difference of this tensor and t2.
   * 
   * @param t2
   *          the second tensor
   */
  public final void sub2(Tensor t2) {
    IMatrix aux1 = new IMatrix(this.tensor);
    IMatrix aux2 = new IMatrix(t2.getTensor());
    this.tensor.sub(aux1, aux2);
  }

  /**
   * Negates the value of this tensor: this = -this.
   */
  public final void negate() {
    this.tensor.negate();
  }

  /**
   * Sets the value of this tensor equal to the negation of the Tensor
   * parameter.
   * 
   * @param t1
   *          The source tensor.
   * @return the negation of the tensor t1.
   */
  public final Tensor negate(Tensor t1) {
    IMatrix aux1 = new IMatrix(t1.getTensor());
    aux1.negate();
    return this.toTensor(aux1);
  }

  /**
   * Returns the difference of tensors t1 and t2.
   * 
   * @param t1
   *          the first tensor
   * @param t2
   *          the second tensor
   * @return the difference of tensors t1 and t2.
   */
  public final Tensor sub(Tensor t1, Tensor t2) {
    IMatrix aux1 = new IMatrix(t1.getTensor());
    IMatrix aux2 = new IMatrix(t2.getTensor());
    IMatrix aux3 = new IMatrix(this.getNumRow(t1), this.getNumCol(t1));
    aux3.sub(aux1, aux2);
    return this.toTensor(aux3, t1.getOrder(), t1.getDimension());
  }

  /**
   * Places the matrix values into this tensor.
   * 
   * @param m
   *          the matrix.
   * @return the tensor.
   */
  private Tensor toTensor(IMatrix m) {
    Tensor t = null;
    if (m.getNumRow() == 1 && m.getNumCol() == 1) {
      t = new Tensor(0);
      t.setElement(0, 0, m.getElement(0, 0));
    } else if (m.getNumRow() == 3 && m.getNumCol() == 1) {
      t = new Tensor(1);
      t.setElement(0, 0, m.getElement(0, 0));
      t.setElement(1, 0, m.getElement(1, 0));
      t.setElement(2, 0, m.getElement(2, 0));
    } else if (m.getNumRow() == 3 && m.getNumCol() == 3) {
      t = new Tensor(2);
      for (int i = 0; i < 3; i++) {
        for (int j = 0; j < 3; j++) {
          t.setElement(i, j, m.getElement(i, j));
        }
      }
    } else if (m.getNumRow() == 9 && m.getNumCol() == 1) {
      t = new Tensor(2);
      int cont = 0;
      for (int i = 0; i < 3; i++) {
        for (int j = 0; j < 3; j++) {
          t.setElement(i, j, m.getElement(cont, 0));
          cont++;
        }
      }
    } else if (m.getNumRow() == 3 && m.getNumCol() == 9) {
      t = new Tensor(3);
      for (int i = 0; i < 3; i++) {
        for (int j = 0; j < 9; j++) {
          t.setElement(i, j, m.getElement(i, j));
        }
      }
    } else if (m.getNumRow() == 9 && m.getNumCol() == 3) {
      t = new Tensor(3);
      m.transpose();
      for (int i = 0; i < 3; i++) {
        for (int j = 0; j < 9; j++) {
          t.setElement(i, j, m.getElement(i, j));
        }
      }
    } else if (m.getNumRow() == 9 && m.getNumCol() == 9) {
      t = new Tensor(4);
      for (int i = 0; i < 9; i++) {
        for (int j = 0; j < 9; j++) {
          t.setElement(i, j, m.getElement(i, j));
        }
      }
    }
    return t;
  }

  /**
   * Place the matrix values in a tensor with specified order and dimension.
   * 
   * @param mat
   *          the matrix to be placed in a tensor
   * @param ord
   *          the order of the tensor
   * @param dim
   *          the dimension the tensor
   * @return the new tensor
   */
  private Tensor toTensor(IMatrix mat, int ord, int[] dim) {
    Tensor t = new Tensor(ord, dim);
    t.setTensor(mat);
    return t;
  }

  // END OF SUM OF TENSORS
  //////////////////////////////////////////////////////////////////////////////////////////

  /**
   * Returns the scalar product of a third order tensor with another one of
   * third order, resulting in a fourth order tensor. PS: If some of the third
   * order tensors will be transposed, these will not have to be transposed
   * before calling the method.
   * 
   * @param m2
   *          The second third order tensor.
   * @return the fourth order tensor.
   */
  public Tensor ijkDOTimn(Tensor m2) {
    Tensor m = new Tensor(4);
    m.setZero();
    int a = 1;
    int b = 1;
    int c = 0;
    int d = 0;
    for (int i = 1; i < 10; i++) {
      c = c + 1;
      if (c == 4) {
        c = 1;
        a = a + 1;
        if (a == 4) {
          a = 1;
        }
      }
      for (int j = 1; j < 10; j++) {
        d = d + 1;
        if (d == 4) {
          d = 1;
          b = b + 1;
          if (b == 4) {
            b = 1;
          }
        }
        double aux = 0.0;
        for (int k = 1; k < 4; k++) {
          aux = aux + this.getElement(a - 1, b - 1 + (k - 1) * 3) * m2.getElement(c - 1, d - 1 + (k - 1) * 3);

        }
        m.setElement(i - 1, j - 1, aux);
      }
    }
    return m;
  }

  /**
   * Returns the scalar product of a third order tensor (this) with another one
   * of first order, resulting in a second order tensor.
   * 
   * @param m2
   *          The first order tensor.
   * @return the second order tensor.
   */
  public Tensor ijkDOTi(Tensor m2) {
    IMatrix a = new IMatrix(this.tensor);
    IMatrix b = new IMatrix(9, 3);
    b.setElement(0, 0, m2.getElement(0, 0));
    b.setElement(1, 1, m2.getElement(0, 0));
    b.setElement(2, 2, m2.getElement(0, 0));
    b.setElement(3, 0, m2.getElement(1, 0));
    b.setElement(4, 1, m2.getElement(1, 0));
    b.setElement(5, 2, m2.getElement(1, 0));
    b.setElement(6, 0, m2.getElement(2, 0));
    b.setElement(7, 1, m2.getElement(2, 0));
    b.setElement(8, 2, m2.getElement(2, 0));
    IMatrix ab = new IMatrix(3, 3);
    ab.mul(a, b);
    return this.toTensor(ab);
  }

  /**
   * Returns the scalar product of a transpose third order tensor (this) with
   * another one of first order, resulting in a second order tensor.
   * 
   * <P>PS: The third order tensor (this) does not have to be transposed.
   * 
   * @param m2
   *          The first order tensor.
   * @return the second order tensor.
   */
  public Tensor ijkTransposeDOTi(Tensor m2) {
    return m2.iDOTijk(this);
  }

  /**
   * Return the order this tensor.
   * 
   * @return order the order this tensor.
   */
  public int getOrder() {
    return order;
  }

  /**
   * @param order
   *          the order to set
   */
  public void setOrder(int order) {
    this.order = order;
  }

  /**
   * Retrieves the value at the specified row and column of this tensor.
   * 
   * @param row
   *          the row number to be retrieved (zero indexed)
   * @param column
   *          the column number to be retrieved (zero indexed)
   * @return the value at the indexed element
   */
  public final double getElement(int row, int column) {
    return this.tensor.getElement(row, column);
  }

  /**
   * Modifies the value at the specified row and column of this tensor.
   * 
   * @param row
   *          the row number to be modified (zero indexed)
   * @param column
   *          the column number to be modified (zero indexed)
   * @param value
   *          the new tensor element value
   */
  public final void setElement(int row, int column, double value) {
    this.tensor.setElement(row, column, value);
  }

  /**
   * Returns the fourth order symmetric identity tensor.
   * 
   * <P>The Unit Testing was performed in this method. (OK!!!!)
   * 
   * @return the fourth order symmetric identity tensor.
   */
  public Tensor symmetricIdentity() {
    Tensor iSym = new Tensor(4);
    iSym.setZero();
    iSym.setValue(1, 1, 1, 1, 1.0);
    iSym.setValue(2, 2, 2, 2, 1.0);
    iSym.setValue(3, 3, 3, 3, 1.0);
    iSym.setValue(1, 2, 2, 1, 0.5);
    iSym.setValue(2, 1, 1, 2, 0.5);
    iSym.setValue(3, 1, 1, 3, 0.5);
    iSym.setValue(1, 2, 1, 2, 0.5);
    iSym.setValue(2, 1, 2, 1, 0.5);
    iSym.setValue(3, 1, 3, 1, 0.5);
    iSym.setValue(1, 3, 1, 3, 0.5);
    iSym.setValue(2, 3, 2, 3, 0.5);
    iSym.setValue(3, 2, 3, 2, 0.5);
    iSym.setValue(1, 3, 3, 1, 0.5);
    iSym.setValue(2, 3, 3, 2, 0.5);
    iSym.setValue(3, 2, 2, 3, 0.5);
    return iSym;
  }

  /**
   * Returns the fourth order antisymmetric identity tensor.
   * 
   * @return the fourth order antisymmetric identity tensor.
   */
  public Tensor antiSymmetricIdentity() {
    Tensor iAntiSym = new Tensor(4);
    iAntiSym.setElement(0, 4, 0.5);
    iAntiSym.setElement(0, 8, 0.5);
    iAntiSym.setElement(1, 3, -0.5);
    iAntiSym.setElement(2, 6, -0.5);
    iAntiSym.setElement(3, 1, -0.5);
    iAntiSym.setElement(4, 0, 0.5);
    iAntiSym.setElement(4, 8, 0.5);
    iAntiSym.setElement(5, 7, -0.5);
    iAntiSym.setElement(6, 2, -0.5);
    iAntiSym.setElement(7, 5, -0.5);
    iAntiSym.setElement(8, 0, 0.5);
    iAntiSym.setElement(8, 4, 0.5);
    return iAntiSym;
  }

  /**
   * Returns the kronecker product between the this tensor and the tensor t2.
   * The kronecker product creates higher dimensional objects.
   * 
   * @param t2
   *          The second tensor.
   * @return The kronecker product.
   */
  public Tensor kroneckerProduct(Tensor t2) {
    IMatrix aux1 = new IMatrix(this.tensor);
    IMatrix aux2 = new IMatrix(t2.getTensor());
    IMatrix aux3 = aux1.kroneckerProduct(aux2);
    return this.toTensor(aux3);
  }

  /**
   * Returns the number of colmuns of the tensor t1.
   * 
   * @param t1
   *          The tensor for which if it desires to know the number of columns
   *          when this is represented as a matrix.
   * @return number of columns of the tensor t1.
   */
  private int getNumCol(Tensor t1) {
    return t1.getTensor().getNumCol();
  }

  /**
   * Returns the number of rows of the tensor t1.
   * 
   * @param t1
   *          The tensor for which if it desires to know the line number when
   *          this is represented as a matrix.
   * @return number of rows of the tensor t1.
   */
  private int getNumRow(Tensor t1) {
    return t1.getTensor().getNumRow();
  }

  /**
   * Returns the number of colmuns of this tensor.
   * 
   * @return number of columns of this tensor.
   */
  public int getNumCol() {
    return this.tensor.getNumCol();
  }

  /**
   * Returns the number of rows of this tensor.
   * 
   * @return number of rows of this tensor.
   */
  public int getNumRow() {
    return this.tensor.getNumRow();
  }

  /**
   * Returns the value of the scalar multiplication of the scale factor with the
   * this tensor.
   * 
   * @param s
   *          The scalar value
   * @return The value of the scalar multiplication of the scale factor with the
   *         this tensor.
   */
  public Tensor scale(double s) {
    this.tensor.scale(s);
    return this;
  }

  /**
   * Returns the value of the scalar multiplication of the scale factor with the
   * this tensor.
   * 
   * @param s
   *          The scalar value
   * @return The value of the scalar multiplication of the scale factor with the
   *         this tensor.
   */
  public Tensor scale2(double s) {
    Tensor r = new Tensor(this.getOrder(), this.getDimension());
    r.setTensor(this.getTensor());
    r.scale(s);
    return r;
  }

  /**
   * Returns all the values of the tensor t1 to zero.
   * 
   * @param t1
   *          the tensor that will be zeroed.
   * @return all the values of the tensor t1 to zero.
   */
  public Tensor setZero(Tensor t1) {
    t1.getTensor().setZero();
    return t1;
  }

  /**
   * Returns all the values of the tensor t1 to zero.
   */
  public final void setZero() {
    this.getTensor().setZero();
  }

  /**
   * This method return the result of a product between two second order tensor
   * resulting in a fourth order tensor: Rijkl = Pij x Qkl.
   * 
   * @param m2
   *          a second order tensor.
   * @return a fourth order tensor.
   */
  public Tensor ijVECklSYM(Tensor m2) {
    Tensor r = new Tensor(4);
    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        for (int k = 1; k <= 3; k++) {
          for (int l = 1; l <= 3; l++) {
            double value = 0.5 * (this.getValue(i, k) * m2.getValue(j, l) + this.getValue(i, l) * m2.getValue(j, k));
            r.setValue(i, j, k, l, value);
          }
        }
      }
    }
    return r;
  }

  /**
   * This method return the result of a product between two second order tensor
   * resulting in a fourth order tensor: Rijkl = Pij x Qkl.
   * 
   * @param m2
   *          a second order tensor.
   * @return a fourth order tensor.
   */
  public Tensor ikDOTkj(Tensor m2) {
    Tensor r = new Tensor(2);
    for (int i = 0; i < this.getNumRow(); i++) {
      for (int j = 0; j < this.getNumCol(); j++) {
        for (int k = 0; k < this.getNumRow(); k++) {
          r.setElement(i, j, r.getElement(i, j) + this.getElement(i, k) * m2.getElement(k, j));
        }
      }
    }
    return r;
  }

  /**
   * This method return the result of a product between two fourth order tensor
   * resulting in a fourth order tensor: Rijkl = Pijnm x Qnmkl.
   * 
   * @param t
   *          a fourth order tensor.
   * @return a fourth order tensor.
   */
  public Tensor ijnmDOTnmkl(Tensor t) {
    Tensor r = new Tensor(4);
    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        for (int k = 1; k <= 3; k++) {
          for (int l = 1; l <= 3; l++) {
            double value = 0.0;
            for (int n = 1; n <= 3; n++) {
              for (int m = 1; m <= 3; m++) {
                value += this.getValue(i, j, n, m) * t.getValue(n, m, k, l);
              }
            }
            r.setValue(i, j, k, l, value);
          }
        }
      }
    }
    return r;
  }

  /**
   * This method return the result of a dot product between a fifth order tensor
   * and a second order tensor resulting in a third order tensor: Rmij = Pmijkl
   * x Qkl.
   * 
   * @param m2
   *          a third order tensor.
   * @return a third order tensor.
   */
  public Tensor mijklDOTkl(Tensor m2) {
    Tensor r = new Tensor(3);
    IMatrix aux = new IMatrix(3, 9);
    aux.setZero();
    for (int a = 0; a < 3; a++) {
      for (int b = 0; b < 3; b++) {
        double v1 = 0.0;
        double v2 = 0.0;
        double v3 = 0.0;
        for (int c = 0; c < 3; c++) {
          for (int d = 0; d < 3; d++) {
            v1 = v1 + this.getElement(3 * a + c, 3 * b + d) * m2.getElement(c, d);
            v2 = v2 + this.getElement(3 * a + c, 3 * b + d + 9) * m2.getElement(c, d);
            v3 = v3 + this.getElement(3 * a + c, 3 * b + d + 18) * m2.getElement(c, d);
          }
        }
        aux.setElement(a, b, v1);
        aux.setElement(a, b + 3, v2);
        aux.setElement(a, b + 6, v3);
      }
    }
    r.setTensor(aux);
    return r;
  }

  /**
   * This method return the result of a dot product between a second order
   * tensor and a sixth order tensor resulting in a fourth order tensor: Rijkl =
   * Pnm x Qnmijkl.
   * 
   * @param m2
   *          a sixth order tensor.
   * @return a sixth order tensor.
   */
  public Tensor ijklpqDOTmpq(Tensor m2) {
    Tensor r = new Tensor(5);

    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        for (int k = 1; k <= 3; k++) {
          for (int l = 1; l <= 3; l++) {
            for (int n = 1; n <= 3; n++) {
              double value = 0.0;
              for (int p = 1; p <= 3; p++) {
                for (int q = 1; q <= 3; q++) {
                  value += this.getValue(i, j, k, l) * m2.getValue(n, p, q);
                }
              }
              r.setValue(n, i, j, k, l, value);
            }
          }
        }
      }
    }
    return r;
  }

  /**
   * This method return the result of a dot product between a second order
   * tensor and a sixth order tensor resulting in a fourth order tensor: Rijkl =
   * Pnm x Qnmijkl.
   * 
   * @param m2
   *          a sixth order tensor.
   * @return a sixth order tensor.
   */
  public Tensor pqijklDOTpq(Tensor m2) {
    Tensor r = new Tensor(4);
    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        for (int k = 1; k <= 3; k++) {
          for (int l = 1; l <= 3; l++) {
            double value = 0.0;
            for (int p = 1; p <= 3; p++) {
              for (int q = 1; q <= 3; q++) {
                value += this.getValue(p, q, i, j, k, l) * m2.getValue(p, q);
                r.setValue(i, j, k, l, value);
              }
            }
          }
        }
      }
    }
    return r;
  }

  /**
   * This method return the result of a kronecker product between a fourth order
   * tensor and a second order tensor resulting in a sixth order tensor: Rnmijkl
   * = Qijkl x Pnm.
   * 
   * @param p
   *          a second order tensor.
   * @return r sixth order tensor.
   */
  public Tensor ijklVECnm(Tensor p) {
    Tensor r = new Tensor(6);
    int row = 0;
    int col = 0;
    for (int n = 0; n < 3; n++) {
      for (int m = 0; m < 3; m++) {
        for (int i = 0; i < this.getNumRow(); i++) {
          for (int j = 0; j < this.getNumCol(); j++) {
            r.setElement(i + row, j + col, this.getElement(i, j) * p.getElement(n, m));
          }
        }
        col += 9;
        if (col == r.getNumCol()) {
          col = 0;
        }
      }
      row += 9;
    }
    return r;
  }

  /**
   * @param p
   *          tensor
   * @return tensor.
   */
  public Tensor ikVECjl(Tensor p) {
    Tensor r = new Tensor(4);
    for (int i = 1; i <= 3; i++) {
      for (int k = 1; k <= 3; k++) {
        for (int j = 1; j <= 3; j++) {
          for (int l = 1; l <= 3; l++) {
            r.setValue(i, j, k, l, this.getValue(i, k) * p.getValue(j, l));
          }
        }
      }
    }
    return r;
  }

  /**
   * @param p
   *          tensor
   * @return tensor.
   */
  public Tensor ilVECjk(Tensor p) {
    Tensor r = new Tensor(4);
    for (int i = 1; i <= 3; i++) {
      for (int k = 1; k <= 3; k++) {
        for (int j = 1; j <= 3; j++) {
          for (int l = 1; l <= 3; l++) {
            r.setValue(i, j, k, l, this.getValue(i, l) * p.getValue(j, k));
          }
        }
      }
    }
    return r;
  }

  /**
   * This method return the result of a kronecker product between two tensors.
   * 
   * @param p
   *          a second order tensor.
   * @return r the result tensor.
   */
  public Tensor kronecker(Tensor p) {
    Tensor r = new Tensor(this.getOrder() * p.getOrder());
    int row = 0;
    int col = 0;
    for (int n = 0; n < p.getNumRow(); n++) {
      for (int m = 0; m < p.getNumCol(); m++) {
        for (int i = 0; i < this.getNumRow(); i++) {
          for (int j = 0; j < this.getNumCol(); j++) {
            r.setElement(i + row, j + col, this.getElement(i, j) * p.getElement(n, m));
          }
        }
        col += this.getNumCol();
        if (col == r.getNumCol()) {
          col = 0;
        }
      }
      row += 9;
    }
    return r;
  }

  /**
   * This method transform a second order tensor in a column matrix in
   * accordance with the tensor definition. Enter the tensor T: [t11 t12 t13] T
   * = [t21 t22 t23] [t31 t32 t33] returns the column matrix v: [t11] [t12]
   * [t13] [t21] v = [t22] [t23] [t31] [t32] [t33]
   * 
   * @return a column matrix.
   */
  public IMatrix secondOrderToVector() {
    IMatrix r = new IMatrix(9, 1);
    r.setZero();
    if (this.order == 2) {
      r.setElement(0, 0, this.getElement(0, 0));
      r.setElement(1, 0, this.getElement(0, 1));
      r.setElement(2, 0, this.getElement(0, 2));
      r.setElement(3, 0, this.getElement(1, 0));
      r.setElement(4, 0, this.getElement(1, 1));
      r.setElement(5, 0, this.getElement(1, 2));
      r.setElement(6, 0, this.getElement(2, 0));
      r.setElement(7, 0, this.getElement(2, 1));
      r.setElement(8, 0, this.getElement(2, 2));
    } else {
      return null;
    }
    return r;
  }

  /**
   * This method transform a "sub" second order tensor of a third order tensor
   * in a column matrix in accordance with the tensor definition. Enter the
   * tensor third order Tmij:
   * 
   * <P>n=1 n=2 n=3 ______________ ______________ ______________ 
   * T =<br>
   * [ t111 t112 t113 | t211 t212 t213 | t311 t312 t313 ]<br>
   * [ t121 t122 t123 | t221 t222 t223 | t321 t322 t323 ]<br>
   * [ t131 t132 t133 | t231 t232 t233 | t331 t332 t333 ]<br>
   * 
   * <P>Returns the column matrix v respective to the parameter n:
   * 
   * <P>if n = 1 if n = 2 if n = 3 [t111] [t211] [t311] [t112] [t212] [t312] [t113]
   * [t213] [t313] [t121] [t221] [t321] v = [t122] ; v = [t222] ; v = [t322] ;
   * [t123] [t223] [t323] [t131] [t231] [t331] [t132] [t232] [t332] [t133]
   * [t233] [t333]
   * 
   * @param n
   *          index
   * @return a column matrix.
   */
  public IMatrix thirdOrderToVector(int n) {
    IMatrix r = new IMatrix(9, 1);
    r.setZero();
    if (this.order == 3) {
      r.setElement(0, 0, this.getElement(0, 0 + 3 * n - 3));
      r.setElement(1, 0, this.getElement(0, 1 + 3 * n - 3));
      r.setElement(2, 0, this.getElement(0, 2 + 3 * n - 3));
      r.setElement(3, 0, this.getElement(1, 0 + 3 * n - 3));
      r.setElement(4, 0, this.getElement(1, 1 + 3 * n - 3));
      r.setElement(5, 0, this.getElement(1, 2 + 3 * n - 3));
      r.setElement(6, 0, this.getElement(2, 0 + 3 * n - 3));
      r.setElement(7, 0, this.getElement(2, 1 + 3 * n - 3));
      r.setElement(8, 0, this.getElement(2, 2 + 3 * n - 3));
    } else {
      return null;
    }
    return r;
  }

  /**
   * Return the IMatrix.
   * 
   * @return the tensor the IMatrix.
   */
  public IMatrix getTensor() {
    return tensor;
  }

  /**
   * Set the IMatrix to tensor.
   * 
   * @param tensor
   *          the tensor to set
   */
  public void setTensor(IMatrix tensor) {
    int numRow = tensor.getNumRow();
    int numCol = tensor.getNumCol();
    for (int i = 0; i < numRow; i++) {
      for (int j = 0; j < numCol; j++) {
        this.tensor.setElement(i, j, tensor.getElement(i, j));
      }
    }
  }

  // ------------------------------------------------------------------------------------------------------------------------------------------------------------------------
  // New tensorial operations used for Microplanes Unified Models
  // ------------------------------------------------------------------------------------------------------------------------------------------------------------------------

  /**
   * Returns the sum between one second order tensor and other second order
   * tensor.
   * 
   * @param tensor2
   *          The second order tensor.
   * @return The second order tensor.
   */
  public Tensor ijADDij(Tensor tensor2) {
    Tensor t2 = new Tensor(4);
    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        double value = 0.0;
        value = this.getValue(i, j) + tensor2.getValue(i, j);
        t2.setValue(i, j, value);
      }
    }
    return t2;
  }

  /**
   * Returns the sum between one fourth order tensor and other fourth order
   * tensor.
   * 
   * @param tensor4
   *          The fourth order tensor.
   * @return The fourth order tensor.
   */
  public Tensor ijklADDijkl(Tensor tensor4) {

    int dimI = this.getDimension()[0];
    int dimJ = this.getDimension()[0];
    int dimK = this.getDimension()[0];
    int dimL = this.getDimension()[0];

    int[] dim = this.getDimension();

    Tensor t4 = new Tensor(4, dim);
    for (int i = 1; i <= dimI; i++) {
      for (int j = 1; j <= dimJ; j++) {
        for (int k = 1; k <= dimK; k++) {
          for (int l = 1; l <= dimL; l++) {
            double value = 0.0;
            value = this.getValue(i, j, k, l) + tensor4.getValue(i, j, k, l);
            t4.setValue(i, j, k, l, value);
          }
        }
      }
    }
    return t4;
  }

  /**
   * Returns the sum between one fourth order tensor and other fourth order
   * tensor.
   * 
   * @param tensor4
   *          The fourth order tensor.
   * @param otherTensor
   *          The fourth order tensor.
   */
  public final void ijklADDijkl(Tensor tensor4, Tensor otherTensor) {
    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        for (int k = 1; k <= 3; k++) {
          for (int l = 1; l <= 3; l++) {
            double value = 0.0;
            value = tensor4.getValue(i, j, k, l) + otherTensor.getValue(i, j, k, l);
            tensor4.setValue(i, j, k, l, value);
          }
        }
      }
    }
  }

  // End Temporary Methods -------------------------------

  /**
   * Returns the contractions between a third order tensor with another third
   * order tensor, resulting in a fourth order tensor.
   * 
   * <P>The Unit Testing was performed in this method. (1-OK!!!!)
   * 
   * @param t3
   *          The third order tensor.
   * @return The fourth order tensor.
   */
  public Tensor pijDOTpkl(Tensor t3) {
    Tensor t4 = new Tensor(4);
    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        for (int k = 1; k <= 3; k++) {
          for (int l = 1; l <= 3; l++) {
            double value = 0.0;
            for (int p = 1; p <= 3; p++) {
              value += this.getValue(p, i, j) * t3.getValue(p, k, l);
            }
            t4.setValue(i, j, k, l, value);
          }
        }
      }
    }
    return t4;
  }

  /**
   * Returns the contractions between a third order tensor with another first
   * order tensor, resulting in a second order tensor.
   * 
   * <P>Unit testing performed in this method. (2-OK!!!!)
   * 
   * @param t1
   *          The first order tensor.
   * @return The second order tensor.
   */
  public Tensor pijDOTp(Tensor t1) {
    Tensor t2 = new Tensor(2);
    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        double value = 0.0;
        for (int p = 1; p <= 3; p++) {
          value += this.getValue(p, i, j) * t1.getValue(p);
        }
        t2.setValue(i, j, value);
      }
    }
    return t2;
  }

  /**
   * Returns the contractions between a first order tensor with another third
   * order tensor, resulting in a second order tensor.
   * 
   * <P>Unit testing performed in this method. (OK!!!!)
>>>>>>> refs/heads/style
   * 
   * @param t3
   *          The third order tensor.
   * @return The second order tensor.
   */
  public Tensor pDOTpkl(Tensor t3) {
    Tensor t2 = new Tensor(2);
    for (int k = 1; k <= 3; k++) {
      for (int l = 1; l <= 3; l++) {
        double value = 0.0;
        for (int p = 1; p <= 3; p++) {
          value += this.getValue(p) * t3.getValue(p, k, l);
        }
        t2.setValue(k, l, value);
      }
    }
    return t2;
  }

  /**
   * Returns the contractions between a third order tensor with another second
   * order tensor, resulting in a first order tensor.
   * 
   * @param t2
   *          The second order tensor.
   * @return The first order tensor.
   */
  public Tensor ijkDOTij(Tensor t2) {
    Tensor t1 = new Tensor(1);
    for (int k = 1; k <= 3; k++) {
      double value = 0.0;
      for (int j = 1; j <= 3; j++) {
        for (int i = 1; i <= 3; i++) {
          value += this.getValue(i, j, k) * t2.getValue(j, i);
        }
      }
      t1.setValue(k, value);
    }
    return t1;
  }

  /**
   * Returns the Deviatoric part of the Fourth Order Tensor.
   * 
   * @return The Deviatoric part of the the Fourth Order Tensor.
   */
  public Tensor deviatoricIdentity() {
    Tensor iDev = new Tensor(4);
    iDev.setZero();
    iDev.setValue(1, 1, 1, 1, 2.0 / 3.0);
    iDev.setValue(2, 2, 1, 1, -1.0 / 3.0);
    iDev.setValue(3, 3, 1, 1, -1.0 / 3.0);
    iDev.setValue(1, 1, 2, 2, -1.0 / 3.0);
    iDev.setValue(2, 2, 2, 2, 2.0 / 3.0);
    iDev.setValue(3, 3, 2, 2, -1.0 / 3.0);
    iDev.setValue(1, 1, 3, 3, -1.0 / 3.0);
    iDev.setValue(2, 2, 3, 3, -1.0 / 3.0);
    iDev.setValue(3, 3, 3, 3, 2.0 / 3.0);
    iDev.setValue(1, 2, 1, 2, 1.0 / 2.0);
    iDev.setValue(2, 1, 1, 2, 1.0 / 2.0);
    iDev.setValue(3, 1, 1, 3, 1.0 / 2.0);
    iDev.setValue(1, 2, 2, 1, 1.0 / 2.0);
    iDev.setValue(2, 1, 2, 1, 1.0 / 2.0);
    iDev.setValue(3, 1, 3, 1, 1.0 / 2.0);
    iDev.setValue(1, 3, 1, 3, 1.0 / 2.0);
    iDev.setValue(2, 3, 2, 3, 1.0 / 2.0);
    iDev.setValue(3, 2, 2, 3, 1.0 / 2.0);
    iDev.setValue(1, 3, 3, 1, 1.0 / 2.0);
    iDev.setValue(2, 3, 3, 2, 1.0 / 2.0);
    iDev.setValue(3, 2, 3, 2, 1.0 / 2.0);
    return iDev;
  }

  /**
   * Returns the volumetric part of the fourth order identity tensor.
   * 
   * @return The volumetric part of the fourth order identity tensor.
   */
  public Tensor volumetricIdentity() {
    Tensor iVol = new Tensor(4);
    iVol.setZero();
    iVol.setValue(1, 1, 1, 1, 1.0 / 3.0);
    iVol.setValue(1, 1, 2, 2, 1.0 / 3.0);
    iVol.setValue(1, 1, 3, 3, 1.0 / 3.0);
    iVol.setValue(2, 2, 1, 1, 1.0 / 3.0);
    iVol.setValue(2, 2, 2, 2, 1.0 / 3.0);
    iVol.setValue(2, 2, 3, 3, 1.0 / 3.0);
    iVol.setValue(3, 3, 1, 1, 1.0 / 3.0);
    iVol.setValue(3, 3, 2, 2, 1.0 / 3.0);
    iVol.setValue(3, 3, 3, 3, 1.0 / 3.0);
    return iVol;
  }

  /**
   * Returns the scalar product of a fourth order tensor with another one of
   * second order, resulting in a second order tensor.
   * 
   * @param m2
   *          The second third order tensor.
   * @return the second order tensor.
   */
  public Tensor klDOTklij(Tensor m2) {
    Tensor m = new Tensor(2);
    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        double value = 0.0;
        for (int k = 1; k <= 3; k++) {
          for (int l = 1; l <= 3; l++) {
            value += this.getValue(k, l) * m2.getValue(k, l, i, j);
          }
        }
        m.setValue(i, j, value);
      }
    }
    return m;
  }

  // ------------------------------------------------------------------------------------------------------------------------------------------------------------------------
  // The next methods are duplicated.
  // ------------------------------------------------------------------------------------------------------------------------------------------------------------------------

  // /**
  // * Returns the deviatoric part of the fourth order identity tensor.
  // *
  // * The Unit Testing was performed in this method. (OK!!!!) Its method is
  // equal the method "deviatoricFourOrderTensor()". Deleting!
  // *
  // * @return the deviatoric part of the fourth order identity tensor.
  // */
  // public Tensor deviatoricIdentity() {
  // Tensor iSym = this.symmetricIdentity();
  // Tensor iVol = this.volumetricIdentity();
  // return this.sub(iSym, iVol);
  // }

  @Override
  public String toString() {
    String s = "\n";
    s += "Order: " + order + "\n";
    s += "Dimensions: " + Arrays.toString(dimension) + "\n";
    s += tensor.toString() + "\n";
    return s;
  }

  // ------------------------------------------------------------------------------------------------------------------------------------------------------------------------
  /*
   * New set of methods realized in order to extend the new constitutive model
   * framework to micro-morphic materials. This set of methods realizes an
   * extended definition of tensor, characterized by and order (e.i. the number
   * of indexes) and by a dimension (e.i. the range of variation of each index,
   * assumed to be the same for each index). This formulation extends the
   * previous one where the range of each index was three.
   */
  // ------------------------------------------------------------------------------------------------------------------------------------------------------------------------

  // /**
  // * Returns the total contraction of this tensor with the indicated tensor,
  // * e.g. Cij = Aijkl Bkl or Ckl = Bij Aijkl.
  // * The Unit Testing was performed in this method.
  // * @param tn the indicated tensor
  // * @return the total contraction of this tensor with the indicated one
  // */
  // public Tensor cont(Tensor tn) {
  // Tensor t = null;
  // int ord1 = this.order;
  // int ord2 = tn.getOrder();
  // if (ord1 == ord2) { //Tensors with the same order
  // switch (ord1) {
  // //case 0:
  // //
  // // break;
  // case 1:
  // t = this.iCONTi(this, tn); //Ai Bi
  // break;
  // case 2:
  // t = this.ijCONTij(this, tn); //Aij Bij
  // break;
  // case 3:
  // t = ijkCONTijk(this, tn); //Aijk Bijk
  // break;
  // case 4:
  // t = this.ijklCONTijkl(this, tn); //Aijkl Bijkl
  // break;
  // default:
  // break;
  // } //End of switch
  // } else if (ord1 > ord2) {
  // switch (ord1) {
  // case 2: //Aij Bj
  // t = this.ijCONTj(this, tn);
  // break;
  // case 3: //Aijk Bjk or Aijk Bk
  // if (ord2 == 1) {
  // t = this.ijkCONTk(this, tn); //Aijk Bk
  // } else if (ord2 == 2) {
  // t = this.ijkCONTjk(this, tn); //Aijk Bjk
  // }
  // break;
  // case 4: //Aijkl Bjkl or Aijkl Bkl or Aijkl Bl
  // if (ord2 == 1) {
  // t = this.ijklCONTl(this, tn); //Aijkl Bl
  // } else if (ord2 == 2) {
  // t = this.ijklCONTkl(this, tn); //Aijkl Bkl
  // } else if (ord2 == 3) {
  // t = this.ijklCONTjkl(this, tn); //Aijkl Bjkl
  // }
  // break;
  // default:
  // break;
  // } //End of switch
  // } else if (ord1 < ord2) {
  // switch (ord1) {
  // case 1: //Ai Bij or Ai Bijk or Ai Bijkl
  // if (ord2 == 2) {
  // t = this.iCONTij(this, tn); //Ai Bij
  // } else if (ord2 == 3) {
  // t = this.iCONTijk(this, tn); //Ai Bijk
  // } else if (ord2 == 4) {
  // t = this.iCONTijkl(this, tn); //Ai Bijkl
  // }
  // break;
  // case 2: //Aij Bijk or Aij Bijkl
  // if (ord2 == 3) {
  // t = this.ijCONTijk(this, tn); //Aij Bijk
  // } else if (ord2 == 4) {
  // t = this.ijCONTijkl(this, tn); //Aij Bijkl
  // }
  // break;
  // case 3: //Aijk Bijkl
  // t = ijkCONTijkl(this, tn);
  // break;
  // default:
  // break;
  // } //End of switch
  // } //End of control over tensors order
  // return t;
  // }
  //
  // /**
  // * Performs the tensor contraction C = Ai Bi.
  // * The Unit Testing was performed in this method.
  // * @param a a first order tensor
  // * @param b a first order tensor
  // * @return a zero order tensor
  // */
  // private Tensor iCONTi(Tensor a, Tensor b) {
  // int dim = a.getDimension();
  // Tensor t = new Tensor(Math.abs(a.getOrder() - b.getOrder()), dim);
  // double c = 0;
  // for (int i = 1; i < dim + 1; i++) {
  // c += a.getValue(i) * b.getValue(i);
  // }
  // t.setValue(c);
  // return t;
  // }
  //
  // /**
  // * Performs the tensor contraction Cj = Ai Bij.
  // * The Unit Testing was performed in this method.
  // * @param a a first order tensor
  // * @param b a second order tensor
  // * @return a first order tensor
  // */
  // private Tensor iCONTij(Tensor a, Tensor b) {
  // int dim = a.getDimension();
  // Tensor t = new Tensor(Math.abs(a.getOrder() - b.getOrder()), dim);
  // for (int j = 1; j < dim + 1; j++) {
  // double c = 0;
  // for (int i = 1; i < dim + 1; i++) {
  // c += a.getValue(i) * b.getValue(i, j);
  // }
  // t.setValue(j, c);
  // }
  // return t;
  // }
  //
  // /**
  // * Performs the tensor contraction Cjk = Ai Bijk.
  // * The Unit Testing was performed in this method.
  // * @param a a first order tensor
  // * @param b a second order tensor
  // * @return a second order tensor
  // */
  // private Tensor iCONTijk(Tensor a, Tensor b) {
  // int dim = a.getDimension();
  // Tensor t = new Tensor(Math.abs(a.getOrder() - b.getOrder()), dim);
  // for (int j = 1; j < dim + 1; j++) {
  // for (int k = 1; k < dim + 1; k++) {
  // double c = 0;
  // for (int i = 1; i < dim + 1; i++) {
  // c += a.getValue(i) * b.getValue(i, j, k);
  // }
  // t.setValue(j, k, c);
  // }
  // }
  // return t;
  // }
  //
  // /**
  // * Performs the tensor contraction Cjkl = Ai Bijkl.
  // * The Unit Testing was performed in this method.
  // * @param a a first order tensor
  // * @param b a fourth order tensor
  // * @return a third order tensor
  // */
  // private Tensor iCONTijkl(Tensor a, Tensor b) {
  // int dim = a.getDimension();
  // Tensor t = new Tensor(Math.abs(a.getOrder() - b.getOrder()), dim);
  // for (int j = 1; j < dim + 1; j++) {
  // for (int k = 1; k < dim + 1; k++) {
  // for (int l = 1; l < dim + 1; l++) {
  // double c = 0;
  // for (int i = 1; i < dim + 1; i++) {
  // c += a.getValue(i) * b.getValue(i, j, k, l);
  // }
  // t.setValue(j, k, l, c);
  // }
  // }
  // }
  // return t;
  // }
  //
  // /**
  // * Performs the tensor contraction C = Aij Bij.
  // * The Unit Testing was performed in this method.
  // * @param a a second order tensor
  // * @param b a second order tensor
  // * @return a zero order tensor
  // */
  // private Tensor ijCONTij(Tensor a, Tensor b) {
  // int dim = a.getDimension();
  // Tensor t = new Tensor(Math.abs(a.getOrder() - b.getOrder()), dim);
  // double c = 0;
  // for (int i = 1; i < dim + 1; i++) {
  // for (int j = 1; j < dim + 1; j++) {
  // c += a.getValue(i, j) * b.getValue(i, j);
  // }
  // }
  // t.setValue(c);
  // return t;
  // }
  //
  // /**
  // * Performs the tensor contraction Ck = Aij Bijk.
  // * The Unit Testing was performed in this method.
  // * @param a a second order tensor
  // * @param b a third order tensor
  // * @return a first order tensor
  // */
  // private Tensor ijCONTijk(Tensor a, Tensor b) {
  // int dim = a.getDimension();
  // Tensor t = new Tensor(Math.abs(a.getOrder() - b.getOrder()), dim);
  // for (int k = 1; k < dim + 1; k++) {
  // double c = 0;
  // for (int i = 1; i < dim + 1; i++) {
  // for (int j = 1; j < dim + 1; j++) {
  // c += a.getValue(i, j) * b.getValue(i, j, k);
  // }
  // }
  // t.setValue(k, c);
  // }
  // return t;
  // }
  //
  // /**
  // * Performs the tensor contraction Ckl = Aij Bijkl.
  // * The Unit Testing was performed in this method.
  // * @param a a second order tensor
  // * @param b a fourth order tensor
  // * @return a third order tensor
  // */
  // private Tensor ijCONTijkl(Tensor a, Tensor b) {
  // int dim = a.getDimension();
  // Tensor t = new Tensor(Math.abs(a.getOrder() - b.getOrder()), dim);
  // for (int k = 1; k < dim + 1; k++) {
  // for (int l = 1; l < dim + 1; l++) {
  // double c = 0;
  // for (int i = 1; i < dim + 1; i++) {
  // for (int j = 1; j < dim + 1; j++) {
  // c += a.getValue(i, j) * b.getValue(i, j, k, l);
  // }
  // }
  // t.setValue(k, l, c);
  // }
  // }
  // return t;
  // }
  //
  // /**
  // * Performs the tensor product C = Aijk Bijk.
  // * The Unit Testing was performed in this method.
  // * @param a a third order tensor
  // * @param b a third order tensor
  // * @return a zero order tensor
  // */
  // private Tensor ijkCONTijk(Tensor a, Tensor b) {
  // int dim = a.getDimension();
  // Tensor t = new Tensor(Math.abs(a.getOrder() - b.getOrder()), dim);
  // double c = 0;
  // for (int i = 1; i < dim + 1; i++) {
  // for (int j = 1; j < dim + 1; j++) {
  // for (int k = 1; k < dim + 1; k++) {
  // c += a.getValue(i, j, k) * b.getValue(i, j, k);
  // }
  // }
  // }
  // t.setValue(c);
  // return t;
  // }
  //
  // /**
  // * Performs the tensor contraction Cl = Aijk Bijkl.
  // * The Unit Testing was performed in this method.
  // * @param a a third order tensor
  // * @param b a fourth order tensor
  // * @return a first order tensor
  // */
  // private Tensor ijkCONTijkl(Tensor a, Tensor b) {
  // int dim = a.getDimension();
  // Tensor t = new Tensor(Math.abs(a.getOrder() - b.getOrder()), dim);
  // for (int l = 1; l < dim + 1; l++) {
  // double c = 0;
  // for (int i = 1; i < dim + 1; i++) {
  // for (int j = 1; j < dim + 1; j++) {
  // for (int k = 1; k < dim + 1; k++) {
  // c += a.getValue(i, j, k) * b.getValue(i, j, k, l);
  // }
  // }
  // }
  // t.setValue(l, c);
  // }
  // return t;
  // }
  //
  // /**
  // * Performs the tensor contraction C = Aijkl Bijkl.
  // * The Unit Testing was performed in this method.
  // * @param a a fourth order tensor
  // * @param b a fourth order tensor
  // * @return a zero order tensor
  // */
  // private Tensor ijklCONTijkl(Tensor a, Tensor b) {
  // int dim = a.getDimension();
  // Tensor t = new Tensor(Math.abs(a.getOrder() - b.getOrder()), dim);
  // double c = 0;
  // for (int i = 1; i < dim + 1; i++) {
  // for (int j = 1; j < dim + 1; j++) {
  // for (int k = 1; k < dim + 1; k++) {
  // for (int l = 1; l < dim + 1; l++) {
  // c += a.getValue(i, j, k, l) * b.getValue(i, j, k, l);
  // }
  // }
  // }
  // }
  // t.setValue(c);
  // return t;
  // }
  //
  // /**
  // * Performs the tensor contraction Ci = Aij Bj.
  // * The Unit Testing was performed in this method.
  // * @param a a second order tensor
  // * @param b a first order tensor
  // * @return a first order tensor
  // */
  // private Tensor ijCONTj(Tensor a, Tensor b) {
  // int dim = a.getDimension();
  // Tensor t = new Tensor(Math.abs(a.getOrder() - b.getOrder()), dim);
  // for (int i = 1; i < dim + 1; i++) {
  // double c = 0;
  // for (int j = 1; j < dim + 1; j++) {
  // c += a.getValue(i, j) * b.getValue(j);
  // }
  // t.setValue(i, c);
  // }
  // return t;
  // }
  //
  // /**
  // * Performs the tensor contraction Cij = Aijk Bk.
  // * The Unit Testing was performed in this method.
  // * @param a a third order tensor
  // * @param b a first order tensor
  // * @return a second order tensor
  // */
  // private Tensor ijkCONTk(Tensor a, Tensor b) {
  // int dim = a.getDimension();
  // Tensor t = new Tensor(Math.abs(a.getOrder() - b.getOrder()), dim);
  // for (int i = 1; i < dim + 1; i++) {
  // for (int j = 1; j < dim + 1; j++) {
  // double c = 0;
  // for (int k = 1; k < dim + 1; k++) {
  // c += a.getValue(i, j, k) * b.getValue(k);
  // }
  // t.setValue(i, j, c);
  // }
  // }
  // return t;
  // }
  //
  // /**
  // * Performs the tensor contraction Cijk = Aijkl Bl.
  // * The Unit Testing was performed in this method.
  // * @param a a fourth order tensor
  // * @param b a first order tensor
  // * @return a third order tensor
  // */
  // private Tensor ijklCONTl(Tensor a, Tensor b) {
  // int dim = a.getDimension();
  // Tensor t = new Tensor(Math.abs(a.getOrder() - b.getOrder()), dim);
  // for (int i = 1; i < dim + 1; i++) {
  // for (int j = 1; j < dim + 1; j++) {
  // for (int k = 1; k < dim + 1; k++) {
  // double c = 0;
  // for (int l = 1; l < dim + 1; l++) {
  // c += a.getValue(i, j, k, l) * b.getValue(l);
  // }
  // t.setValue(i, j, k, c);
  // }
  // }
  // }
  // return t;
  // }
  //
  // /**
  // * Performs the tensor contraction Ci = Aijk Bjk.
  // * The Unit Testing was performed in this method.
  // * @param a a third order tensor
  // * @param b a second order tensor
  // * @return a first order tensor
  // */
  // private Tensor ijkCONTjk(Tensor a, Tensor b) {
  // int dim = a.getDimension();
  // Tensor t = new Tensor(Math.abs(a.getOrder() - b.getOrder()), dim);
  // for (int i = 1; i < dim + 1; i++) {
  // double c = 0;
  // for (int j = 1; j < dim + 1; j++) {
  // for (int k = 1; k < dim + 1; k++) {
  // c += a.getValue(i, j, k) * b.getValue(j, k);
  // }
  // }
  // t.setValue(i, c);
  // }
  // return t;
  // }
  //
  // /**
  // * Performs the tensor contraction Ci = Aijkl Bjkl.
  // * The Unit Testing was performed in this method.
  // * @param a a fourth order tensor
  // * @param b a third order tensor
  // * @return a first order tensor
  // */
  // private Tensor ijklCONTjkl(Tensor a, Tensor b) {
  // int dim = a.getDimension();
  // Tensor t = new Tensor(Math.abs(a.getOrder() - b.getOrder()), dim);
  // for (int i = 1; i < dim + 1; i++) {
  // double c = 0;
  // for (int j = 1; j < dim + 1; j++) {
  // for (int k = 1; k < dim + 1; k++) {
  // for (int l = 1; l < dim + 1; l++) {
  // c += a.getValue(i, j, k, l) * b.getValue(j, k, l);
  // }
  // }
  // }
  // t.setValue(i, c);
  // }
  // return t;
  // }
  //
  // /**
  // * Performs the tensor contraction Cij = Aijkl Bkl.
  // * The Unit Testing was performed in this method.
  // * @param a a fourth order tensor
  // * @param b a second order tensor
  // * @return a second order tensor
  // */
  // private Tensor ijklCONTkl(Tensor a, Tensor b) {
  // int dim = a.getDimension();
  // Tensor t = new Tensor(Math.abs(a.getOrder() - b.getOrder()), dim);
  // for (int i = 1; i < dim + 1; i++) {
  // for (int j = 1; j < dim + 1; j++) {
  // double c = 0;
  // for (int k = 1; k < dim + 1; k++) {
  // for (int l = 1; l < dim + 1; l++) {
  // c += a.getValue(i, j, k, l) * b.getValue(k, l);
  // }
  // }
  // t.setValue(i, j, c);
  // }
  // }
  // return t;
  // }

  /**
   * Returns the deviatoric part of this second order tensor tensor. The Unit
   * Testing was performed in this method.
   * 
   * @return the deviatoric part of this tensor
   */
  public Tensor deviatoric() {
    Tensor t = new Tensor(this.getOrder(), this.getDimension());
    Tensor d = new Tensor(this.getOrder(), this.getDimension());
    d.getTensor().setIdentity();
    // d.scale(-(1.0 / 3.0) * this.trace());
    t = this.add2(d.scale2(-(1.0 / 3.0) * this.trace()));
    return t;
  }

  /**
   * Returns the second order identity tensor, for the informed dimension. The
   * Unit Testing was performed in this method.
   * 
   * @param dim
   *          the informed dimension of the tensor
   * @return the second order identity tensor
   */
  public static Tensor secondOrdId(int dim) {
    Tensor t = new Tensor(2, dim);
    t.setTensor(IMatrix.identity(dim));
    return t;
  }

  /**
   * Returns the second order identity tensor, for the default dimension, equal
   * to 3. The Unit Testing was performed in this method.
   * 
   * @return the second order identity tensor
   */
  public static Tensor secondOrdId() {
    Tensor t = Tensor.secondOrdId(3);
    return t;
  }

  /**
   * Returns the fourth order identity tensor such that A = ID : A, where A is a
   * fourth order tensor, for the informed dimension. The Unit Testing was
   * performed in this method.
   * 
   * @param dim
   *          the specified dimension of the tensor
   * @return the fourth order identity tensor
   */
  public static Tensor fourthOrdId(int dim) {
    Tensor t = new Tensor(4, dim);
    Tensor id1 = Tensor.secondOrdId(dim);
    Tensor id2 = Tensor.secondOrdId(dim);
    for (int i = 1; i <= dim; i++) {
      for (int k = 1; k <= dim; k++) {
        for (int j = 1; j <= dim; j++) {
          for (int l = 1; l <= dim; l++) {
            t.setValue(i, j, k, l, id1.getValue(i, k) * id2.getValue(j, l));
          }
        }
      }
    }
    return t;
  }

  /**
   * Return the fourth-order identity tensor mounted using the informed
   * second-order identity tensor "id", with the rule
   * 
<<<<<<< HEAD
   * ID_ijkl = id_ik id_jl
   * 
   * This method should be used in case of reduced problems (e.g., plane-stress)
=======
   * <P>ID_ijkl = id_ik id_jl
   * 
   * <P>This method should be used in case of reduced problems (e.g., plane-stress)
>>>>>>> refs/heads/style
   * where only active components are considered.
   * 
   * @param id
   *          The informed second-order identity tensor
   * @return The fourth-order identity tensor
   */
  public static Tensor fourthOrdId(Tensor id) {
    int dim = id.getDimension()[0];
    Tensor t = new Tensor(4, dim);
    for (int i = 1; i <= dim; i++) {
      for (int k = 1; k <= dim; k++) {
        for (int j = 1; j <= dim; j++) {
          for (int l = 1; l <= dim; l++) {
            t.setValue(i, j, k, l, id.getValue(i, k) * id.getValue(j, l));
          }
        }
      }
    }
    return t;
  }

  /**
   * Returns the fourth order identity tensor such that A = ID : A, where A is a
   * fourth order tensor, for the default dimension. The Unit Testing was
   * performed in this method.
   * 
   * @return the fourth order identity tensor
   */
  public static Tensor fourthOrdId() {
    Tensor t = Tensor.fourthOrdId(3);
    return t;
  }

  /**
   * Returns the fourth order identity tensor such that At = ID* : A, where A is
   * a fourth order tensor, for the informed dimension. The Unit Testing was
   * performed in this method.
   * 
   * @param dim
   *          the specified dimension of the tensor
   * @return the fourth order identity tensor
   */
  public static Tensor fourthOrdIdT(int dim) {
    Tensor t = new Tensor(4, dim);
    Tensor id1 = Tensor.secondOrdId(dim);
    Tensor id2 = Tensor.secondOrdId(dim);
    for (int i = 1; i <= dim; i++) {
      for (int k = 1; k <= dim; k++) {
        for (int j = 1; j <= dim; j++) {
          for (int l = 1; l <= dim; l++) {
            t.setValue(i, j, k, l, id1.getValue(i, l) * id2.getValue(j, k));
          }
        }
      }
    }
    return t;
  }

  /**
   * Return the fourth-order transpose identity tensor mounted using the
   * informed second-order identity tensor "id", with the rule
   * 
<<<<<<< HEAD
   * ID_ijkl = id_il id_jk
   * 
   * This method should be used in case of reduced problems (e.g., plane-stress)
=======
   * <P>ID_ijkl = id_il id_jk
   * 
   * <P>This method should be used in case of reduced problems (e.g., plane-stress)
>>>>>>> refs/heads/style
   * where only active components are considered.
   * 
   * @param id
   *          The informed second-order identity tensor
   * @return The fourth-order identity tensor
   */
  public static Tensor fourthOrdIdT(Tensor id) {
    int dim = id.getDimension()[0];
    Tensor t = new Tensor(4, dim);
    for (int i = 1; i <= dim; i++) {
      for (int k = 1; k <= dim; k++) {
        for (int j = 1; j <= dim; j++) {
          for (int l = 1; l <= dim; l++) {
            t.setValue(i, j, k, l, id.getValue(i, l) * id.getValue(j, k));
          }
        }
      }
    }
    return t;
  }

  /**
   * Returns the fourth order identity tensor such that At = ID* : A, where A is
   * a fourth order tensor, for the default dimension. The Unit Testing was
   * performed in this method.
   * 
   * @return the fourth order identity tensor
   */
  public static Tensor fourthOrdIdT() {
    Tensor t = Tensor.fourthOrdIdT(3);
    return t;
  }

  /**
   * Returns the fourth order symmetric identity tensor, for the informed
   * dimension.
   * 
   * @param dim
   *          the dimension
   * @return the fourth order symmetric identity tensor
   */
  public static Tensor fourthOrdIdSym(int dim) {
    Tensor t = new Tensor(4, dim);
    Tensor id = Tensor.fourthOrdId(dim);
    Tensor idT = Tensor.fourthOrdIdT(dim);

    t = id.add2(idT);
    t = t.scale2(0.5);

    return t;
  }

  /**
   * Returns the fourth order symmetric identity tensor mounted from the
   * informed second-order identity tensor. This method should be called by
   * specific analysis models. For example, a stress-plane analysis model should
   * call this method using a reduced second-order identity tensor.
   * 
<<<<<<< HEAD
   * id = | 1 0 0 | | 0 1 0 | | 0 0 0 |
=======
   * <P>id =<br>
   * | 1 0 0 |<br>
   * | 0 1 0 |<br>
   * | 0 0 0 |<br>
>>>>>>> refs/heads/style
   * 
   * @param id
   *          The second-order identity tensor
   * @return The fourth order symmetric identity tensor
   */
  public static Tensor fourthOrdIdSym(Tensor id) {
    int dim = id.getDimension()[0];
    Tensor t = new Tensor(4, dim);
    Tensor iD = Tensor.fourthOrdId(id);
    Tensor iDT = Tensor.fourthOrdIdT(id);

    t = iD.add2(iDT);
    t = t.scale2(0.5);

    return t;
  }

  /**
   * Returns the fourth order symmetric identity tensor, for the default
   * dimension 3.
   * 
   * @return the fourth order symmetric identity tensor
   */
  public static Tensor fourthOrdIdSym() {
    Tensor t = Tensor.fourthOrdIdSym(3);
    return t;
  }

  /**
   * Returns the fourth order skew-symmetric identity tensor, for the informed
   * dimension.
   * 
   * @param dim
   *          the dimension
   * @return the fourth order skew-symmetric identity tensor
   */
  public static Tensor fourthOrdIdSkw(int dim) {
    Tensor t = new Tensor(4, dim);
    Tensor id = Tensor.fourthOrdId(dim);
    Tensor idT = Tensor.fourthOrdIdT(dim);

    t = id.sub3(idT);
    t = t.scale2(0.5);

    return t;
  }

  /**
   * Returns the fourth order skew-symmetric identity tensor, for the default
   * dimension 3.
   * 
   * @return the fourth order skew-symmetric identity tensor
   */
  public static Tensor fourthOrdIdSkw() {
    Tensor t = Tensor.fourthOrdIdSkw(3);
    return t;
  }

  /**
   * Returns the fourth order skew-symmetric identity tensor mounted from the
   * informed second-order identity tensor. This method should be called by
   * specific analysis models. For example, a stress-plane analysis model should
   * call this method using a reduced second-order identity tensor.
   * 
<<<<<<< HEAD
   * id = | 1 0 0 | | 0 1 0 | | 0 0 0 |
=======
   * <P>id =<br>
   * | 1 0 0 |<br>
   * | 0 1 0 |<br>
   * | 0 0 0 |<br>
>>>>>>> refs/heads/style
   * 
   * @param id
   *          The second-order identity tensor
   * @return The fourth order skew-symmetric identity tensor
   */
  public static Tensor fourthOrdIdSkw(Tensor id) {
    int dim = id.getDimension()[0];
    Tensor t = new Tensor(4, dim);
    Tensor iD = Tensor.fourthOrdId(id);
    Tensor iDT = Tensor.fourthOrdIdT(id);

    t = iD.sub3(iDT);
    t = t.scale2(0.5);

    return t;
  }

  /**
   * Returns the fourth-order volumetric projector tensor, with dimension three.
   * 
<<<<<<< HEAD
   * Pv = 1/3 id_ij id_kl
=======
   * <P>Pv = 1/3 id_ij id_kl
>>>>>>> refs/heads/style
   * 
   * @return The fourth-order volumetric projector tensor
   */
  // public Tensor getVolumetricProjector() {
  //
  // Tensor id = Tensor.secondOrdId();
  // Tensor pV = id.ijVECkl(id);
  // return pV.scale(1.0 / 3.0);
  //
  // }

  /**
   * Return the trace of this tensor. Must be a second order tensor! The Unit
   * Testing was performed in this method.
   * 
   * @return the trace of this tensor
   */
  public double trace() {
    double tr = 0;
    for (int i = 1; i < this.getDimension()[0] + 1; i++) {
      tr += this.getValue(i, i);
    }
    return tr;
  }

  /**
   * Sets the dimension of this tensor.
   * 
   * @param dim
   *          the dimension of this tensor
   */
  public void setDimension(int[] dim) {
    this.dimension = dim;
  }

  /**
   * Returns the dimension of this tensor.
   * 
   * @return the dimension of this tensor
   */
  public int[] getDimension() {
    return this.dimension;
  }

  /**
   * Returns the transposition of this tensor. It is limited to second order
   * tensors!!!!!!!!!!!! The Unit Testing was performed in this method.
   * 
   * @return the transposed tensor
   */
  public Tensor transpose() {

    int dimI = this.getDimension()[0];
    int dimJ = this.getDimension()[1];
    int[] newDim = { dimJ, dimI };
    Tensor t = new Tensor(this.order, newDim);

    IMatrix mat = new IMatrix(this.getTensor());
    mat.transpose();
    t.setTensor(mat);

    return t;
  }

  // ----------------------------------------------------------------
  /*
   * 
   * Methods that allow to obtain sub-tensors or invariants of subtensors
   * 
   */

  /**
   * Returns a sub-tensor of this tensor. The sub-tensor is identified by means
   * of two arrays, containing the initial and final values of its indexes
   * inside the global tensor.
   * 
<<<<<<< HEAD
   * Ex1: Second-order tensor with dimension 4
   * 
   * S = | 1 2 3 0 | | 4 5 6 0 | | 7 8 9 0 | | 0 0 0 101 |
   * 
   * The command getSubTensor({1, 1}, {3, 3}) returns the tensor
   * 
   * S1 = | 1 2 3 | | 4 5 6 | | 7 8 9 |
   * 
   * while the command getSubTensor({4, 4}, {4, 4}) return the tensor
   * 
   * S2 = 105
=======
   * <P>Ex1: Second-order tensor with dimension 4
   * 
   * <P>S = | 1 2 3 0 |
   *        | 4 5 6 0 |
   *        | 7 8 9 0 |
   *        | 0 0 0 101 |
   * 
   * <P>The command getSubTensor({1, 1}, {3, 3}) returns the tensor
   * 
   * <P>S1 = | 1 2 3 |
   *         | 4 5 6 |
   *         | 7 8 9 |
   * 
   * <P>while the command getSubTensor({4, 4}, {4, 4}) return the tensor
   * 
   * <P>S2 = 105
>>>>>>> refs/heads/style
   * 
   * @param initialInd
   *          The initial values of the indexes of the sub-tensor w.r.t. the
   *          global tensor
   * @param finalInd
   *          The final values of the indexes of the sub-tensor w.r.t. the
   *          global tensor
   * @return The sub-tensor
   */
  public Tensor getSubTensor(int[] initialInd, int[] finalInd) {

    Tensor tn = null;

    // The order of this tensor
    int order = this.getOrder();

    if (order == 2) {
      // The initial value of the first index
      int iIn = initialInd[0];
      // The initial value of the second index
      int jIn = initialInd[1];
      // The final value of the first index
      int iF = finalInd[0];
      // The final value of the second index
      int jF = finalInd[1];
      // The range of the first index
      int rI = iF - iIn + 1;
      // The range of the second index
      int rJ = jF - jIn + 1;

      IMatrix targetMatrix = new IMatrix(rI, rJ);
      IMatrix tnMatrix = this.getTensor();

      tnMatrix.copySubMatrix(iIn - 1, jIn - 1, rI, rJ, 0, 0, targetMatrix);
      int[] dimension = { rI, rJ };
      tn = new Tensor(order, dimension);
      tn.setTensor(targetMatrix);

    } else if (order == 4) {

      // The dimension of the first index of this tensor
      int dimI = this.getDimension()[0];
      // The dimension of the second index of this tensor
      int dimJ = this.getDimension()[0];
      // The dimension of the third index of this tensor
      int dimK = this.getDimension()[0];
      // The dimension of the fourth index of this tensor
      int dimL = this.getDimension()[0];

      // The initial value of the first index
      int iIn = initialInd[0];
      // The initial value of the second index
      int jIn = initialInd[1];
      // The initial value of the third index
      int kIn = initialInd[2];
      // The initial value of the fourth index
      int lIn = initialInd[3];
      // The final value of the first index
      int iF = finalInd[0];
      // The final value of the second index
      int jF = finalInd[1];
      // The final value of the third index
      int kF = finalInd[2];
      // The final value of the fourth index
      int lF = finalInd[3];
      // The range of the first index
      int rI = iF - iIn + 1;
      // The range of the second index
      int rJ = jF - jIn + 1;
      // The range of the third index
      int rK = kF - kIn + 1;
      // The range of the fourth index
      int rL = lF - lIn + 1;

      int[] dimension = { rI, rJ, rK, rL };
      tn = new Tensor(order, dimension);
      IMatrix targetMatrix = tn.getTensor();

      for (int i = iIn; i < iF + 1; i++) {
        for (int j = jIn; j < jF + 1; j++) {
          this.getTensor().copySubMatrix((i - 1) * dimI + kIn - 1, (j - 1) * dimJ + kIn - 1, rK, rL, (i - iIn) * rK,
              (j - jIn) * rL, targetMatrix);
        }
      }

      tn.setTensor(targetMatrix);
    }

    return tn;
  }

  /**
   * Put the tensor "subTensor" inside this tensor. The position of the
   * sub-tensor insided the target tensor is given by two arrays containing the
   * initial and final values of the sub-tensor indexes inside the global
   * tensor.
   * 
   * @param subTensor
   *          The sub-tensor
   * @param initialInd
   *          The initial values of the indexes of the sub-tensor w.r.t. the
   *          global tensor
   * @param finalInd
   *          The final values of the indexes of the sub-tensor w.r.t. the
   *          global tensor
   */
  public void setSubTensor(Tensor subTensor, int[] initialInd, int[] finalInd) {

    int order = this.getOrder();

    if (order == 2) {

      // The initial value of the first index
      int iIn = initialInd[0];
      // The initial value of the second index
      int jIn = initialInd[1];
      // The final value of the first index
      int iF = finalInd[0];
      // The final value of the second index
      int jF = finalInd[1];
      // The range of the first index
      int rI = iF - iIn + 1;
      // The range of the second index
      int rJ = jF - jIn + 1;

      IMatrix targetMatrix = this.getTensor();

      subTensor.getTensor().copySubMatrix(0, 0, rI, rJ, iIn - 1, jIn - 1, targetMatrix);

    } else if (order == 4) {

      // The dimension of the first index of this tensor
      int dimI = this.getDimension()[0];
      // The dimension of the second index of this tensor
      int dimJ = this.getDimension()[0];
      // The dimension of the third index of this tensor
      int dimK = this.getDimension()[0];
      // The dimension of the fourth index of this tensor
      int dimL = this.getDimension()[0];

      // The initial value of the first index
      int iIn = initialInd[0];
      // The initial value of the second index
      int jIn = initialInd[1];
      // The initial value of the third index
      int kIn = initialInd[2];
      // The initial value of the fourth index
      int lIn = initialInd[3];
      // The final value of the first index
      int iF = finalInd[0];
      // The final value of the second index
      int jF = finalInd[1];
      // The final value of the third index
      int kF = finalInd[2];
      // The final value of the fourth index
      int lF = finalInd[3];
      // The range of the first index
      int rI = iF - iIn + 1;
      // The range of the second index
      int rJ = jF - jIn + 1;
      // The range of the third index
      int rK = kF - kIn + 1;
      // The range of the fourth index
      int rL = lF - lIn + 1;

      IMatrix targetMatrix = this.getTensor();

      for (int i = iIn; i < iF + 1; i++) {
        for (int j = jIn; j < jF + 1; j++) {
          subTensor.getTensor().copySubMatrix((i - iIn) * rK, (j - jIn) * rL, rK, rL, (i - 1) * dimI + kIn - 1,
              (j - 1) * dimJ + kIn - 1, targetMatrix);
        }
      }

    }

  }

  // ----------------------------------------------------------------

  // ---------------------------------------------------------------
  /*
   * The following methods refers to the generalized representation of stress
   * and strain tensors in the micro-morphic continuum theory.
   */

  /**
   * Returns the trace of the stress tensor (or of the micro-deformation
   * tensor), contained in the generalized stress tensor (or strain tensor) with
   * order 2 and dimension 6.
   * 
   * @return trace
   */
  public double trace1() {
    double tr = 0;

    for (int i = 1; i <= 3; i++) {
      tr += this.getValue(i, i);
    }

    return tr;
  }

  /**
   * Returns the trace of the couple-stress tensor (or of the micro-curvature
   * tensor), contained in the generalized stress tensor (or strain tensor) with
   * order 2 and dimension 6.
   * 
   * @return trace
   */
  public double trace2() {
    double tr = 0;

    for (int i = 3; i <= 6; i++) {
      tr += this.getValue(i, i);
    }

    return tr;
  }

  /**
   * Returns a sub-tensor of this generalized second-order or fourth-order
   * tensor of the micro-polar continuum theory.
   * 
<<<<<<< HEAD
   * The generalized strain or stress tensor (second-order) is represented by a
   * 6x6 matrix; its sub-tensors, represented by 3x3 matrices are the strain (or
   * stress) and the micro-curvature (or couple-stress) tensors.
   * 
   * The generalized constitutive operator, a fourth-order tensor with dimension
=======
   * <P>The generalized strain or stress tensor (second-order) is represented by a
   * 6x6 matrix; its sub-tensors, represented by 3x3 matrices are the strain (or
   * stress) and the micro-curvature (or couple-stress) tensors.
   * 
   * <P>The generalized constitutive operator, a fourth-order tensor with dimension
>>>>>>> refs/heads/style
   * 6, is represented by a 36x36 matrix. Its sub-tensors, fourth-order tensors
   * with dimension 3, represented by 9x9 matrices are the constitutive
   * operators A and C
   * 
   * @param n
   *          indicates the first or the second sub-tensor
   * @return the sub-tensor
   */
  public Tensor getMicropolarSubTensor(int n) {

    /*
     * Second-order tensor | t1 0 | t = | | | 0 t2 |
     */

    Tensor t = null;
    IMatrix mat;
    if (this.order == 2) { // Second-order tensor
      t = new Tensor(2, 3);
      mat = new IMatrix(3, 3);
      switch (n) {
<<<<<<< HEAD
      case 1: // The first sub-tensor
        this.getTensor().copySubMatrix(0, 0, 3, 3, 0, 0, mat);
        t.setTensor(mat);
        break;
      case 2: // The second sub-tensor
        this.getTensor().copySubMatrix(3, 3, 3, 3, 0, 0, mat);
        t.setTensor(mat);
        break;
      default:
        break;
      }
    } else if (this.order == 4) { // Fourth-order tensor
      t = new Tensor(4, 3);
      mat = new IMatrix(9, 9);
      switch (n) {
      case 1: // The first sub-tensor
        for (int i = 0; i < 3; i++) {
          for (int j = 0; j < 3; j++) {
            this.getTensor().copySubMatrix(i * 6, j * 6, 3, 3, i * 3, j * 3, mat);
          }
        }
        t.setTensor(mat);
        break;
      case 2: // The second sub-tensor
        for (int i = 0; i < 3; i++) {
          for (int j = 0; j < 3; j++) {
            this.getTensor().copySubMatrix(i * 6 + 21, j * 6 + 21, 3, 3, i * 3, j * 3, mat);
          }
        }
        t.setTensor(mat);
        break;
      default:
        break;
=======
        case 1: // The first sub-tensor
          this.getTensor().copySubMatrix(0, 0, 3, 3, 0, 0, mat);
          t.setTensor(mat);
          break;
        case 2: // The second sub-tensor
          this.getTensor().copySubMatrix(3, 3, 3, 3, 0, 0, mat);
          t.setTensor(mat);
          break;
        default:
          break;
      }
    } else if (this.order == 4) { // Fourth-order tensor
      t = new Tensor(4, 3);
      mat = new IMatrix(9, 9);
      switch (n) {
        case 1: // The first sub-tensor
          for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
              this.getTensor().copySubMatrix(i * 6, j * 6, 3, 3, i * 3, j * 3, mat);
            }
          }
          t.setTensor(mat);
          break;
        case 2: // The second sub-tensor
          for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
              this.getTensor().copySubMatrix(i * 6 + 21, j * 6 + 21, 3, 3, i * 3, j * 3, mat);
            }
          }
          t.setTensor(mat);
          break;
        default:
          break;
>>>>>>> refs/heads/style
      }
    }

    return t;

  }

  /**
   * Set the sub-tensors of this generalized second-order tensor of the
   * micro-polar theory. The generalized tensor is represented by a 6x6 matrix
   * while its two sub-tensors by two 3x3 matrices. The first sub-tensor
   * contains the stress or strain tensor, while the second one the
   * couple-stress or micro-curvature tensor.
   * 
   * @param t
   *          the sub-tensor
   * @param n
   *          the sub-tensor position
   */
  public void setMicropolarSubTensor(Tensor t, int n) {

    /*
     * | t1 0 | t = | | | 0 t2 |
     */

    IMatrix nMat = this.getTensor();

    switch (n) {
<<<<<<< HEAD
    case 1:
      t.getTensor().copySubMatrix(0, 0, 3, 3, 0, 0, nMat);
      break;
    case 2:
      t.getTensor().copySubMatrix(0, 0, 3, 3, 3, 3, nMat);
      break;
    default:
      break;
=======
      case 1:
        t.getTensor().copySubMatrix(0, 0, 3, 3, 0, 0, nMat);
        break;
      case 2:
        t.getTensor().copySubMatrix(0, 0, 3, 3, 3, 3, nMat);
        break;
      default:
        break;
>>>>>>> refs/heads/style
    }
  }

  /**
   * Returns the sub-tensor of this tensor, contained in the first 3 x 3
   * quadrant of the matrix representation of this tensor.
   * 
   * @return the sub-tensor
   */
  public Tensor getSubTensor1() {
    Tensor t = new Tensor(2, 3);

    IMatrix mat = new IMatrix(3, 3);
    this.getTensor().copySubMatrix(0, 0, 3, 3, 0, 0, mat);
    t.setTensor(mat);

    return t;
  }

  /**
   * Returns the sub-tensor of this tensor, contained in the fourth 3 x 3
   * quadrant of the matrix representation of this tensor.
   * 
   * @return the sub-tensor
   */
  public Tensor getSubTensor2() {
    Tensor t = new Tensor(2, 3);

    IMatrix mat = new IMatrix(3, 3);
    this.getTensor().copySubMatrix(3, 3, 3, 3, 0, 0, mat);
    t.setTensor(mat);

    return t;
  }

  // ------------------------------------------------------------------------------------------------------------------------------------------------------------------------
  // End of the set of methods added to represent the extended definition of
  // tensor
  // ------------------------------------------------------------------------------------------------------------------------------------------------------------------------

}