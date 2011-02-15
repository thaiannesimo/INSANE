///*
// * INSANE - Interactive Structural Analysis Environment
// *
// * Copyright (C) 2003-2007
// * Universidade Federal de Minas Gerais
// * Escola de Engenharia
// * Departamento de Engenharia de Estruturas
// * 
// * Author's email :    insane@dees.ufmg.br
// * Author's website :  http://www.insane.dees.ufmg.br
// * 
// * This program is free software; you can redistribute it and/or
// * modify it under the terms of the GNU General Public License
// * as published by the Free Software Foundation; either version 2
// * of the License, or any later version.
// * 
// * This program is distributed in the hope that it will be useful,
// * but WITHOUT ANY WARRANTY; without even the implied warranty of
// * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
// * GNU General Public License for more details.
// * 
// * You should have received a copy of the GNU General Public License
// * along with this program; if not, write to the Free Software
// * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
// */
//package br.ufmg.dees.insane.materialMedia.constitutiveModel.filter;
//
//import java.io.Serializable;
//import java.util.HashMap;
//
//import br.ufmg.dees.insane.analysisModel.AnalysisModel;
//import br.ufmg.dees.insane.materialMedia.material.FractureMechanicsBasedMaterials;
//import br.ufmg.dees.insane.materialMedia.material.Material;
//import br.ufmg.dees.insane.util.eigenvalueSolver.IEigenvalueDecomposition;
//import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
//import br.ufmg.dees.insane.util.linearAlgebra.IVector;
//import br.ufmg.dees.insane.util.linearAlgebra.Tensor;
//
///**
// * This class represents a smeared cracking fixed direction constitutive model with multiples
// * loading functions.
// * @author Samuel Silva Penna
// * @since 23/06/2010
// */
//public class MLFOCMFixedSCPlaneStrainFilter extends OrthotropicConstitutiveModelFilter implements Serializable {
//
//	private static final long serialVersionUID = 1L;
//
//	/** The transformation matrix. */
//	public static final String TRANSFORMATION_MATRIX = "TRANSFORMATION_MATRIX";
//
//	/** The strain eigenvalues matrix. */
//	public static final String STRAIN_EIGENVALUES = "STRAIN_EIGENVALUES";
//
//	public static final String W_1 = "W1";
//
//	public static final String W_2 = "W2";
//
//	public static final String DW_1 = "DW1";
//
//	public static final String DW_2 = "DW2";
//
//	public static final String KAPPA_1 = "KAPPA_1";
//
//	public static final String KAPPA_2 = "KAPPA_2";
//	
//	/** The loading function 1.*/
//	public static final String LOADING_FUNCTION_1 = "LOADING_FUNCTION_1";
//	
//	/** The loading function 2.*/
//	public static final String LOADING_FUNCTION_2 = "LOADING_FUNCTION_2";
//
//	public static final String IS_DAMAGE = "IS_DAMAGE";
//
//	public boolean isFirst1 = true;
//	public boolean isFirst2 = true;
//
//	/** Constructs this Constitutive Model. */
//	public MLFOCMFixedSCPlaneStrainFilter() {
//
//	}
//
//	/** {@inheritDoc} */
////	public Tensor getSecantTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
////		double w1 = (Double) cv.get(MLFOCMFixedSCEPTFilter.W_1);
////		double w2 = (Double) cv.get(MLFOCMFixedSCEPTFilter.W_2);
////
////		double f1 = 1.0 - w1;
////		double f2 = 1.0 - w2;
////
////		double e0 = mat.getMaterialValues(FractureMechanicsBasedMaterials.E0);
////		double v = mat.getMaterialValues(FractureMechanicsBasedMaterials.POISSON);
////		double coef = e0 / (1.0 - (v * v));
////
////		Tensor secantTensor = new Tensor(4);
////		secantTensor.setElement(0, 0, f1 * f1);
////		secantTensor.setElement(1, 1, f1 * f2 * v);
////		secantTensor.setElement(3, 3, f2 * f1 * v);
////		secantTensor.setElement(4, 4, f2 * f2);
////		secantTensor.setElement(0, 4, (f1 * f2 * v * (1.0 - (v * v))) / (2.0 * (1.0 + v)));
////		secantTensor.scale(coef);
////
////		return secantTensor;
////	}
//	public Tensor getSecantTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
//		double w1 = (Double) cv.get(MLFOCMFixedSCPlaneStrainFilter.W_1);
//		double w2 = (Double) cv.get(MLFOCMFixedSCPlaneStrainFilter.W_2);
//
//		double e0 = mat.getMaterialValues(FractureMechanicsBasedMaterials.E0);
//		double e1 = (1.0 - w1) * e0;
//		double e2 = (1.0 - w2) * e0;
//		double v = mat.getMaterialValues(FractureMechanicsBasedMaterials.POISSON);
//		double bth = mat.getMaterialValues(FractureMechanicsBasedMaterials.BTH).doubleValue();
//		double g0 = e0 / (2.0 * (1.0 + v));
//		double g12 = (e0 * e1 * e2) / (e0 * e1 + e0 * e2 + 2.0 * v * e1 * e2);
//		if (g12 < bth * g0) {
//			g12 = bth * g0;
//		}
//		
//		double a = 1.0 - ((e2 / e0) * (v * v));
//		double b = v + (v * v);
//		double d = 1.0 - ((e1 / e0) * (v * v));
//		double coef = 1.0 / (1.0 - (((e1 * e2) / (e0 * e0)) * ((b * b) / (a * d))));
//		
//		Tensor secantTensor = new Tensor(4);
//		secantTensor.setElement(0, 0, e1 / d);
//		secantTensor.setElement(1, 1, (b / (d * a)) * ((e1 * e2) / (e0)));
//		secantTensor.setElement(3, 3, (b / (d * a)) * ((e1 * e2) / (e0)));
//		secantTensor.setElement(4, 4, e2 / a);
//		secantTensor.setElement(0, 4, (1.0 - (((e1 * e2) / (e0 * e0)) * ((b * b) / (a * d)))) * g12);
//		secantTensor.scale(coef);
//		
//		return secantTensor;
//	}
//
//	/** {@inheritDoc} */
////	public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
////		double w1 = (Double) cv.get(MLFOCMFixedSCEPTFilter.W_1);
////		double w2 = (Double) cv.get(MLFOCMFixedSCEPTFilter.W_2);
////
////		double f1 = 1.0 - w1;
////		double f2 = 1.0 - w2;
////
////		double e0 = mat.getMaterialValues(FractureMechanicsBasedMaterials.E0);
////		double v = mat.getMaterialValues(FractureMechanicsBasedMaterials.POISSON);
////
////		double dE1111Dw1 = (2.0 * e0 * f1) / (1.0 - (v * v));
////		double dE1111Dw2 = 0.0;
////		double dE1122Dw1 = (f2 * e0 * v) / (1.0 - (v * v));
////		double dE1122Dw2 = (f1 * e0 * v) / (1.0 - (v * v));
////		double dE2211Dw1 = (f2 * e0 * v) / (1.0 - (v * v));
////		double dE2211Dw2 = (f1 * e0 * v) / (1.0 - (v * v));
////		double dE2222Dw1 = 0.0;
////		double dE2222Dw2 = (2.0 * e0 * f2) / (1.0 - (v * v));
////		double dE1212Dw1 = (f2 * e0) / (2.0 * (1.0 + (v * v)));
////		double dE1212Dw2 = (f1 * e0) / (2.0 * (1.0 + (v * v)));
////		
////
////		Tensor mnc = new Tensor(3);
////		mnc.setElement(0, 0, 1.0);
////		mnc.setElement(1, 4, 1.0);
////
////		Tensor mm = new Tensor(5);
////		mm.setElement(0, 0, dE1111Dw1 * mnc.getElement(0, 0));
////		mm.setElement(1, 1, dE1122Dw1 * mnc.getElement(0, 0));
////		mm.setElement(3, 3, dE2211Dw1 * mnc.getElement(0, 0));
////		mm.setElement(4, 4, dE2222Dw1 * mnc.getElement(0, 0));
////		mm.setElement(0, 4, dE1212Dw1 * mnc.getElement(0, 0));
////		mm.setElement(0, 9, dE1111Dw2 * mnc.getElement(1, 4));
////		mm.setElement(1, 10, dE1122Dw2 * mnc.getElement(1, 4));
////		mm.setElement(3, 12, dE2211Dw2 * mnc.getElement(1, 4));
////		mm.setElement(4, 13, dE2222Dw2 * mnc.getElement(1, 4));
////		mm.setElement(0, 13, dE1212Dw2 * mnc.getElement(1, 4));
////
////		Tensor strains = new Tensor(2);
////		strains = (Tensor) cv.get(MLFOCMFixedSCEPTFilter.STRAIN_EIGENVALUES);
////
////		Tensor m = new Tensor(mm.mijklDOTkl(strains));
////
////		return m;
////	}
//	public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
//		double w1 = (Double) cv.get(MLFOCMFixedSCPlaneStrainFilter.W_1);
//		double w2 = (Double) cv.get(MLFOCMFixedSCPlaneStrainFilter.W_2);
//		double fi1 = 1.0-w1;
//		double fi2 = 1.0-w2;
//		
//		double e0 = mat.getMaterialValues(FractureMechanicsBasedMaterials.E0);
//		double v = mat.getMaterialValues(FractureMechanicsBasedMaterials.POISSON);
//
//		double dE1111Dw1 = -((e0 * (-fi2 * (v * v) + 1.0)) / ((-fi1 * (v * v) + 1.0) * (-fi2 * (v * v) + 1.0) - ((v * v) + v) * ((v * v) + v) * (-fi1) * (-fi2))) 
//							- ((e0 * (-fi2 * (v * v) + 1.0) * (-fi1) * ((((v * v) + v) * ((v * v) + v)) * (-fi2) - (v * v) * (-fi2 * (v * v) + 1.0))) / (Math.pow(((-fi1 * (v * v) + 1.0) * (-fi2 * (v * v) + 1.0) - ((v * v) + v) * ((v * v) + v) * (-fi1) * (-fi2)), 2)));
//		double dE1111Dw2 = -((e0 * (-fi1)) / ((-fi1 * (v * v) + 1.0) * (-fi2 * (v * v) + 1.0) - ((v * v) + v) * ((v * v) + v) * (-fi1) * (-fi2))) 
//							- ((e0 * (-fi2 * (v * v) + 1.0) * (-fi1) * ((((v * v) + v) * ((v * v) + v)) * (-fi1) - (v * v) * (-fi1 * (v * v) + 1.0))) / (Math.pow(((-fi1 * (v * v) + 1.0) * (-fi2 * (v * v) + 1.0) - ((v * v) + v) * ((v * v) + v) * (-fi1) * (-fi2)), 2)));
//		double dE1122Dw1 = ((e0 * (v + (v * v)) * (-fi2)) / ((-fi1 * (v * v) + 1.0) * (-fi2 * (v * v) + 1.0) - ((v * v) * (-fi1) * (-fi2)))) 
//							- ((e0 * ((v * v) * (-fi2 * (v * v) + 1.0) - (v * v) * (-fi2)) * ((v * v) + v) * (-fi1) * (-fi2)) / (Math.pow(((-fi1 * (v * v) + 1.0) * (-fi2 * (v * v) + 1.0) - ((v * v) * (-fi1) * (-fi2))), 2)));
//		double dE1122Dw2 = ((e0 * (v + (v * v)) * (-fi1)) / ((-fi1 * (v * v) + 1.0) * (-fi2 * (v * v) + 1.0) - ((v * v) * (-fi1) * (-fi2)))) 
//							- ((e0 * ((v * v) * (-fi1 * (v * v) + 1.0) - (v * v) * (-fi1)) * ((v * v) + v) * (-fi1) * (-fi2)) / (Math.pow(((-fi1 * (v * v) + 1.0) * (-fi2 * (v * v) + 1.0) - ((v * v) * (-fi1) * (-fi2))), 2)));
//		double dE2211Dw1 = ((e0 * (v + (v * v)) * (-fi2)) / ((-fi1 * (v * v) + 1.0) * (-fi2 * (v * v) + 1.0) - ((v * v) * (-fi1) * (-fi2)))) 
//							- ((e0 * ((v * v) * (-fi2 * (v * v) + 1.0) - (v * v) * (-fi2)) * ((v * v) + v) * (-fi1) * (-fi2)) / (Math.pow(((-fi1 * (v * v) + 1.0) * (-fi2 * (v * v) + 1.0) - ((v * v) * (-fi1) * (-fi2))), 2)));
//		double dE2211Dw2 = ((e0 * (v + (v * v)) * (-fi1)) / ((-fi1 * (v * v) + 1.0) * (-fi2 * (v * v) + 1.0) - ((v * v) * (-fi1) * (-fi2)))) 
//							- ((e0 * ((v * v) * (-fi1 * (v * v) + 1.0) - (v * v) * (-fi1)) * ((v * v) + v) * (-fi1) * (-fi2)) / (Math.pow(((-fi1 * (v * v) + 1.0) * (-fi2 * (v * v) + 1.0) - ((v * v) * (-fi1) * (-fi2))), 2)));
//		double dE2222Dw1 = -((e0 * (-fi2)) / ((-fi1 * (v * v) + 1.0) * (-fi2 * (v * v) + 1.0) - ((v * v) + v) * ((v * v) + v) * (-fi1) * (-fi2))) 
//							- ((e0 * (-fi1 * (v * v) + 1.0) * (-fi2) * ((((v * v) + v) * ((v * v) + v)) * (-fi2) - (v * v) * (-fi2 * (v * v) + 1.0))) / (Math.pow(((-fi1 * (v * v) + 1.0) * (-fi2 * (v * v) + 1.0) - ((v * v) + v) * ((v * v) + v) * (-fi1) * (-fi2)), 2)));
//		double dE2222Dw2 = -((e0 * (-fi1 * (v * v) + 1.0)) / ((-fi1 * (v * v) + 1.0) * (-fi2 * (v * v) + 1.0) - ((v * v) + v) * ((v * v) + v) * (-fi1) * (-fi2)))
//							- ((e0 * (-fi1 * (v * v) + 1.0) * (-fi2) * ((((v * v) + v) * ((v * v) + v)) * (-fi1) - (v * v) * (-fi1 * (v * v) + 1.0))) / (Math.pow(((-fi1 * (v * v) + 1.0) * (-fi2 * (v * v) + 1.0) - ((v * v) + v) * ((v * v) + v) * (-fi1) * (-fi2)), 2)));
//		double dE1212Dw1 = -(e0 * (-fi2)) / ((1.0 - fi1) + (1.0 - fi2) - (2.0 * v * (-fi1) * (-fi2)) - 2.0) 
//							- (e0 * (-fi1) * (-fi2) * (2.0 * v * (-fi2) - 1.0)) / (Math.pow((1.0 - fi1) + (1.0 - fi2) - (2.0 * v * (-fi1) * (-fi2)) - 2.0, 2));
//		double dE1212Dw2 = -(e0 * (-fi1)) / ((1.0 - fi1) + (1.0 - fi2) - (2.0 * v * (-fi1) * (-fi2)) - 2.0) 
//							- (e0 * (-fi1) * (-fi2) * (2.0 * v * (-fi1) - 1.0)) / (Math.pow((1.0 - fi1) + (1.0 - fi2) - (2.0 * v * (-fi1) * (-fi2)) - 2.0, 2));
//	//	double dE1212Dw1 = 0.0;
//	//	double dE1212Dw2 = 0.0;
//		
//		Tensor mnc = new Tensor(3);
//		mnc.setElement(0, 0, 1.0);
//		mnc.setElement(1, 4, 1.0);
//
//		Tensor mm = new Tensor(5);
//		mm.setElement(0, 0, dE1111Dw1 * mnc.getElement(0, 0));
//		mm.setElement(1, 1, dE1122Dw1 * mnc.getElement(0, 0));
//		mm.setElement(3, 3, dE2211Dw1 * mnc.getElement(0, 0));
//		mm.setElement(4, 4, dE2222Dw1 * mnc.getElement(0, 0));
//		mm.setElement(0, 4, dE1212Dw1 * mnc.getElement(0, 0));
//		mm.setElement(0, 9, dE1111Dw2 * mnc.getElement(1, 4));
//		mm.setElement(1, 10, dE1122Dw2 * mnc.getElement(1, 4));
//		mm.setElement(3, 12, dE2211Dw2 * mnc.getElement(1, 4));
//		mm.setElement(4, 13, dE2222Dw2 * mnc.getElement(1, 4));
//		mm.setElement(0, 13, dE1212Dw2 * mnc.getElement(1, 4));
//
//		Tensor strains = new Tensor(2);
//		strains = (Tensor) cv.get(MLFOCMFixedSCPlaneStrainFilter.STRAIN_EIGENVALUES);
//
//		Tensor m = new Tensor(mm.mijklDOTkl(strains));
//
//		return m;
//	}
//
//	/** {@inheritDoc} */
//	public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
//		Tensor n = new Tensor(3);
//		n.setElement(0, 0, 1.0);
//		n.setElement(1, 4, 1.0);
//		return n;
//	}
//
//	/** {@inheritDoc} */
//	public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
//		Tensor h = new Tensor(2);
//		double dw1dk1 = (Double) cv.get(MLFOCMFixedSCPlaneStrainFilter.DW_1);
//		double dw2dk2 = (Double) cv.get(MLFOCMFixedSCPlaneStrainFilter.DW_2);
//		h.setElement(0, 0, dw1dk1);
//		h.setElement(1, 1, dw2dk2);
//		h.setElement(2, 2, 0.0);
//		return h;
//	}
//
//	/** {@inheritDoc} */
//	public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
//		
//		if(!((Boolean)cv.get(MLFOCMFixedSCPlaneStrainFilter.IS_DAMAGE))){
//			IMatrix aux = am.getActiveInternalVariablesTensor(e);
//			aux.trim(2, 2);
//			IEigenvalueDecomposition ievd = new IEigenvalueDecomposition(aux);
//			IMatrix values = ievd.getD();
//
//			Tensor strainEigenvalues = new Tensor(2);
//			strainEigenvalues.setTensor(values);
//			cv.put(MLFOCMFixedSCPlaneStrainFilter.STRAIN_EIGENVALUES, strainEigenvalues);
//			
//			 IMatrix eigenvectors = new IMatrix(ievd.getV());
//			 eigenvectors.transpose();
//			 IMatrix transMatrix = am.getStrainTransformationMatrix(eigenvectors);
//			 cv.put(MLFOCMFixedSCPlaneStrainFilter.TRANSFORMATION_MATRIX, transMatrix);
//			 
//			// Computing the crack limit
//			double et = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_T);
//			double ec = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_C);
//
//			double e1 = strainEigenvalues.getElement(0, 0);
//			double e2 = strainEigenvalues.getElement(1, 1);
//			// Checking if starts cracking
//			if(e1>=0){
//				if (Math.abs(et) - Math.abs(e1) < MLFOCMFixedSCPlaneStrainFilter.ZERO) {
//					cv.put(MLFOCMFixedSCPlaneStrainFilter.IS_DAMAGE, new Boolean(true));
//					previous.put(MLFOCMFixedSCPlaneStrainFilter.TRANSFORMATION_MATRIX, transMatrix);
//				}
//			}else{
//				if (Math.abs(ec) - Math.abs(e1) < MLFOCMFixedSCPlaneStrainFilter.ZERO) {
//					cv.put(MLFOCMFixedSCPlaneStrainFilter.IS_DAMAGE, new Boolean(true));
//					previous.put(MLFOCMFixedSCPlaneStrainFilter.TRANSFORMATION_MATRIX, transMatrix);
//				}
//			}
//			
//			if(e2>=0){
//				if (Math.abs(et) - Math.abs(e2) < MLFOCMFixedSCPlaneStrainFilter.ZERO) {
//					cv.put(MLFOCMFixedSCPlaneStrainFilter.IS_DAMAGE, new Boolean(true));
//					previous.put(MLFOCMFixedSCPlaneStrainFilter.TRANSFORMATION_MATRIX, transMatrix);
//				}
//			}else{
//				if (Math.abs(ec) - Math.abs(e2) < MLFOCMFixedSCPlaneStrainFilter.ZERO) {
//					cv.put(MLFOCMFixedSCPlaneStrainFilter.IS_DAMAGE, new Boolean(true));
//					previous.put(MLFOCMFixedSCPlaneStrainFilter.TRANSFORMATION_MATRIX, transMatrix);
//				}
//			}
//			
//		} else{
//			cv.put(MLFOCMFixedSCPlaneStrainFilter.TRANSFORMATION_MATRIX, previous.get(MLFOCMFixedSCPlaneStrainFilter.TRANSFORMATION_MATRIX));
//			IVector localStrain = ((IMatrix) cv.get(MLFOCMFixedSCPlaneStrainFilter.TRANSFORMATION_MATRIX)).mul(e);
//			
//			IMatrix values = am.getActiveInternalVariablesTensor(localStrain);
//			values.trim(2, 2);
//			Tensor strainEigenvalues = new Tensor(2);
//			strainEigenvalues.setTensor(values);
//
//			cv.put(MLFOCMFixedSCPlaneStrainFilter.STRAIN_EIGENVALUES, strainEigenvalues);
//		}
//		
//		this.unLoadLaw1(e, am, mat, cv, previous);   // funciona
//	}
//	
//	/**
//	 * The method computes the unload law.
//	 * @param eigenvalues strain eigenvalues.
//	 * @param am analysis model.
//	 * @param mat material.
//	 * @param cv constitutive variables.
//	 * @param previous constitutive variables. 
//	 */
//	protected void unLoadLaw1(IVector ev, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous)  throws Exception{
//		Tensor currentStrainEigenvalues = (Tensor) cv.get(MLFOCMFixedSCPlaneStrainFilter.STRAIN_EIGENVALUES);
//		
//		// Getting the KAPPA values;
//		double et = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_T);
//		double ec = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_C);
//		
//		if (isFirst1) {
//			if (currentStrainEigenvalues.getElement(0,0) >= 0.0) {
//				cv.put(MLFOCMFixedSCPlaneStrainFilter.KAPPA_1, et);
//				previous.put(MLFOCMFixedSCPlaneStrainFilter.KAPPA_1, et);
//			} else {
//				cv.put(MLFOCMFixedSCPlaneStrainFilter.KAPPA_1, ec);
//				previous.put(MLFOCMFixedSCPlaneStrainFilter.KAPPA_1, ec);
//			}
//			isFirst1 = false;
//		}
//		if (isFirst2) {
//			if (currentStrainEigenvalues.getElement(1,1) >= 0.0) {
//				cv.put(MLFOCMFixedSCPlaneStrainFilter.KAPPA_2, et);
//				previous.put(MLFOCMFixedSCPlaneStrainFilter.KAPPA_2, et);
//			} else {
//				cv.put(MLFOCMFixedSCPlaneStrainFilter.KAPPA_2, ec);
//				previous.put(MLFOCMFixedSCPlaneStrainFilter.KAPPA_2, ec);
//			}
//			isFirst2 = false;
//		}
//		
//		// Computing the history variable in direction 1.
//		double preMaxStrain = (Double) previous.get(MLFOCMFixedSCPlaneStrainFilter.KAPPA_1);
//		double curEQVS = currentStrainEigenvalues.getElement(0,0);
//		if (curEQVS >= 0.0) {
//			if (preMaxStrain <= curEQVS) {
//				cv.put(MLFOCMFixedSCPlaneStrainFilter.KAPPA_1, curEQVS);
//			} else {
//				cv.put(MLFOCMFixedSCPlaneStrainFilter.KAPPA_1, preMaxStrain);
//			}
//
//		} else {
//			if (Math.abs(preMaxStrain) <= Math.abs(curEQVS)) {
//				cv.put(MLFOCMFixedSCPlaneStrainFilter.KAPPA_1, curEQVS);
//			} else {
//				cv.put(MLFOCMFixedSCPlaneStrainFilter.KAPPA_1, preMaxStrain);
//			}
//		}
//		
//		// Computing the history variable in direction 2.
//		preMaxStrain = (Double) previous.get(MLFOCMFixedSCPlaneStrainFilter.KAPPA_2);
//		curEQVS = currentStrainEigenvalues.getElement(1,1);
//		if (curEQVS >= 0.0) {
//			if (preMaxStrain <= curEQVS) {
//				cv.put(MLFOCMFixedSCPlaneStrainFilter.KAPPA_2, curEQVS);
//			} else {
//				cv.put(MLFOCMFixedSCPlaneStrainFilter.KAPPA_2, preMaxStrain);
//			}
//
//		} else {
//			if (Math.abs(preMaxStrain) <= Math.abs(curEQVS)) {
//				cv.put(MLFOCMFixedSCPlaneStrainFilter.KAPPA_2, curEQVS);
//			} else {
//				cv.put(MLFOCMFixedSCPlaneStrainFilter.KAPPA_2, preMaxStrain);
//			}
//		}
//		
//		double cW1 = 0.0;
//		double cW2 = 0.0;
//		double cDW1 = 0.0;
//		double cDW2 = 0.0;
//		double ev1Cur = Math.abs(currentStrainEigenvalues.getElement(0,0));
//		double ev2Cur = Math.abs(currentStrainEigenvalues.getElement(1,1));
//		
//		double aux = currentStrainEigenvalues.getElement(0,0);
//		if (aux > 0.0) {
//			// Computing conditions in direction 1;
//			double k01 = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_T);
//			double k1cur = (Double) cv.get(MLFOCMFixedSCPlaneStrainFilter.KAPPA_1);
//			double k1prev = (Double) previous.get(MLFOCMFixedSCPlaneStrainFilter.KAPPA_1);
//			double f1 = ev1Cur - k1cur;
//			double k1p = k1cur - k1prev;
//			double f1p = f1 - ((Double) previous.get(MLFOCMFixedSCPlaneStrainFilter.LOADING_FUNCTION_1));
//			
//			if (f1 <= 0.0 && k1p == 0.0 && f1p >= 0.0 && k1cur == k01) {
//				// Elastic behavior
//				cW1 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(0, 0));
//				cDW1 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(0, 0));
//			} else if (f1 == 0.0 && k1p >= 0.0 && f1p == 0.0 || f1 == 0.0 && k1p >= 0.0 && f1p > 0.0) {
//				// Loading with damage
//				cW1 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(0, 0));
//				cDW1 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(0, 0));
//			} else if (f1 <= 0.0 && k1p == 0.0 && f1p < 0.0) {
//				// Unloading
//				cW1 =  (Double)previous.get(MLFOCMFixedSCPlaneStrainFilter.W_1);
//				cDW1 = (Double)previous.get(MLFOCMFixedSCPlaneStrainFilter.W_1);
//			} else if (f1 <= 0.0 && k1p == 0.0 && f1p > 0.0 && k1cur != k01) {
//				// Reloading
//				cW1 =  (Double)previous.get(MLFOCMFixedSCPlaneStrainFilter.W_1);
//				cDW1 = (Double)previous.get(MLFOCMFixedSCPlaneStrainFilter.W_1);
//			} else {
//				System.out.println("Tilt");
//				cW1 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(0, 0));
//				cDW1 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(0, 0));
//			}
//			cv.put(MLFOCMFixedSCPlaneStrainFilter.LOADING_FUNCTION_1, f1);
//		} else {
//			// Computing conditions in direction 2;
//			double k01 = Math.abs(((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_C));
//			double k1cur = Math.abs((Double) cv.get(MLFOCMFixedSCPlaneStrainFilter.KAPPA_1));
//			double k1prev = Math.abs((Double) previous.get(MLFOCMFixedSCPlaneStrainFilter.KAPPA_1));
//			double f1 = ev1Cur - k1cur;
//			double k1p = k1cur - k1prev;
//			double f1p = f1 - ((Double) previous.get(MLFOCMFixedSCPlaneStrainFilter.LOADING_FUNCTION_1));
//
//			if (f1 <= 0.0 && k1p == 0.0 && f1p >= 0.0 && k1cur == k01) {
//				// Elastic behavior
//				cW1 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(0, 0));
//				cDW1 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(0, 0));
//			} else if (f1 == 0.0 && k1p >= 0.0 && f1p == 0.0 || f1 == 0.0 && k1p >= 0.0 && f1p > 0.0) {
//				// Loading with damage
//				cW1 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(0, 0));
//				cDW1 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(0, 0));
//			} else if (f1 <= 0.0 && k1p == 0.0 && f1p < 0.0) {
//				// Unloading
//				cW1 =  (Double)previous.get(MLFOCMFixedSCPlaneStrainFilter.W_1);
//				cDW1 = (Double)previous.get(MLFOCMFixedSCPlaneStrainFilter.W_1);
//			} else if (f1 <= 0.0 && k1p == 0.0 && f1p > 0.0 && k1cur != k01) {
//				// Reloading
//				cW1 =  (Double)previous.get(MLFOCMFixedSCPlaneStrainFilter.W_1);
//				cDW1 = (Double)previous.get(MLFOCMFixedSCPlaneStrainFilter.W_1);
//			} else {
//				System.out.println("Tilt");
//				cW1 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(0, 0));
//				cDW1 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(0, 0));
//			}
//			cv.put(MLFOCMFixedSCPlaneStrainFilter.LOADING_FUNCTION_1, f1);
//		}
//
//		aux = currentStrainEigenvalues.getElement(1,1);
//		if (aux > 0.0) {
//			// Computing conditions in direction 1;
//			double k02 = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_T);
//			double k2cur = (Double) cv.get(MLFOCMFixedSCPlaneStrainFilter.KAPPA_2);
//			double k2prev = (Double) previous.get(MLFOCMFixedSCPlaneStrainFilter.KAPPA_2);
//			double f2 = ev2Cur - k2cur;
//			double k2p = k2cur - k2prev;
//			double f2p = f2 - ((Double) previous.get(MLFOCMFixedSCPlaneStrainFilter.LOADING_FUNCTION_2));
//
//			if (f2 <= 0.0 && k2p == 0.0 && f2p >= 0.0 && k2cur == k02) {
//				// Elastic behavior
//				cW2 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(1, 1));
//				cDW2 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(1, 1));
//			} else if (f2 == 0.0 && k2p >= 0.0 && f2p == 0.0 || f2 == 0.0 && k2p >= 0.0 && f2p > 0.0) {
//				// Loading with damage
//				cW2 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(1, 1));
//				cDW2 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(1, 1));
//			} else if (f2 <= 0.0 && k2p == 0.0 && f2p < 0.0) {
//				// Unloading
//				cW2 =  (Double)previous.get(MLFOCMFixedSCPlaneStrainFilter.W_2);
//				cDW2 = (Double)previous.get(MLFOCMFixedSCPlaneStrainFilter.W_2);
//			} else if (f2 <= 0.0 && k2p == 0.0 && f2p > 0.0 && k2cur != k02) {
//				// Reloading
//				cW2 =  (Double)previous.get(MLFOCMFixedSCPlaneStrainFilter.W_2);
//				cDW2 = (Double)previous.get(MLFOCMFixedSCPlaneStrainFilter.W_2);;
//			} else {
//				System.out.println("Tilt");
//				cW2 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(1, 1));
//				cDW2 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(1, 1));
//			}
//			cv.put(MLFOCMFixedSCPlaneStrainFilter.LOADING_FUNCTION_2, f2);
//		} else {
//			// Computing conditions in direction 2;
//			double k02 = Math.abs(((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_C));
//			double k2cur = Math.abs((Double) cv.get(MLFOCMFixedSCPlaneStrainFilter.KAPPA_2));
//			double k2prev = Math.abs((Double) previous.get(MLFOCMFixedSCPlaneStrainFilter.KAPPA_2));
//			double f2 = ev2Cur - k2cur;
//			double k2p = k2cur - k2prev;
//			double f2p = f2 - ((Double) previous.get(MLFOCMFixedSCPlaneStrainFilter.LOADING_FUNCTION_2));
//
//			if (f2 <= 0.0 && k2p == 0.0 && f2p >= 0.0 && k2cur == k02) {
//				// Elastic behavior
//				cW2 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(1, 1));
//				cDW2 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(1, 1));
//			} else if (f2 == 0.0 && k2p >= 0.0 && f2p == 0.0 || f2 == 0.0 && k2p >= 0.0 && f2p > 0.0) {
//				// Loading with damage
//				cW2 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(1, 1));
//				cDW2 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(1, 1));
//			} else if (f2 <= 0.0 && k2p == 0.0 && f2p < 0.0) {
//				// Unloading
//				cW2 =  (Double)previous.get(MLFOCMFixedSCPlaneStrainFilter.W_2);
//				cDW2 = (Double)previous.get(MLFOCMFixedSCPlaneStrainFilter.W_2);
//			} else if (f2 <= 0.0 && k2p == 0.0 && f2p > 0.0 && k2cur != k02) {
//				// Reloading
//				cW2 =  (Double)previous.get(MLFOCMFixedSCPlaneStrainFilter.W_2);
//				cDW2 = (Double)previous.get(MLFOCMFixedSCPlaneStrainFilter.W_2);
//			} else {
//				System.out.println("Tilt");
//				cW2 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(1, 1));
//				cDW2 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(1, 1));
//			}
//			cv.put(MLFOCMFixedSCPlaneStrainFilter.LOADING_FUNCTION_2, f2);
//		}
//		
//		cv.put(MLFOCMFixedSCPlaneStrainFilter.W_1, cW1);
//		cv.put(MLFOCMFixedSCPlaneStrainFilter.DW_1, cDW1);
//		cv.put(MLFOCMFixedSCPlaneStrainFilter.W_2, cW2);
//		cv.put(MLFOCMFixedSCPlaneStrainFilter.DW_2, cDW2);
//		
//	}
//	
//	/** {@inheritDoc} */
//	public int getNumberOfPreviousVariables() {
//		return 11;
//	}
//
//	/** {@inheritDoc} */
//	public int getNumberOfVariables() {
//		return 11;
//	}
//
//	/** {@inheritDoc} */
//	@Override
//	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
//		cv.put(MLFOCMFixedSCPlaneStrainFilter.W_1, 0.0);
//		cv.put(MLFOCMFixedSCPlaneStrainFilter.DW_1, 0.0);
//		cv.put(MLFOCMFixedSCPlaneStrainFilter.W_2, 0.0);
//		cv.put(MLFOCMFixedSCPlaneStrainFilter.DW_2, 0.0);
//
//		cv.put(MLFOCMFixedSCPlaneStrainFilter.STRAIN_EIGENVALUES, new Tensor(2));
//		cv.put(MLFOCMFixedSCPlaneStrainFilter.TRANSFORMATION_MATRIX, new IMatrix(3, 3));
//		
//		cv.put(MLFOCMFixedSCPlaneStrainFilter.IS_DAMAGE, false);
//		
//		cv.put(MLFOCMFixedSCPlaneStrainFilter.KAPPA_1, 0.0);
//		cv.put(MLFOCMFixedSCPlaneStrainFilter.KAPPA_2, 0.0);
//		cv.put(MLFOCMFixedSCPlaneStrainFilter.LOADING_FUNCTION_1, 0.0);
//		cv.put(MLFOCMFixedSCPlaneStrainFilter.LOADING_FUNCTION_2, 0.0);
//		
//		previous.put(MLFOCMFixedSCPlaneStrainFilter.W_1, 0.0);
//		previous.put(MLFOCMFixedSCPlaneStrainFilter.DW_1, 0.0);
//		previous.put(MLFOCMFixedSCPlaneStrainFilter.W_2, 0.0);
//		previous.put(MLFOCMFixedSCPlaneStrainFilter.DW_2, 0.0);
//
//		previous.put(MLFOCMFixedSCPlaneStrainFilter.STRAIN_EIGENVALUES, new Tensor(2));
//		previous.put(MLFOCMFixedSCPlaneStrainFilter.TRANSFORMATION_MATRIX, new IMatrix(3, 3));
//		
//		previous.put(MLFOCMFixedSCPlaneStrainFilter.IS_DAMAGE, false);
//		
//		previous.put(MLFOCMFixedSCPlaneStrainFilter.KAPPA_1, 0.0);
//		previous.put(MLFOCMFixedSCPlaneStrainFilter.KAPPA_2, 0.0);
//		previous.put(MLFOCMFixedSCPlaneStrainFilter.LOADING_FUNCTION_1, 0.0);
//		previous.put(MLFOCMFixedSCPlaneStrainFilter.LOADING_FUNCTION_2, 0.0);
//		
//	}
//
//	/** {@inheritDoc} */
//	@Override
//	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
//		previous.put(MLFOCMFixedSCPlaneStrainFilter.W_1, cv.get(MLFOCMFixedSCPlaneStrainFilter.W_1));
//		previous.put(MLFOCMFixedSCPlaneStrainFilter.DW_1, cv.get(MLFOCMFixedSCPlaneStrainFilter.DW_1));
//		previous.put(MLFOCMFixedSCPlaneStrainFilter.W_2, cv.get(MLFOCMFixedSCPlaneStrainFilter.W_2));
//		previous.put(MLFOCMFixedSCPlaneStrainFilter.DW_2, cv.get(MLFOCMFixedSCPlaneStrainFilter.DW_2));
//		previous.put(MLFOCMFixedSCPlaneStrainFilter.STRAIN_EIGENVALUES, cv.get(MLFOCMFixedSCPlaneStrainFilter.STRAIN_EIGENVALUES));
//		previous.put(MLFOCMFixedSCPlaneStrainFilter.TRANSFORMATION_MATRIX, cv.get(MLFOCMFixedSCPlaneStrainFilter.TRANSFORMATION_MATRIX));
//		previous.put(MLFOCMFixedSCPlaneStrainFilter.IS_DAMAGE, cv.get(MLFOCMFixedSCPlaneStrainFilter.IS_DAMAGE));
//		previous.put(MLFOCMFixedSCPlaneStrainFilter.KAPPA_1, cv.get(MLFOCMFixedSCPlaneStrainFilter.KAPPA_1));
//		previous.put(MLFOCMFixedSCPlaneStrainFilter.KAPPA_2, cv.get(MLFOCMFixedSCPlaneStrainFilter.KAPPA_2));
//		previous.put(MLFOCMFixedSCPlaneStrainFilter.LOADING_FUNCTION_1, cv.get(MLFOCMFixedSCPlaneStrainFilter.LOADING_FUNCTION_1));
//		previous.put(MLFOCMFixedSCPlaneStrainFilter.LOADING_FUNCTION_2, cv.get(MLFOCMFixedSCPlaneStrainFilter.LOADING_FUNCTION_2));
//	}
//
//}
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
import br.ufmg.dees.insane.materialMedia.material.Damagable;
import br.ufmg.dees.insane.materialMedia.material.ExponentialDamage;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * This class represents a smeared cracking fixed direction constitutive model with multiples
 * loading functions.
 * @author Samuel Silva Penna
 * @since 23/06/2010
 */
