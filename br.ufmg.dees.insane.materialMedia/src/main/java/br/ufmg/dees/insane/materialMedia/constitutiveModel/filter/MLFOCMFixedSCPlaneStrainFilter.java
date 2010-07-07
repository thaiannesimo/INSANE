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
import br.ufmg.dees.insane.materialMedia.material.FractureMechanicsBasedMaterials;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.eigenvalueSolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * This class represents a smeared cracking fixed direction constitutive model with multiples
 * loading functions.
 * @author Samuel Silva Penna
 * @since 23/06/2010
 */
public class MLFOCMFixedSCPlaneStrainFilter extends OrthotropicConstitutiveModelFilter implements Serializable {

	private static final long serialVersionUID = 1L;

	/** The transformation matrix. */
	public static final String TRANSFORMATION_MATRIX = "TRANSFORMATION_MATRIX";

	/** The strain eigenvalues matrix. */
	public static final String STRAIN_EIGENVALUES = "STRAIN_EIGENVALUES";

	public static final String W_1 = "W1";

	public static final String W_2 = "W2";
	
	public static final String W_3 = "W3";

	public static final String DW_1 = "DW1";

	public static final String DW_2 = "DW2";
	
	public static final String DW_3 = "DW3";

	public static final String KAPPA_1 = "KAPPA_1";

	public static final String KAPPA_2 = "KAPPA_2";
	
	public static final String KAPPA_3 = "KAPPA_3";
	
	/** The loading function 1.*/
	public static final String LOADING_FUNCTION_1 = "LOADING_FUNCTION_1";
	
	/** The loading function 2.*/
	public static final String LOADING_FUNCTION_2 = "LOADING_FUNCTION_2";
	
	/** The loading function 3.*/
	public static final String LOADING_FUNCTION_3 = "LOADING_FUNCTION_3";

	public static final String IS_DAMAGE = "IS_DAMAGE";

	public boolean isFirst1 = true;
	public boolean isFirst2 = true;
	public boolean isFirst3 = true;

	/** Constructs this Constitutive Model. */
	public MLFOCMFixedSCPlaneStrainFilter() {

	}

	/**
	 * @param am The analysis model.
	 * @param mat The material model.
	 * @param cv The constitutives variables.
	 * @return the secant tensor.
	 */
	public Tensor getElasticTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv){
		Tensor secantOperator = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs())); 
		return secantOperator;
	}
	
	/** {@inheritDoc} */
	public Tensor getSecantTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		double w1 = (Double) cv.get(MLFOCMFixedSCAxisymmetricFilter.W_1);
		double w2 = (Double) cv.get(MLFOCMFixedSCAxisymmetricFilter.W_2);
		double w3 = (Double) cv.get(MLFOCMFixedSCAxisymmetricFilter.W_3);

		double fi1 = 1.0 - w1;
		double fi2 = 1.0 - w2;
		double fi3 = 1.0 - w3;

		double e0 = mat.getMaterialValues(FractureMechanicsBasedMaterials.E0);
		double v = mat.getMaterialValues(FractureMechanicsBasedMaterials.POISSON);
		double bth = mat.getMaterialValues(FractureMechanicsBasedMaterials.BTH).doubleValue();
		double g0 = e0 / (2.0 * (1.0 + v));
		double g12 = (fi1 * fi2 * (e0 * e0 * e0)) / (e0 * fi1 + e0 * fi2 + 2.0 * v * fi1 * fi2 * (e0 * e0));
		if (g12 < bth * g0) {
			g12 = bth * g0;
		}
		double g13 = (fi1 * fi3 * (e0 * e0 * e0)) / (e0 * fi1 + e0 * fi3 + 2.0 * v * fi1 * fi3 * (e0 * e0));
		if (g13 < bth * g0) {
			g13 = bth * g0;
		}
		double g23 = (fi2 * fi3 * (e0 * e0 * e0)) / (e0 * fi2 + e0 * fi3 + 2.0 * v * fi2 * fi3 * (e0 * e0));
		if (g23 < bth * g0) {
			g23 = bth * g0;
		}
		
		double coef = 1.0 / (((2.0 * (v * v * v)) / (e0 * e0 * e0)) - (1.0 / (fi1 * fi2 * fi3 * (e0 * e0 * e0))) 
				+ ((v * v) / (fi1 * (e0 * e0 * e0))) + ((v * v) / (fi2 * (e0 * e0 * e0))) + ((v * v) / (fi3 * (e0 * e0 * e0))));

		double e1111 = coef * (((v * v) / (e0 * e0)) - 1.0 / (fi2 * fi3 * (e0 * e0)));
		double e1122 = coef * ((-(v * v) / (e0 * e0)) - v / (fi3 * (e0 * e0)));
		double e1133 = coef * ((-(v * v) / (e0 * e0)) - v / (fi3 * (e0 * e0)));
		double e2222 = coef * (((v * v) / (e0 * e0)) - 1.0 / (fi1 * fi3 * (e0 * e0)));
		double e2211 = e1122;
		double e2233 = coef * ((-(v * v) / (e0 * e0)) - v / (fi1 * (e0 * e0)));
		double e3333 = coef * (((v * v) / (e0 * e0)) - 1.0 / (fi1 * fi2 * (e0 * e0)));
		double e3311 = e1133;
		double e3322 = e2233;
		double e1212 = g12;
//		double e1313 = g13;
//		double e2323 = g23;
		
		Tensor secantTensor = new Tensor(4);
		secantTensor.setElement(0, 0, e1111);
		secantTensor.setElement(1, 1, e1122);
		secantTensor.setElement(2, 2, e1133);
		secantTensor.setElement(3, 3, e2211);
		secantTensor.setElement(4, 4, e2222);
		secantTensor.setElement(5, 5, e2233);
		secantTensor.setElement(6, 6, e3311);
		secantTensor.setElement(7, 7, e3322);
		secantTensor.setElement(8, 8, e3333);
		secantTensor.setElement(0, 4, e1212);
