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

package br.ufmg.dees.insane.model.discretevalues.meshfreeequivalentvalues;

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.discretevalues.DiscreteFieldValue;
import br.ufmg.dees.insane.model.femmodel.shape.NaturalCoordsShape;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class providing equivalent nodal values at the nodes of a support domain, 
 * associated to a field load prescribed in the integration domain which 
 * the support domain belongs to.
 * 
 * @author Lapo Gori
 * @since may 2017
 *
 */
public class FieldLoadEquivalentNodalValue extends MeshfreeEquivalentNodalValue {
  
  @Override
  public IVector getEquivalentNodalValues() {
    
    IVector feq = new IVector(this.getSd().getNumberOfDegreesOfFreedom());
    
    //The natural coordinates of the integration point
    double[] iPointNaturalCoords = ((NaturalCoordsShape) ((DiscreteFieldValue) this.getDomainValue()).getIntCell().getShape())
        .getIntegrationPointsNaturalCoords(this.getDomainValue().getIntegrationPoints().size())
        .getColumn(this.getIpCounter()).toDoubleArray();
    
    //The weight of the integration point
    double iPointWeight = ((NaturalCoordsShape) ((DiscreteFieldValue) this.getDomainValue()).getIntCell().getShape())
        .getIntegrationPointsWeights(this.getDomainValue().getIntegrationPoints().size())
        .getElement(this.getIpCounter());
    
    //Shape functions of the load
    IVector loadShapeFunctions = ((DiscreteFieldValue) this.getDomainValue()).getIntCell().getShape()
        .getShapeFunction(iPointNaturalCoords, null);
    IMatrix loadShapeFunctionsDer = ((DiscreteFieldValue) this.getDomainValue()).getIntCell().getShape()
        .getDerivedShapeFunction(iPointNaturalCoords, null);
    
    //The matrix of shape functions interpolating the load
    IMatrix loadInterpolator = ((DiscreteFieldValue) this.getDomainValue()).getIntCell().getAnalysisModel()
        .getStateVariablesOperator(loadShapeFunctionsDer, loadShapeFunctions, null);
    
    //The vector of domain values
    IVector domValues = this.getDomainValue().getValuesVector();
    
    //The Jacobian transformation
    double jac = ((DiscreteFieldValue) this.getDomainValue()).getIntCell().getJacobianTransformation(this.getSd().getDegeneration());
    
    //The support domain shape functions matrix
    IMatrix shape = (IMatrix) this.getSd().getDegeneration().getMeshFreeValues().get(Degeneration.MESHFREE_SHAPE_FUNCTIONS);
    IMatrix n = this.getSd().getAnalysisModel().getMeshfreeStateVariablesOperator(shape, null);
    IMatrix nT = n.transpose3();
    
    feq = nT.mul(loadInterpolator.mul(domValues));
    feq.scale(iPointWeight * jac); 
    
    return feq;
  }

}
