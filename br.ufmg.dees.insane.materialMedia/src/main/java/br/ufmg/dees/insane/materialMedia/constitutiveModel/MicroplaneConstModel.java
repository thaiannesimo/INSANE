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
import br.ufmg.dees.insane.continuousPointModel.PlaneStressPoint;
import br.ufmg.dees.insane.materialMedia.material.Kuhl;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.materialPoint.MicroplaneMaterialPoint;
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

	/** The radius of the sphere.*/
	double radius;

	/** Represents one microplane this constitutive model.*/
	public static final String MICROPLANE = "MICROPLANE";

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
		this.check(am,mat);
		IMatrix Ct = new IMatrix(am.getNumberOfInternalVariables(), am.getNumberOfInternalVariables());
		Ct.setZero();
		IMatrix aux = new IMatrix(6,6);
		IMatrix aux2 = ((MicroplaneMaterialPoint)(hm.get(MicroplaneConstModel.MICROPLANE))).getV().toMatrix().kroneckerProduct(((MicroplaneMaterialPoint)(hm.get(MicroplaneConstModel.MICROPLANE))).getV().toMatrix());
		IMatrix aux3 = ((MicroplaneMaterialPoint)(hm.get(MicroplaneConstModel.MICROPLANE))).getD().toMatrix().kroneckerProduct(((MicroplaneMaterialPoint)(hm.get(MicroplaneConstModel.MICROPLANE))).getD().toMatrix());
		aux2.scale((1.0 - (Double)hm.get(MicroplaneConstModel.VOLUMETRIC_DAMAGE) * this.getEvo(mat)));
		aux3.scale((1.0 - (Double)hm.get(MicroplaneConstModel.DEVIATORIC_DAMAGE) * this.getEdo(mat)));
		aux.add(aux2,aux3);
		return Ct;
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
		IVector stress = new IVector(am.getNumberOfDualInternalVariables());
		IVector aux = new IVector(6);
		double volStress = 0.0;
		double devStress = 0.0;
		IVector shearStress = new IVector(3);
		double dv = ((Double)previous.get(MicroplaneConstModel.VOLUMETRIC_DAMAGE));	// verificar no debug se o valor está correto
		double dd = ((Double)previous.get(MicroplaneConstModel.DEVIATORIC_DAMAGE));	// estou em duvidas se utilizo o mapa do previous ou o do cv
		double dt = ((Double)previous.get(MicroplaneConstModel.SHEAR_DAMAGE));	// do jeito que está estou atualizando d e k de passo em passo
		double kv = ((Double)previous.get(MicroplaneConstModel.VOL_DAMAGE_MULTIPLIER));
		double kd = ((Double)previous.get(MicroplaneConstModel.DEV_DAMAGE_MULTIPLIER));	
		double kt = ((Double)previous.get(MicroplaneConstModel.SHEAR_DAMAGE_MULTIPLIER));	
		this.volEnergy(this.getVolDef(et, am, mat), mat, cv);
		this.devEnergy(this.getDevDef(et, am, mat, cv), mat, cv);
		this.tanEnergy(this.getTanDef(et, am, mat, cv), mat, cv);
		double fv = this.volLoadFunction(((Double)cv.get(MicroplaneConstModel.VOL_ENERGY)),this.getVolDef(et, am, mat), mat, dv);
		double fd = this.devLoadFunction(((Double)cv.get(MicroplaneConstModel.DEV_ENERGY)), this.getDevDef(et, am, mat, cv), mat, dd);
		double fs = this.shearLoadFunction(((Double)cv.get(MicroplaneConstModel.SHEAR_ENERGY)), mat, dt);
		if(fv > this.MD_TOL){
			if (((Double)cv.get(MicroplaneConstModel.VOL_ENERGY)) > kv) 
				cv.put(MicroplaneConstModel.VOL_DAMAGE_MULTIPLIER, ((Double)cv.get(MicroplaneConstModel.VOL_ENERGY)));
			else cv.put(MicroplaneConstModel.VOL_DAMAGE_MULTIPLIER,kv);
			dv = this.volDamage(((Double)cv.get(MicroplaneConstModel.VOL_DAMAGE_MULTIPLIER)), this.getVolDef(et, am, mat), mat);        		
		}
		volStress = (1.0 - dv) * this.getEvo(mat) * this.getVolDef(et, am, mat);
		cv.put(MicroplaneConstModel.VOLUMETRIC_DAMAGE, dv);
		if(fd > this.MD_TOL){ 
			if (((Double)cv.get(MicroplaneConstModel.DEV_ENERGY)) > kd) 
				cv.put(MicroplaneConstModel.DEV_DAMAGE_MULTIPLIER, ((Double)cv.get(MicroplaneConstModel.DEV_ENERGY)));
			else cv.put(MicroplaneConstModel.DEV_DAMAGE_MULTIPLIER,kd);
			dd = this.devDamage(((Double)cv.get(MicroplaneConstModel.DEV_DAMAGE_MULTIPLIER)), this.getDevDef(et, am, mat, cv), mat);        		
		}
		devStress = (1.0 - dd) * this.getEdo(mat) * this.getDevDef(et, am, mat, cv);
		cv.put(MicroplaneConstModel.DEVIATORIC_DAMAGE, dd);
		if(fs > this.MD_TOL){
			if (((Double)cv.get(MicroplaneConstModel.SHEAR_ENERGY)) > kt) 
				cv.put(MicroplaneConstModel.SHEAR_DAMAGE_MULTIPLIER, ((Double)cv.get(MicroplaneConstModel.SHEAR_ENERGY)));
			else cv.put(MicroplaneConstModel.SHEAR_DAMAGE_MULTIPLIER,kt);
			dt = this.tanDamage(((Double)cv.get(MicroplaneConstModel.SHEAR_DAMAGE_MULTIPLIER)), mat);
		}	
		shearStress = this.getEto(mat).mul(this.getTanDef(et, am, mat, cv));
		shearStress.scale(1.0 - dt);        	
		cv.put(MicroplaneConstModel.SHEAR_DAMAGE, dt);
		((MicroplaneMaterialPoint)(cv.get(MicroplaneConstModel.MICROPLANE))).getV().scale(volStress); 
		((MicroplaneMaterialPoint)(cv.get(MicroplaneConstModel.MICROPLANE))).getD().scale(devStress);
		aux.add(((MicroplaneMaterialPoint)(cv.get(MicroplaneConstModel.MICROPLANE))).getV(), ((MicroplaneMaterialPoint)(cv.get(MicroplaneConstModel.MICROPLANE))).getD());
		aux.add(((MicroplaneMaterialPoint)(cv.get(MicroplaneConstModel.MICROPLANE))).getTSimMulStress(shearStress));
		aux.scale((3.0/this.radius)*((MicroplaneMaterialPoint)(cv.get(MicroplaneConstModel.MICROPLANE))).wgt); //duvida
		IVector aux2 = am.reducedVector(aux);
		stress.add(aux2);
		return stress;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#mountCt(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap)
	 */
	public IMatrix mountCt(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) {
		// TODO Auto-generated method stub
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#mountCs(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap)
	 */
	public IMatrix mountCs(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) {
		// TODO Auto-generated method stub
		return null;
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
	/** Returns the volumetric strain this microplane.
	 * @param e A vector representing the material point internal variable.
	 * @param am The analysis model of the constitutiveModel owner.
	 * @param mat The material of the constitutiveModel owner. 
	 * @return The volumetric strain this microplane.
	 */
	public double getVolDef(IVector e, ContinuousPointModel am, Material mat ){
		IMatrix def = am.getInternalVariablesTensor(e, mat.getPs());
		return (def.getElement(0,0)+ def.getElement(1,1)+ def.getElement(2,2))/3.0;   	
	}

	/** Returns the deviatoric strain this microplane.
	 * @param e A vector representing the material point internal variable.
	 * @param am The analysis model of the constitutiveModel owner.
	 * @param mat The material of the constitutiveModel owner. 
	 * @return The deviatoric strain this microplane.
	 */
	public double getDevDef(IVector e, ContinuousPointModel am, Material mat, HashMap<Object, Object> mp ){
		IMatrix def = am.getInternalVariablesTensor(e, mat.getPs());
		double dn  =   def.getElement(0,0)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n1*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n1  +   def.getElement(0,1)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n1*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n2  +   def.getElement(0,2)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n1*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n3  +
		def.getElement(1,0)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n2*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n1  +   def.getElement(1,1)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n2*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n2  +   def.getElement(1,2)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n2*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n3  +
		def.getElement(2,0)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n3*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n1  + def.getElement(2,1)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n3*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n2  + def.getElement(2,2)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n3*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n3;
		return (dn - this.getVolDef(e, am, mat));    	
	}

	/** Returns the tangential strain vector this microplane.
	 * @param e A vector representing the material point internal variable.
	 * @param am The analysis model of the constitutiveModel owner.
	 * @param mat The material of the constitutiveModel owner. 
	 * @return The tangential strain vector this microplane.
	 */
	public IVector getTanDef(IVector e, ContinuousPointModel am, Material mat, HashMap<Object, Object> mp ){
		IVector TanDef = new IVector(3);
		IMatrix def = am.getInternalVariablesTensor(e, mat.getPs());
		double dn  =   def.getElement(0,0)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n1*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n1  +   def.getElement(0,1)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n1*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n2  +   def.getElement(0,2)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n1*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n3  +
		def.getElement(1,0)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n2*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n1  +   def.getElement(1,1)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n2*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n2  +   def.getElement(1,2)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n2*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n3  +
		def.getElement(2,0)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n3*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n1  + def.getElement(2,1)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n3*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n2  + def.getElement(2,2)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n3*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n3;
		TanDef.setElement(0, (def.getElement(0,0)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n1  +   def.getElement(0,1)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n2  +   def.getElement(0,2)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n3)-dn*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n1); 
		TanDef.setElement(1, (def.getElement(1,0)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n1  +   def.getElement(1,1)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n2  +   def.getElement(1,2)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n3)-dn*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n2);
		TanDef.setElement(2, (def.getElement(2,0)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n1  + def.getElement(2,1)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n2  + def.getElement(2,2)*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n3)-dn*((MicroplaneMaterialPoint)(mp.get(MicroplaneConstModel.MICROPLANE))).n3);
		return TanDef;    	
	}

	/** 
	 * Returns the initial volumetric elasticity module.
	 * @return the initial volumetric elasticity module.
	 */
	public abstract double getEvo(Material mat);

	/** 
	 * Returns the initial deviatoric elasticity module.
	 * @return the initial deviatoric elasticity module.
	 */
	public abstract double getEdo(Material mat);

	/** 
	 * Returns the initial tangential elasticity module.
	 * @return the initial tangential elasticity module.
	 */
	public abstract IMatrix getEto(Material mat);

	/** 
	 * Returns the partial derivative of the volumetric damage loading function w.r.t. their history parameters. 
	 * @return The partial derivative of the volumetric damage loading function w.r.t. their history parameters.
	 */
	public abstract double volDamageGrad(double ev, Material mat);

	/** 
	 * Returns the partial derivative of the deviatoric damage loading function w.r.t. their history parameters. 
	 * @return The partial derivative of the deviatoric damage loading function w.r.t. their history parameters.
	 */
	public abstract double devDamageGrad(double ed, Material mat);

	/** 
	 * Returns the partial derivative of the shear damage loading function w.r.t. their history parameters. 
	 * @return The partial derivative of the shear damage loading function w.r.t. their history parameters.
	 */
	public abstract double shearDamageGrad(double es, Material mat);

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

	/** 
	 * Returns the volumetric damage. 
	 * @return The volumetric damage.
	 */
	public abstract double volDamage(double var, double ev, Material mat);
	/** 
	 * Returns the deviatoric damage. 
	 * @return The deviatoric damage.
	 */
	public abstract double devDamage(double var, double ed, Material mat);
	/** 
	 * Returns the shear damage. 
	 * @return The shear damage.
	 */
	public abstract double tanDamage(double var, Material mat);
	/** 
	 * Returns the volumetric strain energy. 
	 * @return The volumetric strain energy.
	 */
	public abstract void volEnergy(double ev, Material mat, HashMap<Object, Object> cv);
	/** 
	 * Returns the deviatoric strain energy. 
	 * @return The deviatoric strain energy.
	 */
	public abstract void devEnergy(double ed, Material mat, HashMap<Object, Object> mp);
	/** 
	 * Returns the shear strain energy. 
	 * @return The shear strain energy.
	 */
	public abstract void tanEnergy(IVector es, Material mat, HashMap<Object, Object> mp);


}