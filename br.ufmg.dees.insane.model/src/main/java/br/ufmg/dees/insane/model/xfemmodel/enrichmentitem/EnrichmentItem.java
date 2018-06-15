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

package br.ufmg.dees.insane.model.xfemmodel.enrichmentitem;

import br.ufmg.dees.insane.model.xfemmodel.XFemModel;
import br.ufmg.dees.insane.model.xfemmodel.crackgrowthdirectionlaw.CrackGrowthDirectionLaw;
import br.ufmg.dees.insane.model.xfemmodel.crackgrowthincrementlaw.CrackGrowthIncrementLaw;
import br.ufmg.dees.insane.model.xfemmodel.enrichmentdetector.EnrichmentDetector;
import br.ufmg.dees.insane.model.xfemmodel.enrichmentfunction.EnrichmentFunction;
import br.ufmg.dees.insane.model.xfemmodel.geometryentity.GeometryEntity;
import br.ufmg.dees.insane.model.xfemmodel.xfemelement.XfemElement;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;

/**
 * EnrichmentItem.
 * @author Kelson Wolff
 */
public abstract class EnrichmentItem implements java.io.Serializable {

  /**
   * Comment for <code>serialVersionUID</code>.
   */
  private static final long serialVersionUID = 1L;

  private GeometryEntity myGeometry;
  private List<EnrichmentFunction> myEnrichFns;
  private EnrichmentDetector myEnrDetector;
  private List<XfemElement> interactedElements;
  private int[] numDofOnWhichEnrichFnsAct;
  private int totalNumberOfAdditionalDofs;
  private String label;

  /**
   * CONSTRUCTOR.
   */
  public EnrichmentItem() {
    this.myGeometry = null;
    this.myEnrichFns = new ArrayList<EnrichmentFunction>();
    this.myEnrDetector = null;
    this.interactedElements = new ArrayList<XfemElement>();
    this.numDofOnWhichEnrichFnsAct = null;
    this.totalNumberOfAdditionalDofs = -1;
  }

  /**
   * getLabel.
   * @return Returns the label.
   */
  public String getLabel() {
    return label;
  }

  /**
   * setLabel.
   * @param label The label to set.
   */
  public void setLabel(String label) {
    this.label = label;
  }

  /**
   * getInteractedElements.
   * @return Returns the interactedElements.
   */
  public List<XfemElement> getInteractedElements() {
    return interactedElements;
  }

  /**
   * setInteractedElements.
   * @param interactedElements The interactedElements to set.
   */
  public void setInteractedElements(List<XfemElement> interactedElements) {
    this.interactedElements = interactedElements;
  }

  /**
   * setInteractedElements.
   * @param e The XFEMElement to set.
   */
  public void setInteractedElements(XfemElement e) {
    if (!this.getInteractedElements().contains(e)) {
      this.interactedElements.add(e);
    }
  }

  /**
   * getMyEnrDetector.
   * @return Returns the myEnrDetector.
   */
  public EnrichmentDetector getMyEnrDetector() {
    return myEnrDetector;
  }

  /**
   * setMyEnrDetector.
   * @param myEnrDetector The myEnrDetector to set.
   */
  public void setMyEnrDetector(EnrichmentDetector myEnrDetector) {
    this.myEnrDetector = myEnrDetector;
  }

  /**
   * getMyGeometry.
   * @return Returns the myGeometry.
   */
  public GeometryEntity getMyGeometry() {
    return myGeometry;
  }

  /**
   * setMyGeometry.
   * @param myGeometry The myGeometry to set.
   */
  public void setMyGeometry(GeometryEntity myGeometry) {
    this.myGeometry = myGeometry;
  }

  /**
   * Gets the myEnrichFns List member.
   * @return Returns the myEnrichFns.
   */
  public List<EnrichmentFunction> getMyEnrichFns() {
    return myEnrichFns;
  }

  /**
   * Sets the provided Enrichment Function List myEnrichFns to the myEnrichFns List member.
   * @param myEnrichFns The EnrichmentFunction List to set.
   */
  public void setMyEnrichFns(List<EnrichmentFunction> myEnrichFns) {
    this.myEnrichFns = myEnrichFns;
    ListIterator<EnrichmentFunction> it = this.myEnrichFns.listIterator();
    while (it.hasNext()) {
      EnrichmentFunction enrFn = (EnrichmentFunction) it.next();
      enrFn.setMyEnrItem(this);
    }
  }

