package br.ufmg.dees.insane.model.femmodel.element;

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.numericalintegration.GaussPoint;
import br.ufmg.dees.insane.util.numericalintegration.IntegrationPoint;

import java.util.Iterator;
import java.util.ListIterator;

public class QuadrilateralDiscreteCrack extends Quadrilateral {
  
  private static final long serialVersionUID = 1L;

  public void init() {

    this.initDegenerations();
    ListIterator<Degeneration> dgs = (ListIterator<Degeneration>) this.getDegenerations();
    while (dgs.hasNext()) {
      Degeneration dgn = dgs.next();
      dgn.init();
      // dgn.getMaterial().getMaterialValues().put(FractureMechanicsBasedMaterials.H,
      // Math.sqrt(area));
    }
  
    ListIterator<ElementNode> ndgs = this.getIncidence().listIterator();
    while (ndgs.hasNext()) {
      ElementNode node = ndgs.next();
      Degeneration dgn = (Degeneration)node.getNodeValues().get(ElementNode.NODAL_DEGENERATION);
      dgn.init();
      dgn.getRepresentation().getConstitutiveVariables().put(Degeneration.NODAL_DEGENERATION, true);
    }
    
    this.setDofLabels();
    this.setElementGlobalIndexes();
    this.setProblemDriver();
  }
  
  public void initDegenerations() {
    int k = 1;
    IntegrationPoint ip = new GaussPoint();
    for (int i = 0; i < (this.getIntegrationOrder()[0]); i++) {
      for (int j = 0; j < (this.getIntegrationOrder()[1]); j++) {
        Representation representation = new Representation();
        INaturalCoords nc = new INaturalCoords();
        nc.setCsi1(ip.getCoord(this.getIntegrationOrder()[0] - 1, i));
        nc.setCsi2(ip.getCoord(this.getIntegrationOrder()[0] - 1, j));
        representation.setNaturalcoords(nc);
        //Setting the cartesian coordinates of the integration point
        representation.setCartesianCoords(new IPoint3d(this.getCartesianPointCoords(nc.toDouble()).getVector()));
        representation.setWeight(ip.getWeight(this.getIntegrationOrder()[0] - 1, i) * ip.getWeight(this.getIntegrationOrder()[0] - 1, j));
        representation.setAnalysisModel(this.getAnalysisModel());
        representation.setCm(this.getConstitutiveModel());
        (this.getDegenerations().get(k - 1)).setRepresentation(representation);
        (this.getDegenerations().get(k - 1)).setLabel("IP-" + k);
        k++;
      }
    }
    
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
      aPoint.getNodeValues().put(ElementNode.NODAL_DEGENERATION, degeneration);
            
    }
    
    
    
  }
  
}
