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
import java.text.NumberFormat;
import java.util.HashMap;
import java.util.Locale;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.materialMedia.material.FractureMechanicsBasedMaterials;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * This class represents a seared constitutive model. 
 * @author Samuel Silva Penna  
 * @since 12/06/2008
 */
public class SCFixedDirectionConstitutiveModel extends SmearedCrackingConstitutiveModel implements Serializable {

	private static final long serialVersionUID = 1L;

	/**Constructs this Constitutive Model.*/
	public SCFixedDirectionConstitutiveModel() {

	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfPreviousVariables() {
		return 4;
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfVariables() {
		return 8;
	}
	
	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return "SCFixedDirectionConstitutiveModel";
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		this.check(am, mat);

		//Local matrix
		IMatrix dSL = mountCsLocal(am, mat, cv);

		//Local derived secant matrix 
		IMatrix derivedMatrix = getDerivedParcelLocal(am, mat, cv);
		 
		// Computing the local tangent matrix
		dSL.add(derivedMatrix);
		IMatrix dTL = new IMatrix(dSL);

		//the strains transformation matrix
		IMatrix te = (IMatrix) cv.get(SmearedCrackingConstitutiveModel.TRANSFORMATION_MATRIX);

		IMatrix tet = new IMatrix(te);
		tet.transpose();

		//Operation local to global
		tet.mul(dTL);
		tet.mul(te);
		
		IMatrix temp = new IMatrix(tet);
		temp.transpose();
		temp.add(tet);
		temp.scale(0.5);
		
		return temp;
		
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		this.check(am, mat);
		
		//Local secant matrix
		IMatrix dSL = mountCsLocal(am, mat, cv);
		
		//the strains transformation matrix
		IMatrix te = (IMatrix) cv.get(SmearedCrackingConstitutiveModel.TRANSFORMATION_MATRIX);

		IMatrix tet = new IMatrix(te);
		tet.transpose();

		//Operation local to global
		tet.mul(dSL);
		tet.mul(te);

		
		IMatrix temp = new IMatrix(tet);
		temp.transpose();
		temp.add(tet);
		temp.scale(0.5);
		
		return temp;
	}
	
	/**
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @return The cs local matrix.
	 * @throws Exception e
	 */
	private IMatrix mountCsLocal(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		this.check(am, mat);
		
		//matrix containing the secant material's properties
		IMatrix matPs = (IMatrix) cv.get(SmearedCrackingConstitutiveModel.MAT_CS);
		
		//Local matrix
		//IMatrix dSL = am.getCompliance(matPs, mat.getMaterialValues(FractureMechanicsBasedMaterials.E0), mat.getMaterialValues(FractureMechanicsBasedMaterials.POISSON)).inverse();
		IMatrix dSL = am.getConstitutiveMatrix(matPs, mat.getMaterialValues(FractureMechanicsBasedMaterials.E0), mat.getMaterialValues(FractureMechanicsBasedMaterials.POISSON));
		
		return dSL;
	}

	/** {@inheritDoc} */
	@Override
	public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		this.check(am, mat);
		
		NumberFormat format;
		format = NumberFormat.getNumberInstance(Locale.UK);
		format.setGroupingUsed(false);
		format.setMaximumFractionDigits(14);
		format.setMinimumFractionDigits(14);
		IVector temp = new IVector(e.getSize());
		for (int i = 0; i < e.getSize(); i++) {
			temp.setElement(i, Double.parseDouble(format.format(e.getElement(i))));
		}
		e = temp;
		
		IVector eigenvalues = am.getPrincipalValues(e);
		IMatrix transMatrix = am.getStrainTransformationMatrix(am.getPrincipalDirection(e));

//		IMatrix eivc = new IMatrix(2,2);
//		eivc.setZero();
//		
//		IMatrix aux = am.getActiveInternalVariablesTensor(e);
//		aux.trim(2,2);
//		
//		IVector eigenvalues = new IVector(this.getPrincipalValues(aux, eivc));
//		
//		IMatrix transMatrix = am.getStrainTransformationMatrix(eivc);
		
		
		cv.put(SmearedCrackingConstitutiveModel.STRAIN_EIGENVALUES, eigenvalues);

		
		//check the cracking initiation
		if (Math.abs(mat.getMaterialValues(FractureMechanicsBasedMaterials.F_T) / mat.getMaterialValues(FractureMechanicsBasedMaterials.E0)) < Math.abs(eigenvalues.getElement(0))) {
			this.setCracked(true);
		}
		if (Math.abs(mat.getMaterialValues(FractureMechanicsBasedMaterials.F_C) / mat.getMaterialValues(FractureMechanicsBasedMaterials.E0)) < Math.abs(eigenvalues.getElement(1))) {
			this.setCracked(true);
		}

		//the strains transformation matrix
		if (this.isCracked()) {
			cv.put(SmearedCrackingConstitutiveModel.TRANSFORMATION_MATRIX, previous.get(SmearedCrackingConstitutiveModel.TRANSFORMATION_MATRIX));
		} else {
			cv.put(SmearedCrackingConstitutiveModel.TRANSFORMATION_MATRIX, transMatrix);
		}
		
		this.unLoadLaw(eigenvalues, am, mat, cv, previous);
		
		IMatrix dCS = mountCs(am, mat, cv);
		IVector res = dCS.mul(e);
		
		temp = new IVector(e.getSize());
		for (int i = 0; i < e.getSize(); i++) {
			temp.setElement(i, Double.parseDouble(format.format(res.getElement(i))));
		}
		res = temp;
		
		
		return res;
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

		IVector previouStrainEigenvalues = (IVector) previous.get(SmearedCrackingConstitutiveModel.STRAIN_EIGENVALUES);

		IVector ev = new IVector(eigenvalues);
		ev.setSize(3);
		ev.setElement(2, 0.0);

		//Test the first eigenvalue.
		if (Math.abs(previouStrainEigenvalues.getElement(0)) <= Math.abs(eigenvalues.getElement(0))) {
			//matrix containing the secant material's properties
			IMatrix matPs = mat.getPs(this.diagonalize(ev));
			cv.put(SmearedCrackingConstitutiveModel.MAT_CS, matPs);

			//matrix containing the secant material's properties
			IMatrix matPt = mat.getPt(this.diagonalize(ev));
			cv.put(SmearedCrackingConstitutiveModel.MAT_CT, matPt);

		} else {
			//matrix containing the secant material's properties
			IMatrix matPs = mat.getPs(this.diagonalize(ev));

			IMatrix previousMatPs = (IMatrix) previous.get(SmearedCrackingConstitutiveModel.MAT_CS);
			matPs.setElement(0, 0, previousMatPs.getElement(0, 0));
			cv.put(SmearedCrackingConstitutiveModel.MAT_CS, matPs);

			//matrix containing the tangent material's properties
			IMatrix matPt = mat.getPt(this.diagonalize(ev));
			//matPt.setElement(0, 0, mat.getMaterialValues(FractureMechanicsBasedMaterials.E0));
			matPt.setElement(0, 0, previousMatPs.getElement(0, 0));
			cv.put(SmearedCrackingConstitutiveModel.MAT_CT, matPt);
		}

		//Test the second eigenvalue.
		if (Math.abs(previouStrainEigenvalues.getElement(1)) <= Math.abs(eigenvalues.getElement(1))) {
			//matrix containing the secant material's properties
			IMatrix matPs = mat.getPs(this.diagonalize(ev));
			cv.put(SmearedCrackingConstitutiveModel.MAT_CS, matPs);

			//matrix containing the secant material's properties
			IMatrix matPt = mat.getPt(this.diagonalize(ev));
			cv.put(SmearedCrackingConstitutiveModel.MAT_CT, matPt);

		} else {
			//matrix containing the secant material's properties
			IMatrix matPs = mat.getPs(this.diagonalize(ev));

			IMatrix previousMatPs = (IMatrix) previous.get(SmearedCrackingConstitutiveModel.MAT_CS);
			matPs.setElement(1, 1, previousMatPs.getElement(1, 1));
			cv.put(SmearedCrackingConstitutiveModel.MAT_CS, matPs);

			//matrix containing the secant material's properties
			IMatrix matPt = mat.getPt(this.diagonalize(ev));
			//matPt.setElement(0, 0, mat.getMaterialValues(FractureMechanicsBasedMaterials.E0));
			matPt.setElement(1, 1, previousMatPs.getElement(1, 1));
			cv.put(SmearedCrackingConstitutiveModel.MAT_CT, matPt);
		}

	}
	
