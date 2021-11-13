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
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.radialfunction.RadialFunction;

import java.util.ListIterator;

/**
 * A class representing a generic scaled radial basis function. With respect to the 
 * class RadialBasisFunctions, this one evaluates the radial basis functions at an 
 * informed point using a scaled radius. The scaling parameter is the maximum distance 
 * between the nodes of this radial basis function. 
 * @author Lapo Gori
 * @since may 2020
 *
 */
public abstract class ScaledRadialBasisFunctions extends RadialBasisFunctions {

	/**
	 * Constructs and empty radial basis function.
	 */
	public ScaledRadialBasisFunctions() {
		super();
	}

	/**
	 * Construct a radial basis function and set its radial function.
	 * @param rf the radial function
	 */
	public ScaledRadialBasisFunctions(RadialFunction rf) {
		super(rf);
	}

	/**
	 * Evaluates the maximum nodal distance among the nodes of 
	 * this radial basis function.
	 * @return a double value
	 */
	protected double getMaxNodalDistance() {

		double maxRadius = 0.0;
		
		for (int i = 0; i < this.getCenters().size(); i++) {
			for (int j = 0; j < this.getCenters().size(); j++) {
				IPoint3d firstPoint = this.getCenters().get(i).getPoint();
				IPoint3d secondPoint = this.getCenters().get(j).getPoint();
				double distance = firstPoint.distance(secondPoint);
				if (distance > maxRadius) {
					maxRadius = distance;
				}
			}
		}
		return maxRadius;
	}
	
	/**
   * Evaluates the minimum nodal distance among the nodes of 
   * this radial basis function.
   * @return a double value
   */
  protected double getMinNodalDistance() {

    double minRadius = this.getCenters().get(0).getPoint().distance(this.getCenters().get(1).getPoint());
    
    for (int i = 0; i < this.getCenters().size(); i++) {
      for (int j = 0; j < this.getCenters().size(); j++) {
        IPoint3d firstPoint = this.getCenters().get(i).getPoint();
        IPoint3d secondPoint = this.getCenters().get(j).getPoint();
        if(!(firstPoint.isTheSame(secondPoint))) {
             double distance = firstPoint.distance(secondPoint);
             if (distance < minRadius) {
               minRadius = distance;
        }
      }
     }
    }
    return minRadius;
  }

	@Override
	public IVector getBasisFunctions(IPoint3d point) {

		//Initialization of the vector of basis functions values
		IVector f = new IVector(this.getCenters().size());

		//Evaluation of the scaling parameter
		//double maxRadius = this.getMinNodalDistance(); This line was used before based on the max distance
		double minRadius = this.getMaxNodalDistance(); 

		//Evaluation of the radial functions
		ListIterator<MeshfreeNode> centralpoints = this.getCenters().listIterator();
		int counter = 0;

		while (centralpoints.hasNext()) {
			IPoint3d center = centralpoints.next().getPoint();
			f.setElement(counter, this.getRf().getRadialFunction(
					center.distance(point) / minRadius));
			counter++;
		}

		return f;
	}

}
