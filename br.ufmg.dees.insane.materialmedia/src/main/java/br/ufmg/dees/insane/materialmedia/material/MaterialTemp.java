package br.ufmg.dees.insane.materialmedia.material;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.InelasticLaw;

import java.util.ArrayList;
import java.util.HashMap;

public class MaterialTemp extends Material {

  private static final long serialVersionUID = 1L;

  private HashMap<Double, Material> tempDependentMaterials;
  private InelasticLaw damageLaw;

  public MaterialTemp() {
    this.tempDependentMaterials = new HashMap<Double, Material>(0);
  }

  public MaterialTemp(Double temperature, Material material) {
    this.tempDependentMaterials.put(temperature, material);
  }

  public void setTempDependentMaterials(Double temperature, Material material) {
    this.tempDependentMaterials.put(temperature, material);
  }

  public void setInelasticLaw(InelasticLaw damageLaw) {
    this.damageLaw = damageLaw;
  }

  public InelasticLaw getDamageLaw() {
    return this.damageLaw;
  }

  public Material getTempDependentMaterials(Double temperature) {
    return this.tempDependentMaterials.get(temperature);
  }

  public HashMap<Double, Material> getTempDependentMaterials() {
    return this.tempDependentMaterials;
  }

  @Override
  public ArrayList<ConstitutiveModel> getConstitutiveModels() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public boolean isCombinable(ConstitutiveModel constModel, AnalysisModel am) {
    // TODO Auto-generated method stub
    return false;
  }

