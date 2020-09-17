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

package br.ufmg.dees.insane.predefinedmodels.meshing;

import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.BL3;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryEdge;

import java.util.ArrayList;
import java.util.Collections;

/**
 * AreaMeshingLayer class.
 **/
public class AreaMeshingLayer {

  private ArrayList<Node> nodesList;
  private ArrayList<Element> elementsList;

  private boolean openSides = true;

  public static final String NONE = "NONE";
  public static final String CUT_ONE = "CUT_ONE";
  public static final String CUT_HALF = "CUT_HALF";
  public static final String CUT_ONE_QUARTER = "CUT_ONE_QUARTER";
  public static final String CUT_ONE_SIXTH = "CUT_ONE_SIXTH";
  public static final String CUT_ONE_EIGHTH = "CUT_ONE_EIGHTH";

  /**
   * getNodesList.
   * @return The nodesList.
   **/
  public ArrayList<Node> getNodesList() {
    return nodesList;
  }

  /**
   * getElementsList.
   * @return The elementsList.
   **/
  public ArrayList<Element> getElementsList() {
    return elementsList;
  }

  /**
   * add.
   * @param a A BemNode to be added.
   **/
  public void add(Node a) {
    nodesList.add(a);
  }

  /**
   * add.
   * @param a A BemElement to be added.
   **/
  public void add(Element a) {
    elementsList.add(a);
  }

  /**
   * Returns the openSides.
   * @return the openSides
   **/
  public boolean hasOpenSides() {
    return openSides;
  }

  /**
   * setOpenSides.
   * @param openSides the openSides to set.
   **/
  public void setOpenSides(boolean openSides) {
    this.openSides = openSides;
  }

  /**
   * AreaMeshingLayer.
   **/
  public AreaMeshingLayer() {
    nodesList = new ArrayList<Node>();
    elementsList = new ArrayList<Element>();
  }

  /**
   * Constructor.
   * @param eList A ArrayList with BemElements.
   **/
  public AreaMeshingLayer(ArrayList<Element> eList) {
    nodesList = new ArrayList<Node>();
    elementsList = new ArrayList<Element>();
    addNodesFromElements(NONE, eList, NONE);
  }

  /**
   * Constructor.
   * @param f1 A String.
   * @param eList A ArrayList with BemElements.
   * @param f2 A String.
   */
  public AreaMeshingLayer(String f1, ArrayList<Element> eList, String f2) {
    nodesList = new ArrayList<Node>();
    elementsList = new ArrayList<Element>();
    addNodesFromElements(f1, eList, f2);
  }

  /**
   * getCutOut.
   * @param fraction A String.
   * @param eList A ArrayList with BemElements.
   * @return A int.
   */
  private int getCutOut(String fraction, ArrayList<Element> eList) {
    int cutOut = 0;
    if (fraction.equals(NONE)) {
      cutOut = 0;
    }
    if (fraction.equals(CUT_ONE)) {
      cutOut = 1;
    }
    if (fraction.equals(CUT_ONE_EIGHTH)) {
      cutOut = 1;
      if (eList.size() / 2 > 1) {
        cutOut = eList.size() / 2;
      }
    }
    if (fraction.equals(CUT_ONE_QUARTER)) {
      cutOut = 1;
      if (eList.size() / 2 > 3) {
        cutOut = eList.size() / 4;
      }
    }
    if (fraction.equals(CUT_ONE_SIXTH)) {
      cutOut = 1;
      if (eList.size() / 2 > 3) {
        cutOut = eList.size() / 6;
      }
    }
    if (fraction.equals(CUT_ONE_EIGHTH)) {
      cutOut = 1;
      if (eList.size() / 2 > 3) {
        cutOut = eList.size() / 8;
      }
    }
    return cutOut;
  }

  /**
   * addNodesFromAnElement.
   * @param e A BemElement.
   **/
  public void addNodesFromAnElement(Element e) {

    if (!nodesList.contains(e.getIncidence().get(0).getNode())) {
      nodesList.add(e.getIncidence().get(0).getNode());
    }

    if (e.getShape() instanceof BL3) {
      if (!nodesList.contains(e.getIncidence().get(2).getNode())) {
        nodesList.add(e.getIncidence().get(2).getNode());
      }
    }

    if (!nodesList.contains(e.getIncidence().get(1).getNode())) {
      nodesList.add(e.getIncidence().get(1).getNode());
    }

    elementsList.add(e);
  }

  /**
   * addNodesFromElements.
   * @param f1 A String.
   * @param eList A ArrayList with BemElements.
   * @param f2 A String.
   */
  public void addNodesFromElements(String f1, ArrayList<Element> eList, String f2) {
    int cutOut1 = getCutOut(f1, eList);
    int cutOut2 = getCutOut(f2, eList);
    for (int i = cutOut1; i < eList.size() - cutOut2; i++) {
      addNodesFromAnElement(eList.get(i));
    }
  }

  /**
   * addNodesFromElements.
   * @param boundaryGeometry A ArrayList with GeometryElement.
   **/
  public void addNodesFromElements(ArrayList<GeometryEdge> boundaryGeometry) {
    for (int i = 0; i < boundaryGeometry.size(); i++) {
      ArrayList<Element> eList = boundaryGeometry.get(i).getElementsList();
      for (int j = 0; j < eList.size(); j++) {
        addNodesFromAnElement(eList.get(j));
      }

    }
  }

  /**
   * reverse.
   **/
  public void reverse() {

    Collections.reverse(nodesList);
    Collections.reverse(elementsList);

  }

}