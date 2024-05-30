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

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.discretevalues.DiscreteDomainValue;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCell;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.ListIterator;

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
   * Returns the secant stiffness matrix of this support domain in the 
   * global coordinates system.
   * @return the secant stiffness matrix of this support domain in the global coordinates system
   * @throws Exception an exception can be thrown
   */
  public IMatrix getTotalC() throws Exception {
    return this.getProblemDriver().getTotalC(this, (IntegrationCell) this.getDegeneration()
        .getMeshFreeValues().get(Degeneration.INTEGRATION_CELL));
  }
  
  /**
   * Returns the tangent stiffness matrix of this support domain in the 
   * global coordinates system.
   * @return the tangent stiffness matrix of this support domain in the global coordinates system
   * @throws Exception an exception can be thrown
   */
  public IMatrix getIncrementalC() throws Exception {
    return this.getProblemDriver().getIncrementalC(this, (IntegrationCell) this.getDegeneration()
        .getMeshFreeValues().get(Degeneration.INTEGRATION_CELL));
  }
  
  /**
   * Returns the vector of internal force of this support domain.
   * @return vector of internal forces
   * @throws Exception exception
   */
  public IVector getF() throws Exception {
    IVector f = this.getProblemDriver().getF(this, (IntegrationCell) this.degeneration.getMeshFreeValues().get(Degeneration.INTEGRATION_CELL));
    return f;
  }

  /**
   * Returns the vector of equivalent nodal forces of this 
   * support domain in the global coordinates system for the 
   * informed domain value.
   * @param domainValue the domain value which the equivalent nodal forces vector must be evaluated for
   * @param ipCounter an index defining the integration point of the domain value that is being considered
   * @return the vector of equivalent nodal forces
   */
  public IVector getE(DiscreteDomainValue domainValue, int ipCounter) {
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
	  ArrayList<StringPointValues> nodalDoflabels = 
			  this.getAnalysisModel().getDofLabels(this.getNodesList().size());

	  int nodeCounter = 0;
	  for (MeshfreeNode node : this.getNodesList()) {
		  StringPointValues dofsFromAnalysisModel = nodalDoflabels.get(nodeCounter);

		  if (node.getNodeValues(Node.DOF_LABELS) == null) {
			  node.setDofLabels(dofsFromAnalysisModel);
			  node.init(dofsFromAnalysisModel);
		  } else {
			  StringPointValues currentDofs = (StringPointValues) node.getNodeValues(Node.DOF_LABELS);
			  if (dofsFromAnalysisModel.getSize() > currentDofs.getSize()) {
				  node.setDofLabels(dofsFromAnalysisModel);
				  node.init(dofsFromAnalysisModel);
			  } else {
				  node.setDofLabels(currentDofs);
			  }
		  }
		  nodeCounter++;
	  }

	  //    //Loop over the nodes
	  //    ListIterator<MeshfreeNode> nodes = this.getNodesList().listIterator();
	  //    int i = 0;
	  //    StringPointValues oldDofs = new StringPointValues();
	  //    StringPointValues newDofs = new StringPointValues();
	  //    while (nodes.hasNext()) {
	  //      MeshfreeNode node = nodes.next();
	  //      newDofs = nodalDoflabels.get(i);
	  //      node.setDofLabels(newDofs);
	  //      if (node.getNodeValues(Node.DOF_LABELS) == null) {
	  //        this.getNode(i).init(newDofs);
	  //      } else {
	  //        oldDofs = (StringPointValues) node.getNodeValues(Node.DOF_LABELS);
	  //        if (newDofs.getSize() > oldDofs.getSize()) {
	  //          this.getNode(i).init(newDofs);
	  //        }
	  //      }
	  //      i++;
	  //    }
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
  
  /**
   * Returns a vector containing the state variables at the nodes of this 
   * support domain.
   * @return a vector of state variables.
   */
  public IVector getStateVariables() {
    //Initialization of the vector of state variables
    IVector stateVar = new IVector(this.getNumberOfDegreesOfFreedom());
    
    //A counter
    int counter = 0;
    
    //Loop over the nodes of this support domain
    ListIterator<MeshfreeNode> nodes = this.nodesList.listIterator();
    while (nodes.hasNext()) {
      //The current node
      MeshfreeNode node = nodes.next();
      
      //The state variables of this node
      ListIterator<Double> stateVariables = node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue().listIterator();
      while (stateVariables.hasNext()) {
        //The current state variable
        double sv = stateVariables.next();
        //Setting this state variable into the vector of state variables
        stateVar.setElement(counter, sv);
        //Updating the counter
        counter++;
      }
      
    } //End loop over the nodes
    
    return stateVar;
  }

  /**
   * Returns a vector containing the dual internal variables evaluated at the 
   * degeneration associated to this support domain.
   * @return a vector of dual internal variables
   * @throws Exception exception
   */
  public IVector getDegenerationDualInternalVariables() throws Exception {
    return this.degeneration.mountDualInternalVariableVector(this.getPointInternalVariables());
  }
  
  /**
   * Returns a vector contained the internal variables evaluated at the 
   * degeneration associated to this support domain.
   * @return a vector of internal variables
   */
  public IVector getPointInternalVariables() {
    
    //The shape functions matrix
    IMatrix shape = (IMatrix) this.getDegeneration().getMeshFreeValues().get(Degeneration.MESHFREE_SHAPE_FUNCTIONS);
    
    //The matrix of nodal coordinates
    IMatrix coords = this.getLocalCartesianNodalCoordsMatrix();
    
    //The integration cell
    IntegrationCell intCell = (IntegrationCell) this.degeneration.getMeshFreeValues().get(Degeneration.INTEGRATION_CELL);
    
    //The transformation matrix
//    IMatrix matrixT = this.getAnalysisModel().getTransformationMatrix(shape, intCell.getGlobalCartesianVerticesCoordsMatrix());
    
    //Mounting the internal variables operator
    IMatrix matrixB = this.getAnalysisModel().getMeshfreeInternalVariablesOperator(shape, coords);
    matrixB = this.getDegeneration().internalVariableOperatorModifier(matrixB);
    
    //The nodal displacements vector 
    IVector displacements = this.getStateVariables();
    IVector res = matrixB.mul(displacements);
    
//    IVector res = (matrixB.mul(matrixT.mul(displacements)));
    
    return res;
    
  }

}
