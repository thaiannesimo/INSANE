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

	public static final String W_T = "WT";
	public static final String W_C = "WC";
	public static final String STRAIN_TENSOR = "STRAIN_TENSOR";
	public static final String STRESS_TENSOR = "STRESS_TENSOR";
	//public static final String ALPHA = "ALPHA";
	public static final String INELASTIC_STRAINS = "INELASTIC_STRAINS";
	public static final String INTERNAL_VARIABLES = "INTERNAL_VARIABLES";
	public static final String DUAL_INTERNAL_VARIABLES = "DUAL_INTERNAL_VARIABLES";
	public static final String INELASTIC_MULTIPLIER_T = "INELASTIC_MULTIPLIER_T";
	public static final String INELASTIC_MULTIPLIER_C = "INELASTIC_MULTIPLIER_C";
	public static final String J_ACT = "J_ACT";
	
	/** The tolerance used to verify plastification.*/ 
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
			alpha = new IVector((IVector) previous.get(MLFBiDissipativeConstitutiveModelFilter.INTERNAL_VARIABLES));
			dGamma = new IVector(2);
			cv.put(MLFBiDissipativeConstitutiveModelFilter.INELASTIC_MULTIPLIER_T, 0.0);
			cv.put(MLFBiDissipativeConstitutiveModelFilter.INELASTIC_MULTIPLIER_C, 0.0);
		}
		
		//General Multisurface Closest Point Projection Iteration
		do {
			//3.Evaluate flow rule/hardening law residuals
			elasticStrain = totalStrain.sub3(inelasticStrain);
			cv.put(MLFBiDissipativeConstitutiveModelFilter.STRAIN_TENSOR, elasticStrain);
			
//			IMatrix d = getGeneralizedInelasticModulus(am, mat, cv, previous);
//			q = d.mul(alpha.scale2(-1.0));
			q = this.getDualInternalVariables(am, mat, cv, previous);
			cv.put(MLFBiDissipativeConstitutiveModelFilter.W_T, q.getElement(0));
			cv.put(MLFBiDissipativeConstitutiveModelFilter.W_C, q.getElement(1));
			
			double ft = this.getTensionLoadingFunction(am, mat, cv, previous);
			IVector r = this.getResidualFlow(am, mat, cv, previous);
			
			//4. Check convergence
			// checking the convergence of the process
			if (k == 0 && ft <= tol) {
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
			if (Math.abs(ft) <= tol && r.norm() <= tol) {
				conv = true;
				break;
			}
			else{
				conv = false;
			}
			
			//5. Compute elastic moduli and consistent tangent moduli
			IMatrix invA = this.getConsistentTangentModulus(am, mat, cv, previous);
			IMatrix a = invA.inverse();
			IMatrix g = this.getConsistencyParameterOperator(am, mat, cv, previous);
			IMatrix invG = g.inverse();
			
			//6. Obtain increment to consistency parameter
//			IVector deltaINC = this.getDeltaOperator(am, mat, cv, previous); 
			IVector deltaINC = getConsistencyParameterIncrement(am, mat, cv, previous); 
			IVector lambda2 = invG.mul(deltaINC);
			
			IVector lmbtr = new IVector(lambda2.getSize());
			double lbT = (Double)cv.get(MLFBiDissipativeConstitutiveModelFilter.INELASTIC_MULTIPLIER_T);
			double lbC = (Double)cv.get(MLFBiDissipativeConstitutiveModelFilter.INELASTIC_MULTIPLIER_C);
			lmbtr.setElement(0, lbT+lambda2.getElement(0));
			lmbtr.setElement(1, lbC+lambda2.getElement(1));
		
//			boolean inc = false;
//			if(jact == 0){
//				inc = false;
//			} else if(jact == 1){
//				if(lmbtr.getElement(0)<0){
//					jact = 0;
////					cv.put(MLFICMBiDissipativeDamageModelFilter.INELASTIC_MULTIPLIER_T,lmbtr.getElement(0));
////					cv.put(MLFICMBiDissipativeDamageModelFilter.INELASTIC_MULTIPLIER_C,lmbtr.getElement(1));
//				}
//			} else if(jact == 2){
//				if(lmbtr.getElement(1)<0){
//					jact = 0;
////					cv.put(MLFICMBiDissipativeDamageModelFilter.INELASTIC_MULTIPLIER_T,lmbtr.getElement(0));
////					cv.put(MLFICMBiDissipativeDamageModelFilter.INELASTIC_MULTIPLIER_C,lmbtr.getElement(1));
//				}
//			} else if(jact == 3){
//				if(lmbtr.getElement(0)<0 && lmbtr.getElement(1)<0){
//					jact = 0;
////					cv.put(MLFICMBiDissipativeDamageModelFilter.INELASTIC_MULTIPLIER_T,lmbtr.getElement(0));
////					cv.put(MLFICMBiDissipativeDamageModelFilter.INELASTIC_MULTIPLIER_C,lmbtr.getElement(1));
//				}
//				if(lmbtr.getElement(0)>0 && lmbtr.getElement(1)<0){
//					jact = 1;
////					cv.put(MLFICMBiDissipativeDamageModelFilter.INELASTIC_MULTIPLIER_T,lmbtr.getElement(0));
////					cv.put(MLFICMBiDissipativeDamageModelFilter.INELASTIC_MULTIPLIER_C,lmbtr.getElement(1));
//				}
//				if(lmbtr.getElement(0)<0 && lmbtr.getElement(1)>0){
//					jact = 2;
////					cv.put(MLFICMBiDissipativeDamageModelFilter.INELASTIC_MULTIPLIER_T,lmbtr.getElement(0));
////					cv.put(MLFICMBiDissipativeDamageModelFilter.INELASTIC_MULTIPLIER_C,lmbtr.getElement(1));
//				}
//				if(lmbtr.getElement(0)>0 && lmbtr.getElement(1)>0){
//					jact = 3;
////					cv.put(MLFICMBiDissipativeDamageModelFilter.INELASTIC_MULTIPLIER_T,lmbtr.getElement(0));
////					cv.put(MLFICMBiDissipativeDamageModelFilter.INELASTIC_MULTIPLIER_C,lmbtr.getElement(1));
//					inc = true;
//				}
//			}
			 
			//7. Obtaining incremetal plastic strains and internal variables
//			if(inc){
				IMatrix consMod = this.getConsistentModulus(am, mat, cv, previous);
				IMatrix derivatives = this.getFirstDerivatives(am, mat, cv, previous);
				
				IVector derT = new IVector(derivatives.getNumCol());
				derivatives.getRow(0,derT);
				IVector derC = new IVector(derivatives.getNumCol());
				derivatives.getRow(1,derC);
				
				IVector vT = derT.scale2(lambda2.getElement(0));
				IVector vC = derC.scale2(lambda2.getElement(1));
				
				IVector aux1 = r.add2(vT);
				IVector aux2 = aux1.add2(vC);
				IVector aux3 = a.mul(aux2);
				IVector aux4 = consMod.mul(aux3);
				
				//8. Updating state variables and consistency parameter
				Tensor inelasticStrainsINC = this.getInelasticStrainsIncrements(aux4, am);
				IVector internalVariablesINC = this.getInternalVariblesIncrements(aux4, am);
				
				inelasticStrain = inelasticStrain.add2(inelasticStrainsINC);
				cv.put(MLFBiDissipativeConstitutiveModelFilter.INELASTIC_STRAINS, inelasticStrain);

				alpha = alpha.add2(internalVariablesINC);
				cv.put(MLFBiDissipativeConstitutiveModelFilter.INTERNAL_VARIABLES, alpha);

				dGamma.setElement(0, dGamma.getElement(0)+lambda2.getElement(0));
				cv.put(MLFBiDissipativeConstitutiveModelFilter.INELASTIC_MULTIPLIER_T, dGamma.getElement(0));
				
				dGamma.setElement(1, dGamma.getElement(1)+lambda2.getElement(1));
				cv.put(MLFBiDissipativeConstitutiveModelFilter.INELASTIC_MULTIPLIER_C, dGamma.getElement(1));
//			}
			
			k++;
		}while(!conv);
		
		cv.put(MLFBiDissipativeConstitutiveModelFilter.INTERNAL_VARIABLES, alpha);
//		cv.put(MLFICMBiDissipativeDamageModelFilter.W_T, q.getElement(0));
//		cv.put(MLFICMBiDissipativeDamageModelFilter.W_C, q.getElement(1));
		cv.put(MLFBiDissipativeConstitutiveModelFilter.INELASTIC_STRAINS, inelasticStrain);
		
//		Tensor stress = computeStressTensor(am, mat, cv, previous);
//		cv.put(MLFICMBiDissipativeDamageModelFilter.STRESS_TENSOR, stress);
	}
	
	protected Tensor getInelasticStrainsIncrements(IVector vector, AnalysisModel am) {
		IVector incISV = new IVector(am.getNumberOfInternalVariables());
		for(int i=0;i<incISV.getSize();i++){
			incISV.setElement(i, vector.getElement(i));
		}
		Tensor dep = new Tensor(2);
		dep.setTensor(am.getActiveInternalVariablesTensor(vector));
		return dep;
	}

	protected IVector getInternalVariblesIncrements(IVector vector, AnalysisModel am) {
		int size = am.getNumberOfInternalVariables();
		IVector dalpha = new IVector(this.getNumberOfInternalVariables());
		for(int i = size;i<vector.getSize();i++){
			dalpha.setElement(i-size, vector.getElement(i));
		}
		return dalpha;
	}
	
	protected abstract double getTensionLoadingFunction(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);
	protected abstract double getCompressionLoadingFunction(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);
	protected abstract int getInelasticProcess(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);
	protected abstract IVector getDualInternalVariables(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);
	protected abstract IVector getResidualFlow(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);
	protected abstract IMatrix getConsistentTangentModulus(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);
	protected abstract IMatrix getInelasticGrad(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);
	protected abstract IMatrix getConsistencyParameterOperator(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);
	protected abstract IVector getConsistencyParameterIncrement(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);
	protected abstract IMatrix getConsistentModulus(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);
	protected abstract IMatrix getFirstDerivatives(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);
	protected abstract int getNumberOfInternalVariables();
	

	


	
	

	

	
	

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

