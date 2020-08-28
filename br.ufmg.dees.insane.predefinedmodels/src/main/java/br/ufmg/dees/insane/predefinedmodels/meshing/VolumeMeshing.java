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
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;

public class VolumeMeshing {
  
  //@ superficies locais que delimitam o volume geometrico em estudo
  private GeometrySurface initFace;
  private GeometrySurface finalFace;
  private GeometrySurface rightFace;
  private GeometrySurface leftFace;
  private GeometrySurface topFace;
  private GeometrySurface bottonFace;
  
  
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
    
    ArrayList<BemNode> incid = new ArrayList<BemNode>();
    incid.add((BemNode) model.getNode(getNodeIntersec3Sufaces(initFace, leftFace, bottonFace)));
    incid.add((BemNode) model.getNode(getNodeIntersec3Sufaces(initFace, rightFace, bottonFace))); 
    incid.add((BemNode) model.getNode(getNodeIntersec3Sufaces(initFace, leftFace, topFace)));         
    incid.add((BemNode) model.getNode(getNodeIntersec3Sufaces(initFace, rightFace, topFace)));
    incid.add((BemNode) model.getNode(getNodeIntersec3Sufaces(finalFace, leftFace, bottonFace)));        
    incid.add((BemNode) model.getNode(getNodeIntersec3Sufaces(finalFace, rightFace, bottonFace)));
    incid.add((BemNode) model.getNode(getNodeIntersec3Sufaces(finalFace, leftFace, topFace)));
    incid.add((BemNode) model.getNode(getNodeIntersec3Sufaces(finalFace, rightFace, topFace)));

    BemElement newCell = new BemElement();
    int elementsCount = model.getElementsList().size() + 1;
    newCell.setLabel("C" + elementsCount);
    elementsCount++;
    
    newCell.setConstitutiveModel(model.getConstitutiveModelsList().get(0));
    newCell.setAnalysisModel(model.getGlobalAnalysisModel());
    newCell.setProblemDriver(model.getProblemDriver());
    newCell.setShape(shape);
    newCell.setInternal(true);
    
    model.add(newCell);                           //@ insere o novo nó no modelo
    
    if (newCell != null) {
      return;
    }

    //@ fim do temporário ------------------------------------------------------------------------
    
    
    
         
    //@ coloca os nós da face em ordem, começando pelo da interseção de faces, nas direções
    //@   positivas (esquerda p/ direita ; baixo para cima). Atualiza NodeList no objeto
    //@   initFace.

    if (initFace.isInternal()) {
      //@ se supeficie interna de delimitação de volume, criar os nós internos se for preciso
    }
    if (finalFace.isInternal()) {
      //@ se supeficie interna de delimitação de volume, criar os nós internos se for preciso
    }

    this.orderFacesNodesList();   //@ poe os nós das faces inicial e final em ordem
    
    Integer numberOfNodesToAdd = null;
    for (byte i = 0; i < initFace.getNodesList().size(); i++) {
      
      GeometryEdge lineAux = new GeometryLine("lineAux", 
          initFace.getNodesList().get(0).getPoint(), finalFace.getNodesList().get(0).getPoint());
      
      // numero de nós entre as faces, a colocar na lista, relativo a cada nó da face inicial
      String aux = leftFace.getEdgeIntsersec2Surfaces(bottonFace);
      for (byte j = 0; j < 4; j++) {
        if (leftFace.getSurfaceBoundaries().get(j).getLabel() == aux) {
          numberOfNodesToAdd = leftFace.getSurfaceBoundaries().get(j).getNodesList().size();
        }
      } //-- end for
      
      ArrayList<BemNode> layerBemNodes = new ArrayList<BemNode>();
      int nodesCount = model.getNumberOfActiveNodes() + 1;   //@ quantidade de nós atual no modelo
      
      
      //@ coloca o nó inicial na lista layerBemNodes, assim conterá todos nós do volume
      layerBemNodes.add((BemNode) initFace.getNodesList().get(i));
      
      
      //@ para a quantidade de nós a colocar na lista:
      for (Integer j = 1; j < numberOfNodesToAdd; j++) {

        double incr = j.doubleValue() / numberOfNodesToAdd.doubleValue();   //@ incremento
        double x = lineAux.getXCoordAt(incr);     //@ Põe coords x,y,z de novo nó, somando a fração
        double y = lineAux.getYCoordAt(incr);     //@   anterior à coordenada do ponto inicial.
        double z = lineAux.getZCoordAt(incr);

        //@ checa se coincide com algum nó existente, em uma lista de nós possíveis, c/ tolerancia:
        
        IPoint3d point = new IPoint3d(x, y, z);
        
        BemNode nodeBem = new BemNode();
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

        layerBemNodes.add(nodeBem);
        
      } //-- end:  for (cada novo ponto)
      
      //@ coloca o nó final na lista layerBemNodes, assim conterá todos nós do volume
      layerBemNodes.add((BemNode) finalFace.getNodesList().get(i));
      
    } //-- end:  for (cada nó de initFace) 
      
    
//    int elementsCount = model.getElementsList().size();
    int numOfCells = initFace.getSurfaceBoundaries().get(0).getNodesList().size() - 1;
    numOfCells *= initFace.getSurfaceBoundaries().get(1).getNodesList().size() - 1;
    numOfCells *= numberOfNodesToAdd - 1;
    
