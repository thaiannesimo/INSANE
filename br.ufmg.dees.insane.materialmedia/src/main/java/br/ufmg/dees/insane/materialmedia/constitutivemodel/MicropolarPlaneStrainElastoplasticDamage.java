/**
 * 
 */
package br.ufmg.dees.insane.materialmedia.constitutivemodel;

import java.util.HashMap;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.MicropolarElastoplasticDamage;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * @author lapo
 *
 */
public class MicropolarPlaneStrainElastoplasticDamage extends ConstitutiveModel {

	private static final String DAMAGE = "DAMAGE";
	private static final String DAMAGE_HARDENING = "DAMAGE_HARDENING";
	private static final String PLASTIC_HARDENING = "PLASTIC_HARDENING";
	private static final String PLASTIC_STRAIN = "PLASTIC_STRAIN";
	private static final String PLASTIC_MULTIPLIER = "PLASTIC_MULTIPLIER";
	private static final double ZERO_1 = 1e-8;
	private static final double ZERO_2 = 1e-8;
	private final int maxIte = 1000;
	private final int maxDamageIte = 1000;

	private double a_1 = 0.25;
	private double a_2 = 0.25;
	private double a_3 = 0.50;

	public MicropolarPlaneStrainElastoplasticDamage() {}

	@Override
	public String getLabel() {
		return "MicropolarPlaneStrainElastoplasticDamage";
	}

	//TODO to be reviewed
	@Override
	public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {

		//		//Get the damage variable
		//		double damage = (double) cv.get(MicropolarPlaneStrainElastoplasticDamage.DAMAGE);
		//
		//		//Get the hardening modulus and the damage hardening modulus
		//		double h = ((MicropolarElastoplasticDamage) mat).getHardeningModulus();
		//		double k = ((MicropolarElastoplasticDamage) mat).getDamageHardeningModulus();
		//
		//		//Get the elastic matrix
		//		IMatrix elasticMatrix = am.getDualInternalVariablesOperator(mat.getPs());
		//
		//		//Get the recoverable strains
		//		IVector totalStrain = (IVector) cv.get(Degeneration.IVAR);
		//		IVector plasticStrain = (IVector) cv.get(MicropolarPlaneStrainElastoplasticDamage.PLASTIC_STRAIN);
		//		IVector rcStrain = totalStrain.sub2(plasticStrain);
		//
		//		//Get the gradient of the plastic loading function
		//		IVector effectiveStress = elasticMatrix.mul(rcStrain).scale2(Math.pow(1.0 - damage, 2));
		//		effectiveStress.scale(1.0 / (1.0 - damage));
		//		double j2 = getJ2(effectiveStress, mat);
		//		IVector plasticLoadingFuncGradient = this.getPlasticLoadingFunctionGradient(
		//				effectiveStress, 
		//				j2,
		//				mat
		//				);
		//
		//		//Get the strain energy
		//		double strainEnergy = IVector.mul(
		//				elasticMatrix.mul(rcStrain), rcStrain);
		//
		//		//Get the contraction of the elastic matrix with two times the gradient of the plastic function
		//		double factor1 = IVector.mul(
		//				elasticMatrix.mul(plasticLoadingFuncGradient), plasticLoadingFuncGradient);
		//
		//		//Get the contraction of the elastic matrix with the gradient of the plastic function and 
		//		//the recoverable strain
		//		double factor2 = IVector.mul(
		//				elasticMatrix.mul(rcStrain), plasticLoadingFuncGradient);
		//
		//		//Get the matrices composing the tangent part
		//		IMatrix aux1 = (elasticMatrix.mul(plasticLoadingFuncGradient)).dyadic(elasticMatrix.mul(plasticLoadingFuncGradient));
		//		aux1.scale(k + 2.0 * strainEnergy);
		//		IMatrix aux2 = (elasticMatrix.mul(rcStrain)).dyadic(elasticMatrix.mul(rcStrain));
		//		aux2.scale(2.0 * (h + factor1));
		//		IMatrix aux3 = (elasticMatrix.mul(plasticLoadingFuncGradient)).dyadic(elasticMatrix.mul(rcStrain));
		//		aux3.scale(-factor2);
		//		IMatrix aux4 = (elasticMatrix.mul(rcStrain)).dyadic(elasticMatrix.mul(plasticLoadingFuncGradient));
		//		aux4.scale(-factor2);
		//
		//		//Get the factor that multiplies the tangent part of the constitutive matrix
		//		double factor3 = -Math.pow(1.0 - damage, 2) / ( (h + factor1) * (k + 2.0 * strainEnergy) - factor2 * factor2);
		//
		//		//Compose the tangent part
		//		aux1.add(aux2);
		//		aux1.add(aux3);
		//		aux1.add(aux4);
		//		aux1.scale(factor3);
		//
		//		//Mount the tangent continuous constitutive operator
		//		IMatrix ct = elasticMatrix.scale2(Math.pow(1.0 - damage, 2));
		//		ct.add(aux1);


		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		double damage = (double) cv.get(MicropolarPlaneStrainElastoplasticDamage.DAMAGE);

		IMatrix elasticMatrix = am.getDualInternalVariablesOperator(mat.getPs());

		return elasticMatrix.scale2(Math.pow(1.0 - damage, 2));
	}

