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
public class Veubeke extends ShapeC1 {
	
	private static final long serialVersionUID = 1L;

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.shape.Shape#getShapeFunction(double[],IMatrix)
     */
	public IVector getShapeFunction(double[] g, IMatrix cN){
		
		double X = g[0];
		double Y = g[1];
		
	    IVector c0 = this.getCoordsNodeCenter(cN);
	    double a = Math.sqrt(Math.pow(cN.getElement(0,0)-c0.getElement(0),2)+Math.pow(cN.getElement(0,1)-c0.getElement(1),2));
	    double b = Math.sqrt(Math.pow(cN.getElement(1,0)-c0.getElement(0),2)+Math.pow(cN.getElement(1,1)-c0.getElement(1),2));
	    double c = Math.sqrt(Math.pow(cN.getElement(2,0)-c0.getElement(0),2)+Math.pow(cN.getElement(2,1)-c0.getElement(1),2));
	    double d = Math.sqrt(Math.pow(cN.getElement(3,0)-c0.getElement(0),2)+Math.pow(cN.getElement(3,1)-c0.getElement(1),2));
		
        IVector n = new IVector(40);
        
        // subelement 1
        double x1 = X/a;	double y1 = Y/b;	
        
        double W01 = (1-x1-y1)*(1-x1-y1)*(1+2*x1+2*y1);
        double F01 = X*(1-x1-y1)*(1-x1-y1);
        double P01 = Y*(1-x1-y1)*(1-x1-y1);
        
        double W11 = x1*(3*x1+6*y1-2*x1*x1-6*x1*y1-6*y1*y1);
        double F11 = X*(-x1-y1+x1*x1+x1*y1+y1*y1);
        double P11 = Y*x1*(2-x1-2*y1);
        
        double W21 = y1*y1*(3-2*y1);
        double F21 = X*y1*(1-x1);
        double P21 = Y*y1*(-1+y1);
        
        double f12 = 4*X*y1*(-1+x1+y1);
        
        // subelement 2
        double x2 = X/(-c);	double y2 = Y/b;	
        
        double W02 = (1-x2-y2)*(1-x2-y2)*(1+2*x2+2*y2);
        double F02 = X*(1-x2-y2)*(1-x2-y2);
        double P02 = Y*(1-x2-y2)*(1-x2-y2);
        
        double W32 = x2*(3*x2+6*y2-2*x2*x2-6*x2*y2-6*y2*y2);
        double F32 = X*(-x2-y2+x2*x2+x2*y2+y2*y2);
        double P32 = Y*x2*(2-x2-2*y2);
        
        double W22 = y2*y2*(3-2*y2);
        double F22 = X*y2*(1-x2);
        double P22 = Y*y2*(-1+y2);
        
        double f23 = 4*X*y2*(-1+x2+y2);
        
        // subelement 3
        double x3 = X/a;	double y3 = Y/(-d);	
        
        double W03 = (1-x3-y3)*(1-x3-y3)*(1+2*x3+2*y3);
        double F03 = X*(1-x3-y3)*(1-x3-y3);
        double P03 = Y*(1-x3-y3)*(1-x3-y3);
        
        double W13 = x3*(3*x3+6*y3-2*x3*x3-6*x3*y3-6*y3*y3);
        double F13 = X*(-x3-y3+x3*x3+x3*y3+y3*y3);
        double P13 = Y*x3*(2-x3-2*y3);
        
        double W43 = y3*y3*(3-2*y3);
        double F43 = X*y3*(1-x3);
        double P43 = Y*y3*(-1+y3);
        
        double f41 = 4*X*y3*(-1+x3+y3);
        
        // subelement 4
        double x4 = X/(-c);	double y4 = Y/(-d);	
        
        double W04 = (1-x4-y4)*(1-x4-y4)*(1+2*x4+2*y4);
        double F04 = X*(1-x4-y4)*(1-x4-y4);
        double P04 = Y*(1-x4-y4)*(1-x4-y4);
        
        double W34 = x4*(3*x4+6*y4-2*x4*x4-6*x4*y4-6*y4*y4);
        double F34 = X*(-x4-y4+x4*x4+x4*y4+y4*y4);
        double P34 = Y*x4*(2-x4-2*y4);
        
        double W44 = y4*y4*(3-2*y4);
        double F44 = X*y4*(1-x4);
        double P44 = Y*y4*(-1+y4);
        
        double f34 = 4*X*y4*(-1+x4+y4);
        
        n.setElement(0,W01);    n.setElement(3,W11);    n.setElement(6,W21);    n.setElement(9,f12);		
        n.setElement(1,F01);    n.setElement(4,F11);    n.setElement(7,F21);  
        n.setElement(2,P01);    n.setElement(5,P11);    n.setElement(8,P21);   

        n.setElement(10,W02);   n.setElement(13,W32);   n.setElement(16,W22);   n.setElement(19,f23);		
        n.setElement(11,F02);   n.setElement(14,F32);   n.setElement(17,F22);
        n.setElement(12,P02);   n.setElement(15,P32);   n.setElement(18,P22);

        n.setElement(20,W03);   n.setElement(23,W13);   n.setElement(26,W43);   n.setElement(29,f41);		
        n.setElement(21,F03);   n.setElement(24,F13);   n.setElement(27,F43);
        n.setElement(22,P03);   n.setElement(25,P13);   n.setElement(28,P43);

        n.setElement(30,W04);   n.setElement(33,W34);   n.setElement(36,W44);   n.setElement(39,f34);		
        n.setElement(31,F04);   n.setElement(34,F34);   n.setElement(37,F44);
        n.setElement(32,P04);   n.setElement(35,P34);   n.setElement(38,P44);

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
		
		double x = g[0];
		double y = g[1];

	    IVector c0 = this.getCoordsNodeCenter(cN);
	    double a = Math.sqrt(Math.pow(cN.getElement(0,0)-c0.getElement(0),2)+Math.pow(cN.getElement(0,1)-c0.getElement(1),2));
	    double b = Math.sqrt(Math.pow(cN.getElement(1,0)-c0.getElement(0),2)+Math.pow(cN.getElement(1,1)-c0.getElement(1),2));
	    double c = Math.sqrt(Math.pow(cN.getElement(2,0)-c0.getElement(0),2)+Math.pow(cN.getElement(2,1)-c0.getElement(1),2));
	    double d = Math.sqrt(Math.pow(cN.getElement(3,0)-c0.getElement(0),2)+Math.pow(cN.getElement(3,1)-c0.getElement(1),2));

		IMatrix dll = new IMatrix(3,40);
		dll.setZero();

		IMatrix e1 = this.getSecondDerived(x,y,a,b);
		IMatrix e2 = this.getSecondDerived(x,y,-c,b);
		IMatrix e3 = this.getSecondDerived(x,y,a,-d);
		IMatrix e4 = this.getSecondDerived(x,y,-c,-d);
		
        for (int i = 0; i < 10; i++) {
        	for (int j = 0; j < 3; j++) {
        		dll.setElement(j,i,e1.getElement(j,i));
        		dll.setElement(j,i+10,e2.getElement(j,i));
        		dll.setElement(j,i+20,e3.getElement(j,i));
        		dll.setElement(j,i+30,e4.getElement(j,i));
			}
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
        return "Veubeke";
    }
    
	private IVector getCoordsNodeCenter(IMatrix cN){
		IVector c = new IVector(2);
		double x1 = cN.getElement(0,0);		double y1 = cN.getElement(0,1);
		double x2 = cN.getElement(1,0);		double y2 = cN.getElement(1,1);
		double x3 = cN.getElement(2,0);		double y3 = cN.getElement(2,1);
		double x4 = cN.getElement(3,0);		double y4 = cN.getElement(3,1);
		
		double x0 = (-1)*(x2*x3*y4 - x2*x1*y4 + x2*y3*x1 - x2*x3*y1 - x4*y3*x1 + x4*x3*y1 + x4*x1*y2 - x4*x3*y2)/(y1*x2 - y1*x4 - y3*x2 + y3*x4 - x1*y2 + x1*y4 + x3*y2 - x3*y4);
		double y0 = (-y1*x4*y2 + y1*y4*x2 + y3*x4*y2 - y3*y4*x2 + x3*y1*y2 - x3*y1*y4 - y3*x1*y2 + y3*x1*y4)/(y1*x2 - y1*x4 - y3*x2 + y3*x4 - x1*y2 + x1*y4 + x3*y2 - x3*y4);
		
		c.setElement(0,x0);		c.setElement(1,y0);
		
		return c;
	}
	
	private IMatrix getSecondDerived(double x, double y, double a, double b){
		
		double W01xx = -6*(a*b-2*x*b-2*y*a)/(a*a*a*b);
		double W01yy = -6*(a*b-2*x*b-2*y*a)/(b*b*b*a);
		double W01xy = -6*(a*b-2*x*b-2*y*a)/(b*b*a*a);
		
		double F01xx = -2*(2*a*b-3*x*b-2*y*a)/(a*a*b);
		double F01yy = 2*x/(b*b);
		double F01xy = -2*(a*b-2*x*b-y*a)/(a*b*b);
		
		double P01xx = 2*y/(a*a);
		double P01yy = -2*(2*a*b-2*x*b-3*y*a)/(a*b*b);
		double P01xy = -2*(a*b-x*b-2*y*a)/(a*a*b);
		
		double W11xx = 6*(a*b-2*x*b-2*y*a)/(a*a*a*b);
		double W11yy = -12*x/(a*b*b);
		double W11xy = 6*(a*b-2*x*b-2*y*a)/(b*b*a*a);
		
		double F11xx = -2*(a*b-3*x*b-y*a)/(a*a*b);
		double F11yy = 2*x/(b*b);
		double F11xy = -(a*b-2*x*b-2*y*a)/(b*b*a);
		
		double P11xx = -2*y/(a*a);
		double P11yy = -4*x/(a*b);
		double P11xy = 2*(a*b-x*b-2*y*a)/(a*a*b);
		
		double W21xx = 0;
		double W21yy = 6*(b-2*y)/(b*b*b);
		double W21xy = 0;
		
		double F21xx = -2*y/(a*b);
		double F21yy = 0;
		double F21xy = (a-2*x)/(a*b);
		
		double P21xx = 0;
		double P21yy = -2*(b-3*y)/(b*b);
		double P21xy = 0;
		
		double f12xx = 8*y/(a*b);
		double f12yy = 8*x/(b*b);
		double f12xy = -4*(a*b-2*x*b-2*y*a)/(b*b*a);
		
		IMatrix d = new IMatrix(3,10);
		d.setZero();
		
		d.setElement(0,0,W01xx);   d.setElement(0,1,F01xx);   d.setElement(0,2,P01xx);
		d.setElement(1,0,W01yy);   d.setElement(1,1,F01yy);   d.setElement(1,2,P01yy);
		d.setElement(2,0,W01xy);   d.setElement(2,1,F01xy);   d.setElement(2,2,P01xy);

		d.setElement(0,3,W11xx);   d.setElement(0,4,F11xx);   d.setElement(0,5,P11xx);
		d.setElement(1,3,W11yy);   d.setElement(1,4,F11yy);   d.setElement(1,5,P11yy);
		d.setElement(2,3,W11xy);   d.setElement(2,4,F11xy);   d.setElement(2,5,P11xy);

		d.setElement(0,6,W21xx);   d.setElement(0,7,F21xx);   d.setElement(0,8,P21xx);
		d.setElement(1,6,W21yy);   d.setElement(1,7,F21yy);   d.setElement(1,8,P21yy);
		d.setElement(2,6,W21xy);   d.setElement(2,7,F21xy);   d.setElement(2,8,P21xy);

		d.setElement(0,9,f12xx);
		d.setElement(1,9,f12yy);
		d.setElement(2,9,f12xy);

		return d;
	}

}