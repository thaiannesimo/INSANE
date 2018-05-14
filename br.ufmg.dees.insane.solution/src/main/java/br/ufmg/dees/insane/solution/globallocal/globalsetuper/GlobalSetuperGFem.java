package br.ufmg.dees.insane.solution.globallocal.globalsetuper;

import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.GlobalLocalEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.GlobalLocalEnrichmentNotNestedIntegration;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape;
import br.ufmg.dees.insane.solution.globallocal.localsetuper.LocalSetuperGfem;
import br.ufmg.dees.insane.solution.globallocal.solutionmanager.GlobalLocalStrategy;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * This class prepares (sets-up) a particularly GFEM model, known as global model, in the so-called
 * Global-Local Analysis.
 * 
 * <p>Different methods are called for the first and third stages of Global-Local Analysis.
 * 
 * @see GlobalSetuper
 * 
 **      NOTE: Works only for two-dimensional problems.
 * 
 * @author Humberto Monteiro and Gabriela Fonseca
 *
 */
public class GlobalSetuperGFem implements GlobalSetuper {

  // # BEGIN ATTRIBUTES #

  /** The Global-Local Simulation Manager. */
  private GlobalLocalStrategy gls;

  // # END ATTRIBUTES #

  /** Default constructor. */
  public GlobalSetuperGFem() {

  }
  
  public GlobalSetuperGFem(GlobalLocalStrategy gls) {
    this.setGlobalLocalStrategy(gls);

  }


  // # BEGIN GLOBAL SETUPER METHODS #

  /**
   * This method sets up the GFEM global model of the first stage of Global-Local Analysis.
   * 
   * @author Gabriela Fonseca
   */
  @Override
  public void setUpGlobalProblem() {

    this.setLocalElementsStage1();

  }

  /**
   * This method sets up the GFEM global model of the third stage of Global-Local Analysis.
   * 
   * @author Gabriela Fonseca
   */
  @Override
  public void setUpEnrichedGlobalProblem() {
    this.setLocalElementsStage3();
    this.getAllEnrichedGlobalNodes();
    this.createGlDofs();
    this.setGlobalLocalEnrichment();
    this.setStep3();
    this.removeDegenerations();
  }

  /**
   * Fills the "LOCAL_ELEMENTS" field for the global model's elements in the first stage of
   * Global-Local analysis. Each global element is defined as his own local element.
   * 
   * 
   * @author Gabriela Fonseca
   */
  public void setLocalElementsStage1() {

    for (Element globalElement : gls.getGlobalLocalDataManager().getGlobalModel().getElementsList()) {
      ArrayList<Element> localElements = new ArrayList<Element>();

      localElements.add(globalElement);
      ((Element) globalElement).setElementValues("LOCAL_ELEMENTS", localElements);

    }

  }

