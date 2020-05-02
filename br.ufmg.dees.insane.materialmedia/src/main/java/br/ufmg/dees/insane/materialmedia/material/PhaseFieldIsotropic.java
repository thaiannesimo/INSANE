package br.ufmg.dees.insane.materialmedia.material;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.util.ArrayList;
import java.util.HashMap;

public class PhaseFieldIsotropic extends Material implements PhaseFieldMaterial {

  private static final long serialVersionUID = 1L;

  
  /**
   * Constructs a Phase Field Elastic Isotropic Material and sets it label to "PhaseFieldIsotropic".
   */
  public PhaseFieldIsotropic() {
    super();
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(9));
  }
  
  
  /**
   * Constructs a Phase Field Elastic Isotropic Material and sets it label to "PhaseFieldIsotropic".
   * @param elasticity The modulus of elasticity.
   * @param poisson The Poisson's ratio.
   * @param l0 The length scale parameter.
   * @param c0 The parameter C0 of the phase-field model.
   * @param gf The energy fracture.
   */
  public PhaseFieldIsotropic(double elasticity, double poisson, double l0, double c0, double gf) {
    super();
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(9));
    this.setMaterialValues(Material.ELASTICITY, elasticity);
    this.setMaterialValues(Material.POISSON, poisson);
    this.setMaterialValues(Material.SHEAR_MODULUS, this.getShearModulus());
    this.setMaterialValues(PhaseFieldMaterial.LENTH_SCALE, l0);
    this.setMaterialValues(PhaseFieldMaterial.C_0, c0);
    this.setMaterialValues(PhaseFieldMaterial.FRACTURE_ENERGY, gf);
  }
  
  /**
   * Constructs a Phase Field Elastic Isotropic Material and sets it label to "PhaseFieldIsotropic".
   * @param elasticity The modulus of elasticity.
   * @param poisson The Poisson's ratio.
   * @param shearModulus The shear modulus.
   * @param l0 The length scale parameter.
   * @param c0 The parameter C0 of the phase-field model.
   * @param gf The energy fracture.
   */
  public PhaseFieldIsotropic(double elasticity, double poisson, double shearModulus, double l0, double c0, double gf) {
    super();
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(9));
    this.setMaterialValues(Material.ELASTICITY, elasticity);
    this.setMaterialValues(Material.POISSON, poisson);
    this.setMaterialValues(PhaseFieldMaterial.LENTH_SCALE, l0);
    this.setMaterialValues(PhaseFieldMaterial.C_0, c0);
    this.setMaterialValues(PhaseFieldMaterial.FRACTURE_ENERGY, gf);
    this.setMaterialValues(Material.SHEAR_MODULUS, shearModulus);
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
  
  
  //#####VERIFICAR SE A IMPLEMENTACAO É ASSIM MESMO#####
  @Override
  public ArrayList<ConstitutiveModel> getConstitutiveModels() {
    ArrayList<ConstitutiveModel> al = new ArrayList<ConstitutiveModel>();
    
    //#####verificar#####
    //al.add(new PhaseFieldConstModel());
    return al;
  }

  @Override
  public boolean isCombinable(ConstitutiveModel constModel, AnalysisModel am) {
    
    //##VERIFICAR
    //if (constModel instanceof PhaseFieldConstModel && am instanceof PlanePhaseField) {
     // return true;
    //}
    return false;
  }

}
