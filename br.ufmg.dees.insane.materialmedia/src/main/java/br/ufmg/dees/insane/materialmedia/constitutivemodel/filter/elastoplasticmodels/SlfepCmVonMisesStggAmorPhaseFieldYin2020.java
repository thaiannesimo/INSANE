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
import br.ufmg.dees.insane.materialmedia.constitutivemodel.StgPfAmorConstModel;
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
public class SlfepCmVonMisesStggAmorPhaseFieldYin2020 extends SlfepCmVonMises implements Serializable {

  private static final long serialVersionUID = 1L;
  

/** Constructs this Constitutive Model. */
  public SlfepCmVonMisesStggAmorPhaseFieldYin2020() {

  }
  
  @Override
  public Tensor getSigma(Tensor plasticStrain, AnalysisModel am, IVector e, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    //Setting the deformation in map
    cv.put(PhaseFieldStaggeredConstitutiveModel.STRAINS, e);
    Tensor totalStrainTensor = new Tensor(2);
    totalStrainTensor.setTensor(am.getActiveInternalVariablesTensor(e));
    Tensor elasticStrainTensor = totalStrainTensor.sub3(plasticStrain);//pode chamar o hash map
    IVector elasticStrainVector = new IVector(3);
    IMatrix elasticStrainMatrix = elasticStrainTensor.getTensor();
    elasticStrainVector = am.getActiveDualInternalVariablesVector(elasticStrainMatrix);
    /*elasticStrainVector.setElement(0, elasticStrainTensor.getElement(0, 0)); //doubt
    elasticStrainVector.setElement(1, elasticStrainTensor.getElement(1,1));
    elasticStrainVector.setElement(2, 2.0 * elasticStrainTensor.getElement(1,0));*/
    
    //Calculating the strain tensor
    //Tensor c = this.mountTensorCt(am, mat, cv);
    Tensor c = (Tensor) cv.get(ElastoPlasticConstitutiveModelFilter.TANGENT_CONSTITUTIVE_TENSOR);
    IMatrix compDefMatrix = ((PhaseFieldStaggeredAnalysisModel) am).getInternalVariablesTensor(elasticStrainVector, c);
    Tensor compDefTensor = new Tensor(2);
    compDefTensor.setTensor(compDefMatrix);
    double tr = compDefTensor.trace();
    cv.put(ElastoPlasticConstitutiveModelFilter.TR_STRAINS, tr);
    IMatrix activeDefMatrix = am.getActiveInternalVariablesTensor(e);
    Tensor activeDefTensor = new Tensor(2);
    activeDefTensor.setTensor(activeDefMatrix);
    double actTr = activeDefTensor.trace();
    
    //Calculating the strain energies
    double elasticity = (Double) mat.getMaterialValues(Material.ELASTICITY);
    double v = (Double) mat.getMaterialValues(Material.POISSON);
    double lambda = elasticity * v / ((1 + v) * (1 - 2 * v));
    double mi = (Double) mat.getShearModulus();
    double k = lambda + 2 * mi / 3;
    IMatrix identity = new IMatrix(3,3);
    identity.setIdentity();
    Tensor idTensor = new Tensor(2);
    idTensor.setTensor(identity);
    
    Tensor deviatoricTensor = new Tensor(2);
    deviatoricTensor.setTensor(compDefMatrix);
    deviatoricTensor.add(idTensor.scale2(-1 * tr / 3));
    deviatoricTensor.setValue(3, 3, 0.0);
    double psi0Pos = mi * deviatoricTensor.ijdotij(deviatoricTensor).getValue();
    double aux = 0.5 * lambda * tr * actTr + mi * (2 * tr * actTr / 3 - 2 * tr * tr / 9);
    psi0Pos = psi0Pos + this.heaviside(tr) * aux;
    cv.put(ElastoPlasticConstitutiveModelFilter.PSI0_POSITIVE, psi0Pos);
    
    //Calculating stress
    Tensor sigma = new Tensor(2);
    EnergeticDegradationFunction g = ((PhaseFieldGeneralMaterial) mat).getG();
    double phi = (Double) cv.get(ElastoPlasticConstitutiveModelFilter.PHI); 
    
    sigma = idTensor.scale2(-1 * tr / 3);
    sigma.add(compDefTensor);
    sigma.scale(2 * mi);
    sigma.add(idTensor.scale2(k * this.heaviside(tr) * tr));
    sigma.scale(g.getFunctionValue(phi));
    sigma.add(idTensor.scale2(k * this.heaviside(-1 * tr) * tr));   
    cv.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.SIGMA_DEVIATORIC, sigma);//mudar para sigma apenas no lugar do deviatoric