//		secantTensor.setElement(0, 8, e1313);
//		secantTensor.setElement(4, 8, e2323);

		return secantTensor;
	}

	/** {@inheritDoc} */
	public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		double w1 = (Double) cv.get(MLFOCMFixedSCAxisymmetricFilter.W_1);
		double w2 = (Double) cv.get(MLFOCMFixedSCAxisymmetricFilter.W_2);
		double w3 = (Double) cv.get(MLFOCMFixedSCAxisymmetricFilter.W_3);

		double fi1 = 1.0 - w1;
		double fi2 = 1.0 - w2;
		double fi3 = 1.0 - w3;
		
		double nfi1 = -fi1;
		double nfi2 = -fi2;
		double nfi3 = -fi3;

		double e0 = mat.getMaterialValues(FractureMechanicsBasedMaterials.E0);
		double v = mat.getMaterialValues(FractureMechanicsBasedMaterials.POISSON);
		
		double den = -(2.0*(v*v*v)/(e0*e0*e0))+((v*v)/((e0*e0*e0)*nfi1))+((v*v)/((e0*e0*e0)*nfi2))+((v*v)/((e0*e0*e0)*nfi3))-(1.0/((e0*e0*e0)*nfi1*nfi2*nfi3));
		double den2 = den*den;
		
		double dE1111Dw1 = -((((v*v)/((e0*e0*e0)*nfi1*nfi1))-(1.0/((e0*e0*e0)*nfi1*nfi1*nfi2*nfi3)))*(((v*v)/(e0*e0))-(1.0/((e0*e0)*nfi2*nfi3))))/den2;
		double dE1111Dw2 = -((((v*v)/((e0*e0*e0)*nfi2*nfi2))-(1.0/((e0*e0*e0)*nfi1*nfi2*nfi2*nfi3)))*(((v*v)/(e0*e0))-(1.0/((e0*e0)*nfi2*nfi3))))/den2
							-(1.0/((e0*e0)*nfi2*nfi2*nfi3*den));
		double dE1111Dw3 = -((((v*v)/((e0*e0*e0)*nfi3*nfi3))-(1.0/((e0*e0*e0)*nfi1*nfi2*nfi3*nfi3)))*(((v*v)/(e0*e0))-(1.0/((e0*e0)*nfi2*nfi3))))/den2
							-(1.0/((e0*e0)*nfi2*nfi3*nfi3*den));
		
		double dE1122Dw1 = ((((v*v)/((e0*e0*e0)*nfi1*nfi1))-(1.0/((e0*e0*e0)*nfi1*nfi1*nfi2*nfi3)))*(((v*v)/(e0*e0))-(v/((e0*e0)*nfi3))))/den2;
		double dE1122Dw2 = ((((v*v)/((e0*e0*e0)*nfi2*nfi2))-(1.0/((e0*e0*e0)*nfi1*nfi2*nfi2*nfi3)))*(((v*v)/(e0*e0))-(v/((e0*e0)*nfi3))))/den2;
		double dE1122Dw3 = ((((v*v)/((e0*e0*e0)*nfi3*nfi3))-(1.0/((e0*e0*e0)*nfi1*nfi2*nfi3*nfi3)))*(((v*v)/(e0*e0))-(v/((e0*e0)*nfi3))))/den2
							+(v/((e0*e0)*nfi3*nfi3*den));
		
		double dE1133Dw1 = ((((v*v)/((e0*e0*e0)*nfi1*nfi1))-(1.0/((e0*e0*e0)*nfi1*nfi1*nfi2*nfi3)))*(((v*v)/(e0*e0))-(v/((e0*e0)*nfi2))))/den2;
		double dE1133Dw2 = ((((v*v)/((e0*e0*e0)*nfi2*nfi2))-(1.0/((e0*e0*e0)*nfi1*nfi2*nfi2*nfi3)))*(((v*v)/(e0*e0))-(v/((e0*e0)*nfi2))))/den2
							+(v/((e0*e0)*nfi2*nfi2*den));
		double dE1133Dw3 = ((((v*v)/((e0*e0*e0)*nfi3*nfi3))-(1.0/((e0*e0*e0)*nfi1*nfi1*nfi3*nfi3)))*(((v*v)/(e0*e0))-(v/((e0*e0)*nfi2))))/den2;
		
		
		double dE2222Dw1 = -((((v*v)/((e0*e0*e0)*nfi1*nfi1))-(1.0/((e0*e0*e0)*nfi1*nfi1*nfi2*nfi3)))*(((v*v)/(e0*e0))-(1.0/((e0*e0)*nfi1*nfi3))))/den2
							-(1.0/((e0*e0)*nfi1*nfi1*nfi3*den));
		double dE2222Dw2 = -((((v*v)/((e0*e0*e0)*nfi2*nfi2))-(1.0/((e0*e0*e0)*nfi1*nfi2*nfi2*nfi3)))*(((v*v)/(e0*e0))-(1.0/((e0*e0)*nfi1*nfi3))))/den2;
		double dE2222Dw3 = -((((v*v)/((e0*e0*e0)*nfi3*nfi3))-(1.0/((e0*e0*e0)*nfi1*nfi2*nfi3*nfi3)))*(((v*v)/(e0*e0))-(1.0/((e0*e0)*nfi1*nfi3))))/den2
							-(1.0/((e0*e0)*nfi1*nfi3*nfi3*den));
		
		double dE2211Dw1 = dE1122Dw1;
		double dE2211Dw2 = dE1122Dw2;
		double dE2211Dw3 = dE1122Dw3;
		
		double dE2233Dw1 = ((((v*v)/((e0*e0*e0)*nfi1*nfi1))-(1.0/((e0*e0*e0)*nfi1*nfi1*nfi2*nfi3)))*(((v*v)/(e0*e0))-(v/((e0*e0)*nfi1))))/den2
							+(v/((e0*e0)*nfi1*nfi1*den));
		double dE2233Dw2 = ((((v*v)/((e0*e0*e0)*nfi2*nfi2))-(1.0/((e0*e0*e0)*nfi1*nfi2*nfi2*nfi3)))*(((v*v)/(e0*e0))-(v/((e0*e0)*nfi1))))/den2;
		double dE2233Dw3 = ((((v*v)/((e0*e0*e0)*nfi3*nfi3))-(1.0/((e0*e0*e0)*nfi1*nfi2*nfi3*nfi3)))*(((v*v)/(e0*e0))-(v/((e0*e0)*nfi1))))/den2;
		
		double dE3311Dw1 = dE1133Dw1;
		double dE3311Dw2 = dE1133Dw2;
		double dE3311Dw3 = dE1133Dw3;
		
		double dE3322Dw1 = dE2233Dw1;
		double dE3322Dw2 = dE2233Dw2;
		double dE3322Dw3 = dE2233Dw3;
		
		double dE3333Dw1 = -((((v*v)/((e0*e0*e0)*nfi1*nfi1))-(1.0/((e0*e0*e0)*nfi1*nfi1*nfi2*nfi3)))*(((v*v)/(e0*e0))-(1.0/((e0*e0)*nfi1*nfi2))))/den2
							-(1.0/((e0*e0)*nfi1*nfi1*nfi2*den));
		double dE3333Dw2 = -((((v*v)/((e0*e0*e0)*nfi2*nfi2))-(1.0/((e0*e0*e0)*nfi1*nfi2*nfi2*nfi3)))*(((v*v)/(e0*e0))-(1.0/((e0*e0)*nfi1*nfi2))))/den2
							-(1.0/((e0*e0)*nfi1*nfi2*nfi2*den));
		double dE3333Dw3 = -((((v*v)/((e0*e0*e0)*nfi3*nfi3))-(1.0/((e0*e0*e0)*nfi1*nfi1*nfi3*nfi3)))*(((v*v)/(e0*e0))-(1.0/((e0*e0)*nfi1*nfi2))))/den2;
		
		double coef = (e0*nfi1)+(e0*nfi2)-(2.0*(e0*e0)*v*nfi1*nfi2);
		double coef2 = coef*coef;
		
		double dE1212Dw1 = (((e0*e0*e0)*nfi1*nfi2)*(e0-2.0*(e0*e0)*v*nfi2)/coef2)-((e0*e0*e0*nfi2)/coef);
		double dE1212Dw2 = (((e0*e0*e0)*nfi1*nfi2)*(e0-2.0*(e0*e0)*v*nfi1)/coef2)-((e0*e0*e0*nfi1)/coef);
		double dE1212Dw3 = 0.0;

