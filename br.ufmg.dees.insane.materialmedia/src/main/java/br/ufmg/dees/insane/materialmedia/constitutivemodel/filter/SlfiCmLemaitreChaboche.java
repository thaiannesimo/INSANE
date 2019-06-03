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
import br.ufmg.dees.insane.materialmedia.constitutivemodel.loadconditions.LoadFunction;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.LemaitreChabocheMaterial;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a isotropic Simo/Ju constitutive model. '
 * @author Samuel Silva Penna
 * @since 12/05/2010
 */
public class SlfiCmLemaitreChaboche extends IsotropicConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";

  public static final String STRAIN_TENSOR = "STRAIN_TENSOR";

  public static final String HARDENING_SOFTENING_POTENTIAL = "HARDENING_SOFTENING_POTENTIAL";
  
  public static final String LOADING_FUNCTION = "LOADING_FUNCTION";//livia
  
  //public LoadFunction f; //teste Lívia
  
  

  /*public LoadFunction getF() {
    return f;
  }

  public void setF(LoadFunction f) {
    this.f = f;
  }*/

  /** Constructs this Constitutive Model. */
  public SlfiCmLemaitreChaboche() {

  }

  @Override
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    Tensor strainTensor = new Tensor(((Tensor) cv.get(SlfiCmLemaitreChaboche.STRAIN_TENSOR)));
    Tensor m = new Tensor(elasticTensor.ijkldotkl(strainTensor));
    m.scale(-1.0);
    return m;
  }

  @Override
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticTensor = am.getDualInternalVariablesOperatorTensor(mat.getPs());
    Tensor strainTensor = ((Tensor) cv.get(SlfiCmLemaitreChaboche.STRAIN_TENSOR));
    Tensor stressTensor = elasticTensor.ijkldotkl(strainTensor);
    double eqvs = (Double) cv.get(SlfiCmLemaitreChaboche.EQUIVALENT_STRAIN);
    double e0 = ((LemaitreChabocheMaterial) mat).getMaterialValues(Material.ELASTICITY);
    Tensor n;
    if (eqvs > 0) {
      n = new Tensor(stressTensor);
      n.scale(1.0 / (eqvs * e0));
    } else {
      n = new Tensor(2);
    }
    return n;
  }

  @Override
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(0);
    double dwdk = ((Double) cv.get(SlfiCmLemaitreChaboche.TDAMAGE));
    h.setElement(0, 0, dwdk);
    return h;
  }

  /**
   * getEquivalentStrain.
   * @param strainTensor strain
   * @param am am
   * @param mat mat
   * @return eqv strain
   */
  protected double getEquivalentStrain(Tensor strainTensor, AnalysisModel am, Material mat) {
    Tensor elasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    double e0 = ((LemaitreChabocheMaterial) mat).getMaterialValues(Material.ELASTICITY);
    Tensor delta = elasticTensor.ijkldotkl(strainTensor);
    Tensor deltaL = strainTensor.ijdotij(delta);
    double value = Math.sqrt((1.0 / e0) * deltaL.getTensor().getElement(0, 0));
    return value;
  }

  //ORIGINAL METHOD
  @Override
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    Tensor strainTensor = new Tensor(2);
    strainTensor.setTensor(am.getActiveInternalVariablesTensor(e));
    cv.put(SlfiCmLemaitreChaboche.STRAIN_TENSOR, strainTensor);

    double eqvs = this.getEquivalentStrain(strainTensor, am, mat);
    cv.put(SlfiCmLemaitreChaboche.EQUIVALENT_STRAIN, eqvs);

    // Persist the hardening softening potential
    Tensor aux = this.getHardeningSofteningPotential(am, mat, cv);
    double hspot = aux.getValue();
    cv.put(SlfiCmLemaitreChaboche.HARDENING_SOFTENING_POTENTIAL, hspot);

    // Computing the historical variable.
    double preMaxStrain = (Double) previous.get(SlfiCmLemaitreChaboche.KAPPA);
    double curEqvS = eqvs;
    if (preMaxStrain <= curEqvS) {
      cv.put(SlfiCmLemaitreChaboche.KAPPA, curEqvS);
    } else {
      cv.put(SlfiCmLemaitreChaboche.KAPPA, preMaxStrain);
    }

    this.unLoadLaw(e, am, mat, cv, previous);
    
    Tensor stressTensor = computeStress(am, mat, cv);
    cv.put(UnifiedConstitutiveModelFilter.STRESS_TENSOR, stressTensor);
  }

 // @Override
  //METHOD COPY
  public void updateConstitutivesVariables1(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    Tensor strainTensor = new Tensor(2);
    strainTensor.setTensor(am.getActiveInternalVariablesTensor(e));
    cv.put(SlfiCmLemaitreChaboche.STRAIN_TENSOR, strainTensor);

    double eqvs = this.getEquivalentStrain(strainTensor, am, mat);
    cv.put(SlfiCmLemaitreChaboche.EQUIVALENT_STRAIN, eqvs);

    // Persist the hardening softening potential
    Tensor aux = this.getHardeningSofteningPotential(am, mat, cv);
    double hspot = aux.getValue();
    cv.put(SlfiCmLemaitreChaboche.HARDENING_SOFTENING_POTENTIAL, hspot);

    // Computing the historical variable.
    /*double preMaxStrain = (Double) previous.get(SlfiCmLemaitreChaboche.KAPPA);
    double curEqvS = eqvs;
    if (preMaxStrain <= curEqvS) {
      cv.put(SlfiCmLemaitreChaboche.KAPPA, curEqvS);
    } else {
      cv.put(SlfiCmLemaitreChaboche.KAPPA, preMaxStrain);
    }*/
    
    this.unLoadLaw(e, am, mat, cv, previous);
  }
  
  /**
   * The method computes the unload law.
   * @param e strain eigenvalues.
   * @param am analysis model.
   * @param mat material.
   * @param cv constitutive variables.
   * @param previous constitutive variables.
   */
  //method original
  protected void unLoadLaw2(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    double curEqvStrain = (Double) cv.get(SlfiCmLemaitreChaboche.EQUIVALENT_STRAIN);
    double curSDamage = (Double) cv.get(SlfiCmLemaitreChaboche.SDAMAGE);
    double curTDamage = (Double) cv.get(SlfiCmLemaitreChaboche.TDAMAGE);
    double prevSDamage = (Double) previous.get(SlfiCmLemaitreChaboche.SDAMAGE);

    double k0 = ((LemaitreChabocheMaterial) mat).getDamageLaw().getKappa0();
    double kcur = (Double) cv.get(SlfiCmLemaitreChaboche.KAPPA);
    double kprev = (Double) previous.get(SlfiCmLemaitreChaboche.KAPPA);

    double f = curEqvStrain - kcur;
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(SlfiCmLemaitreChaboche.LOADING_FUNCTION));

    if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
      // Elastic behavior
      curSDamage = ((LemaitreChabocheMaterial) mat).getDamage(curEqvStrain);
      curTDamage = ((LemaitreChabocheMaterial) mat).getInelasticModulus(curEqvStrain);
    } else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
      // Loading with damage
      curSDamage = ((LemaitreChabocheMaterial) mat).getDamage(curEqvStrain);
      curTDamage = ((LemaitreChabocheMaterial) mat).getInelasticModulus(curEqvStrain);
    } else if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
      // Unloading
      curSDamage = prevSDamage;
      curTDamage = prevSDamage;
    } else if (f <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
      // Reloading
      curSDamage = prevSDamage;
      curTDamage = prevSDamage;//está certo esse S no lugar de T??????????
    } else {
      curSDamage = ((LemaitreChabocheMaterial) mat).getDamage(curEqvStrain);
      curTDamage = ((LemaitreChabocheMaterial) mat).getInelasticModulus(curEqvStrain);
    }

    cv.put(SlfiCmLemaitreChaboche.LOADING_FUNCTION, f);
    cv.put(SlfiCmLemaitreChaboche.SDAMAGE, curSDamage);
    cv.put(SlfiCmLemaitreChaboche.TDAMAGE, curTDamage);

    double[] consVar = new double[3];
    consVar[0] = curEqvStrain;
    consVar[1] = curSDamage;
    consVar[2] = (Double) cv.get(SlfiCmLemaitreChaboche.HARDENING_SOFTENING_POTENTIAL);
    IVector aux = new IVector(consVar);
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, aux);
  }
  
  /**
   * The method computes the unload law.
   * @param e strain eigenvalues.
   * @param am analysis model.
   * @param mat material.
   * @param cv constitutive variables.
   * @param previous constitutive variables.
   */
  //method original + Samuel changes
  protected void unLoadLaw(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    double curEqvStrain = (Double) cv.get(SlfiCmLemaitreChaboche.EQUIVALENT_STRAIN);
    double curSDamage = (Double) cv.get(SlfiCmLemaitreChaboche.SDAMAGE);
    double curTDamage = (Double) cv.get(SlfiCmLemaitreChaboche.TDAMAGE);
    double prevSDamage = (Double) previous.get(SlfiCmLemaitreChaboche.SDAMAGE);

    double k0 = ((LemaitreChabocheMaterial) mat).getDamageLaw().getKappa0();
    double kcur = (Double) cv.get(SlfiCmLemaitreChaboche.KAPPA);
    double kprev = (Double) previous.get(SlfiCmLemaitreChaboche.KAPPA);

    double f = curEqvStrain - kcur;
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(SlfiCmLemaitreChaboche.LOADING_FUNCTION));
    
    double tol = 0.000000001;

    if (f <= 0.0 && Math.abs(kp) < tol && fp >= 0.0 && Math.abs(kcur - k0) <= tol) {
      // Elastic behavior
      curSDamage = ((LemaitreChabocheMaterial) mat).getDamage(curEqvStrain);
      curTDamage = ((LemaitreChabocheMaterial) mat).getInelasticModulus(curEqvStrain);
      System.out.println("elastic");
    } else if (Math.abs(f) < tol && kp >= 0.0 && Math.abs(fp) < tol || Math.abs(f) < tol && kp >= 0.0 && fp > 0.0) {
      // Loading with damage
      curSDamage = ((LemaitreChabocheMaterial) mat).getDamage(curEqvStrain);
      curTDamage = ((LemaitreChabocheMaterial) mat).getInelasticModulus(curEqvStrain);
      System.out.println("loading with damage");
    } else if (f <= 0.0 && Math.abs(kp) < tol && fp < 0.0) {
      // Unloading
      curSDamage = prevSDamage;
      curTDamage = prevSDamage;
      System.out.println("unload");
    } else if (f <= 0.0 && Math.abs(kp) < tol && fp > 0.0 && Math.abs(kcur - k0) > tol) {
      // Reloading
      curSDamage = prevSDamage;
      curTDamage = prevSDamage;
      System.out.println("reload");
    } else {
      curSDamage = ((LemaitreChabocheMaterial) mat).getDamage(curEqvStrain);
      curTDamage = ((LemaitreChabocheMaterial) mat).getInelasticModulus(curEqvStrain);
      System.out.println("other");
    }

    cv.put(SlfiCmLemaitreChaboche.LOADING_FUNCTION, f);
    cv.put(SlfiCmLemaitreChaboche.SDAMAGE, curSDamage);
    cv.put(SlfiCmLemaitreChaboche.TDAMAGE, curTDamage);

    double[] consVar = new double[3];
    consVar[0] = curEqvStrain;
    consVar[1] = curSDamage;
    consVar[2] = (Double) cv.get(SlfiCmLemaitreChaboche.HARDENING_SOFTENING_POTENTIAL);
    IVector aux = new IVector(consVar);
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, aux);
  }
  
  /**
   * The method computes the unload law.
   * @param e strain eigenvalues.
   * @param am analysis model.
   * @param mat material.
   * @param cv constitutive variables.
   * @param previous constitutive variables.
   */
  //method copy - Lívia
  protected void unLoadLaw1(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    double curEqvStrain = (Double) cv.get(SlfiCmLemaitreChaboche.EQUIVALENT_STRAIN);
    double curSDamage = (Double) cv.get(SlfiCmLemaitreChaboche.SDAMAGE);
    double curTDamage = (Double) cv.get(SlfiCmLemaitreChaboche.TDAMAGE);
    double prevSDamage = (Double) previous.get(SlfiCmLemaitreChaboche.SDAMAGE);
    LoadFunction f = (LoadFunction) cv.get(SlfiCmLemaitreChaboche.LOADING_FUNCTION);
    
    f.updateLoadFunction(curEqvStrain);
    
    /* 0 = ElasticBehavior
     * 1 = LoadingWithDamage
     * 2 = ElasticUnloading
     * 3 = Unloading
     * 4 = ElasticReloading
     * 5 = Reloading
     */
    
    if (f.getLoadRegime() == 0 || f.getLoadRegime() == 1) {
      curSDamage = ((LemaitreChabocheMaterial) mat).getDamage(curEqvStrain);
      curTDamage = ((LemaitreChabocheMaterial) mat).getInelasticModulus(curEqvStrain);
    } else if (f.getLoadRegime() == 2 || f.getLoadRegime() == 3) {
      curSDamage = prevSDamage;
      curTDamage = prevSDamage;
    }     

    //double k0 = ((LemaitreChabocheMaterial) mat).getDamageLaw().getKappa0();
    //double kcur = (Double) cv.get(SlfiCmLemaitreChaboche.KAPPA);
    //double kprev = (Double) previous.get(SlfiCmLemaitreChaboche.KAPPA);

    //double f = curEqvStrain - kcur;
    //double kp = kcur - kprev;
    //double fp = f - ((Double) previous.get(SlfiCmLemaitreChaboche.LOADING_FUNCTION));

    /*if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
      // Elastic behavior
      curSDamage = ((LemaitreChabocheMaterial) mat).getDamage(curEqvStrain);
      curTDamage = ((LemaitreChabocheMaterial) mat).getInelasticModulus(curEqvStrain);
    } else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
      // Loading with damage
      curSDamage = ((LemaitreChabocheMaterial) mat).getDamage(curEqvStrain);
      curTDamage = ((LemaitreChabocheMaterial) mat).getInelasticModulus(curEqvStrain);
    } else if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
      // Unloading
      curSDamage = prevSDamage;
      curTDamage = prevSDamage;
    } else if (f <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
      // Reloading
      curSDamage = prevSDamage;
      curTDamage = prevSDamage;
    } else {
      curSDamage = ((LemaitreChabocheMaterial) mat).getDamage(curEqvStrain);
      curTDamage = ((LemaitreChabocheMaterial) mat).getInelasticModulus(curEqvStrain);
    }*/

    cv.put(SlfiCmLemaitreChaboche.LOADING_FUNCTION, f);
    cv.put(SlfiCmLemaitreChaboche.SDAMAGE, curSDamage);
    cv.put(SlfiCmLemaitreChaboche.TDAMAGE, curTDamage);

    double[] consVar = new double[3];
    consVar[0] = curEqvStrain;
    consVar[1] = curSDamage;
    consVar[2] = (Double) cv.get(SlfiCmLemaitreChaboche.HARDENING_SOFTENING_POTENTIAL);
    IVector aux = new IVector(consVar);
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, aux);
  }

  @Override
  public int getNumberOfPreviousVariables() {
    return 5;
  }

  @Override
  public int getNumberOfVariables() {
    return 9;
  }

  /**
   * Returns the constitutive variables labels.
   * @return Returns the constitutive variables labels.
   */
  public String[] getConstitutiveVariablesLabels() {
    String[] labels = new String[3];
    labels[0] = "EquivalentStrain";
    labels[1] = "Damage";
    labels[2] = "HardeningSofteningPotential";
    return labels;
  }

  @Override
  //original method
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    previous.put(SlfiCmLemaitreChaboche.EQUIVALENT_STRAIN, 0.0);
    previous.put(SlfiCmLemaitreChaboche.SDAMAGE, 0.0);
    previous.put(SlfiCmLemaitreChaboche.TDAMAGE, 0.0);

    previous.put(SlfiCmLemaitreChaboche.HARDENING_SOFTENING_POTENTIAL, 0.0);

    previous.put(SlfiCmLemaitreChaboche.LOADING_FUNCTION, 0.0);
    double k0 = ((LemaitreChabocheMaterial) mat).getDamageLaw().getKappa0();
    previous.put(SlfiCmLemaitreChaboche.KAPPA, k0);

    cv.put(SlfiCmLemaitreChaboche.EQUIVALENT_STRAIN, 0.0);
    cv.put(SlfiCmLemaitreChaboche.SDAMAGE, 0.0);
    cv.put(SlfiCmLemaitreChaboche.TDAMAGE, 0.0);
    Tensor strcv = new Tensor(2);
    cv.put(SlfiCmLemaitreChaboche.STRAIN_TENSOR, strcv);

    cv.put(SlfiCmLemaitreChaboche.LOADING_FUNCTION, 0.0); 
    cv.put(SlfiCmLemaitreChaboche.KAPPA, k0); 

    cv.put(SlfiCmLemaitreChaboche.HARDENING_SOFTENING_POTENTIAL, 0.0);

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }
  
  //@Override
  //copymethod
  public void init1(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    previous.put(SlfiCmLemaitreChaboche.EQUIVALENT_STRAIN, new Double(0.0));
    previous.put(SlfiCmLemaitreChaboche.SDAMAGE, new Double(0.0));
    previous.put(SlfiCmLemaitreChaboche.TDAMAGE, new Double(0.0));

    previous.put(SlfiCmLemaitreChaboche.HARDENING_SOFTENING_POTENTIAL, new Double(0.0));

    //previous.put(SlfiCmLemaitreChaboche.LOADING_FUNCTION, new Double(0.0)); //TESTE LIVIA ORIGINAL
    double k0 = ((LemaitreChabocheMaterial) mat).getDamageLaw().getKappa0(); //TESTE LIVIA ORIGINAL
    // previous.put(SlfiCmLemaitreChaboche.KAPPA, k0); //TESTE LIVIA

    cv.put(SlfiCmLemaitreChaboche.LOADING_FUNCTION, new LoadFunction(k0)); //livia
    
    cv.put(SlfiCmLemaitreChaboche.EQUIVALENT_STRAIN, new Double(0.0));
    cv.put(SlfiCmLemaitreChaboche.SDAMAGE, new Double(0.0));
    cv.put(SlfiCmLemaitreChaboche.TDAMAGE, new Double(0.0));
    Tensor strcv = new Tensor(2);
    cv.put(SlfiCmLemaitreChaboche.STRAIN_TENSOR, strcv);
    
    
    //cv.put(SlfiCmLemaitreChaboche.LOADING_FUNCTION, new Double(0.0)); //TESTE LIVIA ORIGINAL
    cv.put(SlfiCmLemaitreChaboche.KAPPA, k0); //TESTE LIVIA ORIGINAL //teste2
    cv.put(SlfiCmLemaitreChaboche.LOADING_FUNCTION, 0.0);
    cv.put(SlfiCmLemaitreChaboche.KAPPA, k0);

    cv.put(SlfiCmLemaitreChaboche.HARDENING_SOFTENING_POTENTIAL, 0.0);

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  @Override
  //original method
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SlfiCmLemaitreChaboche.EQUIVALENT_STRAIN, cv.get(SlfiCmLemaitreChaboche.EQUIVALENT_STRAIN));
    previous.put(SlfiCmLemaitreChaboche.SDAMAGE, cv.get(SlfiCmLemaitreChaboche.SDAMAGE));
    previous.put(SlfiCmLemaitreChaboche.TDAMAGE, cv.get(SlfiCmLemaitreChaboche.TDAMAGE));
    previous.put(SlfiCmLemaitreChaboche.LOADING_FUNCTION, cv.get(SlfiCmLemaitreChaboche.LOADING_FUNCTION)); //TESTE LIVIA ORIGINAL
    previous.put(SlfiCmLemaitreChaboche.KAPPA, cv.get(SlfiCmLemaitreChaboche.KAPPA)); //TESTE LIVIA ORIGINAL
  }
  
  //@Override
  //copymethod
  public void update1(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SlfiCmLemaitreChaboche.EQUIVALENT_STRAIN, cv.get(SlfiCmLemaitreChaboche.EQUIVALENT_STRAIN));
    previous.put(SlfiCmLemaitreChaboche.SDAMAGE, cv.get(SlfiCmLemaitreChaboche.SDAMAGE));
    previous.put(SlfiCmLemaitreChaboche.TDAMAGE, cv.get(SlfiCmLemaitreChaboche.TDAMAGE));
    //previous.put(SlfiCmLemaitreChaboche.LOADING_FUNCTION, cv.get(SlfiCmLemaitreChaboche.LOADING_FUNCTION)); //TESTE LIVIA ORIGINAL
    //previous.put(SlfiCmLemaitreChaboche.KAPPA, cv.get(SlfiCmLemaitreChaboche.KAPPA)); //TESTE LIVIA ORIGINAL
  }

}