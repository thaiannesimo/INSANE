package br.ufmg.dees.insane.model.femmodel.element;

import br.ufmg.dees.insane.materialmedia.constitutivemodel.SiDamage2;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.ListIterator;

public class QuadrilateralDiscreteCrack extends Quadrilateral {
  
  private static final long serialVersionUID = 1L;
  
  private FemModel modeldiscretecrack;
    
  public FemModel getModeldiscretecrack() {
    return modeldiscretecrack;
  }

  public void setModeldiscretecrack(FemModel modeldiscretecrack) {
    this.modeldiscretecrack = modeldiscretecrack;
  }

  public void init() {
    super.init();
    
    ListIterator<ElementNode> ndgs = this.getIncidence().listIterator();
    while (ndgs.hasNext()) {
      ElementNode node = ndgs.next();
      Degeneration dgn = (Degeneration)node.getElementNodeValues().get(ElementNode.NODAL_DEGENERATION);
      dgn.init();
      dgn.getRepresentation().getConstitutiveVariables().put(Degeneration.NODAL_DEGENERATION, true);
      
      if (node.getNode().getNodeValues().containsKey(Node.CLOUD)) {
        ArrayList<Element> nodalCloud = (ArrayList<Element>) node.getNode().getNodeValues().get(Node.CLOUD);
        if (nodalCloud != null) {
          nodalCloud.add(this);
          node.getNode().getNodeValues().put(Node.CLOUD, nodalCloud);
        } else {
          nodalCloud = new ArrayList<Element>();
          nodalCloud.add(this);
          node.getNode().getNodeValues().put(Node.CLOUD, nodalCloud);
        }
      } else {
        ArrayList<Element> nodalCloud = new ArrayList<Element>();
        nodalCloud.add(this);
        node.getNode().getNodeValues().put(Node.CLOUD, nodalCloud);
      }
    }
  }
  
  public void initDegenerations() {
   super.initDegenerations();
   
    Iterator<ElementNode> iterator = this.getIncidence().iterator();
    while (iterator.hasNext()) {
      ElementNode aPoint = iterator.next();
      IPoint3d naturalCoordsC = this.getNaturalCoords(aPoint);         
      double [] coords = naturalCoordsC.getCoords();
      PrescribedDegeneration degeneration = new PrescribedDegeneration();
      Representation representation = new Representation();
      INaturalCoords nc = new INaturalCoords();
      nc.setCsi1(coords[0]);
      nc.setCsi2(coords[1]);
      representation.setNaturalcoords(nc);
      representation.setCartesianCoords(new IPoint3d (aPoint.getCoords()));
      representation.setAnalysisModel(this.getAnalysisModel());
      representation.setCm(this.getConstitutiveModel());
      degeneration.setRepresentation(representation);
      degeneration.setMaterial(this.getDegenerations().get(0).getMaterial());
      degeneration.setLabel("ND-" + aPoint.getLabel());
      aPoint.getElementNodeValues().put(ElementNode.NODAL_DEGENERATION, degeneration);
    }
  }
  
  public void update() {
    super.update();
    Iterator<ElementNode> iterator = this.getIncidence().iterator();
    while (iterator.hasNext()) {
      ElementNode aPoint = iterator.next();
      PrescribedDegeneration dg = (PrescribedDegeneration) aPoint.getElementNodeValues().get(ElementNode.NODAL_DEGENERATION);
      boolean isCrack = (Boolean) dg.getRepresentation().getConstitutiveVariables().get(SiDamage2.IS_CRACK);
      boolean isDuplicated = (Boolean) aPoint.getNodeValues().get(Node.IS_DUPLICATED);
     
      if(isCrack && isDuplicated) {
        ElementNode newnode = new ElementNode();
        newnode.setPoint((ElementNode) aPoint.clone());
        newnode.setAngle(aPoint.getAngle());
        newnode.setNodeValues((HashMap<String, Object>)aPoint.getNode().getNodeValues().clone());
        newnode.getNodeValues().put(Node.IS_DUPLICATED, true);
        aPoint.getNodeValues().put(Node.IS_DUPLICATED, true);
        int b = this.getIncidence().indexOf(aPoint);
        this.setNewNode(newnode, b);
      }

    }
  }

}
