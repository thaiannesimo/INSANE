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

package br.ufmg.dees.insane.model.xfemmodel;

import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.xfemmodel.crackgrowthdirectionlaw.CrackGrowthDirectionLaw;
import br.ufmg.dees.insane.model.xfemmodel.crackgrowthincrementlaw.CrackGrowthIncrementLaw;
import br.ufmg.dees.insane.model.xfemmodel.enrichmentfunction.EnrichmentFunction;
import br.ufmg.dees.insane.model.xfemmodel.enrichmentitem.CrackInterior;
import br.ufmg.dees.insane.model.xfemmodel.enrichmentitem.CrackTip;
import br.ufmg.dees.insane.model.xfemmodel.enrichmentitem.EnrichmentItem;
import br.ufmg.dees.insane.model.xfemmodel.geometrydescription.GeometryDescription;
import br.ufmg.dees.insane.model.xfemmodel.geometryentity.GeometryEntity;
import br.ufmg.dees.insane.model.xfemmodel.phenomenadetector.CohesiveCrackPropagation;
import br.ufmg.dees.insane.model.xfemmodel.phenomenadetector.PhenomenaDetector;
import br.ufmg.dees.insane.model.xfemmodel.xfemelement.XfemElement;
import br.ufmg.dees.insane.model.xfemmodel.xfemelementnode.XfemElementNode;

import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;

/**
 * XFemModel.
 * @author Kelson Wolff
 */
public class XFemModel extends FemModel {

  private static final long serialVersionUID = 1L;

  private PhenomenaDetector phd;
  private List<GeometryEntity> geoEntityList = new ArrayList<GeometryEntity>();
  private GeometryDescription geoDescription;
  private List<EnrichmentItem> enrichmentitemList = new ArrayList<EnrichmentItem>();
  private List<EnrichmentFunction> enrichmentfunctionList = new ArrayList<EnrichmentFunction>();
  private List<XfemElementNode> enrichedNodesList = new ArrayList<XfemElementNode>();
  private CrackGrowthDirectionLaw directionLaw;
  private CrackGrowthIncrementLaw incrementLaw;
  private PhenomenaDetector crackPropagation;
  private ConstitutiveModel nonLinearConstitutiveModel;
  private int nStep;

  /**
   * getDirectionLaw.
   * @return Returns the directionLaw.
   */
  public CrackGrowthDirectionLaw getDirectionLaw() {
    return directionLaw;
  }

  /**
   * setDirectionLaw.
   * @param directionLaw The directionLaw to set.
   */
  public void setDirectionLaw(CrackGrowthDirectionLaw directionLaw) {
    this.directionLaw = directionLaw;
  }

  /**
   * getEnrichmentFunctionList.
   * @return Returns the enrichmentfunctionList.
   */
  public List<EnrichmentFunction> getEnrichmentFunctionList() {
    return enrichmentfunctionList;
  }

  /**
   * setEnrichmentFunctionList.
   * @param enrichmentfunctionList The enrichmentfunctionList to set.
   */
  public void setEnrichmentFunctionList(List<EnrichmentFunction> enrichmentfunctionList) {
    this.enrichmentfunctionList = enrichmentfunctionList;
  }

  /**
   * setEnrichmentFunction.
   * @param enrichFunction The EnrichmentFunction to set.
   */
  public void setEnrichmentFunction(EnrichmentFunction enrichFunction) {
    if (!this.enrichmentfunctionList.contains(enrichFunction)) {
      this.enrichmentfunctionList.add(enrichFunction);
    }
  }

  /**
   * getEnrichmentFunctionLabel.
   * @param label label
   * @return EnrichmentFunction
   */
  public EnrichmentFunction getEnrichmentFunctionLabel(String label) {
    ListIterator<EnrichmentFunction> enrFns = this.getEnrichmentFunctionList().listIterator();
    while (enrFns.hasNext()) {
      EnrichmentFunction enrFn = (EnrichmentFunction) enrFns.next();
      if (enrFn.getLabel().equals(label)) {
        return (enrFn);
      }
    }
    return null;
  }

  /**
   * getGeoDescription.
   * @return Returns the geoDescription.
   */
  public GeometryDescription getGeoDescription() {
    return geoDescription;
  }

  /**
   * getGeoDescriptionName.
   * @return description
   */
  public String getGeoDescriptionName() {
    return this.getGeoDescription().getClass().getSimpleName();
  }

  /**
   * setGeoDescription.
   * @param geoDescription The geoDescription to set.
   */
  public void setGeoDescription(GeometryDescription geoDescription) {
    this.geoDescription = geoDescription;
  }

  /**
   * getGeoEntityList.
   * @return Returns the geoEntityList.
   */
  public List<GeometryEntity> getGeoEntityList() {
    return geoEntityList;
  }

