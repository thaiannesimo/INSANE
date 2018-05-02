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

package br.ufmg.dees.insane.model.bemmodel.element;

import br.ufmg.dees.insane.materialmedia.constitutivemodel.UnifiedConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.ElastoPlasticConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.IsotropicConstitutiveModelFilter;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.femmodel.shape.BL2;
import br.ufmg.dees.insane.model.femmodel.shape.BL3;
import br.ufmg.dees.insane.model.femmodel.shape.BQ4;
import br.ufmg.dees.insane.model.femmodel.shape.BQ8;
import br.ufmg.dees.insane.model.femmodel.shape.*;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;

/**
 * A class representing a criterion to generate internal triangular elements for non-linear analysis.
 * @since June 2017
 */
public class TriangularCell2DGeneration extends CellGenerationCriteria {
  
  /**
   * A double for scale new cells.
   */
  double beta = 1.0; 
  
  /**
   * A double with the tolerable distance to generate a new node.
   */
  double tolerance = 1.0e-6;
  
  /**
   * A constructor.
   */
  public TriangularCell2DGeneration() {
  }
  
  /**
   * A constructor with given beta parameter.
   * @param b A double: the beta value.
   */
  public TriangularCell2DGeneration(double b) {
    beta = b;
  }
  
  /**
   * A constructor with given beta and tolerance parameters.
   * @param b A double: the beta value.
   * @param tol A double: the tolerance value.
   */
  public TriangularCell2DGeneration(double b, double tol) {
    beta = b;
    tolerance = tol;
  }
  
  /**
   * Get beta parameter.
   * @return beta A double.
   */
  public double getBeta() {
    return beta;
  }

  /**
   * Set beta parameter.
   * @param beta a double.
   */
  public void setBeta(double beta) {
    this.beta = beta;
  }

  /**
   * Returns a List of inactive internal elements to be activated.
   * @param model A bemModel.
   * @return newbes A list of internal elements to be activated.
   */
  public ArrayList<BemElement> check(BemModel model) {

    
    ArrayList<BemElement> newbes = new ArrayList<BemElement>();

    ArrayList<BemNode> elNodes = new ArrayList<BemNode>(model.getPseudoBoundaryNodes());

    for (BemNode node : elNodes) {

      if (checkNode(node)) {
        ArrayList<BemElement> naie = createAdjacentInternalElements(model, node);
        for (BemElement be : naie) {
          if (!newbes.contains(be)) {
            newbes.add(be);
          } 
        }
      }

    }

    return newbes;

  }
  
  /**
   * Checks if a given node is in the non-linear regime.
   * @param node A BemNode.
   * @return a boolean.
   */
  public static boolean checkNode(BemNode node) {

    if ((node.getDgn().getRepresentation().getCm() instanceof UnifiedConstitutiveModel)) {

      if (((UnifiedConstitutiveModel) node.getDgn().getRepresentation().getCm()).getFilter() instanceof ElastoPlasticConstitutiveModelFilter) {
        if (((IVector) node.getDgn().getRepresentation().getConstitutiveVariables(ElastoPlasticConstitutiveModelFilter.ALPHA)).getElement(0) != 0.0) {
          return true;
        }
      } else if (((UnifiedConstitutiveModel) node.getDgn().getRepresentation().getCm()).getFilter() instanceof IsotropicConstitutiveModelFilter) {
        if ((Double) node.getDgn().getRepresentation().getConstitutiveVariables(IsotropicConstitutiveModelFilter.SDAMAGE) != 0.0) {
          return true;
        }
      }

    } 

    return false;

  }
  
