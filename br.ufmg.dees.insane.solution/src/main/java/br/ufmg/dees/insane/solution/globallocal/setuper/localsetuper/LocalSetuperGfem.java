package br.ufmg.dees.insane.solution.globallocal.setuper.localsetuper;

import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Loop;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.NewLefmCrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.CrackEnrichmentMode1;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.CrackEnrichmentMode2;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.mesh.consistence.Divisions;
import br.ufmg.dees.insane.model.mesh.nodegeneration.LineBasedMesh;
import br.ufmg.dees.insane.model.mesh.transfinitemapping.mesh.TransfiniteMapping;
import br.ufmg.dees.insane.model.modeldatamanager.NumericalIntegrationDataManager;
import br.ufmg.dees.insane.model.numericalintegrationredefinition.NumericalIntegrationRedefinition;
import br.ufmg.dees.insane.solution.globallocal.simulationmanager.GlobalLocalCrackPropagationSimulationManager;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.ListIterator;

import errorEstimation.ZZBDErrorEstimator;

/**
 * This class prepares (sets-up) a GFEM Model, known as local model, in the
 * so-called Global-Local Analysis. Basically, it builds the local model (when
 * needed) and configures it with any further specific properties (for GFEM).
 * <p>
 * *NOTE*: Works only for two-dimensional problems.
 * 
 * @see LocalSetuper
 * @author Humberto Monteiro and Gabriela Fonseca
 */
public class LocalSetuperGfem extends LocalSetuper {

  // # BEGIN LOCAL SETUPER METHODS #

  /**
   * Given a global model, this method extracts the local model to be solved
   * later on. The constructed local model is stored in the
   * GlobalLocalDataManager object.
   * 
   * @author Gabriela Fonseca
   */
  @Override
  public void buildLocalProblem() {

    System.out.println("\nBuilding Local Problem..." + "\n");

    HalfEdgeDataStructure localProblemHeds = new HalfEdgeDataStructure();

    if (simulationManager.getMeshRefinementType().equals("PointBasedMesh")) {
      localProblemHeds = this.getLocalModelPbmHeds();

    } else if (simulationManager.getMeshRefinementType().equals(TransfiniteMapping.class.getSimpleName())) {
      localProblemHeds = this.getLocalModelTfmHeds();
    }

    GFemModel localModel = LocalProblemParser.translateMeshToModel(localProblemHeds, simulationManager.getLocalLabel(), simulationManager.getLocalAnalysisModel(),
        simulationManager.getLocalProblemDriver(), simulationManager.getLocalMaterial(), simulationManager.getLocalDegeneration(), simulationManager.getLocalConstitutiveModel(),
        simulationManager.getLocalLoadCombination(), simulationManager.getLocalEnrichmentsList(), simulationManager.getKappaParameter(), simulationManager.isKappaCalculation(),
        simulationManager.isLins2019(), simulationManager.isTransferExactStresses());

    if (simulationManager.getGlobalLocalDataManager().getGlobalModel().getNumericalIntegrationDataManager() != null) {
      this.setUpNumericalIntegrationDataManager(localModel);
    }

    ArrayList<Model> localModelsList = new ArrayList<Model>();
    localModelsList.add(localModel);
    simulationManager.getGlobalLocalDataManager().setLocalModelsList(localModelsList);
    System.out.println("\nNumber of local elements:  " + localModel.getElementsList().size());

  }

  /**
   * This method is responsible for the configuration of the GFEM local adaptive
   * model.
   * 
   * @author Gabriela Fonseca
   */
  @Override
  public void setUpLocalProblem() {

    // Setting the global element and the boundary information:

    System.out.println("\nStarting setGlobalElementAndBoundaryInfo()...");

    if (this.simulationManager.islPanel()) {
      // this.enrichingNodes();
    }

    this.setGlobalElementAndBoundaryInfo();

    // Setting the element itself as the local element:
    this.setLocalElementsStage2();
  }

  /**
   * Return the vertices of the adaptive local problem polygon, based on the
   * height, width and center point. These properties are initially informed by
   * the user.
   * 
   * @author Gabriela Fonseca
   * @return A list with the boundary vertices of the local problem polygon.
   */
  public ArrayList<IPoint3d> getLocalProblemPolygon() {

    ArrayList<IPoint3d> polygonVertices = new ArrayList<IPoint3d>();

    IPoint3d v1 = new IPoint3d(simulationManager.getLocalProblemCenterPoint().getX() - simulationManager.getLocalProblemWidth() / 2.0,
        simulationManager.getLocalProblemCenterPoint().getY() - simulationManager.getLocalProblemHeight() / 2.0, 0.0);
    IPoint3d v2 = new IPoint3d(simulationManager.getLocalProblemCenterPoint().getX() + simulationManager.getLocalProblemWidth() / 2.0,
        simulationManager.getLocalProblemCenterPoint().getY() - simulationManager.getLocalProblemHeight() / 2.0, 0.0);
    IPoint3d v3 = new IPoint3d(simulationManager.getLocalProblemCenterPoint().getX() + simulationManager.getLocalProblemWidth() / 2.0,
        simulationManager.getLocalProblemCenterPoint().getY() + simulationManager.getLocalProblemHeight() / 2.0, 0.0);
    IPoint3d v4 = new IPoint3d(simulationManager.getLocalProblemCenterPoint().getX() - simulationManager.getLocalProblemWidth() / 2.0,
        simulationManager.getLocalProblemCenterPoint().getY() + simulationManager.getLocalProblemHeight() / 2.0, 0.0);

    polygonVertices.add(v1);
    polygonVertices.add(v2);
    polygonVertices.add(v3);
    polygonVertices.add(v4);

    return polygonVertices;

  }

  /**
   * Returns the global elements that will form the adaptive local problem, to
   * be refined later.
   * 
   * @author Gabriela Fonseca
   * @return globalElementsForLocalModel A list with global elements that will
   *         form the local model.
   */
  public void getGlobalElementsForLocalModel() {

    ArrayList<Element> globalElementsForLocalModel = new ArrayList<Element>();

    if (simulationManager.islPanel()) {
      Node cornerNode = null;

      for (Node node : simulationManager.getGlobalLocalDataManager().getGlobalModel().getNodesList()) {

        double xNode = node.getX();
        double yNode = node.getY();

        double checkX = Math.abs(xNode - 250.0);
        double checkY = Math.abs(yNode - 250.0);

        if (checkX < 1e-6 && checkY < 1e-6) {
          cornerNode = node;
          System.out.println("\nCorner node = " + node.getLabel());
          break;
        }
      }

      // The cloud of the corner node:

      ArrayList<Element> cloud = simulationManager.getGlobalLocalDataManager().getGlobalNodeCloud(cornerNode);

      for (Element cloudElement : cloud) {

        for (ElementNode elmNode : cloudElement.getIncidence()) {
          Node n = elmNode.getNode();

          ArrayList<Element> cloud2 = simulationManager.getGlobalLocalDataManager().getGlobalNodeCloud(n);

          for (Element e : cloud2) {
            if (!globalElementsForLocalModel.contains(e)) {
              globalElementsForLocalModel.add(e);
            }
          }

        }
      }

    }

    else {

      // ********** ADAPTIVE LEFM:
      if (simulationManager.isAdaptiveLEFMAnalysis()) {

        // 2) Adaptive tests:

        // 2.1) A1 or A2
        if (simulationManager.isA1Strategy() || simulationManager.isA2Strategy()) {
          globalElementsForLocalModel = this.getGlobalElementsAdaptiveTestsA1_A2();

          // 2.2) CYCLES:
        } else if (simulationManager.isAdaptiveCycles()) {
          globalElementsForLocalModel = this.getGlobalElementsAdaptiveCycles();
        }

        // 2.3 GLOBAL ERROR PERCENTAGE
        else if (simulationManager.isGlobalErrorPercentage()) {
          globalElementsForLocalModel = this.getLocalDomain_GlobalErorPercentage();
        }

      }

      // ********** AUTOMATED LEFM:
      else if (simulationManager.isAdaptiveLocalModel()) {

        globalElementsForLocalModel = this.getGlobalElementsForAdaptiveLocalModel();
        // this.simulationManager.getGlobalLocalDataManager().setEnrichmentZone(globalElementsForLocalModel);
      }

      // ********** PRESCRIBED LOCAL DOMAIN
      else {

        ArrayList<IPoint3d> polygonVertices = this.getLocalProblemPolygon();

        ArrayList<Element> globalElements = simulationManager.getGlobalLocalDataManager().getAllGlobalElements();

        for (Element globalElement : globalElements) {

          for (int i = 0; i < globalElement.getIncidence().size(); i++) {

            // If the element has at least one node inside the polygon, it is
            // added to globalElementsForLocalModel.

            if (ComputationalGeometry.isPointInPolygonByRayCast2(polygonVertices, globalElement.getNode(i))) {
              globalElementsForLocalModel.add(globalElement);
              break;
            }

          }
        }
      }
    }

    simulationManager.getGlobalLocalDataManager().setLocalDomain(globalElementsForLocalModel);
    // Used in the post processor:

    for (Element globalElement : globalElementsForLocalModel) {

      DoublePointValues aux = new DoublePointValues();

      aux.addDoublePointValue(0, 10);

      for (ElementNode n : globalElement.getIncidence()) {
        n.setElementNodeValues(ElementNode.LOCAL_DOMAIN, aux);
      }

      ((GFemElement) globalElement).setElementValues(ElementNode.LOCAL_DOMAIN, aux);
    }

  }

  /**
   * This method identifies the local domain returning a list of global
   * elements. These elements are adaptively selected using the ZZ-BD error
   * estimator. Works only for 2-D Linear Elastic Fracture Mechanics models.
   * 
   * @author Gabriela Fonseca
   */
  public ArrayList<Element> getLocalDomainAdaptiveLEFM() {

    // Aqui faz mais sentido calcular os erros nesta mesma classe e imprimir
    // neste próprio método:

    ArrayList<Double> boundaryRelativeEstimatedErrors = new ArrayList<Double>();
    ArrayList<Double> boundaryAbsEstimatedErrors = new ArrayList<Double>();

    System.out.println("\nStarting the local domain calculation...");

    int step = 0;

    // A list of global elements corresponding to the local domain:
    ArrayList<Element> localDomain = new ArrayList<Element>();

    // The enrichment zone: elements with the highest errors or cracked
    // elements:
    ArrayList<Element> enrichmentZone = null;

    if (simulationManager.isA1Strategy()) {
      enrichmentZone = this.selectEnrichmentZone();

    } else if (simulationManager.isA2Strategy()) {
      enrichmentZone = this.getCrackedElements();
    }

    System.out.println("\nElements in the enrichment zone = " + enrichmentZone.size());

    // The global problem error estimator:
    ZZBDErrorEstimator zz = new ZZBDErrorEstimator();
    zz.setModel((GFemModel) this.simulationManager.getGlobalLocalDataManager().getGlobalModel());
    zz.setAsymptoticProblem(true);

    // The initial boundary layer around the enrichment zone:
    ArrayList<Element> initialboundaryLayer = this.getBoundaryLayer(enrichmentZone);

    // The total estimated error in the boundary layer:
    double initialBoundaryError = zz.getEstimatedError(initialboundaryLayer);
    boundaryAbsEstimatedErrors.add(initialBoundaryError);

    // The initial local domain: the smallest one:
    ArrayList<Element> initialLocalDomain = new ArrayList<Element>();
    initialLocalDomain.addAll(enrichmentZone);
    initialLocalDomain.addAll(initialboundaryLayer);

    System.out.println("\nStep " + (step + 1) + " : Boundary error (" + initialboundaryLayer.size() + ") = " + initialBoundaryError);

    // The estimated relative error in the boundary layer:
    double relativeErrorB = zz.getEstimatedRelativeError(initialboundaryLayer);
    boundaryRelativeEstimatedErrors.add(relativeErrorB);
    System.out.println("Relative error (estimated) in the boundary = " + relativeErrorB);

    // The current local domain:
    localDomain = initialLocalDomain;

    // Mudar para o critério de adaptatividade:
    // if (ratio > this.simulationManager.getBufferZoneParameter()) {
    int cont = 0;
    do {
      step++;

      // Adding one layer of elements:
      ArrayList<Element> extraBoundaryLayer = this.getBoundaryLayer(localDomain);
      // System.out.println("\n Extra boundary elements:");
      // for(Element e: extraBoundaryLayer) {
      // System.out.println(e.getLabel());
      // }

      // Calculating the new boundary error:
      double newBoundaryError = zz.getEstimatedError(extraBoundaryLayer);
      boundaryAbsEstimatedErrors.add(newBoundaryError);

      System.out.println("\nStep " + (step + 1) + " : Boundary error (" + extraBoundaryLayer.size() + ") = " + newBoundaryError);

      double relativeErrorB2 = zz.getEstimatedRelativeError(extraBoundaryLayer);
      boundaryRelativeEstimatedErrors.add(relativeErrorB2);
      System.out.println("Relative error (estimated) in the boundary = " + relativeErrorB2);

      // Updating the local domain:
      ArrayList<Element> aux_LocalDomain = new ArrayList<Element>();
      aux_LocalDomain.addAll(localDomain);
      aux_LocalDomain.addAll(extraBoundaryLayer);

      localDomain = aux_LocalDomain;

    } while (cont > 5);
    // }

    // Printing informations:

    System.out.println("\n------------- RELATIVE BOUNDARY ERRORS (ESTIMATED): -------------");
    for (int a = 0; a < boundaryRelativeEstimatedErrors.size(); a++) {
      System.out.println(boundaryRelativeEstimatedErrors.get(a));

    }

    System.out.println("\n------------- ABSOLUTE BOUNDARY ERRORS (ESTIMATED): -------------");
    for (int a = 0; a < boundaryAbsEstimatedErrors.size(); a++) {
      System.out.println(boundaryAbsEstimatedErrors.get(a));

    }

    return localDomain;
  }

