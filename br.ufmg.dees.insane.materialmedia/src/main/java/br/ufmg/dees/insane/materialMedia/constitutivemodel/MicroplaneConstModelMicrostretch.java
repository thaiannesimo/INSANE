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

package br.ufmg.dees.insane.materialMedia.constitutivemodel;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.LineStretch;
import br.ufmg.dees.insane.analysismodel.StretchPolarPlaneStrainMicroplane;
import br.ufmg.dees.insane.analysismodel.StretchPolarPlaneStressMicroplane;
import br.ufmg.dees.insane.continuouspointmodel.ContinuousPointModel;
import br.ufmg.dees.insane.continuouspointmodel.MicroplanePointMicrostretch;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.StretchPolarMicroplaneDamage;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.util.HashMap;

/**
 * A class representing a MicroplaneConstModel.
 * 
 * @author Jamile Fuina 27/08/2008
 */
public abstract class MicroplaneConstModelMicrostretch extends MicroplaneConstModel {

  private static final long serialVersionUID = 1L;

  /**
   * The equivalent strain related with the translatory motions and with the
   * volumetric microexpansion.
   */
  public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";

  /** The equivalent strain related with the micropolar rotations. */
  public static final String EQUIVALENT_CURVATURE = "EQUIVALENT_CURVATURE";

  /**
   * The equivalent strain related with the gradient of the volumetric
   * microexpansion.
   */
  public static final String EQUIVALENT_MICROEXPANSION_GRAD = "EQUIVALENT_MICROEXPANSION_GRAD";

  /**
   * The damage multiplier related with the deriving strain of the translatory
   * motions and with the volumetric microexpansion.
   */
  public static final String KMIC_STRAIN = "KMIC_STRAIN";

  /** The damage multiplier related with the micropolar rotations. */
  public static final String KMIC_CURVATURE = "KMIC_CURVATURE";

  /**
   * The damage multiplier related with the gradient of the volumetric
   * microexpansion.
   */
  public static final String KMIC_MICROEXPANSION_GRAD = "KMIC_MICROEXPANSION_GRAD";

  /**
   * The damage multiplier increment related with the deriving strain of the
   * translatory motions and with the volumetric microexpansion.
   */
  public static final String D_KMIC_STRAIN = "D_KMIC_STRAIN";

  /** The damage multiplier increment related with the micropolar rotations. */
  public static final String D_KMIC_CURVATURE = "D_KMIC_CURVATURE";

  /**
   * The damage multiplier increment related with the gradient of the volumetric
   * microexpansion.
   */
  public static final String D_KMIC_MICROEXPANSION_GRAD = "D_KMIC_MICROEXPANSION_GRAD";

  /**
   * The damage variable related with the deriving strain of the translatory
   * motions and with the volumetric microexpansion.
   */
  public static final String DMIC_STRAIN = "DMIC_STRAIN";

  /** The damage variable related with the micropolar rotations. */
  public static final String DMIC_CURVATURE = "DMIC_CURVATURE";

  /**
   * The damage variable related with the gradient of the volumetric
   * microexpansion.
   */
  public static final String DMIC_MICROEXPANSION_GRAD = "DMIC_MICROEXPANSION_GRAD";

  /** The secant constitutive modulus related with the translatory motions. */
  public static final String EU_SECANT = "EU_SECANT";

  /**
   * The secant constitutive modulus related with the translatory motions and
   * volumetric microexpansion.
   */
  public static final String ESIGMAEXP_SECANT = "ESIGMAEXP_SECANT";

  /** The secant constitutive modulus related with the micropolar rotations. */
  public static final String EPHI_SECANT = "EPHI_SECANT";

  /**
   * The secant constitutive modulus related with the volumetric microexpansion.
   */
  public static final String EMICROSTRESS_SECANT = "EMICROSTRESS_SECANT";

  /**
   * The secant constitutive modulus related with the gradient of the volumetric
   * microexpansion.
   */
  public static final String EMICROFORCE_SECANT = "EMICROFORCE_SECANT";

  /** The value of used zero to verify the loading. */
  private final double zero = 1.0e-10;

