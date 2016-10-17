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
import br.ufmg.dees.insane.materialMedia.material.LemaitreMaterial;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.inelasticlaw.Hardenable;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents the Lemaitre's Elastoplastic Damage Constitutive Model
 * (1985). The implementation is based on the paper "Aspects of ductile fracture
 * and adaptive mesh refinement in damaged elasto-plastic materials" (Vaz Jr and
 * Owen, 2001). The papers "A continuous damage mechanics model for ductile
 * fracture" and "Coupled elasto-plasticity and damage constitutive equations"
 * (Lemaitre 1985a,b) are used. The Section 6.14 - "Isotropic and Anisotropic
 * Damage Law of Evolution" (Lemaitre and Desmorat, 2001) - of the "Handbook of
 * Materials Behavior Models" presents the Lemaitre's parameters r and s to
 * concrete. The paper "An one-dimensional implementation of a coupled
 * elasto-plastic model for ductile damage" (Esmaeili and �chsner, 2011)
 * presents the matrix scheme and the Newton-Raphson iteration.
 * 
 * @author Anelize Borges Monteiro, Samuel Silva Penna, Roque Pitangueira
 * @since 24/12/2012; last modified 10/02/2013
 */
public class SLFEPCMLemaitre extends ElastoPlasticConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;
  private int numHardeningInternalVar = 1;

  public static final String SCALAR_DAMAGE = "SCALAR_DAMAGE";
  public static final String TOTAL_STRAIN_VECTOR = "TOTAL_STRAIN_VECTOR";
  public static final String PLASTIC_MULTIPLIER = "PLASTIC_MULTIPLIER";
  public static final String PLASTIC_STRAIN = "PLASTIC_STRAIN";
  public static final String STRESS_TENSOR = "STRESS_TENSOR";
  public static final String INTERNAL_VARIABLES = "INTERNAL_VARIABLES";
  public static final String LOADING_FUNCTION = "LOADING_FUNCTION";
  public static final String ALPHA = "ALPHA";

  /** The tolerance used to verify plastification. */
  private final double tol = 0.00000001;
  /** The number maximum of iteractions. */
  private final int maxIte = 1000;
  private boolean convNR = false;

  /** Constructs this Constitutive Model. */
  public SLFEPCMLemaitre() {
    this.setSymmetrized(true);

  }

  // .....................................................
  // RETURN MAPPING ALGORITHM (Vaz Jr. and Ower, 2001)
  // .....................................................
  // Box 1. Stress update algorithm for damaged materials
  /**
   * @param e Strain
   * @param am Analysis Model
   * @param mat Material
   * @param cv Constitutive Variables
   * @param previous Previous Variables
   * @throws ReturnNotAchieved exception.
   */
  public void returnMapping(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) throws ReturnNotAchieved {

    Tensor totalStrain = new Tensor(2);
    totalStrain.setTensor(am.getActiveInternalVariablesTensor(e));

    // Initializing the variables
    double previousD = ((Double) previous.get(SLFEPCMLemaitre.SCALAR_DAMAGE));
    double alpha = ((Double) previous.get(SLFEPCMLemaitre.ALPHA));
    Tensor plasticStrain = ((Tensor) previous.get(SLFEPCMLemaitre.PLASTIC_STRAIN));

    // (i) ELASTIC PREDICTOR. Given the strain and the state variables at tn,
    // evaluate the elastic trial state

    // Evaluate the elastic trial state
    Tensor elasticStrain = totalStrain.sub3(plasticStrain);
    Tensor elasticTensor = this.getElasticTensor(am, mat, cv);
    Tensor sigmaE = (elasticTensor.scale2(1.0 - previousD)).ijklDOTkl(elasticStrain); // Equation
                                                                                      // (14)
    cv.put(SLFEPCMLemaitre.STRESS_TENSOR, sigmaE);

    // Check plastic consistency condition
    // Yielding condition
    double tr = sigmaE.getValue(1, 1) + sigmaE.getValue(2, 2) + sigmaE.getValue(3, 3);
    Tensor vol = new Tensor(2);
    vol.setValue(1, 1, (1.0 / 3.0) * tr);
    vol.setValue(2, 2, (1.0 / 3.0) * tr);
    vol.setValue(3, 3, (1.0 / 3.0) * tr);
    Tensor dev = sigmaE.sub3(vol);
    Tensor dev2 = dev.ijDOTij(dev);
    double dev3 = dev2.getValue(1, 1);
    double j2 = Math.sqrt(dev3) * (Math.sqrt(3.0 / 2.0));

    // double h = mat.getMaterialValues(LemaitreMaterial.HARDENING_MODULUS);
    double h = ((Hardenable) mat).getInelasticModulus(alpha);
    double q = alpha * h;
    cv.put(SLFEPCMLemaitre.INTERNAL_VARIABLES, q);
    double s0 = mat.getMaterialValues(LemaitreMaterial.YIELDING);
    double f = (j2 / (1.0 - previousD)) - (s0 + q);
    cv.put(SLFEPCMLemaitre.LOADING_FUNCTION, f);
    if (f <= 0.00000001) {
    } else {

      // (ii). PLASTIC CORRECTOR (return mapping). Solve the system for
      // dGamma_n+1 and D_n+1 using the Newton-Raphson method. Use
      // "algorithmNewtonRaphson" - Box 2
      this.algorithmNewtonRaphson(elasticStrain, am, mat, cv, previous); // Plastic
                                                                         // state

      // (iii). FINAL STATE. Update the state variables and the consistency
      // parameters.
      double dnAlg = ((Double) cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE));
      double dGammaAlg = ((Double) cv.get(SLFEPCMLemaitre.PLASTIC_MULTIPLIER));

      // Update plastic strain tensor
      Tensor sigmaTrial = ((Tensor) cv.get(SLFEPCMLemaitre.STRESS_TENSOR));
      double trTrial = sigmaTrial.getValue(1, 1) + sigmaTrial.getValue(2, 2) + sigmaTrial.getValue(3, 3);
      Tensor volumetricTrial = new Tensor(2);
      volumetricTrial.setValue(1, 1, (1.0 / 3.0) * trTrial);
      volumetricTrial.setValue(2, 2, (1.0 / 3.0) * trTrial);
      volumetricTrial.setValue(3, 3, (1.0 / 3.0) * trTrial);
      Tensor deviatorTrial = sigmaTrial.sub3(volumetricTrial);
      Tensor modDevTrial = deviatorTrial.ijDOTij(deviatorTrial);
      double modDeviatorTrial = modDevTrial.getValue(1, 1);

      Tensor nRadialReturnTrial = deviatorTrial.scale2(1.0 / Math.sqrt(modDeviatorTrial)); // Equation
                                                                                           // (20)
                                                                                           // T_n+1

      Tensor plasticStrainINC = nRadialReturnTrial.scale2(Math.sqrt(3.0 / 2.0) * (dGammaAlg / (1.0 - dnAlg)));
      Tensor aux = plasticStrain.add2(plasticStrainINC);
      cv.put(SLFEPCMLemaitre.PLASTIC_STRAIN, aux);

      // Stress tensor
      double shear = ((LemaitreMaterial) mat).getShearModulus();
      Tensor tIntermStress = (this.getElasticTensor(am, mat, cv).scale2(1.0 - dnAlg)).ijklDOTkl(elasticStrain);

      double aux1 = Math.sqrt(3.0 / 2.0) * 2.0 * shear * dGammaAlg * (1.0 - dnAlg);
      Tensor nFlowDirectionTrial = nRadialReturnTrial.scale2(1.0 / (1.0 - dnAlg)); // Equation
                                                                                   // (19)
      Tensor aux2 = nFlowDirectionTrial.scale2(aux1);
      Tensor sigmaFinal = tIntermStress.sub3(aux2); // Equation (18)
      cv.put(SLFEPCMLemaitre.STRESS_TENSOR, sigmaFinal);

      // System.out.println(sigmaFinal);
    }

  }

  // .....................................................
  // NEWTON-RAPHSON ALGORITHM (Vaz Jr. and Ower, 2001)
  // .....................................................
  // Box 2. Computation of the consistency parameter and damage variable.
  /**
   * @param elasticStrain e
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @throws ReturnNotAchieved e
   */
  public void algorithmNewtonRaphson(Tensor elasticStrain, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) throws ReturnNotAchieved {

    // (i) INITIALIZING THE VARIABLES
    int i = 0;
    double dGamma = 0.0;
    double d = ((Double) previous.get(SLFEPCMLemaitre.SCALAR_DAMAGE)); // D_i+1
                                                                       // -
                                                                       // unknown
    double dn = ((Double) previous.get(SLFEPCMLemaitre.SCALAR_DAMAGE)); // D_n -
                                                                        // trial
    double alpha = ((Double) previous.get(SLFEPCMLemaitre.ALPHA));
    double q = 0.0;
    do {
      // (ii) COMPUTE THE RESIDUAL FUNCTIONS X and Z

      // Stress tensor T^ (intermediate stress tensor)
      Tensor tIntermediate = (this.getElasticTensor(am, mat, cv).scale2(1.0 - d)).ijklDOTkl(elasticStrain);

      // J2^ (intermediate J2)
      double tr = tIntermediate.getValue(1, 1) + tIntermediate.getValue(2, 2) + tIntermediate.getValue(3, 3);
      Tensor volInt = new Tensor(2);
      volInt.setValue(1, 1, (1.0 / 3.0) * tr);
      volInt.setValue(2, 2, (1.0 / 3.0) * tr);
      volInt.setValue(3, 3, (1.0 / 3.0) * tr);
      Tensor devInt = tIntermediate.sub3(volInt);
      Tensor dev2Int = devInt.ijDOTij(devInt);
      double dev3Int = dev2Int.getValue(1, 1);
      double j2Intermediate = Math.sqrt((3.0 / 2.0) * dev3Int);

      // Stress tensor TRIAL - vindo do preditor el�stico. � chamada a tens�o de
      // tentativa dessa fase do algoritmo.
      Tensor sigmaE = ((Tensor) cv.get(SLFEPCMLemaitre.STRESS_TENSOR));
      double tra = sigmaE.getValue(1, 1) + sigmaE.getValue(2, 2) + sigmaE.getValue(3, 3);
      Tensor volTrial = new Tensor(2);
      volTrial.setValue(1, 1, (1.0 / 3.0) * tra);
      volTrial.setValue(2, 2, (1.0 / 3.0) * tra);
      volTrial.setValue(3, 3, (1.0 / 3.0) * tra);
      double thTrial = (1.0 / 3.0) * tra;

      // Stress tensor T
      double shear = ((LemaitreMaterial) mat).getShearModulus();
      // Tensor tAlgorithm = (tIntermediate.scale2(1.0 - (3.0 * shear /
      // j2Intermediate))).add2(volTrial.scale2(3.0 * shear / j2Intermediate));

      // J2 de T
      // double tr2 = tAlgorithm.getValue(1, 1) + tAlgorithm.getValue(2, 2) +
      // tAlgorithm.getValue(3, 3);
      // Tensor volAlgorithm = new Tensor(2);
      // volAlgorithm.setValue(1, 1, (1.0 / 3.0) * tr2);
      // volAlgorithm.setValue(2, 2, (1.0 / 3.0) * tr2);
      // volAlgorithm.setValue(3, 3, (1.0 / 3.0) * tr2);
      // Tensor devT = tAlgorithm.sub3(volAlgorithm);
      // Tensor dev2T = devT.ijDOTij(devT);
      // double dev3T = dev2T.getValue(1, 1);
      // double j2Algorithm = Math.sqrt((3.0 / 2.0) * dev3T);

      // Y for�a termodin�mica acoplada ao dano
      // Y segundo Souza Neto (equa��o 12.15a)
      // Tensor complianceTensor = this.getComplianceTensor(am, mat, cv);
      // double aux = 1.0 / (1.0 - d);
      // double y = Math.pow(aux, 2) * ((1.0 / 2.0)) *
      // (sigmaE.ijDOTij(complianceTensor.ijklDOTkl(sigmaE))).getElement(0, 0);

      // Y segundo Vaz Jr
      double el = mat.getMaterialValues(Material.ELASTICITY);
      double ni = mat.getMaterialValues(LemaitreMaterial.POISSON);
      double v1 = Math.pow(j2Intermediate, 2) / (2.0 * el * Math.pow((1.0 - d), 2)); // j2Algorithm
                                                                                     // j2Intermediate
      double v2 = 0.0;
      if (j2Intermediate != 0) {
        v2 = Math.pow((thTrial / j2Intermediate), 2);
      } else {
        v2 = 0.0;
      }
      double v3 = ((2.0 / 3.0) * (1.0 + ni)) + (3.0 * (1.0 - (2.0 * ni)) * v2);
      double y = v1 * v3;

      // Residual damage function (rZ) - equa��o para D - diretamente da lei de
      // dano (7) usando o m�todo de Euler
      double r = mat.getMaterialValues(LemaitreMaterial.CONSTANT_R);
      double s = mat.getMaterialValues(LemaitreMaterial.CONSTANT_S);
      double v4 = dGamma / (1.0 - d);
      double v5 = Math.pow(y / r, s);
      double residualZ = (d - dn) - (v4 * v5);

      // Residual loading function (rX) - equa��o para dGamma - obtida
      // combinando a yield function e as tens�es da eq. (18)
      double h = ((Hardenable) mat).getInelasticModulus(alpha);
      q = alpha * h;
      double s0 = mat.getMaterialValues(LemaitreMaterial.YIELDING);
      double residualX = (j2Intermediate / (1.0 - d)) - (s0 + q) - ((3.0 * shear * dGamma) / (1.0 - d));

      // Norma dos res�duos
      double normRZ = Math.sqrt(residualZ * residualZ);
      double normRX = Math.sqrt(residualX * residualX);

      if (normRZ <= tol && normRX <= tol) {
        convNR = true; // the process has achieved the convergence,
        break; // it is stopped and the values computed (dGamma and D) are the
               // correct variables and they'll be used in the Box 1 above.
      } else {
        convNR = false; // continue the process
      }
      if (i > maxIte) {
        convNR = false;
        throw new ReturnNotAchieved(" Newton Raphson ");
      }

      // (iii) COMPUTATING THE DERIVATIVES AND THE JACOBIAN INVERSE

      // First partial derivative of Z with respect to dGamma
      double aux1 = -(1.0 / (1.0 - d));
      double aux2 = Math.pow(y / r, s);
      double dzdgamma = (aux1) * (aux2);

      // First partial derivative of Z with respect to D
      double aux3 = 1.0 + (2.0 * s);
      double aux4 = Math.pow((1.0 - d), 2);
      double aux5 = aux3 / aux4;
      double aux6 = Math.pow(y / r, s);
      double dzdD = 1.0 - (aux5 * dGamma * aux6);

      // First partial derivative of X with respect to dGamma
      double dxdgamma = -(h + (3.0 * shear / (1.0 - d)));

      // First partial derivative of X with respect to D
      double aux7 = 1.0 / Math.pow((1.0 - d), 2);
      double aux8 = ((1.0 - d) * h) + (3.0 * shear);
      double aux9 = j2Intermediate - (dGamma * aux8);
      double dxdD = aux7 * aux9;

      // Inverse of Jacobian Matrix of the residual functions
      double detJ = (dxdgamma * dzdD) - (dxdD * dzdgamma);
      IMatrix jacobianInverse = new IMatrix(2, 2);
      jacobianInverse.setElement(0, 0, dzdD / (-detJ));
      jacobianInverse.setElement(0, 1, -dxdD / (-detJ));
      jacobianInverse.setElement(1, 0, -dzdgamma / (-detJ));
      jacobianInverse.setElement(1, 1, dxdgamma / (-detJ));

      // (iv) PERFORMIG NEWTON-RAPHSON ITERATION: COMPUTING THE INCREMENTOF
      // dGamma and D

      double d2Gamma = ((jacobianInverse.getElement(0, 0) * residualX)
          + (jacobianInverse.getElement(0, 1) * residualZ));
      double d2D = ((jacobianInverse.getElement(1, 0) * residualX) + (jacobianInverse.getElement(1, 1) * residualZ));

      // (v) COMPUTATING THE PLASTIC MULTIPLIER AND THE DAMAGE VARIABLE (dGamma
      // and D)

      // Plastic multiplier
      dGamma += d2Gamma;

      // Alpha
      alpha += d2Gamma;

      // Scalar damage
      d += d2D;

      cv.put(SLFEPCMLemaitre.PLASTIC_MULTIPLIER, dGamma);
      cv.put(SLFEPCMLemaitre.SCALAR_DAMAGE, d);
      cv.put(SLFEPCMLemaitre.ALPHA, alpha);

      i++;
    } while (!convNR);

    double[] dv = new double[1];
    dv[0] = d;
    IVector dam = new IVector(dv);
    cv.put(Degeneration.DAMAGE_VALUES, dam);

    double[] intvar = new double[3];
    intvar[0] = alpha;
    intvar[1] = q;
    intvar[2] = dGamma;
    IVector aux = new IVector(intvar);
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, aux);

    // System.out.println(dGamma);

    System.out.println(d);

    // END OF THE NEWTON-RAPHSON ALGORITHM
  }

  // ...................................................
  // RETURN MAPPING ALGORITHM'S METHODS
  // ...................................................
  // Inelastic potential stress based m. See the equations (3.78), (3.94) and
  // (3.143) (Penna, 2011) and the equation (2.71) (Monteiro, 2012)
  // 09/01/2013
  /**
   * @param am Analysis model
   * @param mat Material
   * @param cv Constitutive variables
   * @return m It returns the inelastic potential stress based.
   */
  public Tensor getStressBasedInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    // C�lculo do j2
    Tensor stressTensor = ((Tensor) cv.get(SLFEPCMLemaitre.STRESS_TENSOR));
    double tr = stressTensor.getValue(1, 1) + stressTensor.getValue(2, 2) + stressTensor.getValue(3, 3);
    Tensor vol = new Tensor(2);
    vol.setValue(1, 1, (1.0 / 3.0) * tr);
    vol.setValue(2, 2, (1.0 / 3.0) * tr);
    vol.setValue(3, 3, (1.0 / 3.0) * tr);
    double tra = (1.0 / 3.0) * tr;
    Tensor dev = stressTensor.sub3(vol);
    Tensor dev2 = dev.ijDOTij(dev);
    double dev3 = dev2.getValue(1, 1);
    double j2 = Math.sqrt((3.0 / 2.0) * dev3);

    // C�lculo de y
    // Y segundo Vaz Jr
    double elasticity = mat.getMaterialValues(Material.ELASTICITY);
    double ni = mat.getMaterialValues(LemaitreMaterial.POISSON);
    double d = ((Double) cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE));
    double v1 = Math.pow(j2, 2) / (2.0 * elasticity * Math.pow((1.0 - d), 2));
    double v2 = 0.0;
    if (j2 != 0) {
      v2 = Math.pow((tra / j2), 2);
    } else {
      v2 = 0.0;
    }
    double v3 = ((2.0 / 3.0) * (1.0 + ni)) + (3.0 * (1.0 - (2.0 * ni)) * v2);
    double y = v1 * v3;

    // Y segundo Souza Neto (equa��o 12.15a)
    // Tensor complianceTensor = this.getComplianceTensor(am, mat, cv);
    // double aux = 1.0 / (1.0 - d);
    // double y = Math.pow(aux, 2) * ((1.0 / 2.0)) *
    // (stressTensor.ijDOTij(complianceTensor.ijklDOTkl(stressTensor))).getElement(0,
    // 0);

    // C�lculo de m
    Tensor complianceTensor = this.getComplianceTensor(am, mat, cv);
    double r = mat.getMaterialValues(LemaitreMaterial.CONSTANT_R);
    double s = mat.getMaterialValues(LemaitreMaterial.CONSTANT_S);
    double v4 = 1.0 / (1.0 - d);
    double v5 = v4 * Math.pow(y / r, s);
    Tensor m = new Tensor(complianceTensor);
    return m.ijklDOTkl(stressTensor).scale(v5);
  }

  // Inelastic potential strain based mb. See the equation (3.69a) (Penna, 2011)
  // 20/07/2012
  /**
   * @param am Analysis model
   * @param mat Material
   * @param cv Constitutive variables
   * @return mb It returns the inelastic potential strain based.
   */
  @Override
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticTensor = this.getElasticTensor(am, mat, cv);
    Tensor mb = new Tensor(elasticTensor);
    mb.scale(-1.0);
    return mb.ijklDOTkl(this.getStressBasedInelasticPotential(am, mat, cv));
  }

  // Loading function potential stress based n. See the equation (2.73)
  // (Monteiro, 2012)
  // 09/01/2013
  /**
   * @param am Analysis model
   * @param mat Material
   * @param cv Constitutive variables
   * @return n It returns the loading function potential stress based.
   */
  public Tensor getStressBasedLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor sig = ((Tensor) cv.get(SLFEPCMLemaitre.STRESS_TENSOR));
    double d = ((Double) cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE));
    double trSig = sig.getValue(1, 1) + sig.getValue(2, 2) + sig.getValue(3, 3);
    Tensor volum = new Tensor(2);
    volum.getTensor().setIdentity();
    volum.scale(-(1.0 / 3.0) * trSig);
    Tensor dev = sig.add2(volum); // dev[T]
    double normDev = Math.sqrt(dev.ijDOTij(dev).getValue(1, 1)); // ||dev[T]||
    Tensor nN = dev.scale2(1.0 / normDev); // equa��o (20)
    Tensor n = nN.scale2(1.0 / (1.0 - d));
    return n.scale2(Math.sqrt(3.0 / 2.0)); // verificar
  }

  // Loading function potential strain based nb. See the equation (3.69c)
  // (Penna, 2011)
  // 09/01/2013
  /**
   * @param am Analysis model
   * @param mat Material
   * @param cv Constitutive variables
   * @return nb It returns the loading function potential strain based.
   */
  @Override
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor nb = new Tensor(2);
    nb = this.getElasticTensor(am, mat, cv).ijklDOTkl(this.getStressBasedLoadingFunctionPotential(am, mat, cv));
    return nb;
  }

  // Hardening/softening potential H
  // 05/09/2012
  /** {@inheritDoc} */
  @Override
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor m = this.getStressBasedInelasticPotential(am, mat, cv);
    Tensor n = this.getStressBasedLoadingFunctionPotential(am, mat, cv);
    Tensor elasticTensor = this.getElasticTensor(am, mat, cv);

    // System.out.println(m);
    // System.out.println(n);

    Tensor dH = n.ijDOTij(elasticTensor.ijklDOTkl(m));

    Tensor h = new Tensor(0); // h = 1 / h
    double alpha = ((Double) cv.get(SLFEPCMVonMises.ALPHA));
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
   * {@inheritDoc}
   * 
   * @throws Exception
   */
  @Override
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
  @Override
  public int getNumberOfPreviousVariables() {
    return 20;
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfVariables() {
    return 20;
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
  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    previous.put(SLFEPCMLemaitre.TOTAL_STRAIN_VECTOR, new IVector(am.getNumberOfInternalVariables()));
    previous.put(SLFEPCMLemaitre.STRESS_TENSOR, new Tensor(2));
    previous.put(SLFEPCMLemaitre.PLASTIC_STRAIN, new Tensor(2));
    previous.put(SLFEPCMLemaitre.INTERNAL_VARIABLES, new Double(0.0));
    previous.put(SLFEPCMLemaitre.PLASTIC_MULTIPLIER, 0.0);
    previous.put(SLFEPCMLemaitre.LOADING_FUNCTION, new Double(0.0));
    previous.put(SLFEPCMLemaitre.SCALAR_DAMAGE, new Double(0.0));
    double k0 = ((LemaitreMaterial) mat).getMaterialValues(LemaitreMaterial.YIELDING);
    previous.put(SLFEPCMLemaitre.KAPPA, k0);
    previous.put(SLFEPCMLemaitre.ALPHA, 0.0);

    cv.put(SLFEPCMLemaitre.TOTAL_STRAIN_VECTOR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(SLFEPCMLemaitre.STRESS_TENSOR, new Tensor(2));
    cv.put(SLFEPCMLemaitre.PLASTIC_STRAIN, new Tensor(2));
    cv.put(SLFEPCMLemaitre.INTERNAL_VARIABLES, new Double(0.0));
    cv.put(SLFEPCMLemaitre.PLASTIC_MULTIPLIER, 0.0);
    cv.put(SLFEPCMLemaitre.LOADING_FUNCTION, new Double(0.0));
    cv.put(SLFEPCMLemaitre.SCALAR_DAMAGE, new Double(0.0));
    cv.put(SLFEPCMLemaitre.KAPPA, k0);
    cv.put(SLFEPCMLemaitre.ALPHA, 0.0);

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.DAMAGE_VALUES, new IVector(1));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));

  }

  /** {@inheritDoc} */
  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SLFEPCMLemaitre.TOTAL_STRAIN_VECTOR,
        new IVector((IVector) cv.get(SLFEPCMLemaitre.TOTAL_STRAIN_VECTOR)));
    previous.put(SLFEPCMLemaitre.STRESS_TENSOR, new Tensor((Tensor) cv.get(SLFEPCMLemaitre.STRESS_TENSOR)));
    previous.put(SLFEPCMLemaitre.PLASTIC_STRAIN, new Tensor((Tensor) cv.get(SLFEPCMLemaitre.PLASTIC_STRAIN)));
    previous.put(SLFEPCMLemaitre.INTERNAL_VARIABLES, cv.get(SLFEPCMLemaitre.INTERNAL_VARIABLES));
    previous.put(SLFEPCMLemaitre.PLASTIC_MULTIPLIER, cv.get(SLFEPCMLemaitre.PLASTIC_MULTIPLIER));
    previous.put(SLFEPCMLemaitre.LOADING_FUNCTION, cv.get(SLFEPCMLemaitre.LOADING_FUNCTION));
    previous.put(SLFEPCMLemaitre.SCALAR_DAMAGE, cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE));
    previous.put(SLFEPCMLemaitre.KAPPA, cv.get(SLFEPCMLemaitre.KAPPA));
    previous.put(SLFEPCMLemaitre.ALPHA, cv.get(SLFEPCMLemaitre.ALPHA));
  }

  @Override
  public double getLoadingFunction(AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    return 0;
  }

  /**
   * @param am am
   * @param mat mat
   * @param alpha alpha
   * @param cv cv
   * @return the vector of internal variables.
   */
  public IVector getInternalVariables(AnalysisModel am, Material mat, IVector alpha, HashMap<Object, Object> cv) {
    return null;
  }

  @Override
  public IVector getResidualPlasticFlow(AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    return null;
  }

  @Override
  public IVector getYieldGrad(AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    return null;
  }

  @Override
  public IMatrix getModuliTangentConsistent(AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    return null;
  }

  @Override
  public IMatrix getHeissianMatrix(IMatrix d, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    return null;
  }

  @Override
  public IMatrix getOperator(IMatrix d, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    return null;
  }

  @Override
  public IVector getInternalVariblesIncrements(IVector vector, AnalysisModel am) {
    return null;
  }

  @Override
  public Tensor getPlasticStrainsIncrements(IVector vector, AnalysisModel am) {
    return null;
  }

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
