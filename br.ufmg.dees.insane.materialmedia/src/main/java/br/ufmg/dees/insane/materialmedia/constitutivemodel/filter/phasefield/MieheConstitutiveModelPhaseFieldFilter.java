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

package br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.phasefield;

import java.io.Serializable;
import java.util.HashMap;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.PhaseFieldStaggeredAnalysisModel;
import br.ufmg.dees.insane.analysismodel.PlaneStressPhaseFieldStaggeredSolver;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.AnalysisModelNotValid;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.MaterialNotValid;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.EnergeticDegradationFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.GeometricCrackFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldGeneralMaterial;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

/**
 * This class represents the phase field model proposed by Miehe2010 (DOI: 10.1002/nme.2861) implemented as a filter.
 * @author Livia Ramos
 * @since 17/01/2021
 */
public class MieheConstitutiveModelPhaseFieldFilter extends PhaseFieldConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  /** Constructs this Constitutive Model. */
  public MieheConstitutiveModelPhaseFieldFilter() {
  }
  
  public String getLabel() {
	    return this.getClass().getSimpleName();
	  }

  /**
   * init.
   * @param previous The previous constitutives variables.
   * @param cv The constitutives variables.
   * @param am The analysis model.
   * @param mat The material model.
   */
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    previous.put(MieheConstitutiveModelPhaseFieldFilter.STRAINS, new IVector(3));
    previous.put(MieheConstitutiveModelPhaseFieldFilter.PHI, 0.0);
    previous.put(MieheConstitutiveModelPhaseFieldFilter.COUPLED_INTEGRITY, 1.0);
    previous.put(MieheConstitutiveModelPhaseFieldFilter.PHI_X, 0.0);
    previous.put(MieheConstitutiveModelPhaseFieldFilter.PHI_Y, 0.0);
    previous.put(MieheConstitutiveModelPhaseFieldFilter.Y, 0.0);
    previous.put(MieheConstitutiveModelPhaseFieldFilter.Y_MAX, 0.0);
    //previous.put(MieheConstitutiveModelPhaseFieldFilter.PSI_0, 0.0);
    previous.put(MieheConstitutiveModelPhaseFieldFilter.PSI0_POSITIVE, 0.0);
    previous.put(MieheConstitutiveModelPhaseFieldFilter.PSI0_NEGATIVE, 0.0);
    previous.put(MieheConstitutiveModelPhaseFieldFilter.P_NEGATIVE, new Tensor(4));
    Tensor symmetric = new Tensor(4);
    symmetric = symmetric.symmetricIdentity();
    previous.put(MieheConstitutiveModelPhaseFieldFilter.P_POSITIVE, symmetric);
    previous.put(MieheConstitutiveModelPhaseFieldFilter.TR_STRAINS, 0.0);
    previous.put(MieheConstitutiveModelPhaseFieldFilter.ACTIVE_TR_STRAINS, 0.0);
    
    cv.put(MieheConstitutiveModelPhaseFieldFilter.STRAINS, new IVector(3));
    cv.put(MieheConstitutiveModelPhaseFieldFilter.PHI, 0.0);
    cv.put(MieheConstitutiveModelPhaseFieldFilter.COUPLED_INTEGRITY, 1.0);
    cv.put(MieheConstitutiveModelPhaseFieldFilter.PHI_X, 0.0);
    cv.put(MieheConstitutiveModelPhaseFieldFilter.PHI_Y, 0.0);
    cv.put(MieheConstitutiveModelPhaseFieldFilter.Y, 0.0);
    cv.put(MieheConstitutiveModelPhaseFieldFilter.Y_MAX, 0.0);
    //cv.put(MieheConstitutiveModelPhaseFieldFilter.PSI_0, 0.0);
    cv.put(MieheConstitutiveModelPhaseFieldFilter.PSI0_POSITIVE, 0.0);
    cv.put(MieheConstitutiveModelPhaseFieldFilter.PSI0_NEGATIVE, 0.0);
    cv.put(MieheConstitutiveModelPhaseFieldFilter.P_NEGATIVE, new Tensor(4));
    cv.put(MieheConstitutiveModelPhaseFieldFilter.P_POSITIVE, symmetric);
    cv.put(MieheConstitutiveModelPhaseFieldFilter.TR_STRAINS, 0.0);
    cv.put(MieheConstitutiveModelPhaseFieldFilter.ACTIVE_TR_STRAINS, 0.0);
  }

  /**
   * update.
   * @param previous The previous constitutives variables.
   * @param cv The constitutives variables.
   */
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(MieheConstitutiveModelPhaseFieldFilter.STRAINS, cv.get(MieheConstitutiveModelPhaseFieldFilter.STRAINS));
    previous.put(MieheConstitutiveModelPhaseFieldFilter.Y_MAX, cv.get(MieheConstitutiveModelPhaseFieldFilter.Y_MAX));
    previous.put(MieheConstitutiveModelPhaseFieldFilter.PHI, cv.get(MieheConstitutiveModelPhaseFieldFilter.PHI));
    previous.put(MieheConstitutiveModelPhaseFieldFilter.COUPLED_INTEGRITY, cv.get(MieheConstitutiveModelPhaseFieldFilter.COUPLED_INTEGRITY));
    previous.put(MieheConstitutiveModelPhaseFieldFilter.PHI_X, cv.get(MieheConstitutiveModelPhaseFieldFilter.PHI_X));
    previous.put(MieheConstitutiveModelPhaseFieldFilter.PHI_Y, cv.get(MieheConstitutiveModelPhaseFieldFilter.PHI_Y));
    previous.put(MieheConstitutiveModelPhaseFieldFilter.PSI_0, cv.get(MieheConstitutiveModelPhaseFieldFilter.PSI_0));
    previous.put(MieheConstitutiveModelPhaseFieldFilter.Y, cv.get(MieheConstitutiveModelPhaseFieldFilter.Y));
  }
  
  /**
   * The phase-field constitutive tangent matrix for staggered solver, used in phase-field.
   * @param am AnalysisModel.
   * @param mat PhaseFieldGeneralMaterial.
   * @param cv A hashmap with constitutive model values.
   * @return Tangent phase-field constitutive matrix.
   * @throws Exception
   */
  public IMatrix mountPfCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
	    IMatrix c = new IMatrix(3,3);
	    EnergeticDegradationFunction g = ((PhaseFieldGeneralMaterial) mat).getG();
	    GeometricCrackFunction alpha = ((PhaseFieldGeneralMaterial) mat).getAlpha();
	    double phi = (Double) cv.get(MieheConstitutiveModelPhaseFieldFilter.PHI);
	    double ymax = (Double) cv.get(MieheConstitutiveModelPhaseFieldFilter.Y_MAX);
	    double gc = mat.getMaterialValues(PhaseFieldGeneralMaterial.FRACTURE_ENERGY);
	    double l0 = mat.getMaterialValues(PhaseFieldGeneralMaterial.LENGTH_SCALE);
	    c.setElement(0, 0, g.getSecondDerivative(phi) * ymax + alpha.getSecondDerivative(phi) * gc / (alpha.getC0() * l0));
	    c.setElement(1, 1, 2 * l0 * gc /alpha.getC0());
	    c.setElement(2, 2, 2 * l0 * gc /alpha.getC0());
	    return c;
  }
  
  /**
   * The phase-field constitutive secant matrix for staggered solver, used in phase-field.
   * @param am AnalysisModel.
   * @param mat PhaseFieldGeneralMaterial.
   * @param cv A hashmap with constitutive model values.
   * @return Secant phase-field constitutive matrix.
   * @throws Exception
   */
  public IMatrix mountPfCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
	    IMatrix c = new IMatrix(3,3);
	    double phi = (Double) cv.get(MieheConstitutiveModelPhaseFieldFilter.PHI);
	    double ymax = (Double) cv.get(MieheConstitutiveModelPhaseFieldFilter.Y_MAX); 
	    double c0 = ((PhaseFieldGeneralMaterial) mat).getAlpha().getC0();
	    double l0 = mat.getMaterialValues(PhaseFieldGeneralMaterial.LENGTH_SCALE);
	    double gc = mat.getMaterialValues(PhaseFieldGeneralMaterial.FRACTURE_ENERGY);
	    GeometricCrackFunction alpha = ((PhaseFieldGeneralMaterial) mat).getAlpha();
	    EnergeticDegradationFunction g = ((PhaseFieldGeneralMaterial) mat).getG();
	    c.setElement(0, 0, g.getFirstDerivative(phi) * ymax + alpha.getFirstDerivative(phi) * gc / (alpha.getC0() * l0));
	    c.setElement(1, 1, 2 * l0 * gc / c0);
	    c.setElement(2, 2, 2 * l0 * gc / c0);
	    return c;
  }
  
  /**
   * Updates the dual internal variables for phase-field.
   * 
   * @param e A vector representing the material point internal variable.
   * @param am The analysis model of the constitutiveModel owner.
   * @param mat The material of the constitutiveModel owner.
   * @param cv A HashMap with constitutive variables of the constitutiveModel
   *          owner.
   * @param previous A HashMap with constitutive variables that must be stored.
   * @throws Exception
   */
  public void updatePfDualInternalVariable(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    double phi = e.getElement(0);
    double phix = e.getElement(1);
    double phiy = e.getElement(2);
    cv.put(MieheConstitutiveModelPhaseFieldFilter.PHI, phi);
    cv.put(MieheConstitutiveModelPhaseFieldFilter.PHI_X, phix);
    cv.put(MieheConstitutiveModelPhaseFieldFilter.PHI_Y, phiy);
  }
  
  
  //It is necessary to change the historical variable?
  public void historicalPfVariable(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
	    //Setting the deformation in map
	    cv.put(MieheConstitutiveModelPhaseFieldFilter.STRAINS, e);
	    
	    //Calculating the strain tensor
	    Tensor c = this.mountTensorCt(am, mat, cv);
	    IMatrix compDefMatrix = ((PhaseFieldStaggeredAnalysisModel) am).getInternalVariablesTensor(e, c);
	    Tensor compDef = new Tensor(2);
	    compDef.setTensor(compDefMatrix);
	    double tr = compDef.trace();
	    cv.put(MieheConstitutiveModelPhaseFieldFilter.TR_STRAINS, tr);
	    double actTr = e.getElement(0) + e.getElement(1);
	    cv.put(MieheConstitutiveModelPhaseFieldFilter.ACTIVE_TR_STRAINS, actTr);
	    
	    //Getting P positive and negative tensors
	    Tensor pPos = (Tensor) cv.get(MieheConstitutiveModelPhaseFieldFilter.P_POSITIVE);
	    Tensor pNeg = (Tensor) cv.get(MieheConstitutiveModelPhaseFieldFilter.P_NEGATIVE);
	    
	    //Calculating positive and negative deformations
	    Tensor defPos = pPos.ijkldotkl(compDef);
	    defPos.setValue(3, 3, 0);
	    Tensor defNeg = pNeg.ijkldotkl(compDef);
	    defNeg.setValue(3, 3, 0);
	    
	    //Calculating the strain energies
	    double elasticity = (Double) mat.getMaterialValues(Material.ELASTICITY);
	    double v = (Double) mat.getMaterialValues(Material.POISSON);
	    double lambda = elasticity * v / ((1 + v) * (1 - 2 * v));
	    double mi = (Double) mat.getShearModulus();
	    double psi0Pos = defPos.ijdotij(defPos).getValue() * mi;
	    psi0Pos += 0.5 * lambda * this.positiveRampFunction(tr) * actTr;
	    cv.put(MieheConstitutiveModelPhaseFieldFilter.PSI0_POSITIVE, psi0Pos);
	    
	    double psi0Neg = defNeg.ijdotij(defNeg).getValue() * mi;
	    psi0Neg += 0.5 * lambda * -1 * this.negativeRampFunction(tr) * actTr;
	    cv.put(MieheConstitutiveModelPhaseFieldFilter.PSI0_NEGATIVE, psi0Neg);
	    
	    //Updating P positive and negative
	    if ((psi0Pos + psi0Neg) > 0) {
	    pPos = this.getPPos(compDefMatrix);
	    pNeg = this.getPNeg(compDefMatrix);
	    cv.put(MieheConstitutiveModelPhaseFieldFilter.P_POSITIVE, pPos);
	    cv.put(MieheConstitutiveModelPhaseFieldFilter.P_NEGATIVE, pNeg);
	    }
	    
	    //Updating effective crack driving force
	    double ycur = psi0Pos;
	    double ymax = (Double) previous.get(MieheConstitutiveModelPhaseFieldFilter.Y_MAX);
	    if (ycur > ymax) {
	      ymax = ycur;
	      cv.put(MieheConstitutiveModelPhaseFieldFilter.Y_MAX, ymax);
	    }
	    
	    //For a historical based solver
	    cv.put(MieheConstitutiveModelPhaseFieldFilter.Y, ymax);
  }

  /**
   * This method mounts fourth-order constitutive tangent tensor.
   * @param am Analysis Model.
   * @param mat Material.
   * @param cv A hashmap with constitutive model values.
   * @return The fourth-order constitutive tensor.
   * @throws Exception
   */
  private Tensor mountTensorCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    this.check(am, mat);
    double elasticity = (Double) mat.getMaterialValues(Material.ELASTICITY);
    double v = (Double) mat.getMaterialValues(Material.POISSON);
    double lambda = elasticity * v / ((1 + v) * (1 - 2 * v));
    double mi = (Double) mat.getShearModulus();
    EnergeticDegradationFunction g = ((PhaseFieldGeneralMaterial) mat).getG();
    Tensor pPos = (Tensor) cv.get(MieheConstitutiveModelPhaseFieldFilter.P_POSITIVE);
    Tensor pNeg = (Tensor) cv.get(MieheConstitutiveModelPhaseFieldFilter.P_NEGATIVE);
    double phi = (Double) cv.get(MieheConstitutiveModelPhaseFieldFilter.PHI);
    double tr = (Double) cv.get(MieheConstitutiveModelPhaseFieldFilter.TR_STRAINS);
    Tensor c = new Tensor(4);
    c = this.identityProductKronecker();
    c.scale(lambda * this.heaviside(tr));
    c.add(pPos.scale2(2 * mi));
    c.scale(g.getFunctionValue(phi));
    c.add(pNeg.scale2(2 * mi));
    c.add(this.identityProductKronecker().scale2(lambda * this.heaviside(-1 * tr)));
    
    return c;
  }
  
  /**
   * Mounts the fourth-order tensor resulting from the Kronecker product between two identity matrices.
   * @return The fourth-order tensor.
   */
  private Tensor identityProductKronecker() {
    IMatrix k = new IMatrix(3,3);
    k.setIdentity();
    Tensor i = new Tensor(2);
    i.setTensor(k);
    Tensor tensor = new Tensor(4);
    tensor = i.ijveckl(i);
    return tensor;
  }
  
  /**
   * Mounts the positive fourth order tensor P+ from the deformation matrix.
   * @param def Deformation matrix.
   * @return Fourth-order P+ tensor.
   */
  public Tensor getPPos(IMatrix def) {
    IEigenvalueDecomposition r3 = new IEigenvalueDecomposition(def);
    IMatrix values = r3.getD();
    IMatrix vectors = r3.getV();
    Tensor p = new Tensor(4);
    for (int n = 0; n < 3; n++) {
      IVector autovector = vectors.getColumn(n);
      double autovalue = values.getElement(n, n);
      for (int i = 0; i < 3; i++) {
        for (int j = 0; j < 3; j++) {
          for (int k = 0; k < 3; k++) {
            for (int l = 0; l < 3; l++) {
              double value = p.getValue(i + 1, j + 1, k + 1, l + 1) + this.heaviside(autovalue) * autovector.getElement(i) * autovector.getElement(j) * autovector.getElement(k) * autovector.getElement(l);
              p.setValue(i + 1, j + 1, k + 1, l + 1, value);
            }
          }
        }
      }
    }
    return p;
  }

  
  /**
   * Mounts the negative fourth order tensor P- from the deformation matrix.
   * @param def Deformation matrix.
   * @return Fourth-order P- tensor.
   */
  public Tensor getPNeg(IMatrix def) {
    Tensor pPos = this.getPPos(def);
    Tensor pNeg = new Tensor(4);
    pNeg = pNeg.symmetricIdentity();
    pNeg.sub2(pPos);
    return pNeg;
  }
  
  /**
   * Negative ramp function.
   * @param x Double.
   * @return  f(x) = (|x| - x)/2
   */
  private double negativeRampFunction (double x) {
    double value = Math.abs(x) - x;
    return value / 2;
  }
  
  /**
   * Positive ramp function.
   * @param x Double.
   * @return  f(x) = (|x| + x)/2
   */
  private double positiveRampFunction (double x) {
    double value = Math.abs(x) + x;
    return value / 2;
  }

  /**
   * The Heaviside function.
   * @param x Double.
   * @return 0, if x < 0; 0.5, if x = 0; 1.0, if x >0.
   */
  private double heaviside(double x) {
    if (x < 0) {
      return 0;
    } else if (x == 0) {
      return 0.5;
    } else {
      return 1.0;
    }
  }
  
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof PlaneStressPhaseFieldStaggeredSolver) {
      return true;
    }
    return true;
  }
  
  public void check(Material mat) throws MaterialNotValid {
    if (!(mat instanceof PhaseFieldGeneralMaterial)) {
      throw new MaterialNotValid(this.getLabel() + " and " + mat.getClass());
    }
  }

  public void check(AnalysisModel am) throws AnalysisModelNotValid {
    if (!(this.isCombinable(am))) {
      throw new AnalysisModelNotValid(this.getLabel() + " and " + am.getLabel());
    }
  }
  
  /**
   * Checks the AnalysisModel and Material of the constitutiveModel owner, and
   * throws the exception, if necessary.
   * 
   * @param am The AnalysisModel to check.
   * @param mat The Material to check.
   * @throws Exception An Exception can be thrown
   */
  public void check(AnalysisModel am, Material mat) throws Exception {
    try {
      this.check(am);
      this.check(mat);
    } catch (AnalysisModelNotValid e) {
      e.printStackTrace();
      // System.exit(0);
      throw new Exception("Error AnalysisModelNotValid: " + e.getLocalizedMessage());
    } catch (MaterialNotValid e) {
      e.printStackTrace();
      // System.exit(0);
      throw new Exception("Error AnalysisModelNotValid: " + e.getLocalizedMessage());
    }
  }

}