	@Override
	public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat,
			HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {

		/*
		 * Elastic predictor. 
		 * 
		 * The vector "e" represents the new total strains. The trial elastic 
		 * state is obtained by freezing the plastic and damage states to the 
		 * converged variables of the previous step. 
		 */

		//Add the current total strains to the current constitutive
		//variables map
//		cv.put(Degeneration.IVAR, e);
		
		int nVar = am.getNumberOfInternalVariables();

		//Get the trial plastic and damage states
		IVector plasticStrain = new IVector((IVector) previous.get(
				MicropolarPlaneStrainElastoplasticDamage.PLASTIC_STRAIN));
		double plasticHardening = (double) previous.get(
				MicropolarPlaneStrainElastoplasticDamage.PLASTIC_HARDENING);
		double damage = (double) previous.get(MicropolarPlaneStrainElastoplasticDamage.DAMAGE);

		//Set the plastic strain and plastic hardening in the constitutive variables map
		cv.put(MicropolarPlaneStrainElastoplasticDamage.PLASTIC_STRAIN, plasticStrain);
		cv.put(MicropolarPlaneStrainElastoplasticDamage.PLASTIC_HARDENING, plasticHardening);

		//Compute the trial recoverable strains
		IVector recoverableStrain = e.sub2(plasticStrain);

		//Get the elastic constitutive matrix and the hardening modulus
		IMatrix elasticMatrix = am.getDualInternalVariablesOperator(mat.getPs());
		double hardeningModulus = ((MicropolarElastoplasticDamage) mat).getHardeningModulus();

		//Get the trial stresses and the trial thermodynamical forces
		IVector stress = (elasticMatrix.mul(recoverableStrain)).scale2(Math.pow(1.0 - damage, 2));
		IVector effectiveStress = stress.scale2(1.0 / (1.0 - damage));
		double plasticThermodynamicalForce = -hardeningModulus * plasticHardening;
		//End of elastic predictor

		/*
		 * Plastic corrector. 
		 * 
		 * Update the plastic state in an iterative process until the value of 
		 * the plastic loading function is less or equal to zero.
		 */

		//		boolean plasticCorrector = false;

		boolean convergence = false;
		int iter = 0;

		double plasticMultiplier = 0.0;
		cv.put(MicropolarPlaneStrainElastoplasticDamage.PLASTIC_MULTIPLIER, plasticMultiplier);
		
		do {

			//Check the onset of plasticity
			double plasticLoadingFunction = this.getPlasticLoadingFunction(effectiveStress, 
					plasticThermodynamicalForce, mat);
			
			//			plasticCorrector = true;
			//			System.out.println("Entering plastic correction phase - fp = " + plasticLoadingFunction);

			//Get the residuals vector 
			IVector residualsVector = this.getResidualVector(cv, previous, effectiveStress, mat);

			//Check the convergence
			// checking the convergence of the process
			if (iter == 0 && plasticLoadingFunction <= ZERO_1) {
				convergence = true;
				break;
			} else {
				convergence = false;
			}
			if (iter > maxIte) {
				convergence = false;
				throw new Exception(" Closest Point Return not achieved ");
			}
			if (plasticLoadingFunction <= ZERO_1 && residualsVector.norm() <= ZERO_2) {
				convergence = true;
				System.out.println("Plastic correction - Coverged");
				break;
			} else {
				convergence = false;
			}

			//Get the Hessian matrix and its inverse
			IMatrix hessianMatrix = this.getHessianMatrix(cv, previous, effectiveStress, mat, am);
			IMatrix invHessian = hessianMatrix.inverseJama();

			//Get the plastic flow vector
			IVector plasticFlowVector =  this.getPlasticFlowVector(cv, effectiveStress, mat);

			//Get the loading function gradient
			IVector loadFunctionGrad = this.getPlasticLoadingFunctionGradient(effectiveStress, mat);
			IVector loadFunctionGradWithHardening = new IVector(nVar + 1);
			for (int i = 0; i < nVar; i++) {
				loadFunctionGradWithHardening.setElement(i, loadFunctionGrad.getElement(i));
			}
			loadFunctionGradWithHardening.setElement(nVar, 1.0);

			//Get the increment of the plastic multiplier
			double aux_1 = loadFunctionGradWithHardening.dot(invHessian.mul(residualsVector));
			double aux_2 = loadFunctionGradWithHardening.dot(invHessian.mul(plasticFlowVector)); 
			double plasticMultInc = (plasticLoadingFunction - aux_1) / aux_2;

			//Get the stress and thermodynamical force increments
			IVector effStressAndThermForceIncrement = plasticFlowVector;
			effStressAndThermForceIncrement.scale(plasticMultInc);
			effStressAndThermForceIncrement.add(residualsVector);
			effStressAndThermForceIncrement = invHessian.mul(effStressAndThermForceIncrement);
			effStressAndThermForceIncrement.scale(-1.0);

			//Get the plastic state increment 
			IMatrix compliance = am.getCompliance(mat.getPs());
			compliance.scale(1.0 / (1.0 - damage));
			IMatrix inverseSecantOp = new IMatrix(nVar + 1, nVar + 1);
			compliance.copySubMatrix(0, 0, nVar, nVar, 0, 0, inverseSecantOp);
			inverseSecantOp.setElement(nVar, nVar, 1.0 / hardeningModulus);
			inverseSecantOp.scale(-1.0);
			IVector plasticStateInc = inverseSecantOp.mul(effStressAndThermForceIncrement);

			//Update the plastic state 
			plasticMultiplier += plasticMultInc;
			cv.put(MicropolarPlaneStrainElastoplasticDamage.PLASTIC_MULTIPLIER, plasticMultiplier);

			for (int i = 0; i < am.getNumberOfInternalVariables(); i++) {
				plasticStrain.setElement(i, plasticStrain.getElement(i) 
						+ plasticStateInc.getElement(i));
			}
			plasticHardening += plasticStateInc.getElement(am.getNumberOfInternalVariables());
			cv.put(MicropolarPlaneStrainElastoplasticDamage.PLASTIC_STRAIN, plasticStrain);
			cv.put(MicropolarPlaneStrainElastoplasticDamage.PLASTIC_HARDENING, plasticHardening);

			//Update the stresses and the thermodynamical force
			stress = (elasticMatrix.mul(e.sub2(plasticStrain))).scale2(Math.pow(1.0 - damage, 2));
			effectiveStress = stress.scale2(1.0 / (1.0 - damage));
			plasticThermodynamicalForce = -hardeningModulus * plasticHardening;

//			//Update the plastic loading function
//			plasticLoadingFunction = this.getPlasticLoadingFunction(effectiveStress, 
//					plasticThermodynamicalForce, mat);

			iter++;
		} while (!convergence); //End plastic corrector
		
		cv.put(MicropolarPlaneStrainElastoplasticDamage.PLASTIC_STRAIN, plasticStrain);
		cv.put(MicropolarPlaneStrainElastoplasticDamage.PLASTIC_HARDENING, plasticHardening);

		/*
		 * Damage corrector. 
		 * 
		 * Update the damage state in an iterative process until the value of 
		 * the damage loading function is less or equal to zero.
		 */

		//Get the trial thermodynamical forces associated to the damage variable 
		//and to the damage hardening
		recoverableStrain = e.sub2((IVector) cv.get(
				MicropolarPlaneStrainElastoplasticDamage.PLASTIC_STRAIN));
		double strainEnergy = 0.5 * IVector.mul(
				elasticMatrix.mul(recoverableStrain), recoverableStrain);
		double previousDamage = (double) previous.get(MicropolarPlaneStrainElastoplasticDamage.DAMAGE);
		double damageThForce = 2.0 * (1.0 - damage) * strainEnergy;
		double damageHardening = (double) previous.get(MicropolarPlaneStrainElastoplasticDamage.DAMAGE_HARDENING);
		double previousDamageHardening = (double) previous.get(MicropolarPlaneStrainElastoplasticDamage.DAMAGE_HARDENING);;
		double damageHardeningModulus = ((MicropolarElastoplasticDamage) mat).getDamageHardeningModulus();
		double damageHardeningThForce = - damageHardeningModulus * damageHardening;

		boolean damageConvergence = false;
		int damageIter = 0;
		double damageMultiplier = 0.0;
		IVector damageResidualVector = new IVector(2);

		do {
			//Check the onset of damage
			double damageLoadingFunction = this.getDamageLoadingFunction(mat, damageThForce, 
					damageHardeningThForce);
			
			//Check the convergence
			// checking the convergence of the process
			if (damageIter == 0 && damageLoadingFunction <= ZERO_1) {
				damageConvergence = true;
				break;
			} else {
				damageConvergence = false;
			}
			if (damageIter > maxDamageIte) {
				damageConvergence = false;
				throw new Exception("Damage correction not achieved");
			}
			if (damageLoadingFunction <= ZERO_1 && damageResidualVector.norm() <= ZERO_2) {
				damageConvergence = true;
				System.out.println("Damage correction - Coverged");
				break;
			} else {
				damageConvergence = false;
			}

			//Damage and damage hardening residuals
			double damageResidual = -damage + previousDamage + damageMultiplier;
			double damageHardeningResidual = -damageHardening + previousDamageHardening + damageMultiplier;

			damageResidualVector.setElement(0, damageResidual);
			damageResidualVector.setElement(1, damageHardeningResidual);
			
			double damageMultiplierIncrement = (
					damageLoadingFunction - (2.0 * strainEnergy * damageResidual 
							+ damageHardeningModulus * damageHardeningResidual) 
					) / (2.0 * strainEnergy + damageHardeningModulus);

			//Update the damage and damage hardening variables
			damageMultiplier += damageMultiplierIncrement;
			damage = previousDamage + damageMultiplier;
			damageHardening = previousDamageHardening + damageMultiplier;

			//Update the thermodynamical forces
			damageThForce = 2 * (1.0 - damage) * strainEnergy;
			damageHardeningThForce = - damageHardeningModulus * damageHardening;

			damageIter++;
		} while(!damageConvergence); //End of damage corrector
		cv.put(MicropolarPlaneStrainElastoplasticDamage.DAMAGE, damage);
		cv.put(MicropolarPlaneStrainElastoplasticDamage.DAMAGE_HARDENING, damageHardening);

		//Save the constitutive variables
		double[] intvar = new double[6];
		intvar[0] = plasticHardening;
		intvar[1] = plasticThermodynamicalForce;
		intvar[2] = plasticMultiplier;
		intvar[3] = damage;
		intvar[4] = damageHardening;
		intvar[5] = damageThForce;
		IVector aux = new IVector(intvar);
		cv.put(Degeneration.CONSTITUTIVE_VARIABLES, aux);

		//Return the nominal stress
		stress = elasticMatrix.mul(e.sub2(plasticStrain)).scale2(Math.pow(1.0 - damage, 2));
		return stress;
	}