    for (int i = 0; i < numOfCells; i++) {
      
//      BemElement newCell = new BemElement();

      // ----- complementar
      
      
      newCell.setLabel("C" + elementsCount);
      elementsCount++;
      
      newCell.setConstitutiveModel(model.getConstitutiveModelsList().get(0));
      newCell.setAnalysisModel(model.getGlobalAnalysisModel());
      newCell.setProblemDriver(model.getProblemDriver());
//      newCell.setShape(shape);
      newCell.setInternal(true);
      
      model.add(newCell);                           //@ insere o novo nó no modelo
      
    } //--- end of:  for (num. of cells)

    
    
    
    
    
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
   * a --------------------------------------------------------------------------------------------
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
  public void orderFacesNodesList() {
    
    GeometrySurface ordenedSurface = new GeometrySurface();
    ArrayList<BemNode> finalBemNodeList = new ArrayList<BemNode>();
    
    for (int j = 0; j < 4; j++) {
      if (initFace.getSurfaceBoundaries().get(j).getLabel().equals(
          initFace.getEdgeIntsersec2Surfaces(bottonFace))) {
        ordenedSurface.setSurfaceBoundary(initFace.getSurfaceBoundaries().get(j),0);
      }
    }
    
    // poe nós da edge 1 na lista de nós para a face
    for (int j = 0; j < ordenedSurface.getNodesList().size(); j++) {
      finalBemNodeList.add((BemNode) ordenedSurface.getNodesList().get(j));  
    }
    
    // adiciona nós de LEFT à lista ordenada, nas posições corretas
    int numNodes1 = initFace.getSurfaceBoundaries().get(0).getNodesList().size();
    int numNodes2 = initFace.getSurfaceBoundaries().get(4).getNodesList().size();
    int pos = numNodes1;
    for (int i = 1; i < numNodes2; i++) {
      finalBemNodeList.add(pos, (BemNode) initFace.getSurfaceBoundaries().get(4).getNodesList()
          .get(numNodes2 - i));
      pos += numNodes1;
    }

    // adiciona nós de RIGHT à lista ordenada, nas posições corretas
    numNodes2 = initFace.getSurfaceBoundaries().get(2).getNodesList().size();
    pos = numNodes1 * 2;
    for (int i = 1; i < numNodes2; i++) {
      finalBemNodeList.add(pos, (BemNode) initFace.getSurfaceBoundaries().get(2).getNodesList()
          .get(i));
      pos += numNodes1;
    }
      
    // adiciona nós de TOP à lista ordenada, nas posições corretas
    numNodes2 = initFace.getSurfaceBoundaries().get(3).getNodesList().size();
    pos = initFace.getNodesList().size() - 1;
    for (int i = 1; i < numNodes2; i++) {
      finalBemNodeList.add(pos, (BemNode) initFace.getSurfaceBoundaries().get(2).getNodesList()
          .get(i));
      pos -= 1;
    }
    
    
    //@ ---- incluir os nós do meio da face à lista, na ordem certa...
    //@ ----  criar pontos dividindo linha que liga esquerda à direita, e verificar
    //@ ----  a qual nó o ponto corresponde, usando método existente em BemNode.
    //@ ----  Terminado isso, a face Inicial estará ordenada ... atribuir a ordem à initFace
    
    ArrayList<Node> finalNodeListNode = new ArrayList<Node>();
    for (int i = 0; i < finalBemNodeList.size(); i++) {
      finalNodeListNode.set(i, finalBemNodeList.get(i));
    }
    
    // identifica nó inicial para ordenar face Final: o nó inicial deve corresponder (perpendic)
    //   ao primeiro nó da face INIT, isto é, perpendicular a ele.
    String nodeIedge = getNodeIntersec3Sufaces(finalFace, leftFace, bottonFace);
    String nodeFedge = getNodeIntersec3Sufaces(finalFace, rightFace, bottonFace);
    if (initFace.getNodesList().get(0).getLabel() == getNodeIntersec3Sufaces(
        initFace, rightFace, bottonFace)) {
      String aux = nodeIedge;
      nodeIedge = nodeFedge;
      nodeFedge = aux;
    }

    // identifica aresta que tem os nós inicial e final encontrados antes
    ArrayList<Node> auxListNods = new ArrayList<Node>();
    for (int i = 0; i < 4; i++) {
      if (finalFace.getSurfaceBoundaries().get(i).getNodesList().get(0).getLabel() == nodeIedge) {
        if (finalFace.getSurfaceBoundaries().get(i).getNodesList().get(1).getLabel() == nodeFedge) {
          auxListNods = finalFace.getSurfaceBoundaries().get(i).getNodesList();
        } else {
          auxListNods = finalFace.getSurfaceBoundaries().get(i - 1).getNodesList();
          Collections.reverse(auxListNods);
          Collections.reverse(finalFace.getSurfaceBoundaries().get(0).getNodesList());
          Collections.reverse(finalFace.getSurfaceBoundaries().get(1).getNodesList());
          Collections.reverse(finalFace.getSurfaceBoundaries().get(2).getNodesList());
          Collections.reverse(finalFace.getSurfaceBoundaries().get(3).getNodesList());
        }
      }
    }
    
    // poe nós da edge 1 na lista de nós para a face
    finalBemNodeList.clear();
    for (int j = 0; j < auxListNods.size(); j++) {
      finalBemNodeList.add((BemNode) auxListNods.get(j));  
    }
    // adiciona nós de LEFT à lista ordenada, nas posições corretas
    numNodes1 = finalFace.getSurfaceBoundaries().get(0).getNodesList().size();
    numNodes2 = finalFace.getSurfaceBoundaries().get(4).getNodesList().size();
    pos = numNodes1;
    for (int i = 1; i < numNodes2; i++) {
      finalBemNodeList.add(pos, (BemNode) finalFace.getSurfaceBoundaries().get(4).getNodesList()
          .get(numNodes2 - i));
      pos += numNodes1;
    }
    // adiciona nós de RIGHT à lista ordenada, nas posições corretas
    numNodes2 = finalFace.getSurfaceBoundaries().get(2).getNodesList().size();
    pos = numNodes1 * 2;
    for (int i = 1; i < numNodes2; i++) {
      finalBemNodeList.add(pos, (BemNode) finalFace.getSurfaceBoundaries().get(2).getNodesList()
          .get(i));
      pos += numNodes1;
    }      
    // adiciona nós de TOP à lista ordenada, nas posições corretas
    numNodes2 = finalFace.getSurfaceBoundaries().get(3).getNodesList().size();
    pos = finalFace.getNodesList().size() - 1;
    for (int i = 1; i < numNodes2; i++) {
      finalBemNodeList.add(pos, (BemNode) finalFace.getSurfaceBoundaries().get(2).getNodesList()
          .get(i));
      pos -= 1;
    }
    
  }  // --- end of orderFacesNodesList -----------------------------------------------------------
  
  
  
  /**.
   * a -------------------------------------------------------------------------------------------
   * @param face1 A GeometrySurface
   * @param face2 A GeometrySurface
   * @param face3 A GeometrySurface
   * @return A Sring (common node label)
   */
  public static String getNodeIntersec3Sufaces(GeometrySurface face1, 
      GeometrySurface face2, GeometrySurface face3) {
    
    String commonNode = new String();
    
    for (int i = 0; i < face1.getNodesList().size(); i++) {
      for (int j = 0; j < face2.getNodesList().size(); j++) {
        for (int k = 0; k < face3.getNodesList().size(); k++) {
          
          if (face1.getNodesList().get(i).equals(face2.getNodesList().get(j))
              && face1.getNodesList().get(i).equals(face3.getNodesList().get(k))) {
            commonNode = face1.getNodesList().get(i).getLabel();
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
