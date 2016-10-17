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

package br.ufmg.dees.insane.materialmedia.degeneration;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.BemAnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.UnifiedConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.IsotropicConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.material.SimoJuMaterial;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawExponentialForCSDA;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;

/**
 * A class representing a BemNode Degeneration for Continuum Strong
 * Discontinuity Approach.
 * 
 * @author Rodrigo Peixoto
 * @since April 2015
 */
public class BEMDegenerationForCSDA extends PrescribedDegeneration {

  private static final long serialVersionUID = 1L;

  private boolean discontActive = false;

  private IVector displJump = new IVector(2);

  private IVector geometricGradient = new IVector(2);

  private double discontBandwidth;

  private IVector discontNormal = new IVector(2);

  private double tolerance = 0.0001;

  private int maxIter = 1000;

  private boolean conv = false;

  private final double zero = 1e-10;

  // --------------------------------------------------------------------

  /** {@inheritDoc} */
  public void setDiscontActiveStatus(boolean active) {
    discontActive = active;
  }

  /** {@inheritDoc} */
  public boolean getDiscontActiveStatus() {
    return discontActive;
  }

  /**
   * Set the displacement jump vector.
   * 
   * @param uJump An IVector.
   */
  public void setDisplacementJumpVector(IVector uJump) {
    displJump.setSize(uJump.getSize());
    displJump.set(uJump);
  }

  /**
   * Get the displacement jump vector.
   * 
   * @return displJump An IVector.
   */
  public IVector getDisplacementJumpVector() {
    return displJump;
  }

  /**
   * Set the geometric gradient vector.
   * 
   * @param dPhi An IVector.
   */
  public void setGeometricGradientVector(IVector dPhi) {
    geometricGradient.setSize(dPhi.getSize());
    geometricGradient.set(dPhi);
  }

  /**
   * Get the geometric gradient vector.
   * 
   * @return geometricGradient An IVector.
   */
  public IVector getGeometricGradientVector() {
    return geometricGradient;
  }

  /**
   * Set the discontinuity bandwidth where the dissipative effects are
   * distributed.
   * 
   * @param k A double.
   */
  public void setDiscontinuityBandwidth(double k) {
    discontBandwidth = k;
  }

  /**
   * Get the discontinuity bandwidth where the dissipative effects are
   * distributed.
   * 
   * @return discontBandwidth A double.
   */
  public double getDiscontinuityBandwidth() {
    return discontBandwidth;
  }

  /**
   * Set the normal vector to the discontinuity surface.
   * 
   * @param vNormal An IVector.
   */
  public void setDiscontinuityNormalVector(IVector vNormal) {
    discontNormal.setSize(vNormal.getSize());
    discontNormal.set(vNormal);
  }

  /**
   * Get the normal vector to the discontinuity surface.
   * 
   * @return discontNormal An IVector.
   */
  public IVector getDiscontinuityNormalVector() {
    return discontNormal;
  }

  /**
   * Set the tolerance for displacement jump evaluation.
   * 
   * @param tol A double.
   */
  public void setTolerance(double tol) {
    tolerance = tol;
  }

  /**
   * Get the tolerance for displacement jump evaluation.
   * 
   * @return tolerance A double.
   */
  public double getTolerance() {
    return tolerance;
  }

  /**
   * Set the maximum number of iterations for displacement jump evaluation.
   * 
   * @param n An integer.
   */
  public void setMaximumNumberOfIterations(int n) {
    maxIter = n;
  }

  /**
   * Get the maximum number of iterations for displacement jump evaluation.
   * 
   * @return maxIter An integer.
   */
  public int getMaximumNumberOfIterations() {
    return maxIter;
  }

  /**
   * Set the convergence status for displacement jump evaluation.
   * 
   * @param convergence A boolean.
   */
  public void setConvergence(boolean convergence) {
    conv = convergence;
  }

  /**
   * Get the convergence status for displacement jump evaluation.
   * 
   * @return conv A boolean.
   */
  public boolean getConvergence() {
    return conv;
  }

  // --------------------------------------------------------------------

  // (* Initialization methods. *)