//		coef = (e0*nfi1)+(e0*nfi3)-(2.0*(e0*e0)*v*nfi1*nfi3);
//		coef2 = coef*coef;
//		
//		double dE1313Dw1 = (((e0*e0*e0)*nfi1*nfi3)*(e0-2.0*(e0*e0)*v*nfi3)/coef2)-((e0*e0*e0*nfi3)/coef);
//		double dE1313Dw2 = 0.0;
//		double dE1313Dw3 = (((e0*e0*e0)*nfi1*nfi3)*(e0-2.0*(e0*e0)*v*nfi1)/coef2)-((e0*e0*e0*nfi1)/coef);
//		
//		coef = (e0*nfi2)+(e0*nfi3)-(2.0*(e0*e0)*v*nfi3*nfi3);
//		coef2 = coef*coef;
//		
//		double dE2323Dw1 = 0.0;
//		double dE2323Dw2 = (((e0*e0*e0)*nfi2*nfi3)*(e0-2.0*(e0*e0)*v*nfi3)/coef2)-((e0*e0*e0*nfi3)/coef);
//		double dE2323Dw3 = (((e0*e0*e0)*nfi2*nfi3)*(e0-2.0*(e0*e0)*v*nfi2)/coef2)-((e0*e0*e0*nfi2)/coef);
		
		Tensor mnc = new Tensor(3);
		mnc.setElement(0, 0, 1.0);
		mnc.setElement(1, 4, 1.0);
		mnc.setElement(2, 8, 1.0);

		Tensor mm = new Tensor(5);
		mm.setElement(0, 0, dE1111Dw1*mnc.getElement(0, 0));
		mm.setElement(1, 1, dE1122Dw1*mnc.getElement(0, 0));
		mm.setElement(2, 2, dE1133Dw1*mnc.getElement(0, 0));
		mm.setElement(3, 3, dE2211Dw1*mnc.getElement(0, 0));
		mm.setElement(4, 4, dE2222Dw1*mnc.getElement(0, 0));
		mm.setElement(5, 5, dE2233Dw1*mnc.getElement(0, 0));
		mm.setElement(6, 6, dE3311Dw1*mnc.getElement(0, 0));
		mm.setElement(7, 7, dE3322Dw1*mnc.getElement(0, 0));
		mm.setElement(8, 8, dE3333Dw1*mnc.getElement(0, 0));
		mm.setElement(0, 4, dE1212Dw1*mnc.getElement(0, 0));
//		mm.setElement(0, 8, dE1313Dw1*mnc.getElement(0, 0));
//		mm.setElement(4, 8, dE2323Dw1*mnc.getElement(0, 0));
		
		mm.setElement(0, 9, dE1111Dw2*mnc.getElement(1, 4));
		mm.setElement(1, 10, dE1122Dw2*mnc.getElement(1, 4));
		mm.setElement(2, 11, dE1133Dw2*mnc.getElement(1, 4));
		mm.setElement(3, 12, dE2211Dw2*mnc.getElement(1, 4));
		mm.setElement(4, 13, dE2222Dw2*mnc.getElement(1, 4));
		mm.setElement(5, 14, dE2233Dw2*mnc.getElement(1, 4));
		mm.setElement(6, 15, dE3311Dw2*mnc.getElement(1, 4));
		mm.setElement(7, 16, dE3322Dw2*mnc.getElement(1, 4));
		mm.setElement(8, 17, dE3333Dw2*mnc.getElement(1, 4));
		mm.setElement(0, 13, dE1212Dw2*mnc.getElement(1, 4));
