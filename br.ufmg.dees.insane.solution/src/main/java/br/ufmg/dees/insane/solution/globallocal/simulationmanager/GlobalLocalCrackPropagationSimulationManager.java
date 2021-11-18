package br.ufmg.dees.insane.solution.globallocal.simulationmanager;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementLine;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.CrackErrorEstimation;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.NewLefmCrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.CrackEnrichmentMode1;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.CrackEnrichmentMode2;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.PolynomialEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.StableEnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.solution.SteadyState;
import br.ufmg.dees.insane.solution.globallocal.setuper.globalsetuper.GlobalSetuperGfem;
import br.ufmg.dees.insane.solution.globallocal.setuper.localsetuper.LocalSetuperGfem;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.notifications.OutputEvent;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.util.ArrayList;

import errorEstimation.ZZBDErrorEstimator;

/**
 * This class runs a Global-Local analysis with a LEFM crack propagation .
 * <p>
 * In this simulation, both global and local problems are ('physically') linear.
 * <p>
 * The local model is built on the scope of "solveLocalProblem()" method.
 * <p>
 * *NOTE*: This simulation considers only one (fixed or adaptive) local problem
 * <p>
 * *NOTE*: Works only for two-dimensional problems.
 * 
 * @author Humberto Monteiro and Gabriela Fonseca
 */
public class GlobalLocalCrackPropagationSimulationManager extends GlobalLocalSimulationManager {

  // BEGIN ATTRIBUTES

  /** The current step of crack propagation. */
  private int stepNumber;

  /** A list with all the first crack tip points. */
  private ArrayList<IPoint3d> listOfFirstPoints = new ArrayList<IPoint3d>();

  /** A list with all the last crack tip points. */
  private ArrayList<IPoint3d> listOfLastPoints = new ArrayList<IPoint3d>();

  private ArrayList<Double> listOfFirstAngles = new ArrayList<Double>();

  /** A list with all the last crack tip angle. */
  private ArrayList<Double> listOfLastAngles = new ArrayList<Double>();

  /** A list with all the crack segments. */
  private ArrayList<NewLefmCrackGrowthByGfem> listOfCracks = new ArrayList<NewLefmCrackGrowthByGfem>();

  /**
   * The first crack tip of the current propagation step (Only for double crack
   * tip).
   */
  private IPoint3d currentFirstCrackTip;

  /** The second crack tip of the current propagation step. */
  private IPoint3d currentSecondCrackTip;

  /** The current global-local cycle. */
  private int cycleNumber;

  /** The SIFs and errors obtained in each Global-Local cycle. */
  private ArrayList<Double> allkI = new ArrayList<Double>();
  private ArrayList<Double> allkII = new ArrayList<Double>();

  /** Relative errors: */
  private ArrayList<Double> exactRelativeErrorsEnrGlobalProblem = new ArrayList<Double>();
  private ArrayList<Double> exactRelativeErrorsLocalProblem = new ArrayList<Double>();
  private ArrayList<Double> exactRelativeErrorsCrackRegionLocalProblem = new ArrayList<Double>();

  private ArrayList<Double> estimatedRelativeErrorsLocalProblem = new ArrayList<Double>();
  private ArrayList<Double> estimatedRelativeErrorsEnrGlobalProblem = new ArrayList<Double>();
  private ArrayList<Double> estimatedErrorCrackedElementsGlobalProblem = new ArrayList<Double>();

  private ArrayList<Double> aproxStrainEnergyLocalProblem = new ArrayList<Double>();

  private ArrayList<Integer> numberfLocalElements = new ArrayList<Integer>();
  private ArrayList<Integer> numberofEnrichedNodes = new ArrayList<Integer>();

  ArrayList<Double> effectivityIndexesEnrGlobalProblem = new ArrayList<Double>();

  /** The ZZ-BD attribute of each G-L step */
  private ZZBDErrorEstimator zz_GlobalProblem;
  private ZZBDErrorEstimator zz_LocalProblem;
  private ZZBDErrorEstimator zz_EnrichedGlobalProblem;

  /** The keys for local domain selection */
  public static final String EnrichmentZone = "EnrichmentZone";
  public static final String EnrichmentZoneWithBuffer = "EnrichmentZoneWithBuffer";

  /** Adaptivity lists: */
  private ArrayList<Integer> localModelDofs = new ArrayList<Integer>();
  private ArrayList<Integer> selectedNodes = new ArrayList<Integer>();
  private ArrayList<Double> vList = new ArrayList<Double>();
  ArrayList<Double> kI_Adap = new ArrayList<Double>();
  ArrayList<Double> kII_Adap = new ArrayList<Double>();
  ArrayList<Double> exactError_Adap = new ArrayList<Double>();
  ArrayList<Double> estError_Adap = new ArrayList<Double>();
  ArrayList<Double> ratios = new ArrayList<Double>();
  ArrayList<Double> effectivityIndexesLocalProblem = new ArrayList<Double>();
  ArrayList<Double> effectivityIndexesAdapLocalProblem = new ArrayList<Double>();
  ArrayList<Double> effectivityIndexesLocalProblemAdap = new ArrayList<Double>();

  // END ATTRIBUTES

  // # BEGIN METHODS #

  /**
   * This method runs the 3 stages of a Global-Local analysis.
   * 
   * @author Gabriela Fonseca and Humberto Monteiro
   * @throws Exception
   */
  @Override
  public void execute() {

    // ADAPTIVE LEFM:
    if (this.adaptiveLEFMAnalysis) {

      this.executeAdaptiveLEFM();

    }

    // AUTOMATED LEFM:
    else {
      this.executeAutomatedLEFM();
    }

    // L PAINEL:
    if (this.lPanel) {
      this.executeLpanel();
    }

  }

  /**
   * This method runs the 3 stages of a Global-Local ADAPTIVE analysis with LEFM
   * crack propagation.
   * 
   * @author Gabriela Fonseca
   * @throws Exception
   */
  public void executeAdaptiveLEFM() {

    this.zz_GlobalProblem = new ZZBDErrorEstimator((GFemModel) this.getGlobalLocalDataManager().getGlobalModel(), 201);

    this.zz_EnrichedGlobalProblem = new ZZBDErrorEstimator((GFemModel) this.getGlobalLocalDataManager().getGlobalModel(), 201);

    this.setCurrentSecondCrackTip(this.getInitialSecondPoint());
    this.listOfLastPoints.add(this.getInitialSecondPoint());

    this.setCurrentFirstCrackTip(this.getInitialFirstPoint());
    this.listOfFirstPoints.add(this.getInitialFirstPoint());
    // LOOP OVER CRACK PROPAGATION STEPS

    for (int stepNumber = 0; stepNumber < this.getCrackPropagationSteps(); stepNumber++) {

      this.stepNumber = stepNumber;
      this.cycleNumber = 0;

      System.out.println("\n---------------------------------------------");
      System.out.println("---- Crack Propagation Step Number " + (stepNumber + 1) + " ----");
      System.out.println("---------------------------------------------");

      if (stepNumber == 0) {

        this.solveGlobalProblem();
        if (this.isWriteOutputFile()) {
          // sendMessage();
        }
      }

      // Solves the Global-Local Cycles

      if (this.isStopCyclesCriterion()) {
        this.solveGlobalLocalCyclesWithStopCriterion();

      } else {

        if (this.isCoupledAdaptivity()) {

          this.solveGlobalLocalCyclesCoupledAdaptivity();
          // this.solveGlobalLocalCyclesAdaptivityPlusCycles();;

        } else {

          this.solveGlobalLocalCycles();

          if (this.localProblemAdaptivity) {

            ((GlobalSetuperGfem) globalSetuper).setStep2();
            ((GlobalSetuperGfem) globalSetuper).eraseGlobalLocalDofs();
            this.localProblemAdaptivity();
          }
        }

      }

      // Prepares the solution for the next propagation step:
      // this.afterLastCycle();

    } // end steps

  }

  /**
   * This method triggers adaptivity procedure in the local problem based on the
   * estimated error in the energy norm.
   * 
   * @author Gabriela Fonseca
   */
  public void localProblemAdaptivity() {

    System.out.println("\n\n ************** STARTING THE ADAPTIVE PROCEDURE **************");

    // Preparing the global and local models:
    // ((LocalSetuperGfem) localSetuper).setUpLocalProblemAdaptivity();

    // Creating the polynomial enrichments:
    ((LocalSetuperGfem) this.localSetuper).createPolynomialEnrichments();

    // this.enrichWithPolynomials(this.getGlobalLocalDataManager().getLocalModelsList().get(0).getNodesList());

    // The maximum number of iterations:
    int iterMax = this.getIterMax();

    int iter = 0;

    boolean stopPolyOrder = false;

    // Checking the global error for the first iteration:
    boolean stopGlobalError = this.checkGlobalError();

    if (!stopGlobalError) {

      do {
        iter++;
        System.out.println("\n\n ********************** ITERATION NUMBER " + iter + " **********************");

        // Searching for nodes to be enriched, with the initial value of v:
        ArrayList<Node> nodesToBeEnriched = this.selectAdaptiveEnrichedNodes();

        if (this.isOneLayerEnrichment()) {
          nodesToBeEnriched = this.addAditionalLayer(nodesToBeEnriched);
        }

        ArrayList<Node> nodesToBeEnrichedChecked = new ArrayList<Node>();

        if (this.isCrackFunctionsAdaptivity()) {

          // Checking if the node is already enriched with crack functions:
          nodesToBeEnrichedChecked = this.checkCrackFunctions(nodesToBeEnriched);
        }

        else {

          // Checking the polynomial order and removing the nodes with p =
          // p_max:
          nodesToBeEnrichedChecked = this.checkPolyOrder(nodesToBeEnriched);

        }

        // Updating the nodes list:
        nodesToBeEnriched = nodesToBeEnrichedChecked;

        if (nodesToBeEnrichedChecked.isEmpty()) {
          stopPolyOrder = true;
        }

        if (stopPolyOrder) {
          // If all nodes have p = p_max: reduce v

          do {
            stopPolyOrder = false;

            // Reducing v by 10%:
            this.enrichmentController = 0.9 * this.enrichmentController;
            System.out.println("\nReducing v:  = " + this.enrichmentController);

            // Selecting new nodes:
            ArrayList<Node> nodesToBeEnriched2 = this.selectAdaptiveEnrichedNodes();
            System.out.println("Selecting new Nodes....");

            if (this.isOneLayerEnrichment()) {
              nodesToBeEnriched2 = this.addAditionalLayer(nodesToBeEnriched2);
            }

            ArrayList<Node> nodesToBeEnrichedChecked2 = new ArrayList<Node>();

            if (this.isCrackFunctionsAdaptivity()) {

              // Checking if the node is already enriched with crack functions:
              nodesToBeEnrichedChecked2 = this.checkCrackFunctions(nodesToBeEnriched2);
            }

            else {

              // Checking the polynomial order and removing the nodes with p =
              // p_max:
              nodesToBeEnrichedChecked2 = this.checkPolyOrder(nodesToBeEnriched2);

            }

            // Updating the nodes list:
            nodesToBeEnriched = nodesToBeEnrichedChecked2;

            // If all nodes have p = p_max:
            if (nodesToBeEnrichedChecked2.isEmpty()) {
              stopPolyOrder = true;
            }

            // continues until the nodes list is not empty.
          } while (stopPolyOrder);

        }

        // Enriching the selected nodes:

        System.out.println("\n Enriching nodes...");

        if (this.isCrackFunctionsAdaptivity()) {

          this.enrichWithCrackFunctions(nodesToBeEnriched);

        } else {

          if (this.isStablePoly()) {
            this.enrichWithStablePolynomials(nodesToBeEnriched);
          } else {
            this.enrichWithPolynomials(nodesToBeEnriched);
          }
        }

        // SOLVING THE LOCAL PROBLEM
        ((LocalSetuperGfem) this.localSetuper).removeDegenerations();
        this.solveLocalProblem();

        this.calculateStressIntensityFactors();

        this.calculateLocalProblemError();

        localModelDofs.add(((SteadyState) localSolution).getNgl());
        this.selectedNodes.add(nodesToBeEnriched.size());

        this.estimatedRelativeErrorsLocalProblem.add(zz_LocalProblem.getRelativeEstimatedError());
        if (this.isLins2019()) {
          this.exactRelativeErrorsLocalProblem.add(zz_LocalProblem.getRelativeExactError());

          this.effectivityIndexesAdapLocalProblem.add(zz_LocalProblem.getEffectivityIndex());
        }

        if (this.isWriteOutputFile()) {
          sendMessage();
        }

        // Storing the results of the current iteration:

        if (!this.isCoupledAdaptivity()) {
          this.settingIterationResults();
        }
        // Checking the global error again:
        // stopGlobalError = this.checkGlobalError();

        // repeat until the global error is achieved or the last iteration is
        // performed.
      } while (!stopGlobalError && iter < iterMax);

      // Printing all the results:

      if (!this.isCoupledAdaptivity()) {
        this.printAdaptivityResults();
      }
    }

  }

  /**
   * This method checks whether global error tolerance has been achieved. Used
   * in the local problem adaptivity procedure.
   * 
   * @author Gabriela Fonseca
   */
  public boolean checkGlobalError() {
    System.out.println("\n ------ Checking the global error ---------- ");

    boolean stop = false;

    double globalError = this.zz_LocalProblem.getGlobalEstError();
    System.out.println("Global error = " + globalError);

    double solutionNorm = 0.0;
    try {
      solutionNorm = this.zz_LocalProblem.getAproxSolutionEnergyNorm(this.getGlobalLocalDataManager().getLocalModelsList().get(0).getElementsList());
    } catch (Exception e1) {
      e1.printStackTrace();
    }
    System.out.println("Solution norm = " + solutionNorm);

    // The global error tolerance:
    double globalTol = this.getGlobalErrorTolerance();

    // Checking the tolerance:

    double checkGlobalError = globalError / (globalTol * solutionNorm);
    System.out.println("Ratio = " + checkGlobalError + "\n");

    if (checkGlobalError < 1.0) {
      stop = true;
      System.out.println("\n ***** STOP: GLOBAL ERROR TOLERANCE ACHIEVED! ******");
    }

    return stop;
  }

