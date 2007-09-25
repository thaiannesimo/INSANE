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
import br.ufmg.dees.insane.analysisModel.PolarPlaneStrain;
import br.ufmg.dees.insane.analysisModel.PolarPlaneStress;
import br.ufmg.dees.insane.continuousPointModel.ContinuousPointModel;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.VonMises;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;
import br.ufmg.dees.insane.util.LinearEquationSystems;

/** A class representing ElastoPlasticConstModel
 * @author Jamile Fuina
 * @since 22/05/2005
 */
public abstract class ElastoPlasticConstModel implements ConstitutiveModel ,Serializable {
	
	private static final long serialVersionUID = 1L;

    /** The tolerance used to verify plastification.*/ 
    private final double EP_TOL = 1.0e-8; 
    
    /** The number maximum of iteractions.*/ 
    private final int EP_MAX_ITE = 30;
    
    /** The plastic multiplier used in associative plasticity.*/
    public static final String PLASTIC_MULTIPLIER = "PLASTIC_MULTIPLIER";
    
    /** The algorithmic moduli used in associative plasticity.*/
    public static final String ALGORIT_MOD = "ALGORIT_MOD";
    
    /** The derivative of yield surface w.r.t. stress used in associative plasticity.*/
    public static final String dFdSIG = "dFdSIG";
    
    /** The derivative of yield surface w.r.t. internal variables used in associative plasticity.*/
    public static final String dFdq = "dFdq";
    
    /** The number {dF/dSIG dF/dQ}*[A]*{dF/dSIG dF/dQ} used in associative plasticity.*/
    public static final String DENOM = "DENOM";
    
    /** The plastic deformation used in associative plasticity.*/
    public static final String PLASTIC_DEFORM = "PLASTIC_DEFORM";
    
    /** The iteractive plastic deformation used in associative plasticity.*/
    public static final String ITE_PLASTIC_DEFORM = "ITE_PLASTIC_DEFORM";
    
    /** The dimension of Hessian of Lagrangian function.*/
    public static final String DIMA = "DIMA";    

