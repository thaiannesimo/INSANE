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

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * A class representing an alpha shape function for point interpolation methods (AlphaPIM).
 * @author Felipe Pereira
 * @since may 2021
 *
 */
public class AlphaPimShape extends MeshfreeShape{
  
  /**
   * Construct an empty AlphaPIM shape function.
   */
  public AlphaPimShape() {
  }
  
  @Override
  public IMatrix getShapeFunction(IPoint3d point, ArrayList<MeshfreeNode> supportNodes) {
    //double alpha = 0.651210442076643; // L43------------L32 and L43
    //double alpha = 0.606187649611079; //L42
    //double alpha = 0.606187650950591; //L32 right
    //double alpha = 0.587641117052639; //Exact value for 5NodesL43
    //double alpha = 0.653348978218599; //Exact value for 23NodesL32
    //double alpha = 0.587641117052813; //Exact value for 5NodesL32
    double alpha = 0.529787852355220; //Exact value for 11NodesL32
    //double alpha = 0.9;
    //Array of support nodes for the L2Scheme
    ArrayList<MeshfreeNode> supportNodesL2 = new ArrayList<MeshfreeNode>();
    supportNodesL2.add(supportNodes.get(0));
    supportNodesL2.add(supportNodes.get(1));
    
   //Initialization of the 1-row matrix of shape functions
    IMatrix sf = new IMatrix(1, supportNodes.size());
    
    //Matrix for the shape functions of the L2Scheme
    IMatrix shapeScheme1 = new IMatrix(1,2);
    //Matrix for the shape functions of the LXScheme
    IMatrix shapeScheme2 = new IMatrix(1,supportNodes.size());
    
    //This instance is created according to type of shape function
    //that will be created for each support node scheme.
    PimShape auxPimShape = new PimShape();
    //Getting the basis function of alphaPimShape and transferring it
    //to the PimShape class
    auxPimShape.setBasisFunction(this.getBasisFunction());
    auxPimShape.setLabel(this.getLabel());
    //Constructing the shape functions of the two LSchemes
    //The shapeScheme1 is fixed and refers to the L2Scheme,
    //while the shapeScheme2 is the wider scheme
    shapeScheme1.set(auxPimShape.getShapeFunction(point, supportNodesL2));
    shapeScheme2.set(auxPimShape.getShapeFunction(point, supportNodes));
    
    for(int i = 0; i < supportNodes.size();i++) {
      if(i < 2) {
         sf.setElement(0, i, alpha*shapeScheme1.getElement(0, i) + (1-alpha)*shapeScheme2.getElement(0, i));
    }else {
      sf.setElement(0, i, (1-alpha)*shapeScheme2.getElement(0, i));
    }
   }   
    
    return sf;
  }
  
   @Override
   public IMatrix getShapeFunctionAndDerivative(IPoint3d point, ArrayList<MeshfreeNode> supportNodes) {
    //double alpha = 0.651210442076643; //L32 and L43
    double alpha = 0.606187649611079; //L42
    //Array of support nodes for the L2Scheme
    ArrayList<MeshfreeNode> supportNodesL2 = new ArrayList<MeshfreeNode>();
    supportNodesL2.add(supportNodes.get(0));
    supportNodesL2.add(supportNodes.get(1));
    
   //Initialization of the 1-row matrix of derivative shape functions
    IMatrix dsf = new IMatrix(1, supportNodes.size());
    
    //Matrix for the derivative shape functions of the L2Scheme
    IMatrix shapeScheme1 = new IMatrix(1,2);
    //Matrix for the derivative shape functions of the LXScheme
    IMatrix shapeScheme2 = new IMatrix(1,supportNodes.size());
    
    PimShape auxPimShape = new PimShape();
    //Getting the basis function of alphaPimShape and transferring it
    //to the PimShape class
    auxPimShape.setBasisFunction(this.getBasisFunction());
    auxPimShape.setLabel(this.getLabel());
    //Constructing the derivative shape functions of the two LSchemes
    //The shapeScheme1 is fixed and refers to the L2Scheme,
    //while the shapeScheme2 is the wider scheme
    shapeScheme1.set(auxPimShape.getShapeFunction(point, supportNodesL2));
    shapeScheme2.set(auxPimShape.getShapeFunction(point, supportNodes));
    
    for(int i = 0; i < supportNodes.size();i++) {
      if(i < 2) {
         dsf.setElement(0, i, alpha*shapeScheme1.getElement(0, i) + (1-alpha)*shapeScheme2.getElement(0, i));
    }else {
      dsf.setElement(0, i, (1-alpha)*shapeScheme2.getElement(0, i));
    }
   }   
    return dsf;
  }

}