  /**
   * This method selects the clouds to be enriched in the local problem
   * adaptivity procedure. (Based on the estimated error in the energy norm).
   * 
   * @author Gabriela Fonseca
   * @return
   */
  public ArrayList<Node> selectAdaptiveEnrichedNodes() {

    // The maximum cloud error:
    double maxCloudError = this.zz_LocalProblem.getMaxCloudEstError();
    System.out.println("Max error = " + maxCloudError);

    // The enrichment controller parameter:
    double v = this.getEnrichmentController();

    // The selection criterion:
    double indicatorTol = v * maxCloudError;

    // The list of nodes to be enriched:
    ArrayList<Node> nodesToBeEnriched = new ArrayList<Node>();

    Model localModel = this.getGlobalLocalDataManager().getLocalModelsList().get(0);

    System.out.println("\n Selecting nodes: indicator tolerance = " + indicatorTol);
    for (Node node : localModel.getNodesList()) {
      // The cloud error:
      double cloudError = node.getCloudError();

      // Checking the indicator tolerance:

      if (cloudError > indicatorTol) {
        nodesToBeEnriched.add(node);
        System.out.println(node.getLabel());
      }
    }
    return nodesToBeEnriched;
  }

  /**
   * This method adds one layer of nodes to the nodesList.
   * 
   * @param nodesList
   * @return
   */
  public ArrayList<Node> addAditionalLayer(ArrayList<Node> nodesList) {
    System.out.println("\nAdding one layer: L=1.....");

    ArrayList<Node> newNodesList = new ArrayList<Node>();

    // Adding the previous nodes:
    newNodesList.addAll(nodesList);

    for (Node node : nodesList) {

      ArrayList<Element> cloud = ((LocalSetuperGfem) this.localSetuper).getLocalNodeCloud(node);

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
   * This method enriches the nodes list with polynomials. Used in the
   * adaptivity procedure.
   * 
   * @author Gabriela Fonseca
   * @param nodesList
   */
  public void enrichWithPolynomials(ArrayList<Node> nodesList) {

    System.out.println("Number of nodes = " + nodesList.size());

    PolynomialEnrichment poly1 = this.getPoly1();
    PolynomialEnrichment poly2 = this.getPoly2();
    PolynomialEnrichment poly3 = this.getPoly3();

    // The enrcihment to be used:
    PolynomialEnrichment poly = new PolynomialEnrichment();

    for (Node node : nodesList) {

      int order = 0;

      int previousOrder = node.getPolynomialOrder();
      // Definido como zero na classe Node - alterar

      if (previousOrder == 0) {
        // Enrich with poly1:
        poly = poly1;
        order = 1;

      } else if (previousOrder == 1) {
        // Enrich with poly2:
        poly = poly2;
        order = 2;

      } else if (previousOrder == 2) {
        poly = poly3;
        order = 3;
      }

      System.out.println("Node " + node.getLabel() + " order = " + order);

      // Setting the polynomial order:
      node.setPolynomialOrder(order);

      boolean erasePreviousPoly = false;
      PolynomialEnrichment previousPoly = new PolynomialEnrichment();

      ArrayList<EnrichmentType> newEnrichmentList = new ArrayList<EnrichmentType>();
      if (node.nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {

        // Adding the previous enrichment:
        ArrayList<EnrichmentType> previousEnrichmentType = (ArrayList<EnrichmentType>) node.getNodeValues().get(Node.ENRICHMENT_TYPE);
        ArrayList<EnrichmentType> correctedPreviousEnrichmentType = new ArrayList<EnrichmentType>();

        if (previousEnrichmentType != null) {
          for (EnrichmentType previousEnrichment : previousEnrichmentType) {

            if (previousEnrichment.getClass().getSimpleName().equals(PolynomialEnrichment.class.getSimpleName())) {
              erasePreviousPoly = true;
              previousPoly = (PolynomialEnrichment) previousEnrichment;

            } else {
              correctedPreviousEnrichmentType.add(previousEnrichment);
            }

          }
          newEnrichmentList = correctedPreviousEnrichmentType;
        }
      }

      // Adding the polynomial enrichment Poly1:
      newEnrichmentList.add(poly);
      node.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentList);

      if (erasePreviousPoly) {

        // DOF LABELS:
        int oldNumberOfDofs = node.getNumberOfDegreesOfFreedom();

        StringPointValues newDofLabels = new StringPointValues();

        int previousNumberOfParam = previousPoly.getNumberOfParameters();

        // Considerando que o poly adaptativo foi adicionado por último: retiro
        // os últimos. Pode acontecer de um nó ter sido enriquecido por último
        // com função de trinca (processo p partindo de poly em todos os nós,
        // por exemplo). Neste caso, os dof labels podem ficar com nomes
        // trocados. Mas o tamanho permanece certo.
        for (int k = 0; k < (oldNumberOfDofs - 2 * previousNumberOfParam); k++) {
          newDofLabels.addPointValue(node.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k));
        }

        node.setNodeValues(Node.DOF_LABELS, newDofLabels);

        // RESTRAINTS:

        BooleanPointValues newRestraints = new BooleanPointValues();

        for (int k = 0; k < oldNumberOfDofs - 2 * previousNumberOfParam; k++) {
          newRestraints.addPointValue(node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(k));
        }
        node.setNodeValues(Node.RESTRAINTS, newRestraints);

        // STATE VARIABLE:
        // Deixando state variables do mesmo tamanho de newDos
        DoublePointValues stateVariable = new DoublePointValues();
        for (int k = 0; k < newDofLabels.getSize(); k++) {
          stateVariable.addDoublePointValue(k, 0.0);
        }
        node.setNodeValues(Node.STATE_VARIABLE, stateVariable);

        // PRE STATE VARIABLE:
        DoublePointValues preStateVariable = new DoublePointValues();
        for (int k = 0; k < newDofLabels.getSize(); k++) {
          preStateVariable.addDoublePointValue(k, 0.0);
        }
        node.setNodeValues(Node.PRE_STATE_VARIABLE, preStateVariable);

        // Adding the terms related to the new poly:

        int numberOfParameters = poly.getNumberOfParameters();

        // Adding DOFS:
        for (int j = 0; j < 2 * numberOfParameters; j++) {
          ((StringPointValues) node.getNodeValues().get(Node.DOF_LABELS)).addPointValue("E-adap" + (j + 1));
        }

        // Including restraints (all false):
        if (node.nodeValuesContainsKey(Node.RESTRAINTS)) {
          for (int j = 0; j < 2 * numberOfParameters; j++) {
            ((BooleanPointValues) node.getNodeValues().get(Node.RESTRAINTS)).addPointValue(false);
          }
        }

        // STATE VARIABLE:
        for (int j = 0; j < 2 * numberOfParameters; j++) {
          ((DoublePointValues) node.getNodeValues(Node.STATE_VARIABLE)).addPointValue(0.0);
        }

        // PRE STATE VARIABLE:
        for (int j = 0; j < 2 * numberOfParameters; j++) {
          ((DoublePointValues) node.getNodeValues(Node.PRE_STATE_VARIABLE)).addPointValue(0.0);
        }

      }

      // No previous poly:
      else {

        // 2 for Poly 1:
        int numberOfParameters = poly.getNumberOfParameters();

        for (int j = 0; j < 2 * numberOfParameters; j++) {
          ((StringPointValues) node.getNodeValues().get(Node.DOF_LABELS)).addPointValue("E-adap" + (j + 1));
        }

        // Including restraints (all false):
        if (node.nodeValuesContainsKey(Node.RESTRAINTS)) {
          for (int j = 0; j < 2 * numberOfParameters; j++) {
            ((BooleanPointValues) node.getNodeValues().get(Node.RESTRAINTS)).addPointValue(false);

          }
        }

        // STATE VARIABLE:

        for (int j = 0; j < 2 * numberOfParameters; j++) {
          ((DoublePointValues) node.getNodeValues(Node.STATE_VARIABLE)).addPointValue(0.0);
        }

        // PRE STATE VARIABLE:

        for (int j = 0; j < 2 * numberOfParameters; j++) {
          ((DoublePointValues) node.getNodeValues(Node.PRE_STATE_VARIABLE)).addPointValue(0.0);
        }

      }

    }

  }

  /**
   * This method enriches the nodes list with polynomials. Used in the
   * adaptivity procedure.
   * 
   * @author Gabriela Fonseca
   * @param nodesList
   */
  public void enrichWithStablePolynomials(ArrayList<Node> nodesList) {

    System.out.println("Number of nodes = " + nodesList.size());

    StableEnrichmentType poly2 = this.getStablePoly2();
    StableEnrichmentType poly3 = this.getStablePoly3();

    // The enrcihment to be used:
    StableEnrichmentType poly = new StableEnrichmentType();

    for (Node node : nodesList) {

      int order = 0;

      int previousOrder = node.getPolynomialOrder();
      // Definido como zero na classe Node - alterar

      if (previousOrder == 0) {
        // Enrich with poly1:
        poly = poly2;
        order = 2;

      } else if (previousOrder == 2) {
        // Enrich with poly2:
        poly = poly3;
        order = 3;

      }

      System.out.println("Node " + node.getLabel() + " order = " + order);

      // Setting the polynomial order:
      node.setPolynomialOrder(order);

      boolean erasePreviousPoly = false;
      PolynomialEnrichment previousPoly = new PolynomialEnrichment();

      ArrayList<EnrichmentType> newEnrichmentList = new ArrayList<EnrichmentType>();

      if (node.nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {

        // Adding the previous enrichment:
        ArrayList<EnrichmentType> previousEnrichmentType = (ArrayList<EnrichmentType>) node.getNodeValues().get(Node.ENRICHMENT_TYPE);
        ArrayList<EnrichmentType> correctedPreviousEnrichmentType = new ArrayList<EnrichmentType>();

        if (!previousEnrichmentType.isEmpty()) {
          for (EnrichmentType previousEnrichment : previousEnrichmentType) {

            if (previousEnrichment.getClass().getSimpleName().equals(StableEnrichmentType.class.getSimpleName())) {

              if (((StableEnrichmentType) previousEnrichment).getEnrich().getClass().getSimpleName().equals(PolynomialEnrichment.class.getSimpleName())) {
                erasePreviousPoly = true;
                previousPoly = (PolynomialEnrichment) ((StableEnrichmentType) previousEnrichment).getEnrich();

              }
            } else {
              correctedPreviousEnrichmentType.add(previousEnrichment);
            }

          }
          newEnrichmentList = correctedPreviousEnrichmentType;
        }
      }

      // Adding the polynomial enrichment Poly1:
      newEnrichmentList.add(poly);
      node.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentList);

      if (erasePreviousPoly) {

        // DOF LABELS:
        int oldNumberOfDofs = node.getNumberOfDegreesOfFreedom();

        StringPointValues newDofLabels = new StringPointValues();

        int previousNumberOfParam = previousPoly.getNumberOfParameters();

        // Considerando que o poly adaptativo foi adicionado por último: retiro
        // os últimos. Pode acontecer de um nó ter sido enriquecido por último
        // com função de trinca (processo p partindo de poly em todos os nós,
        // por exemplo). Neste caso, os dof labels podem ficar com nomes
        // trocados. Mas o tamanho permanece certo.
        for (int k = 0; k < (oldNumberOfDofs - 2 * previousNumberOfParam); k++) {
          newDofLabels.addPointValue(node.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k));
        }

        node.setNodeValues(Node.DOF_LABELS, newDofLabels);

        // RESTRAINTS:

        BooleanPointValues newRestraints = new BooleanPointValues();

        for (int k = 0; k < oldNumberOfDofs - 2 * previousNumberOfParam; k++) {
          newRestraints.addPointValue(node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(k));
        }
        node.setNodeValues(Node.RESTRAINTS, newRestraints);

        // STATE VARIABLE:
        // Deixando state variables do mesmo tamanho de newDos
        DoublePointValues stateVariable = new DoublePointValues();
        for (int k = 0; k < newDofLabels.getSize(); k++) {
          stateVariable.addDoublePointValue(k, 0.0);
        }
        node.setNodeValues(Node.STATE_VARIABLE, stateVariable);

        // PRE STATE VARIABLE:
        DoublePointValues preStateVariable = new DoublePointValues();
        for (int k = 0; k < newDofLabels.getSize(); k++) {
          preStateVariable.addDoublePointValue(k, 0.0);
        }
        node.setNodeValues(Node.PRE_STATE_VARIABLE, preStateVariable);

        // Adding the terms related to the new poly:

        int numberOfParameters = ((PolynomialEnrichment) poly.getEnrich()).getNumberOfParameters();

        // Adding DOFS:
        for (int j = 0; j < 2 * numberOfParameters; j++) {
          ((StringPointValues) node.getNodeValues().get(Node.DOF_LABELS)).addPointValue("E-adap" + (j + 1));
        }

        // Including restraints (all false):
        if (node.nodeValuesContainsKey(Node.RESTRAINTS)) {
          for (int j = 0; j < 2 * numberOfParameters; j++) {
            ((BooleanPointValues) node.getNodeValues().get(Node.RESTRAINTS)).addPointValue(false);
          }
        }

        // STATE VARIABLE:
        for (int j = 0; j < 2 * numberOfParameters; j++) {
          ((DoublePointValues) node.getNodeValues(Node.STATE_VARIABLE)).addPointValue(0.0);
        }

        // PRE STATE VARIABLE:
        for (int j = 0; j < 2 * numberOfParameters; j++) {
          ((DoublePointValues) node.getNodeValues(Node.PRE_STATE_VARIABLE)).addPointValue(0.0);
        }

      }

      // No previous poly:
      else {

        // 2 for Poly 1:
        int numberOfParameters = ((PolynomialEnrichment) poly.getEnrich()).getNumberOfParameters();

        for (int j = 0; j < 2 * numberOfParameters; j++) {
          ((StringPointValues) node.getNodeValues().get(Node.DOF_LABELS)).addPointValue("E-adap" + (j + 1));
        }

        // Including restraints (all false):
        if (node.nodeValuesContainsKey(Node.RESTRAINTS)) {
          for (int j = 0; j < 2 * numberOfParameters; j++) {
            ((BooleanPointValues) node.getNodeValues().get(Node.RESTRAINTS)).addPointValue(false);

          }
        }

        // STATE VARIABLE:

        for (int j = 0; j < 2 * numberOfParameters; j++) {
          ((DoublePointValues) node.getNodeValues(Node.STATE_VARIABLE)).addPointValue(0.0);
        }

        // PRE STATE VARIABLE:

        for (int j = 0; j < 2 * numberOfParameters; j++) {
          ((DoublePointValues) node.getNodeValues(Node.PRE_STATE_VARIABLE)).addPointValue(0.0);
        }

      }

    }

  }

