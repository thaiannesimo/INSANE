package br.ufmg.dees.insane.predefinedmodels.meshing;

import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryEdge;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryLine;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometrySurface;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryVolume;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;
import java.util.Collections;


public class VolumeMeshing {
  
  //@ superficies locais que delimitam o volume geometrico em estudo
  private GeometrySurface initFace;
  private GeometrySurface finalFace;
  private GeometrySurface rightFace;
  private GeometrySurface leftFace;
  private GeometrySurface topFace;
  private GeometrySurface bottonFace;
  
  public ArrayList<BemNode> nodesAtVolume = new ArrayList<BemNode>();

  public BemNode[][][] bemNodesOfVolume;
  
  public VolumeMeshing() {
  }


  
  /**.
   * a -------------------------------------------------------------------------------------------- 
   * @param model A BemModel
   * @param vol A GeometryVolume
   */
  public void createVolumeMesh(BemModel model, GeometryVolume vol) {
    
    String elementType = Shapes.get3DElementType(vol.getElementType());
    String elementGeometry = Shapes.get3DElementGeometry(vol.getElementGeometry());
    Shape shape = Shapes.getShapeForMeshGeneration(Shapes.VOLUME, elementType, elementGeometry, 
        model);
      
    //@  As superfícies que delimitam o volume
    //    ArrayList<GeometrySurface> volBoundaries = vol.getVolumeBoundaries();  

    //@ aloca os elementos das superfícies geometricas que delimitam o volume nos objetos
    
    GeometrySurface initFace = vol.getVolumeBoundaries().get(0);
    GeometrySurface finalFace = vol.getVolumeBoundaries().get(1);
    GeometrySurface leftFace = vol.getVolumeBoundaries().get(2);
    GeometrySurface rightFace = vol.getVolumeBoundaries().get(3);
    GeometrySurface topFace = vol.getVolumeBoundaries().get(4);
    GeometrySurface bottonFace = vol.getVolumeBoundaries().get(5);
    
    
    
    //@ temporário, para linhas divididas em um elemento apenas: ----------------------------------
    
//    ArrayList<BemNode> incid = new ArrayList<BemNode>();
//    incid.add((BemNode) model.getNode(getNodeIntersec3Sufaces(initFace, leftFace, bottonFace)));
//    incid.add((BemNode) model.getNode(getNodeIntersec3Sufaces(initFace, rightFace, bottonFace))); 
//    incid.add((BemNode) model.getNode(getNodeIntersec3Sufaces(initFace, leftFace, topFace)));
//    incid.add((BemNode) model.getNode(getNodeIntersec3Sufaces(initFace, rightFace, topFace)));
//    incid.add((BemNode) model.getNode(getNodeIntersec3Sufaces(finalFace, leftFace, bottonFace)));
//    incid.add((BemNode) model.getNode(getNodeIntersec3Sufaces(finalFace, rightFace, bottonFace)));
//    incid.add((BemNode) model.getNode(getNodeIntersec3Sufaces(finalFace, leftFace, topFace)));
//    incid.add((BemNode) model.getNode(getNodeIntersec3Sufaces(finalFace, rightFace, topFace)));
//
//    BemElement newCell = new BemElement();
//    int elementsCount = model.getElementsList().size() + 1;
//    newCell.setLabel("E" + elementsCount + "-Cell");
//    elementsCount++;
//    
//    newCell.setConstitutiveModel(model.getConstitutiveModelsList().get(0));
//    newCell.setAnalysisModel(model.getGlobalAnalysisModel());
//    newCell.setProblemDriver(model.getProblemDriver());
//    newCell.setShape(shape);
//    newCell.setInternal(true);
//    
//    model.add(newCell);                           //@ insere o novo nó no modelo
//    
//    if (initFace.getNodesList().size() == 4 && leftFace.getNodesList().size() == 4) {
//      return;
//    }

    //@ fim do temporário ------------------------------------------------------------------------
    
    
    
         
    //@ coloca os nós da face em ordem, começando pelo da interseção de faces, nas direções
    //@   positivas (esquerda p/ direita ; baixo para cima). Atualiza NodeList no objeto
    //@   initFace.

    //@ acrescenta nós caso sejam superfícies internas (sem elementos de contorno)
    if (initFace.isInternal()) {
      createInternalBemNodesAtSuface(model, initFace);
    }
    if (finalFace.isInternal()) {
      createInternalBemNodesAtSuface(model, finalFace);
    }

    // instacia a matriz para receber os nós do volume:
    int size1 = 0;
    int size2 = initFace.getSurfaceBoundaries().get(0).getNodesList().size();
    int size3 = initFace.getSurfaceBoundaries().get(1).getNodesList().size();
    for (int i = 0; i < leftFace.getSurfaceBoundaries().size(); i++) {
      if (leftFace.getSurfaceBoundaries().get(i) 
          == leftFace.getEdgeIntsersec2Surfaces(bottonFace)) {
        size1 = leftFace.getSurfaceBoundaries().get(i).getNodesList().size();
      }
    }
    bemNodesOfVolume = new BemNode[size1][size2][size3];
    
    //@ poe os nós das faces inicial e final em ordem
    this.orderInitAndFinalFacesBemNodesList(model);
    
    
    // para cada camanda no plano de leftFace (direção de size3)
    for (int k = 0; k < size3; k++) {
      // para cada camanda no plano de bottonFace (direção de size2)
      for (int j = 0; j < size2; j++) {
        // para cada camanda entre init e finalFace (direção de size1)
        for (Integer i = 1; i < size1 - 1; i++) {
          
          // linha temporária entre primeiro pto de init e finalFaces
          GeometryEdge lineAux = new GeometryLine("lineAux", initFace
              .getNodesList().get(0).getPoint(), finalFace.getNodesList().get(0).getPoint());
          
          int nodesCount = model.getNumberOfActiveNodes() + 1;   //@ quant. de nós atual no modelo
          
          Integer numIntervInitToFinal = size1 - 2;
          double incr = i.doubleValue() / numIntervInitToFinal.doubleValue();   //@ incremento
          double x = lineAux.getXCoordAt(incr);     //@ Põe coords x,y,z de novo nó, somando fração
          double y = lineAux.getYCoordAt(incr);     //@   anterior à coordenada do ponto inicial.
          double z = lineAux.getZCoordAt(incr);
          
          IPoint3d point = new IPoint3d(x, y, z);
          BemNode nodeBem = new BemNode();
          //@ checa se coincide com algum nó existente, numa lista de nós possíveis, c/ tolerancia:
          nodeBem = checkCoincidencePointAndNode(point, leftFace.getNodesList(), model, 0.001);
          nodeBem = checkCoincidencePointAndNode(point, rightFace.getNodesList(), model, 0.001);
          nodeBem = checkCoincidencePointAndNode(point, bottonFace.getNodesList(), model, 0.001);
          nodeBem = checkCoincidencePointAndNode(point, topFace.getNodesList(), model, 0.001);

          //@ cria o nó se não houver nenhum nó existente nesse ponto
          if (nodeBem != null) {
            nodeBem.setPoint(point);
            nodeBem.setLabel("" + nodesCount);
            nodesCount++;
            model.add(nodeBem);                           //@ insere o novo nó no modelo
            ((BemNode) nodeBem).setInternal(true);
          } // -- end if

          // coloca o nó da vez na matriz de nós do volume
          bemNodesOfVolume[i][j][k] = nodeBem;
          
        } //--  enf for (i) : cada camanda entre init e finalFace (direção de size1)
      } //-- end for (j): cada camanda no plano de bottonFace (direção de size2)     
    } //-- end for (k): cada camanda no plano de leftFace (direção de size3)
    
    
    // cria as células a partir dos nós da matriz de nós do volume:
    
    int cellCount = 0;
    BemElement newCell = new BemElement();

    // para cada camanda no plano de leftFace (direção de size3)
    for (int k = 0; k < size3; k++) {
      // para cada camanda no plano de bottonFace (direção de size2)
      for (int j = 0; j < size2; j++) {
        // para cada camanda entre init e finalFace (direção de size1)
        for (int i = 0; i < size1; i++) {
    
          newCell.addNode(bemNodesOfVolume[i][j][k]);
          newCell.addNode(bemNodesOfVolume[i + 1][j][k]);
          newCell.addNode(bemNodesOfVolume[i][j][k + 1]);
          newCell.addNode(bemNodesOfVolume[i + 1][j][k + 1]);
          newCell.addNode(bemNodesOfVolume[i][j + 1][k]);
          newCell.addNode(bemNodesOfVolume[i + 1][j + 1][k]);
          newCell.addNode(bemNodesOfVolume[i][j + 1][k + 1]);
          newCell.addNode(bemNodesOfVolume[i + 1][j + 1][k + 1]);
    
          newCell.setLabel("C" + cellCount);            // nome para a célula
          cellCount++;                  
          newCell.setConstitutiveModel(model.getConstitutiveModelsList().get(0));
          newCell.setAnalysisModel(model.getGlobalAnalysisModel());
          newCell.setProblemDriver(model.getProblemDriver());
          newCell.setShape(shape);
          newCell.setInternal(true);
          
          model.add(newCell);
          
        } //--  enf for (i) : cada camanda entre init e finalFace (direção de size1)
      } //-- end for (j): cada camanda no plano de bottonFace (direção de size2)     
    } //-- end for (k): cada camanda no plano de leftFace (direção de size3)      

    
//    Para cada nó da face 1
//        cria linha temporária ligando nó da initFace com nó da finalFace respectivo
//        // GeometryEdge lineTemp = new GeometryLine("lineTemp", ptInitial, ptFinal);
//        Identifica edge que coincide com nós 1 da initFace e finalFace, e pega quantidade de nós
//        Para essa quantidade de nós:
//              divide a linha temporária em tantos pontos
//              Para cada ponto, no sentido de initFace para finalFace:
//                   verifica se coincide com nó existente, e armazena o nome em lista layerBemNodes
//                   se não coincide, criar o nó, e colocar na lista layerBemNodes
//        vai pro proximo ponto 
//    vai pro próximo nó da face 1, até o último
//    terminado, todos nós necessários já estarão listados em: initFace, finalFace e layerBemModes
//    iniciar criacao das celulas 3d
    
    
      
    
  }  // =================================================  fim metodo: createVolumeMesh
    

