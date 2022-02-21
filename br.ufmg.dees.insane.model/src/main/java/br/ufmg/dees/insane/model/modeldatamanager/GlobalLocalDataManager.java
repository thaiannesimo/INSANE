package br.ufmg.dees.insane.model.modeldatamanager;

import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.GlobalLocalDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationLeukart;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationLeukartSimo;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationLeukartVree;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationMicropolar;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationMicrostretch;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationOzbolt;
import br.ufmg.dees.insane.materialmedia.degeneration.PlaneShellThickness;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.materialmedia.degeneration.Thickness;
import br.ufmg.dees.insane.materialmedia.degeneration.UnifiedMicroplaneDegeneration;
import br.ufmg.dees.insane.materialmedia.materialpoint.MaterialPoint;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;
import java.util.LinkedList;

/**
 * This class manages all the model-type data (nodes, elements, degenerations
 * etc.) of the so called Global-Local analysis. It is responsible for storing
 * the models data and for performing the communication between these different
 * numerical models, a global one and a local one (or more) as a general rule.
 * 
 * @author Humberto Monteiro
 */
public class GlobalLocalDataManager extends ModelDataManager {

  // # BEGIN ATTRIBUTES #
  /** The global model of a Global-Local analysis. */
  private Model globalModel;

  /** A list of local models of a Global-Local analysis. */
  private ArrayList<Model> localModelsList;

  /** A list of global elements corresponding to the local domain. */
  private ArrayList<Element> localDomain;

  /**
   * A list of global elements corresponding to the boundary of the local
   * domain.
   */
  private ArrayList<Element> boundaryElements = new ArrayList<Element>();

  private ArrayList<Element> boundaryElements2 = new ArrayList<Element>();

  /**
   * A list of global elements corresponding to the enrichment zone in the
   * global problem.
   */
  private ArrayList<Element> enrichmentZoneElements = new ArrayList<Element>();

  private double globalProblemEstError;

  private double cloudError;

  /** The global model of a Global-Local analysis. */
  private Model dualGlobalModel = new GFemModel();
  
  /** The global model of a Global-Local analysis. */
  private Model dualLocalModel = new GFemModel();

  // # END ATTRIBUTES #

  // # BEGIN CONSTRUCTOS #
  /** Default constructor. */
  public GlobalLocalDataManager() {

  }

  /** A Global-Local Data Manager constructor. */
  public GlobalLocalDataManager(Model globalModel, Model localModel) {
    this.globalModel = globalModel;
    this.localModelsList.add(localModel);
  }

  /** A Global-Local Data Manager constructor. */
  public GlobalLocalDataManager(Model globalModel, ArrayList<Model> localModels) {
    this.globalModel = globalModel;
    this.localModelsList = localModels;
  }
  // # END CONSTRUCTOS #

  // # BEGIN DATA MANAGEMENT METHODS #
  @Override
  public void init() {
    // TODO Auto-generated method stub

  }

  /**
   * Returns the integration points (degenerations) of a given model.
   * 
   * @author Humberto Monteiro
   * @param model A model.
   * @return A list with the degenerations.
   */
  public ArrayList<Degeneration> getIntegrationPointsFromModel(Model model) {
    ArrayList<Degeneration> degenerations = new ArrayList<Degeneration>();
    for (Element element : model.getElementsList()) {
      for (Degeneration degeneration : element.getDegenerations()) {
        degenerations.add(degeneration);
      }
    }
    return degenerations;
  }

  /**
   * Given a model and a node, returns the node cloud (all the elements that
   * contain this node).
   * 
   * @author Humberto Monteiro
   * @param node Some node.
   * @param model A model.
   * @return A list with the cloud elements.
   */
  public ArrayList<Element> getNodeCloud(Node node, Model model) {
    ArrayList<Element> cloud = new ArrayList<Element>();
    for (Element element : model.getElementsList()) {
      for (ElementNode elementNode : element.getIncidence()) {
        // Comparing the node coordinates instead of the labels
        IPoint3d nodeCoords = elementNode.getNode().getPoint();
        if (node.getPoint().equals(nodeCoords)) {
          cloud.add(element);
        }
      }
    }
    return cloud;
  }

