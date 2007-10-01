/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2005
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.dees.ufmg.br/insane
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
import br.ufmg.dees.insane.analysisModel.PlaneStrain;
import br.ufmg.dees.insane.analysisModel.PlaneStress;
import br.ufmg.dees.insane.continuousPointModel.ContinuousPointModel;
import br.ufmg.dees.insane.continuousPointModel.MicroplanePointModel;
import br.ufmg.dees.insane.continuousPointModel.PlaneStressPoint;
import br.ufmg.dees.insane.materialMedia.material.Kuhl;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.MicroplaneDamageMaterial;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;

/** A class representing a MicroplaneConstModel
 * @author Jamile Fuina
 * 01/08/2007
 */
public abstract class MicroplaneConstModel implements ConstitutiveModel ,Serializable {

	private static final long serialVersionUID = 1L;

	/** The tolerance used to verify damage.*/ 
	private final double MD_TOL = 1.0e-6; 
	
	/** Represents one microplane this constitutive model.*/
	public static final String MICROPLANE = "MICROPLANE";
	
	/** The strain vector of a microplane.*/
	public static final String STRAINS = "STRAINS";
	
	/** The normal vector of a microplane.*/
	public static final String NORMAL = "NORMAL";

	/** The volumetric damage this microplane constitutive model.*/
	public static final String VOLUMETRIC_DAMAGE = "VOLUMETRIC_DAMAGE";

	/** The deviatoric damage this microplane constitutive model.*/
	public static final String DEVIATORIC_DAMAGE = "DEVIATORIC_DAMAGE";   

	/** The shear damage this microplane constitutive model.*/
	public static final String SHEAR_DAMAGE = "SHEAR_DAMAGE";   

	/** The volumetric damage multiplier that represents the history parameter of the damage loading function.*/
	public static final String VOL_DAMAGE_MULTIPLIER = "VOL_DAMAGE_MULTIPLIER";  

	/** The deviatoric damage multiplier that represents the history parameter of the damage loading function.*/
	public static final String DEV_DAMAGE_MULTIPLIER = "DEV_DAMAGE_MULTIPLIER";

	/** The shear damage multiplier that represents the history parameter of the damage loading function.*/
	public static final String SHEAR_DAMAGE_MULTIPLIER = "SHEAR_DAMAGE_MULTIPLIER"; 

	// VER SE AS VARIÁVEIS ABAIXO PRECISAM ESTAR NO MAPA OU SE PODEM SER VARIÁVEIS LOCAIS DO MÉTODO

	/** The partial derivative of the volumetric damage loading function w.r.t. their history parameters.*/
	public static final String dFdkv = "dFdkv";

	/** The partial derivative of the deviatoric damage loading function w.r.t. their history parameters.*/
	public static final String dFdkd = "dFdkd";

	/** The partial derivative of the shear damage loading function w.r.t. their history parameters.*/
	public static final String dFdkt = "dFdkt";

	/** The volumetric strain energy .*/
	public static final String VOL_ENERGY = "VOL_ENERGY";  

	/** The deviatoric strain energy .*/
	public static final String DEV_ENERGY = "DEV_ENERGY";

	/** The shear strain energy .*/
	public static final String SHEAR_ENERGY = "SHEAR_ENERGY";


