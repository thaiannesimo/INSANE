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

package br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.elastoplasticmodels;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.VonMises;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.Hardenable;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a ElastoPlastic VonMises constitutive model.
 * @author Danilo Bento Oliveira
 * @since 29/05/2015
 */
public class SlfepCmRankine extends ElastoPlasticConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String TOTAL_STRAIN_VECTOR = "TOTAL_STRAIN_VECTOR";
  private int numHardeningInternalVar = 1;

  /** Constructs this Constitutive Model. */
  public SlfepCmRankine() {

  }

  @Override
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor m = this.getInelasticGrad(am, mat, cv); // m = stress based
    Tensor mb = this.getElasticTensor(am, mat, cv).ijkldotkl(m); // mb = strain based
    mb.scale(-1.0);
    return mb;
  }

  @Override
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor n = this.getInelasticGrad(am, mat, cv); // n = stress based
    Tensor nb = this.getElasticTensor(am, mat, cv).ijkldotkl(n); // nb = strain based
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
    // df/ds -> see page 191 book:
    // "Computational Methods for Plasticity: Theory and Applications" -
    // authors: Souza Neto; Peric; Owen
    Tensor sig = new Tensor((Tensor) cv.get(SlfepCmRankine.STRESS_TENSOR));
    double trSig = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
    if (trSig != 0) {
      /*
       * d.getTensor().setIdentity(); d.scale(-(1.0 / 3.0) * trSig); Tensor s = sig.add2(d); double norm =
       * Math.sqrt(s.ijDOTij(s).getElement(0, 0)); s.scale(Math.sqrt(6.0) * (1.0 / norm)); Tensor i = new Tensor(2);
       * i.getTensor().setIdentity(); s.sub3(i); return s;
       */
      // Tensor s = new Tensor(2);
      // s.setElement(0 , 0, 3.0);
      // s.setElement(1 , 1, 0.0);
      // s.setElement(2 , 2, 0.0);

      Tensor dJ2ds = this.getDJ2ds(am, mat, cv);
      double dfdj2 = this.getDfdJ2(am, mat, cv);
      Tensor dJ3ds = this.getDJ3ds(am, mat, cv);
      double dfdj3 = this.getDfdJ3(am, mat, cv);
      Tensor dI1ds = this.getDI1ds(am, mat, cv);
      Tensor aux1 = dJ2ds.scale2(dfdj2);
      Tensor aux2 = dJ3ds.scale2(dfdj3);
      Tensor dfds = aux1.add2(aux2.add2(dI1ds));
      return dfds;
    }
    return sig;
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
   * getDI1ds.
   * @param am am
   * @param mat mat
   * @param cv cv
   * @return tensor
   */
  protected Tensor getDI1ds(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor sig = (Tensor) cv.get(SlfepCmRankine.STRESS_TENSOR);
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
    Tensor sig = (Tensor) cv.get(SlfepCmRankine.STRESS_TENSOR);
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
    double j2 = this.getJ2(cv);
    double j3 = this.getJ3(cv);
    double cos = Math.cos(this.getTheta(am, mat, cv));
    double aux1 = 4.0 * Math.pow(cos, 2.0) - 1.0;
    double dfdj2 = cos * Math.sqrt(3.0 / j2) - 9.0 * j3 / (2.0 * Math.pow(j2, 2.0) * aux1);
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

    Tensor sig = (Tensor) cv.get(SlfepCmRankine.STRESS_TENSOR);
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

    Tensor sig = (Tensor) cv.get(SlfepCmRankine.STRESS_TENSOR);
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

    Tensor sig = (Tensor) cv.get(SlfepCmRankine.STRESS_TENSOR);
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
   * getDfdJ3.
   * @param cv cv.
   * @return dfdj3.
   */
  protected double getDfdJ3(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {

    double j2 = this.getJ2(cv);
    double aux1 = 4.0 * Math.pow(Math.cos(this.getTheta(am, mat, cv)), 2.0) - 1.0;
    double dfdj3 = 3.0 / (j2 * aux1);
    return dfdj3;
  }

  /**
   * getTheta.
   * @param cv cv.
   * @return Theta.
   */
  protected double getTheta(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor sig = (Tensor) cv.get(SlfepCmRankine.STRESS_TENSOR);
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

  @Override
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    // strain based
    Tensor m = this.getInelasticGrad(am, mat, cv);
    Tensor n = this.getInelasticGrad(am, mat, cv);
    Tensor elasticTensor = this.getElasticTensor(am, mat, cv);

    Tensor dH = n.ijdotij(elasticTensor.ijkldotkl(m));

    Tensor h = new Tensor(0);
    double alpha = ((IVector) cv.get(SlfepCmRankine.ALPHA)).getElement(0);
    double hsModulus = ((Hardenable) mat).getInelasticModulus(alpha);
    h.setElement(0, 0, 3.0 * hsModulus);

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
    double q = ((IVector) cv.get(SlfepCmRankine.INTERNAL_VARIABLES)).getElement(0);
    double sy = mat.getMaterialValues(VonMises.YIELDING);
    double phi = 2.0 * Math.sqrt(3.0 * this.getJ2(cv)) * Math.cos(this.getTheta(am, mat, cv)) + this.getI1(cv) + 3.0 * (q - sy);
    return phi;
  }

  @Override
  public IVector getInternalVariables(AnalysisModel am, Material mat, IVector alpha, HashMap<Object, Object> cv) {
    IVector q = new IVector(1);
    double a = alpha.getElement(0);
    double h = ((Hardenable) mat).getInelasticModulus(a);
    double kappa = -a * h;
    q.setElement(0, kappa);
    return q;
  }

  @Override
  public IVector getResidualPlasticFlow(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    double dGamma = (Double) cv.get(SlfepCmRankine.PLASTIC_MULTIPLIER);
    IVector fYg = this.getYieldGrad(am, mat, cv, previous);
    fYg.scale(dGamma);

    IVector pPs = am.getActiveInternalVariablesVector(((Tensor) previous.get(SlfepCmRankine.PLASTIC_STRAIN)).getTensor());
    IVector cPs = am.getActiveInternalVariablesVector(((Tensor) cv.get(SlfepCmRankine.PLASTIC_STRAIN)).getTensor());
    cPs = cPs.scale2(-1.0);

    IVector pAlpha = (IVector) previous.get(SlfepCmRankine.ALPHA);
    IVector cAlpha = (IVector) cv.get(SlfepCmRankine.ALPHA);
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
    fYgIv.setElement(0, 3.0);
    return fYgIv;
  }

  /**
   * getD2J3DS2.
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous previous
   * @return Tensor
   */
  protected Tensor getD2J3DS2(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    Tensor sig = (Tensor) cv.get(SlfepCmRankine.STRESS_TENSOR);
    double tr = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
    Tensor d = new Tensor(2);
    d.getTensor().setIdentity();
    d.scale(-(1.0 / 3.0) * tr);
    Tensor s = sig.add2(d);

    IMatrix x2 = new IMatrix(6, 6);
    x2.setElement(0, 0, s.getElement(0, 0) - s.getElement(1, 1) - s.getElement(2, 2));
    x2.setElement(1, 1, s.getElement(1, 1) - s.getElement(0, 0) - s.getElement(2, 2));
    x2.setElement(2, 2, s.getElement(2, 2) - s.getElement(1, 1) - s.getElement(0, 0));
    x2.setElement(3, 3, -6.0 * s.getElement(2, 2));
    x2.setElement(4, 4, -6.0 * s.getElement(0, 0));
    x2.setElement(5, 5, -6.0 * s.getElement(1, 1));

    x2.setElement(1, 0, 2.0 * s.getElement(2, 2));
    x2.setElement(0, 1, 2.0 * s.getElement(2, 2));

    x2.setElement(0, 2, 2.0 * s.getElement(1, 1));
    x2.setElement(2, 0, 2.0 * s.getElement(1, 1));

    x2.setElement(0, 3, 2.0 * s.getElement(1, 0));
    x2.setElement(3, 0, 2.0 * s.getElement(1, 0));

    x2.setElement(0, 4, -4.0 * s.getElement(2, 1));
    x2.setElement(4, 0, -4.0 * s.getElement(2, 1));

    x2.setElement(0, 5, 2.0 * s.getElement(2, 0));
    x2.setElement(5, 0, 2.0 * s.getElement(2, 0));

    x2.setElement(1, 2, 2.0 * s.getElement(0, 0));
    x2.setElement(2, 1, 2.0 * s.getElement(0, 0));

    x2.setElement(1, 3, 2.0 * s.getElement(0, 1));
    x2.setElement(3, 1, 2.0 * s.getElement(0, 1));

    x2.setElement(1, 4, 2.0 * s.getElement(1, 2));
    x2.setElement(4, 1, 2.0 * s.getElement(1, 2));

    x2.setElement(1, 5, -4.0 * s.getElement(2, 0));
    x2.setElement(5, 1, -4.0 * s.getElement(2, 0));

    x2.setElement(2, 3, -4.0 * s.getElement(0, 1));
    x2.setElement(3, 2, -4.0 * s.getElement(0, 1));

    x2.setElement(2, 4, 2.0 * s.getElement(1, 2));
    x2.setElement(4, 2, 2.0 * s.getElement(1, 2));

    x2.setElement(2, 5, 2.0 * s.getElement(2, 1));
    x2.setElement(5, 2, 2.0 * s.getElement(2, 1));

    x2.setElement(3, 4, 6.0 * s.getElement(2, 0));
    x2.setElement(4, 3, 6.0 * s.getElement(2, 0));

    x2.setElement(3, 5, 6.0 * s.getElement(1, 2));
    x2.setElement(5, 3, 6.0 * s.getElement(1, 2));

    x2.setElement(4, 5, 6.0 * s.getElement(0, 1));
    x2.setElement(5, 4, 6.0 * s.getElement(0, 1));

    Tensor f = new Tensor(4);

    f.setElement(0, 0, x2.getElement(0, 0));
    f.setElement(1, 1, x2.getElement(0, 1));
    f.setElement(2, 2, x2.getElement(0, 2));
    f.setElement(0, 1, x2.getElement(0, 3) / (2.0));
    f.setElement(1, 0, x2.getElement(0, 3) / (2.0));
    f.setElement(0, 2, x2.getElement(0, 5) / 2.0);
    f.setElement(2, 0, x2.getElement(0, 5) / 2.0);
    f.setElement(1, 2, x2.getElement(0, 4) / 2.0);
    f.setElement(2, 1, x2.getElement(0, 4) / 2.0);

    f.setElement(3, 3, x2.getElement(1, 0));
    f.setElement(4, 4, x2.getElement(1, 1));
    f.setElement(5, 5, x2.getElement(1, 2));
    f.setElement(3, 4, x2.getElement(1, 3) / (2.0));
    f.setElement(4, 3, x2.getElement(1, 3) / (2.0));
    f.setElement(3, 5, x2.getElement(1, 5) / 2.0);
    f.setElement(5, 3, x2.getElement(1, 5) / 2.0);
    f.setElement(4, 5, x2.getElement(1, 4) / 2.0);
    f.setElement(5, 4, x2.getElement(1, 4) / 2.0);

    f.setElement(6, 6, x2.getElement(2, 0));
    f.setElement(7, 7, x2.getElement(2, 1));
    f.setElement(8, 8, x2.getElement(2, 2));
    f.setElement(6, 7, x2.getElement(2, 3) / (2.0));
    f.setElement(7, 6, x2.getElement(2, 3) / (2.0));
    f.setElement(6, 8, x2.getElement(2, 5) / 2.0);
    f.setElement(8, 6, x2.getElement(2, 5) / 2.0);
    f.setElement(7, 8, x2.getElement(2, 4) / 2.0);
    f.setElement(8, 7, x2.getElement(2, 4) / 2.0);

    f.setElement(0, 3, x2.getElement(3, 0) / 2.0);
    f.setElement(1, 4, x2.getElement(3, 1) / 2.0);
    f.setElement(2, 5, x2.getElement(3, 2) / 2.0);
    f.setElement(0, 4, x2.getElement(3, 3) / (2.0));
    f.setElement(1, 3, x2.getElement(3, 3) / (2.0));
    f.setElement(0, 5, x2.getElement(3, 5) / 2.0);
    f.setElement(2, 3, x2.getElement(3, 5) / 2.0);
    f.setElement(1, 5, x2.getElement(3, 4) / 2.0);
    f.setElement(2, 4, x2.getElement(3, 4) / 2.0);

    f.setElement(3, 0, x2.getElement(3, 0));
    f.setElement(4, 1, x2.getElement(3, 1));
    f.setElement(5, 2, x2.getElement(3, 2));
    f.setElement(4, 0, x2.getElement(3, 3) / (2.0));
    f.setElement(3, 1, x2.getElement(3, 3) / (2.0));
    f.setElement(5, 0, x2.getElement(3, 5) / 2.0);
    f.setElement(3, 2, x2.getElement(3, 5) / 2.0);
    f.setElement(5, 1, x2.getElement(3, 4) / 2.0);
    f.setElement(4, 2, x2.getElement(3, 4) / 2.0);

    f.setElement(0, 6, x2.getElement(5, 0) / 2.0);
    f.setElement(1, 7, x2.getElement(5, 1) / 2.0);
    f.setElement(2, 8, x2.getElement(5, 2) / 2.0);
    f.setElement(0, 7, x2.getElement(5, 3) / (2.0));
    f.setElement(1, 6, x2.getElement(5, 3) / (2.0));
    f.setElement(0, 8, x2.getElement(5, 5) / 2.0);
    f.setElement(2, 6, x2.getElement(5, 5) / 2.0);
    f.setElement(1, 8, x2.getElement(5, 4) / 2.0);
    f.setElement(2, 7, x2.getElement(5, 4) / 2.0);

    f.setElement(6, 0, x2.getElement(5, 0) / 2.0);
    f.setElement(7, 1, x2.getElement(5, 1) / 2.0);
    f.setElement(8, 2, x2.getElement(5, 2));
    f.setElement(7, 0, x2.getElement(5, 3) / (2.0));
    f.setElement(6, 1, x2.getElement(5, 3) / (2.0));
    f.setElement(8, 0, x2.getElement(5, 5) / 2.0);
    f.setElement(6, 2, x2.getElement(5, 5) / 2.0);
    f.setElement(8, 1, x2.getElement(5, 4) / 2.0);
    f.setElement(7, 2, x2.getElement(5, 4) / 2.0);

    f.setElement(3, 6, x2.getElement(4, 0));
    f.setElement(4, 7, x2.getElement(4, 1));
    f.setElement(5, 8, x2.getElement(4, 2));
    f.setElement(3, 7, x2.getElement(4, 3) / (2.0));
    f.setElement(4, 6, x2.getElement(4, 3) / (2.0));
    f.setElement(3, 8, x2.getElement(4, 5) / 2.0);
    f.setElement(5, 6, x2.getElement(4, 5) / 2.0);
    f.setElement(4, 8, x2.getElement(4, 4) / 2.0);
    f.setElement(5, 7, x2.getElement(4, 4) / 2.0);

    f.setElement(6, 3, x2.getElement(4, 0));
    f.setElement(7, 4, x2.getElement(4, 1));
    f.setElement(8, 5, x2.getElement(4, 2));
    f.setElement(7, 3, x2.getElement(4, 3) / (2.0));
    f.setElement(6, 4, x2.getElement(4, 3) / (2.0));
    f.setElement(8, 3, x2.getElement(4, 5) / 2.0);
    f.setElement(6, 5, x2.getElement(4, 5) / 2.0);
    f.setElement(8, 4, x2.getElement(4, 4) / 2.0);
    f.setElement(7, 5, x2.getElement(4, 4) / 2.0);

    return f.scale2(1.0 / 3.0);
  }

  /**
   * getD2fDS2.
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return vector
   */
  protected IMatrix getD2fDS2(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    double j2 = this.getJ2(cv);
    double j3 = this.getJ3(cv);

    double cos = Math.cos(this.getTheta(am, mat, cv));
    double a1 = 4.0 * Math.pow(cos, 2.0) - 1.0;

    double aux1 = -(3.0 * Math.sqrt(3.0) * j3 / (4.0 * Math.pow(j2, 3.0) * a1) + cos / (2.0 * Math.pow(j2, 1.5)));
    double aux2 = 27.0 * Math.pow(j3, 2.0) * cos / (Math.pow(j2, 4.5) * Math.pow(a1, 3.0));
    double aux3 = aux1 + aux2;
    Tensor df1 = (this.getDJ2ds(am, mat, cv).ijveckl(this.getDJ2ds(am, mat, cv))).scale2(aux3);

    double aux4 = (cos / Math.sqrt(j2) - 3.0 * Math.sqrt(3.0) * j3 / (2.0 * Math.pow(j2, 2.0) * a1));
    Tensor d = new Tensor(2);
    d.getTensor().setIdentity();
    Tensor i = new Tensor(4);
    i.setTensor((d.ikvecjl(d)).getTensor());
    Tensor a2 = d.ijveckl(d);
    Tensor df2 = i.sub3(a2.scale2(1.0 / 3.0)).scale2(aux4);

    double aux5 = Math.sqrt(3.0) / (j2 * a1);
    Tensor df3 = this.getD2J3DS2(am, mat, cv, previous).scale2(aux5);

    double aux6 = 4.0 * Math.sqrt(3.0) / (Math.pow(j2, 2.0) * a1) - (18.0 * cos * j3 / (Math.pow(j2, 3.5) * Math.pow(a1, 3.0)));
    Tensor df4 = this.getDJ2ds(am, mat, cv).ijveckl(this.getDJ3ds(am, mat, cv)).scale2(aux6);

    double aux7 = Math.sqrt(3.0) / (2.0 * a1 * Math.pow(j2, 2.0));
    double aux8 = (4.0 * Math.sqrt(3.0) * j3 * cos / Math.pow(a1 * Math.sqrt(j2), 3.0) - 1 / a1) * (3.0 * Math.sqrt(3.0) / (2.0 * Math.pow(j2, 2.0)));
    double aux9 = aux7 + aux8;
    Tensor df5 = this.getDJ3ds(am, mat, cv).ijveckl(this.getDJ2ds(am, mat, cv)).scale2(aux9);

    double aux10 = -12.0 * cos / (Math.pow(a1, 3.0) * Math.pow(j2, 2.5));
    Tensor df6 = this.getDJ3ds(am, mat, cv).ijveckl(this.getDJ3ds(am, mat, cv)).scale2(aux10);

    Tensor d2fDS2 = df1.add2(df2.add2(df3.add2(df4.add2(df5.add2(df6)))));

    return am.reduceToMatrix(d2fDS2);
  }

  /**
   * getD2fDQ2.
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return matrix
   */
  protected IMatrix getD2fDQ2(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    Tensor d2fdq2 = new Tensor(4);
    return am.reduceToMatrix(d2fdq2);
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
    Tensor d2fdsdq = new Tensor(4);
    return am.reduceToMatrix(d2fdsdq);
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
    Tensor d2fdqds = new Tensor(4);
    return am.reduceToMatrix(d2fdqds);
  }

  @Override
  public IMatrix getModuliTangentConsistent(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    IMatrix d = new IMatrix(this.getNumHardeningInternalVariables(), this.getNumHardeningInternalVariables());
    if (this.getNumHardeningInternalVariables() != 0) {
      double alpha = ((IVector) cv.get(SlfepCmRankine.ALPHA)).getElement(0);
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

    double dGamma = (Double) cv.get(SlfepCmRankine.PLASTIC_MULTIPLIER);
    // d2fds2(ijkl) = ((3/2) / [(3/2) ^ 0.5] * norm[s[n+1]]) * aux2
    // where, aux 2 = I(ijkl) - (1/3) * 1(ij) VEC 1(kl) +
    // -[(s[n+1]ij VEC s[n+1]kl) / (norm[s[n+1]] ^ 2)]
    IMatrix d2fds2 = this.getD2fDS2(am, mat, cv, previous);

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
    // Fourth qudrant of matrix Inv[A] of step 3 in the
    // general closest point algorithm - BOX 3.5, page 146
    IMatrix aux = d.inverse();
    IMatrix d2fdq2 = this.getD2fDQ2(am, mat, cv, previous);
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
    previous.put(SlfepCmRankine.TOTAL_STRAIN_VECTOR, new IVector(am.getNumberOfInternalVariables()));
    previous.put(SlfepCmRankine.STRESS_TENSOR, new Tensor(2));
    previous.put(SlfepCmRankine.PLASTIC_STRAIN, new Tensor(2));
    previous.put(SlfepCmRankine.INTERNAL_VARIABLES, aux);
    previous.put(SlfepCmRankine.ALPHA, aux);
    previous.put(SlfepCmRankine.PLASTIC_MULTIPLIER, 0.0); 
    previous.put(SlfepCmRankine.DELTA_PLASTIC_STRAIN,  new Tensor(2));
    previous.put(SlfepCmRankine.LOADING_FUNCTION, 0.0);
    double k0 = ((VonMises) mat).getMaterialValues(VonMises.YIELDING);
    previous.put(SlfepCmRankine.KAPPA, k0);

    cv.put(SlfepCmRankine.TOTAL_STRAIN_VECTOR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(SlfepCmRankine.STRESS_TENSOR, new Tensor(2));
    cv.put(SlfepCmRankine.PLASTIC_STRAIN, new Tensor(2));
    cv.put(SlfepCmRankine.INTERNAL_VARIABLES, aux);
    cv.put(SlfepCmRankine.ALPHA, aux);
    cv.put(SlfepCmRankine.PLASTIC_MULTIPLIER, 0.0);
    cv.put(SlfepCmRankine.DELTA_PLASTIC_STRAIN,  new Tensor(2));
    cv.put(SlfepCmRankine.LOADING_FUNCTION, 0.0);
    cv.put(SlfepCmRankine.KAPPA, k0);

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SlfepCmRankine.LOADING_FUNCTION, cv.get(SlfepCmRankine.LOADING_FUNCTION));
    previous.put(SlfepCmRankine.KAPPA, cv.get(SlfepCmRankine.KAPPA));
    previous.put(SlfepCmRankine.PLASTIC_MULTIPLIER, cv.get(SlfepCmRankine.PLASTIC_MULTIPLIER));
    previous.put(SlfepCmRankine.DELTA_PLASTIC_STRAIN, new Tensor((Tensor) cv.get(SlfepCmRankine.DELTA_PLASTIC_STRAIN)));
    previous.put(SlfepCmRankine.ALPHA, cv.get(SlfepCmRankine.ALPHA));
    previous.put(SlfepCmRankine.INTERNAL_VARIABLES, cv.get(SlfepCmRankine.INTERNAL_VARIABLES));
    previous.put(SlfepCmRankine.PLASTIC_STRAIN, new Tensor((Tensor) cv.get(SlfepCmRankine.PLASTIC_STRAIN)));
    previous.put(SlfepCmRankine.STRESS_TENSOR, new Tensor((Tensor) cv.get(SlfepCmRankine.STRESS_TENSOR)));
    previous.put(SlfepCmRankine.TOTAL_STRAIN_VECTOR, new IVector((IVector) cv.get(SlfepCmRankine.TOTAL_STRAIN_VECTOR)));

  }

}