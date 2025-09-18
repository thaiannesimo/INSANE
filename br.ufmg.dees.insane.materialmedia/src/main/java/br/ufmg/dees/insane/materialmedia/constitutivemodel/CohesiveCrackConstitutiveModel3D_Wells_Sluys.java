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

package br.ufmg.dees.insane.materialmedia.constitutivemodel;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.GFemSolid;
import br.ufmg.dees.insane.analysismodel.PlaneStrain;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.analysismodel.Solid;
import br.ufmg.dees.insane.materialmedia.material.ConcreteCohesiveCrack;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.text.DecimalFormat;
import java.util.HashMap;

/**
 * A class defining a 3D cohesive crack constitutive model.
 * @author Kelson Wolff
 * @since January 2021
 * @see G.N. Wells, L.J. Sluys,
  Three-dimensional embedded discontinuity model for brittle fracture,
  International Journal of Solids and Structures,
  Volume 38, Issue 5,
  2001,
  Pages 897-913,
  ISSN 0020-7683,
  https://doi.org/10.1016/S0020-7683(00)00029-9.
  (http://www.sciencedirect.com/science/article/pii/S0020768300000299)
 *
 */
public class CohesiveCrackConstitutiveModel3D_Wells_Sluys extends CohesiveCrackConstModel {

  private static final long serialVersionUID = 1L;
  
  /**
   * The local displacements associated with cohesive crack surfaces separation and used in physically nonlinear
   * analysis.
   */
  public static final String COHESIVE_CRACK_DISPLACEMENTS = "COHESIVE_CRACK_DISPLACEMENTS";

  /**
   * The maximum normal displacement associated with cohesive crack surfaces separation attained.
   */
  public static final String KAPPA = "KAPA";

  public static final String PROVIDED_KAPA = "PROVIDED_KAPA";

  public static final String PREVIOUS_KAPA = "PREVIOUS_KAPA";

  public static final String ISLOADING = "ISLOADING";

  public static final String ISUNLOADING = "ISUNLOADING";

  public static final String ISCLOSED = "ISCLOSED";

  public static final String HAVECHANGED = "HAVECHANGED";

  public static final String INDEX_KAPA = "INDEX_KAPA";

  public static final String MATERIAL = "MATERIAL";
  
  public static final String LOCAL_COHESIVE_FORCES = "LOCAL_COHESIVE_FORCES";
  
  /**
   * The initial crack shear stiffness used in this constitutive model. Usually a multiple/fraction of shear modulus (G)
   */
  public static final String INITIAL_CRACK_SHEAR_STIFFNESS = "dinit";
  
  /**
   * The intermediate crack shear stiffness used in this constitutive model
   */
  public static final String INTERMEDIATE_CRACK_SHEAR_STIFFNESS = "dkappa1";

  /**
   * The default constructor of this class.
   */
  public CohesiveCrackConstitutiveModel3D_Wells_Sluys() {
    // TODO Auto-generated constructor stub
  }
  
  @Override
  public boolean isCombinable(AnalysisModel a) {
    if (a instanceof Solid) {
      return true;
    }
    return false;
  }
  
  @Override
  public String getLabel() {
    return CohesiveCrackConstitutiveModel3D_Wells_Sluys.class.getSimpleName();
  }
  
