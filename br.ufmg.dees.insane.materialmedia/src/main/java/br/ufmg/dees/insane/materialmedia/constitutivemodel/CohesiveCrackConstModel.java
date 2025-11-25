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
import br.ufmg.dees.insane.continuouspointmodel.ContinuousPointModel;
import br.ufmg.dees.insane.materialmedia.material.ConcreteCohesiveCrack;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * CohesiveCrackConstModel.
 * @author Kelson Wolff
 */
public class CohesiveCrackConstModel extends CrackingConstModel {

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
  
  public static final String IS_TRACTION_FREE = "IS_TRACTION_FREE";

  /**
   * The initial crack shear stifness used in this constitutive model.
   */
  public static final String INITIAL_CRACK_SHEAR_STIFFNESS = "dinit";
  
  public static final String KAPA_INCREASE_RATE_LIST = "KAPA_INCREASE_RATE_LIST";
  
  public static final String KAPA_INCREASE_RATE = "KAPA_INCREASE_RATE";

  /**
   * The constructor of this class..
   */
  public CohesiveCrackConstModel() {
    super();
  }

  @Override
  public String getLabel() {
    return "CohesiveCrackConstModel";
  }

  /**
   * mountC.
   * @param e e
   * @param am am
   * @param mat mat
   * @param cv cv
   * @return IMatrix C
   */
  public IMatrix mountC(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    if ((Boolean) cv.get(CohesiveCrackConstModel.ISLOADING)) {
      return this.mountCt(e, am, mat, cv);
    } else if ((Boolean) cv.get(CohesiveCrackConstModel.ISUNLOADING)) {
      return this.mountCs(am, mat, cv);
    } else if ((Boolean) cv.get(CohesiveCrackConstModel.ISCLOSED)) {
      return this.mountCelastic(am, mat, cv);
    } else {
      return null;
    }
  }

  @Override
  public IMatrix mountC(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) {
    return null;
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
    IMatrix t = new IMatrix(2, 2);
    t.setZero();
    double gf = ((ConcreteCohesiveCrack) mat).getMaterialValues(ConcreteCohesiveCrack.FRACTURE_ENERGY);
    double ft = ((ConcreteCohesiveCrack) mat).getMaterialValues(ConcreteCohesiveCrack.TENSILE_STRENGTH);
    double dinit = ((ConcreteCohesiveCrack) mat).getMaterialValues(ConcreteCohesiveCrack.INITIAL_CRACK_SHEAR_STIFFNESS);
    double dkappa1 = ((ConcreteCohesiveCrack) mat).getMaterialValues(ConcreteCohesiveCrack.INTERMEDIATE_CRACK_SHEAR_STIFFNESS);
    double kappa = this.getKapa(cv);
    double us = e.getElement(1);
    //double dinit = this.getInitialCrackShearStiffness(cv);
    double hs = 0;
    if (dinit > 0) {
      hs = -1.0 * Math.log(dkappa1 / dinit);
    }
    double t11 = -1.0 * (Math.pow(ft, 2.0) / gf) * Math.exp(-1.0 * (ft / gf) * kappa);
    double t12 = 1.0 * hs * dinit * Math.exp(hs * kappa) * us;
    double t21 = 0;
    double t22 = dinit * Math.exp(hs * kappa);
    
    t.setElement(0, 0, t11);
    t.setElement(0, 1, t12);
    t.setElement(1, 0, t21);
    t.setElement(1, 1, t22);

    return t;
  }

  public IMatrix mountCt(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) {
    return null;
  }

