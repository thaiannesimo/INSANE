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

import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.io.Serializable;
import java.text.DecimalFormat;
import java.util.Map;

/**
 * A double precision, general, dynamically-resizable, one-dimensional vector
 * class. Index numbering begins with zero
 * 
 * @author Flavio Fonseca, Roque Pitangueira, Jamile Fuina, Felipe Felix, Alexandre Lopes
 * @since May 2004, last modified November 2008
 */
public class IVector implements Serializable, Cloneable {

  private static final long serialVersionUID = 1L;
  private int size;
  private double[] vector;

  /**
   * Constructs a new IVector from the specified array elements.
   * 
   * @param vector the values for the new IVector.
   */
  public IVector(double[] vector) {
    size = vector.length;
    this.vector = new double[size];
    for (int i = 0; i < size; i++) {
      this.vector[i] = vector[i];
    }
  }

  /**
   * Constructs a new IVector of the specified length and initializes it by
   * copying the specified number of elements from the specified array.
   * 
   * @param vector The array from which the values will be copied.
   * @param length The number of values copied from the array.
   */
  public IVector(double[] vector, int length) {
    size = length;
    this.vector = new double[length];
    for (int i = 0; i < length; i++) {
      this.vector[i] = vector[i];
    }
  }

  /**
   * Constructs a new IVector from the specified vector.
   * 
   * @param vector the source IVector for this new IVector
   */
  public IVector(IVector vector) {
    size = vector.getSize();
    this.vector = new double[size];
    for (int i = 0; i < size; i++) {
      this.vector[i] = vector.getElement(i);
    }
  }

  /**
   * Constructs a new IVector of the specified length with all vector elements
   * initialized to 0.
   * 
   * @param length the number of elements in this IVector.
   */
  public IVector(int length) {
    size = length;
    this.vector = new double[length];
  }

  /**
   * Constructs a new IVector of the specified length with all vector elements
   * initialized to 0.
   * 
   * @param p The point from which the vector shall be created;
   */
  public IVector(IPoint3d p) {
    size = 3;
    double[] v = new double[3];
    v[0] = p.getX();
    v[1] = p.getY();
    v[2] = p.getZ();
    this.vector = v;
  }

  /**
   * Returns the Vector.
   * 
   * @return the vector
   */
  public double[] getVector() {
    return vector;
  }

  /**
   * Returns an IVector which is part of this IVector. This method
   * does not change the original IVector.
   * 
   * @param iRow An integer which marks the initial row. (Starts from 0).
   * @param size An integer which informs the size of the output Vector which is the number of rows to copy.
   * @return A new IVector(size).
   */
  public IVector getVector(int iRow, int size) {
    IVector toReturn = new IVector(size);
    for (int i = 0; i < size; i++) {
      toReturn.setElement(i, this.getElement(iRow + i));
    }
    return toReturn;
  }

  /**
   * This method sets the Vector.
   * 
   * @param vector the vector to set
   */
  public void setVector(double[] vector) {
    this.vector = vector;
  }

  /**
   * Returns the maximum value of the vector.
   * 
   * @return the maximum value
   */
  public double getMax() {
    double max = 0;
    for (int i = 0; i < this.getSize(); i++) {
      if (this.getElement(i) > max) {
        max = this.getElement(i);
      }
    }
    return max;
  }

  /**
   * Sets the value of this vector to sum of itself and the specified vector.
   * 
   * @param vector the second vector
   */
  public final void add(IVector vector) {

    if (this.getSize() != vector.getSize()) {
      throw (new MismatchedSizeException());
    }

    for (int i = 0; i < this.size; i++) {
      double aux = this.getElement(i) + vector.getElement(i);
      this.setElement(i, aux);
    }
  }

  /**
   * Sets the value of this vector to the vector sum of vectors vector1 and
   * vector2.
   * 
   * @param vector1 the first vector
   * @param vector2 the second vector
   */
  public final void add(IVector vector1, IVector vector2) {

    if (this.size != vector1.getSize()) {
      throw (new MismatchedSizeException());
    }
    if (this.size != vector2.getSize()) {
      throw (new MismatchedSizeException());
    }
    if (vector1.getSize() != vector2.getSize()) {
      throw (new MismatchedSizeException());
    }

    for (int i = 0; i < this.size; i++) {
      this.vector[i] = vector1.getElement(i) + vector2.getElement(i);
    }
  }

  /**
   * Sets the value of this vector to sum of itself and the specified vector.
   * 
   * @param vector the second vector
   * @param row the row where the vector will be add
   */
  public final void add(IVector vector, int row) {
    for (int i = row; i < vector.size; i++) {
      this.vector[i] = this.vector[i] + vector.getElement(i);
    }
  }
  