	/**
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @return the derived matrix.
	 */
	protected IMatrix getDerivedParcel(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		//Local secant matrix differentiation
		IMatrix derivedMatrix = new IMatrix(3, 3);
		derivedMatrix.setZero();

		derivedMatrix = this.getDerivedParcelLocal(am, mat, cv);
		
		//the strains transformation matrix
		IMatrix te = (IMatrix) cv.get(SmearedCrackingConstitutiveModel.TRANSFORMATION_MATRIX);
		IMatrix tet = new IMatrix(te);
		tet.transpose();

		//the operation local to global
		tet.mul(derivedMatrix);
		tet.mul(te);
		
		return tet;
	}

	/**
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @return the derived matrix.
	 */
	protected IMatrix getDerivedParcelLocal(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		IVector strainsEigenvalues = (IVector) cv.get(SmearedCrackingConstitutiveModel.STRAIN_EIGENVALUES);

		//matrix containing the tangent material's properties
		IMatrix matPt = (IMatrix) cv.get(SmearedCrackingConstitutiveModel.MAT_CT);

		//matrix containing the secant material's properties
		IMatrix matPs = (IMatrix) cv.get(SmearedCrackingConstitutiveModel.MAT_CS);

		//Local secant matrix differentiation
		IMatrix derivedMatrix = new IMatrix(3, 3);
		derivedMatrix.setZero();

		double e0 = mat.getMaterialValues(FractureMechanicsBasedMaterials.E0);
		double v = mat.getMaterialValues(FractureMechanicsBasedMaterials.POISSON);

		double e1 = matPs.getElement(0, 0);
		double e2 = matPs.getElement(1, 1);
		
		//if (!(Math.abs(strainsEigenvalues.getElement(0)) < 0.0000000000001) && !(Math.abs(strainsEigenvalues.getElement(1)) < 0.00000000001)) {
		double e1l = 0.0;
		if (Math.abs(strainsEigenvalues.getElement(0)) > 0.000000000001) {
			e1l = (matPt.getElement(0, 0) - matPs.getElement(0, 0)) / strainsEigenvalues.getElement(0);
		}

		double e2l = 0.0;
		if (Math.abs(strainsEigenvalues.getElement(1)) > 0.000000000001) {
			e2l = (matPt.getElement(1, 1) - matPs.getElement(1, 1)) / strainsEigenvalues.getElement(1);
		}

		double coef = Math.pow((e0 * e0) - ((v * v) * e1 * e2), 2);

		double d11de1 = (Math.pow(e0, 4) * e1l) / coef;
		double d11de2 = (Math.pow(v, 2) * Math.pow(e0, 2) * Math.pow(e1, 2) * e2l) / coef;
		double d12de1 = (v * Math.pow(e0, 3) * e1l * e2) / coef;
		double d12de2 = (v * Math.pow(e0, 3) * e1 * e2l) / coef;
		double d22de1 = (Math.pow(v, 2) * Math.pow(e0, 2) * Math.pow(e2, 2) * e1l) / coef;
		double d22de2 = (Math.pow(e0, 4) * e2l) / coef;

		derivedMatrix.setElement(0, 0, d11de1 * strainsEigenvalues.getElement(0) + d12de1 * strainsEigenvalues.getElement(1));
		derivedMatrix.setElement(0, 1, d11de2 * strainsEigenvalues.getElement(0) + d12de2 * strainsEigenvalues.getElement(1));
		derivedMatrix.setElement(1, 0, d12de1 * strainsEigenvalues.getElement(0) + d22de1 * strainsEigenvalues.getElement(1));
		derivedMatrix.setElement(1, 1, d12de2 * strainsEigenvalues.getElement(0) + d22de2 * strainsEigenvalues.getElement(1));

		//making the matrix symmetric
		IMatrix temp = new IMatrix(derivedMatrix);
		temp.transpose();
		temp.add(derivedMatrix);
		temp.scale(0.5);
		
		return temp;
	}
	
