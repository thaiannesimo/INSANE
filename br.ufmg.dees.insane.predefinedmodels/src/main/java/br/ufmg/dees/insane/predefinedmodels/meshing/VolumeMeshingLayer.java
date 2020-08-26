package br.ufmg.dees.insane.predefinedmodels.meshing;

import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.predefinedmodels.geometry.Geometry;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryCorner;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryEdge;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometrySurface;

import java.util.ArrayList;
import java.util.Collections;

/**  */
public class VolumeMeshingLayer {

  private ArrayList<Node> nodesList;
  private ArrayList<Element> elementsList;
  private ArrayList<GeometryCorner> cornersList;
  private ArrayList<GeometryEdge> edgesList;
  private GeometrySurface surfaceGeometry;
  private GeometryEdge edgeGeometry;
  
  public static final String NONE = "NONE";
  
  private boolean isInternal;
  

  //============================ @construtores
  
  /** */
  public VolumeMeshingLayer() {
    nodesList = new ArrayList<Node>();
    elementsList = new ArrayList<Element>();
  }

  /** @param eList A ArrayList with BemElements. */
//  public VolumeMeshingLayer(ArrayList<Element> eList) {
//    nodesList = new ArrayList<Node>();
//    elementsList = new ArrayList<Element>();
//  //  addNodesFromElements(NONE, eList, NONE);
//  }
  
  
  public VolumeMeshingLayer(ArrayList<GeometrySurface> faceList) {
    nodesList = new ArrayList<Node>();
    elementsList = new ArrayList<Element>();
    cornersList = new ArrayList<GeometryCorner>();
    edgesList = new ArrayList<GeometryEdge>();
    nodesList = this.getNodesList();
    elementsList = this.getElementsList();
    cornersList = this.getCornersList();
    isInternal = this.isInternal;
  }
  
  //============================ @ Gets, Sets e similares
  
  /**.
   *  @return The nodesList. */
  public ArrayList<Node> getNodesList() {
    return nodesList;
  }
  
  /**.
   *  @return The elementsList. */
  public ArrayList<Element> getElementsList() {
    return elementsList;
  }
  
  /**.
   *  @return The cornersList. */
  public ArrayList<GeometryCorner> getCornersList() {
    return cornersList;
  }
  
  /**.
   *  @return The edgesList. */
  public ArrayList<GeometryEdge> getEdgesList() {
    return edgesList;
  }
  
  public boolean isInternal() {
    return isInternal;
  }

  /**.
   *  @param a A BemNode to be added. */
  public void add(Node a) {
    nodesList.add(a);
  }

  /**.
   *  @param a A BemElement to be added. */
  public void add(Element a) {
    elementsList.add(a);
  }

  // =========================== utilitary methods...
  

  /** Reverses the order of a list  */
  public void reverse() {
    Collections.reverse(nodesList);
    Collections.reverse(elementsList);
  }

/**.
 * @param face2 A VolumeMeshingLayer
 * @param face3 A VolumeMeshingLayer
 */
  public void orderFaceNodes(VolumeMeshingLayer face2, VolumeMeshingLayer face3) {
    
    //@ coloca os nós da face em ordem, começando pelo da interseção de faces, nas direções
    //@   positivas (esquerda p/ direita ; baixo para cima). Atualiza NodeList no objeto
    //@   initFace
    
    //@ nó de interseção das tres superfícies: a que chama e as duas passadas
    String vert1 = new String();
    String edge1 = new String();
    String edge2 = new String();
    vert1 = getCornerIntersec3Sufaces(this, face2, face3);
    edge1 = getEdgeIntsersec2Surfaces(this, face3);
    edge2 = getEdgeIntsersec2Surfaces(this, face2);

  }
  
  
  
  

  /**.
   * @param initFace A VolumeMeshingLayer
   * @param bottonFace A VolumeMeshingLayer
   * @param leftFace A VolumeMeshingLayer
   * @return A Sring (common corner label)
   */
  public static String getCornerIntersec3Sufaces(VolumeMeshingLayer face1, 
      VolumeMeshingLayer face2, VolumeMeshingLayer face3) {
    
    String verticeComum = new String();
    
    for (int i = 0; i < face1.getCornersList().size(); i++) {
      for (int j = 0; j < face2.getCornersList().size(); j++) {
        for (int k = 0; k < face3.getCornersList().size(); k++) {
          
          if (face1.getCornersList().get(i).equals(face2.getCornersList().get(j)) &&
              face1.getCornersList().get(i).equals(face2.getCornersList().get(j))) {
            verticeComum = face1.getCornersList().get(i).getLabel();
          }
        }
      }
    }
    return verticeComum;
  }  // --- end of :   getCornerIntersec3Sufaces
    
    
  /**.
   * @param face1 A VolumeMeshingLayer
   * @param face3 A VolumeMeshingLayer
   * @return A String (label of common edge)
   */
  public static String getEdgeIntsersec2Surfaces (VolumeMeshingLayer face1, 
        VolumeMeshingLayer face3) {

      String edgeComum = new String();
      
      for (int i = 0; i < face1.getEdgesList().size(); i++) {
        for (int j = 0; j < face3.getEdgesList().size(); j++) {
          
          if (face1.getEdgesList().get(i).equals(face3.getEdgesList().get(j))) {
            edgeComum = face1.getCornersList().get(i).getLabel();
          }
        }
      }
      return edgeComum;
    }  //-- end of :    getEdgeIntsersec2Surfaces
    
    
    
    
//public static String getElementFromSurfaceWithVertexNode(VolumeMeshingLayer surfaceSLayer, 
//String vert1) {
//
//String nomeElem = new String();
//nomeElem = null;
//int j = 0;
//while (nomeElem == null) {
//BemElement elem = new BemElement();
//elem = (BemElement) surfaceSLayer.getElementsList().get(j);     // um elmento da superficie
//
//for (int i = 0; i < elem.getIncidence().size(); i++) {       // um nó do elemento da vez
//  if (elem.getIncidence().get(i).getLabel() == vert1) {
//    return elem.getLabel();
//  }   //-- end IF
//}     //-- end FOR
//j++;
//}  //--end while
//return null;
//}  // --- end of :  getElementFromSurfaceWithVertexNode  ----------------------------------------
    
    
 
  
  
  
  
}  // ==================================================== fim classe VolumeMeshingLayer



