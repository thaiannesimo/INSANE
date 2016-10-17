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
 * A class representing a MicromorphicPlane.
 * 
 * @author Jamile Fuina
 * @since 05/08/2008
 */
public abstract class Micromorphic extends AnalysisModel {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a Plane Analysis Model to Micromorphic continuum.
   */
  public Micromorphic() {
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
   * Returns the P matrix used to calculate J2 and the gradient of yield surface
   * w.r.t. the stress components in associative plasticity.
   * 
   * @return The P matrix used to calculate J2 and the gradient of yield surface
   *         w.r.t. the stress components in associative plasticity.
   */
  public IMatrix getPMatrix() {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Expands the full vector containing internal variables and dual internal
   * variables of the microstretch continuum to a second order tensor containing
   * strain or stress associated to change of dimensions and distortion.
   * 
   * @param p The Material that will be used to obtain material properties.
   * @param a The IVector containing internal variables and dual internal
   *          variables of the microstretch continuum.
   * @return The second order tensor containing strain or stress associated to
   *         change of dimensions and distortion.
   */
  public Tensor getStressOrStrainTensor(IVector a, IMatrix p) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Expands the full vector containing internal variables and dual internal
   * variables of the microstretch continuum to a second order tensor containing
   * curvatures or couple-stress associated to curvatures and twist of
   * microstructure.
   * 
   * @param a The IVector containing internal variables and dual internal
   *          variables of the microstretch continuum.
   * @return The second order tensor containing curvatures or couple-stress
   *         associated to curvatures and twist of microstructure.
   */
  public Tensor getCoupleStressOrCurvaturesTensor(IVector a) {
    Tensor aux = new Tensor(2);
    aux.setElement(0, 0, a.getElement(9));
    aux.setElement(0, 1, a.getElement(10));
    aux.setElement(0, 2, a.getElement(11));
    aux.setElement(1, 0, a.getElement(12));
    aux.setElement(1, 1, a.getElement(13));
    aux.setElement(1, 2, a.getElement(14));
    aux.setElement(2, 0, a.getElement(15));
    aux.setElement(2, 1, a.getElement(16));
    aux.setElement(2, 2, a.getElement(17));
    return aux;
  }

  /**
   * Expands the full vector containing internal variables and dual internal
   * variables of the microstretch continuum to a first order tensor containing
   * gradient of the volumetric microexpansion or microforce.
   * 
   * @param a The IVector containing internal variables and dual internal
   *          variables of the microstretch continuum.
   * @return The first order tensor containing gradient of the volumetric
   *         microexpansion or microforce.
   */
  public Tensor getMicroforceOrGradMicroexpansionTensor(IVector a) {
    Tensor aux = new Tensor(1);
    aux.setElement(0, 0, a.getElement(19));
    aux.setElement(1, 0, a.getElement(20));
    aux.setElement(2, 0, a.getElement(21));
    return aux;
  }

  /**
   * Place the full vector containing internal variables and dual internal
   * variables of the microstretch continuum to a vector containing strain or
   * stress associated to change of dimensions and distortion.
   * 
   * @param a The IVector containing internal variables and dual internal
   *          variables of the microstretch continuum.
   * @return The vector containing strain or stress associated to change of
   *         dimensions and distortion.
   */
  public IVector getStressOrStrainVector(IVector a) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Place the full vector containing internal variables and dual internal
   * variables of the microstretch continuum to a vector containing curvatures
   * or couple-stress associated to curvatures and twist of microstructure.
   * 
   * @param a The IVector containing internal variables and dual internal
   *          variables of the microstretch continuum.
   * @return The vector containing curvatures or couple-stress associated to
   *         curvatures and twist of microstructure.
   */
  public IVector getCoupleStressOrCurvaturesVector(IVector a) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Place the full vector containing internal variables and dual internal
   * variables of the microstretch continuum to a vector containing gradient of
   * the volumetric microexpansion or microforce.
   * 
   * @param a The IVector containing internal variables and dual internal
   *          variables of the microstretch continuum.
   * @return The vector containing gradient of the volumetric microexpansion or
   *         microforce.
   */
  public IVector getMicroforceOrGradMicroexpansionVector(IVector a) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Reduces the matrix(9x9) representing to the dual internal variables
   * operator associated to change of dimensions and distortion.
   * 
   * @param a The matrix(9x9) representing to the dual internal variables
   *          operator associated to change of dimensions and distortion.
   * @return The dual internal variables operator according this Analysis Model
   *         associated to change of dimensions and distortion.
   */
  public IMatrix reducedStressXStrainOperator(IMatrix a) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Reduces the matrix(9x9) representing to the dual internal variables
   * operator associated to curvatures and twist of microstructure.
   * 
   * @param a The matrix(9x9) representing to the dual internal variables
   *          operator associated to curvatures and twist of microstructure.
   * @return The dual internal variables operator according this Analysis Model
   *         associated to curvatures and twist of microstructure.
   */
  public IMatrix reducedCoupleStressXCurvaturesOperator(IMatrix a) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Reduces the matrix(3x3) representing to the stress x microexpansion
   * operator to a vector according this Analysis Model.
   * 
   * @param a The matrix(3x3) representing to the stress x microexpansion
   *          operator.
   * @return The vector stress x microexpansion operator according this Analysis
   *         Model.
   */
  public IVector reducedStressXMicroexpansionOperator(IMatrix a) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Reduces the matrix(3x3) representing to the microstress x microexpansion
   * gradient operator to a matrix according this Analysis Model.
   * 
   * @param a The matrix(3x3) representing to the microstress x microexpansion
   *          gradient operator
   * @return The matrix microstress x microexpansion gradient operator according
   *         this Analysis Model.
   */
  public IMatrix reducedMicroStressXGradMicroexpansionOperator(IMatrix a) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the number of dual internal variables associated to change of
   * dimensions and distortion.
   * 
   * @return the number of dual internal variables associated to change of
   *         dimensions and distortion.
   */
  public int getNumberStressOrStrain() {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the number of dual internal variables associated to curvatures and
   * twist of microstructure.
   * 
   * @return the number of dual internal variables associated to curvatures and
   *         twist of microstructure.
   */
  public int getNumberCoupleStressOrCurvatures() {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the matrix of the couplestress x curvatures operator multiplied by
   * factor.
   * 
   * @param m The matrix containing the couplestress x curvatures operator.
   * @param p The matrix of material properties.
   * @return the matrix of the couplestress x curvatures operator multiplied by
   *         factor.
   */
  public IMatrix getFactorCoupleStressXCurvaturesOperator(IMatrix m, IMatrix p) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the internal variables (strain and curvature) or dual internal
   * variables (stress and couplestress) of the micropolar continuum to a only
   * vector.
   * 
   * @param stress The IVector containing internal variables or dual internal
   *          variables of the micropolar continuum associated to change of
   *          dimensions and distortion.
   * @param couplestress The IVector containing internal variables or dual
   *          internal variables of the micropolar continuum associated to
   *          curvatures and twist of microstructure.
   * @return The internal variables (strain and curvature) or dual internal
   *         variables (stress and couplestress) of the micropolar continuum to
   *         a only vector.
   */
  public IVector groupVectorMicropolar(IVector stress, IVector couplestress) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the internal variables (strain, curvature, microexpansion and your
   * gradient) or dual internal variables (stress, couplestress, microstress and
   * microforce) of the microstretch continuum to a only vector.
   * 
   * @param stress The vector containing internal variables or dual internal
   *          variables of the microstretch continuum associated to change of
   *          dimensions and distortion.
   * @param couplestress The vector containing internal variables or dual
   *          internal variables of the microstretch continuum associated to
   *          curvatures and twist of microstructure.
   * @param microstress The value associated to microstress of the microstretch
   *          continuum.
   * @param microforce The vector associated to microforce of the microstretch
   *          continuum.
   * @return The internal variables (strain, curvature, microexpansio and your
   *         gradient) or dual internal variables (stress, couplestress,
   *         microstress and microforce) of the microstretch continuum to a only
   *         vector.
   */
  public IVector groupVectorMicrostretch(IVector stress, IVector couplestress, double microstress, IVector microforce) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the matrix with the dual internal operators (stress and
   * couplestress) of the micropolar continuum to a only matrix.
   * 
   * @param ctStress The matrix containing dual internal operator of the
   *          micropolar continuum associated to change of dimensions and
   *          distortion.
   * @param ctCouplestress The matrix containing dual internal operator of the
   *          micropolar continuum associated to curvatures and twist of
   *          microstructure.
   * @return The matrix with the dual internal operators (stress and
   *         couplestress) of the micropolar continuum to a only matrix.
   */
  public IMatrix groupIMatrixMicropolar(IMatrix ctStress, IMatrix ctCouplestress) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the matrix with the dual internal operators (stress, couplestress,
   * microstress and microforce) of the microstretch continuum to a only matrix.
   * 
   * @param ctStress The matrix containing dual internal operator of the
   *          microstretch continuum associated to change of dimensions and
   *          distortion.
   * @param ctCouplestress The matrix containing dual internal operator of the
   *          microstretch continuum associated to curvatures and twist of
   *          microstructure.
   * @param eSigmaPhiTanV The vector containing dual internal operator of the
   *          microstretch continuum associated to stress and microexpansion.
   * @param eMicrostressGammaTanV The vector containing dual internal operator
   *          of the microstretch continuum associated to microstress and
   *          strain.
   * @param eMicrostressTan The value associated to microstress x microexpansion
   *          of the microstretch continuum .
   * @param eLambdaTanM2 The vector containing dual internal operator of the
   *          microstretch continuum associated to microforce and microexpansion
   *          gradient.
   * @return The matrix with the dual internal operators (stress and
   *         couplestress) of the microstretch continuum to a only matrix.
   */
  public IMatrix groupIMatrixMicrostretch(IMatrix ctStress, IVector eSigmaPhiTanV, IMatrix ctCouplestress,
      double eMicrostressTan, IVector eMicrostressGammaTanV, IMatrix eLambdaTanM2) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Modifies the elastic constitutive modulus related with the translatory
   * motions in volumetric direction according analysis model.
   * 
   * @param evu The elastic constitutive modulus related with the translatory
   *          motions in volumetric direction.
   * @param p The matrix of material properties.
   * @return The Evu modified.
   */
  public double modifyEvuElastic(double evu, IMatrix p) {
    throw new UnsupportedOperationException("Operation not supported");
  }

}
