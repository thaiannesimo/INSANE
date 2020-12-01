package br.ufmg.dees.insane.model.femmodel;

import br.ufmg.dees.insane.materialmedia.constitutivemodel.SiDamage2;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;

import java.util.HashMap;
import java.util.Iterator;
import java.util.ListIterator;

public class FemModelDiscreteCrack extends FemModel {
  
  public void update() throws Exception {
    super.update();
    
    Iterator<Node> iterator = this.getNodesList().iterator();
    int nNewLabel = this.getNumberOfNodes();
        
    while (iterator.hasNext()) {
      Node aPoint = iterator.next();
      PrescribedDegeneration dg = (PrescribedDegeneration) aPoint.getNodeValues().get(Node.NODAL_DEGENERATION);
      boolean isCrack = (Boolean) dg.getRepresentation().getConstitutiveVariables().get(SiDamage2.IS_CRACK);
      
      if (isCrack) {
        nNewLabel++;
        String newlabel = String.valueOf(nNewLabel);
        Node newnode = nodalDuplication(aPoint, newlabel);
        Iterator<Element> nodalCloud = (Iterator<Element>) aPoint.getNodeValues().get(Node.CLOUD);
       
        while (nodalCloud.hasNext()) {
          
          //verificação do coordX_centroide < coorX_newnode
          Element element = nodalCloud.next();
          int index = element.getIncidence().indexOf(aPoint);
          element.setNewNode(newnode, index);
          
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