	private double getDamageLoadingFunction(Material mat, 
			double damageThForce, double damageHardeningThForce) {

		double yieldDamageThForce = ((MicropolarElastoplasticDamage) mat).getYieldDamageThermodynamicalForce();
		double f = damageThForce - (yieldDamageThForce - damageHardeningThForce);

		return f;
	}

	/**
	 * This method returns the vector representing the plastic flow of 
	 * the plastic strains and the hardening variables. It doesn't include 
	 * the load factor multiplier. 
	 * @param cv 
	 * 
	 * @return
	 */
	private IVector getPlasticFlowVector(HashMap<Object, Object> cv, 
			IVector effectiveStress, Material mat) {

		IVector loadFuncGrad = this.getPlasticLoadingFunctionGradient(effectiveStress, mat);
		double damage = (double) cv.get(MicropolarPlaneStrainElastoplasticDamage.DAMAGE);
		int nVar = loadFuncGrad.getSize();

		IVector plasticFlow = new IVector(nVar + 1);

		for (int i = 0; i < nVar; i++) {
			plasticFlow.setElement(i, loadFuncGrad.getElement(i) / (1.0 - damage));
		}
		plasticFlow.setElement(nVar, 1.0);

		return plasticFlow;
	}

	private IMatrix getHessianMatrix(HashMap<Object, Object> cv, HashMap<Object, Object> previous,
			IVector effectiveStress, Material mat, AnalysisModel am) {

		int nVar = effectiveStress.getSize();
		
		//Initialization of the Hessian matrix with size 7 x 7
		IMatrix hessian = new IMatrix(nVar + 1, nVar + 1);
		/*
		 * The Hessian matrix is composed by the following blocks:
		 * |a|b|0|
		 * |c|d|0|
		 * |0|0|e|
		 */

		/*
		 * 1 - Mount the block containing "a", "b", "c" and "d", with size 6 x 6
		 */
		IMatrix compliance = am.getCompliance(mat.getPs());
		IMatrix loadFuncSecondGrad = this.getPlasticLoadingFunctionSecondGradient(effectiveStress, mat);
		double damage = (double) cv.get(MicropolarPlaneStrainElastoplasticDamage.DAMAGE);
		double plasticMult = (double) cv.get(MicropolarPlaneStrainElastoplasticDamage.PLASTIC_MULTIPLIER);

		loadFuncSecondGrad.scale(plasticMult / (1.0 - damage));
		compliance.scale(1.0 / (1.0 - damage));

		compliance.add(loadFuncSecondGrad);

		/*
		 * 2 - Copy the block above into the hessian matrix and add the plastic hardening
		 */
		compliance.copySubMatrix(0, 0, nVar, nVar, 0, 0, hessian);
		double hardeningModulus = ((MicropolarElastoplasticDamage) mat).getHardeningModulus();
		hessian.setElement(nVar, nVar, 1.0 / hardeningModulus);

		return hessian;
	}

