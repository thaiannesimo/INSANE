package br.ufmg.dees.insane.materialmedia.constitutivemodel.filter;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.nonlocal.SlfNonLocalUnidimensionalElastoplasticConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.VonMises;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.Hardenable;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;
import java.io.Serializable;
import java.util.HashMap;

public class SlfUnidimensionalElastoplasticConstitutiveModel extends IsotropicConstitutiveModelFilter implements Serializable {
  
  private static final long serialVersionUID = 1L;

  public static final String STRAIN = "STRAIN";  
  
  public static final String STRESS = "STRESS"; 
  
  public static final String ALPHA = "ALPHA_EP";
  
  public static final String PLASTIC_STRAIN = "PLASTIC_STRAIN";
  
  public static final String HARDENING_SOFTENING_POTENTIAL = "HARDENING_SOFTENING_POTENTIAL";
  
  public static final String YIELDING = "YIELDING";
 
  public static final String KAPPA = "KAPPA";

  public static final String LOADING_FUNCTION = "LOADING_FUNCTION";
  
  public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";

  public SlfUnidimensionalElastoplasticConstitutiveModel() {
    
  }
  
  public Tensor getSecantTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    return elasticTensor;
  }

  @Override
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    double e0 = mat.getMaterialValues().get(Material.ELASTICITY);
    double ex = ((Double) cv.get(SlfUnidimensionalElastoplasticConstitutiveModel.STRAIN));
    double aux = -1.0 * e0 * ex;
    Tensor m = new Tensor(2);
    m.setElement(0, 0, aux);
    return m;
  }
  
  @Override
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    double aux = Math.signum((Double) cv.get(SlfUnidimensionalElastoplasticConstitutiveModel.STRAIN));
    Tensor n = new Tensor(2);
    n.setElement(0, 0, aux);
    return n;
  }
  
  @Override
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(0);
    // double alpha = ((IVector) cv.get(SlfepCmVonMises.ALPHA)).getElement(0);
    double hsModulus = ((Hardenable) mat).getInelasticModulus(0.0);
    h.setElement(0, 0, hsModulus);

    if (h.getElement(0, 0) != 0) {
      h.setElement(0, 0, 1.0 / h.getElement(0, 0));
    } else {
      h.setElement(0, 0, 0.0);
    }
    return h;
  }
  
  @Override
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    double ex = e.getElement(0);
    cv.put(SlfUnidimensionalElastoplasticConstitutiveModel.STRAIN, ex);
    
    // Persist the hardening softening potential
    Tensor aux = this.getHardeningSofteningPotential(am, mat, cv);
    double hspot = aux.getValue();
    cv.put(SlfiCmSimoJu.HARDENING_SOFTENING_POTENTIAL, hspot);
    
    // Computing the historical variable.
    double preMaxStrain = (Double) previous.get(SlfUnidimensionalElastoplasticConstitutiveModel.KAPPA);
    double elasticity =  mat.getMaterialValues().get(Material.ELASTICITY);
    double sy0 =  mat.getMaterialValues(YIELDING);
    double ey0 = sy0 / elasticity;
   
    if (preMaxStrain < ey0) {
      cv.put(SlfUnidimensionalElastoplasticConstitutiveModel.KAPPA, ey0);
    } else if (preMaxStrain <= ex) {
      cv.put(SlfUnidimensionalElastoplasticConstitutiveModel.KAPPA, ex);
    } else {
      cv.put(SlfUnidimensionalElastoplasticConstitutiveModel.KAPPA, preMaxStrain);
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
    double ex = (Double) cv.get(SlfNonLocalUnidimensionalElastoplasticConstitutiveModel.STRAIN);
    double elasticity =  mat.getMaterialValues().get(Material.ELASTICITY);
    double sy0 =  mat.getMaterialValues(YIELDING);
    double ey0 = sy0 / elasticity;
    double h = mat.getMaterialValues().get(VonMises.HARDENING_MODULUS);
    double sy = ((Double) cv.get(SlfUnidimensionalElastoplasticConstitutiveModel.YIELDING));
    double alpha = ((Double) cv.get(SlfUnidimensionalElastoplasticConstitutiveModel.ALPHA));
    double plasticStrain = 0.0;
    double elasticStrain = 0.0;
    double ey = ey0;
    
    double k0 = ey0;
    double kcur = (Double) cv.get(SlfUnidimensionalElastoplasticConstitutiveModel.KAPPA);
    double kprev = (Double) previous.get(SlfUnidimensionalElastoplasticConstitutiveModel.KAPPA);

    double f = ex - kcur;
    double kp = kcur - kprev;
    double fprev = ((Double) previous.get(SlfUnidimensionalElastoplasticConstitutiveModel.LOADING_FUNCTION));
    double fp = f - fprev;
    
    double curStress = 0.0;
    double prevStress = ((Tensor) previous.get(SlfUnidimensionalElastoplasticConstitutiveModel.STRESS)).getValue();
    double prevStrain = (Double) previous.get(SlfUnidimensionalElastoplasticConstitutiveModel.STRAIN);


    if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
      // Elastic behavior
      elasticStrain = ex;
      plasticStrain = 0.0;
      alpha = 0.0;
      curStress = elasticity * elasticStrain;
    } else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
      // Elastoplastic loading
      alpha = ex - ey;
      elasticStrain = (sy0 + h * alpha) / elasticity;
      plasticStrain = ex - elasticStrain;
      curStress = elasticity * elasticStrain;
    } else if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
      // Unloading
      curStress = prevStress - elasticity * (prevStrain - ex);
      sy = (Double) cv.get(SlfUnidimensionalElastoplasticConstitutiveModel.YIELDING);
      ey = (Double) cv.get(SlfUnidimensionalElastoplasticConstitutiveModel.KAPPA);
      alpha = ey - ex;
    } else if (f <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
      //Reloading
      curStress = prevStress + elasticity * (ex - prevStrain);
      sy = (Double) cv.get(SlfUnidimensionalElastoplasticConstitutiveModel.YIELDING);
      ey = (Double) cv.get(SlfUnidimensionalElastoplasticConstitutiveModel.KAPPA);
      alpha = ey - ex;
    } else {
      elasticStrain = ex;
      plasticStrain = 0.0;
      alpha = 0.0;
      curStress = elasticity * elasticStrain;
    }
    
    Tensor stressTensor = new Tensor(0);
    stressTensor.setValue(curStress);
    cv.put(SlfUnidimensionalElastoplasticConstitutiveModel.STRESS, stressTensor);
    cv.put(SlfUnidimensionalElastoplasticConstitutiveModel.LOADING_FUNCTION, f);
    cv.put(SlfUnidimensionalElastoplasticConstitutiveModel.ALPHA, alpha);
    cv.put(SlfUnidimensionalElastoplasticConstitutiveModel.PLASTIC_STRAIN, plasticStrain);
    
    // Computing the historical variable.
    double preMaxStress = (Double) previous.get(SlfUnidimensionalElastoplasticConstitutiveModel.YIELDING);
    if (preMaxStress <= curStress) {
      cv.put(SlfUnidimensionalElastoplasticConstitutiveModel.YIELDING, curStress);
    } else {
      cv.put(SlfUnidimensionalElastoplasticConstitutiveModel.YIELDING, preMaxStress);
    }

    double[] consVar = new double[3];
    consVar[0] = ex;
    consVar[1] = curStress;
    consVar[2] = (Double) cv.get(SlfUnidimensionalElastoplasticConstitutiveModel.HARDENING_SOFTENING_POTENTIAL);
    IVector aux1 = new IVector(consVar);
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, aux1);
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
    labels[1] = "Stress";
    labels[2] = "HardeningSofteningPotential";
    return labels;
  }
  
  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    previous.put(SlfUnidimensionalElastoplasticConstitutiveModel.STRAIN, new Double(0.0));
    previous.put(SlfUnidimensionalElastoplasticConstitutiveModel.EQUIVALENT_STRAIN, new Double(0.0));
    previous.put(SlfUnidimensionalElastoplasticConstitutiveModel.STRESS, new Tensor(0));
    previous.put(SlfUnidimensionalElastoplasticConstitutiveModel.ALPHA, new Double(0.0));
    previous.put(SlfUnidimensionalElastoplasticConstitutiveModel.HARDENING_SOFTENING_POTENTIAL, new Double(0.0));
    previous.put(SlfUnidimensionalElastoplasticConstitutiveModel.LOADING_FUNCTION, new Double(0.0));
    previous.put(SlfUnidimensionalElastoplasticConstitutiveModel.YIELDING, mat.getMaterialValues(YIELDING));
    previous.put(SlfUnidimensionalElastoplasticConstitutiveModel.LOADING_FUNCTION, new Double(0.0));

    cv.put(SlfUnidimensionalElastoplasticConstitutiveModel.STRAIN, new Double(0.0));
    cv.put(SlfUnidimensionalElastoplasticConstitutiveModel.EQUIVALENT_STRAIN, new Double(0.0));
    cv.put(SlfUnidimensionalElastoplasticConstitutiveModel.STRESS, new Tensor(0));
    cv.put(SlfUnidimensionalElastoplasticConstitutiveModel.YIELDING, mat.getMaterialValues(YIELDING));

    
    cv.put(SlfUnidimensionalElastoplasticConstitutiveModel.KAPPA, new Double(0.0));
    previous.put(SlfUnidimensionalElastoplasticConstitutiveModel.KAPPA, new Double(0.0));

    cv.put(SlfUnidimensionalElastoplasticConstitutiveModel.ALPHA, new Double(0.0));
    cv.put(SlfUnidimensionalElastoplasticConstitutiveModel.LOADING_FUNCTION, new Double(0.0));
    cv.put(SlfUnidimensionalElastoplasticConstitutiveModel.HARDENING_SOFTENING_POTENTIAL, new Double(0.0));

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
    
    
    previous.put("IsReinforcement", true);
    cv.put("IsReinforcement", true);
    
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SlfUnidimensionalElastoplasticConstitutiveModel.STRAIN, cv.get(SlfUnidimensionalElastoplasticConstitutiveModel.STRAIN));
    previous.put(SlfUnidimensionalElastoplasticConstitutiveModel.STRESS, cv.get(SlfUnidimensionalElastoplasticConstitutiveModel.STRESS));
    previous.put(SlfUnidimensionalElastoplasticConstitutiveModel.KAPPA, cv.get(SlfUnidimensionalElastoplasticConstitutiveModel.KAPPA));
    previous.put(SlfUnidimensionalElastoplasticConstitutiveModel.YIELDING, cv.get(SlfUnidimensionalElastoplasticConstitutiveModel.YIELDING));
    previous.put(SlfUnidimensionalElastoplasticConstitutiveModel.ALPHA, cv.get(SlfUnidimensionalElastoplasticConstitutiveModel.ALPHA));
    previous.put(SlfUnidimensionalElastoplasticConstitutiveModel.PLASTIC_STRAIN, cv.get(SlfUnidimensionalElastoplasticConstitutiveModel.PLASTIC_STRAIN));
    previous.put(SlfUnidimensionalElastoplasticConstitutiveModel.LOADING_FUNCTION, cv.get(SlfUnidimensionalElastoplasticConstitutiveModel.LOADING_FUNCTION));
    previous.put(SlfUnidimensionalElastoplasticConstitutiveModel.HARDENING_SOFTENING_POTENTIAL, cv.get(SlfUnidimensionalElastoplasticConstitutiveModel.HARDENING_SOFTENING_POTENTIAL)); ///////
    previous.put("IsReinforcement", cv.get("IsReinforcement"));
  }
  
}