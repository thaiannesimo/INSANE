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

package br.ufmg.dees.insane.materialmedia.constitutivemodel.filter;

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
 * 
 * @author Danilo Bento Oliveira
 * @since 29/05/2015
 */
public class SLFEPCMRankine extends ElastoPlasticConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String TOTAL_STRAIN_VECTOR = "TOTAL_STRAIN_VECTOR";
  private int numHardeningInternalVar = 1;

  /** Constructs this Constitutive Model. */
  public SLFEPCMRankine() {

  }

  /** {@inheritDoc} */
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor m = this.getInelasticGrad(am, mat, cv); // m = stress based
    Tensor mb = this.getElasticTensor(am, mat, cv).ijklDOTkl(m); // mb = strain
                                                                 // based
    mb.scale(-1.0);
    return mb;
  }

  /** {@inheritDoc} */
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor n = this.getInelasticGrad(am, mat, cv); // n = stress based
    Tensor nb = this.getElasticTensor(am, mat, cv).ijklDOTkl(n); // nb = strain
                                                                 // based
    return nb;
  }

  /**
   * Associated plasticity the inelastic gradient n=m.
   * 
   * @param am am
   * @param mat mat
   * @param cv cv
   * @return tensor
   */
  public Tensor getInelasticGrad(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    // df/ds -> see page 191 book:
    // "Computational Methods for Plasticity: Theory and Applications" -
    // authors: Souza Neto; Peric; Owen
    Tensor sig = new Tensor((Tensor) cv.get(SLFEPCMRankine.STRESS_TENSOR));
    double trSig = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
    if (trSig != 0) {
      /*
       * d.getTensor().setIdentity(); d.scale(-(1.0 / 3.0) * trSig); Tensor s =
       * sig.add2(d); double norm = Math.sqrt(s.ijDOTij(s).getElement(0, 0));
       * s.scale(Math.sqrt(6.0) * (1.0 / norm)); Tensor i = new Tensor(2);
       * i.getTensor().setIdentity(); s.sub3(i); return s;
       */
      // Tensor s = new Tensor(2);
      // s.setElement(0 , 0, 3.0);
      // s.setElement(1 , 1, 0.0);
      // s.setElement(2 , 2, 0.0);

      Tensor dJ2ds = this.getdJ2ds(am, mat, cv);
      double dfdj2 = this.getdfdJ2(am, mat, cv);
      Tensor dJ3ds = this.getdJ3ds(am, mat, cv);
      double dfdj3 = this.getdfdJ3(am, mat, cv);
      Tensor dI1ds = this.getdI1ds(am, mat, cv);
      Tensor aux1 = dJ2ds.scale2(dfdj2);
      Tensor aux2 = dJ3ds.scale2(dfdj3);
      Tensor dfds = aux1.add2(aux2.add2(dI1ds));
      return dfds;
    }
    return sig;
  }

  /**
   * @param cv cv.
   * @return I1.
   */
  protected double getI1(HashMap<Object, Object> cv) {
    Tensor sig = (Tensor) cv.get(SLFEPCMOttosen.STRESS_TENSOR);
    double I1 = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
    return I1;
  }

  /**
   * @param am am
   * @param mat mat
   * @param cv cv
   * @return tensor
   */
  protected Tensor getdI1ds(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor sig = (Tensor) cv.get(SLFEPCMRankine.STRESS_TENSOR);
    double trSig = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
    if (trSig != 0) {
      Tensor d = new Tensor(2);
      d.getTensor().setIdentity();
      return d;
    }
    return sig;
  }

  /**
   * @param cv cv.
   * @return j2.
   */
  protected double getJ2(HashMap<Object, Object> cv) {
    Tensor sig = (Tensor) cv.get(SLFEPCMRankine.STRESS_TENSOR);
    double tr = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
    Tensor d = new Tensor(2);
    d.getTensor().setIdentity();
    d.scale(-(1.0 / 3.0) * tr);
    Tensor s = sig.add2(d);
    Tensor fi = s.ijDOTij(s);
    fi.scale(1.0 / 2.0);
    return fi.getElement(0, 0);
  }

  /**
   * @param cv cv.
   * @return dfdj2.
   */
  protected double getdfdJ2(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    double j2 = this.getJ2(cv);
    double j3 = this.getJ3(cv);
    double cos = Math.cos(this.gettheta(am, mat, cv));
    double aux1 = 4.0 * Math.pow(cos, 2.0) - 1.0;
    double dfdj2 = cos * Math.sqrt(3.0 / j2) - 9.0 * j3 / (2.0 * Math.pow(j2, 2.0) * aux1);
    return dfdj2;
  }

  /**
   * @param am am
   * @param mat mat
   * @param cv cv
   * @return tensor
   */
  protected Tensor getdJ2ds(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {

    Tensor sig = (Tensor) cv.get(SLFEPCMRankine.STRESS_TENSOR);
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
   * @param cv cv.
   * @return j3.
   */
  protected double getJ3(HashMap<Object, Object> cv) {

    Tensor sig = (Tensor) cv.get(SLFEPCMRankine.STRESS_TENSOR);
    double tr = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
    Tensor d = new Tensor(2);
    d.getTensor().setIdentity();
    d.scale(-(1.0 / 3.0) * tr);
    Tensor s = sig.add2(d);
    Tensor fi = s.ikDOTkj(s);
    Tensor J3 = s.ijDOTij(fi);
    J3.scale(1.0 / 3.0);
    return J3.getElement(0, 0);

  }

  /**
   * @param am am
   * @param mat mat
   * @param cv cv
   * @return dfdj3.
   */
  protected Tensor getdJ3ds(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {

    Tensor sig = (Tensor) cv.get(SLFEPCMRankine.STRESS_TENSOR);
    double trSig = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
    if (trSig != 0) {
      double j2 = this.getJ2(cv);
      Tensor d = new Tensor(2);
      d.getTensor().setIdentity();
      d.scale(-(1.0 / 3.0) * trSig);
      Tensor s = sig.add2(d);
      Tensor f = new Tensor(2);
      f.getTensor().setIdentity();
      Tensor t = s.ikDOTkj(s).add2(f.scale(-2.0 * j2 / 3.0));
      return t;
    }
    return sig;
  }

  /**
   * @param cv cv.
   * @return dfdj3.
   */
  protected double getdfdJ3(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {

    double j2 = this.getJ2(cv);
    double aux1 = 4.0 * Math.pow(Math.cos(this.gettheta(am, mat, cv)), 2.0) - 1.0;
    double dfdj3 = 3.0 / (j2 * aux1);
    return dfdj3;
  }

  /**
   * @param cv cv.
   * @return Theta.
   */
  protected double gettheta(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor sig = (Tensor) cv.get(SLFEPCMRankine.STRESS_TENSOR);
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

  /** {@inheritDoc} */
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    // strain based
    Tensor m = this.getInelasticGrad(am, mat, cv);
    Tensor n = this.getInelasticGrad(am, mat, cv);
    Tensor elasticTensor = this.getElasticTensor(am, mat, cv);

    Tensor dH = n.ijDOTij(elasticTensor.ijklDOTkl(m));

    Tensor h = new Tensor(0);
    double alpha = ((IVector) cv.get(SLFEPCMRankine.ALPHA)).getElement(0);
    double hsModulus = ((Hardenable) mat).getInelasticModulus(alpha);
    h.setElement(0, 0, 3.0 * hsModulus);

    h.add(dH);
    if (hsModulus < 0.0) {
      h.scale(-1.0);
    }

    if (h.getElement(0, 0) != 0) {
      h.setElement(0, 0, 1.0 / h.getElement(0, 0));
    } else {
      h.setElement(0, 0, 0.0);
    }
    return h;
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.materialMedia.constitutivemodel.filter.ElastoPlasticConstitutiveModelFilter#getLoadingFunction(br.ufmg.dees.insane.analysismodel.AnalysisModel,
   *      br.ufmg.dees.insane.materialMedia.material.Material,
   *      java.util.HashMap, java.util.HashMap)
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return yielding function
   */
  public double getLoadingFunction(AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    /*
     * Tensor stressEigenvalues = new Tensor(2);
     * 
     * Tensor sig = new Tensor((Tensor) cv.get(SLFEPCMRankine.STRESS_TENSOR));
     * //am.getDualInternalVariablesOperator(sig.getTensor()); IMatrix aux = new
     * IMatrix (3, 3); aux.setElement(0, 0, sig.getElement(0, 0));
     * aux.setElement(0, 1, sig.getElement(1, 0)); aux.setElement(0, 2,
     * sig.getElement(2, 0)); aux.setElement(1, 0, sig.getElement(1, 0));
     * aux.setElement(1, 1, sig.getElement(1, 1)); aux.setElement(1, 2,
     * sig.getElement(1, 2)); aux.setElement(2, 0, sig.getElement(2, 0));
     * aux.setElement(2, 1, sig.getElement(2, 1)); aux.setElement(2, 2,
     * sig.getElement(2, 2));
     * 
     * IEigenvalueDecomposition ievd = new IEigenvalueDecomposition(aux);
     * IMatrix values = ievd.getD();
     * 
     * stressEigenvalues = new Tensor(2); stressEigenvalues.setTensor(values);
     * double s1 = (2.0 * stressEigenvalues.getElement(0,0) -
     * stressEigenvalues.getElement(1,1) - stressEigenvalues.getElement(2,2)) /
     * 3.0;
     * 
     * double q = ((IVector)
     * cv.get(SLFEPCMRankine.INTERNAL_VARIABLES)).getElement(0); double p =
     * stressEigenvalues.getElement(0, 0) + stressEigenvalues.getElement(1, 1) +
     * stressEigenvalues.getElement(2, 2); double sy =
     * mat.getMaterialValues(VonMises.YIELDING); double phi = 3.0 * s1 + p + 3.0
     * * (q - sy); return phi;
     */

    double q = ((IVector) cv.get(SLFEPCMRankine.INTERNAL_VARIABLES)).getElement(0);
    double sy = mat.getMaterialValues(VonMises.YIELDING);
    double phi = 2.0 * Math.sqrt(3.0 * this.getJ2(cv)) * Math.cos(this.gettheta(am, mat, cv)) + this.getI1(cv)
        + 3.0 * (q - sy);
    return phi;
  }

  /**
   * @param am am
   * @param mat mat
   * @param alpha alpha
   * @param cv cv
   * @return the vector of internal variables.
   */
  public IVector getInternalVariables(AnalysisModel am, Material mat, IVector alpha, HashMap<Object, Object> cv) {
    IVector q = new IVector(1);
    double a = alpha.getElement(0);
    double h = ((Hardenable) mat).getInelasticModulus(a);
    double kappa = -a * h;
    q.setElement(0, kappa);
    return q;
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.materialMedia.constitutivemodel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysismodel.AnalysisModel,
   *      br.ufmg.dees.insane.materialMedia.material.Material,
   *      java.util.HashMap, java.util.HashMap)
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return vector
   */
  public IVector getResidualPlasticFlow(AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    double dGamma = (Double) cv.get(SLFEPCMRankine.PLASTIC_MULTIPLIER);
    IVector fYG = this.getYieldGrad(am, mat, cv, previous);
    fYG.scale(dGamma);

    IVector pPS = am
        .getActiveInternalVariablesVector(((Tensor) previous.get(SLFEPCMRankine.PLASTIC_STRAIN)).getTensor());
    IVector cPS = am.getActiveInternalVariablesVector(((Tensor) cv.get(SLFEPCMRankine.PLASTIC_STRAIN)).getTensor());
    cPS = cPS.scale2(-1.0);

    IVector pAlpha = (IVector) previous.get(SLFEPCMRankine.ALPHA);
    IVector cAlpha = (IVector) cv.get(SLFEPCMRankine.ALPHA);
    cAlpha = cAlpha.scale2(-1.0);

    int size = am.getNumberOfInternalVariables() + this.getNumHardeningInternalVariables();

    IVector vPPS = new IVector(size);
    for (int i = 0; i < am.getNumberOfInternalVariables(); i++) {
      vPPS.setElement(i, pPS.getElement(i));
    }
    for (int i = am.getNumberOfInternalVariables(); i < size; i++) {
      vPPS.setElement(i, pAlpha.getElement(i - am.getNumberOfInternalVariables()));
    }

    IVector vCPS = new IVector(size);
    for (int i = 0; i < am.getNumberOfInternalVariables(); i++) {
      vCPS.setElement(i, cPS.getElement(i));
    }
    for (int i = am.getNumberOfInternalVariables(); i < size; i++) {
      vCPS.setElement(i, cAlpha.getElement(i - am.getNumberOfInternalVariables()));
    }

    IVector r = new IVector(fYG.getSize());
    IVector aux1 = vCPS.add2(vPPS);
    r = aux1.add2(fYG);

    return r;
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.materialMedia.constitutivemodel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysismodel.AnalysisModel,
   *      br.ufmg.dees.insane.materialMedia.material.Material,
   *      java.util.HashMap, java.util.HashMap)
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return vector
   */
  public IVector getYieldGrad(AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    IVector dfds = this.getYieldGradStress(am, mat, cv, previous);
    IVector dfdq = this.getYieldGradInternalVar(am, mat, cv, previous);
    int size = dfds.getSize() + dfdq.getSize();
    IVector fYG = new IVector(size);
    for (int i = 0; i < am.getNumberOfDualInternalVariables(); i++) {
      fYG.setElement(i, dfds.getElement(i));
    }
    for (int i = dfds.getSize(); i < fYG.getSize(); i++) {
      fYG.setElement(i, dfdq.getElement(i - dfds.getSize()));
    }
    return fYG;
  }
  // *//

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.materialMedia.constitutivemodel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysismodel.AnalysisModel,
   *      br.ufmg.dees.insane.materialMedia.material.Material,
   *      java.util.HashMap, java.util.HashMap)
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return vector
   */
  public IVector getYieldGradStress(AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    Tensor t = this.getInelasticGrad(am, mat, cv);
    IVector r = am.getActiveInternalVariablesVector(t.getTensor());
    return r;
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.materialMedia.constitutivemodel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysismodel.AnalysisModel,
   *      br.ufmg.dees.insane.materialMedia.material.Material,
   *      java.util.HashMap, java.util.HashMap)
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return vector
   */
  public IVector getYieldGradInternalVar(AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    IVector fYGIV = new IVector(1);
    fYGIV.setElement(0, 3.0);
    return fYGIV;
  }

  protected Tensor getD2J3DS2(AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {

    Tensor sig = (Tensor) cv.get(SLFEPCMRankine.STRESS_TENSOR);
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
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.materialMedia.constitutivemodel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysismodel.AnalysisModel,
   *      br.ufmg.dees.insane.materialMedia.material.Material,
   *      java.util.HashMap, java.util.HashMap)
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return vector
   */
  protected IMatrix getD2FDS2(AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    double j2 = this.getJ2(cv);
    double j3 = this.getJ3(cv);

    double cos = Math.cos(this.gettheta(am, mat, cv));
    double a1 = 4.0 * Math.pow(cos, 2.0) - 1.0;

    double aux1 = -(3.0 * Math.sqrt(3.0) * j3 / (4.0 * Math.pow(j2, 3.0) * a1) + cos / (2.0 * Math.pow(j2, 1.5)));
    double aux2 = 27.0 * Math.pow(j3, 2.0) * cos / (Math.pow(j2, 4.5) * Math.pow(a1, 3.0));
    double aux3 = aux1 + aux2;
    Tensor df1 = (this.getdJ2ds(am, mat, cv).ijVECkl(this.getdJ2ds(am, mat, cv))).scale2(aux3);

    double aux4 = (cos / Math.sqrt(j2) - 3.0 * Math.sqrt(3.0) * j3 / (2.0 * Math.pow(j2, 2.0) * a1));
    Tensor d = new Tensor(2);
    d.getTensor().setIdentity();
    Tensor i = new Tensor(4);
    i.setTensor((d.ikVECjl(d)).getTensor());
    Tensor a2 = d.ijVECkl(d);
    Tensor df2 = i.sub3(a2.scale2(1.0 / 3.0)).scale2(aux4);

    double aux5 = Math.sqrt(3.0) / (j2 * a1);
    Tensor df3 = this.getD2J3DS2(am, mat, cv, previous).scale2(aux5);

    double aux6 = 4.0 * Math.sqrt(3.0) / (Math.pow(j2, 2.0) * a1)
        - (18.0 * cos * j3 / (Math.pow(j2, 3.5) * Math.pow(a1, 3.0)));
    Tensor df4 = this.getdJ2ds(am, mat, cv).ijVECkl(this.getdJ3ds(am, mat, cv)).scale2(aux6);

    double aux7 = Math.sqrt(3.0) / (2.0 * a1 * Math.pow(j2, 2.0));
    double aux8 = (4.0 * Math.sqrt(3.0) * j3 * cos / Math.pow(a1 * Math.sqrt(j2), 3.0) - 1 / a1)
        * (3.0 * Math.sqrt(3.0) / (2.0 * Math.pow(j2, 2.0)));
    double aux9 = aux7 + aux8;
    Tensor df5 = this.getdJ3ds(am, mat, cv).ijVECkl(this.getdJ2ds(am, mat, cv)).scale2(aux9);

    double aux10 = -12.0 * cos / (Math.pow(a1, 3.0) * Math.pow(j2, 2.5));
    Tensor df6 = this.getdJ3ds(am, mat, cv).ijVECkl(this.getdJ3ds(am, mat, cv)).scale2(aux10);

    Tensor D2FDS2 = df1.add2(df2.add2(df3.add2(df4.add2(df5.add2(df6)))));

    return am.reduceToMatrix(D2FDS2);
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.materialMedia.constitutivemodel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysismodel.AnalysisModel,
   *      br.ufmg.dees.insane.materialMedia.material.Material,
   *      java.util.HashMap, java.util.HashMap)
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return matrix
   */
  protected IMatrix getD2FDQ2(AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    Tensor d2fdq2 = new Tensor(4);
    return am.reduceToMatrix(d2fdq2);
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.materialMedia.constitutivemodel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysismodel.AnalysisModel,
   *      br.ufmg.dees.insane.materialMedia.material.Material,
   *      java.util.HashMap, java.util.HashMap)
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return matrix
   */
  protected IMatrix getD2FDSDQ(AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    Tensor d2fdsdq = new Tensor(4);
    return am.reduceToMatrix(d2fdsdq);
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.materialMedia.constitutivemodel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysismodel.AnalysisModel,
   *      br.ufmg.dees.insane.materialMedia.material.Material,
   *      java.util.HashMap, java.util.HashMap)
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return matrix
   */
  protected IMatrix getD2FDQDS(AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    Tensor d2fdqds = new Tensor(4);
    return am.reduceToMatrix(d2fdqds);
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.materialMedia.constitutivemodel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysismodel.AnalysisModel,
   *      br.ufmg.dees.insane.materialMedia.material.Material,
   *      java.util.HashMap, java.util.HashMap)
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return matrix
   */
  public IMatrix getModuliTangentConsistent(AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    IMatrix d = new IMatrix(this.getNumHardeningInternalVariables(), this.getNumHardeningInternalVariables());
    if (this.getNumHardeningInternalVariables() != 0) {
      double alpha = ((IVector) cv.get(SLFEPCMRankine.ALPHA)).getElement(0);
      double h = ((Hardenable) mat).getInelasticModulus(alpha);
      d.setElement(0, 0, h);
    }
    return d;
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.materialMedia.constitutivemodel.filter.ElastoPlasticConstitutiveModelFilter#getHeissianMatrix(br.ufmg.dees.insane.util.linearalgebra.IMatrix,
   *      br.ufmg.dees.insane.analysismodel.AnalysisModel,
   *      br.ufmg.dees.insane.materialMedia.material.Material,
   *      java.util.HashMap, java.util.HashMap)
   * @param d matrix
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return matrix
   */
  public IMatrix getHeissianMatrix(IMatrix d, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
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

    double dGamma = (Double) cv.get(SLFEPCMRankine.PLASTIC_MULTIPLIER);
    // d2fds2(ijkl) = ((3/2) / [(3/2) ^ 0.5] * norm[s[n+1]]) * aux2
    // where, aux 2 = I(ijkl) - (1/3) * 1(ij) VEC 1(kl) +
    // -[(s[n+1]ij VEC s[n+1]kl) / (norm[s[n+1]] ^ 2)]
    IMatrix d2fds2 = this.getD2FDS2(am, mat, cv, previous);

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
    IMatrix d2fdq2 = this.getD2FDQ2(am, mat, cv, previous);
    for (int i = compliance.getNumRow(); i < heissian.getNumRow(); i++) {
      for (int j = compliance.getNumCol(); j < heissian.getNumCol(); j++) {
        double value = aux.getElement(i - compliance.getNumRow(), j - compliance.getNumCol())
            + dGamma * d2fdq2.getElement(i - compliance.getNumRow(), j - compliance.getNumCol());
        heissian.setElement(i, j, value);
      }
    }

    return heissian;
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.materialMedia.constitutivemodel.filter.ElastoPlasticConstitutiveModelFilter#getHeissianMatrix(br.ufmg.dees.insane.util.linearalgebra.IMatrix,
   *      br.ufmg.dees.insane.analysismodel.AnalysisModel,
   *      br.ufmg.dees.insane.materialMedia.material.Material,
   *      java.util.HashMap, java.util.HashMap)
   * @param d matrix
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return matrix
   */
  public IMatrix getOperator(IMatrix d, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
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
   * {@inheritDoc}
   * 
   * @throws Exception
   */
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) throws Exception {

  }

  /**
   * The method computes the unload law.
   * 
   * @param e strain eigenvalues.
   * @param am analysis model.
   * @param mat material.
   * @param cv constitutive variables.
   * @param previous constitutive variables.
   */
  protected void unLoadLaw(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {

  }

  /** {@inheritDoc} */
  public int getNumberOfPreviousVariables() {
    return 6;
  }

  /** {@inheritDoc} */
  public int getNumberOfVariables() {
    return 6;
  }

  /**
   * @return Return the number of hardening internal variables.
   */
  public int getNumHardeningInternalVariables() {
    return numHardeningInternalVar;
  }

  /**
   * Returns the constitutive variables labels.
   * 
   * @return Returns the constitutive variables labels.
   */
  public String[] getConstitutiveVariablesLabels() {
    String[] labels = new String[3];
    labels[0] = "Alpha";
    labels[1] = "q";
    labels[2] = "Plastic_Multiplier";
    return labels;
  }

  /** {@inheritDoc} */
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    IVector aux = new IVector(getNumHardeningInternalVariables());
    previous.put(SLFEPCMRankine.TOTAL_STRAIN_VECTOR, new IVector(am.getNumberOfInternalVariables()));
    previous.put(SLFEPCMRankine.STRESS_TENSOR, new Tensor(2));
    previous.put(SLFEPCMRankine.PLASTIC_STRAIN, new Tensor(2));
    previous.put(SLFEPCMRankine.INTERNAL_VARIABLES, aux);
    previous.put(SLFEPCMRankine.ALPHA, aux);
    previous.put(SLFEPCMRankine.PLASTIC_MULTIPLIER, 0.0);
    previous.put(SLFEPCMRankine.LOADING_FUNCTION, new Double(0.0));
    double k0 = ((VonMises) mat).getMaterialValues(VonMises.YIELDING);
    previous.put(SLFEPCMRankine.KAPPA, k0);

    cv.put(SLFEPCMRankine.TOTAL_STRAIN_VECTOR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(SLFEPCMRankine.STRESS_TENSOR, new Tensor(2));
    cv.put(SLFEPCMRankine.PLASTIC_STRAIN, new Tensor(2));
    cv.put(SLFEPCMRankine.INTERNAL_VARIABLES, aux);
    cv.put(SLFEPCMRankine.ALPHA, aux);
    cv.put(SLFEPCMRankine.PLASTIC_MULTIPLIER, 0.0);
    cv.put(SLFEPCMRankine.LOADING_FUNCTION, new Double(0.0));
    cv.put(SLFEPCMRankine.KAPPA, k0);

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  /** {@inheritDoc} */
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SLFEPCMRankine.LOADING_FUNCTION, cv.get(SLFEPCMRankine.LOADING_FUNCTION));
    previous.put(SLFEPCMRankine.KAPPA, cv.get(SLFEPCMRankine.KAPPA));
    previous.put(SLFEPCMRankine.PLASTIC_MULTIPLIER, cv.get(SLFEPCMRankine.PLASTIC_MULTIPLIER));
    previous.put(SLFEPCMRankine.ALPHA, cv.get(SLFEPCMRankine.ALPHA));
    previous.put(SLFEPCMRankine.INTERNAL_VARIABLES, cv.get(SLFEPCMRankine.INTERNAL_VARIABLES));
    previous.put(SLFEPCMRankine.PLASTIC_STRAIN, new Tensor((Tensor) cv.get(SLFEPCMRankine.PLASTIC_STRAIN)));
    previous.put(SLFEPCMRankine.STRESS_TENSOR, new Tensor((Tensor) cv.get(SLFEPCMRankine.STRESS_TENSOR)));
    previous.put(SLFEPCMRankine.TOTAL_STRAIN_VECTOR, new IVector((IVector) cv.get(SLFEPCMRankine.TOTAL_STRAIN_VECTOR)));

  }

}
