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

import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;
import br.ufmg.dees.insane.util.geometricProperties.GeometricProperties;

/**
 * A class representing a line analysis model.
 * @author Marcelo Lucas, Roque Pitangueira, Flavio Fonseca
 * @since September 2004, last modified September 2007
 */
public abstract class Line implements Serializable, AnalysisModel {

	private static final long serialVersionUID = 1L;

	/** 
	 * Constructs a Line analysis model.
	 */
	public Line() {
	}

	/**
	 * Returns the number of degrees of freedom for this analysis model.
	 * @return The number of degrees of freedom for this analysis model.
	 */
	protected abstract int getNdf();

	/** {@inheritDoc}*/
	@Override
	public IMatrix getDualInternalVariableOperator(IMatrix e) {
		IMatrix d = new IMatrix(this.getNdf(), this.getNdf());
		d.setZero();
		for (int i = 0; i < d.getNumRow(); i++) {
			d.setElement(i, i, e.getElement(0, 0));
		}
		return d;
	}

	/** {@inheritDoc}*/
	@Override
	public IMatrix modifyDualInternalVariableOperator(IMatrix e, GeometricProperties gps) {
		for (int i = 0; i < e.getNumRow(); i++) {
			e.setElement(i, i, e.getElement(0, 0) * gps.getArea());
		}
		return e;
	}

	/** {@inheritDoc}*/
	@Override
	public IVector modifyDualInternalVariableVector(IVector s, GeometricProperties gps) {
		for (int i = 0; i < s.getSize(); i++) {
			s.setElement(i, s.getElement(0) * gps.getArea());
		}
		return s;
	}

	/** {@inheritDoc}*/
	@Override
	public IMatrix modifyInternalVariableOperator(IMatrix e, IMatrix p) {
		return e;
	}

	/** {@inheritDoc}*/
	@Override
	public IMatrix getStateVariableOperator(IMatrix d, IVector n, IMatrix c) {
		IMatrix matrixN = new IMatrix(this.getNdf(), this.getNdf() * n.getSize());
		matrixN.setZero();

		for (int i = 0; i < (n.getSize()); i++) {
			for (int j = 0; j < (this.getNdf()); j++) {
				matrixN.setElement(j, ((this.getNdf()) * i) + j, n.getElement(i));
			}
		}
		return matrixN;
	}

	/** {@inheritDoc}*/
	@Override
	public int getNumberOfDualInternalVariables() {
		return 1;
	}

	/** {@inheritDoc}*/
	@Override
	public int getNumberOfInternalVariables() {
		return 1;
	}

	/** {@inheritDoc}*/
	@Override
	public String[] getDualInternalVariablesLabels() {
		//SIGMAxx
		String[] dLabels = {"\u03c3XX"};
		return dLabels;
	}

	/** {@inheritDoc}*/
	@Override
	public String[] getInternalVariablesLabels() {
		//EPSILONxx
		String[] dLabels = {"\u03b5xx"};
		return dLabels;
	}

	/** {@inheritDoc}*/
	@Override
	public IMatrix getRotationMatrix(IMatrix dl, IMatrix cN) {
		IMatrix r = new IMatrix(3, 3);
		r.setIdentity();
		return r;
	}

	/** {@inheritDoc}*/
	@Override
	public IMatrix getTranslationMatrix(IMatrix dl, IMatrix cN) {
		IMatrix r = new IMatrix(3, 3);
		r.setIdentity();
		return r;
	}

	/** {@inheritDoc}*/
	@Override
	public double[] getSpaceAngles(IMatrix dl, IMatrix cN) {
		double[] angles = {0, 0, 0};
		return angles;
	}

	/** {@inheritDoc}*/
	@Override
	public double getJacobianTransformation(IMatrix dl, IMatrix cN) {
		IMatrix jacobian = new IMatrix(dl.getNumRow(), cN.getNumCol()); 
		jacobian.mul(dl, cN);

		double j = 0;

		for (int i = 0; i < jacobian.getNumCol(); i++) {
			j += jacobian.getElement(0, i) * jacobian.getElement(0, i);
		}

		return Math.sqrt(j);
	}

