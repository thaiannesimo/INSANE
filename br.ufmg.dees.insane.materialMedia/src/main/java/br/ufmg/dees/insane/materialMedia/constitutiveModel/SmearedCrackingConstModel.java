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
import br.ufmg.dees.insane.analysisModel.Solid;
import br.ufmg.dees.insane.continuousPointModel.ContinuousPointModel;
import br.ufmg.dees.insane.continuousPointModel.PlaneStressPoint;
import br.ufmg.dees.insane.materialMedia.material.BilinearDamage;
import br.ufmg.dees.insane.materialMedia.material.CarreiraIngraffea;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;


/**
 * @author Alda Carolina Carvalho
 * @since 20/10/2007
 */
public class SmearedCrackingConstModel implements ConstitutiveModel, Serializable {

	private static final long serialVersionUID = 1L;

	/** The values of the strains in the local coordinate system.*/
	public static final String LOCAL_STRAINS = "LOCAL_STRAINS";

	/** The directions of the local coordinate system.*/
	public static final String LOCAL_DIRECTIONS = "LOCAL_DIRECTIONS";

	/** {@inheritDoc} */
	@Override
	public void check(AnalysisModel am) throws AnalysisModelNotValid {
		if (!(am instanceof PlaneStrain
				|| am instanceof PlaneStress
				|| am instanceof Axisymmetric
				|| am instanceof Solid)) {
			throw new AnalysisModelNotValid(this.getLabel() + " and " + am.getLabel());
		}

	}

	/** {@inheritDoc} */
	@Override
	public void check(ContinuousPointModel am) throws ContinuousPointModelNotValid {
		if (!(am instanceof PlaneStressPoint)) {
			throw new ContinuousPointModelNotValid(this.getLabel() + " and " + am.getLabel());
		}
	}

	/** {@inheritDoc} */
	@Override
	public void check(Material mat) throws MaterialNotValid {
		if (!(mat instanceof BilinearDamage || mat instanceof CarreiraIngraffea)) {
			throw new MaterialNotValid(this.getLabel() + " and " + mat.getClass());
		}
	}

	/**
	 * Constructs this Constitutive Model.
	 */
	public SmearedCrackingConstModel() {
	}

	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return "SmearedCrackingConstModel";
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfPreviousVariables() {
		return 2;
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfVariables() {
		return 2;
	}

	/** {@inheritDoc} */
	@Override
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
		cv.put(SmearedCrackingConstModel.LOCAL_STRAINS, new IVector(am.getNumberOfInternalVariables()));
		cv.put(SmearedCrackingConstModel.LOCAL_DIRECTIONS, new IMatrix(am.getNumberOfInternalVariables(), am.getNumberOfInternalVariables()));
		previous.put(SmearedCrackingConstModel.LOCAL_STRAINS, cv.get(SmearedCrackingConstModel.LOCAL_STRAINS));
		previous.put(SmearedCrackingConstModel.LOCAL_DIRECTIONS, cv.get(SmearedCrackingConstModel.LOCAL_DIRECTIONS));

	}

	/** {@inheritDoc} */
	@Override
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, ContinuousPointModel am, Material mat) {
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountC(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		this.check(am, mat);
		IMatrix dLocal = am.getDualInternalVariablesOperator(mat.getPs());
		return dLocal;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountC(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		IMatrix dLocal = am.getDualInternalVariableOperator(mat.getPs());
		return dLocal;
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		this.check(am, mat);
		IMatrix def = am.toTensor((IVector) cv.get(SmearedCrackingConstModel.LOCAL_STRAINS));
		IMatrix dLocal = am.getDualInternalVariablesOperator(mat.getPs(def));
		IMatrix te = (IMatrix) cv.get(SmearedCrackingConstModel.LOCAL_DIRECTIONS);
		IMatrix a = new IMatrix(dLocal);
		a.mulTransposeLeft(te, dLocal);
		IMatrix dGlobal = new IMatrix(a);
		dGlobal.mul(a, te);
		return dGlobal;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountCs(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		IMatrix def = am.toTensor((IVector) cv.get(SmearedCrackingConstModel.LOCAL_STRAINS));
		IMatrix dLocal = am.getDualInternalVariableOperator(mat.getPs(def));
		IMatrix te = (IMatrix) cv.get(SmearedCrackingConstModel.LOCAL_DIRECTIONS);
		IMatrix a = new IMatrix(dLocal);
		a.mulTransposeLeft(te, dLocal);
		IMatrix dGlobal = new IMatrix(a);
		dGlobal.mul(a, te);
		return dGlobal;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		this.check(am, mat);
		IMatrix def = am.toTensor((IVector) cv.get(SmearedCrackingConstModel.LOCAL_STRAINS));
		IMatrix dLocal = am.getDualInternalVariablesOperator(mat.getPt(def));
		IMatrix te = (IMatrix) cv.get(SmearedCrackingConstModel.LOCAL_DIRECTIONS);
		IMatrix a = new IMatrix(dLocal);
		a.mulTransposeLeft(te, dLocal);
		IMatrix dGlobal = new IMatrix(a);
		dGlobal.mul(a, te);
		return dGlobal;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountCt(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		this.check(am);
		this.check(mat);
		IMatrix def = am.toTensor((IVector) cv.get(SmearedCrackingConstModel.LOCAL_STRAINS));
		IMatrix dLocal = am.getDualInternalVariableOperator(mat.getPt(def));
		IMatrix te = (IMatrix) cv.get(SmearedCrackingConstModel.LOCAL_DIRECTIONS);
		IMatrix a = new IMatrix(dLocal);
		a.mulTransposeLeft(te, dLocal);
		IMatrix dGlobal = new IMatrix(a);
		dGlobal.mul(a, te);
		return dGlobal;
	}

	/** {@inheritDoc} */
	@Override
	public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		this.check(am, mat);

		IMatrix te = am.getEigenVectors(e);
		IVector defP = am.getEigenValues(e);

		cv.put(SmearedCrackingConstModel.LOCAL_DIRECTIONS, te);
		cv.put(SmearedCrackingConstModel.LOCAL_STRAINS, defP);

		IMatrix dLocal = am.getDualInternalVariablesOperator(mat.getPs(am.toTensor(defP)));
		IMatrix a = new IMatrix(dLocal);
		a.mulTransposeLeft(te, dLocal);
		IMatrix dGlobal = new IMatrix(a);
		dGlobal.mul(a, te);
		// calculates the Vector Stress
		IVector t = new IVector(e);
		t.mul(e, dGlobal);
		return t;

	}

	/** {@inheritDoc} */
	@Override
	public IVector mountDualInternalVariableVector(IVector e, ContinuousPointModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> pr) throws Exception {
		//TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(SmearedCrackingConstModel.LOCAL_STRAINS, cv.get(SmearedCrackingConstModel.LOCAL_STRAINS));
		previous.put(SmearedCrackingConstModel.LOCAL_DIRECTIONS, cv.get(SmearedCrackingConstModel.LOCAL_DIRECTIONS));
	}

	/**
	 * 
	 * @param am am
	 * @param mat mat
	 * @throws Exception Exception
	 */
	private void check(AnalysisModel am, Material mat) throws Exception {
		try {
			this.check(am);
			this.check(mat);
		} catch (AnalysisModelNotValid e) {
			e.printStackTrace();
			throw new Exception("Error Analysis Model Not Valid: " + e.getLocalizedMessage());
		} catch (MaterialNotValid e) {
			e.printStackTrace();
			throw new Exception("Error Material Not Valid: " + e.getLocalizedMessage());
		}
	}

}