  @Override
  @SuppressWarnings({ "unchecked", "rawtypes" })
  public void init(HashMap previous, HashMap cv, AnalysisModel am, Material mat) {
    try {
      this.check(am);
      this.check(mat);
    } catch (AnalysisModelNotValid e) {
      e.printStackTrace();
    } catch (MaterialNotValid e) {
      e.printStackTrace();
    }
    previous.put(CohesiveCrackConstitutiveModel3D_Wells_Sluys.COHESIVE_CRACK_DISPLACEMENTS, new IVector(3));
    previous.put(CohesiveCrackConstitutiveModel3D_Wells_Sluys.KAPPA, Double.valueOf(0));
    previous.put(CohesiveCrackConstitutiveModel3D_Wells_Sluys.ISLOADING, Boolean.valueOf(true));
    previous.put(CohesiveCrackConstitutiveModel3D_Wells_Sluys.ISUNLOADING, Boolean.valueOf(false));
    previous.put(CohesiveCrackConstitutiveModel3D_Wells_Sluys.ISCLOSED, Boolean.valueOf(false));
    previous.put(CohesiveCrackConstitutiveModel3D_Wells_Sluys.HAVECHANGED, Integer.valueOf(0));
    previous.put(CohesiveCrackConstitutiveModel3D_Wells_Sluys.LOCAL_COHESIVE_FORCES, new IVector(3));
    previous.put(CohesiveCrackConstModel.IS_TRACTION_FREE, Boolean.valueOf(false));
    cv.put(CohesiveCrackConstitutiveModel3D_Wells_Sluys.COHESIVE_CRACK_DISPLACEMENTS, new IVector(3));
    cv.put(CohesiveCrackConstitutiveModel3D_Wells_Sluys.KAPPA, Double.valueOf(0));
    cv.put(CohesiveCrackConstitutiveModel3D_Wells_Sluys.PROVIDED_KAPA, Double.valueOf(0));
    cv.put(CohesiveCrackConstitutiveModel3D_Wells_Sluys.PREVIOUS_KAPA, Double.valueOf(0)); // -1.0e15
    cv.put(CohesiveCrackConstitutiveModel3D_Wells_Sluys.INITIAL_CRACK_SHEAR_STIFFNESS, ((ConcreteCohesiveCrack) mat).getMaterialValues(CohesiveCrackConstitutiveModel3D_Wells_Sluys.INITIAL_CRACK_SHEAR_STIFFNESS));
    cv.put(CohesiveCrackConstitutiveModel3D_Wells_Sluys.INTERMEDIATE_CRACK_SHEAR_STIFFNESS, ((ConcreteCohesiveCrack) mat).getMaterialValues(CohesiveCrackConstitutiveModel3D_Wells_Sluys.INTERMEDIATE_CRACK_SHEAR_STIFFNESS));
    cv.put(CohesiveCrackConstitutiveModel3D_Wells_Sluys.ISLOADING, Boolean.valueOf(true));
    cv.put(CohesiveCrackConstitutiveModel3D_Wells_Sluys.ISUNLOADING, Boolean.valueOf(false));
    cv.put(CohesiveCrackConstitutiveModel3D_Wells_Sluys.ISCLOSED, Boolean.valueOf(false));
    cv.put(CohesiveCrackConstitutiveModel3D_Wells_Sluys.HAVECHANGED, Integer.valueOf(0));
    cv.put(CohesiveCrackConstitutiveModel3D_Wells_Sluys.LOCAL_COHESIVE_FORCES, new IVector(3));
    cv.put(CohesiveCrackConstModel.IS_TRACTION_FREE, Boolean.valueOf(false));
  }
  