  /**
   * Returns a Half Edge Data Structure (HEDS) of a model. This HEDS can be used
   * to perform geometric operations more easily. For example: get the boundary
   * of the domain.
   * <p>
   * *NOTE*: Works for FEM based Insane models. The filling of the HEDS here
   * might fail for other models (not sure).
   * 
   * @author Humberto Monteiro
   * @return A Half Edge Data Structure of the inputed model.
   */
  public HalfEdgeDataStructure getModelHalfEdgeDataStructure(Model model) {
    HalfEdgeDataStructure heds = new HalfEdgeDataStructure();
    // Fill vertices list
    int numNodes = model.getNodesList().size();
    for (int i = 0; i < numNodes; i++) {
      String id = model.getNodesList().get(i).getLabel();
      double[] coordsVector = model.getNodesList().get(i).getCoords();
      IPoint3d coordsIpoint = new IPoint3d(coordsVector);
      Vertex vertex = new Vertex(id, coordsIpoint);
      heds.getVerticesList().add(i, vertex);
    }

    // Fill edge, loop and face lists
    int numElem = model.getElementsList().size();
    for (int i = 0; i < numElem; i++) {
      LinkedList<Vertex> vertices = new LinkedList<Vertex>();
      ArrayList<ElementNode> incidence = model.getElementsList().get(i).getIncidence();

      for (int j = 0; j < incidence.size(); j++) {

        // Vertex vertex =
        // heds.getVerticesList().get(Integer.parseInt(incidence.get(j).getNode().getLabel())
        // - 1);

        Vertex vertex = heds.getVertex(incidence.get(j).getLabel());
        vertices.add(vertex);
      }
      heds.fillHalfEdgeDataStructureFromFace(vertices, Integer.toString(i + 1));
    }

    return heds;
  }

  /**
   * Returns the boundary edges of a model.
   * 
   * @author Humberto Monteiro
   * @return A list with the boundary edges of the inputed model.
   */
  public ArrayList<Edge> getModelBoundaryEdges(Model model) {
    HalfEdgeDataStructure heds = getModelHalfEdgeDataStructure(model);
    ArrayList<Edge> boundaryEdges = heds.getBoundaryEdges();
    return boundaryEdges;
  }

  /**
   * Returns a Half Edge Data Structure of the global model, which can be used
   * in some geometric operations, e.g., get the boundary of the domain. Returns
   * the boundary vertices of a inputed model.
   * 
   * @author Humberto Monteiro
   * @return A list with the boundary vertices of the model.
   */
  public ArrayList<Vertex> getModelBoundaryVertices(Model model) {
    HalfEdgeDataStructure heds = getModelHalfEdgeDataStructure(model);
    ArrayList<Edge> boundaryEdges = heds.getBoundaryEdges();
    ArrayList<Vertex> boundaryVertices = new ArrayList<>(heds.getVerticesList(boundaryEdges));
    return boundaryVertices;
  }

  /**
   * Returns a Half Edge Data Structure of the global model, which can be used
   * in some geometric operations, e.g., get the boundary of the domain.
   * 
   * @author Humberto Monteiro
   * @return A Half Edge Data Structure of the global model.
   */
  public HalfEdgeDataStructure getGlobalModelHalfEdgeDataStructure() {
    HalfEdgeDataStructure hedsGlobal = getModelHalfEdgeDataStructure(globalModel);
    return hedsGlobal;
  }

  /**
   * Returns the boundary edges of the global model.
   * 
   * @author Humberto Monteiro
   * @return A list with the boundary edges of the global model.
   */
  public ArrayList<Edge> getGlobalModelBoundaryEdges() {
    HalfEdgeDataStructure hedsGlobal = getGlobalModelHalfEdgeDataStructure();

    ArrayList<Edge> boundaryEdges = hedsGlobal.getBoundaryEdges();
    return boundaryEdges;
  }

  /**
   * Returns the boundary vertices of the global model.
   * 
   * @author Humberto Monteiro
   * @return A list with the boundary vertices of the global model.
   */
  public ArrayList<Vertex> getGlobalModelBoundaryVertices() {
    HalfEdgeDataStructure hedsGlobal = getGlobalModelHalfEdgeDataStructure();
    ArrayList<Edge> boundaryEdges = hedsGlobal.getBoundaryEdges();
    ArrayList<Vertex> boundaryVertices = new ArrayList<>(hedsGlobal.getVerticesList(boundaryEdges));
    return boundaryVertices;
  }

  /**
   * Returns the Half Edge Data Structures of all the local models. They can be
   * used in some geometric operations, e.g. getting the boundary of the local
   * problems.
   * 
   * @author Humberto Monteiro
   * @return A list with Half Edge Data Structures of all the local model.
   */
  public ArrayList<HalfEdgeDataStructure> getAllLocalModelsHalfEdgeDataStructures() {
    ArrayList<HalfEdgeDataStructure> hedsLocalList = new ArrayList<HalfEdgeDataStructure>();
    for (Model localModel : localModelsList) {
      HalfEdgeDataStructure hedsLocal = getModelHalfEdgeDataStructure(localModel);
      hedsLocalList.add(hedsLocal);
    }
    return hedsLocalList;
  }

