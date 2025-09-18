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
import br.ufmg.dees.insane.analysismodel.Axisymmetric;
import br.ufmg.dees.insane.analysismodel.GFemSolid;
import br.ufmg.dees.insane.analysismodel.Line1D;
import br.ufmg.dees.insane.analysismodel.Line2D;
import br.ufmg.dees.insane.analysismodel.Line3D;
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
 * A class defining a unified 2D and 3D cohesive crack constitutive model.
 * @author Kelson Wolff
 * @since September 2020
 * @see Jan Jaśkowiec, Frans P. van der Meer,
   A consistent iterative scheme for 2D and 3D cohesive crack analysis in XFEM,
   Computers & Structures,
   Volume 136,
   2014,
   Pages 98-107,
   ISSN 0045-7949,
   https://doi.org/10.1016/j.compstruc.2014.01.029.
   (http://www.sciencedirect.com/science/article/pii/S0045794914000467)
 */
public class CohesiveCrackConstitutiveModel3D extends CohesiveCrackConstModel {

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
  
  public static final String IS_TRACTION_FREE = "IS_TRACTION_FREE";

  /**
   * The default constructor of this class.
   */
  public CohesiveCrackConstitutiveModel3D() {
    // TODO Auto-generated constructor stub
  }

  @Override
  public boolean isCombinable(AnalysisModel a) {
    if (a instanceof PlaneStrain || a instanceof PlaneStress || a instanceof Axisymmetric || a instanceof Line1D || a instanceof Line2D || a instanceof Line3D || a instanceof Solid) {
      return true;
    }
    return false;
  }
  
  @Override
  public String getLabel() {
    return CohesiveCrackConstitutiveModel3D.class.getSimpleName();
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
    previous.put(CohesiveCrackConstitutiveModel3D.COHESIVE_CRACK_DISPLACEMENTS, new IVector(2));
    previous.put(CohesiveCrackConstitutiveModel3D.KAPPA, Double.valueOf(0));
    previous.put(CohesiveCrackConstitutiveModel3D.ISLOADING, Boolean.valueOf(true));
    previous.put(CohesiveCrackConstitutiveModel3D.ISUNLOADING, Boolean.valueOf(false));
    previous.put(CohesiveCrackConstitutiveModel3D.ISCLOSED, Boolean.valueOf(false));
    previous.put(CohesiveCrackConstitutiveModel3D.HAVECHANGED, Integer.valueOf(0));
    previous.put(CohesiveCrackConstitutiveModel3D.LOCAL_COHESIVE_FORCES, new IVector(2));
    previous.put(CohesiveCrackConstitutiveModel3D.IS_TRACTION_FREE, Boolean.valueOf(false));
    cv.put(CohesiveCrackConstitutiveModel3D.COHESIVE_CRACK_DISPLACEMENTS, new IVector(2));
    cv.put(CohesiveCrackConstitutiveModel3D.KAPPA, Double.valueOf(0));
    cv.put(CohesiveCrackConstitutiveModel3D.PROVIDED_KAPA, Double.valueOf(0));
    cv.put(CohesiveCrackConstitutiveModel3D.PREVIOUS_KAPA, Double.valueOf(-1.0e15)); 
    cv.put(CohesiveCrackConstitutiveModel3D.INITIAL_CRACK_SHEAR_STIFFNESS, ((ConcreteCohesiveCrack) mat).getMaterialValues(CohesiveCrackConstitutiveModel3D.INITIAL_CRACK_SHEAR_STIFFNESS));
    cv.put(CohesiveCrackConstitutiveModel3D.INTERMEDIATE_CRACK_SHEAR_STIFFNESS, ((ConcreteCohesiveCrack) mat).getMaterialValues(CohesiveCrackConstitutiveModel3D.INTERMEDIATE_CRACK_SHEAR_STIFFNESS));
    cv.put(CohesiveCrackConstitutiveModel3D.ISLOADING, Boolean.valueOf(true));
    cv.put(CohesiveCrackConstitutiveModel3D.ISUNLOADING, Boolean.valueOf(false));
    cv.put(CohesiveCrackConstitutiveModel3D.ISCLOSED, Boolean.valueOf(false));
    cv.put(CohesiveCrackConstitutiveModel3D.HAVECHANGED, Integer.valueOf(0));
    cv.put(CohesiveCrackConstitutiveModel3D.LOCAL_COHESIVE_FORCES, new IVector(2));
    cv.put(CohesiveCrackConstitutiveModel3D.IS_TRACTION_FREE, Boolean.valueOf(false));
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
      System.out.println("THE FUNCTION INDICATES A CLOSED CRACK");
    } else if (testHistoryKapa < 0) {
      cv.put(CohesiveCrackConstitutiveModel3D.ISLOADING, Boolean.valueOf(false));
      cv.put(CohesiveCrackConstitutiveModel3D.ISUNLOADING, Boolean.valueOf(true));
      cv.put(CohesiveCrackConstitutiveModel3D.ISCLOSED, Boolean.valueOf(false));
      System.out.println("THE FUNCTION INDICATES UNLOADING");
    } else {
      cv.put(CohesiveCrackConstitutiveModel3D.ISLOADING, Boolean.valueOf(true));
      cv.put(CohesiveCrackConstitutiveModel3D.ISUNLOADING, Boolean.valueOf(false));
      cv.put(CohesiveCrackConstitutiveModel3D.ISCLOSED, Boolean.valueOf(false));
      System.out.println("THE FUNCTION INDICATES LOADING");
      this.setKapa(providedKapa, cv);
    }
  }

  /**
   * Sets the provided local displacements associated with cohesive crack surfaces separation in provided cv Map.
   * @param cohesiveCrackDisplacements The provided cohesive crack displacements
   * @param cv The provided constitutive variables Map.
   */
  public void setCohesiveCrackDisplacements(IVector cohesiveCrackDisplacements, HashMap<Object, Object> cv) {
    cv.put(CohesiveCrackConstitutiveModel3D.COHESIVE_CRACK_DISPLACEMENTS, cohesiveCrackDisplacements);
  }

  /**
   * Gets the local displacements associated with cohesive crack surfaces separation.
   * @param cv The provided constitutive variables Map.
   * @return The local displacements associated with cohesive crack surfaces separation.
   */
  public IVector getCohesiveCrackDisplacements(HashMap<Object, Object> cv) {
    return (IVector) cv.get(CohesiveCrackConstitutiveModel3D.COHESIVE_CRACK_DISPLACEMENTS);
  }

  /**
   * Sets the maximum normal displacement associated with cohesive crack surfaces separation in provided cv Map.
   * @param kapa The provided maximum value of normal crack displacement.
   * @param cv The provided constitutive variables Map.
   */
  @SuppressWarnings({ "unchecked", "rawtypes" })
  public void setKapa(double kapa, HashMap cv) {
    cv.put(CohesiveCrackConstitutiveModel3D.KAPPA, kapa);
  }

  /**
   * Gets the maximum normal displacement associated with cohesive crack surfaces separation.
   * @param cv The provided constitutive variables Map.
   * @return The normal displacement associated with cohesive crack surfaces separation.
   */
  public double getKapa(HashMap<Object, Object> cv) {
    return (Double) cv.get(CohesiveCrackConstitutiveModel3D.KAPPA);
  }

  /**
   * Sets the external normal displacement associated with cohesive crack surfaces separation in provided cv Map.
   * @param providedKapa The provided external value of normal crack displacement.
   * @param cv The provided constitutive variables Map.
   */
  @SuppressWarnings({ "unchecked", "rawtypes" })
  public void setProvidedKapa(double providedKapa, HashMap cv) {
    cv.put(CohesiveCrackConstitutiveModel3D.PROVIDED_KAPA, providedKapa);
  }

  /**
   * Gets the external normal displacement associated with cohesive crack surfaces separation.
   * @param cv The provided constitutive variables Map.
   * @return The external provided displacement associated with cohesive crack surfaces separation.
   */
  public double getProvidedKapa(HashMap<Object, Object> cv) {
    return (Double) cv.get(CohesiveCrackConstitutiveModel3D.PROVIDED_KAPA);
  }

  /**
   * Sets the external normal displacement associated with cohesive crack surfaces separation in provided cv Map.
   * @param previousKapa The provided external value of normal crack displacement.
   * @param cv The provided constitutive variables Map.
   */
  public void setPreviousKapa(double previousKapa, HashMap<Object, Object> cv) {
    cv.put(CohesiveCrackConstitutiveModel3D.PREVIOUS_KAPA, previousKapa);
  }

  /**
   * Gets the external normal displacement associated with cohesive crack surfaces separation.
   * @param cv The provided constitutive variables Map.
   * @return The external provided displacement associated with cohesive crack surfaces separation.
   */
  public double getPreviousKapa(HashMap<Object, Object> cv) {
    return (Double) cv.get(CohesiveCrackConstitutiveModel3D.PREVIOUS_KAPA);
  }

  /**
   * Sets the initial crack shear stiffness in provided cv Map.
   * @param dinit The provided initial crack shear stiffness.
   * @param cv The provided constitutive variables Map.
   */
  @SuppressWarnings({ "unchecked", "rawtypes" })
  public void setInitialCrackShearStiffness(double dinit, HashMap cv) {
    cv.put(CohesiveCrackConstitutiveModel3D.INITIAL_CRACK_SHEAR_STIFFNESS, dinit);
  }

  /**
   * Gets the the initial crack shear stiffness.
   * @param cv The provided constitutive variables Map.
   * @return The initial crack shear stiffness.
   */
  public double getInitialCrackShearStiffness(HashMap<Object, Object> cv) {
    return (Double) cv.get(CohesiveCrackConstitutiveModel3D.INITIAL_CRACK_SHEAR_STIFFNESS);
  }
  
  /**
   * Gets the the intermediate crack shear stiffness.
   * @param cv The provided constitutive variables Map.
   * @return The intermediate crack shear stiffness.
   */
  public double getIntermediateCrackShearStiffness(HashMap<Object, Object> cv) {
    return (Double) cv.get(CohesiveCrackConstitutiveModel3D.INTERMEDIATE_CRACK_SHEAR_STIFFNESS);
  }
  
  /**
   * Sets the intermediate crack shear stiffness in provided cv Map.
   * @param dinit The provided intermediate crack shear stiffness.
   * @param cv The provided constitutive variables Map.
   */
  @SuppressWarnings({ "unchecked", "rawtypes" })
  public void setIntermediateCrackShearStiffness(double dinit, HashMap cv) {
    cv.put(CohesiveCrackConstitutiveModel3D.INTERMEDIATE_CRACK_SHEAR_STIFFNESS, dinit);
  }

  /**
   * getIndexKapa.
   * @param cv cv
   * @return index
   */
  public int getIndexKapa(HashMap<Object, Object> cv) {
    return (Integer) cv.get(CohesiveCrackConstitutiveModel3D.INDEX_KAPA);
  }

  /**
   * setIndexKapa.
   * @param index index
   * @param cv cv
   */
  @SuppressWarnings({ "unchecked", "rawtypes" })
  public void setIndexKapa(int index, HashMap cv) {
    cv.put(CohesiveCrackConstitutiveModel3D.INDEX_KAPA, index);
  }

  /**
   * getMaterial.
   * @param cv cv
   * @return concrete
   */
  public ConcreteCohesiveCrack getMaterial(HashMap<Object, Object> cv) {
    return (ConcreteCohesiveCrack) cv.get(CohesiveCrackConstitutiveModel3D.MATERIAL);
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
    double currentKapa = this.getKapa(vm);
    this.setPreviousKapa(currentKapa, vm);
  }
  
  /**
   * mountC.
   * @param am am
   * @param mat mat
   * @param cv cv
   * @return IMatrix C
   */
  public IMatrix mountC(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    if ((Boolean) cv.get(CohesiveCrackConstitutiveModel3D.ISLOADING)) {
      return this.mountCt(e, am, mat, cv);
    } else if ((Boolean) cv.get(CohesiveCrackConstitutiveModel3D.ISUNLOADING)) {
      return this.mountCs(am, mat, cv);
    } else if ((Boolean) cv.get(CohesiveCrackConstitutiveModel3D.ISCLOSED)) {
      return this.mountCelastic(am, mat, cv);
    } else {
      return null;
    }
  }
  
  /**
   * mountCt.
   * @param am am
   * @param mat mat
   * @param cv cv
   * @return IMatrix Ct
   */
  public IMatrix mountCt(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    IMatrix t = new IMatrix(2, 2);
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
      hs = Math.log(dkappa1 / dinit);
    } 
    double t11 = -(Math.pow(ft, 2.0) / gf) * Math.exp(-(ft / gf) * kappa);
    double t22 = dinit * Math.exp(hs * kappa);
    double u_s = e.getElement(1);
    double t21 = hs * dinit * Math.exp(hs * kappa) * u_s;
    
    t.setElement(0, 0, t11);
    t.setElement(1, 1, t22);
    t.setElement(1, 0, t21);
    
    return t;
  }
  
  @Override
  public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    IMatrix t = new IMatrix(2, 2);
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
      hs = Math.log(dkappa1 / dinit);
    }
    double t11 = (ft / kappa) * Math.exp(-ft / (gf * kappa));
    double t22 = dinit * Math.exp(hs * kappa);
    
    t.setElement(0, 0, t11);
    t.setElement(1, 1, t22);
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
    IMatrix t = new IMatrix(2, 2);
    t.setZero();
    double a = Double.MAX_VALUE;
    double t11 = a;
    t.setElement(0, 0, t11);
    t.setElement(1, 1, t11);
    return t;
  }
  
  @Override
  public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> pr) {
    IVector t = new IVector(2);
    t.zero();

    double gf = ((ConcreteCohesiveCrack) mat).getMaterialValues(ConcreteCohesiveCrack.FRACTURE_ENERGY);
    double ft = ((ConcreteCohesiveCrack) mat).getMaterialValues(ConcreteCohesiveCrack.TENSILE_STRENGTH);
    double dinit = this.getInitialCrackShearStiffness(cv);
    double dkappa1 = this.getIntermediateCrackShearStiffness(cv);
    
    // dinit is constant
    if (dinit != 0 && dkappa1 == 0) {
      dkappa1 = dinit;
    }
    double hs = 0;
    if (dinit != 0) {
      hs = Math.log(dkappa1 / dinit);
    }
    double t11 = 0.0;
    double t22 = 0.0;
    double u_n = e.getElement(0);
    double u_s = e.getElement(1);

    double providedKapa = u_n;
    double previousKapa = this.getPreviousKapa(cv);

    double function = providedKapa - previousKapa;

    if (providedKapa >= 0 && function > 0) {
      this.setKapa(providedKapa, cv);
    } 
    
    t11 = (ft) * Math.exp(-(ft / gf) * this.getKapa(cv));
    t22 = dinit * Math.exp(hs * this.getKapa(cv)) * u_s;

    /*DecimalFormat exp = new DecimalFormat("0.00E00");
    String result = "";
    result += " PROV ";
    result += exp.format(providedKapa);
    result += " PREV ";
    result += exp.format(previousKapa);
    result += " KAPA ";
    result += exp.format(this.getKapa(cv));
    System.out.print(result); */

    t.setElement(0, t11);
    t.setElement(1, t22);
    
    this.setLocalCohesiveForces(t, cv);

    return t;
  }
  
  /*@Override
  public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> pr) {
    IVector t = new IVector(2);
    t.zero();

    double gf = ((ConcreteCohesiveCrack)mat).getMaterialValues(ConcreteCohesiveCrack.FRACTURE_ENERGY);
    double ft = ((ConcreteCohesiveCrack)mat).getMaterialValues(ConcreteCohesiveCrack.TENSILE_STRENGTH);
    double dinit = this.getInitialCrackShearStiffness(cv);
    double dkappa1 = this.getIntermediateCrackShearStiffness(cv);
    double hs = Math.log(dkappa1 / dinit);
    double t11 = 0.0;
    double t22 = 0.0;
    double u_n = e.getElement(0);
    double u_s = e.getElement(1);

    double providedKapa = u_n;
    double previousKapa = this.getPreviousKapa(cv);

    double function = providedKapa - previousKapa;

    if (providedKapa >= 0 && function > 0) {
      this.setKapa(providedKapa, cv);
    }
    
    t11 = (ft) * Math.exp(-(ft / gf) * this.getKapa(cv));
    t22 = dinit * Math.exp(hs * this.getKapa(cv)) * u_s;

    DecimalFormat exp = new DecimalFormat("0.00E00");
    String result = "";
    result += " PROV ";
    result += exp.format(providedKapa);
    result += " PREV ";
    result += exp.format(previousKapa);
    result += " KAPA ";
    result += exp.format(this.getKapa(cv));
    System.out.print(result);

    t.setElement(0, t11);
    t.setElement(1, t22);
    
    this.setLocalCohesiveForces(t, cv);

    return t;
  }*/
  
  public IVector getLocalCohesiveForces(HashMap<Object, Object> cv) {
    return (IVector) cv.get(CohesiveCrackConstitutiveModel3D.LOCAL_COHESIVE_FORCES);
  }
  
  public void setLocalCohesiveForces(IVector localCohesiveForces, HashMap<Object, Object> cv) {
    cv.put(CohesiveCrackConstitutiveModel3D.LOCAL_COHESIVE_FORCES, localCohesiveForces);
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
  
  @Override
  public boolean getIsTractionFree(HashMap<Object, Object> cv) {
    return (boolean) cv.get(CohesiveCrackConstitutiveModel3D.IS_TRACTION_FREE);
  }

}
