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

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Loop;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.Triangular;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.T3;
import br.ufmg.dees.insane.model.meshfreemodel.SmoothedPimMeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.CellBasedSmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.CsPimTriangular2dStrategy;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.EdgeBasedSmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.EsPim2dStrategy;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomainStrategy;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.NodeBasedSmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.NsPim2dStrategy;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.SmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.model.modeldatamanager.CoupledMeshfreeFemDataManager;
import br.ufmg.dees.insane.model.modeldatamanager.CoupledMeshfreeFemModification;
import br.ufmg.dees.insane.model.modeldatamanager.CoupledMeshfreeFemRefinement;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;
import br.ufmg.dees.insane.util.map.IHashMap;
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
//  private CoupledMeshfreeFemDataManager coupledMeshfreeFemDataManager;
  private CoupledMeshfreeFemModification coupledMeshfreeFemModification;
  private CoupledMeshfreeFemRefinement coupledMeshfreeFemRefinement;
  private boolean detectedLocalization = false;
  private boolean refined = false; // StandardNewtonRapshon solution use this attribute to update the matrix and vector
//  private int numberOfElementsChanged = 0;
  private IHashMap<String, Object> values;
  private ArrayList<Node> newNodesList;
  private HashSet<Node> nodesList;
  private HashSet<Node> extrapolateNodesList;
  private HashSet<Node> meshfreeNodesList;

  private LinkedList<Edge> outerDomainEdgeBoundaryList; // list of outer domain edges
  private HashSet<Element> elementList;