  /**
   * Returns the boundary of all the local models.
   * 
   * @author Humberto Monteiro
   * @return A list with the boundary of every local model.
   */
  public ArrayList<ArrayList<Edge>> getAllLocalModelsBoundaryEdges() {
    ArrayList<HalfEdgeDataStructure> hedsLocalList = getAllLocalModelsHalfEdgeDataStructures();
    ArrayList<ArrayList<Edge>> boundaryEdgesList = new ArrayList<ArrayList<Edge>>();
    for (HalfEdgeDataStructure hedsLocal : hedsLocalList) {
      ArrayList<Edge> boundaryEdges = hedsLocal.getBoundaryEdges();
      boundaryEdgesList.add(boundaryEdges);
    }
    return boundaryEdgesList;
  }

  /**
   * Returns the boundary vertices of all the local models.
   * 
   * @author Humberto Monteiro
   * @return A list with the boundary vertices of every local model.
   */
  public ArrayList<ArrayList<Vertex>> getAllLocalModelsBoundaryVertices() {
    ArrayList<HalfEdgeDataStructure> hedsLocalList = getAllLocalModelsHalfEdgeDataStructures();
    ArrayList<ArrayList<Vertex>> boundaryVerticesList = new ArrayList<ArrayList<Vertex>>();
    for (HalfEdgeDataStructure hedsLocal : hedsLocalList) {
      ArrayList<Edge> boundaryEdges = hedsLocal.getBoundaryEdges();
      ArrayList<Vertex> boundaryVertices = new ArrayList<>(hedsLocal.getVerticesList(boundaryEdges));
      boundaryVerticesList.add(boundaryVertices);
    }
    return boundaryVerticesList;
  }

  /**
   * Returns all the global nodes.
   * 
   * @author Humberto Monteiro
   * @return A list with all the global model nodes.
   */
  public ArrayList<Node> getAllGlobalNodes() {
    return this.globalModel.getNodesList();
  }

  /**
   * Returns all the global elements.
   * 
   * @author Humberto Monteiro
   * @return A list with all the global model elements.
   */
  public ArrayList<Element> getAllGlobalElements() {
    return this.globalModel.getElementsList();
  }

  /**
   * Returns all the local elements.
   * 
   * @author Humberto Monteiro
   * @return A list with all the local elements.
   */
  public ArrayList<Element> getAllLocalElements() {
    ArrayList<Element> localElements = new ArrayList<Element>();
    for (Model localModel : this.localModelsList) {
      for (Element element : localModel.getElementsList()) {
        localElements.add(element);
      }
    }
    return localElements;
  }

  /**
   * Returns all the integration points (degenerations) of a model.
   * 
   * @author Humberto Monteiro
   * @param model A model.
   * @return A list with all the degenerations of the inputed model.
   */
  public ArrayList<Degeneration> getModelIntegrationPoints(Model model) {
    ArrayList<Degeneration> degenerations = new ArrayList<Degeneration>();
    for (Element element : model.getElementsList()) {
      for (Degeneration degeneration : element.getDegenerations()) {
        degenerations.add(degeneration);
      }
    }
    return degenerations;
  }

  /**
   * Returns all the integration points (degenerations) of the global model.
   * 
   * @author Humberto Monteiro
   * @return A list with all the global model degenerations.
   */
  public ArrayList<Degeneration> getGlobalIntegrationPoints() {
    ArrayList<Degeneration> globalDegenerations = new ArrayList<Degeneration>();
    for (Element element : this.globalModel.getElementsList()) {
      for (Degeneration degeneration : element.getDegenerations()) {
        globalDegenerations.add(degeneration);
      }
    }
    return globalDegenerations;
  }

  /**
   * Returns all the integration points (degenerations) of the local models.
   * 
   * @author Humberto Monteiro
   * @return A list with all local degenerations.
   */
  public ArrayList<Degeneration> getAllLocalIntegrationPoints() {
    ArrayList<Degeneration> localDegenerations = new ArrayList<Degeneration>();
    for (Model model : this.localModelsList) {
      for (Element element : model.getElementsList()) {
        for (Degeneration degeneration : element.getDegenerations()) {
          localDegenerations.add(degeneration);
        }
      }
    }
    return localDegenerations;
  }

  // "UNNECESSARY METHOD" - HM
  /**
   * Returns the cloud of some global node (all the elements that contain this
   * node).
   * 
   * @author Humberto Monteiro
   * @param globalNode A global node.
   * @return The nodal cloud (a list of elements).
   */
  public ArrayList<Element> getGlobalNodeCloud(Node globalNode) {
    ArrayList<Element> cloud = new ArrayList<Element>();
    for (Element element : this.globalModel.getElementsList()) {
      for (ElementNode elementNode : element.getIncidence()) {
        // Comparing only node labels; it would be better comparing the entire
        // object
        if (elementNode.getNode().getLabel().equals(globalNode.getLabel())) {
          cloud.add(element);
        }
      }
    }
    return cloud;
  }