  /**
   * Returns a list with new internal elements which are adjacent to an eligible node.
   * @param model bemmodel.
   * @param node The eligible node.
   * @return newInternalElements A list of elements which can be activated by the node.
   */
  private ArrayList<BemElement> createAdjacentInternalElements(BemModel model, BemNode node) {

    ArrayList<BemElement> newInternalElements = new ArrayList<BemElement>();
    
    newInternalElements = createIntenalElementsFromPseudoBoundaryNodes(model, node);
    
    return newInternalElements;
    
  }

  
  private ArrayList<BemElement> createIntenalElementsFromPseudoBoundaryNodes(BemModel model, BemNode node) {
    
    ArrayList<BemElement> newInternalElements = new ArrayList<>();
    
    ArrayList<BemElement> pseudoBoundaryElementsSharingNode = model.getNodePseudoBoundaryElements(node);
    BemElement referentialElement = pseudoBoundaryElementsSharingNode.get(0);
    ArrayList<BemNode> temporaryNodes = model.getPseudoBoundaryNodes();
    ArrayList<BemElement> temporaryElements = model.getPseudoBoundaryElements();
    
    ArrayList<BemElement> new1DElements = new ArrayList<>();
    
    double angle = getAngleBetweenElementsOutwardNormalVectors(node, pseudoBoundaryElementsSharingNode);
   
    int numberOfNewCells = 2;
    int controlVariable = 1;
    
    if(angle <= 45){
      numberOfNewCells = 1;
      controlVariable = 0;
    }
    
    if(angle <= 120 & angle >= 45){
      numberOfNewCells = 2;
      controlVariable = 1;
    }
    
    if(angle < 180 & angle > 120){
      numberOfNewCells = 2;
      controlVariable = 1;
    }
    
    ArrayList<BemNode> newPrincipalInternalNodes = this.createInternalNodesFromGivenNode(node, pseudoBoundaryElementsSharingNode);    
//    BemNode internalNode = this.changeNode(internalTestNode, temporaryNodes, tolerance);
    
    ArrayList<BemElement> baseElements = new ArrayList<>();
    
    //******
    //Observar se a adição desse elemento está na ordem correta.
    //Eles serão retirados do pseudoBoundary no final.
    //******
    baseElements.add(pseudoBoundaryElementsSharingNode.get(0));
    
    //Criando os baseElements e fazendo um Array com eles.
    for (int i = 0; i < controlVariable; i++) {
      
      ArrayList<BemNode> nodesForNew1DElement1 = new ArrayList<>();
      
      initNodesListForNew1DElementFrom1DElement(referentialElement, nodesForNew1DElement1);
      
      nodesForNew1DElement1.set(0, node);
      nodesForNew1DElement1.set(1, newPrincipalInternalNodes.get(i));
      
      //Ver se precisa colocar condição pra essa linha. Acho que não.
      
      if (referentialElement.getShape() instanceof BL3){
        addOneComplementaryNode(nodesForNew1DElement1.get(0), nodesForNew1DElement1.get(1), referentialElement, nodesForNew1DElement1, temporaryNodes);
      }
      
      BemElement element = create1DInactiveElement(model, nodesForNew1DElement1);
      this.setUpNewNodesParametersAndAddToModel(model, nodesForNew1DElement1);
      
      baseElements.add(element);
    }
    
    //******
    //Observar se a adição desse elemento está na ordem correta.
    //******
    baseElements.add(pseudoBoundaryElementsSharingNode.get(1));
    
    
    //*****************
    //Retirando os Elementos base do pseudoBoundary
    
    for (int i = 0; i < 2; i++) {
      BemElement el = pseudoBoundaryElementsSharingNode.get(i);
      if (model.getPseudoBoundaryElements().contains(el)) {
        model.getPseudoBoundaryElements().remove(el);
      }
      
      //Retirando os nós dos elementos base do pseudoBoundary
      for (int j = 0; j < el.getIncidence().size(); j++) {
        BemNode nod = (BemNode) el.getIncidence().get(j).getNode();
        if (model.getPseudoBoundaryNodes().contains(nod)) {
          model.getPseudoBoundaryNodes().remove(nod);
        }
      }
    }    
    //*****************
    
    
    //Criando as células a partir dos elementos base 2 a 2.
    for (int i = 0; i < numberOfNewCells; i++) {
      
      ArrayList<BemElement> coupleElements = new ArrayList<>();
      coupleElements.add(baseElements.get(i));
      coupleElements.add(baseElements.get(i + 1));
      
      BemElement newCell = createCellFromCoupleElements(model, coupleElements,node);
      newInternalElements.add(newCell);
    }
    int fdjs = 0;
    
    this.actualizePseudoBoundaries(model, node, newInternalElements);
    
    return newInternalElements;
  }
  
  
  public BemElement createCellFromCoupleElements(BemModel model, ArrayList<BemElement> coupleElements, BemNode node){
    
    ArrayList<BemNode> nodesForNewInternal1DElement = new ArrayList<>();
    
    initNodesListForNew1DElementFrom1DElement(coupleElements.get(0), nodesForNewInternal1DElement);
    
    //Variável Auxiliar
    int b = 0;
    for (int i = 0; i < 2; i++) {
      BemElement be = coupleElements.get(i);
      for (int j = 0; j < 2; j++) {
        BemNode n = (BemNode) be.getIncidence().get(j).getNode();
        if (!n.coincides(node) & !nodesForNewInternal1DElement.contains(n)){
          nodesForNewInternal1DElement.set(b, n);
          b = b + 1;
        }
      }
    }
    
    BemElement newElement = create1DInactiveElement(model, nodesForNewInternal1DElement);
    this.setUpNewNodesParametersAndAddToModel(model, nodesForNewInternal1DElement);
    this.setUpNewCellsParameter(model, newElement);
    
    //Adicionando o Elemento ao pseudoBoundary.
//    model.getPseudoBoundaryElements().add(newElement);
    
    //Adicionando os Novos nós ao pseudoBoundary.
//    for (int i = 0; i < newElement.getIncidence().size(); i++) {
//      BemNode nod = (BemNode) newElement.getIncidence().get(i).getNode();
//      if (!model.getPseudoBoundaryNodes().contains(nod)) {
//        model.getPseudoBoundaryNodes().add(nod);
//      }
//    }
    
    coupleElements.add(newElement);
    
    ArrayList<BemNode> nodesForNewCell = new ArrayList<>();
    
    initNodesListForNewCellFrom1DElement(coupleElements.get(0), nodesForNewCell);
    
    //Variável Auxiliar
    int a = 0;  
    
    for (int i = 0; i < 3; i++) {
      BemElement be = coupleElements.get(i);
      for (int j = 0; j < 2; j++) {
        BemNode n = (BemNode) be.getIncidence().get(j).getNode();
        if (!nodesForNewCell.contains(n)){
          nodesForNewCell.set(a, n);
          a = a + 1;
        }
      }
      if (be.getShape() instanceof BL3) {
        BemNode no = (BemNode) be.getIncidence().get(2).getNode();
        nodesForNewCell.set(i + 3, no);
      }      
    }
    
    //Lista de nós para a célula completa
    //Agora precisa verificar se a ordem está no sentido anti-horário
    
    ArrayList<BemNode> nodesForCellInOrder = checkClockWiseNodes(nodesForNewCell);
    setUpNewNodesParametersAndAddToModel(model, nodesForCellInOrder);
    
    BemElement newCell = this.create2DCell(nodesForCellInOrder);
    this.setUpNewCellsParametersAndAddToModel(model, newCell);    
    
    return newCell;
  }
  
