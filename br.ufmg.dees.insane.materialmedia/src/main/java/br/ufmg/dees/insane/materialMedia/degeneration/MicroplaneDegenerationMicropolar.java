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

package br.ufmg.dees.insane.materialMedia.degeneration;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.Micromorphic;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.MicroplaneConstModelMicropolar;
import br.ufmg.dees.insane.materialMedia.materialpoint.MaterialPoint;
import br.ufmg.dees.insane.materialMedia.materialpoint.MicroplaneMaterialPoint;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.text.NumberFormat;
import java.util.HashMap;
import java.util.ListIterator;
import java.util.Locale;

/**
 * @author Jamile Fuina 28/08/2008
 */
public abstract class MicroplaneDegenerationMicropolar extends MicroplaneDegeneration {

  private static final long serialVersionUID = 1L;

  /**
   * It indicates if is the first iteration of first step of process incremental
   * iterative.
   */
  private int iterationFirst;

  /** The secant constitutive modulus related with the translatory motions. */
  public static final String EU_SECANT = "EU_SECANT";

  /** The secant constitutive modulus related with the micropolar rotations. */
  public static final String EPHI_SECANT = "EPHI_SECANT";

  /** {@inheritDoc} */
  @Override
  public IVector mountDualInternalVariableVector(IVector v) throws Exception {
    for (int i = 0; i < v.getSize(); i++) {
      if (Math.abs(v.getElement(i)) <= 1.0e-15) {
        v.setElement(i, 0.0);
      }
    }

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
    this.mountModulusSecant();
    IMatrix csStr = this.fourthOrderTensorToMatrix9x9(
        (Tensor) this.getRepresentation().getConstitutiveVariables().get(MicroplaneDegenerationMicropolar.EU_SECANT));
    IMatrix csStress = ((Micromorphic) this.getRepresentation().getAnalysisModel()).reducedStressXStrainOperator(csStr);
    IMatrix csCoupStr = this.fourthOrderTensorToMatrix9x9(
        (Tensor) this.getRepresentation().getConstitutiveVariables().get(MicroplaneDegenerationMicropolar.EPHI_SECANT));
    IMatrix csCoupStress = ((Micromorphic) this.getRepresentation().getAnalysisModel())
        .reducedCoupleStressXCurvaturesOperator(csCoupStr);
    IMatrix csCoupStress2 = ((Micromorphic) this.getRepresentation().getAnalysisModel())
        .getFactorCoupleStressXCurvaturesOperator(csCoupStress, this.getMaterial().getPt());
    sigma.mul(csStress, strain);
    coupleStress.mul(csCoupStress2, curvature);
    stress = ((Micromorphic) this.getRepresentation().getAnalysisModel()).groupVectorMicropolar(sigma, coupleStress);

    NumberFormat format;
    format = NumberFormat.getNumberInstance(Locale.UK);
    format.setMaximumFractionDigits(6);
    format.setMinimumFractionDigits(6);
    IVector temp = new IVector(stress.getSize());
    for (int i = 0; i < stress.getSize(); i++) {
      temp.setElement(i, Double.parseDouble(format.format(stress.getElement(i))));
    }
    stress = temp;

    this.getRepresentation().getConstitutiveVariables().put(Degeneration.IVAR, v);
    this.getRepresentation().getConstitutiveVariables().put(Degeneration.DIVAR, stress);
    return stress;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix mountC() throws Exception {
    Representation repr = this.getRepresentation();
    AnalysisModel am = repr.getAnalysisModel();
    return ((MicroplaneConstModelMicropolar) this.getMaterialPoint(0).getCm()).mountC(am, this.getMaterial(), null);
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
        mpt.setConstitutiveVariables(MicroplaneConstModelMicropolar.NORMAL, normal);
      }
      Tensor euTan = this.mountEuTangent();
      IMatrix euTanM = this.fourthOrderTensorToMatrix9x9(euTan);
      Tensor ePhiTan = this.mountEPhiTangent();
      IMatrix ePhiTanM = this.fourthOrderTensorToMatrix9x9(ePhiTan);
      IMatrix ctStress = ((Micromorphic) this.getRepresentation().getAnalysisModel())
          .reducedStressXStrainOperator(euTanM);
      IMatrix ctCoupStress = ((Micromorphic) this.getRepresentation().getAnalysisModel())
          .reducedCoupleStressXCurvaturesOperator(ePhiTanM);
      IMatrix csCoupStress2 = ((Micromorphic) this.getRepresentation().getAnalysisModel())
          .getFactorCoupleStressXCurvaturesOperator(ctCoupStress, this.getMaterial().getPt());
      ct = ((Micromorphic) this.getRepresentation().getAnalysisModel()).groupIMatrixMicropolar(ctStress, csCoupStress2);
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
      Tensor aux2 = ((MicroplaneConstModelMicropolar) mpt.getCm()).mount2TermEuTan(mpt.getContinuousPointModel(),
          mpt.getMaterial(), mpt.getConstitutiveVariables());
      Tensor aux7 = aux2.scale(mpt.getWgt());
      aux1.add(aux7);
    }
    Tensor aux8 = aux1.scale(factor);
    Tensor euTan = ((Tensor) this.getRepresentation()
        .getConstitutiveVariables(MicroplaneDegenerationMicropolar.EU_SECANT)).sub3(aux8);
    return euTan;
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
      Tensor aux2 = ((MicroplaneConstModelMicropolar) mpt.getCm()).mountEPhiTan(mpt.getContinuousPointModel(),
          mpt.getMaterial(), mpt.getConstitutiveVariables());
      Tensor aux3 = aux2.scale(mpt.getWgt());
      aux1.add(aux3);
    }
    Tensor aux4 = aux1.scale(factor);
    Tensor ePhiTan = ((Tensor) this.getRepresentation()
        .getConstitutiveVariables(MicroplaneDegenerationMicropolar.EPHI_SECANT)).sub3(aux4);
    return ePhiTan;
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
    Tensor aux7 = new Tensor(4);
    while (mps.hasNext()) {
      MicroplaneMaterialPoint mpt = (MicroplaneMaterialPoint) mps.next();
      IVector normal = mpt.getNormal();
      mpt.setConstitutiveVariables(MicroplaneConstModelMicropolar.NORMAL, normal);
      ((MicroplaneConstModelMicropolar) mpt.getCm()).mountModulusSecant(mpt.getContinuousPointModel(),
          mpt.getMaterial(), mpt.getConstitutiveVariables());
      Tensor aux2 = ((Tensor) mpt.getConstitutiveVariables(MicroplaneConstModelMicropolar.EU_SECANT))
          .scale(mpt.getWgt());
      aux1.add(aux2);
      Tensor aux8 = ((Tensor) mpt.getConstitutiveVariables(MicroplaneConstModelMicropolar.EPHI_SECANT))
          .scale(mpt.getWgt());
      aux7.add(aux8);
    }
    Tensor aux3 = aux1.scale(factor);
    this.getRepresentation().getConstitutiveVariables().put(MicroplaneDegenerationMicropolar.EU_SECANT, aux3);
    Tensor aux9 = aux7.scale(factor);
    this.getRepresentation().getConstitutiveVariables().put(MicroplaneDegenerationMicropolar.EPHI_SECANT, aux9);
  }

  /** {@inheritDoc} */
  @Override
  public void init() {
    this.iterationFirst = 1;
    this.getRepresentation().setConstitutiveVariables(new HashMap<Object, Object>(4));
    this.getRepresentation().setPreviousVariables(new HashMap<Object, Object>(2));
    this.getRepresentation().getConstitutiveVariables().put(MicroplaneDegenerationMicropolar.EU_SECANT, new Tensor(4));
    this.getRepresentation().getConstitutiveVariables().put(MicroplaneDegenerationMicropolar.EPHI_SECANT,
        new Tensor(4));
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

    if (((Double) mp.getConstitutiveVariables(MicroplaneConstModelMicropolar.EQUIVALENT_STRAIN)) > ((Double) mp
        .getPreviousVariables(MicroplaneConstModelMicropolar.KMIC_STRAIN))) {
      kmicStrain = ((Double) mp.getConstitutiveVariables(MicroplaneConstModelMicropolar.EQUIVALENT_STRAIN));
    } else {
      kmicStrain = ((Double) mp.getPreviousVariables(MicroplaneConstModelMicropolar.KMIC_STRAIN));
    }
    mp.setConstitutiveVariables(MicroplaneConstModelMicropolar.KMIC_STRAIN, kmicStrain);
    if (((Double) mp.getConstitutiveVariables(MicroplaneConstModelMicropolar.EQUIVALENT_CURVATURE)) > ((Double) mp
        .getPreviousVariables(MicroplaneConstModelMicropolar.KMIC_CURVATURE))) {
      kmicCurvature = ((Double) mp.getConstitutiveVariables(MicroplaneConstModelMicropolar.EQUIVALENT_CURVATURE));
    } else {
      kmicCurvature = ((Double) mp.getPreviousVariables(MicroplaneConstModelMicropolar.KMIC_CURVATURE));
    }
    mp.setConstitutiveVariables(MicroplaneConstModelMicropolar.KMIC_CURVATURE, kmicCurvature);

  }

  /** {@inheritDoc} */
  @Override
  public abstract IVector getMPInternalVariables(String mplabel, IVector dgintvar);

  /** {@inheritDoc} */
  @Override
  public abstract Object clone() throws CloneNotSupportedException;

}
