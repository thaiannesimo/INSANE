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

import br.ufmg.dees.insane.util.geometricProperties.GeometricProperties;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/** 
 * A class representing analysis model referring to the
 * elements of Kirchhoff Plate.
 * @author Samir Silva
 * @since 30/05/2006
 */
public abstract class KirchhoffPlate extends AnalysisModel {

	/**
	 * Constructs a KirchhoffPlate AnalysisModel.
	 */
	public KirchhoffPlate() {
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
		IMatrix b = new IMatrix(3, n.getSize());
		b.setZero();
		for (int i = 0; i < n.getSize(); i++) {
			b.setElement(0, i, d2.getElement(0, i));
			b.setElement(1, i, d2.getElement(1, i));
			b.setElement(2, i, 2.0 * d2.getElement(2, i));
		}
		return b;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c, IMatrix u) {
		IMatrix b = new IMatrix(3, n.getSize());
		b.setZero();
		for (int i = 0; i < n.getSize(); i++) {
			b.setElement(0, i, d2.getElement(0, i));
			b.setElement(1, i, d2.getElement(1, i));
			b.setElement(2, i, 2 * d2.getElement(2, i));
		}
		return b;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getStateVariablesOperator(IMatrix d, IVector n, IMatrix c) {
		IMatrix matrixN = new IMatrix(1, n.getSize());
		matrixN.setZero();
		for (int i = 0; i < n.getSize(); i++) {
			matrixN.setElement(0, i, n.getElement(i));
		}
		return matrixN;
	}

	/** {@inheritDoc} */
	@Override
	public double getIntegrationFactor(IVector n, IMatrix cN, GeometricProperties gps) {
		return (gps.getThickness());
	}

	/** {@inheritDoc} */
	@Override
	public int getDominion() {
		return 2; 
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

	/** {@inheritDoc} */
	@Override
	public IMatrix getDualInternalVariablesOperator(IMatrix e) {
		IMatrix d = new IMatrix(3, 3);
		d.setZero();
		double ex = e.getElement(0, 0);
		double ey = e.getElement(1, 1);
		double vxy = e.getElement(0, 1);
		double vyx = e.getElement(1, 0);
		double gxy = e.getElement(3, 3);
		double k = (1 / (1 - (vxy * vyx)));

		d.setElement(0, 0, (k * ex));
		d.setElement(0, 1, (k * vxy * ex));
		d.setElement(1, 0, (k * vyx * ex));
		d.setElement(1, 1, (k * ey));
		d.setElement(2, 2, (k * (1 - (vyx * vxy)) * gxy));
		return d; 
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix modifyDualInternalVariablesOperator(IMatrix e, GeometricProperties gps)	{
		double t = gps.getThickness();
		double cf = t * t / 12;
		e.setScale(cf);
		return e;
	}

	/** {@inheritDoc} */
	@Override
	public IVector modifyDualInternalVariablesVector(IVector s, GeometricProperties gps) {
		double t = gps.getThickness();
		double cf = t * t / 12;
		s.scale(cf);
		return s;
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
		String[] dLabels = {"\u03c7xx", "\u03c7yy", "2\u03c7xy"};
		return dLabels;
	}

	/** {@inheritDoc} */
	@Override
	public String[] getDualInternalVariablesLabels() {
		String[] dLabels = {"Mxx", "Myy", "Mxy"};
		return dLabels;
	}

	/** {@inheritDoc} */
	@Override
	public IVector expandVector(IVector a) {
		IVector vector = new IVector(6);
		vector.setElement(0, a.getElement(0));
		vector.setElement(1, a.getElement(1));
		vector.setElement(2, a.getElement(2));
		return vector;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getActiveInternalVariablesTensor(IVector a) {
		IMatrix tensor = new IMatrix(3, 3);
		tensor.setZero();
		tensor.setElement(0, 0, a.getElement(0));
		tensor.setElement(0, 1, a.getElement(2) / 2.0);
		tensor.setElement(1, 0, a.getElement(2) / 2.0);
		tensor.setElement(1, 1, a.getElement(1));
		return tensor;
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix getActiveDualInternalVariablesTensor(IVector a) {
		IMatrix tensor = new IMatrix(3, 3);
		tensor.setZero();
		tensor.setElement(0, 0, a.getElement(0));
		tensor.setElement(0, 1, a.getElement(2));
		tensor.setElement(1, 0, a.getElement(2));
		tensor.setElement(1, 1, a.getElement(1));
		return tensor;
	}

	/** {@inheritDoc} */
	@Override
	public IVector reducedVector(IVector a) {
		IVector vector = new IVector(3);
		vector.setElement(0, a.getElement(0));
		vector.setElement(1, a.getElement(1));
		vector.setElement(2, a.getElement(2));
		return vector;
	}

	/** {@inheritDoc} */
	@Override
	public IVector getInternalVariablesVector(IMatrix a, IMatrix b) {
		IVector vector = new IVector(6);
		vector.setElement(0, a.getElement(0, 0));
		vector.setElement(1, a.getElement(1, 1));
		vector.setElement(3, a.getElement(0, 1) * 2.0);
		return vector;
	}
	
	/** {@inheritDoc} */
	@Override
	public IVector getDualInternalVariablesVector(IMatrix a, IMatrix b) {
		IVector vector = new IVector(6);
		vector.setElement(0, a.getElement(0, 0));
		vector.setElement(1, a.getElement(1, 1));
		vector.setElement(3, a.getElement(0, 1));
		return vector;
	}

	/** {@inheritDoc} */
	@Override
	public double getJacobianTransformation(IMatrix dl, IMatrix cN) {
		IMatrix jacobian = new IMatrix(this.getDominion(), this.getDominion());
		jacobian.setZero();
		jacobian.mul(dl, cN);
		double detJ = jacobian.determinantLU();
		return detJ;
	}

	/**
	 * Returns the mass matrix.
	 * @param cN the cartesian nodal coords matrix.
	 * @param properties an array containing the properties.
	 * @return the mass matrix
	 */
	public abstract IMatrix getMassMatrix(IMatrix cN, double[] properties);
	
	/**
	 * Returns the damping matrix.
	 * @param cN the cartesian nodal coords matrix.
	 * @param properties an array containing the properties.
	 * @return the damping matrix
	 */
	public abstract IMatrix getDampingMatrix(IMatrix cN, double[] properties);
	
	/**
	 * Returns the stiffness matrix.
	 * @param cN the cartesian nodal coords matrix.
	 * @param properties an array containing the properties.
	 * @return the stiffness matrix
	 */
	public abstract IMatrix getStiffnessMatrix(IMatrix cN, double[] properties);
	
	/** 
	 * Returns the centroid of the element.
	 * @param cN The matrix containing nodal coordinates in cartesian system.
	 * @return the centroid of the element.
	 */
	public IVector getCentroid(IMatrix cN) {
		IVector c = new IVector(2);
		double n = cN.getNumRow();

		double x = (cN.getElement(0, 0) + cN.getElement(1, 0)) / 2;
		double y = (cN.getElement(0, 1) + cN.getElement(1, 1)) / 2;

		double xAF = 0.0;
		double yAF = 0.0;
		double af = 0.0;

		for (int i = 0; i < (n - 1); i++) {
			double a = 0.0;
			double xo = 0.0;
			double yo = 0.0;
			double x1 = 0.0;
			double y1 = 0.0;
			double x2 = 0.0;
			double y2 = 0.0;

			x1 = cN.getElement((i + 1), 0);
			y1 = cN.getElement((i + 1), 1);
			if (i == (n - 2)) {
				x2 = cN.getElement(0, 0);
				y2 = cN.getElement(0, 1);
			} else {
				x2 = cN.getElement((i + 2), 0);
				y2 = cN.getElement((i + 2), 1);
			}

			a = 0.5 * (x * y1 + y * x2 + y2 * x1 - y1 * x2 - y * x1 - x * y2);
			xo = (x + x1 + x2) / 3;
			yo = (y + y1 + y2) / 3;

			xAF = xAF + (xo * a);
			yAF = yAF + (yo * a);
			af = af + a;
		}

		c.setElement(0, (xAF / af));
		c.setElement(1, (yAF / af));

		return c;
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
