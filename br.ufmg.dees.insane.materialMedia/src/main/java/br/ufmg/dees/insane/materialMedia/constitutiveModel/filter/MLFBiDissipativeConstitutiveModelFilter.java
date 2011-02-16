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
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * This class represents a isotropic damage model with two damage's surfaces.
 * 
 * @author Samuel Silva Penna
 * @since 24/11/2010
 */
public abstract class MLFBiDissipativeConstitutiveModelFilter extends OrthotropicConstitutiveModelFilter implements Serializable {

	protected static final long serialVersionUID = 1L;

//	public static final String W_T = "WT";
//	public static final String W_C = "WC";
	public static final String STRAIN_TENSOR = "STRAIN_TENSOR";
	public static final String LOADING_FUNCTION_T = "LOADING_FUNCTION_T";
	public static final String TOTAL_STRAIN_TENSOR = "TOTAL_STRAIN_TENSOR";
	public static final String STRESS_TENSOR = "STRESS_TENSOR";
	//public static final String ALPHA = "ALPHA";
	public static final String INELASTIC_STRAINS = "INELASTIC_STRAINS";
	public static final String INTERNAL_VARIABLES = "INTERNAL_VARIABLES";
	public static final String DUAL_INTERNAL_VARIABLES = "DUAL_INTERNAL_VARIABLES";
	public static final String INELASTIC_MULTIPLIER = "INELASTIC_MULTIPLIER";
	public static final String J_ACT = "J_ACT";
	
	/** The tolerance used to verify the convergence.*/ 
	private final double tol = 0.00000001; 
	/** The number maximum of iteractions.*/ 
	private final int maxIte = 1000;
	private boolean conv = false;

	/** Constructs this Constitutive Model. */
	public MLFBiDissipativeConstitutiveModelFilter() {

	}
	
