package br.ufmg.dees.insane.predefinedmodels.meshing;

import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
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
  
  private ArrayList<VolumeMeshingLayer> layersForElements;
  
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
      
    //@  As superfícies que delimitam o volume
    ArrayList<GeometrySurface> volBoundaries = vol.getVolumeBoundaries();  

    //@ aloca os elementos das superfícies geometricas que delimitam o volume nos objetos
    initFace = new GeometrySurface();
    finalFace = new GeometrySurface();
    leftFace = new GeometrySurface();    
    rightFace = new GeometrySurface();
    bottonFace = new GeometrySurface();
    topFace = new GeometrySurface();
    
    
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
    
    
    for (byte i = 0; i < initFace.getNodesList().size(); i++) {
      
      GeometryEdge lineAux = new GeometryLine("lineAux", 
          initFace.getNodesList().get(0).getPoint(), finalFace.getNodesList().get(0).getPoint());
      
      // numero de nós entre as faces, a colocar na lista, relativo a cada nó da face inicial
      Integer numberOfNodes = new Integer(numberOfNodes);
      String aux = leftFace.getEdgeIntsersec2Surfaces(bottonFace);
      for (byte j = 0; j < 4; j++) {
        if (leftFace.getSurfaceBoundaries().get(j).getLabel() == aux) {
          numberOfNodes = leftFace.getSurfaceBoundaries().get(j).getNodesList().size();
        }
      } //-- end for
      
      ArrayList<BemNode> layerBemNodes = new ArrayList<BemNode>();
      int nodesCount = model.getNumberOfActiveNodes() + 1;   //@ quantidade de nós atual no modelo
      
      
      //@ coloca o nó inicial na lista layerBemNodes, assim conterá todos nós do volume
      layerBemNodes.add((BemNode) initFace.getNodesList().get(i));
      
      
      //@ para a quantidade de nós a colocar na lista:
      for (Integer j = 1; j < numberOfNodes; j++) {

        double incr = j.doubleValue() / numberOfNodes.doubleValue();   //@ fração da linha onde nó ficará
        double x = lineAux.getXCoordAt(incr);     //@ Põe coords x,y,z de novo nó, somando a fração
        double y = lineAux.getYCoordAt(incr);     //@   anterior à coordenada do ponto inicial.
        double z = lineAux.getZCoordAt(incr);

        //@ checa se coincide com algum nó existente, em uma lista de nós possíveis, c/ tolerancia:
        
        BemNode nodeBem = new BemNode();
        nodeBem = checkCoincidencePointAndNode (point, listNodes, toler);  //************************************************* implementar método !!!!
        
        //@ cria o nó se não houver nenhum nesse ponto
        if (nodeBem == null) {
          nodeBem.setPoint(new IPoint3d(x, y, z));
          nodeBem.setLabel("" + nodesCount);
          nodesCount++;
          model.add(nodeBem);                           //@ insere o novo nó no modelo
          nodeBem.setInternal(true);
        } // -- end if

        layerBemNodes.add(nodeBem);
        
      } //-- end:  for (cada novo ponto)
      
      //@ coloca o nó final na lista layerBemNodes, assim conterá todos nós do volume
      layerBemNodes.add((BemNode) finalFace.getNodesList().get(i));
      
    } //-- end:  for (cada nó de initFace) 
      
    
    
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
//    terminado, todos os nós necessários já estarão listados em: initFace, finalFace e layerBemModes
    
    
      
      
      
      
      

