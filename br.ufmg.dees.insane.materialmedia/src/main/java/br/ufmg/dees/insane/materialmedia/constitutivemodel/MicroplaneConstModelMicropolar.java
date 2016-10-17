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
import br.ufmg.dees.insane.analysismodel.PolarPlaneStrainMicroplane;
import br.ufmg.dees.insane.analysismodel.PolarPlaneStressMicroplane;
import br.ufmg.dees.insane.continuouspointmodel.ContinuousPointModel;
import br.ufmg.dees.insane.continuouspointmodel.MicroplanePointMicropolar;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.PolarMicroplaneDamage;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.util.HashMap;

/**
 * A class representing a MicroplaneConstModel.
 * 
 * @author Jamile Fuina 28/08/2008
 */
public abstract class MicroplaneConstModelMicropolar extends MicroplaneConstModel {

  private static final long serialVersionUID = 1L;

  /** The equivalent strain related with the translatory motions. */
  public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";

  /** The equivalent strain related with the micropolar rotations. */
  public static final String EQUIVALENT_CURVATURE = "EQUIVALENT_CURVATURE";

  /**
   * The damage multiplier related with the deriving strain of the translatory
   * motions.
   */
  public static final String KMIC_STRAIN = "KMIC_STRAIN";

  /** The damage multiplier related with the micropolar rotations. */
  public static final String KMIC_CURVATURE = "KMIC_CURVATURE";

  /**
   * The damage multiplier increment related with the deriving strain of the
   * translatory motions.
   */
  public static final String D_KMIC_STRAIN = "D_KMIC_STRAIN";

  /** The damage multiplier increment related with the micropolar rotations. */
  public static final String D_KMIC_CURVATURE = "D_KMIC_CURVATURE";

  /**
   * The damage variable related with the deriving strain of the translatory
   * motions.
   */
  public static final String DMIC_STRAIN = "DMIC_STRAIN";

  /** The damage variable related with the micropolar rotations. */
  public static final String DMIC_CURVATURE = "DMIC_CURVATURE";

  /** The secant constitutive modulus related with the translatory motions. */
  public static final String EU_SECANT = "EU_SECANT";

  /** The secant constitutive modulus related with the micropolar rotations. */
  public static final String EPHI_SECANT = "EPHI_SECANT";

  /** The value of used zero to verify the loading. */
  private final double zero = 1.0e-10;

  /** {@inheritDoc} */
  public void check(ContinuousPointModel am) throws ContinuousPointModelNotValid {
    if (!(am instanceof MicroplanePointMicropolar)) {
      throw new ContinuousPointModelNotValid(this.getLabel() + " and " + am.getLabel());
    }
  }

