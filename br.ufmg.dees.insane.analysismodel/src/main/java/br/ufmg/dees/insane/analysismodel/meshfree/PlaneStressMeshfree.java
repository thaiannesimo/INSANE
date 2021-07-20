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

import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.util.geometricproperties.GeometricProperties;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class representing a plane stress analysis model for meshfree methods.
 * @author Lapo Gori
 * @since june 2017
 *
 */
public class PlaneStressMeshfree extends PlaneStress {

  private static final long serialVersionUID = 1L;

  @Override
  public String getLabel() {
    return "PlaneStressMeshfree";
  }

  @Override
  public IMatrix getMeshfreeInternalVariablesOperator(IMatrix shape, IMatrix coords) {

    // Size
    int columns = shape.getNumCol();
    int rows = shape.getNumRow();

    // Shape functions derivatives
    IMatrix dphi = new IMatrix(rows - 1, columns);
    shape.copySubMatrix(1, 0, rows - 1, columns, 0, 0, dphi);

    // Initialization of the internal variables operator
    IMatrix b = new IMatrix(3, (2 * columns));

    for (int i = 0; i < columns; i++) {
      b.setElement(0, (2 * i), dphi.getElement(0, i));
      b.setElement(1, ((2 * i) + 1), dphi.getElement(1, i));
      b.setElement(2, (2 * i), dphi.getElement(1, i));
      b.setElement(2, ((2 * i) + 1), dphi.getElement(0, i));
    }
    return b;
  }

  // @Override
  // public IMatrix getSmoothedInternalVariablesOperator(IMatrix shape, IMatrix coords, double[] outwardNormal, double smoothingArea) {
  //
  // //Size
  // int columns = shape.getNumCol();
  //
  // //Shape functions
  // IVector phi = new IVector(columns);
  // shape.getRow(0, phi);
  //
  // //Initialization of the internal variables operator
  // IMatrix b = new IMatrix(3, (2 * columns));
  //
  // //Outward normal
  // double nx = outwardNormal[0];
  // double ny = outwardNormal[1];
  //
  // for (int i = 0; i < columns; i++) {
  // b.setElement(0, (2 * i), phi.getElement(i) * nx / smoothingArea);
  // b.setElement(1, ((2 * i) + 1), phi.getElement(i) * ny / smoothingArea);
  // b.setElement(2, (2 * i), phi.getElement(i) * ny / smoothingArea);
  // b.setElement(2, ((2 * i) + 1), phi.getElement(i) * nx / smoothingArea);
  // }
  // return b;
  // }

  @Override
  public IMatrix getSmoothedInternalVariablesOperator(IMatrix shapes, IMatrix smoothedShapes, IMatrix coords) {
    IMatrix b = new IMatrix(3, 2 * smoothedShapes.getNumCol());

    for (int i = 0; i < smoothedShapes.getNumCol(); i++) {
      b.setElement(0, (2 * i), smoothedShapes.getElement(0, i));
      b.setElement(1, ((2 * i) + 1), smoothedShapes.getElement(1, i));
      b.setElement(2, (2 * i), smoothedShapes.getElement(1, i));
      b.setElement(2, ((2 * i) + 1), smoothedShapes.getElement(0, i));
    }

    return b;
  }
  
  @Override
  public IMatrix getSmoothedInternalVariablesOperator(IMatrix shapes, IMatrix smoothedShapes, IMatrix coords, 
		  IVector nodalFieldVariables) {
    return this.getSmoothedInternalVariablesOperator(shapes, smoothedShapes, coords);
  }

  @Override
  public double getMeshfreeIntegrationFactor(IMatrix shape, IMatrix cartesianNodalCoordsMatrix, GeometricProperties gps) {
    return (gps.getThickness());
  }

}
