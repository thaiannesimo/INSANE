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

import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;


/** A class representing a BEM Plane Strain analysis model.
 * Temporary.
 * @author Filipe Emanuel
 * @since August 2011 */
public class BemPlaneStrain extends BemPlane {

	private static final long serialVersionUID = 1L;

	/** {@inheritDoc}*/
	public String getLabel() {
		return "BemPlaneStrain";
	}
	
	/** {@inheritDoc} */
	public double getPoissonCoefficient(double dNu) {
		return dNu;
	}

	/** {@inheritDoc} */
	public double getYoungModulus(double dE, double dNu) {
		return dE;
	}
	
	/** {@inheritDoc} */
	public double getLambda(double dE, double dNu) {
		return (dNu * dE) / ((1.0 + dNu) * (1.0 - 2.0 * dNu));
	}
	
	/** {@inheritDoc} */
	public IMatrix getDualInternalVariablesOperator(IMatrix e) {

		IMatrix d = new IMatrix(3, 3);

		double ex = e.getElement(0, 0);
		double vxy = e.getElement(0, 1);
		double vxz = e.getElement(0, 2);

		double vyx = e.getElement(1, 0);
		double ey = e.getElement(1, 1);
		double vyz = e.getElement(1, 2);

		double vzx = e.getElement(2, 0);
		double vzy = e.getElement(2, 1);

		double gxy = e.getElement(3, 3);

		double ax = 1.0 - vyz * vzy;
		double ay = vxy + vxz * vzy;

		double bx = vyx + vyz * vzx;
		double by = 1.0 - vxz * vzx;


		double k = 1.0 / (ax * by - ay * bx);

		d.setElement(0, 0, ax * ex);
		d.setElement(0, 1, ay * ex);
		d.setElement(0, 2, 0.0);

		d.setElement(1, 0, bx * ey);
		d.setElement(1, 1, by * ey);
		d.setElement(1, 2, 0.0);

		d.setElement(2, 0, 0.0);
		d.setElement(2, 1, 0.0);
		d.setElement(2, 2, 2 * gxy / k);

		d.setScale(k);

		return (d);

	}	
	
	/** {@inheritDoc} */
	@Override
	public Tensor getDualInternalVariablesOperatorTensor(IMatrix e) {
		Tensor s = new Tensor(4);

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

		s.setElement(0, 0, k * ax * ex);
		s.setElement(1, 1, k * ay * ex);
		s.setElement(2, 2, k * az * ex);

		s.setElement(3, 3, k * bx * ey);
		s.setElement(4, 4, k * by * ey);
		s.setElement(5, 5, k * bz * ey);

		s.setElement(6, 6, k * cx * ez);
		s.setElement(7, 7, k * cy * ez);
		s.setElement(8, 8, k * cz * ez);

		s.setElement(0, 4, gxy);
		s.setElement(1, 3, gxy);
		s.setElement(4, 0, gxy);
		s.setElement(3, 1, gxy);

		return s;
	}
	
	/** {@inheritDoc} */
	public IVector getActiveInternalVariablesVector(IMatrix a) {
		IVector vec = new IVector(4);
		vec.setElement(0, a.getElement(0, 0));
		vec.setElement(1, a.getElement(1, 1));
		vec.setElement(2, a.getElement(0, 1) * 2.0);
		vec.setElement(3, a.getElement(2, 2));
		return vec;
	}
	
	/** {@inheritDoc} */
	public IMatrix getCompliance(IMatrix e) {
		IMatrix c = new IMatrix(4, 4);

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

		c.setElement(0, 0, 1.0 / ex);
		c.setElement(0, 1, -vyx / ey);
		c.setElement(0, 2, 0.0);
		c.setElement(0, 3, -vzx / ez);

		c.setElement(1, 0, -vxy / ex);
		c.setElement(1, 1, 1.0 / ey);
		c.setElement(1, 2, 0.0);
		c.setElement(1, 3, -vzy / ez);

		c.setElement(3, 0, -vxz / ex);
		c.setElement(3, 1, -vyz / ey);
		c.setElement(3, 2, 0.0);
		c.setElement(3, 3, 1.0 / ez);

		c.setElement(2, 2, 1.0 / gxy);

		return c;
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix reduceToMatrix(Tensor tensor) {
		IMatrix s = new IMatrix(4, 4);

		s.setElement(0, 0, tensor.getElement(0, 0));
		s.setElement(0, 1, tensor.getElement(1, 1));
		s.setElement(0, 2, tensor.getElement(0, 1));
		s.setElement(0, 3, tensor.getElement(2, 2));

		s.setElement(1, 0, tensor.getElement(3, 3));
		s.setElement(1, 1, tensor.getElement(4, 4));
		s.setElement(1, 2, tensor.getElement(3, 4));
		s.setElement(1, 3, tensor.getElement(5, 5));

		s.setElement(2, 0, tensor.getElement(0, 3));
		s.setElement(2, 1, tensor.getElement(1, 4));
		s.setElement(2, 2, tensor.getElement(0, 4));
		s.setElement(2, 3, tensor.getElement(2, 5));

		s.setElement(3, 0, tensor.getElement(6, 6));
		s.setElement(3, 1, tensor.getElement(7, 7));
		s.setElement(3, 2, tensor.getElement(6, 7));
		s.setElement(3, 3, tensor.getElement(8, 8));

		return s;
	}
	
}
