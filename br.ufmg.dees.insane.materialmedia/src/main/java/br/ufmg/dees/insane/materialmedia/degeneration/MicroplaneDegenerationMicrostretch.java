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

package br.ufmg.dees.insane.materialmedia.degeneration;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.Micromorphic;
import br.ufmg.dees.insane.continuouspointmodel.MicroplanePoint;
import br.ufmg.dees.insane.continuouspointmodel.MicroplanePointMicrostretch;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.MicroplaneConstModelMicrostretch;
import br.ufmg.dees.insane.materialmedia.materialpoint.MaterialPoint;
import br.ufmg.dees.insane.materialmedia.materialpoint.MicroplaneMaterialPoint;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.util.HashMap;
import java.util.ListIterator;

/**
 * @author Jamile Fuina 05/08/2008
 */
public abstract class MicroplaneDegenerationMicrostretch extends MicroplaneDegeneration {

  private static final long serialVersionUID = 1L;

  /**
   * It indicates if is the first iteration of first step of process incremental
   * iterative.
   */
  private int iterationFirst;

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

  /** {@inheritDoc} */
  @Override
  public IVector mountDualInternalVariableVector(IVector v) throws Exception {
    IVector stress = new IVector(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables());
    IVector sigma = new IVector(((Micromorphic) this.getRepresentation().getAnalysisModel()).getNumberStressOrStrain());
    IVector coupleStress = new IVector(
        ((Micromorphic) this.getRepresentation().getAnalysisModel()).getNumberCoupleStressOrCurvatures());
    ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
    while (mps.hasNext()) {
      MicroplaneMaterialPoint mpt = (MicroplaneMaterialPoint) mps.next();
      this.getMPInternalVariables(mpt.getLabel(), v);
      this.damageMultiplier(mpt.getLabel());
      mpt.getCm().mountDualInternalVariableVector(v, mpt.getContinuousPointModel(), mpt.getMaterial(),
          mpt.getConstitutiveVariablesMap(), mpt.getPreviousVariablesMap());
    }
    IVector aux2 = this.getRepresentation().getAnalysisModel().expandVector(v);
    IVector strain = ((Micromorphic) this.getRepresentation().getAnalysisModel()).getStressOrStrainVector(aux2);
    IVector curvature = ((Micromorphic) this.getRepresentation().getAnalysisModel())
        .getCoupleStressOrCurvaturesVector(aux2);
    double microexpansion = aux2.getElement(18);
    IVector gradMicroexpansion = ((Micromorphic) this.getRepresentation().getAnalysisModel())
        .getMicroforceOrGradMicroexpansionVector(aux2);
    this.mountModulusSecant();
    IMatrix csStr = this.fourthOrderTensorToMatrix9x9(
        (Tensor) this.getRepresentation().getConstitutiveVariables().get(MicroplaneDegenerationMicrostretch.EU_SECANT));
    IMatrix csStress = ((Micromorphic) this.getRepresentation().getAnalysisModel()).reducedStressXStrainOperator(csStr);
    IMatrix csCoupStr = this.fourthOrderTensorToMatrix9x9((Tensor) this.getRepresentation().getConstitutiveVariables()
        .get(MicroplaneDegenerationMicrostretch.EPHI_SECANT));
    IMatrix csCoupStress = ((Micromorphic) this.getRepresentation().getAnalysisModel())
        .reducedCoupleStressXCurvaturesOperator(csCoupStr);
    IMatrix csCoupStress2 = ((Micromorphic) this.getRepresentation().getAnalysisModel())
        .getFactorCoupleStressXCurvaturesOperator(csCoupStress, this.getMaterial().getPt());
    sigma.mul(csStress, strain);
    IMatrix csSigmaMicroexp = ((MicroplanePoint) this.getMaterialPoint(0).getContinuousPointModel())
        .toMatrix((Tensor) this.getRepresentation().getConstitutiveVariables()
            .get(MicroplaneDegenerationMicrostretch.ESIGMAEXP_SECANT));
    IVector csSigmaMicroexpReduced = ((Micromorphic) this.getRepresentation().getAnalysisModel())
        .reducedStressXMicroexpansionOperator(csSigmaMicroexp);
    IVector csSM = csSigmaMicroexpReduced.scaleVector(microexpansion);
    sigma.add(csSM);
    coupleStress.mul(csCoupStress2, curvature);
    double microstress = ((Tensor) this.getRepresentation().getConstitutiveVariables()
        .get(MicroplaneDegenerationMicrostretch.EMICROSTRESS_SECANT)).getElement(0, 0) * microexpansion;
    microstress = microstress + csSigmaMicroexpReduced.dot(strain);
    IMatrix csGradMicroexp = ((MicroplanePoint) this.getMaterialPoint(0).getContinuousPointModel())
        .toMatrix((Tensor) this.getRepresentation().getConstitutiveVariables()
            .get(MicroplaneDegenerationMicrostretch.EMICROFORCE_SECANT));
    IMatrix csGradMicroexp2 = ((Micromorphic) this.getRepresentation().getAnalysisModel())
        .reducedMicroStressXGradMicroexpansionOperator(csGradMicroexp);
    IVector microforce = csGradMicroexp2.mul(gradMicroexpansion);
    stress = ((Micromorphic) this.getRepresentation().getAnalysisModel()).groupVectorMicrostretch(sigma, coupleStress,
        microstress, microforce);
    this.getRepresentation().getConstitutiveVariables().put(Degeneration.IVAR, v);
    this.getRepresentation().getConstitutiveVariables().put(Degeneration.DIVAR, stress);
    return stress;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix mountC() throws Exception {
    Representation repr = this.getRepresentation();
    AnalysisModel am = repr.getAnalysisModel();
    return ((MicroplaneConstModelMicrostretch) this.getMaterialPoint(0).getCm()).mountC(am, this.getMaterial(), null);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix mountCt() throws Exception {
    if (this.iterationFirst != 1) {
      IMatrix ct = new IMatrix(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables(),
          this.getRepresentation().getAnalysisModel().getNumberOfInternalVariables());
      ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
      while (mps.hasNext()) {
        MicroplaneMaterialPoint mpt = (MicroplaneMaterialPoint) mps.next();
        IVector normal = mpt.getNormal();
        mpt.setConstitutiveVariables(MicroplaneConstModelMicrostretch.NORMAL, normal);
      }
      Tensor euTan = this.mountEuTangent();
      IMatrix euTanM = this.fourthOrderTensorToMatrix9x9(euTan);
      Tensor eSigmaPhiTan = this.mountEsigmaPhiTan();
      IMatrix eSigmaPhiTanM = ((MicroplanePointMicrostretch) this.getMaterialPoint(0).getContinuousPointModel())
          .toMatrix(eSigmaPhiTan);
      Tensor ePhiTan = this.mountEPhiTangent();
      IMatrix ePhiTanM = this.fourthOrderTensorToMatrix9x9(ePhiTan);
      double eMicrostressTan = this.mountEmicrostressTangent();
      Tensor eMicrostressGammaTan = this.mountEmicrostressGammaTan();
      IMatrix eMicrostressGammaTanM = ((MicroplanePointMicrostretch) this.getMaterialPoint(0).getContinuousPointModel())
          .toMatrix(eMicrostressGammaTan);
      Tensor eLambdaTan = this.mountELambdaTan();
      IMatrix eLambdaTanM = ((MicroplanePointMicrostretch) this.getMaterialPoint(0).getContinuousPointModel())
          .toMatrix(eLambdaTan);
      IMatrix ctStress = ((Micromorphic) this.getRepresentation().getAnalysisModel())
          .reducedStressXStrainOperator(euTanM);
      IVector eSigmaPhiTanV = ((Micromorphic) this.getRepresentation().getAnalysisModel())
          .reducedStressXMicroexpansionOperator(eSigmaPhiTanM);
      IMatrix ctCoupStress = ((Micromorphic) this.getRepresentation().getAnalysisModel())
          .reducedCoupleStressXCurvaturesOperator(ePhiTanM);
      IMatrix csCoupStress2 = ((Micromorphic) this.getRepresentation().getAnalysisModel())
          .getFactorCoupleStressXCurvaturesOperator(ctCoupStress, this.getMaterial().getPt());
      IVector eMicrostressGammaTanV = ((Micromorphic) this.getRepresentation().getAnalysisModel())
          .reducedStressXMicroexpansionOperator(eMicrostressGammaTanM);
      IMatrix eLambdaTanM2 = ((Micromorphic) this.getRepresentation().getAnalysisModel())
          .reducedMicroStressXGradMicroexpansionOperator(eLambdaTanM);
      ct = ((Micromorphic) this.getRepresentation().getAnalysisModel()).groupIMatrixMicrostretch(ctStress,
          eSigmaPhiTanV, csCoupStress2, eMicrostressTan, eMicrostressGammaTanV, eLambdaTanM2);
      return ct;
    } else {
      this.iterationFirst = 0;
      return this.mountC();
    }

  }

  /**
   * Mounts the tangent constitutive modulus related with the translatory
   * motions (stress x strain).
   * 
   * @return The tangent constitutive modulus related with the translatory
   *         motions.
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the
   *           execution when runned by web Service - substitution of
   *           system.exit)
   */
  private Tensor mountEuTangent() throws Exception {
    Tensor aux1 = new Tensor(4);
    double factor = 6.0 / this.getRadius();
    ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
    while (mps.hasNext()) {
      MicroplaneMaterialPoint mpt = (MicroplaneMaterialPoint) mps.next();
      Tensor aux2 = ((MicroplaneConstModelMicrostretch) mpt.getCm()).mount2TermEuTan(mpt.getContinuousPointModel(),
          mpt.getMaterial(), mpt.getConstitutiveVariables());
      Tensor aux7 = aux2.scale(mpt.getWgt());
      aux1.add(aux7);
    }
    Tensor aux8 = aux1.scale(factor);
    Tensor euTan = ((Tensor) this.getRepresentation()
        .getConstitutiveVariables(MicroplaneDegenerationMicrostretch.EU_SECANT)).sub3(aux8);
    return euTan;
  }

  /**
   * Mounts the tangent constitutive modulus related with the translatory
   * motions and volumetric microexpansion and used to calculate the stress
   * related with the translatory motions.
   * 
   * @return The tangent constitutive modulus related with the translatory
   *         motions and volumetric microexpansion and used to calculate the
   *         stress related with the translatory motions.
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the
   *           execution when runned by web Service - substitution of
   *           system.exit)
   */
  private Tensor mountEsigmaPhiTan() throws Exception {
    Tensor aux1 = new Tensor(2);
    double factor = 6.0 / this.getRadius();
    ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
    while (mps.hasNext()) {
      MicroplaneMaterialPoint mpt = (MicroplaneMaterialPoint) mps.next();
      Tensor aux2 = ((MicroplaneConstModelMicrostretch) mpt.getCm()).mountEstressPhiTan(mpt.getContinuousPointModel(),
          mpt.getMaterial(), mpt.getConstitutiveVariables());
      Tensor aux3 = aux2.scale(mpt.getWgt());
      aux1.add(aux3);
    }
    Tensor aux4 = aux1.scale(factor);
    Tensor eSigmaPhiTan = ((Tensor) this.getRepresentation()
        .getConstitutiveVariables(MicroplaneDegenerationMicrostretch.ESIGMAEXP_SECANT)).sub3(aux4);
    return eSigmaPhiTan;
  }

  /**
   * Mounts the tangent constitutive modulus related with the micropolar
   * rotations (couplestress x microcurvature).
   * 
   * @return The tangent constitutive modulus related with the micropolar
   *         rotations.
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the
   *           execution when runned by web Service - substitution of
   *           system.exit)
   */
  private Tensor mountEPhiTangent() throws Exception {
    Tensor aux1 = new Tensor(4);
    double factor = 6.0 / this.getRadius();
    ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
    while (mps.hasNext()) {
      MicroplaneMaterialPoint mpt = (MicroplaneMaterialPoint) mps.next();
      Tensor aux2 = ((MicroplaneConstModelMicrostretch) mpt.getCm()).mountEPhiTan(mpt.getContinuousPointModel(),
          mpt.getMaterial(), mpt.getConstitutiveVariables());
      Tensor aux3 = aux2.scale(mpt.getWgt());
      aux1.add(aux3);
    }
    Tensor aux4 = aux1.scale(factor);
    Tensor ePhiTan = ((Tensor) this.getRepresentation()
        .getConstitutiveVariables(MicroplaneDegenerationMicrostretch.EPHI_SECANT)).sub3(aux4);
    return ePhiTan;
  }

  /**
   * Mounts the tangent constitutive modulus related with the micropolar
   * rotations (microstress x microexpansion).
   * 
   * @return The tangent constitutive modulus related with the micropolar
   *         rotations.
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the
   *           execution when runned by web Service - substitution of
   *           system.exit)
   */
  private double mountEmicrostressTangent() throws Exception {
    double aux1 = 0.0;
    double factor = 6.0 / this.getRadius();
    ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
    while (mps.hasNext()) {
      MicroplaneMaterialPoint mpt = (MicroplaneMaterialPoint) mps.next();
      double aux2 = ((MicroplaneConstModelMicrostretch) mpt.getCm()).mountEMicrostressTan(mpt.getContinuousPointModel(),
          mpt.getMaterial(), mpt.getConstitutiveVariables());
      double aux3 = aux2 * mpt.getWgt();
      aux1 = aux1 + aux3;
    }
    double aux4 = aux1 * factor;
    double eMicrostressTan = ((Tensor) this.getRepresentation()
        .getConstitutiveVariables(MicroplaneDegenerationMicrostretch.EMICROSTRESS_SECANT)).getElement(0, 0) - aux4;
    return eMicrostressTan;
  }

  /**
   * Mounts the tangent constitutive modulus related with the translatory
   * motions and volumetric microexpansion and used to calculate the microstress
   * related with the volumetric microexpansion.
   * 
   * @return The tangent constitutive modulus related with the translatory
   *         motions and volumetric microexpansion and used to calculate the
   *         microstress related with the volumetric microexpansion.
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the
   *           execution when runned by web Service - substitution of
   *           system.exit)
   */
  private Tensor mountEmicrostressGammaTan() throws Exception {
    Tensor aux1 = new Tensor(2);
    double factor = 6.0 / this.getRadius();
    ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
    while (mps.hasNext()) {
      MicroplaneMaterialPoint mpt = (MicroplaneMaterialPoint) mps.next();
      Tensor aux2 = ((MicroplaneConstModelMicrostretch) mpt.getCm())
          .mountEmicrostressGammaTan(mpt.getContinuousPointModel(), mpt.getMaterial(), mpt.getConstitutiveVariables());
      Tensor aux3 = aux2.scale(mpt.getWgt());
      aux1.add(aux3);
    }
    Tensor aux4 = aux1.scale(factor);
    Tensor eMicrostressGammaTan = ((Tensor) this.getRepresentation()
        .getConstitutiveVariables(MicroplaneDegenerationMicrostretch.ESIGMAEXP_SECANT)).sub3(aux4);
    return eMicrostressGammaTan;
  }

  /**
   * Mounts the tangent constitutive modulus related with the gradient of the
   * volumetric microexpansion (microforce x gradient of the volumetric
   * microexpansion).
   * 
   * @return The tangent constitutive modulus related with the gradient of the
   *         volumetric microexpansion.
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the
   *           execution when runned by web Service - substitution of
   *           system.exit)
   */
  private Tensor mountELambdaTan() throws Exception {
    Tensor aux1 = new Tensor(2);
    double factor = 6.0 / this.getRadius();
    ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
    while (mps.hasNext()) {
      MicroplaneMaterialPoint mpt = (MicroplaneMaterialPoint) mps.next();
      Tensor aux2 = ((MicroplaneConstModelMicrostretch) mpt.getCm()).mountELambdaTan(mpt.getContinuousPointModel(),
          mpt.getMaterial(), mpt.getConstitutiveVariables());
      Tensor aux3 = aux2.scale(mpt.getWgt());
      aux1.add(aux3);
    }
    Tensor aux4 = aux1.scale(factor);
    Tensor eLambdaTan = ((Tensor) this.getRepresentation()
        .getConstitutiveVariables(MicroplaneDegenerationMicrostretch.EMICROFORCE_SECANT)).sub3(aux4);
    return eLambdaTan;
  }

  /**
   * Mounts the secant constitutive modulus for the informed internal variable.
   * 
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the
   *           execution when runned by web Service - substitution of
   *           system.exit)
   */
  private void mountModulusSecant() throws Exception {
    double factor = 6.0 / this.getRadius();
    ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
    Tensor aux1 = new Tensor(4);
    Tensor aux4 = new Tensor(2);
    Tensor aux7 = new Tensor(4);
    Tensor aux10 = new Tensor(0);
    Tensor aux13 = new Tensor(2);
    while (mps.hasNext()) {
      MicroplaneMaterialPoint mpt = (MicroplaneMaterialPoint) mps.next();
      IVector normal = mpt.getNormal();
      mpt.setConstitutiveVariables(MicroplaneConstModelMicrostretch.NORMAL, normal);
      ((MicroplaneConstModelMicrostretch) mpt.getCm()).mountModulusSecant(mpt.getContinuousPointModel(),
          mpt.getMaterial(), mpt.getConstitutiveVariables());
      Tensor aux2 = ((Tensor) mpt.getConstitutiveVariables(MicroplaneConstModelMicrostretch.EU_SECANT))
          .scale(mpt.getWgt());
      aux1.add(aux2);
      Tensor aux5 = ((Tensor) mpt.getConstitutiveVariables(MicroplaneConstModelMicrostretch.ESIGMAEXP_SECANT))
          .scale(mpt.getWgt());
      aux4.add(aux5);
      Tensor aux8 = ((Tensor) mpt.getConstitutiveVariables(MicroplaneConstModelMicrostretch.EPHI_SECANT))
          .scale(mpt.getWgt());
      aux7.add(aux8);
      Tensor aux11 = ((Tensor) mpt.getConstitutiveVariables(MicroplaneConstModelMicrostretch.EMICROSTRESS_SECANT))
          .scale(mpt.getWgt());
      aux10.add(aux11);
      Tensor aux14 = ((Tensor) mpt.getConstitutiveVariables(MicroplaneConstModelMicrostretch.EMICROFORCE_SECANT))
          .scale(mpt.getWgt());
      aux13.add(aux14);
    }
    Tensor aux3 = aux1.scale(factor);
    this.getRepresentation().getConstitutiveVariables().put(MicroplaneDegenerationMicrostretch.EU_SECANT, aux3);
    Tensor aux6 = aux4.scale(factor);
    this.getRepresentation().getConstitutiveVariables().put(MicroplaneDegenerationMicrostretch.ESIGMAEXP_SECANT, aux6);
    Tensor aux9 = aux7.scale(factor);
    this.getRepresentation().getConstitutiveVariables().put(MicroplaneDegenerationMicrostretch.EPHI_SECANT, aux9);
    Tensor aux12 = aux10.scale(factor);
    this.getRepresentation().getConstitutiveVariables().put(MicroplaneDegenerationMicrostretch.EMICROSTRESS_SECANT,
        aux12);
    Tensor aux15 = aux13.scale(factor);
    this.getRepresentation().getConstitutiveVariables().put(MicroplaneDegenerationMicrostretch.EMICROFORCE_SECANT,
        aux15);
  }

  /** {@inheritDoc} */
  @Override
  public void init() {
    this.iterationFirst = 1;
    this.getRepresentation().setConstitutiveVariables(new HashMap<Object, Object>(7));
    this.getRepresentation().setPreviousVariables(new HashMap<Object, Object>(2));
    this.getRepresentation().getConstitutiveVariables().put(MicroplaneDegenerationMicrostretch.EU_SECANT,
        new Tensor(4));
    this.getRepresentation().getConstitutiveVariables().put(MicroplaneDegenerationMicrostretch.ESIGMAEXP_SECANT,
        new Tensor(2));
    this.getRepresentation().getConstitutiveVariables().put(MicroplaneDegenerationMicrostretch.EPHI_SECANT,
        new Tensor(4));
    this.getRepresentation().getConstitutiveVariables().put(MicroplaneDegenerationMicrostretch.EMICROSTRESS_SECANT,
        new Tensor(0));
    this.getRepresentation().getConstitutiveVariables().put(MicroplaneDegenerationMicrostretch.EMICROFORCE_SECANT,
        new Tensor(2));
    this.getRepresentation().getConstitutiveVariables().put(Degeneration.IVAR,
        new IVector(this.getRepresentation().getAnalysisModel().getNumberOfInternalVariables()));
    this.getRepresentation().getConstitutiveVariables().put(Degeneration.DIVAR,
        new IVector(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables()));
    ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
    while (mps.hasNext()) {
      MaterialPoint mp = mps.next();
      mp.init();
    }
  }

  /** {@inheritDoc} */
  @Override
  public void update() {
    ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
    while (mps.hasNext()) {
      MaterialPoint mp = mps.next();
      mp.update();
    }
  }

  /**
   * It calculates a history variable which corresponds to the maximum value of
   * equivalent strain reached in the previous history of the material.
   * 
   * @param mplabel The label's microplane.
   */
  public void damageMultiplier(String mplabel) {
    MicroplaneMaterialPoint mp = (MicroplaneMaterialPoint) this.getMaterialPoint(mplabel);
    double kmicStrain = 0.0;
    double kmicCurvature = 0.0;
    double kmicMicroexpansionGrad = 0.0;

    if (((Double) mp.getConstitutiveVariables(MicroplaneConstModelMicrostretch.EQUIVALENT_STRAIN)) > ((Double) mp
        .getPreviousVariables(MicroplaneConstModelMicrostretch.KMIC_STRAIN))) {
      kmicStrain = ((Double) mp.getConstitutiveVariables(MicroplaneConstModelMicrostretch.EQUIVALENT_STRAIN));
    } else {
      kmicStrain = ((Double) mp.getPreviousVariables(MicroplaneConstModelMicrostretch.KMIC_STRAIN));
    }
    mp.setConstitutiveVariables(MicroplaneConstModelMicrostretch.KMIC_STRAIN, kmicStrain);
    if (((Double) mp.getConstitutiveVariables(MicroplaneConstModelMicrostretch.EQUIVALENT_CURVATURE)) > ((Double) mp
        .getPreviousVariables(MicroplaneConstModelMicrostretch.KMIC_CURVATURE))) {
      kmicCurvature = ((Double) mp.getConstitutiveVariables(MicroplaneConstModelMicrostretch.EQUIVALENT_CURVATURE));
    } else {
      kmicCurvature = ((Double) mp.getPreviousVariables(MicroplaneConstModelMicrostretch.KMIC_CURVATURE));
    }
    mp.setConstitutiveVariables(MicroplaneConstModelMicrostretch.KMIC_CURVATURE, kmicCurvature);
    if (((Double) mp
        .getConstitutiveVariables(MicroplaneConstModelMicrostretch.EQUIVALENT_MICROEXPANSION_GRAD)) > ((Double) mp
            .getPreviousVariables(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION_GRAD))) {
      kmicMicroexpansionGrad = ((Double) mp
          .getConstitutiveVariables(MicroplaneConstModelMicrostretch.EQUIVALENT_MICROEXPANSION_GRAD));
    } else {
      kmicMicroexpansionGrad = ((Double) mp
          .getPreviousVariables(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION_GRAD));
    }
    mp.setConstitutiveVariables(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION_GRAD, kmicMicroexpansionGrad);

  }

  /** {@inheritDoc} */
  @Override
  public abstract IVector getMPInternalVariables(String mplabel, IVector dgintvar);

  /** {@inheritDoc} */
  @Override
  public abstract Object clone() throws CloneNotSupportedException;

}
