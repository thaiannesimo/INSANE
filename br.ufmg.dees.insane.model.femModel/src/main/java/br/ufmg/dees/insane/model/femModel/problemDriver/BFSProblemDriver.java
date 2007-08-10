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
import br.ufmg.dees.insane.util.IMatrix;

/** 
 * A class mounts the stiffness matrix of one isotropic element BFS
 * (rectangular plate-bending element conforming of four
 * node developed by Bogner, Fox and Schmit), 
 * according to Weaver, W. and Johnston, P. R. - Finite Elements
 * for structural analysis, Prentice-Hall, 1984.
 *
 * @author Samir
 * @since 15/09/2006
 */
public class BFSProblemDriver extends KirchhoffThinPlate implements Serializable{

	private static final long serialVersionUID = 1L;

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver#getC(br.ufmg.dees.insane.model.femModel.element.Element)
	 */
	@Override
	public IMatrix getC(Element e) {
	    int numberOfDegreesOfFreedom = ((ThinPlateElement)e).getNumberOfDegreesOfFreedom();
		IMatrix finalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom,numberOfDegreesOfFreedom);
	    finalStiffnessMatrix.setZero();
	    IMatrix cartesianNodalCoordsMatrix = ((ThinPlateElement)e).getCartesianNodalCoordsMatrix();
	    double a1 = (Math.abs(cartesianNodalCoordsMatrix.getElement(1,0)-cartesianNodalCoordsMatrix.getElement(0,0))+Math.abs(cartesianNodalCoordsMatrix.getElement(3,0)-cartesianNodalCoordsMatrix.getElement(2,0)))/2;
	    double a2 = (Math.abs(cartesianNodalCoordsMatrix.getElement(1,1)-cartesianNodalCoordsMatrix.getElement(0,1))+Math.abs(cartesianNodalCoordsMatrix.getElement(3,1)-cartesianNodalCoordsMatrix.getElement(2,1)))/2;
	    double b1 = (Math.abs(cartesianNodalCoordsMatrix.getElement(3,1)-cartesianNodalCoordsMatrix.getElement(0,1))+Math.abs(cartesianNodalCoordsMatrix.getElement(2,1)-cartesianNodalCoordsMatrix.getElement(1,1)))/2;
		double b2 = (Math.abs(cartesianNodalCoordsMatrix.getElement(3,0)-cartesianNodalCoordsMatrix.getElement(0,0))+Math.abs(cartesianNodalCoordsMatrix.getElement(2,0)-cartesianNodalCoordsMatrix.getElement(1,0)))/2;
	    
		double a = this.getCte(a1,a2);
		double b = this.getCte(b1,b2);
	    
	    double t = ((ThinPlateElement)e).getThickness();
	    double E = ((ThinPlateElement)e).getYoungsModulus();
	    double v = ((ThinPlateElement)e).getPoissonsRatio();
	    
	    double D = E*t*t*t/(12*(1-(v*v)));
	    
