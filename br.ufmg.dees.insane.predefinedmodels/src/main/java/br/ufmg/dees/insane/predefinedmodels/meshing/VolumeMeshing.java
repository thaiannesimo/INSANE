package br.ufmg.dees.insane.predefinedmodels.meshing;

import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.element.Bem3dCellWithEmbeddedDiscont;
import br.ufmg.dees.insane.model.bemmodel.element.BemConstantElement;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryEdge;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryLine;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometrySurface;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryVolume;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import java.util.ArrayList;
import java.util.Collections;


public class VolumeMeshing {
  
  public ArrayList<BemNode> nodesAtVolume = new ArrayList<BemNode>();

  public BemNode[][][] bemNodesOfVolume;
  
  public VolumeMeshing() {
  }

  
  /**
   * createVolumeMesh: create cells that discretize a given volume, and insert in the BemModel.
   * @param model A BemModel
   * @param vol A GeometryVolume
   * @param numBoundElems An int
   */
  public void createVolumeMesh(BemModel model, GeometryVolume vol, int numBoundElems) {

    String elementType = Shapes.get3DElementType(vol.getElementType());
    String elementGeometry = Shapes.get3DElementGeometry(vol.getElementGeometry());
    Shape shape = Shapes.getShapeForMeshGeneration(Shapes.VOLUME, elementType, elementGeometry, model);
    
    GeometrySurface initFace = vol.getVolumeBoundaries().get(0);  // -- surfaces wich delimitate the current volume
    GeometrySurface finalFace = vol.getVolumeBoundaries().get(1);
    GeometrySurface leftFace = vol.getVolumeBoundaries().get(2);
    GeometrySurface rightFace = vol.getVolumeBoundaries().get(3);
    GeometrySurface topFace = vol.getVolumeBoundaries().get(4);
    GeometrySurface bottonFace = vol.getVolumeBoundaries().get(5);
         
    //@ coloca os nós da face em ordem, começando pelo da interseção de faces, nas direções
    //@   positivas (esquerda p/ direita ; baixo para cima). Atualiza NodeList no objeto
    //@   initFace.

    //@ acrescenta nós caso sejam superfícies internas (sem elementos de contorno)
//    if (initFace.isInternal()) {
//      createInternalBemNodesAtSuface(model, initFace);
//    }
//    if (finalFace.isInternal()) {
//      createInternalBemNodesAtSuface(model, finalFace);
//    }

    
    // instacia a matriz para receber os nós do volume:
    int size1 = 0;
    int size2 = 0;
    int size3 = 0;
    
    GeometryEdge intersec = initFace.getEdgeIntsersec2Surfaces(bottonFace);
    for (int i = 0; i < initFace.getSurfaceBoundaries().size(); i++) {
      if (initFace.getSurfaceBoundaries().get(i) == intersec) {
        size3 = initFace.getSurfaceBoundaries().get(i).getNodesList().size();
      }
    }
    intersec = initFace.getEdgeIntsersec2Surfaces(leftFace);
    for (int i = 0; i < initFace.getSurfaceBoundaries().size(); i++) {
      if (initFace.getSurfaceBoundaries().get(i) == intersec) {
        size2 = initFace.getSurfaceBoundaries().get(i).getNodesList().size();
      }
    }
    intersec = leftFace.getEdgeIntsersec2Surfaces(bottonFace);
    for (int i = 0; i < leftFace.getSurfaceBoundaries().size(); i++) {
      if (leftFace.getSurfaceBoundaries().get(i) == intersec) {
        size1 = leftFace.getSurfaceBoundaries().get(i).getNodesList().size();
      }
    }
    bemNodesOfVolume = new BemNode[size1][size2][size3];

    
    
    
    //@ poe os nós das faces inicial e final em ordem
    this.orderInitAndFinalFacesBemNodesList(model, initFace, finalFace, leftFace, rightFace, bottonFace, topFace, bemNodesOfVolume);
    
    
    // para cada camanda no plano de leftFace (direção de size3)
    for (int k = 0; k < size3; k++) {
      // para cada camanda no plano de bottonFace (direção de size2)
      for (int j = 0; j < size2; j++) {
        // para cada camanda entre init e finalFace (direção de size1)
        for (Integer i = 1; i < size1 - 1; i++) {
          
          // linha temporária entre primeiro pto de init e finalFaces
          GeometryEdge lineAux = new GeometryLine("lineAux", bemNodesOfVolume[0][j][k], 
              bemNodesOfVolume[bemNodesOfVolume.length - 1][j][k]);
          
          int nodesCount = model.getNumberOfActiveNodes() + 1;   //@ quant. de nós atual no modelo
          
          Integer numIntervInitToFinal = size1 - 1;
          double incr = i.doubleValue() / numIntervInitToFinal.doubleValue();   //@ incremento
          double x = lineAux.getXCoordAt(incr);     //@ Põe coords x,y,z de novo nó, somando fração
          double y = lineAux.getYCoordAt(incr);     //@   anterior à coordenada do ponto inicial.
          double z = lineAux.getZCoordAt(incr);
          
          IPoint3d point = new IPoint3d(x, y, z);
          BemNode nodeBem = new BemNode();
          nodeBem = null;
          //@ checa se coincide com algum nó existente, numa lista de nós possíveis, c/ tolerancia:
          nodeBem = checkCoincidencePointAndNode(point, leftFace.getNodesList(), model, 0.0001);
          if (nodeBem == null) {
            nodeBem = checkCoincidencePointAndNode(point, rightFace.getNodesList(), model, 0.0001);
            if (nodeBem == null) {
              nodeBem = checkCoincidencePointAndNode(point, bottonFace.getNodesList(), 
                  model, 0.0001);
              if (nodeBem == null) {
                nodeBem = checkCoincidencePointAndNode(point, topFace.getNodesList(), 
                    model, 0.0001);
              }
            }
          }
 
          //@ create a new node, if there is not a node in this point
          if (nodeBem == null) {
            nodeBem = new BemNode(point);
            nodeBem.setLabel("" + nodesCount);
            nodesCount++;
            nodeBem.setInternal(true);
            
            BooleanPointValues aux = new BooleanPointValues();    //@ inserida condição de restrição nula em ponto interno, para
            aux.addPointValue(false);                             //@ tentar eliminar problema na extrapolação de valores para os
            aux.addPointValue(false);                             //@ nós geométricos em elem. constantes
            aux.addPointValue(false);
            nodeBem.setNodeValues(Node.RESTRAINTS, aux);
            
            model.add(nodeBem);                           //@ insert the new node in the model
          } // -- end if

          // insert the current node in the matrix of nodes of the volume
          bemNodesOfVolume[i][j][k] = nodeBem;
          
        } //--  enf for (i) : cada camanda entre init e finalFace (direção de size1)
      } //-- end for (j): cada camanda no plano de bottonFace (direção de size2)     
    } //-- end for (k): cada camanda no plano de leftFace (direção de size3)
    
    
    // create cells from the nodes at the array of nodes of current volume:
    
//    int cellCount = model.getElementsList().size() - numBoundElems;
    int cellCount = model.getNumberOfActiveElements() - numBoundElems;

//    // para cada camanda no plano de leftFace (direção de size3)
//    for (int k = 0; k < size3 - 1; k++) {
//      // para cada camanda no plano de bottonFace (direção de size2)
//      for (int j = 0; j < size2 - 1; j++) {
//        // para cada camanda entre init e finalFace (direção de size1)
//        for (int i = 0; i < size1 - 1; i++) {
//    
//          BemElement newCell = new BemElement();
//          if (elementType.equals(Shapes.CONSTANT)) {
//            newCell = new BemConstantElement();
//          }
//          if (elementType.equals(Shapes.CELL_WITH_EMBEDDED_DISCONT)) {    
//            newCell = new Bem3dCellWithEmbeddedDiscont();   //@ --- para quando for implementada célula com descontinuidade
//          }
//
//          newCell.addNode(bemNodesOfVolume[i][j][k]);                 // 1st node
//          newCell.addNode(bemNodesOfVolume[i + 1][j][k]);             // 2nd node
//          newCell.addNode(bemNodesOfVolume[i + 1][j][k + 1]);         // 3rd node
//          newCell.addNode(bemNodesOfVolume[i][j][k + 1]);             // 4th node
//          newCell.addNode(bemNodesOfVolume[i][j + 1][k]);             // 5th node
//          newCell.addNode(bemNodesOfVolume[i + 1][j + 1][k]);         // 6th node
//          newCell.addNode(bemNodesOfVolume[i + 1][j + 1][k + 1]);     // 7th node
//          newCell.addNode(bemNodesOfVolume[i][j + 1][k + 1]);         // 8th node
//
//          cellCount++;
//          newCell.setLabel("C" + cellCount);            // a label for each new cell
//          newCell.setConstitutiveModel(model.getConstitutiveModelsList().get(0));
//          newCell.setAnalysisModel(model.getGlobalAnalysisModel());
//          newCell.setProblemDriver(model.getProblemDriver());
//          newCell.setShape(shape);
//          newCell.setInternal(true);
//          
//          model.add(newCell);
//                    
//        } //--  enf for (i) : cada camanda entre init e finalFace (direção de size1)
//      } //-- end for (j): cada camanda no plano de bottonFace (direção de size2)     
//    } //-- end for (k): cada camanda no plano de leftFace (direção de size3)      

    
    
     
    if (elementType.equals(Shapes.CONSTANT) || elementType.equals(Shapes.LINEAR)|| elementType.equals(Shapes.CELL_WITH_EMBEDDED_DISCONT)) {
      for (int k = 0; k < size3 - 1; k++) {
        // para cada camanda no plano de bottonFace (direção de size2)
        for (int j = 0; j < size2 - 1; j++) {
          // para cada camanda entre init e finalFace (direção de size1)
          for (int i = 0; i < size1 - 1; i++) {
      
            BemElement newCell = new BemElement();
            if (elementType.equals(Shapes.CONSTANT)) {
              newCell = new BemConstantElement();
            }
            if (elementType.equals(Shapes.CELL_WITH_EMBEDDED_DISCONT) || elementType.equals(Shapes.CELL_WITH_EMBEDDED_DISCONT_Q)) {    
              newCell = new Bem3dCellWithEmbeddedDiscont();   //@ --- para célula com descontinuidade
            }
            if (elementType.equals(Shapes.CELL_WITH_EMBEDDED_DISCONT) || elementType.equals(Shapes.CONSTANT) || elementType.equals(Shapes.LINEAR)) {
              newCell.addNode(bemNodesOfVolume[i][j][k]);                 // 1st node
              newCell.addNode(bemNodesOfVolume[i + 1][j][k]);             // 2nd node
              newCell.addNode(bemNodesOfVolume[i + 1][j][k + 1]);         // 3rd node
              newCell.addNode(bemNodesOfVolume[i][j][k + 1]);             // 4th node
              newCell.addNode(bemNodesOfVolume[i][j + 1][k]);             // 5th node
              newCell.addNode(bemNodesOfVolume[i + 1][j + 1][k]);         // 6th node
              newCell.addNode(bemNodesOfVolume[i + 1][j + 1][k + 1]);     // 7th node
              newCell.addNode(bemNodesOfVolume[i][j + 1][k + 1]);         // 8th node
            }
            cellCount++;
            newCell.setLabel("C" + cellCount);            // a label for each new cell
            newCell.setConstitutiveModel(model.getConstitutiveModelsList().get(0));
            newCell.setAnalysisModel(model.getGlobalAnalysisModel());
            newCell.setProblemDriver(model.getProblemDriver());
            newCell.setShape(shape);
            newCell.setInternal(true);
            model.add(newCell);
          } //--  enf for (i) : cada camanda entre init e finalFace (direção de size1)
        } //-- end for (j): cada camanda no plano de bottonFace (direção de size2)     
      } //-- end for (k): cada camanda no plano de leftFace (direção de size3) 
    }

    
   if (elementType.equals(Shapes.CELL_WITH_EMBEDDED_DISCONT_Q) || elementType.equals(Shapes.CONSTANT_Q)) {    
     for (int k = 0; k <= ((size3 - 1) / 2); k = k + 2) {
       // para cada camanda no plano de bottonFace (direção de size2)
       for (int j = 0; j <= ((size2 - 1) / 2); j = j + 2) {
         // para cada camanda entre init e finalFace (direção de size1)
         for (int i = 0; i <= ((size1 - 1) / 2); i = i + 2) {
     
           BemElement newCell = new BemElement();
           if (elementType.equals(Shapes.CONSTANT_Q)) {
             newCell = new BemConstantElement();
           }
           if (elementType.equals(Shapes.CELL_WITH_EMBEDDED_DISCONT_Q)) {    
             newCell = new Bem3dCellWithEmbeddedDiscont();   //@ --- para célula com descontinuidade
           }
           
           if (elementType.equals(Shapes.CELL_WITH_EMBEDDED_DISCONT_Q) || elementType.equals(Shapes.CONSTANT_Q)) {
             newCell.addNode(bemNodesOfVolume[i][j][k]);                 // 1st node
             newCell.addNode(bemNodesOfVolume[i + 2][j][k]);             // 2nd node
             newCell.addNode(bemNodesOfVolume[i + 2][j][k + 2]);         // 3rd node
             newCell.addNode(bemNodesOfVolume[i][j][k + 2]);             // 4th node
             newCell.addNode(bemNodesOfVolume[i][j + 2][k]);             // 5th node
             newCell.addNode(bemNodesOfVolume[i + 2][j + 2][k]);         // 6th node
             newCell.addNode(bemNodesOfVolume[i + 2][j + 2][k + 2]);     // 7th node
             newCell.addNode(bemNodesOfVolume[i][j + 2][k + 2]);         // 8th node
             newCell.addNode(bemNodesOfVolume[i + 1][j][k]);             // 9th node
             newCell.addNode(bemNodesOfVolume[i + 2][j][k + 1]);         // 10th node
             newCell.addNode(bemNodesOfVolume[i + 1][j][k + 2]);         // 11th node
             newCell.addNode(bemNodesOfVolume[i][j][k + 1]);             // 12th node
             newCell.addNode(bemNodesOfVolume[i + 1][j+2][k]);           // 13th node
             newCell.addNode(bemNodesOfVolume[i + 2][j+2][k + 1]);       // 14th node
             newCell.addNode(bemNodesOfVolume[i + 1][j+2][k + 2]);       // 15th node
             newCell.addNode(bemNodesOfVolume[i][j+2][k + 1]);           // 16th node
             newCell.addNode(bemNodesOfVolume[i][j+1][k]);               // 17th node
             newCell.addNode(bemNodesOfVolume[i + 2][j+1][k]);           // 18th node
             newCell.addNode(bemNodesOfVolume[i + 2][j+1][k + 2]);       // 19th node
             newCell.addNode(bemNodesOfVolume[i][j+1][k + 2]);           // 20th node
           }
           cellCount++;
           newCell.setLabel("C" + cellCount);            // a label for each new cell
           newCell.setConstitutiveModel(model.getConstitutiveModelsList().get(0));
           newCell.setAnalysisModel(model.getGlobalAnalysisModel());
           newCell.setProblemDriver(model.getProblemDriver());
           newCell.setShape(shape);
           newCell.setInternal(true);
           model.add(newCell);
                      
         } //--  enf for (i) : cada camanda entre init e finalFace (direção de size1)
       } //-- end for (j): cada camanda no plano de bottonFace (direção de size2)     
     } //-- end for (k): cada camanda no plano de leftFace (direção de size3)      

   }
    
  }  // -------------------------------------------------------------------------end of: createVolumeMesh
    

