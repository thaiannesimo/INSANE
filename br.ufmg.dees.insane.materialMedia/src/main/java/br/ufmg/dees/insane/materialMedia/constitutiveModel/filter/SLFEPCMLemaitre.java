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
package br.ufmg.dees.insane.materialMedia.constitutiveModel.filter;

import java.io.Serializable;
import java.util.HashMap;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.material.LemaitreMaterial;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * This class represents the Lemaitre's Elastoplastic Damage Constitutive Model (1985). 
 * The implementation is based on the paper "Aspects of ductile fracture and adaptive mesh refinement in damaged elasto-plastic materials" (Vaz Jr and Owen, 2001) presents the matrix scheme and the Newton-Raphson iteration.
 * The papers "A continuous damage mechanics model for ductile fracture" and "Coupled elasto-plasticity and damage constitutive equations" (Lemaitre 1985 a,b) are used.
 * The Section 6.14 - Isotropic and Anisotropic Damage Law of Evolution (Lemaitre and Desmorat, 2001) - of the Handbook of Materials Behavior Models presents the  Lemaitre's parameters r and s to concrete.
 * The paper "An one-dimensional implementation of a coupled elasto-plastic model for ductile damage" (Esmaeili and Öchsner, 2011) presents the matrix scheme and the Newton-Raphson iteration.
 * @author Anelize Borges Monteiro, Samuel Silva Penna, Roque Pitangueira
 * @since 24/12/2012; last modified 01/01/2013
 */
public class SLFEPCMLemaitre extends ElastoPlasticConstitutiveModelFilter implements Serializable {

	private static final long serialVersionUID = 1L;

	public static final String SCALAR_DAMAGE = "SCALAR_DAMAGE";
	public static final String TOTAL_STRAIN_VECTOR = "TOTAL_STRAIN_VECTOR";
	private int numHardeningInternalVar = 1; 

	/** The tolerance used to verify plastification. */
	private final double tol = 1.0E-15;
	/** The number maximum of iteractions. */
	private final int maxIte = 1000;
	private boolean conv = false;

	/** Constructs this Constitutive Model. */
	public SLFEPCMLemaitre() {

	}

