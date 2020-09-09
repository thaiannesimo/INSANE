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
  private HashMap<Integer, HalfEdgeDataStructure> meshfreeHE;
  private CoupledMeshfreeFemDataManager coupledMeshfreeFemDataManager;
  
  
  public CoupledSmoothedPimMeshfreeFemModel() {
    super();
    this.meshfreeHE = new HashMap<Integer, HalfEdgeDataStructure>();
    this.coupledMeshfreeFemDataManager = new CoupledMeshfreeFemDataManager(this);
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
  
  /**
   * Return the map with halfedge data structures.
   * @return HashMap of halfedge
   */
  public HashMap<Integer, HalfEdgeDataStructure> getMeshfreeHE() {
    return meshfreeHE;
  }

  /**
   * Set the map with halfedge data structure.
   * @param meshfreeHE half-edge data structure
   */
  public void setMeshfreeHE(HashMap<Integer, HalfEdgeDataStructure> meshfreeHE) {
    this.meshfreeHE = meshfreeHE;
  }
  
  /**
   * Set the integration domain strategy of the FEM domain.
   */
  public void setIntegrationDomainStragtegy(IntegrationDomainStrategy intDomainStrategy) {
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
        this.coupledMeshfreeFemDataManager.modifyCoupledMeshfreeFemModel(this.getLocalizationDataManager().getElementList());
        this.getLocalizationDataManager().getElementList().clear();
      }
    }
  }
}
