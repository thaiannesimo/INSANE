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
      Node aPoint = iterator.next();
      PrescribedDegeneration dg = (PrescribedDegeneration) aPoint.getNodeValues().get(Node.NODAL_DEGENERATION);
      boolean isCrack = (Boolean) dg.getRepresentation().getConstitutiveVariables().get(SiDamage2.IS_CRACK);
      boolean isRestricted = false;

      for (int i = 0; i < aPoint.getNumberOfDegreesOfFreedom(); i++) {
        if (aPoint.nodeValuesContainsKey(Node.RESTRAINTS) && aPoint.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(i) == true) {
          isRestricted = true;
        }
      }
      
      if (isCrack && !isRestricted) {
        
        nNewLabel++;
        String newlabel = String.valueOf(nNewLabel);
        Node newnode = nodalDuplication(aPoint, newlabel);
        Iterator<Element> nodalCloud = ((ArrayList<Element>) aPoint.getNodeValues().get(Node.CLOUD)).iterator();

        // if (nodalCloud.size() > 1)
        
        while (nodalCloud.hasNext()) {
          
          //verificação do coordX_centroide < coorX_newnode
          Element element = nodalCloud.next();
          ArrayList<ElementNode> incidence = element.getIncidence();
          double cx = 0.0;
          for (int i = 0; i < incidence.size(); i++) {
            cx = incidence.get(i).getX() + cx;
          }
          cx = cx/incidence.size();
          
          if (cx > aPoint.getX()) {
            int index = 0;
            while (Integer.parseInt(aPoint.getLabel()) != Integer.parseInt(incidence.get(index).getLabel())) {
              index++;
            }
            //element.setNewNode((ElementNode) newnode, index);
          }
        }
      }  
    
    }
  }
  
  public Node nodalDuplication (Node aPoint, String newlabel) {
    
    Node newnode = new Node();
    newnode.setPoint((Node) aPoint.clone());
    newnode.setLabel(newlabel);
    if (aPoint.getAngle() != 0.0) {
       newnode.setAngle(aPoint.getAngle());
    }
    newnode.setNodeValues((HashMap<String, Object>)aPoint.getNodeValues().clone());
    return newnode;
  
  }
  

}
