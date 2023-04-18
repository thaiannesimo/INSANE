package br.ufmg.dees.insane.materialmedia.constitutivemodel.filter;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.LemaitreChabocheMaterial;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

public class SlfiCmSiDamageJ2 extends IsotropicConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";

  public static final String STRAIN_TENSOR = "STRAIN_TENSOR";

  public static final String HARDENING_SOFTENING_POTENTIAL = "HARDENING_SOFTENING_POTENTIAL";
  
  public static final String LOADING_FUNCTION = "LOADING_FUNCTION";
  
  /** Constructs this Constitutive Model. */
  public SlfiCmSiDamageJ2() {

  }

  @Override
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    Tensor strainTensor = new Tensor(((Tensor) cv.get(SlfiCmSiDamageJ2.STRAIN_TENSOR)));
    Tensor m = new Tensor(elasticTensor.ijkldotkl(strainTensor));
    m.scale(-1.0);
    return m;
  }

  @Override
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
  Tensor strainTensor = (Tensor) cv.get(SlfiCmSiDamageJ2.STRAIN_TENSOR);
  double tre = strainTensor.getValue(1, 1) + strainTensor.getValue(2, 2) + strainTensor.getValue(3, 3);

  Tensor delta = new Tensor(2);
  delta.setElement(0, 0, 1.0);
  delta.setElement(1, 1, 1.0);
  delta.setElement(2, 2, 1.0);

  Tensor e = new Tensor(2);
  for (int i = 1; i <= 3; i++) {
    for (int j = 1; j <= 3; j++) {
      double value = strainTensor.getValue(i, j) - delta.getValue(i, j) * (tre / 3.0);
      e.setValue(i, j, value);
    }
  }

  double je = 0.5 * e.ijdotij(e).getValue();

  Tensor dJeDe = e.scale(2.0);
  Tensor depsDeps = delta.ikvecjl(delta).add2(delta.ilvecjk(delta)).scale2(0.5);
  Tensor deDeps1 = delta.ijveckl(delta).scale(1.0 / 3.0);
  Tensor deDeps = depsDeps.sub3(deDeps1);

  Tensor dJeDeps = dJeDe.kldotklij(deDeps);

  Tensor n = new Tensor(2);
  if (je != 0.0 && tre != 0.0) {
    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        double value = Math.pow(2, -1) * (Math.pow(3 * je, -1 * Math.pow(2, -1))) * 3
            * dJeDeps.getValue(i, j);
        n.setValue(i, j, value);
      }
    }
  }

  return n;
  }

  @Override
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(0);
    double dwdk = ((Double) cv.get(SlfiCmSiDamageJ2.TDAMAGE));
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
  double tre = strainTensor.getSecondOrderTrace();

  Tensor delta = new Tensor(2);
  delta.setElement(0, 0, 1.0);
  delta.setElement(1, 1, 1.0);
  delta.setElement(2, 2, 1.0);

  Tensor e = new Tensor(2);
  for (int i = 1; i <= 3; i++) {
    for (int j = 1; j <= 3; j++) {
      double value = strainTensor.getValue(i, j) - delta.getValue(i, j) * (tre / 3.0);
      e.setValue(i, j, value);
    }
  }

  double je = 0.5 * e.ijdotij(e).getValue();
  double value = Math.sqrt(3*je);
  return value;
  }

  @Override
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    Tensor strainTensor = new Tensor(2);
    strainTensor.setTensor(am.getActiveInternalVariablesTensor(e));
    cv.put(SlfiCmSiDamageJ2.STRAIN_TENSOR, strainTensor);

    double eqvs = this.getEquivalentStrain(strainTensor, am, mat);
    cv.put(SlfiCmSiDamageJ2.EQUIVALENT_STRAIN, eqvs);

    // Persist the hardening softening potential
    Tensor aux = this.getHardeningSofteningPotential(am, mat, cv);
    double hspot = aux.getValue();
    cv.put(SlfiCmSiDamageJ2.HARDENING_SOFTENING_POTENTIAL, hspot);

    // Computing the historical variable.
    double preMaxStrain = (Double) previous.get(SlfiCmSiDamageJ2.KAPPA);
    double curEqvS = eqvs;
    if (preMaxStrain <= curEqvS) {
      cv.put(SlfiCmSiDamageJ2.KAPPA, curEqvS);
    } else {
      cv.put(SlfiCmSiDamageJ2.KAPPA, preMaxStrain);
    }

    this.unLoadLaw(e, am, mat, cv, previous);
    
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
  protected void unLoadLaw(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    double curEqvStrain = (Double) cv.get(SlfiCmSiDamageJ2.EQUIVALENT_STRAIN);
    double curSDamage = (Double) cv.get(SlfiCmSiDamageJ2.SDAMAGE);
    double curTDamage = (Double) cv.get(SlfiCmSiDamageJ2.TDAMAGE);
    double prevSDamage = (Double) previous.get(SlfiCmSiDamageJ2.SDAMAGE);

    double k0 = ((LemaitreChabocheMaterial) mat).getDamageLaw().getKappa0();
    double kcur = (Double) cv.get(SlfiCmSiDamageJ2.KAPPA);
    double kprev = (Double) previous.get(SlfiCmSiDamageJ2.KAPPA);

    double f = curEqvStrain - kcur;
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(SlfiCmSiDamageJ2.LOADING_FUNCTION));
    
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

    cv.put(SlfiCmSiDamageJ2.LOADING_FUNCTION, f);
    cv.put(SlfiCmSiDamageJ2.SDAMAGE, curSDamage);
    cv.put(SlfiCmSiDamageJ2.TDAMAGE, curTDamage);

    double[] consVar = new double[3];
    consVar[0] = curEqvStrain;
    consVar[1] = curSDamage;
    consVar[2] = (Double) cv.get(SlfiCmSiDamageJ2.HARDENING_SOFTENING_POTENTIAL);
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
    labels[0] = SlfiCmSiDamageJ2.EQUIVALENT_STRAIN;
    labels[1] = SlfiCmSiDamageJ2.SDAMAGE;
    labels[2] = SlfiCmSiDamageJ2.HARDENING_SOFTENING_POTENTIAL;
    return labels;
  }

  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    previous.put(SlfiCmSiDamageJ2.EQUIVALENT_STRAIN, 0.0);
    previous.put(SlfiCmSiDamageJ2.SDAMAGE, 0.0);
    previous.put(SlfiCmSiDamageJ2.TDAMAGE, 0.0);

    previous.put(SlfiCmSiDamageJ2.HARDENING_SOFTENING_POTENTIAL, 0.0);

    previous.put(SlfiCmSiDamageJ2.LOADING_FUNCTION, 0.0);
    double k0 = ((LemaitreChabocheMaterial) mat).getDamageLaw().getKappa0();
    previous.put(SlfiCmSiDamageJ2.KAPPA, k0);

    cv.put(SlfiCmSiDamageJ2.EQUIVALENT_STRAIN, 0.0);
    cv.put(SlfiCmSiDamageJ2.SDAMAGE, 0.0);
    cv.put(SlfiCmSiDamageJ2.TDAMAGE, 0.0);
    Tensor strcv = new Tensor(2);
    cv.put(SlfiCmSiDamageJ2.STRAIN_TENSOR, strcv);

    cv.put(SlfiCmSiDamageJ2.LOADING_FUNCTION, 0.0); 
    cv.put(SlfiCmSiDamageJ2.KAPPA, k0); 

    cv.put(SlfiCmSiDamageJ2.HARDENING_SOFTENING_POTENTIAL, 0.0);

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SlfiCmSiDamageJ2.EQUIVALENT_STRAIN, cv.get(SlfiCmSiDamageJ2.EQUIVALENT_STRAIN));
    previous.put(SlfiCmSiDamageJ2.SDAMAGE, cv.get(SlfiCmSiDamageJ2.SDAMAGE));
    previous.put(SlfiCmSiDamageJ2.TDAMAGE, cv.get(SlfiCmSiDamageJ2.TDAMAGE));
    previous.put(SlfiCmSiDamageJ2.LOADING_FUNCTION, cv.get(SlfiCmSiDamageJ2.LOADING_FUNCTION)); //TESTE LIVIA ORIGINAL
    previous.put(SlfiCmSiDamageJ2.KAPPA, cv.get(SlfiCmSiDamageJ2.KAPPA)); //TESTE LIVIA ORIGINAL
  }

}