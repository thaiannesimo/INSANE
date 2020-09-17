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

package br.ufmg.dees.insane.model.xfemmodel.enrichmentfunction;

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.xfemmodel.enrichmentitem.EnrichmentItem;
import br.ufmg.dees.insane.model.xfemmodel.xfemelement.XfemElement;
import br.ufmg.dees.insane.model.xfemmodel.xfemelementnode.XfemElementNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;

/**
 * EnrichmentFunction.
 * @author Kelson Wolff
 */
public abstract class EnrichmentFunction implements java.io.Serializable {

  private static final long serialVersionUID = 1L;

  private String label;
  private List<EnrichmentItem> myEnrItems;
  private EnrichmentItem activeEnrItem;
  private PointValues enrichedDofLabels;

  /**
   * Constructor.
   */
  public EnrichmentFunction() {
    this.label = null;
    this.myEnrItems = new ArrayList<EnrichmentItem>();
    this.activeEnrItem = null;
    this.enrichedDofLabels = new StringPointValues();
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
   * getActiveEnrItem.
   * @return Returns the activeEnrItem.
   */
  public EnrichmentItem getActiveEnrItem() {
    return activeEnrItem;
  }

  /**
   * setActiveEnrItem.
   * @param activeEnrItem The activeEnrItem to set.
   */
  public void setActiveEnrItem(EnrichmentItem activeEnrItem) {
    this.activeEnrItem = activeEnrItem;
  }

  /**
   * getMyEnrItems.
   * @return Returns the myEnrItems.
   */
  public List<EnrichmentItem> getMyEnrItems() {
    return myEnrItems;
  }

  /**
   * setMyEnrItems.
   * @param myEnrItems The myEnrItems to set.
   */
  public void setMyEnrItems(List<EnrichmentItem> myEnrItems) {
    this.myEnrItems = myEnrItems;
  }

  /**
   * setMyEnrItem.
   * @param enrItem The enrichment item to set.
   */
  public void setMyEnrItem(EnrichmentItem enrItem) {
    if (!this.myEnrItems.contains(enrItem)) {
      this.getMyEnrItems().add(enrItem);
    }
  }

  /**
   * If the myEnrItems List parameter contains the provided enrItem, then sets the provided EnrichmentItem enrItem to
   * the activeEnrItem parameter.
   * @param enrItem enrItem
   */
  public void findActiveEnrichmentItem(EnrichmentItem enrItem) {
    ListIterator<EnrichmentItem> enrItemsList = this.myEnrItems.listIterator();
    while (enrItemsList.hasNext()) {
      EnrichmentItem enrichItem = (EnrichmentItem) enrItemsList.next();
      if (enrichItem.equals(enrItem)) {
        this.setActiveEnrItem(enrichItem);
      }
    }
  }

  /**
   * Gets the DOFs(Degrees of Freedom) labels enriched by this Enrichment Function. The object returned is a
   * StringPointValues that holds the enriched DOF labels of this EnrichmentFunction properly concatenated with this
   * EnrichmentFunction label.
   * @return the enrichedDofLabels
   */
  public PointValues getEnrichedDofLabels() {
    PointValues enrDofLbls = new StringPointValues();
    ListIterator<String> enrDofLabels = this.enrichedDofLabels.getStringPointValue().listIterator();
    while (enrDofLabels.hasNext()) {
      String enrDofLabel = (String) enrDofLabels.next();
      String enrDofLbl = new String();
      enrDofLbl = enrDofLbl.concat(enrDofLabel).concat("-").concat(this.getLabel());
      enrDofLbls.addPointValue(enrDofLbl);
    }
    return enrDofLbls;
  }

  /**
   * Sets the provided DOFs(Degrees of Freedom) labels that must be enriched by this Enrichment Function.
   * @param enrichedDofLabels the enrichedDofLabels to set
   */
  public void setEnrichedDofLabels(PointValues enrichedDofLabels) {
    this.enrichedDofLabels = enrichedDofLabels;
  }

  /**
   * evaluateYourSelfAt.
   * @param e element
   * @param p point
   * @return value
   */
  public abstract double evaluateYourSelfAt(XfemElement e, IPoint3d p);

  /**
   * evaluateYourSelfAt.
   * @param e element
   * @param gp dg
   * @return value
   */
  public abstract double evaluateYourSelfAt(XfemElement e, Degeneration gp);

  /**
   * evaluateYourSelfAt.
   * @param e element
   * @param n element node
   * @param gp dg
   * @return value
   */
  public abstract double evaluateYourSelfAt(XfemElement e, XfemElementNode n, Degeneration gp);

  /**
   * evaluateYourSelfAt.
   * @param n element node
   * @return value
   */
  public abstract double evaluateYourSelfAt(XfemElementNode n);

  /**
   * evaluateYourGradAt.
   * @param gp dg
   * @return value
   */
  public abstract IMatrix evaluateYourGradAt(Degeneration gp);

  /**
   * evaluateYourGradAt.
   * @param p point
   * @return value
   */
  public abstract IMatrix evaluateYourGradAt(IPoint3d p);

}