	private IVector getResidualVector(HashMap<Object, Object> cv, HashMap<Object, Object> previous,
			IVector effectiveStress, Material mat) {
		
		int nVar = effectiveStress.getSize();

		IVector plasticFlow = this.getPlasticFlowVector(cv, effectiveStress, mat);
		double plasticMult = (double) cv.get(MicropolarPlaneStrainElastoplasticDamage.PLASTIC_MULTIPLIER);
		plasticFlow.scale(plasticMult);

		IVector plasticStrain = (IVector) cv.get(
				MicropolarPlaneStrainElastoplasticDamage.PLASTIC_STRAIN);
		IVector prevPlasticStrain = (IVector) previous.get(
				MicropolarPlaneStrainElastoplasticDamage.PLASTIC_STRAIN);
		double plasticHardening = (double) cv.get(
				MicropolarPlaneStrainElastoplasticDamage.PLASTIC_HARDENING);
		double prevPlasticHardening = (double) previous.get(
				MicropolarPlaneStrainElastoplasticDamage.PLASTIC_HARDENING);

		IVector residual = new IVector(nVar + 1);
		for (int i = 0; i < nVar; i++) {
			residual.setElement(i, prevPlasticStrain.getElement(i) - plasticStrain.getElement(i));
		}
		residual.setElement(nVar, prevPlasticHardening - plasticHardening);

		residual.add(plasticFlow);

		return residual;
	}

