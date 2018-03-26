package br.ufmg.dees.insane.materialmedia.material;

import java.util.HashMap;

/**
 * A class representing Concrete with Ingrafea tension law and Carreira compression law.
 * @author Samuel Silva Penna
 * @since 12/06/2008
 */

public class FmbmCarreiraIngraffeaForCsda extends FmbmCarreiraIngraffea {
  
  private static final long serialVersionUID = 1L;
  
  /**
   * Constructs a Concrete Carreira Material in compression and Ingraffea Material in tension for CSDA.
   */ 
  public FmbmCarreiraIngraffeaForCsda() {
    super();
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(6,1));   
  }
  
  /**
   * The Constructor method for this class.
   * @param e0 e0
   * @param ni ni
   * @param lc lc
   * @param gf gf
   * @param fc fc
   * @param ft ft
   * @param ec ec
   * @param bth bth
   * @param hie hie
   */
  public FmbmCarreiraIngraffeaForCsda(double e0, double ni, double hie, double lc, double gf, double fc, double ft, double ec, double bth) {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(9));
    this.setMaterialValues(FractureMechanicsBasedMaterials.E0, e0);
    this.setMaterialValues(Material.POISSON, ni);
    this.setMaterialValues(Material.HIE, hie);
    this.setMaterialValues(FractureMechanicsBasedMaterials.H, lc);
    this.setMaterialValues(FractureMechanicsBasedMaterials.GF, gf);
    this.setMaterialValues(FractureMechanicsBasedMaterials.F_C, fc);
    this.setMaterialValues(FractureMechanicsBasedMaterials.F_T, ft);
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_C, ec);
    this.setMaterialValues(FractureMechanicsBasedMaterials.BTH, bth);
  }
  
  protected double getPt(double e11) {
    double fc = super.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
    double ec = super.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();
    double e0 = super.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double h = super.getMaterialValues(FractureMechanicsBasedMaterials.H).doubleValue();
    double gf = super.getMaterialValues(FractureMechanicsBasedMaterials.GF).doubleValue();
    double ft = super.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    double hie = super.getMaterialValues(Material.HIE).doubleValue();
    double et = ft / e0;
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_T, et);
    double k = (h * ft) / gf;
    double x = 0.0;

    double kc;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC) == null) {
      kc = 1.0 / (1.0 - (fc / (e0 * ec)));
    } else {
      kc = this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC).doubleValue();
    }

    // Ingrafea
    if (e11 > 0.0) {

      if (Math.abs(e11 - et) <= FractureMechanicsBasedMaterials.getZero()) {
        e11 = et;
      }

      if (e11 < ft / e0) {
        x = e0;
      }
      if (e11 >= ft / e0) {
        x = -k * hie * ft * Math.exp(-k * hie * (e11 - et));
      }
    }

    // Carreira
    if (e11 < 0) {
      x = (fc * kc / ec) * (((-kc * Math.pow((-e11 / ec), kc)) / Math.pow((kc - 1.0 + Math.pow((-e11 / ec), kc)), 2.0)) + 1.0 / (kc - 1.0 + Math.pow((-e11 / ec), kc)));
    }

    if (Math.abs(e11) < FractureMechanicsBasedMaterials.getZero()) {
      x = e0;
    }

    if (Math.abs(x) < FractureMechanicsBasedMaterials.getZero()) {
      x = FractureMechanicsBasedMaterials.getZero();
    }

    return x;
  }
  
  public double getInelasticModulus(double e11) {
    double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
    double ec = this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double h = this.getMaterialValues(FractureMechanicsBasedMaterials.H).doubleValue();
    double gf = this.getMaterialValues(FractureMechanicsBasedMaterials.GF).doubleValue();
    double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    double hie = super.getMaterialValues(Material.HIE).doubleValue();
    double et = ft / e0;
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_T, et);
    double k = (h * ft) / gf;
    double x = 0.0;

    double kc;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC) == null) {
      kc = 1.0 / (1.0 - (fc / (e0 * ec)));
    } else {
      kc = this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC).doubleValue();
    }

    // Ingrafea
    if (e11 > 0.0) {

      if (Math.abs(e11 - et) <= FractureMechanicsBasedMaterials.getZero()) {
        e11 = et;
      }

      if (e11 < ft / e0) {
        x = 0.0;
      }
      if (e11 >= ft / e0) {
        x = (ft * Math.exp(-k * hie * (e11 - et))) / (e0 * (e11 * e11)) + ((k * hie * ft * Math.exp(-k * hie * (e11 - et))) / (e0 * e11));
      }
    }

    // Carreira
    if (e11 < 0) {
      x = (fc * (kc * kc) * Math.pow(((-e11) / ec), kc - 1.0)) / (e0 * (ec * ec) * Math.pow(kc - 1.0 + Math.pow((-e11) / ec, kc), 2));
    }

    if (Math.abs(e11) < FractureMechanicsBasedMaterials.getZero()) {
      x = 0.0;
    }

    if (Math.abs(x) < FractureMechanicsBasedMaterials.getZero()) {
      x = FractureMechanicsBasedMaterials.getZero();
    }

    return x;
  }

  protected double getPs(double e11) {
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double ec = this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();
    double h = this.getMaterialValues(FractureMechanicsBasedMaterials.H).doubleValue();
    double gf = this.getMaterialValues(FractureMechanicsBasedMaterials.GF).doubleValue();
    double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    double hie = super.getMaterialValues(Material.HIE).doubleValue();
    double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
    double k = (h * ft) / gf;
    double x = 0.0;
    double et = ft / e0;

    double kc;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC) == null) {
      kc = 1.0 / (1.0 - (fc / (e0 * ec)));
    } else {
      kc = this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC).doubleValue();
    }

    // tension law Ingrafea
    if (e11 > 0.0) {
      if (e11 < ft / e0) {
        x = e0;
      }
      if (e11 >= ft / e0) {
        x = (ft * Math.exp(-k * hie * (e11 - et))) / e11;
      }
    }

    // Carreira
    if (e11 < 0.0) {
      x = ((fc * kc * (-e11 / ec)) / (kc - 1.0 + Math.pow((-e11 / ec), kc))) / -e11;
    }

    if (Math.abs(e11) < FractureMechanicsBasedMaterials.getZero()) {
      x = e0;
    }

    if (Math.abs(x) < FractureMechanicsBasedMaterials.getZero()) {
      x = FractureMechanicsBasedMaterials.getZero();
    }

    return x;
  }

  public double getDamage(double e11) {
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double ec = this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();
    double h = this.getMaterialValues(FractureMechanicsBasedMaterials.H).doubleValue();
    double gf = this.getMaterialValues(FractureMechanicsBasedMaterials.GF).doubleValue();
    double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
    double hie = super.getMaterialValues(Material.HIE).doubleValue();
    double k = (h * ft) / gf;
    double x = 0.0;
    double et = ft / e0;
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_T, et);

    double kc;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC) == null) {
      kc = 1.0 / (1.0 - (fc / (e0 * ec)));
    } else {
      kc = this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC).doubleValue();
    }

    // tension law Ingrafea
    if (e11 > 0.0) {
      if (e11 < ft / e0) {
        x = 0.0;
      }
      if (e11 >= ft / e0) {
        x = 1.0 - ((1.0 / (e0 * e11)) * (ft * Math.exp(-k * hie * (e11 - et))));
      }
    }

    // Carreira
    if (e11 < 0.0) {
      x = 1.0 - (1.0 / (e0 * (-e11))) * ((fc * kc * ((-e11) / (ec))) / (kc - 1.0 + Math.pow((-e11) / ec, kc)));
    }

    if (Math.abs(e11) < FractureMechanicsBasedMaterials.getZero()) {
      x = 0.0;
    }

    if (Math.abs(x) < FractureMechanicsBasedMaterials.getZero()) {
      x = FractureMechanicsBasedMaterials.getZero();
    }

    return x;
  }
}