  /**.
   * a -------------------------------------------------------------------------------------------
   * @param model A BemModel
   * @param theSurface A GeometrySurface
   */
  public static void createInternalBemNodesAtSuface(BemModel model, GeometrySurface theSurface) {
    
    ArrayList<Node> backBoard = theSurface.getSurfaceBoundaries().get(0).getNodesList();
    ArrayList<Node> rightBoard = theSurface.getSurfaceBoundaries().get(1).getNodesList();
    ArrayList<Node> leftBoard = theSurface.getSurfaceBoundaries().get(3).getNodesList();
    
    // makes the order of nodes in directions back -> front and left -> right, inside the lists
    if (backBoard.get(0) != leftBoard.get(0)) {
      Collections.reverse(leftBoard);
    }
    if (backBoard.get(0) == rightBoard.get(0)) {
      Collections.reverse(rightBoard);
    }
    
    int nodesCount = model.getNumberOfNodes() + 1;
    Integer numNodesLtoR = backBoard.size();
    Integer numNodesBtoF = leftBoard.size();
    
    
    for (int i = 1; i < numNodesBtoF - 1; i++) {
      
      GeometryLine lineAux = new GeometryLine("aLine", leftBoard.get(i).getPoint(), rightBoard.get(i).getPoint());
      
      for (Integer j = 1; j < (numNodesLtoR - 1); j++) {

        double incr = j.doubleValue() / (numNodesLtoR.doubleValue() - 1);

        double x = lineAux.getXCoordAt(incr);     //@ Put coords x,y,z of new node, adding xi to coords of initial point
        double y = lineAux.getYCoordAt(incr);    
        double z = lineAux.getZCoordAt(incr);

        BemNode n = new BemNode(new IPoint3d(x, y, z));
        n.setLabel("" + nodesCount);
        nodesCount++;
        model.add(n);                   //@ insert the new node to the model
        n.setInternal(true);
      } //-- for j (each node of line, de L to R)
    } //-- for i (each line, de B to F)

  } //--- end of:   createInternalNodesAtSuface  -------------------------------------------------
  
  

