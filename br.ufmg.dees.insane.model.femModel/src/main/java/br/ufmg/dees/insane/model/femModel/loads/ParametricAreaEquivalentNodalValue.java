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
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.IVector;

/**
 * A classe to obtain Equivalent Nodal Values associated with the area distributed values
 * @author Marcelo Lucas & Samuel Penna & Roque Pitangueira
 * @version 1.0
 * @since September 2007, las modifies September 2007
 *
 */
public class ParametricAreaEquivalentNodalValue extends ParametricEquivalentNodalValue{

	/**
	 * The constructor
	 * @param shape The shape function associated with the State Variable
	 */
	public ParametricAreaEquivalentNodalValue(Shape shape) {
		this.geometricShape = shape.getAreaShape();
		this.stateVariableShape = shape;
	}

	/** Return the transformation factor to the natural system and cartesian system.
	 *  @param ip The IntegrationPoint that will be used for the calculation of transformation factor.
	 *  @return double The transformation factor to the natural system and cartesian system.
	 */
	protected double getTransformationFactor(double[] naturalCoords){
		
		PointLoad pf;
		IMatrix n;
		IPoint3d a = new IPoint3d();
		IPoint3d b = new IPoint3d();
		IPoint3d aVecB = new IPoint3d();
		IVector vectorX = new IVector(this.elmLoad.getPointLoadsList().size());
		IVector vectorY = new IVector(this.elmLoad.getPointLoadsList().size());
		IVector vectorZ = new IVector(this.elmLoad.getPointLoadsList().size());
		IVector nXi = new IVector(this.elmLoad.getPointLoadsList().size());
		IVector nEta = new IVector(this.elmLoad.getPointLoadsList().size());
		
		ListIterator<PointLoad> pfs = this.elmLoad.getPointLoadsList().listIterator();
		int i = 0;
		while(pfs.hasNext())
		{
			pf = (PointLoad) pfs.next();
			vectorX.setElement(i,((pf.getCoord()).x));
			vectorY.setElement(i,((pf.getCoord()).y));
			vectorZ.setElement(i,((pf.getCoord()).z));
			i++;
		}
		n = (this.getGeometricShape()).getDerivedShapeFunction(naturalCoords, null);
		n.getRow(0,nXi);
		n.getRow(1,nEta);
		a.x = nXi.dot(vectorX);
		a.y = nXi.dot(vectorY);
		a.z = nXi.dot(vectorZ);
		b.x = nEta.dot(vectorX);
		b.y = nEta.dot(vectorY);
		b.z = nEta.dot(vectorZ);
		
		aVecB.x = (a.y*b.z)-(a.z*b.y);
		aVecB.y = (a.z*b.x)-(a.x*b.z);
		aVecB.z = (a.x*b.y)-(a.y*b.x);
		
		return (Math.sqrt((aVecB.x*aVecB.x)+(aVecB.y*aVecB.y)+(aVecB.z*aVecB.z)));
	}
	
}
