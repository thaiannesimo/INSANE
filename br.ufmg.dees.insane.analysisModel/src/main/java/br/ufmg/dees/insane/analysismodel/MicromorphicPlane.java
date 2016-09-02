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

/**
 * A class representing a MicromorphicPlane.
 * 
 * @author Jamile Fuina
 * @since 12/06/2008
 */
public abstract class MicromorphicPlane extends Micromorphic {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a Plane Analysis Model to Micromorphic continuum.
   */
  public MicromorphicPlane() {
  }

  /**
   * Returns the inverse of jacobian matrix.
   * 
   * @param a The jacobian matrix.
   * @return the inverse of jacobian matrix.
   */
  protected IMatrix invertJacobian(IMatrix a) {
    IMatrix b = new IMatrix(2, 2);
    b.setElement(0, 0, a.getElement(1, 1));
    b.setElement(0, 1, ((-1) * (a.getElement(1, 0))));
    b.setElement(1, 0, ((-1) * (a.getElement(0, 1))));
    b.setElement(1, 1, a.getElement(0, 0));
    b.transpose();
    b.setScale(1.0 / a.determinantLU());
    return (b);
  }

  /** {@inheritDoc} */
  @Override
  public int getDominion() {
    return 2;
  }

  /** {@inheritDoc} */
  @Override
  public double getIntegrationFactor(IVector n, IMatrix cN, GeometricProperties gps) {
    return (gps.getThickness());
  }

  /** {@inheritDoc} */
  public IMatrix getFactorCoupleStressXCurvaturesOperator(IMatrix m, IMatrix p) {
    double lf = p.getElement(3, 0);
    m.scale(1.0 / (lf * lf));
    return m;
  }

  /** {@inheritDoc} */
  public Tensor getStressOrStrainTensor(IVector a, IMatrix p) {
    Tensor aux = new Tensor(2);
    aux.setElement(0, 0, a.getElement(0));
    aux.setElement(0, 1, a.getElement(1));
    aux.setElement(1, 0, a.getElement(3));
    aux.setElement(1, 1, a.getElement(4));
    aux.setElement(2, 2, a.getElement(8));
    return aux;
  }

  /** {@inheritDoc} */
  public IVector getStressOrStrainVector(IVector a) {
    IVector vec = new IVector(5);
    vec.setElement(0, a.getElement(0));
    vec.setElement(1, a.getElement(1));
    vec.setElement(2, a.getElement(3));
    vec.setElement(3, a.getElement(4));
    vec.setElement(4, a.getElement(8));
    return vec;
  }

  /** {@inheritDoc} */
  public IMatrix reducedStressXStrainOperator(IMatrix a) {
    IMatrix m = new IMatrix(5, 5);
    m.setElement(0, 0, a.getElement(0, 0));
    m.setElement(0, 3, a.getElement(0, 4));
    m.setElement(0, 4, a.getElement(0, 8));
    m.setElement(1, 1, a.getElement(1, 1));
    m.setElement(1, 2, a.getElement(1, 3));
    m.setElement(2, 1, a.getElement(3, 1));
    m.setElement(2, 2, a.getElement(3, 3));
    m.setElement(3, 0, a.getElement(4, 0));
    m.setElement(3, 3, a.getElement(4, 4));
    m.setElement(3, 4, a.getElement(4, 8));
    m.setElement(4, 0, a.getElement(8, 0));
    m.setElement(4, 3, a.getElement(8, 4));
    m.setElement(4, 4, a.getElement(8, 8));
    return m;
  }

  /** {@inheritDoc} */ // Used in microplane
  public int getNumberStressOrStrain() {
    return 5;
  }

  /** {@inheritDoc} */
  public int getNumberCoupleStressOrCurvatures() {
    return 4;
  }

  /** {@inheritDoc} */
  public IVector getCoupleStressOrCurvaturesVector(IVector a) {
    IVector vec = new IVector(4);
    vec.setElement(0, a.getElement(11));
    vec.setElement(1, a.getElement(14));
    vec.setElement(2, a.getElement(15));
    vec.setElement(3, a.getElement(16));
    return vec;
  }

  /** {@inheritDoc} */
  public IMatrix reducedCoupleStressXCurvaturesOperator(IMatrix a) {
    IMatrix m = new IMatrix(4, 4);
    m.setElement(0, 0, a.getElement(2, 2));
    m.setElement(0, 2, a.getElement(2, 6));
    m.setElement(1, 1, a.getElement(5, 5));
    m.setElement(1, 3, a.getElement(5, 7));
    m.setElement(2, 0, a.getElement(6, 2));
    m.setElement(2, 2, a.getElement(6, 6));
    m.setElement(3, 1, a.getElement(7, 5));
    m.setElement(3, 3, a.getElement(7, 7));
    return m;
  }

}
