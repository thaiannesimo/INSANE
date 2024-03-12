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
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ScalarDamageConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.FractureMechanicsBasedMaterials;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * @author Lívia Ramos Santos Pereira, Matheus Moreno Fortes e Samuel Silva Penna
 * @since 15/02/2024
 */
public class SlfiCmBimodularPrincipalStrainFilter extends IsotropicConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";
  public static final String HARDENING_SOFTENING_POTENTIAL = "HARDENING_SOFTENING_POTENTIAL";

  public static final String KAPPA_C = "KAPPA_C";
  public static final String KAPPA_T = "KAPPA_T";

  public static final String F_INVARIANT = "F_INVARIANT";
  
  public static final String STRESS_TENSOR_TRIAL = "STRESS_TENSOR_TRIAL";
  public static final String STRESS_EIGENVALUES = "STRESS_EIGENVALUES";

  protected double tol = 0.000000001;

  /** Constructs this Constitutive Model. */
  public SlfiCmBimodularPrincipalStrainFilter() {

  }

  @Override
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    Tensor strainTensor = new Tensor(((Tensor) cv.get(UnifiedConstitutiveModelFilter.STRAIN_TENSOR)));
    Tensor m = new Tensor(elasticTensor.ijkldotkl(strainTensor));
    m.scale(-1.0);
    return m;
  }

  @Override
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    double eqvs = (Double) cv.get(SlfiCmBimodularPrincipalStrainFilter.EQUIVALENT_STRAIN);
    //Tensor strainEigenvalues = ((Tensor) cv.get(SlfiCmBimodularPrincipalStrainFilter.STRAIN_EIGENVALUES));
    IMatrix eigenVectors = (IMatrix) cv.get(SlfiCmBimodularPrincipalStrainFilter.STRAIN_EIGENVECTORS);
    Tensor n = new Tensor(2);
    if (Math.abs(eqvs) != 0) {
      n = new Tensor(2);
      IMatrix l = am.getStrainTransformationMatrix(eigenVectors);
      l.transpose();

      n.setTensor(l);
    }
    return n;
  }

  public Tensor getLoadingFunctionPotential2(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {

    return null;
  }

  @Override
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(0);
    double dwdk = ((Double) cv.get(SlfiCmBimodularPrincipalStrainFilter.TDAMAGE));
    h.setElement(0, 0, dwdk);
    return h;
  }

  /**
   * getEquivalentStrain.
   * @param strainTensor strain.
   * @return eqv strain.
   */
  protected double getEquivalentStrain(Tensor strainEingenValueTensor, HashMap<Object, Object> cv) {
    Tensor strainEingenValue =  strainEingenValueTensor;
    double e1 =  strainEingenValue.getValue(1, 1);
    double e2 = strainEingenValue.getValue(2, 2);
    
    Tensor principalStress =  (Tensor) cv.get(SlfiCmBimodularPrincipalStrainFilter.STRESS_EIGENVALUES);
    double s1 =  principalStress.getValue(1, 1);
    double s2 = principalStress.getValue(2, 2);

    double equivalenteStrain = 0.0;
    if (s1 >= -tol & s2 >= -tol) {
      if (s1 > s2) {
        equivalenteStrain = e1;
      } else {
        equivalenteStrain = e2;
      }
    } else if (s1 <= tol & s2 <= tol) {
      if (Math.abs(s1) > Math.abs(s2)) {
        equivalenteStrain = e1;
      } else {
        equivalenteStrain = e2;
      }
    } else {
//      double fInvariant = (Double) cv.get(SlfiCmBimodularPrincipalStrainFilter.F_INVARIANT);
//
//      if (fInvariant >= 0 & s1 >= 0) {
//        equivalenteStrain = e1;
//      }
//
//      if (fInvariant >= 0 & s2 >= 0) {
//        equivalenteStrain = e2;
//      }
//
//      if (fInvariant < 0 & s1 < 0) {
//        equivalenteStrain = e1;
//      }
//
//      if (fInvariant < 0 & s2 < 0) {
//        equivalenteStrain = e2;
//      }
      
      if(s1>=0) {
        equivalenteStrain = e1;
      }
      if(s2>=0) {
        equivalenteStrain = e2;
      }
      
    }

    return equivalenteStrain;
  }

  @Override
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    Tensor strainTensor = new Tensor(2);
    // IMatrix acv = am.getInternalVariablesTensor(e, mat.getPs());
    IMatrix acv = am.getActiveInternalVariablesTensor(e);
    strainTensor.setTensor(acv);
    cv.put(UnifiedConstitutiveModelFilter.STRAIN_TENSOR, strainTensor);

    acv.trim(am.getNumberOfInternalVariables() - 1, am.getNumberOfInternalVariables() - 1);

    Tensor strainEigenvalues = new Tensor(2);
    IEigenvalueDecomposition r3 = new IEigenvalueDecomposition(acv);
    IMatrix values = r3.getD();
    strainEigenvalues.setTensor(values);

    IVector active_principalStrains = new IVector(e.getSize());
    active_principalStrains.addElement(0, strainEigenvalues.getValue(1, 1));
    active_principalStrains.addElement(1, strainEigenvalues.getValue(2, 2));
    IMatrix aux = am.getInternalVariablesTensor(active_principalStrains, mat.getPs());

    strainEigenvalues.setTensor(aux);

    cv.put(UnifiedConstitutiveModelFilter.STRAIN_EIGENVALUES, strainEigenvalues);

    IMatrix eigenvectors = new IMatrix(3, 3);
    eigenvectors = new IMatrix(r3.getV());
    eigenvectors.transpose();
    cv.put(UnifiedConstitutiveModelFilter.STRAIN_EIGENVECTORS, eigenvectors);

    Tensor elasticTensor = this.getElasticTensor(am, mat, cv);
    Tensor stress = elasticTensor.ijkldotkl(strainTensor);
    cv.put(SlfiCmBimodularPrincipalStrainFilter.STRESS_TENSOR_TRIAL, stress);

    Tensor principalStress = new Tensor(2);
    principalStress = elasticTensor.ijkldotkl(strainEigenvalues);
    cv.put(SlfiCmBimodularPrincipalStrainFilter.STRESS_EIGENVALUES, principalStress);
    
    double fInvariant = strainTensor.trace();
    cv.put(SlfiCmBimodularPrincipalStrainFilter.F_INVARIANT, fInvariant);

    double eqvs = this.getEquivalentStrain(strainEigenvalues, cv);
    cv.put(SlfiCmBimodularPrincipalStrainFilter.EQUIVALENT_STRAIN, eqvs);

    // // Computing the historical variable.
    // if (fInvariant >= 0) {
    // double preMaxStrain = (Double) previous.get(SlfiCmBimodularPrincipalStrainFilter.KAPPA_T);
    // if (Math.abs(preMaxStrain) <= Math.abs(eqvs)) {
    // cv.put(SlfiCmBimodularPrincipalStrainFilter.KAPPA_T, eqvs);
    // } else {
    // cv.put(SlfiCmBimodularPrincipalStrainFilter.KAPPA_T, preMaxStrain);
    // }
    // } else if (fInvariant < 0) {
    // double preMaxStrain = (Double) previous.get(SlfiCmBimodularPrincipalStrainFilter.KAPPA_C);
    // if (Math.abs(preMaxStrain) <= Math.abs(eqvs)) {
    // cv.put(SlfiCmBimodularPrincipalStrainFilter.KAPPA_C, eqvs);
    // } else {
    // cv.put(SlfiCmBimodularPrincipalStrainFilter.KAPPA_C, preMaxStrain);
    // }
    // }
    
    double s1 = principalStress.getValue(1, 1);
    double s2 = principalStress.getValue(2, 2);

    // Computing the historical variable.
    if (s1 <= tol & s2 <= tol) {
      double preMaxStrain = (Double) previous.get(SlfiCmBimodularPrincipalStrainFilter.KAPPA_C);
      if (Math.abs(preMaxStrain) <= Math.abs(eqvs)) {
        cv.put(SlfiCmBimodularPrincipalStrainFilter.KAPPA_C, Math.abs(eqvs));
      } else {
        cv.put(SlfiCmBimodularPrincipalStrainFilter.KAPPA_C, Math.abs(preMaxStrain));
      }
    } else {
      double preMaxStrain = (Double) previous.get(SlfiCmBimodularPrincipalStrainFilter.KAPPA_T);
      if (preMaxStrain <= eqvs) {
        cv.put(SlfiCmBimodularPrincipalStrainFilter.KAPPA_T, Math.abs(eqvs));
      } else {
        cv.put(SlfiCmBimodularPrincipalStrainFilter.KAPPA_T, Math.abs(preMaxStrain));
      }
    }

    this.unLoadLaw(e, am, mat, cv, previous, fInvariant);
    Tensor stressTensor = computeStress(am, mat, cv);
    cv.put(UnifiedConstitutiveModelFilter.STRESS_TENSOR, stressTensor);

  }

  /**
   * The method computes the unload law.
   * @param e strain eigenvalues.
   * @param am analysis model.
   * @param mat material.
   * @param cv constitutive variables.
   * @param previous constitutive variables.
   */
  protected void unLoadLaw1(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous, double fInvariant) {
    double curEqvStrain = (Double) cv.get(SlfiCmBimodularPrincipalStrainFilter.EQUIVALENT_STRAIN);
    double curSDamage = (Double) cv.get(SlfiCmBimodularPrincipalStrainFilter.SDAMAGE);
    double curTDamage = (Double) cv.get(SlfiCmBimodularPrincipalStrainFilter.TDAMAGE);
    double prevSDamage = (Double) previous.get(SlfiCmBimodularPrincipalStrainFilter.SDAMAGE);

//    Tensor principalStrain = new Tensor(2);
//    principalStrain = (Tensor) cv.get(SlfiCmBimodularPrincipalStrainFilter.STRAIN_EIGENVALUES);
//    double e1 = principalStrain.getValue(1, 1);
//    double e2 = principalStrain.getValue(2, 2);

    if (fInvariant >= 0) {
      double k0 = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_T);
      double kcur = (Double) cv.get(SlfiCmBimodularPrincipalStrainFilter.KAPPA_T);
      double kprev = (Double) previous.get(SlfiCmBimodularPrincipalStrainFilter.KAPPA_T);

      double f = curEqvStrain - kcur;
      double kp = kcur - kprev;
      double fp = f - ((Double) previous.get(SlfiCmBimodularPrincipalStrainFilter.LOADING_FUNCTION));
      if (f <= tol && Math.abs(kp) <= tol && fp >= -tol && Math.abs(kcur - k0) <= tol) {
        // Elastic behavior
        curSDamage = ((FractureMechanicsBasedMaterials) mat).getDamage(curEqvStrain);
        curTDamage = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(curEqvStrain);
      } else if (Math.abs(f) < tol && (kp > 0.0 || Math.abs(kp) < tol) && Math.abs(fp) < tol || Math.abs(f) < tol && (kp > 0.0 || Math.abs(kp) < tol) && fp > 0.0) {
        // Loading with damage
        curSDamage = ((FractureMechanicsBasedMaterials) mat).getDamage(curEqvStrain);
        curTDamage = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(curEqvStrain);
      } else if ((f < 0.0 || Math.abs(f) < tol) && Math.abs(kp) < tol && fp < 0.0) {
        // Unloading
        curSDamage = prevSDamage;
        curTDamage = prevSDamage;
      } else if (f <= 0.0 && Math.abs(kp) < tol && fp > 0.0 && Math.abs(kcur - k0) > tol) {
        // Reloading
        curSDamage = prevSDamage;
        curTDamage = prevSDamage;
      } else {
        curSDamage = ((FractureMechanicsBasedMaterials) mat).getDamage(curEqvStrain);
        curTDamage = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(curEqvStrain);
      }
      cv.put(SlfiCmBimodularPrincipalStrainFilter.LOADING_FUNCTION, f);
    } else {
      double k0 = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_C);
      double kcur = Math.abs((Double) cv.get(SlfiCmBimodularPrincipalStrainFilter.KAPPA_C));
      double kprev = Math.abs((Double) previous.get(SlfiCmBimodularPrincipalStrainFilter.KAPPA_C));

      double f = Math.abs(curEqvStrain) - kcur;
      double kp = kcur - kprev;
      double fp = f - ((Double) previous.get(SlfiCmBimodularPrincipalStrainFilter.LOADING_FUNCTION));
      if (f <= tol && Math.abs(kp) <= tol && fp >= -tol && Math.abs(kcur - k0) <= tol) {
        // Elastic behavior
        curSDamage = ((FractureMechanicsBasedMaterials) mat).getDamage(curEqvStrain);
        curTDamage = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(curEqvStrain);
      } else if (Math.abs(f) < tol && (kp > 0.0 || Math.abs(kp) < tol) && Math.abs(fp) < tol || Math.abs(f) < tol && (kp > 0.0 || Math.abs(kp) < tol) && fp > 0.0) {
        // Loading with damage
        curSDamage = ((FractureMechanicsBasedMaterials) mat).getDamage(curEqvStrain);
        curTDamage = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(curEqvStrain);
      } else if ((f < 0.0 || Math.abs(f) < tol) && Math.abs(kp) < tol && fp < 0.0) {
        // Unloading
        curSDamage = prevSDamage;
        curTDamage = prevSDamage;
      } else if (f <= 0.0 && Math.abs(kp) < tol && fp > 0.0 && Math.abs(kcur - k0) > tol) {
        // Reloading
        curSDamage = prevSDamage;
        curTDamage = prevSDamage;
      } else {
        curSDamage = ((FractureMechanicsBasedMaterials) mat).getDamage(curEqvStrain);
        curTDamage = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(curEqvStrain);
      }
      cv.put(SlfiCmBimodularPrincipalStrainFilter.LOADING_FUNCTION, f);
    }

    cv.put(SlfiCmBimodularPrincipalStrainFilter.SDAMAGE, curSDamage);
    cv.put(SlfiCmBimodularPrincipalStrainFilter.TDAMAGE, curTDamage);

    double[] consVar = new double[2];
    consVar[0] = curEqvStrain;
    consVar[1] = (Double) cv.get(SlfiCmBimodularPrincipalStrainFilter.HARDENING_SOFTENING_POTENTIAL);
    IVector aux = new IVector(consVar);
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, aux);

    double[] dv = new double[1];
    dv[0] = curSDamage;
    IVector dam = new IVector(dv);
    cv.put(Degeneration.DAMAGE_VALUES, dam);
  }

  /**
   * The method computes the unload law.
   * @param e strain eigenvalues.
   * @param am analysis model.
   * @param mat material.
   * @param cv constitutive variables.
   * @param previous constitutive variables.
   */
  protected void unLoadLaw(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous, double fInvariant) {
    double curEqvStrain = (Double) cv.get(SlfiCmBimodularPrincipalStrainFilter.EQUIVALENT_STRAIN);
    double curSDamage = (Double) cv.get(SlfiCmBimodularPrincipalStrainFilter.SDAMAGE);
    double curTDamage = (Double) cv.get(SlfiCmBimodularPrincipalStrainFilter.TDAMAGE);
    double prevSDamage = (Double) previous.get(SlfiCmBimodularPrincipalStrainFilter.SDAMAGE);

    Tensor principalStress =  (Tensor) cv.get(SlfiCmBimodularPrincipalStrainFilter.STRESS_EIGENVALUES);
    double s1 = principalStress.getValue(1, 1);
    double s2 = principalStress.getValue(2, 2);

    if (s1 >= -tol & s2 >= -tol) {
      double k0 = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_T);
      double kcur = (Double) cv.get(SlfiCmBimodularPrincipalStrainFilter.KAPPA_T);
      double kprev = (Double) previous.get(SlfiCmBimodularPrincipalStrainFilter.KAPPA_T);

      double f = curEqvStrain - kcur;
      double kp = kcur - kprev;
      double fp = f - ((Double) previous.get(SlfiCmBimodularPrincipalStrainFilter.LOADING_FUNCTION));
      if (f <= tol && Math.abs(kp) <= tol && fp >= -tol && Math.abs(kcur - k0) <= tol) {
        // Elastic behavior
        curSDamage = ((FractureMechanicsBasedMaterials) mat).getDamage(curEqvStrain);
        curTDamage = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(curEqvStrain);
      } else if (Math.abs(f) < tol && (kp > 0.0 || Math.abs(kp) < tol) && Math.abs(fp) < tol || Math.abs(f) < tol && (kp > 0.0 || Math.abs(kp) < tol) && fp > 0.0) {
        // Loading with damage
        curSDamage = ((FractureMechanicsBasedMaterials) mat).getDamage(curEqvStrain);
        curTDamage = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(curEqvStrain);
      } else if ((f < 0.0 || Math.abs(f) < tol) && Math.abs(kp) < tol && fp < 0.0) {
        // Unloading
        curSDamage = prevSDamage;
        curTDamage = prevSDamage;
      } else if (f <= 0.0 && Math.abs(kp) < tol && fp > 0.0 && Math.abs(kcur - k0) > tol) {
        // Reloading
        curSDamage = prevSDamage;
        curTDamage = prevSDamage;
      } else {
        curSDamage = ((FractureMechanicsBasedMaterials) mat).getDamage(curEqvStrain);
        curTDamage = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(curEqvStrain);
      }
      cv.put(SlfiCmBimodularPrincipalStrainFilter.LOADING_FUNCTION, f);

    } else if (s1 <= tol & s2 <= tol) {
      double k0 = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_C);
      double kcur = Math.abs((Double) cv.get(SlfiCmBimodularPrincipalStrainFilter.KAPPA_C));
      double kprev = Math.abs((Double) previous.get(SlfiCmBimodularPrincipalStrainFilter.KAPPA_C));

      double f = Math.abs(curEqvStrain) - kcur;
      double kp = kcur - kprev;
      double fp = f -  ((Double) previous.get(ScalarDamageConstitutiveModel.LOADING_FUNCTION));
      
      if ((f < 0.0 || Math.abs(f) < tol) && Math.abs(kp) < tol && (fp > 0.0 || Math.abs(fp) < tol) && Math.abs(kcur - k0) < tol)  {
      //if (f <= tol && Math.abs(kp) <= tol && Math.abs(fp) < tol && Math.abs(kcur - k0) <= tol) {
        // Elastic behavior
        curSDamage = ((FractureMechanicsBasedMaterials) mat).getDamage( curEqvStrain);
        curTDamage = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(curEqvStrain);
      } 
      else if ((Math.abs(f) < tol && (kp > 0.0 || Math.abs(kp) < tol) && Math.abs(fp) < tol) || (Math.abs(f) < tol && (kp > 0.0 || Math.abs(kp) < tol) && fp > 0.0)) {
      //else if (Math.abs(f) < tol && (kp > 0.0 || Math.abs(kp) < tol) && Math.abs(fp) < tol || Math.abs(f) < tol && (kp > 0.0 || Math.abs(kp) < tol) && fp > 0.0) {
        // Loading with damage
        curSDamage = ((FractureMechanicsBasedMaterials) mat).getDamage(curEqvStrain);
        curTDamage = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(curEqvStrain);
      } 
      else if ((f < 0.0 || Math.abs(f) < tol) && Math.abs(kp) < tol && fp < 0.0) {
      //else if ((f < 0.0 || Math.abs(f) < tol) && Math.abs(kp) < tol && fp < 0.0) {
        // Unloading
        curSDamage = prevSDamage;
        curTDamage = prevSDamage;
      } 
      else if ((f < 0.0 || Math.abs(f) < tol) && Math.abs(kp) < tol && fp > 0.0 && Math.abs(kcur - k0) > tol) {
     // else if (f <= 0.0 && Math.abs(kp) < tol && fp > 0.0 && Math.abs(kcur - k0) > tol) {
        // Reloading
        curSDamage = prevSDamage;
        curTDamage = prevSDamage;
      } else {
        curSDamage = ((FractureMechanicsBasedMaterials) mat).getDamage(curEqvStrain);
        curTDamage = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(curEqvStrain);
      }
      cv.put(SlfiCmBimodularPrincipalStrainFilter.LOADING_FUNCTION, f);

    } else {
      // Verificar a condição dos segundo e quarto quadrantes
      // testar as hipóteses seguintes:
      // Tração regindo o comporamento (versão atual)
      // Combinação dos danos por tração e compressão como feito pelo modelo de Mazars
      // Verificar o estado dominante pelo 1o invariante e fazer as condiçoes de carregamento de acordo

      double k0 = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_T);
      double kcur = (Double) cv.get(SlfiCmBimodularPrincipalStrainFilter.KAPPA_T);
      double kprev = (Double) previous.get(SlfiCmBimodularPrincipalStrainFilter.KAPPA_T);

      double f = Math.abs(curEqvStrain) - kcur;
      double kp = kcur - kprev;
      double fp = f - ((Double) previous.get(SlfiCmBimodularPrincipalStrainFilter.LOADING_FUNCTION));
      if (f <= tol && Math.abs(kp) <= tol && fp >= -tol && Math.abs(kcur - k0) <= tol) {
        // Elastic behavior
        curSDamage = ((FractureMechanicsBasedMaterials) mat).getDamage(Math.abs(curEqvStrain));
        curTDamage = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(Math.abs(curEqvStrain));
      } else if (Math.abs(f) < tol && (kp > 0.0 || Math.abs(kp) < tol) && Math.abs(fp) < tol || Math.abs(f) < tol && (kp > 0.0 || Math.abs(kp) < tol) && fp > 0.0) {
        // Loading with damage
        curSDamage = ((FractureMechanicsBasedMaterials) mat).getDamage(Math.abs(curEqvStrain));
        curTDamage = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(Math.abs(curEqvStrain));
      } else if ((f < 0.0 || Math.abs(f) < tol) && Math.abs(kp) < tol && fp < 0.0) {
        // Unloading
        curSDamage = prevSDamage;
        curTDamage = prevSDamage;
      } else if (f <= 0.0 && Math.abs(kp) < tol && fp > 0.0 && Math.abs(kcur - k0) > tol) {
        // Reloading
        curSDamage = prevSDamage;
        curTDamage = prevSDamage;
      } else {
        curSDamage = ((FractureMechanicsBasedMaterials) mat).getDamage(Math.abs(curEqvStrain));
        curTDamage = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(Math.abs(curEqvStrain));
      }
      cv.put(SlfiCmBimodularPrincipalStrainFilter.LOADING_FUNCTION, f);

    }

    cv.put(SlfiCmBimodularPrincipalStrainFilter.SDAMAGE, curSDamage);
    cv.put(SlfiCmBimodularPrincipalStrainFilter.TDAMAGE, curTDamage);

    double[] consVar = new double[2];
    consVar[0] = curEqvStrain;
    consVar[1] = (Double) cv.get(SlfiCmBimodularPrincipalStrainFilter.HARDENING_SOFTENING_POTENTIAL);
    IVector aux = new IVector(consVar);
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, aux);

    double[] dv = new double[1];
    dv[0] = curSDamage;
    IVector dam = new IVector(dv);
    cv.put(Degeneration.DAMAGE_VALUES, dam);
  }

  /**
   * Returns the constitutive variables labels.
   * @return Returns the constitutive variables labels.
   */
  public String[] getConstitutiveVariablesLabels() {
    String[] labels = new String[2];
    labels[0] = SlfiCmBimodularPrincipalStrainFilter.EQUIVALENT_STRAIN;
    labels[1] = SlfiCmBimodularPrincipalStrainFilter.HARDENING_SOFTENING_POTENTIAL;
    return labels;
  }

  /**
   * Returns the constitutive variables labels.
   * @return Returns the constitutive variables labels.
   */
  public String[] getDamageVariablesLabels() {
    String[] labels = new String[1];
    labels[0] = SlfiCmBimodularPrincipalStrainFilter.SDAMAGE;
    return labels;
  }

  @Override
  public int getNumberOfPreviousVariables() {
    return 8;
  }

  @Override
  public int getNumberOfVariables() {
    return 15;
  }

  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    previous.put(SlfiCmBimodularPrincipalStrainFilter.EQUIVALENT_STRAIN, 0.0);
    previous.put(SlfiCmBimodularPrincipalStrainFilter.SDAMAGE, 0.0);
    previous.put(SlfiCmBimodularPrincipalStrainFilter.TDAMAGE, 0.0);
    previous.put(SlfiCmBimodularPrincipalStrainFilter.DAMAGE_CRACK, 0.0);
    
    // double k0 = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_T);
    // previous.put(SlfiCmBimodularPrincipalStrainFilter.KAPPA, k0);
    previous.put(SlfiCmBimodularPrincipalStrainFilter.KAPPA_T, ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_T));
    previous.put(SlfiCmBimodularPrincipalStrainFilter.KAPPA_C, ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_C));
    previous.put(SlfiCmBimodularPrincipalStrainFilter.LOADING_FUNCTION, -((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_T));

    previous.put(SlfiCmBimodularPrincipalStrainFilter.HARDENING_SOFTENING_POTENTIAL, 0.0);

    cv.put(SlfiCmBimodularPrincipalStrainFilter.EQUIVALENT_STRAIN, 0.0);
    cv.put(SlfiCmBimodularPrincipalStrainFilter.SDAMAGE, 0.0);
    cv.put(SlfiCmBimodularPrincipalStrainFilter.DAMAGE_CRACK, 0.0);
    cv.put(SlfiCmBimodularPrincipalStrainFilter.TDAMAGE, 0.0);
    Tensor strcv = new Tensor(2);
    cv.put(SlfiCmBimodularPrincipalStrainFilter.STRAIN_TENSOR, strcv);
    cv.put(SlfiCmBimodularPrincipalStrainFilter.STRESS_TENSOR, strcv);
    cv.put(SlfiCmBimodularPrincipalStrainFilter.STRAIN_EIGENVALUES, strcv);
    cv.put(SlfiCmBimodularPrincipalStrainFilter.STRAIN_EIGENVECTORS, new IMatrix(3, 3));

    cv.put(SlfiCmBimodularPrincipalStrainFilter.LOADING_FUNCTION, 0.0);
    // cv.put(SlfiCmBimodularPrincipalStrainFilter.KAPPA, k0);
    cv.put(SlfiCmBimodularPrincipalStrainFilter.KAPPA_T, ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_T));
    cv.put(SlfiCmBimodularPrincipalStrainFilter.KAPPA_C, ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_C));

    cv.put(SlfiCmBimodularPrincipalStrainFilter.HARDENING_SOFTENING_POTENTIAL, 0.0);

    cv.put(Degeneration.IVAR, new IVector(am.getInternalVariablesLabels().length));
    cv.put(Degeneration.DIVAR, new IVector(am.getDualInternalVariablesLabels().length));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
    cv.put(Degeneration.DAMAGE_VALUES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SlfiCmBimodularPrincipalStrainFilter.EQUIVALENT_STRAIN, cv.get(SlfiCmBimodularPrincipalStrainFilter.EQUIVALENT_STRAIN));
    previous.put(SlfiCmBimodularPrincipalStrainFilter.SDAMAGE, cv.get(SlfiCmBimodularPrincipalStrainFilter.SDAMAGE));
    previous.put(UnifiedConstitutiveModelFilter.DAMAGE_CRACK, cv.get(UnifiedConstitutiveModelFilter.DAMAGE_CRACK));// test
    previous.put(SlfiCmBimodularPrincipalStrainFilter.TDAMAGE, cv.get(SlfiCmBimodularPrincipalStrainFilter.TDAMAGE));
    previous.put(SlfiCmBimodularPrincipalStrainFilter.LOADING_FUNCTION, cv.get(SlfiCmBimodularPrincipalStrainFilter.LOADING_FUNCTION));
    previous.put(SlfiCmBimodularPrincipalStrainFilter.KAPPA, cv.get(SlfiCmBimodularPrincipalStrainFilter.KAPPA));
    previous.put(SlfiCmBimodularPrincipalStrainFilter.HARDENING_SOFTENING_POTENTIAL, cv.get(SlfiCmBimodularPrincipalStrainFilter.HARDENING_SOFTENING_POTENTIAL));
  }

}