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
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/** 
 * A class representing a PolarPlaneStressMicroplane.
 * @author Jamile Fuina
 * @since 03/09/2008
 */
public class PolarPlaneStressMicroplane extends PolarPlane implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs a Polar Plane Stress Analysis Model.
	 */
	public PolarPlaneStressMicroplane() {
		super();
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
		int nNos = d.getNumCol();
		IMatrix dG = new IMatrix(2, d.getNumCol());
		IMatrix b = new IMatrix(9, (3 * nNos));
		dG.setZero();
		b.setZero();
		IMatrix j1 = this.invertJacobian(this.getJacobian(d, c));
		dG.mul(j1, d);
		for (int i = 0; i < nNos; i++) {
			b.setElement(0, (3 * i), dG.getElement(0, i));
			b.setElement(1, ((3 * i) + 1), dG.getElement(0, i));
			b.setElement(1, ((3 * i) + 2), -n.getElement(i));
			b.setElement(2, (3 * i), dG.getElement(1, i));
			b.setElement(2, ((3 * i) + 2), n.getElement(i));
			b.setElement(3, ((3 * i) + 1), dG.getElement(1, i));
			b.setElement(4, (3 * i), dG.getElement(0, i));
			b.setElement(4, ((3 * i) + 1), dG.getElement(1, i));
			b.setElement(5, ((3 * i) + 2), dG.getElement(0, i));
			b.setElement(6, ((3 * i) + 2), dG.getElement(1, i));
			b.setElement(7, ((3 * i) + 2), dG.getElement(0, i));
			b.setElement(8, ((3 * i) + 2), dG.getElement(1, i));
		}
		return b;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix modifyInternalVariablesOperator(IMatrix e, IMatrix p) {
		double lf = p.getElement(3, 0);
		double ni = p.getElement(0, 1);
		double eta = p.getElement(0, 4);
		double g = p.getElement(3, 3);
		double c2 = (2.0 * eta * eta) / (2.0 * eta - g * lf * lf);
		double c3 = (2.0 * eta) * (g * lf * lf - eta) / (2.0 * eta - g * lf * lf);
		int nNos = (e.getNumCol()) / 3;
		for (int i = 0; i < nNos; i++) {
			e.setElement(4, (3 * i), (ni / (ni - 1.0)) * (e.getElement(4, (3 * i))));
			e.setElement(4, ((3 * i) + 1), (ni / (ni - 1.0)) * (e.getElement(4, ((3 * i) + 1))));
			e.setElement(5, ((3 * i) + 2), lf * (e.getElement(5, ((3 * i) + 2))));
			e.setElement(6, ((3 * i) + 2), lf * (e.getElement(6, ((3 * i) + 2))));
			e.setElement(7, ((3 * i) + 2), (-c3 * lf / c2) * (e.getElement(7, ((3 * i) + 2))));
			e.setElement(8, ((3 * i) + 2), (-c3 * lf / c2) * (e.getElement(8, ((3 * i) + 2))));
		}
		return e;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getDualInternalVariablesOperator(IMatrix e) {
		IMatrix d = new IMatrix(9, 9);
		d.setZero();
		double g = e.getElement(3, 3);
		double elast = e.getElement(0, 0);
		double ni = e.getElement(0, 1);
		double alpha = e.getElement(3, 1);
		double lambda =  (elast * ni) / ((1.0 - 2.0 * ni) * (1.0 + ni));
		double eta = e.getElement(0, 4);
		double lf = e.getElement(3, 0);
		double a = (2.0 * eta * eta) / (lf * lf * (2.0 * eta - g * lf * lf));
		double b = (2.0 * eta) * (g * lf * lf - eta) / (lf * lf * (2.0 * eta - g * lf * lf));
		d.setElement(0, 0, lambda + 2.0 * g);
		d.setElement(0, 3, lambda);
		d.setElement(0, 4, lambda);
		d.setElement(1, 1, g + alpha);
		d.setElement(1, 2, g - alpha);
		d.setElement(2, 1, g - alpha);
		d.setElement(2, 2, g + alpha);
		d.setElement(3, 0, lambda);
		d.setElement(3, 3, lambda + 2.0 * g);       
		d.setElement(3, 4, lambda);
		d.setElement(4, 0, lambda);
		d.setElement(4, 3, lambda);       
		d.setElement(4, 4, lambda + 2.0 * g);
		d.setElement(5, 5, a);
		d.setElement(5, 7, b);
		d.setElement(6, 6, a);
		d.setElement(6, 8, b);
		d.setElement(7, 5, b);
		d.setElement(7, 7, a);
		d.setElement(8, 6, b);
		d.setElement(8, 8, a);
		return d;
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfInternalVariables() {
		return 9;
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfDualInternalVariables() {
		return 9;
	}	

	/** {@inheritDoc} */
	@Override
	public String[] getInternalVariablesLabels() {
		String[] dLabels = {"\u03b3xx", "\u03b3xy", "\u03b3yx", "\u03b3yy", "\u03b3zz", "\u03baxzLf", "\u03bayzLf", "\u03bazxLf", "\u03bazyLf"};
		return dLabels;
	}

	/** {@inheritDoc} */
	@Override
	public String[] getDualInternalVariablesLabels() {
		String[] dLabels = {"\u03c3xx", "\u03c3xy", "\u03c3yx", "\u03c3yy", "\u03c3zz", "\u03bcxz/Lf", "\u03bcyz/Lf", "\u03bczx/Lf", "\u03bczy/Lf"};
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
		vector.setElement(8, a.getElement(4));
		vector.setElement(11, a.getElement(5));
		vector.setElement(14, a.getElement(6));
		vector.setElement(15, a.getElement(7));
		vector.setElement(16, a.getElement(8));
		return vector;
	}

	/** {@inheritDoc} */
	@Override
	public IVector reducedVector(IVector a) {
		IVector vector = new IVector(9);
		vector.setElement(0, a.getElement(0));
		vector.setElement(1, a.getElement(1));
		vector.setElement(2, a.getElement(3));
		vector.setElement(3, a.getElement(4));
		vector.setElement(4, a.getElement(8));
		vector.setElement(5, a.getElement(11));
		vector.setElement(6, a.getElement(14));
		vector.setElement(7, a.getElement(15));
		vector.setElement(8, a.getElement(16));
		return vector;
	}

	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return "PolarPlaneStressMicroplane";
	}
	
	/** {@inheritDoc} */
	public Tensor getStressOrStrainTensor(IVector a, IMatrix p) {
		Tensor aux = new Tensor(2);
		aux.setElement(0, 0, a.getElement(0));
		aux.setElement(0, 1, a.getElement(1) / 2.0);
		aux.setElement(1, 0, a.getElement(3) / 2.0);
		aux.setElement(1, 1, a.getElement(4));
		aux.setElement(2, 2, a.getElement(8));
		return aux;
	}
	
	/** {@inheritDoc} */
	public IVector getStressOrStrainVector(IVector a) {
		IVector vec = new IVector(5);
		vec.setElement(0, a.getElement(0));
		vec.setElement(1, a.getElement(1) / 2.0);
		vec.setElement(2, a.getElement(3) / 2.0);
		vec.setElement(3, a.getElement(4));
		vec.setElement(4, a.getElement(8));
		return vec;
	}
	
	/** {@inheritDoc} */
	public IMatrix reducedStressXStrainOperator(IMatrix a) {
		IMatrix m = new IMatrix(5, 5);
		m.setZero();
		m.setElement(0, 0, a.getElement(0, 0));
		m.setElement(0, 3, a.getElement(0, 4));
		m.setElement(0, 4, a.getElement(0, 8));
		m.setElement(1, 1, a.getElement(1, 1));
		m.setElement(1, 2, a.getElement(1, 3));
		m.setElement(2, 1, a.getElement(3, 1));
		m.setElement(2, 2, a.getElement(3, 3));
		m.setElement(3, 0, a.getElement(4, 0));
		m.setElement(3, 3, a.getElement(4, 4));
		m.setElement(3, 4, a.getElement(4, 8));
		m.setElement(4, 0, a.getElement(8, 0));
		m.setElement(4, 3, a.getElement(8, 4));
		m.setElement(4, 4, a.getElement(8, 8));	
		return m;
	}
	
	/** {@inheritDoc} */
	public int getNumberStressOrStrain() {
		return 5;
	}
	
	/** {@inheritDoc} */
	public int getNumberCoupleStressOrCurvatures() {
		return 4;
	}
	
	/** {@inheritDoc} */
	public IVector getCoupleStressOrCurvaturesVector(IVector a) {
		IVector vec = new IVector(4);
		vec.setElement(0, a.getElement(11));
		vec.setElement(1, a.getElement(14));
		vec.setElement(2, a.getElement(15));
		vec.setElement(3, a.getElement(16));
		return vec;
	}
	
	/** {@inheritDoc} */
	public IMatrix reducedCoupleStressXCurvaturesOperator(IMatrix a) {
		IMatrix m = new IMatrix(4, 4);
		m.setZero();
		m.setElement(0, 0, a.getElement(2, 2));
		m.setElement(0, 2, a.getElement(2, 6));
		m.setElement(1, 1, a.getElement(5, 5));
		m.setElement(1, 3, a.getElement(5, 7));
		m.setElement(2, 0, a.getElement(6, 2));
		m.setElement(2, 2, a.getElement(6, 6));
		m.setElement(3, 1, a.getElement(7, 5));
		m.setElement(3, 3, a.getElement(7, 7));			
		return m;
	}
	
	/** {@inheritDoc} */
	public IVector groupVectorMicropolar(IVector stress, IVector couplestress) {
		IVector group = new IVector(9);
		group.setElement(0, stress.getElement(0));
		group.setElement(1, stress.getElement(1));
		group.setElement(2, stress.getElement(2));
		group.setElement(3, stress.getElement(3));
		group.setElement(4, stress.getElement(4));
		group.setElement(5, couplestress.getElement(0));
		group.setElement(6, couplestress.getElement(1));
		group.setElement(7, couplestress.getElement(2));
		group.setElement(8, couplestress.getElement(3));
		return group;
	}
	
	/** {@inheritDoc} */
	public IMatrix groupIMatrixMicropolar(IMatrix ctStress, IMatrix ctCouplestress) {
		IMatrix group = new IMatrix(9, 9);
		group.setZero();
		ctStress.copySubMatrix(0, 0, 5, 5, 0, 0, group);
		ctCouplestress.copySubMatrix(0, 0, 4, 4, 5, 5, group);
		return group;
	}

}