  /**
   * Gets the value of load function associated with load increment. If load is increased this value is positive
   * indicating that crack surfaces are moving apart. If load is decreased this value is negative indicating that crack
   * surfaces are moving close.
   * @param e vector
   * @param cv The provided constitutive variables Map.
   */
  public void setLoadFunction(IVector e, HashMap<Object, Object> cv) {
    double providedKapa = e.getElement(0);
    double kapa = this.getKapa(cv);

    double testHistoryKapa = providedKapa - kapa;
    
    if (providedKapa < 0) {
      cv.put(CohesiveCrackConstitutiveModel3D.ISLOADING, Boolean.valueOf(false));
      cv.put(CohesiveCrackConstitutiveModel3D.ISUNLOADING, Boolean.valueOf(false));
      cv.put(CohesiveCrackConstitutiveModel3D.ISCLOSED, Boolean.valueOf(true));
      //System.out.println("THE FUNCTION INDICATES A CLOSED CRACK");
    } else if (testHistoryKapa < 0) {
      cv.put(CohesiveCrackConstitutiveModel3D.ISLOADING, Boolean.valueOf(false));
      cv.put(CohesiveCrackConstitutiveModel3D.ISUNLOADING, Boolean.valueOf(true));
      cv.put(CohesiveCrackConstitutiveModel3D.ISCLOSED, Boolean.valueOf(false));
      //System.out.println("THE FUNCTION INDICATES UNLOADING");
    } else {
      cv.put(CohesiveCrackConstitutiveModel3D.ISLOADING, Boolean.valueOf(true));
      cv.put(CohesiveCrackConstitutiveModel3D.ISUNLOADING, Boolean.valueOf(false));
      cv.put(CohesiveCrackConstitutiveModel3D.ISCLOSED, Boolean.valueOf(false));
      //System.out.println("THE FUNCTION INDICATES LOADING");
      this.setKapa(providedKapa, cv);
    }
  }

  /**
   * Sets the provided local displacements associated with cohesive crack surfaces separation in provided cv Map.
   * @param cohesiveCrackDisplacements The provided cohesive crack displacements
   * @param cv The provided constitutive variables Map.
   */
  public void setCohesiveCrackDisplacements(IVector cohesiveCrackDisplacements, HashMap<Object, Object> cv) {
    cv.put(CohesiveCrackConstitutiveModel3D_Wells_Sluys.COHESIVE_CRACK_DISPLACEMENTS, cohesiveCrackDisplacements);
  }

  /**
   * Gets the local displacements associated with cohesive crack surfaces separation.
   * @param cv The provided constitutive variables Map.
   * @return The local displacements associated with cohesive crack surfaces separation.
   */
  public IVector getCohesiveCrackDisplacements(HashMap<Object, Object> cv) {
    return (IVector) cv.get(CohesiveCrackConstitutiveModel3D_Wells_Sluys.COHESIVE_CRACK_DISPLACEMENTS);
  }

  /**
   * Sets the maximum normal displacement associated with cohesive crack surfaces separation in provided cv Map.
   * @param kapa The provided maximum value of normal crack displacement.
   * @param cv The provided constitutive variables Map.
   */
  @SuppressWarnings({ "unchecked", "rawtypes" })
  public void setKapa(double kapa, HashMap cv) {
    cv.put(CohesiveCrackConstitutiveModel3D_Wells_Sluys.KAPPA, kapa);
  }

  /**
   * Gets the maximum normal displacement associated with cohesive crack surfaces separation.
   * @param cv The provided constitutive variables Map.
   * @return The normal displacement associated with cohesive crack surfaces separation.
   */
  public double getKapa(HashMap<Object, Object> cv) {
    return (Double) cv.get(CohesiveCrackConstitutiveModel3D_Wells_Sluys.KAPPA);
  }

  /**
   * Sets the external normal displacement associated with cohesive crack surfaces separation in provided cv Map.
   * @param providedKapa The provided external value of normal crack displacement.
   * @param cv The provided constitutive variables Map.
   */
  @SuppressWarnings({ "unchecked", "rawtypes" })
  public void setProvidedKapa(double providedKapa, HashMap cv) {
    cv.put(CohesiveCrackConstitutiveModel3D_Wells_Sluys.PROVIDED_KAPA, providedKapa);
  }

  /**
   * Gets the external normal displacement associated with cohesive crack surfaces separation.
   * @param cv The provided constitutive variables Map.
   * @return The external provided displacement associated with cohesive crack surfaces separation.
   */
  public double getProvidedKapa(HashMap<Object, Object> cv) {
    return (Double) cv.get(CohesiveCrackConstitutiveModel3D_Wells_Sluys.PROVIDED_KAPA);
  }

