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
	
    /**The MateriaL of this Microplane.*/
	protected Material material;
	
	/** The number of this microplane.*/
	private int label;
	
	/**Constructs a Microplane Constitutive Model.*/    
    public Microplane()
    {
    }
    
    /** Returns the number of this microplane.
	*@return a The number of this microplane.
	*/
    public int getLabel() {
    	return this.label;
        }

    /** 
	 * Sets the number of this microplane.
	 * @param a  The number of this microplane.	 
	 */  
     public void setLabel(int lb) {
    	 this.label = lb;
        }
	
	/** Returns the volumetric strain this microplane.
	 * @param e A vector representing the material point internal variable.
	 * @param am The analysis model of the constitutiveModel owner.
	 * @param mat The material of the constitutiveModel owner. 
     * @return The volumetric strain this microplane.
     */
    public double getVolDef(IVector e, AnalysisModel am, Material mat ){
    	IMatrix def = am.getInternalVariablesTensor(e, mat.getPs());
    	return (def.getElement(0,0)+ def.getElement(1,1)+ def.getElement(2,2))/3.0;   	
    }
    
    /** Returns the deviatoric strain this microplane.
	 * @param e A vector representing the material point internal variable.
	 * @param am The analysis model of the constitutiveModel owner.
	 * @param mat The material of the constitutiveModel owner. 
     * @return The deviatoric strain this microplane.
     */
    public double getDevDef(IVector e, AnalysisModel am, Material mat ){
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
    public IVector getTanDef(IVector e, AnalysisModel am, Material mat ){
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
    
    /** Returns the volumetric projection tensor.
     * @return The volumetric projection tensor.
     */
    public IMatrix getV(){
    	IMatrix V = new IMatrix(3,3);
    	V.setZero();
    	for(int i=0; i<2; i++)
    		for(int j=0; j<2; j++)
    			if (i == j)V.setElement(i, j, 1.0/3.0); 
    	return V;
    }
    
    /** Returns the deviatoric projection tensor.
     * @return The deviatoric projection tensor.
     */
    public IMatrix getD(){
    	IMatrix D = new IMatrix(3,3);
    	D.setZero();
    	D.setElement(0, 0, this.n1 * this.n1 - 1.0/3.0);
    	D.setElement(0, 1, this.n1 * this.n2);
    	D.setElement(0, 2, this.n1 * this.n3);
    	D.setElement(1, 0, this.n2 * this.n1);
    	D.setElement(1, 1, this.n2 * this.n2 - 1.0/3.0);
    	D.setElement(1, 2, this.n2 * this.n3);
    	D.setElement(2, 0, this.n3 * this.n1);
    	D.setElement(2, 1, this.n3 * this.n2);
    	D.setElement(2, 2, this.n3 * this.n3 - 1.0/3.0);
    	return D;
    }
    
    /** Returns the tangential projection tensor.
     * @return The tangential projection tensor.
     */
    public IMatrix getT(){
    	IMatrix T = new IMatrix(3,3);         	
    	T.setElement(0, 0, (this.n1 - this.n1 * this.n1 * this.n1) - this.n1 * this.n1 * this.n2 - this.n1 * this.n1 * this.n3);
    	T.setElement(0, 1, 0.5 * (this.n2 - 2.0*this.n1 * this.n2 * this.n1) + 0.5 * (this.n1 - 2.0*this.n1 * this.n2 * this.n2) - this.n1 * this.n2 * this.n3);
    	T.setElement(0, 2, 0.5 * (this.n3 - 2.0*this.n1 * this.n3 * this.n1) - this.n1 * this.n3 * this.n2 + 0.5 * (this.n1 - 2.0*this.n1 * this.n3 * this.n3));    	
    	T.setElement(1, 0, 0.5 * (this.n2 - 2.0*this.n2 * this.n1 * this.n1) + 0.5 * (this.n1 - 2.0*this.n2 * this.n1 * this.n2) - this.n2 * this.n1 * this.n3);
    	T.setElement(1, 1, - this.n2 * this.n2 * this.n1 + (this.n2 - this.n2 * this.n2 * this.n2) - this.n2 * this.n2 * this.n3);
    	T.setElement(1, 2, - this.n2 * this.n3 * this.n1 + 0.5 * (this.n3 - 2.0*this.n2 * this.n3 * this.n2) + 0.5 * (this.n2 - 2.0*this.n2 * this.n3 * this.n3));    	
    	T.setElement(2, 0, 0.5 * (this.n3 - 2.0*this.n3 * this.n1 * this.n1) - this.n3 * this.n1 * this.n2 + 0.5 * (this.n1 - 2.0*this.n3 * this.n1 * this.n3));
    	T.setElement(2, 1, - this.n3 * this.n2 * this.n1 + 0.5 * (this.n3 - 2.0*this.n3 * this.n2 * this.n2) + 0.5 * (this.n2 - 2.0*this.n3 * this.n2 * this.n3));
    	T.setElement(2, 2, - this.n3 * this.n3 * this.n1 - this.n3 * this.n3 * this.n2 + (this.n3 - this.n3 * this.n3 * this.n3));
    	return T;
    }
    
    

}
