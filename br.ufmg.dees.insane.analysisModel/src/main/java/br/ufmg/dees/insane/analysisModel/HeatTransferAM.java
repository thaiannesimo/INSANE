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
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

public abstract class HeatTransferAM extends AnalysisModel {

	private static final long serialVersionUID = 1L;

	public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
		int nNos = d.getNumCol();
		IMatrix b = new IMatrix(d.getNumRow(), nNos);
		b.setZero();
		IMatrix j1 = this.invertJacobian(this.getJacobian(d, c));
		b.mul(j1, d);
		return b;
	}

	public IMatrix getJacobian(IMatrix dl, IMatrix cN) {
		IMatrix jacobian = new IMatrix(dl.getNumRow(), dl.getNumRow());
		jacobian.setZero();
		jacobian.mul(dl, cN);
		return jacobian;
	}

	public IMatrix invertJacobian(IMatrix a) {
		IMatrix b = new IMatrix(2, 2);
		double det = a.getElement(0, 0) * a.getElement(1, 1) - a.getElement(0, 1) * a.getElement(1, 0);
		b.setZero();
		b.setElement(0, 0, a.getElement(1, 1));
		b.setElement(0, 1, -1.0 * a.getElement(1, 0));
		b.setElement(1, 0, -1.0 * a.getElement(0, 1));
		b.setElement(1, 1, a.getElement(0, 0));
		b.transpose();
		b.setScale(1.0 / det);
		return b;
	}

	public int getNumberOfDOF(int n) {
		return n;
	}

	public int getDOFindex(String s) {
		if (s.trim().equals("T")) {
			return 0;

		} else {
			return -1;
		}
	}

	public StringPointValues getDOFLabels() {
		StringPointValues spv = new StringPointValues();
		spv.addPointValue("T");
		return spv;
	}

	public ArrayList<StringPointValues> getDOFLabels(int n) {
		ArrayList<StringPointValues> al = new ArrayList<StringPointValues>();
		StringPointValues spv = this.getDOFLabels();
		for (int i = 0; i < n; i++) {
			al.add(i, spv);
		}
		return al;
	}

	public boolean containsDOFlabel(String s) {
		boolean b = false;
		if (s.trim().equals("T")) {
			b = true;
		}
		return b;
	}

	public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
		IMatrix transf = new IMatrix(cN.getNumRow(), cN.getNumRow());
		transf.setIdentity();
		return transf;
	}

	public IMatrix modifyDualInternalVariablesOperator(IMatrix e, GeometricProperties gps) {
		return e;
	}

	public String[] getInternalVariablesLabels() {

		String[] dLabels = { "dT/dx", "dT/dy" };
		return dLabels;
	}

	public String[] getDualInternalVariablesLabels() {
		String[] dLabels = { "qx", "qy" };
		return dLabels;
	}

	public IVector modifyDualInternalVariablesVector(IVector s, GeometricProperties gps) {
		return s;
	}

	public IMatrix getDualInternalVariablesOperator(IMatrix e) {
		int n = this.getDominion();
		IMatrix d = new IMatrix(n, n);
		d.setZero();

		double ex = e.getElement(0, 0);
		double ey = e.getElement(1, 1);

		d.setElement(0, 0, ex);
		d.setElement(1, 1, ey);

		return d;
	}

	public IMatrix getStateVariablesOperator(IMatrix d, IVector n, IMatrix c) {
		IMatrix matrixN = new IMatrix(1, (n.getSize()));
		matrixN.setZero();
		for (int i = 0; i < (n.getSize()); i++) {
			matrixN.setElement(0, i, n.getElement(i));
		}

		return matrixN;
	}

	public IMatrix modifyInternalVariablesOperator(IMatrix e, IMatrix p) {
		return e;
	}

	@Override
	public int getNumberOfDualInternalVariables() {
		return 2;
	}

	public double getJacobianTransformation(IMatrix dl, IMatrix cN) {
		IMatrix jacobian = new IMatrix(dl.getNumRow(), dl.getNumRow());
		jacobian.setZero();
		jacobian.mul(dl, cN);
		double detJ = jacobian.determinantLU();
		return detJ;
	}

	public double getIntegrationFactor(IVector n, IMatrix cN, GeometricProperties gps) {
		return 1.0;
	}

}
