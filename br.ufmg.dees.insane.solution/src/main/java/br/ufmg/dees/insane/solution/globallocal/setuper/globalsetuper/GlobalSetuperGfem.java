package br.ufmg.dees.insane.solution.globallocal.setuper.globalsetuper;

import br.ufmg.dees.insane.analysismodel.GFemAnalysisModel;
import br.ufmg.dees.insane.analysismodel.PlaneStrain;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.assembler.GFemAssembler;
import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.GlobalLocalDegeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementLine;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.NewLefmCrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.CrackEnrichmentMode1;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.CrackEnrichmentMode2;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.DiscontinuousEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.GlobalLocalEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.NewGlobalLocalEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.PolynomialEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.StableEnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape;
import br.ufmg.dees.insane.model.gfemmodel.shape.NewEnrichedShape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.IntPointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * This class prepares (sets-up) a particularly GFEM model, known as global
 * model, in the so-called Global-Local Analysis.
 * <p>
 * Different methods are called for the first and third stages of Global-Local
 * Analysis.
 * <p>
 * *NOTE*: Works only for two-dimensional problems.
 *
 * @see GlobalSetuper
 * @author Humberto Monteiro and Gabriela Fonseca
 */
public class GlobalSetuperGfem extends GlobalSetuper {

  // # BEGIN GLOBAL SETUPER METHODS #

  /**
   * This method sets up the GFEM global model of the first stage of
   * Global-Local Analysis.
   * 
   * @author Gabriela Fonseca
   */
  @Override
  public void setUpGlobalProblem() {

    // Setar isTransferRecov neste mÈtodo para aproveitar o loop
    this.setLocalElementsStage1();
    this.setStep1();

  }

  /**
   * This method sets up the GFEM dual global model.
   * 
   * @author Gabriela Fonseca
   */
  public void setUpDualGlobalProblem() {

    ((GFemModel) this.simulationManager.getGlobalLocalDataManager().getDualGlobalModel()).setDualProblem(true);
    this.setDualLocalElementsStage1();
    this.setDualStep1();

    // Setting the key: GFemElement.DUAL_PROBLEM_ELEMENT:
    this.setInteractionIntegralElements();

  }

  /**
   * Sets the elements involved in the interaction integral calculation of the
   * dual problem.
   */
  public void setInteractionIntegralElements() {

    Model dualGlobalModel = this.getGlobalLocalSimulationManager().getGlobalLocalDataManager().getDualGlobalModel();

    NewLefmCrackGrowthByGfem crack = ((GFemModel) dualGlobalModel).getDiscontinuitiesNewLefmCrack().get(0);
    IPoint3d crackTipPoint = crack.getLastPoint();

    double e = dualGlobalModel.getMaterialsList().get(0).getMaterialValues(Material.ELASTICITY);
    double poisson = dualGlobalModel.getMaterialsList().get(0).getMaterialValues(Material.POISSON);
    double radiusMultiplier = this.simulationManager.getInteractIntegRadiusMultiplier();

    double radius = this.getRadius();
    for (Element element : dualGlobalModel.getElementsList()) {

      int cont = 0;

      for (int i = 0; i < element.getIncidence().size(); i++) {

        double xp = element.getIncidence().get(i).getX();
        double yp = element.getIncidence().get(i).getY();

        double rad = Math.sqrt(Math.pow((crackTipPoint.getX() - xp), 2) + Math.pow((crackTipPoint.getY() - yp), 2));

        if (rad <= radius) {
          cont++;

        }
      }

      if (cont > 0 && cont != element.getIncidence().size()) {
//        System.out.println(element.getLabel());

        ((GFemElement) element).setElementValues(GFemElement.DUAL_PROBLEM_ELEMENT, true);

        // Usados no problem driver, para conseguir calcular o vetor Ep usando
        // os dados da trinca (precisam estar dentro do elemento):
        ((GFemElement) element).setElementValues(GFemElement.MATERIAL_E, e);
        ((GFemElement) element).setElementValues(GFemElement.MATERIAL_POISSON, poisson);
        ((GFemElement) element).setElementValues(GFemElement.CRACK, crack);
        ((GFemElement) element).setElementValues(GFemElement.RADIUS_MULTIPLIER, radiusMultiplier);
      }
    }

  }

  public double getRadius() {

    // Aqui n„o tem problema pegar o crack tip element do modelo primal:
    Element e = this.getCrackTipElement();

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

    double radius = diameter * this.simulationManager.getInteractIntegRadiusMultiplier();

    return radius;
  }

  public Element getCrackTipElement() {

    Element crackTipElement = null;

    ListIterator<Element> elements = this.getGlobalLocalSimulationManager().getGlobalLocalDataManager().getDualGlobalModel().getElementsList().listIterator();
    IPoint3d crackTipPoint = ((GFemModel) this.getGlobalLocalSimulationManager().getGlobalLocalDataManager().getDualGlobalModel()).getDiscontinuitiesNewLefmCrack().get(0).getLastPoint();

    while (elements.hasNext()) {
      Element element = elements.next();
      if (ComputationalGeometry.isPointInOrOnPolygon(new IPoint3d(crackTipPoint.getX(), crackTipPoint.getY()), element.getVertices())) {
        crackTipElement = element;
        break;
      }
    }
    return crackTipElement;
  }

  /**
   * This method prepares the local model to be solved in each iteration of the
   * adaptivity procedure.
   * 
   * @author Gabriela Fonseca
   */
  public void setUpGlobalProblemAdaptivity() {
    this.removeDegenerations();

  }

  /**
   * This method sets up the GFEM global model of the third stage of
   * Global-Local Analysis.
   * 
   * @author Gabriela Fonseca
   */
  @Override
  public void setUpEnrichedGlobalProblem() {

    // Removes the crack enrichment functions in the enriched global problem:

    // if (this.simulationManager.isAdaptiveLEFMAnalysis() ||
    // this.simulationManager.isAdaptiveLocalModel()) {
    // this.removeCrackEnrichments();
    // }

    this.setLocalElementsStage3();

    this.getAllEnrichedGlobalNodes();

    System.out.println("\nNÛs globais enriquecidos: " + simulationManager.getGlobalEnrichedNodes().size() + "\n");

    // for (Node n : simulationManager.getGlobalEnrichedNodes()) {
    // System.out.println(n.getLabel());
    // }

    this.createGlDofs();
    this.setGlobalLocalEnrichment();
    this.setStep3();
    this.removeDegenerations();

    // this.setGlobalElement(); // - HM
  }

  /**
   * This method sets up the GFEM global model of the third stage of
   * Global-Local Analysis.
   * 
   * @author Gabriela Fonseca
   */
  public void setUpEnrichedGlobalProblemCycles() {

    System.out.println("\nNÛs globais enriquecidos: " + simulationManager.getGlobalEnrichedNodes().size() + "\n");

    // for (Node n : simulationManager.getGlobalEnrichedNodes()) {
    // System.out.println(n.getLabel());
    // }

    this.createGlDofs();
    this.setGlobalLocalEnrichment();
    this.setStep3();
    this.removeDegenerations();

    // this.setGlobalElement(); // - HM
  }

  /**
   * Fills the "LOCAL_ELEMENTS" field for the global model's elements in the
   * first stage of Global-Local analysis. Each global element is defined as his
   * own local element.
   * 
   * @author Gabriela Fonseca
   */
  public void setLocalElementsStage1() {

    for (Element globalElement : simulationManager.getGlobalLocalDataManager().getGlobalModel().getElementsList()) {

      // Por enquanto, seta true em todos os elementos globais. Para evitar de
      // procurar quais elementos est√£o no contorno.
      if (this.simulationManager.isImposeAsymptoticSolution()) {

        ((GFemElement) globalElement).setAsymptoticProblemBoundaryConditions(true);
        ((GFemElement) globalElement).setMode(this.simulationManager.getMode());
      }

      // Cauchy b.c.:
      if (simulationManager.isTransferRecovSolution()) {
        ((GFemElement) globalElement).setTransferRecovSolution(true);
      }

      if (simulationManager.isTransferDiscontinuousStresses()) {
        ((GFemElement) globalElement).setTransferDiscontinuousStresses(true);
      }

      if (simulationManager.isTransferAverageStresses()) {
        ((GFemElement) globalElement).setTransferAverageStresses(true);
        ArrayList<Element> neighbors = this.getNeighbors(globalElement);
        ((Element) globalElement).setElementValues(GFemElement.NEIGHBORS, neighbors);
      }

      // if (simulationManager.isTransferExactStresses()) {
      // ((GFemElement) globalElement).setTransferExactStresses(true);
      // }

      // Setting the local elements:
      ArrayList<Element> localElements = new ArrayList<Element>();

      localElements.add(globalElement);
      ((Element) globalElement).setElementValues("LOCAL_ELEMENTS", localElements);

    }

  }

  /**
   * Fills the "LOCAL_ELEMENTS" field for the dual global model's elements in
   * the first stage of Global-Local analysis. Each global element is defined as
   * his own local element.
   * 
   * @author Gabriela Fonseca
   */
  public void setDualLocalElementsStage1() {

    for (Element globalElement : simulationManager.getGlobalLocalDataManager().getDualGlobalModel().getElementsList()) {

      // Por enquanto, seta true em todos os elementos globais. Para evitar de
      // procurar quais elementos est√£o no contorno.
      // if (this.simulationManager.isImposeAsymptoticSolution()) {
      //
      // ((GFemElement)
      // globalElement).setAsymptoticProblemBoundaryConditions(true);
      // ((GFemElement)
      // globalElement).setMode(this.simulationManager.getMode());
      // }
      //
      // // Cauchy b.c.:
      // if (simulationManager.isTransferRecovSolution()) {
      // ((GFemElement) globalElement).setTransferRecovSolution(true);
      // }
      //
      // if (simulationManager.isTransferDiscontinuousStresses()) {
      // ((GFemElement) globalElement).setTransferDiscontinuousStresses(true);
      // }
      //
      // if (simulationManager.isTransferAverageStresses()) {
      // ((GFemElement) globalElement).setTransferAverageStresses(true);
      // ArrayList<Element> neighbors = this.getNeighbors(globalElement);
      // ((Element) globalElement).setElementValues(GFemElement.NEIGHBORS,
      // neighbors);
      // }

      // if (simulationManager.isTransferExactStresses()) {
      // ((GFemElement) globalElement).setTransferExactStresses(true);
      // }

      // Setting the local elements:
      ArrayList<Element> localElements = new ArrayList<Element>();

      localElements.add(globalElement);
      ((Element) globalElement).setElementValues("LOCAL_ELEMENTS", localElements);
      


    }

  }

  /**
   * Fills the "LOCAL_ELEMENTS" field for the global model's elements in the
   * third stage of Global-Local analysis. If the global element has local
   * elements associated with it, the global element is no longer defined as his
   * own local element.
   * <p>
   * *NOTE*: This method does not consider the possibility of overlapping local
   * problems.
   * 
   * @author Gabriela Fonseca
   */
  public void setLocalElementsStage3() {

    for (Element global : simulationManager.getGlobalLocalDataManager().getGlobalModel().getElementsList()) {

      if (this.simulationManager.isImposeAsymptoticSolution()) {

        ((GFemElement) global).setAsymptoticProblemBoundaryConditions(true);
        ((GFemElement) global).setMode(this.simulationManager.getMode());
      }

      ArrayList<Element> localElements = new ArrayList<Element>();
      int cont = 0;

      for (Model localModel : simulationManager.getGlobalLocalDataManager().getLocalModelsList()) {

        for (Element localElement : localModel.getElementsList()) {

          Element globalElement = (Element) localElement.getElementValues(GFemElement.GLOBAL_ELEMENT);

          if (globalElement.getLabel().equals(global.getLabel())) {
            cont++;
            localElements.add(localElement);
            global.setElementValues(GFemElement.LOCAL_ELEMENTS, localElements);

          }
        }

      }
      if (cont == 0) {
        localElements.add(global);
        global.setElementValues(GFemElement.LOCAL_ELEMENTS, localElements);

      }

      // // APROVEITANDO O LOOP: Cauchy
      // ArrayList<Element> neighbors = this.getNeighbors(global);
      //
      // ((Element) global).setElementValues(GFemElement.NEIGHBORS, neighbors);
    }
  }