	    finalStiffnessMatrix.add(this.getK(a,b,v));
	    finalStiffnessMatrix.setScale(D);
	    return(finalStiffnessMatrix);
	}
	
	/**
	 * Mounts the stiffness matrix K.
	 * @param a half of the length of the side of the element in direction x.
	 * @param b half of the length of the side of the element in direction y.
	 * @param v Poisson�s ratio.
	 * @return k1 matrix.
	 */
	private IMatrix getK(double a, double b, double v){
		double k = (1-v)/2;
		
		double k11 = (12.0/(175*b*b*b*a*a*a))*(42*b*b*v*a*a + 65*b*b*b*b + 65*a*a*a*a + 84*k*a*a*b*b);
		double k12 = (2.0/(175*b*b*b*a*a))*(126*b*b*v*a*a + 195*b*b*b*b + 55*a*a*a*a + 42*k*a*a*b*b);
		double k13 = (2.0/(175*b*b*a*a*a))*(126*b*b*v*a*a + 55*b*b*b*b + 195*a*a*a*a + 42*k*a*a*b*b);
		double k14 = (1.0/(350*b*b*a*a))*(77*b*b*v*a*a + 110*b*b*b*b + 110*a*a*a*a + 14*k*a*a*b*b);
		double k15 = (6.0/(175*b*b*b*a*a*a))*(-84*b*b*v*a*a - 130*b*b*b*b + 45*a*a*a*a - 168*k*a*a*b*b);
		double k16 = (-1.0/(175*b*b*b*a*a))*(-42*b*b*v*a*a - 390*b*b*b*b + 65*a*a*a*a - 84*k*a*a*b*b);
		double k17 = (1.0/(175*b*b*a*a*a))*(-252*b*b*v*a*a - 110*b*b*b*b + 135*a*a*a*a - 84*k*a*a*b*b);
		double k18 = (-1.0/(350*b*b*a*a))*(-42*b*b*v*a*a - 110*b*b*b*b + 65*a*a*a*a - 14*k*a*a*b*b);
		double k19 = (-18.0/(175*b*b*b*a*a*a))*(-28*b*b*v*a*a + 15*b*b*b*b + 15*a*a*a*a - 56*k*a*a*b*b);
		double k110 = (1.0/(175*b*b*b*a*a))*(-42*b*b*v*a*a + 135*b*b*b*b + 65*a*a*a*a - 84*k*a*a*b*b);
		double k111 = (1.0/(175*b*b*a*a*a))*(-42*b*b*v*a*a + 65*b*b*b*b + 135*a*a*a*a - 84*k*a*a*b*b);
		double k112 = (-1.0/(350*b*b*a*a))*(-7*b*b*v*a*a + 65*b*b*b*b + 65*a*a*a*a - 14*k*a*a*b*b);
		double k113 = (-6.0/(175*b*b*b*a*a*a))*(84*b*b*v*a*a - 45*b*b*b*b + 130*a*a*a*a + 168*k*a*a*b*b);
		double k114 = (-1.0/(175*b*b*b*a*a))*(252*b*b*v*a*a - 135*b*b*b*b + 110*a*a*a*a + 84*k*a*a*b*b);
		double k115 = (1.0/(175*b*b*a*a*a))*(42*b*b*v*a*a - 65*b*b*b*b + 390*a*a*a*a + 84*k*a*a*b*b);
		double k116 = (1.0/(350*b*b*a*a))*(42*b*b*v*a*a - 65*b*b*b*b + 110*a*a*a*a + 14*k*a*a*b*b);

		double k22 = (4.0/(175*b*b*b*a))*(14*b*b*v*a*a + 65*b*b*b*b + 5*a*a*a*a + 28*k*a*a*b*b);
		double k23 = (1.0/(350*b*b*a*a))*(427*b*b*v*a*a + 110*b*b*b*b + 110*a*a*a*a + 14*k*a*a*b*b);
		double k24 = (2.0/(525*b*b*a))*(42*b*b*v*a*a + 55*b*b*b*b + 15*a*a*a*a + 14*k*a*a*b*b);
		double k25 = (1.0/(175*b*b*b*a*a))*(-42*b*b*v*a*a - 390*b*b*b*b + 65*a*a*a*a - 84*k*a*a*b*b);
		double k26 = (-1.0/(175*b*b*b*a))*(14*b*b*v*a*a - 130*b*b*b*b + 15*a*a*a*a + 28*k*a*a*b*b);
		double k27 = (1.0/(350*b*b*a*a))*(-42*b*b*v*a*a - 110*b*b*b*b + 65*a*a*a*a - 14*k*a*a*b*b);
		double k28 = (-1.0/(1050*b*b*a))*(42*b*b*v*a*a - 110*b*b*b*b + 45*a*a*a*a + 14*k*a*a*b*b);
		double k29 = (-1.0/(175*b*b*b*a*a))*(-42*b*b*v*a*a + 135*b*b*b*b + 65*a*a*a*a - 84*k*a*a*b*b);
		double k210 = (1.0/(175*b*b*b*a))*(14*b*b*v*a*a + 45*b*b*b*b + 15*a*a*a*a + 28*k*a*a*b*b);
		double k211 = (1.0/(350*b*b*a*a))*(-7*b*b*v*a*a + 65*b*b*b*b + 65*a*a*a*a - 14*k*a*a*b*b);
		double k212 = (-1.0/(1050*b*b*a))*(7*b*b*v*a*a + 65*b*b*b*b + 45*a*a*a*a + 14*k*a*a*b*b);
		double k213 = (-1.0/(175*b*b*b*a*a))*(252*b*b*v*a*a - 135*b*b*b*b + 110*a*a*a*a + 84*k*a*a*b*b);
		double k214 = (-2.0/(175*b*b*b*a))*(28*b*b*v*a*a - 45*b*b*b*b + 10*a*a*a*a + 56*k*a*a*b*b);
		double k215 = (1.0/(350*b*b*a*a))*(42*b*b*v*a*a - 65*b*b*b*b + 110*a*a*a*a + 14*k*a*a*b*b);
		double k216 = (1.0/(525*b*b*a))*(14*b*b*v*a*a - 65*b*b*b*b + 30*a*a*a*a + 28*k*a*a*b*b);
		
		double k33 = (4.0/(175*b*a*a*a))*(14*b*b*v*a*a + 5*b*b*b*b + 65*a*a*a*a + 28*k*a*a*b*b);
		double k34 = (2.0/(525*b*a*a))*(42*b*b*v*a*a + 15*b*b*b*b + 55*a*a*a*a + 14*k*a*a*b*b);
		double k35 = (1.0/(175*b*b*a*a*a))*(-252*b*b*v*a*a - 110*b*b*b*b + 135*a*a*a*a - 84*k*a*a*b*b);
		double k36 = (-1.0/(350*b*b*a*a))*(-42*b*b*v*a*a - 110*b*b*b*b + 65*a*a*a*a - 14*k*a*a*b*b);
		double k37 = (2.0/(175*b*a*a*a))*(-28*b*b*v*a*a - 10*b*b*b*b + 45*a*a*a*a - 56*k*a*a*b*b);
		double k38 = (-1.0/(525*b*a*a))*(-14*b*b*v*a*a - 30*b*b*b*b + 65*a*a*a*a - 28*k*a*a*b*b);
		double k39 = (-1.0/(175*b*b*a*a*a))*(-42*b*b*v*a*a + 65*b*b*b*b + 135*a*a*a*a - 84*k*a*a*b*b);
		double k310 = (1.0/(350*b*b*a*a))*(-7*b*b*v*a*a + 65*b*b*b*b + 65*a*a*a*a - 14*k*a*a*b*b);
		double k311 = (1.0/(175*b*a*a*a))*(14*b*b*v*a*a + 15*b*b*b*b + 45*a*a*a*a + 28*k*a*a*b*b);
		double k312 = (-1.0/(1050*b*a*a))*(7*b*b*v*a*a + 45*b*b*b*b + 65*a*a*a*a + 14*k*a*a*b*b);
		double k313 = (-1.0/(175*b*b*a*a*a))*(42*b*b*v*a*a - 65*b*b*b*b + 390*a*a*a*a + 84*k*a*a*b*b);
		double k314 = (-1.0/(350*b*b*a*a))*(42*b*b*v*a*a - 65*b*b*b*b + 110*a*a*a*a + 14*k*a*a*b*b);
		double k315 = (1.0/(175*b*a*a*a))*(-14*b*b*v*a*a - 15*b*b*b*b + 130*a*a*a*a - 28*k*a*a*b*b);
		double k316 = (1.0/(1050*b*a*a))*(-42*b*b*v*a*a - 45*b*b*b*b + 110*a*a*a*a - 14*k*a*a*b*b);
		
		double k44 = (4.0/(1575*b*a))*(14*b*b*v*a*a + 15*b*b*b*b + 15*a*a*a*a + 28*k*a*a*b*b);
		double k45 = (1.0/(350*b*b*a*a))*(-42*b*b*v*a*a - 110*b*b*b*b + 65*a*a*a*a - 14*k*a*a*b*b);
		double k46 = (-1.0/(1050*b*b*a))*(42*b*b*v*a*a - 110*b*b*b*b + 45*a*a*a*a + 14*k*a*a*b*b);
		double k47 = (1.0/(525*b*a*a))*(-14*b*b*v*a*a - 30*b*b*b*b + 65*a*a*a*a - 28*k*a*a*b*b);
		double k48 = (-1.0/(1575*b*a))*(14*b*b*v*a*a - 30*b*b*b*b + 45*a*a*a*a + 28*k*a*a*b*b);
		double k49 = (-1.0/(350*b*b*a*a))*(-7*b*b*v*a*a + 65*b*b*b*b + 65*a*a*a*a - 14*k*a*a*b*b);
		double k410 = (1.0/(1050*b*b*a))*(7*b*b*v*a*a + 65*b*b*b*b + 45*a*a*a*a + 14*k*a*a*b*b);
		double k411 = (1.0/(1050*b*a*a))*(7*b*b*v*a*a + 45*b*b*b*b + 65*a*a*a*a + 14*k*a*a*b*b);
		double k412 = (-1.0/(3150*b*a))*(-7*b*b*v*a*a + 45*b*b*b*b + 45*a*a*a*a - 14*k*a*a*b*b);
		double k413 = (-1.0/(350*b*b*a*a))*(42*b*b*v*a*a - 65*b*b*b*b + 110*a*a*a*a + 14*k*a*a*b*b);
		double k414 = (-1.0/(525*b*b*a))*(14*b*b*v*a*a - 65*b*b*b*b + 30*a*a*a*a + 28*k*a*a*b*b);
		double k415 = (1.0/(1050*b*a*a))*(-42*b*b*v*a*a - 45*b*b*b*b + 110*a*a*a*a - 14*k*a*a*b*b);
		double k416 = (1.0/(1575*b*a))*(-14*b*b*v*a*a - 45*b*b*b*b + 30*a*a*a*a - 28*k*a*a*b*b);

		double k55 = (12.0/(175*b*b*b*a*a*a))*(42*b*b*v*a*a + 65*b*b*b*b + 65*a*a*a*a + 84*k*a*a*b*b);
		double k56 = (-2.0/(175*b*b*b*a*a))*(126*b*b*v*a*a + 195*b*b*b*b + 55*a*a*a*a + 42*k*a*a*b*b);
		double k57 = (2.0/(175*b*b*a*a*a))*(126*b*b*v*a*a + 55*b*b*b*b + 195*a*a*a*a + 42*k*a*a*b*b);
		double k58 = (-1.0/(350*b*b*a*a))*(77*b*b*v*a*a + 110*b*b*b*b + 110*a*a*a*a + 14*k*a*a*b*b);
		double k59 = (-6.0/(175*b*b*b*a*a*a))*(84*b*b*v*a*a - 45*b*b*b*b + 130*a*a*a*a + 168*k*a*a*b*b);
		double k510 = (1.0/(175*b*b*b*a*a))*(252*b*b*v*a*a - 135*b*b*b*b + 110*a*a*a*a + 84*k*a*a*b*b);
		double k511 = (1.0/(175*b*b*a*a*a))*(42*b*b*v*a*a - 65*b*b*b*b + 390*a*a*a*a + 84*k*a*a*b*b);
		double k512 = (-1.0/(350*b*b*a*a))*(42*b*b*v*a*a - 65*b*b*b*b + 110*a*a*a*a + 14*k*a*a*b*b);
		double k513 = (-18.0/(175*b*b*b*a*a*a))*(-28*b*b*v*a*a + 15*b*b*b*b + 15*a*a*a*a - 56*k*a*a*b*b);
		double k514 = (-1.0/(175*b*b*b*a*a))*(-42*b*b*v*a*a + 135*b*b*b*b + 65*a*a*a*a - 84*k*a*a*b*b);
		double k515 = (1.0/(175*b*b*a*a*a))*(-42*b*b*v*a*a + 65*b*b*b*b + 135*a*a*a*a - 84*k*a*a*b*b);
		double k516 = (1.0/(350*b*b*a*a))*(-7*b*b*v*a*a + 65*b*b*b*b + 65*a*a*a*a - 14*k*a*a*b*b);
		
		double k66 = (4.0/(175*b*b*b*a))*(14*b*b*v*a*a + 65*b*b*b*b + 5*a*a*a*a + 28*k*a*a*b*b);
		double k67 = (-1.0/(350*b*b*a*a))*(427*b*b*v*a*a + 110*b*b*b*b + 110*a*a*a*a + 14*k*a*a*b*b);
		double k68 = (2.0/(525*b*b*a))*(42*b*b*v*a*a + 55*b*b*b*b + 15*a*a*a*a + 14*k*a*a*b*b);
		double k69 = (1.0/(175*b*b*b*a*a))*(252*b*b*v*a*a - 135*b*b*b*b + 110*a*a*a*a + 84*k*a*a*b*b);
		double k610 = (-2.0/(175*b*b*b*a))*(28*b*b*v*a*a - 45*b*b*b*b + 10*a*a*a*a + 56*k*a*a*b*b);
		double k611 = (-1.0/(350*b*b*a*a))*(42*b*b*v*a*a - 65*b*b*b*b + 110*a*a*a*a + 14*k*a*a*b*b);
		double k612 = (1.0/(525*b*b*a))*(14*b*b*v*a*a - 65*b*b*b*b + 30*a*a*a*a + 28*k*a*a*b*b);
		double k613 = (1.0/(175*b*b*b*a*a))*(-42*b*b*v*a*a + 135*b*b*b*b + 65*a*a*a*a - 84*k*a*a*b*b);
		double k614 = (1.0/(175*b*b*b*a))*(14*b*b*v*a*a + 45*b*b*b*b + 15*a*a*a*a + 28*k*a*a*b*b);
		double k615 = (-1.0/(350*b*b*a*a))*(-7*b*b*v*a*a + 65*b*b*b*b + 65*a*a*a*a - 14*k*a*a*b*b);
		double k616 = (-1.0/(1050*b*b*a))*(7*b*b*v*a*a + 65*b*b*b*b + 45*a*a*a*a + 14*k*a*a*b*b);
		
		double k77 = (4.0/(175*b*a*a*a))*(14*b*b*v*a*a + 5*b*b*b*b + 65*a*a*a*a + 28*k*a*a*b*b);
		double k78 = (-2.0/(525*b*a*a))*(42*b*b*v*a*a + 15*b*b*b*b + 55*a*a*a*a + 14*k*a*a*b*b);
		double k79 = (-1.0/(175*b*b*a*a*a))*(42*b*b*v*a*a - 65*b*b*b*b + 390*a*a*a*a + 84*k*a*a*b*b);
		double k710 = (1.0/(350*b*b*a*a))*(42*b*b*v*a*a - 65*b*b*b*b + 110*a*a*a*a + 14*k*a*a*b*b);
		double k711 = (1.0/(175*b*a*a*a))*(-14*b*b*v*a*a - 15*b*b*b*b + 130*a*a*a*a - 28*k*a*a*b*b);
		double k712 = (-1.0/(1050*b*a*a))*(-42*b*b*v*a*a - 45*b*b*b*b + 110*a*a*a*a - 14*k*a*a*b*b);
		double k713 = (-1.0/(175*b*b*a*a*a))*(-42*b*b*v*a*a + 65*b*b*b*b + 135*a*a*a*a - 84*k*a*a*b*b);
		double k714 = (-1.0/(350*b*b*a*a))*(-7*b*b*v*a*a + 65*b*b*b*b + 65*a*a*a*a - 14*k*a*a*b*b);
		double k715 = (1.0/(175*b*a*a*a))*(14*b*b*v*a*a + 15*b*b*b*b + 45*a*a*a*a + 28*k*a*a*b*b);
		double k716 = (1.0/(1050*b*a*a))*(7*b*b*v*a*a + 45*b*b*b*b + 65*a*a*a*a + 14*k*a*a*b*b);

		double k88 = (4.0/(1575*b*a))*(14*b*b*v*a*a + 15*b*b*b*b + 15*a*a*a*a + 28*k*a*a*b*b);
		double k89 = (1.0/(350*b*b*a*a))*(42*b*b*v*a*a - 65*b*b*b*b + 110*a*a*a*a + 14*k*a*a*b*b);
		double k810 = (-1.0/(525*b*b*a))*(14*b*b*v*a*a - 65*b*b*b*b + 30*a*a*a*a + 28*k*a*a*b*b);
		double k811 = (-1.0/(1050*b*a*a))*(-42*b*b*v*a*a - 45*b*b*b*b + 110*a*a*a*a - 14*k*a*a*b*b);
		double k812 = (1.0/(1575*b*a))*(-14*b*b*v*a*a - 45*b*b*b*b + 30*a*a*a*a - 28*k*a*a*b*b);
		double k813 = (1.0/(350*b*b*a*a))*(-7*b*b*v*a*a + 65*b*b*b*b + 65*a*a*a*a - 14*k*a*a*b*b);
		double k814 = (1.0/(1050*b*b*a))*(7*b*b*v*a*a + 65*b*b*b*b + 45*a*a*a*a + 14*k*a*a*b*b);
		double k815 = (-1.0/(1050*b*a*a))*(7*b*b*v*a*a + 45*b*b*b*b + 65*a*a*a*a + 14*k*a*a*b*b);
		double k816 = (-1.0/(3150*b*a))*(-7*b*b*v*a*a + 45*b*b*b*b + 45*a*a*a*a - 14*k*a*a*b*b);
		
		double k99 = (12.0/(175*b*b*b*a*a*a))*(42*b*b*v*a*a + 65*b*b*b*b + 65*a*a*a*a + 84*k*a*a*b*b);
		double k910 = (-2.0/(175*b*b*b*a*a))*(126*b*b*v*a*a + 195*b*b*b*b + 55*a*a*a*a + 42*k*a*a*b*b);
		double k911 = (-2.0/(175*b*b*a*a*a))*(126*b*b*v*a*a + 55*b*b*b*b + 195*a*a*a*a + 42*k*a*a*b*b);
		double k912 = (1.0/(350*b*b*a*a))*(77*b*b*v*a*a + 110*b*b*b*b + 110*a*a*a*a + 14*k*a*a*b*b);
		double k913 = (6.0/(175*b*b*b*a*a*a))*(-84*b*b*v*a*a - 130*b*b*b*b + 45*a*a*a*a - 168*k*a*a*b*b);
		double k914 = (1.0/(175*b*b*b*a*a))*(-42*b*b*v*a*a - 390*b*b*b*b + 65*a*a*a*a - 84*k*a*a*b*b);
		double k915 = (-1.0/(175*b*b*a*a*a))*(-252*b*b*v*a*a - 110*b*b*b*b + 135*a*a*a*a - 84*k*a*a*b*b);
		double k916 = (-1.0/(350*b*b*a*a))*(-42*b*b*v*a*a - 110*b*b*b*b + 65*a*a*a*a - 14*k*a*a*b*b);
		
		double k1010 = (4.0/(175*b*b*b*a))*(14*b*b*v*a*a + 65*b*b*b*b + 5*a*a*a*a + 28*k*a*a*b*b);
		double k1011 = (1.0/(350*b*b*a*a))*(427*b*b*v*a*a + 110*b*b*b*b + 110*a*a*a*a + 14*k*a*a*b*b);
		double k1012 = (-2.0/(525*b*b*a))*(42*b*b*v*a*a + 55*b*b*b*b + 15*a*a*a*a + 14*k*a*a*b*b);
		double k1013 = (-1.0/(175*b*b*b*a*a))*(-42*b*b*v*a*a - 390*b*b*b*b + 65*a*a*a*a - 84*k*a*a*b*b);
		double k1014 = (-1.0/(175*b*b*b*a))*(14*b*b*v*a*a - 130*b*b*b*b + 15*a*a*a*a + 28*k*a*a*b*b);
		double k1015 = (1.0/(350*b*b*a*a))*(-42*b*b*v*a*a - 110*b*b*b*b + 65*a*a*a*a - 14*k*a*a*b*b);
		double k1016 = (1.0/(1050*b*b*a))*(42*b*b*v*a*a - 110*b*b*b*b + 45*a*a*a*a + 14*k*a*a*b*b);

		double k1111 = (4.0/(175*b*a*a*a))*(14*b*b*v*a*a + 5*b*b*b*b + 65*a*a*a*a + 28*k*a*a*b*b);
		double k1112 = (-2.0/(525*b*a*a))*(42*b*b*v*a*a + 15*b*b*b*b + 55*a*a*a*a + 14*k*a*a*b*b);
		double k1113 = (-1.0/(175*b*b*a*a*a))*(-252*b*b*v*a*a - 110*b*b*b*b + 135*a*a*a*a - 84*k*a*a*b*b);
		double k1114 = (-1.0/(350*b*b*a*a))*(-42*b*b*v*a*a - 110*b*b*b*b + 65*a*a*a*a - 14*k*a*a*b*b);
		double k1115 = (2.0/(175*b*a*a*a))*(-28*b*b*v*a*a - 10*b*b*b*b + 45*a*a*a*a - 56*k*a*a*b*b);
		double k1116 = (1.0/(525*b*a*a))*(-14*b*b*v*a*a - 30*b*b*b*b + 65*a*a*a*a - 28*k*a*a*b*b);

		double k1212 = (4.0/(1575*b*a))*(14*b*b*v*a*a + 15*b*b*b*b + 15*a*a*a*a + 28*k*a*a*b*b);
		double k1213 = (1.0/(350*b*b*a*a))*(-42*b*b*v*a*a - 110*b*b*b*b + 65*a*a*a*a - 14*k*a*a*b*b);
		double k1214 = (1.0/(1050*b*b*a))*(42*b*b*v*a*a - 110*b*b*b*b + 45*a*a*a*a + 14*k*a*a*b*b);
		double k1215 = (-1.0/(525*b*a*a))*(-14*b*b*v*a*a - 30*b*b*b*b + 65*a*a*a*a - 28*k*a*a*b*b);
		double k1216 = (-1.0/(1575*b*a))*(14*b*b*v*a*a - 30*b*b*b*b + 45*a*a*a*a + 28*k*a*a*b*b);

		double k1313 = (12.0/(175*b*b*b*a*a*a))*(42*b*b*v*a*a + 65*b*b*b*b + 65*a*a*a*a + 84*k*a*a*b*b);
		double k1314 = (2.0/(175*b*b*b*a*a))*(126*b*b*v*a*a + 195*b*b*b*b + 55*a*a*a*a + 42*k*a*a*b*b);
		double k1315 = (-2.0/(175*b*b*a*a*a))*(126*b*b*v*a*a + 55*b*b*b*b + 195*a*a*a*a + 42*k*a*a*b*b);
		double k1316 = (-1.0/(350*b*b*a*a))*(77*b*b*v*a*a + 110*b*b*b*b + 110*a*a*a*a + 14*k*a*a*b*b);

		double k1414 = (4.0/(175*b*b*b*a))*(14*b*b*v*a*a + 65*b*b*b*b + 5*a*a*a*a + 28*k*a*a*b*b);
		double k1415 = (-1.0/(350*b*b*a*a))*(427*b*b*v*a*a + 110*b*b*b*b + 110*a*a*a*a + 14*k*a*a*b*b);
		double k1416 = (-2.0/(525*b*b*a))*(42*b*b*v*a*a + 55*b*b*b*b + 15*a*a*a*a + 14*k*a*a*b*b);

		double k1515 = (4.0/(175*b*a*a*a))*(14*b*b*v*a*a + 5*b*b*b*b + 65*a*a*a*a + 28*k*a*a*b*b);
		double k1516 = (2.0/(525*b*a*a))*(42*b*b*v*a*a + 15*b*b*b*b + 55*a*a*a*a + 14*k*a*a*b*b);

		double k1616 = (4.0/(1575*b*a))*(14*b*b*v*a*a + 15*b*b*b*b + 15*a*a*a*a + 28*k*a*a*b*b);

		IMatrix K = new IMatrix(16,16);
		
		K.setElement(0,0,k11);   K.setElement(0,1,k12);   K.setElement(0,2,k13);   K.setElement(0,3,k14);
		K.setElement(0,4,k15);   K.setElement(0,5,k16);   K.setElement(0,6,k17);   K.setElement(0,7,k18);
		K.setElement(0,8,k19);   K.setElement(0,9,k110);  K.setElement(0,10,k111); K.setElement(0,11,k112);
		K.setElement(0,12,k113); K.setElement(0,13,k114); K.setElement(0,14,k115); K.setElement(0,15,k116);
		
		K.setElement(1,0,k12);   K.setElement(1,1,k22);   K.setElement(1,2,k23);   K.setElement(1,3,k24);
		K.setElement(1,4,k25);   K.setElement(1,5,k26);   K.setElement(1,6,k27);   K.setElement(1,7,k28);
		K.setElement(1,8,k29);   K.setElement(1,9,k210);  K.setElement(1,10,k211); K.setElement(1,11,k212);
		K.setElement(1,12,k213); K.setElement(1,13,k214); K.setElement(1,14,k215); K.setElement(1,15,k216);

		K.setElement(2,0,k13);   K.setElement(2,1,k23);   K.setElement(2,2,k33);   K.setElement(2,3,k34);
		K.setElement(2,4,k35);   K.setElement(2,5,k36);   K.setElement(2,6,k37);   K.setElement(2,7,k38);
		K.setElement(2,8,k39);   K.setElement(2,9,k310);  K.setElement(2,10,k311); K.setElement(2,11,k312);
		K.setElement(2,12,k313); K.setElement(2,13,k314); K.setElement(2,14,k315); K.setElement(2,15,k316);

		K.setElement(3,0,k14);   K.setElement(3,1,k24);   K.setElement(3,2,k34);   K.setElement(3,3,k44);
		K.setElement(3,4,k45);   K.setElement(3,5,k46);   K.setElement(3,6,k47);   K.setElement(3,7,k48);
		K.setElement(3,8,k49);   K.setElement(3,9,k410);  K.setElement(3,10,k411); K.setElement(3,11,k412);
		K.setElement(3,12,k413); K.setElement(3,13,k414); K.setElement(3,14,k415); K.setElement(3,15,k416);

		K.setElement(4,0,k15);   K.setElement(4,1,k25);   K.setElement(4,2,k35);   K.setElement(4,3,k45);
		K.setElement(4,4,k55);   K.setElement(4,5,k56);   K.setElement(4,6,k57);   K.setElement(4,7,k58);
		K.setElement(4,8,k59);   K.setElement(4,9,k510);  K.setElement(4,10,k511); K.setElement(4,11,k512);
		K.setElement(4,12,k513); K.setElement(4,13,k514); K.setElement(4,14,k515); K.setElement(4,15,k516);

		K.setElement(5,0,k16);   K.setElement(5,1,k26);   K.setElement(5,2,k36);   K.setElement(5,3,k46);
		K.setElement(5,4,k56);   K.setElement(5,5,k66);   K.setElement(5,6,k67);   K.setElement(5,7,k68);
		K.setElement(5,8,k69);   K.setElement(5,9,k610);  K.setElement(5,10,k611); K.setElement(5,11,k612);
		K.setElement(5,12,k613); K.setElement(5,13,k614); K.setElement(5,14,k615); K.setElement(5,15,k616);

		K.setElement(6,0,k17);   K.setElement(6,1,k27);   K.setElement(6,2,k37);   K.setElement(6,3,k47);
		K.setElement(6,4,k57);   K.setElement(6,5,k67);   K.setElement(6,6,k77);   K.setElement(6,7,k78);
		K.setElement(6,8,k79);   K.setElement(6,9,k710);  K.setElement(6,10,k711); K.setElement(6,11,k712);
		K.setElement(6,12,k713); K.setElement(6,13,k714); K.setElement(6,14,k715); K.setElement(6,15,k716);

		K.setElement(7,0,k18);   K.setElement(7,1,k28);   K.setElement(7,2,k38);   K.setElement(7,3,k48);
		K.setElement(7,4,k58);   K.setElement(7,5,k68);   K.setElement(7,6,k78);   K.setElement(7,7,k88);
		K.setElement(7,8,k89);   K.setElement(7,9,k810);  K.setElement(7,10,k811); K.setElement(7,11,k812);
		K.setElement(7,12,k813); K.setElement(7,13,k814); K.setElement(7,14,k815); K.setElement(7,15,k816);

		K.setElement(8,0,k19);   K.setElement(8,1,k29);   K.setElement(8,2,k39);   K.setElement(8,3,k49);
		K.setElement(8,4,k59);   K.setElement(8,5,k69);   K.setElement(8,6,k79);   K.setElement(8,7,k89);
		K.setElement(8,8,k99);   K.setElement(8,9,k910);  K.setElement(8,10,k911); K.setElement(8,11,k912);
		K.setElement(8,12,k913); K.setElement(8,13,k914); K.setElement(8,14,k915); K.setElement(8,15,k916);

		K.setElement(9,0,k110);   K.setElement(9,1,k210);   K.setElement(9,2,k310);   K.setElement(9,3,k410);
		K.setElement(9,4,k510);   K.setElement(9,5,k610);   K.setElement(9,6,k710);   K.setElement(9,7,k810);
		K.setElement(9,8,k910);   K.setElement(9,9,k1010);  K.setElement(9,10,k1011); K.setElement(9,11,k1012);
		K.setElement(9,12,k1013); K.setElement(9,13,k1014); K.setElement(9,14,k1015); K.setElement(9,15,k1016);

		K.setElement(10,0,k111);   K.setElement(10,1,k211);   K.setElement(10,2,k311);   K.setElement(10,3,k411);
		K.setElement(10,4,k511);   K.setElement(10,5,k611);   K.setElement(10,6,k711);   K.setElement(10,7,k811);
		K.setElement(10,8,k911);   K.setElement(10,9,k1011);  K.setElement(10,10,k1111); K.setElement(10,11,k1112);
		K.setElement(10,12,k1113); K.setElement(10,13,k1114); K.setElement(10,14,k1115); K.setElement(10,15,k1116);

		K.setElement(11,0,k112);   K.setElement(11,1,k212);   K.setElement(11,2,k312);   K.setElement(11,3,k412);
		K.setElement(11,4,k512);   K.setElement(11,5,k612);   K.setElement(11,6,k712);   K.setElement(11,7,k812);
		K.setElement(11,8,k912);   K.setElement(11,9,k1012);  K.setElement(11,10,k1112); K.setElement(11,11,k1212);
		K.setElement(11,12,k1213); K.setElement(11,13,k1214); K.setElement(11,14,k1215); K.setElement(11,15,k1216);

		K.setElement(12,0,k113);   K.setElement(12,1,k213);   K.setElement(12,2,k313);   K.setElement(12,3,k413);
		K.setElement(12,4,k513);   K.setElement(12,5,k613);   K.setElement(12,6,k713);   K.setElement(12,7,k813);
		K.setElement(12,8,k913);   K.setElement(12,9,k1013);  K.setElement(12,10,k1113); K.setElement(12,11,k1213);
		K.setElement(12,12,k1313); K.setElement(12,13,k1314); K.setElement(12,14,k1315); K.setElement(12,15,k1316);

		K.setElement(13,0,k114);   K.setElement(13,1,k214);   K.setElement(13,2,k314);   K.setElement(13,3,k414);
		K.setElement(13,4,k514);   K.setElement(13,5,k614);   K.setElement(13,6,k714);   K.setElement(13,7,k814);
		K.setElement(13,8,k914);   K.setElement(13,9,k1014);  K.setElement(13,10,k1114); K.setElement(13,11,k1214);
		K.setElement(13,12,k1314); K.setElement(13,13,k1414); K.setElement(13,14,k1415); K.setElement(13,15,k1416);

		K.setElement(14,0,k115);   K.setElement(14,1,k215);   K.setElement(14,2,k315);   K.setElement(14,3,k415);
		K.setElement(14,4,k515);   K.setElement(14,5,k615);   K.setElement(14,6,k715);   K.setElement(14,7,k815);
		K.setElement(14,8,k915);   K.setElement(14,9,k1015);  K.setElement(14,10,k1115); K.setElement(14,11,k1215);
		K.setElement(14,12,k1315); K.setElement(14,13,k1415); K.setElement(14,14,k1515); K.setElement(14,15,k1516);

		K.setElement(15,0,k116);   K.setElement(15,1,k216);   K.setElement(15,2,k316);   K.setElement(15,3,k416);
		K.setElement(15,4,k516);   K.setElement(15,5,k616);   K.setElement(15,6,k716);   K.setElement(15,7,k816);
		K.setElement(15,8,k916);   K.setElement(15,9,k1016);  K.setElement(15,10,k1116); K.setElement(15,11,k1216);
		K.setElement(15,12,k1316); K.setElement(15,13,k1416); K.setElement(15,14,k1516); K.setElement(15,15,k1616);

		return K;
	}

	public String getUnknownDualVariableLabel() {
		// TODO Auto-generated method stub
		return null;
	}
	
	private double getCte(double x, double y){
		if(x > y){
			return x;
		}else{
			return y;
		}
	}

}
