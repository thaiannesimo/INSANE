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
package br.ufmg.dees.insane.materialMedia.constitutiveModel;

import java.io.Serializable;
import java.util.HashMap;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.Axisymmetric;
import br.ufmg.dees.insane.analysisModel.PlaneStrain;
import br.ufmg.dees.insane.analysisModel.PlaneStress;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ConstitutiveModelFilter;
import br.ufmg.dees.insane.materialMedia.material.FractureMechanicsBasedMaterials;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.eigenvalueSolver.JacobiMethod;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * This class represents a smeared constitutive model. 
 * @author Samuel Silva Penna  
 * @since 12/06/2008
 */
public class SmearedCrackingConstitutiveModel extends ConstitutiveModel implements Serializable {

	private static final long serialVersionUID = 1L;

	/** The transformation matrix.*/
	public static final String TRANSFORMATION_MATRIX = "TRANSFORMATION_MATRIX";

	/** The strain eigenvalues matrix.*/
	public static final String STRAIN_EIGENVALUES = "STRAIN_EIGENVALUES";

	/** The strain eigenvalues matrix.*/
	public static final String STRESS_EIGENVALUES = "STRESS_EIGENVALUES";
	
	/** The max strain in direction 1.*/
	public static final String KAPPA_1 = "KAPPA_1";
	
	/** The max strain in direction 2.*/
	public static final String KAPPA_2 = "KAPPA_2";
	
	/** The sign of the current strain in direction 1.*/
	public static final String SIGN_1 = "SIGN_1";
	
	/** The sign of the current strain in direction 2.*/
	public static final String SIGN_2 = "SIGN_2";
	
	/** The loading function 1.*/
	public static final String LOADING_FUNCTION_1 = "LOADING_FUNCTION_1";
	
	/** The loading function 2.*/
	public static final String LOADING_FUNCTION_2 = "LOADING_FUNCTION_2";

	/** The strains matrix.*/
	public static final String STRAINS = "STRAINS";

	/** The stresses matrix.*/
	public static final String STRESSES = "STRESSES";

	/** The secant material properties.*/
	public static final String MAT_CS = "MAT_CS";

	/** The tangent material properties.*/
	public static final String MAT_CT = "MAT_CT";

	public static final double ZERO = 0.000000001;

	public static final String IS_CRACKED = "IS_CRACKED";
	
	private boolean isFirst1 = true;
	private boolean isFirst2 = true;
	
	private ConstitutiveModelFilter filter; 

	/**Constructs this Constitutive Model.*/
	public SmearedCrackingConstitutiveModel() {

	}

	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return "SmearedCrackingConstitutiveModel";
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountC(AnalysisModel am, Material mat, HashMap<Object, Object> mp) throws Exception {
		this.check(am, mat);
		return (am.getDualInternalVariablesOperator(mat.getPs()));
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		throw new UnsupportedOperationException("Constituive model not valid!");
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		throw new UnsupportedOperationException("Constituive model not valid!");
	}