  /**
   * This method checks if the nodes in the list have p < p_max = 3. Used in the
   * adaptivity procedure.
   * 
   * @author Gabriela Fonseca
   */
  public ArrayList<Node> checkPolyOrder(ArrayList<Node> nodesList) {

    ArrayList<Node> newNodesList = new ArrayList<Node>();
    System.out.println("\nChecking poly order...");

    for (Node node : nodesList) {

      int order = node.getPolynomialOrder();
      // System.out.println("Node " + node.getLabel() + " : = " + order);
      if (order < 3) {
        newNodesList.add(node);
      }
    }

    return newNodesList;
  }

  /**
   * This method stores the results of each iteration of the adaptive procedure
   * in the local model.
   * 
   * @author Gabriela Fonseca
   */
  public void settingIterationResults() {

    if (this.isLins2019()) {
      exactError_Adap.add(this.exactRelativeErrorsLocalProblem.get(this.exactRelativeErrorsLocalProblem.size() - 1));

      estError_Adap.add(this.estimatedRelativeErrorsLocalProblem.get(this.estimatedRelativeErrorsLocalProblem.size() - 1));

      double globalError = this.zz_LocalProblem.getGlobalEstError();
      double solutionNorm = 0.0;
      try {
        solutionNorm = this.zz_LocalProblem.getAproxSolutionEnergyNorm(this.getGlobalLocalDataManager().getLocalModelsList().get(0).getElementsList());
      } catch (Exception e1) {
        e1.printStackTrace();
      }

      double ratio = globalError / (solutionNorm);
      ratios.add(ratio);

      this.vList.add(this.enrichmentController);

      this.effectivityIndexesLocalProblemAdap.add(this.effectivityIndexesLocalProblem.get(this.effectivityIndexesLocalProblem.size() - 1));

    }

    else if (this.isCisalhamento()) {

      estError_Adap.add(this.estimatedRelativeErrorsLocalProblem.get(this.estimatedRelativeErrorsLocalProblem.size() - 1));

      double globalError = this.zz_LocalProblem.getGlobalEstError();
      double solutionNorm = 0.0;
      try {
        solutionNorm = this.zz_LocalProblem.getAproxSolutionEnergyNorm(this.getGlobalLocalDataManager().getLocalModelsList().get(0).getElementsList());
      } catch (Exception e1) {
        e1.printStackTrace();
      }

      double ratio = globalError / (solutionNorm);
      ratios.add(ratio);

      this.vList.add(this.enrichmentController);

    }
    
    else {

      estError_Adap.add(this.estimatedRelativeErrorsLocalProblem.get(this.estimatedRelativeErrorsLocalProblem.size() - 1));

      double globalError = this.zz_LocalProblem.getGlobalEstError();
      double solutionNorm = 0.0;
      try {
        solutionNorm = this.zz_LocalProblem.getAproxSolutionEnergyNorm(this.getGlobalLocalDataManager().getLocalModelsList().get(0).getElementsList());
      } catch (Exception e1) {
        e1.printStackTrace();
      }

      double ratio = globalError / (solutionNorm);
      ratios.add(ratio);

      this.vList.add(this.enrichmentController);

    }

  }

  /**
   * This method prints the results of all the adaptivity iterations.
   * 
   * @author Gabriela Fonseca
   */
  public void printAdaptivityResults() {
    System.out.println("\n \n LOCAL PROBLEM ADAPTIVITY RESULTS:");

    if (this.isLins2019()) {
      for (int i = 0; i < allkI.size(); i++) {

        double kI = allkI.get(i);
        double kII = allkII.get(i);

        double kIError = (Math.sqrt(2.0 * Math.PI) - kI) / Math.sqrt(2.0 * Math.PI);

        double kIIError = (Math.sqrt(2.0 * Math.PI) - kII) / Math.sqrt(2.0 * Math.PI);

        double exact = exactError_Adap.get(i);
        double est = estError_Adap.get(i);

        double theta = effectivityIndexesLocalProblemAdap.get(i);

        double ratio = ratios.get(i);

        int ngl = this.localModelDofs.get(i);

        int nodes = this.selectedNodes.get(i);

        double currentV = this.vList.get(i);

        System.out.println(kI + " " + kIError + " " + kII + " " + kIIError + " " + ngl + " " + exact + " " + est + " " + theta + " " + nodes + " " + currentV);
      }
    } else if (this.isCisalhamento()) {
      for (int i = 0; i < allkI.size(); i++) {

        double kI = allkI.get(i);
        double kII = allkII.get(i);

        double kIError = (34.0 - kI) / 34.0;
        double kIIError = (4.55 - kII) / 4.55;

        double est = estError_Adap.get(i);

        double ratio = ratios.get(i);

        int ngl = this.localModelDofs.get(i);

        int nodes = this.selectedNodes.get(i);

        double currentV = this.vList.get(i);

        System.out.println(kI + " " + kIError + " " + kII + " " + kIIError + " " + ngl + " " + est + " " + ratio + " " + nodes + " " + currentV);
      }
    }
    
    else  {
      for (int i = 0; i < allkI.size(); i++) {

        double kI = allkI.get(i);

        double  kIError = (423.9899061 - kI) / 423.9899061;

        double est = estError_Adap.get(i);

        double ratio = ratios.get(i);

        int ngl = this.localModelDofs.get(i);

        int nodes = this.selectedNodes.get(i);

        double currentV = this.vList.get(i);

        System.out.println(kI + " " + kIError + " " + ngl + " " + est + " " + ratio + " " + nodes + " " + currentV);
      }
    }

  }

  /**
   * Executes the solution of Global-Local Cycles - until the convergence of kI.
   * 
   * @author Gabriela Fonseca
   * @throws Exception
   */
  public void solveGlobalLocalCyclesWithStopCriterion() {

    double currentErrorCrack = 0.0;
    double previousErrorCrack = 0.0;

    double difference = 0.0;
    double absDifference = 0.0;

    // THE FIRST CYCLE

    System.out.println("\n ----------------------  Global-Local Cycle Number 1" + "   ---------------------- ");

    if (this.stepNumber > 0) {

      ((GlobalSetuperGfem) globalSetuper).setStep2();
      ((GlobalSetuperGfem) globalSetuper).eraseGlobalLocalDofs();
      ((LocalSetuperGfem) localSetuper).removeDegenerations();

    }

    // *********************************** LOCAL PROBLEM
    // ***********************************

    // Builds a new local model at the beginning of each global-local cycle:
    localSetuper.buildLocalProblem();
    this.setUpLocalProblem();

    // Adds the initial notch for the first crack propagation step:
    if (this.stepNumber == 0) {
      ((LocalSetuperGfem) localSetuper).addInitialNotch();

    } else if (this.stepNumber != 0) {
      // Adds all the crack segments for the current propagation step:
      this.addAllCracks();
    }

    // SOLVING THE LOCAL PROBLEM
    this.solveLocalProblem();

    this.calculateStressIntensityFactors();

    this.calculateLocalProblemError();

    if (this.isWriteOutputFile()) {
      sendMessage();
    }

    // *********************************** ENRICHED GLOBAL PROBLEM
    // ***********************************

    this.solveEnrichedGlobalProblem();
    this.numberofEnrichedNodes.add(this.getGlobalEnrichedNodes().size());
    if (this.isWriteOutputFile()) {
      sendMessage();
    }

    previousErrorCrack = this.estimatedErrorCrackedElementsGlobalProblem.get(0);
    // Updates the cycle number:
    this.cycleNumber = this.cycleNumber + 1;

    if (!this.isOneCycle()) {
      do {

        System.out.println("\n ----------------------  Global-Local Cycle Number " + (cycleNumber + 1) + "   ---------------------- ");

        // Erases the additional degrees of freedom due to crack propagation or
        // global-local
        // cycles.
        if (cycleNumber > 0 || stepNumber > 0) {

          ((GlobalSetuperGfem) globalSetuper).setStep2();
          ((GlobalSetuperGfem) globalSetuper).eraseGlobalLocalDofs();
          ((LocalSetuperGfem) localSetuper).removeDegenerations();

        }

        if (this.isAdaptiveGlobalLocalCycles()) {

          localSetuper.buildLocalProblem();
          this.setUpLocalProblem();

          // Adds the initial notch for the first crack propagation step:
          if (this.stepNumber == 0) {
            ((LocalSetuperGfem) localSetuper).addInitialNotch();

          } else if (this.stepNumber != 0) {
            // Adds all the crack segments for the current propagation step:
            this.addAllCracks();
          }

        }

        // *********************************** LOCAL PROBLEM
        // ***********************************

        // SOLVING THE LOCAL PROBLEM
        this.solveLocalProblem();

        this.calculateStressIntensityFactors();

        this.calculateLocalProblemError();

        if (this.isWriteOutputFile()) {
          sendMessage();
        }

        // *********************************** ENRICHED GLOBAL PROBLEM
        // ***********************************

        this.solveEnrichedGlobalProblem();
        this.numberofEnrichedNodes.add(this.getGlobalEnrichedNodes().size());
        if (this.isWriteOutputFile()) {
          sendMessage();
        }

        currentErrorCrack = this.estimatedErrorCrackedElementsGlobalProblem.get(cycleNumber);

        difference = currentErrorCrack - previousErrorCrack;
        System.out.println("\n ** Error difference = " + difference + "\n");

        absDifference = Math.abs(difference);

        // Updates the cycle number:
        this.cycleNumber = this.cycleNumber + 1;

        previousErrorCrack = currentErrorCrack;

      } while (difference > 1E-6 || absDifference > this.getCyclesErrorTolerance());
    }

    this.printCyclesResults();

  }

  /**
   * Executes the solution of Global-Local Cycles - until the convergence of kI.
   * 
   * @author Gabriela Fonseca
   * @throws Exception
   */
  public void solveGlobalLocalCycles() {

    // THE FIRST CYCLE

    System.out.println("\n ----------------------  Global-Local Cycle Number 1" + "   ---------------------- ");

    if (this.stepNumber > 0) {

      ((GlobalSetuperGfem) globalSetuper).setStep2();
      ((GlobalSetuperGfem) globalSetuper).eraseGlobalLocalDofs();
      ((LocalSetuperGfem) localSetuper).removeDegenerations();

    }

    // *********************************** LOCAL PROBLEM
    // ***********************************

    // Builds a new local model at the beginning of each global-local cycle:
    localSetuper.buildLocalProblem();
    this.setUpLocalProblem();
    this.zz_LocalProblem = new ZZBDErrorEstimator((GFemModel) this.getGlobalLocalDataManager().getLocalModelsList().get(0), 201);

    // Adds the initial notch for the first crack propagation step:
    if (this.stepNumber == 0) {
      ((LocalSetuperGfem) localSetuper).addInitialNotch();

    } else if (this.stepNumber != 0) {
      // Adds all the crack segments for the current propagation step:
      this.addAllCracks();
    }

    // SOLVING THE LOCAL PROBLEM
    this.solveLocalProblem();

    this.calculateStressIntensityFactors();

    this.calculateLocalProblemError();

    if (this.isWriteOutputFile()) {
      sendMessage();
    }

    // Calculating the error in the fixed region:
    // if (this.isLins2019()) {
    // this.calculateFixedRegionError();
    // }

    // *********************************** ENRICHED GLOBAL PROBLEM
    // ***********************************

    if (!this.isTransferExactStresses()) {
      this.solveEnrichedGlobalProblem();
      this.numberofEnrichedNodes.add(this.getGlobalEnrichedNodes().size());
      if (this.isWriteOutputFile()) {
        // sendMessage();
      }
    }

    // Updates the cycle number:
    this.cycleNumber = this.cycleNumber + 1;

    if (!this.isOneCycle()) {
      do {

        System.out.println("\n ----------------------  Global-Local Cycle Number " + (cycleNumber + 1) + "   ---------------------- ");

        // Erases the additional degrees of freedom due to crack propagation or
        // global-local
        // cycles.
        if (cycleNumber > 0 || stepNumber > 0) {

          ((GlobalSetuperGfem) globalSetuper).setStep2();
          ((GlobalSetuperGfem) globalSetuper).eraseGlobalLocalDofs();
          ((LocalSetuperGfem) localSetuper).removeDegenerations();

        }

        if (this.isAdaptiveGlobalLocalCycles()) {

          localSetuper.buildLocalProblem();
          this.setUpLocalProblem();

          // Adds the initial notch for the first crack propagation step:
          if (this.stepNumber == 0) {
            ((LocalSetuperGfem) localSetuper).addInitialNotch();

          } else if (this.stepNumber != 0) {
            // Adds all the crack segments for the current propagation step:
            this.addAllCracks();
          }

        }

        // *********************************** LOCAL PROBLEM
        // ***********************************

        // SOLVING THE LOCAL PROBLEM
        this.solveLocalProblem();

        this.calculateStressIntensityFactors();

        this.calculateLocalProblemError();

        if (this.isWriteOutputFile()) {
          sendMessage();
        }

        // Calculating the error in the fixed region:
        // if (this.isLins2019()) {
        // this.calculateFixedRegionError();
        // }

        // *********************************** ENRICHED GLOBAL PROBLEM
        // ***********************************

        this.solveEnrichedGlobalProblem();
        this.numberofEnrichedNodes.add(this.getGlobalEnrichedNodes().size());
        if (this.isWriteOutputFile()) {
          // sendMessage();
        }

        // Updates the cycle number:
        this.cycleNumber = this.cycleNumber + 1;

      } while (this.cycleNumber < this.getNumberOfCycles());
    }

    if (!this.isTransferExactStresses()) {
      this.printCyclesResults();

    }
  }

