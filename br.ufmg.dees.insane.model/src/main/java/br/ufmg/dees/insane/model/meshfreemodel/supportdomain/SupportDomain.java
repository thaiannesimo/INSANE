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

package br.ufmg.dees.insane.model.meshfreemodel.supportdomain;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.meshfreemodel.generalvalue.DomainValue;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCell;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.model.mfreemodel.shape.MfreeShape;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

/**
 * A class representing a support domain (SD) for a meshfree model. A 
 * SD refers to a specific integration point. The main characteristic 
 * of a SD is to contain a set of nodes; a node belong to the SD if the 
 * integration point associated to the SD itself is contained in the 
 * influence domain of the node. 
 * 
 * @author Lapo Gori
 * @since february 2017
 *
 */
public class SupportDomain implements Serializable {
  
  private static final long serialVersionUID = 1L;

  /**
   * The label of this support domain.
   */
  private String label;
  
  /**
   * The degeneration which this support domain 
   * is associated to.
   */
  private Degeneration degeneration;
  
  /**
   * The nodes contained in this support domain. 
   */
  private ArrayList<MeshfreeNode> nodesList = new ArrayList<MeshfreeNode>();
  
  /**
   * The analysis model of this support domain.
   */
  private AnalysisModel analysisModel;
  
  /**
   * The global analysis model of this support domain.
   */
  private AnalysisModel globalAnalysisModel;
  
  /**
   * The problem driver of this support domain.
   */
  private ProblemDriver problemDriver;
  
  /**
   * The constitutive model of this support domain.
   */
  private ConstitutiveModel constitutiveModel;
  
  /**
   * The shape function of this support domain.
   */
  private MfreeShape shape;

//  /**
//   * The integration cell which this support domain is 
//   * associated to.
//   */
//  private IntegrationCell integrationCell;
//  
//  /**
//   * The domain value which this support domain is associated 
//   * to. This is used only when the support domain is associated to 
//   */
//  private DomainValue domainValue;

  /**
   * Returns the label of this support domain.
   * @return the label
   */
  public String getLabel() {
    return label;
  }

  /**
   * Set the label of this support domain.
   * @param label the label to set
   */
  public void setLabel(String label) {
    this.label = label;
  }

  /**
   * Returns the degeneration of this support domain.
   * @return the degeneration
   */
  public Degeneration getDegeneration() {
    return degeneration;
  }

  /**
   * Set the degeneration of this support domain.
   * @param degeneration the degeneration to set
   */
  public void setDegeneration(Degeneration degeneration) {
    this.degeneration = degeneration;
  }

  /**
   * Returns the nodes list of this support domain.
   * @return the nodesList
   */
  public ArrayList<MeshfreeNode> getNodesList() {
    return nodesList;
  }

  /**
   * Set the nodes list of this support domain.
   * @param nodesList the nodesList to set
   */
  public void setNodesList(ArrayList<MeshfreeNode> nodesList) {
    this.nodesList = nodesList;
  }
  
  /**
   * Add a node to the nodes list of this support domain.
   * @param node the node to be added
   */
  public void addNode(MeshfreeNode node) {
    this.nodesList.add(node);
  }

  /**
   * Returns the analysis model of this support domain.
   * @return the analysisModel
   */
  public AnalysisModel getAnalysisModel() {
    return analysisModel;
  }

  /**
   * Set the analysis model of this support domain.
   * @param analysisModel the analysisModel to set
   */
  public void setAnalysisModel(AnalysisModel analysisModel) {
    this.analysisModel = analysisModel;
  }

  /**
   * Returns the global analysis model of this support domain.
   * @return the globalAnalysisModel
   */
  public AnalysisModel getGlobalAnalysisModel() {
    return globalAnalysisModel;
  }

  /**
   * Set the global analysis model of this support domain.
   * @param globalAnalysisModel the globalAnalysisModel to set
   */
  public void setGlobalAnalysisModel(AnalysisModel globalAnalysisModel) {
    this.globalAnalysisModel = globalAnalysisModel;
  }

  /**
   * Returns the problem driver of this support domain.
   * @return the problemDriver
   */
  public ProblemDriver getProblemDriver() {
    return problemDriver;
  }

  /**
   * Set the problem driver of this support domain.
   * @param problemDriver the problemDriver to set
   */
  public void setProblemDriver(ProblemDriver problemDriver) {
    this.problemDriver = problemDriver;
  }

  /**
   * Returns the constitutive model of this support domain.
   * @return the constitutiveModel
   */
  public ConstitutiveModel getConstitutiveModel() {
    return constitutiveModel;
  }

