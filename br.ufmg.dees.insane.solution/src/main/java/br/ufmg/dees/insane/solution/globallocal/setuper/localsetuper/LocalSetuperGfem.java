package br.ufmg.dees.insane.solution.globallocal.setuper.localsetuper;

import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Loop;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementLine;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.NewLefmCrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.CrackEnrichmentMode1;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.CrackEnrichmentMode2;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.DiscontinuousEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.PolynomialEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.StableEnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape;
import br.ufmg.dees.insane.model.mesh.consistence.Divisions;
import br.ufmg.dees.insane.model.mesh.nodegeneration.LineBasedMesh;
import br.ufmg.dees.insane.model.mesh.transfinitemapping.mesh.TransfiniteMapping;
import br.ufmg.dees.insane.model.modeldatamanager.NumericalIntegrationDataManager;
import br.ufmg.dees.insane.model.numericalintegrationredefinition.NumericalIntegrationRedefinition;
import br.ufmg.dees.insane.solution.globallocal.setuper.globalsetuper.GlobalSetuperGfem;
import br.ufmg.dees.insane.solution.globallocal.simulationmanager.GlobalLocalCrackPropagationSimulationManager;
import br.ufmg.dees.insane.solution.globallocal.simulationmanager.IGLGlobalLocalCrackPropagationSimulationManager;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.IntPointValues;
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

	boolean isInitialNotch; ////(ACPB)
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

    HalfEdgeDataStructure localProblemHeds = new HalfEdgeDataStructure();

    this.getLocalModelTfmHeds();

    System.out.println("\nBuilding Local Problem...");
    localProblemHeds = this.simulationManager.getLocalProblemHeds();

    GFemModel localModel = LocalProblemParser.translateMeshToModel(localProblemHeds, simulationManager.getLocalLabel(), simulationManager.getLocalAnalysisModel(),
        simulationManager.getLocalProblemDriver(), simulationManager.getLocalMaterial(), simulationManager.getLocalDegeneration(), simulationManager.getLocalConstitutiveModel(),
        simulationManager.getLocalLoadCombination(), simulationManager.getLocalEnrichmentsList(), simulationManager.getKappaParameter(), simulationManager.isKappaCalculation(),
        simulationManager.isLins2019());

    if (simulationManager.getGlobalLocalDataManager().getGlobalModel().getNumericalIntegrationDataManager() != null) {
      this.setUpNumericalIntegrationDataManager(localModel);
    }

    ArrayList<Model> localModelsList = new ArrayList<Model>();
    localModelsList.add(localModel);

    localModelsList.trimToSize();
    simulationManager.getGlobalLocalDataManager().setLocalModelsList(localModelsList);

    System.out.println("Number of local elements:  " + localModel.getElementsList().size());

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
    this.setGlobalElementAndBoundaryInfo();

    // Setting the element itself as the local element:
    this.setLocalElementsStage2();

  }

  public void setUpLocalProblemSecondCycle() {

    ((GlobalSetuperGfem) simulationManager.getGlobalSetuper()).eraseInteractionIntegralElementsDualEnrichedGlobalModel();
    ((GlobalSetuperGfem) simulationManager.getGlobalSetuper()).setStep2();
    ((GlobalSetuperGfem) simulationManager.getGlobalSetuper()).eraseGlobalLocalDofs();
    this.removeDegenerations();

    if (this.simulationManager.isStableGlobalLocalEnrichment()) {
      ((GlobalSetuperGfem) this.simulationManager.getGlobalSetuper()).eraseNodalStableMultipliers();
    }

    if (this.simulationManager.stepNumber > 0) {
      // this.simulationManager.setOneCycle(true);
      ((GlobalLocalCrackPropagationSimulationManager) this.simulationManager).clearLists();
    }

  }

  // public void setUpDualLocalProblem() {
  //
  //// ((GFemModel)
  // this.simulationManager.getGlobalLocalDataManager().getDualLocalModel()).setDualProblem(true);
  //
  // // Setting the global element and the boundary information:
  //
  // // this.setBoundaryInfoDualLocalModel();
  // this.setGlobalElementAndBoundaryInfoDualLocalModel();
  //
  // // this.setGlobalElement_DualLocalModel();
  // // this.setDualLocalModelRestraintsDispl();
  //
  // // this.setDualLocalModelRestraints();
  //
  // // Setting the element itself as the local element:
  // this.setDualLocalElementsStage2();
  // }

  public void setDualLocalModelRestraints() {

    // Model dualLocalModel =
    // this.simulationManager.getGlobalLocalDataManager().getDualLocalModel();
    //
    // // The HalfEdgeDataStructure of the local model
    // HalfEdgeDataStructure localHeds =
    // simulationManager.getGlobalLocalDataManager().getModelHalfEdgeDataStructure(dualLocalModel);
    //
    // // The boundary edges of the global model
    // ArrayList<Edge> allGlobalModelBoundaryEdges =
    // simulationManager.getGlobalLocalDataManager().getGlobalModelBoundaryEdges();
    //
    // for (int a = 0; a < dualLocalModel.getElementsList().size(); a++) {
    //
    // LinkedList<Edge> localElementEdges =
    // localHeds.getEdges(localHeds.getFacesList().get(a));
    //
    // for (Edge localEdge : localElementEdges) {
    //
    // // Selecting the local edges outside the global boundary:
    //
    // Boolean isLocalBoundaryEdge = false;
    // for (int j = 0; j < localEdge.getHalfEdgesList().size(); j++) {
    // HalfEdge halfEdge = localEdge.getHalfEdgesList().get(j);
    // Loop loop = halfEdge.getLoop();
    // if (loop == null) {
    // isLocalBoundaryEdge = true;
    // break;
    // }
    // }
    //
    // if (isLocalBoundaryEdge) {
    //
    // // The current edge is a boundary edge in the local model.
    // // Check if it also belongs to the global boundary
    //
    // IPoint3d localPIni = localEdge.getVerticesList().get(0).getCoords();
    // IPoint3d localPFin = localEdge.getVerticesList().get(1).getCoords();
    //
    // boolean isOuterEdge = false;
    // for (Edge globalBoundaryEdge : allGlobalModelBoundaryEdges) {
    //
    // IPoint3d globalPIni =
    // globalBoundaryEdge.getVerticesList().get(0).getCoords();
    // IPoint3d globalPFin =
    // globalBoundaryEdge.getVerticesList().get(1).getCoords();
    //
    // if (ComputationalGeometry.isPointOnStraightLine(localPIni, globalPIni,
    // globalPFin) && ComputationalGeometry.isPointOnStraightLine(localPFin,
    // globalPIni, globalPFin)) {
    // isOuterEdge = true;
    // break;
    // }
    // }
    //
    // if (!isOuterEdge) {
    //
    // Vertex v1 = localEdge.getVStart();
    // Vertex v2 = localEdge.getVEnd();
    //
    // Node n1 = this.simulationManager.getGlobalLocalDataManager().findNode(v1,
    // dualLocalModel);
    // Node n2 = this.simulationManager.getGlobalLocalDataManager().findNode(v2,
    // dualLocalModel);
    //
    // BooleanPointValues restraints1 = (BooleanPointValues)
    // n1.getNodeValues().get(Node.RESTRAINTS);
    // for (int i = 0; i < restraints1.getSize(); i++) {
    // restraints1.setPointValueAsBoolean(i, true);
    // }
    //
    // BooleanPointValues restraints2 = (BooleanPointValues)
    // n2.getNodeValues().get(Node.RESTRAINTS);
    // for (int i = 0; i < restraints2.getSize(); i++) {
    // restraints2.setPointValueAsBoolean(i, true);
    // }
    //
    // }
    //
    // }
    // }
    //
    // }
  }

  public void setLocalModelRestraintsDispl() {

    Model localModel = this.simulationManager.getGlobalLocalDataManager().getLocalModelsList().get(0);

    // The HalfEdgeDataStructure of the local model
    HalfEdgeDataStructure localHeds = simulationManager.getGlobalLocalDataManager().getModelHalfEdgeDataStructure(localModel);

    // The boundary edges of the global model
    ArrayList<Edge> allGlobalModelBoundaryEdges = simulationManager.getGlobalLocalDataManager().getGlobalModelBoundaryEdges();

    for (int a = 0; a < localModel.getElementsList().size(); a++) {

      LinkedList<Edge> localElementEdges = localHeds.getEdges(localHeds.getFacesList().get(a));

      for (Edge localEdge : localElementEdges) {

        // Selecting the local edges outside the global boundary:

        Boolean isLocalBoundaryEdge = false;
        for (int j = 0; j < localEdge.getHalfEdgesList().size(); j++) {
          HalfEdge halfEdge = localEdge.getHalfEdgesList().get(j);
          Loop loop = halfEdge.getLoop();
          if (loop == null) {
            isLocalBoundaryEdge = true;
            break;
          }
        }

        if (isLocalBoundaryEdge) {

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

          if (!isOuterEdge) {

            // Impor o deslocamento global:

            Element localElement = localModel.getElementsList().get(a);
            Element globalElement = ((GFemElement) localElement.getElementValues(GFemElement.GLOBAL_ELEMENT));

            Vertex v1 = localEdge.getVStart();
            Vertex v2 = localEdge.getVEnd();

            Node n1 = this.simulationManager.getGlobalLocalDataManager().findNode(v1, localModel);
            Node n2 = this.simulationManager.getGlobalLocalDataManager().findNode(v2, localModel);

            // The coordinates of the integration point in the global element's
            // parametric system:

            double[] naturalCoordsInGlobalElementN1 = globalElement.getNaturalCoords(n1.getPoint()).getCoords();
            double[] naturalCoordsInGlobalElementN2 = globalElement.getNaturalCoords(n2.getPoint()).getCoords();

            // Calculating the global displacement to be imposed:

            IVector globalDisplacementOnPointN1 = this.getGlobalDisplacement(naturalCoordsInGlobalElementN1, globalElement);
            IVector globalDisplacementOnPointN2 = this.getGlobalDisplacement(naturalCoordsInGlobalElementN2, globalElement);

            DoublePointValues preStateN1 = new DoublePointValues();
            DoublePointValues preStateN2 = new DoublePointValues();
            for (int i = 0; i < globalDisplacementOnPointN1.getSize(); i++) {
              preStateN1.addPointValue(globalDisplacementOnPointN1.getElement(i));
              preStateN2.addPointValue(globalDisplacementOnPointN2.getElement(i));
            }
            n1.setNodeValues(Node.PRE_STATE_VARIABLE, preStateN1);
            n2.setNodeValues(Node.PRE_STATE_VARIABLE, preStateN2);

            BooleanPointValues restraints1 = (BooleanPointValues) n1.getNodeValues().get(Node.RESTRAINTS);
            for (int i = 0; i < restraints1.getSize(); i++) {
              restraints1.setPointValueAsBoolean(i, true);
            }

            BooleanPointValues restraints2 = (BooleanPointValues) n2.getNodeValues().get(Node.RESTRAINTS);
            for (int i = 0; i < restraints2.getSize(); i++) {
              restraints2.setPointValueAsBoolean(i, true);
            }

          }

        }
      }

    }
  }

  public void setDualLocalModelRestraintsDispl() {

    // Model dualLocalModel =
    // this.simulationManager.getGlobalLocalDataManager().getDualLocalModel();
    //
    // // The HalfEdgeDataStructure of the local model
    // HalfEdgeDataStructure localHeds =
    // simulationManager.getGlobalLocalDataManager().getModelHalfEdgeDataStructure(dualLocalModel);
    //
    // // The boundary edges of the global model
    // ArrayList<Edge> allGlobalModelBoundaryEdges =
    // simulationManager.getGlobalLocalDataManager().getGlobalModelBoundaryEdges();
    //
    // for (int a = 0; a < dualLocalModel.getElementsList().size(); a++) {
    //
    // LinkedList<Edge> localElementEdges =
    // localHeds.getEdges(localHeds.getFacesList().get(a));
    //
    // for (Edge localEdge : localElementEdges) {
    //
    // // Selecting the local edges outside the global boundary:
    //
    // Boolean isLocalBoundaryEdge = false;
    // for (int j = 0; j < localEdge.getHalfEdgesList().size(); j++) {
    // HalfEdge halfEdge = localEdge.getHalfEdgesList().get(j);
    // Loop loop = halfEdge.getLoop();
    // if (loop == null) {
    // isLocalBoundaryEdge = true;
    // break;
    // }
    // }
    //
    // if (isLocalBoundaryEdge) {
    //
    // // The current edge is a boundary edge in the local model.
    // // Check if it also belongs to the global boundary
    //
    // IPoint3d localPIni = localEdge.getVerticesList().get(0).getCoords();
    // IPoint3d localPFin = localEdge.getVerticesList().get(1).getCoords();
    //
    // boolean isOuterEdge = false;
    // for (Edge globalBoundaryEdge : allGlobalModelBoundaryEdges) {
    //
    // IPoint3d globalPIni =
    // globalBoundaryEdge.getVerticesList().get(0).getCoords();
    // IPoint3d globalPFin =
    // globalBoundaryEdge.getVerticesList().get(1).getCoords();
    //
    // if (ComputationalGeometry.isPointOnStraightLine(localPIni, globalPIni,
    // globalPFin) && ComputationalGeometry.isPointOnStraightLine(localPFin,
    // globalPIni, globalPFin)) {
    // isOuterEdge = true;
    // break;
    // }
    // }
    //
    // if (!isOuterEdge) {
    //
    // // Impor o deslocamento global:
    //
    // Element localElement = dualLocalModel.getElementsList().get(a);
    // Element globalElement = ((GFemElement)
    // localElement.getElementValues(GFemElement.GLOBAL_ELEMENT));
    //
    // Vertex v1 = localEdge.getVStart();
    // Vertex v2 = localEdge.getVEnd();
    //
    // Node n1 = this.simulationManager.getGlobalLocalDataManager().findNode(v1,
    // dualLocalModel);
    // Node n2 = this.simulationManager.getGlobalLocalDataManager().findNode(v2,
    // dualLocalModel);
    //
    // // The coordinates of the integration point in the global element's
    // // parametric system:
    //
    // double[] naturalCoordsInGlobalElementN1 =
    // globalElement.getNaturalCoords(n1.getPoint()).getCoords();
    // double[] naturalCoordsInGlobalElementN2 =
    // globalElement.getNaturalCoords(n2.getPoint()).getCoords();
    //
    // // Calculating the global displacement to be imposed:
    //
    // IVector globalDisplacementOnPointN1 =
    // this.getGlobalDisplacement(naturalCoordsInGlobalElementN1,
    // globalElement);
    // IVector globalDisplacementOnPointN2 =
    // this.getGlobalDisplacement(naturalCoordsInGlobalElementN2,
    // globalElement);
    //
    // DoublePointValues preStateN1 = new DoublePointValues();
    // DoublePointValues preStateN2 = new DoublePointValues();
    // for (int i = 0; i < globalDisplacementOnPointN1.getSize(); i++) {
    // preStateN1.addPointValue(globalDisplacementOnPointN1.getElement(i));
    // preStateN2.addPointValue(globalDisplacementOnPointN2.getElement(i));
    // }
    // n1.setNodeValues(Node.PRE_STATE_VARIABLE, preStateN1);
    // n2.setNodeValues(Node.PRE_STATE_VARIABLE, preStateN2);
    //
    // BooleanPointValues restraints1 = (BooleanPointValues)
    // n1.getNodeValues().get(Node.RESTRAINTS);
    // for (int i = 0; i < restraints1.getSize(); i++) {
    // restraints1.setPointValueAsBoolean(i, true);
    // }
    //
    // BooleanPointValues restraints2 = (BooleanPointValues)
    // n2.getNodeValues().get(Node.RESTRAINTS);
    // for (int i = 0; i < restraints2.getSize(); i++) {
    // restraints2.setPointValueAsBoolean(i, true);
    // }
    //
    // }
    //
    // }
    // }
    //
    // }
  }

  /**
   * Returns global element displacements in the desired point.
   * 
   * @author Gabriela Fonseca
   * @param naturalCoordsInGlobalElement the natural coordinates of the point
   * @param globalElement the global (father) element
   * @return
   */
  public IVector getGlobalDisplacement(double[] naturalCoordsInGlobalElement, Element globalElement) {

    IMatrix globalElmShapeFunction = null;

    globalElmShapeFunction = ((EnrichedShape) globalElement.getShape()).getShapeFunction(naturalCoordsInGlobalElement, globalElement);

    // An auxiliary matrix:
    IMatrix identity_Aux = new IMatrix(IMatrix.identity(3));

    // Nodal coordinates matrix of the global element:
    IMatrix cN = globalElement.getCartesianNodalCoordsMatrix();

    // Rearranging the shape functions:

    IMatrix shapeFunc = globalElement.getAnalysisModel().getStateVariablesOperator(identity_Aux, globalElmShapeFunction, cN);

    // The nodal displacements of the global element:
    IVector nodalDisplacementsGlobalElm = new IVector(globalElement.getStateVariables());

    // The global displacements in the integration point:
    IVector globalDisplacementOnPoint = shapeFunc.mul(nodalDisplacementsGlobalElm);

    return globalDisplacementOnPoint;

  }

  /**
   * This method prepares the local model to be solved in each iteration of the
   * adaptivity procedure.
   * 
   * @author Gabriela Fonseca
   */
  public void setUpLocalProblemAdaptivity() {

    ((GlobalSetuperGfem) this.simulationManager.getGlobalProblemSetuper()).setStep2();
    ((GlobalSetuperGfem) this.simulationManager.getGlobalProblemSetuper()).eraseGlobalLocalDofs();

  }

  /**
   * Sets the elements involved in the interaction integral calculation of the
   * dual problem.
   */
  public void setInteractionIntegralElementsDualLocalModel() {

    // Model dualLocalModel =
    // this.getGlobalLocalSimulationManager().getGlobalLocalDataManager().getDualLocalModel();
    //
    // NewLefmCrackGrowthByGfem crack = ((GFemModel)
    // dualLocalModel).getDiscontinuitiesNewLefmCrack().get(0);
    // IPoint3d crackTipPoint = crack.getLastPoint();
    //
    // double e =
    // dualLocalModel.getMaterialsList().get(0).getMaterialValues(Material.ELASTICITY);
    // double poisson =
    // dualLocalModel.getMaterialsList().get(0).getMaterialValues(Material.POISSON);
    //
    // double radius = this.getRadius_DualLocalModel();
    //
    // for (Element element : dualLocalModel.getElementsList()) {
    //
    // int cont = 0;
    //
    // for (int i = 0; i < element.getIncidence().size(); i++) {
    //
    // double xp = element.getIncidence().get(i).getX();
    // double yp = element.getIncidence().get(i).getY();
    //
    // double rad = Math.sqrt(Math.pow((crackTipPoint.getX() - xp), 2) +
    // Math.pow((crackTipPoint.getY() - yp), 2));
    //
    // if (rad <= radius) {
    // cont++;
    //
    // }
    // }
    //
    // if (cont > 0 && cont != element.getIncidence().size()) {
    // // Required in the problem driver:
    // ((GFemElement)
    // element).setElementValues(GFemElement.DUAL_PROBLEM_INTERACTION_INTEGRAL_ELEMENT,
    // true);
    // ((GFemElement) element).setElementValues(GFemElement.MATERIAL_E, e);
    // ((GFemElement) element).setElementValues(GFemElement.MATERIAL_POISSON,
    // poisson);
    // ((GFemElement) element).setElementValues(GFemElement.CRACK, crack);
    // ((GFemElement) element).setElementValues(GFemElement.RADIUS_SIFS,
    // radius);
    //
    // int mode = 0;
    // if (this.simulationManager.getMode() == 3) {
    // if (this.simulationManager.iskIErrorEstimation()) {
    // mode = 1;
    // } else if (this.simulationManager.iskIIErrorEstimation()) {
    // mode = 2;
    // }
    //
    // } else if (this.simulationManager.getMode() == 2) {
    // mode = 2;
    // }
    //
    // else {
    // mode = 1;
    // }
    // ((GFemElement) element).setElementValues(GFemElement.FRACTURE_MODE,
    // mode);
    // }
    // }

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

    // ********** ADAPTIVE LEFM:
    if (simulationManager.isAdaptiveLEFMAnalysis()) {

      // 2) Adaptive tests:

      // 2.1) A1 or A2
      if (simulationManager.isA2Strategy()) {
        globalElementsForLocalModel = this.getGlobalElementsAdaptiveTestsA1_A2();

        // 2.2) ADAPTIVE GLOBAL-LOCAL CYCLES:
      }

      // 2.3 GLOBAL ERROR PERCENTAGE
      else if (simulationManager.isAdaptiveLocalDomain()) {

        // Sempre calcula no primeiro passo: 3 ciclos aumentando

        if (this.simulationManager.stepNumber == 0) {

          globalElementsForLocalModel = this.getLocalDomain_AdaptiveLocalDomain();
          this.simulationManager.setUpdatedLocalProblem(true);
          System.out.println("***** NEW STEP - UPDATED LOCAL PROBLEM! *****");
        }

        else {
          if (this.increaseLocalDomain()) {
            globalElementsForLocalModel = this.getLocalDomain_AdaptiveLocalDomain();
          } else {
            // Mantém-se o mesmo tamanho de problema local:
            System.out.println("Local domain unchanged!");
            globalElementsForLocalModel = simulationManager.getGlobalLocalDataManager().getLocalDomain();
          }

        }

      }

    }

    // ********** AUTOMATED LEFM:
    else if (simulationManager.isAutomatedLocalModel()) {
    	
    	if(simulationManager.hasExtraLayers()) {///(start ACPB)
    		
    		 globalElementsForLocalModel = this.getGlobalElementsForExtraLayers();
    		 //globalElementsForLocalModel = this.getGlobalElementsAdaptiveTestsA1_A2();    		
    	}else{ ///(end ACPB)
    		
    		// this.simulationManager.setUpdatedLocalProblem(true);
    		globalElementsForLocalModel = this.getGlobalElementsAutomatedLocalModel();
    		// this.simulationManager.getGlobalLocalDataManager().setEnrichmentZone(globalElementsForLocalModel);
    	}     
    	
		 /*String txt = "[ ";
		 for(int i=0; i<globalElementsForLocalModel.size(); i++) {
			 txt += globalElementsForLocalModel.get(i).getLabel();
			 txt += " ";
		 }
		 txt += "]";
		 System.out.print(txt);*/
    }

    // ********** PRESCRIBED LOCAL DOMAIN
    else {
      // this.simulationManager.setUpdatedLocalProblem(true);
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

  /**
   * This method identifies the local domain returning a list of global
   * elements. These elements are adaptively selected using the ZZ-BD error
   * estimator. Works only for 2-D Linear Elastic Fracture Mechanics models.
   * 
   * @author Gabriela Fonseca
   */
  public ArrayList<Element> getLocalDomain_AdaptiveLocalDomain() {

    ArrayList<Element> localDomain = new ArrayList<Element>();

    ArrayList<Element> enrZone = new ArrayList<Element>();

    enrZone = this.selectEnrichmentZoneAdaptiveLocalDomain();

    // Storing the enrichment zone in the data manager:
    this.simulationManager.getGlobalLocalDataManager().setEnrichmentZoneElements(enrZone);

    ArrayList<Element> boundary = this.getBoundaryLayer(enrZone);
    localDomain.addAll(enrZone);
    localDomain.addAll(boundary);

    this.simulationManager.getGlobalLocalDataManager().setLocalDomain(localDomain);

    // Storing the boundary elements in the data manager:
    simulationManager.getGlobalLocalDataManager().setGlobalBoundaryElements(boundary);

    return localDomain;
  }
  
  
  /**
   * This method returns the global element list by adding extra layers of elements to 
   * the minimal local domain. 
   * @author Ana Clara Pedras Bueno
   */
  public ArrayList<Element> getGlobalElementsForExtraLayers() {
	
	  ArrayList<Element> localDomain = new ArrayList<Element>();

	  ArrayList<Element> previousLocalDomain = this.simulationManager.getGlobalLocalDataManager().getLocalDomain();
	  int previousSize = 0;
	  if (previousLocalDomain != null) {
		  previousSize = previousLocalDomain.size();
	  }
	  
	  String localDomainStrategy = simulationManager.getLocalDomainStrategy();
	  int layers = Integer.parseInt(localDomainStrategy.substring(15, 16));
	  
	  ArrayList<Element> enrZone = new ArrayList<Element>();
	  
	  enrZone = this.getCrackedElements();

      // Storing the enrichment zone in the data manager:
      this.simulationManager.getGlobalLocalDataManager().getEnrichmentZoneElements().clear();
      this.simulationManager.getGlobalLocalDataManager().setEnrichmentZoneElements(enrZone);
      
      ArrayList<Element> boundary = this.getBoundaryLayer(enrZone);
      ArrayList<Element> aux = new ArrayList<Element>();
            
      for(int i=0; i<=layers; i++) {
    	  	  	  
    	  aux.clear();  	  
    	  if(i == 0) {
    		  
              localDomain.addAll(enrZone);
              localDomain.addAll(boundary);
    	  }else {
    		  
    		  aux = this.getBoundaryLayer(localDomain);
    		  localDomain.addAll(aux);
    	  }

      }
      
      this.simulationManager.getGlobalLocalDataManager().setLocalDomain(localDomain);

      simulationManager.getGlobalLocalDataManager().getGlobalBoundaryElements().clear();
      simulationManager.getGlobalLocalDataManager().getGlobalBoundaryElements().addAll(aux);   
      
      /// enriquece apenas os nós cortados pela trinca
      if (this.simulationManager.isMinimalDomain()) {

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
	    
	  int currentSize = localDomain.size();

	  if (currentSize > previousSize) {
		  this.simulationManager.setUpdatedLocalProblem(true);
		  System.out.println("\n\n UPDATED LOCAL DOMAIN!");
	  }

	  return localDomain;
  }

  /**
   * Returns a list with global elements for the adaptive local domain.
   * 
   * @author Gabriela Fonseca
   */
  public ArrayList<Element> getGlobalElementsAdaptiveTestsA1_A2() {

    ArrayList<Element> localDomain = new ArrayList<Element>();

    ArrayList<Element> previousLocalDomain = this.simulationManager.getGlobalLocalDataManager().getLocalDomain();
    int previousSize = 0;
    if (previousLocalDomain != null) {
      previousSize = previousLocalDomain.size();
    }

    ArrayList<Element> enrZone = new ArrayList<Element>();

    // 1) ENRICHMENT ZONE
    if (simulationManager.getLocalDomainStrategy().equals(GlobalLocalCrackPropagationSimulationManager.EnrichmentZone)) {

      enrZone = this.getCrackedElements();

      // Storing the enrichment zone in the data manager:
      this.simulationManager.getGlobalLocalDataManager().setEnrichmentZoneElements(enrZone);

      ArrayList<Element> boundary = this.getBoundaryLayer(enrZone);
      localDomain.addAll(enrZone);
      localDomain.addAll(boundary);

      this.simulationManager.getGlobalLocalDataManager().setLocalDomain(localDomain);

      // Storing the boundary elements in the data manager:
      simulationManager.getGlobalLocalDataManager().setGlobalBoundaryElements(boundary);

    }
    // 2) ENRICHMENT ZONE + 1 LAYER
    else if (simulationManager.getLocalDomainStrategy().equals("EnrichmentZone_1Layer")) {

      enrZone = this.getCrackedElements();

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

      simulationManager.getGlobalLocalDataManager().getGlobalBoundaryElements().clear();
      simulationManager.getGlobalLocalDataManager().getGlobalBoundaryElements().addAll(boundary2);

    }
    // 3) ENRICHMENT ZONE + 2 LAYERS
    else if (simulationManager.getLocalDomainStrategy().equals("EnrichmentZone_2Layers")) {

      enrZone = this.getCrackedElements();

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

      simulationManager.getGlobalLocalDataManager().getGlobalBoundaryElements().clear();
      simulationManager.getGlobalLocalDataManager().getGlobalBoundaryElements().addAll(boundary3);
    }

    // 4) ENRICHMENT ZONE + 3 LAYERS
    else if (simulationManager.getLocalDomainStrategy().equals("EnrichmentZone_3Layers")) {

      enrZone = this.getCrackedElements();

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

      simulationManager.getGlobalLocalDataManager().getGlobalBoundaryElements().clear();
      simulationManager.getGlobalLocalDataManager().getGlobalBoundaryElements().addAll(boundary4);
    }

    // 4) ENRICHMENT ZONE + 4 LAYERS
    else if (simulationManager.getLocalDomainStrategy().equals("EnrichmentZone_4Layers")) {

      enrZone = this.getCrackedElements();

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

      simulationManager.getGlobalLocalDataManager().getGlobalBoundaryElements().clear();
      simulationManager.getGlobalLocalDataManager().getGlobalBoundaryElements().addAll(boundary5);
    }

    // ENRICHMENT ZONE + 5 LAYERS
    else if (simulationManager.getLocalDomainStrategy().equals("EnrichmentZone_5Layers")) {

      enrZone = this.getCrackedElements();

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
      ArrayList<Element> aux5 = new ArrayList<Element>();
      aux5.addAll(aux4);
      aux5.addAll(boundary5);

      ArrayList<Element> boundary6 = this.getBoundaryLayer(aux5);

      localDomain.addAll(aux5);
      localDomain.addAll(boundary6);

      this.simulationManager.getGlobalLocalDataManager().setLocalDomain(localDomain);

      simulationManager.getGlobalLocalDataManager().getGlobalBoundaryElements().clear();
      simulationManager.getGlobalLocalDataManager().getGlobalBoundaryElements().addAll(boundary6);
    }
    // ENRICHMENT ZONE + 6 LAYERS
    else if (simulationManager.getLocalDomainStrategy().equals("EnrichmentZone_6Layers")) {

      enrZone = this.getCrackedElements();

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

      ArrayList<Element> aux5 = new ArrayList<Element>();
      aux5.addAll(aux4);
      aux5.addAll(boundary5);

      ArrayList<Element> boundary6 = this.getBoundaryLayer(aux5);

      ArrayList<Element> aux6 = new ArrayList<Element>();
      aux6.addAll(aux5);
      aux6.addAll(boundary6);

      ArrayList<Element> boundary7 = this.getBoundaryLayer(aux6);

      localDomain.addAll(aux6);
      localDomain.addAll(boundary7);

      this.simulationManager.getGlobalLocalDataManager().setLocalDomain(localDomain);

      simulationManager.getGlobalLocalDataManager().getGlobalBoundaryElements().clear();
      simulationManager.getGlobalLocalDataManager().getGlobalBoundaryElements().addAll(boundary7);
    }

    // ENRICHMENT ZONE + 7 LAYERS
    else if (simulationManager.getLocalDomainStrategy().equals("EnrichmentZone_10Layers")) {

      enrZone = this.getCrackedElements();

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

      ArrayList<Element> aux5 = new ArrayList<Element>();
      aux5.addAll(aux4);
      aux5.addAll(boundary5);

      ArrayList<Element> boundary6 = this.getBoundaryLayer(aux5);

      ArrayList<Element> aux6 = new ArrayList<Element>();
      aux6.addAll(aux5);
      aux6.addAll(boundary6);

      ArrayList<Element> boundary7 = this.getBoundaryLayer(aux6);

      ArrayList<Element> aux7 = new ArrayList<Element>();
      aux7.addAll(aux6);
      aux7.addAll(boundary7);

      ArrayList<Element> boundary8 = this.getBoundaryLayer(aux7);

      ArrayList<Element> aux8 = new ArrayList<Element>();
      aux8.addAll(aux7);
      aux8.addAll(boundary8);

      ArrayList<Element> boundary9 = this.getBoundaryLayer(aux8);

      ArrayList<Element> aux9 = new ArrayList<Element>();
      aux9.addAll(aux8);
      aux9.addAll(boundary9);

      ArrayList<Element> boundary10 = this.getBoundaryLayer(aux9);

      ArrayList<Element> aux10 = new ArrayList<Element>();
      aux10.addAll(aux9);
      aux10.addAll(boundary10);

      ArrayList<Element> boundary11 = this.getBoundaryLayer(aux10);

      localDomain.addAll(aux10);
      localDomain.addAll(boundary11);

      this.simulationManager.getGlobalLocalDataManager().setLocalDomain(localDomain);

      simulationManager.getGlobalLocalDataManager().getGlobalBoundaryElements().clear();
      simulationManager.getGlobalLocalDataManager().getGlobalBoundaryElements().addAll(boundary8);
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

    int currentSize = localDomain.size();

    if (currentSize > previousSize) {
      this.simulationManager.setUpdatedLocalProblem(true);
      System.out.println("\n\n UPDATED LOCAL DOMAIN!");
    }

    return localDomain;

  }

  /**
   * Returns a list with global elements for the adaptive local domain. This
   * list includes only the elements with the highest estimated errors. .
   * 
   * @author Gabriela Fonseca
   */
  public ArrayList<Element> selectEnrichmentZoneAdaptiveLocalDomain() {

    ArrayList<Element> enrZoneElements = new ArrayList<Element>();

    ArrayList<Element> previousEnrichmentZone = this.simulationManager.getGlobalLocalDataManager().getEnrichmentZoneElements();

    // Getting the cracked elements

    // 1) SELECTING THE ENRICHMENT ZONE IN THE FIRST GLOBAL-LOCAL CYCLE:

    if (previousEnrichmentZone.isEmpty()) {

      ArrayList<Element> crackElements = this.getCrackedElements();

      for (Element e : crackElements) {
        if (!enrZoneElements.contains(e)) {
          enrZoneElements.add(e);
        }
      }

      System.out.println("\nNumber of Elements in the enrichment zone: " + enrZoneElements.size());
    }

    // 2) SELECTING THE ENRICHMENT ZONE IN GLOBAL-LOCAL CYCLE t >0
    else {

      // Starting with the enrichment zone of the previous global-local cycle:
      enrZoneElements.addAll(previousEnrichmentZone);

      double cloudError = 0.0;

      // Calculating the average error in the crack tip - will be stored in
      // the
      // data manager:

      // if (this.simulationManager.getGlobalLocalDataManager().getCloudError()
      // == 0.0) {

      ArrayList<Element> cloud = new ArrayList<Element>();
      Element crackElement = this.getCrackTipElement();

      // Crack tip inside an element
      if (crackElement != null) {
        cloud.add(crackElement);

        // for (ElementNode n : crackElement.getIncidence()) {
        // ArrayList<Element> auxCloud = this.getGlobalNodeCloud(n);
        // for (Element auxElem : auxCloud) {
        // if (!cloud.contains(auxElem)) {
        // cloud.add(auxElem);
        //
        // }
        // }

        // }

      }
      // Crack tip lies in a node:
      else {
        cloud = this.getCrackNodeCloud();

      }
      System.out.println("Cloud:");
      for (Element e : cloud) {
        System.out.println(e.getLabel());
      }

      // Simple average: error sum / number of elements
      cloudError = this.getEstimatedErrorWithoutSquare(cloud);

      cloudError = cloudError / (cloud.size());
      System.out.println("Cloud error = " + cloudError);

      //
      // double crackElementError = 0.0;
      //
      // // Calculating the average error in the crack tip - will be stored in
      // // the
      // // data manager:
      //
      // Element crackElement = ((GlobalSetuperGfem)
      // this.simulationManager.getGlobalSetuper()).getGlobalCrackTipElement();
      //
      // System.out.println("Crack element: " + crackElement.getLabel());
      //
      // crackElementError = (double) ((GFemElement)
      // crackElement).getElementValues(GFemElement.ERROR_ZZBD);
      //
      // System.out.println("Crack element error = " + crackElementError);

      // Calculating the tolerance:

      double errorParam = this.simulationManager.getErrorParam();
      double tol = errorParam * cloudError;
      System.out.println("Tolerance = " + tol);

      int step = 0;

      int cont = 0;
      boolean stop = false;

      // Loop over the boundary of the enrichment zone:
      do {

        step++;

        // The boundary layer:
        ArrayList<Element> boundaryLayer = this.getBoundaryLayer(enrZoneElements);

        this.sortByError(boundaryLayer);

        // Finding the highest error:
        Element newElement = null;

        newElement = boundaryLayer.get(boundaryLayer.size() - 1);

        double newElementError = 0.0;

        newElementError = (double) newElement.getElementValues(GFemElement.ERROR_ZZBD);

        if (newElementError > tol) {

          // Adding the element to the enrichment zone:

          enrZoneElements.add(newElement);
          cont++;
          System.out.println("STEP " + (step + 1));
          System.out.println("Adding element " + newElement.getLabel() + "error = " + newElementError);

        } else {
          stop = true;
        }

        // Continues until the error in the boundary does not exceed the
        // tolerance:
      } while (!stop);

      if (cont > 0) {
        System.out.println("***** UPDATED LOCAL PROBLEM! *****");

      }

      System.out.println("Number of global elements added to the enrichment zone = " + cont);

      System.out.println("Total Number of Elements in the enrichment zone: " + enrZoneElements.size());

    }

    return enrZoneElements;

  }

  public Element getCrackTipElement() {

    Element lastCrackTipElement = null;

    IPoint3d lastCrackTip = simulationManager.getListOfLastPoints().get(simulationManager.getListOfLastPoints().size() - 1);

    ListIterator<Element> elements = simulationManager.getGlobalLocalDataManager().getGlobalModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element globalElement = elements.next();

      // First crack tip
      if (ComputationalGeometry.isPointInPolygon(new IPoint3d(lastCrackTip.getX(), lastCrackTip.getY()), globalElement.getVertices())) {
        lastCrackTipElement = globalElement;
        break;
      }

    }

    return lastCrackTipElement;
  }

  /**
   * Returns the sum of the estimated errors in each element of the list.
   * 
   * @author Gabriela Fonseca
   */
  public double getEstimatedErrorWithoutSquare(ArrayList<Element> elemList) {

    double errorSum = 0.0;

    for (Element e : elemList) {
      double errorNorm = 0.0;

      errorNorm = (Double) ((GFemElement) e).getElementValues(GFemElement.ERROR_ZZBD);

      errorSum += (errorNorm * errorNorm);
    }

    return Math.sqrt(errorSum);

  }

  public ArrayList<Element> getCrackNodeCloud() {
    ArrayList<Element> cloud = new ArrayList<Element>();

    IPoint3d crackTip = this.simulationManager.getInitialSecondPoint();

    for (Element element : this.simulationManager.getGlobalLocalDataManager().getGlobalModel().getElementsList()) {
      for (ElementNode elementNode : element.getIncidence()) {
        // Comparing the node coordinates instead of the labels
        IPoint3d nodeCoords = elementNode.getNode().getPoint();
        if (crackTip.equals(nodeCoords)) {
          cloud.add(element);

        }
      }
    }
    return cloud;
  }

  /**
   * Returns a list with global elements for the adaptive local domain. This
   * list includes only the elements with the highest estimated errors. This
   * method also sets the global nodes to be enriched with the global-local
   * functions.
   * 
   * @author Gabriela Fonseca
   */

  public ArrayList<Element> selectEnrichmentZone_A1() {

    ArrayList<Element> enrZoneElements = new ArrayList<Element>();

    ArrayList<Element> previousEnrichmentZone = this.simulationManager.getGlobalLocalDataManager().getEnrichmentZoneElements();

    // SELECTING THE ENRICHMENT ZONE IN THE FIRST GLOBAL-LOCAL CYCLE;

    // Select the cracked elements

    if (previousEnrichmentZone.isEmpty()) {

      // 1)Getting the cracked elements

      ArrayList<Element> crackElements = this.getCrackedElements();

      for (Element e : crackElements) {
        if (!enrZoneElements.contains(e)) {
          enrZoneElements.add(e);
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

    // SELECTING THE ENRICHMENT ZONE IN THE GLOBAL-LOCAL CYCLE NUMBER i (i>0):
    else {

      // Starting with the enrichment zone of the previous global-local cycle:
      enrZoneElements.addAll(previousEnrichmentZone);

      ArrayList<Element> globalElements = this.simulationManager.getGlobalLocalDataManager().getGlobalModel().getElementsList();

      ZZBDErrorEstimator zz_global = ((GlobalLocalCrackPropagationSimulationManager) simulationManager).getZz_EnrichedGlobalProblem();

      double maxError = zz_global.getMaxElementEstError();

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

      System.out.println("\nNumber of Elements in the enrichment zone: " + enrZoneElements.size());

    }

    return enrZoneElements;

  }

  public ArrayList<Element> selectEnrichmentZone_Joao() {

    ArrayList<Element> enrZoneElements = new ArrayList<Element>();

    ArrayList<Element> previousEnrichmentZone = this.simulationManager.getGlobalLocalDataManager().getEnrichmentZoneElements();

    // SELECTING THE ENRICHMENT ZONE IN THE FIRST GLOBAL-LOCAL CYCLE;

    // Select the cracked elements
    ZZBDErrorEstimator zz_globalProblem = ((GlobalLocalCrackPropagationSimulationManager) simulationManager).getZz_GlobalProblem();

    if (previousEnrichmentZone.isEmpty()) {

      // 1)Getting the cracked elements

      ArrayList<Element> crackElements = this.getCrackedElements();

      for (Element e : crackElements) {
        if (!enrZoneElements.contains(e)) {
          enrZoneElements.add(e);
        }
      }

      System.out.println("\nNumber of Elements in the enrichment zone: " + enrZoneElements.size());
    }

    // SELECTING THE ENRICHMENT ZONE IN THE GLOBAL-LOCAL CYCLE NUMBER i (i>0):
    else {

      // Starting with the enrichment zone of the previous global-local cycle:
      enrZoneElements.addAll(previousEnrichmentZone);

      double globalProblemEstError = this.simulationManager.getGlobalLocalDataManager().getGlobalProblemEstError();
      System.out.println("\n Global estimated error in the global problem = " + globalProblemEstError);

      // The percentage of the global error:
      double errorParam = this.simulationManager.getErrorParam();

      // The error tolerance:
      double tol = errorParam * globalProblemEstError * globalProblemEstError;
      System.out.println("Tolerance = " + tol);

      int step = 0;
      double currentError = 0.0;

      // The error in the initial local domain:
      double initialError = zz_globalProblem.getEstimatedError(enrZoneElements);
      initialError = initialError * initialError;
      System.out.println(" STEP 1: ERROR = " + initialError);

      // If the error is less than the tolerance:
      if (initialError < tol) {

        do {

          step++;

          // The additional boundary layer:
          ArrayList<Element> boundaryLayer = this.getBoundaryLayer(enrZoneElements);

          // Sorting the element list by the error:
          this.sortByError(boundaryLayer);

          // Finding the highest error:
          Element highestElement = null;

          highestElement = boundaryLayer.get(boundaryLayer.size() - 1);

          // Adding the element in the local domain:
          enrZoneElements.add(highestElement);

          // Recalculating the error in the local domain:
          currentError = zz_globalProblem.getEstimatedError(enrZoneElements);

          currentError = currentError * currentError;
          System.out.println("STEP " + (step + 1) + ": ERROR = " + currentError);

          // Cheking the tolerance:
        } while (currentError < tol);

      }
      System.out.println("\nNumber of Elements in the enrichment zone: " + enrZoneElements.size());

    }

    return enrZoneElements;

  }

  public void updateCrackEnrichments() {
    GFemModel localModel = (GFemModel) this.simulationManager.getGlobalLocalDataManager().getLocalModelsList().get(0);
    ArrayList<NewLefmCrackGrowthByGfem> allCracks = localModel.getDiscontinuitiesNewLefmCrack();
    NewLefmCrackGrowthByGfem lastCrack = allCracks.get(allCracks.size() - 1);

    for (Node node : localModel.getNodesList()) {

      ArrayList<EnrichmentType> previousEnrichmentType = (ArrayList<EnrichmentType>) node.getNodeValues().get(Node.ENRICHMENT_TYPE);

      if (!previousEnrichmentType.isEmpty()) {

        for (EnrichmentType enrich : previousEnrichmentType) {

          if (enrich instanceof CrackEnrichmentMode1) {

            ((CrackEnrichmentMode1) enrich).setDiscontinuity(lastCrack, lastCrack.getLastPoint(), 0.3333333, 0.5, lastCrack.getLastTheta0());
            break;

          } else if (enrich instanceof CrackEnrichmentMode2) {

            ((CrackEnrichmentMode2) enrich).setDiscontinuity(lastCrack, lastCrack.getLastPoint(), 0.3333333, 0.5, lastCrack.getLastTheta0());
            break;
          }
        }

      }

    }
  }

  /**
   * Selects the elements and nodes intersecting the crack segment.
   * 
   * @author Gabriela Fonseca
   */
  public ArrayList<Element> getCrackedElements() {

    ArrayList<Element> crackElements = new ArrayList<Element>();

    if (simulationManager.isLins2019()) {

      // crackElements = this.getCrackedElementsWithoutRadius();
      crackElements = this.getCrackedElementsLins2019();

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
   * Igual ao m�todo getCrackedElementsWithoutRadius por�m com 1 camada de
   * elementos globais a mais, � frente da trinca, na horizontal. Isso permitira
   * um enriquecimento global-local mais adequado.
   * 
   * @author Gabriela Fonseca
   */
  public ArrayList<Element> getCrackedElementsLins2019() {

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

      // Considerando que a z.e. no global com 1 aresta � definida pelas 3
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

        // Considerando que a z.e. no global com 1 aresta � definida pelas 3
        // arestas tbm.

        if (simulationManager.getLinsMinimal1Edge()) {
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
   * This method identifies the local domain returning a list of global
   * elements. These elements are adaptivily selected using the ZZ-BD error
   * estimator. Works only for 2-D Linear Elastic Fracture Mechanics models. The
   * enrichment zone corresponds to the global elements intersected by the
   * crack.
   * 
   * @author Gabriela Fonseca
   */

  /**
   * Selects the elements and nodes intersecting the crack segment.
   * 
   * @author Gabriela Fonseca
   */
  public ArrayList<Element> getGlobalElementsAutomatedLocalModel() {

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

              // Apenas os n�s atravessados pela trinca
              if (checkXSup > 0.0 || Math.abs(checkXSup) < 1e-6) {  // x<=0.5
                if (checkYInf > 0.0 || Math.abs(checkYInf) < 1e-6) { // y>=0.5-h
                  if (checkYSup > 0.0 || Math.abs(checkYSup) < 1e-6) { // y<=0.5+h
                    cont++;

                  }
                }

              }

            }

            if (cont == 4) {
              // TODOS OS N�S DENTRO DOS LIMITES: ZONA DE ENRIQUECIMENTO
              if (!simulationManager.getGlobalLocalDataManager().getEnrichmentZoneElements().contains(auxElem)) {
                simulationManager.getGlobalLocalDataManager().getEnrichmentZoneElements().add(auxElem);
              }
            }

            else {
              // NEM TODOS OS N�S DENTRO DOS LIMITES: CONTORNO

              if (!simulationManager.getGlobalLocalDataManager().getGlobalBoundaryElements().contains(auxElem)) {
                simulationManager.getGlobalLocalDataManager().getGlobalBoundaryElements().add(auxElem);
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

            if (!simulationManager.getGlobalLocalDataManager().getGlobalBoundaryElements().contains(auxElement)
                && !simulationManager.getGlobalLocalDataManager().getEnrichmentZoneElements().contains(auxElement)) {
              this.simulationManager.getGlobalLocalDataManager().getGlobalBoundaryElements().add(auxElement);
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
  public void getLocalModelTfmHeds() {

    this.simulationManager.setUpdatedLocalProblem(false);
    // GMF Dom�nio local na interface gr�fica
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

    this.simulationManager.setLocalProblemHeds(localProblemHeds);
    // System.out.println(localProblemHeds.getSummary());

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
   * Fills the "GLOBAL_ELEMENT" field for each element that belongs to a local
   * model, stating the corresponding global (or "father") element.
   * 
   * @author Gabriela Fonseca
   */
  // public void setGlobalElement_DualLocalModel() {
  //
  // Model dualLocalModel =
  // simulationManager.getGlobalLocalDataManager().getDualLocalModel();
  // for (Element localElement : dualLocalModel.getElementsList()) {
  //
  // // GMF Global Elements
  // // for (Element globalElement : this.getGlobalElementsForLocalModel()) {
  // for (Element globalElement :
  // simulationManager.getGlobalLocalDataManager().getLocalDomain()) {
  // int cont = 0;
  //
  // ArrayList<IPoint3d> globalElementVertices = globalElement.getVertices2();
  //
  // for (int i = 0; i < localElement.getVertices2().size(); i++) {
  // IPoint3d localVertex = localElement.getVertices2().get(i);
  //
  // // localElement is not contained in globalElement if at least one
  // // vertex is outside the polygon defined by the globalElement
  // // vertices.
  // if
  // (!ComputationalGeometry.isPointInOrOnPolygonByRayCast2(globalElementVertices,
  // localVertex)) {
  // cont++;
  // }
  //
  // }
  //
  // if (cont == 0) {
  // localElement.setElementValues("GLOBAL_ELEMENT", globalElement);
  // break;
  //
  // }
  // }
  //
  // }
  //
  // }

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

        if (!this.simulationManager.isKappaCalculation()) {
          double kappa = this.simulationManager.getKappaParameter();
          localElement.setElementValues(GFemElement.KAPPA_PARAMETER, kappa);
        } else {
          localElement.setElementValues(GFemElement.KAPPA_PARAMETER, 0.0);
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

        ArrayList<Element> localElements = new ArrayList<Element>();
        localElements.add(localElement);
        ((Element) localElement).setElementValues("LOCAL_ELEMENTS", localElements);

        localElement.setElementValues(GFemElement.STEP_GL, 2);

      }
    }

  }

  // public void setDualLocalElementsStage2() {
  //
  // Model dualLocalModel =
  // simulationManager.getGlobalLocalDataManager().getDualLocalModel();
  // for (Element localElement : dualLocalModel.getElementsList()) {
  //
  // if (simulationManager.isTransferExactStresses()) {
  // ((GFemElement) localElement).setTransferExactStresses(true);
  // }
  //
  // ArrayList<Element> localElements = new ArrayList<Element>();
  // localElements.add(localElement);
  // ((Element) localElement).setElementValues("LOCAL_ELEMENTS", localElements);
  //
  // localElement.setElementValues(GFemElement.STEP_GL, 2);
  //
  // }
  //
  // }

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
   * Adds a list with all the cracks to the local model.
   * 
   * @author Gabriela Fonseca
   */
  public void addAllCracks() {

    ArrayList<NewLefmCrackGrowthByGfem> listOfCracks = new ArrayList<NewLefmCrackGrowthByGfem>();
    /*if (this.simulationManager.getCrackPropagationSteps() > 1) {
      if (this.simulationManager.getStepNumber() < 2) {
        simulationManager.setInteractIntegRadiusMultiplier(2.0);
      } else {
        simulationManager.setInteractIntegRadiusMultiplier(3.0);
      }
    }*/

    for (int i = 0; i < this.simulationManager.getListOfFirstPoints().size(); i++) { // All
                                                                                     // the
                                                                                     // 4
                                                                                     // lists
                                                                                     // have
      // the same size!
     
      if(i == 0) {
    	  this.isInitialNotch = true;
      }
      
      String label = "D" + (i + 1);
      System.out.println(label);

      // Creates a new crack:
      NewLefmCrackGrowthByGfem newCrack = new NewLefmCrackGrowthByGfem(this.simulationManager.getListOfFirstPoints().get(i), this.simulationManager.getListOfLastPoints().get(i), label,
          (GFemModel) this.simulationManager.getGlobalLocalDataManager().getLocalModelsList().get(0), this.simulationManager.getListOfFirstAngles().get(i),
          this.simulationManager.getListOfLastAngles().get(i), this.simulationManager.getFracModes(), this.simulationManager.getInteractIntegRadiusMultiplier(), 1,
          this.simulationManager.getCrackIncrement(), this.simulationManager.isSubdivisionIntegration(), this.simulationManager.isGeometricalEnrichment(), this.simulationManager.getEnrichmentRadius(),
          this.simulationManager.isOnlyODenrichments(), this.simulationManager.isLins2019(), false, this.simulationManager.getLinsMinimal1Edge(),
          this.simulationManager.isStableCrackEnrichmentsStrategy(), this.isInitialNotch);

      // if (i == listOfFirstPoints.size() - 1) {
      // newCrack.setLastCrack(true);
      //
      // }

      // newCrack.buildNotch();

      if (this.simulationManager.isRadiusMesh20()) {
        newCrack.setRadiusMesh20(true);
      } else if (this.simulationManager.isRadiusMesh40()) {
        newCrack.setRadiusMesh40(true);
      }

      if (this.simulationManager.getSingleOrDoubleCrackTip() == 2) {
        newCrack.setDoubleCrackTipAnalysis(true);
      }

      listOfCracks.add(newCrack);
      
      this.isInitialNotch = false;
    }

    // Adds all the cracks to the local model:
    this.addListOfCracks(listOfCracks);

    // ArrayList<NewLefmCrackGrowthByGfem> used for the output file:
    ((GFemModel) this.simulationManager.getGlobalLocalDataManager().getLocalModelsList().get(0)).setDiscontinuitiesNewLefmCrack(listOfCracks);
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
      ((GFemModel) localModel).setDiscontinuityType(NewLefmCrackGrowthByGfem.class.getSimpleName());
      crack.setGlobalModel(simulationManager.getGlobalLocalDataManager().getGlobalModel());
      crack.setEvaluationModel(simulationManager.getEvaluationModel());


      // Sets the key to enable the crack enrichment functions (only for the
      // last crack of the list):

      if (((GlobalLocalCrackPropagationSimulationManager) simulationManager).getSingleOrDoubleCrackTip() == 1) {
        if (i == listOfCracks.size() - 1) {

          crack.setLastCrack(true);
          System.out.println("lastCrack = true");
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
   * This method adds the new points to create the next crack segment. The new
   * points and angles are added to the lists defined as attributes of this
   * class.
   * 
   * @author Gabriela Fonseca
   */
  public void addNewCrackPointsSingleCrackTip() {

    GFemModel localModel = (GFemModel) this.simulationManager.getGlobalLocalDataManager().getLocalModelsList().get(0);

    ArrayList<NewLefmCrackGrowthByGfem> listOfCracksFromLocalModel = localModel.getDiscontinuitiesNewLefmCrack();
    int numberOfCracks = listOfCracksFromLocalModel.size();

    // The last crack:
    NewLefmCrackGrowthByGfem lastCrack = listOfCracksFromLocalModel.get(numberOfCracks - 1);

    // Get the initial notch (if step = 0)
    if (this.simulationManager.stepNumber == 0) {

      // listOfFirstPoints.add(lastCrack.getFirstPoint());
      this.simulationManager.listOfFirstAngles.add(lastCrack.getFirstTheta0());

      // listOfLastPoints.add(lastCrack.getLastPoint());
      this.simulationManager.listOfLastAngles.add(lastCrack.getLastTheta0());
    }
    // Get the points for the new crack (next step). It goes from the lastPoint
    // to
    // the nextLastPoint
    // of the current crack segment.

    this.simulationManager.listOfFirstPoints.add(lastCrack.getLastPoint());

    this.simulationManager.listOfFirstAngles.add(lastCrack.getLastTheta0());

    this.simulationManager.listOfLastPoints.add(lastCrack.getNextLastPoint());
    this.simulationManager.listOfLastAngles.add(lastCrack.getNextLastTheta());

    // To build the next local problem:
    this.simulationManager.setCurrentSecondCrackTip(lastCrack.getNextLastPoint());

  }

  /**
   * This method adds new points to create the next crack segments of crack
   * propagation.
   * 
   * @author Gabriela Fonseca
   */
  public void addNewCrackPointsDoubleCrackTip() {

    GFemModel localModel = (GFemModel) this.simulationManager.getGlobalLocalDataManager().getLocalModelsList().get(0);

    ArrayList<NewLefmCrackGrowthByGfem> listOfCracksFromLocalModel = localModel.getDiscontinuitiesNewLefmCrack();
    int numberOfCracks = listOfCracksFromLocalModel.size();

    // The last crack:
    NewLefmCrackGrowthByGfem lastCrack = listOfCracksFromLocalModel.get(numberOfCracks - 1);
    NewLefmCrackGrowthByGfem penultimateCrack = new NewLefmCrackGrowthByGfem();

    // Get the initial notch (if step = 0)
    if (this.simulationManager.stepNumber == 0) {

      this.simulationManager.listOfFirstAngles.add(lastCrack.getFirstTheta0());
      this.simulationManager.listOfLastAngles.add(lastCrack.getLastTheta0());

      // Updating the first tip:
      this.simulationManager.listOfFirstPoints.add(lastCrack.getFirstPoint());
      this.simulationManager.listOfFirstAngles.add(lastCrack.getFirstTheta0());

      this.simulationManager.listOfLastPoints.add(lastCrack.getNextFirstPoint());
      this.simulationManager.listOfLastAngles.add(lastCrack.getNextFirstTheta());

      // Updating the second tip:
      this.simulationManager.listOfFirstPoints.add(lastCrack.getLastPoint());
      this.simulationManager.listOfFirstAngles.add(lastCrack.getLastTheta0());

      this.simulationManager.listOfLastPoints.add(lastCrack.getNextLastPoint());
      this.simulationManager.listOfLastAngles.add(lastCrack.getNextLastTheta());

      this.simulationManager.setCurrentFirstCrackTip(lastCrack.getNextFirstPoint());
      this.simulationManager.setCurrentSecondCrackTip(lastCrack.getNextLastPoint());

    } else if (this.simulationManager.stepNumber > 0) {

      // Get the last two cracks:
      penultimateCrack = listOfCracksFromLocalModel.get(numberOfCracks - 2);

      this.simulationManager.listOfFirstPoints.add(penultimateCrack.getLastPoint());
      this.simulationManager.listOfFirstAngles.add(penultimateCrack.getLastTheta0());

      this.simulationManager.listOfLastPoints.add(penultimateCrack.getNextLastPoint());
      this.simulationManager.listOfLastAngles.add(penultimateCrack.getNextLastTheta());

      this.simulationManager.listOfFirstPoints.add(lastCrack.getLastPoint());
      this.simulationManager.listOfFirstAngles.add(lastCrack.getLastTheta0());

      this.simulationManager.listOfLastPoints.add(lastCrack.getNextLastPoint());
      this.simulationManager.listOfLastAngles.add(lastCrack.getNextLastTheta());

      // To build the next local problem:
      this.simulationManager.setCurrentFirstCrackTip(penultimateCrack.getNextLastPoint());
      this.simulationManager.setCurrentSecondCrackTip(lastCrack.getNextLastPoint());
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

  // public void removeDegenerationsDualLocalModel() {
  // Model dualLocalModel =
  // simulationManager.getGlobalLocalDataManager().getDualLocalModel();
  //
  // for (Element localElement : dualLocalModel.getElementsList()) {
  //
  // ArrayList<Degeneration> degList = localElement.getDegenerations();
  // Degeneration deg = degList.get(0);
  // degList.clear();
  // // The list will contain only one degeneration - to be cloned later in the
  // // "init()" method of
  // // GfemElement class.
  // degList.add(deg);
  //
  // }
  // }

  /**
   * Adds the initial notch of a LEFM Crack Propagation analysis.
   *
   * @author Gabriela Fonseca
   */

  public void addInitialNotch() {

    System.out.println("Adding initial notch");
    Model localModel = simulationManager.getGlobalLocalDataManager().getLocalModelsList().get(0);
    this.isInitialNotch = true; //// (ACPB)
    
    /*if (this.simulationManager.getCrackPropagationSteps() > 1) {
      if (this.simulationManager.getStepNumber() < 2) {
        simulationManager.setInteractIntegRadiusMultiplier(2.0);
      } else {
        simulationManager.setInteractIntegRadiusMultiplier(3.0);
      }
    }*/
    NewLefmCrackGrowthByGfem firstCrack = new NewLefmCrackGrowthByGfem(simulationManager.getInitialFirstPoint(), simulationManager.getInitialSecondPoint(), "D0", localModel,
        simulationManager.getInitialFirstTheta(), simulationManager.getInitialSecondTheta(), simulationManager.getFracModes(), simulationManager.getInteractIntegRadiusMultiplier(),
        simulationManager.getSingleOrDoubleCrackTip(), simulationManager.getCrackIncrement(), simulationManager.isSubdivisionIntegration(), simulationManager.isGeometricalEnrichment(),
        simulationManager.getEnrichmentRadius(), simulationManager.isOnlyODenrichments(), simulationManager.isLins2019(), false, simulationManager.getLinsMinimal1Edge(),
        simulationManager.isStableCrackEnrichmentsStrategy(), this.isInitialNotch);

    if (this.simulationManager.isRadiusMesh20()) {
      firstCrack.setRadiusMesh20(true);
    } else if (this.simulationManager.isRadiusMesh40()) {
      firstCrack.setRadiusMesh40(true);
    }

    ((GFemModel) localModel).getDiscontinuitiesNewLefmCrack().add(firstCrack);
    ((GFemModel) localModel).setDiscontinuityType(NewLefmCrackGrowthByGfem.class.getSimpleName());

    if (simulationManager.isAutomatedLocalModel() || simulationManager.isAdaptiveLEFMAnalysis()) {
      firstCrack.setGlobalModel(simulationManager.getGlobalLocalDataManager().getGlobalModel());
      firstCrack.setEvaluationModel(simulationManager.getEvaluationModel());
      firstCrack.setLastCrack(true);
      firstCrack.setInitialNotch(true);

      firstCrack.buildNotch();

    } else {
      firstCrack.buildNotch();
    }
    
    this.isInitialNotch = false; ////(ACPB)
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
                if (!simulationManager.getGlobalLocalDataManager().getGlobalBoundaryElements().contains(cloudElement) && !globalElemList.contains(cloudElement)) {
                  simulationManager.getGlobalLocalDataManager().getGlobalBoundaryElements().add(cloudElement);

                }
              }
            } else {

              if (!simulationManager.getGlobalLocalDataManager().getGlobalBoundaryElements().contains(cloudElement) && !globalElemList.contains(cloudElement)) {
                simulationManager.getGlobalLocalDataManager().getGlobalBoundaryElements().add(cloudElement);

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

        return ((Double) ((GFemElement) e1).getElementValues(GFemElement.ERROR_ZZBD)).compareTo(((Double) ((GFemElement) e2).getElementValues(GFemElement.ERROR_ZZBD)));
      }

    });
  }

  /**
   * This method sorts a list of elements by the estimated error.
   * 
   * @author Gabriela Fonseca
   */
  private void sortByErrorGoalOrientedMixedMode(ArrayList<Element> elemList) {
    Collections.sort(elemList, new Comparator<Element>() {
      @Override
      public int compare(Element e1, Element e2) {

        double goKIe1 = (double) ((GFemElement) e1).getElementValues(GFemElement.GOAL_ORIENTED_ERROR_KI);
        double goKIIe1 = (double) ((GFemElement) e1).getElementValues(GFemElement.GOAL_ORIENTED_ERROR_KII);

        Double goe1 = 0.0;
        if (goKIe1 > goKIIe1) {
          goe1 = goKIe1;
        } else {
          goe1 = goKIIe1;
        }

        double goKIe2 = (double) ((GFemElement) e2).getElementValues(GFemElement.GOAL_ORIENTED_ERROR_KI);
        double goKIIe2 = (double) ((GFemElement) e2).getElementValues(GFemElement.GOAL_ORIENTED_ERROR_KII);
        Double goe2 = 0.0;

        if (goKIe2 > goKIIe2) {
          goe2 = goKIe2;
        } else {
          goe2 = goKIIe2;
        }

        return (goe1.compareTo(goe2));
      }

    });
  }

  private void sortByErrorGoalOrientedModeI(ArrayList<Element> elemList) {
    Collections.sort(elemList, new Comparator<Element>() {
      @Override
      public int compare(Element e1, Element e2) {

        Double goKIe1 = (double) ((GFemElement) e1).getElementValues(GFemElement.GOAL_ORIENTED_ERROR_KI);

        Double goKIe2 = (double) ((GFemElement) e2).getElementValues(GFemElement.GOAL_ORIENTED_ERROR_KI);

        return (goKIe1.compareTo(goKIe2));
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
  public ArrayList<Element> getLocalNodeCloud(Node node) {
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

  /**
   * Given a model and a node, returns the node cloud (all the elements that
   * contain this node).
   * 
   * @author Humberto Monteiro
   * @param node Some node.
   * @param model A model.
   * @return A list with the cloud elements.
   */
  public ArrayList<Element> getGlobalNodeCloud(Node node) {
    ArrayList<Element> cloud = new ArrayList<Element>();

    for (Element element : this.simulationManager.getGlobalLocalDataManager().getGlobalModel().getElementsList()) {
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

  public ArrayList<Element> getCrackNodeLocalCloud() {
    ArrayList<Element> cloud = new ArrayList<Element>();

    IPoint3d crackTip = this.simulationManager.getInitialSecondPoint();

    for (Element element : this.simulationManager.getGlobalLocalDataManager().getLocalModelsList().get(0).getElementsList()) {
      for (ElementNode elementNode : element.getIncidence()) {
        // Comparing the node coordinates instead of the labels
        IPoint3d nodeCoords = elementNode.getNode().getPoint();
        if (crackTip.equals(nodeCoords)) {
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

    ArrayList<Element> cloud = this.getLocalNodeCloud(cornerNode);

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

  /**
   * Returns the SIFs of the last crack segment of the local model.
   * 
   * @author Gabriela Fonseca
   * @return ArrayList(Double)The first term is kI and the second is kII
   */
  public void calculateStressIntensityFactorsLocalModel() {

    ArrayList<Double> sifs = new ArrayList<Double>();

    GFemModel localModel = (GFemModel) this.simulationManager.getGlobalLocalDataManager().getLocalModelsList().get(0);
    ArrayList<NewLefmCrackGrowthByGfem> allCracks = localModel.getDiscontinuitiesNewLefmCrack();

    NewLefmCrackGrowthByGfem lastCrack = allCracks.get(allCracks.size() - 1);
    lastCrack.setEvaluationModel("Local");
    lastCrack.calculateStressIntensityFactors();

    // For simplicity, the sifs of the second crack tip will be used for the
    // convergence analysis
    // (even for double crack tip):
    sifs = lastCrack.getSifsSecondCrackTip();

    // If the crack has two tips - the SIFs of the penultimate crack segment
    // needs
    // to be calculated
    if (this.simulationManager.stepNumber > 0 && this.simulationManager.getSingleOrDoubleCrackTip() == 2 && this.simulationManager.isAutomatedLocalModel()) {
      NewLefmCrackGrowthByGfem penultimateCrack = allCracks.get(allCracks.size() - 2);
      penultimateCrack.calculateStressIntensityFactors();
    }

    this.simulationManager.allkILocalProblem.add(sifs.get(0));
    this.simulationManager.allkIILocalProblem.add(sifs.get(1));
    System.out
        .println("\nkI (Cycle Number " + (this.simulationManager.cycleNumber + 1) + ") = " + sifs.get(0) + "\nkII (Cycle Number " + (this.simulationManager.cycleNumber + 1) + ") = " + sifs.get(1));

  }

  public void saveAlreadyEnrichedNodes() {
    Model localModel = this.simulationManager.getGlobalLocalDataManager().getLocalModelsList().get(0);
    int cont = 0;
    for (Node node : localModel.getNodesList()) {
      if (node.nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {
        if (!node.getArrayNodeValues(Node.ENRICHMENT_TYPE).isEmpty()) {
          for (EnrichmentType enr : node.getArrayNodeValues(Node.ENRICHMENT_TYPE)) {
            if (enr.getClass().getSimpleName().equals(CrackEnrichmentMode1.class.getSimpleName()) || enr.getClass().getSimpleName().equals(CrackEnrichmentMode2.class.getSimpleName())) {
              IPoint3d point = node.getPoint();

              if (!this.simulationManager.getCurrentPointsCrackFunctions().contains(node)) {
                this.simulationManager.getCurrentPointsCrackFunctions().add(point);
                cont++;
                // System.out.println(node.getLabel());
                break;
              }

            }
          }
        }
      }
    }

    System.out.println(cont);
  }

  public void addAdaptiveEnrichmentsFromPreviousCycle() {
    System.out.println("\nEnriching nodes from the previous cycle:");

    ArrayList<Node> currentNodesList = this.simulationManager.getGlobalLocalDataManager().getLocalModelsList().get(0).getNodesList();

    int cont = 0;
    ArrayList<IPoint3d> previousCrackFunctionsPoints = this.simulationManager.getCurrentPointsCrackFunctions();

    if (!previousCrackFunctionsPoints.isEmpty()) {
      for (IPoint3d point : previousCrackFunctionsPoints) {
        for (Node node : currentNodesList) {
          if (node.getPoint().isTheSame(point)) {

            if (this.checkCrackFunctionsEnrichment(node) == false) {
              this.enrichWithCrackFunctions(node);
              System.out.println(node.getLabel());
              cont++;
              break;
            }

          }
        }
      }

      System.out.println("Number of nodes = " + cont);
    }

  }

  /**
   * This method checks if the nodes in the list are already enriched with crack
   * functions.
   * 
   * @author Gabriela Fonseca
   */
  public boolean checkCrackFunctionsEnrichment(Node node) {

    boolean isEnriched = false;
    int cont = 0;

    ArrayList<EnrichmentType> previousEnrichmentType = (ArrayList<EnrichmentType>) node.getNodeValues().get(Node.ENRICHMENT_TYPE);

    if (!previousEnrichmentType.isEmpty()) {

      for (EnrichmentType enrich : previousEnrichmentType) {

        if (enrich instanceof CrackEnrichmentMode1 || enrich instanceof CrackEnrichmentMode2 || enrich instanceof DiscontinuousEnrichment) {
          cont++;
          break;
        } else if (enrich instanceof StableEnrichmentType) {

          if (((StableEnrichmentType) enrich).getEnrich() instanceof CrackEnrichmentMode1 || ((StableEnrichmentType) enrich).getEnrich() instanceof CrackEnrichmentMode2
              || ((StableEnrichmentType) enrich).getEnrich() instanceof DiscontinuousEnrichment) {
            cont++;
            break;
          }
        }
      }
    }

    if (cont != 0) {
      isEnriched = true;
      // System.out.println("Node " + node.getLabel());
    }

    return isEnriched;
  }

  public void enrichWithCrackFunctions(Node node) {
    // System.out.println("Enriching new nodes:");

    // ESTÁ SEMPRE ENRIQUECENDO COM MODOS 1 E 2!
    // System.out.println("Node " + node.getLabel() + " enriching with crack");

    Model localModel = this.simulationManager.getGlobalLocalDataManager().getLocalModelsList().get(0);

    // Creating the crack enrichments:

    NewLefmCrackGrowthByGfem crack = ((GFemModel) localModel).getDiscontinuitiesNewLefmCrack().get(((GFemModel) localModel).getDiscontinuitiesNewLefmCrack().size() - 1);
    // System.out.println("crack tip = " + crack.getLastPoint().getX());
    // Used in "enrichWithBranchFunctions()" - ZZBDErrorEstimator:

    if (!crack.getEnrichedNodesByCrackEnrLastPoint().contains(node)) {
      crack.getEnrichedNodesByCrackEnrLastPoint().add(node);
    }

    CrackEnrichmentMode1 enrichmentCrack1LastPoint = crack.getEnrichmentCrack1LastPoint();
    CrackEnrichmentMode2 enrichmentCrack2LastPoint = crack.getEnrichmentCrack2LastPoint();

    StableEnrichmentType enrichmentCrack1LastPointStable = crack.getStableEnrichmentCrack1LastPoint();
    StableEnrichmentType enrichmentCrack2LastPointStable = crack.getStableEnrichmentCrack2LastPoint();

    ArrayList<String> dofLabels = localModel.getElementsList().get(0).getAnalysisModel().getDofLabels().getPointValue();

    // Changing the integration order:
    // ArrayList<Element> cloud = ((LocalSetuperGfem)
    // this.localSetuper).getLocalNodeCloud(node);
    // int[] integrationOrder = { 10, 10, 0 };
    // for (Element e : cloud) {
    // ((ParametricElement) e).setIntegrationOrder(integrationOrder);
    // }

    // Assigns Crack Enrichment Mode I

    ArrayList<EnrichmentType> previousEnrichment = (ArrayList<EnrichmentType>) node.getNodeValues().get(Node.ENRICHMENT_TYPE);

    if (!previousEnrichment.isEmpty()) {

      ArrayList<EnrichmentType> newEnrichment = new ArrayList<EnrichmentType>();

      for (EnrichmentType enrichmentType : previousEnrichment) {
        newEnrichment.add(enrichmentType);

      }

      if (this.simulationManager.isStableCrackEnrichmentsStrategy()) {
        newEnrichment.add(enrichmentCrack1LastPointStable);

      } else {
        newEnrichment.add(enrichmentCrack1LastPoint);
      }

      node.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichment);

    } else {
      ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();
      if (this.simulationManager.isStableCrackEnrichmentsStrategy()) {
        enrich.add(enrichmentCrack1LastPointStable);

      } else {
        enrich.add(enrichmentCrack1LastPoint);
      }

      node.setNodeValues(Node.ENRICHMENT_TYPE, enrich);
    }

    if (node.nodeValuesContainsKey(Node.DOF_LABELS)) {
      for (int j = 0; j < dofLabels.size(); j++) {
        ((StringPointValues) node.getNodeValues().get(Node.DOF_LABELS)).addPointValue(crack.getLabel() + "-crackEnrModeILastP-" + dofLabels.get(j));
      }
    } else {
      StringPointValues spvDofLabels = new StringPointValues();
      for (int j = 0; j < dofLabels.size(); j++) {
        spvDofLabels.addPointValue(dofLabels.get(j));
      }
      for (int j = 0; j < dofLabels.size(); j++) {
        spvDofLabels.addPointValue(crack.getLabel() + "-crackEnrModeILastP-" + dofLabels.get(j));
      }
      node.setNodeValues(Node.DOF_LABELS, spvDofLabels);
    }

    if (node.nodeValuesContainsKey(Node.RESTRAINTS)) {
      for (int j = 0; j < dofLabels.size(); j++) {
        ((BooleanPointValues) node.getNodeValues().get(Node.RESTRAINTS)).addPointValue(((BooleanPointValues) node.getNodeValues().get(Node.RESTRAINTS)).getBooleanPointValue(j));
      }
    }

    if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
      for (int j = 0; j < dofLabels.size(); j++) {
        ((DoublePointValues) node.getNodeValues().get(Node.COEFFICIENTS_C)).addPointValue(0.0);
      }
    }

    if (node.nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
      for (int j = 0; j < dofLabels.size(); j++) {
        ((DoublePointValues) node.getNodeValues().get(Node.PRE_STATE_VARIABLE)).addPointValue(0.0);
      }
    }

    if (node.nodeValuesContainsKey(Node.STATE_VARIABLE)) {
      for (int j = 0; j < dofLabels.size(); j++) {
        ((DoublePointValues) node.getNodeValues().get(Node.STATE_VARIABLE)).addPointValue(0.0);
      }
    }

    if (node.nodeValuesContainsKey(Node.DERIVED_STATE_VARIABLE)) {
      for (int j = 0; j < dofLabels.size(); j++) {
        ((DoublePointValues) node.getNodeValues().get(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
      }
    }

    if (node.nodeValuesContainsKey(Node.SECOND_DERIVED_STATE_VARIABLE)) {
      for (int j = 0; j < dofLabels.size(); j++) {
        ((DoublePointValues) node.getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
      }
    }

    if (node.nodeValuesContainsKey(Node.UNKNOWN_DUAL_VARIABLE)) {
      for (int j = 0; j < dofLabels.size(); j++) {
        ((DoublePointValues) node.getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE)).addPointValue(0.0);

      }
      for (int j = 0; j < localModel.getLoadingList().size(); j++) {
        if (localModel.getLoadingList().get(j).getNodalValues().containsKey(node)) {
          for (int k = 0; k < dofLabels.size(); k++) {
            localModel.getLoadingList().get(j).getNodalValues().get(node).addPointValue(0.0);
          }
        }
      }
    }

    // ******** Assigns Crack Enrichment Mode II

    ArrayList<EnrichmentType> previousEnrichment2 = (ArrayList<EnrichmentType>) node.getNodeValues().get(Node.ENRICHMENT_TYPE);

    if (!previousEnrichment2.isEmpty()) {

      ArrayList<EnrichmentType> newEnrichment = new ArrayList<EnrichmentType>();

      for (EnrichmentType enrichmentType : previousEnrichment2) {
        newEnrichment.add(enrichmentType);

      }
      if (this.simulationManager.isStableCrackEnrichmentsStrategy()) {
        newEnrichment.add(enrichmentCrack2LastPointStable);

      } else {
        newEnrichment.add(enrichmentCrack2LastPoint);
      }

      node.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichment);

    } else {
      ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();

      if (this.simulationManager.isStableCrackEnrichmentsStrategy()) {
        enrich.add(enrichmentCrack2LastPointStable);

      } else {
        enrich.add(enrichmentCrack2LastPoint);
      }
      node.setNodeValues(Node.ENRICHMENT_TYPE, enrich);
    }

    if (node.nodeValuesContainsKey(Node.DOF_LABELS)) {
      for (int j = 0; j < dofLabels.size(); j++) {
        ((StringPointValues) node.getNodeValues().get(Node.DOF_LABELS)).addPointValue(crack.getLabel() + "-crackEnrModeIILastP-" + dofLabels.get(j));
      }
    } else {
      StringPointValues spvDofLabels = new StringPointValues();
      for (int j = 0; j < dofLabels.size(); j++) {
        spvDofLabels.addPointValue(dofLabels.get(j));
      }
      for (int j = 0; j < dofLabels.size(); j++) {
        spvDofLabels.addPointValue(crack.getLabel() + "-crackEnrModeIILastP-" + dofLabels.get(j));
      }
      node.setNodeValues(Node.DOF_LABELS, spvDofLabels);
    }

    if (node.nodeValuesContainsKey(Node.RESTRAINTS)) {
      for (int j = 0; j < dofLabels.size(); j++) {
        ((BooleanPointValues) node.getNodeValues().get(Node.RESTRAINTS)).addPointValue(((BooleanPointValues) node.getNodeValues().get(Node.RESTRAINTS)).getBooleanPointValue(j));
      }
    }

    if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
      for (int j = 0; j < dofLabels.size(); j++) {
        ((DoublePointValues) node.getNodeValues().get(Node.COEFFICIENTS_C)).addPointValue(0.0);
      }
    }

    if (node.nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
      for (int j = 0; j < dofLabels.size(); j++) {
        ((DoublePointValues) node.getNodeValues().get(Node.PRE_STATE_VARIABLE)).addPointValue(0.0);
      }
    }

    if (node.nodeValuesContainsKey(Node.STATE_VARIABLE)) {
      for (int j = 0; j < dofLabels.size(); j++) {
        ((DoublePointValues) node.getNodeValues().get(Node.STATE_VARIABLE)).addPointValue(0.0);
      }
    }

    if (node.nodeValuesContainsKey(Node.DERIVED_STATE_VARIABLE)) {
      for (int j = 0; j < dofLabels.size(); j++) {
        ((DoublePointValues) node.getNodeValues().get(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
      }
    }

    if (node.nodeValuesContainsKey(Node.SECOND_DERIVED_STATE_VARIABLE)) {
      for (int j = 0; j < dofLabels.size(); j++) {
        ((DoublePointValues) node.getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
      }
    }

    if (node.nodeValuesContainsKey(Node.UNKNOWN_DUAL_VARIABLE)) {
      for (int j = 0; j < dofLabels.size(); j++) {
        ((DoublePointValues) node.getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE)).addPointValue(0.0);

      }
      for (int j = 0; j < localModel.getLoadingList().size(); j++) {
        if (localModel.getLoadingList().get(j).getNodalValues().containsKey(node)) {
          for (int k = 0; k < dofLabels.size(); k++) {
            localModel.getLoadingList().get(j).getNodalValues().get(node).addPointValue(0.0);
          }
        }
      }
    }

  }

  /**
   * This method adds crack enrichment functions to the nodes list.
   * 
   * @author Gabriela Fonseca
   */
  public void enrichWithCrackFunctions(ArrayList<Node> nodesList) {
    // ESTÁ SEMPRE ENRIQUECENDO COM CRACK 1 E 2!

    System.out.println("\n......................Enriching new nodes with crack functions! ");
    System.out.println("Number of nodes = " + nodesList.size());

    Model localModel = this.simulationManager.getGlobalLocalDataManager().getLocalModelsList().get(0);

    // Creating the crack enrichments:

    NewLefmCrackGrowthByGfem crack = ((GFemModel) localModel).getDiscontinuitiesNewLefmCrack().get(((GFemModel) localModel).getDiscontinuitiesNewLefmCrack().size() - 1);

    // Used in "enrichWithBranchFunctions()" - ZZBDErrorEstimator:
    crack.getEnrichedNodesByCrackEnrLastPoint().addAll(nodesList);

    CrackEnrichmentMode1 enrichmentCrack1LastPoint = crack.getEnrichmentCrack1LastPoint();
    CrackEnrichmentMode2 enrichmentCrack2LastPoint = crack.getEnrichmentCrack2LastPoint();

    StableEnrichmentType enrichmentCrack1LastPointStable = crack.getStableEnrichmentCrack1LastPoint();
    StableEnrichmentType enrichmentCrack2LastPointStable = crack.getStableEnrichmentCrack2LastPoint();

    ArrayList<String> dofLabels = localModel.getElementsList().get(0).getAnalysisModel().getDofLabels().getPointValue();

    for (Node node : nodesList) {
      System.out.println(node.getLabel());

      // Assigns Crack Enrichment Mode I

      ArrayList<EnrichmentType> previousEnrichment = (ArrayList<EnrichmentType>) node.getNodeValues().get(Node.ENRICHMENT_TYPE);

      if (!previousEnrichment.isEmpty()) {

        ArrayList<EnrichmentType> newEnrichment = new ArrayList<EnrichmentType>();

        for (EnrichmentType enrichmentType : previousEnrichment) {
          newEnrichment.add(enrichmentType);

        }

        if (this.simulationManager.isStableCrackEnrichmentsStrategy()) {
          newEnrichment.add(enrichmentCrack1LastPointStable);

        } else {
          newEnrichment.add(enrichmentCrack1LastPoint);
        }

        node.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichment);

      } else {
        ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();
        if (this.simulationManager.isStableCrackEnrichmentsStrategy()) {
          enrich.add(enrichmentCrack1LastPointStable);

        } else {
          enrich.add(enrichmentCrack1LastPoint);
        }

        node.setNodeValues(Node.ENRICHMENT_TYPE, enrich);
      }

      if (node.nodeValuesContainsKey(Node.DOF_LABELS)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((StringPointValues) node.getNodeValues().get(Node.DOF_LABELS)).addPointValue(crack.getLabel() + "-crackEnrModeILastP-" + dofLabels.get(j));
        }
      } else {
        StringPointValues spvDofLabels = new StringPointValues();
        for (int j = 0; j < dofLabels.size(); j++) {
          spvDofLabels.addPointValue(dofLabels.get(j));
        }
        for (int j = 0; j < dofLabels.size(); j++) {
          spvDofLabels.addPointValue(crack.getLabel() + "-crackEnrModeILastP-" + dofLabels.get(j));
        }
        node.setNodeValues(Node.DOF_LABELS, spvDofLabels);
      }

      if (node.nodeValuesContainsKey(Node.RESTRAINTS)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((BooleanPointValues) node.getNodeValues().get(Node.RESTRAINTS)).addPointValue(((BooleanPointValues) node.getNodeValues().get(Node.RESTRAINTS)).getBooleanPointValue(j));
        }
      }

      if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) node.getNodeValues().get(Node.COEFFICIENTS_C)).addPointValue(0.0);
        }
      }

      if (node.nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) node.getNodeValues().get(Node.PRE_STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      if (node.nodeValuesContainsKey(Node.STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) node.getNodeValues().get(Node.STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      if (node.nodeValuesContainsKey(Node.DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) node.getNodeValues().get(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      if (node.nodeValuesContainsKey(Node.SECOND_DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) node.getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      if (node.nodeValuesContainsKey(Node.UNKNOWN_DUAL_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) node.getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE)).addPointValue(0.0);

        }
        for (int j = 0; j < localModel.getLoadingList().size(); j++) {
          if (localModel.getLoadingList().get(j).getNodalValues().containsKey(node)) {
            for (int k = 0; k < dofLabels.size(); k++) {
              localModel.getLoadingList().get(j).getNodalValues().get(node).addPointValue(0.0);
            }
          }
        }
      }

      // ******** Assigns Crack Enrichment Mode II

      ArrayList<EnrichmentType> previousEnrichment2 = (ArrayList<EnrichmentType>) node.getNodeValues().get(Node.ENRICHMENT_TYPE);

      if (!previousEnrichment2.isEmpty()) {

        ArrayList<EnrichmentType> newEnrichment = new ArrayList<EnrichmentType>();

        for (EnrichmentType enrichmentType : previousEnrichment2) {
          newEnrichment.add(enrichmentType);

        }
        if (this.simulationManager.isStableCrackEnrichmentsStrategy()) {
          newEnrichment.add(enrichmentCrack2LastPointStable);

        } else {
          newEnrichment.add(enrichmentCrack2LastPoint);
        }

        node.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichment);

      } else {
        ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();

        if (this.simulationManager.isStableCrackEnrichmentsStrategy()) {
          enrich.add(enrichmentCrack2LastPointStable);

        } else {
          enrich.add(enrichmentCrack2LastPoint);
        }
        node.setNodeValues(Node.ENRICHMENT_TYPE, enrich);
      }

      if (node.nodeValuesContainsKey(Node.DOF_LABELS)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((StringPointValues) node.getNodeValues().get(Node.DOF_LABELS)).addPointValue(crack.getLabel() + "-crackEnrModeIILastP-" + dofLabels.get(j));
        }
      } else {
        StringPointValues spvDofLabels = new StringPointValues();
        for (int j = 0; j < dofLabels.size(); j++) {
          spvDofLabels.addPointValue(dofLabels.get(j));
        }
        for (int j = 0; j < dofLabels.size(); j++) {
          spvDofLabels.addPointValue(crack.getLabel() + "-crackEnrModeIILastP-" + dofLabels.get(j));
        }
        node.setNodeValues(Node.DOF_LABELS, spvDofLabels);
      }

      if (node.nodeValuesContainsKey(Node.RESTRAINTS)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((BooleanPointValues) node.getNodeValues().get(Node.RESTRAINTS)).addPointValue(((BooleanPointValues) node.getNodeValues().get(Node.RESTRAINTS)).getBooleanPointValue(j));
        }
      }

      if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) node.getNodeValues().get(Node.COEFFICIENTS_C)).addPointValue(0.0);
        }
      }

      if (node.nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) node.getNodeValues().get(Node.PRE_STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      if (node.nodeValuesContainsKey(Node.STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) node.getNodeValues().get(Node.STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      if (node.nodeValuesContainsKey(Node.DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) node.getNodeValues().get(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      if (node.nodeValuesContainsKey(Node.SECOND_DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) node.getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      if (node.nodeValuesContainsKey(Node.UNKNOWN_DUAL_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) node.getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE)).addPointValue(0.0);

        }
        for (int j = 0; j < localModel.getLoadingList().size(); j++) {
          if (localModel.getLoadingList().get(j).getNodalValues().containsKey(node)) {
            for (int k = 0; k < dofLabels.size(); k++) {
              localModel.getLoadingList().get(j).getNodalValues().get(node).addPointValue(0.0);
            }
          }
        }
      }

    }
  }

  public ArrayList<Node> selectLargerErrorVertices() {

    // The maximum cloud error:
    double maxCloudError = ((GlobalLocalCrackPropagationSimulationManager) simulationManager).zz_LocalProblem.getMaxCloudEstError();
    // System.out.println("Max error = " + maxCloudError);

    // The enrichment controller parameter:
    double v = this.simulationManager.getEnrichmentController();

    // The selection criterion:
    double indicatorTol = v * maxCloudError;

    // The list of nodes to be enriched:
    ArrayList<Node> largerErrorVertices = new ArrayList<Node>();

    Model localModel = this.simulationManager.getGlobalLocalDataManager().getLocalModelsList().get(0);

    System.out.println("Selecting nodes: indicator tolerance = " + indicatorTol);
    for (Node node : localModel.getNodesList()) {
      // The cloud error:
      double cloudError = node.getCloudError();

      // Checking the indicator tolerance:

      if (cloudError > indicatorTol) {
        largerErrorVertices.add(node);
        // System.out.println(node.getLabel());
      }
    }

    return largerErrorVertices;
  }

  public void initEnrichedNodesList() {

    Model localModel = this.simulationManager.getGlobalLocalDataManager().getLocalModelsList().get(0);
    ArrayList<Node> nodesList = localModel.getNodesList();

    int numberOfNodes = nodesList.size();
    // Criando as listas:
    this.simulationManager.setCurrentNodesCrackFunctions(new ArrayList<Boolean>(numberOfNodes));

    // Inicializando as listas:
    for (int i = 0; i < numberOfNodes; i++) {
      this.simulationManager.getCurrentNodesCrackFunctions().add(false);
    }
  }

  public void saveNodesToBeEnriched_Crack(ArrayList<Node> nodesToBeEnriched) {
    System.out.println("Saving adaptive crack enrichments in the following nodes:" + nodesToBeEnriched.size());

    for (int a = 0; a < nodesToBeEnriched.size(); a++) {
      Node node = nodesToBeEnriched.get(a);

      System.out.println(node.getLabel());
      IPoint3d point = node.getPoint();
      this.simulationManager.getCurrentPointsCrackFunctions().add(point);

    }

  }

  /**
   * This method checks if the nodes in the list are already enriched with crack
   * functions.
   * 
   * @author Gabriela Fonseca
   */
  public ArrayList<Node> checkCrackFunctionsEnrichment(ArrayList<Node> nodesList) {

    System.out.println("Checking previous crack functions...");

    ArrayList<Node> newNodesList = new ArrayList<Node>();

    for (Node node : nodesList) {
      int cont = 0;

      ArrayList<EnrichmentType> previousEnrichmentType = (ArrayList<EnrichmentType>) node.getNodeValues().get(Node.ENRICHMENT_TYPE);

      if (!previousEnrichmentType.isEmpty()) {

        for (EnrichmentType enrich : previousEnrichmentType) {

          if (enrich instanceof CrackEnrichmentMode1 || enrich instanceof CrackEnrichmentMode2 || enrich instanceof DiscontinuousEnrichment) {
            cont++;
          } else if (enrich instanceof StableEnrichmentType) {

            if (((StableEnrichmentType) enrich).getEnrich() instanceof CrackEnrichmentMode1 || ((StableEnrichmentType) enrich).getEnrich() instanceof CrackEnrichmentMode2
                || ((StableEnrichmentType) enrich).getEnrich() instanceof DiscontinuousEnrichment) {
              cont++;
            }
          }
        }
      }

      if (cont == 0) {
        newNodesList.add(node);
        // System.out.println("Node " + node.getLabel());
      }
    }

    return newNodesList;
  }

  /**
   * This method adds one layer of nodes to the nodesList.
   * 
   * @param nodesList
   * @return
   */
  public ArrayList<Node> addAditionalLayer(ArrayList<Node> nodesList) {
    System.out.println("Adding one layer: L=1...");

    ArrayList<Node> newNodesList = new ArrayList<Node>();

    // Adding the previous nodes:
    newNodesList.addAll(nodesList);

    for (Node node : nodesList) {

      ArrayList<Element> cloud = this.getLocalNodeCloud(node);

      for (Element e : cloud) {
        for (ElementNode cloudElmNode : e.getIncidence()) {

          Node cloudNode = cloudElmNode.getNode();

          // Adding the cloud nodes:
          if (!newNodesList.contains(cloudNode)) {
            newNodesList.add(cloudNode);
            // System.out.println(cloudNode.getLabel());
          }
        }
      }
    }

    return newNodesList;

  }

  /**
   * This method calculates the exact error in fixed regions of the local
   * problem. Works only for the asymptotic problem.
   * 
   * @author Gabriela Fonseca
   */
  public void calculateFixedRegionError() {

    System.out.println("\n   Fixed region in the LOCAL problem:");
    ((GlobalSetuperGfem) this.simulationManager.getGlobalSetuper()).setLocalElementsStage3();

    // Finding the local elements belonging to the cracked zone: only in the 3
    // edges
    ArrayList<Element> crackZoneGlobal = this.getCrackedElements();
    ArrayList<Element> crackZoneLocal = new ArrayList<Element>();

    for (Element globalElement : crackZoneGlobal) {
      ArrayList<Element> localElements = (ArrayList<Element>) globalElement.getElementValues(GFemElement.LOCAL_ELEMENTS);
      for (Element localElement : localElements) {
        crackZoneLocal.add(localElement);
      }
    }

    // Calculating the exact error in the local elements:

    // Relative error:
    double relativeExact_CrackZone = this.simulationManager.getZz_LocalProblem().getExactRelativeError(crackZoneLocal);

    this.simulationManager.exactRelativeErrorsCrackRegionLocalProblem.add(relativeExact_CrackZone);
    System.out.println("Relative (exact) error in the cracked elements = " + relativeExact_CrackZone);

  }

  /**
   * This method prepares the solution for the next propagation step -
   * considering an adaptive local problem.
   * 
   * @author Gabriela Fonseca
   */
  public void afterLastCycle() {

    GFemModel localModel = (GFemModel) this.simulationManager.getGlobalLocalDataManager().getLocalModelsList().get(0);
    ArrayList<NewLefmCrackGrowthByGfem> allCracks = localModel.getDiscontinuitiesNewLefmCrack();

    NewLefmCrackGrowthByGfem lastCrack = allCracks.get(allCracks.size() - 1);

    // Updates the last crack segment:
    lastCrack.update();

    // If the crack has two tips, updates the penultimate segment as well:

    if (this.simulationManager.getSingleOrDoubleCrackTip() == 2 && this.simulationManager.stepNumber > 0) {

      NewLefmCrackGrowthByGfem penultimateCrack = allCracks.get(allCracks.size() - 2);
      penultimateCrack.update();
    }

    // Adds the new crack points:

    // Single crack tip
    if (this.simulationManager.getSingleOrDoubleCrackTip() == 1) {
      this.addNewCrackPointsSingleCrackTip();

      // Double crack tip
    } else if (this.simulationManager.getSingleOrDoubleCrackTip() == 2) {
      this.addNewCrackPointsDoubleCrackTip();

    }

  }

  public boolean increaseLocalDomain() {

    boolean increaseLocalDomain = false;

    // Updated crack tip:
    IPoint3d crackTip = this.simulationManager.getCurrentSecondCrackTip();

    ArrayList<Element> globalBoundary = simulationManager.getGlobalLocalDataManager().getGlobalBoundaryElements();
    int cont = 0;
    for (Element globalBoundaryElement : globalBoundary) {

      ArrayList<IPoint3d> globalVertices = globalBoundaryElement.getVertices2();
      if (ComputationalGeometry.isPointInPolygon(crackTip, globalVertices)) {

        System.out.println("CRACK TIP (" + crackTip.getX() + " ,  " + crackTip.getY() + ") ON THE BOUNDARY!");
        this.simulationManager.setUpdatedLocalProblem(true);
        System.out.println("***** UPDATED LOCAL PROBLEM! *****");

        cont++;
        break;

      }
    }

    if (cont != 0) {
      increaseLocalDomain = true;
    }

    return increaseLocalDomain;

  }

  /**
   * Removes the Crack Enrichments and the Heaviside function of the enriched
   * global problem.
   * 
   * @author Gabriela Fonseca
   */
  public void removeCrackEnrichments() {

    System.out.println("Removing crack and heaviside functions...");

    GFemModel localModel = (GFemModel) simulationManager.getGlobalLocalDataManager().getLocalModelsList().get(0);

    // Removing the cracks from the global model:
    localModel.getDiscontinuitiesNewLefmCrack().clear();

    // 1) CrackEnrichments LastPoint

    for (Node localNode : localModel.getNodesList()) {

      // ArrayList<EnrichmentType> enrichmentArray =
      // localNode.getArrayNodeValues(Node.ENRICHMENT_TYPE);

      // for (EnrichmentType enrich : enrichmentArray) {

      // 1 CrackEnrichmentMode1

      // if (enrich instanceof CrackEnrichmentMode1) {

      // int numberOfNodalDofLabels = localNode.getNumberOfDegreesOfFreedom();
      // DoublePointValues stateVariable = new DoublePointValues();
      //
      // StringPointValues newDofLabel = new StringPointValues();
      //
      // // Dx
      // String dof1 =
      // localNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(0);
      // // Dy
      // String dof2 =
      // localNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(1);
      //
      // newDofLabel.addPointValue(dof1);
      // newDofLabel.addPointValue(dof2);

      // for (int k = 2; k < numberOfNodalDofLabels; k++) {
      //
      // // Removing only the dof labels related to CrackEnrichmentMode1
      //
      //
      // if
      // (!localNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k).contains("-crackEnrModeILastP")
      // &&
      // !localNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k).contains("-crackEnrModeIFirstP"))
      // {
      //
      // newDofLabel.addPointValue(localNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k));
      // }
      // }
      // localNode.setNodeValues(Node.DOF_LABELS, newDofLabel);

      // 1st dof
      // double stateVar =
      // localNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
      // stateVariable.addDoublePointValue(0, stateVar);

      // 2nd dof
      // stateVar =
      // localNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
      // stateVariable.addDoublePointValue(1, stateVar);
      ;

      // numberOfNodalDofLabels - 2: CrackEnrichment adds 2 dofs
      //
      // for (int k = 2; k < numberOfNodalDofLabels - 2; k++) {
      // stateVariable.addDoublePointValue(k,
      // localNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k));
      // }

      // localNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);
      //
      // BooleanPointValues newRestraints = new BooleanPointValues();
      //
      // for (int k = 0; k < 2; k++) {
      // newRestraints.addPointValue(localNode.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(k));
      // }
      //
      // localNode.setNodeValues(Node.RESTRAINTS, newRestraints);

      // ArrayList<EnrichmentType> enrichmentArray2 =
      // localNode.getArrayNodeValues(Node.ENRICHMENT_TYPE);

      ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();
      // for (int k = 0; k < enrichmentArray2.size(); k++) {
      //
      // EnrichmentType auxEnr = enrichmentArray2.get(k);
      //
      // if (!auxEnr.getClass().equals(CrackEnrichmentMode1.class)) {
      // newEnrichmentArray.add(auxEnr);
      // }
      // }
      localNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);

      // IntPointValues equations = new IntPointValues();
      // localNode.setNodeValues(Node.EQUATIONS, equations);

      // } else
      //
      // // 2) CrackEnrichmentMode2
      //
      // if (enrich instanceof CrackEnrichmentMode2) {
      //
      // int numberOfNodalDofLabels = localNode.getNumberOfDegreesOfFreedom();
      // DoublePointValues stateVariable = new DoublePointValues();
      //
      // StringPointValues newDofLabel = new StringPointValues();
      //
      // // Dx
      // String dof1 =
      // localNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(0);
      // // Dy
      // String dof2 =
      // localNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(1);
      //
      // newDofLabel.addPointValue(dof1);
      // newDofLabel.addPointValue(dof2);
      //
      // for (int k = 2; k < numberOfNodalDofLabels; k++) {
      //
      // // Removing only the dof labels related to CrackEnrichmentMode2
      //
      // if
      // (!localNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k).contains("-crackEnrModeIILastP")
      // &&
      // !localNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k).contains("-crackEnrModeIIFirstP"))
      // {
      //
      // newDofLabel.addPointValue(localNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k));
      // }
      // }
      // localNode.setNodeValues(Node.DOF_LABELS, newDofLabel);
      //
      // // 1st dof
      // double stateVar =
      // localNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
      // stateVariable.addDoublePointValue(0, stateVar);
      //
      // // 2nd dof
      // stateVar =
      // localNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
      // stateVariable.addDoublePointValue(1, stateVar);
      // ;
      //
      // // numberOfNodalDofLabels - 2: CrackEnrichment adds 2 dofs
      //
      // for (int k = 2; k < numberOfNodalDofLabels - 2; k++) {
      // stateVariable.addDoublePointValue(k,
      // localNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k));
      // }
      //
      // localNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);
      //
      // BooleanPointValues newRestraints = new BooleanPointValues();
      //
      // for (int k = 0; k < numberOfNodalDofLabels - 2; k++) {
      // newRestraints.addPointValue(localNode.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(k));
      // }
      // localNode.setNodeValues(Node.RESTRAINTS, newRestraints);
      //
      // ArrayList<EnrichmentType> enrichmentArray2 =
      // localNode.getArrayNodeValues(Node.ENRICHMENT_TYPE);
      //
      // ArrayList<EnrichmentType> newEnrichmentArray = new
      // ArrayList<EnrichmentType>();
      // for (int k = 0; k < enrichmentArray2.size(); k++) {
      //
      // EnrichmentType auxEnr = enrichmentArray2.get(k);
      //
      // if (!auxEnr.getClass().equals(CrackEnrichmentMode2.class)) {
      // newEnrichmentArray.add(auxEnr);
      // }
      // }
      // localNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);
      //
      // }
      //
      // else
      //
      // // 3) Heaviside function
      //
      // if (enrich instanceof DiscontinuousEnrichment) {
      //
      // int numberOfNodalDofLabels = localNode.getNumberOfDegreesOfFreedom();
      // DoublePointValues stateVariable = new DoublePointValues();
      //
      // StringPointValues newDofLabel = new StringPointValues();
      //
      // // Dx
      // String dof1 =
      // localNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(0);
      // // Dy
      // String dof2 =
      // localNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(1);
      //
      // newDofLabel.addPointValue(dof1);
      // newDofLabel.addPointValue(dof2);
      //
      // for (int k = 2; k < numberOfNodalDofLabels; k++) {
      //
      // // Removing only the dof labels related to CrackEnrichmentModeI and
      // // ModeII
      // if
      // (!localNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k).contains("-discEnr-"))
      // {
      // newDofLabel.addPointValue(localNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k));
      // }
      // }
      // localNode.setNodeValues(Node.DOF_LABELS, newDofLabel);
      //
      // // 1st dof
      // double stateVar =
      // localNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
      // stateVariable.addDoublePointValue(0, stateVar);
      //
      // // 2nd dof
      // stateVar =
      // localNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
      // stateVariable.addDoublePointValue(1, stateVar);
      // ;
      //
      // // numberOfNodalDofLabels - 2: Heaviside function adds 2
      // // dofs
      //
      // for (int k = 2; k < numberOfNodalDofLabels - 2; k++) {
      // stateVariable.addDoublePointValue(k,
      // localNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k));
      // }
      //
      // localNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);
      //
      // BooleanPointValues newRestraints = new BooleanPointValues();
      //
      // for (int k = 0; k < numberOfNodalDofLabels - 2; k++) {
      // newRestraints.addPointValue(localNode.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(k));
      // }
      // localNode.setNodeValues(Node.RESTRAINTS, newRestraints);
      //
      // ArrayList<EnrichmentType> enrichmentArray2 =
      // localNode.getArrayNodeValues(Node.ENRICHMENT_TYPE);
      //
      // ArrayList<EnrichmentType> newEnrichmentArray = new
      // ArrayList<EnrichmentType>();
      // for (int k = 0; k < enrichmentArray2.size(); k++) {
      // EnrichmentType auxEnr = enrichmentArray.get(k);
      //
      // if (!auxEnr.getClass().equals(DiscontinuousEnrichment.class)) {
      // newEnrichmentArray.add(enrichmentArray.get(k));
      // }
      // }
      // localNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);
      //
      // }
      //
      // }

    }

  }

  public double getCorrectedPropagationAngle(double correctedkI, double correctedkII, NewLefmCrackGrowthByGfem crack) {

    double theta = 0;

    double deltaThetaLimit = Math.toRadians(15);

    double ratio = correctedkII / correctedkI;
    double a = -2.0 * (ratio);
    double b = 1.0 + Math.sqrt(1.0 + 8.0 * ratio * ratio);

    theta = 2.0 * Math.atan2(a, b);
    theta = theta + crack.getLastTheta0();

    if (theta > (2 * Math.PI)) {
      double value = theta % (2 * Math.PI);
      theta = value * (2 * Math.PI);
      value = theta % (2 * Math.PI);
      theta = value * (2 * Math.PI);
    }

    if (Math.abs(crack.getLastTheta0() - theta) > deltaThetaLimit) {
      if (crack.getLastTheta0() >= 0) {
        if (theta > crack.getLastTheta0()) {
          theta = crack.getLastTheta0() + deltaThetaLimit;
        } else if (theta < crack.getLastTheta0()) {
          theta = crack.getLastTheta0() - deltaThetaLimit;
        }
      } else {
        if (theta > crack.getLastTheta0()) {
          theta = crack.getLastTheta0() + deltaThetaLimit;
        } else if (theta < crack.getLastTheta0()) {
          theta = crack.getLastTheta0() - deltaThetaLimit;
        }
      }
    }

    // Updates the first and last crack tips of this class

    return theta;
  }

  // # END LOCAL SETUPER METHODS #

}// end class
