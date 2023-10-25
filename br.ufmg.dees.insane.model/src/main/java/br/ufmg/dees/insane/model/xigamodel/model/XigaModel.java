package br.ufmg.dees.insane.model.xigamodel.model;

import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.DiscontinuityByGfem;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.NewLefmCrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.igamodel.model.IgaModel;
import br.ufmg.dees.insane.model.xiga.xigaelement.XigaElement;
import br.ufmg.dees.insane.model.xigamodel.discontinuity.NewLefmCrackGrowthByXiga;

import java.util.ArrayList;
import java.util.ListIterator;

public class XigaModel extends IgaModel {

  private static final long serialVersionUID = 1L;

  private final ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();
  private final ArrayList<DiscontinuityByGfem> discontinuities = new ArrayList<DiscontinuityByGfem>();

  private ArrayList<NewLefmCrackGrowthByXiga> discontinuitiesNewLefmCrack = new ArrayList<NewLefmCrackGrowthByXiga>();
  
  /** DiscontinuityType. */
  private String discontinuityType;
  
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
  
  public String getDiscontinuityType() {
    return discontinuityType;
  }

  public void setDiscontinuityType(String discontinuityType) {
    this.discontinuityType = discontinuityType;
    for (int i = 0; i < this.getNumberOfElements(); i++) {
      ((XigaElement) this.getElementsList().get(i)).setDiscontinuityType(discontinuityType);
    }
  }

  public ArrayList<DiscontinuityByGfem> getDiscontinuities() {
    return discontinuities;
  }

  public ArrayList<NewLefmCrackGrowthByXiga> getDiscontinuitiesNewLefmCrack() {
    return discontinuitiesNewLefmCrack;
  }

  public void setDiscontinuitiesNewLefmCrack(ArrayList<NewLefmCrackGrowthByXiga> discontinuitiesNewLefmCrack) {
    this.discontinuitiesNewLefmCrack = discontinuitiesNewLefmCrack;
  }
  
  

}
