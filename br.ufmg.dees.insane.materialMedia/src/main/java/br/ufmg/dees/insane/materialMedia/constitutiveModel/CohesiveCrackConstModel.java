/*
* INSANE - Interactive Structural Analysis Environment
*
* Copyright (C) 2003-2004
* Universidade Federal de Minas Gerais
* Escola de Engenharia
* Departamento de Engenharia de Estruturas
*
* Author's email : insane@dees.ufmg.br
* Author's Website : http://www.dees.ufmg.br/insane
*
* This program is free software; you can redistribute it and/or
* modify it under the terms of the GNU General Public License
* as published by the Free Software Foundation; either version 2
* of the License, or any later version.
*
* This program is distributed in the hope that it will be useful,
* but WITHOUT ANY WARRANTY; without even the implied warranty of
* MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
* GNU General Public License for more details.
*
* You should have received a copy of the GNU General Public License
* along with this program; if not, write to the Free Software
* Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA 02111-1307, USA.
*
*/
package br.ufmg.dees.insane.materialMedia.constitutiveModel;

import java.util.HashMap;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.PlaneStrain;
import br.ufmg.dees.insane.analysisModel.PlaneStress;
import br.ufmg.dees.insane.continuousPointModel.ContinuousPointModel;
import br.ufmg.dees.insane.materialMedia.material.ConcreteCohesiveCrack;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;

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
    public final String COHESIVE_CRACK_DISPLACEMENTS = "COHESIVE_CRACK_DISPLACEMENTS";
    
    /**
     * The maximum normal displacement associated with cohesive crack surfaces separation attained.
     */
    public final String KAPA = "KAPA";
    
    public final String ISLOADING = "ISLOADING";
    
    /**
     * The initial crack shear stifness used in this constitutive model.
     */
    public final String INITIAL_CRACK_SHEAR_STIFFNESS = "INITIAL_CRACK_SHEAR_STIFFNESS";

	/* (non-Javadoc)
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
	
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#mountC(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap)
	 */
	@Override
	public IMatrix mountC(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		// TODO Auto-generated method stub
		//double loadFunction = this.getLoadFunction(cv);
		if((Boolean)cv.get(this.ISLOADING))
			return this.mountCt(am, mat, cv);
		else
			return this.mountCs(am, mat, cv);
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#mountCt(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap)
	 */
	@Override
	public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		// TODO Auto-generated method stub
		IMatrix T = new IMatrix(2,2);
		T.setZero();
		double G_f = ((ConcreteCohesiveCrack)mat).getMaterialValues("FRACTURE_ENERGY");
		double f_t = ((ConcreteCohesiveCrack)mat).getMaterialValues("TENSILE_STRENGTH");
		double kapa = this.getKapa(cv);
		double d_init = this.getInitialCrackShearStiffness(cv);
		double t11 = -(Math.pow(f_t, 2.0)/G_f)*Math.exp(-(f_t/G_f)*kapa);
		double t22 = d_init;
		T.setElement(0, 0, t11);
		T.setElement(1, 1, t22);
		return T;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#mountCs(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap)
	 */
	@Override
	public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		// TODO Auto-generated method stub
		IMatrix T = new IMatrix(2,2);
		T.setZero();
		double G_f = ((ConcreteCohesiveCrack)mat).getMaterialValues("FRACTURE_ENERGY");
		double f_t = ((ConcreteCohesiveCrack)mat).getMaterialValues("TENSILE_STRENGTH");
		double kapa = this.getKapa(cv);
		double d_init = this.getInitialCrackShearStiffness(cv);
		double t11 = (f_t/kapa)*Math.exp(-(f_t/G_f)*kapa);
		double t22 = d_init;
		T.setElement(0, 0, t11);
		T.setElement(1, 1, t22);
		return T;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#mountC(br.ufmg.dees.insane.continuousPointModel.ContinuousPointModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap)
	 */
	public IMatrix mountC(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) {
		// TODO Auto-generated method stub
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#mountCt(br.ufmg.dees.insane.continuousPointModel.ContinuousPointModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap)
	 */
	public IMatrix mountCt(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) {
		// TODO Auto-generated method stub
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#mountCs(br.ufmg.dees.insane.continuousPointModel.ContinuousPointModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap)
	 */
	public IMatrix mountCs(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) {
		// TODO Auto-generated method stub
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#mountDualInternalVariableVector(br.ufmg.dees.insane.util.IVector, br.ufmg.dees.insane.continuousPointModel.ContinuousPointModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap)
	 */
	public IVector mountDualInternalVariableVector(IVector e,
			ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) {
		// TODO Auto-generated method stub
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.CrackingConstModel#mountDualInternalVariableVector(br.ufmg.dees.insane.util.IVector, br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 */
	@SuppressWarnings("unchecked")
	@Override
	public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap cv, HashMap pr) {
		// TODO Auto-generated method stub
		IVector t = new IVector(2);
		t.zero();
		double G_f = ((ConcreteCohesiveCrack)mat).getMaterialValues("FRACTURE_ENERGY");
		double f_t = ((ConcreteCohesiveCrack)mat).getMaterialValues("TENSILE_STRENGTH");
		double updatedKapa = e.getElement(0);
		double d_init = this.getInitialCrackShearStiffness(cv);
		double t11 = (f_t)*Math.exp(-(f_t/G_f)*updatedKapa);
		double t22 = d_init;
		t.setElement(0, t11);
		t.setElement(1, t22);
		double oldKapa = this.getKapa(cv);
		if(updatedKapa >= oldKapa){
			cv.put(this.ISLOADING, new Boolean(true));
		}
		else{
			cv.put(this.ISLOADING, new Boolean(false));
		}
		cv.put(this.KAPA, updatedKapa);
		cv.put(this.COHESIVE_CRACK_DISPLACEMENTS, e);
		return t;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#check(br.ufmg.dees.insane.continuousPointModel.ContinuousPointModel)
	 */
	public void check(ContinuousPointModel am)
			throws ContinuousPointModelNotValid {
		// TODO Auto-generated method stub

	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#init(java.util.HashMap, java.util.HashMap, br.ufmg.dees.insane.continuousPointModel.ContinuousPointModel, br.ufmg.dees.insane.materialMedia.material.Material)
	 */
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, ContinuousPointModel am,
			Material mat) {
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
	public double getLoadFunction(HashMap<Object, Object> cv){
		double normalCrackDisplacement = this.getCohesiveCrackDisplacements(cv).getElement(0);
		double kapa = this.getKapa(cv);
		double loadFunction = normalCrackDisplacement - kapa;
		if(loadFunction >= 0)
			this.setKapa(loadFunction, cv);
    	return loadFunction;
    }
	
	/**
	 * Sets the provided local displacements associated with 
	 * cohesive crack surfaces separation in provided cv Map.
	 * @param cohesiveCrackDisplacements The provided cohesive crack displacements
	 * @param cv The provided constitutive variables Map.
	 */
	@SuppressWarnings("unchecked")
	public void setCohesiveCrackDisplacements(IVector cohesiveCrackDisplacements, HashMap cv){
		cv.put(this.COHESIVE_CRACK_DISPLACEMENTS, cohesiveCrackDisplacements);
	}
	
	/**
	 * Gets the local displacements associated with 
	 * cohesive crack surfaces separation.
	 * @param cv The provided constitutive variables Map.
	 * @return The local displacements associated with 
	 * cohesive crack surfaces separation.
	 */
	public IVector getCohesiveCrackDisplacements(HashMap<Object, Object> cv){
		return (IVector) cv.get(this.COHESIVE_CRACK_DISPLACEMENTS);
	}
	
	/**
	 * Sets the maximum normal displacement associated with 
	 * cohesive crack surfaces separation in provided cv Map.
	 * @param kapa The provided maximum value of normal
	 * crack displacement.
	 * @param cv The provided constitutive variables Map.
	 */
	@SuppressWarnings("unchecked")
	public void setKapa(double kapa, HashMap cv){
		cv.put(this.KAPA, kapa);
	}
	
	/**
	 * Gets the maximum normal displacement associated with 
	 * cohesive crack surfaces separation.
	 * @param cv The provided constitutive variables Map.
	 * @return The normal displacement associated with 
	 * cohesive crack surfaces separation.
	 */
	public double getKapa(HashMap<Object, Object> cv){
		return (Double) cv.get(this.KAPA);
	}
	
	/**
	 * Sets the initial crack shear stiffness in provided cv Map.
	 * @param d_init The provided initial crack shear stiffness.
	 * @param cv The provided constitutive variables Map.
	 */
	@SuppressWarnings("unchecked")
	public void setInitialCrackShearStiffness(double d_init, HashMap cv){
		cv.put(this.INITIAL_CRACK_SHEAR_STIFFNESS, d_init);
	}
	
	/**
	 * Gets the the initial crack shear stiffness.
	 * @param cv The provided constitutive variables Map.
	 * @return The initial crack shear stiffness. 
	 */
	public double getInitialCrackShearStiffness(HashMap<Object, Object> cv){
		return (Double) cv.get(this.INITIAL_CRACK_SHEAR_STIFFNESS);
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.CrackingConstModel#update(java.util.HashMap, java.util.HashMap)
	 */
	@SuppressWarnings("unchecked")
	@Override
	public void update(HashMap previous, HashMap vm) {
		previous.put(this.COHESIVE_CRACK_DISPLACEMENTS, vm.get(this.COHESIVE_CRACK_DISPLACEMENTS));
		previous.put(this.KAPA, vm.get(this.KAPA));
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.CrackingConstModel#getNumberOfPreviousVariables()
	 */
	@Override
	public int getNumberOfPreviousVariables() {
		// TODO Auto-generated method stub
		return 2;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.CrackingConstModel#getNumberOfVariables()
	 */
	@Override
	public int getNumberOfVariables() {
		// TODO Auto-generated method stub
		return 3;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.CrackingConstModel#check(br.ufmg.dees.insane.analysisModel.AnalysisModel)
	 */
	@Override
	public void check(AnalysisModel am) throws AnalysisModelNotValid {
		// TODO Auto-generated method stub
		if (!(am instanceof PlaneStrain ||
	        	am instanceof PlaneStress)	) {
	            throw new AnalysisModelNotValid(this.getLabel()+" and "+am.getLabel());
	        }
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.CrackingConstModel#check(br.ufmg.dees.insane.materialMedia.material.Material)
	 */
	@Override
	public void check(Material mat) throws MaterialNotValid {
		// TODO Auto-generated method stub
		if (!(mat instanceof ConcreteCohesiveCrack)) {
            throw new MaterialNotValid(this.getLabel()+" and "+mat.getClass());
        }
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.CrackingConstModel#init(java.util.HashMap, java.util.HashMap, br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material)
	 */
	@SuppressWarnings("unchecked")
	@Override
	public void init(HashMap previous, HashMap cv, AnalysisModel am, Material mat) {
		// TODO Auto-generated method stub
		try {
			this.check(am);
			this.check(mat);
		} catch (AnalysisModelNotValid e) {
			e.printStackTrace();
		}catch (MaterialNotValid e) {
			e.printStackTrace();
		}
		previous.put(this.COHESIVE_CRACK_DISPLACEMENTS, new IVector(2));
		previous.put(this.KAPA, new Double(0.0));
		previous.put(this.ISLOADING, new Boolean(true));
		cv.put(this.COHESIVE_CRACK_DISPLACEMENTS, new IVector(2));
		cv.put(this.KAPA, new Double(0.0));
		cv.put(this.INITIAL_CRACK_SHEAR_STIFFNESS, ((ConcreteCohesiveCrack)mat).getMaterialValues(this.INITIAL_CRACK_SHEAR_STIFFNESS));
		cv.put(this.ISLOADING, new Boolean(true));
	}

}
