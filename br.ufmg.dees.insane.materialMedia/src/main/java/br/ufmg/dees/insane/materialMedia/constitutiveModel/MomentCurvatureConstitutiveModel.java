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

import java.util.HashMap;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.ContactAnalysisModel;
import br.ufmg.dees.insane.materialMedia.material.BondMaterial;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * A class representing constitutiveModel for moment cuvature models.
 * @author Leandro Mota Peres, Roque Pitangueira, Samuel Penna
 * @since September 2013
 */
public class MomentCurvatureConstitutiveModel extends ConstitutiveModel {

	private static final String CURVATURES = "CURVATURES";
	private static final String TANGENT_MODULUS = "TANGENT_MODULUS";
	private static final String SECANT_MODULUS = "SECANT_MODULUS";

	public MomentCurvatureConstitutiveModel(){
		
	}
	
	/** {@inheritDoc} */
	public String getLabel() {
		return MomentCurvatureConstitutiveModel.class.getSimpleName();
	}		
	
	/** {@inheritDoc} */
	public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		cv.put(MomentCurvatureConstitutiveModel.CURVATURES, e);
	
		IVector expanded = am.expandVector(e);
		
		IMatrix xi = new IMatrix(6,6);
		xi.setElement(0, 0, expanded.getElement(0));
		xi.setElement(1, 1, expanded.getElement(1));
		xi.setElement(2, 2, expanded.getElement(2));
		xi.setElement(3, 3, expanded.getElement(3));
		xi.setElement(4, 4, expanded.getElement(4));
		xi.setElement(5, 5, expanded.getElement(5));
		
		IMatrix matSecant = mat.getPs(xi);
		IMatrix matTangent = mat.getPt(xi);
		
		
		
		cv.put(MomentCurvatureConstitutiveModel.SECANT_MODULUS, matSecant);
		cv.put(MomentCurvatureConstitutiveModel.TANGENT_MODULUS, matTangent);
		
		IVector moment = am.getDualInternalVariablesOperator(matSecant).mul(e);

		return moment;
	}


	/** {@inheritDoc} */
	public IMatrix mountC(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		return am.getDualInternalVariablesOperator(mat.getPs());
	}

	/** {@inheritDoc} */
	public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		return am.getDualInternalVariablesOperator((IMatrix)cv.get(MomentCurvatureConstitutiveModel.SECANT_MODULUS));

	}

	/** {@inheritDoc} */
	public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		return am.getDualInternalVariablesOperator((IMatrix)cv.get(MomentCurvatureConstitutiveModel.TANGENT_MODULUS));
	}

	/**
	 * The method computes the unload law.
	 * @param mat material.
	 * @param cv constitutive variables.
	 * @param previous constitutive variables.
	 */
	protected void loadingLaw(HashMap<Object, Object> cv, HashMap<Object, Object> previous, Material mat) {
		
	}
	
	/** {@inheritDoc} */
	public int getNumberOfPreviousVariables() {
		return 3;
	}

	/** {@inheritDoc} */
	public int getNumberOfVariables() {
		return 3;
	}

	/** {@inheritDoc} */
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
		int nIV = am.getNumberOfInternalVariables();

		cv.put(MomentCurvatureConstitutiveModel.CURVATURES, new IVector(nIV));
		cv.put(MomentCurvatureConstitutiveModel.TANGENT_MODULUS, new IMatrix(nIV,nIV));
		cv.put(MomentCurvatureConstitutiveModel.SECANT_MODULUS, new IMatrix(nIV,nIV));
		
		previous.put(MomentCurvatureConstitutiveModel.CURVATURES, new IVector(nIV));
		previous.put(MomentCurvatureConstitutiveModel.TANGENT_MODULUS, new IMatrix(nIV,nIV));
		previous.put(MomentCurvatureConstitutiveModel.SECANT_MODULUS, new IMatrix(nIV,nIV));
	}
	
	/** {@inheritDoc} */
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(MomentCurvatureConstitutiveModel.CURVATURES, cv.get(MomentCurvatureConstitutiveModel.CURVATURES));
		previous.put(MomentCurvatureConstitutiveModel.TANGENT_MODULUS, cv.get(MomentCurvatureConstitutiveModel.TANGENT_MODULUS));
		previous.put(MomentCurvatureConstitutiveModel.SECANT_MODULUS, cv.get(MomentCurvatureConstitutiveModel.SECANT_MODULUS));
	}

	/** {@inheritDoc} */
	public boolean isCombinable(AnalysisModel am) {
		if (am instanceof ContactAnalysisModel) {
			return true;
		}
		return true;
	}

	/** {@inheritDoc} */
	public void check(Material mat) throws MaterialNotValid {
		if (!(mat instanceof BondMaterial)) {
			throw new MaterialNotValid(this.getLabel() + " and " + mat.getClass());
		}
	}

	/** {@inheritDoc} */
	public void check(AnalysisModel am) throws AnalysisModelNotValid {
		if (!(this.isCombinable(am))) {
			throw new AnalysisModelNotValid(this.getLabel() + " and " + am.getLabel());
		}
	}

	/** {@inheritDoc} */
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
	
	
}
