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
import br.ufmg.dees.insane.analysisModel.EulerSpaceFrame;
import br.ufmg.dees.insane.analysisModel.FrameElmAnalysis;
import br.ufmg.dees.insane.analysisModel.KirchhoffPlate;
import br.ufmg.dees.insane.analysisModel.Line;
import br.ufmg.dees.insane.analysisModel.PlaneStrain;
import br.ufmg.dees.insane.analysisModel.PlaneStress;
import br.ufmg.dees.insane.analysisModel.PolarPlaneStrain;
import br.ufmg.dees.insane.analysisModel.PolarPlaneStress;
import br.ufmg.dees.insane.analysisModel.ReissnerMindlinPlate;
import br.ufmg.dees.insane.analysisModel.Solid;
import br.ufmg.dees.insane.analysisModel.TimoSpaceFrame;
import br.ufmg.dees.insane.continuousPointModel.ContinuousPointModel;
import br.ufmg.dees.insane.continuousPointModel.KirchhoffPlatePoint;
import br.ufmg.dees.insane.continuousPointModel.PolarPlaneStressPoint;
import br.ufmg.dees.insane.continuousPointModel.ReissnerMindlinPlatePoint;
import br.ufmg.dees.insane.materialMedia.material.BilinearDamage;
import br.ufmg.dees.insane.materialMedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialMedia.material.LinearElasticOrthotropic;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.PolarLinearElasticIsotropic;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * Class representing LinearElasticConstModel.
 * @author Roque Pitangueira, Flavio Fonseca
 * @since November 2005, last modified September 2007
 */
public class LinearElasticConstModel implements ConstitutiveModel, Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs this Constitutive Model.
	 */
	public LinearElasticConstModel() {
	}

	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return "LinearElasticConstModel";
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountC(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		this.check(am, mat);
		return am.getDualInternalVariablesOperator(mat.getPs());
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountC(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		this.check(am, mat);
		return am.getDualInternalVariableOperator(mat.getPs());
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		this.check(am, mat);
		return am.getDualInternalVariablesOperator(mat.getPs());
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountCt(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		this.check(am, mat);
		return am.getDualInternalVariableOperator(mat.getPs());
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		this.check(am, mat);
		return am.getDualInternalVariablesOperator(mat.getPs());
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountCs(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		this.check(am, mat);
		return am.getDualInternalVariableOperator(mat.getPs());
	}

	/** {@inheritDoc} */
	@Override
	public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> pr) throws Exception {
		this.check(am, mat);
		IVector s = new IVector(e.getSize());
		s.mul(this.mountCs(am, mat, cv), e);
		return s;
	}

	/** {@inheritDoc} */
	@Override
	public IVector mountDualInternalVariableVector(IVector e, ContinuousPointModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> pr) throws Exception {
		this.check(am, mat);
		IVector s = new IVector(e.getSize());
		s.mul(this.mountCs(am, mat, cv), e);
		return s;
	}

	/** {@inheritDoc} */
	@Override
	public void check(AnalysisModel am) throws AnalysisModelNotValid {
		if (!(am instanceof PlaneStrain
				|| am instanceof PlaneStress
				|| am instanceof Axisymmetric            
				|| am instanceof Solid
				|| am instanceof ReissnerMindlinPlate
				// ||   am instanceof Heterosis
				|| am instanceof KirchhoffPlate
				|| am instanceof PolarPlaneStrain
				|| am instanceof PolarPlaneStress
				|| am instanceof FrameElmAnalysis
				|| am instanceof Line
				|| am instanceof TimoSpaceFrame
				|| am instanceof EulerSpaceFrame)) {
			throw new AnalysisModelNotValid(this.getLabel() + " and " + am.getLabel());
		}
	}

	/** {@inheritDoc} */
	@Override
	public void check(ContinuousPointModel am) throws ContinuousPointModelNotValid {
		if (!(am instanceof ReissnerMindlinPlatePoint 
				|| am instanceof KirchhoffPlatePoint
				|| am instanceof PolarPlaneStressPoint)) {
			throw new ContinuousPointModelNotValid(this.getLabel() + " and " + am.getLabel());
		}
	}

	/** {@inheritDoc} */
	@Override
	public void check(Material mat) throws MaterialNotValid {
		if (!(mat instanceof LinearElasticIsotropic || mat instanceof LinearElasticOrthotropic || mat instanceof BilinearDamage || mat instanceof PolarLinearElasticIsotropic)) {
			throw new MaterialNotValid(this.getLabel() + " and " + mat.getClass());
		}
	}

	/** {@inheritDoc} */
	@Override
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> vm) {
	}

	/** {@inheritDoc} */
	@Override
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
	}

	/** {@inheritDoc} */
	@Override
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, ContinuousPointModel am, Material mat) {
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfVariables() {
		return 1;
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfPreviousVariables() {
		return 0;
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
			throw new Exception("Error: Analysis Model not valid: " + e.getLocalizedMessage());
		} catch (MaterialNotValid e) {
			e.printStackTrace();
			throw new Exception("Error: Material not valid: " + e.getLocalizedMessage());
		}
	}

	/**
	 * 
	 * @param am am
	 * @param mat mat
	 * @throws Exception Exception
	 */
	private void check(ContinuousPointModel am, Material mat) throws Exception {
		try {
			this.check(am);
			this.check(mat);
		} catch (ContinuousPointModelNotValid e) {
			e.printStackTrace();
			throw new Exception("Error: Continuous Point Model not valid: " + e.getLocalizedMessage());
		} catch (MaterialNotValid e) {
			e.printStackTrace();
			throw new Exception("Error: Material not valid: " + e.getLocalizedMessage());
		}
	}
	
}
