package br.ufmg.dees.insane.model.coupledmodel;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.PhaseFieldStaggeredAnalysisModel;
import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Loop;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldStaggeredConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmSiDamageMazars;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldGeneralMaterial;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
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
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;
import br.ufmg.dees.insane.util.map.IHashMap;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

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
  private boolean substitutionRealized = false;
  private boolean refined = false; // StandardNewtonRapshon solution use this attribute to update the matrix and vector
//  private int numberOfElementsChanged = 0;
  private IHashMap<String, Object> values;
  private ArrayList<Node> newNodesList;
  private HashSet<Node> nodesList;
  private HashSet<Node> extrapolateNodesList;
  private HashSet<Node> meshfreeNodesList;
  
  private ArrayList<Node> newNodesListPartial;

  private LinkedList<Edge> outerDomainEdgeBoundaryList; // list of outer domain edges
  private HashSet<Element> elementList;

//  public static final String EDGE_BOUNDARY = "EDGE_BOUNDARY";

  private int numberOfRefinements = 0; // the number of successive refinements
  
  // This parameters are setting by the user when employ adaptive analysis
  private boolean isAdaptive = false;
  private String substitutionMethod = ""; // substitution method that will be employed
  private String type = "Mazars"; // define the equivalent strain to be used
  private double factorCriteria = 1.0; // factor to scale the substitution criterion
  private double thresholdValue = 1.0; // threshold value used as substitution criterion
  private boolean refineMeshfreeArea = false; // use refinements
  private boolean convertIntegrationPoint = false; // convert the integration point to a new node
  private int maxNumberOfRefinements = 100; // define the maximum number of successive refinements
  private String shapeOfSubstitutionArea = "Circle"; // shape of area used to replace the elements for meshfree region
  private double scale = 2.0; // increase the area used to replace the elements for meshfree region
  private double factorCriticalValue = 0.0; // factor to scale the critical value
  private String variableTransferStrategy = "";
  private int numberOfMonomials = 3; // number of monomials used to extrapolate the values using the least square method
  private int levelOfRefinement = 2; // define the maximum number of refinements by vertex
  private String refinementMethod = "";
  private double factorDecayRate = 0.0; // factor to scale the decay rate
  private int ratiol0h = 0; // ratio l0/h
    
  private List<Degeneration> dgList = new ArrayList<>(); // store the degeneration list to use after change the model
