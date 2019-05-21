package br.ufmg.dees.insane.materialmedia.constitutivemodel.filter;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.DamageableMaterial;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

public class SlfUnidimensionalConstitutiveModel extends IsotropicConstitutiveModelFilter implements Serializable {
  
  private static final long serialVersionUID = 1L;

  public static final String STRAIN = "STRAIN";  

  public static final String HARDENING_SOFTENING_POTENTIAL = "HARDENING_SOFTENING_POTENTIAL";

  public SlfUnidimensionalConstitutiveModel() {
    
  }
  
  @Override
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    double e0 = mat.getMaterialValues().get(Material.ELASTICITY);
    double ex = ((Double) cv.get(SlfUnidimensionalConstitutiveModel.STRAIN));
    double aux = -1.0 * e0 * ex;
    Tensor m = new Tensor(2);
    m.setElement(0, 0, aux);
    return m;
  }
  
  @Override
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    double aux = Math.signum((Double) cv.get(SlfUnidimensionalConstitutiveModel.STRAIN));
    Tensor n = new Tensor(2);
    n.setElement(0, 0, aux);
    return n;
  }
  
  @Override
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(0);
    double dwdk = ((Double) cv.get(SlfUnidimensionalConstitutiveModel.TDAMAGE));
    h.setElement(0, 0, dwdk);
    return h;
  }
  
  @Override
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    double ex = e.getElement(0);
    cv.put(SlfUnidimensionalConstitutiveModel.STRAIN, ex);

    // Persist the hardening softening potential
    Tensor aux = this.getHardeningSofteningPotential(am, mat, cv);
    double hspot = aux.getValue();
    cv.put(SlfiCmSimoJu.HARDENING_SOFTENING_POTENTIAL, hspot);

    // Computing the historical variable.
    double preMaxStrain = (Double) previous.get(SlfiCmSimoJu.KAPPA);
    double currentStrain = (Double) cv.get(SlfUnidimensionalConstitutiveModel.STRAIN);
    if (preMaxStrain <= currentStrain) {
      cv.put(SlfiCmSimoJu.KAPPA, currentStrain);
    } else {
      cv.put(SlfiCmSimoJu.KAPPA, preMaxStrain);
    }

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
  public void unLoadLaw(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {

    double k0 = ((DamageableMaterial) mat).getDamageLaw().getKappa0();
    double kcur = (Double) cv.get(SlfUnidimensionalConstitutiveModel.KAPPA);
    double kprev = (Double) previous.get(SlfUnidimensionalConstitutiveModel.KAPPA);

    double curStrain = (Double) cv.get(SlfUnidimensionalConstitutiveModel.STRAIN);
    double curSDamage = (Double) cv.get(SlfUnidimensionalConstitutiveModel.SDAMAGE);
    double curTDamage = (Double) cv.get(SlfUnidimensionalConstitutiveModel.TDAMAGE);
    double prevSDamage = (Double) previous.get(SlfUnidimensionalConstitutiveModel.SDAMAGE);

    double f = curStrain - kcur;
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(SlfUnidimensionalConstitutiveModel.LOADING_FUNCTION));
    
   
    if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
      // Elastic behavior
      curSDamage = ((DamageableMaterial) mat).getDamage(curStrain);
      curTDamage = ((DamageableMaterial) mat).getInelasticModulus(curStrain);
    } else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
      // Loading with damage
      curSDamage = ((DamageableMaterial) mat).getDamage(curStrain);
      curTDamage = ((DamageableMaterial) mat).getInelasticModulus(curStrain);
    } else if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
      // Unloading
      curSDamage = prevSDamage;
      curTDamage = 0.0;
    } else if (f <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
      // Reloading
      curSDamage = prevSDamage;
      curTDamage = 0.0;
    } else {
      curSDamage = ((DamageableMaterial) mat).getDamage(curStrain);
      curTDamage = ((DamageableMaterial) mat).getInelasticModulus(curStrain);
    }

    cv.put(SlfUnidimensionalConstitutiveModel.LOADING_FUNCTION, f);
    cv.put(SlfUnidimensionalConstitutiveModel.SDAMAGE, curSDamage);
    cv.put(SlfUnidimensionalConstitutiveModel.TDAMAGE, curTDamage);

    double[] consVar = new double[3];
    consVar[0] = curStrain;
    consVar[1] = curSDamage;
    consVar[2] = (Double) cv.get(SlfUnidimensionalConstitutiveModel.HARDENING_SOFTENING_POTENTIAL);
    IVector aux = new IVector(consVar);
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, aux);
  }
  
  public int getNumberOfPreviousVariables() {
    return 6;
  }

  public int getNumberOfVariables() {
    return 6;
  }
  
  @Override
  public String[] getConstitutiveVariablesLabels() {
    String[] labels = new String[3];
    labels[0] = "Strain";
    labels[1] = "Damage";
    labels[2] = "HardeningSofteningPotential";
    return labels;
  }
  
  @Override  
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    previous.put(SlfUnidimensionalConstitutiveModel.STRAIN, new Double(0.0));
    previous.put(SlfUnidimensionalConstitutiveModel.SDAMAGE, new Double(0.0));
    previous.put(SlfUnidimensionalConstitutiveModel.TDAMAGE, new Double(0.0));
    
    previous.put(SlfUnidimensionalConstitutiveModel.HARDENING_SOFTENING_POTENTIAL, new Double(0.0));

    previous.put(SlfUnidimensionalConstitutiveModel.LOADING_FUNCTION, new Double(0.0));
    double k0 = ((DamageableMaterial) mat).getDamageLaw().getKappa0();
    previous.put(SlfUnidimensionalConstitutiveModel.KAPPA, k0);

    cv.put(SlfUnidimensionalConstitutiveModel.STRAIN, new Double(0.0));
    cv.put(SlfUnidimensionalConstitutiveModel.SDAMAGE, new Double(0.0));
    cv.put(SlfUnidimensionalConstitutiveModel.TDAMAGE, new Double(0.0));

    cv.put(SlfiCmSimoJu.LOADING_FUNCTION, new Double(0.0));
    cv.put(SlfiCmSimoJu.KAPPA, k0);

    cv.put(SlfiCmSimoJu.HARDENING_SOFTENING_POTENTIAL, new Double(0.0));

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.DAMAGE_VALUES, new IVector(1));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SlfUnidimensionalConstitutiveModel.STRAIN, cv.get(SlfUnidimensionalConstitutiveModel.STRAIN));
    previous.put(SlfUnidimensionalConstitutiveModel.SDAMAGE, cv.get(SlfUnidimensionalConstitutiveModel.SDAMAGE));
    previous.put(SlfUnidimensionalConstitutiveModel.TDAMAGE, cv.get(SlfUnidimensionalConstitutiveModel.TDAMAGE));
    previous.put(SlfUnidimensionalConstitutiveModel.LOADING_FUNCTION, cv.get(SlfUnidimensionalConstitutiveModel.LOADING_FUNCTION));
    previous.put(SlfUnidimensionalConstitutiveModel.KAPPA, cv.get(SlfUnidimensionalConstitutiveModel.KAPPA));
    previous.put(SlfUnidimensionalConstitutiveModel.HARDENING_SOFTENING_POTENTIAL, cv.get(SlfUnidimensionalConstitutiveModel.HARDENING_SOFTENING_POTENTIAL)); ///////
  }
  
  
}