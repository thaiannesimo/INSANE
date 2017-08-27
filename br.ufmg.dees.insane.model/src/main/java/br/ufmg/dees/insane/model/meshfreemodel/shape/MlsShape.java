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

package br.ufmg.dees.insane.model.meshfreemodel.shape;

import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.weightfunction.WeightFunction;

import java.util.ArrayList;

/**
 * A class representing a Moving Least Square (MLS) shape function.
 * @author Lapo Gori
 * @since august 2017
 *
 */
public class MlsShape extends MeshfreeShape {
  
  /**
   * Empty constructor.
   */
  public MlsShape() {
    super();
  }

  @Override
  public IMatrix getShapeFunction(IPoint3d point, ArrayList<MeshfreeNode> supportNodes) {
    
    //Initialization of the 1-row matrix of shape functions
    IMatrix sf = new IMatrix(1, supportNodes.size()); 

    //Initialization of the vector of shape functions
    IVector aux = new IVector(supportNodes.size());

    //Computing the moment matrix and its inverse
    IMatrix a = this.computeMomentMatrix(supportNodes).inverse();
    
    //Computing the matrix of the weighted polynomial basis
    IMatrix b = this.computeWeightedPolBasis(supportNodes).inverse();

    //The vector containing the basis functions evaluated at the informed point
    IVector p = this.getBasisFunction().getBasisFunctions(point);
    
    return sf;
  }

  @Override
  public IMatrix getShapeFunctionAndDerivative(IPoint3d point, ArrayList<MeshfreeNode> supportNodes) {
    // TODO Auto-generated method stub
    return null;
  }
  
  /**
   * Compute the moment matrix for the informed support nodes.
   * @param supportNodes the support nodes
   * @return the moment matrix
   */
  private IMatrix computeMomentMatrix(ArrayList<MeshfreeNode> supportNodes) {
    // TODO Auto-generated method stub
    return null;
  }
  
  /**
   * Compute the matrix of weighted polynomial basis for the informed support nodes.
   * @param supportNodes the support nodes
   * @return the matrix of weighted polynomial basis
   */
  private IMatrix computeWeightedPolBasis(ArrayList<MeshfreeNode> supportNodes) {
    
  }

}
