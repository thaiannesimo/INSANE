/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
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
package br.ufmg.dees.insane.continuousPointModel;

import junit.framework.TestCase;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;

/** 
 * A test of class ReissnerMindlinPlatePoint.
 * @author Samir Silva
 * @since 16/10/2006
 */
public class ReissnerMindlinPlatePointTest extends TestCase {

	private ReissnerMindlinPlatePoint rMPP;
	private IMatrix e;
	private IMatrix c;

	private final IVector iV = new IVector(5);
	private final IVector a = new IVector(6);
	private IMatrix A;

	@Override
	protected void setUp() throws Exception {
		rMPP = new ReissnerMindlinPlatePoint();

		e = new IMatrix(6,6);
		e.setZero();
		e.setElement(0,0,1);  e.setElement(0,1,0.25);  e.setElement(1,0,0.25);  e.setElement(1,1,1);
		e.setElement(2,2,1);   e.setElement(3,3,0.4); e.setElement(4,4,0.4); e.setElement(5,5,0.4);  

		c = new IMatrix(3,1);
		c.setZero();
		c.setElement(0,0,0);      c.setElement(1,0,0);     c.setElement(2,0,0.1);

		iV.setElement(0,1);  iV.setElement(1,2);  iV.setElement(2,3);  iV.setElement(3,4);  iV.setElement(4,5);

		a.setElement(0,1);  a.setElement(1,2);  a.setElement(2,3);  
		a.setElement(3,4);  a.setElement(4,5);  a.setElement(5,0);

		A  = new IMatrix(3,3);
		A.setZero();
		A.setElement(0,0,1);  A.setElement(0,1,3);  A.setElement(0,2,4);
		A.setElement(1,0,3);  A.setElement(1,1,2);  A.setElement(1,2,5);
		A.setElement(2,0,4);  A.setElement(2,1,5);  

	}

	public void testGetInternalVariableOperator(){
		IMatrix l = new IMatrix(5,5);
		l.setZero();
		l.setElement(0,0,0.1);
		l.setElement(1,1,0.1);
		l.setElement(2,2,0.1);
		l.setElement(3,3,1);
		l.setElement(4,4,1);

		assertEquals(l, rMPP.getInternalVariableOperator(null,null,null,c)); 
	}

	public void testGetDualInternalVariableOperator(){
		IMatrix D = new IMatrix(5,5);
		D.setZero();

		double E = 1;  double v = 0.25;  double G = 0.4;  double cte = 1/(1-v*v);

		D.setElement(0,0,(E*cte));    D.setElement(0,1,(E*v*cte));
		D.setElement(1,0,(E*v*cte));  D.setElement(1,1,(E*cte));
		D.setElement(2,2,G);
		D.setElement(3,3,(5*G/6));
		D.setElement(4,4,(5*G/6));

		assertEquals(D, rMPP.getDualInternalVariableOperator(e)); 
	}

	public void testGetNumberOfInternalVariables() {
		assertEquals("error", 5, rMPP.getNumberOfInternalVariables(),0);
	}

	public void testGetNumberOfDualInternalVariables() {
		assertEquals("error", 5, rMPP.getNumberOfDualInternalVariables(),0);
	}

	public void testGetInternalVariablesTensor(){
		IVector v = new IVector(6);

		v.setElement(0,1);  v.setElement(1,2);  v.setElement(2,3);  v.setElement(3,4);  v.setElement(4,5);

		assertEquals(v, rMPP.getInternalVariablesTensor(iV, null));
	}

	public void testExpandVector(){
		IVector v = new IVector(6);

		v.setElement(0,1);  v.setElement(1,2);  v.setElement(2,3);  v.setElement(3,4);  v.setElement(4,5);

		assertEquals(v, rMPP.expandVector(iV));
	}

	public void testExpandTensor(){
		IMatrix m = new IMatrix(3,3);
		m.setZero();

		m.setElement(0,0,1);  m.setElement(0,1,3);  m.setElement(0,2,4);
		m.setElement(1,0,3);  m.setElement(1,1,2);  m.setElement(1,2,5);
		m.setElement(2,0,4);  m.setElement(2,1,5);

		assertEquals(m, rMPP.toTensor(iV));
	}

	public void testReduceVector(){
		IVector v = new IVector(5);

		v.setElement(0,1);  v.setElement(1,2);  v.setElement(2,3);  v.setElement(3,4);  v.setElement(4,5);

		assertEquals(v, rMPP.reducedVector(a));
	}

	public void testReduceTensor(){
		IVector v = new IVector(5);

		v.setElement(0,1);  v.setElement(1,2);  v.setElement(2,3);  v.setElement(3,4);  v.setElement(4,5);

		assertEquals(v, rMPP.toVector(A));
	}
	
}