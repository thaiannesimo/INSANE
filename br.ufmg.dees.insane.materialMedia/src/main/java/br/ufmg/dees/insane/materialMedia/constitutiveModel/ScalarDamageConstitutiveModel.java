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
import br.ufmg.dees.insane.materialMedia.material.DamageMaterials;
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
	
	/** The stress eigenvalues matrix. */
	public static final String STRESS_EIGENVALUES = "STRESS_EIGENVALUES";
	
	/** The strain eigenvalues matrix. */
	public static final String STRAINS = "STRAINS";

	/** The strain eigenvalues matrix. */
	public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";
	
	/** The strain local strains. */
	public static final String LOCAL_STRAINS = "LOCAL_STRAINS";
	
	public static final String LOADING_FUNCTION = "LOADING_FUNCTION";
	
	public static final String KAPPA = "KAPPA";
	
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
	 * The method computes the unload law.
	 * @param eigenvalues strain eigenvalues.
	 * @param am analysis model.
	 * @param mat material.
	 * @param cv constitutive variables.
	 * @param previous constitutive variables. 
	 */
	/**
	 * The method computes the unload law.
	 * @param eigenvalues strain eigenvalues.
	 * @param am analysis model.
	 * @param mat material.
	 * @param cv constitutive variables.
	 * @param previous constitutive variables.
	 */
	protected void unLoadLaw(IVector eigenvalues, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		IVector curValues = (IVector) cv.get(SORotationalDamage.STRAIN_EIGENVALUES);

		double evCur = 0.0;
		for (int i = 0; i < curValues.getSize(); i++) {
			double aux = curValues.getElement(i);
			if (aux > 0.0) {
				if (evCur < aux) {
					evCur = aux;
				}
			}
		}

		double curEQVStrain = (Double) cv.get(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN);
		double curSDAMAGE = 0.0;
		double curTDamage = 0.0;
		double prevSDAMAGE = (Double) previous.get(ScalarDamageConstitutiveModel.SDAMAGE);
		
		double k0 = ((DamageMaterials) mat).getMaterialValues(DamageMaterials.F_T) / ((DamageMaterials) mat).getMaterialValues(DamageMaterials.E0);
		double kcur = (Double) cv.get(ScalarDamageConstitutiveModel.KAPPA);
		double kprev = (Double) previous.get(ScalarDamageConstitutiveModel.KAPPA);
		
		double f = evCur - kcur;
		double kp = kcur - kprev;
		double fp = f - ((Double) previous.get(ScalarDamageConstitutiveModel.LOADING_FUNCTION));
		
		if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
			// Elastic behavior
			cv.put("IS_LOADING", new Boolean(true));
			curSDAMAGE = 0.0;
			curTDamage = 0.0;
		} else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
			// Loading with damage	
			cv.put("IS_LOADING", new Boolean(true));
			curSDAMAGE = ((DamageMaterials) mat).getDamageS(curEQVStrain);
			curTDamage = ((DamageMaterials) mat).getDamageT(curEQVStrain);
		} else if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
			// Unloading
			cv.put("IS_LOADING", new Boolean(false));
			curSDAMAGE = prevSDAMAGE;
			curTDamage = 0.0;
		} else if (f <= 0.0 && kp == 0.0 && fp > 0.0 &&  kcur != k0) {
			// Reloading
			cv.put("IS_LOADING", new Boolean(true));
			curSDAMAGE = prevSDAMAGE;
			curTDamage = 0.0;
		} else {
			System.out.println("Tilt");
		}

		cv.put(ScalarDamageConstitutiveModel.LOADING_FUNCTION, f);
		cv.put(ScalarDamageConstitutiveModel.SDAMAGE, curSDAMAGE);
		cv.put(ScalarDamageConstitutiveModel.TDAMAGE, curTDamage);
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
	
}