  /**
   * Returns a list with all the global nodes enriched by Global Local
   * Enrichment, i.e, which have a local model associated.
   * 
   * @author Humberto Monteiro
   * @return A list with all the global nodes enriched by the solution of a
   *         local problem.
   */
  public ArrayList<Node> getEnrichedGlobalNodes() {
    ArrayList<Node> enrichedNodes = new ArrayList<Node>();
    for (Node node : this.globalModel.getNodesList()) {
      // Considering that the 'key' has been set when the nodal local model had
      // been
      // created
      if (node.getNodeValues().get(Node.MY_LOCAL_MODEL) != null) {
        enrichedNodes.add(node);
      }
    }
    return enrichedNodes;
  }

  /**
   * States whether a global node is in any local domain.
   * 
   * @author Humberto Monteiro
   * @param globalNode A global node.
   * @return <code>true</code> if it is or <code>false</code> otherwise.
   */
  public boolean isGlobalNodeInAnyLocalModel(Node globalNode) {
    ArrayList<ArrayList<Edge>> allLocalBoundEdges = getAllLocalModelsBoundaryEdges();
    for (ArrayList<Edge> localBoundary : allLocalBoundEdges) {
      // 'Inside' the edges or 'On' an edge.
      // boolean itIs =
      // ComputationalGeometry.isPointInOrOnPolygonByRayCast(localBoundary,
      // globalNode.getPoint());
      if (ComputationalGeometry.isPointInOrOnPolygonByRayCast(localBoundary, globalNode.getPoint())) {
        return true;
      }
    }
    return false;
  }

  /**
   * States whether a global node is in the inputed local domain.
   * 
   * @author Humberto Monteiro
   * @param globalNode A global node.
   * @param localModel A local model.
   * @return <code>true</code> if it is or <code>false</code> otherwise.
   */
  public boolean isGlobalNodeInLocalModel(Node globalNode, Model localModel) {
    ArrayList<Edge> localBoundary = getGlobalModelBoundaryEdges();
    // boolean itIs =
    // ComputationalGeometry.isPointInOrOnPolygonByRayCast(localBoundary,
    // globalNode.getPoint());
    if (ComputationalGeometry.isPointInOrOnPolygonByRayCast(localBoundary, globalNode.getPoint())) {
      return true;
    }
    return false;
  }

  /**
   * Returns the local model of a enriched global node.
   * 
   * @author Humberto Monteiro
   * @param globalNode A enriched global node.
   * @return The local model associated to the globalNode
   */
  public Model getLocalModelOfGlobalNode(Node globalNode) {
    // "I'm considering that (in the generic case) the local problem
    // will be generated outside the scope of the Data Manager and its
    // reference will be set inside the NodeValues map" - HM
    return (Model) globalNode.getNodeValues().get(Node.MY_LOCAL_MODEL);
  }

  /**
   * Returns the global elements in which a local node falls when mapped to the
   * global model.
   * <p>
   * The node could potentially be 'inside' an element or 'on' the perimeter.
   * So, it could be related to just one element, or more than one.
   * 
   * @author Humberto Monteiro
   * @param localNode A local node.
   * @return The global elements associated to the local node.
   */
  public ArrayList<Element> getGlobalElementsOfLocalNode(Node localNode) {
    ArrayList<Element> allGlobalElements = getAllGlobalElements();
    ArrayList<Element> globalElements = new ArrayList<Element>();
    for (Element element : allGlobalElements) {
      ArrayList<IPoint3d> vertices = element.getVertices2();
      if (ComputationalGeometry.isPointInOrOnPolygonByRayCast2(vertices, localNode.getPoint())) {
        globalElements.add(element);
      }
    }
    return globalElements;
  }

  /**
   * Returns the local elements in which a (enriched) global node falls when
   * mapped to the local model.
   * <p>
   * The node could potentially be 'inside' an element or 'on' the perimeter.
   * So, it could be related to just one element, or more than one.
   * 
   * @author Humberto Monteiro
   * @param globalNode A enriched global node.
   * @return The local element(s) associated to the globalNode.
   */
  public ArrayList<Element> getLocalElementsOfGlobalNode(Node globalNode) {
    ArrayList<Element> allLocalElements = getAllLocalElements();
    ArrayList<Element> localElements = new ArrayList<Element>();
    for (Element element : allLocalElements) {
      ArrayList<IPoint3d> vertices = element.getVertices2();
      if (ComputationalGeometry.isPointInOrOnPolygonByRayCast2(vertices, globalNode.getPoint())) {
        localElements.add(element);
      }
    }
    return localElements;
  }

