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
import br.ufmg.dees.insane.analysismodel.MicromorphicMediaPlane;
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
    Tensor mb = this.getCoupledElasticTensor(am, mat, cv).ijkldotkl(m); // mb = strain based
    mb.scale(-1.0);
    return mb;
  }

  @Override
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor n = this.getInelasticGrad(am, mat, cv); // n = stress based
    Tensor nb = this.getCoupledElasticTensor(am, mat, cv).ijkldotkl(n); // nb = strain based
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
    /*
     * The inelastic gradient is represented by a second order tensor with dimension equal to 6, e.i. the derivative of
     * the yield function with respect to the generalized stress. It is obtained as the composition of two second order
     * tensor with dimension 3: the derivative of the yield function with respect to the stress tensor and the
     * derivative of the yield function with respect to the couple-stress tensor. | df/ds | | ------------------- | |
     * df/dmu |
     */
    // The generalized stress tensor, with order 2 and dimension 6
    Tensor sig = new Tensor((Tensor) cv.get(ElastoPlasticConstitutiveModelFilter.STRESS_TENSOR));

    // The deviatoric part of the stress tensor, of order 2 and dimension 3
    Tensor sigD = sig.getSubTensor1().deviatoric();
    // The deviatoric part of the couple-stress tensor, of order 2 and dimension 3
    Tensor muD = sig.getSubTensor2().deviatoric();

    double j2 = this.getJ2(cv);

    // aux1 = df / dsig
    Tensor aux1 = sigD.add2(sigD.transpose()).scale2(3.0 / (4.0 * Math.sqrt(3.0 * j2)));

    // aux2 = df / dmu
    /*
     * The tensor aux2 has been corrected since the term Lf is already presents in the scaled couple-stress tensor
     * double lf = mat.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING); !!! Tensor aux2 = muD.scale2(3.0 / (2.0 *
     * lf * lf * Math.sqrt(3.0 * j2))); !!!
     */
    Tensor aux2 = muD.scale2(3.0 / (2.0 * Math.sqrt(3.0 * j2)));

    Tensor t = new Tensor(2, 6);
    IMatrix tMat = new IMatrix(6, 6);
    aux1.getTensor().copySubMatrix(0, 0, 3, 3, 0, 0, tMat);
    aux2.getTensor().copySubMatrix(0, 0, 3, 3, 3, 3, tMat);
    t.setTensor(tMat);

    return t;
  }

  @Override
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    // strain based
    Tensor m = this.getInelasticGrad(am, mat, cv);
    Tensor n = this.getInelasticGrad(am, mat, cv);
    Tensor elasticTensor = this.getCoupledElasticTensor(am, mat, cv);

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
    /*
     * This version of J2 is limited to planar problems!
     */
    // The generalized stress tensor, of order 2 and dimension 9
    Tensor sig = new Tensor((Tensor) cv.get(ElastoPlasticConstitutiveModelFilter.STRESS_TENSOR));

    Tensor sigD = sig.getSubTensor1().deviatoric(); // The deviatoric part of the stress tensor, of order 2 and dimension 3
    Tensor muD = sig.getSubTensor2().deviatoric(); // The deviatoric part of the couple-stress tensor, of order 2 and dimension 3

    // 1/4 sigD * sigD
    Tensor s1 = sigD.ijdotij(sigD).scale2(0.25);

    // 1/4 sigD * sigDT
    Tensor s2 = sigD.ijdotij(sigD.transpose()).scale2(0.25);

    // 1/2 muD * muD / (Lf²)
    /*
     * The tensor s3 representing the contribute to the J2 of the couple-stress tensor has been corrected, since the
     * term Lf is already contained in the couple-stress tensor double lf =
     * mat.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING); !!! Tensor s3 = muD.cont(muD).scale2(1.0 / (2.0 * lf
     * * lf)); !!!
     */
    Tensor s3 = muD.ijdotij(muD).scale2(0.5);

    // 1/4 sigD * sigD + 1/4 sigD * sigDT + 1/2 muD * muD / (Lf²)
    Tensor j2 = s1.add2(s2).add2(s3);

    return j2.getValue(1, 1);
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
    
    int[] pos = {8,9,10,11,12,13,14,15};
    IVector pPs = am.getActiveInternalVariablesVector(((Tensor) previous.get(SlfepCmMicromorphicVonMises.PLASTIC_STRAIN)).getTensor());
    pPs.reduceOrder(pos);
    IVector cPs = am.getActiveInternalVariablesVector(((Tensor) cv.get(SlfepCmMicromorphicVonMises.PLASTIC_STRAIN)).getTensor());
    cPs.reduceOrder(pos);
    cPs = cPs.scale2(-1.0);

    IVector pAlpha = (IVector) previous.get(SlfepCmMicromorphicVonMises.ALPHA);
    IVector cAlpha = (IVector) cv.get(SlfepCmMicromorphicVonMises.ALPHA);
    cAlpha = cAlpha.scale2(-1.0);

    int size = cPs.getSize() + this.getNumHardeningInternalVariables();

    IVector vPps = new IVector(size);
    for (int i = 0; i < pPs.getSize(); i++) {
      vPps.setElement(i, pPs.getElement(i));
    }
    for (int i = pPs.getSize(); i < size; i++) {
      vPps.setElement(i, pAlpha.getElement(i - pPs.getSize()));
    }

    IVector vCps = new IVector(size);
    for (int i = 0; i < cPs.getSize(); i++) {
      vCps.setElement(i, cPs.getElement(i));
    }
    for (int i = cPs.getSize(); i < size; i++) {
      vCps.setElement(i, cAlpha.getElement(i - cPs.getSize()));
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
    for (int i = 0; i < dfds.getSize(); i++) {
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
    IVector r = new IVector(8);
    r.setElement(0, t.getTensor().getElement(0, 0)); // Epsilon_xx position
    r.setElement(1, t.getTensor().getElement(1, 1)); // Epsilon_yy position
    r.setElement(2, t.getTensor().getElement(0, 1)); // Epsilon_xy position
    r.setElement(3, t.getTensor().getElement(1, 0)); // Epsilon_yx position
    r.setElement(4, t.getTensor().getElement(3, 3)); // e_xx position
    r.setElement(5, t.getTensor().getElement(4, 4)); // e_yy position
    r.setElement(6, t.getTensor().getElement(3, 4)); // e_xy position
    r.setElement(7, t.getTensor().getElement(4, 3)); // e_yx position
    return r;
  }

  @Override
  public IVector getYieldGradInternalVar(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    // df/dq = 1.0 -> see book "Computational Methods for Plasticity: Theory and Applications" - authors: Souza Neto; Peric; Owen page 204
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
    double j2 = this.getJ2(cv);

    // The generalized stress tensor, with order 2 and dimension 9
    Tensor sig = new Tensor((Tensor) cv.get(ElastoPlasticConstitutiveModelFilter.STRESS_TENSOR));

    // The deviatoric part of the stress tensor, of order 2 and dimension 3
    Tensor sigD = sig.getSubTensor1().deviatoric();

    // The deviatoric part of the couple-stress tensor, of order 2 and dimension 3
    Tensor muD = sig.getSubTensor2().deviatoric();

    // The bending length of the micro-morphic material
    //double lf = mat.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING);

    // In the following, the second derivatives of the loading function are
    // calculated.
    // Each one is represented by a fourth order tensor, with dimension 3.
    /*
     * d2f/d2sig: 3/4 1/sqrt(3 J2) ( aux1 + (-1/(4 J2)) * aux2 ) aux1 = I(ijkl) + IT(ijkl) - (2/3) * 1(ij) TENS 1(kl)
     * aux2 = (sigD + sigDT) TENS (sigD + sigDT)
     */
    Tensor aux1 = Tensor.fourthOrdId(3).add2(Tensor.fourthOrdIdT(3)).sub3(Tensor.secondOrdId(3).ijveckl(Tensor.secondOrdId(3)).scale2(2.0 / 3.0));
    Tensor aux2 = (sigD.add2(sigD).transpose()).ijveckl(sigD.add2(sigD).transpose());
    Tensor s1 = aux1.add2(aux2.scale2(-1.0 / (4.0 * j2))).scale2(3.0 / (4.0 * Math.sqrt(3.0 * j2)));

    /*
     * d2f/d2mu: 3/2 1/([Lf²] sqrt(3 J2)) [ aux3 + (-1/(2 [Lf²] J2) aux4) aux3 = I(ijkl) - (1/3) * 1(ij) TENS 1(kl) aux4 = muD TENS muD
     */
    /*
     * The tensor s2 has been corrected since the terms Lf are already considered in the couple-stress and
     * micro-curvature tensors
     */
    Tensor aux3 = Tensor.fourthOrdId(3).add2(Tensor.secondOrdId(3).ijveckl(Tensor.secondOrdId(3)).scale2(-1.0 / 3.0));
    Tensor aux4 = muD.ijveckl(muD);
    // Tensor s2 = aux3.add2(aux4.scale2(-1.0 / (2.0 * lf * lf * j2))).scale2(3.0 / (2.0 * lf * lf * Math.sqrt(3.0 * j2)));!!!
    Tensor s2 = aux3.add2(aux4.scale2(-1.0 / (2.0 * j2))).scale2(3.0 / (2.0 * Math.sqrt(3.0 * j2)));

    /*
     * d2f/dsdmu: -9 / (8 lf^2 sqrt((3 Js)^3)) aux5 aux5 = (sigD + sigDT) TENS muD
     */
    /*
     * The tensor s3 has been corrected since the terms Lf are already considered in the couple-stress and
     * micro-curvature tensors
     */
    Tensor aux5 = (sigD.add2(sigD.transpose())).ijveckl(muD);
    // Tensor s3 = aux5.scale2(-9.0 / (8.0 * lf * lf * Math.sqrt(Math.pow(3.0 * j2, 3)))); !!!
    Tensor s3 = aux5.scale2(-9.0 / (8.0 * Math.sqrt(Math.pow(3.0 * j2, 3))));

    /*
     * d2f/dmuds: -9 / (8 lf^2 sqrt((3 Js)^3)) aux6 aux6 = muD TENS (sigD + sigDT)
     */
    /*
     * The tensor s4 has been corrected since the terms Lf are already considered in the couple-stress and
     * micro-curvature tensors
     */
    Tensor aux6 = muD.ijveckl(sigD.add2(sigD.transpose()));
    // Tensor s4 = aux6.scale2(-9.0 / (8.0 * lf * lf * Math.sqrt(Math.pow(3.0 * j2, 3)))); !!!
    Tensor s4 = aux6.scale2(-9.0 / (8.0 * Math.sqrt(Math.pow(3.0 * j2, 3))));

    Tensor d2fds2 = new Tensor(4, 6);

    /*
     * The second derivatives of the loading function, e.i. the tensors s1, s2, s3 and s4, are collected in the
     * generalized tensor d2fds2, with order 2 and dimension 6.
     */
    d2fds2 = this.toGeneralizedSecondDerivative(s1, s2, s3, s4);

    return this.reduceToMatrix(d2fds2);

  }

  /**
   * toGeneralizedSecondDerivative.
   * @param t1 t1
   * @param t2 t2
   * @param t3 t3
   * @param t4 t4
   * @return Tensor
   */
  private Tensor toGeneralizedSecondDerivative(Tensor t1, Tensor t2, Tensor t3, Tensor t4) {
    Tensor tn = new Tensor(4, 6);

    IMatrix aux1 = t1.getTensor();
    IMatrix aux2 = t2.getTensor();
    IMatrix aux3 = t3.getTensor();
    IMatrix aux4 = t4.getTensor();
    IMatrix aux5 = tn.getTensor();

    for (int i = 0; i < 3; i++) {
      for (int j = 0; j < 3; j++) {
        aux1.copySubMatrix(3 * i, 3 * j, 3, 3, 6 * i, 6 * j, aux5);
        aux2.copySubMatrix(3 * i, 3 * j, 3, 3, 6 * i + 21, 6 * j + 21, aux5);
        aux3.copySubMatrix(3 * i, 3 * j, 3, 3, 6 * i + 18, 6 * j + 18, aux5);
        aux4.copySubMatrix(3 * i, 3 * j, 3, 3, 6 * i + 3, 6 * j + 3, aux5);
      }
    }

    tn.setTensor(aux5);
    return tn;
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
    Tensor d2fdq2 = new Tensor(4,6);
    return this.reduceToMatrix(d2fdq2);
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
    Tensor d2fdsdq = new Tensor(4,6);
    return this.reduceToMatrix(d2fdsdq);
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
    Tensor d2fdqds = new Tensor(4,6);
    return this.reduceToMatrix(d2fdqds);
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

  @Override
  public IMatrix getHeissianMatrix(IMatrix d, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    // compliance is the matrix that applied to the stress vector, returns the strain vector

    IMatrix totalCompliance = (IMatrix) cv.get(COMPLIANCE_MATRIX);
    IMatrix compliance;
    if (am instanceof MicromorphicMediaPlane) {
      compliance = new IMatrix(8,8);
      totalCompliance.copySubMatrix(0, 0, 8, 8, 0, 0, compliance);
    } else {
      compliance = totalCompliance;
    }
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
  public IMatrix getOperator(IMatrix d, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    IMatrix totalCompliance = (IMatrix) cv.get(COMPLIANCE_MATRIX);
    IMatrix compliance;
    if (am instanceof MicromorphicMediaPlane) {
      compliance = new IMatrix(8,8);
      totalCompliance.copySubMatrix(0, 0, 8, 8, 0, 0, compliance);
    } else {
      compliance = totalCompliance;
    }
    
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
    IMatrix tensor = new IMatrix(6, 6);

    tensor.setElement(0, 0, vector.getElement(0)); // Epsilon_xx position
    tensor.setElement(1, 1, vector.getElement(1)); // Epsilon_yy position
    tensor.setElement(0, 1, vector.getElement(2)); // Epsilon_xy position
    tensor.setElement(1, 0, vector.getElement(3)); // Epsilon_yx position
    tensor.setElement(3, 3, vector.getElement(4)); // e_xx position
    tensor.setElement(4, 4, vector.getElement(5)); // e_yy position
    tensor.setElement(3, 4, vector.getElement(6)); // e_xy position
    tensor.setElement(4, 3, vector.getElement(7)); // e_yx position
    
    Tensor dep = new Tensor(2,6);
    dep.setTensor(tensor);
    
    return dep;
  }

  @Override
  public IVector getInternalVariblesIncrements(IVector vector, AnalysisModel am) {
    int size = 8;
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
  
  /**
   * getCoupledElasticTensor.
   * @param am The analysis model.
   * @param mat The material model.
   * @param cv The constitutives variables.
   * @return the generalized elastic tensor relating tij and sij.
   */
  public Tensor getCoupledElasticTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticOperator = this.getElasticTensor(am, mat, cv);
    Tensor coupledElasticOperator = new Tensor(4,6);
    for (int i = 1; i <= 6; i++) {
      for (int j = 1; j <= 6; j++) {
        for (int k = 1; k <= 6; k++) {
          for (int l = 1; l <= 6; l++) {
            coupledElasticOperator.setValue(i, j, k, l, elasticOperator.getValue(i, j, k, l));
          }
        }
      }
    }
     
    return coupledElasticOperator;
  }
  
  public IMatrix reduceToMatrix(Tensor tensor) {

    /*
     * Reduces a fourth-order coupled generalized tensor with dimension equal to 6 to a 8 x 8 matrix containing the constitutive matrixes A, E and B.
     */

    // definition of the matrixes A and E
    IMatrix matrixA = new IMatrix(4, 4);
    IMatrix matrixE = new IMatrix(4, 4);

    int row = 0;
    int column = 0;

    for (int b = 1; b <= 2; b++) {

      for (int v = 1; v <= 2; v++) {

        for (int i = 1; i <= 5; i++) {

          for (int j = 1; j <= 5; j++) {

            // set row for the constitutive matrixes A and E
            if (b == 1 && v == 1) {

              row = 0;

            } else if (b == 2 && v == 2) {

              row = 1;

            } else if (b == 1 && v == 2) {

              row = 2;

            } else if (b == 2 && v == 1) {

              row = 3;

            }

            // set column for the constitutive matrixes A and E
            if (i == 1 && j == 1 || i == 4 && j == 4) {

              column = 0;

            } else if (i == 2 && j == 2 || i == 5 && j == 5) {

              column = 1;

            } else if (i == 1 && j == 2 || i == 4 && j == 5) {

              column = 2;

            } else if (i == 2 && j == 1 || i == 5 && j == 4) {

              column = 3;

            }

            // set value
            if (i <= 2 && j <= 2) {
              matrixA.setElement(row, column, tensor.getValue(b, v, i, j));
            } else if (i >= 4 && i <= 5 && j >= 4 && j <= 5) {
              matrixE.setElement(row, column, tensor.getValue(b, v, i, j));
            }
          }
        }
      }
    }

    // definition of the matrix B
    IMatrix matrixB = new IMatrix(4, 4);

    row = 0;
    column = 0;

    for (int b = 4; b <= 5; b++) {

      for (int v = 4; v <= 5; v++) {

        for (int i = 4; i <= 5; i++) {

          for (int j = 4; j <= 5; j++) {

            // set row for the constitutive matrix B
            if (b == 4 && v == 4) {

              row = 0;

            } else if (b == 5 && v == 5) {

              row = 1;

            } else if (b == 4 && v == 5) {

              row = 2;

            } else if (b == 5 && v == 4) {

              row = 3;

            }

            // set column for the constitutive matrix B
            if (i == 1 && j == 1 || i == 4 && j == 4) {

              column = 0;

            } else if (i == 2 && j == 2 || i == 5 && j == 5) {

              column = 1;

            } else if (i == 1 && j == 2 || i == 4 && j == 5) {

              column = 2;

            } else if (i == 2 && j == 1 || i == 5 && j == 4) {

              column = 3;

            }

            // set value
            matrixB.setElement(row, column, tensor.getValue(b, v, i, j));

          }
        }
      }
    }

    // set the constitutive matrixes on the 8x8 matrix
    
    IMatrix s = new IMatrix(8, 8);

    s.set(matrixA, 0, 0);

    s.set(matrixE, 0, 4);

    IMatrix matrixEt = matrixE.transpose3();
    s.set(matrixEt, 4, 0);

    s.set(matrixB, 4, 4);

    return s;

  }

}