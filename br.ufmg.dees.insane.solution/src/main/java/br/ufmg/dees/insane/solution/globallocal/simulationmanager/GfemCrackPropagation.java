package br.ufmg.dees.insane.solution.globallocal.simulationmanager;

import br.ufmg.dees.insane.analysismodel.GFemAnalysisModel;
import br.ufmg.dees.insane.analysismodel.GFemPlaneStrain;
import br.ufmg.dees.insane.analysismodel.GFemPlaneStress;
import br.ufmg.dees.insane.analysismodel.PlaneStrain;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.assembler.GFemAssembler;
import br.ufmg.dees.insane.assembler.GFemAssemblerSparse;
import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.NewLefmCrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.CrackEnrichmentMode1;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.CrackEnrichmentMode2;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.DiscontinuousEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.GlobalLocalEnrichment;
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
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.linearalgebra.SparseMatrix;
import br.ufmg.dees.insane.util.notifications.OutputEvent;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.ListIterator;

import errorEstimation.SPRErrorEstimator;
import errorEstimation.ZZBDErrorEstimator;

/**
 * This class runs a Global-Local analysis with LEFM crack propagation .
 * <p>
 * In this simulation, both global and local problems are ('physically') linear.
 * <p>
 * The local adaptive model is built on the scope of "solveLocalProblem()"
 * method.
 * <p>
 * *NOTE*: This simulation considers only one adaptive local problem.
 * <p>
 * *NOTE*: Works only for two-dimensional problems.
 * 
 * @author Humberto Monteiro and Gabriela Fonseca
 */
public class GfemCrackPropagation extends GlobalLocalSimulationManager {

  // BEGIN ATTRIBUTES

  /** The current step of crack propagation. */
  private int stepNumber;

  /** Adaptivity lists: */
  private ArrayList<Integer> globalModelDofs = new ArrayList<Integer>();
  private ArrayList<Integer> selectedNodesList = new ArrayList<Integer>();
  private ArrayList<Double> vList = new ArrayList<Double>();
  ArrayList<Double> kI_Adap = new ArrayList<Double>();
  ArrayList<Double> kII_Adap = new ArrayList<Double>();
  ArrayList<Double> exactError_Adap = new ArrayList<Double>();
  ArrayList<Double> estError_Adap = new ArrayList<Double>();
  ArrayList<Double> ratios = new ArrayList<Double>();
  ArrayList<Double> effectivityIndexes = new ArrayList<Double>();
  ArrayList<Double> effectivityIndexesAdap = new ArrayList<Double>();

  ArrayList<Double> exactRelativeErrors = new ArrayList<Double>();
  ArrayList<Double> estimatedRelativeErrors = new ArrayList<Double>();
  ArrayList<Double> goalOrientedErrors = new ArrayList<Double>();
  private int selectedNodesNumber = 0;

  private ZZBDErrorEstimator zz_GlobalProblem;
  private ZZBDErrorEstimator zz_DualGlobalProblem;

  private SPRErrorEstimator spr_GlobalProblem;
  private SPRErrorEstimator spr_DualGlobalProblem;

  ArrayList<Node> currentEnrichedNodes = new ArrayList<Node>();

  private static final DecimalFormat df = new DecimalFormat("0.00");

  ArrayList<IVector> stateVariablesPrimal = new ArrayList<IVector>();
  ArrayList<IVector> errorParamPrimal1 = new ArrayList<IVector>();
  ArrayList<IVector> errorParamPrimal2 = new ArrayList<IVector>();
  ArrayList<IVector> errorParamPrimal3 = new ArrayList<IVector>();
  
  boolean isInitialNotch; /// (ACPB)

  // END ATTRIBUTES

  // # BEGIN METHODS #
  // @Override
  public void execute2() {
    // Setting the crack informations:
    this.setCurrentSecondCrackTip(this.getInitialSecondPoint());
    this.listOfLastPoints.add(this.getInitialSecondPoint());

    this.setCurrentFirstCrackTip(this.getInitialFirstPoint());
    this.listOfFirstPoints.add(this.getInitialFirstPoint());

    // LOOP OVER CRACK PROPAGATION STEPS

    for (int step = 0; step < this.getCrackPropagationSteps(); step++) {

      this.stepNumber = step;
      System.out.println("\n---------------------------------------------");
      System.out.println("---- Crack Propagation Step Number " + (step + 1) + " ----");
      System.out.println("---------------------------------------------");

      if (step == 0) {
    	isInitialNotch = true;  ///ACPB
        this.addInitialNotch();
        isInitialNotch = false; ///ACPB
      }

      if (step > 0) {
        GFemModel globalModel = (GFemModel) this.getGlobalLocalDataManager().getGlobalModel();
        globalModel.getDiscontinuitiesNewLefmCrack().clear();
        for (Element e : globalModel.getElementsList()) {
          ((GFemElement) e).getListOfCracks().clear();
        }

        this.eraseCrackEnrichments();

        this.addAllCracks();
        ((GlobalSetuperGfem) this.globalSetuper).removeDegenerations();
      }
      this.solveGlobalProblem();
      this.calculateGlobalProblemError();

      if (this.isWriteOutputFile()) {
        sendMessage();
      }

      ArrayList<Double> sifs = this.getStressIntensityFactors();

      GFemModel globalModel = (GFemModel) this.getGlobalLocalDataManager().getGlobalModel();
      ArrayList<NewLefmCrackGrowthByGfem> allCracks = globalModel.getDiscontinuitiesNewLefmCrack();

      NewLefmCrackGrowthByGfem lastCrack = allCracks.get(allCracks.size() - 1);

      // Updates the last crack segment:
      lastCrack.update();

      this.addNewCrackPointsSingleCrackTip();

    }

    for (int i = 0; i < this.getStepNumber(); i++) {

      double xF = this.getListOfLastPoints().get(i).getX();

      System.out.println(xF);
    }

    for (int i = 0; i < this.getStepNumber(); i++) {

      double yF = this.getListOfLastPoints().get(i).getY();

      System.out.println(yF);
    }
  }

  public void addInitialNotch() {
    System.out.println("Adding initial notch");
    GFemModel globalModel = (GFemModel) this.getGlobalLocalDataManager().getGlobalModel();

    NewLefmCrackGrowthByGfem firstCrack = new NewLefmCrackGrowthByGfem(this.getInitialFirstPoint(), this.getInitialSecondPoint(), "D0", globalModel, this.getInitialFirstTheta(),
        this.getInitialSecondTheta(), this.getFracModes(), this.getInteractIntegRadiusMultiplier(), this.getSingleOrDoubleCrackTip(), this.getCrackIncrement(), this.isSubdivisionIntegration(),
        this.isGeometricalEnrichment(), this.getEnrichmentRadius(), this.isOnlyODenrichments(), this.isLins2019(), false, this.getLinsMinimal1Edge(), this.isStableCrackEnrichmentsStrategy(), this.isInitialNotch);

    ((GFemModel) globalModel).getDiscontinuitiesNewLefmCrack().add(firstCrack);
    ((GFemModel) globalModel).setDiscontinuityType(NewLefmCrackGrowthByGfem.class.getSimpleName());

    firstCrack.setGlobalModel(this.getGlobalLocalDataManager().getGlobalModel());
    firstCrack.setEvaluationModel(this.getEvaluationModel());
    firstCrack.setLastCrack(true);
    firstCrack.setInitialNotch(true);

    firstCrack.buildNotch();

  }

