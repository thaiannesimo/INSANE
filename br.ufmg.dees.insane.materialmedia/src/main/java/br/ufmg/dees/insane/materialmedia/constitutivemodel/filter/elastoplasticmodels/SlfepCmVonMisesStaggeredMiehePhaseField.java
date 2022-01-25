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
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.VonMises;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.Hardenable;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.EnergeticDegradationFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldGeneralMaterial;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a ElastoPlastic VonMises constitutive model using phase field to measure the material degradation.
 * Anisotropic phase-field model by Miehe.
 * Staggered solver.
 * @author Livia Ramos
 * @since 08/22/2020
 */
public class SlfepCmVonMisesStaggeredMiehePhaseField extends ElastoPlasticConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;
   
  private int numHardeningInternalVar = 1;

  /** Constructs this Constitutive Model. */
  public SlfepCmVonMisesStaggeredMiehePhaseField() {

  }
  
  @Override
  public Tensor getSigma(Tensor plasticStrain, AnalysisModel am, IVector e, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    //Setting the deformation in map
    cv.put(ElastoPlasticConstitutiveModelFilter.TOTAL_STRAIN_VECTOR, e);
    
    //Getting the constitutive tangent tensor
    Tensor ct = (Tensor) cv.get(ElastoPlasticConstitutiveModelFilter.TANGENT_CONSTITUTIVE_TENSOR);
    
    //Getting the strain components
    Tensor totalStrainTensor = (Tensor) cv.get(ElastoPlasticConstitutiveModelFilter.STRAIN_TENSOR);
    //IMatrix totalStrainMatrix = (IMatrix) cv.get(ElastoPlasticConstitutiveModelFilter.STRAIN_MATRIX);
    //double trace = (Double) cv.get(ElastoPlasticConstitutiveModelFilter.TR_STRAINS);
    //double activeTrace = (Double) cv.get(ElastoPlasticConstitutiveModelFilter.TR_STRAINS);
    
  //Calculating the elastic strain tensor
    Tensor elasticStrainTensor = totalStrainTensor.sub3(plasticStrain);
    IVector elasticStrainVector = new IVector(3);
    elasticStrainVector.setElement(0, elasticStrainTensor.getElement(0, 0)); //doubt
    elasticStrainVector.setElement(1, elasticStrainTensor.getElement(1,1));
    elasticStrainVector.setElement(2, 2.0 * elasticStrainTensor.getElement(1,0));
    IMatrix elasticStrainMatrix = ((PhaseFieldStaggeredAnalysisModel) am).getInternalVariablesTensor(elasticStrainVector, ct); //doubt
    double elasticTrace = elasticStrainTensor.trace();
    cv.put(ElastoPlasticConstitutiveModelFilter.TR_ELASTIC_STRAINS, elasticTrace);
    double activeElasticTrace = elasticStrainVector.getElement(0) + elasticStrainVector.getElement(1); //the third element is an inactive variable
    cv.put(ElastoPlasticConstitutiveModelFilter.ACTIVE_TR_ELASTIC_STRAINS, activeElasticTrace);
    
  //Getting P positive and negative tensors
    Tensor pPos = (Tensor) cv.get(ElastoPlasticConstitutiveModelFilter.P_POSITIVE);
    Tensor pNeg = (Tensor) cv.get(ElastoPlasticConstitutiveModelFilter.P_NEGATIVE);
    
    //Calculating positive and negative deformations
    Tensor defPos = pPos.ijkldotkl(elasticStrainTensor);
    defPos.setValue(3, 3, 0);
    Tensor defNeg = pNeg.ijkldotkl(elasticStrainTensor);
    defNeg.setValue(3, 3, 0);
    
    //Calculating the strain energies
    double elasticity = (Double) mat.getMaterialValues(Material.ELASTICITY);
    double v = (Double) mat.getMaterialValues(Material.POISSON);
    double lambda = elasticity * v / ((1 + v) * (1 - 2 * v));
    double mi = (Double) mat.getShearModulus();
    double psi0Pos = defPos.ijdotij(defPos).getValue() * mi;
    psi0Pos += 0.5 * lambda * this.positiveRampFunction(elasticTrace) * activeElasticTrace;
    cv.put(ElastoPlasticConstitutiveModelFilter.PSI0_POSITIVE, psi0Pos);
    
    double psi0Neg = defNeg.ijdotij(defNeg).getValue() * mi;
    psi0Neg += 0.5 * lambda * -1.0 * this.negativeRampFunction(elasticTrace) * activeElasticTrace;
    cv.put(ElastoPlasticConstitutiveModelFilter.PSI0_NEGATIVE, psi0Neg);
    
    //Updating P positive and negative
    if ((psi0Pos + psi0Neg) > 0) {
    pPos = this.getPPos(elasticStrainMatrix);
    pNeg = this.getPNeg(elasticStrainMatrix);
    cv.put(ElastoPlasticConstitutiveModelFilter.P_POSITIVE, pPos);
    cv.put(ElastoPlasticConstitutiveModelFilter.P_NEGATIVE, pNeg);
    }
    //Calculating stress
    IMatrix identity = new IMatrix(3,3);
    identity.setIdentity();
    Tensor sigma = new Tensor(2);
    Tensor idTensor = new Tensor(2);
    idTensor.setTensor(identity);
    //Including the degradation function in the sigma trial tensor
    EnergeticDegradationFunction g = ((PhaseFieldGeneralMaterial) mat).getG();
    double phi = (Double) cv.get(ElastoPlasticConstitutiveModelFilter.PHI);
    
    sigma.add(pPos.ijkldotkl(elasticStrainTensor));
    sigma.scale(2 * mi);
    sigma.add(idTensor.scale2(lambda * this.heaviside(elasticTrace) * elasticTrace));
    sigma.scale(g.getFunctionValue(phi));
    sigma.add(idTensor.scale2(lambda * this.heaviside(-1 * elasticTrace) * elasticTrace));
    Tensor aux = new Tensor(2);
    aux = pNeg.ijkldotkl(elasticStrainTensor);
    aux.scale(2 * mi);
    sigma.add(aux);

    return sigma;
  }
  
  /**
   * Mounts the positive fourth order tensor P+ from the deformation matrix.
   * @param def Deformation matrix.
   * @return Fourth-order P+ tensor.
   */
  public Tensor getPPos(IMatrix def) {
    IEigenvalueDecomposition r3 = new IEigenvalueDecomposition(def);
    IMatrix values = r3.getD();
    IMatrix vectors = r3.getV();
    Tensor p = new Tensor(4);
    for (int n = 0; n < 3; n++) {
      IVector autovector = vectors.getColumn(n);
      double autovalue = values.getElement(n, n);
      for (int i = 0; i < 3; i++) {
        for (int j = 0; j < 3; j++) {
          for (int k = 0; k < 3; k++) {
            for (int l = 0; l < 3; l++) {
              double value = p.getValue(i + 1, j + 1, k + 1, l + 1) + this.heaviside(autovalue) * autovector.getElement(i) * autovector.getElement(j) * autovector.getElement(k) * autovector.getElement(l);
              p.setValue(i + 1, j + 1, k + 1, l + 1, value);
            }
          }
        }
      }
    }
    return p;
  }

  
  /**
   * Mounts the negative fourth order tensor P- from the deformation matrix.
   * @param def Deformation matrix.
   * @return Fourth-order P- tensor.
   */
  public Tensor getPNeg(IMatrix def) {
    Tensor pPos = this.getPPos(def);
    Tensor pNeg = new Tensor(4);
    pNeg = pNeg.symmetricIdentity();
    pNeg.sub2(pPos);
    return pNeg;
  }
  
  /**
   * Negative ramp function.
   * @param x Double.
   * @return  f(x) = (|x| - x)/2
   */
  public double negativeRampFunction (double x) {
    double value = Math.abs(x) - x;
    return value / 2;
  }
  
  /**
   * Positive ramp function.
   * @param x Double.
   * @return  f(x) = (|x| + x)/2
   */
  public double positiveRampFunction (double x) {
    double value = Math.abs(x) + x;
    return value / 2;
  }

  /**
   * The Heaviside function.
   * @param x Double.
   * @return 0, if x < 0; 0.5, if x = 0; 1.0, if x >0.
   */
  public double heaviside(double x) {
    if (x < 0) {
      return 0;
    } else if (x == 0) {
      return 0.5;
    } else {
      return 1.0;
    }
  }
  
  public double getEffectivePlasticWork(HashMap<Object, Object> cv, Material mat) {
    double j2 = this.getJ2(cv);
    double dGamma = (Double) cv.get(SlfepCmVonMisesStaggeredMiehePhaseField.PLASTIC_MULTIPLIER);
    double s = Math.sqrt(3.0 * j2);
    double dWp = dGamma * s;
    /*if (dWp != 0.0) {
      System.out.println("Plastic work = " + dWp);
    }*/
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
    Tensor sig = new Tensor((Tensor) cv.get(SlfepCmVonMisesStaggeredMiehePhaseField.STRESS_TENSOR));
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
    double alpha = ((IVector) cv.get(SlfepCmVonMisesStaggeredMiehePhaseField.ALPHA)).getElement(0);
    double hsModulus = ((Hardenable) mat).getInelasticModulus(alpha);
    double gPphi = (Double) cv.get(SlfepCmVonMisesStaggeredMiehePhaseField.G_P_PHI);
    double hsModulusModified = hsModulus * gPphi;     
    h.setElement(0, 0, hsModulusModified);    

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
    Tensor sig = new Tensor((Tensor) cv.get(SlfepCmVonMisesStaggeredMiehePhaseField.STRESS_TENSOR));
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
    double q = ((IVector) cv.get(SlfepCmVonMisesStaggeredMiehePhaseField.INTERNAL_VARIABLES)).getElement(0);
    double sy = mat.getMaterialValues(VonMises.YIELDING);
    double gPphi = (Double) cv.get(SlfepCmVonMisesStaggeredMiehePhaseField.G_P_PHI);
    double phi = Math.sqrt(3.0 * j2) + gPphi * q - gPphi * sy;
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
    double dGamma = (Double) cv.get(SlfepCmVonMisesStaggeredMiehePhaseField.PLASTIC_MULTIPLIER);
    IVector fYg = this.getYieldGrad(am, mat, cv, previous);
    fYg.scale(dGamma);

    IVector pPs = am.getActiveInternalVariablesVector(((Tensor) previous.get(SlfepCmVonMisesStaggeredMiehePhaseField.PLASTIC_STRAIN)).getTensor());
    IVector cPs = am.getActiveInternalVariablesVector(((Tensor) cv.get(SlfepCmVonMisesStaggeredMiehePhaseField.PLASTIC_STRAIN)).getTensor());
    cPs = cPs.scale2(-1.0);

    IVector pAlpha = (IVector) previous.get(SlfepCmVonMisesStaggeredMiehePhaseField.ALPHA);
    IVector cAlpha = (IVector) cv.get(SlfepCmVonMisesStaggeredMiehePhaseField.ALPHA);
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
    // authors: Souza Neto; Peric; Owen page 204 /
    IVector fYgIv = new IVector(1);
    double gFi = (Double) cv.get(SlfepCmVonMisesStaggeredMiehePhaseField.G_PHI);//New LIVIA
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
      double alpha = ((IVector) cv.get(SlfepCmVonMisesStaggeredMiehePhaseField.ALPHA)).getElement(0);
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
      double dgamma = ((Double) cv.get(SlfepCmVonMisesStaggeredMiehePhaseField.PLASTIC_MULTIPLIER));
      double g = mat.getShearModulus();
      double j2 = this.getJ2(cv);
      double q = Math.sqrt(3.0 * j2);
      double alpha = ((IVector) cv.get(SlfepCmVonMisesStaggeredMiehePhaseField.ALPHA)).getElement(0);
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

    double dGamma = (Double) cv.get(SlfepCmVonMisesStaggeredMiehePhaseField.PLASTIC_MULTIPLIER);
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
    double dGamma = (Double) cv.get(SlfepCmVonMisesStaggeredMiehePhaseField.PLASTIC_MULTIPLIER);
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
    previous.put(SlfepCmVonMisesPhaseField.TOTAL_STRAIN_VECTOR, new IVector(am.getNumberOfInternalVariables())); 
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.STRESS_TENSOR, new Tensor(2));
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.STRAIN_TENSOR, new Tensor(2));
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.STRAIN_MATRIX, new IMatrix(3,3));
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.PLASTIC_STRAIN, new Tensor(2));
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.INTERNAL_VARIABLES, aux);
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.ALPHA, aux);
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.PLASTIC_MULTIPLIER, 0.0);
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.LOADING_FUNCTION, 0.0);
    double k0 = ((VonMises) mat).getMaterialValues(VonMises.YIELDING);
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.KAPPA, k0);
    
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.TANGENT_CONSTITUTIVE_TENSOR, new Tensor(4));
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.PHI, 0.0);
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.PHI_X, 0.0);
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.PHI_Y, 0.0);
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.DELTA_PHI, 0.0);
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.G_PHI, 1.0);
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.G_P_PHI, 1.0);
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.Y, 0.0);
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.Y_MAX, 0.0);
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.Y_PLASTIC_MAX, 0.0);
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.PSI_0, 0.0);
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.PSI0_POSITIVE, 0.0);
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.PSI0_NEGATIVE, 0.0);
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.P_NEGATIVE, new Tensor(4));
    Tensor symmetric = new Tensor(4);
    symmetric = symmetric.symmetricIdentity();
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.P_POSITIVE, symmetric);
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.TR_STRAINS, 0.0);
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.ACTIVE_TR_STRAINS, 0.0);
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.TR_ELASTIC_STRAINS, 0.0);
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.ACTIVE_TR_ELASTIC_STRAINS, 0.0);
    
    cv.put(SlfepCmVonMisesStaggeredMiehePhaseField.TANGENT_CONSTITUTIVE_TENSOR, new Tensor(4));
    cv.put(SlfepCmVonMisesPhaseField.TOTAL_STRAIN_VECTOR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(SlfepCmVonMisesStaggeredMiehePhaseField.STRESS_TENSOR, new Tensor(2));
    cv.put(SlfepCmVonMisesStaggeredMiehePhaseField.STRAIN_TENSOR, new Tensor(2));
    cv.put(SlfepCmVonMisesStaggeredMiehePhaseField.STRAIN_MATRIX, new IMatrix(3,3));
    cv.put(SlfepCmVonMisesStaggeredMiehePhaseField.PLASTIC_STRAIN, new Tensor(2));
    cv.put(SlfepCmVonMisesStaggeredMiehePhaseField.INTERNAL_VARIABLES, aux);
    cv.put(SlfepCmVonMisesStaggeredMiehePhaseField.ALPHA, aux);
    cv.put(SlfepCmVonMisesStaggeredMiehePhaseField.PLASTIC_MULTIPLIER, 0.0);
    cv.put(SlfepCmVonMisesStaggeredMiehePhaseField.LOADING_FUNCTION, 0.0);
    cv.put(SlfepCmVonMisesStaggeredMiehePhaseField.KAPPA, k0);
    
    cv.put(SlfepCmVonMisesStaggeredMiehePhaseField.PHI_X, 0.0);
    cv.put(SlfepCmVonMisesStaggeredMiehePhaseField.PHI_Y, 0.0);
    cv.put(SlfepCmVonMisesStaggeredMiehePhaseField.PHI, 0.0);
    cv.put(SlfepCmVonMisesStaggeredMiehePhaseField.DELTA_PHI, 0.0);
    cv.put(SlfepCmVonMisesStaggeredMiehePhaseField.G_PHI, 1.0);
    cv.put(SlfepCmVonMisesStaggeredMiehePhaseField.G_P_PHI, 1.0);
    cv.put(SlfepCmVonMisesStaggeredMiehePhaseField.Y, 0.0);
    cv.put(SlfepCmVonMisesStaggeredMiehePhaseField.Y_MAX, 0.0);
    cv.put(SlfepCmVonMisesStaggeredMiehePhaseField.Y_PLASTIC_MAX, 0.0);
    cv.put(SlfepCmVonMisesStaggeredMiehePhaseField.PSI_0, 0.0);
    cv.put(SlfepCmVonMisesStaggeredMiehePhaseField.PSI0_POSITIVE, 0.0);
    cv.put(SlfepCmVonMisesStaggeredMiehePhaseField.PSI0_NEGATIVE, 0.0);
    cv.put(SlfepCmVonMisesStaggeredMiehePhaseField.P_NEGATIVE, new Tensor(4));
    cv.put(SlfepCmVonMisesStaggeredMiehePhaseField.P_POSITIVE, symmetric);
    cv.put(SlfepCmVonMisesStaggeredMiehePhaseField.TR_STRAINS, 0.0);
    cv.put(SlfepCmVonMisesStaggeredMiehePhaseField.ACTIVE_TR_STRAINS, 0.0);
    cv.put(SlfepCmVonMisesStaggeredMiehePhaseField.TR_ELASTIC_STRAINS, 0.0);
    cv.put(SlfepCmVonMisesStaggeredMiehePhaseField.ACTIVE_TR_ELASTIC_STRAINS, 0.0);


    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.PHI, cv.get(SlfepCmVonMisesStaggeredMiehePhaseField.PHI_X)); 
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.PHI_X, cv.get(SlfepCmVonMisesStaggeredMiehePhaseField.PHI_Y)); 
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.PHI_Y, cv.get(SlfepCmVonMisesStaggeredMiehePhaseField.PHI)); 
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.G_PHI, cv.get(SlfepCmVonMisesStaggeredMiehePhaseField.G_PHI)); 
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.G_P_PHI, cv.get(SlfepCmVonMisesStaggeredMiehePhaseField.G_P_PHI)); 
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.Y_MAX, cv.get(SlfepCmVonMisesStaggeredMiehePhaseField.Y_MAX));
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.Y_PLASTIC_MAX, cv.get(SlfepCmVonMisesStaggeredMiehePhaseField.Y_PLASTIC_MAX));
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.PSI_0, cv.get(SlfepCmVonMisesStaggeredMiehePhaseField.PSI_0));
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.Y, cv.get(SlfepCmVonMisesStaggeredMiehePhaseField.Y));
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.LOADING_FUNCTION, cv.get(SlfepCmVonMisesStaggeredMiehePhaseField.LOADING_FUNCTION));
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.KAPPA, cv.get(SlfepCmVonMisesStaggeredMiehePhaseField.KAPPA));
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.PLASTIC_MULTIPLIER, cv.get(SlfepCmVonMisesStaggeredMiehePhaseField.PLASTIC_MULTIPLIER));
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.ALPHA, cv.get(SlfepCmVonMisesStaggeredMiehePhaseField.ALPHA));
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.INTERNAL_VARIABLES, cv.get(SlfepCmVonMisesStaggeredMiehePhaseField.INTERNAL_VARIABLES));
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.PLASTIC_STRAIN, new Tensor((Tensor) cv.get(SlfepCmVonMisesStaggeredMiehePhaseField.PLASTIC_STRAIN)));
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.STRESS_TENSOR, new Tensor((Tensor) cv.get(SlfepCmVonMisesStaggeredMiehePhaseField.STRESS_TENSOR)));
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.STRAIN_TENSOR, new Tensor((Tensor) cv.get(SlfepCmVonMisesStaggeredMiehePhaseField.STRAIN_TENSOR)));
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.STRAIN_MATRIX, new IMatrix((IMatrix) cv.get(SlfepCmVonMisesStaggeredMiehePhaseField.STRAIN_MATRIX)));
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.TOTAL_STRAIN_VECTOR, new IVector((IVector) cv.get(SlfepCmVonMisesStaggeredMiehePhaseField.TOTAL_STRAIN_VECTOR)));
    
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.P_NEGATIVE, cv.get(SlfepCmVonMisesStaggeredMiehePhaseField.P_NEGATIVE));
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.P_POSITIVE, cv.get(SlfepCmVonMisesStaggeredMiehePhaseField.P_POSITIVE));
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.PSI0_NEGATIVE, cv.get(SlfepCmVonMisesStaggeredMiehePhaseField.PSI0_NEGATIVE));
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.PSI0_POSITIVE, cv.get(SlfepCmVonMisesStaggeredMiehePhaseField.PSI0_POSITIVE));
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.TR_STRAINS, cv.get(SlfepCmVonMisesStaggeredMiehePhaseField.TR_STRAINS));
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.TR_ELASTIC_STRAINS, cv.get(SlfepCmVonMisesStaggeredMiehePhaseField.TR_ELASTIC_STRAINS));
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.ACTIVE_TR_STRAINS, cv.get(SlfepCmVonMisesStaggeredMiehePhaseField.ACTIVE_TR_STRAINS));
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.ACTIVE_TR_ELASTIC_STRAINS, cv.get(SlfepCmVonMisesStaggeredMiehePhaseField.ACTIVE_TR_ELASTIC_STRAINS));
    previous.put(SlfepCmVonMisesStaggeredMiehePhaseField.TANGENT_CONSTITUTIVE_TENSOR, cv.get(SlfepCmVonMisesStaggeredMiehePhaseField.TANGENT_CONSTITUTIVE_TENSOR));

  }

}