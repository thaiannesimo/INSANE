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
import br.ufmg.dees.insane.analysismodel.BemPlaneStrain;
import br.ufmg.dees.insane.analysismodel.BemPlaneStress;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.UnifiedConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.IsotropicConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmOliver;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmSimoJu;
import br.ufmg.dees.insane.materialmedia.localizationanalysis.CartesianParametrization;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.SimoJuMaterial;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawExponentialForCsda;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;
import br.ufmg.dees.insane.util.linearalgebra.solver.Solver.SolverType;

import java.util.HashMap;
import java.util.concurrent.TimeUnit;

/**
 * A class representing a BemNode Degeneration for Continuum Strong Discontinuity Approach.
 * @author Rodrigo Peixoto
 * @since April 2015
 */
public class BemDegenerationForCsda extends PrescribedDegeneration {

  private static final long serialVersionUID = 1L;

  private boolean discontActive = false;

  private IVector displJump = new IVector(2);   // correção para 3 é feita em método "init", para caso tridimensional

  private IVector geometricGradient = new IVector(2);

  private double discontBandwidth;

  private IVector prevDiscontNormal = new IVector(2);

  private IVector discontNormal = new IVector(2);
  
  private IVector dirPrincipalStress = new IVector(3);
  private IVector dirBifucation = new IVector(3);

  private double tolerance = 0.0005;  // 0.0001

  private int maxIter = 50000;

  private boolean conv = false;

  private final double zero = 1e-10;

  private boolean limitNormal = false;

  /** The map with some damage parameters specific of a bemNode. */
  private HashMap<Object, Object> specificDamageVariables;
  
  /**
   * Set the discontActive status.
   * @param active A boolean.
   */
  public void setDiscontActiveStatus(boolean active) {
    discontActive = active;
  }

  /**
   * Get the discontActive status.
   * @return discontActive A boolean.
   */
  public boolean getDiscontActiveStatus() {
    return discontActive;
  }

  /**
   * Set the displacement jump vector.
   * @param ujump An IVector.
   */
  public void setDisplacementJumpVector(IVector ujump) {
    displJump.setSize(ujump.getSize());
    displJump.set(ujump);
  }

  /**
   * Get the displacement jump vector.
   * @return displJump An IVector.
   */
  public IVector getDisplacementJumpVector() {
    return displJump;
  }

  /**
   * Set the geometric gradient vector.
   * @param dphi An IVector.
   */
  public void setGeometricGradientVector(IVector dphi) {
    geometricGradient.setSize(dphi.getSize());
    geometricGradient.set(dphi);
  }

  /**
   * Get the geometric gradient vector.
   * @return geometricGradient An IVector.
   */
  public IVector getGeometricGradientVector() {
    return geometricGradient;
  }

  /**
   * Set the discontinuity bandwidth where the dissipative effects are distributed.
   * @param k A double.
   */
  public void setDiscontinuityBandwidth(double k) {
    discontBandwidth = k;
  }

  /**
   * Get the discontinuity bandwidth where the dissipative effects are distributed.
   * @return discontBandwidth A double.
   */
  public double getDiscontinuityBandwidth() {
    return discontBandwidth;
  }

  /**
   * Set the previous normal vector to the discontinuity surface.
   * @param normal An IVector.
   */
  public void setPrevDiscontinuityNormalVector(IVector normal) {
    prevDiscontNormal.setSize(normal.getSize());
    prevDiscontNormal.set(normal);
  }

  /**
   * Get the previous normal vector to the discontinuity surface.
   * @return prevDiscontNormal An IVector.
   */
  public IVector getPrevDiscontinuityNormalVector() {
    return prevDiscontNormal;
  }

  /**
   * Set the normal vector to the discontinuity surface.
   * @param normal An IVector.
   */
  public void setDiscontinuityNormalVector(IVector normal) {
    discontNormal.setSize(normal.getSize());
    discontNormal.set(normal);
  }

  /**
   * Get the normal vector to the discontinuity surface.
   * @return discontNormal An IVector.
   */
  public IVector getDiscontinuityNormalVector() {
    return discontNormal;
  }

