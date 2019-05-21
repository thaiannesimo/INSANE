package br.ufmg.dees.insane.materialmedia.constitutivemodel.filter;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.SimoJuMaterial;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

public class SLFUnidimensoionalConstitutiveModel extends IsotropicConstitutiveModelFilter implements Serializable {
  
  private static final long serialVersionUID = 1L;

  public static final String STRAIN = "STRAIN";  

  public static final String HARDENING_SOFTENING_POTENTIAL = "HARDENING_SOFTENING_POTENTIAL";

  public SLFUnidimensoionalConstitutiveModel() {
    
  }
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    double e0 = mat.getMaterialValues().get(Material.ELASTICITY);
    double ex = ((Double) cv.get(SLFUnidimensoionalConstitutiveModel.STRAIN));
    double aux = -1.0*e0*ex;
    Tensor m = new Tensor(1,1);
    m.setElement(0, 0, aux);
    return m;
  }
  
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    double aux = Math.signum((Double) cv.get(SLFUnidimensoionalConstitutiveModel.STRAIN));
    Tensor n = new Tensor(aux);
    return n;
  }
  
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(0);
    double dwdk = ((Double) cv.get(SLFUnidimensoionalConstitutiveModel.TDAMAGE));
    h.setElement(0, 0, dwdk);
    return h;
  }
  
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    double ex = e.getElement(0);
    cv.put(SLFUnidimensoionalConstitutiveModel.STRAIN, ex);

    // Persist the hardening softening potential
    Tensor aux = this.getHardeningSofteningPotential(am, mat, cv);
    double hspot = aux.getValue();
    cv.put(SlfiCmSimoJu.HARDENING_SOFTENING_POTENTIAL, hspot);

    // Computing the historical variable.
    double preMaxStrain = (Double) previous.get(SlfiCmSimoJu.KAPPA);
    double currentStrain = (Double) cv.get(SLFUnidimensoionalConstitutiveModel.STRAIN);
    if (preMaxStrain <= currentStrain) {
      cv.put(SlfiCmSimoJu.KAPPA, currentStrain);
    } else {
      cv.put(SlfiCmSimoJu.KAPPA, preMaxStrain);
    }

    this.unLoadLaw(e, am, mat, cv, previous);
  }
  
  public void unLoadLaw(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    double currentStrain = (Double) cv.get(SLFUnidimensoionalConstitutiveModel.STRAIN);

    double k0 = ((SimoJuMaterial) mat).getDamageLaw().getKappa0();
    double kcur = (Double) cv.get(SLFUnidimensoionalConstitutiveModel.KAPPA);
    double kprev = (Double) previous.get(SLFUnidimensoionalConstitutiveModel.KAPPA);

    double f = currentStrain - kcur;
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(SLFUnidimensoionalConstitutiveModel.LOADING_FUNCTION));
    
    double curStrain = (Double) cv.get(SLFUnidimensoionalConstitutiveModel.STRAIN);
    double curSDamage = (Double) cv.get(SLFUnidimensoionalConstitutiveModel.SDAMAGE);
    double curTDamage = (Double) cv.get(SLFUnidimensoionalConstitutiveModel.TDAMAGE);
    double prevSDamage = (Double) previous.get(SLFUnidimensoionalConstitutiveModel.SDAMAGE);

    if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
      // Elastic behavior
      curSDamage = ((SimoJuMaterial) mat).getDamage(curStrain);
      curTDamage = ((SimoJuMaterial) mat).getInelasticModulus(curStrain);
    } else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
      // Loading with damage
      curSDamage = ((SimoJuMaterial) mat).getDamage(curStrain);
      curTDamage = ((SimoJuMaterial) mat).getInelasticModulus(curStrain);
    } else if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
      // Unloading
      curSDamage = prevSDamage;
      curTDamage = 0.0;
    } else if (f <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
      // Reloading
      curSDamage = prevSDamage;
      curTDamage = 0.0;
    } else {
      curSDamage = ((SimoJuMaterial) mat).getDamage(curStrain);
      curTDamage = ((SimoJuMaterial) mat).getInelasticModulus(curStrain);
    }

    cv.put(SLFUnidimensoionalConstitutiveModel.LOADING_FUNCTION, f);
    cv.put(SLFUnidimensoionalConstitutiveModel.SDAMAGE, curSDamage);
    cv.put(SLFUnidimensoionalConstitutiveModel.TDAMAGE, curTDamage);

    double[] consVar = new double[3];
    consVar[0] = curStrain;
    consVar[1] = curSDamage;
    consVar[2] = (Double) cv.get(SLFUnidimensoionalConstitutiveModel.HARDENING_SOFTENING_POTENTIAL);
    IVector aux = new IVector(consVar);
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, aux);
  }
  
  public int getNumberOfPreviousVariables() {
    return 6;
  }

  public int getNumberOfVariables() {
    return 6;
  }
  
  public String[] getConstitutiveVariablesLabels() {
    String[] labels = new String[3];
    labels[0] = "Strain";
    labels[1] = "Damage";
    labels[2] = "HardeningSofteningPotential";
    return labels;
  }
  
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    previous.put(SLFUnidimensoionalConstitutiveModel.STRAIN, new Double(0.0));
    previous.put(SLFUnidimensoionalConstitutiveModel.SDAMAGE, new Double(0.0));
    previous.put(SLFUnidimensoionalConstitutiveModel.TDAMAGE, new Double(0.0));
    
    previous.put(SLFUnidimensoionalConstitutiveModel.HARDENING_SOFTENING_POTENTIAL, new Double(0.0));

    previous.put(SLFUnidimensoionalConstitutiveModel.LOADING_FUNCTION, new Double(0.0));
    double k0 = ((SimoJuMaterial) mat).getDamageLaw().getKappa0();
    previous.put(SLFUnidimensoionalConstitutiveModel.KAPPA, k0);

    cv.put(SLFUnidimensoionalConstitutiveModel.STRAIN, new Double(0.0));
    cv.put(SLFUnidimensoionalConstitutiveModel.SDAMAGE, new Double(0.0));
    cv.put(SLFUnidimensoionalConstitutiveModel.TDAMAGE, new Double(0.0));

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
    previous.put(SLFUnidimensoionalConstitutiveModel.STRAIN, cv.get(SLFUnidimensoionalConstitutiveModel.STRAIN));
    previous.put(SLFUnidimensoionalConstitutiveModel.SDAMAGE, cv.get(SLFUnidimensoionalConstitutiveModel.SDAMAGE));
    previous.put(SLFUnidimensoionalConstitutiveModel.TDAMAGE, cv.get(SLFUnidimensoionalConstitutiveModel.TDAMAGE));
    previous.put(SLFUnidimensoionalConstitutiveModel.LOADING_FUNCTION, cv.get(SLFUnidimensoionalConstitutiveModel.LOADING_FUNCTION));
    previous.put(SLFUnidimensoionalConstitutiveModel.KAPPA, cv.get(SLFUnidimensoionalConstitutiveModel.KAPPA));
    previous.put(SLFUnidimensoionalConstitutiveModel.HARDENING_SOFTENING_POTENTIAL, cv.get(SLFUnidimensoionalConstitutiveModel.HARDENING_SOFTENING_POTENTIAL)); ///////
  }
  
  
  
}