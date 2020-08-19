package br.ufmg.dees.insane.predefinedmodels.meshing;

import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import java.util.ArrayList;
import java.util.Collections;

/**  */
public class VolumeMeshingLayer {

  private ArrayList<Node> nodesList;
  private ArrayList<Element> elementsList;
  public static final String NONE = "NONE";
  // private boolean openSides = true;

  
  /** */
  public VolumeMeshingLayer() {
    nodesList = new ArrayList<Node>();
    elementsList = new ArrayList<Element>();
  }

  /** @param eList A ArrayList with BemElements. */
  public VolumeMeshingLayer(ArrayList<Element> eList) {
    nodesList = new ArrayList<Node>();
    elementsList = new ArrayList<Element>();
  //  addNodesFromElements(NONE, eList, NONE);
  }
  
  
  /** @return The nodesList. */
  public ArrayList<Node> getNodesList() {
    return nodesList;
  }

  
  /** @return The elementsList. */
  public ArrayList<Element> getElementsList() {
    return elementsList;
  }

  /** @param a A BemNode to be added. */
  public void add(Node a) {
    nodesList.add(a);
  }

  /** @param a A BemElement to be added. */
  public void add(Element a) {
    elementsList.add(a);
  }

  
//  /** @return the openSides. */
//  public boolean hasOpenSides() {
//    return openSides;
//  }
//
//  /** @param openSides the openSides to set. */
//  public void setOpenSides(boolean openSides) {
//    this.openSides = openSides;
//  }


  /**
   * @param f1 A String.
   * @param eList A ArrayList with BemElements.
   * @param f2 A String.
   */
//  public VolumeMeshingLayer(String f1, ArrayList<Element> eList, String f2) {
//    nodesList = new ArrayList<Node>();
//    elementsList = new ArrayList<Element>();
//    addNodesFromElements(f1, eList, f2);
//  }

  /**
   * @param fraction A String.
   * @param eList A ArrayList with BemElements.
   * @return A int.
   */
//  private int getCutOut(String fraction, ArrayList<Element> eList) {
//    int cutOut = 0;
//    if (fraction.equals(NONE)) {
//      cutOut = 0;
//    }
//    if (fraction.equals(CUT_ONE)) {
//      cutOut = 1;
//    }
//    if (fraction.equals(CUT_ONE_EIGHTH)) {
//      cutOut = 1;
//      if (eList.size() / 2 > 1) {
//        cutOut = eList.size() / 2;
//      }
//    }
//    if (fraction.equals(CUT_ONE_QUARTER)) {
//      cutOut = 1;
//      if (eList.size() / 2 > 3) {
//        cutOut = eList.size() / 4;
//      }
//    }
//    if (fraction.equals(CUT_ONE_SIXTH)) {
//      cutOut = 1;
//      if (eList.size() / 2 > 3) {
//        cutOut = eList.size() / 6;
//      }
//    }
//    if (fraction.equals(CUT_ONE_EIGHTH)) {
//      cutOut = 1;
//      if (eList.size() / 2 > 3) {
//        cutOut = eList.size() / 8;
//      }
//    }
//    return cutOut;
//  }

  /** @param e A BemElement. */
//  public void addNodesFromAnElement(Element e) {
//
//    if (!nodesList.contains(e.getIncidence().get(0).getNode())) {
//      nodesList.add(e.getIncidence().get(0).getNode());
//    }
//
//    if (e.getShape() instanceof BL3) {
//      if (!nodesList.contains(e.getIncidence().get(2).getNode())) {
//        nodesList.add(e.getIncidence().get(2).getNode());
//      }
//    }
//
//    if (!nodesList.contains(e.getIncidence().get(1).getNode())) {
//      nodesList.add(e.getIncidence().get(1).getNode());
//    }
//
//    elementsList.add(e);
//  }

  /**
   * @param f1 A String.
   * @param eList A ArrayList with BemElements.
   * @param f2 A String.
   */
//  public void addNodesFromElements(String f1, ArrayList<Element> eList, String f2) {
//    int cutOut1 = getCutOut(f1, eList);
//    int cutOut2 = getCutOut(f2, eList);
//    for (int i = cutOut1; i < eList.size() - cutOut2; i++) {
//      addNodesFromAnElement(eList.get(i));
//    }
//  }

  /** @param boundaryGeometry A ArrayList with GeometryElement. */
//  public void addNodesFromElements(ArrayList<GeometryEdge> boundaryGeometry) {
//    for (int i = 0; i < boundaryGeometry.size(); i++) {
//      ArrayList<Element> eList = boundaryGeometry.get(i).getElementsList();
//      for (int j = 0; j < eList.size(); j++) {
//        addNodesFromAnElement(eList.get(j));
//      }
//
//    }
//  }

  /**  */
  public void reverse() {

    Collections.reverse(nodesList);
    Collections.reverse(elementsList);

  }

  
  
  
}  // ==================================================== fim classe VolumeMeshingLayer



