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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Loop;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.T3;
import br.ufmg.dees.insane.model.meshfreemodel.SmoothedPimMeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.CellBasedSmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.CsPimTriangular2dStrategy;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.EdgeBasedSmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.EsPim2dStrategy;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCell;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomainStrategy;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.NodeBasedSmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.NsPim2dStrategy;
import br.ufmg.dees.insane.model.modeldatamanager.CoupledMeshfreeFemDataManager;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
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
  private HalfEdgeDataStructure femHeds, initialFemHeds;
  private IntegrationDomainStrategy intDomainStrategy;
//  private HashMap<String, HalfEdgeDataStructure> meshfreeHE;
  private CoupledMeshfreeFemDataManager coupledMeshfreeFemDataManager;
  private boolean detectedLocalization = false;
  private int numberOfElementsChanged = 0;
  private HashMap<String, Object> values;
  private ArrayList<Node> newNodesList;
  private HashSet<Node> nodesList;
  private HashSet<Node> meshfreeNodesList;
  private double scale = 2.0; 
  private int numberOfMonomials = 3;
  private HashSet<Element> elementList;
 
  public CoupledSmoothedPimMeshfreeFemModel() {
    super();
//    this.meshfreeHE = new HashMap<String, HalfEdgeDataStructure>();
    this.coupledMeshfreeFemDataManager = new CoupledMeshfreeFemDataManager(this);
    this.values = new HashMap<String, Object>();
    this.meshfreeNodesList = new HashSet<Node>();
  }
  
  /**
   * Return the initial heds of the FEM domain.
   * @return Initial FEM half-edge data structure
   */
  public HalfEdgeDataStructure getInitialFemHeds() {
    return initialFemHeds;
  }
  
  /**
   * Return the initial heds of the FEM domain.
   * @return Initial FEM half-edge data structure
   */
  public HalfEdgeDataStructure setInitialFemHeds(HalfEdgeDataStructure femHeds) {
    return initialFemHeds = femHeds.clone();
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
        
        // get the element list due the region previously determined
        this.elementList = this.getElementList(this.getLocalizationDataManager().getElementList());
        
        // update internal variables in the meshfree nodes
//        this.updateInternalVariablesInMeshfreenodes();
        this.updateInternalVariablesInMeshfreenodesByLeastSquares();
        
        // extrapolate the internal variables to nodes of the element list
//        this.extrapolateInternalVariablesToNodes();
        this.extrapolateInternalVariablesToNodesByLeastSquares();        
        
        // modify the model creating the meshfree domain based on the element list
        this.coupledMeshfreeFemDataManager.modifyCoupledMeshfreeFemModel(elementList);

        // initializes the integration domains
        this.initIntegrationDomains();
        
        // initializes the support domains of the model at each integration point, and find their support nodes
        this.initSupportDomains();
        
        // evaluates the shape functions at each integration points.
        this.computeShapeFunctions();
        
        // set the state variable to new nodes and remove the elements replaced to meshfree from the model
        HashMap<String, Node> newNodesList = this.coupledMeshfreeFemDataManager.getNewNodesList();
        this.setStateVariableToNewNodesAndRemoveElementsFromModel(elementList, newNodesList);
        
        // set the internal variables to meshfree domain
        this.setInternalVariablesToMeshfreeDomains();
        
        // update the recurrence number of the nodes
        this.updateRecurrenceNumber();
        
        // update the meshfree nodes list
        this.updateMeshfreeNodesList();
        
        // clear the fem element list substituted by meshfree
        this.getLocalizationDataManager().getElementList().clear();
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

  /**
   * Update the meshfree nodes internal variables.
   */
  private void updateInternalVariablesInMeshfreenodes() {
    HashSet<Node> meshfreeNodeUpdate = this.removeNodesListFromMeshfreeNodesList(this.meshfreeNodesList, this.nodesList);

    for (Node node : meshfreeNodeUpdate) {
      boolean isFirst = true;
      // get the number of adjacents faces to the vertex
      double numberOfAdjacentsElements = 0.0;
      // verify if it exists meshfree domains
      Set<String> updatedMeshfreeHEKeys = new HashSet<String>();
      if (! this.getDomainTopologies().isEmpty()) {
        Set<String> meshfreeHEKeys = this.getDomainTopologies().keySet();
        for (String key : meshfreeHEKeys) {
          // get the vertex in the meshfree domains (if it exists) 
          Vertex meshfreeVertex = this.getDomainTopologies().get(key).getVertex(node.getLabel());
          if (meshfreeVertex.getId() != null) {
            numberOfAdjacentsElements = numberOfAdjacentsElements + node.getRecurrenceNumber();
            updatedMeshfreeHEKeys.add(key);
          }
        }
      }
      
      HashMap<Object, Object> nodePreviousVariables = new HashMap<Object, Object>();
      HashMap<Object, Object> nodeConstitutiveVariables = new HashMap<Object, Object>();
      // update the previous variable with the meshfree contribution - at this moment this code works only for cell based
      for (String key : updatedMeshfreeHEKeys) {
        Vertex meshfreeVertex = this.getDomainTopologies().get(key).getVertex(node.getLabel());
        for (int i = 0; i < meshfreeVertex.getFacesId().size(); i++) {
          String faceId = meshfreeVertex.getFacesId().get(i);
          IntegrationDomain intDomain = this.getIntegrationDomain("SD-" + faceId);
          HashMap<Object, Object> elementPreviousVariables = (HashMap<Object, Object>) ((CellBasedSmoothingDomain) intDomain).getDg().getRepresentation().getPreviousVariables();
          HashMap<Object, Object> elementConstitutiveVariables = (HashMap<Object, Object>) ((CellBasedSmoothingDomain) intDomain).getDg().getRepresentation().getConstitutiveVariables();
          this.averageInternalVariables(nodePreviousVariables, elementPreviousVariables, numberOfAdjacentsElements, isFirst);
          this.averageInternalVariables(nodeConstitutiveVariables, elementConstitutiveVariables, numberOfAdjacentsElements, isFirst);
        }
        node.setNodeValues(Node.PREVIOUS_VARIABLE, nodePreviousVariables);
        node.setNodeValues(Node.CONSTITUTIVE_VARIABLE, nodeConstitutiveVariables);
      }
    }
  }
  
  /**
   * Update the meshfree nodes internal variables by least squares approach.
   */
  private void updateInternalVariablesInMeshfreenodesByLeastSquares() {
    HashSet<Node> meshfreeNodeUpdate = this.removeNodesListFromMeshfreeNodesList(this.meshfreeNodesList, this.nodesList);
    ArrayList<Degeneration> degenerationList = new ArrayList<Degeneration>();
    for (Node node : meshfreeNodeUpdate) {
      // get the number of adjacents faces to the vertex
      double numberOfAdjacentsElements = 0.0;
      // verify if it exists meshfree domains
      Set<String> updatedMeshfreeHEKeys = new HashSet<String>();
      if (! this.getDomainTopologies().isEmpty()) {
        Set<String> meshfreeHEKeys = this.getDomainTopologies().keySet();
        for (String key : meshfreeHEKeys) {
          // get the vertex in the meshfree domains (if it exists) 
          Vertex meshfreeVertex = this.getDomainTopologies().get(key).getVertex(node.getLabel());
          if (meshfreeVertex.getId() != null) {
            numberOfAdjacentsElements = numberOfAdjacentsElements + node.getRecurrenceNumber();
            updatedMeshfreeHEKeys.add(key);
          }
        }
      }
      
      // add the meshfree's degenerations to the list - at this moment this code works only for cell based
      for (String key : updatedMeshfreeHEKeys) {
        Vertex meshfreeVertex = this.getDomainTopologies().get(key).getVertex(node.getLabel());
        if (this.getIntegrationDomainStrategy() instanceof CsPimTriangular2dStrategy) {
          for (int i = 0; i < meshfreeVertex.getFacesId().size(); i++) {
            String faceId = meshfreeVertex.getFacesId().get(i);
            IntegrationDomain intDomain = this.getIntegrationDomain("SD-" + faceId);
            degenerationList.add(((CellBasedSmoothingDomain) intDomain).getDg());
          }
        } else if (this.getIntegrationDomainStrategy() instanceof EsPim2dStrategy) {
          HashSet<Edge> edgesList = new HashSet<>(); 
          for (int i = 0; i < meshfreeVertex.getFacesId().size(); i++) {
            String faceId = meshfreeVertex.getFacesId().get(i);
            Face face = this.getDomainTopologies().get(key).getFace(faceId);
            Edge[] edges = face.getEdges(meshfreeVertex);
            edgesList.add(edges[0]);
            edgesList.add(edges[1]);
          }
          for (Edge edge : edgesList) {
            IntegrationDomain intDomain = this.getIntegrationDomain("SD-" + edge.getId());
            degenerationList.add(((EdgeBasedSmoothingDomain) intDomain).getDg());
          }
        } else if (this.getIntegrationDomainStrategy() instanceof NsPim2dStrategy) {
//          IntegrationDomain intDomain = this.getIntegrationDomain("SD-" + node.getLabel());
//          degenerationList.add(((NodeBasedSmoothingDomain) intDomain).getDg());
        }
      }
      if (!degenerationList.isEmpty()) {
        this.leastSquaresInternalVariable(node, degenerationList, Node.PREVIOUS_VARIABLE);
        this.leastSquaresInternalVariable(node, degenerationList, Node.CONSTITUTIVE_VARIABLE);
      }
    }
  }  
  
  /**
   * Return a list of elements that are inside an square created from the centroid of the reference elements.
   * @param elemList reference elements
   * @return list of elements
   */
  private HashSet<Element> getElementList(HashSet<Element> elemList) {
    HashSet<Element> newElementList = new HashSet<>();
    this.nodesList = new HashSet<Node>();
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
      
      Iterator<Element> eListIterator = this.getElementsList().iterator();
      while (eListIterator.hasNext()) {
        boolean isInsideRegion = false;
        Element elem = (Element) eListIterator.next();
        IPoint3d ipCoord = elem.getDegenerations().get(0).getRepresentation().getCartesianCoords();
        isInsideRegion = ComputationalGeometry.isPointInOrOnPolygon(ipCoord, region);
//        Iterator<ElementNode> nodesIterator = elem.getVertices().iterator();
//        while (nodesIterator.hasNext() && !isInsideRegion) {
//          ElementNode node = (ElementNode) nodesIterator.next();
//          IPoint3d pgPoint = node.getPoint();
//          isInsideRegion = ComputationalGeometry.isPointInOrOnPolygon(pgPoint, region);
//        }
        if (isInsideRegion && elem.getShape() instanceof T3) {
          newElementList.add(elem);
          Iterator<ElementNode> insideNodesIterator = elem.getVertices().iterator();
          while (insideNodesIterator.hasNext()) {
            ElementNode elementNode = (ElementNode) insideNodesIterator.next();
            this.nodesList.add(elementNode.getNode());
            this.meshfreeNodesList.add(elementNode.getNode());
          }
        }
      }
    }
    return newElementList;
  }
  
  /**
   * Perform a mean of the internal variables (constitutive and previous variables) and extrapolate it to nodes of the model.
   */
  private void extrapolateInternalVariablesToNodes() {
    // go through the node list
    Iterator<Node> nodesIterator = this.nodesList.iterator();
    while (nodesIterator.hasNext()) {
      boolean isFirst = true;
      Node node = nodesIterator.next();
      // get the fem vertex
      Vertex vertex = this.getFemHeds().getVertex(node.getLabel());
      // get the number of adjacents elements/faces to the vertex
      double numberOfAdjacentsElements = 0.0;
      for (String faceId : vertex.getFacesId()) {
        Element element = this.getElement(faceId);
        if (element != null) {
          numberOfAdjacentsElements ++;
        }
      }
      // verify if it exists meshfree domains
      Set<String> updatedMeshfreeHEKeys = new HashSet<String>();
      if (this.getIntegrationDomains().size() != 0) {
        Set<String> meshfreeHEKeys = this.getDomainTopologies().keySet();
        for (String key : meshfreeHEKeys) {
          // get the vertex in the meshfree domains (if it exists) 
          Vertex meshfreeVertex = this.getDomainTopologies().get(key).getVertex(node.getLabel());
          if (meshfreeVertex.getId() != null) {
            numberOfAdjacentsElements = numberOfAdjacentsElements + node.getRecurrenceNumber();
            updatedMeshfreeHEKeys.add(key);
          }
        }
      }
      
      // update the internal variables with the fem contribution
      HashMap<Object, Object> nodePreviousVariables = new HashMap<Object, Object>();
      HashMap<Object, Object> nodeConstitutiveVariables = new HashMap<Object, Object>();
      for (int i = 0; i < vertex.getFacesId().size(); i++) {
        String faceId = vertex.getFacesId().get(i);
        Element element = this.getElement(faceId);
        if (element != null) {
          HashMap<Object, Object> elementPreviousVariables = element.getDegenerations().get(0).getRepresentation().getPreviousVariables();
          HashMap<Object, Object> elementConstitutiveVariables = element.getDegenerations().get(0).getRepresentation().getConstitutiveVariables();
          this.averageInternalVariables(nodePreviousVariables, elementPreviousVariables, numberOfAdjacentsElements, isFirst);
          this.averageInternalVariables(nodeConstitutiveVariables, elementConstitutiveVariables, numberOfAdjacentsElements, isFirst);
          isFirst = false;
        }
      }
      
      // update the previous variable with the meshfree contribution - at this moment this code works only for cell based
      for (String key : updatedMeshfreeHEKeys) {
        Vertex meshfreeVertex = this.getDomainTopologies().get(key).getVertex(node.getLabel());
        for (int i = 0; i < meshfreeVertex.getFacesId().size(); i++) {
          String faceId = meshfreeVertex.getFacesId().get(i);
          IntegrationDomain intDomain = this.getIntegrationDomain("SD-" + faceId);
          HashMap<Object, Object> elementPreviousVariables = (HashMap<Object, Object>) ((CellBasedSmoothingDomain) intDomain).getDg().getRepresentation().getPreviousVariables();
          HashMap<Object, Object> elementConstitutiveVariables = (HashMap<Object, Object>) ((CellBasedSmoothingDomain) intDomain).getDg().getRepresentation().getConstitutiveVariables();
          this.averageInternalVariables(nodePreviousVariables, elementPreviousVariables, numberOfAdjacentsElements, isFirst);
          this.averageInternalVariables(nodeConstitutiveVariables, elementConstitutiveVariables, numberOfAdjacentsElements, isFirst);
        }
      }
      node.setNodeValues(Node.PREVIOUS_VARIABLE, nodePreviousVariables);
      node.setNodeValues(Node.CONSTITUTIVE_VARIABLE, nodeConstitutiveVariables);
    }
  }
  
  /**
   * Extrapolate the internal variables to nodes of the model using the least squares approach.
   */
  private void extrapolateInternalVariablesToNodesByLeastSquares() {
    // go through the node list
    Iterator<Node> nodesIterator = this.nodesList.iterator();
    ArrayList<Degeneration> degenerationList = new ArrayList<Degeneration>();
    while (nodesIterator.hasNext()) {
      Node node = nodesIterator.next();
      // get the fem vertex
      Vertex vertex = this.getFemHeds().getVertex(node.getLabel());
      // get the adjacents elements/faces to the vertex
      double numberOfAdjacentsElements = 0.0;
      for (String faceId : vertex.getFacesId()) {
        Element element = this.getElement(faceId);
        if (element != null) {
          numberOfAdjacentsElements ++;
          degenerationList.add(element.getDegenerations().get(0));
        }
      }
      // verify if it exists meshfree domains
      Set<String> updatedMeshfreeHEKeys = new HashSet<String>();
      if (this.getIntegrationDomains().size() != 0) {
        Set<String> meshfreeHEKeys = this.getDomainTopologies().keySet();
        for (String key : meshfreeHEKeys) {
          // get the vertex in the meshfree domains (if it exists) 
          Vertex meshfreeVertex = this.getDomainTopologies().get(key).getVertex(node.getLabel());
          System.out.println("***************************************************************************");
          System.out.println("Node: " + node.getLabel());
          System.out.println("Vertex: " + meshfreeVertex.getId());
          System.out.println("***************************************************************************");
          if (meshfreeVertex.getId() != null) {
            numberOfAdjacentsElements = numberOfAdjacentsElements + node.getRecurrenceNumber();
            updatedMeshfreeHEKeys.add(key);
          }
        }
      }
      
      // add the meshfree's degenerations to the list - at this moment this code works only for cell based
      for (String key : updatedMeshfreeHEKeys) {
        Vertex meshfreeVertex = this.getDomainTopologies().get(key).getVertex(node.getLabel());
        if (this.getIntegrationDomainStrategy() instanceof CsPimTriangular2dStrategy) {
          for (int i = 0; i < meshfreeVertex.getFacesId().size(); i++) {
            String faceId = meshfreeVertex.getFacesId().get(i);
            IntegrationDomain intDomain = this.getIntegrationDomain("SD-" + faceId);
            degenerationList.add(((CellBasedSmoothingDomain) intDomain).getDg());
          }
        } else if (this.getIntegrationDomainStrategy() instanceof EsPim2dStrategy) {
          HashSet<Edge> edgesList = new HashSet<>(); 
          for (int i = 0; i < meshfreeVertex.getFacesId().size(); i++) {
            String faceId = meshfreeVertex.getFacesId().get(i);
            Face face = this.getDomainTopologies().get(key).getFace(faceId);
            Edge[] edges = face.getEdges(meshfreeVertex);
            edgesList.add(edges[0]);
            edgesList.add(edges[1]);
          }
          for (Edge edge : edgesList) {
            IntegrationDomain intDomain = this.getIntegrationDomain("SD-" + edge.getId());
            degenerationList.add(((EdgeBasedSmoothingDomain) intDomain).getDg());
          }
        } else if (this.getIntegrationDomainStrategy() instanceof NsPim2dStrategy) {
//          IntegrationDomain intDomain = this.getIntegrationDomain("SD-" + node.getLabel());
//          degenerationList.add(((NodeBasedSmoothingDomain) intDomain).getDg());
        }
      }
      
      if (!degenerationList.isEmpty()) {
        this.leastSquaresInternalVariable(node, degenerationList, Node.PREVIOUS_VARIABLE);
        this.leastSquaresInternalVariable(node, degenerationList, Node.CONSTITUTIVE_VARIABLE);
      }
    }
  }
  
  
  /**
   * Perform a average of the internal variables.
   * 
   * @param setInternalVariables a HashMap<Object, Object> that will be set the internal variables
   * @param getInternalVariables a HashMap<Object, Object> that will be get the internal variables
   * @param numberOfAdjacentElements a number of adjacent elements of the node 
   * @param isFirst inform if the first time that perform this method
   */
  private void averageInternalVariables(HashMap<Object, Object> setInternalVariables, HashMap<Object, Object> getInternalVariables, double numberOfAdjacentElements, boolean isFirst) {
    Set<Object> pvKeyList = getInternalVariables.keySet();
    for (Object pvKey : pvKeyList) {
      Object pv = getInternalVariables.get(pvKey);
      if (pv instanceof Double) {
        Double newValue = (Double) pv / numberOfAdjacentElements;
        if (isFirst) {
          setInternalVariables.put(pvKey, newValue);
        } else {
          Double currentValue = (Double) setInternalVariables.get(pvKey);
          setInternalVariables.put(pvKey, (currentValue + newValue));
        }
      } else if (pv instanceof IVector) {
        IVector newValue = (IVector)((IVector) pv).clone();
        newValue.scale((1.0 / numberOfAdjacentElements));
        if (isFirst) {
          setInternalVariables.put(pvKey, newValue);
        } else {
          IVector currentValue = (IVector) setInternalVariables.get(pvKey);
          newValue.add(currentValue);
          setInternalVariables.put(pvKey, newValue);
        }
      } else if (pv instanceof IMatrix) {
        IMatrix newValue = (IMatrix) ((IMatrix) pv).clone();
        newValue.scale((1.0 / numberOfAdjacentElements));
        if (isFirst) {
          setInternalVariables.put(pvKey, newValue);
        } else {
          IMatrix currentValue = (IMatrix) setInternalVariables.get(pvKey);
          newValue.add(currentValue);
          setInternalVariables.put(pvKey, newValue);
        }
      } else if (pv instanceof Tensor) {
        Tensor newValue = (Tensor) ((Tensor) pv).clone();
        newValue.scale((1.0 / numberOfAdjacentElements));
        if (isFirst) {
          setInternalVariables.put(pvKey, newValue);
        } else {
          Tensor currentValue = (Tensor) setInternalVariables.get(pvKey);
          newValue.add(currentValue);
          setInternalVariables.put(pvKey, newValue);
        }
      } else if (pv instanceof Boolean) {
        Boolean newValue = (Boolean) pv; 
        if (isFirst) {
          setInternalVariables.put(pvKey, newValue);
        } else {
          Boolean currentValue = (Boolean) setInternalVariables.get(pvKey);
          if (currentValue) {
            setInternalVariables.put(pvKey, newValue);
          }
        }
      } else {
        setInternalVariables.put(pvKey, pv);
      }
    }
  }
  
  private void leastSquaresInternalVariable(Node interestPoint, ArrayList<Degeneration> degenerationList, String variables) {
    
    // get the minimum and maximum values of the coordinates
    
    IMatrix A = new IMatrix(this.numberOfMonomials, this.numberOfMonomials);
    A.setZero();
    for (Degeneration dg : degenerationList) {
      double x = dg.getRepresentation().getCartesianCoords().getX();
      double y = dg.getRepresentation().getCartesianCoords().getY();
      IMatrix P = this.getPolynomioP(x, y);
      A.add(P.transpose3().mul2(P));
    }

    // create a map with new previous variables
    HashMap<Object, Object> newVariables = new HashMap<>();
    Set<Object> keyVList = null;
    if (variables.equals(Node.PREVIOUS_VARIABLE)) {
      keyVList = degenerationList.get(0).getRepresentation().getPreviousVariables().keySet();
    } else if (variables.equals(Node.CONSTITUTIVE_VARIABLE)) {
      keyVList = degenerationList.get(0).getRepresentation().getConstitutiveVariables().keySet();
    }
    
    for (Object key : keyVList) {
      Object intVarType = null;
      if (variables.equals(Node.PREVIOUS_VARIABLE)) {
        intVarType = degenerationList.get(0).getRepresentation().getPreviousVariables().get((String) key);
      } else if (variables.equals(Node.CONSTITUTIVE_VARIABLE)) {
        intVarType = degenerationList.get(0).getRepresentation().getConstitutiveVariables().get((String) key);
      }
      // if internal variable type is Double
      if (intVarType instanceof Double) {
        IMatrix b = new IMatrix(this.numberOfMonomials, 1);
        b.setZero();
        for (Degeneration dg : degenerationList) {
          Double intVarValue = null;
          if (variables.equals(Node.PREVIOUS_VARIABLE)) {
            intVarValue = (Double) dg.getRepresentation().getPreviousVariables((String) key);
          } else if (variables.equals(Node.CONSTITUTIVE_VARIABLE)) {
            intVarValue = (Double) dg.getRepresentation().getConstitutiveVariables((String) key);
          }
          double x = dg.getRepresentation().getCartesianCoords().getX();
          double y = dg.getRepresentation().getCartesianCoords().getY();
          IMatrix P = this.getPolynomioP(x, y);
          b.add(P.transpose3().scale2(intVarValue));
        }
        IMatrix a = A.inverseJama().mul2(b);
        IMatrix p = this.getPolynomioP(interestPoint.getX(), interestPoint.getY());
        IMatrix intVar = p.mul2(a);
        newVariables.put(key, intVar.getElement(0, 0));

        // if internal variable type is IVector
      } else if (intVarType instanceof IVector) {
        IMatrix b = new IMatrix(this.numberOfMonomials, ((IVector) intVarType).getSize());
        b.setZero();
        for (Degeneration dg : degenerationList) {
          IVector intVarValue = null;
          if (variables.equals(Node.PREVIOUS_VARIABLE)) {
            intVarValue = (IVector) ((IVector) dg.getRepresentation().getPreviousVariables((String) key)).clone();
          } else if (variables.equals(Node.CONSTITUTIVE_VARIABLE)) {
            intVarValue = (IVector) ((IVector) dg.getRepresentation().getConstitutiveVariables((String) key)).clone();
          }
          double x = dg.getRepresentation().getCartesianCoords().getX();
          double y = dg.getRepresentation().getCartesianCoords().getY();
          IMatrix P = this.getPolynomioP(x, y);
          b.add(P.transpose3().mul2(intVarValue.toMatrix().transpose3()));
        }
        IMatrix a = A.inverseJama().mul2(b);
        IMatrix p = this.getPolynomioP(interestPoint.getX(), interestPoint.getY());
        IMatrix intVar = p.mul2(a);
        newVariables.put(key, intVar.transpose3().toVector());
        
        // if internal variable type is IMatrix
      } else if (intVarType instanceof IMatrix) {
        IMatrix b = new IMatrix(this.numberOfMonomials, ((IMatrix) intVarType).getNumRow() * ((IMatrix) intVarType).getNumCol());
        b.setZero();
        for (Degeneration dg : degenerationList) {
          IMatrix intVarValue = null;
          if (variables.equals(Node.PREVIOUS_VARIABLE)) {
            intVarValue = (IMatrix) ((IMatrix) dg.getRepresentation().getPreviousVariables((String) key)).clone();
          } else if (variables.equals(Node.CONSTITUTIVE_VARIABLE)) {
            intVarValue = (IMatrix) ((IMatrix) dg.getRepresentation().getConstitutiveVariables((String) key)).clone();
          }
          double x = dg.getRepresentation().getCartesianCoords().getX();
          double y = dg.getRepresentation().getCartesianCoords().getY();
          IMatrix P = this.getPolynomioP(x, y);
          b.add(P.transpose3().mul2(intVarValue.toVectorByRow().toMatrix()));
        }
        IMatrix a = A.inverseJama().mul2(b);
        IMatrix p = this.getPolynomioP(interestPoint.getX(), interestPoint.getY());
        IMatrix intVar = p.mul2(a);
        newVariables.put(key, intVar.transpose3().toVector().toMatrixByRow());
        
        // if internal variable type is Tensor
      } else if (intVarType instanceof Tensor) {
        IMatrix b = new IMatrix(this.numberOfMonomials, ((Tensor) intVarType).getNumRow() * ((Tensor) intVarType).getNumCol());
        b.setZero();
        for (Degeneration dg : degenerationList) {
          Tensor intVarValue = null;
          if (variables.equals(Node.PREVIOUS_VARIABLE)) {
            intVarValue = (Tensor) ((Tensor) dg.getRepresentation().getPreviousVariables((String) key)).clone();
          } else if (variables.equals(Node.CONSTITUTIVE_VARIABLE)) {
            intVarValue = (Tensor) ((Tensor) dg.getRepresentation().getConstitutiveVariables((String) key)).clone();
          }
          double x = dg.getRepresentation().getCartesianCoords().getX();
          double y = dg.getRepresentation().getCartesianCoords().getY();
          IMatrix P = this.getPolynomioP(x, y);
          b.add(P.transpose3().mul2(intVarValue.secondOrderToVector().transpose3()));
        }
        IMatrix a = A.inverseJama().mul2(b);
        IMatrix p = this.getPolynomioP(interestPoint.getX(), interestPoint.getY());
        IMatrix intVar = p.mul2(a);
        newVariables.put(key, intVar.transpose3().toVector().toMatrixByRow().toSecondOrderTensor());
        
        // if internal variable type is Boolean
      } else if (intVarType instanceof Boolean) {
        Boolean intVarValue = true;
        Iterator<Degeneration> ivIterator = degenerationList.iterator();
        while (ivIterator.hasNext() && intVarValue) {
          Degeneration dg = (Degeneration) ivIterator.next();
          if (variables.equals(Node.PREVIOUS_VARIABLE)) {
            intVarValue = (Boolean) dg.getRepresentation().getPreviousVariables((String) key);
          } else if (variables.equals(Node.CONSTITUTIVE_VARIABLE)) {
            intVarValue = (Boolean) dg.getRepresentation().getPreviousVariables((String) key);
          }
        }
        newVariables.put(key, intVarValue);
      } else {
        
      }
    }
    interestPoint.setNodeValues(variables, newVariables);
  }
  

