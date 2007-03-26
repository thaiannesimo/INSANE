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
package br.ufmg.dees.insane.model.femModel.problemDriver;

import java.io.Serializable;

import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.element.ThinPlateElement;
import br.ufmg.dees.insane.shape.Shape;
import br.ufmg.dees.insane.util.IMatrix;

/** 
 * A class representing HCTProblemDriver
 *
 * @author Samir
 * @since 27/09/2006
 */

public class HCTKirchhoffThinPlate extends KirchhoffThinPlate implements Serializable {
	 
	private static final long serialVersionUID = 1L;
	private Shape shape;
	
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver#getC(br.ufmg.dees.insane.model.femModel.element.Element)
	 */
	public IMatrix getC(Element e) {
//		String test = "";
//		for (int i = 2; i < 100; i++) {
//			String label = e.getLabel();
//			Integer n = i;
//			String name = n.toString();
//			if(label.equals(name)){
//				test = "true";
//				i = 100;
//			}else{
//				test = "false";
//			}
//			i++;
//		}
	    int numberOfDegreesOfFreedom = ((ThinPlateElement)e).getNumberOfDegreesOfFreedom();
	    IMatrix cartesianNodalCoordsMatrix = ((ThinPlateElement)e).getCartesianNodalCoordsMatrix();
	    shape = e.getShape();    
	    
	    // coordenadas de área dos nós do elemento
	    double[] naturalCoordsNo0 = new double[2];    naturalCoordsNo0[0]=1.0/3.0;    naturalCoordsNo0[1]=1.0/3.0;
	    double[] naturalCoordsNo1 = new double[2];    naturalCoordsNo1[0]=1;          naturalCoordsNo1[1]=0;
	    double[] naturalCoordsNo2 = new double[2];    naturalCoordsNo2[0]=0;          naturalCoordsNo2[1]=1;
	    double[] naturalCoordsNo3 = new double[2];    naturalCoordsNo3[0]=0;          naturalCoordsNo3[1]=0;

	    // Equação (19) avaliada em cada nó de cada subtriângulo
	    IMatrix Tn1 = this.getTn(naturalCoordsNo2,naturalCoordsNo3,naturalCoordsNo0,cartesianNodalCoordsMatrix,0);	    
	    IMatrix Tn2 = this.getTn(naturalCoordsNo3,naturalCoordsNo1,naturalCoordsNo0,cartesianNodalCoordsMatrix,12);	    
	    IMatrix Tn3 = this.getTn(naturalCoordsNo1,naturalCoordsNo2,naturalCoordsNo0,cartesianNodalCoordsMatrix,24);	    
	    
		double x1 = cartesianNodalCoordsMatrix.getElement(0,0);  double y1 = cartesianNodalCoordsMatrix.getElement(0,1);
		double x2 = cartesianNodalCoordsMatrix.getElement(1,0);  double y2 = cartesianNodalCoordsMatrix.getElement(1,1);
		double x3 = cartesianNodalCoordsMatrix.getElement(2,0);  double y3 = cartesianNodalCoordsMatrix.getElement(2,1);
		
		@SuppressWarnings("unused") double c1 = 0.0;
		@SuppressWarnings("unused") double c2 = 0.0;	
		@SuppressWarnings("unused") double c3 = 0.0;
		
		if((x3-x2)==0){
			if(y3>y2){
				c1=1;
			} else{
				c1=-1;
			}
		} else {
			if(x3>x2){
				c1=1;
			} else{
				c1=-1;
			}
		}
        
		if((x1-x3)==0){
			if(y3>y1){
				c2=1;
			} else{
				c2=-1;
			}
		} else {
			if(x1>x3){
				c2=1;
			} else{
				c2=-1;
			}
		}

		if((x2-x1)==0){
			if(y2>y1){
				c3=1;
			} else{
				c3=-1;
			}
		} else {
			if(x2>x1){
				c3=1;
			} else{
				c3=-1;
			}
		}
		
//		for (int i = 0; i < 9; i++) {
//			Tn1.setElement(i,10,Tn1.getElement(i,10)*c1);
//			Tn2.setElement(i,10,Tn2.getElement(i,10)*c1);
//			Tn3.setElement(i,10,Tn3.getElement(i,10)*c1);
//
//			Tn1.setElement(i,11,Tn1.getElement(i,11)*c2);
//			Tn2.setElement(i,11,Tn2.getElement(i,11)*c2);
//			Tn3.setElement(i,11,Tn3.getElement(i,11)*c2);
//			
//			Tn1.setElement(i,9,Tn1.getElement(i,9)*c3);
//			Tn2.setElement(i,9,Tn2.getElement(i,9)*c3);
//			Tn3.setElement(i,9,Tn3.getElement(i,9)*c3);
//			
////			Tn1.setElement(i,1,Tn1.getElement(i,1)*c1);
////			Tn2.setElement(i,1,Tn2.getElement(i,1)*c1);
////			Tn3.setElement(i,1,Tn3.getElement(i,1)*c1);
////
////			Tn1.setElement(i,2,Tn1.getElement(i,2)*c1);
////			Tn2.setElement(i,2,Tn2.getElement(i,2)*c1);
////			Tn3.setElement(i,2,Tn3.getElement(i,2)*c1);
////
////			Tn1.setElement(i,4,Tn1.getElement(i,4)*c2);
////			Tn2.setElement(i,4,Tn2.getElement(i,4)*c2);
////			Tn3.setElement(i,4,Tn3.getElement(i,4)*c2);
////			
////			Tn1.setElement(i,5,Tn1.getElement(i,5)*c2);
////			Tn2.setElement(i,5,Tn2.getElement(i,5)*c2);
////			Tn3.setElement(i,5,Tn3.getElement(i,5)*c2);
////			
////			Tn1.setElement(i,7,Tn1.getElement(i,7)*c3);
////			Tn2.setElement(i,7,Tn2.getElement(i,7)*c3);
////			Tn3.setElement(i,7,Tn3.getElement(i,7)*c3);
////
////			Tn1.setElement(i,8,Tn1.getElement(i,8)*c3);
////			Tn2.setElement(i,8,Tn2.getElement(i,8)*c3);
////			Tn3.setElement(i,8,Tn3.getElement(i,8)*c3);
//		}
		
	    // Espessura e propriedades do material da placa
	    double t = ((ThinPlateElement)e).getThickness();
	    double E = ((ThinPlateElement)e).getYoungsModulus();
	    double v = ((ThinPlateElement)e).getPoissonsRatio();

	    // Matrizes de rigidez dos subtriangulos
	    IMatrix stiffnessMatrix1 = new IMatrix(numberOfDegreesOfFreedom,numberOfDegreesOfFreedom);    stiffnessMatrix1.setZero();
		IMatrix stiffnessMatrix2 = new IMatrix(numberOfDegreesOfFreedom,numberOfDegreesOfFreedom);    stiffnessMatrix2.setZero();
		IMatrix stiffnessMatrix3 = new IMatrix(numberOfDegreesOfFreedom,numberOfDegreesOfFreedom);    stiffnessMatrix3.setZero();
		
		// Matriz de rigidez do elemento
		IMatrix finalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom,numberOfDegreesOfFreedom);     finalStiffnessMatrix.setZero();

