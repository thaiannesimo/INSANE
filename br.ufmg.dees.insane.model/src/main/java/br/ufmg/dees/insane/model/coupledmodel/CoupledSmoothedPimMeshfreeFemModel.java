package br.ufmg.dees.insane.model.coupledmodel;

import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.meshfreemodel.SmoothedPimMeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomain;

import java.util.ListIterator;

public class CoupledSmoothedPimMeshfreeFemModel extends SmoothedPimMeshfreeModel {

  @Override
  public void init() {
    
    super.init();

    ListIterator<Element> j = this.getElementsList().listIterator();
    while (j.hasNext()) {
      Element elem = j.next();
      elem.setGlobalAnalysisModel(this.getGlobalAnalysisModel());
      elem.init();
    }
  }
  
  @Override
  public void update() throws Exception {
    this.setChanged();
    this.hasChanged();
    this.notifyObservers(this);

    //Update the integration domains
    ListIterator<IntegrationDomain> intDomains = this.getIntegrationDomains().listIterator();
    while (intDomains.hasNext()) {
      IntegrationDomain intDomain = intDomains.next();
      intDomain.update();
    }

    ListIterator<Element> elements = this.getElementsList().listIterator();
    while (elements.hasNext()) {
      Element elm = elements.next();
      elm.update();
    }
    
    if (this.getLocalizationDataManager() != null && this.getLocalizationDataManager().isActive()) {
      this.getLocalizationDataManager().compute();
    }
  }
}
