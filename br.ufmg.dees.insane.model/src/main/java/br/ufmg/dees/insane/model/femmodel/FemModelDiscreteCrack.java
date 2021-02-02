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
package br.ufmg.dees.insane.model.femmodel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.ListIterator;

import br.ufmg.dees.insane.materialmedia.constitutivemodel.SiDamage2;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.IntPointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

public class FemModelDiscreteCrack extends FemModel {
  /**
   * 
   */
  private static final long serialVersionUID = 1L;

  public void update() throws Exception {
    super.update();

    Iterator<Node> iterator = this.getNodesList().iterator();
    int nNewLabel = this.getNumberOfNodes();

    while (iterator.hasNext()) {
      Node node = iterator.next();
      ArrayList<Element> nodalCloud = (ArrayList<Element>) node.getNodeValues().get(Node.CLOUD);

      // Acessar a "cloud" do nó que devolve uma lista de elementos;
      // Percorrer esta lista de elementos verificando na incidencia de cada
      // elemento se
      // no Element node correpondente ao "node" foi detectdo a trinca.
      boolean isCrack = false;
      for (int i = 0; i < nodalCloud.size(); i++) {
        Element e = nodalCloud.get(i);
        ArrayList<ElementNode> elmNodesList = e.getIncidence();
        for (int j = 0; j < elmNodesList.size(); j++) {
          ElementNode elmNode = elmNodesList.get(j);
          if (elmNode.getNode() == node) {
            PrescribedDegeneration dg = (PrescribedDegeneration) elmNode.getElementNodeValues().get(Node.NODAL_DEGENERATION);
            isCrack = (Boolean) dg.getRepresentation().getConstitutiveVariables().get(SiDamage2.IS_CRACK);
            break;
          }
        }
      }
      // PrescribedDegeneration dg = (PrescribedDegeneration)
      // node.getNodeValues().get(Node.NODAL_DEGENERATION);
      // boolean isCrack = (Boolean)
      // dg.getRepresentation().getConstitutiveVariables().get(SiDamage2.IS_CRACK);

      boolean isRestricted = false;
      for (int j = 0; j < node.getNumberOfDegreesOfFreedom(); j++) {
        if (node.nodeValuesContainsKey(Node.RESTRAINTS) && node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(j) == true) {
          isRestricted = true;
        }
      }

      if (isCrack && !isRestricted) {
        if (nodalCloud.size() > 1) {

          nNewLabel++;
          String newlabel = String.valueOf(nNewLabel);

          Iterator<Element> it = nodalCloud.iterator();
          int indexElement = 0;

          while (it.hasNext()) {
            Element element = it.next();
            ArrayList<ElementNode> incidence = element.getIncidence();

            int index = 0;

            for (int k = 0; k < incidence.size(); k++) {
              ElementNode elmNode = incidence.get(k);
              if (elmNode.getNode() == node) {
                index = k;
              }
            }

            ElementNode aux = incidence.get(index);
            ElementNode newnode = nodalDuplication(aux, newlabel);
            ArrayList<Element> newNodalCloud = (ArrayList<Element>) newnode.getNodeValues().get(Node.CLOUD);

            double cx = 0.0;
            for (int i = 0; i < incidence.size(); i++) {
              cx = incidence.get(i).getX() + cx;
            }
            cx = cx / incidence.size();

            if (cx > node.getX()) {
              element.setNewNode(newnode, index);
              nodalCloud.remove(index);
              this.add(newnode.getNode());
            } else if (cx < node.getX()) {
              //newNodalCloud.remove(index);
            }
          }
        }
      }

    }

  }

  public ElementNode nodalDuplication(ElementNode node, String newlabel) {

    IPoint3d coords = (IPoint3d) node.getNode().getPoint().clone();
    // clonar o nó dentro de elemento node
    
    Node newnode = new Node();
    newnode.setPoint(coords);
    newnode.setLabel(newlabel);
       
    //newnode.setNodeValues(Node.PRE_STATE_VARIABLE, node.getNode().getNodeValues(Node.PRE_DERIVED_STATE_VARIABLE).getDoublePointValue().clone());
    //newnode.setNodeValues(Node.DOF_LABELS, node.getNode().getNodeValues(Node.DOF_LABELS).getStringPointValue().clone());
    //newnode.setNodeValues(Node.COEFFICIENTS_C, node.getNode().getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue().clone());
    //newnode.setNodeValues(Node.DERIVED_STATE_VARIABLE, node.getNode().getNodeValues(Node.DERIVED_STATE_VARIABLE).getDoublePointValue().clone());
    //newnode.setNodeValues(Node.CLOUD, node.getNodeValues(Node.CLOUD).clone());
    //newnode.setNodeValues(Node.DUAL_VARIABLE, node.getNode().getNodeValues(Node.DUAL_VARIABLE).getDoublePointValue().clone());
    //newnode.setNodeValues(Node.EQUATIONS, node.getNode().getNodeValues(Node.EQUATIONS).getIntPointValue().clone());
    //newnode.setNodeValues(Node.STATE_VARIABLE, node.getNode().getNodeValues(Node.STATE_VARIABLE).getDoublePointValue().clone());
    //newnode.setNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE, node.getNode().getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE).getDoublePointValue().clone());
    //newnode.setNodeValues(Node.RESTRAINTS, node.getNode().getNodeValues(Node.RESTRAINTS).getBooleanPointValue().clone());
    //newnode.setNodeValues(Node.UNKNOWN_DUAL_VARIABLE, node.getNode().getNodeValues(Node.UNKNOWN_DUAL_VARIABLE).getDoublePointValue().clone());

    
    ElementNode newElmnode = new ElementNode();
    newElmnode.setNode(newnode);
    newElmnode.setPoint(coords);
    newElmnode.setLabel(newlabel);
    
    newElmnode.setDofLables((StringPointValues) node.getDofLables().clone());
    newElmnode.setGlobalDofIndexes((IntPointValues) node.getGlobalDofIndexes().clone());
    //newElmnode.setElementNodeValues(Node.NODAL_DEGENERATION, node.getElementNodeValues(Node.NODAL_DEGENERATION).clone());
    
    if (node.getAngle() != 0.0) {
      newElmnode.setAngle(node.getAngle());
    }
    
    return newElmnode;
  }

}
