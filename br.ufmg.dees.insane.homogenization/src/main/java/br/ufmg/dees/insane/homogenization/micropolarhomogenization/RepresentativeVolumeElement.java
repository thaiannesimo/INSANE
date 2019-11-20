/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007 Universidade Federal de Minas Gerais Escola de
 * Engenharia Departamento de Engenharia de Estruturas
 * 
 * Author's email : insane@dees.ufmg.br Author's website :
 * http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or modify it under
 * the terms of the GNU General Public License as published by the Free Software
 * Foundation; either version 2 of the License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS
 * FOR A PARTICULAR PURPOSE. See the GNU General Public License for more
 * details.
 * 
 * You should have received a copy of the GNU General Public License along with
 * this program; if not, write to the Free Software Foundation, Inc., 59 Temple
 * Place - Suite 330, Boston, MA 02111-1307, USA.
 */

package br.ufmg.dees.insane.homogenization.micropolarhomogenization;

import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;

import java.util.ArrayList;

public class RepresentativeVolumeElement {

  private ArrayList<Node> boundary = new ArrayList<>();
  private FemModel femModel;
  
  public RepresentativeVolumeElement(FemModel fm) {
    this.femModel = fm;
  }
  
  /**
   * Method that searches all the nodes in order to determine which one has the smaller X
   * coordinate in all the RVE.
   * @return
   */
  public double getSmallerX() {
    double smallerX = 0.0;

    for (int i = 0; i < femModel.getNumberOfNodes(); i++) {
      Node n = femModel.getNodesList().get(i);
      if (n.getX() < smallerX) {
        smallerX = n.getX();
      }
    }
    return smallerX;
  }


  /**
   * Method that searches all the nodes in order to determine which one has the greater X
   * coordinate in all the RVE.
   * @return
   */
  public double getGreaterX() {
    double greaterX = 0.0;

    for (int i = 0; i < femModel.getNumberOfNodes(); i++) {
      Node n = femModel.getNodesList().get(i);
      if (n.getX() > greaterX) {
        greaterX = n.getX(); 
      }
    }
    return greaterX;
  }
  
 
  /**
   * Method that searches all the nodes in order to determine which one has the smaller Y
   * coordinate in all the RVE.
   * @return
   */
  public double getSmallerY() {
    double smallerY = 0.0;

    for (int i = 0; i < femModel.getNumberOfNodes(); i++) {
      Node n = femModel.getNodesList().get(i);
      if (n.getY() < smallerY) {
        smallerY = n.getY();
      }
    }
    return smallerY;
  }
  
  /**
   * Method that searches all the nodes in order to determine which one has the greater Y
   * coordinate in all the RVE.
   * @return
   */
  public double getGreaterY() {
    double greaterY = 0.0;

    for (int i = 0; i < femModel.getNumberOfNodes(); i++) {
      Node n = femModel.getNodesList().get(i);
      if (n.getY() > greaterY) {
        greaterY = n.getY(); 
      }
    }
    return greaterY;
  }
  
  /**
   * Method that searches all the nodes in order to determine which one has the smaller Z
   * coordinate in all the RVE.
   * @return
   */
  public double getSmallerZ() {
    double smallerZ = 0.0;

    for (int i = 0; i < femModel.getNumberOfNodes(); i++) {
      Node n = femModel.getNodesList().get(i);
      if (n.getZ() < smallerZ) {
        smallerZ = n.getY();
      }
    }
    return smallerZ;
  }
  
  /**
   * Method that searches all the nodes in order to determine which one has the greater Z
   * coordinate in all the RVE.
   * @return
   */
  public double getGreaterZ() {
    double greaterZ = 0.0;

    for (int i = 0; i < femModel.getNumberOfNodes(); i++) {
      Node n = femModel.getNodesList().get(i);
      if (n.getZ() > greaterZ) {
        greaterZ = n.getY(); 
      }
    }
    return greaterZ;
  }
  
  /**
   * Method that verifies if a Node is on the boundary of the RVE.
   * @param n node
   * @return
   */
  public boolean isNodeOnTheBoundary(Node n) {
    
    boolean verifier = false;
    
    if (n.getX() == getSmallerX() || n.getX() == getGreaterX() 
        || n.getY() == getSmallerX() || n.getY() == getGreaterY() 
        || n.getZ() == getGreaterZ() || n.getZ() == getGreaterZ()) {
      
      verifier = true;
   
    }
    return verifier;
    
    
  }
  
  /**
   * Method that verifies the coordinates of each node of the RVE to select those located
   * at its boundary and store them separately.
   */
  public void fillBoundary() {
    for (int i = 0; i < femModel.getNumberOfNodes(); i++) {
      Node n = femModel.getNodesList().get(i);
      
      if (isNodeOnTheBoundary(n)) {
        
        boundary.add(n);        
      }     
    }
  }
  
  /**
   * Method that restrains all the degrees of freedom of the nodes on the RVE's boundary.
   */
  public void restrainBoundaryNodes() {
    
    BooleanPointValues bpv = new BooleanPointValues();
    for (int i = 0; i < boundary.size(); i++) {
      for (int j = 0; j < boundary.get(j).getNumberOfDegreesOfFreedom(); j++) {
        
                
      }
    }
    //boundary.get(i).setNodeValues(Node.RESTRAINTS, bpv);
  }
  
  /**
   * Method that sets the displacements on the contour of the RVE to represent a state
   * of macroscopic strain E11 constant and equal to 1.
   */
  public void assignConstantE11State() {
    for (int i = 0; i < boundary.size(); i++) {
      Node n = boundary.get(i);
      n.setNodeValues(Node.PRE_STATE_VARIABLE, n.getX());         
    }
    
  }

  public ArrayList<Node> getBoundary() {
    return boundary;
  }

  public void setBoundary(ArrayList<Node> boundary) {
    this.boundary = boundary;
  } 
  
  
  
}
