package br.ufmg.dees.insane.solution.globallocal.simulationmanager;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.GFemAssembler;
import br.ufmg.dees.insane.assembler.GFemAssemblerSparse;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.NewLefmCrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.PolynomialEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.StableEnrichmentType;
import br.ufmg.dees.insane.model.modeldatamanager.GlobalLocalDataManager;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.solution.SteadyState;
import br.ufmg.dees.insane.solution.SteadyStateSecant;
import br.ufmg.dees.insane.solution.globallocal.setuper.globalsetuper.GlobalSetuper;
import br.ufmg.dees.insane.solution.globallocal.setuper.globalsetuper.GlobalSetuperGfem;
import br.ufmg.dees.insane.solution.globallocal.setuper.globalsetuper.GlobalSetuperGfem2;
import br.ufmg.dees.insane.solution.globallocal.setuper.localsetuper.LocalSetuper;
import br.ufmg.dees.insane.solution.globallocal.setuper.localsetuper.LocalSetuperGfem;
import br.ufmg.dees.insane.solution.globallocal.setuper.localsetuper.LocalSetuperGfem2;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.loads.LoadCombination;

import java.io.PrintStream;
import java.util.ArrayList;

import errorEstimation.SPRErrorEstimator;
import errorEstimation.ZZBDErrorEstimator;

/**
 * This class is the manager of a Global-Local solution process.
 * <p>
 * It is responsible for triggering the solution of each model (the global and
 * the local(s) one(s)) and for performing the communication between each set of
 * Solution's (i.e., the classes which prepare and solve the global and the
 * local problem).
 * <p>
 * All the solution-type informations are exchanged within the scope of this
 * class.
 * 
 * @author Humberto Monteiro and Gabriela Fonseca
 */
public abstract class GlobalLocalSimulationManager extends SimulationManager {

  // # BEGIN ATTRIBUTES #

  /** Height of the adaptive local problem polygon - provided by user. */
  protected double localProblemHeight;

  /** Width of the adaptive local problem polygon - provided by user. */
  protected double localProblemWidth;

  /**
   * Center point of the adaptive local problem - initially provided by user.
   */
  protected IPoint3d localProblemCenterPoint;

  /**
   * Number of edge divisions for the adaptive local problem mesh refinement.
   */
  protected int divisionsNumber;

  /**
   * Integer that identifies the type of boundary conditions to be transferred
   * to the adaptive local problem: 3 = Dirichlet, 5 = Cauchy, 0 = none.
   */
  protected int boundaryInformationNumber = 3;

  /** AnalysisModel of the local adaptive model . */
  protected AnalysisModel localAnalysisModel;

  /** AnalysisModel of the local adaptive model. */
  protected ProblemDriver localProblemDriver;

  /** Material of the local adaptive model. */
  protected Material localMaterial;

  /** Degeneration of the local adaptive model. */
  protected Degeneration localDegeneration;

  /** ConstitutiveModel of the local adaptive model. */
  protected ConstitutiveModel localConstitutiveModel;

  /** Label of the local adaptive model. */
  protected String localLabel;

  /** LoadCombination of the local adaptive model. */
  protected LoadCombination localLoadCombination;

  /** EnrichmentList of the local adaptive model. */
  protected ArrayList<EnrichmentType> localEnrichmentsList;

  /**
   * Kappa parameter for transfer of boundary conditions from the global model.
   */
  protected double kappaParameter;

  /**
   * Penalty parameter for transfer of boundary conditions from the global
   * model.
   */
  protected double penaltyParameter;

  /**
   * True for Lais Benevides's implementation
   */
  protected boolean kappaCalculation;

  /** SolverType for the local model. */
  protected int localSolverType;

  /** SolverType for the global model. */
  protected int globalSolverType;

  /** Number of Global-Local Cycles. */
  protected int globalLocalCycles;

  /** Global Nodes to be enriched with the Global-Local enrichment function. */
  protected ArrayList<Node> globalEnrichedNodes;

  protected ArrayList<Node> dualGlobalEnrichedNodes;

  /** Local Problem Setuper. */
  protected LocalSetuper localSetuper;

  /** Global Problem Setuper. */
  protected GlobalSetuper globalSetuper;

  /** The data manager - link between different models. */
  protected GlobalLocalDataManager globalLocalDataManager;

  /** The global problem solver class. */
  protected Solution globalSolution;

  /** The local problem solver class. */
  protected Solution localSolution;

  /** The global assembler. */
  protected Assembler globalAssembler;

  /** The local assembler. */
  protected Assembler localAssembler;

  // BEGIN GMF - Crack Propagation

  protected String discontinuityType = NewLefmCrackGrowthByGfem.class.getSimpleName();
  protected String discontinuityLabel;
  protected IPoint3d initialFirstPoint;
  protected double initialFirstTheta;
  protected IPoint3d initialSecondPoint;
  protected double initialSecondTheta;
  protected int fracModes;
  protected double interactIntegRadiusMultiplier;
  protected int singleOrDoubleCrackTip;
  protected double crackIncrement;
  protected int crackPropagationSteps;
  protected String evaluationModel;
  protected boolean isAutomatedLocalModel = false;
  protected boolean convergencekII;
  protected boolean subdivisionIntegration;
  /**
   * The type of mesh refinement of the local model - Transfinite Mapping or
   * Point Based Mesh.
   */
  protected String meshRefinementType;

  protected boolean stableGlobalLocalEnrichment;

  protected boolean irregularMesh;

  protected boolean imposeAsymptoticSolution;

  protected boolean transferRecovSolution = false;

  public boolean transferDiscontinuousStresses = false;

  public boolean transferAverageStresses = false;

  public boolean transferExactStresses = false;

  protected boolean geometricalEnrichment;

  protected double enrichmentRadius;

  protected boolean onlyODenrichments;

  protected boolean lins2019;

  protected boolean gfemAnalysis;

  protected int mode;

  protected boolean writeOutputFile = false;

  protected String localDomainStrategy;

  protected boolean adaptiveLEFMAnalysis = false;

  protected double enrichmentZoneParameter;

  protected double bufferZoneParameter;

  protected boolean a1Strategy = false;

  protected boolean a2Strategy = false;

  protected boolean linsMinimal1Edge = false;

  protected boolean includeEnrichmentRadius = false;

  // protected boolean testsBC = false;

  protected double errorParam = 0.0;

  protected boolean oneCycle = false;

  protected boolean adaptiveLocalDomain = false;

  protected boolean a2Gupta = false;

  protected boolean lPanel = false;

  protected boolean cisalhamento = false;
  
  protected boolean tracao = false;

  protected boolean cisalhamentoInclinada = false;

  protected boolean localProblemAdaptivity = false;
  
  protected boolean globalProblemAdaptivity = false;

  protected double enrichmentController;

  protected int iterMax;

  protected double globalErrorTolerance;

  protected PolynomialEnrichment poly1;
  protected PolynomialEnrichment poly2;
  protected PolynomialEnrichment poly3;

  protected StableEnrichmentType stablePoly2;
  protected StableEnrichmentType stablePoly3;

  protected double cyclesErrorTolerance;

  protected boolean stopCyclesCriterion = false;

  protected boolean oneLayerEnrichment = false;

  protected boolean completePolynomials = false;

  protected boolean completeShapeFunctions = false;

  protected boolean crackFunctionsAdaptivity = false;

  protected boolean coupledAdaptivity = false;

  protected int numberOfCycles = 0;

  protected boolean stablePoly = false;

  protected boolean stableCrackEnrichmentsStrategy = false;

  protected int sizeOfGlobalXu;

  protected boolean minOrder = false;
  protected boolean maxOrder = false;

  protected boolean mixedOrder = false;

  protected boolean interactionElementsTest = false;

  protected boolean sifsGlobalProblem = false;

  protected boolean latexFigures = false;

  protected int maxPolyOrder = 0;

  protected boolean twoLayersEnrichment = false;

  protected boolean mesh10 = false;

  protected boolean mesh20 = false;

  protected boolean singleSolve = false;

  protected boolean kIErrorEstimation = false;
  protected boolean kIIErrorEstimation = false;

  protected boolean goalOrientedGlobal = false;
  
  protected boolean globalGoAdaptivity = false;

  protected boolean goalOrientedLocal = false;

  // BEGIN GMF: DO CRACKPROPAGATION SM:

  /** The current step of crack propagation. */
  public int stepNumber;

  /** A list with all the first crack tip points. */
  public ArrayList<IPoint3d> listOfFirstPoints = new ArrayList<IPoint3d>();