  public Material interpolateMaterial(double temperature) {

    Material matInterp = null;
    Material lowerTemperatureMaterial = null;
    Material higherTemperatureMaterial = null;
    Object[] keysArray = this.tempDependentMaterials.keySet().toArray();
    double[] temperaturesArray = new double[keysArray.length];

    for (int i = 0; i < keysArray.length; i++) {
      temperaturesArray[i] = (double) keysArray[i];
    }

    double lowerTemperature = temperaturesArray[0];
    double higherTemperature = temperaturesArray[0];

    for (int i = 0; i < temperaturesArray.length; i++) {
      if (temperaturesArray[i] < lowerTemperature) {
        lowerTemperature = temperaturesArray[i];
      }
     
      if (temperaturesArray[i] > higherTemperature) {
        higherTemperature = temperaturesArray[i];
      }
    }

    double lowerDifference = Math.abs(temperature - lowerTemperature);
    double higherDifference = Math.abs(temperature - higherTemperature);

    for (int i = 0; i < temperaturesArray.length; i++) {
      if (temperaturesArray[i] < temperature && (Math.abs(temperature - temperaturesArray[i]) < lowerDifference)) {
        lowerTemperature = temperaturesArray[i];
        lowerDifference = Math.abs(temperature - temperaturesArray[i]);
      }

      if (temperaturesArray[i] > temperature && (Math.abs(temperature - temperaturesArray[i]) < higherDifference)) {
        higherTemperature = temperaturesArray[i];
        higherDifference = Math.abs(temperature - temperaturesArray[i]);
      }
    }

    for (int i = 0; i < temperaturesArray.length; i++) {
      if (temperature == temperaturesArray[i]) {
        lowerTemperature = temperature;
        higherTemperature = temperature;
      }
    }

    if (temperature > higherTemperature) {
      temperature = higherTemperature;
    }

    lowerTemperatureMaterial = this.getTempDependentMaterials(lowerTemperature);
    higherTemperatureMaterial = this.getTempDependentMaterials(higherTemperature);

    matInterp = Material.createInstance("FmbmCarreiraIngraffea");
    // matInterp = Material.createInstance("FMBMCarreiraBilinear");

    matInterp.setMaterialValues(Material.POISSON,
        linearInterpolation(temperature, lowerTemperature, higherTemperature, lowerTemperatureMaterial.getMaterialValues("POISSON"), higherTemperatureMaterial.getMaterialValues("POISSON")));
    matInterp.setMaterialValues(Concrete.F_C,
        linearInterpolation(temperature, lowerTemperature, higherTemperature, lowerTemperatureMaterial.getMaterialValues(Concrete.F_C), higherTemperatureMaterial.getMaterialValues(Concrete.F_C)));
    matInterp.setMaterialValues(Concrete.F_T,
        linearInterpolation(temperature, lowerTemperature, higherTemperature, lowerTemperatureMaterial.getMaterialValues(Concrete.F_T), higherTemperatureMaterial.getMaterialValues(Concrete.F_T)));
    matInterp.setMaterialValues(Concrete.E_C,
        linearInterpolation(temperature, lowerTemperature, higherTemperature, lowerTemperatureMaterial.getMaterialValues(Concrete.E_C), higherTemperatureMaterial.getMaterialValues(Concrete.E_C)));
    matInterp.setMaterialValues(Concrete.E0,
        linearInterpolation(temperature, lowerTemperature, higherTemperature, lowerTemperatureMaterial.getMaterialValues(Concrete.E0), higherTemperatureMaterial.getMaterialValues(Concrete.E0)));
    matInterp.setMaterialValues(Concrete.GF,
        linearInterpolation(temperature, lowerTemperature, higherTemperature, lowerTemperatureMaterial.getMaterialValues(Concrete.GF), higherTemperatureMaterial.getMaterialValues(Concrete.GF)));
    matInterp.setMaterialValues(FractureMechanicsBasedMaterials.H, linearInterpolation(temperature, lowerTemperature, higherTemperature,
        lowerTemperatureMaterial.getMaterialValues(FractureMechanicsBasedMaterials.H), higherTemperatureMaterial.getMaterialValues(FractureMechanicsBasedMaterials.H)));
    matInterp.setMaterialValues(FractureMechanicsBasedMaterials.BTH, linearInterpolation(temperature, lowerTemperature, higherTemperature,
        lowerTemperatureMaterial.getMaterialValues(FractureMechanicsBasedMaterials.BTH), higherTemperatureMaterial.getMaterialValues(FractureMechanicsBasedMaterials.BTH)));

    /*
     * matInterp = Material.createInstance("FMBMCarreira");
     * 
     * matInterp.setMaterialValues(Material.POISSON,linearInterpolation(
     * temperature, lowerTemperature, higherTemperature,
     * lowerTemperatureMaterial.getMaterialValues("POISSON"),
     * higherTemperatureMaterial.getMaterialValues("POISSON")));
     * //matInterp.setMaterialValues(Concrete.F_C,linearInterpolation(
     * temperature, lowerTemperature, higherTemperature,
     * lowerTemperatureMaterial.getMaterialValues(Concrete.F_C),
     * higherTemperatureMaterial.getMaterialValues(Concrete.F_C)));
     * matInterp.setMaterialValues(FractureMechanicsBasedMaterials.F_C,
     * linearInterpolation(temperature, lowerTemperature, higherTemperature,
     * lowerTemperatureMaterial.getMaterialValues(Concrete.F_C),
     * higherTemperatureMaterial.getMaterialValues(Concrete.F_C)));
     * matInterp.setMaterialValues(Concrete.F_T,linearInterpolation(temperature,
     * lowerTemperature, higherTemperature,
     * lowerTemperatureMaterial.getMaterialValues(Concrete.F_T),
     * higherTemperatureMaterial.getMaterialValues(Concrete.F_T)));
     * matInterp.setMaterialValues(Concrete.E_C,linearInterpolation(temperature,
     * lowerTemperature, higherTemperature,
     * lowerTemperatureMaterial.getMaterialValues(Concrete.E_C),
     * higherTemperatureMaterial.getMaterialValues(Concrete.E_C)));
     * matInterp.setMaterialValues(Concrete.E_T,linearInterpolation(temperature,
     * lowerTemperature, higherTemperature,
     * lowerTemperatureMaterial.getMaterialValues(Concrete.E_T),
     * higherTemperatureMaterial.getMaterialValues(Concrete.E_T)));
     * matInterp.setMaterialValues(Concrete.E0,linearInterpolation(temperature,
     * lowerTemperature, higherTemperature,
     * lowerTemperatureMaterial.getMaterialValues(Concrete.E0),
     * higherTemperatureMaterial.getMaterialValues(Concrete.E0)));
     * matInterp.setMaterialValues(FractureMechanicsBasedMaterials.BTH,
     * linearInterpolation(temperature, lowerTemperature, higherTemperature,
     * lowerTemperatureMaterial.getMaterialValues(
     * FractureMechanicsBasedMaterials.BTH),higherTemperatureMaterial.
     * getMaterialValues(FractureMechanicsBasedMaterials.BTH)));
     */
    /*
     * matInterp = Material.createInstance("MazarsMaterial"); InelasticLaw
     * inelasticLaw = new DamageLawExponential();
     * 
     * matInterp.setMaterialValues(Material.POISSON,linearInterpolation(
     * temperature, lowerTemperature, higherTemperature,
     * lowerTemperatureMaterial.getMaterialValues("POISSON"),
     * higherTemperatureMaterial.getMaterialValues("POISSON")));
     * matInterp.setMaterialValues(Material.ELASTICITY,linearInterpolation(
     * temperature, lowerTemperature, higherTemperature,
     * lowerTemperatureMaterial.getMaterialValues(Material.ELASTICITY),
     * higherTemperatureMaterial.getMaterialValues(Material.ELASTICITY)));
     * 
     * //((DamageLawExponential) inl).setAlpha(Double.parseDouble(text));
     * 
     * ((DamageLawExponential)
     * inelasticLaw).setAlpha(linearInterpolation(temperature, lowerTemperature,
     * higherTemperature, ((DamageLawExponential) ((MazarsMaterial)
     * lowerTemperatureMaterial).getDamageLaw()).getAlpha(),((
     * DamageLawExponential) ((MazarsMaterial)
     * higherTemperatureMaterial).getDamageLaw()).getAlpha()));
     * ((DamageLawExponential)
     * inelasticLaw).setBetha(linearInterpolation(temperature, lowerTemperature,
     * higherTemperature, ((DamageLawExponential) ((MazarsMaterial)
     * lowerTemperatureMaterial).getDamageLaw()).getBetha(),((
     * DamageLawExponential) ((MazarsMaterial)
     * higherTemperatureMaterial).getDamageLaw()).getBetha()));
     * ((DamageLawExponential)
     * inelasticLaw).setKappa(linearInterpolation(temperature, lowerTemperature,
     * higherTemperature, ((DamageLawExponential) ((MazarsMaterial)
     * lowerTemperatureMaterial).getDamageLaw()).getKappa(),((
     * DamageLawExponential) ((MazarsMaterial)
     * higherTemperatureMaterial).getDamageLaw()).getKappa()));
     * ((DamageLawExponential)
     * inelasticLaw).setKappa0(linearInterpolation(temperature,
     * lowerTemperature, higherTemperature, ((DamageLawExponential)
     * ((MazarsMaterial)
     * lowerTemperatureMaterial).getDamageLaw()).getKappa0(),((
     * DamageLawExponential) ((MazarsMaterial)
     * higherTemperatureMaterial).getDamageLaw()).getKappa0()));
     * 
     * ((MazarsMaterial) matInterp).setDamageLaw(inelasticLaw);
     */
    return matInterp;

  }

  public double linearInterpolation(double temperature, double lowerTemperature, double higherTemperature, double lowerTempValue, double higherTempValue) {

    double interpolatedValue;

    if (temperature == lowerTemperature && temperature == higherTemperature) {
      interpolatedValue = lowerTempValue;
    } else {
      interpolatedValue = lowerTempValue - ((lowerTemperature - temperature) * (lowerTempValue - higherTempValue) / (lowerTemperature - higherTemperature));
    }

    return interpolatedValue;
  }

}
