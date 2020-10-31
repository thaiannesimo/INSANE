/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */

package br.ufmg.dees.insane.materialmedia.constitutivemodel.filter;

import br.ufmg.dees.insane.continuouspointmodel.ContinuousPointModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Concrete;
import br.ufmg.dees.insane.materialmedia.material.LinearPlasticIsotropic;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.Steel;
import br.ufmg.dees.insane.materialmedia.material.VonMises;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.Damageable;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a cross section decomposed framed constitutive model. '
 * 
 * @author Samuel Silva Penna
 * @since 12/05/2010
 */
public class SlfoCmSpaceFrameFilter extends SlfConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";

  public static final String STRAIN_TENSOR = "STRAIN_TENSOR";

  /** The strain of this owner used in physically nonlinear analysis. */
  public static final String STRAINS = "STRAINS";

  /** The stress of this owner used in physically nonlinear analysis. */
  public static final String STRESS_TENSOR = "STRESS_TENSOR";

  public static final String KAPPA_C = "KAPPA_C";

  public static final String KAPPA_T = "KAPPA_T";

  public static final String KAPPA_STEEL = "KAPPA_STEEL";

  public static final String IS_FIRST = "IS_FIRST";

  public static final String YIELDING = "YIELDING";

  public static final String ALPHA = "ALPHA";

  public static final String PLASTIC_STRAIN = "PLASTIC_STRAIN";
  
  public static final String LOADING_FUNCTION_C = "LOADING_FUNCTION_C";
  
  public static final String LOADING_FUNCTION_T = "LOADING_FUNCTION_T";
  
  public static final String LOADING_FUNCTION_STEEL = "LOADING_FUNCTION_STEEL";
  
  public static final String HARDENING_SOFTENING_POTENTIAL = "HARDENING_SOFTENING_POTENTIAL";

  private double tol = 0.000000001;
  

  /** Constructs this Constitutive Model. */
  public SlfoCmSpaceFrameFilter() {

  }

  /**
   * getElasticTensor.
   * 
   * @param cpm The analysis model.
   * @param mat The material model.
   * @param cv The constitutives variables.
   * @return the secant tensor.
   */
  public Tensor getElasticTensor(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticTensor = new Tensor(4);
    double e0 = 0.0;
    if (mat instanceof Steel) {
      e0 = mat.getMaterialValues(Steel.ELASTICITY);
    } else {
      e0 = mat.getMaterialValues(Material.E0);
    }
    double v = mat.getMaterialValues(Material.POISSON);
    double g0 = e0 / (2.0 * (1.0 + v));
    elasticTensor.setElement(0, 0, e0);
    elasticTensor.setElement(0, 4, g0);
    elasticTensor.setElement(0, 8, g0);
    return elasticTensor;
  }

  @Override
  public Tensor getSecantTensor(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
    Tensor secantTensor = new Tensor(4);
    double w = (Double) cv.get(SlfoCmSpaceFrameFilter.SDAMAGE);
    double e0 = 0.0;
    if (mat instanceof Steel) {
      e0 = mat.getMaterialValues(Steel.ELASTICITY);
    } else {
      e0 = mat.getMaterialValues(Material.E0);
    }
    double v = mat.getMaterialValues(Material.POISSON);
    double g0 = e0 / (2.0 * (1.0 + v));
    secantTensor.setElement(0, 0, (1.0 - w) * e0);
    secantTensor.setElement(0, 4, (1.0 - w) * g0);
    secantTensor.setElement(0, 8, (1.0 - w) * g0);
    return secantTensor;
  }

  @Override
  public Tensor getInelasticPotential(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticTensor = this.getElasticTensor(cpm, mat, cv);
    elasticTensor.scale(-1.0);
    elasticTensor.setElement(0, 4, 0.0);
    elasticTensor.setElement(0, 8, 0.0);
    Tensor strainTensor = (Tensor) cv.get(SlfoCmSpaceFrameFilter.STRAIN_TENSOR);
    Tensor m = new Tensor(elasticTensor.ijkldotkl(strainTensor));
    return m;
  }

  @Override
  public Tensor getLoadingFunctionPotential(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
    Tensor n = new Tensor(2);
    double curEqvStrain = (Double) cv.get(SlfoCmSpaceFrameFilter.EQUIVALENT_STRAIN);
    double x = 1.0 * Math.signum(curEqvStrain);
    n.setElement(0, 0, x);
    return n;
  }

  @Override
  public Tensor getHardeningSofteningPotential(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(0);
    double dwdk = (Double) cv.get(SlfoCmSpaceFrameFilter.TDAMAGE);
    h.setElement(0, 0, dwdk);
    return h;
  }

  @Override
  public void updateConstitutivesVariables(IVector e, ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    cv.put(SlfoCmSpaceFrameFilter.STRAINS, e);
    IVector strains = e;
    Tensor strainTensor = getActiveInternalVariablesTensor(strains);
    double eqvs = strainTensor.getElement(0, 0);
    cv.put(SlfoCmSpaceFrameFilter.STRAIN_TENSOR, strainTensor);
    cv.put(SlfoCmSpaceFrameFilter.EQUIVALENT_STRAIN, eqvs);
    
    
    
    this.unLoadLaw(e, null, mat, cv, previous);
  }

  /**
   * getActiveInternalVariablesTensor.
   * 
   * @param e vector
   * @return tensor
   */
  private Tensor getActiveInternalVariablesTensor(IVector e) {
    Tensor strains = new Tensor(2);
    strains.setElement(0, 0, e.getElement(0));
    strains.setElement(0, 1, e.getElement(1));
    strains.setElement(0, 2, e.getElement(2));
    strains.setElement(1, 0, e.getElement(1));
    strains.setElement(2, 0, e.getElement(2));
    return strains;
  }

  /**
   * The method computes the unload law.
   * @param e strain eigenvalues.
   * @param cpm analysis model.
   * @param mat material.
   * @param cv constitutive variables.
   * @param previous constitutive variables.
   * @throws Exception exception
   */
  protected void unLoadLaw1(IVector e, ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    double eqvs = (Double) cv.get(SlfoCmSpaceFrameFilter.EQUIVALENT_STRAIN);
    double cW1 = ((Damageable) mat).getDamage(eqvs);
    double cDW1 = ((Damageable) mat).getInelasticModulus(eqvs);
    cv.put(SlfoCmSpaceFrameFilter.SDAMAGE, cW1);
    cv.put(SlfoCmSpaceFrameFilter.TDAMAGE, cDW1);
  }
  
  protected void unLoadLaw(IVector e, ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    if (mat instanceof Concrete) {
      // Getting the KAPPA values for concrete
      double eC = ((Concrete) mat).getMaterialValues(Concrete.E_C);
      double eT = ((Concrete) mat).getMaterialValues(Concrete.E_T);
     
      boolean isFirst = (Boolean) cv.get(SlfoCmSpaceFrameFilter.IS_FIRST);
      if (isFirst) {
        cv.put(SlfoCmSpaceFrameFilter.KAPPA_T, eT);
        cv.put(SlfoCmSpaceFrameFilter.KAPPA_C, eC);
        cv.put(SlfoCmSpaceFrameFilter.LOADING_FUNCTION_C, -eC);
        cv.put(SlfoCmSpaceFrameFilter.LOADING_FUNCTION_T, -eT);
        previous.put(SlfoCmSpaceFrameFilter.KAPPA_T, eT);
        previous.put(SlfoCmSpaceFrameFilter.KAPPA_C, eC);
        cv.put(SlfoCmSpaceFrameFilter.IS_FIRST, false);
      }
            
      double curEqvS = (Double) cv.get(SlfoCmSpaceFrameFilter.EQUIVALENT_STRAIN);
      if (curEqvS > 0.0) { //tension
        double preMaxStrain = (Double) previous.get(SlfoCmSpaceFrameFilter.KAPPA_T);
        if (preMaxStrain < curEqvS) { 
          cv.put(SlfoCmSpaceFrameFilter.KAPPA_T, curEqvS);
        } else {
          cv.put(SlfoCmSpaceFrameFilter.KAPPA_T, preMaxStrain);
        }
      } else { //compression
        double preMaxStrain = (Double) previous.get(SlfoCmSpaceFrameFilter.KAPPA_C);
        if (Math.abs(curEqvS) > tol) {
          if (Math.abs(preMaxStrain) < Math.abs(curEqvS)) {
            cv.put(SlfoCmSpaceFrameFilter.KAPPA_C, Math.abs(curEqvS));
          } else {
            cv.put(SlfoCmSpaceFrameFilter.KAPPA_C, Math.abs(preMaxStrain));
          }
        }
      }
      double k0C = ((Concrete) mat).getMaterialValues(Concrete.E_C);
      double k0T = ((Concrete) mat).getMaterialValues(Concrete.E_T);
      
      double kcurC = (Double) cv.get(SlfoCmSpaceFrameFilter.KAPPA_C);
      double kprevC = (Double) previous.get(SlfoCmSpaceFrameFilter.KAPPA_C);
      double kcurT = (Double) cv.get(SlfoCmSpaceFrameFilter.KAPPA_T);
      double kprevT = (Double) previous.get(SlfoCmSpaceFrameFilter.KAPPA_T);

      double curSDamage = (Double) cv.get(SlfoCmSpaceFrameFilter.SDAMAGE);
      double curTDamage = (Double) cv.get(SlfoCmSpaceFrameFilter.TDAMAGE);
      double prevSDamage = (Double) previous.get(SlfoCmSpaceFrameFilter.SDAMAGE);

      //tension
      if (curEqvS >= 0.0) {
        double f = curEqvS - kcurT;
        double kp = kcurT - kprevT;
        double prevf = ((Double) previous.get(SlfoCmSpaceFrameFilter.LOADING_FUNCTION_T));
        double fp = f - prevf;
        if (f <= 0.0 && Math.abs(kp) < tol && fp >= 0.0 && Math.abs(kcurT - k0T) < tol) {
          // Elastic behavior
          curSDamage = ((Concrete) mat).getDamage(curEqvS);
          curTDamage = ((Concrete) mat).getInelasticModulus(curEqvS);
        } else if (Math.abs(f) < tol && kp >= 0.0 && Math.abs(fp) < tol || Math.abs(f) < tol && kp >= 0.0 && fp > 0.0) {
          // Loading with damage
          curSDamage = ((Concrete) mat).getDamage(curEqvS);
          curTDamage = ((Concrete) mat).getInelasticModulus(curEqvS);
        } else if (f <= 0.0 && Math.abs(kp) < tol && fp < 0.0) {
          // Unloading
          curSDamage = prevSDamage;
          curTDamage = 0.0;
        } else if (f <= 0.0 && Math.abs(kp) < tol && fp > 0.0 && Math.abs(kcurT - k0T) > tol) {
          // Reloading
          curSDamage = prevSDamage;
          curTDamage = 0.0;
        } else {
          //if any other load regime was identified
          System.out.println("Other");
          curSDamage = ((Concrete) mat).getDamage(curEqvS);
          curTDamage = ((Concrete) mat).getInelasticModulus(curEqvS);
        }
        cv.put(SlfoCmSpaceFrameFilter.LOADING_FUNCTION_T, f);
        cv.put(SlfoCmSpaceFrameFilter.SDAMAGE, curSDamage);
        cv.put(SlfoCmSpaceFrameFilter.TDAMAGE, curTDamage);

        double[] consVar = new double[2];
        consVar[0] = curEqvS;
        consVar[1] = curSDamage;
        IVector aux = new IVector(consVar);
        cv.put(Degeneration.CONSTITUTIVE_VARIABLES, aux);
          
      } else if (curEqvS < 0.0) {
        //compression
        double f = Math.abs(curEqvS) - kcurC;
        double kp = kcurC - kprevC;
        double prevf = ((Double) previous.get(SlfoCmSpaceFrameFilter.LOADING_FUNCTION_C));
        double fp = f - prevf;
        if (f <= 0.0 && Math.abs(kp) < tol && fp >= 0.0 && Math.abs(kcurC - k0C) < tol) {
          // Elastic behavior
          curSDamage = ((Concrete) mat).getDamage(curEqvS);
          curTDamage = ((Concrete) mat).getInelasticModulus(curEqvS);
        } else if (Math.abs(f) < tol && kp >= 0.0 && Math.abs(fp) < tol || Math.abs(f) < tol && kp >= 0.0 && fp > 0.0) {
          // Loading with damage
          curSDamage = ((Concrete) mat).getDamage(curEqvS);
          curTDamage = ((Concrete) mat).getInelasticModulus(curEqvS);
        } else if (f <= 0.0 && Math.abs(kp) < tol && fp < 0.0) {
          // Unloading
          curSDamage = prevSDamage;
          curTDamage = 0.0;
        } else if (f <= 0.0 && Math.abs(kp) < tol && fp > 0.0 && Math.abs(kcurC - k0C) > tol) {
          // Reloading
          curSDamage = prevSDamage;
          curTDamage = 0.0;
        } else {
          //if any other load regime was identified
          System.out.println("Other");
          curSDamage = ((Concrete) mat).getDamage(curEqvS);
          curTDamage = ((Concrete) mat).getInelasticModulus(curEqvS);
        }       
        cv.put(SlfoCmSpaceFrameFilter.LOADING_FUNCTION_C, f);
        cv.put(SlfoCmSpaceFrameFilter.SDAMAGE, curSDamage);
        cv.put(SlfoCmSpaceFrameFilter.TDAMAGE, curTDamage);

        double[] consVar = new double[2];
        consVar[0] = curEqvS;
        consVar[1] = curSDamage;
        IVector aux = new IVector(consVar);
        cv.put(Degeneration.CONSTITUTIVE_VARIABLES, aux);
      }
    }   else {
      // Getting the KAPPA values for steel
      double curEqvS = Math.abs((Double) cv.get(SlfoCmSpaceFrameFilter.EQUIVALENT_STRAIN));
      double preMaxStrain = (Double) previous.get(SlfoCmSpaceFrameFilter.KAPPA_STEEL);
      if (curEqvS > tol) {
        if (Math.abs(preMaxStrain) < Math.abs(curEqvS)) {
          cv.put(SlfoCmSpaceFrameFilter.KAPPA_STEEL, Math.abs(curEqvS));
        } else {
          cv.put(SlfoCmSpaceFrameFilter.KAPPA_STEEL, Math.abs(preMaxStrain));
        }
      }
      double elasticity =  mat.getMaterialValues().get(Material.ELASTICITY);
      double sy0 = Math.abs(mat.getMaterialValues(YIELDING));
      double ey0 = sy0 / elasticity;
      double sy = Math.abs(((Double) cv.get(SlfoCmSpaceFrameFilter.YIELDING)));
      double alpha = ((Double) cv.get(SlfoCmSpaceFrameFilter.ALPHA));
      double plasticStrain = 0.0;
      double elasticStrain = 0.0;
      double ey = sy / elasticity;

      
      boolean isFirst = (Boolean) cv.get(SlfoCmSpaceFrameFilter.IS_FIRST);
      if (isFirst) {
        cv.put(SlfoCmSpaceFrameFilter.KAPPA_STEEL, ey0);
        previous.put(SlfoCmSpaceFrameFilter.KAPPA_STEEL, ey0);
        previous.put(SlfoCmSpaceFrameFilter.LOADING_FUNCTION_STEEL, -ey0);
        cv.put(SlfoCmSpaceFrameFilter.IS_FIRST, false);
      }
      
      double k0 = ey0;
      double kcur = (Double) cv.get(SlfoCmSpaceFrameFilter.KAPPA_STEEL);
      double kprev = (Double) previous.get(SlfoCmSpaceFrameFilter.KAPPA_STEEL);
      
      double f = curEqvS - kcur;
      double kp = kcur - kprev;
      double prevf = ((Double) previous.get(SlfoCmSpaceFrameFilter.LOADING_FUNCTION_STEEL));
      double fp = f - prevf;
      
      double curStress = 0.0;
      double prevStress = Math.abs(((Tensor) previous.get(SlfoCmSpaceFrameFilter.STRESS_TENSOR)).getValue(1));
      double prevStrain = Math.abs((Double) previous.get(SlfoCmSpaceFrameFilter.EQUIVALENT_STRAIN));

      double curSDamage = (Double) cv.get(SlfoCmSpaceFrameFilter.SDAMAGE);
      double curTDamage = (Double) cv.get(SlfoCmSpaceFrameFilter.TDAMAGE);

      if (f <= 0.0 && Math.abs(kp) < tol && fp >= 0.0 && Math.abs(kcur - ey0) < tol) {
        // Elastic behavior
        elasticStrain = curEqvS;
        plasticStrain = 0.0;
        alpha = 0.0;
        curStress = elasticity * elasticStrain;
        curSDamage = ((LinearPlasticIsotropic) mat).getDamage(curEqvS);
        curTDamage = ((LinearPlasticIsotropic) mat).getInelasticModulus(curEqvS);
      } else if (Math.abs(f) < tol && kp >= 0.0 && Math.abs(fp) < tol || Math.abs(f) < tol && kp >= 0.0 && fp > 0.0) {
        // Elastoplastic loading 
        alpha = curEqvS - ey;
        elasticStrain = sy0 / elasticity;
        plasticStrain = curEqvS - elasticStrain;
        curStress = elasticity * elasticStrain;
        curSDamage = ((LinearPlasticIsotropic) mat).getDamage(curEqvS);
        curTDamage = ((LinearPlasticIsotropic) mat).getInelasticModulus(curEqvS);
      } else if (f <= 0.0 && Math.abs(kp) < tol && fp < 0.0) {
        // Unloading
        curStress = prevStress - elasticity * (prevStrain - curEqvS);
        sy = (Double) cv.get(SlfoCmSpaceFrameFilter.YIELDING);
        ey = (Double) cv.get(SlfoCmSpaceFrameFilter.KAPPA_STEEL);
        alpha = ey - curEqvS;
//        curSDamage = ((LinearPlasticIsotropic) mat).getDamage(curEqvS);
//        curTDamage = ((LinearPlasticIsotropic) mat).getInelasticModulus(curEqvS);
        curSDamage = (Double) previous.get(SlfoCmSpaceFrameFilter.SDAMAGE);
        curTDamage = 0.0;
        
      } else if (f <= 0.0 && Math.abs(kp) < tol && fp > 0.0 && Math.abs(kcur - ey0) > tol) {
        // Reloading
        curStress = prevStress + elasticity * (curEqvS - prevStrain);
        sy = (Double) cv.get(SlfoCmSpaceFrameFilter.YIELDING);
        ey = (Double) cv.get(SlfoCmSpaceFrameFilter.KAPPA_STEEL);
        alpha = ey - curEqvS;
//        curSDamage = ((LinearPlasticIsotropic) mat).getDamage(curEqvS);
//        curTDamage = ((LinearPlasticIsotropic) mat).getInelasticModulus(curEqvS);
        
        curSDamage = (Double)previous.get(SlfoCmSpaceFrameFilter.SDAMAGE);
        curTDamage = 0.0;
      } 
//      else {
//        elasticStrain = curEqvS;
//        plasticStrain = 0.0;
//        alpha = 0.0;
//        curStress = elasticity * elasticStrain;
//        curSDamage = ((LinearPlasticIsotropic) mat).getDamage(curEqvS);
//        curTDamage = ((LinearPlasticIsotropic) mat).getInelasticModulus(curEqvS);
//      }
      
      Tensor stressTensor = new Tensor(1);
      stressTensor.setValue(curStress);
      cv.put(SlfoCmSpaceFrameFilter.STRESS_TENSOR, stressTensor);
      cv.put(SlfoCmSpaceFrameFilter.LOADING_FUNCTION_STEEL, f);
      cv.put(SlfoCmSpaceFrameFilter.ALPHA, alpha);
      cv.put(SlfoCmSpaceFrameFilter.PLASTIC_STRAIN, plasticStrain);
      cv.put(SlfoCmSpaceFrameFilter.SDAMAGE, curSDamage);
      cv.put(SlfoCmSpaceFrameFilter.TDAMAGE, curTDamage);
      
      // Computing the historical variable.
      double preMaxStress = (Double) previous.get(SlfoCmSpaceFrameFilter.YIELDING);
      if (preMaxStress <= curStress) {
        cv.put(SlfoCmSpaceFrameFilter.YIELDING, curStress);
      } else {
        cv.put(SlfoCmSpaceFrameFilter.YIELDING, preMaxStress);
      }

      double[] consVar = new double[3];
      consVar[0] = curEqvS;
      consVar[1] = curStress;
      consVar[2] = (Double) cv.get(SlfoCmSpaceFrameFilter.HARDENING_SOFTENING_POTENTIAL);
      IVector aux = new IVector(consVar);
      cv.put(Degeneration.CONSTITUTIVE_VARIABLES, aux);
      
      
    }
  }
      


  @Override
  public int getNumberOfPreviousVariables() {
    return 6;
  }

  @Override
  public int getNumberOfVariables() {
    return 6;
  }

  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, ContinuousPointModel cpm, Material mat) {
    previous.put(SlfoCmSpaceFrameFilter.EQUIVALENT_STRAIN, 0.0);
    previous.put(SlfoCmSpaceFrameFilter.SDAMAGE, 0.0);
    previous.put(SlfoCmSpaceFrameFilter.TDAMAGE, 0.0);
    Tensor strp = new Tensor(2);
    previous.put(SlfoCmSpaceFrameFilter.STRAIN_TENSOR, strp);

    previous.put(SlfoCmSpaceFrameFilter.LOADING_FUNCTION_T, 0.0);
    previous.put(SlfoCmSpaceFrameFilter.LOADING_FUNCTION_C, 0.0);


    cv.put(SlfoCmSpaceFrameFilter.IS_FIRST, true);

    cv.put(SlfoCmSpaceFrameFilter.EQUIVALENT_STRAIN, 0.0);
    cv.put(SlfoCmSpaceFrameFilter.SDAMAGE, 0.0);
    cv.put(SlfoCmSpaceFrameFilter.TDAMAGE, 0.0);
    Tensor strcv = new Tensor(2);
    cv.put(SlfoCmSpaceFrameFilter.STRAIN_TENSOR, strcv);

    cv.put(SlfoCmSpaceFrameFilter.LOADING_FUNCTION_T, 0.0);
    cv.put(SlfoCmSpaceFrameFilter.LOADING_FUNCTION_C, 0.0);

    
    //steel
    previous.put(SlfoCmSpaceFrameFilter.LOADING_FUNCTION_STEEL, 0.0);
    previous.put(SlfoCmSpaceFrameFilter.KAPPA_STEEL, 0.0);
    previous.put(SlfoCmSpaceFrameFilter.STRESS_TENSOR, new Tensor(1));
    previous.put(SlfoCmSpaceFrameFilter.ALPHA, 0.0);
    previous.put(SlfoCmSpaceFrameFilter.YIELDING, 0.0);
    previous.put(SlfoCmSpaceFrameFilter.HARDENING_SOFTENING_POTENTIAL, 0.0);
    previous.put(SlfoCmSpaceFrameFilter.PLASTIC_STRAIN, 0.0);
    
    cv.put(SlfoCmSpaceFrameFilter.LOADING_FUNCTION_STEEL, 0.0);
    cv.put(SlfoCmSpaceFrameFilter.KAPPA_STEEL, 0.0);
    cv.put(SlfoCmSpaceFrameFilter.STRESS_TENSOR, new Tensor(1));
    cv.put(SlfoCmSpaceFrameFilter.ALPHA, 0.0);
    cv.put(SlfoCmSpaceFrameFilter.YIELDING, 0.0);
    cv.put(SlfoCmSpaceFrameFilter.HARDENING_SOFTENING_POTENTIAL, 0.0);
    cv.put(SlfoCmSpaceFrameFilter.PLASTIC_STRAIN, 0.0);
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SlfoCmSpaceFrameFilter.EQUIVALENT_STRAIN, cv.get(SlfoCmSpaceFrameFilter.EQUIVALENT_STRAIN));
    previous.put(SlfoCmSpaceFrameFilter.SDAMAGE, cv.get(SlfoCmSpaceFrameFilter.SDAMAGE));
    previous.put(SlfoCmSpaceFrameFilter.TDAMAGE, cv.get(SlfoCmSpaceFrameFilter.TDAMAGE));
    previous.put(SlfoCmSpaceFrameFilter.STRAIN_TENSOR, cv.get(SlfoCmSpaceFrameFilter.STRAIN_TENSOR));
    previous.put(SlfoCmSpaceFrameFilter.LOADING_FUNCTION_T, cv.get(SlfoCmSpaceFrameFilter.LOADING_FUNCTION_T));
    previous.put(SlfoCmSpaceFrameFilter.LOADING_FUNCTION_C, cv.get(SlfoCmSpaceFrameFilter.LOADING_FUNCTION_C));
    previous.put(SlfoCmSpaceFrameFilter.KAPPA_C, cv.get(SlfoCmSpaceFrameFilter.KAPPA_C));
    previous.put(SlfoCmSpaceFrameFilter.KAPPA_T, cv.get(SlfoCmSpaceFrameFilter.KAPPA_T));
    previous.put(SlfoCmSpaceFrameFilter.IS_FIRST, cv.get(SlfoCmSpaceFrameFilter.IS_FIRST));
    
    
    
    previous.put(SlfoCmSpaceFrameFilter.LOADING_FUNCTION_STEEL, cv.get(SlfoCmSpaceFrameFilter.LOADING_FUNCTION_STEEL));
    previous.put(SlfoCmSpaceFrameFilter.KAPPA_STEEL, cv.get(SlfoCmSpaceFrameFilter.KAPPA_STEEL));
    previous.put(SlfoCmSpaceFrameFilter.STRESS_TENSOR, cv.get(SlfoCmSpaceFrameFilter.STRESS_TENSOR));
    previous.put(SlfoCmSpaceFrameFilter.ALPHA, cv.get(SlfoCmSpaceFrameFilter.ALPHA));
    previous.put(SlfoCmSpaceFrameFilter.YIELDING, cv.get(SlfoCmSpaceFrameFilter.YIELDING));
    previous.put(SlfoCmSpaceFrameFilter.HARDENING_SOFTENING_POTENTIAL, cv.get(SlfoCmSpaceFrameFilter.HARDENING_SOFTENING_POTENTIAL));
    previous.put(SlfoCmSpaceFrameFilter.PLASTIC_STRAIN, cv.get(SlfoCmSpaceFrameFilter.PLASTIC_STRAIN));


  }

}