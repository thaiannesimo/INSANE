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
	
	// COLOCAR dv, dt, dd, kv, kd, kt como variáveis da classe microplane, pois cada microplano vai precisar guardar o seu
	
	
	
	/** The components of normal vector to microplane and the weigth to numeric integration.*/
	double n1,n2,n3, wgt;
	
	/** The label of this microplane.*/
	private int label;
	
	double[][] mtrx21 = new double[21][4];{
	mtrx21[0][0] = 1.000000000000;   mtrx21[0][1] =0.000000000000;  mtrx21[0][2] =0.000000000000;  mtrx21[0][3] =0.0265214244093;
	mtrx21[1][0] = 0.000000000000;   mtrx21[1][1] =1.000000000000;  mtrx21[1][2] =0.000000000000;  mtrx21[1][3] =0.0265214244093;
	mtrx21[2][0] = 0.000000000000;   mtrx21[2][1] =0.000000000000;  mtrx21[2][2] =1.000000000000;  mtrx21[2][3] =0.0265214244093;
	mtrx21[3][0] = 0.707106781187;   mtrx21[3][1] =0.707106781187;  mtrx21[3][2] =0.000000000000;  mtrx21[3][3] =0.0199301476312;
	mtrx21[4][0] = 0.707106781187;   mtrx21[4][1] =-0.707106781187; mtrx21[4][2] =0.000000000000;  mtrx21[4][3] =0.0199301476312;
	mtrx21[5][0] = 0.707106781187;   mtrx21[5][1] =0.000000000000;  mtrx21[5][2] =0.707106781187;  mtrx21[5][3] =0.0199301476312;
	mtrx21[6][0] = 0.707106781187;   mtrx21[6][1] =0.000000000000;  mtrx21[6][2] =-0.707106781187; mtrx21[6][3] =0.0199301476312;
	mtrx21[7][0] = 0.000000000000;   mtrx21[7][1] =0.707106781187;  mtrx21[7][2] =0.707106781187;  mtrx21[7][3] =0.0199301476312;
	mtrx21[8][0] = 0.000000000000;   mtrx21[8][1] =0.707106781187;  mtrx21[8][2] =-0.707106781187; mtrx21[8][3] =0.0199301476312;
	mtrx21[9][0] = 0.387907304067;   mtrx21[9][1] =0.387907304067;  mtrx21[9][2] =0.836095596749;  mtrx21[9][3] =0.0250712367487;
	mtrx21[10][0] = 0.387907304067;  mtrx21[10][1] =0.387907304067; mtrx21[10][2] =-0.836095596749;mtrx21[10][3] =0.0250712367487;
	mtrx21[11][0] = 0.387907304067;  mtrx21[11][1] =-0.387907304067;mtrx21[11][2] =0.836095596749; mtrx21[11][3] =0.0250712367487;
	mtrx21[12][0] = 0.387907304067;  mtrx21[12][1] =-0.387907304067;mtrx21[12][2] =-0.836095596749;mtrx21[12][3] =0.0250712367487;
	mtrx21[13][0] = 0.387907304067;  mtrx21[13][1] =0.836095596749; mtrx21[13][2] =0.387907304067; mtrx21[13][3] =0.0250712367487;
	mtrx21[14][0] = 0.387907304067;  mtrx21[14][1] =0.836095596749; mtrx21[14][2] =-0.387907304067;mtrx21[14][3] =0.0250712367487;
	mtrx21[15][0] = 0.387907304067;  mtrx21[15][1] =-0.836095596749;mtrx21[15][2] =0.387907304067; mtrx21[15][3] =0.0250712367487;
	mtrx21[16][0] = 0.387907304067;  mtrx21[16][1] =-0.836095596749;mtrx21[16][2] =-0.387907304067;mtrx21[16][3] =0.0250712367487;
	mtrx21[17][0] = 0.836095596749;  mtrx21[17][1] =0.387907304067; mtrx21[17][2] =0.387907304067; mtrx21[17][3] =0.0250712367487;
	mtrx21[18][0] = 0.836095596749;  mtrx21[18][1] =0.387907304067; mtrx21[18][2] =-0.387907304067;mtrx21[18][3] =0.0250712367487;
	mtrx21[19][0] = 0.836095596749;  mtrx21[19][1] =-0.387907304067;mtrx21[19][2] =0.387907304067; mtrx21[19][3] =0.0250712367487;
	mtrx21[20][0] = 0.836095596749;  mtrx21[20][1] =-0.387907304067;mtrx21[20][2] =-0.387907304067;mtrx21[20][3] =0.0250712367487;}
	
	double[][] mtrx33 = new double[33][4];{
    mtrx33[0][0] = 1.000000000000;   mtrx33[0][1] =0.000000000000;  mtrx33[0][2] =0.000000000000;  mtrx33[0][3] =0.0098535399343;
    mtrx33[1][0] = 0.000000000000;   mtrx33[1][1] =1.000000000000;  mtrx33[1][2] =0.000000000000;  mtrx33[1][3] =0.0098535399343;
    mtrx33[2][0] = 0.000000000000;   mtrx33[2][1] =0.000000000000;  mtrx33[2][2] =1.000000000000;  mtrx33[2][3] =0.0098535399343;
    mtrx33[3][0] = 0.707106781187;   mtrx33[3][1] =0.707106781187;  mtrx33[3][2] =0.000000000000;  mtrx33[3][3] =0.0162969685886;
    mtrx33[4][0] = 0.707106781187;   mtrx33[4][1] =-0.707106781187; mtrx33[4][2] =0.000000000000;  mtrx33[4][3] =0.0162969685886;
    mtrx33[5][0] = 0.707106781187;   mtrx33[5][1] =0.000000000000;  mtrx33[5][2] =0.707106781187;  mtrx33[5][3] =0.0162969685886;
    mtrx33[6][0] = 0.707106781187;   mtrx33[6][1] =0.000000000000;  mtrx33[6][2] =-0.707106781187; mtrx33[6][3] =0.0162969685886;
    mtrx33[7][0] = 0.000000000000;   mtrx33[7][1] =0.707106781187;  mtrx33[7][2] =0.707106781187;  mtrx33[7][3] =0.0162969685886;
    mtrx33[8][0] = 0.000000000000;   mtrx33[8][1] =0.707106781187;  mtrx33[8][2] =-0.707106781187; mtrx33[8][3] =0.0162969685886;
    mtrx33[9][0] = 0.933898956394;   mtrx33[9][1] =0.357537045978;  mtrx33[9][2] =0.000000000000;  mtrx33[9][3] =0.0134788844008;
    mtrx33[10][0] = 0.933898956394;  mtrx33[10][1] =-0.357537045978;mtrx33[10][2] =0.000000000000; mtrx33[10][3] =0.0134788844008;
    mtrx33[11][0] = 0.357537045978;  mtrx33[11][1] =0.933898956394; mtrx33[11][2] =0.000000000000; mtrx33[11][3] =0.0134788844008;
    mtrx33[12][0] = 0.357537045978;  mtrx33[12][1] =-0.933898956394;mtrx33[12][2] =0.000000000000; mtrx33[12][3] =0.0134788844008;
    mtrx33[13][0] = 0.933898956394;  mtrx33[13][1] =0.000000000000; mtrx33[13][2] =0.357537045978; mtrx33[13][3] =0.0134788844008;
    mtrx33[14][0] = 0.933898956394;  mtrx33[14][1] =0.000000000000; mtrx33[14][2] =-0.357537045978;mtrx33[14][3] =0.0134788844008;
    mtrx33[15][0] = 0.357537045978;  mtrx33[15][1] =0.000000000000; mtrx33[15][2] =0.933898956394; mtrx33[15][3] =0.0134788844008;
    mtrx33[16][0] = 0.357537045978;  mtrx33[16][1] =0.000000000000; mtrx33[16][2] =-0.933898956394;mtrx33[16][3] =0.0134788844008;
    mtrx33[17][0] = 0.000000000000;  mtrx33[17][1] =0.933898956394; mtrx33[17][2] =0.357537045978; mtrx33[17][3] =0.0134788844008;
    mtrx33[18][0] = 0.000000000000;  mtrx33[18][1] =0.933898956394; mtrx33[18][2] =-0.357537045978;mtrx33[18][3] =0.0134788844008;
    mtrx33[19][0] = 0.000000000000;  mtrx33[19][1] =0.357537045978; mtrx33[19][2] =0.933898956394; mtrx33[19][3] =0.0134788844008;
    mtrx33[20][0] = 0.000000000000;  mtrx33[20][1] =0.357537045978; mtrx33[20][2] =-0.933898956394;mtrx33[20][3] =0.0134788844008;
    mtrx33[21][0] = 0.437263676092;  mtrx33[21][1] =0.437263676092; mtrx33[21][2] =0.785875915868; mtrx33[21][3] =0.0175759912988;
    mtrx33[22][0] = 0.437263676092;  mtrx33[22][1] =0.437263676092; mtrx33[22][2] =-0.785875915868;mtrx33[22][3] =0.0175759912988;
    mtrx33[23][0] = 0.437263676092;  mtrx33[23][1] =-0.437263676092;mtrx33[23][2] =0.785875915868; mtrx33[23][3] =0.0175759912988;
    mtrx33[24][0] = 0.437263676092;  mtrx33[24][1] =-0.437263676092;mtrx33[24][2] =-0.785875915868;mtrx33[24][3] =0.0175759912988;
    mtrx33[25][0] = 0.437263676092;  mtrx33[25][1] =0.785875915868; mtrx33[25][2] =0.437263676092; mtrx33[25][3] =0.0175759912988;
    mtrx33[26][0] = 0.437263676092;  mtrx33[26][1] =0.785875915868; mtrx33[26][2] =-0.437263676092;mtrx33[26][3] =0.0175759912988;
    mtrx33[27][0] = 0.437263676092;  mtrx33[27][1] =-0.785875915868;mtrx33[27][2] =0.437263676092; mtrx33[27][3] =0.0175759912988;
    mtrx33[28][0] = 0.437263676092;  mtrx33[28][1] =-0.785875915868;mtrx33[28][2] =-0.437263676092;mtrx33[28][3] =0.0175759912988;
    mtrx33[29][0] = 0.785875915868;  mtrx33[29][1] =0.437263676092; mtrx33[29][2] =0.437263676092; mtrx33[29][3] =0.0175759912988;
    mtrx33[30][0] = 0.785875915868;  mtrx33[30][1] =0.437263676092; mtrx33[30][2] =-0.437263676092;mtrx33[30][3] =0.0175759912988;
    mtrx33[31][0] = 0.785875915868;  mtrx33[31][1] =-0.437263676092;mtrx33[31][2] =0.437263676092; mtrx33[31][3] =0.0175759912988;
    mtrx33[32][0] = 0.785875915868;  mtrx33[32][1] =-0.437263676092;mtrx33[32][2] =-0.437263676092;mtrx33[32][3] =0.0175759912988;}
	
	/**Constructs a Microplane Constitutive Model.*/ 
	public Microplane(){
		
	}
	/** 
 	 * Sets the label, the components of normal vector and the weigth to numeric integration of this microplane.
 	 * @param numMaxMicroplanes The maximum number of microplanes.
 	 * @param currentMicroplane The current microplane.
 	 */ 
    public Microplane(int numMaxMicroplanes, int currentMicroplane) {
  	  if ( numMaxMicroplanes == 21 )
      {
  		this.setLabel(currentMicroplane);
  		this.n1 = this.mtrx21[currentMicroplane][0];
  		this.n2 = this.mtrx21[currentMicroplane][1];
  		this.n3 = this.mtrx21[currentMicroplane][2];
  		this.wgt =this.mtrx21[currentMicroplane][3];
      }
  	if ( numMaxMicroplanes == 33 )
      {
  		this.setLabel(currentMicroplane);
  		this.n1 = this.mtrx33[currentMicroplane][0];
  		this.n2 = this.mtrx33[currentMicroplane][1];
  		this.n3 = this.mtrx33[currentMicroplane][2];
  		this.wgt =this.mtrx33[currentMicroplane][3];
      }
    	
    }
    
    /** Returns the label of this microplane.
	*@return The label of this microplane.
	*/
    public int getLabel() {
    	return this.label;
        }

    /** 
	 * Sets the label of this microplane.
	 * @param lb  The label of this microplane.	 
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
    
    /** Returns the volumetric projection vector.
     * @return The volumetric projection vector.
     */
    public IVector getV(){
    	IVector V = new IVector(6);
    	V.setElement(0,1.0/3.0); //s11
    	V.setElement(1,1.0/3.0); //s22
    	V.setElement(2,1.0/3.0); //s33
    	return V;
    }
    
    /** Returns the deviatoric projection vector.
     * @return The deviatoric projection vector.
     */
    public IVector getD(){
    	IVector D = new IVector(6);
    	D.setElement(0, this.n1 * this.n1 - 1.0/3.0); //s11
    	D.setElement(1, this.n2 * this.n2 - 1.0/3.0); //s22
    	D.setElement(2, this.n3 * this.n3 - 1.0/3.0); //s33
    	D.setElement(3, this.n1 * this.n2); //s12
    	D.setElement(4, this.n1 * this.n3); //s13
    	D.setElement(5, this.n2 * this.n3); //s23
    	return D;
    }
    
    /** Returns the result of multiplying the tangential projection tensor with stress vector.
     * @return The result of multiplying the tangential projection tensor with stress vector.
     */
    public IMatrix getTmulStress(IVector s, AnalysisModel am, Material mat){
    	IMatrix TmulStress = new IMatrix(3,3);         	
    	TmulStress.setElement(0, 0, (this.n1 - this.n1 * this.n1 * this.n1)* s.getElement(0) + (-this.n1 * this.n2 * this.n1)* s.getElement(1) + (-this.n1 * this.n3 * this.n1)* s.getElement(2));
    	TmulStress.setElement(1, 0, (-this.n2 * this.n1 * this.n1)* s.getElement(0) + (this.n1 - this.n2 * this.n2 * this.n1)* s.getElement(1) + (-this.n2 * this.n3 * this.n1)* s.getElement(2));
    	TmulStress.setElement(2, 0, (-this.n3 * this.n1 * this.n1)* s.getElement(0) +  (-this.n3 * this.n2 * this.n1)* s.getElement(1) + (this.n1 - this.n3 * this.n3 * this.n1)* s.getElement(2));    	
    	TmulStress.setElement(0, 1, (this.n2 - this.n1 * this.n1 * this.n2)* s.getElement(0) + (-this.n1 * this.n2 * this.n2)* s.getElement(1) + (-this.n1 * this.n3 * this.n2)* s.getElement(2));
    	TmulStress.setElement(1, 1, (-this.n2 * this.n1 * this.n2)* s.getElement(0) + (this.n2 - this.n2 * this.n2 * this.n2)* s.getElement(1) + (-this.n2 * this.n3 * this.n2)* s.getElement(2));
    	TmulStress.setElement(2, 1, (-this.n3 * this.n1 * this.n2)* s.getElement(0) + (-this.n3 * this.n2 * this.n2)* s.getElement(1) + (this.n2 - this.n3 * this.n3 * this.n2)* s.getElement(2));    	
    	TmulStress.setElement(0, 2, (this.n3 - this.n1 * this.n1 * this.n3)* s.getElement(0) + (-this.n1 * this.n2 * this.n3)* s.getElement(1) + (- this.n1 * this.n3 * this.n3)* s.getElement(2));
    	TmulStress.setElement(1, 2, (-this.n2 * this.n1 * this.n3)* s.getElement(0) + (this.n3 - this.n2 * this.n2 * this.n3)* s.getElement(1) + (- this.n2 * this.n3 * this.n3)* s.getElement(2));
    	TmulStress.setElement(2, 2, (-this.n3 * this.n1 * this.n3)* s.getElement(0) + (-this.n3 * this.n2 * this.n3)* s.getElement(1) + (this.n3 - this.n3 * this.n3 * this.n3)* s.getElement(2));
    	return TmulStress;
    }
    
    /** Returns the result of multiplying the tangential projection symmetric tensor with stress vector.
     * @return The result of multiplying the tangential projection symmetric tensor with stress vector.
     */
    public IVector getTSimMulStress(IVector s){
    	IVector TSimMulStress = new IVector(6);         	
    	TSimMulStress.setElement(0, (this.n1 - this.n1 * this.n1 * this.n1)* s.getElement(0) + (-this.n1 * this.n2 * this.n1)* s.getElement(1) + (-this.n1 * this.n3 * this.n1)* s.getElement(2));	//s11
    	TSimMulStress.setElement(1, (-this.n2 * this.n1 * this.n2)* s.getElement(0) + (this.n2 - this.n2 * this.n2 * this.n2)* s.getElement(1) + (-this.n2 * this.n3 * this.n2)* s.getElement(2));	//s22
    	TSimMulStress.setElement(2, (-this.n3 * this.n1 * this.n3)* s.getElement(0) + (-this.n3 * this.n2 * this.n3)* s.getElement(1) + (this.n3 - this.n3 * this.n3 * this.n3)* s.getElement(2));	//s33
    	TSimMulStress.setElement(3, 0.5*(this.n2 - 2.0*this.n2 * this.n1 * this.n1)* s.getElement(0) + 0.5*(this.n1 - 2.0*this.n2 * this.n2 * this.n1)* s.getElement(1) + (-this.n2 * this.n3 * this.n1)* s.getElement(2));	//s12
    	TSimMulStress.setElement(4, 0.5*(this.n3 - 2.0*this.n3 * this.n1 * this.n1)* s.getElement(0) +  (-this.n3 * this.n2 * this.n1)* s.getElement(1) + 0.5*(this.n1 - 2.0*this.n3 * this.n3 * this.n1)* s.getElement(2));	//s13
    	TSimMulStress.setElement(5, (-this.n2 * this.n1 * this.n3)* s.getElement(0) + 0.5*(this.n3 - 2.0*this.n2 * this.n2 * this.n3)* s.getElement(1) + 0.5*(this.n2 - 2.0*this.n2 * this.n3 * this.n3)* s.getElement(2));	//s23
    	return TSimMulStress;
    }

}