  /** A list with all the last crack tip points. */
  public ArrayList<IPoint3d> listOfLastPoints = new ArrayList<IPoint3d>();

  public ArrayList<Double> listOfFirstAngles = new ArrayList<Double>();

  /** A list with all the last crack tip angle. */
  public ArrayList<Double> listOfLastAngles = new ArrayList<Double>();

  /** A list with all the crack segments. */
  public ArrayList<NewLefmCrackGrowthByGfem> listOfCracks = new ArrayList<NewLefmCrackGrowthByGfem>();

  /**
   * The first crack tip of the current propagation step (Only for double crack
   * tip).
   */
  public IPoint3d currentFirstCrackTip;

  /** The second crack tip of the current propagation step. */
  public IPoint3d currentSecondCrackTip;

  /** The current global-local cycle. */
  public int cycleNumber;

  /** The SIFs and errors obtained in each Global-Local cycle. */
  public ArrayList<Double> allkILocalProblem = new ArrayList<Double>();
  public ArrayList<Double> allkIILocalProblem = new ArrayList<Double>();

  public ArrayList<Double> allkIGlobalProblem = new ArrayList<Double>();
  public ArrayList<Double> allkIIGlobalProblem = new ArrayList<Double>();
  /** Relative errors: */
  public ArrayList<Double> exactRelativeErrorsEnrGlobalProblem = new ArrayList<Double>();
  public ArrayList<Double> exactRelativeErrorsLocalProblem = new ArrayList<Double>();
  public ArrayList<Double> exactRelativeErrorsCrackRegionLocalProblem = new ArrayList<Double>();

  public ArrayList<Double> estimatedRelativeErrorsLocalProblem = new ArrayList<Double>();
  public ArrayList<Double> estimatedRelativeErrorsEnrGlobalProblem = new ArrayList<Double>();
  public ArrayList<Double> estimatedErrorCrackedElementsGlobalProblem = new ArrayList<Double>();

  public ArrayList<Double> aproxStrainEnergyLocalProblem = new ArrayList<Double>();

  public ArrayList<Integer> numberfLocalElements = new ArrayList<Integer>();
  public ArrayList<Integer> numberofEnrichedNodes = new ArrayList<Integer>();

  ArrayList<Double> effectivityIndexesEnrGlobalProblem = new ArrayList<Double>();

  /** The ZZ-BD attribute of each G-L step */
  public ZZBDErrorEstimator zz_GlobalProblem;
  public ZZBDErrorEstimator zz_DualGlobalProblem;
  public ZZBDErrorEstimator zz_LocalProblem;
  public ZZBDErrorEstimator zz_DualLocalProblem;
  public ZZBDErrorEstimator zz_EnrichedGlobalProblem;
  public ZZBDErrorEstimator zz_DualEnrichedGlobalProblem;

  public SPRErrorEstimator spr_GlobalProblem;
  public SPRErrorEstimator spr_DualGlobalProblem;
  public SPRErrorEstimator spr_EnrichedGlobalProblem;
  public SPRErrorEstimator spr_DualEnrichedGlobalProblem;

  /** The keys for local domain selection */
  public static final String EnrichmentZone = "EnrichmentZone";
  public static final String EnrichmentZoneWithBuffer = "EnrichmentZoneWithBuffer";

  /** Adaptivity lists: */
  public ArrayList<Integer> localModelDofs = new ArrayList<Integer>();
  public ArrayList<Integer> selectedNodesList = new ArrayList<Integer>();
  public ArrayList<Double> vList = new ArrayList<Double>();
  ArrayList<Double> kI_Adap = new ArrayList<Double>();
  ArrayList<Double> kII_Adap = new ArrayList<Double>();
  ArrayList<Double> exactError_Adap = new ArrayList<Double>();
  ArrayList<Double> estError_Adap = new ArrayList<Double>();
  ArrayList<Double> ratios = new ArrayList<Double>();
  ArrayList<Double> effectivityIndexesLocalProblem = new ArrayList<Double>();
  ArrayList<Double> effectivityIndexesAdapLocalProblem = new ArrayList<Double>();
  ArrayList<Double> effectivityIndexesLocalProblemAdap = new ArrayList<Double>();

  public int selectedNodes = 0;
  public int selectedNodesGlobalProblem = 0;

  ArrayList<Integer> currentNodesPolyOrderLocalModel;
  ArrayList<Integer> currentNodesPolyOrderGlobalModel;
  public ArrayList<Boolean> currentNodesCrackFunctions;
  
  public ArrayList<IPoint3d> currentPointsCrackFunctions = new  ArrayList<IPoint3d>();

  public boolean sprEstimator = false;

  
  public boolean adaptiveDomainGoalOriented = false;
  public boolean goalOrientedAdaptivity = false;
  
  public boolean onlyCrackAdaptivity = false;

  
  private boolean radiusMesh20;
  private boolean radiusMesh40;
  
  private boolean geometericalLocalDomain;
  private boolean topogicalLocalDomain;
  
  private boolean cNCalculation;
  
  private PrintStream latexLocal;
  private PrintStream latexGlobal;
  
  
  public ArrayList<Double> finalKilist = new ArrayList<Double>();
  public ArrayList<Double> finalKiilist = new ArrayList<Double>();
  public ArrayList<Double> finalEstimatedRelativeErrorsLocalProblem = new ArrayList<Double>();
  public ArrayList<Double> finalEstimatedRelativeErrorsEnrGlobalProblem = new ArrayList<Double>();
  
  public ArrayList<Double> finalGoalOrientedGlobalKI = new ArrayList<Double>();
  public ArrayList<Double> finalGoalOrientedGlobalKII = new ArrayList<Double>();
  
  public ArrayList<Integer> finalNglGlobal = new ArrayList<Integer>();
  public ArrayList<Integer> finalNglLocal = new ArrayList<Integer>();
  
  public ArrayList<Double> crackLengths = new ArrayList<Double>();
  
  public ArrayList<Double> finalAlist = new ArrayList<Double>();
  public ArrayList<Double> finalAblist = new ArrayList<Double>();
  
  public boolean updatedLocalProblem = false;
  
  public HalfEdgeDataStructure localProblemHeds;
  
  // END GMF DO CRACKPROPAGATION SM:

  // END GMF - Crack Propagation

  // # END ATTRIBUTES #

  // # BEGIN CLASS METHODS #

  /**
   * Triggers the solution of a Global-Local analysis.
   * 
   * @author Gabriela Fonseca
   * @throws Exception
   */
  public abstract void execute();

  /**
   * Triggers the solution of the global model.
   * 
   * @author Humberto Monteiro
   */
  public abstract void solveGlobalProblem();

  /**
   * Triggers the solution of the local model.
   * 
   * @author Humberto Monteiro
   */
  public abstract void solveLocalProblem();

  /**
   * Triggers the solution of the enriched global model.
   * 
   * @author Humberto Monteiro
   */
  public abstract void solveEnrichedGlobalProblem();

  /**
   * Triggers the configuration processes of the global model.
   * 
   * @author Humberto Monteiro
   */
  public abstract void setUpGlobalProblem();

  /**
   * Triggers the configuration processes of the local model.
   * 
   * @author Humberto Monteiro
   */
  public abstract void setUpLocalProblem();

  /**
   * Triggers the configuration processes of the enriched global model.
   * 
   * @author Humberto Monteiro
   */
  public abstract void setUpEnrichedGlobalProblem();