  /**
   * Returns the global nodes to be enriched with the Global-Local enrichement
   * function.
   * <p>
   * *NOTE*: All nodes inside the adaptive local problem polygon are selected.
   * 
   * @author Gabriela Fonseca
   */
  public void getAllEnrichedGlobalNodes() {

    // In the A2 Gupta strategy the nodes to be enriched are selected in
    // "getGlobalElementsAdaptiveTestsA1_A2"

    if (!this.simulationManager.isA2Gupta()) {

      ArrayList<Node> globalEnrichedNodes = new ArrayList<Node>();
      ArrayList<Element> localDomain = this.simulationManager.getGlobalLocalDataManager().getLocalDomain();

      Model globalModel = this.simulationManager.getGlobalLocalDataManager().getGlobalModel();

      ArrayList<Node> nodesList = globalModel.getNodesList();

      for (Node globalNode : nodesList) {
        int cont = 0;

        ArrayList<Element> cloud = this.simulationManager.getGlobalLocalDataManager().getNodeCloud(globalNode, globalModel);

        int numberOfCloudElements = cloud.size();

        for (Element cloudElement : cloud) {
          if (localDomain.contains(cloudElement)) {
            cont++;
          }
        }

        if (cont == numberOfCloudElements) {
          globalEnrichedNodes.add(globalNode);
        }
      }

      simulationManager.setGlobalEnrichedNodes(globalEnrichedNodes);
    }

    // PRESCRIBED LOCAL DOMAIN:
    // if (!simulationManager.isAdaptiveLocalModel() &&
    // !simulationManager.isAdaptiveLEFMAnalysis()) {
    //
    // ArrayList<IPoint3d> polygonVertices = ((LocalSetuperGfem)
    // simulationManager.getLocalProblemSetuper()).getLocalProblemPolygon();
    //
    // // GMF Global Elements
    // // ArrayList<Element> globalElementsForLocalModel = ((LocalSetuperGfem)
    // //
    // simulationManager.getLocalProblemSetuper()).getGlobalElementsForLocalModel();
    // ArrayList<Element> globalElementsForLocalModel =
    // simulationManager.getGlobalLocalDataManager().getLocalDomain();
    //
    // for (Element globalElement : globalElementsForLocalModel) {
    //
    // for (int i = 0; i < globalElement.getIncidence().size(); i++) {
    //
    // Node globalNode = globalElement.getIncidence().get(i).getNode();
    //
    // // Select all nodes of globalElementsForGlobalModel located
    // // completely
    // // inside the polygon - clouds entirely within the local domain.
    //
    // if (ComputationalGeometry.isPointInPolygonByRayCast2(polygonVertices,
    // globalNode)) {
    //
    // if (!globalEnrichedNodes.contains(globalNode)) {
    // globalEnrichedNodes.add(globalNode);
    //
    // }
    //
    // }
    //
    // ArrayList<Element> cloud =
    // simulationManager.getGlobalLocalDataManager().getGlobalNodeCloud(globalNode);
    // int cont = 0;
    // for (Element cloudGlobalElement : cloud) {
    // if (!globalElementsForLocalModel.contains(cloudGlobalElement)) {
    // cont++;
    // }
    // }
    // if (cont == 0) {
    // if (!globalEnrichedNodes.contains(globalNode)) {
    // globalEnrichedNodes.add(globalNode);
    //
    // }
    // }
    //
    // }
    //
    // }
    //
    // simulationManager.setGlobalEnrichedNodes(globalEnrichedNodes);
    // }

  }

  /**
   * Creates two additional degrees of freedom for the global nodes enriched
   * with the Global-Local enrichment function.
   * <p>
   * *NOTE*: Works only for two-dimensional models.
   * 
   * @author Gabriela Fonseca
   */
  public void createGlDofs() {

    for (Node globalEnrichedNode : simulationManager.getGlobalEnrichedNodes()) {

      for (Node globalNode : simulationManager.getGlobalLocalDataManager().getGlobalModel().getNodesList()) {

        if (globalNode.getLabel().equals(globalEnrichedNode.getLabel())) {

          // DOF labels

          StringPointValues newDofLabel = new StringPointValues();

          for (int i = 0; i < globalNode.getNodeValues(Node.DOF_LABELS).getSize(); i++) {
            String dof = globalNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(i);
            newDofLabel.addPointValue(dof);
          }

          String gl1 = new String("gl1");
          String gl2 = new String("gl2");
          newDofLabel.addPointValue(gl1);
          newDofLabel.addPointValue(gl2);
          globalNode.setNodeValues(Node.DOF_LABELS, newDofLabel);

          // Restraints
          BooleanPointValues newRestraints = new BooleanPointValues();

          for (int j = 0; j < globalNode.getNodeValues(Node.RESTRAINTS).getSize(); j++) {
            Boolean r = globalNode.getNodeValues(Node.RESTRAINTS).getBooleanPointValue().get(j);
            newRestraints.addPointValue(r);
          }

          newRestraints.addPointValue(false);
          newRestraints.addPointValue(false);
          globalNode.setNodeValues(Node.RESTRAINTS, newRestraints);

          // Stiffness (Coefficient C)

          if (globalNode.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
            DoublePointValues newStiffness = new DoublePointValues();
            for (int j = 0; j < globalNode.getNodeValues(Node.COEFFICIENTS_C).getSize(); j++) {
              Double s = globalNode.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue().get(j);
              newStiffness.addPointValue(s);
            }

            newStiffness.addPointValue(0.0);
            newStiffness.addPointValue(0.0);
            globalNode.setNodeValues(Node.COEFFICIENTS_C, newStiffness);

          }

          // Pre-displacements

          if (globalNode.nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
            DoublePointValues newPreDip = new DoublePointValues();
            for (int j = 0; j < globalNode.getNodeValues(Node.PRE_STATE_VARIABLE).getSize(); j++) {
              Double pD = globalNode.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue().get(j);
              newPreDip.addPointValue(pD);
            }

            newPreDip.addPointValue(0.0);
            newPreDip.addPointValue(0.0);
            globalNode.setNodeValues(Node.PRE_STATE_VARIABLE, newPreDip);
          }

          // Nodal Loads

          for (int j = 0; j < simulationManager.getGlobalLocalDataManager().getGlobalModel().getLoadingList().size(); j++) {
            if (simulationManager.getGlobalLocalDataManager().getGlobalModel().getLoadingList().get(j).getNodalValues().containsKey(globalNode)) {
              for (int k = 0; k < globalNode.getNodeValues(Node.DOF_LABELS).getSize(); k++) {
                simulationManager.getGlobalLocalDataManager().getGlobalModel().getLoadingList().get(j).getNodalValues().get(globalNode).addPointValue(0.0);
              }
            }
          }
        }
      }

    }
  }

  /**
   * Erases the additional degreees of freedom for the global nodes enriched
   * with the Global-Local enrichment function. This method recalculates the
   * nodal displacements - @see eraseGlobalLocalDofs().
   * 
   * @author Mohammad Malekan - modified by Gabriela Fonseca
   */
  public void eraseGlobalLocalDofs2() {

    GFemElement e = (GFemElement) simulationManager.getGlobalLocalDataManager().getGlobalModel().getElementsList().get(0);
    IMatrix cN = e.getLocalCartesianNodalCoordsMatrix();
    int problemDimension = cN.getNumCol();

    for (int i = 0; i < simulationManager.getGlobalLocalDataManager().getGlobalModel().getNumberOfNodes(); i++) {
      ArrayList<Node> globalEnrichedNodes = simulationManager.getGlobalEnrichedNodes();

      for (int j = 0; j < globalEnrichedNodes.size(); j++) {
        if (simulationManager.getGlobalLocalDataManager().getGlobalModel().getNodesList().get(i).getLabel().equals(globalEnrichedNodes.get(j).getLabel())) {
          Node currentNode = simulationManager.getGlobalLocalDataManager().getGlobalModel().getNode(globalEnrichedNodes.get(j).getLabel());

          // Storing the enrichment matrix:

          ArrayList<EnrichmentType> enrichmentArray = currentNode.getArrayNodeValues(Node.ENRICHMENT_TYPE);
          int numberOfEnrichTypes = enrichmentArray.size();

          GFemElement auxElemGlobal = null;
          boolean stop = false;
          for (int k = 0; k < simulationManager.getGlobalLocalDataManager().getGlobalModel().getElementsList().size(); k++) {
            for (int l = 0; l < simulationManager.getGlobalLocalDataManager().getGlobalModel().getElementsList().get(k).getIncidence().size(); l++) {
              if (simulationManager.getGlobalLocalDataManager().getGlobalModel().getElementsList().get(k).getIncidence().get(l).getNode().equals(currentNode)) {
                auxElemGlobal = (GFemElement) simulationManager.getGlobalLocalDataManager().getGlobalModel().getElementsList().get(k);
                stop = true;
                break;
              }
            }
            if (stop) {
              break;
            }
          }

          ListIterator<GFemElement> le = ((ArrayList<GFemElement>) auxElemGlobal.getElementValues(GFemElement.LOCAL_ELEMENTS)).listIterator();
          stop = false;
          GFemElement auxElement = null;
          do {
            auxElement = le.next();
            for (int k = 0; k < auxElement.getIncidence().size(); k++) {
              double x = currentNode.getCoords()[0];
              double y = currentNode.getCoords()[1];
              double z = currentNode.getCoords()[2];
              if (auxElement.getIncidence().get(k).getNode().getCoords()[0] == x && auxElement.getIncidence().get(k).getNode().getCoords()[1] == y
                  && auxElement.getIncidence().get(k).getNode().getCoords()[2] == z) {
                stop = true;
                break;
              }
            }
          } while (le.hasNext() && !stop);

          IVector nodalDispFromLocalElement = this.giveMeDisplacement(currentNode.getCoords(), auxElement);
          int numberOfNodalDofLabels = currentNode.getNumberOfDegreesOfFreedom();
          DoublePointValues stateVariable = new DoublePointValues();

          if (numberOfEnrichTypes == 1) {
            // this node has only globalLocal enrichment function
            if (problemDimension == 2) {

              StringPointValues newDofLabel = new StringPointValues();
              String dof1 = currentNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(0);
              String dof2 = currentNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(1);
              newDofLabel.addPointValue(dof1);
              newDofLabel.addPointValue(dof2);
              currentNode.setNodeValues(Node.DOF_LABELS, newDofLabel);

              // add restraints
              BooleanPointValues newRestraints = new BooleanPointValues();
              for (int k = 0; k < numberOfNodalDofLabels - 2; k++) {
                newRestraints.addPointValue(currentNode.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(k));
              }
              currentNode.setNodeValues(Node.RESTRAINTS, newRestraints);

              ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();
              currentNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);

              double stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
              // nodal enriched displacement
              double glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 2);
              double finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(0);
              stateVariable.addDoublePointValue(0, finalNodalDisp);

              // 2nd dof
              stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
              glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 1);
              finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(1);
              stateVariable.addDoublePointValue(1, finalNodalDisp);

              currentNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);
              // ((DoublePointValues)
              // currentNode.getNodeValues().get(Node.STATE_VARIABLE)).addPointValue(finalNodalDisp1);
              // currentNode.setNodeValues(Node.STATE_VARIABLE,
              // finalNodalDisp);
              // currentNode.addNodeValues("STATE_VARIABLE", stateVariable);

            }
            if (problemDimension == 3) {
              StringPointValues newDofLabel = new StringPointValues();
              String dof1 = currentNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(0);
              String dof2 = currentNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(1);
              String dof3 = currentNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(2);
              newDofLabel.addPointValue(dof1);
              newDofLabel.addPointValue(dof2);
              newDofLabel.addPointValue(dof3);
              currentNode.setNodeValues(Node.DOF_LABELS, newDofLabel);

              double stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
              // nodal enriched displacement
              double glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 3);
              double finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(0);
              stateVariable.addDoublePointValue(0, finalNodalDisp);

              // 2nd dof
              stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
              glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 2);
              finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(1);
              stateVariable.addDoublePointValue(1, finalNodalDisp);

