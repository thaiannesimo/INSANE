package br.ufmg.dees.insane.model.modeldatamanager;

import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationLeukart;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationLeukartSimo;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationLeukartVree;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationMicropolar;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationMicrostretch;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationOzbolt;
import br.ufmg.dees.insane.materialmedia.degeneration.PlaneShellThickness;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Thickness;
import br.ufmg.dees.insane.materialmedia.degeneration.UnifiedMicroplaneDegeneration;
import br.ufmg.dees.insane.materialmedia.materialpoint.MaterialPoint;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.mesh.consistence.Divisions;
import br.ufmg.dees.insane.model.mesh.transfinitemapping.mesh.TransfiniteMapping;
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
 * 
 */
public class GlobalLocalDataManager extends ModelDataManager {

  // # BEGIN ATTRIBUTES #
  /** The global model of a Global-Local analysis. */
  private Model globalModel;

  /** A list of local models of a Global-Local analysis. */
  private ArrayList<Model> localModelsList;

  /**
   * Altura do retângulo indicador do problema local, fornecida pelo usuário.
   */
  private double height;

  /**
   * Largura do retângulo indicador do problema local, fornecida pelo usuário.
   */
  private double width;

  /**
   * Ponto que centraliza o problema local, fornecido pelo usuário ou calculado
   * internamente.
   */
  private IPoint3d LocalCenterPoint;

  /**
   * Número de divisões imposto em cada aresta de um elemento global que
   * constitui o modelo local.
   */
  private int divisions;

  /**
   * Inteiro que identifica o tipo de c.c. a ser transferido ao problema local:
   * 3 = Dirichlet, 5 = Cauchy, 0 = nenhuma.
   */
  private int boundaryInformationNumber;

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
   * 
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
   * 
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
   * 
   * <p>*NOTE*: Works for FEM based Insane models. The filling of the HEDS here
   * might fail for other models (not sure).
   * 
   * @author Humberto Monteiro
   * 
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
        // - 1); - GM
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
   * 
   * @return A list with the boundary edges of the inputed model.
   */
  public ArrayList<Edge> getModelBoundaryEdges(Model model) {
    HalfEdgeDataStructure heds = getModelHalfEdgeDataStructure(model);
    ArrayList<Edge> boundaryEdges = heds.getBoundaryEdges();
    return boundaryEdges;
  }

  /**
   * Returns the boundary vertices of a inputed model.
   * 
   * @author Humberto Monteiro
   * 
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
   * 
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
   * 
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
   * 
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
   * 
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
   * 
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
   * 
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
   * 
   * @return A list with all the global model nodes.
   */
  public ArrayList<Node> getAllGlobalNodes() {
    return this.globalModel.getNodesList();
  }

  /**
   * Returns all the global elements.
   * 
   * @author Humberto Monteiro
   * 
   * @return A list with all the global model elements.
   */
  public ArrayList<Element> getAllGlobalElements() {
    return this.globalModel.getElementsList();
  }