  /**
   * Factory that creates a {@link GlobalLocalSimulationManager} (GLSM) object.
   * It needs the label of the GLSM (the simple name of the class), the global
   * model label (the simple name of the class) and the global model label (the
   * simple name of the class).
   * <p>
   * As the global-local simulation could be implemented to be used by different
   * numerical methods, we could have different configuration processes
   * (set-up), and in that sense, its necessary to know what kind of Insane
   * Model we're dealing with in each stage of the analysis, so the correct
   * Setuper object is instantiated.
   * 
   * @author Humberto Monteiro
   * @param glsmType The GLSM type (the class name).
   * @param globSetuperType The global setuper type (the class name).
   * @param locSetuperType The local setuper type (the class name).
   * @return A GlobalLocalSimulationManager object.
   */
  public static GlobalLocalSimulationManager createInstance(String glsmType, String globSetuperType, String locSetuperType) {
    // Declaring variables
    GlobalLocalSimulationManager glSimulationManager = null;
    GlobalSetuper globalSetuper = null;
    LocalSetuper localSetuper = null;
    Assembler globalAssembler = null;
    Assembler localAssembler = null;
    Assembler dualGlobalAssembler = null;

    // The Global Local Data Manager
    GlobalLocalDataManager glDataManager = new GlobalLocalDataManager();

    // The Global Problem Setuper (dictates what kind of assembler we have)
    if (globSetuperType.equals(GlobalSetuperGfem.class.getSimpleName())) {

      globalSetuper = new GlobalSetuperGfem();

    }
    // The Global Problem Setuper (dictates what kind of assembler we have)
    if (globSetuperType.equals(GlobalSetuperGfem2.class.getSimpleName())) {
      globalSetuper = new GlobalSetuperGfem2();
      globalAssembler = new GFemAssembler();
    }
    // if() etc...

    // The Local Problem Setuper
    if (locSetuperType.equals(LocalSetuperGfem.class.getSimpleName())) {
      localSetuper = new LocalSetuperGfem();
    }
    // The Local Problem Setuper
    if (locSetuperType.equals(LocalSetuperGfem2.class.getSimpleName())) {
      localSetuper = new LocalSetuperGfem2();
      localAssembler = new GFemAssembler();
    }
    // if() etc...

    // The Global Local Simulation Manager
    // GlobalLocalLinearWithCyclesSimulationManager
    if (glsmType.equals(GlobalLocalLinearWithCyclesSimulationManager.class.getSimpleName())) {
      glSimulationManager = new GlobalLocalLinearWithCyclesSimulationManager();
      globalSetuper.setGlobalLocalSimulationManager(glSimulationManager);
      localSetuper.setGlobalLocalSimulationManager(glSimulationManager);
      glSimulationManager.setGlobalProblemSetuper(globalSetuper);
      glSimulationManager.setLocalProblemSetuper(localSetuper);
      glSimulationManager.setGlobalLocalDataManager(glDataManager);
      Solution solution = new SteadyState();
      glSimulationManager.setGlobalSolution(solution);
      glSimulationManager.setLocalSolution(solution);
      glSimulationManager.setGlobalAssembler(globalAssembler);
      glSimulationManager.setLocalAssembler(localAssembler);
      return glSimulationManager;
    }

    // GlobalLocalLinearSimulationManager
    // "ESTE SIMULATION MANAGER É REDUNDANTE. POR ENQUANTO VAMOS MANTÊ-LO" -
    // HM
    if (glsmType.equals(GlobalLocalLinearSimulationManager.class.getSimpleName())) {
      glSimulationManager = new GlobalLocalLinearSimulationManager();
      globalSetuper.setGlobalLocalSimulationManager(glSimulationManager);
      localSetuper.setGlobalLocalSimulationManager(glSimulationManager);
      glSimulationManager.setGlobalProblemSetuper(globalSetuper);
      glSimulationManager.setLocalProblemSetuper(localSetuper);
      glSimulationManager.setGlobalLocalDataManager(glDataManager);
      Solution solution = new SteadyState();
      glSimulationManager.setGlobalSolution(solution);
      glSimulationManager.setLocalSolution(solution);
      glSimulationManager.setGlobalAssembler(globalAssembler);
      glSimulationManager.setLocalAssembler(localAssembler);
      return glSimulationManager;
    }

    // GlobalLocalLinearWithHeterogeneitySimulationManager
    if (glsmType.equals(GlobalLocalLinearWithHeterogeneitySimulationManager.class.getSimpleName())) {
      glSimulationManager = new GlobalLocalLinearWithHeterogeneitySimulationManager();
      globalSetuper.setGlobalLocalSimulationManager(glSimulationManager);
      localSetuper.setGlobalLocalSimulationManager(glSimulationManager);
      glSimulationManager.setGlobalProblemSetuper(globalSetuper);
      glSimulationManager.setLocalProblemSetuper(localSetuper);
      glSimulationManager.setGlobalLocalDataManager(glDataManager);
      Solution solution = new SteadyState();
      glSimulationManager.setGlobalSolution(solution);
      glSimulationManager.setLocalSolution(solution);
      glSimulationManager.setGlobalAssembler(globalAssembler);
      glSimulationManager.setLocalAssembler(localAssembler);
      return glSimulationManager;
    }

    // GlobalLocalPhysicallyNonlinearSimulationManager
    if (glsmType.equals(GlobalLocalPhysicallyNonLinearSimulationManager.class.getSimpleName())) {
      glSimulationManager = new GlobalLocalPhysicallyNonLinearSimulationManager();
      globalSetuper.setGlobalLocalSimulationManager(glSimulationManager);
      localSetuper.setGlobalLocalSimulationManager(glSimulationManager);
      glSimulationManager.setGlobalProblemSetuper(globalSetuper);
      glSimulationManager.setLocalProblemSetuper(localSetuper);
      glSimulationManager.setGlobalLocalDataManager(glDataManager);
      Solution solutionGlobal = new StaticEquilibriumPath();
      Solution solutionLocal = new SteadyStateSecant();
      glSimulationManager.setGlobalSolution(solutionGlobal);
      glSimulationManager.setLocalSolution(solutionLocal);
      glSimulationManager.setGlobalAssembler(globalAssembler);
      glSimulationManager.setLocalAssembler(localAssembler);

      return glSimulationManager;
    }

    // GlobalLocalCrackPropagationSimulationManager
    if (glsmType.equals(GlobalLocalCrackPropagationSimulationManager.class.getSimpleName())) {
      glSimulationManager = new GlobalLocalCrackPropagationSimulationManager();
      globalSetuper.setGlobalLocalSimulationManager(glSimulationManager);
      localSetuper.setGlobalLocalSimulationManager(glSimulationManager);
      glSimulationManager.setGlobalProblemSetuper(globalSetuper);
      glSimulationManager.setLocalProblemSetuper(localSetuper);
      glSimulationManager.setGlobalLocalDataManager(glDataManager);
      Solution solution = new SteadyState();
      glSimulationManager.setGlobalSolution(solution);
      glSimulationManager.setLocalSolution(solution);
      glSimulationManager.setGlobalAssembler(globalAssembler);
      glSimulationManager.setLocalAssembler(localAssembler);
      return glSimulationManager;
    }

    // GlobalLocalLinearNotNestedIntegration
    if (glsmType.equals(GlobalLocalLinearNotNestedIntegration.class.getSimpleName())) {
      glSimulationManager = new GlobalLocalLinearNotNestedIntegration();
      globalSetuper.setGlobalLocalSimulationManager(glSimulationManager);
      localSetuper.setGlobalLocalSimulationManager(glSimulationManager);
      glSimulationManager.setGlobalProblemSetuper(globalSetuper);
      glSimulationManager.setLocalProblemSetuper(localSetuper);
      glSimulationManager.setGlobalLocalDataManager(glDataManager);
      Solution solution = new SteadyState();
      glSimulationManager.setGlobalSolution(solution);
      glSimulationManager.setLocalSolution(solution);
      glSimulationManager.setGlobalAssembler(globalAssembler);
      glSimulationManager.setLocalAssembler(localAssembler);
      return glSimulationManager;
    }

    if (glsmType.equals(GfemCrackPropagation.class.getSimpleName())) {
      glSimulationManager = new GfemCrackPropagation();
      globalSetuper.setGlobalLocalSimulationManager(glSimulationManager);
      localSetuper.setGlobalLocalSimulationManager(glSimulationManager);
      glSimulationManager.setGlobalProblemSetuper(globalSetuper);
      glSimulationManager.setLocalProblemSetuper(localSetuper);
      glSimulationManager.setGlobalLocalDataManager(glDataManager);
      Solution solution = new SteadyState();
      glSimulationManager.setGlobalSolution(solution);
      glSimulationManager.setLocalSolution(solution);
      glSimulationManager.setGlobalAssembler(globalAssembler);
      glSimulationManager.setLocalAssembler(localAssembler);
      return glSimulationManager;
    }

    System.out.println("GLSM null!");
    return null;
  }

  /**
   * Manages the listening of global instances.
   * 
   * @author Humberto Monteiro
   */
  protected void manageGlobalListening() {
    // Observing the global solution
    globalSolution.addObserver(this);

    // Listening to global (solution)
    globalSolution.addPropertyChangeListener(this);

    // Listening to global model
    globalLocalDataManager.getGlobalModel().addObserver(this);
  }

