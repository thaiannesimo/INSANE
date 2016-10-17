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
import br.ufmg.dees.insane.continuouspointmodel.MicroplanePointOzbolt;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.MicroplaneConstModelOzbolt;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.MicroplaneMaterial;
import br.ufmg.dees.insane.materialMedia.materialpoint.MaterialPoint;
import br.ufmg.dees.insane.materialMedia.materialpoint.MicroplaneMaterialPoint;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.text.NumberFormat;
import java.util.HashMap;
import java.util.ListIterator;
import java.util.Locale;

/**
 * @author Jamile Fuina, Roque Pitangueira 30/01/2007
 */
public class MicroplaneDegenerationOzbolt extends MicroplaneDegeneration {

  private static final long serialVersionUID = 1L;

  /**
   * It indicates if is the first iteration of first step of process incremental
   * iterative.
   */
  private int iterationFirst;

  /** The generalized stress of the MicroplaneDegeneration. */
  public static final String GENERALIZED_STRESS = "GENERALIZED_STRESS";

  /**
   * The constructor.
   */
  public MicroplaneDegenerationOzbolt() {
    this.setMicroplaneCM(new MicroplaneConstModelOzbolt());
    this.setMicroplanePM(new MicroplanePointOzbolt());
  }

  /** {@inheritDoc} */
  @Override
  public IVector mountDualInternalVariableVector(IVector v) throws Exception {

    NumberFormat format;
    format = NumberFormat.getNumberInstance(Locale.UK);
    format.setMaximumFractionDigits(14);
    format.setMinimumFractionDigits(14);
    IVector temp = new IVector(v.getSize());
    for (int i = 0; i < v.getSize(); i++) {
      temp.setElement(i, Double.parseDouble(format.format(v.getElement(i))));
    }
    v = temp;

    this.getRepresentation().getConstitutiveVariables().put(MicroplaneDegenerationOzbolt.GENERALIZED_STRAINS, v);
    IVector aux1 = new IVector(6);
    IVector aux2 = new IVector(6);
    IVector aux3 = new IVector(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables());
    IVector stress = new IVector(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables());
    IVector stressMicroplane = new IVector(4);
    IVector aux4 = new IVector(6);
    double factor = 6.0 / this.getRadius();
    ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
    while (mps.hasNext()) {
      aux1.zero();
      aux2.zero();
      aux3.zero();
      aux4.zero();
      MicroplaneMaterialPoint mpt = (MicroplaneMaterialPoint) mps.next();
      IVector normal = mpt.getNormal();
      this.getMPInternalVariables(mpt.getLabel(), v);
      stressMicroplane = mpt.getCm().mountDualInternalVariableVector(v, mpt.getContinuousPointModel(),
          mpt.getMaterial(), mpt.getConstitutiveVariables(), mpt.getPreviousVariables());
      double m1 = (Double) mpt.getConstitutiveVariables(MicroplaneConstModelOzbolt.M1);
      double m2 = (Double) mpt.getConstitutiveVariables(MicroplaneConstModelOzbolt.M2);
      double m3 = (Double) mpt.getConstitutiveVariables(MicroplaneConstModelOzbolt.M3);
      double n1 = normal.getElement(0);
      double n2 = normal.getElement(1);
      double n3 = normal.getElement(2);
      double k1 = (Double) mpt.getConstitutiveVariables(MicroplaneConstModelOzbolt.K1);
      double k2 = (Double) mpt.getConstitutiveVariables(MicroplaneConstModelOzbolt.K2);
      double k3 = (Double) mpt.getConstitutiveVariables(MicroplaneConstModelOzbolt.K3);
      double tM = stressMicroplane.getElement(2);
      double tL = stressMicroplane.getElement(3);
      aux1.setElement(0, stressMicroplane.getElement(0) * n1 * n1);
      aux1.setElement(1, stressMicroplane.getElement(0) * n2 * n2);
      aux1.setElement(2, stressMicroplane.getElement(0) * n3 * n3);
      aux1.setElement(3, stressMicroplane.getElement(0) * n1 * n2);
      aux1.setElement(4, stressMicroplane.getElement(0) * n1 * n3);
      aux1.setElement(5, stressMicroplane.getElement(0) * n2 * n3);
      aux2.setElement(0, stressMicroplane.getElement(1) * n1 * n1);
      aux2.setElement(1, stressMicroplane.getElement(1) * n2 * n2);
      aux2.setElement(2, stressMicroplane.getElement(1) * n3 * n3);
      aux2.setElement(3, stressMicroplane.getElement(1) * n1 * n2);
      aux2.setElement(4, stressMicroplane.getElement(1) * n1 * n3);
      aux2.setElement(5, stressMicroplane.getElement(1) * n2 * n3);
      aux4.setElement(0, m1 * n1 * tM + k1 * n1 * tL);
      aux4.setElement(1, m2 * n2 * tM + k2 * n2 * tL);
      aux4.setElement(2, m3 * n3 * tM + k3 * n3 * tL);
      aux4.setElement(3, 0.5 * ((m1 * n2 + m2 * n1) * tM + (k1 * n2 + k2 * n1) * tL));
      aux4.setElement(4, 0.5 * ((m1 * n3 + m3 * n1) * tM + (k1 * n3 + k3 * n1) * tL));
      aux4.setElement(5, 0.5 * ((m2 * n3 + m3 * n2) * tM + (k2 * n3 + k3 * n2) * tL));
      aux3.add(this.getRepresentation().getAnalysisModel().reducedVector(aux1),
          this.getRepresentation().getAnalysisModel().reducedVector(aux2));
      aux3.add(aux3, this.getRepresentation().getAnalysisModel().reducedVector(aux4));
      aux3.scale(mpt.getWgt());
      stress.add(aux3);
    }
    stress.scale(factor);
    this.getRepresentation().getConstitutiveVariables().put(MicroplaneDegenerationOzbolt.GENERALIZED_STRESS, stress);
    this.getRepresentation().getConstitutiveVariables().put(Degeneration.IVAR, v);
    this.getRepresentation().getConstitutiveVariables().put(Degeneration.DIVAR, stress);
    return stress;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix mountC() throws Exception {
    Representation repr = this.getRepresentation();
    AnalysisModel am = repr.getAnalysisModel();
    return ((MicroplaneConstModelOzbolt) this.getMaterialPoint(0).getCm()).mountC(am, this.getMaterial(), null);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix mountCt() throws Exception {
    if (this.iterationFirst != 1) {
      IMatrix ct = new IMatrix(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables(),
          this.getRepresentation().getAnalysisModel().getNumberOfInternalVariables());
      double factor = 6.0 / this.getRadius();
      ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
      while (mps.hasNext()) {
        MicroplaneMaterialPoint mpt = (MicroplaneMaterialPoint) mps.next();
        IVector normal = mpt.getNormal();
        mpt.setConstitutiveVariables(MicroplaneConstModelOzbolt.NORMAL, normal);
        IMatrix aux = mpt.getCm().mountCt(mpt.getContinuousPointModel(), mpt.getMaterial(),
            mpt.getConstitutiveVariables(), mpt.getPreviousVariables());
        IMatrix aux1 = this.getRepresentation().getAnalysisModel().reducedDualInternalVariablesOperator(aux);
        aux1.scale(mpt.getWgt());
        aux1.scale(factor);
        ct.add(aux1);
      }
      return ct;
    } else {
      this.iterationFirst = 0;
      return this.mountC();
    }

  }

  /** {@inheritDoc} */
  @Override
  public void init() {
    this.iterationFirst = 1;
    this.getRepresentation().setConstitutiveVariables(new HashMap<Object, Object>(2));
    this.getRepresentation().setPreviousVariables(new HashMap<Object, Object>(2));
    this.getRepresentation().getPreviousVariables().put(MicroplaneDegenerationOzbolt.GENERALIZED_STRAINS,
        new IVector(this.getRepresentation().getAnalysisModel().getNumberOfInternalVariables()));
    this.getRepresentation().getConstitutiveVariables().put(MicroplaneDegenerationOzbolt.GENERALIZED_STRAINS,
        new IVector(this.getRepresentation().getAnalysisModel().getNumberOfInternalVariables()));
    this.getRepresentation().getPreviousVariables().put(MicroplaneDegenerationOzbolt.GENERALIZED_STRESS,
        new IVector(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables()));
    this.getRepresentation().getConstitutiveVariables().put(MicroplaneDegenerationOzbolt.GENERALIZED_STRESS,
        new IVector(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables()));
    ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
    while (mps.hasNext()) {
      MaterialPoint mp = mps.next();
      mp.init();
    }

    this.getRepresentation().getConstitutiveVariables().put(Degeneration.IVAR,
        new IVector(this.getRepresentation().getAnalysisModel().getNumberOfInternalVariables()));
    this.getRepresentation().getConstitutiveVariables().put(Degeneration.DIVAR,
        new IVector(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables()));

  }

  /** {@inheritDoc} */
  @Override
  public void update() {
    this.getRepresentation().getPreviousVariables().put(MicroplaneDegenerationOzbolt.GENERALIZED_STRAINS,
        this.getRepresentation().getConstitutiveVariables().get(MicroplaneDegenerationOzbolt.GENERALIZED_STRAINS));
    this.getRepresentation().getPreviousVariables().put(MicroplaneDegenerationOzbolt.GENERALIZED_STRESS,
        this.getRepresentation().getConstitutiveVariables().get(MicroplaneDegenerationOzbolt.GENERALIZED_STRESS));
    ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
    while (mps.hasNext()) {
      MaterialPoint mp = mps.next();
      mp.update();
    }
  }

  /** {@inheritDoc} */
  @Override
  public IVector getMPInternalVariables(String mplabel, IVector dgintvar) {
    IVector mpintvar = new IVector(4);
    IVector aux = this.getRepresentation().getAnalysisModel().expandVector(dgintvar);
    MicroplaneMaterialPoint mp = (MicroplaneMaterialPoint) this.getMaterialPoint(mplabel);
    IVector normal = mp.getNormal();
    IVector v = this.getRepresentation().getAnalysisModel()
        .reducedVector(((MicroplanePointOzbolt) mp.getContinuousPointModel()).getVolInternalVariableOperator());
    double defVol = v.dot(dgintvar);
    mpintvar.setElement(0, defVol);
    IVector d = this.getRepresentation().getAnalysisModel()
        .reducedVector(((MicroplanePointOzbolt) mp.getContinuousPointModel()).getDevInternalVariableOperator(normal));
    double defDev = d.dot(dgintvar);
    IVector psi = this.discontinuityFunction(defDev, defVol, mp.getMaterial());
    mpintvar.setElement(1, defDev * psi.getElement(0));
    mpintvar.setElement(2,
        this.tanStrainComponents(normal.getElement(0), normal.getElement(1), normal.getElement(2), aux, mp.getLabel())
            .getElement(0) * psi.getElement(1));
    mpintvar.setElement(3,
        this.tanStrainComponents(normal.getElement(0), normal.getElement(1), normal.getElement(2), aux, mp.getLabel())
            .getElement(1) * psi.getElement(1));
    mp.setConstitutiveVariables(MicroplaneConstModelOzbolt.STRAINS, mpintvar);
    IVector mpdintvar = new IVector(4);
    mpdintvar.setElement(0, ((IVector) mp.getConstitutiveVariables(MicroplaneConstModelOzbolt.STRAINS)).getElement(0)
        - ((IVector) mp.getPreviousVariables(MicroplaneConstModelOzbolt.STRAINS)).getElement(0));
    mpdintvar.setElement(1, ((IVector) mp.getConstitutiveVariables(MicroplaneConstModelOzbolt.STRAINS)).getElement(1)
        - ((IVector) mp.getPreviousVariables(MicroplaneConstModelOzbolt.STRAINS)).getElement(1));
    mpdintvar.setElement(2, ((IVector) mp.getConstitutiveVariables(MicroplaneConstModelOzbolt.STRAINS)).getElement(2)
        - ((IVector) mp.getPreviousVariables(MicroplaneConstModelOzbolt.STRAINS)).getElement(2));
    mpdintvar.setElement(3, ((IVector) mp.getConstitutiveVariables(MicroplaneConstModelOzbolt.STRAINS)).getElement(3)
        - ((IVector) mp.getPreviousVariables(MicroplaneConstModelOzbolt.STRAINS)).getElement(3));
    mp.setConstitutiveVariables(MicroplaneConstModelOzbolt.INC_STRAINS, mpdintvar);
    return mpintvar;
  }

  /** {@inheritDoc} */
  @Override
  public Object clone() throws CloneNotSupportedException {
    MicroplaneDegenerationOzbolt mpdg = new MicroplaneDegenerationOzbolt();
    mpdg.setLabel(this.getLabel());
    mpdg.setOriginalLabel(this.getOriginalLabel());
    mpdg.setRepresentation(this.getRepresentation());
    mpdg.setMaterial(this.getMaterial());
    mpdg.setNumMaxMicroplanes(this.getNumMaxMicroplanes());
    mpdg.setRadius(this.getRadius());
    mpdg.setThickness(this.getThickness());
    return mpdg;
  }

  /**
   * It calculates the discontinuity functions that introduces a relaxes the
   * kinematic constraint.
   * 
   * @param ed Deviatoric strain.
   * @param mat The material's microplane.
   * @param ev Volumetric strain.
   * @return The discontinuity functions that introduces a relaxes the kinematic
   *         constraint.
   */
  public IVector discontinuityFunction(double ed, double ev, Material mat) {
    IVector functions = new IVector(2);
    double psiDev = 0.0;
    double psiTan = 0.0;
    double princS1Min = -60.0;
    double f = 0.0;
    double princStress1 = this.getRepresentation().getAnalysisModel().getPrincipalDualInternalVariables(
        (IVector) this.getRepresentation().getConstitutiveVariables(MicroplaneDegenerationOzbolt.GENERALIZED_STRESS))
        .getElement(0);
    if ((princStress1 >= princS1Min) && (princStress1 <= 0.0)) {
      double aux = Math.abs(princStress1 / princS1Min);
      double pi2 = Math.PI / 2.0;
      f = 1.0 - Math.sin(pi2 * aux);
    }
    if (princStress1 > 0.0) {
      f = 1.0;
    }
    if (princStress1 < princS1Min) {
      f = 0.0;
    }
    // Deviatoric component
    if ((ed < 0.0) && (ev > 0.0) && (princStress1 > princS1Min)) {
      double a = Math.pow(Math.abs(f * ev / mat.getMaterialValues(MicroplaneMaterial.A1)),
          mat.getMaterialValues(MicroplaneMaterial.P1));
      if (a > 700) {
        a = 700;
      }
      psiDev = Math.exp(-a);
    }
    if (ed >= 0.0) {
      psiDev = 1.0;
    }
    // Shear component
    if ((ev > 0.0) && (princStress1 > princS1Min)) {
      double a = Math.pow(Math.abs(f * ev / mat.getMaterialValues(MicroplaneMaterial.A1)),
          mat.getMaterialValues(MicroplaneMaterial.P1));
      if (a > 700) {
        a = 700;
      }
      psiTan = Math.exp(-a);
    } else {
      psiTan = 1.0;
    }
    functions.setElement(0, psiDev);
    functions.setElement(1, psiTan);
    return functions;
  }

  /**
   * Return the tangential strain components and its increments.
   * 
   * @param n1 The component of the normal vector to microplane in the direction
   *          1.
   * @param n2 The component of the normal vector to microplane in the direction
   *          2.
   * @param n3 The component of the normal vector to microplane in the direction
   *          3.
   * @param strain The strain vector.
   * @param mplabel The label's microplane.
   * @return The tangential strain components and its increments.
   */
  public IVector tanStrainComponents(double n1, double n2, double n3, IVector strain, String mplabel) {
    MicroplaneMaterialPoint mp = (MicroplaneMaterialPoint) this.getMaterialPoint(mplabel);
    IVector tanStrainComponents = new IVector(2);
    if ((n1 == 0.0) && (n2 == 0.0)) {
      mp.setConstitutiveVariables(MicroplaneConstModelOzbolt.M1, 1.0);
      mp.setConstitutiveVariables(MicroplaneConstModelOzbolt.M2, 0.0);
      mp.setConstitutiveVariables(MicroplaneConstModelOzbolt.M3, 0.0);
    } else {
      mp.setConstitutiveVariables(MicroplaneConstModelOzbolt.M1, n2 / Math.sqrt(n1 * n1 + n2 * n2));
      mp.setConstitutiveVariables(MicroplaneConstModelOzbolt.M2, -n1 / Math.sqrt(n1 * n1 + n2 * n2));
      mp.setConstitutiveVariables(MicroplaneConstModelOzbolt.M3, 0.0);

    }
    double m1 = (Double) mp.getConstitutiveVariables(MicroplaneConstModelOzbolt.M1);
    double m2 = (Double) mp.getConstitutiveVariables(MicroplaneConstModelOzbolt.M2);
    double m3 = (Double) mp.getConstitutiveVariables(MicroplaneConstModelOzbolt.M3);
    double k1 = m2 * n3 - m3 * n2;
    double k2 = m3 * n1 - m1 * n3;
    double k3 = m1 * n2 - m2 * n1;
    mp.setConstitutiveVariables(MicroplaneConstModelOzbolt.K1, k1);
    mp.setConstitutiveVariables(MicroplaneConstModelOzbolt.K2, k2);
    mp.setConstitutiveVariables(MicroplaneConstModelOzbolt.K3, k3);
    double eM = strain.getElement(0) * m1 * n1 + strain.getElement(1) * m2 * n2 + strain.getElement(2) * m3 * n3
        + strain.getElement(3) * 0.5 * (m1 * n2 + m2 * n1) + strain.getElement(4) * 0.5 * (m1 * n3 + m3 * n1)
        + strain.getElement(5) * 0.5 * (m2 * n3 + m3 * n2);
    double eL = strain.getElement(0) * k1 * n1 + strain.getElement(1) * k2 * n2 + strain.getElement(2) * k3 * n3
        + strain.getElement(3) * 0.5 * (k1 * n2 + k2 * n1) + strain.getElement(4) * 0.5 * (k1 * n3 + k3 * n1)
        + strain.getElement(5) * 0.5 * (k2 * n3 + k3 * n2);
    tanStrainComponents.setElement(0, eM);
    tanStrainComponents.setElement(1, eL);
    return tanStrainComponents;
  }
}
