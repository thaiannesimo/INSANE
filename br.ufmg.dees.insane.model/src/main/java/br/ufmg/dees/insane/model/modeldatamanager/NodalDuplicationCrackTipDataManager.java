package br.ufmg.dees.insane.model.modeldatamanager;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.ContinuousDiscontinuousApproach;
import br.ufmg.dees.insane.model.femmodel.element.Triangular;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.util.ArrayList;
import java.util.ListIterator;

public class NodalDuplicationCrackTipDataManager extends NodalDuplicationDataManager {

  /**
   * This integer indicates the position of a node inside the crack tip node list 
   */
  int nodeListPosition = 0;
  
  /**
   * The constructor of this class.
   */
  public NodalDuplicationCrackTipDataManager() {

  }

  /** Constructor of this class
   * @param model 
   */
  public NodalDuplicationCrackTipDataManager(Model model) {
    this.setModel(model);
  }
  
  /** This method is responsible to call the processes of nodal duplication and element erosion.
   */
  @Override
  public void compute() throws Exception {  
    //Verifying the erosion process
    this.setNodeListPosition(0);
    this.checkingErosion();
      ListIterator<Node> nodeList = ((ContinuousDiscontinuousApproach) this.getModel()).getCrackTipsNodes().listIterator();
      while (nodeList.hasNext()) {
        //current node
        Node referenceNode = nodeList.next();
        //Verifying if the node is restrained or not
        this.checkingRestraints(referenceNode);
        /*if(this.isSingleCrackBegin()) {
          break;
        }*/
        if(this.isRestrainedNode() == false) {
          //Evaluating the duplication process  
          this.isThereDuplication(referenceNode);
        }
        this.setNodeListPosition(this.getNodeListPosition() + 1);
      }
    //call the method that analyzes if some nodes that have already been duplicate will pass for another duplication (just for triangular meshes?)
    if (this.getModel().getElementsList().get(0) instanceof Triangular) {
      this.extraDuplication();
    }

  //call the method that excludes free nodes
  this.removingNodeList();
  //call the method that update the node list of the model
  this.newNodeList();
  }
    
  /** This method calculates the rotation matrix related to the angle of the local system
   * it is based on the maximum value in the region of the crack tip of the variable that measure degradation 
   * @param referenceNode current node
   * @return rotation matrix
   */
  public IMatrix rotationMatrixMaxDegradationValue(Node referenceNode) {
    // new matriz 3x3
    IMatrix matrixRotZ = new IMatrix(3,3);
    Node nodeMax = new Node();
    //node cloud that contains only the nodes connected to the reference node by an edge
    ArrayList<Node> nodeCloud = referenceNode.getArrayConnectedNodesList(Node.CONNECTED_NODES);
    //node of the cloud with the maximum value of degradation 
    nodeMax = this.getNodeMaxDegradation(nodeCloud);
    ((ContinuousDiscontinuousApproach) this.getModel()).getCrackTipsNodes().set(this.getNodeListPosition(), nodeMax);
    //calculating sen and cos
    double deltaY = nodeMax.getY() - referenceNode.getY();
    double deltaX = nodeMax.getX() - referenceNode.getX();
    double h = Math.sqrt(deltaX*deltaX + deltaY*deltaY);
    double senTotal = deltaY / h;
    double cosTotal = deltaX / h;
    double sen = - cosTotal;
    double cos = senTotal;
    if(Math.abs(senTotal) < tolerance) {
      sen = 0;
      cos = 1;
    } 
    //setting the matrix values
    matrixRotZ.setElement(0, 0, cos);
    matrixRotZ.setElement(0, 1, sen);
    matrixRotZ.setElement(1, 0, -sen);
    matrixRotZ.setElement(1, 1, cos);
    matrixRotZ.setElement(2, 2, 1.0);

    return matrixRotZ;
  }

  public int getNodeListPosition() {
    return nodeListPosition;
  }

  public void setNodeListPosition(int nodeListPosition) {
    this.nodeListPosition = nodeListPosition;
  }
  
}