  /**
   * setGeoEntityList.
   * @param geoEntityList The geoEntityList to set.
   */
  public void setGeoEntityList(List<GeometryEntity> geoEntityList) {
    this.geoEntityList = geoEntityList;
  }

  /**
   * getIncrementLaw.
   * @return Returns the incrementLaw.
   */
  public CrackGrowthIncrementLaw getIncrementLaw() {
    return incrementLaw;
  }

  /**
   * setIncrementLaw.
   * @param incrementLaw The incrementLaw to set.
   */
  public void setIncrementLaw(CrackGrowthIncrementLaw incrementLaw) {
    this.incrementLaw = incrementLaw;
  }

  @Override
  public void update() throws Exception {
    if (this.nStep == 0) {
      super.update();
    } else {
      this.solveFractureMechanicsProblem();
    }
    this.nStep++;
  }

  /**
   * getPhd.
   * @return Returns the phd.
   */
  public PhenomenaDetector getPhd() {
    return phd;
  }

  /**
   * setPhd.
   * @param phd The phd to set.
   */
  public void setPhd(PhenomenaDetector phd) {
    this.phd = phd;
  }

  /**
   * getEnrichmentItemList.
   * @return Returns the enrichmentitemList.
   */
  public List<EnrichmentItem> getEnrichmentItemList() {
    return enrichmentitemList;
  }

  /**
   * setEnrichmentItemList.
   * @param enrichmentitemList The enrichmentitemList to set.
   */
  public void setEnrichmentItemList(List<EnrichmentItem> enrichmentitemList) {
    this.enrichmentitemList = enrichmentitemList;
  }

  /**
   * setEnrichmentItem.
   * @param enrItem enrItem
   */
  public void setEnrichmentItem(EnrichmentItem enrItem) {
    this.enrichmentitemList.add(enrItem);
  }

  /**
   * getEnrichmentItem.
   * @param n n
   * @return EnrichmentItem
   */
  public EnrichmentItem getEnrichmentItem(int n) {
    return this.enrichmentitemList.get(n);
  }

  /**
   * getEnrichmentItem.
   * @param label label
   * @return EnrichmentItem
   */
  public EnrichmentItem getEnrichmentItem(String label) {
    ListIterator<EnrichmentItem> enrItems = this.getEnrichmentItemList().listIterator();
    while (enrItems.hasNext()) {
      EnrichmentItem enrItem = (EnrichmentItem) enrItems.next();
      if (enrItem.getLabel().equals(label)) {
        return enrItem;
      }
    }
    return null;
  }

  /**
   * getEnrichmentFunction.
   * @param n n
   * @return EnrichmentFunction
   */
  public EnrichmentFunction getEnrichmentFunction(int n) {
    return this.enrichmentfunctionList.get(n);
  }

  /**
   * getGeoEntity.
   * @param n n
   * @return GeometryEntity
   */
  public GeometryEntity getGeoEntity(int n) {
    return this.geoEntityList.get(n);
  }

  /**
   * getGeoEntity.
   * @param label label
   * @return GeometryEntity
   */
  public GeometryEntity getGeoEntity(String label) {
    ListIterator<GeometryEntity> geoEntities = this.getGeoEntityList().listIterator();
    while (geoEntities.hasNext()) {
      GeometryEntity geoEnt = (GeometryEntity) geoEntities.next();
      if (geoEnt.getLabel().equals(label)) {
        return (geoEnt);
      }
    }
    return null;
  }

  /**
   * setGeoEntity.
   * @param geoEntity geoEntity
   */
  public void setGeoEntity(GeometryEntity geoEntity) {
    this.geoEntityList.add(geoEntity);
  }

  /**
   * Key method for fracture problem computation. Shoots the methods for crack localization inside mesh, enrichment of
   * elements splited by line crack and crack propagation control.
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned by web Service -
   *           substitution of system.exit)
   */
  public void solveFractureMechanicsProblem() throws Exception {
    if (this.nStep == 1) {
      this.treatMeshGeoInteractionPhase1();
      this.treatMeshGeoInteractionPhase2();
      this.treatEnrichment();
      // this.resolveConflictsInEnrichment();
      this.resolveLinearDependencyForEnrichment();
    }
    this.terminate();
  }

  /**
   * This method find elements interacting with crack interiors, not with crack tips.
   * @throws Exception e
   */
  public void treatMeshGeoInteractionPhase1() throws Exception {
    ListIterator<Element> elms = this.getElementsList().listIterator();
    while (elms.hasNext()) {
      XfemElement e = (XfemElement) elms.next();
      e.treatGeoMeshInteraction(this.getEnrichmentItemList(), this);
    }
  }

