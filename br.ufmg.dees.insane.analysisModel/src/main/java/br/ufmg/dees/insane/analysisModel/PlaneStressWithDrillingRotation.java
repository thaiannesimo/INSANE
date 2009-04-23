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
package br.ufmg.dees.insane.analysisModel;

import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/** 
 * A class representing PlaneStressWithDrillingRotation.
 * @author Flavio Ajeje, Roque Pitangueira
 * @since 29/11/2008
 */
public class PlaneStressWithDrillingRotation extends PlaneStress {

	private static final long serialVersionUID = 1L;

	/** {@inheritDoc} */
	@Override
	public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
		IMatrix b = new IMatrix(3, 12);
		b.setZero();		
		IMatrix cn14 = new IMatrix(4, 2);
		cn14 = c;
		IMatrix cn18 = new IMatrix(8, 2);
				
		cn18.setElement(0, 0, (c.getElement(0, 0)));
		cn18.setElement(0, 1, (c.getElement(0, 1)));
		cn18.setElement(2, 0, (c.getElement(1, 0)));
		cn18.setElement(2, 1, (c.getElement(1, 1)));
		cn18.setElement(4, 0, (c.getElement(2, 0)));
		cn18.setElement(4, 1, (c.getElement(2, 1)));
		cn18.setElement(6, 0, (c.getElement(3, 0)));
		cn18.setElement(6, 1, (c.getElement(3, 1)));
		cn18.setElement(1, 0, (c.getElement(0, 0) + c.getElement(1, 0)) / 2);
		cn18.setElement(1, 1, (c.getElement(0, 1) + c.getElement(1, 1)) / 2);
		cn18.setElement(3, 0, (c.getElement(1, 0) + c.getElement(2, 0)) / 2);
		cn18.setElement(3, 1, (c.getElement(1, 1) + c.getElement(2, 1)) / 2);
		cn18.setElement(5, 0, (c.getElement(2, 0) + c.getElement(3, 0)) / 2);
		cn18.setElement(5, 1, (c.getElement(2, 1) + c.getElement(3, 1)) / 2);
		cn18.setElement(7, 0, (c.getElement(3, 0) + c.getElement(0, 0)) / 2);
		cn18.setElement(7, 1, (c.getElement(3, 1) + c.getElement(0, 1)) / 2);
				