	private double getPlasticLoadingFunction(IVector effectiveStress, double plasticThermodynamicalForce,
			Material mat) {
		double yieldStress = ((MicropolarElastoplasticDamage) mat).getYieldStress();
		double j2 = this.getJ2(effectiveStress, mat);
		double f = Math.pow(3.0 * j2, 0.5) - (yieldStress - plasticThermodynamicalForce);

		return f;
	}

	/**
	 * This method returns the gradient of the plastic loading 
	 * function, i.e. the derivatives of the plastic loading 
	 * function with respect to the stresses and couple-stresses. 
	 * It doesn't contain the derivative with respect to the 
	 * thermodynamical forces. 
	 * 
	 * @return
	 */
	private IVector getPlasticLoadingFunctionGradient(IVector effectiveStress, Material mat) {

//		double bendingLength = mat.getPs().getElement(0, 3);
		//the effective stress is ordered as: sxx sxy syx syy mxz myz)
//		double s11 = effectiveStress.getElement(0);
//		double s12 = effectiveStress.getElement(1);
//		double s21 = effectiveStress.getElement(2);
//		double s22 = effectiveStress.getElement(3);
//		double m13 = effectiveStress.getElement(4);
//		double m23 = effectiveStress.getElement(5);

		double j2 = this.getJ2(effectiveStress, mat);
		double df_dj2 = 3.0 / (2.0 * Math.sqrt(3.0 * j2));
		
//		double df_dj2 = Math.pow(3, 0.5) / (2 * 
//				Math.pow((this.a_2 
//						* (2 * s12 * s21 + (s11 / 3 - (2 * s22) / 3) * (s11 / 3 - (2 * s22) / 3) 
//								+ ((2 * s11) / 3 - s22 / 3) * ((2 * s11) / 3 - s22 / 3)) 
//						+ this.a_1 * ((s11 / 3 - (2 * s22) / 3) * (s11 / 3 - (2 * s22) / 3) 
//								+ ((2 * s11) / 3 - s22 / 3) * ((2 * s11) / 3 - s22 / 3) 
//								+ s12 * s12 + s21 * s21) 
//						+ (this.a_3 * (m13 * m13 + m23 * m23))/ Math.pow(bendingLength, 2)), 0.5));

		IVector plasticLoadingFunctionGrad = this.getJ2Gradient(effectiveStress, mat);
		plasticLoadingFunctionGrad.scale(df_dj2);

		return plasticLoadingFunctionGrad;
	}

