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
      
    /** The damage multiplier that represents the history parameter of the damage loading function.*/
    public final String DAMAGE_MULTIPLIER = "DAMAGE_MULTIPLIER";    
     
    /** The damage multiplier increment.*/
    public final String INC_DAMAGE_MULTIPLIER = "INC_DAMAGE_MULTIPLIER";
    
    /** The partial derivative of the damage loading function w.r.t. their history parameters.*/
    public final String dFdk = "dFdk";
    
    /** The thermodynamically conjugate variable .*/
    public final String THERMOD_FORCE = "THERMOD_FORCE";  
    
    /** The microplanes of this constitutive model .*/
    public final String MICROPLANES = "MICROPLANES";
  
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
        if (Math.abs(((Double)hm.get(this.INC_DAMAGE_MULTIPLIER)).doubleValue()) < this.MD_TOL){
            return (am.getDualInternalVariableOperator(mat.getPt()));
        }
        IMatrix Ct = new IMatrix(am.getNumberOfInternalVariables(), am.getNumberOfInternalVariables());
        Ct.setZero();
        
        this.damageGrad(am, hm);
             
        return Ct;
     }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#mountCs(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap)
     */
    public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> hm) throws Exception {
    	this.check(am,mat);
    	if (Math.abs(((Double)hm.get(this.INC_DAMAGE_MULTIPLIER)).doubleValue()) < this.MD_TOL){
            return (am.getDualInternalVariableOperator(mat.getPs()));
        }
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
        
        double f = this.damageFunction(stress, am, mat, mp);
        if(f > this.MD_TOL){
            
        }
        else{
        	mp.put(this.INC_DAMAGE_MULTIPLIER, 0.0);
        }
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
        previous.put(this.THERMOD_FORCE, new Double(0.0));
        previous.put(this.DAMAGE_MULTIPLIER, new Double(0.0));
        cv.put(this.THERMOD_FORCE, new Double(0.0));
        cv.put(this.DAMAGE_MULTIPLIER, new Double(0.0));        
        cv.put(this.INC_DAMAGE_MULTIPLIER, new Double(0.0));
        cv.put(this.dFdk, new Double(0.0));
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
    	cv.put(this.INC_DAMAGE_MULTIPLIER, 0.0);
    	previous.put(this.THERMOD_FORCE, cv.get(this.THERMOD_FORCE));
        previous.put(this.DAMAGE_MULTIPLIER, cv.get(this.DAMAGE_MULTIPLIER));
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#getNumberOfVariables()
     */
    public int getNumberOfVariables() {
        return 5;
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#getNumberOfPreviousVariables()
     */
    public int getNumberOfPreviousVariables(){
        return 2;
    }
    
    /** Returns the yield function value from a given state of stress and internal variable. 
     *@return The yield function value.
     */
    private double damageFunction(IVector s, AnalysisModel am, Material mat, HashMap<Object, Object> mp){
     
       double f = 0.0;
       return f;
    }
    
    /** Returns the partial derivative of the damage loading function w.r.t. their history parameters. 
     *@return The partial derivative of the damage loading function w.r.t. their history parameters.
     */
    private void damageGrad(AnalysisModel am, HashMap<Object, Object> mp) { 
        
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