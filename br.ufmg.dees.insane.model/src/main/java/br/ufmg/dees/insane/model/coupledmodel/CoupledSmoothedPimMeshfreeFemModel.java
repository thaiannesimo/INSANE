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

package br.ufmg.dees.insane.model.coupledmodel;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.meshfreemodel.SmoothedPimMeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomainStrategy;
import br.ufmg.dees.insane.model.modeldatamanager.CoupledMeshfreeFemDataManager;
import java.util.HashMap;
import java.util.ListIterator;
import java.util.Set;

/**
 * This class represent a coupled model that use a SPIM family.
 * @author Samir Silva Saliba
 * @since September 2019
 */

public class CoupledSmoothedPimMeshfreeFemModel extends SmoothedPimMeshfreeModel {

  /**
   * This attribute represent the half-edge data structure of the FEM domain.
   */
  private HalfEdgeDataStructure femHeds;
  private IntegrationDomainStrategy intDomainStrategy;
//  private HashMap<String, HalfEdgeDataStructure> meshfreeHE;
  private CoupledMeshfreeFemDataManager coupledMeshfreeFemDataManager;
  private boolean detectedLocalization = false;
  private int numberOfElementsChanged = 0;
  private HashMap<String, Object> values;
  
 
  public CoupledSmoothedPimMeshfreeFemModel() {
    super();
//    this.meshfreeHE = new HashMap<String, HalfEdgeDataStructure>();
    this.coupledMeshfreeFemDataManager = new CoupledMeshfreeFemDataManager(this);
    this.values = new HashMap<String, Object>();
  }
  
  
  /**
   * Return the heds of the FEM domain.
   * @return FEM half-edge data structure
   */
  public HalfEdgeDataStructure getFemHeds() {
    return femHeds;
  }

  /**
   * Set the heds of the FEM domain.
   */
  public void setFemHeds(HalfEdgeDataStructure femHeds) {
    this.femHeds = femHeds;
  }

  /**
   * Return the integration domain strategy of the FEM domain.
   * @return integration domain strategy
   */
  public IntegrationDomainStrategy getIntegrationDomainStrategy() {
    return intDomainStrategy;
  }
  
//  /**
//   * Return the map with halfedge data structures.
//   * @return HashMap of halfedge
//   */
//  public HashMap<String, HalfEdgeDataStructure> getMeshfreeHE() {
//    return meshfreeHE;
//  }
//
//  /**
//   * Set the map with halfedge data structure.
//   * @param meshfreeHE half-edge data structure
//   */
//  public void setMeshfreeHE(HashMap<String, HalfEdgeDataStructure> meshfreeHE) {
//    this.meshfreeHE = meshfreeHE;
//  }
  
  /**
   * Set the integration domain strategy of the FEM domain.
   */
  public void setIntegrationDomainStrategy(IntegrationDomainStrategy intDomainStrategy) {
    this.intDomainStrategy = intDomainStrategy;
  }
  
  /**
   * Get the coupled meshfree-fem data manager.
   * @return CoupledMeshfreeFemDataManager
   */
  public CoupledMeshfreeFemDataManager getCoupledMeshfreeFemDataManager() {
    return coupledMeshfreeFemDataManager;
  }

  /**
   * Set the CoupledMeshfreeFemDataManager.
   * @param coupledMeshfreeFemDataManager coupled meshfree-fem model
   */
  public void setCoupledMeshfreeFemDataManager(CoupledMeshfreeFemDataManager coupledMeshfreeFemDataManager) {
    this.coupledMeshfreeFemDataManager = coupledMeshfreeFemDataManager;
  }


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
    this.detectedLocalization = false;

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
      if (this.getLocalizationDataManager().getElementList().size() != 0) {
        this.numberOfElementsChanged = this.getLocalizationDataManager().getElementList().size();
        this.detectedLocalization = true;
        this.coupledMeshfreeFemDataManager.modifyCoupledMeshfreeFemModel(this.getLocalizationDataManager().getElementList());
        this.getLocalizationDataManager().getElementList().clear();
//        Set<String> meshfreeHEKey = this.meshfreeHE.keySet();
//        for (String key : meshfreeHEKey) {
//          if (!key.isEmpty()) {
//            this.getDomainTopologies().remove(key);
//          }
//          this.getDomainTopologies().put(key, this.meshfreeHE.get(key));
//        }
      }
    }
  }

  public HashMap<String, Object> getValues() {
    return values;
  }


  public void setValues(HashMap<String, Object> values) {
    this.values = values;
  }

  
  public void setValues(String key, Object object) {
    this.values.put(key, object);
  }

  
  public boolean isDetectedLocalization() {
    return detectedLocalization;
  }


  public void setDetectedLocalization(boolean detectedLocalization) {
    this.detectedLocalization = detectedLocalization;
  }


  public int getNumberOfElementsChanged() {
    return numberOfElementsChanged;
  }

}
