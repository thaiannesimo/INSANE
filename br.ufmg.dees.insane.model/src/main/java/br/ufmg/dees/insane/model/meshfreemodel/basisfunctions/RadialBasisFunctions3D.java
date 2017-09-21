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

package br.ufmg.dees.insane.model.meshfreemodel.basisfunctions;

import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.radialfunction.RadialFunction;

/**
 * A class representing a three-dimensional radial basis function.
 * @author Lapo Gori
 * @since june 2017
 */
public class RadialBasisFunctions3D extends RadialBasisFunctions {

	/**
	 * Constructs and empty three-dimensional radial basis function.
	 */
	public RadialBasisFunctions3D() {
	}

	/**
	 * Construct a three-dimensional radial basis function and set its radial function.
	 * @param rf the radial function of the basis
	 */
	public RadialBasisFunctions3D(RadialFunction rf) {
		super(rf);
	}

	/**
	 * Construct a three-dimensional radial basis function and set its radial function and centers.
	 * @param rf the radial function of the basis
	 * @param centers the centers of the radial functions
	 */
//	public RadialBasisFunctions3D(RadialFunction rf, ArrayList<MeshfreeNode> centers) {
//		super(rf, centers);
//	}

	@Override
	public IMatrix getDerivedBasisFunctions(IPoint3d point) {

		//Initialization of the matrix of derivatives
		IMatrix df = new IMatrix(this.getCenters().size(), 3);

		//Iteration over the centers
		ListIterator<MeshfreeNode> centers = this.getCenters().listIterator();
		int counter = 0;
		while (centers.hasNext()) {
			IPoint3d center = centers.next().getPoint();

			//The derivative of the radial function with respect to the radius
			double dr = this.getRf().getDerivedRadialFunction(point, center);

			//The derivative of the radial function with respect to x
			double dx = 2.0 * (point.getX() - center.getX()) * dr;
			df.setElement(counter, 0, dx);

			//The derivative of the radial function with respect to y
			double dy = 2.0 * (point.getY() - center.getY()) * dr;
			df.setElement(counter, 1, dy);

			//The derivative of the radial function with respect to z
			double dz = 2.0 * (point.getZ() - center.getZ()) * dr;
			df.setElement(counter, 2, dz);

			counter++;
		}

		return df;
	}

}
