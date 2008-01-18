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
package br.ufmg.dees.insane.model.femModel.load;

import java.util.ListIterator;

import br.ufmg.dees.insane.analysisModel.Axisymmetric;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.shape.NaturalCoordsShape;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.IVector;

/**
 * A class to obtain the equivalente nodal values associated with a dual value prescribed in an element.
 * @author Samuel Penna, Roque Pitangueira
 * @since October 2007, last modified October 2007
 * @see Element, ElementLoad
 */
public abstract class EquivalentNodalValue {

	private Element element;
	private ElementLoad elmLoad;

	/**
	 * The Constructor.
	 * @param element The element that contains the prescribed dual value
	 * @param load The dual value prescribed in the element
	 */
	public EquivalentNodalValue(Element element, ElementLoad load) {
		this.element = element;
		this.elmLoad = load;
	}

	/**
	 * Obtains the equivalente nodal values based on the integration of the state variable
	 * shape function matrix times the prescribed dual value vector.
	 * @return A vector with the Equivalente Nodal value
	 */
	public IVector getEquivalentNodalValues() {

		//int ngdl = this.element.getIncidence().get(0).getNumberOfDegreesOfFreedom();
		//int nNos = this.element.getIncidence().size();

		IVector feq = new IVector(this.element.getNumberOfDegreesOfFreedom());
		feq.zero();

		IMatrix integrationPointsNaturalCoords = ((NaturalCoordsShape) this.elmLoad.getShape()).getIntegrationPointsNaturalCoords(); 
		IVector integrationPointsWeights = ((NaturalCoordsShape) this.elmLoad.getShape()).getIntegrationPointsWeights(); 

		for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
			double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

			double [] rst = getParentElementNaturalCoords(naturalCoords); //natural coordinates in the parent element system

			IMatrix n = this.getStateVariableFunctionMatrix(rst);

			IVector load = this.getLoadVector(naturalCoords); //Load vector as an interpolation of the load function 

			double j = this.getTransformationFactor(naturalCoords); //The transformation factor between global and load natural system
			if (element.getAnalysisModel() instanceof Axisymmetric) {
				j *= this.getAxisymmetricFactor(naturalCoords);
			}
			n.transpose();
			IVector feqi =  n.mul(load);
			feqi.scale(integrationPointsWeights.getElement(i) * (j));

			feq.add(feqi); //adds the contribution of each Gauss point
		}
		return feq;
	}

	/**
	 * Returns the transformation factor to the natural system and cartesian system.
	 * @param naturalCoords The natural coordinates of the a point
	 * @return the transformation factor to the natural system and cartesian system.
	 */
	protected  double getTransformationFactor(double[] naturalCoords) {
		return 1.0;
	}
	
	/**
	 * Mounts the state variable function matrix.
	 * @param naturalCoords The natural coordinates of the a point
	 * @return the state variable function matrix
	 */
	protected IMatrix getStateVariableFunctionMatrix(double[] naturalCoords) {
		IMatrix cN = null;
		IMatrix localDerivates = this.element.getShape().getDerivedShapeFunction(naturalCoords, cN);
		IVector shape = this.element.getShape().getShapeFunction(naturalCoords, cN);
		IMatrix n = this.element.getAnalysisModel().getStateVariablesOperator(localDerivates, shape, cN);
		return n;	
	}
	
	/**
	 * 
	 * @param naturalCoords natural coords
	 * @return axisymetric factor
	 */
	private double getAxisymmetricFactor(double[] naturalCoords) {
		int nLoads = this.elmLoad.getPointLoadsList().size();
		IVector vectorX = new IVector(nLoads);
		PointLoad pf;
		ListIterator<PointLoad> pointforces = this.elmLoad.getPointLoadsList().listIterator();
		int a = 0;
		while (pointforces.hasNext()) {
			pf = pointforces.next();
			vectorX.setElement(a, pf.getCoord().getX());
			a++;
		}
		
		IVector n = this.elmLoad.getShape().getShapeFunction(naturalCoords, null);
		double x = n.dot(vectorX);
		return x;
	}

	/**
	 * Mounts the dual variable vector using an interpolation function. 
	 * @param naturalCoords The natural coordinates of the a point
	 * @return the dual variable vector using an interpolation function
	 */ 
	private IVector getLoadVector(double[] naturalCoords) {
		IVector loadFunction  = (this.elmLoad.getShape()).getShapeFunction(naturalCoords, null);
		int nloads = loadFunction.getSize();

		int ngdl = this.element.getIncidence().get(0).getNumberOfDegreesOfFreedom();
		IVector t = new IVector(ngdl);
		for (int i = 0; i < ngdl; i++) { // for all degrees of freedom (DOF)
			IVector tnodal = new IVector(nloads); //for each DOF, stores the values of  all point loads
			ListIterator<PointLoad> pfs = this.elmLoad.getPointLoadsList().listIterator();
			int k = 0;
			while (pfs.hasNext()) {
				PointLoad pf; pf = pfs.next();
				tnodal.setElement(k, ((pf.getLoads()).getDoublePointValue(i))); // for all point loads, puts in k position of tNi the values associated with DOF i
				k++;
			}
			double ti = loadFunction.dot(tnodal);
			t.setElement(i, ti);
		}
		return t;	
	}
	
	/**
	 * Obtains the natural coordinates of a point in the parent element system. 
	 * @param naturalCoords The natural coordinates of the a point
	 * @return the natural coordinates of a point in the parent element system
	 */
	private double[] getParentElementNaturalCoords(double[] naturalCoords) {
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
		while (pfs.hasNext()) {
			pf = pfs.next();
			xp.setElement(i, ((pf.getCoord()).getX()));
			yp.setElement(i, ((pf.getCoord()).getY()));
			zp.setElement(i, ((pf.getCoord()).getZ()));
			i++;
		}
		x = n.dot(xp);
		y = n.dot(yp);
		z = n.dot(zp);

		return this.element.getNaturalCoords(new IPoint3d(x, y, z)).getCoords();
	}

	/**
	 * @return the element
	 */
	public Element getElement() {
		return element;
	}

	/**
	 * @param element the element to set
	 */
	public void setElement(Element element) {
		this.element = element;
	}

	/**
	 * @return the elmLoad
	 */
	public ElementLoad getElmLoad() {
		return elmLoad;
	}

	/**
	 * @param elmLoad the elmLoad to set
	 */
	public void setElmLoad(ElementLoad elmLoad) {
		this.elmLoad = elmLoad;
	}

}
