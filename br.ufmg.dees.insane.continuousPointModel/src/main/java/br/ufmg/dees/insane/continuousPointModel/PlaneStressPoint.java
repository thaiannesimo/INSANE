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

import java.io.Serializable;

import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/** 
 * A class representing PlaneStressPoint.
 * @author Jamile Fuina, Flavio Fonseca
 * @since October 2006, last modified October 2007
 */
public class PlaneStressPoint implements ContinuousPointModel, Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs a Plane Stress Analysis Model.
	 */
	public PlaneStressPoint() {
	}

	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return "PlaneStressPoint";
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getDualInternalVariableOperator(IMatrix e) {
		IMatrix d = new IMatrix(3, 3);
		d.setZero();

		double ex = e.getElement(0, 0);
		double vxy = e.getElement(0, 1);

		double vyx = e.getElement(1, 0);
		double ey = e.getElement(1, 1);

		double gxy = e.getElement(3, 3);

		double k = (1 / (1 - vxy * vyx));

		d.setElement(0, 0, k * ex);
		d.setElement(0, 1, k * vxy * ex);
		d.setElement(0, 2, 0);
		d.setElement(1, 0, k * vyx * ey);
		d.setElement(1, 1, k * ey);
		d.setElement(1, 2, 0);
		d.setElement(2, 0, 0);
		d.setElement(2, 1, 0);
		d.setElement(2, 2, k * (1 - vxy * vyx) * gxy);
		return (d);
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
		//EPSILONxx, EPSILONyy, GAMAxy
		String[] dLabels = {"\u03b5xx", "\u03b5yy", "\u03b3xy"};
		return dLabels;
	}

	/** {@inheritDoc} */
	@Override
	public String[] getDualInternalVariablesLabels() {
		//SIGMAxx, SIGMAyy, TAUxy
		String[] dLabels = {"\u03c3xx", "\u03c3yy", "\u03c4xy"};
		return dLabels;
	}

	/** {@inheritDoc} */
	@Override
	public IVector expandVector(IVector a) {
		IVector vector = new IVector(6);
		vector.setElement(0, a.getElement(0));
		vector.setElement(1, a.getElement(1));
		vector.setElement(3, a.getElement(2));
		return vector;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix toTensor(IVector a) {
		IMatrix tensor = new IMatrix(3, 3);
		tensor.setElement(0, 0, a.getElement(0));
		tensor.setElement(0, 1, a.getElement(2));
		tensor.setElement(1, 1, a.getElement(1));
		tensor.setElement(1, 0, a.getElement(2));
		return tensor;
	}

	/** {@inheritDoc} */
	@Override
	public IVector reducedVector(IVector a) {
		IVector vector = new IVector(3);
		vector.setElement(0, a.getElement(0));
		vector.setElement(1, a.getElement(1));
		vector.setElement(2, a.getElement(3));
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
	public IMatrix getInternalVariableOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
		IMatrix l = new IMatrix(3, 3);
		l.setIdentity();
		return l;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix modifyInternalVariableOperator(IMatrix e, IMatrix p) {
		return e;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getInternalVariablesTensor(IVector a, IMatrix b) {
		IMatrix tensor = new IMatrix(3, 3);
		tensor.setElement(0, 0, a.getElement(0));
		tensor.setElement(0, 1, a.getElement(2));
		tensor.setElement(1, 1, a.getElement(1));
		tensor.setElement(1, 0, a.getElement(2));
		tensor.setElement(2, 2, (-b.getElement(2, 0) / (1.0 - b.getElement(2, 0))) * (a.getElement(0) + a.getElement(1)));
		return tensor;
	}

}
