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
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.MicroplaneDamage;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;

/** A class representing a MicroplaneConstModel
 * @author Jamile Fuina
 * 01/08/2007
 */
public class MicroplaneConstModel implements ConstitutiveModel ,Serializable {
    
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
    public final String MICROPLANES = "MICROPLANES";
    
    /** The radius of the hemisphere.*/
	double radius;
  
    /**Constructs this Constitutive Model.*/    
    public MicroplaneConstModel()
    {
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#getLabel()
     */
    public String getLabel() {
        return "MicroplaneConstModel";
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
        volStress = ((Microplane)(mp.get(this.MICROPLANES))).getVolDef(et, am, mat) * ((Microplane)(mp.get(this.MICROPLANES))).material.getEvo();
        devStress = ((Microplane)(mp.get(this.MICROPLANES))).getDevDef(et, am, mat) * ((Microplane)(mp.get(this.MICROPLANES))).material.getEdo();
        shearStress.scale(((Microplane)(mp.get(this.MICROPLANES))).material.getSecComposedProperties(((Microplane)(mp.get(this.MICROPLANES))).getVolDef(et, am, mat), ((Microplane)(mp.get(this.MICROPLANES))).getDevDef(et, am, mat), ((Microplane)(mp.get(this.MICROPLANES))).getTanDef(et, am, mat)).getElement(0,3), ((Microplane)(mp.get(this.MICROPLANES))).getTanDef(et, am, mat)) ;
        if(fv > this.MD_TOL){
        	mp.put(this.dFdkv, ((Microplane)(mp.get(this.MICROPLANES))).material.volDamageGrad(((Microplane)(mp.get(this.MICROPLANES))).getVolDef(et, am, mat)));
        	mp.put(this.INC_VOL_DAMAGE_MULTIPLIER, ((Microplane)(mp.get(this.MICROPLANES))).getVolDef(et, am, mat) * ((Microplane)(mp.get(this.MICROPLANES))).material.getEvo());
        	mp.put(this.VOL_DAMAGE_MULTIPLIER, ((Double)mp.get(this.VOL_DAMAGE_MULTIPLIER)).doubleValue() + ((Double)mp.get(this.INC_VOL_DAMAGE_MULTIPLIER)).doubleValue());
        	dv = dv + ((Double)mp.get(this.INC_VOL_DAMAGE_MULTIPLIER)).doubleValue() * ((Double)mp.get(this.dFdkv)).doubleValue();
        	volStress = (1.0 - dv) * volStress;
        	mp.put(this.VOLUMETRIC_DAMAGE, dv);
        }
        else{
        	mp.put(this.INC_VOL_DAMAGE_MULTIPLIER, 0.0);
        }
        if(fd > this.MD_TOL){
        	mp.put(this.dFdkd, ((Microplane)(mp.get(this.MICROPLANES))).material.devDamageGrad(((Microplane)(mp.get(this.MICROPLANES))).getDevDef(et, am, mat))); 
        	mp.put(this.INC_DEV_DAMAGE_MULTIPLIER, ((Microplane)(mp.get(this.MICROPLANES))).getDevDef(et, am, mat) * ((Microplane)(mp.get(this.MICROPLANES))).material.getEdo());
        	mp.put(this.DEV_DAMAGE_MULTIPLIER, ((Double)mp.get(this.DEV_DAMAGE_MULTIPLIER)).doubleValue() + ((Double)mp.get(this.INC_DEV_DAMAGE_MULTIPLIER)).doubleValue());
        	dd = dd + ((Double)mp.get(this.INC_DEV_DAMAGE_MULTIPLIER)).doubleValue() * ((Double)mp.get(this.dFdkd)).doubleValue();
        	devStress = (1.0 - dd) * devStress;
        	mp.put(this.DEVIATORIC_DAMAGE, dd);
        }
        else{
        	mp.put(this.INC_DEV_DAMAGE_MULTIPLIER, 0.0);
        }
        if(fs > this.MD_TOL){
        	mp.put(this.dFdkt, ((Microplane)(mp.get(this.MICROPLANES))).material.shearDamageGrad(((Microplane)(mp.get(this.MICROPLANES))).getTanDef(et, am, mat)));
        	mp.put(this.INC_SHEAR_DAMAGE_MULTIPLIER, ((Microplane)(mp.get(this.MICROPLANES))).getTanDef(et, am, mat).norm() *  ((Microplane)(mp.get(this.MICROPLANES))).material.getEto());
        	mp.put(this.SHEAR_DAMAGE_MULTIPLIER, ((Double)mp.get(this.SHEAR_DAMAGE_MULTIPLIER)).doubleValue() + ((Double)mp.get(this.INC_SHEAR_DAMAGE_MULTIPLIER)).doubleValue());
        	dt = dt + ((Double)mp.get(this.INC_SHEAR_DAMAGE_MULTIPLIER)).doubleValue() * ((Double)mp.get(this.dFdkt)).doubleValue();
        	shearStress.scale(1.0 - dt);
        	mp.put(this.SHEAR_DAMAGE, dt);
        }
        else{
        	mp.put(this.SHEAR_DAMAGE_MULTIPLIER, 0.0);
        }
        currentMicroplane = 1;
        do{
        	((Microplane)(mp.get(this.MICROPLANES))).setLabel(this.currentMicroplane);
    	    
    		
    		
    			
    		
    		
     		currentMicroplane++;
    		
    	}
    	while(currentMicroplane <= numMaxMicroplanes);	
        
        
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
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#check(br.ufmg.dees.insane.analysisModel.AnalysisModel)
     */
    public void check(ContinuousPointModel am) throws ContinuousPointModelNotValid {
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#check(br.ufmg.dees.insane.materialMedia.material.Material)
     */
    public void check(Material mat) throws MaterialNotValid {
        if (!(mat instanceof MicroplaneDamage)) {
            throw new MaterialNotValid(this.getLabel()+" and "+mat.getClass());
        }
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#init(java.util.HashMap, java.util.HashMap, br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material)
     */
    public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    	try {
			this.check(am);
			this.check(mat);
		} catch (AnalysisModelNotValid e) {
			e.printStackTrace();
		}catch (MaterialNotValid e) {
			e.printStackTrace();
		}
        previous.put(this.VOLUMETRIC_DAMAGE, new Double(0.0));
        previous.put(this.DEVIATORIC_DAMAGE, new Double(0.0));
        previous.put(this.SHEAR_DAMAGE, new Double(0.0));
        previous.put(this.VOL_DAMAGE_MULTIPLIER, new Double(0.0));
        previous.put(this.DEV_DAMAGE_MULTIPLIER, new Double(0.0));
        previous.put(this.SHEAR_DAMAGE_MULTIPLIER, new Double(0.0));
        cv.put(this.VOLUMETRIC_DAMAGE, new Double(0.0));
        cv.put(this.DEVIATORIC_DAMAGE, new Double(0.0));
        cv.put(this.SHEAR_DAMAGE, new Double(0.0));
        cv.put(this.VOL_DAMAGE_MULTIPLIER, new Double(0.0));
        cv.put(this.DEV_DAMAGE_MULTIPLIER, new Double(0.0));
        cv.put(this.SHEAR_DAMAGE_MULTIPLIER, new Double(0.0));
        cv.put(this.INC_VOL_DAMAGE_MULTIPLIER, new Double(0.0));
        cv.put(this.INC_DEV_DAMAGE_MULTIPLIER, new Double(0.0));
        cv.put(this.INC_SHEAR_DAMAGE_MULTIPLIER, new Double(0.0));
        cv.put(this.dFdkv, new Double(0.0));	// verificar a dimensao dessas variaveis
        cv.put(this.dFdkd, new Double(0.0));
        cv.put(this.dFdkt, new Double(0.0));
        cv.put(this.VOL_ENERGY, new Double(0.0)); // verificar a dimensao dessas variaveis
        cv.put(this.DEV_ENERGY, new Double(0.0));
        cv.put(this.SHEAR_ENERGY, new Double(0.0));
        cv.put(this.MICROPLANES, new Microplane());
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#init(java.util.HashMap, java.util.HashMap, br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material)
     */
    public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, ContinuousPointModel am, Material mat) {
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#update(java.util.HashMap, java.util.HashMap)
     */
    public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    	cv.put(this.INC_VOL_DAMAGE_MULTIPLIER, 0.0);
    	cv.put(this.INC_DEV_DAMAGE_MULTIPLIER, 0.0);
    	cv.put(this.INC_SHEAR_DAMAGE_MULTIPLIER, 0.0);
    	previous.put(this.VOLUMETRIC_DAMAGE, cv.get(this.VOLUMETRIC_DAMAGE));
        previous.put(this.DEVIATORIC_DAMAGE, cv.get(this.DEVIATORIC_DAMAGE));
        previous.put(this.SHEAR_DAMAGE, cv.get(this.SHEAR_DAMAGE));
        previous.put(this.VOL_DAMAGE_MULTIPLIER, cv.get(this.VOL_DAMAGE_MULTIPLIER));
        previous.put(this.DEV_DAMAGE_MULTIPLIER, cv.get(this.DEV_DAMAGE_MULTIPLIER));
        previous.put(this.SHEAR_DAMAGE_MULTIPLIER, cv.get(this.SHEAR_DAMAGE_MULTIPLIER));
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#getNumberOfVariables()
     */
    public int getNumberOfVariables() {
        return 16;
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#getNumberOfPreviousVariables()
     */
    public int getNumberOfPreviousVariables(){
        return 6;
    }
    
    /** Returns the volumetric damage loading function value. 
     *@return The volumetric damage loading function value.
     */
    private double volLoadFunction(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> mp, double dv){
       double fv = ((Microplane)(mp.get(this.MICROPLANES))).material.getSecComposedProperties(((Microplane)(mp.get(this.MICROPLANES))).getVolDef(e, am, mat), ((Microplane)(mp.get(this.MICROPLANES))).getDevDef(e, am, mat), ((Microplane)(mp.get(this.MICROPLANES))).getTanDef(e, am, mat)).getElement(0,0) - dv;
       return fv;
    }
    
    /** Returns the deviatoric damage loading function value. 
     *@return The deviatoric damage loading function value.
     */
    private double devLoadFunction(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> mp, double dd){
       double fd = ((Microplane)(mp.get(this.MICROPLANES))).material.getSecComposedProperties(((Microplane)(mp.get(this.MICROPLANES))).getVolDef(e, am, mat), ((Microplane)(mp.get(this.MICROPLANES))).getDevDef(e, am, mat), ((Microplane)(mp.get(this.MICROPLANES))).getTanDef(e, am, mat)).getElement(3,3) - dd;
       return fd;
    }
    
    /** Returns the shear damage loading function value. 
     *@return The shear damage loading function value.
     */
    private double shearLoadFunction(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> mp, double dt){
       double fs = ((Microplane)(mp.get(this.MICROPLANES))).material.getSecComposedProperties(((Microplane)(mp.get(this.MICROPLANES))).getVolDef(e, am, mat), ((Microplane)(mp.get(this.MICROPLANES))).getDevDef(e, am, mat), ((Microplane)(mp.get(this.MICROPLANES))).getTanDef(e, am, mat)).getElement(0,3) - dt;
       return fs;
    } 
    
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
    
    public IMatrix mountC(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) {
		// TODO Auto-generated method stub
		return null;
	}

	public IVector mountDualInternalVariableVector(IVector e, ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) {
		// TODO Auto-generated method stub
		return null;
	}

	public IMatrix mountCt(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) {
		// TODO Auto-generated method stub
		return null;
	}

	public IMatrix mountCs(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) {
		// TODO Auto-generated method stub
		return null;
	}

}