  /** {@inheritDoc} */
  public void check(Material mat) throws MaterialNotValid {
    if (!(mat instanceof PolarMicroplaneDamage)) {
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
    return ((IVector) cv.get(MicroplaneConstModelMicropolar.STRESS));
  }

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
    Tensor csPHI = new Tensor(4);
    IVector normal = (IVector) cv.get(MicroplaneConstModelMicropolar.NORMAL);
    Tensor v = ((MicroplanePointMicropolar) am).getVolInternalVariableOperator();
    Tensor dev = ((MicroplanePointMicropolar) am).getDevInternalVariableOperator(normal);
    Tensor nn = ((MicroplanePointMicropolar) am).getNormalInternalVariableOperator(normal);
    Tensor aux1 = (v.kroneckerProduct(v)).scale(
        ((PolarMicroplaneDamage) mat).getEvu() * (1.0 - (Double) cv.get(MicroplaneConstModelMicropolar.DMIC_STRAIN)));
    Tensor aux2 = (dev.ijkDOTimn(dev)).scale(
        ((PolarMicroplaneDamage) mat).getEdu() * (1.0 - (Double) cv.get(MicroplaneConstModelMicropolar.DMIC_STRAIN)));
    Tensor tanSym = ((MicroplanePointMicropolar) am).getTanSymInternalVariableOperator(normal);
    Tensor tanSkewSym = ((MicroplanePointMicropolar) am).getTanSkewSymInternalVariableOperator(normal);
    Tensor aux4 = (tanSkewSym.ijkDOTimn(tanSkewSym)).scale(((PolarMicroplaneDamage) mat).getEtuSkw()
        * (1.0 - (Double) cv.get(MicroplaneConstModelMicropolar.DMIC_STRAIN)));
    csU = (aux1.add2(aux2)).add2(aux4);
    cv.put(MicroplaneConstModelMicropolar.EU_SECANT, csU);
    Tensor aux6 = (nn.kroneckerProduct(nn)).scale(((PolarMicroplaneDamage) mat).getEnphi());
    Tensor aux7 = (tanSym.ijkDOTimn(tanSym)).scale(((PolarMicroplaneDamage) mat).getEtphiSym());
    Tensor aux8 = (tanSkewSym.ijkDOTimn(tanSkewSym)).scale(((PolarMicroplaneDamage) mat).getEtphiSkw());
    csPHI = (aux6.add2(aux7)).add2(aux8).scale(1.0 - (Double) cv.get(MicroplaneConstModelMicropolar.DMIC_CURVATURE));
    cv.put(MicroplaneConstModelMicropolar.EPHI_SECANT, csPHI);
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
    previous.put(MicroplaneConstModelMicropolar.STRAINS, new IVector(14));
    previous.put(MicroplaneConstModelMicropolar.KMIC_STRAIN,
        new Double(mat.getMaterialValues(PolarMicroplaneDamage.KO_STRAIN)));
    previous.put(MicroplaneConstModelMicropolar.KMIC_CURVATURE,
        new Double(mat.getMaterialValues(PolarMicroplaneDamage.KO_CURVATURE)));
    previous.put(MicroplaneConstModelMicropolar.DMIC_STRAIN, new Double(0.0));
    previous.put(MicroplaneConstModelMicropolar.DMIC_CURVATURE, new Double(0.0));
    cv.put(MicroplaneConstModelMicropolar.STRAINS, new IVector(14));
    cv.put(MicroplaneConstModelMicropolar.STRESS, new IVector(14));
    cv.put(MicroplaneConstModelMicropolar.NORMAL, new IVector(3));
    cv.put(MicroplaneConstModelMicropolar.EQUIVALENT_STRAIN, new Double(0.0));
    cv.put(MicroplaneConstModelMicropolar.EQUIVALENT_CURVATURE, new Double(0.0));
    cv.put(MicroplaneConstModelMicropolar.KMIC_STRAIN,
        new Double(mat.getMaterialValues(PolarMicroplaneDamage.KO_STRAIN)));
    cv.put(MicroplaneConstModelMicropolar.KMIC_CURVATURE,
        new Double(mat.getMaterialValues(PolarMicroplaneDamage.KO_CURVATURE)));
    cv.put(MicroplaneConstModelMicropolar.D_KMIC_STRAIN, new Double(0.0));
    cv.put(MicroplaneConstModelMicropolar.D_KMIC_CURVATURE, new Double(0.0));
    cv.put(MicroplaneConstModelMicropolar.DMIC_STRAIN, new Double(0.0));
    cv.put(MicroplaneConstModelMicropolar.DMIC_CURVATURE, new Double(0.0));
    cv.put(MicroplaneConstModelMicropolar.EU_SECANT, new Tensor(4));
    cv.put(MicroplaneConstModelMicropolar.EPHI_SECANT, new Tensor(4));
    cv.put(Degeneration.IVAR, cv.get(MicroplaneConstModelMicropolar.STRESS));
    cv.put(Degeneration.DIVAR, cv.get(MicroplaneConstModelMicropolar.STRAINS));
  }

