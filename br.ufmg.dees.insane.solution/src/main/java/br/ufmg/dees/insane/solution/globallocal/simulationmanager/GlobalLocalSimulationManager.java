package br.ufmg.dees.insane.solution.globallocal.solutionmanager;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.modeldatamanager.GlobalLocalDataManager;
import br.ufmg.dees.insane.solution.globallocal.globalsetuper.GlobalSetuper;
import br.ufmg.dees.insane.solution.globallocal.localsetuper.LocalSetuper;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.loads.LoadCombination;

import java.util.ArrayList;

/**
 * This class is the manager of a Global-Local solution process.
 * 
 * <p>It is responsible for triggering the solution of each model (the global and the local(s)
 * one(s)) and for performing the communication between each set of Solution's (i.e., the classes
 * which prepare and solve the global and the local problem).
 * 
 * <p>All the solution-type informations are exchanged within the scope of this class.
 * 
 * @author Humberto Monteiro and Gabriela Fonseca
 *
 */
public abstract class GlobalLocalStrategy {

  // # BEGIN ATTRIBUTES #

  /** Height of the adaptive local problem polygon - provided by user. */
  protected double localProblemHeight;

  /** Width of the adaptive local problem polygon - provided by user. */
  protected double localProblemWidth;

  /** Center point of the adaptive local problem - initially provided by user. */
  protected IPoint3d localProblemCenterPoint;

  /** Number of edge divisions for the adaptive local problem mesh refinement. */
  protected int divisionsNumber;

  /**
   * Integer that identifies the type of boundary conditions to be transferred to the adaptive local
   * problem: 3 = Dirichlet, 5 = Cauchy, 0 = none.
   */
  protected int boundaryInformationNumber;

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

  /** Kappa parameter for transfer of boundary conditions from the global model. */
  protected double kappaParameter;

  /** Penalty parameter for transfer of boundary conditions from the global model. */
  protected double penaltyParameter;

  /** SolverType for the local model. */
  protected int localSolverType;

  /** SolverType for the global model. */
  protected int globalSolverType;

  /** Number of Global-Local Cycles. */
  protected int globalLocalCycles;

  /** Global Nodes to be enriched with the Global-Local enrichment function. */
  protected ArrayList<Node> globalEnrichedNodes;

  /** Local Problem Setuper. */
  protected LocalSetuper localSetuper;

  /** Global Problem Setuper. */
  protected GlobalSetuper globalSetuper;

  /** The data manager - link between different models. */
  protected GlobalLocalDataManager globalLocalDataManager;

  // # END ATTRIBUTES #

  /**
   * Default constructor.
   */

  public GlobalLocalStrategy() {

  }

  /**
   * The class constructor.
   * 
   * @param localSetuper LocalProblemSetuper
   * @param globalSetuper GloballProblemSetuper
   * @param globalLocalDataManager Data Manager
   */
  public GlobalLocalStrategy(LocalSetuper localSetuper, GlobalSetuper globalSetuper,
      GlobalLocalDataManager globalLocalDataManager) {
    this.localSetuper = localSetuper;
    this.globalSetuper = globalSetuper;
    this.globalLocalDataManager = globalLocalDataManager;
  }

  // # BEGIN ABSTRACT METHODS #

  /**
   * Triggers the solution of a Global-Local analysis.
   * 
   * @author Gabriela Fonseca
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
   * Returns the Global-Local Data Manager.
   * 
   * @author Gabriela Fonseca
   */
  public abstract GlobalLocalDataManager getGlobalLocalDataManager();

  /**
   * Sets the Global-Local Data Manager.
   * 
   * @author Gabriela Fonseca
   */
  public abstract void setGlobalLocalDataManager(GlobalLocalDataManager gldm);

  /**
   * Returns the LocalProblemSetuper.
   * 
   * @author Gabriela Fonseca
   */
  public abstract LocalSetuper getLocalProblemSetuper();

  /**
   * Returns the GlobalProblemSetuper.
   * 
   * @author Gabriela Fonseca
   */
  public abstract GlobalSetuper getGlobalProblemSetuper();

  // # END ABSTRACT METHODS #

  // # BEGIN GETTERS AND SETTERS #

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

} // end class
