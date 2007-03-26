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
package br.ufmg.dees.insane.shape;

import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;

/** A class representing shape referring to the
 *  triangular plate-bending element conforming of 
 *  six nodes developed by Hsien, Clough and Tocher 
 *  called HCT triangle.
 * @author Samir
 * @since 25/09/2006
 */
public class HCT extends ShapeC1 {
	
	private static final long serialVersionUID = 1L;
	private double p = 0.0001;

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.shape.Shape#getShapeFunction(double[],IMatrix)
     */
	public IVector getShapeFunction(double[] g, IMatrix cN){
		// Natural coordinates
		double e1 = g[0];
		double e2 = g[1];
		double e3 = 1-e1-e2;
		
		// Nodal coordinates
		double x1 = cN.getElement(0,0);
		double x2 = cN.getElement(1,0);
		double x3 = cN.getElement(2,0);

		double y1 = cN.getElement(0,1);
		double y2 = cN.getElement(1,1);
		double y3 = cN.getElement(2,1);
		
//		double x1 = cN.getElement(0,0);
//		double x2 = cN.getElement(2,0);
//		double x3 = cN.getElement(4,0);
//
//		double y1 = cN.getElement(0,1);
//		double y2 = cN.getElement(2,1);
//		double y3 = cN.getElement(4,1);
		
		// Total area
		double A = 0.5*(x1*y2+y1*x3+y3*x2-y2*x3-y1*x2-x1*y3);

		// Projected dimensions
		double a1 = (x3-x2);
		double a2 = (x1-x3);
		double a3 = (x2-x1);
		
		double b1 = (y2-y3);
		double b2 = (y3-y1);
		double b3 = (y1-y2);
		
		// Instrinsic dimensions
		double L1 = Math.sqrt(Math.pow((x2-x3),2)+Math.pow((y2-y3),2));
		double L2 = Math.sqrt(Math.pow((x1-x3),2)+Math.pow((y1-y3),2));
		double L3 = Math.sqrt(Math.pow((x2-x1),2)+Math.pow((y2-y1),2));
		
		double d1 = -(a1*a3+b1*b3)/L1;
		double d2 = -(a2*a1+b2*b1)/L2;
		double d3 = -(a3*a2+b3*b2)/L3;

		double l1 = d1/L1;
		double l2 = d2/L2;
		double l3 = d3/L3;
		
		double m1 = 1.0-l1;
		double m2 = 1.0-l2;
		double m3 = 1.0-l3;
		
        IVector n = new IVector(36);
        
        // Subtriangle 1
        double Nw11 = e1*e1*(3*(1+m3)*e2+3*(1+l2)*e3+(1-m3-l2)*e1);
        double NTx11 = (e1*e1*(3*(3*b2+b3+b2*l2)*e3+(b3*m3-b2*l2)*e1-3*(b2+3*b3+b3*m3)*e2))/6.0;
        double NTy11 = (e1*e1*(3*(3*a2+a3+a2*l2)*e3+(a3*m3-a2*l2)*e1-3*(a2+3*a3+a3*m3)*e2))/6.0;
        
        double Nw21 = e2*e2*(3-2*e2)+6*m1*e1*e2*e3+e1*e1*(3*(l3-m1)*e2+(2*m1-l3)*e1-3*m1*e3);
        double NTx21 = e2*e2*(b3*e1-b1*e3)+(b2-b1*m1)*e1*e2*e3 + ((e1*e1*(3*(b3*l3+b1*m1-2*b2)*e2+3*(b1*m1-b2)*e3+(3*b2-b3*l3-2*b1*m1)*e1))/6.0);
        double NTy21 = e2*e2*(a3*e1-a1*e3)+(a2-a1*m1)*e1*e2*e3 + ((e1*e1*(3*(a3*l3+a1*m1-2*a2)*e2+3*(a1*m1-a2)*e3+(3*a2-a3*l3-2*a1*m1)*e1))/6.0);
        
        double Nw31 = e3*e3*(3-2*e3)+6*l1*e1*e2*e3+e1*e1*(3*(m2-l1)*e3+(2*l1-m2)*e1-3*l1*e2);
        double NTx31 = e3*e3*(b1*e2-b2*e1)+(b1*l1-b3)*e1*e2*e3 + ((e1*e1*(3*(2*b3-b1*l1-b2*m2)*e3+3*(b3-b1*l1)*e2+(-3*b3-b2*m2+2*b1*l1)*e1))/6.0);
        double NTy31 = e3*e3*(a1*e2-a2*e1)+(a1*l1-a3)*e1*e2*e3 + ((e1*e1*(3*(2*a3-a1*l1-a2*m2)*e3+3*(a3-a1*l1)*e2+(-3*a3-a2*m2+2*a1*l1)*e1))/6.0);
        
        double NT41 = ((4*A)/(3*L3))*(e1*e1*(3*e2-e1));
        double NT51 = ((4*A)/(3*L1))*(6*e1*e2*e3+e1*e1*(5*e1-3));
        double NT61 = ((4*A)/(3*L2))*(e1*e1*(3*e3-e1));
        
        // Subtriangle 2
        double Nw12 = e1*e1*(3-2*e1)+6*l2*e1*e2*e3+e2*e2*(3*(m3-l2)*e1+(2*l2-m3)*e2-3*l2*e3);
        double NTx12 = e1*e1*(b2*e3-b3*e2)+(b2*l2-b1)*e1*e2*e3 + ((e2*e2*(3*(2*b1-b2*l2-b3*m3)*e1+3*(b1-b2*l2)*e3+(-3*b1-b3*m3+2*b2*l2)*e2))/6.0);
        double NTy12 = e1*e1*(a2*e3-a3*e2)+(a2*l2-a1)*e1*e2*e3 + ((e2*e2*(3*(2*a1-a2*l2-a3*m3)*e1+3*(a1-a2*l2)*e3+(-3*a1-a3*m3+2*a2*l2)*e2))/6.0);
        
        double Nw22 = e2*e2*(3*(1+m1)*e3+3*(1+l3)*e1+(1-m1-l3)*e2);
        double NTx22 = (e2*e2*(3*(3*b3+b1+b3*l3)*e1+(b1*m1-b3*l3)*e2-3*(b3+3*b1+b1*m1)*e3))/6.0;
        double NTy22 = (e2*e2*(3*(3*a3+a1+a3*l3)*e1+(a1*m1-a3*l3)*e2-3*(a3+3*a1+a1*m1)*e3))/6.0;
        
        double Nw32 = e3*e3*(3-2*e3)+6*m2*e1*e2*e3+e2*e2*(3*(l1-m2)*e3+(2*m2-l1)*e2-3*m2*e1);
        double NTx32 = e3*e3*(b1*e2-b2*e1)+(b3-b2*m2)*e1*e2*e3 + ((e2*e2*(3*(b1*l1+b2*m2-2*b3)*e3+3*(b2*m2-b3)*e1+(3*b3-b1*l1-2*b2*m2)*e2))/6.0);
        double NTy32 = e3*e3*(a1*e2-a2*e1)+(a3-a2*m2)*e1*e2*e3 + ((e2*e2*(3*(a1*l1+a2*m2-2*a3)*e3+3*(a2*m2-a3)*e1+(3*a3-a1*l1-2*a2*m2)*e2))/6.0);
        
        double NT42 = ((4*A)/(3*L3))*(e2*e2*(3*e1-e2));
        double NT52 = ((4*A)/(3*L1))*(e2*e2*(3*e3-e2));
        double NT62 = ((4*A)/(3*L2))*(6*e1*e2*e3+e2*e2*(5*e2-3));
        
        // Subtriangle 3
        double Nw13 = e1*e1*(3-2*e1)+6*m3*e1*e2*e3+e3*e3*(3*(l2-m3)*e1+(2*m3-l2)*e3-3*m3*e2);
        double NTx13 = e1*e1*(b2*e3-b3*e2)+(b1-b3*m3)*e1*e2*e3 + ((e3*e3*(3*(b2*l2+b3*m3-2*b1)*e1+3*(b3*m3-b1)*e2+(3*b1-b2*l2-2*b3*m3)*e3))/6.0);
        double NTy13 = e1*e1*(a2*e3-a3*e2)+(a1-a3*m3)*e1*e2*e3 + ((e3*e3*(3*(a2*l2+a3*m3-2*a1)*e1+3*(a3*m3-a1)*e2+(3*a1-a2*l2-2*a3*m3)*e3))/6.0);
        
        double Nw23 = e2*e2*(3-2*e2)+6*l3*e1*e2*e3+e3*e3*(3*(m1-l3)*e2+(2*l3-m1)*e3-3*l3*e1);
        double NTx23 = e2*e2*(b3*e1-b1*e3)+(b3*l3-b2)*e1*e2*e3 + ((e3*e3*(3*(2*b2-b3*l3-b1*m1)*e2+3*(b2-b3*l3)*e1+(-3*b2-b1*m1+2*b3*l3)*e3))/6.0);
        double NTy23 = e2*e2*(a3*e1-a1*e3)+(a3*l3-a2)*e1*e2*e3 + ((e3*e3*(3*(2*a2-a3*l3-a1*m1)*e2+3*(a2-a3*l3)*e1+(-3*a2-a1*m1+2*a3*l3)*e3))/6.0);
        
        double Nw33 = e3*e3*(3*(1+m2)*e1+3*(1+l1)*e2+(1-m2-l1)*e3);
        double NTx33 = (e3*e3*(3*(3*b1+b2+b1*l1)*e2+(b2*m2-b1*l1)*e3-3*(b1+3*b2+b2*m2)*e1))/6.0;
        double NTy33 = (e3*e3*(3*(3*a1+a2+a1*l1)*e2+(a2*m2-a1*l1)*e3-3*(a1+3*a2+a2*m2)*e1))/6.0;
        
        double NT43 = ((4*A)/(3*L3))*(6*e1*e2*e3+e3*e3*(5*e3-3));
        double NT53 = ((4*A)/(3*L1))*(e3*e3*(3*e2-e3));
        double NT63 = ((4*A)/(3*L2))*(e3*e3*(3*e1-e3));
        
        n.setElement(0,Nw11);    n.setElement(3,Nw21);    n.setElement(6,Nw31);    n.setElement(9,NT41);		
        n.setElement(1,NTx11);   n.setElement(4,NTx21);   n.setElement(7,NTx31);   n.setElement(10,NT51);
        n.setElement(2,NTy11);   n.setElement(5,NTy21);   n.setElement(8,NTy31);   n.setElement(11,NT61);

        n.setElement(12,Nw12);   n.setElement(15,Nw22);   n.setElement(18,Nw32);   n.setElement(21,NT42);		
        n.setElement(13,NTx12);  n.setElement(16,NTx22);  n.setElement(19,NTx32);  n.setElement(22,NT52);
        n.setElement(14,NTy12);  n.setElement(17,NTy22);  n.setElement(20,NTy32);  n.setElement(23,NT62);

        n.setElement(24,Nw13);   n.setElement(27,Nw23);   n.setElement(30,Nw33);   n.setElement(33,NT43);		
        n.setElement(25,NTx13);  n.setElement(28,NTx23);  n.setElement(31,NTx33);  n.setElement(34,NT53);
        n.setElement(26,NTy13);  n.setElement(29,NTy23);  n.setElement(32,NTy33);  n.setElement(35,NT63);

//        n.setElement(0,Nw11);    n.setElement(4,Nw21);    n.setElement(8,Nw31);    n.setElement(3,NT41);		
//        n.setElement(2,NTx11);   n.setElement(6,NTx21);   n.setElement(10,NTx31);   n.setElement(7,NT51);
//        n.setElement(1,-NTy11);  n.setElement(5,-NTy21);  n.setElement(9,-NTy31);  n.setElement(11,NT61);
//
//        n.setElement(12,Nw12);   n.setElement(16,Nw22);   n.setElement(20,Nw32);   n.setElement(15,NT42);		
//        n.setElement(14,NTx12);  n.setElement(18,NTx22);  n.setElement(22,NTx32);  n.setElement(19,NT52);
//        n.setElement(13,-NTy12); n.setElement(17,-NTy22); n.setElement(21,-NTy32); n.setElement(23,NT62);
//
//        n.setElement(24,Nw13);   n.setElement(28,Nw23);   n.setElement(32,Nw33);   n.setElement(27,NT43);		
//        n.setElement(26,NTx13);  n.setElement(30,NTx23);  n.setElement(34,NTx33);  n.setElement(31,NT53);
//        n.setElement(25,-NTy13); n.setElement(29,-NTy23); n.setElement(33,-NTy33); n.setElement(35,NT63);

        return (n);
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.shape.Shape#getDerivedShapeFunction(double[],IMatrix)
     */
	/* Utilizado as 1as. derivadas do elemento T3.
	 */
	public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN) {
		// Derivadas do elemento paramétrico de 3 nós (T3)
		IMatrix dl = new IMatrix(2,3);
		
		//derivadas em relacao a xi_1 (a = xi_1 e b = xi_2)
			double dl0 = (1);
			double dl1 = (0);
			double dl2 = (-1);
		//derivadas em relacao a xi_2 (a = xi_1 e b = xi_2)
			double dl3 = (0);
			double dl4 = (1);
			double dl5 = (-1);
			
		//derivadas em relacao a xi_1 na linha 0 da IMatrix
			dl.setElement(0,0,dl0);
			dl.setElement(0,1,dl1);
			dl.setElement(0,2,dl2);
		//derivadas em relacao a xi_2 na linha 1 da IMatrix
			dl.setElement(1,0,dl3);
			dl.setElement(1,1,dl4);
			dl.setElement(1,2,dl5);
			
			return (dl);
	}

