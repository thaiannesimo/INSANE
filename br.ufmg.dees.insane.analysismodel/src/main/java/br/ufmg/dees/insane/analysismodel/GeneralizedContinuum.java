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

/**
 * A class representing an analysis model for generalized continua.
 * 
 * @author Lapo Gori
 * @since March 2016
 */
public abstract class GeneralizedContinuum extends AnalysisModel {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs an analysis model for a generalized continuum.
   */
  public GeneralizedContinuum() {
    // TODO Auto-generated constructor stub
  }

  /**
   * Returns the jacobian matrix.
   * 
   * @param dl The matrix of local derivates.
   * @param cN The matrix of nodal coordinates.
   * @return dl * cN The jacobian matrix.
   */
  protected IMatrix getJacobian(IMatrix dl, IMatrix cN) {
    IMatrix jacobian = new IMatrix(this.getDominion(), this.getDominion());
    jacobian.mul(dl, cN);
    return jacobian;
  }

  /** {@inheritDoc} */
  @Override
  public double getJacobianTransformation(IMatrix dl, IMatrix cN) {
    IMatrix jacobian = new IMatrix(this.getDominion(), this.getDominion());
    jacobian.mul(dl, cN);
    double detJ = jacobian.determinantLU();
    return detJ;
  }

  /** {@inheritDoc} */
  @Override
  public double[] getSpaceAngles(IMatrix dl, IMatrix cN) {
    double[] angles = { 0, 0, 0 };
    return angles;
  }

  /** {@inheritDoc} */
  @Override
  public ArrayList<StringPointValues> getDOFLabels(int n) {
    ArrayList<StringPointValues> al = new ArrayList<StringPointValues>();
    StringPointValues spv = this.getDOFLabels();
    for (int i = 0; i < n; i++) {
      al.add(i, spv);
    }
    return al;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix modifyDualInternalVariablesOperator(IMatrix e, GeometricProperties gps) {
    return e;
  }

  /** {@inheritDoc} */
  @Override
  public IVector modifyDualInternalVariablesVector(IVector s, GeometricProperties gps) {
    return s;
  }

  /**
   * Return a sub-tensor of the informed tensor, identified by the integer "n",
   * according to the considered continuum model.
   * 
   * @param tn The informed tensor
   * @param n The integer identifying the sub-tensor
   * @return The sub-tensor
   */
  public Tensor getSubTensor(Tensor tn, int n) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Set the sub-tensor "subTensor" in the global tensor "targetTensor",
   * according to this analysis model and to the parameter "n".
   * 
   * @param targetTensor The global tensor
   * @param subTensor The sub-tensor
   * @param n The parameter identifying the position of the sub-tensor
   */
  public void setSubTensor(Tensor targetTensor, Tensor subTensor, int n) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the transformation matrix of the generalized stress tensor from a
   * global to a local system. The sub-tensors of the generalized strain tensor
   * can eventually be characterized by different local systems (only in the
   * case of uncoupled loading functions?). The matrix rotationVectors contains
   * the vectors defining the rotation between the systems. In case of a single
   * local system, common to all the sub-tensors, rotationVectors is a 3 x 3
   * matrix with the three directors (u, v, h) disposed in the lines of the
   * matrix (in general, the eigenvectors of a symmetrized strain tensor). In
   * case of multiple local systems, rotationVectors is a block diagonal matrix,
   * each diagonal block containing the three directors of a system.
   * 
   * @param rotationVectors The matrix of the system directions.
   * @return The transformation matrix of the generalized strain tensor from a
   *         global to a local system.
   */
  public abstract IMatrix getGeneralizedStressTransformationMatrix(IMatrix rotationVectors);

  /**
   * Analogous to
   * <tt>getGeneralizedStressTransformationMatrix(IMatrix rotationVectors)</tt>;
   * in this case only the transformation of one of the stress sub-tensors is
   * returned.
   * 
   * @param rotationVectors The matrix of the system directors.
   * @param n The index that identifies the considered sub-tensor.
   * @return The transformation matrix of the considered sub-tensor.
   */
  public abstract IMatrix getGeneralizedStressTransformationMatrix(IMatrix rotationVectors, int n);

  /**
   * Returns the transformation matrix of the generalized strain tensor from a
   * global to a local system. The sub-tensors of the generalized strain tensor
   * can eventually be characterized by different local systems (only in the
   * case of uncoupled loading functions?). The matrix rotationVectors contains
   * the vectors defining the rotation between the systems. In case of a single
   * local system, common to all the sub-tensors, rotationVectors is a 3 x 3
   * matrix with the three directors (u, v, h) disposed in the lines of the
   * matrix (in general, the eigenvectors of a symmetrized strain tensor). In
   * case of multiple local systems, rotationVectors is a block diagonal matrix,
   * each diagonal block containing the three directors of a system.
   * 
   * @param rotationVectors The matrix of the system directions.
   * @return The transformation matrix of the generalized stress tensor from a
   *         glocal to a local system.
   */
  public abstract IMatrix getGeneralizedStrainTransformationMatrix(IMatrix rotationVectors);

  /**
   * Analogous to
   * <tt>getGeneralizedStrainTransformationMatrix(IMatrix rotationVectors)</tt>;
   * in this case only the transformation of one of the strain sub-tensors is
   * returned.
   * 
   * @param rotationVectors The matrix of the system directors.
   * @param n The index that identifies the considered sub-tensor.
   * @return The transformation matrix of the considered sub-tensor.
   */
  public abstract IMatrix getGeneralizedStrainTransformationMatrix(IMatrix rotationVectors, int n);

}