		IMatrix dl14 = new IMatrix(2, 4);
		d.copySubMatrix(0, 0, 2, 4, 0, 0, dl14);
		IMatrix dl18 = new IMatrix(2, 8);
		d.copySubMatrix(0, 4, 2, 8, 0, 0, dl18);
		IMatrix dG14 = new IMatrix(2, 4);
		dG14.setZero();
		IMatrix j114 = this.invertJacobian(this.getJacobian(dl14, cn14));
		dG14.mul(j114, dl14);
		IMatrix dG18 = new IMatrix(2, 8);
		dG18.setZero();
		IMatrix j118 = this.invertJacobian(this.getJacobian(dl18, cn18));
		dG18.mul(j118, dl18);
		IMatrix g = this.getG(dG18, n, cn18, d);
		for (int i = 0; i < 4; i++) {
			b.setElement(0, (3 * i), dG14.getElement(0, i));
			b.setElement(1, ((3 * i) + 1), dG14.getElement(1, i));
			b.setElement(2, (3 * i), dG14.getElement(1, i));
			b.setElement(2, ((3 * i) + 1), dG14.getElement(0, i));
			b.setElement(0, (3 * i) + 2, g.getElement(0, i));
			b.setElement(1, (3 * i) + 2, g.getElement(1, i));
			b.setElement(2, (3 * i) + 2, g.getElement(2, i));
		}
		return b;
	}


	/** 
	 * Returns the gVector matrix according to this analysis model.
	 * @param dG The matrix containing global derivates of shape functions.
	 * @param n The vector containing shape functions in natural coordinates.
	 * @param cN18 The matrix containing the nodal coordinates in cartesian system.
	 * @param d The number that indicates the node number.
	 * @return The gVector matrix according to this analysis model.
	 */
	private IMatrix getG(IMatrix dG, IVector n, IMatrix cN18, IMatrix d) {

		IMatrix g = new IMatrix(3, 4);

		double x1 = cN18.getElement(0, 0);
		double x2 = cN18.getElement(2, 0);
		double x3 = cN18.getElement(4, 0);
		double x4 = cN18.getElement(6, 0);
		double y1 = cN18.getElement(0, 1);
		double y2 = cN18.getElement(2, 1);
		double y3 = cN18.getElement(4, 1);
		double y4 = cN18.getElement(6, 1);
		
		double n8x = dG.getElement(0, 7);
		double n5x = dG.getElement(0, 1);
		double n8y = dG.getElement(1, 7);
		double n5y = dG.getElement(1, 1);
		
		double x12 = x2 - x1;
		double x14 = x4 - x1;
		double y12 = y2 - y1;
		double y14 = y4 - y1;
		double l12 = Math.sqrt(Math.pow(x12, 2) + Math.pow(y12, 2));
		double l14 = Math.sqrt(Math.pow(x14, 2) + Math.pow(y14, 2));
		double c12 = y12 / l12;
		double c14 = y14 / l14;
		double s12 = -x12 / l12;
		double s14 = -x14 / l14;

		g.setElement(0, 0, l14 * c14 * n8x - l12 * c12 * n5x);
		g.setElement(1, 0, l14 * s14 * n8y - l12 * s12 * n5y);
		g.setElement(2, 0, (l14 * c14 * n8y - l12 * c12 * n5y) + (l14 * s14 * n8x - l12 * s12 * n5x));
		
		
		
		double n6x = dG.getElement(0, 3);
		double n6y = dG.getElement(1, 3);
		
		double x23 = x3 - x2;
		double x21 = x1 - x2;
		double y23 = y3 - y2;
		double y21 = y1 - y2;
		double l23 = Math.sqrt(Math.pow(x23, 2) + Math.pow(y23, 2));
		double l21 = Math.sqrt(Math.pow(x21, 2) + Math.pow(y21, 2));
		double c23 = y23 / l23;
		double c21 = y21 / l21;
		double s23 = -x23 / l23;
		double s21 = -x21 / l21;

		g.setElement(0, 1, l21 * c21 * n5x - l23 * c23 * n6x);
		g.setElement(1, 1, l21 * s21 * n5y - l23 * s23 * n6y);
		g.setElement(2, 1, (l21 * c21 * n5y - l23 * c23 * n6y) + (l21 * s21 * n5x - l23 * s23 * n6x));
		
		double n7x = dG.getElement(0, 5);
		double n7y = dG.getElement(1, 5);
		
		double x34 = x4 - x3;
		double x32 = x2 - x3;
		double y34 = y4 - y3;
		double y32 = y2 - y3;
		double l34 = Math.sqrt(Math.pow(x34, 2) + Math.pow(y34, 2));
		double l32 = Math.sqrt(Math.pow(x32, 2) + Math.pow(y32, 2));
		double c34 = y34 / l34;
		double c32 = y32 / l32;
		double s34 = -x34 / l34;
		double s32 = -x32 / l32;

		g.setElement(0, 2, l32 * c32 * n6x - l34 * c34 * n7x);
		g.setElement(1, 2, l32 * s32 * n6y - l34 * s34 * n7y);
		g.setElement(2, 2, (l32 * c32 * n6y - l34 * c34 * n7y) + (l32 * s32 * n6x - l34 * s34 * n7x));
		
		
		double x41 = x1 - x4;
		double x43 = x3 - x4;
		double y41 = y1 - y4;
		double y43 = y3 - y4;
		double l41 = Math.sqrt(Math.pow(x41, 2) + Math.pow(y41, 2));
		double l43 = Math.sqrt(Math.pow(x43, 2) + Math.pow(y43, 2));
		double c41 = y41 / l41;
		double c43 = y43 / l43;
		double s41 = -x41 / l41;
		double s43 = -x43 / l43;

		g.setElement(0, 3, l43 * c43 * n7x - l41 * c41 * n8x);
		g.setElement(1, 3, l43 * s43 * n7y - l41 * s41 * n8y);
		g.setElement(2, 3, (l43 * c43 * n7y - l41 * c41 * n8y) + (l43 * s43 * n7x - l41 * s41 * n8x));
		
		g.scale(1.0 / 8.0);
		return g;
	}
	

	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return "PlaneStressWithDrillingRotation";
	}


	/** {@inheritDoc} */
	@Override
	public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
		IMatrix transf = new IMatrix(cN.getNumRow() * 3, cN.getNumRow() * 3);
		transf.setIdentity();
		return transf;
	}
	
	/** {@inheritDoc} */
	@Override
	public int  getNumberOfDOF(int n) {
		return 3 * n;
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix getGeometricOperator(IVector n1) {
		IMatrix n = new IMatrix(3, 12);
		n.setZero();
		for (int i = 0; i < 4; i++) {
			n.setElement(0, i * 3, n1.getElement(i * 2));
			n.setElement(1, (i * 3) + 1, n1.getElement(i * 2));
			n.setElement(2, (i * 3) + 2, n1.getElement(i * 2));
		}
		return n;
	}
	
	/** 
	 * Returns the bMatrix matrix according to this analysis model.
	 * @param d The matrix containing local derivates of shape functions.
	 * @param n The vector containing shape functions in natural coordinates.
	 * @param c The matrix containing the nodal coordinates in cartesian system.
	 * @return The bMatrix matrix according to this analysis model.
	 */
	public IMatrix getb(IMatrix d, IVector n, IMatrix c) {
		IMatrix b = new IMatrix(1, 12);
		b.setZero();
		
		IMatrix cn14 = new IMatrix(4, 2);
		cn14 = c;
		IMatrix cn18 = new IMatrix(8, 2);
		
		
		cn18.setElement(0, 0, (c.getElement(0, 0)));
		cn18.setElement(0, 1, (c.getElement(0, 1)));
		cn18.setElement(2, 0, (c.getElement(1, 0)));
		cn18.setElement(2, 1, (c.getElement(1, 1)));
		cn18.setElement(4, 0, (c.getElement(2, 0)));
		cn18.setElement(4, 1, (c.getElement(2, 1)));
		cn18.setElement(6, 0, (c.getElement(3, 0)));
		cn18.setElement(6, 1, (c.getElement(3, 1)));
		cn18.setElement(1, 0, (c.getElement(0, 0) + c.getElement(1, 0)) / 2);
		cn18.setElement(1, 1, (c.getElement(0, 1) + c.getElement(1, 1)) / 2);
		cn18.setElement(3, 0, (c.getElement(1, 0) + c.getElement(2, 0)) / 2);
		cn18.setElement(3, 1, (c.getElement(1, 1) + c.getElement(2, 1)) / 2);
		cn18.setElement(5, 0, (c.getElement(2, 0) + c.getElement(3, 0)) / 2);
		cn18.setElement(5, 1, (c.getElement(2, 1) + c.getElement(3, 1)) / 2);
		cn18.setElement(7, 0, (c.getElement(3, 0) + c.getElement(0, 0)) / 2);
		cn18.setElement(7, 1, (c.getElement(3, 1) + c.getElement(0, 1)) / 2);
				
		IMatrix dl14 = new IMatrix(2, 4);
		d.copySubMatrix(0, 0, 2, 4, 0, 0, dl14);
		IMatrix dl18 = new IMatrix(2, 8);
		d.copySubMatrix(0, 4, 2, 8, 0, 0, dl18);
		IMatrix dG14 = new IMatrix(2, 4);
		dG14.setZero();
		IMatrix j114 = this.invertJacobian(this.getJacobian(dl14, cn14));
		dG14.mul(j114, dl14);
		IMatrix dG18 = new IMatrix(2, 8);
		dG18.setZero();
		IMatrix j118 = this.invertJacobian(this.getJacobian(dl18, cn18));
		dG18.mul(j118, dl18);
		
		IVector g = this.getg(dG18, n, cn18);
		for (int p = 0; p < 4; p++) {
			b.setElement(0, 3 * p, -0.5 * dG14.getElement(1, p));
			b.setElement(0, 3 * p + 1, 0.5 * dG14.getElement(0, p));
			b.setElement(0, 3 * p + 2, g.getElement(p));
		}		
		return b;
	}
	
	
	
	/** {@inheritDoc} */
	@Override
	public StringPointValues getDOFLabels() {
		StringPointValues spv = new StringPointValues();
		spv.addPointValue("Dx");
		spv.addPointValue("Dy");
		spv.addPointValue("Rz");
		return spv;
	}

	
	/** {@inheritDoc} */
	@Override
	public int getDOFindex(String s) {
		if (s.trim().equals("Dx")) {
			return 0;
		} else if (s.trim().equals("Dy")) {
			return 1;
		} else if (s.trim().equals("Rz")) {
			return 2;			
		} else {
			return -1;
		}
	}
	
	/** {@inheritDoc} */
	@Override
	public boolean containsDOFlabel(String s) {
		boolean b = false;
		if (s.trim().equals("Dx") 
				|| s.trim().equals("Dy")
				|| s.trim().equals("Rz")) {
			b = true;
		}
		return b;
	}
	
	/** 
	 * Returns the gVector matrix according to this analysis model.
	 * @param dG The matrix containing local derivates of shape functions.
	 * @param n The matrix containing the nodal coordinates in cartesian system.
	 * @param cN The matrix containing the nodal coordinates in cartesian system.
	 * @param i The number that indicates the node number.
	 * @return The gVector matrix according to this analysis model.
	 */
	private IVector getg(IMatrix dG, IVector n, IMatrix cN18) {

		IVector g = new IVector(4);

		double x1 = cN18.getElement(0, 0);
		double x2 = cN18.getElement(2, 0);
		double x3 = cN18.getElement(4, 0);
		double x4 = cN18.getElement(6, 0);
		double y1 = cN18.getElement(0, 1);
		double y2 = cN18.getElement(2, 1);
		double y3 = cN18.getElement(4, 1);
		double y4 = cN18.getElement(6, 1);
		
		double n8x = dG.getElement(0, 7);
		double n5x = dG.getElement(0, 1);
		double n8y = dG.getElement(1, 7);
		double n5y = dG.getElement(1, 1);
		
		double x12 = x2 - x1;
		double x14 = x4 - x1;
		double y12 = y2 - y1;
		double y14 = y4 - y1;
		double l12 = Math.sqrt(Math.pow(x12, 2) + Math.pow(y12, 2));
		double l14 = Math.sqrt(Math.pow(x14, 2) + Math.pow(y14, 2));
		double c12 = y12 / l12;
		double c14 = y14 / l14;
		double s12 = -x12 / l12;
		double s14 = -x14 / l14;

		g.setElement(0, -0.0625 * (l14 * c14 * n8y - l12 * c12 * n5y) + 0.0625 * (l14 * s14 * n8x - l12 * s12 * n5x) - n.getElement(0));
		
		
		
		double n6x = dG.getElement(0, 3);
		double n6y = dG.getElement(1, 3);
		
		double x23 = x3 - x2;
		double x21 = x1 - x2;
		double y23 = y3 - y2;
		double y21 = y1 - y2;
		double l23 = Math.sqrt(Math.pow(x23, 2) + Math.pow(y23, 2));
		double l21 = Math.sqrt(Math.pow(x21, 2) + Math.pow(y21, 2));
		double c23 = y23 / l23;
		double c21 = y21 / l21;
		double s23 = -x23 / l23;
		double s21 = -x21 / l21;

		g.setElement(1, -0.0625 * (l21 * c21 * n5y - l23 * c23 * n6y) + 0.0625 * (l21 * s21 * n5x - l23 * s23 * n6x) - n.getElement(1));
		
		double n7x = dG.getElement(0, 5);
		double n7y = dG.getElement(1, 5);
		
		double x34 = x4 - x3;
		double x32 = x2 - x3;
		double y34 = y4 - y3;
		double y32 = y2 - y3;
		double l34 = Math.sqrt(Math.pow(x34, 2) + Math.pow(y34, 2));
		double l32 = Math.sqrt(Math.pow(x32, 2) + Math.pow(y32, 2));
		double c34 = y34 / l34;
		double c32 = y32 / l32;
		double s34 = -x34 / l34;
		double s32 = -x32 / l32;

		g.setElement(2, -0.0625 * (l32 * c32 * n6y - l34 * c34 * n7y) + 0.0625 * (l32 * s32 * n6x - l34 * s34 * n7x) - n.getElement(2));

		
		double x41 = x1 - x4;
		double x43 = x3 - x4;
		double y41 = y1 - y4;
		double y43 = y3 - y4;
		double l41 = Math.sqrt(Math.pow(x41, 2) + Math.pow(y41, 2));
		double l43 = Math.sqrt(Math.pow(x43, 2) + Math.pow(y43, 2));
		double c41 = y41 / l41;
		double c43 = y43 / l43;
		double s41 = -x41 / l41;
		double s43 = -x43 / l43;

		g.setElement(3, -0.0625 * (l43 * c43 * n7y - l41 * c41 * n8y) + 0.0625 * (l43 * s43 * n7x - l41 * s41 * n8x) - n.getElement(3));
		
		return g;
	}

	public double getJacobianTransformation(IMatrix dl, IMatrix cN)	{	
		IMatrix dl14 = new IMatrix(2, 4);
		dl.copySubMatrix(0, 0, 2, 4, 0, 0, dl14);
		IMatrix jacobian = new IMatrix(2, 2);
		jacobian.setZero();
		jacobian.mul(dl14, cN);
		double detJ = jacobian.getElement(0, 0) * jacobian.getElement(1, 1) - jacobian.getElement(0, 1) * jacobian.getElement(1, 0);
		return detJ;
	
	}	
	
}