	/** 
	 * Returns the jacobian matrix.
	 * @param dl The matrix of local derivates.
	 * @param cN The matrix of nodal coordinates.
	 * @return dl * cN The jacobian matrix.
	 */
	public IMatrix getJacobian(IMatrix dl, IMatrix cN) {
		IMatrix jacobian = new IMatrix(dl.getNumRow(), cN.getNumCol()); 
		jacobian.mul(dl, cN);

		return jacobian;
	}

	/** 
	 * Returns the inverse of jacobian matrix.
	 * @param a The jacobian matrix.
	 * @return the inverse of jacobian matrix.
	 */
	protected IMatrix invertJacobian(IMatrix a) {
		double inv = 1 / a.getElement(0, 0);
		IMatrix b = new IMatrix(1, 1);
		b.setZero();
		b.setElement(0, 0, inv);

		return (b);
	}

	/** {@inheritDoc}*/
	@Override
	public IMatrix getGeometricOperator(IVector n1) {
		IMatrix geoOp = new IMatrix(3, 3 * n1.getSize());
		geoOp.setZero();
		for (int i = 0; i < (n1.getSize()); i++) {
			for (int j = 0; j < 3; j++) {
				geoOp.setElement(j, (3 * i) + j, n1.getElement(i));
			}
		}

		return geoOp;
	}

	/** {@inheritDoc}*/
	@Override
	public double getIntegrationFactor(IVector n, IMatrix cn, GeometricProperties gps) {
		return 1;
	}

	/** {@inheritDoc}*/
	@Override
	public IMatrix expandTensor(IMatrix a) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc}*/
	@Override
	public IVector expandVector(IVector a) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc}*/
	@Override
	public IMatrix getDualInternalVariablesTensor(IVector a, IMatrix b) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc}*/
	@Override
	public double getI1(IVector s) {
		// TODO Auto-generated method stub
		return 0;
	}

	/** {@inheritDoc}*/
	@Override
	public double getI2(IVector s) {
		// TODO Auto-generated method stub
		return 0;
	}

	/** {@inheritDoc}*/	
	@Override
	public double getI3(IVector s) {
		// TODO Auto-generated method stub
		return 0;
	}

	/** {@inheritDoc}*/
	@Override
	public IMatrix getInternalVariableOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c, IMatrix u) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc}*/
	@Override
	public IMatrix getInternalVariablesTensor(IVector a, IMatrix b) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc}*/
	@Override
	public double getJ2(IVector s) {
		// TODO Auto-generated method stub
		return 0;
	}

	/** {@inheritDoc}*/
	@Override
	public double getJ3(IVector s) {
		// TODO Auto-generated method stub
		return 0;
	}

	/** {@inheritDoc}*/
	@Override
	public IMatrix getPMatrix() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc}*/
	@Override
	public IVector getdI1dSIG(IVector s) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc}*/
	@Override
	public IVector getdI2dSIG(IVector s) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc}*/
	@Override
	public IVector getdI3dSIG(IVector s) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc}*/
	@Override
	public IVector getdJ2dSIG(IVector s) {
		// TODO Auto-generated method stub
		return null;
	}
	
	/** {@inheritDoc}*/
	@Override
	public IVector getdJ3dSIG(IVector s) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc}*/
	@Override
	public IMatrix reducedTensor(IMatrix a) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc}*/
	@Override
	public IVector reducedVector(IVector a) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc}*/
	@Override
	public IMatrix toTensor(IVector a) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc}*/
	@Override
	public IVector toVector(IMatrix a) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc}*/
	@Override
	public IMatrix getNonLinearInternalVariableOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
		// TODO Auto-generated method stub
		return null;
	}
	
	/** {@inheritDoc}*/
	@Override
	public IMatrix modifyNonLinearInternalVariableOperator(IMatrix e, IMatrix p) {
		// TODO Auto-generated method stub
		return null;
	}
	
	/** {@inheritDoc}*/
	@Override
	public IMatrix getNonLinearDualInternalVariablesMatrix(IVector a) {
		// TODO Auto-generated method stub
		return null;
	}
	
	/** {@inheritDoc}*/
	@Override
	public  IVector getEigenValues(IVector e) {
		return null;	
	}

	/** {@inheritDoc}*/
	@Override
	public  IMatrix getEigenVectors(IVector e) {
		return null;
	}
	
}