//		mm.setElement(0, 17, dE1313Dw2*mnc.getElement(1, 4));
//		mm.setElement(4, 17, dE2323Dw2*mnc.getElement(1, 4));
		
		mm.setElement(0, 18, dE1111Dw3*mnc.getElement(2, 8));
		mm.setElement(1, 19, dE1122Dw3*mnc.getElement(2, 8));
		mm.setElement(2, 20, dE1133Dw3*mnc.getElement(2, 8));
		mm.setElement(3, 21, dE2211Dw3*mnc.getElement(2, 8));
		mm.setElement(4, 22, dE2222Dw3*mnc.getElement(2, 8));
		mm.setElement(5, 23, dE2233Dw3*mnc.getElement(2, 8));
		mm.setElement(6, 24, dE3311Dw3*mnc.getElement(2, 8));
		mm.setElement(7, 25, dE3322Dw3*mnc.getElement(2, 8));
		mm.setElement(8, 26, dE3333Dw3*mnc.getElement(2, 8));
		mm.setElement(0, 22, dE1212Dw3*mnc.getElement(2, 8));
//		mm.setElement(0, 26, dE1313Dw3*mnc.getElement(2, 8));
//		mm.setElement(4, 26, dE2323Dw3*mnc.getElement(2, 8));

		Tensor strains = new Tensor(2);
		strains = (Tensor) cv.get(MLFOCMFixedSCAxisymmetricFilter.STRAIN_EIGENVALUES);

		Tensor m = new Tensor(mm.mijklDOTkl(strains));

		return m;
	}

	/** {@inheritDoc} */
	public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor n = new Tensor(3);
		n.setElement(0, 0, 1.0);
		n.setElement(1, 4, 1.0);
		n.setElement(2, 8, 1.0);
		return n;
	}

	/** {@inheritDoc} */
	public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor h = new Tensor(2);
		double dw1dk1 = (Double) cv.get(MLFOCMFixedSCAxisymmetricFilter.DW_1);
		double dw2dk2 = (Double) cv.get(MLFOCMFixedSCAxisymmetricFilter.DW_2);
		double dw3dk3 = (Double) cv.get(MLFOCMFixedSCAxisymmetricFilter.DW_3);
		h.setElement(0, 0, dw1dk1);
		h.setElement(1, 1, dw2dk2);
		h.setElement(2, 2, dw3dk3);
		return h;
	}

	/** {@inheritDoc} */
	public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		
		if(!((Boolean)cv.get(MLFOCMFixedSCAxisymmetricFilter.IS_DAMAGE))){
			IMatrix aux = am.getActiveInternalVariablesTensor(e);
			IEigenvalueDecomposition ievd = new IEigenvalueDecomposition(aux);
			IMatrix values = ievd.getD();

			Tensor strainEigenvalues = new Tensor(2);
			strainEigenvalues.setTensor(values);
			cv.put(MLFOCMFixedSCAxisymmetricFilter.STRAIN_EIGENVALUES, strainEigenvalues);
			
			 IMatrix eigenvectors = new IMatrix(ievd.getV());
			 eigenvectors.transpose();
			 IMatrix transMatrix = am.getStrainTransformationMatrix(eigenvectors);
			 transMatrix.setIdentity();
			 cv.put(MLFOCMFixedSCAxisymmetricFilter.TRANSFORMATION_MATRIX, transMatrix);
			 
			// Computing the crack limit
			double et = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_T);
			double ec = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_C);

			double e1 = strainEigenvalues.getElement(0, 0);
			double e2 = strainEigenvalues.getElement(1, 1);
			double e3 = strainEigenvalues.getElement(2, 2);
			// Checking if starts cracking
			if(e1>=0){
				if (Math.abs(et) - Math.abs(e1) < MLFOCMFixedSCAxisymmetricFilter.ZERO) {
					cv.put(MLFOCMFixedSCAxisymmetricFilter.IS_DAMAGE, new Boolean(true));
					previous.put(MLFOCMFixedSCAxisymmetricFilter.TRANSFORMATION_MATRIX, transMatrix);
				}
			}else{
				if (Math.abs(ec) - Math.abs(e1) < MLFOCMFixedSCAxisymmetricFilter.ZERO) {
					cv.put(MLFOCMFixedSCAxisymmetricFilter.IS_DAMAGE, new Boolean(true));
					previous.put(MLFOCMFixedSCAxisymmetricFilter.TRANSFORMATION_MATRIX, transMatrix);
				}
			}
			
			if(e2>=0){
				if (Math.abs(et) - Math.abs(e2) < MLFOCMFixedSCAxisymmetricFilter.ZERO) {
					cv.put(MLFOCMFixedSCAxisymmetricFilter.IS_DAMAGE, new Boolean(true));
					previous.put(MLFOCMFixedSCAxisymmetricFilter.TRANSFORMATION_MATRIX, transMatrix);
				}
			}else{
				if (Math.abs(ec) - Math.abs(e2) < MLFOCMFixedSCAxisymmetricFilter.ZERO) {
					cv.put(MLFOCMFixedSCAxisymmetricFilter.IS_DAMAGE, new Boolean(true));
					previous.put(MLFOCMFixedSCAxisymmetricFilter.TRANSFORMATION_MATRIX, transMatrix);
				}
			}
			
			if(e3>=0){
				if (Math.abs(et) - Math.abs(e3) < MLFOCMFixedSCAxisymmetricFilter.ZERO) {
					cv.put(MLFOCMFixedSCAxisymmetricFilter.IS_DAMAGE, new Boolean(true));
					previous.put(MLFOCMFixedSCAxisymmetricFilter.TRANSFORMATION_MATRIX, transMatrix);
				}
			}else{
				if (Math.abs(ec) - Math.abs(e3) < MLFOCMFixedSCAxisymmetricFilter.ZERO) {
					cv.put(MLFOCMFixedSCAxisymmetricFilter.IS_DAMAGE, new Boolean(true));
					previous.put(MLFOCMFixedSCAxisymmetricFilter.TRANSFORMATION_MATRIX, transMatrix);
				}
			}
			
			
		} else{
			cv.put(MLFOCMFixedSCAxisymmetricFilter.TRANSFORMATION_MATRIX, previous.get(MLFOCMFixedSCAxisymmetricFilter.TRANSFORMATION_MATRIX));
			IVector localStrain = ((IMatrix) cv.get(MLFOCMFixedSCAxisymmetricFilter.TRANSFORMATION_MATRIX)).mul(e);
			
			IMatrix values = am.getActiveInternalVariablesTensor(localStrain);
			Tensor strainEigenvalues = new Tensor(2);
			strainEigenvalues.setTensor(values);

			cv.put(MLFOCMFixedSCAxisymmetricFilter.STRAIN_EIGENVALUES, strainEigenvalues);
		}	
		this.unLoadLaw1(e, am, mat, cv, previous);   // funciona
	}

	/**
	 * The method computes the unload law.
	 * @param eigenvalues strain eigenvalues.
	 * @param am analysis model.
	 * @param mat material.
	 * @param cv constitutive variables.
	 * @param previous constitutive variables. 
	 */
	protected void unLoadLaw1(IVector ev, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous)  throws Exception{
		Tensor currentStrainEigenvalues = (Tensor) cv.get(MLFOCMFixedSCAxisymmetricFilter.STRAIN_EIGENVALUES);
		
		// Getting the KAPPA values;
		double et = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_T);
		double ec = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_C);
		
		if (isFirst1) {
			if (currentStrainEigenvalues.getElement(0,0) >= 0.0) {
				cv.put(MLFOCMFixedSCAxisymmetricFilter.KAPPA_1, et);
				previous.put(MLFOCMFixedSCAxisymmetricFilter.KAPPA_1, et);
			} else {
				cv.put(MLFOCMFixedSCAxisymmetricFilter.KAPPA_1, ec);
				previous.put(MLFOCMFixedSCAxisymmetricFilter.KAPPA_1, ec);
			}
			isFirst1 = false;
		}
		if (isFirst2) {
			if (currentStrainEigenvalues.getElement(1,1) >= 0.0) {
				cv.put(MLFOCMFixedSCAxisymmetricFilter.KAPPA_2, et);
				previous.put(MLFOCMFixedSCAxisymmetricFilter.KAPPA_2, et);
			} else {
				cv.put(MLFOCMFixedSCAxisymmetricFilter.KAPPA_2, ec);
				previous.put(MLFOCMFixedSCAxisymmetricFilter.KAPPA_2, ec);
			}
			isFirst2 = false;
		}
