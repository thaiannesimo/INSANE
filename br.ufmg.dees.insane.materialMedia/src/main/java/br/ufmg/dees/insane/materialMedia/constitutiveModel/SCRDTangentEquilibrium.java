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
public class SCRDTangentEquilibrium extends SCRotationalDirectionConstitutiveModel implements Serializable {

	private static final long serialVersionUID = 1L;

	/**Constructs this Constitutive Model.*/
	public SCRDTangentEquilibrium() {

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
		return "SCRDTangentEquilibrium";
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		this.check(am, mat);

		//Global secant matrix
		IMatrix dSL = mountCs(am, mat, cv);

		//Global secant matrix differentiation
		IMatrix derivedMatrix = getDerivedParcel(am, mat, cv);
		dSL.add(derivedMatrix);
		
		IMatrix rotationalMatrix = rotationalParcel(am, mat, cv); 
		dSL.add(rotationalMatrix);
		
		IMatrix dTL = new IMatrix(dSL);

		IMatrix rot = rotationalParcel(am, mat, cv);

		dTL.add(rot);

		return dTL;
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
	private IMatrix getDerivedParcelLocal(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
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

		double e1l = 0.0;
		if (Math.abs(strainsEigenvalues.getElement(0)) > SmearedCrackingConstitutiveModel.ZERO) {
			e1l = (matPt.getElement(0, 0) - matPs.getElement(0, 0)) / strainsEigenvalues.getElement(0);
		}

		double e2l = 0.0;
		if (Math.abs(strainsEigenvalues.getElement(1)) > SmearedCrackingConstitutiveModel.ZERO) {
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
	
}
