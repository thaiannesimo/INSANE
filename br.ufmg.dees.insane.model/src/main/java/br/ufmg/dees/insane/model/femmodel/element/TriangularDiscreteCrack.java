package br.ufmg.dees.insane.model.femmodel.element;

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.numericalintegration.GaussPoint;
import br.ufmg.dees.insane.util.numericalintegration.IntegrationPoint;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;

public class TriangularDiscreteCrack extends Triangular {
  
  private static final long serialVersionUID = 1L;
  
  private FemModel model;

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
      ElementNode elmNode = iterator.next();
      IPoint3d naturalCoordsC = this.getNaturalCoords(elmNode.getPoint());         
      double [] coords = naturalCoordsC.getCoords();
      PrescribedDegeneration degeneration = new PrescribedDegeneration();
      Representation representation = new Representation();
      INaturalCoords nc = new INaturalCoords();
      nc.setCsi1(coords[0]);
      nc.setCsi2(coords[1]);
      representation.setNaturalcoords(nc);
      representation.setCartesianCoords(new IPoint3d (elmNode.getCoords()));
      representation.setAnalysisModel(this.getAnalysisModel());
      representation.setCm(this.getConstitutiveModel());
      degeneration.setRepresentation(representation);
      degeneration.setMaterial(this.getDegenerations().get(0).getMaterial());
      degeneration.setLabel("ND-" + elmNode.getLabel());
      elmNode.getElementNodeValues().put(ElementNode.NODAL_DEGENERATION, degeneration);
    }
  }
  
  @Override
  public void update() {
    super.update();
    
    
    
  }

  public FemModel getModel() {
    return model;
  }

  public void setModel(FemModel model) {
    this.model = model;
  }
  

}