  /**
   * Executes the solution of Global-Local Cycles - until the convergence of kI.
   * 
   * @author Gabriela Fonseca
   * @throws Exception
   */
  public void solveGlobalLocalCyclesCoupledAdaptivity() {

    // THE FIRST CYCLE

    System.out.println("\n ----------------------  Global-Local Cycle Number 1" + "   ---------------------- ");

    if (this.stepNumber > 0) {

      ((GlobalSetuperGfem) globalSetuper).setStep2();
      ((GlobalSetuperGfem) globalSetuper).eraseGlobalLocalDofs();
      ((LocalSetuperGfem) localSetuper).removeDegenerations();

    }

    // *********************************** LOCAL PROBLEM
    // ***********************************

    // Builds a new local model at the beginning of each global-local cycle:
    localSetuper.buildLocalProblem();
    this.setUpLocalProblem();

    // Adds the initial notch for the first crack propagation step:
    if (this.stepNumber == 0) {
      ((LocalSetuperGfem) localSetuper).addInitialNotch();

    } else if (this.stepNumber != 0) {
      // Adds all the crack segments for the current propagation step:
      this.addAllCracks();
    }

    // SOLVING THE LOCAL PROBLEM
    this.solveLocalProblem();

    this.calculateStressIntensityFactors();

    this.calculateLocalProblemError();

    localModelDofs.add(((SteadyState) localSolution).getNgl());
    this.selectedNodes.add(0);

    this.estimatedRelativeErrorsLocalProblem.add(zz_LocalProblem.getRelativeEstimatedError());
    if (this.isLins2019()) {
      this.exactRelativeErrorsLocalProblem.add(zz_LocalProblem.getRelativeExactError());

      this.effectivityIndexesLocalProblem.add(zz_LocalProblem.getEffectivityIndex());
      this.effectivityIndexesAdapLocalProblem.add(0.0);
    }

    if (this.isWriteOutputFile()) {
      sendMessage();
    }

    // Calculating the error in the fixed region:
    // if (this.isLins2019()) {
    // this.calculateFixedRegionError();
    // }

    // *********************************** ENRICHED GLOBAL PROBLEM
    // ***********************************

    if (!this.isTransferExactStresses()) {
      this.solveEnrichedGlobalProblem();
      this.numberofEnrichedNodes.add(this.getGlobalEnrichedNodes().size());
      if (this.isWriteOutputFile()) {
        // sendMessage();
      }
    }

    // Updates the cycle number:
    this.cycleNumber = this.cycleNumber + 1;

    if (!this.isOneCycle()) {
      do {

        System.out.println("\n ----------------------  Global-Local Cycle Number " + (cycleNumber + 1) + "   ---------------------- ");

        // Erases the additional degrees of freedom due to crack propagation or
        // global-local
        // cycles.
        if (cycleNumber > 0 || stepNumber > 0) {

          ((GlobalSetuperGfem) globalSetuper).setStep2();
          ((GlobalSetuperGfem) globalSetuper).eraseGlobalLocalDofs();
          ((LocalSetuperGfem) localSetuper).removeDegenerations();

        }

        if (this.isAdaptiveGlobalLocalCycles()) {

          localSetuper.buildLocalProblem();
          this.setUpLocalProblem();

          // Adds the initial notch for the first crack propagation step:
          if (this.stepNumber == 0) {
            ((LocalSetuperGfem) localSetuper).addInitialNotch();

          } else if (this.stepNumber != 0) {
            // Adds all the crack segments for the current propagation step:
            this.addAllCracks();
          }

        }

        // *********************************** LOCAL PROBLEM
        // ***********************************

        // SOLVING THE LOCAL PROBLEM
        this.solveLocalProblem();

        this.calculateLocalProblemError();

        // Calculating the error in the fixed region:
        if (this.isLins2019()) {
          this.effectivityIndexesLocalProblem.add(zz_LocalProblem.getEffectivityIndex());
        }

        // Output file - local model
        if (this.isWriteOutputFile()) {
          sendMessage();
        }

        // ((GlobalSetuperGfem) globalSetuper).setStep2();
        // ((GlobalSetuperGfem) globalSetuper).eraseGlobalLocalDofs();

        // if (this.cycleNumber == 3) {
        ((LocalSetuperGfem) localSetuper).removeDegenerations();
        this.localProblemAdaptivity();
        // }

        // *********************************** ENRICHED GLOBAL PROBLEM
        // ***********************************

        this.solveEnrichedGlobalProblem();
        this.numberofEnrichedNodes.add(this.getGlobalEnrichedNodes().size());
        if (this.isWriteOutputFile()) {
          // sendMessage();
        }

        // Updates the cycle number:
        this.cycleNumber = this.cycleNumber + 1;

      } while (this.cycleNumber < this.getNumberOfCycles());
    }

    if (!this.isTransferExactStresses()) {
      this.printCyclesResults();

    }
  }

  /**
   * Executes the solution of Global-Local Cycles - until the convergence of kI.
   * 
   * @author Gabriela Fonseca
   * @throws Exception
   */
  public void solveGlobalLocalCyclesAdaptivityPlusCycles() {

    // THE FIRST CYCLE

    System.out.println("\n ----------------------  Global-Local Cycle Number 1" + "   ---------------------- ");

    if (this.stepNumber > 0) {

      ((GlobalSetuperGfem) globalSetuper).setStep2();
      ((GlobalSetuperGfem) globalSetuper).eraseGlobalLocalDofs();
      ((LocalSetuperGfem) localSetuper).removeDegenerations();

    }

    // *********************************** LOCAL PROBLEM
    // ***********************************

    // Builds a new local model at the beginning of each global-local cycle:
    localSetuper.buildLocalProblem();
    this.setUpLocalProblem();

    // Adds the initial notch for the first crack propagation step:
    if (this.stepNumber == 0) {
      ((LocalSetuperGfem) localSetuper).addInitialNotch();

    } else if (this.stepNumber != 0) {
      // Adds all the crack segments for the current propagation step:
      this.addAllCracks();
    }

    // SOLVING THE LOCAL PROBLEM
    this.solveLocalProblem();

    this.calculateStressIntensityFactors();

    this.calculateLocalProblemError();

    localModelDofs.add(((SteadyState) localSolution).getNgl());
    this.selectedNodes.add(0);

    this.estimatedRelativeErrorsLocalProblem.add(zz_LocalProblem.getRelativeEstimatedError());
    if (this.isLins2019()) {
      this.exactRelativeErrorsLocalProblem.add(zz_LocalProblem.getRelativeExactError());

      this.effectivityIndexesLocalProblem.add(zz_LocalProblem.getEffectivityIndex());
      this.effectivityIndexesAdapLocalProblem.add(0.0);
    }

    if (this.isWriteOutputFile()) {
      sendMessage();
    }

    // Calculating the error in the fixed region:
    // if (this.isLins2019()) {
    // this.calculateFixedRegionError();
    // }

    // *********************************** ENRICHED GLOBAL PROBLEM
    // ***********************************

    if (!this.isTransferExactStresses()) {
      this.solveEnrichedGlobalProblem();
      this.numberofEnrichedNodes.add(this.getGlobalEnrichedNodes().size());
      if (this.isWriteOutputFile()) {
        // sendMessage();
      }
    }

    // Updates the cycle number:
    this.cycleNumber = this.cycleNumber + 1;

    if (!this.isOneCycle()) {
      do {

        System.out.println("\n ----------------------  Global-Local Cycle Number " + (cycleNumber + 1) + "   ---------------------- ");

        // Erases the additional degrees of freedom due to crack propagation or
        // global-local
        // cycles.
        if (cycleNumber > 0 || stepNumber > 0) {

          ((GlobalSetuperGfem) globalSetuper).setStep2();
          ((GlobalSetuperGfem) globalSetuper).eraseGlobalLocalDofs();
          ((LocalSetuperGfem) localSetuper).removeDegenerations();

        }

        if (this.isAdaptiveGlobalLocalCycles()) {

          localSetuper.buildLocalProblem();
          this.setUpLocalProblem();

          // Adds the initial notch for the first crack propagation step:
          if (this.stepNumber == 0) {
            ((LocalSetuperGfem) localSetuper).addInitialNotch();

          } else if (this.stepNumber != 0) {
            // Adds all the crack segments for the current propagation step:
            this.addAllCracks();
          }

        }

        // *********************************** LOCAL PROBLEM
        // ***********************************

        // SOLVING THE LOCAL PROBLEM
        this.solveLocalProblem();

        this.calculateStressIntensityFactors();

        this.calculateLocalProblemError();

        // Calculating the error in the fixed region:
        if (this.isLins2019()) {
          this.effectivityIndexesLocalProblem.add(zz_LocalProblem.getEffectivityIndex());
        }

        // Output file - local model
        if (this.isWriteOutputFile()) {
          sendMessage();
        }

        // ((GlobalSetuperGfem) globalSetuper).setStep2();
        // ((GlobalSetuperGfem) globalSetuper).eraseGlobalLocalDofs();

        if (this.cycleNumber == 3) {
          ((LocalSetuperGfem) localSetuper).removeDegenerations();
          this.localProblemAdaptivity();

        }

        // *********************************** ENRICHED GLOBAL PROBLEM
        // ***********************************

        this.solveEnrichedGlobalProblem();
        this.numberofEnrichedNodes.add(this.getGlobalEnrichedNodes().size());
        if (this.isWriteOutputFile()) {
          // sendMessage();
        }

        // Updates the cycle number:
        this.cycleNumber = this.cycleNumber + 1;

      } while (this.cycleNumber < this.getNumberOfCycles());
    }

    if (!this.isTransferExactStresses()) {
      this.printCyclesResults();

    }
  }

