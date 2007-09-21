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
 * A classe to obtain Equivalent Nodal Values associated with the line distributed values
 * @author Marcelo Lucas & Samuel Penna & Roque Pitangueira
 * @version 1.0
 * @since September 2007, last modifies September 2007
 *
 */public class ParametricLineEquivalentNodalValue extends ParametricEquivalentNodalValue{

     public ParametricLineEquivalentNodalValue(Shape shape) {
	 this.geometricShape = shape.getLineShape();
     }

     /** Return the transformation factor to the natural system and cartesian system.
      *  @param ip The IntegrationPoint that will be used for the calculation of transformation factor.
      *  @return double The transformation factor to the natural system and cartesian system.
      */
     protected double getTransformationFactor(double[] naturalCoords){

	 PointLoad pf;
	 double delX, delY, delZ;
	 IMatrix aux;
	 IVector n = new IVector(this.elmLoad.getPointLoadsList().size());
	 IVector x = new IVector(this.elmLoad.getPointLoadsList().size());
	 IVector y = new IVector(this.elmLoad.getPointLoadsList().size());
	 IVector z = new IVector(this.elmLoad.getPointLoadsList().size());

	 n.zero();
	 aux = (this.getGeometricShape()).getDerivedShapeFunction(naturalCoords, null);
	 aux.getRow(0,n);
	 ListIterator<PointLoad> pfs = this.elmLoad.getPointLoadsList().listIterator();
	 int i = 0;
	 while(pfs.hasNext())
	 {
	     pf = (PointLoad) pfs.next();
	     x.setElement(i, ((pf.getCoord()).x));
	     y.setElement(i, ((pf.getCoord()).y));
	     z.setElement(i, ((pf.getCoord()).z));
	     i++;
	 }
	 delX = (double) n.dot(x);//n x x
	 delY = (double) n.dot(y);//n x y
	 delZ = (double) n.dot(z);//n x z

	 return (Math.sqrt((delX*delX)+(delY*delY)+(delZ*delZ)));
     }

 }