  /**
   * Manages the listening of local instances.
   * 
   * @author Humberto Monteiro
   */
  protected void manageLocalListening() {
    // Listening to local solution
    localSolution.addObserver(this);

    // Listening to local model(s)
    for (Model model : globalLocalDataManager.getLocalModelsList()) {
      if (model.countObservers() == 0) {
        model.addObserver(this);
      }
    }
  }

  // # END CLASS METHODS #

  // # BEGIN GETTERS AND SETTERS #

  public Assembler getGlobalAssembler() {
    return globalAssembler;
  }

  public void setGlobalAssembler(Assembler globalAssembler) {
    this.globalAssembler = globalAssembler;
  }

  public Assembler getLocalAssembler() {
    return localAssembler;
  }

  public void setLocalAssembler(Assembler localAssembler) {
    this.localAssembler = localAssembler;
  }

  public Solution getGlobalSolution() {
    return globalSolution;
  }

  public void setGlobalSolution(Solution solution) {
    this.globalSolution = solution;
  }

  public Solution getLocalSolution() {
    return globalSolution;
  }

  public void setLocalSolution(Solution solution) {
    this.localSolution = solution;
  }

  public GlobalLocalDataManager getGlobalLocalDataManager() {
    return globalLocalDataManager;
  }

  public void setGlobalLocalDataManager(GlobalLocalDataManager gldm) {
    globalLocalDataManager = gldm;
  }

  public LocalSetuper getLocalProblemSetuper() {
    return localSetuper;
  }

  public void setLocalProblemSetuper(LocalSetuper ls) {
    localSetuper = ls;
  }

  public GlobalSetuper getGlobalProblemSetuper() {
    return globalSetuper;
  }

  public void setGlobalProblemSetuper(GlobalSetuper gs) {
    globalSetuper = gs;
  }

  public double getLocalProblemHeight() {
    return localProblemHeight;
  }

  public void setLocalProblemHeight(double localProblemHeight) {
    this.localProblemHeight = localProblemHeight;
  }

  public double getLocalProblemWidth() {
    return localProblemWidth;
  }

  public void setLocalProblemWidth(double localProblemWidth) {
    this.localProblemWidth = localProblemWidth;
  }

  public IPoint3d getLocalProblemCenterPoint() {
    return localProblemCenterPoint;
  }

  public void setLocalProblemCenterPoint(IPoint3d localProblemCenterPoint) {
    this.localProblemCenterPoint = localProblemCenterPoint;
  }

  public int getDivisionsNumber() {
    return divisionsNumber;
  }

  public void setDivisionsNumber(int divisionsNumber) {
    this.divisionsNumber = divisionsNumber;
  }

  public int getBoundaryInformationNumber() {
    return boundaryInformationNumber;
  }

  public void setBoundaryInformationNumber(int boundaryInformationNumber) {
    this.boundaryInformationNumber = boundaryInformationNumber;
  }

  public AnalysisModel getLocalAnalysisModel() {
    return localAnalysisModel;
  }

  public void setLocalAnalysisModel(AnalysisModel localAnalysisModel) {
    this.localAnalysisModel = localAnalysisModel;
  }

  public ProblemDriver getLocalProblemDriver() {
    return localProblemDriver;
  }

  public void setLocalProblemDriver(ProblemDriver localProblemDriver) {
    this.localProblemDriver = localProblemDriver;
  }

  public Material getLocalMaterial() {
    return localMaterial;
  }

  public void setLocalMaterial(Material localMaterial) {
    this.localMaterial = localMaterial;
  }

  public Degeneration getLocalDegeneration() {
    return localDegeneration;
  }

  public void setLocalDegeneration(Degeneration localDegeneration) {
    this.localDegeneration = localDegeneration;
  }

  public ConstitutiveModel getLocalConstitutiveModel() {
    return localConstitutiveModel;
  }

  public void setLocalConstitutiveModel(ConstitutiveModel localConstitutiveModel) {
    this.localConstitutiveModel = localConstitutiveModel;
  }

  public String getLocalLabel() {
    return localLabel;
  }

  public void setLocalLabel(String localLabel) {
    this.localLabel = localLabel;
  }

  public LoadCombination getLocalLoadCombination() {
    return localLoadCombination;
  }

  public void setLocalLoadCombination(LoadCombination localLoadCombination) {
    this.localLoadCombination = localLoadCombination;
  }

  public ArrayList<EnrichmentType> getLocalEnrichmentsList() {
    return localEnrichmentsList;
  }

  public void setLocalEnrichmentsList(ArrayList<EnrichmentType> localEnrichmentsList) {
    this.localEnrichmentsList = localEnrichmentsList;
  }

  public double getKappaParameter() {
    return kappaParameter;
  }

  public void setKappaParameter(double kappaParameter) {
    this.kappaParameter = kappaParameter;
  }

  public double getPenaltyParameter() {
    return penaltyParameter;
  }

  public void setPenaltyParameter(double penaltyParameter) {
    this.penaltyParameter = penaltyParameter;
  }

  public int getLocalSolverType() {
    return localSolverType;
  }

  public void setLocalSolverType(int localSolverType) {
    this.localSolverType = localSolverType;
  }

  public int getGlobalSolverType() {
    return globalSolverType;
  }

  public void setGlobalSolverType(int globalSolverType) {
    this.globalSolverType = globalSolverType;
  }

  public int getGlobalLocalCycles() {
    return globalLocalCycles;
  }

  public void setGlobalLocalCycles(int globalLocalCycles) {
    this.globalLocalCycles = globalLocalCycles;
  }

  public ArrayList<Node> getGlobalEnrichedNodes() {
    return globalEnrichedNodes;
  }

  public void setGlobalEnrichedNodes(ArrayList<Node> globalEnrichedNodes) {
    this.globalEnrichedNodes = globalEnrichedNodes;
  }

  // # END GETTERS AND SETTERS #

  public String getDiscontinuityType() {
    return discontinuityType;
  }

  public void setDiscontinuityType(String discontinuityType) {
    this.discontinuityType = discontinuityType;
  }

  public String getDiscontinuityLabel() {
    return discontinuityLabel;
  }

  public void setDiscontinuityLabel(String discontinuityLabel) {
    this.discontinuityLabel = discontinuityLabel;
  }

  public IPoint3d getInitialFirstPoint() {
    return initialFirstPoint;
  }

  public void setInitialFirstPoint(IPoint3d initialFirstPoint) {
    this.initialFirstPoint = initialFirstPoint;
  }

  public double getInitialFirstTheta() {
    return initialFirstTheta;
  }

  public void setInitialFirstTheta(double initialFirstTheta) {
    this.initialFirstTheta = initialFirstTheta;
  }

  public IPoint3d getInitialSecondPoint() {
    return initialSecondPoint;
  }

  public void setInitialSecondPoint(IPoint3d initialSecondPoint) {
    this.initialSecondPoint = initialSecondPoint;
  }

  public double getInitialSecondTheta() {
    return initialSecondTheta;
  }

  public void setInitialSecondTheta(double initialSecondTheta) {
    this.initialSecondTheta = initialSecondTheta;
  }

  public int getFracModes() {
    return fracModes;
  }

  public void setFracModes(int fracModes) {
    this.fracModes = fracModes;
  }

  public double getInteractIntegRadiusMultiplier() {
    return interactIntegRadiusMultiplier;
  }

  public void setInteractIntegRadiusMultiplier(double interactIntegRadiusMultiplier) {
    this.interactIntegRadiusMultiplier = interactIntegRadiusMultiplier;
  }

  public int getSingleOrDoubleCrackTip() {
    return singleOrDoubleCrackTip;
  }

  public void setSingleOrDoubleCrackTip(int singleOrDoubleCrackTip) {
    this.singleOrDoubleCrackTip = singleOrDoubleCrackTip;
  }

  public double getCrackIncrement() {
    return crackIncrement;
  }

  public void setCrackIncrement(double crackIncrement) {
    this.crackIncrement = crackIncrement;
  }

  public int getCrackPropagationSteps() {
    return crackPropagationSteps;
  }

  public void setCrackPropagationSteps(int crackPropagationSteps) {
    this.crackPropagationSteps = crackPropagationSteps;
  }

  public String getMeshRefinementType() {
    return meshRefinementType;
  }

  public void setMeshRefinementType(String meshRefinementType) {
    this.meshRefinementType = meshRefinementType;
  }

  public String getEvaluationModel() {
    return evaluationModel;
  }

  public void setEvaluationModel(String evaluationModel) {
    this.evaluationModel = evaluationModel;
  }

  public boolean isStableGlobalLocalEnrichment() {
    return stableGlobalLocalEnrichment;
  }