  /**
   * Returns all the local elements.
   * 
   * @author Humberto Monteiro
   * 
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
   * 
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
   * 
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
   * 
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
   * 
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
   * 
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
   * 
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
   * 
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
   * 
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
   * 
   * <p>The node could potentially be 'inside' an element or 'on' the perimeter.
   * So, it could be related to just one element, or more than one.
   * 
   * @author Humberto Monteiro
   * 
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
   * 
   * <p>The node could potentially be 'inside' an element or 'on' the perimeter.
   * So, it could be related to just one element, or more than one.
   * 
   * @author Humberto Monteiro
   * 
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
   * 
   * <p>The mapped point could be 'inside' an element or 'on' the perimeter. As
   * a element belongs to more than one cloud, the return is a set of clouds
   * (element lists).
   * 
   * @author Humberto Monteiro
   * 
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
   * Maps all the integration points (degenerations) of a model to other model.
   * 
   * <p>It maps the natural coordinates of all 'model1'-integration points to
   * natural coordinates within 'model2' domain and return a list of new
   * degenerations (which have a mapped Representation).
   * 
   * @author Humberto Monteiro
   * 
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

        // =====================
        // String natPrint1 = "\nNat. Coord. [I]: ";
        // for (int i = 0; i < dgnNaturalCoordsInOne.length; i++) {
        // natPrint1 += dgnNaturalCoordsInOne[i] + "; ";
        // }
        // System.out.println(natPrint1);
        //
        // System.out.println("Phys. Coord.: " + dgnCartesianCoords.getX() + ";
        // " + dgnCartesianCoords.getY() + "; "
        // + dgnCartesianCoords.getZ());
        // =====================
        // Looping the elements of model2 to check where the degeneration lies
        for (Element elemInTwo : modelTwo.getElementsList()) {

          // Checking if the degeneration is inside the current element of
          // model2
          boolean dgnBelongsToElemInTwo = ComputationalGeometry.isPointInOrOnPolygonByRayCast2(elemInTwo.getVertices2(),
              dgnCartesianCoords);
          if (dgnBelongsToElemInTwo) {
            // =====================
            // System.out.println("Fell in elem.: (" + elemInTwo.getLabel() +
            // ")");
            // =====================
            /*
             * Get the nat. coords. of the dgn. and then clone the dgn. and
             * change its Representation nat. coords. Then break! (so 'dgn' will
             * be mapped to the first looped element in model2 elements list -
             * 'dgn' could fall inside or on the edge of 'elemInTwo')
             * "When the constitutive models (CM) are different it would be necessary to change the CM"
             * - HM
             */
            INaturalCoords dgnNaturalCoordsInTwo = elemInTwo.getNaturalCoords2(dgnCartesianCoords);
            // =====================
            // String natPrint2 = "Nat. Coord. [II]: ";
            // for (int i = 0; i < dgnNaturalCoordsInTwo.toDouble().length; i++)
            // {
            // natPrint2 += dgnNaturalCoordsInTwo.toDouble()[i] + "; ";
            // }
            // System.out.println(natPrint2);
            // =====================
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
   * 
   * @param localModel A local model.
   */
  public void addLocalModel(Model localModel) {
    this.localModelsList.add(localModel);
  }

  // -------------------------------GABRIELA----------------------------------
  // Os métodos a seguir deverão movidos para a classe LocalSetuper.

  /**
   * Retorna a lista de vértices do polígono indicador do problema local, a
   * partir da altura, largura e ponto central fornecidos pelo usuário.
   * 
   * Será modificado para raio e quadrilátero circunscrito.
   * 
   * @author Gabriela Fonseca
   * 
   * @param height Altura do retângulo indicador do problema local
   * 
   * @param width Largura do retângulo indicador do problema local
   * 
   * @param centerPoint Ponto que centraliza o problema local
   * 
   * @return Lista de vértices
   * 
   */
  public ArrayList<IPoint3d> getLocalProblemPolygon() {

    ArrayList<IPoint3d> polygonVertices = new ArrayList<IPoint3d>();

    IPoint3d v1 = new IPoint3d(this.getLocalCenterPoint().getX() - this.getWidth() / 2.0,
        this.getLocalCenterPoint().getY() - this.getHeigth() / 2.0, 0.0);
    IPoint3d v2 = new IPoint3d(this.getLocalCenterPoint().getX() + this.getWidth() / 2.0,
        this.getLocalCenterPoint().getY() - this.getHeigth() / 2.0, 0.0);
    IPoint3d v3 = new IPoint3d(this.getLocalCenterPoint().getX() + this.getWidth() / 2.0,
        this.getLocalCenterPoint().getY() + this.getHeigth() / 2.0, 0.0);
    IPoint3d v4 = new IPoint3d(this.getLocalCenterPoint().getX() - this.getWidth() / 2.0,
        this.getLocalCenterPoint().getY() + this.getHeigth() / 2.0, 0.0);

    polygonVertices.add(v1);
    polygonVertices.add(v2);
    polygonVertices.add(v3);
    polygonVertices.add(v4);

    return polygonVertices;

  }

  /**
   * Retorna os elementos globais que constituem o modelo local, a ser
   * posteriormente refinado.
   * 
   * @author Gabriela Fonseca
   * 
   * @return Lista de elementos globais
   */
  public ArrayList<Element> getGlobalElementsForLocalModel() {

    ArrayList<Element> globalElementsForLocalModel = new ArrayList<Element>();

    ArrayList<IPoint3d> polygonVertices = this.getLocalProblemPolygon();

    ArrayList<Element> globalElements = this.getAllGlobalElements();

    for (Element globalElement : globalElements) {

      for (int i = 0; i < globalElement.getIncidence().size(); i++) {

        // Se o elemento global possui - pelo menos - 1 nó dentro do polígono,
        // adicionar em globalElementsForLocalModel
        if (ComputationalGeometry.isPointInPolygonByRayCast2(polygonVertices, globalElement.getNode(i))) {
          globalElementsForLocalModel.add(globalElement);
          break;
        }

      }
    }

    return globalElementsForLocalModel;

  }