  /**
   * add2.
   * @param vector vector.
   * @return result vector.
   */
  public final IVector add2(IVector vector) {
    IVector v = new IVector(this.getSize());
    if (this.size != vector.getSize()) {
      throw (new MismatchedSizeException());
    }

    for (int i = 0; i < this.size; i++) {
      v.setElement(i, this.vector[i] + vector.getElement(i));
    }
    return v;
  }

  /**
   * Adds to this vector at the specified row the given vector.
   * 
   * @param v the vector to be added.
   * @param row the starting row where the vector will be added.
   */
  public final void add2(IVector v, int row) {
    int a = 0;
    for (int i = row; i < row + v.getSize(); i++) {
      this.vector[i] = this.vector[i] + v.getElement(a);
      a++;
    }
  }

  @Override
  public Object clone() {
    IVector ivec = new IVector(this);
    return ivec;
  }

  /**
   * Returns the dot product of this vector and vector v1.
   * 
   * @param v1 the other vector
   * @return the dot product of this and v1
   */
  public double dot(IVector v1) {
    int i;
    double dot = 0;
    for (i = 0; i < this.size; i++) {
      dot = dot + this.vector[i] * v1.getElement(i);
    }
    return (dot);
  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj) {
      return true;
    }
    if ((obj == null) || (obj.getClass() != this.getClass())) {
      return false;
    }
    IVector v = (IVector) obj;

