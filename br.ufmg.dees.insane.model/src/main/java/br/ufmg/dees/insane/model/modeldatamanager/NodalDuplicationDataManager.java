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

package br.ufmg.dees.insane.model.modeldatamanager;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;
import java.util.ListIterator;



public class NodalDuplicationDataManager extends ModelDataManager {
  
  private double limitCrack = 0.2;
  
  /**
   * The constructor of this class.
   */
  public NodalDuplicationDataManager() {

  }

  public NodalDuplicationDataManager(Model model) {
    this.setModel(model);
  }
  
  ArrayList<Node> extraNodeList = new ArrayList<Node>();

  /**
   * Initialize.
   */
  public void init() {

  }

  @Override
  public void compute() throws Exception {
    //finding the elements that a specific node belong
    ListIterator<Node> nodeList = this.getModel().getNodesList().listIterator();
    while (nodeList.hasNext()) {
      Node referenceNode = nodeList.next();
      String referenceNodeLabel = referenceNode.getLabel();
      double phaseField = (Double) referenceNode.getNodeValues(Node.ADDITIONAL_STATE_VARIABLE).getDoublePointValue(0);
      if (phaseField >= this.getLimitCrack()) {
        ListIterator<Element> referenceElementList = referenceNode.getArrayNodeElementCloud(Node.ELEMENTS_LIST).listIterator();
         while (referenceElementList.hasNext()) {
           Element currentElm = referenceElementList.next();
           IPoint3d barycenter = (IPoint3d) currentElm.getElementValues(Element.BARYCENTER);
           if(barycenter.getX() > referenceNode.getX()) {
             ListIterator<ElementNode> currentElementNodes = currentElm.getIncidence().listIterator();
             int i = 0;
             while (currentElementNodes.hasNext()) {
                ElementNode currentNode = currentElementNodes.next();
                String currentNodeLabel = currentNode.getLabel();
                if (currentNodeLabel.equals(referenceNodeLabel)) {
                  ElementNode newElementNode = (ElementNode) currentNode.clone();
                  newElementNode.setLabel(currentNodeLabel + "'");
                  //this.getModel().getNodesList().add(newElementNode.getNode());
                  this.getExtraNodeList().add(newElementNode.getNode());
                  currentElm.getIncidence().set(i, newElementNode);
                }
                i = i + 1;  
             }
           }
         }
      }
    }
    this.newNodeList();
  }

  public void newNodeList() {
    ListIterator<Node> extraNodeList = this.getExtraNodeList().listIterator();
    while (extraNodeList.hasNext()) {
      Node currentExtraNode = extraNodeList.next();
      this.getModel().getNodesList().add(currentExtraNode);
    }
  }
  
  public double getLimitCrack() {
    return limitCrack;
  }

  public void setLimitCrack(double limitCrack) {
    this.limitCrack = limitCrack;
  }

  public ArrayList<Node> getExtraNodeList() {
    return extraNodeList;
  }

  public void setExtraNodeList(ArrayList<Node> nodeList) {
    this.extraNodeList = nodeList;
  }

  
}