  /**.
   * a -------------------------------------------------------------------------------------------
   * @param model A BemModel
   * @param theSurface A GeometrySurface
   */
  public static void createInternalBemNodesAtSuface(BemModel model, GeometrySurface theSurface) {
    
    ArrayList<Node> backBoard = theSurface.getSurfaceBoundaries().get(0).getNodesList();
    ArrayList<Node> rightBoard = theSurface.getSurfaceBoundaries().get(1).getNodesList();
    ArrayList<Node> leftBoard = theSurface.getSurfaceBoundaries().get(3).getNodesList();
    
    // garante ordem dos nós nas direções de back -> front e de left -> right nas listas
    if (backBoard.get(0) != leftBoard.get(0)) {
      Collections.reverse(leftBoard);
    }
    if (backBoard.get(0) == rightBoard.get(0)) {
      Collections.reverse(rightBoard);
    }
    
    int nodesCount = model.getNumberOfNodes() + 1;
    Integer numNodesLtoR = backBoard.size();
    Integer numNodesBtoF = leftBoard.size();
    
    
    for (int i = 1; i < numNodesBtoF; i++) {
      
      GeometryLine lineAux = new GeometryLine("aLine", 
          leftBoard.get(i - 1).getPoint(), rightBoard.get(i - 1).getPoint());
      
      for (Integer j = 1; j < (numNodesLtoR - 1); j++) {

        double incr = j.doubleValue() / (numNodesLtoR.doubleValue() - 2);

        double x = lineAux.getXCoordAt(incr);     //@ Põe coords x,y,z de novo nó, somando xi
        double y = lineAux.getYCoordAt(incr);     //@   anterior à coordenada do ponto inicial.
        double z = lineAux.getZCoordAt(incr);

        BemNode n = new BemNode(new IPoint3d(x, y, z));
        n.setLabel("" + nodesCount);
        nodesCount++;
        model.add(n);                   //@ insere o novo nó no modelo
        n.setInternal(true);
      } //-- for j (cada no da linha, de L to R)
    } //-- for i (cada linha, de B to F)

  } //--- end of:   createInternalNodesAtSuface  -------------------------------------------------
  
  

