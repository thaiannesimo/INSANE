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
import br.ufmg.dees.insane.materialMedia.material.ElastoPlasticMaterial;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.MicromorphicMaterial;
import br.ufmg.dees.insane.materialMedia.material.inelasticlaw.Hardenable;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.util.HashMap;

/**
 * A class representing a unified Von Mises elasto-plastic constitutive model
 * for a micro-polar continuum. This filter works only for polar plane-stress
 * and polar plane-strain analysis models.
 * 
 * @author Lapo Gori
 * @since january 2015
 *
 */
public class SLFEPCMMicropolarVonMises extends MicromorphicElastoPlasticConstitutiveModelFilter {

  private static final long serialVersionUID = 1L;

  public static final String TOTAL_STRAIN_VECTOR = "TOTAL_STRAIN_VECTOR";
  private int numHardeningInternalVar = 1;

  /** Constructs this Constitutive Model. */
  public SLFEPCMMicropolarVonMises() {

  }

  /** {@inheritDoc} */
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor m = this.getInelasticGrad(am, mat, cv); // m = stress based
    Tensor mb = this.getElasticTensor(am, mat, cv).ijklDOTkl(m); // mb = strain
                                                                 // based
                                                                 // //ijklDOTkl
                                                                 // is replaced
                                                                 // by cont
    mb.scale(-1.0);
    return mb;
  }

  /** {@inheritDoc} */
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor n = this.getInelasticGrad(am, mat, cv); // n = stress based
    Tensor nb = this.getElasticTensor(am, mat, cv).ijklDOTkl(n); // nb = strain
                                                                 // based
                                                                 // //ijklDOTkl
                                                                 // is replaced
                                                                 // by
                                                                 // totalContLast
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
     * The inelastic gradient is represented by a second order tensor with
     * dimension equal to 6, e.i. the derivative of the yield function with
     * respect to the generalized stress. It is obtained as the composition of
     * two second order tensor with dimension 3: the derivative of the yield
     * function with respect to the stress tensor and the derivative of the
     * yield function with respect to the couple-stress tensor. | df/ds | |
     * ------------------- | | df/dmu |
     */
    // The generalized stress tensor, with order 2 and dimension 6
    Tensor sig = new Tensor((Tensor) cv.get(ElastoPlasticConstitutiveModelFilter.STRESS_TENSOR));

    // The deviatoric part of the stress tensor, of order 2 and dimension 3
    Tensor sigD = sig.getSubTensor1().deviatoric();
    // The deviatoric part of the couple-stress tensor, of order 2 and dimension
    // 3
    Tensor muD = sig.getSubTensor2().deviatoric();

    double j2 = this.getJ2(cv, mat);

    // aux1 = df / dsig
    Tensor aux1 = sigD.add2(sigD.transpose()).scale2(3.0 / (4.0 * Math.sqrt(3.0 * j2)));

    // aux2 = df / dmu
    /*
     * The tensor aux2 has been corrected since the term Lf is already presents
     * in the scaled couple-stress tensor
     * 
     * double lf = mat.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING);
     * !!! Tensor aux2 = muD.scale2(3.0 / (2.0 * lf * lf * Math.sqrt(3.0 *
     * j2))); !!!
     */
    Tensor aux2 = muD.scale2(3.0 / (2.0 * Math.sqrt(3.0 * j2)));

    Tensor t = new Tensor(2, 6);
    IMatrix tMat = new IMatrix(6, 6);
    aux1.getTensor().copySubMatrix(0, 0, 3, 3, 0, 0, tMat);
    aux2.getTensor().copySubMatrix(0, 0, 3, 3, 3, 3, tMat);
    t.setTensor(tMat);

    return t;
  }

  /** {@inheritDoc} */
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    // strain based
    Tensor m = this.getInelasticGrad(am, mat, cv);
    Tensor n = this.getInelasticGrad(am, mat, cv);
    Tensor elasticTensor = this.getElasticTensor(am, mat, cv);

    Tensor dH = n.ijDOTij(elasticTensor.ijklDOTkl(m)); // ijklDOTkl and ijDOTij
                                                       // are replaced by
                                                       // totalContLast

    Tensor h = new Tensor(0);
    double alpha = ((IVector) cv.get(ElastoPlasticConstitutiveModelFilter.ALPHA)).getElement(0);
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
   * 
   * @param cv cv.
   * @param mat the material
   * @return j2.
   */
  private double getJ2(HashMap<Object, Object> cv, Material mat) {
    /*
     * This version of J2 is limited to planar problems!
     */
    // The generalized stress tensor, of order 2 and dimension 6
    Tensor sig = new Tensor((Tensor) cv.get(ElastoPlasticConstitutiveModelFilter.STRESS_TENSOR));

    Tensor sigD = sig.getSubTensor1().deviatoric(); // The deviatoric part of
                                                    // the stress tensor, of
                                                    // order 2 and dimension 3
    Tensor muD = sig.getSubTensor2().deviatoric(); // The deviatoric part of the
                                                   // couple-stress tensor, of
                                                   // order 2 and dimension 3

    // 1/4 sigD * sigD
    Tensor s1 = sigD.ijDOTij(sigD).scale2(0.25);

    // 1/4 sigD * sigDT
    Tensor s2 = sigD.ijDOTij(sigD.transpose()).scale2(0.25);

    // 1/2 muD * muD / (Lf²)
    /*
     * The tensor s3 representing the contribute to the J2 of the couple-stress
     * tensor has been corrected, since the term Lf is already contained in the
     * couple-stress tensor
     * 
     * double lf = mat.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING);
     * !!! Tensor s3 = muD.cont(muD).scale2(1.0 / (2.0 * lf * lf)); !!!
     */
    Tensor s3 = muD.ijDOTij(muD).scale2(0.5);

    // 1/4 sigD * sigD + 1/4 sigD * sigDT + 1/2 muD * muD / (Lf²)
    Tensor j2 = s1.add2(s2).add2(s3);

    return j2.getValue(1, 1);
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
    double j2 = this.getJ2(cv, mat);
    double q = ((IVector) cv.get(ElastoPlasticConstitutiveModelFilter.INTERNAL_VARIABLES)).getElement(0);
    double sy = mat.getMaterialValues(ElastoPlasticMaterial.YIELDING);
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
    double dGamma = (Double) cv.get(ElastoPlasticConstitutiveModelFilter.PLASTIC_MULTIPLIER);
    IVector fYG = this.getYieldGrad(am, mat, cv, previous);
    fYG.scale(dGamma);

    // Previous plastic strain
    IVector pPS = am.getActiveInternalVariablesVector(
        ((Tensor) previous.get(ElastoPlasticConstitutiveModelFilter.PLASTIC_STRAIN)).getTensor());
    // Current plastic strain
    IVector cPS = am.getActiveInternalVariablesVector(
        ((Tensor) cv.get(ElastoPlasticConstitutiveModelFilter.PLASTIC_STRAIN)).getTensor());
    cPS = cPS.scale2(-1.0);

    // Previous alpha
    IVector pAlpha = (IVector) previous.get(ElastoPlasticConstitutiveModelFilter.ALPHA);
    // Current alpha
    IVector cAlpha = (IVector) cv.get(ElastoPlasticConstitutiveModelFilter.ALPHA);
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
    double j2 = this.getJ2(cv, mat);

    // The generalized stress tensor, with order 2 and dimension 6
    Tensor sig = new Tensor((Tensor) cv.get(ElastoPlasticConstitutiveModelFilter.STRESS_TENSOR));

    // The deviatoric part of the stress tensor, of order 2 and dimension 3
    Tensor sigD = sig.getSubTensor1().deviatoric();

    // The deviatoric part of the couple-stress tensor, of order 2 and dimension
    // 3
    Tensor muD = sig.getSubTensor2().deviatoric();

    // The bending length of the micro-morphic material
    double lf = mat.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING);

    // In the following, the second derivatives of the loading function are
    // calculated.
    // Each one is represented by a fourth order tensor, with dimension 3.
    /*
     * d2f/d2sig: 3/4 1/sqrt(3 J2) ( aux1 + (-1/(4 J2)) * aux2 ) aux1 = I(ijkl)
     * + IT(ijkl) - (2/3) * 1(ij) TENS 1(kl) aux2 = (sigD + sigDT) TENS (sigD +
     * sigDT)
     */
    Tensor aux1 = Tensor.fourthOrdId(3).add2(Tensor.fourthOrdIdT(3))
        .sub3(Tensor.secondOrdId(3).ijVECkl(Tensor.secondOrdId(3)).scale2(2.0 / 3.0));
    Tensor aux2 = (sigD.add2(sigD).transpose()).ijVECkl(sigD.add2(sigD).transpose());
    Tensor s1 = aux1.add2(aux2.scale2(-1.0 / (4.0 * j2))).scale2(3.0 / (4.0 * Math.sqrt(3.0 * j2)));

    /*
     * d2f/d2mu: 3/2 1/([Lf²] sqrt(3 J2)) [ aux3 + (-1/(2 [Lf²] J2) aux4) aux3 =
     * I(ijkl) - (1/3) * 1(ij) TENS 1(kl) aux4 = muD TENS muD
     */
    /*
     * The tensor s2 has been corrected since the terms Lf are already
     * considered in the couple-stress and micro-curvature tensors
     */
    Tensor aux3 = Tensor.fourthOrdId(3).add2(Tensor.secondOrdId(3).ijVECkl(Tensor.secondOrdId(3)).scale2(-1.0 / 3.0));
    Tensor aux4 = muD.ijVECkl(muD);
    // Tensor s2 = aux3.add2(aux4.scale2(-1.0 / (2.0 * lf * lf *
    // j2))).scale2(3.0 / (2.0 * lf * lf * Math.sqrt(3.0 * j2)));!!!
    Tensor s2 = aux3.add2(aux4.scale2(-1.0 / (2.0 * j2))).scale2(3.0 / (2.0 * Math.sqrt(3.0 * j2)));

    /*
     * d2f/dsdmu: -9 / (8 lf^2 sqrt((3 Js)^3)) aux5 aux5 = (sigD + sigDT) TENS
     * muD
     */
    /*
     * The tensor s3 has been corrected since the terms Lf are already
     * considered in the couple-stress and micro-curvature tensors
     */
    Tensor aux5 = (sigD.add2(sigD.transpose())).ijVECkl(muD);
    // Tensor s3 = aux5.scale2(-9.0 / (8.0 * lf * lf * Math.sqrt(Math.pow(3.0 *
    // j2, 3)))); !!!
    Tensor s3 = aux5.scale2(-9.0 / (8.0 * Math.sqrt(Math.pow(3.0 * j2, 3))));

    /*
     * d2f/dmuds: -9 / (8 lf^2 sqrt((3 Js)^3)) aux6 aux6 = muD TENS (sigD +
     * sigDT)
     */
    /*
     * The tensor s4 has been corrected since the terms Lf are already
     * considered in the couple-stress and micro-curvature tensors
     */
    Tensor aux6 = muD.ijVECkl(sigD.add2(sigD.transpose()));
    // Tensor s4 = aux6.scale2(-9.0 / (8.0 * lf * lf * Math.sqrt(Math.pow(3.0 *
    // j2, 3)))); !!!
    Tensor s4 = aux6.scale2(-9.0 / (8.0 * Math.sqrt(Math.pow(3.0 * j2, 3))));

    Tensor d2fds2 = new Tensor(4, 6);

    /*
     * The second derivatives of the loading function, e.i. the tensors s1, s2,
     * s3 and s4, are collected in the generalized tensor d2fds2, with order 2
     * and dimension 6.
     */
    d2fds2 = this.toGeneralizedSecondDerivative(s1, s2, s3, s4);

    return am.reduceToMatrix(d2fds2);

  }

  /**
   * 
   * @param t1
   * @param t2
   * @param t3
   * @param t4
   * @return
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
    Tensor d2fdq2 = new Tensor(4, 6);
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
    Tensor d2fdsdq = new Tensor(4, 6);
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
    Tensor d2fdqds = new Tensor(4, 6);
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
      double alpha = ((IVector) cv.get(ElastoPlasticConstitutiveModelFilter.ALPHA)).getElement(0);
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

    double dGamma = (Double) cv.get(ElastoPlasticConstitutiveModelFilter.PLASTIC_MULTIPLIER);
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
    Tensor dep = new Tensor(2, 6);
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
    previous.put(ElastoPlasticConstitutiveModelFilter.TOTAL_STRAIN_VECTOR,
        new IVector(am.getNumberOfInternalVariables()));
    previous.put(ElastoPlasticConstitutiveModelFilter.STRESS_TENSOR, new Tensor(2, 6));
    previous.put(ElastoPlasticConstitutiveModelFilter.PLASTIC_STRAIN, new Tensor(2, 6));
    previous.put(ElastoPlasticConstitutiveModelFilter.INTERNAL_VARIABLES, aux);
    previous.put(ElastoPlasticConstitutiveModelFilter.ALPHA, aux);
    previous.put(ElastoPlasticConstitutiveModelFilter.PLASTIC_MULTIPLIER, 0.0);
    previous.put(ElastoPlasticConstitutiveModelFilter.LOADING_FUNCTION, new Double(0.0));
    double k0 = ((ElastoPlasticMaterial) mat).getMaterialValues(ElastoPlasticMaterial.YIELDING);
    previous.put(ElastoPlasticConstitutiveModelFilter.KAPPA, k0);

    cv.put(ElastoPlasticConstitutiveModelFilter.TOTAL_STRAIN_VECTOR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(ElastoPlasticConstitutiveModelFilter.STRESS_TENSOR, new Tensor(2, 6));
    cv.put(ElastoPlasticConstitutiveModelFilter.PLASTIC_STRAIN, new Tensor(2, 6));
    cv.put(ElastoPlasticConstitutiveModelFilter.INTERNAL_VARIABLES, aux);
    cv.put(ElastoPlasticConstitutiveModelFilter.ALPHA, aux);
    cv.put(ElastoPlasticConstitutiveModelFilter.PLASTIC_MULTIPLIER, 0.0);
    cv.put(ElastoPlasticConstitutiveModelFilter.LOADING_FUNCTION, new Double(0.0));
    cv.put(ElastoPlasticConstitutiveModelFilter.KAPPA, k0);

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  /** {@inheritDoc} */
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(ElastoPlasticConstitutiveModelFilter.LOADING_FUNCTION,
        cv.get(ElastoPlasticConstitutiveModelFilter.LOADING_FUNCTION));
    previous.put(ElastoPlasticConstitutiveModelFilter.KAPPA, cv.get(ElastoPlasticConstitutiveModelFilter.KAPPA));
    previous.put(ElastoPlasticConstitutiveModelFilter.PLASTIC_MULTIPLIER,
        cv.get(ElastoPlasticConstitutiveModelFilter.PLASTIC_MULTIPLIER));
    previous.put(ElastoPlasticConstitutiveModelFilter.ALPHA, cv.get(ElastoPlasticConstitutiveModelFilter.ALPHA));
    previous.put(ElastoPlasticConstitutiveModelFilter.INTERNAL_VARIABLES,
        cv.get(ElastoPlasticConstitutiveModelFilter.INTERNAL_VARIABLES));
    previous.put(ElastoPlasticConstitutiveModelFilter.PLASTIC_STRAIN,
        new Tensor((Tensor) cv.get(ElastoPlasticConstitutiveModelFilter.PLASTIC_STRAIN)));
    previous.put(ElastoPlasticConstitutiveModelFilter.STRESS_TENSOR,
        new Tensor((Tensor) cv.get(ElastoPlasticConstitutiveModelFilter.STRESS_TENSOR)));
    previous.put(ElastoPlasticConstitutiveModelFilter.TOTAL_STRAIN_VECTOR,
        new IVector((IVector) cv.get(ElastoPlasticConstitutiveModelFilter.TOTAL_STRAIN_VECTOR)));
  }

}
