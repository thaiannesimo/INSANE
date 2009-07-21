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
import br.ufmg.dees.insane.materialMedia.material.FractureMechanicsBasedMaterials;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * A class to represents a scalar damage model.
 * @author Samuel Silva Penna
 * @since 13/07/2009
 *
 */
public abstract class ScalarDamageConstitutiveModel extends ConstitutiveModel implements Serializable {

	private static final long serialVersionUID = 1L;
	
	/** The transformation matrix. */
	public static final String TRANSFORMATION_MATRIX = "TRANSFORMATION_MATRIX";

	/** The strain eigenvalues matrix. */
	public static final String STRAIN_EIGENVALUES = "STRAIN_EIGENVALUES";

	/** The strain eigenvalues matrix. */
	public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";
	
	/** The strain local strains. */
	public static final String LOCAL_STRAINS = "LOCAL_STRAINS";
	
	/** The strain eigenvalues matrix. */
	public static final String EQUIVALENT_STRAIN_MAX = "EQUIVALENT_STRAIN_MAX";
	
	public static final String FUNCTION = "FUNCTION";
	
	/** The secant material properties. */
	public static final String SDAMAGE = "SDAMAGE";

	/** The tangent material properties. */
	public static final String TDAMAGE = "TDAMAGE";
	
	public static final String IS_DAMAGE = "IS_DAMAGE";
	
	public static final double ZERO = 0.00000000001;
	
	private EquivalenteStrain equivalentStrain;
	
	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return "ScalarDamageConstitutiveModel";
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
	 * The constitutive matrix.
	 * @param am Analysis model.
	 * @param mat material.
	 * @param cv constitutive variables.
	 * @return the constitutive matrix.
	 */
	public abstract IMatrix getConstitutiveMatrix(AnalysisModel am, Material mat, HashMap<Object, Object> cv);
	
	/**
	 * The constitutive matrix.
	 * @param am Analysis model.
	 * @param mat material.
	 * @param cv constitutive variables.
	 * @return the constitutive matrix.
	 */
	public abstract IMatrix getTangentMatrix(AnalysisModel am, Material mat, HashMap<Object, Object> cv);
	
	/**
	 * The method computes the unload law.
	 * @param eigenvalues strain eigenvalues.
	 * @param am analysis model.
	 * @param mat material.
	 * @param cv constitutive variables.
	 * @param previous constitutive variables. 
	 */
	protected void unLoadLaw(IVector eigenvalues, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		// TODO Auto-generated method stub
		// TODO Auto-generated method stub
		// TODO Auto-generated method stub
		// TODO Auto-generated method stub
		// TODO Auto-generated method stub
		// TODO Auto-generated method stub
		// TODO Auto-generated method stub
		// TODO Auto-generated method stub
		// TODO Auto-generated method stub
		// TODO Auto-generated method stub
		// TODO Auto-generated method stub
		// TODO Auto-generated method stub
		// TODO Auto-generated method stub
		// TODO Auto-generated method stub
		// TODO Auto-generated method stub
		// TODO Auto-generated method stub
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
			throw new Exception("Error AnalysisModelNotValid: " + e.getLocalizedMessage());
		} catch (MaterialNotValid e) {
			e.printStackTrace();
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
	
	/**
	 * @return equivalent strain.
	 */
	public EquivalenteStrain getEquivalentStrain() {
		return equivalentStrain;
	}

	/**
	 * @param equivalentStrain the equivalente strain.
	 */
	public void setEquivalentStrain(EquivalenteStrain equivalentStrain) {
		this.equivalentStrain = equivalentStrain;
	}
	
	/**
	 * @param am Analysis model
	 * @return a Scalar damage model.
	 */
	public static ConstitutiveModel getInstance(AnalysisModel am) {
		if (am instanceof PlaneStress) {
			return new SODamageEPT();
		}
		
		if (am instanceof PlaneStrain) {
			//return new SODamageEPT();
		}
		
		if (am instanceof Axisymmetric) {
			//return new SODamageEPT();
		}
		
		if (am instanceof Solid) {
			//return new SODamageEPT();
		}
		
		return null;
	}
	
}