	/** {@inheritDoc} */
	@Override
	public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		throw new UnsupportedOperationException("Constituive model not valid!");
	}
	
	/**
	 * The method computes the unload law.
	 * @param eigenvalues strain eigenvalues.
	 * @param am analysis model.
	 * @param mat material.
	 * @param cv constitutive variables.
	 * @param previous constitutive variables. 
	 */
	protected void unLoadLaw(IVector eigenvalues, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		// Getting the KAPPA values;
		double et = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_T);
		double ec = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_C);
		
		if (isFirst1) {
			if (eigenvalues.getElement(0) >= 0.0) {
				cv.put(SmearedCrackingConstitutiveModel.KAPPA_1, et);
				previous.put(SmearedCrackingConstitutiveModel.KAPPA_1, et);
				cv.put(SmearedCrackingConstitutiveModel.SIGN_1, 1.0);
				previous.put(SmearedCrackingConstitutiveModel.SIGN_1, 1.0);
			} else {
				cv.put(SmearedCrackingConstitutiveModel.KAPPA_1, ec);
				previous.put(SmearedCrackingConstitutiveModel.KAPPA_1, ec);
				cv.put(SmearedCrackingConstitutiveModel.SIGN_1, -1.0);
				previous.put(SmearedCrackingConstitutiveModel.SIGN_1, -1.0);
			}
			isFirst1 = false;
		}
		if (isFirst2) {
			if (eigenvalues.getElement(1) >= 0.0) {
				cv.put(SmearedCrackingConstitutiveModel.KAPPA_2, et);
				previous.put(SmearedCrackingConstitutiveModel.KAPPA_2, et);
				cv.put(SmearedCrackingConstitutiveModel.SIGN_2, 1.0);
				previous.put(SmearedCrackingConstitutiveModel.SIGN_2, 1.0);
			} else {
				cv.put(SmearedCrackingConstitutiveModel.KAPPA_2, ec);
				previous.put(SmearedCrackingConstitutiveModel.KAPPA_2, ec);
				cv.put(SmearedCrackingConstitutiveModel.SIGN_2, -1.0);
				previous.put(SmearedCrackingConstitutiveModel.SIGN_2, -1.0);
			}
			isFirst2 = false;
		}
		
		
		
		//******************************************************************************************************
		// Computing the history variable in direction 1.
		double preMaxStrain = (Double) previous.get(SmearedCrackingConstitutiveModel.KAPPA_1);
		double curEQVS = eigenvalues.getElement(0);
		if (curEQVS >= 0.0) {
			if (preMaxStrain <= curEQVS) {
				cv.put(SmearedCrackingConstitutiveModel.KAPPA_1, curEQVS);
			} else {
				cv.put(SmearedCrackingConstitutiveModel.KAPPA_1, preMaxStrain);

			}

		} else {
			if (Math.abs(preMaxStrain) <= Math.abs(curEQVS)) {
				cv.put(SmearedCrackingConstitutiveModel.KAPPA_1, curEQVS);
			} else {
				cv.put(SmearedCrackingConstitutiveModel.KAPPA_1, preMaxStrain);

			}
		}
		
		// Computing the history variable in direction 2.
		preMaxStrain = (Double) previous.get(SmearedCrackingConstitutiveModel.KAPPA_2);
		curEQVS = eigenvalues.getElement(1);
		if (curEQVS >= 0.0) {
			if (preMaxStrain <= curEQVS) {
				cv.put(SmearedCrackingConstitutiveModel.KAPPA_2, curEQVS);
			} else {
				cv.put(SmearedCrackingConstitutiveModel.KAPPA_2, preMaxStrain);

			}

		} else {
			if (Math.abs(preMaxStrain) <= Math.abs(curEQVS)) {
				cv.put(SmearedCrackingConstitutiveModel.KAPPA_2, curEQVS);
			} else {
				cv.put(SmearedCrackingConstitutiveModel.KAPPA_2, preMaxStrain);

			}
		}
		//******************************************************************************************************
		
		
		//******************************************************************************************************
		// verificando se houve inversão de sinal durante o carregamaneto, descarregamento e recarregamento
		// DIREÇÃO 1
