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
 * A class representing PlaneStressMicroplane.
 * @author Jamile Fuina
 * @since 04/09/2008
 */
public class PlaneStressMicroplane extends Plane implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs a Plane Stress Analysis Model.
	 */
	public PlaneStressMicroplane() {
		super();
	}

	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return "PlaneStressMicroplane";
	}

	/** {@inheritDoc} */
	@Override
	public Tensor getDualInternalVariablesOperatorTensor(IMatrix e) {
		Tensor s = new Tensor(4);

		double ex = e.getElement(0, 0);
		double vxy = e.getElement(0, 1);

		double vyx = e.getElement(1, 0);
		double ey = e.getElement(1, 1);

		double gxy = e.getElement(3, 3);

		double k = 1.0 / (1.0 - vxy * vyx);

		s.setElement(0, 0, k * ex);
		s.setElement(1, 1, k * vxy * ex);
		s.setElement(3, 3, k * vyx * ey);
		s.setElement(4, 4, k * ey);
		s.setElement(0, 4, gxy);
		s.setElement(1, 3, gxy);
		s.setElement(4, 0, gxy);
		s.setElement(3, 1, gxy);
		return s;
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix getDualInternalVariablesOperator(IMatrix e) {
		IMatrix d = new IMatrix(4, 4);

		double ex  = e.getElement(0, 0);
		double vxy = e.getElement(0, 1);
		double vxz = e.getElement(0, 2);

		double vyx = e.getElement(1, 0);
		double ey  = e.getElement(1, 1);
		double vyz = e.getElement(1, 2);

		double vzx = e.getElement(2, 0);
		double vzy = e.getElement(2, 1);
		double ez  = e.getElement(2, 2);

		double gxy = e.getElement(3, 3);

		double ax = 1.0 - vyz * vzy;
		double ay = vxy + vxz * vzy;
		double az = vxz + vyz * vxy;

		double bx = vyx + vyz * vzx; 
		double by = 1.0 - vxz * vzx;
		double bz = vyz + vxz * vyx;

		double cx = vzx + vyx * vzy;
		double cy = vzy + vxy * vzx;
		double cz = 1.0 - vxy * vyx;

		double k = 1.0 / (ax * by - ay * bx);

		d.setElement(0, 0, ax * ex);
		d.setElement(0, 1, ay * ex);
		d.setElement(0, 2, 0.0);
		d.setElement(0, 3, az * ex);

		d.setElement(1, 0, bx * ey);
		d.setElement(1, 1, by * ey);
		d.setElement(1, 2, 0.0);
		d.setElement(1, 3, bz * ey);

		d.setElement(2, 0, 0.0);
		d.setElement(2, 1, 0.0);
		d.setElement(2, 2, gxy / k);
		d.setElement(2, 3, 0.0);

		d.setElement(3, 0, cx * ez);
		d.setElement(3, 1, cy * ez);
		d.setElement(3, 2, 0.0);
		d.setElement(3, 3, cz * ez);

		d.setScale(k);

		return (d);

	}		
	
	/** {@inheritDoc} */
	@Override
	public IMatrix getInternalVariablesTensor(IVector a, IMatrix b) {
		IMatrix tensor = new IMatrix(3, 3);
		tensor.setElement(0, 0, a.getElement(0));
		tensor.setElement(0, 1, a.getElement(2) / 2.0);
		tensor.setElement(1, 1, a.getElement(1));
		tensor.setElement(1, 0, a.getElement(2) / 2.0);
		tensor.setElement(2, 2, a.getElement(3));
		return tensor;
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix getDualInternalVariablesTensor(IVector a, IMatrix b) {
		IMatrix tensor = new IMatrix(3, 3);
		tensor.setElement(0, 0, a.getElement(0));
		tensor.setElement(0, 1, a.getElement(2));
		tensor.setElement(1, 1, a.getElement(1));
		tensor.setElement(1, 0, a.getElement(2));
		tensor.setElement(2, 2, a.getElement(3));
		return tensor;
	}

	/** {@inheritDoc} */
	@Override
	public IVector expandVector(IVector a) {
		IVector vector = new IVector(6);
		vector.setElement(0, a.getElement(0));
		vector.setElement(1, a.getElement(1));
		vector.setElement(3, a.getElement(2));
		vector.setElement(2, a.getElement(3));
		return vector;
	}	

	/** {@inheritDoc} */
	@Override
	public IVector reducedVector(IVector a) {
		IVector vector = new IVector(4);
		vector.setElement(0, a.getElement(0));
		vector.setElement(1, a.getElement(1));
		vector.setElement(2, a.getElement(3));
		vector.setElement(3, a.getElement(2));
		return vector;
	}

	/** {@inheritDoc} */
	@Override
	public IVector getInternalVariablesVector(IMatrix a, IMatrix b) {
		IVector vector = new IVector(6);
		vector.setElement(0, a.getElement(0, 0));
		vector.setElement(1, a.getElement(1, 1));
		vector.setElement(2, a.getElement(2, 2));
		vector.setElement(3, a.getElement(0, 1) * 2.0);
		return vector;
	}
	
	/** {@inheritDoc} */
	@Override
	public IVector getDualInternalVariablesVector(IMatrix a, IMatrix b) {
		IVector vector = new IVector(6);
		vector.setElement(0, a.getElement(0, 0));
		vector.setElement(1, a.getElement(1, 1));
		vector.setElement(2, a.getElement(2, 2));
		vector.setElement(3, a.getElement(0, 1));
		return vector;
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix expandMatrix(IMatrix a) {
		IMatrix tensor = new IMatrix(6, 6);
		tensor.setElement(0, 0, a.getElement(0, 0));
		tensor.setElement(0, 1, a.getElement(0, 1));
		tensor.setElement(0, 3, a.getElement(0, 2));
		tensor.setElement(0, 2, a.getElement(0, 3));
		tensor.setElement(1, 0, a.getElement(1, 0));
		tensor.setElement(1, 1, a.getElement(1, 1));
		tensor.setElement(1, 3, a.getElement(1, 2));
		tensor.setElement(1, 2, a.getElement(1, 3));
		tensor.setElement(3, 0, a.getElement(2, 0));
		tensor.setElement(3, 1, a.getElement(2, 1));
		tensor.setElement(3, 3, a.getElement(2, 2));
		tensor.setElement(3, 2, a.getElement(2, 3));
		tensor.setElement(2, 0, a.getElement(3, 0));
		tensor.setElement(2, 1, a.getElement(3, 1));
		tensor.setElement(2, 3, a.getElement(3, 2));
		tensor.setElement(2, 2, a.getElement(3, 3));
		return tensor;
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix reducedMatrix(IMatrix a) {
		IMatrix tensor = new IMatrix(4, 4);
		tensor.setElement(0, 0, a.getElement(0, 0));
		tensor.setElement(0, 1, a.getElement(0, 1));
		tensor.setElement(1, 0, a.getElement(1, 0));
		tensor.setElement(1, 1, a.getElement(1, 1));		
		tensor.setElement(0, 3, a.getElement(0, 2));
		tensor.setElement(3, 0, a.getElement(2, 0));
		tensor.setElement(3, 3, a.getElement(2, 2));
		tensor.setElement(1, 3, a.getElement(1, 2));
		tensor.setElement(3, 1, a.getElement(2, 1));
		
		tensor.setElement(0, 2, a.getElement(0, 3));
		tensor.setElement(1, 2, a.getElement(1, 3));
		tensor.setElement(3, 2, a.getElement(2, 3));
		tensor.setElement(2, 0, a.getElement(3, 0));
		tensor.setElement(2, 1, a.getElement(3, 1));
		tensor.setElement(2, 3, a.getElement(3, 2));
		
		tensor.setElement(2, 2, a.getElement(3, 3));
		return tensor;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix reduceToMatrix(Tensor tensor) { // VER!!!!!! Metodo criado a partir de "IMatrix reduceMatrix (IMatrix a)"
		IMatrix s = new IMatrix(4, 4);
		s.setElement(0, 0, tensor.getElement(0, 0));
		s.setElement(0, 1, tensor.getElement(0, 1));
		s.setElement(1, 0, tensor.getElement(1, 0));
		s.setElement(1, 1, tensor.getElement(1, 1));		
		s.setElement(0, 3, tensor.getElement(0, 2));
		s.setElement(3, 0, tensor.getElement(2, 0));
		s.setElement(3, 3, tensor.getElement(2, 2));
		s.setElement(1, 3, tensor.getElement(1, 2));
		s.setElement(3, 1, tensor.getElement(2, 1));
		
		s.setElement(0, 2, tensor.getElement(0, 3));
		s.setElement(1, 2, tensor.getElement(1, 3));
		s.setElement(3, 2, tensor.getElement(2, 3));
		s.setElement(2, 0, tensor.getElement(3, 0));
		s.setElement(2, 1, tensor.getElement(3, 1));
		s.setElement(2, 3, tensor.getElement(3, 2));
		
		s.setElement(2, 2, tensor.getElement(3, 3));
		return s;
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix expandDualInternalVariablesOperator(IMatrix a) {
		IMatrix tensor = new IMatrix(6, 6);
		tensor.setElement(0, 0, a.getElement(0, 0));
		tensor.setElement(0, 1, a.getElement(0, 1));
		tensor.setElement(1, 0, a.getElement(1, 0));
		tensor.setElement(1, 1, a.getElement(1, 1));
		tensor.setElement(0, 2, a.getElement(0, 3));
		tensor.setElement(1, 2, a.getElement(1, 3));
		tensor.setElement(3, 3, a.getElement(2, 2));
		tensor.setElement(2, 0, a.getElement(3, 0));
		tensor.setElement(2, 1, a.getElement(3, 1));
		tensor.setElement(2, 2, a.getElement(3, 3));
		return tensor;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix reducedDualInternalVariablesOperator(IMatrix a) {
		IMatrix tensor = new IMatrix(4, 4);
		tensor.setElement(0, 0, a.getElement(0, 0));
		tensor.setElement(0, 1, a.getElement(0, 1));
		tensor.setElement(1, 0, a.getElement(1, 0));
		tensor.setElement(1, 1, a.getElement(1, 1));		
		tensor.setElement(0, 3, a.getElement(0, 2));
		tensor.setElement(3, 0, a.getElement(2, 0));
		tensor.setElement(3, 3, a.getElement(2, 2));
		tensor.setElement(1, 3, a.getElement(1, 2));
		tensor.setElement(3, 1, a.getElement(2, 1));
		tensor.setElement(2, 2, a.getElement(3, 3));
		return tensor;
	}
		
	/** {@inheritDoc} */
	@Override
	public int getNumberOfInternalVariables() {
		return 4;
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfDualInternalVariables() {
		return 4;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
		int nNos = d.getNumCol();
		IMatrix dG = new IMatrix(2, d.getNumCol());
		IMatrix b = new IMatrix(4, (2 * nNos));
		IMatrix j1 = this.invertJacobian(this.getJacobian(d, c));
		dG.mul(j1, d);
		for (int i = 0; i < nNos; i++) {
			b.setElement(0, (2 * i), dG.getElement(0, i));
			b.setElement(1, ((2 * i) + 1), dG.getElement(1, i));
			b.setElement(2, (2 * i), dG.getElement(1, i));
			b.setElement(2, ((2 * i) + 1), dG.getElement(0, i));
			b.setElement(3, (2 * i), dG.getElement(0, i));
			b.setElement(3, ((2 * i) + 1), dG.getElement(1, i));
		}
		return b;
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix modifyInternalVariablesOperator(IMatrix e, IMatrix p) {
		double g = p.getElement(3, 3);
		double elast = p.getElement(0, 0);
		double ni = p.getElement(0, 1);
		double lambda =  (elast * ni) / ((1.0 - 2.0 * ni) * (1.0 + ni));
		int nNos = (e.getNumCol()) / 2;
		for (int i = 0; i < nNos; i++) {
			e.setElement(3, (2 * i), (-lambda / (lambda + 2.0 * g)) * (e.getElement(3, (2 * i))));
			e.setElement(3, ((2 * i) + 1), (-lambda / (lambda + 2.0 * g)) * (e.getElement(3, ((2 * i) + 1))));
		}
		return e;
	}
	
	/** {@inheritDoc} */
	@Override
	public String[] getInternalVariablesLabels() {
		// EPSILONxx, EPSILONyy, GAMMAxy, EPSILONzz
		String[] dLabels = { "Strain_Exx", "Strain_Eyy", "Strain_Exy", "Strain_Ezz"};
//		String[] dLabels = { "\u03b5xx", "\u03b5yy", "\u03b3xy", "\u03b5zz" };
		return dLabels;
	}

	/** {@inheritDoc} */
	@Override
	public String[] getDualInternalVariablesLabels() {
		// SIGMAxx, SIGMAyy, TAUxy, SIGMAzz
		String[] dLabels = { "Stress_Sxx", "Stress_Syy", "Stress_Sxy", "Stress_Szz"};
//		String[] dLabels = { "\u03c3xx", "\u03c3yy", "\u03c4xy", "\u03c3zz" };
		return dLabels;
	}
	
	/** {@inheritDoc} */
	@Override
	public double getI1(IVector s) {
		return (s.getElement(0) + s.getElement(1));
	}
	
	/** {@inheritDoc} */
	@Override
	public double getI2(IVector s) {
		return (s.getElement(0) * s.getElement(1) - s.getElement(2) * s.getElement(2));
	}
	
	/** {@inheritDoc} */
	@Override
	public double getI3(IVector s) {
		return 0.0;
	}
	
	/** {@inheritDoc} */
	@Override
	public IVector getDeviatoricDualInternalVariable(IVector s) {
		IVector deviatoric = new IVector(4);
		double p = (s.getElement(0) + s.getElement(1) + s.getElement(3)) / 3.0;
		deviatoric.setElement(0, s.getElement(0) - p);
		deviatoric.setElement(1, s.getElement(1) - p);
		deviatoric.setElement(2, s.getElement(2));
		deviatoric.setElement(3, s.getElement(3) - p);
		return deviatoric;
	}
	
	/** {@inheritDoc} */
	@Override
	public double getJ2(IVector s) {
		IVector dev = this.getDeviatoricDualInternalVariable(s);
		double j2  = (dev.getElement(0) * dev.getElement(0) + dev.getElement(1) * dev.getElement(1) + dev.getElement(3) * dev.getElement(3)) / 2.0 + dev.getElement(2) * dev.getElement(2);
		return j2;
	}
	
	/** {@inheritDoc} */
	@Override
	public IVector getdJ2dSIG(IVector s) {
		IVector derivate = new IVector(4);
		derivate.setElement(0, (2.0 * s.getElement(0) - s.getElement(1) - s.getElement(3)) / 3.0);
		derivate.setElement(1, (2.0 * s.getElement(1) - s.getElement(0) - s.getElement(3)) / 3.0);        
		derivate.setElement(2, 2.0 * s.getElement(2));
		derivate.setElement(3, (2.0 * s.getElement(3) - s.getElement(1) - s.getElement(0)) / 3.0);
		return derivate;
	}
	
}