  public void setStableGlobalLocalEnrichment(boolean stableGlobalLocalEnrichment) {
    this.stableGlobalLocalEnrichment = stableGlobalLocalEnrichment;
  }

  public boolean isIrregularMesh() {
    return irregularMesh;
  }

  public void setIrregularMesh(boolean irregularMesh) {
    this.irregularMesh = irregularMesh;
  }

  public boolean isAutomatedLocalModel() {
    return isAutomatedLocalModel;
  }

  public void setAutomatedLocalModel(boolean isAdaptiveLocalModel) {
    this.isAutomatedLocalModel = isAdaptiveLocalModel;
  }

  public boolean isConvergencekII() {
    return convergencekII;
  }

  public void setConvergencekII(boolean convergencekII) {
    this.convergencekII = convergencekII;
  }

  public boolean isKappaCalculation() {
    return kappaCalculation;
  }

  public void setKappaCalculation(boolean kappaCalculation) {
    this.kappaCalculation = kappaCalculation;
  }

  public boolean isSubdivisionIntegration() {
    return subdivisionIntegration;
  }

  public void setSubdivisionIntegration(boolean subdivisionIntegration) {
    this.subdivisionIntegration = subdivisionIntegration;
  }

  public boolean isImposeAsymptoticSolution() {
    return imposeAsymptoticSolution;
  }

  public void setImposeAsymptoticSolution(boolean imposeAsymptoticSolution) {
    this.imposeAsymptoticSolution = imposeAsymptoticSolution;
  }

  public boolean isTransferRecovSolution() {
    return transferRecovSolution;
  }

  public void setTransferRecovSolution(boolean transferRecovSolution) {
    this.transferRecovSolution = transferRecovSolution;
  }

  public boolean isGeometricalEnrichment() {
    return geometricalEnrichment;
  }

  public void setGeometricalEnrichment(boolean geometricalEnrichment) {
    this.geometricalEnrichment = geometricalEnrichment;
  }

  public double getEnrichmentRadius() {
    return enrichmentRadius;
  }

  public void setEnrichmentRadius(double enrichmentRadius) {
    this.enrichmentRadius = enrichmentRadius;
  }

  public boolean isOnlyODenrichments() {
    return onlyODenrichments;
  }

  public void setOnlyODenrichments(boolean onlyODenrichments) {
    this.onlyODenrichments = onlyODenrichments;
  }

  public boolean isLins2019() {
    return lins2019;
  }

  public void setLins2019(boolean lins2019) {
    this.lins2019 = lins2019;
  }

  public boolean isGfemAnalysis() {
    return gfemAnalysis;
  }

  public void setGfemAnalysis(boolean gfemAnalysis) {
    this.gfemAnalysis = gfemAnalysis;
  }

  public int getMode() {
    return mode;
  }

  public void setMode(int mode) {
    this.mode = mode;
  }

  // public boolean isRemoveCrackFunctionsEnrGlProblem() {
  // return removeCrackFunctionsEnrGlProblem;
  // }
  //
  // public void setRemoveCrackFunctionsEnrGlProblem(boolean
  // removeCrackFunctionsEnrGlProblem) {
  // this.removeCrackFunctionsEnrGlProblem = removeCrackFunctionsEnrGlProblem;
  // }

  public boolean isWriteOutputFile() {
    return writeOutputFile;
  }

  public void setWriteOutputFile(boolean writeOutputFile) {
    this.writeOutputFile = writeOutputFile;
  }

  public boolean isTransferDiscontinuousStresses() {
    return transferDiscontinuousStresses;
  }

  public void setTransferDiscontinuousStresses(boolean transferDiscontinuousStresses) {
    this.transferDiscontinuousStresses = transferDiscontinuousStresses;
  }

  public boolean isTransferAverageStresses() {
    return transferAverageStresses;
  }

  public void setTransferAverageStresses(boolean transferAverageStresses) {
    this.transferAverageStresses = transferAverageStresses;
  }

  public String getLocalDomainStrategy() {
    return localDomainStrategy;
  }

  public void setLocalDomainStrategy(String localDomainStrategy) {
    this.localDomainStrategy = localDomainStrategy;
  }

  public boolean isAdaptiveLEFMAnalysis() {
    return adaptiveLEFMAnalysis;
  }

  public void setAdaptiveLEFMAnalysis(boolean adaptiveLEFMAnalysis) {
    this.adaptiveLEFMAnalysis = adaptiveLEFMAnalysis;
  }

  public double getEnrichmentZoneParameter() {
    return enrichmentZoneParameter;
  }

  public void setEnrichmentZoneParameter(double enrichmentZoneParameter) {
    this.enrichmentZoneParameter = enrichmentZoneParameter;
  }

  public double getBufferZoneParameter() {
    return bufferZoneParameter;
  }

  public void setBufferZoneParameter(double bufferZoneParameter) {
    this.bufferZoneParameter = bufferZoneParameter;
  }

  // public boolean isAdaptiveTest() {
  // return adaptiveTest;
  // }
  //
  // public void setAdaptiveTest(boolean adaptiveTest) {
  // this.adaptiveTest = adaptiveTest;
  // }

  public boolean isTransferExactStresses() {
    return transferExactStresses;
  }

  public void setTransferExactStresses(boolean transferExactStresses) {
    this.transferExactStresses = transferExactStresses;
  }

  public boolean isA1Strategy() {
    return a1Strategy;
  }

  public void setA1Strategy(boolean a1Strategy) {
    this.a1Strategy = a1Strategy;
  }

  public boolean isA2Strategy() {
    return a2Strategy;
  }

  public void setA2Strategy(boolean a2Strategy) {
    this.a2Strategy = a2Strategy;
  }

  public boolean getLinsMinimal1Edge() {
    return linsMinimal1Edge;
  }

  public void setLinsMinimal1Edge(boolean linsMinimal1Edge) {
    this.linsMinimal1Edge = linsMinimal1Edge;
  }

  public boolean isIncludeEnrichmentRadius() {
    return includeEnrichmentRadius;
  }

  public void setIncludeEnrichmentRadius(boolean includeEnrichmentRadius) {
    this.includeEnrichmentRadius = includeEnrichmentRadius;
  }

  // public boolean isTestsBC() {
  // return testsBC;
  // }
  //
  // public void setTestsBC(boolean testsBC) {
  // this.testsBC = testsBC;
  // }

  public double getErrorParam() {
    return errorParam;
  }

  public void setErrorParam(double errorParam) {
    this.errorParam = errorParam;
  }

  public boolean isOneCycle() {
    return oneCycle;
  }

  public void setOneCycle(boolean oneCycle) {
    this.oneCycle = oneCycle;
  }

  public boolean isAdaptiveLocalDomain() {
    return adaptiveLocalDomain;
  }

  public void setAdaptiveLocalDomain(boolean adaptiveGlobalLocalCycles) {
    this.adaptiveLocalDomain = adaptiveGlobalLocalCycles;
  }

  public boolean isA2Gupta() {
    return a2Gupta;
  }

  public void setA2Gupta(boolean a2Gupta) {
    this.a2Gupta = a2Gupta;
  }

  public boolean islPanel() {
    return lPanel;
  }

  public void setlPanel(boolean lPanel) {
    this.lPanel = lPanel;
  }

  public boolean isCisalhamento() {
    return cisalhamento;
  }

  public void setCisalhamento(boolean cisalhamento) {
    this.cisalhamento = cisalhamento;
  }

  public boolean isCisalhamentoInclinada() {
    return cisalhamentoInclinada;
  }

  public void setCisalhamentoInclinada(boolean cisalhamentoInclinada) {
    this.cisalhamentoInclinada = cisalhamentoInclinada;
  }

  public double getEnrichmentController() {
    return enrichmentController;
  }

  public void setEnrichmentController(double enrichmentController) {
    this.enrichmentController = enrichmentController;
  }

  public int getIterMax() {
    return iterMax;
  }

  public void setIterMax(int iterMax) {
    this.iterMax = iterMax;
  }

  public double getGlobalErrorTolerance() {
    return globalErrorTolerance;
  }

  public void setGlobalErrorTolerance(double globalErrorTolerance) {
    this.globalErrorTolerance = globalErrorTolerance;
  }

  public PolynomialEnrichment getPoly1() {
    return poly1;
  }

  public void setPoly1(PolynomialEnrichment poly1) {
    this.poly1 = poly1;
  }

  public PolynomialEnrichment getPoly2() {
    return poly2;
  }