	/**
	 * This method returns the second gradient of the plastic loading 
	 * function, i.e. the second order derivatives of the plastic loading 
	 * function with respect to the stresses and couple-stresses. 
	 * It doesn't contain the derivative with respect to the 
	 * thermodynamical forces. 
	 * 
	 * @return
	 */
	private IMatrix getPlasticLoadingFunctionSecondGradient(IVector effectiveStress, Material mat) {
//		double bendingLength = mat.getPs().getElement(0, 3);
//		//the effective stress is ordered as: sxx sxy syx syy mxz myz)
//		double s11 = effectiveStress.getElement(0);
//		double s12 = effectiveStress.getElement(1);
//		double s21 = effectiveStress.getElement(2);
//		double s22 = effectiveStress.getElement(3);
//		double m13 = effectiveStress.getElement(4);
//		double m23 = effectiveStress.getElement(5);

		double j2 = this.getJ2(effectiveStress, mat);
		double df_dj2 = 3.0 / (2.0 * Math.sqrt(3.0 * j2));
		double ddf_ddJ2 = -3.0 / (4.0 * Math.sqrt(3.0 * j2 * j2 * j2));
		
//		double df_dj2 = Math.pow(3, 0.5) / (2 * 
//				Math.pow((this.a_2 
//						* (2 * s12 * s21 + (s11 / 3 - (2 * s22) / 3) * (s11 / 3 - (2 * s22) / 3) 
//								+ ((2 * s11) / 3 - s22 / 3) * ((2 * s11) / 3 - s22 / 3)) 
//						+ this.a_1 * ((s11 / 3 - (2 * s22) / 3) * (s11 / 3 - (2 * s22) / 3) 
//								+ ((2 * s11) / 3 - s22 / 3) * ((2 * s11) / 3 - s22 / 3) 
//								+ s12 * s12 + s21 * s21) 
//						+ (this.a_3 * (m13 * m13 + m23 * m23))/ Math.pow(bendingLength, 2)), 0.5));
//
//		double ddf_ddJ2 = -Math.pow(3, 0.5) / (4 * 
//				(Math.pow((this.a_2 * (2 * s12 * s21 + (s11 / 3 - (2 * s22) / 3) * (s11 / 3 - (2 * s22) / 3) 
//						+ ((2 * s11) / 3 - s22 / 3) * ((2 * s11) / 3 - s22 / 3)) 
//						+ this.a_1 * ((s11 / 3 - (2 * s22) / 3) * (s11 / 3 - (2 * s22) / 3) 
//								+ ((2 * s11) / 3 - s22 / 3) * ((2 * s11) / 3 - s22 / 3) 
//								+ s12 * s12 + s21 * s21) 
//						+ (this.a_3 * (m13 * m13 + m23 * m23)) / Math.pow(bendingLength, 2)), 3.0/2.0)));

		IVector j2Grad = this.getJ2Gradient(effectiveStress, mat);
		IMatrix aux_1 = j2Grad.dyadic(j2Grad);
		aux_1.scale(ddf_ddJ2);

		IMatrix j2SecondGrad = this.getJ2SecondGradient(mat);
		j2SecondGrad.scale(df_dj2);



		IMatrix ddf = aux_1.add2(j2SecondGrad);
		return ddf;
	}

