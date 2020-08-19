package br.ufmg.dees.insane.predefinedmodels.meshing;

import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryEdge;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryLine;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometrySurface;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryVolume;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;

public class VolumeMeshing {

  
  private ArrayList<VolumeMeshingLayer> layersForElements;
  
  private VolumeMeshingLayer initialSLayer;
  private VolumeMeshingLayer frontSLayer;
  private VolumeMeshingLayer rightSLayer;
  private VolumeMeshingLayer leftSLayer;
  private VolumeMeshingLayer topSLayer;
  private VolumeMeshingLayer bottonSLayer;
  
  
  public VolumeMeshing() {
  }

  //============================  
  /** . */
  public VolumeMeshing(VolumeMeshingLayer initialLayer, VolumeMeshingLayer frontLayer, 
      VolumeMeshingLayer rightLayer, VolumeMeshingLayer leftLayer, VolumeMeshingLayer topLayer,
      VolumeMeshingLayer bottonLayer) {

    this.initialSLayer = initialLayer;
    this.frontSLayer = frontLayer;
    this.rightSLayer = rightLayer;
    this.leftSLayer = leftLayer;
    this.bottonSLayer = topLayer;
    this.bottonSLayer = bottonLayer;
    
    setLayersForElements(new ArrayList<VolumeMeshingLayer>());
    getLayersForElements().add(initialLayer);
    
  } 
  //============================
  
