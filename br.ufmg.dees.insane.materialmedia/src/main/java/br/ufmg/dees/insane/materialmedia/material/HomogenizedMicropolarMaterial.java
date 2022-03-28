package br.ufmg.dees.insane.materialmedia.material;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.HomogenizedMicroPolarPlaneStress;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import java.util.ArrayList;
import java.util.HashMap;

public class HomogenizedMicropolarMaterial extends Material {

  private static final long serialVersionUID = 1L;
  
  private IMatrix constitutiveMatrix;  

  
  public HomogenizedMicropolarMaterial() {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(36));
    this.constitutiveMatrix = new IMatrix(6 , 6);
  }
  
  public HomogenizedMicropolarMaterial(double c11, double c12, double c13, double c14, double c15, double c16, 
      double c21, double c22, double c23, double c24, double c25, double c26, 
      double c31, double c32, double c33, double c34, double c35, double c36,
      double c41, double c42, double c43, double c44, double c45, double c46, 
      double c51, double c52, double c53, double c54, double c55, double c56, 
      double c61, double c62, double c63, double c64, double c65, double c66) {
    
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(36));

    this.setMaterialValues(MaterialKeys.C11, c11);
    this.setMaterialValues(MaterialKeys.C12, c12);
    this.setMaterialValues(MaterialKeys.C13, c13);
    this.setMaterialValues(MaterialKeys.C14, c14);
    this.setMaterialValues(MaterialKeys.C15, c15);
    this.setMaterialValues(MaterialKeys.C16, c16);
    
    this.setMaterialValues(MaterialKeys.C21, c21);
    this.setMaterialValues(MaterialKeys.C22, c22);
    this.setMaterialValues(MaterialKeys.C23, c23);
    this.setMaterialValues(MaterialKeys.C24, c24);
    this.setMaterialValues(MaterialKeys.C25, c25);
    this.setMaterialValues(MaterialKeys.C26, c26);
    
    this.setMaterialValues(MaterialKeys.C31, c31);
    this.setMaterialValues(MaterialKeys.C32, c32);
    this.setMaterialValues(MaterialKeys.C33, c33);
    this.setMaterialValues(MaterialKeys.C34, c34);
    this.setMaterialValues(MaterialKeys.C35, c35);
    this.setMaterialValues(MaterialKeys.C36, c36);
    
    this.setMaterialValues(MaterialKeys.C41, c41);
    this.setMaterialValues(MaterialKeys.C42, c42);
    this.setMaterialValues(MaterialKeys.C43, c43);
    this.setMaterialValues(MaterialKeys.C44, c44);
    this.setMaterialValues(MaterialKeys.C45, c45);
    this.setMaterialValues(MaterialKeys.C46, c46);
    
    this.setMaterialValues(MaterialKeys.C51, c51);
    this.setMaterialValues(MaterialKeys.C52, c52);
    this.setMaterialValues(MaterialKeys.C53, c53);
    this.setMaterialValues(MaterialKeys.C54, c54);
    this.setMaterialValues(MaterialKeys.C55, c55);
    this.setMaterialValues(MaterialKeys.C56, c56);
    
    this.setMaterialValues(MaterialKeys.C61, c61);
    this.setMaterialValues(MaterialKeys.C62, c62);
    this.setMaterialValues(MaterialKeys.C63, c63);
    this.setMaterialValues(MaterialKeys.C64, c64);
    this.setMaterialValues(MaterialKeys.C65, c65);
    this.setMaterialValues(MaterialKeys.C66, c66);
    
    this.constitutiveMatrix = new IMatrix(6 , 6);
    
    constitutiveMatrix.setElement(0, 0, c11);
    constitutiveMatrix.setElement(0, 1, c12);
    constitutiveMatrix.setElement(0, 2, c13);
    constitutiveMatrix.setElement(0, 3, c14);
    constitutiveMatrix.setElement(0, 4, c15);
    constitutiveMatrix.setElement(0, 5, c16);
    
    constitutiveMatrix.setElement(1, 0, c21);
    constitutiveMatrix.setElement(1, 1, c22);
    constitutiveMatrix.setElement(1, 2, c23);
    constitutiveMatrix.setElement(1, 3, c24);
    constitutiveMatrix.setElement(1, 4, c25);
    constitutiveMatrix.setElement(1, 5, c26);
    
    constitutiveMatrix.setElement(2, 0, c31);
    constitutiveMatrix.setElement(2, 1, c32);
    constitutiveMatrix.setElement(2, 2, c33);
    constitutiveMatrix.setElement(2, 3, c34);
    constitutiveMatrix.setElement(2, 4, c35);
    constitutiveMatrix.setElement(2, 5, c36);
    
    constitutiveMatrix.setElement(3, 0, c41);
    constitutiveMatrix.setElement(3, 1, c42);
    constitutiveMatrix.setElement(3, 2, c43);
    constitutiveMatrix.setElement(3, 3, c44);
    constitutiveMatrix.setElement(3, 4, c45);
    constitutiveMatrix.setElement(3, 5, c46);
    
    constitutiveMatrix.setElement(4, 0, c51);
    constitutiveMatrix.setElement(4, 1, c52);
    constitutiveMatrix.setElement(4, 2, c53);
    constitutiveMatrix.setElement(4, 3, c54);
    constitutiveMatrix.setElement(4, 4, c55);
    constitutiveMatrix.setElement(4, 5, c56);
    
    constitutiveMatrix.setElement(5, 0, c61);
    constitutiveMatrix.setElement(5, 1, c62);
    constitutiveMatrix.setElement(5, 2, c63);
    constitutiveMatrix.setElement(5, 3, c64);
    constitutiveMatrix.setElement(5, 4, c65);
    constitutiveMatrix.setElement(5, 5, c66); 
  }

  
  public IMatrix getPt() {

    double c11 = 0.0;
    double c12 = 0.0;
    double c13 = 0.0;
    double c14 = 0.0;
    double c15 = 0.0;
    double c16 = 0.0;
    
    double c21 = 0.0;
    double c22 = 0.0;
    double c23 = 0.0;
    double c24 = 0.0;
    double c25 = 0.0;
    double c26 = 0.0;
    
    double c31 = 0.0;
    double c32 = 0.0;
    double c33 = 0.0;
    double c34 = 0.0;
    double c35 = 0.0;
    double c36 = 0.0;
    
    double c41 = 0.0;
    double c42 = 0.0;
    double c43 = 0.0;
    double c44 = 0.0;
    double c45 = 0.0;
    double c46 = 0.0;
    
    double c51 = 0.0;
    double c52 = 0.0;
    double c53 = 0.0;
    double c54 = 0.0;
    double c55 = 0.0;
    double c56 = 0.0;
    
    double c61 = 0.0;
    double c62 = 0.0;
    double c63 = 0.0;
    double c64 = 0.0;
    double c65 = 0.0;
    double c66 = 0.0;
    

    if (this.getMaterialValues().containsKey(MaterialKeys.C11)) {
      c11 = this.getMaterialValues(MaterialKeys.C11);
    }
    
    if (this.getMaterialValues().containsKey(MaterialKeys.C12)) {
      c12 = this.getMaterialValues(MaterialKeys.C12);
    }
    
    if (this.getMaterialValues().containsKey(MaterialKeys.C13)) {
      c13 = this.getMaterialValues(MaterialKeys.C13);
    }
    
    if (this.getMaterialValues().containsKey(MaterialKeys.C14)) {
      c14 = this.getMaterialValues(MaterialKeys.C14);
    }
    
    if (this.getMaterialValues().containsKey(MaterialKeys.C15)) {
      c15 = this.getMaterialValues(MaterialKeys.C15);
    }
    
    if (this.getMaterialValues().containsKey(MaterialKeys.C16)) {
      c16 = this.getMaterialValues(MaterialKeys.C16);
    }
        
    if (this.getMaterialValues().containsKey(MaterialKeys.C21)) {
      c21 = this.getMaterialValues(MaterialKeys.C21);
    }
    
    if (this.getMaterialValues().containsKey(MaterialKeys.C22)) {
      c22 = this.getMaterialValues(MaterialKeys.C22);
    }
    
    if (this.getMaterialValues().containsKey(MaterialKeys.C23)) {
      c23 = this.getMaterialValues(MaterialKeys.C23);
    }
    
    if (this.getMaterialValues().containsKey(MaterialKeys.C24)) {
      c24 = this.getMaterialValues(MaterialKeys.C24);
    }
    
    if (this.getMaterialValues().containsKey(MaterialKeys.C25)) {
      c25 = this.getMaterialValues(MaterialKeys.C25);
    }
    
    if (this.getMaterialValues().containsKey(MaterialKeys.C26)) {
      c26 = this.getMaterialValues(MaterialKeys.C26);
    }

    if (this.getMaterialValues().containsKey(MaterialKeys.C31)) {
      c31 = this.getMaterialValues(MaterialKeys.C31);
    }
    
    if (this.getMaterialValues().containsKey(MaterialKeys.C32)) {
      c32 = this.getMaterialValues(MaterialKeys.C32);
    }
    
    if (this.getMaterialValues().containsKey(MaterialKeys.C33)) {
      c33 = this.getMaterialValues(MaterialKeys.C33);
    }
    
    if (this.getMaterialValues().containsKey(MaterialKeys.C34)) {
      c34 = this.getMaterialValues(MaterialKeys.C34);
    }
    
    if (this.getMaterialValues().containsKey(MaterialKeys.C35)) {
      c35 = this.getMaterialValues(MaterialKeys.C35);
    }
    
    if (this.getMaterialValues().containsKey(MaterialKeys.C36)) {
      c36 = this.getMaterialValues(MaterialKeys.C36);
    }

    if (this.getMaterialValues().containsKey(MaterialKeys.C41)) {
      c41 = this.getMaterialValues(MaterialKeys.C41);
    }
    
    if (this.getMaterialValues().containsKey(MaterialKeys.C42)) {
      c42 = this.getMaterialValues(MaterialKeys.C42);
    }
    
    if (this.getMaterialValues().containsKey(MaterialKeys.C43)) {
      c43 = this.getMaterialValues(MaterialKeys.C43);
    }
    
    if (this.getMaterialValues().containsKey(MaterialKeys.C44)) {
      c44 = this.getMaterialValues(MaterialKeys.C44);
    }
    
    if (this.getMaterialValues().containsKey(MaterialKeys.C45)) {
      c45 = this.getMaterialValues(MaterialKeys.C45);
    }
    
    if (this.getMaterialValues().containsKey(MaterialKeys.C46)) {
      c46 = this.getMaterialValues(MaterialKeys.C46);
    }
    
    if (this.getMaterialValues().containsKey(MaterialKeys.C51)) {
      c51 = this.getMaterialValues(MaterialKeys.C51);
    }
    
    if (this.getMaterialValues().containsKey(MaterialKeys.C52)) {
      c52 = this.getMaterialValues(MaterialKeys.C52);
    }
    
    if (this.getMaterialValues().containsKey(MaterialKeys.C53)) {
      c53 = this.getMaterialValues(MaterialKeys.C53);
    }
    
    if (this.getMaterialValues().containsKey(MaterialKeys.C54)) {
      c54 = this.getMaterialValues(MaterialKeys.C54);
    }
    
    if (this.getMaterialValues().containsKey(MaterialKeys.C55)) {
      c55 = this.getMaterialValues(MaterialKeys.C55);
    }
    
    if (this.getMaterialValues().containsKey(MaterialKeys.C56)) {
      c56 = this.getMaterialValues(MaterialKeys.C56);
    }
    
    if (this.getMaterialValues().containsKey(MaterialKeys.C61)) {
      c61 = this.getMaterialValues(MaterialKeys.C61);
    }
    
    if (this.getMaterialValues().containsKey(MaterialKeys.C62)) {
      c62 = this.getMaterialValues(MaterialKeys.C62);
    }
    
    if (this.getMaterialValues().containsKey(MaterialKeys.C63)) {
      c63 = this.getMaterialValues(MaterialKeys.C63);
    }
    
    if (this.getMaterialValues().containsKey(MaterialKeys.C64)) {
      c64 = this.getMaterialValues(MaterialKeys.C64);
    }
    
    if (this.getMaterialValues().containsKey(MaterialKeys.C65)) {
      c65 = this.getMaterialValues(MaterialKeys.C65);
    }
    
    if (this.getMaterialValues().containsKey(MaterialKeys.C66)) {
      c66 = this.getMaterialValues(MaterialKeys.C66);
    }

    IMatrix pt = new IMatrix(6, 6);

    pt.setElement(0, 0, c11);
    pt.setElement(0, 1, c12);
    pt.setElement(0, 2, c13);
    pt.setElement(0, 3, c14);
    pt.setElement(0, 4, c15);
    pt.setElement(0, 5, c16);

    pt.setElement(1, 0, c21);
    pt.setElement(1, 1, c22);
    pt.setElement(1, 2, c23);
    pt.setElement(1, 3, c24);
    pt.setElement(1, 4, c25);
    pt.setElement(1, 5, c26);

    pt.setElement(2, 0, c31);
    pt.setElement(2, 1, c32);
    pt.setElement(2, 2, c33);
    pt.setElement(2, 3, c34);
    pt.setElement(2, 4, c35);
    pt.setElement(2, 5, c36);

    pt.setElement(3, 0, c41);
    pt.setElement(3, 1, c42);
    pt.setElement(3, 2, c43);
    pt.setElement(3, 3, c44);
    pt.setElement(3, 4, c45);
    pt.setElement(3, 5, c46);
    

    pt.setElement(4, 0, c51);
    pt.setElement(4, 1, c52);
    pt.setElement(4, 2, c53);
    pt.setElement(4, 3, c54);
    pt.setElement(4, 4, c55);
    pt.setElement(4, 5, c56);

    pt.setElement(5, 0, c61);
    pt.setElement(5, 1, c62);
    pt.setElement(5, 2, c63);
    pt.setElement(5, 3, c64);
    pt.setElement(5, 4, c65);
    pt.setElement(5, 5, c66);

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
    ArrayList<ConstitutiveModel> al = new ArrayList<ConstitutiveModel>();
    al.add(new LinearElasticConstModel());
    return al;
  }

  @Override
  public boolean isCombinable(ConstitutiveModel cm, AnalysisModel am) {
    if (cm instanceof LinearElasticConstModel && am instanceof HomogenizedMicroPolarPlaneStress) {
      return true;
    }
    return false;
  }

}
