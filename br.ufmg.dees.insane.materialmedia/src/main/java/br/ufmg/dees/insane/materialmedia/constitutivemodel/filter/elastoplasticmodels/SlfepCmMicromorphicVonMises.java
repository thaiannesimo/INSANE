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
 * This class represents a ElastoPlastic VonMises constitutive model for Micromorphic Media.
 * 
 * @author Aílton Cândido, Leandro Silva
 * @since 12/08/2021
 */
public class SlfepCmMicromorphicVonMises extends ElastoPlasticConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String TOTAL_STRAIN_VECTOR = "TOTAL_STRAIN_VECTOR";

  public static final String GENERALIZED_ELASTIC_TENSOR = "GENERALIZED_ELASTIC_TENSOR";
  
  public static final String COMPLIANCE_MATRIX = "COMPLIANCE_MATRIX";
  
  private int numHardeningInternalVar = 1;

  /** Constructs this Constitutive Model. */
  public SlfepCmMicromorphicVonMises() {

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
    Tensor sig = new Tensor(((Tensor) cv.get(SlfepCmMicromorphicVonMises.STRESS_TENSOR)));
    double trSig = 0.;
    for (int i = 3; i < 6; i++) {
      trSig += sig.getElement(i, i);
    }
    if (trSig != 0) {     
      Tensor d = new Tensor(2,3);
      d.getTensor().setIdentity();
      d.scale(-(1.0 / 3.0) * trSig);
      Tensor sij = sig.getSubTensor2(); 
      Tensor sTensor3x3 = sij.add2(d);
      double norm = Math.sqrt(sTensor3x3.ijdotij(sTensor3x3).getElement(0, 0));
      sTensor3x3.scale(Math.sqrt(3.0 / 2.0) * (1.0 / norm));
      IMatrix sMat9x9 = new IMatrix(9,9);
      sTensor3x3.getTensor().copySubMatrix(0, 0, 3, 3, 3, 3, sMat9x9);
      Tensor sTensor9x9 = new Tensor(2,9);
      sTensor9x9.setTensor(sMat9x9);
      return sTensor9x9;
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
    double alpha = ((IVector) cv.get(SlfepCmMicromorphicVonMises.ALPHA)).getElement(0);
    double hsModulus = ((Hardenable) mat).getInelasticModulus(alpha);
    h.setElement(0, 0, hsModulus);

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
    Tensor sig = ((Tensor) cv.get(SlfepCmMicromorphicVonMises.STRESS_TENSOR)).getSubTensor2();
    double tr = 0.0;
    for (int i = 0; i < 3; i++) {
      tr += sig.getElement(i, i);
    } 
    Tensor aux = new Tensor(2,3);
    for (int i = 0; i < 3; i++) {
      aux.setElement(i, i, -(1.0 / 3.0) * tr);
    }
    Tensor s = sig.add2(aux);
    Tensor fi = s.ijdotij(s);
    fi.scale(1.0 / 2.0);
    
    return fi.getElement(0, 0);
  }

  @Override
  public double getLoadingFunction(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    double j2 = this.getJ2(cv);
    double q = ((IVector) cv.get(SlfepCmMicromorphicVonMises.INTERNAL_VARIABLES)).getElement(0);
    double sy = mat.getMaterialValues(VonMises.YIELDING);
    double phi = Math.sqrt(3.0 * j2) + q - sy;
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
    double dGamma = (Double) cv.get(SlfepCmMicromorphicVonMises.PLASTIC_MULTIPLIER);
    IVector fYg = this.getYieldGrad(am, mat, cv, previous);
    fYg.scale(dGamma);

    IVector pPs = am.getActiveInternalVariablesVector(((Tensor) previous.get(SlfepCmMicromorphicVonMises.PLASTIC_STRAIN)).getTensor());
    IVector cPs = am.getActiveInternalVariablesVector(((Tensor) cv.get(SlfepCmMicromorphicVonMises.PLASTIC_STRAIN)).getTensor());
    cPs = cPs.scale2(-1.0);

    IVector pAlpha = (IVector) previous.get(SlfepCmMicromorphicVonMises.ALPHA);
    IVector cAlpha = (IVector) cv.get(SlfepCmMicromorphicVonMises.ALPHA);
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
    // authors: Souza Neto; Peric; Owen page 204
    IVector fYgIv = new IVector(1);
    fYgIv.setElement(0, 1.0);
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
    // qvm = [(3/2) * s[n+1]ij * s[n+1]ij] ^ 0.5 = [(3/2) ^ 0.5] * norm[s[n+1]ij]
    double qvm = Math.sqrt(3.0 * this.getJ2(cv));
    // m = [(3/2) ^ 0.5] * s[n+1]ij / norm[s[n+1]ij]
    Tensor m = this.getInelasticGrad(am, mat, cv);
    // normM = (3/2) * 0.5
    double normM = Math.sqrt(m.ijdotij(m).getElement(0, 0));
    // a = s[n+1]ij / norm[s[n+1]ij]
    Tensor a = m.scale2(1.0 / normM);

    Tensor d = new Tensor(2,9);
    d.getTensor().setElement(3,3,1.0);
    d.getTensor().setElement(4,4,1.0);
    d.getTensor().setElement(5,5,1.0);
    Tensor i = new Tensor(4,9);
    // i is the 4th order identity tensor:
    // i = I(ijkl) = (1/2) * [d(ik) * d(jl) + d(il) * d(jk)]
    // where d(ij) is the Kronecker Delta
    i.setTensor((d.ikvecjl(d)).getTensor());

    // aux = 1(ij) VEC 1(kl), where 1(ij) = d(ij) is the
    // 2nd order identity tensor
    Tensor aux = d.ijveckl(d);
    // aux1 = I(ijkl) - (1/3) * 1(ij) VEC 1(kl)

    Tensor aux1 = i.sub3(aux.scale2(1.0 / 3.0));

    // aux 2 = I(ijkl) - (1/3) * 1(ij) VEC 1(kl) -[(s[n+1]ij VEC s[n+1]kl) / (norm[s[n+1]] ^ 2)]
    Tensor aux2 = aux1.sub3(a.ijveckl(a));
    Tensor d2fds2 = new Tensor(4,9);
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
    Tensor d2fdq2 = new Tensor(4,9);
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
    Tensor d2fdsdq = new Tensor(4,9);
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
    Tensor d2fdqds = new Tensor(4,9);
    return am.reduceToMatrix(d2fdqds);
  }

  @Override
  public IMatrix getModuliTangentConsistent(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    IMatrix d = new IMatrix(this.getNumHardeningInternalVariables(), this.getNumHardeningInternalVariables());
    if (this.getNumHardeningInternalVariables() != 0) {
      double alpha = ((IVector) cv.get(SlfepCmMicromorphicVonMises.ALPHA)).getElement(0);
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
  //  public Tensor getTangentConsistent1(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
  //    Tensor tangentOperator = new Tensor(4,9);
  //    if (((Double) cv.get(ElastoPlasticConstitutiveModelFilter.PLASTIC_MULTIPLIER)) != 0.0) {
  //      Tensor elasticTensor = this.getElasticTensor(am, mat, cv);
  //      double dgamma = ((Double) cv.get(SlfepCmMicromorphicVonMises.PLASTIC_MULTIPLIER));
  //      double g = mat.getShearModulus();
  //      double j2 = this.getJ2(cv);
  //      double q = Math.sqrt(3.0 * j2);
  //      double alpha = ((IVector) cv.get(SlfepCmMicromorphicVonMises.ALPHA)).getElement(0);
  //        double h = ((Hardenable) mat).getInelasticModulus(alpha);
  //
  //      Tensor n = this.getInelasticGrad(am, mat, cv).scale2(Math.sqrt(2.0 / 3.0));
  //      Tensor nn = n.ijveckl(n);
  //
  //      Tensor d = new Tensor(2,9);
  //      d.getTensor().setElement(3,3,1.0);
  //      d.getTensor().setElement(4,4,1.0);
  //      d.getTensor().setElement(5,5,1.0);
  //      Tensor is = new Tensor(4,9);
  //      is.setTensor((d.ikvecjl(d)).getTensor());
  //      Tensor ii = d.ijveckl(d);
  //      Tensor id = is.add2(ii.scale(-1.0 / 3.0));
  //
  //      double a = (-6.0 * dgamma * Math.pow(g, 2.0)) / (q);
  //      double b = (6.0 * Math.pow(g, 2.0)) * ((dgamma / q) - (1.0 / (3.0 * g + h)));
  //
  //      Tensor aux1 = id.scale2(a);
  //      Tensor aux2 = nn.scale2(b);
  //      Tensor aux3 = aux1.add2(aux2);
  //      Tensor aux4 = elasticTensor.add2(aux3);
  //      tangentOperator = new Tensor(aux4);
  //
  //    }
  //    return tangentOperator;
  //  }

  @Override
  public IMatrix getHeissianMatrix(IMatrix d, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    // compliance is the matrix that applied to the stress vector, returns the
    // strain vector

    IMatrix compliance = (IMatrix) cv.get(COMPLIANCE_MATRIX);
    // size = 17, for 2D problems and, size = 46, for 3D problems
    int size = compliance.getNumCol() + d.getNumCol();

    double dGamma = (Double) cv.get(SlfepCmMicromorphicVonMises.PLASTIC_MULTIPLIER);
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

    Tensor d = new Tensor(2,9);
    d.getTensor().setElement(3,3,1.0);
    d.getTensor().setElement(4,4,1.0);
    d.getTensor().setElement(5,5,1.0);
    Tensor i = new Tensor(4,9);

    i.setTensor((d.ikvecjl(d)).getTensor());
    Tensor aux = d.ijveckl(d);
    Tensor aux1 = i.sub3(aux.scale2(1.0 / 3.0));

    Tensor m = this.getInelasticGrad(am, mat, cv);
    double qvm = Math.sqrt(3.0 * this.getJ2(cv));
    double normM = Math.sqrt(m.ijdotij(m).getElement(0, 0));
    Tensor a = m.scale2(1.0 / normM);

    Tensor aux2 = aux1.sub3(a.ijveckl(a));
    Tensor d2fds2 = new Tensor(4,9);
    double dGamma = (Double) cv.get(SlfepCmMicromorphicVonMises.PLASTIC_MULTIPLIER);
    d2fds2 = aux2.scale2((3.0 * dGamma) / (qvm * 2.0));
    Tensor compliance = am.getComplianceTensor((IMatrix) cv.get(COMPLIANCE_MATRIX));
    Tensor p = compliance.add2(d2fds2);

    return am.reduceToMatrix(p);
  }

  @Override
  public IMatrix getOperator(IMatrix d, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    IMatrix compliance = (IMatrix) cv.get(COMPLIANCE_MATRIX);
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
    Tensor dep = new Tensor(2,9);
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

  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    IVector aux = new IVector(getNumHardeningInternalVariables());
    previous.put(SlfepCmMicromorphicVonMises.TOTAL_STRAIN_VECTOR, new IVector(am.getNumberOfInternalVariables()));
    previous.put(SlfepCmMicromorphicVonMises.STRESS_TENSOR, new Tensor(2,9));
    previous.put(SlfepCmMicromorphicVonMises.PLASTIC_STRAIN, new Tensor(2,9));
    previous.put(SlfepCmMicromorphicVonMises.INTERNAL_VARIABLES, aux);
    previous.put(SlfepCmMicromorphicVonMises.ALPHA, aux);
    previous.put(SlfepCmMicromorphicVonMises.PLASTIC_MULTIPLIER, 0.0);
    previous.put(SlfepCmMicromorphicVonMises.LOADING_FUNCTION, 0.0);
    double k0 = ((VonMises) mat).getMaterialValues(VonMises.YIELDING);
    previous.put(SlfepCmMicromorphicVonMises.KAPPA, k0);

    cv.put(SlfepCmMicromorphicVonMises.TOTAL_STRAIN_VECTOR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(SlfepCmMicromorphicVonMises.STRESS_TENSOR, new Tensor(2,9));
    cv.put(SlfepCmMicromorphicVonMises.PLASTIC_STRAIN, new Tensor(2,9));
    cv.put(SlfepCmMicromorphicVonMises.INTERNAL_VARIABLES, aux);
    cv.put(SlfepCmMicromorphicVonMises.ALPHA, aux);
    cv.put(SlfepCmMicromorphicVonMises.PLASTIC_MULTIPLIER, 0.0);
    cv.put(SlfepCmMicromorphicVonMises.LOADING_FUNCTION, 0.0);
    cv.put(SlfepCmMicromorphicVonMises.KAPPA, k0);

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SlfepCmMicromorphicVonMises.LOADING_FUNCTION, cv.get(SlfepCmMicromorphicVonMises.LOADING_FUNCTION));
    previous.put(SlfepCmMicromorphicVonMises.KAPPA, cv.get(SlfepCmMicromorphicVonMises.KAPPA));
    previous.put(SlfepCmMicromorphicVonMises.PLASTIC_MULTIPLIER, cv.get(SlfepCmMicromorphicVonMises.PLASTIC_MULTIPLIER));
    previous.put(SlfepCmMicromorphicVonMises.ALPHA, cv.get(SlfepCmMicromorphicVonMises.ALPHA));
    previous.put(SlfepCmMicromorphicVonMises.INTERNAL_VARIABLES, cv.get(SlfepCmMicromorphicVonMises.INTERNAL_VARIABLES));
    previous.put(SlfepCmMicromorphicVonMises.PLASTIC_STRAIN, new Tensor((Tensor) cv.get(SlfepCmMicromorphicVonMises.PLASTIC_STRAIN)));
    previous.put(SlfepCmMicromorphicVonMises.STRESS_TENSOR, new Tensor((Tensor) cv.get(SlfepCmMicromorphicVonMises.STRESS_TENSOR)));
    previous.put(SlfepCmMicromorphicVonMises.TOTAL_STRAIN_VECTOR, new IVector((IVector) cv.get(SlfepCmMicromorphicVonMises.TOTAL_STRAIN_VECTOR)));

  }
  
  @Override
  public Tensor getElasticTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticOperator = new Tensor((Tensor) cv.get(GENERALIZED_ELASTIC_TENSOR));
    return elasticOperator;
  }

}