//		if (isFirst3) {
//			if (currentStrainEigenvalues.getElement(2,2) >= 0.0) {
//				cv.put(MLFOCMFixedSCAxisymmetricFilter.KAPPA_3, et);
//				previous.put(MLFOCMFixedSCAxisymmetricFilter.KAPPA_3, et);
//			} else {
//				cv.put(MLFOCMFixedSCAxisymmetricFilter.KAPPA_3, ec);
//				previous.put(MLFOCMFixedSCAxisymmetricFilter.KAPPA_3, ec);
//			}
//			isFirst3 = false;
//		}
		
		// Computing the history variable in direction 1.
		double preMaxStrain = (Double) previous.get(MLFOCMFixedSCAxisymmetricFilter.KAPPA_1);
		double curEQVS = currentStrainEigenvalues.getElement(0,0);
		if (curEQVS >= 0.0) {
			if (preMaxStrain <= curEQVS) {
				cv.put(MLFOCMFixedSCAxisymmetricFilter.KAPPA_1, curEQVS);
			} else {
				cv.put(MLFOCMFixedSCAxisymmetricFilter.KAPPA_1, preMaxStrain);
			}

		} else {
			if (Math.abs(preMaxStrain) <= Math.abs(curEQVS)) {
				cv.put(MLFOCMFixedSCAxisymmetricFilter.KAPPA_1, curEQVS);
			} else {
				cv.put(MLFOCMFixedSCAxisymmetricFilter.KAPPA_1, preMaxStrain);
			}
		}
		
		// Computing the history variable in direction 2.
		preMaxStrain = (Double) previous.get(MLFOCMFixedSCAxisymmetricFilter.KAPPA_2);
		curEQVS = currentStrainEigenvalues.getElement(1,1);
		if (curEQVS >= 0.0) {
			if (preMaxStrain <= curEQVS) {
				cv.put(MLFOCMFixedSCAxisymmetricFilter.KAPPA_2, curEQVS);
			} else {
				cv.put(MLFOCMFixedSCAxisymmetricFilter.KAPPA_2, preMaxStrain);
			}

		} else {
			if (Math.abs(preMaxStrain) <= Math.abs(curEQVS)) {
				cv.put(MLFOCMFixedSCAxisymmetricFilter.KAPPA_2, curEQVS);
			} else {
				cv.put(MLFOCMFixedSCAxisymmetricFilter.KAPPA_2, preMaxStrain);
			}
		}
		
//		// Computing the history variable in direction 3.
//		preMaxStrain = (Double) previous.get(MLFOCMFixedSCAxisymmetricFilter.KAPPA_3);
//		curEQVS = currentStrainEigenvalues.getElement(2,2);
//		if (curEQVS >= 0.0) {
//			if (preMaxStrain <= curEQVS) {
//				cv.put(MLFOCMFixedSCAxisymmetricFilter.KAPPA_3, curEQVS);
//			} else {
//				cv.put(MLFOCMFixedSCAxisymmetricFilter.KAPPA_3, preMaxStrain);
//			}
//
//		} else {
//			if (Math.abs(preMaxStrain) <= Math.abs(curEQVS)) {
//				cv.put(MLFOCMFixedSCAxisymmetricFilter.KAPPA_3, curEQVS);
//			} else {
//				cv.put(MLFOCMFixedSCAxisymmetricFilter.KAPPA_3, preMaxStrain);
//			}
//		}
		
		double cW1 = 0.0;
		double cW2 = 0.0;
		double cW3 = 0.0;
		double cDW1 = 0.0;
		double cDW2 = 0.0;
		double cDW3 = 0.0;
		double ev1Cur = Math.abs(currentStrainEigenvalues.getElement(0,0));
		double ev2Cur = Math.abs(currentStrainEigenvalues.getElement(1,1));