  public void printCyclesResults() {
    // Printing informations:

    if (!this.isCoupledAdaptivity()) {

      // if (this.localProblemAdaptivity) {

      for (int k = 0; k < this.cycleNumber; k++) {
        double kI = this.allkI.get(k);
        double kIerror = (Math.sqrt(2.0 * Math.PI) - kI) / Math.sqrt(2.0 * Math.PI);

        double kII = this.allkII.get(k);
        double kIIerror = 0.0;

        if (this.getMode() == 3) {

          kII = this.allkII.get(k);
          kIIerror = (Math.sqrt(2.0 * Math.PI) - kII) / Math.sqrt(2.0 * Math.PI);
        }

        double relativeExactError = 0.0;

        if (this.isLins2019()) {

          relativeExactError = this.exactRelativeErrorsLocalProblem.get(k);

        }

        int numberOfLocalElem = this.numberfLocalElements.get(k);

        double relativeEstimatedError = this.estimatedRelativeErrorsLocalProblem.get(k);
        double thetaLocal = 0.0;

        if (this.isLins2019()) {
          thetaLocal = this.effectivityIndexesLocalProblem.get(k);
        }

        int numberOfEnrNodes = this.numberofEnrichedNodes.get(k);

        double estEnrGl = this.estimatedRelativeErrorsEnrGlobalProblem.get(k);
        double exactEnrGl = 0.0;

        double thetaGlobal = 0.0;
        if (this.isLins2019()) {
          exactEnrGl = this.exactRelativeErrorsEnrGlobalProblem.get(k);
          thetaGlobal = this.effectivityIndexesEnrGlobalProblem.get(k);
        }

        double estCrackedElements = this.estimatedErrorCrackedElementsGlobalProblem.get(k);

        if (this.getMode() == 3) {

          System.out.println(kI + " " + kIerror + " " + kII + " " + kIIerror + " " + numberOfLocalElem + " " + relativeExactError + " " + relativeEstimatedError + " " + thetaLocal + " "
              + estCrackedElements + " " + exactEnrGl + " " + estEnrGl + " " + thetaGlobal + " " + numberOfEnrNodes);
        }

        else if (this.getMode() == 1) {
          System.out.println(kI + " " + kIerror + " " + numberOfLocalElem + " " + relativeExactError + " " + relativeEstimatedError + " " + thetaLocal + " " + estCrackedElements + " " + exactEnrGl
              + " " + estEnrGl + " " + thetaGlobal + " " + numberOfEnrNodes);

        } else {

          if (this.isCisalhamento()) {
            kIerror = (34.0 - kI) / 34.0;
            kIIerror = (4.55 - kII) / 4.55;

            System.out
                .println(kI + " " + kIerror + " " + kII + " " + kIIerror + " " + numberOfLocalElem + " " + relativeEstimatedError + " " + estCrackedElements + " " + estEnrGl + " " + numberOfEnrNodes);

          }

          else if (this.isCisalhamentoInclinada()) {
            kIerror = (1.508238233 - kI) / 1.508238233;
            kIIerror = (-0.729428828 - kII) / -0.729428828;

            System.out
                .println(kI + " " + kIerror + " " + kII + " " + kIIerror + " " + numberOfLocalElem + " " + relativeEstimatedError + " " + estCrackedElements + " " + estEnrGl + " " + numberOfEnrNodes);

          }

          else {

            // Lins 2015:
            kIerror = (423.9899061 - kI) / 423.9899061;

            System.out.println(kI + " " + kIerror + " " + numberOfLocalElem + " " + relativeEstimatedError + " " + estCrackedElements + " " + estEnrGl + " " + numberOfEnrNodes);
          }
        }

      }

      // } else {
      //
      // for (int k = 0; k < this.cycleNumber; k++) {
      // double kI = this.allkI.get(k);
      // double kIerror = (Math.sqrt(2.0 * Math.PI) - kI) / Math.sqrt(2.0 *
      // Math.PI);
      //
      // double kII = this.allkII.get(k);
      // double kIIerror = 0.0;
      //
      // if (this.getMode() == 3) {
      //
      // kII = this.allkII.get(k);
      // kIIerror = (Math.sqrt(2.0 * Math.PI) - kII) / Math.sqrt(2.0 * Math.PI);
      // }
      //
      // double relativeErrorCrackRegion = 0.0;
      //
      // if (this.isLins2019()) {
      //
      // relativeErrorCrackRegion =
      // this.exactRelativeErrorsCrackRegionLocalProblem.get(k);
      //
      // }
      //
      // int numberOfLocalElem = this.numberfLocalElements.get(k);
      // int numberOfEnrNodes = this.numberofEnrichedNodes.get(k);
      //
      // double exactEnrGl = 0.0;
      // if (this.isLins2019()) {
      // exactEnrGl = this.exactRelativeErrorsEnrGlobalProblem.get(k);
      // }
      //
      // double estEnrGl = this.estimatedRelativeErrorsEnrGlobalProblem.get(k);
      //
      // double estCrackedElements =
      // this.estimatedErrorCrackedElementsGlobalProblem.get(k);
      //
      // if (this.getMode() == 3) {
      //
      // System.out.println(kI + " " + kIerror + " " + kII + " " + kIIerror + "
      // " + +relativeErrorCrackRegion + " " + numberOfLocalElem + " " +
      // exactEnrGl + " " + estEnrGl + " " + 0 + " " + 0 + " "
      // + numberOfEnrNodes + " " + estCrackedElements);
      // }
      //
      // else if (this.getMode() == 1) {
      // System.out.println(kI + " " + kIerror + " " + relativeErrorCrackRegion
      // + " " + numberOfLocalElem + " " + exactEnrGl + " " + estEnrGl + " " + 0
      // + " " + 0 + " " + numberOfEnrNodes + " "
      // + estCrackedElements);
      //
      // } else {
      //
      // if (this.isCisalhamento()) {
      // kIerror = (34.0 - kI) / 34.0;
      // kIIerror = (4.55 - kII) / 4.55;
      //
      // System.out.println(kI + " " + kIerror + " " + kII + " " + kIIerror + "
      // " + numberOfLocalElem + " " + estEnrGl + " " + 0 + " " +
      // numberOfEnrNodes + " " + estCrackedElements);
      //
      // }
      //
      // else if (this.isCisalhamentoInclinada()) {
      // kIerror = (1.508238233 - kI) / 1.508238233;
      // kIIerror = (-0.729428828 - kII) / -0.729428828;
      //
      // System.out.println(kI + " " + kIerror + " " + kII + " " + kIIerror + "
      // " + numberOfLocalElem + " " + estEnrGl + " " + 0 + " " +
      // numberOfEnrNodes + " " + estCrackedElements);
      //
      // }
      //
      // else {
      //
      // // Lins 2015:
      // kIerror = (423.9899061 - kI) / 423.9899061;
      //
      // System.out.println(kI + " " + kIerror + " " + numberOfLocalElem + " " +
      // estEnrGl + " " + 0 + " " + numberOfEnrNodes + " " +
      // estCrackedElements);
      // }
      // }
      //
      // }
      // }
    }

    // COUPLED ADAPTIVITY:
    else {

      for (int k = 0; k < this.cycleNumber; k++) {
        double kI = this.allkI.get(k);
        double kIerror = (Math.sqrt(2.0 * Math.PI) - kI) / Math.sqrt(2.0 * Math.PI);

        double kII = this.allkII.get(k);
        double kIIerror = 0.0;

        if (this.getMode() == 3) {

          kII = this.allkII.get(k);
          kIIerror = (Math.sqrt(2.0 * Math.PI) - kII) / Math.sqrt(2.0 * Math.PI);
        }

        double relativeExactError = 0.0;

        if (this.isLins2019()) {

          relativeExactError = this.exactRelativeErrorsLocalProblem.get(k);

        }

        int numberOfLocalElem = this.numberfLocalElements.get(k);

        int ngl = this.localModelDofs.get(k);

        double relativeEstimatedError = this.estimatedRelativeErrorsLocalProblem.get(k);
        double thetaLocal = 0.0;
        double thetaLocalAdap = 0.0;
        if (this.isLins2019()) {
          thetaLocal = this.effectivityIndexesLocalProblem.get(k);
          thetaLocalAdap = this.effectivityIndexesAdapLocalProblem.get(k);
        }

        int numberOfEnrNodes = this.numberofEnrichedNodes.get(k);

        double estEnrGl = this.estimatedRelativeErrorsEnrGlobalProblem.get(k);
        double exactEnrGl = 0.0;

        double thetaGlobal = 0.0;
        if (this.isLins2019()) {
          exactEnrGl = this.exactRelativeErrorsEnrGlobalProblem.get(k);
          thetaGlobal = this.effectivityIndexesEnrGlobalProblem.get(k);
        }

        double estCrackedElements = this.estimatedErrorCrackedElementsGlobalProblem.get(k);

        int selectedNodes = this.selectedNodes.get(k);

        if (this.getMode() == 3) {

          System.out.println(kI + " " + kIerror + " " + kII + " " + kIIerror + " " + " " + numberOfLocalElem + " " + ngl + " " + selectedNodes + " " + relativeExactError + " " + relativeEstimatedError
              + " " + thetaLocal + " " + thetaLocalAdap + " " + estCrackedElements + " " + exactEnrGl + " " + estEnrGl + " " + thetaGlobal + " " + numberOfEnrNodes);
        }

        else if (this.getMode() == 1) {
          System.out.println(kI + " " + kIerror + " " + numberOfLocalElem + " " + ngl + " " + relativeExactError + " " + relativeEstimatedError + " " + thetaLocal + " " + thetaLocalAdap + " "
              + estCrackedElements + " " + exactEnrGl + " " + estEnrGl + " " + thetaGlobal + " " + numberOfEnrNodes);

        } else {

          if (this.isCisalhamento()) {
            kIerror = (34.0 - kI) / 34.0;
            kIIerror = (4.55 - kII) / 4.55;

            System.out.println(kI + " " + kIerror + " " + kII + " " + kIIerror + " " + " " + numberOfLocalElem + " " + ngl + " " + selectedNodes + " " + relativeEstimatedError + " "
                + estCrackedElements + " " + estEnrGl + " " + numberOfEnrNodes);
          }

          else if (this.isCisalhamentoInclinada()) {
            kIerror = (1.508238233 - kI) / 1.508238233;
            kIIerror = (-0.729428828 - kII) / -0.729428828;

            System.out.println(kI + " " + kIerror + " " + kII + " " + kIIerror + " " + " " + numberOfLocalElem + " " + ngl + " " + relativeEstimatedError + " " + estCrackedElements + " " + estEnrGl
                + " " + numberOfEnrNodes);

          }

          else {

            // Lins 2015:
            kIerror = (423.9899061 - kI) / 423.9899061;

            System.out.println(kI + " " + kIerror + " " + numberOfLocalElem + " " + ngl + " " + relativeEstimatedError + " " + estCrackedElements + " " + estEnrGl + " " + numberOfEnrNodes);
          }
        }

      }

    }
    this.allkI.clear();
    this.allkII.clear();
    this.exactRelativeErrorsCrackRegionLocalProblem.clear();
    this.exactRelativeErrorsEnrGlobalProblem.clear();
    this.estimatedRelativeErrorsEnrGlobalProblem.clear();
    this.estimatedErrorCrackedElementsGlobalProblem.clear();
    this.numberfLocalElements.clear();

  }

  @Override
  public void setUpGlobalProblem() {
    globalSetuper.setUpGlobalProblem();

    manageGlobalListening();
  }

  @Override
  public void setUpLocalProblem() {
    localSetuper.setUpLocalProblem();

    // Por enquanto, seta true em todos os elementos globais. Para evitar de
    // procurar quais elementos estão no contorno.
    if (this.isImposeAsymptoticSolution()) {

      for (Element element : this.getGlobalLocalDataManager().getLocalModelsList().get(0).getElementsList()) {

        ((GFemElement) element).setAsymptoticProblemBoundaryConditions(true);
        ((GFemElement) element).setMode(this.getMode());
      }
    }
    manageLocalListening();
  }

  @Override
  public void setUpEnrichedGlobalProblem() {
    globalSetuper.setUpEnrichedGlobalProblem();

    // Por enquanto, seta true em todos os elementos globais. Para evitar de
    // procurar quais elementos estão no contorno.
    if (this.isImposeAsymptoticSolution()) {

      for (Element element : this.getGlobalLocalDataManager().getGlobalModel().getElementsList()) {

        ((GFemElement) element).setAsymptoticProblemBoundaryConditions(true);
        ((GFemElement) element).setMode(this.getMode());
      }
    }
  }

  /**
   * Runs the first stage of a Linear Global-Local analysis.
   * 
   * @author Gabriela Fonseca and Humberto Monteiro
   */
  @Override
  public void solveGlobalProblem() {

    System.out.println("\n***** Solving Global Problem *****");

    this.setUpGlobalProblem();

    Model globalModel = globalLocalDataManager.getGlobalModel();

    globalAssembler.setModel(globalModel);

    globalSolution.setAssembler(globalAssembler);
    
//  Used in cauchy b.c:
  int sizeofglobalXu = globalAssembler.getSizeOfXu();
  this.setSizeOfGlobalXu(sizeofglobalXu);
  
  
    globalSolution.setLoadCombination(globalModel.getLoadCombination("LoadCombination1"));

    globalSolution.setSolverType(this.getGlobalSolverType());

    // ERROR ESTIMATION:
    ((GFemModel) globalModel).setEnergyNormErrorEstimation(true);

    try {

      globalSolution.execute();

      this.calculateGlobalProblemError();

      if (this.isWriteOutputFile()) {
        globalSolution.update(globalSolution, OutputEvent.CURRENT_SOLUTION);
      }

    } catch (Exception e) {
      e.printStackTrace();
    }

    Model initialGlobalModel = new GFemModel();
    initialGlobalModel = globalModel;
    this.globalLocalDataManager.setInitialGlobalModel(initialGlobalModel);
  }

  /**
   * Runs the second stage of a Linear Global-Local analysis.
   * 
   * @author Gabriela Fonseca and Humberto Monteiro
   */
  @Override
  public void solveLocalProblem() {

    System.out.println("\n***** Solving Local Problem *****");

    GFemModel localModel = (GFemModel) globalLocalDataManager.getLocalModelsList().get(0);
    localModel.setEnergyNormErrorEstimation(false); // usado na persistencia

    if (this.lins2019) {
      localModel.setAsymptoticProblem(true);
    }

    localModel.setSizeOFGlobalXu(this.getSizeOfGlobalXu());
    this.numberfLocalElements.add(localModel.getElementsList().size());

    localAssembler.setModel(localModel);

    localSolution.setAssembler(localAssembler);

    localSolution.setLoadCombination(localModel.getLoadCombination("lcomb"));
    localSolution.setSolverType(this.getLocalSolverType());

    try {

      localSolution.execute();

      if (this.isWriteOutputFile()) {
        localSolution.update(localSolution, OutputEvent.CURRENT_SOLUTION);
      }

      IVector displacements = localAssembler.getXu();
      IVector forc = localAssembler.getFp();
      double strainEnergy = (displacements.dot(forc)) / 2;
      System.out.println("Strain Energy Local (XuFp) = " + strainEnergy);
      this.aproxStrainEnergyLocalProblem.add(strainEnergy);

    } catch (Exception e) {
      e.printStackTrace();
    }

  }

  /**
   * Runs the third stage of a Linear Global-Local analysis.
   * 
   * @author Gabriela Fonseca and Humberto Monteiro
   * @throws Exception
   */
  public void solveEnrichedGlobalProblem() {

    System.out.println("\n***** Solving Enriched Global Problem *****");
    
//    if(this.cycleNumber ==0) {
      this.setUpEnrichedGlobalProblem();
//    }
//    
//    else {
//      ((GlobalSetuperGfem) this.globalSetuper).setUpEnrichedGlobalProblemCycles();;
//    }

   

    Model globalModel = globalLocalDataManager.getGlobalModel();

    globalAssembler.setModel(globalModel);

    globalSolution.setAssembler(globalAssembler);
    
//    Used in cauchy b.c:
    int sizeofglobalXu = globalAssembler.getSizeOfXu();
    this.setSizeOfGlobalXu(sizeofglobalXu);
    
    ((GFemModel )this.getGlobalLocalDataManager().getLocalModelsList().get(0)).setSizeOFGlobalXu(this.globalSolution.getAssembler().getSizeOfXu());

    
    
    globalSolution.setLoadCombination(globalModel.getLoadCombination("LoadCombination1"));
    globalSolution.setSolverType(this.getGlobalSolverType());

    try {
      globalSolution.execute();
    } catch (Exception e) {
      e.printStackTrace();
    }
    if (this.isWriteOutputFile()) {
      globalSolution.update(globalSolution, OutputEvent.CURRENT_SOLUTION);
    }

    this.calculateEnrichedGlobalProblemError();
    
   
  }