  /**
   * Retorna a lista de nós globais a serem enriquecidos com a solução do
   * problema global. São selecionados todos os nós contidos no interior do
   * polígono indicador do problema local.
   * 
   * @author Gabriela Fonseca
   * 
   * @return lista de nós
   * 
   */
  public ArrayList<Node> getAllEnrichedGlobalNodes() {

    ArrayList<Node> globalEnrichedNodes = new ArrayList<Node>();

    ArrayList<IPoint3d> polygonVertices = this.getLocalProblemPolygon();

    ArrayList<Element> globalElementsForLocalModel = this.getGlobalElementsForLocalModel();

    for (Element globalElement : globalElementsForLocalModel) {

      for (int i = 0; i < globalElement.getIncidence().size(); i++) {

        // Selecionar todos os nós de globalElementsForGlobalModel localizados
        // dentro do polígono - nuvens inteiramente dentro do domínio local.
        if (ComputationalGeometry.isPointInPolygonByRayCast2(polygonVertices, globalElement.getNode(i))) {

          if (!globalEnrichedNodes.contains(globalElement.getNode(i))) {
            globalEnrichedNodes.add(globalElement.getNode(i));
          }

        }

      }
    }

    return globalEnrichedNodes;

  }

  /**
   * Returns a Half Edge Data Structure (HEDS) of an Elment. This HEDS can be
   * used to perform geometric operations more easily. For example: get the
   * boundary of the domain.
   * 
   * <p>*NOTE*: Works for FEM based Insane models. The filling of the HEDS here
   * might fail for other models (not sure).
   * 
   * @author Humberto Monteiro e Gabriela Fonseca
   * 
   * @return A Half Edge Data Structure of the inputed Element.
   * 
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
   * 
   * <p>*NOTE*: Works for FEM based Insane models. The filling of the HEDS here
   * might fail for other models (not sure).
   * 
   * @author Humberto Monteiro e Gabriela Fonseca
   * 
   * @return A Half Edge Data Structure of the inputed list of Elements.
   * 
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
   * Retorna a HEDS da geometria do modelo local, após refinamento via TFM.
   * 
   * @author Gabriela Fonseca
   * 
   * @return HalfEdgeDataStructure
   *
   */
  public HalfEdgeDataStructure getLocalModelTFMHeds() {

    ArrayList<Element> globalElements = this.getGlobalElementsForLocalModel();
    HalfEdgeDataStructure globalElementsHeds = this.getElementsListHalfEdgeDataStructure(globalElements);
    System.out.println(globalElementsHeds.getSummary());

    // Divide as arestas
    for (int i = 0; i < globalElementsHeds.getEdgesList().size(); i++) {
      Edge auxEdge = globalElementsHeds.getEdgesList().get(i);
      Divisions.setNumberOfDivisions(auxEdge, this.getDivisions());

    }

    System.out.println(globalElementsHeds.getSummary());

    // Gera a malha via TFM
    TransfiniteMapping tfm = new TransfiniteMapping(globalElementsHeds);
    tfm.generateMesh();

    HalfEdgeDataStructure localProblemHeds = tfm.getNewDataStructure();

    System.out.println(localProblemHeds.getSummary());

    for (int i = 0; i < localProblemHeds.getFacesList().size(); i++) {
      Face face = localProblemHeds.getFacesList().get(i);

      // ArrayList<String> auxString = new ArrayList<String>();
      // auxString.add(0, new String("DEGENERATION"));
      // face.setKeys(auxString);
      //
      // PrescribedDegeneration deg = new PrescribedDegeneration();
      // deg.setOriginalLabel("DEGENERACAO_DA_FACE");
      // LinearElasticIsotropic mat = new LinearElasticIsotropic();
      // deg.setMaterial(mat);

      Degeneration deg = this.globalModel.getDegenerationsList().get(0);

      face.setValue("DEGENERATION", deg.getOriginalLabel());

    }

    return localProblemHeds;

  }