  /**
   * This method find out elements interacted with the discontinuities.
   */
  public void treatMeshGeoInteractionPhase2() {
    ListIterator<EnrichmentItem> enrItems = this.getEnrichmentItemList().listIterator();
    while (enrItems.hasNext()) {
      EnrichmentItem enrItem = (EnrichmentItem) enrItems.next();
      if (enrItem instanceof CrackInterior) {
        CrackInterior crackInt = (CrackInterior) enrItem;
        crackInt.treatMeshGeoInteractionForMyTips();
      }
    }
  }

  /**
   * Sets enriched nodes after doing the mesh-geo interaction.
   */
  public void treatEnrichment() {
    ListIterator<EnrichmentItem> enrItems = this.getEnrichmentItemList().listIterator();
    while (enrItems.hasNext()) {
      EnrichmentItem enrItem = (EnrichmentItem) enrItems.next();
      enrItem.treatEnrichment(this);
    }
  }

  /**
   * resolveConflictsInEnrichment.
   */
  public void resolveConflictsInEnrichment() {

  }

  /**
   * resolveLinearDependencyForEnrichment.
   */
  public void resolveLinearDependencyForEnrichment() {
    // Remove node in H(x) enriched node list if this node is not satisfied
    // area inclusion criterion. See Daux et al. 2000 for details.

    ListIterator<EnrichmentItem> enrItems = this.getEnrichmentItemList().listIterator();
    while (enrItems.hasNext()) {
      EnrichmentItem enrItem = (EnrichmentItem) enrItems.next();
      enrItem.resolveLinearDependency(this);
    }

  }

  /**
   * Verifies the conditional test for crack propagation. If the result is true, crack is allowed to propagate and the
   * enrichment item accomplish its enrichment update method.
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned by web Service -
   *           substitution of system.exit)
   */
  public void terminate() throws Exception {
    ListIterator<Element> elements = this.getElementsList().listIterator();
    while (elements.hasNext()) {
      XfemElement element = (XfemElement) elements.next();
      element.reinitializeStateOfElement();
    }

    if (this.crackPropagation instanceof CohesiveCrackPropagation) {

      CohesiveCrackPropagation crackPropagation = (CohesiveCrackPropagation) this.getCrackPropagation();

      XfemElement currentTipElm = null;
      ListIterator<EnrichmentItem> enrItems = this.getEnrichmentItemList().listIterator();
      while (enrItems.hasNext()) {
        EnrichmentItem enrItem = (EnrichmentItem) enrItems.next();
        if (enrItem instanceof CrackTip) {
          boolean propagation = true;
          while (propagation) {
            int lastIndex = ((CrackTip) enrItem).getInteractedElements().size() - 1;
            currentTipElm = ((CrackTip) enrItem).getInteractedElements().get(lastIndex);
            // Conditional test for crack propagation. If test
            // result is true, the neighbor element reached
            // tensile strength and the crack is allowed to
            // propagate.
            // if (crackPropagation.verifyPhenomenonOccurrence(currentTipElm) &&
            // ((CrackTip) enrItem).isOnBoundaryMesh()) {
            if (crackPropagation.verifyPhenomenonOccurrence(currentTipElm)) {
              ((CrackTip) enrItem).updateMyGeometry(this);
              currentTipElm.reinitializeStateOfElement();
              if (((CrackTip) enrItem).isOnBoundaryMesh()) {
                propagation = false;
              }
              // //////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
              // ==>
              System.out.println();
              System.out.println("CRACK TIP COORDINATES");
              double xT = 0.0;
              double yT = 0.0;
              double xS = 0.0;
              double yS = 0.0;
              ListIterator<EnrichmentItem> enrIts = this.getEnrichmentItemList().listIterator();
              while (enrIts.hasNext()) {
                EnrichmentItem enrIt = (EnrichmentItem) enrIts.next();
                if (enrIt instanceof CrackTip) {
                  int index = ((CrackTip) enrIt).getTip().getMyParent().getSegmentList().size() - 1;
                  xT = ((CrackTip) enrIt).getTip().getCoordinates(0);
                  yT = ((CrackTip) enrIt).getTip().getCoordinates(1);
                  xS = ((CrackTip) enrIt).getTip().getMyParent().getSegmentList().get(index).getSecondPoint().getX();
                  yS = ((CrackTip) enrIt).getTip().getMyParent().getSegmentList().get(index).getSecondPoint().getY();
                }
              }
              System.out.print("TIP COORDINATES  ==>  ");
              System.out.println("x = " + xT + "  " + "y = " + yT);
              System.out.print("SEG COORDINATES  ==>  ");
              System.out.println("x = " + xS + "  " + "y = " + yS);
              System.out.println();
              // <==
              // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
            } else {
              propagation = false;
            }
            if (((CrackTip) enrItem).isOnBoundaryMesh() && propagation) {
              ((CrackTip) enrItem).updateMyGeometry(this);
              currentTipElm.update();
              currentTipElm.reinitializeStateOfElement();
              propagation = false;
              // /////////////////////////////////////////////////////////////////////////////////////////////////////////////
              // ==>
              System.out.println();
              System.out.println("THE CRACK IS ON BOUNDARY MESH");
              // <==
              // /////////////////////////////////////////////////////////////////////////////////////////////////////////////
            }
          }
        }
      }
    } else {
      // Compute Stress Intensity Factor... and

      // ...Update Enrichment
      ListIterator<EnrichmentItem> enrItems = this.getEnrichmentItemList().listIterator();
      while (enrItems.hasNext()) {
        EnrichmentItem enrItem = (EnrichmentItem) enrItems.next();
        enrItem.updateEnrichment(this);
      }
    }
    // ////////////////////////////////////////////////////////////////////////////////////////////////
    if (!this.getEnrichedNodesList().isEmpty()) {
      System.out.println();
      System.out.println("ENRICHED NODES LIST");
      ListIterator<XfemElementNode> nds = this.getEnrichedNodesList().listIterator();
      while (nds.hasNext()) {
        XfemElementNode nd = (XfemElementNode) nds.next();
        System.out.print(" " + nd.getNode().getLabel());
      }
      System.out.println();

      System.out.println("ENRICHED ELEMENT LIST");
      ListIterator<Element> elms = this.getElementsList().listIterator();
      while (elms.hasNext()) {
        XfemElement el = (XfemElement) elms.next();
        if (el.isEnriched()) {
          System.out.print(" " + el.getLabel());
        }
      }
      System.out.println();

      System.out.println("OMEGA + ELEMENT LIST");
      elms = this.getElementsList().listIterator();
      while (elms.hasNext()) {
        XfemElement el = (XfemElement) elms.next();
        if (el.isOmegaPositive()) {
          System.out.print(" " + el.getLabel());
        }
      }
      System.out.println();

      System.out.println("COHESIVE CRACK ON EDGE - ELEMENT LIST");
      elms = this.getElementsList().listIterator();
      while (elms.hasNext()) {
        XfemElement el = (XfemElement) elms.next();
        if (el.isCohesiveCrackOnEdge()) {
          System.out.print(" " + el.getLabel());
        }
      }
      System.out.println();

      System.out.println("COHESIVE CRACK ON NODE - ELEMENT LIST");
      elms = this.getElementsList().listIterator();
      while (elms.hasNext()) {
        XfemElement el = (XfemElement) elms.next();
        if (el.isCohesiveCrackOnNode()) {
          System.out.print(" " + el.getLabel());
        }
      }
      System.out.println();

      System.out.println();
    }
    super.update();
  }