  /**
   * Set the tolerance for displacement jump evaluation.
   * @param tol A double.
   */
  public void setTolerance(double tol) {
    tolerance = tol;
  }

  /**
   * Get the tolerance for displacement jump evaluation.
   * @return tolerance A double.
   */
  public double getTolerance() {
    return tolerance;
  }

  /**
   * Set the maximum number of iterations for displacement jump evaluation.
   * @param iter An integer.
   */
  public void setMaximumNumberOfIterations(int iter) {
    maxIter = iter;
  }

  /**
   * Get the maximum number of iterations for displacement jump evaluation.
   * @return maxIter An integer.
   */
  public int getMaximumNumberOfIterations() {
    return maxIter;
  }

  /**
   * Set the convergence status for displacement jump evaluation.
   * @param convergence A boolean.
   */
  public void setConvergence(boolean convergence) {
    conv = convergence;
  }

  /**
   * Get the convergence status for displacement jump evaluation.
   * @return conv A boolean.
   */
  public boolean getConvergence() {
    return conv;
  }

  /**
   * Set the limit normal boolean.
   * @param ln A boolean.
   */
  public void setLimitNormal(boolean ln) {
    limitNormal = ln;
  }

  /**
   * Get the limit normal boolean.
   * @return limitNormal A boolean.
   */
  public boolean getLimitNormal() {
    return limitNormal;
  }
  
  public Object getSpecificDamageVariables(String key) {
    return specificDamageVariables.get(key);
  }
  public HashMap<Object, Object> getSpecificDamageVariables() {
    return specificDamageVariables;
  }
  public void setSpecificDamageVariables(String key, Object obj) {
    specificDamageVariables.put(key, obj);
  }
  public void setSpecificDamageVariables(HashMap<Object, Object> specificDamageVariables) {
    this.specificDamageVariables = specificDamageVariables;
  }

  public IVector getDirPrincipalStress() {
    return dirPrincipalStress;
  }
  public void setDirPrincipalStress(IVector dirPrincipalStress) {
    this.dirPrincipalStress = dirPrincipalStress;
  }  
  public IVector getDirBifucation() {
    return dirBifucation;
  }
  public void setDirBifucation(IVector dirBifucation) {
    this.dirBifucation = dirBifucation;
  }  
  
  // (* Initialization methods. *)

  /**
   * Initialization defining the parameters:<br>
   * uJump: displacement jump components,<br>
   * dPhi: Grad Phi components,<br>
   * k: localization bandwidth,<br>
   * normal: normal vector to the discontinuity direction.
   * @param uJump An IVector.
   * @param dPhi An IVector.
   * @param k a double.
   * @param normal An IVector.
   */
  public void init(IVector uJump, IVector dPhi, double k, IVector normal) {
    this.setDiscontActiveStatus(true);
    this.setDisplacementJumpVector(uJump);
    this.setGeometricGradientVector(dPhi);
    this.setDiscontinuityBandwidth(k);
    this.setDiscontinuityNormalVector(normal);
    ((DamageLawExponentialForCsda) this.getMaterial().getDamageLaw()).setL(k);
    super.init();
  }

  /**
   * Initialization defining the parameters:<br>
   * dPhi: Grad Phi components,<br>
   * k: localization bandwidth.
   * @param dPhi An IVector.
   * @param k a double.
   */
  public void init(IVector dPhi, double k) {
    this.setGeometricGradientVector(dPhi);
    this.setDiscontinuityBandwidth(k);
    this.setDisplacementJumpVector(new IVector(this.getRepresentation().getAnalysisModel().getDominion()));
    this.setDiscontinuityNormalVector(new IVector(this.getRepresentation().getAnalysisModel().getDominion()));
    ((DamageLawExponentialForCsda) this.getMaterial().getDamageLaw()).setL(k);
    super.init();
  }

  /**
   * Initialization defining the parameter:<br>
   * k: localization bandwidths.
   * @param k a double.
   */
  public void init(double k) {
    this.setGeometricGradientVector(new IVector(this.getRepresentation().getAnalysisModel().getDominion()));
    this.setDiscontinuityBandwidth(k);
    this.setDisplacementJumpVector(new IVector(this.getRepresentation().getAnalysisModel().getDominion()));
    this.setDiscontinuityNormalVector(new IVector(this.getRepresentation().getAnalysisModel().getDominion()));
    ((DamageLawExponentialForCsda) this.getMaterial().getDamageLaw()).setL(k);
    super.init();
  }
  
