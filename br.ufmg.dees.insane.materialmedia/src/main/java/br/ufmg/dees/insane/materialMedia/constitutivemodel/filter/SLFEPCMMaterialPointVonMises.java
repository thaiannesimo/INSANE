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
import br.ufmg.dees.insane.continuouspointmodel.ContinuousPointModel;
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
 * @author Samuel Silva Penna
 * @since 13/09/2010
 */
public class SLFEPCMMaterialPointVonMises extends ElastoPlasticConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  /** The tolerance used to verify plastification. */
  private final double tol = 0.00000001;
  /** The number maximum of iteractions. */
  private final int maxIte = 1000;
  private boolean conv = false;

  public static final String TOTAL_STRAIN_VECTOR = "TOTAL_STRAIN_VECTOR";
  private int numHardeningInternalVar = 1;

  /** Constructs this Constitutive Model. */
  public SLFEPCMMaterialPointVonMises() {

  }

  /**
   * @param cpm The analysis model.
   * @param mat The material model.
   * @param cv The constitutives variables.
   * @return the secant tensor.
   */
  public Tensor getElasticTensor(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
    double e0 = mat.getMaterialValues(VonMises.ELASTICITY);
    double v = mat.getMaterialValues(VonMises.POISSON);
    double g0 = e0 / (2.0 * (1.0 + v));

    double coef = 1.0 / (1.0 - ((e0 * e0 * v * v) / (e0 * e0)));

    Tensor secantTensor = new Tensor(4);
    secantTensor.setElement(0, 0, e0);
    secantTensor.setElement(1, 1, v * e0);
    secantTensor.setElement(3, 3, v * e0);
    secantTensor.setElement(4, 4, e0);
    secantTensor.setElement(0, 4, (1 - ((e0 * e0 * v * v) / (e0 * e0))) * g0);
    secantTensor.scale(coef);

    return secantTensor;
  }

  /** {@inheritDoc} */
  public Tensor getSecantTensor(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
    return this.getElasticTensor(cpm, mat, cv);
  }

  /** {@inheritDoc} */
  public Tensor getInelasticPotential(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
    Tensor m = this.getInelasticGrad(cpm, mat, cv); // m = stress based
    Tensor mb = this.getElasticTensor(cpm, mat, cv).ijklDOTkl(m); // mb =
    // strain
    // based
    mb.scale(-1.0);
    return mb;
  }

  /** {@inheritDoc} */
  public Tensor getLoadingFunctionPotential(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
    Tensor n = this.getInelasticGrad(cpm, mat, cv); // n = stress based
    Tensor nb = this.getElasticTensor(cpm, mat, cv).ijklDOTkl(n); // nb =
    // strain
    // based
    return nb;
  }

  /**
   * Associated plasticity the inelastic gradient n=m.
   * 
   * @param cpm cpm
   * @param mat mat
   * @param cv cv
   * @return tensor
   */
  private Tensor getInelasticGrad(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
    // df/ds -> see page 191 book:
    // "Computational Methods for Plasticity: Theory and Applications" -
    // authors: Souza Neto; Peric; Owen
    Tensor sig = new Tensor((Tensor) cv.get(SLFEPCMMaterialPointVonMises.STRESS_TENSOR));
    double trSig = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
    if (trSig != 0) {
      Tensor d = new Tensor(2);
      d.getTensor().setIdentity();
      d.scale(-(1.0 / 3.0) * trSig);
      Tensor s = sig.add2(d);
      double norm = Math.sqrt(s.ijDOTij(s).getElement(0, 0));
      s.scale(Math.sqrt(3.0 / 2.0) * (1.0 / norm));
      return s;
    }
    return sig;
  }

  /** {@inheritDoc} */
  public Tensor getHardeningSofteningPotential(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
    // strain based
    Tensor m = this.getInelasticGrad(cpm, mat, cv);
    Tensor n = this.getInelasticGrad(cpm, mat, cv);
    Tensor elasticTensor = this.getElasticTensor(cpm, mat, cv);

    Tensor dH = n.ijDOTij(elasticTensor.ijklDOTkl(m));

    Tensor h = new Tensor(0);
    double alpha = ((IVector) cv.get(SLFEPCMMaterialPointVonMises.ALPHA)).getElement(0);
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
   * @param cv cv.
   * @return j2.
   */
  private double getJ2(HashMap<Object, Object> cv) {
    Tensor sig = new Tensor((Tensor) cv.get(SLFEPCMMaterialPointVonMises.STRESS_TENSOR));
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
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.materialMedia.constitutivemodel.filter.ElastoPlasticConstitutiveModelFilter#getLoadingFunction(br.ufmg.dees.insane.analysismodel.AnalysisModel,
   *      br.ufmg.dees.insane.materialMedia.material.Material,
   *      java.util.HashMap, java.util.HashMap)
   * @param cpm cpm
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return yielding function
   */
  protected double getLoadingFunction(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    double j2 = this.getJ2(cv);
    double q = ((IVector) cv.get(SLFEPCMMaterialPointVonMises.INTERNAL_VARIABLES)).getElement(0);
    double sy = mat.getMaterialValues(VonMises.YIELDING);
    double phi = Math.sqrt(3.0 * j2) + q - sy;
    return phi;
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.materialMedia.constitutivemodel.filter.ElastoPlasticConstitutiveModelFilter#getInternalVariables(br.ufmg.dees.insane.analysismodel.AnalysisModel,
   *      br.ufmg.dees.insane.materialMedia.material.Material,
   *      java.util.HashMap, java.util.HashMap)
   * @param cpm cpm
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return vector.
   */
  protected IVector getInternalVariables(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    IVector q = new IVector(1);
    double alpha = ((IVector) cv.get(SLFEPCMMaterialPointVonMises.ALPHA)).getElement(0);
    double h = ((Hardenable) mat).getInelasticModulus(alpha);
    double kappa = -alpha * h;
    q.setElement(0, kappa);
    return q;
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.materialMedia.constitutivemodel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysismodel.AnalysisModel,
   *      br.ufmg.dees.insane.materialMedia.material.Material,
   *      java.util.HashMap, java.util.HashMap)
   * @param cpm cpm
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return vector
   */
  protected IVector getResidualPlasticFlow(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    double dGamma = (Double) cv.get(SLFEPCMMaterialPointVonMises.PLASTIC_MULTIPLIER);
    IVector fYG = this.getYieldGrad(cpm, mat, cv, previous);
    fYG.scale(dGamma);

    IVector pPS = cpm.getActiveInternalVariablesVector(
        ((Tensor) previous.get(SLFEPCMMaterialPointVonMises.PLASTIC_STRAIN)).getTensor());
    IVector cPS = cpm
        .getActiveInternalVariablesVector(((Tensor) cv.get(SLFEPCMMaterialPointVonMises.PLASTIC_STRAIN)).getTensor());
    cPS = cPS.scale2(-1.0);

    IVector pAlpha = (IVector) previous.get(SLFEPCMMaterialPointVonMises.ALPHA);
    IVector cAlpha = (IVector) cv.get(SLFEPCMMaterialPointVonMises.ALPHA);
    cAlpha = cAlpha.scale2(-1.0);

    int size = cpm.getNumberOfInternalVariables() + this.getNumHardeningInternalVariables();

    IVector vPPS = new IVector(size);
    for (int i = 0; i < cpm.getNumberOfInternalVariables(); i++) {
      vPPS.setElement(i, pPS.getElement(i));
    }
    for (int i = cpm.getNumberOfInternalVariables(); i < size; i++) {
      vPPS.setElement(i, pAlpha.getElement(i - cpm.getNumberOfInternalVariables()));
    }

    IVector vCPS = new IVector(size);
    for (int i = 0; i < cpm.getNumberOfInternalVariables(); i++) {
      vCPS.setElement(i, cPS.getElement(i));
    }
    for (int i = cpm.getNumberOfInternalVariables(); i < size; i++) {
      vCPS.setElement(i, cAlpha.getElement(i - cpm.getNumberOfInternalVariables()));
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
   * @param cpm cpm
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return vector
   */
  protected IVector getYieldGrad(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    IVector dfds = this.getYieldGradStress(cpm, mat, cv, previous);
    IVector dfdq = this.getYieldGradInternalVar(cpm, mat, cv, previous);
    int size = dfds.getSize() + dfdq.getSize();
    IVector fYG = new IVector(size);
    for (int i = 0; i < cpm.getNumberOfDualInternalVariables(); i++) {
      fYG.setElement(i, dfds.getElement(i));
    }
    for (int i = dfds.getSize(); i < fYG.getSize(); i++) {
      fYG.setElement(i, dfdq.getElement(i - dfds.getSize()));
    }
    return fYG;
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.materialMedia.constitutivemodel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysismodel.AnalysisModel,
   *      br.ufmg.dees.insane.materialMedia.material.Material,
   *      java.util.HashMap, java.util.HashMap)
   * @param cpm cpm
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return vector
   */
  public IVector getYieldGradStress(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    Tensor t = this.getInelasticGrad(cpm, mat, cv);
    IVector r = cpm.getActiveInternalVariablesVector(t.getTensor());
    // o metodo getYieldGradStress(...) tem que ser reduzido pelo
    // getActiveInternalVariablesVector(...)
    // para se coerente com o algoritmo de retorno em relacao as componentes
    // de
    // deformacao.
    // Sigma12 = G*Epsilon12
    // Tau12 = G*Gamma12
    // onde: Gamma12 = 2*Epsilon12
    // ou: Gamma12/25 = Epsilon12
    return r;
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.materialMedia.constitutivemodel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysismodel.AnalysisModel,
   *      br.ufmg.dees.insane.materialMedia.material.Material,
   *      java.util.HashMap, java.util.HashMap)
   * @param cpm cpm
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return vector
   */
  private IVector getYieldGradInternalVar(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    // df/dq = 1.0 -> see book
    // "Computational Methods for Plasticity: Theory and Applications" -
    // authors: Souza Neto; Peric; Owen page 204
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
   * @param cpm cpm
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return vector
   */
  protected IMatrix getD2FDS2(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    // qvm = [(3/2) * s[n+1]ij * s[n+1]ij] ^ 0.5 = [(3/2) ^ 0.5] *
    // norm[s[n+1]ij]
    double qvm = Math.sqrt(3.0 * this.getJ2(cv));
    // m = [(3/2) ^ 0.5] * s[n+1]ij / norm[s[n+1]ij]
    Tensor m = this.getInelasticGrad(cpm, mat, cv);
    // normM = (3/2) * 0.5
    double normM = Math.sqrt(m.ijDOTij(m).getElement(0, 0));
    // a = s[n+1]ij / norm[s[n+1]ij]
    Tensor a = m.scale2(1.0 / normM);

    Tensor d = new Tensor(2);
    d.getTensor().setIdentity();
    Tensor i = new Tensor(4);
    // i is the 4th order identity tensor:
    // i = I(ijkl) = (1/2) * [d(ik) * d(jl) + d(il) * d(jk)]
    // where d(ij) is the Kronecker Delta
    i.setTensor((d.ikVECjl(d)).getTensor());

    // aux = 1(ij) VEC 1(kl), where 1(ij) = d(ij) is the
    // 2nd order identity tensor
    Tensor aux = d.ijVECkl(d);
    // aux1 = I(ijkl) - (1/3) * 1(ij) VEC 1(kl)

    Tensor aux1 = i.sub3(aux.scale2(1.0 / 3.0));
    // if (am instanceof PlaneStress) {
    // Tensor p = new Tensor(4);
    // p.setValue(1, 1, 1, 1, 2.0 / 3.0);
    // p.setValue(1, 2, 1, 2, -1.0 / 3.0);
    // p.setValue(2, 1, 2, 1, -1.0 / 3.0);
    // p.setValue(2, 2, 2, 2, 2.0 / 3.0);
    // p.setValue(3, 3, 3, 3, 2.0);
    // aux1 = p;
    // }

    // aux 2 = I(ijkl) - (1/3) * 1(ij) VEC 1(kl) +
    // -[(s[n+1]ij VEC s[n+1]kl) / (norm[s[n+1]] ^ 2)]
    Tensor aux2 = aux1.sub3(a.ijVECkl(a));
    Tensor d2fds2 = new Tensor(4);
    // ((3/2) / [(3/2) ^ 0.5] * norm[s[n+1]ij]) * aux2
    d2fds2 = aux2.scale2(3.0 / (qvm * 2.0));

    return cpm.reduceToMatrix(d2fds2);
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.materialMedia.constitutivemodel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysismodel.AnalysisModel,
   *      br.ufmg.dees.insane.materialMedia.material.Material,
   *      java.util.HashMap, java.util.HashMap)
   * @param cpm cpm
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return matrix
   */
  protected IMatrix getD2FDQ2(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    Tensor d2fdq2 = new Tensor(4);
    return cpm.reduceToMatrix(d2fdq2);
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.materialMedia.constitutivemodel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysismodel.AnalysisModel,
   *      br.ufmg.dees.insane.materialMedia.material.Material,
   *      java.util.HashMap, java.util.HashMap)
   * @param cpm cpm
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return matrix
   */
  protected IMatrix getD2FDSDQ(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    Tensor d2fdsdq = new Tensor(4);
    return cpm.reduceToMatrix(d2fdsdq);
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.materialMedia.constitutivemodel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysismodel.AnalysisModel,
   *      br.ufmg.dees.insane.materialMedia.material.Material,
   *      java.util.HashMap, java.util.HashMap)
   * @param cpm cpm
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return matrix
   */
  protected IMatrix getD2FDQDS(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    Tensor d2fdqds = new Tensor(4);
    return cpm.reduceToMatrix(d2fdqds);
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.materialMedia.constitutivemodel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysismodel.AnalysisModel,
   *      br.ufmg.dees.insane.materialMedia.material.Material,
   *      java.util.HashMap, java.util.HashMap)
   * @param cpm cpm
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return matrix
   */
  protected IMatrix getModuliTangentConsistent(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    IMatrix d = new IMatrix(this.getNumHardeningInternalVariables(), this.getNumHardeningInternalVariables());
    if (this.getNumHardeningInternalVariables() != 0) {
      double alpha = ((IVector) cv.get(SLFEPCMMaterialPointVonMises.ALPHA)).getElement(0);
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
   * @param cpm cpm
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return matrix
   */
  protected IMatrix getHeissianMatrix(IMatrix d, ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    // compliance is the matrix that applied to the stress vector, returns
    // the strain vector
    // for plane stress:
    //
    // | Exx | | (1/E) -(Nu/E) 0 | |Sxx|
    // | Eyy | = |-(Nu/E) (1/E) 0 |*|Syy|
    // |Gamxy = 2Exy| | 0 0 (1/G)| |Sxy|
    //
    IMatrix compliance = cpm.getCompliance(mat.getPs());
    // size = 4, for 2D problems and, size = 7, for 3D problems
    int size = compliance.getNumCol() + d.getNumCol();

    double dGamma = (Double) cv.get(SLFEPCMMaterialPointVonMises.PLASTIC_MULTIPLIER);
    // d2fds2(ijkl) = ((3/2) / [(3/2) ^ 0.5] * norm[s[n+1]]) * aux2
    // where, aux 2 = I(ijkl) - (1/3) * 1(ij) VEC 1(kl) +
    // -[(s[n+1]ij VEC s[n+1]kl) / (norm[s[n+1]] ^ 2)]
    IMatrix d2fds2 = this.getD2FDS2(cpm, mat, cv, previous);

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
    IMatrix d2fdq2 = this.getD2FDQ2(cpm, mat, cv, previous);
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
   * @param cpm cpm
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return matrix
   */
  protected IMatrix getOperator(IMatrix d, ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    IMatrix compliance = cpm.getCompliance(mat.getPs());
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
  public Tensor getPlasticStrainsIncrements(IVector vector, ContinuousPointModel cpm) {
    Tensor dep = new Tensor(2);
    dep.setTensor(cpm.getActiveInternalVariablesTensor(vector));
    return dep;
  }

  @Override
  public IVector getInternalVariblesIncrements(IVector vector, ContinuousPointModel cpm) {
    int size = cpm.getNumberOfInternalVariables();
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
   * {@inheritDoc}
   * 
   * @throws Exception
   */
  public void updateConstitutivesVariables(IVector e, ContinuousPointModel cpm, Material mat,
      HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    this.closestPointProjection(e, cpm, mat, cv, previous);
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
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, ContinuousPointModel cpm,
      Material mat) {
    IVector aux = new IVector(getNumHardeningInternalVariables());
    previous.put(SLFEPCMMaterialPointVonMises.TOTAL_STRAIN_VECTOR, new IVector(cpm.getNumberOfInternalVariables()));
    previous.put(SLFEPCMMaterialPointVonMises.STRESS_TENSOR, new Tensor(2));
    previous.put(SLFEPCMMaterialPointVonMises.PLASTIC_STRAIN, new Tensor(2));
    previous.put(SLFEPCMMaterialPointVonMises.INTERNAL_VARIABLES, aux);
    previous.put(SLFEPCMMaterialPointVonMises.ALPHA, aux);
    previous.put(SLFEPCMMaterialPointVonMises.PLASTIC_MULTIPLIER, 0.0);
    previous.put(SLFEPCMMaterialPointVonMises.LOADING_FUNCTION, new Double(0.0));
    double k0 = ((VonMises) mat).getMaterialValues(VonMises.YIELDING);
    previous.put(SLFEPCMMaterialPointVonMises.KAPPA, k0);

    cv.put(SLFEPCMMaterialPointVonMises.TOTAL_STRAIN_VECTOR, new IVector(cpm.getNumberOfInternalVariables()));
    cv.put(SLFEPCMMaterialPointVonMises.STRESS_TENSOR, new Tensor(2));
    cv.put(SLFEPCMMaterialPointVonMises.PLASTIC_STRAIN, new Tensor(2));
    cv.put(SLFEPCMMaterialPointVonMises.INTERNAL_VARIABLES, aux);
    cv.put(SLFEPCMMaterialPointVonMises.ALPHA, aux);
    cv.put(SLFEPCMMaterialPointVonMises.PLASTIC_MULTIPLIER, 0.0);
    cv.put(SLFEPCMMaterialPointVonMises.LOADING_FUNCTION, new Double(0.0));
    cv.put(SLFEPCMMaterialPointVonMises.KAPPA, k0);

    cv.put(Degeneration.IVAR, new IVector(cpm.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(cpm.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  /** {@inheritDoc} */
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SLFEPCMMaterialPointVonMises.LOADING_FUNCTION, cv.get(SLFEPCMMaterialPointVonMises.LOADING_FUNCTION));
    previous.put(SLFEPCMMaterialPointVonMises.KAPPA, cv.get(SLFEPCMMaterialPointVonMises.KAPPA));
    previous.put(SLFEPCMMaterialPointVonMises.PLASTIC_MULTIPLIER,
        cv.get(SLFEPCMMaterialPointVonMises.PLASTIC_MULTIPLIER));
    previous.put(SLFEPCMMaterialPointVonMises.ALPHA, cv.get(SLFEPCMMaterialPointVonMises.ALPHA));
    previous.put(SLFEPCMMaterialPointVonMises.INTERNAL_VARIABLES,
        cv.get(SLFEPCMMaterialPointVonMises.INTERNAL_VARIABLES));
    previous.put(SLFEPCMMaterialPointVonMises.PLASTIC_STRAIN,
        new Tensor((Tensor) cv.get(SLFEPCMMaterialPointVonMises.PLASTIC_STRAIN)));
    previous.put(SLFEPCMMaterialPointVonMises.STRESS_TENSOR,
        new Tensor((Tensor) cv.get(SLFEPCMMaterialPointVonMises.STRESS_TENSOR)));
    previous.put(SLFEPCMMaterialPointVonMises.TOTAL_STRAIN_VECTOR,
        new IVector((IVector) cv.get(SLFEPCMMaterialPointVonMises.TOTAL_STRAIN_VECTOR)));
  }

  @Override
  public double getLoadingFunction(AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    throw new UnsupportedOperationException("This is not a valid operation!");
  }

  @Override
  public IVector getInternalVariables(AnalysisModel am, Material mat, IVector alpha, HashMap<Object, Object> cv) {
    throw new UnsupportedOperationException("This is not a valid operation!");
  }

  @Override
  public IVector getResidualPlasticFlow(AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    throw new UnsupportedOperationException("This is not a valid operation!");
  }

  @Override
  public IVector getYieldGrad(AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    throw new UnsupportedOperationException("This is not a valid operation!");
  }

  @Override
  public IMatrix getModuliTangentConsistent(AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    throw new UnsupportedOperationException("This is not a valid operation!");
  }

  @Override
  public IMatrix getHeissianMatrix(IMatrix d, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    throw new UnsupportedOperationException("This is not a valid operation!");
  }

  @Override
  public IMatrix getOperator(IMatrix d, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    throw new UnsupportedOperationException("This is not a valid operation!");
  }

  /**
   * Closest point projection algorithm.
   * 
   * @param e strain vector
   * @param cpm cpm
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @throws ReturnNotAchieved eception
   */
  public void closestPointProjection(IVector e, ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) throws ReturnNotAchieved {
    // Simo and Hughes "Closest Point" Algorithm
    Tensor totalStrain = new Tensor(2);
    totalStrain.setTensor(cpm.getActiveInternalVariablesTensor(e));

    // 1. - Initializing the variables
    int k = 0;
    Tensor plasticStrain = new Tensor((Tensor) previous.get(ElastoPlasticConstitutiveModelFilter.PLASTIC_STRAIN));
    IVector alpha = new IVector((IVector) previous.get(ElastoPlasticConstitutiveModelFilter.ALPHA));
    double dGamma = 0.0;
    IVector q = null;
    do {
      // 2. - Checking the yielding condition and evaluating the residuals
      // flow rule and the
      // hardening law
      // computing the elastic stresses
      Tensor elasticStrain = totalStrain.sub3(plasticStrain);
      Tensor elasticTensor = this.getElasticTensor(cpm, mat, cv);
      Tensor sigma = elasticTensor.ijklDOTkl(elasticStrain);
      cv.put(ElastoPlasticConstitutiveModelFilter.STRESS_TENSOR, sigma);
      // computing hardening law
      q = this.getInternalVariables(cpm, mat, cv, previous);
      cv.put(ElastoPlasticConstitutiveModelFilter.INTERNAL_VARIABLES, q);
      // computing the yielding condition
      double f = this.getLoadingFunction(cpm, mat, cv, previous);
      // computing the residual flow rule
      IVector r = this.getResidualPlasticFlow(cpm, mat, cv, previous);

      // checking the convergence of the process
      if (k == 0 && f <= tol) {
        conv = true;
        break;
      } else {
        conv = false;
      }
      if (k > maxIte) {
        conv = false;
        throw new ReturnNotAchieved(" Closest Point ");
      }
      if (Math.abs(f) <= tol && r.norm() <= tol) {
        conv = true;
        break;
      } else {
        conv = false;
      }

      // 3. Computing the elastic moduli and the tangent consistent moduli
      // and the inverse of
      // [A] matrix
      IMatrix d = this.getModuliTangentConsistent(cpm, mat, cv, previous);
      IMatrix invA = this.getHeissianMatrix(d, cpm, mat, cv, previous);
      IMatrix a = invA.inverse();

      // 4. Computing the increment of consistency parameter
      IVector yieldGrad = this.getYieldGrad(cpm, mat, cv, previous);
      double aux1 = f - yieldGrad.dot(a.mul(r));
      double aux2 = yieldGrad.dot(a.mul(yieldGrad));
      double d2Gamma = aux1 / aux2;

      // 5. Obtain incremental plastic strains and internal variables
      IVector aux3 = yieldGrad.scale2(d2Gamma);
      IVector aux4 = r.add2(aux3);
      IVector aux5 = a.mul(aux4);
      IMatrix operator = this.getOperator(d, cpm, mat, cv, previous);
      IVector aux6 = operator.mul(aux5);

      Tensor plasticStrainsINC = this.getPlasticStrainsIncrements(aux6, cpm);
      IVector internalVariablesINC = this.getInternalVariblesIncrements(aux6, cpm);

      // 6. Updating the state variables and the consistency parameters
      plasticStrain = plasticStrain.add2(plasticStrainsINC);
      cv.put(ElastoPlasticConstitutiveModelFilter.PLASTIC_STRAIN, plasticStrain);

      alpha = alpha.add2(internalVariablesINC);
      cv.put(ElastoPlasticConstitutiveModelFilter.ALPHA, alpha);

      dGamma += d2Gamma;
      cv.put(ElastoPlasticConstitutiveModelFilter.PLASTIC_MULTIPLIER, dGamma);

      k++;
    } while (!conv);

    cv.put(ElastoPlasticConstitutiveModelFilter.ALPHA, alpha);
    cv.put(ElastoPlasticConstitutiveModelFilter.PLASTIC_STRAIN, plasticStrain);

    double[] intvar = new double[3];
    intvar[0] = alpha.getElement(0);
    intvar[1] = q.getElement(0);
    intvar[2] = dGamma;
    IVector aux = new IVector(intvar);
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, aux);

  } // end of "closest point" method

  @Override
  public IVector getYieldGradStress(AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getYieldGradInternalVar(AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    // TODO Auto-generated method stub
    return null;
  }

}
