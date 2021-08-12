/**
 * 
 */
package br.ufmg.dees.insane.materialmedia.constitutivemodel;

import java.util.HashMap;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.ElastoPlasticMaterial;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.MicropolarElastoplasticDamage;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.Hardenable;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * 
 * The class MicropolarPlaneStressElastoplasticDamage represents a micropolar 
 * elastoplastic damage model in a plane-stress state. The stress and strain measures 
 * of the plane-stress micropolar model are given by: 
 * <table>
 * <tr>
 * <td>Sigma = (sigma_xx</td>
 * <td>sigma_xy</td>
 * <td>sigma_yx</td>
 * <td>sigma_yy</td>
 * <td>m_xz</td>
 * <td>m_yz)</td>
 * </tr>
 * </table>
 * <table>
 * <tr>
 * <td>Gamma = (gamma_xx</td>
 * <td>gamma_xy</td>
 * <td>gamma_yx</td>
 * <td>gamma_yy</td>
 * <td>k_xz</td>
 * <td>k_yz)</td>
 * </tr>
 * </table>
 * <p>
 * The effective stresses are given by Sigma* = Sigma / (1 - D), where D is a scalar damage 
 * variable. Considering the strain energy equivalence concept, the secant material 
 * properties are expressed by E^S = (1 - D)^2 E^0. 
 * 
 * <p>
 * 
 * //TODO complete
 * 
 * 
 * @author Lapo Gori
 * @since may 2021
 *
 */
public class MicropolarPlaneStressElastoplasticDamage extends ConstitutiveModel {


	private static final String DAMAGE = "DAMAGE";
	private static final String DAMAGE_HARDENING = "DAMAGE_HARDENING";
	private static final String PLASTIC_HARDENING = "PLASTIC_HARDENING";
	private static final String PLASTIC_STRAIN = "PLASTIC_STRAIN";
	private static final String PLASTIC_MULTIPLIER = "PLASTIC_MULTIPLIER";
	private static final double ZERO = 1e-10;

	private static final double a_1 = 0.25;
	private static final double a_2 = 0.25;
	private static final double a_3 = 0.50;

	public MicropolarPlaneStressElastoplasticDamage() {}

	@Override
	public String getLabel() {
		return "MicropolarPlaneStressElastoplasticDamage";
	}

	@Override
	public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {

		//Get the damage variable
		double damage = (double) cv.get(MicropolarPlaneStressElastoplasticDamage.DAMAGE);

		//Get the hardening modulus and the damage hardening modulus
		double h = ((MicropolarElastoplasticDamage) mat).getHardeningModulus();
		double k = ((MicropolarElastoplasticDamage) mat).getDamageHardeningModulus();

		//Get the elastic matrix
		IMatrix elasticMatrix = am.getDualInternalVariablesOperator(mat.getPs());

		//Get the recoverable strains
		IVector totalStrain = (IVector) cv.get(Degeneration.IVAR);
		IVector plasticStrain = (IVector) cv.get(MicropolarPlaneStressElastoplasticDamage.PLASTIC_STRAIN);
		IVector rcStrain = totalStrain.sub2(plasticStrain);

		//Get the gradient of the plastic loading function
		IVector effectiveStress = elasticMatrix.mul(rcStrain).scale2(Math.pow(1.0 - damage, 2));
		effectiveStress.scale(1.0 / (1.0 - damage));
		double j2 = getJ2(effectiveStress, mat);
		IVector plasticLoadingFuncGradient = this.getPlasticLoadingFunctionGradient(
				effectiveStress, 
				j2,
				mat
				);

		//Get the strain energy
		double strainEnergy = IVector.mul(
				elasticMatrix.mul(rcStrain), rcStrain);

		//Get the contraction of the elastic matrix with two times the gradient of the plastic function
		double factor1 = IVector.mul(
				elasticMatrix.mul(plasticLoadingFuncGradient), plasticLoadingFuncGradient);

		//Get the contraction of the elastic matrix with the gradient of the plastic function and 
		//the recoverable strain
		double factor2 = IVector.mul(
				elasticMatrix.mul(rcStrain), plasticLoadingFuncGradient);

		//Get the matrices composing the tangent part
		IMatrix aux1 = (elasticMatrix.mul(plasticLoadingFuncGradient)).dyadic(elasticMatrix.mul(plasticLoadingFuncGradient));
		aux1.scale(k + 2.0 * strainEnergy);
		IMatrix aux2 = (elasticMatrix.mul(rcStrain)).dyadic(elasticMatrix.mul(rcStrain));
		aux2.scale(2.0 * (h + factor1));
		IMatrix aux3 = (elasticMatrix.mul(plasticLoadingFuncGradient)).dyadic(elasticMatrix.mul(rcStrain));
		aux3.scale(-factor2);
		IMatrix aux4 = (elasticMatrix.mul(rcStrain)).dyadic(elasticMatrix.mul(plasticLoadingFuncGradient));
		aux4.scale(-factor2);

		//Get the factor that multiplies the tangent part of the constitutive matrix
		double factor3 = -Math.pow(1.0 - damage, 2) / ( (h + factor1) * (k + 2.0 * strainEnergy) - factor2 * factor2);

		//Compose the tangent part
		aux1.add(aux2);
		aux1.add(aux3);
		aux1.add(aux4);
		aux1.scale(factor3);

		//Mount the tangent continuous constitutive operator
		IMatrix ct = elasticMatrix.scale2(Math.pow(1.0 - damage, 2));
		ct.add(aux1);


		// TODO Auto-generated method stub
		return ct;
	}

	@Override
	public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		double damage = (double) cv.get(MicropolarPlaneStressElastoplasticDamage.DAMAGE);

		IMatrix elasticMatrix = am.getDualInternalVariablesOperator(mat.getPs());

