package br.ufmg.dees.insane.solution.globallocal.setuper.localsetuper;

import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.NewLefmCrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.mesh.consistence.Divisions;
import br.ufmg.dees.insane.model.mesh.nodegeneration.LineBasedMesh;
import br.ufmg.dees.insane.model.mesh.transfinitemapping.mesh.TransfiniteMapping;
import br.ufmg.dees.insane.solution.globallocal.simulationmanager.GlobalLocalCrackPropagationSimulationManager;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.ListIterator;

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
   * Given a global model, this method extracts the local model to be solved later
   * on. The constructed local model is stored in the GlobalLocalDataManager
   * object.
   * 
   * @author Gabriela Fonseca
   */
  @Override
  public void buildLocalProblem() {

    System.out.println("Building Local Problem..." + "\n");

    HalfEdgeDataStructure localProblemHeds = new HalfEdgeDataStructure();

    if (simulationManager.getMeshRefinementType().equals("PointBasedMesh")) {
      localProblemHeds = this.getLocalModelPbmHeds();

    } else if (simulationManager.getMeshRefinementType().equals(TransfiniteMapping.class.getSimpleName())) {
      localProblemHeds = this.getLocalModelTfmHeds();
    }

    GFemModel localModel = LocalProblemParser.translateMeshToModel(localProblemHeds, simulationManager.getLocalLabel(),
        simulationManager.getLocalAnalysisModel(), simulationManager.getLocalProblemDriver(),
        simulationManager.getLocalMaterial(), simulationManager.getLocalDegeneration(),
        simulationManager.getLocalConstitutiveModel(), simulationManager.getLocalLoadCombination(),
        simulationManager.getLocalEnrichmentsList(), simulationManager.getKappaParameter(),
        simulationManager.getPenaltyParameter());

    //Karla doutorado
    
    this.getElementGFem(localModel);
    
    //karla doutorado
    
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
    // this.buildLocalProblem() - // faz mais sentido - HM
    this.setGlobalElement();
    System.out.println("Passou no global element");
    this.setBoundaryInformation2();
    System.out.println("Passou no boundary");
    this.setLocalElementsStage2();
  }
  
  //Karla doutorado
  
  /**
   * This method is responsible for the configuration of the GFEM local adaptive
   * model.
   * 
   * @author Gabriela Fonseca
   */
  @Override
  public void setUpLocalProblem2() {
    // this.buildLocalProblem() - // faz mais sentido - HM
    this.setGlobalElement();
    System.out.println("Passou no global element");
    this.setBoundaryInformation3();
    System.out.println("Passou no boundary");
    this.setLocalElementsStage2();
  }
  
  //Karla doutorado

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

    IPoint3d v1 = new IPoint3d(
        simulationManager.getLocalProblemCenterPoint().getX() - simulationManager.getLocalProblemWidth() / 2.0,
        simulationManager.getLocalProblemCenterPoint().getY() - simulationManager.getLocalProblemHeight() / 2.0, 0.0);
    IPoint3d v2 = new IPoint3d(
        simulationManager.getLocalProblemCenterPoint().getX() + simulationManager.getLocalProblemWidth() / 2.0,
        simulationManager.getLocalProblemCenterPoint().getY() - simulationManager.getLocalProblemHeight() / 2.0, 0.0);
    IPoint3d v3 = new IPoint3d(
        simulationManager.getLocalProblemCenterPoint().getX() + simulationManager.getLocalProblemWidth() / 2.0,
        simulationManager.getLocalProblemCenterPoint().getY() + simulationManager.getLocalProblemHeight() / 2.0, 0.0);
    IPoint3d v4 = new IPoint3d(
        simulationManager.getLocalProblemCenterPoint().getX() - simulationManager.getLocalProblemWidth() / 2.0,
        simulationManager.getLocalProblemCenterPoint().getY() + simulationManager.getLocalProblemHeight() / 2.0, 0.0);

    polygonVertices.add(v1);
    polygonVertices.add(v2);
    polygonVertices.add(v3);
    polygonVertices.add(v4);

    return polygonVertices;

  }

  // Karla doutorado

  /**
   * Return the vertices of the adaptive local problem polygon, based on the
   * height, width and center point. These properties are initially informed by
   * the user.
   * 
   * @author Karla Santos
   * @return A list with the boundary vertices of the local problem polygon.
   */
  public ArrayList<IPoint3d> getGlobalLocalProblemEnrichedPolygon() {

    ArrayList<IPoint3d> polygonVerticesEnriched = new ArrayList<IPoint3d>();

    IPoint3d v1 = new IPoint3d(
        simulationManager.getEnrichedProblemCenterPoint().getX()
            - simulationManager.getGlobalLocalProblemEnrichedWidth() / 2.0,
        simulationManager.getEnrichedProblemCenterPoint().getY()
            - simulationManager.getGlobalLocalProblemEnrichedHeight() / 2.0,
        0.0);
    IPoint3d v2 = new IPoint3d(
        simulationManager.getEnrichedProblemCenterPoint().getX()
            + simulationManager.getGlobalLocalProblemEnrichedWidth() / 2.0,
        simulationManager.getEnrichedProblemCenterPoint().getY()
            - simulationManager.getGlobalLocalProblemEnrichedHeight() / 2.0,
        0.0);
    IPoint3d v3 = new IPoint3d(
        simulationManager.getEnrichedProblemCenterPoint().getX()
            + simulationManager.getGlobalLocalProblemEnrichedWidth() / 2.0,
        simulationManager.getEnrichedProblemCenterPoint().getY()
            + simulationManager.getGlobalLocalProblemEnrichedHeight() / 2.0,
        0.0);
    IPoint3d v4 = new IPoint3d(
        simulationManager.getEnrichedProblemCenterPoint().getX()
            - simulationManager.getGlobalLocalProblemEnrichedWidth() / 2.0,
        simulationManager.getEnrichedProblemCenterPoint().getY()
            + simulationManager.getGlobalLocalProblemEnrichedHeight() / 2.0,
        0.0);

    polygonVerticesEnriched.add(v1);
    polygonVerticesEnriched.add(v2);
    polygonVerticesEnriched.add(v3);
    polygonVerticesEnriched.add(v4);

    return polygonVerticesEnriched;

  }

  public ArrayList<Element> getGlobalElementsForLocalModel() {

    ArrayList<Element> globalElementsForLocalModel = new ArrayList<Element>();
    ArrayList<Element> enrZone = new ArrayList<Element>();

    if (simulationManager.isAdaptiveLocalModel()) {

      if (simulationManager.getLocalDomainStrategy().equals("EnrichmentZone_1Layer")) {

        enrZone = this.getCrackedElements();

        ArrayList<Element> boundary = this.getBoundaryLayer(enrZone);

        ArrayList<Element> aux1 = new ArrayList<Element>();
        aux1.addAll(enrZone);
        aux1.addAll(boundary);

        ArrayList<Element> boundary2 = this.getBoundaryLayer(aux1);
        globalElementsForLocalModel.addAll(aux1);
        globalElementsForLocalModel.addAll(boundary2);

      }
      // 3) ENRICHMENT ZONE + 2 LAYERS
      else if (simulationManager.getLocalDomainStrategy().equals("EnrichmentZone_2Layers")) {

        enrZone = this.getCrackedElements();

        ArrayList<Element> boundary = this.getBoundaryLayer(enrZone);

        ArrayList<Element> aux1 = new ArrayList<Element>();
        aux1.addAll(enrZone);
        aux1.addAll(boundary);

        ArrayList<Element> boundary2 = this.getBoundaryLayer(aux1);

        ArrayList<Element> aux2 = new ArrayList<Element>();
        aux2.addAll(aux1);
        aux2.addAll(boundary2);

        ArrayList<Element> boundary3 = this.getBoundaryLayer(aux2);
        globalElementsForLocalModel.addAll(aux2);
        globalElementsForLocalModel.addAll(boundary3);

      }

      // 4) ENRICHMENT ZONE + 3 LAYERS
      else if (simulationManager.getLocalDomainStrategy().equals("EnrichmentZone_3Layers")) {

        enrZone = this.getCrackedElements();

        // Storing the enrichment zone in the data manager:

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
        globalElementsForLocalModel.addAll(aux3);
        globalElementsForLocalModel.addAll(boundary4);

      }

      // 4) ENRICHMENT ZONE + 4 LAYERS
      else if (simulationManager.getLocalDomainStrategy().equals("EnrichmentZone_4Layers")) {

        enrZone = this.getCrackedElements();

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
        globalElementsForLocalModel.addAll(aux4);
        globalElementsForLocalModel.addAll(boundary5);

      }

      // ENRICHMENT ZONE + 5 LAYERS
      else if (simulationManager.getLocalDomainStrategy().equals("EnrichmentZone_5Layers")) {

        enrZone = this.getCrackedElements();

        // Storing the enrichment zone in the data manager:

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
        ArrayList<Element> aux5 = new ArrayList<Element>();
        aux5.addAll(aux4);
        aux5.addAll(boundary5);

        ArrayList<Element> boundary6 = this.getBoundaryLayer(aux5);

        globalElementsForLocalModel.addAll(aux5);
        globalElementsForLocalModel.addAll(boundary6);

      }
      // ENRICHMENT ZONE + 6 LAYERS
      else if (simulationManager.getLocalDomainStrategy().equals("EnrichmentZone_6Layers")) {

        enrZone = this.getCrackedElements();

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

        ArrayList<Element> aux5 = new ArrayList<Element>();
        aux5.addAll(aux4);
        aux5.addAll(boundary5);

        ArrayList<Element> boundary6 = this.getBoundaryLayer(aux5);

        ArrayList<Element> aux6 = new ArrayList<Element>();
        aux6.addAll(aux5);
        aux6.addAll(boundary6);

        ArrayList<Element> boundary7 = this.getBoundaryLayer(aux6);

        globalElementsForLocalModel.addAll(aux6);
        globalElementsForLocalModel.addAll(boundary7);

      }

      else {

        // NO EXTRA LAYERS:
        globalElementsForLocalModel = this.getGlobalElementsForAdaptiveLocalModel();

      }

      ArrayList<Node> globalEnrichedNodes = new ArrayList<Node>();
      Model globalModel = this.simulationManager.getGlobalLocalDataManager().getGlobalModel();
      ArrayList<Node> nodesList = globalModel.getNodesList();

      if (!this.simulationManager.isMinimalGlEnrichment()) {
        for (Node globalNode : nodesList) {
          int cont = 0;

          ArrayList<Element> cloud = this.simulationManager.getGlobalLocalDataManager().getNodeCloud(globalNode,
              globalModel);

          int numberOfCloudElements = cloud.size();

          for (Element cloudElement : cloud) {
            if (globalElementsForLocalModel.contains(cloudElement)) {
              cont++;
            }
          }

          if (cont == numberOfCloudElements) {
            globalEnrichedNodes.add(globalNode);
          }
        }
      }

      else {
        for (Element globalElement : this.getCrackedElements()) {
          for (ElementNode elmNode : globalElement.getIncidence()) {
            Node node = elmNode.getNode();
            if (!globalEnrichedNodes.contains(node)) {
              globalEnrichedNodes.add(node);
            }
          }

        }
      }

      simulationManager.setGlobalEnrichedNodes(globalEnrichedNodes);

    }

    // NOT ADAPTIVE LOCAL MODEL:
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
    return globalElementsForLocalModel;

  }

  // Karla doutorado

  public ArrayList<Element> getGlobalElementEnriched() {

    ArrayList<Element> globalElementsForLocalModel = new ArrayList<Element>();
    ArrayList<Element> enrZone = new ArrayList<Element>();

    // NOT ADAPTIVE LOCAL MODEL:

    ArrayList<IPoint3d> polygonVertices = this.getGlobalLocalProblemEnrichedPolygon();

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

    return globalElementsForLocalModel;

  }

  // Karla doutorado

  /**
   * Selects the elements and nodes intersecting the crack segment.
   * 
   * @author Gabriela Fonseca
   */
  public ArrayList<Element> getCrackedElements() {

    ArrayList<Element> crackElements = new ArrayList<Element>();

    ArrayList<IPoint3d> allFirstPoints = ((GlobalLocalCrackPropagationSimulationManager) simulationManager)
        .getListOfFirstPoints();

    ArrayList<IPoint3d> allLastPoints = ((GlobalLocalCrackPropagationSimulationManager) simulationManager)
        .getListOfLastPoints();

    for (int i = 0; i < allFirstPoints.size(); i++) {
      IPoint3d auxFirstPoint = allFirstPoints.get(i);
      IPoint3d auxLastPoint = allLastPoints.get(i);

      for (Element globalElement : simulationManager.getGlobalLocalDataManager().getGlobalModel().getElementsList()) {

        boolean crackTipInsideElement = false;
        boolean crackSegmentIntersectsElement = false;

        ArrayList<IPoint3d> globalVertices = globalElement.getVertices2();

        if (ComputationalGeometry.isPointInPolygon(auxFirstPoint, globalVertices)
            || ComputationalGeometry.isPointInPolygonByRayCast2(globalVertices, auxLastPoint)) {
          crackTipInsideElement = true;
        }

        if (!crackTipInsideElement) {
          ArrayList<ElementNode> incidence = globalElement.getIncidence();

          for (int j = 0; j < incidence.size(); j++) {
            if (j != incidence.size() - 1) {

              if (ComputationalGeometry.intersects(auxFirstPoint, auxLastPoint, incidence.get(j),
                  incidence.get(j + 1))) {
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

          }

        }
      }

    }
    return crackElements;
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

//Karla doutorado

  /**
   * Returns a Half Edge Data Structure (HEDS) of the adaptive local problem,
   * after mesh refinement using Transfinite Mapping (TFM).
   * 
   * @author Gabriela Fonseca
   * @return localProblemHeds HalfEdgeDataStructure of the local problem.
   */
  public HalfEdgeDataStructure getLocalModelTfmHeds() {

    ArrayList<Element> globalElements = this.getGlobalElementsForLocalModel();

    HalfEdgeDataStructure globalElementsHeds = simulationManager.getGlobalLocalDataManager()
        .getElementsListHalfEdgeDataStructure(globalElements);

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
   * Sets the field which determines the type of boundary conditions to be
   * transferred to the edges of a local element. The numbering follows the order
   * of the element's incidence.
   * 
   * @author Gabriela Fonseca
   */
  public void setBoundaryInformation() {

    for (Model localModel : simulationManager.getGlobalLocalDataManager().getLocalModelsList()) {

      for (Element localElement : localModel.getElementsList()) {

        ArrayList<Integer> boundaryInformation = new ArrayList<Integer>();

        // Heds of the local element
        HalfEdgeDataStructure localElementHeds = simulationManager.getGlobalLocalDataManager()
            .getElementHalfEdgeDataStructure(localElement);

        // All the edges of the local element
        LinkedList<Edge> localElementEdges = localElementHeds.getEdgesList();

        // All the boundary edges of the local models
        ArrayList<ArrayList<Edge>> allLocalModelBoundaryEdges = simulationManager.getGlobalLocalDataManager()
            .getAllLocalModelsBoundaryEdges();

        // All the boundary edges of the global model
        ArrayList<Edge> allGlobalModelBoundaryEdges = simulationManager.getGlobalLocalDataManager()
            .getGlobalModelBoundaryEdges();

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

                if (ComputationalGeometry.isPointOnStraightLine(localPIni, globalPIni, globalPFin)
                    && ComputationalGeometry.isPointOnStraightLine(localPFin, globalPIni, globalPFin)) {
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
      }
    }

  }

  public void setBoundaryInformation2() {

    for (Model localModel : simulationManager.getGlobalLocalDataManager().getLocalModelsList()) {

      // All the boundary edges of the local models
      ArrayList<ArrayList<Edge>> allLocalModelBoundaryEdges = simulationManager.getGlobalLocalDataManager()
          .getAllLocalModelsBoundaryEdges();

      // All the boundary edges of the global model
      ArrayList<Edge> allGlobalModelBoundaryEdges = simulationManager.getGlobalLocalDataManager()
          .getGlobalModelBoundaryEdges();

      for (Element localElement : localModel.getElementsList()) {

        ArrayList<Integer> boundaryInformation = new ArrayList<Integer>();

        // Heds of the local element
        HalfEdgeDataStructure localElementHeds = simulationManager.getGlobalLocalDataManager()
            .getElementHalfEdgeDataStructure(localElement);

        // All the edges of the local element
        LinkedList<Edge> localElementEdges = localElementHeds.getEdgesList();

        for (Edge localEdge : localElementEdges) {

          for (ArrayList<Edge> localModelBoundaryEdges : allLocalModelBoundaryEdges) {

            // If the edge does not belong to the local boundary, it will not
            // receive the boundary conditions from the global problem:
            if (!this.isLocalBoundaryEdge(localEdge, localModelBoundaryEdges)) {
              boundaryInformation.add(0);
              break;

              // If the edge belongs to the local boundary, check if it also
              // belongs to the global boundary:
            } else {

              IPoint3d localPIni = localEdge.getVerticesList().get(0).getCoords();
              IPoint3d localPFin = localEdge.getVerticesList().get(1).getCoords();

              boolean isOuterEdge = false;
              for (Edge globalBoundaryEdge : allGlobalModelBoundaryEdges) {

                IPoint3d globalPIni = globalBoundaryEdge.getVerticesList().get(0).getCoords();
                IPoint3d globalPFin = globalBoundaryEdge.getVerticesList().get(1).getCoords();

                if (ComputationalGeometry.isPointOnStraightLine(localPIni, globalPIni, globalPFin)
                    && ComputationalGeometry.isPointOnStraightLine(localPFin, globalPIni, globalPFin)) {
                  isOuterEdge = true;
                  break;
                }
              }
              // If the edge belongs to the global boundary, it will not receive
              // the boundary conditions from the global problem.
              if (isOuterEdge) {
                boundaryInformation.add(0);
                break;
                // If the edge does not belong to the global boundary, it will
                // receive the boundary conditions from the global problem.
              } else if (!isOuterEdge) {
                boundaryInformation.add(simulationManager.getBoundaryInformationNumber());
                break;
              }
            }

          }

        }
        localElement.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation);
      }
    }

  }

  public void setBoundaryInformation3() {

    for (Model localModel : simulationManager.getGlobalLocalDataManager().getLocalModelsList()) {

      // All the boundary edges of the local models
      // ArrayList<ArrayList<Edge>> allLocalModelBoundaryEdges =
      // simulationManager.getGlobalLocalDataManager().getAllLocalModelsBoundaryEdges();

      // All the boundary edges of the global model
      // ArrayList<Edge> allGlobalModelBoundaryEdges =
      // simulationManager.getGlobalLocalDataManager().getGlobalModelBoundaryEdges();

      for (Element localElement : localModel.getElementsList()) {

        ArrayList<Integer> boundaryInformation = new ArrayList<Integer>();

        // Heds of the local element
        HalfEdgeDataStructure localElementHeds = simulationManager.getGlobalLocalDataManager()
            .getElementHalfEdgeDataStructure(localElement);

        // All the edges of the local element
        LinkedList<Edge> localElementEdges = localElementHeds.getEdgesList();

        for (Edge localEdge : localElementEdges) {

          // for (ArrayList<Edge> localModelBoundaryEdges : allLocalModelBoundaryEdges) {

          // If the edge does not belong to the local boundary, it will not
          // receive the boundary conditions from the global problem:
          // if (!this.isLocalBoundaryEdge(localEdge, localModelBoundaryEdges)) {
          if (!this.isLocalBoundaryEdge2(localEdge)) {
            boundaryInformation.add(0);

            // If the edge belongs to the local boundary, check if it also
            // belongs to the global boundary:
          } else {
            boundaryInformation.add(3);
          }

          /*
           * else { IPoint3d localPIni = localEdge.getVerticesList().get(0).getCoords();
           * IPoint3d localPFin = localEdge.getVerticesList().get(1).getCoords(); boolean
           * isOuterEdge = false; for (Edge globalBoundaryEdge :
           * allGlobalModelBoundaryEdges) { IPoint3d globalPIni =
           * globalBoundaryEdge.getVerticesList().get(0).getCoords(); IPoint3d globalPFin
           * = globalBoundaryEdge.getVerticesList().get(1).getCoords(); if
           * (ComputationalGeometry.isPointOnStraightLine(localPIni, globalPIni,
           * globalPFin) && ComputationalGeometry.isPointOnStraightLine(localPFin,
           * globalPIni, globalPFin)) { isOuterEdge = true; break; } } // If the edge
           * belongs to the global boundary, it will not receive // the boundary
           * conditions from the global problem. if (isOuterEdge) {
           * boundaryInformation.add(0); break; // If the edge does not belong to the
           * global boundary, it will // receive the boundary conditions from the global
           * problem. } else if (!isOuterEdge) {
           * boundaryInformation.add(simulationManager. getBoundaryInformationNumber());
           * break; } }
           */

          // }

        }
        localElement.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation);
        
        if (localElement.getLabel().equals("21870")) {
			System.out.println(boundaryInformation);
		}
      }
    }

  }

  /**
   * Checks whether an edge belongs to the set of boundary edges of a local model.
   * 
   * @author Gabriela Fonseca
   * @param localEdge                   The edge to be checked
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

  public boolean isLocalBoundaryEdge(Edge localEdge) {
    boolean a = false;

    Vertex ini = localEdge.getVerticesList().get(0);
    double iniY = ini.getCoords().getY();
    double iniX = ini.getCoords().getX();

    Vertex fin = localEdge.getVerticesList().get(1);
    double finY = fin.getCoords().getY();
    double finX = fin.getCoords().getX();

    if (Math.abs(iniY - 2.5) < 1e-4 && Math.abs(finY - 2.5) < 1e-4) {
      a = true;
    }

    else if (Math.abs(iniY - 4.0) < 1e-4 && Math.abs(finY - 4.0) < 1e-4) {
      a = true;
    }

    else if (Math.abs(iniX - 0.0) < 1e-4 && Math.abs(finX - 0.0) < 1e-4) {
      a = true;
    }

    else if (Math.abs(iniX - 1.0) < 1e-4 && Math.abs(finX - 1.0) < 1e-4) {
      a = true;
    }
    return a;
  }

  public boolean isLocalBoundaryEdge2(Edge localEdge) {
    
    boolean[] boundary = simulationManager.getLocalBoundary();
    
    boolean a = false;

    Vertex ini = localEdge.getVerticesList().get(0);
    double iniY = ini.getCoords().getY();
    double iniX = ini.getCoords().getX();

    Vertex fin = localEdge.getVerticesList().get(1);
    double finY = fin.getCoords().getY();
    double finX = fin.getCoords().getX();
    
    double iniXboundary = simulationManager.getLocalProblemCenterPoint().getX() - simulationManager.getLocalProblemWidth()/2; 
    double finXboundary = simulationManager.getLocalProblemCenterPoint().getX() + simulationManager.getLocalProblemWidth()/2;
    
    double iniYboundary = simulationManager.getLocalProblemCenterPoint().getY() - simulationManager.getLocalProblemHeight()/2; 
    double finYboundary = simulationManager.getLocalProblemCenterPoint().getY() + simulationManager.getLocalProblemHeight()/2;
    
    
    if (boundary[0] && Math.abs(iniY - iniYboundary) < 1e-4 && Math.abs(finY - iniYboundary) < 1e-4) {
      a = true;
    }

    else if (boundary[1] && Math.abs(iniY - finYboundary) < 1e-4 && Math.abs(finY - finYboundary) < 1e-4) {
      a = true;
    }

    else if (boundary[2] && Math.abs(iniX - iniXboundary) < 1e-4 && Math.abs(finX - iniXboundary) < 1e-4) {
      a = true;
    }
    
    else if (boundary[3] && Math.abs(iniX - finXboundary) < 1e-4 && Math.abs(finX - finXboundary) < 1e-4) {
      a = true;
    }
    return a;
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

        for (Element globalElement : this.getGlobalElementsForLocalModel()) {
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
   * Fills the "LOCAL_ELEMENTS" field for the local model's elements in the second
   * stage of Global-Local analysis. Each local element is defined as his own
   * local element.
   * 
   * @author Gabriela Fonseca
   */
  public void setLocalElementsStage2() {

    for (Model localModel : simulationManager.getGlobalLocalDataManager().getLocalModelsList()) {

      for (Element localElement : localModel.getElementsList()) {
        ArrayList<Element> localElements = new ArrayList<Element>();
        localElements.add(localElement);
        ((Element) localElement).setElementValues("LOCAL_ELEMENTS", localElements);
      }

    }

  }

  /**
   * This method removes the cloned degenerations when have a extra "init()" in
   * the elements to set global and local elements in the degenerations. Method to
   * GlobalLocalDegeneration and GlobalLocalPhysicallyNonlinearSimulationManager.
   * 
   * @author Larissa Novelli
   */
  public void removeDegenerationsReferExtraInitLocalModel() {

    for (Model localModel : simulationManager.getGlobalLocalDataManager().getLocalModelsList()) {

      for (Element localElement : localModel.getElementsList()) {

        ArrayList<Degeneration> degList = localElement.getDegenerations();
        ArrayList<Degeneration> newDegList = new ArrayList<Degeneration>();

        int numberDegOriginal = ((GFemElement) localElement).getIntegrationOrder()[0]
            * ((GFemElement) localElement).getIntegrationOrder()[1];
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
      crack.setAdaptiveLocalModel(true);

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

    // this.setUpElmsWithKinks(listOfCracks);
    // this.enrichingNodesElmsWithKink(listOfCracks);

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
            IPoint3d intersection1 = (IPoint3d) elem.getParametricElm()
                .getElementValues(listOfCracks.get(i).getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT);
            if (intersection1.isTheSame(kink)) {
              intersection1 = (IPoint3d) elem.getParametricElm()
                  .getElementValues(listOfCracks.get(i).getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT);
            }
            listOfCracks.get(i + 1);
            IPoint3d intersection2 = (IPoint3d) elem.getParametricElm()
                .getElementValues(listOfCracks.get(i + 1).getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT);
            if (intersection2.isTheSame(kink)) {
              intersection2 = (IPoint3d) elem.getParametricElm().getElementValues(
                  listOfCracks.get(i + 1).getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT);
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
                if (ComputationalGeometry.isPointInPolygon(listOfCracks.get(i).getFirstPoint(),
                    elem.getParametricElm().getIncidence())) {
                  IPoint3d kink = listOfCracks.get(i).getFirstPoint();
                  listOfCracks.get(i);
                  IPoint3d intersection1 = (IPoint3d) elem.getParametricElm().getElementValues(
                      listOfCracks.get(i).getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT);
                  if (intersection1.isTheSame(kink)) {
                    intersection1 = (IPoint3d) elem.getParametricElm().getElementValues(
                        listOfCracks.get(i).getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT);
                  }
                  listOfCracks.get(i + 1);
                  IPoint3d intersection2 = (IPoint3d) elem.getParametricElm().getElementValues(
                      listOfCracks.get(i + 1).getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT);
                  if (intersection2.isTheSame(kink)) {
                    intersection2 = (IPoint3d) elem.getParametricElm().getElementValues(
                        listOfCracks.get(i + 1).getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT);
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
                  IPoint3d intersection1 = (IPoint3d) elem.getParametricElm().getElementValues(
                      listOfCracks.get(i).getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT);
                  if (intersection1.isTheSame(kink)) {
                    intersection1 = (IPoint3d) elem.getParametricElm().getElementValues(
                        listOfCracks.get(i).getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT);
                  }
                  listOfCracks.get(i + 2);
                  IPoint3d intersection2 = (IPoint3d) elem.getParametricElm().getElementValues(
                      listOfCracks.get(i + 2).getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT);
                  if (intersection2.isTheSame(kink)) {
                    intersection2 = (IPoint3d) elem.getParametricElm().getElementValues(
                        listOfCracks.get(i + 2).getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT);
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
              IPoint3d intersection1 = (IPoint3d) elem.getParametricElm()
                  .getElementValues(listOfCracks.get(i).getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT);
              listOfCracks.get(i + 2);
              IPoint3d intersection2 = (IPoint3d) elem.getParametricElm().getElementValues(
                  listOfCracks.get(i + 2).getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT);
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
              listOfCracks.get(i + 1).enrichingNodes(nodesToBeEnrichedWithHeaviside, nodesToBeEnrichedFirstCrackPoint,
                  nodesToBeEnrichedLastCrackPoint);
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
              listOfCracks.get(i + 1).enrichingNodes(nodesToBeEnrichedWithHeaviside, nodesToBeEnrichedFirstCrackPoint,
                  nodesToBeEnrichedLastCrackPoint);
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
                listOfCracks.get(i + 1).enrichingNodes(nodesToBeEnrichedWithHeaviside, nodesToBeEnrichedFirstCrackPoint,
                    nodesToBeEnrichedLastCrackPoint);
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
                listOfCracks.get(i + 2).enrichingNodes(nodesToBeEnrichedWithHeaviside, nodesToBeEnrichedFirstCrackPoint,
                    nodesToBeEnrichedLastCrackPoint);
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
                listOfCracks.get(i + 1).enrichingNodes(nodesToBeEnrichedWithHeaviside, nodesToBeEnrichedFirstCrackPoint,
                    nodesToBeEnrichedLastCrackPoint);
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
                listOfCracks.get(i + 2).enrichingNodes(nodesToBeEnrichedWithHeaviside, nodesToBeEnrichedFirstCrackPoint,
                    nodesToBeEnrichedLastCrackPoint);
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
                listOfCracks.get(i + 2).enrichingNodes(nodesToBeEnrichedWithHeaviside, nodesToBeEnrichedFirstCrackPoint,
                    nodesToBeEnrichedLastCrackPoint);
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
                listOfCracks.get(i + 2).enrichingNodes(nodesToBeEnrichedWithHeaviside, nodesToBeEnrichedFirstCrackPoint,
                    nodesToBeEnrichedLastCrackPoint);
              }
            }
          }
        }
      }
    }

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

    ArrayList<Element> globalElements = this.getGlobalElementsForLocalModel();
    HalfEdgeDataStructure globalElementsHeds = simulationManager.getGlobalLocalDataManager()
        .getElementsListHalfEdgeDataStructure(globalElements);

    // Mesh refinement around the crack tip
    IPoint3d point = simulationManager.getInitialSecondPoint();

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
   * Returns the length of the global element that contains the crack tip point,
   * measured in x direction.
   * 
   * @author Gabriela Fonseca
   * @return The length of the global element.
   */
  public double getGlobalElementsLengthX() {

    GFemElement globalElement = (GFemElement) this.getCrackTipElement();

    ArrayList<IPoint3d> vertices = globalElement.getVertices2();

    double l = Math.abs(vertices.get(0).getX() - vertices.get(2).getX());

    return l;
  }

  /**
   * Returns the length of the global elements (considering a regular global
   * mesh).
   * 
   * @author Gabriela Fonseca
   * @return The length of the global elements, measured in y direction.
   */
  public double getGlobalElementsLengthY() {

    GFemElement globalElement = (GFemElement) this.getCrackTipElement();

    ArrayList<IPoint3d> vertices = globalElement.getVertices2();

    double l = Math.abs(vertices.get(0).getY() - vertices.get(2).getY());

    return l;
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

    ListIterator<Element> elements = simulationManager.getGlobalLocalDataManager().getGlobalModel().getElementsList()
        .listIterator();

    while (elements.hasNext()) {
      Element globalElement = elements.next();

      // First crack tip
      if (ComputationalGeometry.isPointInOrOnPolygon(new IPoint3d(lastCrackTip.getX(), lastCrackTip.getY()),
          globalElement.getVertices())) {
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
    NewLefmCrackGrowthByGfem firstCrack = new NewLefmCrackGrowthByGfem(simulationManager.getInitialFirstPoint(),
        simulationManager.getInitialSecondPoint(), "D0", localModel, simulationManager.getInitialFirstTheta(),
        simulationManager.getInitialSecondTheta(), simulationManager.getFracModes(),
        simulationManager.getInteractIntegRadiusMultiplier(), simulationManager.getSingleOrDoubleCrackTip(),
        simulationManager.getCrackIncrement());

    ((GFemModel) localModel).getDiscontinuitiesNewLefmCrack().add(firstCrack);
    ((GFemModel) localModel).setDiscontinuityType(NewLefmCrackGrowthByGfem.class.getSimpleName());

    if (simulationManager.isAdaptiveLocalModel()) {
      firstCrack.setGlobalModel(simulationManager.getGlobalLocalDataManager().getGlobalModel());
      firstCrack.setEvaluationModel(simulationManager.getEvaluationModel());
      firstCrack.setAdaptiveLocalModel(true);
      firstCrack.setLastCrack(true);
      firstCrack.setInitialNotch(true);
      firstCrack.buildNotch();

    } else {
      firstCrack.setGlobalModel(simulationManager.getGlobalLocalDataManager().getGlobalModel());

      // karla doutorado
      firstCrack.setEvaluationModel(simulationManager.getEvaluationModel());
      // karla doutorado

      firstCrack.setAdaptiveLocalModel(false);

      // karla doutorado
      firstCrack.setLastCrack(true);
      firstCrack.setInitialNotch(true);
      // karla doutorado
      firstCrack.buildNotch();
    }

  }

  public void addInitialNotch2() {

    Model localModel = simulationManager.getGlobalLocalDataManager().getLocalModelsList().get(0);
    NewLefmCrackGrowthByGfem firstCrack = new NewLefmCrackGrowthByGfem(simulationManager.getInitialFirstPoint(),
        simulationManager.getInitialSecondPoint(), "D0", localModel, simulationManager.getInitialFirstTheta(),
        simulationManager.getInitialSecondTheta(), simulationManager.getFracModes(),
        simulationManager.getInteractIntegRadiusMultiplier(), simulationManager.getSingleOrDoubleCrackTip(),
        simulationManager.getCrackIncrement());

    ((GFemModel) localModel).getDiscontinuitiesNewLefmCrack().add(firstCrack);
    ((GFemModel) localModel).setDiscontinuityType(NewLefmCrackGrowthByGfem.class.getSimpleName());

    if (simulationManager.isAdaptiveLocalModel()) {
      firstCrack.setGlobalModel(simulationManager.getGlobalLocalDataManager().getGlobalModel());
      firstCrack.setEvaluationModel(simulationManager.getEvaluationModel());
      firstCrack.setAdaptiveLocalModel(true);
      firstCrack.setLastCrack(true);
      firstCrack.setInitialNotch(true);
      firstCrack.buildNotch();

    } else {
      firstCrack.setAdaptiveLocalModel(false);
      firstCrack.buildNotch2();
    }

  }

  // Karla doutorado

  /**
   * Returns the global elements that will form the adaptive local problem for
   * GlobalLocalCrackPropagationSimulationManager.
   * <p>
   * (1) Find all the global elements that intersects a crack segment; (2) Mark
   * the nodes of these elements as "crackNodes" (these are all the global nodes
   * that will be enriched with the local solution); (3) The local domain is
   * defined by the union of global elements sharing a "crackNode".
   * 
   * @see"A Two-Scale Approach for the Analysis of Propagating Three-Dimensional Fractures",
   * J.P.A Pereira, D.J. Kim, C.A. Duarte - 2012.
   * <p>
   * NOTE: This method also sets the global enriched nodes.
   * @author Gabriela Fonseca
   * @return globalElementsForLocalModel A list with global elements that will
   *         form the local model.
   */
  public ArrayList<Element> getGlobalElementsForAdaptiveLocalModel() {

    ArrayList<Element> globalElementsForLocalModel = new ArrayList<Element>();

    ArrayList<Node> globalCrackedNodes = new ArrayList<Node>();

    ArrayList<Element> globalCrackedElements = new ArrayList<Element>();

    ArrayList<IPoint3d> allFirstPoints = ((GlobalLocalCrackPropagationSimulationManager) simulationManager)
        .getListOfFirstPoints();

    ArrayList<IPoint3d> allLastPoints = ((GlobalLocalCrackPropagationSimulationManager) simulationManager)
        .getListOfLastPoints();

    for (int i = 0; i < allFirstPoints.size(); i++) {
      IPoint3d auxFirstPoint = allFirstPoints.get(i);
      IPoint3d auxLastPoint = allLastPoints.get(i);

      for (Element globalElement : simulationManager.getGlobalLocalDataManager().getGlobalModel().getElementsList()) {

        boolean crackTipInsideElement = false;
        boolean crackSegmentIntersectsElement = false;

        ArrayList<IPoint3d> globalVertices = globalElement.getVertices2();

        if (ComputationalGeometry.isPointInPolygon(auxFirstPoint, globalVertices)
            || ComputationalGeometry.isPointInPolygonByRayCast2(globalVertices, auxLastPoint)) {
          crackTipInsideElement = true;
        }

        if (!crackTipInsideElement) {
          ArrayList<ElementNode> incidence = globalElement.getIncidence();

          for (int j = 0; j < incidence.size(); j++) {
            if (j != incidence.size() - 1) {

              if (ComputationalGeometry.intersects(auxFirstPoint, auxLastPoint, incidence.get(j),
                  incidence.get(j + 1))) {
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
          if (!globalCrackedElements.contains(globalElement)) {
            globalCrackedElements.add(globalElement);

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

        }

      }

    }

    // globalCrackedNodes.remove(simulationManager.getGlobalLocalDataManager().getGlobalModel().getNodesList().get(62));
    // globalCrackedNodes.remove(simulationManager.getGlobalLocalDataManager().getGlobalModel().getNodesList().get(91));
    //
    // globalElementsForLocalModel.remove(simulationManager.getGlobalLocalDataManager().getGlobalModel().getElementsList().get(59));
    // globalElementsForLocalModel.remove(simulationManager.getGlobalLocalDataManager().getGlobalModel().getElementsList().get(87));

    simulationManager.setGlobalEnrichedNodes(globalCrackedNodes);

    // for (int h = 0; h < globalElementsForLocalModel.size(); h++) {
    // String s = globalElementsForLocalModel.get(h).getLabel();
    // System.out.println("Elementos globais selecionados:");
    // System.out.println(s);
    // }

    return globalElementsForLocalModel;

  }
  
  //Karla doutorado
  
  public Element getElementGFem(Model modelNew) {

	    ArrayList<Element> elements = modelNew.getElementsList();

	    GFemElement elementFinal= new GFemElement();

	    IPoint3d point = new IPoint3d(3.5, 8, 0);

	    for (int i = 0; i < elements.size(); i++) {
	      GFemElement elementAux = (GFemElement) elements.get(i);
	      ArrayList<IPoint3d> vertices = elementAux.getVertices2();
	      
	      if(ComputationalGeometry.isPointInOrOnPolygon(point, vertices)) {
	        elementFinal=elementAux;
	        break;
	      }

	    }
	    
	    System.out.println("Element Procurado: " + elementFinal.getLabel());
	    for(int k=0; k<elementFinal.getIncidence().size();k++) {
	    	System.out.println("1: " + elementFinal.getIncidence().get(k).getPoint().getX() + "   " +elementFinal.getIncidence().get(k).getPoint().getY());
	    }

	    return elementFinal;
	  }
  
  //Karla doutorado

  // # END LOCAL SETUPER METHODS #

}// end class