  /** {@inheritDoc} */
  public void init(IVector uJump, IVector dPhi, double k, IVector n) {
    this.setDiscontActiveStatus(true);
    this.setDisplacementJumpVector(uJump);
    this.setGeometricGradientVector(dPhi);
    this.setDiscontinuityBandwidth(k);
    this.setDiscontinuityNormalVector(n);
    super.init();
  }

  /** {@inheritDoc} */
  public void init(IVector dPhi, double k) {
    this.setGeometricGradientVector(dPhi);
    this.setDiscontinuityBandwidth(k);
    this.setDisplacementJumpVector(new IVector(this.getRepresentation().getAnalysisModel().getDominion()));
    this.setDiscontinuityNormalVector(new IVector(this.getRepresentation().getAnalysisModel().getDominion()));
    super.init();
  }

  /** {@inheritDoc} */
  public void init(double k) {
    this.setGeometricGradientVector(new IVector(this.getRepresentation().getAnalysisModel().getDominion()));
    this.setDiscontinuityBandwidth(k);
    this.setDisplacementJumpVector(new IVector(this.getRepresentation().getAnalysisModel().getDominion()));
    this.setDiscontinuityNormalVector(new IVector(this.getRepresentation().getAnalysisModel().getDominion()));
    super.init();
  }

  // --------------------------------------------------------------------

  // (* Methods to evaluate the displacement jump. *)

  /**
   * A method to evaluates the displacement jump components using Newton's
   * iterative method.
   * 
   * @param e An IVector with the current regular part of strain.
   * @throws Exception An exception can be thrown.
   */
  public void updateDiplacementJump(IVector e) throws Exception {

    int j = 0;
    IVector duJump = new IVector(displJump.getSize());
    this.setConvergence(false);

    do {
      j++;
      if (j > maxIter) {
        System.out.print("\n Non-convergence during displacement jump evaluation. \n\n");
        break;
      }
      // if (j >= 950) {
      // System.out.print("\n Critical number of iterations during displacement
      // jump evaluation: " + j + "\n");
      // System.out.print(" Error = " + duJump.norm() / displJump.norm() +
      // "\n");
      // System.out.print(" duJump = " + duJump.getElement(0) + ", " +
      // duJump.getElement(1) + "\n");
      // System.out.print(" uJump = " + displJump.getElement(0) + ", " +
      // displJump.getElement(1) + "\n\n");
      // }

      IVector f = this.getResidualDiscontEquilibriumVector(e);
      f.scale(-1.0);
      IMatrix dfdu = this.getTangOpForInterfaceEquilibriumEqEvaluation();
      duJump.set(new LinearEquationSystems().croutSolver(dfdu, f));
      displJump.add(duJump);

      if (displJump.norm() > zero) {
        if ((duJump.norm() / displJump.norm()) < tolerance) {
          this.setConvergence(true);
        }
      } else {
        if ((duJump.norm() / zero) < tolerance) {
          this.setConvergence(true);
        }
      }
    } while (!conv);

  }

  /**
   * A method to evaluates the residual equilibrium vector in the discontinuity
   * surface.
   * 
   * @param e An IVector with the regular and continuous part of the strain.
   * @return resDiscontEqVector An IVector with the residual vector.
   * @throws Exception An Exception can be thrown.
   */
  public IVector getResidualDiscontEquilibriumVector(IVector e) throws Exception {

    Representation repr = this.getRepresentation();
    AnalysisModel am = repr.getAnalysisModel();

    IMatrix mEo = am.getDualInternalVariablesOperator(this.getMaterial().getPs());
    IMatrix mDPhi = ((BemAnalysisModel) am).getSymmetricPartOfAGradientVectorAsMatrix(geometricGradient);
    IMatrix mNc = ((BemAnalysisModel) am).getSymmetricPartOfAGradientVectorAsMatrix(discontNormal);
    IMatrix mbNcT = ((BemAnalysisModel) am).getGradientVectorAsMatrix(discontNormal);
    mbNcT.transpose();

    IVector vDPhiJumpU = mDPhi.mul(displJump);

    IVector vInterfaceStrain = new IVector(e);
    vInterfaceStrain.add(vDPhiJumpU.scale2(-1.0));
    vInterfaceStrain.add((mNc.mul(displJump)).scale2(1.0 / discontBandwidth));

    IVector vInterfaceStress = repr.getCm().mountDualInternalVariableVector(vInterfaceStrain, am, this.getMaterial(),
        repr.getConstitutiveVariables(), repr.getPreviousVariables());
    vInterfaceStress = am.modifyDualInternalVariablesVector(vInterfaceStress, this.getGeometricProperties());

    IVector r = new IVector(vInterfaceStress.scale2(-1.0));
    r.add(mEo.mul(e));
    r.add((mEo.mul(vDPhiJumpU)).scale2(-1.0));

    IVector resDiscontEqVector = mbNcT.mul(r);

    return resDiscontEqVector;

  }

