package br.ufmg.dees.insane.materialmedia.material;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.MicroPolarPlane;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.util.ArrayList;

public class HomogenizedMicropolarMaterial extends Material {

  private static final long serialVersionUID = 1L;
  
  public static final String C11 = "C11";
  public static final String C12 = "C12";
  public static final String C13 = "C13";
  public static final String C14 = "C14";
  public static final String C15 = "C15";
  public static final String C16 = "C16";
  
  public static final String C21 = "C21";
  public static final String C22 = "C22";
  public static final String C23 = "C23";
  public static final String C24 = "C24";
  public static final String C25 = "C25";
  public static final String C26 = "C26";
  
  public static final String C31 = "C31";
  public static final String C32 = "C32";
  public static final String C33 = "C33";
  public static final String C34 = "C34";
  public static final String C35 = "C35";
  public static final String C36 = "C36";
  
  public static final String C41 = "C41";
  public static final String C42 = "C42";
  public static final String C43 = "C43";
  public static final String C44 = "C44";
  public static final String C45 = "C45";
  public static final String C46 = "C46";
  
  public static final String C51 = "C51";
  public static final String C52 = "C52";
  public static final String C53 = "C53";
  public static final String C54 = "C54";
  public static final String C55 = "C55";
  public static final String C56 = "C56";
  
  public static final String C61 = "C61";
  public static final String C62 = "C62";
  public static final String C63 = "C63";
  public static final String C64 = "C64";
  public static final String C65 = "C65";
  public static final String C66 = "C66";
  
  
 private IMatrix constitutiveMatrix;
  

  public HomogenizedMicropolarMaterial(double c11, double c12, double c13, double c14, double c15, double c16, 
      double c21, double c22, double c23, double c24, double c25, double c26, 
      double c31, double c32, double c33, double c34, double c35, double c36,
      double c41, double c42, double c43, double c44, double c45, double c46, 
      double c51, double c52, double c53, double c54, double c55, double c56, 
      double c61, double c62, double c63, double c64, double c65, double c66) {
    
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    
    this.setMaterialValues(HomogenizedMicropolarMaterial.C11, c11);
    this.setMaterialValues(HomogenizedMicropolarMaterial.C12, c12);
    this.setMaterialValues(HomogenizedMicropolarMaterial.C13, c13);
    this.setMaterialValues(HomogenizedMicropolarMaterial.C14, c14);
    this.setMaterialValues(HomogenizedMicropolarMaterial.C15, c15);
    this.setMaterialValues(HomogenizedMicropolarMaterial.C16, c16);
    
    this.setMaterialValues(HomogenizedMicropolarMaterial.C21, c21);
    this.setMaterialValues(HomogenizedMicropolarMaterial.C22, c22);
    this.setMaterialValues(HomogenizedMicropolarMaterial.C23, c23);
    this.setMaterialValues(HomogenizedMicropolarMaterial.C24, c24);
    this.setMaterialValues(HomogenizedMicropolarMaterial.C25, c25);
    this.setMaterialValues(HomogenizedMicropolarMaterial.C26, c26);
    
    this.setMaterialValues(HomogenizedMicropolarMaterial.C31, c31);
    this.setMaterialValues(HomogenizedMicropolarMaterial.C32, c32);
    this.setMaterialValues(HomogenizedMicropolarMaterial.C33, c33);
    this.setMaterialValues(HomogenizedMicropolarMaterial.C34, c34);
    this.setMaterialValues(HomogenizedMicropolarMaterial.C35, c35);
    this.setMaterialValues(HomogenizedMicropolarMaterial.C36, c36);
    
    this.setMaterialValues(HomogenizedMicropolarMaterial.C41, c41);
    this.setMaterialValues(HomogenizedMicropolarMaterial.C42, c42);
    this.setMaterialValues(HomogenizedMicropolarMaterial.C43, c43);
    this.setMaterialValues(HomogenizedMicropolarMaterial.C44, c44);
    this.setMaterialValues(HomogenizedMicropolarMaterial.C45, c45);
    this.setMaterialValues(HomogenizedMicropolarMaterial.C46, c46);
    
    this.setMaterialValues(HomogenizedMicropolarMaterial.C51, c51);
    this.setMaterialValues(HomogenizedMicropolarMaterial.C52, c52);
    this.setMaterialValues(HomogenizedMicropolarMaterial.C53, c53);
    this.setMaterialValues(HomogenizedMicropolarMaterial.C54, c54);
    this.setMaterialValues(HomogenizedMicropolarMaterial.C55, c55);
    this.setMaterialValues(HomogenizedMicropolarMaterial.C56, c56);
    
    this.setMaterialValues(HomogenizedMicropolarMaterial.C61, c61);
    this.setMaterialValues(HomogenizedMicropolarMaterial.C62, c62);
    this.setMaterialValues(HomogenizedMicropolarMaterial.C63, c63);
    this.setMaterialValues(HomogenizedMicropolarMaterial.C64, c64);
    this.setMaterialValues(HomogenizedMicropolarMaterial.C65, c65);
    this.setMaterialValues(HomogenizedMicropolarMaterial.C66, c66);
    
    this.constitutiveMatrix = new IMatrix (6 , 6);
    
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