  private void addOneComplementaryNode(BemNode node1, BemNode node2, BemElement be, ArrayList<BemNode> nodesForNew1DElement, ArrayList<BemNode> temporaryNodes) {
    
    if (be.getShape() instanceof BL3) {
        
      double x = 0.5 * (node1.getX() + node2.getX());
      double y = 0.5 * (node1.getY() + node2.getY());
      
      IPoint3d p = new IPoint3d(x, y);
      BemNode testNode = new BemNode(p);
      
      BemNode newNode = this.changeNode(testNode, temporaryNodes, tolerance);
      
      nodesForNew1DElement.set(2, newNode);
      
//      if (!temporaryNodes.contains(newNode)) {
//        temporaryNodes.add(newNode);
//      } 
            
    }   
  }
  
  private ArrayList<BemNode> createInternalNodesFromGivenNode(BemNode node, ArrayList<BemElement> pseudoBoundaryElementsSharingNode) {
    
    ArrayList<BemNode> newPrincipalInternalNodes = new ArrayList<>();
    
    
    IVector internalNormal = new IVector(2);
    double l = 0.0;
         
    for (int i = 0; i < pseudoBoundaryElementsSharingNode.size(); i++) {
      BemElement elem = pseudoBoundaryElementsSharingNode.get(i);
      IVector normal = elem.getNodeNormal(node);
      internalNormal.add(normal);

      l = l + elem.getElementLength().getElement(0) / pseudoBoundaryElementsSharingNode.size();
    }
    
    internalNormal.scale(-1.0 * l * beta / internalNormal.norm());
    
    IPoint3d p = new IPoint3d(node.getX() + internalNormal.getElement(0), node.getY() + internalNormal.getElement(1));
  
    BemNode newNode = new BemNode(p);
    
    newPrincipalInternalNodes.add(newNode);    
    
    return newPrincipalInternalNodes;
  }

