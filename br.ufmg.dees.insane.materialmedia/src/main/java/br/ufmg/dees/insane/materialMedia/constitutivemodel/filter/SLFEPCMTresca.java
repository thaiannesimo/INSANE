/*
 /*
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

package br.ufmg.dees.insane.materialMedia.constitutivemodel.filter;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.VonMises;
import br.ufmg.dees.insane.materialMedia.material.inelasticlaw.Hardenable;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a ElastoPlastic VonMises constitutive model.
 * 
 * @author Danilo Bento Oliveira
 * @since 31/08/2015
 */

public class SLFEPCMTresca extends ElastoPlasticConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;
  private final double tol1 = -29.9;
  private final double tol2 = 29.9;
  public static final String TOTAL_STRAIN_VECTOR = "TOTAL_STRAIN_VECTOR";
  private int numHardeningInternalVar = 1;

  /** Constructs this Constitutive Model. */
  public SLFEPCMTresca() {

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
    Tensor nb = this.getElasticTensor(am, mat, cv).ijklDOTkl(n); // nb = =
                                                                 // strain based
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

    Tensor sig = new Tensor((Tensor) cv.get(SLFEPCMTresca.STRESS_TENSOR));
    double trSig = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
    if (trSig != 0) {
      Tensor dJ2ds = this.getdJ2ds(am, mat, cv);
      double dfdj2 = this.getdfdJ2(am, mat, cv);
      Tensor dJ3ds = this.getdJ3ds(am, mat, cv);
      double dfdj3 = this.getdfdJ3(am, mat, cv);
      Tensor aux1 = dJ2ds.scale2(dfdj2);
      Tensor aux2 = dJ3ds.scale2(dfdj3);
      Tensor dfds = aux1.add2(aux2);
      return dfds;
    }
    return sig;
  }

  /**
   * @param cv cv.
   * @return j2.
   */
  protected double getJ2(HashMap<Object, Object> cv) {
    Tensor sig = (Tensor) cv.get(SLFEPCMTresca.STRESS_TENSOR);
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

    double t = this.gettheta(am, mat, cv) * 180 / Math.PI;
    double j2 = this.getJ2(cv);
    double j3 = this.getJ3(cv);
    double cos = Math.cos(this.gettheta(am, mat, cv));
    double aux1 = 4.0 * Math.pow(cos, 2.0) - 1.0;

    if (t < tol1 || t > tol2) {
      double dfdj2 = Math.sqrt(3.0 / j2) / 2.0;
      return dfdj2;
    } else {
      double dfdj2 = cos / Math.sqrt(j2) - (3.0 * Math.sqrt(3.0) * j3) / (2.0 * Math.pow(j2, 2.0) * aux1);
      return dfdj2;
    }
  }

  /**
   * @param am am
   * @param mat mat
   * @param cv cv
   * @return tensor
   */
  protected Tensor getdJ2ds(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {

    Tensor sig = (Tensor) cv.get(SLFEPCMTresca.STRESS_TENSOR);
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

    Tensor sig = (Tensor) cv.get(SLFEPCMTresca.STRESS_TENSOR);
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

    Tensor sig = (Tensor) cv.get(SLFEPCMTresca.STRESS_TENSOR);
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

    double t = this.gettheta(am, mat, cv) * 180 / Math.PI;

    if (t < tol1 || t > tol2) {
      double dfdj3 = 0.0;
      return dfdj3;
    } else {
      double j2 = this.getJ2(cv);
      double aux1 = 4.0 * Math.pow(Math.cos(this.gettheta(am, mat, cv)), 2.0) - 1.0;
      double dfdj3 = Math.sqrt(3.0) / (j2 * aux1);
      return dfdj3;
    }
  }

  /**
   * @param cv cv.
   * @return Theta.
   */
  protected double gettheta(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor sig = (Tensor) cv.get(SLFEPCMTresca.STRESS_TENSOR);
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

  /** {@inheritDoc} */
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    // strain based
    Tensor m = this.getInelasticGrad(am, mat, cv);
    Tensor n = this.getInelasticGrad(am, mat, cv);
    Tensor elasticTensor = this.getElasticTensor(am, mat, cv);

    Tensor dH = n.ijDOTij(elasticTensor.ijklDOTkl(m));

    Tensor h = new Tensor(0);
    double alpha = ((IVector) cv.get(SLFEPCMTresca.ALPHA)).getElement(0);
    double hsModulus = ((Hardenable) mat).getInelasticModulus(alpha);
    h.setElement(0, 0, hsModulus);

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
    double j2 = this.getJ2(cv);
    double q = ((IVector) cv.get(SLFEPCMTresca.INTERNAL_VARIABLES)).getElement(0);
    double sy = mat.getMaterialValues(VonMises.YIELDING);
    double t = this.gettheta(am, mat, cv) * 180 / Math.PI;
    if (t < tol1 || t > tol2) {
      double phi = Math.sqrt(3.0 * j2) - (q + sy);
      return phi;
    } else {
      double phi = 2.0 * Math.sqrt(j2) * Math.cos(this.gettheta(am, mat, cv)) - (q + sy);
      return phi;
    }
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
    double kappa = a * h;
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
    double dGamma = (Double) cv.get(SLFEPCMTresca.PLASTIC_MULTIPLIER);
    IVector fYG = this.getYieldGrad(am, mat, cv, previous);
    fYG.scale(dGamma);

    IVector pPS = am
        .getActiveInternalVariablesVector(((Tensor) previous.get(SLFEPCMTresca.PLASTIC_STRAIN)).getTensor());
    IVector cPS = am.getActiveInternalVariablesVector(((Tensor) cv.get(SLFEPCMTresca.PLASTIC_STRAIN)).getTensor());
    cPS = cPS.scale2(-1.0);

    IVector pAlpha = (IVector) previous.get(SLFEPCMTresca.ALPHA);
    IVector cAlpha = (IVector) cv.get(SLFEPCMTresca.ALPHA);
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
    fYGIV.setElement(0, 1.0);
    return fYGIV;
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

    double t = this.gettheta(am, mat, cv) * 180 / Math.PI;
    Tensor d = new Tensor(2);
    d.getTensor().setIdentity();
    Tensor i = new Tensor(4);
    i.setTensor((d.ikVECjl(d)).getTensor());
    Tensor aux = d.ijVECkl(d);
    Tensor ii = i.sub3(aux.scale2(1.0 / 3.0));

    if (t < tol1 || t > tol2) {

      double qvm = Math.sqrt(3.0 * this.getJ2(cv));
      Tensor m = this.getInelasticGrad(am, mat, cv);
      double normM = Math.sqrt(m.ijDOTij(m).getElement(0, 0));
      Tensor a = m.scale2(1.0 / normM);
      Tensor aux2 = i.sub3(a.ijVECkl(a));
      Tensor d2fds2 = new Tensor(4);
      d2fds2 = aux2.scale2(3.0 / (qvm * 2.0));

      return am.reduceToMatrix(d2fds2);
    } else {

      double j2 = this.getJ2(cv);
      double j3 = this.getJ3(cv);

      double cos = Math.cos(this.gettheta(am, mat, cv));
      double a1 = 4.0 * Math.pow(cos, 2.0) - 1.0;

      double aux1 = -(3.0 * Math.sqrt(3.0) * j3 / (4.0 * Math.pow(j2, 3.0) * a1) + cos / (2.0 * Math.pow(j2, 1.5)));
      double aux2 = 27.0 * Math.pow(j3, 2.0) * cos / (Math.pow(j2, 4.5) * Math.pow(a1, 3.0));
      double aux3 = aux1 + aux2;
      Tensor df1 = (this.getdJ2ds(am, mat, cv).ijVECkl(this.getdJ2ds(am, mat, cv))).scale2(aux3);

      double aux4 = (cos / Math.sqrt(j2) - 3.0 * Math.sqrt(3.0) * j3 / (2.0 * Math.pow(j2, 2.0) * a1));
      Tensor df2 = ii.scale2(aux4);

      double aux5 = Math.sqrt(3.0) / (j2 * a1);
      Tensor D2J3DS2 = (this.getdJ2ds(am, mat, cv).ijVECkl(d)).scale2(4.0 / 3.0);
      Tensor df3 = D2J3DS2.scale2(aux5);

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
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.flter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysismodel.AnalysisModel,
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
      double alpha = ((IVector) cv.get(SLFEPCMTresca.ALPHA)).getElement(0);
      double h = ((Hardenable) mat).getInelasticModulus(alpha);
      d.setElement(0, 0, h);
    }
    return d;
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
   * @return Matrix
   */

  public IMatrix getp(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    double t = this.gettheta(am, mat, cv) * 180 / Math.PI;
    Tensor d = new Tensor(2);
    d.getTensor().setIdentity();
    Tensor i = new Tensor(4);
    i.setTensor((d.ikVECjl(d)).getTensor());
    Tensor aux = d.ijVECkl(d);
    Tensor ii = i.sub3(aux.scale2(1.0 / 3.0));
    if (t < tol1 || t > tol2) {
      double qvm = Math.sqrt(this.getJ2(cv));
      Tensor m = this.getInelasticGrad(am, mat, cv);
      double normM = Math.sqrt(m.ijDOTij(m).getElement(0, 0));
      Tensor a = m.scale2(1.0 / normM);
      Tensor aux1 = i.sub3(aux.scale2(1.0 / 3.0));
      Tensor aux2 = aux1.sub3(a.ijVECkl(a));
      Tensor d2fds2 = new Tensor(4);
      double dGamma = (Double) cv.get(SLFEPCMVonMises.PLASTIC_MULTIPLIER);
      d2fds2 = aux2.scale2((dGamma) / (qvm));
      Tensor compliance = am.getComplianceTensor(mat.getPs());
      Tensor p = compliance.add2(d2fds2);
      return am.reduceToMatrix(p);
    } else {
      double j2 = this.getJ2(cv);
      double j3 = this.getJ3(cv);

      double cos = Math.cos(this.gettheta(am, mat, cv));
      double a1 = 4.0 * Math.pow(cos, 2.0) - 1.0;

      double aux1 = -(3.0 * Math.sqrt(3.0) * j3 / (4.0 * Math.pow(j2, 3.0) * a1) + cos / (2.0 * Math.pow(j2, 1.5)));
      double aux2 = 27.0 * Math.pow(j3, 2.0) * cos / (Math.pow(j2, 4.5) * Math.pow(a1, 3.0));
      double aux3 = aux1 + aux2;
      Tensor df1 = (this.getdJ2ds(am, mat, cv).ijVECkl(this.getdJ2ds(am, mat, cv))).scale2(aux3);

      double aux4 = (cos / Math.sqrt(j2) - 3.0 * Math.sqrt(3.0) * j3 / (2.0 * Math.pow(j2, 2.0) * a1));
      Tensor df2 = ii.scale2(aux4);

      double aux5 = Math.sqrt(3.0) / (j2 * a1);
      Tensor D2J3DS2 = (this.getdJ2ds(am, mat, cv).ijVECkl(d)).scale2(4.0 / 3.0);
      Tensor df3 = D2J3DS2.scale2(aux5);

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
      Tensor compliance = am.getComplianceTensor(mat.getPs());
      Tensor p = compliance.add2(D2FDS2);
      return am.reduceToMatrix(p);
    }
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
  public IMatrix getHeissianMatrix(IMatrix d, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    // compliance is the matrix that applied to the stress vector, returns
    // the strain vector
    // for plane stress:
    //
    // | Exx | | (1/E) -(Nu/E) 0 | |Sxx|
    // | Eyy | = |-(Nu/E) (1/E) 0 |*|Syy|
    // |Gamxy = 2Exy| | 0 0 (1/G)| |Sxy|
    //
    IMatrix compliance = am.getCompliance(mat.getPs());
    // size = 4, for 2D problems and, size = 7, for 3D problems
    int size = compliance.getNumCol() + d.getNumCol();

    double dGamma = (Double) cv.get(SLFEPCMTresca.PLASTIC_MULTIPLIER);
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
   * @see br.ufmg.dees.insane.materialMedia.constitutivemodel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysismodel.AnalysisModel,
   *      br.ufmg.dees.insane.materialMedia.material.Material,
   *      java.util.HashMap, java.util.HashMap)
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
    previous.put(SLFEPCMTresca.TOTAL_STRAIN_VECTOR, new IVector(am.getNumberOfInternalVariables()));
    previous.put(SLFEPCMTresca.STRESS_TENSOR, new Tensor(2));
    previous.put(SLFEPCMTresca.PLASTIC_STRAIN, new Tensor(2));
    previous.put(SLFEPCMTresca.INTERNAL_VARIABLES, aux);
    previous.put(SLFEPCMTresca.ALPHA, aux);
    previous.put(SLFEPCMTresca.PLASTIC_MULTIPLIER, 0.0);
    previous.put(SLFEPCMTresca.LOADING_FUNCTION, new Double(0.0));
    double k0 = ((VonMises) mat).getMaterialValues(VonMises.YIELDING);
    previous.put(SLFEPCMTresca.KAPPA, k0);

    cv.put(SLFEPCMTresca.TOTAL_STRAIN_VECTOR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(SLFEPCMTresca.STRESS_TENSOR, new Tensor(2));
    cv.put(SLFEPCMTresca.PLASTIC_STRAIN, new Tensor(2));
    cv.put(SLFEPCMTresca.INTERNAL_VARIABLES, aux);
    cv.put(SLFEPCMTresca.ALPHA, aux);
    cv.put(SLFEPCMTresca.PLASTIC_MULTIPLIER, 0.0);
    cv.put(SLFEPCMTresca.LOADING_FUNCTION, new Double(0.0));
    cv.put(SLFEPCMTresca.KAPPA, k0);

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  /** {@inheritDoc} */
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SLFEPCMTresca.LOADING_FUNCTION, cv.get(SLFEPCMTresca.LOADING_FUNCTION));
    previous.put(SLFEPCMTresca.KAPPA, cv.get(SLFEPCMTresca.KAPPA));
    previous.put(SLFEPCMTresca.PLASTIC_MULTIPLIER, cv.get(SLFEPCMTresca.PLASTIC_MULTIPLIER));
    previous.put(SLFEPCMTresca.ALPHA, cv.get(SLFEPCMTresca.ALPHA));
    previous.put(SLFEPCMTresca.INTERNAL_VARIABLES, cv.get(SLFEPCMTresca.INTERNAL_VARIABLES));
    previous.put(SLFEPCMTresca.PLASTIC_STRAIN, new Tensor((Tensor) cv.get(SLFEPCMTresca.PLASTIC_STRAIN)));
    previous.put(SLFEPCMTresca.STRESS_TENSOR, new Tensor((Tensor) cv.get(SLFEPCMTresca.STRESS_TENSOR)));
    previous.put(SLFEPCMTresca.TOTAL_STRAIN_VECTOR, new IVector((IVector) cv.get(SLFEPCMTresca.TOTAL_STRAIN_VECTOR)));

  }

}