	/**Constructs this Constitutive Model.*/    
	public MicroplaneConstModel()
	{	
	}
	
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#mountDualInternalVariableVector(br.ufmg.dees.insane.util.IVector, br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap)
	 */
	public IVector mountDualInternalVariableVector(IVector et, AnalysisModel am, Material mat, HashMap<Object, Object> mp, HashMap<Object, Object> previous) throws Exception {
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#mountCt(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap)
	 */
	public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> hm) throws Exception {
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#mountCs(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap)
	 */
	public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> hm) throws Exception {
		this.check(am,mat);
//		if (Math.abs(((Double)hm.get(this.INC_DAMAGE_MULTIPLIER)).doubleValue()) < this.MD_TOL){
//		return (am.getDualInternalVariableOperator(mat.getPs()));
//		}
		IMatrix Cs = new IMatrix(am.getNumberOfInternalVariables(), am.getNumberOfInternalVariables());
		Cs.setZero();

		return Cs;
	}
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#mountC(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap)
	 */
	public IMatrix mountC(AnalysisModel am, Material mat, HashMap<Object, Object> hm) throws Exception {
		this.check(am,mat);
		return (am.getDualInternalVariableOperator(mat.getPs()));
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#check(br.ufmg.dees.insane.analysisModel.AnalysisModel)
	 */
	public void check(AnalysisModel am) throws AnalysisModelNotValid {
		if (!(am instanceof PlaneStrain ||
				am instanceof PlaneStress)	) {
			throw new AnalysisModelNotValid(this.getLabel()+" and "+am.getLabel());
		}

	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#check(br.ufmg.dees.insane.analysisModel.AnalysisModel)
	 */
	public void check(ContinuousPointModel am) throws ContinuousPointModelNotValid {
		if (!(am instanceof PlaneStressPoint)	) {
			throw new ContinuousPointModelNotValid(this.getLabel()+" and "+am.getLabel());
		}
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#check(br.ufmg.dees.insane.materialMedia.material.Material)
	 */
	public void check(Material mat) throws MaterialNotValid {
		if (!(mat instanceof Kuhl)) {
			throw new MaterialNotValid(this.getLabel()+" and "+mat.getClass());
		}
	} 
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#mountDualInternalVariableVector(br.ufmg.dees.insane.util.IVector, br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap)
	 */
	public IVector mountDualInternalVariableVector(IVector et, ContinuousPointModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		this.check(am,mat);
		IMatrix m = new IMatrix(3,4);
		m.setZero();
		IVector stressMicroplane = new IVector(5);
		double dv = ((Double)previous.get(MicroplaneConstModel.VOLUMETRIC_DAMAGE));	// verificar no debug se o valor está correto
		double dd = ((Double)previous.get(MicroplaneConstModel.DEVIATORIC_DAMAGE));	// estou em duvidas se utilizo o mapa do previous ou o do cv
		double dt = ((Double)previous.get(MicroplaneConstModel.SHEAR_DAMAGE));	// do jeito que está estou atualizando d e k de passo em passo
		double kv = ((Double)previous.get(MicroplaneConstModel.VOL_DAMAGE_MULTIPLIER));
		double kd = ((Double)previous.get(MicroplaneConstModel.DEV_DAMAGE_MULTIPLIER));	
		double kt = ((Double)previous.get(MicroplaneConstModel.SHEAR_DAMAGE_MULTIPLIER));	
		((MicroplaneDamageMaterial)mat).volEnergy(((IVector)cv.get(MicroplaneConstModel.STRAINS)).getElement(0), cv);
		((MicroplaneDamageMaterial)mat).devEnergy(((IVector)cv.get(MicroplaneConstModel.STRAINS)).getElement(1), cv);
		((MicroplaneDamageMaterial)mat).tanEnergy(((IVector)cv.get(MicroplaneConstModel.STRAINS)).getElement(2),((IVector)cv.get(MicroplaneConstModel.STRAINS)).getElement(3),((IVector)cv.get(MicroplaneConstModel.STRAINS)).getElement(4), cv);
		double fv = this.volLoadFunction(((Double)cv.get(MicroplaneConstModel.VOL_ENERGY)),((IVector)cv.get(MicroplaneConstModel.STRAINS)).getElement(0), mat, dv);
		double fd = this.devLoadFunction(((Double)cv.get(MicroplaneConstModel.DEV_ENERGY)), ((IVector)cv.get(MicroplaneConstModel.STRAINS)).getElement(1), mat, dd);
		double fs = this.shearLoadFunction(((Double)cv.get(MicroplaneConstModel.SHEAR_ENERGY)), mat, dt);
		if(fv > this.MD_TOL){
			if (((Double)cv.get(MicroplaneConstModel.VOL_ENERGY)) > kv) 
				cv.put(MicroplaneConstModel.VOL_DAMAGE_MULTIPLIER, ((Double)cv.get(MicroplaneConstModel.VOL_ENERGY)));
			else cv.put(MicroplaneConstModel.VOL_DAMAGE_MULTIPLIER,kv);
		}
		
		if(fd > this.MD_TOL){ 
			if (((Double)cv.get(MicroplaneConstModel.DEV_ENERGY)) > kd) 
				cv.put(MicroplaneConstModel.DEV_DAMAGE_MULTIPLIER, ((Double)cv.get(MicroplaneConstModel.DEV_ENERGY)));
			else cv.put(MicroplaneConstModel.DEV_DAMAGE_MULTIPLIER,kd);
		}
		
		if(fs > this.MD_TOL){
			if (((Double)cv.get(MicroplaneConstModel.SHEAR_ENERGY)) > kt) 
				cv.put(MicroplaneConstModel.SHEAR_DAMAGE_MULTIPLIER, ((Double)cv.get(MicroplaneConstModel.SHEAR_ENERGY)));
			else cv.put(MicroplaneConstModel.SHEAR_DAMAGE_MULTIPLIER,kt);
		}
		m.setElement(0,0,((IVector)cv.get(MicroplaneConstModel.STRAINS)).getElement(0));
		m.setElement(1,0,((IVector)cv.get(MicroplaneConstModel.STRAINS)).getElement(1));
		m.setElement(2,0,((IVector)cv.get(MicroplaneConstModel.STRAINS)).getElement(2));
		m.setElement(2,1,((IVector)cv.get(MicroplaneConstModel.STRAINS)).getElement(3));
		m.setElement(2,2,((IVector)cv.get(MicroplaneConstModel.STRAINS)).getElement(4));
		m.setElement(0,1,((Double)cv.get(MicroplaneConstModel.VOL_DAMAGE_MULTIPLIER)));
		m.setElement(1,1,((Double)cv.get(MicroplaneConstModel.DEV_DAMAGE_MULTIPLIER)));
		m.setElement(2,3,((Double)cv.get(MicroplaneConstModel.SHEAR_DAMAGE_MULTIPLIER)));
		cv.put(MicroplaneConstModel.VOLUMETRIC_DAMAGE, mat.getPs(m).getElement(0,0));
		cv.put(MicroplaneConstModel.DEVIATORIC_DAMAGE, mat.getPs(m).getElement(1,0));
		cv.put(MicroplaneConstModel.SHEAR_DAMAGE, mat.getPs(m).getElement(2,0));
		stressMicroplane = am.getDualInternalVariableOperator(mat.getPs(m)).mul(((IVector)cv.get(MicroplaneConstModel.STRAINS)));
		return stressMicroplane;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#mountCt(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap)
	 */
	public IMatrix mountCt(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv)throws Exception {
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#mountCs(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap)
	 */
	public IMatrix mountCs(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv)throws Exception {
		this.check(am,mat);
		IMatrix Cs = new IMatrix(6,6);
		Cs.setZero();
		IMatrix aux2 = ((MicroplanePointModel)am).getVolInternalVariableOperator().toMatrix().kroneckerProduct(((MicroplanePointModel)am).getVolInternalVariableOperator().toMatrix());
		aux2.scale((1.0 - (Double)cv.get(MicroplaneConstModel.VOLUMETRIC_DAMAGE) * ((MicroplaneDamageMaterial)mat).getEvo()));
		IMatrix aux3 = ((MicroplanePointModel)am).getDevInternalVariableOperator((IVector)cv.get(MicroplaneConstModel.NORMAL)).toMatrix().kroneckerProduct(((MicroplanePointModel)am).getDevInternalVariableOperator((IVector)cv.get(MicroplaneConstModel.NORMAL)).toMatrix());
		aux3.scale((1.0 - (Double)cv.get(MicroplaneConstModel.DEVIATORIC_DAMAGE) * ((MicroplaneDamageMaterial)mat).getEdo()));
		Cs.add(aux2,aux3);
		IMatrix aux4 = this.mulTEtT(am, mat, cv);
		Cs.add(aux4);
		return Cs;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#mountC(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap)
	 */
	public IMatrix mountC(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) {
		// TODO Auto-generated method stub
		return null;
	}
	/** 
	 * Checks the AnalysisModel and Material of the constitutiveModel owner, and throws the exception, if necessary.
	 * @param am The AnalysisModel to check.
	 * @param mat The Material to check.
	 */
	private void check(AnalysisModel am, Material mat) throws Exception{
		try {
			this.check(am);
			this.check(mat);
		} catch (AnalysisModelNotValid e) {
			e.printStackTrace();
			throw new Exception("Error AnalysisModelNotValid: "+e.getLocalizedMessage());
		}catch (MaterialNotValid e) {
			e.printStackTrace();
			throw new Exception("Error MaterialNotValid: "+e.getLocalizedMessage());
		}
	}

	/** 
	 * Checks the ContinuousPointModel and Material of the constitutiveModel owner, and throws the exception, if necessary.
	 * @param am The ContinuousPointModel to check.
	 * @param mat The Material to check.
	 */
	private void check(ContinuousPointModel am, Material mat) throws Exception{
		try {
			this.check(am);
			this.check(mat);
		} catch (ContinuousPointModelNotValid e) {
			e.printStackTrace();
			throw new Exception("Error ContinuousPointModelNotValid: "+e.getLocalizedMessage());
		}catch (MaterialNotValid e) {
			e.printStackTrace();
			throw new Exception("Error MaterialNotValid: "+e.getLocalizedMessage());
		}
	}
	
	/** Returns the result of multiplying the tangential projection tranposed tensor with tangential elasticity tensor modified due to damage with tangential projection tensor(T(transposed).Et.T).
     * @return The result of multiplying the tangential projection tranposed tensor with tangential elasticity tensor modified due to damage with tangential projection tensor(T(transposed).Et.T).
     */
	private IMatrix mulTEtT(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) {
		IMatrix TET = new IMatrix(6,6);
		TET.setZero();
		IMatrix H = ((MicroplaneDamageMaterial)mat).getEto();
		H.scale(1.0 - ((Double)cv.get(MicroplaneConstModel.SHEAR_DAMAGE)));
		TET.setElement(0,0, (H.getElement(0,0)/4.0) * (2.0*((IVector)cv.get(MicroplaneConstModel.NORMAL)).getElement(0) - 2.0*((IVector)cv.get(MicroplaneConstModel.NORMAL)).getElement(0)*((IVector)cv.get(MicroplaneConstModel.NORMAL)).getElement(0)*((IVector)cv.get(MicroplaneConstModel.NORMAL)).getElement(0)) * (2.0*((IVector)cv.get(MicroplaneConstModel.NORMAL)).getElement(0) - 2.0*((IVector)cv.get(MicroplaneConstModel.NORMAL)).getElement(0)*((IVector)cv.get(MicroplaneConstModel.NORMAL)).getElement(0)*((IVector)cv.get(MicroplaneConstModel.NORMAL)).getElement(0)) +
			   	 (H.getElement(1,1)/4.0) * (     - 2.0*((IVector)cv.get(MicroplaneConstModel.NORMAL)).getElement(0)*((IVector)cv.get(MicroplaneConstModel.NORMAL)).getElement(0)*((IVector)cv.get(MicroplaneConstModel.NORMAL)).getElement(1)) * (     - 2.0*((IVector)cv.get(MicroplaneConstModel.NORMAL)).getElement(0)*((IVector)cv.get(MicroplaneConstModel.NORMAL)).getElement(0)*((IVector)cv.get(MicroplaneConstModel.NORMAL)).getElement(1)) +
		    	 (H.getElement(2,2)/4.0) * (     - 2.0*((IVector)cv.get(MicroplaneConstModel.NORMAL)).getElement(0)*((IVector)cv.get(MicroplaneConstModel.NORMAL)).getElement(0)*((IVector)cv.get(MicroplaneConstModel.NORMAL)).getElement(2)) * (     - 2.0*((IVector)cv.get(MicroplaneConstModel.NORMAL)).getElement(0)*((IVector)cv.get(MicroplaneConstModel.NORMAL)).getElement(0)*((IVector)cv.get(MicroplaneConstModel.NORMAL)).getElement(2)) +
			    (H.getElement(0,1)/2.0) * (2.0*((IVector)cv.get(MicroplaneConstModel.NORMAL)).getElement(0) - 2.0*((IVector)cv.get(MicroplaneConstModel.NORMAL)).getElement(0)*((IVector)cv.get(MicroplaneConstModel.NORMAL)).getElement(0)*((IVector)cv.get(MicroplaneConstModel.NORMAL)).getElement(0)) * (     - 2.0*((IVector)cv.get(MicroplaneConstModel.NORMAL)).getElement(0)*((IVector)cv.get(MicroplaneConstModel.NORMAL)).getElement(0)*((IVector)cv.get(MicroplaneConstModel.NORMAL)).getElement(1)) +
		   	 (H.getElement(0,2)/2.0) * (2.0*((IVector)cv.get(MicroplaneConstModel.NORMAL)).getElement(0) - 2.0*((IVector)cv.get(MicroplaneConstModel.NORMAL)).getElement(0)*((IVector)cv.get(MicroplaneConstModel.NORMAL)).getElement(0)*((IVector)cv.get(MicroplaneConstModel.NORMAL)).getElement(0)) * (     - 2.0*((IVector)cv.get(MicroplaneConstModel.NORMAL)).getElement(0)*((IVector)cv.get(MicroplaneConstModel.NORMAL)).getElement(0)*((IVector)cv.get(MicroplaneConstModel.NORMAL)).getElement(2)) +
		    	 (H.getElement(1,2)/2.0) * (     - 2.0*((IVector)cv.get(MicroplaneConstModel.NORMAL)).getElement(0)*((IVector)cv.get(MicroplaneConstModel.NORMAL)).getElement(0)*((IVector)cv.get(MicroplaneConstModel.NORMAL)).getElement(1)) * (     - 2.0*((IVector)cv.get(MicroplaneConstModel.NORMAL)).getElement(0)*((IVector)cv.get(MicroplaneConstModel.NORMAL)).getElement(0)*((IVector)cv.get(MicroplaneConstModel.NORMAL)).getElement(2)));
		// SETAR TODOS OS ELEMENTOS DA MATRIZ TET 
		
		return TET;
	}

	
	/** 
	 * Returns the volumetric damage loading function value. 
	 * @return The volumetric damage loading function value.
	 */
	protected abstract double volLoadFunction(double var, double ev,Material mat, double dv);

	/** 
	 * Returns the deviatoric damage loading function value. 
	 * @return The deviatoric damage loading function value.
	 */
	protected abstract double devLoadFunction(double var, double ed, Material mat, double dd);

	/** 
	 * Returns the shear damage loading function value. 
	 * @return The shear damage loading function value.
	 */
	protected abstract double shearLoadFunction(double var, Material mat, double dt);

	

}