// public Tensor returnMapping(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous){
//	
// // double pDt = (Double)previous.get(MLFICMBiDissipativeDamageModelFilter.W_T);
// // double pDc = (Double)previous.get(MLFICMBiDissipativeDamageModelFilter.W_C);
// double pDt = 0.0;
// double pDc = 0.0;
// double dt = pDt;
// double dc = pDc;
//	
// double lft = this.getTensionLoadingFunction(mat, pDt, pDc, cv);
// double lfc = this.getCompressionLoadingFunction(mat, pDt, pDc, cv);
//	
// // //test elastic behavior
// // if(lft<=0.0 && lfc<=0.0){
// // dt = 0.0;
// // dc = 0.0;
// // cv.put(MLFICMBiDissipativeDamageModelFilter.W_T, dt);
// // cv.put(MLFICMBiDissipativeDamageModelFilter.W_C, dc);
// // }
// //
// // //test damage in tension
// // if (lft > 0.0 && lfc <= 0.0) {
// // dt = this.getDt(mat, cv, previous);
// // lfc = this.getCompressionLoadingFunction(mat, dt, dc, cv);
// // if (lfc <= 0.0) {
// // cv.put(MLFICMBiDissipativeDamageModelFilter.W_T, dt);
// // cv.put(MLFICMBiDissipativeDamageModelFilter.W_C, dc);
// // }
// // }
// //
// // //test damage in compression
// // if (lft <= 0.0 && lfc > 0.0) {
// // dc = this.getDc(mat, cv, previous);
// // lft = this.getTensionLoadingFunction(mat, dt, dc, cv);
// // if (lft <= 0.0) {
// // cv.put(MLFICMBiDissipativeDamageModelFilter.W_T, dt);
// // cv.put(MLFICMBiDissipativeDamageModelFilter.W_C, dc);
// // }
// // }
//	
// // //test damage in tension and compression
// // if (lft > 0.0 && lfc > 0.0) {
// // dt = this.getDc(mat, cv, previous);
// // double auxLFT = this.getTensionLoadingFunction(mat, dt, dc, cv);
// // if (auxLFT <= 0.0) {
// // cv.put(MLFICMBiDissipativeDamageModelFilter.W_T, dt);
// // cv.put(MLFICMBiDissipativeDamageModelFilter.W_C, dc);
// // }
// // }
//	
// Tensor stress = this.computeStressTensor(am, mat, cv, previous);
// return stress;
// }
//
// protected double getDt(Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
// int numMaxIte = 1000;
// double tol = 0.000000001;
//
// // double pDt = (Double) previous.get(MLFICMBiDissipativeDamageModelFilter.W_T);
// // double pDc = (Double) previous.get(MLFICMBiDissipativeDamageModelFilter.W_C);
// double pDt = 0.0;
// double pDc = 0.0;
// double dt = pDt;
// double dc = pDc;
//	
// boolean conv = true;
// int cont = 0;
//
// double f = this.getTensionLoadingFunction(mat, dt, dc, cv);
// double fl = this.getDftDt(mat, dt, dc, cv);
// do {
// double delta = (f / fl);
// dt = pDt - delta;
// pDt = dt;
// f = this.getTensionLoadingFunction(mat, pDt, dc, cv);
// fl = this.getDftDt(mat, pDt, dc, cv);
//		
// if (Math.abs(delta) < tol && Math.abs(f) < tol) {
// break;
// }
//
// if (cont > numMaxIte) {
// break;
// } else {
// cont++;
// }
// } while (conv);
//
// return dt;
// }
//
// protected double getDc(Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
// int numMaxIte = 1000;
// double tol = 0.000000001;
//
// double pDt = (Double) previous.get(MLFICMBiDissipativeDamageModelFilter.W_T);
// double pDc = (Double) previous.get(MLFICMBiDissipativeDamageModelFilter.W_C);
// double dt = pDt;
// double dc = pDc;
//
// boolean conv = false;
// int cont = 0;
//
// do {
// double f = this.getCompressionLoadingFunction(mat, dt, dc, cv);
// double fl = this.getDfcDc(mat, dt, dc, cv);
// double delta = (f / fl);
// dc += dc - delta;
//
// if (Math.abs(delta) < tol && Math.abs(f) < tol) {
// break;
// }
//
// if (cont > numMaxIte) {
// break;
// } else {
// cont++;
// }
// } while (conv);
//
// return dc;
// }
//
// protected double[] getVertexDamage(Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
//	
// return null;
// }
