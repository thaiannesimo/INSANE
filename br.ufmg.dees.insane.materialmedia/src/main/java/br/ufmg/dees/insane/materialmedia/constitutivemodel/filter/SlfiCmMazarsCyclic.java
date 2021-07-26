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

package br.ufmg.dees.insane.materialmedia.constitutivemodel.filter;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.MazarsDamageCyclic;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a isotropic Mazars/Lemaitre constitutive model. '
 * @author Samuel Silva Penna
 * @since 12/05/2010
 */
public class SlfiCmMazarsCyclic extends SlfiCmMazars implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String STRAIN_RELOAD = "STRAIN_RELOAD";
  
  public static final String LOADING_FUNCTION_POINT = "LOADING_FUNCTION_POINT";
  
  private double tol = 0.000000001;

  /** Constructs this Constitutive Model. */
  public SlfiCmMazarsCyclic() {

  }
  
  @Override
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    Tensor strainTensor = new Tensor(2);
    //IMatrix acv = am.getInternalVariablesTensor(e, mat.getPs()); Pq é diferente do simplificado?
    IMatrix acv = am.getActiveInternalVariablesTensor(e); //tentativa
    strainTensor.setTensor(acv);
    cv.put(SlfiCmMazars.STRAIN_TENSOR, strainTensor);

    Tensor strainEigenvalues = new Tensor(2);
    IEigenvalueDecomposition r3 = new IEigenvalueDecomposition(acv);
    IMatrix values = r3.getD();
    strainEigenvalues.setTensor(values);
    cv.put(SlfiCmMazars.STRAIN_EIGENVALUES, strainEigenvalues);

    IMatrix eigenvectors = new IMatrix(3, 3);
    eigenvectors = new IMatrix(r3.getV());
    eigenvectors.transpose();
    cv.put(SlfiCmMazars.STRAIN_EIGENVECTORS, eigenvectors);

    double eqvs = this.getEquivalentStrain(strainEigenvalues);
    cv.put(SlfiCmMazars.EQUIVALENT_STRAIN, eqvs);

    Tensor elasticTensor = this.getElasticTensor(am, mat, cv);
    Tensor stress = elasticTensor.ijkldotkl(strainTensor);
    cv.put(SlfiCmMazars.STRESS_TENSOR_TRIAL, stress);

    Tensor principalStress = new Tensor(2);
    principalStress = elasticTensor.ijkldotkl(strainEigenvalues);
    cv.put(SlfiCmMazars.STRESS_EIGENVALUES, principalStress);

       // Computing the historical variable.
    double preMaxStrain = (Double) previous.get(SlfiCmMazars.KAPPA);
    if (preMaxStrain <= eqvs) {
      cv.put(SlfiCmMazars.KAPPA, eqvs);
    } else {
      cv.put(SlfiCmMazars.KAPPA, preMaxStrain);
    }
    this.unLoadLaw(e, am, mat, cv, previous);
    Tensor stressTensor = computeStress(am, mat, cv);
    cv.put(UnifiedConstitutiveModelFilter.STRESS_TENSOR, stressTensor);
    
    /*Tensor strainTensor = new Tensor(2);
    strainTensor.setTensor(am.getActiveInternalVariablesTensor(e));
    cv.put(SlfiCmMazars.STRAIN_TENSOR, strainTensor);

    Tensor strainEigenvalues = new Tensor(2);
    IEigenvalueDecomposition r3 = new IEigenvalueDecomposition(am.getActiveInternalVariablesTensor(e));
    IMatrix values = r3.getD();
    strainEigenvalues.setTensor(values);
    cv.put(SlfiCmMazars.STRAIN_EIGENVALUES, strainEigenvalues);

    double eqvs = this.getEquivalentStrain(strainEigenvalues);
    cv.put(SlfiCmMazars.EQUIVALENT_STRAIN, eqvs);

    // Persist the hardening softening potential
    Tensor aux = this.getHardeningSofteningPotential(am, mat, cv);
    double hspot = aux.getValue();
    cv.put(SlfiCmMazars.HARDENING_SOFTENING_POTENTIAL, hspot);
    
    // Computing the historical variable.
    double preMaxStrain = (Double) previous.get(SlfiCmMazars.KAPPA);
    if (preMaxStrain <= eqvs) {
      cv.put(SlfiCmMazars.KAPPA, eqvs);
    } else {
      cv.put(SlfiCmMazars.KAPPA, preMaxStrain);
    }
    this.unLoadLaw(e, am, mat, cv, previous);
    Tensor stressTensor = computeStress(am, mat, cv);
    cv.put(UnifiedConstitutiveModelFilter.STRESS_TENSOR, stressTensor);*/
  }

  public void updateAlphas(HashMap<Object, Object> cv, AnalysisModel am,  Material mat) {
    Tensor principalStress = (Tensor) cv.get(SlfiCmMazars.STRESS_EIGENVALUES);
    Tensor positiveStress = getDecomposedStress(principalStress, 1);
    Tensor negativeStress = getDecomposedStress(principalStress, -1);

    Tensor compliance = new Tensor(am.getComplianceTensor(mat.getPs()));
    Tensor tStrains = compliance.ijkldotkl(positiveStress);
    Tensor cStrains = compliance.ijkldotkl(negativeStress);

    double alphaT = this.getAlphaTension(tStrains, cStrains, cv);
    double dAlphaT = this.getAlphaTensioTangent(tStrains, cStrains, cv);
    if (alphaT > 1.0) {
      alphaT = 1.0;
      dAlphaT = 0.0;
    } else if (alphaT < 0) {
      alphaT = 0.0;
      dAlphaT = 0.0;
    }

    double alphaC = 1.0 - alphaT;
    double dAlphaC = -dAlphaT;

    cv.put(SlfiCmMazars.ALPHA_T, alphaT);
    cv.put(SlfiCmMazars.ALPHA_C, alphaC);
    cv.put(SlfiCmMazars.D_ALPHA_T, dAlphaT);
    cv.put(SlfiCmMazars.D_ALPHA_C, dAlphaC);    
  }
  
  /**
   * The method computes the unload law.
   * @param e strain eigenvalues.
   * @param am analysis model.
   * @param mat material.
   * @param cv constitutive variables.
   * @param previous constitutive variables.
   */
  protected void unLoadLaw(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    double curEqvStrain = (Double) cv.get(SlfiCmMazars.EQUIVALENT_STRAIN);
    // NEW
    double prevEqvStrain = (Double) previous.get(SlfiCmMazars.EQUIVALENT_STRAIN);
    //
    double e0 = mat.getMaterialValues(MazarsDamageCyclic.E0);
    double curSDamage = (Double) cv.get(SlfiCmMazars.SDAMAGE);
    double curTDamage = (Double) cv.get(SlfiCmMazars.TDAMAGE);
    // double prevSDamage = (Double) previous.get(SlfiCmMazars.SDAMAGE);
    IVector prevConsVar = (IVector) cv.get(Degeneration.CONSTITUTIVE_VARIABLES);
    double prevSDamage = prevConsVar.getElement(1);

    double dSt = 0.0;
    double dSc = 0.0;
    double dTt = 0.0;
    double dTc = 0.0;
    double alphaTs = (Double) cv.get(SlfiCmMazars.ALPHA_T);
    double alphaCs = (Double) cv.get(SlfiCmMazars.ALPHA_C);
    //System.out.println("AlphaT = " + alphaTs + " and AlphaC = " + alphaCs);
    ((MazarsDamageCyclic) mat).setMaterialValues(MazarsDamageCyclic.ALPHA_TS, alphaTs);
    ((MazarsDamageCyclic) mat).setMaterialValues(MazarsDamageCyclic.ALPHA_CS, alphaCs);

    double aT = mat.getMaterialValues(MazarsDamageCyclic.ALPHA_T);
    double aC = mat.getMaterialValues(MazarsDamageCyclic.ALPHA_C);
    double bT = mat.getMaterialValues(MazarsDamageCyclic.BETHA_T);
    double bC = mat.getMaterialValues(MazarsDamageCyclic.BETHA_C);
    double koT = mat.getMaterialValues(MazarsDamageCyclic.KAPPA_0);
    double koC = koT;

    double k0 = ((MazarsDamageCyclic) mat).getMaterialValues(MazarsDamageCyclic.KAPPA_0);
    double kcur = (Double) cv.get(SlfiCmMazars.KAPPA);
    double kprev = (Double) previous.get(SlfiCmMazars.KAPPA);

    double f = curEqvStrain - kcur;
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(SlfiCmMazars.LOADING_FUNCTION));
    // NEW
    cv.put(SlfiCmMazarsCyclic.LOADING_FUNCTION_POINT, fp);
    //
    double[] consVar = new double[3];
    consVar[1] = prevSDamage;

    if ((f < 0.0 || Math.abs(f) < tol) && Math.abs(kp) < tol && (fp > 0.0 || Math.abs(fp) < tol) && Math.abs(kcur - k0) < tol) {
      // Elastic behavior
      curSDamage = 0.0;
      curTDamage = 0.0;
      //((MazarsDamageCyclic) mat).setEps0(curEqvStrain);
      //((MazarsDamageCyclic) mat).setSigma0(curEqvStrain * e0);
      this.updateAlphas(cv, am, mat);
      System.out.println("Elastic");
    } else if (Math.abs(f) < tol && (kp > 0.0 || Math.abs(kp) < tol) && Math.abs(fp) < tol || Math.abs(f) < tol && (kp > 0.0 || Math.abs(kp) < tol) && fp > 0.0) {
      // Loading with damage
      System.out.println("Loading with damage");
      dSt = ((MazarsDamageCyclic) mat).getDamageS(curEqvStrain, aT, bT, koT);
      dSc = ((MazarsDamageCyclic) mat).getDamageS(curEqvStrain, aC, bC, koC);
      dTt = ((MazarsDamageCyclic) mat).getDamageT(curEqvStrain, aT, bT, koT);
      dTc = ((MazarsDamageCyclic) mat).getDamageT(curEqvStrain, aC, bC, koC);
      curSDamage = alphaTs * dSt + alphaCs * dSc;
      curTDamage = alphaTs * dTt + alphaCs * dTc; // (ver Alvares,1993 pag.52-diss. mestrado USP Sao Carlos)
      if (curSDamage > prevSDamage) {
        consVar[1] = curSDamage;
      }
      this.updateAlphas(cv, am, mat);
    } else if ((f < 0.0 || Math.abs(f) < tol) && Math.abs(kp) < tol && fp < 0.0) {
      // Unloading
      if (kcur > k0) {
        // Unloading with damage
        System.out.println("Unload - damage");
        if(curEqvStrain == 0.0) {
        	System.out.println("Equivalent strain = 0.0");
        }
        curSDamage = ((MazarsDamageCyclic) mat).getAuxDamageUnload(curEqvStrain, kcur);
        curTDamage = ((MazarsDamageCyclic) mat).getAuxInelasticModulusUnload(curEqvStrain, kcur);        
        cv.put(SlfiCmMazarsCyclic.STRAIN_RELOAD, curEqvStrain);
      } else {
        // Unloading elastic
        System.out.println("Unload - elastic");
        curSDamage = prevSDamage;
        curTDamage = prevSDamage;
      }
    } else if ((f < 0.0 || Math.abs(f) < tol) && Math.abs(kp) < tol && fp > 0.0 && Math.abs(kcur - k0) > tol && Math.abs(prevEqvStrain) < Math.abs(curEqvStrain)) {
      // Reloading
      System.out.println("Reload");
      // NEW
      double reloadPrevEqvStrain = (Double) previous.get(SlfiCmMazarsCyclic.STRAIN_RELOAD);
      if (reloadPrevEqvStrain == 0.0) {
        curSDamage = ((MazarsDamageCyclic) mat).getAuxDamageUnload(curEqvStrain, kcur);
        curTDamage = ((MazarsDamageCyclic) mat).getAuxInelasticModulusUnload(curEqvStrain, kcur);
        
        cv.put(SlfiCmMazarsCyclic.STRAIN_RELOAD, curEqvStrain);
      } else {
        // HashMap<String, Double> inelasticLawValues = mat.getDamageLaw().getInelasticLawValues();
        //cv.put(SlfiCmMazarsCyclic.STRAIN_RELOAD, reloadPrevEqvStrain);
        ((MazarsDamageCyclic) mat).setMaterialValues(MazarsDamageCyclic.STRAIN_RELOAD, reloadPrevEqvStrain);
        curSDamage = ((MazarsDamageCyclic) mat).getAuxDamageReload(curEqvStrain, kcur);
        curTDamage = ((MazarsDamageCyclic) mat).getAuxInelasticModulusReload(curEqvStrain, kcur);
      }
    } else {
      System.out.println("Other");
      dSt = ((MazarsDamageCyclic) mat).getDamageS(curEqvStrain, aT, bT, koT);
      dSc = ((MazarsDamageCyclic) mat).getDamageS(curEqvStrain, aC, bC, koC);
      dTt = ((MazarsDamageCyclic) mat).getDamageT(curEqvStrain, aT, bT, koT);
      dTc = ((MazarsDamageCyclic) mat).getDamageT(curEqvStrain, aC, bC, koC);
      curSDamage = alphaTs * dSt + alphaCs * dSc;
      curTDamage = alphaTs * dTt + alphaCs * dTc; // (ver Alvares,1993 pag.52-diss. mestrado USP Sao Carlos)
    }

    cv.put(SlfiCmMazars.LOADING_FUNCTION, f);
    cv.put(SlfiCmMazars.SDAMAGE, curSDamage);
    cv.put(SlfiCmMazars.TDAMAGE, curTDamage);

    consVar[0] = curEqvStrain;
    consVar[2] = (Double) cv.get(SlfiCmMazars.HARDENING_SOFTENING_POTENTIAL);
    IVector aux = new IVector(consVar);
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, aux);
  }

  @Override
  public int getNumberOfPreviousVariables() {
    return 5;
  }

  @Override
  public int getNumberOfVariables() {
    return 17;
  }

  /**
   * Returns the constitutive variables labels.
   * @return Returns the constitutive variables labels.
   */
  public String[] getConstitutiveVariablesLabels() {
    String[] labels = new String[3];
    labels[0] = SlfiCmMazars.EQUIVALENT_STRAIN;
    labels[1] = SlfiCmMazars.SDAMAGE;
    labels[2] = SlfiCmMazars.HARDENING_SOFTENING_POTENTIAL;
    return labels;
  }

  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    previous.put(SlfiCmMazars.EQUIVALENT_STRAIN, 0.0);
    previous.put(SlfiCmMazars.SDAMAGE, 0.0);
    previous.put(SlfiCmMazars.TDAMAGE, 0.0);

    previous.put(SlfiCmMazars.LOADING_FUNCTION, 0.0);
    double k0 = ((MazarsDamageCyclic) mat).getMaterialValues(MazarsDamageCyclic.KAPPA_0);
    previous.put(SlfiCmMazars.KAPPA, k0);
    previous.put(SlfiCmMazarsCyclic.LOADING_FUNCTION_POINT, 0.0); // NEW
    previous.put(SlfiCmMazarsCyclic.STRAIN_RELOAD, 0.0); // NEW
    
    previous.put(SlfiCmMazars.HARDENING_SOFTENING_POTENTIAL, new Double(0.0));

    cv.put(SlfiCmMazars.EQUIVALENT_STRAIN, 0.0);
    cv.put(SlfiCmMazars.SDAMAGE, 0.0);
    cv.put(SlfiCmMazars.TDAMAGE, 0.0);
    Tensor strcv = new Tensor(2);
    cv.put(SlfiCmMazars.STRAIN_TENSOR, strcv);
    cv.put(SlfiCmMazars.STRESS_TENSOR_TRIAL, strcv);
    cv.put(SlfiCmMazars.STRAIN_EIGENVALUES, strcv);
    cv.put(SlfiCmMazars.STRESS_EIGENVALUES, strcv);
    cv.put(SlfiCmMazars.STRAIN_EIGENVECTORS, new IMatrix(3, 3));

    cv.put(SlfiCmMazars.ALPHA_T, 0.0);
    cv.put(SlfiCmMazars.ALPHA_C, 0.0);
    cv.put(SlfiCmMazars.D_ALPHA_T, 0.0);
    cv.put(SlfiCmMazars.D_ALPHA_C, 0.0);

    cv.put(SlfiCmMazars.LOADING_FUNCTION, 0.0);
    cv.put(SlfiCmMazars.KAPPA, k0);
    cv.put(SlfiCmMazarsCyclic.LOADING_FUNCTION_POINT, 0.0); // NEW
    cv.put(SlfiCmMazarsCyclic.STRAIN_RELOAD, 0.0); // NEW
    
    cv.put(SlfiCmMazars.HARDENING_SOFTENING_POTENTIAL, new Double(0.0));

    cv.put(Degeneration.IVAR, new IVector(am.getInternalVariablesLabels().length));
    cv.put(Degeneration.DIVAR, new IVector(am.getDualInternalVariablesLabels().length));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SlfiCmMazars.EQUIVALENT_STRAIN, cv.get(SlfiCmMazars.EQUIVALENT_STRAIN));
    previous.put(SlfiCmMazars.SDAMAGE, cv.get(SlfiCmMazars.SDAMAGE));
    previous.put(SlfiCmMazars.TDAMAGE, cv.get(SlfiCmMazars.TDAMAGE));
    previous.put(SlfiCmMazars.LOADING_FUNCTION, cv.get(SlfiCmMazars.LOADING_FUNCTION));
    previous.put(SlfiCmMazars.KAPPA, cv.get(SlfiCmMazars.KAPPA));
    previous.put(SlfiCmMazars.HARDENING_SOFTENING_POTENTIAL, cv.get(SlfiCmMazars.HARDENING_SOFTENING_POTENTIAL));
    previous.put(SlfiCmMazarsCyclic.LOADING_FUNCTION_POINT, cv.get(SlfiCmMazarsCyclic.LOADING_FUNCTION_POINT)); // NEW
    previous.put(SlfiCmMazarsCyclic.STRAIN_RELOAD, cv.get(SlfiCmMazarsCyclic.STRAIN_RELOAD)); // NEW
  }

}