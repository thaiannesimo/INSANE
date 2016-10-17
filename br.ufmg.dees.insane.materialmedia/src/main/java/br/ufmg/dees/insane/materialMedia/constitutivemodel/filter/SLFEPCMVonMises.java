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
 * @author Samuel Silva Penna
 * @since 13/09/2010
 */
public class SLFEPCMVonMises extends ElastoPlasticConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String TOTAL_STRAIN_VECTOR = "TOTAL_STRAIN_VECTOR";
  private int numHardeningInternalVar = 1;

  /** Constructs this Constitutive Model. */
  public SLFEPCMVonMises() {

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
    Tensor sig = new Tensor((Tensor) cv.get(SLFEPCMVonMises.STRESS_TENSOR));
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
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    // strain based
    Tensor m = this.getInelasticGrad(am, mat, cv);
    Tensor n = this.getInelasticGrad(am, mat, cv);
    Tensor elasticTensor = this.getElasticTensor(am, mat, cv);

    Tensor dH = n.ijDOTij(elasticTensor.ijklDOTkl(m));

    Tensor h = new Tensor(0);
    double alpha = ((IVector) cv.get(SLFEPCMVonMises.ALPHA)).getElement(0);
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
    Tensor sig = new Tensor((Tensor) cv.get(SLFEPCMVonMises.STRESS_TENSOR));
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
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return yielding function
   */
  public double getLoadingFunction(AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    double j2 = this.getJ2(cv);
    double q = ((IVector) cv.get(SLFEPCMVonMises.INTERNAL_VARIABLES)).getElement(0);
    double sy = mat.getMaterialValues(VonMises.YIELDING);
    double phi = Math.sqrt(3.0 * j2) + q - sy;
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
    double dGamma = (Double) cv.get(SLFEPCMVonMises.PLASTIC_MULTIPLIER);
    IVector fYG = this.getYieldGrad(am, mat, cv, previous);
    fYG.scale(dGamma);

    IVector pPS = am
        .getActiveInternalVariablesVector(((Tensor) previous.get(SLFEPCMVonMises.PLASTIC_STRAIN)).getTensor());
    IVector cPS = am.getActiveInternalVariablesVector(((Tensor) cv.get(SLFEPCMVonMises.PLASTIC_STRAIN)).getTensor());
    cPS = cPS.scale2(-1.0);

    IVector pAlpha = (IVector) previous.get(SLFEPCMVonMises.ALPHA);
    IVector cAlpha = (IVector) cv.get(SLFEPCMVonMises.ALPHA);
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
    // o metodo getYieldGradStress(...) tem que ser reduzido pelo
    // getActiveInternalVariablesVector(...)
    // para se coerente com o algoritmo de retorno em relacao as componentes de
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
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return vector
   */
  public IVector getYieldGradInternalVar(AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    // df/dq = 1.0 -> see book "Computational Methods for Plasticity: Theory and
    // Applications" -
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
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return vector
   */
  protected IMatrix getD2FDS2(AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    // qvm = [(3/2) * s[n+1]ij * s[n+1]ij] ^ 0.5 = [(3/2) ^ 0.5] *
    // norm[s[n+1]ij]
    double qvm = Math.sqrt(3.0 * this.getJ2(cv));
    // m = [(3/2) ^ 0.5] * s[n+1]ij / norm[s[n+1]ij]
    Tensor m = this.getInelasticGrad(am, mat, cv);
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

    return am.reduceToMatrix(d2fds2);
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
   * ( non-Javadoc).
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
      double alpha = ((IVector) cv.get(SLFEPCMVonMises.ALPHA)).getElement(0);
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
   * @return Tensor
   */
  public Tensor getTangentConsistent1(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor tangentOperator = new Tensor(4);
    if (((Double) cv.get(ElastoPlasticConstitutiveModelFilter.PLASTIC_MULTIPLIER)) != 0.0) {
      Tensor elasticTensor = this.getElasticTensor(am, mat, cv);
      double dgamma = ((Double) cv.get(SLFEPCMVonMises.PLASTIC_MULTIPLIER));
      double g = mat.getShearModulus();
      double j2 = this.getJ2(cv);
      double q = Math.sqrt(3.0 * j2);
      double alpha = ((IVector) cv.get(SLFEPCMVonMises.ALPHA)).getElement(0);
      double h = ((Hardenable) mat).getInelasticModulus(alpha);

      Tensor n = this.getInelasticGrad(am, mat, cv).scale2(Math.sqrt(2.0 / 3.0));
      Tensor nn = n.ijVECkl(n);

      Tensor d = new Tensor(2);
      d.getTensor().setIdentity();
      Tensor is = new Tensor(4);
      is.setTensor((d.ikVECjl(d)).getTensor());
      Tensor ii = d.ijVECkl(d);
      Tensor id = is.add2(ii.scale(-1.0 / 3.0));

      double a = (-6.0 * dgamma * Math.pow(g, 2.0)) / (q);
      double b = (6.0 * Math.pow(g, 2.0)) * ((dgamma / q) - (1.0 / (3.0 * g + h)));

      Tensor aux1 = id.scale2(a);
      Tensor aux2 = nn.scale2(b);
      Tensor aux3 = aux1.add2(aux2);
      Tensor aux4 = elasticTensor.add2(aux3);
      tangentOperator = new Tensor(aux4);

    }
    return tangentOperator;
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

    double dGamma = (Double) cv.get(SLFEPCMVonMises.PLASTIC_MULTIPLIER);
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
   * @return Matrix
   */
  public IMatrix getp(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {

    double qvm = Math.sqrt(3.0 * this.getJ2(cv));

    Tensor m = this.getInelasticGrad(am, mat, cv);

    double normM = Math.sqrt(m.ijDOTij(m).getElement(0, 0));

    Tensor a = m.scale2(1.0 / normM);

    Tensor d = new Tensor(2);
    d.getTensor().setIdentity();
    Tensor i = new Tensor(4);

    i.setTensor((d.ikVECjl(d)).getTensor());
    Tensor aux = d.ijVECkl(d);
    Tensor aux1 = i.sub3(aux.scale2(1.0 / 3.0));
    /*
     * if (am instanceof PlaneStress) { Tensor p = new Tensor(4); p.setValue(1,
     * 1, 1, 1, 2.0 / 3.0); p.setValue(1, 2, 1, 2, -1.0 / 3.0); p.setValue(2, 1,
     * 2, 1, -1.0 / 3.0); p.setValue(2, 2, 2, 2, 2.0 / 3.0); p.setValue(3, 3, 3,
     * 3, 2.0); aux1 = p; }
     */

    // aux 2 = I(ijkl) - (1/3) * 1(ij) VEC 1(kl) +
    // -[(s[n+1]ij VEC s[n+1]kl) / (norm[s[n+1]] ^ 2)]
    Tensor aux2 = aux1.sub3(a.ijVECkl(a));
    Tensor d2fds2 = new Tensor(4);
    double dGamma = (Double) cv.get(SLFEPCMVonMises.PLASTIC_MULTIPLIER);
    d2fds2 = aux2.scale2((3.0 * dGamma) / (qvm * 2.0));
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
    previous.put(SLFEPCMVonMises.TOTAL_STRAIN_VECTOR, new IVector(am.getNumberOfInternalVariables()));
    previous.put(SLFEPCMVonMises.STRESS_TENSOR, new Tensor(2));
    previous.put(SLFEPCMVonMises.PLASTIC_STRAIN, new Tensor(2));
    previous.put(SLFEPCMVonMises.INTERNAL_VARIABLES, aux);
    previous.put(SLFEPCMVonMises.ALPHA, aux);
    previous.put(SLFEPCMVonMises.PLASTIC_MULTIPLIER, 0.0);
    previous.put(SLFEPCMVonMises.LOADING_FUNCTION, new Double(0.0));
    double k0 = ((VonMises) mat).getMaterialValues(VonMises.YIELDING);
    previous.put(SLFEPCMVonMises.KAPPA, k0);

    cv.put(SLFEPCMVonMises.TOTAL_STRAIN_VECTOR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(SLFEPCMVonMises.STRESS_TENSOR, new Tensor(2));
    cv.put(SLFEPCMVonMises.PLASTIC_STRAIN, new Tensor(2));
    cv.put(SLFEPCMVonMises.INTERNAL_VARIABLES, aux);
    cv.put(SLFEPCMVonMises.ALPHA, aux);
    cv.put(SLFEPCMVonMises.PLASTIC_MULTIPLIER, 0.0);
    cv.put(SLFEPCMVonMises.LOADING_FUNCTION, new Double(0.0));
    cv.put(SLFEPCMVonMises.KAPPA, k0);

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  /** {@inheritDoc} */
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SLFEPCMVonMises.LOADING_FUNCTION, cv.get(SLFEPCMVonMises.LOADING_FUNCTION));
    previous.put(SLFEPCMVonMises.KAPPA, cv.get(SLFEPCMVonMises.KAPPA));
    previous.put(SLFEPCMVonMises.PLASTIC_MULTIPLIER, cv.get(SLFEPCMVonMises.PLASTIC_MULTIPLIER));
    previous.put(SLFEPCMVonMises.ALPHA, cv.get(SLFEPCMVonMises.ALPHA));
    previous.put(SLFEPCMVonMises.INTERNAL_VARIABLES, cv.get(SLFEPCMVonMises.INTERNAL_VARIABLES));
    previous.put(SLFEPCMVonMises.PLASTIC_STRAIN, new Tensor((Tensor) cv.get(SLFEPCMVonMises.PLASTIC_STRAIN)));
    previous.put(SLFEPCMVonMises.STRESS_TENSOR, new Tensor((Tensor) cv.get(SLFEPCMVonMises.STRESS_TENSOR)));
    previous.put(SLFEPCMVonMises.TOTAL_STRAIN_VECTOR,
        new IVector((IVector) cv.get(SLFEPCMVonMises.TOTAL_STRAIN_VECTOR)));

  }

}
