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
import br.ufmg.dees.insane.materialMedia.material.FractureMechanicsBasedMaterials;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * This class represents a seared constitutive model. 
 * @author Samuel Silva Penna  
 * @since 12/06/2008
 */
public class SCRotationalDirectionConstitutiveModel extends SmearedCrackingConstitutiveModel implements Serializable {

	private static final long serialVersionUID = 1L;

	/**Constructs this Constitutive Model.*/
	public SCRotationalDirectionConstitutiveModel() {

	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfPreviousVariables() {
		return 4;
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfVariables() {
		return 4;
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
	protected IMatrix mountCsLocal(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		this.check(am, mat);

		//matrix containing the secant material's properties
		IMatrix matPs = (IMatrix) cv.get(SmearedCrackingConstitutiveModel.MAT_CS);

		//Local matrix
		IMatrix dSL = am.getConstitutiveMatrix(matPs, mat.getMaterialValues(FractureMechanicsBasedMaterials.E0), mat.getMaterialValues(FractureMechanicsBasedMaterials.POISSON));

		return dSL;
	}
	
	/** {@inheritDoc} */
	@Override
	public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		this.check(am, mat);
		
		cv.put(SmearedCrackingConstitutiveModel.STRAINS, e);
		
		IVector strainsEigenvalues = am.getPrincipalValues(e);
		IMatrix transMatrix = am.getStrainTransformationMatrix(am.getPrincipalDirection(e));
		
		cv.put(SmearedCrackingConstitutiveModel.STRAIN_EIGENVALUES, strainsEigenvalues);
		cv.put(SmearedCrackingConstitutiveModel.TRANSFORMATION_MATRIX, transMatrix);
		
		this.unLoadLaw(strainsEigenvalues, am, mat, cv, previous);

		IMatrix dCS = mountCs(am, mat, cv);
		IVector res = dCS.mul(e);
		
		IVector stresEingevalues = am.getPrincipalValues(res);
		cv.put(SmearedCrackingConstitutiveModel.STRESS_EIGENVALUES, stresEingevalues);
		
		return res;
	}

	/**
	 * Return the rotational parcel of tangent constitutive tensor.
	 *  @param am am
	 * @param mat mat
	 * @param cv cv
	 * @return the rotational matrix
	 */
	protected IMatrix rotationalParcel(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {

		IMatrix r = new IMatrix(3, 3);
		
		IVector strains = (IVector) cv.get(SmearedCrackingConstitutiveModel.STRAINS);
		IVector eigenvaluesStress = (IVector) cv.get(SmearedCrackingConstitutiveModel.STRESS_EIGENVALUES);

		double ex = strains.getElement(0);
		double ey = strains.getElement(1);
		double exy = strains.getElement(2);
		double w = 0.0;
		
		if (Math.abs(exy) > SmearedCrackingConstitutiveModel.ZERO) {
			w = (ex - ey) / exy;
		}
		
		double coef = (Math.pow(ex - ey, 2) + Math.pow(exy, 2));
		double a = 0.0;
		
		if (Math.abs(coef) > SmearedCrackingConstitutiveModel.ZERO) {
			a = (0.5 * (exy) * exy) / coef;
		}

		double evS = eigenvaluesStress.getElement(0) - eigenvaluesStress.getElement(1);

		r.setElement(0, 0, 1.0);
		r.setElement(0, 1, -1.0);
		r.setElement(0, 2, -w);

		r.setElement(1, 0, -1.0);
		r.setElement(1, 1, 1.0);
		r.setElement(1, 2, w);

		r.setElement(2, 0, -w);
		r.setElement(2, 1, w);
		r.setElement(2, 2, w * w);

		r.scale(evS);
		r.scale(a);

		return r;
	}
	
	/** {@inheritDoc} */
	@Override
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
		previous.put(SmearedCrackingConstitutiveModel.STRESS_EIGENVALUES, new IVector(am.getNumberOfInternalVariables()));
		previous.put(SmearedCrackingConstitutiveModel.STRAINS, new IVector(am.getNumberOfInternalVariables()));
		previous.put(SmearedCrackingConstitutiveModel.STRAIN_EIGENVALUES, new IVector(am.getNumberOfInternalVariables()));
		previous.put(SmearedCrackingConstitutiveModel.TRANSFORMATION_MATRIX, new IMatrix(am.getNumberOfInternalVariables(), am.getNumberOfInternalVariables()));

		IMatrix e = new IMatrix(3, 3);
		e.setZero();
		previous.put(SmearedCrackingConstitutiveModel.MAT_CS, mat.getPs(e));
		previous.put(SmearedCrackingConstitutiveModel.MAT_CT, mat.getPt(e));

		cv.put(SmearedCrackingConstitutiveModel.TRANSFORMATION_MATRIX, new IMatrix(am.getNumberOfInternalVariables(), am.getNumberOfInternalVariables()));
		cv.put(SmearedCrackingConstitutiveModel.STRAINS, new IVector(am.getNumberOfInternalVariables()));
		cv.put(SmearedCrackingConstitutiveModel.STRAIN_EIGENVALUES, new IVector(am.getNumberOfInternalVariables()));
		cv.put(SmearedCrackingConstitutiveModel.STRESS_EIGENVALUES, new IVector(am.getNumberOfInternalVariables()));

		cv.put(SmearedCrackingConstitutiveModel.MAT_CS, mat.getPs(e));
		cv.put(SmearedCrackingConstitutiveModel.MAT_CT, mat.getPt(e));
	}

	/** {@inheritDoc} */
	@Override
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(SmearedCrackingConstitutiveModel.STRAINS, cv.get(SmearedCrackingConstitutiveModel.STRAINS));
		previous.put(SmearedCrackingConstitutiveModel.STRAIN_EIGENVALUES, cv.get(SmearedCrackingConstitutiveModel.STRAIN_EIGENVALUES));
		previous.put(SmearedCrackingConstitutiveModel.STRESS_EIGENVALUES, cv.get(SmearedCrackingConstitutiveModel.STRESS_EIGENVALUES));
		previous.put(SmearedCrackingConstitutiveModel.MAT_CS, cv.get(SmearedCrackingConstitutiveModel.MAT_CS));
		previous.put(SmearedCrackingConstitutiveModel.MAT_CT, cv.get(SmearedCrackingConstitutiveModel.MAT_CT));
	}

}

