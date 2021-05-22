/**
 * 
 */
package br.ufmg.dees.insane.materialmedia.constitutivemodel;

import java.util.HashMap;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.ElastoPlasticMaterial;
import br.ufmg.dees.insane.materialmedia.material.Material;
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


	private static final Object DAMAGE = "DAMAGE";
	private static final Object DAMAGE_HARDENING = "DAMAGE_HARDENING";
	private static final Object PLASTIC_HARDENING = "PLASTIC_HARDENING";
	private static final Object PLASTIC_STRAIN = "PLASTIC_STRAIN";
	private static final Object PLASTIC_MULTIPLIER = "PLASTIC_MULTIPLIER";
	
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
		// TODO Auto-generated method stub
		return super.mountCt(am, mat, cv);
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
		double damage = (double) cv.get(MicropolarPlaneStressElastoplasticDamage.DAMAGE);
		//Get the current plastic strain
		IVector plasticStrain = (IVector) cv.get(MicropolarPlaneStressElastoplasticDamage.PLASTIC_STRAIN);
		//Get the current recoverable strain
		IVector recoverableStrain = e.sub2(plasticStrain);
		//Get the trial stress and effective stress: s = (1 - D)^2 E x e
		IVector stress = elasticMatrix.mul(recoverableStrain).scale2(Math.pow(1.0 - damage, 2));
		IVector effectiveStress = stress.scale2(1.0 / (1.0 - damage));
		//Get the trial plastic hardening, equal to the value at the previous converged step
		double plasticHardening = (double) cv.get(MicropolarPlaneStressElastoplasticDamage.PLASTIC_HARDENING);
		double hardeningModulus = ((Hardenable) mat).getInelasticModulus(plasticHardening);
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
		while (plasticLoadingFunction > 0.0) {//Check the onset of plasticity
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
					(double) cv.get(MicropolarPlaneStressElastoplasticDamage.PLASTIC_MULTIPLIER), 
					mat.getPs().getElement(0, 3));
			
			//Mount the Hessian matrix
			IMatrix hessianMatrix = this.getHessianMatrix(
					am, 
					mat, 
					effectiveStress, 
					plasticHardening, 
					damage, 
					(double) cv.get(MicropolarPlaneStressElastoplasticDamage.PLASTIC_MULTIPLIER));
			IMatrix inverseHessian = hessianMatrix.inverseJama();

			//Get the increment of the plastic multiplier
			IVector plasticLoadingFuncGradient = this.getPlasticLoadingFunctionGradient(
					effectiveStress, mat.getPs().getElement(0, 3));
			IVector plasticFlow = getPlasticFlow(plasticLoadingFuncGradient, damage);
			double plasticMultiplierIncrement  = (plasticLoadingFunction 
					- plasticLoadingFuncGradient.dot(inverseHessian.mul(plasticLoadingFuncGradient))) 
					/ (plasticLoadingFuncGradient.dot(hessianMatrix.mul(plasticFlow)));

			//Get the stress and thermodynamical force increment
			IVector effectiveStressAndThermForceIncrement = (inverseHessian.mul(residualVector).scale2(-1.0)).
					sub2(inverseHessian.mul(plasticFlow).scale2(plasticMultiplierIncrement));

			//Get the plastic strain and hardening parameters increment
			IMatrix inverseSecantOp = this.getInverseSecantOperator(am, mat, cv);
			IVector plasticStateIncrement = inverseSecantOp.mul(effectiveStressAndThermForceIncrement);

			//Update the plastic state
			for (int i = 0; i < am.getNumberOfInternalVariables(); i++) {
				plasticStrain.setElement(i, plasticStrain.getElement(i) + plasticStateIncrement.getElement(i));
			}
			plasticHardening += plasticStateIncrement.getElement(am.getNumberOfInternalVariables());

			//Update the effective stress and thermodynamical force
			stress= elasticMatrix.mul(e.sub2(plasticStrain)).scale2(Math.pow(1.0 - damage, 2));
			effectiveStress = stress.scale2(1.0 / (1.0 - damage));
			//Get the trial thermodynamical force associated to the plastic hardening
			hardeningModulus = ((Hardenable) mat).getInelasticModulus(plasticHardening);
			plasticThermodynamicalForce = -hardeningModulus * plasticHardening;

			//Check the loading function
			j2 = getJ2(effectiveStress, mat);
			plasticLoadingFunction = this.getPlasticLoadingFunction(j2, 
					plasticThermodynamicalForce, mat);		
		}//End of plastic corrector


		//////////////////////////////////////////
		//Elastic predictor
		/////////////////////////////////////////

		// TODO Auto-generated method stub
		return super.mountDualInternalVariableVector(e, am, mat, cv, previous);
	}

	

	private IMatrix getInverseSecantOperator(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		// TODO Auto-generated method stub
		return null;
	}

	private IVector getPlasticFlow(IVector plasticLoadingFuncGradient, double damage2) {
		// TODO Auto-generated method stub
		return null;
	}

	private IVector getPlasticLoadingFunctionGradient(IVector effectiveStress, double bendingLength) {
		// TODO Auto-generated method stub
		return null;
	}

	private IMatrix getHessianMatrix(AnalysisModel am, Material mat, IVector effectiveStress, double plasticHardening,
			double damage2, double d) {
		
		//Initialization of the Hessian matrix with size 7 x 7
		IMatrix hessian = new IMatrix(7, 7);
		/*
		 * The Hessian matrix is composed by the following blocks:
		 * |a|b|0|
		 * |c|d|0|
		 * |0|0|e|
		 */
		/////////////////////////////////////////
		//1 - Mount the block "a" with size 4 x 4
		
		//Getting the inverse of the secant stress-strain 
		
		
		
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
			double plasticMultiplier, double bendingLength) {

		//Mount the part associated to the micropolar strain measures, i.e. the first six terms of 
		//the residual vector
		IVector plasticFlowPart = new IVector(6);
		//The derivative of the plastic loading function w.r.t. J2
		double df_dJ2 = 3.0 / (2.0 * Math.pow(3.0 * j2, 0.5));

		plasticFlowPart.setElement(0, plasticMultiplier * df_dJ2 / (1.0 - damage) 
				* (a_1 + a_2) * (10.0 * effS.getElement(0) - 8.0 * effS.getElement(3)) / 9.0); 
		plasticFlowPart.setElement(1, plasticMultiplier * df_dJ2 / (1.0 - damage) 
				* (2.0 * a_1 * effS.getElement(1) + 2.0 * a_2 * effS.getElement(2))); 
		plasticFlowPart.setElement(2, plasticMultiplier * df_dJ2 / (1.0 - damage) 
				* (2.0 * a_2 * effS.getElement(1) + 2.0 * a_1 * effS.getElement(2))); 
		plasticFlowPart.setElement(3, plasticMultiplier * df_dJ2 / (1.0 - damage) 
				* (a_1 + a_2) * (10.0 * effS.getElement(3) - 8.0 * effS.getElement(0)) / 9.0); 
		plasticFlowPart.setElement(4, plasticMultiplier * df_dJ2 / (1.0 - damage) 
				* 2.0 * a_3 * effS.getElement(4) / Math.pow(bendingLength, 2)); 
		plasticFlowPart.setElement(5, plasticMultiplier * df_dJ2 / (1.0 - damage) 
				* 2.0 * a_3 * effS.getElement(5) / Math.pow(bendingLength, 2)); 

		IVector strainResidual = plasticStrain.scale2(-1.0).add2(previousPlasticStrain).add2(plasticFlowPart);
		IVector residual = new IVector(7);
		for (int i = 0; i < 6; i++) {
			residual.setElement(i, strainResidual.getElement(i));
		}
		residual.setElement(6, -plasticHardening + previousPlasticHardening - plasticMultiplier);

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

		double yieldStress = mat.getMaterialValues(ElastoPlasticMaterial.YIELDING);
		double f = Math.pow(3.0 * j2, 0.5) - (plasticThermodynamicalForce + yieldStress);

		return f;
	}

	/**
	 * Returns the second invariant of the generalised stress tensor of the 
	 * micropolar formulation, defined as:
	 * 
	 * @param eS the effective stress vector, ordered as sxx sxy syx syy mxz myz
	 * @param mat the material
	 * @return
	 */
	private double getJ2(IVector eS, Material mat) {
		double bendingLength = mat.getPs().getElement(0, 3);
		//Calculate the J2 (the effective stress is ordered as: sxx sxy syx syy mxz myz)
		double j2 = 0.5 * ( 
				Math.pow(2 * eS.getElement(0) - eS.getElement(3), 2) / 9.0 
				+ Math.pow(2 * eS.getElement(3) - eS.getElement(0), 2) / 9.0 
				+ 0.5 * Math.pow(eS.getElement(1) + eS.getElement(2), 2) 
				+ (Math.pow(eS.getElement(4), 2) + Math.pow(eS.getElement(5), 2)) / Math.pow(bendingLength, 2)
				);
		return j2;
	}

	@Override
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
		previous.put(Degeneration.IVAR, 0.0);
		cv.put(Degeneration.IVAR, 0.0);

		previous.put(MicropolarPlaneStressElastoplasticDamage.DAMAGE, 0.0);
		cv.put(MicropolarPlaneStressElastoplasticDamage.DAMAGE, 0.0);

		previous.put(MicropolarPlaneStressElastoplasticDamage.DAMAGE_HARDENING, 0.0);
		cv.put(MicropolarPlaneStressElastoplasticDamage.DAMAGE_HARDENING, 0.0);

		previous.put(MicropolarPlaneStressElastoplasticDamage.PLASTIC_STRAIN, 0.0);
		cv.put(MicropolarPlaneStressElastoplasticDamage.PLASTIC_STRAIN, 0.0);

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
