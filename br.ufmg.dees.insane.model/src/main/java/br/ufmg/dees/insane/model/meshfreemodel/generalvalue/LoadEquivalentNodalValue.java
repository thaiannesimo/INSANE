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

package br.ufmg.dees.insane.model.meshfreemodel.generalvalue;

import br.ufmg.dees.insane.model.femmodel.shape.NaturalCoordsShape;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class providing equivalent nodal values at the nodes of a support domain, 
 * associated to a load value prescribed in the integration domain which 
 * the support domain belongs to.
 * 
 * @author Lapo Gori
 * @since may 2017
 *
 */
public class LoadEquivalentNodalValue extends MeshfreeEquivalentNodalValue {
  
  @Override
  public IVector getEquivalentNodalValues() {
    
    IVector feq = new IVector(this.getSd().getNumberOfDegreesOfFreedom());
    
    //The natural coordinates of the integration point
    double[] iPointNaturalCoords = ((NaturalCoordsShape) this.getDomainValue().getShape())
        .getIntegrationPointsNaturalCoords(this.getDomainValue().getIntegrationPoints().size())
        .getColumn(this.getIpCounter()).toDoubleArray();
    
    //The weight of the integration point
    double iPointWeight = ((NaturalCoordsShape) this.getDomainValue().getShape())
        .getIntegrationPointsWeights(this.getDomainValue().getIntegrationPoints().size())
        .getElement(getIpCounter());
    
    //The matrix of shape functions interpolating the load
    IMatrix loadShapeFunctions = 
    
    // TODO Auto-generated method stub
    return null;
  }

}