  /**
   * checkCoincidencePointAndNode: check if is there a node placed at a given point, from a given list of nodes.
   * @param point An IPoint3d
   * @param listNodes An ArrayList of Node.
   * @param toler A double (arbitrary small)
   * @return A BemNode or Null if there is no coincidence
   */
  public static BemNode checkCoincidencePointAndNode(IPoint3d point, ArrayList<Node> listNodes, BemModel model, double toler) {

    double x1 = point.getX();
    double y1 = point.getY();
    double z1 = point.getZ();
    BemNode nodeB = new BemNode();
    nodeB = null;
    for (int i = 0; i < listNodes.size(); i++) {
      BemNode node = (BemNode) model.getNode(listNodes.get(i).getLabel());
      if (((node.getX() > x1 - toler) & (node.getX() < x1 + toler)) && ((node.getY() > y1 - toler) & (node.getY() < y1 + toler))
          && ((node.getZ() > z1 - toler) & (node.getZ() < z1 + toler))) {
        nodeB = node;
      }
    } //-- end:  for
    return nodeB;
  }  //--- enf of :    checkCoincidencePointAndNode  --------------------------------------------
  
  
  
  
  /**.
   * a -------------------------------------------------------------------------------------------
   */
  public void orderInitAndFinalFacesBemNodesList(BemModel model, GeometrySurface initFace, 
      GeometrySurface finalFace, GeometrySurface leftFace, GeometrySurface rightFace, 
      GeometrySurface bottonFace, GeometrySurface topFace, BemNode[][][] bemNodesOfVolume) {
    
    ArrayList<Node> backBoard = new ArrayList<Node>();
    ArrayList<Node> rightBoard = new ArrayList<Node>();
    ArrayList<Node> leftBoard = new ArrayList<Node>();
    ArrayList<Node> topBoard = new ArrayList<Node>();
    
    // para a Face Inicial do volume :  *****
    
    BemNode node1 = getNodeIntersec3Sufaces(initFace, leftFace, bottonFace);
    BemNode node2 = getNodeIntersec3Sufaces(initFace, rightFace, bottonFace);
    BemNode node3 = getNodeIntersec3Sufaces(initFace, rightFace, topFace);
    BemNode node4 = getNodeIntersec3Sufaces(initFace, leftFace, topFace);
     
    for (int i = 0; i < initFace.getSurfaceBoundaries().size(); i++) {

      int vert = initFace.getSurfaceBoundaries().get(i).getNodesList().size();
      
      if (((initFace.getSurfaceBoundaries().get(i).getNodesList().get(0) == node1)
          && (initFace.getSurfaceBoundaries().get(i).getNodesList().get(vert - 1) == node2)) 
          || ((initFace.getSurfaceBoundaries().get(i).getNodesList().get(0) == node2) 
          && (initFace.getSurfaceBoundaries().get(i).getNodesList().get(vert - 1) == node1))) {
        backBoard = initFace.getSurfaceBoundaries().get(i).getNodesList();
      }
      if (((initFace.getSurfaceBoundaries().get(i).getNodesList().get(0) == node2)
          && (initFace.getSurfaceBoundaries().get(i).getNodesList().get(vert - 1) == node3))
          || ((initFace.getSurfaceBoundaries().get(i).getNodesList().get(0) == node3)
          && (initFace.getSurfaceBoundaries().get(i).getNodesList().get(vert - 1) == node2))) {
        rightBoard = initFace.getSurfaceBoundaries().get(i).getNodesList();
      }
      if (((initFace.getSurfaceBoundaries().get(i).getNodesList().get(0) == node3)
          && (initFace.getSurfaceBoundaries().get(i).getNodesList().get(vert - 1) == node4))
          || ((initFace.getSurfaceBoundaries().get(i).getNodesList().get(0) == node4)
          && (initFace.getSurfaceBoundaries().get(i).getNodesList().get(vert - 1) == node3))) {
        topBoard = initFace.getSurfaceBoundaries().get(i).getNodesList();
      }
      if (((initFace.getSurfaceBoundaries().get(i).getNodesList().get(0) == node1)
          && (initFace.getSurfaceBoundaries().get(i).getNodesList().get(vert - 1) == node4))
          || ((initFace.getSurfaceBoundaries().get(i).getNodesList().get(0) == node4)
          && (initFace.getSurfaceBoundaries().get(i).getNodesList().get(vert - 1) == node1))) {
        leftBoard = initFace.getSurfaceBoundaries().get(i).getNodesList();
      }
    } //-- end for (i) cada borda da face init
    
    Integer numNodesLtoR = backBoard.size(); 
    
    // garante ordem dos nós nas direções de back -> front e de left -> right nas listas
    if ((backBoard.get(0) != leftBoard.get(0)) && (backBoard.get(numNodesLtoR - 1) != leftBoard.get(0))) {
      Collections.reverse(leftBoard);
    }
    if ((backBoard.get(numNodesLtoR - 1) != rightBoard.get(0)) && (backBoard.get(0) != rightBoard.get(0))) {
      Collections.reverse(rightBoard);
    }
    if (leftBoard.get(0) != backBoard.get(0)) {
      Collections.reverse(backBoard);
    }
    if (leftBoard.get(leftBoard.size() - 1) != topBoard.get(0)) {
      Collections.reverse(topBoard);
    }
    
    Integer numNodesBtoF = leftBoard.size();
    
    // aloca nós das bordas de initFace na matriz de nós do volume
    for (int k = 0; k < numNodesLtoR; k++) {
      bemNodesOfVolume[0][0][k] = (BemNode) backBoard.get(k);
    }
    for (int j = 1; j < numNodesBtoF - 1; j++) {
      bemNodesOfVolume[0][j][0] = (BemNode) leftBoard.get(j);
      bemNodesOfVolume[0][j][numNodesLtoR - 1] = (BemNode) rightBoard.get(j);
    }
    for (int k = 0; k < numNodesLtoR; k++) {
      bemNodesOfVolume[0][numNodesBtoF - 1][k] = (BemNode) topBoard.get(k);
    }

    
    // coloca os nós da superfície inicial na matriz de nós do volume
    // para cada linha paralela a L-R 
    int numNodeBem = model.getNodesList().size();
    for (int i = 1; i < numNodesBtoF - 1; i++) {
      GeometryLine lineAux = new GeometryLine("aLine", leftBoard.get(i).getPoint(), rightBoard.get(i).getPoint());
      // para cada nó  intermediário da esquerda pra direita :
      for (Integer j = 1; j < (numNodesLtoR - 1); j++) {
        double incr = j.doubleValue() / (numNodesLtoR.doubleValue() - 1);
        double x = lineAux.getXCoordAt(incr);     //@ Põe coords x,y,z de novo nó, somando xi
        double y = lineAux.getYCoordAt(incr);     //@   anterior à coordenada do ponto inicial.
        double z = lineAux.getZCoordAt(incr);
        IPoint3d point = new IPoint3d(x, y, z);
        BemNode nodeBem = new BemNode();
        nodeBem = checkCoincidencePointAndNode(point, model.getNodesList(), model, 0.001);
        if (nodeBem == null) {
          nodeBem = new BemNode(point);
          numNodeBem++;
          nodeBem.setLabel("" + numNodeBem);
          nodeBem.setInternal(true);
          
          BooleanPointValues aux = new BooleanPointValues();    //@ inserida condição de restrição nula em ponto interno, para
          aux.addPointValue(false);                             //@ tentar eliminar problema na extrapolação de valores para os
          aux.addPointValue(false);                             //@ nós geométricos em elem. constantes (01fev22)
          aux.addPointValue(false);
          nodeBem.setNodeValues(Node.RESTRAINTS, aux);  
          
          model.add(nodeBem);
        }
        bemNodesOfVolume[0][i][j] = (BemNode) nodeBem;        
      } //-- end for  (j)  cada nó  intermediário da esquerda pra direita
    } //-- end for  (i)  cada linha paralela ao sentido L-R
      

    // para a Face Final do volume :  *****
    
    // alinha as faces inicial e final:
    node1 = getNodeIntersec3Sufaces(finalFace, leftFace, bottonFace);
    node2 = getNodeIntersec3Sufaces(finalFace, rightFace, bottonFace);
    node3 = getNodeIntersec3Sufaces(finalFace, rightFace, topFace);
    node4 = getNodeIntersec3Sufaces(finalFace, leftFace, topFace);
     
    for (int i = 0; i < finalFace.getSurfaceBoundaries().size(); i++) {

      int vert = finalFace.getSurfaceBoundaries().get(i).getNodesList().size();
      
      if (((finalFace.getSurfaceBoundaries().get(i).getNodesList().get(0) == node1)
          && (finalFace.getSurfaceBoundaries().get(i).getNodesList().get(vert - 1) == node2)) 
          || ((finalFace.getSurfaceBoundaries().get(i).getNodesList().get(0) == node2) 
          && (finalFace.getSurfaceBoundaries().get(i).getNodesList().get(vert - 1) == node1))) {
        backBoard = finalFace.getSurfaceBoundaries().get(i).getNodesList();
      }
      if (((finalFace.getSurfaceBoundaries().get(i).getNodesList().get(0) == node2)
          && (finalFace.getSurfaceBoundaries().get(i).getNodesList().get(vert - 1) == node3))
          || ((finalFace.getSurfaceBoundaries().get(i).getNodesList().get(0) == node3)
          && (finalFace.getSurfaceBoundaries().get(i).getNodesList().get(vert - 1) == node2))) {
        rightBoard = finalFace.getSurfaceBoundaries().get(i).getNodesList();
      }
      if (((finalFace.getSurfaceBoundaries().get(i).getNodesList().get(0) == node3)
          && (finalFace.getSurfaceBoundaries().get(i).getNodesList().get(vert - 1) == node4))
          || ((finalFace.getSurfaceBoundaries().get(i).getNodesList().get(0) == node4)
          && (finalFace.getSurfaceBoundaries().get(i).getNodesList().get(vert - 1) == node3))) {
        topBoard = finalFace.getSurfaceBoundaries().get(i).getNodesList();
      }
      if (((finalFace.getSurfaceBoundaries().get(i).getNodesList().get(0) == node1)
          && (finalFace.getSurfaceBoundaries().get(i).getNodesList().get(vert - 1) == node4))
          || ((finalFace.getSurfaceBoundaries().get(i).getNodesList().get(0) == node4)
          && (finalFace.getSurfaceBoundaries().get(i).getNodesList().get(vert - 1) == node1))) {
        leftBoard = finalFace.getSurfaceBoundaries().get(i).getNodesList();
      }
    } //-- end for (i) cada borda da face final
    
    
    // garante ordem dos nós nas direções de back -> front e de left -> right nas listas
    if ((backBoard.get(0) != leftBoard.get(0)) && (backBoard.get(numNodesLtoR - 1) != leftBoard.get(0))) {
      Collections.reverse(leftBoard);
    }
    if ((backBoard.get(numNodesLtoR - 1) != rightBoard.get(0)) && (backBoard.get(0) != rightBoard.get(0))) {
      Collections.reverse(rightBoard);
    }
    if (leftBoard.get(0) != backBoard.get(0)) {
      Collections.reverse(backBoard);
    }
    if (leftBoard.get(leftBoard.size() - 1) != topBoard.get(0)) {
      Collections.reverse(topBoard);
    }
    

    // numero de nós entre a face inicial e final do volume, inclusive.
    GeometryEdge initToFinal = leftFace.getEdgeIntsersec2Surfaces(bottonFace);
    int numNodesItoFfaces = initToFinal.getNodesList().size();
    
    // aloca nós das bordas de finalFace na matriz de nós do volume
    for (int k = 0; k < numNodesLtoR; k++) {
      bemNodesOfVolume[numNodesItoFfaces - 1][0][k] = (BemNode) backBoard.get(k);
    }
    for (int j = 1; j < numNodesBtoF - 1; j++) {
      bemNodesOfVolume[numNodesItoFfaces - 1][j][0] = (BemNode) leftBoard.get(j);
      bemNodesOfVolume[numNodesItoFfaces - 1][j][numNodesLtoR - 1] = (BemNode) rightBoard.get(j);
    }
    for (int k = 0; k < numNodesLtoR; k++) {
      bemNodesOfVolume[numNodesItoFfaces - 1][numNodesBtoF - 1][k] = (BemNode) topBoard.get(k);
    }
    
    
    // coloca os nós da superfície final na matriz de nós do volume
    // para cada linha paralela a L-R 
    for (int i = 1; i < numNodesBtoF - 1; i++) {
      GeometryLine lineAux = new GeometryLine("aLine", leftBoard.get(i).getPoint(), rightBoard.get(i).getPoint());
      // para cada nó  intermediário da esquerda pra direita :
      for (Integer j = 1; j < (numNodesLtoR - 1); j++) {
        double incr = j.doubleValue() / (numNodesLtoR.doubleValue() - 1);
        double x = lineAux.getXCoordAt(incr);     //@ Põe coords x,y,z de novo nó, somando xi
        double y = lineAux.getYCoordAt(incr);     //@   anterior à coordenada do ponto inicial.
        double z = lineAux.getZCoordAt(incr);
        IPoint3d point = new IPoint3d(x, y, z);
        BemNode nodeBem = new BemNode();
        nodeBem = checkCoincidencePointAndNode(point, model.getNodesList(), model, 0.001);
        if (nodeBem == null) {
          nodeBem = new BemNode(point);
          numNodeBem++;
          nodeBem.setLabel("" + numNodeBem);
          nodeBem.setInternal(true);
          
          BooleanPointValues aux = new BooleanPointValues();    //@ inserida condição de restrição nula em ponto interno, para
          aux.addPointValue(false);                             //@ tentar eliminar problema na extrapolação de valores para os
          aux.addPointValue(false);                             //@ nós geométricos em elem. constantes (01fev22)
          aux.addPointValue(false);
          nodeBem.setNodeValues(Node.RESTRAINTS, aux);  
          
          model.add(nodeBem);
        }
        bemNodesOfVolume[numNodesItoFfaces - 1][i][j] = (BemNode) nodeBem;
      } //-- end for  (j)  cada nó  intermediário da esquerda pra direita
    } //-- end for  (i)  cada linha paralela ao sentido L-R
    
  } //---- end of :   orderInitAndFinalFacesBemNodesList -----------------------------------------
  
  
  
  /**
   * getNodeIntersec3Sufaces : find BemNode placed in the intersection of 3 sufaces.
   * @param face1 A GeometrySurface
   * @param face2 A GeometrySurface
   * @param face3 A GeometrySurface
   * @return A Sring (common node label)
   */
  public static BemNode getNodeIntersec3Sufaces(GeometrySurface face1, 
      GeometrySurface face2, GeometrySurface face3) {
    
    BemNode commonNode = new BemNode();
    
    for (int i = 0; i < face1.getNodesList().size(); i++) {
      for (int j = 0; j < face2.getNodesList().size(); j++) {
        for (int k = 0; k < face3.getNodesList().size(); k++) {
          
          if (face1.getNodesList().get(i).equals(face2.getNodesList().get(j))
              && face1.getNodesList().get(i).equals(face3.getNodesList().get(k))) {
            commonNode = (BemNode) face1.getNodesList().get(i);
            k = face3.getNodesList().size();
            j = face2.getNodesList().size();
            i = face1.getNodesList().size();
          }
        }
      }
    }
    return commonNode;
  }  // --- end of :   getCornerIntersec3Sufaces
  
  
}  //============================================================================================== end of:   class VolumeMeshing