	/* (non-Javadoc)
     * @see br.ufmg.dees.insane.shape.Shape#getSecondDerivedShapeFunction(double[],IMatrix)
     */
	public IMatrix getSecondDerivedShapeFunction(double[] g, IMatrix cN) {
		// Nodal coordinates		
		double x1 = cN.getElement(0,0);
		double x2 = cN.getElement(1,0);
		double x3 = cN.getElement(2,0);

		double y1 = cN.getElement(0,1);
		double y2 = cN.getElement(1,1);
		double y3 = cN.getElement(2,1);
		
		// Total area
		double A = 0.5*(x1*y2+y1*x3+y3*x2-y2*x3-y1*x2-x1*y3);

		// Projected dimensions
		double a1 = (x3-x2);
		double a2 = (x1-x3);
		double a3 = (x2-x1);
		
		double b1 = (y2-y3);
		double b2 = (y3-y1);
		double b3 = (y1-y2);

		IMatrix dll = new IMatrix(3,36);
		dll.setZero();
		
		for(int i = 0; i < dll.getNumCol(); i++){
			IVector aux = this.getSecondDerived(g,cN,A,i,a1,a2,a3,b1,b2,b3);
			dll.setElement(0,i,aux.getElement(0));
			dll.setElement(1,i,aux.getElement(1));
			dll.setElement(2,i,aux.getElement(2));
		}
        
        return (dll);
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.shape.Shape#getNaturalNodalCoords()
     */
	public IMatrix getNaturalNodalCoords()
	{
		IMatrix natCoords = new IMatrix(2,3);
		
	//coordenadas naturais de xi_1
		natCoords.setElement(0,0,1);
		natCoords.setElement(0,1,0);
		natCoords.setElement(0,2,0);
	
	//coordenadas naturais de xi_2
		natCoords.setElement(1,0,0);
		natCoords.setElement(1,1,1);
		natCoords.setElement(1,2,0);
		
			return natCoords;
	}

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.shape.Shape#getType()
     */
    public String getType() {
        return "HCT";
    }
    
    /**
     * 
     * @param g The array containing the coordinates which the shape function will be evalueted.
     * @param cN The matrix containing nodal coordinates in cartesian system.
     * @param A Total area.
     * @param i Index of the Subtriangle (i.e.: sutriangle 1 -> i=0, sutriangle 2 -> i=12 and sutriangle 3 -> i=24)  
     * @param a1 Projected dimension 1 relative axis x.
     * @param a2 Projected dimension 2 relative axis x.
     * @param a3 Projected dimension 3 relative axis x.
     * @param b1 Projected dimension 1 relative axis y.
     * @param b2 Projected dimension 2 relative axis y.
     * @param b3 Projected dimension 3 relative axis y.
     * @return The IVector containing the values of shape function derived twice in and evalueted in provided points.
     */
    private IVector getSecondDerived(double[] g, IMatrix cN, double A, int i, double a1, double a2, double a3, double b1, double b2, double b3){
    	// Natural coordinates
		double e1 = g[0];      double e2 = g[1];      double e3 = 1-e1-e2;
    	double e11 = e1+p;     double e21 = e2+p;     double e31 = e3+p;
    	double e12 = e1-p;     double e22 = e2-p;     double e32 = e3-p;
    	double e13 = e1+2*p;   double e23 = e2+2*p;   double e33 = e3+2*p;
    	double e14 = e1-2*p;   double e24 = e2-2*p;   double e34 = e3-2*p;
    	
    	double d0 = (getSF(e13,e2,e3,cN).getElement(i) - 2*getSF(e1,e2,e3,cN).getElement(i) + getSF(e14,e2,e3,cN).getElement(i))/(4*p*p);
    	double d1 = (getSF(e11,e21,e3,cN).getElement(i) - getSF(e12,e21,e3,cN).getElement(i) - getSF(e11,e22,e3,cN).getElement(i) + getSF(e12,e22,e3,cN).getElement(i))/(4*p*p);
    	double d2 = (getSF(e11,e2,e31,cN).getElement(i) - getSF(e12,e2,e31,cN).getElement(i) - getSF(e11,e2,e32,cN).getElement(i) + getSF(e12,e2,e32,cN).getElement(i))/(4*p*p);
    	double d3 = (getSF(e1,e23,e3,cN).getElement(i) - 2*getSF(e1,e2,e3,cN).getElement(i) + getSF(e1,e24,e3,cN).getElement(i))/(4*p*p);
    	double d4 = (getSF(e1,e21,e31,cN).getElement(i) - getSF(e1,e21,e32,cN).getElement(i) - getSF(e1,e22,e31,cN).getElement(i) + getSF(e1,e22,e32,cN).getElement(i))/(4*p*p);
    	double d5 = (getSF(e1,e2,e33,cN).getElement(i) - 2*getSF(e1,e2,e3,cN).getElement(i) + getSF(e1,e2,e34,cN).getElement(i))/(4*p*p);

    	double dxx = (b1*b1*d0 + 2*b1*b2*d1 + 2*b1*b3*d2 + b2*b2*d3 + 2*b2*b3*d4 + b3*b3*d5)/(4*A*A);
    	double dyy = (a1*a1*d0 + 2*a1*a2*d1 + 2*a1*a3*d2 + a2*a2*d3 + 2*a2*a3*d4 + a3*a3*d5)/(4*A*A);
    	double dxy = (a1*b1*d0 + (a1*b2 + a2*b1)*d1 + (a1*b3 + a3*b1)*d2 + a2*b2*d3 + (a2*b3 + a3*b2)*d4 + a3*b3*d5)/(4*A*A);
    	
    	IVector d = new IVector(3);
    	d.setElement(0,dxx);   d.setElement(1,dyy);   d.setElement(2,dxy);
    	
    	return d;
    }
    
	private IVector getSF(double e1, double e2, double e3, IMatrix cN){
		// Nodal coordinates
		double x1 = cN.getElement(0,0);
		double x2 = cN.getElement(1,0);
		double x3 = cN.getElement(2,0);

		double y1 = cN.getElement(0,1);
		double y2 = cN.getElement(1,1);
		double y3 = cN.getElement(2,1);

		// Total area
		double A = 0.5*(x1*y2+y1*x3+y3*x2-y2*x3-y1*x2-x1*y3);

		// Projected dimensions
		double a1 = (x3-x2);
		double a2 = (x1-x3);
		double a3 = (x2-x1);
		
		double b1 = (y2-y3);
		double b2 = (y3-y1);
		double b3 = (y1-y2);
		
		// Instrinsic dimensions
		double L1 = Math.sqrt(Math.pow((x2-x3),2)+Math.pow((y2-y3),2));
		double L2 = Math.sqrt(Math.pow((x1-x3),2)+Math.pow((y1-y3),2));
		double L3 = Math.sqrt(Math.pow((x2-x1),2)+Math.pow((y2-y1),2));
		
		double d1 = -(a1*a3+b1*b3)/L1;
		double d2 = -(a2*a1+b2*b1)/L2;
		double d3 = -(a3*a2+b3*b2)/L3;

		double l1 = d1/L1;
		double l2 = d2/L2;
		double l3 = d3/L3;
		
		double m1 = 1-l1;
		double m2 = 1-l2;
		double m3 = 1-l3;
		
        IVector n = new IVector(36);
        
        // Subtriangle 1
        double Nw11 = e1*e1*(3*(1+m3)*e2+3*(1+l2)*e3+(1-m3-l2)*e1);
        double NTx11 = (e1*e1*(3*(3*b2+b3+b2*l2)*e3+(b3*m3-b2*l2)*e1-3*(b2+3*b3+b3*m3)*e2))/6.0;
        double NTy11 = (e1*e1*(3*(3*a2+a3+a2*l2)*e3+(a3*m3-a2*l2)*e1-3*(a2+3*a3+a3*m3)*e2))/6.0;
        
        double Nw21 = e2*e2*(3-2*e2)+6*m1*e1*e2*e3+e1*e1*(3*(l3-m1)*e2+(2*m1-l3)*e1-3*m1*e3);
        double NTx21 = e2*e2*(b3*e1-b1*e3)+(b2-b1*m1)*e1*e2*e3 + ((e1*e1*(3*(b3*l3+b1*m1-2*b2)*e2+3*(b1*m1-b2)*e3+(3*b2-b3*l3-2*b1*m1)*e1))/6.0);
        double NTy21 = e2*e2*(a3*e1-a1*e3)+(a2-a1*m1)*e1*e2*e3 + ((e1*e1*(3*(a3*l3+a1*m1-2*a2)*e2+3*(a1*m1-a2)*e3+(3*a2-a3*l3-2*a1*m1)*e1))/6.0);
        
        double Nw31 = e3*e3*(3-2*e3)+6*l1*e1*e2*e3+e1*e1*(3*(m2-l1)*e3+(2*l1-m2)*e1-3*l1*e2);
        double NTx31 = e3*e3*(b1*e2-b2*e1)+(b1*l1-b3)*e1*e2*e3 + ((e1*e1*(3*(2*b3-b1*l1-b2*m2)*e3+3*(b3-b1*l1)*e2+(-3*b3-b2*m2+2*b1*l1)*e1))/6.0);
        double NTy31 = e3*e3*(a1*e2-a2*e1)+(a1*l1-a3)*e1*e2*e3 + ((e1*e1*(3*(2*a3-a1*l1-a2*m2)*e3+3*(a3-a1*l1)*e2+(-3*a3-a2*m2+2*a1*l1)*e1))/6.0);
        
        double NT41 = ((4*A)/(3*L3))*(e1*e1*(3*e2-e1));
        double NT51 = ((4*A)/(3*L1))*(6*e1*e2*e3+e1*e1*(5*e1-3));
        double NT61 = ((4*A)/(3*L2))*(e1*e1*(3*e3-e1));
        
        // Subtriangle 2
        double Nw12 = e1*e1*(3-2*e1)+6*l2*e1*e2*e3+e2*e2*(3*(m3-l2)*e1+(2*l2-m3)*e2-3*l2*e3);
        double NTx12 = e1*e1*(b2*e3-b3*e2)+(b2*l2-b1)*e1*e2*e3 + ((e2*e2*(3*(2*b1-b2*l2-b3*m3)*e1+3*(b1-b2*l2)*e3+(-3*b1-b3*m3+2*b2*l2)*e2))/6.0);
        double NTy12 = e1*e1*(a2*e3-a3*e2)+(a2*l2-a1)*e1*e2*e3 + ((e2*e2*(3*(2*a1-a2*l2-a3*m3)*e1+3*(a1-a2*l2)*e3+(-3*a1-a3*m3+2*a2*l2)*e2))/6.0);
        
        double Nw22 = e2*e2*(3*(1+m1)*e3+3*(1+l3)*e1+(1-m1-l3)*e2);
        double NTx22 = (e2*e2*(3*(3*b3+b1+b3*l3)*e1+(b1*m1-b3*l3)*e2-3*(b3+3*b1+b1*m1)*e3))/6.0;
        double NTy22 = (e2*e2*(3*(3*a3+a1+a3*l3)*e1+(a1*m1-a3*l3)*e2-3*(a3+3*a1+a1*m1)*e3))/6.0;
        
        double Nw32 = e3*e3*(3-2*e3)+6*m2*e1*e2*e3+e2*e2*(3*(l1-m2)*e3+(2*m2-l1)*e2-3*m2*e1);
        double NTx32 = e3*e3*(b1*e2-b2*e1)+(b3-b2*m2)*e1*e2*e3 + ((e2*e2*(3*(b1*l1+b2*m2-2*b3)*e3+3*(b2*m2-b3)*e1+(3*b3-b1*l1-2*b2*m2)*e2))/6.0);
        double NTy32 = e3*e3*(a1*e2-a2*e1)+(a3-a2*m2)*e1*e2*e3 + ((e2*e2*(3*(a1*l1+a2*m2-2*a3)*e3+3*(a2*m2-a3)*e1+(3*a3-a1*l1-2*a2*m2)*e2))/6.0);
        
        double NT42 = ((4*A)/(3*L3))*(e2*e2*(3*e1-e2));
        double NT52 = ((4*A)/(3*L1))*(e2*e2*(3*e3-e2));
        double NT62 = ((4*A)/(3*L2))*(6*e1*e2*e3+e2*e2*(5*e2-3));
        
        // Subtriangle 3
        double Nw13 = e1*e1*(3-2*e1)+6*m3*e1*e2*e3+e3*e3*(3*(l2-m3)*e1+(2*m3-l2)*e3-3*m3*e2);
        double NTx13 = e1*e1*(b2*e3-b3*e2)+(b1-b3*m3)*e1*e2*e3 + ((e3*e3*(3*(b2*l2+b3*m3-2*b1)*e1+3*(b3*m3-b1)*e2+(3*b1-b2*l2-2*b3*m3)*e3))/6.0);
        double NTy13 = e1*e1*(a2*e3-a3*e2)+(a1-a3*m3)*e1*e2*e3 + ((e3*e3*(3*(a2*l2+a3*m3-2*a1)*e1+3*(a3*m3-a1)*e2+(3*a1-a2*l2-2*a3*m3)*e3))/6.0);
        
        double Nw23 = e2*e2*(3-2*e2)+6*l3*e1*e2*e3+e3*e3*(3*(m1-l3)*e2+(2*l3-m1)*e3-3*l3*e1);
        double NTx23 = e2*e2*(b3*e1-b1*e3)+(b3*l3-b2)*e1*e2*e3 + ((e3*e3*(3*(2*b2-b3*l3-b1*m1)*e2+3*(b2-b3*l3)*e1+(-3*b2-b1*m1+2*b3*l3)*e3))/6.0);
        double NTy23 = e2*e2*(a3*e1-a1*e3)+(a3*l3-a2)*e1*e2*e3 + ((e3*e3*(3*(2*a2-a3*l3-a1*m1)*e2+3*(a2-a3*l3)*e1+(-3*a2-a1*m1+2*a3*l3)*e3))/6.0);
        
        double Nw33 = e3*e3*(3*(1+m2)*e1+3*(1+l1)*e2+(1-m2-l1)*e3);
        double NTx33 = (e3*e3*(3*(3*b1+b2+b1*l1)*e2+(b2*m2-b1*l1)*e3-3*(b1+3*b2+b2*m2)*e1))/6.0;
        double NTy33 = (e3*e3*(3*(3*a1+a2+a1*l1)*e2+(a2*m2-a1*l1)*e3-3*(a1+3*a2+a2*m2)*e1))/6.0;
        
        double NT43 = ((4*A)/(3*L3))*(6*e1*e2*e3+e3*e3*(5*e3-3));
        double NT53 = ((4*A)/(3*L1))*(e3*e3*(3*e2-e3));
        double NT63 = ((4*A)/(3*L2))*(e3*e3*(3*e1-e3));
        
        n.setElement(0,Nw11);    n.setElement(3,Nw21);    n.setElement(6,Nw31);    n.setElement(9,NT41);		
        n.setElement(1,NTx11);   n.setElement(4,NTx21);   n.setElement(7,NTx31);   n.setElement(10,NT51);
        n.setElement(2,NTy11);   n.setElement(5,NTy21);   n.setElement(8,NTy31);   n.setElement(11,NT61);

        n.setElement(12,Nw12);   n.setElement(15,Nw22);   n.setElement(18,Nw32);   n.setElement(21,NT42);		
        n.setElement(13,NTx12);  n.setElement(16,NTx22);  n.setElement(19,NTx32);  n.setElement(22,NT52);
        n.setElement(14,NTy12);  n.setElement(17,NTy22);  n.setElement(20,NTy32);  n.setElement(23,NT62);

        n.setElement(24,Nw13);   n.setElement(27,Nw23);   n.setElement(30,Nw33);   n.setElement(33,NT43);		
        n.setElement(25,NTx13);  n.setElement(28,NTx23);  n.setElement(31,NTx33);  n.setElement(34,NT53);
        n.setElement(26,NTy13);  n.setElement(29,NTy23);  n.setElement(32,NTy33);  n.setElement(35,NT63);

        return (n);
    }
}