	/** {@inheritDoc} */
	@Override
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
		previous.put(SmearedCrackingConstitutiveModel.STRAIN_EIGENVALUES, new IVector(am.getNumberOfInternalVariables()));
		previous.put(SmearedCrackingConstitutiveModel.TRANSFORMATION_MATRIX, new IMatrix(am.getNumberOfInternalVariables(), am.getNumberOfInternalVariables()));

		IMatrix e1 = new IMatrix(3, 3);
		e1.setZero();
		previous.put(SmearedCrackingConstitutiveModel.MAT_CS, mat.getPs(e1));
		previous.put(SmearedCrackingConstitutiveModel.MAT_CT, mat.getPs(e1));

		cv.put(SmearedCrackingConstitutiveModel.TRANSFORMATION_MATRIX, new IMatrix(am.getNumberOfInternalVariables(), am.getNumberOfInternalVariables()));
		cv.put(SmearedCrackingConstitutiveModel.STRAIN_EIGENVALUES, new IVector(am.getNumberOfInternalVariables()));

		cv.put(SmearedCrackingConstitutiveModel.MAT_CS, mat.getPs(e1));
		cv.put(SmearedCrackingConstitutiveModel.MAT_CT, mat.getPs(e1));
	}

	/** {@inheritDoc} */
	@Override
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(SmearedCrackingConstitutiveModel.STRAIN_EIGENVALUES, cv.get(SmearedCrackingConstitutiveModel.STRAIN_EIGENVALUES));
		previous.put(SmearedCrackingConstitutiveModel.TRANSFORMATION_MATRIX, cv.get(SmearedCrackingConstitutiveModel.TRANSFORMATION_MATRIX));
		previous.put(SmearedCrackingConstitutiveModel.MAT_CS, cv.get(SmearedCrackingConstitutiveModel.MAT_CS));
		previous.put(SmearedCrackingConstitutiveModel.MAT_CT, cv.get(SmearedCrackingConstitutiveModel.MAT_CT));
	}

}
