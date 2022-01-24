/* INSANE - Interactive Structural Analysis Environment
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

package br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.elastoplasticmodels;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.DruckerPrager;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.Hardenable;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a ElastoPlastic VonMises constitutive model.
 * @author Danilo Bento Oliveira
 * @since 08/09/2015
 */

public class SlfepCmMohrCoulomb extends SlfepCmDruckerPrager implements Serializable {

  private static final long serialVersionUID = 1L;
  private final double tol1 = -29.9;
  private final double tol2 = 29.9;
  public static final String TOTAL_STRAIN_VECTOR = "TOTAL_STRAIN_VECTOR";
  public static final String APEX = "APEX";
  private int numHardeningInternalVar = 1;

  /** Constructs this Constitutive Model. */
  public SlfepCmMohrCoulomb() {

  }

  @Override
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    return super.getInelasticPotential(am, mat, cv);
  }

  @Override
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    return super.getLoadingFunctionPotential(am, mat, cv);

  }

  @Override
  public Tensor getLoadingFunctionPotentialGrad(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor sig = new Tensor((Tensor) cv.get(SlfepCmMohrCoulomb.STRESS_TENSOR));
    double trSig = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
    if (trSig != 0) {
      double t = this.getTheta(am, mat, cv) * 180 / Math.PI;
      if (t < tol1 || t > tol2) {
        return super.getInelasticGrad(am, mat, cv);
      } else {
        Tensor dI1ds = this.getDi1ds(am, mat, cv);
        double dfdI1 = this.getDfdI1(am, mat, cv);
        Tensor dJ2ds = this.getDJ2ds(am, mat, cv);
        double dfdj2 = this.getDfdJ2(am, mat, cv);
        Tensor dthetads = this.getDThetaSs(am, mat, cv);
        double dfdtheta = this.getDfdTheta(am, mat, cv);
        Tensor aux1 = dI1ds.scale2(dfdI1);
        Tensor aux2 = dJ2ds.scale2(dfdj2);
        Tensor aux3 = dthetads.scale2(dfdtheta);
        Tensor dfds = aux1.add2(aux2.add2(aux3));
        return dfds;
      }
    }
    return sig;
  }

  /**
   * getInelasticGrad.
   */
  public Tensor getInelasticGrad(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor sig = new Tensor((Tensor) cv.get(SlfepCmMohrCoulomb.STRESS_TENSOR));
    double trSig = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
    if (trSig != 0) {
      double t = this.getTheta(am, mat, cv) * 180 / Math.PI;
      if (t < tol1 || t > tol2) {
        return super.getInelasticGrad(am, mat, cv);
      } else {
        Tensor dI1ds = this.getDi1ds(am, mat, cv);
        double dfdI1 = Math.sin(mat.getMaterialValues(DruckerPrager.DILATANCY_ANGLE)) / 3.0;
        Tensor dJ2ds = this.getDJ2ds(am, mat, cv);
        double j2 = this.getJ2(cv);
        double cos = Math.cos(this.getTheta(am, mat, cv));
        double sin = Math.sin(this.getTheta(am, mat, cv));
        double sinp = Math.sin(mat.getMaterialValues(DruckerPrager.DILATANCY_ANGLE));
        double dfdj2 = (cos - sin * sinp / Math.sqrt(3.0)) / (2.0 * Math.sqrt(j2));
        Tensor dthetads = this.getDThetaSs(am, mat, cv);
        double dfdtheta = -Math.sqrt(j2) * (sin + cos * sinp / Math.sqrt(3.0));
        Tensor aux1 = dI1ds.scale2(dfdI1);
        Tensor aux2 = dJ2ds.scale2(dfdj2);
        Tensor aux3 = dthetads.scale2(dfdtheta);
        Tensor dfds = aux1.add2(aux2.add2(aux3));
        return dfds;
      }
    }
    return sig;
  }

  @Override
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    // strain based
    return super.getHardeningSofteningPotential(am, mat, cv);
  }

  /**
   * getI1.
   * @param cv cv.
   * @return I1.
   */
  protected double getI1(HashMap<Object, Object> cv) {
    Tensor sig = (Tensor) cv.get(SlfepCmOttosen.STRESS_TENSOR);
    double i1 = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
    return i1;
  }

  /**
   * getDfdI1.
   * @param cv cv.
   * @return dfdi1.
   */
  private double getDfdI1(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    double dfdI1 = Math.sin(mat.getMaterialValues(DruckerPrager.FRICTIONAL_ANGLE)) / 3.0;
    return dfdI1;
  }

  /**
   * getdI1ds.
   * @param am am
   * @param mat mat
   * @param cv cv
   * @return tensor
   */
  protected Tensor getDi1ds(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor sig = (Tensor) cv.get(SlfepCmMohrCoulomb.STRESS_TENSOR);
    double trSig = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
    if (trSig != 0) {
      Tensor d = new Tensor(2);
      d.getTensor().setIdentity();
      return d;
    }
    return sig;
  }

  /**
   * getJ2.
   * @param cv cv.
   * @return j2.
   */
  protected double getJ2(HashMap<Object, Object> cv) {
    Tensor sig = new Tensor((Tensor) cv.get(SlfepCmMohrCoulomb.STRESS_TENSOR));
    double tr = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
    Tensor aux = new Tensor(2);
    aux.setElement(0, 0, -(1.0 / 3.0) * tr);
    aux.setElement(1, 1, -(1.0 / 3.0) * tr);
    aux.setElement(2, 2, -(1.0 / 3.0) * tr);
    Tensor s = sig.add2(aux);
    Tensor fi = s.ijdotij(s);
    fi.scale(1.0 / 2.0);
    return fi.getElement(0, 0);
  }

  /**
   * getDfdJ2.
   * @param cv cv.
   * @return dfdj2.
   */
  protected double getDfdJ2(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    double j2 = this.getJ2(cv);
    double cos = Math.cos(this.getTheta(am, mat, cv));
    double sin = Math.sin(this.getTheta(am, mat, cv));
    double sinp = Math.sin(mat.getMaterialValues(DruckerPrager.FRICTIONAL_ANGLE));
    double dfdj2 = (cos - sin * sinp / Math.sqrt(3.0)) / (2.0 * Math.sqrt(j2));
    return dfdj2;
  }

  /**
   * getdJ2ds.
   * @param am am
   * @param mat mat
   * @param cv cv
   * @return tensor
   */
  protected Tensor getDJ2ds(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor sig = (Tensor) cv.get(SlfepCmMohrCoulomb.STRESS_TENSOR);
    double trSig = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
    if (trSig != 0) {
      Tensor d = new Tensor(2);
      d.getTensor().setIdentity();
      d.scale(-(1.0 / 3.0) * trSig);
      Tensor s = sig.add2(d);
      return s;
    }
    return sig;
  }

  /**
   * getJ3.
   * @param cv cv.
   * @return j3.
   */
  protected double getJ3(HashMap<Object, Object> cv) {
    Tensor sig = (Tensor) cv.get(SlfepCmMohrCoulomb.STRESS_TENSOR);
    double tr = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
    Tensor d = new Tensor(2);
    d.getTensor().setIdentity();
    d.scale(-(1.0 / 3.0) * tr);
    Tensor s = sig.add2(d);
    Tensor fi = s.ikdotkj(s);
    Tensor j3 = s.ijdotij(fi);
    j3.scale(1.0 / 3.0);
    return j3.getElement(0, 0);
  }

  /**
   * getDJ3ds.
   * @param am am
   * @param mat mat
   * @param cv cv
   * @return dfdj3.
   */
  protected Tensor getDJ3ds(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor sig = (Tensor) cv.get(SlfepCmMohrCoulomb.STRESS_TENSOR);
    double trSig = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
    if (trSig != 0) {
      Tensor d = new Tensor(2);
      d.getTensor().setIdentity();
      d.scale(-(1.0 / 3.0) * trSig);
      Tensor s = sig.add2(d);
      Tensor f = new Tensor(2);
      f.getTensor().setIdentity();
      double j2 = this.getJ2(cv);
      Tensor t = s.ikdotkj(s).add2(f.scale(-2.0 * j2 / 3.0));
      return t;
    }
    return sig;
  }

  /**
   * getTheta.
   * @param cv cv.
   * @return Theta.
   */
  protected double getTheta(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor sig = (Tensor) cv.get(SlfepCmTresca.STRESS_TENSOR);
    double trSig = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
    if (trSig != 0) {
      double j2 = this.getJ2(cv);
      double j3 = this.getJ3(cv);
      double a = (-3.0 * Math.sqrt(3.0) * j3) / (2.0 * Math.pow(j2, 3.0 / 2.0));
      if (a > 1.0) {
        a = 1.0;
      }
      if (a < -1.0) {
        a = -1.0;
      }
      double theta = Math.asin(a) / 3.0;
      return theta;
    }
    return trSig;
  }


  /**
   * getDfdTheta.
   * @param cv cv.
   * @return dfdtheta.
   */
  protected double getDfdTheta(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    double j2 = this.getJ2(cv);
    double cos = Math.cos(this.getTheta(am, mat, cv));
    double sin = Math.sin(this.getTheta(am, mat, cv));
    double sinp = Math.sin(mat.getMaterialValues(DruckerPrager.FRICTIONAL_ANGLE));
    double dfdtheta = -Math.sqrt(j2) * (sin + cos * sinp / Math.sqrt(3.0));
    return dfdtheta;
  }

  /**
   * getDThetaSs.
   * @param am am
   * @param mat mat
   * @param cv cv
   * @return dthetads
   */
  protected Tensor getDThetaSs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor sig = (Tensor) cv.get(SlfepCmMohrCoulomb.STRESS_TENSOR);
    double trSig = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
    if (trSig != 0) {

      double j2 = this.getJ2(cv);
      double j3 = this.getJ3(cv);
      Tensor dj2ds = this.getDJ2ds(am, mat, cv);
      Tensor dj3ds = this.getDJ3ds(am, mat, cv);

      double aux1 = (-9.0 * Math.sqrt(3.0) * j3) / (4.0 * Math.pow(j2, 5.0 / 2.0));
      double aux2 = (3.0 * Math.sqrt(3.0)) / (2.0 * Math.pow(j2, 3.0 / 2.0));
      double aux3 = 3.0 * Math.sqrt(1.0 - (27.0 * Math.pow(j3, 2.0)) / (4.0 * Math.pow(j2, 3.0)));
      Tensor dthetadJ2 = dj2ds.scale2(aux1);
      Tensor dthetadJ3 = dj3ds.scale2(aux2);
      Tensor dthetads = (dthetadJ2.add2(dthetadJ3)).scale2(1.0 / aux3);
      return dthetads;
    }

    return sig;
  }

  @Override
  public double getLoadingFunction(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    double t = this.getTheta(am, mat, cv) * 180 / Math.PI;
    if (t < tol1 || t > tol2) {
      return super.getLoadingFunction(am, mat, cv, previous);
    } else {
      double j2 = this.getJ2(cv);
      double q = ((IVector) cv.get(SlfepCmMohrCoulomb.INTERNAL_VARIABLES)).getElement(0);
      double sy = mat.getMaterialValues(DruckerPrager.YIELDING);
      double cos = Math.cos(this.getTheta(am, mat, cv));
      double sin = Math.sin(this.getTheta(am, mat, cv));
      double sinp = Math.sin(mat.getMaterialValues(DruckerPrager.FRICTIONAL_ANGLE));
      double cosp = Math.cos(mat.getMaterialValues(DruckerPrager.FRICTIONAL_ANGLE));
      double p = this.getI1(cv) / 3.0;
      double phi = Math.sqrt(j2) * (cos - sin * sinp / Math.sqrt(3.0)) + p * sinp - (q + sy) * cosp/2.0;
      return phi;
    }
  }

  @Override
  public IVector getInternalVariables(AnalysisModel am, Material mat, IVector alpha, HashMap<Object, Object> cv) {
    double t = this.getTheta(am, mat, cv) * 180 / Math.PI;
    if (t < tol1 || t > tol2) {
      return super.getInternalVariables(am, mat, alpha, cv);
    } else {
      IVector q = new IVector(1);
      double a = alpha.getElement(0);
      double h = ((Hardenable) mat).getInelasticModulus(a);
      double kappa = -a * h;
      q.setElement(0, kappa);
      return q;
    }
  }

  @Override
  public IVector getResidualPlasticFlow(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    return super.getResidualPlasticFlow(am, mat, cv, previous);
  }

  @Override
  public IVector getYieldGrad(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    return super.getYieldGrad(am, mat, cv, previous);
  }

  @Override
  public IVector getYieldGradStress(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    return super.getYieldGradStress(am, mat, cv, previous);
  }

  @Override
  public IVector getYieldGradInternalVar(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    double t = this.getTheta(am, mat, cv) * 180 / Math.PI;
    if (t < tol1 || t > tol2) {
      return super.getYieldGradInternalVar(am, mat, cv, previous);
    } else {
      IVector fYgIv = new IVector(1);
      fYgIv.setElement(0, Math.cos(mat.getMaterialValues(DruckerPrager.FRICTIONAL_ANGLE)));
      return fYgIv;
    }
  }

  /**
   * getDn.
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return vector
   */
  protected IVector getDn(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    IVector yieldGrad = this.getYieldGradStress(am, mat, cv, previous);

    int size = yieldGrad.getSize();
    Tensor s = (Tensor) cv.get(SlfepCmMohrCoulomb.STRESS_TENSOR);
    Tensor a = new Tensor(2);

    double eta = 0.00000001;
    IVector aux6 = new IVector(3);
    for (int i = 0; i < size; i++) {
      for (int j = 0; j < size; j++) {
        double old = s.getElement(i, j);
        double value = old + eta;
        s.setElement(i, j, value);
        a.setElement(i, j, old);
      }
    }
    Tensor aux2 = this.getInelasticGrad(am, mat, cv);
    IVector yieldGrad1 = am.getActiveInternalVariablesVector(aux2.getTensor());
    for (int i = 0; i < size; i++) {
      for (int j = 0; j < size; j++) {
        double old = a.getElement(i, j);
        double value = old - eta;
        s.setElement(i, j, value);
      }
    }
    Tensor aux3 = this.getInelasticGrad(am, mat, cv);
    IVector yieldGrad2 = am.getActiveInternalVariablesVector(aux3.getTensor());

    for (int i = 0; i < size; i++) {
      for (int j = 0; j < size; j++) {
        double old = a.getElement(i, j);
        double value = old + 2.0 * eta;
        s.setElement(i, j, value);
      }
    }
    Tensor aux4 = this.getInelasticGrad(am, mat, cv);
    IVector yieldGrad3 = am.getActiveInternalVariablesVector(aux4.getTensor());
    for (int i = 0; i < size; i++) {
      for (int j = 0; j < size; j++) {
        double old = a.getElement(i, j);
        double value = old - 2.0 * eta;
        s.setElement(i, j, value);
      }
    }

    Tensor aux5 = this.getInelasticGrad(am, mat, cv);
    IVector yieldGrad4 = am.getActiveInternalVariablesVector(aux5.getTensor());
    for (int i = 0; i < size; i++) {
      double value = (yieldGrad4.getElement(i) + 8.0 * (yieldGrad1.getElement(i) - yieldGrad2.getElement(i)) - yieldGrad3.getElement(i)) / (12.0 * eta)
          + yieldGrad.getElement(i) * Math.pow(eta, 4.0) / 30.0;
      aux6.setElement(i, value);
      for (int j = 0; j < size; j++) {
        double old = a.getElement(i, j);
        s.setElement(i, j, old);
      }
    }
    return aux6;
  }

  @Override
  public IMatrix getD2FdS2(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    double t = this.getTheta(am, mat, cv) * 180 / Math.PI;
    if (t < tol1 || t > tol2) {
      return super.getD2FdS2(am, mat, cv, previous);
    } else {
      IVector aux4 = this.getDn(am, mat, cv, previous);
      IMatrix d2fds2 = new IMatrix(3, 3);
      d2fds2.setElement(0, 0, aux4.getElement(0));
      d2fds2.setElement(0, 1, aux4.getElement(2) / 2.0);
      d2fds2.setElement(1, 0, aux4.getElement(2) / 2.0);
      d2fds2.setElement(1, 1, aux4.getElement(1));
      d2fds2.setElement(2, 2, aux4.getElement(0) + aux4.getElement(1));
      return d2fds2;
    }
  }

  @Override
  public IMatrix getD2fDQ2(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    return super.getD2fDQ2(am, mat, cv, previous);
  }

  @Override
  public IMatrix getD2fDsDq(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    Tensor d2fdsdq = new Tensor(4);
    return am.reduceToMatrix(d2fdsdq);
  }

  @Override
  protected IMatrix getD2fDqDs(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    Tensor d2fdqds = new Tensor(4);
    return am.reduceToMatrix(d2fdqds);
  }

  @Override
  public IMatrix getModuliTangentConsistent(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    return super.getModuliTangentConsistent(am, mat, cv, previous);
  }

  @Override
  public IMatrix getHeissianMatrix(IMatrix d, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    return super.getHeissianMatrix(d, am, mat, cv, previous);
  }

  @Override
  public IMatrix getP(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {

    double qvm = Math.sqrt(3.0 * this.getJ2(cv));

    Tensor n = this.getInelasticGrad(am, mat, cv).scale2(Math.sqrt(2.0 / 3.0));
    Tensor nn = n.ijveckl(n);

    Tensor d = new Tensor(2);
    d.getTensor().setIdentity();
    Tensor is = new Tensor(4);
    is.setTensor((d.ikvecjl(d)).getTensor());
    Tensor ii = d.ijveckl(d);
    Tensor id = is.add2(ii.scale(-1.0 / 3.0));
    Tensor aux2 = id.sub3(nn.ijveckl(nn));
    Tensor d2fds2 = new Tensor(4);

    double dGamma = (Double) cv.get(SlfepCmMohrCoulomb.PLASTIC_MULTIPLIER);
    d2fds2 = aux2.scale2(Math.sqrt(3.0) * dGamma / (qvm * 2.0));
    Tensor compliance = am.getComplianceTensor(mat.getPs());
    Tensor p = compliance.add2(d2fds2);

    return am.reduceToMatrix(p);
  }

  @Override
  public IMatrix getOperator(IMatrix d, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    IMatrix compliance = am.getCompliance(mat.getPs());
    int size = compliance.getNumCol() + d.getNumCol();

    IMatrix heissian = new IMatrix(size, size);
    for (int i = 0; i < compliance.getNumRow(); i++) {
      for (int j = 0; j < compliance.getNumCol(); j++) {
        double value = compliance.getElement(i, j);
        heissian.setElement(i, j, value);
      }
    }
    IMatrix aux = d.inverse();

    for (int i = compliance.getNumRow(); i < heissian.getNumRow(); i++) {
      for (int j = compliance.getNumCol(); j < heissian.getNumCol(); j++) {
        double value = aux.getElement(i - compliance.getNumRow(), j - compliance.getNumCol());
        heissian.setElement(i, j, value);
      }
    }

    return heissian;
  }

  @Override
  public Tensor getPlasticStrainsIncrements(IVector vector, AnalysisModel am) {
    Tensor dep = new Tensor(2);
    dep.setTensor(am.getActiveInternalVariablesTensor(vector));
    return dep;
  }

  @Override
  public IVector getInternalVariblesIncrements(IVector vector, AnalysisModel am) {
    int size = am.getNumberOfInternalVariables();
    IVector dalpha = new IVector(getNumHardeningInternalVariables());
    for (int i = size; i < vector.getSize(); i++) {
      dalpha.setElement(i - size, vector.getElement(i));
    }
    return dalpha;
  }

  @Override
  protected void unLoadLaw(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {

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
  public int getNumHardeningInternalVariables() {
    return numHardeningInternalVar;
  }

  @Override
  public String[] getConstitutiveVariablesLabels() {
    String[] labels = new String[3];
    labels[0] = "Alpha";
    labels[1] = "q";
    labels[2] = "Plastic_Multiplier";
    return labels;
  }

  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    IVector aux = new IVector(getNumHardeningInternalVariables());
    previous.put(SlfepCmMohrCoulomb.TOTAL_STRAIN_VECTOR, new IVector(am.getNumberOfInternalVariables()));
    previous.put(SlfepCmMohrCoulomb.STRESS_TENSOR, new Tensor(2));
    previous.put(SlfepCmMohrCoulomb.PLASTIC_STRAIN, new Tensor(2));
    previous.put(SlfepCmMohrCoulomb.INTERNAL_VARIABLES, aux);
    previous.put(SlfepCmMohrCoulomb.ALPHA, aux);
    previous.put(SlfepCmMohrCoulomb.PLASTIC_MULTIPLIER, 0.0);
    previous.put(SlfepCmMohrCoulomb.DELTA_PLASTIC_STRAIN,  new Tensor(2));
    previous.put(SlfepCmMohrCoulomb.LOADING_FUNCTION, 0.0);
    double k0 = ((DruckerPrager) mat).getMaterialValues(DruckerPrager.YIELDING);
    previous.put(SlfepCmMohrCoulomb.KAPPA, k0);

    cv.put(SlfepCmMohrCoulomb.TOTAL_STRAIN_VECTOR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(SlfepCmMohrCoulomb.STRESS_TENSOR, new Tensor(2));
    cv.put(SlfepCmMohrCoulomb.PLASTIC_STRAIN, new Tensor(2));
    cv.put(SlfepCmMohrCoulomb.INTERNAL_VARIABLES, aux);
    cv.put(SlfepCmMohrCoulomb.ALPHA, aux);
    cv.put(SlfepCmMohrCoulomb.PLASTIC_MULTIPLIER, 0.0);
    cv.put(SlfepCmMohrCoulomb.DELTA_PLASTIC_STRAIN,  new Tensor(2));
    cv.put(SlfepCmMohrCoulomb.LOADING_FUNCTION, 0.0);
    cv.put(SlfepCmMohrCoulomb.KAPPA, k0);
    cv.put(SlfepCmMohrCoulomb.APEX, false);

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SlfepCmMohrCoulomb.LOADING_FUNCTION, cv.get(SlfepCmMohrCoulomb.LOADING_FUNCTION));
    previous.put(SlfepCmMohrCoulomb.KAPPA, cv.get(SlfepCmMohrCoulomb.KAPPA));
    previous.put(SlfepCmMohrCoulomb.PLASTIC_MULTIPLIER, cv.get(SlfepCmMohrCoulomb.PLASTIC_MULTIPLIER));
    previous.put(SlfepCmMohrCoulomb.DELTA_PLASTIC_STRAIN, new Tensor((Tensor) cv.get(SlfepCmMohrCoulomb.DELTA_PLASTIC_STRAIN)));
    previous.put(SlfepCmMohrCoulomb.ALPHA, cv.get(SlfepCmMohrCoulomb.ALPHA));
    previous.put(SlfepCmMohrCoulomb.INTERNAL_VARIABLES, cv.get(SlfepCmMohrCoulomb.INTERNAL_VARIABLES));
    previous.put(SlfepCmMohrCoulomb.PLASTIC_STRAIN, new Tensor((Tensor) cv.get(SlfepCmMohrCoulomb.PLASTIC_STRAIN)));
    previous.put(SlfepCmMohrCoulomb.STRESS_TENSOR, new Tensor((Tensor) cv.get(SlfepCmMohrCoulomb.STRESS_TENSOR)));
    previous.put(SlfepCmMohrCoulomb.TOTAL_STRAIN_VECTOR, new IVector((IVector) cv.get(SlfepCmMohrCoulomb.TOTAL_STRAIN_VECTOR)));
  }

}