  /**
   * This method identifies the local domain returning a list of global
   * elements. These elements are adaptively selected using the ZZ-BD error
   * estimator. Works only for 2-D Linear Elastic Fracture Mechanics models.
   * 
   * @author Gabriela Fonseca
   */
  public ArrayList<Element> getLocalDomain_GlobalErorPercentage() {

    System.out.println("\nStarting the local domain calculation...");

    double globalProblemEstError = this.simulationManager.getGlobalLocalDataManager().getGlobalProblemEstError();
    System.out.println("\n Global estimated error in the global problem = " + globalProblemEstError);

    // The percentage of the global error:
    double errorParam = this.simulationManager.getErrorParam();

    // The error tolerance:
    double tol = errorParam * globalProblemEstError * globalProblemEstError;
    System.out.println("Tolerance = " + tol);

    int step = 0;
    double currentError = 0.0;

    // The global problem error estimator:
    ZZBDErrorEstimator zz = new ZZBDErrorEstimator();
    zz.setModel((GFemModel) this.simulationManager.getGlobalLocalDataManager().getGlobalModel());
    zz.setAsymptoticProblem(true);

    // The global elements crossed by the crack:
    ArrayList<Element> crackedElements = this.getCrackedElements();

    // To be used in the enriched global problem:
    ArrayList<Node> enrichedNodes = new ArrayList<Node>();
    for (Element e : crackedElements) {
      for (ElementNode n : e.getIncidence()) {
        Node node = n.getNode();
        if (!enrichedNodes.contains(node)) {
          enrichedNodes.add(node);
        }

      }
    }
    this.simulationManager.setGlobalEnrichedNodes(enrichedNodes);

    // The boundary of the cracked elements:
    ArrayList<Element> initialBoundary = this.getBoundaryLayer(crackedElements);

    // The initial local domain:
    ArrayList<Element> localDomain = new ArrayList<Element>();
    localDomain.addAll(crackedElements);
    localDomain.addAll(initialBoundary);

    // The error in the initial local domain:
    double initialError = zz.getEstimatedError(localDomain);
    initialError = initialError * initialError;
    System.out.println(" STEP 1: ERROR = " + initialError);

    // If the error is less than the tolerance:
    if (initialError < tol) {

      do {

        step++;

        // The additional boundary layer:
        ArrayList<Element> boundaryLayer = this.getBoundaryLayer(localDomain);

        // Sorting the element list by the error:
        this.sortByError(boundaryLayer);

        // Finding the highest error:
        Element highestElement = null;

        highestElement = boundaryLayer.get(boundaryLayer.size() - 1);

        // Adding the element in the local domain:
        localDomain.add(highestElement);

        // Recalculating the error in the local domain:
        currentError = zz.getEstimatedError(localDomain);

        currentError = currentError * currentError;
        System.out.println("STEP " + (step + 1) + ": ERROR = " + currentError);

        // Cheking the tolerance:
      } while (currentError < tol);

    }

    // Selecting the global nodes to be enriched:
    // this.selectGlobalEnrichedNodes(localDomain);

    return localDomain;
  }

  /**
   * This method identifies the local domain returning a list of global
   * elements. These elements are adaptively selected using the ZZ-BD error
   * estimator. Works only for 2-D Linear Elastic Fracture Mechanics models.
   * 
   * @author Gabriela Fonseca
   */
  public ArrayList<Element> getLocalDomain_A2Percentage() {

    System.out.println("\nStarting the local domain calculation...");

    double globalProblemEstError = this.simulationManager.getGlobalLocalDataManager().getGlobalProblemEstError();
    System.out.println("\n Global estimated error in the global problem = " + globalProblemEstError);

    // The percentage of the global error:
    double errorParam = this.simulationManager.getErrorParam();

    // The error tolerance:
    double tol = errorParam * globalProblemEstError * globalProblemEstError;
    System.out.println("Tolerance = " + tol);

    int step = 0;
    double currentError = 0.0;

    // The global problem error estimator:
    ZZBDErrorEstimator zz = new ZZBDErrorEstimator();
    zz.setModel((GFemModel) this.simulationManager.getGlobalLocalDataManager().getInitialGlobalModel());
    zz.setAsymptoticProblem(true);

    // The global elements crossed by the crack:
    ArrayList<Element> crackedElements = this.getCrackedElements();

    // To be used in the enriched global problem:
    ArrayList<Node> enrichedNodes = new ArrayList<Node>();
    for (Element e : crackedElements) {
      for (ElementNode n : e.getIncidence()) {
        Node node = n.getNode();
        if (!enrichedNodes.contains(node)) {
          enrichedNodes.add(node);
        }

      }
    }
    this.simulationManager.setGlobalEnrichedNodes(enrichedNodes);

    // The boundary of the cracked elements:
    ArrayList<Element> initialBoundary = this.getBoundaryLayer(crackedElements);

    // The initial local domain:
    ArrayList<Element> localDomain = new ArrayList<Element>();
    localDomain.addAll(crackedElements);
    localDomain.addAll(initialBoundary);

    // The error in the initial local domain:
    double initialError = zz.getEstimatedError(localDomain);
    initialError = initialError * initialError;
    System.out.println(" STEP 1: ERROR = " + initialError);

    // If the error is less than the tolerance:
    if (initialError < tol) {

      do {

        step++;

        // The additional boundary layer:
        ArrayList<Element> boundaryLayer = this.getBoundaryLayer(localDomain);

        // Adding the element in the local domain:
        localDomain.addAll(boundaryLayer);

        // Recalculating the error in the local domain:
        currentError = zz.getEstimatedError(localDomain);

        currentError = currentError * currentError;
        System.out.println("STEP " + (step + 1) + ": ERROR = " + currentError);

        // Cheking the tolerance:
      } while (currentError < tol);

    }

    // Selecting the global nodes to be enriched:
    // this.selectGlobalEnrichedNodes(localDomain);

    return localDomain;
  }

  /**
   * This method selects the global nodes to be enriched with the global-local
   * functions.
   * 
   * @author Gabriela Fonseca
   * @since June 8, 2021
   */
  // public void selectGlobalEnrichedNodes(ArrayList<Element> localDomain) {
  // ArrayList<Node> previousList = new ArrayList<Node>();
  //
  // if (simulationManager.isA2Strategy()) {
  //
  // ArrayList<Element> enrZone = this.getCrackedElements();
  //
  // for (Element globalElement : enrZone) {
  // for (ElementNode elemNode : globalElement.getIncidence()) {
  // Node node = elemNode.getNode();
  // if (!previousList.contains(node)) {
  // previousList.add(node);
  // }
  // }
  // }
  //
  // } else {
  // previousList = this.simulationManager.getGlobalEnrichedNodes();
  // }
  //
  // // HEDS of the local domain
  // HalfEdgeDataStructure localDomainHeds =
  // this.simulationManager.getGlobalLocalDataManager().getElementsListHalfEdgeDataStructure(localDomain);
  //
  // // Edges of the local domain
  // LinkedList<Edge> edgesList = localDomainHeds.getEdgesList();
  //
  // LinkedList<Edge> boundaryEdgesList = new LinkedList<Edge>();
  //
  // // Finding the boundary edges:
  // for (Edge edge : edgesList) {
  //
  // for (int j = 0; j < edge.getHalfEdgesList().size(); j++) {
  // HalfEdge hEdge = edge.getHalfEdgesList().get(j);
  // Loop loop = hEdge.getLoop();
  // if (loop == null) {
  // boundaryEdgesList.add(edge);
  // break;
  // }
  // }
  //
  // }
  //
  // // Finding the boundary nodes:
  //
  // for (Element globalElement : localDomain) {
  // for (ElementNode elmNode : globalElement.getIncidence()) {
  // boolean boundaryNode = false;
  // for (Edge boundaryEdge : boundaryEdgesList) {
  //
  // Vertex v1 = boundaryEdge.getVStart();
  // Vertex v2 = boundaryEdge.getVEnd();
  //
  // if (v1.getCoords().equals(elmNode.getNode().getPoint()) ||
  // v2.getCoords().equals(elmNode.getNode().getPoint())) {
  // boundaryNode = true;
  // }
  // }
  //
  // if (!boundaryNode) {
  //
  // if (!previousList.contains(elmNode.getNode())) {
  // previousList.add(elmNode.getNode());
  // }
  //
  // }
  //
  // if (simulationManager.isLins2019()) {
  // // Incluir os nós no contorno global esquerdo - modelo Lins 2019
  // if (elmNode.getNode().getPoint().getX() < 1e-6 ||
  // elmNode.getNode().getPoint().getX() < 1e-6) {
  // if (!previousList.contains(elmNode.getNode())) {
  // previousList.add(elmNode.getNode());
  // }
  // }
  // }
  //
  // }
  // }
  //
  // this.simulationManager.setGlobalEnrichedNodes(previousList);
  //
  // }

  /**
   * Returns a list with global elements for the adaptive local domain.
   * 
   * @author Gabriela Fonseca
   */
  public ArrayList<Element> getGlobalElementsAdaptiveTestsA1_A2() {

    ArrayList<Element> localDomain = new ArrayList<Element>();

    ArrayList<Element> enrZone = new ArrayList<Element>();

    // 1) ENRICHMENT ZONE
    if (simulationManager.getLocalDomainStrategy().equals(GlobalLocalCrackPropagationSimulationManager.EnrichmentZone)) {

      if (simulationManager.isA1Strategy()) {

        enrZone = this.selectEnrichmentZone();
      } else {

        enrZone = this.getCrackedElements();
      }

      // Storing the enrichment zone in the data manager:
      this.simulationManager.getGlobalLocalDataManager().setEnrichmentZoneElements(enrZone);

      ArrayList<Element> boundary = this.getBoundaryLayer(enrZone);
      localDomain.addAll(enrZone);
      localDomain.addAll(boundary);

      this.simulationManager.getGlobalLocalDataManager().setLocalDomain(localDomain);

      // Storing the boundary elements in the data manager:
      simulationManager.getGlobalLocalDataManager().setBoundaryElements(boundary);

    }
    // 2) ENRICHMENT ZONE + 1 LAYER
    else if (simulationManager.getLocalDomainStrategy().equals("EnrichmentZone_1Layer")) {

      if (simulationManager.isA1Strategy()) {

        enrZone = this.selectEnrichmentZone();
      } else {

        enrZone = this.getCrackedElements();
      }

      // Storing the enrichment zone in the data manager:
      this.simulationManager.getGlobalLocalDataManager().getEnrichmentZoneElements().clear();
      this.simulationManager.getGlobalLocalDataManager().setEnrichmentZoneElements(enrZone);

      ArrayList<Element> boundary = this.getBoundaryLayer(enrZone);

      ArrayList<Element> aux1 = new ArrayList<Element>();
      aux1.addAll(enrZone);
      aux1.addAll(boundary);

      ArrayList<Element> boundary2 = this.getBoundaryLayer(aux1);
      localDomain.addAll(aux1);
      localDomain.addAll(boundary2);

      this.simulationManager.getGlobalLocalDataManager().setLocalDomain(localDomain);

      simulationManager.getGlobalLocalDataManager().getBoundaryElements().clear();
      simulationManager.getGlobalLocalDataManager().getBoundaryElements().addAll(boundary2);

    }
    // 3) ENRICHMENT ZONE + 2 LAYERS
    else if (simulationManager.getLocalDomainStrategy().equals("EnrichmentZone_2Layers")) {

      if (simulationManager.isA1Strategy()) {

        enrZone = this.selectEnrichmentZone();
      } else {

        enrZone = this.getCrackedElements();
      }

      // Storing the enrichment zone in the data manager:
      this.simulationManager.getGlobalLocalDataManager().getEnrichmentZoneElements().clear();
      this.simulationManager.getGlobalLocalDataManager().setEnrichmentZoneElements(enrZone);

      ArrayList<Element> boundary = this.getBoundaryLayer(enrZone);

      ArrayList<Element> aux1 = new ArrayList<Element>();
      aux1.addAll(enrZone);
      aux1.addAll(boundary);

      ArrayList<Element> boundary2 = this.getBoundaryLayer(aux1);

      ArrayList<Element> aux2 = new ArrayList<Element>();
      aux2.addAll(aux1);
      aux2.addAll(boundary2);

      ArrayList<Element> boundary3 = this.getBoundaryLayer(aux2);
      localDomain.addAll(aux2);
      localDomain.addAll(boundary3);

      this.simulationManager.getGlobalLocalDataManager().setLocalDomain(localDomain);

      simulationManager.getGlobalLocalDataManager().getBoundaryElements().clear();
      simulationManager.getGlobalLocalDataManager().getBoundaryElements().addAll(boundary3);
    }

    // 4) ENRICHMENT ZONE + 3 LAYERS
    else if (simulationManager.getLocalDomainStrategy().equals("EnrichmentZone_3Layers")) {

      if (simulationManager.isA1Strategy()) {

        enrZone = this.selectEnrichmentZone();
      } else {

        enrZone = this.getCrackedElements();
      }

      // Storing the enrichment zone in the data manager:
      this.simulationManager.getGlobalLocalDataManager().getEnrichmentZoneElements().clear();
      this.simulationManager.getGlobalLocalDataManager().setEnrichmentZoneElements(enrZone);

      ArrayList<Element> boundary = this.getBoundaryLayer(enrZone);

      ArrayList<Element> aux1 = new ArrayList<Element>();
      aux1.addAll(enrZone);
      aux1.addAll(boundary);

      ArrayList<Element> boundary2 = this.getBoundaryLayer(aux1);

      ArrayList<Element> aux2 = new ArrayList<Element>();
      aux2.addAll(aux1);
      aux2.addAll(boundary2);

      ArrayList<Element> boundary3 = this.getBoundaryLayer(aux2);

      ArrayList<Element> aux3 = new ArrayList<Element>();
      aux3.addAll(aux2);
      aux3.addAll(boundary3);

      ArrayList<Element> boundary4 = this.getBoundaryLayer(aux3);
      localDomain.addAll(aux3);
      localDomain.addAll(boundary4);

      this.simulationManager.getGlobalLocalDataManager().setLocalDomain(localDomain);

      simulationManager.getGlobalLocalDataManager().getBoundaryElements().clear();
      simulationManager.getGlobalLocalDataManager().getBoundaryElements().addAll(boundary4);
    }

    // 4) ENRICHMENT ZONE + 4 LAYERS
    else if (simulationManager.getLocalDomainStrategy().equals("EnrichmentZone_4Layers")) {

      if (simulationManager.isA1Strategy()) {

        enrZone = this.selectEnrichmentZone();
      } else {

        enrZone = this.getCrackedElements();
      }

      // Storing the enrichment zone in the data manager:
      this.simulationManager.getGlobalLocalDataManager().getEnrichmentZoneElements().clear();
      this.simulationManager.getGlobalLocalDataManager().setEnrichmentZoneElements(enrZone);

      ArrayList<Element> boundary = this.getBoundaryLayer(enrZone);

      ArrayList<Element> aux1 = new ArrayList<Element>();
      aux1.addAll(enrZone);
      aux1.addAll(boundary);

      ArrayList<Element> boundary2 = this.getBoundaryLayer(aux1);

      ArrayList<Element> aux2 = new ArrayList<Element>();
      aux2.addAll(aux1);
      aux2.addAll(boundary2);

      ArrayList<Element> boundary3 = this.getBoundaryLayer(aux2);

      ArrayList<Element> aux3 = new ArrayList<Element>();
      aux3.addAll(aux2);
      aux3.addAll(boundary3);

      ArrayList<Element> boundary4 = this.getBoundaryLayer(aux3);

      ArrayList<Element> aux4 = new ArrayList<Element>();
      aux4.addAll(aux3);
      aux4.addAll(boundary4);

      ArrayList<Element> boundary5 = this.getBoundaryLayer(aux4);
      localDomain.addAll(aux4);
      localDomain.addAll(boundary5);

      this.simulationManager.getGlobalLocalDataManager().setLocalDomain(localDomain);

      simulationManager.getGlobalLocalDataManager().getBoundaryElements().clear();
      simulationManager.getGlobalLocalDataManager().getBoundaryElements().addAll(boundary5);
    }

    //// Setting the nodes to be enriched with the global-local functions:
    // ONLY FOR A2 GUPTA

    if (this.simulationManager.isA2Gupta()) {

      ArrayList<Node> enrichedNodes = new ArrayList<Node>();

      for (Element globalElement : enrZone) {
        for (ElementNode elemNode : globalElement.getIncidence()) {
          Node node = elemNode.getNode();
          if (!enrichedNodes.contains(node)) {
            enrichedNodes.add(node);
          }
        }
      }

      this.simulationManager.setGlobalEnrichedNodes(enrichedNodes);

    }

    return localDomain;

  }

