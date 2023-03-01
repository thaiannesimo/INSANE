package br.ufmg.dees.insane.model.modeldatamanager;

import br.ufmg.dees.insane.model.femmodel.ContinuousDiscontinuousApproach;
import br.ufmg.dees.insane.model.femmodel.node.Node;

import java.util.ListIterator;

/** This class compute crack nucleation according to Negi 2022 - https://doi.org/10.1016/j.cma.2021.114434
 * all the nodes of the model have this degradation checked
 * there is only a crack tip - where the biggest value of degradation is find (and it must be greater that the crack limit)
 * @author livia
 * @since 03/01/2023
 *
 */
public class NodalDuplicationNonLocalDirectionDataManager extends NodalDuplicationDataManager {

  private Node maxDegradationNode;
  /**
   * The constructor of this class.
   */
  public NodalDuplicationNonLocalDirectionDataManager() {

  }
  
  /** This method is responsible to call the processes of nodal duplication and element erosion.
   */
  @Override
  public void compute() throws Exception {   //the nodal duplication is only evaluated in the node with maximum degradation
    //Verifying the erosion process
    this.checkingErosion();
    //list of all nodes of the model in the end of a step
    if(this.getMaxDegradationNode() == null) {
      ListIterator<Node> nodeList = this.getModel().getNodesList().listIterator();
      Node nodeMaxDegradation = new Node();
      Double maxDegradation = 0.0;
      while (nodeList.hasNext()) {
        //current node
        Node currentNode = nodeList.next();
        this.checkingRestraints(currentNode);
        if(this.isRestrainedNode() == false) {
        Double currentDegradation = 0.0;
      //calculating the current degradation based on the crack criteria
          if ((((ContinuousDiscontinuousApproach) this.getModel()).getCrackCriterion() == 1)) {
            currentDegradation = (Double) currentNode.getNodeValues(Node.ADDITIONAL_STATE_VARIABLE).getDoublePointValue(0);
          } else if ((((ContinuousDiscontinuousApproach) this.getModel()).getCrackCriterion() == 2)) {
            currentDegradation = (Double) currentNode.getNodeValuesObject(Node.DAMAGE_AVERAGE);
          }
          
          if(currentDegradation > maxDegradation) {
            maxDegradation = currentDegradation;
            nodeMaxDegradation = currentNode;
          }
          this.isThereDuplication(nodeMaxDegradation);
        }
      }
    } else {
      this.isThereDuplication(this.getMaxDegradationNode());
    }
    //call the method that analyzes if some nodes that have already been duplicate will pass for another duplication (just for triangular meshes?)
    /*if (this.getModel().getElementsList().get(0) instanceof Triangular) {
      this.extraDuplicationTriangularMesh();
    }*/
  //call the method that analyzes if some nodes that have already been duplicate will pass for another duplication (because of excessive strain)
    if(this.getOriginalDuplicatedElementNodeList() != null) {
      this.secondDuplicationExcessiveStrain(this.getOriginalDuplicatedElementNodeList());
    }
  //call the method that excludes free nodes
  this.removingNodeList();
  //call the method that update the node list of the model
  this.newNodeList();
  }

  public Node getMaxDegradationNode() {
    return maxDegradationNode;
  }

  public void setMaxDegradationNode(Node maxDegradationNode) {
    this.maxDegradationNode = maxDegradationNode;
  }
  
}