//************************************************************************************
      
      //@ nó de interseção das tres superfícies Initial, Left e Botton
      String vert1 = new String();
      vert1 = getNodeIntersec3Sufaces(initFace, bottonFace, leftFace);
      
      String elemL = new String();      //@ elementos das superficies I, L e B
      String elemI = new String();
      String elemB = new String();
      elemL = getElementFromSurfaceWithVertexNode(leftFace, vert1);
      elemI = getElementFromSurfaceWithVertexNode(initFace, vert1);
      elemB = getElementFromSurfaceWithVertexNode(bottonFace, vert1);
      
      BemElement elemTemp = new BemElement();
      elemTemp = model.getElementByLabel(elemL);
 

    //@ identifica o nó do vértice oposto ao vert1, que será o ponto inicial de linha temporária
      String vertOpposite = new String();

      for (int j = 0; j < elemTemp.getIncidence().size(); j++) {
        if (model.getElementByLabel(elemL).getIncidence().get(j).getLabel().equals(vert1)) {  
          //@ compara se o nó 0 do elem é igual ao vert1 

          if (j <= elemTemp.getIncidence().size() - 2 ) {
            vertOpposite = model.getElementByLabel(elemL).getIncidence().get(j+2).getLabel();   //@ alterar se for quadrático
          } else if (j == elemTemp.getIncidence().size() - 1) {
            vertOpposite = model.getElementByLabel(elemL).getIncidence().get(1).getLabel();
            } else if (j == elemTemp.getIncidence().size()) {
              vertOpposite = model.getElementByLabel(elemL).getIncidence().get(2).getLabel();
            }
          } //-- end IF
      } //-- end FOR
      
      IPoint3d ptInitial = new IPoint3d();
      ptInitial = model.getNode(vertOpposite).getPoint();
    
      
      //@ identifica o ponto na superfície oposta (right) que será o pto final da linha temporaria
      String vertTemp = new String();

      //@ nó de interseção das tres superfícies Initial, Right e Botton
      vertTemp = getNodeIntersec3Sufaces(initFace, bottonFace, rightFace);
      
      String elemR = new String();      //@ elemento da superficie R
      elemR = getElementFromSurfaceWithVertexNode(rightFace, vertTemp);
      elemTemp = model.getElementByLabel(elemR);
 
      //@ identifica o nó do vértice oposto ao vertTemp, que será o ponto inicial de linha temporária
      for (int j = 0; j < elemTemp.getIncidence().size(); j++) {
        if (model.getElementByLabel(elemL).getIncidence().get(j).getLabel().equals(vertTemp)) {  //@ compara se o nó 0 do elem é igual ao vertTemp 

          if (j <= elemTemp.getIncidence().size() - 2 ) {
            vertOpposite = model.getElementByLabel(elemL).getIncidence().get(j+2).getLabel();   //@ alterar se for quadrático
          } else if (j == elemTemp.getIncidence().size() - 1) {
            vertOpposite = model.getElementByLabel(elemL).getIncidence().get(1).getLabel();
            } else if (j == elemTemp.getIncidence().size()) {
              vertOpposite = model.getElementByLabel(elemL).getIncidence().get(2).getLabel();
            }
          } //-- end IF
      } //-- end FOR
      
      IPoint3d ptFinal = new IPoint3d();
      ptFinal = model.getNode(vertOpposite).getPoint();
      
      GeometryEdge lineRef = volBoundaries.get(0).getSurfaceBoundaries().get(0);   //@ linha de referencia para saber num novos nós
      GeometryEdge lineTemp = new GeometryLine("lineTemp", ptInitial, ptFinal);    //@ nova linha temporaria
      Integer numberOfNodes = lineRef.getNodesList().size() -2;                    //@ num nós para a nova linha e para o modelo.
      int nodesCount = model.getNumberOfActiveNodes() + 1;
      
      for (Integer j = 1; j < numberOfNodes; j++) {

        double xi = j.doubleValue() / numberOfNodes.doubleValue();   //@ fração da linha onde nó ficará
        double x = lineTemp.getXCoordAt(xi);     //@ Põe coords x,y,z de novo nó, somando a fração
        double y = lineTemp.getYCoordAt(xi);     //@   anterior à coordenada do ponto inicial.
        double z = lineTemp.getZCoordAt(xi);

        BemNode n = new BemNode(new IPoint3d(x, y, z));
        n.setLabel("" + nodesCount);
        nodesCount++;
        model.add(n);                           //@ insere o novo nó no modelo
        lineTemp.getNodesList().add(j, n);      //@ adiciona o novo nó à lista de nós da linha da vez
        n.setInternal(true);
        }  //@-- end FOR ... nós internos da linha criados

      
      // 1- criar elementos de superfície internos, ligando os nós criados aos existentes
      // 2- controlar repetições na mesma linha
      // 3- fazer repetições na coluna
      // 4- avançar em direção à frontSLayer
    
      
      
      

    
    
    
    }  // =================================================  fim metodo: createVolumeMesh
    

 
 

  public static String getElementFromSurfaceWithVertexNode(VolumeMeshingLayer surfaceSLayer, 
      String vert1) {
    
    String nomeElem = new String();
    nomeElem = null;
    int j = 0;
    while (nomeElem == null) {
      BemElement elem = new BemElement();
      elem = (BemElement) surfaceSLayer.getElementsList().get(j);     // um elmento da superficie
      
      for (int i = 0; i < elem.getIncidence().size(); i++) {       // um nó do elemento da vez
        if (elem.getIncidence().get(i).getLabel() == vert1) {
          return elem.getLabel();
        }   //-- end IF
      }     //-- end FOR
      j++;
    }  //--end while
    return null;
  }  // --- end of :  getElementFromSurfaceWithVertexNode  ----------------------------------------
  

  /**.
   * a --------------------------------------------------------------------------------------------
   * @param point An IPoint3d 
   * @param listNodes An ArrayList<BemNode>.
   * @param toler A double
   * @return A BemNode or Null
   */
  public static BemNode checkCoincidencePointAndNode (IPoint3d point, ArrayList<BemNode> listNodes, 
      double toler) {

    
    
    
    return null;
    
    
  }
  
  
  
  /**.
   * a -------------------------------------------------------------------------------------------
   */
  public void orderFacesNodesList() {
    
    GeometrySurface ordenedSurface = new GeometrySurface();
    ArrayList<BemNode> finalBemNodeList = new ArrayList<BemNode>();
    
    for (byte j = 0; j < 4; j++) {
      if (initFace.getSurfaceBoundaries().get(j).getLabel().equals(
          initFace.getEdgeIntsersec2Surfaces(bottonFace))) {
        ordenedSurface.setSurfaceBoundary(initFace.getSurfaceBoundaries().get(j),0);
      }
    }
    
    // poe nós da edge 1 na lista de nós para a face
    for (byte j = 0; j < ordenedSurface.getNodesList().size(); j++) {
      finalBemNodeList.add((BemNode) ordenedSurface.getNodesList().get(j));  
    }
    
    // adiciona nós de LEFT à lista ordenada, nas posições corretas
    int numNodes1 = initFace.getSurfaceBoundaries().get(0).getNodesList().size();
    int numNodes2 = initFace.getSurfaceBoundaries().get(4).getNodesList().size();
    int pos = numNodes1;
    for (byte i = 1; i < numNodes2; i++) {
      finalBemNodeList.add(pos, (BemNode) initFace.getSurfaceBoundaries().get(4).getNodesList()
          .get(numNodes2 - i));
      pos += numNodes1;
    }

    // adiciona nós de RIGHT à lista ordenada, nas posições corretas
    numNodes2 = initFace.getSurfaceBoundaries().get(2).getNodesList().size();
    pos = numNodes1 * 2;
    for (byte i = 1; i < numNodes2; i++) {
      finalBemNodeList.add(pos, (BemNode) initFace.getSurfaceBoundaries().get(2).getNodesList()
          .get(i));
      pos += numNodes1;
    }
      
    // adiciona nós de TOP à lista ordenada, nas posições corretas
    numNodes2 = initFace.getSurfaceBoundaries().get(3).getNodesList().size();
    pos = initFace.getNodesList().size() - 1;
    for (byte i = 1; i < numNodes2; i++) {
      finalBemNodeList.add(pos, (BemNode) initFace.getSurfaceBoundaries().get(2).getNodesList()
          .get(i));
      pos -= 1;
    }
    
    
    //@ ---- incluir os nós do meio da face à lista, na ordem certa...
    //@ ----  criar pontos dividindo linha que liga esquerda à direita, e verificar
    //@ ----  a qual nó o ponto corresponde, usando método existente em BemNode.
    //@ ----  Terminado isso, a face Inicial estará ordenada ... atribuir a ordem à initFace
    
    ArrayList<Node> finalNodeListNode = new ArrayList<Node>();
    for (byte i = 0; i < finalBemNodeList.size(); i++) {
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
    for (byte i = 0; i < 4; i++) {
      if (finalFace.getSurfaceBoundaries().get(i).getNodesList().get(0).getLabel() == nodeIedge) {
        if (finalFace.getSurfaceBoundaries().get(i).getNodesList().get(1).getLabel() == nodeFedge) {
          auxListNods = finalFace.getSurfaceBoundaries().get(i).getNodesList();
        } else {
          auxListNods = finalFace.getSurfaceBoundaries().get(i-1).getNodesList();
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
    for (byte j = 0; j < auxListNods.size(); j++) {
      finalBemNodeList.add( (BemNode) auxListNods.get(j));  
    }
    
    // adiciona nós de LEFT à lista ordenada, nas posições corretas
    numNodes1 = finalFace.getSurfaceBoundaries().get(0).getNodesList().size();
    numNodes2 = finalFace.getSurfaceBoundaries().get(4).getNodesList().size();
    pos = numNodes1;
    for (byte i = 1; i < numNodes2; i++) {
      finalBemNodeList.add(pos, (BemNode) finalFace.getSurfaceBoundaries().get(4).getNodesList()
          .get(numNodes2 - i));
      pos += numNodes1;
    }

    // adiciona nós de RIGHT à lista ordenada, nas posições corretas
    numNodes2 = finalFace.getSurfaceBoundaries().get(2).getNodesList().size();
    pos = numNodes1 * 2;
    for (byte i = 1; i < numNodes2; i++) {
      finalBemNodeList.add(pos, (BemNode) finalFace.getSurfaceBoundaries().get(2).getNodesList()
          .get(i));
      pos += numNodes1;
    }
      
    // adiciona nós de TOP à lista ordenada, nas posições corretas
    numNodes2 = finalFace.getSurfaceBoundaries().get(3).getNodesList().size();
    pos = finalFace.getNodesList().size() - 1;
    for (byte i = 1; i < numNodes2; i++) {
      finalBemNodeList.add(pos, (BemNode) finalFace.getSurfaceBoundaries().get(2).getNodesList()
          .get(i));
      pos -= 1;
    }
   
    // aqui, initFace e finalFace já deverão estar com os nós ordenados, para o passo seguinte:
    //  criação ou identificação dos nós entre essas faces
    
    
  }  // --- end of orderFacesNodesList -----------------------------------------------------------
  
  
  
  /**.
   * @param initFace A VolumeMeshingLayer
   * @param bottonFace A VolumeMeshingLayer
   * @param leftFace A VolumeMeshingLayer
   * @return A Sring (common corner label)
   */
  public static String getCornerIntersec3Sufaces(GeometrySurface face1, 
      VolumeMeshingLayer face2, VolumeMeshingLayer face3) {
    
    String verticeComum = new String();
    
    for (int i = 0; i < face1.getNodesList().size(); i++) {
      for (int j = 0; j < face2.getCornersList().size(); j++) {
        for (int k = 0; k < face3.getCornersList().size(); k++) {
          
          if (face1.getNodesList().get(i).equals(face2.getCornersList().get(j)) &&
              face1.getNodesList().get(i).equals(face2.getCornersList().get(j))) {
            verticeComum = face1.getNodesList().get(i).getLabel();
          }
        }
      }
    }
    return verticeComum;
  }  // --- end of :   getCornerIntersec3Sufaces
  
  
  

   
  
}  //================================================================= end of:   class VolumeMeshing