	//.....................................................
	//   RETURN MAPPING ALGORITHM (Vaz Jr. and Ower, 2001) 
	//.....................................................
	// Box 1. Stress update algorithm for damaged materials
	/**
	 * @param e Strain
	 * @param am Analysis Model
	 * @param mat Material
	 * @param cv Constitutive Variables
	 * @param previous Previous Variables
	 * @throws ReturnNotAchieved exception.
	 */
	public void returnMapping(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws ReturnNotAchieved {		
		Tensor totalStrain = new Tensor(2);
		totalStrain.setTensor(am.getActiveInternalVariablesTensor(e));
		
		double d = ((Double) cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE));
		double dGamma = (Double) cv.get(SLFEPCMLemaitre.PLASTIC_MULTIPLIER);


		// (i) ELASTIC PREDICTOR. Initializing the variables (given the strain and the state variables at tn, evaluate the elastic trial state)

		// Evaluate the elastic trial state 
		Tensor plasticStrain = (Tensor) cv.get(SLFEPCMLemaitre.PLASTIC_STRAIN); 
		Tensor elasticStrain = totalStrain.sub3(plasticStrain);
		
		Tensor sigmaE = (this.getElasticTensor(am, mat, cv).scale2(1.0 - d)).ijklDOTkl(elasticStrain); // Eq. (14) TRIAL
		cv.put(ElastoPlasticConstitutiveModelFilter.STRESS_TENSOR, sigmaE);
		

		// Check plastic consistency condition 

		// Yielding condition
		Tensor sig = new Tensor((Tensor) cv.get(SLFEPCMLemaitre.STRESS_TENSOR));
		double tr = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
		Tensor vol = new Tensor(2);
		vol.setElement(0, 0, (1.0 / 3.0) * tr);
		vol.setElement(1, 1, (1.0 / 3.0) * tr);
		vol.setElement(2, 2, (1.0 / 3.0) * tr);
		Tensor dev = sig.sub3(vol);
		Tensor dev2 = dev.ijDOTij(dev);
		dev2.scale(Math.sqrt(2.0 / 3.0));
		double j2 = dev2.getElement(0, 0);

 
		double q = ((Double) cv.get(SLFEPCMLemaitre.INTERNAL_VARIABLES)); 
		double s0 = mat.getMaterialValues(LemaitreMaterial.YIELDING); 
		double f = j2 / (1.0 - d) - (s0 + q); 

		do {
			if (f <= 0.0) {
				conv = true;
				break;
			} else {
				conv = false; // Plastic state
				this.algorithmNewtonRaphson(elasticStrain, am, mat, cv, previous);


				// (ii). PLASTIC CORRECTOR (return mapping). Solve the system for dGamma_n+1 and D_n+1 using the Newton-Raphson method.
				//    GOTO "algorithmNewtonRaphson" - Box 2 


				// (iii). FINAL STATE. Update the states variables and the consistency parameters.

	
				
				// Update plastic strain tensor 
				Tensor sigma = new Tensor((Tensor) cv.get(SLFEPCMLemaitre.STRESS_TENSOR));
				double tra = sigma.getElement(0, 0) + sigma.getElement(1, 1) + sigma.getElement(2, 2);
				Tensor volu = new Tensor(2);
				volu.setElement(0, 0, (1.0 / 3.0) * tra);
				volu.setElement(1, 1, (1.0 / 3.0) * tra);
				volu.setElement(2, 2, (1.0 / 3.0) * tra);
				Tensor devi = sigma.sub3(volu);

				Tensor modDevi = dev.ijDOTij(dev);
				double modDev = modDevi.getElement(0, 0);

				Tensor nV = devi.scale2(1.0 / modDev); // Eq. (20)

				Tensor plasticStrainINC = nV.scale2(Math.sqrt(3.0 / 2.0) * (dGamma / (1.0 - d)));
				plasticStrain = plasticStrain.add2(plasticStrainINC);
				cv.put(SLFEPCMLemaitre.PLASTIC_STRAIN, plasticStrain);
				

				// Stress tensor 
				double dnAlg = (Double) cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE);
				double shear = ((LemaitreMaterial) mat).getShearModulus();
				Tensor tIn = (this.getElasticTensor(am, mat, cv).scale2(1.0 - d)).ijklDOTkl(elasticStrain);
				double v6 = Math.sqrt(3.0 / 2.0) * 2.0 * shear * dGamma *  (1.0 - dnAlg);
				Tensor nT = nV.scale2(1.0 / (1.0 - dnAlg)); // Eq. (19)
				Tensor v7 = nT.scale2(v6);
				Tensor sigmaF = tIn.sub3(v7);  // Eq. (18) 
				cv.put(ElastoPlasticConstitutiveModelFilter.STRESS_TENSOR, sigmaF);


			}

		} while (!conv);

	}


	//.....................................................
	//   NEWTON-RAPHSON ALGORITHM (Vaz Jr. and Ower, 2001)
	//.....................................................
	// Box 2. Computation of the consistency parameter and damage variable.

	/**
	 * @param elasticStrain Strain
	 * @param am Analysis Model
	 * @param mat Material
	 * @param cv Constitutive Variables
	 * @param previous Previous Variables
	 * @throws ReturnNotAchieved exception.
	 */
	public void algorithmNewtonRaphson(Tensor elasticStrain, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws ReturnNotAchieved { //verificar IVector e

		// (i) INITIALIZING THE VARIABLES
		int i = 0;
		double dGamma = 0.0;
		double d = new Double((Double) cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE)); //D_i+1, unknown
		double dn = new Double((Double) cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE)); // D_n anterior, trial

		do { 

			// (ii) COMPUTE THE RESIDUAL FUNCTIONS rF and rD


			// Stress tensor T^ (intermediate stress tensor)
			Tensor tInt = (this.getElasticTensor(am, mat, cv).scale2(1.0 - d)).ijklDOTkl(elasticStrain); //Tensor Tint = (s.scale2(d / dn)).add2((this.getElasticTensor(am, mat, cv).scale2(1.0 - d)).ijklDOTkl(elasticStrain));

			//J2^ (intermediate J2)
			double tr = tInt.getElement(0, 0) + tInt.getElement(1, 1) + tInt.getElement(2, 2);
			Tensor volInt = new Tensor(2);
			volInt.setElement(0, 0, (1.0 / 3.0) * tr);
			volInt.setElement(1, 1, (1.0 / 3.0) * tr);
			volInt.setElement(2, 2, (1.0 / 3.0) * tr);
			Tensor devInt = tInt.sub3(volInt);
			Tensor dev2Int = devInt.ijDOTij(devInt);
			dev2Int.scale(Math.sqrt(2.0 / 3.0));
			double j2Int = dev2Int.getElement(0, 0);

			// Stress tensor T
			double shear = ((LemaitreMaterial) mat).getShearModulus();
			Tensor t = (tInt.scale2(1.0 - (3.0 * shear / j2Int))).add2(volInt.scale2(3.0 * shear / j2Int));

			//J2
			double tr2 = t.getElement(0, 0) + t.getElement(1, 1) + t.getElement(2, 2);
			Tensor volT = new Tensor(2);
			volT.setElement(0, 0, (1.0 / 3.0) * tr2);
			volT.setElement(1, 1, (1.0 / 3.0) * tr2);
			volT.setElement(2, 2, (1.0 / 3.0) * tr2);
			Tensor devT = t.sub3(volT);
			Tensor dev2T = devT.ijDOTij(devT);
			dev2T.scale(Math.sqrt(2.0 / 3.0));
			double j2T = dev2Int.getElement(0, 0);

			// Y força termodinâmica acoplada ao dano 
			double el = mat.getMaterialValues(Material.ELASTICITY);
			double ni = mat.getMaterialValues(LemaitreMaterial.POISSON); 
			double v1 = Math.pow(j2T, 2) / (2.0 * el * Math.pow((1.0 - d), 2)); 
			double v2 = Math.pow(tr * (1.0 / 3.0) / (j2Int), 2);
			double v3 = (2.0 / 3.0 * (1.0 + ni)) + (3.0 * (1.0 - (2.0 * ni)) * v2);
			double y2 = v1 * v3;



			// Residual loading function (rF)
			double q = this.getInternalVariables2(am, mat, cv, previous);
			double s0 = mat.getMaterialValues(LemaitreMaterial.YIELDING);
			double residualF = (j2Int / (1.0 - d)) - (s0 + q) - ((3.0 * shear * dGamma) / (1.0 - d)); 


			// Residual damage function (rD)
			double r = mat.getMaterialValues(LemaitreMaterial.CONSTANT_R); 
			double s = mat.getMaterialValues(LemaitreMaterial.CONSTANT_S);
			double v4 = dGamma / (1.0 - d);
			double v5 = Math.pow(y2 / r, s);
			double residualD = (d - dn) - (v4 * v5); // equação apresentada por Souza Neto e Vaz Jr


			// Norma dos resíduos
			double normRF = Math.sqrt(residualF * residualF);
			double normRD = Math.sqrt(residualD * residualD);

			// Do - while
			//			if (i > maxIte) {
			//				conv = false;
			//				throw new ReturnNotAchieved(" Newton Raphson Algorithm ");
			//			}
			if (normRF <= tol && normRD <= tol && i <= maxIte) { 
				conv = true; // the process converged
				break; // stop the process and the values computed (dGamma and D) are the correct variables 
			} else {
				conv = false; // continue the process

			}


			// (iii) COMPUTATING THE DERIVATIVES AND THE JACOBIAN INVERSE

			// First partial derivative of D with respect to dGamma
			double aux1 = -(1.0 / 1.0 - d);
			double aux2 = Math.pow(y2 / r, s);
			double dDdgamma = (aux1) * (aux2);

			// First partial derivative of D with respect to D
			double aux3 = 1.0 + (2.0 * s);
			double aux4 = Math.pow(1.0 - d, 2);
			double aux5 = aux3 / aux4;
			double aux6 = Math.pow(y2 / r, s);
			double dDdD = 1.0 - (aux5 * dGamma * aux6);

			// First partial derivative of F with respect to dGamma  
			double h = mat.getMaterialValues(LemaitreMaterial.HARDENING_MODULUS);
			double dfdgamma = -(3.0 * shear / (1.0 - d)) - h; 

			// First partial derivative of F with respect to D
			double aux7 = 1.0 / (Math.pow(1.0 - d, 2));
			double aux8 = ((1.0 - d) * h) + (3.0 * shear);
			double aux9 = j2Int - (dGamma * (aux8));
			double dfdD = aux7 * aux9;

			// Inverse of Jacobian Matrix of the residual functions 
			double detJ = (dfdgamma * dDdD) - (dfdD * dDdgamma);
			IMatrix jacobianInverse = new IMatrix(2, 2);
			jacobianInverse.setElement(0, 0,  dDdD / (detJ));
			jacobianInverse.setElement(0, 1, -dfdD / (detJ));
			jacobianInverse.setElement(1, 0, -dDdgamma / (detJ));  
			jacobianInverse.setElement(1, 1, dfdgamma / (detJ));


			// (iv) PERFORMIG NEWTON-RAPHSON ITERATION: COMPUTING THE INCREMENT OF dGamma and D 

			double d2Gamma = -1.0 * ((jacobianInverse.getElement(0, 1) * residualD) + (jacobianInverse.getElement(0, 0) * residualF));
			double d2D = -1.0 * ((jacobianInverse.getElement(1, 0) * residualF) + (jacobianInverse.getElement(1, 1) * residualD));


			// (v) COMPUTATING THE PLASTIC MULTIPLIER AND THE DAMAGE VARIABLE (dGamma and D)

			// Plastic multiplier
			dGamma += d2Gamma; //dGamma = dGamma + d2Gamma; verificar
			cv.put(SLFEPCMLemaitre.PLASTIC_MULTIPLIER, dGamma);

			// Scalar damage
			d = d + d2D; 
			cv.put(SLFEPCMLemaitre.SCALAR_DAMAGE, d);

			i++;
		} while (!conv);


		cv.put(SLFEPCMLemaitre.PLASTIC_MULTIPLIER, dGamma);
		cv.put(SLFEPCMLemaitre.SCALAR_DAMAGE, d);


		System.out.println(d);

		// END OF THE NEWTON-RAPHSON ALGORITHM	
	}


	//...................................................
	//         RETURN MAPPING ALGORITHM'S METHODS
	//...................................................

	// Internal variables. 
	// 04/12/2012
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getInternalVariables(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return Internal variables2
	 */
	protected Double getInternalVariables2(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		double h = mat.getMaterialValues(LemaitreMaterial.HARDENING_MODULUS);  
		double dGamma = ((Double) cv.get(SLFEPCMLemaitre.PLASTIC_MULTIPLIER)); 
		double kappa = -dGamma * h; 
		double q = kappa;
		return q; 
	}


	// Thermodynamical force coupled with the damage variable Y. See the equation (2.49) (Monteiro, 2012)
	// 31/07/2012
	/**
	 * @param am Analysis model
	 * @param mat Material
	 * @param cv Constitutive variables
	 * @return The thermodynamical force coupled with the damage variable (Y).
	 */
	private IMatrix getY(AnalysisModel am, Material mat, HashMap<Object, Object> cv) { 
		Tensor stressTensor = new Tensor(((Tensor) cv.get(SLFEPCMLemaitre.STRESS_TENSOR)));
		Tensor complianceTensor = this.getComplianceTensor(am, mat, cv); 
		double d = ((Double) cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE)); 
		double v1 = 1.0 / (1.0 - d);  
		double aux = Math.pow(v1, 2) * ((-1.0 / 2.0)) * (stressTensor.ijDOTij(complianceTensor.ijklDOTkl(stressTensor))).getElement(0, 0); // Check the sign  
		IMatrix y = new IMatrix(1, 1);
		y.setElement(0, 0, aux);
		return y; 
	}

	// The first derivative of Q with respect to the Y (DQDY). See the equation (2.69) (Monteiro, 2012)
	// 31/07/2012
	/**
	 * @param am Analysis model
	 * @param mat Material
	 * @param cv Constitutive variables
	 * @return The first derivative of Q with respect to the -Y.
	 */
	public IMatrix getDQDY(AnalysisModel am, Material mat, HashMap<Object, Object> cv) { 
		double d = ((Double) cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE)); 
		double r = mat.getMaterialValues(LemaitreMaterial.CONSTANT_R); 
		double s = mat.getMaterialValues(LemaitreMaterial.CONSTANT_S); 

		double v1 = 1.0 / (1.0 - d);  
		double aux = v1 * Math.pow(this.getY(am, mat, cv).getElement(0, 0) / r, s); // Check the sign   
		IMatrix dqdy = new IMatrix(1, 1);
		dqdy.setElement(0, 0, aux);
		return dqdy; 

	}

	// Inelastic potential stress based m. See the equations (3.78), (3.94) and (3.143) (Penna, 2011) and the equation (2.71) (Monteiro, 2012)
	// 20/07/2012 - 31/07
	/**
	 * @param am Analysis model
	 * @param mat Material
	 * @param cv Constitutive variables
	 * @return m It returns the inelastic potential stress based.
	 */
	private Tensor getStressBasedInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) { 
		Tensor stressTensor = new Tensor(((Tensor) cv.get(SLFEPCMLemaitre.STRESS_TENSOR)));
		Tensor complianceTensor = this.getComplianceTensor(am, mat, cv); 
		double d = ((Double) cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE)); 
		double r = mat.getMaterialValues(LemaitreMaterial.CONSTANT_R); 
		double s = mat.getMaterialValues(LemaitreMaterial.CONSTANT_S); 
		double v1 = 1.0 / (1.0 - d); 
		double v2 = v1 * Math.pow(this.getY(am, mat, cv).getElement(0, 0) / r, s); // Check the sign - Utilizar y2!
		Tensor m = new Tensor(complianceTensor);
		return m.ijklDOTkl(stressTensor).scale(v2);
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

	// Loading function potential stress based n. See the equation (2.73) (Monteiro, 2012)
	// 20/07/2012
	/**
	 * @param am Analysis model
	 * @param mat Material
	 * @param cv Constitutive variables
	 * @return n It returns the loading function potential stress based.
	 */
	private Tensor getStressBasedLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor sig = new Tensor((Tensor) cv.get(SLFEPCMLemaitre.STRESS_TENSOR));
		double trSig = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
		if (trSig != 0) {
			Tensor dev = new Tensor(2); 
			double d = ((Double) cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE));
			dev.getTensor().setIdentity();
			dev.scale(-(1.0 / 3.0) * trSig);
			Tensor z = sig.add2(dev); //dev[T]
			double norm = Math.sqrt(z.ijDOTij(z).getElement(0, 0)); //||dev[T]||
			Tensor nN = z.scale2(norm); // equação (20)
			Tensor n = nN.scale2(1.0 / (1.0 - d));
			return n; 
		}
		return sig; // verficar esse retorno
	}
	
	