  /** .
   * @param model A BemModel
   * @param nodesinternal A boolean
   * @param nodesactive A boolean
   * @param elementsinternal A boolean
   * @param elementsactive A boolean
   */
  public void createVolumeMesh(BemModel model, GeometryVolume vol) {
      
    //    for (int i = 0; i < volumeGeometry.size(); i++) {     //@ para cada volume da geometria
    //      GeometryVolume vol = volumeGeometry.get(i);           //@  vol recebe o volume da vez
      
    ArrayList<GeometrySurface> volBoundaries = vol.getVolumeBoundaries();  
    //@  pega as superfícies que delimitam o volume

    // poe em layers diversos, os elementos das superfícies geometricas que delimitam o volume
    
    initialSLayer = new VolumeMeshingLayer(volBoundaries.get(0).getElementsList());
    frontSLayer = new VolumeMeshingLayer(volBoundaries.get(2).getElementsList());   
    leftSLayer = new VolumeMeshingLayer(volBoundaries.get(3).getElementsList());    
    rightSLayer = new VolumeMeshingLayer(volBoundaries.get(4).getElementsList());
    bottonSLayer = new VolumeMeshingLayer(volBoundaries.get(5).getElementsList());
    topSLayer = new VolumeMeshingLayer(volBoundaries.get(6).getElementsList());
    
    for (int i=0; i < initialSLayer.getNodesList().size(); i++) {   //@ para cada nó da superfície inicial
      
//      String nodeIS = new String();
//      nodeIS = initialSLayer.getNodesList().get(i).getLabel();      //@ nome do primeiro nó na superfície
//      String nodeBS = new String(bottonSLayer.getNodesList().get(0).getLabel());    //@ nome 1o nó sup fundo
//      String nodeLS = new String(leftSLayer.getNodesList().get(0).getLabel());    //@ nome 1o nó sup esquerda
//      int j = 1;
     
      //@ nó de interseção das tres superfícies Initial, Left e Botton
      String vert1 = new String();
      vert1 = getNodeIntersec3Sufaces(initialSLayer, bottonSLayer, leftSLayer);
      
      String elemL = new String();      //@ elementos das superficies I, L e B
      String elemI = new String();
      String elemB = new String();
      elemL = getElementFromSurfaceWithVertexNode(leftSLayer, vert1);
      elemI = getElementFromSurfaceWithVertexNode(initialSLayer, vert1);
      elemB = getElementFromSurfaceWithVertexNode(bottonSLayer, vert1);
      
      BemElement elemTemp = new BemElement();
      elemTemp = model.getElementByLabel(elemL);
 

    //@ identifica o nó do vértice oposto ao vert1, que será o ponto inicial de linha temporária
      String vertOpposite = new String();

      for (int j = 0; j < elemTemp.getIncidence().size(); j++) {
        if (model.getElementByLabel(elemL).getIncidence().get(j).getLabel().equals(vert1)) {  //@ compara se o nó 0 do elem é igual ao vert1 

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
      vertTemp = getNodeIntersec3Sufaces(initialSLayer, bottonSLayer, rightSLayer);
      
      String elemR = new String();      //@ elemento da superficie R
      elemR = getElementFromSurfaceWithVertexNode(rightSLayer, vertTemp);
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
      Integer numberOfNodes = lineRef.getElementsList().size() - 1;                    //@ num nós para a nova linha e para o modelo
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
    
      
      
      
      
      
      } //=======================  end FOR each initial surface node

    
    
    
    }  // ========================  fim metodo: createVolumeMesh
    

//    // cria lista para layers a usar
//    ArrayList<VolumeMeshingLayer> layersForElements = new ArrayList<VolumeMeshingLayer>();   
//    // coloca primeiro layer na lista
//    layersForElements.add(initialSLayer);                                                    
//    setLayersForElements(layersForElements);
//
//    VolumeMeshingLayer initialSRow = getLayersForElements().get(0); //@ fileira inicial, da geometr
//    Integer numberOfRows = rightSLayer.getElementsList().size(); //@ n. divisões= n. elem. à direita
//    int ndiv = 1;
//
//    while (ndiv <= numberOfRows) {     //@ num divis. internas = n. elem. linha direita
//
//      ndiv++;
//      
//    } //------------------------ end while
    
 
  /**.
   * Return the node at the intersection of 3 surfaces ===========================================
   * @param initialSLayer A VolumeMesingLayer;
   * @param bottonSLayer A VolumeMesingLayer;
   * @param leftSLayer A VolumeMesingLayer;
   * @return A BemNode
   */
  public static String getNodeIntersec3Sufaces(VolumeMeshingLayer initialSLayer, 
      VolumeMeshingLayer bottonSLayer, VolumeMeshingLayer leftSLayer) {
    
    String nodeIS = new String();
    nodeIS = initialSLayer.getNodesList().get(0).getLabel();      //@ nome do primeiro nó na superfície
    String nodeBS = new String(bottonSLayer.getNodesList().get(0).getLabel());    //@ nome 1o nó sup fundo
    String nodeLS = new String(leftSLayer.getNodesList().get(0).getLabel());    //@ nome 1o nó sup esquerda
    int j=1;
    
    while (nodeIS != nodeBS) {
      nodeBS = bottonSLayer.getNodesList().get(j).getLabel();
      j++;
    }
    
    j = 1; 
    
    while (nodeBS != nodeLS) {
      nodeLS = leftSLayer.getNodesList().get(j).getLabel();
      j++;
      
    } // @ ao final o nó comum à Inicial, Botton e Left estará em nodeLS
        
    return nodeLS;
  }  // ============================================================= end getNodeIntersec3Sufaces
 
  
  
  
  
  /**.
   * Return the element, at the surface, that has the specific node =============================
   * @param surfaceSLayer a VolumeMeshingLayer
   * @param vert1 A String (node label)
   * @return A String (element label)
   */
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
  }  // ================================================= end getElementFromSurfaceWithVertexNode
  
  
  

  // =========================== general Get and Set
  
  public VolumeMeshingLayer getInitialLayer() {
    return initialSLayer;
  }
  
  public void setInitialLayer(VolumeMeshingLayer initialLayer) {
    this.initialSLayer = initialLayer;
  }
  
  public ArrayList<VolumeMeshingLayer> getLayersForElements() {
    return layersForElements;
  }
  
  public void setLayersForElements(ArrayList<VolumeMeshingLayer> layersForElements) {
    this.layersForElements = layersForElements;
  }
  // ===========================
   
  
}  //=========================== end of class VolumeMeshing
