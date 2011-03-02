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

import java.text.DecimalFormat;
import java.util.HashMap;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.Axisymmetric;
import br.ufmg.dees.insane.analysisModel.Line_1D;
import br.ufmg.dees.insane.analysisModel.Line_2D;
import br.ufmg.dees.insane.analysisModel.Line_3D;
import br.ufmg.dees.insane.analysisModel.PlaneStrain;
import br.ufmg.dees.insane.analysisModel.PlaneStress;
import br.ufmg.dees.insane.analysisModel.Solid;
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
	 * The local displacements associated with cohesive crack surfaces separation and used in
	 * physically nonlinear analysis.
	 */
	public static final String COHESIVE_CRACK_DISPLACEMENTS = "COHESIVE_CRACK_DISPLACEMENTS";

	/**
	 * The maximum normal displacement associated with cohesive crack surfaces separation attained.
	 */
	public static final String KAPA = "KAPA";

	public static final String PROVIDED_KAPA = "PROVIDED_KAPA";

	public static final String PREVIOUS_KAPA = "PREVIOUS_KAPA";

	public static final String ISLOADING = "ISLOADING";

	public static final String ISUNLOADING = "ISUNLOADING";

	public static final String ISCLOSED = "ISCLOSED";

	public static final String HAVECHANGED = "HAVECHANGED";

	public static final String INDEX_KAPA = "INDEX_KAPA";

	public static final String MATERIAL = "MATERIAL";

	/**
	 * The initial crack shear stifness used in this constitutive model.
	 */
	public static final String INITIAL_CRACK_SHEAR_STIFFNESS = "INITIAL_CRACK_SHEAR_STIFFNESS";

	/*
	 * (non-Javadoc)
	 * 
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.CrackingConstModel#getLabel()
	 */
	@Override
	public String getLabel() {
		// TODO Auto-generated method stub
		return "CohesiveCrackConstModel";
	}

	/**
	 * 
	 */
	public CohesiveCrackConstModel() {
		super();
		// TODO Auto-generated constructor stub
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#mountC(br.ufmg.dees
	 * .insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material,
	 * java.util.HashMap)
	 */
	public IMatrix mountC(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		// TODO Auto-generated method stub
		if ((Boolean) cv.get(this.ISLOADING)) {
			return this.mountCt(e, am, mat, cv);
		} else if ((Boolean) cv.get(this.ISUNLOADING)) {
			return this.mountCs(am, mat, cv);
		} else if ((Boolean) cv.get(this.ISCLOSED)) {
			return this.mountCelastic(am, mat, cv);
		} else {
			return null;
		}
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#mountCt(br.ufmg.dees
	 * .insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material,
	 * java.util.HashMap)
	 */
	public IMatrix mountCt(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		// TODO Auto-generated method stub
		IMatrix T = new IMatrix(2, 2);
		T.setZero();
		double G_f = ((ConcreteCohesiveCrack) mat).getMaterialValues("FRACTURE_ENERGY");
		double f_t = ((ConcreteCohesiveCrack) mat).getMaterialValues("TENSILE_STRENGTH");
		double kapa = this.getKapa(cv);
		double d_init = this.getInitialCrackShearStiffness(cv);
		double t11 = -(Math.pow(f_t, 2.0) / G_f) * Math.exp(-(f_t / G_f) * kapa);
		double t22 = d_init;
		T.setElement(0, 0, t11);
		T.setElement(1, 1, t22);

		return T;
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#mountCs(br.ufmg.dees
	 * .insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material,
	 * java.util.HashMap)
	 */
	public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		// TODO Auto-generated method stub
		IMatrix T = new IMatrix(2, 2);
		T.setZero();
		double G_f = ((ConcreteCohesiveCrack) mat).getMaterialValues("FRACTURE_ENERGY");
		double f_t = ((ConcreteCohesiveCrack) mat).getMaterialValues("TENSILE_STRENGTH");
		double kapa = this.getKapa(cv);
		double d_init = this.getInitialCrackShearStiffness(cv);
		double t11 = (f_t / kapa) * Math.exp((-f_t / G_f) * kapa);
		double t22 = d_init;
		T.setElement(0, 0, t11);
		T.setElement(1, 1, t22);
		return T;
	}

	public IMatrix mountCelastic(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		// TODO Auto-generated method stub
		IMatrix T = new IMatrix(2, 2);
		T.setZero();
		double a = Double.MAX_VALUE;
		T.setElement(0, 0, a);
		T.setElement(1, 1, a);
		return T;
	}

	public IMatrix mountCglobalsecant(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		return null;
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#mountC(br.ufmg.dees
	 * .insane.continuousPointModel.ContinuousPointModel,
	 * br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap)
	 */
	public IMatrix mountC(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) {
		// TODO Auto-generated method stub
		return null;
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#mountCt(br.ufmg.dees
	 * .insane.continuousPointModel.ContinuousPointModel,
	 * br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap)
	 */
	public IMatrix mountCt(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) {
		// TODO Auto-generated method stub
		return null;
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#mountCs(br.ufmg.dees
	 * .insane.continuousPointModel.ContinuousPointModel,
	 * br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap)
	 */
	public IMatrix mountCs(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) {
		// TODO Auto-generated method stub
		return null;
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#
	 * mountDualInternalVariableVector(br.ufmg.dees.insane.util.IVector,
	 * br.ufmg.dees.insane.continuousPointModel.ContinuousPointModel,
	 * br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap)
	 */
	public IVector mountDualInternalVariableVector(IVector e, ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) {
		// TODO Auto-generated method stub
		return null;
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.CrackingConstModel#
	 * mountDualInternalVariableVector(br.ufmg.dees.insane.util.IVector,
	 * br.ufmg.dees.insane.analysisModel.AnalysisModel,
	 * br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 */
	@Override
	public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> pr) {
		// TODO Auto-generated method stub
		IVector t = new IVector(2);
		t.zero();

		double G_f = ((ConcreteCohesiveCrack) mat).getMaterialValues("FRACTURE_ENERGY");
		double f_t = ((ConcreteCohesiveCrack) mat).getMaterialValues("TENSILE_STRENGTH");
		double d_init = this.getInitialCrackShearStiffness(cv);
		double t11 = 0.0;
		double t22 = 0.0;

		double providedKapa = e.getElement(0);
		double previousKapa = this.getPreviousKapa(cv);

		double function = providedKapa - previousKapa;

		if (providedKapa >= 0 && function > 0)
			this.setKapa(providedKapa, cv);

		t11 = (f_t) * Math.exp(-(f_t / G_f) * this.getKapa(cv));
		t22 = d_init;

		// //////////////////////////////////////////////////////////////////
		DecimalFormat exp = new DecimalFormat("0.00E00");
		String result = "";
		result += " PROV ";
		result += exp.format(providedKapa);
		result += " PREV ";
		result += exp.format(previousKapa);
		result += " KAPA ";
		result += exp.format(this.getKapa(cv));
		System.out.print(result);
		// //////////////////////////////////////////////////////////////////

		t.setElement(0, t11);
		t.setElement(1, t22);

		return t;
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#check(br.ufmg.dees.
	 * insane.continuousPointModel.ContinuousPointModel)
	 */
	public void check(ContinuousPointModel am) throws ContinuousPointModelNotValid {
		// TODO Auto-generated method stub

	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#init(java.util.HashMap,
	 * java.util.HashMap, br.ufmg.dees.insane.continuousPointModel.ContinuousPointModel,
	 * br.ufmg.dees.insane.materialMedia.material.Material)
	 */
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, ContinuousPointModel am, Material mat) {
		// TODO Auto-generated method stub
	}

	/**
	 * Gets the value of load function associated with load increment. If load is increased this
	 * value is positive indicating that crack surfaces are moving apart. If load is decreased this
	 * value is negative indicating that crack surfaces are moving close.
	 * @param cv The provided constitutive variables Map.
	 * @return The value of load function associated with load increment.
	 */
	public void setLoadFunction(IVector e, HashMap<Object, Object> cv) {
		double providedKapa = e.getElement(0);
		double kapa = this.getKapa(cv);

		double testHistoryKapa = providedKapa - kapa;

		if (testHistoryKapa >= 0)
			this.setKapa(providedKapa, cv);

		double loadingFunction = providedKapa - this.getKapa(cv);

		if (loadingFunction >= 0) {
			cv.put(this.ISLOADING, new Boolean(true));
			cv.put(this.ISUNLOADING, new Boolean(false));
			cv.put(this.ISCLOSED, new Boolean(false));
		} else if (loadingFunction < 0) {
			cv.put(this.ISLOADING, new Boolean(false));
			cv.put(this.ISUNLOADING, new Boolean(true));
			cv.put(this.ISCLOSED, new Boolean(false));
		}
		if (providedKapa < 0) {
			cv.put(this.ISCLOSED, new Boolean(true));
		}
	}

	/**
	 * Sets the provided local displacements associated with cohesive crack surfaces separation in
	 * provided cv Map.
	 * @param cohesiveCrackDisplacements The provided cohesive crack displacements
	 * @param cv The provided constitutive variables Map.
	 */
	public void setCohesiveCrackDisplacements(IVector cohesiveCrackDisplacements, HashMap<Object, Object> cv) {
		cv.put(this.COHESIVE_CRACK_DISPLACEMENTS, cohesiveCrackDisplacements);
	}

	/**
	 * Gets the local displacements associated with cohesive crack surfaces separation.
	 * @param cv The provided constitutive variables Map.
	 * @return The local displacements associated with cohesive crack surfaces separation.
	 */
	public IVector getCohesiveCrackDisplacements(HashMap<Object, Object> cv) {
		return (IVector) cv.get(this.COHESIVE_CRACK_DISPLACEMENTS);
	}

	/**
	 * Sets the maximum normal displacement associated with cohesive crack surfaces separation in
	 * provided cv Map.
	 * @param kapa The provided maximum value of normal crack displacement.
	 * @param cv The provided constitutive variables Map.
	 */
	@SuppressWarnings({ "unchecked", "rawtypes" })
	public void setKapa(double kapa, HashMap cv) {
		cv.put(this.KAPA, kapa);
	}

	/**
	 * Gets the maximum normal displacement associated with cohesive crack surfaces separation.
	 * @param cv The provided constitutive variables Map.
	 * @return The normal displacement associated with cohesive crack surfaces separation.
	 */
	public double getKapa(HashMap<Object, Object> cv) {
		return (Double) cv.get(this.KAPA);
	}

	/**
	 * Sets the external normal displacement associated with cohesive crack surfaces separation in
	 * provided cv Map.
	 * @param providedKapa The provided external value of normal crack displacement.
	 * @param cv The provided constitutive variables Map.
	 */
	@SuppressWarnings({ "unchecked", "rawtypes" })
	public void setProvidedKapa(double providedKapa, HashMap cv) {
		cv.put(this.PROVIDED_KAPA, providedKapa);
	}

	/**
	 * Gets the external normal displacement associated with cohesive crack surfaces separation.
	 * @param cv The provided constitutive variables Map.
	 * @return The external provided displacement associated with cohesive crack surfaces
	 *         separation.
	 */
	public double getProvidedKapa(HashMap<Object, Object> cv) {
		return (Double) cv.get(this.PROVIDED_KAPA);
	}

	/**
	 * Sets the external normal displacement associated with cohesive crack surfaces separation in
	 * provided cv Map.
	 * @param previousKapa The provided external value of normal crack displacement.
	 * @param cv The provided constitutive variables Map.
	 */
	public void setPreviousKapa(double previousKapa, HashMap<Object, Object> cv) {
		cv.put(this.PREVIOUS_KAPA, previousKapa);
	}

	/**
	 * Gets the external normal displacement associated with cohesive crack surfaces separation.
	 * @param cv The provided constitutive variables Map.
	 * @return The external provided displacement associated with cohesive crack surfaces
	 *         separation.
	 */
	public double getPreviousKapa(HashMap<Object, Object> cv) {
		return (Double) cv.get(this.PREVIOUS_KAPA);
	}

	/**
	 * Sets the initial crack shear stiffness in provided cv Map.
	 * @param d_init The provided initial crack shear stiffness.
	 * @param cv The provided constitutive variables Map.
	 */
	@SuppressWarnings({ "unchecked", "rawtypes" })
	public void setInitialCrackShearStiffness(double d_init, HashMap cv) {
		cv.put(this.INITIAL_CRACK_SHEAR_STIFFNESS, d_init);
	}

	/**
	 * Gets the the initial crack shear stiffness.
	 * @param cv The provided constitutive variables Map.
	 * @return The initial crack shear stiffness.
	 */
	public double getInitialCrackShearStiffness(HashMap<Object, Object> cv) {
		return (Double) cv.get(this.INITIAL_CRACK_SHEAR_STIFFNESS);
	}

	/**
	 * 
	 * @param cv
	 * @return
	 */
	public int getIndexKapa(HashMap<Object, Object> cv) {
		return (Integer) cv.get(this.INDEX_KAPA);
	}

	/**
	 * 
	 * @param index
	 * @param cv
	 */
	@SuppressWarnings({ "unchecked", "rawtypes" })
	public void setIndexKapa(int index, HashMap cv) {
		cv.put(this.INDEX_KAPA, index);
	}

	public ConcreteCohesiveCrack getMaterial(HashMap<Object, Object> cv) {
		return (ConcreteCohesiveCrack) cv.get(this.MATERIAL);
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * br.ufmg.dees.insane.materialMedia.constitutiveModel.CrackingConstModel#update(java.util.HashMap
	 * , java.util.HashMap)
	 */
	@SuppressWarnings({ "unchecked", "rawtypes" })
	public void update(HashMap previous, HashMap vm) {
		double currentKapa = this.getKapa(vm);
		this.setPreviousKapa(currentKapa, vm);
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.CrackingConstModel#
	 * getNumberOfPreviousVariables()
	 */
	@Override
	public int getNumberOfPreviousVariables() {
		// TODO Auto-generated method stub
		return 3;
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * br.ufmg.dees.insane.materialMedia.constitutiveModel.CrackingConstModel#getNumberOfVariables()
	 */
	@Override
	public int getNumberOfVariables() {
		// TODO Auto-generated method stub
		return 5;
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * br.ufmg.dees.insane.materialMedia.constitutiveModel.CrackingConstModel#check(br.ufmg.dees
	 * .insane.analysisModel.AnalysisModel)
	 */
	@Override
	public void check(AnalysisModel am) throws AnalysisModelNotValid {
		// TODO Auto-generated method stub
		if (!(am instanceof PlaneStrain || am instanceof PlaneStress)) {
			throw new AnalysisModelNotValid(this.getLabel() + " and " + am.getLabel());
		}
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * br.ufmg.dees.insane.materialMedia.constitutiveModel.CrackingConstModel#check(br.ufmg.dees
	 * .insane.materialMedia.material.Material)
	 */
	@Override
	public void check(Material mat) throws MaterialNotValid {
		// TODO Auto-generated method stub
		if (!(mat instanceof ConcreteCohesiveCrack)) {
			throw new MaterialNotValid(this.getLabel() + " and " + mat.getClass());
		}
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * br.ufmg.dees.insane.materialMedia.constitutiveModel.CrackingConstModel#init(java.util.HashMap
	 * , java.util.HashMap, br.ufmg.dees.insane.analysisModel.AnalysisModel,
	 * br.ufmg.dees.insane.materialMedia.material.Material)
	 */
	@SuppressWarnings({ "unchecked", "rawtypes" })
	public void init(HashMap previous, HashMap cv, AnalysisModel am, Material mat) {
		// TODO Auto-generated method stub
		try {
			this.check(am);
			this.check(mat);
		} catch (AnalysisModelNotValid e) {
			e.printStackTrace();
		} catch (MaterialNotValid e) {
			e.printStackTrace();
		}
		previous.put(this.COHESIVE_CRACK_DISPLACEMENTS, new IVector(2));
		previous.put(this.KAPA, new Double(0));
		previous.put(this.ISLOADING, new Boolean(true));
		previous.put(this.ISUNLOADING, new Boolean(false));
		previous.put(this.ISCLOSED, new Boolean(false));
		previous.put(this.HAVECHANGED, new Integer(0));
		cv.put(this.COHESIVE_CRACK_DISPLACEMENTS, new IVector(2));
		cv.put(this.KAPA, new Double(0));
		cv.put(this.PROVIDED_KAPA, new Double(0));
		cv.put(this.PREVIOUS_KAPA, new Double(-1.0e15));
		cv.put(this.INITIAL_CRACK_SHEAR_STIFFNESS, ((ConcreteCohesiveCrack) mat).getMaterialValues(this.INITIAL_CRACK_SHEAR_STIFFNESS));
		cv.put(this.ISLOADING, new Boolean(true));
		cv.put(this.ISUNLOADING, new Boolean(false));
		cv.put(this.ISCLOSED, new Boolean(false));
		cv.put(this.HAVECHANGED, new Integer(0));
	}

	@Override
	public boolean isCombinable(AnalysisModel a) {
		if (a instanceof PlaneStrain || a instanceof PlaneStress || a instanceof Axisymmetric || a instanceof Line_1D || a instanceof Line_2D || a instanceof Line_3D || a instanceof Solid) {
			return true;
		}
		return false;
	}

}
