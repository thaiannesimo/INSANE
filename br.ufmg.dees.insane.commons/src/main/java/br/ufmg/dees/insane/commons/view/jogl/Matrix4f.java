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

package br.ufmg.dees.insane.commons.view.jogl;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

/**
 * This class represents a float matrix necessary to operates rotations in jogl.
 * 
 * @author Samuel Penna
 * @since October 2008.
 * 
 *        Adapted from: Created by IntelliJ IDEA. User: pepijn Date: Aug 7, 2005
 *        Time: 6:01:31 PM To change this template use File | Settings | File
 *        Templates.
 */
public class Matrix4f {

  private float m00;
  private float m10;
  private float m20;
  private float m30;
  private float m01;
  private float m11;
  private float m21;
  private float m31;
  private float m02;
  private float m12;
  private float m22;
  private float m32;
  private float m03;
  private float m13;
  private float m23;
  private float m33;

  /**
   * The constructor of this class..
   */
  public Matrix4f() {
    setIdentity();
  }

  /**
   * The constructor of this class.
   * 
   * @param matrix a imatrix.
   */
  public Matrix4f(IMatrix matrix) {
    this.m00 = (float) matrix.getElement(0, 0);
    this.m10 = (float) matrix.getElement(1, 0);
    this.m20 = (float) matrix.getElement(2, 0);
    this.m30 = (float) matrix.getElement(3, 0);
    this.m01 = (float) matrix.getElement(0, 1);
    this.m11 = (float) matrix.getElement(1, 1);
    this.m21 = (float) matrix.getElement(2, 1);
    this.m31 = (float) matrix.getElement(3, 1);
    this.m02 = (float) matrix.getElement(0, 2);
    this.m12 = (float) matrix.getElement(1, 2);
    this.m22 = (float) matrix.getElement(2, 2);
    this.m32 = (float) matrix.getElement(3, 2);
    this.m03 = (float) matrix.getElement(0, 3);
    this.m13 = (float) matrix.getElement(1, 3);
    this.m23 = (float) matrix.getElement(2, 3);
    this.m33 = (float) matrix.getElement(3, 3);
  }

  /**
   * get method.
   * @param dest get the matrix elements
   */
  public void get(float[] dest) {
    dest[0] = m00;
    dest[1] = m10;
    dest[2] = m20;
    dest[3] = m30;
    dest[4] = m01;
    dest[5] = m11;
    dest[6] = m21;
    dest[7] = m31;
    dest[8] = m02;
    dest[9] = m12;
    dest[10] = m22;
    dest[11] = m32;
    dest[12] = m03;
    dest[13] = m13;
    dest[14] = m23;
    dest[15] = m33;
  }

  /**
   * dest get the matrix elements.
   * 
   * @return matrix.
   */
  public float[] get() {
    float[] dest = new float[16];
    dest[0] = m00;
    dest[1] = m10;
    dest[2] = m20;
    dest[3] = m30;
    dest[4] = m01;
    dest[5] = m11;
    dest[6] = m21;
    dest[7] = m31;
    dest[8] = m02;
    dest[9] = m12;
    dest[10] = m22;
    dest[11] = m32;
    dest[12] = m03;
    dest[13] = m13;
    dest[14] = m23;
    dest[15] = m33;
    return dest;
  }

  /**
   * Set the matrix elements to zero.
   */
  void setZero() {
    m00 = 0.0f;
    m01 = 0.0f;
    m02 = 0.0f;
    m03 = 0.0f;
    m10 = 0.0f;
    m11 = 0.0f;
    m12 = 0.0f;
    m13 = 0.0f;
    m20 = 0.0f;
    m21 = 0.0f;
    m22 = 0.0f;
    m23 = 0.0f;
    m30 = 0.0f;
    m31 = 0.0f;
    m32 = 0.0f;
    m33 = 0.0f;
  }

  /**
   * Set the identity matrix.
   */
  void setIdentity() {
    setZero();
    m00 = 1.0f;
    m11 = 1.0f;
    m22 = 1.0f;
    m33 = 1.0f;
  }

  /**
   * setRotation.
   * @param q1 sets the rotation.
   */
  void setRotation(Quat4f q1) {
    float n;
    float s;

    n = (q1.getX() * q1.getX()) + (q1.getY() * q1.getY()) + (q1.getZ() * q1.getZ()) + (q1.getW() * q1.getW());

    if (n > 0.0f) {
      s = (2.0f / n);
    } else {
      s = 0.0f;
    }

    final float xs = q1.getX() * s;
    final float ys = q1.getY() * s;
    final float zs = q1.getZ() * s;
    final float wx = q1.getW() * xs;
    final float wy = q1.getW() * ys;
    final float wz = q1.getW() * zs;
    final float xx = q1.getX() * xs;
    final float xy = q1.getX() * ys;
    final float xz = q1.getX() * zs;
    final float yy = q1.getY() * ys;
    final float yz = q1.getY() * zs;
    final float zz = q1.getZ() * zs;

    m00 = 1.0f - (yy + zz);
    m01 = xy - wz;
    m02 = xz + wy;
    m03 = 0f;
    m10 = xy + wz;
    m11 = 1.0f - (xx + zz);
    m12 = yz - wx;
    m13 = 0f;
    m20 = xz - wy;
    m21 = yz + wx;
    m22 = 1.0f - (xx + yy);
    m23 = 0f;
    m30 = 0f;
    m31 = 0f;
    m32 = 0f;
    m33 = 1f;
  }

