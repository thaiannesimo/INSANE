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

import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.radialfunction.RadialFunction;

import java.util.ListIterator;

/**
 * A class representing a two-dimensional radial basis function.
 * @author Lapo Gori
 * @since june 2017
 */
public class ScaledRadialBasisFunctions2D extends ScaledRadialBasisFunctions {

	/**
	 * Constructs and empty two-dimensional radial basis function.
	 */
	public ScaledRadialBasisFunctions2D() {
	}

	/**
	 * Construct a two-dimensional radial basis function and set its radial function.
	 * @param rf the radial function of the basis
	 */
	public ScaledRadialBasisFunctions2D(RadialFunction rf) {
		super(rf);
	}

	@Override
	public IMatrix getDerivedBasisFunctions(IPoint3d point) {

		//Evaluation of the scaling parameter, that is the maximum distance 
		//of the point from the centers
		double maxRadius = 0.0;
		ListIterator<MeshfreeNode> centers = this.getCenters().listIterator();
		while (centers.hasNext()) {
			IPoint3d center = centers.next().getPoint();
			double distance = center.distance(point);
			if (distance > maxRadius) {
				maxRadius = distance;
			}
		}

		//Initialization of the matrix of derivatives
		IMatrix df = new IMatrix(this.getCenters().size(), 2);

		//Evaluation of the radial basis functions derivatives
		centers = this.getCenters().listIterator();
		int counter = 0;
		while (centers.hasNext()) {
			IPoint3d center = centers.next().getPoint();

			double radius = center.distance(point);

			//The derivative of the radial function with respect to the radius
			double dr = this.getRf().getDerivedRadialFunction(radius);

			//The derivative of the radial function with respect to x
			double dx = (point.getX() - center.getX()) * dr / (radius * maxRadius);
			df.setElement(counter, 0, dx);

			//The derivative of the radial function with respect to y
			double dy = (point.getY() - center.getY()) * dr / (radius * maxRadius);
			df.setElement(counter, 1, dy);

			counter++;
		}

		return df;
	}

}