  /**
   * Estimates de error in the global problem using the ZZ-BD error estimator.
   */
  public void calculateGlobalProblemError() {

    this.setUpGlobalErrorCalculation();

    try {
      this.zz_GlobalProblem.calculateError();
    } catch (Exception e) {
      e.printStackTrace();
    }

    double estError = zz_GlobalProblem.getGlobalEstError();
    this.globalLocalDataManager.setGlobalProblemEstError(estError);

  }

  public void setUpGlobalErrorCalculation() {
    GFemModel globalModel = (GFemModel) globalLocalDataManager.getGlobalModel();
    globalModel.setEnergyNormErrorEstimation(true);

    this.zz_GlobalProblem = new ZZBDErrorEstimator((GFemModel) globalModel, 201);

    if (this.isLins2019()) {
      this.zz_GlobalProblem.setAsymptoticProblem(true);
      globalModel.setAsymptoticProblem(true);
    }

  }

  /**
   * Estimates de error in the local problem using the ZZ-BD error estimator.
   */
  public void calculateLocalProblemError() {

    this.setUpLocalErrorCalculation();

    try {
      this.zz_LocalProblem.calculateError();
    } catch (Exception e) {
      e.printStackTrace();
    }

    if (!this.isCoupledAdaptivity()) {
      this.estimatedRelativeErrorsLocalProblem.add(zz_LocalProblem.getRelativeEstimatedError());

      if (this.isLins2019()) {
        this.exactRelativeErrorsLocalProblem.add(zz_LocalProblem.getRelativeExactError());

        this.effectivityIndexesLocalProblem.add(zz_LocalProblem.getEffectivityIndex());
      }
    }

  }

  /**
   * Estimates de error in the global problem using the ZZ-BD error estimator.
   */
  public void calculateEnrichedGlobalProblemError() {

    this.setUpEnrichedGlobalErrorCalculation();
    try {

      this.zz_EnrichedGlobalProblem.calculateError();

      this.globalLocalDataManager.setGlobalProblemEstError(this.zz_EnrichedGlobalProblem.getGlobalEstError());

      this.estimatedRelativeErrorsEnrGlobalProblem.add(this.zz_EnrichedGlobalProblem.getRelativeEstimatedError());

      if (this.isLins2019()) {

        this.exactRelativeErrorsEnrGlobalProblem.add(this.zz_EnrichedGlobalProblem.getRelativeExactError());
        this.effectivityIndexesEnrGlobalProblem.add(zz_EnrichedGlobalProblem.getEffectivityIndex());
      }

      ArrayList<Element> crackElements = ((LocalSetuperGfem) this.localSetuper).getCrackedElements();

      double estErrorCrackedElements = this.zz_EnrichedGlobalProblem.getEstimatedRelativeError(crackElements);

      this.estimatedErrorCrackedElementsGlobalProblem.add(estErrorCrackedElements);
      System.out.println("\n Estimated relative error in the cracked elements = " + estErrorCrackedElements);

    } catch (Exception e) {
      e.printStackTrace();
    }

  }

  public void setUpLocalErrorCalculation() {
    GFemModel localModel = (GFemModel) globalLocalDataManager.getLocalModelsList().get(0);
    localModel.setEnergyNormErrorEstimation(true);

    this.zz_LocalProblem = new ZZBDErrorEstimator((GFemModel) localModel, 201);

    if (this.isLins2019()) {
      this.zz_LocalProblem.setAsymptoticProblem(true);
      localModel.setAsymptoticProblem(true);
    }

    if (this.isGeometricalBranchFunctionsEnrichment()) {
      zz_LocalProblem.setGeometricalBranchFunctionsEnrichment(true);
    }
  }

  public void setUpEnrichedGlobalErrorCalculation() {
    GFemModel globalModel = (GFemModel) globalLocalDataManager.getGlobalModel();
    globalModel.setEnergyNormErrorEstimation(true);

    this.zz_EnrichedGlobalProblem.setEnrichedGlobalProblem(true);

    this.zz_EnrichedGlobalProblem.setNodesEnrichedWithGL(this.getGlobalEnrichedNodes());

    if (this.isLins2019()) {
      this.zz_EnrichedGlobalProblem.setAsymptoticProblem(true);
    }

    if (this.islPanel()) {
      this.zz_EnrichedGlobalProblem.setlPanel(true);
    }

    // Busco a trinca existente no problema local:
    // Por enquanto, apenas 1 segmento

    if (!((GFemModel) this.getGlobalLocalDataManager().getLocalModelsList().get(0)).getDiscontinuitiesNewLefmCrack().isEmpty()) {
      CrackErrorEstimation crackEnrGlobalProblem = new CrackErrorEstimation(((GFemModel) this.getGlobalLocalDataManager().getLocalModelsList().get(0)).getDiscontinuitiesNewLefmCrack().get(0),
          globalModel);

      // Adiciono no modelo global enriquecido
      ArrayList<CrackErrorEstimation> crackslist = new ArrayList<CrackErrorEstimation>();
      crackslist.add(crackEnrGlobalProblem);
      ((GFemModel) globalModel).setCrackErrorEstimation(crackslist);

    }

  }

  /**
   * This method executes the tests of the boundary conditions in the local
   * problem, considering 5 different sizes of the local domain. The enriched
   * global problem is not solved.
   * 
   * @author Gabriela Fonseca
   */

  /**
   * This method calculates the exact error in fixed regions of the local
   * problem. Works only for the asymptotic problem.
   * 
   * @author Gabriela Fonseca
   */
  public void calculateFixedRegionError() {

    System.out.println("\n   Fixed region in the LOCAL problem:");
    ((GlobalSetuperGfem) globalSetuper).setLocalElementsStage3();

    // Finding the local elements belonging to the cracked zone: only in the 3
    // edges
    ArrayList<Element> crackZoneGlobal = ((LocalSetuperGfem) this.localSetuper).getCrackedElements();
    ArrayList<Element> crackZoneLocal = new ArrayList<Element>();

    for (Element globalElement : crackZoneGlobal) {
      ArrayList<Element> localElements = (ArrayList<Element>) globalElement.getElementValues(GFemElement.LOCAL_ELEMENTS);
      for (Element localElement : localElements) {
        crackZoneLocal.add(localElement);
      }
    }

    // Calculating the exact error in the local elements:

    // Relative error:
    double relativeExact_CrackZone = this.zz_LocalProblem.getExactRelativeError(crackZoneLocal);

    this.exactRelativeErrorsCrackRegionLocalProblem.add(relativeExact_CrackZone);
    System.out.println("Relative (exact) error in the cracked elements = " + relativeExact_CrackZone);

  }

  /**
   * This method prepares the solution for the next propagation step -
   * considering an adaptive local problem.
   * 
   * @author Gabriela Fonseca
   */
  public void afterLastCycle() {

    GFemModel localModel = (GFemModel) this.getGlobalLocalDataManager().getLocalModelsList().get(0);
    ArrayList<NewLefmCrackGrowthByGfem> allCracks = localModel.getDiscontinuitiesNewLefmCrack();

    NewLefmCrackGrowthByGfem lastCrack = allCracks.get(allCracks.size() - 1);

    // Updates the last crack segment:
    lastCrack.update();

    // If the crack has two tips, updates the penultimate segment as well:

    if (this.singleOrDoubleCrackTip == 2 && this.stepNumber > 0) {

      NewLefmCrackGrowthByGfem penultimateCrack = allCracks.get(allCracks.size() - 2);
      // ArrayList<Double> sifsPenultimateCrack =
      // penultimateCrack.calculateStressIntensityFactors();
      penultimateCrack.update();
    }

    // Adds the new crack points:

    // Single crack tip
    if (this.getSingleOrDoubleCrackTip() == 1) {
      this.addNewCrackPointsSingleCrackTip();

      // Double crack tip
    } else if (this.getSingleOrDoubleCrackTip() == 2) {
      this.addNewCrackPointsDoubleCrackTip();
    }

  }

  /**
   * This method adds the new points to create the next crack segment. The new
   * points and angles are added to the lists defined as attributes of this
   * class.
   * 
   * @author Gabriela Fonseca
   */
  public void addNewCrackPointsSingleCrackTip() {

    GFemModel localModel = (GFemModel) this.getGlobalLocalDataManager().getLocalModelsList().get(0);

    ArrayList<NewLefmCrackGrowthByGfem> listOfCracksFromLocalModel = localModel.getDiscontinuitiesNewLefmCrack();
    int numberOfCracks = listOfCracksFromLocalModel.size();

    // The last crack:
    NewLefmCrackGrowthByGfem lastCrack = listOfCracksFromLocalModel.get(numberOfCracks - 1);

    // Get the initial notch (if step = 0)
    if (stepNumber == 0) {

      // listOfFirstPoints.add(lastCrack.getFirstPoint());
      listOfFirstAngles.add(lastCrack.getFirstTheta0());

      // listOfLastPoints.add(lastCrack.getLastPoint());
      listOfLastAngles.add(lastCrack.getLastTheta0());
    }
    // Get the points for the new crack (next step). It goes from the lastPoint
    // to
    // the nextLastPoint
    // of the current crack segment.

    listOfFirstPoints.add(lastCrack.getLastPoint());

    listOfFirstAngles.add(lastCrack.getLastTheta0());

    listOfLastPoints.add(lastCrack.getNextLastPoint());
    listOfLastAngles.add(lastCrack.getNextLastTheta());

    // To build the next local problem:
    this.setCurrentSecondCrackTip(lastCrack.getNextLastPoint());

  }

  /**
   * Adds a list with all the cracks to the local model.
   * 
   * @author Gabriela Fonseca
   */
  public void addAllCracks() {

    ArrayList<NewLefmCrackGrowthByGfem> listOfCracks = new ArrayList<NewLefmCrackGrowthByGfem>();

    for (int i = 0; i < listOfFirstPoints.size(); i++) { // All the 4 lists have
                                                         // the same size!

      String label = "D" + (i + 1);

      // Creates a new crack:
      NewLefmCrackGrowthByGfem newCrack = new NewLefmCrackGrowthByGfem(listOfFirstPoints.get(i), listOfLastPoints.get(i), label, (GFemModel) globalLocalDataManager.getLocalModelsList().get(0),
          listOfFirstAngles.get(i), listOfLastAngles.get(i), this.getFracModes(), this.getInteractIntegRadiusMultiplier(), 1, this.getCrackIncrement(), this.isSubdivisionIntegration(),
          this.isGeometricalEnrichment(), this.getEnrichmentRadius(), this.isOnlyODenrichments(), this.isLins2019(), this.isGfemAnalysis(), this.getLinsMinimal3Edges(), this.getLinsMinimal1Edge(), this.isStableCrackEnrichmentsStrategy());

      if (this.getSingleOrDoubleCrackTip() == 2) {
        newCrack.setDoubleCrackTipAnalysis(true);
      }

      listOfCracks.add(newCrack);
    }

    // Adds all the cracks to the local model:
    ((LocalSetuperGfem) localSetuper).addListOfCracks(listOfCracks);

    // ArrayList<NewLefmCrackGrowthByGfem> used for the output file:
    ((GFemModel) globalLocalDataManager.getLocalModelsList().get(0)).setDiscontinuitiesNewLefmCrack(listOfCracks);
  }

  /**
   * This method adds new points to create the next crack segments of crack
   * propagation.
   * 
   * @author Gabriela Fonseca
   */
  public void addNewCrackPointsDoubleCrackTip() {

    GFemModel localModel = (GFemModel) this.getGlobalLocalDataManager().getLocalModelsList().get(0);

    ArrayList<NewLefmCrackGrowthByGfem> listOfCracksFromLocalModel = localModel.getDiscontinuitiesNewLefmCrack();
    int numberOfCracks = listOfCracksFromLocalModel.size();

    // The last crack:
    NewLefmCrackGrowthByGfem lastCrack = listOfCracksFromLocalModel.get(numberOfCracks - 1);
    NewLefmCrackGrowthByGfem penultimateCrack = new NewLefmCrackGrowthByGfem();

    // Get the initial notch (if step = 0)
    if (stepNumber == 0) {

      listOfFirstAngles.add(lastCrack.getFirstTheta0());
      listOfLastAngles.add(lastCrack.getLastTheta0());

      // Updating the first tip:
      listOfFirstPoints.add(lastCrack.getFirstPoint());
      listOfFirstAngles.add(lastCrack.getFirstTheta0());

      listOfLastPoints.add(lastCrack.getNextFirstPoint());
      listOfLastAngles.add(lastCrack.getNextFirstTheta());

      // Updating the second tip:
      listOfFirstPoints.add(lastCrack.getLastPoint());
      listOfFirstAngles.add(lastCrack.getLastTheta0());

      listOfLastPoints.add(lastCrack.getNextLastPoint());
      listOfLastAngles.add(lastCrack.getNextLastTheta());

      this.setCurrentFirstCrackTip(lastCrack.getNextFirstPoint());
      this.setCurrentSecondCrackTip(lastCrack.getNextLastPoint());

    } else if (stepNumber > 0) {

      // Get the last two cracks:
      penultimateCrack = listOfCracksFromLocalModel.get(numberOfCracks - 2);

      listOfFirstPoints.add(penultimateCrack.getLastPoint());
      listOfFirstAngles.add(penultimateCrack.getLastTheta0());

      listOfLastPoints.add(penultimateCrack.getNextLastPoint());
      listOfLastAngles.add(penultimateCrack.getNextLastTheta());

      listOfFirstPoints.add(lastCrack.getLastPoint());
      listOfFirstAngles.add(lastCrack.getLastTheta0());

      listOfLastPoints.add(lastCrack.getNextLastPoint());
      listOfLastAngles.add(lastCrack.getNextLastTheta());

      // To build the next local problem:
      this.setCurrentFirstCrackTip(penultimateCrack.getNextLastPoint());
      this.setCurrentSecondCrackTip(lastCrack.getNextLastPoint());
    }

  }

