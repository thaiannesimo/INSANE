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
import br.ufmg.dees.insane.persistence.PersistenceAsXml;
import br.ufmg.dees.insane.solution.SteadyState;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;

import java.io.File;
import java.util.ArrayList;
import java.util.ListIterator;

public abstract class RepresentativeVolumeElement {

  private ArrayList<Node> boundary = new ArrayList<>();
  private FemModel femModel;
  private PersistenceAsXml persistence;
  
  private IVector macroscopicStrainComponents;
  
  /**.
   */
  public RepresentativeVolumeElement(FemModel fm) {
    
    this.femModel = fm;
    this.macroscopicStrainComponents = new IVector(this.getNumberOfStrainComponents());
    
    
    System.out.println("Searching the boundary nodes:");
    this.fillBoundary();
    System.out.println("SUCCESS");
    
    System.out.println("Restraining the boundary nodes:");
    this.restrainBoundaryNodes();
    System.out.println("SUCCESS");

    this.persistence = new PersistenceAsXml();
    this.persistence.init();
    
    //Setting the directory for XML output
    String homeFolder = System.getProperty("user.home");
    String homogenizationFolder = homeFolder + File.separator + "homogenization-results";
    persistence.setPath(homogenizationFolder);
    persistence.setSolution(new SteadyState());

  }

  /**
   * It returns the labels defining the components of the constitutive matrix, 
   * in the form of an ArrayList of String values.
   * @return an ArrayList of String values
   */
  public abstract ArrayList<String> getConstitutiveMatrixLabels();

  /**
   * It returns the number of strain components of the macroscale model.
   * @return an integer value
   */
  public abstract int getNumberOfStrainComponents();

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
   * Method that returns the RVE to its original state.
   */
  public abstract void resetBoundary();
  
  /**
   * Method that verifies if a Node is on the boundary of the RVE.
   * @param n node
   * @return
   */
  public abstract boolean isNodeOnTheBoundary(Node n);

  /**
   * Method that verifies the coordinates of each node of the RVE to select those located
   * at its boundary and store them separately.
   */
  private void fillBoundary() {

    ListIterator<Node> nodes = femModel.getNodesList().listIterator();    
    while (nodes.hasNext()) {
      Node n = nodes.next();
      if (isNodeOnTheBoundary(n)) {
        boundary.add(n);        
      }
    }    
  }

  /**
   * Method that restrains all the degrees of freedom of the nodes on the RVE's boundary.
   */
  private void restrainBoundaryNodes() {

    for (int i = 0; i < boundary.size(); i++) {
      BooleanPointValues bpv = new BooleanPointValues();
      for (int j = 0; j < boundary.get(i).getNumberOfDegreesOfFreedom(); j++) {
        bpv.addPointValue(true);                   
      }
      boundary.get(i).setNodeValues(Node.RESTRAINTS, bpv);
    }   
  }

  public double getLenght() {
    double l = this.getGreaterX() - this.getSmallerX();
    return l;
  }

  public ArrayList<Node> getBoundary() {
    return boundary;
  }

  public void setBoundary(ArrayList<Node> boundary) {
    this.boundary = boundary;
  }

  public FemModel getFemModel() {
    return femModel;
  }

  public abstract IMatrix getConstitutiveMatrix();

  /**.
   * 
   */
  public void writeFemModelToXml(FemModel model, int state) {

    persistence.setFileName("homogenization-state" + state);
    persistence.setModel(model);
    persistence.update(null, null);

  }

  public IVector getMacroscopicStrainComponents() {
    return macroscopicStrainComponents;
  }

  public void setMacroscopicStrainComponents(IVector macroscopicStrainComponents) {
    this.macroscopicStrainComponents = macroscopicStrainComponents;
  }
  
  
   
}