  /**
   * A method to evaluates the tangential operator for linearization of the
   * discontinuity surface equilibrium equation, used in Newton's method.
   * 
   * @return An IMatrix.
   * @throws Exception An Exception can be thrown.
   */
  public IMatrix getTangOpForInterfaceEquilibriumEqEvaluation() throws Exception {

    Representation repr = this.getRepresentation();
    AnalysisModel am = repr.getAnalysisModel();

    IMatrix mEo = am.getDualInternalVariablesOperator(this.getMaterial().getPs());
    IMatrix mDPhi = ((BemAnalysisModel) am).getSymmetricPartOfAGradientVectorAsMatrix(geometricGradient);
    IMatrix mNc = ((BemAnalysisModel) am).getSymmetricPartOfAGradientVectorAsMatrix(discontNormal);
    IMatrix mbNcT = ((BemAnalysisModel) am).getGradientVectorAsMatrix(discontNormal);
    mbNcT.transpose();

    IMatrix mInterfaceEt = repr.getCm().mountCt(am, this.getMaterial(), repr.getConstitutiveVariables());
    mInterfaceEt = am.modifyDualInternalVariablesOperator(mInterfaceEt, this.getGeometricProperties());

    IMatrix mAux1 = mDPhi.scale2(-1.0);
    mAux1.add(mNc.scale2(1.0 / discontBandwidth));
    IMatrix mAux2 = new IMatrix(mInterfaceEt.mul2(mAux1));
    mAux2.scale(-1.0);
    IMatrix mAux3 = new IMatrix(mEo.mul2(mDPhi));
    mAux3.scale(-1.0);
    mAux3.add(mAux2);

    return mbNcT.mul2(mAux3);

  }

  // --------------------------------------------------------------------

  // (* Stresses and Tangent Operator. *)

  /** {@inheritDoc} */
  @Override
  public IVector mountDualInternalVariableVector(IVector v) throws Exception {

    Representation repr = this.getRepresentation();
    AnalysisModel am = repr.getAnalysisModel();
    updateBandwidthForInelasticLaw();

    if (!discontActive) {
      IVector stress = repr.getCm().mountDualInternalVariableVector(v, am, this.getMaterial(),
          repr.getConstitutiveVariables(), repr.getPreviousVariables());
      stress = am.modifyDualInternalVariablesVector(stress, this.getGeometricProperties());
      repr.getConstitutiveVariables().put(Degeneration.IVAR, v);
      repr.getConstitutiveVariables().put(Degeneration.DIVAR, stress);
      return stress;
    } else {
      this.updateDiplacementJump(v);
      IMatrix mEo = am.getDualInternalVariablesOperator(this.getMaterial().getPs());
      IVector boundedStrain = new IVector(v);
      IMatrix mDPhi = ((BemAnalysisModel) am).getSymmetricPartOfAGradientVectorAsMatrix(geometricGradient);
      boundedStrain.add((mDPhi.mul(displJump)).scale2(-1.0));
      IVector stress = mEo.mul(boundedStrain);
      stress = am.modifyDualInternalVariablesVector(stress, this.getGeometricProperties());
      repr.getConstitutiveVariables().put(Degeneration.IVAR, v);
      repr.getConstitutiveVariables().put(Degeneration.DIVAR, stress);

      return stress;
    }

  }

