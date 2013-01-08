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

/** A class representing an BemPlaneStress analysis model.
 * @author Filipe Emanuel, Rodrigo Peixoto.
 * @since August 2011. */
public class BemPlaneStress extends BemPlaneElasticity {

	private static final long serialVersionUID = 1L;

	@Override
	public String getLabel() {
		return this.getClass().getSimpleName();
	}

	@Override
	public double getPoissonCoefficient(double dNu) {
		return dNu / (1.0 + dNu);
	}

	@Override
	public double getYoungModulus(double dE, double dNu) {
		return dE * (1.0 - (dNu / (1.0 + dNu)) * (dNu / (1.0 + dNu)));
	}

	@Override
	public double getLambda(double dE, double dNu) {
		double dMi	= dE / (2.0 * (1.0 + dNu));
		double dLambda	= (dNu * dE) / ((1.0 + dNu) * (1.0 - 2.0 * dNu));
		return (2 * dLambda * dMi) / (dLambda + 2.0 * dMi);
	}

	@Override
	public IMatrix getDualInternalVariablesOperator(IMatrix e) {
		IMatrix d = new IMatrix(3, 3);

		double ex  = e.getElement(0, 0);
		double vxy = e.getElement(0, 1);

		double vyx = e.getElement(1, 0);
		double ey  = e.getElement(1, 1);

		double gxy = e.getElement(3, 3);

		double k = 1.0 / (1.0 - vxy * vyx);

		d.setElement(0, 0, k * ex);
		d.setElement(0, 1, k * vxy * ex);
		d.setElement(0, 2, 0.0);
		d.setElement(1, 0, k * vyx * ey);
		d.setElement(1, 1, k * ey);
		d.setElement(1, 2, 0.0);
		d.setElement(2, 0, 0.0);
		d.setElement(2, 1, 0.0);
		d.setElement(2, 2, 2 * gxy);
		return d;
	}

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

	@Override
	public IMatrix getInternalVariablesTensor(IVector a, IMatrix b) {

		//TODO
		// YET TO CHECK!

		IMatrix tensor = new IMatrix(3, 3);
		tensor.setElement(0, 0, a.getElement(0));
		tensor.setElement(0, 1, a.getElement(2) / 2.0);
		tensor.setElement(1, 1, a.getElement(1));
		tensor.setElement(1, 0, a.getElement(2) / 2.0);
		tensor.setElement(2, 2, (-b.getElement(2, 0) / (1.0 - b.getElement(2, 0))) * (a.getElement(0) + a.getElement(1)));
		return tensor;
	}

	@Override
	public IMatrix getStrainTransformationMatrix(IMatrix eigenVectors) {

		//TODO
		// YET TO CHECK!

		//                [ l1    m1    n1 ] eigenvector 1
		// eigenVectors = [ l2    m2    n2 ] eigenvector 2
		// 				  [ l3    m3    n3 ] eigenvector 3

		//                 [ l1*l1        m1*m1       l1*m1   ]
		// transfomation = [ l2*l2        m2*m2       l2*m2   ]
		// 				   [ 2*l1*l2     2*m1*m2   l1*m2+l2*m1 ]

		IMatrix te = new IMatrix(3, 3);
		te.setElement(0, 0, eigenVectors.getElement(0, 0) * eigenVectors.getElement(0, 0));
		te.setElement(0, 1, eigenVectors.getElement(0, 1) * eigenVectors.getElement(0, 1));
		te.setElement(0, 2, eigenVectors.getElement(0, 0) * eigenVectors.getElement(0, 1));

		te.setElement(1, 0, eigenVectors.getElement(1, 0) * eigenVectors.getElement(1, 0));
		te.setElement(1, 1, eigenVectors.getElement(1, 1) * eigenVectors.getElement(1, 1));
		te.setElement(1, 2, eigenVectors.getElement(1, 0) * eigenVectors.getElement(1, 1));

		te.setElement(2, 0, 2.0 * eigenVectors.getElement(0, 0) * eigenVectors.getElement(1, 0));
		te.setElement(2, 1, 2.0 * eigenVectors.getElement(0, 1) * eigenVectors.getElement(1, 1));
		te.setElement(2, 2, eigenVectors.getElement(0, 0) * eigenVectors.getElement(1, 1) + eigenVectors.getElement(1, 0) * eigenVectors.getElement(0, 1));

		return te;
	}

	@Override
	public IVector getActiveInternalVariablesVector(IMatrix a) {
		IVector vec = new IVector(3);
		vec.setElement(0, a.getElement(0, 0));
		vec.setElement(1, a.getElement(1, 1));
		vec.setElement(2, a.getElement(0, 1) * 2.0);
		return vec;
	}

	@Override
	public IMatrix getCompliance(IMatrix e) {
		IMatrix c = new IMatrix(3, 3);

		double ex  = e.getElement(0, 0);
		double vxy = e.getElement(0, 1);

		double vyx = e.getElement(1, 0);
		double ey  = e.getElement(1, 1);

		double gxy = e.getElement(3, 3);

		c.setElement(0, 0, 1.0 / ex);
		c.setElement(0, 1, -vyx / ey);

		c.setElement(1, 0, -vxy / ex);
		c.setElement(1, 1, 1.0 / ey);

		c.setElement(2, 2, 1.0 / (2.0 * gxy));

		return c;
	}

	@Override
	public IMatrix reduceToMatrix(Tensor tensor) {
		IMatrix s = new IMatrix(3, 3);

		s.setElement(0, 0, tensor.getElement(0, 0));
		s.setElement(0, 1, tensor.getElement(1, 1));
		s.setElement(0, 2, tensor.getElement(0, 1));

		s.setElement(1, 0, tensor.getElement(3, 3));
		s.setElement(1, 1, tensor.getElement(4, 4));
		s.setElement(1, 2, tensor.getElement(3, 4));

		s.setElement(2, 0, tensor.getElement(0, 3));
		s.setElement(2, 1, tensor.getElement(1, 4));
		s.setElement(2, 2, tensor.getElement(0, 4) + tensor.getElement(4, 0));

		return s;
	}

}