//		double ev3Cur = Math.abs(currentStrainEigenvalues.getElement(2,2));
		
		double aux = currentStrainEigenvalues.getElement(0,0);
		if (aux > 0.0) {
			// Computing conditions in direction 1;
			double k01 = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_T);
			double k1cur = (Double) cv.get(MLFOCMFixedSCAxisymmetricFilter.KAPPA_1);
			double k1prev = (Double) previous.get(MLFOCMFixedSCAxisymmetricFilter.KAPPA_1);
			double f1 = ev1Cur - k1cur;
			double k1p = k1cur - k1prev;
			double f1p = f1 - ((Double) previous.get(MLFOCMFixedSCAxisymmetricFilter.LOADING_FUNCTION_1));
			
			if (f1 <= 0.0 && k1p == 0.0 && f1p >= 0.0 && k1cur == k01) {
				// Elastic behavior
				cW1 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(0, 0));
				cDW1 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(0, 0));
			} else if (f1 == 0.0 && k1p >= 0.0 && f1p == 0.0 || f1 == 0.0 && k1p >= 0.0 && f1p > 0.0) {
				// Loading with damage
				cW1 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(0, 0));
				cDW1 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(0, 0));
			} else if (f1 <= 0.0 && k1p == 0.0 && f1p < 0.0) {
				// Unloading
				cW1 =  (Double)previous.get(MLFOCMFixedSCAxisymmetricFilter.W_1);
				cDW1 = (Double)previous.get(MLFOCMFixedSCAxisymmetricFilter.W_1);
			} else if (f1 <= 0.0 && k1p == 0.0 && f1p > 0.0 && k1cur != k01) {
				// Reloading
				cW1 =  (Double)previous.get(MLFOCMFixedSCAxisymmetricFilter.W_1);
				cDW1 = (Double)previous.get(MLFOCMFixedSCAxisymmetricFilter.W_1);
			} else {
				System.out.println("Tilt");
				cW1 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(0, 0));
				cDW1 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(0, 0));
			}
			cv.put(MLFOCMFixedSCAxisymmetricFilter.LOADING_FUNCTION_1, f1);
		} else {
			// Computing conditions in direction 1;
			double k01 = Math.abs(((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_C));
			double k1cur = Math.abs((Double) cv.get(MLFOCMFixedSCAxisymmetricFilter.KAPPA_1));
			double k1prev = Math.abs((Double) previous.get(MLFOCMFixedSCAxisymmetricFilter.KAPPA_1));
			double f1 = ev1Cur - k1cur;
			double k1p = k1cur - k1prev;
			double f1p = f1 - ((Double) previous.get(MLFOCMFixedSCAxisymmetricFilter.LOADING_FUNCTION_1));

			if (f1 <= 0.0 && k1p == 0.0 && f1p >= 0.0 && k1cur == k01) {
				// Elastic behavior
				cW1 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(0, 0));
				cDW1 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(0, 0));
			} else if (f1 == 0.0 && k1p >= 0.0 && f1p == 0.0 || f1 == 0.0 && k1p >= 0.0 && f1p > 0.0) {
				// Loading with damage
				cW1 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(0, 0));
				cDW1 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(0, 0));
			} else if (f1 <= 0.0 && k1p == 0.0 && f1p < 0.0) {
				// Unloading
				cW1 =  (Double)previous.get(MLFOCMFixedSCAxisymmetricFilter.W_1);
				cDW1 = (Double)previous.get(MLFOCMFixedSCAxisymmetricFilter.W_1);
			} else if (f1 <= 0.0 && k1p == 0.0 && f1p > 0.0 && k1cur != k01) {
				// Reloading
				cW1 =  (Double)previous.get(MLFOCMFixedSCAxisymmetricFilter.W_1);
				cDW1 = (Double)previous.get(MLFOCMFixedSCAxisymmetricFilter.W_1);
			} else {
				System.out.println("Tilt");
				cW1 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(0, 0));
				cDW1 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(0, 0));
			}
			cv.put(MLFOCMFixedSCAxisymmetricFilter.LOADING_FUNCTION_1, f1);
		}

		aux = currentStrainEigenvalues.getElement(1,1);
		if (aux > 0.0) {
			// Computing conditions in direction 2;
			double k02 = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_T);
			double k2cur = (Double) cv.get(MLFOCMFixedSCAxisymmetricFilter.KAPPA_2);
			double k2prev = (Double) previous.get(MLFOCMFixedSCAxisymmetricFilter.KAPPA_2);
			double f2 = ev2Cur - k2cur;
			double k2p = k2cur - k2prev;
			double f2p = f2 - ((Double) previous.get(MLFOCMFixedSCAxisymmetricFilter.LOADING_FUNCTION_2));

			if (f2 <= 0.0 && k2p == 0.0 && f2p >= 0.0 && k2cur == k02) {
				// Elastic behavior
				cW2 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(1, 1));
				cDW2 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(1, 1));
			} else if (f2 == 0.0 && k2p >= 0.0 && f2p == 0.0 || f2 == 0.0 && k2p >= 0.0 && f2p > 0.0) {
				// Loading with damage
				cW2 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(1, 1));
				cDW2 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(1, 1));
			} else if (f2 <= 0.0 && k2p == 0.0 && f2p < 0.0) {
				// Unloading
				cW2 =  (Double)previous.get(MLFOCMFixedSCAxisymmetricFilter.W_2);
				cDW2 = (Double)previous.get(MLFOCMFixedSCAxisymmetricFilter.W_2);
			} else if (f2 <= 0.0 && k2p == 0.0 && f2p > 0.0 && k2cur != k02) {
				// Reloading
				cW2 =  (Double)previous.get(MLFOCMFixedSCAxisymmetricFilter.W_2);
				cDW2 = (Double)previous.get(MLFOCMFixedSCAxisymmetricFilter.W_2);;
			} else {
				System.out.println("Tilt");
				cW2 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(1, 1));
				cDW2 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(1, 1));
			}
			cv.put(MLFOCMFixedSCAxisymmetricFilter.LOADING_FUNCTION_2, f2);
		} else {
			// Computing conditions in direction 2;
			double k02 = Math.abs(((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_C));
			double k2cur = Math.abs((Double) cv.get(MLFOCMFixedSCAxisymmetricFilter.KAPPA_2));
			double k2prev = Math.abs((Double) previous.get(MLFOCMFixedSCAxisymmetricFilter.KAPPA_2));
			double f2 = ev2Cur - k2cur;
			double k2p = k2cur - k2prev;
			double f2p = f2 - ((Double) previous.get(MLFOCMFixedSCAxisymmetricFilter.LOADING_FUNCTION_2));

			if (f2 <= 0.0 && k2p == 0.0 && f2p >= 0.0 && k2cur == k02) {
				// Elastic behavior
				cW2 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(1, 1));
				cDW2 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(1, 1));
			} else if (f2 == 0.0 && k2p >= 0.0 && f2p == 0.0 || f2 == 0.0 && k2p >= 0.0 && f2p > 0.0) {
				// Loading with damage
				cW2 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(1, 1));
				cDW2 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(1, 1));
			} else if (f2 <= 0.0 && k2p == 0.0 && f2p < 0.0) {
				// Unloading
				cW2 =  (Double)previous.get(MLFOCMFixedSCAxisymmetricFilter.W_2);
				cDW2 = (Double)previous.get(MLFOCMFixedSCAxisymmetricFilter.W_2);
			} else if (f2 <= 0.0 && k2p == 0.0 && f2p > 0.0 && k2cur != k02) {
				// Reloading
				cW2 =  (Double)previous.get(MLFOCMFixedSCAxisymmetricFilter.W_2);
				cDW2 = (Double)previous.get(MLFOCMFixedSCAxisymmetricFilter.W_2);
			} else {
				System.out.println("Tilt");
				cW2 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(1, 1));
				cDW2 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(1, 1));
			}
			cv.put(MLFOCMFixedSCAxisymmetricFilter.LOADING_FUNCTION_2, f2);
		}
		
