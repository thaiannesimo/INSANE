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
import br.ufmg.dees.insane.analysisModel.PlaneStrain;
import br.ufmg.dees.insane.analysisModel.PlaneStress;
import br.ufmg.dees.insane.continuousPointModel.ContinuousPointModel;
import br.ufmg.dees.insane.materialMedia.material.ConcreteCohesiveCrack;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * @author Kelson Wolff
 *
 */
public class CohesiveCrackConstModel extends CrackingConstModel {

	private static final long serialVersionUID = 1L;

	/** 
	 * The local displacements associated with cohesive crack surfaces separation
	 * and used in fisically nonlinear analysis.
	 */
	public static final String COHESIVE_CRACK_DISPLACEMENTS = "COHESIVE_CRACK_DISPLACEMENTS";

	/**
	 * The maximum normal displacement associated with cohesive crack surfaces separation attained.
	 */
	public static final String KAPA = "KAPA";

	public static final String ISLOADING = "ISLOADING";

	/**
	 * The initial crack shear stifness used in this constitutive model.
	 */
	public static final String INITIAL_CRACK_SHEAR_STIFFNESS = "INITIAL_CRACK_SHEAR_STIFFNESS";

	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return "CohesiveCrackConstModel";
	}

	/**
	 * 
	 */
	public CohesiveCrackConstModel() {
		super();
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountC(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		// double loadFunction = this.getLoadFunction(cv);
		if ((Boolean) cv.get(CohesiveCrackConstModel.ISLOADING)) {
			return this.mountCt(am, mat, cv);
		} else {
			return this.mountCs(am, mat, cv);
		}
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		IMatrix t = new IMatrix(2, 2);
		t.setZero();
		double gf = ((ConcreteCohesiveCrack) mat).getMaterialValues("FRACTURE_ENERGY");
		double ft = ((ConcreteCohesiveCrack) mat).getMaterialValues("TENSILE_STRENGTH");
		double kapa = this.getKapa(cv);
		double dinit = this.getInitialCrackShearStiffness(cv);
		double t11 = -(Math.pow(ft, 2.0) / gf) * Math.exp(-(ft / gf) * kapa);
		double t22 = dinit;
		t.setElement(0, 0, t11);
		t.setElement(1, 1, t22);
		return t;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		IMatrix t = new IMatrix(2, 2);
		t.setZero();
		double gf = ((ConcreteCohesiveCrack) mat).getMaterialValues("FRACTURE_ENERGY");
		double ft = ((ConcreteCohesiveCrack) mat).getMaterialValues("TENSILE_STRENGTH");
		double kapa = this.getKapa(cv);
		double dinit = this.getInitialCrackShearStiffness(cv);
		double t11 = (ft / kapa) * Math.exp(-(ft / gf) * kapa);
		double t22 = dinit;
		t.setElement(0, 0, t11);
		t.setElement(1, 1, t22);
		return t;
	}

	/** {@inheritDoc} */
	public IMatrix mountC(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix mountCt(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix mountCs(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IVector mountDualInternalVariableVector(IVector e, ContinuousPointModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> pr) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> pr) {
		IVector t = new IVector(2);
		t.zero();
		double gf = ((ConcreteCohesiveCrack) mat).getMaterialValues("FRACTURE_ENERGY");
		double ft = ((ConcreteCohesiveCrack) mat).getMaterialValues("TENSILE_STRENGTH");
		double updatedKapa = e.getElement(0);
		double dinit = this.getInitialCrackShearStiffness(cv);
		double t11 = (ft) * Math.exp(-(ft / gf) * updatedKapa);
		double t22 = dinit;
		t.setElement(0, t11);
		t.setElement(1, t22);
		double oldKapa = this.getKapa(cv);
		if (updatedKapa >= oldKapa) {
			cv.put(CohesiveCrackConstModel.ISLOADING, new Boolean(true));
		} else {
			cv.put(CohesiveCrackConstModel.ISLOADING, new Boolean(false));
		}
		cv.put(CohesiveCrackConstModel.KAPA, updatedKapa);
		cv.put(CohesiveCrackConstModel.COHESIVE_CRACK_DISPLACEMENTS, e);
		return t;
	}

	/** {@inheritDoc} */
	public void check(ContinuousPointModel am) throws ContinuousPointModelNotValid {
		// TODO Auto-generated method stub

	}

	/** {@inheritDoc} */
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, ContinuousPointModel am, Material mat) {
		// TODO Auto-generated method stub
	}

	/**
	 * Gets the value of load function associated with load increment. 
	 * If load is increased this value is positive indicating that crack
	 * surfaces are moving apart. If load is decreased this value is negative
	 * indicating that crack surfaces are moving close. 
	 * @param cv The provided constitutive variables Map.
	 * @return The value of load function associated with load increment.
	 */
	public double getLoadFunction(HashMap<Object, Object> cv) {
		double normalCrackDisplacement = this.getCohesiveCrackDisplacements(cv).getElement(0);
		double kapa = this.getKapa(cv);
		double loadFunction = normalCrackDisplacement - kapa;
		if (loadFunction >= 0) {
			this.setKapa(loadFunction, cv);
		}
		return loadFunction;
	}

	/**
	 * Sets the provided local displacements associated with 
	 * cohesive crack surfaces separation in provided cv Map.
	 * @param cohesiveCrackDisplacements The provided cohesive crack displacements
	 * @param cv The provided constitutive variables Map.
	 */
	public void setCohesiveCrackDisplacements(IVector cohesiveCrackDisplacements, HashMap<Object, Object> cv) {
		cv.put(CohesiveCrackConstModel.COHESIVE_CRACK_DISPLACEMENTS, cohesiveCrackDisplacements);
	}

	/**
	 * Gets the local displacements associated with 
	 * cohesive crack surfaces separation.
	 * @param cv The provided constitutive variables Map.
	 * @return The local displacements associated with 
	 * cohesive crack surfaces separation.
	 */
	public IVector getCohesiveCrackDisplacements(HashMap<Object, Object> cv) {
		return (IVector) cv.get(CohesiveCrackConstModel.COHESIVE_CRACK_DISPLACEMENTS);
	}

	/**
	 * Sets the maximum normal displacement associated with 
	 * cohesive crack surfaces separation in provided cv Map.
	 * @param kapa The provided maximum value of normal
	 * crack displacement.
	 * @param cv The provided constitutive variables Map.
	 */
	@SuppressWarnings("unchecked")
	public void setKapa(double kapa, HashMap<Object, Object> cv) {
		cv.put(CohesiveCrackConstModel.KAPA, kapa);
	}

	/**
	 * Gets the maximum normal displacement associated with 
	 * cohesive crack surfaces separation.
	 * @param cv The provided constitutive variables Map.
	 * @return The normal displacement associated with 
	 * cohesive crack surfaces separation.
	 */
	public double getKapa(HashMap<Object, Object> cv) {
		return (Double) cv.get(CohesiveCrackConstModel.KAPA);
	}

	/**
	 * Sets the initial crack shear stiffness in provided cv Map.
	 * @param dinit The provided initial crack shear stiffness.
	 * @param cv The provided constitutive variables Map.
	 */
	public void setInitialCrackShearStiffness(double dinit, HashMap<Object, Object> cv) {
		cv.put(CohesiveCrackConstModel.INITIAL_CRACK_SHEAR_STIFFNESS, dinit);
	}

	/**
	 * Gets the the initial crack shear stiffness.
	 * @param cv The provided constitutive variables Map.
	 * @return The initial crack shear stiffness. 
	 */
	public double getInitialCrackShearStiffness(HashMap<Object, Object> cv) {
		return (Double) cv.get(CohesiveCrackConstModel.INITIAL_CRACK_SHEAR_STIFFNESS);
	}

	/** {@inheritDoc} */
	@Override
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> vm) {
		previous.put(CohesiveCrackConstModel.COHESIVE_CRACK_DISPLACEMENTS, vm.get(CohesiveCrackConstModel.COHESIVE_CRACK_DISPLACEMENTS));
		previous.put(CohesiveCrackConstModel.KAPA, vm.get(CohesiveCrackConstModel.KAPA));
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfPreviousVariables() {
		return 2;
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfVariables() {
		return 3;
	}

	/** {@inheritDoc} */
	@Override
	public void check(AnalysisModel am) throws AnalysisModelNotValid {
		if (!(am instanceof PlaneStrain || am instanceof PlaneStress)) {
			throw new AnalysisModelNotValid(this.getLabel() + " and " + am.getLabel());
		}
	}

	/** {@inheritDoc} */
	@Override
	public void check(Material mat) throws MaterialNotValid {
		if (!(mat instanceof ConcreteCohesiveCrack)) {
			throw new MaterialNotValid(this.getLabel() + " and " + mat.getClass());
		}
	}

	/** {@inheritDoc} */
	@Override
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
		try {
			this.check(am);
			this.check(mat);
		} catch (AnalysisModelNotValid e) {
			e.printStackTrace();
		} catch (MaterialNotValid e) {
			e.printStackTrace();
		}
		previous.put(CohesiveCrackConstModel.COHESIVE_CRACK_DISPLACEMENTS, new IVector(2));
		previous.put(CohesiveCrackConstModel.KAPA, new Double(0.0));
		previous.put(CohesiveCrackConstModel.ISLOADING, new Boolean(true));
		cv.put(CohesiveCrackConstModel.COHESIVE_CRACK_DISPLACEMENTS, new IVector(2));
		cv.put(CohesiveCrackConstModel.KAPA, new Double(0.0));
		cv.put(CohesiveCrackConstModel.INITIAL_CRACK_SHEAR_STIFFNESS, ((ConcreteCohesiveCrack) mat).getMaterialValues(CohesiveCrackConstModel.INITIAL_CRACK_SHEAR_STIFFNESS));
		cv.put(CohesiveCrackConstModel.ISLOADING, new Boolean(true));
	}

}