  /**
   * set.
   * @param m1 sets the matrix.
   */
  public final void set(Matrix4f m1) {
    m00 = m1.m00;
    m01 = m1.m01;
    m02 = m1.m02;
    m03 = m1.m03;
    m10 = m1.m10;
    m11 = m1.m11;
    m12 = m1.m12;
    m13 = m1.m13;
    m20 = m1.m20;
    m21 = m1.m21;
    m22 = m1.m22;
    m23 = m1.m23;
    m30 = m1.m30;
    m31 = m1.m31;
    m32 = m1.m32;
    m33 = m1.m33;
  }

  /**
   * Sets 16 values.
   * 
   * @param m00 element 1.
   * @param m01 element 2.
   * @param m02 element 3.
   * @param m03 element 4.
   * @param m10 element 5.
   * @param m11 element 6.
   * @param m12 element 7.
   * @param m13 element 8.
   * @param m20 element 9.
   * @param m21 element 10.
   * @param m22 element 11.
   * @param m23 element 12.
   * @param m30 element 13.
   * @param m31 element 14.
   * @param m32 element 15.
   * @param m33 element 16.
   */
  private void set(float m00, float m01, float m02, float m03, float m10, float m11, float m12, float m13, float m20,
      float m21, float m22, float m23, float m30, float m31, float m32, float m33) {
    this.m00 = m00;
    this.m01 = m01;
    this.m02 = m02;
    this.m03 = m03;
    this.m10 = m10;
    this.m11 = m11;
    this.m12 = m12;
    this.m13 = m13;
    this.m20 = m20;
    this.m21 = m21;
    this.m22 = m22;
    this.m23 = m23;
    this.m30 = m30;
    this.m31 = m31;
    this.m32 = m32;
    this.m33 = m33;
  }
  
  /**
   * Sets the value of this matrix to the result of multiplying the two argument
   * matrices together.
   * 
   * @param m1 the first matrix
   * @param m2 the second matrix
   */
  public final void mul(Matrix4f m1, Matrix4f m2) {
    // alias-safe way.
    set(m1.m00 * m2.m00 + m1.m01 * m2.m10 + m1.m02 * m2.m20 + m1.m03 * m2.m30,
        m1.m00 * m2.m01 + m1.m01 * m2.m11 + m1.m02 * m2.m21 + m1.m03 * m2.m31,
        m1.m00 * m2.m02 + m1.m01 * m2.m12 + m1.m02 * m2.m22 + m1.m03 * m2.m32,
        m1.m00 * m2.m03 + m1.m01 * m2.m13 + m1.m02 * m2.m23 + m1.m03 * m2.m33,

        m1.m10 * m2.m00 + m1.m11 * m2.m10 + m1.m12 * m2.m20 + m1.m13 * m2.m30,
        m1.m10 * m2.m01 + m1.m11 * m2.m11 + m1.m12 * m2.m21 + m1.m13 * m2.m31,
        m1.m10 * m2.m02 + m1.m11 * m2.m12 + m1.m12 * m2.m22 + m1.m13 * m2.m32,
        m1.m10 * m2.m03 + m1.m11 * m2.m13 + m1.m12 * m2.m23 + m1.m13 * m2.m33,

        m1.m20 * m2.m00 + m1.m21 * m2.m10 + m1.m22 * m2.m20 + m1.m23 * m2.m30,
        m1.m20 * m2.m01 + m1.m21 * m2.m11 + m1.m22 * m2.m21 + m1.m23 * m2.m31,
        m1.m20 * m2.m02 + m1.m21 * m2.m12 + m1.m22 * m2.m22 + m1.m23 * m2.m32,
        m1.m20 * m2.m03 + m1.m21 * m2.m13 + m1.m22 * m2.m23 + m1.m23 * m2.m33,

        m1.m30 * m2.m00 + m1.m31 * m2.m10 + m1.m32 * m2.m20 + m1.m33 * m2.m30,
        m1.m30 * m2.m01 + m1.m31 * m2.m11 + m1.m32 * m2.m21 + m1.m33 * m2.m31,
        m1.m30 * m2.m02 + m1.m31 * m2.m12 + m1.m32 * m2.m22 + m1.m33 * m2.m32,
        m1.m30 * m2.m03 + m1.m31 * m2.m13 + m1.m32 * m2.m23 + m1.m33 * m2.m33);
  }

}
