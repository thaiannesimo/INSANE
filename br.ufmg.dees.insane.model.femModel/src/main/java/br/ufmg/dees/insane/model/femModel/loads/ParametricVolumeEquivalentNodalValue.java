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

/**
 * A classe to obtain Equivalent Nodal Values associated with the volume distributed values
 * @author Marcelo Lucas & Samuel Penna & Roque Pitangueira
 * @version 1.0
 * @since September 2007, las modifies September 2007
 *
 */public class ParametricVolumeEquivalentNodalValue extends ParametricEquivalentNodalValue{

     public ParametricVolumeEquivalentNodalValue(Shape shape) {
	 this.geometricShape = shape.getVolumeShape();
     }

     /** Return the transformation factor to the natural system and cartesian system.
      *  @param ip The IntegrationPoint that will be used for the calculation of transformation factor.
      *  @return double The transformation factor to the natural system and cartesian system.
      */
     protected double getTransformationFactor(double[] naturalCoords){

	 PointLoad pf;
	 IMatrix dL;
	 IMatrix cN = new IMatrix(this.elmLoad.getPointLoadsList().size(),3);
	 IMatrix jacob = new IMatrix(3,3);
	 cN.setZero();
	 jacob.setZero();

	 ListIterator<PointLoad> pfs = this.elmLoad.getPointLoadsList().listIterator();
	 int i = 0;
	 while(pfs.hasNext())
	 {
	     pf = (PointLoad) pfs.next();
	     cN.setElement(i,0,((pf.getCoord()).x));
	     cN.setElement(i,1,((pf.getCoord()).y));
	     cN.setElement(i,2,((pf.getCoord()).z));
	     i++;
	 }
	 dL = (this.getGeometricShape()).getDerivedShapeFunction(naturalCoords,null);
	 jacob.mul(dL,cN);

	 return (jacob.determinantLU());
     }



 }
