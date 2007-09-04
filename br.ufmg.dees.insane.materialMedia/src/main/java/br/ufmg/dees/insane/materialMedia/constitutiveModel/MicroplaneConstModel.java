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
import br.ufmg.dees.insane.materialMedia.material.Kuhl;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;

/** A class representing a MicroplaneConstModel
 * @author Jamile Fuina
 * 01/08/2007
 */
public abstract class MicroplaneConstModel implements ConstitutiveModel ,Serializable {
    
	private static final long serialVersionUID = 1L;
	
	/** The tolerance used to verify damage.*/ 
    private double MD_TOL = 1.0e-6; 
    
    /** The maximum number of microplanes.*/
    private int numMaxMicroplanes; 
    
    /** The current microplane.*/
    private int currentMicroplane;
    
    /** The volumetric damage this microplane constitutive model.*/
    public final String VOLUMETRIC_DAMAGE = "VOLUMETRIC_DAMAGE";
    
    /** The deviatoric damage this microplane constitutive model.*/
    public final String DEVIATORIC_DAMAGE = "DEVIATORIC_DAMAGE";   
    
    /** The shear damage this microplane constitutive model.*/
    public final String SHEAR_DAMAGE = "SHEAR_DAMAGE";   
      
    /** The volumetric damage multiplier that represents the history parameter of the damage loading function.*/
    public final String VOL_DAMAGE_MULTIPLIER = "VOL_DAMAGE_MULTIPLIER";  
    
    /** The deviatoric damage multiplier that represents the history parameter of the damage loading function.*/
    public final String DEV_DAMAGE_MULTIPLIER = "DEV_DAMAGE_MULTIPLIER";
    
    /** The shear damage multiplier that represents the history parameter of the damage loading function.*/
    public final String SHEAR_DAMAGE_MULTIPLIER = "SHEAR_DAMAGE_MULTIPLIER"; 
    /** The partial derivative of the volumetric damage loading function w.r.t. their history parameters.*/
    public final String dFdkv = "dFdkv";
    
    /** The partial derivative of the deviatoric damage loading function w.r.t. their history parameters.*/
    public final String dFdkd = "dFdkd";
    
    /** The partial derivative of the shear damage loading function w.r.t. their history parameters.*/
    public final String dFdkt = "dFdkt";
    
    /** The volumetric strain energy .*/
    public final String VOL_ENERGY = "VOL_ENERGY";  
    
    /** The deviatoric strain energy .*/
    public final String DEV_ENERGY = "DEV_ENERGY";
    
    /** The shear strain energy .*/
    public final String SHEAR_ENERGY = "SHEAR_ENERGY";
    
    /** The microplanes of this constitutive model .*/
    public final String MICROPLANE = "MICROPLANE";
    
    /** The radius of the sphere.*/
	double radius;
  