  /**
   * Returns the SIFs of the last crack segment of the local model.
   * 
   * @author Gabriela Fonseca
   * @return ArrayList(Double)The first term is kI and the second is kII
   */
  public void calculateStressIntensityFactors() {

    ArrayList<Double> sifs = new ArrayList<Double>();

    GFemModel localModel = (GFemModel) this.getGlobalLocalDataManager().getLocalModelsList().get(0);
    ArrayList<NewLefmCrackGrowthByGfem> allCracks = localModel.getDiscontinuitiesNewLefmCrack();

    NewLefmCrackGrowthByGfem lastCrack = allCracks.get(allCracks.size() - 1);

    lastCrack.calculateStressIntensityFactors();

    // For simplicity, the sifs of the second crack tip will be used for the
    // convergence analysis
    // (even for double crack tip):
    sifs = lastCrack.getSifsSecondCrackTip();

    // If the crack has two tips - the SIFs of the penultimate crack segment
    // needs
    // to be calculated
    if (this.stepNumber > 0 && this.singleOrDoubleCrackTip == 2 && this.isAdaptiveLocalModel) {
      NewLefmCrackGrowthByGfem penultimateCrack = allCracks.get(allCracks.size() - 2);
      penultimateCrack.calculateStressIntensityFactors();
    }

    this.allkI.add(sifs.get(0));
    this.allkII.add(sifs.get(1));
    System.out.println("\nkI (Cycle Number " + (this.cycleNumber + 1) + ") = " + sifs.get(0) + "\nkII (Cycle Number " + (this.cycleNumber + 1) + ") = " + sifs.get(1));

  }

  // /**
  // * This method runs the 3 stages of a Global-Local analysis with LEFM crack
  // * propagation - considering a fixed local problem.
  // *
  // * @author Gabriela Fonseca
  // */
  // public void execute2() {
  //
  // long startTime = System.currentTimeMillis();
  //
  // // Loop over the steps of crack propagation.
  //
  // for (int stepNumber = 0; stepNumber < this.getCrackPropagationSteps();
  // stepNumber++) {
  // long parcialStartTime = System.currentTimeMillis();
  //
  // this.stepNumber = stepNumber;
  // this.cycleNumber = 0;
  //
  // System.out.println("\n---------------------------------------------");
  // System.out.println("---- Crack Propagation Step Number " + (stepNumber + 1)
  // + " ----");
  // System.out.println("---------------------------------------------");
  //
  // // The initial global problem is solved only in the first step of crack
  // // propagation.
  // if (stepNumber == 0) {
  //
  // this.solveGlobalProblem();
  // sendMessage();
  // }
  //
  // // Solves the Global-Local Cycles (until kI convergence):
  // this.solveGlobalLocalCycles2();
  //
  // // Prepares the solution for the next propagation step:
  // this.afterLastCycle2();
  //
  // long parcialEndTime = System.currentTimeMillis();
  // System.out.println("\n Time of Step " + (this.stepNumber + 1) + " (s) = " +
  // (parcialEndTime - parcialStartTime) / 1000);
  //
  // }
  // long endTime = System.currentTimeMillis();
  //
  // System.out.println("\nTotal time (s) = " + (endTime - startTime) / 1000);
  //
  // }

  /**
   * Executes the solution of Global-Local Cycles - until the convergence of kI
   * - considering a fixed local problem.
   * 
   * @author Gabriela Fonseca
   */
  // public void solveGlobalLocalCycles2() {
  //
  // // THE FIRST CYCLE
  //
  // System.out.println("\n ---------------------- Global-Local Cycle Number 1"
  // + " ---------------------- ");
  //
  // if (this.stepNumber > 0) {
  //
  // ((GlobalSetuperGfem) globalSetuper).setStep2();
  // ((GlobalSetuperGfem) globalSetuper).eraseGlobalLocalDofs();
  // ((LocalSetuperGfem) localSetuper).removeDegenerations();
  //
  // }
  //
  // // Builds the local model only once:
  //
  // if (this.stepNumber == 0) {
  // localSetuper.buildLocalProblem();
  // this.setUpLocalProblem();
  // ((LocalSetuperGfem) localSetuper).addInitialNotch();
  // }
  //
  // // SOLVES THE LOCAL PROBLEM
  // this.solveLocalProblem();
  // sendMessage();
  //
  // // Calculates the Stress Intensity Factors for the FIRST Global-Local
  // Cycle:
  // ArrayList<Double> sifsFirstCycle = this.getStressIntensityFactors();
  // this.allkI.add(sifsFirstCycle.get(0));
  // this.allkII.add(sifsFirstCycle.get(1));
  // System.out.println("kI (Cycle Number 1) = " + sifsFirstCycle.get(0) + "\n"
  // + "kII (Cycle Number 1) = " + sifsFirstCycle.get(1));
  //
  // // SOLVES THE ENRICHED GLOBAL PROBLEM
  // this.solveEnrichedGlobalProblem();
  // sendMessage();
  //
  // // Updates the cycle number:
  // this.cycleNumber = this.cycleNumber + 1;
  //
  // // The tolerance for kI convergence (to be updated after solving the
  // cycles)
  // double tolerance = 0.0;
  //
  // // Solves extra Global-Local Cycles until the convergence of kI:
  //
  // do {
  //
  // System.out.println("\n ---------------------- Global-Local Cycle Number " +
  // (cycleNumber + 1) + " ---------------------- ");
  //
  // // Erases the additional degrees of freedom due to crack propagation or
  // // global-local
  // // cycles.
  // if (cycleNumber > 0 || stepNumber > 0) {
  //
  // ((GlobalSetuperGfem) globalSetuper).setStep2();
  // ((GlobalSetuperGfem) globalSetuper).eraseGlobalLocalDofs();
  // ((LocalSetuperGfem) localSetuper).removeDegenerations();
  //
  // }
  //
  // // SOLVES THE LOCAL PROBLEM
  // this.solveLocalProblem();
  // sendMessage();
  //
  // // Calculates the Stress Intensity Factors for the current Global-Local
  // // Cycle
  // ArrayList<Double> sifs = this.getStressIntensityFactors();
  // this.allkI.add(sifs.get(0));
  // this.allkII.add(sifs.get(1));
  //
  // // SOLVES THE ENRICHED GLOBAL PROBLEM
  // this.solveEnrichedGlobalProblem();
  // sendMessage();
  //
  // // Updates the last values of kI (for convergence analysis):
  // double kICurrentCycle = this.allkI.get(this.allkI.size() - 1);
  // double kIPreviousCycle = this.allkI.get(this.allkI.size() - 2);
  // tolerance = (kICurrentCycle - kIPreviousCycle) / kICurrentCycle;
  //
  // // Prints the current values of kI and kII
  // System.out.println("kI (Cycle Number " + (this.cycleNumber + 1) + ") = " +
  // kICurrentCycle);
  // System.out.println("kII (Cycle Number " + (this.cycleNumber + 1) + ") = " +
  // this.allkII.get(this.allkI.size() - 1));
  //
  // // Updates the cycle number:
  // this.cycleNumber = this.cycleNumber + 1;
  //
  // } while (Math.abs(tolerance) > 0.01);
  //
  // }

  // /**
  // * This method prepares the solution for the next propagation step -
  // * considering a fixed local problem.
  // *
  // * @author Gabriela Fonseca
  // */
  // public void afterLastCycle2() {
  // GFemModel localModel = (GFemModel)
  // this.getGlobalLocalDataManager().getLocalModelsList().get(0);
  //
  // NewLefmCrackGrowthByGfem crack =
  // localModel.getDiscontinuitiesNewLefmCrack().get(0);
  //
  // crack.update();
  // }

  // public void enrichWithBranchFunctions() {
  //
  // Model globalModel = (GFemModel) globalLocalDataManager.getGlobalModel();
  //
  // // Parmetros da trinca
  // BranchFunctionsEnrichment bf = new BranchFunctionsEnrichment();
  // bf.setLabel("BB");
  //
  // ArrayList<Double> initialPoint = new ArrayList<Double>();
  // initialPoint.add(0.0);
  // initialPoint.add(7.50);
  // initialPoint.add(0.0);
  // bf.setInitialPoint(initialPoint);
  //
  // bf.setTheta0(0.0);
  //
  // //
  //
  // Node n1 = globalModel.getNodesList().get(0);
  // Node n2 = globalModel.getNodesList().get(2);
  //
  // // ArrayList<String> dofLabels =
  // //
  // globalModel.getElementsList().get(0).getAnalysisModel().getDofLabels().getPointValue();
  //
  // // PARA N1
  //
  // if (n1.nodeValuesContainsKey(Node.ENRICHMENT_ERROR)) {
  //
  // ArrayList<EnrichmentType> newEnrichment = new ArrayList<EnrichmentType>();
  //
  //// ArrayList<EnrichmentType> previousEnrichment =
  // (ArrayList<EnrichmentType>) n1.getNodeValues().get(Node.ENRICHMENT_TYPE);
  ////
  //// for (EnrichmentType enrichmentType : previousEnrichment) {
  //// newEnrichment.add(enrichmentType);
  ////
  //// }
  // newEnrichment.add(bf);
  //
  // n1.setNodeValues(Node.ENRICHMENT_ERROR, newEnrichment);
  //
  // } else {
  // ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();
  // enrich.add(bf);
  // n1.setNodeValues(Node.ENRICHMENT_ERROR, enrich);
  // }
  //
  // // Includes DOFLabels relating to Crack Enrichment Mode I
  // if (n1.nodeValuesContainsKey(Node.DOF_LABELS_ERROR)) {
  // ((StringPointValues)
  // n1.getNodeValues().get(Node.DOF_LABELS_ERROR)).addPointValue("D1");
  // ((StringPointValues)
  // n1.getNodeValues().get(Node.DOF_LABELS_ERROR)).addPointValue("D2");
  // } else {
  // StringPointValues spv = new StringPointValues();
  // spv.addPointValue("D0");
  // spv.addPointValue("D1");
  // spv.addPointValue("D2");
  //
  // n1.setNodeValues(Node.DOF_LABELS_ERROR, spv);
  // }
  //
  // // --------------------------- PARA N2
  //
  // if (n2.nodeValuesContainsKey(Node.ENRICHMENT_ERROR)) {
  //
  // ArrayList<EnrichmentType> newEnrichment = new ArrayList<EnrichmentType>();
  //
  //// ArrayList<EnrichmentType> previousEnrichment =
  // (ArrayList<EnrichmentType>) n2.getNodeValues().get(Node.ENRICHMENT_ERROR);
  ////
  //// for (EnrichmentType enrichmentType : previousEnrichment) {
  //// newEnrichment.add(enrichmentType);
  ////
  //// }
  // newEnrichment.add(bf);
  //
  // n2.setNodeValues(Node.ENRICHMENT_ERROR, newEnrichment);
  //
  // } else {
  // ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();
  // enrich.add(bf);
  // n2.setNodeValues(Node.ENRICHMENT_ERROR, enrich);
  // }
  //
  // // Includes DOFLabels relating to Crack Enrichment Mode I
  // if (n2.nodeValuesContainsKey(Node.DOF_LABELS_ERROR)) {
  // ((StringPointValues)
  // n2.getNodeValues().get(Node.DOF_LABELS_ERROR)).addPointValue("D1");
  // ((StringPointValues)
  // n2.getNodeValues().get(Node.DOF_LABELS_ERROR)).addPointValue("D2");
  // } else {
  // StringPointValues spv = new StringPointValues();
  // spv.addPointValue("D0");
  // spv.addPointValue("D1");
  // spv.addPointValue("D2");
  //
  // n2.setNodeValues(Node.DOF_LABELS_ERROR, spv);
  // }
  // }

  /**
   * This method runs the 3 stages of a Global-Local AUTOMATED analysis with
   * LEFM crack propagation.
   * 
   * @author Gabriela Fonseca
   * @throws Exception
   */
  public void executeAutomatedLEFM() {

    this.setCurrentSecondCrackTip(this.getInitialSecondPoint());
    this.listOfLastPoints.add(this.getInitialSecondPoint());

    this.setCurrentFirstCrackTip(this.getInitialFirstPoint());
    this.listOfFirstPoints.add(this.getInitialFirstPoint());

    long startTime = System.currentTimeMillis();

    // // Solution considering a fixed local problem:
    // if (!this.isAdaptiveLocalModel()) {
    // this.execute2();
    //
    // // Solution considering an adaptive local problem:
    // } else {

    // Defines the initial crack tip(s) used to build the first local problem:

    // LOOP OVER CRACK PROPAGATION STEPS

    for (int stepNumber = 0; stepNumber < this.getCrackPropagationSteps(); stepNumber++) {

      this.allkI.clear();
      this.allkII.clear();

      long parcialStartTime = System.currentTimeMillis();

      this.stepNumber = stepNumber;
      this.cycleNumber = 0;

      System.out.println("\n---------------------------------------------");
      System.out.println("---- Crack Propagation Step Number " + (stepNumber + 1) + " ----");
      System.out.println("---------------------------------------------");

      // The initial global problem is solved only in the first step of crack
      // propagation.
      if (stepNumber == 0) {

        this.solveGlobalProblem();
        if (this.isWriteOutputFile()) {
          sendMessage();
        }

      }

      // Solves the Global-Local Cycles (until kI convergence):
      this.solveGlobalLocalCycles();

      // Prepares the solution for the next propagation step:
      this.afterLastCycle();

      long parcialEndTime = System.currentTimeMillis();
      System.out.println("\n Time of Step " + (this.stepNumber + 1) + " (s) = " + (parcialEndTime - parcialStartTime) / 1000);

    }
    System.out.println("\nKI:");
    for (int i = 0; i < this.allkI.size(); i++) {
      System.out.println(this.allkI.get(i));
    }

    System.out.println("\nKII:");
    for (int i = 0; i < this.allkII.size(); i++) {
      System.out.println(this.allkII.get(i));
    }

    long endTime = System.currentTimeMillis();

    System.out.println("\nTotal time (s) = " + (endTime - startTime) / 1000);
    // }
  }

