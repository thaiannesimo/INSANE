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
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldStaggeredConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.VonMises;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.Hardenable;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.EnergeticDegradationFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldGeneralMaterial;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a ElastoPlastic VonMises constitutive model using phase field to measure the material degradation.
 * 
 * @author Livia Ramos
 * @since 06/25/2020
 */
public class SlfepCmVonMisesStaggeredPhaseField extends ElastoPlasticConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;
  
  public static final String PHI = "PHI";
  
  public static final String PHI_X = "PHI_X";
  
  public static final String PHI_Y = "PHI_Y";
  
  public static final String DELTA_PHI = "DELTA_PHI";
  
  public static final String G_PHI = "G_PHI";
  
  public static final String Y_MAX = "Y_MAX";
  
  public static final String Y_PLASTIC_MAX = "Y_PLASTIC_MAX";
  
  public static final String Y = "Y";
  
  public static final String PSI_0 = "PSI_0";
  
  public static final double ZERO = 0.00000000001;
  
  public static final String TOTAL_STRAIN_VECTOR = "TOTAL_STRAIN_VECTOR";
  
  private int numHardeningInternalVar = 1;

  /** Constructs this Constitutive Model. */
  public SlfepCmVonMisesStaggeredPhaseField() {

  }
  
  /*@Override
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    this.strainVector(e, cv, mat);
    IVector totalStrain = (IVector) cv.get(SlfepCmVonMisesStaggeredPhaseField.TOTAL_STRAIN_VECTOR); 
    this.getReturnMappingAlgorithm().returnMappingAlgorithm(totalStrain, this, am, mat, cv, previous); //qual a diferenca de manter (e) ou totalStrain
    // talvez deveria mandar so a parte relacionada aos deslocamentos para o TOTAL_STRAIN_VECTOR
  }*/
  
  public double getEffectivePlasticWork(HashMap<Object, Object> cv, Material mat) {
    double j2 = this.getJ2(cv);
    double dGamma = (Double) cv.get(SlfepCmVonMisesStaggeredPhaseField.PLASTIC_MULTIPLIER);
    double s = Math.sqrt(3.0 * j2);
    double dWp = dGamma * s;
    double w0 =  mat.getMaterialValues(PhaseFieldGeneralMaterial.W_0);
    dWp = dWp - w0;
    if (dWp < 0.0) {
      dWp = 0.0;
    }
    return dWp;  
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
    Tensor sig = new Tensor((Tensor) cv.get(SlfepCmVonMisesStaggeredPhaseField.STRESS_TENSOR));
    double trSig = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
    if (trSig != 0) {
      Tensor d = new Tensor(2);
      d.getTensor().setIdentity();
      d.scale(-(1.0 / 3.0) * trSig);
      Tensor s = sig.add2(d);
      double norm = Math.sqrt(s.ijdotij(s).getElement(0, 0));
      s.scale(Math.sqrt(3.0 / 2.0) * (1.0 / norm));
      return s;
    }
    return sig;
  }

  @Override
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    // strain based
    Tensor m = this.getInelasticGrad(am, mat, cv);
    Tensor n = this.getInelasticGrad(am, mat, cv);
    Tensor elasticTensor = this.getElasticTensor(am, mat, cv);

    Tensor dH = n.ijdotij(elasticTensor.ijkldotkl(m));

    Tensor h = new Tensor(0);
    double alpha = ((IVector) cv.get(SlfepCmVonMisesStaggeredPhaseField.ALPHA)).getElement(0);
    double hsModulus = ((Hardenable) mat).getInelasticModulus(alpha);
    double gFi = (Double) cv.get(SlfepCmVonMisesStaggeredPhaseField.G_PHI);//New LIVIA
    double hsModulusModified = hsModulus * gFi;     //New LIVIA
    h.setElement(0, 0, hsModulusModified);    //New LIVIA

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
   * 
   * @param cv cv.
   * @return j2.
   */
  private double getJ2(HashMap<Object, Object> cv) {
    Tensor sig = new Tensor((Tensor) cv.get(SlfepCmVonMisesStaggeredPhaseField.STRESS_TENSOR));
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

  @Override
  public double getLoadingFunction(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    double j2 = this.getJ2(cv);
    double q = ((IVector) cv.get(SlfepCmVonMisesStaggeredPhaseField.INTERNAL_VARIABLES)).getElement(0);
    double sy = mat.getMaterialValues(VonMises.YIELDING);
    /*double fi = (Double) cv.get(SlfepCmVonMisesStaggeredPhaseField.PHI);
    EnergeticDegradationFunction g = ((PhaseFieldGeneralMaterial) mat).getG();
    double gFi = g.getFunctionValue(fi);*/
    double gFi = (Double) cv.get(SlfepCmVonMisesStaggeredPhaseField.G_PHI);//New LIVIA
    //double phi = Math.sqrt(3.0 * j2) + q - sy; //original
    double phi = Math.sqrt(3.0 * j2) + gFi * q - gFi * sy;//New LIVIA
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
    double dGamma = (Double) cv.get(SlfepCmVonMisesStaggeredPhaseField.PLASTIC_MULTIPLIER);
    IVector fYg = this.getYieldGrad(am, mat, cv, previous);
    fYg.scale(dGamma);

    IVector pPs = am.getActiveInternalVariablesVector(((Tensor) previous.get(SlfepCmVonMisesStaggeredPhaseField.PLASTIC_STRAIN)).getTensor());
    IVector cPs = am.getActiveInternalVariablesVector(((Tensor) cv.get(SlfepCmVonMisesStaggeredPhaseField.PLASTIC_STRAIN)).getTensor());
    cPs = cPs.scale2(-1.0);

    IVector pAlpha = (IVector) previous.get(SlfepCmVonMisesStaggeredPhaseField.ALPHA);
    IVector cAlpha = (IVector) cv.get(SlfepCmVonMisesStaggeredPhaseField.ALPHA);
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
    
    /*int size = this.getAm().getNumberOfStandardInternalVariables() + this.getNumHardeningInternalVariables();

    IVector vPps = new IVector(size);
    for (int i = 0; i < this.getAm().getNumberOfStandardInternalVariables(); i++) {
      vPps.setElement(i, pPs.getElement(i));
    }
    for (int i = this.getAm().getNumberOfStandardInternalVariables(); i < size; i++) {
      vPps.setElement(i, pAlpha.getElement(i - this.getAm().getNumberOfStandardInternalVariables()));
    }

    IVector vCps = new IVector(size);
    for (int i = 0; i < this.getAm().getNumberOfStandardInternalVariables(); i++) {
      vCps.setElement(i, cPs.getElement(i));
    }
    for (int i = this.getAm().getNumberOfStandardInternalVariables(); i < size; i++) {
      vCps.setElement(i, cAlpha.getElement(i - this.getAm().getNumberOfStandardInternalVariables()));
    }*/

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
    /*for (int i = 0; i < this.getAm().getNumberOfStandardDualInternalVariables(); i++) {
      fYg.setElement(i, dfds.getElement(i));
    }*/
    for (int i = dfds.getSize(); i < fYg.getSize(); i++) {
      fYg.setElement(i, dfdq.getElement(i - dfds.getSize()));
    }
    return fYg;
  }

  @Override
  public IVector getYieldGradStress(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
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

  @Override
  public IVector getYieldGradInternalVar(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    // df/dq = 1.0 -> see book "Computational Methods for Plasticity: Theory and
    // Applications" -
    // authors: Souza Neto; Peric; Owen page 204 /
    //NAO ACHEI ESSE CONTEUDO DA PAG. 204 ---> VERSAO DIFERENTE?
    IVector fYgIv = new IVector(1);
    //fYgIv.setElement(0, 1.0); ORIGINAL
    double gFi = (Double) cv.get(SlfepCmVonMisesStaggeredPhaseField.G_PHI);//New LIVIA
    fYgIv.setElement(0, gFi); //NEW LIVIA
    return fYgIv;
  }

  /**
   * getD2fDs2.
   * 
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return vector
   */
  protected IMatrix getD2fDs2(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    // qvm = [(3/2) * s[n+1]ij * s[n+1]ij] ^ 0.5 = [(3/2) ^ 0.5] *
    // norm[s[n+1]ij]
    double qvm = Math.sqrt(3.0 * this.getJ2(cv));
    // m = [(3/2) ^ 0.5] * s[n+1]ij / norm[s[n+1]ij]
    Tensor m = this.getInelasticGrad(am, mat, cv);
    // normM = (3/2) * 0.5
    double normM = Math.sqrt(m.ijdotij(m).getElement(0, 0));
    // a = s[n+1]ij / norm[s[n+1]ij]
    Tensor a = m.scale2(1.0 / normM);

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
    Tensor aux2 = aux1.sub3(a.ijveckl(a));
    Tensor d2fds2 = new Tensor(4);
    // ((3/2) / [(3/2) ^ 0.5] * norm[s[n+1]ij]) * aux2
    d2fds2 = aux2.scale2(3.0 / (qvm * 2.0));

    return am.reduceToMatrix(d2fds2);
  }

  /**
   * getD2fDq2.
   * 
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return matrix
   */
  protected IMatrix getD2fDq2(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    Tensor d2fdq2 = new Tensor(4);
    return am.reduceToMatrix(d2fdq2);
  }

  /**
   * getD2fDsDq.
   * 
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
   * 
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
      double alpha = ((IVector) cv.get(SlfepCmVonMisesStaggeredPhaseField.ALPHA)).getElement(0);
      double h = ((Hardenable) mat).getInelasticModulus(alpha);
      d.setElement(0, 0, h);
    }
    return d;
  }

  /**
   * getTangentConsistent1.
   * 
   * @param am am
   * @param mat mat
   * @param cv cv
   * @return Tensor
   */
  public Tensor getTangentConsistent1(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor tangentOperator = new Tensor(4);
    if (((Double) cv.get(ElastoPlasticConstitutiveModelFilter.PLASTIC_MULTIPLIER)) != 0.0) {
      Tensor elasticTensor = this.getElasticTensor(am, mat, cv);
      double dgamma = ((Double) cv.get(SlfepCmVonMisesStaggeredPhaseField.PLASTIC_MULTIPLIER));
      double g = mat.getShearModulus();
      double j2 = this.getJ2(cv);
      double q = Math.sqrt(3.0 * j2);
      double alpha = ((IVector) cv.get(SlfepCmVonMisesStaggeredPhaseField.ALPHA)).getElement(0);
      double h = ((Hardenable) mat).getInelasticModulus(alpha);

      Tensor n = this.getInelasticGrad(am, mat, cv).scale2(Math.sqrt(2.0 / 3.0));
      Tensor nn = n.ijveckl(n);

      Tensor d = new Tensor(2);
      d.getTensor().setIdentity();
      Tensor is = new Tensor(4);
      is.setTensor((d.ikvecjl(d)).getTensor());
      Tensor ii = d.ijveckl(d);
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

    double dGamma = (Double) cv.get(SlfepCmVonMisesStaggeredPhaseField.PLASTIC_MULTIPLIER);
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
  public IMatrix getP(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {

    Tensor d = new Tensor(2);
    d.getTensor().setIdentity();
    Tensor i = new Tensor(4);

    i.setTensor((d.ikvecjl(d)).getTensor());
    Tensor aux = d.ijveckl(d);
    Tensor aux1 = i.sub3(aux.scale2(1.0 / 3.0));

    if (am instanceof PlaneStress) {
      Tensor p = new Tensor(4);
      p.setValue(1, 1, 1, 1, 2.0 / 3.0);
      p.setValue(1, 2, 1, 2, -1.0 / 3.0);
      p.setValue(2, 1, 2, 1, -1.0 / 3.0);
      p.setValue(2, 2, 2, 2, 2.0 / 3.0);
      p.setValue(3, 3, 3, 3, 2.0);
      aux1 = p;
    }

    Tensor m = this.getInelasticGrad(am, mat, cv);
    double qvm = Math.sqrt(3.0 * this.getJ2(cv));
    double normM = Math.sqrt(m.ijdotij(m).getElement(0, 0));
    Tensor a = m.scale2(1.0 / normM);

    Tensor aux2 = aux1.sub3(a.ijveckl(a));
    Tensor d2fds2 = new Tensor(4);
    double dGamma = (Double) cv.get(SlfepCmVonMisesStaggeredPhaseField.PLASTIC_MULTIPLIER);
    d2fds2 = aux2.scale2((3.0 * dGamma) / (qvm * 2.0));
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
    //int size = this.getAm().getNumberOfStandardInternalVariables();
    IVector dalpha = new IVector(getNumHardeningInternalVariables());
    for (int i = size; i < vector.getSize(); i++) {
      dalpha.setElement(i - size, vector.getElement(i));
    }
    return dalpha;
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
   * 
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
  
  //newLivia
  /** TEST method - attempt to calculate phi and gPhi.
   * @param e strain vector
   * @param cv constitutive variables
   * @param mat material
   */
  /*public void strainVector(IVector e, HashMap<Object, Object> cv, Material mat) {
    
    int size = e.getSize() - 3; // e contains strains and phase-field (and phase-field derivates --> e = epsx, epxy, epsxy, phi, phi,x, phi,y )
    IVector aux = new IVector(size);
    for (int i = 0; i < size; i++) {
      aux.setElement(i, e.getElement(i));;
    }
    
    cv.put(SlfepCmVonMisesStaggeredPhaseField.TOTAL_STRAIN_VECTOR, aux); //only strain (aux = epsx, epxy, epsxy)
    // cv.put(SlfepCmVonMisesPhaseField.TOTAL_STRAIN_VECTOR, e);
    cv.put(PHI, e.getElement(3));
    cv.put(G_PHI, ((PhaseFieldGeneralMaterial)mat).getG().getFunctionValue(e.getElement(3))); //talvez seja melhor que phase field seja uma interface a ser implementada como hardenable
    cv.put(PHI_X, e.getElement(4));
    cv.put(PHI_Y, e.getElement(5));
  }*/

  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    IVector aux = new IVector(getNumHardeningInternalVariables());
    //this.setAm((PlaneStressPhaseFieldMonolithicSolver) am);//testando
    previous.put(SlfepCmVonMisesPhaseField.TOTAL_STRAIN_VECTOR, new IVector(am.getNumberOfInternalVariables())); 
    //previous.put(SlfepCmVonMisesStaggeredPhaseField.TOTAL_STRAIN_VECTOR, new IVector(this.getAm().getNumberOfStandardInternalVariables()));
    previous.put(SlfepCmVonMisesStaggeredPhaseField.STRESS_TENSOR, new Tensor(2));
    previous.put(SlfepCmVonMisesStaggeredPhaseField.PLASTIC_STRAIN, new Tensor(2));
    previous.put(SlfepCmVonMisesStaggeredPhaseField.INTERNAL_VARIABLES, aux);
    previous.put(SlfepCmVonMisesStaggeredPhaseField.ALPHA, aux);
    previous.put(SlfepCmVonMisesStaggeredPhaseField.PLASTIC_MULTIPLIER, 0.0);
    previous.put(SlfepCmVonMisesStaggeredPhaseField.LOADING_FUNCTION, 0.0);
    double k0 = ((VonMises) mat).getMaterialValues(VonMises.YIELDING);
    previous.put(SlfepCmVonMisesStaggeredPhaseField.KAPPA, k0);
    
    previous.put(SlfepCmVonMisesStaggeredPhaseField.PHI, 0.0);//NEW LIVIA
    previous.put(SlfepCmVonMisesStaggeredPhaseField.PHI_X, 0.0);//NEW LIVIA
    previous.put(SlfepCmVonMisesStaggeredPhaseField.PHI_Y, 0.0);//NEW LIVIA
    previous.put(SlfepCmVonMisesStaggeredPhaseField.DELTA_PHI, 0.0);//NEW LIVIA
    previous.put(SlfepCmVonMisesStaggeredPhaseField.G_PHI, 1.0);
    previous.put(SlfepCmVonMisesStaggeredPhaseField.Y, 0.0);//NEW LIVIA
    previous.put(SlfepCmVonMisesStaggeredPhaseField.Y_MAX, 0.0);//NEW LIVIA
    previous.put(SlfepCmVonMisesStaggeredPhaseField.Y_PLASTIC_MAX, 0.0);//NEW LIVIA
    previous.put(SlfepCmVonMisesStaggeredPhaseField.PSI_0, 0.0);//NEW LIVIA

    cv.put(SlfepCmVonMisesPhaseField.TOTAL_STRAIN_VECTOR, new IVector(am.getNumberOfInternalVariables()));
    //cv.put(SlfepCmVonMisesStaggeredPhaseField.TOTAL_STRAIN_VECTOR, new IVector(this.getAm().getNumberOfStandardInternalVariables()));
    cv.put(SlfepCmVonMisesStaggeredPhaseField.STRESS_TENSOR, new Tensor(2));
    cv.put(SlfepCmVonMisesStaggeredPhaseField.PLASTIC_STRAIN, new Tensor(2));
    cv.put(SlfepCmVonMisesStaggeredPhaseField.INTERNAL_VARIABLES, aux);
    cv.put(SlfepCmVonMisesStaggeredPhaseField.ALPHA, aux);
    cv.put(SlfepCmVonMisesStaggeredPhaseField.PLASTIC_MULTIPLIER, 0.0);
    cv.put(SlfepCmVonMisesStaggeredPhaseField.LOADING_FUNCTION, 0.0);
    cv.put(SlfepCmVonMisesStaggeredPhaseField.KAPPA, k0);
    
    cv.put(SlfepCmVonMisesStaggeredPhaseField.PHI_X, 0.0);//NEW LIVIA
    cv.put(SlfepCmVonMisesStaggeredPhaseField.PHI_Y, 0.0);//NEW LIVIA
    cv.put(SlfepCmVonMisesStaggeredPhaseField.PHI, 0.0);//NEW LIVIA
    cv.put(SlfepCmVonMisesStaggeredPhaseField.DELTA_PHI, 0.0);//NEW LIVIA
    cv.put(SlfepCmVonMisesStaggeredPhaseField.G_PHI, 1.0);//NEW LIVIA
    cv.put(SlfepCmVonMisesStaggeredPhaseField.Y, 0.0);//NEW LIVIA
    cv.put(SlfepCmVonMisesStaggeredPhaseField.Y_MAX, 0.0);//NEW LIVIA
    cv.put(SlfepCmVonMisesStaggeredPhaseField.Y_PLASTIC_MAX, 0.0);//NEW LIVIA
    cv.put(SlfepCmVonMisesStaggeredPhaseField.PSI_0, 0.0);//NEW LIVIA


    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    //cv.put(Degeneration.IVAR, new IVector(this.getAm().getNumberOfStandardInternalVariables()));
    //cv.put(Degeneration.DIVAR, new IVector(this.getAm().getNumberOfStandardDualInternalVariables()));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SlfepCmVonMisesStaggeredPhaseField.PHI, cv.get(SlfepCmVonMisesStaggeredPhaseField.PHI_X)); //NEW LIVIA
    previous.put(SlfepCmVonMisesStaggeredPhaseField.PHI_X, cv.get(SlfepCmVonMisesStaggeredPhaseField.PHI_Y)); //NEW LIVIA
    previous.put(SlfepCmVonMisesStaggeredPhaseField.PHI_Y, cv.get(SlfepCmVonMisesStaggeredPhaseField.PHI)); //NEW LIVIA
    previous.put(SlfepCmVonMisesStaggeredPhaseField.G_PHI, cv.get(SlfepCmVonMisesStaggeredPhaseField.G_PHI)); //NEW LIVIA
    previous.put(SlfepCmVonMisesStaggeredPhaseField.Y_MAX, cv.get(SlfepCmVonMisesStaggeredPhaseField.Y_MAX));//NEW LIVIA
    previous.put(SlfepCmVonMisesStaggeredPhaseField.Y_PLASTIC_MAX, cv.get(SlfepCmVonMisesStaggeredPhaseField.Y_PLASTIC_MAX));//NEW LIVIA
    previous.put(SlfepCmVonMisesStaggeredPhaseField.PSI_0, cv.get(SlfepCmVonMisesStaggeredPhaseField.PSI_0));//NEW LIVIA
    previous.put(SlfepCmVonMisesStaggeredPhaseField.Y, cv.get(SlfepCmVonMisesStaggeredPhaseField.Y));//NEW LIVIA
    previous.put(SlfepCmVonMisesStaggeredPhaseField.LOADING_FUNCTION, cv.get(SlfepCmVonMisesStaggeredPhaseField.LOADING_FUNCTION));
    previous.put(SlfepCmVonMisesStaggeredPhaseField.KAPPA, cv.get(SlfepCmVonMisesStaggeredPhaseField.KAPPA));
    previous.put(SlfepCmVonMisesStaggeredPhaseField.PLASTIC_MULTIPLIER, cv.get(SlfepCmVonMisesStaggeredPhaseField.PLASTIC_MULTIPLIER));
    previous.put(SlfepCmVonMisesStaggeredPhaseField.ALPHA, cv.get(SlfepCmVonMisesStaggeredPhaseField.ALPHA));
    previous.put(SlfepCmVonMisesStaggeredPhaseField.INTERNAL_VARIABLES, cv.get(SlfepCmVonMisesStaggeredPhaseField.INTERNAL_VARIABLES));
    previous.put(SlfepCmVonMisesStaggeredPhaseField.PLASTIC_STRAIN, new Tensor((Tensor) cv.get(SlfepCmVonMisesStaggeredPhaseField.PLASTIC_STRAIN)));
    previous.put(SlfepCmVonMisesStaggeredPhaseField.STRESS_TENSOR, new Tensor((Tensor) cv.get(SlfepCmVonMisesStaggeredPhaseField.STRESS_TENSOR)));
    previous.put(SlfepCmVonMisesStaggeredPhaseField.TOTAL_STRAIN_VECTOR, new IVector((IVector) cv.get(SlfepCmVonMisesStaggeredPhaseField.TOTAL_STRAIN_VECTOR)));

  }

  /*public PlaneStressPhaseFieldMonolithicSolver getAm() {
    return am;
  }

  public void setAm(PlaneStressPhaseFieldMonolithicSolver am) {
    this.am = am;
  }*/
  
  

}