  /**
   * Sets the external normal displacement associated with cohesive crack surfaces separation in provided cv Map.
   * @param previousKapa The provided external value of normal crack displacement.
   * @param cv The provided constitutive variables Map.
   */
  public void setPreviousKapa(double previousKapa, HashMap<Object, Object> cv) {
    cv.put(CohesiveCrackConstitutiveModel3D_Wells_Sluys.PREVIOUS_KAPA, previousKapa);
  }

  /**
   * Gets the external normal displacement associated with cohesive crack surfaces separation.
   * @param cv The provided constitutive variables Map.
   * @return The external provided displacement associated with cohesive crack surfaces separation.
   */
  public double getPreviousKapa(HashMap<Object, Object> cv) {
    return (Double) cv.get(CohesiveCrackConstitutiveModel3D_Wells_Sluys.PREVIOUS_KAPA);
  }
  
  /**
   * Gets the the initial crack shear stiffness.
   * @param cv The provided constitutive variables Map.
   * @return The initial crack shear stiffness.
   */
  public double getInitialCrackShearStiffness(HashMap<Object, Object> cv) {
    return (Double) cv.get(CohesiveCrackConstitutiveModel3D_Wells_Sluys.INITIAL_CRACK_SHEAR_STIFFNESS);
  }

  /**
   * Sets the initial crack shear stiffness in provided cv Map.
   * @param dinit The provided initial crack shear stiffness.
   * @param cv The provided constitutive variables Map.
   */
  @SuppressWarnings({ "unchecked", "rawtypes" })
  public void setInitialCrackShearStiffness(double dinit, HashMap cv) {
    cv.put(CohesiveCrackConstitutiveModel3D_Wells_Sluys.INITIAL_CRACK_SHEAR_STIFFNESS, dinit);
  }

  /**
   * Gets the the intermediate crack shear stiffness.
   * @param cv The provided constitutive variables Map.
   * @return The intermediate crack shear stiffness.
   */
  public double getIntermediateCrackShearStiffness(HashMap<Object, Object> cv) {
    return (Double) cv.get(CohesiveCrackConstitutiveModel3D_Wells_Sluys.INTERMEDIATE_CRACK_SHEAR_STIFFNESS);
  }
  
  /**
   * Sets the intermediate crack shear stiffness in provided cv Map.
   * @param dinit The provided intermediate crack shear stiffness.
   * @param cv The provided constitutive variables Map.
   */
  @SuppressWarnings({ "unchecked", "rawtypes" })
  public void setIntermediateCrackShearStiffness(double dinit, HashMap cv) {
    cv.put(CohesiveCrackConstitutiveModel3D_Wells_Sluys.INTERMEDIATE_CRACK_SHEAR_STIFFNESS, dinit);
  }

  /**
   * getIndexKapa.
   * @param cv cv
   * @return index
   */
  public int getIndexKapa(HashMap<Object, Object> cv) {
    return (Integer) cv.get(CohesiveCrackConstitutiveModel3D_Wells_Sluys.INDEX_KAPA);
  }

  /**
   * setIndexKapa.
   * @param index index
   * @param cv cv
   */
  @SuppressWarnings({ "unchecked", "rawtypes" })
  public void setIndexKapa(int index, HashMap cv) {
    cv.put(CohesiveCrackConstitutiveModel3D_Wells_Sluys.INDEX_KAPA, index);
  }

  /**
   * getMaterial.
   * @param cv cv
   * @return concrete
   */
  public ConcreteCohesiveCrack getMaterial(HashMap<Object, Object> cv) {
    return (ConcreteCohesiveCrack) cv.get(CohesiveCrackConstitutiveModel3D_Wells_Sluys.MATERIAL);
  }
  
  @Override
  public int getNumberOfPreviousVariables() {
    return 3;
  }

  @Override
  public int getNumberOfVariables() {
    return 5;
  }