  /** {@inheritDoc} */
  @Override
  public IMatrix mountCt() throws Exception {

    Representation repr = this.getRepresentation();
    AnalysisModel am = repr.getAnalysisModel();

    IMatrix mEo = am.getDualInternalVariablesOperator(this.getMaterial().getPs());

    if (this.getDiscontActiveStatus()) {

      IMatrix dfdu = this.getTangOpForInterfaceEquilibriumEqEvaluation();
      IMatrix invDfDu = dfdu.inverse();
      IMatrix mDPhi = ((BemAnalysisModel) am).getSymmetricPartOfAGradientVectorAsMatrix(geometricGradient);
      IMatrix mbNcT = ((BemAnalysisModel) am).getGradientVectorAsMatrix(discontNormal);
      mbNcT.transpose();
      IMatrix mInterfaceEt = repr.getCm().mountCt(am, this.getMaterial(), repr.getConstitutiveVariables());
      mInterfaceEt = am.modifyDualInternalVariablesOperator(mInterfaceEt, this.getGeometricProperties());

      mInterfaceEt.scale(-1.0);
      IMatrix mAux1 = new IMatrix(mEo.add2(mInterfaceEt));
      IMatrix mAux2 = new IMatrix(mbNcT.mul2(mAux1));
      IMatrix mAux3 = new IMatrix(invDfDu.mul2(mAux2));
      IMatrix mAux4 = new IMatrix(mDPhi.mul2(mAux3));
      mAux4.scale(-1.0);
      IMatrix mI = new IMatrix(mAux4.getNumRow(), mAux4.getNumCol());
      mI.setIdentity();
      mEo.mul(mI.add2(mAux4));

    }

    return mEo;

  }

  // --------------------------------------------------------------------

  /**
   * A method that verifies if the discontinuity initiation condition was
   * achieved. If true, the discontinuity is activated.
   * 
   * @throws Exception An Exception can be thrown.
   */
  public void checkAndActivateDiscontinuity() throws Exception {

    Representation repr = this.getRepresentation();

    if (this.getRepresentation().getCm() instanceof UnifiedConstitutiveModel) {

      if (((UnifiedConstitutiveModel) this.getRepresentation().getCm())
          .getFilter() instanceof IsotropicConstitutiveModelFilter) {
        if ((Double) this.getRepresentation()
            .getConstitutiveVariables(IsotropicConstitutiveModelFilter.SDAMAGE) != 0.0) {
          this.setDiscontActiveStatus(true);
          this.evaluateDiscontNormalOrientation((IVector) repr.getConstitutiveVariables().get(Degeneration.DIVAR));
        }
      }

    }

  }

  /**
   * A method to evaluate the normal vector to the discontinuity surface. Until
   * now, the normal is taken in the same direction to the first principal
   * stress orientation, in the moment of the beginning of dissipative effects.
   * 
   * @param stress An IVector with the stress.
   */
  public void evaluateDiscontNormalOrientation(IVector stress) {

    Representation repr = this.getRepresentation();
    AnalysisModel am = repr.getAnalysisModel();
    IMatrix aux = am.getActiveDualInternalVariablesTensor(stress);
    IEigenvalueDecomposition ievd = new IEigenvalueDecomposition(aux);
    IMatrix eigenvectors = new IMatrix(ievd.getV());
    IMatrix eigenvalues = new IMatrix(ievd.getD());

    int pos = 0;
    double maxEigenvalue = eigenvalues.getElement(0, 0);
    for (int i = 1; i < eigenvalues.getNumCol(); i++) {
      if (eigenvalues.getElement(i, i) > maxEigenvalue) {
        pos = i;
        maxEigenvalue = eigenvalues.getElement(i, i);
      }
    }

    // IVector vNormal = new IVector(eigenvectors.getColumn(pos));
    // vNormal.setSize(am.getDominion());
    // vNormal.scale(1.0 / vNormal.norm());

    IVector vNormal = new IVector(2);
    vNormal.setElement(0, 1.0);
    vNormal.setElement(1, 0.0);

    // vNormal.setAllElements(0.0);
    // vNormal.setElement(0, -2.0);
    // vNormal.setElement(1, 1.0);
    // vNormal.scale(1.0 / vNormal.norm());

    this.setDiscontinuityNormalVector(vNormal);

  }

  /**
   * A method to update the bandwidth for the inelastic law.
   */
  public void updateBandwidthForInelasticLaw() {

    if (this.getMaterial() instanceof SimoJuMaterial) {
      ((DamageLawExponentialForCSDA) this.getMaterial().getDamageLaw()).setAlpha(discontBandwidth);
    }

  }
}