//		if (eigenvalues.getElement(0) > 0.0) {
//			cv.put(SmearedCrackingConstitutiveModel.SIGN_1, 1.0);
//		} else {
//			cv.put(SmearedCrackingConstitutiveModel.SIGN_1, -1.0);
//		}
//		double curSign1 = (Double) cv.get(SmearedCrackingConstitutiveModel.SIGN_1);
//		double prevSign1 = (Double) previous.get(SmearedCrackingConstitutiveModel.SIGN_1);
//		if (prevSign1 > 0.0 && curSign1 < 0.0) {
//			cv.put(SmearedCrackingConstitutiveModel.KAPPA_1, ec);
//			previous.put(SmearedCrackingConstitutiveModel.KAPPA_1, 0.0);
//			previous.put(SmearedCrackingConstitutiveModel.LOADING_FUNCTION_1, 0.0);
//		} else if (prevSign1 < 0.0 && curSign1 > 0.0) {
//			cv.put(SmearedCrackingConstitutiveModel.KAPPA_1, et);
//			previous.put(SmearedCrackingConstitutiveModel.KAPPA_1, 0.0);
//			previous.put(SmearedCrackingConstitutiveModel.LOADING_FUNCTION_1, 0.0);
//		}
//
//		// DIREÇÃO 2
//		if (eigenvalues.getElement(1) > 0.0) {
//			cv.put(SmearedCrackingConstitutiveModel.SIGN_2, 1.0);
//		} else {
//			cv.put(SmearedCrackingConstitutiveModel.SIGN_2, -1.0);
//		}
//		double curSign2 = (Double) cv.get(SmearedCrackingConstitutiveModel.SIGN_2);
//		double prevSign2 = (Double) previous.get(SmearedCrackingConstitutiveModel.SIGN_2);
//		if (prevSign2 > 0.0 && curSign2 < 0.0) {
//			cv.put(SmearedCrackingConstitutiveModel.KAPPA_2, ec);
//			previous.put(SmearedCrackingConstitutiveModel.KAPPA_2, 0.0);
//			previous.put(SmearedCrackingConstitutiveModel.LOADING_FUNCTION_2, 0.0);
//		} else if (prevSign2 < 0.0 && curSign2 > 0.0) {
//			cv.put(SmearedCrackingConstitutiveModel.KAPPA_2, et);
//			previous.put(SmearedCrackingConstitutiveModel.KAPPA_2, 0.0);
//			previous.put(SmearedCrackingConstitutiveModel.LOADING_FUNCTION_2, 0.0);
//		}
		//******************************************************************************************************

		//The previous material's properties;
		IMatrix previousMatPs = (IMatrix) previous.get(SmearedCrackingConstitutiveModel.MAT_CS);

		IVector ev = new IVector(eigenvalues);
		ev.setSize(3);
		ev.setElement(2, 0.0);

		//matrix containing the secant material's properties
		IMatrix matPs = mat.getPs(this.diagonalize(ev));
		cv.put(SmearedCrackingConstitutiveModel.MAT_CS, matPs);

		//matrix containing the tangent material's properties
		IMatrix matPt = mat.getPt(this.diagonalize(ev));
		cv.put(SmearedCrackingConstitutiveModel.MAT_CT, matPt);

		double aux1Secant = matPs.getElement(0, 0);
		//double aux2Secant = matPs.getElement(1, 1);
		double aux2Secant = mat.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();

		double aux1Tan = matPt.getElement(0, 0);
		//double aux2Tan = matPt.getElement(1, 1);
		double aux2Tan = mat.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
		
		double ev1Cur = Math.abs(eigenvalues.getElement(0));
		double ev2Cur = Math.abs(eigenvalues.getElement(1));
		
		double aux = eigenvalues.getElement(0);
		if (aux > 0.0) {
			// Computing conditions in direction 1;
			double k01 = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_T);
			double k1cur = (Double) cv.get(SmearedCrackingConstitutiveModel.KAPPA_1);
			double k1prev = (Double) previous.get(SmearedCrackingConstitutiveModel.KAPPA_1);
			double f1 = ev1Cur - k1cur;
			double k1p = k1cur - k1prev;
			double f1p = f1 - ((Double) previous.get(SmearedCrackingConstitutiveModel.LOADING_FUNCTION_1));
			
			if (f1 <= 0.0 && k1p == 0.0 && f1p >= 0.0 && k1cur == k01) {
				// Elastic behavior
				//aux1Secant = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E0);
				//aux1Tan = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E0);
				aux1Secant = matPs.getElement(0, 0);
				aux1Tan = matPt.getElement(0, 0);
			} else if (f1 == 0.0 && k1p >= 0.0 && f1p == 0.0 || f1 == 0.0 && k1p >= 0.0 && f1p > 0.0) {
				// Loading with damage
				aux1Secant = matPs.getElement(0, 0);
				aux1Tan = matPt.getElement(0, 0);
			} else if (f1 <= 0.0 && k1p == 0.0 && f1p < 0.0) {
				// Unloading
				aux1Secant = previousMatPs.getElement(0, 0);
				aux1Tan = previousMatPs.getElement(0, 0);
			} else if (f1 <= 0.0 && k1p == 0.0 && f1p > 0.0 && k1cur != k01) {
				// Reloading
				aux1Secant = previousMatPs.getElement(0, 0);
				aux1Tan = previousMatPs.getElement(0, 0);
			} else {
				System.out.println("Tilt");
				aux1Secant = matPs.getElement(0, 0);
				aux1Tan = matPt.getElement(0, 0);
			}
			cv.put(SmearedCrackingConstitutiveModel.LOADING_FUNCTION_1, f1);
		} else {
			// Computing conditions in direction 2;
			double k01 = Math.abs(((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_C));
			double k1cur = Math.abs((Double) cv.get(SmearedCrackingConstitutiveModel.KAPPA_1));
			double k1prev = Math.abs((Double) previous.get(SmearedCrackingConstitutiveModel.KAPPA_1));
			double f1 = ev1Cur - k1cur;
			double k1p = k1cur - k1prev;
			double f1p = f1 - ((Double) previous.get(SmearedCrackingConstitutiveModel.LOADING_FUNCTION_1));

			if (f1 <= 0.0 && k1p == 0.0 && f1p >= 0.0 && k1cur == k01) {
				// Elastic behavior
				//aux1Secant = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E0);
				//aux1Tan = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E0);
				aux1Secant = matPs.getElement(0, 0);
				aux1Tan = matPt.getElement(0, 0);
			} else if (f1 == 0.0 && k1p >= 0.0 && f1p == 0.0 || f1 == 0.0 && k1p >= 0.0 && f1p > 0.0) {
				// Loading with damage
				aux1Secant = matPs.getElement(0, 0);
				aux1Tan = matPt.getElement(0, 0);
			} else if (f1 <= 0.0 && k1p == 0.0 && f1p < 0.0) {
				// Unloading
				aux1Secant = previousMatPs.getElement(0, 0);
				aux1Tan = previousMatPs.getElement(0, 0);
			} else if (f1 <= 0.0 && k1p == 0.0 && f1p > 0.0 && k1cur != k01) {
				// Reloading
				aux1Secant = previousMatPs.getElement(0, 0);
				aux1Tan = previousMatPs.getElement(0, 0);
			} else {
				System.out.println("Tilt");
				aux1Secant = matPs.getElement(0, 0);
				aux1Tan = matPt.getElement(0, 0);
			}
			cv.put(SmearedCrackingConstitutiveModel.LOADING_FUNCTION_1, f1);
		}

		aux = eigenvalues.getElement(1);
		if (aux > 0.0) {
			// Computing conditions in direction 1;
			double k02 = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_T);
			double k2cur = (Double) cv.get(SmearedCrackingConstitutiveModel.KAPPA_2);
			double k2prev = (Double) previous.get(SmearedCrackingConstitutiveModel.KAPPA_2);
			double f2 = ev2Cur - k2cur;
			double k2p = k2cur - k2prev;
			double f2p = f2 - ((Double) previous.get(SmearedCrackingConstitutiveModel.LOADING_FUNCTION_2));

			if (f2 <= 0.0 && k2p == 0.0 && f2p >= 0.0 && k2cur == k02) {
				// Elastic behavior
				//aux2Secant = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E0);
				//aux2Tan = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E0);
				aux2Secant = matPs.getElement(1, 1);
				aux2Tan = matPt.getElement(1, 1);
			} else if (f2 == 0.0 && k2p >= 0.0 && f2p == 0.0 || f2 == 0.0 && k2p >= 0.0 && f2p > 0.0) {
				// Loading with damage
				aux2Secant = matPs.getElement(1, 1);
				aux2Tan = matPt.getElement(1, 1);
			} else if (f2 <= 0.0 && k2p == 0.0 && f2p < 0.0) {
				// Unloading
				aux2Secant = previousMatPs.getElement(1, 1);
				aux2Tan = previousMatPs.getElement(1, 1);
			} else if (f2 <= 0.0 && k2p == 0.0 && f2p > 0.0 && k2cur != k02) {
				// Reloading
				aux2Secant = previousMatPs.getElement(1, 1);
				aux2Tan = previousMatPs.getElement(1, 1);
			} else {
				System.out.println("Tilt");
				aux2Secant = matPs.getElement(1, 1);
				aux2Tan = matPt.getElement(1, 1);
			}
			cv.put(SmearedCrackingConstitutiveModel.LOADING_FUNCTION_2, f2);
		} else {
			// Computing conditions in direction 2;
			double k02 = Math.abs(((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_C));
			double k2cur = Math.abs((Double) cv.get(SmearedCrackingConstitutiveModel.KAPPA_2));
			double k2prev = Math.abs((Double) previous.get(SmearedCrackingConstitutiveModel.KAPPA_2));
			double f2 = ev2Cur - k2cur;
			double k2p = k2cur - k2prev;
			double f2p = f2 - ((Double) previous.get(SmearedCrackingConstitutiveModel.LOADING_FUNCTION_2));

			if (f2 <= 0.0 && k2p == 0.0 && f2p >= 0.0 && k2cur == k02) {
				// Elastic behavior
				//aux2Secant = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E0);
				//aux2Tan = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E0);
				aux2Secant = matPs.getElement(1, 1);
				aux2Tan = matPt.getElement(1, 1);
			} else if (f2 == 0.0 && k2p >= 0.0 && f2p == 0.0 || f2 == 0.0 && k2p >= 0.0 && f2p > 0.0) {
				// Loading with damage
				aux2Secant = matPs.getElement(1, 1);
				aux2Tan = matPt.getElement(1, 1);
			} else if (f2 <= 0.0 && k2p == 0.0 && f2p < 0.0) {
				// Unloading
				aux2Secant = previousMatPs.getElement(1, 1);
				aux2Tan = previousMatPs.getElement(1, 1);
			} else if (f2 <= 0.0 && k2p == 0.0 && f2p > 0.0 && k2cur != k02) {
				// Reloading
				aux2Secant = previousMatPs.getElement(1, 1);
				aux2Tan = previousMatPs.getElement(1, 1);
			} else {
				System.out.println("Tilt");
				aux2Secant = matPs.getElement(1, 1);
				aux2Tan = matPt.getElement(1, 1);
			}
			cv.put(SmearedCrackingConstitutiveModel.LOADING_FUNCTION_2, f2);
		}

		double e0 = mat.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
		double bth = mat.getMaterialValues(FractureMechanicsBasedMaterials.BTH).doubleValue();
		double v = mat.getMaterialValues(FractureMechanicsBasedMaterials.POISSON).doubleValue();
		double g0 = e0 / (2.0 * (1.0 + v));

		double e1s = aux1Secant;
		double e2s = aux2Secant;
		double g12s = (e0 * e1s * e2s) / (e0 * e1s + e0 * e2s + 2.0 * v * e1s * e2s);

		if (g12s < bth * g0) {
			g12s = bth * g0;
		}

		matPs.setElement(0, 0, aux1Secant);
		matPs.setElement(1, 1, aux2Secant);
		matPs.setElement(3, 3, g12s);
		cv.put(SmearedCrackingConstitutiveModel.MAT_CS, matPs);

		matPt.setElement(0, 0, aux1Tan);
		matPt.setElement(1, 1, aux2Tan);
		matPt.setElement(3, 3, 0.0);
		cv.put(SmearedCrackingConstitutiveModel.MAT_CT, matPt);
		
	}
	
	/**
	 * The method computes the unload law.
	 * @param eigenvalues strain eigenvalues.
	 * @param am analysis model.
	 * @param mat material.
	 * @param cv constitutive variables.
	 * @param previous constitutive variables. 
	 */
	protected void unLoadLaw1(IVector eigenvalues, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		IVector previouStrainEigenvalues = (IVector) previous.get(SmearedCrackingConstitutiveModel.STRAIN_EIGENVALUES);
		IMatrix previousMatPs = (IMatrix) previous.get(SmearedCrackingConstitutiveModel.MAT_CS);

		IVector ev = new IVector(eigenvalues);
		ev.setSize(3);
		ev.setElement(2, 0.0);

		//matrix containing the secant material's properties
		IMatrix matPs = mat.getPs(this.diagonalize(ev));
		cv.put(SmearedCrackingConstitutiveModel.MAT_CS, matPs);

		//matrix containing the tangent material's properties
		IMatrix matPt = mat.getPt(this.diagonalize(ev));
		cv.put(SmearedCrackingConstitutiveModel.MAT_CT, matPt);

		double aux1Secant = matPs.getElement(0, 0);
		double aux2Secant = matPs.getElement(1, 1);

		double aux1Tan = matPt.getElement(0, 0);
		double aux2Tan = matPt.getElement(1, 1);

		//Test the first eigenvalue.
		if (Math.abs(eigenvalues.getElement(0)) - Math.abs(previouStrainEigenvalues.getElement(0)) < SmearedCrackingConstitutiveModel.ZERO) {
			aux1Secant = previousMatPs.getElement(0, 0);
			aux1Tan = previousMatPs.getElement(0, 0);
		} else {
			double dam = matPs.getElement(0, 0) / mat.getMaterialValues(FractureMechanicsBasedMaterials.E0);
			double eCur = matPs.getElement(0, 0);
			double ePre = previousMatPs.getElement(0, 0);
			if (Math.abs(eCur - ePre) <= SmearedCrackingConstitutiveModel.ZERO) {
				eCur = ePre;
			}
			if ((eCur - ePre) > SmearedCrackingConstitutiveModel.ZERO && dam > SmearedCrackingConstitutiveModel.ZERO) {
				aux1Secant = ePre;
				aux1Tan = ePre;
			}
		}

		//Test the second eigenvalue.
		if (Math.abs(eigenvalues.getElement(1)) - Math.abs(previouStrainEigenvalues.getElement(1)) < SmearedCrackingConstitutiveModel.ZERO) {
			aux2Secant = previousMatPs.getElement(1, 1);
			aux2Tan = previousMatPs.getElement(1, 1);
		} else {
			double dam = matPs.getElement(1, 1) / mat.getMaterialValues(FractureMechanicsBasedMaterials.E0);
			double eCur = matPs.getElement(1, 1);
			double ePre = previousMatPs.getElement(1, 1);
			if (Math.abs(eCur - ePre) <= SmearedCrackingConstitutiveModel.ZERO) {
				eCur = ePre;
			}
			if ((eCur - ePre) > SmearedCrackingConstitutiveModel.ZERO && dam > SmearedCrackingConstitutiveModel.ZERO) {
				aux2Secant = ePre;
				aux2Tan = ePre;
			}
		}

		double e0 = mat.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
		double bth = mat.getMaterialValues(FractureMechanicsBasedMaterials.BTH).doubleValue();
		double v = mat.getMaterialValues(FractureMechanicsBasedMaterials.POISSON).doubleValue();
		double g0 = e0 / (2.0 * (1.0 + v));

		double e1s = aux1Secant;
		double e2s = aux2Secant;
		double g12s = (e0 * e1s * e2s) / (e0 * e1s + e0 * e2s + 2.0 * v * e1s * e2s);

		if (g12s < bth * g0) {
			g12s = bth * g0;
		}

		matPs.setElement(0, 0, aux1Secant);
		matPs.setElement(1, 1, aux2Secant);
		matPs.setElement(3, 3, g12s);
		cv.put(SmearedCrackingConstitutiveModel.MAT_CS, matPs);

		matPt.setElement(0, 0, aux1Tan);
		matPt.setElement(1, 1, aux2Tan);
		matPt.setElement(3, 3, 0.0);
		cv.put(SmearedCrackingConstitutiveModel.MAT_CT, matPt);

	}

	/**
	 * @param eigenvalues a vector containing the eigenvalues.
	 * @return the eigenvalues in a diagonal matrix.
	 */
	protected IMatrix diagonalize(IVector eigenvalues) {
		IMatrix diag = new IMatrix(eigenvalues.getSize(), eigenvalues.getSize());
		diag.setZero();
		for (int i = 0; i < diag.getNumRow(); i++) {
			for (int j = 0; j < diag.getNumCol(); j++) {
				if (i == j) {
					diag.setElement(i, j, eigenvalues.getElement(i));
				}
			}
		}
		return diag;
	}

	/** 
	 * Checks the AnalysisModel and Material of the constitutiveModel owner, and throws the exception, if necessary.
	 * @param am The AnalysisModel to check.
	 * @param mat The Material to check.
	 * @throws Exception An Exception can be thrown
	 */
	public void check(AnalysisModel am, Material mat) throws Exception {
		try {
			this.check(am);
			this.check(mat);
		} catch (AnalysisModelNotValid e) {
			e.printStackTrace();
			// System.exit(0);
			throw new Exception("Error AnalysisModelNotValid: " + e.getLocalizedMessage());
		} catch (MaterialNotValid e) {
			e.printStackTrace();
			// System.exit(0);
			throw new Exception("Error AnalysisModelNotValid: " + e.getLocalizedMessage());
		}
	}

	/** {@inheritDoc} */
	@Override
	public void check(AnalysisModel am) throws AnalysisModelNotValid {
		if (!(this.isCombinable(am))) {
			throw new AnalysisModelNotValid(this.getLabel() + " and " + am.getLabel());
		}
	}

	/** {@inheritDoc} */
	@Override
	public void check(Material mat) throws MaterialNotValid {
		if (!(mat instanceof FractureMechanicsBasedMaterials)) {
			throw new MaterialNotValid(this.getLabel() + " and " + mat.getClass());
		}
	}

	/** {@inheritDoc} */
	@Override
	public boolean isCombinable(AnalysisModel am) {
		if (am instanceof PlaneStrain || am instanceof PlaneStress || am instanceof Axisymmetric) {
			return true;
		}
		return false;
	}

	/** {@inheritDoc} */
	@Override
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
		throw new UnsupportedOperationException("Constituive model not valid!");
	}

	/** {@inheritDoc} */
	@Override
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		throw new UnsupportedOperationException("Constituive model not valid!");
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfPreviousVariables() {
		// TODO Auto-generated method stub
		return 0;
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfVariables() {
		// TODO Auto-generated method stub
		return 0;
	}
	
	/**
	 * Return the principal values and the eigenvectors put in a matrix passed as parameters.
	 * @param eigenvectors a matrix to be filled with the directions.
	 * @param values the values to compute the principal values.
	 * @return The principal values.
	 */
	public IVector getPrincipalValues(IMatrix values, IMatrix eigenvectors) {
		eigenvectors.setZero();
		
		JacobiMethod j = new JacobiMethod(values);
		j.setNumMaxIterations(20);
		j.solve();
		IVector eigenvalues = new IVector(j.getEigenvalues());
		eigenvectors.setMatrix(j.getEigenvectors().getMatrix());
		
		
//		EigenvalueSolver solver = new InverseIteration();
//		IMatrix identity = new IMatrix(values.getNumRow(), values.getNumCol());
//		solver.setModalProblem(values, identity);
//		solver.setNumOfModes(2);
//		solver.setPrecision(0.0000000001);
//		solver.modalSolver();
//		
//		IVector eigenvalues = solver.getEigenValues();
//		eigenvectors.setMatrix(solver.getEigenVectors().getMatrix());
		
		sortValues(eigenvalues, eigenvectors);
		return eigenvalues;
	}

//	/**
//	 * Return the principal values and the eigenvectors ordering.
//	 * @param eigenvectors a matrix to be filled with the directions.
//	 * @param eigenvalues the eigenvalues to be sorted.
//	 */
//	public void sortValues(IVector eigenvalues, IMatrix eigenvectors) {
//		double temp1 = eigenvalues.getElement(0);
//		double temp2 = eigenvalues.getElement(1);
//		double temp3 = eigenvalues.getElement(2);
//		
//		IVector auxV = new IVector(eigenvalues.getSize());
//		IMatrix auxM = new IMatrix(eigenvectors.getNumRow(), eigenvectors.getNumCol());
//		
//		if (temp1 > temp2 && temp1 > temp3) { 
//			if (temp2 > temp3) {
//				auxV.setElement(0, temp1);
//				auxV.setElement(1, temp2);
//				auxV.setElement(2, temp3);
//				
//				double[] ev1 = new double[3];
//				eigenvectors.getRow(0, ev1);
//				auxM.setRow(0, ev1);
//
//				double[] ev2 = new double[3];
//				eigenvectors.getRow(1, ev2);
//				auxM.setRow(1, ev2);
//
//				double[] ev3 = new double[3];
//				eigenvectors.getRow(2, ev3);
//				auxM.setRow(2, ev3);
//				
//			} else {
//				auxV.setElement(0, temp1);
//				auxV.setElement(1, temp3);
//				auxV.setElement(2, temp2);
//				
//				double[] ev1 = new double[3];
//				eigenvectors.getRow(0, ev1);
//				auxM.setRow(0, ev1);
//
//				double[] ev2 = new double[3];
//				eigenvectors.getRow(2, ev2);
//				auxM.setRow(1, ev2);
//
//				double[] ev3 = new double[3];
//				eigenvectors.getRow(1, ev3);
//				auxM.setRow(2, ev3);
//			}
//		} else if (temp2 > temp1 && temp2 > temp3) {
//			if (temp1 > temp3) {
//				auxV.setElement(0, temp2);
//				auxV.setElement(1, temp1);
//				auxV.setElement(2, temp3);
//				
//				double[] ev1 = new double[3];
//				eigenvectors.getRow(1, ev1);
//				auxM.setRow(0, ev1);
//
//				double[] ev2 = new double[3];
//				eigenvectors.getRow(0, ev2);
//				auxM.setRow(1, ev2);
//
//				double[] ev3 = new double[3];
//				eigenvectors.getRow(2, ev3);
//				auxM.setRow(2, ev3);
//				
//			} else {
//				auxV.setElement(0, temp2);
//				auxV.setElement(1, temp3);
//				auxV.setElement(2, temp1);
//				
//				double[] ev1 = new double[3];
//				eigenvectors.getRow(1, ev1);
//				auxM.setRow(0, ev1);
//
//				double[] ev2 = new double[3];
//				eigenvectors.getRow(2, ev2);
//				auxM.setRow(1, ev2);
//
//				double[] ev3 = new double[3];
//				eigenvectors.getRow(0, ev3);
//				auxM.setRow(2, ev3);
//			}
//		} else if (temp3 > temp1 && temp3 > temp2) {
//			if (temp1 > temp2) {
//				auxV.setElement(0, temp3);
//				auxV.setElement(1, temp1);
//				auxV.setElement(2, temp2);
//				
//				double[] ev1 = new double[3];
//				eigenvectors.getRow(2, ev1);
//				auxM.setRow(0, ev1);
//
//				double[] ev2 = new double[3];
//				eigenvectors.getRow(0, ev2);
//				auxM.setRow(1, ev2);
//
//				double[] ev3 = new double[3];
//				eigenvectors.getRow(1, ev3);
//				auxM.setRow(2, ev3);
//				
//			} else {
//				auxV.setElement(0, temp3);
//				auxV.setElement(1, temp2);
//				auxV.setElement(2, temp1);
//				
//				double[] ev1 = new double[3];
//				eigenvectors.getRow(2, ev1);
//				auxM.setRow(0, ev1);
//
//				double[] ev2 = new double[3];
//				eigenvectors.getRow(1, ev2);
//				auxM.setRow(1, ev2);
//
//				double[] ev3 = new double[3];
//				eigenvectors.getRow(0, ev3);
//				auxM.setRow(2, ev3);
//			}
//		}
//		eigenvalues.set(auxV);
//		eigenvectors.setMatrix(auxM.getMatrix());
//	}
	
	/**
	 * Return the principal values and the eigenvectors ordering.
	 * @param eigenvectors a matrix to be filled with the directions.
	 * @param eigenvalues the eigenvalues to be sorted.
	 */
	public void sortValues(IVector eigenvalues, IMatrix eigenvectors) {
		double temp1 = eigenvalues.getElement(0);
		double temp2 = eigenvalues.getElement(1);

		IVector auxV = new IVector(eigenvalues.getSize());
		IMatrix auxM = new IMatrix(eigenvectors.getNumRow(), eigenvectors.getNumCol());

		if (temp1 > temp2) {
			auxV.setElement(0, temp1);
			auxV.setElement(1, temp2);

			double[] ev1 = new double[2];
			eigenvectors.getRow(0, ev1);
			auxM.setRow(0, ev1);

			double[] ev2 = new double[2];
			eigenvectors.getRow(1, ev2);
			auxM.setRow(1, ev2);

		} else {
			auxV.setElement(0, temp2);
			auxV.setElement(1, temp1);

			double[] ev1 = new double[2];
			eigenvectors.getRow(1, ev1);
			auxM.setRow(0, ev1);

			double[] ev2 = new double[2];
			eigenvectors.getRow(0, ev2);
			auxM.setRow(1, ev2);

		}
		eigenvalues.set(auxV);
		eigenvectors.setMatrix(auxM.getMatrix());
	}

	/**
	 * @return the filter
	 */
	public ConstitutiveModelFilter getFilter() {
		return filter;
	}

	/**
	 * @param filter the filter to set
	 */
	public void setFilter(ConstitutiveModelFilter filter) {
		this.filter = filter;
	}

}