  /**
   * This method identifies the local domain returning a list of global
   * elements. These elements are adaptivily selected using the ZZ-BD error
   * estimator. Works only for 2-D Linear Elastic Fracture Mechanics models. The
   * enrichment zone corresponds to the global elements intersected by the
   * crack.
   * 
   * @author Gabriela Fonseca
   */
  public ArrayList<Element> getGlobalElementsAdaptiveCycles() {

    System.out.println("\nStarting the local domain calculation...");

    int step = 0;
    // A list of global elements corresponding to the local domain:
    ArrayList<Element> localDomain = new ArrayList<Element>();

    ArrayList<Element> enrichmentZone = this.getCrackedElements();

    // Storing the enrichment zone in the data manager:
    this.simulationManager.getGlobalLocalDataManager().setEnrichmentZoneElements(enrichmentZone);

    // Setting the nodes to be enriched with global-local functions:
    ArrayList<Node> nodesToBeEnriched = new ArrayList<Node>();
    for (Element e : enrichmentZone) {
      for (ElementNode elmNode : e.getIncidence()) {
        Node n = elmNode.getNode();
        if (!nodesToBeEnriched.contains(n)) {
          nodesToBeEnriched.add(n);
        }
      }
    }
    simulationManager.setGlobalEnrichedNodes(nodesToBeEnriched);

    System.out.println("\nElements in the enrichment zone = " + enrichmentZone.size());

    ZZBDErrorEstimator zz = new ZZBDErrorEstimator();
    zz.setModel((GFemModel) this.simulationManager.getGlobalLocalDataManager().getGlobalModel());

    // The total error in the enrichment zone:
    double enrZoneError = zz.getEstimatedError(enrichmentZone);
    System.out.println("Error in the enrichment zone = " + enrZoneError);

    double relativeErrorEZ = zz.getExactRelativeError(enrichmentZone);
    System.out.println("Relative error (exact) in the enrichment zone = " + relativeErrorEZ);

    // The initial boundary layer around the enrichment zone:
    ArrayList<Element> initialboundaryLayer = this.getBoundaryLayer(enrichmentZone);

    // Storing the boundary elements in the data manager:
    this.simulationManager.getGlobalLocalDataManager().setBoundaryElements(initialboundaryLayer);

    // The total error in the boundary layer:
    double initialBoundaryError = zz.getEstimatedError(initialboundaryLayer);

    // The initial local domain: the smallest one:
    ArrayList<Element> initialLocalDomain = new ArrayList<Element>();
    initialLocalDomain.addAll(enrichmentZone);
    initialLocalDomain.addAll(initialboundaryLayer);

    // The ratio between the boundary and enrichment zone errors: adaptivity
    // criterion
    double ratio = initialBoundaryError / enrZoneError;
    System.out.println("\nStep " + (step + 1) + " : Boundary error (" + initialboundaryLayer.size() + ") = " + initialBoundaryError + ", ratio = " + ratio);

    double relativeErrorB = zz.getEstimatedRelativeError(initialboundaryLayer);
    System.out.println("Relative error (estimated) in the boundary = " + relativeErrorB);
    // The current local domain:
    localDomain = initialLocalDomain;

    return localDomain;
  }

  /**
   * Selects the elements and nodes intersecting the crack segment.
   * 
   * @author Gabriela Fonseca
   */
  public ArrayList<Element> getGlobalElementsForAdaptiveLocalModel() {

    ArrayList<Element> globalElementsForLocalModel = new ArrayList<Element>();

    ArrayList<Node> globalCrackedNodes = new ArrayList<Node>();

    // LINS 2019:
    if (simulationManager.isLins2019()) {

      ArrayList<Node> crackNodes = this.getCrackedNodes();

      for (Node node : crackNodes) {

        ArrayList<Element> cloud = simulationManager.getGlobalLocalDataManager().getGlobalNodeCloud(node);
        for (Element auxElem : cloud) {
          int cont = 0;

          if (!globalElementsForLocalModel.contains(auxElem)) {
            globalElementsForLocalModel.add(auxElem);

            // Checar zona de enr. ou contorno:
            for (ElementNode elmN : auxElem.getIncidence()) {
              Node n = elmN.getNode();

              double h = auxElem.getIncidence().get(0).getNode().getY() - auxElem.getIncidence().get(2).getNode().getY();
              h = Math.abs(h);

              double x = n.getX();
              double y = n.getY();

              double limInfY = 0.5 - h;
              double limSupY = 0.5 + h;

              double checkXSup = 0.5 - x;

              double checkYInf = y - limInfY;
              double checkYSup = limSupY - y;

              // Apenas os nós atravessados pela trinca
              if (checkXSup > 0.0 || Math.abs(checkXSup) < 1e-6) {  // x<=0.5
                if (checkYInf > 0.0 || Math.abs(checkYInf) < 1e-6) { // y>=0.5-h
                  if (checkYSup > 0.0 || Math.abs(checkYSup) < 1e-6) { // y<=0.5+h
                    cont++;

                  }
                }

              }

            }

            if (cont == 4) {
              // TODOS OS NÓS DENTRO DOS LIMITES: ZONA DE ENRIQUECIMENTO
              if (!simulationManager.getGlobalLocalDataManager().getEnrichmentZoneElements().contains(auxElem)) {
                simulationManager.getGlobalLocalDataManager().getEnrichmentZoneElements().add(auxElem);
              }
            }

            else {
              // NEM TODOS OS NÓS DENTRO DOS LIMITES: CONTORNO

              if (!simulationManager.getGlobalLocalDataManager().getBoundaryElements().contains(auxElem)) {
                simulationManager.getGlobalLocalDataManager().getBoundaryElements().add(auxElem);
              }
            }

          }
        }

      }

    }

    else {
      // NOT LINS 2019:

      ArrayList<IPoint3d> allFirstPoints = ((GlobalLocalCrackPropagationSimulationManager) simulationManager).getListOfFirstPoints();

      ArrayList<IPoint3d> allLastPoints = ((GlobalLocalCrackPropagationSimulationManager) simulationManager).getListOfLastPoints();

      for (int i = 0; i < allFirstPoints.size(); i++) {
        IPoint3d auxFirstPoint = allFirstPoints.get(i);
        IPoint3d auxLastPoint = allLastPoints.get(i);

        for (Element globalElement : simulationManager.getGlobalLocalDataManager().getGlobalModel().getElementsList()) {

          boolean crackTipInsideElement = false;
          boolean crackSegmentIntersectsElement = false;

          ArrayList<IPoint3d> globalVertices = globalElement.getVertices2();

          if (ComputationalGeometry.isPointInPolygon(auxFirstPoint, globalVertices) || ComputationalGeometry.isPointInPolygonByRayCast2(globalVertices, auxLastPoint)) {
            crackTipInsideElement = true;
          }

          if (!crackTipInsideElement) {
            ArrayList<ElementNode> incidence = globalElement.getIncidence();

            for (int j = 0; j < incidence.size(); j++) {
              if (j != incidence.size() - 1) {

                if (ComputationalGeometry.intersects(auxFirstPoint, auxLastPoint, incidence.get(j), incidence.get(j + 1))) {
                  crackSegmentIntersectsElement = true;
                  break;
                }
              } else {
                if (ComputationalGeometry.intersects(auxFirstPoint, auxLastPoint, incidence.get(j), incidence.get(0))) {
                  crackSegmentIntersectsElement = true;
                  break;
                }
              }
            }
          }

          if (crackTipInsideElement || crackSegmentIntersectsElement) {
            if (!globalElementsForLocalModel.contains(globalElement)) {
              globalElementsForLocalModel.add(globalElement);

              if (!simulationManager.getGlobalLocalDataManager().getEnrichmentZoneElements().contains(globalElement)) {
                simulationManager.getGlobalLocalDataManager().getEnrichmentZoneElements().add(globalElement);
              }

            }

            for (ElementNode auxElmNode : globalElement.getIncidence()) {
              Node auxNode = auxElmNode.getNode();
              if (!globalCrackedNodes.contains(auxNode)) {
                globalCrackedNodes.add(auxNode);
              }
            }

          }
        }
      }

      for (Node node : globalCrackedNodes) {
        ArrayList<Element> cloud = simulationManager.getGlobalLocalDataManager().getGlobalNodeCloud(node);

        for (Element auxElement : cloud) {
          if (!globalElementsForLocalModel.contains(auxElement)) {
            globalElementsForLocalModel.add(auxElement);

            if (!simulationManager.getGlobalLocalDataManager().getBoundaryElements().contains(auxElement)
                && !simulationManager.getGlobalLocalDataManager().getEnrichmentZoneElements().contains(auxElement)) {
              this.simulationManager.getGlobalLocalDataManager().getBoundaryElements().add(auxElement);
            }

          }

        }

      }

    }

    return globalElementsForLocalModel;

  }

  /**
   * Returns a Half Edge Data Structure (HEDS) of the adaptive local problem,
   * after mesh refinement using Transfinite Mapping (TFM).
   * 
   * @author Gabriela Fonseca
   * @return localProblemHeds HalfEdgeDataStructure of the local problem.
   */
  public HalfEdgeDataStructure getLocalModelTfmHeds() {

    // GMF Domínio local na interface gráfica
    //
    this.getGlobalElementsForLocalModel();
    ArrayList<Element> globalElements = simulationManager.getGlobalLocalDataManager().getLocalDomain();

    // System.out.println("Elementos globais selecionados:");
    // for (Element e : globalElements) {
    // System.out.println(e.getLabel());
    // }

    HalfEdgeDataStructure globalElementsHeds = simulationManager.getGlobalLocalDataManager().getElementsListHalfEdgeDataStructure(globalElements);

    // Divide the edges
    for (int i = 0; i < globalElementsHeds.getEdgesList().size(); i++) {
      Edge auxEdge = globalElementsHeds.getEdgesList().get(i);
      Divisions.setNumberOfDivisions(auxEdge, simulationManager.getDivisionsNumber());

    }

    // Generates the mesh through TFM
    TransfiniteMapping tfm = new TransfiniteMapping(globalElementsHeds);
    tfm.generateMesh();

    HalfEdgeDataStructure localProblemHeds = tfm.getNewDataStructure();

    // System.out.println(localProblemHeds.getSummary());

    return localProblemHeds;

  }

  /**
   * Fills the "GLOBAL_ELEMENT" field for each element that belongs to a local
   * model, stating the corresponding global (or "father") element.
   * 
   * @author Gabriela Fonseca
   */
  public void setGlobalElement() {

    for (Model localModel : simulationManager.getGlobalLocalDataManager().getLocalModelsList()) {
      for (Element localElement : localModel.getElementsList()) {

        // GMF Global Elements
        // for (Element globalElement : this.getGlobalElementsForLocalModel()) {
        for (Element globalElement : simulationManager.getGlobalLocalDataManager().getLocalDomain()) {
          int cont = 0;

          ArrayList<IPoint3d> globalElementVertices = globalElement.getVertices2();

          for (int i = 0; i < localElement.getVertices2().size(); i++) {
            IPoint3d localVertex = localElement.getVertices2().get(i);

            // localElement is not contained in globalElement if at least one
            // vertex is outside the polygon defined by the globalElement
            // vertices.
            if (!ComputationalGeometry.isPointInOrOnPolygonByRayCast2(globalElementVertices, localVertex)) {
              cont++;
            }

          }

          if (cont == 0) {
            localElement.setElementValues("GLOBAL_ELEMENT", globalElement);
            break;

          }
        }

      }

    }
  }