//  private ArrayList<Double> strainEnergyList;
//  private ArrayList<Double> nodalStrainEnergyList;
//  private ArrayList<Double> nodalStrainList;

  /**
   * Constructor of this class.
   */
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
   * Set the initial heds of the FEM domain.
   * @param FEM half-edge data structure
   */
  public void setInitialFemHeds(HalfEdgeDataStructure femHeds) {
    this.initialFemHeds = femHeds.clone();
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
  
  @SuppressWarnings("deprecation")
  @Override
  public void update() throws Exception {
  //public void updateAntigo() throws Exception {
    this.setChanged();
    this.hasChanged();
    this.notifyObservers(this);
    this.updateElements();
    this.updateIntegrationDomains();            
    this.substitutionRealized = false;
    this.refined = false;
  }
  
  public void updateElements() {

    ListIterator<Element> elements = this.getElementsList().listIterator();
    while (elements.hasNext()) {
      Element elm = elements.next();
      elm.update();
    }
  }
  
  public void updateIntegrationDomains() {
    ListIterator<IntegrationDomain> intDomains = this.getIntegrationDomains().listIterator();
    while (intDomains.hasNext()) {
      IntegrationDomain intDomain = intDomains.next();
      ((SmoothingDomain) intDomain).update();
    }
  }
  
  /*
  * This method is responsible for verifying the need to convert or refine the model, 
  * if so, it will perform all the necessary operations to perform this procedure.   
  * @throws Exception
  */
  public void updateCoupledSmoothedModel() throws Exception {
    this.substitutionRealized = false;
    this.refined = false;
    
     if (this.isAdaptive) {
      
      HashSet<Element> sLElementList = new HashSet<>();
      
      if (this.substitutionMethod.equals("AcousticTensor")) {
        this.getLocalizationDataManager().strainLocalizationHappens();
        sLElementList = this.getLocalizationDataManager().getElementList();
      } else if (this.substitutionMethod.equals("StrainEnergy")) {
        sLElementList = this.averageStrainEnergyCriteria(true); 
      } else if (this.substitutionMethod.equals("EquivalentStrain")) {
        sLElementList = this.equivalentStrainCriteria(true);
      } else if (this.substitutionMethod.equals("PhaseFieldCritical")) {
        sLElementList = this.criticalPhaseFieldCriteria(true);
      } else if (this.substitutionMethod.equals("ShaoCriteria")) {
        sLElementList = this.shaoCriteria(true);
      }
      
      if (!sLElementList.isEmpty()) {

        System.out.println("#####################################################################################");
        System.out.println("Substituição FEM -> MESHFREE");
        System.out.println("#####################################################################################");
        sLElementList.clear();
        
        //Update elements and integration domains
        this.updateElements();
        this.updateIntegrationDomains();
        
        this.fillCurrentDegenerationList();
        
        if (this.substitutionMethod.equals("AcousticTensor")) {
          this.getLocalizationDataManager().getElementList().clear();
          this.getLocalizationDataManager().compute();
          sLElementList = this.getLocalizationDataManager().getElementList();
        } else if (this.substitutionMethod.equals("StrainEnergy")) {
          sLElementList = this.averageStrainEnergyCriteria(false); 
        } else if (this.substitutionMethod.equals("EquivalentStrain")) {
          sLElementList = this.equivalentStrainCriteria(false);
        } else if (this.substitutionMethod.equals("PhaseFieldCritical")) {
          sLElementList = this.criticalPhaseFieldCriteria(false);
        } else if (this.substitutionMethod.equals("ShaoCriteria")) {
          sLElementList = this.shaoCriteria(false);
        }
        
        this.substitutionRealized = true;
        
        this.numberOfRefinements = 0;

        if (this.shapeOfSubstitutionArea.equals("Square")) {
          this.elementList = this.getElementListBySquare(sLElementList);
        } else if (this.shapeOfSubstitutionArea.equals("Circle")) {
          this.elementList = this.getElementListByCircle(sLElementList);
        }

        // extrapolate the internal variables to nodes of the element list.
        this.extrapolateInternalVariablesToNodes(this.extrapolateNodesList);   
        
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
        if (this.substitutionMethod.equals("AcousticTensor")) {
          this.getLocalizationDataManager().getElementList().clear();
        }
      } 
      
      // this code is responsible to perform the refinement process.
      else if (!this.getDomainTopologies().isEmpty() && this.numberOfRefinements < maxNumberOfRefinements && this.refineMeshfreeArea) {
       
        // extrapolate the internal variables to nodes
        this.extrapolateInternalVariablesToNodes(this.extrapolateNodesList);

        // scrolls through the list of topological domains.
        IHashMap<String, List<Face>> faceMap = new IHashMap<String, List<Face>>();
        Set<String> keyList = this.getDomainTopologies().keySet();
        Iterator<String> keyListIterator = keyList.iterator();

        while (keyListIterator.hasNext()) {
          String key = (String) keyListIterator.next();
      
          // find the faces (background cells) that meet the requirements for refinement
                                                       
          List<Face> faceList = new ArrayList<>();
          if (this.getGlobalAnalysisModel() instanceof PhaseFieldStaggeredAnalysisModel) {
            //faceList = this.phaseFieldCriteria(this.getDomainTopologies().get(key).getFacesList());
            faceList = this.averageParameterCriteria(this.getDomainTopologies().get(key).getFacesList());
          } else {
            faceList = this.equivalentStrainCriteria(this.getDomainTopologies().get(key).getFacesList(),false);
          }
          
          // remove from the list the faces that was refined
          this.updateFaceList(faceList);
          
          // add the face list to the map
          if (!faceList.isEmpty()) {
            faceMap.put(key, faceList);
          }       
        }
        
        if (!faceMap.isEmpty()) {
          
          //Update elements and integration domains
          this.updateElements();
          this.updateIntegrationDomains();
          
          this.fillCurrentDegenerationList();

          // update extrapolate nodes list
          this.updateExtrapolateNodesList(this.meshfreeNodesList);        
          
          // extrapolate the internal variables to nodes
          this.extrapolateInternalVariablesToNodes(this.extrapolateNodesList);
          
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
          ArrayList<Node> newNodesListComplet = new ArrayList<Node>();
          while (keyFaceMapIterator.hasNext()) {
            String key = (String) keyFaceMapIterator.next();
            List<Face> faceList = faceMap.get(key);
            if (!faceList.isEmpty()) {
              // auxiliary to perform the refinement
              this.refined = true;
  
              // number of refinements realized
              this.numberOfRefinements++;
        
              // refine the faces (background cells) of the model
              this.coupledMeshfreeFemRefinement.refineModelByListOfFaces(faceList, key);

              System.out.println("%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%");
              System.out.println("Refinamento n.o: " + (this.numberOfRefinements));
              System.out.println("%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%");
              
              // set the state and internal variables to new nodes
              this.setStateAndInternalVariableToNewNodes(faceList);
              
              Iterator<Node> nodeIterator = this.getNewNodesListPartial().iterator();
              while (nodeIterator.hasNext()) {
                Node node = (Node) nodeIterator.next();
                newNodesListComplet.add(node);
              }
            }
          }
          
          this.setNewNodesList(newNodesListComplet);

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
  
  private void fillCurrentDegenerationList( ) {
    this.dgList.clear();
    for (IntegrationDomain intDomain : this.getIntegrationDomains()) {
      this.dgList.add(((SmoothingDomain) intDomain).getDg());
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
  
  /**
   * List partial with new nodes of the model.
   * @return the list partial with new nodes
   */
  public ArrayList<Node> getNewNodesListPartial() {
    return newNodesListPartial;
  }

  /**
   * Set a new list partial with new nodes of the model.
   * @param newNodesList list with new nodes
   */
  public void setNewNodesListPartial(ArrayList<Node> newNodesListPartial) {
    this.newNodesListPartial = new ArrayList<Node>();
    this.newNodesListPartial = newNodesListPartial;
  }

  /**
   * Returns the values contained in the map.
   * @return a map with values
   */
  public IHashMap<String, Object> getValues() {
    return values;
  }
  
  /**
   * Set a complete map inside the map values.
   * @param values a map
   */
  public void setValues(IHashMap<String, Object> values) {
    this.values = values;
  }

  /**
   * Set a specific value based on key. 
   * @param key key used in the map
   * @param object new object to be insert in the map
   */
  public void setValues(String key, Object object) {
    this.values.put(key, object);
  }

  /**
   * Returns status regarding substitution between methods.
   * @return a boolean
   */
  public boolean isSubstitutionRealized() {
    return substitutionRealized;
  }
  
  /**
   * Set status regarding substitution between methods.
   * @param substitutionRealized boolean informing the status
   */
  public void setSubstitutionRealized(boolean substitutionRealized) {
    this.substitutionRealized = substitutionRealized;
  }

  /**
   * Returns if the model was refined.
   * @return a boolean
   */
  public boolean isRefined() {
    return refined;
  }

  /**
   * Set the refined status.
   * @param refined boolean informing the status
   */
  public void setRefined(boolean refined) {
    this.refined = refined;
  }
  
  /**
// * Updates meshfree nodes' internal variables using an average of neighboring values.
// */
             
//private void updateInternalVariablesInMeshfreeNodes() {
//  HashSet<Node> meshfreeNodeUpdate = this.removeNodesListFromMeshfreeNodesList(this.meshfreeNodesList, this.nodesList);
//
//  for (Node node : meshfreeNodeUpdate) {
//    boolean isFirst = true;
//    // get the number of adjacents faces to the vertex
//    double numberOfAdjacentsElements = 0.0;
//    // verify if it exists meshfree domains
//    Set<String> updatedMeshfreeHEKeys = new HashSet<String>();
//    if (! this.getDomainTopologies().isEmpty()) {
//      Set<String> meshfreeHEKeys = this.getDomainTopologies().keySet();
//      for (String key : meshfreeHEKeys) {
//        // get the vertex in the meshfree domains (if it exists) 
//        Vertex meshfreeVertex = this.getDomainTopologies().get(key).getVertex(node.getLabel());
//        if (meshfreeVertex.getId() != null) {
//          numberOfAdjacentsElements = numberOfAdjacentsElements + node.getRecurrenceNumber();
//          updatedMeshfreeHEKeys.add(key);
//        }
//      }
//    }
//    
//    HashMap<Object, Object> nodePreviousVariables = new HashMap<Object, Object>();
//    HashMap<Object, Object> nodeConstitutiveVariables = new HashMap<Object, Object>();
//    // update the previous variable with the meshfree contribution - at this moment this code works only for cell based
//    for (String key : updatedMeshfreeHEKeys) {
//      Vertex meshfreeVertex = this.getDomainTopologies().get(key).getVertex(node.getLabel());
//      for (int i = 0; i < meshfreeVertex.getFacesId().size(); i++) {
//        String faceId = meshfreeVertex.getFacesId().get(i);
//        IntegrationDomain intDomain = this.getIntegrationDomain("SD-" + faceId);
//        HashMap<Object, Object> elementPreviousVariables = (HashMap<Object, Object>) ((CellBasedSmoothingDomain) intDomain).getDg().getRepresentation().getPreviousVariables();
//        HashMap<Object, Object> elementConstitutiveVariables = (HashMap<Object, Object>) ((CellBasedSmoothingDomain) intDomain).getDg().getRepresentation().getConstitutiveVariables();
//        this.averageInternalVariables(nodePreviousVariables, elementPreviousVariables, numberOfAdjacentsElements, isFirst);
//        this.averageInternalVariables(nodeConstitutiveVariables, elementConstitutiveVariables, numberOfAdjacentsElements, isFirst);
//      }
//      node.setNodeValues(Node.PREVIOUS_VARIABLE, nodePreviousVariables);
//      node.setNodeValues(Node.CONSTITUTIVE_VARIABLE, nodeConstitutiveVariables);
//    }
//  }
//}
//  /**
// * Update the meshfree nodes' internal variables using a least squares approach.
// */
             
//private void updateInternalVariablesInMeshfreeNodesByLeastSquares() {
//  HashSet<Node> meshfreeNodeUpdate = this.removeNodesListFromMeshfreeNodesList(this.meshfreeNodesList, this.nodesList);
//  for (Node node : meshfreeNodeUpdate) {
//    ArrayList<Degeneration> degenerationList = new ArrayList<Degeneration>();
//    // get the number of adjacents faces to the vertex
//    double numberOfAdjacentsElements = 0.0;
//    // verify if it exists meshfree domains
//    Set<String> updatedMeshfreeHEKeys = new HashSet<String>();
//    if (! this.getDomainTopologies().isEmpty()) {
//      Set<String> meshfreeHEKeys = this.getDomainTopologies().keySet();
//      for (String key : meshfreeHEKeys) {
//        // get the vertex in the meshfree domains (if it exists) 
//        Vertex meshfreeVertex = this.getDomainTopologies().get(key).getVertex(node.getLabel());
//        if (meshfreeVertex.getId() != null) {
//          numberOfAdjacentsElements = numberOfAdjacentsElements + node.getRecurrenceNumber();
//          updatedMeshfreeHEKeys.add(key);
//        }
//      }
//    }
//    
//    // add the meshfree's degenerations to the list
//    for (String key : updatedMeshfreeHEKeys) {
//      Vertex meshfreeVertex = this.getDomainTopologies().get(key).getVertex(node.getLabel());
//      if (meshfreeVertex != null) {
//        if (this.getIntegrationDomainStrategy() instanceof CsPimTriangular2dStrategy) {
//          for (int i = 0; i < meshfreeVertex.getFacesId().size(); i++) {
//            String faceId = meshfreeVertex.getFacesId().get(i);
//            IntegrationDomain intDomain = this.getIntegrationDomain("SD-" + faceId);
//            degenerationList.add(((CellBasedSmoothingDomain) intDomain).getDg());
//          }
//        } else if (this.getIntegrationDomainStrategy() instanceof EsPim2dStrategy) {
//          for (Edge edge : this.getDomainTopologies().get(key).getEdges(meshfreeVertex)) {
//            IntegrationDomain intDomain = this.getIntegrationDomain("SD-" + edge.getId());
//            degenerationList.add(((EdgeBasedSmoothingDomain) intDomain).getDg());
//          }
//        } else if (this.getIntegrationDomainStrategy() instanceof NsPim2dStrategy) {
//          IntegrationDomain intDomain = this.getIntegrationDomain("SD-" + node.getLabel());
//          degenerationList.add(((NodeBasedSmoothingDomain) intDomain).getDg());
//        }
//      }
//    }
//    if (degenerationList.size() >= 2) {
//      this.leastSquaresInternalVariables(node, degenerationList, Node.PREVIOUS_VARIABLE);
//      this.leastSquaresInternalVariables(node, degenerationList, Node.CONSTITUTIVE_VARIABLE);
//    }
//  }
//}
  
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
    
      this.reduceIntegrationOrderToOne(element);
    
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
      
          this.reduceIntegrationOrderToOne(elem);
      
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

      this.reduceIntegrationOrderToOne(element);
      
      IMatrix coord = element.getCartesianNodalCoordsMatrix();
      double area = 0.5 * ((coord.getElement(1, 0) - coord.getElement(0, 0)) * (coord.getElement(2, 1) - coord.getElement(0, 1)) 
                         - (coord.getElement(2, 0) - coord.getElement(0, 0)) * (coord.getElement(1, 1) - coord.getElement(0, 1)));
      double radius = Math.sqrt(area) * this.scale;

      IPoint3d centerPoint = element.getDegenerations().get(0).getRepresentation().getCartesianCoords();
      
      Iterator<Element> eListIterator = this.getElementsList().iterator();
      while (eListIterator.hasNext()) {
        boolean isInsideRegion = false;
        Element elem = (Element) eListIterator.next();
        IPoint3d ipCoord = elem.getDegenerations().get(0).getRepresentation().getCartesianCoords();
        
        isInsideRegion = centerPoint.distance(ipCoord) <= radius;
        if (isInsideRegion && elem.getShape() instanceof T3) {

          this.reduceIntegrationOrderToOne(elem);
          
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
  
///**
//* Perform a average of the internal variables and extrapolate it to nodes of the model.
//* 
//*/
//private void extrapolateInternalVariablesToNodesByAverage(HashSet<Node> nodesList) {
                         
// // go through the node list
// Iterator<Node> nodesIterator = nodesList.iterator();
// while (nodesIterator.hasNext()) {
//   boolean isFirst = true;
//   Node node = nodesIterator.next();
//   // get the fem vertex
//   Vertex vertex = this.getFemHeds().getVertex(node.getLabel());
//   // get the number of adjacents elements/faces to the vertex
//   double numberOfAdjacentsElements = 0.0;
//   for (String faceId : vertex.getFacesId()) {
//     Element element = this.getElement(faceId);
//     if (element != null) {
//       numberOfAdjacentsElements ++;
//     }
//   }
//   // verify if it exists meshfree domains
//   Set<String> updatedMeshfreeHEKeys = new HashSet<String>();
//   if (this.getIntegrationDomains().size() != 0) {
//     Set<String> meshfreeHEKeys = this.getDomainTopologies().keySet();
//     for (String key : meshfreeHEKeys) {
//       // get the vertex in the meshfree domains (if it exists) 
//       Vertex meshfreeVertex = this.getDomainTopologies().get(key).getVertex(node.getLabel());
//       if (meshfreeVertex.getId() != null) {
//         numberOfAdjacentsElements = numberOfAdjacentsElements + node.getRecurrenceNumber();
//         updatedMeshfreeHEKeys.add(key);
//       }
//     }
//   }
//   
//   // update the internal variables with the fem contribution
//   HashMap<Object, Object> nodePreviousVariables = new HashMap<Object, Object>();
//   HashMap<Object, Object> nodeConstitutiveVariables = new HashMap<Object, Object>();
//   for (int i = 0; i < vertex.getFacesId().size(); i++) {
//     String faceId = vertex.getFacesId().get(i);
//     Element element = this.getElement(faceId);
//     if (element != null) {
//       HashMap<Object, Object> elementPreviousVariables = element.getDegenerations().get(0).getRepresentation().getPreviousVariables();
//       HashMap<Object, Object> elementConstitutiveVariables = element.getDegenerations().get(0).getRepresentation().getConstitutiveVariables();
//       this.averageInternalVariables(nodePreviousVariables, elementPreviousVariables, numberOfAdjacentsElements, isFirst);
//       this.averageInternalVariables(nodeConstitutiveVariables, elementConstitutiveVariables, numberOfAdjacentsElements, isFirst);
//       isFirst = false;
//     }
//   }
//   
//   // update the previous variable with the meshfree contribution - at this moment this code works only for cell based
//   for (String key : updatedMeshfreeHEKeys) {
//     Vertex meshfreeVertex = this.getDomainTopologies().get(key).getVertex(node.getLabel());
//     for (int i = 0; i < meshfreeVertex.getFacesId().size(); i++) {
//       String faceId = meshfreeVertex.getFacesId().get(i);
//       IntegrationDomain intDomain = this.getIntegrationDomain("SD-" + faceId);
//       HashMap<Object, Object> elementPreviousVariables = (HashMap<Object, Object>) ((CellBasedSmoothingDomain) intDomain).getDg().getRepresentation().getPreviousVariables();
//       HashMap<Object, Object> elementConstitutiveVariables = (HashMap<Object, Object>) ((CellBasedSmoothingDomain) intDomain).getDg().getRepresentation().getConstitutiveVariables();
//       this.averageInternalVariables(nodePreviousVariables, elementPreviousVariables, numberOfAdjacentsElements, isFirst);
//       this.averageInternalVariables(nodeConstitutiveVariables, elementConstitutiveVariables, numberOfAdjacentsElements, isFirst);
//     }
//   }
//   node.setNodeValues(Node.PREVIOUS_VARIABLE, nodePreviousVariables);
//   node.setNodeValues(Node.CONSTITUTIVE_VARIABLE, nodeConstitutiveVariables);
// }
//}
//
///**
//* Extrapolate the internal variables to nodes of the model using the least squares approach. (766)
//*/
//private void extrapolateInternalVariablesToNodesByLeastSquares(HashSet<Node> nodesList) {
// // go through the node list
// Iterator<Node> nodesIterator = nodesList.iterator();
// while (nodesIterator.hasNext()) {
//   HashSet<Degeneration> degenerationHSList = new HashSet<Degeneration>();
//   Node node = nodesIterator.next();
//
//   // get the fem vertex
//   Vertex femVertex = this.getFemHeds().getVertex(node.getLabel());
//   if (femVertex != null) {
//     for (String faceId : femVertex.getFacesId()) {
//       Element element = this.getElement(faceId);
//       if (element != null) {
//         degenerationHSList.add(element.getDegenerations().get(0));
//       }
//     }
//   }
//   
//   // verify if it exists meshfree domains
//   Set<String> updatedMeshfreeHEKeys = new HashSet<String>();
//   if (this.getIntegrationDomains().size() != 0) {
//     Set<String> meshfreeHEKeys = this.getDomainTopologies().keySet();
//     for (String key : meshfreeHEKeys) {
//       // get the vertex in the meshfree domains (if it exists) 
//       Vertex meshfreeVertex = this.getDomainTopologies().get(key).getVertex(node.getLabel());
//       if (meshfreeVertex.getId() != null) {
//         updatedMeshfreeHEKeys.add(key);
//       }
//     }
//   }
//   
//   // add the meshfree's degenerations to the list
//   for (String key : updatedMeshfreeHEKeys) {
//     Vertex meshfreeVertex = this.getDomainTopologies().get(key).getVertex(node.getLabel());
//     if (meshfreeVertex != null) {
//       if (this.getIntegrationDomainStrategy() instanceof CsPimTriangular2dStrategy) {
//         for (int i = 0; i < meshfreeVertex.getFacesId().size(); i++) {
//           String faceId = meshfreeVertex.getFacesId().get(i);
//           IntegrationDomain intDomain = this.getIntegrationDomain("SD-" + faceId);
//           degenerationHSList.add(((CellBasedSmoothingDomain) intDomain).getDg());
//         }
//       } else if (this.getIntegrationDomainStrategy() instanceof EsPim2dStrategy) {
//         for (Edge edge : this.getDomainTopologies().get(key).getEdges(meshfreeVertex)) {
//           IntegrationDomain intDomain = this.getIntegrationDomain("SD-" + edge.getId());
//           degenerationHSList.add(((EdgeBasedSmoothingDomain) intDomain).getDg());
//         }
//       } else if (this.getIntegrationDomainStrategy() instanceof NsPim2dStrategy) {
//         IntegrationDomain intDomain = this.getIntegrationDomain("SD-" + node.getLabel());
//         degenerationHSList.add(((NodeBasedSmoothingDomain) intDomain).getDg());
//       }
//     }
//   }
//   
//   ArrayList<Degeneration> degenerationList = new ArrayList<>(degenerationHSList);
//       
//   // extrapolate to node
//   if (degenerationList.size() > 2) {
//     this.leastSquaresInternalVariables(node, degenerationList, Node.PREVIOUS_VARIABLE);
//     this.leastSquaresInternalVariables(node, degenerationList, Node.CONSTITUTIVE_VARIABLE);
//   } else if (degenerationList.size() == 2) {
//     HashMap<Object, Object> meshfreePreviousVariables = new HashMap<>();
//     HashMap<Object, Object> meshfreeConstitutiveVariables = new HashMap<>();
//     boolean isFirst = true;
//     for (Degeneration dg : degenerationList) {
//       HashMap<Object, Object> nodePreviousVariables = dg.getRepresentation().getPreviousVariables();
//       HashMap<Object, Object> nodeConstitutiveVariables = dg.getRepresentation().getConstitutiveVariables();
//       this.averageInternalVariables(meshfreePreviousVariables, nodePreviousVariables, 2, isFirst);
//       this.averageInternalVariables(meshfreeConstitutiveVariables, nodeConstitutiveVariables, 2, isFirst);
//       isFirst = false;
//     }
//     node.setNodeValues(Node.PREVIOUS_VARIABLE, meshfreePreviousVariables);
//     node.setNodeValues(Node.CONSTITUTIVE_VARIABLE, meshfreeConstitutiveVariables);
//   } else {
//     node.setNodeValues(Node.PREVIOUS_VARIABLE, degenerationList.get(0).getRepresentation().getPreviousVariables());
//     node.setNodeValues(Node.CONSTITUTIVE_VARIABLE, degenerationList.get(0).getRepresentation().getConstitutiveVariables());
//   }
// }
//}
  
  /**
   * Extrapolate the internal variables to nodes of the model using the least squares approach.
   */
  private void extrapolateInternalVariablesToNodes(HashSet<Node> nodesList) {
    // go through the node list
    Iterator<Node> nodesIterator = nodesList.iterator();
    //this.dgList.clear();          
    while (nodesIterator.hasNext()) {
      HashSet<Degeneration> degenerationHSList = new HashSet<Degeneration>();
      Node node = nodesIterator.next();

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
      
      // add the meshfree's degenerations to the list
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
          //this.dgList.addAll(degenerationHSList);
        }
      }
      
      ArrayList<Degeneration> degenerationList = new ArrayList<>(degenerationHSList);
          
      // extrapolate to node
      if (degenerationList.size() > 2) {
        if (this.variableTransferStrategy.equals("SPR")) {
          //this.leastSquaresInternalVariables(node, degenerationList, Node.PREVIOUS_VARIABLE);
          this.leastSquaresInternalVariables(node, degenerationList, Node.CONSTITUTIVE_VARIABLE);
        } else if (this.variableTransferStrategy.equals("Average")) {
          boolean isFirst = true;
          //HashMap<Object, Object> meshfreePreviousVariables = new HashMap<>();
          HashMap<Object, Object> meshfreeConstitutiveVariables = new HashMap<>();
          int numberOfAdjacentsElements = degenerationList.size();
          for (Degeneration dg : degenerationList) {
            //HashMap<Object, Object> nodePreviousVariables = dg.getRepresentation().getPreviousVariables();
            HashMap<Object, Object> nodeConstitutiveVariables = dg.getRepresentation().getConstitutiveVariables();
            //this.averageInternalVariables(meshfreePreviousVariables, nodePreviousVariables, numberOfAdjacentsElements, isFirst);
            this.averageInternalVariables(meshfreeConstitutiveVariables, nodeConstitutiveVariables, numberOfAdjacentsElements, isFirst);
            isFirst = false;
          }
          //node.setNodeValues(Node.PREVIOUS_VARIABLE, meshfreePreviousVariables);                                  
          node.setNodeValues(Node.CONSTITUTIVE_VARIABLE, meshfreeConstitutiveVariables);
        }       
      } else if (degenerationList.size() == 2) {
        //HashMap<Object, Object> meshfreePreviousVariables = new HashMap<>();
        HashMap<Object, Object> meshfreeConstitutiveVariables = new HashMap<>();
        boolean isFirst = true;
        for (Degeneration dg : degenerationList) {
          //HashMap<Object, Object> nodePreviousVariables = dg.getRepresentation().getPreviousVariables();
          HashMap<Object, Object> nodeConstitutiveVariables = dg.getRepresentation().getConstitutiveVariables();
          //this.averageInternalVariables(meshfreePreviousVariables, nodePreviousVariables, 2, isFirst);
          this.averageInternalVariables(meshfreeConstitutiveVariables, nodeConstitutiveVariables, 2, isFirst);
          isFirst = false;
        }
        //node.setNodeValues(Node.PREVIOUS_VARIABLE, meshfreePreviousVariables);
        node.setNodeValues(Node.CONSTITUTIVE_VARIABLE, meshfreeConstitutiveVariables);
      } else {
        //node.setNodeValues(Node.PREVIOUS_VARIABLE, degenerationList.get(0).getRepresentation().getPreviousVariables());
        node.setNodeValues(Node.CONSTITUTIVE_VARIABLE, degenerationList.get(0).getRepresentation().getConstitutiveVariables());
      }
      
      if (this.getGlobalAnalysisModel() instanceof PhaseFieldStaggeredAnalysisModel) {
        double pFnodal = node.getNodeValues(Node.ADDITIONAL_STATE_VARIABLE).getDoublePointValue(0);
        
        HashMap<Object, Object> nodeConstitutiveVariables = (HashMap<Object, Object>) node.getNodeValues().get(Node.CONSTITUTIVE_VARIABLE);
        nodeConstitutiveVariables.put("PHI", pFnodal);
        node.setNodeValues(Node.CONSTITUTIVE_VARIABLE,nodeConstitutiveVariables);
      }
    
    }
  }
  
  
  
//private void extrapolateInternalVariablesToNodesByLeastSquares() {
//// go through the node list
//Iterator<Node> nodesIterator = this.nodesList.iterator();
//while (nodesIterator.hasNext()) {
//  ArrayList<Degeneration> degenerationList = new ArrayList<Degeneration>();
//  Node node = nodesIterator.next();
//  // get the fem vertex
//  Vertex vertex = this.getFemHeds().getVertex(node.getLabel());
//  // get the adjacents elements/faces to the vertex
//  double numberOfAdjacentsElements = 0.0;
//  for (String faceId : vertex.getFacesId()) {
//    Element element = this.getElement(faceId);
//    if (element != null) {
//      numberOfAdjacentsElements ++;
//      degenerationList.add(element.getDegenerations().get(0));
//    }
//  }
//  // verify if it exists meshfree domains
//  Set<String> updatedMeshfreeHEKeys = new HashSet<String>();
//  if (this.getIntegrationDomains().size() != 0) {
//    Set<String> meshfreeHEKeys = this.getDomainTopologies().keySet();
//    for (String key : meshfreeHEKeys) {
//      // get the vertex in the meshfree domains (if it exists) 
//      Vertex meshfreeVertex = this.getDomainTopologies().get(key).getVertex(node.getLabel());
//      if (meshfreeVertex.getId() != null) {
//        numberOfAdjacentsElements = numberOfAdjacentsElements + node.getRecurrenceNumber();
//        updatedMeshfreeHEKeys.add(key);
//      }
//    }
//  }
//  
//  // add the meshfree's degenerations to the list - at this moment this code works only for cell based
//  for (String key : updatedMeshfreeHEKeys) {
//    Vertex meshfreeVertex = this.getDomainTopologies().get(key).getVertex(node.getLabel());
//    if (meshfreeVertex != null) {
//      if (this.getIntegrationDomainStrategy() instanceof CsPimTriangular2dStrategy) {
//        for (int i = 0; i < meshfreeVertex.getFacesId().size(); i++) {
//          String faceId = meshfreeVertex.getFacesId().get(i);
//          IntegrationDomain intDomain = this.getIntegrationDomain("SD-" + faceId);
//          degenerationList.add(((CellBasedSmoothingDomain) intDomain).getDg());
//        }
//      } else if (this.getIntegrationDomainStrategy() instanceof EsPim2dStrategy) {
//        for (Edge edge : this.getDomainTopologies().get(key).getEdges(meshfreeVertex)) {
//          IntegrationDomain intDomain = this.getIntegrationDomain("SD-" + edge.getId());
//          degenerationList.add(((EdgeBasedSmoothingDomain) intDomain).getDg());
//        }
//      } else if (this.getIntegrationDomainStrategy() instanceof NsPim2dStrategy) {
//        IntegrationDomain intDomain = this.getIntegrationDomain("SD-" + node.getLabel());
//        degenerationList.add(((NodeBasedSmoothingDomain) intDomain).getDg());
//      }
//    }
//  }
//  
//  if (degenerationList.size() >= 2) {
//    this.leastSquaresInternalVariable(node, degenerationList, Node.PREVIOUS_VARIABLE);
//    this.leastSquaresInternalVariable(node, degenerationList, Node.CONSTITUTIVE_VARIABLE);
//  }
//}
//}
  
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
          if (!currentValue) {
            setInternalVariables.put(pvKey, newValue);
          }
        }
      } else {
        setInternalVariables.put(pvKey, pv);
      }
    }
  }
  
  /**
   * Perform the least squares analysis to extrapolate the internal variables.
   * @param interestPoint node of interest
   * @param degenerationList list of degenerations
   * @param variables internal variable name
   */
  private void leastSquaresInternalVariables(Node interestPoint, ArrayList<Degeneration> degenerationList, String variables) {
    
//    // get the minimum and maximum values of the coordinates
//    IVector minMax = this.minimumAndMaximumValuesOfCoordinates(degenerationList);
    
    IMatrix A = new IMatrix(this.numberOfMonomials, this.numberOfMonomials);
    A.setZero();
    for (Degeneration dg : degenerationList) {
      double x = dg.getRepresentation().getCartesianCoords().getX();
      double y = dg.getRepresentation().getCartesianCoords().getY();
//      double x = -1 + 2 * ((xDg - minMax.getElement(0)) / (minMax.getElement(1) - minMax.getElement(0)));
//      double y = -1 + 2 * ((yDg - minMax.getElement(2)) / (minMax.getElement(3) - minMax.getElement(2)));
      IMatrix P = this.getPolynomialP(x, y);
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
          IMatrix P = this.getPolynomialP(x, y);
          b.add(P.transpose3().scale2(intVarValue));
        }
        IMatrix a = A.inverseJama().mul2(b);
        IMatrix p = this.getPolynomialP(interestPoint.getX(), interestPoint.getY());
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
          IMatrix P = this.getPolynomialP(x, y);
          b.add(P.transpose3().mul2(intVarValue.toMatrix().transpose3()));
        }
        IMatrix a = A.inverseJama().mul2(b);
        IMatrix p = this.getPolynomialP(interestPoint.getX(), interestPoint.getY());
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
          IMatrix P = this.getPolynomialP(x, y);
          b.add(P.transpose3().mul2(intVarValue.toVectorByRow().toMatrix().transpose3()));
        }
        IMatrix a = A.inverseJama().mul2(b);
        IMatrix p = this.getPolynomialP(interestPoint.getX(), interestPoint.getY());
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
          IMatrix P = this.getPolynomialP(x, y);
          b.add(P.transpose3().mul2(intVarValue.secondOrderToVector().transpose3()));
        }
        IMatrix a = A.inverseJama().mul2(b);
        IMatrix p = this.getPolynomialP(interestPoint.getX(), interestPoint.getY());
        IMatrix intVar = p.mul2(a);
        newVariables.put(key, intVar.transpose3().toVector().toMatrixByRow().toSecondOrderTensor());
        
        // if internal variable type is Boolean
      } else if (intVarType instanceof Boolean) {
        Boolean intVarValue = false;
        Iterator<Degeneration> ivIterator = degenerationList.iterator();
        while (ivIterator.hasNext() && !intVarValue) {
          Degeneration dg = (Degeneration) ivIterator.next();
          if (variables.equals(Node.PREVIOUS_VARIABLE)) {
            intVarValue = (Boolean) dg.getRepresentation().getPreviousVariables((String) key);
          } else if (variables.equals(Node.CONSTITUTIVE_VARIABLE)) {
            intVarValue = (Boolean) dg.getRepresentation().getConstitutiveVariables((String) key);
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
        
        // fill the vectors with the nodal values

        //---------------------------------------------------------------------------------------------------
        DoublePointValues doublePointValue = new DoublePointValues();
        
        ArrayList<IVector> svVector = new ArrayList<IVector>();
        int incidenceSize = element.getIncidence().size();
        int auxSvVectorSize = ((DoublePointValues) node.getNodeValues().get(Node.STATE_VARIABLE)).getSize();
        for (int i = 0; i < auxSvVectorSize; i++) {
          IVector aux = new IVector(incidenceSize);
          svVector.add(aux);
        }
        
        // fill the vectors with the nodal values
        for (int i = 0; i < svVector.size(); i++) {
          int auxElemNodePos = 0;
          for (ElementNode elemNode : element.getIncidence()) {
            DoublePointValues dpv = (DoublePointValues) elemNode.getNode().getNodeValues().get(Node.STATE_VARIABLE);
          svVector.get(i).setElement(auxElemNodePos, dpv.getDoublePointValue(i));
          auxElemNodePos ++;
          }
        }
        
        // interpolate the values to the specified point
        int pos = 0;
        for (Iterator<IVector> iterator = svVector.iterator(); iterator.hasNext();) {
      IVector vector = (IVector) iterator.next();
      doublePointValue.addDoublePointValue(pos, shapeFunctions.dot(vector));
      pos ++;
    }
        
        
        //---------------------------------------------------------------------------------------------------
//        // vectors with the nodal values
//        IVector svxVector = new IVector(element.getIncidence().size());
//        IVector svyVector = new IVector(element.getIncidence().size());
//  
//        // fill the vectors with the nodal values
//        DoublePointValues doublePointValue = new DoublePointValues();
//        int i = 0;
//        for (ElementNode elemNode : element.getIncidence()) {
//          DoublePointValues dpv = (DoublePointValues) elemNode.getNode().getNodeValues().get(Node.STATE_VARIABLE);
//          svxVector.setElement(i, dpv.getDoublePointValue(0));
//          svyVector.setElement(i, dpv.getDoublePointValue(1));
//          i++;
//        }
//        
//        // interpolate the values to the specified point
//        doublePointValue.addDoublePointValue(0, shapeFunctions.dot(svxVector));
//        doublePointValue.addDoublePointValue(1, shapeFunctions.dot(svyVector));
        //---------------------------------------------------------------------------------------------------

        
        
        // save the state variable on the node
        node.setNodeValues(Node.STATE_VARIABLE, doublePointValue);
        
        // Phase-field models
        if (this.getGlobalAnalysisModel() instanceof PhaseFieldStaggeredAnalysisModel) {
          // vectors with the nodal values
          IVector pfVector = new IVector(element.getIncidence().size());
          int j = 0;
          for (ElementNode elemNode : element.getIncidence()) {
            DoublePointValues dpvPf = (DoublePointValues) elemNode.getNode().getNodeValues().get(Node.ADDITIONAL_STATE_VARIABLE);
            pfVector.setElement(j, dpvPf.getDoublePointValue(0));
            j++;
          }
          DoublePointValues doublePointValuePf = new DoublePointValues();
          // interpolate the values to the specified point
          doublePointValuePf.addDoublePointValue(0, shapeFunctions.dot(pfVector));         
          // save the state variable on the node
          node.setNodeValues(Node.ADDITIONAL_STATE_VARIABLE, doublePointValuePf);
        }
        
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
    boolean isOld = false;
    if (this.getIntegrationDomainStrategy() instanceof CsPimTriangular2dStrategy) {
      for (IntegrationDomain intDomain : this.getIntegrationDomains()) {
        Face face = ((CellBasedSmoothingDomain) intDomain).getFace();
        
        if (!dgList.isEmpty()) {
          isOld = this.returnInternalVariables(intDomain);
        }
           
        if (!isOld) {
          //HashMap<Object, Object> meshfreePreviousVariables = new HashMap<Object, Object>();
          HashMap<Object, Object> meshfreeConstitutiveVariables = new HashMap<Object, Object>();
          
          double numberOfNodes = face.getVertices().size();
          boolean isFirst = true;
          for (Vertex vertex : face.getVertices()) {
            Node node = this.getNode(vertex.getId());
            //HashMap<Object, Object> nodePreviousVariables = (HashMap<Object, Object>) node.getNodeValues().get(Node.PREVIOUS_VARIABLE);
            HashMap<Object, Object> nodeConstitutiveVariables = (HashMap<Object, Object>) node.getNodeValues().get(Node.CONSTITUTIVE_VARIABLE);
            //this.averageInternalVariables(meshfreePreviousVariables, nodePreviousVariables, numberOfNodes, isFirst);
            this.averageInternalVariables(meshfreeConstitutiveVariables, nodeConstitutiveVariables, numberOfNodes, isFirst);
            isFirst = false;
          }
          
          //((CellBasedSmoothingDomain) intDomain).getDg().getRepresentation().setConstitutiveVariables(meshfreeConstitutiveVariables);
          ((CellBasedSmoothingDomain) intDomain).getDg().getRepresentation().setMappedConstitutiveVariables(meshfreeConstitutiveVariables);
          //((CellBasedSmoothingDomain) intDomain).getDg().getRepresentation().setPreviousVariables(meshfreePreviousVariables);
        }
      }   
    } else if (this.getIntegrationDomainStrategy() instanceof EsPim2dStrategy) {
      for (IntegrationDomain intDomain : this.getIntegrationDomains()) {
        Edge edge = ((EdgeBasedSmoothingDomain) intDomain).getEdge();

    if (!dgList.isEmpty()) {
          isOld = this.returnInternalVariables(intDomain);
        }
           
        if (!isOld) {
         // HashMap<Object, Object> meshfreePreviousVariables = new HashMap<Object, Object>();
          HashMap<Object, Object> meshfreeConstitutiveVariables = new HashMap<Object, Object>();
          
          Node nodeStart = this.getNode(edge.getVStart().getId());
          //HashMap<Object, Object> nodePreviousVariablesStart = (HashMap<Object, Object>) nodeStart.getNodeValues().get(Node.PREVIOUS_VARIABLE);
          HashMap<Object, Object> nodeConstitutiveVariablesStart = (HashMap<Object, Object>) nodeStart.getNodeValues().get(Node.CONSTITUTIVE_VARIABLE);
          //this.averageInternalVariables(meshfreePreviousVariables, nodePreviousVariablesStart, 2, true);
          this.averageInternalVariables(meshfreeConstitutiveVariables, nodeConstitutiveVariablesStart, 2, true);
          
          Node nodeEnd = this.getNode(edge.getVEnd().getId());
          //HashMap<Object, Object> nodePreviousVariablesEnd = (HashMap<Object, Object>) nodeEnd.getNodeValues().get(Node.PREVIOUS_VARIABLE);
          HashMap<Object, Object> nodeConstitutiveVariablesEnd = (HashMap<Object, Object>) nodeEnd.getNodeValues().get(Node.CONSTITUTIVE_VARIABLE);
          //this.averageInternalVariables(meshfreePreviousVariables, nodePreviousVariablesEnd, 2, false);
          this.averageInternalVariables(meshfreeConstitutiveVariables, nodeConstitutiveVariablesEnd, 2, false);
          
          //((EdgeBasedSmoothingDomain) intDomain).getDg().getRepresentation().setConstitutiveVariables(meshfreeConstitutiveVariables);
          ((EdgeBasedSmoothingDomain) intDomain).getDg().getRepresentation().setMappedConstitutiveVariables(meshfreeConstitutiveVariables);
//*****          ((EdgeBasedSmoothingDomain) intDomain).getDg().getRepresentation().setPreviousVariables(meshfreePreviousVariables);
        }
      }
    } else if (this.getIntegrationDomainStrategy() instanceof NsPim2dStrategy) {
      for (IntegrationDomain intDomain : this.getIntegrationDomains()) {

        if (!dgList.isEmpty()) {
          isOld = this.returnInternalVariables(intDomain);
        }
           
        if (!isOld) {
          
                                          
                                      
          MeshfreeNode node = ((NodeBasedSmoothingDomain) intDomain).getNode();
          //((NodeBasedSmoothingDomain) intDomain).getDg().getRepresentation().setConstitutiveVariables((HashMap<Object, Object>) node.getNodeValues().get(Node.CONSTITUTIVE_VARIABLE));
          ((NodeBasedSmoothingDomain) intDomain).getDg().getRepresentation().setMappedConstitutiveVariables((HashMap<Object, Object>) node.getNodeValues().get(Node.CONSTITUTIVE_VARIABLE));
//*****          ((NodeBasedSmoothingDomain) intDomain).getDg().getRepresentation().setPreviousVariables((HashMap<Object, Object>) node.getNodeValues().get(Node.PREVIOUS_VARIABLE));
                                                                                           
        }
      }
    }
  }
  
  
  
  /**
   * Returns the values of internal variables for integration domain.
   * @param intDomain integration domain
   * @return boolean informing if the domain is old
   */
  private boolean returnInternalVariables(IntegrationDomain intDomain) {
    boolean isOld = false;
    IPoint3d idPoint = ((SmoothingDomain) intDomain).getDg().getRepresentation().getCartesianCoords();
    for (Degeneration degeneration : dgList) {
      if (idPoint.isTheSame(degeneration.getRepresentation().getCartesianCoords())) {
        //((SmoothingDomain) intDomain).getDg().getRepresentation().setConstitutiveVariables(degeneration.getRepresentation().getConstitutiveVariables());
        ((SmoothingDomain) intDomain).getDg().getRepresentation().setMappedConstitutiveVariables(degeneration.getRepresentation().getConstitutiveVariables());
        //((SmoothingDomain) intDomain).getDg().getRepresentation().setPreviousVariables(degeneration.getRepresentation().getPreviousVariables());
        isOld = true;
        break;
      }
    }
    return isOld;
  }
  
///**
//* Removes the nodes contained in the nodesList from the meshfreeNodesList. 
//* @param meshfreeNodesList the meshfree nodes
//* @param nodesList the list of nodes that are been changed in this moment
//* @return the list of nodes that are not been changed in this moment
//*/
//private HashSet<Node> removeNodesListFromMeshfreeNodesList(HashSet<Node> meshfreeNodesList, HashSet<Node> nodesList) {
// HashSet<Node> meshfreeNodeUpdate = new HashSet<Node>();
// for (Node meshfreeNode : meshfreeNodesList) {
//   boolean same = false;
//   Iterator<Node> nodeIterator = nodesList.iterator();
//   while (nodeIterator.hasNext() && !same) {
//     Node node = (Node) nodeIterator.next();
//     if (node.getLabel().equals(meshfreeNode.getLabel())) {
//       same = true;
//     }
//   }
//   if (!same) {
//     meshfreeNodeUpdate.add(meshfreeNode);
//   }
// }
// return meshfreeNodeUpdate;
//}
//
  
//private void setPreviousVariables() {
//for (IntegrationDomain intDomain : this.getIntegrationDomains()) {
//  Iterator<Object> keyIterator = ((SmoothingDomain) intDomain).getDg().getRepresentation().getPreviousVariables().keySet().iterator();
//  while (keyIterator.hasNext()) {
//    Object key = (Object) keyIterator.next();
//    ((SmoothingDomain) intDomain).getDg().getRepresentation().getPreviousVariables().put(key, ((SmoothingDomain) intDomain).getDg().getRepresentation().getConstitutiveVariables((String) key));
//  }
//}
//}
  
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
  
  /**
   * This method updates the meshfree boundary regions.
   * @param edgeBoundaryListMap map to be updated
   */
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
  
///**
//* Returns the minimum and maximum values of coordinates.
//* @param internalVariable list of degeneration
//* @return a vector with the values
//*/
            
//private IVector minimumAndMaximumValuesOfCoordinates(ArrayList<Degeneration> internalVariable) {
// IVector minMaxCoords = new IVector(4);
// double xmin = 1e20;
// double xmax = 0.0;
// double ymin = 1e20;
// double ymax = 0.0;
// for (Degeneration dg : internalVariable) {
//   IPoint3d point = dg.getRepresentation().getCartesianCoords();
//   if(point.getX() < xmin) {
//     xmin = point.getX();
//   }
//   if(point.getX() > xmax) {
//     xmax = point.getX();
//   }
//   if(point.getY() < ymin) {
//     ymin = point.getY();
//   }
//   if(point.getY() > ymax) {
//     ymax = point.getY();
//   }
// }
// 
// minMaxCoords.addElement(0, xmin);
// minMaxCoords.addElement(1, xmax);
// minMaxCoords.addElement(2, ymin);
// minMaxCoords.addElement(3, ymax);
// 
// return minMaxCoords;
//}
  
  /**
   * Returns a polynomial representing P.
   * @param xi x value
   * @param yi y value
   * @return a matrix with the monomials
   */
  private IMatrix getPolynomialP(double xi, double yi) {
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
  
  /**
   * Update the elements and nodes list.
   * @param complementaryList list to be updated
   */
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
  
//private HashSet<Element> equivalentStrainCriteria(){
//HashSet<Element> elemList = new HashSet<Element>();
//for (Element element : this.getElementsList()) {
//  for (Degeneration dg : element.getDegenerations()) {
//    double eq = (Double) dg.getRepresentation().getConstitutiveVariables("EQUIVALENT_STRAIN");
//    double k = (Double) dg.getRepresentation().getConstitutiveVariables("KAPPA");
//    
//    if (eq >= (this.factorCriteria * k)) {
//      elemList.add(element);
//    }
//  }
//}
//
//return elemList;
//}
  
//private HashSet<Element> averageStrainEnergyCriteria(){
//HashSet<Element> elemList = new HashSet<Element>();
//IHashMap<Element, Double> strainEnergyMap = new IHashMap<>(); 
//double totalArea = 0.0;
//double strainEnergyArea = 0.0;
//
//for (Element element : this.getElementsList()) {
//  double strainEnergy = 0.0;
//  double area = 0.0;
//  
//  for (Degeneration dg : element.getDegenerations()) {
//    IVector stress = (IVector) dg.getRepresentation().getConstitutiveVariables("DIVAR");
//    IVector strain = (IVector) dg.getRepresentation().getConstitutiveVariables("IVAR");
//    area = this.femHeds.getFace(element.getLabel()).faceToPolygon().getArea();
//    strainEnergy = 0.5 * stress.dot(strain);
//  }
//  
//  totalArea = totalArea + area;
//  strainEnergyArea = strainEnergyArea + (strainEnergy * area);
//  strainEnergyMap.put(element, strainEnergy);
//}
//
//if (!this.getIntegrationDomains().isEmpty()) {
//  for (IntegrationDomain intDom : this.getIntegrationDomains()) {
//    double strainEnergy = 0.0;
//    double area = 0.0;
//    IVector stress = (IVector)((SmoothingDomain) intDom).getDg().getRepresentation().getConstitutiveVariables("DIVAR");
//    IVector strain = (IVector)((SmoothingDomain) intDom).getDg().getRepresentation().getConstitutiveVariables("IVAR");
//    area = (Double)((SmoothingDomain) intDom).getValues().get(SmoothingDomain.SMOOTHING_AREA);
//    strainEnergy = 0.5 * stress.dot(strain);
//    
//    totalArea = totalArea + area;
//    strainEnergyArea = strainEnergyArea + (strainEnergy * area);
//  }
//}
//
//double averageStrainEnergy = strainEnergyArea / totalArea;
//
//if (averageStrainEnergy != 0.0) {
//  Set<Element> strainEnergyMapKey = strainEnergyMap.keySet();
//  if (strainEnergyMapKey != null) {
//    if (strainEnergyMapKey.size() > 0) {
//      Iterator<Element> keyIterator = strainEnergyMapKey.iterator();
//      while (keyIterator.hasNext()) {
//        Element element = (Element) keyIterator.next();
//        if (strainEnergyMap.get(element) >= this.factorCriteria * averageStrainEnergy) {
//          elemList.add(element);
//        }
//      }
//    }
//  }
//}
//
//return elemList;
//}
  
//private double cellErrorIndicator(List<Node> nodeList) {
//double e1 = (Double) ((HashMap) nodeList.get(0).getNodeValues().get(Node.CONSTITUTIVE_VARIABLE)).get("EQUIVALENT_STRAIN");
//double e2 = (Double) ((HashMap) nodeList.get(1).getNodeValues().get(Node.CONSTITUTIVE_VARIABLE)).get("EQUIVALENT_STRAIN");
//double e3 = (Double) ((HashMap) nodeList.get(2).getNodeValues().get(Node.CONSTITUTIVE_VARIABLE)).get("EQUIVALENT_STRAIN");
//
//double e12 = Math.abs(e1 - e2);
//double e23 = Math.abs(e2 - e3);
//double e13 = Math.abs(e1 - e3);
//
//return Math.max(e13, Math.max(e12, e23));
//}
//
//
//private List<Face> findCriticalFaces(List<Face> faceList) {
//IHashMap<Face, Double> cellsErrorIndicator = new IHashMap<>();
//List<Face> criticalFacesList = new ArrayList<>();
//List<Node> nodeList;
//double localCriticalValue = 0.0;
//double totalArea = 0.0;
//
//for (Face face : faceList) {
//  double area = face.faceToPolygon().getArea();
//  totalArea = totalArea + area;
//  nodeList = new ArrayList<>();
//  for (Vertex vertex : face.getVertices()) {
//    nodeList.add(this.getNode(vertex.getId()));
//  }
//  double cellErrorIndicator = this.cellErrorIndicator(nodeList);
//  cellsErrorIndicator.put(face, cellErrorIndicator);
//  localCriticalValue = localCriticalValue + cellErrorIndicator * area;
//}
//
//localCriticalValue = localCriticalValue / totalArea;
//
//Set<Face> keyList = cellsErrorIndicator.keySet();
//Iterator<Face> keyListIterator = keyList.iterator();
//while (keyListIterator.hasNext()) {
//  Face face = (Face) keyListIterator.next();
//  if (cellsErrorIndicator.get(face) >= localCriticalValue * this.factorCriticalValue) {
//    criticalFacesList.add(face);
//  }
//}
//
//return criticalFacesList;
//}
  
  /**
   * Update the faces list.
   * @param faceList list of faces to be updated.
   */
  private void updateFaceList(List<Face> faceList) {
    List<Face> aux = new ArrayList<>();
    
    for (Face face : faceList) {
      boolean refine = false;
      
      if (this.getGlobalAnalysisModel() instanceof PhaseFieldStaggeredAnalysisModel) {
        Iterator<Vertex> vertexListIterator = face.getVertices().iterator();
        if (this.ratiol0h != 0) {       
          double area = face.faceToPolygon().getArea();
          double lengthFace = Math.sqrt(area);
          double l0 = this.getMaterialsList().get(0).getMaterialValues(PhaseFieldGeneralMaterial.LENGTH_SCALE);
          double lengthMax = l0/this.ratiol0h;
          while (vertexListIterator.hasNext() && !refine) {
            Vertex vertex = (Vertex) vertexListIterator.next();
            if ((int) vertex.getValue(CoupledMeshfreeFemDataManager.VERTEX_REFINED_LEVEL) < this.getLevelOfRefinement() || lengthFace>lengthMax) {
              refine = true;
            }
          }
        } else {
          while (vertexListIterator.hasNext() && !refine) {
            Vertex vertex = (Vertex) vertexListIterator.next();
            if ((int) vertex.getValue(CoupledMeshfreeFemDataManager.VERTEX_REFINED_LEVEL) < this.getLevelOfRefinement()) {
              refine = true;
            }
          }
        }
      } else {
        Iterator<Vertex> vertexListIterator = face.getVertices().iterator();
        while (vertexListIterator.hasNext() && !refine) {
          Vertex vertex = (Vertex) vertexListIterator.next();
          if (vertex.getValue(CoupledMeshfreeFemDataManager.VERTEX_REFINED) == null) {
            refine = true;
          }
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
  
  /**
   * Set the state and internal variables to new nodes.
   * @param facesList list of faces to be updated
   */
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
        ArrayList<IVector> svVector = new ArrayList<IVector>();
        int incidenceSize = element.getIncidence().size();
        int auxSvVectorSize = ((DoublePointValues) node.getNodeValues().get(Node.STATE_VARIABLE)).getSize();
        for (int i = 0; i < auxSvVectorSize; i++) {
          IVector aux = new IVector(incidenceSize);
          svVector.add(aux);
        }
        
        DoublePointValues doublePointValue = new DoublePointValues();
        //HashMap<Object, Object> setPreviousVariables = new HashMap<>();
        HashMap<Object, Object> setConstitutiveVariables = new HashMap<>();
        boolean isFirst = true;
        int numVertex = face.getVertices().size();
        
        int auxElemNodePos = 0;

        for (Vertex v : face.getVertices()) {
          Node n = this.getNode(v.getId());
          
          // state variable
          DoublePointValues dpv = (DoublePointValues) n.getNodeValues().get(Node.STATE_VARIABLE);
          
          for (int j = 0; j < svVector.size(); j++) {
            svVector.get(j).setElement(auxElemNodePos, dpv.getDoublePointValue(j));
          }        
          auxElemNodePos++;
          
          // internal variable
          if (isMid) {
            if (((List<Vertex>) face.getIValue("VERTEX_END_POINTS")).contains(v)) {
              //HashMap<Object, Object> getPreviousVariables = (HashMap<Object, Object>) n.getNodeValues().get(Node.PREVIOUS_VARIABLE);
              HashMap<Object, Object> getConstitutiveVariables = (HashMap<Object, Object>) n.getNodeValues().get(Node.CONSTITUTIVE_VARIABLE);
              //this.averageInternalVariables(setPreviousVariables, getPreviousVariables, numVertex, isFirst);
              this.averageInternalVariables(setConstitutiveVariables, getConstitutiveVariables, numVertex, isFirst);
              isFirst = false;
            }
          } else {
            //HashMap<Object, Object> getPreviousVariables = (HashMap<Object, Object>) n.getNodeValues().get(Node.PREVIOUS_VARIABLE);
            HashMap<Object, Object> getConstitutiveVariables = (HashMap<Object, Object>) n.getNodeValues().get(Node.CONSTITUTIVE_VARIABLE);
            //this.averageInternalVariables(setPreviousVariables, getPreviousVariables, numVertex, isFirst);
            this.averageInternalVariables(setConstitutiveVariables, getConstitutiveVariables, numVertex, isFirst);
            isFirst = false;
          }
        }
        
        int pos = 0;
        for (Iterator<IVector> iterator = svVector.iterator(); iterator.hasNext();) {
          IVector vector = (IVector) iterator.next();
          doublePointValue.addDoublePointValue(pos, shapeFunctions.dot(vector));
          pos ++;
        }
        
        node.setNodeValues(Node.STATE_VARIABLE, doublePointValue);
        //node.setNodeValues(Node.PREVIOUS_VARIABLE, setPreviousVariables);
        node.setNodeValues(Node.CONSTITUTIVE_VARIABLE, setConstitutiveVariables);
        
     // Phase-field models
        if (this.getGlobalAnalysisModel() instanceof PhaseFieldStaggeredAnalysisModel) {
          // vectors with the nodal values
          IVector pfVector = new IVector(element.getIncidence().size());
          int j = 0;
          for (Vertex v : face.getVertices()) {
            Node n = this.getNode(v.getId());          
            // additional state variable
            DoublePointValues dpvPf = (DoublePointValues) n.getNodeValues().get(Node.ADDITIONAL_STATE_VARIABLE);
            pfVector.setElement(j, dpvPf.getDoublePointValue(0));
            j++;
          }
          DoublePointValues doublePointValuePf = new DoublePointValues();
          // interpolate the values to the specified point
          doublePointValuePf.addDoublePointValue(0, shapeFunctions.dot(pfVector));         
          // save the state variable on the node
          node.setNodeValues(Node.ADDITIONAL_STATE_VARIABLE, doublePointValuePf);
        }

        newNodesList.add(node);
      }
    }
    this.setNewNodesListPartial(newNodesList);
  }
  
  /**
   * This method return a list of elements based on a strain energy criterion. 
   * @param onlyOne used to find the first element that meets the criterion                                      
   * @return a list of elements
   */
  public HashSet<Element> averageStrainEnergyCriteria(boolean onlyOne){
    HashSet<Element> elemList = new HashSet<Element>();
    IHashMap<Element, Double> strainEnergyMap = new IHashMap<>(); 
    double totalArea = 0.0;
    double strainEnergyArea = 0.0;
    
    for (Element element : this.getElementsList()) {
      double strainEnergy = 0.0;
      double area = 0.0;
      
      for (Degeneration dg : element.getDegenerations()) {
        IVector stress = (IVector) dg.getRepresentation().getConstitutiveVariables(Degeneration.DIVAR);
        IVector strain = (IVector) dg.getRepresentation().getConstitutiveVariables(Degeneration.IVAR);
        area = this.getFemHeds().getFace(element.getLabel()).faceToPolygon().getArea();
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
        IVector stress = (IVector)((SmoothingDomain) intDom).getDg().getRepresentation().getConstitutiveVariables(Degeneration.DIVAR);
        IVector strain = (IVector)((SmoothingDomain) intDom).getDg().getRepresentation().getConstitutiveVariables(Degeneration.IVAR);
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
      boolean aux = true;        
          Iterator<Element> keyIterator = strainEnergyMapKey.iterator();
          while (keyIterator.hasNext() && aux) {
            Element element = (Element) keyIterator.next();
            if (strainEnergyMap.get(element) >= this.getFactorCriteria() * averageStrainEnergy) {
              elemList.add(element);
        if (onlyOne) {
                aux = false;
              }
            }
          }
        }
      }
    }
    
    return elemList;
  }
  
  /**
   * This method return a list of elements based on a equivalent strain criterion. 
   * @param onlyOne used to find the first element that meets the criterion  
   * @return a list of elements
   */
  private HashSet<Element> equivalentStrainCriteria(boolean onlyOne) {
    HashSet<Element> elemList = new HashSet<Element>();
    for (Element element : this.getElementsList()) {
      for (Degeneration dg : element.getDegenerations()) {
        double eq = equivalentStrain((HashMap<?, ?>) dg.getRepresentation().getConstitutiveVariables());
        
        if (eq >= this.getThresholdValue()) {
          elemList.add(element);
        }
      }
    if (onlyOne && !elemList.isEmpty()) {
        break;
      }
    }
    
    return elemList;
  }
  
  /**
   * This method calculates the equivalent strain.
   * @param the HashMap with the constitutive variables
   * @return equivalent strain
   */
  private double equivalentStrain(HashMap<?, ?> cv) {
    double equivalentStrain = 0.0;
    
    if (this.getType().equals("Mazars")) {
      SlfiCmSiDamageMazars mazars = new SlfiCmSiDamageMazars();
      

      if ((Tensor) cv.get(SlfiCmSiDamageMazars.STRAIN_EIGENVALUES) == null) {
        //Tensor strainEigenvalues = new Tensor(2);
        IEigenvalueDecomposition r3 = new IEigenvalueDecomposition(this.getGlobalAnalysisModel().getActiveInternalVariablesTensor((IVector) cv.get("IVAR")));
        IMatrix values = r3.getD();
        Tensor strainEigenvalues = new Tensor(values.getNumRow());
        strainEigenvalues.setTensor(values);
        equivalentStrain = mazars.getEquivalentStrain(strainEigenvalues);
      } else {
        equivalentStrain = mazars.getEquivalentStrain((Tensor) cv.get(SlfiCmSiDamageMazars.STRAIN_EIGENVALUES));
      }
    }
    
    return equivalentStrain;
  }
  
  /**
   * This method return a list of faces based on a equivalent strain criterion.  
   * @param faceList list of faces to be analyzed
   * @return list of faces that meet the criteria
   */
  private List<Face> equivalentStrainCriteria(List<Face> faceList, boolean onlyOne) {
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
      double cellErrorIndicator = cellErrorIndicator(nodeList);
      cellsErrorIndicator.put(face, cellErrorIndicator);
      localCriticalValue = localCriticalValue + cellErrorIndicator * area;
    }
    
    localCriticalValue = localCriticalValue / totalArea;
    
    Set<Face> keyList = cellsErrorIndicator.keySet();
    Iterator<Face> keyListIterator = keyList.iterator();
  boolean aux = true;
    while (keyListIterator.hasNext() && aux) {
      Face face = (Face) keyListIterator.next();
      if (cellsErrorIndicator.get(face) >= localCriticalValue * this.getFactorCriticalValue()) {
        criticalFacesList.add(face);
    if (onlyOne) {
          aux = false;
        }
      }
    }
    
    return criticalFacesList;
  }
  
///**
//* This method calculates an error based on the equivalent nodal strain of a meshfree cell.
//* @param nodeList list of nodes
//* @return cell error
//*/
//private double cellErrorIndicator2(List<Node> nodeList) {
// double e1 = equivalentStrain((HashMap<?, ?>) nodeList.get(0).getNodeValues().get(Node.CONSTITUTIVE_VARIABLE));
// double e2 = equivalentStrain((HashMap<?, ?>) nodeList.get(1).getNodeValues().get(Node.CONSTITUTIVE_VARIABLE));
// double e3 = equivalentStrain((HashMap<?, ?>) nodeList.get(2).getNodeValues().get(Node.CONSTITUTIVE_VARIABLE));
// 
// double e12 = Math.abs(e1 - e2);
// double e23 = Math.abs(e2 - e3);
// double e13 = Math.abs(e1 - e3);
// 
// return Math.max(e13, Math.max(e12, e23));
//}
  
  /**
   * This method return a list of faces based on a strain criterion of average parameter.  
   * @param faceList list of faces to be analyzed
   * @return list of faces that meet the criteria
   */
  private List<Face> averageParameterCriteria(List<Face> faceList) {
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
      
      // Differ of criteria 
      double cellErrorIndicator = 0.0;
      if (this.refinementMethod.equals("PhaseField")) {
        cellErrorIndicator = cellIndicatorPf(nodeList);
      } else if (this.refinementMethod.equals("StrainEnergy")) {
        cellErrorIndicator = cellIndicatorSe(nodeList);
      } else if (this.refinementMethod.equals("EquivalentStrain")) {
        cellErrorIndicator = cellIndicatorEs(nodeList);
      } 
      cellsErrorIndicator.put(face, cellErrorIndicator);
      localCriticalValue = localCriticalValue + cellErrorIndicator * area;
    }
    
    localCriticalValue = localCriticalValue / totalArea;
    
    double factor = 0.0;    
    if (this.numberOfRefinements >= this.levelOfRefinement) {
      factor = this.getFactorCriticalValue();
    } else {
      // Decay rate
      factor = this.getFactorCriticalValue() - (this.levelOfRefinement - this.numberOfRefinements)*this.getFactorDecayRate();
    }
    
    Set<Face> keyList = cellsErrorIndicator.keySet();
    Iterator<Face> keyListIterator = keyList.iterator();
    while (keyListIterator.hasNext()) {
      Face face = (Face) keyListIterator.next();
      if (cellsErrorIndicator.get(face) >= localCriticalValue * factor) {
        criticalFacesList.add(face);
      }
    }
    
    return criticalFacesList;
  }
  
  /**
   * This method return a list of faces based on a phase-field criterion.  
   * @param faceList list of faces to be analyzed
   * @return faceLlist list of faces that meet the criteria
   */
  private List<Face> phaseFieldCriteria(List<Face> faceList) {  
    List<Face> criticalFacesList = new ArrayList<>();
    double cellErrorIndicator = 0.0;
    
    for (Face face : faceList) {
      double localCriticalValue = 0.0;
      for (Vertex vertex : face.getVertices()) {
        localCriticalValue += this.getNode(vertex.getId()).getNodeValues(Node.ADDITIONAL_STATE_VARIABLE).getDoublePointValue(0);
      }
      cellErrorIndicator = localCriticalValue/3;
      if (cellErrorIndicator >= this.factorCriticalValue) {
        criticalFacesList.add(face);
      }
    }    
    
    return criticalFacesList;   
  }
  
  /**
   * This method calculates an error based on the nodal strain energy of a meshfree cell.
   * @param nodeList list of nodes
   * @return cell error
   */
  private double cellErrorIndicator(List<Node> nodeList) {
    IVector s1 = ((HashMap<String, IVector>) nodeList.get(0).getNodeValues().get("CONSTITUTIVE_VARIABLE")).get("DIVAR");
    IVector s2 = ((HashMap<String, IVector>) nodeList.get(1).getNodeValues().get("CONSTITUTIVE_VARIABLE")).get("DIVAR");
    IVector s3 = ((HashMap<String, IVector>) nodeList.get(2).getNodeValues().get("CONSTITUTIVE_VARIABLE")).get("DIVAR");
    
    IVector e1 = ((HashMap<String, IVector>) nodeList.get(0).getNodeValues().get("CONSTITUTIVE_VARIABLE")).get("IVAR");
    IVector e2 = ((HashMap<String, IVector>) nodeList.get(1).getNodeValues().get("CONSTITUTIVE_VARIABLE")).get("IVAR");
    IVector e3 = ((HashMap<String, IVector>) nodeList.get(2).getNodeValues().get("CONSTITUTIVE_VARIABLE")).get("IVAR");
    
    IVector ds12 = s1.sub2(s2);
    IVector ds23 = s2.sub2(s3);
    IVector ds13 = s1.sub2(s3); 
  
    IVector de12 = e1.sub2(e2);
    IVector de23 = e2.sub2(e3);
    IVector de13 = e1.sub2(e3);
        
    double u12 = 0.5 * de12.dot(ds12);  
    double u23 = 0.5 * de23.dot(ds23);
    double u13 = 0.5 * de13.dot(ds13);
    
    double e12 = Math.abs(u12);
   
    double e23 = Math.abs(u23);
    double e13 = Math.abs(u13);
    
    return Math.max(e13, Math.max(e12, e23));
  }
  
  /**
   * This method calculates the average phasefield of a meshfree cell.
   * @param nodeList list of nodes
   * @return phasefield of the cell
   */
  private double cellIndicatorPf(List<Node> nodeList) {
    double pf1 = nodeList.get(0).getNodeValues(Node.ADDITIONAL_STATE_VARIABLE).getDoublePointValue(0);
    double pf2 = nodeList.get(1).getNodeValues(Node.ADDITIONAL_STATE_VARIABLE).getDoublePointValue(0);
    double pf3 = nodeList.get(2).getNodeValues(Node.ADDITIONAL_STATE_VARIABLE).getDoublePointValue(0);
    
    double pfm = (pf1 + pf2 + pf3) / 3;
    
    return pfm;
  }
  
  /**
   * This method calculates the equivalent nodal strain of a meshfree cell.
   * @param nodeList list of nodes
   * @return equivalent strain of the cell
   */
  private double cellIndicatorEs(List<Node> nodeList) {
    double e1 = equivalentStrain((HashMap<?, ?>) nodeList.get(0).getNodeValues().get(Node.CONSTITUTIVE_VARIABLE));
    double e2 = equivalentStrain((HashMap<?, ?>) nodeList.get(1).getNodeValues().get(Node.CONSTITUTIVE_VARIABLE));
    double e3 = equivalentStrain((HashMap<?, ?>) nodeList.get(2).getNodeValues().get(Node.CONSTITUTIVE_VARIABLE));
    
    double em = (e1 + e2 + e3) / 3;
    
    return em;
  }
  
  /**
   * This method calculates average strain energy of a meshfree cell.
   * @param nodeList list of nodes
   * @return strain energy of the cell
   */
  private double cellIndicatorSe(List<Node> nodeList) {
    
    IVector stress1 = (IVector) (((HashMap<?, ?>) nodeList.get(0).getNodeValues().get(Node.CONSTITUTIVE_VARIABLE)).get("DIVAR"));
    IVector strain1 = (IVector) (((HashMap<?, ?>) nodeList.get(0).getNodeValues().get(Node.CONSTITUTIVE_VARIABLE)).get("IVAR"));
    double strainEnergy1 = 0.5 * stress1.dot(strain1);
    
    IVector stress2 = (IVector) (((HashMap<?, ?>) nodeList.get(1).getNodeValues().get(Node.CONSTITUTIVE_VARIABLE)).get("DIVAR"));
    IVector strain2 = (IVector) (((HashMap<?, ?>) nodeList.get(1).getNodeValues().get(Node.CONSTITUTIVE_VARIABLE)).get("IVAR"));
    double strainEnergy2 = 0.5 * stress2.dot(strain2);
    
    IVector stress3 = (IVector) (((HashMap<?, ?>) nodeList.get(2).getNodeValues().get(Node.CONSTITUTIVE_VARIABLE)).get("DIVAR"));
    IVector strain3 = (IVector) (((HashMap<?, ?>) nodeList.get(2).getNodeValues().get(Node.CONSTITUTIVE_VARIABLE)).get("IVAR"));
    double strainEnergy3 = 0.5 * stress3.dot(strain3);    
    
    double em = (strainEnergy1 + strainEnergy2 + strainEnergy3) / 3;
    
    return em;
  }
  
  /**
   * This method calculates average strain energy of a meshfree cell.
   * @param nodeList list of nodes
   * @return cell error
   */
  private double cellIndicatorShao(List<Node> nodeList) {
    
    double yMax1 = (Double) (((HashMap<?, ?>) nodeList.get(0).getNodeValues().get(Node.CONSTITUTIVE_VARIABLE)).get("Y_MAX"));
    double pf1 = nodeList.get(0).getNodeValues(Node.ADDITIONAL_STATE_VARIABLE).getDoublePointValue(0);
    double both1 = (1-pf1)*(1-pf1)*yMax1;     
    
    double yMax2 = (Double) (((HashMap<?, ?>) nodeList.get(1).getNodeValues().get(Node.CONSTITUTIVE_VARIABLE)).get("Y_MAX"));
    double pf2 = nodeList.get(0).getNodeValues(Node.ADDITIONAL_STATE_VARIABLE).getDoublePointValue(1);
    double both2 = (1-pf2)*(1-pf2)*yMax2; 
    
    double yMax3 = (Double) (((HashMap<?, ?>) nodeList.get(2).getNodeValues().get(Node.CONSTITUTIVE_VARIABLE)).get("Y_MAX"));
    double pf3 = nodeList.get(0).getNodeValues(Node.ADDITIONAL_STATE_VARIABLE).getDoublePointValue(2);
    double both3 = (1-pf3)*(1-pf3)*yMax3; 
    
    double em = (both1 + both2 + both3)/3;
    
    return em;
  }
  
  /**
   * This method return a list of elements based on a equivalent strain criterion. 
   * @return a list of elements
   */
  private HashSet<Element> criticalPhaseFieldCriteria(boolean onlyOne) {
    HashSet<Element> elemList = new HashSet<Element>();
    for (Element element : this.getElementsList()) {
      for (Degeneration dg : element.getDegenerations()) {
        double pf = (double) element.getDegenerations().get(0).getRepresentation().getConstitutiveVariables(PhaseFieldStaggeredConstitutiveModel.PHI);
        
        if (pf >= this.getThresholdValue()) {
          elemList.add(element);
        }
      }
      if (onlyOne && !elemList.isEmpty()) {
        break;
      }
    }
    
    return elemList;
  }
  
  /**
   * This method return a list of elements based on Shao (2019) criterion. 
   * @param onlyOne used to find the first element that meets the criterion                                      
   * @return a list of elements
   */
  public HashSet<Element> shaoCriteria(boolean onlyOne) {
    HashSet<Element> elemList = new HashSet<Element>();
    IHashMap<Element, Double> valueDomainMap = new IHashMap<>(); 
    double hMax = 0.0;
    double phi = 0.0;
    double valueDomain = 0.0;
    
    for (Element element : this.getElementsList()) {
      double strainEnergy = 0.0;
      
      for (Degeneration dg : element.getDegenerations()) {
        strainEnergy = (Double) dg.getRepresentation().getConstitutiveVariables(PhaseFieldStaggeredConstitutiveModel.Y_MAX);
        phi = (Double) dg.getRepresentation().getConstitutiveVariables(PhaseFieldStaggeredConstitutiveModel.PHI);
        valueDomain = (1 - phi) * (1 - phi) * strainEnergy;     
      }
      
      valueDomainMap.put(element, valueDomain);
      if (valueDomain > hMax) {
        hMax = valueDomain;
      }
    }

    if (!this.getIntegrationDomains().isEmpty()) {
      for (IntegrationDomain intDom : this.getIntegrationDomains()) {
        double strainEnergy = 0.0;
        strainEnergy = (Double) ((SmoothingDomain) intDom).getDg().getRepresentation().getConstitutiveVariables(PhaseFieldStaggeredConstitutiveModel.Y_MAX);
        phi = (Double)  ((SmoothingDomain) intDom).getDg().getRepresentation().getConstitutiveVariables(PhaseFieldStaggeredConstitutiveModel.PHI);
        valueDomain = (1 - phi) * (1 - phi) * strainEnergy;     
                
        if (valueDomain > hMax) {
          hMax = valueDomain;
        }
      }
    }
        
    
    Set<Element> valueDomainMapKey = valueDomainMap.keySet();
    if (valueDomainMapKey != null) {
      if (valueDomainMapKey.size() > 0) {
        boolean aux = true;        
        Iterator<Element> keyIterator = valueDomainMapKey.iterator();
        while (keyIterator.hasNext() && aux) {
          Element element = (Element) keyIterator.next();
          double pf = (double) element.getDegenerations().get(0).getRepresentation().getConstitutiveVariables(PhaseFieldStaggeredConstitutiveModel.PHI);
          if (valueDomainMap.get(element) >= this.getFactorCriteria() * hMax || pf >= this.getThresholdValue()) {
            elemList.add(element);
            if (onlyOne) {
              aux = false;
            }
          }
        }
      }
    }
    
    return elemList;
  }
  
  
///**
//*   
//* @param e
//* @return
//*/
//private double elementStrainEnergy(Element e) {
// double strainEnergy = 0.0;
// 
// for (Degeneration dg : e.getDegenerations()) {
//   strainEnergy = strainEnergy + 0.5 * ((IVector) dg.getRepresentation().getConstitutiveVariables().get("DIVAR")).dot((IVector) dg.getRepresentation().getConstitutiveVariables().get("IVAR"));
// }
//     
// return strainEnergy/e.getDegenerations().size();
//}

//private double localCriticalValue(ArrayList<Element> elementList) {
// double eAreaNumerator = 0.0;
// double eAreaDenominator = 0.0;
// 
// for (Element e : elementList) {
//   double area = this.getFemHeds().getFace(e.getLabel()).faceToPolygon().getArea();
//   System.out.println(e.getLabel());
//   double strainEnergy = this.elementStrainEnergy(e);
//   this.strainEnergyList.add(strainEnergy);
//   eAreaDenominator = eAreaDenominator + area;
//   eAreaNumerator = eAreaNumerator + (strainEnergy * area);
// }
// 
// return (eAreaNumerator / eAreaDenominator);
//}

//private double nodalElementStrainEnergy(Element e) {
// IVector dS1 = ((HashMap<String, IVector>) e.getNode(0).getNode().getNodeValues().get("CONSTITUTIVE_VARIABLE")).get("DIVAR");
// IVector dS2 = ((HashMap<String, IVector>) e.getNode(1).getNode().getNodeValues().get("CONSTITUTIVE_VARIABLE")).get("DIVAR");
// IVector dS3 = ((HashMap<String, IVector>) e.getNode(2).getNode().getNodeValues().get("CONSTITUTIVE_VARIABLE")).get("DIVAR");
// 
// IVector dE1 = ((HashMap<String, IVector>) e.getNode(0).getNode().getNodeValues().get("CONSTITUTIVE_VARIABLE")).get("IVAR");
// IVector dE2 = ((HashMap<String, IVector>) e.getNode(1).getNode().getNodeValues().get("CONSTITUTIVE_VARIABLE")).get("IVAR");
// IVector dE3 = ((HashMap<String, IVector>) e.getNode(2).getNode().getNodeValues().get("CONSTITUTIVE_VARIABLE")).get("IVAR");
// 
// IVector dS12 = dS1.sub2(dS2);
// IVector dS23 = dS2.sub2(dS3);
// IVector dS31 = dS3.sub2(dS1);
// 
// IVector dE12 = dE1.sub2(dE2);
// IVector dE23 = dE2.sub2(dE3);
// IVector dE31 = dE3.sub2(dE1);
// 
// double E12 = 0.5 * dS12.dot(dE12);
// double E23 = 0.5 * dS23.dot(dE23);
// double E31 = 0.5 * dS31.dot(dE31);
// 
// double Ei = E12 > E23 && E12 > E31 ? E12 : E23 > E12 && E23 > E31 ? E23 : E31;
//
// return Ei;
//}
//
//private double nodalLocalCriticalValue(ArrayList<Element> elementList) {
// double eAreaNumerator = 0.0;
// double eAreaDenominator = 0.0;
// 
// for (Element e : elementList) {
//   double area = this.getFemHeds().getFace(e.getLabel()).faceToPolygon().getArea();
//   System.out.println(e.getLabel());
//   double strainEnergy = this.nodalElementStrainEnergy(e);
//   this.nodalStrainEnergyList.add(strainEnergy);
//   eAreaDenominator = eAreaDenominator + area;
//   eAreaNumerator = eAreaNumerator + (strainEnergy * area);
// }
// 
// return (eAreaNumerator / eAreaDenominator);
//}
//
//
//private double nodalElementStrain(Element e) {
// IVector dE1 = ((HashMap<String, IVector>) e.getNode(0).getNode().getNodeValues().get("CONSTITUTIVE_VARIABLE")).get("IVAR");
// IVector dE2 = ((HashMap<String, IVector>) e.getNode(1).getNode().getNodeValues().get("CONSTITUTIVE_VARIABLE")).get("IVAR");
// IVector dE3 = ((HashMap<String, IVector>) e.getNode(2).getNode().getNodeValues().get("CONSTITUTIVE_VARIABLE")).get("IVAR");
//
// IVector dE = (IVector) e.getDegenerations().get(0).getRepresentation().getConstitutiveVariables().get("IVAR");
// 
// IVector dE12 = dE1.sub2(dE);
// IVector dE23 = dE2.sub2(dE);
// IVector dE31 = dE3.sub2(dE);
// 
// double E12 = Math.sqrt(dE12.dot(dE12));
// double E23 = Math.sqrt(dE23.dot(dE23));
// double E31 = Math.sqrt(dE31.dot(dE31));
// 
// double Ei = E12 > E23 && E12 > E31 ? E12 : E23 > E12 && E23 > E31 ? E23 : E31;
//
// return Ei;
//}
//
//private double nodalLocalCriticalValueStrain(ArrayList<Element> elementList) {
// double eAreaNumerator = 0.0;
// double eAreaDenominator = 0.0;
// 
// for (Element e : elementList) {
//   double area = this.getFemHeds().getFace(e.getLabel()).faceToPolygon().getArea();
//   System.out.println(e.getLabel());
//   double strainEnergy = this.nodalElementStrain(e);
//   this.nodalStrainList.add(strainEnergy);
//   eAreaDenominator = eAreaDenominator + area;
//   eAreaNumerator = eAreaNumerator + (strainEnergy * area);
// }
// 
// return (eAreaNumerator / eAreaDenominator);
//}
  
  /**
   * Returns the list of nodes whose values were extrapolated.
   * @return list of nodes
   */
  public HashSet<Node> getExtrapolateNodesList() {
    return extrapolateNodesList;
  }

  /**
   * Set the list of nodes whose values were extrapolated.
   * @param extrapolateNodesList list of nodes
   */
  public void setExtrapolateNodesList(HashSet<Node> extrapolateNodesList) {
    this.extrapolateNodesList = extrapolateNodesList;
  }
  
  /**
   * Adds a new node to the list of nodes whose values were extrapolated. 
   * @param node node to be added
   */
  public void addExtrapolateNodesList(Node node) {
    this.extrapolateNodesList.add(node);
  }
  
  /**
   * Updates the list of nodes whose values were extrapolated.
   * @param nodesList a new list of nodes
   */
  private void updateExtrapolateNodesList(HashSet<Node> nodesList) {
    for (Node node : nodesList) {
      this.addExtrapolateNodesList(node);
    }
  }
  
  /**
   * Returns the list of outer edges of the domain boundary.
   * @return
   */
  public LinkedList<Edge> getOuterDomainEdgeBoundaryList() {
    return outerDomainEdgeBoundaryList;
  }
  
  /**
   * Returns if adaptive analysis will be used.
   * @return a boolean
   */
  public boolean isAdaptive() {
    return isAdaptive;
  }
  
  /**
   * Set if adaptive analysis will be used.
   * @param isAdaptive a boolean
   */
  public void setAdaptive(boolean isAdaptive) {
    this.isAdaptive = isAdaptive;
  }

  /**
   * Returns if integration point will be converted.
   * @return a boolean
   */
  public boolean isConvertIntegrationPoint() {
    return convertIntegrationPoint;
  }

  /**
   * Returns the substitution method employed.
   * @return substitution method label
   */
  public String getSubstitutionMethod() {
    return substitutionMethod;
  }

  /**
   * Set the substitution method.
   * @param substitutionMethod label of substitution method
   */
  public void setSubstitutionMethod(String substitutionMethod) {
    this.substitutionMethod = substitutionMethod;
  }

  /**
   * Returns the theory employed to calculate the equivalent strain.
   * @return the theory used to calculate the equivalent strain
   */
  public String getType() {
    return type;
  }
  
  /**
   * Set the theory employed to calculate the equivalent strain.
   * @param the name of the theory used to calculate the equivalent strain
   */
  public void setType(String type) {
    this.type = type;
  }

  /**
   * Returns the factor criteria used when the StrainEnergy substitution method is employed.
   * @return the factor criteria
   */
  public double getFactorCriteria() {
    return factorCriteria;
  }

  /**
   * Set the factor criteria used when the StrainEnergy substitution method is employed.
   * @param factorCriteria factor criteria
   */
  public void setFactorCriteria(double factorCriteria) {
    this.factorCriteria = factorCriteria;
  }

  /**
   * Returns the threshold value used when the EquivalentStrain substitution method is employed.
   * @return the threshold value
   */
  public double getThresholdValue() {
    return thresholdValue;
  }
  
  /**
   * Set the threshold value used when the EquivalentStrain substitution method is employed.
   * @param thresholdValue threshold value
   */
  public void setThresholdValue(double thresholdValue) {
    this.thresholdValue = thresholdValue;
  }

  /**
   * Returns if the meshfree area will be refined.
   * @return a boolean
   */
  public boolean isRefineMeshfreeArea() {
    return refineMeshfreeArea;
  }

  /**
   * Set if the meshfree area will be refined.
   * @param refine a boolean
   */
  public void setRefineMeshfreeArea(boolean refine) {
    this.refineMeshfreeArea = refine;
  }

  /**
   * Returns the number of refinements.
   * @return number of refinements
   */
  public int getNumberOfRefinements() {
    return numberOfRefinements;
  }
  
  /**
   * Set the number of refinements.
   * @param numberOfRefinements number of refinements
   */
  public void setNumberOfRefinements(int numberOfRefinements) {
    this.numberOfRefinements = numberOfRefinements;
  }

  /**
   * Returns the maximum number of refinements allowed.
   * @return maximum number of refinements
   */
  public int getMaxNumberOfRefinements() {
    return maxNumberOfRefinements;
  }

  /**
   * Set the maximum number of refinements allowed.
   * @param numberOfRefinements number of refinements
   */
  public void setMaxNumberOfRefinements(int maxNumberOfRefinements) {
    this.maxNumberOfRefinements = maxNumberOfRefinements;
  }

  /**
   * Returns the scale factor used to modify the size of the substitution area.
   * @return scale factor
   */
  public double getScale() {
    return scale;
  }
  
  /**
   * Set the scale factor used to modify the size of the substitution area.
   * @param scale
   */
  public void setScale(double scale) {
    this.scale = scale;
  }

  /**
   * Returns the factor used to calculate the value considered critical for performing the refinements.
   * @return factor used in critical value
   */
  public double getFactorCriticalValue() {
    return factorCriticalValue;
  }

  /**
   * Set the factor used to calculate the value considered critical for carrying out the refinements.
   * @param factorCriticalValue factor used in critical value
   */
  public void setFactorCriticalValue(double factorCriticalValue) {
    this.factorCriticalValue = factorCriticalValue;
  }

  /**
   * Get the strategy used to transfer the internal variables.
   * @return name of strategy
   */
  public String getVariableTransferStrategy() {
    return variableTransferStrategy;
  }
  
  /**
   * Set the strategy to be used to transfer the internal variables.
   * @param variableTransferStrategy name of strategy
   */
  public void setVariableTransferStrategy(String variableTransferStrategy) {
    this.variableTransferStrategy = variableTransferStrategy;
  }

  /**
   * Returns the number of monomials used to extrapolate the internal variables using the least square approach.
   * @return number of monomials
   */
  public int getNumberOfMonomials() {
    return numberOfMonomials;
  }

  /**
   * Set the number of monomials used to extrapolate the internal variables using the least square approach.
   * @param numberOfMonomials number of monomials
   */
  public void setNumberOfMonomials(int numberOfMonomials) {
    this.numberOfMonomials = numberOfMonomials;
  }

  /**
   * Sets the option to convert integration points to new nodes during the substitution process.
   * @param convertIntegrationPoint a boolean informing the option
   */
  public void setConvertIntegrationPoint(boolean convertIntegrationPoint) {
    this.convertIntegrationPoint = convertIntegrationPoint;
  }
  
  /**
   * Returns the shape used in the substitution area.
   * @return substitution area label
   */
  public String getShapeOfSubstitutionArea() {
    return shapeOfSubstitutionArea;
  }

  /**
   * Set the shape used in the substitution area.
   * @param shapeOfSubstitutionArea substitution area label
   */
  public void setShapeOfSubstitutionArea(String shapeOfSubstitutionArea) {
    this.shapeOfSubstitutionArea = shapeOfSubstitutionArea;
  }

  public int getLevelOfRefinement() {
    return levelOfRefinement;
  }

  public void setLevelOfRefinement(int levelOfRefinement) {
    this.levelOfRefinement = levelOfRefinement;
  }
  
  /**
   * Get the method used to refinement of the meshfree area.
   * @return name of method
   */
  public String getRefinementMethod() {
    return refinementMethod;
  }

  /**
   * Set the method to be used to refinement of the meshfree area.
   * @param refinementMethod name of method
   */
  public void setRefinementMethod(String refinementMethod) {
    this.refinementMethod = refinementMethod;
  }
  
  /**
   * Returns the factor decay rate used to calculate the value considered critical for performing the refinements.
   * @return factor used in the decay rate of the factorCriticalValue
   */
  public double getFactorDecayRate() {
    return factorDecayRate;
  }

  /**
   * Set the factor decay rate used to calculate the value considered critical for carrying out the refinements.
   * @param factorDecayRate used in the decay rate of the factorCriticalValue
   */
  public void setFactorDecayRate(double factorDecayRate) {
    this.factorDecayRate = factorDecayRate;
  }
  
  /**
   * Returns the ratio l0/h.
   * @return ratiol0h
   */
  public int getRatiol0h() {
    return ratiol0h;
  }

  /**
   * Set the ratio l0/h.
   * @param ratiol0h
   */
  public void setRatiol0h(int ratiol0h) {
    this.ratiol0h = ratiol0h;
  }
  
  // O método update que funcionava para phase field
  //@SuppressWarnings("deprecation")
  //@Override
  public void updateAntigo() throws Exception {
    this.setChanged();
    this.hasChanged();
    this.notifyObservers(this);
    this.substitutionRealized = false;
    this.refined = false;

    //Update the integration domains
    ListIterator<IntegrationDomain> intDomains = this.getIntegrationDomains().listIterator();
    while (intDomains.hasNext()) {
      IntegrationDomain intDomain = intDomains.next();
      ((SmoothingDomain) intDomain).update();
    }

    ListIterator<Element> elements = this.getElementsList().listIterator();
    while (elements.hasNext()) {
      Element elm = elements.next();
      elm.update();
    }
    
    if (this.isAdaptive) {
      
      HashSet<Element> sLElementList = new HashSet<>();
      
      if (this.substitutionMethod.equals("AcousticTensor")) {
        this.getLocalizationDataManager().compute();
        sLElementList = this.getLocalizationDataManager().getElementList();
      } else if (this.substitutionMethod.equals("StrainEnergy")) {
        sLElementList = this.averageStrainEnergyCriteria(false); 
      } else if (this.substitutionMethod.equals("EquivalentStrain")) {
        sLElementList = this.equivalentStrainCriteria(false);
      } else if (this.substitutionMethod.equals("PhaseFieldCritical")) {
        sLElementList = this.criticalPhaseFieldCriteria(false);
      }
      
      if (!sLElementList.isEmpty()) {

        System.out.println("#####################################################################################");
        System.out.println("Substituição FEM -> MESHFREE");
        System.out.println("#####################################################################################");
        
        this.substitutionRealized = true;
        
        this.numberOfRefinements = 0;

        if (this.shapeOfSubstitutionArea.equals("Square")) {
          this.elementList = this.getElementListBySquare(sLElementList);
        } else if (this.shapeOfSubstitutionArea.equals("Circle")) {
          this.elementList = this.getElementListByCircle(sLElementList);
        }

        // extrapolate the internal variables to nodes of the element list.
        this.extrapolateInternalVariablesToNodesOld(this.extrapolateNodesList);   
        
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
        this.setInternalVariablesToMeshfreeDomainsOld();
        
        // update the recurrence number of the nodes.
        this.updateRecurrenceNumber();
        
        // update the meshfree nodes list.
        this.updateMeshfreeNodesList();
        
        // update outer domain edges boundary list
        this.outerDomainEdgeBoundaryList.clear();
        this.updateMeshfreeBoundaryRegions(this.coupledMeshfreeFemModification.getEdgeBoundary());
        
        // clear the fem element list substituted by meshfree.
        if (this.substitutionMethod.equals("AcousticTensor")) {
          this.getLocalizationDataManager().getElementList().clear();
        }
      } 
      
      // this code is responsible to perform the refinement process.
      else if (!this.getDomainTopologies().isEmpty() && this.numberOfRefinements < maxNumberOfRefinements && this.refineMeshfreeArea) {
//        // auxiliary
//        boolean wasRefined = false;
        
        // update extrapolate nodes list
        this.updateExtrapolateNodesList(this.meshfreeNodesList);        
        
        // extrapolate the internal variables to nodes
        this.extrapolateInternalVariablesToNodesOld(this.extrapolateNodesList);

        // scrolls through the list of topological domains.
        IHashMap<String, List<Face>> faceMap = new IHashMap<String, List<Face>>();
        Set<String> keyList = this.getDomainTopologies().keySet();
        Iterator<String> keyListIterator = keyList.iterator();
        while (keyListIterator.hasNext()) {
          String key = (String) keyListIterator.next();
          
          // find the faces (background cells) that meet the requirements for refinement
//          List<Face> faceList = this.findCriticalFaces(this.getDomainTopologies().get(key).getFacesList());
          //List<Face> faceList = this.equivalentStrainCriteria(this.getDomainTopologies().get(key).getFacesList());
          
          List<Face> faceList = new ArrayList<>();
          if (this.getGlobalAnalysisModel() instanceof PhaseFieldStaggeredAnalysisModel) {
            //faceList = this.phaseFieldCriteria(this.getDomainTopologies().get(key).getFacesList());
            faceList = this.averageParameterCriteria(this.getDomainTopologies().get(key).getFacesList());
          } else {
            faceList = this.equivalentStrainCriteria(this.getDomainTopologies().get(key).getFacesList(),false);
          }
          
          // remove from the list the faces that was refined
          this.updateFaceList(faceList);
          
          // add the face list to the map
          if (!faceList.isEmpty()) {
            faceMap.put(key, faceList);
          }
        }
        
        if (!faceMap.isEmpty()) {
          
          // update extrapolate nodes list
          //this.updateExtrapolateNodesList(this.meshfreeNodesList);        
          
          // extrapolate the internal variables to nodes
          //this.extrapolateInternalVariablesToNodesByLeastSquares(this.extrapolateNodesList);
          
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

          // initializes the integration domains
          this.initIntegrationDomains();
          
          // initializes the support domains of the model at each integration point, and find their support nodes
          this.initSupportDomains();
          
          // evaluates the shape functions at each integration points.
          this.computeShapeFunctions();
            
          // set the internal variables to meshfree domain
          this.setInternalVariablesToMeshfreeDomainsOld();
          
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
   * Extrapolate the internal variables to nodes of the model using the least squares approach.
   */
  private void extrapolateInternalVariablesToNodesOld(HashSet<Node> nodesList) {
    // go through the node list
    Iterator<Node> nodesIterator = nodesList.iterator();
    //this.dgList.clear();          
    while (nodesIterator.hasNext()) {
      HashSet<Degeneration> degenerationHSList = new HashSet<Degeneration>();
      Node node = nodesIterator.next();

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
      
      // add the meshfree's degenerations to the list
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
          this.dgList.addAll(degenerationHSList);
        }
      }
      
      ArrayList<Degeneration> degenerationList = new ArrayList<>(degenerationHSList);
          
      // extrapolate to node
      if (degenerationList.size() > 2) {
        if (this.variableTransferStrategy.equals("SPR")) {
          //this.leastSquaresInternalVariables(node, degenerationList, Node.PREVIOUS_VARIABLE);
          this.leastSquaresInternalVariables(node, degenerationList, Node.CONSTITUTIVE_VARIABLE);
        } else if (this.variableTransferStrategy.equals("Average")) {
          boolean isFirst = true;
          //HashMap<Object, Object> meshfreePreviousVariables = new HashMap<>();
          HashMap<Object, Object> meshfreeConstitutiveVariables = new HashMap<>();
          int numberOfAdjacentsElements = degenerationList.size();
          for (Degeneration dg : degenerationList) {
            //HashMap<Object, Object> nodePreviousVariables = dg.getRepresentation().getPreviousVariables();
            HashMap<Object, Object> nodeConstitutiveVariables = dg.getRepresentation().getConstitutiveVariables();
            //this.averageInternalVariables(meshfreePreviousVariables, nodePreviousVariables, numberOfAdjacentsElements, isFirst);
            this.averageInternalVariables(meshfreeConstitutiveVariables, nodeConstitutiveVariables, numberOfAdjacentsElements, isFirst);
            isFirst = false;
          }
          //node.setNodeValues(Node.PREVIOUS_VARIABLE, meshfreePreviousVariables);                                  
          node.setNodeValues(Node.CONSTITUTIVE_VARIABLE, meshfreeConstitutiveVariables);
        }       
      } else if (degenerationList.size() == 2) {
        //HashMap<Object, Object> meshfreePreviousVariables = new HashMap<>();
        HashMap<Object, Object> meshfreeConstitutiveVariables = new HashMap<>();
        boolean isFirst = true;
        for (Degeneration dg : degenerationList) {
          //HashMap<Object, Object> nodePreviousVariables = dg.getRepresentation().getPreviousVariables();
          HashMap<Object, Object> nodeConstitutiveVariables = dg.getRepresentation().getConstitutiveVariables();
          //this.averageInternalVariables(meshfreePreviousVariables, nodePreviousVariables, 2, isFirst);
          this.averageInternalVariables(meshfreeConstitutiveVariables, nodeConstitutiveVariables, 2, isFirst);
          isFirst = false;
        }
        //node.setNodeValues(Node.PREVIOUS_VARIABLE, meshfreePreviousVariables);
        node.setNodeValues(Node.CONSTITUTIVE_VARIABLE, meshfreeConstitutiveVariables);
      } else {
        //node.setNodeValues(Node.PREVIOUS_VARIABLE, degenerationList.get(0).getRepresentation().getPreviousVariables());
        node.setNodeValues(Node.CONSTITUTIVE_VARIABLE, degenerationList.get(0).getRepresentation().getConstitutiveVariables());
      }
    }
  }
  
  /**
   * Set the internal variables to meshfree domains.
   */
  @SuppressWarnings("unchecked")
  private void setInternalVariablesToMeshfreeDomainsOld() {
    boolean isOld = false;
    if (this.getIntegrationDomainStrategy() instanceof CsPimTriangular2dStrategy) {
      for (IntegrationDomain intDomain : this.getIntegrationDomains()) {
        Face face = ((CellBasedSmoothingDomain) intDomain).getFace();
        
        //if (!dgList.isEmpty()) {
          //isOld = this.returnInternalVariables(intDomain);
        //}
           
        if (!isOld) {
          //HashMap<Object, Object> meshfreePreviousVariables = new HashMap<Object, Object>();
          HashMap<Object, Object> meshfreeConstitutiveVariables = new HashMap<Object, Object>();
          
          double numberOfNodes = face.getVertices().size();
          boolean isFirst = true;
          for (Vertex vertex : face.getVertices()) {
            Node node = this.getNode(vertex.getId());
            //HashMap<Object, Object> nodePreviousVariables = (HashMap<Object, Object>) node.getNodeValues().get(Node.PREVIOUS_VARIABLE);
            HashMap<Object, Object> nodeConstitutiveVariables = (HashMap<Object, Object>) node.getNodeValues().get(Node.CONSTITUTIVE_VARIABLE);
            //this.averageInternalVariables(meshfreePreviousVariables, nodePreviousVariables, numberOfNodes, isFirst);
            this.averageInternalVariables(meshfreeConstitutiveVariables, nodeConstitutiveVariables, numberOfNodes, isFirst);
            isFirst = false;
          }
          
          ((CellBasedSmoothingDomain) intDomain).getDg().getRepresentation().setConstitutiveVariables(meshfreeConstitutiveVariables);
          //((CellBasedSmoothingDomain) intDomain).getDg().getRepresentation().setMappedConstitutiveVariables(meshfreeConstitutiveVariables);
//****          ((CellBasedSmoothingDomain) intDomain).getDg().getRepresentation().setPreviousVariables(meshfreePreviousVariables);
        }
      }   
    } else if (this.getIntegrationDomainStrategy() instanceof EsPim2dStrategy) {
      for (IntegrationDomain intDomain : this.getIntegrationDomains()) {
        Edge edge = ((EdgeBasedSmoothingDomain) intDomain).getEdge();

    //if (!dgList.isEmpty()) {
          //isOld = this.returnInternalVariables(intDomain);
       // }
           
        if (!isOld) {
          //HashMap<Object, Object> meshfreePreviousVariables = new HashMap<Object, Object>();
          HashMap<Object, Object> meshfreeConstitutiveVariables = new HashMap<Object, Object>();
          
          Node nodeStart = this.getNode(edge.getVStart().getId());
          //HashMap<Object, Object> nodePreviousVariablesStart = (HashMap<Object, Object>) nodeStart.getNodeValues().get(Node.PREVIOUS_VARIABLE);
          HashMap<Object, Object> nodeConstitutiveVariablesStart = (HashMap<Object, Object>) nodeStart.getNodeValues().get(Node.CONSTITUTIVE_VARIABLE);
          //this.averageInternalVariables(meshfreePreviousVariables, nodePreviousVariablesStart, 2, true);
          this.averageInternalVariables(meshfreeConstitutiveVariables, nodeConstitutiveVariablesStart, 2, true);
          
          Node nodeEnd = this.getNode(edge.getVEnd().getId());
          //HashMap<Object, Object> nodePreviousVariablesEnd = (HashMap<Object, Object>) nodeEnd.getNodeValues().get(Node.PREVIOUS_VARIABLE);
          HashMap<Object, Object> nodeConstitutiveVariablesEnd = (HashMap<Object, Object>) nodeEnd.getNodeValues().get(Node.CONSTITUTIVE_VARIABLE);
          //this.averageInternalVariables(meshfreePreviousVariables, nodePreviousVariablesEnd, 2, false);
          this.averageInternalVariables(meshfreeConstitutiveVariables, nodeConstitutiveVariablesEnd, 2, false);
          
          ((EdgeBasedSmoothingDomain) intDomain).getDg().getRepresentation().setConstitutiveVariables(meshfreeConstitutiveVariables);
          //((EdgeBasedSmoothingDomain) intDomain).getDg().getRepresentation().setMappedConstitutiveVariables(meshfreeConstitutiveVariables);
//*****          ((EdgeBasedSmoothingDomain) intDomain).getDg().getRepresentation().setPreviousVariables(meshfreePreviousVariables);
        }
      }
    } else if (this.getIntegrationDomainStrategy() instanceof NsPim2dStrategy) {
      for (IntegrationDomain intDomain : this.getIntegrationDomains()) {

        //if (!dgList.isEmpty()) {
          //isOld = this.returnInternalVariables(intDomain);
        //}
           
       // if (!isOld) {
          
                                          
                                      
          MeshfreeNode node = ((NodeBasedSmoothingDomain) intDomain).getNode();
          ((NodeBasedSmoothingDomain) intDomain).getDg().getRepresentation().setConstitutiveVariables((HashMap<Object, Object>) node.getNodeValues().get(Node.CONSTITUTIVE_VARIABLE));
          //((NodeBasedSmoothingDomain) intDomain).getDg().getRepresentation().setMappedConstitutiveVariables((HashMap<Object, Object>) node.getNodeValues().get(Node.CONSTITUTIVE_VARIABLE));
//*****          ((NodeBasedSmoothingDomain) intDomain).getDg().getRepresentation().setPreviousVariables((HashMap<Object, Object>) node.getNodeValues().get(Node.PREVIOUS_VARIABLE));
                                                                                           
       // }
      }
    }
  }
  
  /**
   * The method reduces the integration order to one integration point
   * @param e element
   */
  private void reduceIntegrationOrderToOne(Element e) {
    int numIPs = e.getDegenerations().size();
    if( numIPs > 1) {
      HashMap<Object, Object> newConstitutiveVariables = new HashMap<>();
      HashMap<Object, Object> newPreviousVariables = new HashMap<>();
      boolean isFirst = true;
      int aux = 0;
      for (int i = 0; i < numIPs; i++) {
      Degeneration dg = e.getDegenerations().get(aux);
            HashMap<Object, Object> oldConstitutiveVariables = dg.getRepresentation().getConstitutiveVariables();
            HashMap<Object, Object> oldPreviousVariables = dg.getRepresentation().getPreviousVariables();
            this.averageInternalVariables(newConstitutiveVariables, oldConstitutiveVariables, numIPs, isFirst);
            this.averageInternalVariables(newPreviousVariables, oldPreviousVariables, numIPs, isFirst);
            if (!isFirst) {
              // delete unused degenerations
        e.getDegenerations().remove(dg);
        aux--;
      }
            isFirst = false;
            aux++;
          }
      
      // set new constitutive and previous variables
      e.getDegenerations().get(0).getRepresentation().setConstitutiveVariables(newConstitutiveVariables);
      e.getDegenerations().get(0).getRepresentation().setPreviousVariables(newPreviousVariables);

      // change the integration order
      int[] newIntegrationOrder = {1,0,0};
      ((ParametricElement) e).setIntegrationOrder(newIntegrationOrder);
      
      INaturalCoords inc = new INaturalCoords();
      inc.setCsi1(0.3333333333);
      inc.setCsi2(0.3333333333);

      IVector cpc = e.getCartesianPointCoords(inc.toDouble());

      // set new natural and cartesian coordinates of the integration point
      e.getDegenerations().get(0).getRepresentation().setNaturalcoords(inc);
      e.getDegenerations().get(0).getRepresentation().setCartesianCoords(new IPoint3d(cpc));
    }
  }
  
}
