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

import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.meshfreemodel.SmoothedPimMeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.CellBasedSmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.EdgeBasedSmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomainStrategy;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.NodeBasedSmoothingDomain;
import br.ufmg.dees.insane.model.modeldatamanager.CoupledMeshfreeFemDataManager;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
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
  private ArrayList<Node> newNodesList;
  private int scale = 2; 
 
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
        this.updateInternalVariablesInMeshfreenodes();

//****************************************************************************************************************************************************
        // comentada para verificar se um número maior de elementos irá melhorar os resultados
//        this.coupledMeshfreeFemDataManager.modifyCoupledMeshfreeFemModel(this.getLocalizationDataManager().getElementList());
        // substituída a linha a cima pela próxima 
        
      this.coupledMeshfreeFemDataManager.modifyCoupledMeshfreeFemModel(this.extrapolatePreviousVariablesToNodes(this.getElementList(this.getLocalizationDataManager().getElementList())));
//****************************************************************************************************************************************************
        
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
  
  /**
   * List with new nodes of the model.
   * @return the list with new nodes
   */
  public ArrayList<Node> getNewNodesList() {
    return newNodesList;
  }

  /**
   * Set a new list with new nodes of the model.
   * @param newNodesList list with new nodes
   */
  public void setNewNodesList(ArrayList<Node> newNodesList) {
    this.newNodesList = new ArrayList<Node>();
    this.newNodesList = newNodesList;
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

  private void updateInternalVariablesInMeshfreenodes() {
    
    for (int i = 1; i <= this.getDomainTopologies().size(); i++) {
      HalfEdgeDataStructure he = this.getDomainTopologies().get(String.valueOf(i));
      System.out.println("-:-:-:-:-:-:-:-:-:-:-:-:-:-:-:-:-:-:-:-:-:-:-:-:-:-:-:-:-");
      System.out.println("HEDS: " + i);
      String aux = "";
      for (Vertex v : he.getVerticesList()) {
        Node n = this.getNode(v.getId());
        n.getNodeValues().remove(Node.PREVIOUS_VARIABLE);
        aux = aux + n.getLabel() + " ";
      }
      System.out.println("Vertices: " + aux);
    }
    
    for (IntegrationDomain intDomain : this.getIntegrationDomains()) {
      if (intDomain instanceof NodeBasedSmoothingDomain) {
        Node n = ((NodeBasedSmoothingDomain) intDomain).getNode();
        n.setNodeValues(Node.PREVIOUS_VARIABLE, ((NodeBasedSmoothingDomain) intDomain).getDg().getRepresentation().getPreviousVariables());
      } else if (intDomain instanceof EdgeBasedSmoothingDomain) {
        System.out.println("Need to implement!!!");
      } else if (intDomain instanceof CellBasedSmoothingDomain) {
        HashMap<Object, Object> hm = ((CellBasedSmoothingDomain) intDomain).getDg().getRepresentation().getPreviousVariables();
        for (Vertex v : ((CellBasedSmoothingDomain) intDomain).getFace().getVertices()) {
          HashMap<Object, Object> previousVariables = new HashMap<Object, Object>();
          Node n = this.getNode(v.getId());
          HashMap<String, Object> nodeValues = n.getNodeValues();
          Set<Object> keyList = hm.keySet();
          for (Object pvKey : keyList) {
            Object pv = hm.get(pvKey);
            if (pv instanceof Double) {
              Double newValue = (Double) pv;
              Double nodePV = 0.0;
              if (nodeValues.containsKey(Node.PREVIOUS_VARIABLE)) {
                @SuppressWarnings("unchecked")
                HashMap<Object, Object> pvNode = (HashMap<Object, Object>) nodeValues.get(Node.PREVIOUS_VARIABLE);
                nodePV = (Double) pvNode.get(pvKey);
              } 
              newValue = newValue / (n.getRecurrenceNumber() * 1.0) + nodePV / (n.getRecurrenceNumber() * 1.0);
              previousVariables.put(pvKey, newValue);
            }
          }
          n.setNodeValues(Node.PREVIOUS_VARIABLE, previousVariables);  
          System.out.println("--------------------------------------------");
          System.out.println("Nó " + n.getLabel() + " - " + n.getRecurrenceNumber());
          System.out.println("--------------------------------------------");
        }
      }
    }
  }
  
  /**
   * Return a list of elements that are inside an square created from the centroid of the reference elements
   * @param elemList reference elements
   * @return list of elements
   */
  private HashSet<Element> getElementList(HashSet<Element> elemList) {
    HashSet<Element> newElementList = new HashSet<>();
    Iterator<Element> elemListIterator = elemList.iterator();
    while (elemListIterator.hasNext()) {
      Element element = (Element) elemListIterator.next();
      IMatrix coord = element.getCartesianNodalCoordsMatrix();
      double area = 0.5 * ((coord.getElement(1, 0) - coord.getElement(0, 0)) * (coord.getElement(2, 1) - coord.getElement(0, 1)) 
                         - (coord.getElement(2, 0) - coord.getElement(0, 0)) * (coord.getElement(1, 1) - coord.getElement(0, 1)));
      double length = Math.sqrt(area) * this.scale;
      
      List<IPoint3d> region = new ArrayList<IPoint3d>();
      IPoint3d centerPoint = element.getDegenerations().get(0).getRepresentation().getCartesianCoords();
      double x1 = centerPoint.getX() - length;
      double y1 = centerPoint.getY() - length;
      double x2 = centerPoint.getX() + length;
      double y2 = centerPoint.getY() + length;
      
      IPoint3d p1 = new IPoint3d(x1, y1);
      IPoint3d p2 = new IPoint3d(x2, y1);
      IPoint3d p3 = new IPoint3d(x2, y2);
      IPoint3d p4 = new IPoint3d(x1, y2);
      
      region.add(p1);
      region.add(p2);
      region.add(p3);
      region.add(p4);
      
      boolean isInsideRegion = false;
      Iterator<Element> eListIterator = this.getElementsList().iterator();
      while (eListIterator.hasNext()) {
        Element elem = (Element) eListIterator.next();
        IPoint3d pgPoint = elem.getDegenerations().get(0).getRepresentation().getCartesianCoords();
        isInsideRegion = ComputationalGeometry.isPointInOrOnPolygon(pgPoint, region);
        if (isInsideRegion) {
          newElementList.add(elem);
        }
      }
    }
    return newElementList;
  }
  
  
  private HashSet<Element> extrapolatePreviousVariablesToNodes(HashSet<Element> elemList) {
    HashSet<Vertex> vertexList = new HashSet<>();
    Iterator<Element> elemListIterator = elemList.iterator();
    while (elemListIterator.hasNext()) {
      Element element = (Element) elemListIterator.next();
        Iterator<ElementNode> nodesIterator = element.getVertices().iterator();
        while (nodesIterator.hasNext()) {
          ElementNode node = (ElementNode) nodesIterator.next();
          vertexList.add(this.getFemHeds().getVertex(node.getLabel()));
        }
    }
    
    Iterator<Vertex> vertexListIterator = vertexList.iterator();
    while (vertexListIterator.hasNext()) {
      Vertex vertex = (Vertex) vertexListIterator.next();
      HashMap<Object, Object> nodePreviousVariables = new HashMap<Object, Object>();
      double numberOfAdjacentsElements = vertex.getFacesId().size();
      for (int i = 0; i < vertex.getFacesId().size(); i++) {
        String faceId = vertex.getFacesId().get(i);
        Element element = this.getElement(faceId);
        HashMap<Object, Object> elementPreviousVariables = element.getDegenerations().get(0).getRepresentation().getPreviousVariables();
        this.sumPreviousVariables(nodePreviousVariables, elementPreviousVariables, numberOfAdjacentsElements, i);
      }
      this.getNode(vertex.getId()).setNodeValues(Node.PREVIOUS_VARIABLE, nodePreviousVariables);
    }
    
    return elemList;
  }
  
  
  
  private void sumPreviousVariables(HashMap<Object, Object> nodePreviousVariables, HashMap<Object, Object> elementPreviousVariables, double numberOfAdjacentsElements, int i) {
    Set<Object> pvKeyList = elementPreviousVariables.keySet();
    for (Object pvKey : pvKeyList) {
      Object pv = elementPreviousVariables.get(pvKey);
      if (pv instanceof Double) {
        Double newValue = (Double) pv / numberOfAdjacentsElements;
        if (i == 0) {
          nodePreviousVariables.put(pvKey, newValue);
        } else {
          Double currentValue = (Double) nodePreviousVariables.get(pvKey);
          nodePreviousVariables.put(pvKey, (currentValue + newValue));
        }
      } else if (pv instanceof IVector) {
        IVector newValue = (IVector) pv;
        newValue.scale((1.0 / numberOfAdjacentsElements));
        if (i == 0) {
          nodePreviousVariables.put(pvKey, newValue);
        } else {
          IVector currentValue = (IVector) nodePreviousVariables.get(pvKey);
          newValue.add(currentValue);
          nodePreviousVariables.put(pvKey, newValue);
        }
      } else if (pv instanceof IMatrix) {
        IMatrix newValue = (IMatrix) pv;
        newValue.scale((1.0 / numberOfAdjacentsElements));
        if (i == 0) {
          nodePreviousVariables.put(pvKey, newValue);
        } else {
          IMatrix currentValue = (IMatrix) nodePreviousVariables.get(pvKey);
          newValue.add(currentValue);
          nodePreviousVariables.put(pvKey, newValue);
        }
      } else if (pv instanceof Tensor) {
        Tensor newValue = (Tensor) pv;
        newValue.scale((1.0 / numberOfAdjacentsElements));
        if (i == 0) {
          nodePreviousVariables.put(pvKey, newValue);
        } else {
          Tensor currentValue = (Tensor) nodePreviousVariables.get(pvKey);
          newValue.add(currentValue);
          nodePreviousVariables.put(pvKey, newValue);
        }
      }
    }
  }
}