    /**Constructs this Constitutive Model.*/
    public ElastoPlasticConstModel()
	{
	}
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#mountCt(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap)
     */
    public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> hm) throws Exception {
    	this.check(am,mat);
        if (Math.abs(((Double)hm.get(ElastoPlasticConstModel.PLASTIC_MULTIPLIER)).doubleValue()) <= EP_TOL){
            return (am.getDualInternalVariableOperator(mat.getPt()));
        }
        IMatrix Ct = new IMatrix(am.getNumberOfDualInternalVariables(),am.getNumberOfDualInternalVariables());
        Ct.setZero();
        IVector aux = new IVector(am.getNumberOfDualInternalVariables());
        aux.mul((IMatrix)hm.get(ElastoPlasticConstModel.ALGORIT_MOD), (IVector)hm.get(ElastoPlasticConstModel.dFdSIG));
        for(int i=0; i<am.getNumberOfDualInternalVariables(); i++){
            for(int j=0; j<am.getNumberOfDualInternalVariables(); j++){
                Ct.setElement(i,j,((IMatrix)hm.get(ElastoPlasticConstModel.ALGORIT_MOD)).getElement(i,j) - aux.getElement(i) * aux.getElement(j)/((Double)hm.get(ElastoPlasticConstModel.DENOM)).doubleValue());
            }
        }        
        return Ct;
     }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#mountCs(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap)
     */
    public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> hm) throws Exception {
        this.check(am,mat);
        return (am.getDualInternalVariableOperator(mat.getPs()));
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#mountDualInternalVariableVector(br.ufmg.dees.insane.util.IVector, br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap)
     */
    public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> mp, HashMap<Object, Object> previous) throws Exception {
    	this.check(am,mat);
        IMatrix aux1 = am.getDualInternalVariableOperator(mat.getPs());        
        IMatrix aux2 = aux1.inverse();
        IVector stress= new IVector(am.getNumberOfDualInternalVariables());
        try{
            this.ClosestPoint(e,aux1,aux2, am, mat, mp, previous, stress);
        }
        catch(ReturnNotAchieved exc){
            System.out.println(exc.getMessage() + "to try with cutting-plane");
            try{
                this.CuttingPlane(e,aux1, am, mat, mp, previous, stress);  
            }
            catch(ReturnNotAchieved ex){
                System.out.println(ex.getMessage() + "the system exit"); 
               // System.exit(1);
                throw new Exception("Error at MaterialMedia: "+ex.getMessage());
        }   
            }
            return stress;
    } 
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#mountC(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap)
     */
    public IMatrix mountC(AnalysisModel am, Material mat, HashMap<Object, Object> mp) throws Exception {
    	this.check(am,mat);
        return (am.getDualInternalVariableOperator(mat.getPs()));        
    }
    
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#check(br.ufmg.dees.insane.analysisModel.AnalysisModel)
     */
    public void check(AnalysisModel am) throws AnalysisModelNotValid {
        if (!(am instanceof PlaneStrain ||
            am instanceof PlaneStress ||
            am instanceof PolarPlaneStrain ||
            am instanceof PolarPlaneStress)) {
            throw new AnalysisModelNotValid(this.getLabel()+" and "+am.getLabel());
        }
    } 
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#check(br.ufmg.dees.insane.materialMedia.material.Material)
     */
    public void check(Material mat) throws MaterialNotValid {
        if (!(mat instanceof VonMises)) {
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
			 //System.exit(0);
			throw new Exception("Error AnalysisModelNotValid: "+e.getLocalizedMessage());
		}
    }
 
    /**Returns the state of stress from a given state of strain using the Closest-Point Projection Algorithm. Evaluates the plastic strains and the internal variables. 
     * @param et The total strain.
     * @param c  The elastic constitutive matrix. 
     * @param c1  The inverse of elastic constitutive matrix.
     * @param am  The analysis model
     * @param mat  The current material
     * @param hm  The map of contitutive variables
     * @param previous  The map of converged variables
     * @param stress  The calculate stress
     * @return Returns true if the stress state to return the yield surface 
     */
    private boolean ClosestPoint (IVector et, IMatrix c, IMatrix c1, AnalysisModel am, Material mat, HashMap<Object, Object> hm, HashMap<Object, Object> previous, IVector stress ) throws ReturnNotAchieved
    {
        boolean conv = true;
        double f, err;
        double ddg, dep, dalpha;
        IVector ee = new IVector(am.getNumberOfDualInternalVariables());
        IVector ep = new IVector(am.getNumberOfDualInternalVariables());
        IVector alpha = new IVector(((Integer)hm.get(ElastoPlasticConstModel.DIMA)));
        IVector r = new IVector(((Integer)hm.get(ElastoPlasticConstModel.DIMA)));
        IVector v = new IVector(((Integer)hm.get(ElastoPlasticConstModel.DIMA))); 
        IVector aux1 = new IVector(((Integer)hm.get(ElastoPlasticConstModel.DIMA)));
        IVector aux2 = new IVector(((Integer)hm.get(ElastoPlasticConstModel.DIMA)));
        IVector q = new IVector(((Integer)hm.get(ElastoPlasticConstModel.DIMA)));
        IMatrix D = new IMatrix(((Integer)hm.get(ElastoPlasticConstModel.DIMA)), ((Integer)hm.get(ElastoPlasticConstModel.DIMA)));
        D.setZero();
        IMatrix D1 = new IMatrix(((Integer)hm.get(ElastoPlasticConstModel.DIMA)), ((Integer)hm.get(ElastoPlasticConstModel.DIMA)));
        D1.setZero();
        IMatrix A = new IMatrix(((Integer)hm.get(ElastoPlasticConstModel.DIMA)), ((Integer)hm.get(ElastoPlasticConstModel.DIMA)));        
        ep = ((IVector)((IVector)previous.get(ElastoPlasticConstModel.PLASTIC_DEFORM)).clone());
        alpha = ((IVector)this.getInternalVar(mat, previous, hm).clone());
        LinearEquationSystems sel = new LinearEquationSystems();
        int k = 0;
        do{
          ee.sub(et,ep);
          stress.mul(c,ee);
          q = internalVarStress(alpha, mat, hm);
          f = this.yieldFunction(stress,q,am,mat);
          if (k == 0 && f <= EP_TOL) break;	
          this.yieldGradStress(stress,q,am,hm);
          this.yieldGradIntVar(stress,q,mat,hm);
          for(int i=0; i<am.getNumberOfDualInternalVariables(); i++)               
              r.setElement(i,-ep.getElement(i) + ((IVector)previous.get(ElastoPlasticConstModel.PLASTIC_DEFORM)).getElement(i) + ((Double)hm.get(ElastoPlasticConstModel.PLASTIC_MULTIPLIER)).doubleValue()*((IVector)hm.get(ElastoPlasticConstModel.dFdSIG)).getElement(i));          
          for(int i=0; i<this.getNumInternalVar(mat); i++)             
              r.setElement(i + am.getNumberOfDualInternalVariables(),-alpha.getElement(i) + this.getInternalVar(mat, previous, hm).getElement(i) + ((Double)hm.get(ElastoPlasticConstModel.PLASTIC_MULTIPLIER)).doubleValue()*((IVector)hm.get(ElastoPlasticConstModel.dFdq)).getElement(i));          
          D = plasticModuli(alpha, mat, hm);
          D1 = D.inverse();
          A.setZero();
          A = yieldHessian(stress,q,am, hm); 
          A.scale(((Double)hm.get(ElastoPlasticConstModel.PLASTIC_MULTIPLIER)).doubleValue());      
          for(int i=0; i<am.getNumberOfDualInternalVariables(); i++){
              for(int j=0; j<am.getNumberOfDualInternalVariables(); j++){
                 A.setElement(i,j, A.getElement(i,j) + c1.getElement(i,j));
                ((IMatrix)hm.get(ElastoPlasticConstModel.ALGORIT_MOD)).setElement(i, j, A.getElement(i,j));
              }
          }
          for(int i=0; i<this.getNumInternalVar(mat); i++)
              for(int j=0; j<this.getNumInternalVar(mat); j++)
                 A.setElement(i + am.getNumberOfDualInternalVariables(),j + am.getNumberOfDualInternalVariables(), A.getElement(i + am.getNumberOfDualInternalVariables(),j + am.getNumberOfDualInternalVariables()) + D1.getElement(i,j));

          err = r.norm();
          if((Math.abs(f) <= EP_TOL) && (err <= EP_TOL)){
        	  break; 	  
            }
            if(k > EP_MAX_ITE){
                conv = false;
                throw new ReturnNotAchieved("closest-point");
            }
            
          for(int i=0; i<am.getNumberOfDualInternalVariables(); i++) 
              v.setElement(i,((IVector)hm.get(ElastoPlasticConstModel.dFdSIG)).getElement(i));
          for(int i=0; i<this.getNumInternalVar(mat); i++) 
              v.setElement(i + am.getNumberOfDualInternalVariables(),((IVector)hm.get(ElastoPlasticConstModel.dFdq)).getElement(i));
          aux1 = sel.solverX(A,v);
          hm.put(ElastoPlasticConstModel.DENOM,v.dot(aux1));
          aux2 = sel.solverX(A,r);
          ddg = (f - v.dot(aux2))/((Double)hm.get(ElastoPlasticConstModel.DENOM)).doubleValue();
          for(int i=0; i<am.getNumberOfDualInternalVariables(); i++) 
              v.setElement(i, r.getElement(i) + ddg * ((IVector)hm.get(ElastoPlasticConstModel.dFdSIG)).getElement(i));
          for(int i=0; i<this.getNumInternalVar(mat); i++) 
              v.setElement(i + am.getNumberOfDualInternalVariables(),r.getElement(i + am.getNumberOfDualInternalVariables()) + ddg * ((IVector)hm.get(ElastoPlasticConstModel.dFdq)).getElement(i));
          v = sel.solverX(A,v); 
          for(int i=0; i<am.getNumberOfDualInternalVariables(); i++){
              dep = 0.0;
              for(int j=0; j<am.getNumberOfDualInternalVariables(); j++)
                  dep += c1.getElement(i,j)* v.getElement(j);
              ep.setElement(i,ep.getElement(i) + dep);
          }     
          for(int i=0; i<this.getNumInternalVar(mat); i++){
              dalpha = 0.0;
              for(int j=0; j<this.getNumInternalVar(mat); j++)
                  dalpha += D1.getElement(i,j)* v.getElement(j + am.getNumberOfDualInternalVariables());
              alpha.setElement(i,alpha.getElement(i) + dalpha);
          }          
          hm.put(ElastoPlasticConstModel.PLASTIC_MULTIPLIER,((Double)hm.get(ElastoPlasticConstModel.PLASTIC_MULTIPLIER)).doubleValue()+ ddg);           
          k++;
        }
        while(true);
        if(conv && ((Double)hm.get(ElastoPlasticConstModel.PLASTIC_MULTIPLIER)).doubleValue() > 0.0){           
            hm.put(ElastoPlasticConstModel.ALGORIT_MOD, ((IMatrix)hm.get(ElastoPlasticConstModel.ALGORIT_MOD)).inverse());             
            this.setPlasticVar(ep, alpha, mat, hm);
        }
        else{
        		hm.put(ElastoPlasticConstModel.ALGORIT_MOD,c);
                hm.put(ElastoPlasticConstModel.PLASTIC_MULTIPLIER, 0.0);
        }
        return conv;
    }
    
    /**Returns the state of stress from a given state of strain using the CuttingPlane Plane Algorithm. Evaluates the plastic strains and the internal variables. 
     * @param et The total strain.
     * @param c  The elastic constitutive matrix. 
     * @param c1  The inverse of elastic constitutive matrix.
     * @return Returns the stress vector.
     */
    private boolean CuttingPlane (IVector et, IMatrix c, AnalysisModel am, Material mat, HashMap<Object, Object> hm, HashMap<Object, Object> previous, IVector stress) throws ReturnNotAchieved
    {
        boolean conv = true;
        double f, ddg;
        IMatrix D = new IMatrix(((Integer)hm.get(ElastoPlasticConstModel.DIMA)), ((Integer)hm.get(ElastoPlasticConstModel.DIMA)));
        D.setZero();
        IVector ee = new IVector(am.getNumberOfDualInternalVariables());
        IVector dep = new IVector(am.getNumberOfDualInternalVariables());
        IVector dalpha = new IVector(((Integer)hm.get(ElastoPlasticConstModel.DIMA)));
        IVector q = new IVector(((Integer)hm.get(ElastoPlasticConstModel.DIMA)));
        IVector ep = new IVector(am.getNumberOfDualInternalVariables());
        IVector alpha = new IVector(((Integer)hm.get(ElastoPlasticConstModel.DIMA)));
        IVector w = new IVector(((Integer)hm.get(ElastoPlasticConstModel.DIMA)));
        IVector v = new IVector(am.getNumberOfDualInternalVariables());
        ep = ((IVector)((IVector)previous.get(ElastoPlasticConstModel.PLASTIC_DEFORM)).clone());
        alpha = ((IVector)this.getInternalVar(mat, previous, hm).clone());
        int k = 0;
        do{
	      ee.sub(et,ep);
	      stress.mul(c,ee);
          q = internalVarStress(alpha,mat,hm);
          f = this.yieldFunction(stress,q, am, mat);
          if (k == 0 && f <= EP_TOL) break;
          if (k > 0 && Math.abs(f) <= EP_TOL) break;                   
          if (k > EP_MAX_ITE){
              conv = false;
              throw new ReturnNotAchieved("cutting-plane");              
          }
          
          D = plasticModuli(alpha, mat, hm);
          this.yieldGradStress(stress,q,am,hm);
          this.yieldGradIntVar(stress,q,mat,hm);
          v.mul(c,(IVector)hm.get(ElastoPlasticConstModel.dFdSIG));          
          w.mul(D,(IVector)hm.get(ElastoPlasticConstModel.dFdq));
          hm.put(ElastoPlasticConstModel.DENOM,v.dot((IVector)hm.get(ElastoPlasticConstModel.dFdSIG)) + w.dot((IVector)hm.get(ElastoPlasticConstModel.dFdq)));
          ddg = f /((Double)hm.get(ElastoPlasticConstModel.DENOM)).doubleValue();          
          dep.scale(ddg,(IVector)hm.get(ElastoPlasticConstModel.dFdSIG));
          ep.add(ep,dep);
          dalpha.scale(ddg,(IVector)hm.get(ElastoPlasticConstModel.dFdq));
          alpha.add(alpha,dalpha);
          hm.put(ElastoPlasticConstModel.PLASTIC_MULTIPLIER,((Double)hm.get(ElastoPlasticConstModel.PLASTIC_MULTIPLIER)).doubleValue()+ ddg);
          k++;
        }
        while(true);
        if(conv){
            hm.put(ElastoPlasticConstModel.ALGORIT_MOD,c);
            this.setPlasticVar(ep, alpha, mat,hm);
        }
        return conv;
    }
        
    /** Stores the plastic strains and the internal variables in the interactive variables.*/
    protected abstract void setPlasticVar(IVector ep, IVector alpha, Material mat, HashMap<Object, Object> hm);
    
    /** Returns the matrix of generalized plastic moduli. 
     *@return The matrix of generalized plastic moduli.
     */
    public abstract IMatrix plasticModuli(IVector alpha, Material mat, HashMap<Object, Object> hm);
    
    /** Returns the number of internal variables this constitutive model. 
     *@return The number of internal variables.
     */
    public abstract int getNumInternalVar(Material mat);
    
    /** Returns the yield function value from a given state of stress and internal variable. 
     *@return The yield function value.
     */
    public abstract double yieldFunction(IVector s, IVector q, AnalysisModel am, Material mat);    
        
    /** Returns the internal variables in stress space from a given set of variables in strain space. 
     *@return The internal variables in stress space.
     */
    public abstract IVector internalVarStress(IVector alpha, Material mat, HashMap<Object, Object> hm);
    
    /** Returns the internal variables in strain space this constitutive model. 
     *@return The internal variables in strain space.
     */
    public abstract IVector getInternalVar(Material mat, HashMap<Object, Object> previous, HashMap<Object, Object> hm);
    
    /**Returns the Hessian of yield surface w.r.t. the stress components and internal variables in stress space.
     * @param s The stress vector.
     * @param q The internal variables in stress space. 
     * @return Returns the Hessian of yield surface.
     */
    public abstract IMatrix yieldHessian(IVector s, IVector q, AnalysisModel am, HashMap<Object, Object> hm);        
        
    /** Returns the gradient of yield surface w.r.t. internal variables in stress space. 
     *@return The gradient of yield surface w.r.t. internal variables in stress space.
     */
    public abstract void yieldGradIntVar(IVector s, IVector q, Material mat, HashMap<Object, Object> hm);       
    
    /** Returns the gradient of yield surface w.r.t. the stress components. 
     *@return The gradient of yield surface w.r.t. the stress components.
     */
    public abstract void yieldGradStress(IVector s, IVector q, AnalysisModel am, HashMap<Object, Object> hm);
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#mountDualInternalVariableVector(br.ufmg.dees.insane.util.IVector, br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap)
     */
    public IVector mountDualInternalVariableVector(IVector e, ContinuousPointModel am, Material mat, HashMap<Object, Object> mp, HashMap<Object, Object> pr) {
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
    public IMatrix mountC(ContinuousPointModel am, Material mat, HashMap<Object, Object> mp) {
    	return null;
    }
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#check(br.ufmg.dees.insane.analysisModel.AnalysisModel)
     */
    public void check(ContinuousPointModel am) throws ContinuousPointModelNotValid {
    }    
    
}

final class ReturnNotAchieved extends Exception{
    /**
     * Comment for <code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 1L;
    
    ReturnNotAchieved(String message){
        super("Return not achieved with the" + message + "algorithm");
    }
}