  /**
   * Fills the "LOCAL_ELEMENTS" field for the global model's elements in the third stage of
   * Global-Local analysis. If the global element has local elements associated with it, the global
   * element is no longer defined as his own local element.
   * 
   * <p>*NOTE*: This method does not consider the possibility of overlapping local problems.
   * 
   * @author Gabriela Fonseca
   */
  public void setLocalElementsStage3() {

    for (Element global : gls.getGlobalLocalDataManager().getGlobalModel().getElementsList()) {

      ArrayList<Element> localElements = new ArrayList<Element>();
      int cont = 0;

      for (Model localModel : gls.getGlobalLocalDataManager().getLocalModelsList()) {

        for (Element localElement : localModel.getElementsList()) {

          Element globalElement = (Element) localElement.getElementValues("GLOBAL_ELEMENT");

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

    }

  }

  /**
   * Returns the global nodes to be enriched with the Global-Local enrichement function.
   * 
   * <p>*NOTE*: All nodes inside the adaptive local problem polygon are selected.
   * 
   * @author Gabriela Fonseca
   * 
   * @return globalEnrichedNodes A list with all the global enriched nodes.
   * 
   */
  public void getAllEnrichedGlobalNodes() {

    ArrayList<Node> globalEnrichedNodes = new ArrayList<Node>();

    ArrayList<IPoint3d> polygonVertices = ((LocalSetuperGfem) gls.getLocalProblemSetuper()).getLocalProblemPolygon();

    ArrayList<Element> globalElementsForLocalModel = ((LocalSetuperGfem) gls.getLocalProblemSetuper())
        .getGlobalElementsForLocalModel();

    for (Element globalElement : globalElementsForLocalModel) {

      for (int i = 0; i < globalElement.getIncidence().size(); i++) {

        Node globalNode = globalElement.getIncidence().get(i).getNode();

        // Select all nodes of globalElementsForGlobalModel located completely
        // inside the polygon - clouds entirely within the local domain.

        if (ComputationalGeometry.isPointInPolygonByRayCast2(polygonVertices, globalNode)) {

          if (!globalEnrichedNodes.contains(globalNode)) {
            globalEnrichedNodes.add(globalNode);

          }

        }

      }
    }

    gls.setGlobalEnrichedNodes(globalEnrichedNodes);

  }

  /**
   * Creates two additional degrees of freedom for the global nodes enriched with the Global-Local
   * enrichment function.
   * 
   * <p>*NOTE*: Works only for two-dimensional models.
   * 
   * @author Gabriela Fonseca
   */
  public void createGlDofs() {

    for (Node globalEnrichedNode : gls.getGlobalEnrichedNodes()) {

      for (Node globalNode : gls.getGlobalLocalDataManager().getGlobalModel().getNodesList()) {

        if (globalNode.getLabel().equals(globalEnrichedNode.getLabel())) {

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

          BooleanPointValues newRestraints = new BooleanPointValues();

          for (int j = 0; j < globalNode.getNodeValues(Node.RESTRAINTS).getSize(); j++) {
            Boolean r = globalNode.getNodeValues(Node.RESTRAINTS).getBooleanPointValue().get(j);
            newRestraints.addPointValue(r);
          }

          newRestraints.addPointValue(false);
          newRestraints.addPointValue(false);
          globalNode.setNodeValues(Node.RESTRAINTS, newRestraints);

        }
      }
    }

  }

  /**
   * Erases the additional degreees of freedom and corrects the state variable vector for the global
   * nodes enriched with the Global-Local enrichment function.
   * 
   * <p>This method must be called before the start of a new Global-Local cycle.
   * 
   * @author Phillipe Alves - modified by Gabriela Fonseca
   */
  public void eraseGFemGlobalDofs() {

    ArrayList<Node> globalEnrichedNodes =gls.getGlobalEnrichedNodes();

    for (Node globalNode : gls.getGlobalLocalDataManager().getGlobalModel().getNodesList()) {

      for (Node globalEnrichedNode : globalEnrichedNodes) {
        if (globalNode.getLabel().equals(globalEnrichedNode.getLabel())) {

          Node currentNode = gls.getGlobalLocalDataManager().getGlobalModel().getNode(globalEnrichedNode.getLabel());

          ArrayList<EnrichmentType> enrichmentArray = currentNode.getArrayNodeValues("ENRICHMENT_TYPE");
          int numberOfEnrichTypes = enrichmentArray.size();

          Element auxElemGlobal = null;
          boolean stop = false;
          for (Element globalElement : gls.getGlobalLocalDataManager().getGlobalModel().getElementsList()) {

            for (int l = 0; l < globalElement.getIncidence().size(); l++) {
              if (globalElement.getIncidence().get(l).getNode().equals(currentNode)) {
                auxElemGlobal = globalElement;
                stop = true;
                break;
              }
            }
            if (stop) {
              break;
            }
          }

          ListIterator<Element> le = ((ArrayList<Element>) auxElemGlobal.getElementValues("LOCAL_ELEMENTS"))
              .listIterator();
          stop = false;
          Element auxElementLocal = null;
          do {
            auxElementLocal = le.next();
            for (int k = 0; k < auxElementLocal.getIncidence().size(); k++) {

              if (auxElementLocal.getIncidence().get(k).getNode().getPoint().isTheSame(currentNode.getPoint())) {
                stop = true;
                break;
              }
            }
          } while (le.hasNext() && !stop);

          IVector nodalDispFromLocalElement = this.giveMeDisplacement(currentNode.getCoords(), auxElementLocal);

          int numberOfNodalDofLabels = currentNode.getNumberOfDegreesOfFreedom();
          DoublePointValues stateVariable = new DoublePointValues();

          if (numberOfEnrichTypes == 1) {

            StringPointValues newDofLabel = new StringPointValues();

            String dof1 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(0);
            String dof2 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(1);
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
            double glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE)
                .getDoublePointValue(numberOfNodalDofLabels - 2);
            double finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(0);
            stateVariable.addDoublePointValue(0, finalNodalDisp);

            // 2nd dof
            stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
            glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE)
                .getDoublePointValue(numberOfNodalDofLabels - 1);
            finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(1);
            stateVariable.addDoublePointValue(1, finalNodalDisp);

            currentNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);

          } else {
            StringPointValues newDofLabel = new StringPointValues();

            String dof1 = currentNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(0);
            String dof2 = currentNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(1);
            newDofLabel.addPointValue(dof1);
            newDofLabel.addPointValue(dof2);

            for (int k = 2; k < numberOfNodalDofLabels; k++) {
              if (!currentNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k).equals("gl1")
                  && !currentNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k).equals("gl2")) {
                newDofLabel.addPointValue(currentNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k));
              }
            }
            currentNode.setNodeValues(Node.DOF_LABELS, newDofLabel);

            // 1st dof
            double stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
            double glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE)
                .getDoublePointValue(numberOfNodalDofLabels - 2);
            double finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(0);
            stateVariable.addDoublePointValue(0, finalNodalDisp);