public class MLFICMVolumetricDamageModelFilter extends OrthotropicConstitutiveModelFilter implements Serializable {

	private static final long serialVersionUID = 1L;

	/** The transformation matrix. */
	public static final String TRANSFORMATION_MATRIX = "TRANSFORMATION_MATRIX";

	/** The strain eigenvalues matrix. */
	public static final String STRAIN_EIGENVALUES = "STRAIN_EIGENVALUES";
	
	public static final String STRAIN_TENSOR = "STRAIN_TENSOR";
	
	public static final String STRESS_TENSOR = "STRESS_TENSOR";

	public static final String W_P = "WP";

	public static final String W_N = "WN";
	
	public static final String DW_P = "DWP";

	public static final String DW_N = "DWN";
	
	public static final String KAPPA_P = "KAPPA_P";

	public static final String KAPPA_N = "KAPPA_N";
	
	/** The loading function 1.*/
	public static final String LOADING_FUNCTION_P = "LOADING_FUNCTION_P";
	
	/** The loading function 2.*/
	public static final String LOADING_FUNCTION_N = "LOADING_FUNCTION_N";

	public static final String IS_DAMAGE = "IS_DAMAGE";

	public boolean isFirst1 = true;
	public boolean isFirst2 = true;
	public boolean isFirst3 = true;