  /**.
   * a -------------------------------------------------------------------------------------------
   * @param point An IPoint3d
   * @param listNodes An ArrayList of Node.
   * @param toler A double (arbitrary small)
   * @return A BemNode or Null if there is no coincidence
   */
  public static BemNode checkCoincidencePointAndNode(IPoint3d point, ArrayList<Node> listNodes, 
      BemModel model, double toler) {

    double x1 = point.getX();
    double y1 = point.getY();
    double z1 = point.getZ();
    BemNode nodeB = new BemNode();
    
    for (int i = 0; i < listNodes.size(); i++) {
      BemNode node = (BemNode) model.getNode(listNodes.get(i).getLabel());
      if (((node.getX() > x1 - toler) & (node.getX() < x1 + toler))
          && ((node.getY() > y1 - toler) & (node.getY() < y1 + toler))
          && ((node.getZ() > z1 - toler) & (node.getZ() < z1 + toler))) {
        nodeB = node;
      }
    } //-- end:  for
    return nodeB;
  }  //--- enf of :    checkCoincidencePointAndNode  --------------------------------------------
  
  
  
  
  /**.
   * a -------------------------------------------------------------------------------------------
   */
  public void orderInitAndFinalFacesBemNodesList(BemModel model) {
    
    GeometrySurface ordSurface = new GeometrySurface();

    ArrayList<Node> backBoard = initFace.getSurfaceBoundaries().get(0).getNodesList();
    ArrayList<Node> rightBoard = initFace.getSurfaceBoundaries().get(1).getNodesList();
    ArrayList<Node> leftBoard = initFace.getSurfaceBoundaries().get(3).getNodesList();

    Integer numNodesLtoR = backBoard.size(); 
    Integer numNodesBtoF = leftBoard.size();
    
    // para a Face Inicial do volume :  finalFace: *****
    
    // garante ordem dos nós nas direções de back -> front e de left -> right nas listas
    if (backBoard.get(0) != leftBoard.get(0)) {
      Collections.reverse(leftBoard);
    }
    if (backBoard.get(0) == rightBoard.get(0)) {
      Collections.reverse(rightBoard);
    }

    // aloca nós das bordas de initFace na matriz de nós do volume
    for (int i = 0; i < numNodesLtoR; i++) {
      bemNodesOfVolume[0][0][i] = (BemNode) backBoard.get(i);
    }
    for (int i = 0; i < numNodesBtoF; i++) {
      bemNodesOfVolume[0][i][0] = (BemNode) leftBoard.get(i);
      bemNodesOfVolume[0][i][numNodesLtoR] = (BemNode) rightBoard.get(i);
    }

    // coloca os nós da superfície inicial na matriz de nós do volume
    // para cada linha paralela a L-R 
    for (int i = 1; i < numNodesBtoF; i++) {
      GeometryLine lineAux = new GeometryLine("aLine", 
          leftBoard.get(i).getPoint(), rightBoard.get(i).getPoint());
      // para cada nó  intermediário da esquerda pra direita :
      for (Integer j = 1; j < (numNodesLtoR - 1); j++) {
        double incr = j.doubleValue() / (numNodesLtoR.doubleValue() - 2);
        double x = lineAux.getXCoordAt(incr);     //@ Põe coords x,y,z de novo nó, somando xi
        double y = lineAux.getYCoordAt(incr);     //@   anterior à coordenada do ponto inicial.
        double z = lineAux.getZCoordAt(incr);
        IPoint3d point = new IPoint3d(x, y, z);
        BemNode nodeBem = new BemNode();
        nodeBem = checkCoincidencePointAndNode(point, leftFace.getNodesList(), model, 0.001);
        if (nodeBem != null) {
          bemNodesOfVolume[0][i][j] = (BemNode) nodeBem;
        }
      } //-- end for  (j)  cada nó  intermediário da esquerda pra direita
    } //-- end for  (i)  cada linha paralela ao sentido L-R
      

    // para a Face Final do volume :  finalFace:  *****
    
    // alinha as faces inicial e final:
    GeometryEdge initToFinal = leftFace.getEdgeIntsersec2Surfaces(bottonFace);
    BemNode node1 = null;
    BemNode node2 = null;
    if (initToFinal.getNodesList().get(0)
        == getNodeIntersec3Sufaces(initFace, leftFace, bottonFace)) {
      node1 = (BemNode) initToFinal.getNodesList().get(initToFinal.getNodesList().size());
    } else {
      node1 = (BemNode) initToFinal.getNodesList().get(0);
    }
    if (initToFinal.getNodesList().get(0)
        == getNodeIntersec3Sufaces(initFace, rightFace, bottonFace)) {
      node2 = (BemNode) initToFinal.getNodesList().get(initToFinal.getNodesList().size());
    } else {
      node2 = (BemNode) initToFinal.getNodesList().get(0);
    }
    for (int i = 0; i < finalFace.getSurfaceBoundaries().size(); i++) {  // para cada borda
      if (finalFace.getSurfaceBoundaries().get(i).getNodesList().get(0) == node1) {
        
        if (finalFace.getSurfaceBoundaries().get(i).getNodesList().get(
            finalFace.getSurfaceBoundaries().get(i).getNodesList().size()) == node2) {
          backBoard = finalFace.getSurfaceBoundaries().get(i).getNodesList(); 
        } else { 
          leftBoard = finalFace.getSurfaceBoundaries().get(i).getNodesList();
          rightBoard = finalFace.getOppositeEdge(finalFace.getSurfaceBoundaries().get(i));
        }
        
      } else if (finalFace.getSurfaceBoundaries().get(i).getNodesList().get(
          finalFace.getSurfaceBoundaries().get(i).getNodesList().size()) == node1) {
        if (finalFace.getSurfaceBoundaries().get(i).getNodesList().get(0) == node1) {
          leftBoard = finalFace.getSurfaceBoundaries().get(i).getNodesList(); 
          rightBoard = finalFace.getOppositeEdge(finalFace.getSurfaceBoundaries().get(i));
          Collections.reverse(leftBoard);
          Collections.reverse(rightBoard);
        } else { 
          backBoard = finalFace.getSurfaceBoundaries().get(i).getNodesList();
          Collections.reverse(backBoard);
        }
      }
    } //--- end  for  (i)  para cada borda
       
    // garante ordem dos nós nas direções de back -> front e de left -> right nas listas
    if (backBoard.get(0) != leftBoard.get(0)) {
      Collections.reverse(leftBoard);
    }
    if (backBoard.get(0) == rightBoard.get(0)) {
      Collections.reverse(rightBoard);
    }

    // numero de nós entre a face inicial e final do volume, inclusive.
    int numNodesItoFfaces = initToFinal.getNodesList().size();
    
    
    // aloca nós das bordas de initFace na matriz de nós do volume
    for (int i = 0; i < numNodesLtoR; i++) {
      bemNodesOfVolume[numNodesItoFfaces][0][i] = (BemNode) backBoard.get(i);
    }
    for (int i = 0; i < numNodesBtoF; i++) {
      bemNodesOfVolume[numNodesItoFfaces][i][0] = (BemNode) leftBoard.get(i);
      bemNodesOfVolume[numNodesItoFfaces][i][numNodesLtoR] = (BemNode) rightBoard.get(i);
    }

    // coloca os nós da superfície inicial na matriz de nós do volume
    // para cada linha paralela a L-R 
    for (int i = 1; i < numNodesBtoF; i++) {
      GeometryLine lineAux = new GeometryLine("aLine", 
          leftBoard.get(i).getPoint(), rightBoard.get(i).getPoint());
      // para cada nó  intermediário da esquerda pra direita :
      for (Integer j = 1; j < (numNodesLtoR - 1); j++) {
        double incr = j.doubleValue() / (numNodesLtoR.doubleValue() - 2);
        double x = lineAux.getXCoordAt(incr);     //@ Põe coords x,y,z de novo nó, somando xi
        double y = lineAux.getYCoordAt(incr);     //@   anterior à coordenada do ponto inicial.
        double z = lineAux.getZCoordAt(incr);
        IPoint3d point = new IPoint3d(x, y, z);
        BemNode nodeBem = new BemNode();
        nodeBem = checkCoincidencePointAndNode(point, leftFace.getNodesList(), model, 0.001);
        if (nodeBem != null) {
          bemNodesOfVolume[numNodesItoFfaces][i][j] = (BemNode) nodeBem;
        }
      } //-- end for  (j)  cada nó  intermediário da esquerda pra direita
    } //-- end for  (i)  cada linha paralela ao sentido L-R
    
  } //---- end of :   orderInitAndFinalFacesBemNodesList -----------------------------------------
  
  
  
  /**.
   * a -------------------------------------------------------------------------------------------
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
  
  
}  //================================================================= end of:   class VolumeMeshing