  //Esse método já existe.
  //Não estou conseguindo importar da Classe "BemElement".
  public double getAngleBetweenElementsOutwardNormalVectors(BemNode n, ArrayList<BemElement> elements) {

    double dTheta = 0.0;

    if (elements.size() == 2) {

      BemElement b0 = elements.get(0);
      b0.initDefaultLambdaValues();
      BemElement b1 = elements.get(1);
      b1.initDefaultLambdaValues();

      IVector vNormalb0 = b0.getNodeNormal(n);
      IVector vNormalb1 = b1.getNodeNormal(n);

      double dThetab0 = Math.atan2(vNormalb0.getElement(1), vNormalb0.getElement(0));
      double dThetab1 = Math.atan2(vNormalb1.getElement(1), vNormalb1.getElement(0));

      dTheta = dThetab1 - dThetab0;
      if ((Math.abs(dTheta) - Math.PI) > 1.0E-6) {
        if (dTheta >= 0.0) {
          dTheta = dTheta - 2.0 * Math.PI;
        } else {
          dTheta = dTheta + 2.0 * Math.PI;
        }
      }
    }

    if (elements.size() > 2) {
      throw new UnsupportedOperationException("\nOperation not defined.\n\n");
    }

    return dTheta;

  }
  
  private BemNode changeNode(BemNode node, ArrayList<BemNode> nodesList, double tol) {
    
    for (BemNode n : nodesList) {
      if (n.getPoint().distance(node.getPoint()) < tol) {
        return n;
      }
    }
    
    return node;
    
  }
  
  /**
   * Initializes the list of nodes for a new cell, to be generated from a boundary element.
   * @param be The boundary element.
   * @param nodesForNewInternalElement the list to be initialized with null entries.
   */
  private void initNodesListForNewCellFrom1DElement(BemElement be, ArrayList<BemNode> nodesForNewInternalElement) {
    
    if (be.getShape() instanceof BL2) {
      for (int i = 0; i < 3; i++) {
        nodesForNewInternalElement.add(null);
      }
    }
    
    if (be.getShape() instanceof BL3) {
      for (int i = 0; i < 6; i++) {
        nodesForNewInternalElement.add(null);
      }
    }    
  }
  
  private void initNodesListForNew1DElementFrom1DElement(BemElement be, ArrayList<BemNode> nodesForNewInternalElement) {
    
    if (be.getShape() instanceof BL2) {
      for (int i = 0; i < 2; i++) {
        nodesForNewInternalElement.add(null);
      }
    }
    
    if (be.getShape() instanceof BL3) {
      for (int i = 0; i < 3; i++) {
        nodesForNewInternalElement.add(null);
      }
    }
  }
  
  private void initNodesListForNew1DElementFromCell(BemElement be, ArrayList<BemNode> nodesForNewInternalElement) {
    
    if (be.getShape() instanceof BT3) {
      for (int i = 0; i < 2; i++) {
        nodesForNewInternalElement.add(null);
      }
    }
    //Olhar como faz essa aqui
    if (be.getShape() instanceof BL3) {
      for (int i = 0; i < 3; i++) {
        nodesForNewInternalElement.add(null);
      }
    }
  }
  
