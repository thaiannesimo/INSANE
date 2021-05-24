package br.ufmg.dees.insane.solution.globallocal.setuper.localsetuper;

import br.ufmg.dees.insane.analysismodel.GFemAnalysisModel;
import br.ufmg.dees.insane.analysismodel.GFemPlaneStrain;
import br.ufmg.dees.insane.analysismodel.GFemPlaneStress;
import br.ufmg.dees.insane.analysismodel.PlaneStrain;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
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
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.mesh.consistence.Divisions;
import br.ufmg.dees.insane.model.mesh.nodegeneration.LineBasedMesh;
import br.ufmg.dees.insane.model.mesh.transfinitemapping.mesh.TransfiniteMapping;
import br.ufmg.dees.insane.model.modeldatamanager.NumericalIntegrationDataManager;
import br.ufmg.dees.insane.model.numericalintegrationredefinition.NumericalIntegrationRedefinition;
import br.ufmg.dees.insane.solution.globallocal.setuper.globalsetuper.GlobalSetuperGfem;
import br.ufmg.dees.insane.solution.globallocal.simulationmanager.GlobalLocalCrackPropagationSimulationManager;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;
import java.util.Collections;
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

  // Temporário até armazenar globalElementsForLocalModel GMF
  double boundaryError = 0.0;
  ArrayList<Element> enrichmentZoneElements = new ArrayList<Element>();
  ArrayList<Element> boundaryElements = new ArrayList<Element>();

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

    // ADAPTIVE LEFM:
    if (simulationManager.isAdaptiveLEFMAnalysis()) {

      // A1 Strategy: enrichment zone + buffer zone
      if (simulationManager.isA1Strategy()) {

        if (simulationManager.isAdaptiveTest()) {
          globalElementsForLocalModel = this.getGlobalElementsAdaptiveTest_A1();
        } else {
          globalElementsForLocalModel = this.getLocalDomainAdaptiveLEFM_A1();
        }

        // A2 Strategy: elements intersected by the crack + buffer zone
      } else if (simulationManager.isA2Strategy()) {

        if (simulationManager.isAdaptiveTest()) {
          globalElementsForLocalModel = this.getGlobalElementsAdaptiveTest_A2();
        } else {
          globalElementsForLocalModel = this.getLocalDomainAdaptiveLEFM_A2();
        }

      } else if (simulationManager.isAdaptiveCycles()) {
        // globalElementsForLocalModel =
        // this.getGlobalElementsAdaptiveTest_A2();
        globalElementsForLocalModel = this.getGlobalElementsAdaptiveCycles();
      }
      // AUTOMATED LEFM:
    } else if (simulationManager.isAdaptiveLocalModel()) {

      globalElementsForLocalModel = this.getGlobalElementsForAdaptiveLocalModel();
    }

    // AUTOMATED LINS 2019:
    else if (simulationManager.isLins2019()) {

      GlobalSetuperGfem gSetuper = (GlobalSetuperGfem) simulationManager.getGlobalProblemSetuper();
      gSetuper.getAllEnrichedGlobalNodes();

      ArrayList<Node> enrichedNodes = simulationManager.getGlobalEnrichedNodes();
      for (Node node : enrichedNodes) {

        ArrayList<Element> cloud = simulationManager.getGlobalLocalDataManager().getGlobalNodeCloud(node);
        for (Element auxElem : cloud) {
          if (!globalElementsForLocalModel.contains(auxElem)) {
            globalElementsForLocalModel.add(auxElem);

          }
        }

      }

    }

    // PRESCRIBED LOCAL DOMAIN:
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

    simulationManager.getGlobalLocalDataManager().setLocalDomain(globalElementsForLocalModel);

  }

  /**
   * Returns a Half Edge Data Structure (HEDS) of the adaptive local problem,
   * after mesh refinement using Transfinite Mapping (TFM).
   * 
   * @author Gabriela Fonseca
   * @return localProblemHeds HalfEdgeDataStructure of the local problem.
   */
  public HalfEdgeDataStructure getLocalModelTfmHeds() {

    // GMF Global Elements
    // ArrayList<Element> globalElements =
    // this.getGlobalElementsForLocalModel();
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

            // }
          }
        }
        localElement.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation);

        // System.out.println(localElement.getLabel() + " BI = " +
        // boundaryInformation.get(0) + " " + boundaryInformation.get(1) + " " +
        // boundaryInformation.get(2) + " " + boundaryInformation.get(3));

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

    // GMF Global Elements
    // ArrayList<Element> globalElements =
    // this.getGlobalElementsForLocalModel();
    ArrayList<Element> globalElements = simulationManager.getGlobalLocalDataManager().getLocalDomain();
    HalfEdgeDataStructure globalElementsHeds = simulationManager.getGlobalLocalDataManager().getElementsListHalfEdgeDataStructure(globalElements);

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
      firstCrack.buildNotch();
    }

  }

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

    if (simulationManager.isLins2019()) {

      globalCrackedNodes = this.getCrackedNodes();
      for (Node node : globalCrackedNodes) {

        ArrayList<Element> cloud = simulationManager.getGlobalLocalDataManager().getGlobalNodeCloud(node);
        for (Element auxElem : cloud) {
          if (!globalElementsForLocalModel.contains(auxElem)) {
            globalElementsForLocalModel.add(auxElem);

          }
        }

      }
      // Apenas para encontrar o erro na z.e e no contorno:
      ArrayList<Element> crackElements = this.getCrackElementsOLD();
    } else {

      ArrayList<Element> globalCrackedElements = new ArrayList<Element>();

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

      for (Element e : globalCrackedElements) {
        if (!this.enrichmentZoneElements.contains(e)) {
          this.enrichmentZoneElements.add(e);
        }
      }

      for (Node node : globalCrackedNodes) {
        ArrayList<Element> cloud = simulationManager.getGlobalLocalDataManager().getGlobalNodeCloud(node);

        for (Element auxElement : cloud) {
          if (!globalElementsForLocalModel.contains(auxElement)) {
            globalElementsForLocalModel.add(auxElement);

            if (!this.boundaryElements.contains(auxElement) && !this.enrichmentZoneElements.contains(auxElement)) {
              this.boundaryElements.add(auxElement);
            }

          }

        }

      }
    }
    simulationManager.setGlobalEnrichedNodes(globalCrackedNodes);

    return globalElementsForLocalModel;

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
   * This method identifies the local domain returning a list of global
   * elements. These elements are adaptivily selected using the ZZ-BD error
   * estimator. Works only for 2-D Linear Elastic Fracture Mechanics models.
   * 
   * @author Gabriela Fonseca
   */
  public ArrayList<Element> getLocalDomainAdaptiveLEFM_A1() {

    System.out.println("\nStarting the local domain calculation...");

    int step = 0;
    // A list of global elements corresponding to the local domain:
    ArrayList<Element> localDomain = new ArrayList<Element>();

    // The enrichment zone: elements with the highest errors + cracked elements:
    ArrayList<Element> enrichmentZone = this.selectEnrichmentZone();

    System.out.println("\nElements in the enrichment zone = " + enrichmentZone.size());
    // The total error in the enrichment zone:
    double enrZoneError = this.getErrorSum(enrichmentZone);
    System.out.println("Error in the enrichment zone = " + enrZoneError);

    ZZBDErrorEstimator zz = new ZZBDErrorEstimator();
    zz.setModel((GFemModel) this.simulationManager.getGlobalLocalDataManager().getGlobalModel());

    zz.setModel((GFemModel) this.simulationManager.getGlobalLocalDataManager().getGlobalModel());

    double relativeErrorEZ = zz.getExactRelativeError(enrichmentZone);
    System.out.println("Relative error (exact) in the enrichment zone = " + relativeErrorEZ);

    // The initial boundary layer around the enrichment zone:
    ArrayList<Element> initialboundaryLayer = this.getBoundaryLayer(enrichmentZone);

    // The total error in the boundary layer:
    double initialBoundaryError = this.getErrorSum(initialboundaryLayer);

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

    if (ratio > this.simulationManager.getBufferZoneParameter()) {

      do {
        step++;

        // Adding one layer of elements:
        ArrayList<Element> extraBoundaryLayer = this.getBoundaryLayer(localDomain);
        // System.out.println("\n Countour elements:");
        // for(Element e: extraBoundaryLayer) {
        // System.out.println(e.getLabel());
        // }

        // Calculating the new boundary error:
        double newBoundaryError = this.getErrorSum(extraBoundaryLayer);

        // Calculating the new ratio:
        ratio = newBoundaryError / enrZoneError;

        System.out.println("\nStep " + (step + 1) + " : Boundary error (" + extraBoundaryLayer.size() + ") = " + newBoundaryError + ", ratio = " + ratio);

        double relativeErrorB2 = zz.getEstimatedRelativeError(extraBoundaryLayer);
        System.out.println("Relative error (estimated) in the boundary = " + relativeErrorB2);

        // Updating the local domain:
        ArrayList<Element> aux_LocalDomain = new ArrayList<Element>();
        aux_LocalDomain.addAll(localDomain);
        aux_LocalDomain.addAll(extraBoundaryLayer);

        localDomain = aux_LocalDomain;

      } while (ratio > this.simulationManager.getBufferZoneParameter());
    }

    return localDomain;
  }

  /**
   * Returns a list with global elements for the adaptive local domain. This
   * list includes only the elements with the highest estimated errors. This
   * method also sets the global nodes to be enriched with the global-local
   * functions.
   * 
   * @author Gabriela Fonseca
   */
  public ArrayList<Element> selectEnrichmentZone() {

    ArrayList<Element> enrZoneElements = new ArrayList<Element>();

    ArrayList<Element> maxErrorElements = new ArrayList<Element>();

    ArrayList<Element> globalElements = this.simulationManager.getGlobalLocalDataManager().getGlobalModel().getElementsList();

    ZZBDErrorEstimator zz_globalProblem = ((GlobalLocalCrackPropagationSimulationManager) simulationManager).getZz_GlobalProblem();

    double maxError = zz_globalProblem.getMaxError();

    double enrichmentZoneParam = 0.25 * maxError;

    // 1)GETTING THE CRACKED ELEMENTS:

    ArrayList<Element> crackElements = this.getCrackedElements();

    for (Element e : crackElements) {
      if (!enrZoneElements.contains(e)) {
        enrZoneElements.add(e);
      }
    }

    // Getting the initial global problem error estimator:
    ZZBDErrorEstimator zz_global = ((GlobalLocalCrackPropagationSimulationManager) this.simulationManager).getZz_GlobalProblem();

    // Getting the error of each global element:
    ArrayList<Double> errorList = zz_global.getErrorList();

    // 1) Selecting the elements with the highest errors:
    for (int i = 0; i < errorList.size(); i++) {
      double currentError = errorList.get(i);
      if (currentError > enrichmentZoneParam) {
        maxErrorElements.add(globalElements.get(i));

      }

    }

    for (Element globalElement : maxErrorElements) {
      // System.out.println(globalElement.getLabel());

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

    // Storing the enrichment zone in the data manager:
    this.simulationManager.getGlobalLocalDataManager().setEnrichmentZone(enrZoneElements);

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

    if (this.simulationManager.isIncludeEnrichmentRadius()) {
      crackElements = this.getCrackedElements_EnrichmentRadius();
    }

    // LINS 2019:
    if (simulationManager.isLins2019()) {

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

            // Apenas os nós atravessados pela trinca
            if (checkXSup > 0.0 || Math.abs(checkXSup) < 1e-6) {  // x<=0.5
              if (checkYInf > 0.0 || Math.abs(checkYInf) < 1e-6) { // y>=0.5-h
                if (checkYSup > 0.0 || Math.abs(checkYSup) < 1e-6) { // y<=0.5+h
                  cont1++;

                }
              }

            }

          }

          if (cont1 == 4) {
            // TODOS OS NÓS DENTRO DOS LIMITES: ZONA DE ENRIQUECIMENTO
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
  public ArrayList<Element> getCrackedElementsWithoutRadius() {

    ArrayList<Element> crackElements = new ArrayList<Element>();

    // LINS 2019:
    if (simulationManager.isLins2019()) {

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

            // Apenas os nós atravessados pela trinca
            if (checkXSup > 0.0 || Math.abs(checkXSup) < 1e-6) {  // x<=0.5
              if (checkYInf > 0.0 || Math.abs(checkYInf) < 1e-6) { // y>=0.5-h
                if (checkYSup > 0.0 || Math.abs(checkYSup) < 1e-6) { // y<=0.5+h
                  cont1++;

                }
              }

            }

          }

          if (cont1 == 4) {
            // TODOS OS NÓS DENTRO DOS LIMITES: ZONA DE ENRIQUECIMENTO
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

            // Apenas os nós atravessados pela trinca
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
            // TODOS OS NÓS DENTRO DOS LIMITES: ZONA DE ENRIQUECIMENTO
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

        if (simulationManager.getLinsMinimal3Edges()) {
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
   * Returns the sum of the estimated errors in each element of the list.
   * 
   * @author Gabriela Fonseca
   */
  public double getErrorSum(ArrayList<Element> elemList) {

    double errorSum = 0.0;
    double errorSum2 = 0.0;

    for (Element e : elemList) {
      double errorNorm = (Double) ((GFemElement) e).getElementValues(GFemElement.ERROR_ZZBD);
      double e2 = errorNorm * errorNorm;

      errorSum2 += e2;
    }

    errorSum = Math.sqrt(errorSum2);
    return errorSum;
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
   * Returns a list with global elements for the adaptive local domain. This
   * list includes only the elements with the highest estimated errors.
   * 
   * @author Gabriela Fonseca
   */
  public ArrayList<Element> selectEnrichmentZoneOLD() {
    // System.out.println("Max. error elements:");

    ArrayList<Element> selectedElements = new ArrayList<Element>();

    ArrayList<Element> maxErrorElements = new ArrayList<Element>();

    ArrayList<Node> globalEnrichedNodes = new ArrayList<Node>();

    ArrayList<Element> globalElements = this.simulationManager.getGlobalLocalDataManager().getGlobalModel().getElementsList();

    ZZBDErrorEstimator zz_globalProblem = ((GlobalLocalCrackPropagationSimulationManager) simulationManager).getZz_GlobalProblem();

    double maxError = zz_globalProblem.getMaxError();

    double enrichmentZoneParam = 0.25 * maxError;
    // double enrichmentZoneParam =
    // this.simulationManager.getEnrichmentZoneParameter();

    // 1)GETTING THE CRACKED ELEMENTS:
    // Getting the elements intersected by the crack:
    ArrayList<Node> crackNodes = this.getCrackedNodes();

    for (Node crackNode : crackNodes) {
      if (!globalEnrichedNodes.contains(crackNode)) {
        globalEnrichedNodes.add(crackNode);

      }
    }

    // Getting elements and nodes intersecting the crack:

    ArrayList<Element> crackElements = this.getCrackElementsOLD();

    for (Element e : crackElements) {
      if (!selectedElements.contains(e)) {
        selectedElements.add(e);
      }
    }

    // Getting the initial global problem estimator:
    ZZBDErrorEstimator zz_global = ((GlobalLocalCrackPropagationSimulationManager) this.simulationManager).getZz_GlobalProblem();

    // Getting the error of each global element:
    ArrayList<Double> errorList = zz_global.getErrorList();

    // 1) Selecting the elements with the highest errors:
    for (int i = 0; i < errorList.size(); i++) {
      double currentError = errorList.get(i);
      // if (currentError > (maximumError / enrichmentZoneParam)) {
      if (currentError > enrichmentZoneParam) {
        maxErrorElements.add(globalElements.get(i));

      }

    }

    for (Element globalElement : maxErrorElements) {
      // System.out.println(globalElement.getLabel());

      // Adding to the enrichment zone list:
      if (!this.enrichmentZoneElements.contains(globalElement)) {
        this.enrichmentZoneElements.add(globalElement);
      }

      // Check if the element was misplaced in boundaryElements:

      // Removing from boundaryElements list:
      if (this.boundaryElements.contains(globalElement)) {
        this.boundaryElements.remove(globalElement);
      }
    }

    // 2) Setting the global nodes to be enriched with global-local functions

    for (Element globalElement : maxErrorElements) {

      for (ElementNode globalElmNode : globalElement.getIncidence()) {

        Node globalNode = globalElmNode.getNode();

        if (!globalEnrichedNodes.contains(globalNode)) {
          globalEnrichedNodes.add(globalNode);

        }

        // 3) Getting the cloud of each element belonging to maxErrorElements:
        // smallest local domain - without buffer zone

        ArrayList<Element> cloud = this.simulationManager.getGlobalLocalDataManager().getGlobalNodeCloud(globalNode);

        for (Element e : cloud) {

          if (!selectedElements.contains(e)) {
            selectedElements.add(e);

            // Adding to the boundary list:
            if (simulationManager.getLocalDomainStrategy().equals(GlobalLocalCrackPropagationSimulationManager.EnrichmentZone)) {
              if (!this.boundaryElements.contains(e) && !this.enrichmentZoneElements.contains(e)) {
                this.boundaryElements.add(e);
              }
            }

          }
        }
      }
    }

    this.simulationManager.setGlobalEnrichedNodes(globalEnrichedNodes);
    System.out.println("\nEnr. zone elements: " + this.enrichmentZoneElements.size());
    System.out.println("Enr. zone error = " + this.getErrorSum(this.enrichmentZoneElements));
    // for(Element e: this.enrichmentZoneElements) {
    // System.out.println(e.getLabel());
    // }

    return selectedElements;

  }

  /**
   * Selects the elements and nodes intersecting the crack segment.
   * 
   * @author Gabriela Fonseca
   */
  public ArrayList<Element> getCrackElementsOLD() {

    ArrayList<Element> crackElements = new ArrayList<Element>();

    ArrayList<Node> globalCrackedNodes = new ArrayList<Node>();

    // LINS 2019:
    if (simulationManager.isLins2019()) {

      ArrayList<Node> crackNodes = this.getCrackedNodes();

      for (Node node : crackNodes) {

        ArrayList<Element> cloud = simulationManager.getGlobalLocalDataManager().getGlobalNodeCloud(node);
        for (Element auxElem : cloud) {
          int cont = 0;

          if (!crackElements.contains(auxElem)) {
            crackElements.add(auxElem);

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
              if (!this.enrichmentZoneElements.contains(auxElem)) {
                this.enrichmentZoneElements.add(auxElem);
              }
            }

            else {
              // NEM TODOS OS NÓS DENTRO DOS LIMITES: CONTORNO

              if (simulationManager.getLocalDomainStrategy().equals(GlobalLocalCrackPropagationSimulationManager.EnrichmentZone) || simulationManager.isAdaptiveLocalModel()) {
                if (!this.boundaryElements.contains(auxElem)) {
                  this.boundaryElements.add(auxElem);
                }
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
            if (!crackElements.contains(globalElement)) {
              crackElements.add(globalElement);

              // if (!this.getEnrichmentZoneElements().contains(globalElement))
              // {
              // this.getEnrichmentZoneElements().add(globalElement);
              // }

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
          if (!crackElements.contains(auxElement)) {
            crackElements.add(auxElement);

            // if (!this.getEnrichmentZoneElements().contains(auxElement) &&
            // !this.getBoundaryElements().contains(auxElement)) {
            // this.getBoundaryElements().add(auxElement);
            // }

          }

        }

      }

    }

    return crackElements;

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
                if (!this.boundaryElements.contains(cloudElement) && !globalElemList.contains(cloudElement)) {
                  this.boundaryElements.add(cloudElement);

                }
              }
            } else {

              if (!this.boundaryElements.contains(cloudElement) && !globalElemList.contains(cloudElement)) {
                this.boundaryElements.add(cloudElement);

              }

            }
          }
        }
      }
    }

    return newElemList;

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
  public ArrayList<Element> getLocalDomainAdaptiveLEFM_A2() {

    System.out.println("\nStarting the local domain calculation...");

    
    ArrayList<Double> boundaryRelativeEstimatedErrors = new ArrayList<Double>();
    ArrayList<Double> boundaryAbsEstimatedErrors = new ArrayList<Double>();
    int step = 0;
    // A list of global elements corresponding to the local domain:
    ArrayList<Element> localDomain = new ArrayList<Element>();

    ArrayList<Element> enrichmentZone = this.getCrackedElements();

    System.out.println("\nElements in the enrichment zone = " + enrichmentZone.size());

    // The total error in the enrichment zone:
    double enrZoneError = this.getErrorSum(enrichmentZone);
    // System.out.println("Error in the enrichment zone = " + enrZoneError);

    ZZBDErrorEstimator zz = new ZZBDErrorEstimator();
    zz.setModel((GFemModel) this.simulationManager.getGlobalLocalDataManager().getGlobalModel());

    double relativeErrorEZ = zz.getExactRelativeError(enrichmentZone);
    System.out.println("Relative error (exact) in the enrichment zone = " + relativeErrorEZ);

    // The initial boundary layer around the enrichment zone:
    ArrayList<Element> initialboundaryLayer = this.getBoundaryLayer(enrichmentZone);
   for(Element e: initialboundaryLayer) {
     System.out.println(e.getLabel());
   }

    // The total error in the boundary layer:
    double initialBoundaryError = this.getErrorSum(initialboundaryLayer);
    boundaryAbsEstimatedErrors.add(initialBoundaryError);

    // The initial local domain: the smallest one:
    ArrayList<Element> initialLocalDomain = new ArrayList<Element>();
    initialLocalDomain.addAll(enrichmentZone);
    initialLocalDomain.addAll(initialboundaryLayer);

    // The ratio between the boundary and enrichment zone errors: adaptivity
    // criterion
    double ratio = initialBoundaryError / enrZoneError;
    System.out.println("\nStep " + (step + 1) + " : Boundary error (" + initialboundaryLayer.size() + ") = " + initialBoundaryError + ", ratio = " + ratio);

    double relativeErrorB = zz.getEstimatedRelativeError(initialboundaryLayer);
    boundaryRelativeEstimatedErrors.add(relativeErrorB);
    System.out.println("Relative error (estimated) in the boundary = " + relativeErrorB);

    double relativeErrorBExact = zz.getExactRelativeError(initialboundaryLayer);
    System.out.println("Relative error (exact) in the boundary = " + relativeErrorBExact);

    // The current local domain:
    localDomain = initialLocalDomain;

    if (ratio > this.simulationManager.getBufferZoneParameter()) {

      do {
        step++;

        // Adding one layer of elements:
        ArrayList<Element> extraBoundaryLayer = this.getBoundaryLayer(localDomain);
        // System.out.println("\n Countour elements:");
        // for(Element e: extraBoundaryLayer) {
        // System.out.println(e.getLabel());
        // }

        // Calculating the new boundary error:
        double newBoundaryError = this.getErrorSum(extraBoundaryLayer);
        boundaryAbsEstimatedErrors.add(newBoundaryError);

        // Calculating the new ratio:
        ratio = newBoundaryError / enrZoneError;

        System.out.println("\nStep " + (step + 1) + " : Boundary error (" + extraBoundaryLayer.size() + ") = " + newBoundaryError + ", ratio = " + ratio);

        double relativeErrorB2 = zz.getEstimatedRelativeError(extraBoundaryLayer);
        boundaryRelativeEstimatedErrors.add(relativeErrorB2);
        System.out.println("Relative error (estimated) in the boundary = " + relativeErrorB2);

        double relativeErrorBExact2 = zz.getExactRelativeError(extraBoundaryLayer);
        System.out.println("Relative error (exact) in the boundary = " + relativeErrorBExact2);

        // Updating the local domain:
        ArrayList<Element> aux_LocalDomain = new ArrayList<Element>();
        aux_LocalDomain.addAll(localDomain);
        aux_LocalDomain.addAll(extraBoundaryLayer);

        localDomain = aux_LocalDomain;

      } while (ratio > this.simulationManager.getBufferZoneParameter());
    }
    
    System.out.println("\n------------- RELATIVE BOUNDARY ERRORS (ESTIMATED): -------------");
    for(int a = 0; a< boundaryRelativeEstimatedErrors.size(); a++) {
      System.out.println(boundaryRelativeEstimatedErrors.get(a));
      
    }
    
    System.out.println("\n------------- ABSOLUTE BOUNDARY ERRORS (ESTIMATED): -------------");
    for(int a = 0; a< boundaryAbsEstimatedErrors.size(); a++) {
      System.out.println(boundaryAbsEstimatedErrors.get(a));
      
    }

    return localDomain;
  }

  /**
   * Returns a list with global elements for the adaptive local domain.
   * 
   * @author Gabriela Fonseca
   */
  public ArrayList<Element> getGlobalElementsAdaptiveTest_A1() {

    ArrayList<Element> localDomain = new ArrayList<Element>();

    // 1) ENRICHMENT ZONE
    if (simulationManager.getLocalDomainStrategy().equals(GlobalLocalCrackPropagationSimulationManager.EnrichmentZone)) {

      ArrayList<Element> enrZone = this.selectEnrichmentZone();

      ZZBDErrorEstimator zz = new ZZBDErrorEstimator();
      zz.setModel((GFemModel) this.simulationManager.getGlobalLocalDataManager().getGlobalModel());

      double relativeErrorEZ = zz.getExactRelativeError(enrZone);
      System.out.println("Relative error (exact) in the enrichment zone = " + relativeErrorEZ);

      ArrayList<Element> boundary = this.getBoundaryLayer(enrZone);
      localDomain.addAll(enrZone);
      localDomain.addAll(boundary);

      System.out.println("Elements in the boundary: " + boundary.size());

    }
    // 2) ENRICHMENT ZONE + 1 LAYER
    else if (simulationManager.getLocalDomainStrategy().equals("EnrichmentZone_1Layer")) {

      ArrayList<Element> enrZone = this.selectEnrichmentZone();

      ZZBDErrorEstimator zz = new ZZBDErrorEstimator();
      zz.setModel((GFemModel) this.simulationManager.getGlobalLocalDataManager().getGlobalModel());

      double relativeErrorEZ = zz.getExactRelativeError(enrZone);
      System.out.println("Relative error (exact) in the enrichment zone = " + relativeErrorEZ);

      ArrayList<Element> boundary = this.getBoundaryLayer(enrZone);

      ArrayList<Element> aux1 = new ArrayList<Element>();
      aux1.addAll(enrZone);
      aux1.addAll(boundary);

      ArrayList<Element> boundary2 = this.getBoundaryLayer(aux1);
      localDomain.addAll(aux1);
      localDomain.addAll(boundary2);

    }
    // 3) ENRICHMENT ZONE + 2 LAYERS
    else if (simulationManager.getLocalDomainStrategy().equals("EnrichmentZone_2Layers")) {
      ArrayList<Element> enrZone = this.selectEnrichmentZone();

      ZZBDErrorEstimator zz = new ZZBDErrorEstimator();
      zz.setModel((GFemModel) this.simulationManager.getGlobalLocalDataManager().getGlobalModel());

      double relativeErrorEZ = zz.getExactRelativeError(enrZone);
      System.out.println("Relative error (exact) in the enrichment zone = " + relativeErrorEZ);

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
    }

    // 4) ENRICHMENT ZONE + 3 LAYERS
    else if (simulationManager.getLocalDomainStrategy().equals("EnrichmentZone_3Layers")) {

      ArrayList<Element> enrZone = this.selectEnrichmentZone();

      ZZBDErrorEstimator zz = new ZZBDErrorEstimator();
      zz.setModel((GFemModel) this.simulationManager.getGlobalLocalDataManager().getGlobalModel());

      double relativeErrorEZ = zz.getExactRelativeError(enrZone);
      System.out.println("Relative error (exact) in the enrichment zone = " + relativeErrorEZ);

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
    }

    // 4) ENRICHMENT ZONE + 4 LAYERS
    else if (simulationManager.getLocalDomainStrategy().equals("EnrichmentZone_4Layers")) {

      ArrayList<Element> enrZone = this.selectEnrichmentZone();

      ZZBDErrorEstimator zz = new ZZBDErrorEstimator();
      zz.setModel((GFemModel) this.simulationManager.getGlobalLocalDataManager().getGlobalModel());

      double relativeErrorEZ = zz.getExactRelativeError(enrZone);
      System.out.println("Relative error (exact) in the enrichment zone = " + relativeErrorEZ);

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
    }

    return localDomain;

  }

  /**
   * Returns a list with global elements for the adaptive local domain.
   * 
   * @author Gabriela Fonseca
   */
  public ArrayList<Element> getGlobalElementsAdaptiveTest_A2() {

    // Selecting the enrichment zone:

    ArrayList<Element> localDomain = new ArrayList<Element>();

    // SMALLEST LOCAL DOMAIN DEFINED BY THE ENRICHMENT ZONE
    if (simulationManager.getLocalDomainStrategy().equals(GlobalLocalCrackPropagationSimulationManager.EnrichmentZone)) {
      ArrayList<Element> enrZone = this.getCrackedElements();
      
//      ArrayList<Element> crackedElem = this.getCrackedElementsWithoutRadius();

      // Storing the enrichment zone in the data manager:
      this.simulationManager.getGlobalLocalDataManager().setEnrichmentZone(enrZone);

      ZZBDErrorEstimator zz = new ZZBDErrorEstimator();
      zz.setModel((GFemModel) this.simulationManager.getGlobalLocalDataManager().getGlobalModel());

      double relativeErrorEZ = zz.getExactRelativeError(enrZone);
      System.out.println("Relative error (exact) in the enrichment zone = " + relativeErrorEZ);

      // Setting the nodes to be enriched with global-local functions:
      ArrayList<Node> nodesToBeEnriched = new ArrayList<Node>();
      for (Element e : enrZone) {
        for (ElementNode elmNode : e.getIncidence()) {
          Node n = elmNode.getNode();
          if (!nodesToBeEnriched.contains(n)) {
            nodesToBeEnriched.add(n);
          }
        }
      }
      simulationManager.setGlobalEnrichedNodes(nodesToBeEnriched);

      ArrayList<Element> boundary = this.getBoundaryLayer(enrZone);
      System.out.println("Elementos no contorno global:");
      for(Element e: boundary) {
        System.out.println(e.getLabel());
      }
      
      System.out.println("Erros exatos:");
      for(Element e: boundary) {
        System.out.println(((GFemElement) e).getElementValues(GFemElement.EXACT_ERROR));
      }
      
      localDomain.addAll(enrZone);
      localDomain.addAll(boundary);

      // ENRICHMENT ZONE + BUFFER ZONE
    } else if (simulationManager.getLocalDomainStrategy().equals("EnrichmentZone_1Layer")) {

      ArrayList<Element> enrZone = this.getCrackedElements();

//      ArrayList<Element> crackedElem = this.getCrackedElementsWithoutRadius();

      // Storing the enrichment zone in the data manager:
      this.simulationManager.getGlobalLocalDataManager().setEnrichmentZone(enrZone);

      ZZBDErrorEstimator zz = new ZZBDErrorEstimator();
      zz.setModel((GFemModel) this.simulationManager.getGlobalLocalDataManager().getGlobalModel());

      double relativeErrorEZ = zz.getExactRelativeError(enrZone);
      System.out.println("Relative error (exact) in the enrichment zone = " + relativeErrorEZ);

      // Setting the nodes to be enriched with global-local functions:
      ArrayList<Node> nodesToBeEnriched = new ArrayList<Node>();
      for (Element e : enrZone) {
        for (ElementNode elmNode : e.getIncidence()) {
          Node n = elmNode.getNode();
          if (!nodesToBeEnriched.contains(n)) {
            nodesToBeEnriched.add(n);
          }
        }
      }
      simulationManager.setGlobalEnrichedNodes(nodesToBeEnriched);

      ArrayList<Element> boundary = this.getBoundaryLayer(enrZone);

      ArrayList<Element> aux1 = new ArrayList<Element>();
      aux1.addAll(enrZone);
      aux1.addAll(boundary);

      ArrayList<Element> boundary2 = this.getBoundaryLayer(aux1);
      localDomain.addAll(aux1);
      localDomain.addAll(boundary2);

      // Storing the boundary elements in the data manager:
      this.simulationManager.getGlobalLocalDataManager().setBoundaryElements(boundary2);

    } else if (simulationManager.getLocalDomainStrategy().equals("EnrichmentZone_2Layers")) {
      ArrayList<Element> enrZone = this.getCrackedElements();

//      ArrayList<Element> crackedElem = this.getCrackedElementsWithoutRadius();

      // Storing the enrichment zone in the data manager:
      this.simulationManager.getGlobalLocalDataManager().setEnrichmentZone(enrZone);

      ZZBDErrorEstimator zz = new ZZBDErrorEstimator();
      zz.setModel((GFemModel) this.simulationManager.getGlobalLocalDataManager().getGlobalModel());

      double relativeErrorEZ = zz.getExactRelativeError(enrZone);
      System.out.println("Relative error (exact) in the enrichment zone = " + relativeErrorEZ);

      // Setting the nodes to be enriched with global-local functions:
      ArrayList<Node> nodesToBeEnriched = new ArrayList<Node>();
      for (Element e : enrZone) {
        for (ElementNode elmNode : e.getIncidence()) {
          Node n = elmNode.getNode();
          if (!nodesToBeEnriched.contains(n)) {
            nodesToBeEnriched.add(n);
          }
        }
      }
      simulationManager.setGlobalEnrichedNodes(nodesToBeEnriched);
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

      // Storing the boundary elements in the data manager:
      this.simulationManager.getGlobalLocalDataManager().setBoundaryElements(boundary3);

    }

    else if (simulationManager.getLocalDomainStrategy().equals("EnrichmentZone_3Layers")) {

      ArrayList<Element> enrZone = this.getCrackedElements();

//      ArrayList<Element> crackedElem = this.getCrackedElementsWithoutRadius();

      // Storing the enrichment zone in the data manager:
      this.simulationManager.getGlobalLocalDataManager().setEnrichmentZone(enrZone);

      ZZBDErrorEstimator zz = new ZZBDErrorEstimator();
      zz.setModel((GFemModel) this.simulationManager.getGlobalLocalDataManager().getGlobalModel());

      double relativeErrorEZ = zz.getExactRelativeError(enrZone);
      System.out.println("Relative error (exact) in the enrichment zone = " + relativeErrorEZ);

      // Setting the nodes to be enriched with global-local functions:
      ArrayList<Node> nodesToBeEnriched = new ArrayList<Node>();
      for (Element e : enrZone) {
        for (ElementNode elmNode : e.getIncidence()) {
          Node n = elmNode.getNode();
          if (!nodesToBeEnriched.contains(n)) {
            nodesToBeEnriched.add(n);
          }
        }
      }
      simulationManager.setGlobalEnrichedNodes(nodesToBeEnriched);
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

      // Storing the boundary elements in the data manager:
      this.simulationManager.getGlobalLocalDataManager().setBoundaryElements(boundary4);

    }

    // 4) ENRICHMENT ZONE + 4 LAYERS
    else if (simulationManager.getLocalDomainStrategy().equals("EnrichmentZone_4Layers")) {

      ArrayList<Element> enrZone = this.getCrackedElements();

//      ArrayList<Element> crackedElem = this.getCrackedElementsWithoutRadius();

      // Storing the enrichment zone in the data manager:
      this.simulationManager.getGlobalLocalDataManager().setEnrichmentZone(enrZone);

      ZZBDErrorEstimator zz = new ZZBDErrorEstimator();
      zz.setModel((GFemModel) this.simulationManager.getGlobalLocalDataManager().getGlobalModel());

      double relativeErrorEZ = zz.getExactRelativeError(enrZone);
      System.out.println("Relative error (exact) in the enrichment zone = " + relativeErrorEZ);

      // Setting the nodes to be enriched with global-local functions:
      ArrayList<Node> nodesToBeEnriched = new ArrayList<Node>();
      for (Element e : enrZone) {
        for (ElementNode elmNode : e.getIncidence()) {
          Node n = elmNode.getNode();
          if (!nodesToBeEnriched.contains(n)) {
            nodesToBeEnriched.add(n);
          }
        }
      }
      simulationManager.setGlobalEnrichedNodes(nodesToBeEnriched);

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

      // Storing the boundary elements in the data manager:
      this.simulationManager.getGlobalLocalDataManager().setBoundaryElements(boundary5);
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
    this.simulationManager.getGlobalLocalDataManager().setEnrichmentZone(enrichmentZone);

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

    // The total error in the enrichment zone:
    double enrZoneError = this.getErrorSum(enrichmentZone);
    System.out.println("Error in the enrichment zone = " + enrZoneError);

    ZZBDErrorEstimator zz = new ZZBDErrorEstimator();
    zz.setModel((GFemModel) this.simulationManager.getGlobalLocalDataManager().getGlobalModel());

    double relativeErrorEZ = zz.getExactRelativeError(enrichmentZone);
    System.out.println("Relative error (exact) in the enrichment zone = " + relativeErrorEZ);

    // The initial boundary layer around the enrichment zone:
    ArrayList<Element> initialboundaryLayer = this.getBoundaryLayer(enrichmentZone);

    // Storing the boundary elements in the data manager:
    this.simulationManager.getGlobalLocalDataManager().setBoundaryElements(initialboundaryLayer);

    // The total error in the boundary layer:
    double initialBoundaryError = this.getErrorSum(initialboundaryLayer);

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
  
  
  // # END LOCAL SETUPER METHODS #

}// end class