  /**
   * Adds the provided Enrichment Function myEnrichFn to the myEnrichFns List member.
   * @param myEnrichFn The EnrichmentFunction to set.
   */
  public void setMyEnrichFn(EnrichmentFunction myEnrichFn) {
    if (!this.getMyEnrichFns().contains(myEnrichFn)) {
      this.myEnrichFns.add(myEnrichFn);
      myEnrichFn.setMyEnrItem(this);
    }
  }

  /**
   * interactsWith.
   * @param e elenent
   * @return true or false
   */
  public boolean interactsWith(XfemElement e) {
    return this.getMyGeometry().interactsWith(e);
  }

  /**
   * Gets the enrichment detector that belongs to this enrichment item and it sets enriched nodes. Then, adds the
   * enriched nodes to enrichedNodesList member of provided XFemModel model.
   * @param model The provided XFemModel.
   */
  public void treatEnrichment(XFemModel model) {
    this.getMyEnrDetector().setEnrichedNodes(this, model);
  }

  /**
   * resolveLinearDependency.
   * @param model model
   */
  public abstract void resolveLinearDependency(XFemModel model);

  /**
   * Updates the position of the crack tip. Computes the crack advance computing the crack direction (angle) and crack
   * increment length.
   * @param dirLaw The provided direction law for crack angle computation.
   * @param incLaw The provided increment law for crack increment computation.
   */
  public abstract void updateMyGeometry(CrackGrowthDirectionLaw dirLaw, CrackGrowthIncrementLaw incLaw);

  /**
   * updateEnrichment.
   * @param model The provided XFemModel.
   */
  public abstract void updateEnrichment(XFemModel model);

  /**
   * getNumDofOnWhichEnrichFnsAct.
   * @return Returns the numDofOnWhichEnrichFnsAct.
   */
  public int[] getNumDofOnWhichEnrichFnsAct() {
    return numDofOnWhichEnrichFnsAct;
  }

  /**
   * setNumDofOnWhichEnrichFnsAct.
   * @param numDofOnWhichEnrichFnsAct The numDofOnWhichEnrichFnsAct to set.
   */
  public void setNumDofOnWhichEnrichFnsAct(int[] numDofOnWhichEnrichFnsAct) {
    this.numDofOnWhichEnrichFnsAct = numDofOnWhichEnrichFnsAct;
  }

  /**
   * getTotalNumberOfAdditionalDofs.
   * @return Returns the totalNumberOfAdditionalDofs.
   */
  public int getTotalNumberOfAdditionalDofs() {
    return totalNumberOfAdditionalDofs;
  }

  /**
   * setTotalNumberOfAdditionalDofs.
   * @param totalNumberOfAdditionalDofs The totalNumberOfAdditionalDofs to set.
   */
  public void setTotalNumberOfAdditionalDofs(int totalNumberOfAdditionalDofs) {
    this.totalNumberOfAdditionalDofs = totalNumberOfAdditionalDofs;
  }

  /**
   * getTotalNumberOfEnrDofsPerNode.
   * @return int
   */
  public int getTotalNumberOfEnrDofsPerNode() {
    return 0;
  }

  /**
   * Gets the DOFs(Degrees of Freedom) labels enriched by each EnrichmentFunction that belongs to myEnrichFns List
   * member. The object returned is a StringPointValues that holds the enriched DOF labels of the Enrichment Functions
   * properly concatenated with this Enrichment Item label.
   * @return point values
   */
  public PointValues getMyEnrichedDofLabels() {
    PointValues myEnrichedDofLabels = new StringPointValues();
    ListIterator<EnrichmentFunction> enrFns = this.getMyEnrichFns().listIterator();
    while (enrFns.hasNext()) {
      EnrichmentFunction enrFn = (EnrichmentFunction) enrFns.next();
      ListIterator<String> enrFnDofLbls = enrFn.getEnrichedDofLabels().getStringPointValue().listIterator();
      while (enrFnDofLbls.hasNext()) {
        String enrFnDofLbl = (String) enrFnDofLbls.next();
        String myEnrDofLbl = new String();
        myEnrDofLbl = myEnrDofLbl.concat(enrFnDofLbl).concat("-").concat(this.getLabel());
        myEnrichedDofLabels.addPointValue(myEnrDofLbl);
      }
    }
    return myEnrichedDofLabels;
  }

}