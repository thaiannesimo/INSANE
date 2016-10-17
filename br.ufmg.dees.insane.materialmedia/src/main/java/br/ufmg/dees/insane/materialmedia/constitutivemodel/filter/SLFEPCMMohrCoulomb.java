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

package br.ufmg.dees.insane.materialmedia.constitutivemodel.filter;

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
 * 
 * @author Danilo Bento Oliveira
 * @since 08/09/2015
 */

public class SLFEPCMMohrCoulomb extends SLFEPCMDruckerPrager implements Serializable {

  private static final long serialVersionUID = 1L;
  private final double tol1 = -29.9;
  private final double tol2 = 29.9;
  public static final String TOTAL_STRAIN_VECTOR = "TOTAL_STRAIN_VECTOR";
  public static final String APEX = "APEX";
  private int numHardeningInternalVar = 1;

  /** Constructs this Constitutive Model. */
  public SLFEPCMMohrCoulomb() {

  }

  /** {@inheritDoc} */
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    return super.getInelasticPotential(am, mat, cv);
  }

  /** {@inheritDoc} */
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    return super.getLoadingFunctionPotential(am, mat, cv);

  }

  /** {@inheritDoc} */
  public Tensor getLoadingFunctionPotentialGrad(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor sig = new Tensor((Tensor) cv.get(SLFEPCMMohrCoulomb.STRESS_TENSOR));
    double trSig = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
    if (trSig != 0) {
      double t = this.gettheta(am, mat, cv) * 180 / Math.PI;
      if (t < tol1 || t > tol2) {
        return super.getInelasticGrad(am, mat, cv);
      } else {
        Tensor dI1ds = this.getdI1ds(am, mat, cv);
        double dfdI1 = this.getdfdI1(am, mat, cv);
        Tensor dJ2ds = this.getdJ2ds(am, mat, cv);
        double dfdj2 = this.getdfdJ2(am, mat, cv);
        Tensor dthetads = this.getdthetads(am, mat, cv);
        double dfdtheta = this.getdfdtheta(am, mat, cv);
        Tensor aux1 = dI1ds.scale2(dfdI1);
        Tensor aux2 = dJ2ds.scale2(dfdj2);
        Tensor aux3 = dthetads.scale2(dfdtheta);
        Tensor dfds = aux1.add2(aux2.add2(aux3));
        return dfds;
      }
    }
    return sig;
  }

  public Tensor getInelasticGrad(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor sig = new Tensor((Tensor) cv.get(SLFEPCMMohrCoulomb.STRESS_TENSOR));
    double trSig = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
    if (trSig != 0) {
      double t = this.gettheta(am, mat, cv) * 180 / Math.PI;
      if (t < tol1 || t > tol2) {
        return super.getInelasticGrad(am, mat, cv);
      } else {
        Tensor dI1ds = this.getdI1ds(am, mat, cv);
        double dfdI1 = Math.sin(mat.getMaterialValues(DruckerPrager.DILATANCY_ANGLE)) / 3.0;
        Tensor dJ2ds = this.getdJ2ds(am, mat, cv);
        double j2 = this.getJ2(cv);
        double cos = Math.cos(this.gettheta(am, mat, cv));
        double sin = Math.sin(this.gettheta(am, mat, cv));
        double sinp = Math.sin(mat.getMaterialValues(DruckerPrager.DILATANCY_ANGLE));
        double dfdj2 = (cos - sin * sinp / Math.sqrt(3.0)) / (2.0 * Math.sqrt(j2));
        Tensor dthetads = this.getdthetads(am, mat, cv);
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

  /** {@inheritDoc} */

  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    // strain based
    return super.getHardeningSofteningPotential(am, mat, cv);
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
   * @param cv cv.
   * @return dfdi1.
   */
  private double getdfdI1(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    double dfdI1 = Math.sin(mat.getMaterialValues(DruckerPrager.FRICTIONAL_ANGLE)) / 3.0;
    return dfdI1;
  }

  /**
   * @param am am
   * @param mat mat
   * @param cv cv
   * @return tensor
   */
  protected Tensor getdI1ds(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor sig = (Tensor) cv.get(SLFEPCMMohrCoulomb.STRESS_TENSOR);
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
    Tensor sig = new Tensor((Tensor) cv.get(SLFEPCMMohrCoulomb.STRESS_TENSOR));
    double tr = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
    Tensor aux = new Tensor(2);
    aux.setElement(0, 0, -(1.0 / 3.0) * tr);
    aux.setElement(1, 1, -(1.0 / 3.0) * tr);
    aux.setElement(2, 2, -(1.0 / 3.0) * tr);
    Tensor s = sig.add2(aux);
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
    double cos = Math.cos(this.gettheta(am, mat, cv));
    double sin = Math.sin(this.gettheta(am, mat, cv));
    double sinp = Math.sin(mat.getMaterialValues(DruckerPrager.FRICTIONAL_ANGLE));
    double dfdj2 = (cos - sin * sinp / Math.sqrt(3.0)) / (2.0 * Math.sqrt(j2));
    return dfdj2;
  }

  /**
   * @param am am
   * @param mat mat
   * @param cv cv
   * @return tensor
   */
  protected Tensor getdJ2ds(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor sig = (Tensor) cv.get(SLFEPCMMohrCoulomb.STRESS_TENSOR);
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
    Tensor sig = (Tensor) cv.get(SLFEPCMMohrCoulomb.STRESS_TENSOR);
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
    Tensor sig = (Tensor) cv.get(SLFEPCMMohrCoulomb.STRESS_TENSOR);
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
   * @return Theta.
   */
  protected double gettheta(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor sig = (Tensor) cv.get(SLFEPCMMohrCoulomb.STRESS_TENSOR);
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
   * @param cv cv.
   * @return dfdtheta.
   */
  protected double getdfdtheta(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    double j2 = this.getJ2(cv);
    double cos = Math.cos(this.gettheta(am, mat, cv));
    double sin = Math.sin(this.gettheta(am, mat, cv));
    double sinp = Math.sin(mat.getMaterialValues(DruckerPrager.FRICTIONAL_ANGLE));
    double dfdtheta = -Math.sqrt(j2) * (sin + cos * sinp / Math.sqrt(3.0));
    return dfdtheta;
  }

  /**
   * @param am am
   * @param mat mat
   * @param cv cv
   * @return dthetads
   */
  protected Tensor getdthetads(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor sig = (Tensor) cv.get(SLFEPCMMohrCoulomb.STRESS_TENSOR);
    double trSig = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
    if (trSig != 0) {

      double j2 = this.getJ2(cv);
      double j3 = this.getJ3(cv);
      Tensor dj2ds = this.getdJ2ds(am, mat, cv);
      Tensor dj3ds = this.getdJ3ds(am, mat, cv);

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
    double t = this.gettheta(am, mat, cv) * 180 / Math.PI;
    if (t < tol1 || t > tol2) {
      return super.getLoadingFunction(am, mat, cv, previous);
    } else {
      double j2 = this.getJ2(cv);
      double q = ((IVector) cv.get(SLFEPCMMohrCoulomb.INTERNAL_VARIABLES)).getElement(0);
      double sy = mat.getMaterialValues(DruckerPrager.YIELDING);
      double cos = Math.cos(this.gettheta(am, mat, cv));
      double sin = Math.sin(this.gettheta(am, mat, cv));
      double sinp = Math.sin(mat.getMaterialValues(DruckerPrager.FRICTIONAL_ANGLE));
      double cosp = Math.cos(mat.getMaterialValues(DruckerPrager.FRICTIONAL_ANGLE));
      double p = this.getI1(cv) / 3.0;
      double phi = Math.sqrt(j2) * (cos - sin * sinp / Math.sqrt(3.0)) + p * sinp + (q - sy) * cosp;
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
    double t = this.gettheta(am, mat, cv) * 180 / Math.PI;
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
    return super.getResidualPlasticFlow(am, mat, cv, previous);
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
    return super.getYieldGrad(am, mat, cv, previous);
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
  public IVector getYieldGradStress(AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    return super.getYieldGradStress(am, mat, cv, previous);
  }

  /**
   * (non-Javadoc). Para fluxo pl�stico n�o-associativo: Derivada do fun��o
   * potencial pelas vari�veis internas.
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
    double t = this.gettheta(am, mat, cv) * 180 / Math.PI;
    if (t < tol1 || t > tol2) {
      return super.getYieldGradInternalVar(am, mat, cv, previous);
    } else {
      IVector fYGIV = new IVector(1);
      fYGIV.setElement(0, Math.cos(mat.getMaterialValues(DruckerPrager.FRICTIONAL_ANGLE)));
      return fYGIV;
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
   * @return vector
   */
  protected IVector getDN(AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    IVector yieldGrad = this.getYieldGradStress(am, mat, cv, previous);

    int size = yieldGrad.getSize();
    Tensor s = (Tensor) cv.get(SLFEPCMMohrCoulomb.STRESS_TENSOR);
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
      double value = (yieldGrad4.getElement(i) + 8.0 * (yieldGrad1.getElement(i) - yieldGrad2.getElement(i))
          - yieldGrad3.getElement(i)) / (12.0 * eta) + yieldGrad.getElement(i) * Math.pow(eta, 4.0) / 30.0;
      aux6.setElement(i, value);
      for (int j = 0; j < size; j++) {
        double old = a.getElement(i, j);
        s.setElement(i, j, old);
      }
    }
    return aux6;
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
  public IMatrix getD2FDS2(AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    double t = this.gettheta(am, mat, cv) * 180 / Math.PI;
    if (t < tol1 || t > tol2) {
      return super.getD2FDS2(am, mat, cv, previous);
    } else {
      IVector aux4 = this.getDN(am, mat, cv, previous);
      IMatrix d2fds2 = new IMatrix(3, 3);
      d2fds2.setElement(0, 0, aux4.getElement(0));
      d2fds2.setElement(0, 1, aux4.getElement(2) / 2.0);
      d2fds2.setElement(1, 0, aux4.getElement(2) / 2.0);
      d2fds2.setElement(1, 1, aux4.getElement(1));
      d2fds2.setElement(2, 2, aux4.getElement(0) + aux4.getElement(1));
      return d2fds2;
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
  public IMatrix getD2FDQ2(AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    return super.getD2FDQ2(am, mat, cv, previous);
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
  public IMatrix getD2FDSDQ(AnalysisModel am, Material mat, HashMap<Object, Object> cv,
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
    return super.getModuliTangentConsistent(am, mat, cv, previous);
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
    return super.getHeissianMatrix(d, am, mat, cv, previous);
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

    double qvm = Math.sqrt(3.0 * this.getJ2(cv));

    Tensor n = this.getInelasticGrad(am, mat, cv).scale2(Math.sqrt(2.0 / 3.0));
    Tensor nn = n.ijVECkl(n);

    Tensor d = new Tensor(2);
    d.getTensor().setIdentity();
    Tensor is = new Tensor(4);
    is.setTensor((d.ikVECjl(d)).getTensor());
    Tensor ii = d.ijVECkl(d);
    Tensor id = is.add2(ii.scale(-1.0 / 3.0));
    Tensor aux2 = id.sub3(nn.ijVECkl(nn));
    Tensor d2fds2 = new Tensor(4);

    double dGamma = (Double) cv.get(SLFEPCMMohrCoulomb.PLASTIC_MULTIPLIER);
    d2fds2 = aux2.scale2(Math.sqrt(3.0) * dGamma / (qvm * 2.0));
    Tensor compliance = am.getComplianceTensor(mat.getPs());
    Tensor p = compliance.add2(d2fds2);

    return am.reduceToMatrix(p);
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
    previous.put(SLFEPCMMohrCoulomb.TOTAL_STRAIN_VECTOR, new IVector(am.getNumberOfInternalVariables()));
    previous.put(SLFEPCMMohrCoulomb.STRESS_TENSOR, new Tensor(2));
    previous.put(SLFEPCMMohrCoulomb.PLASTIC_STRAIN, new Tensor(2));
    previous.put(SLFEPCMMohrCoulomb.INTERNAL_VARIABLES, aux);
    previous.put(SLFEPCMMohrCoulomb.ALPHA, aux);
    previous.put(SLFEPCMMohrCoulomb.PLASTIC_MULTIPLIER, 0.0);
    previous.put(SLFEPCMMohrCoulomb.LOADING_FUNCTION, new Double(0.0));
    double k0 = ((DruckerPrager) mat).getMaterialValues(DruckerPrager.YIELDING);
    previous.put(SLFEPCMMohrCoulomb.KAPPA, k0);

    cv.put(SLFEPCMMohrCoulomb.TOTAL_STRAIN_VECTOR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(SLFEPCMMohrCoulomb.STRESS_TENSOR, new Tensor(2));
    cv.put(SLFEPCMMohrCoulomb.PLASTIC_STRAIN, new Tensor(2));
    cv.put(SLFEPCMMohrCoulomb.INTERNAL_VARIABLES, aux);
    cv.put(SLFEPCMMohrCoulomb.ALPHA, aux);
    cv.put(SLFEPCMMohrCoulomb.PLASTIC_MULTIPLIER, 0.0);
    cv.put(SLFEPCMMohrCoulomb.LOADING_FUNCTION, new Double(0.0));
    cv.put(SLFEPCMMohrCoulomb.KAPPA, k0);
    cv.put(SLFEPCMMohrCoulomb.APEX, new Boolean(false));

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  /** {@inheritDoc} */
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SLFEPCMMohrCoulomb.LOADING_FUNCTION, cv.get(SLFEPCMMohrCoulomb.LOADING_FUNCTION));
    previous.put(SLFEPCMMohrCoulomb.KAPPA, cv.get(SLFEPCMMohrCoulomb.KAPPA));
    previous.put(SLFEPCMMohrCoulomb.PLASTIC_MULTIPLIER, cv.get(SLFEPCMMohrCoulomb.PLASTIC_MULTIPLIER));
    previous.put(SLFEPCMMohrCoulomb.ALPHA, cv.get(SLFEPCMMohrCoulomb.ALPHA));
    previous.put(SLFEPCMMohrCoulomb.INTERNAL_VARIABLES, cv.get(SLFEPCMMohrCoulomb.INTERNAL_VARIABLES));
    previous.put(SLFEPCMMohrCoulomb.PLASTIC_STRAIN, new Tensor((Tensor) cv.get(SLFEPCMMohrCoulomb.PLASTIC_STRAIN)));
    previous.put(SLFEPCMMohrCoulomb.STRESS_TENSOR, new Tensor((Tensor) cv.get(SLFEPCMMohrCoulomb.STRESS_TENSOR)));
    previous.put(SLFEPCMMohrCoulomb.TOTAL_STRAIN_VECTOR,
        new IVector((IVector) cv.get(SLFEPCMMohrCoulomb.TOTAL_STRAIN_VECTOR)));
  }

}