  @Override
  public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    IMatrix t = new IMatrix(2, 2);
    double gf = ((ConcreteCohesiveCrack) mat).getMaterialValues(ConcreteCohesiveCrack.FRACTURE_ENERGY);
    double ft = ((ConcreteCohesiveCrack) mat).getMaterialValues(ConcreteCohesiveCrack.TENSILE_STRENGTH);
    double kappa = this.getKapa(cv);
    double dinit = this.getInitialCrackShearStiffness(cv);
    double t11;
    if (kappa == 0) {
      t11 = Double.MAX_VALUE;
    } else {
      t11 = (ft / kappa) * Math.exp((-ft / gf) * kappa);
    }
    double t22 = dinit;
    t.setElement(0, 0, t11);
    t.setElement(1, 1, t22);
    return t;
  }

  @Override
  public IMatrix mountCs(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) {
    return null;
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
    // double a = Double.MAX_VALUE;
    double a = ((ConcreteCohesiveCrack) mat).getMaterialValues(ConcreteCohesiveCrack.ELASTICITY);
    double dinit = this.getInitialCrackShearStiffness(cv);
    double t11 = a;
    double t22 = dinit;
    t.setElement(0, 0, t11);
    t.setElement(1, 1, t22);
    return t;
  }

  public IMatrix mountCglobalsecant(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    return null;
  }

  public IVector mountDualInternalVariableVector(IVector e, ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) {
    return null;
  }

  @Override
  public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> pr) {
    IVector t = new IVector(2);
    t.zero();
    
    double gf = ((ConcreteCohesiveCrack) mat).getMaterialValues(ConcreteCohesiveCrack.FRACTURE_ENERGY);
    double ft = ((ConcreteCohesiveCrack) mat).getMaterialValues(ConcreteCohesiveCrack.TENSILE_STRENGTH);
    double dinit = ((ConcreteCohesiveCrack) mat).getMaterialValues(ConcreteCohesiveCrack.INITIAL_CRACK_SHEAR_STIFFNESS);
    //double dinit = this.getInitialCrackShearStiffness(cv);
    double dkappa1 = ((ConcreteCohesiveCrack) mat).getMaterialValues(ConcreteCohesiveCrack.INTERMEDIATE_CRACK_SHEAR_STIFFNESS);
    double wc = ((ConcreteCohesiveCrack) mat).getMaterialValues(ConcreteCohesiveCrack.CRITICAL_OPENING);
    double us = e.getElement(1);
    double hs = 0;
    if (dinit > 0) {
      hs = -1.0 * Math.log(dkappa1 / dinit);
    }

    double t1 = 0.0;
    double t2 = 0.0;

    double providedKapa = e.getElement(0);
    double previousKapa = this.getPreviousKapa(cv);

    double function = providedKapa - previousKapa;
    
    if (providedKapa < 0) {
      cv.put(CohesiveCrackConstModel.ISLOADING, Boolean.valueOf(false));
      cv.put(CohesiveCrackConstModel.ISUNLOADING, Boolean.valueOf(false));
      cv.put(CohesiveCrackConstModel.ISCLOSED, Boolean.valueOf(true));
    } else if (providedKapa <= previousKapa) {
      cv.put(CohesiveCrackConstModel.ISLOADING, Boolean.valueOf(false));
      cv.put(CohesiveCrackConstModel.ISUNLOADING, Boolean.valueOf(true));
      cv.put(CohesiveCrackConstModel.ISCLOSED, Boolean.valueOf(false));
    } else {
      cv.put(CohesiveCrackConstModel.ISLOADING, Boolean.valueOf(true));
      cv.put(CohesiveCrackConstModel.ISUNLOADING, Boolean.valueOf(false));
      cv.put(CohesiveCrackConstModel.ISCLOSED, Boolean.valueOf(false));
    }

    if (function > 0) {
      this.setKapa(providedKapa, cv);
      if (wc > 0) {
        if (providedKapa > wc /*&& this.getIsTractionFree(cv) == false */) {
          this.setKapa(wc, cv);
          //cv.put(CohesiveCrackConstModel.IS_TRACTION_FREE, Boolean.valueOf(true));
          //System.out.println("THE IP IS TRACTION FREE!!! w_c = " + wc + " provided kappa = " + providedKapa);
        } 
      }  
    } else {
      this.setKapa(previousKapa, cv);
    }
    
    if ((Boolean) cv.get(CohesiveCrackConstModel.ISCLOSED)) {
      double a = ((ConcreteCohesiveCrack) mat).getMaterialValues(ConcreteCohesiveCrack.ELASTICITY);
      t1 = a * providedKapa;
    } else if ((Boolean) cv.get(CohesiveCrackConstModel.ISUNLOADING)) {
      t1 = (ft / this.getKapa(cv)) * Math.exp((-1.0 * ft / gf) * this.getKapa(cv)) * providedKapa;
    } else {
      t1 = (ft) * Math.exp(-1.0 * (ft/ gf) * this.getKapa(cv));
    }
    
    t2 = dinit * Math.exp(hs * this.getKapa(cv)) * us;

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
    
    if ((Boolean) cv.get(CohesiveCrackConstModel.ISLOADING)) {
      this.setLocalCohesiveForces(t, cv);
    }
    //this.setLoadFunction(e, cv);

    return t;
  }

  @Override
  public void check(ContinuousPointModel am) throws ContinuousPointModelNotValid {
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
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, ContinuousPointModel am, Material mat) {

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
    
    IVector localCohesiveForces = new IVector(2);
    localCohesiveForces.setElement(0, ((ConcreteCohesiveCrack) mat).getMaterialValues(ConcreteCohesiveCrack.TENSILE_STRENGTH));
    
    previous.put(CohesiveCrackConstModel.COHESIVE_CRACK_DISPLACEMENTS, new IVector(2));
    previous.put(CohesiveCrackConstModel.KAPPA, Double.valueOf(0));
    previous.put(CohesiveCrackConstModel.ISLOADING, Boolean.valueOf(true));
    previous.put(CohesiveCrackConstModel.ISUNLOADING, Boolean.valueOf(false));
    previous.put(CohesiveCrackConstModel.ISCLOSED, Boolean.valueOf(false));
    previous.put(CohesiveCrackConstModel.HAVECHANGED, Integer.valueOf(0));
    previous.put(CohesiveCrackConstModel.LOCAL_COHESIVE_FORCES, localCohesiveForces);
    previous.put(CohesiveCrackConstModel.IS_TRACTION_FREE, Boolean.valueOf(false));
    previous.put(CohesiveCrackConstModel.KAPA_INCREASE_RATE, Double.valueOf(0));
    cv.put(CohesiveCrackConstModel.COHESIVE_CRACK_DISPLACEMENTS, new IVector(2));
    cv.put(CohesiveCrackConstModel.KAPPA, Double.valueOf(0));
    cv.put(CohesiveCrackConstModel.PROVIDED_KAPA, Double.valueOf(0));
    cv.put(CohesiveCrackConstModel.PREVIOUS_KAPA, Double.valueOf(0)); // -1.0e15
    cv.put(CohesiveCrackConstModel.INITIAL_CRACK_SHEAR_STIFFNESS, ((ConcreteCohesiveCrack) mat).getMaterialValues(ConcreteCohesiveCrack.INITIAL_CRACK_SHEAR_STIFFNESS));
    cv.put(CohesiveCrackConstModel.ISLOADING, Boolean.valueOf(true));
    cv.put(CohesiveCrackConstModel.ISUNLOADING, Boolean.valueOf(false));
    cv.put(CohesiveCrackConstModel.ISCLOSED, Boolean.valueOf(false));
    cv.put(CohesiveCrackConstModel.HAVECHANGED, Integer.valueOf(0));
    cv.put(CohesiveCrackConstModel.LOCAL_COHESIVE_FORCES, localCohesiveForces);
    cv.put(CohesiveCrackConstModel.IS_TRACTION_FREE, Boolean.valueOf(false));
    cv.put(CohesiveCrackConstModel.KAPA_INCREASE_RATE_LIST, new ArrayList<Double>());
    cv.put(CohesiveCrackConstModel.KAPA_INCREASE_RATE, Double.valueOf(0));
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
    double loadingFunction = providedKapa - kapa;
    if (loadingFunction >= 0) {
      cv.put(CohesiveCrackConstModel.ISLOADING, Boolean.valueOf(true));
      cv.put(CohesiveCrackConstModel.ISUNLOADING, Boolean.valueOf(false));
      cv.put(CohesiveCrackConstModel.ISCLOSED, Boolean.valueOf(false));
    } else if (loadingFunction < 0) {
      cv.put(CohesiveCrackConstModel.ISLOADING, Boolean.valueOf(false));
      cv.put(CohesiveCrackConstModel.ISUNLOADING, Boolean.valueOf(true));
      cv.put(CohesiveCrackConstModel.ISCLOSED, Boolean.valueOf(false));
    }
    if (providedKapa < 0) {
      cv.put(CohesiveCrackConstModel.ISCLOSED, Boolean.valueOf(true));
    }
  }

  /**
   * Sets the provided local displacements associated with cohesive crack surfaces separation in provided cv Map.
   * @param cohesiveCrackDisplacements The provided cohesive crack displacements
   * @param cv The provided constitutive variables Map.
   */
  public void setCohesiveCrackDisplacements(IVector cohesiveCrackDisplacements, HashMap<Object, Object> cv) {
    cv.put(CohesiveCrackConstModel.COHESIVE_CRACK_DISPLACEMENTS, cohesiveCrackDisplacements);
  }

  /**
   * Gets the local displacements associated with cohesive crack surfaces separation.
   * @param cv The provided constitutive variables Map.
   * @return The local displacements associated with cohesive crack surfaces separation.
   */
  public IVector getCohesiveCrackDisplacements(HashMap<Object, Object> cv) {
    return (IVector) cv.get(CohesiveCrackConstModel.COHESIVE_CRACK_DISPLACEMENTS);
  }

  /**
   * Sets the maximum normal displacement associated with cohesive crack surfaces separation in provided cv Map.
   * @param kapa The provided maximum value of normal crack displacement.
   * @param cv The provided constitutive variables Map.
   */
  @SuppressWarnings({ "unchecked", "rawtypes" })
  public void setKapa(double kapa, HashMap cv) {
    cv.put(CohesiveCrackConstModel.KAPPA, kapa);
  }

  /**
   * Gets the maximum normal displacement associated with cohesive crack surfaces separation.
   * @param cv The provided constitutive variables Map.
   * @return The normal displacement associated with cohesive crack surfaces separation.
   */
  public double getKapa(HashMap<Object, Object> cv) {
    return (Double) cv.get(CohesiveCrackConstModel.KAPPA);
  }

  /**
   * Sets the external normal displacement associated with cohesive crack surfaces separation in provided cv Map.
   * @param providedKapa The provided external value of normal crack displacement.
   * @param cv The provided constitutive variables Map.
   */
  @SuppressWarnings({ "unchecked", "rawtypes" })
  public void setProvidedKapa(double providedKapa, HashMap cv) {
    cv.put(CohesiveCrackConstModel.PROVIDED_KAPA, providedKapa);
  }

  /**
   * Gets the external normal displacement associated with cohesive crack surfaces separation.
   * @param cv The provided constitutive variables Map.
   * @return The external provided displacement associated with cohesive crack surfaces separation.
   */
  public double getProvidedKapa(HashMap<Object, Object> cv) {
    return (Double) cv.get(CohesiveCrackConstModel.PROVIDED_KAPA);
  }

  /**
   * Sets the external normal displacement associated with cohesive crack surfaces separation in provided cv Map.
   * @param previousKapa The provided external value of normal crack displacement.
   * @param cv The provided constitutive variables Map.
   */
  public void setPreviousKapa(double previousKapa, HashMap<Object, Object> cv) {
    cv.put(CohesiveCrackConstModel.PREVIOUS_KAPA, previousKapa);
  }

  /**
   * Gets the external normal displacement associated with cohesive crack surfaces separation.
   * @param cv The provided constitutive variables Map.
   * @return The external provided displacement associated with cohesive crack surfaces separation.
   */
  public double getPreviousKapa(HashMap<Object, Object> cv) {
    return (Double) cv.get(CohesiveCrackConstModel.PREVIOUS_KAPA);
  }

  /**
   * Sets the initial crack shear stiffness in provided cv Map.
   * @param dinit The provided initial crack shear stiffness.
   * @param cv The provided constitutive variables Map.
   */
  @SuppressWarnings({ "unchecked", "rawtypes" })
  public void setInitialCrackShearStiffness(double dinit, HashMap cv) {
    cv.put(CohesiveCrackConstModel.INITIAL_CRACK_SHEAR_STIFFNESS, dinit);
  }

  /**
   * Gets the the initial crack shear stiffness.
   * @param cv The provided constitutive variables Map.
   * @return The initial crack shear stiffness.
   */
  public double getInitialCrackShearStiffness(HashMap<Object, Object> cv) {
    return (Double) cv.get(CohesiveCrackConstModel.INITIAL_CRACK_SHEAR_STIFFNESS);
  }

  /**
   * getIndexKapa.
   * @param cv cv
   * @return index
   */
  public int getIndexKapa(HashMap<Object, Object> cv) {
    return (Integer) cv.get(CohesiveCrackConstModel.INDEX_KAPA);
  }

  /**
   * setIndexKapa.
   * @param index index
   * @param cv cv
   */
  @SuppressWarnings({ "unchecked", "rawtypes" })
  public void setIndexKapa(int index, HashMap cv) {
    cv.put(CohesiveCrackConstModel.INDEX_KAPA, index);
  }

  /**
   * getMaterial.
   * @param cv cv
   * @return concrete
   */
  public ConcreteCohesiveCrack getMaterial(HashMap<Object, Object> cv) {
    return (ConcreteCohesiveCrack) cv.get(CohesiveCrackConstModel.MATERIAL);
  }

  @Override
  @SuppressWarnings({ "unchecked", "rawtypes" })
  public void update(HashMap previous, HashMap vm) {
    double currentKapa = this.getKapa(vm);
    this.setPreviousKapa(currentKapa, vm);
    previous.put(CohesiveCrackConstModel.COHESIVE_CRACK_DISPLACEMENTS, vm.get(CohesiveCrackConstModel.COHESIVE_CRACK_DISPLACEMENTS));
    previous.put(CohesiveCrackConstModel.KAPPA, vm.get(CohesiveCrackConstModel.KAPPA));
    previous.put(CohesiveCrackConstModel.PROVIDED_KAPA, vm.get(CohesiveCrackConstModel.PROVIDED_KAPA));
    previous.put(CohesiveCrackConstModel.PREVIOUS_KAPA, vm.get(CohesiveCrackConstModel.PREVIOUS_KAPA));
    previous.put(CohesiveCrackConstModel.LOCAL_COHESIVE_FORCES, vm.get(CohesiveCrackConstModel.LOCAL_COHESIVE_FORCES));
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
  public boolean isCombinable(AnalysisModel a) {
    if (a instanceof PlaneStrain || a instanceof PlaneStress || a instanceof Axisymmetric || a instanceof Line1D || a instanceof Line2D || a instanceof Line3D || a instanceof Solid) {
      return true;
    }
    return false;
  }
  
  public IVector getLocalCohesiveForces(HashMap<Object, Object> cv) {
    return (IVector) cv.get(CohesiveCrackConstModel.LOCAL_COHESIVE_FORCES);
  }
  
  public void setLocalCohesiveForces(IVector localCohesiveForces, HashMap<Object, Object> cv) {
    cv.put(CohesiveCrackConstModel.LOCAL_COHESIVE_FORCES, localCohesiveForces);
  }
  
  public boolean getIsTractionFree(HashMap<Object, Object> cv) {
    return (boolean) cv.get(CohesiveCrackConstModel.IS_TRACTION_FREE);
  }

}