    if (this.size != v.getSize()) {
      return false;
    }
    for (int i = 0; i < this.size; i++) {
      if (this.vector[i] != v.getElement(i)) {
        return false;
      }
    }
    return true;
  }

  @Override
  public int hashCode() {
    int hash = 8;
    hash = 23 * hash + this.getSize();
    hash = 23 * hash + (int) this.vector[0];
    hash = 23 * hash + (int) this.vector[this.getSize() - 1];
    return hash;
  }

  /**
   * Retrieves the value at the specified index value of this vector.
   * 
   * @param index the index of the element to retrieve (zero indexed)
   * @return the value at the indexed element
   */
  public double getElement(int index) {
    return this.vector[index];
  }

  /**
   * Returns the number of elements in this vector.
   * 
   * @return number of elements in this vector
   */
  public int getSize() {
    return this.size;
  }

  /**
   * LU Decomposition Back Solve; this method takes the LU matrix and the
   * permutation vector produced by the IMatrix method LUD and solves the
   * equation (LU)*x = b by placing the solution vector x into this vector. This
   * vector should be the same length or longer than b.
   * 
   * @param lu The matrix into which the lower and upper decompositions have been placed
   * @param b The b vector in the equation (LU)*x = b
   * @param permutation The row permutations that were necessary to produce the LU matrix parameter
   */
  public final void ludBackSolve(IMatrix lu, IVector b, IVector permutation) {

    if (lu.getNumRow() != lu.getNumCol()) {
      throw (new MismatchedSizeException("LU isn't a square matrix"));
    }
    if (this.size != lu.getNumRow() || this.size != permutation.getSize() || this.size != b.getSize()) {
      throw (new MismatchedSizeException());
    }

    int n = lu.getNumRow() - 1;
    this.zero();

    // Solving the system L*y=b
    IVector y = new IVector(lu.getNumRow());
    int k = (int) permutation.getElement(0);
    y.setElement(0, b.getElement(k));
    for (int i = 1; i <= n; i++) {
      double sum = 0;
      for (int j = 0; j <= (i - 1); j++) {
        sum = sum + lu.getElement(i, j) * y.getElement(j);
      }
      k = (int) permutation.getElement(i);
      y.setElement(i, b.getElement(k) - sum);
    }

    // Solving the system U*x=y
    this.setElement(n, y.getElement(n) / lu.getElement(n, n));
    for (int i = n - 1; i >= 0; i--) {
      double sum = 0;
      for (int j = i + 1; j <= n; j++) {
        sum = sum + lu.getElement(i, j) * this.getElement(j);
      }
      this.setElement(i, (y.getElement(i) - sum) / lu.getElement(i, i));
    }
  }

  /**
   * Cholesky Decomposition Back Solve; This method takes the L matrix produced
   * by the IMatrix method CholeskyD and solves the equation (L*L.transpose())*x
   * = b by placing the solution vector x into this vector. This vector should
   * be the same length or longer than b.
   * 
   * @param l The matrix into which the lower and upper decompositions have been placed
   * @param b The b vector in the equation (LU)*x = b
   */
  public final void choleskyDBackSolve(IMatrix l, IVector b) {

    if (l.getNumRow() != l.getNumCol()) {
      throw (new MismatchedSizeException("L isn't a square matrix"));
    }
    if (this.size != l.getNumRow() || this.size != b.getSize()) {
      throw (new MismatchedSizeException());
    }

    int n = l.getNumRow() - 1;
    this.zero();

    // Solving the system L*y=b
    IVector y = new IVector(l.getNumRow());
    y.setElement(0, b.getElement(0) / l.getElement(0, 0));
    for (int i = 1; i <= n; i++) {
      double sum = 0;
      for (int j = 0; j <= (i - 1); j++) {
        sum = sum + l.getElement(i, j) * y.getElement(j);
      }
      y.setElement(i, (b.getElement(i) - sum) / l.getElement(i, i));
    }

    // Solving the system L.transpose()*x=y
    IMatrix ll = (IMatrix) l.clone();
    ll.transpose2();

    this.setElement(n, y.getElement(n) / ll.getElement(n, n));
    for (int i = n - 1; i >= 0; i--) {
      double sum = 0;
      for (int j = i + 1; j <= n; j++) {
        sum = sum + ll.getElement(i, j) * this.getElement(j);
      }
      this.setElement(i, (y.getElement(i) - sum) / ll.getElement(i, i));
    }
  }

  /**
   * Generic L Decomposition Back Solve; This method takes matL and matU
   * matrices produced by the IMatrix method genericL and solves the equation
   * L*(U*x) = b by placing the solution vector x into this vector. This vector
   * should be the same length or longer than b.
   * 
   * @param l The matrix into which the lower decomposition has been placed, unity diagonal
   * @param u The matrix into which the upper decomposition has been placed
   * @param b The b vector in the equation (LU)*x = b
   */
  public final void genericLBackSolve(IMatrix l, IMatrix u, IVector b) {

    if (l.getNumRow() != l.getNumCol()) {
      throw (new MismatchedSizeException("L isn't a square matrix"));
    }
    if (u.getNumRow() != u.getNumCol()) {
      throw (new MismatchedSizeException("U isn't a square matrix"));
    }
    if (this.size != l.getNumRow() || this.size != u.getNumRow() || this.size != b.getSize()) {
      throw (new MismatchedSizeException("Size of b vector mismatch"));
    }

    int n = l.getNumRow() - 1;
    this.zero();

    // Solving the system L*y=b
    IVector y = new IVector(l.getNumRow());
    y.setElement(0, b.getElement(0));
    for (int i = 1; i <= n; i++) {
      double sum = 0;
      for (int j = 0; j <= (i - 1); j++) {
        sum = sum + l.getElement(i, j) * y.getElement(j);
      }
      y.setElement(i, (b.getElement(i) - sum));
    }

    // Solving the system L.transpose()*x=y
    this.setElement(n, y.getElement(n) / u.getElement(n, n));
    for (int i = n - 1; i >= 0; i--) {
      double sum = 0;
      for (int j = i + 1; j <= n; j++) {
        sum = sum + u.getElement(i, j) * this.getElement(j);
      }
      this.setElement(i, (y.getElement(i) - sum) / u.getElement(i, i));
    }
  }

  /**
   * Multiplies matrix m1 times Vector v1 and places the result into this vector
   * (this = m1*v1).
   * 
   * @param m1 The matrix in the multiplication
   * @param v1 The vector that is multiplied
   */
  public final void mul(IMatrix m1, IVector v1) {

    if (m1.getNumCol() != v1.getSize()) {
      throw (new MismatchedSizeException());
    }
    if (this.size != m1.getNumRow()) {
      throw (new MismatchedSizeException());
    }

    for (int i = 0; i < m1.getNumRow(); i++) {
      double sum = 0;
      for (int j = 0; j < v1.getSize(); j++) {
        sum = sum + m1.getElement(i, j) * v1.getElement(j);
      }
      this.vector[i] = sum;
    }

  }

  /**
   * The inner multiplication between Vector v1 and Vector v2, resulting in a scalar.
   * 
   * @param v1 The first vector, a row vector.
   * @return The scalar resulting from this inner multiplication.
   */
  public static final double mul(IVector v1, IVector v2) {
    if (v1.getSize() != v2.getSize()) {
      throw (new MismatchedSizeException());
    }
    double sum = 0.0;
    for (int i = 0; i < v1.getSize(); i++) {
      sum = sum + v1.getElement(i) * v2.getElement(i);
    }
    return sum;
  }

  /**
   * Multiplies the transpose of vector v1 (ie, v1 becomes a row vector with
   * respect to the multiplication) times matrix m1 and places the result into
   * this vector (this = transpose(v1)*m1). !!! See the differences from
   * mul(IVector v1, IMatrix m1) !!!
   * 
   * @param m1 The matrix in the multiplication
   * @param v1 The vector that is temporarily transposed
   */
  public final void mul(IVector v1, IMatrix m1) {

    if (m1.getNumRow() != v1.getSize()) {
      throw (new MismatchedSizeException());
    }
    if (this.size != m1.getNumCol()) {
      throw (new MismatchedSizeException());
    }

    for (int i = 0; i < m1.getNumCol(); i++) {
      double sum = 0;
      for (int j = 0; j < v1.getSize(); j++) {
        sum = sum + v1.getElement(j) * m1.getElement(j, i);
      }
      this.vector[i] = sum;
    }
  }

  /**
   * Negates the value of this vector: this = -this.
   */
  public void negate() {
    for (int i = 0; i < this.size; i++) {
      this.vector[i] = this.vector[i] * -1;
    }
  }

  /**
   * Returns the square root of the sum of the squares of this vector (its
   * length in n-dimensional space).
   * 
   * @return length of this vector
   */
  public final double norm() {
    double norm = 0;
    int i;
    for (i = 0; i < size; i++) {
      norm = norm + Math.pow(this.vector[i], 2);
    }
    return (Math.sqrt(norm));
  }

  /**
   * Normalizes this vector in place.
   */
  public final void normalize() {
    int i;
    double big;
    big = this.vector[0];
    for (i = 1; i < this.size; i++) {
      if (Math.abs(this.vector[i]) > Math.abs(big)) {
        big = this.vector[i];
      }
    }
    for (i = 0; i < this.size; i++) {
      this.vector[i] = this.vector[i] / big;
    }
  }

  /**
   * Sets the value of this vector to the normalization of vector v1.
   * 
   * @param v1 the un-normalized vector
   */
  public final void normalize(IVector v1) {

    if (this.size != v1.getSize()) {
      throw (new MismatchedSizeException());
    }

    int i;
    double big;
    big = this.vector[0];
    for (i = 1; i < v1.size; i++) {
      if (Math.abs(v1.getElement(i)) > Math.abs(big)) {
        big = v1.getElement(i);
      }
    }
    for (i = 0; i < this.size; i++) {
      this.vector[i] = v1.getElement(i) / big;
    }
  }

  /**
   * Returns the sum of the squares of this vector (its length squared in
   * n-dimensional space).
   * 
   * @return length squared of this vector
   */
  public final double normSquared() {
    double norm = 0;
    int i;
    for (i = 0; i < size; i++) {
      norm = norm + Math.pow(this.vector[i], 2);
    }
    return norm;
  }

  /**
   * Scales this vector by the scale factor s.
   * 
   * @param s the scalar value
   */
  public final void scale(double s) {
    for (int i = 0; i < this.size; i++) {
      this.vector[i] = this.vector[i] * s;
    }
  }

  /**
   * Sets the value of this vector to the scalar multiplication of the scale
   * factor with the vector v1.
   * 
   * @param s the scalar value
   * @param v1 the source vector
   */
  public final void scale(double s, IVector v1) {
    if (this.size != v1.getSize()) {
      throw (new MismatchedSizeException());
    }
    for (int i = 0; i < this.size; i++) {
      this.vector[i] = v1.getElement(i) * s;
    }
  }
  
  /**
   * Scales this vector by the scale factor s.
   * 
   * @param s the scalar value
   * @return scaled vector.
   */
  public final IVector scale2(double s) {
    IVector v = new IVector(this.getSize());
    for (int i = 0; i < this.size; i++) {
      v.setElement(i, this.vector[i] * s);
    }
    return v;
  }

  /**
   * Returns the vector as the scalar multiplication of the scale factor with
   * this vector.
   * 
   * @param s the scalar value
   * @return The vector as the scalar multiplication of the scale factor with this vector.
   */
  public final IVector scaleVector(double s) {
    IVector aux = new IVector(this.size);

    for (int i = 0; i < this.size; i++) {
      aux.setElement(i, this.vector[i] * s);
    }
    return aux;
  }

  /**
   * This method multiplies the current vector by another vector, term by term.
   * 
   * @param v vector to be multiplied
   * @return the result
   */
  public IVector vecDotVec(IVector v) {
    IVector temp = new IVector(this.getSize());
    for (int i = 0; i < this.getSize(); i++) {
      temp.setElement(i, this.getElement(i) * v.getElement(i));
    }
    return temp;
  }

  /**
   * This method multiplies the current vector by another vector, term by term.
   * 
   * @param v vector to be multiplied
   * @param v1 vector to be multiplied
   * 
   */
  public void vecDotVec(IVector v, IVector v1) {
    for (int i = 0; i < this.getSize(); i++) {
      this.setElement(i, v.getElement(i) * v1.getElement(i));
    }
  }

  /**
   * Evaluates the cross product of two given vectors and store in the current
   * vector. ONLY FOR VECTORS WITH 3 ELEMENTS.
   * 
   * @param v1 the first given vector
   * @param v2 the second given vector
   */
  public void cross(IVector v1, IVector v2) {

    assert (v1.getSize() == 3);
    assert (v2.getSize() == 3);
    this.setSize(3);

    this.setElement(0, v1.getElement(1) * v2.getElement(2) - v1.getElement(2) * v2.getElement(1));
    this.setElement(1, -v1.getElement(0) * v2.getElement(2) + v1.getElement(2) * v2.getElement(0));
    this.setElement(2, v1.getElement(0) * v2.getElement(1) - v1.getElement(1) * v2.getElement(0));

  }

  /**
   * Evaluates the cross product of two vectors and returns a new vector without
   * changing the vectors used for calculation. Attention: ONLY FOR VECTORS WITH
   * 3 ELEMENTS.
   * 
   * @param v2 the second given vector.
   * @return The cross product in a new vector (new toReturn = this x v2).
   */
  public IVector cross(IVector v2) {

    assert (this.getSize() == 3);
    assert (v2.getSize() == 3);

    IVector toReturn = new IVector(3);

    toReturn.setElement(0, this.getElement(1) * v2.getElement(2) - this.getElement(2) * v2.getElement(1));
    toReturn.setElement(1, -this.getElement(0) * v2.getElement(2) + this.getElement(2) * v2.getElement(0));
    toReturn.setElement(2, this.getElement(0) * v2.getElement(1) - this.getElement(1) * v2.getElement(0));

    return toReturn;

  }

  /**
   * This method evaluates the dyadic product of two vectors and returns a new
   * matrix without changing the vectors used for calculation.
   * 
   * @param v2 the second given vector.
   * @return The dyadic product in a new matrix (new toReturn = this (x) v2).
   */
  public IMatrix dyadic(IVector v2) {

    assert (this.getSize() == v2.getSize());

    IMatrix toReturn = new IMatrix(this.getSize(), this.getSize());

    for (int i = 0; i < this.getSize(); i++) {
      for (int j = 0; j < this.getSize(); j++) {
        toReturn.setElement(i, j, this.getElement(i) * v2.getElement(j));
      }
    }

    return toReturn;

  }

  /**
   * This method divides the terms of the current vector by terms of the
   * diagonal of the matrix given as parameter, term by term.
   * 
   * @param m a matrix.
   */
  public void divideBy(IMatrix m) {
    for (int i = 0; i < this.getSize(); i++) {
      if (m.getMatrix()[i][i] != 0) {
        this.getVector()[i] = this.getVector()[i] / m.getMatrix()[i][i];
      } else {
        this.getVector()[i] = 0;
      }
    }
  }

  /**
   * Reduces the order of vector excluding some component.
   * 
   * @param pos the array of integers values with components to be excluded (zero as first component)
   */
  public final void reduceOrder(int[] pos) {

    IVector aux = new IVector(this.getSize() - pos.length);

    int k = 0;

    for (int i = 0; i < aux.getSize(); i++) {
      for (int j = 0; j < pos.length; j++) {
        if (k == pos[j]) {
          k++;
        }
      }
      aux.setElement(i, this.getElement(k));
      k++;
    }

    this.setSize(aux.getSize());
    this.set(aux);

  }

  /**
   * Sets the value of this vector to the scalar multiplication by s of vector
   * v1 plus vector v2 (this = s*v1 + v2).
   * 
   * @param s the scalar value
   * @param v1 the vector to be multiplied
   * @param v2 the vector to be added
   */
  public final void scaleAdd(double s, IVector v1, IVector v2) {

    if (this.size != v1.getSize()) {
      throw (new MismatchedSizeException());
    }
    if (v1.getSize() != v2.getSize()) {
      throw (new MismatchedSizeException());
    }

    IVector aux = new IVector(v1);
    aux.scale(s);
    this.add(aux, v2);
  }

  /**
   * Sets the value of this vector to the values found in the array parameter.
   * 
   * @param vector the source array
   */
  public final void set(double[] vector) {
    for (int i = 0; i < this.size; i++) {
      this.vector[i] = vector[i];
    }
  }

  /**
   * Sets the value of this vector to the values found in vector vector.
   * 
   * @param vector the source vector
   */
  public final void set(IVector vector) {

    if (this.size != vector.getSize()) {
      throw (new MismatchedSizeException());
    }

    for (int i = 0; i < this.size; i++) {
      this.vector[i] = vector.getElement(i);
    }
  }

  /**
   * Modifies the value at the specified index of this vector.
   * 
   * @param index the index if the element to modify (zero indexed)
   * @param value the new vector element value
   */
  public void setElement(int index, double value) {
    this.vector[index] = value;
  }

  /**
   * Adds the value at the specified index of this vector.
   * 
   * @param index the index if the element to modify (zero indexed)
   * @param value to be added
   */
  public void addElement(int index, double value) {
    this.vector[index] += value;
  }

  /**
   * Sets all the elements of the vector as the specified value.
   * 
   * @param value the new vector elements values
   */
  public final void setAllElements(double value) {
    for (int i = 0; i < this.getSize(); i++) {
      this.vector[i] = value;
    }
  }

  /**
   * Changes the size of this vector dynamically.<br>
   * If the size is increased no data values will be lost.<br>
   * If the size is decreased, only those data values whose vector positions
   * were eliminated will be lost.<br>
   * 
   * @param length number of desired elements in this vector
   */
  public final void setSize(int length) {
    double[] aux = new double[this.vector.length];
    for (int i = 0; i < this.size; i++) {
      aux[i] = this.vector[i];
    }
    this.vector = new double[length];
    this.size = length;
    for (int i = 0; i < length; i++) {
      if (i < aux.length) {
        this.vector[i] = aux[i];
      } else {
        this.vector[i] = 0;
      }
    }
  }

  /**
   * Sets the value of this vector to the vector difference of itself and vector
   * (this = this - vector).
   * 
   * @param vector the other vector
   */
  public final void sub(IVector vector) {
    
    if (this.size != vector.getSize()) {
      throw (new MismatchedSizeException("this vector size = " + this.size + " argument vector size = " + vector.size));
    }
    
    for (int i = 0; i < this.size; i++) {
      this.vector[i] = this.vector[i] - vector.getElement(i);
    }
  }

  /**
   * Sets the value of this vector to the vector difference of vectors vector1
   * and vector2 (this = vector1 - vector2).
   * 
   * @param vector1 the first vector
   * @param vector2 the second vector
   */
  public final void sub(IVector vector1, IVector vector2) {
    if (this.size != vector1.getSize()) {
      throw (new MismatchedSizeException());
    }
    if (vector1.getSize() != vector2.getSize()) {
      throw (new MismatchedSizeException());
    }
    for (int i = 0; i < this.size; i++) {
      this.vector[i] = vector1.getElement(i) - vector2.getElement(i);
    }
  }

  /**
   * Evaluates the difference of two vectors and returns a new vector without
   * changing the vectors used for calculation.
   * 
   * @param v2 the second given vector.
   * @return The difference in a new vector (new toReturn = this - v2).
   */
  public final IVector sub2(IVector v2) {

    if (this.size != v2.getSize()) {
      throw (new MismatchedSizeException());
    }

    IVector toReturn = new IVector(this.getSize());

    for (int i = 0; i < this.size; i++) {
      toReturn.setElement(i, this.vector[i] - v2.getElement(i));
    }

    return toReturn;

  }

  @Override
  public String toString() {
    DecimalFormat exp = new DecimalFormat("0.00E00");
    String str = exp.format(this.vector[0]);
    for (int i = 1; i < this.size; i++) {
      str = str + " " + exp.format(this.vector[i]);
    }
    return str;
  }

  /**
   * Sets all the values in this vector to zero.
   */
  public final void zero() {
    for (int i = 0; i < this.size; i++) {
      this.vector[i] = 0;
    }
  }

  /**
   * Places the vector values into this column matrix.
   * 
   * @return The column matrix containing the vector (but not modified)
   */
  public final IMatrix toMatrix() {
    IMatrix m = new IMatrix(this.size, 1);
    for (int i = 0; i < this.size; i++) {
      m.setElement(i, 0, this.getElement(i));
    }
    return m;
  }

  /**
   * Places the vector values into a array of doubles.
   * 
   * @return The array of doubles containing the vector values (but not modified)
   */
  public final double[] toDoubleArray() {
    double[] d = new double[this.size];
    for (int i = 0; i < this.size; i++) {
      d[i] = this.getElement(i);
    }
    return d;
  }

  /**
   * Attaches the provided vector (follower) at lower side of this vector.
   * 
   * @param follower The provided vector to append at bottom of this vector.
   */
  public void followedByBottom(IVector follower) {
    IVector answer = null;
    if (this.size == 0) {
      if (follower != null) {
        this.setSize(follower.getSize());
        answer = (IVector) follower.clone();
      }
    } else {
      if (follower == null) {
        answer = (IVector) this.clone();
      } else {
        assert this.size == follower.size : "The number of columns don't matches!";

        int rows = follower.getSize();
        answer = new IVector(this.getSize() + rows);

        for (int i = 0; i < this.size; i++) {
          answer.setElement(i, this.getElement(i));
        }

        for (int i = 0; i < rows; i++) {
          answer.setElement(this.size + i, follower.getElement(i));
        }
        this.setSize(this.getSize() + rows);
      }
    }
    this.set(answer);
  }

  /**
   * Returns the polynomial evaluated at x.<br>
   * This is coeficients polynomial in the following manner:<br>
   * This[0] + this[1]*x + this[2]*x^2 + (...).
   * 
   * @param x the point where the polynomial is to be calculated.
   * @return the polynomial evaluated at x
   */
  public IVector polynomialEvaluation(IVector x) {
    int numPoints = x.getSize();
    int polyDegree = this.getSize();
    IVector aux = new IVector(numPoints);
    for (int i = 0; i < numPoints; i++) {
      for (int j = 0; j < polyDegree; j++) {
        aux.setElement(i, aux.getElement(i) + this.getElement(j) * Math.pow(x.getElement(i), j));
      }
    }

    return aux;
  }

  /**
   * This method verifies if the terms of the vector are smaller than the given precision.
   * 
   * @param precision The precision needed
   * @return Boolean
   */
  public boolean isZero(double precision) {
    boolean bool = false;
    for (int i = 0; i < this.getSize(); i++) {
      if (Math.abs(this.getElement(i)) <= precision) {
        bool = true;
      } else {
        bool = false;
        break;
      }
    }
    return bool;
  }

  /**
   * This method verifies if the terms of the vector are smaller than the given
   * precision in relation with the given vector.
   * 
   * @param precision The precision needed
   * @param relative vector to compare
   * @return Boolean
   */
  public boolean isZero(double precision, IVector relative) {
    IVector values = new IVector(this.getSize());
    double x = 0;
    double x1 = 0;

    for (int i = 0; i < this.getSize(); i++) {
      x = this.getElement(i);
      x1 = relative.getElement(i);
      values.setElement(i, Math.abs((x - x1) / x));
    }

    double value = values.getMax();
    boolean res = false;
    if (value <= precision) {
      res = true;
    } else {
      res = false;
    }
    return res;
  }

  /**
   * Returns the polynomial which adjusts to the data.<br>
   * This is vector with the coordinates to be adjusted.
   * 
   * @param givenPoints the known abcissas of the polynomial.
   * @return the polynomial which adjusts to the data
   */
  public IVector polynomialCoeficients(IVector givenPoints) {
    if (this.getSize() != givenPoints.getSize()) {
      throw (new MismatchedSizeException());
    }

    int a = givenPoints.getSize();
    IMatrix aux = new IMatrix(a, a);
    for (int i = 0; i < a; i++) {
      for (int j = 0; j < a; j++) {
        aux.setElement(i, j, Math.pow(givenPoints.getElement(i), j));
      }
    }
    IVector coeficients = new IVector(a);
    IMatrix lu = new IMatrix(a, a);
    IVector p = new IVector(a);
    aux.lud(lu, p);
    coeficients.ludBackSolve(lu, this, p);
    return (coeficients);
  }

  /**
   * Returns the polynomial which adjusts to the equally spaced -1 to 1 distribution.<br>
   * This is the vector with the coordinates to be adjusted.
   * 
   * @return the polynomial which adjusts to the equally spaced -1 to 1 distribution
   */
  public IVector polynomialCoeficients() {
    int a = this.getSize();
    float b = this.getSize();
    IMatrix aux = new IMatrix(a, a);

    for (int i = 0; i < a; i++) {
      for (int j = 0; j < a; j++) {
        aux.setElement(i, j, Math.pow(-1 + 2 / (b - 1) * i, j));
      }
    }

    IVector coeficients = new IVector(a);
    IMatrix lu = new IMatrix(a, a);
    IVector p = new IVector(a);
    aux.lud(lu, p);
    coeficients.ludBackSolve(lu, this, p);
    return (coeficients);
  }

  /**
   * Expands this vector adding the given vector at its end.
   * 
   * @param v A given vector to be add at the end of this vector
   */
  public void expands(IVector v) {
    int initialSize = this.getSize();
    int finalSize = initialSize + v.getSize();
    IVector fVector = new IVector(finalSize);
    for (int i = 0; i < this.getSize(); i++) {
      fVector.setElement(i, this.getElement(i));
    }

    for (int i = 0; i < v.getSize(); i++) {
      fVector.setElement(initialSize + i, v.getElement(i));
    }
    this.setSize(finalSize);
    this.vector = fVector.getVector();
  }

  /**
   * delElem method. 
   * @param elem the elem
   * @return an IVector
   */
  public IVector delElem(int elem) {
    IVector mSel = new IVector(this.size - 1);
    int p = 0;
    for (int i = 0; i < this.size; ++i) {
      if (i == elem) {
        continue;
      }
      mSel.vector[p] = this.vector[i];
      ++p;
    }
    return mSel;
  }

  /**
   * Prints this vector using text as header.
   * 
   * @param text A header text.
   */
  public void write(String text) {
    // get the system environment variables
    Map<String, String> envMap = System.getenv();
    boolean debug = true;
    if (envMap.get("INSANE_DEBUG") != null && envMap.get("INSANE_DEBUG").toLowerCase().equals("true")) {
      debug = true;
    }
    if (debug) {
      System.out.print(text);
      for (int i = 0; i < this.getSize(); i++) {
        System.out.format("  %16.8f", this.getElement(i));
        // System.out.print(this.getElement(i) + ", ");
      }
      System.out.println();
    }
  }
  
  /**
   * Informs the cos of the angle between 2 vectors.
   * 
   * @param vec current vector.
   */
  public double cosAngle2vectors(IVector vec2) {
    
    double cos = this.dot(vec2);
    cos = cos / this.norm();
    cos = cos / vec2.norm();
    
    return cos;
  }
  
  /**
   * Informs the cos of the angle between a vector and the axis X.
   * 
   * @param vec current vector.
   */
  public double cosAngleWithX() {
    
    IVector axisX = new IVector(3);
    axisX.setElement(0, 1.0);
    axisX.setElement(1, 0.0);
    axisX.setElement(2, 0.0);
    double cos = this.dot(axisX);
    cos = cos / this.norm();
    
    return cos;
  }
  
  /**
   * Informs the cos of the angle between a vector and the axis Y.
   * 
   * @param vec current vector.
   */
  public double cosAngleWithY() {
    
    IVector axisY = new IVector(3);
    axisY.setElement(0, 0.0);
    axisY.setElement(1, 1.0);
    axisY.setElement(2, 0.0);
    double cos = this.dot(axisY);
    cos = cos / this.norm();
    
    return cos;
  }
  
  /**
   * Informs the angle (in degrees) between the axis X and the current vector.
   * from axis X counterclockwise. 
   * @param vec current vector.
   */
  public double angleWithX() {
    
    double angle = 0.0;

    double cosX = this.cosAngleWithX();
    double cosY = this.cosAngleWithY();
       
    double acosX = Math.acos(cosX);
    acosX = Math.toDegrees(acosX);
    
    if(cosY >= 0.0 ) {
      angle = acosX;
    } else {
      angle = 360.0 - acosX;
    } 
    
    return angle;
  }
  
  /**
   * Informs the angle (in degrees) between the axis Y and the current vector. 
   * from axis Y counterclockwise.
   * @param vec current vector.
   */
  public double angleWithY() {
    
    double angle = 0.0;

    double cosX = this.cosAngleWithX();
    double cosY = this.cosAngleWithY();
       
    double acosY = Math.acos(cosY);
    acosY = Math.toDegrees(acosY);
    
    if(cosX < 0.0 ) {
      angle = acosY;
    } else {
      angle = 360.0 - acosY;
    } 
    
    return angle;
  }
  
  /**
   * Informs the minor angle (in degrees) between two vectors. 
   * 
   * @param vec vec2 two vectors.
   */
  public double angleBetween2Vectors(IVector vec2) {
    
    double cos = this.dot(vec2);
    cos = cos / this.norm();
    cos = cos / vec2.norm();
    double angle = Math.acos(cos);
    angle = Math.toDegrees(angle);
    
    return angle;
  }
  
  
}
