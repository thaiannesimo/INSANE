/* INSANE - Interactive Structural Analysis Environment
 * 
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
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.Ottosen;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.Hardenable;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a ElastoPlastic Ottosen constitutive model.
 * @author Danilo Bento Oliveira
 * @since 29/05/2015
 */
public class SlfepCmOttosen extends ElastoPlasticConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;
  public static final String TOTAL_STRAIN_VECTOR = "TOTAL_STRAIN_VECTOR";
  private int numHardeningInternalVar = 1;

  /** Constructs this Constitutive Model. */
  public SlfepCmOttosen() {

  }

  @Override
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor m = this.getInelasticGrad(am, mat, cv);
    Tensor mb = this.getElasticTensor(am, mat, cv).ijkldotkl(m);
    mb.scale(-1.0);
    return mb;
  }

  @Override
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor n = this.getInelasticGrad(am, mat, cv);
    Tensor nb = this.getElasticTensor(am, mat, cv).ijkldotkl(n);
    return nb;
  }

  /**
   * Associated plasticity the inelastic gradient n=m.
   * @param am am
   * @param mat mat
   * @param cv cv
   * @return tensor
   */
  public Tensor getInelasticGrad(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {

    Tensor sig = new Tensor((Tensor) cv.get(SlfepCmOttosen.STRESS_TENSOR));
    double trSig = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
    if (trSig != 0) {
      Tensor dI1ds = this.getDI1ds(am, mat, cv);
      double dfdI1 = this.getDfdI1(am, mat, cv);
      Tensor dJ2ds = this.getDJ2ds(am, mat, cv);
      double dfdj2 = this.getDfdJ2(am, mat, cv);
      Tensor dJ3ds = this.getdJ3ds(am, mat, cv);
      double dfdj3 = this.getdfdJ3(am, mat, cv);
      Tensor aux1 = dI1ds.scale2(dfdI1);
      Tensor aux2 = dJ2ds.scale2(dfdj2);
      Tensor aux3 = dJ3ds.scale2(dfdj3);
      Tensor dfds = aux1.add2(aux2.add2(aux3));
      return dfds;
    }
    return sig;
  }

  /**
   * getI1.
   * @param cv cv.
   * @return I1.
   */
  private double getI1(HashMap<Object, Object> cv) {
    Tensor sig = (Tensor) cv.get(SlfepCmOttosen.STRESS_TENSOR);
    double i1 = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
    return i1;
  }

  /**
   * getDfdI1.
   * @param cv cv.
   * @return dfdI1.
   */
  protected double getDfdI1(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    double i1 = this.getI1(cv);
    double j2 = this.getJ2(cv);
    double lambda = this.getLambda(am, mat, cv);
    double sigma = mat.getMaterialValues(Ottosen.YIELDING) + ((IVector) cv.get(SlfepCmOttosen.INTERNAL_VARIABLES)).getElement(0);
    double a = ((Ottosen) mat).getA();
    double b = ((Ottosen) mat).getB();
    double h = 2.0 * Math.sqrt((a * j2 + sigma * (lambda * Math.sqrt(j2) + b * i1)));
    double dfdI1 = b * sigma / h;
    return dfdI1;

  }

  /**
   * getDI1ds.
   * @param am am
   * @param mat mat
   * @param cv cv
   * @return tensor
   */
  protected Tensor getDI1ds(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {

    Tensor sig = (Tensor) cv.get(SlfepCmOttosen.STRESS_TENSOR);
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
    Tensor sig = (Tensor) cv.get(SlfepCmOttosen.STRESS_TENSOR);
    double tr = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
    Tensor d = new Tensor(2);
    d.getTensor().setIdentity();
    d.scale(-(1.0 / 3.0) * tr);
    Tensor s = sig.add2(d);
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

    double i1 = this.getI1(cv);
    double j2 = this.getJ2(cv);
    double j3 = this.getJ3(cv);
    double lambda = this.getLambda(am, mat, cv);
    double dLambdaDo = this.getdLambdadTheta(am, mat, cv);
    double sigma = mat.getMaterialValues(Ottosen.YIELDING) + ((IVector) cv.get(SlfepCmOttosen.INTERNAL_VARIABLES)).getElement(0);
    double a = ((Ottosen) mat).getA();
    double b = ((Ottosen) mat).getB();
    double h = 2.0 * Math.sqrt((a * j2 + sigma * (lambda * Math.sqrt(j2) + b * i1)));
    double dOdj2 = (3.0 * Math.sqrt(3.0) * j3) / (4.0 * Math.pow(j2, 2.5));
    double dfdj2 = (a + sigma * (lambda / (2.0 * Math.sqrt(j2)) + dLambdaDo * dOdj2 * Math.sqrt(j2))) / h;
    return dfdj2;
  }

  /**
   * getDJ2ds.
   * @param am am
   * @param mat mat
   * @param cv cv
   * @return tensor
   */
  protected Tensor getDJ2ds(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {

    Tensor sig = (Tensor) cv.get(SlfepCmOttosen.STRESS_TENSOR);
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

    Tensor sig = (Tensor) cv.get(SlfepCmOttosen.STRESS_TENSOR);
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
   * getdJ3ds.
   * @param am am
   * @param mat mat
   * @param cv cv
   * @return dfdj3.
   */
  protected Tensor getdJ3ds(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {

    Tensor sig = (Tensor) cv.get(SlfepCmOttosen.STRESS_TENSOR);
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
   * getdfdJ3.
   * @param cv cv.
   * @return dfdj3.
   */
  protected double getdfdJ3(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {

    double i1 = this.getI1(cv);
    double j2 = this.getJ2(cv);
    double lambda = this.getLambda(am, mat, cv);
    double dLambdaDo = this.getdLambdadTheta(am, mat, cv);
    double sigma = mat.getMaterialValues(Ottosen.YIELDING) + ((IVector) cv.get(SlfepCmOttosen.INTERNAL_VARIABLES)).getElement(0);
    double a = ((Ottosen) mat).getA();
    double b = ((Ottosen) mat).getB();
    double h = 2.0 * Math.sqrt((a * j2 + sigma * (lambda * Math.sqrt(j2) + b * i1)));
    double dOdj3 = -Math.sqrt(3.0) / (2.0 * Math.pow(j2, 1.5));
    double dfdj3 = sigma * dLambdaDo * dOdj3 * Math.sqrt(j2) / h;
    return dfdj3;
  }

  /**
   * gettheta.
   * @param cv cv.
   * @return Theta.
   */
  protected double gettheta(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor sig = (Tensor) cv.get(SlfepCmOttosen.STRESS_TENSOR);
    double trSig = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
    if (trSig != 0) {
      double j2 = this.getJ2(cv);
      double j3 = this.getJ3(cv);
      double a = (3.0 * Math.sqrt(3.0) * j3) / (2.0 * Math.pow(j2, 3.0 / 2.0));
      if (a > 1.0) {
        a = 1.0;
      }
      if (a < -1.0) {
        a = -1.0;
      }
      double theta = Math.acos(a) / 3.0;
      return theta;
    }
    return trSig;
  }

  /**
   * getLambda.
   * @param cv cv.
   * @return lamda.
   */
  private double getLambda(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    double lambda = 0.0;
    double c1 = ((Ottosen) mat).getc1();
    double c2 = ((Ottosen) mat).getc2();
    double cos3thetha = Math.cos(3.0 * this.gettheta(am, mat, cv));

    if (cos3thetha <= 0) {
      lambda = c1 * Math.cos(Math.PI / 3.0 - (Math.acos(-c2 * cos3thetha)) / 3.0);
    } else {
      lambda = c1 * Math.cos((Math.acos(c2 * cos3thetha)) / 3.0);
    }
    return lambda;

  }

  /**
   * getdLambdadTheta.
   * @param cv cv.
   * @return dlamdadthetha.
   */
  private double getdLambdadTheta(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    double dlamdadO = 0.0;
    double c1 = ((Ottosen) mat).getc1();
    double c2 = ((Ottosen) mat).getc2();
    double cos3thetha = Math.cos(3.0 * this.gettheta(am, mat, cv));
    if (cos3thetha <= 0) {
      dlamdadO = -(c1 * c2 * Math.sin(Math.PI / 3.0 - (Math.acos(-c2 * cos3thetha)) / 3.0)) / (Math.sin(Math.acos(-c2 * cos3thetha)));
    } else {
      dlamdadO = -(c1 * c2 * Math.sin((Math.acos(c2 * cos3thetha)) / 3.0) / (Math.sin(Math.acos(-c2 * cos3thetha))));
    }
    return dlamdadO;
  }

  /**
   * getdLambdadsigma.
   * @param cv cv.
   * @return dlamdadthetha.
   */
  private Tensor getdLambdadsigma(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {

    Tensor d = new Tensor(2);
    d.getTensor().setIdentity();
    Tensor i = new Tensor(4);
    i.setTensor((d.ikvecjl(d)).getTensor());
    Tensor aux = d.ijveckl(d);
    Tensor ii = i.sub3(aux.scale2(1.0 / 3.0));
    double c1 = ((Ottosen) mat).getc1();
    double c2 = ((Ottosen) mat).getc2();
    double j2 = this.getJ2(cv);
    double j3 = this.getJ3(cv);
    Tensor dJ2ds = this.getDJ2ds(am, mat, cv);
    Tensor dJ3ds = this.getdJ3ds(am, mat, cv);
    Tensor d2J2ds2 = this.getD2J2ds2(am, mat, cv);// Tensor d2J2ds2 = dJ2ds.ijVECkl(dJ2ds);
    Tensor d2J3ds2 = (ii.ijkldotkl(dJ2ds)).ijveckl(dJ2ds).scale2(2.0 / 9.0);

    double cos3thetha = Math.cos(3.0 * this.gettheta(am, mat, cv));
    if (cos3thetha <= 0) {

      double aux1 = -(Math.sqrt(3.0) * c2 * Math.cos(Math.PI / 3.0 - (Math.acos(-c2 * cos3thetha)) / 3.0)) / (2.0 * Math.pow(j2, 3.0) * Math.sqrt(1 - Math.pow(c2 * cos3thetha, 2.0)));
      Tensor aux2 = dJ3ds.scale2(Math.pow(j2, 1.5));
      Tensor aux3 = dJ2ds.scale2(-3.0 * j3 * Math.sqrt(j2) / 2.0);
      Tensor aux4 = aux2.add2(aux3);
      Tensor dgds = aux4.scale2(aux1);

      Tensor aux5 = (d2J3ds2.scale2(Math.pow(j2, 1.5))).add2(d2J2ds2.scale2(-3.0 * j3 * Math.sqrt(j2) / 4.0));
      double aux6 = Math.pow(j2, 3.0) * Math.sqrt(1 - Math.pow(c2 * cos3thetha, 2.0));
      Tensor aux7 = dJ2ds.scale2(-3.0 * j2 * j2 * Math.sqrt(1 - Math.pow(c2 * cos3thetha, 2.0)));
      Tensor aux8 = aux4.scale2(3.0 * c2 * cos3thetha * Math.sqrt(3.0 / Math.sqrt(1 - Math.pow(c2 * cos3thetha, 2.0))));
      Tensor aux9 = (aux7.add2(aux8)).ijveckl(aux4);
      double aux10 = Math.pow(Math.pow(j2, 3.0) * Math.sqrt(1 - Math.pow(c2 * cos3thetha, 2.0)), 2.0);

      Tensor dhds = (aux5.scale2(aux6)).add2(aux9.scale2(aux10));

      Tensor aux11 = dhds.scale2(Math.sin(Math.PI / 3.0 - (Math.acos(-c2 * cos3thetha)) / 3.0));
      Tensor aux12 = dgds.ijveckl(aux4).scale2(1.0 / Math.pow(j2, 3.0) * Math.sqrt(1 - Math.pow(c2 * cos3thetha, 2.0)));
      Tensor dlds = (aux11.add2(aux12)).scale(c1 * c2 * Math.sqrt(3.0) / 2.0);

      return dlds;
    } else {

      double aux1 = -(Math.sqrt(3.0) * c2 * Math.cos((Math.acos(c2 * cos3thetha)) / 3.0)) / (2.0 * Math.pow(j2, 3.0) * Math.sqrt(1 - Math.pow(c2 * cos3thetha, 2.0)));
      Tensor aux2 = dJ3ds.scale2(Math.pow(j2, 1.5));
      Tensor aux3 = dJ2ds.scale2(-3.0 * j3 * Math.sqrt(j2) / 2.0);
      Tensor aux4 = aux2.add2(aux3);
      Tensor dgds = aux4.scale2(aux1);

      Tensor aux5 = (d2J3ds2.scale2(Math.pow(j2, 1.5))).add2(d2J2ds2.scale2(-3.0 * j3 * Math.sqrt(j2) / 4.0));
      double aux6 = Math.pow(j2, 3.0) * Math.sqrt(1 - Math.pow(c2 * cos3thetha, 2.0));
      Tensor aux7 = dJ2ds.scale2(-3.0 * j2 * j2 * Math.sqrt(1 - Math.pow(c2 * cos3thetha, 2.0)));
      Tensor aux8 = aux4.scale2(3.0 * c2 * cos3thetha * Math.sqrt(3.0 / Math.sqrt(1 - Math.pow(c2 * cos3thetha, 2.0))));
      Tensor aux9 = (aux7.add2(aux8)).ijveckl(aux4);
      double aux10 = Math.pow(Math.pow(j2, 3.0) * Math.sqrt(1 - Math.pow(c2 * cos3thetha, 2.0)), 2.0);

      Tensor dhds = (aux5.scale2(aux6)).add2(aux9.scale2(aux10));

      Tensor aux11 = dhds.scale2(Math.sin((Math.acos(c2 * cos3thetha)) / 3.0));
      Tensor aux12 = dgds.ijveckl(aux4).scale2(1.0 / Math.pow(j2, 3.0) * Math.sqrt(1 - Math.pow(c2 * cos3thetha, 2.0)));
      Tensor dlds = (aux11.add2(aux12)).scale(c1 * c2 * Math.sqrt(3.0) / 2.0);

      return dlds;
    }
  }

  @Override
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    // strain based
    Tensor m = this.getInelasticGrad(am, mat, cv);
    Tensor n = this.getInelasticGrad(am, mat, cv);
    Tensor elasticTensor = this.getElasticTensor(am, mat, cv);

    Tensor dH = n.ijdotij(elasticTensor.ijkldotkl(m));

    Tensor h = new Tensor(0);
    double alpha = ((IVector) cv.get(SlfepCmOttosen.ALPHA)).getElement(0);
    double hsModulus = ((Hardenable) mat).getInelasticModulus(alpha);
    double dfdq = this.getYieldGradInternalVar(am, mat, cv, null).getElement(0);
    h.setElement(0, 0, hsModulus * dfdq);

    h.add(dH);
    if (h.getElement(0, 0) != 0) {
      h.setElement(0, 0, 1.0 / h.getElement(0, 0));
    } else {
      h.setElement(0, 0, 0.0);
    }
    return h;
  }

  @Override
  public double getLoadingFunction(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {

    double j2 = this.getJ2(cv);
    double i1 = this.getI1(cv);
    double sigma = mat.getMaterialValues(Ottosen.YIELDING);
    double q = ((IVector) cv.get(SlfepCmOttosen.INTERNAL_VARIABLES)).getElement(0);
    double a = ((Ottosen) mat).getA();
    double b = ((Ottosen) mat).getB();
    double lambda = this.getLambda(am, mat, cv);
    double phi = Math.sqrt((a * j2 + (sigma + q) * (lambda * Math.sqrt(j2) + b * i1))) - (sigma + q);
    return phi;
  }

  @Override
  public IVector getInternalVariables(AnalysisModel am, Material mat, IVector alpha, HashMap<Object, Object> cv) {
    IVector q = new IVector(1);
    double a = alpha.getElement(0);
    double h = ((Hardenable) mat).getInelasticModulus(a);
    double kappa = a * h;
    q.setElement(0, kappa);
    return q;
  }

  @Override
  public IVector getResidualPlasticFlow(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    double dGamma = (Double) cv.get(SlfepCmOttosen.PLASTIC_MULTIPLIER);
    IVector fYg = this.getYieldGrad(am, mat, cv, previous);
    fYg.scale(dGamma);

    IVector pPs = am.getActiveInternalVariablesVector(((Tensor) previous.get(SlfepCmOttosen.PLASTIC_STRAIN)).getTensor());
    IVector cPs = am.getActiveInternalVariablesVector(((Tensor) cv.get(SlfepCmOttosen.PLASTIC_STRAIN)).getTensor());
    cPs = cPs.scale2(-1.0);

    IVector pAlpha = (IVector) previous.get(SlfepCmOttosen.ALPHA);
    IVector cAlpha = (IVector) cv.get(SlfepCmOttosen.ALPHA);
    cAlpha = cAlpha.scale2(-1.0);

    int size = am.getNumberOfInternalVariables() + this.getNumHardeningInternalVariables();

    IVector vPps = new IVector(size);
    for (int i = 0; i < am.getNumberOfInternalVariables(); i++) {
      vPps.setElement(i, pPs.getElement(i));
    }
    for (int i = am.getNumberOfInternalVariables(); i < size; i++) {
      vPps.setElement(i, pAlpha.getElement(i - am.getNumberOfInternalVariables()));
    }

    IVector vCps = new IVector(size);
    for (int i = 0; i < am.getNumberOfInternalVariables(); i++) {
      vCps.setElement(i, cPs.getElement(i));
    }
    for (int i = am.getNumberOfInternalVariables(); i < size; i++) {
      vCps.setElement(i, cAlpha.getElement(i - am.getNumberOfInternalVariables()));
    }

    IVector r = new IVector(fYg.getSize());
    IVector aux1 = vCps.add2(vPps);
    r = aux1.add2(fYg);

    return r;
  }

  @Override
  public IVector getYieldGrad(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    IVector dfds = this.getYieldGradStress(am, mat, cv, previous);
    IVector dfdq = this.getYieldGradInternalVar(am, mat, cv, previous);
    int size = dfds.getSize() + dfdq.getSize();
    IVector fYg = new IVector(size);
    for (int i = 0; i < am.getNumberOfDualInternalVariables(); i++) {
      fYg.setElement(i, dfds.getElement(i));
    }
    for (int i = dfds.getSize(); i < fYg.getSize(); i++) {
      fYg.setElement(i, dfdq.getElement(i - dfds.getSize()));
    }
    return fYg;
  }

  @Override
  public IVector getYieldGradStress(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    Tensor t = this.getInelasticGrad(am, mat, cv);
    IVector r = am.getActiveInternalVariablesVector(t.getTensor());
    return r;
  }

  @Override
  public IVector getYieldGradInternalVar(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    IVector fYgIv = new IVector(1);
    double i1 = this.getI1(cv);
    double j2 = this.getJ2(cv);
    double lambda = this.getLambda(am, mat, cv);
    double sigma = mat.getMaterialValues(Ottosen.YIELDING) + ((IVector) cv.get(SlfepCmOttosen.INTERNAL_VARIABLES)).getElement(0);
    double a = ((Ottosen) mat).getA();
    double b = ((Ottosen) mat).getB();
    double h = 2.0 * Math.sqrt((a * j2 + sigma * (lambda * Math.sqrt(j2) + b * i1)));
    double dfdq = 1.0 - (lambda * Math.sqrt(j2) + b * i1) / h;
    fYgIv.setElement(0, dfdq);
    return fYgIv;
  }

  /**
   * getD2J2ds2.
   * @param am am
   * @param mat mat
   * @param cv cv
   * @return Tensor
   */
  protected Tensor getD2J2ds2(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor d2J2ds2 = new Tensor(4);
    d2J2ds2.setElement(0, 0, 2.0 / 3.0);
    d2J2ds2.setElement(1, 1, 2.0 / 3.0);
    d2J2ds2.setElement(3, 3, 2.0 / 3.0);
    d2J2ds2.setElement(4, 4, -1.0 / 3.0);
    d2J2ds2.setElement(3, 4, 1.0);
    d2J2ds2.setElement(1, 4, 1.0);
    return d2J2ds2;
  }

  /**
   * getD2fDs2.
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous previous
   * @return IMatrix
   */
  protected IMatrix getD2fDs2(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {

    Tensor d = new Tensor(2);
    d.getTensor().setIdentity();
    Tensor dlds2 = this.getdLambdadsigma(am, mat, cv);

    double i1 = this.getI1(cv);
    double j2 = this.getJ2(cv);
    double j3 = this.getJ3(cv);
    Tensor dI1ds = this.getDI1ds(am, mat, cv);
    Tensor dJ2ds = this.getDJ2ds(am, mat, cv);
    Tensor dJ3ds = this.getdJ3ds(am, mat, cv);

    double lambda = this.getLambda(am, mat, cv);
    double dLambdaDo = this.getdLambdadTheta(am, mat, cv);
    double dOdj2 = (3.0 * Math.sqrt(3.0) * j3) / (4.0 * Math.pow(j2, 2.5));
    double dOdj3 = -Math.sqrt(3.0) / (2.0 * Math.pow(j2, 1.5));
    Tensor dlds = (dJ2ds.scale2(dOdj2)).add2(dJ3ds.scale2(dOdj3)).scale2(dLambdaDo);
    double sigma = ((IVector) cv.get(SlfepCmOttosen.INTERNAL_VARIABLES)).getElement(0);
    double a = ((Ottosen) mat).getA();
    double b = ((Ottosen) mat).getB();

    double h = Math.sqrt((a * j2 + sigma * (lambda * Math.sqrt(j2) + b * i1)));
    Tensor g = this.getInelasticGrad(am, mat, cv);

    Tensor d2J2ds2 = this.getD2J2ds2(am, mat, cv);// dJ2ds.ijVECkl(dJ2ds);

    Tensor aux1 = d2J2ds2.scale2(a);
    Tensor aux2 = dlds2.scale2(sigma * Math.sqrt(j2));
    Tensor aux3 = dlds.ijveckl(dJ2ds).scale2(sigma / (Math.sqrt(j2)));
    Tensor aux4 = d2J2ds2.scale2(-sigma * lambda / (4.0 * Math.pow(j2, 1.5)));
    Tensor aux5 = d2J2ds2.scale2(sigma * lambda / (2.0 * Math.sqrt(j2)));
    Tensor dgds = aux1.add2(aux2.add2(aux3.add2(aux4.add2(aux5))));

    Tensor aux6 = dJ2ds.scale2(a);
    Tensor aux7 = dlds.scale2(sigma * Math.sqrt(j2));
    Tensor aux8 = dJ2ds.scale2(sigma * lambda / (Math.sqrt(j2) * 2.0));
    Tensor aux9 = dI1ds.scale2(sigma * b);
    Tensor dhds = aux6.add2(aux7.add2(aux8.add2(aux9))).scale2(-1.0 / (2.0 * Math.pow(h, 3.0)));

    Tensor d2fds2 = (dgds.scale2(h / 2.0)).add2(g.ijveckl(dhds.scale2(1.0 / 2.0)));
    return am.reduceToMatrix(d2fds2);
  }

  /**
   * getD2fDq2.
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return matrix
   */
  protected IMatrix getD2fDq2(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    IMatrix d2fdq2 = new IMatrix(3, 3);
    Tensor sig = (Tensor) cv.get(SlfepCmOttosen.STRESS_TENSOR);
    double trSig = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
    if (trSig != 0) {

      double i1 = this.getI1(cv);
      double j2 = this.getJ2(cv);
      double lambda = this.getLambda(am, mat, cv);
      double sigma = ((IVector) cv.get(SlfepCmOttosen.INTERNAL_VARIABLES)).getElement(0);
      double a = ((Ottosen) mat).getA();
      double b = ((Ottosen) mat).getB();
      double h = 4.0 * Math.pow((a * j2 + sigma * (lambda * Math.sqrt(j2) + b * i1)), 1.5);
      double f = -Math.pow(lambda * Math.sqrt(j2) + b * i1, 2.0) / h;
      d2fdq2.setElement(0, 0, f);
      d2fdq2.setElement(1, 1, f);
      d2fdq2.setElement(2, 2, f);
      return d2fdq2;
    }
    return d2fdq2;
  }

  /**
   * getD2fDsDq.
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return matrix
   */
  protected IMatrix getD2fDsDq(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    IMatrix d2fdqds = new IMatrix(3, 3);
    double i1 = this.getI1(cv);
    double j2 = this.getJ2(cv);
    double j3 = this.getJ3(cv);
    Tensor dI1ds = this.getDI1ds(am, mat, cv);
    Tensor dJ2ds = this.getDJ2ds(am, mat, cv);
    Tensor dJ3ds = this.getdJ3ds(am, mat, cv);

    double lambda = this.getLambda(am, mat, cv);
    double dLambdaDo = this.getdLambdadTheta(am, mat, cv);
    double dOdj2 = (3.0 * Math.sqrt(3.0) * j3) / (4.0 * Math.pow(j2, 2.5));
    double dOdj3 = -Math.sqrt(3.0) / (2.0 * Math.pow(j2, 1.5));
    Tensor dlds = (dJ2ds.scale2(dOdj2)).add2(dJ3ds.scale2(dOdj3)).scale2(dLambdaDo);
    double sigma = ((IVector) cv.get(SlfepCmOttosen.INTERNAL_VARIABLES)).getElement(0);
    double a = ((Ottosen) mat).getA();
    double b = ((Ottosen) mat).getB();

    double h = Math.sqrt((a * j2 + sigma * (lambda * Math.sqrt(j2) + b * i1)));
    Tensor g = this.getInelasticGrad(am, mat, cv);

    Tensor dgdq = (dlds.scale2(Math.sqrt(j2))).add2(dJ2ds.scale2(lambda / (2.0 * Math.sqrt(j2))).add2(dI1ds.scale2(b)));
    double dhdq = -(lambda * Math.sqrt(j2) + b * i1) / h;

    Tensor aux1 = (dgdq.scale2(h)).add2(g.scale2(dhdq));

    d2fdqds.setElement(0, 0, aux1.getElement(0, 0));
    d2fdqds.setElement(0, 1, aux1.getElement(0, 1));
    d2fdqds.setElement(0, 2, aux1.getElement(0, 2));
    d2fdqds.setElement(1, 0, aux1.getElement(1, 0));
    d2fdqds.setElement(1, 1, aux1.getElement(1, 1));
    d2fdqds.setElement(1, 2, aux1.getElement(1, 2));
    d2fdqds.setElement(2, 0, aux1.getElement(2, 0));
    d2fdqds.setElement(2, 1, aux1.getElement(2, 1));
    d2fdqds.setElement(2, 2, aux1.getElement(2, 2));

    return d2fdqds;
  }

  /**
   * getD2fDqDs.
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return matrix
   */
  protected IMatrix getD2fDqDs(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    return this.getD2fDsDq(am, mat, cv, previous);
  }

  @Override
  public IMatrix getModuliTangentConsistent(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    IMatrix d = new IMatrix(this.getNumHardeningInternalVariables(), this.getNumHardeningInternalVariables());
    if (this.getNumHardeningInternalVariables() != 0) {
      double alpha = ((IVector) cv.get(SlfepCmOttosen.ALPHA)).getElement(0);
      double h = ((Hardenable) mat).getInelasticModulus(alpha);
      d.setElement(0, 0, h);
    }
    return d;
  }

  @Override
  public IMatrix getHeissianMatrix(IMatrix d, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    // compliance is the matrix that applied to the stress vector, returns the
    // strain vector
    // for plane stress:
    //
    // | Exx | | (1/E) -(Nu/E) 0 | |Sxx|
    // | Eyy | = |-(Nu/E) (1/E) 0 |*|Syy|
    // |Gamxy = 2Exy| | 0 0 (1/G)| |Sxy|
    //
    IMatrix compliance = am.getCompliance(mat.getPs());
    // size = 4, for 2D problems and, size = 7, for 3D problems
    int size = compliance.getNumCol() + d.getNumCol();

    double dGamma = (Double) cv.get(SlfepCmOttosen.PLASTIC_MULTIPLIER);
    // d2fds2(ijkl) = ((3/2) / [(3/2) ^ 0.5] * norm[s[n+1]]) * aux2
    // where, aux 2 = I(ijkl) - (1/3) * 1(ij) VEC 1(kl) +
    // -[(s[n+1]ij VEC s[n+1]kl) / (norm[s[n+1]] ^ 2)]
    IMatrix d2fds2 = this.getD2fDs2(am, mat, cv, previous);

    IMatrix heissian = new IMatrix(size, size);
    // First qudrant of matrix Inv[A] of step 3 in the
    // general closest point algorithm - BOX 3.5, page 146
    for (int i = 0; i < compliance.getNumRow(); i++) {
      for (int j = 0; j < compliance.getNumCol(); j++) {
        double delta = dGamma * d2fds2.getElement(i, j);
        double value = compliance.getElement(i, j) + delta;
        heissian.setElement(i, j, value);
      }
    }
    // Second qudrant of matrix Inv[A] of step 3 in the
    // general closest point algorithm - BOX 3.5, page 146
    IMatrix d2fdsdq = this.getD2fDqDs(am, mat, cv, previous);
    for (int i = 0; i < compliance.getNumRow(); i++) {
      for (int j = compliance.getNumCol(); j < heissian.getNumCol(); j++) {
        double delta = dGamma * d2fdsdq.getElement(i, j - compliance.getNumCol());
        heissian.setElement(i, j, delta);
      }
    }
    // Third qudrant of matrix Inv[A] of step 3 in the
    // general closest point algorithm - BOX 3.5, page 146
    IMatrix d2fdqds = this.getD2fDqDs(am, mat, cv, previous);
    for (int i = compliance.getNumRow(); i < heissian.getNumRow(); i++) {
      for (int j = 0; j < compliance.getNumCol(); j++) {
        double delta = dGamma * d2fdqds.getElement(i - compliance.getNumRow(), j);
        heissian.setElement(i, j, delta);
      }
    }
    // Fourth qudrant of matrix Inv[A] of step 3 in the
    // general closest point algorithm - BOX 3.5, page 146
    IMatrix aux = d.inverse();
    IMatrix d2fdq2 = this.getD2fDq2(am, mat, cv, previous);
    for (int i = compliance.getNumRow(); i < heissian.getNumRow(); i++) {
      for (int j = compliance.getNumCol(); j < heissian.getNumCol(); j++) {
        double value = aux.getElement(i - compliance.getNumRow(), j - compliance.getNumCol()) + dGamma * d2fdq2.getElement(i - compliance.getNumRow(), j - compliance.getNumCol());
        heissian.setElement(i, j, value);
      }
    }

    return heissian;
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

  /**
   * The method computes the unload law.
   * @param e strain eigenvalues.
   * @param am analysis model.
   * @param mat material.
   * @param cv constitutive variables.
   * @param previous constitutive variables.
   */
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

  /**
   * getNumHardeningInternalVariables.
   * @return Return the number of hardening internal variables.
   */
  public int getNumHardeningInternalVariables() {
    return numHardeningInternalVar;
  }

  /**
   * Returns the constitutive variables labels.
   * @return Returns the constitutive variables labels.
   */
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
    previous.put(SlfepCmOttosen.TOTAL_STRAIN_VECTOR, new IVector(am.getNumberOfInternalVariables()));
    previous.put(SlfepCmOttosen.STRESS_TENSOR, new Tensor(2));
    previous.put(SlfepCmOttosen.PLASTIC_STRAIN, new Tensor(2));
    previous.put(SlfepCmOttosen.INTERNAL_VARIABLES, aux);
    previous.put(SlfepCmOttosen.ALPHA, aux);
    previous.put(SlfepCmOttosen.PLASTIC_MULTIPLIER, 0.0);
    previous.put(SlfepCmOttosen.DELTA_PLASTIC_STRAIN,  new Tensor(2));
    previous.put(SlfepCmOttosen.LOADING_FUNCTION, 0.0);
    double k0 = ((Ottosen) mat).getMaterialValues(Ottosen.YIELDING);
    previous.put(SlfepCmOttosen.KAPPA, k0);

    cv.put(SlfepCmOttosen.TOTAL_STRAIN_VECTOR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(SlfepCmOttosen.STRESS_TENSOR, new Tensor(2));
    cv.put(SlfepCmOttosen.PLASTIC_STRAIN, new Tensor(2));
    cv.put(SlfepCmOttosen.INTERNAL_VARIABLES, aux);
    cv.put(SlfepCmOttosen.ALPHA, aux);
    cv.put(SlfepCmOttosen.PLASTIC_MULTIPLIER, 0.0);
    cv.put(SlfepCmOttosen.DELTA_PLASTIC_STRAIN,  new Tensor(2));
    cv.put(SlfepCmOttosen.LOADING_FUNCTION, 0.0);
    cv.put(SlfepCmOttosen.KAPPA, k0);

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SlfepCmOttosen.LOADING_FUNCTION, cv.get(SlfepCmOttosen.LOADING_FUNCTION));
    previous.put(SlfepCmOttosen.KAPPA, cv.get(SlfepCmOttosen.KAPPA));
    previous.put(SlfepCmOttosen.PLASTIC_MULTIPLIER, cv.get(SlfepCmOttosen.PLASTIC_MULTIPLIER));
    previous.put(SlfepCmOttosen.DELTA_PLASTIC_STRAIN, new Tensor((Tensor) cv.get(SlfepCmOttosen.DELTA_PLASTIC_STRAIN)));
    previous.put(SlfepCmOttosen.ALPHA, cv.get(SlfepCmOttosen.ALPHA));
    previous.put(SlfepCmOttosen.INTERNAL_VARIABLES, cv.get(SlfepCmOttosen.INTERNAL_VARIABLES));
    previous.put(SlfepCmOttosen.PLASTIC_STRAIN, new Tensor((Tensor) cv.get(SlfepCmOttosen.PLASTIC_STRAIN)));
    previous.put(SlfepCmOttosen.STRESS_TENSOR, new Tensor((Tensor) cv.get(SlfepCmOttosen.STRESS_TENSOR)));
    previous.put(SlfepCmOttosen.TOTAL_STRAIN_VECTOR, new IVector((IVector) cv.get(SlfepCmOttosen.TOTAL_STRAIN_VECTOR)));

  }

}