  /**
   * Returns the global clouds in which a local node falls when mapped to the
   * global model.
   * <p>
   * The mapped point could be 'inside' an element or 'on' the perimeter. As a
   * element belongs to more than one cloud, the return is a set of clouds
   * (element lists).
   * 
   * @author Humberto Monteiro
   * @param localNode A local node.
   * @return A set of clouds.
   */
  public ArrayList<ArrayList<Element>> getGlobalCloudOfLocalNode(Node localNode) {
    ArrayList<ArrayList<Element>> globalCloudsList = new ArrayList<ArrayList<Element>>();

    // Picking each global node cloud
    for (Node globalNode : this.globalModel.getNodesList()) {
      ArrayList<Element> globalCloud = getGlobalNodeCloud(globalNode);

      // For each element of the cloud
      for (Element element : globalCloud) {
        ArrayList<IPoint3d> elemVertices = element.getVertices2();

        // If the global node is inside an element of the cloud, it is inside
        // the cloud
        if (ComputationalGeometry.isPointInOrOnPolygonByRayCast2(elemVertices, localNode.getPoint())) {
          globalCloudsList.add(globalCloud);
        }

      } // end for each element

    } // end for each node

    return globalCloudsList;
  }

  /**
   * Maps all the integration points (degenerations) of a model to other one.
   * <p>
   * It maps the natural coordinates of all 'model1'-integration points to
   * natural coordinates within 'model2' domain and return a list of new
   * degenerations (which have a mapped Representation).
   * 
   * @author Humberto Monteiro
   * @param modelOne The model containing the integration points to be mapped.
   * @param modelTwo The other model in which the integration points will be
   *          mapped.
   * @return A list with the mapped degenerations (whose representation have
   *         been changed to different natural coordinates).
   */
  public ArrayList<Degeneration> mapIntegrationPointsBetweenModels(Model modelOne, Model modelTwo) {
    ArrayList<Degeneration> mappedDegenerations = new ArrayList<Degeneration>();

    // Getting a degeneration (integration point) of model1
    for (Element elemInOne : modelOne.getElementsList()) {

      for (Degeneration dgnInOne : elemInOne.getDegenerations()) {

        // Getting the cartesian coords. of the degeneration
        double[] dgnNaturalCoordsInOne = dgnInOne.getRepresentation().getNaturalcoords().toDouble();
        IVector dgnCartesianCoordsVec = elemInOne.getCartesianPointCoords(dgnNaturalCoordsInOne);
        IPoint3d dgnCartesianCoords = new IPoint3d(dgnCartesianCoordsVec.toDoubleArray());

        // Looping the elements of model2 to check where the degeneration lies
        for (Element elemInTwo : modelTwo.getElementsList()) {

          // Checking if the degeneration is inside the current element of
          // model2
          boolean dgnBelongsToElemInTwo = ComputationalGeometry.isPointInOrOnPolygonByRayCast2(elemInTwo.getVertices2(), dgnCartesianCoords);
          if (dgnBelongsToElemInTwo) {
            /*
             * Get the nat. coords. of the dgn. and then clone the dgn. and
             * change its Representation nat. coords. Then break! (so 'dgn' will
             * be mapped to the first looped element in model2 elements list -
             * 'dgn' could fall inside or on the edge of 'elemInTwo')
             * "When the constitutive models (CM) are different it would be necessary to change the CM"
             * - HM
             */
            INaturalCoords dgnNaturalCoordsInTwo = elemInTwo.getNaturalCoords2(dgnCartesianCoords);
            Degeneration dgnInTwo = cloneDegeneration(dgnInOne);
            dgnInTwo.getRepresentation().setNaturalcoords(dgnNaturalCoordsInTwo);
            mappedDegenerations.add(dgnInTwo);
            break;
          }
        }
      }
    }
    return mappedDegenerations;
  }

