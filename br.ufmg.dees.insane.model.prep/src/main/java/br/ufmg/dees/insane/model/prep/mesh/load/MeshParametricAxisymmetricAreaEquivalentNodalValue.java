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
package br.ufmg.dees.insane.model.prep.mesh.load;

import java.util.ListIterator;

import br.ufmg.dees.insane.model.prep.mesh.shape.NaturalCoordsShape;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;

/**
 * A class to obtain Equivalent Nodal Values associated with the area distributed values
 * @author Marcelo Lucas, Samuel Penna, Roque Pitangueira
 * @since September 2007, last modified September 2007
 */
public class MeshParametricAxisymmetricAreaEquivalentNodalValue extends MeshParametricAreaEquivalentNodalValue{

	/**
	 * The constructor
	 * @param shape The shape function associated with the State Variable
	 */
	public MeshParametricAxisymmetricAreaEquivalentNodalValue(NaturalCoordsShape shape) {
		super(shape);
	}

	/** Return the ArrayList containing the parametric integration due to area axisymetric loads.
	 *@return parIn The ArrayList containing some PointForce according the number of nodes. Each PointForce holds one parametric integration.
	 */

    public IMatrix getEquivalentNodalValues()
	{
		MeshPointLoad pf;
		int nNos = this.elmLoad.getPointLoadsList().size();
		double L;
		IVector gs;
		IVector vectorX = new IVector(nNos);
		int ngdl = this.elmLoad.getPointLoadsList().get(0).getSize();
		IMatrix ftip = new IMatrix(nNos,ngdl);
		ftip.setZero();
		IMatrix ft = new IMatrix(nNos,ngdl);
		ft.setZero();

		IMatrix integrationPointsNaturalCoords = ((NaturalCoordsShape)this.geometricShape).getIntegrationPointsNaturalCoords(); 
		IVector integrationPointsWeights = ((NaturalCoordsShape)this.geometricShape).getIntegrationPointsWeights(); 


		this.fillVectorX(vectorX);

		for(int c = 0; c <integrationPointsNaturalCoords.getNumCol();c++){
			double[] naturalCoords = integrationPointsNaturalCoords.getColumn(c).toDoubleArray();

			L = this.getTransformationFactor(naturalCoords);
			gs = (this.getGeometricShape()).getShapeFunction(naturalCoords,null);

			for(int i = 0; i < ngdl; i++) // for all degrees of freedom (DOF)
			{
				IVector tNi = new IVector(nNos);//for each DOF, stores the values of  all point loads
				IVector fti = new IVector(gs);//stores N into fti

				ListIterator<MeshPointLoad> pfs = this.elmLoad.getPointLoadsList().listIterator();
				int k = 0;
				while(pfs.hasNext())
				{
					pf = pfs.next();
					tNi.setElement(k, ((pf.getLoads()).getDoublePointValue(i)));// for all point loads, puts in k position of tNi the values associated with DOF i
					k++;
				}
				double nTNi = gs.dot(tNi);//dot product n*tNi
				double nx = gs.dot(vectorX);
				fti.scale(((nTNi)*(integrationPointsWeights.getElement(c))*(L)*(nx)));// (fti = n) * nTNi * Gauss point weight * L
				ftip.setColumn(i, fti);//each column of ftip represents the contribution of DOF i of one  Gauss point
			}
			//each line of ft represents a pointLoad
			ft.add(ftip);//adds the contribution of each Gauss point
		}	
		return ft;
	}

	private IVector fillVectorX(IVector x)
	{
		MeshPointLoad pf;
		ListIterator<MeshPointLoad> pointforces = this.elmLoad.getPointLoadsList().listIterator();
		int a = 0;
		while(pointforces.hasNext())
		{
			pf = pointforces.next();
			x.setElement(a, pf.getCoord().x);
			a++;
		}
		return x;
	}


}