	/** Constructs this Constitutive Model. */
	public MLFICMVolumetricDamageModelFilter() {

	}

	/** {@inheritDoc} */
	public Tensor getSecantTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		double wt = (Double) cv.get(MLFICMVolumetricDamageModelFilter.W_P);
		double wc = (Double) cv.get(MLFICMVolumetricDamageModelFilter.W_N);

		double e0 = mat.getMaterialValues(ExponentialDamage.E0);
		double v = mat.getMaterialValues(ExponentialDamage.POISSON);

		double m0 = e0 / (2.0 * (1.0 + v));
		double k0 = e0 / (3.0 * (1.0 - 2.0 * v));

		double m = (1.0 - wt) * (1.0 - wc) * m0;
		double kp = (1.0 - wt) * k0;
		double kn = (1.0 - wc) * k0;

		Tensor strain = (Tensor) cv.get(MLFICMVolumetricDamageModelFilter.STRAIN_TENSOR);
		double tre = strain.getElement(0, 0) + strain.getElement(1, 1) + strain.getElement(2, 2);
		double hp = this.getHeavyside(tre);
		double hn = this.getHeavyside(-tre);

		Tensor delta = new Tensor(2);
		delta.setElement(0, 0, 1.0);
		delta.setElement(1, 1, 1.0);
		delta.setElement(2, 2, 1.0);
	