    /**Constructs this Constitutive Model.*/    
    public MicroplaneConstModel()
    {	
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#mountCt(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap)
     */
    public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> hm) throws Exception {
    	this.check(am,mat);
    	
        IMatrix Ct = new IMatrix(am.getNumberOfInternalVariables(), am.getNumberOfInternalVariables());
        
        Ct.setZero();
        
//        this.damageGrad(am, hm);
             
        return Ct;
     }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#mountCs(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap)
     */
    public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> hm) throws Exception {
    	this.check(am,mat);
//    	if (Math.abs(((Double)hm.get(this.INC_DAMAGE_MULTIPLIER)).doubleValue()) < this.MD_TOL){
//            return (am.getDualInternalVariableOperator(mat.getPs()));
//        }
        IMatrix Cs = new IMatrix(am.getNumberOfInternalVariables(), am.getNumberOfInternalVariables());
        Cs.setZero();
             
        return Cs;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#mountDualInternalVariableVector(br.ufmg.dees.insane.util.IVector, br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap)
     */
    public IVector mountDualInternalVariableVector(IVector et, AnalysisModel am, Material mat, HashMap<Object, Object> mp, HashMap<Object, Object> previous) throws Exception {
    	this.check(am,mat);
    	IVector stress = new IVector(am.getNumberOfDualInternalVariables());
    	currentMicroplane = 1;
        IMatrix aux = new IMatrix(am.getNumberOfDualInternalVariables(),am.getNumberOfDualInternalVariables());
        aux.setZero();
        IMatrix stressTensor = new IMatrix(am.getNumberOfDualInternalVariables(),am.getNumberOfDualInternalVariables());
        stressTensor.setZero();
        do{
        	((Microplane)(mp.get(this.MICROPLANE))).setLabel(this.currentMicroplane);
        	((Microplane)(mp.get(this.MICROPLANE))).setProperties(numMaxMicroplanes,currentMicroplane);
        	double volStress = 0.0;
        	double devStress = 0.0;
        	IVector shearStress = new IVector(3);
        	double dv = ((Double)previous.get(this.VOLUMETRIC_DAMAGE));	// verificar no debug se o valor está correto
        	double dd = ((Double)previous.get(this.DEVIATORIC_DAMAGE));	// estou em duvidas se utilizo o mapa do previous ou o do cv
        	double dt = ((Double)previous.get(this.SHEAR_DAMAGE));
        	double kv = ((Double)previous.get(this.VOL_DAMAGE_MULTIPLIER));
        	double kd = ((Double)previous.get(this.DEV_DAMAGE_MULTIPLIER));	
        	double kt = ((Double)previous.get(this.SHEAR_DAMAGE_MULTIPLIER));	
        	this.volEnergy(((Microplane)(mp.get(this.MICROPLANE))).getVolDef(et, am, mat), mat, mp);
        	this.devEnergy(((Microplane)(mp.get(this.MICROPLANE))).getDevDef(et, am, mat), mat, mp);
        	this.tanEnergy(((Microplane)(mp.get(this.MICROPLANE))).getTanDef(et, am, mat), mat, mp);
        	double fv = this.volLoadFunction(((Double)mp.get(this.VOL_ENERGY)).doubleValue(),((Microplane)(mp.get(this.MICROPLANE))).getVolDef(et, am, mat), mat, dv);
        	double fd = this.devLoadFunction(((Double)mp.get(this.DEV_ENERGY)).doubleValue(), ((Microplane)(mp.get(this.MICROPLANE))).getDevDef(et, am, mat), mat, dd);
        	double fs = this.shearLoadFunction(((Double)mp.get(this.SHEAR_ENERGY)).doubleValue(), mat, dt);
        	if(fv > this.MD_TOL){
        		if (((Double)mp.get(this.VOL_ENERGY)).doubleValue() > kv) 
        			mp.put(this.VOL_DAMAGE_MULTIPLIER, ((Double)mp.get(this.VOL_ENERGY)).doubleValue());
        		else mp.put(this.VOL_DAMAGE_MULTIPLIER,kv);
        		dv = this.volDamage(((Double)mp.get(this.VOL_DAMAGE_MULTIPLIER)).doubleValue(), ((Microplane)(mp.get(this.MICROPLANE))).getVolDef(et, am, mat), mat);        		
        	}
        	volStress = (1.0 - dv) * this.getEvo(mat) * ((Microplane)(mp.get(this.MICROPLANE))).getVolDef(et, am, mat);
        	mp.put(this.VOLUMETRIC_DAMAGE, dv);
        	if(fd > this.MD_TOL){ 
        		if (((Double)mp.get(this.DEV_ENERGY)).doubleValue() > kd) 
  			  		mp.put(this.DEV_DAMAGE_MULTIPLIER, ((Double)mp.get(this.DEV_ENERGY)).doubleValue());
  			  	else mp.put(this.DEV_DAMAGE_MULTIPLIER,kd);
  			  	dd = this.devDamage(((Double)mp.get(this.DEV_DAMAGE_MULTIPLIER)).doubleValue(), ((Microplane)(mp.get(this.MICROPLANE))).getDevDef(et, am, mat), mat);        		
        	}
        	devStress = (1.0 - dd) * this.getEdo(mat) * ((Microplane)(mp.get(this.MICROPLANE))).getDevDef(et, am, mat);
        	mp.put(this.DEVIATORIC_DAMAGE, dd);
        	if(fs > this.MD_TOL){
        		if (((Double)mp.get(this.SHEAR_ENERGY)).doubleValue() > kt) 
  			  		mp.put(this.SHEAR_DAMAGE_MULTIPLIER, ((Double)mp.get(this.SHEAR_ENERGY)).doubleValue());
        		else mp.put(this.SHEAR_DAMAGE_MULTIPLIER,kt);
  			  	dt = this.tanDamage(((Double)mp.get(this.SHEAR_DAMAGE_MULTIPLIER)).doubleValue(), mat);
        	}	
        	shearStress = this.getEto(mat).mul(((Microplane)(mp.get(this.MICROPLANE))).getTanDef(et, am, mat));
        	shearStress.scale(1.0 - dt);        	
        	mp.put(this.SHEAR_DAMAGE, dt);
        	((Microplane)(mp.get(this.MICROPLANE))).getV().scale(volStress); 
        	((Microplane)(mp.get(this.MICROPLANE))).getD().scale(devStress);
        	aux.add(((Microplane)(mp.get(this.MICROPLANE))).getV(), ((Microplane)(mp.get(this.MICROPLANE))).getD());
        	aux.add(((Microplane)(mp.get(this.MICROPLANE))).getTmulStress(et, am, mat));
        	aux.scale((6.0/this.radius)*((Microplane)(mp.get(this.MICROPLANE))).wgt);
        	stressTensor.add(aux);
     		currentMicroplane++;
    	}
    	while(currentMicroplane <= numMaxMicroplanes);	
        stress = am.reduceTensor(stressTensor);
        return stress;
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
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#check(br.ufmg.dees.insane.materialMedia.material.Material)
     */
    public void check(Material mat) throws MaterialNotValid {
        if (!(mat instanceof Kuhl)) {
            throw new MaterialNotValid(this.getLabel()+" and "+mat.getClass());
        }
    } 
    /** Checks the AnalysisModel and Material of the constitutiveModel owner, and throws the exception, if necessary.
     *@param am The AnalysisModel to check.
     *@param mat The Material to check.
     */
    private void check(AnalysisModel am, Material mat) throws Exception{
    	try {
			this.check(am);
			this.check(mat);
		} catch (AnalysisModelNotValid e) {
			e.printStackTrace();
            //System.exit(0);
			throw new Exception("Error AnalysisModelNotValid: "+e.getLocalizedMessage());
		}catch (MaterialNotValid e) {
			e.printStackTrace();
//			System.exit(0);
			throw new Exception("Error MaterialNotValid: "+e.getLocalizedMessage());
		}
    }
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#mountDualInternalVariableVector(br.ufmg.dees.insane.util.IVector, br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap)
     */
	public IVector mountDualInternalVariableVector(IVector e, ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) {
		// TODO Auto-generated method stub
		return null;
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
	/* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#check(br.ufmg.dees.insane.analysisModel.AnalysisModel)
     */
    public void check(ContinuousPointModel am) throws ContinuousPointModelNotValid {
    }
    /** Returns the initial volumetric elasticity module.
     * @return the initial volumetric elasticity module.
     */
    public abstract double getEvo(Material mat)
    ;
    /** Returns the initial deviatoric elasticity module.
     * @return the initial deviatoric elasticity module.
     */
    public abstract double getEdo(Material mat)
    ;
    /** Returns the initial tangential elasticity module.
     * @return the initial tangential elasticity module.
     */
    public abstract IMatrix getEto(Material mat)
    ;    
    /** Returns the partial derivative of the volumetric damage loading function w.r.t. their history parameters. 
     *@return The partial derivative of the volumetric damage loading function w.r.t. their history parameters.
     */
    public abstract double volDamageGrad(double ev, Material mat)
    ;
    /** Returns the partial derivative of the deviatoric damage loading function w.r.t. their history parameters. 
     *@return The partial derivative of the deviatoric damage loading function w.r.t. their history parameters.
     */
    public abstract double devDamageGrad(double ed, Material mat)
    ;
    /** Returns the partial derivative of the shear damage loading function w.r.t. their history parameters. 
     *@return The partial derivative of the shear damage loading function w.r.t. their history parameters.
     */
    public abstract double shearDamageGrad(double es, Material mat)
    
    
    ; 
    protected abstract double volLoadFunction(double var, double ev,Material mat, double dv);
    /** Returns the deviatoric damage loading function value. 
     *@return The deviatoric damage loading function value.
     */
    protected abstract double devLoadFunction(double var, double ed, Material mat, double dd);
    /** Returns the shear damage loading function value. 
     *@return The shear damage loading function value.
     */
    protected abstract double shearLoadFunction(double var, Material mat, double dt);
    
    public abstract double volDamage(double var, double ev, Material mat);
    
    public abstract double devDamage(double var, double ed, Material mat);
    
    public abstract double tanDamage(double var, Material mat);
    
    public abstract void volEnergy(double ev, Material mat, HashMap<Object, Object> mp);
    
    public abstract void devEnergy(double ed, Material mat, HashMap<Object, Object> mp);
    
    public abstract void tanEnergy(IVector es, Material mat, HashMap<Object, Object> mp);
    
    
    
    
}