	private double getJ2(IVector effectiveStress, Material mat) {

		double bendingLength = mat.getPs().getElement(0, 3);
		//the effective stress is ordered as: sxx sxy syx syy szz mxz myz)
		double s11 = effectiveStress.getElement(0);
		double s12 = effectiveStress.getElement(1);
		double s21 = effectiveStress.getElement(2);
		double s22 = effectiveStress.getElement(3);
		double s33 = effectiveStress.getElement(4);
		double m13 = effectiveStress.getElement(5);
		double m23 = effectiveStress.getElement(6);
		
		double j2 = this.a_2 * ( 
				(s11 / 3 + s22 / 3 - (2 * s33) / 3) * (s11 / 3 + s22 / 3 - (2 * s33) / 3) 
				+ (s11 / 3 - (2 * s22) / 3 + s33 / 3) * (s11 / 3 - (2 * s22) / 3 + s33 / 3) 
				+ (- (2 * s11) / 3 + s22 / 3 + s33 / 3) * (- (2 * s11) / 3 + s22 / 3 + s33 / 3) 
				+ 2 * s12 * s21) 
				+ this.a_1 * (
				(s11 / 3 + s22 / 3 - (2 * s33) / 3) * (s11 / 3 + s22 / 3 - (2 * s33) / 3) 
				+ (s11 / 3 - (2 * s22) / 3 + s33 / 3) * (s11 / 3 - (2 * s22) / 3 + s33 / 3) 
				+ (- (2 * s11) / 3 + s22 / 3 + s33 / 3) * (- (2 * s11) / 3 + s22 / 3 + s33 / 3) 
				+ s21 * s21 + s12 * s12) 
				+ (this.a_3 * (m23 * m23 + m13 * m13)) / Math.pow(bendingLength, 2);

		
		return j2;
	}

	private IVector getJ2Gradient(IVector effectiveStress, Material mat) {

		double bendingLength = mat.getPs().getElement(0, 3);
		//the effective stress is ordered as: sxx sxy syx syy szz mxz myz)
		double s11 = effectiveStress.getElement(0);
		double s12 = effectiveStress.getElement(1);
		double s21 = effectiveStress.getElement(2);
		double s22 = effectiveStress.getElement(3);
		double s33 = effectiveStress.getElement(4);
		double m13 = effectiveStress.getElement(5);
		double m23 = effectiveStress.getElement(6);

		IVector j2Grad = new IVector(effectiveStress.getSize());

		j2Grad.setElement(0, ((4 * s11) / 3 - (2 * s22) / 3 - (2 * s33) / 3) * this.a_2 
				+ ((4 * s11) / 3 - (2 * s22) / 3 - (2 * s33) / 3) * this.a_1);
		j2Grad.setElement(1,  2 * this.a_2 * s21 + 2 * this.a_1 * s12);
		j2Grad.setElement(2, 2 * this.a_1 * s21 + 2 * this.a_2 * s12);
		j2Grad.setElement(3, (- (2 * s11) / 3 + (4 * s22) / 3 - (2 * s33) / 3) * this.a_2 
				+ (- (2 * s11) / 3 + (4 * s22) / 3 - (2 * s33) / 3) * this.a_1);
		j2Grad.setElement(4, (- (2 * s11) / 3 - (2 * s22) / 3 + (4 * s33) / 3) * this.a_2 
				+ (- (2 * s11) / 3 - (2 * s22) / 3 + (4 * s33) / 3) * this.a_1);
		j2Grad.setElement(5, (2 * this.a_3 * m13) / Math.pow(bendingLength, 2));
		j2Grad.setElement(6, (2 * this.a_3 * m23) / Math.pow(bendingLength, 2));

		return j2Grad;
	}

