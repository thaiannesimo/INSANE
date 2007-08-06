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

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;

public class Microplane {
	
	/** The components of normal vector to microplane.*/
	double n1,n2,n3;
	
	/** Represents the most severe volumetric strain in the history of this microplane.*/ 
    private double kv;    
    
    /** Represents the most severe deviatoric strain in the history of this microplane.*/ 
    private double kd;    
    
    /** Represents the most severe tangential strain in the history of this microplane.*/ 
    private double kt;
    
    /**The MateriaL of this Microplane.*/
	protected Material material;
	
	/**Constructs a Microplane Constitutive Model.*/    
    public Microplane()
    {
    }	
	
	/** Returns the volumetric strain this microplane.
	 * @param e A vector representing the material point internal variable.
	 * @param am The analysis model of the constitutiveModel owner.
	 * @param mat The material of the constitutiveModel owner. 
     * @return The volumetric strain this microplane.
     */
    protected double getVolDef(IVector e, AnalysisModel am, Material mat ){
    	IMatrix def = am.getInternalVariablesTensor(e, mat.getPs());
    	return (def.getElement(0,0)+ def.getElement(1,1)+ def.getElement(2,2))/3.0;   	
    }
    
    /** Returns the desviadora strain this microplane.
	 * @param e A vector representing the material point internal variable.
	 * @param am The analysis model of the constitutiveModel owner.
	 * @param mat The material of the constitutiveModel owner. 
     * @return The desviadora strain this microplane.
     */
    protected double getDevDef(IVector e, AnalysisModel am, Material mat ){
    	IMatrix def = am.getInternalVariablesTensor(e, mat.getPs());
    	double dn  =   def.getElement(0,0)*this.n1*this.n1  +   def.getElement(0,1)*this.n1*this.n2  +   def.getElement(0,2)*this.n1*this.n3  +
    	def.getElement(1,0)*this.n2*this.n1  +   def.getElement(1,1)*this.n2*this.n2  +   def.getElement(1,2)*this.n2*this.n3  +
        def.getElement(2,0)*this.n3*this.n1  + def.getElement(2,1)*this.n3*this.n2  + def.getElement(2,2)*this.n3*this.n3;
    	return (dn - this.getVolDef(e, am, mat));    	
    }
    
    /** Returns the tangential strain vector this microplane.
	 * @param e A vector representing the material point internal variable.
	 * @param am The analysis model of the constitutiveModel owner.
	 * @param mat The material of the constitutiveModel owner. 
     * @return The tangential strain vector this microplane.
     */
    protected IVector getTanDef(IVector e, AnalysisModel am, Material mat ){
    	IVector TanDef = new IVector(3);
    	IMatrix def = am.getInternalVariablesTensor(e, mat.getPs());
    	double dn  =   def.getElement(0,0)*this.n1*this.n1  +   def.getElement(0,1)*this.n1*this.n2  +   def.getElement(0,2)*this.n1*this.n3  +
    	def.getElement(1,0)*this.n2*this.n1  +   def.getElement(1,1)*this.n2*this.n2  +   def.getElement(1,2)*this.n2*this.n3  +
        def.getElement(2,0)*this.n3*this.n1  + def.getElement(2,1)*this.n3*this.n2  + def.getElement(2,2)*this.n3*this.n3;
    	TanDef.setElement(0, (def.getElement(0,0)*this.n1  +   def.getElement(0,1)*this.n2  +   def.getElement(0,2)*this.n3)-dn*this.n1); 
    	TanDef.setElement(1, (def.getElement(1,0)*this.n1  +   def.getElement(1,1)*this.n2  +   def.getElement(1,2)*this.n3)-dn*this.n2);
    	TanDef.setElement(2, (def.getElement(2,0)*this.n1  + def.getElement(2,1)*this.n2  + def.getElement(2,2)*this.n3)-dn*this.n3);
    	return TanDef;    	
    }
    
    /**
     * @param newkv The kv to set.
     */
    public void setkv(double newkv){
    	this.kv = newkv;
    }
    
    /**
     * @return Returns the kv.
     */
    public double getkv(){
    	return kv;
    }
    
    /**
     * @param newkd The kd to set.
     */
    public void setkd(double newkd){
    	this.kd = newkd;
    }
    
    /**
     * @return Returns the kd.
     */
    public double getkd(){
    	return kd;
    }
    
    /**
     * @param newkt The kt to set.
     */
    public void setkt(double newkt){
    	this.kt = newkt;
    }
    
    /**
     * @return Returns the kt.
     */
    public double getkt(){
    	return kt;
    }
    

}
