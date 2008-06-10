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

import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/** 
 * A class representing a PolarPlaneStrain.
 * @author Jamile Fuina
 * @since 17/11/2005
 */
public class PolarPlaneStrain extends PolarPlane implements Serializable {

	private static final long serialVersionUID = 1L;
	
	/** {@inheritDoc} */
	@Override
	public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
		int nNos = d.getNumCol();
		IMatrix dG = new IMatrix(2, d.getNumCol());
		IMatrix b = new IMatrix(7, (3 * nNos));
		dG.setZero();
		b.setZero();
		IMatrix j1 = this.invertJacobian(this.getJacobian(d, c));
		dG.mul(j1, d);        
		for (int i = 0; i < nNos; i++) {
			b.setElement(0, (3 * i), dG.getElement(0, i));
			b.setElement(1, ((3 * i) + 1), dG.getElement(0, i));
			b.setElement(1, ((3 * i) + 2), -n.getElement(i));
			b.setElement(2, (3 *  i), dG.getElement(1, i));
			b.setElement(2, ((3 * i) + 2), n.getElement(i));
			b.setElement(3, ((3 * i) + 1), dG.getElement(1, i));
			b.setElement(5, ((3 * i) + 2), dG.getElement(0, i));
			b.setElement(6, ((3 * i) + 2), dG.getElement(1, i));
		}
		return b;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix modifyInternalVariablesOperator(IMatrix e, IMatrix p) {
		double lf = p.getElement(3, 0);
		int nNos = (e.getNumCol()) / 3;
		for (int i = 0; i < nNos; i++) {
			e.setElement(5, ((3 * i) + 2), lf * (e.getElement(5, ((3 * i) + 2))));
			e.setElement(6, ((3 * i) + 2), lf * (e.getElement(6, ((3 * i) + 2))));
		}
		return e;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getDualInternalVariablesOperator(IMatrix e) {
		IMatrix d = new IMatrix(7, 7);
		d.setZero();
		double g = e.getElement(3, 3);
		double ni = e.getElement(0, 1);
		double alpha = e.getElement(3, 1);
		d.setElement(0, 0, (2.0 * g * (1.0 - ni)) / (1.0 - 2.0 * ni));
		d.setElement(0, 3, (2.0 * g * ni) / (1.0 - 2.0 * ni));
		d.setElement(1, 1, g + alpha);
		d.setElement(1, 2, g - alpha);
		d.setElement(2, 1, g - alpha);
		d.setElement(2, 2, g + alpha);
		d.setElement(3, 0, (2.0 * g * ni) / (1.0 - 2.0 * ni));
		d.setElement(3, 3, (2.0 * g * (1.0 - ni)) / (1.0 - 2.0 * ni));
		d.setElement(3, 4, (2.0 * g * ni) / (1.0 - 2.0 * ni));
		d.setElement(4, 0, (2.0 * g * ni) / (1.0 - 2.0 * ni));
		d.setElement(4, 3, (2.0 * g * ni) / (1.0 - 2.0 * ni));
		d.setElement(4, 4, (2.0 * g * (1.0 - ni)) / (1.0 - 2.0 * ni));
		d.setElement(5, 5, 2.0 * g);
		d.setElement(6, 6, 2.0 * g);        
		return d;
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfInternalVariables() {
		return 7;
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfDualInternalVariables() {
		return 7;
	}

	/** {@inheritDoc} */
	public IVector getInternalVariablesVector(IVector a, IMatrix b) {
		return a;
	}
	
	/** {@inheritDoc} */
	public IVector getDualInternalVariablesVector(IVector a, IMatrix b) {
		IVector stressVector = new IVector(7);
		stressVector.setElement(0, a.getElement(0)); 
		stressVector.setElement(1, a.getElement(1));
		stressVector.setElement(2, a.getElement(2)); 
		stressVector.setElement(3, a.getElement(3));
		stressVector.setElement(4, b.getElement(2, 0) * (a.getElement(0) + a.getElement(3)));
		stressVector.setElement(5, a.getElement(5));
		stressVector.setElement(6, a.getElement(6));
		return stressVector;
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
		String[] dLabels = {"\u03b3xx", "\u03b3xy", "\u03b3yx", "\u03b3yy", "\u03b3zz", "\u03baxzLf", "\u03bayzLf"};
		return dLabels;
	}

	/** {@inheritDoc} */
	@Override
	public String[] getDualInternalVariablesLabels() {
		String[] dLabels = {"\u03c3xx", "\u03c3xy", "\u03c3yx", "\u03c3yy", "\u03c3zz", "\u03bcxz/Lf", "\u03bcyz/Lf"};
		return dLabels;
	}

	/** {@inheritDoc} */
	@Override
	public IVector expandVector(IVector a) {
		return a;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getActiveInternalVariablesTensor(IVector a) {
		IMatrix tensor = new IMatrix(7, 7);
		tensor.setElement(0, 0, a.getElement(0));
		tensor.setElement(0, 1, a.getElement(1));
		tensor.setElement(0, 2, a.getElement(2));
		tensor.setElement(0, 3, a.getElement(3));
		tensor.setElement(0, 4, a.getElement(4));
		tensor.setElement(0, 5, a.getElement(5));
		tensor.setElement(0, 6, a.getElement(6));
		tensor.setElement(1, 0, a.getElement(1));
		tensor.setElement(2, 0, a.getElement(2));
		tensor.setElement(3, 0, a.getElement(3));
		tensor.setElement(4, 0, a.getElement(4));
		tensor.setElement(5, 0, a.getElement(5));
		tensor.setElement(6, 0, a.getElement(6));
		return tensor;
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix getActiveDualInternalVariablesTensor(IVector a) {
		IMatrix tensor = new IMatrix(7, 7);
		tensor.setElement(0, 0, a.getElement(0));
		tensor.setElement(0, 1, a.getElement(1));
		tensor.setElement(0, 2, a.getElement(2));
		tensor.setElement(0, 3, a.getElement(3));
		tensor.setElement(0, 4, a.getElement(4));
		tensor.setElement(0, 5, a.getElement(5));
		tensor.setElement(0, 6, a.getElement(6));
		tensor.setElement(1, 0, a.getElement(1));
		tensor.setElement(2, 0, a.getElement(2));
		tensor.setElement(3, 0, a.getElement(3));
		tensor.setElement(4, 0, a.getElement(4));
		tensor.setElement(5, 0, a.getElement(5));
		tensor.setElement(6, 0, a.getElement(6));
		return tensor;
	}

	/** {@inheritDoc} */
	@Override
	public IVector reducedVector(IVector a) {
		return a;
	}

	/** {@inheritDoc} */
	@Override
	public IVector getInternalVariablesVector(IMatrix a, IMatrix b) {
		IVector vector = new IVector(7);
		vector.setElement(0, a.getElement(0, 0));
		vector.setElement(1, a.getElement(0, 1));
		vector.setElement(2, a.getElement(0, 2));
		vector.setElement(3, a.getElement(0, 3));
		vector.setElement(4, a.getElement(0, 4));
		vector.setElement(5, a.getElement(0, 5));
		vector.setElement(6, a.getElement(0, 6));
		return vector;
	}
	
	/** {@inheritDoc} */
	@Override
	public IVector getDualInternalVariablesVector(IMatrix a, IMatrix b) {
		IVector vector = new IVector(7);
		vector.setElement(0, a.getElement(0, 0));
		vector.setElement(1, a.getElement(0, 1));
		vector.setElement(2, a.getElement(0, 2));
		vector.setElement(3, a.getElement(0, 3));
		vector.setElement(4, a.getElement(0, 4));
		vector.setElement(5, a.getElement(0, 5));
		vector.setElement(6, a.getElement(0, 6));
		return vector;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix expandDualInternalVariablesOperator(IMatrix a) {
		IMatrix tensor = new IMatrix(12, 12);
		tensor.setZero();
		tensor.setElement(0, 0, a.getElement(0, 0));
		tensor.setElement(0, 1, a.getElement(0, 1));
		tensor.setElement(1, 0, a.getElement(0, 2));
		tensor.setElement(1, 1, a.getElement(0, 3));
		tensor.setElement(2, 2, a.getElement(0, 4));
		tensor.setElement(6, 8, a.getElement(0, 5));
		tensor.setElement(7, 8, a.getElement(0, 6));
		return tensor;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix reducedDualInternalVariablesOperator(IMatrix a) {
		IMatrix tensor = new IMatrix(7, 7);
		tensor.setZero();
		tensor.setElement(0, 0, a.getElement(0, 0));
		tensor.setElement(0, 1, a.getElement(0, 1));
		tensor.setElement(0, 2, a.getElement(1, 0));
		tensor.setElement(0, 3, a.getElement(1, 1));
		tensor.setElement(0, 4, a.getElement(2, 2));
		tensor.setElement(0, 5, a.getElement(6, 8));
		tensor.setElement(0, 6, a.getElement(7, 8));
		tensor.setElement(1, 0, a.getElement(0, 1));
		tensor.setElement(2, 0, a.getElement(1, 0));
		tensor.setElement(3, 0, a.getElement(1, 1));
		tensor.setElement(4, 0, a.getElement(2, 2));
		tensor.setElement(5, 0, a.getElement(6, 8));
		tensor.setElement(6, 0, a.getElement(7, 8));
		return tensor;
	}

	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return "PolarPlaneStrain";
	}

	/** {@inheritDoc} */
	@Override
	public double getJ2(IVector s) {
		double j2 = 0.0;
		IMatrix p = this.getPMatrix();
		for (int i = 0; i < this.getNumberOfInternalVariables(); i++) {
			for (int j = 0; j < this.getNumberOfInternalVariables(); j++) {
				j2 += s.getElement(i) * p.getElement(i, j) * s.getElement(j);
			}
		}
		j2 *= 0.5;
		return j2;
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
	public IMatrix getPMatrix() {
		IMatrix p = new IMatrix(7, 7);
		p.setElement(0, 0, 2.0 / 3.0);
		p.setElement(3, 3, 2.0 / 3.0);
		p.setElement(4, 4, 2.0 / 3.0);
		p.setElement(0, 3, -1.0 / 3.0);
		p.setElement(0, 4, -1.0 / 3.0);
		p.setElement(3, 0, -1.0 / 3.0);
		p.setElement(3, 4, -1.0 / 3.0);
		p.setElement(4, 0, -1.0 / 3.0);
		p.setElement(4, 3, -1.0 / 3.0);
		p.setElement(1, 1, 1.0 / 2.0);
		p.setElement(1, 2, 1.0 / 2.0);
		p.setElement(2, 1, 1.0 / 2.0);
		p.setElement(2, 2, 1.0 / 2.0);
		p.setElement(5, 5, 1.0);
		p.setElement(6, 6, 1.0);
		return p;
	}

}