//  public static final String EDGE_BOUNDARY = "EDGE_BOUNDARY";

  private int numberOfRefinements = 0; // the number of successive refinements
  
  // This parameters are setting by the user
  private String substitutionMethod = ""; // substitution method that will be employed
  private double factorCriteria = 1.0; // factor to scale the substitution criterion
  private boolean refineMeshfreeArea = true; // use refinements
  private boolean convertIntegrationPoint = true; // convert the integration point to a new node
  private int maxNumberOfRefinements = 100; // define the maximum number of successive refinements
  private String shapeOfSubstitutionArea = "Circle"; // shape of area used to replace the elements for meshfree region
  private double scale = 2.0; // increase the area used to replace the elements for meshfree region
  private double factorCriticalValue = 0.0; // factor to scale the critical value
  private int numberOfMonomials = 3; // number of monomials used to extrapolate the values using the least square method
    
  private ArrayList<Double> strainEnergyList;
  private ArrayList<Double> nodalStrainEnergyList;
  private ArrayList<Double> nodalStrainList;
  
  public CoupledSmoothedPimMeshfreeFemModel() {
    super();
//    this.meshfreeHE = new HashMap<String, HalfEdgeDataStructure>();
//    this.coupledMeshfreeFemDataManager = new CoupledMeshfreeFemDataManager(this);
    this.coupledMeshfreeFemModification = new CoupledMeshfreeFemModification(this);
    this.coupledMeshfreeFemRefinement = new CoupledMeshfreeFemRefinement(this);
    this.values = new IHashMap<String, Object>();
    this.meshfreeNodesList = new HashSet<Node>();
    this.extrapolateNodesList = new HashSet<Node>();
    this.outerDomainEdgeBoundaryList = new LinkedList<>();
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
   * @return coupledMeshfreeFemModification
   */
  public CoupledMeshfreeFemModification getCoupledMeshfreeFemModification() {
    return coupledMeshfreeFemModification;
  }

  /**
   * Set the CoupledMeshfreeFemModification.
   * @param coupledMeshfreeFemModification coupled meshfree-fem model
   */
  public void setCoupledMeshfreeFemModification(CoupledMeshfreeFemModification coupledMeshfreeFemModification) {
    this.coupledMeshfreeFemModification = coupledMeshfreeFemModification;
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
    this.refined = false;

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
      
      HashSet<Element> sLElementList = new HashSet<>();
      
      if (this.substitutionMethod.equals("AcousticTensor")) {
        this.getLocalizationDataManager().compute();
        sLElementList = this.getLocalizationDataManager().getElementList();
      } else if (this.substitutionMethod.equals("StrainEnergy")) {
        sLElementList = this.averageStrainEnergyCriteria();
      } else if (this.substitutionMethod.equals("EquivalentStrain")) {
        sLElementList = this.equivalentStrainCriteria();
      }
      
      /* comentado para testar outra maneira de substituir os elementos */
//      this.getLocalizationDataManager().compute();
      /* adicionado para testar outra maneira de substituir os elementos */
//      HashSet<Element> sLElementList = this.triggerStrainEnergy(); /* usa a energia de deformação */
//      HashSet<Element> sLElementList = this.trigger(); /* usa a deformação equivalente */
      
      if (!sLElementList.isEmpty()) {

        /* comentado para testar outra maneira de substituir os elementos */
//      if (this.getLocalizationDataManager().getElementList().size() != 0) {
        
        System.out.println("#####################################################################################");
        System.out.println("Substituição FEM -> MESHFREE");
        System.out.println("#####################################################################################");
        
        
//        this.numberOfElementsChanged = this.getLocalizationDataManager().getElementList().size();
        this.detectedLocalization = true;
        
        this.numberOfRefinements = 0;

        /* comentado para testar outra maneira de substituir os elementos */
        // get the element list due the region previously determined.
//        HashSet<Element> sLElementList = this.getLocalizationDataManager().getElementList();
        
        if (this.shapeOfSubstitutionArea.equals("Square")) {
          this.elementList = this.getElementListBySquare(sLElementList);
        } else if (this.shapeOfSubstitutionArea.equals("Circle")) {
          this.elementList = this.getElementListByCircle(sLElementList);
        }

        // extrapolate the internal variables to nodes of the element list.
        this.extrapolateInternalVariablesToNodesByLeastSquares(this.extrapolateNodesList);   
        
        // clear the meshfree model information.
        this.getIntegrationDomains().clear();
        this.getIntegrationCellsVertices().clear();
        
        // modify the model creating the meshfree domain based on the element list.
        this.coupledMeshfreeFemModification.modifyCoupledMeshfreeFemModel(elementList);

        // initializes the integration domains.
        this.initIntegrationDomains();
        
        // initializes the support domains of the model at each integration point, and find their support nodes.
        this.initSupportDomains();
        
        // evaluates the shape functions at each integration points.
        this.computeShapeFunctions();
        
        // set the state variable to new nodes and remove the elements replaced to meshfree from the model.
        IHashMap<String, Node> newNodesList = this.coupledMeshfreeFemModification.getNewNodesList();
        this.setStateVariableToNewNodesAndRemoveElementsFromModel(elementList, newNodesList);
        
        // set the internal variables to meshfree domain.
        this.setInternalVariablesToMeshfreeDomains();
        
        // update the recurrence number of the nodes.
        this.updateRecurrenceNumber();
        
        // update the meshfree nodes list.
        this.updateMeshfreeNodesList();
        
        // update outer domain edges boundary list
        this.outerDomainEdgeBoundaryList.clear();
        this.updateMeshfreeBoundaryRegions(this.coupledMeshfreeFemModification.getEdgeBoundary());
        
        // clear the fem element list substituted by meshfree.
        this.getLocalizationDataManager().getElementList().clear();
      } 
      
      // this code is responsible to perform the refinement process.
      else if (!this.getDomainTopologies().isEmpty() && this.numberOfRefinements < maxNumberOfRefinements && this.refineMeshfreeArea) {
//        // auxiliary
//        boolean wasRefined = false;

        // scrolls through the list of topological domains.
        IHashMap<String, List<Face>> faceMap = new IHashMap<String, List<Face>>();
        Set<String> keyList = this.getDomainTopologies().keySet();
        Iterator<String> keyListIterator = keyList.iterator();
        while (keyListIterator.hasNext()) {
          String key = (String) keyListIterator.next();
          
          // find the faces (background cells) that meet the requirements for refinement
          List<Face> faceList = this.findCriticalFaces(this.getDomainTopologies().get(key).getFacesList());
          
          // remove from the list the faces that was refined
          this.updateFaceList(faceList);
          
          // add the face list to the map
          if (!faceList.isEmpty()) {
            faceMap.put(key, faceList);
          }
        }
        
        if (!faceMap.isEmpty()) {
          
          // update extrapolate nodes list
          this.updateExtrapolateNodesList(this.meshfreeNodesList);        
          
          // extrapolate the internal variables to nodes
          this.extrapolateInternalVariablesToNodesByLeastSquares(this.extrapolateNodesList);
          
          this.getIntegrationDomains().clear();
          this.getIntegrationCellsVertices().clear();

          // scrolls through the face map
          Set<String> keyFaceMap = faceMap.keySet();
          
          // recreates unrefined meshfree domains 
          if (faceMap.size() != this.getDomainTopologies().size()) {
            Set<String> keyDomainTopologies = this.getDomainTopologies().keySet();
            for (String key : keyDomainTopologies) {
              for (String keyFaceList : keyFaceMap) {
                if (!key.equals(keyFaceList)) {
                  this.coupledMeshfreeFemRefinement.createIntegrationDomains(Integer.valueOf(key));
                }
              }
            }
          }
          
          Iterator<String> keyFaceMapIterator = keyFaceMap.iterator();
          while (keyFaceMapIterator.hasNext()) {
            String key = (String) keyFaceMapIterator.next();
            List<Face> faceList = faceMap.get(key);
            if (!faceList.isEmpty()) {
              // auxiliary to perform the refinement
              this.refined = true;
//              wasRefined = true;
  
              // number of refinements realized
              this.numberOfRefinements++;
  
//              // set the edge boundary in the CoupledMeshfreeFemRefinement
//              this.coupledMeshfreeFemRefinement.setEdgeBoundary(this.coupledMeshfreeFemModification.getEdgeBoundary());
              
              // refine the faces (background cells) of the model
              this.coupledMeshfreeFemRefinement.refineModelByListOfFaces(faceList, key);

              System.out.println("%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%");
              System.out.println("Refinamento n.o: " + (this.numberOfRefinements));
              System.out.println("%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%");
              
              // set the state and internal variables to new nodes
              this.setStateAndInternalVariableToNewNodes(faceList);                        
            }
          }

          
//        }
//        if (wasRefined) {
          // initializes the integration domains
          this.initIntegrationDomains();
          
          // initializes the support domains of the model at each integration point, and find their support nodes
          this.initSupportDomains();
          
          // evaluates the shape functions at each integration points.
          this.computeShapeFunctions();
            
          // set the internal variables to meshfree domain
          this.setInternalVariablesToMeshfreeDomains();
          
          // update the recurrence number of the nodes
          this.updateRecurrenceNumber();
          
          // update outer domain edges boundary list
          this.outerDomainEdgeBoundaryList.clear();
          this.updateMeshfreeBoundaryRegions(this.coupledMeshfreeFemRefinement.getEdgeBoundary());
          
          // update the meshfree nodes list
          this.updateMeshfreeNodesList();
        }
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


  public IHashMap<String, Object> getValues() {
    return values;
  }


  public void setValues(IHashMap<String, Object> values) {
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


  public boolean isRefined() {
    return refined;
  }


  public void setRefined(boolean refined) {
    this.detectedLocalization = refined;
  }

//  public int getNumberOfElementsChanged() {
//    return numberOfElementsChanged;
//  }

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
    for (Node node : meshfreeNodeUpdate) {
      ArrayList<Degeneration> degenerationList = new ArrayList<Degeneration>();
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
        if (meshfreeVertex != null) {
          if (this.getIntegrationDomainStrategy() instanceof CsPimTriangular2dStrategy) {
            for (int i = 0; i < meshfreeVertex.getFacesId().size(); i++) {
              String faceId = meshfreeVertex.getFacesId().get(i);
              IntegrationDomain intDomain = this.getIntegrationDomain("SD-" + faceId);
              degenerationList.add(((CellBasedSmoothingDomain) intDomain).getDg());
            }
          } else if (this.getIntegrationDomainStrategy() instanceof EsPim2dStrategy) {
            for (Edge edge : this.getDomainTopologies().get(key).getEdges(meshfreeVertex)) {
              IntegrationDomain intDomain = this.getIntegrationDomain("SD-" + edge.getId());
              degenerationList.add(((EdgeBasedSmoothingDomain) intDomain).getDg());
            }
          } else if (this.getIntegrationDomainStrategy() instanceof NsPim2dStrategy) {
            IntegrationDomain intDomain = this.getIntegrationDomain("SD-" + node.getLabel());
            degenerationList.add(((NodeBasedSmoothingDomain) intDomain).getDg());
          }
        }
      }
      if (degenerationList.size() >= 2) {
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
  private HashSet<Element> getElementListBySquare(HashSet<Element> elemList) {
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
        if (isInsideRegion && elem.getShape() instanceof T3) {
          newElementList.add(elem);
          Iterator<ElementNode> insideNodesIterator = elem.getVertices().iterator();
          while (insideNodesIterator.hasNext()) {
            ElementNode elementNode = (ElementNode) insideNodesIterator.next();
            this.nodesList.add(elementNode.getNode());
            this.meshfreeNodesList.add(elementNode.getNode());
            for (Edge e : this.femHeds.getEdges(this.femHeds.getVertex((elementNode.getNode().getLabel())))) {
              this.extrapolateNodesList.add(this.getNode(e.getVStart().getId()));
              this.extrapolateNodesList.add(this.getNode(e.getVEnd().getId()));
            }
          }
        }
      }
    }
    return newElementList;
  }
  
  /**
   * Return a list of elements that are inside a circle created from the centroid of the reference elements.
   * @param elemList reference elements
   * @return list of elements
   */
  private HashSet<Element> getElementListByCircle(HashSet<Element> elemList) {
    HashSet<Element> newElementList = new HashSet<>();
    this.nodesList = new HashSet<Node>();
    Iterator<Element> elemListIterator = elemList.iterator();
    while (elemListIterator.hasNext()) {
      Element element = (Element) elemListIterator.next();
      IMatrix coord = element.getCartesianNodalCoordsMatrix();
      double area = 0.5 * ((coord.getElement(1, 0) - coord.getElement(0, 0)) * (coord.getElement(2, 1) - coord.getElement(0, 1)) 
                         - (coord.getElement(2, 0) - coord.getElement(0, 0)) * (coord.getElement(1, 1) - coord.getElement(0, 1)));
      double radius = Math.sqrt(area) * this.scale;

      IPoint3d centerPoint = element.getDegenerations().get(0).getRepresentation().getCartesianCoords();
//      List<IPoint3d> region = new ArrayList<IPoint3d>();
//      double angle = 0;
//      for (int i = 0; i < 18; i++) {
//        double x = centerPoint.getX() + radius * Math.cos(angle);
//        double y = centerPoint.getY() + radius * Math.sin(angle);
//        region.add(new IPoint3d(x, y));
//        angle = angle + (20 * Math.PI / 180);
//      }
      
      Iterator<Element> eListIterator = this.getElementsList().iterator();
      while (eListIterator.hasNext()) {
        boolean isInsideRegion = false;
        Element elem = (Element) eListIterator.next();
        IPoint3d ipCoord = elem.getDegenerations().get(0).getRepresentation().getCartesianCoords();
        
//        isInsideRegion = ComputationalGeometry.isPointInOrOnPolygon(ipCoord, region);
        isInsideRegion = centerPoint.distance(ipCoord) <= radius;
        if (isInsideRegion && elem.getShape() instanceof T3) {
          newElementList.add(elem);
          Iterator<ElementNode> insideNodesIterator = elem.getVertices().iterator();
          while (insideNodesIterator.hasNext()) {
            ElementNode elementNode = (ElementNode) insideNodesIterator.next();
            this.nodesList.add(elementNode.getNode());
            this.meshfreeNodesList.add(elementNode.getNode());
            for (Edge e : this.femHeds.getEdges(this.femHeds.getVertex((elementNode.getNode().getLabel())))) {
              this.extrapolateNodesList.add(this.getNode(e.getVStart().getId()));
              this.extrapolateNodesList.add(this.getNode(e.getVEnd().getId()));
            }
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
  private void extrapolateInternalVariablesToNodesByLeastSquares(HashSet<Node> nodesList) {
    // go through the node list
    Iterator<Node> nodesIterator = nodesList.iterator();
    while (nodesIterator.hasNext()) {
      HashSet<Degeneration> degenerationHSList = new HashSet<Degeneration>();
      Node node = nodesIterator.next();

      System.out.println("******************************************************************************************************");
      System.out.println("Nó: " + node.getLabel());
      System.out.println("******************************************************************************************************");
      
      // get the fem vertex
      Vertex femVertex = this.getFemHeds().getVertex(node.getLabel());
      if (femVertex != null) {
        for (String faceId : femVertex.getFacesId()) {
          Element element = this.getElement(faceId);
          if (element != null) {
            degenerationHSList.add(element.getDegenerations().get(0));
          }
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
            updatedMeshfreeHEKeys.add(key);
          }
        }
      }
      
      // add the meshfree's degenerations to the list - at this moment this code works only for cell based
      for (String key : updatedMeshfreeHEKeys) {
        Vertex meshfreeVertex = this.getDomainTopologies().get(key).getVertex(node.getLabel());
        if (meshfreeVertex != null) {
          if (this.getIntegrationDomainStrategy() instanceof CsPimTriangular2dStrategy) {
            for (int i = 0; i < meshfreeVertex.getFacesId().size(); i++) {
              String faceId = meshfreeVertex.getFacesId().get(i);
              IntegrationDomain intDomain = this.getIntegrationDomain("SD-" + faceId);
              degenerationHSList.add(((CellBasedSmoothingDomain) intDomain).getDg());
            }
          } else if (this.getIntegrationDomainStrategy() instanceof EsPim2dStrategy) {
            for (Edge edge : this.getDomainTopologies().get(key).getEdges(meshfreeVertex)) {
              IntegrationDomain intDomain = this.getIntegrationDomain("SD-" + edge.getId());
              degenerationHSList.add(((EdgeBasedSmoothingDomain) intDomain).getDg());
            }
          } else if (this.getIntegrationDomainStrategy() instanceof NsPim2dStrategy) {
            IntegrationDomain intDomain = this.getIntegrationDomain("SD-" + node.getLabel());
            degenerationHSList.add(((NodeBasedSmoothingDomain) intDomain).getDg());
          }
        }
      }
      
      ArrayList<Degeneration> degenerationList = new ArrayList<>(degenerationHSList);
          
      // extrapolate to node
      if (degenerationList.size() > 2) {
        this.leastSquaresInternalVariable(node, degenerationList, Node.PREVIOUS_VARIABLE);
        this.leastSquaresInternalVariable(node, degenerationList, Node.CONSTITUTIVE_VARIABLE);
      } else if (degenerationList.size() == 2) {
        HashMap<Object, Object> meshfreePreviousVariables = new HashMap<>();
        HashMap<Object, Object> meshfreeConstitutiveVariables = new HashMap<>();
        boolean isFirst = true;
        for (Degeneration dg : degenerationList) {
          HashMap<Object, Object> nodePreviousVariables = dg.getRepresentation().getPreviousVariables();
          HashMap<Object, Object> nodeConstitutiveVariables = dg.getRepresentation().getConstitutiveVariables();
          this.averageInternalVariables(meshfreePreviousVariables, nodePreviousVariables, 2, isFirst);
          this.averageInternalVariables(meshfreeConstitutiveVariables, nodeConstitutiveVariables, 2, isFirst);
          isFirst = false;
        }
        node.setNodeValues(Node.PREVIOUS_VARIABLE, meshfreePreviousVariables);
        node.setNodeValues(Node.CONSTITUTIVE_VARIABLE, meshfreeConstitutiveVariables);
      } else {
        System.out.println("Node" + node.getLabel());
        node.setNodeValues(Node.PREVIOUS_VARIABLE, degenerationList.get(0).getRepresentation().getPreviousVariables());
        node.setNodeValues(Node.CONSTITUTIVE_VARIABLE, degenerationList.get(0).getRepresentation().getConstitutiveVariables());
      }
    }
  }

//  private void extrapolateInternalVariablesToNodesByLeastSquares() {
//    // go through the node list
//    Iterator<Node> nodesIterator = this.nodesList.iterator();
//    while (nodesIterator.hasNext()) {
//      ArrayList<Degeneration> degenerationList = new ArrayList<Degeneration>();
//      Node node = nodesIterator.next();
//      // get the fem vertex
//      Vertex vertex = this.getFemHeds().getVertex(node.getLabel());
//      // get the adjacents elements/faces to the vertex
//      double numberOfAdjacentsElements = 0.0;
//      for (String faceId : vertex.getFacesId()) {
//        Element element = this.getElement(faceId);
//        if (element != null) {
//          numberOfAdjacentsElements ++;
//          degenerationList.add(element.getDegenerations().get(0));
//        }
//      }
//      // verify if it exists meshfree domains
//      Set<String> updatedMeshfreeHEKeys = new HashSet<String>();
//      if (this.getIntegrationDomains().size() != 0) {
//        Set<String> meshfreeHEKeys = this.getDomainTopologies().keySet();
//        for (String key : meshfreeHEKeys) {
//          // get the vertex in the meshfree domains (if it exists) 
//          Vertex meshfreeVertex = this.getDomainTopologies().get(key).getVertex(node.getLabel());
//          if (meshfreeVertex.getId() != null) {
//            numberOfAdjacentsElements = numberOfAdjacentsElements + node.getRecurrenceNumber();
//            updatedMeshfreeHEKeys.add(key);
//          }
//        }
//      }
//      
//      // add the meshfree's degenerations to the list - at this moment this code works only for cell based
//      for (String key : updatedMeshfreeHEKeys) {
//        Vertex meshfreeVertex = this.getDomainTopologies().get(key).getVertex(node.getLabel());
//        if (meshfreeVertex != null) {
//          if (this.getIntegrationDomainStrategy() instanceof CsPimTriangular2dStrategy) {
//            for (int i = 0; i < meshfreeVertex.getFacesId().size(); i++) {
//              String faceId = meshfreeVertex.getFacesId().get(i);
//              IntegrationDomain intDomain = this.getIntegrationDomain("SD-" + faceId);
//              degenerationList.add(((CellBasedSmoothingDomain) intDomain).getDg());
//            }
//          } else if (this.getIntegrationDomainStrategy() instanceof EsPim2dStrategy) {
//            for (Edge edge : this.getDomainTopologies().get(key).getEdges(meshfreeVertex)) {
//              IntegrationDomain intDomain = this.getIntegrationDomain("SD-" + edge.getId());
//              degenerationList.add(((EdgeBasedSmoothingDomain) intDomain).getDg());
//            }
//          } else if (this.getIntegrationDomainStrategy() instanceof NsPim2dStrategy) {
//            IntegrationDomain intDomain = this.getIntegrationDomain("SD-" + node.getLabel());
//            degenerationList.add(((NodeBasedSmoothingDomain) intDomain).getDg());
//          }
//        }
//      }
//      
//      if (degenerationList.size() >= 2) {
//        this.leastSquaresInternalVariable(node, degenerationList, Node.PREVIOUS_VARIABLE);
//        this.leastSquaresInternalVariable(node, degenerationList, Node.CONSTITUTIVE_VARIABLE);
//      }
//    }
//  }

  
  /**
   * Perform a average of the internal variables.
   * 
   * @param setInternalVariables a HashMap<Object, Object> that will be set the internal variables
   * @param getInternalVariables a HashMap<Object, Object> that will be get the internal variables
   * @param numberOfTermsToBeAveraged a number of terms to be averaged 
   * @param isFirst inform if the first time that perform this method
   */
  private void averageInternalVariables(HashMap<Object, Object> setInternalVariables, HashMap<Object, Object> getInternalVariables, double numberOfTermsToBeAveraged, boolean isFirst) {
    Set<Object> pvKeyList = getInternalVariables.keySet();
    for (Object pvKey : pvKeyList) {
      Object pv = getInternalVariables.get(pvKey);
      if (pv instanceof Double) {
        Double newValue = (Double) pv / numberOfTermsToBeAveraged;
        if (isFirst) {
          setInternalVariables.put(pvKey, newValue);
        } else {
          Double currentValue = (Double) setInternalVariables.get(pvKey);
          setInternalVariables.put(pvKey, (currentValue + newValue));
        }
      } else if (pv instanceof IVector) {
        IVector newValue = (IVector)((IVector) pv).clone();
        newValue.scale((1.0 / numberOfTermsToBeAveraged));
        if (isFirst) {
          setInternalVariables.put(pvKey, newValue);
        } else {
          IVector currentValue = (IVector) setInternalVariables.get(pvKey);
          newValue.add(currentValue);
          setInternalVariables.put(pvKey, newValue);
        }
      } else if (pv instanceof IMatrix) {
        IMatrix newValue = (IMatrix) ((IMatrix) pv).clone();
        newValue.scale((1.0 / numberOfTermsToBeAveraged));
        if (isFirst) {
          setInternalVariables.put(pvKey, newValue);
        } else {
          IMatrix currentValue = (IMatrix) setInternalVariables.get(pvKey);
          newValue.add(currentValue);
          setInternalVariables.put(pvKey, newValue);
        }
      } else if (pv instanceof Tensor) {
        Tensor newValue = (Tensor) ((Tensor) pv).clone();
        newValue.scale((1.0 / numberOfTermsToBeAveraged));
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
    IVector minMax = this.minimumAndMaximumValuesOfCoordinates(degenerationList);
    
    IMatrix A = new IMatrix(this.numberOfMonomials, this.numberOfMonomials);
    A.setZero();
    for (Degeneration dg : degenerationList) {
      double x = dg.getRepresentation().getCartesianCoords().getX();
      double y = dg.getRepresentation().getCartesianCoords().getY();
//      double x = -1 + 2 * ((xDg - minMax.getElement(0)) / (minMax.getElement(1) - minMax.getElement(0)));
//      double y = -1 + 2 * ((yDg - minMax.getElement(2)) / (minMax.getElement(3) - minMax.getElement(2)));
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
//          double x = -1 + 2 * ((xDg - minMax.getElement(0)) / (minMax.getElement(1) - minMax.getElement(0)));
//          double y = -1 + 2 * ((yDg - minMax.getElement(2)) / (minMax.getElement(3) - minMax.getElement(2)));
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
//          double x = -1 + 2 * ((xDg - minMax.getElement(0)) / (minMax.getElement(1) - minMax.getElement(0)));
//          double y = -1 + 2 * ((yDg - minMax.getElement(2)) / (minMax.getElement(3) - minMax.getElement(2)));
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
//          double x = -1 + 2 * ((xDg - minMax.getElement(0)) / (minMax.getElement(1) - minMax.getElement(0)));
//          double y = -1 + 2 * ((yDg - minMax.getElement(2)) / (minMax.getElement(3) - minMax.getElement(2)));
          IMatrix P = this.getPolynomioP(x, y);
          b.add(P.transpose3().mul2(intVarValue.toVectorByRow().toMatrix().transpose3()));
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
//          double x = -1 + 2 * ((xDg - minMax.getElement(0)) / (minMax.getElement(1) - minMax.getElement(0)));
//          double y = -1 + 2 * ((yDg - minMax.getElement(2)) / (minMax.getElement(3) - minMax.getElement(2)));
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
  private void setStateVariableToNewNodesAndRemoveElementsFromModel(HashSet<Element> elementList, IHashMap<String, Node> newNodesList) {
    ArrayList<Node> newNodesArrayList = new ArrayList<Node>();
    for (Element element : elementList) {
      
      if (convertIntegrationPoint) {
        Node node = newNodesList.get(element.getLabel());
        
        // get natural coordinates
        IPoint3d naturalCoords = element.getNaturalCoords(node.getPoint());
        IVector shapeFunctions = element.getShape().getShapeFunction(naturalCoords.getCoords(), null);
        
        // vectors with the nodal values
        IVector svxVector = new IVector(element.getIncidence().size());
        IVector svyVector = new IVector(element.getIncidence().size());
  
        // fill the vectors with the nodal values
        DoublePointValues doublePointValue = new DoublePointValues();
        int i = 0;
        for (ElementNode elemNode : element.getIncidence()) {
          DoublePointValues dpv = (DoublePointValues) elemNode.getNode().getNodeValues().get(Node.STATE_VARIABLE);
          svxVector.setElement(i, dpv.getDoublePointValue(0));
          svyVector.setElement(i, dpv.getDoublePointValue(1));
          i++;
        }
        
        // interpolate the values to the specified point
        doublePointValue.addDoublePointValue(0, shapeFunctions.dot(svxVector));
        doublePointValue.addDoublePointValue(1, shapeFunctions.dot(svyVector));
        
        // save the state variable on the node
        node.setNodeValues(Node.STATE_VARIABLE, doublePointValue);
        newNodesArrayList.add(node);
      }
      this.getElementsList().remove(element);
    }
    
    if (!newNodesArrayList.isEmpty()) {
      this.setNewNodesList(newNodesArrayList);
    }
  }
  
  /**
   * Set the internal variables to meshfree domains.
   */
  @SuppressWarnings("unchecked")
  private void setInternalVariablesToMeshfreeDomains() {

//    for (String key : this.getDomainTopologies().keySet()) {
//      HalfEdgeDataStructure heds = this.getDomainTopologies().get(key);
      if (this.getIntegrationDomainStrategy() instanceof CsPimTriangular2dStrategy) {
        for (IntegrationDomain intDomain : this.getIntegrationDomains()) {
          Face face = ((CellBasedSmoothingDomain) intDomain).getFace();

          HashMap<Object, Object> meshfreePreviousVariables = new HashMap<Object, Object>();
          HashMap<Object, Object> meshfreeConstitutiveVariables = new HashMap<Object, Object>();
          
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
          
          ((CellBasedSmoothingDomain) intDomain).getDg().getRepresentation().setConstitutiveVariables(meshfreeConstitutiveVariables);
          ((CellBasedSmoothingDomain) intDomain).getDg().getRepresentation().setPreviousVariables(meshfreePreviousVariables);
          
        }          
//        for (Face face : heds.getFacesList()) {
//          double numberOfNodes = face.getVertices().size();
//          boolean isFirst = true;
//          for (Vertex vertex : face.getVertices()) {
//            Node node = this.getNode(vertex.getId());
//            HashMap<Object, Object> nodePreviousVariables = (HashMap<Object, Object>) node.getNodeValues().get(Node.PREVIOUS_VARIABLE);
//            HashMap<Object, Object> nodeConstitutiveVariables = (HashMap<Object, Object>) node.getNodeValues().get(Node.CONSTITUTIVE_VARIABLE);
//            this.averageInternalVariables(meshfreePreviousVariables, nodePreviousVariables, numberOfNodes, isFirst);
//            this.averageInternalVariables(meshfreeConstitutiveVariables, nodeConstitutiveVariables, numberOfNodes, isFirst);
//            isFirst = false;
//          }
//          
//          for (IntegrationCell cell : this.getIntegrationDomain("SD-" + face.getId()).getIntegrationCells()) {
//            cell.getDegenerations().get(0).getRepresentation().setConstitutiveVariables(meshfreeConstitutiveVariables);
//            cell.getDegenerations().get(0).getRepresentation().setPreviousVariables(meshfreePreviousVariables);
//          }
//          
//          ((CellBasedSmoothingDomain) this.getIntegrationDomain("SD-" + face.getId())).getDg().getRepresentation().setConstitutiveVariables(meshfreeConstitutiveVariables);
//          ((CellBasedSmoothingDomain) this.getIntegrationDomain("SD-" + face.getId())).getDg().getRepresentation().setPreviousVariables(meshfreePreviousVariables);
//        }          
      } else if (this.getIntegrationDomainStrategy() instanceof EsPim2dStrategy) {
        for (IntegrationDomain intDomain : this.getIntegrationDomains()) {
          Edge edge = ((EdgeBasedSmoothingDomain) intDomain).getEdge();

          HashMap<Object, Object> meshfreePreviousVariables = new HashMap<Object, Object>();
          HashMap<Object, Object> meshfreeConstitutiveVariables = new HashMap<Object, Object>();
          
          Node nodeStart = this.getNode(edge.getVStart().getId());
          HashMap<Object, Object> nodePreviousVariablesStart = (HashMap<Object, Object>) nodeStart.getNodeValues().get(Node.PREVIOUS_VARIABLE);
          HashMap<Object, Object> nodeConstitutiveVariablesStart = (HashMap<Object, Object>) nodeStart.getNodeValues().get(Node.CONSTITUTIVE_VARIABLE);
          this.averageInternalVariables(meshfreePreviousVariables, nodePreviousVariablesStart, 2, true);
          this.averageInternalVariables(meshfreeConstitutiveVariables, nodeConstitutiveVariablesStart, 2, true);
          
          Node nodeEnd = this.getNode(edge.getVEnd().getId());
          HashMap<Object, Object> nodePreviousVariablesEnd = (HashMap<Object, Object>) nodeEnd.getNodeValues().get(Node.PREVIOUS_VARIABLE);
          HashMap<Object, Object> nodeConstitutiveVariablesEnd = (HashMap<Object, Object>) nodeEnd.getNodeValues().get(Node.CONSTITUTIVE_VARIABLE);
          this.averageInternalVariables(meshfreePreviousVariables, nodePreviousVariablesEnd, 2, false);
          this.averageInternalVariables(meshfreeConstitutiveVariables, nodeConstitutiveVariablesEnd, 2, false);
          
          ((EdgeBasedSmoothingDomain) intDomain).getDg().getRepresentation().setConstitutiveVariables(meshfreeConstitutiveVariables);
          ((EdgeBasedSmoothingDomain) intDomain).getDg().getRepresentation().setPreviousVariables(meshfreePreviousVariables);
          
        }
      } else if (this.getIntegrationDomainStrategy() instanceof NsPim2dStrategy) {
        for (IntegrationDomain intDomain : this.getIntegrationDomains()) {
          MeshfreeNode node = ((NodeBasedSmoothingDomain) intDomain).getNode();
          ((NodeBasedSmoothingDomain) intDomain).getDg().getRepresentation().setPreviousVariables((HashMap<Object, Object>) node.getNodeValues().get(Node.PREVIOUS_VARIABLE));
          ((NodeBasedSmoothingDomain) intDomain).getDg().getRepresentation().setConstitutiveVariables((HashMap<Object, Object>) node.getNodeValues().get(Node.CONSTITUTIVE_VARIABLE));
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
    if (this.newNodesList != null) {
      for (Node node : this.newNodesList) {
        this.meshfreeNodesList.add(node);
      }
    }
  }
  
  
  private void updateMeshfreeBoundaryRegions(IHashMap<String, LinkedList<Edge>> edgeBoundaryListMap) {
    // list of the keys
    Set<String> keyList = edgeBoundaryListMap.keySet();
    Iterator<String> keyListIterator = keyList.iterator();
    while (keyListIterator.hasNext()) {
      String key = (String) keyListIterator.next();
      List<Edge> updatedEdgeBoundaryList = new LinkedList<>();
      // current edge boundary list
      LinkedList<Edge> edgeBoundaryList = edgeBoundaryListMap.get(key);
      Iterator<Edge> edgeBoundaryListIterator = edgeBoundaryList.iterator();
      while (edgeBoundaryListIterator.hasNext()) {
        // edge of current list        
        Edge edge = (Edge) edgeBoundaryListIterator.next();
        ArrayList<Face> faceList = new ArrayList<>();
        boolean aux = false;
        Edge femEdge = null;
        LinkedList<Edge> femEdgeList = this.getFemHeds().getEdgesList();
        Iterator<Edge> femEdgeListIterator = femEdgeList.iterator();
        while (femEdgeListIterator.hasNext() && !aux) {
          Edge fEdge = (Edge) femEdgeListIterator.next();
          if (fEdge.isSimilarTo(edge)) {
            femEdge = fEdge;
            aux = true;
          }
        }
        
        // verify if there are faces attached to the edge
        if (femEdge != null) {
          faceList = this.femHeds.getFaces(femEdge);
        }
        
        // update the edge 
        aux = false;
        LinkedList<Edge> edgeList = this.getDomainTopologies().get(key).getEdgesList();
        Iterator<Edge> edgeListIterator = edgeList.iterator();
        while (edgeListIterator.hasNext() && !aux) {
          Edge updatedEdge = (Edge) edgeListIterator.next();
          if (updatedEdge.isSimilarTo(edge)) {
            updatedEdgeBoundaryList.add(updatedEdge);
            aux = true;
            edge = updatedEdge;
          }
        }
        edge.setOuterEdge(false);
        edge.setTransitionEdge(false);
        
        // if face list is empty the edge is outer if not the edge is transition
        if (faceList.isEmpty()) {
          edge.setOuterEdge(true);
          this.outerDomainEdgeBoundaryList.add(edge);
        } else {
          edge.setTransitionEdge(true);
        }
      }
      edgeBoundaryList.clear();
      edgeBoundaryList.addAll(updatedEdgeBoundaryList);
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
    minMaxCoords.addElement(1, xmax);
    minMaxCoords.addElement(2, ymin);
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
          for (Edge e : this.femHeds.getEdges(this.femHeds.getVertex((elementNode.getNode().getLabel())))) {
            this.extrapolateNodesList.add(this.getNode(e.getVStart().getId()));
            this.extrapolateNodesList.add(this.getNode(e.getVEnd().getId()));
          }
        }
      }
    }
//    this.extrapolateInternalVariablesToNodes();
//    this.extrapolateInternalVariablesToNodesByLeastSquares();
  }
  
  
  private HashSet<Element> equivalentStrainCriteria(){
    HashSet<Element> elemList = new HashSet<Element>();
    for (Element element : this.getElementsList()) {
      for (Degeneration dg : element.getDegenerations()) {
        double eq = (Double) dg.getRepresentation().getConstitutiveVariables("EQUIVALENT_STRAIN");
        double k = (Double) dg.getRepresentation().getConstitutiveVariables("KAPPA");
        
        if (eq >= (this.factorCriteria * k)) {
          elemList.add(element);
        }
      }
    }
    
    return elemList;
  }
  
  private HashSet<Element> averageStrainEnergyCriteria(){
    HashSet<Element> elemList = new HashSet<Element>();
    IHashMap<Element, Double> strainEnergyMap = new IHashMap<>(); 
    double totalArea = 0.0;
    double strainEnergyArea = 0.0;
    
    for (Element element : this.getElementsList()) {
      double strainEnergy = 0.0;
      double area = 0.0;
      
      for (Degeneration dg : element.getDegenerations()) {
        IVector stress = (IVector) dg.getRepresentation().getConstitutiveVariables("DIVAR");
        IVector strain = (IVector) dg.getRepresentation().getConstitutiveVariables("IVAR");
        area = this.femHeds.getFace(element.getLabel()).faceToPolygon().getArea();
        strainEnergy = 0.5 * stress.dot(strain);
      }
      
      totalArea = totalArea + area;
      strainEnergyArea = strainEnergyArea + (strainEnergy * area);
      strainEnergyMap.put(element, strainEnergy);
    }

    if (!this.getIntegrationDomains().isEmpty()) {
      for (IntegrationDomain intDom : this.getIntegrationDomains()) {
        double strainEnergy = 0.0;
        double area = 0.0;
        IVector stress = (IVector)((SmoothingDomain) intDom).getDg().getRepresentation().getConstitutiveVariables("DIVAR");
        IVector strain = (IVector)((SmoothingDomain) intDom).getDg().getRepresentation().getConstitutiveVariables("IVAR");
        area = (Double)((SmoothingDomain) intDom).getValues().get(SmoothingDomain.SMOOTHING_AREA);
        strainEnergy = 0.5 * stress.dot(strain);
        
        totalArea = totalArea + area;
        strainEnergyArea = strainEnergyArea + (strainEnergy * area);
      }
    }
    
    double averageStrainEnergy = strainEnergyArea / totalArea;
    
    if (averageStrainEnergy != 0.0) {
      Set<Element> strainEnergyMapKey = strainEnergyMap.keySet();
      if (strainEnergyMapKey != null) {
        if (strainEnergyMapKey.size() > 0) {
          Iterator<Element> keyIterator = strainEnergyMapKey.iterator();
          while (keyIterator.hasNext()) {
            Element element = (Element) keyIterator.next();
            if (strainEnergyMap.get(element) >= this.factorCriteria * averageStrainEnergy) {
              elemList.add(element);
            }
          }
        }
      }
    }
    
    return elemList;
  }
  
  
  
  private double cellErrorIndicator(List<Node> nodeList) {
    double e1 = (Double) ((HashMap) nodeList.get(0).getNodeValues().get(Node.CONSTITUTIVE_VARIABLE)).get("EQUIVALENT_STRAIN");
    double e2 = (Double) ((HashMap) nodeList.get(1).getNodeValues().get(Node.CONSTITUTIVE_VARIABLE)).get("EQUIVALENT_STRAIN");
    double e3 = (Double) ((HashMap) nodeList.get(2).getNodeValues().get(Node.CONSTITUTIVE_VARIABLE)).get("EQUIVALENT_STRAIN");
    
    double e12 = Math.abs(e1 - e2);
    double e23 = Math.abs(e2 - e3);
    double e13 = Math.abs(e1 - e3);
    
    return Math.max(e13, Math.max(e12, e23));
  }
  

  private List<Face> findCriticalFaces(List<Face> faceList) {
    IHashMap<Face, Double> cellsErrorIndicator = new IHashMap<>();
    List<Face> criticalFacesList = new ArrayList<>();
    List<Node> nodeList;
    double localCriticalValue = 0.0;
    double totalArea = 0.0;
    
    for (Face face : faceList) {
      double area = face.faceToPolygon().getArea();
      totalArea = totalArea + area;
      nodeList = new ArrayList<>();
      for (Vertex vertex : face.getVertices()) {
        nodeList.add(this.getNode(vertex.getId()));
      }
      double cellErrorIndicator = this.cellErrorIndicator(nodeList);
      cellsErrorIndicator.put(face, cellErrorIndicator);
      localCriticalValue = localCriticalValue + cellErrorIndicator * area;
    }
    
    localCriticalValue = localCriticalValue / totalArea;
    
    Set<Face> keyList = cellsErrorIndicator.keySet();
    Iterator<Face> keyListIterator = keyList.iterator();
    while (keyListIterator.hasNext()) {
      Face face = (Face) keyListIterator.next();
      if (cellsErrorIndicator.get(face) >= localCriticalValue * this.factorCriticalValue) {
        criticalFacesList.add(face);
      }
    }
    
    return criticalFacesList;
  }
  
  private void updateFaceList(List<Face> faceList) {
    List<Face> aux = new ArrayList<>();
    
    for (Face face : faceList) {
      boolean refine = false;
      
      Iterator<Vertex> vertexListIterator = face.getVertices().iterator();
      while (vertexListIterator.hasNext() && !refine) {
        Vertex vertex = (Vertex) vertexListIterator.next();
        if (vertex.getValue(CoupledMeshfreeFemDataManager.VERTEX_REFINED) == null) {
          refine = true;
        }
      }
      
//      for (Vertex v : face.getVertices()) {
//        if (v.getValue("VERTEX_REFINED") == null) {
//          refine = true;
//        }
//      }
      
      if (refine) {
        boolean isTransition = false;
        Iterator<Loop> loopListIterator = face.getLoopList().iterator();
        while (loopListIterator.hasNext() && !isTransition) {
          Loop loop = (Loop) loopListIterator.next();
          Iterator<HalfEdge> halfEdgeIterator = loop.getHalfEdgeList().iterator();
          while (halfEdgeIterator.hasNext() && !isTransition) {
            HalfEdge halfEdge = (HalfEdge) halfEdgeIterator.next();
            Edge edge = halfEdge.getEdge();
            if (edge.isTransitionEdge()) {
              isTransition = true;
            }
          }
        }
        
        if (!isTransition) {
          aux.add(face);
        }
      }
    }
    
    faceList.clear();
    faceList.addAll(aux);
  }
  
  @SuppressWarnings("unchecked")
  private void setStateAndInternalVariableToNewNodes(List<Face> facesList) {
    ArrayList<Node> newNodesList = new ArrayList<>();
    for (Face face : facesList) {
      String id = "";
      Vertex vertex;
      boolean isMid = false;
      if (face.getIValue(CoupledMeshfreeFemDataManager.VERTEX_CENTROID) != null) {
        vertex = (Vertex) face.getIValue(CoupledMeshfreeFemDataManager.VERTEX_CENTROID);
        id = vertex.getId();
      } else if (face.getIValue(CoupledMeshfreeFemDataManager.VERTEX_MID_POINT) != null) {
        vertex = (Vertex) face.getIValue(CoupledMeshfreeFemDataManager.VERTEX_MID_POINT);
        id = vertex.getId();
        isMid = true;
      }
      
      if (id != "") {
        // new node
        Node node = this.getNode(id);

        // create auxiliary element to interpolate value
        Element element = new Triangular();
        for (Vertex v : face.getVertices()) {
          Node n = this.getNode(v.getId());
          element.addNode(n);
        }
        element.setAnalysisModel((AnalysisModel) face.getValue("AnalysisModel"));
        element.setShape(new T3());
        
        // get natural coordinates
        IPoint3d naturalCoords = element.getNaturalCoords(node.getPoint());
        IVector shapeFunctions = element.getShape().getShapeFunction(naturalCoords.getCoords(), null);
        
        // vectors with the nodal values
        IVector svxVector = new IVector(element.getIncidence().size());
        IVector svyVector = new IVector(element.getIncidence().size());
        
        DoublePointValues doublePointValue = new DoublePointValues();
        HashMap<Object, Object> setPreviousVariables = new HashMap<>();
        HashMap<Object, Object> setConstitutiveVariables = new HashMap<>();
        boolean isFirst = true;
        int numVertex = face.getVertices().size();
        int i = 0;
        for (Vertex v : face.getVertices()) {
          Node n = this.getNode(v.getId());
          
          // state variable
          DoublePointValues dpv = (DoublePointValues) n.getNodeValues().get(Node.STATE_VARIABLE);
          svxVector.setElement(i, dpv.getDoublePointValue(0));
          svyVector.setElement(i, dpv.getDoublePointValue(1));
          i++;
          
          // internal variable
          if (isMid) {
            if (((List<Vertex>) face.getIValue("VERTEX_END_POINTS")).contains(v)) {
              HashMap<Object, Object> getPreviousVariables = (HashMap<Object, Object>) n.getNodeValues().get(Node.PREVIOUS_VARIABLE);
              HashMap<Object, Object> getConstitutiveVariables = (HashMap<Object, Object>) n.getNodeValues().get(Node.CONSTITUTIVE_VARIABLE);
              this.averageInternalVariables(setPreviousVariables, getPreviousVariables, numVertex, isFirst);
              this.averageInternalVariables(setConstitutiveVariables, getConstitutiveVariables, numVertex, isFirst);
              isFirst = false;
            }
          } else {
            HashMap<Object, Object> getPreviousVariables = (HashMap<Object, Object>) n.getNodeValues().get(Node.PREVIOUS_VARIABLE);
            HashMap<Object, Object> getConstitutiveVariables = (HashMap<Object, Object>) n.getNodeValues().get(Node.CONSTITUTIVE_VARIABLE);
            this.averageInternalVariables(setPreviousVariables, getPreviousVariables, numVertex, isFirst);
            this.averageInternalVariables(setConstitutiveVariables, getConstitutiveVariables, numVertex, isFirst);
            isFirst = false;
          }
        }
        
        doublePointValue.addDoublePointValue(0, shapeFunctions.dot(svxVector));
        doublePointValue.addDoublePointValue(1, shapeFunctions.dot(svyVector));
        
        node.setNodeValues(Node.STATE_VARIABLE, doublePointValue);
        node.setNodeValues(Node.PREVIOUS_VARIABLE, setPreviousVariables);
        node.setNodeValues(Node.CONSTITUTIVE_VARIABLE, setConstitutiveVariables);
        newNodesList.add(node);
      }
    }
    this.setNewNodesList(newNodesList);
  }
  
  
  
  private double elementStrainEnergy(Element e) {
    double strainEnergy = 0.0;
    
    for (Degeneration dg : e.getDegenerations()) {
      strainEnergy = strainEnergy + 0.5 * ((IVector) dg.getRepresentation().getConstitutiveVariables().get("DIVAR")).dot((IVector) dg.getRepresentation().getConstitutiveVariables().get("IVAR"));
    }
        
    return strainEnergy/e.getDegenerations().size();
  }
  
  private double localCriticalValue(ArrayList<Element> elementList) {
    double eAreaNumerator = 0.0;
    double eAreaDenominator = 0.0;
    
    for (Element e : elementList) {
      double area = this.getFemHeds().getFace(e.getLabel()).faceToPolygon().getArea();
      System.out.println(e.getLabel());
      double strainEnergy = this.elementStrainEnergy(e);
      this.strainEnergyList.add(strainEnergy);
      eAreaDenominator = eAreaDenominator + area;
      eAreaNumerator = eAreaNumerator + (strainEnergy * area);
    }
    
    return (eAreaNumerator / eAreaDenominator);
  }

  private double nodalElementStrainEnergy(Element e) {
    IVector dS1 = ((HashMap<String, IVector>) e.getNode(0).getNode().getNodeValues().get("CONSTITUTIVE_VARIABLE")).get("DIVAR");
    IVector dS2 = ((HashMap<String, IVector>) e.getNode(1).getNode().getNodeValues().get("CONSTITUTIVE_VARIABLE")).get("DIVAR");
    IVector dS3 = ((HashMap<String, IVector>) e.getNode(2).getNode().getNodeValues().get("CONSTITUTIVE_VARIABLE")).get("DIVAR");
    
    IVector dE1 = ((HashMap<String, IVector>) e.getNode(0).getNode().getNodeValues().get("CONSTITUTIVE_VARIABLE")).get("IVAR");
    IVector dE2 = ((HashMap<String, IVector>) e.getNode(1).getNode().getNodeValues().get("CONSTITUTIVE_VARIABLE")).get("IVAR");
    IVector dE3 = ((HashMap<String, IVector>) e.getNode(2).getNode().getNodeValues().get("CONSTITUTIVE_VARIABLE")).get("IVAR");
    
    IVector dS12 = dS1.sub2(dS2);
    IVector dS23 = dS2.sub2(dS3);
    IVector dS31 = dS3.sub2(dS1);
    
    IVector dE12 = dE1.sub2(dE2);
    IVector dE23 = dE2.sub2(dE3);
    IVector dE31 = dE3.sub2(dE1);
    
    double E12 = 0.5 * dS12.dot(dE12);
    double E23 = 0.5 * dS23.dot(dE23);
    double E31 = 0.5 * dS31.dot(dE31);
    
    double Ei = E12 > E23 && E12 > E31 ? E12 : E23 > E12 && E23 > E31 ? E23 : E31;

    return Ei;
  }
  
  private double nodalLocalCriticalValue(ArrayList<Element> elementList) {
    double eAreaNumerator = 0.0;
    double eAreaDenominator = 0.0;
    
    for (Element e : elementList) {
      double area = this.getFemHeds().getFace(e.getLabel()).faceToPolygon().getArea();
      System.out.println(e.getLabel());
      double strainEnergy = this.nodalElementStrainEnergy(e);
      this.nodalStrainEnergyList.add(strainEnergy);
      eAreaDenominator = eAreaDenominator + area;
      eAreaNumerator = eAreaNumerator + (strainEnergy * area);
    }
    
    return (eAreaNumerator / eAreaDenominator);
  }
  
  
  private double nodalElementStrain(Element e) {
    IVector dE1 = ((HashMap<String, IVector>) e.getNode(0).getNode().getNodeValues().get("CONSTITUTIVE_VARIABLE")).get("IVAR");
    IVector dE2 = ((HashMap<String, IVector>) e.getNode(1).getNode().getNodeValues().get("CONSTITUTIVE_VARIABLE")).get("IVAR");
    IVector dE3 = ((HashMap<String, IVector>) e.getNode(2).getNode().getNodeValues().get("CONSTITUTIVE_VARIABLE")).get("IVAR");

    IVector dE = (IVector) e.getDegenerations().get(0).getRepresentation().getConstitutiveVariables().get("IVAR");
    
    IVector dE12 = dE1.sub2(dE);
    IVector dE23 = dE2.sub2(dE);
    IVector dE31 = dE3.sub2(dE);
    
    double E12 = Math.sqrt(dE12.dot(dE12));
    double E23 = Math.sqrt(dE23.dot(dE23));
    double E31 = Math.sqrt(dE31.dot(dE31));
    
    double Ei = E12 > E23 && E12 > E31 ? E12 : E23 > E12 && E23 > E31 ? E23 : E31;

    return Ei;
  }
  
  private double nodalLocalCriticalValueStrain(ArrayList<Element> elementList) {
    double eAreaNumerator = 0.0;
    double eAreaDenominator = 0.0;
    
    for (Element e : elementList) {
      double area = this.getFemHeds().getFace(e.getLabel()).faceToPolygon().getArea();
      System.out.println(e.getLabel());
      double strainEnergy = this.nodalElementStrain(e);
      this.nodalStrainList.add(strainEnergy);
      eAreaDenominator = eAreaDenominator + area;
      eAreaNumerator = eAreaNumerator + (strainEnergy * area);
    }
    
    return (eAreaNumerator / eAreaDenominator);
  }

  public HashSet<Node> getExtrapolateNodesList() {
    return extrapolateNodesList;
  }

  public void setExtrapolateNodesList(HashSet<Node> extrapolateNodesList) {
    this.extrapolateNodesList = extrapolateNodesList;
  }
  
  public void addExtrapolateNodesList(Node node) {
    this.extrapolateNodesList.add(node);
  }
  
  private void updateExtrapolateNodesList(HashSet<Node> nodesList) {
    for (Node node : nodesList) {
      this.addExtrapolateNodesList(node);
    }
  }

  public LinkedList<Edge> getOuterDomainEdgeBoundaryList() {
    return outerDomainEdgeBoundaryList;
  }

  public boolean isConvertIntegrationPoint() {
    return convertIntegrationPoint;
  }

  public String getSubstitutionMethod() {
    return substitutionMethod;
  }

  public void setSubstitutionMethod(String substitutionMethod) {
    this.substitutionMethod = substitutionMethod;
  }

  public double getFactorCriteria() {
    return factorCriteria;
  }

  public void setFactorCriteria(double factorCriteria) {
    this.factorCriteria = factorCriteria;
  }

  public boolean isRefineMeshfreeArea() {
    return refineMeshfreeArea;
  }

  public void setRefineMeshfreeArea(boolean refine) {
    this.refineMeshfreeArea = refine;
  }

  public int getNumberOfRefinements() {
    return numberOfRefinements;
  }

  public void setNumberOfRefinements(int numberOfRefinements) {
    this.numberOfRefinements = numberOfRefinements;
  }

  public int getMaxNumberOfRefinements() {
    return maxNumberOfRefinements;
  }

  public void setMaxNumberOfRefinements(int maxNumberOfRefinements) {
    this.maxNumberOfRefinements = maxNumberOfRefinements;
  }

  public double getScale() {
    return scale;
  }

  public void setScale(double scale) {
    this.scale = scale;
  }

  public double getFactorCriticalValue() {
    return factorCriticalValue;
  }

  public void setFactorCriticalValue(double factorCriticalValue) {
    this.factorCriticalValue = factorCriticalValue;
  }

  public int getNumberOfMonomials() {
    return numberOfMonomials;
  }

  public void setNumberOfMonomials(int numberOfMonomials) {
    this.numberOfMonomials = numberOfMonomials;
  }

  public void setConvertIntegrationPoint(boolean convertIntegrationPoint) {
    this.convertIntegrationPoint = convertIntegrationPoint;
  }

  public String getShapeOfSubstitutionArea() {
    return shapeOfSubstitutionArea;
  }

  public void setShapeOfSubstitutionArea(String shapeOfSubstitutionArea) {
    this.shapeOfSubstitutionArea = shapeOfSubstitutionArea;
  }
  
}