  /** {@inheritDoc} */
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(MicroplaneConstModelMicropolar.STRAINS, cv.get(MicroplaneConstModelMicropolar.STRAINS));
    previous.put(MicroplaneConstModelMicropolar.KMIC_STRAIN, cv.get(MicroplaneConstModelMicropolar.KMIC_STRAIN));
    previous.put(MicroplaneConstModelMicropolar.KMIC_CURVATURE, cv.get(MicroplaneConstModelMicropolar.KMIC_CURVATURE));
    previous.put(MicroplaneConstModelMicropolar.DMIC_STRAIN, cv.get(MicroplaneConstModelMicropolar.DMIC_STRAIN));
    previous.put(MicroplaneConstModelMicropolar.DMIC_CURVATURE, cv.get(MicroplaneConstModelMicropolar.DMIC_CURVATURE));
  }

  /** {@inheritDoc} */
  public int getNumberOfVariables() {
    return 13;
  }

  /** {@inheritDoc} */
  public int getNumberOfPreviousVariables() {
    return 5;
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
    cv.put(MicroplaneConstModelMicropolar.D_KMIC_STRAIN, ((Double) cv.get(MicroplaneConstModelMicropolar.KMIC_STRAIN))
        - ((Double) previous.get(MicroplaneConstModelMicropolar.KMIC_STRAIN)));
    if ((Double) cv.get(MicroplaneConstModelMicropolar.EQUIVALENT_STRAIN) < mat
        .getMaterialValues(PolarMicroplaneDamage.KO_STRAIN)) {
      cv.put(MicroplaneConstModelMicropolar.DMIC_STRAIN, 0.0);
    } else if ((Double) cv.get(MicroplaneConstModelMicropolar.D_KMIC_STRAIN) > 0.0) {
      double aux1 = mat.getMaterialValues(PolarMicroplaneDamage.KO_STRAIN)
          / (Double) cv.get(MicroplaneConstModelMicropolar.KMIC_STRAIN);
      double aux2 = mat.getMaterialValues(PolarMicroplaneDamage.ALFA_STRAIN)
          * Math.exp(mat.getMaterialValues(PolarMicroplaneDamage.BETA_STRAIN)
              * (mat.getMaterialValues(PolarMicroplaneDamage.KO_STRAIN)
                  - (Double) cv.get(MicroplaneConstModelMicropolar.KMIC_STRAIN)));
      double aux3 = 1.0 - aux1 * (1.0 - mat.getMaterialValues(PolarMicroplaneDamage.ALFA_STRAIN) + aux2);
      cv.put(MicroplaneConstModelMicropolar.DMIC_STRAIN, aux3);
    } else if (Math.abs((Double) cv.get(MicroplaneConstModelMicropolar.D_KMIC_STRAIN)) <= this.zero) {
      cv.put(MicroplaneConstModelMicropolar.DMIC_STRAIN, previous.get(MicroplaneConstModelMicropolar.DMIC_STRAIN));
    }
    cv.put(MicroplaneConstModelMicropolar.D_KMIC_CURVATURE,
        ((Double) cv.get(MicroplaneConstModelMicropolar.KMIC_CURVATURE))
            - ((Double) previous.get(MicroplaneConstModelMicropolar.KMIC_CURVATURE)));
    if ((Double) cv.get(MicroplaneConstModelMicropolar.EQUIVALENT_CURVATURE) < mat
        .getMaterialValues(PolarMicroplaneDamage.KO_CURVATURE)) {
      cv.put(MicroplaneConstModelMicropolar.DMIC_CURVATURE, 0.0);
    } else if ((Double) cv.get(MicroplaneConstModelMicropolar.D_KMIC_CURVATURE) > 0.0) {
      double aux4 = mat.getMaterialValues(PolarMicroplaneDamage.KO_CURVATURE)
          / (Double) cv.get(MicroplaneConstModelMicropolar.KMIC_CURVATURE);
      double aux5 = mat.getMaterialValues(PolarMicroplaneDamage.ALFA_CURVATURE)
          * Math.exp(mat.getMaterialValues(PolarMicroplaneDamage.BETA_CURVATURE)
              * (mat.getMaterialValues(PolarMicroplaneDamage.KO_CURVATURE)
                  - (Double) cv.get(MicroplaneConstModelMicropolar.KMIC_CURVATURE)));
      double aux6 = 1.0 - aux4 * (1.0 - mat.getMaterialValues(PolarMicroplaneDamage.ALFA_CURVATURE) + aux5);
      cv.put(MicroplaneConstModelMicropolar.DMIC_CURVATURE, aux6);
    } else if (Math.abs((Double) cv.get(MicroplaneConstModelMicropolar.D_KMIC_CURVATURE)) <= this.zero) {
      cv.put(MicroplaneConstModelMicropolar.DMIC_CURVATURE,
          previous.get(MicroplaneConstModelMicropolar.DMIC_CURVATURE));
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
    double strainVolumetric = ((IVector) cv.get(MicroplaneConstModelMicropolar.STRAINS)).getElement(0);
    double strainDeviatoric1 = ((IVector) cv.get(MicroplaneConstModelMicropolar.STRAINS)).getElement(1);
    double strainDeviatoric2 = ((IVector) cv.get(MicroplaneConstModelMicropolar.STRAINS)).getElement(2);
    double strainDeviatoric3 = ((IVector) cv.get(MicroplaneConstModelMicropolar.STRAINS)).getElement(3);
    double strainTanSkewSym1 = ((IVector) cv.get(MicroplaneConstModelMicropolar.STRAINS)).getElement(4);
    double strainTanSkewSym2 = ((IVector) cv.get(MicroplaneConstModelMicropolar.STRAINS)).getElement(5);
    double strainTanSkewSym3 = ((IVector) cv.get(MicroplaneConstModelMicropolar.STRAINS)).getElement(6);
    stressVolumetric = (1.0 - (Double) cv.get(MicroplaneConstModelMicropolar.DMIC_STRAIN))
        * ((PolarMicroplaneDamage) mat).getEvu() * strainVolumetric;
    stressDeviatoric1 = (1.0 - (Double) cv.get(MicroplaneConstModelMicropolar.DMIC_STRAIN))
        * ((PolarMicroplaneDamage) mat).getEdu() * strainDeviatoric1;
    stressDeviatoric2 = (1.0 - (Double) cv.get(MicroplaneConstModelMicropolar.DMIC_STRAIN))
        * ((PolarMicroplaneDamage) mat).getEdu() * strainDeviatoric2;
    stressDeviatoric3 = (1.0 - (Double) cv.get(MicroplaneConstModelMicropolar.DMIC_STRAIN))
        * ((PolarMicroplaneDamage) mat).getEdu() * strainDeviatoric3;
    stressTanSkewSym1 = (1.0 - (Double) cv.get(MicroplaneConstModelMicropolar.DMIC_STRAIN))
        * ((PolarMicroplaneDamage) mat).getEtuSkw() * strainTanSkewSym1;
    stressTanSkewSym2 = (1.0 - (Double) cv.get(MicroplaneConstModelMicropolar.DMIC_STRAIN))
        * ((PolarMicroplaneDamage) mat).getEtuSkw() * strainTanSkewSym2;
    stressTanSkewSym3 = (1.0 - (Double) cv.get(MicroplaneConstModelMicropolar.DMIC_STRAIN))
        * ((PolarMicroplaneDamage) mat).getEtuSkw() * strainTanSkewSym3;
    ((IVector) cv.get(MicroplaneConstModelMicropolar.STRESS)).setElement(0, stressVolumetric);
    ((IVector) cv.get(MicroplaneConstModelMicropolar.STRESS)).setElement(1, stressDeviatoric1);
    ((IVector) cv.get(MicroplaneConstModelMicropolar.STRESS)).setElement(2, stressDeviatoric2);
    ((IVector) cv.get(MicroplaneConstModelMicropolar.STRESS)).setElement(3, stressDeviatoric3);
    ((IVector) cv.get(MicroplaneConstModelMicropolar.STRESS)).setElement(4, stressTanSkewSym1);
    ((IVector) cv.get(MicroplaneConstModelMicropolar.STRESS)).setElement(5, stressTanSkewSym2);
    ((IVector) cv.get(MicroplaneConstModelMicropolar.STRESS)).setElement(6, stressTanSkewSym3);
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
    double curvatureNormal = ((IVector) cv.get(MicroplaneConstModelMicropolar.STRAINS)).getElement(7);
    double curvatureTanSym1 = ((IVector) cv.get(MicroplaneConstModelMicropolar.STRAINS)).getElement(8);
    double curvatureTanSym2 = ((IVector) cv.get(MicroplaneConstModelMicropolar.STRAINS)).getElement(9);
    double curvatureTanSym3 = ((IVector) cv.get(MicroplaneConstModelMicropolar.STRAINS)).getElement(10);
    double curvatureTanSkewSym1 = ((IVector) cv.get(MicroplaneConstModelMicropolar.STRAINS)).getElement(11);
    double curvatureTanSkewSym2 = ((IVector) cv.get(MicroplaneConstModelMicropolar.STRAINS)).getElement(12);
    double curvatureTanSkewSym3 = ((IVector) cv.get(MicroplaneConstModelMicropolar.STRAINS)).getElement(13);
    coupleStressNormal = (1.0 - (Double) cv.get(MicroplaneConstModelMicropolar.DMIC_CURVATURE))
        * ((PolarMicroplaneDamage) mat).getEnphi() * curvatureNormal;
    coupleStressTanSym1 = (1.0 - (Double) cv.get(MicroplaneConstModelMicropolar.DMIC_CURVATURE))
        * ((PolarMicroplaneDamage) mat).getEtphiSym() * curvatureTanSym1;
    coupleStressTanSym2 = (1.0 - (Double) cv.get(MicroplaneConstModelMicropolar.DMIC_CURVATURE))
        * ((PolarMicroplaneDamage) mat).getEtphiSym() * curvatureTanSym2;
    coupleStressTanSym3 = (1.0 - (Double) cv.get(MicroplaneConstModelMicropolar.DMIC_CURVATURE))
        * ((PolarMicroplaneDamage) mat).getEtphiSym() * curvatureTanSym3;
    coupleStressTanSkewSym1 = (1.0 - (Double) cv.get(MicroplaneConstModelMicropolar.DMIC_CURVATURE))
        * ((PolarMicroplaneDamage) mat).getEtphiSkw() * curvatureTanSkewSym1;
    coupleStressTanSkewSym2 = (1.0 - (Double) cv.get(MicroplaneConstModelMicropolar.DMIC_CURVATURE))
        * ((PolarMicroplaneDamage) mat).getEtphiSkw() * curvatureTanSkewSym2;
    coupleStressTanSkewSym3 = (1.0 - (Double) cv.get(MicroplaneConstModelMicropolar.DMIC_CURVATURE))
        * ((PolarMicroplaneDamage) mat).getEtphiSkw() * curvatureTanSkewSym3;
    ((IVector) cv.get(MicroplaneConstModelMicropolar.STRESS)).setElement(7, coupleStressNormal);
    ((IVector) cv.get(MicroplaneConstModelMicropolar.STRESS)).setElement(8, coupleStressTanSym1);
    ((IVector) cv.get(MicroplaneConstModelMicropolar.STRESS)).setElement(9, coupleStressTanSym2);
    ((IVector) cv.get(MicroplaneConstModelMicropolar.STRESS)).setElement(10, coupleStressTanSym3);
    ((IVector) cv.get(MicroplaneConstModelMicropolar.STRESS)).setElement(11, coupleStressTanSkewSym1);
    ((IVector) cv.get(MicroplaneConstModelMicropolar.STRESS)).setElement(12, coupleStressTanSkewSym2);
    ((IVector) cv.get(MicroplaneConstModelMicropolar.STRESS)).setElement(13, coupleStressTanSkewSym3);
  }

  /** {@inheritDoc} */
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof PolarPlaneStrainMicroplane || am instanceof PolarPlaneStressMicroplane) {
      return true;
    }
    return false;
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

}