  /** {@inheritDoc} */
  public void check(ContinuousPointModel am) throws ContinuousPointModelNotValid {
    if (!(am instanceof MicroplanePointMicrostretch)) {
      throw new ContinuousPointModelNotValid(this.getLabel() + " and " + am.getLabel());
    }
  }

  /** {@inheritDoc} */
  public void check(Material mat) throws MaterialNotValid {
    if (!(mat instanceof StretchPolarMicroplaneDamage)) {
      throw new MaterialNotValid(this.getLabel() + " and " + mat.getClass());
    }
  }

  /** {@inheritDoc} */
  public IVector mountDualInternalVariableVector(IVector et, ContinuousPointModel am, Material mat,
      HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    this.check(am, mat);
    this.checkDamageLoading(mat, cv, previous);
    this.getStress(mat, cv, previous);
    this.getCoupleStress(mat, cv, previous);
    this.getMicrostress(mat, cv, previous);
    this.getMicroforce(mat, cv, previous);
    return ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS));
  }

  /** {@inheritDoc} */
  public abstract String getLabel();

  /**
   * Mounts the second term of the tangent constitutive modulus related with the
   * translatory motions (stress x strain).
   * 
   * @param am The continuous point model of the constitutiveModel owner.
   * @param mat The material of the constitutiveModel owner.
   * @param cv A HashMap with constitutive variables of the constitutiveModel
   *          owner.
   * @return The second term of the tangent constitutive modulus related with
   *         the translatory motions.
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the
   *           execution when runned by web Service - substitution of
   *           system.exit)
   */
  public abstract Tensor mount2TermEuTan(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv)
      throws Exception;

  /**
   * Mounts the tangent constitutive modulus related with the translatory
   * motions and volumetric microexpansion and used to calculate the stress
   * related with the translatory motions.
   * 
   * @param am The continuous point model of the constitutiveModel owner.
   * @param mat The material of the constitutiveModel owner.
   * @param cv A HashMap with constitutive variables of the constitutiveModel
   *          owner.
   * @return The tangent constitutive modulus related with the translatory
   *         motions and volumetric microexpansion and used to calculate the
   *         stress related with the translatory motions.
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the
   *           execution when runned by web Service - substitution of
   *           system.exit)
   */
  public abstract Tensor mountEstressPhiTan(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv)
      throws Exception;

  /**
   * Mounts the tangent constitutive modulus related with the micropolar
   * rotations (couplestress x microcurvature).
   * 
   * @param am The continuous point model of the constitutiveModel owner.
   * @param mat The material of the constitutiveModel owner.
   * @param cv A HashMap with constitutive variables of the constitutiveModel
   *          owner.
   * @return The tangent constitutive modulus related with the micropolar
   *         rotations.
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the
   *           execution when runned by web Service - substitution of
   *           system.exit)
   */
  public abstract Tensor mountEPhiTan(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv)
      throws Exception;

  /**
   * Mounts the tangent constitutive modulus related with the volumetric
   * microexpansion (microstress x microexpansion).
   * 
   * @param am The continuous point model of the constitutiveModel owner.
   * @param mat The material of the constitutiveModel owner.
   * @param cv A HashMap with constitutive variables of the constitutiveModel
   *          owner.
   * @return The tangent constitutive modulus related with the volumetric
   *         microexpansion.
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the
   *           execution when runned by web Service - substitution of
   *           system.exit)
   */
  public abstract double mountEMicrostressTan(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv)
      throws Exception;

  /**
   * Mounts the tangent constitutive modulus related with the translatory
   * motions and volumetric microexpansion and used to calculate the microstress
   * related with the volumetric microexpansion.
   * 
   * @param am The continuous point model of the constitutiveModel owner.
   * @param mat The material of the constitutiveModel owner.
   * @param cv A HashMap with constitutive variables of the constitutiveModel
   *          owner.
   * @return The tangent constitutive modulus related with the translatory
   *         motions and volumetric microexpansion and used to calculate the
   *         microstress related with the volumetric microexpansion.
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the
   *           execution when runned by web Service - substitution of
   *           system.exit)
   */
  public abstract Tensor mountEmicrostressGammaTan(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv)
      throws Exception;

  /**
   * Mounts the tangent constitutive modulus related with the gradient of the
   * volumetric microexpansion (microforce x gradient of the volumetric
   * microexpansion).
   * 
   * @param am The continuous point model of the constitutiveModel owner.
   * @param mat The material of the constitutiveModel owner.
   * @param cv A HashMap with constitutive variables of the constitutiveModel
   *          owner.
   * @return The tangent constitutive modulus related with the gradient of the
   *         volumetric microexpansion (microforce x gradient of the volumetric
   *         microexpansion).
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the
   *           execution when runned by web Service - substitution of
   *           system.exit)
   */
  public abstract Tensor mountELambdaTan(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv)
      throws Exception;

  /**
   * Mounts the secant constitutive modulus for the informed internal variable.
   * 
   * @param am The continuous point model of the constitutiveModel owner.
   * @param mat The material of the constitutiveModel owner.
   * @param cv A HashMap with constitutive variables of the constitutiveModel
   *          owner.
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the
   *           execution when runned by web Service - substitution of
   *           system.exit)
   */
  public void mountModulusSecant(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    Tensor csU = new Tensor(4);
    Tensor csSIGMAEXP = new Tensor(2);
    Tensor csPHI = new Tensor(4);
    Tensor csMICROSTRESS = new Tensor(0);
    Tensor csMICROFORCE = new Tensor(2);
    IVector normal = (IVector) cv.get(MicroplaneConstModelMicrostretch.NORMAL);
    Tensor v = ((MicroplanePointMicrostretch) am).getVolInternalVariableOperator();
    Tensor dev = ((MicroplanePointMicrostretch) am).getDevInternalVariableOperator(normal);
    Tensor nn = ((MicroplanePointMicrostretch) am).getNormalInternalVariableOperator(normal);
    Tensor aux1 = (v.kroneckerProduct(v)).scale(((StretchPolarMicroplaneDamage) mat).getEvu()
        * (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN)));
    Tensor aux2 = (dev.ijkDOTimn(dev)).scale(((StretchPolarMicroplaneDamage) mat).getEdu()
        * (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN)));
    Tensor tanSym = ((MicroplanePointMicrostretch) am).getTanSymInternalVariableOperator(normal);
    Tensor tanSkewSym = ((MicroplanePointMicrostretch) am).getTanSkewSymInternalVariableOperator(normal);
    Tensor aux4 = (tanSkewSym.ijkDOTimn(tanSkewSym)).scale(((StretchPolarMicroplaneDamage) mat).getEtuSkw()
        * (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN)));
    csU = (aux1.add2(aux2)).add2(aux4);
    cv.put(MicroplaneConstModelMicrostretch.EU_SECANT, csU);
    Tensor aux5 = (v).scale(((StretchPolarMicroplaneDamage) mat).getEphiGamma());
    csSIGMAEXP = (aux5).scale(1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN));
    cv.put(MicroplaneConstModelMicrostretch.ESIGMAEXP_SECANT, csSIGMAEXP);
    Tensor aux6 = (nn.kroneckerProduct(nn)).scale(((StretchPolarMicroplaneDamage) mat).getEnphi());
    Tensor aux7 = (tanSym.ijkDOTimn(tanSym)).scale(((StretchPolarMicroplaneDamage) mat).getEtphiSym());
    Tensor aux8 = (tanSkewSym.ijkDOTimn(tanSkewSym)).scale(((StretchPolarMicroplaneDamage) mat).getEtphiSkw());
    csPHI = (aux6.add2(aux7)).add2(aux8).scale(1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_CURVATURE));
    cv.put(MicroplaneConstModelMicrostretch.EPHI_SECANT, csPHI);
    csMICROSTRESS.setElement(0, 0, (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN))
        * ((StretchPolarMicroplaneDamage) mat).getEphi());
    cv.put(MicroplaneConstModelMicrostretch.EMICROSTRESS_SECANT, csMICROSTRESS);
    Tensor aux9 = (nn).scale(((StretchPolarMicroplaneDamage) mat).getEphiGrad());
    csMICROFORCE = (aux9).scale(1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION_GRAD));
    cv.put(MicroplaneConstModelMicrostretch.EMICROFORCE_SECANT, csMICROFORCE);
  }

  /** {@inheritDoc} */
  public IMatrix mountC(AnalysisModel am, Material mat, HashMap<Object, Object> hm) throws Exception {
    this.check(am, mat);
    return (am.getDualInternalVariablesOperator(mat.getPs()));
  }

  /** {@inheritDoc} */
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, ContinuousPointModel am,
      Material mat) {
    try {
      this.check(am);
      this.check(mat);
    } catch (ContinuousPointModelNotValid e) {
      e.printStackTrace();
    } catch (MaterialNotValid e) {
      e.printStackTrace();
    }
    previous.put(MicroplaneConstModelMicrostretch.STRAINS, new IVector(16));
    previous.put(MicroplaneConstModelMicrostretch.KMIC_STRAIN,
        new Double(mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN)));
    previous.put(MicroplaneConstModelMicrostretch.KMIC_CURVATURE,
        new Double(mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_CURVATURE)));
    previous.put(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION_GRAD,
        new Double(mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION_GRAD)));
    previous.put(MicroplaneConstModelMicrostretch.DMIC_STRAIN, new Double(0.0));
    previous.put(MicroplaneConstModelMicrostretch.DMIC_CURVATURE, new Double(0.0));
    previous.put(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION_GRAD, new Double(0.0));
    cv.put(MicroplaneConstModelMicrostretch.STRAINS, new IVector(16));
    cv.put(MicroplaneConstModelMicrostretch.STRESS, new IVector(16));
    cv.put(MicroplaneConstModelMicrostretch.NORMAL, new IVector(3));
    cv.put(MicroplaneConstModelMicrostretch.EQUIVALENT_STRAIN, new Double(0.0));
    cv.put(MicroplaneConstModelMicrostretch.EQUIVALENT_CURVATURE, new Double(0.0));
    cv.put(MicroplaneConstModelMicrostretch.EQUIVALENT_MICROEXPANSION_GRAD, new Double(0.0));
    cv.put(MicroplaneConstModelMicrostretch.KMIC_STRAIN,
        new Double(mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN)));
    cv.put(MicroplaneConstModelMicrostretch.KMIC_CURVATURE,
        new Double(mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_CURVATURE)));
    cv.put(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION_GRAD,
        new Double(mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION_GRAD)));
    cv.put(MicroplaneConstModelMicrostretch.D_KMIC_STRAIN, new Double(0.0));
    cv.put(MicroplaneConstModelMicrostretch.D_KMIC_CURVATURE, new Double(0.0));
    cv.put(MicroplaneConstModelMicrostretch.D_KMIC_MICROEXPANSION_GRAD, new Double(0.0));
    cv.put(MicroplaneConstModelMicrostretch.DMIC_STRAIN, new Double(0.0));
    cv.put(MicroplaneConstModelMicrostretch.DMIC_CURVATURE, new Double(0.0));
    cv.put(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION_GRAD, new Double(0.0));
    cv.put(MicroplaneConstModelMicrostretch.EU_SECANT, new Tensor(4));
    cv.put(MicroplaneConstModelMicrostretch.ESIGMAEXP_SECANT, new Tensor(2));
    cv.put(MicroplaneConstModelMicrostretch.EPHI_SECANT, new Tensor(4));
    cv.put(MicroplaneConstModelMicrostretch.EMICROSTRESS_SECANT, new Tensor(0));
    cv.put(MicroplaneConstModelMicrostretch.EMICROFORCE_SECANT, new Tensor(2));

  }

  /** {@inheritDoc} */
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(MicroplaneConstModelMicrostretch.STRAINS, cv.get(MicroplaneConstModelMicrostretch.STRAINS));
    previous.put(MicroplaneConstModelMicrostretch.KMIC_STRAIN, cv.get(MicroplaneConstModelMicrostretch.KMIC_STRAIN));
    previous.put(MicroplaneConstModelMicrostretch.KMIC_CURVATURE,
        cv.get(MicroplaneConstModelMicrostretch.KMIC_CURVATURE));
    previous.put(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION_GRAD,
        cv.get(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION_GRAD));
    previous.put(MicroplaneConstModelMicrostretch.DMIC_STRAIN, cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN));
    previous.put(MicroplaneConstModelMicrostretch.DMIC_CURVATURE,
        cv.get(MicroplaneConstModelMicrostretch.DMIC_CURVATURE));
    previous.put(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION_GRAD,
        cv.get(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION_GRAD));

  }

  /** {@inheritDoc} */
  public int getNumberOfVariables() {
    return 20;
  }

  /** {@inheritDoc} */
  public int getNumberOfPreviousVariables() {
    return 7;
  }

  /**
   * Returns the partial derivative of the damage loading function w.r.t. their
   * history parameters (equivalent strain).
   * 
   * @param k0 Material's parameter that represents the damage threshold.
   * @param kmic The damage multiplier.
   * @param alfa Material's parameter that represents the maximum possible
   *          degradation.
   * @param beta Material's parameter that governs the shape of the softening
   *          branch.
   * @return the partial derivative of the damage loading function w.r.t. their
   *         history parameters.
   */
  public double derivedDamageFunction(double k0, double kmic, double beta, double alfa) {
    double aux1 = ((1.0 / kmic) + beta) * alfa * Math.exp(beta * (k0 - kmic));
    return ((k0 / kmic) * ((1.0 / kmic) - (alfa / kmic) + aux1));
  }

  /**
   * Returns the damage variable that bounds between the value zero, which
   * corresponds to the undamaged state and the value one, which defines the
   * complete rupture of the material.
   * 
   * @param mat The material.
   * @param cv The map with the constitutive variables
   * @param previous The map with the previous constitutive variables
   */
  public void checkDamageLoading(Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    cv.put(MicroplaneConstModelMicrostretch.D_KMIC_STRAIN,
        ((Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_STRAIN))
            - ((Double) previous.get(MicroplaneConstModelMicrostretch.KMIC_STRAIN)));
    if ((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_STRAIN) < mat
        .getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN)) {
      cv.put(MicroplaneConstModelMicrostretch.DMIC_STRAIN, 0.0);
    } else if ((Double) cv.get(MicroplaneConstModelMicrostretch.D_KMIC_STRAIN) > 0.0) {
      double aux1 = mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN)
          / (Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_STRAIN);
      double aux2 = mat.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_STRAIN)
          * Math.exp(mat.getMaterialValues(StretchPolarMicroplaneDamage.BETA_STRAIN)
              * (mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN)
                  - (Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_STRAIN)));
      double aux3 = 1.0 - aux1 * (1.0 - mat.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_STRAIN) + aux2);
      cv.put(MicroplaneConstModelMicrostretch.DMIC_STRAIN, aux3);
    } else if (Math.abs((Double) cv.get(MicroplaneConstModelMicrostretch.D_KMIC_STRAIN)) <= this.zero) {
      cv.put(MicroplaneConstModelMicrostretch.DMIC_STRAIN, previous.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN));
    }
    cv.put(MicroplaneConstModelMicrostretch.D_KMIC_CURVATURE,
        ((Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_CURVATURE))
            - ((Double) previous.get(MicroplaneConstModelMicrostretch.KMIC_CURVATURE)));
    if ((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_CURVATURE) < mat
        .getMaterialValues(StretchPolarMicroplaneDamage.KO_CURVATURE)) {
      cv.put(MicroplaneConstModelMicrostretch.DMIC_CURVATURE, 0.0);
    } else if ((Double) cv.get(MicroplaneConstModelMicrostretch.D_KMIC_CURVATURE) > 0.0) {
      double aux4 = mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_CURVATURE)
          / (Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_CURVATURE);
      double aux5 = mat.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_CURVATURE)
          * Math.exp(mat.getMaterialValues(StretchPolarMicroplaneDamage.BETA_CURVATURE)
              * (mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_CURVATURE)
                  - (Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_CURVATURE)));
      double aux6 = 1.0 - aux4 * (1.0 - mat.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_CURVATURE) + aux5);
      cv.put(MicroplaneConstModelMicrostretch.DMIC_CURVATURE, aux6);
    } else if (Math.abs((Double) cv.get(MicroplaneConstModelMicrostretch.D_KMIC_CURVATURE)) <= this.zero) {
      cv.put(MicroplaneConstModelMicrostretch.DMIC_CURVATURE,
          previous.get(MicroplaneConstModelMicrostretch.DMIC_CURVATURE));
    }
    cv.put(MicroplaneConstModelMicrostretch.D_KMIC_MICROEXPANSION_GRAD,
        ((Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION_GRAD))
            - ((Double) previous.get(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION_GRAD)));
    if ((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_MICROEXPANSION_GRAD) < mat
        .getMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION_GRAD)) {
      cv.put(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION_GRAD, 0.0);
    } else if ((Double) cv.get(MicroplaneConstModelMicrostretch.D_KMIC_MICROEXPANSION_GRAD) > 0.0) {
      double aux10 = mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION_GRAD)
          / (Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION_GRAD);
      double aux11 = mat.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_MICROEXPANSION_GRAD)
          * Math.exp(mat.getMaterialValues(StretchPolarMicroplaneDamage.BETA_MICROEXPANSION_GRAD)
              * (mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION_GRAD)
                  - (Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION_GRAD)));
      double aux12 = 1.0
          - aux10 * (1.0 - mat.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_MICROEXPANSION_GRAD) + aux11);
      cv.put(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION_GRAD, aux12);
    } else if (Math.abs((Double) cv.get(MicroplaneConstModelMicrostretch.D_KMIC_MICROEXPANSION_GRAD)) <= this.zero) {
      cv.put(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION_GRAD,
          previous.get(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION_GRAD));
    }

  }

  /**
   * Returns the skew-symmetric tangential, symmetric tangential and normal
   * stress in the microplanes.
   * 
   * @param mat The material.
   * @param cv The map with the constitutive variables
   * @param previous The map with the previous constitutive variables
   */
  private void getStress(Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    double stressVolumetric = 0.0;
    double stressDeviatoric1 = 0.0;
    double stressDeviatoric2 = 0.0;
    double stressDeviatoric3 = 0.0;
    double stressTanSkewSym1 = 0.0;
    double stressTanSkewSym2 = 0.0;
    double stressTanSkewSym3 = 0.0;
    double strainVolumetric = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(0);
    double strainDeviatoric1 = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(1);
    double strainDeviatoric2 = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(2);
    double strainDeviatoric3 = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(3);
    double strainTanSkewSym1 = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(4);
    double strainTanSkewSym2 = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(5);
    double strainTanSkewSym3 = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(6);
    double microexpansion = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(14);
    stressVolumetric = (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN))
        * (((StretchPolarMicroplaneDamage) mat).getEvu() * strainVolumetric
            + (((StretchPolarMicroplaneDamage) mat).getEphiGamma() * microexpansion));
    stressDeviatoric1 = (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN))
        * (((StretchPolarMicroplaneDamage) mat).getEdu() * strainDeviatoric1);
    stressDeviatoric2 = (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN))
        * ((StretchPolarMicroplaneDamage) mat).getEdu() * strainDeviatoric2;
    stressDeviatoric3 = (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN))
        * ((StretchPolarMicroplaneDamage) mat).getEdu() * strainDeviatoric3;
    stressTanSkewSym1 = (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN))
        * ((StretchPolarMicroplaneDamage) mat).getEtuSkw() * strainTanSkewSym1;
    stressTanSkewSym2 = (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN))
        * ((StretchPolarMicroplaneDamage) mat).getEtuSkw() * strainTanSkewSym2;
    stressTanSkewSym3 = (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN))
        * ((StretchPolarMicroplaneDamage) mat).getEtuSkw() * strainTanSkewSym3;
    ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).setElement(0, stressVolumetric);
    ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).setElement(1, stressDeviatoric1);
    ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).setElement(2, stressDeviatoric2);
    ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).setElement(3, stressDeviatoric3);
    ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).setElement(4, stressTanSkewSym1);
    ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).setElement(5, stressTanSkewSym2);
    ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).setElement(6, stressTanSkewSym3);
  }

  /**
   * Returns the skew-symmetric tangential, symmetric tangential and normal
   * couple stress in the microplanes.
   * 
   * @param mat The material.
   * @param cv The map with the constitutive variables
   * @param previous The map with the previous constitutive variables
   */
  private void getCoupleStress(Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    double coupleStressNormal = 0.0;
    double coupleStressTanSym1 = 0.0;
    double coupleStressTanSym2 = 0.0;
    double coupleStressTanSym3 = 0.0;
    double coupleStressTanSkewSym1 = 0.0;
    double coupleStressTanSkewSym2 = 0.0;
    double coupleStressTanSkewSym3 = 0.0;
    double curvatureNormal = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(7);
    double curvatureTanSym1 = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(8);
    double curvatureTanSym2 = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(9);
    double curvatureTanSym3 = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(10);
    double curvatureTanSkewSym1 = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(11);
    double curvatureTanSkewSym2 = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(12);
    double curvatureTanSkewSym3 = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(13);
    coupleStressNormal = (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_CURVATURE))
        * ((StretchPolarMicroplaneDamage) mat).getEnphi() * curvatureNormal;
    coupleStressTanSym1 = (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_CURVATURE))
        * ((StretchPolarMicroplaneDamage) mat).getEtphiSym() * curvatureTanSym1;
    coupleStressTanSym2 = (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_CURVATURE))
        * ((StretchPolarMicroplaneDamage) mat).getEtphiSym() * curvatureTanSym2;
    coupleStressTanSym3 = (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_CURVATURE))
        * ((StretchPolarMicroplaneDamage) mat).getEtphiSym() * curvatureTanSym3;
    coupleStressTanSkewSym1 = (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_CURVATURE))
        * ((StretchPolarMicroplaneDamage) mat).getEtphiSkw() * curvatureTanSkewSym1;
    coupleStressTanSkewSym2 = (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_CURVATURE))
        * ((StretchPolarMicroplaneDamage) mat).getEtphiSkw() * curvatureTanSkewSym2;
    coupleStressTanSkewSym3 = (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_CURVATURE))
        * ((StretchPolarMicroplaneDamage) mat).getEtphiSkw() * curvatureTanSkewSym3;
    ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).setElement(7, coupleStressNormal);
    ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).setElement(8, coupleStressTanSym1);
    ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).setElement(9, coupleStressTanSym2);
    ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).setElement(10, coupleStressTanSym3);
    ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).setElement(11, coupleStressTanSkewSym1);
    ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).setElement(12, coupleStressTanSkewSym2);
    ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).setElement(13, coupleStressTanSkewSym3);
  }

  /**
   * Returns the microstress in the microplanes.
   * 
   * @param mat The material.
   * @param cv The map with the constitutive variables
   * @param previous The map with the previous constitutive variables
   */
  private void getMicrostress(Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    double microstress = 0.0;
    double strainVolumetric = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(0);
    double microexpansion = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(14);
    microstress = (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN))
        * (((StretchPolarMicroplaneDamage) mat).getEphi() * microexpansion
            + (((StretchPolarMicroplaneDamage) mat).getEphiGamma() * strainVolumetric));
    ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).setElement(14, microstress);

  }

  /**
   * Returns the microforce in the microplanes.
   * 
   * @param mat The material.
   * @param cv The map with the constitutive variables
   * @param previous The map with the previous constitutive variables
   */
  private void getMicroforce(Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    double microforce = 0.0;
    double microexpansionGrad = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(15);
    microforce = (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION_GRAD))
        * ((StretchPolarMicroplaneDamage) mat).getEphiGrad() * microexpansionGrad;
    ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).setElement(15, microforce);
  }

  /** {@inheritDoc} */
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof LineStretch || am instanceof StretchPolarPlaneStrainMicroplane
        || am instanceof StretchPolarPlaneStressMicroplane) {
      return true;
    }
    return false;
  }

}