  public void executeLpanel() {

    this.solveGlobalProblem();
    if (this.isWriteOutputFile()) {
      sendMessage();
    }

    // Builds a new local model at the beginning of each global-local cycle:
    localSetuper.buildLocalProblem();
    this.setUpLocalProblem();

    // SOLVES THE LOCAL PROBLEM
    this.solveLocalProblem();

    // Output file - local model
    if (this.isWriteOutputFile()) {
      sendMessage();
    }

    this.solveEnrichedGlobalProblem();
    if (this.isWriteOutputFile()) {
      sendMessage();
    }

    cycleNumber = cycleNumber + 1;
    do {

      System.out.println("\n ----------------------  Global-Local Cycle Number " + (cycleNumber + 1) + "   ---------------------- ");

      // Erases the additional degrees of freedom due to crack propagation or
      // global-local
      // cycles.
      if (cycleNumber > 0 || stepNumber > 0) {

        ((GlobalSetuperGfem) globalSetuper).setStep2();
        ((GlobalSetuperGfem) globalSetuper).eraseGlobalLocalDofs();
        ((LocalSetuperGfem) localSetuper).removeDegenerations();

      }

      // SOLVES THE LOCAL PROBLEM
      this.solveLocalProblem();

      // Output file - local model
      if (this.isWriteOutputFile()) {
        sendMessage();
      }

      // *********************************** ENRICHED GLOBAL PROBLEM
      // ***********************************

      this.solveEnrichedGlobalProblem();
      if (this.isWriteOutputFile()) {
        sendMessage();
      }

      // Updates the cycle number:
      this.cycleNumber = this.cycleNumber + 1;

    } while (this.cycleNumber < 6);

  }

  public int getStepNumber() {
    return stepNumber;
  }

  public void setStepNumber(int stepNumber) {
    this.stepNumber = stepNumber;
  }

  public ArrayList<IPoint3d> getListOfFirstPoints() {
    return listOfFirstPoints;
  }

  public void setListOfFirstPoints(ArrayList<IPoint3d> listOfFirstPoints) {
    this.listOfFirstPoints = listOfFirstPoints;
  }

  public ArrayList<IPoint3d> getListOfLastPoints() {
    return listOfLastPoints;
  }

  public void setListOfLastPoints(ArrayList<IPoint3d> listOfLastPoints) {
    this.listOfLastPoints = listOfLastPoints;
  }

  public ArrayList<Double> getListOfFirstAngles() {
    return listOfFirstAngles;
  }

  public void setListOfFirstAngles(ArrayList<Double> listOfFirstAngles) {
    this.listOfFirstAngles = listOfFirstAngles;
  }

  public ArrayList<Double> getListOfLastAngles() {
    return listOfLastAngles;
  }

  public void setListOfLastAngles(ArrayList<Double> listOfLastAngles) {
    this.listOfLastAngles = listOfLastAngles;
  }

  public ArrayList<NewLefmCrackGrowthByGfem> getListOfCracks() {
    return listOfCracks;
  }

  public void setListOfCracks(ArrayList<NewLefmCrackGrowthByGfem> listOfCracks) {
    this.listOfCracks = listOfCracks;
  }

  public IPoint3d getCurrentFirstCrackTip() {
    return currentFirstCrackTip;
  }

  public void setCurrentFirstCrackTip(IPoint3d currentFirstCrackTip) {
    this.currentFirstCrackTip = currentFirstCrackTip;
  }

  public IPoint3d getCurrentSecondCrackTip() {
    return currentSecondCrackTip;
  }

  public void setCurrentSecondCrackTip(IPoint3d currentSecondCrackTip) {
    this.currentSecondCrackTip = currentSecondCrackTip;
  }

  public ZZBDErrorEstimator getZz_GlobalProblem() {
    return zz_GlobalProblem;
  }

  public void setZz_GlobalProblem(ZZBDErrorEstimator zz_GlobalProblem) {
    this.zz_GlobalProblem = zz_GlobalProblem;
  }

  public ZZBDErrorEstimator getZz_LocalProblem() {
    return zz_LocalProblem;
  }

  public void setZz_LocalProblem(ZZBDErrorEstimator zz_LocalProblem) {
    this.zz_LocalProblem = zz_LocalProblem;
  }

  public ZZBDErrorEstimator getZz_EnrichedGlobalProblem() {
    return zz_EnrichedGlobalProblem;
  }

  public void setZz_EnrichedGlobalProblem(ZZBDErrorEstimator zz_EnrichedGlobalProblem) {
    this.zz_EnrichedGlobalProblem = zz_EnrichedGlobalProblem;
  }

  public double getArea(ArrayList<Element> elemList) {

    Element e = elemList.get(0);
    double b = e.getIncidence().get(0).getNode().getX() - e.getIncidence().get(2).getNode().getX();
    double h = e.getIncidence().get(0).getNode().getY() - e.getIncidence().get(2).getNode().getY();
    double area = Math.abs(b * h * elemList.size());

    return area;
  }

  /**
   * This method adds crack enrichment functions to the nodes list.
   * 
   * @author Gabriela Fonseca
   */
  public void enrichWithCrackFunctions(ArrayList<Node> nodesList) {

    System.out.println("\n......................Enriching new nodes with crack functions! ");
    System.out.println("Number of nodes = " + nodesList.size());

    Model localModel = this.getGlobalLocalDataManager().getLocalModelsList().get(0);

    // Creating the crack enrichments:

    NewLefmCrackGrowthByGfem crack = ((GFemModel) localModel).getDiscontinuitiesNewLefmCrack().get(0);

    // Used in "enrichWithBranchFunctions()" - ZZBDErrorEstimator:
    crack.getEnrichedNodesByCrackEnrLastPoint().addAll(nodesList);

    IPoint3d lastP = this.getInitialSecondPoint();

    CrackEnrichmentMode1 enrichmentCrack1LastPoint = new CrackEnrichmentMode1();
    CrackEnrichmentMode2 enrichmentCrack2LastPoint = new CrackEnrichmentMode2();

    enrichmentCrack1LastPoint.setLabel("D0" + "-crackEnrModeILastP");
    enrichmentCrack1LastPoint.setDiscontinuity(crack, lastP, -1.0, 0.5, this.getInitialSecondTheta());

    enrichmentCrack2LastPoint.setLabel("D0" + "-crackEnrModeIILastP");
    enrichmentCrack2LastPoint.setDiscontinuity(crack, lastP, 0.3333333, 0.5, this.getInitialSecondTheta());

    ArrayList<String> dofLabels = localModel.getElementsList().get(0).getAnalysisModel().getDofLabels().getPointValue();

    for (Node node : nodesList) {
      // System.out.println(node.getLabel());

      // Assigns Crack Enrichment Mode I

      ArrayList<EnrichmentType> previousEnrichment = (ArrayList<EnrichmentType>) node.getNodeValues().get(Node.ENRICHMENT_TYPE);

      if (!previousEnrichment.isEmpty()) {

        ArrayList<EnrichmentType> newEnrichment = new ArrayList<EnrichmentType>();

        for (EnrichmentType enrichmentType : previousEnrichment) {
          newEnrichment.add(enrichmentType);

        }
        newEnrichment.add(enrichmentCrack1LastPoint);

        node.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichment);

      } else {
        ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();
        enrich.add(enrichmentCrack1LastPoint);
        node.setNodeValues(Node.ENRICHMENT_TYPE, enrich);
      }

      if (node.nodeValuesContainsKey(Node.DOF_LABELS)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((StringPointValues) node.getNodeValues().get(Node.DOF_LABELS)).addPointValue("DO" + "-crackEnrModeILastP-" + dofLabels.get(j));
        }
      } else {
        StringPointValues spvDofLabels = new StringPointValues();
        for (int j = 0; j < dofLabels.size(); j++) {
          spvDofLabels.addPointValue(dofLabels.get(j));
        }
        for (int j = 0; j < dofLabels.size(); j++) {
          spvDofLabels.addPointValue("D0" + "-crackEnrModeILastP-" + dofLabels.get(j));
        }
        node.setNodeValues(Node.DOF_LABELS, spvDofLabels);
      }

      if (node.nodeValuesContainsKey(Node.RESTRAINTS)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((BooleanPointValues) node.getNodeValues().get(Node.RESTRAINTS)).addPointValue(((BooleanPointValues) node.getNodeValues().get(Node.RESTRAINTS)).getBooleanPointValue(j));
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

      // ******** Assigns Crack Enrichment Mode II

      ArrayList<EnrichmentType> previousEnrichment2 = (ArrayList<EnrichmentType>) node.getNodeValues().get(Node.ENRICHMENT_TYPE);

      if (!previousEnrichment2.isEmpty()) {

        ArrayList<EnrichmentType> newEnrichment = new ArrayList<EnrichmentType>();

        for (EnrichmentType enrichmentType : previousEnrichment2) {
          newEnrichment.add(enrichmentType);

        }
        newEnrichment.add(enrichmentCrack2LastPoint);

        node.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichment);

      } else {
        ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();
        enrich.add(enrichmentCrack2LastPoint);
        node.setNodeValues(Node.ENRICHMENT_TYPE, enrich);
      }

      if (node.nodeValuesContainsKey(Node.DOF_LABELS)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((StringPointValues) node.getNodeValues().get(Node.DOF_LABELS)).addPointValue("DO" + "-crackEnrModeIILastP-" + dofLabels.get(j));
        }
      } else {
        StringPointValues spvDofLabels = new StringPointValues();
        for (int j = 0; j < dofLabels.size(); j++) {
          spvDofLabels.addPointValue(dofLabels.get(j));
        }
        for (int j = 0; j < dofLabels.size(); j++) {
          spvDofLabels.addPointValue("D0" + "-crackEnrModeIILastP-" + dofLabels.get(j));
        }
        node.setNodeValues(Node.DOF_LABELS, spvDofLabels);
      }

      if (node.nodeValuesContainsKey(Node.RESTRAINTS)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((BooleanPointValues) node.getNodeValues().get(Node.RESTRAINTS)).addPointValue(((BooleanPointValues) node.getNodeValues().get(Node.RESTRAINTS)).getBooleanPointValue(j));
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

    }
  }

  /**
   * This method checks if the nodes in the list are already enriched with crack
   * functions.
   * 
   * @author Gabriela Fonseca
   */
  public ArrayList<Node> checkCrackFunctions(ArrayList<Node> nodesList) {

    ArrayList<Node> newNodesList = new ArrayList<Node>();
    System.out.println("\nChecking crack functions...");

    for (Node node : nodesList) {
      boolean stop = false;
      ArrayList<EnrichmentType> previousEnrichment = (ArrayList<EnrichmentType>) node.getNodeValues().get(Node.ENRICHMENT_TYPE);

      if (!previousEnrichment.isEmpty()) {

        for (EnrichmentType enrich : previousEnrichment) {
          if (enrich instanceof CrackEnrichmentMode1 || enrich instanceof CrackEnrichmentMode2) {
            stop = true;
          }
        }
      }

      if (!stop) {
        newNodesList.add(node);
      }

    }

    return newNodesList;
  }

  public ArrayList<Node> getInteractionIntegrationNodes(double radius) {

    ArrayList<Node> nodeslist = new ArrayList<Node>();
    ArrayList<Element> integrationElements = new ArrayList<Element>();
    Model localModel = this.getGlobalLocalDataManager().getLocalModelsList().get(0);

    for (Element element : localModel.getElementsList()) {

      for (int i = 0; i < element.getIncidence().size(); i++) {

        double xp = element.getIncidence().get(i).getX();
        double yp = element.getIncidence().get(i).getY();

        double rad = Math.sqrt(Math.pow((0.5 - xp), 2) + Math.pow((0.5 - yp), 2));

        if (rad <= radius) {
          integrationElements.add(element);
          break;
        }
      }
    }

    for (Element e : integrationElements) {
      for (ElementNode elmN : e.getIncidence()) {
        Node n = elmN.getNode();
        if (!nodeslist.contains(n)) {
          nodeslist.add(n);
        }

      }
    }
    return nodeslist;
  }

  public double getRadius() {

    Element e = this.getGlobalLocalDataManager().getLocalModelsList().get(0).getElementsList().get(0);

    ArrayList<ElementLine> elemEdges = e.getShape().getLines(e.getIncidence());

    IMatrix coordsVertices = new IMatrix(elemEdges.size() + 1, 2);

    for (int i = 0; i < elemEdges.size(); i++) {
      coordsVertices.addElement(i, 0, elemEdges.get(i).getNodes().get(0).getX());
      coordsVertices.addElement(i, 1, elemEdges.get(i).getNodes().get(0).getY());
    }

    coordsVertices.addElement(elemEdges.size(), 0, elemEdges.get(0).getNodes().get(0).getX());

    coordsVertices.addElement(elemEdges.size(), 1, elemEdges.get(0).getNodes().get(0).getY());

    double principalDiagonal = 0.0;

    double secondaryDiagonal = 0.0;

    for (int i = 0; i < elemEdges.size(); i++) {
      principalDiagonal += coordsVertices.getElement(i, 0) * coordsVertices.getElement(i + 1, 1);
      secondaryDiagonal += coordsVertices.getElement(i, 1) * coordsVertices.getElement(i + 1, 0);
    }

    double area = Math.abs(principalDiagonal - secondaryDiagonal) / 2;

    double diameter = Math.sqrt(area);

    double radius = diameter * 2.0;

    return radius;
  }

  // # END METHODS #

}