  /**
   * Retorna o ArrayList<Integer> que determina o tipo de condições de contorno
   * a ser transferido às arestas de um elemento local. A numeração segue a
   * ordem da incidência do elemento.
   * 
   * @author Gabriela Fonseca
   * 
   * @param localElement Elemento de um modelo local
   * 
   * @return ArrayList<Integer> "BoundaryInformation"
   * 
   */
  public ArrayList<Integer> getBoundaryInformation(Element localElement) {

    ArrayList<Integer> boundaryInformation = new ArrayList<Integer>();

    // Heds do elemento local
    HalfEdgeDataStructure localElementHeds = this.getElementHalfEdgeDataStructure(localElement);

    // Todas as arestas do elemento local
    LinkedList<Edge> localElementEdges = localElementHeds.getEdgesList();

    // Todas as arestas de contorno dos modelos locais
    ArrayList<ArrayList<Edge>> allLocalModelBoundaryEdges = this.getAllLocalModelsBoundaryEdges();

    // Todas as arestas de contorno do modelo global
    ArrayList<Edge> allGlobalModelBoundaryEdges = this.getGlobalModelBoundaryEdges();

    // Percorre as arestas do elemento local
    for (Edge localEdge : localElementEdges) {

      // Percorre o ArrayList<Edge> de arestas de contorno de cada modelo local
      for (ArrayList<Edge> localModelBoundaryEdges : allLocalModelBoundaryEdges) {

        // Se a aresta corrente não pertencer ao conjunto de arestas de contorno
        // dos modelos locais, não recebe as
        // c.c. do problema global.
        if (!this.isLocalBoundaryEdge(localEdge, localModelBoundaryEdges)) {
          boundaryInformation.add(0);

        }

        // Se a aresta pertencer ao contorno local, verificar se pertence também
        // ao contorno global.
        else {

          // Vértices da aresta local corrente
          IPoint3d localPIni = localEdge.getVerticesList().get(0).getCoords();
          IPoint3d localPFin = localEdge.getVerticesList().get(1).getCoords();

          boolean isOuterEdge = false;
          // Percorre as arestas de contorno do modelo global
          for (Edge globalBoundaryEdge : allGlobalModelBoundaryEdges) {

            // Vértices da aresta global corrente
            IPoint3d globalPIni = globalBoundaryEdge.getVerticesList().get(0).getCoords();
            IPoint3d globalPFin = globalBoundaryEdge.getVerticesList().get(1).getCoords();

            // Retorna true se a aresta local pertencer à aresta global de
            // contorno
            if (ComputationalGeometry.isPointOnStraightLine(localPIni, globalPIni, globalPFin)
                && ComputationalGeometry.isPointOnStraightLine(localPFin, globalPIni, globalPFin)) {
              isOuterEdge = true;
              break;
            }
          }
          // Se a aresta local pertence ao contorno global, não recebe as c.c.
          if (isOuterEdge) {
            boundaryInformation.add(0);
            // Se a aresta local não pertence ao contorno global, recebe as c.c.
          } else if (!isOuterEdge) {
            boundaryInformation.add(this.getBoundaryInformationNumber());
          }
        }

      }

    }

    return boundaryInformation; // mudar p/ setar em uma variável ou chave do
                                // elemento.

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

  // --------------------GABRIELA---------------------------------
  public double getHeigth() {
    return height;
  }

  public void setHeigth(double heigth) {
    this.height = heigth;
  }

  public double getWidth() {
    return width;
  }

  public void setWidth(double width) {
    this.width = width;
  }

  public IPoint3d getLocalCenterPoint() {
    return LocalCenterPoint;
  }

  public void setLocalCenterPoint(IPoint3d localCenterPoint) {
    LocalCenterPoint = localCenterPoint;
  }

  public int getDivisions() {
    return divisions;
  }

  public void setDivisions(int divisions) {
    this.divisions = divisions;
  }

  public int getBoundaryInformationNumber() {
    return boundaryInformationNumber;
  }

  public void setBoundaryInformationNumber(int boundaryInformationNumber) {
    this.boundaryInformationNumber = boundaryInformationNumber;
  }

  /**
   * Retorna "true" se localEdge for uma aresta de contorno de um dos modelos
   * Locais.
   * 
   * @author Gabriela Fonseca
   * 
   * @param localEdge Aresta local a ser verificada
   * 
   * @param localModelBoundaryEdgesList Lista de arestas de contorno de um
   *          modelo local
   * 
   */
  public boolean isLocalBoundaryEdge(Edge localEdge, ArrayList<Edge> localModelBoundaryEdgesList) {
    boolean a = false;
    String idLocalEdge = localEdge.getId();
    for (int i = 0; i < localModelBoundaryEdgesList.size(); i++) {
      Edge auxEdge = localModelBoundaryEdgesList.get(i);

      if (idLocalEdge.equals(auxEdge.getId())) {
        a = true;
        break;
      }
    }
    return a;
  }

} // end class