              // 3rd dof
              stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(2);
              glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 1);
              finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(2);
              stateVariable.addDoublePointValue(2, finalNodalDisp);

              currentNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);

              // add restraints
              BooleanPointValues newRestraints = new BooleanPointValues();
              for (int k = 0; k < numberOfNodalDofLabels - 3; k++) {
                newRestraints.addPointValue(currentNode.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(k));
              }
              currentNode.setNodeValues(Node.RESTRAINTS, newRestraints);

              ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();
              currentNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);
            }
          } else {
            StringPointValues newDofLabel = new StringPointValues();
            // there are other enrichment types along with global-local
            // enrichment for this node
            if (problemDimension == 2) {

              String dof1 = currentNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(0);
              String dof2 = currentNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(1);
              newDofLabel.addPointValue(dof1);
              newDofLabel.addPointValue(dof2);
              for (int k = 2; k < numberOfNodalDofLabels; k++) {
                if (!currentNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k).equals("gl1") && !currentNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k).equals("gl2")) {
                  newDofLabel.addPointValue(currentNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k));
                }
              }

              currentNode.setNodeValues(Node.DOF_LABELS, newDofLabel);

              double stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
              // nodal enriched displacement
              double glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 2);
              double finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(0);
              stateVariable.addDoublePointValue(0, finalNodalDisp);

              // 2nd dof
              stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
              glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 1);
              finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(1);
              stateVariable.addDoublePointValue(1, finalNodalDisp);

              for (int k = 2; k < numberOfNodalDofLabels - 2; k++) {
                stateVariable.addDoublePointValue(k, currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k));
              }

              currentNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);

              // add restraints
              BooleanPointValues newRestraints = new BooleanPointValues();
              for (int k = 0; k < numberOfNodalDofLabels - 2; k++) {
                newRestraints.addPointValue(currentNode.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(k));
              }
              currentNode.setNodeValues(Node.RESTRAINTS, newRestraints);

            }
            if (problemDimension == 3) {
              String dof1 = currentNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(0);
              String dof2 = currentNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(1);
              String dof3 = currentNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(3);
              newDofLabel.addPointValue(dof1);
              newDofLabel.addPointValue(dof2);
              newDofLabel.addPointValue(dof3);
              for (int k = 3; k < numberOfNodalDofLabels; k++) {
                if (!currentNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k).equals("gl1") && !currentNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k).equals("gl2")
                    && !currentNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k).equals("gl3")) {
                  newDofLabel.addPointValue(currentNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k));
                }
              }
              currentNode.setNodeValues(Node.DOF_LABELS, newDofLabel);

              double stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
              // nodal enriched displacement
              double glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 3);
              double finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(0);
              stateVariable.addDoublePointValue(0, finalNodalDisp);

              // 2nd dof
              stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
              glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 2);
              finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(1);
              stateVariable.addDoublePointValue(1, finalNodalDisp);

              // 3rd dof
              stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(2);
              glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 1);
              finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(2);
              stateVariable.addDoublePointValue(2, finalNodalDisp);

              for (int k = 3; k < numberOfNodalDofLabels - 3; k++) {
                stateVariable.addDoublePointValue(k, currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k));
              }

              currentNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);

              // add restraints
              BooleanPointValues newRestraints = new BooleanPointValues();
              for (int k = 0; k < numberOfNodalDofLabels - 3; k++) {
                newRestraints.addPointValue(currentNode.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(k));
              }
              currentNode.setNodeValues(Node.RESTRAINTS, newRestraints);
            }

            ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();
            for (int k = 0; k < numberOfEnrichTypes; k++) {
              if (!enrichmentArray.get(k).getLabel().equals(GlobalLocalEnrichment.class.getSimpleName()) && !enrichmentArray.get(k).getLabel().equals("StableGlobalLocalEnrichment")) {
                newEnrichmentArray.add(enrichmentArray.get(k));
              }
            }
            currentNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);
          }
        }
      }
    }
  }

  /**
   * Returns a vector containing the displacements of the element "e" evaluated
   * at the point of interest "b".
   * 
   * @author Mohammad Malekan - modified by Gabriela Fonseca
   * @param b Cartesian coordinates of the point of interest.
   * @param e The element.
   * @return IVector containing the displacements.
   */
  public IVector giveMeDisplacement(double[] b, GFemElement e) {

    GFemElement e2 = e;

    if (((GFemElement) e).isStep3()) {
      e2 = ((GFemElement) e.getElementValues(GFemElement.GLOBAL_ELEMENT));
      e2.setElementValues(GFemElement.STEP_GL, 2);
    }
    double[] g = e.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
    double[] nodalDisplacementOnDouble = e.getStateVariables();
    IVector displacement = null;
    IMatrix shapeFunction = ((EnrichedShape) e.getShape()).getShapeFunction(g, e);
    IMatrix cN = e.getLocalCartesianNodalCoordsMatrix();
    IMatrix localDerivates = new IMatrix(IMatrix.identity(3));
    IMatrix shapeFunc = e.getAnalysisModel().getStateVariablesOperator(localDerivates, shapeFunction, cN);
    int problemDimension = cN.getNumCol();
    //
    if (problemDimension == 2) {

      IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
      for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
        nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
        nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
      }
      IMatrix shapeF = ((EnrichedShape) e.getShape()).getShapeFunction(g, e);
      displacement = shapeF.mulDiagonal(nodalDisplacement);

    } else if (problemDimension == 3) {
      IVector nodalDisplacementOnDoubleVec = new IVector(nodalDisplacementOnDouble);
      displacement = shapeFunc.mul(nodalDisplacementOnDoubleVec);
    }
    if (((GFemElement) e).isStep3()) {
      e2.setElementValues(GFemElement.STEP_GL, 3);
    }
    return displacement;
  }

  /**
   * Erases the additional degreees of freedom for the global nodes enriched
   * with the Global-Local enrichment function.
   * <p>
   * This method must be called before the start of a new Global-Local cycle.
   * 
   * @author Mohammad Malekan - modified by Gabriela Fonseca
   */
  public void eraseGlobalLocalDofs() {

    ArrayList<Node> globalEnrichedNodes = simulationManager.getGlobalEnrichedNodes();

    for (Node globalNode : simulationManager.getGlobalLocalDataManager().getGlobalModel().getNodesList()) {

      for (Node globalEnrichedNode : globalEnrichedNodes) {
        if (globalNode.getLabel().equals(globalEnrichedNode.getLabel())) {

          Node currentNode = simulationManager.getGlobalLocalDataManager().getGlobalModel().getNode(globalEnrichedNode.getLabel());

          ArrayList<EnrichmentType> enrichmentArray = currentNode.getArrayNodeValues(Node.ENRICHMENT_TYPE);
          int numberOfEnrichTypes = enrichmentArray.size();

          int numberOfNodalDofLabels = currentNode.getNumberOfDegreesOfFreedom();
          DoublePointValues stateVariable = new DoublePointValues();

          if (numberOfEnrichTypes == 1) {

            StringPointValues newDofLabel = new StringPointValues();

            String dof1 = currentNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(0);
            String dof2 = currentNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(1);
            newDofLabel.addPointValue(dof1);
            newDofLabel.addPointValue(dof2);

            currentNode.setNodeValues(Node.DOF_LABELS, newDofLabel);

            BooleanPointValues newRestraints = new BooleanPointValues();
            for (int k = 0; k < numberOfNodalDofLabels - 2; k++) {
              newRestraints.addPointValue(currentNode.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(k));
            }

            currentNode.setNodeValues(Node.RESTRAINTS, newRestraints);

            ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();

            currentNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);

            // 1st dof
            double stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);

            stateVariable.addDoublePointValue(0, stateVar);

            // 2nd dof
            stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
            stateVariable.addDoublePointValue(1, stateVar);

            currentNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);

          } else {
            StringPointValues newDofLabel = new StringPointValues();

            String dof1 = currentNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(0);
            String dof2 = currentNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(1);
            newDofLabel.addPointValue(dof1);
            newDofLabel.addPointValue(dof2);

            for (int k = 2; k < numberOfNodalDofLabels; k++) {
              if (!currentNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k).equals("gl1") && !currentNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k).equals("gl2")) {
                newDofLabel.addPointValue(currentNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k));
              }
            }
            currentNode.setNodeValues(Node.DOF_LABELS, newDofLabel);

            // 1st dof
            double stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
            stateVariable.addDoublePointValue(0, stateVar);

            // 2nd dof
            stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
            stateVariable.addDoublePointValue(1, stateVar);
            ;

            for (int k = 2; k < numberOfNodalDofLabels - 2; k++) {
              stateVariable.addDoublePointValue(k, currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k));
            }

            currentNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);

            BooleanPointValues newRestraints = new BooleanPointValues();

            for (int k = 0; k < numberOfNodalDofLabels - 2; k++) {
              newRestraints.addPointValue(currentNode.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(k));
            }
            currentNode.setNodeValues(Node.RESTRAINTS, newRestraints);

          }

          ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();
          for (int k = 0; k < numberOfEnrichTypes; k++) {

            if (!enrichmentArray.get(k).getLabel().equals(GlobalLocalEnrichment.class.getSimpleName())) {
              newEnrichmentArray.add(enrichmentArray.get(k));
            }
          }
          currentNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);
        }
      }
    }
  }

  /**
   * This method adds the Global-Local enrichment to the global enriched nodes.
   * 
   * @author Gabriela Fonseca
   */
  public void setGlobalLocalEnrichment() {

    ArrayList<Node> globalEnrichedNodes = simulationManager.getGlobalEnrichedNodes();

    for (Node globalNode : globalEnrichedNodes) {

      EnrichmentType enrichmentGl = new GlobalLocalEnrichment();
      enrichmentGl.setLabel(GlobalLocalEnrichment.class.getSimpleName());

      ArrayList<EnrichmentType> enrichmentArray = globalNode.getArrayNodeValues(Node.ENRICHMENT_TYPE);

      ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();

      if (!enrichmentArray.isEmpty()) {
        for (EnrichmentType enrichmentType : enrichmentArray) {
          newEnrichmentArray.add(enrichmentType);
        }
      }

      if (simulationManager.isStableGlobalLocalEnrichment()) {

        StableEnrichmentType stableGl = new StableEnrichmentType(enrichmentGl);
        stableGl.setLocalModel(simulationManager.getGlobalLocalDataManager().getLocalModelsList().get(0));
        newEnrichmentArray.add(stableGl);

      } else {

        newEnrichmentArray.add(enrichmentGl);
      }

      globalNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);

    }

  }

  /**
   * Sets the value "3" in the key "STEP_GL" for the elements of the third stage
   * of Global-Local analysis.
   * 
   * @author Gabriela Fonseca
   */
  public void setStep3() {

    for (Element globalElement : simulationManager.getGlobalLocalDataManager().getGlobalModel().getElementsList()) {

      globalElement.setElementValues(GFemElement.STEP_GL, 3);

    }
  }

  /**
   * Sets the value "1" in the key "STEP_GL" for the elements of initial global
   * problem
   * 
   * @author Gabriela Fonseca
   */
  public void setStep1() {

    for (Element globalElement : simulationManager.getGlobalLocalDataManager().getGlobalModel().getElementsList()) {

      globalElement.setElementValues(GFemElement.STEP_GL, 1);

    }
  }

  /**
   * Sets the value "1" in the key "STEP_GL" for the elements of initial global
   * problem
   * 
   * @author Gabriela Fonseca
   */
  public void setDualStep1() {

    for (Element globalElement : simulationManager.getGlobalLocalDataManager().getDualGlobalModel().getElementsList()) {

      globalElement.setElementValues(GFemElement.STEP_GL, 1);

    }
  }

  /**
   * This method removes the cloned degenerations from the global elements. This
   * is necessary when the third stage of Global-Local analysis is started -
   * GfemElement "init()" method will be called again.
   * 
   * @author Gabriela Fonseca
   */
  public void removeDegenerations() {

    Model globalModel = simulationManager.getGlobalLocalDataManager().getGlobalModel();

    for (Element globalElement : globalModel.getElementsList()) {

      ArrayList<Degeneration> degList = globalElement.getDegenerations();
      Degeneration deg = degList.get(0);
      degList.clear();
      // The list will contain only one degeneration - to be cloned later in the
      // "init()" method of
      // GfemElement class.
      degList.add(deg);

    }

  }

  /**
   * This method removes the cloned degenerations from the global elements. This
   * is necessary when the third stage of Global-Local analysis is started -
   * GfemElement "init()" method will be called again.
   * 
   * @author Gabriela Fonseca
   */
  public void removeDegenerationsDualProblem() {

    Model globalModel = simulationManager.getGlobalLocalDataManager().getDualGlobalModel();

    for (Element globalElement : globalModel.getElementsList()) {

      ArrayList<Degeneration> degList = globalElement.getDegenerations();
      Degeneration deg = degList.get(0);
      degList.clear();
      // The list will contain only one degeneration - to be cloned later in the
      // "init()" method of
      // GfemElement class.
      degList.add(deg);

    }

  }

  /**
   * Sets the value "2" in the key "STEP_GL" for the elements of the third stage
   * of Global-Local analysis.
   * 
   * @author Gabriela Fonseca
   */
  public void setStep2() {

    for (Element globalElement : simulationManager.getGlobalLocalDataManager().getGlobalModel().getElementsList()) {

      globalElement.setElementValues(GFemElement.STEP_GL, 2);

    }
  }

  /**
   * This method adds the Global-Local enrichment to the global enriched nodes.
   * 
   * @author Gabriela Fonseca
   */
  public void setGlobalLocalEnrichment1() {

    ArrayList<Node> globalEnrichedNodes = simulationManager.getGlobalEnrichedNodes();

    for (Node globalNode : globalEnrichedNodes) {

      EnrichmentType enrichmentGl = new NewGlobalLocalEnrichment();
      enrichmentGl.setLabel(GlobalLocalEnrichment.class.getSimpleName());

      ArrayList<EnrichmentType> enrichmentArray = globalNode.getArrayNodeValues(Node.ENRICHMENT_TYPE);

      ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();

      for (EnrichmentType enrichmentType : enrichmentArray) {
        newEnrichmentArray.add(enrichmentType);

      }

      newEnrichmentArray.add(enrichmentGl);
      globalNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);

    }

  }

  /**
   * Returns a vector containing the displacements of the local element
   * evaluated at the point of interest using not nested integration.
   * 
   * @author Phillipe Alves - modified by Larissa Novelli
   * @param coords Coordinates of the point where the displacements will be
   *          evaluated.
   * @param localElement The local element from with the displacementes are
   *          taken.
   * @return displacement A displacement vector.
   */
  public IVector giveMeDisplacement2(double[] coords, Element localElement) {

    double[] g = localElement.getNaturalCoords(new IPoint3d(coords[0], coords[1])).getCoords();
    double[] nodalDisplacementOnDouble = localElement.getStateVariables();
    IVector displacement = null;

    IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);

    for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
      nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
      nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
    }

    IMatrix shapeF = ((NewEnrichedShape) localElement.getShape()).getShapeFunction(g, localElement, localElement);
    displacement = shapeF.mulDiagonal(nodalDisplacement);

    return displacement;
  }

  /**
   * Returns a vector containing the displacements of local model of a global
   * node.
   * 
   * @author Larissa Novelli
   * @param globalNode Global node.
   * @return displacement A displacement vector.
   */
  public IVector getLocalDisplacementsOfGlobalNode(Node globalNode) {

    ArrayList<Element> localElements = simulationManager.getGlobalLocalDataManager().getLocalElementsOfGlobalNode(globalNode);
    Element localElement = localElements.get(0);
    IVector displacement = giveMeDisplacement2(globalNode.getCoords(), localElement);

    return displacement;
  }

  /**
   * Returns the physical vector of a vector. This method refer the equation: u
   * = N*d + N*L*b, where L is the local displacement.
   * 
   * @author Larissa Novelli
   * @param vector Not physical vector.
   * @return v2 Physical Vector.
   */
  public IVector getPhysicalVector(IVector vector) {
    ArrayList<Double> physicalV = new ArrayList<Double>();
    ListIterator<Node> nodes = simulationManager.getGlobalLocalDataManager().getGlobalModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      Node globalNode = nodes.next();

      int problemDimension = 2;
      // caso 2D
      if (problemDimension == 2) {
        int eq1 = globalNode.getNodeValues(Node.EQUATIONS).getIntPointValue(0);
        if (eq1 > 0) {
          double u = vector.getElement(eq1 - 1);
          for (int i = 2; i < globalNode.getNumberOfDegreesOfFreedom(); i++) {
            if (globalNode.getNodeValues(Node.DOF_LABELS).getStringPointValue(i).equalsIgnoreCase("gl1")) {
              int eq = globalNode.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
              double b = vector.getElement(eq - 1);
              double deslx = this.getLocalDisplacementsOfGlobalNode(globalNode).getElement(0);
              u += deslx * b;
            }
          }
          physicalV.add(u);
        }
        int eq2 = globalNode.getNodeValues(Node.EQUATIONS).getIntPointValue(1);
        if (eq2 > 0) {
          double v = vector.getElement(eq2 - 1);
          for (int i = 2; i < globalNode.getNumberOfDegreesOfFreedom(); i++) {
            if (globalNode.getNodeValues(Node.DOF_LABELS).getStringPointValue(i).equalsIgnoreCase("gl2")) {
              int eq = globalNode.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
              double b = vector.getElement(eq - 1);
              double desly = this.getLocalDisplacementsOfGlobalNode(globalNode).getElement(1);
              v += desly * b;
            }
          }
          physicalV.add(v);
        }
      }
    }
    IVector v2 = new IVector(physicalV.size());
    for (int i = 0; i < physicalV.size(); i++) {
      v2.setElement(i, physicalV.get(i));
    }
    return (v2);
  }

  /**
   * Fills the "LOCAL_ELEMENT" and "GLOBAL_ELEMENT" fields in the
   * GlobalLocalDegeneration.
   * 
   * @author Larissa Novelli
   */
  public void setLocalandGlobalElementInTheDegenerationGlobal() {

    for (Element globalElement : simulationManager.getGlobalLocalDataManager().getGlobalModel().getElementsList()) {
      for (Degeneration globalLocaldegeneration : globalElement.getDegenerations()) {
        IVector nCgC = globalElement.getCartesianPointCoords(globalLocaldegeneration.getRepresentation().getNaturalcoords().toDouble());
        IPoint3d point = new IPoint3d();
        double x = nCgC.getElement(0);
        double y = nCgC.getElement(1);
        double z = nCgC.getElement(2);
        point.setX(x);
        point.setY(y);
        point.setZ(z);
        ArrayList<Element> localElements = simulationManager.getGlobalLocalDataManager().getLocalElementsOfPoint3D(point);
        if (localElements.size() != 0) {
          Element localElement = localElements.get(0);
          ((GlobalLocalDegeneration) globalLocaldegeneration).setDegenerationElements(GlobalLocalDegeneration.LOCAL_ELEMENT, localElement);
        }

        ((GlobalLocalDegeneration) globalLocaldegeneration).setDegenerationElements(GlobalLocalDegeneration.GLOBAL_ELEMENT, globalElement);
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
  public void removeDegenerationsReferExtraInitGlobalModel() {

    Model globalModel = simulationManager.getGlobalLocalDataManager().getGlobalModel();

    for (Element globalElement : globalModel.getElementsList()) {

      ArrayList<Degeneration> degList = globalElement.getDegenerations();
      ArrayList<Degeneration> newDegList = new ArrayList<Degeneration>();

      int numberDegOriginal = ((GFemElement) globalElement).getIntegrationOrder()[0] * ((GFemElement) globalElement).getIntegrationOrder()[1];
      for (int i = 0; i < numberDegOriginal; i++) {
        newDegList.add(degList.get(i));
      }
      degList.clear();
      for (int i = 0; i < numberDegOriginal; i++) {
        degList.add(newDegList.get(i));
      }
    }
  }

  public void setGlobalElement() {
    for (Element element : simulationManager.getGlobalLocalDataManager().getAllGlobalElements()) {
      element.setElementValues(GFemElement.GLOBAL_ELEMENT, element);
    }
  }

  /**
   * Removes the Crack Enrichments and the Heaviside function of the enriched
   * global problem.
   * 
   * @author Gabriela Fonseca
   */
  public void removeCrackEnrichments() {

    GFemModel globalModel = (GFemModel) simulationManager.getGlobalLocalDataManager().getGlobalModel();

    // Removing the cracks from the global model:
    globalModel.getDiscontinuitiesNewLefmCrack().clear();

    // 1) CrackEnrichments LastPoint

    // for (Node enrichedNode : crack.getEnrichedNodesByCrackEnrLastPoint()) {

    for (Node globalNode : simulationManager.getGlobalLocalDataManager().getGlobalModel().getNodesList()) {

      ArrayList<EnrichmentType> enrichmentArray = globalNode.getArrayNodeValues(Node.ENRICHMENT_TYPE);

      for (EnrichmentType enrich : enrichmentArray) {

        // 1 CrackEnrichmentMode1

        if (enrich instanceof CrackEnrichmentMode1) {

          int numberOfNodalDofLabels = globalNode.getNumberOfDegreesOfFreedom();
          DoublePointValues stateVariable = new DoublePointValues();

          StringPointValues newDofLabel = new StringPointValues();

          // Dx
          String dof1 = globalNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(0);
          // Dy
          String dof2 = globalNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(1);

          newDofLabel.addPointValue(dof1);
          newDofLabel.addPointValue(dof2);

          for (int k = 2; k < numberOfNodalDofLabels; k++) {

            // Removing only the dof labels related to CrackEnrichmentMode1

            // if
            // (!globalNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k).equals(crack.getLabel()
            // + "-crackEnrModeILastP-" + dof1)
            // &&
            // !globalNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k).equals(crack.getLabel()
            // + "-crackEnrModeILastP-" + dof2)
            // &&
            // !globalNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k).equals(crack.getLabel()
            // + "-crackEnrModeIILastP-" + dof1)
            // &&
            // !globalNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k).equals(crack.getLabel()
            // + "-crackEnrModeIILastP-" + dof2)) {

            if (!globalNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k).contains("-crackEnrModeILastP")
                && !globalNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k).contains("-crackEnrModeIFirstP")) {

              newDofLabel.addPointValue(globalNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k));
            }
          }
          globalNode.setNodeValues(Node.DOF_LABELS, newDofLabel);

          // 1st dof
          double stateVar = globalNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
          stateVariable.addDoublePointValue(0, stateVar);

          // 2nd dof
          stateVar = globalNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
          stateVariable.addDoublePointValue(1, stateVar);
          ;

          // numberOfNodalDofLabels - 2: CrackEnrichment adds 2 dofs

          for (int k = 2; k < numberOfNodalDofLabels - 2; k++) {
            stateVariable.addDoublePointValue(k, globalNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k));
          }

          globalNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);

          BooleanPointValues newRestraints = new BooleanPointValues();

          for (int k = 0; k < numberOfNodalDofLabels - 2; k++) {
            newRestraints.addPointValue(globalNode.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(k));
          }

          globalNode.setNodeValues(Node.RESTRAINTS, newRestraints);

          ArrayList<EnrichmentType> enrichmentArray2 = globalNode.getArrayNodeValues(Node.ENRICHMENT_TYPE);

          ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();
          for (int k = 0; k < enrichmentArray2.size(); k++) {

            EnrichmentType auxEnr = enrichmentArray2.get(k);

            if (!auxEnr.getClass().equals(CrackEnrichmentMode1.class)) {
              newEnrichmentArray.add(auxEnr);
            }
          }
          globalNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);

          IntPointValues equations = new IntPointValues();
          globalNode.setNodeValues(Node.EQUATIONS, equations);

        } else

        // 2) CrackEnrichmentMode2

        if (enrich instanceof CrackEnrichmentMode2) {

          int numberOfNodalDofLabels = globalNode.getNumberOfDegreesOfFreedom();
          DoublePointValues stateVariable = new DoublePointValues();

          StringPointValues newDofLabel = new StringPointValues();

          // Dx
          String dof1 = globalNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(0);
          // Dy
          String dof2 = globalNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(1);

          newDofLabel.addPointValue(dof1);
          newDofLabel.addPointValue(dof2);

          for (int k = 2; k < numberOfNodalDofLabels; k++) {

            // Removing only the dof labels related to CrackEnrichmentMode2

            if (!globalNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k).contains("-crackEnrModeIILastP")
                && !globalNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k).contains("-crackEnrModeIIFirstP")) {

              newDofLabel.addPointValue(globalNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k));
            }
          }
          globalNode.setNodeValues(Node.DOF_LABELS, newDofLabel);

          // 1st dof
          double stateVar = globalNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
          stateVariable.addDoublePointValue(0, stateVar);

          // 2nd dof
          stateVar = globalNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
          stateVariable.addDoublePointValue(1, stateVar);
          ;

          // numberOfNodalDofLabels - 2: CrackEnrichment adds 2 dofs

          for (int k = 2; k < numberOfNodalDofLabels - 2; k++) {
            stateVariable.addDoublePointValue(k, globalNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k));
          }

          globalNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);

          BooleanPointValues newRestraints = new BooleanPointValues();

          for (int k = 0; k < numberOfNodalDofLabels - 2; k++) {
            newRestraints.addPointValue(globalNode.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(k));
          }
          globalNode.setNodeValues(Node.RESTRAINTS, newRestraints);

          ArrayList<EnrichmentType> enrichmentArray2 = globalNode.getArrayNodeValues(Node.ENRICHMENT_TYPE);

          ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();
          for (int k = 0; k < enrichmentArray2.size(); k++) {

            EnrichmentType auxEnr = enrichmentArray2.get(k);

            if (!auxEnr.getClass().equals(CrackEnrichmentMode2.class)) {
              newEnrichmentArray.add(auxEnr);
            }
          }
          globalNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);

        }

        else

        // 3) Heaviside function

        if (enrich instanceof DiscontinuousEnrichment) {

          int numberOfNodalDofLabels = globalNode.getNumberOfDegreesOfFreedom();
          DoublePointValues stateVariable = new DoublePointValues();

          StringPointValues newDofLabel = new StringPointValues();

          // Dx
          String dof1 = globalNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(0);
          // Dy
          String dof2 = globalNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(1);

          newDofLabel.addPointValue(dof1);
          newDofLabel.addPointValue(dof2);

          for (int k = 2; k < numberOfNodalDofLabels; k++) {

            // Removing only the dof labels related to CrackEnrichmentModeI and
            // ModeII
            if (!globalNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k).contains("-discEnr-")) {
              newDofLabel.addPointValue(globalNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k));
            }
          }
          globalNode.setNodeValues(Node.DOF_LABELS, newDofLabel);

          // 1st dof
          double stateVar = globalNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
          stateVariable.addDoublePointValue(0, stateVar);

          // 2nd dof
          stateVar = globalNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
          stateVariable.addDoublePointValue(1, stateVar);
          ;

          // numberOfNodalDofLabels - 2: Heaviside function adds 2
          // dofs

          for (int k = 2; k < numberOfNodalDofLabels - 2; k++) {
            stateVariable.addDoublePointValue(k, globalNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k));
          }

          globalNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);

          BooleanPointValues newRestraints = new BooleanPointValues();

          for (int k = 0; k < numberOfNodalDofLabels - 2; k++) {
            newRestraints.addPointValue(globalNode.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(k));
          }
          globalNode.setNodeValues(Node.RESTRAINTS, newRestraints);

          ArrayList<EnrichmentType> enrichmentArray2 = globalNode.getArrayNodeValues(Node.ENRICHMENT_TYPE);

          ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();
          for (int k = 0; k < enrichmentArray2.size(); k++) {
            EnrichmentType auxEnr = enrichmentArray.get(k);

            if (!auxEnr.getClass().equals(DiscontinuousEnrichment.class)) {
              newEnrichmentArray.add(enrichmentArray.get(k));
            }
          }
          globalNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);

        }

      }

      // System.out.println("N” " + globalNode.getLabel());

      // for(EnrichmentType e
      // :globalNode.getArrayNodeValues(Node.ENRICHMENT_TYPE)) {
      // System.out.println(e.getLabel());
      //
      // }
      //
      //
      // System.out.println(globalNode.getNodeValues(Node.DOF_LABELS).getStringPointValue());

    }

    // # END GLOBAL SETUPER METHODS #
  }

  /**
   * Returns the elements around the specified element.
   * 
   * @author Gabriela Fonseca
   * @param element the desired element
   * @return the elements that share one edge with the desired element
   */
  public ArrayList<Element> getNeighbors(Element element) {
    ArrayList<Element> neighbors = new ArrayList<Element>();

    ArrayList<ElementLine> elementEdgesList = element.getShape().getLines(element.getIncidence());

    Model globalModel = this.simulationManager.getGlobalLocalDataManager().getGlobalModel();

    // For each edge of the current element
    for (ElementLine edge : elementEdgesList) {
      // Loop over the elements list

      for (Element auxElement : globalModel.getElementsList()) {

        // Loop over the edges list:
        ArrayList<ElementLine> auxElementEdgesList = auxElement.getShape().getLines(auxElement.getIncidence());
        for (ElementLine auxEdge : auxElementEdgesList) {

          if (edge.getNodes().get(0).equals(auxEdge.getNodes().get(0)) || edge.getNodes().get(0).equals(auxEdge.getNodes().get(1)) || edge.getNodes().get(1).equals(auxEdge.getNodes().get(0))
              || edge.getNodes().get(1).equals(auxEdge.getNodes().get(1))) {

            if (!neighbors.contains(auxElement) && element.getLabel() != auxElement.getLabel()) {
              neighbors.add(auxElement);

              break;
            }

          }

        }

      }

      // HalfEdgeDataStructure elementHeds =
      // this.simulationManager.getGlobalLocalDataManager().getElementHalfEdgeDataStructure(element);
      // LinkedList<Edge> elementEdgesList = elementHeds.getEdgesList();
      //
      // ArrayList<Element> elementNeighbors = new ArrayList<Element>();
      // ArrayList<Face> faceNeighbors = new ArrayList<Face>();
      //
      //
      // HalfEdgeDataStructure modelHeds =
      // this.simulationManager.getGlobalLocalDataManager().getModelHalfEdgeDataStructure(this.simulationManager.getGlobalLocalDataManager().getGlobalModel());
      //
      // LinkedList<Face> facesList = modelHeds.getFacesList();
      //
      // for(Face face: facesList) {
      //
      // LinkedList<Edge> edgesList = modelHeds.getEdges(face);
      //
      // for(Edge edge: edgesList) {
      //
      // for(Edge elementEdge: elementEdgesList) {
      //
      // if( edge.isSimilarTo(elementEdge)) {
      // if(!faceNeighbors.contains(face)) {
      // faceNeighbors.add(face);
      // }
      //
      // }
      // }
      // }
      //
      //
      // }
    }

    return neighbors;
  }

  /**
   * Returns the global nodes to be enriched with the Global-Local enrichement
   * function.
   * <p>
   * *NOTE*: All nodes inside the adaptive local problem polygon are selected.
   * 
   * @author Gabriela Fonseca
   */
  public ArrayList<Node> getAllEnrichedGlobalNodesLins2019() {

    ArrayList<Node> globalEnrichedNodes = new ArrayList<Node>();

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

      // Atravessados pela trinca
      if (x >= 0.0) {
        if (checkXSup > 0.0 || Math.abs(checkXSup) < 1e-6) {  // x<=0.5
          if (checkYInf > 0.0 || Math.abs(checkYInf) < 1e-6) { // y>=0.5-h
            if (checkYSup > 0.0 || Math.abs(checkYSup) < 1e-6) { // y<=0.5+h
              if (!globalEnrichedNodes.contains(node)) {
                globalEnrichedNodes.add(node);
                // System.out.println(node.getLabel());
              }
            }

          }

        }
      }

      if (x >= xEsq && x <= xDir) {
        if (y >= yInf && y <= ySup) {

          if (!globalEnrichedNodes.contains(node)) {
            globalEnrichedNodes.add(node);
            // System.out.println(node.getLabel());
          }

        }
      }
    }
    return globalEnrichedNodes;
  }

  /**
   * This method creates polynomial enrichment functions to be used in the
   * adaptivity procedure.
   * 
   * @author Gabriela Fonseca
   */
  public void createPolynomialEnrichments() {
    PolynomialEnrichment poly1 = new PolynomialEnrichment();
    PolynomialEnrichment poly2 = new PolynomialEnrichment();
    PolynomialEnrichment poly3 = new PolynomialEnrichment();

    ArrayList<Integer> enrichmentParametersX_1 = new ArrayList<Integer>();
    ArrayList<Integer> enrichmentParametersY_1 = new ArrayList<Integer>();
    ArrayList<Integer> enrichmentParametersZ_1 = new ArrayList<Integer>();

    ArrayList<Integer> enrichmentParametersX_2 = new ArrayList<Integer>();
    ArrayList<Integer> enrichmentParametersY_2 = new ArrayList<Integer>();
    ArrayList<Integer> enrichmentParametersZ_2 = new ArrayList<Integer>();

    ArrayList<Integer> enrichmentParametersX_3 = new ArrayList<Integer>();
    ArrayList<Integer> enrichmentParametersY_3 = new ArrayList<Integer>();
    ArrayList<Integer> enrichmentParametersZ_3 = new ArrayList<Integer>();

    // POLY 1 para obter P2 completo: x, y, xy
    poly1.setLabel("Poly1");

    enrichmentParametersX_1.add(1);
    enrichmentParametersX_1.add(0);
    enrichmentParametersX_1.add(1);

    enrichmentParametersY_1.add(0);
    enrichmentParametersY_1.add(1);
    enrichmentParametersY_1.add(1);

    enrichmentParametersZ_1.add(0);
    enrichmentParametersZ_1.add(0);
    enrichmentParametersZ_1.add(0);

    if (this.simulationManager.isCompleteShapeFunctions()) {

      // POLY2 para obter P3 completo: x, y, x2y2, x2, y2
      poly2.setLabel("Poly2");

      enrichmentParametersX_2.add(1);
      enrichmentParametersX_2.add(0);
      enrichmentParametersX_2.add(2);
      enrichmentParametersX_2.add(2);
      enrichmentParametersX_2.add(0);

      enrichmentParametersY_2.add(0);
      enrichmentParametersY_2.add(1);
      enrichmentParametersY_2.add(2);
      enrichmentParametersY_2.add(0);
      enrichmentParametersY_2.add(2);

      enrichmentParametersZ_2.add(0);
      enrichmentParametersZ_2.add(0);
      enrichmentParametersZ_2.add(0);
      enrichmentParametersZ_2.add(0);
      enrichmentParametersZ_2.add(0);

      // POLY3 para obter P4 completo: x, y, x2, y2, x3, y3, x2y2, x3y3, xy3,
      // x3y
      poly3.setLabel("Poly3");

      enrichmentParametersX_3.add(1);
      enrichmentParametersX_3.add(0);
      enrichmentParametersX_3.add(2);
      enrichmentParametersX_3.add(0);
      enrichmentParametersX_3.add(3);
      enrichmentParametersX_3.add(0);
      enrichmentParametersX_3.add(2);
      enrichmentParametersX_3.add(3);
      enrichmentParametersX_3.add(1);
      enrichmentParametersX_3.add(3);

      enrichmentParametersY_3.add(0);
      enrichmentParametersY_3.add(1);
      enrichmentParametersY_3.add(0);
      enrichmentParametersY_3.add(2);
      enrichmentParametersY_3.add(0);
      enrichmentParametersY_3.add(3);
      enrichmentParametersY_3.add(2);
      enrichmentParametersY_3.add(3);
      enrichmentParametersY_3.add(3);
      enrichmentParametersY_3.add(1);

      enrichmentParametersZ_3.add(0);
      enrichmentParametersZ_3.add(0);
      enrichmentParametersZ_3.add(0);
      enrichmentParametersZ_3.add(0);
      enrichmentParametersZ_3.add(0);
      enrichmentParametersZ_3.add(0);
      enrichmentParametersZ_3.add(0);
      enrichmentParametersZ_3.add(0);
      enrichmentParametersZ_3.add(0);
      enrichmentParametersZ_3.add(0);

    } else if (this.simulationManager.isCompletePolynomials()) {

      // ****** P2 COMPLETO ********:
      poly2.setLabel("Poly2");

      enrichmentParametersX_2.add(1);
      enrichmentParametersX_2.add(0);
      enrichmentParametersX_2.add(2);
      enrichmentParametersX_2.add(1);
      enrichmentParametersX_2.add(0);
      enrichmentParametersX_2.add(2);
      enrichmentParametersX_2.add(1);
      enrichmentParametersX_2.add(2);

      enrichmentParametersY_2.add(0);
      enrichmentParametersY_2.add(1);
      enrichmentParametersY_2.add(0);
      enrichmentParametersY_2.add(1);
      enrichmentParametersY_2.add(2);
      enrichmentParametersY_2.add(1);
      enrichmentParametersY_2.add(2);
      enrichmentParametersY_2.add(2);

      enrichmentParametersZ_2.add(0);
      enrichmentParametersZ_2.add(0);
      enrichmentParametersZ_2.add(0);
      enrichmentParametersZ_2.add(0);
      enrichmentParametersZ_2.add(0);
      enrichmentParametersZ_2.add(0);
      enrichmentParametersZ_2.add(0);
      enrichmentParametersZ_2.add(0);

      // ****** P3 COMPLETO:******
      poly3.setLabel("Poly3");

      enrichmentParametersX_3.add(1);
      enrichmentParametersX_3.add(0);
      enrichmentParametersX_3.add(2);
      enrichmentParametersX_3.add(1);
      enrichmentParametersX_3.add(0);
      enrichmentParametersX_3.add(3);
      enrichmentParametersX_3.add(2);
      enrichmentParametersX_3.add(1);
      enrichmentParametersX_3.add(0);
      enrichmentParametersX_3.add(3);
      enrichmentParametersX_3.add(2);
      enrichmentParametersX_3.add(1);
      enrichmentParametersX_3.add(3);
      enrichmentParametersX_3.add(2);
      enrichmentParametersX_3.add(3);

      enrichmentParametersY_3.add(0);
      enrichmentParametersY_3.add(1);
      enrichmentParametersY_3.add(0);
      enrichmentParametersY_3.add(1);
      enrichmentParametersY_3.add(2);
      enrichmentParametersY_3.add(0);
      enrichmentParametersY_3.add(1);
      enrichmentParametersY_3.add(2);
      enrichmentParametersY_3.add(3);
      enrichmentParametersY_3.add(1);
      enrichmentParametersY_3.add(2);
      enrichmentParametersY_3.add(3);
      enrichmentParametersY_3.add(2);
      enrichmentParametersY_3.add(3);
      enrichmentParametersY_3.add(3);

      enrichmentParametersZ_3.add(0);
      enrichmentParametersZ_3.add(0);
      enrichmentParametersZ_3.add(0);
      enrichmentParametersZ_3.add(0);
      enrichmentParametersZ_3.add(0);
      enrichmentParametersZ_3.add(0);
      enrichmentParametersZ_3.add(0);
      enrichmentParametersZ_3.add(0);
      enrichmentParametersZ_3.add(0);
      enrichmentParametersZ_3.add(0);
      enrichmentParametersZ_3.add(0);
      enrichmentParametersZ_3.add(0);
      enrichmentParametersZ_3.add(0);
      enrichmentParametersZ_3.add(0);
      enrichmentParametersZ_3.add(0);

    }

    poly1.setEnrichmentParameters(enrichmentParametersX_1, enrichmentParametersY_1, enrichmentParametersZ_1);
    poly2.setEnrichmentParameters(enrichmentParametersX_2, enrichmentParametersY_2, enrichmentParametersZ_2);
    poly3.setEnrichmentParameters(enrichmentParametersX_3, enrichmentParametersY_3, enrichmentParametersZ_3);

    // Stable polynomials:

    if (this.simulationManager.isStablePoly()) {
      StableEnrichmentType stablePoly2 = new StableEnrichmentType(poly2);
      StableEnrichmentType stablePoly3 = new StableEnrichmentType(poly3);

      this.simulationManager.setStablePoly2(stablePoly2);
      this.simulationManager.setStablePoly3(stablePoly3);

      // Adding the polynomial enrichments in the global model:
      ((GFemModel) this.simulationManager.getGlobalLocalDataManager().getGlobalModel()).add(stablePoly2);
      ((GFemModel) this.simulationManager.getGlobalLocalDataManager().getGlobalModel()).add(stablePoly3);

    } else {

      this.simulationManager.setPoly1(poly1);
      this.simulationManager.setPoly2(poly2);
      this.simulationManager.setPoly3(poly3);

      // Adding the polynomial enrichments in the global model:
      ((GFemModel) this.simulationManager.getGlobalLocalDataManager().getGlobalModel()).add(poly1);
      ((GFemModel) this.simulationManager.getGlobalLocalDataManager().getGlobalModel()).add(poly2);
      ((GFemModel) this.simulationManager.getGlobalLocalDataManager().getGlobalModel()).add(poly3);
    }
  }

  /**
   * Returns the model's Ep vector used in the dual problem (goal oriented error
   * estimation).
   * 
   * @author Gabriela Fonseca
   */
  public IVector getEpDualProblem(int fractureMode) {

    IVector efv = new IVector(simulationManager.getGlobalAssembler().getSizeOfXu());
    efv.zero();

    Model globalModel = simulationManager.getGlobalLocalDataManager().getGlobalModel();

    ListIterator<Element> elements = globalModel.getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = ((GFemAssembler) simulationManager.getGlobalAssembler()).getElementEquations2(element);

      IVector e = new IVector(simulationManager.getGlobalAssembler().getSizeOfXu());

      if (((GFemElement) element).elementValuesContainsKey(GFemElement.DUAL_PROBLEM_ELEMENT)) {
        if ((Boolean) ((GFemElement) element).getElementValues(GFemElement.DUAL_PROBLEM_ELEMENT)) {
          e = this.getEDualProblem(element, fractureMode);

        }
      }

      else {
        e.zero();
      }

      IVector rpmCauchy = new IVector(element.getNumberOfDegreesOfFreedom());

      // Global-local analysis with pre-defined kappa parameter:
      if (((GFemElement) element).elementValuesContainsKey(GFemElement.KAPPA_PARAMETER) && !((GFemModel) globalModel).isKappaCalculation()) {
        rpmCauchy = ((GFemElement) element).getRpmCauchy();
      }

      // Adding elements' equivalent DualVariable vector to model's
      // equivalent DualVariable vector
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        int a = redEquations[i];
        if (a > 0) {

          if (((GFemElement) element).elementValuesContainsKey(GFemElement.KAPPA_PARAMETER) && !((GFemModel) globalModel).isKappaCalculation()) {
            efv.setElement(a - 1, efv.getElement(a - 1) + e.getElement(i) + rpmCauchy.getElement(i));
          } else {
            efv.setElement(a - 1, efv.getElement(a - 1) + e.getElement(i));
          }

        }
      }
    }

    return (efv);

  }

  /**
   * Returns the element's E vector used in the dual problem (goal oriented
   * error estimation).
   * 
   * @author Gabriela Fonseca
   */
  public IVector getEDualProblem(Element element, int fractureMode) {

    IVector feq = new IVector(element.getNumberOfDegreesOfFreedom());
    feq.zero();

    ListIterator<Element> le = ((ArrayList<Element>) element.getElementValues("LOCAL_ELEMENTS")).listIterator();
    while (le.hasNext()) {
      Element localElement = le.next();
      ListIterator<Degeneration> gns = localElement.getDegenerations().listIterator();
      GFemAnalysisModel analysisModel = (GFemAnalysisModel) localElement.getAnalysisModel();
      EnrichedShape shape = (EnrichedShape) element.getShape();
      EnrichedShape shapeSon = (EnrichedShape) localElement.getShape();

      IMatrix cartesianNodalCoordsMatrix = localElement.getLocalCartesianNodalCoordsMatrix();

      // Loop over integration points:
      while (gns.hasNext()) {
        Degeneration degeneration = gns.next();
        double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();

        // 1) The terms from the auxiliary field:
        IVector auxEpslonState2 = this.getAuxEpslonState2(element, naturalCoords, fractureMode); // eps_11;
        // eps_22;
        // eps_12
        IVector auxStressState2 = this.getAuxStressState2(element, naturalCoords, fractureMode);// sig_11;
        // sig_22;
        // sig_12
        IMatrix auxGradDisplacementsState2 = this.getAuxGradDisplacementsState2(element, naturalCoords, fractureMode); // [u,x1
        // u,x2];
        // [v,x1
        // v,x2]

        // Derivatives of weight function q
        IVector dqCrackTipSystem = this.getdQ(element, degeneration); // q,x1;
                                                                      // q,x2

        IVector aux1 = new IVector(3);

        aux1.setElement(0, auxGradDisplacementsState2.getElement(0, 0) * dqCrackTipSystem.getElement(0));
        aux1.setElement(1, auxGradDisplacementsState2.getElement(1, 0) * dqCrackTipSystem.getElement(1));
        aux1.setElement(2, auxGradDisplacementsState2.getElement(1, 0) * dqCrackTipSystem.getElement(0) + auxGradDisplacementsState2.getElement(0, 0) * dqCrackTipSystem.getElement(1));

        IVector aux2 = new IVector(3);

        aux2.setElement(0, auxEpslonState2.getElement(0) * dqCrackTipSystem.getElement(0));
        aux2.setElement(1, auxEpslonState2.getElement(2) * dqCrackTipSystem.getElement(0));
        aux2.setElement(2, auxEpslonState2.getElement(1) * dqCrackTipSystem.getElement(0));

        IVector eps_zero = aux1.sub2(aux2);

        IVector b = new IVector(2);

        b.setElement(0, auxStressState2.getElement(0) * dqCrackTipSystem.getElement(0) + auxStressState2.getElement(2) * dqCrackTipSystem.getElement(1));
        b.setElement(1, auxStressState2.getElement(2) * dqCrackTipSystem.getElement(0) + auxStressState2.getElement(1) * dqCrackTipSystem.getElement(1));

        // 2) The terms from the shape functions:

        // 2-a) (DB)^T

        IMatrix shapeFunction = shape.getShapeFunction(naturalCoords, localElement);
        final IMatrix originalDerivedShapeFunction = shapeSon.getOriginalShape().getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, localElement);
        IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);

        IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);// matrixB:
                                                                                                                                                                  // 3x8
        matrixB = degeneration.internalVariableOperatorModifier(matrixB);
        IMatrix matrixC = null;
        try {
          matrixC = degeneration.mountC();
        } catch (Exception e3) {
          // TODO Auto-generated catch block
          e3.printStackTrace();
        }
        IMatrix dBTransp = new IMatrix(matrixC.getNumCol(), matrixB.getNumCol());
        dBTransp.mul(matrixC, matrixB);
        dBTransp.transpose();

        // 2-b) LN

        IMatrix lN = this.getlN(matrixB);

        // double n1dx1 = matrixB.getElement(0, 0);
        // double n2dx1 = matrixB.getElement(0, 2);
        // double n3dx1 = matrixB.getElement(0, 4);
        // double n4dx1 = matrixB.getElement(0, 6);
        //
        // IMatrix lN = new IMatrix(2, 8);
        //
        // lN.setElement(0, 0, n1dx1);
        // lN.setElement(0, 1, 0);
        // lN.setElement(1, 0, 0);
        // lN.setElement(1, 1, n1dx1);
        //
        // lN.setElement(0, 2, n2dx1);
        // lN.setElement(0, 3, 0);
        // lN.setElement(1, 2, 0);
        // lN.setElement(1, 3, n2dx1);
        //
        // lN.setElement(0, 4, n3dx1);
        // lN.setElement(0, 5, 0);
        // lN.setElement(1, 4, 0);
        // lN.setElement(1, 5, n3dx1);
        //
        // lN.setElement(0, 6, n4dx1);
        // lN.setElement(0, 7, 0);
        // lN.setElement(1, 6, 0);
        // lN.setElement(1, 7, n4dx1);

        lN.transpose();

        // 3) Multiplying the terms from the auxiliary field and the shape
        // functions:

        IVector e1 = dBTransp.mul(eps_zero);

        IVector e2 = lN.mul(b);

        IVector e = e1.add2(e2);

        double integrationFactor = analysisModel.getIntegrationFactor(null, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
        double weight = degeneration.getRepresentation().getWeight();
        double jac = analysisModel.getJacobianTransformation(originalDerivedShapeFunction, cartesianNodalCoordsMatrix);
        if (localElement.isRedefined()) {
          jac = 1.0;
        }
        double coeff = localElement.getElmCoefficient();

        // Computing vector e in the current integration point:
        e.scale(weight * jac * integrationFactor * coeff);
        feq.add(e);

      }
    }

    return feq;
  }

  public IMatrix getlN(IMatrix matrixB) {

    IMatrix lN = new IMatrix(2, matrixB.getNumCol());
    lN.setZero();

    // Setting the first row:
    IVector firstRow = matrixB.getRowInVectorForm(0);
    double[] firstRowArray = firstRow.getVector();
    lN.setRow(0, firstRowArray);

    // Setting the second row

    for (int i = 0; i < matrixB.getNumCol() - 1; i++) {
      double aux = matrixB.getElement(0, i);
      lN.setElement(1, (i + 1), aux);

    }

    return lN;
  }

  public IMatrix getDisplacementsDerivativesState1(Element elm, Degeneration dg) {

    double[] naturalCoords = dg.getRepresentation().getNaturalcoords().toDouble();

    IVector displ = null;

    // Deslocamentos nodais do elemento global:
    if (((GFemElement) elm).isStep3()) {
      Element globalElement = (Element) ((GFemElement) elm).getElementValues(GFemElement.GLOBAL_ELEMENT);
      displ = new IVector(globalElement.getStateVariables());

    } else {
      displ = new IVector(elm.getStateVariables());
    }

    // dG: calcular chamando o elemento filho e as coordenadas naturais do filho
    IMatrix dG = ((EnrichedShape) elm.getShape()).getDerivedShapeFunction(naturalCoords, elm);

    IMatrix t = elm.getAnalysisModel().getTransformationMatrix(dG, elm.getCartesianNodalCoordsMatrix());

    // DG matrix (considering enrichment)

    int nGl = dG.getNumCol();

    IMatrix matrixB = new IMatrix(4, nGl * 2);

    for (int i = 0; i < nGl; i++) {
      matrixB.setElement(0, (2 * i), dG.getElement(0, i)); // du/dx
      matrixB.setElement(1, ((2 * i) + 1), dG.getElement(1, i)); // dv/dx
      matrixB.setElement(2, ((2 * i)), dG.getElement(2, i)); // du/dy
      matrixB.setElement(3, ((2 * i) + 1), dG.getElement(3, i)); // dy/dy
    }

    IVector dispDerivativesGlobalVector = matrixB.mul(t.mul(displ));

    // Transforming the displacements derivatives into a matrix

    double duDx = dispDerivativesGlobalVector.getElement(0);
    double dvDx = dispDerivativesGlobalVector.getElement(1);
    double duDy = dispDerivativesGlobalVector.getElement(2);
    double dvDy = dispDerivativesGlobalVector.getElement(3);

    IMatrix dispDerivativesGlobalMatrix = new IMatrix(2, 2);
    dispDerivativesGlobalMatrix.setElement(0, 0, duDx);
    dispDerivativesGlobalMatrix.setElement(0, 1, dvDx);
    dispDerivativesGlobalMatrix.setElement(1, 0, duDy);
    dispDerivativesGlobalMatrix.setElement(1, 1, dvDy);

    // Rotation to crack tip local coordinate system

    IMatrix aux = this.getRotationMatrix().mul2(dispDerivativesGlobalMatrix);
    IMatrix dispDerivativesLocalMatrix = aux.mul2(this.getRotationMatrix().transpose3());

    return dispDerivativesLocalMatrix;
  }

  /**
   * Returns the rotation matrix between the local crack tip system (x1, x2) and
   * the global coordinates system (X, Y).
   * 
   * @author Gabriela Fonseca
   * @return The rotation Matrix.
   */
  public IMatrix getRotationMatrix() {

    IMatrix rotationMatrix = new IMatrix(2, 2);

    Model globalModel = this.simulationManager.getGlobalLocalDataManager().getGlobalModel();
    NewLefmCrackGrowthByGfem crack = ((GFemModel) globalModel).getDiscontinuitiesNewLefmCrack().get(0);

    double theta = crack.getLastTheta0();

    // Alterar para o angulo correto da trinca:

    rotationMatrix.setElement(0, 0, Math.cos(theta));
    rotationMatrix.setElement(0, 1, Math.sin(theta));
    rotationMatrix.setElement(1, 0, -Math.sin(theta));
    rotationMatrix.setElement(1, 1, Math.cos(theta));

    return rotationMatrix;
  }

  public IVector getAuxEpslonState2(Element element, double[] g, int n) {

    IVector auxEpslon = new IVector(3);

    Model globalModel = this.simulationManager.getGlobalLocalDataManager().getGlobalModel();
    NewLefmCrackGrowthByGfem crack = ((GFemModel) globalModel).getDiscontinuitiesNewLefmCrack().get(0);

    double thetaCrack = crack.getLastTheta0();

    double poisson = globalModel.getMaterialsList().get(0).getMaterialValues(Material.POISSON);

    IPoint3d crackTipCoords = crack.getLastPoint();

    // Aqui usamos o elemento filho, para transformar em coordenadas
    // cartesianas:

    double[] natCoordsInCartesian = element.getCartesianPointCoords(g).getVector();

    ArrayList<Double> geometricProperties = this.geometricProperties(crackTipCoords.getCoords(), natCoordsInCartesian);

    double r = geometricProperties.get(0);

    double theta = geometricProperties.get(1);

    theta = theta - thetaCrack;

    if (theta > Math.PI) {
      theta = theta - 2 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2 * Math.PI;
    }

    double sqr = Math.sqrt(r);
    double cosT = Math.cos(theta);
    double sinT = Math.sin(theta);
    double cosT2 = Math.cos(theta / 2);
    double sinT2 = Math.sin(theta / 2);

    // Derivatives of r and theta with respect to crack tip coordinate system
    double drdx = cosT;
    double drdy = sinT;
    double dtdx = -sinT / r;
    double dtdy = cosT / r;

    double e = globalModel.getMaterialsList().get(0).getMaterialValues(Material.ELASTICITY);

    // The Kolosov coefficient
    double k = 0;
    if (element.getAnalysisModel() instanceof PlaneStress) {
      k = (3 - poisson) / (1 + poisson);
    } else if (element.getAnalysisModel() instanceof PlaneStrain) {
      k = 3 - 4 * poisson;
    }
    double mu = e / (2 * (1 + poisson));

    double constant = Math.sqrt(1 / (2 * Math.PI)) / (2 * mu);

    double du1dr;
    double du1dt;
    double du2dr;
    double du2dt;

    if (n == 1) {
      // Mode I
      du1dr = constant * 0.5 / sqr * cosT2 * (k - cosT);
      du1dt = constant * sqr * -0.5 * sinT2 * (k + 2 * sinT2 * sinT2 - 4 * cosT2 * cosT2 - 1);

      du2dr = constant * 0.5 / sqr * sinT2 * (k - cosT);
      du2dt = constant * sqr * 0.5 * cosT2 * (k + 4 * sinT2 * sinT2 - 2 * cosT2 * cosT2 + 1);

      // Compute strain vector of auxiliary field - state 2
      auxEpslon.setElement(0, du1dr * drdx + du1dt * dtdx); // epslon_xx
      auxEpslon.setElement(1, du2dr * drdy + du2dt * dtdy); // epslon_yy
      auxEpslon.setElement(2, (0.5) * ((du1dr * drdy + du1dt * dtdy) + (du2dr * drdx + du2dt * dtdx))); // epslon_xy

    } else if (n == 2) {
      // Mode II
      du1dr = constant * 0.5 / sqr * sinT2 * (k + 2 + cosT);
      du1dt = constant * sqr * 0.5 * cosT2 * (k - 4 * sinT2 * sinT2 + 2 * cosT2 * cosT2 + 1);

      du2dr = -constant * 0.5 * (1 / sqr) * cosT2 * (k - 2 + cosT);
      du2dt = -constant * sqr * 0.5 * sinT2 * (-k + 2 * sinT2 * sinT2 - 4 * cosT2 * cosT2 + 1);

      // Compute strain vector of auxiliary field - state 2
      auxEpslon.setElement(0, du1dr * drdx + du1dt * dtdx); // epslon_xx
      auxEpslon.setElement(1, du2dr * drdy + du2dt * dtdy); // epslon_yy
      auxEpslon.setElement(2, (0.5) * ((du1dr * drdy + du1dt * dtdy) + (du2dr * drdx + du2dt * dtdx))); // epslon_xy

    }

    return auxEpslon;
  }

  /**
   * Returns the IMatrix containing the displacements derivatives from State 2.
   * 
   * @author Mohammad Malekan - modified by Gabriela Fonseca
   * @see Table A.1 from
   *      "Crack Propagation Modeling in Plane Structures Using Two-Scale Generalized/Extended Finite Element Method"
   *      (Malekan, 2017 - PhD Thesis).
   * @param element The element for witch the displacements derivatives are
   *          evaluated.
   * @param g The natural coordinates of the gauss point.
   * @param n Integer that represents the fracture mode (1 or 2).
   * @return IMatrix
   */
  public IMatrix getAuxGradDisplacementsState2(Element element, double[] g, int n) {

    IMatrix auxGradDisplacements = new IMatrix(2, 2);

    Model globalModel = this.simulationManager.getGlobalLocalDataManager().getGlobalModel();
    NewLefmCrackGrowthByGfem crack = ((GFemModel) globalModel).getDiscontinuitiesNewLefmCrack().get(0);

    double thetaCrack = crack.getLastTheta0();

    double poisson = globalModel.getMaterialsList().get(0).getMaterialValues(Material.POISSON);

    IPoint3d crackTipCoords = crack.getLastPoint();

    // Aqui usamos o elemento local, para transformar em coordenadas
    // cartesianas:

    double[] natCoordsInCartesian = element.getCartesianPointCoords(g).getVector();

    ArrayList<Double> geometricProperties = this.geometricProperties(crackTipCoords.getCoords(), natCoordsInCartesian);

    double r = geometricProperties.get(0);

    double theta = geometricProperties.get(1);

    theta = theta - thetaCrack;

    if (theta > Math.PI) {
      theta = theta - 2 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2 * Math.PI;
    }

    double sqr = Math.sqrt(r);
    double cosT = Math.cos(theta);
    double sinT = Math.sin(theta);
    double cosT2 = Math.cos(theta / 2);
    double sinT2 = Math.sin(theta / 2);

    // derivatives of r and theta w.r.t local coordinate system
    double drdx = cosT;
    double drdy = sinT;
    double dtdx = -sinT / r;
    double dtdy = cosT / r;

    double e = globalModel.getMaterialsList().get(0).getMaterialValues(Material.ELASTICITY);

    // the Kolosov coefficient
    double k = 0;
    if (element.getAnalysisModel() instanceof PlaneStress) {
      k = (3 - poisson) / (1 + poisson);
    } else if (element.getAnalysisModel() instanceof PlaneStrain) {
      k = 3 - 4 * poisson;
    }
    double mu = e / (2 * (1 + poisson));

    double constant = Math.sqrt(1 / (2 * Math.PI)) / (2 * mu);

    double du1dr;
    double du1dt;
    double du2dr;
    double du2dt;

    if (n == 1) {
      // Mode I
      du1dr = constant * 0.5 / sqr * cosT2 * (k - cosT);
      du1dt = constant * sqr * -0.5 * sinT2 * (k + 2 * sinT2 * sinT2 - 4 * cosT2 * cosT2 - 1);

      du2dr = constant * 0.5 / sqr * sinT2 * (k - cosT);
      du2dt = constant * sqr * 0.5 * cosT2 * (k + 4 * sinT2 * sinT2 - 2 * cosT2 * cosT2 + 1);

      auxGradDisplacements.setElement(0, 0, du1dr * drdx + du1dt * dtdx);
      auxGradDisplacements.setElement(0, 1, du1dr * drdy + du1dt * dtdy);
      auxGradDisplacements.setElement(1, 0, du2dr * drdx + du2dt * dtdx);
      auxGradDisplacements.setElement(1, 1, du2dr * drdy + du2dt * dtdy);

    } else if (n == 2) {
      // Mode II
      du1dr = constant * 0.5 / sqr * sinT2 * (k + 2 + cosT);
      du1dt = constant * sqr * 0.5 * cosT2 * (k - 4 * sinT2 * sinT2 + 2 * cosT2 * cosT2 + 1);

      du2dr = -constant * 0.5 * (1 / sqr) * cosT2 * (k - 2 + cosT);
      du2dt = -constant * sqr * 0.5 * sinT2 * (-k + 2 * sinT2 * sinT2 - 4 * cosT2 * cosT2 + 1);

      auxGradDisplacements.setElement(0, 0, du1dr * drdx + du1dt * dtdx);  // du_dx
      auxGradDisplacements.setElement(0, 1, du1dr * drdy + du1dt * dtdy);// du_dy
      auxGradDisplacements.setElement(1, 0, du2dr * drdx + du2dt * dtdx);// dv_dx
      auxGradDisplacements.setElement(1, 1, du2dr * drdy + du2dt * dtdy);// dv_dy

    }
    return auxGradDisplacements;
  }

  /**
   * Returns the IVector containing the stress field from State 2.
   * 
   * @author Mohammad Malekan - modified by Gabriela Fonseca
   * @see Table A.1 from
   *      "Crack Propagation Modeling in Plane Structures Using Two-Scale Generalized/Extended Finite Element Method"
   *      (Malekan, 2017 - PhD Thesis).
   * @param e The element for witch the stress field is evaluated.
   * @param g The natural coordinates of the Gauss point.
   * @param n Integer that represents the fracture mode (1 or 2).
   * @return IVector
   */
  public IVector getAuxStressState2(Element e, double[] g, int n) {

    IVector auxStress = new IVector(3);

    Model globalModel = this.simulationManager.getGlobalLocalDataManager().getGlobalModel();
    NewLefmCrackGrowthByGfem crack = ((GFemModel) globalModel).getDiscontinuitiesNewLefmCrack().get(0);

    double thetaCrack = crack.getLastTheta0();

    double[] crackTipCoords = crack.getLastPoint().getCoords();

    double[] natCoordsInCartesian = e.getCartesianPointCoords(g).getVector();

    ArrayList<Double> geometricProperties = this.geometricProperties(crackTipCoords, natCoordsInCartesian);

    double r = geometricProperties.get(0);

    double theta = geometricProperties.get(1);

    theta = theta - thetaCrack;

    if (theta > Math.PI) {
      theta = theta - 2 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2 * Math.PI;
    }

    double cosT2 = Math.cos(theta / 2);
    double sinT2 = Math.sin(theta / 2);
    double cos3T2 = Math.cos(3 * theta / 2);
    double sin3T2 = Math.sin(3 * theta / 2);

    double constant = 1 / (Math.sqrt(2 * (Math.PI) * r));

    if (n == 1) {
      // Mode I

      // Compute stress vector - State 2
      auxStress.setElement(0, constant * cosT2 * (1.0 - sinT2 * sin3T2)); // sigma_xx
      auxStress.setElement(1, constant * cosT2 * (1.0 + sinT2 * sin3T2)); // sigma_yy
      auxStress.setElement(2, constant * sinT2 * cosT2 * cos3T2); // sigma_xy

    } else if (n == 2) {
      // Mode II

      // Compute stress vector - State 2
      auxStress.setElement(0, -constant * sinT2 * (2.0 + cosT2 * cos3T2)); // sigma_xx
      auxStress.setElement(1, constant * sinT2 * cosT2 * cos3T2); // sigma_yy
      auxStress.setElement(2, constant * cosT2 * (1.0 - sinT2 * sin3T2)); // sigma_xy

    }

    return auxStress;
  }

  /**
   * Return r & theta of a point in relation to the crack tip coordinate system.
   * 
   * @author Phillipe Alves - modified by Gabriela Fonseca
   * @param coordinates Cartesian coordinates of the point.
   * @return ArrayList<Double> (r is the first term and theta is the second).
   */
  public ArrayList<Double> geometricProperties(double[] crackTip, double[] coordinates) {

    double r;
    double theta;

    double a = coordinates[0];
    double b = coordinates[1];

    double lx;
    double ly;

    double x0 = crackTip[0];
    double y0 = crackTip[1];

    lx = a - x0;
    ly = b - y0;

    double temp = Math.pow(lx, 2) + Math.pow(ly, 2);
    r = Math.sqrt(temp);

    if (r == 0) {
      theta = 0;
    } else {
      lx = lx / r;
      ly = ly / r;

      theta = Math.acos(lx);

      if (lx > 0) {
        if (ly * lx < 0) {
          theta = 2 * Math.PI - theta; // fourth quadrant
        }
      } else if (lx < 0) {
        if (ly * lx > 0) {
          theta = 2 * Math.PI - theta; // third quadrant pi +theta? GMF
                                       // 15/10/2020
        }
      } else if (lx == 0) {
        if (ly < 0) {
          theta = 3 * Math.PI / 2; // third quadrant
        }
      }
    }

    // Storing r and theta at ArrayList

    ArrayList<Double> geoProp = new ArrayList<Double>();
    geoProp.add(r);
    geoProp.add(theta);

    return geoProp;
  }

  /**
   * Returns the IVector containing the local derivatives (with respect to crack
   * tip coordinate system) of the weight function q. This function is taken to
   * have a value of unity for all nodes within the circle defined by the radius
   * of the interaction integral and zero on the outer contour.
   * 
   * @author Gabriela Fonseca
   * @param element The element for witch the q function is calculated.
   * @return IVector
   */
  public IVector getdQ(Element element, Degeneration deg) {

    Element localElement = element;

    double[] naturalCoords = deg.getRepresentation().getNaturalcoords().toDouble();

    if (((GFemElement) element).isStep3()) {
      Element globalElement = (Element) ((GFemElement) localElement).getElementValues(GFemElement.GLOBAL_ELEMENT);
      element = globalElement;

    }

    ArrayList<Double> q = new ArrayList<Double>();

    // Aqui, coordenadas nodais do elemento global: usar element
    for (int i = 0; i < element.getIncidence().size(); i++) {

      // Definition of the weight function q:

      double xp = element.getIncidence().get(i).getX();
      double yp = element.getIncidence().get(i).getY();

      NewLefmCrackGrowthByGfem crack = (NewLefmCrackGrowthByGfem) ((GFemElement) element).getElementValues(GFemElement.CRACK);
      IPoint3d crackTipPoint = crack.getLastPoint();
      double rad = Math.sqrt(Math.pow((crackTipPoint.getX() - xp), 2) + Math.pow((crackTipPoint.getY() - yp), 2));

      if (rad <= this.getRadius()) {
        q.add(1.0);

      } else {
        q.add(0.0);
      }
    }

    IVector qNodalVector = new IVector(q.size());
    for (int i = 0; i < q.size(); i++) {
      qNodalVector.setElement(i, q.get(i));

    }

    // Aqui: monta dL e dG de original shape funcion - usar o global (element),
    // pois n„o
    // envolve enriquecimento.

    // Calculating the local derivatives:

    EnrichedShape shape = (EnrichedShape) element.getShape();

    IMatrix cN = element.getLocalCartesianNodalCoordsMatrix();

    // Cuidado apenas com as coordenadas do ponto de gauss: naturais do elemento
    // global
    if (((GFemElement) element).isStep3()) {
      IVector cartesianCoords = localElement.getCartesianPointCoords(naturalCoords);
      // Natural coords in the global element:
      naturalCoords = element.getNaturalCoords(new IPoint3d(cartesianCoords.getElement(0), cartesianCoords.getElement(1), cartesianCoords.getElement(2))).getCoords();
    }

    // Local Derivatives - DL Matrix
    IMatrix puLocalDerivedShapeFunction = shape.getOriginalShape().getDerivedShapeFunction(naturalCoords, cN);

    // Jacobian Matrix
    IMatrix jacobian = new IMatrix(puLocalDerivedShapeFunction.getNumRow(), cN.getNumCol());
    jacobian.mul(puLocalDerivedShapeFunction, cN);

    // Inverse of Jacobian
    IMatrix j1 = new IMatrix(puLocalDerivedShapeFunction.getNumRow(), cN.getNumCol());
    j1.setElement(0, 0, jacobian.getElement(1, 1));
    j1.setElement(0, 1, -1.0 * jacobian.getElement(1, 0));
    j1.setElement(1, 0, -1.0 * jacobian.getElement(0, 1));
    j1.setElement(1, 1, jacobian.getElement(0, 0));
    j1.transpose();
    j1.setScale(1.0 / jacobian.determinantLu());

    // Global Derivatives - DG Matrix
    IMatrix puGlobalDerivedShapeFunc = new IMatrix(cN.getNumCol(), puLocalDerivedShapeFunction.getNumCol());
    puGlobalDerivedShapeFunc.mul(j1, puLocalDerivedShapeFunction);

    // Weight function derivatives
    IVector dq = puGlobalDerivedShapeFunc.mul(qNodalVector);

    // Rotation matrix - crack tip coordinate system:
    IVector dqCrackTipSystem = this.getRotationMatrix().mul(dq);

    return dqCrackTipSystem;
  }

}// end class