	public void multisurfaceClosestPointProjection(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws NoReturnException {
		// Simo and Hughes "Multisurface Closest Point" Algorithm (pags: 213,214 and 215)
		
		//Elastic Predictor
		//1. Compute the elastic preditor:
		Tensor totalStrain = new Tensor(2);
		totalStrain.setTensor(am.getActiveInternalVariablesTensor(e));
		Tensor inelasticStrain = new Tensor((Tensor) previous.get(MLFBiDissipativeConstitutiveModelFilter.INELASTIC_STRAINS));
		Tensor elasticStrain = totalStrain.sub3(inelasticStrain);
		cv.put(MLFBiDissipativeConstitutiveModelFilter.STRAIN_TENSOR, elasticStrain);
		cv.put(MLFBiDissipativeConstitutiveModelFilter.TOTAL_STRAIN_TENSOR, totalStrain);
		int jact = this.getInelasticProcess(am, mat, cv, previous);
		cv.put(MLFBiDissipativeConstitutiveModelFilter.J_ACT, jact);
		
		IVector q;
		IVector alpha;
		IVector dGamma;
		int k = 0;
		
		//2. Check for inelastic process
		if(jact==0){
			//setting variables
			cv.put(MLFBiDissipativeConstitutiveModelFilter.INTERNAL_VARIABLES, (IVector) previous.get(MLFBiDissipativeConstitutiveModelFilter.INTERNAL_VARIABLES));
			cv.put(MLFBiDissipativeConstitutiveModelFilter.INELASTIC_STRAINS, inelasticStrain);
			return;
		} else{
			//initializing variables
			inelasticStrain = new Tensor((Tensor) previous.get(MLFBiDissipativeConstitutiveModelFilter.INELASTIC_STRAINS));
			cv.put(MLFBiDissipativeConstitutiveModelFilter.INELASTIC_STRAINS, inelasticStrain);
			alpha = new IVector((IVector) previous.get(MLFBiDissipativeConstitutiveModelFilter.INTERNAL_VARIABLES));
			cv.put(MLFBiDissipativeConstitutiveModelFilter.INTERNAL_VARIABLES, alpha);
			dGamma = new IVector(2);
			cv.put(MLFBiDissipativeConstitutiveModelFilter.INELASTIC_MULTIPLIER, dGamma);
		}
		
		Tensor stress = computeStressTensor(am, mat, cv, previous);
		cv.put(MLFICMBiDissipativeDamageModelFilter.STRESS_TENSOR, stress);
		
		//General Multisurface Closest Point Projection Iteration
		do {
			//3.Evaluate flow rule/hardening law residuals
			elasticStrain = totalStrain.sub3(inelasticStrain);
			cv.put(MLFBiDissipativeConstitutiveModelFilter.STRAIN_TENSOR, elasticStrain);
			
//			Tensor stress = this.getSecantTensor(am, mat, cv).ijklDOTkl(elasticStrain);
			stress = computeStressTensor(am, mat, cv, previous);
			cv.put(MLFICMBiDissipativeDamageModelFilter.STRESS_TENSOR, stress);
			
			q = this.getDualInternalVariables(am, mat, cv, previous);
			IVector aux = q.add2((IVector)previous.get(MLFBiDissipativeConstitutiveModelFilter.DUAL_INTERNAL_VARIABLES));
			cv.put(MLFBiDissipativeConstitutiveModelFilter.DUAL_INTERNAL_VARIABLES, aux);
			
			IVector r = this.getResidualFlow(am, mat, cv, previous);
			
//			double fts = this.getTensionLoadingFunctionStress(am, mat, cv, previous);
			double ft = this.getTensionLoadingFunction(am, mat, cv, previous);
			double fc = this.getCompressionLoadingFunction(am, mat, cv, previous);
						
			//4. Check convergence
			// checking the convergence of the process
			if (k == 0 && ft <= tol && fc <= tol) {
				conv = true;
				break;
			} 
			else{
				conv = false;
			}
			if (k > maxIte) {
				conv = false;
				throw new NoReturnException(" Multisurface Closest Point ");
			} 
			
			if (jact == 1) {
				double norm = r.norm();
				if (Math.abs(ft) <= tol && norm <= tol) {
					conv = true;
					break;
				}
				else{
					conv = false;
				}
			}
			if (jact == 2) {
				double norm = r.norm();
				if (Math.abs(fc) <= tol && norm <= tol) {
					conv = true;
					break;
				}
				else{
					conv = false;
				}
			}
			if (jact == 3) {
				double norm = r.norm();
				if (Math.abs(ft) <= tol) {
					if (Math.abs(fc) <= tol) {
						if (norm <= tol) {
							conv = true;
							break;
						} else {
							conv = false;
						}
					} else {
						conv = false;
					}
				} else {
					conv = false;
				}
			}
			
			//5. Compute elastic moduli and consistent tangent moduli
			IMatrix invA = this.getConsistentTangentModulus(am, mat, cv, previous);
			IMatrix a = invA.inverse();
			IMatrix g = this.getConsistencyParameterOperator(a, am, mat, cv, previous);
			IMatrix invG = g.inverse();
			
			//6. Obtain increment to consistency parameter
			IVector lambda2 = getConsistencyParameterIncrement(invG, a, am, mat, cv, previous); 
			IVector lmbtr = new IVector(lambda2.getSize());
			IVector lbd = (IVector)cv.get(MLFBiDissipativeConstitutiveModelFilter.INELASTIC_MULTIPLIER);
			lmbtr =  lbd.add2(lambda2);
		
			boolean inc = false;
			if(jact == 0){
				inc = false;
			} else if(jact == 1){
				if(lmbtr.getElement(0)<0){
					jact = 0;
					cv.put(MLFBiDissipativeConstitutiveModelFilter.J_ACT, jact);
					inc = false;
				}else{
					inc = true;
				}
			} else if(jact == 2){
				if(lmbtr.getElement(1)<0){
					jact = 0;
					cv.put(MLFBiDissipativeConstitutiveModelFilter.J_ACT, jact);
					inc = false;
				}else{
					inc = true;
				}
			} else if(jact == 3){
				if(lmbtr.getElement(0)<0 && lmbtr.getElement(1)<0){
					jact = 0;
					cv.put(MLFBiDissipativeConstitutiveModelFilter.J_ACT, jact);
					inc = false;
				}else
				if(lmbtr.getElement(0)>0 && lmbtr.getElement(1)<0){
					jact = 1;
					cv.put(MLFBiDissipativeConstitutiveModelFilter.J_ACT, jact);
					inc = true;
				}else
				if(lmbtr.getElement(0)<0 && lmbtr.getElement(1)>0){
					jact = 2;
					cv.put(MLFBiDissipativeConstitutiveModelFilter.J_ACT, jact);
					inc = true;
				}else
				if(lmbtr.getElement(0)>0 && lmbtr.getElement(1)>0){
					jact = 3;
					cv.put(MLFBiDissipativeConstitutiveModelFilter.J_ACT, jact);
					inc = true;
				}else{
					inc = false;
				}
			}
			 
			//7. Obtaining incremetal plastic strains and internal variables
			if(inc){
				IMatrix consMod = this.getConsistentModulus(am, mat, cv, previous);
				IMatrix derivatives = this.getFirstDerivatives(am, mat, cv, previous);
				
				IVector derT = new IVector(derivatives.getNumCol());
				IVector derC = new IVector(derivatives.getNumCol());
				if(jact==1){
					derivatives.getRow(0,derT);
				} else if(jact==2){
					derivatives.getRow(0,derC);
				} else if(jact==3){
					derivatives.getRow(0,derT);
					derivatives.getRow(1,derC);
				}
						
				IVector vT = new IVector(derT.getSize());
				IVector vC = new IVector(derC.getSize());
				if(jact==1){
					derT.scale2(lambda2.getElement(0));
					r.add(vT);
				} else if(jact==2){
					derC.scale2(lambda2.getElement(0));
					r.add(vC);
				} else if(jact==3){
					derT.scale2(lambda2.getElement(0));
					r.add(vT);
					derC.scale2(lambda2.getElement(1));
					r.add(vC);
				}
			
				IVector aux1 = a.mul(r);
				IVector aux2 = consMod.mul(aux1);
				
				//8. Updating state variables and consistency parameter
				Tensor inelasticStrainsINC = this.getInelasticStrainsIncrements(aux2, am);
				IVector internalVariablesINC = this.getInternalVariblesIncrements(aux2, am);
				
				inelasticStrain.add(inelasticStrainsINC);
				cv.put(MLFBiDissipativeConstitutiveModelFilter.INELASTIC_STRAINS, inelasticStrain);

				alpha.add(internalVariablesINC);
				cv.put(MLFBiDissipativeConstitutiveModelFilter.INTERNAL_VARIABLES, alpha);

				dGamma.add(lambda2);
				cv.put(MLFBiDissipativeConstitutiveModelFilter.INELASTIC_MULTIPLIER, dGamma);
			} else {
				cv.put(MLFBiDissipativeConstitutiveModelFilter.INELASTIC_MULTIPLIER, lmbtr);
			}
			
			k++;
		}while(!conv);
		
		cv.put(MLFBiDissipativeConstitutiveModelFilter.INTERNAL_VARIABLES, alpha);
		cv.put(MLFBiDissipativeConstitutiveModelFilter.INELASTIC_STRAINS, inelasticStrain);
	}
	
	public void closestPointProjection(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws ReturnNotAchieved {
		// Simo and Hughes "Closest Point" Algorithm
		Tensor totalStrain = new Tensor(2);
		totalStrain.setTensor(am.getActiveInternalVariablesTensor(e));

		// 1. - Initializing the variables
		int k = 0;
		Tensor plasticStrain = new Tensor((Tensor) previous.get(MLFBiDissipativeConstitutiveModelFilter.INELASTIC_STRAINS));
		IVector alpha = new IVector((IVector) previous.get(MLFBiDissipativeConstitutiveModelFilter.INTERNAL_VARIABLES));
		IVector dGamma = new IVector(1);
		
		do {
			// 2. - Checking the yielding condition and evaluating the residuals flow rule and the hardening law
			// computing the elastic stresses
			Tensor elasticStrain = totalStrain.sub3(plasticStrain);
			Tensor elasticTensor = this.getElasticTensor(am, mat, cv);
			Tensor sigma = elasticTensor.ijklDOTkl(elasticStrain);
			cv.put(ElastoPlasticConstitutiveModelFilter.STRESS_TENSOR, sigma);
			// computing hardening law
			IVector q = this.getDualInternalVariables(am, mat, cv, previous);
			cv.put(MLFBiDissipativeConstitutiveModelFilter.DUAL_INTERNAL_VARIABLES, q);
			// computing the yielding condition
			double f = this.getTensionLoadingFunction(am, mat, cv, previous);
			// computing the residual flow rule
			IVector r = this.getResidualFlow(am, mat, cv, previous);
			
			// checking the convergence of the process
			if (k == 0 && f <= tol) {
				conv = true;
				break;
			} 
			else{
				conv = false;
			}
			if (k > maxIte) {
				conv = false;
				throw new ReturnNotAchieved(" Closest Point ");
			} 
			if (Math.abs(f) <= tol && r.norm() <= tol) {
				conv = true;
				break;
			}
			else{
				conv = false;
			}

			// 3. Computing the elastic moduli and the tangent consistent moduli and the inverse of [A] matrix
			IMatrix invA =  this.getConsistentTangentModulus(am, mat, cv, previous);
			IMatrix a = invA.inverse();

			// 4. Computing the increment of consistency parameter
			IVector yieldGrad = this.getFirstDerivatives(am, mat, cv, previous).transpose3().toVector();
			double aux1 = f - yieldGrad.dot(a.mul(r));
			double aux2 = yieldGrad.dot(a.mul(yieldGrad));
			double d2Gamma = aux1 / aux2;

			// 5. Obtain incremental plastic strains and internal variables
			IVector aux3 = yieldGrad.scale2(d2Gamma);
			IVector aux4 = r.add2(aux3);
			IVector aux5 = a.mul(aux4);
			IMatrix operator = this.getConsistentModulus(am, mat, cv, previous);
			IVector aux6 = operator.mul(aux5);
			
			Tensor plasticStrainsINC = this.getInelasticStrainsIncrements(aux6, am);
			IVector internalVariablesINC = this.getInternalVariblesIncrements(aux6, am);

			// 6. Updating the state variables and the consistency parameters
			plasticStrain = plasticStrain.add2(plasticStrainsINC);
			cv.put(MLFBiDissipativeConstitutiveModelFilter.INELASTIC_STRAINS, plasticStrain);

			alpha = alpha.add2(internalVariablesINC);
			cv.put(MLFBiDissipativeConstitutiveModelFilter.INTERNAL_VARIABLES, alpha);

			dGamma.setElement(0, dGamma.getElement(0)+d2Gamma);
			cv.put(MLFBiDissipativeConstitutiveModelFilter.INELASTIC_MULTIPLIER, dGamma);
			k++;
		}while(!conv);
		
		cv.put(MLFBiDissipativeConstitutiveModelFilter.INTERNAL_VARIABLES, alpha);
		cv.put(MLFBiDissipativeConstitutiveModelFilter.INELASTIC_STRAINS, plasticStrain);
		
	}//end of "closest point" method

	protected abstract Tensor getInelasticStrainsIncrements(IVector vector, AnalysisModel am);
	protected abstract IVector getInternalVariblesIncrements(IVector vector, AnalysisModel am);
	protected abstract double getTensionLoadingFunctionStress(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);
	protected abstract double getTensionLoadingFunction(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);
	protected abstract double getCompressionLoadingFunction(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);
	protected abstract int getInelasticProcess(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);
	protected abstract IVector getDualInternalVariables(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);
	protected abstract IVector getResidualFlow(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);
	protected abstract IMatrix getConsistentTangentModulus(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);
	protected abstract IMatrix getConsistencyParameterOperator(IMatrix a, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);
	protected abstract IVector getConsistencyParameterIncrement(IMatrix invG, IMatrix a, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);
	protected abstract IMatrix getConsistentModulus(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);
	protected abstract IMatrix getFirstDerivatives(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);
	protected abstract int getNumberOfInternalVariables();
	protected abstract Tensor computeStressTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);
	
}

final class NoReturnException extends Exception {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructor.
	 * @param message message
	 */
	NoReturnException(String message) {
		super("Return not achieved with the " + message + " algorithm");
	}

}

//public Tensor returnMapping(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
//
//	// double pDt = (Double)previous.get(MLFICMBiDissipativeDamageModelFilter.W_T);
//	// double pDc = (Double)previous.get(MLFICMBiDissipativeDamageModelFilter.W_C);
//	double pDt = 0.0;
//	double pDc = 0.0;
//	double dt = pDt;
//	double dc = pDc;
//
//	double lft = this.getTensionLoadingFunction(am, mat, cv, previous);
//	double lfc = this.getCompressionLoadingFunction(am, mat, cv, previous);
//
//	// test elastic behavior
//	if (lft <= 0.0 && lfc <= 0.0) {
//		dt = 0.0;
//		dc = 0.0;
//		IVector q = new IVector(2);
//		q.setElement(0, dt);
//		q.setElement(1, dc);
//		cv.put(MLFICMBiDissipativeDamageModelFilter.DUAL_INTERNAL_VARIABLES, q);
//	}
//
//	// test damage in tension
//	if (lft > 0.0 && lfc <= 0.0) {
//		dt = this.getDt(am, mat, cv, previous);
//		lfc = this.getCompressionLoadingFunction(am, mat, cv, previous);
//		if (lfc <= 0.0) {
//			IVector q = new IVector(2);
//			q.setElement(0, dt);
//			q.setElement(1, dc);
//			cv.put(MLFICMBiDissipativeDamageModelFilter.DUAL_INTERNAL_VARIABLES, q);
//		}
//	}
//	//
//	// //test damage in compression
//	// if (lft <= 0.0 && lfc > 0.0) {
//	// dc = this.getDc(mat, cv, previous);
//	// lft = this.getTensionLoadingFunction(mat, dt, dc, cv);
//	// if (lft <= 0.0) {
//	// cv.put(MLFICMBiDissipativeDamageModelFilter.W_T, dt);
//	// cv.put(MLFICMBiDissipativeDamageModelFilter.W_C, dc);
//	// }
//	// }
//
//	// //test damage in tension and compression
//	// if (lft > 0.0 && lfc > 0.0) {
//	// dt = this.getDc(mat, cv, previous);
//	// double auxLFT = this.getTensionLoadingFunction(mat, dt, dc, cv);
//	// if (auxLFT <= 0.0) {
//	// cv.put(MLFICMBiDissipativeDamageModelFilter.W_T, dt);
//	// cv.put(MLFICMBiDissipativeDamageModelFilter.W_C, dc);
//	// }
//	// }
//
//	Tensor stress = this.computeStressTensor(am, mat, cv, previous);
//	return stress;
//}
//
//protected double getDt(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
//	int numMaxIte = 1000;
//	double tol = 0.000000001;
//
//	// double pDt = (Double) previous.get(MLFICMBiDissipativeDamageModelFilter.W_T);
//	// double pDc = (Double) previous.get(MLFICMBiDissipativeDamageModelFilter.W_C);
//	double pDt = 1.0;
//	double pDc = 0.0;
//	double dt = pDt;
//	double dc = pDc;
//
//	boolean conv = false;
//	int cont = 0;
//
//	double f = this.getTensionLoadingFunction(am, mat, cv, previous);
//	double fl = this.getDftDt(mat, cv);
//	do {
//		double delta = (f / fl);
//		dt = pDt - delta;
//		pDt = dt;
//		f = this.getTensionLoadingFunction(am, mat, cv, previous);
//		fl = this.getDftDt(mat, cv);
//
//		if (Math.abs(delta) < tol && Math.abs(f) < tol) {
//			break;
//		}
//
//		if (cont > numMaxIte) {
//			break;
//		} else {
//			cont++;
//		}
//	} while (!conv);
//
//	return dt;
//}
//
//protected double getDc(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
//	int numMaxIte = 1000;
//	double tol = 0.000000001;
//	IVector q = (IVector) previous.get(MLFICMBiDissipativeDamageModelFilter.DUAL_INTERNAL_VARIABLES);
//	double pDt = q.getElement(0);
//	double pDc = q.getElement(0);
//	double dt = pDt;
//	double dc = pDc;
//
//	boolean conv = false;
//	int cont = 0;
//
//	do {
//		double f = this.getCompressionLoadingFunction(am, mat, cv, previous);
//		double fl = this.getDfcDc(mat,cv);
//		double delta = (f / fl);
//		dc += dc - delta;
//
//		if (Math.abs(delta) < tol && Math.abs(f) < tol) {
//			break;
//		}
//
//		if (cont > numMaxIte) {
//			break;
//		} else {
//			cont++;
//		}
//	} while (conv);
//
//	return dc;
//}
//
//protected double[] getVertexDamage(Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
//
//	return null;
//}