//		aux = currentStrainEigenvalues.getElement(2,2);
//		if (aux > 0.0) {
//			// Computing conditions in direction 3;
//			double k03 = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_T);
//			double k3cur = (Double) cv.get(MLFOCMFixedSCAxisymmetricFilter.KAPPA_3);
//			double k3prev = (Double) previous.get(MLFOCMFixedSCAxisymmetricFilter.KAPPA_3);
//			double f3 = ev3Cur - k3cur;
//			double k3p = k3cur - k3prev;
//			double f3p = f3 - ((Double) previous.get(MLFOCMFixedSCAxisymmetricFilter.LOADING_FUNCTION_3));
//			
//			if (f3 <= 0.0 && k3p == 0.0 && f3p >= 0.0 && k3cur == k03) {
//				// Elastic behavior
//				cW3 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(2, 2));
//				cDW3 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(2, 2));
//			} else if (f3 == 0.0 && k3p >= 0.0 && f3p == 0.0 || f3 == 0.0 && k3p >= 0.0 && f3p > 0.0) {
//				// Loading with damage
//				cW3 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(2, 2));
//				cDW3 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(2, 2));
//			} else if (f3 <= 0.0 && k3p == 0.0 && f3p < 0.0) {
//				// Unloading
//				cW3 =  (Double)previous.get(MLFOCMFixedSCAxisymmetricFilter.W_3);
//				cDW3 = (Double)previous.get(MLFOCMFixedSCAxisymmetricFilter.W_3);
//			} else if (f3 <= 0.0 && k3p == 0.0 && f3p > 0.0 && k3cur != k03) {
//				// Reloading
//				cW3 =  (Double)previous.get(MLFOCMFixedSCAxisymmetricFilter.W_3);
//				cDW3 = (Double)previous.get(MLFOCMFixedSCAxisymmetricFilter.W_3);
//			} else {
//				System.out.println("Tilt");
//				cW3 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(2, 2));
//				cDW3 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(2, 2));
//			}
//			cv.put(MLFOCMFixedSCAxisymmetricFilter.LOADING_FUNCTION_3, f3);
//		} else {
//			// Computing conditions in direction 3;
//			double k03 = Math.abs(((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_C));
//			double k3cur = Math.abs((Double) cv.get(MLFOCMFixedSCAxisymmetricFilter.KAPPA_3));
//			double k3prev = Math.abs((Double) previous.get(MLFOCMFixedSCAxisymmetricFilter.KAPPA_3));
//			double f3 = ev3Cur - k3cur;
//			double k3p = k3cur - k3prev;
//			double f3p = f3 - ((Double) previous.get(MLFOCMFixedSCAxisymmetricFilter.LOADING_FUNCTION_3));
//
//			if (f3 <= 0.0 && k3p == 0.0 && f3p >= 0.0 && k3cur == k03) {
//				// Elastic behavior
//				cW3 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(2, 2));
//				cDW3 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(2, 2));
//			} else if (f3 == 0.0 && k3p >= 0.0 && f3p == 0.0 || f3 == 0.0 && k3p >= 0.0 && f3p > 0.0) {
//				// Loading with damage
//				cW3 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(2, 2));
//				cDW3 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(2, 2));
//			} else if (f3 <= 0.0 && k3p == 0.0 && f3p < 0.0) {
//				// Unloading
//				cW3 =  (Double)previous.get(MLFOCMFixedSCAxisymmetricFilter.W_3);
//				cDW3 = (Double)previous.get(MLFOCMFixedSCAxisymmetricFilter.W_3);
//			} else if (f3 <= 0.0 && k3p == 0.0 && f3p > 0.0 && k3cur != k03) {
//				// Reloading
//				cW3 =  (Double)previous.get(MLFOCMFixedSCAxisymmetricFilter.W_3);
//				cDW3 = (Double)previous.get(MLFOCMFixedSCAxisymmetricFilter.W_3);
//			} else {
//				System.out.println("Tilt");
//				cW3 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(2, 2));
//				cDW3 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(2, 2));
//			}
//			cv.put(MLFOCMFixedSCAxisymmetricFilter.LOADING_FUNCTION_3, f3);
//		}
		
		cv.put(MLFOCMFixedSCAxisymmetricFilter.W_1, cW1);
		cv.put(MLFOCMFixedSCAxisymmetricFilter.DW_1, cDW1);
		cv.put(MLFOCMFixedSCAxisymmetricFilter.W_2, cW2);
		cv.put(MLFOCMFixedSCAxisymmetricFilter.DW_2, cDW2);
		cv.put(MLFOCMFixedSCAxisymmetricFilter.W_3, cW3);
		cv.put(MLFOCMFixedSCAxisymmetricFilter.DW_3, cDW3);
	}
	
	/** {@inheritDoc} */
	public int getNumberOfPreviousVariables() {
		return 15;
	}

	/** {@inheritDoc} */
	public int getNumberOfVariables() {
		return 15;
	}

	/** {@inheritDoc} */
	@Override
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
		cv.put(MLFOCMFixedSCAxisymmetricFilter.W_1, 0.0);
		cv.put(MLFOCMFixedSCAxisymmetricFilter.DW_1, 0.0);
		cv.put(MLFOCMFixedSCAxisymmetricFilter.W_2, 0.0);
		cv.put(MLFOCMFixedSCAxisymmetricFilter.DW_2, 0.0);
		cv.put(MLFOCMFixedSCAxisymmetricFilter.W_3, 0.0);
		cv.put(MLFOCMFixedSCAxisymmetricFilter.DW_3, 0.0);

		cv.put(MLFOCMFixedSCAxisymmetricFilter.STRAIN_EIGENVALUES, new Tensor(2));
		cv.put(MLFOCMFixedSCAxisymmetricFilter.TRANSFORMATION_MATRIX, new IMatrix(3, 3));
		
		cv.put(MLFOCMFixedSCAxisymmetricFilter.IS_DAMAGE, false);
		
		cv.put(MLFOCMFixedSCAxisymmetricFilter.KAPPA_1, 0.0);
		cv.put(MLFOCMFixedSCAxisymmetricFilter.KAPPA_2, 0.0);
		cv.put(MLFOCMFixedSCAxisymmetricFilter.KAPPA_3, 0.0);
		cv.put(MLFOCMFixedSCAxisymmetricFilter.LOADING_FUNCTION_1, 0.0);
		cv.put(MLFOCMFixedSCAxisymmetricFilter.LOADING_FUNCTION_2, 0.0);
		cv.put(MLFOCMFixedSCAxisymmetricFilter.LOADING_FUNCTION_3, 0.0);
		
		previous.put(MLFOCMFixedSCAxisymmetricFilter.W_1, 0.0);
		previous.put(MLFOCMFixedSCAxisymmetricFilter.DW_1, 0.0);
		previous.put(MLFOCMFixedSCAxisymmetricFilter.W_2, 0.0);
		previous.put(MLFOCMFixedSCAxisymmetricFilter.DW_2, 0.0);
		previous.put(MLFOCMFixedSCAxisymmetricFilter.W_3, 0.0);
		previous.put(MLFOCMFixedSCAxisymmetricFilter.DW_3, 0.0);

		previous.put(MLFOCMFixedSCAxisymmetricFilter.STRAIN_EIGENVALUES, new Tensor(2));
		previous.put(MLFOCMFixedSCAxisymmetricFilter.TRANSFORMATION_MATRIX, new IMatrix(3, 3));
		
		previous.put(MLFOCMFixedSCAxisymmetricFilter.IS_DAMAGE, false);
		
		previous.put(MLFOCMFixedSCAxisymmetricFilter.KAPPA_1, 0.0);
		previous.put(MLFOCMFixedSCAxisymmetricFilter.KAPPA_2, 0.0);
		previous.put(MLFOCMFixedSCAxisymmetricFilter.KAPPA_3, 0.0);
		previous.put(MLFOCMFixedSCAxisymmetricFilter.LOADING_FUNCTION_1, 0.0);
		previous.put(MLFOCMFixedSCAxisymmetricFilter.LOADING_FUNCTION_2, 0.0);
		previous.put(MLFOCMFixedSCAxisymmetricFilter.LOADING_FUNCTION_3, 0.0);
	}

	/** {@inheritDoc} */
	@Override
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(MLFOCMFixedSCAxisymmetricFilter.W_1, cv.get(MLFOCMFixedSCAxisymmetricFilter.W_1));
		previous.put(MLFOCMFixedSCAxisymmetricFilter.DW_1, cv.get(MLFOCMFixedSCAxisymmetricFilter.DW_1));
		previous.put(MLFOCMFixedSCAxisymmetricFilter.W_2, cv.get(MLFOCMFixedSCAxisymmetricFilter.W_2));
		previous.put(MLFOCMFixedSCAxisymmetricFilter.DW_2, cv.get(MLFOCMFixedSCAxisymmetricFilter.DW_2));
		previous.put(MLFOCMFixedSCAxisymmetricFilter.W_3, cv.get(MLFOCMFixedSCAxisymmetricFilter.W_3));
		previous.put(MLFOCMFixedSCAxisymmetricFilter.DW_3, cv.get(MLFOCMFixedSCAxisymmetricFilter.DW_3));
		previous.put(MLFOCMFixedSCAxisymmetricFilter.STRAIN_EIGENVALUES, cv.get(MLFOCMFixedSCAxisymmetricFilter.STRAIN_EIGENVALUES));
		previous.put(MLFOCMFixedSCAxisymmetricFilter.TRANSFORMATION_MATRIX, cv.get(MLFOCMFixedSCAxisymmetricFilter.TRANSFORMATION_MATRIX));
		previous.put(MLFOCMFixedSCAxisymmetricFilter.IS_DAMAGE, cv.get(MLFOCMFixedSCAxisymmetricFilter.IS_DAMAGE));
		previous.put(MLFOCMFixedSCAxisymmetricFilter.KAPPA_1, cv.get(MLFOCMFixedSCAxisymmetricFilter.KAPPA_1));
		previous.put(MLFOCMFixedSCAxisymmetricFilter.KAPPA_2, cv.get(MLFOCMFixedSCAxisymmetricFilter.KAPPA_2));
		previous.put(MLFOCMFixedSCAxisymmetricFilter.KAPPA_3, cv.get(MLFOCMFixedSCAxisymmetricFilter.KAPPA_3));
		previous.put(MLFOCMFixedSCAxisymmetricFilter.LOADING_FUNCTION_1, cv.get(MLFOCMFixedSCAxisymmetricFilter.LOADING_FUNCTION_1));
		previous.put(MLFOCMFixedSCAxisymmetricFilter.LOADING_FUNCTION_2, cv.get(MLFOCMFixedSCAxisymmetricFilter.LOADING_FUNCTION_2));
		previous.put(MLFOCMFixedSCAxisymmetricFilter.LOADING_FUNCTION_3, cv.get(MLFOCMFixedSCAxisymmetricFilter.LOADING_FUNCTION_3));
	}

}