  /**
   * Inits Specific Damage Variables (for weak discontinuity regime transition).
   */
  public void specificDamageVariablesInit() {
    this.specificDamageVariables = new HashMap<Object, Object>(7);
    this.specificDamageVariables.put("rb_value", 0.0);
    this.specificDamageVariables.put("qb_value", 0.0);
    this.specificDamageVariables.put("bifurcated_status", false);
    this.specificDamageVariables.put("hb_value", 0.0);
    this.specificDamageVariables.put("qsd_value", 0.0);
    this.specificDamageVariables.put("rsd_value", 0.0);
    this.specificDamageVariables.put("h_value", 0.0);
  }
  

  // (* Methods to evaluate the displacement jump. *)

  /**
   * A method to evaluates the displacement jump components using Newton's iterative method.
   * @param e An IVector with the current regular part of strain.
   * @throws Exception An exception can be thrown.
   */
  public void updateDiplacementJump(IVector e) throws Exception {

    int j = 0;
    IVector duJump = new IVector(displJump.getSize());
    this.setConvergence(false);
    LinearEquationSystems sel = new LinearEquationSystems(SolverType.Crout);
    
    
    Representation repr = this.getRepresentation();
    AnalysisModel am = repr.getAnalysisModel();
    IMatrix matrixEo = am.getDualInternalVariablesOperator(this.getMaterial().getPs());
    IMatrix mdPhi = ((BemAnalysisModel) am).getSymmetricPartOfAGradientVectorAsMatrix(geometricGradient);
    IMatrix matrixNc = ((BemAnalysisModel) am).getSymmetricPartOfAGradientVectorAsMatrix(discontNormal);
    IMatrix mbNcT = ((BemAnalysisModel) am).getGradientVectorAsMatrix(discontNormal);
    mbNcT.transpose();
 
    double value = 0.0;
    double value2 = 0.0;
    double value3 = 0.0;
    do {
      j++;
      if (j > maxIter) {
        System.out.print("\n NON-CONVERGENCE during displac. jump evaluation (error= " + value3 + ") -<<<<<<<<<<<<<<<<<<<<< \n");
        System.out.print("    (displJump.norm= " + value + "; duJump.norm= " + value2 + ")\n");
        System.out.print("    displJump= [" + displJump.getElement(0) + "; " + displJump.getElement(1) + "; " + displJump.getElement(2) + "]\n");
//        System.out.print("  normal= [" + discontNormal.getElement(0) + "; " + discontNormal.getElement(1) + "; " + discontNormal.getElement(2) + "]\n");
//        System.out.print("  gradie= [" + geometricGradient.getElement(0) + "; " + geometricGradient.getElement(1) + "; " + geometricGradient.getElement(2) + "]\n");
//        System.in.read();
        break;
      }
      
//      IVector f = this.getResidualDiscontEquilibriumVector(e);
      IVector f = this.getResidualDiscontEquilibriumVector(e, matrixEo, mdPhi, matrixNc, mbNcT);
      f.scale(-1.0);
//      IMatrix dfdu = this.getTangOpForInterfaceEquilibriumEqEvaluation();
      IMatrix dfdu = this.getTangOpForInterfaceEquilibriumEqEvaluation(mbNcT);
      sel.setSystem(dfdu, f);
      sel.solveEquations();
      duJump.set(sel.getXVector());
      displJump.add(duJump);
      value = displJump.norm();
      value2 = duJump.norm();
      value3 = (value2 / value);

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
   * A method to evaluates the residual equilibrium vector in the discontinuity surface.
   * @param regStrain An IVector with the regular and continuous part of the strain.
   * @return resDiscontEqVector An IVector with the residual vector.
   * @throws Exception An Exception can be thrown.
   */
//  public IVector getResidualDiscontEquilibriumVector(IVector regStrain) throws Exception {
  public IVector getResidualDiscontEquilibriumVector(IVector regStrain, IMatrix matrixEo, IMatrix mdPhi, IMatrix matrixNc, IMatrix mbNcT) throws Exception {

    Representation repr = this.getRepresentation();
    AnalysisModel am = repr.getAnalysisModel();

//    IMatrix mdPhi = ((BemAnalysisModel) am).getSymmetricPartOfAGradientVectorAsMatrix(geometricGradient);
//    IMatrix matrixNc = ((BemAnalysisModel) am).getSymmetricPartOfAGradientVectorAsMatrix(discontNormal);
//    IMatrix mbNcT = ((BemAnalysisModel) am).getGradientVectorAsMatrix(discontNormal);
//    mbNcT.transpose();

    IVector vdPhiJumpU = mdPhi.mul(displJump);

    IVector interfaceStrain = new IVector(regStrain);
    interfaceStrain.add(vdPhiJumpU.scale2(-1.0));
    interfaceStrain.add((matrixNc.mul(displJump)).scale2(1.0 / discontBandwidth));

    IVector interfaceStress = repr.getCm().mountDualInternalVariableVector(interfaceStrain, am, this.getMaterial(), repr.getConstitutiveVariables(), repr.getPreviousVariables());
    interfaceStress = am.modifyDualInternalVariablesVector(interfaceStress, this.getGeometricProperties());

    IVector resid = new IVector(interfaceStress.scale2(-1.0));
//    IMatrix matrixEo = am.getDualInternalVariablesOperator(this.getMaterial().getPs());
    resid.add(matrixEo.mul(regStrain));
    resid.add((matrixEo.mul(vdPhiJumpU)).scale2(-1.0));

    IVector resDiscontEqVector = mbNcT.mul(resid);

    return resDiscontEqVector;

  }

  /**
   * A method to evaluates the tangential operator for linearization of the discontinuity surface equilibrium equation,
   * used in Newton's method.
   * @return An IMatrix.
   * @throws Exception An Exception can be thrown.
   */
  public IMatrix getTangOpForInterfaceEquilibriumEqEvaluation(IMatrix mbNcT) throws Exception {

    Representation repr = this.getRepresentation();
    AnalysisModel am = repr.getAnalysisModel();

    IMatrix mdPhi = ((BemAnalysisModel) am).getSymmetricPartOfAGradientVectorAsMatrix(geometricGradient);
    IMatrix matrixNc = ((BemAnalysisModel) am).getSymmetricPartOfAGradientVectorAsMatrix(discontNormal);
//    IMatrix mbNcT = ((BemAnalysisModel) am).getGradientVectorAsMatrix(discontNormal);
//    mbNcT.transpose();

    IMatrix matrixInterfaceEt = repr.getCm().mountCt(am, this.getMaterial(), repr.getConstitutiveVariables());
    matrixInterfaceEt = am.modifyDualInternalVariablesOperator(matrixInterfaceEt, this.getGeometricProperties());

    IMatrix matrixAux1 = mdPhi.scale2(-1.0);
    matrixAux1.add(matrixNc.scale2(1.0 / discontBandwidth));
    IMatrix matrixAux2 = new IMatrix(matrixInterfaceEt.mul2(matrixAux1));
    matrixAux2.scale(-1.0);
    IMatrix matrixEo = am.getDualInternalVariablesOperator(this.getMaterial().getPs());
    IMatrix matrixAux3 = new IMatrix(matrixEo.mul2(mdPhi));
    matrixAux3.scale(-1.0);
    matrixAux3.add(matrixAux2);

    return mbNcT.mul2(matrixAux3);

  }

  // (* Stresses and Tangent Operator. *)

  @Override
  public IVector mountDualInternalVariableVector(IVector strain) throws Exception {

    Representation repr = this.getRepresentation();
    AnalysisModel am = repr.getAnalysisModel();

    if (!discontActive) {

      IVector stress = repr.getCm().mountDualInternalVariableVector(strain, am, this.getMaterial(), repr.getConstitutiveVariables(), repr.getPreviousVariables());
      stress = am.modifyDualInternalVariablesVector(stress, this.getGeometricProperties());
      repr.getConstitutiveVariables().put(Degeneration.IVAR, strain);
      repr.getConstitutiveVariables().put(Degeneration.DIVAR, stress);

      return stress;

    } else {

      updateBandwidthFromInelasticLaw();
      this.updateDiplacementJump(strain);    // <<<<< atualização do salto de deslocamento no passo
      
      if (!this.getConvergence()) {     // this is used to force the analysis to be interrupted, imposing a hight strains
        if (strain.getSize() == 6) {
//          System.in.read();
//          temporaryCtrl = true;
//          return aux;
          this.setMaximumNumberOfIterations(20001);
//          Thread.sleep(120000);
        }
      }
      
      IMatrix matrixEo = am.getDualInternalVariablesOperator(this.getMaterial().getPs());
      IVector regStrain = new IVector(strain);
      IMatrix mdPhi = ((BemAnalysisModel) am).getSymmetricPartOfAGradientVectorAsMatrix(geometricGradient);
      regStrain.add((mdPhi.mul(displJump)).scale2(-1.0));
      IVector stress = matrixEo.mul(regStrain);
      stress = am.modifyDualInternalVariablesVector(stress, this.getGeometricProperties());
      repr.getConstitutiveVariables().put(Degeneration.IVAR, strain);
      repr.getConstitutiveVariables().put(Degeneration.DIVAR, stress);

      return stress;

    }

  }

  @Override
  public IMatrix mountCt() throws Exception {

    Representation repr = this.getRepresentation();
    AnalysisModel am = repr.getAnalysisModel();
        
//    matrixEo = am.getDualInternalVariablesOperator(this.getMaterial().getPs());
//    mdPhi = ((BemAnalysisModel) am).getSymmetricPartOfAGradientVectorAsMatrix(geometricGradient);
//    matrixNc = ((BemAnalysisModel) am).getSymmetricPartOfAGradientVectorAsMatrix(discontNormal);
//    mbNcT = ((BemAnalysisModel) am).getGradientVectorAsMatrix(discontNormal);
//    mbNcT.transpose();

    IMatrix mEo = am.getDualInternalVariablesOperator(this.getMaterial().getPs()); 
//    IMatrix mEo = matrixEo;
    if (this.getDiscontActiveStatus()) {

      IMatrix mbNcT = ((BemAnalysisModel) am).getGradientVectorAsMatrix(discontNormal); 
      mbNcT.transpose();
      IMatrix mInterfaceEt = repr.getCm().mountCt(am, this.getMaterial(), repr.getConstitutiveVariables());
      mInterfaceEt = am.modifyDualInternalVariablesOperator(mInterfaceEt, this.getGeometricProperties());

      mInterfaceEt.scale(-1.0);
      IMatrix dfdu = this.getTangOpForInterfaceEquilibriumEqEvaluation(mbNcT);
      IMatrix invDfDu = dfdu.inverse();
      IMatrix mDPhi = ((BemAnalysisModel) am).getSymmetricPartOfAGradientVectorAsMatrix(geometricGradient);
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
   * A method that verifies if the discontinuity initiation condition was achieved. If true, the discontinuity is
   * activated.
   * @throws Exception An Exception can be thrown.
   */
  public void checkAndActivateDiscontinuity() throws Exception {

    Representation repr = this.getRepresentation();
    AnalysisModel am = repr.getAnalysisModel();

    if (repr.getCm() instanceof UnifiedConstitutiveModel) {
      if (((UnifiedConstitutiveModel) repr.getCm()).getFilter() instanceof IsotropicConstitutiveModelFilter) {

        double dam = (Double) repr.getConstitutiveVariables(IsotropicConstitutiveModelFilter.SDAMAGE);

        if (dam != 0.0) {

          double ddamagedr = (Double) repr.getConstitutiveVariables(IsotropicConstitutiveModelFilter.TDAMAGE);

          double r = (Double) repr.getConstitutiveVariables(IsotropicConstitutiveModelFilter.KAPPA);
          IVector strain = (IVector) repr.getConstitutiveVariables().get(Degeneration.IVAR);
          IVector stress = (IVector) repr.getConstitutiveVariables().get(Degeneration.DIVAR);

          if (((DamageLawExponentialForCsda) this.getMaterial().getDamageLaw()).getDirectStrongDiscontRegime()) {

            IMatrix aux = am.getActiveDualInternalVariablesTensor(stress);
            IEigenvalueDecomposition ievd = new IEigenvalueDecomposition(aux);
            IMatrix eigenvectors = new IMatrix(ievd.getV());
            IMatrix eigenvalues = new IMatrix(ievd.getD());

            int maxEingevaluePos = 0;
            
            if ((eigenvalues.getElement(1, 1)) > (eigenvalues.getElement(0, 0)) 
                && (eigenvalues.getElement(1, 1)) > (eigenvalues.getElement(2, 2))) {
              maxEingevaluePos = 1;            
            } else if ((eigenvalues.getElement(2, 2)) > (eigenvalues.getElement(0, 0)) 
                && (eigenvalues.getElement(2, 2)) > (eigenvalues.getElement(1, 1))) {
              maxEingevaluePos = 2;
            }

            IVector firstPrincipalDir = new IVector(eigenvectors.getColumn(maxEingevaluePos));
            firstPrincipalDir.setSize(am.getDominion());
            firstPrincipalDir.scale(1.0 / firstPrincipalDir.norm());

            this.setDiscontActiveStatus(true);
            this.evaluateDiscontNormalOrientation(firstPrincipalDir, 0.0);
            this.updateBandwidthFromInelasticLaw();

          } else {    // directStrongDiscontRegime = false
            
            if (repr.getAnalysisModel().getDominion() == 2) {
            
              if (((UnifiedConstitutiveModel) repr.getCm()).getFilter() instanceof SlfiCmOliver) {
                
                IMatrix aux = am.getActiveInternalVariablesTensor(strain);
                IEigenvalueDecomposition ievd = new IEigenvalueDecomposition(aux);
                IMatrix eigenvalues = new IMatrix(ievd.getD());

                // e1 > e2: principal strains.
                int maxEingevaluePos = 0;
                double e1 = 0.0;
                double e2 = 0.0;
                if (eigenvalues.getElement(0, 0) > eigenvalues.getElement(1, 1)) {
                  e1 = eigenvalues.getElement(0, 0);
                  e2 = eigenvalues.getElement(1, 1);
                } else {
                  maxEingevaluePos = 1;
                  e1 = eigenvalues.getElement(1, 1);
                  e2 = eigenvalues.getElement(0, 0);
                }

                // e1p = <e1>, e2p = <e2>.
                double e1p = 0.0;
                if (e1 > 0.0) {
                  e1p = e1;
                }
                double e2p = 0.0;
                if (e2 > 0.0) {
                  e2p = e2;
                }

                IMatrix eigenvectors = new IMatrix(ievd.getV());

                IVector firstPrincipalDir = new IVector(eigenvectors.getColumn(maxEingevaluePos));
                firstPrincipalDir.setSize(am.getDominion());
                firstPrincipalDir.scale(1.0 / firstPrincipalDir.norm());

                double sin2Theta = -1.0 * ((e2 * (e1p - e2p)) + (e2p * (e1 - e2))) / (2.0 * (e1 - e2) * (e1p - e2p));
                double theta = 0.0;
                if (sin2Theta > 1.0) {
                  theta = 1.0;
                } else if (sin2Theta >= 0.0 && sin2Theta <= 1.0) {
                  double sinTheta = Math.sqrt(sin2Theta);
                  theta = Math.asin(sinTheta);
                  if (prevDiscontNormal.norm() > 1e-3) {
                    double alpha = Math.atan2(prevDiscontNormal.getElement(1), prevDiscontNormal.getElement(0));
                    if (alpha > 0.5 * Math.PI && alpha < Math.PI) {
                      theta = Math.PI - theta;
                    }
                    if (alpha < 0.0 && alpha > -0.5 * Math.PI) {
                      theta = -1.0 * theta;
                    }
                    if (alpha < -0.5 * Math.PI && alpha > -1.0 * Math.PI) {
                      theta = theta - Math.PI;
                    }
                  }
                }

                double ett = (e1 - e2) * Math.sin(theta) * Math.sin(theta) + e2;

                double ettp = (e1p - e2p) * Math.sin(theta) * Math.sin(theta) + e2p;

                double gamma = 0.0;
                if (am instanceof BemPlaneStress) {
                  gamma = this.getMaterial().getMaterialValues(Material.ELASTICITY);
                } else if (am instanceof BemPlaneStrain) {
                  double nu = this.getMaterial().getMaterialValues(Material.POISSON);
                  gamma = this.getMaterial().getMaterialValues(Material.ELASTICITY) / (1.0 - nu * nu);
                }

                double h = 1.0 - dam - (r * ddamagedr);

                double hcrit = (1.0 - dam) * (1.0 - (r * r / (r * r - gamma * ett * ettp)));

                if (hcrit >= h) {
                  // Bifurcation condition achieved.
                  ((DamageLawExponentialForCsda) this.getMaterial().getDamageLaw()).setBifurcation(hcrit, r);
                  this.setDiscontActiveStatus(true);
                  this.evaluateDiscontNormalOrientation(firstPrincipalDir, theta);
                  this.updateBandwidthFromInelasticLaw();
                }

              }  // end if: constitutiveModel instanceof SlfiCmOliver

              if (((UnifiedConstitutiveModel) repr.getCm()).getFilter() instanceof SlfiCmSimoJu) {

                IMatrix aux = am.getActiveInternalVariablesTensor(strain);
                IEigenvalueDecomposition ievd = new IEigenvalueDecomposition(aux);
                IMatrix eigenvectors = new IMatrix(ievd.getV());
                IMatrix eigenvalues = new IMatrix(ievd.getD());

                int maxEingevaluePos = 0;
                double e1 = 0.0;
                double e2 = 0.0;
                if (eigenvalues.getElement(0, 0) > eigenvalues.getElement(1, 1)) {
                  e1 = eigenvalues.getElement(0, 0);
                  e2 = eigenvalues.getElement(1, 1);
                } else {
                  maxEingevaluePos = 1;
                  e1 = eigenvalues.getElement(1, 1);
                  e2 = eigenvalues.getElement(0, 0);
                }

                IVector firstPrincipalDir = new IVector(eigenvectors.getColumn(maxEingevaluePos));
                firstPrincipalDir.setSize(am.getDominion());
                firstPrincipalDir.scale(1.0 / firstPrincipalDir.norm());

                double sin2Theta = -1.0 * e2 / (e1 - e2);
                double theta = 0.0;
                if (sin2Theta > 1.0) {
                  theta = 1.0;
                } else if (sin2Theta >= 0.0 && sin2Theta <= 1.0) {
                  double sinTheta = Math.sqrt(sin2Theta);
                  theta = Math.asin(sinTheta);
                  if (prevDiscontNormal.norm() > 1e-3) {
                    double alpha = Math.atan2(prevDiscontNormal.getElement(1), prevDiscontNormal.getElement(0));
                    if (alpha > 0.5 * Math.PI && alpha < Math.PI) {
                      theta = Math.PI - theta;
                    }
                    if (alpha < 0.0 && alpha > -0.5 * Math.PI) {
                      theta = -1.0 * theta;
                    }
                    if (alpha < -0.5 * Math.PI && alpha > -1.0 * Math.PI) {
                      theta = theta - Math.PI;
                    }
                  }
                }

                double ett = (e1 - e2) * Math.sin(theta) * Math.sin(theta) + e2;

                double gamma = 0.0;
                if (am instanceof BemPlaneStress) {
                  gamma = this.getMaterial().getMaterialValues(Material.ELASTICITY);
                } else if (am instanceof BemPlaneStrain) {
                  double nu = this.getMaterial().getMaterialValues(Material.POISSON);
                  gamma = this.getMaterial().getMaterialValues(Material.ELASTICITY) / (1.0 - nu * nu);
                }

                double h = 1.0 - dam - (r * ddamagedr);

                double hcrit = (1.0 - dam) * (1.0 - (r * r / (r * r - gamma * ett * ett)));

                if (hcrit >= h) {
                  // Bifurcation condition achieved.
                  ((DamageLawExponentialForCsda) this.getMaterial().getDamageLaw()).setBifurcation(hcrit, r);
                  this.setDiscontActiveStatus(true);
                  this.evaluateDiscontNormalOrientation(firstPrincipalDir, theta);
                  this.updateBandwidthFromInelasticLaw();
                }

              }  // end if: constitutiveModel instanceof SlfiCmSimoJu

            } else if (repr.getAnalysisModel().getDominion() == 3) {
                  
              Tensor tangentOperator = repr.getCm().mountCtTensor(am, this.getMaterial(), repr.getConstitutiveVariables());
              CartesianParametrization cp = new CartesianParametrization();
              boolean incipientWeakDiscontinuity = false;
              incipientWeakDiscontinuity = cp.checkStrainLocalization(tangentOperator);
              if (incipientWeakDiscontinuity) {                          // bifurcation achieved
//                System.in.read();
                System.out.print("   >>>> Bifurcation achieved   ");
                ((DamageLawExponentialForCsda) this.getMaterial().getDamageLaw()).setBifurcation(r);
//                ((DamageLawExponentialForCsda) this.getMaterial().getDamageLaw()).setBifurcation2(r, this);
                this.setDiscontActiveStatus(true);
                this.setDiscontinuityNormalVector(cp.getSurfaceDirection());
//                IVector vector1 = new IVector(3);
//                vector1.setElement(0, 1.0);
//                vector1.setElement(1, 0.0);
//                vector1.setElement(2, 0.0);
//                this.setDiscontinuityNormalVector(vector1);

              } else {
//                System.out.print(".");
              }
                  
            }   // end if-else: analysisModel dominion (2-dimensional or 3-dimensional)
            
          }  // end if-else:  DirectStrongDiscontRegime (true or false)

        }  // end if:  dam != 0.0

      }  // enf if: Filter() instanceof IsotropicConstitutiveModelFilter
    }  // end if:  Cm() instanceof UnifiedConstitutiveModel

  }

  /**
   * A method to evaluate the normal vector to the discontinuity surface.
   * @param firstPrincipalStrainDir An IVector with the first principal strain direction at the bifurcation time.
   * @param theta A double with the angle (in rad) between the first principal strain direction and the normal vector
   */
  public void evaluateDiscontNormalOrientation(IVector firstPrincipalStrainDir, double theta) {

    Representation repr = this.getRepresentation();
    AnalysisModel am = repr.getAnalysisModel();
    IVector normal = new IVector(am.getDominion());
    
    double n1 = (firstPrincipalStrainDir.getElement(0) * Math.cos(theta)) - (firstPrincipalStrainDir.getElement(1) * Math.sin(theta));
    double n2 = (firstPrincipalStrainDir.getElement(1) * Math.cos(theta)) + (firstPrincipalStrainDir.getElement(0) * Math.sin(theta));
    normal.setElement(0, n1);
    normal.setElement(1, n2);
    
    if (firstPrincipalStrainDir.getSize() == 3) {
      double n3 = firstPrincipalStrainDir.getElement(2);    //@****** revise for 3D analysis, if DirectStrongDiscontRegime = false.  
      normal.setElement(2, n3);       //@ ***** included to contemplate 3D analysis
    }

    normal.scale(1.0 / normal.norm());

    this.setDiscontinuityNormalVector(normal);

  }

  // --------------------------------------------------------------------

  /**
   * A method to update the bandwidth from the inelastic law.
   */
  public void updateBandwidthFromInelasticLaw() {

    Material mat = this.getMaterial();

    if (mat instanceof SimoJuMaterial && mat.getDamageLaw() instanceof DamageLawExponentialForCsda) {

      this.setDiscontinuityBandwidth(((DamageLawExponentialForCsda) mat.getDamageLaw()).getH());

    }

  }
  
}





//// ********************************************************************************************
//// linha 565            
//// Temporário, apenas para o modelo de viga simples. Fixa direção da normal à descontinuidade. 
//// Para retornar, apagar a sequencia abaixo
//double[] vector1 = {-1.0 , 0.0 , 0.0};
////double[] vector1 = {-0.5 , 0.8660254037844 , 0.0};
////double[] vector1 = {firstPrincipalDir.getElement(0) , firstPrincipalDir.getElement(1) , 0.0}; //--Z fixed
//firstPrincipalDir.set(vector1);
//this.evaluateDiscontNormalOrientation(firstPrincipalDir, 0.0);
//System.out.print("  Imposed orientation");
//// ********************************************************************************************   

