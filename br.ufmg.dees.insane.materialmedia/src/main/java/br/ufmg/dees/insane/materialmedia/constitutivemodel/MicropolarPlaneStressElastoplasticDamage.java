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
		//Update the current constitutive variables map with the informed internal variables
		cv.put(Degeneration.IVAR, e);
		//Get the material elastic matrix
		IMatrix elasticMatrix = am.getDualInternalVariablesOperator(mat.getPs());
		//Get the trial damage 
		double damage = (double) cv.get(MicropolarPlaneStressElastoplasticDamage.DAMAGE);
		//Get the current plastic strain
		IVector plasticStrain = (IVector) cv.get(MicropolarPlaneStressElastoplasticDamage.PLASTIC_STRAIN);
		//Get the trial stress and effective stress
		IVector stress= elasticMatrix.mul(e.sub2(plasticStrain)).scale2(Math.pow(1.0 - damage, 2));
		IVector effectiveStress = stress.scale2(1.0 / (1.0 - damage));
		//Get the trial thermodynamical force associated to the plastic hardening
		double plasticHardening = (double) cv.get(MicropolarPlaneStressElastoplasticDamage.PLASTIC_HARDENING);
		double hardeningModulus = ((Hardenable) mat).getInelasticModulus(plasticHardening);
		double plasticThermodynamicalForce = -hardeningModulus * plasticHardening;

		//Check the onset of plasticity
		double j2 = getJ2(effectiveStress, mat);
		double plasticLoadingFunction = this.getPlasticLoadingFunction(j2, 
				plasticThermodynamicalForce, mat);

		//////////////////////////////////////////
		//Plastic corrector
		//////////////////////////////////////////
		while (plasticLoadingFunction > 0.0) {
			IVector residualVector = this.getResidual(plasticStrain, 
					(IVector) previous.get(MicropolarPlaneStressElastoplasticDamage.PLASTIC_STRAIN),
					plasticHardening, 
					(double) previous.get(MicropolarPlaneStressElastoplasticDamage.PLASTIC_HARDENING),
					effectiveStress, 
					damage, 
					j2,
					(double) cv.get(MicropolarPlaneStressElastoplasticDamage.PLASTIC_MULTIPLIER), 
					mat.getPs().getElement(0, 3));
			IMatrix hessianMatrix = this.getHessianMatrix(am, mat, cv, previous);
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


		//Damage corrector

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

	private IMatrix getHessianMatrix(AnalysisModel am, Material mat, HashMap<Object, Object> cv,
			HashMap<Object, Object> previous) {
		// TODO Auto-generated method stub
		return null;
	}
	
	private IVector getResidual(IVector plasticStrain, IVector previousPlasticStrain, 
			double plasticHardening, double previousPlasticHardening,
			IVector effS, double damage, double j2, 
			double plasticMultiplier, double bendingLength) {
		
		IVector plasticFlowPart = new IVector(6);
		double aux = 3.0 / (2.0 * Math.pow(3.0 * j2, 0.5));
		
		plasticFlowPart.setElement(0, plasticMultiplier * aux / (1.0 - damage) * (2.0 * effS.getElement(0) - effS.getElement(3)) / 3.0); 
		plasticFlowPart.setElement(1, plasticMultiplier * aux / (1.0 - damage) * (effS.getElement(1) - effS.getElement(2)) / 2.0); 
		plasticFlowPart.setElement(2, plasticMultiplier * aux / (1.0 - damage) * (effS.getElement(1) - effS.getElement(2)) / 2.0); 
		plasticFlowPart.setElement(3, plasticMultiplier * aux / (1.0 - damage) * (2.0 * effS.getElement(3) - effS.getElement(0)) / 3.0); 
		plasticFlowPart.setElement(4, plasticMultiplier * aux / (1.0 - damage) * effS.getElement(4) / Math.pow(bendingLength, 2)); 
		plasticFlowPart.setElement(5, plasticMultiplier * aux / (1.0 - damage) * effS.getElement(5) / Math.pow(bendingLength, 2)); 
		
		IVector strainResidual = plasticStrain.scale2(-1.0).add2(previousPlasticStrain).add2(plasticFlowPart);
		IVector residual = new IVector(7);
		for (int i = 0; i < 6; i++) {
			residual.setElement(i, strainResidual.getElement(i));
		}
		residual.setElement(6, -plasticHardening + previousPlasticHardening - plasticMultiplier);

		return residual;
	}

	private double getPlasticLoadingFunction(double j2,  
			double plasticThermodynamicalForce, Material mat) {

		double yieldStress = mat.getMaterialValues(ElastoPlasticMaterial.YIELDING);
		double f = Math.pow(3.0 * j2, 0.5) - (plasticThermodynamicalForce + yieldStress);

		return f;
	}

	private double getJ2(IVector eS, Material mat) {
		double bendingLength = mat.getPs().getElement(0, 3);
		//Calculate the J2 (the effective stress is ordered as: sxx sxy syx syy mxz myz)
		double j2 = 0.5 * ( Math.pow(2 * eS.getElement(0) - eS.getElement(3), 2) / 9.0 
				+ Math.pow(2 * eS.getElement(3) - eS.getElement(0), 2) / 9.0 
				+ 0.5 * Math.pow(eS.getElement(1) + eS.getElement(2), 2) 
				+ (Math.pow(eS.getElement(4), 2) + Math.pow(eS.getElement(5), 2)) / Math.pow(bendingLength, 2));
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