  /**
   * Set the problem driver of this support domain.
   * @param constitutiveModel the constitutiveModel to set
   */
  public void setConstitutiveModel(ConstitutiveModel constitutiveModel) {
    this.constitutiveModel = constitutiveModel;
  }

  /**
   * Returns the shape function of this support domain.
   * @return the shape
   */
  public MfreeShape getShape() {
    return shape;
  }

  /**
   * Set the shape function of this support domain.
   * @param shape the shape to set
   */
  public void setShape(MfreeShape shape) {
    this.shape = shape;
  }

//  /**
//   * Returns the integration cell which this support domain 
//   * is associated to.
//   * @return the integration cell to which this support domain is associated to
//   */
//  public IntegrationCell getIntegrationCell() {
//    return integrationCell;
//  }
//
//  /**
//   * Set the integration cell which this support domain is associated to.
//   * @param intCell the integration cell to set
//   */
//  public void setIntegrationCell(IntegrationCell intCell) {
//    this.integrationCell = intCell;
//  }

  /**
   * Returns the number of degrees of freedom of this support domain.
   * @return the number of degrees of freedom
   */
  public int getNumberOfDegreesOfFreedom() {
    
    int nDofs = this.getAnalysisModel().getNumberOfDof(this.getNodesList().size());
    
    return nDofs;
  }

  /**
   * Returns the stiffness matrix of this support domain in the 
   * global coordinates system.
   * @return the stiffness matrix of this support domain in the global coordinates system
   * @throws Exception an exception can be thrown
   */
  public IMatrix getC() throws Exception {
    return this.getProblemDriver().getC(this, (IntegrationCell) this.getDegeneration()
        .getMeshFreeValues().get(Degeneration.INTEGRATION_CELL));
  }
  
  /**
   * Returns the vector of equivalent nodal forces of this 
   * support domain in the global coordinates system for the 
   * informed domain value.
   * @param domainValue the domain value which the equivalent nodal forces vector must be evaluated for
   * @param ipCounter an index defining the integration point of the domain value that is being considered
   * @return the vector of equivalent nodal forces
   */
  public IVector getE(DomainValue domainValue, int ipCounter) {
    return this.getProblemDriver().getE(this, domainValue, ipCounter);
  }
  
  /**
   * Init this support domain.
   */
  public void init() {
    
    this.setDofLabels();
//    this.setElementGlobalIndexes();
//    this.setProblemDriver();
    
  }

  /**
   * Set the DOFs labels for the node of this support domain.
   */
  private void setDofLabels() {
    ArrayList<StringPointValues> nodalDOFlabels = this.getAnalysisModel().getDofLabels(this.getNodesList().size());
    //Loop over the nodes
    ListIterator<MeshfreeNode> nodes = this.getNodesList().listIterator();
    int i = 0;
    StringPointValues oldDOFs = new StringPointValues();
    StringPointValues newDOFs = new StringPointValues();
    while (nodes.hasNext()) {
      MeshfreeNode node = nodes.next();
      newDOFs = nodalDOFlabels.get(i);
      node.setDofLabels(newDOFs);
      if (node.getNodeValues(Node.DOF_LABELS) == null) {
        this.getNode(i).init(newDOFs);
      } else {
        oldDOFs = (StringPointValues) node.getNodeValues(Node.DOF_LABELS);
        if (newDOFs.getSize() > oldDOFs.getSize()) {
          this.getNode(i).init(newDOFs);
        }
      }
      i++;
    }
    }

  /**
   * Returns the node in the specified position of the nodes list.
   * @param i the position of the node in the list
   * @return the node in the specified position
   */
  private Node getNode(int i) {
    return this.nodesList.get(i);
  }

  /**
   * Returns the local cartesian nodal coordinates of the nodes of this 
   * support domain.
   * @return a matrix containing the cartesian coordinatesof the nodes of this support domain
   */
  public IMatrix getLocalCartesianNodalCoordsMatrix() {
    return this.getAnalysisModel().getLocalCartesianNodalCoordsMatrix(this.getGlobalCartesianNodalCoordsMatrix());
  }

  /**
   * Returns the global cartesian nodal coordinates of the nodes of this 
   * support domain.
   * @return a matrix containing the global cartesian coordinates of the nodes of this support domain
   */
  private IMatrix getGlobalCartesianNodalCoordsMatrix() {
    IMatrix cN = new IMatrix(this.getNodesList().size(), this.getAnalysisModel().getDominion());
    ListIterator<MeshfreeNode> nds = this.getNodesList().listIterator();
    int position = 0;
    while (nds.hasNext()) {
      Node node = nds.next();
      for (int i = 0; i < this.getAnalysisModel().getDominion(); i++) {
        cN.setElement((position), i, node.getCoords()[i]);
      }
      position++;
    }
    return (cN);
  }
    
}
