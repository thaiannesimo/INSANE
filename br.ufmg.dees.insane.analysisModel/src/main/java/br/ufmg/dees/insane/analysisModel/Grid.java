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

import br.ufmg.dees.insane.util.geometricProperties.GeometricProperties;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/**
 * A class representing a PlaneTruss analysis model of a FrameElement.
 * @author Flavio Fonseca, Roque Pitangueira
 * @since September 2003, last modified September 2007
 */
public class Grid extends FrameElmAnalysis {

	private static final long serialVersionUID = 1L;

	/** {@inheritDoc} */
	@Override
	public int getDominion() {
		return 3;
	}
	
	/**
	 * Constructs a new Grid.
	 */
	public Grid() {
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
		IMatrix b = new IMatrix(3, 6);
		b.setElement(0, 0, d.getElement(1, 0));
		b.setElement(0, 2, d.getElement(2, 0));
		b.setElement(0, 3, d.getElement(4, 0));
		b.setElement(0, 5, d.getElement(5, 0));

		b.setElement(1, 1, d.getElement(0, 0));
		b.setElement(1, 4, d.getElement(3, 0));

		b.setElement(2, 0, d2.getElement(1, 0));
		b.setElement(2, 2, d2.getElement(2, 0));
		b.setElement(2, 3, d2.getElement(4, 0));
		b.setElement(2, 5, d2.getElement(5, 0));
		return b;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getDualInternalVariablesOperator(IMatrix e) {
		IMatrix d = new IMatrix(3, 3);
		d.setElement(1, 1, e.getElement(3, 3));
		d.setElement(2, 2, e.getElement(0, 0));
		return d;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix modifyDualInternalVariablesOperator(IMatrix e, GeometricProperties gps) {
		e.setElement(1, 1, e.getElement(1, 1) * gps.getInertiaX());
		e.setElement(2, 2, e.getElement(2, 2) * gps.getInertiaZ());
		return e;
	}

	/** {@inheritDoc} */
	@Override
	public IVector modifyDualInternalVariablesVector(IVector s, GeometricProperties gps) {
		s.setElement(0, 0);
		s.setElement(1, s.getElement(1) * gps.getInertiaX());
		s.setElement(2, s.getElement(2) * gps.getInertiaZ());
		return s;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getStateVariablesOperator(IMatrix n2, IVector n1, IMatrix c) {
		IMatrix n = new IMatrix(3, 6);
		n.setZero();
		n.setElement(0, 0, n1.getElement(1));
		n.setElement(0, 2, n1.getElement(2));
		n.setElement(0, 3, n1.getElement(4));
		n.setElement(0, 5, n1.getElement(5));
		n.setElement(1, 1, n1.getElement(0));
		n.setElement(1, 4, n1.getElement(3));
		n.setElement(2, 0, n2.getElement(1, 0));
		n.setElement(2, 2, n2.getElement(2, 0));
		n.setElement(2, 3, n2.getElement(4, 0));
		n.setElement(2, 5, n2.getElement(5, 0));
		return (n);
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfInternalVariables() {
		return 3;
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfDualInternalVariables() {
		return 3;
	}

	/** {@inheritDoc} */
	@Override
	public String[] getInternalVariablesLabels() {
		//GAMAy, PSIx, KAPAz
		String[] dLabels = {"\u03b3y", "\u03c8x", "\u03baz"};
		return dLabels;
	}

	/** {@inheritDoc} */
	@Override
	public String[] getDualInternalVariablesLabels() {
		String[] dLabels = {"Vy", "Tx", "Mz"};
		return dLabels;
	}

	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return "Grid";
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {

		//Calculating element length, cos and sin
		IPoint3d point1 = new IPoint3d(cN.getElement(0, 0), cN.getElement(0, 1), cN.getElement(0, 2));
		IPoint3d point2 = new IPoint3d(cN.getElement(1, 0), cN.getElement(1, 1), cN.getElement(1, 2));
		double l = point1.distance(point2);
		double sin = (cN.getElement(1, 2) - cN.getElement(0, 2)) / l;
		double cos = (cN.getElement(1, 0) - cN.getElement(0, 0)) / l;

		//"Default" transformation matrix
		IMatrix t = new IMatrix(6, 6);
		t.setElement(0, 0, 1.0);
		t.setElement(1, 1, cos);
		t.setElement(1, 2, sin);
		t.setElement(2, 1, -sin);
		t.setElement(2, 2, cos);
		t.setElement(3, 3, 1.0);
		t.setElement(4, 4, cos);
		t.setElement(4, 5, sin);
		t.setElement(5, 4, -sin);
		t.setElement(5, 5, cos);

		return t;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getRotationMatrix(IMatrix dl, IMatrix cN) {
		//Calculating element length, cos and sin
		IPoint3d point1 = new IPoint3d(cN.getElement(0, 0), cN.getElement(0, 1), cN.getElement(0, 2));
		IPoint3d point2 = new IPoint3d(cN.getElement(1, 0), cN.getElement(1, 1), cN.getElement(1, 2));
		double l = point1.distance(point2);
		double sin = (cN.getElement(1, 2) - cN.getElement(0, 2)) / l;
		double cos = (cN.getElement(1, 0) - cN.getElement(0, 0)) / l;

		//"Default" transformation matrix
		IMatrix t = new IMatrix(6, 6);
		t.setElement(0, 0, 1.0);
		t.setElement(1, 1, cos);
		t.setElement(1, 2, sin);
		t.setElement(2, 1, -sin);
		t.setElement(2, 2, cos);

		return t;
	}

	/** {@inheritDoc} */
	@Override
	public StringPointValues getDOFLabels() {
		StringPointValues spv = new StringPointValues();
		spv.addPointValue("Dy");
		spv.addPointValue("Rx");
		spv.addPointValue("Rz");

		return spv;
	}
	
	/** {@inheritDoc} */
	@Override
	public ArrayList<StringPointValues> getDOFLabels(int n) {
		ArrayList<StringPointValues> al = new ArrayList<StringPointValues>();
		StringPointValues spv = this.getDOFLabels();
		for (int i = 0; i < n; i++) {
			al.add(i, spv);
		}
		return al;
	}
	
	/** {@inheritDoc} */
	@Override
	public int getDOFindex(String s) {
		if (s.trim().equals("Dy")) {
			return 0;
		} else if (s.trim().equals("Rx")) {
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
		if (s.trim().equals("Dy") 
				|| s.trim().equals("Rx")
				|| s.trim().equals("Rz")) {
			b = true;
		}
		return b;
	}
	
	/** {@inheritDoc} */
	@Override
	public int getNumberOfDOF(int n) {
		return 3 * n;
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix getLocalStiffnessMatrix(double[] properties) {
		IMatrix mat = new IMatrix(6, 6);
		mat.setZero();

		double l = properties [0];
		double e = properties[1];
		double g = properties[2];
		double ix = properties[4];
		double iz = properties[6];

		//Setting the value of gj = (G*Ix)
		double gj = g * ix;
		//Setting the value of ei = (E*Iz)
		double ei = e * iz;
		//Setting the value of l3 = l^3 and l2 = l^2
		double l3 = Math.pow(l, 3);
		double l2 = Math.pow(l, 2);

		//Setting the value of the upper triangular part of the matrix
		mat.setElement(0, 0, 12 * ei / l3);
		mat.setElement(0, 2, 6 * ei / l2);
		mat.setElement(0, 3, -12 * ei / l3);
		mat.setElement(0, 5, 6 * ei / l2);
		mat.setElement(1, 1, gj / l);
		mat.setElement(1, 4, -gj / l);
		mat.setElement(2, 2, 4 * ei / l);
		mat.setElement(2, 3, -6 * ei / l2);
		mat.setElement(2, 5, 2 * ei / l);
		mat.setElement(3, 3, 12 * ei / l3);
		mat.setElement(3, 5, -6 * ei / l2);
		mat.setElement(4, 4, gj / l);
		mat.setElement(5, 5, 4 * ei / l);

		//Setting the value of the lower triangular part of the matrix (symmetry)
		for (int i = 0; i < 6; i++) {
			for (int k = 0; k < i; k++) {
				mat.setElement(i, k, mat.getElement(k, i));
			}
		}

		return (mat);
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getLocalMassMatrix(double[] properties) {
		IMatrix mat = new IMatrix(6, 6);
		mat.setZero();

		double l = properties [0];
		double ix = properties[4];
		double a = properties[7];
		double rho = properties[11];

		double rg = ix / a;

		//Setting the value of factor = (rho*A*L/420)
		double factor = rho * a * l / 420;

		//Setting the initial value of the lower triangular matrix
		mat.setElement(0, 0, 156);

		mat.setElement(1, 1, 140 * rg);

		mat.setElement(2, 0, -22 * l);
		mat.setElement(2, 2, 4 * l * l);

		mat.setElement(3, 0, 54);
		mat.setElement(3, 2, -13 * l);
		mat.setElement(3, 3, 156);

		mat.setElement(4, 1, 70 * rg);
		mat.setElement(4, 4, 140 * rg);

		mat.setElement(5, 0, 13 * l);
		mat.setElement(5, 2, -3 * l * l);
		mat.setElement(5, 3, 22 * l);
		mat.setElement(5, 5, 4 * l * l);

		//Multiplying the matrix by the factor
		for (int i = 0; i < 6; i++) {
			for (int j = 0; j <= i; j++) {
				mat.setElement(i, j, factor * mat.getElement(i, j));
			}
		}

		//Setting the value of the upper triangular part of the matrix (symmetry)
		for (int i = 0; i < 6; i++) {
			for (int j = 0; j < i; j++) {
				mat.setElement(j, i, mat.getElement(i, j));
			}
		}

		return (mat);
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getLocalDampingMatrix(double[] properties) {
		IMatrix mat = new IMatrix(6, 6);
		mat.setZero();

		double l = properties [0];
		double ix = properties[4];
		double a = properties[7];
		double damp = properties[12];

		double rg = ix / a;

		//Setting the value of factor = (damp*A*L/420)
		double factor = damp * a * l / 420;

		//Setting the initial value of the lower triangular matrix
		mat.setElement(0, 0, 156);

		mat.setElement(1, 1, 140 * rg);

		mat.setElement(2, 0, -22 * l);
		mat.setElement(2, 2, 4 * l * l);

		mat.setElement(3, 0, 54);
		mat.setElement(3, 2, -13 * l);
		mat.setElement(3, 3, 156);

		mat.setElement(4, 1, 70 * rg);
		mat.setElement(4, 4, 140 * rg);

		mat.setElement(5, 0, 13 * l);
		mat.setElement(5, 2, -3 * l * l);
		mat.setElement(5, 3, 22 * l);
		mat.setElement(5, 5, 4 * l * l);

		//Multiplying the matrix by the factor
		for (int i = 0; i < 6; i++) {
			for (int j = 0; j <= i; j++) {
				mat.setElement(i, j, factor * mat.getElement(i, j));
			}
		}

		//Setting the value of the upper triangular part of the matrix (symmetry)
		for (int i = 0; i < 6; i++) {
			for (int j = 0; j < i; j++) {
				mat.setElement(j, i, mat.getElement(i, j));
			}
		}

		return (mat);
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix nodalRotationMatrix(double angle1, double angle2) {
		IMatrix mat = new IMatrix(6, 6);
		double ia = angle1 * Math.PI / 180;
		double fa = angle2 * Math.PI / 180;
		mat.setElement(1, 1, Math.cos(ia));
		mat.setElement(1, 2, Math.sin(ia));
		mat.setElement(2, 1, -Math.sin(ia));
		mat.setElement(2, 2, Math.cos(ia));
		mat.setElement(4, 4, Math.cos(fa));
		mat.setElement(4, 5, Math.sin(fa));
		mat.setElement(5, 4, -Math.sin(fa));
		mat.setElement(5, 5, Math.cos(fa));
		return (mat);
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getLocalGeoNonLinearStiffnessMatrix(double[] properties, IVector u, IVector f) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IVector getLocalInternalForceVector(double[] properties, IVector prevU, IVector u, IVector prevF, IVector f) {
		// TODO Auto-generated method stub
		return null;
	}

}