		Tensor secantTensor = new Tensor(4);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				for (int k = 1; k <= 3; k++) {
					for (int l = 1; l <= 3; l++) {
						double value = 2.0 * m * (0.5 * (delta.getValue(i, k) * delta.getValue(j, l) + delta.getValue(i, l) * delta.getValue(j, k))) 
						+ (kp * hp + kn * hn - (2.0 / 3.0) * m) * delta.getValue(i, j) * delta.getValue(k, l);
						secantTensor.setValue(i, j, k, l, value);
					}
				}
			}
		}

		return secantTensor;
	}

	/** {@inheritDoc} */
	public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		double wt = (Double) cv.get(MLFICMVolumetricDamageModelFilter.W_P);
		double wc = (Double) cv.get(MLFICMVolumetricDamageModelFilter.W_N);

		double e0 = mat.getMaterialValues(ExponentialDamage.E0);
		double v = mat.getMaterialValues(ExponentialDamage.POISSON);

		double m0 = e0 / (2.0 * (1.0 + v));
		double k0 = e0 / (3.0 * (1.0 - 2.0 * v));

		Tensor strain = (Tensor) cv.get(MLFICMVolumetricDamageModelFilter.STRAIN_TENSOR);
		double tre = strain.getElement(0, 0) + strain.getElement(1, 1) + strain.getElement(2, 2);
		double trp = this.getPositiveTrace(strain);
		double trn = this.getNegativeTrace(strain);

		Tensor delta = new Tensor(2);
		delta.setElement(0, 0, 1.0);
		delta.setElement(1, 1, 1.0);
		delta.setElement(2, 2, 1.0);
		
		Tensor e = new Tensor(2);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				double value = strain.getValue(i, j) - delta.getValue(i, j) * (tre / 3.0);
				e.setValue(i, j, value);
			}
		}
		
		Tensor m = new Tensor(3);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				double a = 2.0 * m0 * (1.0 - wc) * e.getValue(i, j) + k0 * trp * delta.getValue(i, j);
				m.setValue(1, i, j, a);
				double b = 2.0 * m0 * (1.0 - wt) * e.getValue(i, j) + k0 * trn * delta.getValue(i, j);
				m.setValue(2, i, j, b);
			}
		}
		
		return m;
	}

	/** {@inheritDoc} */
	public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor strain = (Tensor) cv.get(MLFICMVolumetricDamageModelFilter.STRAIN_TENSOR);
		double tre = strain.getElement(0, 0) + strain.getElement(1, 1) + strain.getElement(2, 2);
		double hp = this.getHeavyside(tre);
		double hn = this.getHeavyside(-tre);
		
		Tensor n = new Tensor(3);
		n.setElement(0, 0, -1.0);
		n.setElement(1, 1, 0.0);
		n.setElement(2, 2, 0.0);
		n.setElement(0, 3, 0.0);
		n.setElement(1, 4, -1.0);
		n.setElement(2, 5, 0.0);
		n.setElement(0, 6, 0.0);
		n.setElement(1, 7, 0.0);
		n.setElement(2, 8, 0.0);
		
		return n;
	}

	/** {@inheritDoc} */
	public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor h = new Tensor(2);
		double dwpdkp = (Double) cv.get(MLFICMVolumetricDamageModelFilter.DW_P);
		double dwndkn = (Double) cv.get(MLFICMVolumetricDamageModelFilter.DW_N);
		h.setElement(0, 0, dwpdkp);
		h.setElement(1, 1, dwndkn);
		h.setElement(2, 2,  0.0);
		return h;
	}

	protected Tensor computeStressTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		double wt = (Double) cv.get(MLFICMVolumetricDamageModelFilter.W_P);
		double wc = (Double) cv.get(MLFICMVolumetricDamageModelFilter.W_N);

		double e0 = mat.getMaterialValues(ExponentialDamage.E0);
		double v = mat.getMaterialValues(ExponentialDamage.POISSON);

		double m0 = e0 / (2.0 * (1.0 + v));
		double k0 = e0 / (3.0 * (1 - 2.0 * v));

		double m = (1.0 - wt) * (1.0 - wc) * m0;
		double kp = (1.0 - wt) * k0;
		double kn = (1.0 - wc) * k0;

		Tensor strain = (Tensor) cv.get(MLFICMVolumetricDamageModelFilter.STRAIN_TENSOR);
		double tre = strain.getElement(0, 0) + strain.getElement(1, 1) + strain.getElement(2, 2);
		double trp = this.getPositiveTrace(strain);
		double trn = this.getNegativeTrace(strain);

		Tensor delta = new Tensor(2);
		delta.setElement(0, 0, 1.0);
		delta.setElement(1, 1, 1.0);
		delta.setElement(2, 2, 1.0);

		Tensor e = new Tensor(2);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				double value = strain.getValue(i, j) - delta.getValue(i, j) * (tre / 3.0);
				e.setValue(i, j, value);
			}
		}
	
		Tensor stress = new Tensor(2);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				double value = 2.0 * m * e.getValue(i, j) + kp * trp * delta.getValue(i, j) + kn * trn * delta.getValue(i, j);
				stress.setValue(i, j, value);
			}
		}
		
		return stress;
	}
	
	/** {@inheritDoc} */
	public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		Tensor strain = new Tensor(2);
		strain.setTensor(am.getActiveInternalVariablesTensor(e));
		cv.put(MLFICMVolumetricDamageModelFilter.STRAIN_TENSOR, strain);
		
		this.unLoadLaw(e, am, mat, cv, previous);  
		double wt = (Double) cv.get(MLFICMVolumetricDamageModelFilter.W_P);
		double wc = (Double) cv.get(MLFICMVolumetricDamageModelFilter.W_N);
