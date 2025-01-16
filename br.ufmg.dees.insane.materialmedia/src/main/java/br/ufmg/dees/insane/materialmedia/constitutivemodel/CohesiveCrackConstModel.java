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
import br.ufmg.dees.insane.analysismodel.MicromorphicMedia;
import br.ufmg.dees.insane.analysismodel.PlaneStrain;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.analysismodel.Solid;
import br.ufmg.dees.insane.continuouspointmodel.ContinuousPointModel;
import br.ufmg.dees.insane.materialmedia.material.ConcreteCohesiveCrack;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.text.DecimalFormat;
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

  /**
   * The initial crack shear stifness used in this constitutive model.
   */
  public static final String INITIAL_CRACK_SHEAR_STIFFNESS = "dinit";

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
    double gf = ((ConcreteCohesiveCrack) mat).getMaterialValues(ConcreteCohesiveCrack.FRACTURE_ENERGY);
    double ft = ((ConcreteCohesiveCrack) mat).getMaterialValues(ConcreteCohesiveCrack.TENSILE_STRENGTH);
    double kappa = this.getKapa(cv);
    double dinit = this.getInitialCrackShearStiffness(cv);
    double t11 = -(Math.pow(ft, 2.0) / gf) * Math.exp(-(ft / gf) * kappa);
    double t22 = dinit;
    t.setElement(0, 0, t11);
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
    double t11 = (ft / kappa) * Math.exp((-ft / gf) * kappa);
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

    // double gf = ((ConcreteCohesiveCrack)
    // mat).getMaterialValues(ConcreteCohesiveCrack.FRACTURE_ENERGY);
    // double ft = ((ConcreteCohesiveCrack)
    // mat).getMaterialValues(ConcreteCohesiveCrack.TENSILE_STRENGTH);
    double t11 = 0.0;

    double providedKapa = e.getElement(0);
    double previousKapa = this.getPreviousKapa(cv);

    double function = providedKapa - previousKapa;

    // if (providedKapa >= 0 && function > 0) {
    // this.setKapa(providedKapa, cv);
    // }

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
    } else {
      this.setKapa(previousKapa, cv);
    }

    // t11 = (ft) * Math.exp(-(ft / gf) * this.getKapa(cv));
    if ((Boolean) cv.get(CohesiveCrackConstModel.ISCLOSED)) {
      double a = ((ConcreteCohesiveCrack) mat).getMaterialValues(ConcreteCohesiveCrack.ELASTICITY);
      t11 = a * providedKapa;
    } else if ((Boolean) cv.get(CohesiveCrackConstModel.ISUNLOADING)) {
      double gf = ((ConcreteCohesiveCrack) mat).getMaterialValues(ConcreteCohesiveCrack.FRACTURE_ENERGY);
      double ft = ((ConcreteCohesiveCrack) mat).getMaterialValues(ConcreteCohesiveCrack.TENSILE_STRENGTH);
      t11 = (ft / this.getKapa(cv)) * Math.exp((-ft / gf) * this.getKapa(cv)) * providedKapa;
    } else {
      double gf = ((ConcreteCohesiveCrack) mat).getMaterialValues(ConcreteCohesiveCrack.FRACTURE_ENERGY);
      double ft = ((ConcreteCohesiveCrack) mat).getMaterialValues(ConcreteCohesiveCrack.TENSILE_STRENGTH);
      t11 = (ft) * Math.exp(-(ft / gf) * this.getKapa(cv));
    }
    // t22 = dinit;

    double dinit = this.getInitialCrackShearStiffness(cv);
    double t22 = 0.0;
    t22 = dinit * e.getElement(1);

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
  }

  @Override
  public void check(ContinuousPointModel am) throws ContinuousPointModelNotValid {
  }

  @Override
  public void check(AnalysisModel am) throws AnalysisModelNotValid {
    if (!(am instanceof PlaneStrain || am instanceof PlaneStress || am instanceof GFemSolid || am instanceof MicromorphicMedia)) {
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
    previous.put(CohesiveCrackConstitutiveModel3D.COHESIVE_CRACK_DISPLACEMENTS, new IVector(3));
    previous.put(CohesiveCrackConstitutiveModel3D.KAPPA, Double.valueOf(0));
    previous.put(CohesiveCrackConstitutiveModel3D.ISLOADING, Boolean.valueOf(true));
    previous.put(CohesiveCrackConstitutiveModel3D.ISUNLOADING, Boolean.valueOf(false));
    previous.put(CohesiveCrackConstitutiveModel3D.ISCLOSED, Boolean.valueOf(false));
    previous.put(CohesiveCrackConstitutiveModel3D.HAVECHANGED, Integer.valueOf(0));
    previous.put(CohesiveCrackConstitutiveModel3D.LOCAL_COHESIVE_FORCES, new IVector(2));
    cv.put(CohesiveCrackConstitutiveModel3D.COHESIVE_CRACK_DISPLACEMENTS, new IVector(3));
    cv.put(CohesiveCrackConstitutiveModel3D.KAPPA, Double.valueOf(0));
    cv.put(CohesiveCrackConstitutiveModel3D.PROVIDED_KAPA, Double.valueOf(0));
    cv.put(CohesiveCrackConstitutiveModel3D.PREVIOUS_KAPA, Double.valueOf(0)); // -1.0e15
    cv.put(CohesiveCrackConstitutiveModel3D.INITIAL_CRACK_SHEAR_STIFFNESS, ((ConcreteCohesiveCrack) mat).getMaterialValues(CohesiveCrackConstitutiveModel3D.INITIAL_CRACK_SHEAR_STIFFNESS));
    cv.put(CohesiveCrackConstitutiveModel3D.ISLOADING, Boolean.valueOf(true));
    cv.put(CohesiveCrackConstitutiveModel3D.ISUNLOADING, Boolean.valueOf(false));
    cv.put(CohesiveCrackConstitutiveModel3D.ISCLOSED, Boolean.valueOf(false));
    cv.put(CohesiveCrackConstitutiveModel3D.HAVECHANGED, Integer.valueOf(0));
    cv.put(CohesiveCrackConstitutiveModel3D.LOCAL_COHESIVE_FORCES, new IVector(2));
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

    if (testHistoryKapa >= 0) {
      this.setKapa(providedKapa, cv);
    }

    double loadingFunction = providedKapa - this.getKapa(cv);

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
    return (IVector) cv.get(CohesiveCrackConstitutiveModel3D.LOCAL_COHESIVE_FORCES);
  }
  
  public void setLocalCohesiveForces(IVector localCohesiveForces, HashMap<Object, Object> cv) {
    cv.put(CohesiveCrackConstitutiveModel3D.LOCAL_COHESIVE_FORCES, localCohesiveForces);
  }

}