  @Override
  @SuppressWarnings({ "unchecked", "rawtypes" })
  public void update(HashMap previous, HashMap vm) {
    double currentKappa = this.getKapa(vm);
    this.setPreviousKapa(currentKappa, vm);
  }
  
  /**
   * mountC.
   * @param am am
   * @param mat mat
   * @param cv cv
   * @return IMatrix C
   */
  public IMatrix mountC(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    this.setLoadFunction(e, cv);
    //this.mountDualInternalVariableVector(e, am, mat, cv, cv);
    if ((Boolean) cv.get(CohesiveCrackConstitutiveModel3D_Wells_Sluys.ISLOADING)) {
      return this.mountCt(e, am, mat, cv);
    } else if ((Boolean) cv.get(CohesiveCrackConstitutiveModel3D_Wells_Sluys.ISUNLOADING)) {
      return this.mountCs(am, mat, cv);
    } else if ((Boolean) cv.get(CohesiveCrackConstitutiveModel3D_Wells_Sluys.ISCLOSED)) {
      return this.mountCelastic(am, mat, cv);
    } else {
      return null;
    }
  }
  
  /**
   * mountCt.
   * @param e e
   * @param am am
   * @param mat mat
   * @param cv cv
   * @return IMatrix Ct
   */
  public IMatrix mountCt(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    /*double u_n = e.getElement(0);
    double providedKapa = u_n;
    double previousKapa = this.getPreviousKapa(cv);
    double function = providedKapa - previousKapa;
    if (providedKapa >= 0 && function > 0) {
      this.setKapa(providedKapa, cv);
    } */
    
    IMatrix t = new IMatrix(3, 3);
    t.setZero();
    double gf = ((ConcreteCohesiveCrack) mat).getMaterialValues(ConcreteCohesiveCrack.FRACTURE_ENERGY);
    double ft = ((ConcreteCohesiveCrack) mat).getMaterialValues(ConcreteCohesiveCrack.TENSILE_STRENGTH);
    double kappa = this.getKapa(cv);
    double dinit = this.getInitialCrackShearStiffness(cv);
    double dkappa1 = this.getIntermediateCrackShearStiffness(cv);
    // dinit is constant
    if (dinit != 0 && dkappa1 == 0) {
      dkappa1 = dinit;
    }
    double hs = 0;
    if (dinit != 0) {
      hs = -1.0 * Math.log(dkappa1 / dinit);
    } 
    double t11 = -1.0 * (Math.pow(ft, 2.0) / gf) * Math.exp(-1.0 * (ft / gf) * kappa);
    double t22 = dinit * Math.exp(hs * kappa);
    double t33 = dinit * Math.exp(hs * kappa);
    double u_s = e.getElement(1);
    double u_t = e.getElement(2);
    double t21 = -1.0 * hs * dinit * Math.exp(hs * kappa) * u_s;
    double t31 = -1.0 * hs * dinit * Math.exp(hs * kappa) * u_t;
    t.setElement(0, 0, t11);
    t.setElement(1, 1, t22);
    t.setElement(2, 2, t33);
    t.setElement(1, 0, t21);
    t.setElement(2, 0, t31);

    return t;
  }
  
