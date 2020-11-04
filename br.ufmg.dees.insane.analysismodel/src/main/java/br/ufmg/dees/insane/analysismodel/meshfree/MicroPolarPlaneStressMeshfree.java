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

package br.ufmg.dees.insane.analysismodel.meshfree;

import br.ufmg.dees.insane.analysismodel.MicroPolarPlaneStress;
import br.ufmg.dees.insane.util.geometricproperties.GeometricProperties;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * The class {@link MicroPolarPlaneStressMeshfree} represents a micropolar plane 
 * stress analysis model for meshfree methods. 
 * @author Lapo Gori
 * @since january 2018
 *
 */
public class MicroPolarPlaneStressMeshfree extends MicroPolarPlaneStress {

  private static final long serialVersionUID = 1L;

  @Override
  public String getLabel() {
    return "MicroPolarPlaneStressMeshfree";
  }
  
  @Override
  public IMatrix getMeshfreeInternalVariablesOperator(IMatrix shape, IMatrix coords) {
    
    IMatrix b = new IMatrix(6, (3 * shape.getNumCol()));
    for (int i = 0; i < shape.getNumCol(); i++) {
      double sf = shape.getElement(0, i);
      double sfX = shape.getElement(1, i);
      double sfY = shape.getElement(2, i);
      
      b.setElement(0, (3 * i), sfX);
      b.setElement(1, ((3 * i) + 1), sfX);
      b.setElement(1, ((3 * i) + 2), -sf);
      b.setElement(2, (3 * i), sfY);
      b.setElement(2, ((3 * i) + 2), sf);
      b.setElement(3, ((3 * i) + 1), sfY);
      b.setElement(4, ((3 * i) + 2), sfX);
      b.setElement(5, ((3 * i) + 2), sfY);
    }
    return b;
  }
  

  @Override
  public IMatrix getSmoothedInternalVariablesOperator(IMatrix shapes, IMatrix smoothedShapes, IMatrix coords) {
    IMatrix b = new IMatrix(6, 3 * shapes.getNumCol());
    
    for (int i = 0; i < shapes.getNumCol(); i++) {
      double shape = shapes.getElement(0, i);
      double smoothShapeX = smoothedShapes.getElement(0, i);
      double smoothShapeY = smoothedShapes.getElement(1, i);
      
      b.setElement(0, (3 * i), smoothShapeX);
      b.setElement(1, ((3 * i) + 1), smoothShapeX);
      b.setElement(1, ((3 * i) + 2), -shape);
      b.setElement(2, (3 * i), smoothShapeY);
      b.setElement(2, ((3 * i) + 2), shape);
      b.setElement(3, ((3 * i) + 1), smoothShapeY);
      b.setElement(4, ((3 * i) + 2), smoothShapeX);
      b.setElement(5, ((3 * i) + 2), smoothShapeY);
    }
    
    return b;
  }
  
  @Override
  public IMatrix getSmoothedInternalVariablesOperator(IMatrix shapes, IMatrix smoothedShapes, IMatrix coords, 
		  IVector nodalFieldVariables) {
    return this.getSmoothedInternalVariablesOperator(shapes, smoothedShapes, coords);
  }
  
  @Override
  public double getMeshfreeIntegrationFactor(IMatrix shape, IMatrix cartesianNodalCoordsMatrix,
      GeometricProperties gps) {
    return (gps.getThickness());
  }
}
