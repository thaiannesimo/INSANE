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

import java.util.ArrayList;

import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.IVector;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/**
 * A class representing a line analysis model in 3D.
 * @author Marcelo Lucas, Roque Pitangueira, Flavio Fonseca
 * @since September 2004, last modified September 2007
 */
public class Line_3D extends Line {

	private static final long serialVersionUID = 1L;

	/** {@inheritDoc}*/
	@Override
	protected int getNdf() {
		return 3;
	}

	/** {@inheritDoc}*/
	@Override
	public String getLabel() {
		return "Line_3D";
	}

	/** {@inheritDoc}*/
	@Override
	public ArrayList<StringPointValues> getDOFLabels(int n) {
		ArrayList<StringPointValues> al = new ArrayList<StringPointValues>();
		StringPointValues spv = new StringPointValues();
		spv.addPointValue("Dx");
		spv.addPointValue("Dy");
		spv.addPointValue("Dz");
		for (int i = 0; i < n; i++) {
			al.add(i, spv);
		}
		return al;
	}

	/** {@inheritDoc}*/
	@Override
	public int getDominion() {
		return 3;
	}

	/** {@inheritDoc}*/
	@Override
	public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cn) {
		
		//Calculating element length, cx, cy, cz and cxz
		IPoint3d point1 = new IPoint3d(cn.getElement(0, 0), cn.getElement(0, 1), cn.getElement(0, 2));
		IPoint3d point2 = new IPoint3d(cn.getElement(1, 0), cn.getElement(1, 1), cn.getElement(1, 2));
		double l = point1.distance(point2);
		double cx = (cn.getElement(1, 0) - cn.getElement(0, 0)) / l;
		double cy = (cn.getElement(1, 1) - cn.getElement(0, 1)) / l;
		double cz = (cn.getElement(1, 2) - cn.getElement(0, 2)) / l;
		double cxz = java.lang.Math.sqrt(cx * cx + cz * cz);

		//"Default" transformation matrix
		IMatrix t = new IMatrix(3 * cn.getNumRow(), 3 * cn.getNumRow());
		IMatrix aux = new IMatrix(3, 3);
		aux.setZero();
		//Setting the value of the matrix for a non-vertical element
		if (cy != 1 && cy != -1) {
			aux.setElement(0, 0, cx);
			aux.setElement(0, 1, cy);
			aux.setElement(0, 2, cz);
			aux.setElement(1, 0, -cx * cy / cxz);
			aux.setElement(1, 1, cxz);
			aux.setElement(1, 2, -cy * cz / cxz);
			aux.setElement(2, 0, -cz / cxz);
			aux.setElement(2, 2, cx / cxz);
		
		//Setting the value of the matrix for a vertical element
		} else {
			aux.setElement(0, 1, cy);
			aux.setElement(1, 0, -cy);
			aux.setElement(2, 2, 1);
		}

		//Inserting the aux matrix at the correct positions
		for (int i = 0; i < cn.getNumRow(); i++) {
			aux.copySubMatrix(0, 0, 2, 2, 3 * i, 3 * i, t);
		}
		
		return t;
		
		/*
		IMatrix transf = new IMatrix(3 * cn.getNumRow(), 3 * cn.getNumRow());
		
		transf.setZero();
		IMatrix r = new IMatrix(1, 3);
		r.mul(dl, cn);
		double moduloR = Math.sqrt(Math.pow(r.getElement(0, 0), 2.0) + Math.pow(r.getElement(0, 1), 2.0) + Math.pow(r.getElement(0, 2), 2.0)); 
		double n = (r.getElement(0, 2) / moduloR);
		IMatrix aux = new IMatrix(3, 3);
		aux.setZero();

		//Setting the value of the matrix for an element whose local x axis is not parallel to the global z axis
		if (n != 1 && n != -1) {

			//Setting the value of the variable l, m, n and d
			double l = (r.getElement(0, 0) / moduloR);
			double m = (r.getElement(0, 1) / moduloR);
			double d = Math.sqrt(Math.pow(l, 2) + Math.pow(m, 2));

			//Setting the value of the aux matrix
			aux.setElement(0, 0, l);
			aux.setElement(0, 1, m);
			aux.setElement(0, 2, n);
			aux.setElement(1, 0, -m / d);
			aux.setElement(1, 1, l / d);
			aux.setElement(2, 0, -l * n / d);
			aux.setElement(2, 1, -m * n / d);
			aux.setElement(2, 2, d);
		
		//Setting the value of the matrix for an element whose positive local x axis is parallel to the global positive z axis
		} else if (n == 1) {
			//Setting the value of the aux matrix
			aux.setElement(0, 2, 1);
			aux.setElement(1, 1, 1);
			aux.setElement(2, 0, -1);
		
		//Setting the value of the matrix for an element whose positive local x axis opposites the global positive z axis
		} else {
			//Setting the value of the aux matrix
			aux.setElement(0, 2, -1);
			aux.setElement(1, 1, 1);
			aux.setElement(2, 0, 1);
		}

		//Inserting the aux matrix at the correct positions
		for (int i = 0; i < cn.getNumRow(); i++) {
			aux.copySubMatrix(0, 0, 2, 2, 3 * i, 3 * i, transf);
		}
		return (transf);
		*/
	}
	
	/** {@inheritDoc}*/
	@Override
	public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
		
		IMatrix b = new IMatrix(1, 3 * d.getNumCol());
		b.setZero();
		for (int i = 0; i < d.getNumCol(); i++) {
			b.setElement(0, 3 * i, d.getElement(0, i));
		}
				
		double jacobian = this.getJacobianTransformation(d, c);
		b.scale(1 / jacobian);
		
		return b;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c, IMatrix u) {
		IMatrix b = new IMatrix(1, 3 * d.getNumCol());
		b.setZero();
		
		//Calculating element length, cx, cy, cz
		IPoint3d point1 = new IPoint3d(c.getElement(0, 0), c.getElement(0, 1), c.getElement(0, 2));
		IPoint3d point2 = new IPoint3d(c.getElement(1, 0), c.getElement(1, 1), c.getElement(1, 2));
		double l = point1.distance(point2);		
		double cx0 = (point2.getX() - point1.getX()) / l;
		double cy0 = (point2.getY() - point1.getY()) / l;
		double cz0 = (point2.getZ() - point1.getZ()) / l;
		double sx0 = point2.distance(new IPoint3d(point2.getX(), point1.getY(), point1.getZ())) / l;
		double sy0 = point2.distance(new IPoint3d(point1.getX(), point2.getY(), point1.getZ())) / l;
		double sz0 = point2.distance(new IPoint3d(point1.getX(), point1.getY(), point2.getZ())) / l;

		IPoint3d point1b = new IPoint3d(c.getElement(0, 0) + u.getElement(0, 0), c.getElement(0, 1) + u.getElement(0, 1), c.getElement(0, 2) + u.getElement(0, 2));
		IPoint3d point2b = new IPoint3d(c.getElement(1, 0) + u.getElement(1, 0), c.getElement(1, 1) + u.getElement(1, 1), c.getElement(1, 2) + u.getElement(1, 2));
		double l1 = point1b.distance(point2b);
		double cx1 = (point2b.getX() - point1b.getX()) / l1;
		double cy1 = (point2b.getY() - point1b.getY()) / l1;
		double cz1 = (point2b.getZ() - point1b.getZ()) / l1;
		double sx1 = point2b.distance(new IPoint3d(point2b.getX(), point1b.getY(), point1b.getZ())) / l1;
		double sy1 = point2b.distance(new IPoint3d(point1b.getX(), point2b.getY(), point1b.getZ())) / l1;
		double sz1 = point2b.distance(new IPoint3d(point1b.getX(), point1b.getY(), point2b.getZ())) / l1;
		
		double cx2 = cx1 * cx0 + sx1 * sx0;
		double cy2 = cy1 * cy0 + sy1 * sy0;
		double cz2 = cz1 * cz0 + sz1 * sz0;
		
		double sx2 = sx1 * cx0 - sx0 * cx1;
		double sy2 = sy1 * cy0 - sy0 * cy1;
		double sz2 = sz1 * cz0 - sz0 * cz1;
				
		/*
		System.out.println("cx0 = " + cx0);
		System.out.println("sy0 = " + sy0);
		System.out.println("cy0 = " + cy0);
		System.out.println("sx0 = " + sx0);
		System.out.println("cz0 = " + cz0);
		System.out.println("sz0 = " + sz0);
		System.out.println("cx0^2 + cy0^2 + cz0^2 = " + (cx0 * cx0 + cy0 * cy0 + cz0 * cz0));
		System.out.println(" ");
		System.out.println("cx1 = " + cx1);
		System.out.println("sy1 = " + sy1);
		System.out.println("cy1 = " + cy1);
		System.out.println("sx1 = " + sx1);
		System.out.println("cz1 = " + cz1);
		System.out.println("sz1 = " + sz1);
		System.out.println("cx1^2 + cy1^2 + cz1^2 = " + (cx1 * cx1 + cy1 * cy1 + cz1 * cz1));
		System.out.println(" ");
		System.out.println("cx2 = " + cx2);
		System.out.println("cy2 = " + cy2);
		System.out.println("sx2 = " + sx2);
		System.out.println("sy2 = " + sy2);
		System.out.println("cz2 = " + cz2);
		System.out.println("sz2 = " + sz2);
		System.out.println("cx2^2 + cy2^2 + cz2^2 = " + (cx2 * cx2 + cy2 * cy2 + cz2 * cz2));
		System.out.println(" ");
		*/
		/*
		for (int i = 0; i < d.getNumCol(); i++) {
			b.setElement(0, 3 * i, d.getElement(0, i) * (cx2 - 1));
			b.setElement(0, 3 * i + 1, d.getElement(0, i) * cy2);
			b.setElement(0, 3 * i + 2, d.getElement(0, i) * cz2);
		}
		*/
		
		for (int i = 0; i < d.getNumCol(); i++) {
			b.setElement(0, 3 * i, d.getElement(0, i) * (cx2 - 1));
			b.setElement(0, 3 * i + 1, d.getElement(0, i) * cy2);
			b.setElement(0, 3 * i + 2, d.getElement(0, i) * cz2);
		}
		
		double jacobian = this.getJacobianTransformation(d, c);
		b.scale(1 / jacobian);
		
		System.out.println(b);
		
		return b;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getNonLinearDualInternalVariablesMatrix(IVector a) {

		IMatrix mat = new IMatrix(3, 3);
		mat.setZero();
		
		mat.setElement(0, 0, a.getElement(0));
		mat.setElement(1, 1, a.getElement(0));
		mat.setElement(2, 2, a.getElement(0));
		
		return mat;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getNonLinearInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
		IMatrix b = new IMatrix(3, 3 * d.getNumCol());
		b.setZero();
		for (int i = 0; i < d.getNumCol(); i++) {
			b.setElement(0, 3 * i, d.getElement(0, i));
			b.setElement(1, 3 * i + 1, d.getElement(0, i));
			b.setElement(2, 3 * i + 2, d.getElement(0, i));
		}
				
		double jacobian = this.getJacobianTransformation(d, c);
		b.scale(1 / jacobian);
		
		return b;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix modifyNonLinearInternalVariablesOperator(IMatrix e, IMatrix p) {
		return e;
	}
	
}
