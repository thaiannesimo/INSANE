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
 * A class representing an PolarPlaneStressPoint analysis model.
 * @author Roque Pitangueira, Marcos Fonseca, Jamile Fuina
 * @since September 2006, last modified October 2007
 */
public class PolarPlaneStressPoint implements ContinuousPointModel, Serializable  {

	private static final long serialVersionUID = 1L;

	/** {@inheritDoc} */
	@Override
	public IMatrix getInternalVariableOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
		IMatrix l = new IMatrix(6, 6);
		l.setIdentity();
		return l;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix modifyInternalVariableOperator(IMatrix e, IMatrix m) {
		return e;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getDualInternalVariableOperator(IMatrix e) {
		IMatrix d = new IMatrix(6, 6);
		d.setZero();
		double g = e.getElement(3, 3);
		double elast = e.getElement(0, 0);
		double ni = e.getElement(0, 1);
		double alpha = e.getElement(3, 1);
		d.setElement(0, 0, (elast / (1.0 - ni * ni)));
		d.setElement(0, 3, (elast * ni / (1.0 - ni * ni)));
		d.setElement(1, 1, g + alpha);
		d.setElement(1, 2, g - alpha);
		d.setElement(2, 1, g - alpha);
		d.setElement(2, 2, g + alpha);
		d.setElement(3, 0, (elast * ni / (1.0 - ni * ni)));
		d.setElement(3, 3, (elast / (1.0 - ni * ni)));
		d.setElement(4, 4, 2.0 * g);
		d.setElement(5, 5, 2.0 * g);
		return (d);
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfInternalVariables() {
		return 6;
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfDualInternalVariables() {
		return 6;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getInternalVariablesTensor(IVector a, IMatrix b) {
		IMatrix tensor = new IMatrix(6, 6);
		tensor.setZero();
		tensor.setElement(0, 0, a.getElement(0));
		tensor.setElement(0, 1, a.getElement(1));
		tensor.setElement(1, 0, a.getElement(2));
		tensor.setElement(1, 1, a.getElement(3));
		tensor.setElement(2, 2, (-b.getElement(2, 0) / (1 - b.getElement(2, 0))) * (a.getElement(0) + a.getElement(3)));
		tensor.setElement(3, 5, a.getElement(4));
		tensor.setElement(4, 5, a.getElement(5));
		return tensor;
	}

	/** {@inheritDoc} */
	@Override
	public String[] getInternalVariablesLabels() {
		//GAMAxx, GAMAxy, GAMAyx, GAMAyy, KAPPAxzLf, KAPPAyzLf
		String[] dLabels = {"\u03b3xx", "\u03b3xy", "\u03b3yx", "\u03b3yy", "\u03baxzLf", "\u03bayzLf"};
		return dLabels;
	}

	/** {@inheritDoc} */
	@Override
	public String[] getDualInternalVariablesLabels() {
		//SIGMAxx, SIGMAxy, SIGMAyx, SIGMAyy, MIxz/Lf, MIyz/Lf
		String[] dLabels = {"\u03c3xx", "\u03c3xy", "\u03c3yx", "\u03c3yy", "MIxz/Lf", "MIyz/Lf"};
		return dLabels;
	}

	/** {@inheritDoc} */
	@Override
	public IVector expandVector(IVector a) {
		IVector vector = new IVector(18);
		vector.setElement(0, a.getElement(0));
		vector.setElement(1, a.getElement(1));
		vector.setElement(3, a.getElement(2));
		vector.setElement(4, a.getElement(3));
		vector.setElement(11, a.getElement(4));
		vector.setElement(14, a.getElement(5));
		return vector;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix toTensor(IVector a) {
		IMatrix tensor = new IMatrix(6, 6);
		tensor.setZero();
		tensor.setElement(0, 0, a.getElement(0));
		tensor.setElement(0, 1, a.getElement(1));
		tensor.setElement(1, 0, a.getElement(2));
		tensor.setElement(1, 1, a.getElement(3));
		tensor.setElement(3, 5, a.getElement(4));
		tensor.setElement(4, 5, a.getElement(5));
		return tensor;
	}

	/** {@inheritDoc} */
	@Override
	public IVector reducedVector(IVector a) {
		IVector vector = new IVector(6);
		vector.setElement(0, a.getElement(0));
		vector.setElement(1, a.getElement(1));
		vector.setElement(2, a.getElement(3));
		vector.setElement(3, a.getElement(4));
		vector.setElement(4, a.getElement(11));
		vector.setElement(5, a.getElement(14));
		return vector;
	}

	/** {@inheritDoc} */
	@Override
	public IVector toVector(IMatrix a) {
		IVector vector = new IVector(6);
		vector.setElement(0, a.getElement(0, 0));
		vector.setElement(1, a.getElement(0, 1));
		vector.setElement(2, a.getElement(1, 0));
		vector.setElement(3, a.getElement(1, 1));
		vector.setElement(4, a.getElement(3, 5));
		vector.setElement(5, a.getElement(4, 5));
		return vector;
	}

	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return "PolarPlaneStressPoint";
	}

}