  /**
   * This method clones a degeneration.
   * 
   * @param dg A degeneration.
   * @return The clone.
   */
  private Degeneration cloneDegeneration(Degeneration dg) {
    Degeneration dgn = null;
    if (dg instanceof PrescribedDegeneration) {
      try {
        dgn = (PrescribedDegeneration) ((PrescribedDegeneration) dg).clone();
      } catch (CloneNotSupportedException e) {
        e.printStackTrace();
      }
    } else if (dg instanceof UnifiedMicroplaneDegeneration) {
      try {
        dgn = (UnifiedMicroplaneDegeneration) ((UnifiedMicroplaneDegeneration) dg).clone();
        for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
          try {
            dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
          } catch (CloneNotSupportedException e) {
            e.printStackTrace();
          }
        }
      } catch (CloneNotSupportedException e1) {
        e1.printStackTrace();
      }
    } else if (dg instanceof MicroplaneDegenerationOzbolt) {
      try {
        dgn = (MicroplaneDegenerationOzbolt) ((MicroplaneDegenerationOzbolt) dg).clone();
        for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
          try {
            dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
          } catch (CloneNotSupportedException e) {
            e.printStackTrace();
          }
        }
      } catch (CloneNotSupportedException e1) {
        e1.printStackTrace();
      }
    } else if (dg instanceof MicroplaneDegenerationLeukartVree || dg instanceof MicroplaneDegenerationLeukartSimo) {
      try {
        dgn = (MicroplaneDegenerationLeukart) ((MicroplaneDegenerationLeukart) dg).clone();
        for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
          try {
            dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
          } catch (CloneNotSupportedException e) {
            e.printStackTrace();
          }
        }
      } catch (CloneNotSupportedException e1) {
        e1.printStackTrace();
      }
    } else if (dg instanceof MicroplaneDegenerationMicrostretch) {
      try {
        dgn = (MicroplaneDegenerationMicrostretch) ((MicroplaneDegenerationMicrostretch) dg).clone();
        for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
          try {
            dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
          } catch (CloneNotSupportedException e) {
            e.printStackTrace();
          }
        }
      } catch (CloneNotSupportedException e1) {
        e1.printStackTrace();
      }
    } else if (dg instanceof MicroplaneDegenerationMicropolar) {
      try {
        dgn = (MicroplaneDegenerationMicropolar) ((MicroplaneDegenerationMicropolar) dg).clone();
        for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
          try {
            dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
          } catch (CloneNotSupportedException e) {
            e.printStackTrace();
          }
        }
      } catch (CloneNotSupportedException e1) {
        e1.printStackTrace();
      }
    } else if (dg instanceof Thickness) {
      dgn = new Thickness();
      dgn.setOriginalLabel(dg.getOriginalLabel());
      for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
        try {
          (dgn).add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
        } catch (CloneNotSupportedException e) {
          e.printStackTrace();
        }
      }
    } else if (dg instanceof PlaneShellThickness) {
      dgn = new PlaneShellThickness();
      dgn.setOriginalLabel(dg.getOriginalLabel());
      for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
        try {
          (dgn).add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
        } catch (CloneNotSupportedException e) {
          e.printStackTrace();
        }
      }
    }
    return dgn;
  }

  /**
   * Adds a local model do the list of local models.
   * 
   * @author Humberto Monteiro
   * @param localModel A local model.
   */
  public void addLocalModel(Model localModel) {
    this.localModelsList.add(localModel);
  }

  /**
   * Returns a Half Edge Data Structure (HEDS) of an Elment. This HEDS can be
   * used to perform geometric operations more easily. For example: get the
   * boundary of the domain.
   * <p>
   * *NOTE*: Works for FEM based Insane models. The filling of the HEDS here
   * might fail for other models (not sure).
   * 
   * @author Humberto Monteiro and Gabriela Fonseca
   * @return A Half Edge Data Structure of the inputed Element.
   */
  public HalfEdgeDataStructure getElementHalfEdgeDataStructure(Element element) {
    HalfEdgeDataStructure heds = new HalfEdgeDataStructure();

    // Fill vertices list

    int numNodes = element.getIncidence().size();
    for (int i = 0; i < numNodes; i++) {
      String id = element.getIncidence().get(i).getLabel();
      double[] coordsVector = element.getIncidence().get(i).getCoords();
      IPoint3d coordsIpoint = new IPoint3d(coordsVector);
      Vertex vertex = new Vertex(id, coordsIpoint);
      heds.getVerticesList().add(i, vertex);
    }

    // Fill edge, loop and face lists

    LinkedList<Vertex> vertices = new LinkedList<Vertex>();
    ArrayList<ElementNode> incidence = element.getIncidence();
    for (int j = 0; j < incidence.size(); j++) {

      Vertex vertex = heds.getVerticesList().get(j);
      vertices.add(vertex);
    }
    heds.fillHalfEdgeDataStructureFromFace(vertices, element.getLabel());

    return heds;
  }

  /**
   * Returns a Half Edge Data Structure (HEDS) of a list of Elements. This HEDS
   * can be used to perform geometric operations more easily. For example: get
   * the boundary of the domain.
   * <p>
   * *NOTE*: Works for FEM based Insane models. The filling of the HEDS here
   * might fail for other models (not sure).
   * 
   * @author Humberto Monteiro and Gabriela Fonseca
   * @return A Half Edge Data Structure of the inputed list of Elements.
   */
  public HalfEdgeDataStructure getElementsListHalfEdgeDataStructure(ArrayList<Element> elementsList) {
    HalfEdgeDataStructure heds = new HalfEdgeDataStructure();

    // Fill vertices list

    for (Element element : elementsList) {
      int numNodes = element.getIncidence().size();
      for (int i = 0; i < numNodes; i++) {
        String id = element.getIncidence().get(i).getLabel();
        double[] coordsVector = element.getIncidence().get(i).getCoords();
        IPoint3d coordsIpoint = new IPoint3d(coordsVector);
        Vertex vertex = new Vertex(id, coordsIpoint);
        heds.getVerticesList().add(i, vertex);
      }
    }

    // Fill edge, loop and face lists
    int numElement = elementsList.size();
    for (int i = 0; i < numElement; i++) {

      LinkedList<Vertex> vertices = new LinkedList<Vertex>();
      ArrayList<ElementNode> incidence = elementsList.get(i).getIncidence();
      for (int j = 0; j < incidence.size(); j++) {
        Vertex vertex = heds.getVertex(incidence.get(j).getLabel());
        vertices.add(vertex);
      }
      heds.fillHalfEdgeDataStructureFromFace(vertices, Integer.toString(i + 1));

    }

    return heds;
  }

  /**
   * Returns the local elements in which a point 3D falls when mapped to the
   * local model.
   * <p>
   * The node could potentially be 'inside' an element or 'on' the perimeter.
   * So, it could be related to just one element, or more than one.
   * 
   * @author Larissa Novelli
   * @param point A point 3D.
   * @return The local element(s) associated to the point.
   */
  public ArrayList<Element> getLocalElementsOfPoint3D(IPoint3d point) {
    ArrayList<Element> allLocalElements = getAllLocalElements();
    ArrayList<Element> localElements = new ArrayList<Element>();
    for (Element element : allLocalElements) {
      ArrayList<IPoint3d> vertices = element.getVertices2();
      if (ComputationalGeometry.isPointInOrOnPolygonByRayCast2(vertices, point)) {
        localElements.add(element);
      }
    }
    return localElements;
  }

  /**
   * Returns the global elements in which a point 3D falls when mapped to the
   * global model.
   * <p>
   * The node could potentially be 'inside' an element or 'on' the perimeter.
   * So, it could be related to just one element, or more than one.
   * 
   * @author Larissa Novelli
   * @param point A point 3D.
   * @return The global element(s) associated to the point.
   */
  public ArrayList<Element> getGlobalElementsOfPoint3D(IPoint3d point) {
    ArrayList<Element> allGlobalElements = getAllGlobalElements();
    ArrayList<Element> globalElements = new ArrayList<Element>();
    for (Element element : allGlobalElements) {
      ArrayList<IPoint3d> vertices = element.getVertices2();
      if (ComputationalGeometry.isPointInOrOnPolygonByRayCast2(vertices, point)) {
        globalElements.add(element);
      }
    }
    return globalElements;
  }

  /**
   * Maps all the integration points (degenerations) of a model to other one.
   * <p>
   * It maps the natural coordinates of all 'model1'-integration points to
   * natural coordinates within 'model2' domain and return a list of new
   * degenerations (which have a mapped Representation).
   * 
   * @author Larissa Novelli
   * @param modelOne The model containing the integration points to be mapped.
   * @param modelTwo The other model in which the integration points will be
   *          mapped.
   */
  public void mapIntegrationPointsBetweenModels2(Model modelOne, Model modelTwo) {

    // Getting a degeneration (integration point) of model1
    for (Element elemInOne : modelOne.getElementsList()) {

      for (Degeneration dgnInOne : elemInOne.getDegenerations()) {

        // Getting the cartesian coords. of the degeneration
        double[] dgnNaturalCoordsInOne = dgnInOne.getRepresentation().getNaturalcoords().toDouble();
        IVector dgnCartesianCoordsVec = elemInOne.getCartesianPointCoords(dgnNaturalCoordsInOne);
        IPoint3d dgnCartesianCoords = new IPoint3d(dgnCartesianCoordsVec.toDoubleArray());

        // Looping the elements of model2 to check where the degeneration lies
        for (Element elemInTwo : modelTwo.getElementsList()) {

          // Checking if the degeneration is inside the current element of
          // model2
          boolean dgnBelongsToElemInTwo = ComputationalGeometry.isPointInOrOnPolygonByRayCast2(elemInTwo.getVertices2(), dgnCartesianCoords);
          if (dgnBelongsToElemInTwo) {
            /*
             * Get the nat. coords. of the dgn. and then clone the dgn. and
             * change its Representation nat. coords. Then break! (so 'dgn' will
             * be mapped to the first looped element in model2 elements list -
             * 'dgn' could fall inside or on the edge of 'elemInTwo')
             * "When the constitutive models (CM) are different it would be necessary to change the CM"
             * - HM
             */
            INaturalCoords dgnNaturalCoordsInTwo = elemInTwo.getNaturalCoords2(dgnCartesianCoords);
            Representation additionalRepresentation = new Representation();
            additionalRepresentation.setAnalysisModel(dgnInOne.getRepresentation().getAnalysisModel());
            additionalRepresentation.setCm(dgnInOne.getRepresentation().getCm());
            additionalRepresentation.setConstitutiveVariables(dgnInOne.getRepresentation().getConstitutiveVariables());
            additionalRepresentation.setPreviousVariables(dgnInOne.getRepresentation().getPreviousVariables());
            additionalRepresentation.setWeight(dgnInOne.getRepresentation().getWeight());
            additionalRepresentation.setNaturalcoords(dgnNaturalCoordsInTwo);
            ((GlobalLocalDegeneration) dgnInOne).setAdditionalRepresentation(additionalRepresentation);
            ((GFemElement) elemInTwo).getAdditionalDegenerations().add(dgnInOne);
            break;
          }
        }
      }
    }
  }

  public ArrayList<Element> getModelBoundaryElements(Model model) {
    System.out.println("Boundary elements:");
    ArrayList<Node> boundaryNodes = new ArrayList<Node>();
    ArrayList<Element> boundaryElements = new ArrayList<Element>();

    ArrayList<Vertex> boundaryVertexes = this.getModelBoundaryVertices(model);

    for (Vertex v : boundaryVertexes) {

      IPoint3d point = v.getCoords();

      for (Node n : model.getNodesList()) {

        if (n.getPoint().getX() == point.getX() && n.getPoint().getY() == point.getY()) {

          if (!boundaryNodes.contains(n)) {
            boundaryNodes.add(n);
          }

        }
      }
    }

    for (Node node : boundaryNodes) {
      ArrayList<Element> cloud = this.getNodeCloud(node, model);

      for (Element e : cloud) {
        if (!boundaryElements.contains(e)) {
          boundaryElements.add(e);
          System.out.println(e.getLabel());
        }
      }

    }

    return boundaryElements;
  }
  
  public Node findNode(Vertex vertex, Model model) {
    Node node =null;
    IPoint3d coords = vertex.getCoords();
    
    for(Node n: model.getNodesList()) {
      if(n.getPoint().equals(coords)) {
        node = n;
        break;
      }
    }
    
    return node;
  }
  // # END DATA MANAGEMENT METHODS #

  // # BEGIN GETTERS AND SETTERS #
  /**
   * Returns the global model.
   * 
   * @return The global model.
   */
  public Model getGlobalModel() {
    return globalModel;
  }

  /**
   * Sets the global model.
   * 
   * @param globalModel The global model.
   */
  public void setGlobalModel(Model globalModel) {
    this.globalModel = globalModel;
  }

  /**
   * Returns the local models.
   * 
   * @return A list with the local models.
   */
  public ArrayList<Model> getLocalModelsList() {
    return localModelsList;
  }

  /**
   * Sets the entire list of local models.
   * 
   * @param localModelsList A list with local models.
   */
  public void setLocalModelsList(ArrayList<Model> localModelsList) {
    this.localModelsList = localModelsList;
  }
  // # END GETTERS AND SETTERS #

  public ArrayList<Element> getLocalDomain() {
    return localDomain;
  }

  public void setLocalDomain(ArrayList<Element> localDomain) {
    this.localDomain = localDomain;
  }

  public ArrayList<Element> getBoundaryElements() {
    return boundaryElements;
  }

  public void setBoundaryElements(ArrayList<Element> boundaryElements) {
    this.boundaryElements = boundaryElements;
  }

  public ArrayList<Element> getEnrichmentZoneElements() {
    return enrichmentZoneElements;
  }

  public void setEnrichmentZoneElements(ArrayList<Element> enrichmentZone) {
    this.enrichmentZoneElements = enrichmentZone;
  }

  public double getGlobalProblemEstError() {
    return globalProblemEstError;
  }

  public void setGlobalProblemEstError(double globalProblemEstError) {
    this.globalProblemEstError = globalProblemEstError;
  }

  public ArrayList<Element> getBoundaryElements2() {
    return boundaryElements2;
  }

  public void setBoundaryElements2(ArrayList<Element> boundaryElements2) {
    this.boundaryElements2 = boundaryElements2;
  }

  public double getCloudError() {
    return cloudError;
  }

  public void setCloudError(double cloudError) {
    this.cloudError = cloudError;
  }

  public Model getDualGlobalModel() {
    return dualGlobalModel;
  }

  public void setDualGlobalModel(Model dualGlobalModel) {
    this.dualGlobalModel = dualGlobalModel;
  }

  public Model getDualLocalModel() {
    return dualLocalModel;
  }

  public void setDualLocalModel(Model dualLocalModel) {
    this.dualLocalModel = dualLocalModel;
  }

} // end class
