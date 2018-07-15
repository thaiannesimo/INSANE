package br.ufmg.dees.insane.materialmedia.material;

import java.util.HashMap;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

public class TempDepLinearElasticIsotropic extends LinearElasticIsotropic {

  
  private static final long serialVersionUID = 1L;

  //Arrays for the polynomials coefficients 
  double[] elasticity;
  double[] shearModulus;
  double[] poisson;
  double[] thermalCoeff;
  double[] shearFactor;
  double[] density;
  
  /**
   * The constructor of this class.
   */
  public TempDepLinearElasticIsotropic() {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(6));
    double elasticity = 1.0;
    double shearModulus = 1.0;
    double poisson = 1.0;
    double thermalCoeff = 1.0;
    double shearFactor = 1.0;
    double density = 1.0;

    this.setMaterialValues(Material.ELASTICITY, elasticity);
    this.setMaterialValues(Material.SHEAR_MODULUS, shearModulus);
    this.setMaterialValues(Material.POISSON, poisson);
    this.setMaterialValues(Material.THERMAL_COEFF, thermalCoeff);
    this.setMaterialValues(Material.SHEAR_FACTOR, shearFactor);
    this.setMaterialValues(Material.DENSITY, density);
  }
  
  /**
   * The complete constructor of this class.
   */
  public TempDepLinearElasticIsotropic (double[] elasticity, double[] shearModulus, double[] poisson, double[] thermalCoeff, double[] shearFactor, double[] density) {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(6));
    this.elasticity = elasticity;
    this.shearModulus = shearModulus;
    this.poisson = poisson;
    this.thermalCoeff = thermalCoeff;
    this.shearFactor = shearFactor;
    this.density = density;
    
    //Initialize the map using default values
    this.setMaterialValues(Material.ELASTICITY, 1.0);
    this.setMaterialValues(Material.SHEAR_MODULUS, 1.0);
    this.setMaterialValues(Material.POISSON, 1.0);
    this.setMaterialValues(Material.THERMAL_COEFF, 1.0);
    this.setMaterialValues(Material.SHEAR_FACTOR, 1.0);
    this.setMaterialValues(Material.DENSITY, 1.0); 
  }
  
  /**
   * Returns the matrix containing the secant properties of this material.
   * @param temperature The temperature on which the properties will be evaluated.
   * @return A IMatrix object containing the material secant properties at the informed temperature.
   */
  public IMatrix getPt(double temperature) {
    // Checking if the values are set
    // Some problems do not require all material attributes to be set
    // Ex.: A PlaneTruss needs only the elasticity
    
    double elast = 0.0;
    for (int i = 0; i < elasticity.length; i++) {
      elast = elast + elasticity[i] * Math.pow(temperature,i);
    }
    
    double shearmod = 0.0;
    for (int i = 0; i < shearModulus.length; i++) {
      shearmod = shearmod + shearModulus[i] * Math.pow(temperature,i);
    }
    
    double poi = 0.0;
    for (int i = 0; i < poisson.length; i++) {
      poi = poi + poisson[i] * Math.pow(temperature,i);
    }    
    
    
    double thermalc = 0.0;
    for (int i = 0; i < thermalCoeff.length; i++) {
      thermalc = thermalc + thermalCoeff[i] * Math.pow(temperature,i);
    }
    
    double shearf = 0.0;
    for (int i = 0; i < shearFactor.length; i++) {
      shearf = shearf + shearFactor[i] * Math.pow(temperature,i);
    }   
    
    double dens = 0.0;
    for (int i = 0; i < density.length; i++) {
      dens = dens + density[i] * Math.pow(temperature,i);
    }     
    
    IMatrix pt = new IMatrix(6, 6);
    pt.setElement(0, 0, elast);
    pt.setElement(0, 1, poi);
    pt.setElement(0, 2, poi);
    pt.setElement(1, 0, poi);
    pt.setElement(1, 1, elast);
    pt.setElement(1, 2, poi);
    pt.setElement(2, 0, poi);
    pt.setElement(2, 1, poi);
    pt.setElement(2, 2, elast);
    pt.setElement(3, 3, shearmod);
    pt.setElement(4, 4, shearmod);
    pt.setElement(5, 5, shearmod);
    pt.setElement(3, 4, shearf);
    pt.setElement(3, 5, shearf);
    pt.setElement(4, 3, shearf);
    pt.setElement(4, 5, shearf);
    pt.setElement(5, 3, shearf);
    pt.setElement(5, 4, shearf);
    return pt;    
    
    
  }
  
  
  
  
}