		// Matriz das propriedade constitutivas
		IMatrix G = new IMatrix(9,9);     G.setZero();
	    G = this.getG(E,v,t,cartesianNodalCoordsMatrix);
	    
	    IMatrix auxSM1 = new IMatrix(Tn1.getNumCol(),G.getNumRow());   auxSM1.setZero();
	    auxSM1.mulTransposeLeft(Tn1,G);
		stiffnessMatrix1.mul(auxSM1,Tn1);

	    IMatrix auxSM2 = new IMatrix(Tn2.getNumCol(),G.getNumRow());   auxSM2.setZero();
	    auxSM2.mulTransposeLeft(Tn2,G);
		stiffnessMatrix2.mul(auxSM2,Tn2);

	    IMatrix auxSM3 = new IMatrix(Tn3.getNumCol(),G.getNumRow());   auxSM3.setZero();
	    auxSM3.mulTransposeLeft(Tn3,G);
		stiffnessMatrix3.mul(auxSM3,Tn3);

		finalStiffnessMatrix.add(stiffnessMatrix1);
		finalStiffnessMatrix.add(stiffnessMatrix2);
		finalStiffnessMatrix.add(stiffnessMatrix3);
//		if(test.equals("true")){
//			IMatrix aux = new IMatrix(12,12); aux.setZero();
//			IMatrix aux2 = new IMatrix(12,12); aux2.setZero();
//			aux.mulTransposeLeft(this.T(),finalStiffnessMatrix);
//			aux2.mul(aux,this.T());
//			return(aux2);
//		} else{
			return(finalStiffnessMatrix);
//		}
	}
	
	private IMatrix getTn(double[] nC1, double[] nC2, double[] nC3, IMatrix cN, int k){
        IMatrix secondDerivedShapeFunction1 = shape.getSecondDerivedShapeFunction(nC1, cN);
        IMatrix secondDerivedShapeFunction2 = shape.getSecondDerivedShapeFunction(nC2, cN);
        IMatrix secondDerivedShapeFunction3 = shape.getSecondDerivedShapeFunction(nC3, cN);
	    IMatrix Tn = new IMatrix(9,12);   Tn.setZero();
        for (int i = 0; i < 12; i++) {
			Tn.setElement(0,i,secondDerivedShapeFunction1.getElement(0,(i+k)));
			Tn.setElement(3,i,secondDerivedShapeFunction1.getElement(1,(i+k)));
			Tn.setElement(6,i,(2.0*secondDerivedShapeFunction1.getElement(2,(i+k))));

			Tn.setElement(1,i,secondDerivedShapeFunction2.getElement(0,(i+k)));
			Tn.setElement(4,i,secondDerivedShapeFunction2.getElement(1,(i+k)));
			Tn.setElement(7,i,(2.0*secondDerivedShapeFunction2.getElement(2,(i+k))));

			Tn.setElement(2,i,secondDerivedShapeFunction3.getElement(0,(i+k)));
			Tn.setElement(5,i,secondDerivedShapeFunction3.getElement(1,(i+k)));
			Tn.setElement(8,i,(2.0*secondDerivedShapeFunction3.getElement(2,(i+k))));
		}
        
        return Tn;
	}
	
	private IMatrix getG(double E, double ni, double t, IMatrix cN){
		IMatrix g = new IMatrix(9,9);
		g.setZero();
		double D0 = (E*t*t*t)/(12*(1-ni*ni));   double D1 = ni*D0;   double Dxy = D0*(1-ni)/2.0; 
		
		double x1 = cN.getElement(0,0);  double x2 = cN.getElement(1,0);  double x3 = cN.getElement(2,0);
		double y1 = cN.getElement(0,1);  double y2 = cN.getElement(1,1);  double y3 = cN.getElement(2,1);
		
		double A = (1.0/6.0)*(x2*y3+x3*y1+x1*y2-x2*y1-x1*y3-x3*y2);
		
		g.setElement(0,0,2*D0);  g.setElement(0,1,D0);    g.setElement(0,2,D0);  
		g.setElement(1,0,D0);    g.setElement(1,1,2*D0);  g.setElement(1,2,D0);  
		g.setElement(2,0,D0);    g.setElement(2,1,D0);    g.setElement(2,2,2*D0);  

		g.setElement(3,3,2*D0);  g.setElement(3,4,D0);    g.setElement(3,5,D0);  
		g.setElement(4,3,D0);    g.setElement(4,4,2*D0);  g.setElement(4,5,D0);  
		g.setElement(5,3,D0);    g.setElement(5,4,D0);    g.setElement(5,5,2*D0);  
		
		g.setElement(0,3,2*D1);  g.setElement(0,4,D1);    g.setElement(0,5,D1);  
		g.setElement(1,3,D1);    g.setElement(1,4,2*D1);  g.setElement(1,5,D1);  
		g.setElement(2,3,D1);    g.setElement(2,4,D1);    g.setElement(2,5,2*D1);  
		
		g.setElement(3,0,2*D1);  g.setElement(3,1,D1);    g.setElement(3,2,D1);  
		g.setElement(4,0,D1);    g.setElement(4,1,2*D1);  g.setElement(4,2,D1);  
		g.setElement(5,0,D1);    g.setElement(5,1,D1);    g.setElement(5,2,2*D1);  
		
		g.setElement(6,6,2*Dxy);  g.setElement(6,7,Dxy);    g.setElement(6,8,Dxy);  
		g.setElement(7,6,Dxy);    g.setElement(7,7,2*Dxy);  g.setElement(7,8,Dxy);  
		g.setElement(8,6,Dxy);    g.setElement(8,7,Dxy);    g.setElement(8,8,2*Dxy);
		
		g.setScale(A/12.0);

		return g;
	}
	
	@SuppressWarnings("unused")
	private IMatrix T(){
		IMatrix t = new IMatrix(12,12);
		t.setZero();
		
		t.setElement(0,6,1);
		t.setElement(1,8,1);
		t.setElement(2,7,1);
		t.setElement(3,3,1);
		t.setElement(4,5,1);
		t.setElement(5,4,1);
		t.setElement(6,0,1);
		t.setElement(7,2,1);
		t.setElement(8,1,1);
		t.setElement(9,10,1);
		t.setElement(10,9,1);
		t.setElement(11,11,1);
		
		return t;
	}
	
	@SuppressWarnings("unused")
	private IMatrix alterarSentidoTn(IMatrix Tn, int col, double constante){
		IMatrix tn = Tn;
		for (int i = 0; i < 9; i++) {
			tn.setElement(i,col,Tn.getElement(i,col)*constante);
			tn.setElement(i,col+3,Tn.getElement(i,col+3)*constante);
			tn.setElement(i,col+6,Tn.getElement(i,col+6)*constante);
		}
		return tn;
	}

	public String getUnknownDualVariableLabel() {
		// TODO Auto-generated method stub
		return null;
	}


}