  public void setPoly2(PolynomialEnrichment poly2) {
    this.poly2 = poly2;
  }

  public PolynomialEnrichment getPoly3() {
    return poly3;
  }

  public void setPoly3(PolynomialEnrichment poly3) {
    this.poly3 = poly3;
  }

  public boolean isLocalProblemAdaptivity() {
    return localProblemAdaptivity;
  }

  public void setLocalProblemAdaptivity(boolean localProblemAdaptivity) {
    this.localProblemAdaptivity = localProblemAdaptivity;
  }

  public double getCyclesErrorTolerance() {
    return cyclesErrorTolerance;
  }

  public void setCyclesErrorTolerance(double cyclesErrorTolerance) {
    this.cyclesErrorTolerance = cyclesErrorTolerance;
  }

  public boolean isStopCyclesCriterion() {
    return stopCyclesCriterion;
  }

  public void setStopCyclesCriterion(boolean stopCyclesCriterion) {
    this.stopCyclesCriterion = stopCyclesCriterion;
  }

  public boolean isOneLayerEnrichment() {
    return oneLayerEnrichment;
  }

  public void setOneLayerEnrichment(boolean oneLayerEnrichment) {
    this.oneLayerEnrichment = oneLayerEnrichment;
  }

  public boolean isCompletePolynomials() {
    return completePolynomials;
  }

  public void setCompletePolynomials(boolean completePolynomials) {
    this.completePolynomials = completePolynomials;
  }

  public boolean isCompleteShapeFunctions() {
    return completeShapeFunctions;
  }

  public void setCompleteShapeFunctions(boolean completeShapeFunctions) {
    this.completeShapeFunctions = completeShapeFunctions;
  }

  public boolean isCrackFunctionsAdaptivity() {
    return crackFunctionsAdaptivity;
  }

  public void setCrackFunctionsAdaptivity(boolean crackFunctionsAdaptivity) {
    this.crackFunctionsAdaptivity = crackFunctionsAdaptivity;
  }

  public boolean isCoupledAdaptivity() {
    return coupledAdaptivity;
  }

  public void setCoupledAdaptivity(boolean coupledAdaptivity) {
    this.coupledAdaptivity = coupledAdaptivity;
  }

  public int getNumberOfCycles() {
    return numberOfCycles;
  }

  public void setNumberOfCycles(int numberOfCycles) {
    this.numberOfCycles = numberOfCycles;
  }

  public boolean isStablePoly() {
    return stablePoly;
  }

  public void setStablePoly(boolean stablePoly) {
    this.stablePoly = stablePoly;
  }

  public StableEnrichmentType getStablePoly2() {
    return stablePoly2;
  }

  public void setStablePoly2(StableEnrichmentType stablePoly2) {
    this.stablePoly2 = stablePoly2;
  }

  public StableEnrichmentType getStablePoly3() {
    return stablePoly3;
  }

  public void setStablePoly3(StableEnrichmentType stablePoly3) {
    this.stablePoly3 = stablePoly3;
  }

  public boolean isStableCrackEnrichmentsStrategy() {
    return stableCrackEnrichmentsStrategy;
  }

  public void setStableCrackEnrichmentsStrategy(boolean stableCrackEnrichmentsStrategy) {
    this.stableCrackEnrichmentsStrategy = stableCrackEnrichmentsStrategy;
  }

  public int getSizeOfGlobalXu() {
    return sizeOfGlobalXu;
  }

  public void setSizeOfGlobalXu(int sizeOfGlobalXu) {
    this.sizeOfGlobalXu = sizeOfGlobalXu;
  }

  public boolean isMinOrder() {
    return minOrder;
  }

  public void setMinOrder(boolean minOrder) {
    this.minOrder = minOrder;
  }

  public boolean isMaxOrder() {
    return maxOrder;
  }

  public void setMaxOrder(boolean maxOrder) {
    this.maxOrder = maxOrder;
  }

  public boolean isInteractionElementsTest() {
    return interactionElementsTest;
  }

  public void setInteractionElementsTest(boolean interactionElementsTest) {
    this.interactionElementsTest = interactionElementsTest;
  }

  public boolean isSifsGlobalProblem() {
    return sifsGlobalProblem;
  }

  public void setSifsGlobalProblem(boolean sifsGlobalProblem) {
    this.sifsGlobalProblem = sifsGlobalProblem;
  }

  public boolean isLatexFigures() {
    return latexFigures;
  }

  public void setLatexFigures(boolean latexFigures) {
    this.latexFigures = latexFigures;
  }

  public boolean isMixedOrder() {
    return mixedOrder;
  }

  public void setMixedOrder(boolean mixedOrder) {
    this.mixedOrder = mixedOrder;
  }

  public int getMaxPolyOrder() {
    return maxPolyOrder;
  }

  public void setMaxPolyOrder(int maxPolyOrder) {
    this.maxPolyOrder = maxPolyOrder;
  }

  public boolean isTwoLayersEnrichment() {
    return twoLayersEnrichment;
  }

  public void setTwoLayersEnrichment(boolean twoLayersEnrichment) {
    this.twoLayersEnrichment = twoLayersEnrichment;
  }

  public boolean isMesh10() {
    return mesh10;
  }

  public void setMesh10(boolean mesh10) {
    this.mesh10 = mesh10;
  }

  public boolean isMesh20() {
    return mesh20;
  }

  public void setMesh20(boolean mesh20) {
    this.mesh20 = mesh20;
  }

  public boolean isSingleSolve() {
    return singleSolve;
  }

  public void setSingleSolve(boolean singleSolve) {
    this.singleSolve = singleSolve;
  }

  public boolean iskIErrorEstimation() {
    return kIErrorEstimation;
  }

  public void setkIErrorEstimation(boolean kIErrorEstimation) {
    this.kIErrorEstimation = kIErrorEstimation;
  }

  public boolean iskIIErrorEstimation() {
    return kIIErrorEstimation;
  }

  public void setkIIErrorEstimation(boolean kIIErrorEstimation) {
    this.kIIErrorEstimation = kIIErrorEstimation;
  }

  public ArrayList<Node> getDualGlobalEnrichedNodes() {
    return dualGlobalEnrichedNodes;
  }

  public void setDualGlobalEnrichedNodes(ArrayList<Node> dualGlobalEnrichedNodes) {
    this.dualGlobalEnrichedNodes = dualGlobalEnrichedNodes;
  }

  public LocalSetuper getLocalSetuper() {
    return localSetuper;
  }

  public void setLocalSetuper(LocalSetuper localSetuper) {
    this.localSetuper = localSetuper;
  }

  public GlobalSetuper getGlobalSetuper() {
    return globalSetuper;
  }

