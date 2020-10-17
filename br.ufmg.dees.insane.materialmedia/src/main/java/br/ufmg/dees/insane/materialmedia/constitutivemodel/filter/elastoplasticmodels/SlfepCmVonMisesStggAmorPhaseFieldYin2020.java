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
import br.ufmg.dees.insane.analysismodel.PhaseFieldStaggeredAnalysisModel;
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
 * This class represents a ElastoPlastic VonMises constitutive model coupled with the Phase-field model of Yin.
 * Deviatoric-volumetric split by Amor
 * Reference - 2020 - Yin and Kaliske - A ductile phase-field model based on degrading the fracture energy toughness.
 * Doi: https://doi.org/10.1016/j.cma.2020.113068
 * @author Livia Ramos
 * @since 05/10/2010
 */
public class SlfepCmVonMisesStggAmorPhaseFieldYin2020 extends ElastoPlasticConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String TOTAL_STRAIN_VECTOR = "TOTAL_STRAIN_VECTOR";
  private int numHardeningInternalVar = 1;
  
  private Tensor sigmaDeviatoric = new Tensor(2);
  private Tensor sigma = new Tensor(2);
  double gamma = 0.0;
  
  public Tensor getSigmaDeviatoric() {
	return sigmaDeviatoric;
}

public void setSigmaDeviatoric(Tensor sigmaDeviatoric) {
	this.sigmaDeviatoric = sigmaDeviatoric;
}

public Tensor getSigma() {
	return sigma;
}

public void setSigma(Tensor sigma) {
	this.sigma = sigma;
}

public double getGamma() {
	return gamma;
}

public void setGamma(double gamma) {
	this.gamma = gamma;
}

