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

import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;
import br.ufmg.dees.insane.util.geometricProperties.GeometricProperties;

/** 
 * A class representing analysis model referring to the
 * elements of Kirchhoff Plate.
 * @author Samir Silva
 * @since 30/05/2006
 */
public abstract class KirchhoffPlate implements AnalysisModel {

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
		return 1.0;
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
		r.setIdentity();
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
		double cf = t * t * t / 12;
		e.setScale(cf);
		return e;
	}

	/** {@inheritDoc} */
	@Override
	public IVector modifyDualInternalVariablesVector(IVector s, GeometricProperties gps) {
		double t = gps.getThickness();
		double cf = t * t * t / 12;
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
		return toTensor(a);	
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getDualInternalVariablesTensor(IVector a, IMatrix b) {
		return toTensor(a);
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
	public IMatrix toTensor(IVector a) {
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
	public IVector toVector(IMatrix a) {
		IVector vector = new IVector(3);
		vector.setElement(0, a.getElement(0, 0));
		vector.setElement(1, a.getElement(1, 1));
		vector.setElement(2, a.getElement(0, 1));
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
	public IMatrix expandTensor(IMatrix a) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix reducedTensor(IMatrix a) {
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
	public IMatrix modifyNonLinearDualInternalVariablesMatrix(IMatrix e, GeometricProperties gps) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IVector modifyNonLinearDualInternalVariablesVector(IVector e, GeometricProperties gps) {
		// TODO Auto-generated method stub
		return null;
	}
	
	/** {@inheritDoc} */
	@Override
	public  IVector getEigenValues(IVector e) {
		return null;	
	}

	/** {@inheritDoc} */
	@Override
	public  IMatrix getEigenVectors(IVector e) {
		return null;
	}
	
}