//	Tensor sig = new Tensor((Tensor) cv.get(SLFEPCMLemaitre.STRESS_TENSOR));
//	double tr = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
//	Tensor vol = new Tensor(2);
//	vol.setElement(0, 0, (1.0 / 3.0) * tr);
//	vol.setElement(1, 1, (1.0 / 3.0) * tr);
//	vol.setElement(2, 2, (1.0 / 3.0) * tr);
//	Tensor dev = sig.sub3(vol);
	
	
	
//	
//	// Loading function potential stress based n. See the equation (2.73) (Monteiro, 2012)
//	// 20/07/2012
//	/**
//	 * @param am Analysis model
//	 * @param mat Material
//	 * @param cv Constitutive variables
//	 * @return n It returns the loading function potential stress based.
//	 */
//	private Tensor getStressBasedLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
//		Tensor sig = new Tensor((Tensor) cv.get(SLFEPCMLemaitre.STRESS_TENSOR));
//		double trSig = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
//		if (trSig != 0) {
//			Tensor dev = new Tensor(2); 
//			double d = ((Double) cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE));
//			dev.getTensor().setIdentity();
//			dev.scale(-(1.0 / 3.0) * trSig);
//			Tensor n = sig.add2(dev);
//			double norm = Math.sqrt(n.ijDOTij(n).getElement(0, 0));
//			n.scale(Math.sqrt(3.0 / 2.0) * (1.0 / (norm * (1.0 - d)))); 
//			return n; 
//		}
//		return sig;
//	}

	// Loading function potential strain based nb. See the equation (3.69c) (Penna, 2011)
	// 20/07/2012
	/**
	 * @param am Analysis model
	 * @param mat Material
	 * @param cv Constitutive variables
	 * @return nb It returns the loading function potential strain based.
	 */
	@Override
	public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor nb = new Tensor(2); 
		nb = this.getSecantTensor(am, mat, cv).ijklDOTkl(this.getStressBasedLoadingFunctionPotential(am, mat, cv)); // elastic tensor?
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

		Tensor dH = n.ijDOTij(elasticTensor.ijklDOTkl(m));

		Tensor h = new Tensor(0); // h = 1 / h 
		double hsModulus = mat.getMaterialValues(LemaitreMaterial.HARDENING_MODULUS);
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


	// Loading function F (loading surface; elastic boundary criterion). See the equation (2.52) (Monteiro, 2012).
	// 09/07/2012 - 28/11
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getLoadingFunction(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return Loading function F
	 */
	@Override
	protected double getLoadingFunction(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		return 0; 
	}


	// Internal variables. 
	// 05/07/2012
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getInternalVariables(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return vector.
	 */
	@Override
	protected IVector getInternalVariables(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		return null; 
	}



	// Yield gradient
	// 31/07/2012
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return Function F's yield gradient
	 */
	@Override
	protected IVector getYieldGrad(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		return null;
	}

	// Residual plastic flow R
	// 01/11/2012
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return vector
	 */
	@Override
	protected IVector getResidualPlasticFlow(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		return null;
	}


	// Moduli tangent consistent D
	// 17/07/2012
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return matrix
	 */
	@Override
	protected IMatrix getModuliTangentConsistent(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		return null; 
	}

	// Heissian matrix A
	// 31/07/2012
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getHeissianMatrix(br.ufmg.dees.insane.util.linearAlgebra.IMatrix, br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param d matrix
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return matrix
	 */
	@Override
	protected IMatrix getHeissianMatrix(IMatrix d, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		return null;
	}

	// Operator
	// 06/09/2012
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getHeissianMatrix(br.ufmg.dees.insane.util.linearAlgebra.IMatrix, br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param d matrix
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return matrix
	 */
	@Override
	protected IMatrix getOperator(IMatrix d, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		return null;
	}

	@Override
	protected Tensor getPlasticStrainsIncrements(IVector vector, AnalysisModel am) { 
		return null;
	}

	@Override
	protected IVector getInternalVariblesIncrements(IVector vector, AnalysisModel am) { 
		return null;
	}


	/**
	 * {@inheritDoc}
	 * @throws Exception
	 */
	@Override
	public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {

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

	/** {@inheritDoc} */
	@Override
	public int getNumberOfPreviousVariables() {
		return 9;
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfVariables() { 
		return 9;
	}

	//	/**
	//	 * @return Return the number of damage internal variables.
	//	 */
	//	public int getNumDamageInternalVariables() {
	//		return numDamageInternalVar;
	//	}

	/**
	 * @return Return the number of hardening internal variables.
	 */
	public int getNumHardeningInternalVariables() {
		return numHardeningInternalVar;
	}



	/** {@inheritDoc} */
	@Override
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
		if (mat.getMaterialValues(LemaitreMaterial.HARDENING_MODULUS) == 0.0) { // verificar
			this.numHardeningInternalVar = 0;
		}
		previous.put(SLFEPCMVonMises.TOTAL_STRAIN_VECTOR, new IVector(am.getNumberOfInternalVariables()));
		previous.put(SLFEPCMLemaitre.STRESS_TENSOR, new Tensor(2)); 
		previous.put(SLFEPCMLemaitre.PLASTIC_STRAIN, new Tensor(2));
		previous.put(SLFEPCMLemaitre.INTERNAL_VARIABLES, new Double(0.0));
		previous.put(SLFEPCMLemaitre.PLASTIC_MULTIPLIER, 0.0); 
		previous.put(SLFEPCMLemaitre.LOADING_FUNCTION, new Double(0.0)); 
		previous.put(SLFEPCMLemaitre.SCALAR_DAMAGE, new Double(0.0)); // previous.put(SLFEPCMLemaitre.SCALAR_DAMAGE, 0.0); //  
		double k0 = ((LemaitreMaterial) mat).getMaterialValues(LemaitreMaterial.YIELDING); 
		previous.put(SLFEPCMLemaitre.KAPPA, k0);  


		cv.put(SLFEPCMVonMises.TOTAL_STRAIN_VECTOR, new IVector(am.getNumberOfInternalVariables()));
		cv.put(SLFEPCMLemaitre.STRESS_TENSOR, new Tensor(2));
		cv.put(SLFEPCMLemaitre.PLASTIC_STRAIN, new Tensor(2));
		cv.put(SLFEPCMLemaitre.INTERNAL_VARIABLES, new Double(0.0));
		cv.put(SLFEPCMLemaitre.PLASTIC_MULTIPLIER, 0.0);
		cv.put(SLFEPCMLemaitre.LOADING_FUNCTION, new Double(0.0));
		cv.put(SLFEPCMLemaitre.SCALAR_DAMAGE, new Double(0.0));  
		cv.put(SLFEPCMLemaitre.KAPPA, k0);

		cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
		cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));


	}


	/** {@inheritDoc} */
	@Override
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(SLFEPCMLemaitre.LOADING_FUNCTION, cv.get(SLFEPCMLemaitre.LOADING_FUNCTION));
		previous.put(SLFEPCMLemaitre.KAPPA, cv.get(SLFEPCMLemaitre.KAPPA));
		previous.put(SLFEPCMLemaitre.PLASTIC_MULTIPLIER, cv.get(SLFEPCMLemaitre.PLASTIC_MULTIPLIER));
		previous.put(SLFEPCMLemaitre.INTERNAL_VARIABLES, cv.get(SLFEPCMLemaitre.INTERNAL_VARIABLES));
		previous.put(SLFEPCMLemaitre.PLASTIC_STRAIN, cv.get(SLFEPCMLemaitre.PLASTIC_STRAIN));
		previous.put(SLFEPCMLemaitre.STRESS_TENSOR, cv.get(SLFEPCMLemaitre.STRESS_TENSOR));
		previous.put(SLFEPCMLemaitre.SCALAR_DAMAGE, cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE));
		previous.put(SLFEPCMVonMises.TOTAL_STRAIN_VECTOR, new IVector((IVector) cv.get(SLFEPCMVonMises.TOTAL_STRAIN_VECTOR)));
	}

}