            // 2nd dof
            stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
            glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE)
                .getDoublePointValue(numberOfNodalDofLabels - 1);
            finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(1);
            stateVariable.addDoublePointValue(1, finalNodalDisp);
            ;

            for (int k = 2; k < numberOfNodalDofLabels - 2; k++) {
              stateVariable.addDoublePointValue(k,
                  currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k));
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

            if (!enrichmentArray.get(k).getLabel().equals("GlobalLocalEnrichment")) {
              newEnrichmentArray.add(enrichmentArray.get(k));
            }
          }
          currentNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);
        }
      }

    }
  }

  /**
   * Returns a vector containing the displacements of the local element evaluated at the point of
   * interest.
   * 
   * @author Phillipe Alves - modified by Gabriela Fonseca
   * 
   * @param coords Coordinates of the point where the displacements will be evaluated.
   * 
   * @param localElement The local element from with the displacementes are taken.
   * 
   * @return displacement A displacement vector.
   */
  public IVector giveMeDisplacement(double[] coords, Element localElement) {

    double[] g = localElement.getNaturalCoords(new IPoint3d(coords[0], coords[1])).getCoords();
    double[] nodalDisplacementOnDouble = localElement.getStateVariables();
    IVector displacement = null;

    IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);

    for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
      nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
      nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
    }

    IMatrix shapeF = ((EnrichedShape) localElement.getShape()).getShapeFunction(g, localElement);
    displacement = shapeF.mulDiagonal(nodalDisplacement);

    return displacement;
  }

  /**
   * This method adds the Global-Local enrichment to the global enriched nodes.
   * 
   * @author Gabriela Fonseca
   */
  public void setGlobalLocalEnrichment() {

    ArrayList<Node> globalEnrichedNodes = gls.getGlobalEnrichedNodes();

    for (Node globalNode : globalEnrichedNodes) {

      EnrichmentType enrichmentGl = new GlobalLocalEnrichment();
      enrichmentGl.setLabel("GlobalLocalEnrichment");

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
   * Sets the value "3" in the key "STEP_GL" for the elements of the third stage of Global-Local
   * analysis.
   * 
   * @author Gabriela Fonseca
   *
   */
  public void setStep3() {

    for (Element globalElement : gls.getGlobalLocalDataManager().getGlobalModel().getElementsList()) {

      globalElement.setElementValues(GFemElement.STEP_GL, 3);

    }
  }

  /**
   * This method removes the cloned degenerations from the global elements. This is necessary when
   * the third stage of Global-Local analysis is started - GfemElement "init()" method will be
   * called again.
   * 
   * @author Gabriela Fonseca
   */
  public void removeDegenerations() {

    Model globalModel = gls.getGlobalLocalDataManager().getGlobalModel();

    for (Element globalElement : globalModel.getElementsList()) {

      ArrayList<Degeneration> degList = globalElement.getDegenerations();
      Degeneration deg = degList.get(0);
      degList.clear();
      // The list will contain only one degeneration - to be cloned later in the "init()" method of
      // GfemElement class.
      degList.add(deg);

    }

  }

  /**
   * Sets the value "2" in the key "STEP_GL" for the elements of the third stage of Global-Local
   * analysis.
   * 
   * @author Gabriela Fonseca
   *
   */
  public void setStep2() {

    for (Element globalElement : gls.getGlobalLocalDataManager().getGlobalModel().getElementsList()) {

      globalElement.setElementValues(GFemElement.STEP_GL, 2);

    }
  }
  
  /**
   * This method adds the Global-Local enrichment to the global enriched nodes.
   * 
   * @author Gabriela Fonseca
   */
  public void setGlobalLocalEnrichment1() {

    ArrayList<Node> globalEnrichedNodes = gls.getGlobalEnrichedNodes();

    for (Node globalNode : globalEnrichedNodes) {

      EnrichmentType enrichmentGl = new GlobalLocalEnrichmentNotNestedIntegration();
      enrichmentGl.setLabel("GlobalLocalEnrichment");

      ArrayList<EnrichmentType> enrichmentArray = globalNode.getArrayNodeValues(Node.ENRICHMENT_TYPE);

      ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();

      for (EnrichmentType enrichmentType : enrichmentArray) {
        newEnrichmentArray.add(enrichmentType);

      }

      newEnrichmentArray.add(enrichmentGl);
      globalNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);

    }

  }

  // # END GLOBAL SETUPER METHODS #

  // # BEGIN GETTERS AND SETTERS #

  @Override
  public void setGlobalLocalStrategy(GlobalLocalStrategy gls) {
    this.gls = gls;
  }

  public GlobalLocalStrategy getGlobalLocalStrategy() {
    return gls;
  }

  // # END GETTERS AND SETTERS #

} // end class
