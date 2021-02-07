package br.ufmg.dees.insane.materialmedia.material.machinelearning;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.FractureMechanicsBasedMaterials;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldMaterial;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * A class representing a material represented by a neural network
 * 
 * @author Álefe Freitas Figueiredo
 * @since Jan/2021
 */

public class NeuralNetworkMaterial extends Material {
  
  /** The fracture energy of this Material . */
  public static final String GF = "gf";

  /** The characteristic length of this Material . */
  public static final String H = "h";

  /** The Retention Coeficient . */
  public static final String BTH = "Bth";

  /** The Concrete Fc. */
  public static final String F_C = "Fc";

  /** The tension resistance limit of this Material . */
  public static final String F_T = "Ft";

  /** The compression stretch limit of this Material. */
  public static final String E_C = "ec";

  /** The tension stretch limit of this Material. */
  public static final String E_T = "et";

  // Estou copiando os métodos construtores do material FmbmCarreiraIgraffea até
  // entender como funciona e o que alterar aqui dentro

  private static final long serialVersionUID = 1L;

  public NeuralNetworkMaterial() {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(6, 1));
  }

  /**
   * The Constructor method for this class.
   * 
   * @param e0 e0
   * @param ni ni
   * @param lc lc
   * @param gf gf
   * @param fc fc
   * @param ft ft
   * @param ec ec
   * @param et et
   * @param bth bth
   */

  // Avaliar e colocar somente os parâmetros pertinentes pra definição de um
  // material (MLP treinada) como fck, E0, Gf, etc

  public NeuralNetworkMaterial(double e0, double ni, double lc, double gf, double fc, double ft, double ec, double et, double bth) {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(8));
    this.setMaterialValues(Material.ELASTICITY, e0);
    this.setMaterialValues(Material.POISSON, ni);
    this.setMaterialValues(FractureMechanicsBasedMaterials.H, lc);
    this.setMaterialValues(FractureMechanicsBasedMaterials.GF, gf);
    this.setMaterialValues(FractureMechanicsBasedMaterials.F_C, fc);
    this.setMaterialValues(FractureMechanicsBasedMaterials.F_T, ft);
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_C, ec);
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_T, et);
    this.setMaterialValues(FractureMechanicsBasedMaterials.BTH, bth);
  }
  
  @Override
  public IMatrix getPt() {
    double elasticity = 0.0;
    double poisson = 0.0;
    double g = 0.0;
    double l0 = 0.0;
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
    if (this.getMaterialValues().containsKey(PhaseFieldMaterial.LENGTH_SCALE)) {
      l0 = this.getMaterialValues(PhaseFieldMaterial.LENGTH_SCALE);
    }
    if (this.getMaterialValues().containsKey(PhaseFieldMaterial.FRACTURE_ENERGY)) {
      gf = this.getMaterialValues(PhaseFieldMaterial.FRACTURE_ENERGY);
    }
    
    /*
     * Returns the 5 x 5 matrix of material values 
     * [ E v v 0 0  0  ] 
     * [ v E v 0 0  0  ]
     * [ v v E 0 0  0  ]
     * [ 0 0 0 G 0  0  ]
     * [ 0 0 0 0 gf 0  ]
     * [ 0 0 0 0 0  l0 ] 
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
