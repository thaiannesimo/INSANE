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
import br.ufmg.dees.insane.materialMedia.material.FractureMechanicsBasedMaterials;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.eigenvalueSolver.JacobiMethod;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * This class represents a seared constitutive model. 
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
	
	public static final String MAX_STRAIN_EIGENVALUE_1 = "MAX_STRAIN_EIGENVALUE_1";
	public static final String MAX_STRAIN_EIGENVALUE_2 = "MAX_STRAIN_EIGENVALUE_2";
	public static final String MIN_STRAIN_EIGENVALUE_1 = "MIN_STRAIN_EIGENVALUE_1";
	public static final String MIN_STRAIN_EIGENVALUE_2 = "MIN_STRAIN_EIGENVALUE_2";
	public static final String MAX_STRESS_EIGENVALUE_1 = "MAX_STRESS_EIGENVALUE_1";
	public static final String MAX_STRESS_EIGENVALUE_2 = "MAX_STRESS_EIGENVALUE_2";
	public static final String MIN_STRESS_EIGENVALUE_1 = "MIN_STRESS_EIGENVALUE_1";
	public static final String MIN_STRESS_EIGENVALUE_2 = "MIN_STRESS_EIGENVALUE_2";
	
	public static final String LOADING_1 = "LOADING_1";
	public static final String LOADING_2 = "LOADING_2";
	public static final String UNLOADING_1 = "UNLOADING_1";
	public static final String UNLOADING_2 = "UNLOADING_2";
	
	/** The strains matrix.*/
	public static final String STRAINS = "STRAINS";
	
	/** The stresses matrix.*/
	public static final String STRESSES = "STRESSES";

	/** The secant material properties.*/
	public static final String MAT_CS = "MAT_CS";
	
	/** The tangent material properties.*/
	public static final String MAT_CT = "MAT_CT";
	
	public static final double ZERO = 0.00000001;

	public static final String IS_CRACKED = "IS_CRACKED";

	/** The variable is set to true if the crack appear during the process.*/
	private boolean isCracked = false;
	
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
	 * @param eigenvalues a vector containing the eigenvalues.
	 * @return the eigenvalues in a diagonal matrix.
	 */
	public IMatrix diagonalize(IVector eigenvalues) {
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

	/**The method return the isCracked.
	 * @return the isCracked
	 */
	public boolean isCracked() {
		return isCracked;
	}

	/**The method sets the boolean.
	 * @param isCracked the isCracked to set
	 */
	public void setCracked(boolean isCracked) {
		this.isCracked = isCracked;
	}

}