  /**
   * setEnrichedNodesList.
   * @param enrichedNodesList The enrichedNodesList to set.
   */
  public void setEnrichedNodesList(List<XfemElementNode> enrichedNodesList) {
    this.enrichedNodesList = enrichedNodesList;
  }

  /**
   * Adds the provided XFEMElementNode enrichedNode to the enrichedNodesList member.
   * @param enrichedNode The enriched node to set.
   */
  public void setEnrichedNodesList(XfemElementNode enrichedNode) {
    if (!(this.enrichedNodesList.contains(enrichedNode))) {
      this.enrichedNodesList.add(enrichedNode);
    }
  }

  /**
   * getEnrichedNodesList.
   * @return Returns the enrichedNodesList.
   */
  public List<XfemElementNode> getEnrichedNodesList() {
    return enrichedNodesList;
  }

  /**
   * Removes the provided XFEMElementNode aNode from enrichedNodesList member.
   * @param aNode The provided XFEMElementNode.
   */
  public void removeNodeFromEnrichedNodesList(XfemElementNode aNode) {
    while (this.enrichedNodesList.contains(aNode)) {
      this.enrichedNodesList.remove(aNode);
    }
  }

  /**
   * getCrackPropagation.
   * @return Returns the crackPropagation.
   */
  public PhenomenaDetector getCrackPropagation() {
    return crackPropagation;
  }

  /**
   * setCrackPropagation.
   * @param crackPropagation The crackPropagation to set.
   */
  public void setCrackPropagation(PhenomenaDetector crackPropagation) {
    this.crackPropagation = crackPropagation;
  }

  /**
   * getNonLinearConstitutiveModel.
   * @return the nonLinearConstitutiveModel
   */
  public ConstitutiveModel getNonLinearConstitutiveModel() {
    return nonLinearConstitutiveModel;
  }

  /**
   * setNonLinearConstitutiveModel.
   * @param nonLinearConstitutiveModel the nonLinearConstitutiveModel to set
   */
  public void setNonLinearConstitutiveModel(ConstitutiveModel nonLinearConstitutiveModel) {
    this.nonLinearConstitutiveModel = nonLinearConstitutiveModel;
  }

}