	private IMatrix getJ2SecondGradient(Material mat) {
		double bendingLength = mat.getPs().getElement(0, 3);

		IMatrix j2SecondGrad = new IMatrix(7, 7);

		//1st row 
		j2SecondGrad.setElement(0, 0, (4 * this.a_2) / 3 + (4 * this.a_1) / 3);
		j2SecondGrad.setElement(0, 3, - (2 * this.a_1) / 3 - (2 * this.a_2) / 3);
		j2SecondGrad.setElement(0, 4, - (2 * this.a_1) / 3 - (2 * this.a_2) / 3);

		//2nd row
		j2SecondGrad.setElement(1, 1, 2 * this.a_1);
		j2SecondGrad.setElement(1, 2, 2 * this.a_2);

		//3rd row
		j2SecondGrad.setElement(2, 1, 2 * this.a_2);
		j2SecondGrad.setElement(2, 2, 2 * this.a_1);

		//4th row 
		j2SecondGrad.setElement(3, 0, - (2 * this.a_1) / 3 - (2 * this.a_2) / 3);
		j2SecondGrad.setElement(3, 3, (4 * this.a_2) / 3 + (4 * this.a_1) / 3);
		j2SecondGrad.setElement(3, 4, - (2 * this.a_1) / 3 - (2 * this.a_2) / 3);
		
		//5th row 
		j2SecondGrad.setElement(4, 0, - (2 * this.a_1) / 3 - (2 * this.a_2) / 3);
		j2SecondGrad.setElement(4, 3, - (2 * this.a_1) / 3 - (2 * this.a_2) / 3);
		j2SecondGrad.setElement(4, 4, (4 * this.a_2) / 3 + (4 * this.a_1) / 3);

		//6th row
		j2SecondGrad.setElement(5, 5, (2 * this.a_3) / Math.pow(bendingLength, 2));
		
		//7th row
		j2SecondGrad.setElement(6, 6, (2 * this.a_3) / Math.pow(bendingLength, 2));

		return j2SecondGrad;

	}

	@Override
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
		previous.put(Degeneration.IVAR, 0.0);
		cv.put(Degeneration.IVAR, 0.0);

		previous.put(MicropolarPlaneStrainElastoplasticDamage.DAMAGE, 0.0);
		cv.put(MicropolarPlaneStrainElastoplasticDamage.DAMAGE, 0.0);

		previous.put(MicropolarPlaneStrainElastoplasticDamage.DAMAGE_HARDENING, 0.0);
		cv.put(MicropolarPlaneStrainElastoplasticDamage.DAMAGE_HARDENING, 0.0);

		previous.put(MicropolarPlaneStrainElastoplasticDamage.PLASTIC_STRAIN, new IVector(7));
		cv.put(MicropolarPlaneStrainElastoplasticDamage.PLASTIC_STRAIN, new IVector(7));

		previous.put(MicropolarPlaneStrainElastoplasticDamage.PLASTIC_MULTIPLIER, 0.0);
		cv.put(MicropolarPlaneStrainElastoplasticDamage.PLASTIC_MULTIPLIER, 0.0);

		previous.put(MicropolarPlaneStrainElastoplasticDamage.PLASTIC_HARDENING, 0.0);
		cv.put(MicropolarPlaneStrainElastoplasticDamage.PLASTIC_HARDENING, 0.0);

		cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
	}

	@Override
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(Degeneration.IVAR, cv.get(Degeneration.IVAR));
		previous.put(MicropolarPlaneStrainElastoplasticDamage.DAMAGE, 
				cv.get(MicropolarPlaneStrainElastoplasticDamage.DAMAGE));
		previous.put(MicropolarPlaneStrainElastoplasticDamage.DAMAGE_HARDENING, 
				cv.get(MicropolarPlaneStrainElastoplasticDamage.DAMAGE_HARDENING));
		previous.put(MicropolarPlaneStrainElastoplasticDamage.PLASTIC_STRAIN, 
				new IVector((IVector) cv.get(MicropolarPlaneStrainElastoplasticDamage.PLASTIC_STRAIN)));
		previous.put(MicropolarPlaneStrainElastoplasticDamage.PLASTIC_MULTIPLIER, 
				cv.get(MicropolarPlaneStrainElastoplasticDamage.PLASTIC_MULTIPLIER));
		previous.put(MicropolarPlaneStrainElastoplasticDamage.PLASTIC_HARDENING, 
				cv.get(MicropolarPlaneStrainElastoplasticDamage.PLASTIC_HARDENING));
	}

	/**
	 * Returns the constitutive variables labels.
	 * @return Returns the constitutive variables labels.
	 */
	public String[] getConstitutiveVariablesLabels() {
		String[] labels = new String[6];
		labels[0] = "Plastic_Hardening";
		labels[1] = "Plastic_Thermodynamical_Force";
		labels[2] = "Plastic_Multiplier";
		labels[3] = "Damage";
		labels[4] = "Damage_Hardening";
		labels[5] = "Damage_Thermodynamical_Force";
		return labels;
	}


	//TODO Check if the methods below are needed
	@Override
	public void check(Material mat) throws MaterialNotValid {
		// TODO Auto-generated method stub

	}

	@Override
	public int getNumberOfVariables() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public int getNumberOfPreviousVariables() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public boolean isCombinable(AnalysisModel a) {
		// TODO Auto-generated method stub
		return false;
	}

}
