package br.ufmg.dees.insane.solution.globallocal.simulationmanager;

import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.NewLefmCrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.CrackEnrichmentMode1;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.CrackEnrichmentMode2;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.notifications.OutputEvent;

import java.util.ArrayList;
import java.util.ListIterator;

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

  // END ATTRIBUTES

  // # BEGIN METHODS #z

  /**
   * This method runs the GFEM crack propagation.
   * 
   * @author Gabriela Fonseca and Humberto Monteiro
   */
  @Override
  public void execute() {

    long startTime = System.currentTimeMillis();

    // LOOP OVER CRACK PROPAGATION STEPS

    for (int stepNumber = 0; stepNumber < this.getCrackPropagationSteps(); stepNumber++) {

      this.stepNumber = stepNumber;

      System.out.println("\n---------------------------------------------");
      System.out.println("----  Crack Propagation Step Number " + (stepNumber + 1) + "   ----");
      System.out.println("---------------------------------------------");

      if (this.stepNumber == 0) {
        if (this.getInitialThirdPoint() == null) {
          this.addInitialNotch();
        } else {
          this.addInitialNotches();
        }

      }

      this.solveGlobalProblem();

      NewLefmCrackGrowthByGfem lastCrack = ((GFemModel) this.getGlobalLocalDataManager().getGlobalModel()).getDiscontinuitiesNewLefmCrack().get(1);
      lastCrack.calculateStressIntensityFactors();
      System.out.println("KI = " + lastCrack.getSifsSecondCrackTip().get(0));
      System.out.println("KII = " + lastCrack.getSifsSecondCrackTip().get(1));

      sendMessage();

      // crack.update();

      long endTime = System.currentTimeMillis();

      System.out.println("\nTotal time (s) = " + (endTime - startTime) / 1000);

    }

  }

  /**
   * Executes the solution of Global-Local Cycles - until the convergence of kI.
   * 
   * @author Gabriela Fonseca
   */

  /**
   * Runs the first stage of a Linear Global-Local analysis.
   * 
   * @author Gabriela Fonseca and Humberto Monteiro
   */
  @Override
  public void solveGlobalProblem() {

    System.out.println("\nSolving Global Problem");

    this.setUpGlobalProblem();

    Model globalModel = globalLocalDataManager.getGlobalModel();

    globalAssembler.setModel(globalModel);

    globalSolution.setAssembler(globalAssembler);
    globalSolution.setLoadCombination(globalModel.getLoadCombination("LoadCombination1"));
    globalSolution.setSolverType(this.getGlobalSolverType());

    try {

      globalSolution.execute();
      globalSolution.update(globalSolution, OutputEvent.CURRENT_SOLUTION);

    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  /**
   * Adds the initial notch of a LEFM Crack Propagation analysis.
   *
   * @author Gabriela Fonseca
   */
  public void addInitialNotch() {

    Model model = this.getGlobalLocalDataManager().getGlobalModel();
    NewLefmCrackGrowthByGfem firstCrack = new NewLefmCrackGrowthByGfem(this.getInitialFirstPoint(), this.getInitialSecondPoint(), "D0", model, this.getInitialFirstTheta(),
        this.getInitialSecondTheta(), this.getFracModes(), this.getInteractIntegRadiusMultiplier(), this.getSingleOrDoubleCrackTip(), this.getCrackIncrement(), true, false, 0.0, this.isOnlyOD(),
        false, false, false, false);

    ((GFemModel) model).getDiscontinuitiesNewLefmCrack().add(firstCrack);
    ((GFemModel) model).setDiscontinuityType(NewLefmCrackGrowthByGfem.class.getSimpleName());

    firstCrack.setLastCrack(true);
    firstCrack.buildNotch();
  }

  /**
   * Adds the initial notch of a LEFM Crack Propagation analysis.
   *
   * @author Gabriela Fonseca
   */
  public void addInitialNotches() {

    Model model = this.getGlobalLocalDataManager().getGlobalModel();
    NewLefmCrackGrowthByGfem firstCrack = new NewLefmCrackGrowthByGfem(this.getInitialFirstPoint(), this.getInitialSecondPoint(), "D0", model, this.getInitialFirstTheta(),
        this.getInitialSecondTheta(), this.getFracModes(), this.getInteractIntegRadiusMultiplier(), this.getSingleOrDoubleCrackTip(), this.getCrackIncrement(), this.isSubdivisionIntegration(), false,
        0.0, this.isOnlyOD(), false, false, false, false);

    firstCrack.setLastCrack(false);

    // Correcting the crack tip:
    ArrayList<Double> thirdPointDouble = new ArrayList<Double>(3);
    thirdPointDouble.add(this.getInitialThirdPoint().getX());
    thirdPointDouble.add(this.getInitialThirdPoint().getY());
    thirdPointDouble.add(this.getInitialThirdPoint().getZ());

    CrackEnrichmentMode1 crakEnrichmentModeI = firstCrack.getEnrichmentCrack1LastPoint();
    crakEnrichmentModeI.setInitialPoint(thirdPointDouble);
    crakEnrichmentModeI.setTheta0(this.getInitialThirdTheta());

    CrackEnrichmentMode2 crakEnrichmentModeII = firstCrack.getEnrichmentCrack2LastPoint();
    crakEnrichmentModeII.setInitialPoint(thirdPointDouble);
    crakEnrichmentModeII.setTheta0(this.getInitialThirdTheta());

    ((GFemModel) model).getDiscontinuitiesNewLefmCrack().add(firstCrack);
    ((GFemModel) model).setDiscontinuityType(NewLefmCrackGrowthByGfem.class.getSimpleName());

    firstCrack.buildNotch();

    NewLefmCrackGrowthByGfem secondCrack = new NewLefmCrackGrowthByGfem(this.getInitialSecondPoint(), this.getInitialThirdPoint(), "D1", model, this.getInitialSecondTheta(),
        this.getInitialThirdTheta(), this.getFracModes(), this.getInteractIntegRadiusMultiplier(), this.getSingleOrDoubleCrackTip(), this.getCrackIncrement(), this.isSubdivisionIntegration(), false,
        0.0, this.isOnlyOD(), false, false, false, false);

    secondCrack.setLastCrack(true);
    ((GFemModel) model).getDiscontinuitiesNewLefmCrack().add(secondCrack);
    secondCrack.buildNotch();

  }

  @Override
  public void setUpGlobalProblem() {
    globalSetuper.setUpGlobalProblem();
    manageGlobalListening();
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
