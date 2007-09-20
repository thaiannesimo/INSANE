/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2005
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.dees.ufmg.br/insane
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
package br.ufmg.dees.insane.model.femModel.loads;

import java.util.ListIterator;

import br.ufmg.dees.insane.shape.Shape;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;

/**
 * A classe to obtain Equivalent Nodal Values based on the integration of the state variable Shape function Matrix times the geometry shape function matrix
 * @author Marcelo Lucas & Samuel Penna & Roque Pitangueira
 * @version 1.0
 * @since September 2007, las modifies September 2007
 * @see Shape, ElementLoad
 */
public abstract class ParametricEquivalentNodalValue {

	protected Shape geometricShape;
	protected Shape stateVariableShape;
	protected ElementLoad elmLoad;

	/**
	 * Obtain the equivalente nodal values based on the integration of the state variable Shape function Matrix times the geometry shape function matrix
	 * @return A matrix with the Equivalente Nodal value per row.
	 */
	public IMatrix getEquivalentNodalValues() {

		PointLoad pf;
		int nNos = this.elmLoad.getPointLoadsList().size();
		double L;
		IVector gs;
		IVector svs;
		int ngdl = this.elmLoad.getPointLoadsList().get(0).getSize();
		IMatrix ftip = new IMatrix(nNos,ngdl);
		ftip.setZero();
		IMatrix ft = new IMatrix(nNos,ngdl);
		ft.setZero();

		IMatrix integrationPointsNaturalCoords = (IMatrix)this.geometricShape.getIntegrationPointsNaturalCoords(); 
		IVector integrationPointsWeights = (IVector)this.geometricShape.getIntegrationPointsWeights(); 
		
		for(int c = 0; c <integrationPointsNaturalCoords.getNumCol();c++){
			double[] naturalCoords = integrationPointsNaturalCoords.getColumn(c).toDoubleArray();

			L = this.getTransformationFactor(naturalCoords);
			gs = (this.getGeometricShape()).getShapeFunction(naturalCoords,null);
			svs = (this.getStateVariableShape()).getShapeFunction(naturalCoords,null);
			for(int i = 0; i < ngdl; i++) // for all degrees of freedom (DOF)
			{
				IVector tNi = new IVector(nNos);//for each DOF, storages the values of  all point loads
				IVector fti = new IVector(svs);//storage N into fti

				ListIterator<PointLoad> pfs = this.elmLoad.getPointLoadsList().listIterator();
				int k = 0;
				while(pfs.hasNext())
				{
					pf = (PointLoad) pfs.next();
					tNi.setElement(k, ((pf.getLoads()).getDoublePointValue(i)));// for all point loads, put in k position of tNi the values associated with DOF i
					k++;
				}
				double nTNi = gs.dot(tNi);//dot product n*tNi
				fti.scale(((nTNi)*(integrationPointsWeights.getElement(c))*(L)));// (fti = n) * nTNi * Gauss point weight * L
				ftip.setColumn(i, fti);//each column of ftip represents the contribution of DOF i of one  Gauss point
			}
			//each line of ft represents a pointLoad
			ft.add(ftip);//add the contribution of each Gauss point
			}

		return ft;
	}

	/** Return the transformation factor to the natural system and cartesian system.
	 *  @param ip The IntegrationPoint that will be used for the calculation of transformation factor.
	 *  @return double The transformation factor to the natural system and cartesian system.
	 */
	protected double getTransformationFactor(double[] naturalCoords){
		return 0.0;
	}

	/**
	 * The method return the shape function of this parametric equivalent node value.
	 * @return shape The shape function of this parametric equivalent node value.
	 */
	public Shape getGeometricShape() {
		return geometricShape;
	}

	/**
	 * @param shape The Geometry shape to set.
	 */
	public void setGeometricShape(Shape shape) {
		this.geometricShape = shape;
	}

	/**
	 * The method return the element loads of this parametric equivalent node value.
	 * @return shape The list of element loads of this parametric equivalent node value.
	 */
	public ElementLoad getElmLoads() {
		return elmLoad;
	}

	/**
	 * @param elmLoads The array of nodal points values to set.
	 */
	public void setElmLoads(ElementLoad elmLoad) {
		this.elmLoad = elmLoad;
	}

	/**
	 * @return The State variable shape function.
	 */
	public Shape getStateVariableShape() {
		return stateVariableShape;
	}

	/**
	 * @param stateVariableShape The State variable shape function to set.
	 */
	public void setStateVariableShape(Shape stateVariableShape) {
		this.stateVariableShape = stateVariableShape;
	}

}