/** Constructs this Constitutive Model. */
  public SlfepCmVonMisesStggAmorPhaseFieldYin2020() {

  }
  
  @Override
  public Tensor getSigma(Tensor plasticStrain, AnalysisModel am, IVector e, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
   
	Tensor sigmaElastic = super.getSigma(plasticStrain, am, e, mat, cv, previous);
	this.setSigma(sigmaElastic);
    EnergeticDegradationFunction g = ((PhaseFieldGeneralMaterial) mat).getG();
    double phi = (Double) cv.get(PhaseFieldStaggeredConstitutiveModel.PHI);
    double gPhi = g.getFunctionValue(phi);
   
    double elasticity = (Double) mat.getMaterialValues(Material.ELASTICITY);
    double v = (Double) mat.getMaterialValues(Material.POISSON);
    double lambda = elasticity * v / ((1 + v) * (1 - 2 * v));
    double mi = (Double) mat.getShearModulus();
    double k = lambda + 2 * mi / 3;
    IMatrix identity = new IMatrix(3,3);
    identity.setIdentity();
    Tensor idTensor = new Tensor(2);
    idTensor.setTensor(identity);
    
    Tensor totalStrainTensor = (Tensor) cv.get(ElastoPlasticConstitutiveModelFilter.STRAIN_TENSOR);
    Tensor elasticStrainTensor = totalStrainTensor.sub3(plasticStrain);
    IVector elasticStrainVector = new IVector(3);
    elasticStrainVector.setElement(0, elasticStrainTensor.getElement(0, 0)); //doubt
    elasticStrainVector.setElement(1, elasticStrainTensor.getElement(1,1));
    elasticStrainVector.setElement(2, 2.0 * elasticStrainTensor.getElement(1,0));
    
    //Tensor c = this.mountTensorCt(am, mat, cv);
    Tensor c = (Tensor) cv.get(ElastoPlasticConstitutiveModelFilter.TANGENT_CONSTITUTIVE_TENSOR);
    IMatrix compDefMatrix = ((PhaseFieldStaggeredAnalysisModel) am).getInternalVariablesTensor(elasticStrainVector, c);
    Tensor compDefTensor = new Tensor(2);
    compDefTensor.setTensor(compDefMatrix);
    double tr = compDefTensor.trace();
    
    Tensor sigmaDeviatoric = new Tensor(2);
    sigmaDeviatoric = idTensor.scale2(-1 * tr / 3);
    sigmaDeviatoric.add(compDefTensor);
    sigmaDeviatoric.scale(2 * mi);
    sigmaDeviatoric.add(idTensor.scale2(k * this.heaviside(tr) * tr));
    sigmaDeviatoric.scale(gPhi);
    sigmaDeviatoric.add(idTensor.scale2(k * this.heaviside(-1 * tr) * tr));   
    this.setSigmaDeviatoric(sigmaDeviatoric);
    
    return sigmaDeviatoric;
  }
  
  /**
   * The Heaviside function.
   * @param x Double.
   * @return 0, if x < 0; 0.5, if x = 0; 1.0, if x >0.
   */
  private double heaviside(double x) {
    if (x < 0) {
      return 0;
    } else if (x == 0) {
      return 0.5;
    } else {
      return 1.0;
    }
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
  /*public Tensor getInelasticGradOld(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    // df/ds -> see page 191 book:
    // "Computational Methods for Plasticity: Theory and Applications" -
    // authors: Souza Neto; Peric; Owen
    Tensor sig = new Tensor((Tensor) cv.get(SlfepCmVonMises.STRESS_TENSOR));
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
  }*/

  /**
   * Associated plasticity the inelastic gradient n=m.
   * 
   * @param am am
   * @param mat mat
   * @param cv cv
   * @return tensor
   */
  public Tensor getInelasticGrad(AnalysisModel am, Material mat, HashMap<Object, Object> cv) { //adapted
    // df/ds 
    // Yin -> eq 26
	Tensor sigmaDeviatoric = this.sigmaDeviatoric;
	double sigmaDeviatoricNorm = Math.sqrt(sigmaDeviatoric.ijdotij(sigmaDeviatoric).getElement(0, 0)); 
    Tensor n = sigmaDeviatoric.scale(1.0/sigmaDeviatoricNorm);
    return n;
  }

  @Override
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    // strain based
    Tensor m = this.getInelasticGrad(am, mat, cv);
    Tensor n = this.getInelasticGrad(am, mat, cv);
    Tensor elasticTensor = this.getElasticTensor(am, mat, cv);

    Tensor dH = n.ijdotij(elasticTensor.ijkldotkl(m));

    Tensor h = new Tensor(0);
    double alpha = ((IVector) cv.get(SlfepCmVonMisesStggAmorPhaseFieldYin2020.ALPHA)).getElement(0);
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
    Tensor sig = new Tensor((Tensor) cv.get(SlfepCmVonMisesStggAmorPhaseFieldYin2020.STRESS_TENSOR));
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
  
  /**
   * This method calculate the deviatoric tensor
   * 
   * @param cv cv.
   * @return j2.
   */
  /*private Tensor getSigmaDeviatoric(HashMap<Object, Object> cv) { //New
    Tensor sigTotal = new Tensor((Tensor) cv.get(SlfepCmVonMisesStggAmorPhaseFieldYin2020.STRESS_TENSOR));
    double tr = sigTotal.getElement(0, 0) + sigTotal.getElement(1, 1) + sigTotal.getElement(2, 2);
    Tensor aux = new Tensor(2);
    aux.setElement(0, 0, -(1.0 / 3.0) * tr);
    aux.setElement(1, 1, -(1.0 / 3.0) * tr);
    aux.setElement(2, 2, -(1.0 / 3.0) * tr);
    Tensor s = sigTotal.add2(aux);
    return s;
  }*/ 
  
  /**
   * This method calculate the deviatoric tensor
   * 
   * @param cv cv.
   * @return j2.
   */
  /*private double getSigmaDeviatoricNorm(HashMap<Object, Object> cv) { //New
    Tensor sigmaDeviatoric = this.getSigmaDeviatoric(cv);
    double norm = Math.sqrt(sigmaDeviatoric.ijdotij(sigmaDeviatoric).getElement(0, 0)); 
    return norm;
  }*/

  //@Override
  /*public double getLoadingFunctionOld(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    double j2 = this.getJ2(cv);
    double q = ((IVector) cv.get(SlfepCmVonMises.INTERNAL_VARIABLES)).getElement(0);
    double sy = mat.getMaterialValues(VonMises.YIELDING);
    double phi = Math.sqrt(3.0 * j2) + q - sy;
    return phi;
  }*/
  
  @Override  
  public double getLoadingFunction(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) { //adapted
    Tensor sigmaDeviatoric = this.getSigmaDeviatoric();
    double sigmaDeviatoricNorm = Math.sqrt(sigmaDeviatoric.ijdotij(sigmaDeviatoric).getElement(0, 0)); 
    double q = ((IVector) cv.get(SlfepCmVonMisesStggAmorPhaseFieldYin2020.INTERNAL_VARIABLES)).getElement(0);
    double sy = mat.getMaterialValues(VonMises.YIELDING);
    double phi =sigmaDeviatoricNorm + Math.sqrt(2.0 / 3.0) * (q - sy);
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
    double dGamma = (Double) cv.get(SlfepCmVonMisesStggAmorPhaseFieldYin2020.PLASTIC_MULTIPLIER);
    this.setGamma(dGamma);//new livia
    IVector fYg = this.getYieldGrad(am, mat, cv, previous);
    fYg.scale(dGamma);

    IVector pPs = am.getActiveInternalVariablesVector(((Tensor) previous.get(SlfepCmVonMisesStggAmorPhaseFieldYin2020.PLASTIC_STRAIN)).getTensor());
    IVector cPs = am.getActiveInternalVariablesVector(((Tensor) cv.get(SlfepCmVonMisesStggAmorPhaseFieldYin2020.PLASTIC_STRAIN)).getTensor());
    cPs = cPs.scale2(-1.0);

    IVector pAlpha = (IVector) previous.get(SlfepCmVonMisesStggAmorPhaseFieldYin2020.ALPHA);
    IVector cAlpha = (IVector) cv.get(SlfepCmVonMisesStggAmorPhaseFieldYin2020.ALPHA);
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
    // df/dq = 2.0/3.0
    IVector fYgIv = new IVector(1);
    fYgIv.setElement(0, Math.sqrt(2.0/3.0)); //New livia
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
      double alpha = ((IVector) cv.get(SlfepCmVonMisesStggAmorPhaseFieldYin2020.ALPHA)).getElement(0);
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
      double dgamma = ((Double) cv.get(SlfepCmVonMisesStggAmorPhaseFieldYin2020.PLASTIC_MULTIPLIER));
      double g = mat.getShearModulus();
      double j2 = this.getJ2(cv);
      double q = Math.sqrt(3.0 * j2);
      double alpha = ((IVector) cv.get(SlfepCmVonMisesStggAmorPhaseFieldYin2020.ALPHA)).getElement(0);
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

    double dGamma = (Double) cv.get(SlfepCmVonMisesStggAmorPhaseFieldYin2020.PLASTIC_MULTIPLIER);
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
    double dGamma = (Double) cv.get(SlfepCmVonMisesStggAmorPhaseFieldYin2020.PLASTIC_MULTIPLIER);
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

  //@Override
  public Tensor getPlasticStrainsIncrementsOld(IVector vector, AnalysisModel am) { 
    Tensor dep = new Tensor(2);
    dep.setTensor(am.getActiveInternalVariablesTensor(vector));
    return dep;
  }
  
  @Override
  public Tensor getPlasticStrainsIncrements(IVector vector, AnalysisModel am) { 
    Tensor dep = new Tensor(2);
    Tensor sigma = this.getSigma();
    double sigma11 = sigma.getElement(0, 0);
    double sigma22 = sigma.getElement(1, 1);
    double sigma33 = sigma.getElement(2, 2);
    double sigma12 = sigma.getElement(0, 1);
    double sigma21 = sigma.getElement(1, 0);
    double aux11 = (1.0 / 3.0) * (4.0 * sigma11 - 2.0 * sigma22 - 2.0 * sigma33);
    double aux22 = (1.0 / 3.0) * (- 2.0 * sigma11 + 4.0 * sigma22 - 2.0 * sigma33);
    double aux33 = (1.0 / 3.0) * (- 2.0 * sigma11 - 2.0 * sigma22 + 4.0 * sigma33);
    double aux12 = 2.0 * sigma12;
    double aux21 = 2.0 * sigma21;
    dep.setElement(0, 0, aux11);
    dep.setElement(1, 1, aux22);
    dep.setElement(2, 2, aux33);
    dep.setElement(0, 1, aux12);
    dep.setElement(1, 0, aux21);
    double dGamma = this.getGamma();
    dep = dep.scale(dGamma);
    //dep.setTensor(am.getActiveInternalVariablesTensor(vector));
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
    previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.TOTAL_STRAIN_VECTOR, new IVector(am.getNumberOfInternalVariables()));
    previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.STRESS_TENSOR, new Tensor(2));
    previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.PLASTIC_STRAIN, new Tensor(2));
    previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.INTERNAL_VARIABLES, aux);
    previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.ALPHA, aux);
    previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.PLASTIC_MULTIPLIER, 0.0);
    previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.LOADING_FUNCTION, 0.0);
    double k0 = ((VonMises) mat).getMaterialValues(VonMises.YIELDING);
    previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.KAPPA, k0);
    

    previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.EQUIVALENT_PLASTIC_STRAIN, 0.0);
    previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.ZETA, 0.0);
    previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.F_ZETA, 0.0);
    previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.A_ZETA, 1000000.0);
    previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.B_ZETA, 0.00000001);
    previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.CRITICAL_ZETA, 0.0);
    
    previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.PHI, 0.0);
    previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.PHI_X, 0.0);
    previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.PHI_Y, 0.0);
    previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.DELTA_PHI, 0.0);
    previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.G_PHI, 1.0);
    previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.G_P_PHI, 1.0);
    previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.Y, 0.0);
    previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.Y_MAX, 0.0);
    previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.Y_PLASTIC_MAX, 0.0);
    previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.PSI_0, 0.0);

    cv.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.TOTAL_STRAIN_VECTOR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.STRESS_TENSOR, new Tensor(2));
    cv.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.PLASTIC_STRAIN, new Tensor(2));
    cv.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.INTERNAL_VARIABLES, aux);
    cv.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.ALPHA, aux);
    cv.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.PLASTIC_MULTIPLIER, 0.0);
    cv.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.LOADING_FUNCTION, 0.0);
    cv.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.KAPPA, k0);
    
    cv.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.EQUIVALENT_PLASTIC_STRAIN, 0.0);
    cv.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.ZETA, 0.0);
    cv.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.F_ZETA, 0.0);
    cv.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.A_ZETA, 1000000.0);
    cv.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.B_ZETA,  0.00000001);
    cv.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.CRITICAL_ZETA, 0.0);
    
    cv.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.PHI_X, 0.0);
    cv.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.PHI_Y, 0.0);
    cv.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.PHI, 0.0);
    cv.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.DELTA_PHI, 0.0);
    cv.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.G_PHI, 1.0);
    cv.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.G_P_PHI, 1.0);
    cv.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.Y, 0.0);
    cv.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.Y_MAX, 0.0);
    cv.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.Y_PLASTIC_MAX, 0.0);
    cv.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.PSI_0, 0.0);

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
	previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.EQUIVALENT_PLASTIC_STRAIN, cv.get(SlfepCmVonMisesStggAmorPhaseFieldYin2020.EQUIVALENT_PLASTIC_STRAIN)); 
	previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.ZETA, cv.get(SlfepCmVonMisesStggAmorPhaseFieldYin2020.ZETA)); 
	previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.F_ZETA, cv.get(SlfepCmVonMisesStggAmorPhaseFieldYin2020.F_ZETA)); 
	previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.A_ZETA, cv.get(SlfepCmVonMisesStggAmorPhaseFieldYin2020.A_ZETA)); 
	previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.B_ZETA, cv.get(SlfepCmVonMisesStggAmorPhaseFieldYin2020.B_ZETA)); 
	previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.CRITICAL_ZETA, cv.get(SlfepCmVonMisesStggAmorPhaseFieldYin2020.CRITICAL_ZETA)); 
	previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.PHI, cv.get(SlfepCmVonMisesStggAmorPhaseFieldYin2020.PHI_X)); 
	previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.PHI_X, cv.get(SlfepCmVonMisesStggAmorPhaseFieldYin2020.PHI_Y)); 
	previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.PHI_Y, cv.get(SlfepCmVonMisesStggAmorPhaseFieldYin2020.PHI)); 
	previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.G_PHI, cv.get(SlfepCmVonMisesStggAmorPhaseFieldYin2020.G_PHI)); 
	previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.G_P_PHI, cv.get(SlfepCmVonMisesStggAmorPhaseFieldYin2020.G_P_PHI)); 
	previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.Y_MAX, cv.get(SlfepCmVonMisesStggAmorPhaseFieldYin2020.Y_MAX));
	previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.Y_PLASTIC_MAX, cv.get(SlfepCmVonMisesStggAmorPhaseFieldYin2020.Y_PLASTIC_MAX));
	previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.PSI_0, cv.get(SlfepCmVonMisesStggAmorPhaseFieldYin2020.PSI_0));
	previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.Y, cv.get(SlfepCmVonMisesStggAmorPhaseFieldYin2020.Y));
	previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.LOADING_FUNCTION, cv.get(SlfepCmVonMisesStggAmorPhaseFieldYin2020.LOADING_FUNCTION));
    previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.KAPPA, cv.get(SlfepCmVonMisesStggAmorPhaseFieldYin2020.KAPPA));
    previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.PLASTIC_MULTIPLIER, cv.get(SlfepCmVonMisesStggAmorPhaseFieldYin2020.PLASTIC_MULTIPLIER));
    previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.ALPHA, cv.get(SlfepCmVonMisesStggAmorPhaseFieldYin2020.ALPHA));
    previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.INTERNAL_VARIABLES, cv.get(SlfepCmVonMisesStggAmorPhaseFieldYin2020.INTERNAL_VARIABLES));
    previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.PLASTIC_STRAIN, new Tensor((Tensor) cv.get(SlfepCmVonMisesStggAmorPhaseFieldYin2020.PLASTIC_STRAIN)));
    previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.STRESS_TENSOR, new Tensor((Tensor) cv.get(SlfepCmVonMisesStggAmorPhaseFieldYin2020.STRESS_TENSOR)));
    previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.TOTAL_STRAIN_VECTOR, new IVector((IVector) cv.get(SlfepCmVonMisesStggAmorPhaseFieldYin2020.TOTAL_STRAIN_VECTOR)));

  }

}