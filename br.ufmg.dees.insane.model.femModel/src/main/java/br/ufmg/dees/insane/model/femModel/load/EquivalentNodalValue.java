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
package br.ufmg.dees.insane.model.femModel.load;

import java.util.ListIterator;

import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.shape.NaturalCoordsShape;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.IVector;

/**
 * A class to obtain Equivalent Nodal Values based on the integration of the state variable Shape function Matrix times the geometry shape function matrix
 * @author Marcelo Lucas, Samuel Penna, Roque Pitangueira
 * @since September 2007, last modified September 2007
 * @see Shape, ElementLoad
 */
public abstract class EquivalentNodalValue {

	private Element element;
	protected ElementLoad elmLoad;
	
	/**
	 * @param element The element that contains the prescribed dual value
	 * @param load The dual value prescribed in the element
	 */
	public EquivalentNodalValue(Element element, ElementLoad load) {
		this.element = element;
		this.elmLoad = load;
	}
	
	/**
	 * Obtains the equivalente nodal values based on the integration of the state variable Shape function Matrix times the geometry shape function matrix
	 * @return A matrix with the Equivalente Nodal value per row.
	 */
	public IVector getEquivalentNodalValues() {

		//PointLoad pf;
		int nNos = this.elmLoad.getPointLoadsList().size();
		double L;
		//IVector gs;
		int ngdl = this.elmLoad.getPointLoadsList().get(0).getSize();
		IMatrix ftip = new IMatrix(nNos,ngdl);
		ftip.setZero();
		IMatrix ft = new IMatrix(nNos,ngdl);
		ft.setZero();

		IMatrix integrationPointsNaturalCoords = ((NaturalCoordsShape)this.elmLoad.getShape()).getIntegrationPointsNaturalCoords(); 
		IVector integrationPointsWeights = ((NaturalCoordsShape)this.elmLoad.getShape()).getIntegrationPointsWeights(); 

		for(int c = 0; c <integrationPointsNaturalCoords.getNumCol();c++){
			double[] naturalCoords = integrationPointsNaturalCoords.getColumn(c).toDoubleArray();

			double [] rst = getParentElementNaturalCoords(naturalCoords);
			IMatrix N = this.getStateVariableMatrix(rst);
			
			IVector load = this.getLoadVector(naturalCoords);
			L = this.getTransformationFactor(naturalCoords);
			
			N.transpose();
			IVector feq =  N.mul(load);
			feq.scale(integrationPointsWeights.getElement(c)*(L));
			
//			
//			gs = (this.elmLoad.getShape()).getShapeFunction(naturalCoords,null);
//			ft = N;
//			for(int i = 0; i < ngdl; i++) // for all degrees of freedom (DOF)
//			{
//				IVector tNi = new IVector(nNos);//for each DOF, stores the values of  all point loads
//				IVector fti = new IVector(gs);//stores N into fti
//
//				ListIterator<PointLoad> pfs = this.elmLoad.getPointLoadsList().listIterator();
//				int k = 0;
//				while(pfs.hasNext())
//				{
//					pf = pfs.next();
//					tNi.setElement(k, ((pf.getLoads()).getDoublePointValue(i)));// for all point loads, puts in k position of tNi the values associated with DOF i
//					k++;
//				}
//				double nTNi = gs.dot(tNi);//dot product n*tNi
//				fti.scale(((nTNi)*(integrationPointsWeights.getElement(c))*(L)));// (fti = n) * nTNi * Gauss point weight * L
//				ftip.setColumn(i, fti);//each column of ftip represents the contribution of DOF i of one  Gauss point
//			}
//			//each line of ft represents a pointLoad
//			ft.add(ftip);//adds the contribution of each Gauss point
		}

		return null;
	}

	/** 
	 * Returns the transformation factor to the natural system and cartesian system.
	 * @param ip The IntegrationPoint that will be used for the calculation of transformation factor.
	 * @return The transformation factor to the natural system and cartesian system.
	 */
	protected abstract double getTransformationFactor(double[] naturalCoords);

	/**
	 * The method returns the element loads of this parametric equivalent node value.
	 * @return The list of element loads of this parametric equivalent node value.
	 */
	public ElementLoad getElmLoad() {
		return elmLoad;
	}

	/**
	 * @param elmLoads The array of nodal points values to set.
	 */
	public void setElmLoad(ElementLoad elmLoad) {
		this.elmLoad = elmLoad;
	}

	private double[] getParentElementNaturalCoords(double[] naturalCoords){
		double x, y, z;
		PointLoad pf;
		IVector n = new IVector(this.elmLoad.getPointLoadsList().size());
		IVector xp = new IVector(this.elmLoad.getPointLoadsList().size());
		IVector yp = new IVector(this.elmLoad.getPointLoadsList().size());
		IVector zp = new IVector(this.elmLoad.getPointLoadsList().size());

		n.zero();
		n = (this.elmLoad.getShape()).getShapeFunction(naturalCoords, null);
		ListIterator<PointLoad> pfs = this.elmLoad.getPointLoadsList().listIterator();
		int i = 0;
		while(pfs.hasNext())
		{
			pf = pfs.next();
			xp.setElement(i, ((pf.getCoord()).x));
			yp.setElement(i, ((pf.getCoord()).y));
			zp.setElement(i, ((pf.getCoord()).z));
			i++;
		}
		x = n.dot(xp);
		y = n.dot(yp);
		z = n.dot(zp);
		
		return this.element.getNaturalCoords(new IPoint3d(x, y, z)).getCoords();
	}
	
	private IMatrix getStateVariableMatrix(double[] naturalCoords){
		IMatrix cN = null;
		IMatrix localDerivates = this.element.getShape().getDerivedShapeFunction(naturalCoords, cN);
		IVector shape = this.element.getShape().getShapeFunction(naturalCoords, cN);
		IMatrix N = this.element.getAnalysisModel().getStateVariableOperator(localDerivates, shape, cN);
		return N;	
	}
	
	private IVector getLoadVector(double[] naturalCoords){
		
		return null;	
	}
}