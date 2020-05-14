package br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.EnergeticDegradationFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.GeometricCrackFunction;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * This class represents a Phase-Field Material.
 * @author Hugo Mouro Leão
 * @since May, 2020
 *
 */
public class PhaseFieldMaterial extends Material {

  private static final long serialVersionUID = 1L;
  
  /**
   * The length scale parameter.
   */
  public static final String LENTH_SCALE = "LENTH_SCALE";
  
  /**
   * The energy fracture.
   */
  public static final String FRACTURE_ENERGY = "FRACTURE_ENERGY";
  
  /**
   * C_0 parameter of phase-field material.
   */
  public static final String C_0 = "C_0";

  private EnergeticDegradationFunction g;
  private GeometricCrackFunction alpha;
  
  /**
   * Constructs a Phase Field Material.
   * @param elasticity The modulus of elasticity.
   * @param poisson The Poisson's ratio.
   * @param shearModulus The shear modulus.
   * @param l0 The length scale parameter.
   * @param gf The energy fracture.
   */
  public PhaseFieldMaterial(double elasticity, double poisson, double shearModulus, double l0, double gf) {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(9));
    this.setMaterialValues(Material.ELASTICITY, elasticity);
    this.setMaterialValues(Material.POISSON, poisson);
    this.setMaterialValues(PhaseFieldMaterial.LENTH_SCALE, l0);
    this.setMaterialValues(PhaseFieldMaterial.C_0, this.alpha.getC0());
    this.setMaterialValues(PhaseFieldMaterial.FRACTURE_ENERGY, gf);
    this.setMaterialValues(Material.SHEAR_MODULUS, shearModulus);
  }
  
  /**
   * Constructs a Phase Field Material.
   * @param elasticity The modulus of elasticity.
   * @param poisson The Poisson's ratio.
   * @param l0 The length scale parameter.
   * @param c0 The parameter C0 of the phase-field model.
   * @param gf The energy fracture.
   */
  public PhaseFieldMaterial(double elasticity, double poisson, double l0, double gf) {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(9));
    this.setMaterialValues(Material.ELASTICITY, elasticity);
    this.setMaterialValues(Material.POISSON, poisson);
    this.setMaterialValues(Material.SHEAR_MODULUS, this.getShearModulus());
    this.setMaterialValues(PhaseFieldMaterial.LENTH_SCALE, l0);
    this.setMaterialValues(PhaseFieldMaterial.C_0, this.alpha.getC0());
    this.setMaterialValues(PhaseFieldMaterial.FRACTURE_ENERGY, gf);
  }
  
  @Override
  public IMatrix getPt() {
    double elasticity = 0.0;
    double poisson = 0.0;
    double g = 0.0;
    double l0 = 0.0;
    double c0 = 0.0;
    double gf = 0.0;
    
    if (this.getMaterialValues().containsKey(Material.ELASTICITY)) {
      elasticity = this.getMaterialValues(Material.ELASTICITY);
    }
    if (this.getMaterialValues().containsKey(Material.POISSON)) {
      poisson = this.getMaterialValues(Material.POISSON);
    }
    if (this.getMaterialValues().containsKey(Material.SHEAR_MODULUS)) {
      g = this.getMaterialValues(Material.SHEAR_MODULUS);
    } else {
      g = this.getShearModulus();
    }
    if (this.getMaterialValues().containsKey(PhaseFieldMaterial.LENTH_SCALE)) {
      l0 = this.getMaterialValues(PhaseFieldMaterial.LENTH_SCALE);
    }
    if (this.getMaterialValues().containsKey(PhaseFieldMaterial.C_0)) {
      c0 = this.getMaterialValues(PhaseFieldMaterial.C_0);
    }
    if (this.getMaterialValues().containsKey(PhaseFieldMaterial.FRACTURE_ENERGY)) {
      gf = this.getMaterialValues(PhaseFieldMaterial.FRACTURE_ENERGY);
    }
    
    /*
     * Returns the 6 x 6 matrix of material values 
     * [ E v v 0 0  0  0 ] 
     * [ v E v 0 0  0  0 ]
     * [ v v E 0 0  0  0 ]
     * [ 0 0 0 G 0  0  0 ]
     * [ 0 0 0 0 gf 0  0 ]
     * [ 0 0 0 0 0  l0 0 ] 
     * [ 0 0 0 0 0  0  c0]
     */
    
    IMatrix pt = new IMatrix(6,6);
    pt.setElement(0, 0, elasticity);
    pt.setElement(0, 1, poisson);
    pt.setElement(0, 2, poisson);
    
    pt.setElement(1, 0, poisson);
    pt.setElement(1, 1, elasticity);
    pt.setElement(1, 2, poisson);
    
    pt.setElement(2, 0, poisson);
    pt.setElement(2, 1, poisson);
    pt.setElement(2, 2, elasticity);
    
    pt.setElement(3, 3, g);
    pt.setElement(4, 4, gf);
    pt.setElement(5, 5, l0);
    pt.setElement(6, 6, c0);

    return pt;
  }
  
  @Override
  public IMatrix getPt(IMatrix e) {
    IMatrix pt = this.getPt();
    return pt;
  }

  @Override
  public IMatrix getPs(IMatrix e) {
    IMatrix pt = this.getPt();
    return pt;
  }
  
  /**
   * Get Energetic Degradation Function of this phase-field material.
   * @return The Energetic Degradation Function.
   */
  public EnergeticDegradationFunction getG() {
    return g;
  }

  /**
   * Modify Energetic Degradation Function of this phase-field material.
   * @param g The new energetic degradation function.
   */
  public void setG(EnergeticDegradationFunction g) {
    this.g = g;
  }

  /**
   * Get Geometric Crack Function of this phase-field material.
   * @return The geometric crack function.
   */
  public GeometricCrackFunction getAlpha() {
    return alpha;
  }

  /**
   * Modify geometric crack function of this phase-field material.
   * @param alpha The new geometric crack function.
   */
  public void setAlpha(GeometricCrackFunction alpha) {
    this.alpha = alpha;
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

}