//		if(wt>0){
//			System.out.println("wt: "+wt+" wc: "+wc);
//		}
//		if(wc>0){
//			System.out.println("wt: "+wt+" wc: "+wc);
//		}
		
		Tensor stress = this.computeStressTensor(am, mat, cv, previous);
		cv.put(MLFICMVolumetricDamageModelFilter.STRESS_TENSOR, stress);
	}

	/**
	 * The method computes the unload law.
	 * @param eigenvalues strain eigenvalues.
	 * @param am analysis model.
	 * @param mat material.
	 * @param cv constitutive variables.
	 * @param previous constitutive variables. 
	 */
	protected void unLoadLaw(IVector ev, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous)  throws Exception{
	
		Tensor strain = (Tensor) cv.get(MLFICMVolumetricDamageModelFilter.STRAIN_TENSOR);
		double trp = this.getPositiveTrace(strain);
		double trn = this.getNegativeTrace(strain);

		double alphaP = ((ExponentialDamage)mat).getMaterialValues(ExponentialDamage.ALPHA_T);
		double alphaN = ((ExponentialDamage)mat).getMaterialValues(ExponentialDamage.ALPHA_C);
		double bethaP = ((ExponentialDamage)mat).getMaterialValues(ExponentialDamage.BETHA_T);
		double bethaN = ((ExponentialDamage)mat).getMaterialValues(ExponentialDamage.BETHA_C);
		double k0P = ((ExponentialDamage)mat).getMaterialValues(ExponentialDamage.KAPPA_0_T);
		double k0N = ((ExponentialDamage)mat).getMaterialValues(ExponentialDamage.KAPPA_0_C);
		
		double wp = ((Damagable)mat).getDamageS(trp, alphaP, bethaP, k0P);
		double wn = ((Damagable)mat).getDamageS(-trn, alphaN, bethaN, k0N);
		double dwpdkp = ((Damagable)mat).getDamageT(trp, alphaP, bethaP, k0P);
		double dwndkn = ((Damagable)mat).getDamageT(-trn, alphaN, bethaN, k0N);
		
		double kpCur = (Double)cv.get(MLFICMVolumetricDamageModelFilter.KAPPA_P);
		double knCur = (Double)cv.get(MLFICMVolumetricDamageModelFilter.KAPPA_N);
		double kpPrev = (Double)previous.get(MLFICMVolumetricDamageModelFilter.KAPPA_P);
		double knPrev = (Double)previous.get(MLFICMVolumetricDamageModelFilter.KAPPA_N);
		
		if (kpCur < k0P) {
			kpCur = k0P;
		}
		if (Math.abs(knCur) < k0N) {
			knCur = -k0N;
		}
		if (trp > kpCur) {
			kpCur = trp;
		}
		if (Math.abs(trn) > Math.abs(knCur)) {
			knCur = trn;
		}
		cv.put(MLFICMVolumetricDamageModelFilter.KAPPA_P,kpCur);
		cv.put(MLFICMVolumetricDamageModelFilter.KAPPA_N,knCur);
		
		double ft = trp-kpCur;
		double ftp = ft-(Double)previous.get(MLFICMVolumetricDamageModelFilter.LOADING_FUNCTION_P);
		double ktp = kpCur-kpPrev;
		if (ft <= 0.0 && ktp == 0.0 && ftp >= 0.0 && kpCur == k0P) {
			// Elastic behavior
			wp = 0.0;
			dwpdkp = 0.0;
		} else if (ft == 0.0 && ktp >= 0.0 && ftp == 0.0 || ft == 0.0 && ktp >= 0.0 && ftp > 0.0) {
			// Loading with damage
			wp = ((Damagable)mat).getDamageS(trp, alphaP, bethaP, k0P);
			dwpdkp = ((Damagable)mat).getDamageT(trp, alphaP, bethaP, k0P);
		} else if (ft <= 0.0 && ktp == 0.0 && ftp < 0.0) {
			// Unloading
			wp = (Double)previous.get(MLFICMVolumetricDamageModelFilter.W_P);
			dwpdkp = (Double)previous.get(MLFICMVolumetricDamageModelFilter.DW_P);
		} else if (ft <= 0.0 && ktp == 0.0 && ftp > 0.0 && kpCur != k0P) {
			// Reloading
			wp = (Double)previous.get(MLFICMVolumetricDamageModelFilter.W_P);
			dwpdkp = (Double)previous.get(MLFICMVolumetricDamageModelFilter.DW_P);
		} else {
			wp = ((Damagable)mat).getDamageS(trp, alphaP, bethaP, k0P);
			dwpdkp = ((Damagable)mat).getDamageT(trp, alphaP, bethaP, k0P);
		}
		
		double fc = Math.abs(trn)-Math.abs(knCur);
		double fcp = fc-(Double)previous.get(MLFICMVolumetricDamageModelFilter.LOADING_FUNCTION_N);
		double kcp =  Math.abs(knCur)- Math.abs(knPrev);
		if (fc <= 0.0 && kcp == 0.0 && fcp >= 0.0 && Math.abs(knCur) == k0N) {
			// Elastic behavior
			wn = 0.0;
			dwndkn = 0.0;
		} else if (fc == 0.0 && kcp >= 0.0 && fcp == 0.0 || fc == 0.0 && kcp >= 0.0 && fcp > 0.0) {
			// Loading with damage
			wn = ((Damagable)mat).getDamageS(-trn, alphaN, bethaN, k0N);
			dwndkn = ((Damagable)mat).getDamageT(-trn, alphaN, bethaN, k0N);
		} else if (fc <= 0.0 && kcp == 0.0 && fcp < 0.0) {
			// Unloading
			wn = (Double)previous.get(MLFICMVolumetricDamageModelFilter.W_N);
			dwndkn = (Double)previous.get(MLFICMVolumetricDamageModelFilter.DW_N);
		} else if (fc <= 0.0 && kcp == 0.0 && fcp > 0.0 && Math.abs(knCur) != k0N) {
			// Reloading
			wn = (Double)previous.get(MLFICMVolumetricDamageModelFilter.W_N);
			dwndkn = (Double)previous.get(MLFICMVolumetricDamageModelFilter.DW_N);
		} else {
			wn = ((Damagable)mat).getDamageS(-trn, alphaN, bethaN, k0N);
			dwndkn = ((Damagable)mat).getDamageT(-trn, alphaN, bethaN, k0N);
		}
			
		cv.put(MLFICMVolumetricDamageModelFilter.W_P, wp);
		cv.put(MLFICMVolumetricDamageModelFilter.W_N, wn);
		cv.put(MLFICMVolumetricDamageModelFilter.DW_P, dwpdkp);
		cv.put(MLFICMVolumetricDamageModelFilter.DW_N, dwndkn);
	}
	
	protected double getHeavyside(double x) {
		double r = 0;
		if (x >= 0.0) {
			r = 1.0;
		} else {
			r = 0.0;
		}
		return r;
	}
	
	protected double getPositiveTrace(Tensor x) {
		double r = 0.0;
		double tr = x.getElement(0, 0) + x.getElement(1, 1) + x.getElement(2, 2);
		r = 0.5 * (tr + Math.abs(tr));
		return r;
	}

	protected double getNegativeTrace(Tensor x) {
		double r = 0.0;
		double tr = x.getElement(0, 0) + x.getElement(1, 1) + x.getElement(2, 2);
		r = 0.5 * (tr - Math.abs(tr));
		return r;
	}
	
	/** {@inheritDoc} */
	public int getNumberOfPreviousVariables() {
		return 9;
	}

	/** {@inheritDoc} */
	public int getNumberOfVariables() {
		return 8;
	}

	/** {@inheritDoc} */
	@Override
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
		Tensor t = new Tensor(2);
		double k0P = ((ExponentialDamage)mat).getMaterialValues(ExponentialDamage.KAPPA_0_T);
		double k0N = ((ExponentialDamage)mat).getMaterialValues(ExponentialDamage.KAPPA_0_C);

		cv.put(MLFICMVolumetricDamageModelFilter.STRAIN_TENSOR, t);
		cv.put(MLFICMVolumetricDamageModelFilter.W_P, 0.0);
		cv.put(MLFICMVolumetricDamageModelFilter.W_N, 0.0);
		cv.put(MLFICMVolumetricDamageModelFilter.DW_P, 0.0);
		cv.put(MLFICMVolumetricDamageModelFilter.DW_P, 0.0);
		cv.put(MLFICMVolumetricDamageModelFilter.KAPPA_P, k0P);
		cv.put(MLFICMVolumetricDamageModelFilter.KAPPA_N, k0N);
		cv.put(MLFICMVolumetricDamageModelFilter.LOADING_FUNCTION_P, -k0P);
		cv.put(MLFICMVolumetricDamageModelFilter.LOADING_FUNCTION_N, -k0N);
		
		previous.put(MLFICMVolumetricDamageModelFilter.STRAIN_TENSOR, t);
		previous.put(MLFICMVolumetricDamageModelFilter.W_P, 0.0);
		previous.put(MLFICMVolumetricDamageModelFilter.W_N, 0.0);
		previous.put(MLFICMVolumetricDamageModelFilter.DW_P, 0.0);
		previous.put(MLFICMVolumetricDamageModelFilter.DW_N, 0.0);
		previous.put(MLFICMVolumetricDamageModelFilter.KAPPA_P, k0P);
		previous.put(MLFICMVolumetricDamageModelFilter.KAPPA_N, k0N);
		previous.put(MLFICMVolumetricDamageModelFilter.LOADING_FUNCTION_P, -k0P);
		previous.put(MLFICMVolumetricDamageModelFilter.LOADING_FUNCTION_N, -k0N);
		
		cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
		cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
	}

	/** {@inheritDoc} */
	@Override
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(MLFICMVolumetricDamageModelFilter.KAPPA_P, cv.get(MLFICMVolumetricDamageModelFilter.KAPPA_P));
		previous.put(MLFICMVolumetricDamageModelFilter.KAPPA_N, cv.get(MLFICMVolumetricDamageModelFilter.KAPPA_N));
		previous.put(MLFICMVolumetricDamageModelFilter.LOADING_FUNCTION_P, cv.get(MLFICMVolumetricDamageModelFilter.LOADING_FUNCTION_P));
		previous.put(MLFICMVolumetricDamageModelFilter.LOADING_FUNCTION_N, cv.get(MLFICMVolumetricDamageModelFilter.LOADING_FUNCTION_N));
		previous.put(MLFICMVolumetricDamageModelFilter.W_P, cv.get(MLFICMVolumetricDamageModelFilter.W_P));
		previous.put(MLFICMVolumetricDamageModelFilter.W_N, cv.get(MLFICMVolumetricDamageModelFilter.W_N));
		previous.put(MLFICMVolumetricDamageModelFilter.DW_P, cv.get(MLFICMVolumetricDamageModelFilter.DW_P));
		previous.put(MLFICMVolumetricDamageModelFilter.DW_P, cv.get(MLFICMVolumetricDamageModelFilter.DW_N));
	}

}