    return sigma;
  }
  
  /*@Override
  public Tensor getSigma(Tensor plasticStrain, AnalysisModel am, IVector e, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
   //Calculating the elastic stress
	Tensor sigmaElastic = super.getSigma(plasticStrain, am, e, mat, cv, previous);
	this.setSigma(sigmaElastic);
	//Calculating the strain tensor
    EnergeticDegradationFunction g = ((PhaseFieldGeneralMaterial) mat).getG();
    double phi = (Double) cv.get(PhaseFieldStaggeredConstitutiveModel.PHI);
    double gPhi = g.getFunctionValue(phi);
   //Calculating the strain energies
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
  }*/
  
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
  /*public Tensor getInelasticGrad(AnalysisModel am, Material mat, HashMap<Object, Object> cv) { //adapted
    // df/ds 
    // Yin -> eq 26
	Tensor sigmaDeviatoric = (Tensor) cv.get(ElastoPlasticConstitutiveModelFilter.SIGMA_DEVIATORIC);
	double sigmaDeviatoricNorm = Math.sqrt(sigmaDeviatoric.ijdotij(sigmaDeviatoric).getElement(0, 0)); 
    Tensor n = sigmaDeviatoric.scale(1.0/sigmaDeviatoricNorm);
    return n;
  }*/
  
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

 
  /*@Override  
  public double getLoadingFunction(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) { //adapted
    Tensor sigmaDeviatoric = this.getSigmaDeviatoric();
    double sigmaDeviatoricNorm = Math.sqrt(sigmaDeviatoric.ijdotij(sigmaDeviatoric).getElement(0, 0)); 
    double q = ((IVector) cv.get(SlfepCmVonMisesStggAmorPhaseFieldYin2020.INTERNAL_VARIABLES)).getElement(0);
    double sy = mat.getMaterialValues(VonMises.YIELDING);
    double phi =sigmaDeviatoricNorm + Math.sqrt(2.0 / 3.0) * (q - sy);
    return phi;
  }*/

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
  //alterar - derivada de sigma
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
   * getD2fDsDq.
   * 
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return matrix
   */
  //alterar?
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
//alterar?
  protected IMatrix getD2fDqDs(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    Tensor d2fdqds = new Tensor(4);
    return am.reduceToMatrix(d2fdqds);
  } 

  @Override
  //escrever um novo?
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
   * getJ2.
   * 
   * @param cv cv.
   * @return j2.
   */
  private double getJ2(HashMap<Object, Object> cv) {
    Tensor sig = new Tensor((Tensor) cv.get(SlfepCmVonMises.STRESS_TENSOR));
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
  public double equivalentPlasticStrain(HashMap<Object, Object> cv) {//new
    Tensor plasticStrain = (Tensor) cv.get(SlfepCmVonMises.PLASTIC_STRAIN);
    double barEp = Math.sqrt(2.0 / 3.0) *  Math.sqrt(plasticStrain.ijdotij(plasticStrain).getElement(0, 0));
    return barEp;
  }

  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    IVector aux = new IVector(getNumHardeningInternalVariables());
    previous.put(ElastoPlasticConstitutiveModelFilter.TR_STRAINS, 0.0);
    previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.SIGMA_DEVIATORIC, new Tensor(2));
    previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.TANGENT_CONSTITUTIVE_TENSOR, new Tensor(4));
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

    cv.put(ElastoPlasticConstitutiveModelFilter.TR_STRAINS, 0.0);
    cv.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.SIGMA_DEVIATORIC, new Tensor(2));
    cv.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.TANGENT_CONSTITUTIVE_TENSOR, new Tensor(4));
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
    previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.TR_STRAINS, cv.get(SlfepCmVonMisesStggAmorPhaseFieldYin2020.TR_STRAINS)); 
    previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.SIGMA_DEVIATORIC, cv.get(SlfepCmVonMisesStggAmorPhaseFieldYin2020.SIGMA_DEVIATORIC)); 
    previous.put(SlfepCmVonMisesStggAmorPhaseFieldYin2020.TANGENT_CONSTITUTIVE_TENSOR, cv.get(SlfepCmVonMisesStggAmorPhaseFieldYin2020.TANGENT_CONSTITUTIVE_TENSOR)); 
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