  /**
   * Erases the additional degreees of freedom for the global nodes enriched
   * with the Global-Local enrichment function.
   * <p>
   * This method must be called before the start of a new Global-Local cycle.
   * 
   * @author Mohammad Malekan - modified by Gabriela Fonseca
   */
  public void eraseCrackEnrichments() {

    GFemModel globalModel = (GFemModel) this.getGlobalLocalDataManager().getGlobalModel();

    for (Node globalNode : globalModel.getNodesList()) {

      ArrayList<EnrichmentType> enrichmentArray = globalNode.getArrayNodeValues(Node.ENRICHMENT_TYPE);

      if (!enrichmentArray.isEmpty()) {

        for (EnrichmentType enrich : enrichmentArray) {

          if (enrich instanceof CrackEnrichmentMode1) {

            int numberOfEnrichTypes = enrichmentArray.size();

            int numberOfNodalDofLabels = globalNode.getNumberOfDegreesOfFreedom();
            DoublePointValues stateVariable = new DoublePointValues();

            if (numberOfEnrichTypes == 1) {

              StringPointValues newDofLabel = new StringPointValues();

              String dof1 = globalNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(0);
              String dof2 = globalNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(1);
              newDofLabel.addPointValue(dof1);
              newDofLabel.addPointValue(dof2);

              globalNode.setNodeValues(Node.DOF_LABELS, newDofLabel);

              BooleanPointValues newRestraints = new BooleanPointValues();
              for (int k = 0; k < numberOfNodalDofLabels - 2; k++) {
                newRestraints.addPointValue(globalNode.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(k));
              }

              globalNode.setNodeValues(Node.RESTRAINTS, newRestraints);

              ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();

              globalNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);

              // 1st dof
              double stateVar = globalNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
              stateVariable.addDoublePointValue(0, stateVar);

              // 2nd dof
              stateVar = globalNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
              stateVariable.addDoublePointValue(1, stateVar);

              globalNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);

            } else {
              StringPointValues newDofLabel = new StringPointValues();

              String dof1 = globalNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(0);
              String dof2 = globalNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(1);
              newDofLabel.addPointValue(dof1);
              newDofLabel.addPointValue(dof2);

              for (int k = 4; k < numberOfNodalDofLabels; k++) {
                // if
                // (!globalNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k).contains("crackEnrModeILastP"))
                // {
                newDofLabel.addPointValue(globalNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k));
              }
              // }
              globalNode.setNodeValues(Node.DOF_LABELS, newDofLabel);

              // 1st dof
              double stateVar = globalNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
              stateVariable.addDoublePointValue(0, stateVar);

              // 2nd dof
              stateVar = globalNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
              stateVariable.addDoublePointValue(1, stateVar);

              for (int k = 2; k < numberOfNodalDofLabels - 2; k++) {
                stateVariable.addDoublePointValue(k, globalNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k));
              }

              globalNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);

              BooleanPointValues newRestraints = new BooleanPointValues();

              for (int k = 0; k < numberOfNodalDofLabels - 2; k++) {
                newRestraints.addPointValue(globalNode.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(k));
              }
              globalNode.setNodeValues(Node.RESTRAINTS, newRestraints);

            }

            ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();
            for (int k = 0; k < numberOfEnrichTypes; k++) {

              if (!enrichmentArray.get(k).getClass().getSimpleName().equals(CrackEnrichmentMode1.class.getSimpleName())) {
                newEnrichmentArray.add(enrichmentArray.get(k));
              }
            }
            globalNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);
          }

          else if (enrich instanceof CrackEnrichmentMode2) {

            int numberOfEnrichTypes = enrichmentArray.size();

            int numberOfNodalDofLabels = globalNode.getNumberOfDegreesOfFreedom();
            DoublePointValues stateVariable = new DoublePointValues();

            if (numberOfEnrichTypes == 1) {

              StringPointValues newDofLabel = new StringPointValues();

              String dof1 = globalNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(0);
              String dof2 = globalNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(1);
              newDofLabel.addPointValue(dof1);
              newDofLabel.addPointValue(dof2);

              globalNode.setNodeValues(Node.DOF_LABELS, newDofLabel);

              BooleanPointValues newRestraints = new BooleanPointValues();
              for (int k = 0; k < numberOfNodalDofLabels - 2; k++) {
                newRestraints.addPointValue(globalNode.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(k));
              }

              globalNode.setNodeValues(Node.RESTRAINTS, newRestraints);

              ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();

              globalNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);

              // 1st dof
              double stateVar = globalNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
              stateVariable.addDoublePointValue(0, stateVar);

              // 2nd dof
              stateVar = globalNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
              stateVariable.addDoublePointValue(1, stateVar);

              globalNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);

            } else {
              StringPointValues newDofLabel = new StringPointValues();

              String dof1 = globalNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(0);
              String dof2 = globalNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(1);
              newDofLabel.addPointValue(dof1);
              newDofLabel.addPointValue(dof2);

              for (int k = 4; k < numberOfNodalDofLabels; k++) {
                // if
                // (!globalNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k).contains("crackEnrModeIILastP"))
                // {
                newDofLabel.addPointValue(globalNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k));
              }
              // }
              globalNode.setNodeValues(Node.DOF_LABELS, newDofLabel);

              // 1st dof
              double stateVar = globalNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
              stateVariable.addDoublePointValue(0, stateVar);

              // 2nd dof
              stateVar = globalNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
              stateVariable.addDoublePointValue(1, stateVar);

              for (int k = 2; k < numberOfNodalDofLabels - 2; k++) {
                stateVariable.addDoublePointValue(k, globalNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k));
              }

              globalNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);

              BooleanPointValues newRestraints = new BooleanPointValues();

              for (int k = 0; k < numberOfNodalDofLabels - 2; k++) {
                newRestraints.addPointValue(globalNode.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(k));
              }
              globalNode.setNodeValues(Node.RESTRAINTS, newRestraints);

            }

            ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();
            ArrayList<EnrichmentType> previousEnrichmentArray = globalNode.getArrayNodeValues(Node.ENRICHMENT_TYPE);

            for (int k = 0; k < previousEnrichmentArray.size(); k++) {

              if (!previousEnrichmentArray.get(k).getClass().getSimpleName().equals(CrackEnrichmentMode2.class.getSimpleName())) {
                newEnrichmentArray.add(enrichmentArray.get(k));
              }
            }
            globalNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);
          } else

          if (enrich instanceof DiscontinuousEnrichment) {

            int numberOfEnrichTypes = enrichmentArray.size();

            int numberOfNodalDofLabels = globalNode.getNumberOfDegreesOfFreedom();
            DoublePointValues stateVariable = new DoublePointValues();

            if (numberOfEnrichTypes == 1) {

              StringPointValues newDofLabel = new StringPointValues();

              String dof1 = globalNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(0);
              String dof2 = globalNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(1);
              newDofLabel.addPointValue(dof1);
              newDofLabel.addPointValue(dof2);

              globalNode.setNodeValues(Node.DOF_LABELS, newDofLabel);

              BooleanPointValues newRestraints = new BooleanPointValues();
              for (int k = 0; k < numberOfNodalDofLabels - 2; k++) {
                newRestraints.addPointValue(globalNode.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(k));
              }

              globalNode.setNodeValues(Node.RESTRAINTS, newRestraints);

              ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();

              globalNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);

              // 1st dof
              double stateVar = globalNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
              stateVariable.addDoublePointValue(0, stateVar);

              // 2nd dof
              stateVar = globalNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
              stateVariable.addDoublePointValue(1, stateVar);

              globalNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);

            } else {
              StringPointValues newDofLabel = new StringPointValues();

              String dof1 = globalNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(0);
              String dof2 = globalNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(1);
              newDofLabel.addPointValue(dof1);
              newDofLabel.addPointValue(dof2);

              for (int k = 4; k < numberOfNodalDofLabels; k++) {
                // if
                // (!globalNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k).equals("discEnr"))
                // {
                newDofLabel.addPointValue(globalNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k));
                // }
              }
              globalNode.setNodeValues(Node.DOF_LABELS, newDofLabel);

              // 1st dof
              double stateVar = globalNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
              stateVariable.addDoublePointValue(0, stateVar);

              // 2nd dof
              stateVar = globalNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
              stateVariable.addDoublePointValue(1, stateVar);

              for (int k = 2; k < numberOfNodalDofLabels - 2; k++) {
                stateVariable.addDoublePointValue(k, globalNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k));
              }

              globalNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);

              BooleanPointValues newRestraints = new BooleanPointValues();

              for (int k = 0; k < numberOfNodalDofLabels - 2; k++) {
                newRestraints.addPointValue(globalNode.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(k));
              }
              globalNode.setNodeValues(Node.RESTRAINTS, newRestraints);

            }

            ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();
            ArrayList<EnrichmentType> previousEnrichmentArray = globalNode.getArrayNodeValues(Node.ENRICHMENT_TYPE);

            for (int k = 0; k < previousEnrichmentArray.size(); k++) {

              if (!previousEnrichmentArray.get(k).getClass().getSimpleName().equals(DiscontinuousEnrichment.class.getSimpleName())) {
                newEnrichmentArray.add(enrichmentArray.get(k));
              }
            }
            globalNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);
          }
        }
      }
    }
  }

  public void addNewCrackPointsSingleCrackTip() {

    GFemModel globalModel = (GFemModel) this.getGlobalLocalDataManager().getGlobalModel();

    ArrayList<NewLefmCrackGrowthByGfem> listOfCracksFromLocalModel = globalModel.getDiscontinuitiesNewLefmCrack();
    int numberOfCracks = listOfCracksFromLocalModel.size();

    // The last crack:
    NewLefmCrackGrowthByGfem lastCrack = listOfCracksFromLocalModel.get(numberOfCracks - 1);

    // Get the initial notch (if step = 0)
    if (this.stepNumber == 0) {

      // listOfFirstPoints.add(lastCrack.getFirstPoint());
      this.listOfFirstAngles.add(lastCrack.getFirstTheta0());

      // listOfLastPoints.add(lastCrack.getLastPoint());
      this.listOfLastAngles.add(lastCrack.getLastTheta0());
    }
    // Get the points for the new crack (next step). It goes from the lastPoint
    // to
    // the nextLastPoint
    // of the current crack segment.

    this.listOfFirstPoints.add(lastCrack.getLastPoint());

    this.listOfFirstAngles.add(lastCrack.getLastTheta0());

    this.listOfLastPoints.add(lastCrack.getNextLastPoint());
    this.listOfLastAngles.add(lastCrack.getNextLastTheta());

    // To build the next local problem:
    this.setCurrentSecondCrackTip(lastCrack.getNextLastPoint());

  }

  public void addAllCracks() {

    ArrayList<NewLefmCrackGrowthByGfem> listOfCracks = new ArrayList<NewLefmCrackGrowthByGfem>();

    for (int i = 0; i < this.getListOfFirstPoints().size(); i++) { // All
                                                                   // the
                                                                   // 4
                                                                   // lists
                                                                   // have
      // the same size!

      String label = "D" + (i + 1);
      System.out.println(label);

      // Creates a new crack:
      NewLefmCrackGrowthByGfem newCrack = new NewLefmCrackGrowthByGfem(this.getListOfFirstPoints().get(i), this.getListOfLastPoints().get(i), label,
          (GFemModel) this.getGlobalLocalDataManager().getGlobalModel(), this.getListOfFirstAngles().get(i), this.getListOfLastAngles().get(i), this.getFracModes(),
          this.getInteractIntegRadiusMultiplier(), 1, this.getCrackIncrement(), this.isSubdivisionIntegration(), this.isGeometricalEnrichment(), this.getEnrichmentRadius(), this.isOnlyODenrichments(),
          this.isLins2019(), false, this.getLinsMinimal1Edge(), this.isStableCrackEnrichmentsStrategy(), this.isInitialNotch);

      // if (i == listOfFirstPoints.size() - 1) {
      // newCrack.setLastCrack(true);
      //
      // }

      // newCrack.buildNotch();

      listOfCracks.add(newCrack);
    }

    // Adds all the cracks to the local model:
    this.addListOfCracks(listOfCracks);

    // ArrayList<NewLefmCrackGrowthByGfem> used for the output file:
    ((GFemModel) this.getGlobalLocalDataManager().getGlobalModel()).setDiscontinuitiesNewLefmCrack(listOfCracks);
  }

  public void addListOfCracks(ArrayList<NewLefmCrackGrowthByGfem> listOfCracks) {

    GFemModel globalModel = (GFemModel) this.getGlobalLocalDataManager().getGlobalModel();

    for (int i = 0; i < listOfCracks.size(); i++) {

      NewLefmCrackGrowthByGfem crack = listOfCracks.get(i);
      ((GFemModel) globalModel).setDiscontinuityType(NewLefmCrackGrowthByGfem.class.getSimpleName());
      crack.setGlobalModel(this.getGlobalLocalDataManager().getGlobalModel());
      crack.setEvaluationModel(this.getEvaluationModel());

      if (i == listOfCracks.size() - 1) {

        crack.setLastCrack(true);
        System.out.println("lastCrack = true");
      }

      crack.buildNotch();
    }

    // this.setUpElmsWithKinks(listOfCracks);
    // this.enrichingNodesElmsWithKink(listOfCracks);
  }

  /**
   * This method runs the GFEM crack propagation.
   * 
   * @author Gabriela Fonseca and Humberto Monteiro
   */
  @Override
  public void execute() {
    // Setting the crack informations:
    this.setCurrentSecondCrackTip(this.getInitialSecondPoint());
    this.listOfLastPoints.add(this.getInitialSecondPoint());

    this.setCurrentFirstCrackTip(this.getInitialFirstPoint());
    this.listOfFirstPoints.add(this.getInitialFirstPoint());

    // LOOP OVER CRACK PROPAGATION STEPS

    for (int step = 0; step < this.getCrackPropagationSteps(); step++) {
      double goalOrientedError1 = 0.0;
      double goalOrientedError2 = 0.0;

      this.stepNumber = step;
      System.out.println("\n---------------------------------------------");
      System.out.println("---- Crack Propagation Step Number " + (step + 1) + " ----");
      System.out.println("---------------------------------------------");

//      if (step < 3) {
//        this.setInteractIntegRadiusMultiplier(3.0);
//      } else {
//        this.setInteractIntegRadiusMultiplier(6.0);
//      }
      if (step == 0) {
//        this.addInitialNotch();
      }

      if (step > 0) {
        GFemModel globalModel = (GFemModel) this.getGlobalLocalDataManager().getGlobalModel();
        globalModel.getDiscontinuitiesNewLefmCrack().clear();
        for (Element e : globalModel.getElementsList()) {
          ((GFemElement) e).getListOfCracks().clear();
        }

        this.eraseCrackEnrichments();

        this.addAllCracks();
        ((GlobalSetuperGfem) this.globalSetuper).removeDegenerations();

        ((GlobalSetuperGfem) this.globalSetuper).updateCrackEnrichments();
        ((GlobalSetuperGfem) this.getGlobalSetuper()).eraseInteractionIntegralElementsDualEnrichedGlobalModel();

      }

      // SOLVING THE PRIMAL PROBLEM:

      this.solveGlobalProblem();
      this.printLatex();
      globalModelDofs.add(((SteadyState) globalSolution).getNgl());

      ArrayList<Double> sifs = this.getStressIntensityFactors();

      System.out.println("KI= " + sifs.get(0));
      System.out.println("KII= " + sifs.get(1));

      this.calculateGlobalProblemError();

      if (this.getMode() == 3) {
        // -------------KI
        this.setkIErrorEstimation(true);
        this.setkIIErrorEstimation(false);

        try {
          this.solveDualProblem();
        } catch (Exception e) {
          e.printStackTrace();
        }

        // GRATSCH AND BATHE TEST:
        this.getSifsGratschBathe();

        // Estimated error:
        this.calculateDualGlobalProblemError();

        this.resetPrimalProblemKeys();
        try {
          goalOrientedError1 = this.calculateGoalOrientedEstimatedError();
          System.out.println("\n\nGOAL ORIENTED (KI)= " + goalOrientedError1);
        } catch (Exception e) {
          e.printStackTrace();
        }

        // -------------KII

        this.setkIErrorEstimation(false);
        this.setkIIErrorEstimation(true);

        try {
          this.solveDualProblem();
        } catch (Exception e) {
          e.printStackTrace();
        }

        // GRATSCH AND BATHE TEST:
        this.getSifsGratschBathe();

        // Estimated error:
        this.calculateDualGlobalProblemError();

        this.resetPrimalProblemKeys();
        try {
          goalOrientedError2 = this.calculateGoalOrientedEstimatedError();
          System.out.println("\n\nGOAL ORIENTED (KII)= " + goalOrientedError2);
        } catch (Exception e) {
          e.printStackTrace();
        }

      }

      if (this.isWriteOutputFile()) {
        sendMessage();
      }
      this.resetPrimalProblemKeys();
      
     

      GFemModel globalModel = (GFemModel) this.getGlobalLocalDataManager().getGlobalModel();
      ArrayList<NewLefmCrackGrowthByGfem> allCracks = globalModel.getDiscontinuitiesNewLefmCrack();

      NewLefmCrackGrowthByGfem lastCrack = allCracks.get(allCracks.size() - 1);

      // Updates the last crack segment:
      lastCrack.update();

      if (this.isCorrectedPropAngle()) {
        double kI = sifs.get(0);
        double kIEstError = goalOrientedError1;

        double kII = sifs.get(1);
        double kIIEstError = goalOrientedError2;

        double correctedkI = kI + kIEstError;
        double correctedkII = kII + kIIEstError;

        double correctedTheta = this.getCorrectedPropagationAngle(correctedkI, correctedkII, lastCrack);

        lastCrack.setNextLastTheta(correctedTheta);

        IPoint3d correctedNextLastPoint = new IPoint3d(lastCrack.getLastPoint().getX() + this.getCrackIncrement() * Math.cos(correctedTheta),
            lastCrack.getLastPoint().getY() + this.getCrackIncrement() * Math.sin(correctedTheta), 0);

        System.out.println("CORRECTED theta: " + Math.toDegrees(correctedTheta));
        System.out.println("CORRECTED New secondPoint: (" + correctedNextLastPoint.getX() + ", " + correctedNextLastPoint.getY() + ")");

        lastCrack.setNextLastPoint(correctedNextLastPoint);

      }

      this.addNewCrackPointsSingleCrackTip();

    }
    for (int i = 0; i < this.getStepNumber(); i++) {

      double xF = this.getListOfLastPoints().get(i).getX();

      System.out.println(xF);
    }

    for (int i = 0; i < this.getStepNumber(); i++) {

      double yF = this.getListOfLastPoints().get(i).getY();

      System.out.println(yF);
    }

  }

  public void printResults() {

    GFemModel globalModel = (GFemModel) this.globalLocalDataManager.getGlobalModel();
    // Printing the results:
    double k = 0;
    if (this.iskIErrorEstimation()) {
      k = globalModel.getkI();
    } else {
      k = globalModel.getkII();
    }

    double kError = (Math.sqrt(2.0 * Math.PI) - k) / Math.sqrt(2.0 * Math.PI);
    double qEK = (Math.sqrt(2.0 * Math.PI) - k);

    double relativeExactError = 0.0;

    if (this.isLins2019()) {

      relativeExactError = this.exactRelativeErrors.get(exactRelativeErrors.size() - 1);

    }

    double thetaGlobal = 0.0;

    if (this.isLins2019()) {
      thetaGlobal = this.effectivityIndexes.get(effectivityIndexes.size() - 1);
    }

    double relativeEstimatedError = this.estimatedRelativeErrors.get(estimatedRelativeErrors.size() - 1);
    double goalOrientedError = this.goalOrientedErrors.get(goalOrientedErrors.size() - 1);

    if (this.isLins2019()) {
      System.out.println(k + " " + qEK + " " + kError + " " + relativeExactError + " " + relativeEstimatedError + " " + thetaGlobal + " " + goalOrientedError);

    }
    if (this.isCisalhamento()) {
      // Tra��o:

      double goalOrientedK = 0.0;
      double qE = 0.0;
      double kerror = 0.0;

      if (this.iskIErrorEstimation()) {
        // qE = 34.0 - k;
        // kerror = qE / 34.0;
      } else {

        // qE = 4.55 - k;
        // kerror = qE / 4.55;
      }

      System.out.println(relativeEstimatedError + " " + k + " " + qE + " " + kerror + " " + goalOrientedError);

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

  /**
   * Calculates K using the equation of Gratsch and Bathe.
   */
  public void getSifsGratschBathe() {

    // GRATSCH AND BATHE TEST:

    Model dualGlobalModel = this.getGlobalLocalDataManager().getGlobalModel();
    double kI = 0.0;
    for (Element dualGlobalElement : dualGlobalModel.getElementsList()) {
      ArrayList<Element> localElements = (ArrayList<Element>) ((GFemElement) dualGlobalElement).getElementValues(GFemElement.LOCAL_ELEMENTS);
      for (Element localElement : localElements) {
        localElement.setElementValues("Teste", true);
        IVector k = localElement.getE();
        double kIElement = k.getElement(0);
        kI += kIElement;
      }

    }

    System.out.println(" K (Gratsh e Bathe) =" + kI);

    for (Element dualGlobalElement : dualGlobalModel.getElementsList()) {

      ArrayList<Element> localElements = (ArrayList<Element>) ((GFemElement) dualGlobalElement).getElementValues(GFemElement.LOCAL_ELEMENTS);
      for (Element localElement : localElements) {
        localElement.setElementValues("Teste", false);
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

    System.out.println("\nSolving Global Problem");

    if (this.globalSolverType == 201) {
      this.setGlobalAssembler(new GFemAssemblerSparse());
    }

    else {
      this.setGlobalAssembler(new GFemAssembler());
    }

    this.setUpGlobalProblem();

    Model globalModel = globalLocalDataManager.getGlobalModel();

    globalAssembler.setModel(globalModel);

    globalSolution.setAssembler(globalAssembler);
    globalSolution.setLoadCombination(globalModel.getLoadCombination("LoadCombination1"));

    globalSolution.setSolverType(this.getGlobalSolverType());

    if (this.isImposeAsymptoticSolution()) {
      ((SteadyState) globalSolution).getSel().setAsymptoticProblem(true);
    }

    // ERROR ESTIMATION:
    ((GFemModel) globalModel).setEnergyNormErrorEstimation(true);

    if (this.isImposeAsymptoticSolution()) {
      ((GFemModel) globalModel).setAsymptoticProblem(true);
    }

    try {

      globalSolution.execute();

      // this.calculateGlobalProblemErrorSPR();

    } catch (Exception e) {
      e.printStackTrace();
    }
    if (this.isWriteOutputFile()) {
      globalSolution.update(globalSolution, OutputEvent.CURRENT_SOLUTION);
    }

  }

  public void solveDualProblem() {
    System.out.println("\n------------------------ Solving the Dual Problem ------------------------");

    ((GlobalSetuperGfem) this.globalSetuper).setUpDualGlobalProblem();

    IMatrix cuu = ((SteadyState) this.globalSolution).getCuu();

    IVector dualEp = this.globalAssembler.getEp();

    LinearEquationSystems sel = new LinearEquationSystems();
    sel.setBVector(dualEp);
    sel.setAMatrix(cuu);

    double[] w = new double[dualEp.getSize()];

    w = ((SparseMatrix) cuu).babuskaSparseSolver(dualEp.getVector(), w);
    sel.setXVector(new IVector(w));

    // Storing the nodal parameters of the recovered solution:
    this.setXdualProblem(sel.getXVector());

  }

  /**
   * Sets the state variabels of the dual problem.
   * 
   * @author Gabriela Fonseca
   * @param x a vector with the state variables
   */
  public void setXdualProblem(IVector x) {

    Node node;

    ListIterator<Node> nodes = this.getGlobalLocalDataManager().getGlobalModel().getNodesList().listIterator();

    while (nodes.hasNext()) {

      node = nodes.next();

      ArrayList<Double> tempStateVariable = new ArrayList<Double>();
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
          tempStateVariable.add(x.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1));
        } else if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) < 0) {
          tempStateVariable.add(0.0);
        }

      }

      node.getNodeValues(Node.DUAL_PROBLEM_STATE_VARIABLES).setPointValueAsDouble(tempStateVariable);

    }
  }

  @Override
  public void setUpGlobalProblem() {
    globalSetuper.setUpGlobalProblem();

    manageGlobalListening();
  }

  public void setUpDualGlobalProblem() {
    ((GlobalSetuperGfem) globalSetuper).setUpDualGlobalProblem();

    // Por enquanto, seta true em todos os elementos globais. Para evitar de
    // procurar quais elementos estão no contorno.
    if (this.isImposeAsymptoticSolution()) {

    }

  }

  /**
   * This method calculates the error in the global problem using the ZZ-BD
   * error estimator.
   */
  public void calculateGlobalProblemError() {

    GFemModel globalModel = (GFemModel) globalLocalDataManager.getGlobalModel();
    // globalModel.setEnergyNormErrorEstimation(true);

    this.zz_GlobalProblem = new ZZBDErrorEstimator((GFemModel) globalModel, 201);

    if (this.isLins2019()) {
      this.zz_GlobalProblem.setAsymptoticProblem(true);
    }

    try {

      this.zz_GlobalProblem.calculateError();

      this.estimatedRelativeErrors.add(this.zz_GlobalProblem.getRelativeEstimatedError());

      if (this.isLins2019()) {

        this.exactRelativeErrors.add(this.zz_GlobalProblem.getRelativeExactError());
        this.effectivityIndexes.add(this.zz_GlobalProblem.getEffectivityIndex());
      }

    } catch (Exception e) {
      e.printStackTrace();
    }

  }

  public void calculateGlobalProblemErrorSPR() {

    GFemModel globalModel = (GFemModel) globalLocalDataManager.getGlobalModel();
    globalModel.setEnergyNormErrorEstimation(true);

    this.spr_GlobalProblem = new SPRErrorEstimator((GFemModel) globalModel, 1);

    if (this.isLins2019()) {
      this.spr_GlobalProblem.setAsymptoticProblem(true);
    }

    try {

      this.spr_GlobalProblem.calculateError();

      this.estimatedRelativeErrors.add(this.spr_GlobalProblem.getRelativeEstimatedError());

      if (this.isLins2019()) {

        this.exactRelativeErrors.add(this.spr_GlobalProblem.getRelativeExactError());
        this.effectivityIndexes.add(this.spr_GlobalProblem.getEffectivityIndex());
      }
    } catch (Exception e) {
      e.printStackTrace();
    }

  }

  /**
   * This method calculates the error in the dual global problem using the ZZ-BD
   * error estimator.
   */
  public void calculateDualGlobalProblemError() {

    this.zz_GlobalProblem.setDualProblem(true);
    try {
      this.zz_GlobalProblem.calculateError();
    } catch (Exception e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
    }

  }

  /**
   * This method calculates the error in the dual global problem using the ZZ-BD
   * error estimator.
   */
  public void calculateDualGlobalProblemErrorSPR() {

    GFemModel globalModel = (GFemModel) globalLocalDataManager.getGlobalModel();

    this.spr_DualGlobalProblem = new SPRErrorEstimator((GFemModel) globalModel, 201);
    this.spr_DualGlobalProblem.setDualProblem(true);

    if (this.isLins2019()) {
      this.spr_DualGlobalProblem.setAsymptoticProblem(true);
    }

    try {

      this.spr_DualGlobalProblem.calculateError();

    } catch (Exception e) {
      e.printStackTrace();
    }

  }

  /**
   * This method calculates the goal oriented (stress intensity factors)error in
   * the global problem using the ZZ-BD error estimator.
   * 
   * @author Gabriela Fonseca
   */
  public double calculateGoalOrientedEstimatedError() throws Exception {

    double globalError = 0.0;

    Model globalModel = this.getGlobalLocalDataManager().getGlobalModel();

    // Model dualGlobalModel =
    // this.getGlobalLocalDataManager().getDualGlobalModel();

    int numberOfElements = globalModel.getElementsList().size();

    // Loop over the elements:
    for (int i = 0; i < numberOfElements; i++) {
      Element element = globalModel.getElementsList().get(i);
      // System.out.println(element.getLabel());

      double elementError = 0.0;

      GFemAnalysisModel analysisModel = (GFemAnalysisModel) element.getAnalysisModel();

      IMatrix cN = element.getLocalCartesianNodalCoordsMatrix();

      // Tirei o loop nos elementos filhos. N�o vai funcionar a QoI, nesse
      // formato, no global enriquecido:

      ListIterator<Degeneration> gns = element.getDegenerations().listIterator();

      while (gns.hasNext()) { // Loop over the integration points

        Degeneration degeneration = gns.next();

        // Natural coordinates in localCloudElement:
        double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();

        // Cartesian coordinates:
        IVector cartesianCoords = element.getCartesianPointCoords(naturalCoords);

        // 1) Getting the GFEM stresses:
        // The local element must call this method, with its natural
        // coordinates.

        element.setElementValues(GFemElement.DUAL_MODEL_ELEMENT, false);
        IVector stresses = element.getPointDualInternalVariables(naturalCoords);

        element.setElementValues(GFemElement.DUAL_MODEL_ELEMENT, true);
        IVector dualStresses = element.getPointDualInternalVariables(naturalCoords);

        // 2) Getting the recovered stresses:

        element.setElementValues(GFemElement.DUAL_MODEL_ELEMENT, false);
        IVector recoveredStresses = null;
        IVector dualRecoveredStresses = null;

        this.zz_GlobalProblem.setDualProblem(false);
        element.setElementValues(GFemElement.DUAL_MODEL_ELEMENT, false);
        recoveredStresses = this.zz_GlobalProblem.getRecoveredStressesAtGaussPoint((GFemElement) element, naturalCoords, cartesianCoords);

        this.zz_GlobalProblem.setDualProblem(true);
        element.setElementValues(GFemElement.DUAL_MODEL_ELEMENT, true);
        dualRecoveredStresses = this.zz_GlobalProblem.getRecoveredStressesAtGaussPoint((GFemElement) element, naturalCoords, cartesianCoords);
        // 3) Subtracting Sigma* - Sigma

        IVector diff = recoveredStresses.sub2(stresses);
        IVector dualDiff = dualRecoveredStresses.sub2(dualStresses);

        // 3) Getting the C matrix (Compliance matrix: {strains} = [C]
        // {Stresses})
        IMatrix C = null;

        if (analysisModel instanceof GFemPlaneStress) {
          PlaneStress auxAnalysisModel = new PlaneStress();

          C = auxAnalysisModel.getCompliance(degeneration.getMaterial().getPs());

        } else if (analysisModel instanceof GFemPlaneStrain) {

          PlaneStrain auxAnalysisModel = new PlaneStrain();

          C = auxAnalysisModel.getCompliance(degeneration.getMaterial().getPs());

        }

        // 4) Multiplying by C:

        IVector cxDualDiff = C.mul(dualDiff);

        // Computing the error in energy norm:

        double tempError = IVector.mul(diff, cxDualDiff);

        // Getting the integration factors

        double integrationFactor = analysisModel.getIntegrationFactor(null, cN, degeneration.getGeometricProperties());
        double weight = degeneration.getRepresentation().getWeight();
        double jac = analysisModel.getJacobianTransformation(element.getShape().getOriginalShape().getDerivedShapeFunction(naturalCoords, element.getLocalCartesianNodalCoordsMatrix()),
            element.getLocalCartesianNodalCoordsMatrix());
        if (element.isRedefined()) {
          jac = 1.0;
        }
        double coeff = element.getElmCoefficient();

        tempError = tempError * weight * jac * integrationFactor * coeff;

        elementError += tempError;

      } // End of loop over the integration points

      // Saving the square root of the element error:

      element.setElementValues(GFemElement.GOAL_ORIENTED_ERROR_KI, Math.sqrt(Math.abs(elementError)));

      DoublePointValues aux = new DoublePointValues();

      aux.addDoublePointValue(0, Math.sqrt(Math.abs(elementError)));

      for (ElementNode n : element.getIncidence()) {
        n.setElementNodeValues(ElementNode.GOAL_ORIENTED_ERROR, aux);
      }

      globalError += elementError;

    } // End of loop over the elements

    // Para o arquivo de saída:
    ((GFemModel) globalModel).setDualProblem(true);

    this.goalOrientedErrors.add(globalError);
    return globalError;

  }

  /**
   * Resets the keys to solve the primal problem again.
   */
  public void resetPrimalProblemKeys() {
    ((GFemModel) this.getGlobalLocalDataManager().getGlobalModel()).setDualProblem(false);
    Model globalModel = this.getGlobalLocalDataManager().getGlobalModel();
    for (Element e : globalModel.getElementsList()) {
      ((GFemElement) e).setElementValues(GFemElement.DUAL_MODEL_ELEMENT, false);
    }
  }

  /**
   * This method calculates the goal oriented (stress intensity factors)error in
   * the global problem using the ZZ-BD error estimator.
   * 
   * @author Gabriela Fonseca
   */

  /**
   * This method triggers adaptivity procedure in the local problem based on the
   * estimated error in the energy norm.
   * 
   * @author Gabriela Fonseca
   */
  public void globalProblemAdaptivity() {

    System.out.println("\n\n ************** STARTING THE ADAPTIVE PROCEDURE **************");

    // Setting the initial polynomial order (in case of p1 in the input file)
    this.setInitialPolyOrder();

    // Creating the polynomial enrichments:
    ((GlobalSetuperGfem) this.globalSetuper).createPolynomialEnrichments();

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

        // Cleaning some variables from the previous iteration:
        if (this.isOneLayerEnrichment()) {
          this.selectedNodesNumber = 0;
          for (Node n : this.getGlobalLocalDataManager().getGlobalModel().getNodesList()) {
            n.setEnrichedCurrentIteration(false);
          }

          this.currentEnrichedNodes.clear();
        }

        // Searching for nodes to be enriched, with the initial value of v:
        ArrayList<Node> selectedClouds = this.selectLargerErrorVertices();

        // Checking the polynomial order and removing the nodes with p =
        // p_max:
        ArrayList<Node> selectedCloudsChecked = this.checkPolyOrder(selectedClouds);
        // ----------------------------------------------------
        ArrayList<Vertex> boundaryNodes = this.globalLocalDataManager.getModelBoundaryVertices(this.getGlobalLocalDataManager().getGlobalModel());
        ArrayList<Node> newselectedCloudsChecked = new ArrayList<Node>();

        for (Node n : selectedCloudsChecked) {
          int cont = 0;
          IPoint3d nodeCoords = n.getPoint();

          for (Vertex v : boundaryNodes) {
            IPoint3d vertexCoords = v.getCoords();

            if (nodeCoords.isTheSame(vertexCoords)) {
              cont++;
              break;
            }
          }

          if (cont == 0) {
            newselectedCloudsChecked.add(n);
          }
        }

        selectedCloudsChecked = newselectedCloudsChecked;
        // ----------------------------------------------------

        // Printing the clouds:
        System.out.println("\nSelected clouds - largest errors:");
        for (Node n : selectedCloudsChecked) {
          System.out.println(n.getLabel());
        }

        // No clouds selected:
        if (selectedCloudsChecked.isEmpty()) {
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
            ArrayList<Node> selectedClouds2 = this.selectLargerErrorVertices();
            System.out.println("Selecting new Nodes....");

            // Checking the polynomial order and removing the nodes with p =
            // p_max:
            ArrayList<Node> selectedCloudsChecked2 = this.checkPolyOrder(selectedClouds2);
            // ----------------------------------------------------
            ArrayList<Node> newselectedCloudsChecked2 = new ArrayList<Node>();

            for (Node n : selectedCloudsChecked2) {
              int cont2 = 0;
              IPoint3d nodeCoords = n.getPoint();

              for (Vertex v : boundaryNodes) {
                IPoint3d vertexCoords = v.getCoords();

                if (nodeCoords.isTheSame(vertexCoords)) {
                  cont2++;
                  break;
                }
              }

              if (cont2 == 0) {
                newselectedCloudsChecked2.add(n);
              }
            }

            selectedCloudsChecked2 = newselectedCloudsChecked2;
            // ----------------------------------------------------

            // Updating the nodes list:
            selectedCloudsChecked = selectedCloudsChecked2;

            // If all nodes have p = p_max:
            if (selectedCloudsChecked.isEmpty()) {
              stopPolyOrder = true;
            }

            System.out.println("\nSelected clouds - largest errors:");
            for (Node n : selectedCloudsChecked) {
              System.out.println(n.getLabel());
            }

            // continues until the nodes list is not empty.
          } while (stopPolyOrder);

        }

        System.out.println("\nEnriching nodes with the following polynomial order:");

        // L = 1:
        if (this.isOneLayerEnrichment() || this.isTwoLayersEnrichment()) {

          if (this.isMinOrder()) {
            this.enrichingCloudNodesMinimumOrder(selectedCloudsChecked);

          } else if (this.isMaxOrder()) {
            this.enrichingCloudNodesMaximumOrder(selectedCloudsChecked);
          }

          else if (this.isMixedOrder()) {

            if (this.isTwoLayersEnrichment()) {
              this.enrichingCloudNodesTwoLayersMixedOrder(selectedCloudsChecked);
            } else {
              this.enrichingCloudNodesMixedOrder(selectedCloudsChecked);
            }

          }
          this.selectedNodesList.add(this.selectedNodesNumber);

        }

        // L =0:
        else {

          ArrayList<Node> newselectedCloudsChecked3 = new ArrayList<Node>();

          for (int k = 0; k < selectedCloudsChecked.size(); k++) {
            int cont3 = 0;
            Node n = selectedCloudsChecked.get(k);
            IPoint3d nodeCoords = n.getPoint();

            for (Vertex v : boundaryNodes) {
              IPoint3d vertexCoords = v.getCoords();

              if (nodeCoords.isTheSame(vertexCoords)) {
                cont3++;
                break;
              }
            }

            if (cont3 == 0) {
              newselectedCloudsChecked3.add(n);
            }
          }
          this.enrichWithPolynomials(newselectedCloudsChecked3);
        }

        // Preparing the model:
        ((GlobalSetuperGfem) globalSetuper).setUpGlobalProblemAdaptivity();
        // -------------------------------------------------------------------
        this.solveGlobalProblem();
        ArrayList<Double> sifs = this.getStressIntensityFactors();

        System.out.println("KI= " + sifs.get(0));
        System.out.println("KII= " + sifs.get(1));

        if (this.isSprEstimator()) {
          this.calculateGlobalProblemErrorSPR();
        } else {
          // Chamar sempre que resolver o primal pela segunda vez:
          this.zz_GlobalProblem.clearErrorDOFS();
          this.calculateGlobalProblemError();
        }

        // this.printLatex(1);

        // SOLVING THE DUAL PROBLEM:
        try {
          this.solveDualProblem();
        } catch (Exception e) {
          e.printStackTrace();
        }

        this.getSifsGratschBathe();

        if (this.isSprEstimator()) {
          this.getStressIntensityFactors();
          this.calculateDualGlobalProblemErrorSPR();
        }

        else {
          // Chamar sempre que resolver o dual pela segunda vez:
          this.zz_DualGlobalProblem.clearErrorDOFS();
          this.calculateDualGlobalProblemError();
        }

        this.resetPrimalProblemKeys();

        // CALCULATING THE GOAL ORIENTED ERROR:
        double goalOrientedError = 0.0;
        try {

          goalOrientedError = this.calculateGoalOrientedEstimatedError();
          System.out.println("\n ZZ-BD:");
          System.out.println("GOAL ORIENTED (ZZ-BD) = " + goalOrientedError);
        } catch (Exception e) {
          e.printStackTrace();
        }

        this.printResults();

        if (this.isWriteOutputFile()) {
          sendMessage();
        }

        this.resetPrimalProblemKeys();

        // -------------------------------------------------------------------
        // Storing the results of the current iteration:
        this.settingIterationResults();

        // Checking the global error again:
        stopGlobalError = this.checkGlobalError();

        if (this.isOneLayerEnrichment() || this.isTwoLayersEnrichment()) {
          // Ao final da itera��o, atualizar o grau de cada n�:
          for (Node n : this.getGlobalLocalDataManager().getGlobalModel().getNodesList()) {

            if (n.getPolyOrderCurrentIteration() != 0) {
              n.setPolynomialOrder(n.getPolyOrderCurrentIteration());
            }

          }
        }

        if (this.isLatexFigures()) {
          this.printLatex(iter);
        }

        // repeat until the global error is achieved or the last iteration is
        // performed.
      } while (!stopGlobalError && iter < iterMax);

      // Printing all the results:
      this.printAdaptivityResults();

    }

  }

  public void globalProblemAdaptivityFirstCrack() {

    System.out.println("\n\n ************** STARTING THE ADAPTIVE PROCEDURE **************");

    // Setting the initial polynomial order (in case of p1 in the input file)
    this.setInitialPolyOrder();

    // Creating the polynomial enrichments:
    ((GlobalSetuperGfem) this.globalSetuper).createPolynomialEnrichments();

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

        if (this.isOneLayerEnrichment()) {
          this.selectedNodesNumber = 0;
          for (Node n : this.getGlobalLocalDataManager().getGlobalModel().getNodesList()) {
            n.setEnrichedCurrentIteration(false);
          }
        }

        // Searching for nodes to be enriched, with the initial value of v:
        ArrayList<Node> selectedClouds = this.selectLargerErrorVertices();

        // Checking the polynomial order and removing the nodes with p =
        // p_max:
        ArrayList<Node> selectedCloudsChecked = new ArrayList<Node>();

        if (iter != 1) {
          selectedCloudsChecked = this.checkPolyOrder(selectedClouds);
        } else {

          selectedCloudsChecked = selectedClouds;
        }

        // Printing the clouds:
        System.out.println("\nSelected clouds - largest errors:");
        for (Node n : selectedCloudsChecked) {
          System.out.println(n.getLabel());
        }

        // No clouds selected:
        if (selectedCloudsChecked.isEmpty()) {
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
            ArrayList<Node> selectedClouds2 = this.selectLargerErrorVertices();
            System.out.println("Selecting new Nodes....");

            // Checking the polynomial order and removing the nodes with p =
            // p_max:

            ArrayList<Node> selectedCloudsChecked2 = new ArrayList<Node>();

            if (iter != 1) {

              selectedCloudsChecked2 = this.checkPolyOrder(selectedClouds2);
            } else {

              selectedCloudsChecked2 = selectedClouds2;
            }

            // Updating the nodes list:
            selectedCloudsChecked = selectedCloudsChecked2;

            // If all nodes have p = p_max:
            if (selectedCloudsChecked.isEmpty()) {
              stopPolyOrder = true;
            }

            System.out.println("\nSelected clouds - largest errors:");
            for (Node n : selectedCloudsChecked) {
              System.out.println(n.getLabel());
            }

            // continues until the nodes list is not empty.
          } while (stopPolyOrder);

        }

        if (iter == 1) {
          if (this.isOneLayerEnrichment()) {
            ArrayList<Node> newNodeslist = this.addAditionalLayer(selectedCloudsChecked);
            newNodeslist = this.checkCrackFunctionsEnrichment(newNodeslist);
            this.enrichWithCrackFunctions(newNodeslist);
            // }
            // else {
            // selectedCloudsChecked =
            // this.checkCrackFunctionsEnrichment(selectedCloudsChecked);
            // this.enrichWithCrackFunctions(selectedCloudsChecked);
          }

        } else {

          // i > 1: Poly enrichments:

          System.out.println("\nEnriching nodes with the following polynomial order:");

          // L = 1:
          if (this.isOneLayerEnrichment()) {

            if (this.isMinOrder()) {
              this.enrichingCloudNodesMinimumOrder(selectedCloudsChecked);

            } else if (this.isMaxOrder()) {
              this.enrichingCloudNodesMaximumOrder(selectedCloudsChecked);
            }
            this.selectedNodesList.add(this.selectedNodesNumber);

          }

          // L =0:
          else {
            this.enrichWithPolynomials(selectedCloudsChecked);
          }
        }
        // Preparing the model:
        ((GlobalSetuperGfem) globalSetuper).setUpGlobalProblemAdaptivity();

        this.solveGlobalProblem();
        ArrayList<Double> sifs = this.getStressIntensityFactors();

        System.out.println("KI= " + sifs.get(0));
        System.out.println("KII= " + sifs.get(1));

        // Chamar sempre que resolver o primal pela segunda vez:
        this.zz_GlobalProblem.clearErrorDOFS();
        if (this.isSprEstimator()) {
          this.calculateGlobalProblemErrorSPR();
        } else {
          this.calculateGlobalProblemError();
        }

        // this.printLatex(1);

        // SOLVING THE DUAL PROBLEM:
        try {
          this.solveDualProblem();
        } catch (Exception e) {
          e.printStackTrace();
        }

        this.getSifsGratschBathe();

        // Chamar sempre que resolver o dual pela segunda vez:
        this.zz_DualGlobalProblem.clearErrorDOFS();

        if (this.isSprEstimator()) {
          this.calculateDualGlobalProblemErrorSPR();
        } else {
          this.calculateDualGlobalProblemError();
        }

        this.resetPrimalProblemKeys();

        // CALCULATING THE GOAL ORIENTED ERROR:
        double goalOrientedError = 0.0;
        try {

          if (this.isSprEstimator()) {
            // goalOrientedError =
            // this.calculateGoalOrientedEstimatedErrorSPR();
            // System.out.println("\n SPR:");
            // System.out.println("GOAL ORIENTED (SPR) = " + goalOrientedError);

          } else {
            goalOrientedError = this.calculateGoalOrientedEstimatedError();
            System.out.println("\n ZZ-BD:");
            System.out.println("GOAL ORIENTED (ZZ-BD) = " + goalOrientedError);
          }
        } catch (Exception e) {
          e.printStackTrace();
        }

        this.printResults();

        if (this.isWriteOutputFile()) {
          sendMessage();
        }

        this.resetPrimalProblemKeys();

        // -------------------------------------------------------------------
        // Storing the results of the current iteration:
        this.settingIterationResults();

        // Checking the global error again:
        stopGlobalError = this.checkGlobalError();

        if (this.isOneLayerEnrichment()) {
          // Ao final da itera��o, atualizar o grau de cada n�:
          for (Node n : this.getGlobalLocalDataManager().getGlobalModel().getNodesList()) {

            if (n.getPolyOrderCurrentIteration() != 0) {
              n.setPolynomialOrder(n.getPolyOrderCurrentIteration());
            }

          }
        }

        if (this.isLatexFigures()) {
          this.printLatex(iter);
        }

        // repeat until the global error is achieved or the last iteration is
        // performed.
      } while (!stopGlobalError && iter < iterMax);

      // Printing all the results:
      this.printAdaptivityResults();

    }

  }

  /**
   * This method triggers adaptivity procedure in the local problem based on the
   * estimated error in the energy norm.
   * 
   * @author Gabriela Fonseca
   */
  public void globalProblemAdaptivityCrackPoly() {

    System.out.println("\n\n ************** STARTING THE ADAPTIVE PROCEDURE **************");

    // Setting the initial polynomial order (in case of p1 in the input file)
    this.setInitialPolyOrder();

    // Creating the polynomial enrichments:
    ((GlobalSetuperGfem) this.globalSetuper).createPolynomialEnrichments();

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
        ArrayList<Node> selectedClouds = this.selectLargerErrorVertices();

        // Checking the polynomial order and removing the nodes with p =
        // p_max:
        ArrayList<Node> selectedCloudsChecked = this.checkPolyOrderCrackPoly(selectedClouds);

        // Printing the clouds:
        System.out.println("\nSelected clouds - largest errors:");
        for (Node n : selectedCloudsChecked) {
          System.out.println(n.getLabel());
        }

        // No clouds selected:
        if (selectedCloudsChecked.isEmpty()) {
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
            ArrayList<Node> selectedClouds2 = this.selectLargerErrorVertices();
            System.out.println("Selecting new Nodes....");

            // Checking the polynomial order and removing the nodes with p =
            // p_max:
            ArrayList<Node> selectedCloudsChecked2 = this.checkPolyOrderCrackPoly(selectedClouds2);

            // Updating the nodes list:
            selectedCloudsChecked = selectedCloudsChecked2;

            // If all nodes have p = p_max:
            if (selectedCloudsChecked.isEmpty()) {
              stopPolyOrder = true;
            }

            System.out.println("\nSelected clouds - largest errors:");
            for (Node n : selectedCloudsChecked) {
              System.out.println(n.getLabel());
            }

            // continues until the nodes list is not empty.
          } while (stopPolyOrder);

        }

        System.out.println("\nEnriching nodes with the following polynomial order:");

        this.enrichWithPolynomialsCrack(selectedCloudsChecked);

        // Preparing the model:
        ((GlobalSetuperGfem) globalSetuper).setUpGlobalProblemAdaptivity();

        // Solving the local model:
        this.solveGlobalProblem();

        if (this.isWriteOutputFile()) {
          sendMessage();
        }

        // Printing the SIFs:
        ArrayList<Double> sifs = this.getStressIntensityFactors();
        System.out.println("\nkI = " + sifs.get(0));
        kI_Adap.add(sifs.get(0));
        System.out.println("kII = " + sifs.get(1));
        kII_Adap.add(sifs.get(1));
        if (this.isWriteOutputFile()) {
          sendMessage();
        }
        // Storing the results of the current iteration:
        this.settingIterationResults();

        // Checking the global error again:
        stopGlobalError = this.checkGlobalError();

        // repeat until the global error is achieved or the last iteration is
        // performed.
      } while (!stopGlobalError && iter < iterMax);

      // Printing all the results:
      this.printAdaptivityResults();

    }

  }

  /**
   * Returns the SIFs of the last crack segment of the local model.
   * 
   * @author Gabriela Fonseca
   * @return ArrayList(Double)The first term is kI and the second is kII
   */
  public ArrayList<Double> getStressIntensityFactors() {

    ArrayList<Double> sifs = new ArrayList<Double>();

    GFemModel globalModel = (GFemModel) this.getGlobalLocalDataManager().getGlobalModel();
    ArrayList<NewLefmCrackGrowthByGfem> allCracks = globalModel.getDiscontinuitiesNewLefmCrack();

    NewLefmCrackGrowthByGfem lastCrack = allCracks.get(allCracks.size() - 1);

    if (((GFemModel) globalModel).isDualProblem()) {
      lastCrack.setIntegralRadiusMultiplier(2.0);
    }
    lastCrack.calculateStressIntensityFactors();

    // For simplicity, the sifs of the second crack tip will be used for the
    // convergence analysis
    // (even for double crack tip):
    sifs = lastCrack.getSifsSecondCrackTip();

    // Used in the SPR error estimator:
    if (!globalModel.isDualProblem()) {
      globalModel.setkI(sifs.get(0));
      globalModel.setkII(sifs.get(1));

      this.kI_Adap.add(sifs.get(0));
      this.kII_Adap.add(sifs.get(1));

    } else {
      globalModel.setDualkI(sifs.get(0));
      globalModel.setDualkII(sifs.get(1));

    }

    return sifs;
  }

  /**
   * Returns the SIFs of the last crack segment of the local model.
   * 
   * @author Gabriela Fonseca
   * @return ArrayList(Double)The first term is kI and the second is kII
   */

  /**
   * This method checks whether global error tolerance has been achieved. Used
   * in the local problem adaptivity procedure.
   * 
   * @author Gabriela Fonseca
   */
  public boolean checkGlobalError() {
    System.out.println("\n ------ Checking the global error ---------- ");

    boolean stop = false;

    double globalError = 0.0;
    if (this.isSprEstimator()) {
      globalError = this.spr_GlobalProblem.getGlobalEstError();
    } else {
      globalError = this.zz_GlobalProblem.getGlobalEstError();
    }

    System.out.println("Global error = " + globalError);

    double solutionNorm = 0.0;
    try {

      if (this.isSprEstimator()) {
        solutionNorm = this.spr_GlobalProblem.getAproxSolutionEnergyNorm(this.getGlobalLocalDataManager().getGlobalModel().getElementsList());
      } else {
        solutionNorm = this.zz_GlobalProblem.getAproxSolutionEnergyNorm(this.getGlobalLocalDataManager().getGlobalModel().getElementsList());
      }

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
  public ArrayList<Node> selectLargerErrorVertices() {

    // The maximum cloud error:
    double maxCloudError = 0.0;

    if (this.isSprEstimator()) {
      // if (this.isGoalOrientedAdaptivity()) {
      // maxCloudError =
      // ((GlobalSetuperGfem)this.globalSetuper).getMaxCloudGoalOrientedError();
      // } else {
      // maxCloudError = this.spr_GlobalProblem.getMaxCloudEstError();
      // }
    } else {
      if (this.isGoalOrientedAdaptivity()) {
        maxCloudError = ((GlobalSetuperGfem) this.globalSetuper).getMaxCloudGoalOrientedError();
      } else {
        maxCloudError = this.zz_GlobalProblem.getMaxCloudEstError();
      }
    }

    // The enrichment controller parameter:
    double v = this.getEnrichmentController();

    // The selection criterion:
    double indicatorTol = v * maxCloudError;

    // The list of nodes to be enriched:
    ArrayList<Node> largerErrorVertices = new ArrayList<Node>();

    Model globalModel = this.getGlobalLocalDataManager().getGlobalModel();

    System.out.println("\n Selecting nodes: indicator tolerance = " + indicatorTol);

    for (Node node : globalModel.getNodesList()) {
      // The cloud error:

      double cloudError = 0.0;

      if (this.isGoalOrientedAdaptivity()) {
        cloudError = node.getCloudGoalOrientedError();
      } else {
        cloudError = node.getCloudError();
      }

      // Checking the indicator tolerance:

      if (cloudError > indicatorTol) {
        largerErrorVertices.add(node);
        // System.out.println(node.getLabel());
      }
    }

    return largerErrorVertices;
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

      ArrayList<Element> cloud = ((LocalSetuperGfem) this.localSetuper).getGlobalNodeCloud(node);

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

    // Changing the integration order in the clouds related to the enriched
    // nodes:
    // for (Node node1 : newNodesList) {
    // ArrayList<Element> cloud1 = ((LocalSetuperGfem)
    // this.localSetuper).getGlobalNodeCloud(node1);
    // for (Element e1 : cloud1) {
    // int[] integrationOrder = new int[3];
    //
    // integrationOrder[0] = 5;
    // integrationOrder[1] = 5;
    // integrationOrder[2] = 0;
    // ((ParametricElement) e1).setIntegrationOrder(integrationOrder);
    // }
    // }

    return newNodesList;

  }

  public void setInitialPolyOrder() {
    Model globalModel = this.getGlobalLocalDataManager().getGlobalModel();

    for (Node n : globalModel.getNodesList()) {
      int order = 0;
      if (n.nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {

        // Adding the previous enrichment:
        ArrayList<EnrichmentType> initialEnrichmentType = (ArrayList<EnrichmentType>) n.getNodeValues().get(Node.ENRICHMENT_TYPE);

        if (!initialEnrichmentType.isEmpty()) {
          for (EnrichmentType enr : initialEnrichmentType) {
            if (enr instanceof PolynomialEnrichment) {

              // Poly 1 completo:
              if (((PolynomialEnrichment) enr).getNumberOfParameters() == 3) {
                order = 1;

              } else {
                if (((PolynomialEnrichment) enr).getNumberOfParameters() == 5) {
                  order = 2;

                } else {
                  if (((PolynomialEnrichment) enr).getNumberOfParameters() == 10) {
                    order = 3;

                  }
                }

              }
            }
          }
        }
      }

      n.setPolynomialOrder(order);
    }
  }

  /**
   * This method enriches the nodes list with polynomials. Used in the
   * adaptivity procedure.
   * 
   * @author Gabriela Fonseca
   * @param nodesList
   */
  public void enrichWithPolynomials(ArrayList<Node> nodesList) {

    this.selectedNodesList.add(nodesList.size());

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

        // Considerando que o poly adaptativo foi adicionado por �ltimo: retiro
        // os �ltimos. Pode acontecer de um n� ter sido enriquecido por �ltimo
        // com fun��o de trinca (processo p partindo de poly em todos os n�s,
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

        // for (int j = 0; j < 2 * numberOfParameters; j++) {
        // ((DoublePointValues)
        // node.getNodeValues(Node.PRE_STATE_VARIABLE)).addPointValue(0.0);
        // }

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
  public void enrichWithPolynomialsCrack(ArrayList<Node> nodesList) {

    this.selectedNodesList.add(nodesList.size());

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
        this.enrichWithCrackFunctions(node);
        order = 1;
        node.setPolynomialOrder(order);

      }

      else {

        if (previousOrder == 1) {
          // Enrich with poly2:
          poly = poly1;
          order = 2;

        } else if (previousOrder == 2) {
          poly = poly2;
          order = 3;

        } else if (previousOrder == 3) {
          poly = poly3;
          order = 4;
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

          // Considerando que o poly adaptativo foi adicionado por �ltimo:
          // retiro
          // os �ltimos. Pode acontecer de um n� ter sido enriquecido por �ltimo
          // com fun��o de trinca (processo p partindo de poly em todos os n�s,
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

          // for (int j = 0; j < 2 * numberOfParameters; j++) {
          // ((DoublePointValues)
          // node.getNodeValues(Node.PRE_STATE_VARIABLE)).addPointValue(0.0);
          // }

        }

      }
    }
  }

  /**
   * This method enriches the nodes list with polynomials. Used in the
   * adaptivity procedure.
   * 
   * @author Gabriela Fonseca
   * @param largerErrorVertices
   */
  public void enrichingCloudNodesMinimumOrder(ArrayList<Node> largerErrorVertices) {

    for (Node largerErrorVertex : largerErrorVertices) {
      // Getting the cloud:

      ArrayList<Element> cloud = ((LocalSetuperGfem) this.localSetuper).getGlobalNodeCloud(largerErrorVertex);

      // Getting all nodes of the cloud:
      ArrayList<Node> cloudNodes = new ArrayList<Node>();
      for (Element cloudElement : cloud) {
        for (ElementNode elmN : cloudElement.getIncidence()) {
          Node cloudElementNode = elmN.getNode();
          if (!cloudNodes.contains(cloudElementNode)) {
            cloudNodes.add(cloudElementNode);
          }
        }
      }

      if (this.isTwoLayersEnrichment()) {

        ArrayList<Node> cloudNodes2 = new ArrayList<Node>();
        for (Node cloudNode2 : cloudNodes) {
          ArrayList<Element> cloud2 = ((LocalSetuperGfem) this.localSetuper).getGlobalNodeCloud(cloudNode2);
          for (Element cloudElement2 : cloud2) {

            if (!cloud.contains(cloudElement2)) {
              cloud.add(cloudElement2);
            }

            for (ElementNode elmN2 : cloudElement2.getIncidence()) {
              Node cloudElementNode2 = elmN2.getNode();
              if (!cloudNodes2.contains(cloudElementNode2)) {
                cloudNodes2.add(cloudElementNode2);
              }
            }
          }

        }

        for (Node n2 : cloudNodes2) {
          if (!cloudNodes.contains(n2)) {
            cloudNodes.add(n2);
          }
        }
      }

      // Getting the minimum order of the cloud:
      int minOrder = this.getMinimumPolyOrder(cloud);

      // A ordem m�nima j� est� calculada. Vou enriquecer apenas os n�s que
      // possuem
      // essa ordem:

      // cloudNodes =
      // this.getGlobalLocalDataManager().getGlobalModel().getNodesList();
      for (Node node : cloudNodes) {
        int previousOrder = node.getPolynomialOrder();

        if (previousOrder == minOrder) {

          // Checar se o n� n�o foi enriquecido nessa mesma itera��o,
          // considerando outra nuvem
          if (minOrder < this.getMaxPolyOrder() && !node.isEnrichedCurrentIteration()) {

            this.enrichWithPolynomials(node, (previousOrder + 1));

            node.setEnrichedCurrentIteration(true);
            this.currentEnrichedNodes.add(node);
          }
        }
      }

    }

  }

  /**
   * This method enriches the nodes list with polynomials. Used in the
   * adaptivity procedure.
   * 
   * @author Gabriela Fonseca
   * @param largerErrorVertices
   */
  public void enrichingCloudNodesTwoLayersMixedOrder(ArrayList<Node> largerErrorVertices) {

    for (Node largerErrorVertex : largerErrorVertices) {
      // Getting the cloud:

      ArrayList<Element> cloud = ((LocalSetuperGfem) this.localSetuper).getGlobalNodeCloud(largerErrorVertex);

      // Getting all nodes of the cloud:
      ArrayList<Node> cloudNodes = new ArrayList<Node>();
      for (Element cloudElement : cloud) {
        for (ElementNode elmN : cloudElement.getIncidence()) {
          Node cloudElementNode = elmN.getNode();
          if (!cloudNodes.contains(cloudElementNode)) {
            cloudNodes.add(cloudElementNode);
          }
        }
      }

      if (this.isTwoLayersEnrichment()) {

        ArrayList<Node> cloudNodes2 = new ArrayList<Node>();
        for (Node cloudNode2 : cloudNodes) {
          ArrayList<Element> cloud2 = ((LocalSetuperGfem) this.localSetuper).getGlobalNodeCloud(cloudNode2);
          for (Element cloudElement2 : cloud2) {

            for (ElementNode elmN2 : cloudElement2.getIncidence()) {
              Node cloudElementNode2 = elmN2.getNode();
              if (!cloudNodes2.contains(cloudElementNode2)) {
                cloudNodes2.add(cloudElementNode2);
              }
            }
          }

        }

        for (Node n2 : cloudNodes2) {
          if (!cloudNodes.contains(n2)) {
            cloudNodes.add(n2);
          }
        }
      }

      for (Node node : cloudNodes) {

        int previousOrder = node.getPolynomialOrder();

        if (previousOrder < this.getMaxPolyOrder() && !node.isEnrichedCurrentIteration()) {
          this.enrichWithPolynomials(node, (previousOrder + 1));
          node.setEnrichedCurrentIteration(true);
          this.currentEnrichedNodes.add(node);
        }

      }

    }

  }

  /**
   * This method enriches the nodes list with polynomials. Used in the
   * adaptivity procedure.
   * 
   * @author Gabriela Fonseca
   * @param largerErrorVertices
   */
  public void enrichingCloudNodesMaximumOrder(ArrayList<Node> largerErrorVertices) {

    for (Node largerErrorVertex : largerErrorVertices) {
      // Getting the cloud:

      ArrayList<Element> cloud = ((LocalSetuperGfem) this.localSetuper).getGlobalNodeCloud(largerErrorVertex);

      // Getting all nodes of the cloud:
      ArrayList<Node> cloudNodes = new ArrayList<Node>();
      for (Element cloudElement : cloud) {
        for (ElementNode elmN : cloudElement.getIncidence()) {
          Node cloudElementNode = elmN.getNode();
          if (!cloudNodes.contains(cloudElementNode)) {
            cloudNodes.add(cloudElementNode);
          }
        }
      }

      // Getting the maximum order of the cloud:
      int maxOrder = this.getMaximumPolyOrder(cloud);

      for (Node node : cloudNodes) {

        if (!node.isEnrichedCurrentIteration()) {

          int previousOrder = node.getPolynomialOrder();

          // Subir 1 grau em todos os n�s:
          if (maxOrder < this.getMaxPolyOrder()) {
            this.enrichWithPolynomials(node, (maxOrder + 1));
            node.setEnrichedCurrentIteration(true);
          } else {

            // M�xima ordem = 3: subir os n�s com ordem menor para 3

            if (previousOrder < this.getMaxPolyOrder()) {
              this.enrichWithPolynomials(node, 3);
              node.setEnrichedCurrentIteration(true);
            }
          }

        }
      }

    }

  }

  public void enrichingCloudNodesMixedOrder(ArrayList<Node> largerErrorVertices) {

    for (Node largerErrorVertex : largerErrorVertices) {
      // Getting the cloud:

      ArrayList<Element> cloud = ((LocalSetuperGfem) this.localSetuper).getGlobalNodeCloud(largerErrorVertex);

      // Getting all nodes of the cloud:
      ArrayList<Node> cloudNodes = new ArrayList<Node>();
      for (Element cloudElement : cloud) {
        for (ElementNode elmN : cloudElement.getIncidence()) {
          Node cloudElementNode = elmN.getNode();
          if (!cloudNodes.contains(cloudElementNode)) {
            cloudNodes.add(cloudElementNode);
          }
        }
      }

      for (Node node : cloudNodes) {

        int previousOrder = node.getPolynomialOrder();

        if (previousOrder < this.getMaxPolyOrder()) {
          this.enrichWithPolynomials(node, (previousOrder + 1));
        }

      }

    }

  }

  /**
   * This method calculates the minimum polynomial order of the cloud.
   * 
   * @return
   */
  public int getMinimumPolyOrder(ArrayList<Element> cloud) {

    int minOrder = 0;
    int cont = 0;
    for (Element cloudElement : cloud) {

      for (ElementNode elmN : cloudElement.getIncidence()) {
        cont++;
        Node cloudElementNode = elmN.getNode();

        int polyOrder = cloudElementNode.getPolynomialOrder();

        if (cont == 1) {
          minOrder = polyOrder;
        } else {
          if (polyOrder < minOrder) {
            minOrder = polyOrder;
          }
        }

      }
    }

    return minOrder;
  }

  /**
   * This method calculates the minimum polynomial order of the cloud.
   * 
   * @return
   */
  public int getMaximumPolyOrder(ArrayList<Element> cloud) {

    int maxOrder = 0;

    int cont = 0;
    for (Element cloudElement : cloud) {

      for (ElementNode elmN : cloudElement.getIncidence()) {
        cont++;
        Node cloudElementNode = elmN.getNode();

        int polyOrder = cloudElementNode.getPolynomialOrder();

        if (cont == 1) {
          maxOrder = polyOrder;
        }

        else {

          if (polyOrder > maxOrder) {
            maxOrder = polyOrder;
          }
        }

      }
    }

    return maxOrder;
  }

  /**
   * Returns true if all nodes have the same poly order.
   * 
   * @return
   */
  public boolean isUniformPolyOrder(ArrayList<Element> cloud) {

    boolean uniPolyOrder = false;

    int cont = 0;
    int cont2 = 0;

    int previousPolyOrder = 0;

    for (Element cloudElement : cloud) {

      for (ElementNode elmN : cloudElement.getIncidence()) {
        cont++;
        Node cloudElementNode = elmN.getNode();

        int polyOrder = cloudElementNode.getPolynomialOrder();

        if (cont == 1) {
          previousPolyOrder = polyOrder;
        }

        if (previousPolyOrder == polyOrder) {
          cont2++;
        }

        previousPolyOrder = polyOrder;

      }
    }

    if (cont2 == 16) {
      uniPolyOrder = true;
      System.out.println("\nUNIFORM POLY ORDER!");
    }

    return uniPolyOrder;
  }

  /**
   * This method enriches the nodes list with polynomials. Used in the
   * adaptivity procedure.
   * 
   * @author Gabriela Fonseca
   * @param nodesList
   */
  public void enrichWithPolynomials(Node node, int order) {
    System.out.println("Node " + node.getLabel() + ", order: " + order);
    this.selectedNodesNumber = this.selectedNodesNumber + 1;

    PolynomialEnrichment poly1 = this.getPoly1();
    PolynomialEnrichment poly2 = this.getPoly2();
    PolynomialEnrichment poly3 = this.getPoly3();

    // The enrcihment to be used:
    PolynomialEnrichment poly = new PolynomialEnrichment();

    if (order == 1) {
      // Enrich with poly1:
      poly = poly1;

    } else if (order == 2) {
      // Enrich with poly2:
      poly = poly2;

    } else if (order == 3) {

      // Enrich with poly3:
      poly = poly3;
    }

    // Setting the polynomial order:

    node.setPolyOrderCurrentIteration(order);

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

      // Considerando que o poly adaptativo foi adicionado por �ltimo: retiro
      // os �ltimos. Pode acontecer de um n� ter sido enriquecido por �ltimo
      // com fun��o de trinca (processo p partindo de poly em todos os n�s,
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

      // for (int j = 0; j < 2 * numberOfParameters; j++) {
      // ((DoublePointValues)
      // node.getNodeValues(Node.PRE_STATE_VARIABLE)).addPointValue(0.0);
      // }

    }

  }

  /**
   * This method enriches the nodes list with polynomials. Used in the
   * adaptivity procedure.
   * 
   * @author Gabriela Fonseca
   * @param nodesList
   */
  public void enrichWithStablePolynomials(Node node, int order) {
    System.out.println("Node " + node.getLabel() + ", order: " + order);
    this.selectedNodesNumber = this.selectedNodesNumber + 1;

    StableEnrichmentType poly2 = this.getStablePoly2();
    StableEnrichmentType poly3 = this.getStablePoly3();

    StableEnrichmentType poly = new StableEnrichmentType();

    if (order == 2) {
      // Enrich with poly1:
      poly = poly2;

    } else if (order == 3) {
      // Enrich with poly2:
      poly = poly3;

    }

    // Setting the polynomial order:a

    node.setPolyOrderCurrentIteration(order);

    boolean erasePreviousPoly = false;
    PolynomialEnrichment previousPoly = new PolynomialEnrichment();

    ArrayList<EnrichmentType> newEnrichmentList = new ArrayList<EnrichmentType>();
    if (node.nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {

      // Adding the previous enrichment:
      ArrayList<EnrichmentType> previousEnrichmentType = (ArrayList<EnrichmentType>) node.getNodeValues().get(Node.ENRICHMENT_TYPE);
      ArrayList<EnrichmentType> correctedPreviousEnrichmentType = new ArrayList<EnrichmentType>();

      if (previousEnrichmentType != null) {
        for (EnrichmentType previousEnrichment : previousEnrichmentType) {

          if (previousEnrichment instanceof StableEnrichmentType) {
            if (((StableEnrichmentType) previousEnrichment).getEnrich() instanceof PolynomialEnrichment) {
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

      // Considerando que o poly adaptativo foi adicionado por �ltimo: retiro
      // os �ltimos. Pode acontecer de um n� ter sido enriquecido por �ltimo
      // com fun��o de trinca (processo p partindo de poly em todos os n�s,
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

      for (int j = 0; j < 2 * numberOfParameters; j++) {
        ((DoublePointValues) node.getNodeValues(Node.DUAL_PROBLEM_STATE_VARIABLES)).addPointValue(0.0);
      }

      // PRE STATE VARIABLE:

      // for (int j = 0; j < 2 * numberOfParameters; j++) {
      // ((DoublePointValues)
      // node.getNodeValues(Node.PRE_STATE_VARIABLE)).addPointValue(0.0);
      // }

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

              } else {
                correctedPreviousEnrichmentType.add(previousEnrichment);
              }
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

        // Considerando que o poly adaptativo foi adicionado por �ltimo: retiro
        // os �ltimos. Pode acontecer de um n� ter sido enriquecido por �ltimo
        // com fun��o de trinca (processo p partindo de poly em todos os n�s,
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

        // for (int j = 0; j < 2 * numberOfParameters; j++) {
        // ((DoublePointValues)
        // node.getNodeValues(Node.PRE_STATE_VARIABLE)).addPointValue(0.0);
        // }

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
      if (order < this.getMaxPolyOrder()) {
        newNodesList.add(node);
      }
    }

    return newNodesList;
  }

  /**
   * This method checks if the nodes in the list have p < p_max = 3. Used in the
   * adaptivity procedure.
   * 
   * @author Gabriela Fonseca
   */
  public ArrayList<Node> checkPolyOrderCrackPoly(ArrayList<Node> nodesList) {

    ArrayList<Node> newNodesList = new ArrayList<Node>();
    System.out.println("\nChecking poly order...");

    for (Node node : nodesList) {

      int order = node.getPolynomialOrder();
      // System.out.println("Node " + node.getLabel() + " : = " + order);
      if (order < 4) {
        newNodesList.add(node);
      }
    }

    return newNodesList;
  }

  /**
   * This method checks if the nodes in the list are already enriched with crack
   * functions.
   * 
   * @author Gabriela Fonseca
   */
  public ArrayList<Node> checkCrackFunctionsEnrichment(ArrayList<Node> nodesList) {

    System.out.println("\nChecking previous crack functions. Enriching nodes:");

    ArrayList<Node> newNodesList = new ArrayList<Node>();

    for (Node node : nodesList) {
      int cont = 0;

      ArrayList<EnrichmentType> previousEnrichmentType = (ArrayList<EnrichmentType>) node.getNodeValues().get(Node.ENRICHMENT_TYPE);

      if (!previousEnrichmentType.isEmpty()) {

        for (EnrichmentType enrich : previousEnrichmentType) {

          if (enrich instanceof CrackEnrichmentMode1 || enrich instanceof CrackEnrichmentMode2) {
            cont++;
          } else if (enrich instanceof StableEnrichmentType) {

            if (((StableEnrichmentType) enrich).getEnrich() instanceof CrackEnrichmentMode1 || ((StableEnrichmentType) enrich).getEnrich() instanceof CrackEnrichmentMode2) {
              cont++;
            }
          }
        }
      }

      if (cont == 0) {
        newNodesList.add(node);
        System.out.println("Node " + node.getLabel());
      }
    }

    return newNodesList;
  }

  /**
   * This method adds crack enrichment functions to the nodes list.
   * 
   * @author Gabriela Fonseca
   */
  public void enrichWithCrackFunctions(ArrayList<Node> nodesList) {

    this.selectedNodesList.add(nodesList.size());

    System.out.println("\n......................Enriching new nodes with crack functions! ");
    System.out.println("Number of nodes = " + nodesList.size());

    Model globalModel = this.getGlobalLocalDataManager().getGlobalModel();

    // Creating the crack enrichments:

    NewLefmCrackGrowthByGfem crack = ((GFemModel) globalModel).getDiscontinuitiesNewLefmCrack().get(0);

    // Used in "enrichWithBranchFunctions()" - ZZBDErrorEstimator:
    crack.getEnrichedNodesByCrackEnrLastPoint().addAll(nodesList);

    CrackEnrichmentMode1 enrichmentCrack1LastPoint = crack.getEnrichmentCrack1LastPoint();
    CrackEnrichmentMode2 enrichmentCrack2LastPoint = crack.getEnrichmentCrack2LastPoint();

    StableEnrichmentType enrichmentCrack1LastPointStable = crack.getStableEnrichmentCrack1LastPoint();
    StableEnrichmentType enrichmentCrack2LastPointStable = crack.getStableEnrichmentCrack2LastPoint();

    ArrayList<String> dofLabels = globalModel.getElementsList().get(0).getAnalysisModel().getDofLabels().getPointValue();

    for (Node node : nodesList) {
      System.out.println(node.getLabel());

      // Assigns Crack Enrichment Mode I

      ArrayList<EnrichmentType> previousEnrichment = (ArrayList<EnrichmentType>) node.getNodeValues().get(Node.ENRICHMENT_TYPE);

      if (!previousEnrichment.isEmpty()) {

        ArrayList<EnrichmentType> newEnrichment = new ArrayList<EnrichmentType>();

        for (EnrichmentType enrichmentType : previousEnrichment) {
          newEnrichment.add(enrichmentType);

        }

        if (this.isStableCrackEnrichmentsStrategy()) {
          newEnrichment.add(enrichmentCrack1LastPointStable);

        } else {
          newEnrichment.add(enrichmentCrack1LastPoint);
        }

        node.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichment);

      } else {
        ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();
        if (this.isStableCrackEnrichmentsStrategy()) {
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
        for (int j = 0; j < globalModel.getLoadingList().size(); j++) {
          if (globalModel.getLoadingList().get(j).getNodalValues().containsKey(node)) {
            for (int k = 0; k < dofLabels.size(); k++) {
              globalModel.getLoadingList().get(j).getNodalValues().get(node).addPointValue(0.0);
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
        if (this.isStableCrackEnrichmentsStrategy()) {
          newEnrichment.add(enrichmentCrack2LastPointStable);

        } else {
          newEnrichment.add(enrichmentCrack2LastPoint);
        }

        node.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichment);

      } else {
        ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();

        if (this.isStableCrackEnrichmentsStrategy()) {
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
        for (int j = 0; j < globalModel.getLoadingList().size(); j++) {
          if (globalModel.getLoadingList().get(j).getNodalValues().containsKey(node)) {
            for (int k = 0; k < dofLabels.size(); k++) {
              globalModel.getLoadingList().get(j).getNodalValues().get(node).addPointValue(0.0);
            }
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
  public void enrichWithCrackFunctions(Node node) {

    System.out.println("\n......................Enriching new nodes with crack functions! ");
    System.out.println(node.getLabel());

    Model globalModel = this.getGlobalLocalDataManager().getGlobalModel();

    // Creating the crack enrichments:

    NewLefmCrackGrowthByGfem crack = ((GFemModel) globalModel).getDiscontinuitiesNewLefmCrack().get(0);

    // Used in "enrichWithBranchFunctions()" - ZZBDErrorEstimator:
    crack.getEnrichedNodesByCrackEnrLastPoint().add(node);

    IPoint3d lastP = crack.getLastPoint();

    CrackEnrichmentMode1 enrichmentCrack1LastPoint = new CrackEnrichmentMode1();
    CrackEnrichmentMode2 enrichmentCrack2LastPoint = new CrackEnrichmentMode2();

    enrichmentCrack1LastPoint.setLabel("D0" + "-crackEnrModeILastP");
    enrichmentCrack1LastPoint.setDiscontinuity(crack, lastP, -1.0, 0.5, this.getInitialSecondTheta());

    enrichmentCrack2LastPoint.setLabel("D0" + "-crackEnrModeIILastP");
    enrichmentCrack2LastPoint.setDiscontinuity(crack, lastP, 0.3333333, 0.5, this.getInitialSecondTheta());

    ArrayList<String> dofLabels = globalModel.getElementsList().get(0).getAnalysisModel().getDofLabels().getPointValue();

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

  /**
   * This method stores the results of each iteration of the adaptive procedure
   * in the local model.
   * 
   * @author Gabriela Fonseca
   */
  public void settingIterationResults() {

    if (this.isLins2019()) {
      exactError_Adap.add(this.exactRelativeErrors.get(this.exactRelativeErrors.size() - 1));

      estError_Adap.add(this.estimatedRelativeErrors.get(this.estimatedRelativeErrors.size() - 1));

      effectivityIndexesAdap.add(this.effectivityIndexes.get(this.effectivityIndexes.size() - 1));
      double globalError = 0.0;
      if (this.isSprEstimator()) {
        globalError = this.spr_GlobalProblem.getGlobalEstError();
      } else {
        globalError = this.zz_GlobalProblem.getGlobalEstError();
      }

      double solutionNorm = 0.0;
      try {
        if (this.isSprEstimator()) {
          solutionNorm = this.spr_GlobalProblem.getAproxSolutionEnergyNorm(this.getGlobalLocalDataManager().getGlobalModel().getElementsList());
        } else {
          solutionNorm = this.zz_GlobalProblem.getAproxSolutionEnergyNorm(this.getGlobalLocalDataManager().getGlobalModel().getElementsList());
        }

      } catch (Exception e1) {
        e1.printStackTrace();
      }

      this.vList.add(this.enrichmentController);

      globalModelDofs.add(((SteadyState) globalSolution).getNgl());
    }

    else {

      estError_Adap.add(this.estimatedRelativeErrors.get(this.estimatedRelativeErrors.size() - 1));

      double globalError = this.zz_GlobalProblem.getGlobalEstError();
      double solutionNorm = 0.0;
      try {
        solutionNorm = this.zz_GlobalProblem.getAproxSolutionEnergyNorm(this.getGlobalLocalDataManager().getGlobalModel().getElementsList());
      } catch (Exception e1) {
        e1.printStackTrace();
      }

      double ratio = globalError / (solutionNorm);
      ratios.add(ratio);

      this.vList.add(this.enrichmentController);

      globalModelDofs.add(((SteadyState) globalSolution).getNgl());

    }

  }

  /**
   * This method prints the results of all the adaptivity iterations.
   * 
   * @author Gabriela Fonseca
   */
  public void printAdaptivityResults() {
    System.out.println("\n \n ADAPTIVITY RESULTS:");

    for (int i = 0; i < kI_Adap.size(); i++) {
      if (this.isGoalOrientedGlobal()) {
        // Printing the results:
        double k = 0;
        if (this.iskIErrorEstimation()) {
          k = kI_Adap.get(i);
        } else {
          k = kII_Adap.get(i);
        }
        int ngl = this.globalModelDofs.get(i);

        double kError = (Math.sqrt(2.0 * Math.PI) - k) / Math.sqrt(2.0 * Math.PI);
        double qEK = (Math.sqrt(2.0 * Math.PI) - k);

        double relativeExactError = 0.0;

        if (this.isLins2019()) {

          relativeExactError = this.exactRelativeErrors.get(i);

        }

        double thetaGlobal = 0.0;

        if (this.isLins2019()) {
          thetaGlobal = this.effectivityIndexes.get(i);
        }

        double relativeEstimatedError = this.estimatedRelativeErrors.get(i);
        double goalOrientedError = this.goalOrientedErrors.get(i);

        if (this.isLins2019()) {
          System.out.println(ngl + " " + k + " " + qEK + " " + kError + " " + relativeExactError + " " + relativeEstimatedError + " " + thetaGlobal + " " + goalOrientedError);

        }
        if (this.isCisalhamento()) {
          // Tra��o:

          double goalOrientedK = 0.0;
          double qE = 0.0;
          double kerror = 0.0;

          if (this.iskIErrorEstimation()) {
            // qE = 34.0 - k;
            // kerror = qE / 34.0;
          } else {

            // qE = 4.55 - k;
            // kerror = qE / 4.55;
          }

          System.out.println(ngl + " " + relativeEstimatedError + " " + k + " " + qE + " " + kerror + " " + goalOrientedError);

        }
      } else {
        if (this.isLins2019()) {

          double kI = kI_Adap.get(i);
          double kII = kII_Adap.get(i);

          double kIError = (Math.sqrt(2.0 * Math.PI) - kI) / Math.sqrt(2.0 * Math.PI);

          double kIIError = (Math.sqrt(2.0 * Math.PI) - kII) / Math.sqrt(2.0 * Math.PI);

          double exact = exactError_Adap.get(i);
          double est = estError_Adap.get(i);

          double theta = effectivityIndexesAdap.get(i);

          int ngl = this.globalModelDofs.get(i);

          int nodes = this.selectedNodesList.get(i);

          double currentV = this.vList.get(i);

          System.out.println(kI + " " + kIError + " " + kII + " " + kIIError + " " + ngl + " " + exact + " " + est + " " + theta + " " + nodes + " " + currentV);
        }

        else {

          double kI = kI_Adap.get(i);

          double kIError = (423.9899061 - kI) / 423.9899061;

          double est = estError_Adap.get(i);

          int ngl = this.globalModelDofs.get(i);

          int nodes = this.selectedNodesList.get(i);

          double currentV = this.vList.get(i);

          System.out.println(kI + " " + kIError + " " + ngl + " " + est + " " + nodes + " " + currentV);
        }
      }
    }
  }
  public void printLatex() {

    // Store current System.out
    // before assigning a new value
    PrintStream console = System.out;

    System.setOut(this.getLatexGlobal());

    System.out.println("\n\n\n\n\n");

    Model globalModel = this.getGlobalLocalDataManager().getGlobalModel();

    Element generalElement = globalModel.getElementsList().get(0);
    double dX = generalElement.getIncidence().get(0).getX() - generalElement.getIncidence().get(2).getX();

    double dY = generalElement.getIncidence().get(0).getY() - generalElement.getIncidence().get(2).getY();

    dX = Math.abs(dX);
    dY = Math.abs(dY);

    // Getting the external edges:

    ArrayList<Vertex> boundaryNodes = this.getGlobalLocalDataManager().getModelBoundaryVertices(globalModel);

    double xInf = 0.0;
    double xSup = 0.0;
    double yInf = 0.0;
    double ySup = 0.0;

    int cont = 0;
    for (Vertex v : boundaryNodes) {

      double x = v.getCoords().getX();
      double y = v.getCoords().getY();

      if (cont == 0) {
        // apenas para não iniciar com zeros:
        xInf = x;
        xSup = x;
        yInf = y;
        ySup = y;
        cont++;
      } else {
        if (x < xInf) {
          xInf = x;
        }

        if (x > xSup) {
          xSup = x;
        }

        if (y < yInf) {
          yInf = y;
        }

        if (y > ySup) {
          ySup = y;
        }
      }

    }

    NewLefmCrackGrowthByGfem crack = ((GFemModel) globalModel).getDiscontinuitiesNewLefmCrack().get(((GFemModel) globalModel).getDiscontinuitiesNewLefmCrack().size() - 1);
    double x1Crack = -0.5 + 20.0 * this.getInitialFirstPoint().getX();
    double y1Crack = -0.5 + 20.0 * this.getInitialFirstPoint().getY();

    double x2Crack = -0.5 + 20.0 * crack.getLastPoint().getX();
    double y2Crack = -0.5 + 20.0 * crack.getLastPoint().getY();

    double height = 2.0 * (ySup - yInf);
    double width = 2.0 * (xSup - xInf);

    if (this.isLins2019()) {
      height = 10.0 * height;
      width = 10.0 * width;
    }

    BigDecimal heightbd = new BigDecimal(height).setScale(2, RoundingMode.HALF_EVEN);
    BigDecimal widthbd = new BigDecimal(width).setScale(2, RoundingMode.HALF_EVEN);
    BigDecimal yInfbd = new BigDecimal(yInf).setScale(2, RoundingMode.HALF_EVEN);
    BigDecimal ySupbd = new BigDecimal(ySup).setScale(2, RoundingMode.HALF_EVEN);
    BigDecimal xInfbd = new BigDecimal(xInf).setScale(2, RoundingMode.HALF_EVEN);
    BigDecimal xSupbd = new BigDecimal(xSup).setScale(2, RoundingMode.HALF_EVEN);

    BigDecimal x1Crackbd = new BigDecimal(x1Crack).setScale(2, RoundingMode.HALF_EVEN);
    BigDecimal x2Crackbd = new BigDecimal(x2Crack).setScale(2, RoundingMode.HALF_EVEN);
    BigDecimal y1Crackbd = new BigDecimal(y1Crack).setScale(2, RoundingMode.HALF_EVEN);
    BigDecimal y2Crackbd = new BigDecimal(y2Crack).setScale(2, RoundingMode.HALF_EVEN);

    System.out.println("\\begin{figure}\n" + "       \\begin{center}\n" + "    \\begin{tikzpicture}\n" + "         \\begin{axis}[height=" + heightbd.doubleValue() + "cm, width="
        + widthbd.doubleValue() + "cm, grid=none,\n" + "            view={0}{90},   \n" + "           xmin= " + 20.0 * xInfbd.doubleValue() + ", xmax=" + 20.0 * xSupbd.doubleValue() + ",      \n"
        + "      ymin=" + 20.0 * yInfbd.doubleValue() + ", ymax=" + 20.0 * ySupbd.doubleValue() + ",\n" + "      ticks = none,\n" + "      axis lines = none,  \n" + "      xticklabels={},\n"
        + "      yticklabels={},\n" + "                    enlargelimits=true,\n" + "            axis on top,\n" + "            point meta min=-4.0,\n" + "            point meta max=1.6,\n"
        + "                   ]\n" + "%        \\addplot [matrix plot*,point meta=explicit] file [meta=index 2] {temp2.dat};\n" + "        \n" + "        %Crack:\n"
        + "            \\draw [red,thick](axis cs:" + x1Crackbd.doubleValue() + "," + y1Crackbd.doubleValue() + ") -- (axis cs:" + x2Crackbd.doubleValue() + "," + y2Crackbd.doubleValue() + "); \n"
        + "            \n" + "            %Elements edges:\n");

    for (Element element : globalModel.getElementsList()) {
      IPoint3d p1, p2, p3, p4 = new IPoint3d();

      p1 = element.getIncidence().get(0).getPoint();
      p2 = element.getIncidence().get(1).getPoint();
      p3 = element.getIncidence().get(2).getPoint();
      p4 = element.getIncidence().get(3).getPoint();

      double x1Latex = -0.5 + 20.0 * (p1.getX());
      double x2Latex = -0.5 + 20.0 * (p2.getX());
      double x3Latex = -0.5 + 20.0 * (p3.getX());
      double x4Latex = -0.5 + 20.0 * (p4.getX());

      double y1Latex = -0.5 + 20.0 * (p1.getY());
      double y2Latex = -0.5 + 20.0 * (p2.getY());
      double y3Latex = -0.5 + 20.0 * (p3.getY());
      double y4Latex = -0.5 + 20.0 * (p4.getY());

      BigDecimal x1Latexbd = new BigDecimal(x1Latex).setScale(2, RoundingMode.HALF_EVEN);
      BigDecimal x2Latexbd = new BigDecimal(x2Latex).setScale(2, RoundingMode.HALF_EVEN);
      BigDecimal x3Latexbd = new BigDecimal(x3Latex).setScale(2, RoundingMode.HALF_EVEN);
      BigDecimal x4Latexbd = new BigDecimal(x4Latex).setScale(2, RoundingMode.HALF_EVEN);

      BigDecimal y1Latexbd = new BigDecimal(y1Latex).setScale(2, RoundingMode.HALF_EVEN);
      BigDecimal y2Latexbd = new BigDecimal(y2Latex).setScale(2, RoundingMode.HALF_EVEN);
      BigDecimal y3Latexbd = new BigDecimal(y3Latex).setScale(2, RoundingMode.HALF_EVEN);
      BigDecimal y4Latexbd = new BigDecimal(y4Latex).setScale(2, RoundingMode.HALF_EVEN);

      System.out.println("\\draw [black](axis cs:" + x1Latexbd.doubleValue() + "," + y1Latexbd.doubleValue() + ") -- (axis cs:" + x2Latexbd.doubleValue() + "," + y2Latexbd.doubleValue() + ");");
      System.out.println("\\draw [black](axis cs:" + x2Latexbd.doubleValue() + "," + y2Latexbd.doubleValue() + ") -- (axis cs:" + x3Latexbd + "," + y3Latexbd.doubleValue() + ");");
      System.out.println("\\draw [black](axis cs:" + x3Latexbd.doubleValue() + "," + y3Latexbd.doubleValue() + ") -- (axis cs:" + x4Latexbd + "," + y4Latexbd.doubleValue() + ");");
      System.out.println("\\draw [black](axis cs:" + x4Latexbd.doubleValue() + "," + y4Latexbd.doubleValue() + ") -- (axis cs:" + x1Latexbd + "," + y1Latexbd.doubleValue() + ");");
    }

    ArrayList<Node> nodesList = globalModel.getNodesList();

    for (Node node : nodesList) {

      IPoint3d point = node.getPoint();
      double x = point.getX();
      double y = point.getY();

      double xLatex = -0.5 + 20 * x;
      double yLatex = -0.5 + 20 * y;

      BigDecimal xLatexbd = new BigDecimal(xLatex).setScale(2, RoundingMode.HALF_EVEN);
      BigDecimal yLatexbd = new BigDecimal(yLatex).setScale(2, RoundingMode.HALF_EVEN);

      int order = node.getPolynomialOrder();

      String color = null;

      if (order > 0) {
        if (order == 1) {
          color = "azul";
        } else if (order == 2) {
          color = "verde";
        } else if (order == 3) {
          color = "laranja";
        }

        if (this.isMesh10()) {
          System.out.println("\\node[fill=" + color + ",circle,scale=0.7] at (axis cs:" + xLatexbd.doubleValue() + "," + yLatexbd.doubleValue() + ") {};");
        } else {
          System.out.println("\\node[fill=" + color + ",circle,scale=0.4] at (axis cs:" + xLatexbd.doubleValue() + "," + yLatexbd.doubleValue() + ") {};");
        }

        ArrayList<EnrichmentType> enrich = node.getArrayNodeValues(node.ENRICHMENT_TYPE);

        if (!enrich.isEmpty()) {
          for (EnrichmentType e : enrich) {
            if (e.getClass().getSimpleName().equals(CrackEnrichmentMode1.class.getSimpleName())) {
              if (this.isMesh10()) {
                System.out.println("\\node[fill= red" + ",circle,scale=0.3] at (axis cs:" + xLatexbd.doubleValue() + "," + yLatexbd.doubleValue() + ") {};");
              } else {
                System.out.println("\\node[fill= red" + ",circle,scale=0.3] at (axis cs:" + xLatexbd.doubleValue() + "," + yLatexbd.doubleValue() + ") {};");
              }

            }

            else if (e.getClass().getSimpleName().equals(StableEnrichmentType.class.getSimpleName())) {
              if (((StableEnrichmentType) e).getEnrich() instanceof CrackEnrichmentMode1) {
                if (this.isMesh10()) {
                  System.out.println("\\node[fill= red" + ",circle,scale=0.1] at (axis cs:" + xLatexbd.doubleValue() + "," + yLatexbd.doubleValue() + ") {};");
                } else {
                  System.out.println("\\node[fill= red" + ",circle,scale=0.1] at (axis cs:" + xLatexbd.doubleValue() + "," + yLatexbd.doubleValue() + ") {};");
                }
              }

            }
          }
        }
      }
      // order=0
      else {
        ArrayList<EnrichmentType> enrich = node.getArrayNodeValues(node.ENRICHMENT_TYPE);

        if (!enrich.isEmpty()) {
          for (EnrichmentType e : enrich) {
            if (e.getClass().getSimpleName().equals(CrackEnrichmentMode1.class.getSimpleName())) {
              if (this.isMesh10()) {
                System.out.println("\\node[fill= red" + ",circle,scale=0.7] at (axis cs:" + xLatexbd.doubleValue() + "," + yLatexbd.doubleValue() + ") {};");
              } else {
                System.out.println("\\node[fill= red" + ",circle,scale=0.3] at (axis cs:" + xLatexbd.doubleValue() + "," + yLatexbd.doubleValue() + ") {};");
              }

            } else if (e.getClass().getSimpleName().equals(DiscontinuousEnrichment.class.getSimpleName())) {
              if (this.isMesh10()) {
                System.out.println("\\node[fill= green" + ",circle,scale=0.7] at (axis cs:" + xLatexbd.doubleValue() + "," + yLatexbd.doubleValue() + ") {};");
              } else {
                System.out.println("\\node[fill= green" + ",circle,scale=0.3] at (axis cs:" + xLatexbd.doubleValue() + "," + yLatexbd.doubleValue() + ") {};");
              }

            }

            else if (e.getClass().getSimpleName().equals(StableEnrichmentType.class.getSimpleName())) {
              if (((StableEnrichmentType) e).getEnrich() instanceof CrackEnrichmentMode1) {
                if (this.isMesh10()) {
                  System.out.println("\\node[fill= red" + ",circle,scale=0.7] at (axis cs:" + xLatexbd.doubleValue() + "," + yLatexbd.doubleValue() + ") {};");
                } else {
                  System.out.println("\\node[fill= red" + ",circle,scale=0.3] at (axis cs:" + xLatexbd.doubleValue() + "," + yLatexbd.doubleValue() + ") {};");
                }
              }

            }
          }
        }
      }
    }
    //

    System.out.println(
        "\\end{axis}\n" + "      \\end{tikzpicture}\n" + "    \n" + "     \\label{energyGFEM}\n" + " \\par{STEP NUMBER " + (this.getStepNumber() + 1) + ", Ciclo " + (this.cycleNumber + 1) + " }");

    System.out.println(" \\end{center}\n" + "  \\end{figure}\n");

    // Use stored value for output stream
    System.setOut(console);

  }
  public void printLatex(int iter) {

    if (iter == 1) {

      System.out.println("\\documentclass[a4paper,12pt,twocolumn]{article}\n" + "\n" + "\\usepackage{xcolor}\n" + "\n" + "\\definecolor{azul}{RGB}{0,128,255}\n"
          + "\\definecolor{verde}{RGB}{0,176,88}\n" + "\\definecolor{laranja}{RGB}{251,125,0}\n" + "\n" + "\n" + "\\usepackage{pgfplots}");

      if (this.isMesh10()) {
        System.out.println("\\begin{figure}\n" + "       \\begin{center}\n" + "    \\begin{tikzpicture}\n" + "         \\begin{axis}[height=10cm, width=10cm, grid=none,\n"
            + "            view={0}{90},   \n" + "           xmin= 0.0, xmax=20.0,      \n" + "      ymin=0.0, ymax=20.0,\n" + "      ticks = none,\n" + "      axis lines = none,  \n"
            + "      xticklabels={},\n" + "      yticklabels={},\n" + "                    enlargelimits=true,\n" + "            axis on top,\n" + "            point meta min=-4.0,\n"
            + "            point meta max=1.6,\n" + "                   ]\n" + "%        \\addplot [matrix plot*,point meta=explicit] file [meta=index 2] {temp2.dat};\n" + "        \n"
            + "        %Crack:\n" + "            \\draw [red,thick](axis cs:-0.5,9.5) -- (axis cs:9.5,9.5); \n" + "            \n" + "            %Elements edges:\n" + "        \n"
            + "      \\draw [black](axis cs:-0.5,-0.5) -- (axis cs:-0.5,19.5); \n" + "    \n" + "     \\draw [black](axis cs:1.5,-0.5) -- (axis cs:1.5,19.5); \n" + "   \n"
            + "      \\draw [black](axis cs:3.5,-0.5) -- (axis cs:3.5,19.5); \n" + "      \n" + "       \\draw [black](axis cs:5.5,-0.5) -- (axis cs:5.5,19.5); \n" + "    \n"
            + "     \\draw [black](axis cs:7.5,-0.5) -- (axis cs:7.5,19.5); \n" + "     \n" + "      \\draw [black](axis cs:9.5,-0.5) -- (axis cs:9.5,19.5); \n" + "       \n"
            + "           \\draw [black](axis cs:11.5,-0.5) -- (axis cs:11.5,19.5); \n" + "    \n" + "      \\draw [black](axis cs:13.5,-0.5) -- (axis cs:13.5,19.5); \n" + "       \n"
            + "       \\draw [black](axis cs:15.5,-0.5) -- (axis cs:15.5,19.5); \n" + "     \n" + "     \\draw [black](axis cs:17.5,-0.5) -- (axis cs:17.5,19.5); \n" + "    \n"
            + "      \\draw [black](axis cs:19.5,-0.5) -- (axis cs:19.5,19.5); \n" + "  \n" + "           \n" + "            \\draw [black](axis cs:-0.5,-0.5) -- (axis cs:19.5,-0.5);       \n"
            + "       \n" + "     \\draw [black](axis cs:-0.5,1.5) -- (axis cs:19.5,1.5); \n" + "     \n" + "       \\draw [black](axis cs:-0.5,3.5) -- (axis cs:19.5,3.5); \n" + "        \n"
            + "         \\draw [black](axis cs:-0.5,5.5) -- (axis cs:19.5,5.5); \n" + "          \n" + "           \\draw [black](axis cs:-0.5,7.5) -- (axis cs:19.5,7.5); \n" + "     \n"
            + "       \\draw [black](axis cs:-0.5,9.5) -- (axis cs:19.5,9.5); \n" + "      \n" + "         \\draw [black](axis cs:-0.5,11.5) -- (axis cs:19.5,11.5); \n" + "          \n"
            + "           \\draw [black](axis cs:-0.5,13.5) -- (axis cs:19.5,13.5); \n" + "        \n" + "         \\draw [black](axis cs:-0.5,15.5) -- (axis cs:19.5,15.5); \n" + "           \n"
            + "           \\draw [black](axis cs:-0.5,17.5) -- (axis cs:19.5,17.5); \n" + "      \n" + "       \\draw [black](axis cs:-0.5,19.5) -- (axis cs:19.5,19.5); ");
      }

      else if (this.isMesh20()) {
        System.out.println("\\begin{document}\n" + "\n" + "\n" + "\n" + "\\begin{figure}\n" + "       \\begin{center}\n" + "    \\begin{tikzpicture}\n"
            + "         \\begin{axis}[height=10cm, width=10cm, grid=none,\n" + "            view={0}{90},   \n" + "           xmin= 0.0, xmax=20.0,      \n" + "      ymin=0.0, ymax=20.0,\n"
            + "      ticks = none,\n" + "      axis lines = none,  \n" + "      xticklabels={},\n" + "      yticklabels={},\n" + "                    enlargelimits=true,\n"
            + "            axis on top,\n" + "            point meta min=-4.0,\n" + "            point meta max=1.6,\n" + "                   ]\n"
            + "%        \\addplot [matrix plot*,point meta=explicit] file [meta=index 2] {temp2.dat};\n" + "        \n" + "        %Crack:\n"
            + "            \\draw [red,thick](axis cs:-0.5,9.5) -- (axis cs:9.5,9.5); \n" + "            \n" + "            %Elements edges:\n" + "        \n"
            + "      \\draw [black](axis cs:-0.5,-0.5) -- (axis cs:-0.5,19.5); \n" + "     \\draw [black](axis cs:0.5,-0.5) -- (axis cs:0.5,19.5); \n"
            + "     \\draw [black](axis cs:1.5,-0.5) -- (axis cs:1.5,19.5); \n" + "     \\draw [black](axis cs:2.5,-0.5) -- (axis cs:2.5,19.5); \n"
            + "      \\draw [black](axis cs:3.5,-0.5) -- (axis cs:3.5,19.5); \n" + "       \\draw [black](axis cs:4.5,-0.5) -- (axis cs:4.5,19.5); \n"
            + "       \\draw [black](axis cs:5.5,-0.5) -- (axis cs:5.5,19.5); \n" + "     \\draw [black](axis cs:6.5,-0.5) -- (axis cs:6.5,19.5); \n"
            + "     \\draw [black](axis cs:7.5,-0.5) -- (axis cs:7.5,19.5); \n" + "     \\draw [black](axis cs:8.5,-0.5) -- (axis cs:8.5,19.5); \n"
            + "      \\draw [black](axis cs:9.5,-0.5) -- (axis cs:9.5,19.5); \n" + "       \\draw [black](axis cs:10.5,-0.5) -- (axis cs:10.5,19.5); \n"
            + "           \\draw [black](axis cs:11.5,-0.5) -- (axis cs:11.5,19.5); \n" + "     \\draw [black](axis cs:12.5,-0.5) -- (axis cs:12.5,19.5); \n"
            + "      \\draw [black](axis cs:13.5,-0.5) -- (axis cs:13.5,19.5); \n" + "       \\draw [black](axis cs:14.5,-0.5) -- (axis cs:14.5,19.5); \n"
            + "       \\draw [black](axis cs:15.5,-0.5) -- (axis cs:15.5,19.5); \n" + "     \\draw [black](axis cs:16.5,-0.5) -- (axis cs:16.5,19.5); \n"
            + "     \\draw [black](axis cs:17.5,-0.5) -- (axis cs:17.5,19.5); \n" + "     \\draw [black](axis cs:18.5,-0.5) -- (axis cs:18.5,19.5); \n"
            + "      \\draw [black](axis cs:19.5,-0.5) -- (axis cs:19.5,19.5); \n" + "  \n" + "           \n" + "            \\draw [black](axis cs:-0.5,-0.5) -- (axis cs:19.5,-0.5);       \n"
            + "        \\draw [black](axis cs:-0.5,0.5) -- (axis cs:19.5,0.5); \n" + "     \\draw [black](axis cs:-0.5,1.5) -- (axis cs:19.5,1.5); \n"
            + "      \\draw [black](axis cs:-0.5,2.5) -- (axis cs:19.5,2.5); \n" + "       \\draw [black](axis cs:-0.5,3.5) -- (axis cs:19.5,3.5); \n"
            + "        \\draw [black](axis cs:-0.5,4.5) -- (axis cs:19.5,4.5); \n" + "         \\draw [black](axis cs:-0.5,5.5) -- (axis cs:19.5,5.5); \n"
            + "          \\draw [black](axis cs:-0.5,6.5) -- (axis cs:19.5,6.5); \n" + "           \\draw [black](axis cs:-0.5,7.5) -- (axis cs:19.5,7.5); \n"
            + "      \\draw [black](axis cs:-0.5,8.5) -- (axis cs:19.5,8.5); \n" + "       \\draw [black](axis cs:-0.5,9.5) -- (axis cs:19.5,9.5); \n"
            + "        \\draw [black](axis cs:-0.5,10.5) -- (axis cs:19.5,10.5); \n" + "         \\draw [black](axis cs:-0.5,11.5) -- (axis cs:19.5,11.5); \n"
            + "          \\draw [black](axis cs:-0.5,12.5) -- (axis cs:19.5,12.5); \n" + "           \\draw [black](axis cs:-0.5,13.5) -- (axis cs:19.5,13.5); \n"
            + "        \\draw [black](axis cs:-0.5,14.5) -- (axis cs:19.5,14.5); \n" + "         \\draw [black](axis cs:-0.5,15.5) -- (axis cs:19.5,15.5); \n"
            + "          \\draw [black](axis cs:-0.5,16.5) -- (axis cs:19.5,16.5); \n" + "           \\draw [black](axis cs:-0.5,17.5) -- (axis cs:19.5,17.5); \n"
            + "      \\draw [black](axis cs:-0.5,18.5) -- (axis cs:19.5,18.5); \n" + "       \\draw [black](axis cs:-0.5,19.5) -- (axis cs:19.5,19.5); ");
      }

      ArrayList<Node> nodesList = this.getGlobalLocalDataManager().getGlobalModel().getNodesList();

      for (Node node : nodesList) {

        IPoint3d point = node.getPoint();
        double x = point.getX();
        double y = point.getY();

        double xLatex = -0.5 + 20 * x;
        double yLatex = -0.5 + 20 * y;

        int order = node.getPolynomialOrder();

        String color = null;

        if (order > 0) {
          if (order == 1) {
            color = "azul";
          } else if (order == 2) {
            color = "verde";
          } else if (order == 3) {
            color = "laranja";
          }

          System.out.println("\\node[fill=" + color + ",circle,scale=0.7] at (axis cs:" + xLatex + "," + yLatex + ") {};");

          ArrayList<EnrichmentType> enrich = node.getArrayNodeValues(node.ENRICHMENT_TYPE);

          if (!enrich.isEmpty()) {
            for (EnrichmentType e : enrich) {
              if (e.getClass().getSimpleName().equals(CrackEnrichmentMode1.class.getSimpleName())) {
                System.out.println("\\node[fill= red" + ",circle,scale=0.3] at (axis cs:" + xLatex + "," + yLatex + ") {};");
              }

              else if (e.getClass().getSimpleName().equals(StableEnrichmentType.class.getSimpleName())) {
                if (((StableEnrichmentType) e).getEnrich() instanceof CrackEnrichmentMode1) {
                  System.out.println("\\node[fill= red" + ",circle,scale=0.3] at (axis cs:" + xLatex + "," + yLatex + ") {};");
                }

              }
            }
          }
        }

        else {

          ArrayList<EnrichmentType> enrich = node.getArrayNodeValues(node.ENRICHMENT_TYPE);

          if (!enrich.isEmpty()) {
            for (EnrichmentType e : enrich) {
              if (e.getClass().getSimpleName().equals(CrackEnrichmentMode1.class.getSimpleName())) {
                System.out.println("\\node[fill= red" + ",circle,scale=0.4] at (axis cs:" + xLatex + "," + yLatex + ") {};");
              }

              else if (e.getClass().getSimpleName().equals(StableEnrichmentType.class.getSimpleName())) {
                if (((StableEnrichmentType) e).getEnrich() instanceof CrackEnrichmentMode1) {
                  System.out.println("\\node[fill= red" + ",circle,scale=0.4] at (axis cs:" + xLatex + "," + yLatex + ") {};");
                }

              }
            }
          }

        }
      }

      System.out.println("\\end{axis}\n" + "      \\end{tikzpicture}\n" + "    \n" + "     \\label{energyGFEM}\n" + " \\caption{Iteration " + iter + " }");

      System.out.println(" \\end{center}\n" + "  \\end{figure}\n");
    }

    else {

      if (this.isMesh20()) {

        System.out.println("\\begin{figure}\n" + "       \\begin{center}\n" + "    \\begin{tikzpicture}\n" + "         \\begin{axis}[height=10cm, width=10cm, grid=none,\n"
            + "            view={0}{90},   \n" + "           xmin= 0.0, xmax=20.0,      \n" + "      ymin=0.0, ymax=20.0,\n" + "      ticks = none,\n" + "      axis lines = none,  \n"
            + "      xticklabels={},\n" + "      yticklabels={},\n" + "                    enlargelimits=true,\n" + "            axis on top,\n" + "            point meta min=-4.0,\n"
            + "            point meta max=1.6,\n" + "                   ]\n" + "%        \\addplot [matrix plot*,point meta=explicit] file [meta=index 2] {temp2.dat};\n" + "        \n"
            + "        %Crack:\n" + "            \\draw [red,thick](axis cs:-0.5,9.5) -- (axis cs:9.5,9.5); \n" + "            \n" + "            %Elements edges:\n" + "        \n"
            + "      \\draw [black](axis cs:-0.5,-0.5) -- (axis cs:-0.5,19.5); \n" + "     \\draw [black](axis cs:0.5,-0.5) -- (axis cs:0.5,19.5); \n"
            + "     \\draw [black](axis cs:1.5,-0.5) -- (axis cs:1.5,19.5); \n" + "     \\draw [black](axis cs:2.5,-0.5) -- (axis cs:2.5,19.5); \n"
            + "      \\draw [black](axis cs:3.5,-0.5) -- (axis cs:3.5,19.5); \n" + "       \\draw [black](axis cs:4.5,-0.5) -- (axis cs:4.5,19.5); \n"
            + "       \\draw [black](axis cs:5.5,-0.5) -- (axis cs:5.5,19.5); \n" + "     \\draw [black](axis cs:6.5,-0.5) -- (axis cs:6.5,19.5); \n"
            + "     \\draw [black](axis cs:7.5,-0.5) -- (axis cs:7.5,19.5); \n" + "     \\draw [black](axis cs:8.5,-0.5) -- (axis cs:8.5,19.5); \n"
            + "      \\draw [black](axis cs:9.5,-0.5) -- (axis cs:9.5,19.5); \n" + "       \\draw [black](axis cs:10.5,-0.5) -- (axis cs:10.5,19.5); \n"
            + "           \\draw [black](axis cs:11.5,-0.5) -- (axis cs:11.5,19.5); \n" + "     \\draw [black](axis cs:12.5,-0.5) -- (axis cs:12.5,19.5); \n"
            + "      \\draw [black](axis cs:13.5,-0.5) -- (axis cs:13.5,19.5); \n" + "       \\draw [black](axis cs:14.5,-0.5) -- (axis cs:14.5,19.5); \n"
            + "       \\draw [black](axis cs:15.5,-0.5) -- (axis cs:15.5,19.5); \n" + "     \\draw [black](axis cs:16.5,-0.5) -- (axis cs:16.5,19.5); \n"
            + "     \\draw [black](axis cs:17.5,-0.5) -- (axis cs:17.5,19.5); \n" + "     \\draw [black](axis cs:18.5,-0.5) -- (axis cs:18.5,19.5); \n"
            + "      \\draw [black](axis cs:19.5,-0.5) -- (axis cs:19.5,19.5); \n" + "  \n" + "           \n" + "            \\draw [black](axis cs:-0.5,-0.5) -- (axis cs:19.5,-0.5);       \n"
            + "        \\draw [black](axis cs:-0.5,0.5) -- (axis cs:19.5,0.5); \n" + "     \\draw [black](axis cs:-0.5,1.5) -- (axis cs:19.5,1.5); \n"
            + "      \\draw [black](axis cs:-0.5,2.5) -- (axis cs:19.5,2.5); \n" + "       \\draw [black](axis cs:-0.5,3.5) -- (axis cs:19.5,3.5); \n"
            + "        \\draw [black](axis cs:-0.5,4.5) -- (axis cs:19.5,4.5); \n" + "         \\draw [black](axis cs:-0.5,5.5) -- (axis cs:19.5,5.5); \n"
            + "          \\draw [black](axis cs:-0.5,6.5) -- (axis cs:19.5,6.5); \n" + "           \\draw [black](axis cs:-0.5,7.5) -- (axis cs:19.5,7.5); \n"
            + "      \\draw [black](axis cs:-0.5,8.5) -- (axis cs:19.5,8.5); \n" + "       \\draw [black](axis cs:-0.5,9.5) -- (axis cs:19.5,9.5); \n"
            + "        \\draw [black](axis cs:-0.5,10.5) -- (axis cs:19.5,10.5); \n" + "         \\draw [black](axis cs:-0.5,11.5) -- (axis cs:19.5,11.5); \n"
            + "          \\draw [black](axis cs:-0.5,12.5) -- (axis cs:19.5,12.5); \n" + "           \\draw [black](axis cs:-0.5,13.5) -- (axis cs:19.5,13.5); \n"
            + "        \\draw [black](axis cs:-0.5,14.5) -- (axis cs:19.5,14.5); \n" + "         \\draw [black](axis cs:-0.5,15.5) -- (axis cs:19.5,15.5); \n"
            + "          \\draw [black](axis cs:-0.5,16.5) -- (axis cs:19.5,16.5); \n" + "           \\draw [black](axis cs:-0.5,17.5) -- (axis cs:19.5,17.5); \n"
            + "      \\draw [black](axis cs:-0.5,18.5) -- (axis cs:19.5,18.5); \n" + "       \\draw [black](axis cs:-0.5,19.5) -- (axis cs:19.5,19.5); ");

      }

      else {
        if (this.isMesh10()) {
          System.err.println("\\begin{figure}\n" + "       \\begin{center}\n" + "    \\begin{tikzpicture}\n" + "         \\begin{axis}[height=10cm, width=10cm, grid=none,\n"
              + "            view={0}{90},   \n" + "           xmin= 0.0, xmax=20.0,      \n" + "      ymin=0.0, ymax=20.0,\n" + "      ticks = none,\n" + "      axis lines = none,  \n"
              + "      xticklabels={},\n" + "      yticklabels={},\n" + "                    enlargelimits=true,\n" + "            axis on top,\n" + "            point meta min=-4.0,\n"
              + "            point meta max=1.6,\n" + "                   ]\n" + "%        \\addplot [matrix plot*,point meta=explicit] file [meta=index 2] {temp2.dat};\n" + "        \n"
              + "        %Crack:\n" + "            \\draw [red,thick](axis cs:-0.5,9.5) -- (axis cs:9.5,9.5); \n" + "            \n" + "            %Elements edges:\n" + "        \n"
              + "      \\draw [black](axis cs:-0.5,-0.5) -- (axis cs:-0.5,19.5); \n" + "    \n" + "     \\draw [black](axis cs:1.5,-0.5) -- (axis cs:1.5,19.5); \n" + "   \n"
              + "      \\draw [black](axis cs:3.5,-0.5) -- (axis cs:3.5,19.5); \n" + "      \n" + "       \\draw [black](axis cs:5.5,-0.5) -- (axis cs:5.5,19.5); \n" + "    \n"
              + "     \\draw [black](axis cs:7.5,-0.5) -- (axis cs:7.5,19.5); \n" + "     \n" + "      \\draw [black](axis cs:9.5,-0.5) -- (axis cs:9.5,19.5); \n" + "       \n"
              + "           \\draw [black](axis cs:11.5,-0.5) -- (axis cs:11.5,19.5); \n" + "    \n" + "      \\draw [black](axis cs:13.5,-0.5) -- (axis cs:13.5,19.5); \n" + "       \n"
              + "       \\draw [black](axis cs:15.5,-0.5) -- (axis cs:15.5,19.5); \n" + "     \n" + "     \\draw [black](axis cs:17.5,-0.5) -- (axis cs:17.5,19.5); \n" + "    \n"
              + "      \\draw [black](axis cs:19.5,-0.5) -- (axis cs:19.5,19.5); \n" + "  \n" + "           \n" + "            \\draw [black](axis cs:-0.5,-0.5) -- (axis cs:19.5,-0.5);       \n"
              + "       \n" + "     \\draw [black](axis cs:-0.5,1.5) -- (axis cs:19.5,1.5); \n" + "     \n" + "       \\draw [black](axis cs:-0.5,3.5) -- (axis cs:19.5,3.5); \n" + "        \n"
              + "         \\draw [black](axis cs:-0.5,5.5) -- (axis cs:19.5,5.5); \n" + "          \n" + "           \\draw [black](axis cs:-0.5,7.5) -- (axis cs:19.5,7.5); \n" + "     \n"
              + "       \\draw [black](axis cs:-0.5,9.5) -- (axis cs:19.5,9.5); \n" + "      \n" + "         \\draw [black](axis cs:-0.5,11.5) -- (axis cs:19.5,11.5); \n" + "          \n"
              + "           \\draw [black](axis cs:-0.5,13.5) -- (axis cs:19.5,13.5); \n" + "        \n" + "         \\draw [black](axis cs:-0.5,15.5) -- (axis cs:19.5,15.5); \n" + "           \n"
              + "           \\draw [black](axis cs:-0.5,17.5) -- (axis cs:19.5,17.5); \n" + "      \n" + "       \\draw [black](axis cs:-0.5,19.5) -- (axis cs:19.5,19.5); ");
        }
      }

      ArrayList<Node> nodesList = this.getGlobalLocalDataManager().getGlobalModel().getNodesList();

      for (Node node : nodesList) {

        IPoint3d point = node.getPoint();
        double x = point.getX();
        double y = point.getY();

        double xLatex = -0.5 + 20 * x;
        double yLatex = -0.5 + 20 * y;

        int order = node.getPolynomialOrder();

        String color = null;

        if (order > 0) {
          if (order == 1) {
            color = "azul";
          } else if (order == 2) {
            color = "verde";
          } else if (order == 3) {
            color = "laranja";
          }

          System.out.println("\\node[fill=" + color + ",circle,scale=0.7] at (axis cs:" + xLatex + "," + yLatex + ") {};");
          ArrayList<EnrichmentType> enrich = node.getArrayNodeValues(node.ENRICHMENT_TYPE);

          if (!enrich.isEmpty()) {
            for (EnrichmentType e : enrich) {
              if (e.getClass().getSimpleName().equals(CrackEnrichmentMode1.class.getSimpleName())) {
                System.out.println("\\node[fill= red" + ",circle,scale=0.3] at (axis cs:" + xLatex + "," + yLatex + ") {};");
              }

              else if (e.getClass().getSimpleName().equals(StableEnrichmentType.class.getSimpleName())) {
                if (((StableEnrichmentType) e).getEnrich() instanceof CrackEnrichmentMode1) {
                  System.out.println("\\node[fill= red" + ",circle,scale=0.3] at (axis cs:" + xLatex + "," + yLatex + ") {};");
                }

              }
            }
          }
        }
        //
        else {
          ArrayList<EnrichmentType> enrich = node.getArrayNodeValues(node.ENRICHMENT_TYPE);

          if (!enrich.isEmpty()) {
            for (EnrichmentType e : enrich) {
              if (e.getClass().getSimpleName().equals(CrackEnrichmentMode1.class.getSimpleName())) {
                System.out.println("\\node[fill= red" + ",circle,scale=0.7] at (axis cs:" + xLatex + "," + yLatex + ") {};");
              }

              else if (e.getClass().getSimpleName().equals(StableEnrichmentType.class.getSimpleName())) {
                if (((StableEnrichmentType) e).getEnrich() instanceof CrackEnrichmentMode1) {
                  System.out.println("\\node[fill= red" + ",circle,scale=0.7] at (axis cs:" + xLatex + "," + yLatex + ") {};");
                }

              }
            }
          }
        }
      }
      //

      System.out.println("\\end{axis}\n" + "      \\end{tikzpicture}\n" + "    \n" + "     \\label{energyGFEM}\n" + " \\caption{Iteration " + iter + " }");

      System.out.println(" \\end{center}\n" + "  \\end{figure}\n");
    }

  }

  @Override
  public void setUpLocalProblem() {
    localSetuper.setUpLocalProblem();
    manageLocalListening();
  }

  @Override
  public void setUpEnrichedGlobalProblem() {
    globalSetuper.setUpEnrichedGlobalProblem();
  }

  public int getStepNumber() {
    return stepNumber;
  }

  public void setStepNumber(int stepNumber) {
    this.stepNumber = stepNumber;
  }

  @Override
  public void solveLocalProblem() {
    // TODO Auto-generated method stub

  }

  @Override
  public void solveEnrichedGlobalProblem() {
    // TODO Auto-generated method stub

  }

  /**
   * Sets elements that contains a kink inside.
   * 
   * @param listOfCracks List of discontinuities
   * @author Bruna Caroline
   */
  public void setUpElmsWithKinks(ArrayList<NewLefmCrackGrowthByGfem> listOfCracks) {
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
            System.out.println("Verifyied KINK INSIDE on element " + elem.getLabel());
          } else {
            elem.setFullyDivided(true);
            elem.setKinkInside(true);
            elem.setElementValues(NewLefmCrackGrowthByGfem.ELM_KINK_POINT, kink);
            System.out.println("Set KINK INSIDE on element " + elem.getLabel());
            int[] integrationOrder = { 24, 24, 0 };
            ((ParametricElement) elem).setIntegrationOrder(integrationOrder);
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

    for (int i = 0; i < (listOfCracks.size() - 1); i++) {
      oldNodesHeaviside = listOfCracks.get(i).getEnrichedNodesByHeaviside();
      ArrayList<Node> oldNodesCrackLastPoint = listOfCracks.get(i + 1).getEnrichedNodesByCrackEnrLastPoint();

      ArrayList<Node> nodesToBeEnrichedFirstCrackPoint = new ArrayList<Node>();
      ArrayList<Node> nodesToBeEnrichedLastCrackPoint = new ArrayList<Node>();

      if (oldNodesCrackLastPoint.size() > 0) {
        for (int j = 0; j < listOfCracks.get(i + 1).getElemDiscontinuity().size(); j++) {
          if (listOfCracks.get(i + 1).getElemDiscontinuity().get(j).isKinkInside()) {
            for (int k = 0; k < listOfCracks.get(i + 1).getElemDiscontinuity().get(j).getIncidence().size(); k++) {
              Node node = listOfCracks.get(i + 1).getElemDiscontinuity().get(j).getIncidence().get(k).getNode();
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
        }
      } else {
        nodesToBeEnrichedWithHeaviside.clear();
        oldNodesHeaviside2 = listOfCracks.get(i + 1).getEnrichedNodesByHeaviside();

        for (int j = 0; j < listOfCracks.get(i + 1).getElemDiscontinuity().size(); j++) {
          if (listOfCracks.get(i + 1).getElemDiscontinuity().get(j).isKinkInside()) {
            for (int k = 0; k < listOfCracks.get(i + 1).getElemDiscontinuity().get(j).getIncidence().size(); k++) {
              Node node = listOfCracks.get(i + 1).getElemDiscontinuity().get(j).getIncidence().get(k).getNode();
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
  }

} // end class
