package br.ufmg.dees.insane.model.xigamodel.model;

import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.igamodel.model.IgaModel;

import java.util.ArrayList;
import java.util.ListIterator;

public class XigaModel extends IgaModel {

  private static final long serialVersionUID = 1L;

  private final ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();

  /**
   * getEnrichList.
   * 
   * @return Enrichment's list.
   */
  public ArrayList<EnrichmentType> getEnrichList() {
    return enrich;
  }

  /**
   * add.
   * 
   * @param enrich A kind of enrichment
   */
  public void add(EnrichmentType enrich) {
    this.enrich.add(enrich);
  }
  
  /**
   * getEnrichmentType.
   * 
   * @param label A label
   * @return A enrichment type with label name
   */
  public EnrichmentType getEnrichmentType(String label) {
    ListIterator<EnrichmentType> enrich = this.enrich.listIterator();
    while (enrich.hasNext()) {
      EnrichmentType enrichType = (EnrichmentType) enrich.next();
      if (enrichType.getLabel().equals(label)) {
        return (enrichType);
      }
    }
    return null;
  }
  
  @Override
  public void init() {
    this.initKeys();

    ListIterator<Element> j = this.getElementsList().listIterator();
    while (j.hasNext()) {
      Element elem = j.next();
      elem.setGlobalAnalysisModel(this.getGlobalAnalysisModel());
      elem.init();
    }
  }
  

}
