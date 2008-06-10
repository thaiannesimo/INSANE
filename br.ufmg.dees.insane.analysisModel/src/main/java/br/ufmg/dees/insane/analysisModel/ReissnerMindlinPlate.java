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

import java.io.Serializable;
import java.util.ArrayList;

import br.ufmg.dees.insane.util.geometricProperties.GeometricProperties;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/** 
 * A class representing analysis model referring to the elements of Reissner-Mindlin Plate.
 * @author Samir Silva
 * @since 18/05/2006
 */
public class ReissnerMindlinPlate extends AnalysisModel implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs a ReissnerMindlinPlate AnalysisModel.
	 */
	public ReissnerMindlinPlate() {
	}

	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return "ReissnerMindlinPlate";
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
		int nNos = d.getNumCol();
		IMatrix dG = new IMatrix(2, d.getNumCol());
		IMatrix b = new IMatrix(5, (3 * nNos));
		dG.setZero();
		b.setZero();
		IMatrix j1 = this.invertJacobian(this.getJacobian(d, c));
		dG.mul(j1, d);
		int j = 0;
		int k = 0;
		for (int i = 0; i < nNos; i++) {
			j++;
			b.setElement(0, j, dG.getElement(0, i));
			b.setElement(1, (j + 1), dG.getElement(1, i));
			b.setElement(2, j, dG.getElement(1, i));
			b.setElement(2, (j + 1), dG.getElement(0, i));
			b.setElement(3, k, -dG.getElement(0, i));
			b.setElement(3, j, n.getElement(i));
			b.setElement(4, k, -dG.getElement(1, i));
			b.setElement(4, (j + 1), n.getElement(i));
			j = j + 2;
			k = k + 3;
		}
		return b;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c, IMatrix u) {
		int nNos = d.getNumCol();
		IMatrix dG = new IMatrix(2, d.getNumCol());
		IMatrix b = new IMatrix(5, (3 * nNos));
		dG.setZero();
		b.setZero();
		IMatrix j1 = this.invertJacobian(this.getJacobian(d, c));
		dG.mul(j1, d);
		int j = 0;
		int k = 0;
		for (int i = 0; i < nNos; i++) {
			j++;
			b.setElement(0, j, dG.getElement(0, i));
			b.setElement(1, (j + 1), dG.getElement(1, i));
			b.setElement(2, j, dG.getElement(1, i));
			b.setElement(2, (j + 1), dG.getElement(0, i));
			b.setElement(3, k, -dG.getElement(0, i));
			b.setElement(3, j, n.getElement(i));
			b.setElement(4, k, -dG.getElement(1, i));
			b.setElement(4, (j + 1), n.getElement(i));
			j = j + 2;
			k = k + 3;
		}
		return b;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getStateVariablesOperator(IMatrix d, IVector n, IMatrix c) {
		int nNos = n.getSize();
		IMatrix matrixN = new IMatrix(3, (3 * nNos));
		matrixN.setZero();
		for (int i = 0; i < nNos; i++) {
			for (int j = 0; j < 3; j++) {
				matrixN.setElement(j, (3 * i) + j, (n.getElement(i)));
			}
		}
		return matrixN;
	}

	/** {@inheritDoc} */
	@Override
	public double getIntegrationFactor(IVector n, IMatrix cN, GeometricProperties gps) {
		return gps.getThickness();
	}

	/** {@inheritDoc} */
	@Override
	public int getDominion() {
		return 2; 
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getGeometricOperator(IVector n1) {
		IMatrix n = new IMatrix(3, 3 * n1.getSize());
		n.setZero();
		for (int i = 0; i < n1.getSize(); i++) {
			n.setElement(0, (i * 3), n1.getElement(i));
			n.setElement(1, ((i * 3) + 1), n1.getElement(i));
			n.setElement(2, ((i * 3) + 2), n1.getElement(i));
		}
		return n;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getDualInternalVariablesOperator(IMatrix e) {
		IMatrix d = new IMatrix(5, 5);
		d.setZero();
		double ex = e.getElement(0, 0);
		double ey = e.getElement(1, 1);
		double vxy = e.getElement(0, 1);
		double vyx = e.getElement(1, 0);
		double gxy = e.getElement(3, 3);
		double gxz = e.getElement(4, 4);
		double gyz = e.getElement(5, 5);
		double k = (1 / (1 - (vxy * vyx)));

		d.setElement(0, 0, (k * ex));
		d.setElement(0, 1, (k * vxy * ex));
		d.setElement(1, 0, (k * vyx * ex));
		d.setElement(1, 1, (k * ey));
		d.setElement(2, 2, (k * (1 - (vyx * vxy)) * gxy));

		d.setElement(3, 3, (5 * gxz / 6));
		d.setElement(4, 4, (5 * gyz / 6));
		return d; 
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix modifyDualInternalVariablesOperator(IMatrix e, GeometricProperties gps) {
		double t = gps.getThickness();
		double cf = t * t / 12;
		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 3; j++) {
				e.setElement(i, j, e.getElement(i, j) * cf);
			}
		}
		return e;
	}

	/** {@inheritDoc} */
	@Override
	public IVector modifyDualInternalVariablesVector(IVector s, GeometricProperties gps) {
		double t = gps.getThickness();
		double cf = t * t / 12;
		for (int i = 0; i < 3; i++) {
			s.setElement(i, s.getElement(i) * cf);
		}
		return s;
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfInternalVariables() {
		return 5; 
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfDualInternalVariables() {
		return 5; 
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getInternalVariablesTensor(IVector a, IMatrix b) {
		return getActiveInternalVariablesTensor(a);	
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getDualInternalVariablesTensor(IVector a, IMatrix b) {
		return getActiveDualInternalVariablesTensor(a);
	}

	/** {@inheritDoc} */
	@Override
	public String[] getInternalVariablesLabels() {
		String[] dLabels = {"\u03c7xx", "\u03c7yy", "2\u03c7xy", "\u03b3xz", "\u03b3yz"};
		return dLabels;
	}

	/** {@inheritDoc} */
	@Override
	public String[] getDualInternalVariablesLabels() {
		String[] dLabels = {"Mxx", "Myy", "Mxy", "Qxz", "Qyz"};
		return dLabels;
	}

	/** {@inheritDoc} */
	@Override
	public IVector expandVector(IVector a) {
		IVector vector = new IVector(6);
		vector.setElement(0, a.getElement(0));
		vector.setElement(1, a.getElement(1));
		vector.setElement(2, a.getElement(2));
		vector.setElement(3, a.getElement(3));
		vector.setElement(4, a.getElement(4));
		return vector;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getActiveInternalVariablesTensor(IVector a) {
		IMatrix tensor = new IMatrix(3, 3);
		tensor.setZero();
		tensor.setElement(0, 0, a.getElement(0));
		tensor.setElement(0, 1, a.getElement(2) / 2.0);
		tensor.setElement(0, 2, a.getElement(3));
		tensor.setElement(1, 0, a.getElement(2) / 2.0);
		tensor.setElement(1, 1, a.getElement(1));
		tensor.setElement(1, 2, a.getElement(4));
		tensor.setElement(2, 0, a.getElement(3));
		tensor.setElement(2, 1, a.getElement(4));
		return tensor;
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix getActiveDualInternalVariablesTensor(IVector a) {
		IMatrix tensor = new IMatrix(3, 3);
		tensor.setZero();
		tensor.setElement(0, 0, a.getElement(0));
		tensor.setElement(0, 1, a.getElement(2));
		tensor.setElement(0, 2, a.getElement(3));
		tensor.setElement(1, 0, a.getElement(2));
		tensor.setElement(1, 1, a.getElement(1));
		tensor.setElement(1, 2, a.getElement(4));
		tensor.setElement(2, 0, a.getElement(3));
		tensor.setElement(2, 1, a.getElement(4));
		return tensor;
	}

	/** {@inheritDoc} */
	@Override
	public IVector reducedVector(IVector a) {
		IVector vector = new IVector(5);
		vector.setElement(0, a.getElement(0));
		vector.setElement(1, a.getElement(1));
		vector.setElement(2, a.getElement(2));
		vector.setElement(3, a.getElement(3));
		vector.setElement(4, a.getElement(4));
		return vector;
	}

	/** {@inheritDoc} */
	@Override
	public IVector getInternalVariablesVector(IMatrix a, IMatrix b) {
		IVector vector = new IVector(6);
		vector.setElement(0, a.getElement(0, 0));
		vector.setElement(1, a.getElement(1, 1));
		vector.setElement(2, a.getElement(0, 1) * 2.0);
		vector.setElement(3, a.getElement(0, 2));
		vector.setElement(4, a.getElement(1, 2));
		return vector;
	}
	
	/** {@inheritDoc} */
	@Override
	public IVector getDualInternalVariablesVector(IMatrix a, IMatrix b) {
		IVector vector = new IVector(6);
		vector.setElement(0, a.getElement(0, 0));
		vector.setElement(1, a.getElement(1, 1));
		vector.setElement(2, a.getElement(0, 1));
		vector.setElement(3, a.getElement(0, 2));
		vector.setElement(4, a.getElement(1, 2));
		return vector;
	}

	/** {@inheritDoc} */
	@Override
	public double getJacobianTransformation(IMatrix dl, IMatrix cN)	{
		IMatrix jacobian = new IMatrix(this.getDominion(), this.getDominion());
		jacobian.setZero();
		jacobian.mul(dl, cN);
		double detJ = jacobian.determinantLU();
		return detJ;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
		IMatrix transf = new IMatrix(dl.getNumCol() * 3, dl.getNumCol() * 3);
		transf.setIdentity();
		return transf;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getRotationMatrix(IMatrix dl, IMatrix cN) {
		IMatrix r = new IMatrix(3, 3);
		r.setIdentity();
		return r;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getTranslationMatrix(IMatrix dl, IMatrix cN) {
		IMatrix r = new IMatrix(3, 3);
		r.setZero();
		return r;
	}

	/** {@inheritDoc} */
	@Override
	public double[] getSpaceAngles(IMatrix dl, IMatrix cN) {
		double[] angles = {0, 0, 0};
		return angles;
	}

	/** 
	 * Returns the jacobian matrix.
	 * @param dl The matrix of local derivates.
	 * @param cN The matrix of nodal coordinates.
	 * @return dl * cN The jacobian matrix.
	 */
	private IMatrix getJacobian(IMatrix dl, IMatrix cN)	{
		IMatrix jacobian = new IMatrix(this.getDominion(), this.getDominion());
		jacobian.setZero();
		jacobian.mul(dl, cN);
		return jacobian;
	}

	/** 
	 * Returns the inverse of jacobian matrix.
	 * @param a The jacobian matrix.
	 * @return the inverse of jacobian matrix.
	 */
	public IMatrix invertJacobian(IMatrix a) {
		IMatrix b = new IMatrix(2, 2);
		b.setZero();
		b.setElement(0, 0, a.getElement(1, 1));
		b.setElement(0, 1, ((-1) * (a.getElement(1, 0))));
		b.setElement(1, 0, ((-1) * (a.getElement(0, 1))));
		b.setElement(1, 1, a.getElement(0, 0));
		b.transpose();
		b.setScale(1 / a.determinantLU());
		return (b);
	}

	/** {@inheritDoc} */
	@Override
	public double getJ2(IVector s) {
		// TODO Auto-generated method stub
		return 0;
	}

	/** {@inheritDoc} */
	@Override
	public IVector getdJ2dSIG(IVector s) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public double getJ3(IVector s) {
		// TODO Auto-generated method stub
		return 0;
	}

	/** {@inheritDoc} */
	@Override
	public IVector getdJ3dSIG(IVector s) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public double getI1(IVector s) {
		// TODO Auto-generated method stub
		return 0;
	}

	/** {@inheritDoc} */
	@Override
	public IVector getdI1dSIG(IVector s) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public double getI2(IVector s) {
		// TODO Auto-generated method stub
		return 0;
	}

	/** {@inheritDoc} */
	@Override
	public IVector getdI2dSIG(IVector s) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public double getI3(IVector s) {
		// TODO Auto-generated method stub
		return 0;
	}

	/** {@inheritDoc} */
	@Override
	public IVector getdI3dSIG(IVector s) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix modifyInternalVariablesOperator(IMatrix e, IMatrix p) {
		return e;
	}

	/** {@inheritDoc} */
	@Override
	public StringPointValues getDOFLabels() {
		StringPointValues spv = new StringPointValues();
		spv.addPointValue("Dz");
		spv.addPointValue("Rx");
		spv.addPointValue("Ry");
		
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
		if (s.trim().equals("Dz")) {
			return 0;
		} else if (s.trim().equals("Rx")) {
			return 1;
		} else if (s.trim().equals("Ry")) {
			return 2;
		} else {
			return -1;
		}
	}
	
	/** {@inheritDoc} */
	@Override
	public boolean containsDOFlabel(String s) {
		boolean b = false;
		if (s.trim().equals("Dz") 
				|| s.trim().equals("Rx")
				|| s.trim().equals("Ry")) {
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
	public IMatrix getPMatrix() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix expandDualInternalVariablesOperator(IMatrix a) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix reducedDualInternalVariablesOperator(IMatrix a) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getNonLinearInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
		// TODO Auto-generated method stub
		return null;
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix modifyNonLinearInternalVariablesOperator(IMatrix e, IMatrix p) {
		// TODO Auto-generated method stub
		return null;
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix getNonLinearDualInternalVariablesMatrix(IVector a) {
		// TODO Auto-generated method stub
		return null;
	}
	
	/** {@inheritDoc} */
	@Override
	public IVector getAlmansiInternalVariables(IMatrix d, IMatrix d2, IVector n, IMatrix c, IMatrix u) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IVector getGreenInternalVariables(IMatrix d, IMatrix d2, IVector n, IMatrix c, IMatrix u) {
		// TODO Auto-generated method stub
		return null;
	}
	
	/** {@inheritDoc} */
	@Override
	public IVector getPrincipalDualInternalVariables(IVector s) {
		// TODO Auto-generated method stub
		return null;
	}
	
	
	
}
