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
 * A class representing PlaneStress.
 * @author Samuel Silva Penna
 * @since 06/05/2005
 * @version 03/05/2009
 */
public class SmearedCrackingPlaneStrain extends Plane implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs a Plane Strain Analysis Model.
	 */
	public SmearedCrackingPlaneStrain() {
		super();
	}

	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return "PlaneStrain";
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getDualInternalVariablesOperator(IMatrix e) {
		IMatrix dc = new IMatrix(3, 3);

		double ex = e.getElement(0, 0);
		double vxy = e.getElement(0, 1);
		double vxz = e.getElement(0, 2);

		double vyx = e.getElement(1, 0);
		double ey = e.getElement(1, 1);
		double vyz = e.getElement(1, 2);

		double vzx = e.getElement(2, 0);
		double vzy = e.getElement(2, 1);

		double gxy = e.getElement(3, 3);

		double a = 1.0 - vyz * vzy;
		double b = vxy + vxz * vzy;
		double c = vyx + vyz * vzx;
		double d = 1.0 - vxz * vzx;

		double k = 1.0 / (a * d - b * c);

		dc.setElement(0, 0, a * ex);
		dc.setElement(0, 1, b * ex);
		dc.setElement(0, 2, 0.0);

		dc.setElement(1, 0, c * ey);
		dc.setElement(1, 1, d * ey);
		dc.setElement(1, 2, 0.0);

		dc.setElement(2, 0, 0.0);
		dc.setElement(2, 1, 0.0);
		dc.setElement(2, 2, gxy / k);

		dc.setScale(k);

		return (dc);

	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getConstitutiveMatrix(IMatrix e, double eo, double p) {
		IMatrix cpl = new IMatrix(3, 3);
		cpl.setZero();

		double ex = e.getElement(0, 0);
		double ey = e.getElement(1, 1);
		double gxy = (eo * ex * ey) / (eo * ex + -eo * ey + 2.0 * ex * ey);

		double a = 1.0 - (ey / eo) * (p * p);
		double b = p + (p * p);
		double d = 1.0 - (ex / eo) * (p * p);

		double cst = 1.0 / (1.0 - (((ex * ey) / (eo * eo)) * ((b * b) / (a * d))));

		cpl.setElement(0, 0, ex / d);
		cpl.setElement(0, 1, (b / (d * a)) * ((ex * ey) / (eo)));
		cpl.setElement(0, 2, 0.0);

		cpl.setElement(1, 0, (b / (d * a)) * ((ex * ey) / (eo)));
		cpl.setElement(1, 1, ey / a);
		cpl.setElement(1, 2, 0.0);

		cpl.setElement(2, 0, 0.0);
		cpl.setElement(2, 1, 0.0);
		cpl.setElement(2, 2, (1.0 - (((ex * ey) / (eo * eo)) * ((b * b) / (a * d)))) * gxy);
		cpl.scale(cst);

		return cpl;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getCompliance(IMatrix e, double eo, double p) {
		IMatrix cpl = new IMatrix(4, 4);
		cpl.setZero();

		double ex = e.getElement(0, 0);
		double vxy = e.getElement(0, 1);
		double vxz = e.getElement(0, 2);

		double vyx = e.getElement(1, 0);
		double ey = e.getElement(1, 1);
		double vyz = e.getElement(1, 2);

		double vzx = e.getElement(2, 0);
		double vzy = e.getElement(2, 1);
		double ez = e.getElement(2, 2);

		double gxy = e.getElement(3, 3);

		cpl.setElement(0, 0, 1.0 / ex);
		cpl.setElement(0, 1, -vxy / ey);
		cpl.setElement(0, 2, 0.0);
		cpl.setElement(0, 3, -vxz / ez);

		cpl.setElement(1, 0, -vyx / ex);
		cpl.setElement(1, 1, 1.0 / ey);
		cpl.setElement(1, 2, 0.0);
		cpl.setElement(1, 3, -vyz / ez);

		cpl.setElement(2, 0, 0.0);
		cpl.setElement(2, 1, 0.0);
		cpl.setElement(2, 2, 1.0 / gxy);
		cpl.setElement(2, 3, 0.0);

		cpl.setElement(3, 0, -vzx / ex);
		cpl.setElement(3, 1, -vzy / ey);
		cpl.setElement(3, 2, 0.0);
		cpl.setElement(3, 3, 1.0 / ez);

		return cpl;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getStrainTransformationMatrix(double angle) {

		// 				  [   c*c      s*s       s*c    ]
		// eigenvectors = [   s*s      c*c      -s*c    ]
		// 				  [  -2*s*c   2*s*c    c*c-s*s  ]

		double c = Math.cos(angle);
		double s = Math.sin(angle);

		if (Math.abs(c) < Plane.ZERO) {
			c = 0.0;
		}
		if (Math.abs(s) < Plane.ZERO) {
			s = 0.0;
		}

		IMatrix te = new IMatrix(3, 3);
		te.setZero();
		te.setElement(0, 0, c * c);
		te.setElement(0, 1, s * s);
		te.setElement(0, 2, s * c);

		te.setElement(1, 0, s * s);
		te.setElement(1, 1, c * c);
		te.setElement(1, 2, -s * c);

		te.setElement(2, 0, -2 * c * s);
		te.setElement(2, 1, 2 * c * s);
		te.setElement(2, 2, c * c - s * s);

		return te;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getInternalVariablesTensor(IVector a, IMatrix b) {
		return getActiveInternalVariablesTensor(a);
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
	public IMatrix getActiveInternalVariablesTensor(IVector a) {
		IMatrix tensor = new IMatrix(3, 3);
		tensor.setZero();
		tensor.setElement(0, 0, a.getElement(0));
		tensor.setElement(0, 1, a.getElement(2) / 2.0);
		tensor.setElement(1, 1, a.getElement(1));
		tensor.setElement(1, 0, a.getElement(2) / 2.0);
		return tensor;
	}

	/** {@inheritDoc} */
	@Override
	public IVector getActiveInternalVariablesVector(IMatrix a) {
		IVector vec = new IVector(3);
		vec.setElement(0, a.getElement(0, 0));
		vec.setElement(1, a.getElement(1, 1));
		vec.setElement(2, a.getElement(0, 1) * 2.0);
		return vec;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getActiveDualInternalVariablesTensor(IVector a) {
		IMatrix tensor = new IMatrix(3, 3);
		tensor.setZero();
		tensor.setElement(0, 0, a.getElement(0));
		tensor.setElement(0, 1, a.getElement(2));
		tensor.setElement(1, 1, a.getElement(1));
		tensor.setElement(1, 0, a.getElement(2));
		return tensor;
	}

	/** {@inheritDoc} */
	@Override
	public IVector getActiveDualInternalVariablesVector(IMatrix a) {
		IVector vec = new IVector(3);
		vec.setElement(0, a.getElement(0, 0));
		vec.setElement(1, a.getElement(1, 1));
		vec.setElement(2, a.getElement(0, 1));
		return vec;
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
		tensor.setZero();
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
		tensor.setZero();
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
	public IMatrix expandDualInternalVariablesOperator(IMatrix a) {
		IMatrix tensor = new IMatrix(6, 6);
		tensor.setZero();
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
		tensor.setZero();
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
	public IVector getDeviatoricInternalVariables(IVector e, IMatrix b) {
		IVector deviatoric = new IVector(4);
		double p = (e.getElement(0) + e.getElement(1)) / 3.0;
		deviatoric.setElement(0, e.getElement(0) - p);
		deviatoric.setElement(1, e.getElement(1) - p);
		deviatoric.setElement(2, e.getElement(2));
		deviatoric.setElement(3, -p);
		return deviatoric;
	}

	/** {@inheritDoc} */
	@Override
	public double getJ2(IVector s) {
		IVector dev = this.getDeviatoricDualInternalVariable(s);
		double j2 = (dev.getElement(0) * dev.getElement(0) + dev.getElement(1) * dev.getElement(1) + dev.getElement(3) * dev.getElement(3)) / 2.0 + dev.getElement(2) * dev.getElement(2);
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

	/** {@inheritDoc} */
	@Override
	public double getJ3(IVector s) {
		IVector dev = this.getDeviatoricDualInternalVariable(s);
		double j3 = dev.getElement(0) * dev.getElement(1) * dev.getElement(3) - dev.getElement(2) * dev.getElement(2) * dev.getElement(3);
		return j3;
	}

	/** {@inheritDoc} */
	@Override
	public IVector getdJ3dSIG(IVector s) {
		IVector derivate = new IVector(4);
		double dJ3dsx = ((1.0 / 9.0) * (4.0 * s.getElement(1) * s.getElement(3) - 2.0 * s.getElement(0) * s.getElement(3) - s.getElement(3) * s.getElement(3) - 2.0 * s.getElement(0) * s.getElement(1) - s.getElement(1) * s.getElement(1) + 2.0 * s.getElement(0) * s.getElement(0))) + ((1.0 / 3.0) * (s.getElement(2) * s.getElement(2)));
		double dJ3dsy = ((1.0 / 9.0) * (4.0 * s.getElement(0) * s.getElement(3) - 2.0 * s.getElement(1) * s.getElement(3) - s.getElement(3) * s.getElement(3) - 2.0 * s.getElement(0) * s.getElement(1) - s.getElement(0) * s.getElement(0) + 2.0 * s.getElement(1) * s.getElement(1))) + ((1.0 / 3.0) * (s.getElement(2) * s.getElement(2)));
		double dJ3dsz = ((1.0 / 9.0) * (4.0 * s.getElement(0) * s.getElement(1) - 2.0 * s.getElement(0) * s.getElement(3) - s.getElement(0) * s.getElement(0) - 2.0 * s.getElement(3) * s.getElement(1) - s.getElement(1) * s.getElement(1) + 2.0 * s.getElement(3) * s.getElement(3))) - ((1.0 / 3.0) * (2.0 * s.getElement(2) * s.getElement(2)));
		double dJ3dsxy = -((1.0 / 3.0) * (4.0 * s.getElement(2) * s.getElement(3) - 2.0 * s.getElement(2) * s.getElement(0) - 2.0 * s.getElement(2) * s.getElement(1)));
		derivate.setElement(0, dJ3dsx);
		derivate.setElement(1, dJ3dsy);
		derivate.setElement(2, dJ3dsxy);
		derivate.setElement(3, dJ3dsz);
		return derivate;
	}

	/** {@inheritDoc} */
	@Override
	public double getI1(IVector s) {
		return (s.getElement(0) + s.getElement(1) + s.getElement(3));
	}

	/** {@inheritDoc} */
	@Override
	public IVector getdI1dSIG(IVector s) {
		IVector derivate = new IVector(4);
		derivate.setElement(0, 1.0);
		derivate.setElement(1, 1.0);
		derivate.setElement(2, 0.0);
		derivate.setElement(3, 1.0);
		return derivate;
	}

	/** {@inheritDoc} */
	@Override
	public double getI2(IVector s) {
		return (s.getElement(0) * s.getElement(1) + s.getElement(0) * s.getElement(3) + s.getElement(1) * s.getElement(3) - s.getElement(2) * s.getElement(2));
	}

	/** {@inheritDoc} */
	@Override
	public IVector getdI2dSIG(IVector s) {
		IVector derivate = new IVector(4);
		derivate.setElement(0, s.getElement(1) + s.getElement(3));
		derivate.setElement(1, s.getElement(0) + s.getElement(3));
		derivate.setElement(2, -2.0 * s.getElement(2));
		derivate.setElement(3, s.getElement(0) + s.getElement(1));
		return derivate;
	}

	/** {@inheritDoc} */
	@Override
	public double getI3(IVector s) {
		return (s.getElement(0) * s.getElement(1) * s.getElement(3) - s.getElement(3) * s.getElement(2) * s.getElement(2));
	}

	/** {@inheritDoc} */
	@Override
	public IVector getdI3dSIG(IVector s) {
		IVector derivate = new IVector(4);
		derivate.setElement(0, s.getElement(1) * s.getElement(3));
		derivate.setElement(1, s.getElement(0) * s.getElement(3));
		derivate.setElement(2, -2.0 * s.getElement(3) * s.getElement(2));
		derivate.setElement(3, s.getElement(0) * s.getElement(1) - s.getElement(2) * s.getElement(2));
		return derivate;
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
	public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
		int nNos = d.getNumCol();
		IMatrix dG = new IMatrix(2, d.getNumCol());
		IMatrix b = new IMatrix(3, 2 * nNos);
		dG.setZero();
		b.setZero();
		IMatrix j1 = this.invertJacobian(this.getJacobian(d, c));
		dG.mul(j1, d);
		for (int i = 0; i < nNos; i++) {
			b.setElement(0, 2 * i, dG.getElement(0, i));
			b.setElement(1, 2 * i + 1, dG.getElement(1, i));
			b.setElement(2, 2 * i, dG.getElement(1, i));
			b.setElement(2, 2 * i + 1, dG.getElement(0, i));
		}
		return b;
	}

	/** {@inheritDoc} */
	@Override
	public String[] getInternalVariablesLabels() {
		// EPSILONxx, EPSILONyy, GAMMAxy, EPSILONzz
		String[] dLabels = { "\u03b5xx", "\u03b5yy", "\u03b3xy" };
		return dLabels;
	}

	/** {@inheritDoc} */
	@Override
	public String[] getDualInternalVariablesLabels() {
		// SIGMAxx, SIGMAyy, TAUxy, SIGMAzz
		String[] dLabels = { "\u03c3xx", "\u03c3yy", "\u03c4xy", "\u03c3zz" };
		return dLabels;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c, IMatrix u) {
		int nNos = d.getNumCol();
		IMatrix dG = new IMatrix(2, d.getNumCol());
		IMatrix b = new IMatrix(4, 2 * nNos);
		dG.setZero();
		b.setZero();
		IMatrix j1 = this.invertJacobian(this.getJacobian(d, c));
		dG.mul(j1, d);

		IMatrix l = new IMatrix(2, 2);
		l.mul(dG, u);
		l.transpose();

		for (int i = 0; i < nNos; i++) {
			b.setElement(0, 2 * i, dG.getElement(0, i) * l.getElement(0, 0));
			b.setElement(0, 2 * i + 1, dG.getElement(0, i) * l.getElement(1, 0));
			b.setElement(1, 2 * i, dG.getElement(1, i) * l.getElement(0, 1));
			b.setElement(1, 2 * i + 1, dG.getElement(1, i) * l.getElement(1, 1));
			b.setElement(2, 2 * i, dG.getElement(0, i) * l.getElement(0, 1) + dG.getElement(1, i) * l.getElement(0, 0));
			b.setElement(2, 2 * i + 1, dG.getElement(0, i) * l.getElement(1, 1) + dG.getElement(1, i) * l.getElement(1, 0));
		}
		return b;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getNonLinearDualInternalVariablesMatrix(IVector a) {
		IMatrix mat = new IMatrix(4, 4);
		mat.setZero();
		mat.setElement(0, 0, a.getElement(0));
		mat.setElement(0, 1, a.getElement(2));
		mat.setElement(1, 1, a.getElement(1));
		mat.setElement(1, 0, a.getElement(2));
		mat.setElement(2, 2, a.getElement(0));
		mat.setElement(2, 3, a.getElement(2));
		mat.setElement(3, 3, a.getElement(1));
		mat.setElement(3, 2, a.getElement(2));
		return mat;
	}

}