  @Override
  public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    IMatrix t = new IMatrix(3, 3);
    t.setZero();
    double gf = ((ConcreteCohesiveCrack) mat).getMaterialValues(ConcreteCohesiveCrack.FRACTURE_ENERGY);
    double ft = ((ConcreteCohesiveCrack) mat).getMaterialValues(ConcreteCohesiveCrack.TENSILE_STRENGTH);
    double kappa = this.getKapa(cv);
    double dinit = this.getInitialCrackShearStiffness(cv);
    double dkappa1 = this.getIntermediateCrackShearStiffness(cv);
    // dinit is constant
    if (dinit != 0 && dkappa1 == 0) {
      dkappa1 = dinit;
    }
    double hs = 0;
    if (dinit != 0) {
      hs = -1.0 * Math.log(dkappa1 / dinit);
    }
    double t11 = (ft / kappa) * Math.exp(-ft / (gf * kappa));
    double t22 = dinit * Math.exp(hs * kappa);
    double t33 = dinit * Math.exp(hs * kappa);
    t.setElement(0, 0, t11);
    t.setElement(1, 1, t22);
    t.setElement(2, 2, t33);
    return t;
  }
  
  /**
   * mountCelastic.
   * @param am am
   * @param mat mat
   * @param cv cv
   * @return IMatrix cElastic
   */
  public IMatrix mountCelastic(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    IMatrix t = new IMatrix(3, 3);
    t.setZero();
    double a = Double.MAX_VALUE;
    double t11 = a;
    t.setElement(0, 0, t11);
    t.setElement(1, 1, t11);
    t.setElement(2, 2, t11);
    return t;
  }
  
  @Override
  public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> pr) {
    IVector t = new IVector(3);
    t.zero();

    double gf = ((ConcreteCohesiveCrack)mat).getMaterialValues(ConcreteCohesiveCrack.FRACTURE_ENERGY);
    double ft = ((ConcreteCohesiveCrack)mat).getMaterialValues(ConcreteCohesiveCrack.TENSILE_STRENGTH);
    double dinit = this.getInitialCrackShearStiffness(cv);
    double dkappa1 = this.getIntermediateCrackShearStiffness(cv);
    // dinit is constant
    if (dinit != 0 && dkappa1 == 0) {
      dkappa1 = dinit;
    }
    double hs = 0;
    if (dinit != 0) {
      hs = -1.0 * Math.log(dkappa1 / dinit);
    }
    double t1 = 0.0;
    double t2 = 0.0;
    double t3 = 0.0;
    double u_n = e.getElement(0);
    double u_s = e.getElement(1);
    double u_t = e.getElement(2);

    double providedKapa = u_n;
    double previousKapa = this.getPreviousKapa(cv);
    double function = providedKapa - previousKapa;
    if (providedKapa >= 0 && function > 0) {
      this.setKapa(providedKapa, cv);
    } 
    
    t1 = (ft) * Math.exp(-(ft / gf) * this.getKapa(cv));
    t2 = dinit * Math.exp(hs * this.getKapa(cv)) * u_s;
    t3 = dinit * Math.exp(hs * this.getKapa(cv)) * u_t;

    /*DecimalFormat exp = new DecimalFormat("0.00E00");
    String result = "";
    result += " PROV ";
    result += exp.format(providedKapa);
    result += " PREV ";
    result += exp.format(previousKapa);
    result += " KAPA ";
    result += exp.format(this.getKapa(cv));
    System.out.print(result); */

    t.setElement(0, t1);
    t.setElement(1, t2);
    t.setElement(2, t3);
    
    this.setLocalCohesiveForces(t, cv);

    return t;
  }
  
  public IVector getLocalCohesiveForces(HashMap<Object, Object> cv) {
    return (IVector) cv.get(CohesiveCrackConstitutiveModel3D_Wells_Sluys.LOCAL_COHESIVE_FORCES);
  }
  
  public void setLocalCohesiveForces(IVector localCohesiveForces, HashMap<Object, Object> cv) {
    cv.put(CohesiveCrackConstitutiveModel3D_Wells_Sluys.LOCAL_COHESIVE_FORCES, localCohesiveForces);
  }

  @Override
  public void check(AnalysisModel am) throws AnalysisModelNotValid {
    if (!(am instanceof PlaneStrain || am instanceof PlaneStress || am instanceof GFemSolid)) {
      throw new AnalysisModelNotValid(this.getLabel() + " and " + am.getLabel());
    }
  }

  @Override
  public void check(Material mat) throws MaterialNotValid {
    if (!(mat instanceof ConcreteCohesiveCrack)) {
      throw new MaterialNotValid(this.getLabel() + " and " + mat.getClass());
    }
  }

}