  /**
   * Creates a new 1D element for pseudoboundary from a list of nodes.
   * @param nodesForNewInternalElement The list of nodes.
   * @return The new element.
   */
  private BemElement create1DInactiveElement(BemModel model, ArrayList<BemNode> nodesForNewInternalElement) {
    
    BemElement newElement = new BemElement();
    
    for (BemNode node : nodesForNewInternalElement) {
      newElement.addNode(node);
    }
    this.set1DElementShape(newElement);
    
    //Não tenho certeza
    newElement.setInternal(false);
    newElement.setActive(false);    
    
    return newElement;
    
  }
  
  private void set1DElementShape(BemElement newElement) {
    
    if (newElement.getIncidence().size() == 2) {
      newElement.setShape(new BL2());
    }
    if (newElement.getIncidence().size() == 3) {
      newElement.setShape(new BL3());
    }    
  }
  
  private BemElement create2DCell(ArrayList<BemNode> nodesForNewCell) {
    
    BemElement newCell = new BemElement();
    
    for (BemNode node : nodesForNewCell) {
      newCell.addNode(node);
    }
    this.setNewCellShape(newCell);
    newCell.setInternal(true);
    newCell.setActive(true);
    
    return newCell;
    
  }
  
  private void setNewCellShape(BemElement newCell) {
    
    if (newCell.getIncidence().size() == 3) {
      newCell.setShape(new BT3());
    }
    if (newCell.getIncidence().size() == 6) {
      newCell.setShape(new T6());
    }   
  }
  
  /**
   * Set up new cell's parameters.
   * @param model The BemModel.
   * @param newCell The new cell.
   */
  private void setUpNewCellsParameter(BemModel model, BemElement newCell) {
    
    newCell.setAnalysisModel(model.getGlobalAnalysisModel());
    newCell.setConstitutiveModel(model.getConstitutiveModelsList().get(0));
    newCell.setProblemDriver(model.getProblemDriver());
    newCell.setLabel("E" + (model.getElementsList().size() + 1));
    newCell.initDefaultLambdaValues();
    newCell.init(model.getGlobalAnalysisModel(), model.getMaterial(model.getMaterialsList().get(0).getLabel()),
            model.getConstitutiveModelsList().get(0));
    newCell.addDegeneration(((BemNode) newCell.getIncidence().get(0).getNode()).getDgn());    
  }
  
  private void setUpNewCellsParametersAndAddToModel(BemModel model, BemElement newCell) {
    
    newCell.setAnalysisModel(model.getGlobalAnalysisModel());
    newCell.setConstitutiveModel(model.getConstitutiveModelsList().get(0));
    newCell.setProblemDriver(model.getProblemDriver());
    newCell.setLabel("E" + (model.getElementsList().size() + 1));
    newCell.initDefaultLambdaValues();
    newCell.init(model.getGlobalAnalysisModel(), model.getMaterial(model.getMaterialsList().get(0).getLabel()),
            model.getConstitutiveModelsList().get(0));
    newCell.addDegeneration(((BemNode) newCell.getIncidence().get(0).getNode()).getDgn());
    model.add(newCell);
    
  }
  
  /**
   * Set up new node's parameters and adds it to the model's nodes list.
   * @param model The BemModel.
   * @param nodesForNewInternalElement A list of BemNodes.
   */
  private void setUpNewNodesParametersAndAddToModel(BemModel model, ArrayList<BemNode> nodesForNewInternalElement) {
    
    for (BemNode node : nodesForNewInternalElement) {
      if (!model.getNodesList().contains(node)) {
        node.setInternal(true);
        node.setActive(true);
        node.setLabel("" + (model.getNodesList().size() + 1));
        node.init(model.getGlobalAnalysisModel(), model.getMaterial(model.getMaterialsList().get(0).getLabel()),
            model.getConstitutiveModelsList().get(0));
        model.getNodesList().add(node);
      }
    }
    
  }
  
