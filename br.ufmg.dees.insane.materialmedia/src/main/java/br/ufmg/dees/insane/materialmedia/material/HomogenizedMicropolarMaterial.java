package br.ufmg.dees.insane.materialmedia.material;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.MicroPolarPlane;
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
    return this.constitutiveMatrix;
  }
  
  @Override
  public ArrayList<ConstitutiveModel> getConstitutiveModels() {
    ArrayList<ConstitutiveModel> al = new ArrayList<ConstitutiveModel>();
    al.add(new LinearElasticConstModel());
    return al;
  }

  @Override
  public boolean isCombinable(ConstitutiveModel cm, AnalysisModel am) {
    if (cm instanceof LinearElasticConstModel && am instanceof MicroPolarPlane) {
      return true;
    }
    return false;
  }

}
