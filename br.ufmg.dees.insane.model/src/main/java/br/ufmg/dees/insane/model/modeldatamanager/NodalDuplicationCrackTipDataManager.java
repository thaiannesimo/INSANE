package br.ufmg.dees.insane.model.modeldatamanager;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.ContinuousDiscontinuousApproach;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;

import java.util.ArrayList;
import java.util.ListIterator;

public class NodalDuplicationCrackTipDataManager extends NodalDuplicationDataManager {
  
  //int aux_cont = 0;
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
    
    //int size = ((ContinuousDiscontinuousApproach) this.getModel()).getCrackTipsNodes().size();
    /*nucleatioNode = new String [size];
    int cont = 0;
    ListIterator<Node> nodeList = ((ContinuousDiscontinuousApproach) this.getModel()).getCrackTipsNodes().listIterator();
    while (nodeList.hasNext()) {
      //current node
      Node referenceNode = nodeList.next();
      nucleatioNode[cont] = referenceNode.getLabel();
      cont+=1;
    }*/
       
    /*previousNode = new Node[nucleatioNode.length];
    currentNode = new Node[nucleatioNode.length];
    nextNode = new Node[nucleatioNode.length];*/
    
    
    ArrayList<Node> aux = ((ContinuousDiscontinuousApproach) this.getModel()).getCrackTipsNodes();
    //Node[] auxNode = new Node[aux.size()];
    this.setNucleationNode(new ArrayList<Node>(aux.size()));
    this.setPreviousNode(new ArrayList<Node>(aux.size()));    
    this.setCurrentNode(new ArrayList<Node>(aux.size()));
    this.setNextNode(new ArrayList<Node>(aux.size()));
    
    ListIterator<Node> auxIterator = aux.listIterator();
    