  private ArrayList<BemNode> checkClockWiseNodes(ArrayList<BemNode> nodesList){
    
    ArrayList<BemNode> nodesListInOrder = new ArrayList<>();
    for(int i = 0; i < nodesList.size(); i++) {
      nodesListInOrder.add(null);
    }
    
    IPoint3d a = nodesList.get(0).getPoint();
    IPoint3d b = nodesList.get(1).getPoint();
    IPoint3d c = nodesList.get(2).getPoint();
    
    double v1x = a.getX() - b.getX();
    double v1y = a.getY() - b.getY();
    double v1z = a.getZ() - b.getZ();
    
    double v2x = a.getX() - c.getX();
    double v2y = a.getY() - c.getY();
    double v2z = a.getZ() - c.getZ();
    
    IPoint3d p1 = new IPoint3d(v1x, v1y, v1z);
    IPoint3d p2 = new IPoint3d(v2x, v2y, v2z);
    
    IVector v1 = new IVector(p1);
    IVector v2 = new IVector(p2);
    
    IVector result = v1.cross(v2);
    
    if(result.getElement(2) > 0) {
      nodesListInOrder = nodesList;
    } else {
      nodesListInOrder.set(0, nodesList.get(0));
      nodesListInOrder.set(1, nodesList.get(2));
      nodesListInOrder.set(2, nodesList.get(1));
      
      if (nodesList.size() > 3) {
        nodesListInOrder.set(3, nodesList.get(5));
        nodesListInOrder.set(4, nodesList.get(4));
        nodesListInOrder.set(5, nodesList.get(3));
      }
    }    
    
    return nodesListInOrder;
  }
  
  private void actualizePseudoBoundaries(BemModel model, BemNode node, ArrayList<BemElement> cellsList){
    
    for (int i = 0; i < cellsList.size(); i++) {
      BemElement cell = cellsList.get(i);
      
      ArrayList<BemNode> nodesForNewElement = new ArrayList<>();
      initNodesListForNew1DElementFromCell(cell, nodesForNewElement);
      
      for (int j = 0; j < cell.getIncidence().size(); j++) {
        BemNode n = (BemNode) cell.getIncidence().get(j).getNode();
        if (n.coincides(node)) {
          int position = j;
          if (position == 0) {
            nodesForNewElement.set(0, (BemNode) cell.getIncidence().get(2).getNode());
            nodesForNewElement.set(1, (BemNode) cell.getIncidence().get(1).getNode());
            if (cell.getIncidence().size() == 6) {
              nodesForNewElement.set(2, (BemNode) cell.getIncidence().get(4).getNode());
            }            
          }
          
          if (position == 1) {
            nodesForNewElement.set(0, (BemNode) cell.getIncidence().get(0).getNode());
            nodesForNewElement.set(1, (BemNode) cell.getIncidence().get(2).getNode());
            if (cell.getIncidence().size() == 6) {
              nodesForNewElement.set(2, (BemNode) cell.getIncidence().get(5).getNode());
            }            
          }
          
          if (position == 2) {
            nodesForNewElement.set(0, (BemNode) cell.getIncidence().get(1).getNode());
            nodesForNewElement.set(1, (BemNode) cell.getIncidence().get(0).getNode());
            if (cell.getIncidence().size() == 6) {
              nodesForNewElement.set(2, (BemNode) cell.getIncidence().get(3).getNode());
            }            
          }          
        }        
      } 
      
      //Adicionando os elementos e nós ao pseudoBoundary.
      BemElement newElement = create1DInactiveElement(model, nodesForNewElement);
      this.setUpNewCellsParameter(model, newElement);
      
      model.getPseudoBoundaryElements().add(newElement);
      
      for (int k = 0; k < newElement.getIncidence().size(); k++){
        BemNode no = (BemNode) newElement.getIncidence().get(k).getNode();
        if(!model.getPseudoBoundaryNodes().contains(no)){
          model.getPseudoBoundaryNodes().add(no);
        }
      }
    }   
  }
}