  public void setGlobalSetuper(GlobalSetuper globalSetuper) {
    this.globalSetuper = globalSetuper;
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

  public int getCycleNumber() {
    return cycleNumber;
  }

  public void setCycleNumber(int cycleNumber) {
    this.cycleNumber = cycleNumber;
  }

  public ArrayList<Double> getAllkI() {
    return allkILocalProblem;
  }

  public void setAllkI(ArrayList<Double> allkI) {
    this.allkILocalProblem = allkI;
  }

  public ArrayList<Double> getAllkII() {
    return allkIILocalProblem;
  }

  public void setAllkII(ArrayList<Double> allkII) {
    this.allkIILocalProblem = allkII;
  }

  public ArrayList<Double> getAllkIGlobalProblem() {
    return allkIGlobalProblem;
  }

  public void setAllkIGlobalProblem(ArrayList<Double> allkIGlobalProblem) {
    this.allkIGlobalProblem = allkIGlobalProblem;
  }

  public ArrayList<Double> getAllkIIGlobalProblem() {
    return allkIIGlobalProblem;
  }

  public void setAllkIIGlobalProblem(ArrayList<Double> allkIIGlobalProblem) {
    this.allkIIGlobalProblem = allkIIGlobalProblem;
  }

  public ArrayList<Double> getExactRelativeErrorsEnrGlobalProblem() {
    return exactRelativeErrorsEnrGlobalProblem;
  }

  public void setExactRelativeErrorsEnrGlobalProblem(ArrayList<Double> exactRelativeErrorsEnrGlobalProblem) {
    this.exactRelativeErrorsEnrGlobalProblem = exactRelativeErrorsEnrGlobalProblem;
  }

  public ArrayList<Double> getExactRelativeErrorsLocalProblem() {
    return exactRelativeErrorsLocalProblem;
  }

  public void setExactRelativeErrorsLocalProblem(ArrayList<Double> exactRelativeErrorsLocalProblem) {
    this.exactRelativeErrorsLocalProblem = exactRelativeErrorsLocalProblem;
  }

  public ArrayList<Double> getExactRelativeErrorsCrackRegionLocalProblem() {
    return exactRelativeErrorsCrackRegionLocalProblem;
  }

  public void setExactRelativeErrorsCrackRegionLocalProblem(ArrayList<Double> exactRelativeErrorsCrackRegionLocalProblem) {
    this.exactRelativeErrorsCrackRegionLocalProblem = exactRelativeErrorsCrackRegionLocalProblem;
  }

  public ArrayList<Double> getEstimatedRelativeErrorsLocalProblem() {
    return estimatedRelativeErrorsLocalProblem;
  }

  public void setEstimatedRelativeErrorsLocalProblem(ArrayList<Double> estimatedRelativeErrorsLocalProblem) {
    this.estimatedRelativeErrorsLocalProblem = estimatedRelativeErrorsLocalProblem;
  }

  public ArrayList<Double> getEstimatedRelativeErrorsEnrGlobalProblem() {
    return estimatedRelativeErrorsEnrGlobalProblem;
  }

  public void setEstimatedRelativeErrorsEnrGlobalProblem(ArrayList<Double> estimatedRelativeErrorsEnrGlobalProblem) {
    this.estimatedRelativeErrorsEnrGlobalProblem = estimatedRelativeErrorsEnrGlobalProblem;
  }

  public ArrayList<Double> getEstimatedErrorCrackedElementsGlobalProblem() {
    return estimatedErrorCrackedElementsGlobalProblem;
  }

  public void setEstimatedErrorCrackedElementsGlobalProblem(ArrayList<Double> estimatedErrorCrackedElementsGlobalProblem) {
    this.estimatedErrorCrackedElementsGlobalProblem = estimatedErrorCrackedElementsGlobalProblem;
  }

  public ArrayList<Double> getAproxStrainEnergyLocalProblem() {
    return aproxStrainEnergyLocalProblem;
  }

  public void setAproxStrainEnergyLocalProblem(ArrayList<Double> aproxStrainEnergyLocalProblem) {
    this.aproxStrainEnergyLocalProblem = aproxStrainEnergyLocalProblem;
  }

  public ArrayList<Integer> getNumberfLocalElements() {
    return numberfLocalElements;
  }

  public void setNumberfLocalElements(ArrayList<Integer> numberfLocalElements) {
    this.numberfLocalElements = numberfLocalElements;
  }

  public ArrayList<Integer> getNumberofEnrichedNodes() {
    return numberofEnrichedNodes;
  }

  public void setNumberofEnrichedNodes(ArrayList<Integer> numberofEnrichedNodes) {
    this.numberofEnrichedNodes = numberofEnrichedNodes;
  }

  public ArrayList<Double> getEffectivityIndexesEnrGlobalProblem() {
    return effectivityIndexesEnrGlobalProblem;
  }

  public void setEffectivityIndexesEnrGlobalProblem(ArrayList<Double> effectivityIndexesEnrGlobalProblem) {
    this.effectivityIndexesEnrGlobalProblem = effectivityIndexesEnrGlobalProblem;
  }

  public ZZBDErrorEstimator getZz_GlobalProblem() {
    return zz_GlobalProblem;
  }

  public void setZz_GlobalProblem(ZZBDErrorEstimator zz_GlobalProblem) {
    this.zz_GlobalProblem = zz_GlobalProblem;
  }

  public ZZBDErrorEstimator getZz_DualGlobalProblem() {
    return zz_DualGlobalProblem;
  }

  public void setZz_DualGlobalProblem(ZZBDErrorEstimator zz_DualGlobalProblem) {
    this.zz_DualGlobalProblem = zz_DualGlobalProblem;
  }

  public ZZBDErrorEstimator getZz_LocalProblem() {
    return zz_LocalProblem;
  }

  public void setZz_LocalProblem(ZZBDErrorEstimator zz_LocalProblem) {
    this.zz_LocalProblem = zz_LocalProblem;
  }

  public ZZBDErrorEstimator getZz_DualLocalProblem() {
    return zz_DualLocalProblem;
  }

  public void setZz_DualLocalProblem(ZZBDErrorEstimator zz_DualLocalProblem) {
    this.zz_DualLocalProblem = zz_DualLocalProblem;
  }

  public ZZBDErrorEstimator getZz_EnrichedGlobalProblem() {
    return zz_EnrichedGlobalProblem;
  }

  public void setZz_EnrichedGlobalProblem(ZZBDErrorEstimator zz_EnrichedGlobalProblem) {
    this.zz_EnrichedGlobalProblem = zz_EnrichedGlobalProblem;
  }

  public ZZBDErrorEstimator getZz_DualEnrichedGlobalProblem() {
    return zz_DualEnrichedGlobalProblem;
  }

  public void setZz_DualEnrichedGlobalProblem(ZZBDErrorEstimator zz_DualEnrichedGlobalProblem) {
    this.zz_DualEnrichedGlobalProblem = zz_DualEnrichedGlobalProblem;
  }

  public ArrayList<Integer> getLocalModelDofs() {
    return localModelDofs;
  }

  public void setLocalModelDofs(ArrayList<Integer> localModelDofs) {
    this.localModelDofs = localModelDofs;
  }

  public ArrayList<Integer> getSelectedNodesList() {
    return selectedNodesList;
  }

  public void setSelectedNodesList(ArrayList<Integer> selectedNodesList) {
    this.selectedNodesList = selectedNodesList;
  }

  public ArrayList<Double> getvList() {
    return vList;
  }

  public void setvList(ArrayList<Double> vList) {
    this.vList = vList;
  }

  public ArrayList<Double> getkI_Adap() {
    return kI_Adap;
  }

  public void setkI_Adap(ArrayList<Double> kI_Adap) {
    this.kI_Adap = kI_Adap;
  }

  public ArrayList<Double> getkII_Adap() {
    return kII_Adap;
  }

  public void setkII_Adap(ArrayList<Double> kII_Adap) {
    this.kII_Adap = kII_Adap;
  }

  public ArrayList<Double> getExactError_Adap() {
    return exactError_Adap;
  }

  public void setExactError_Adap(ArrayList<Double> exactError_Adap) {
    this.exactError_Adap = exactError_Adap;
  }

  public ArrayList<Double> getEstError_Adap() {
    return estError_Adap;
  }

  public void setEstError_Adap(ArrayList<Double> estError_Adap) {
    this.estError_Adap = estError_Adap;
  }

  public ArrayList<Double> getRatios() {
    return ratios;
  }

  public void setRatios(ArrayList<Double> ratios) {
    this.ratios = ratios;
  }

  public ArrayList<Double> getEffectivityIndexesLocalProblem() {
    return effectivityIndexesLocalProblem;
  }

  public void setEffectivityIndexesLocalProblem(ArrayList<Double> effectivityIndexesLocalProblem) {
    this.effectivityIndexesLocalProblem = effectivityIndexesLocalProblem;
  }

  public ArrayList<Double> getEffectivityIndexesAdapLocalProblem() {
    return effectivityIndexesAdapLocalProblem;
  }

  public void setEffectivityIndexesAdapLocalProblem(ArrayList<Double> effectivityIndexesAdapLocalProblem) {
    this.effectivityIndexesAdapLocalProblem = effectivityIndexesAdapLocalProblem;
  }

  public ArrayList<Double> getEffectivityIndexesLocalProblemAdap() {
    return effectivityIndexesLocalProblemAdap;
  }

  public void setEffectivityIndexesLocalProblemAdap(ArrayList<Double> effectivityIndexesLocalProblemAdap) {
    this.effectivityIndexesLocalProblemAdap = effectivityIndexesLocalProblemAdap;
  }

  public int getSelectedNodes() {
    return selectedNodes;
  }

  public void setSelectedNodes(int selectedNodes) {
    this.selectedNodes = selectedNodes;
  }

  public ArrayList<Integer> getCurrentNodesPolyOrderLocalModel() {
    return currentNodesPolyOrderLocalModel;
  }

  public void setCurrentNodesPolyOrderLocalModel(ArrayList<Integer> currentNodesPolyOrder) {
    this.currentNodesPolyOrderLocalModel = currentNodesPolyOrder;
  }

  public ArrayList<Boolean> getCurrentNodesCrackFunctions() {
    return currentNodesCrackFunctions;
  }

  public void setCurrentNodesCrackFunctions(ArrayList<Boolean> currentNodesCrackFunctions) {
    this.currentNodesCrackFunctions = currentNodesCrackFunctions;
  }

  public static String getEnrichmentzone() {
    return EnrichmentZone;
  }

  public static String getEnrichmentzonewithbuffer() {
    return EnrichmentZoneWithBuffer;
  }

  public boolean isGoalOrientedGlobal() {
    return goalOrientedGlobal;
  }

  public void setGoalOrientedGlobal(boolean goalOrientedGlobal) {
    this.goalOrientedGlobal = goalOrientedGlobal;
  }

  public boolean isGoalOrientedLocal() {
    return goalOrientedLocal;
  }

  public void setGoalOrientedLocal(boolean goalOrientedLocal) {
    this.goalOrientedLocal = goalOrientedLocal;
  }

  public boolean isSprEstimator() {
    return sprEstimator;
  }

  public void setSprEstimator(boolean sprEstimator) {
    this.sprEstimator = sprEstimator;
  }

  public boolean isTracao() {
    return tracao;
  }

  public void setTracao(boolean tracao) {
    this.tracao = tracao;
  }

  public boolean isAdaptiveDomainGoalOriented() {
    return adaptiveDomainGoalOriented;
  }

  public void setAdaptiveDomainGoalOriented(boolean adaptiveDomainGoalOriented) {
    this.adaptiveDomainGoalOriented = adaptiveDomainGoalOriented;
  }

  public boolean isGoalOrientedAdaptivity() {
    return goalOrientedAdaptivity;
  }

  public void setGoalOrientedAdaptivity(boolean goalOrientedAdaptivity) {
    this.goalOrientedAdaptivity = goalOrientedAdaptivity;
  }

  public boolean isOnlyCrackAdaptivity() {
    return onlyCrackAdaptivity;
  }

  public void setOnlyCrackAdaptivity(boolean onlyCrackAdaptivity) {
    this.onlyCrackAdaptivity = onlyCrackAdaptivity;
  }

  public ArrayList<Integer> getCurrentNodesPolyOrderGlobalModel() {
    return currentNodesPolyOrderGlobalModel;
  }

  public void setCurrentNodesPolyOrderGlobalModel(ArrayList<Integer> currentNodesPolyOrderGlobalModel) {
    this.currentNodesPolyOrderGlobalModel = currentNodesPolyOrderGlobalModel;
  }

  public int getSelectedNodesGlobalProblem() {
    return selectedNodesGlobalProblem;
  }

  public void setSelectedNodesGlobalProblem(int selectedNodesGlobalProblem) {
    this.selectedNodesGlobalProblem = selectedNodesGlobalProblem;
  }

  public boolean isGlobalGoAdaptivity() {
    return globalGoAdaptivity;
  }

  public void setGlobalGoAdaptivity(boolean globalGoAdaptivity) {
    this.globalGoAdaptivity = globalGoAdaptivity;
  }

  public boolean isGlobalProblemAdaptivity() {
    return globalProblemAdaptivity;
  }

  public void setGlobalProblemAdaptivity(boolean globalProblemAdaptivity) {
    this.globalProblemAdaptivity = globalProblemAdaptivity;
  }

  public boolean isRadiusMesh20() {
    return radiusMesh20;
  }

  public void setRadiusMesh20(boolean radiusMesh20) {
    this.radiusMesh20 = radiusMesh20;
  }

  public boolean isRadiusMesh40() {
    return radiusMesh40;
  }

  public void setRadiusMesh40(boolean radiusMesh40) {
    this.radiusMesh40 = radiusMesh40;
  }

  public boolean isGeometericalLocalDomain() {
    return geometericalLocalDomain;
  }

  public void setGeometericalLocalDomain(boolean geometericalLocalDomain) {
    this.geometericalLocalDomain = geometericalLocalDomain;
  }

  public boolean isTopogicalLocalDomain() {
    return topogicalLocalDomain;
  }

  public void setTopogicalLocalDomain(boolean topogicalLocalDomain) {
    this.topogicalLocalDomain = topogicalLocalDomain;
  }

  public boolean iscNCalculation() {
    return cNCalculation;
  }

  public void setcNCalculation(boolean cNCalculation) {
    this.cNCalculation = cNCalculation;
  }

  public ArrayList<IPoint3d> getCurrentPointsCrackFunctions() {
    return currentPointsCrackFunctions;
  }

  public void setCurrentPointsCrackFunctions(ArrayList<IPoint3d> currentPointsCrackFunctions) {
    this.currentPointsCrackFunctions = currentPointsCrackFunctions;
  }

  public PrintStream getLatexLocal() {
    return latexLocal;
  }

  public void setLatexLocal(PrintStream latexLocal) {
    this.latexLocal = latexLocal;
  }

  public PrintStream getLatexGlobal() {
    return latexGlobal;
  }

  public void setLatexGlobal(PrintStream latexGlobal) {
    this.latexGlobal = latexGlobal;
  }

  public ArrayList<Double> getFinalKilist() {
    return finalKilist;
  }

  public void setFinalKilist(ArrayList<Double> finalKilist) {
    this.finalKilist = finalKilist;
  }

  public ArrayList<Double> getFinalKiilist() {
    return finalKiilist;
  }

  public void setFinalKiilist(ArrayList<Double> finalKiilist) {
    this.finalKiilist = finalKiilist;
  }

  public ArrayList<Double> getFinalEstimatedRelativeErrorsLocalProblem() {
    return finalEstimatedRelativeErrorsLocalProblem;
  }

  public void setFinalEstimatedRelativeErrorsLocalProblem(ArrayList<Double> finalEstimatedRelativeErrorsLocalProblem) {
    this.finalEstimatedRelativeErrorsLocalProblem = finalEstimatedRelativeErrorsLocalProblem;
  }

  public ArrayList<Double> getFnalEstimatedRelativeErrorsEnrGlobalProblem() {
    return finalEstimatedRelativeErrorsEnrGlobalProblem;
  }

  public void setFnalEstimatedRelativeErrorsEnrGlobalProblem(ArrayList<Double> fnalEstimatedRelativeErrorsEnrGlobalProblem) {
    this.finalEstimatedRelativeErrorsEnrGlobalProblem = fnalEstimatedRelativeErrorsEnrGlobalProblem;
  }

  public ArrayList<Double> getFinalGoalOrientedGlobalKI() {
    return finalGoalOrientedGlobalKI;
  }

  public void setFinalGoalOrientedGlobalKI(ArrayList<Double> finalGoalOrientedGlobalKI) {
    this.finalGoalOrientedGlobalKI = finalGoalOrientedGlobalKI;
  }

  public ArrayList<Double> getFinalGoalOrientedGlobalKII() {
    return finalGoalOrientedGlobalKII;
  }

  public void setFinalGoalOrientedGlobalKII(ArrayList<Double> finalGoalOrientedGlobalKII) {
    this.finalGoalOrientedGlobalKII = finalGoalOrientedGlobalKII;
  }

  public ArrayList<Integer> getFinalNglGlobal() {
    return finalNglGlobal;
  }

  public void setFinalNglGlobal(ArrayList<Integer> finalNglGlobal) {
    this.finalNglGlobal = finalNglGlobal;
  }

  public ArrayList<Integer> getFinalNglLocal() {
    return finalNglLocal;
  }

  public void setFinalNglLocal(ArrayList<Integer> finalNglLocal) {
    this.finalNglLocal = finalNglLocal;
  }

  public ArrayList<Double> getCrackLengths() {
    return crackLengths;
  }

  public void setCrackLengths(ArrayList<Double> crackLengths) {
    this.crackLengths = crackLengths;
  }

  public ArrayList<Double> getFinalAlist() {
    return finalAlist;
  }

  public void setFinalAlist(ArrayList<Double> finalAlist) {
    this.finalAlist = finalAlist;
  }

  public ArrayList<Double> getFinalAblist() {
    return finalAblist;
  }

  public void setFinalAblist(ArrayList<Double> finalAblist) {
    this.finalAblist = finalAblist;
  }

  public boolean isUpdatedLocalProblem() {
    return updatedLocalProblem;
  }

  public void setUpdatedLocalProblem(boolean updatedLocalProblem) {
    this.updatedLocalProblem = updatedLocalProblem;
  }

  public HalfEdgeDataStructure getLocalProblemHeds() {
    return localProblemHeds;
  }

  public void setLocalProblemHeds(HalfEdgeDataStructure localProblemHeds) {
    this.localProblemHeds = localProblemHeds;
  }

} // end class
