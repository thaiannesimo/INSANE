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
import br.ufmg.dees.insane.materialmedia.material.DruckerPrager;
import br.ufmg.dees.insane.materialmedia.material.ElastoPlasticMaterial;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.Hardenable;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a ElastoPlastic Drucker Prager constitutive model.
 * @author Danilo Bento Oliveira
 * @since 25/08/2015
 */
public class SlfepCmDruckerPragerMixH extends ElastoPlasticConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String TOTAL_STRAIN_VECTOR = "TOTAL_STRAIN_VECTOR";
  public static final String APEX = "APEX";
  private int numHardeningInternalVar = 2;

  /** Constructs this Constitutive Model. */
  public SlfepCmDruckerPragerMixH() {

  }

  @Override
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor m = this.getInelasticPotentialGrad(am, mat, cv); // m = stress based
    Tensor mb = this.getElasticTensor(am, mat, cv).ijkldotkl(m); // mb = strain based
    mb.scale(-1.0);
    return mb;
  }

  @Override
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor n = this.getLoadingFunctionPotentialGrad(am, mat, cv); // n = stress based
    Tensor nb = this.getElasticTensor(am, mat, cv).ijkldotkl(n); // nb = strain based
    return nb;
  }

  /**
   * getInelasticPotentialGrad.
   * @param am am
   * @param mat mat
   * @param cv cv
   * @return Tensor
   */
  public Tensor getInelasticPotentialGrad(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor m = new Tensor((Tensor) cv.get(SlfepCmDruckerPragerMixH.STRESS_TENSOR));
    double trSig = m.getElement(0, 0) + m.getElement(1, 1) + m.getElement(2, 2);
    if (trSig != 0) {
      boolean apex = (Boolean) cv.get(SlfepCmDruckerPragerMixH.APEX);
      if (!apex) {
        Tensor b = new Tensor(2);
        double betha = ((IVector) cv.get(SlfepCmVMisesMixHardening.INTERNAL_VARIABLES)).getElement(1);
        b.setElement(0, 0, betha);
        b.setElement(1, 1, -0.5 * betha);
        b.setElement(2, 2, -0.5 * betha);
        Tensor d = new Tensor(2);
        d.getTensor().setIdentity();
        d.scale(-(1.0 / 3.0) * trSig);
        Tensor aux = d.add2(b);
        Tensor s = m.add2(aux);
        double norm = Math.sqrt(s.ijdotij(s).getElement(0, 0));
        s.scale(Math.sqrt(1.0 / 2.0) * (1.0 / norm));
        Tensor i = new Tensor(2);
        i.getTensor().setIdentity();
        i.scale((1.0 / 3.0) * this.getEtat(mat, cv));
        s.add2(i);
        return s;
      } else {
        Tensor s = new Tensor(2);
        s.getTensor().setIdentity();
        s.scale((1.0 / 3.0) * this.getEtat(mat, cv));
        return s;
      }
    }
    return m;
  }

  /**
   * getLoadingFunctionPotentialGrad.
   * @param am am
   * @param mat mat
   * @param cv cv
   * @return Tensor
   */
  public Tensor getLoadingFunctionPotentialGrad(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor n = new Tensor((Tensor) cv.get(SlfepCmDruckerPragerMixH.STRESS_TENSOR)); // n = stress based
    double trSig = n.getElement(0, 0) + n.getElement(1, 1) + n.getElement(2, 2);
    if (trSig != 0) {
      boolean apex = (Boolean) cv.get(SlfepCmDruckerPragerMixH.APEX);
      if (!apex) {
        Tensor b = new Tensor(2);
        double betha = ((IVector) cv.get(SlfepCmVMisesMixHardening.INTERNAL_VARIABLES)).getElement(1);
        b.setElement(0, 0, betha);
        b.setElement(1, 1, -0.5 * betha);
        b.setElement(2, 2, -0.5 * betha);
        Tensor d = new Tensor(2);
        d.getTensor().setIdentity();
        d.scale(-(1.0 / 3.0) * trSig);
        Tensor aux = d.add2(b);
        Tensor s = n.add2(aux);
        double norm = Math.sqrt(s.ijdotij(s).getElement(0, 0));
        s.scale(Math.sqrt(1.0 / 2.0) * (1.0 / norm));
        Tensor i = new Tensor(2);
        i.getTensor().setIdentity();
        i.scale((1.0 / 3.0) * this.getEta(mat));
        s.add2(i);
        return s;
      } else {
        Tensor s = new Tensor(2);
        s.getTensor().setIdentity();
        s.scale((1.0 / 3.0) * this.getEta(mat));
        return s;
      }
    }
    return n;
  }

  @Override
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    // strain based
    Tensor m = this.getInelasticPotential(am, mat, cv);
    Tensor n = this.getLoadingFunctionPotential(am, mat, cv);
    Tensor elasticTensor = this.getElasticTensor(am, mat, cv);

    Tensor dH = n.ijdotij(elasticTensor.ijkldotkl(m));

    Tensor h = new Tensor(0);
    double alpha = ((IVector) cv.get(SlfepCmDruckerPragerMixH.ALPHA)).getElement(0);
    double hsModulus = ((Hardenable) mat).getInelasticModulus(alpha);
    double ksModulus = mat.getMaterialValues(ElastoPlasticMaterial.KINEMATIC_HARDENING_MODULUS);
    double dfdq = this.getYieldGradInternalVar(am, mat, cv, null).getElement(0);
    h.setElement(0, 0, dfdq * (hsModulus + ksModulus));

    h.add(dH);
    if (h.getElement(0, 0) != 0) {
      h.setElement(0, 0, 1.0 / h.getElement(0, 0));
    } else {
      h.setElement(0, 0, 0.0);
    }
    return h;
  }

  /**
   * getJ2.
   * @param cv cv.
   * @return j2.
   */
  private double getJ2(HashMap<Object, Object> cv) {
    Tensor sig = new Tensor((Tensor) cv.get(SlfepCmVMisesMixHardening.STRESS_TENSOR));
    double tr = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
    Tensor aux = new Tensor(2);
    aux.setElement(0, 0, -(1.0 / 3.0) * tr);
    aux.setElement(1, 1, -(1.0 / 3.0) * tr);
    aux.setElement(2, 2, -(1.0 / 3.0) * tr);
    Tensor b = new Tensor(2);
    double betha = ((IVector) cv.get(SlfepCmVMisesMixHardening.INTERNAL_VARIABLES)).getElement(1);
    b.setElement(0, 0, betha);
    b.setElement(1, 1, -0.5 * betha);
    b.setElement(2, 2, -0.5 * betha);
    Tensor eta = aux.add2(b);
    Tensor s = sig.add2(eta);
    Tensor fi = s.ijdotij(s);
    fi.scale(1.0 / 2.0);
    return fi.getElement(0, 0);
  }

  /**
   * getEta.
   * @param mat mat.
   * @return eta.
   */
  private double getEta(Material mat) {
    double phi = mat.getMaterialValues(DruckerPrager.FRICTIONAL_ANGLE);
    double aux = mat.getMaterialValues(DruckerPrager.MOHR_COULOMB_APROX);
    double eta = 0.0;
    // {tension meridian Theta = 0}
    if (aux == 1) {
      eta = 6.0 * (Math.sin(phi)) / (3.0 - Math.sin(phi));
    }
    // {Compression meridian Theta = 60}
    if (aux == 2) {
      eta = 6.0 * (Math.sin(phi)) / (3.0 + Math.sin(phi));
    } else {
      // eta = (3.0 * Math.sin(phi)) / Math.sqrt(3.0);
      eta = (3.0 * Math.tan(phi)) / Math.sqrt(9.0 + 12.0 * Math.pow(Math.tan(phi), 2.0));
    }
    return eta;
  }

  /**
   * getEtat.
   * @param mat mat
   * @param cv cv.
   * @return eta.
   */
  private double getEtat(Material mat, HashMap<Object, Object> cv) {
    double psi = mat.getMaterialValues(DruckerPrager.DILATANCY_ANGLE);
    double aux = mat.getMaterialValues(DruckerPrager.MOHR_COULOMB_APROX);
    double etat = 0.0;
    // {Tension meridian Theta = 0}
    if (aux == 1) {
      etat = (6.0 / Math.sqrt(3.0)) * (Math.sin(psi)) / (3.0 - Math.sin(psi));
    }
    // {Compression meridian Theta = 60}
    if (aux == 2) {
      etat = (6.0 / Math.sqrt(3.0)) * (Math.sin(psi)) / (3.0 + Math.sin(psi));
    } else {
      // etat = (3.0 * Math.sin(psi)) / Math.sqrt(3.0);
      etat = (3.0 * Math.tan(psi)) / Math.sqrt(9.0 + 12.0 * Math.pow(Math.tan(psi), 2.0));
    }
    return etat;
  }

  @Override
  public void getApex(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    double norms = Math.sqrt(this.getJ2(cv));
    double g0 = mat.getShearModulus();
    double dGamma = (Double) cv.get(SlfepCmDruckerPragerMixH.PLASTIC_MULTIPLIER);
    double a = norms - g0 * dGamma;
    boolean apex = false;
    if (a < 0) {
      apex = false;
    }
    cv.put(SlfepCmDruckerPragerMixH.APEX, apex);
  }

  @Override
  public double getLoadingFunction(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    boolean apex = (Boolean) cv.get(SlfepCmDruckerPragerMixH.APEX);
    if (!apex) {
      double j2 = this.getJ2(cv);
      double q = ((IVector) cv.get(SlfepCmDruckerPragerMixH.INTERNAL_VARIABLES)).getElement(0);
      Tensor sig = new Tensor((Tensor) cv.get(SlfepCmDruckerPragerMixH.STRESS_TENSOR));
      double p = (sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2)) / 3.0;
      double alpha = p * (this.getEta(mat));
      double phi = Math.sqrt(j2) + alpha - q;
      return phi;
    } else {
      double q = ((IVector) cv.get(SlfepCmDruckerPragerMixH.INTERNAL_VARIABLES)).getElement(0);
      Tensor sig = new Tensor((Tensor) cv.get(SlfepCmDruckerPragerMixH.STRESS_TENSOR));
      double p = (sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2)) / 3.0;
      double alpha = p * (this.getEta(mat));
      double phi = alpha - q;
      return phi;
    }
  }

  /**
   * getInternalVariables.
   * @param am am
   * @param mat mat
   * @param alpha alpha
   * @param cv cv
   * @return the vector of internal variables.
   */
  public IVector getInternalVariables(AnalysisModel am, Material mat, IVector alpha, HashMap<Object, Object> cv) {
    IVector q = new IVector(2);
    double a = alpha.getElement(0);
    double h = ((Hardenable) mat).getInelasticModulus(a);
    double k = mat.getMaterialValues(ElastoPlasticMaterial.KINEMATIC_HARDENING_MODULUS);
    double sy = mat.getMaterialValues(DruckerPrager.YIELDING);
    double eta = this.getEta(mat);
    double kappa = (eta / 3.0 + 1.0 / Math.sqrt(3.0)) * (sy + a * h);
    double betha = -2.0 * a * k / 3.0;
    q.setElement(0, kappa);
    q.setElement(1, betha);
    return q;
  }

  @Override
  public IVector getResidualPlasticFlow(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    double dGamma = (Double) cv.get(SlfepCmDruckerPragerMixH.PLASTIC_MULTIPLIER);
    IVector fYg = this.getYieldGrad(am, mat, cv, previous);
    fYg.scale(dGamma);

    IVector pPs = am.getActiveInternalVariablesVector(((Tensor) previous.get(SlfepCmDruckerPragerMixH.PLASTIC_STRAIN)).getTensor());
    IVector cPs = am.getActiveInternalVariablesVector(((Tensor) cv.get(SlfepCmDruckerPragerMixH.PLASTIC_STRAIN)).getTensor());
    cPs = cPs.scale2(-1.0);

    IVector pAlpha = (IVector) previous.get(SlfepCmDruckerPragerMixH.ALPHA);
    IVector cAlpha = (IVector) cv.get(SlfepCmDruckerPragerMixH.ALPHA);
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
    Tensor t = this.getLoadingFunctionPotentialGrad(am, mat, cv);
    IVector r = am.getActiveInternalVariablesVector(t.getTensor());
    return r;
  }

  @Override
  public IVector getYieldGradInternalVar(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    IVector fYgIv = new IVector(1);
    double eta = this.getEta(mat);
    fYgIv.setElement(0, (eta / 3.0) + (1.0 / Math.sqrt(3.0)));
    return fYgIv;
  }

  /**
   * getD2FDS2.
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous previous
   * @return IMatrix
   */
  public IMatrix getD2fDS2(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    // qvm = [(1/2) * s[n+1]ij * s[n+1]ij] ^ 0.5 = [(1/2) ^ 0.5] * norm[s[n+1]ij]
    boolean apex = (Boolean) cv.get(SlfepCmDruckerPragerMixH.APEX);
    if (!apex) {
      double qvm = Math.sqrt(3.0 * this.getJ2(cv));
      // m = [(1/2) ^ 0.5] * s[n+1]ij / norm[s[n+1]ij]
      Tensor n = this.getLoadingFunctionPotentialGrad(am, mat, cv);
      // normM = (1/2) * 0.5
      double normM = Math.sqrt(n.ijdotij(n).getElement(0, 0));
      // a = s[n+1]ij / norm[s[n+1]ij]
      Tensor a = n.scale2(1.0 / normM);

      Tensor d = new Tensor(2);
      d.getTensor().setIdentity();
      Tensor i = new Tensor(4);
      // i is the 4th order identity tensor:
      // i = I(ijkl) = (1/2) * [d(ik) * d(jl) + d(il) * d(jk)]
      // where d(ij) is the Kronecker Delta
      i.setTensor((d.ikvecjl(d)).getTensor());

      // aux = 1(ij) VEC 1(kl), where 1(ij) = d(ij) is the
      // 2nd order identity tensor
      Tensor aux = d.ijveckl(d);
      // aux1 = I(ijkl) - 1(ij) VEC 1(kl)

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
      Tensor aux2 = aux1.sub3(a.ijveckl(a));
      Tensor d2fds2 = new Tensor(4);
      // ((1/2) / [(1/2) ^ 0.5] * norm[s[n+1]ij]) * aux2
      d2fds2 = aux2.scale2(3.0 / (Math.sqrt(3.0) * qvm * 2.0));

      return am.reduceToMatrix(d2fds2);
    } else {

      Tensor d = new Tensor(2);
      d.getTensor().setIdentity();
      Tensor i = new Tensor(4);
      // i is the 4th order identity tensor:
      // i = I(ijkl) = (1/2) * [d(ik) * d(jl) + d(il) * d(jk)]
      // where d(ij) is the Kronecker Delta
      i.setTensor((d.ikvecjl(d)).getTensor());

      // aux = 1(ij) VEC 1(kl), where 1(ij) = d(ij) is the
      // 2nd order identity tensor
      Tensor aux = d.ijveckl(d);
      // aux1 = I(ijkl) - 1(ij) VEC 1(kl)

      Tensor d2fds2 = i.sub3(aux.scale2(1.0 / 3.0));
      return am.reduceToMatrix(d2fds2);
    }
  }

  /**
   * getD2fDQ2.
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous previous
   * @return IMatrix
   */
  public IMatrix getD2fDQ2(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    Tensor d2fdq2 = new Tensor(4);
    return am.reduceToMatrix(d2fdq2);
  }

  /**
   * getD2fDsDq.
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous previous
   * @return IMatrix
   */
  public IMatrix getD2fDsDq(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    Tensor d2fdsdq = new Tensor(4);
    d2fdsdq.getTensor().setIdentity();
    return am.reduceToMatrix(d2fdsdq);
  }

  /**
   * getD2fDqDs.
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous previous
   * @return IMatrix
   */
  protected IMatrix getD2fDqDs(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    Tensor d2fdqds = new Tensor(4);
    d2fdqds.getTensor().setIdentity();
    return am.reduceToMatrix(d2fdqds);
  }

  @Override
  public IMatrix getModuliTangentConsistent(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    IMatrix d = new IMatrix(this.getNumHardeningInternalVariables(), this.getNumHardeningInternalVariables());
    if (this.getNumHardeningInternalVariables() != 0) {
      double alpha = ((IVector) cv.get(SlfepCmVMisesMixHardening.ALPHA)).getElement(0);
      double h = ((Hardenable) mat).getInelasticModulus(alpha);
      double k = mat.getMaterialValues(ElastoPlasticMaterial.KINEMATIC_HARDENING_MODULUS);
      d.setElement(0, 0, h);
      d.setElement(1, 1, k);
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

    double dGamma = (Double) cv.get(SlfepCmVMisesMixHardening.PLASTIC_MULTIPLIER);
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
        double value = aux.getElement(i - compliance.getNumRow(), j - compliance.getNumCol()) + dGamma * d2fdq2.getElement(0, 0);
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
    previous.put(SlfepCmDruckerPragerMixH.TOTAL_STRAIN_VECTOR, new IVector(am.getNumberOfInternalVariables()));
    previous.put(SlfepCmDruckerPragerMixH.STRESS_TENSOR, new Tensor(2));
    previous.put(SlfepCmDruckerPragerMixH.PLASTIC_STRAIN, new Tensor(2));
    previous.put(SlfepCmDruckerPragerMixH.INTERNAL_VARIABLES, aux);
    previous.put(SlfepCmDruckerPragerMixH.ALPHA, aux);
    previous.put(SlfepCmDruckerPragerMixH.PLASTIC_MULTIPLIER, 0.0);
    previous.put(SlfepCmDruckerPragerMixH.DELTA_PLASTIC_STRAIN,  new Tensor(2));
    previous.put(SlfepCmDruckerPragerMixH.LOADING_FUNCTION, 0.0);
    double k0 = ((DruckerPrager) mat).getMaterialValues(DruckerPrager.YIELDING);
    previous.put(SlfepCmDruckerPragerMixH.KAPPA, k0);

    cv.put(SlfepCmDruckerPragerMixH.TOTAL_STRAIN_VECTOR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(SlfepCmDruckerPragerMixH.STRESS_TENSOR, new Tensor(2));
    cv.put(SlfepCmDruckerPragerMixH.PLASTIC_STRAIN, new Tensor(2));
    cv.put(SlfepCmDruckerPragerMixH.INTERNAL_VARIABLES, aux);
    cv.put(SlfepCmDruckerPragerMixH.ALPHA, aux);
    cv.put(SlfepCmDruckerPragerMixH.PLASTIC_MULTIPLIER, 0.0);
    cv.put(SlfepCmDruckerPragerMixH.DELTA_PLASTIC_STRAIN,  new Tensor(2));
    cv.put(SlfepCmDruckerPragerMixH.LOADING_FUNCTION, 0.0);
    cv.put(SlfepCmDruckerPragerMixH.KAPPA, k0);
    cv.put(SlfepCmDruckerPragerMixH.APEX, false);

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SlfepCmDruckerPragerMixH.LOADING_FUNCTION, cv.get(SlfepCmDruckerPragerMixH.LOADING_FUNCTION));
    previous.put(SlfepCmDruckerPragerMixH.KAPPA, cv.get(SlfepCmDruckerPragerMixH.KAPPA));
    previous.put(SlfepCmDruckerPragerMixH.PLASTIC_MULTIPLIER, cv.get(SlfepCmDruckerPragerMixH.PLASTIC_MULTIPLIER));
    previous.put(SlfepCmDruckerPragerMixH.DELTA_PLASTIC_STRAIN, new Tensor((Tensor) cv.get(SlfepCmDruckerPragerMixH.DELTA_PLASTIC_STRAIN)));
    previous.put(SlfepCmDruckerPragerMixH.ALPHA, cv.get(SlfepCmDruckerPragerMixH.ALPHA));
    previous.put(SlfepCmDruckerPragerMixH.INTERNAL_VARIABLES, cv.get(SlfepCmDruckerPragerMixH.INTERNAL_VARIABLES));
    previous.put(SlfepCmDruckerPragerMixH.PLASTIC_STRAIN, new Tensor((Tensor) cv.get(SlfepCmDruckerPragerMixH.PLASTIC_STRAIN)));
    previous.put(SlfepCmDruckerPragerMixH.STRESS_TENSOR, new Tensor((Tensor) cv.get(SlfepCmDruckerPragerMixH.STRESS_TENSOR)));
    previous.put(SlfepCmDruckerPragerMixH.TOTAL_STRAIN_VECTOR, new IVector((IVector) cv.get(SlfepCmDruckerPragerMixH.TOTAL_STRAIN_VECTOR)));

  }

}