		return elasticMatrix.scale2(Math.pow(1.0 - damage, 2));
	}

	@Override
	public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat,
			HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {

		//////////////////////////////////////////
		//Elastic predictor
		/////////////////////////////////////////

		//Update the current constitutive variables map with the informed total 
		//strain vector "e".
		cv.put(Degeneration.IVAR, e);
		//Get the material constitutive elastic matrix
		IMatrix elasticMatrix = am.getDualInternalVariablesOperator(mat.getPs());
		//Get the trial damage, equal to the damage at the previous converged step
		double damage = (double) previous.get(MicropolarPlaneStressElastoplasticDamage.DAMAGE);
		//Get the current plastic strain
		IVector plasticStrain = (IVector) previous.get(MicropolarPlaneStressElastoplasticDamage.PLASTIC_STRAIN);
		//Get the current recoverable strain
		IVector recoverableStrain = e.sub2(plasticStrain);
		//Get the trial stress and effective stress: s = (1 - D)^2 E x e
		IVector stress = elasticMatrix.mul(recoverableStrain).scale2(Math.pow(1.0 - damage, 2));
		IVector effectiveStress = stress.scale2(1.0 / (1.0 - damage));
		//Get the trial plastic hardening, equal to the value at the previous converged step
		double plasticHardening = (double) previous.get(MicropolarPlaneStressElastoplasticDamage.PLASTIC_HARDENING);
		double hardeningModulus = ((MicropolarElastoplasticDamage) mat).getHardeningModulus();
		//Get the trial thermodynamical force associated to the plastic hardening
		double plasticThermodynamicalForce = -hardeningModulus * plasticHardening;

		//Check the onset of plasticity
		double j2 = getJ2(effectiveStress, mat);
		double plasticLoadingFunction = this.getPlasticLoadingFunction(j2, 
				plasticThermodynamicalForce, mat);
		//End of elastic predictor

		//////////////////////////////////////////
		//Plastic corrector
		//////////////////////////////////////////
		double plasticMultiplier = 0.0;
//		int counter = 0;
		boolean plasticCorrector = false;
		while (plasticLoadingFunction > 0.0) {//Check the onset of plasticity

			plasticCorrector = true;
//			System.out.println("Entering plastic correction phase: " + counter);
//			counter++;

			/*
			 * Mount the residual vector using (i) the current plastic strain, (ii) the previous 
			 * plastic strain, (iii) the current plastic hardening, (iv) the previous 
			 * plastic hardening, (v) the current effective stress, (vi) the current 
			 * damage variable, (vii) the J2 invariant, (viii) the current plastic multiplies, 
			 * and (ix) the bending length
			 */
			IVector residualVector = this.getResidual(
					plasticStrain, 
					(IVector) previous.get(MicropolarPlaneStressElastoplasticDamage.PLASTIC_STRAIN),
					plasticHardening, 
					(double) previous.get(MicropolarPlaneStressElastoplasticDamage.PLASTIC_HARDENING),
					effectiveStress, 
					damage, 
					j2,
					plasticMultiplier,
					mat);

			//Mount the Hessian matrix
			IMatrix hessianMatrix = this.getHessianMatrix(
					am, 
					mat, 
					effectiveStress, 
					hardeningModulus,
					damage, 
					plasticMultiplier,
					j2
					);
			IMatrix inverseHessian = hessianMatrix.inverse();
			//			IMatrix inverseHessian = hessianMatrix.inverseJama();

			//Get the increment of the plastic multiplier
			IVector plasticLoadingFuncGradient = this.getPlasticLoadingFunctionGradient(
					effectiveStress, 
					j2,
					mat
					);
			IVector plasticFlow = getPlasticFlow(plasticLoadingFuncGradient, damage, plasticMultiplier);
			IVector plasticLoadingFuncGradientWithHardening = new IVector(7);
			for (int i = 0; i < 6; i++) {
				plasticLoadingFuncGradientWithHardening.setElement(
						i, plasticLoadingFuncGradient.getElement(i));
			}
			plasticLoadingFuncGradientWithHardening.setElement(6, -1);
			//			double aux1 = plasticLoadingFuncGradientWithHardening.dot(inverseHessian.mul(residualVector));
			//			double aux2 = plasticLoadingFuncGradientWithHardening.dot(inverseHessian.mul(plasticFlow));
			double plasticMultiplierIncrement  = (plasticLoadingFunction 
					- plasticLoadingFuncGradientWithHardening.dot(inverseHessian.mul(residualVector))) 
					/ (plasticLoadingFuncGradientWithHardening.dot(inverseHessian.mul(plasticFlow)));

			//Get the stress and thermodynamical force increment
			IVector effectiveStressAndThermForceIncrement = inverseHessian.mul(residualVector);
			effectiveStressAndThermForceIncrement.scale(-1.0);
			effectiveStressAndThermForceIncrement.sub((inverseHessian.mul(plasticFlow)).scale2(plasticMultiplierIncrement));
//			IVector effectiveStressAndThermForceIncrement = (inverseHessian.mul(residualVector).scale2(-1.0)).
//					sub2(inverseHessian.mul(plasticFlow).scale2(plasticMultiplierIncrement));

			//Get the plastic strain and hardening parameters increment
			IMatrix inverseSecantOp = this.getInverseSecantOperator(am, mat, damage, hardeningModulus);
			IVector plasticStateIncrement = inverseSecantOp.mul(effectiveStressAndThermForceIncrement);
			plasticStateIncrement.scale(-1.0);

			//////////////////////////////////////
			//Update the plastic state:

			//Update the plastic multiplier
			plasticMultiplier += plasticMultiplierIncrement;

			//Update the plastic strain and the plastic hardening
			for (int i = 0; i < am.getNumberOfInternalVariables(); i++) {
				plasticStrain.setElement(i, plasticStrain.getElement(i) + plasticStateIncrement.getElement(i));
			}
			plasticHardening += plasticStateIncrement.getElement(am.getNumberOfInternalVariables());

			//Update the effective stress and thermodynamical force
			stress= elasticMatrix.mul(e.sub2(plasticStrain)).scale2(Math.pow(1.0 - damage, 2));
			effectiveStress = stress.scale2(1.0 / (1.0 - damage));
			//Get the trial thermodynamical force associated to the plastic hardening
			hardeningModulus = ((MicropolarElastoplasticDamage) mat).getHardeningModulus();
			//			hardeningModulus = ((Hardenable) mat).getInelasticModulus(plasticHardening);
			plasticThermodynamicalForce = -hardeningModulus * plasticHardening;

			//Update the J2 and check the loading function
			j2 = getJ2(effectiveStress, mat);
			plasticLoadingFunction = this.getPlasticLoadingFunction(j2, 
					plasticThermodynamicalForce, mat);		
		}//End of plastic corrector

		//		System.out.println("Elastic domain size: " + (plasticThermodynamicalForce));

		cv.put(MicropolarPlaneStressElastoplasticDamage.PLASTIC_STRAIN, plasticStrain);
		cv.put(MicropolarPlaneStressElastoplasticDamage.PLASTIC_HARDENING, plasticHardening);
		
		if (plasticCorrector) {
			System.out.println("Plastic corrector phase:");
			System.out.println("Plastic hardening: " + (plasticHardening));
		}


		//////////////////////////////////////////
		//Damage corrector
		/////////////////////////////////////////

		//Get the trial thermodynamical forces associated to the damage variable 
		//and to the damage hardening
		recoverableStrain = e.sub2(plasticStrain);
		double strainEnergy = IVector.mul(
				elasticMatrix.mul(recoverableStrain), recoverableStrain);
		double damageThForce = (1.0 - damage) * strainEnergy;
		double damageHardening = (double) cv.get(MicropolarPlaneStressElastoplasticDamage.DAMAGE_HARDENING);
		double damageHardeningModulus = ((MicropolarElastoplasticDamage) mat).getDamageHardeningModulus();
		double damageHardeningThForce = - damageHardeningModulus * damageHardening;

		//Check the onset of damage
		double damageLoadingFunction = this.getDamageLoadingFunction(mat, damageThForce, 
				damageHardeningThForce);

		double damageMultiplier = 0.0;
		while (damageLoadingFunction > 0.0) {

			System.out.println("Entering damage correction phase");

			//Damage and damage hardening residuals
			double damageResidual = -damage 
					+ (double) previous.get(MicropolarPlaneStressElastoplasticDamage.DAMAGE) 
					+ damageMultiplier;
			double damageHardeningResidual = -damageHardening 
					+ (double) previous.get(MicropolarPlaneStressElastoplasticDamage.DAMAGE_HARDENING) 
					- damageMultiplier;

			double damageMultiplierIncrement = (damageLoadingFunction 
					- (
							2.0 * strainEnergy * damageResidual - damageHardeningModulus * damageHardeningResidual) 
					) / (2.0 * strainEnergy + damageHardeningModulus);

			//Update the damage and damage hardening variables
			damage += damageMultiplierIncrement;
			damageHardening -= damageMultiplierIncrement;

			//Update the thermodynamical forces
			damageThForce = (1.0 - damage) * strainEnergy;
			damageHardeningThForce = - damageHardeningModulus * damageHardening;

			//Check the damage loading function
			damageLoadingFunction = this.getDamageLoadingFunction(mat, damageThForce, 
					damageHardeningThForce);

		}//End of damage corrector
		cv.put(MicropolarPlaneStressElastoplasticDamage.DAMAGE, damage);
		cv.put(MicropolarPlaneStressElastoplasticDamage.DAMAGE_HARDENING, damageHardening);

		//Return the nominal stress
		stress= elasticMatrix.mul(e.sub2(plasticStrain)).scale2(Math.pow(1.0 - damage, 2));
		return stress;
	}



	private double getDamageLoadingFunction(Material mat, 
			double damageThForce, double damageHardeningThForce) {

		double yieldDamageThForce = ((MicropolarElastoplasticDamage) mat).getYieldDamageThermodynamicalForce();
		double f = damageThForce - (damageHardeningThForce + yieldDamageThForce);

		return f;
	}

	private IMatrix getInverseSecantOperator(AnalysisModel am, Material mat, 
			double damage, double hardeningModulus) {

		IMatrix invSecOp = new IMatrix(7, 7);

		IMatrix invSecantConstMat = am.getCompliance(mat.getPs());
		invSecantConstMat.scale(1.0 / (1.0 - damage));

		invSecantConstMat.copySubMatrix(0, 0, 6, 6, 0, 0, invSecOp);
		invSecOp.setElement(6, 6, 1.0 / hardeningModulus);


		return invSecOp;
	}

	private IVector getPlasticFlow(IVector plasticLoadingFuncGradient, 
			double damage, double plasticMultiplier) {

		IVector plasticFlow = new IVector(7);

		for (int i = 0; i < 6; i++) {
			plasticFlow.setElement(
					i, plasticLoadingFuncGradient.getElement(i) / (1.0 - damage));
		}
		plasticFlow.setElement(6, -1.0);

		return plasticFlow;
	}

	/**
	 * Revised.
	 * 
	 * @param eS
	 * @param j2
	 * @param mat
	 * @return
	 */
	private IVector getPlasticLoadingFunctionGradient(
			IVector eS, 
			double j2,
			Material mat) {

		IVector df = new IVector(6);
		
		if (j2 < ZERO) {
			df.scale(0.0);
			return df;
		} else {
			double bendingLength = mat.getPs().getElement(0, 3);
			double bL2 = Math.pow(bendingLength, 2);
			double s11 = eS.getElement(0);
			double s12 = eS.getElement(1);
			double s21 = eS.getElement(2);
			double s22 = eS.getElement(3);
			double m13 = eS.getElement(4);
			double m23 = eS.getElement(5);
			
			double a = (a_2 * ( 
					(s11/3 + s12/3 + s21/3 - (2*s22)/3) * (s11/3 + s12/3 + s21/3 - (2*s22)/3)
					+ (- (2*s11)/3 + s12/3 + s21/3 + s22/3) * (- (2*s11)/3 + s12/3 + s21/3 + s22/3)
					+ 2*s12*s21) 
					+ a_1 * ( 
					(s11/3 + s12/3 + s21/3 - (2*s22)/3) * (s11/3 + s12/3 + s21/3 - (2*s22)/3) 
					+ (- (2*s11)/3 + s12/3 + s21/3 + s22/3) * (- (2*s11)/3 + s12/3 + s21/3 + s22/3)
					+ s12 * s12 + s21 * s21) + (a_3 * (m13 * m13 + m23 * m23)) 
					/ (bendingLength * bendingLength));
			
			double b = (a_2 * (
					(s11/3 + s12/3 + s21/3 - (2*s22)/3) * (s11/3 + s12/3 + s21/3 - (2*s22)/3)
					+ (- (2*s11)/3 + s12/3 + s21/3 + s22/3) * (- (2*s11)/3 + s12/3 + s21/3 + s22/3)
					+ 2 * s12 * s21) 
					+ a_1 * ( 
					(s11/3 + s12/3 + s21/3 - (2*s22)/3) * (s11/3 + s12/3 + s21/3 - (2*s22)/3)
					+ (- (2*s11)/3 + s12/3 + s21/3 + s22/3) * (- (2*s11)/3 + s12/3 + s21/3 + s22/3)
					+ s12 * s12 + s21 * s21) + (a_3*(m13 * m13 + m23 * m23))/bL2);
			
			df.setElement(0, -(Math.pow(3.0, 0.5) * 
			((- (10*s11)/9 + (2*s12)/9 + (2*s21)/9 + (8*s22)/9)*a_2 + (- (10*s11)/9 + (2*s12)/9 + (2*s21)/9 + (8*s22)/9)*a_1))/(2* Math.pow(a, 0.5)));
			df.setElement(1, -(Math.pow(3.0, 0.5) * 
			(((2*s11)/9 - (4*s12)/9 - (22*s21)/9 + (2*s22)/9)*a_2 + ((2*s11)/9 - (22*s12)/9 - (4*s21)/9 + (2*s22)/9)*a_1))/(2* Math.pow(a, 0.5)));
			df.setElement(2, -(Math.pow(3.0, 0.5) * 
			(((2*s11)/9 - (22*s12)/9 - (4*s21)/9 + (2*s22)/9)*a_2 + ((2*s11)/9 - (4*s12)/9 - (22*s21)/9 + (2*s22)/9)*a_1))/(2* Math.pow(a, 0.5) ));
			df.setElement(3, -(Math.pow(3.0, 0.5) * 
			(((8*s11)/9 + (2*s12)/9 + (2*s21)/9 - (10*s22)/9)*a_2 + ((8*s11)/9 + (2*s12)/9 + (2*s21)/9 - (10*s22)/9)*a_1))/(2* Math.pow(a, 0.5)));

			df.setElement(4, (Math.pow(3.0, 0.5) * a_3 * m13) / (bL2 * Math.pow(b, 0.5)));
			df.setElement(5, (Math.pow(3.0, 0.5) * a_3 * m23) / (bL2 * Math.pow(b, 0.5)));
			  
			
			return df;
		}
		
	}

	private IMatrix getPlasticLoadingFunctionSecondGradient(IVector eS, 
			double j2,
			Material mat) {

		IMatrix ddfp = new IMatrix(6, 6);
		
		double bendingLength = mat.getPs().getElement(0, 3);
		double bL2 = Math.pow(bendingLength, 2);
		double s11 = eS.getElement(0);
		double s12 = eS.getElement(1);
		double s21 = eS.getElement(2);
		double s22 = eS.getElement(3);
		double m13 = eS.getElement(4);
		double m23 = eS.getElement(5);
		
		ddfp.setElement(0, 0, (Math.pow(3, 0.5)*((10*a_2)/9 + (10*a_1)/9))/(2*(a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^(1/2)) - (Math.pow(3, 0.5)*((- (10*s11)/9 + (2*s12)/9 + (2*s21)/9 + (8*s22)/9)*a_2 + (- (10*s11)/9 + (2*s12)/9 + (2*s21)/9 + (8*s22)/9)*a_1)^2)/(4*((a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^3)^(1/2)));
		ddfp.setElement(0, 1, - (Math.pow(3, 0.5)*((2*a_2)/9 + (2*a_1)/9))/(2*(a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^(1/2)) - (Math.pow(3, 0.5)*((- (10*s11)/9 + (2*s12)/9 + (2*s21)/9 + (8*s22)/9)*a_2 + (- (10*s11)/9 + (2*s12)/9 + (2*s21)/9 + (8*s22)/9)*a_1)*(((2*s11)/9 - (4*s12)/9 - (22*s21)/9 + (2*s22)/9)*a_2 + ((2*s11)/9 - (22*s12)/9 - (4*s21)/9 + (2*s22)/9)*a_1))/(4*((a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^3)^(1/2)));
		ddfp.setElement(0, 2, - (Math.pow(3, 0.5)*((2*a_2)/9 + (2*a_1)/9))/(2*(a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^(1/2)) - (Math.pow(3, 0.5)*((- (10*s11)/9 + (2*s12)/9 + (2*s21)/9 + (8*s22)/9)*a_2 + (- (10*s11)/9 + (2*s12)/9 + (2*s21)/9 + (8*s22)/9)*a_1)*(((2*s11)/9 - (22*s12)/9 - (4*s21)/9 + (2*s22)/9)*a_2 + ((2*s11)/9 - (4*s12)/9 - (22*s21)/9 + (2*s22)/9)*a_1))/(4*((a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^3)^(1/2)));
		ddfp.setElement(0, 3, - (Math.pow(3, 0.5)*((8*a_2)/9 + (8*a_1)/9))/(2*(a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^(1/2)) - (Math.pow(3, 0.5)*(((8*s11)/9 + (2*s12)/9 + (2*s21)/9 - (10*s22)/9)*a_2 + ((8*s11)/9 + (2*s12)/9 + (2*s21)/9 - (10*s22)/9)*a_1)*((- (10*s11)/9 + (2*s12)/9 + (2*s21)/9 + (8*s22)/9)*a_2 + (- (10*s11)/9 + (2*s12)/9 + (2*s21)/9 + (8*s22)/9)*a_1))/(4*((a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^3)^(1/2)));
		ddfp.setElement(0, 4, (Math.pow(3, 0.5)*a_3*m13*((- (10*s11)/9 + (2*s12)/9 + (2*s21)/9 + (8*s22)/9)*a_2 + (- (10*s11)/9 + (2*s12)/9 + (2*s21)/9 + (8*s22)/9)*a_1))/(2*bL2*((a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^3)^(1/2)));
		ddfp.setElement(0, 5, (Math.pow(3, 0.5)*a_3*m23*((- (10*s11)/9 + (2*s12)/9 + (2*s21)/9 + (8*s22)/9)*a_2 + (- (10*s11)/9 + (2*s12)/9 + (2*s21)/9 + (8*s22)/9)*a_1))/(2*bL2*((a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^3)^(1/2)));
		
		ddfp.setElement(1, 0, - (Math.pow(3, 0.5)*((2*a_2)/9 + (2*a_1)/9))/(2*(a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^(1/2)) - (Math.pow(3, 0.5)*((- (10*s11)/9 + (2*s12)/9 + (2*s21)/9 + (8*s22)/9)*a_2 + (- (10*s11)/9 + (2*s12)/9 + (2*s21)/9 + (8*s22)/9)*a_1)*(((2*s11)/9 - (4*s12)/9 - (22*s21)/9 + (2*s22)/9)*a_2 + ((2*s11)/9 - (22*s12)/9 - (4*s21)/9 + (2*s22)/9)*a_1))/(4*((a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^3)^(1/2)));
		ddfp.setElement(1, 1, (Math.pow(3, 0.5)*((4*a_2)/9 + (22*a_1)/9))/(2*(a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^(1/2)) - (Math.pow(3, 0.5)*(((2*s11)/9 - (4*s12)/9 - (22*s21)/9 + (2*s22)/9)*a_2 + ((2*s11)/9 - (22*s12)/9 - (4*s21)/9 + (2*s22)/9)*a_1)^2)/(4*((a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^3)^(1/2)));
		ddfp.setElement(1, 2, (Math.pow(3, 0.5)*((22*a_2)/9 + (4*a_1)/9))/(2*(a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^(1/2)) - (Math.pow(3, 0.5)*(((2*s11)/9 - (22*s12)/9 - (4*s21)/9 + (2*s22)/9)*a_2 + ((2*s11)/9 - (4*s12)/9 - (22*s21)/9 + (2*s22)/9)*a_1)*(((2*s11)/9 - (4*s12)/9 - (22*s21)/9 + (2*s22)/9)*a_2 + ((2*s11)/9 - (22*s12)/9 - (4*s21)/9 + (2*s22)/9)*a_1))/(4*((a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^3)^(1/2)));
		ddfp.setElement(1, 3, - (Math.pow(3, 0.5)*((2*a_2)/9 + (2*a_1)/9))/(2*(a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^(1/2)) - (Math.pow(3, 0.5)*(((8*s11)/9 + (2*s12)/9 + (2*s21)/9 - (10*s22)/9)*a_2 + ((8*s11)/9 + (2*s12)/9 + (2*s21)/9 - (10*s22)/9)*a_1)*(((2*s11)/9 - (4*s12)/9 - (22*s21)/9 + (2*s22)/9)*a_2 + ((2*s11)/9 - (22*s12)/9 - (4*s21)/9 + (2*s22)/9)*a_1))/(4*((a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^3)^(1/2)));
		ddfp.setElement(1, 4, (Math.pow(3, 0.5)*a_3*m13*(((2*s11)/9 - (4*s12)/9 - (22*s21)/9 + (2*s22)/9)*a_2 + ((2*s11)/9 - (22*s12)/9 - (4*s21)/9 + (2*s22)/9)*a_1))/(2*bL2*((a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^3)^(1/2)));
		ddfp.setElement(1, 5, (Math.pow(3, 0.5)*a_3*m23*(((2*s11)/9 - (4*s12)/9 - (22*s21)/9 + (2*s22)/9)*a_2 + ((2*s11)/9 - (22*s12)/9 - (4*s21)/9 + (2*s22)/9)*a_1))/(2*bL2*((a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^3)^(1/2)));
		
		ddfp.setElement(2, 0, - (Math.pow(3, 0.5)*((2*a_2)/9 + (2*a_1)/9))/(2*(a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^(1/2)) - (Math.pow(3, 0.5)*((- (10*s11)/9 + (2*s12)/9 + (2*s21)/9 + (8*s22)/9)*a_2 + (- (10*s11)/9 + (2*s12)/9 + (2*s21)/9 + (8*s22)/9)*a_1)*(((2*s11)/9 - (22*s12)/9 - (4*s21)/9 + (2*s22)/9)*a_2 + ((2*s11)/9 - (4*s12)/9 - (22*s21)/9 + (2*s22)/9)*a_1))/(4*((a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^3)^(1/2)));
		ddfp.setElement(2, 1, (Math.pow(3, 0.5)*((22*a_2)/9 + (4*a_1)/9))/(2*(a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^(1/2)) - (Math.pow(3, 0.5)*(((2*s11)/9 - (22*s12)/9 - (4*s21)/9 + (2*s22)/9)*a_2 + ((2*s11)/9 - (4*s12)/9 - (22*s21)/9 + (2*s22)/9)*a_1)*(((2*s11)/9 - (4*s12)/9 - (22*s21)/9 + (2*s22)/9)*a_2 + ((2*s11)/9 - (22*s12)/9 - (4*s21)/9 + (2*s22)/9)*a_1))/(4*((a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^3)^(1/2)));
		ddfp.setElement(2, 2, (Math.pow(3, 0.5)*((4*a_2)/9 + (22*a_1)/9))/(2*(a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^(1/2)) - (Math.pow(3, 0.5)*(((2*s11)/9 - (22*s12)/9 - (4*s21)/9 + (2*s22)/9)*a_2 + ((2*s11)/9 - (4*s12)/9 - (22*s21)/9 + (2*s22)/9)*a_1)^2)/(4*((a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^3)^(1/2)));
		ddfp.setElement(2, 3, - (Math.pow(3, 0.5)*((2*a_2)/9 + (2*a_1)/9))/(2*(a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^(1/2)) - (Math.pow(3, 0.5)*(((8*s11)/9 + (2*s12)/9 + (2*s21)/9 - (10*s22)/9)*a_2 + ((8*s11)/9 + (2*s12)/9 + (2*s21)/9 - (10*s22)/9)*a_1)*(((2*s11)/9 - (22*s12)/9 - (4*s21)/9 + (2*s22)/9)*a_2 + ((2*s11)/9 - (4*s12)/9 - (22*s21)/9 + (2*s22)/9)*a_1))/(4*((a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^3)^(1/2)));
		ddfp.setElement(2, 4, (Math.pow(3, 0.5)*a_3*m13*(((2*s11)/9 - (22*s12)/9 - (4*s21)/9 + (2*s22)/9)*a_2 + ((2*s11)/9 - (4*s12)/9 - (22*s21)/9 + (2*s22)/9)*a_1))/(2*bL2*((a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^3)^(1/2)));
		ddfp.setElement(2, 5, (Math.pow(3, 0.5)*a_3*m23*(((2*s11)/9 - (22*s12)/9 - (4*s21)/9 + (2*s22)/9)*a_2 + ((2*s11)/9 - (4*s12)/9 - (22*s21)/9 + (2*s22)/9)*a_1))/(2*bL2*((a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^3)^(1/2))); 
		
		ddfp.setElement(3, 0, - (Math.pow(3, 0.5)*((8*a_2)/9 + (8*a_1)/9))/(2*(a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^(1/2)) - (Math.pow(3, 0.5)*(((8*s11)/9 + (2*s12)/9 + (2*s21)/9 - (10*s22)/9)*a_2 + ((8*s11)/9 + (2*s12)/9 + (2*s21)/9 - (10*s22)/9)*a_1)*((- (10*s11)/9 + (2*s12)/9 + (2*s21)/9 + (8*s22)/9)*a_2 + (- (10*s11)/9 + (2*s12)/9 + (2*s21)/9 + (8*s22)/9)*a_1))/(4*((a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^3)^(1/2)));
		ddfp.setElement(3, 1, - (Math.pow(3, 0.5)*((2*a_2)/9 + (2*a_1)/9))/(2*(a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^(1/2)) - (Math.pow(3, 0.5)*(((8*s11)/9 + (2*s12)/9 + (2*s21)/9 - (10*s22)/9)*a_2 + ((8*s11)/9 + (2*s12)/9 + (2*s21)/9 - (10*s22)/9)*a_1)*(((2*s11)/9 - (4*s12)/9 - (22*s21)/9 + (2*s22)/9)*a_2 + ((2*s11)/9 - (22*s12)/9 - (4*s21)/9 + (2*s22)/9)*a_1))/(4*((a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^3)^(1/2)));
		ddfp.setElement(3, 2, - (Math.pow(3, 0.5)*((2*a_2)/9 + (2*a_1)/9))/(2*(a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^(1/2)) - (Math.pow(3, 0.5)*(((8*s11)/9 + (2*s12)/9 + (2*s21)/9 - (10*s22)/9)*a_2 + ((8*s11)/9 + (2*s12)/9 + (2*s21)/9 - (10*s22)/9)*a_1)*(((2*s11)/9 - (22*s12)/9 - (4*s21)/9 + (2*s22)/9)*a_2 + ((2*s11)/9 - (4*s12)/9 - (22*s21)/9 + (2*s22)/9)*a_1))/(4*((a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^3)^(1/2)));
		ddfp.setElement(3, 3, (Math.pow(3, 0.5)*((10*a_2)/9 + (10*a_1)/9))/(2*(a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^(1/2)) - (Math.pow(3, 0.5)*(((8*s11)/9 + (2*s12)/9 + (2*s21)/9 - (10*s22)/9)*a_2 + ((8*s11)/9 + (2*s12)/9 + (2*s21)/9 - (10*s22)/9)*a_1)^2)/(4*((a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^3)^(1/2)));
		ddfp.setElement(3, 4, (Math.pow(3, 0.5)*a_3*m13*(((8*s11)/9 + (2*s12)/9 + (2*s21)/9 - (10*s22)/9)*a_2 + ((8*s11)/9 + (2*s12)/9 + (2*s21)/9 - (10*s22)/9)*a_1))/(2*bL2*((a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^3)^(1/2)));
		ddfp.setElement(3, 5, (Math.pow(3, 0.5)*a_3*m23*(((8*s11)/9 + (2*s12)/9 + (2*s21)/9 - (10*s22)/9)*a_2 + ((8*s11)/9 + (2*s12)/9 + (2*s21)/9 - (10*s22)/9)*a_1))/(2*bL2*((a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^3)^(1/2)));
		
		ddfp.setElement(4, 0, (Math.pow(3, 0.5)*a_3*m13*((- (10*s11)/9 + (2*s12)/9 + (2*s21)/9 + (8*s22)/9)*a_2 + (- (10*s11)/9 + (2*s12)/9 + (2*s21)/9 + (8*s22)/9)*a_1))/(2*bL2*((a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^3)^(1/2)));
		ddfp.setElement(4, 1, (Math.pow(3, 0.5)*a_3*m13*(((2*s11)/9 - (4*s12)/9 - (22*s21)/9 + (2*s22)/9)*a_2 + ((2*s11)/9 - (22*s12)/9 - (4*s21)/9 + (2*s22)/9)*a_1))/(2*bL2*((a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^3)^(1/2)));
		ddfp.setElement(4, 2, (Math.pow(3, 0.5)*a_3*m13*(((2*s11)/9 - (22*s12)/9 - (4*s21)/9 + (2*s22)/9)*a_2 + ((2*s11)/9 - (4*s12)/9 - (22*s21)/9 + (2*s22)/9)*a_1))/(2*bL2*((a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^3)^(1/2)));
		ddfp.setElement(4, 3, (Math.pow(3, 0.5)*a_3*m13*(((8*s11)/9 + (2*s12)/9 + (2*s21)/9 - (10*s22)/9)*a_2 + ((8*s11)/9 + (2*s12)/9 + (2*s21)/9 - (10*s22)/9)*a_1))/(2*bL2*((a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^3)^(1/2)));
		ddfp.setElement(4, 4, (Math.pow(3, 0.5)*a_3)/(bL2*(a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^(1/2)) - (Math.pow(3, 0.5)*a_3^2*m13^2)/(Lb^4*((a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^3)^(1/2)));
		ddfp.setElement(4, 5, -(Math.pow(3, 0.5)*a_3^2*m13*m23)/(Lb^4*((a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^3)^(1/2)));
		
		ddfp.setElement(5, 0, (Math.pow(3, 0.5)*a_3*m23*((- (10*s11)/9 + (2*s12)/9 + (2*s21)/9 + (8*s22)/9)*a_2 + (- (10*s11)/9 + (2*s12)/9 + (2*s21)/9 + (8*s22)/9)*a_1))/(2*bL2*((a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^3)^(1/2)));
		ddfp.setElement(5, 1, (Math.pow(3, 0.5)*a_3*m23*(((2*s11)/9 - (4*s12)/9 - (22*s21)/9 + (2*s22)/9)*a_2 + ((2*s11)/9 - (22*s12)/9 - (4*s21)/9 + (2*s22)/9)*a_1))/(2*bL2*((a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^3)^(1/2)));
		ddfp.setElement(5, 2, (Math.pow(3, 0.5)*a_3*m23*(((2*s11)/9 - (22*s12)/9 - (4*s21)/9 + (2*s22)/9)*a_2 + ((2*s11)/9 - (4*s12)/9 - (22*s21)/9 + (2*s22)/9)*a_1))/(2*bL2*((a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^3)^(1/2)));
		ddfp.setElement(5, 3, (Math.pow(3, 0.5)*a_3*m23*(((8*s11)/9 + (2*s12)/9 + (2*s21)/9 - (10*s22)/9)*a_2 + ((8*s11)/9 + (2*s12)/9 + (2*s21)/9 - (10*s22)/9)*a_1))/(2*bL2*((a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^3)^(1/2)));
		ddfp.setElement(5, 4, -(Math.pow(3, 0.5)*a_3^2*m13*m23)/(Lb^4*((a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^3)^(1/2)));
		ddfp.setElement(5, 5, (Math.pow(3, 0.5)*a_3)/(bL2*(a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^(1/2)) - (Math.pow(3, 0.5)*a_3^2*m23^2)/(Lb^4*((a_2*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + 2*s12*s21) + a_1*((s11/3 + s12/3 + s21/3 - (2*s22)/3)^2 + (- (2*s11)/3 + s12/3 + s21/3 + s22/3)^2 + s12^2 + s21^2) + (a_3*(m13^2 + m23^2))/bL2)^3)^(1/2)));

		//Getting the second gradient of J2
//		IMatrix ddj2 = this.getJ2SecondGradient(eS, mat);
//		//Getting the first gradient of J2
//		IVector dj2 = this.getJ2Gradient(eS, mat);
//
//		//Setting the multiplying factors
//		double fac1 = 3.0 / (2.0 * Math.pow(3.0 * j2, 0.5));
//		double fac2 = -3.0 / (4.0 * Math.pow(3.0 * j2 * j2 * j2, 0.5));
//
//		//The tensor product of the first gradient of the loading function
//		IMatrix dj2Tdj2 = dj2.dyadic(dj2);
//
//		ddfp = ddj2.scale2(fac1);
//		ddfp.add(dj2Tdj2.scale2(fac2));

		return ddfp;
	}

	private IMatrix getHessianMatrix(AnalysisModel am, 
			Material mat, IVector effectiveStress, double hardeningModulus,
			double damage, double plasticMultiplier, double j2) {

		//Initialization of the Hessian matrix with size 7 x 7
		IMatrix hessian = new IMatrix(7, 7);
		/*
		 * The Hessian matrix is composed by the following blocks:
		 * |a|b|0|
		 * |c|d|0|
		 * |0|0|e|
		 */

		/////////////////////////////////////////
		//1 - Mount the block containing "a", "b", "c" and "d", with size 6 x 6

		//Getting the secant constitutive matrix 
		//		IMatrix secantConstMat = am.getDualInternalVariablesOperator(mat.getPs());
		IMatrix invSecantConstMat = am.getCompliance(mat.getPs());
		//Scale the secant constitutive matrix by the scalar damage
		invSecantConstMat.scale(1.0 / (1.0 - damage));

		//Getting the second gradient of the plastic loading function
		IMatrix loadFunc2Grad = this.getPlasticLoadingFunctionSecondGradient(
				effectiveStress, j2, mat);
		//Scale the second gradient of the plastic loading function by the 
		//scalar damage variable and by the plastic multiplier
		loadFunc2Grad.scale(plasticMultiplier / (1.0 - damage));
		//Add the second gradient of the loading function to the inverse of the
		//secant constitutive matrix
		invSecantConstMat.add(loadFunc2Grad);

		/////////////////////////////////////////
		//2 - Copy the block above into the hessian matrix and add the plastic hardening
		invSecantConstMat.copySubMatrix(0, 0, 6, 6, 0, 0, hessian);
		hessian.setElement(6, 6, 1.0 / hardeningModulus);

		return hessian;
	}

	/**
	 * Returns the residual vector
	 * 
	 * @param plasticStrain
	 * @param previousPlasticStrain
	 * @param plasticHardening
	 * @param previousPlasticHardening
	 * @param effS
	 * @param damage
	 * @param j2
	 * @param plasticMultiplier
	 * @param bendingLength
	 * @return
	 */
	private IVector getResidual(IVector plasticStrain, IVector previousPlasticStrain, 
			double plasticHardening, double previousPlasticHardening,
			IVector effS, double damage, double j2, 
			double plasticMultiplier, Material mat) {
		
		//Get the previous plastic state minus the current plastic state
		IVector residual = new IVector(7); 
		for (int i = 0; i < 6; i++) {
			residual.setElement(i, previousPlasticStrain.getElement(i) - plasticStrain.getElement(i));
		}
		residual.setElement(6, -plasticHardening + previousPlasticHardening);
		
		//Get the plastic flow and scale it by the plastic multiplier
		IVector plasticFlow = this.getPlasticFlow(
				this.getPlasticLoadingFunctionGradient(effS, j2, mat), 
				damage, plasticMultiplier);
		plasticFlow.scale(plasticMultiplier);
		
		residual.add(plasticFlow);

//		//Mount the part associated to the micropolar strain measures, i.e. the first six terms of 
//		//the residual vector
//		IVector plasticFlowPart = new IVector(6);
//		//The derivative of the plastic loading function w.r.t. J2
//		double df_dJ2 = 3.0 / (2.0 * Math.pow(3.0 * j2, 0.5));
//
//		plasticFlowPart.setElement(0, plasticMultiplier * df_dJ2 / (1.0 - damage) 
//				* (a_1 + a_2) * (10.0 * effS.getElement(0) - 8.0 * effS.getElement(3)) / 9.0); 
//		plasticFlowPart.setElement(1, plasticMultiplier * df_dJ2 / (1.0 - damage) 
//				* (2.0 * a_1 * effS.getElement(1) + 2.0 * a_2 * effS.getElement(2))); 
//		plasticFlowPart.setElement(2, plasticMultiplier * df_dJ2 / (1.0 - damage) 
//				* (2.0 * a_2 * effS.getElement(1) + 2.0 * a_1 * effS.getElement(2))); 
//		plasticFlowPart.setElement(3, plasticMultiplier * df_dJ2 / (1.0 - damage) 
//				* (a_1 + a_2) * (10.0 * effS.getElement(3) - 8.0 * effS.getElement(0)) / 9.0); 
//		plasticFlowPart.setElement(4, plasticMultiplier * df_dJ2 / (1.0 - damage) 
//				* 2.0 * a_3 * effS.getElement(4) / Math.pow(bendingLength, 2)); 
//		plasticFlowPart.setElement(5, plasticMultiplier * df_dJ2 / (1.0 - damage) 
//				* 2.0 * a_3 * effS.getElement(5) / Math.pow(bendingLength, 2)); 
//
//		IVector strainResidual = plasticStrain.scale2(-1.0).add2(previousPlasticStrain).add2(plasticFlowPart);
//		IVector residual = new IVector(7);
//		for (int i = 0; i < 6; i++) {
//			residual.setElement(i, strainResidual.getElement(i));
//		}
//		residual.setElement(6, -plasticHardening + previousPlasticHardening - plasticMultiplier);

		return residual;
	}

	/**
	 * Evaluate the plastic loading function for the informed J2 invariant and informed 
	 * thermodynamical force.
	 * 
	 * @param j2 the J2 invariant of the micropolar theory
	 * @param plasticThermodynamicalForce the thermodynamical force associated to the plastic hardening
	 * @param mat the material
	 * @return
	 */
	private double getPlasticLoadingFunction(double j2,  
			double plasticThermodynamicalForce, Material mat) {

		double yieldStress = ((MicropolarElastoplasticDamage) mat).getYieldStress();
		//				mat.getMaterialValues(ElastoPlasticMaterial.YIELDING);
		double f = Math.pow(3.0 * j2, 0.5) - (plasticThermodynamicalForce + yieldStress);

		return f;
	}

	/**
	 * Returns the second invariant of the generalised stress tensor of the 
	 * micropolar formulation, defined as:
	 * 
	 * Revised
	 * 
	 * @param eS the effective stress vector, ordered as sxx sxy syx syy mxz myz
	 * @param mat the material
	 * @return
	 */
	private double getJ2(IVector eS, Material mat) {
		double bendingLength = mat.getPs().getElement(0, 3);
		//the effective stress is ordered as: sxx sxy syx syy mxz myz)
		double s11 = eS.getElement(0);
		double s12 = eS.getElement(1);
		double s21 = eS.getElement(2);
		double s22 = eS.getElement(3);
		double m13 = eS.getElement(4);
		double m23 = eS.getElement(5);
		
		double j2 = a_2 * ( 
				(- (2*s22)/3 + s21/3 + s12/3 + s11/3) * (- (2*s22)/3 + s21/3 + s12/3 + s11/3)
				+ (- (2*s11)/3 + s22/3 + s21/3 + s12/3) * (- (2*s11)/3 + s22/3 + s21/3 + s12/3)
				+ 2*s12*s21
				) 
				+ a_1 * (
				(- (2*s22)/3 + s21/3 + s12/3 + s11/3) * (- (2*s22)/3 + s21/3 + s12/3 + s11/3)
				+ (- (2*s11)/3 + s22/3 + s21/3 + s12/3) * (- (2*s11)/3 + s22/3 + s21/3 + s12/3)
				+ s12 * s12 + s21 * s21
				) 
				+ ( a_3 * (m23 * m23 + m13 * m13) ) / (bendingLength * bendingLength);
		return j2;
	}

	/**
	 * Revised.
	 * 
	 * @param eS
	 * @param mat
	 * @return
	 */
	private IVector getJ2Gradient(IVector eS, Material mat) {
		IVector dj2 = new IVector(6);
		double bendingLength = mat.getPs().getElement(0, 3);
		
		double s11 = eS.getElement(0);
		double s12 = eS.getElement(1);
		double s21 = eS.getElement(2);
		double s22 = eS.getElement(3);
		double m13 = eS.getElement(4);
		double m23 = eS.getElement(5);
		
		dj2.setElement(0, ((10*s11)/9 - (2*s12)/9 - (2*s21)/9 - (8*s22)/9)*a_2 + ((10*s11)/9 - (2*s12)/9 - (2*s21)/9 - (8*s22)/9)*a_1);
		dj2.setElement(1, (- (2*s11)/9 + (4*s12)/9 + (22*s21)/9 - (2*s22)/9)*a_2 + (- (2*s11)/9 + (22*s12)/9 + (4*s21)/9 - (2*s22)/9)*a_1);
		dj2.setElement(2, (- (2*s11)/9 + (22*s12)/9 + (4*s21)/9 - (2*s22)/9)*a_2 + (- (2*s11)/9 + (4*s12)/9 + (22*s21)/9 - (2*s22)/9)*a_1);
		dj2.setElement(3, (- (8*s11)/9 - (2*s12)/9 - (2*s21)/9 + (10*s22)/9)*a_2 + (- (8*s11)/9 - (2*s12)/9 - (2*s21)/9 + (10*s22)/9)*a_1);
		dj2.setElement(4, (2*a_3*m13) / (bendingLength * bendingLength));
		dj2.setElement(5, (2*a_3*m23) / (bendingLength * bendingLength));

		return dj2;
	}

	/**
	 * Revised.
	 * 
	 * @param eS
	 * @param mat
	 * @return
	 */
	private IMatrix getJ2SecondGradient(IVector eS, Material mat) {
		IMatrix ddj2 = new IMatrix(6, 6);
		double lb = mat.getPs().getElement(0, 3);
		
		ddj2.setElement(0, 0, (10*a_2)/9 + (10*a_1)/9);
		ddj2.setElement(0, 1, - (2*a_1)/9 - (2*a_2)/9);
		ddj2.setElement(0, 2, - (2*a_1)/9 - (2*a_2)/9);
		ddj2.setElement(0, 3, - (8*a_1)/9 - (8*a_2)/9);
		
		ddj2.setElement(1, 0, - (2*a_1)/9 - (2*a_2)/9);
		ddj2.setElement(1, 1, (4*a_2)/9 + (22*a_1)/9);
		ddj2.setElement(1, 2, (22*a_2)/9 + (4*a_1)/9);
		ddj2.setElement(1, 3, - (2*a_1)/9 - (2*a_2)/9);
		
		ddj2.setElement(2, 0, - (2*a_1)/9 - (2*a_2)/9);
		ddj2.setElement(2, 1, (22*a_2)/9 + (4*a_1)/9);
		ddj2.setElement(2, 2, (4*a_2)/9 + (22*a_1)/9);
		ddj2.setElement(2, 3, - (2*a_1)/9 - (2*a_2)/9);
		
		ddj2.setElement(3, 0, - (8*a_1)/9 - (8*a_2)/9);
		ddj2.setElement(3, 1, - (2*a_1)/9 - (2*a_2)/9);
		ddj2.setElement(3, 2, - (2*a_1)/9 - (2*a_2)/9);
		ddj2.setElement(3, 3, (10*a_2)/9 + (10*a_1)/9);
		
		ddj2.setElement(4, 4, 2.0 * a_3 / (lb * lb));
		ddj2.setElement(5, 5, 2.0 * a_3 / (lb * lb));
		
		return ddj2;
	}

	@Override
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
		previous.put(Degeneration.IVAR, 0.0);
		cv.put(Degeneration.IVAR, 0.0);

		previous.put(MicropolarPlaneStressElastoplasticDamage.DAMAGE, 0.0);
		cv.put(MicropolarPlaneStressElastoplasticDamage.DAMAGE, 0.0);

		previous.put(MicropolarPlaneStressElastoplasticDamage.DAMAGE_HARDENING, 0.0);
		cv.put(MicropolarPlaneStressElastoplasticDamage.DAMAGE_HARDENING, 0.0);

		previous.put(MicropolarPlaneStressElastoplasticDamage.PLASTIC_STRAIN, new IVector(6));
		cv.put(MicropolarPlaneStressElastoplasticDamage.PLASTIC_STRAIN, new IVector(6));

		previous.put(MicropolarPlaneStressElastoplasticDamage.PLASTIC_MULTIPLIER, 0.0);
		cv.put(MicropolarPlaneStressElastoplasticDamage.PLASTIC_MULTIPLIER, 0.0);

		previous.put(MicropolarPlaneStressElastoplasticDamage.PLASTIC_HARDENING, 0.0);
		cv.put(MicropolarPlaneStressElastoplasticDamage.PLASTIC_HARDENING, 0.0);
	}

	@Override
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(Degeneration.IVAR, cv.get(Degeneration.IVAR));
		previous.put(MicropolarPlaneStressElastoplasticDamage.DAMAGE, 
				cv.get(MicropolarPlaneStressElastoplasticDamage.DAMAGE));
		previous.put(MicropolarPlaneStressElastoplasticDamage.DAMAGE_HARDENING, 
				cv.get(MicropolarPlaneStressElastoplasticDamage.DAMAGE_HARDENING));
		previous.put(MicropolarPlaneStressElastoplasticDamage.PLASTIC_STRAIN, 
				cv.get(MicropolarPlaneStressElastoplasticDamage.PLASTIC_STRAIN));
		previous.put(MicropolarPlaneStressElastoplasticDamage.PLASTIC_MULTIPLIER, 
				cv.get(MicropolarPlaneStressElastoplasticDamage.PLASTIC_MULTIPLIER));
		previous.put(MicropolarPlaneStressElastoplasticDamage.PLASTIC_HARDENING, 
				cv.get(MicropolarPlaneStressElastoplasticDamage.PLASTIC_HARDENING));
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
