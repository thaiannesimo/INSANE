package br.ufmg.dees.insane.solution.globallocal.setuper.globalsetuper;

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.GlobalLocalDegeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.NewGlobalLocalEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.shape.NewEnrichedShape;
import br.ufmg.dees.insane.solution.GlobalLocal;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;
import java.util.ListIterator;

public class GlobalSetuperGfem2 extends GlobalSetuperGfem {

  /**
   * {@inheritDoc}.
   */
  @Override
  public void setUpEnrichedGlobalProblem() {
    this.getAllEnrichedGlobalNodes();
    this.createGlDofs();
    this.setGlobalLocalEnrichment();
    this.setStep3();
    this.removeDegenerations();
    this.setLocalandGlobalElementInTheDegenerationGlobal();
  }

  /**
   * {@inheritDoc}.
   */
  @Override
  public void setGlobalLocalEnrichment() {

    ArrayList<Node> globalEnrichedNodes = simulationManager.getGlobalEnrichedNodes();

    for (Node globalNode : globalEnrichedNodes) {

      EnrichmentType enrichmentGl = new NewGlobalLocalEnrichment();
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
   * Returns a vector containing the displacements of the local element evaluated at the point of
   * interest using not nested integration.
   * 
   * @author Larissa Novelli
   * 
   * @see {@link GlobalLocal#giveMeDisplacement(double[], br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement)}
   * 
   * @param coords Coordinates of the point where the displacements will be evaluated.
   * @param localElement The local element from with the displacementes are taken.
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

    IMatrix shapeF = ((NewEnrichedShape) localElement.getShape()).getShapeFunction(g, localElement, localElement);
    displacement = shapeF.mulDiagonal(nodalDisplacement);

    return displacement;
  }

  /**
   * Returns a vector containing the displacements of local model of a global node.
   * 
   * @author Larissa Novelli
   * 
   * @param globalNode Global node.
   * @return displacement A displacement vector.
   */
  public IVector getLocalDisplacementsOfGlobalNode(Node globalNode) {

    ArrayList<Element> localElements = simulationManager.getGlobalLocalDataManager()
        .getLocalElementsOfGlobalNode(globalNode);
    Element localElement = localElements.get(0);
    IVector displacement = giveMeDisplacement(globalNode.getCoords(), localElement);

    return displacement;
  }

  /**
   * Returns the physical vector of a vector. This method refer the equation: u = N*d + N*L*b, where
   * L is the local displacement.
   * 
   * @author Larissa Novelli
   * @param vector Not physical vector.
   * @return v2 Physical Vector.
   * 
   */
  public IVector getPhysicalVector(IVector vector) {
    ArrayList<Double> physicalV = new ArrayList<Double>();
    ListIterator<Node> nodes = simulationManager.getGlobalLocalDataManager().getGlobalModel().getNodesList()
        .listIterator();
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
   * Fills the "LOCAL_ELEMENT" and "GLOBAL_ELEMENT" fields in the GlobalLocalDegeneration.
   * 
   * @author Larissa Novelli
   */
  public void setLocalandGlobalElementInTheDegenerationGlobal() {

    for (Element globalElement : simulationManager.getGlobalLocalDataManager().getGlobalModel().getElementsList()) {
      for (Degeneration globalLocaldegeneration : globalElement.getDegenerations()) {
        IVector nCgC = globalElement
            .getCartesianPointCoords(globalLocaldegeneration.getRepresentation().getNaturalcoords().toDouble());
        IPoint3d point = new IPoint3d(nCgC.toDoubleArray());
        ArrayList<Element> localElements = simulationManager.getGlobalLocalDataManager()
            .getLocalElementsOfPoint3D(point);
        if (localElements.size() != 0) {
          Element localElement = localElements.get(0);
          ((GlobalLocalDegeneration) globalLocaldegeneration)
              .setDegenerationElements(GlobalLocalDegeneration.LOCAL_ELEMENT, localElement);
        }

        ((GlobalLocalDegeneration) globalLocaldegeneration)
            .setDegenerationElements(GlobalLocalDegeneration.GLOBAL_ELEMENT, globalElement);
      }
    }
  }

  /**
   * Returns the vector with Dof extra refer enrichment global local.
   * 
   * @author Larissa Novelli
   * @param vector Vector.
   * @return v2 Vector.
   * 
   */
  public IVector getVectorwithDofExtra(IVector vector) {
    ArrayList<Double> v = new ArrayList<Double>();
    int cont1 = 0;
    ListIterator<Node> nodes = simulationManager.getGlobalLocalDataManager().getGlobalModel().getNodesList()
        .listIterator();
    while (nodes.hasNext()) {
      Node globalNode = nodes.next();
      for (int i = 0; i < globalNode.getNodeValues(Node.DOF_LABELS).getSize(); i++) {
        int eq1 = globalNode.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
        if (eq1 > 0) {
          if (globalNode.getNodeValues(Node.DOF_LABELS).getStringPointValue(i).equalsIgnoreCase("gl1")) {
            v.add(0.0);
          } else if (globalNode.getNodeValues(Node.DOF_LABELS).getStringPointValue(i).equalsIgnoreCase("gl2")) {
            v.add(0.0);
          } else {
            v.add(vector.getElement(cont1));
            cont1++;
          }
        }
      }
    }
    IVector v2 = new IVector(v.size());
    for (int i = 0; i < v.size(); i++) {
      v2.setElement(i, v.get(i));
    }
    return (v2);
  }

  /**
   * Method to maps the degenerations of the local model to the global model.
   * 
   * @author Larissa Novelli
   * 
   */
  public void mapDegenerationsLocaltoGlobalModel() {
    Model globalModel = simulationManager.getGlobalLocalDataManager().getGlobalModel();
    Model localModel = simulationManager.getGlobalLocalDataManager().getLocalModelsList().get(0);
    simulationManager.getGlobalLocalDataManager().mapIntegrationPointsBetweenModels2(localModel, globalModel);

  }

  /**
   * Returns the number of the equation control. Case the iterative strategy is displacement
   * control.
   * 
   * @author Larissa Novelli
   * @param directionControl Direction control
   * @param nodeControl Node control
   * @return numberEq Number of the equation control.
   * 
   */
  public int getEquationControl(int directionControl, String nodeControl) {
    int cont = 0;
    int numberEq = 0;
    ListIterator<Node> nodes = simulationManager.getGlobalLocalDataManager().getGlobalModel().getNodesList()
        .listIterator();
    while (nodes.hasNext()) {
      Node globalNode = nodes.next();

      int problemDimension = 2;
      // caso 2D
      if (problemDimension == 2) {
        int eq1 = globalNode.getNodeValues(Node.EQUATIONS).getIntPointValue(0);
        if (eq1 > 0) {
          cont++;
          if (directionControl == 1 & globalNode.getLabel().equalsIgnoreCase(nodeControl)) {
            numberEq = cont;
            break;
          }
        }
        int eq2 = globalNode.getNodeValues(Node.EQUATIONS).getIntPointValue(1);
        if (eq2 > 0) {
          cont++;
          if (directionControl == 2 & globalNode.getLabel().equalsIgnoreCase(nodeControl)) {
            numberEq = cont;
            break;
          }
        }
      }
    }
    return (numberEq);
  }

} // end class