//  private void leastSquaresInternalVariable(Node interestPoint, ArrayList<Degeneration> degenerationList) {
//    
//    // get the minimum and maximum values of the coordinates
////    IVector minMaxCoords = this.minimumAndMaximumValuesOfCoordinates(degenerationList);
//    
//    IMatrix A = new IMatrix(this.numberOfMonomials, this.numberOfMonomials);
//    A.setZero();
//    for (Degeneration dg : degenerationList) {
////      double x = -1 + 2 * ((dg.getRepresentation().getCartesianCoords().getX() - minMaxCoords.getElement(0)) / (minMaxCoords.getElement(2) - minMaxCoords.getElement(0)));
////      double y = -1 + 2 * ((dg.getRepresentation().getCartesianCoords().getY() - minMaxCoords.getElement(1)) / (minMaxCoords.getElement(3) - minMaxCoords.getElement(1)));
//      double x = dg.getRepresentation().getCartesianCoords().getX();
//      double y = dg.getRepresentation().getCartesianCoords().getY();
//      IMatrix P = this.getPolynomioP(x, y);
//      A.add(P.transpose3().mul2(P));
//    }
//
//    // create a map with new previous variables
//    HashMap<Object, Object> newPreviousVariables = new HashMap<>();
//    Set<Object> keyPVList = degenerationList.get(0).getRepresentation().getPreviousVariables().keySet();
//    for (Object keyPV : keyPVList) {
//      Object intVarType = degenerationList.get(0).getRepresentation().getPreviousVariables().get((String) keyPV);
//      // if internal variable type is Double
//      if (intVarType instanceof Double) {
//        IMatrix b = new IMatrix(this.numberOfMonomials, 1);
//        b.setZero();
//        for (Degeneration dg : degenerationList) {
//          Double intVarValue = (Double) dg.getRepresentation().getPreviousVariables((String) keyPV);
////          double x = -1 + 2 * ((dg.getRepresentation().getCartesianCoords().getX() - minMaxCoords.getElement(0)) / (minMaxCoords.getElement(2) - minMaxCoords.getElement(0)));
////          double y = -1 + 2 * ((dg.getRepresentation().getCartesianCoords().getY() - minMaxCoords.getElement(1)) / (minMaxCoords.getElement(3) - minMaxCoords.getElement(1)));
//          double x = dg.getRepresentation().getCartesianCoords().getX();
//          double y = dg.getRepresentation().getCartesianCoords().getY();
//          IMatrix P = this.getPolynomioP(x, y);
//          b.add(P.transpose3().scale2(intVarValue));
//        }
//        IMatrix a = A.inverseJama().mul2(b);
//        IMatrix p = this.getPolynomioP(interestPoint.getX(), interestPoint.getY());
//        IMatrix intVar = p.mul2(a);
//        newPreviousVariables.put(keyPV, intVar.getElement(0, 0));
//
//        // if internal variable type is IVector
//      } else if (intVarType instanceof IVector) {
//        IMatrix b = new IMatrix(this.numberOfMonomials, ((IVector) intVarType).getSize());
//        b.setZero();
//        for (Degeneration dg : degenerationList) {
//          IVector intVarValue = (IVector) ((IVector) dg.getRepresentation().getPreviousVariables((String) keyPV)).clone();
////          double x = -1 + 2 * ((dg.getRepresentation().getCartesianCoords().getX() - minMaxCoords.getElement(0)) / (minMaxCoords.getElement(2) - minMaxCoords.getElement(0)));
////          double y = -1 + 2 * ((dg.getRepresentation().getCartesianCoords().getY() - minMaxCoords.getElement(1)) / (minMaxCoords.getElement(3) - minMaxCoords.getElement(1)));
//          double x = dg.getRepresentation().getCartesianCoords().getX();
//          double y = dg.getRepresentation().getCartesianCoords().getY();
//          IMatrix P = this.getPolynomioP(x, y);
//          b.add(P.transpose3().mul2(intVarValue.toMatrix().transpose3()));
//        }
//        IMatrix a = A.inverseJama().mul2(b);
//        IMatrix p = this.getPolynomioP(interestPoint.getX(), interestPoint.getY());
//        IMatrix intVar = p.mul2(a);
//        newPreviousVariables.put(keyPV, intVar.transpose3().toVector());
//        
//        // if internal variable type is IMatrix
//      } else if (intVarType instanceof IMatrix) {
//        IMatrix b = new IMatrix(this.numberOfMonomials, ((IMatrix) intVarType).getNumRow() * ((IMatrix) intVarType).getNumCol());
//        b.setZero();
//        for (Degeneration dg : degenerationList) {
//          IMatrix intVarValue = (IMatrix) ((IMatrix) dg.getRepresentation().getPreviousVariables((String) keyPV)).clone();
////          double x = -1 + 2 * ((dg.getRepresentation().getCartesianCoords().getX() - minMaxCoords.getElement(0)) / (minMaxCoords.getElement(2) - minMaxCoords.getElement(0)));
////          double y = -1 + 2 * ((dg.getRepresentation().getCartesianCoords().getY() - minMaxCoords.getElement(1)) / (minMaxCoords.getElement(3) - minMaxCoords.getElement(1)));
//          double x = dg.getRepresentation().getCartesianCoords().getX();
//          double y = dg.getRepresentation().getCartesianCoords().getY();
//          IMatrix P = this.getPolynomioP(x, y);
//          b.add(P.transpose3().mul2(intVarValue.toVectorByRow().toMatrix()));
//        }
//        IMatrix a = A.inverseJama().mul2(b);
//        IMatrix p = this.getPolynomioP(interestPoint.getX(), interestPoint.getY());
//        IMatrix intVar = p.mul2(a);
//        newPreviousVariables.put(keyPV, intVar.transpose3().toVector().toMatrixByRow());
//        
//        // if internal variable type is Tensor
//      } else if (intVarType instanceof Tensor) {
//        IMatrix b = new IMatrix(this.numberOfMonomials, ((Tensor) intVarType).getNumRow() * ((Tensor) intVarType).getNumCol());
//        b.setZero();
//        for (Degeneration dg : degenerationList) {
//          Tensor intVarValue = (Tensor) ((Tensor) dg.getRepresentation().getPreviousVariables((String) keyPV)).clone();
////          double x = -1 + 2 * ((dg.getRepresentation().getCartesianCoords().getX() - minMaxCoords.getElement(0)) / (minMaxCoords.getElement(2) - minMaxCoords.getElement(0)));
////          double y = -1 + 2 * ((dg.getRepresentation().getCartesianCoords().getY() - minMaxCoords.getElement(1)) / (minMaxCoords.getElement(3) - minMaxCoords.getElement(1)));
//          double x = dg.getRepresentation().getCartesianCoords().getX();
//          double y = dg.getRepresentation().getCartesianCoords().getY();
//          IMatrix P = this.getPolynomioP(x, y);
//          b.add(P.transpose3().mul2(intVarValue.secondOrderToVector()));
//        }
//        IMatrix a = A.inverseJama().mul2(b);
//        IMatrix p = this.getPolynomioP(interestPoint.getX(), interestPoint.getY());
//        IMatrix intVar = p.mul2(a);
//        newPreviousVariables.put(keyPV, intVar.transpose3().toVector().toMatrixByRow().toSecondOrderTensor());
//        
//        // if internal variable type is Boolean
//      } else if (intVarType instanceof Boolean) {
//        Boolean intVarValue = true;
//        Iterator<Degeneration> ivIterator = degenerationList.iterator();
//        while (ivIterator.hasNext() && intVarValue) {
//          Degeneration dg = (Degeneration) ivIterator.next();
//          intVarValue = (Boolean) dg.getRepresentation().getPreviousVariables((String) keyPV);
//        }
//        newPreviousVariables.put(keyPV, intVarValue);
//      } else {
//        
//      }
//    }
//    interestPoint.setNodeValues(Node.PREVIOUS_VARIABLE, newPreviousVariables);
//
//    // create a map with new previous variables
//    HashMap<Object, Object> newConstitutiveVariables = new HashMap<>();
//    Set<Object> keyCVList = degenerationList.get(0).getRepresentation().getConstitutiveVariables().keySet();
//    for (Object keyCV : keyCVList) {
//      Object intVarType = degenerationList.get(0).getRepresentation().getConstitutiveVariables().get((String) keyCV);
//      // if internal variable type is Double
//      if (intVarType instanceof Double) {
//        IMatrix b = new IMatrix(this.numberOfMonomials, 1);
//        b.setZero();
//        for (Degeneration dg : degenerationList) {
//          Double intVarValue = (Double) dg.getRepresentation().getConstitutiveVariables((String) keyCV);
////          double x = -1 + 2 * ((dg.getRepresentation().getCartesianCoords().getX() - minMaxCoords.getElement(0)) / (minMaxCoords.getElement(2) - minMaxCoords.getElement(0)));
////          double y = -1 + 2 * ((dg.getRepresentation().getCartesianCoords().getY() - minMaxCoords.getElement(1)) / (minMaxCoords.getElement(3) - minMaxCoords.getElement(1)));
//          double x = dg.getRepresentation().getCartesianCoords().getX();
//          double y = dg.getRepresentation().getCartesianCoords().getY();
//          IMatrix P = this.getPolynomioP(x, y);
//          b.add(P.transpose3().scale2(intVarValue));
//        }
//        IMatrix a = A.inverseJama().mul2(b);
//        IMatrix p = this.getPolynomioP(interestPoint.getX(), interestPoint.getY());
//        IMatrix intVar = p.mul2(a);
//        newConstitutiveVariables.put(keyCV, intVar.getElement(0, 0));
//
//        // if internal variable type is IVector
//      } else if (intVarType instanceof IVector) {
//        IMatrix b = new IMatrix(this.numberOfMonomials, ((IVector) intVarType).getSize());
//        b.setZero();
//        for (Degeneration dg : degenerationList) {
//          IVector intVarValue = (IVector) ((IVector) dg.getRepresentation().getConstitutiveVariables((String) keyCV)).clone();
////          double x = -1 + 2 * ((dg.getRepresentation().getCartesianCoords().getX() - minMaxCoords.getElement(0)) / (minMaxCoords.getElement(2) - minMaxCoords.getElement(0)));
////          double y = -1 + 2 * ((dg.getRepresentation().getCartesianCoords().getY() - minMaxCoords.getElement(1)) / (minMaxCoords.getElement(3) - minMaxCoords.getElement(1)));
//          double x = dg.getRepresentation().getCartesianCoords().getX();
//          double y = dg.getRepresentation().getCartesianCoords().getY();
//          IMatrix P = this.getPolynomioP(x, y);
//          b.add(P.transpose3().mul2(intVarValue.toMatrix().transpose3()));
//        }
//        IMatrix a = A.inverseJama().mul2(b);
//        IMatrix p = this.getPolynomioP(interestPoint.getX(), interestPoint.getY());
//        IMatrix intVar = p.mul2(a);
//        newConstitutiveVariables.put(keyCV, intVar.transpose3().toVector());
//        
//        // if internal variable type is IMatrix
//      } else if (intVarType instanceof IMatrix) {
//        IMatrix b = new IMatrix(this.numberOfMonomials, ((IMatrix) intVarType).getNumRow() * ((IMatrix) intVarType).getNumCol());
//        b.setZero();
//        for (Degeneration dg : degenerationList) {
//          IMatrix intVarValue = (IMatrix) ((IMatrix) dg.getRepresentation().getConstitutiveVariables((String) keyCV)).clone();
////          double x = -1 + 2 * ((dg.getRepresentation().getCartesianCoords().getX() - minMaxCoords.getElement(0)) / (minMaxCoords.getElement(2) - minMaxCoords.getElement(0)));
////          double y = -1 + 2 * ((dg.getRepresentation().getCartesianCoords().getY() - minMaxCoords.getElement(1)) / (minMaxCoords.getElement(3) - minMaxCoords.getElement(1)));
//          double x = dg.getRepresentation().getCartesianCoords().getX();
//          double y = dg.getRepresentation().getCartesianCoords().getY();
//          IMatrix P = this.getPolynomioP(x, y);
//          b.add(P.transpose3().mul2(intVarValue.toVectorByRow().toMatrix()));
//        }
//        IMatrix a = A.inverseJama().mul2(b);
//        IMatrix p = this.getPolynomioP(interestPoint.getX(), interestPoint.getY());
//        IMatrix intVar = p.mul2(a);
//        newConstitutiveVariables.put(keyCV, intVar.transpose3().toVector().toMatrixByRow());
//        
//        // if internal variable type is Tensor
//      } else if (intVarType instanceof Tensor) {
//        IMatrix b = new IMatrix(this.numberOfMonomials, ((Tensor) intVarType).getNumRow() * ((Tensor) intVarType).getNumCol());
//        b.setZero();
//        for (Degeneration dg : degenerationList) {
//          Tensor intVarValue = (Tensor) ((Tensor) dg.getRepresentation().getConstitutiveVariables((String) keyCV)).clone();
////          double x = -1 + 2 * ((dg.getRepresentation().getCartesianCoords().getX() - minMaxCoords.getElement(0)) / (minMaxCoords.getElement(2) - minMaxCoords.getElement(0)));
////          double y = -1 + 2 * ((dg.getRepresentation().getCartesianCoords().getY() - minMaxCoords.getElement(1)) / (minMaxCoords.getElement(3) - minMaxCoords.getElement(1)));
//          double x = dg.getRepresentation().getCartesianCoords().getX();
//          double y = dg.getRepresentation().getCartesianCoords().getY();
//          IMatrix P = this.getPolynomioP(x, y);
//          b.add(P.transpose3().mul2(intVarValue.secondOrderToVector().transpose3()));
//        }
//        IMatrix a = A.inverseJama().mul2(b);
//        IMatrix p = this.getPolynomioP(interestPoint.getX(), interestPoint.getY());
//        IMatrix intVar = p.mul2(a);
//        newConstitutiveVariables.put(keyCV, intVar.transpose3().toVector().toMatrixByRow().toSecondOrderTensor());
//        
//        // if internal variable type is Boolean
//      } else if (intVarType instanceof Boolean) {
//        Boolean intVarValue = true;
//        Iterator<Degeneration> ivIterator = degenerationList.iterator();
//        while (ivIterator.hasNext() && intVarValue) {
//          Degeneration dg = (Degeneration) ivIterator.next();
//          intVarValue = (Boolean) dg.getRepresentation().getPreviousVariables((String) keyCV);
//        }
//        newConstitutiveVariables.put(keyCV, intVarValue);
//      } else {
//        
//      }
//    }
//    interestPoint.setNodeValues(Node.CONSTITUTIVE_VARIABLE, newConstitutiveVariables);
//  }
  
  
  /**
   * Update the recurrence number of the meshfree nodes.
   */
  private void updateRecurrenceNumber() {
    Set<String> keyList = this.getDomainTopologies().keySet();
    Iterator<String> keyIterator1 = keyList.iterator();
    while (keyIterator1.hasNext()) {
      String key = (String) keyIterator1.next();
      LinkedList<Vertex> vertexList = this.getDomainTopologies().get(String.valueOf(key)).getVerticesList();
      for (Vertex vertex : vertexList) {
        if (vertex.getFacesId() != null) {
          vertex.getFacesId().clear();
        } else {
          vertex.setFacesId(new ArrayList<String>());
        }
        Node node = this.getNode(vertex.getId());
        node.setRecurrenceNumber(0);
      }
    }
    
    Iterator<String> keyIterator2 = keyList.iterator();
    while (keyIterator2.hasNext()) {
      String key = (String) keyIterator2.next();
      LinkedList<Face> faceList = this.getDomainTopologies().get(String.valueOf(key)).getFacesList();
      for (Face face : faceList) {
        LinkedList<Loop> loopList = face.getLoopList();
        for (Loop loop : loopList) {
          List<HalfEdge> heList = loop.getHalfEdgeList();
          for (HalfEdge he : heList) {
            he.getVertex().getFacesId().add(face.getId());
            Node node = this.getNode(he.getId());
            node.incrementRecurrenceNumber();
          }
        }
      }
    }
  }


  /**
   * Set the state variable values to new nodes created in the center of mass of element and remove it from the element list of the model.
   */
  private void setStateVariableToNewNodesAndRemoveElementsFromModel(HashSet<Element> elementList, HashMap<String, Node> newNodesList) {
    ArrayList<Node> newNodesArrayList = new ArrayList<Node>();
    for (Element element : elementList) {
      Node node = newNodesList.get(element.getLabel());
      double svx = 0.0;
      double svy = 0.0;
      DoublePointValues doublePointValue = new DoublePointValues();
      for (ElementNode elemNode : element.getIncidence()) {
        DoublePointValues dpv = (DoublePointValues) elemNode.getNode().getNodeValues().get(Node.STATE_VARIABLE);
        svx += dpv.getDoublePointValue(0);
        svy += dpv.getDoublePointValue(1);
      }
      doublePointValue.addDoublePointValue(0, svx/3.0);
      doublePointValue.addDoublePointValue(1, svy/3.0);
      node.setNodeValues(Node.STATE_VARIABLE, doublePointValue);
      newNodesArrayList.add(node);
      this.getElementsList().remove(element);
    }
    this.setNewNodesList(newNodesArrayList);
  }
  
  /**
   * Set the internal variables to meshfree domains.
   */
  @SuppressWarnings("unchecked")
  private void setInternalVariablesToMeshfreeDomains() {

    HashMap<Object, Object> meshfreePreviousVariables = new HashMap<Object, Object>();
    HashMap<Object, Object> meshfreeConstitutiveVariables = new HashMap<Object, Object>();

    for (String key : this.getDomainTopologies().keySet()) {
      HalfEdgeDataStructure heds = this.getDomainTopologies().get(key);
      if (this.getIntegrationDomainStrategy() instanceof CsPimTriangular2dStrategy) {
        for (Face face : heds.getFacesList()) {
          double numberOfNodes = face.getVertices().size();
          boolean isFirst = true;
          for (Vertex vertex : face.getVertices()) {
            Node node = this.getNode(vertex.getId());
            HashMap<Object, Object> nodePreviousVariables = (HashMap<Object, Object>) node.getNodeValues().get(Node.PREVIOUS_VARIABLE);
            HashMap<Object, Object> nodeConstitutiveVariables = (HashMap<Object, Object>) node.getNodeValues().get(Node.CONSTITUTIVE_VARIABLE);
            this.averageInternalVariables(meshfreePreviousVariables, nodePreviousVariables, numberOfNodes, isFirst);
            this.averageInternalVariables(meshfreeConstitutiveVariables, nodeConstitutiveVariables, numberOfNodes, isFirst);
            isFirst = false;
          }
          
          for (IntegrationCell cell : this.getIntegrationDomain("SD-" + face.getId()).getIntegrationCells()) {
            cell.getDegenerations().get(0).getRepresentation().setConstitutiveVariables(meshfreeConstitutiveVariables);
            cell.getDegenerations().get(0).getRepresentation().setPreviousVariables(meshfreePreviousVariables);
          }
          
          ((CellBasedSmoothingDomain) this.getIntegrationDomain("SD-" + face.getId())).getDg().getRepresentation().setConstitutiveVariables(meshfreeConstitutiveVariables);
          ((CellBasedSmoothingDomain) this.getIntegrationDomain("SD-" + face.getId())).getDg().getRepresentation().setPreviousVariables(meshfreePreviousVariables);
        }          
      } else if (this.getIntegrationDomainStrategy() instanceof EsPim2dStrategy) {
        
      } else if (this.getIntegrationDomainStrategy() instanceof NsPim2dStrategy) {
        
      }
    }
  }
  
  /**
   * Removes the nodes contained in the nodesList from the meshfreeNodesList. 
   * @param meshfreeNodesList the meshfree nodes
   * @param nodesList the list of nodes that are been changed in this moment
   * @return the list of nodes that are not been changed in this moment
   */
  private HashSet<Node> removeNodesListFromMeshfreeNodesList(HashSet<Node> meshfreeNodesList, HashSet<Node> nodesList) {
    HashSet<Node> meshfreeNodeUpdate = new HashSet<Node>();
    for (Node meshfreeNode : meshfreeNodesList) {
      boolean same = false;
      Iterator<Node> nodeIterator = nodesList.iterator();
      while (nodeIterator.hasNext() && !same) {
        Node node = (Node) nodeIterator.next();
        if (node.getLabel().equals(meshfreeNode.getLabel())) {
          same = true;
        }
      }
      if (!same) {
        meshfreeNodeUpdate.add(meshfreeNode);
      }
    }
    return meshfreeNodeUpdate;
  }
  
  /**
   * Update meshfree nodes list
   */
  private void updateMeshfreeNodesList() {
    for (Node node : this.newNodesList) {
      this.meshfreeNodesList.add(node);
    }
  }
  
  
  private IVector minimumAndMaximumValuesOfCoordinates(ArrayList<Degeneration> internalVariable) {
    IVector minMaxCoords = new IVector(4);
    double xmin = 1e20;
    double xmax = 0.0;
    double ymin = 1e20;
    double ymax = 0.0;
    for (Degeneration dg : internalVariable) {
      IPoint3d point = dg.getRepresentation().getCartesianCoords();
      if(point.getX() < xmin) {
        xmin = point.getX();
      }
      if(point.getX() > xmax) {
        xmax = point.getX();
      }
      if(point.getY() < ymin) {
        ymin = point.getY();
      }
      if(point.getY() > ymax) {
        ymax = point.getY();
      }
    }
    
    minMaxCoords.addElement(0, xmin);
    minMaxCoords.addElement(1, ymin);
    minMaxCoords.addElement(2, xmax);
    minMaxCoords.addElement(3, ymax);
    
    return minMaxCoords;
  }
  
  private IMatrix getPolynomioP(double xi, double yi) {
    IMatrix p = new IMatrix(1, numberOfMonomials);
    int i = 1;
    int r = 0;
    int s = 0;
    int k = 1;
    
    while (i < numberOfMonomials) {
      for (int j = 1; j <= k; j++) {
        if (i <= numberOfMonomials) {
          r = k - j;
          s = j - 1;
          p.setElement(0, i - 1, Math.pow(xi, r) * Math.pow(yi, s));
          i++;
        }
      }
      k++;
    }
    return p;
  }
  
  public void updateElementListAndNodesList(HashSet<Element> complementaryList) {
    for (Element element : complementaryList) {
      this.elementList.add(element);
      if (element.getShape() instanceof T3) {
        Iterator<ElementNode> insideNodesIterator = element.getVertices().iterator();
        while (insideNodesIterator.hasNext()) {
          ElementNode elementNode = (ElementNode) insideNodesIterator.next();
          this.nodesList.add(elementNode.getNode());
          this.meshfreeNodesList.add(elementNode.getNode());
        }
      }
    }
//    this.extrapolateInternalVariablesToNodes();
    this.extrapolateInternalVariablesToNodesByLeastSquares();
  }
  
}