  /**
   * Sets the field which determines the type of boundary conditions to be
   * transferred to the edges of a local element. The numbering follows the
   * order of the element's incidence.
   * 
   * @author Gabriela Fonseca
   */
  public void setBoundaryInformation() {

    for (Model localModel : simulationManager.getGlobalLocalDataManager().getLocalModelsList()) {

      for (Element localElement : localModel.getElementsList()) {

        ArrayList<Integer> boundaryInformation = new ArrayList<Integer>();

        // Heds of the local element
        HalfEdgeDataStructure localElementHeds = simulationManager.getGlobalLocalDataManager().getElementHalfEdgeDataStructure(localElement);

        // All the edges of the local element
        LinkedList<Edge> localElementEdges = localElementHeds.getEdgesList();

        // All the boundary edges of the local models
        ArrayList<ArrayList<Edge>> allLocalModelBoundaryEdges = simulationManager.getGlobalLocalDataManager().getAllLocalModelsBoundaryEdges();

        // All the boundary edges of the global model
        ArrayList<Edge> allGlobalModelBoundaryEdges = simulationManager.getGlobalLocalDataManager().getGlobalModelBoundaryEdges();

        for (Edge localEdge : localElementEdges) {

          for (ArrayList<Edge> localModelBoundaryEdges : allLocalModelBoundaryEdges) {

            // If the edge does not belong to the local boundary, it will not
            // receive the boundary conditions from the global problem:
            if (!this.isLocalBoundaryEdge(localEdge, localModelBoundaryEdges)) {
              boundaryInformation.add(0);

              // If the edge belongs to the local boundary, check if it also
              // belongs to the global boundary:
            } else {

              IPoint3d localPIni = localEdge.getVerticesList().get(0).getCoords();
              IPoint3d localPFin = localEdge.getVerticesList().get(1).getCoords();

              boolean isOuterEdge = false;
              for (Edge globalBoundaryEdge : allGlobalModelBoundaryEdges) {

                IPoint3d globalPIni = globalBoundaryEdge.getVerticesList().get(0).getCoords();
                IPoint3d globalPFin = globalBoundaryEdge.getVerticesList().get(1).getCoords();

                if (ComputationalGeometry.isPointOnStraightLine(localPIni, globalPIni, globalPFin) && ComputationalGeometry.isPointOnStraightLine(localPFin, globalPIni, globalPFin)) {
                  isOuterEdge = true;
                  break;
                }
              }
              // If the edge belongs to the global boundary, it will not receive
              // the boundary conditions from the global problem.
              if (isOuterEdge) {
                boundaryInformation.add(0);
                // If the edge does not belong to the global boundary, it will
                // receive the boundary conditions from the global problem.
              } else if (!isOuterEdge) {
                boundaryInformation.add(simulationManager.getBoundaryInformationNumber());
              }
            }

          }

        }
        localElement.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation);
        System.out.println(localElement.getLabel() + " BI = " + boundaryInformation.get(0) + " " + boundaryInformation.get(1) + " " + boundaryInformation.get(2) + " " + boundaryInformation.get(3));

      }
    }

  }

  /**
   * Checks whether an edge belongs to the set of boundary edges of a local
   * model.
   * 
   * @author Gabriela Fonseca
   * @param localEdge The edge to be checked
   * @param localModelBoundaryEdgesList The boundary edges set
   * @return <code>true</code> if the edge belongs to the set or
   *         <code>false</code> otherwise.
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

  /**
   * Sets the "GLOBAL_ELEMENT" and "BOUNDARY_INFORMATION" of each local element.
   * Modified in 01/21
   * 
   * @author Gabriela Fonseca
   */
  public void setGlobalElementAndBoundaryInfo() {

    for (Model localModel : simulationManager.getGlobalLocalDataManager().getLocalModelsList()) {

      // The HalfEdgeDataStructure of the local model
      HalfEdgeDataStructure localHeds = simulationManager.getGlobalLocalDataManager().getModelHalfEdgeDataStructure(localModel);

      // The boundary edges of the global model
      ArrayList<Edge> allGlobalModelBoundaryEdges = simulationManager.getGlobalLocalDataManager().getGlobalModelBoundaryEdges();

      for (int a = 0; a < localModel.getElementsList().size(); a++) {

        Element localElement = localModel.getElementsList().get(a);

        // Setting the kappa parameter (if pre-defined):

        if (!this.simulationManager.isTransferExactStresses()) {
          if (!this.simulationManager.isKappaCalculation()) {
            double kappa = this.simulationManager.getKappaParameter();
            localElement.setElementValues(GFemElement.KAPPA_PARAMETER, kappa);
          } else {
            localElement.setElementValues(GFemElement.KAPPA_PARAMETER, 0.0);
          }
        }

        ArrayList<Boolean> boundaryInformation = new ArrayList<Boolean>(localElement.getIncidence().size());

        // 1) Setting the GLOBAL_ELEMENT:

        for (Element globalElement : simulationManager.getGlobalLocalDataManager().getLocalDomain()) {

          int cont = 0;

          ArrayList<IPoint3d> globalElementVertices = globalElement.getVertices2();

          for (int i = 0; i < localElement.getVertices2().size(); i++) {
            IPoint3d localVertex = localElement.getVertices2().get(i);

            // localElement is not contained in globalElement if at least one
            // vertex is outside the polygon defined by the globalElement
            // vertices.
            if (!ComputationalGeometry.isPointInOrOnPolygonByRayCast2(globalElementVertices, localVertex)) {
              cont++;
            }

          }

          if (cont == 0) {
            localElement.setElementValues(GFemElement.GLOBAL_ELEMENT, globalElement);
            break;

          }
        }

        // 2) Setting the BOUNDARY_INFORMATION:

        LinkedList<Edge> localElementEdges = localHeds.getEdges(localHeds.getFacesList().get(a));

        for (Edge localEdge : localElementEdges) {

          // Select the local edges outside the global boundary:

          Boolean isLocalBoundaryEdge = false;
          for (int j = 0; j < localEdge.getHalfEdgesList().size(); j++) {
            HalfEdge halfEdge = localEdge.getHalfEdgesList().get(j);
            Loop loop = halfEdge.getLoop();
            if (loop == null) {
              isLocalBoundaryEdge = true;
              break;
            }
          }

          if (!isLocalBoundaryEdge) {
            // Not a boundary edge in the local model
            boundaryInformation.add(false);

          } else {

            // The current edge is a boundary edge in the local model.
            // Check if it also belongs to the global boundary

            IPoint3d localPIni = localEdge.getVerticesList().get(0).getCoords();
            IPoint3d localPFin = localEdge.getVerticesList().get(1).getCoords();

            boolean isOuterEdge = false;
            for (Edge globalBoundaryEdge : allGlobalModelBoundaryEdges) {

              IPoint3d globalPIni = globalBoundaryEdge.getVerticesList().get(0).getCoords();
              IPoint3d globalPFin = globalBoundaryEdge.getVerticesList().get(1).getCoords();

              if (ComputationalGeometry.isPointOnStraightLine(localPIni, globalPIni, globalPFin) && ComputationalGeometry.isPointOnStraightLine(localPFin, globalPIni, globalPFin)) {
                isOuterEdge = true;
                break;
              }
            }

            if (isOuterEdge) {

              // If the local edge belongs to the global boundary, the
              // boundary
              // conditions will not be imposed:
              boundaryInformation.add(false);

            } else if (!isOuterEdge) {

              // If the local edge does not belongs to the global boundary,
              // the
              // boundary conditions will be imposed:
              boundaryInformation.add(true);

            }

          }
        }
        localElement.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation);

      }
    }
  }

  /**
   * Fills the "LOCAL_ELEMENTS" field for the local model's elements in the
   * second stage of Global-Local analysis. Each local element is defined as his
   * own local element.
   * 
   * @author Gabriela Fonseca
   */
  public void setLocalElementsStage2() {

    for (Model localModel : simulationManager.getGlobalLocalDataManager().getLocalModelsList()) {

      for (Element localElement : localModel.getElementsList()) {

        if (simulationManager.isTransferExactStresses()) {
          ((GFemElement) localElement).setTransferExactStresses(true);
        }

        ArrayList<Element> localElements = new ArrayList<Element>();
        localElements.add(localElement);
        ((Element) localElement).setElementValues("LOCAL_ELEMENTS", localElements);
      }

    }

  }

  /**
   * This method removes the cloned degenerations when have a extra "init()" in
   * the elements to set global and local elements in the degenerations. Method
   * to GlobalLocalDegeneration and
   * GlobalLocalPhysicallyNonlinearSimulationManager.
   * 
   * @author Larissa Novelli
   */
  public void removeDegenerationsReferExtraInitLocalModel() {

    for (Model localModel : simulationManager.getGlobalLocalDataManager().getLocalModelsList()) {

      for (Element localElement : localModel.getElementsList()) {

        ArrayList<Degeneration> degList = localElement.getDegenerations();
        ArrayList<Degeneration> newDegList = new ArrayList<Degeneration>();

        int numberDegOriginal = ((GFemElement) localElement).getIntegrationOrder()[0] * ((GFemElement) localElement).getIntegrationOrder()[1];
        for (int i = 0; i < numberDegOriginal; i++) {
          newDegList.add(degList.get(i));
        }
        degList.clear();
        for (int i = 0; i < numberDegOriginal; i++) {
          degList.add(newDegList.get(i));
        }
      }
    }
  }

  /**
   * Adds a list of cracks to the local adaptive model.
   *
   * @param listOfCracks A list with NewLefmCrackGrowthByGfem cracks
   * @author Gabriela Fonseca
   */
  public void addListOfCracks(ArrayList<NewLefmCrackGrowthByGfem> listOfCracks) {

    GFemModel localModel = (GFemModel) simulationManager.getGlobalLocalDataManager().getLocalModelsList().get(0);

    for (int i = 0; i < listOfCracks.size(); i++) {

      NewLefmCrackGrowthByGfem crack = listOfCracks.get(i);
      ((GFemModel) localModel).getDiscontinuitiesNewLefmCrack().add(crack);
      ((GFemModel) localModel).setDiscontinuityType(NewLefmCrackGrowthByGfem.class.getSimpleName());
      crack.setGlobalModel(simulationManager.getGlobalLocalDataManager().getGlobalModel());
      crack.setEvaluationModel(simulationManager.getEvaluationModel());

      // Sets the key to enable the crack enrichment functions (only for the
      // last crack of the list):

      if (((GlobalLocalCrackPropagationSimulationManager) simulationManager).getSingleOrDoubleCrackTip() == 1) {
        if (i == listOfCracks.size() - 1) {

          crack.setLastCrack(true);
        }
      } else if (((GlobalLocalCrackPropagationSimulationManager) simulationManager).getSingleOrDoubleCrackTip() == 2) {
        if (i == listOfCracks.size() - 1 || i == listOfCracks.size() - 2) {
          crack.setLastCrack(true);
        }
      }

      crack.buildNotch();
    }

    this.setUpElmsWithKinks(listOfCracks);
    this.enrichingNodesElmsWithKink(listOfCracks);
  }

  /**
   * Returns a Half Edge Data Structure (HEDS) of the adaptive local problem,
   * after mesh refinement using Point Based Mesh (PBM).
   * <p>
   * This method is not finished - GMF.
   * 
   * @author Gabriela Fonseca
   * @return localProblemHeds HalfEdgeDataStructure of the local problem.
   */
  public HalfEdgeDataStructure getLocalModelPbmHeds() {

    this.getGlobalElementsForLocalModel();
    ArrayList<Element> globalElements = simulationManager.getGlobalLocalDataManager().getLocalDomain();
    HalfEdgeDataStructure globalElementsHeds = simulationManager.getGlobalLocalDataManager().getElementsListHalfEdgeDataStructure(globalElements);

    // Mesh refinement around the crack tip
    IPoint3d point = new IPoint3d(250.0, 250.0, 0.0);

    ArrayList<IPoint3d> list = new ArrayList<IPoint3d>();
    list.add(point);

    // Point based mesh parameters
    double range = 1;
    double size = 0.4;
    double rate = 0.2;
    double smoothLevel = 1.0;

    LineBasedMesh lbm = new LineBasedMesh(globalElementsHeds, list, range, size, rate, smoothLevel);

    lbm.generateMesh();

    HalfEdgeDataStructure localProblemHeds = lbm.getNewDataStructure();
    // System.out.println(localProblemHeds.getSummary());

    return localProblemHeds;

  }

  /**
   * This method removes the cloned degenerations from the local elements.
   * 
   * @author Gabriela Fonseca
   */
  public void removeDegenerations() {
    Model localModel = simulationManager.getGlobalLocalDataManager().getLocalModelsList().get(0);

    for (Element localElement : localModel.getElementsList()) {

      ArrayList<Degeneration> degList = localElement.getDegenerations();
      Degeneration deg = degList.get(0);
      degList.clear();
      // The list will contain only one degeneration - to be cloned later in the
      // "init()" method of
      // GfemElement class.
      degList.add(deg);

    }
  }

  /**
   * Returns the global element that contains the crack tip point. This method
   * uses the second crack tip only.
   * 
   * @author Gabriela Fonseca
   * @return The crack tip element.
   */
  public Element getCrackTipElement() {

    Element lastCrackTipElement = null;

    IPoint3d lastCrackTip = simulationManager.getInitialSecondPoint();

    ListIterator<Element> elements = simulationManager.getGlobalLocalDataManager().getGlobalModel().getElementsList().listIterator();

    while (elements.hasNext()) {
      Element globalElement = elements.next();

      // First crack tip
      if (ComputationalGeometry.isPointInOrOnPolygon(new IPoint3d(lastCrackTip.getX(), lastCrackTip.getY()), globalElement.getVertices())) {
        lastCrackTipElement = globalElement;
        break;
      }

    }
    return lastCrackTipElement;
  }

  /**
   * Adds the initial notch of a LEFM Crack Propagation analysis.
   *
   * @author Gabriela Fonseca
   */
  public void addInitialNotch() {

    Model localModel = simulationManager.getGlobalLocalDataManager().getLocalModelsList().get(0);
    NewLefmCrackGrowthByGfem firstCrack = new NewLefmCrackGrowthByGfem(simulationManager.getInitialFirstPoint(), simulationManager.getInitialSecondPoint(), "D0", localModel,
        simulationManager.getInitialFirstTheta(), simulationManager.getInitialSecondTheta(), simulationManager.getFracModes(), simulationManager.getInteractIntegRadiusMultiplier(),
        simulationManager.getSingleOrDoubleCrackTip(), simulationManager.getCrackIncrement(), simulationManager.isSubdivisionIntegration(), simulationManager.isGeometricalEnrichment(),
        simulationManager.getEnrichmentRadius(), simulationManager.isOnlyODenrichments(), simulationManager.isLins2019(), simulationManager.isGfemAnalysis(), simulationManager.getLinsMinimal3Edges(),
        simulationManager.getLinsMinimal1Edge());

    firstCrack.setSmallGeometricalEnrichment(simulationManager.isSmallGeometricalEnrichment());

    ((GFemModel) localModel).getDiscontinuitiesNewLefmCrack().add(firstCrack);
    ((GFemModel) localModel).setDiscontinuityType(NewLefmCrackGrowthByGfem.class.getSimpleName());

    if (simulationManager.isAdaptiveLocalModel() || simulationManager.isAdaptiveLEFMAnalysis()) {
      firstCrack.setGlobalModel(simulationManager.getGlobalLocalDataManager().getGlobalModel());
      firstCrack.setEvaluationModel(simulationManager.getEvaluationModel());
      firstCrack.setLastCrack(true);
      firstCrack.setInitialNotch(true);
      firstCrack.buildNotch();

    } else {
      // firstCrack.setAdaptiveLocalModel(false);
      firstCrack.buildNotch();
    }

  }

  /**
   * Configuration of the numerical integration data manager for each local
   * model.
   * 
   * @param localModel
   * @author Bruna Caroline
   */
  public void setUpNumericalIntegrationDataManager(GFemModel localModel) {
    NumericalIntegrationDataManager numIntegrationDM = new NumericalIntegrationDataManager(localModel);
    NumericalIntegrationDataManager globalNumIntegrationDM;
    globalNumIntegrationDM = simulationManager.getGlobalLocalDataManager().getGlobalModel().getNumericalIntegrationDataManager();

    String splitRedefinitionType = globalNumIntegrationDM.getSplitRedefinition().getClass().getSimpleName();
    NumericalIntegrationRedefinition splitStrategy = null;
    splitStrategy = NumericalIntegrationRedefinition.createInstance(splitRedefinitionType);
    numIntegrationDM.setSplitRedefinition(splitStrategy);
    splitStrategy.setModel(localModel);
    splitStrategy.setIPNumber(globalNumIntegrationDM.getSplitRedefinition().getIPNumber());

    String crackTipRedefinitionType = globalNumIntegrationDM.getCrackTipRedefinition().getClass().getSimpleName();
    NumericalIntegrationRedefinition crackTipStrategy = null;
    crackTipStrategy = NumericalIntegrationRedefinition.createInstance(crackTipRedefinitionType);
    numIntegrationDM.setCrackTipRedefinition(crackTipStrategy);
    crackTipStrategy.setModel(localModel);
    crackTipStrategy.setIPNumber(globalNumIntegrationDM.getCrackTipRedefinition().getIPNumber());

    localModel.setNumericalIntegrationDataManager(numIntegrationDM);
  }

  /**
   * Sets elements that contains a kink inside.
   * 
   * @param listOfCracks List of discontinuities
   * @author Bruna Caroline
   */
  public void setUpElmsWithKinks(ArrayList<NewLefmCrackGrowthByGfem> listOfCracks) {

    // Single crack tip
    if (simulationManager.getSingleOrDoubleCrackTip() == 1) {
      for (int i = 0; i < (listOfCracks.size() - 1); i++) {
        ListIterator<Element> elemsList = listOfCracks.get(i).getElemDiscontinuity().listIterator();
        while (elemsList.hasNext()) {
          Element elem = elemsList.next();
          if (elem.isCrackTipInside()) {
            elem.setCrackTipInside(false);
            IPoint3d kink = listOfCracks.get(i).getLastPoint();
            listOfCracks.get(i);
            IPoint3d intersection1 = (IPoint3d) elem.getParametricElm().getElementValues(listOfCracks.get(i).getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT);
            if (intersection1.isTheSame(kink)) {
              intersection1 = (IPoint3d) elem.getParametricElm().getElementValues(listOfCracks.get(i).getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT);
            }
            listOfCracks.get(i + 1);
            IPoint3d intersection2 = (IPoint3d) elem.getParametricElm().getElementValues(listOfCracks.get(i + 1).getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT);
            if (intersection2.isTheSame(kink)) {
              intersection2 = (IPoint3d) elem.getParametricElm().getElementValues(listOfCracks.get(i + 1).getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT);
            }
            if (ComputationalGeometry.isPointsCollinear(intersection1, intersection2, kink)) {
              elem.setFullyDivided(true);
              System.out.println("Verifyied kink inside on Element: " + elem.getLabel());
            } else {
              elem.setFullyDivided(true);
              elem.setKinkInside(true);
              elem.setElementValues(NewLefmCrackGrowthByGfem.ELM_KINK_POINT, kink);
              System.out.println("Set kink inside on Element: " + elem.getLabel());
              int[] integrationOrder = { 12, 12, 0 };
              ((ParametricElement) elem).setIntegrationOrder(integrationOrder);
            }
          }
        }
      }
    }

    // Double crack tip
    else {
      for (int i = 0; i < (listOfCracks.size() - 2); i++) {

        // First discontinuity
        if (i == 0) {
          if (listOfCracks.get(i).getFirstPoint().isTheSame(listOfCracks.get(i + 1).getFirstPoint())) {
            ListIterator<Element> elemsList = listOfCracks.get(i).getElemDiscontinuity().listIterator();
            while (elemsList.hasNext()) {
              Element elem = elemsList.next();
              if (elem.isCrackTipInside()) {
                elem.setCrackTipInside(false);
                if (ComputationalGeometry.isPointInPolygon(listOfCracks.get(i).getFirstPoint(), elem.getParametricElm().getIncidence())) {
                  IPoint3d kink = listOfCracks.get(i).getFirstPoint();
                  listOfCracks.get(i);
                  IPoint3d intersection1 = (IPoint3d) elem.getParametricElm().getElementValues(listOfCracks.get(i).getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT);
                  if (intersection1.isTheSame(kink)) {
                    intersection1 = (IPoint3d) elem.getParametricElm().getElementValues(listOfCracks.get(i).getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT);
                  }
                  listOfCracks.get(i + 1);
                  IPoint3d intersection2 = (IPoint3d) elem.getParametricElm().getElementValues(listOfCracks.get(i + 1).getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT);
                  if (intersection2.isTheSame(kink)) {
                    intersection2 = (IPoint3d) elem.getParametricElm().getElementValues(listOfCracks.get(i + 1).getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT);
                  }
                  if (ComputationalGeometry.isPointsCollinear(intersection1, intersection2, kink)) {
                    elem.setFullyDivided(true);
                    System.out.println("Verifyied kink inside on Element: " + elem.getLabel());
                    int[] integrationOrder = { 12, 12, 0 };
                    ((ParametricElement) elem).setIntegrationOrder(integrationOrder);
                  } else {
                    elem.setFullyDivided(true);
                    elem.setKinkInside(true);
                    elem.setElementValues(NewLefmCrackGrowthByGfem.ELM_KINK_POINT, kink);
                    System.out.println("Set kink inside on Element: " + elem.getLabel());
                    int[] integrationOrder = { 12, 12, 0 };
                    ((ParametricElement) elem).setIntegrationOrder(integrationOrder);
                  }
                } else {
                  IPoint3d kink = listOfCracks.get(i).getLastPoint();
                  listOfCracks.get(i);
                  IPoint3d intersection1 = (IPoint3d) elem.getParametricElm().getElementValues(listOfCracks.get(i).getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT);
                  if (intersection1.isTheSame(kink)) {
                    intersection1 = (IPoint3d) elem.getParametricElm().getElementValues(listOfCracks.get(i).getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT);
                  }
                  listOfCracks.get(i + 2);
                  IPoint3d intersection2 = (IPoint3d) elem.getParametricElm().getElementValues(listOfCracks.get(i + 2).getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT);
                  if (intersection2.isTheSame(kink)) {
                    intersection2 = (IPoint3d) elem.getParametricElm().getElementValues(listOfCracks.get(i + 2).getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT);
                  }
                  if (ComputationalGeometry.isPointsCollinear(intersection1, intersection2, kink)) {
                    elem.setFullyDivided(true);
                    System.out.println("Verifyied kink inside on Element: " + elem.getLabel());
                    int[] integrationOrder = { 12, 12, 0 };
                    ((ParametricElement) elem).setIntegrationOrder(integrationOrder);
                  } else {
                    elem.setFullyDivided(true);
                    elem.setKinkInside(true);
                    elem.setElementValues(NewLefmCrackGrowthByGfem.ELM_KINK_POINT, kink);
                    System.out.println("Set kink inside on Element: " + elem.getLabel());
                    int[] integrationOrder = { 12, 12, 0 };
                    ((ParametricElement) elem).setIntegrationOrder(integrationOrder);
                  }
                }
              }
            }
          }
        }
        // Not first discontinuity
        else {
          ListIterator<Element> elemsList = listOfCracks.get(i).getElemDiscontinuity().listIterator();
          while (elemsList.hasNext()) {
            Element elem = elemsList.next();
            if (elem.isCrackTipInside()) {
              elem.setCrackTipInside(false);
              IPoint3d kink = listOfCracks.get(i).getLastPoint();
              listOfCracks.get(i);
              IPoint3d intersection1 = (IPoint3d) elem.getParametricElm().getElementValues(listOfCracks.get(i).getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT);
              listOfCracks.get(i + 2);
              IPoint3d intersection2 = (IPoint3d) elem.getParametricElm().getElementValues(listOfCracks.get(i + 2).getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT);
              if (ComputationalGeometry.isPointsCollinear(intersection1, intersection2, kink)) {
                elem.setFullyDivided(true);
                System.out.println("Verifyied kink inside on Element: " + elem.getLabel());
                int[] integrationOrder = { 12, 12, 0 };
                ((ParametricElement) elem).setIntegrationOrder(integrationOrder);
              } else {
                elem.setFullyDivided(true);
                elem.setKinkInside(true);
                elem.setElementValues(NewLefmCrackGrowthByGfem.ELM_KINK_POINT, kink);
                System.out.println("Set kink inside on Element: " + elem.getLabel());
                int[] integrationOrder = { 12, 12, 0 };
                ((ParametricElement) elem).setIntegrationOrder(integrationOrder);
              }
            }
          }
        }
      }
    }
  }

  /**
   * Enriching nodes on elements with kink inside that have not been enriched
   * before.
   * 
   * @param listOfCracks
   * @author Bruna Caroline
   */
  public void enrichingNodesElmsWithKink(ArrayList<NewLefmCrackGrowthByGfem> listOfCracks) {
    ArrayList<Node> nodesToBeEnrichedWithHeaviside = new ArrayList<Node>();
    ArrayList<Node> oldNodesHeaviside = new ArrayList<Node>();
    ArrayList<Node> oldNodesHeaviside2 = new ArrayList<Node>();

    // Initializing only to set as parameter enrichingNodes method
    ArrayList<Node> nodesToBeEnrichedFirstCrackPoint = new ArrayList<Node>();
    ArrayList<Node> nodesToBeEnrichedLastCrackPoint = new ArrayList<Node>();

    // Single crack tip
    if (simulationManager.getSingleOrDoubleCrackTip() == 1) {
      for (int i = 0; i < (listOfCracks.size() - 1); i++) {
        oldNodesHeaviside = listOfCracks.get(i).getEnrichedNodesByHeaviside();
        ArrayList<Node> oldNodesCrackLastPoint = listOfCracks.get(i + 1).getEnrichedNodesByCrackEnrLastPoint();

        if (oldNodesCrackLastPoint.size() > 0) {
          if (listOfCracks.get(i + 1).getElemDiscontinuity().get(0).isKinkInside()) {
            for (int k = 0; k < listOfCracks.get(i + 1).getElemDiscontinuity().get(0).getIncidence().size(); k++) {
              Node node = listOfCracks.get(i + 1).getElemDiscontinuity().get(0).getIncidence().get(k).getNode();
              if (!oldNodesHeaviside.contains(node) && !oldNodesCrackLastPoint.contains(node)) {
                nodesToBeEnrichedWithHeaviside.add(node);
                oldNodesHeaviside.add(node);
              }
            }
            if (nodesToBeEnrichedWithHeaviside.size() > 0) {
              listOfCracks.get(i + 1).enrichingNodes(nodesToBeEnrichedWithHeaviside, nodesToBeEnrichedFirstCrackPoint, nodesToBeEnrichedLastCrackPoint);
            }
            break;
          }

        } else {
          nodesToBeEnrichedWithHeaviside.clear();
          oldNodesHeaviside2 = listOfCracks.get(i + 1).getEnrichedNodesByHeaviside();

          if (listOfCracks.get(i + 1).getElemDiscontinuity().get(0).isKinkInside()) {
            for (int k = 0; k < listOfCracks.get(i + 1).getElemDiscontinuity().get(0).getIncidence().size(); k++) {
              Node node = listOfCracks.get(i + 1).getElemDiscontinuity().get(0).getIncidence().get(k).getNode();
              if (!oldNodesHeaviside.contains(node) && !oldNodesHeaviside2.contains(node)) {
                nodesToBeEnrichedWithHeaviside.add(node);
                oldNodesHeaviside2.add(node);
              }
            }
            if (nodesToBeEnrichedWithHeaviside.size() > 0) {
              listOfCracks.get(i + 1).enrichingNodes(nodesToBeEnrichedWithHeaviside, nodesToBeEnrichedFirstCrackPoint, nodesToBeEnrichedLastCrackPoint);
            }
            break;
          }
        }
      }
    }

    // Double crack tip
    else {
      for (int i = 0; i < (listOfCracks.size() - 2); i++) {

        // First discontinuity
        if (i == 0) {
          oldNodesHeaviside = listOfCracks.get(i).getEnrichedNodesByHeaviside();
          ArrayList<Node> oldNodesCrackLastPointTip1 = listOfCracks.get(i + 1).getEnrichedNodesByCrackEnrLastPoint();
          ArrayList<Node> oldNodesCrackLastPointTip2 = listOfCracks.get(i + 2).getEnrichedNodesByCrackEnrLastPoint();

          if (oldNodesCrackLastPointTip1.size() > 0 && oldNodesCrackLastPointTip2.size() > 0) {
            if (listOfCracks.get(i + 1).getElemDiscontinuity().get(0).isKinkInside()) {
              for (int k = 0; k < listOfCracks.get(i + 1).getElemDiscontinuity().get(0).getIncidence().size(); k++) {
                Node node = listOfCracks.get(i + 1).getElemDiscontinuity().get(0).getIncidence().get(k).getNode();
                if (!oldNodesHeaviside.contains(node) && !oldNodesCrackLastPointTip1.contains(node)) {
                  nodesToBeEnrichedWithHeaviside.add(node);
                  oldNodesHeaviside.add(node);
                }
              }
              if (nodesToBeEnrichedWithHeaviside.size() > 0) {
                listOfCracks.get(i + 1).enrichingNodes(nodesToBeEnrichedWithHeaviside, nodesToBeEnrichedFirstCrackPoint, nodesToBeEnrichedLastCrackPoint);
              }
            }

            nodesToBeEnrichedWithHeaviside.clear();

            if (listOfCracks.get(i + 2).getElemDiscontinuity().get(0).isKinkInside()) {
              for (int k = 0; k < listOfCracks.get(i + 2).getElemDiscontinuity().get(0).getIncidence().size(); k++) {
                Node node = listOfCracks.get(i + 2).getElemDiscontinuity().get(0).getIncidence().get(k).getNode();
                if (!oldNodesHeaviside.contains(node) && !oldNodesCrackLastPointTip2.contains(node)) {
                  nodesToBeEnrichedWithHeaviside.add(node);
                  oldNodesHeaviside.add(node);
                }
              }
              if (nodesToBeEnrichedWithHeaviside.size() > 0) {
                listOfCracks.get(i + 2).enrichingNodes(nodesToBeEnrichedWithHeaviside, nodesToBeEnrichedFirstCrackPoint, nodesToBeEnrichedLastCrackPoint);
              }
            }
          } else {
            nodesToBeEnrichedWithHeaviside.clear();
            oldNodesHeaviside2 = listOfCracks.get(i + 1).getEnrichedNodesByHeaviside();

            if (listOfCracks.get(i + 1).getElemDiscontinuity().get(0).isKinkInside()) {
              for (int k = 0; k < listOfCracks.get(i + 1).getElemDiscontinuity().get(0).getIncidence().size(); k++) {
                Node node = listOfCracks.get(i + 1).getElemDiscontinuity().get(0).getIncidence().get(k).getNode();
                if (!oldNodesHeaviside.contains(node) && !oldNodesHeaviside2.contains(node)) {
                  nodesToBeEnrichedWithHeaviside.add(node);
                  oldNodesHeaviside2.add(node);
                }
              }
              if (nodesToBeEnrichedWithHeaviside.size() > 0) {
                listOfCracks.get(i + 1).enrichingNodes(nodesToBeEnrichedWithHeaviside, nodesToBeEnrichedFirstCrackPoint, nodesToBeEnrichedLastCrackPoint);
              }
            }

            nodesToBeEnrichedWithHeaviside.clear();
            oldNodesHeaviside2 = listOfCracks.get(i + 2).getEnrichedNodesByHeaviside();

            if (listOfCracks.get(i + 2).getElemDiscontinuity().get(0).isKinkInside()) {
              for (int k = 0; k < listOfCracks.get(i + 2).getElemDiscontinuity().get(0).getIncidence().size(); k++) {
                Node node = listOfCracks.get(i + 2).getElemDiscontinuity().get(0).getIncidence().get(k).getNode();
                if (!oldNodesHeaviside.contains(node) && !oldNodesHeaviside2.contains(node)) {
                  nodesToBeEnrichedWithHeaviside.add(node);
                  oldNodesHeaviside2.add(node);
                }
              }
              if (nodesToBeEnrichedWithHeaviside.size() > 0) {
                listOfCracks.get(i + 2).enrichingNodes(nodesToBeEnrichedWithHeaviside, nodesToBeEnrichedFirstCrackPoint, nodesToBeEnrichedLastCrackPoint);
              }
            }
          }
        }

        // Not first discontinuity
        else {
          nodesToBeEnrichedWithHeaviside.clear();

          oldNodesHeaviside = listOfCracks.get(i).getEnrichedNodesByHeaviside();
          ArrayList<Node> oldNodesCrackLastPointTip1 = listOfCracks.get(i + 2).getEnrichedNodesByCrackEnrLastPoint();

          if (oldNodesCrackLastPointTip1.size() > 0) {
            if (listOfCracks.get(i + 2).getElemDiscontinuity().get(0).isKinkInside()) {
              for (int k = 0; k < listOfCracks.get(i + 2).getElemDiscontinuity().get(0).getIncidence().size(); k++) {
                Node node = listOfCracks.get(i + 2).getElemDiscontinuity().get(0).getIncidence().get(k).getNode();
                if (!oldNodesHeaviside.contains(node) && !oldNodesCrackLastPointTip1.contains(node)) {
                  nodesToBeEnrichedWithHeaviside.add(node);
                  oldNodesHeaviside.add(node);
                }
              }
              if (nodesToBeEnrichedWithHeaviside.size() > 0) {
                listOfCracks.get(i + 2).enrichingNodes(nodesToBeEnrichedWithHeaviside, nodesToBeEnrichedFirstCrackPoint, nodesToBeEnrichedLastCrackPoint);
              }
            }
          } else {
            nodesToBeEnrichedWithHeaviside.clear();
            oldNodesHeaviside2 = listOfCracks.get(i + 2).getEnrichedNodesByHeaviside();
            if (listOfCracks.get(i + 2).getElemDiscontinuity().get(0).isKinkInside()) {
              for (int k = 0; k < listOfCracks.get(i + 2).getElemDiscontinuity().get(0).getIncidence().size(); k++) {
                Node node = listOfCracks.get(i + 2).getElemDiscontinuity().get(0).getIncidence().get(k).getNode();
                if (!oldNodesHeaviside.contains(node) && !oldNodesHeaviside2.contains(node)) {
                  nodesToBeEnrichedWithHeaviside.add(node);
                  oldNodesHeaviside2.add(node);
                }
              }
              if (nodesToBeEnrichedWithHeaviside.size() > 0) {
                listOfCracks.get(i + 2).enrichingNodes(nodesToBeEnrichedWithHeaviside, nodesToBeEnrichedFirstCrackPoint, nodesToBeEnrichedLastCrackPoint);
              }
            }
          }
        }
      }
    }

  }

  /**
   * Returns a list with global elements for the adaptive local domain. This
   * list includes only the elements with the highest estimated errors. This
   * method also sets the global nodes to be enriched with the global-local
   * functions.
   * 
   * @author Gabriela Fonseca
   */
  public ArrayList<Element> selectEnrichmentZone2() {

    ArrayList<Element> enrZoneElements = new ArrayList<Element>();

    ArrayList<Element> maxErrorElements = new ArrayList<Element>();

    ArrayList<Element> globalElements = this.simulationManager.getGlobalLocalDataManager().getGlobalModel().getElementsList();

    // 1)GETTING THE CRACKED ELEMENTS:

    ArrayList<Element> crackElements = this.getCrackedElements();

    for (Element e : crackElements) {
      if (!enrZoneElements.contains(e)) {
        enrZoneElements.add(e);
      }
    }

    // Getting the initial global problem error estimator:
    ZZBDErrorEstimator zz_global = ((GlobalLocalCrackPropagationSimulationManager) this.simulationManager).getZz_GlobalProblem();
    double maxError = zz_global.getMaxError();
    double enrichmentZoneParam = 0.25 * maxError;

    // Global elements sorted (in ascendent order) by the estimated error:
    this.sortByError(globalElements);

    int numberOfGlobalElements = globalElements.size();

    // 1) Selecting the elements with the highest errors:
    for (int i = 1; i < numberOfGlobalElements; i++) {
      Element currentElement = globalElements.get(numberOfGlobalElements - i);
      double currentElementError = ((GFemElement) currentElement).getEstimatedErrorZZBD();
      if (currentElementError > enrichmentZoneParam) {
        maxErrorElements.add(currentElement);

      } else {
        // All the other errors are smaller than the error parameter:
        break;
      }

    }

    for (Element globalElement : maxErrorElements) {

      // Adding to the enrichment zone list:
      if (!enrZoneElements.contains(globalElement)) {
        enrZoneElements.add(globalElement);
      }

    }

    // Setting the nodes to be enriched with global-local functions:
    ArrayList<Node> nodesToBeEnriched = new ArrayList<Node>();
    for (Element e : enrZoneElements) {
      for (ElementNode elmNode : e.getIncidence()) {
        Node n = elmNode.getNode();
        if (!nodesToBeEnriched.contains(n)) {
          nodesToBeEnriched.add(n);
        }
      }
    }
    simulationManager.setGlobalEnrichedNodes(nodesToBeEnriched);

    System.out.println("Elements in the enrichment zone: " + enrZoneElements.size());
    for (Element e : enrZoneElements) {
      System.out.println(e.getLabel());
    }
    return enrZoneElements;

  }

  public ArrayList<Element> selectEnrichmentZone() {

    ArrayList<Element> enrZoneElements = new ArrayList<Element>();

    ArrayList<Element> previousEnrichmentZone = this.simulationManager.getGlobalLocalDataManager().getEnrichmentZoneElements();

    // SELECTING THE ENRICHMENT ZONE IN THE FIRST GLOBAL-LOCAL CYCLE;

    // Select the cracked elements

    if (previousEnrichmentZone.isEmpty()) {

      ZZBDErrorEstimator zz_globalProblem = ((GlobalLocalCrackPropagationSimulationManager) simulationManager).getZz_GlobalProblem();

      // 1)Getting the cracked elements

      ArrayList<Element> crackElements = this.getCrackedElements();

      for (Element e : crackElements) {
        if (!enrZoneElements.contains(e)) {
          enrZoneElements.add(e);
        }
      }

      // // Getting the initial global problem error estimator:
      // ZZBDErrorEstimator zz_global =
      // ((GlobalLocalCrackPropagationSimulationManager)
      // this.simulationManager).getZz_GlobalProblem();
      //
      // // Getting the error of each global element:
      // ArrayList<Double> errorList = zz_global.getErrorList();
      //
      // // 1) Selecting the elements with the highest errors:
      // for (int i = 0; i < errorList.size(); i++) {
      // double currentError = errorList.get(i);
      // if (currentError > enrichmentZoneParam) {
      //
      // if (!enrZoneElements.contains(globalElements.get(i))) {
      // enrZoneElements.add(globalElements.get(i));
      // System.out.println("Adding element " +
      // globalElements.get(i).getLabel());
      // }
      //
      // }
      //
      // }

      // Setting the nodes to be enriched with global-local functions:
      ArrayList<Node> nodesToBeEnriched = new ArrayList<Node>();
      for (Element e : enrZoneElements) {
        for (ElementNode elmNode : e.getIncidence()) {
          Node n = elmNode.getNode();
          if (!nodesToBeEnriched.contains(n)) {
            nodesToBeEnriched.add(n);
          }
        }
      }
      simulationManager.setGlobalEnrichedNodes(nodesToBeEnriched);

      System.out.println("\nNumber of Elements in the enrichment zone: " + enrZoneElements.size());
    }

    // SELECTING THE ENRICHMENT ZONE IN THE GLOBAL-LOCAL CYCLE NUMBER i (i>0):
    else {

      // Starting with the enrichment zone of the previous global-local cycle:
      enrZoneElements.addAll(previousEnrichmentZone);

      ArrayList<Element> globalElements = this.simulationManager.getGlobalLocalDataManager().getGlobalModel().getElementsList();

      ZZBDErrorEstimator zz_global = ((GlobalLocalCrackPropagationSimulationManager) simulationManager).getZz_EnrichedGlobalProblem();

      double maxError = zz_global.getMaxError();

      double enrichmentZoneParam = 0.25 * maxError;


      // Getting the error of each global element:
      ArrayList<Double> errorList = zz_global.getErrorList();

      // 1) Selecting the elements with the highest errors:
      for (int i = 0; i < errorList.size(); i++) {
        double currentError = errorList.get(i);
        if (currentError > enrichmentZoneParam) {

          if (!enrZoneElements.contains(globalElements.get(i))) {
            enrZoneElements.add(globalElements.get(i));
            System.out.println("Adding element " + globalElements.get(i).getLabel());
          }

        }

      }

      // Setting the nodes to be enriched with global-local functions:
      ArrayList<Node> nodesToBeEnriched = new ArrayList<Node>();
      for (Element e : enrZoneElements) {
        for (ElementNode elmNode : e.getIncidence()) {
          Node n = elmNode.getNode();
          if (!nodesToBeEnriched.contains(n)) {
            nodesToBeEnriched.add(n);
          }
        }
      }
      simulationManager.setGlobalEnrichedNodes(nodesToBeEnriched);

      System.out.println("\nNumber of Elements in the enrichment zone: " + enrZoneElements.size());

    }

    return enrZoneElements;

  }

  /**
   * This method returns the layer adjacent to the list of global elements
   * provided.
   * 
   * @author Gabriela Fonseca
   */
  public ArrayList<Element> getBoundaryLayer(ArrayList<Element> globalElemList) {

    ArrayList<Element> newLayer = new ArrayList<Element>();

    for (Element globalElement : globalElemList) {

      for (ElementNode elemNode : globalElement.getIncidence()) {
        Node globalNode = elemNode.getNode();

        // Getting the cloud of all the nodes belonging to globalElemList:
        ArrayList<Element> cloud = this.simulationManager.getGlobalLocalDataManager().getGlobalNodeCloud(globalNode);

        for (Element cloudElement : cloud) {
          if (!newLayer.contains(cloudElement) && !globalElemList.contains(cloudElement)) {
            newLayer.add(cloudElement);

          }
        }
      }
    }

    return newLayer;

  }

  /**
   * Selects the elements and nodes intersecting the crack segment.
   * 
   * @author Gabriela Fonseca
   */
  public ArrayList<Element> getCrackedElements() {

    ArrayList<Element> crackElements = new ArrayList<Element>();

    if (simulationManager.isLins2019()) {

//      crackElements = this.getCrackedElementsWithoutRadius();
      crackElements = this.getCrackedElementsWithoutRadius_Plus1();

      // if (this.simulationManager.isIncludeEnrichmentRadius()) {
      // crackElements = this.getCrackedElements_EnrichmentRadius();
      // } else {
      // crackElements = this.getCrackedElementsWithoutRadius_Plus1();
      // }

    }

    // LINS 2019:

    else {
      // NOT LINS 2019:

      ArrayList<IPoint3d> allFirstPoints = ((GlobalLocalCrackPropagationSimulationManager) simulationManager).getListOfFirstPoints();

      ArrayList<IPoint3d> allLastPoints = ((GlobalLocalCrackPropagationSimulationManager) simulationManager).getListOfLastPoints();

      for (int i = 0; i < allFirstPoints.size(); i++) {
        IPoint3d auxFirstPoint = allFirstPoints.get(i);
        IPoint3d auxLastPoint = allLastPoints.get(i);

        for (Element globalElement : simulationManager.getGlobalLocalDataManager().getGlobalModel().getElementsList()) {

          boolean crackTipInsideElement = false;
          boolean crackSegmentIntersectsElement = false;

          ArrayList<IPoint3d> globalVertices = globalElement.getVertices2();

          if (ComputationalGeometry.isPointInPolygon(auxFirstPoint, globalVertices) || ComputationalGeometry.isPointInPolygonByRayCast2(globalVertices, auxLastPoint)) {
            crackTipInsideElement = true;
          }

          if (!crackTipInsideElement) {
            ArrayList<ElementNode> incidence = globalElement.getIncidence();

            for (int j = 0; j < incidence.size(); j++) {
              if (j != incidence.size() - 1) {

                if (ComputationalGeometry.intersects(auxFirstPoint, auxLastPoint, incidence.get(j), incidence.get(j + 1))) {
                  crackSegmentIntersectsElement = true;
                  break;
                }
              } else {
                if (ComputationalGeometry.intersects(auxFirstPoint, auxLastPoint, incidence.get(j), incidence.get(0))) {
                  crackSegmentIntersectsElement = true;
                  break;
                }
              }
            }
          }

          if (crackTipInsideElement || crackSegmentIntersectsElement) {
            if (!crackElements.contains(globalElement)) {
              crackElements.add(globalElement);

              // if (!this.getEnrichmentZoneElements().contains(globalElement))
              // {
              // this.getEnrichmentZoneElements().add(globalElement);
              // }

            }

          }
        }
      }

    }
    return crackElements;
  }

  /**
   * Selects the elements and nodes intersecting the crack segment.
   * 
   * @author Gabriela Fonseca
   */
  public ArrayList<Element> getCrackedElementsWithoutRadius() {

    ArrayList<Element> crackElements = new ArrayList<Element>();

    // LINS 2019:

    ArrayList<Node> crackNodes = this.getCrackedNodes();

    for (Node node : crackNodes) {

      ArrayList<Element> cloud = simulationManager.getGlobalLocalDataManager().getGlobalNodeCloud(node);
      for (Element auxElem : cloud) {
        int cont1 = 0;

        for (ElementNode elmN : auxElem.getIncidence()) {
          Node n = elmN.getNode();

          double h = auxElem.getIncidence().get(0).getNode().getY() - auxElem.getIncidence().get(2).getNode().getY();
          h = Math.abs(h);

          double x = n.getX();
          double y = n.getY();

          double limInfY = 0.5 - h;
          double limSupY = 0.5 + h;

          double checkXSup = 0.5 - x;

          double checkYInf = y - limInfY;
          double checkYSup = limSupY - y;

          // Getting the 3 edges: crack edge, superior and inferior:
          if (checkXSup > 0.0 || Math.abs(checkXSup) < 1e-6) {  // x<=0.5
            if (checkYInf > 0.0 || Math.abs(checkYInf) < 1e-6) { // y>=0.5-h
              if (checkYSup > 0.0 || Math.abs(checkYSup) < 1e-6) { // y<=0.5+h
                cont1++;

              }
            }

          }

        }

        if (cont1 == 4) {
          if (!crackElements.contains(auxElem)) {
            crackElements.add(auxElem);
          }
        }

      }

    }
    return crackElements;
  }

  /**
   * Igual ao método getCrackedElementsWithoutRadius porém com 1 camada de
   * elementos globais a mais, à frente da trinca, na horizontal. Isso permitira
   * um enriquecimento global-local mais adequado.
   * 
   * @author Gabriela Fonseca
   */
  public ArrayList<Element> getCrackedElementsWithoutRadius_Plus1() {

    ArrayList<Element> crackElements = new ArrayList<Element>();

    // LINS 2019:

    ArrayList<Node> crackNodes = new ArrayList<Node>();

    GFemModel globalModel = (GFemModel) simulationManager.getGlobalLocalDataManager().getGlobalModel();

    Element elm = globalModel.getElementsList().get(0);

    double h = elm.getIncidence().get(0).getNode().getY() - elm.getIncidence().get(2).getNode().getY();
    h = Math.abs(h);

    for (Node node : globalModel.getNodesList()) {

      double x = node.getX();
      double y = node.getY();

      double limInfY = 0.5 - h;
      double limSupY = 0.5 + h;

      // Diferente aqui!
      double checkXSup = (0.5 + h) - x;

      double checkYInf = y - limInfY;
      double checkYSup = limSupY - y;

      // Considerando que a z.e. no global com 1 aresta é definida pelas 3
      // arestas tbm.

      // Apenas Atravessados pela trinca
      if (x >= 0.0) {
        if (checkXSup > 0.0 || Math.abs(checkXSup) < 1e-6) {  // x<=0.5
          if (checkYInf > 0.0 || Math.abs(checkYInf) < 1e-6) { // y>=0.5-h
            if (checkYSup > 0.0 || Math.abs(checkYSup) < 1e-6) { // y<=0.5+h
              if (!crackNodes.contains(node)) {
                crackNodes.add(node);

              }

            }
          }

        }

      }

    }

    for (Node node : crackNodes) {

      ArrayList<Element> cloud = simulationManager.getGlobalLocalDataManager().getGlobalNodeCloud(node);

      for (Element auxElem : cloud) {
        int cont1 = 0;

        for (ElementNode elmN : auxElem.getIncidence()) {
          Node n = elmN.getNode();

          double x = n.getX();
          double y = n.getY();

          double limInfY = 0.5 - h;
          double limSupY = 0.5 + h;

          double checkXSup = (0.5 + h) - x;

          double checkYInf = y - limInfY;
          double checkYSup = limSupY - y;

          // Getting the 3 edges: crack edge, superior and inferior:
          if (checkXSup > 0.0 || Math.abs(checkXSup) < 1e-6) {  // x<=0.5
            if (checkYInf > 0.0 || Math.abs(checkYInf) < 1e-6) { // y>=0.5-h
              if (checkYSup > 0.0 || Math.abs(checkYSup) < 1e-6) { // y<=0.5+h
                cont1++;

              }
            }

          }

        }

        if (cont1 == 4) {
          if (!crackElements.contains(auxElem)) {
            crackElements.add(auxElem);
          }
        }

      }

    }
    return crackElements;
  }

  /**
   * Selects the elements and nodes intersecting the crack segment.
   * 
   * @author Gabriela Fonseca
   */
  public ArrayList<Element> getCrackedElements_EnrichmentRadius() {

    ArrayList<Element> crackElements = new ArrayList<Element>();

    // LINS 2019:
    if (simulationManager.isLins2019()) {

      ArrayList<Node> crackNodes = this.getCrackedNodes();

      for (Node node : crackNodes) {

        ArrayList<Element> cloud = simulationManager.getGlobalLocalDataManager().getGlobalNodeCloud(node);
        for (Element auxElem : cloud) {
          int cont1 = 0;
          int cont2 = 0;

          for (ElementNode elmN : auxElem.getIncidence()) {
            Node n = elmN.getNode();

            double h = auxElem.getIncidence().get(0).getNode().getY() - auxElem.getIncidence().get(2).getNode().getY();
            h = Math.abs(h);

            double x = n.getX();
            double y = n.getY();

            double limInfY = 0.5 - h;
            double limSupY = 0.5 + h;

            double checkXSup = 0.5 - x;

            double checkYInf = y - limInfY;
            double checkYSup = limSupY - y;

            double xDir = 0.625;
            double xEsq = 0.375;

            double ySup = 0.625;
            double yInf = 0.375;

            // Getting the 3 edges: crack edge, superior and inferior
            if (checkXSup > 0.0 || Math.abs(checkXSup) < 1e-6) {  // x<=0.5
              if (checkYInf > 0.0 || Math.abs(checkYInf) < 1e-6) { // y>=0.5-h
                if (checkYSup > 0.0 || Math.abs(checkYSup) < 1e-6) { // y<=0.5+h
                  cont1++;

                }
              }

            }

            // Including the enrichment radius
            if (x >= xEsq && x <= xDir) {
              if (y >= yInf && y <= ySup) {
                cont2++;
              }
            }

          }

          if (cont1 == 4 || cont2 == 4) {

            if (!crackElements.contains(auxElem)) {
              crackElements.add(auxElem);
            }
          }

        }

      }

    }

    else {
      // NOT LINS 2019:

      ArrayList<IPoint3d> allFirstPoints = ((GlobalLocalCrackPropagationSimulationManager) simulationManager).getListOfFirstPoints();

      ArrayList<IPoint3d> allLastPoints = ((GlobalLocalCrackPropagationSimulationManager) simulationManager).getListOfLastPoints();

      for (int i = 0; i < allFirstPoints.size(); i++) {
        IPoint3d auxFirstPoint = allFirstPoints.get(i);
        IPoint3d auxLastPoint = allLastPoints.get(i);

        for (Element globalElement : simulationManager.getGlobalLocalDataManager().getGlobalModel().getElementsList()) {

          boolean crackTipInsideElement = false;
          boolean crackSegmentIntersectsElement = false;

          ArrayList<IPoint3d> globalVertices = globalElement.getVertices2();

          if (ComputationalGeometry.isPointInPolygon(auxFirstPoint, globalVertices) || ComputationalGeometry.isPointInPolygonByRayCast2(globalVertices, auxLastPoint)) {
            crackTipInsideElement = true;
          }

          if (!crackTipInsideElement) {
            ArrayList<ElementNode> incidence = globalElement.getIncidence();

            for (int j = 0; j < incidence.size(); j++) {
              if (j != incidence.size() - 1) {

                if (ComputationalGeometry.intersects(auxFirstPoint, auxLastPoint, incidence.get(j), incidence.get(j + 1))) {
                  crackSegmentIntersectsElement = true;
                  break;
                }
              } else {
                if (ComputationalGeometry.intersects(auxFirstPoint, auxLastPoint, incidence.get(j), incidence.get(0))) {
                  crackSegmentIntersectsElement = true;
                  break;
                }
              }
            }
          }

          if (crackTipInsideElement || crackSegmentIntersectsElement) {
            if (!crackElements.contains(globalElement)) {
              crackElements.add(globalElement);

              // if (!this.getEnrichmentZoneElements().contains(globalElement))
              // {
              // this.getEnrichmentZoneElements().add(globalElement);
              // }

            }

          }
        }
      }

    }

    return crackElements;

  }

  /**
   * Selects the elements and nodes intersecting the crack segment.
   * 
   * @author Gabriela Fonseca
   */
  public ArrayList<Node> getCrackedNodes() {

    ArrayList<Node> globalCrackedNodes = new ArrayList<Node>();

    // LINS 2019:

    if (simulationManager.isLins2019()) {

      GFemModel globalModel = (GFemModel) simulationManager.getGlobalLocalDataManager().getGlobalModel();

      Element elm = globalModel.getElementsList().get(0);

      double h = elm.getIncidence().get(0).getNode().getY() - elm.getIncidence().get(2).getNode().getY();
      h = Math.abs(h);

      double xDir = 0.625;
      double xEsq = 0.375;

      double ySup = 0.625;
      double yInf = 0.375;

      for (Node node : globalModel.getNodesList()) {

        double x = node.getX();
        double y = node.getY();

        double limInfY = 0.5 - h;
        double limSupY = 0.5 + h;

        double checkXSup = 0.5 - x;

        double checkYInf = y - limInfY;
        double checkYSup = limSupY - y;

        // Considerando que a z.e. no global com 1 aresta é definida pelas 3
        // arestas tbm.

        if (simulationManager.getLinsMinimal3Edges() || simulationManager.getLinsMinimal1Edge()) {
          // Apenas Atravessados pela trinca
          if (x >= 0.0) {
            if (checkXSup > 0.0 || Math.abs(checkXSup) < 1e-6) {  // x<=0.5
              if (checkYInf > 0.0 || Math.abs(checkYInf) < 1e-6) { // y>=0.5-h
                if (checkYSup > 0.0 || Math.abs(checkYSup) < 1e-6) { // y<=0.5+h
                  if (!globalCrackedNodes.contains(node)) {
                    globalCrackedNodes.add(node);

                  }

                }
              }

            }

          }
        } else {
          // Not Lins Minimal

          // Atravessados pela trinca
          if (x >= 0.0) {
            if (checkXSup > 0.0 || Math.abs(checkXSup) < 1e-6) {  // x<=0.5
              if (checkYInf > 0.0 || Math.abs(checkYInf) < 1e-6) { // y>=0.5-h
                if (checkYSup > 0.0 || Math.abs(checkYSup) < 1e-6) { // y<=0.5+h
                  if (!globalCrackedNodes.contains(node)) {
                    globalCrackedNodes.add(node);
                  }
                }

              }

            }
          }

          if (x >= xEsq && x <= xDir) {
            if (y >= yInf && y <= ySup) {

              if (!globalCrackedNodes.contains(node)) {
                globalCrackedNodes.add(node);
              }

            }
          }
        }
      }
    } else {
      // NOT LINS 2019:

      ArrayList<IPoint3d> allFirstPoints = ((GlobalLocalCrackPropagationSimulationManager) simulationManager).getListOfFirstPoints();

      ArrayList<IPoint3d> allLastPoints = ((GlobalLocalCrackPropagationSimulationManager) simulationManager).getListOfLastPoints();

      for (int i = 0; i < allFirstPoints.size(); i++) {
        IPoint3d auxFirstPoint = allFirstPoints.get(i);
        IPoint3d auxLastPoint = allLastPoints.get(i);

        for (Element globalElement : simulationManager.getGlobalLocalDataManager().getGlobalModel().getElementsList()) {

          boolean crackTipInsideElement = false;
          boolean crackSegmentIntersectsElement = false;

          ArrayList<IPoint3d> globalVertices = globalElement.getVertices2();

          if (ComputationalGeometry.isPointInPolygon(auxFirstPoint, globalVertices) || ComputationalGeometry.isPointInPolygonByRayCast2(globalVertices, auxLastPoint)) {
            crackTipInsideElement = true;
          }

          if (!crackTipInsideElement) {
            ArrayList<ElementNode> incidence = globalElement.getIncidence();

            for (int j = 0; j < incidence.size(); j++) {
              if (j != incidence.size() - 1) {

                if (ComputationalGeometry.intersects(auxFirstPoint, auxLastPoint, incidence.get(j), incidence.get(j + 1))) {
                  crackSegmentIntersectsElement = true;
                  break;
                }
              } else {
                if (ComputationalGeometry.intersects(auxFirstPoint, auxLastPoint, incidence.get(j), incidence.get(0))) {
                  crackSegmentIntersectsElement = true;
                  break;
                }
              }
            }
          }

          if (crackTipInsideElement || crackSegmentIntersectsElement) {

            for (ElementNode auxElmNode : globalElement.getIncidence()) {
              Node auxNode = auxElmNode.getNode();
              if (!globalCrackedNodes.contains(auxNode)) {
                globalCrackedNodes.add(auxNode);
              }
            }

          }
        }
      }
    }

    return globalCrackedNodes;

  }

  /**
   * Returns the sorted error list (ascending order)
   * 
   * @author Gabriela Fonseca
   */
  public ArrayList<Double> getSortedErrorList(ArrayList<Double> errorList) {
    ArrayList<Double> sortedErrorList = new ArrayList<Double>();

    for (double aux : errorList) {
      sortedErrorList.add(aux);
    }
    Collections.sort(sortedErrorList);

    return sortedErrorList;
  }

  /**
   * This method adds a buffer zone (1 layer of elements) to list of global
   * elements provided. The nodes to be enriched with the GL functions are not
   * modified.
   * 
   * @author Gabriela Fonseca
   */
  public ArrayList<Element> addBufferZone(ArrayList<Element> globalElemList, int cont) {

    ArrayList<Element> newElemList = new ArrayList<Element>();

    for (Element globalElement : globalElemList) {
      // Adding the previous elements:
      if (!newElemList.contains(globalElement)) {
        newElemList.add(globalElement);
      }

      for (ElementNode elemNode : globalElement.getIncidence()) {
        Node globalNode = elemNode.getNode();

        // Getting the cloud of all the nodes belonging to globalElemList:
        ArrayList<Element> cloud = this.simulationManager.getGlobalLocalDataManager().getGlobalNodeCloud(globalNode);

        for (Element cloudElement : cloud) {
          if (!newElemList.contains(cloudElement)) {
            newElemList.add(cloudElement);

            if (simulationManager.getLocalDomainStrategy().equals("EnrichmentZoneWith2Buffer") || simulationManager.getLocalDomainStrategy().equals("EnrichmentZoneWith3Buffer")) {
              if (cont == 2) {
                if (!simulationManager.getGlobalLocalDataManager().getBoundaryElements().contains(cloudElement) && !globalElemList.contains(cloudElement)) {
                  simulationManager.getGlobalLocalDataManager().getBoundaryElements().add(cloudElement);

                }
              }
            } else {

              if (!simulationManager.getGlobalLocalDataManager().getBoundaryElements().contains(cloudElement) && !globalElemList.contains(cloudElement)) {
                simulationManager.getGlobalLocalDataManager().getBoundaryElements().add(cloudElement);

              }

            }
          }
        }
      }
    }

    return newElemList;

  }

  /**
   * This method sorts a list of elements by the estimated error.
   * 
   * @author Gabriela Fonseca
   */
  private void sortByError(ArrayList<Element> elemList) {
    Collections.sort(elemList, new Comparator<Element>() {
      @Override
      public int compare(Element e1, Element e2) {

        return ((GFemElement) e1).getEstimatedErrorZZBD().compareTo(((GFemElement) e2).getEstimatedErrorZZBD());
      }

    });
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
  public ArrayList<Element> getNodeCloud(Node node) {
    ArrayList<Element> cloud = new ArrayList<Element>();

    for (Element element : this.simulationManager.getGlobalLocalDataManager().getLocalModelsList().get(0).getElementsList()) {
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

  public void enrichingNodes() {

    System.out.println("Nodes enriched with crack functions");
    Model localModel = this.simulationManager.getGlobalLocalDataManager().getLocalModelsList().get(0);

    Node cornerNode = null;

    ArrayList<Node> nodesToBeEnriched = new ArrayList<Node>();
    for (Node node : localModel.getNodesList()) {

      double xNode = node.getX();
      double yNode = node.getY();

      double checkX = Math.abs(xNode - 250.0);
      double checkY = Math.abs(yNode - 250.0);

      if (checkX < 1e-6 && checkY < 1e-6) {
        cornerNode = node;
        break;
      }
    }

    // The cloud of the corner node:

    ArrayList<Element> cloud = this.getNodeCloud(cornerNode);

    System.out.println("\nEnriched nodes:");
    for (Element cloudElement : cloud) {

      for (ElementNode elmNode : cloudElement.getIncidence()) {
        Node n = elmNode.getNode();
        if (!nodesToBeEnriched.contains(n)) {
          nodesToBeEnriched.add(n);
          System.out.println(n.getLabel());
        }
      }
    }

    // Modifying the branch functions:

    CrackEnrichmentMode1 enrichmentCrack1LastPoint = new CrackEnrichmentMode1();

    ArrayList<Double> corner = new ArrayList<Double>();
    corner.add(cornerNode.getX());
    corner.add(cornerNode.getY());
    corner.add(cornerNode.getZ());

    enrichmentCrack1LastPoint.setCrackTip(corner);

    enrichmentCrack1LastPoint.setTheta0(1.5 * Math.PI);

    enrichmentCrack1LastPoint.setQ(0.543075579);
    enrichmentCrack1LastPoint.setLambda(0.544483737);

    CrackEnrichmentMode2 enrichmentCrack2LastPoint = new CrackEnrichmentMode2();

    enrichmentCrack2LastPoint.setCrackTip(corner);

    enrichmentCrack2LastPoint.setTheta0(1.5 * Math.PI);

    enrichmentCrack2LastPoint.setQ(-0.218923236);
    enrichmentCrack2LastPoint.setLambda(0.90852919);

    ArrayList<String> dofLabels = localModel.getElementsList().get(0).getAnalysisModel().getDofLabels().getPointValue();

    // 4) For Crack Enrichment Mode I, last Point:

    for (int i = 0; i < nodesToBeEnriched.size(); i++) {

      // Assigns Crack Enrichment Mode I

      if (nodesToBeEnriched.get(i).nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {

        ArrayList<EnrichmentType> newEnrichment = new ArrayList<EnrichmentType>();

        ArrayList<EnrichmentType> previousEnrichment = (ArrayList<EnrichmentType>) nodesToBeEnriched.get(i).getNodeValues().get(Node.ENRICHMENT_TYPE);

        for (EnrichmentType enrichmentType : previousEnrichment) {
          newEnrichment.add(enrichmentType);

        }
        newEnrichment.add(enrichmentCrack1LastPoint);
        nodesToBeEnriched.get(i).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichment);

      } else {
        ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();
        enrich.add(enrichmentCrack1LastPoint);
        nodesToBeEnriched.get(i).setNodeValues(Node.ENRICHMENT_TYPE, enrich);
      }

      // Includes DOFLabels relating to Crack Enrichment Mode I
      if (nodesToBeEnriched.get(i).nodeValuesContainsKey(Node.DOF_LABELS)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((StringPointValues) nodesToBeEnriched.get(i).getNodeValues().get(Node.DOF_LABELS)).addPointValue("-crackEnrModeILastP-" + dofLabels.get(j));
        }
      } else {
        StringPointValues spvDOFLabels = new StringPointValues();
        for (int j = 0; j < dofLabels.size(); j++) {
          spvDOFLabels.addPointValue(dofLabels.get(j));
        }
        for (int j = 0; j < dofLabels.size(); j++) {
          spvDOFLabels.addPointValue("-crackEnrModeILastP-" + dofLabels.get(j));
        }
        nodesToBeEnriched.get(i).setNodeValues(Node.DOF_LABELS, spvDOFLabels);
      }

      // Includes restraint relating to Crack Enrichment Mode I
      if (nodesToBeEnriched.get(i).nodeValuesContainsKey(Node.RESTRAINTS)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          // ((BooleanPointValues)
          // nodesToBeEnriched.get(i).getNodeValues().get(Node.RESTRAINTS)).addPointValue(false);
          ((BooleanPointValues) nodesToBeEnriched.get(i).getNodeValues().get(Node.RESTRAINTS))
              .addPointValue(((BooleanPointValues) nodesToBeEnriched.get(i).getNodeValues().get(Node.RESTRAINTS)).getBooleanPointValue(j));
        }
      }

      // Includes spring relating to Crack Enrichment Mode I, if the node
      // requires this
      // information.
      if (nodesToBeEnriched.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnriched.get(i).getNodeValues().get(Node.COEFFICIENTS_C)).addPointValue(0.0);
        }
      }

      // Includes pre state variable relating to Crack Enrichment Mode I, if the
      // node requires this
      // information.
      if (nodesToBeEnriched.get(i).nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnriched.get(i).getNodeValues().get(Node.PRE_STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      // Includes state variable relating to Crack Enrichment Mode I, if the
      // node requires this
      // information.
      if (nodesToBeEnriched.get(i).nodeValuesContainsKey(Node.STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnriched.get(i).getNodeValues().get(Node.STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      // Includes derived state variable relating to Crack Enrichment Mode I, if
      // the node requires
      // this information.
      if (nodesToBeEnriched.get(i).nodeValuesContainsKey(Node.DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnriched.get(i).getNodeValues().get(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      // Includes second derived state variable relating to Crack Enrichment
      // Mode I, if the node
      // requires this information.
      if (nodesToBeEnriched.get(i).nodeValuesContainsKey(Node.SECOND_DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnriched.get(i).getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      // Includes unknown dual variable relating to Crack Enrichment Mode I, if
      // the node requires
      // this information.
      if (nodesToBeEnriched.get(i).nodeValuesContainsKey(Node.UNKNOWN_DUAL_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnriched.get(i).getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE)).addPointValue(0.0);
        }
      }

      // End of loop over Crack Enrichment Mode I
    }

    // 5) For Crack Enrichment Mode II, last Point

    for (int i = 0; i < nodesToBeEnriched.size(); i++) {

      // Assigns Crack Enrichment Mode II

      if (nodesToBeEnriched.get(i).nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {

        ArrayList<EnrichmentType> newEnrichment = new ArrayList<EnrichmentType>();

        ArrayList<EnrichmentType> previousEnrichment = (ArrayList<EnrichmentType>) nodesToBeEnriched.get(i).getNodeValues().get(Node.ENRICHMENT_TYPE);

        for (EnrichmentType enrichmentType : previousEnrichment) {
          newEnrichment.add(enrichmentType);

        }
        newEnrichment.add(enrichmentCrack2LastPoint);
        nodesToBeEnriched.get(i).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichment);
      } else {
        ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();
        enrich.add(enrichmentCrack2LastPoint);
        nodesToBeEnriched.get(i).setNodeValues(Node.ENRICHMENT_TYPE, enrich);
      }

      // Includes DOFLabels relating to Crack Enrichment Mode I
      if (nodesToBeEnriched.get(i).nodeValuesContainsKey(Node.DOF_LABELS)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((StringPointValues) nodesToBeEnriched.get(i).getNodeValues().get(Node.DOF_LABELS)).addPointValue("-crackEnrModeIILastP-" + dofLabels.get(j));
        }
      } else {
        StringPointValues spvDofLabels = new StringPointValues();
        for (int j = 0; j < dofLabels.size(); j++) {
          spvDofLabels.addPointValue(dofLabels.get(j));
        }
        for (int j = 0; j < dofLabels.size(); j++) {
          spvDofLabels.addPointValue("-crackEnrModeIILastP-" + dofLabels.get(j));
        }
        nodesToBeEnriched.get(i).setNodeValues(Node.DOF_LABELS, spvDofLabels);
      }

      // Includes restraint relating to Crack Enrichment Mode II
      if (nodesToBeEnriched.get(i).nodeValuesContainsKey(Node.RESTRAINTS)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          // ((BooleanPointValues)
          // nodesToBeEnriched.get(i).getNodeValues().get(Node.RESTRAINTS)).addPointValue(false);
          ((BooleanPointValues) nodesToBeEnriched.get(i).getNodeValues().get(Node.RESTRAINTS))
              .addPointValue(((BooleanPointValues) nodesToBeEnriched.get(i).getNodeValues().get(Node.RESTRAINTS)).getBooleanPointValue(j));
        }
      }

      // Includes spring relating to Crack Enrichment Mode II, if the node
      // requires this
      // information.
      if (nodesToBeEnriched.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnriched.get(i).getNodeValues().get(Node.COEFFICIENTS_C)).addPointValue(0.0);
        }
      }

      // Includes pre state variable relating to Crack Enrichment Mode II, if
      // the node requires this
      // information.
      if (nodesToBeEnriched.get(i).nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnriched.get(i).getNodeValues().get(Node.PRE_STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      // Includes state variable relating to Crack Enrichment Mode II, if the
      // node requires this
      // information.
      if (nodesToBeEnriched.get(i).nodeValuesContainsKey(Node.STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnriched.get(i).getNodeValues().get(Node.STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      // Includes derived state variable relating to Crack Enrichment Mode II,
      // if the node requires
      // this information.
      if (nodesToBeEnriched.get(i).nodeValuesContainsKey(Node.DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnriched.get(i).getNodeValues().get(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      // Includes second derived state variable relating to Crack Enrichment
      // Mode II, if the node
      // requires this information.
      if (nodesToBeEnriched.get(i).nodeValuesContainsKey(Node.SECOND_DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnriched.get(i).getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      // Includes unknown dual variable relating to Crack Enrichment Mode II, if
      // the node requires
      // this information.
      if (nodesToBeEnriched.get(i).nodeValuesContainsKey(Node.UNKNOWN_DUAL_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnriched.get(i).getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE)).addPointValue(0.0);
        }
      }

      // End of loop over Crack Enrichment Mode II
    }

  }

  // # END LOCAL SETUPER METHODS #

}// end class
