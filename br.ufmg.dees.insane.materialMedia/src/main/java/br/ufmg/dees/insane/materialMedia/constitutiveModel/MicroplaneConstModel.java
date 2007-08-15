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
     
    /** The volumetric damage multiplier increment.*/
    public final String INC_VOL_DAMAGE_MULTIPLIER = "INC_VOL_DAMAGE_MULTIPLIER";
    
    /** The deviatoric damage multiplier increment.*/
    public final String INC_DEV_DAMAGE_MULTIPLIER = "INC_DEV_DAMAGE_MULTIPLIER";
    
    /** The shear damage multiplier increment.*/
    public final String INC_SHEAR_DAMAGE_MULTIPLIER = "INC_SHEAR_DAMAGE_MULTIPLIER";
    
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
////        if (Math.abs(((Double)hm.get(this.INC_DAMAGE_MULTIPLIER)).doubleValue()) < this.MD_TOL){
//            return (am.getDualInternalVariableOperator(mat.getPt()));
//        }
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
        	double volStress = 0.0;
        	double devStress = 0.0;
        	IVector shearStress = new IVector(3);
        	double dv = ((Double)previous.get(this.VOLUMETRIC_DAMAGE));	// verificar no debug se o valor está correto
        	double dd = ((Double)previous.get(this.DEVIATORIC_DAMAGE));	
        	double dt = ((Double)previous.get(this.SHEAR_DAMAGE));
        	mp.put(this.VOL_DAMAGE_MULTIPLIER, previous.get(this.VOL_DAMAGE_MULTIPLIER));
        	mp.put(this.DEV_DAMAGE_MULTIPLIER, previous.get(this.DEV_DAMAGE_MULTIPLIER));
        	mp.put(this.SHEAR_DAMAGE_MULTIPLIER, previous.get(this.SHEAR_DAMAGE_MULTIPLIER));
        	double fv = this.volLoadFunction(et, am, mat, mp, dv);
        	double fd = this.devLoadFunction(et, am, mat, mp, dd);
        	double fs = this.shearLoadFunction(et, am, mat, mp, dt);
        	if(fv > this.MD_TOL){
        		mp.put(this.INC_VOL_DAMAGE_MULTIPLIER,this.volStress(et, am, mat, mp));        	
        		mp.put(this.VOL_DAMAGE_MULTIPLIER, ((Double)mp.get(this.VOL_DAMAGE_MULTIPLIER)).doubleValue() + ((Double)mp.get(this.INC_VOL_DAMAGE_MULTIPLIER)).doubleValue());
        		mp.put(this.dFdkv, this.volDamageGrad(((Double)mp.get(this.VOL_DAMAGE_MULTIPLIER)).doubleValue(),mat));
        		dv = dv + ((Double)mp.get(this.INC_VOL_DAMAGE_MULTIPLIER)).doubleValue() * ((Double)mp.get(this.dFdkv)).doubleValue();
        		volStress = (1.0 - dv) * this.volStress(et, am, mat, mp);
        		mp.put(this.VOLUMETRIC_DAMAGE, dv);
        	}
        	else{
        		mp.put(this.INC_VOL_DAMAGE_MULTIPLIER, 0.0);
        	}
        	if(fd > this.MD_TOL){ 
        		mp.put(this.INC_DEV_DAMAGE_MULTIPLIER, this.devStress(et, am, mat, mp));
        		mp.put(this.DEV_DAMAGE_MULTIPLIER, ((Double)mp.get(this.DEV_DAMAGE_MULTIPLIER)).doubleValue() + ((Double)mp.get(this.INC_DEV_DAMAGE_MULTIPLIER)).doubleValue());
        		mp.put(this.dFdkd, this.devDamageGrad(((Double)mp.get(this.DEV_DAMAGE_MULTIPLIER)).doubleValue(),mat));
        		dd = dd + ((Double)mp.get(this.INC_DEV_DAMAGE_MULTIPLIER)).doubleValue() * ((Double)mp.get(this.dFdkd)).doubleValue();
        		devStress = (1.0 - dd) * this.devStress(et, am, mat, mp);
        		mp.put(this.DEVIATORIC_DAMAGE, dd);
        	}
        	else{
        		mp.put(this.INC_DEV_DAMAGE_MULTIPLIER, 0.0);
        	}
        	if(fs > this.MD_TOL){
        		mp.put(this.INC_SHEAR_DAMAGE_MULTIPLIER, this.shearStress(et, am, mat, mp));
        		mp.put(this.SHEAR_DAMAGE_MULTIPLIER, ((Double)mp.get(this.SHEAR_DAMAGE_MULTIPLIER)).doubleValue() + ((Double)mp.get(this.INC_SHEAR_DAMAGE_MULTIPLIER)).doubleValue());
        		mp.put(this.dFdkt, this.shearDamageGrad(((Double)mp.get(this.SHEAR_DAMAGE_MULTIPLIER)).doubleValue(), mat));
        		dt = dt + ((Double)mp.get(this.INC_SHEAR_DAMAGE_MULTIPLIER)).doubleValue() * ((Double)mp.get(this.dFdkt)).doubleValue();
        		shearStress.scale(1.0 - dt,this.shearStress(et, am, mat, mp));        	
        		mp.put(this.SHEAR_DAMAGE, dt);
        	}
        	else{
        		mp.put(this.SHEAR_DAMAGE_MULTIPLIER, 0.0);
        	}
        
        	if ( this.numMaxMicroplanes == 21 )
            {
        		((Microplane)(mp.get(this.MICROPLANE))).wgt = ((Microplane)(mp.get(this.MICROPLANE))).mtrx21[this.currentMicroplane][3];
            }
        	if ( this.numMaxMicroplanes == 33 )
            {
        		((Microplane)(mp.get(this.MICROPLANE))).wgt = ((Microplane)(mp.get(this.MICROPLANE))).mtrx33[this.currentMicroplane][3];
            }        	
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
    public abstract double getEto(Material mat)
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
    /** Returns the volumetric initial stress this microplane. 
     *@return The volumetric stress this microplane.
     */
    protected abstract double volStress(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> mp);
    /** Returns the deviatoric initial stress this microplane. 
     *@return The deviatoric stress this microplane.
     */
    protected abstract double devStress(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> mp);
    /** Returns the tangential initial stress vector this microplane. 
     *@return The tangential initial stress vector this microplane.
     */
    protected abstract IVector shearStress(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> mp);
    /** Returns the volumetric damage loading function value. 
     *@return The volumetric damage loading function value.
     */
    protected abstract double volLoadFunction(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> mp, double dv);
    /** Returns the deviatoric damage loading function value. 
     *@return The deviatoric damage loading function value.
     */
    protected abstract double devLoadFunction(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> mp, double dd);
    /** Returns the shear damage loading function value. 
     *@return The shear damage loading function value.
     */
    protected abstract double shearLoadFunction(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> mp, double dt);
}