    int count = 0;
    while (auxIterator.hasNext()) {
      Node currentNode = auxIterator.next();
      this.getNucleationNode().add(count, currentNode);
      this.getPreviousNode().add(count, currentNode);
      this.getCurrentNode().add(count, currentNode);
      this.getNextNode().add(count, currentNode);
      count = count + 1;
    }
  }

  /** This method is responsible to call the processes of nodal duplication and element erosion.
   */
  @Override
  public void compute() throws Exception {  
    
//    int size = ((ContinuousDiscontinuousApproach) this.getModel()).getCrackTipsNodes().size();
//    nucleatioNode = new String [size];
//    int cont = 0;
//    ListIterator<Node> nodeList1 = ((ContinuousDiscontinuousApproach) this.getModel()).getCrackTipsNodes().listIterator();
//    while (nodeList1.hasNext()) {
//      //current node
//      Node referenceNode = nodeList1.next();
//      nucleatioNode[cont] = referenceNode.getLabel();
//      cont+=1;
//    }
//    
//    previousNode = new Node[nucleatioNode.length];
//    currentNode = new Node[nucleatioNode.length];
//    nextNode = new Node[nucleatioNode.length];
    
    //setting the node position into the crack tips nodes list
      this.setNodeListPosition(0);
  //Verifying the erosion process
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
         // aux_cont = 0;
          this.isThereDuplication(referenceNode);
          //aux_cont += 1;
        }
        this.setNodeListPosition(this.getNodeListPosition() + 1);
      }
      //aux_cont = 0;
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
  
  
  

  
  /**
   * This method conducts the required tests to inform if a node will be duplicate or not
   * @param referenceNode current node
   * @throws Exception
   */
  public void isThereDuplication(Node referenceNode) throws Exception {
    // this boolean marks that the reference node was not duplicated yet
    boolean nodeDuplicated = false;
    // possible new node (if the duplication is needed)

    ElementNode newElementNode = null;
    ElementNode currentElmNode = null;
    Node nextNodecrackTip = null;
    // if the limit crack is reached, it starts the nodal duplication
    if (this.isCracked(referenceNode) && !this.thereAreNodeExceptions(referenceNode)) {

      this.settingIsCloned(referenceNode);
      
      // cloud of elements connected to the reference node
      ArrayList<Element> referenceElementCloud = referenceNode.getArrayNodeElementCloud(Node.ELEMENTS_CLOUD);
      ArrayList<Element> referenceElementCloudUpdated = new ArrayList<Element>();

      ListIterator<Element> referenceElementCloudIterator = referenceElementCloud.listIterator();
      while (referenceElementCloudIterator.hasNext()) {
        Element currentElm = referenceElementCloudIterator.next();

        this.updateElementNodeDamage(referenceElementCloud);
        
        // Duplicando o nó
        
        if (nodeDuplicated == false) {
          nodeDuplicated = true;
//          this.settingIsCloned(referenceNode);
          int i = this.getIncidencePosition(currentElm, referenceNode); // to use the transformation matrix
          currentElmNode = currentElm.getIncidence().get(i); // to use the transformation matrix
          newElementNode = this.duplicator(currentElmNode, currentElm);
         
         // this.getExtraNodeList().add(newElementNode.getNode());
          this.nodeUpdate(currentElm, referenceNode, newElementNode);
        }

       
        if (newElementNode != null) {
          this.getCurrentNode().set(this.getNodeListPosition(), currentElmNode);
          //currentNode[aux_cont] = currentElmNode;
          nextNodecrackTip = this.nextNode(currentElmNode, newElementNode);
          System.out.println("Current node crack tip: " + referenceNode.getLabel());
          System.out.println("Next node crack tip: " + nextNodecrackTip.getLabel());
          
          
        }

        this.elementsCohesive(currentElmNode, newElementNode);

        // colocando o elemento na lista de elementos com nos duplicados
        if (this.getWithDuplicateNodeElementList().contains(currentElm) == false) {
          this.getWithDuplicateNodeElementList().add(currentElm);
        }

       

        // redefinição da incidencia após a duplicação
        ArrayList<ElementNode> incidence = currentElm.getIncidence();

        // calculando as coordenadas do baricentro do elemento
        // ------------------------------------------------------------------
        double cx = 0.0;
        double cy = 0.0;
        double cz = 0.0;
        for (int i = 0; i < incidence.size(); i++) {
          cx = incidence.get(i).getPoint().getX() + cx;
          cy = incidence.get(i).getPoint().getY() + cy;
          cz = incidence.get(i).getPoint().getZ() + cz;
        }
        cx = cx / incidence.size();
        cy = cy / incidence.size();
        cz = cz / incidence.size();
        IVector centroidCoords = new IVector(3);
        centroidCoords.setElement(0, cx);
        centroidCoords.setElement(1, cy);
        centroidCoords.setElement(2, cz);
        // ------------------------------------------------------------------

        // calculando a matriz de rotacao
        double dx = nextNodecrackTip.getX() - currentElmNode.getX();
        double dy = nextNodecrackTip.getY() - currentElmNode.getY();

        double angle = this.getAngle(dy, dx);
        double rad = angle * Math.PI / 180.0;

        double s = Math.sin(rad);
        double c = Math.cos(rad);

        IMatrix rotation = new IMatrix(3, 3);
        rotation.setElement(0, 0, c);
        rotation.setElement(0, 1, s);
        rotation.setElement(1, 0, -s);
        rotation.setElement(1, 1, c);
        rotation.setElement(2, 2, 1.0);

        IVector centroidCoordsRot = getRotatedCoordinates(currentElmNode.getNode().getPoint().toVector(), centroidCoords, rotation);
        IVector nodeCoordsRot = getRotatedCoordinates(currentElmNode.getNode().getPoint().toVector(), newElementNode.getNode().getPoint().toVector(), rotation);

        double cx_rot = centroidCoordsRot.getElement(0);
        double cy_rot = centroidCoordsRot.getElement(1);
        double coordX_node = nodeCoordsRot.getElement(0);
        double coordY_node = nodeCoordsRot.getElement(1);

        Node previousCrakcTip = this.getPreviousNode().get(this.getNodeListPosition());
        Node currentCrakcTip = this.getCurrentNode().get(this.getNodeListPosition());
        
        /*Node previousCrakcTip = this.previousNode[aux_cont];
        Node curretCrakcTip = this.currentNode[aux_cont];*/
        
        if (cx_rot < coordX_node && previousCrakcTip!=null) {
          centroidCoordsRot = getRotatedCoordinates(newElementNode.getNode().getPoint().toVector(), centroidCoords, getRotationMatrix(previousCrakcTip, currentCrakcTip));
         cx_rot = centroidCoordsRot.getElement(0);
         cy_rot = centroidCoordsRot.getElement(1);
         } else {
        
         }
        
         if (cy_rot > coordY_node) {
         // remove da incidencia do elemento o nó original e adiciona o novo nó
           currentElm.setChangeNode(currentElmNode, newElementNode);
         //nodalCloudRedefinition.add(element);
         } else {
        // nodalNewCloudRedefinition.add(element);
         referenceElementCloudUpdated.add(currentElm);
         }
         /*this.getPreviousNode().set(this.getNodeListPosition(), currentElmNode);
         this.getCurrentNode().set(this.getNodeListPosition(), this.getNextNode().get(this.getNodeListPosition()));*/
      }
      
    //updating the element list of the reference node and the new node
      this.elementListUpdate(referenceElementCloud, referenceElementCloudUpdated, newElementNode, referenceNode); 
      
    }
    
    if(currentElmNode != null) {
    this.getPreviousNode().set(this.getNodeListPosition(), currentElmNode.getNode());
    this.getCurrentNode().set(this.getNodeListPosition(), this.getNextNode().get(this.getNodeListPosition()));
    }
    /*this.previousNode[aux_cont] = currentElmNode;
    this.currentNode[aux_cont] = this.nextNode[aux_cont];*/
    
   
  
    
    // cleaning the values inside the key NODAL_DAMAGE_CRACK
    referenceNode.setNodeValues(Node.NODAL_DAMAGE_CRACK, new DoublePointValues());
  }
  
  private IMatrix getRotationMatrix(Node previousNode, Node curretNode) {
    double dx = curretNode.getX() - previousNode.getX();
    double dy = curretNode.getY() - previousNode.getY();

    double angle = this.getAngle(dy, dx);
    double rad = -angle * Math.PI / 180.0;
    
    double s = Math.sin(rad);
    double c = Math.cos(rad);
    
    IMatrix rotation = new IMatrix(3,3);
    rotation.setElement(0, 0, c);
    rotation.setElement(0, 1, -s);
    rotation.setElement(1, 0, s);
    rotation.setElement(1, 1, c);
    rotation.setElement(2, 2, 1.0);

    return rotation;
  }
  
  private IVector getRotatedCoordinates(IVector refCoords, IVector coords, IMatrix rotationMatrix) {
    // translacao em relação ao nó de referencia que é o duplicado
    double ax = coords.getElement(0) - refCoords.getElement(0);
    double ay = coords.getElement(1) - refCoords.getElement(1);
    double az = coords.getElement(2) - refCoords.getElement(2);

    IVector coordsTranlated = new IVector(3);
    coordsTranlated.setElement(0, ax);
    coordsTranlated.setElement(1, ay);
    coordsTranlated.setElement(2, az);

    double angle = this.getAngle(rotationMatrix.getElement(0, 1), rotationMatrix.getElement(0, 0));
    double rad = -angle*Math.PI/180.0;
    double s = Math.sin(rad);
    double c = Math.cos(rad);
    
    IMatrix rotation = new IMatrix(3,3);
    rotation.setElement(0, 0, c);
    rotation.setElement(0, 1, -s);
    rotation.setElement(1, 0, s);
    rotation.setElement(1, 1, c);
    rotation.setElement(2, 2, 1.0);
    
    
    IVector localCoords = rotation.mul(coordsTranlated);
    return localCoords;
  }
  
  /*private double getAngle(double deltaY, double deltaX) {
    double angle = 0.0;
    if (deltaX >= 0 && deltaY >= 0) {
      angle = Math.atan(deltaY / deltaX);
    } else if (deltaX <= 0 && deltaY >= 0) {
      angle = Math.PI - Math.abs(Math.atan(deltaY / deltaX));
    } else if (deltaX <= 0 && deltaY <= 0) {
      angle = Math.abs(Math.atan(deltaY / deltaX)) + Math.PI;
    } else if (deltaX >= 0 && deltaY <= 0) {
      angle = Math.atan(deltaY / deltaX);
    }
    return angle * 180.0 / Math.PI;
  }*/
  
  
  public Node nextNode(ElementNode referenceElmNode, ElementNode newElementNode) {
    this.connectedNodes(referenceElmNode.getNode());  
    //node cloud that contains only the nodes connected to the reference node by an edge
    ArrayList<Node> nodeCloud = referenceElmNode.getNode().getArrayConnectedNodesList(Node.CONNECTED_NODES);
    ArrayList<Node> crackTipCloud = this.getCrackTipCloud(referenceElmNode, nodeCloud);
    //node of the cloud with the maximum value of degradation 
   
    Node  newCrackTipNode = this.getNodeMaxDegradation(crackTipCloud, referenceElmNode);
    
    int cont = 0;
    for (int i = 0; i < this.getNucleationNode().size(); i++) {
      if (this.getNucleationNode().get(i).getLabel().equals(referenceElmNode.getLabel())) {
        cont = i;
        ((ContinuousDiscontinuousApproach)this.getModel()).getCrackTipsNodes().set(cont, newCrackTipNode);
        
      }
    }

    this.getNucleationNode().set(cont, newCrackTipNode);
    this.getNextNode().set(cont, newCrackTipNode);
    /*nucleatioNode[cont] = newCrackTipNode.getLabel();
    this.nextNode[cont] = newCrackTipNode;*/
    
    return newCrackTipNode;
  }
  
    
  /** This method calculates the rotation matrix related to the angle of the local system
   * it is based on the maximum value in the region of the crack tip of the variable that measure degradation 
   * @param referenceNode current node
   * @return rotation matrix
   */
  public IMatrix rotationMatrixMaxDegradationValue(ElementNode referenceElmNode) {
    // new matriz 3x3
    IMatrix matrixRotZ = new IMatrix(3,3);
    Node nodeMax = new Node();
    //node cloud that contains only the nodes connected to the reference node by an edge
    ArrayList<Node> nodeCloud = referenceElmNode.getArrayConnectedNodesList(Node.CONNECTED_NODES);
    ArrayList<Node> crackTipCloud = this.getCrackTipCloud(referenceElmNode, nodeCloud);
    //node of the cloud with the maximum value of degradation 
    nodeMax = this.getNodeMaxDegradation(crackTipCloud, referenceElmNode);
    this.setNodeMaxDegradation(nodeMax);
    //calculating sen and cos
    double deltaY = nodeMax.getY() - referenceElmNode.getY();
    double deltaX = nodeMax.getX() - referenceElmNode.getX();
    double h = Math.sqrt(deltaX*deltaX + deltaY*deltaY);
    double senTotal = deltaY / h;
    double cosTotal = deltaX / h;
    double sen = - cosTotal;
    double cos = senTotal;
    if(Math.abs(sen) < tolerance) {//test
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
  
}
