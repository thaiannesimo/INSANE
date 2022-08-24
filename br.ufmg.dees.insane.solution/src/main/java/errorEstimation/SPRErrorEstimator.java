package errorEstimation;

import br.ufmg.dees.insane.analysismodel.GFemAnalysisModel;
import br.ufmg.dees.insane.analysismodel.GFemPlaneStrain;
import br.ufmg.dees.insane.analysismodel.GFemPlaneStress;
import br.ufmg.dees.insane.analysismodel.PlaneStrain;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.CrackErrorEstimation;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.NewLefmCrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.CrackEnrichmentMode1;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.CrackEnrichmentMode2;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.GlobalLocalEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.PolynomialEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.StableEnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.util.ArrayList;
import java.util.Collections;
import java.util.ListIterator;

public class SPRErrorEstimator implements RecoveryBasedErrorEstimator {

  // BEGIN ATTRIBUTES
  /**
   * The assembler for error calculation.
   */
  private GFemModel model;

  /**
   * The linear system of equations to be solved.
   */
  private final LinearEquationSystems sel = new LinearEquationSystems();

  /**
   * Identifies the solver for error calculation.
   */
  private int solverType;

  /**
   * True for the 3rd step of GFEM global-local analysis.
   */
  private boolean enrichedGlobalProblem;

  /**
   * The crack representation in the enriched global problem
   */
  private CrackErrorEstimation crackInEnrichedGlobalProblem;
  /**
   * Asymptotic problem from Lins (2019)
   */
  private boolean asymptoticProblem = false;

  /** The global errors */
  private double globalEstError;
  private double globalSolutionNorm;
  private double globalExactSolutionNorm;
  private double globalExactError;
  private double relativeExactError;
  private double relativeEstimatedError;

  private double effectivityIndex;

  private boolean dualProblem = false;

  /** A list with the estimated errors of each element */
  private ArrayList<Double> errorList;

  /** The maximum element error */
  private double maxElementEstError;

  private double maxCloudEstError;

  // END ATTRIBUTES

  // BEGIN CONSTRUCTORS

  /**
   * The default constructor
   */
  public SPRErrorEstimator() {

  }

  /**
   * The constructor
   */
  public SPRErrorEstimator(GFemModel model, int solverType) {
    this.model = model;
    this.solverType = solverType;

  }

  // BEGIN METHODS

  /**
   * Initializes the error calculation.
   * 
   * @author Gabriela Fonseca
   */
  @Override
  public void initError() {

    for (Node node : this.getModel().getNodesList()) {

      // System.out.println(node.getLabel());

      StringPointValues spv = new StringPointValues();
      spv.addPointValue("D0");
      spv.addPointValue("D1");
      spv.addPointValue("D2");
      spv.addPointValue("D3");

      node.setNodeValues(Node.DOF_LABELS_ERROR, spv);

    }

    // Initializing DOF Labels:
    ((GFemModel) this.getModel()).initErrorSPR();

  }

  /**
   * This method triggers the error calculation and prints the local and global
   * errors.
   * 
   * @author Gabriela Fonseca
   */
  public void calculateError() throws Exception {

    // Measuring the time:
    long startTime = System.currentTimeMillis();
    System.out.println("\n\n*********** SPR-X ERROR ESTIMATOR ***********");
    System.out.println("*** Starting the error calculation... *** \n");
    // Initializing the equations:

    this.initError();

    this.calculateNodalParameters();

    double globalNorms[] = this.getGlobalEstimatedEnergyNormErrorAndSolutionNorm();
    System.out.println("\nGLOBAL ESTIMATED ERROR (SPR)= " + globalNorms[0]);
    this.setGlobalEstError(globalNorms[0]);
    this.setGlobalSolutionNorm(globalNorms[1]);

    if (this.asymptoticProblem && !this.isDualProblem()) {

      // Exact global error:
      double globalExactNorms[] = this.getGlobalExactEnergyNormErrorAndSolutionNorm();
      System.out.println("EXACT GLOBAL ERROR = " + globalExactNorms[0]);
      this.setGlobalExactError(globalExactNorms[0]);
      this.setGlobalExactSolutionNorm(globalExactNorms[1]);

      // Effectivity index:

      double theta = globalNorms[0] / globalExactNorms[0];
      System.out.println("EFFECTIVITY INDEX (SPR) = " + theta);
      this.setEffectivityIndex(theta);

    }

    // Relative error:

    double relativeError = this.getGlobalEstimatedRelativeError();
    System.out.println("\nRelative global error (estimated) = " + relativeError);
    this.setRelativeEstimatedError(relativeError);

    // Relative exact error:
    if (this.asymptoticProblem && !this.isDualProblem()) {

      // Exact relative error:
      double exactRelativeError = this.getGlobalExactRelativeError();
      this.setRelativeExactError(exactRelativeError);
      System.out.println("Relative global error (exact) = " + exactRelativeError);
//      this.calculateDIndex();
    }

    // Cloud error (used in the adaptive procedure):
    this.setCloudError();

  }

  /**
   * Returns the estimated global error in energy norm.
   * 
   * @author Gabriela Fonseca
   */

  public double[] getGlobalEstimatedEnergyNormErrorAndSolutionNorm() throws Exception {

    double globalNorms[] = new double[2];

    double globalError = 0.0;
    double globalSolution = 0.0;

    int numberOfElements = this.getModel().getElementsList().size();

    // A list with the element's errors:
    ArrayList<Double> errorList = new ArrayList<Double>(numberOfElements);

    // Calculating the error in each element:
    for (Element element : this.getModel().getElementsList()) {

      double[] norms = this.getElementEstimatedEnergyNormErrorAndSolutionNorm((GFemElement) element);

      double elementError = norms[0];

      double elementSolutionNorm = norms[1];

      errorList.add(elementError);

      double e2 = Math.pow(elementError, 2.0);

      double s2 = Math.pow(elementSolutionNorm, 2.0);

      // Adding the contribution of each element
      globalError += e2;
      globalSolution += s2;

    }

    // Maximum error:

    ArrayList<Double> sortedErrorList = this.getSortedErrorList(errorList);
    double maximumError = sortedErrorList.get(numberOfElements - 1);
    this.setMaxElementEstError(maximumError);

    // Setting the error list:
    this.setErrorList(errorList);

    // Error norm:
    double globalErrorNorm = Math.sqrt(globalError);

    // Solution Norm:
    double globalSolutionNorm = Math.sqrt(globalSolution);

    globalNorms[0] = globalErrorNorm;
    globalNorms[1] = globalSolutionNorm;

    return globalNorms;
  }

  public double[] getElementEstimatedEnergyNormErrorAndSolutionNorm(GFemElement element) throws Exception {

    double[] norms = new double[2];

    double energyError = 0.0;
    double solutionNorm = 0.0;

    GFemAnalysisModel analysisModel = (GFemAnalysisModel) element.getAnalysisModel();

    IMatrix cN = element.getLocalCartesianNodalCoordsMatrix();

    ListIterator<GFemElement> le = ((ArrayList<GFemElement>) element.getElementValues("LOCAL_ELEMENTS")).listIterator();
    while (le.hasNext()) {

      GFemElement sonElement = le.next();

      ListIterator<Degeneration> gns = sonElement.getDegenerations().listIterator();

      while (gns.hasNext()) { // Loop over the integration points

        Degeneration degeneration = gns.next();

        // Natural coordinates in localCloudElement (son):
        double[] naturalCoordsSon = degeneration.getRepresentation().getNaturalcoords().toDouble();

        // Cartesian coordinates:
        IVector cartesianCoords = sonElement.getCartesianPointCoords(naturalCoordsSon);

        // Natural coordinates in cloudElement (father):
        double[] naturalCoordsFather = element.getNaturalCoords(new IPoint3d(cartesianCoords.getElement(0), cartesianCoords.getElement(1), cartesianCoords.getElement(2))).getCoords();

        // 1) Getting the GFEM stresses:
        // The local element must call this method, with its natural
        // coordinates.
        IVector stresses = null;
        // if (this.getModel().isDualProblem() && this.enrichedGlobalProblem) {
        // stresses =
        // sonElement.getPointDualInternalVariablesDualEnriched(naturalCoordsSon);
        // } else {

        stresses = sonElement.getPointDualInternalVariables(naturalCoordsSon);
        // }

        // 2) Getting the recovered stresses:

        // Corrigir aqui para os elementos filhos no GL 20/10/20
        IVector recoveredStresses = this.getRecoveredStressesAtGaussPoint(element, naturalCoordsFather, cartesianCoords);

        // 3) Subtracting Sigma* - Sigma

        IVector diff = recoveredStresses.sub2(stresses);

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

        // 4) Multiplying by C: estimated error

        IVector cxDiff = C.mul(diff);

        // 4) Multiplying by C: aprox. solution norm

        IVector cxSigma = C.mul(stresses);

        // Computing the error in energy norm:

        double tempEnergyNormError = IVector.mul(diff, cxDiff);

        // Computing the aprox. solution norm:

        double tempSolutionNorm = IVector.mul(stresses, cxSigma);

        // Computing the error in energy norm:

        // Getting the integration factors

        double integrationFactor = analysisModel.getIntegrationFactor(null, cN, degeneration.getGeometricProperties());
        double weight = degeneration.getRepresentation().getWeight();
        double jac = analysisModel.getJacobianTransformation(sonElement.getShape().getOriginalShape().getDerivedShapeFunction(naturalCoordsSon, sonElement.getLocalCartesianNodalCoordsMatrix()),
            sonElement.getLocalCartesianNodalCoordsMatrix());
        // if (element.isRedefined()) {
        // jac = 1.0;
        // }
        double coeff = element.getElmCoefficient();

        tempEnergyNormError = tempEnergyNormError * weight * jac * integrationFactor * coeff;
        tempSolutionNorm = tempSolutionNorm * weight * jac * integrationFactor * coeff;

        energyError += tempEnergyNormError;

        solutionNorm += tempSolutionNorm;

      }

    }

    // Estimated error:
    energyError = Math.sqrt(energyError);

    element.setElementValues(GFemElement.ERROR_SPR, energyError);

//    element.setEstimatedErrorSPR(energyError);

    // Used in the post processor:

    DoublePointValues aux = new DoublePointValues();

    aux.addDoublePointValue(0, energyError);
    
    
    
    if (this.isDualProblem()) {
      for (ElementNode n : element.getIncidence()) {
        n.setElementNodeValues(ElementNode.ERROR_ENERGY_NORM_DUAL_PROBLEM, aux);
      }
    } else {
      for (ElementNode n : element.getIncidence()) {
        n.setElementNodeValues(ElementNode.ERROR_ENERGY_NORM, aux);
      }
    }


    norms[0] = energyError;

    // Solution norm:

    solutionNorm = Math.sqrt(solutionNorm);
    element.setElementValues(GFemElement.APROX_SOLUTION_ENERGY_NORM, solutionNorm);
    norms[1] = solutionNorm;

    return norms;
  }
  
  /**
   * Returns the energy norm of the approximated solution of the desired
   * element.
   * 
   * @author Gabriela Fonseca
   */

  public double getElementAproxSolutionEnergyNorm(GFemElement element) throws Exception {

    double energyNorm_aux = 0.0;

    GFemAnalysisModel analysisModel = (GFemAnalysisModel) element.getAnalysisModel();

    IMatrix cN = element.getLocalCartesianNodalCoordsMatrix();

    ListIterator<GFemElement> le = ((ArrayList<GFemElement>) element.getElementValues("LOCAL_ELEMENTS")).listIterator();
    while (le.hasNext()) {

      GFemElement sonElement = le.next();

      ListIterator<Degeneration> gns = sonElement.getDegenerations().listIterator();

      while (gns.hasNext()) { // Loop over the integration points

        Degeneration degeneration = gns.next();

        // Natural coordinates in localCloudElement (son):
        double[] naturalCoordsSon = degeneration.getRepresentation().getNaturalcoords().toDouble();

        // 1) Getting the GFEM stresses:
        // The local element must call this method, with its natural
        // coordinates.
        IVector stresses = null;
        // if (this.getModel().isDualProblem() && this.enrichedGlobalProblem) {
        // stresses =
        // sonElement.getPointDualInternalVariablesDualEnriched(naturalCoordsSon);
        // } else {

        stresses = sonElement.getPointDualInternalVariables(naturalCoordsSon);
        // }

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

        // 4) Multiplying by C

        IVector cxSigma = C.mul(stresses);

        // Computing the energy norm:

        double tempEnergyNorm = IVector.mul(stresses, cxSigma);

        // Getting the integration factors

        double integrationFactor = analysisModel.getIntegrationFactor(null, cN, degeneration.getGeometricProperties());
        double weight = degeneration.getRepresentation().getWeight();
        double jac = analysisModel.getJacobianTransformation(sonElement.getShape().getOriginalShape().getDerivedShapeFunction(naturalCoordsSon, sonElement.getLocalCartesianNodalCoordsMatrix()),
            sonElement.getLocalCartesianNodalCoordsMatrix());
        // if (element.isRedefined()) {
        // jac = 1.0;
        // }
        double coeff = element.getElmCoefficient();

        tempEnergyNorm = tempEnergyNorm * weight * jac * integrationFactor * coeff;

        energyNorm_aux += tempEnergyNorm;

      }

    }

    double energyNorm = Math.sqrt(energyNorm_aux);

    return energyNorm;
  }

  public IVector getNodalValuesRecoveredStresses(GFemElement element, int d) {
    IVector nodalValues = new IVector(4);

    int i = 0;

    // Loop over the incidence
    for (ElementNode elmNode : element.getIncidence()) {
      i++;
      Node node = elmNode.getNode();

      double nodalParameter = 0.0;
      // Getitng the nodal parameters "a" of the current each stress component:
      if (d == 1) {
        nodalParameter = (double) node.getNodeValues(Node.NODAL_PARAM_SPR_1).getPointValue(0);
      } else if (d == 2) {
        nodalParameter = (double) node.getNodeValues(Node.NODAL_PARAM_SPR_2).getPointValue(0);
      } else {
        nodalParameter = (double) node.getNodeValues(Node.NODAL_PARAM_SPR_3).getPointValue(0);
      }

      // storing the nodal values:
      nodalValues.setElement(i - 1, nodalParameter);

    }

    return nodalValues;
  }

  public IVector getRecoveredSmoothStressesAtGaussPoint(GFemElement element, double[] naturalCoordsFather, IVector cartesianCoords) {

    IVector recoveredStresses = new IVector(3);

    // The shape functions of the recovered stress field:
    IVector pU = element.getShape().getOriginalShape().getShapeFunction(naturalCoordsFather, element.getCartesianNodalCoordsMatrix());

    // IVector nodalValuesXX = this.getNodalValuesRecoveredStresses(element, 1);
    // IVector nodalValuesYY = this.getNodalValuesRecoveredStresses(element, 2);
    // IVector nodalValuesXY = this.getNodalValuesRecoveredStresses(element, 3);

    for (int i = 0; i < element.getIncidence().size(); i++) {

      Node node = element.getIncidence().get(i).getNode();

      // IVector p = new IVector(4);
      // p.setElement(0, 1.0);
      // p.setElement(1, cartesianCoords.getElement(0));
      // p.setElement(2, cartesianCoords.getElement(1));
      // p.setElement(3, cartesianCoords.getElement(0) *
      // cartesianCoords.getElement(1));

      IMatrix p = this.getP(node, cartesianCoords);

      IVector pVector = new IVector(p.getNumCol());

      for (int k = 0; k < p.getNumCol(); k++) {
        pVector.setElement(k, p.getElement(0, k));
      }

      ArrayList<Double> a_xx = node.getNodeValues(Node.NODAL_PARAM_SPR_1).getDoublePointValue();

      if (this.isDualProblem()) {
        a_xx = node.getNodeValues(Node.DUAL_NODAL_PARAM_SPR_1).getDoublePointValue();
      }
      IVector a_xxVector = new IVector(a_xx.size());

      for (int j = 0; j < a_xx.size(); j++) {
        a_xxVector.addElement(j, a_xx.get(j));
      }

      ArrayList<Double> a_yy = node.getNodeValues(Node.NODAL_PARAM_SPR_2).getDoublePointValue();

      if (this.isDualProblem()) {
        a_yy = node.getNodeValues(Node.DUAL_NODAL_PARAM_SPR_2).getDoublePointValue();
      }
      IVector a_yyVector = new IVector(a_yy.size());

      for (int j = 0; j < a_yy.size(); j++) {
        a_yyVector.addElement(j, a_yy.get(j));
      }

      ArrayList<Double> a_xy = node.getNodeValues(Node.NODAL_PARAM_SPR_3).getDoublePointValue();

      if (this.isDualProblem()) {
        a_xy = node.getNodeValues(Node.DUAL_NODAL_PARAM_SPR_3).getDoublePointValue();
      }
      IVector a_xyVector = new IVector(a_xy.size());

      for (int j = 0; j < a_xy.size(); j++) {
        a_xyVector.addElement(j, a_xy.get(j));
      }

      double sigmaP_xx = pVector.dot(a_xxVector);
      double sigmaP_yy = pVector.dot(a_yyVector);
      double sigmaP_xy = pVector.dot(a_xyVector);

      double singularValueXX = 0.0;
      double singularValueYY = 0.0;
      double singularValueXY = 0.0;

      double nodePU = pU.getElement(i);

      // Checking if the node is enriched with crack functions:
      if (node.nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {
        if (!node.getArrayNodeValues(Node.ENRICHMENT_TYPE).isEmpty()) {
          for (EnrichmentType enrich : node.getArrayNodeValues(Node.ENRICHMENT_TYPE)) {
            if (enrich instanceof CrackEnrichmentMode1 || enrich instanceof CrackEnrichmentMode2 || enrich instanceof GlobalLocalEnrichment || enrich instanceof StableEnrichmentType) {

              IVector singularStresses = null;
              if (((GFemModel) this.getModel()).getDiscontinuitiesNewLefmCrack().get(0).getFractureMode() == 1) {
                singularStresses = this.getSingularStressFieldMode1(cartesianCoords);

              } else if (((GFemModel) this.getModel()).getDiscontinuitiesNewLefmCrack().get(0).getFractureMode() == 2) {
                singularStresses = this.getSingularStressFieldMode2(cartesianCoords);

              } else if (((GFemModel) this.getModel()).getDiscontinuitiesNewLefmCrack().get(0).getFractureMode() == 3) {
                singularStresses = this.getSingularStressFieldMixedMode(cartesianCoords);
                // singularStresses =
                // this.getSingularStressFieldMode2(cartesianCoords);
              }
              // Getting the singular stress field:

              singularValueXX = singularStresses.getElement(0);
              singularValueYY = singularStresses.getElement(1);
              singularValueXY = singularStresses.getElement(2);
              break;
            }
          }
        }
      }

      double recoveredStressXX = nodePU * (sigmaP_xx + singularValueXX);
      double recoveredStressYY = nodePU * (sigmaP_yy + singularValueYY);
      double recoveredStressXY = nodePU * (sigmaP_xy + singularValueXY);

      IVector auxRecoveredStresses = new IVector(3);
      auxRecoveredStresses.setElement(0, recoveredStressXX);
      auxRecoveredStresses.setElement(1, recoveredStressYY);
      auxRecoveredStresses.setElement(2, recoveredStressXY);

      recoveredStresses.add(auxRecoveredStresses);

    }

    return recoveredStresses;
  }

  public IVector getRecoveredSmoothStressesAtGaussPointNodes(GFemElement element, double[] naturalCoordsFather, IVector cartesianCoords) {

    IVector recoveredStresses = new IVector(3);

    // The shape functions of the recovered stress field:
    IVector shapeFunction = element.getShape().getOriginalShape().getShapeFunction(naturalCoordsFather, element.getCartesianNodalCoordsMatrix());

    // IVector nodalValuesXX = this.getNodalValuesRecoveredStresses(element, 1);
    // IVector nodalValuesYY = this.getNodalValuesRecoveredStresses(element, 2);
    // IVector nodalValuesXY = this.getNodalValuesRecoveredStresses(element, 3);

    for (int i = 0; i < element.getIncidence().size(); i++) {

      Node node = element.getIncidence().get(i).getNode();
      double xNode = node.getPoint().getX();
      double yNode = node.getPoint().getY();

      IVector nodeCartesianCoords = new IVector(3);
      nodeCartesianCoords.setElement(0, xNode);
      nodeCartesianCoords.setElement(1, yNode);
      nodeCartesianCoords.setElement(2, 0.0);

      IMatrix pNode = this.getP(node, nodeCartesianCoords);

      IVector pNodeVector = new IVector(pNode.getNumCol());

      for (int j = 0; j < pNode.getNumCol(); j++) {
        pNodeVector.setElement(i, pNode.getElement(0, i));
      }

      // IVector pNode = new IVector(4);
      // pNode.setElement(0, 1.0);
      // pNode.setElement(1, xNode);
      // pNode.setElement(2, yNode);
      // pNode.setElement(3, xNode * yNode);

      ArrayList<Double> a_xx = node.getNodeValues(Node.NODAL_PARAM_SPR_1).getDoublePointValue();
      IVector a_xxVector = new IVector(a_xx.size());

      for (int j = 0; j < a_xx.size(); j++) {
        a_xxVector.addElement(j, a_xx.get(j));
      }

      ArrayList<Double> a_yy = node.getNodeValues(Node.NODAL_PARAM_SPR_2).getDoublePointValue();
      IVector a_yyVector = new IVector(a_yy.size());

      for (int j = 0; j < a_yy.size(); j++) {
        a_yyVector.addElement(j, a_yy.get(j));
      }

      ArrayList<Double> a_xy = node.getNodeValues(Node.NODAL_PARAM_SPR_3).getDoublePointValue();
      IVector a_xyVector = new IVector(a_xy.size());

      for (int j = 0; j < a_xy.size(); j++) {
        a_xyVector.addElement(j, a_xy.get(j));
      }

      double sigma_xxNode = pNodeVector.dot(a_xxVector);
      double sigma_yyNode = pNodeVector.dot(a_yyVector);
      double sigma_xyNode = pNodeVector.dot(a_xyVector);

      double nodeShapeFunction = shapeFunction.getElement(i);

      double recoveredStressXX = nodeShapeFunction * (sigma_xxNode);
      double recoveredStressYY = nodeShapeFunction * (sigma_yyNode);
      double recoveredStressXY = nodeShapeFunction * (sigma_xyNode);

      IVector auxRecoveredStresses = new IVector(3);
      auxRecoveredStresses.setElement(0, recoveredStressXX);
      auxRecoveredStresses.setElement(1, recoveredStressYY);
      auxRecoveredStresses.setElement(2, recoveredStressXY);

      recoveredStresses.add(auxRecoveredStresses);

    }

    return recoveredStresses;
  }

  public IVector getRecoveredStressesAtGaussPoint(GFemElement element, double[] naturalCoordsFather, IVector cartesianCoords) {

    // IVector recoveredStresses = new IVector(3);
    //
    // IVector singularStresses =
    // this.getRecoveredSingularStressesAtGaussPoint(element,
    // naturalCoordsFather, cartesianCoords);
    // IVector smoothStresses =
    // this.getRecoveredSmoothStressesAtGaussPoint(element, naturalCoordsFather,
    // cartesianCoords);
    //
    // recoveredStresses.add(singularStresses, smoothStresses);

    return this.getRecoveredSmoothStressesAtGaussPoint(element, naturalCoordsFather, cartesianCoords);
    // return this.getRecoveredSmoothStressesAtGaussPointNodes(element,
    // naturalCoordsFather, cartesianCoords);
  }

  public IMatrix assembleA(Node node) {

    ArrayList<Element> cloudElements = this.getNodeCloud(node);

    // C�lculo tempor�rio apenas para saber mais facilmente o tamanho de a e
    // inicializar a matriz:
    double[] aux = new double[3];
    aux[0] = 0.0;
    aux[1] = 0.0;
    aux[2] = 0.0;

    IMatrix pAux = this.getP(node, new IVector(aux));

    IMatrix a = new IMatrix(pAux.getNumCol(), pAux.getNumCol());

    for (Element cloudElement : cloudElements) {

      ListIterator<GFemElement> le = ((ArrayList<GFemElement>) cloudElement.getElementValues("LOCAL_ELEMENTS")).listIterator();
      while (le.hasNext()) {

        GFemElement localCloudElement = le.next();

        ListIterator<Degeneration> gns = localCloudElement.getDegenerations().listIterator();

        while (gns.hasNext()) {

          Degeneration degeneration = gns.next();
          // Natural coordinates in localCloudElement (son):
          double[] naturalCoordsSon = degeneration.getRepresentation().getNaturalcoords().toDouble();

          // Cartesian coordinates:
          IVector cartesianCoords = localCloudElement.getCartesianPointCoords(naturalCoordsSon);

          // IMatrix pTransp = new IMatrix(4, 1);
          // pTransp.setElement(0, 0, 1.0);
          // pTransp.setElement(1, 0, x);
          // pTransp.setElement(2, 0, y);
          // pTransp.setElement(3, 0, xy);

          IMatrix p = this.getP(node, cartesianCoords);
          IMatrix pTransp = p.transpose3();

          // IMatrix p = new IMatrix(1, 4);
          // p.setElement(0, 0, 1.0);
          // p.setElement(0, 1, x);
          // p.setElement(0, 2, y);
          // p.setElement(0, 3, xy);

          IMatrix a_aux = new IMatrix(p.getNumCol(), p.getNumCol());

          a_aux.mul(pTransp, p);

          a.add(a_aux);

        }
      }

    }

    return a;

  }

  public ArrayList<IVector> assembleB(Node node) {

    ArrayList<IVector> bVectors = new ArrayList<IVector>();

    ArrayList<Element> cloudElements = this.getNodeCloud(node);

    // C�lculo tempor�rio apenas para saber mais facilmente o tamanho de p e
    // inicializar os vetores:
    double[] aux = new double[3];
    aux[0] = 0.0;
    aux[1] = 0.0;
    aux[2] = 0.0;

    IMatrix pAux = this.getP(node, new IVector(aux));

    IVector b_xx = new IVector(pAux.getNumCol());
    IVector b_yy = new IVector(pAux.getNumCol());
    IVector b_xy = new IVector(pAux.getNumCol());

    for (Element cloudElement : cloudElements) {

      ListIterator<GFemElement> le = ((ArrayList<GFemElement>) cloudElement.getElementValues("LOCAL_ELEMENTS")).listIterator();
      while (le.hasNext()) {

        GFemElement localCloudElement = le.next();

        ListIterator<Degeneration> gns = localCloudElement.getDegenerations().listIterator();

        while (gns.hasNext()) {

          Degeneration degeneration = gns.next();
          // Natural coordinates in localCloudElement (son):
          double[] naturalCoordsSon = degeneration.getRepresentation().getNaturalcoords().toDouble();

          // Cartesian coordinates:
          IVector cartesianCoords = localCloudElement.getCartesianPointCoords(naturalCoordsSon);

          IMatrix p = this.getP(node, cartesianCoords);

          IVector pVector = new IVector(p.getNumCol());

          for (int i = 0; i < p.getNumCol(); i++) {
            pVector.setElement(i, p.getElement(0, i));
          }

          IVector aproxStresses = null;
          // if (this.getModel().isDualProblem() && this.enrichedGlobalProblem)
          // {
          // // Aqui eu passo o global dual para ter acesso �s tens�es:
          // try {
          // aproxStresses =
          // localCloudElement.getPointDualInternalVariablesDualEnriched(naturalCoordsSon);
          // } catch (Exception e) {
          // // TODO Auto-generated catch block
          // e.printStackTrace();
          // }
          // } else {

          try {
            aproxStresses = localCloudElement.getPointDualInternalVariables(naturalCoordsSon);
          } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
          }
          // }

          IVector smoothStresses = aproxStresses;

          // Checking if the node is enriched with crack functions:
          if (node.nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {
            if (!node.getArrayNodeValues(Node.ENRICHMENT_TYPE).isEmpty()) {
              for (EnrichmentType enrich : node.getArrayNodeValues(Node.ENRICHMENT_TYPE)) {
                if (enrich instanceof CrackEnrichmentMode1 || enrich instanceof CrackEnrichmentMode2 || enrich instanceof GlobalLocalEnrichment || enrich instanceof StableEnrichmentType) {

                  // Getting the singular stress field:
                  IVector singularStresses = this.getSingularStressFieldMixedMode(cartesianCoords);

                  // Calculatin the smooth stress field:
                  smoothStresses = aproxStresses.sub2(singularStresses);
                  break;
                }
              }
            }
          }

          IVector b_aux_xx = pVector.scale2(smoothStresses.getElement(0));
          IVector b_aux_yy = pVector.scale2(smoothStresses.getElement(1));
          IVector b_aux_xy = pVector.scale2(smoothStresses.getElement(2));

          b_xx.add(b_aux_xx);
          b_yy.add(b_aux_yy);
          b_xy.add(b_aux_xy);

        }
      }

    }
    bVectors.add(b_xx);
    bVectors.add(b_yy);
    bVectors.add(b_xy);

    bVectors.trimToSize();

    return bVectors;

  }

  public IMatrix getP(Node vertexNode, IVector cartesianCoords) {
    IMatrix p = null;
    double x = cartesianCoords.getElement(0);
    double y = cartesianCoords.getElement(1);

    ArrayList<EnrichmentType> enrichList = vertexNode.getArrayNodeValues(Node.ENRICHMENT_TYPE);

    if (!enrichList.isEmpty()) {
      int cont = 0;
      for (EnrichmentType enrich : enrichList) {
        if (enrich instanceof PolynomialEnrichment) {
          cont++;
          int numberOfParam = ((PolynomialEnrichment) enrich).getNumberOfParameters();
          if (numberOfParam == 3 ) {
            // P1 = x, y, xy
            // Complete quadratic polynomial:

            p = new IMatrix(1, 6);

            p.setElement(0, 0, 1.0);
            p.setElement(0, 1, x);
            p.setElement(0, 2, y);
            p.setElement(0, 3, Math.pow(x, 2.0));
            p.setElement(0, 4, x * y);

            p.setElement(0, 5, Math.pow(y, 2.0));

            // p.setElement(0, 6, Math.pow(x, 2.0) * y);
            // p.setElement(0, 7, x * Math.pow(y, 2.0));
            // p.setElement(0, 8, Math.pow(x, 2.0) * Math.pow(y, 2.0));

            // p = new IMatrix(1, 4);
            //
            // p.setElement(0, 0, 1.0);
            // p.setElement(0, 1, x);
            // p.setElement(0, 2, y);
            // p.setElement(0, 3, x * y);

            // p.setElement(0, 4, Math.pow(x, 2.0) );
            // p.setElement(0, 5, Math.pow(y, 2.0));

          } else if(numberOfParam == 5) {
         // P2 com completeShapeFunctions
            p = new IMatrix(1, 8);
            
            p.setElement(0, 0, 1.0);
            p.setElement(0, 1, x);
            p.setElement(0, 2, y);
            p.setElement(0, 3, Math.pow(x, 2.0));
            p.setElement(0, 4, x * y);

            p.setElement(0, 5, Math.pow(y, 2.0));
            
             p.setElement(0, 6, Math.pow(x, 2.0) * y);
             p.setElement(0, 7, x * Math.pow(y, 2.0));
             p.setElement(0, 8, Math.pow(x, 2.0) * Math.pow(y, 2.0));

             p.setElement(0, 9, Math.pow(x, 3.0) );
             p.setElement(0, 10,  Math.pow(y, 3.0));
          } else if(numberOfParam == 10) {
            
         // P3 com completeShapeFunctions
            p = new IMatrix(1, 10);
            
            p.setElement(0, 0, 1.0);
            p.setElement(0, 1, x);
            p.setElement(0, 2, y);
            p.setElement(0, 3, Math.pow(x, 2.0));
            p.setElement(0, 4, x * y);

            p.setElement(0, 5, Math.pow(y, 2.0));

             p.setElement(0, 6, Math.pow(x, 3.0) );
             p.setElement(0, 7,  Math.pow(y, 3.0));
             
             p.setElement(0, 8, Math.pow(x, 4.0) );
             p.setElement(0, 9,  Math.pow(y, 4.0));
          }
          break;
        }
      }

      if (cont == 0) {

        // Linear polynomial
        p = new IMatrix(1, 4);

        p.setElement(0, 0, 1.0);
        p.setElement(0, 1, x);
        p.setElement(0, 2, y);
        p.setElement(0, 3, x * y);
      }
    }

    else {
      // Linear polynomial
      p = new IMatrix(1, 4);

      p.setElement(0, 0, 1.0);
      p.setElement(0, 1, x);
      p.setElement(0, 2, y);
      p.setElement(0, 3, x * y);
    }
    return p;
  }

  public IVector getSingularStressFieldMixedMode(IVector cartesianCoords) {
    IVector singularStresses = new IVector(3);

    // Cartesian coordinates:

    // Polar coordinates:
    ArrayList<Double> polarCoordinates = this.getPolarCoordinates(cartesianCoords);

    double r = polarCoordinates.get(0);

    double theta = polarCoordinates.get(1);

    if (theta > Math.PI) {
      theta = theta - 2.0 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2.0 * Math.PI;
    }

    double cos = Math.cos(0.5 * theta);
    double sin = Math.sin(0.5 * theta);

    double kI = this.getModel().getkI();

    double kII = this.getModel().getkII();
    if (this.isDualProblem()) {
      kI = this.getModel().getDualkI();

      kII = this.getModel().getDualkII();
    }

    double constant1 = kI / (Math.sqrt(2.0 * Math.PI * r));
    double constant2 = kII / (Math.sqrt(2.0 * Math.PI * r));

    // Stress components for mode I and II:

    double sigma_xx = constant1 * cos * (1.0 - sin * Math.sin(1.5 * theta)) - constant2 * (sin * (2.0 + cos * Math.cos(1.5 * theta)));
    double sigma_yy = constant1 * cos * (1.0 + sin * Math.sin(1.5 * theta)) + constant2 * (sin * cos * Math.cos(1.5 * theta));
    double sigma_xy = constant1 * cos * (sin * Math.cos(1.5 * theta)) + constant2 * (cos * (1.0 - sin * Math.sin(1.5 * theta)));

    singularStresses.setElement(0, sigma_xx);
    singularStresses.setElement(1, sigma_yy);
    singularStresses.setElement(2, sigma_xy);

    return singularStresses;
  }

  public IVector getSingularStressFieldMode1(IVector cartesianCoords) {
    IVector singularStresses = new IVector(3);

    // Cartesian coordinates:

    // Polar coordinates:
    ArrayList<Double> polarCoordinates = this.getPolarCoordinates(cartesianCoords);

    double r = polarCoordinates.get(0);

    double theta = polarCoordinates.get(1);

    if (theta > Math.PI) {
      theta = theta - 2.0 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2.0 * Math.PI;
    }

    double cos = Math.cos(0.5 * theta);
    double sin = Math.sin(0.5 * theta);

    double kI = this.getModel().getkI();

    double constant1 = kI / (Math.sqrt(2.0 * Math.PI * r));

    // Stress components for mode I:

    double sigma_xx = constant1 * cos * (1.0 - sin * Math.sin(1.5 * theta));
    double sigma_yy = constant1 * cos * (1.0 + sin * Math.sin(1.5 * theta));
    double sigma_xy = constant1 * cos * (sin * Math.cos(1.5 * theta));

    singularStresses.setElement(0, sigma_xx);
    singularStresses.setElement(1, sigma_yy);
    singularStresses.setElement(2, sigma_xy);

    return singularStresses;
  }

  public IVector getSingularStressFieldMode2(IVector cartesianCoords) {
    IVector singularStresses = new IVector(3);

    // Cartesian coordinates:

    // Polar coordinates:
    ArrayList<Double> polarCoordinates = this.getPolarCoordinates(cartesianCoords);

    double r = polarCoordinates.get(0);

    double theta = polarCoordinates.get(1);

    if (theta > Math.PI) {
      theta = theta - 2.0 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2.0 * Math.PI;
    }

    double cos = Math.cos(0.5 * theta);
    double sin = Math.sin(0.5 * theta);

    double kII = this.getModel().getkII();

    double constant2 = kII / (Math.sqrt(2.0 * Math.PI * r));

    // Stress components for mode II:

    double sigma_xx = -1.0 * constant2 * (sin * (2.0 + cos * Math.cos(1.5 * theta)));
    double sigma_yy = constant2 * (sin * cos * Math.cos(1.5 * theta));
    double sigma_xy = constant2 * (cos * (1.0 - sin * Math.sin(1.5 * theta)));

    singularStresses.setElement(0, sigma_xx);
    singularStresses.setElement(1, sigma_yy);
    singularStresses.setElement(2, sigma_xy);

    return singularStresses;
  }

  public void calculateNodalParameters() {

    for (Node node : this.getModel().getNodesList()) {

      IMatrix a = this.assembleA(node);

      ArrayList<IVector> bVectors = this.assembleB(node);

      try {
        this.calculateNodalParameters(node, a, bVectors.get(0), 1);

        this.calculateNodalParameters(node, a, bVectors.get(1), 2);
        this.calculateNodalParameters(node, a, bVectors.get(2), 3);

      } catch (Exception e) {
        e.printStackTrace();
      }
    }

  }

  /**
   * Returns the nodal parameters of the recovered stresses. Integer d
   * identifies the stress component.
   * 
   * @author Gabriela Fonseca
   */
  public void calculateNodalParameters(Node node, IMatrix a, IVector b, int d) throws Exception {

    // Setting Ad and Fd:
    sel.setBVector(b);
    sel.setAMatrix(a);

    // Getting the solver:

    sel.choleskySolver(a, b);

    // Storing the nodal parameters of the polynomial expansion:
    this.setNodalA(node, sel.getXVector(), d);

  }

  public void setNodalA(Node node, IVector x, int d) {

    ArrayList<Double> a = new ArrayList<Double>();
    for (int i = 0; i < x.getSize(); i++) {
      double auxX = x.getElement(i);
      a.add(auxX);
    }

    if (d == 1) {
      if (this.isDualProblem()) {
        node.getNodeValues(Node.DUAL_NODAL_PARAM_SPR_1).setPointValueAsDouble(a);
      } else {
        node.getNodeValues(Node.NODAL_PARAM_SPR_1).setPointValueAsDouble(a);
      }

    } else if (d == 2) {
      if (this.isDualProblem()) {
        node.getNodeValues(Node.DUAL_NODAL_PARAM_SPR_2).setPointValueAsDouble(a);
      } else {
        node.getNodeValues(Node.NODAL_PARAM_SPR_2).setPointValueAsDouble(a);
      }
    } else if (d == 3) {
      if (this.isDualProblem()) {
        node.getNodeValues(Node.DUAL_NODAL_PARAM_SPR_3).setPointValueAsDouble(a);
      } else {
        node.getNodeValues(Node.NODAL_PARAM_SPR_3).setPointValueAsDouble(a);
      }
    }
  }

  /**
   * Sets the nodal parameters of the recovered solution in the nodes.
   * 
   * @author Gabriela Fonseca
   * @param x the nodal parameters of the recovered stresses.
   */
  public void setXErrorSPR(Node node, IVector x, int d) {

    IVector a = new IVector(4);
    for (int i = 0; i < x.getSize(); i++) {
      double auxX = x.getElement(i);
      a.setElement(i, auxX);
    }

    IVector pNodal = new IVector(4);

    double xNode = node.getPoint().getX();
    double yNode = node.getPoint().getY();

    pNodal.setElement(0, 1);
    pNodal.setElement(1, xNode);
    pNodal.setElement(2, yNode);
    pNodal.setElement(3, xNode * yNode);

    double nodalRecovStress = pNodal.dot(a);

    // Storing in a dual point values:
    ArrayList<Double> nodalRecovStressArray = new ArrayList<Double>();
    nodalRecovStressArray.add(nodalRecovStress);

    if (d == 1) {
      node.getNodeValues(Node.NODAL_PARAM_SPR_1).setPointValueAsDouble(nodalRecovStressArray);

      // node.setNodeValues(Node.NODAL_PARAM_SPR_1, x);
    } else if (d == 2) {
      node.getNodeValues(Node.NODAL_PARAM_SPR_2).setPointValueAsDouble(nodalRecovStressArray);
      // node.setNodeValues(Node.NODAL_PARAM_SPR_2, x);
    } else if (d == 3) {
      node.getNodeValues(Node.NODAL_PARAM_SPR_3).setPointValueAsDouble(nodalRecovStressArray);
      // node.setNodeValues(Node.NODAL_PARAM_SPR_3, x);
    }

  }

  public ArrayList<Element> getNodeCloud(Node node) {
    ArrayList<Element> cloud = new ArrayList<Element>();

    for (Element element : this.model.getElementsList()) {
      for (ElementNode elementNode : element.getIncidence()) {
        // Comparing the node coordinates instead of the labels
        IPoint3d nodeCoords = elementNode.getNode().getPoint();
        if (node.getPoint().equals(nodeCoords)) {
          cloud.add(element);

        }
      }
    }

    cloud.trimToSize();
    return cloud;
  }

  /**
   * Exact global error for the aysmptotic problem of Lins et al. (2019).
   * 
   * @author Gabriela Fonseca
   * @throws Exception
   */
  public double[] getGlobalExactEnergyNormErrorAndSolutionNorm() throws Exception {

    double[] globalNorms = new double[2];
    double globalError = 0.0;
    double globalSolution = 0.0;

    // Calculating the error in each element:
    for (Element element : this.getModel().getElementsList()) {

      double elementNorms[] = this.getElementExactEnergyNormErrorAndSolutionNorm((GFemElement) element);

      double e = elementNorms[0];
      double s = elementNorms[1];

      // Printing the error in each element:
      // System.out.println(" Exact Error in element " + element.getLabel() +
      // " = " + e);

      double e2 = Math.pow(e, 2.0);
      double s2 = Math.pow(s, 2.0);

      // Adding the contribution of each element
      globalError += e2;
      globalSolution += s2;

    }

    double globalErrorNorm = Math.sqrt(globalError);
    double globalSolutionNorm = Math.sqrt(globalSolution);

    globalNorms[0] = globalErrorNorm;
    globalNorms[1] = globalSolutionNorm;

    return globalNorms;
  }
  /**
   * Returns the energy norm of the approximated solution.
   * 
   * @author Gabriela Fonseca
   */
  public double getAproxSolutionEnergyNorm(ArrayList<Element> elemList) throws Exception {

    double globalEnergyNorm = 0.0;

    // Calculating the error in each element:
    for (Element element : elemList) {

      double e = this.getElementAproxSolutionEnergyNorm((GFemElement) element);
      ((GFemElement) element).setElementValues(GFemElement.APROX_SOLUTION_ENERGY_NORM, e);

      double e2 = Math.pow(e, 2.0);

      // Adding the contribution of each element
      globalEnergyNorm += e2;

    }

    // Error norm:
    double globalErrorNorm = Math.sqrt(globalEnergyNorm);

    return globalErrorNorm;
  }
  
  
  /**
   * Returns the exact error in energy norm of the element. Lins et al. 2019
   * 
   * @author Gabriela Fonseca
   */
  public double[] getElementExactEnergyNormErrorAndSolutionNorm(GFemElement element) throws Exception {

    double[] norms = new double[2];

    double energyError = 0.0;
    double solutionNorm = 0.0;

    GFemAnalysisModel analysisModel = (GFemAnalysisModel) element.getAnalysisModel();

    IMatrix cN = element.getLocalCartesianNodalCoordsMatrix();

    ListIterator<GFemElement> le = ((ArrayList<GFemElement>) element.getElementValues("LOCAL_ELEMENTS")).listIterator();
    while (le.hasNext()) {

      GFemElement sonElement = le.next();

      ListIterator<Degeneration> gns = sonElement.getDegenerations().listIterator();

      while (gns.hasNext()) { // Loop over the integration points

        Degeneration degeneration = gns.next();

        // Natural coordinates in localCloudElement (son):
        double[] naturalCoordsSon = degeneration.getRepresentation().getNaturalcoords().toDouble();

        // Cartesian coordinates:
        IVector cartesianCoords = sonElement.getCartesianPointCoords(naturalCoordsSon);

        // Natural coordinates in cloudElement (father):
        double[] naturalCoordsFather = element.getNaturalCoords(new IPoint3d(cartesianCoords.getElement(0), cartesianCoords.getElement(1), cartesianCoords.getElement(2))).getCoords();
        // 1) Getting the GFEM stresses:

        IVector stresses = null;
        // if (this.getModel().isDualProblem() && this.enrichedGlobalProblem) {
        // stresses =
        // sonElement.getPointDualInternalVariablesDualEnriched(naturalCoordsSon);
        // } else {

        stresses = sonElement.getPointDualInternalVariables(naturalCoordsSon);
        // }

        // 2) Getting the exact stresses:

        IVector exactStresses = new IVector(3);

        int mode = ((GFemElement) element).getMode();

        if (mode == 1) {
          exactStresses = this.getAsymptoticSolutionMode1(naturalCoordsFather, element);
        } else if (mode == 2) {
          exactStresses = this.getAsymptoticSolutionMode2(naturalCoordsFather, element);
        } else if (mode == 3) {
          exactStresses = this.getAsymptoticSolutionMixedMode(naturalCoordsFather, element);
        }

        // 3) Subtracting Sigma* - Sigma

        IVector diff = exactStresses.sub2(stresses);

        // 3) Getting the C matrix (Compliance matrix: {strain} = [C] {Stress})
        IMatrix C = null;

        if (analysisModel instanceof GFemPlaneStress) {
          PlaneStress auxAnalysisModel = new PlaneStress();

          C = auxAnalysisModel.getCompliance(degeneration.getMaterial().getPs());

        } else if (analysisModel instanceof GFemPlaneStrain) {

          PlaneStrain auxAnalysisModel = new PlaneStrain();

          C = auxAnalysisModel.getCompliance(degeneration.getMaterial().getPs());

        }

        // 4) Multiplying by C: exact error

        IVector cxDiff = C.mul(diff);

        // 4) Multiplying by C: solution norm

        IVector cxExactStresses = C.mul(exactStresses);

        // Computing the error in energy norm:

        double tempEnergyNormError = IVector.mul(diff, cxDiff);

        // Computing the exact solution norm:

        double tempSolutionNorm = IVector.mul(exactStresses, cxExactStresses);

        // Getting the integration factors

        double integrationFactor = analysisModel.getIntegrationFactor(null, cN, degeneration.getGeometricProperties());
        double weight = degeneration.getRepresentation().getWeight();
        double jac = analysisModel.getJacobianTransformation(sonElement.getShape().getOriginalShape().getDerivedShapeFunction(naturalCoordsSon, sonElement.getLocalCartesianNodalCoordsMatrix()),
            sonElement.getLocalCartesianNodalCoordsMatrix());
        // if (element.isRedefined()) {
        // jac = 1.0;
        // }
        double coeff = element.getElmCoefficient();

        tempEnergyNormError = tempEnergyNormError * weight * jac * integrationFactor * coeff;

        tempSolutionNorm = tempSolutionNorm * weight * jac * integrationFactor * coeff;

        energyError += tempEnergyNormError;

        solutionNorm += tempSolutionNorm;

      }

    }

    double energyNormError = Math.sqrt(energyError);

    DoublePointValues aux = new DoublePointValues();

    aux.addDoublePointValue(0, energyNormError);

    for (ElementNode n : element.getIncidence()) {
      n.setElementNodeValues(ElementNode.EXACT_ERROR, aux);
    }

    element.setElementValues(GFemElement.EXACT_ERROR, energyNormError);

    double elementSolutionNorm = Math.sqrt(solutionNorm);

    norms[0] = energyNormError;
    norms[1] = elementSolutionNorm;

    return norms;
  }

  /**
   * Returns the exact error in energy norm of the element. Lins et al. 2019
   * 
   * @author Gabriela Fonseca
   */

  /**
   * Returns the Asymptotic Solution in the gauss point. See Section 6.2 of
   * "Efficient and Accurate Stress Recovery Procedure and A-Posteriori Error
   * Estimator for the Stable Generalized/Extended Finite Element Method" by
   * Lins et al. (2019).
   * 
   * @author Gabriela Fonseca
   */
  public IVector getAsymptoticSolutionMixedMode(double[] naturalCoords, GFemElement element) {

    IVector modeI = this.getAsymptoticSolutionMode1(naturalCoords, element);
    IVector modeII = this.getAsymptoticSolutionMode2(naturalCoords, element);

    IVector mixedMode = new IVector(3);
    mixedMode.add(modeI, modeII);

    return mixedMode;
  }

  /**
   * Returns the Asymptotic Solution for mode I in the gauss point. See Section
   * 6.2 of "Efficient and Accurate Stress Recovery Procedure and A-Posteriori
   * Error Estimator for the Stable Generalized/Extended Finite Element Method"
   * by Lins et al. (2019).
   * 
   * @author Gabriela Fonseca
   */
  public IVector getAsymptoticSolutionMode1(double[] naturalCoords, GFemElement element) {

    // Cartesian coordinates:
    IVector cartesianCoordinates = element.getCartesianPointCoords(naturalCoords);

    // Polar coordinates:
    ArrayList<Double> polarCoordinates = this.getPolarCoordinates(cartesianCoordinates);

    double r = polarCoordinates.get(0);

    double theta = polarCoordinates.get(1);

    if (theta > Math.PI) {
      theta = theta - 2.0 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2.0 * Math.PI;
    }

    // Stress components for mode I:

    double sigma_xx_1 = (1.0 / (4.0 * Math.sqrt(r))) * (3.0 * Math.cos(0.5 * theta) + Math.cos(2.5 * theta));
    double sigma_yy_1 = (1.0 / (4.0 * Math.sqrt(r))) * (5.0 * Math.cos(0.5 * theta) - Math.cos(2.5 * theta));
    double sigma_xy_1 = (1.0 / (4.0 * Math.sqrt(r))) * (Math.sin(2.5 * theta) - Math.sin(0.5 * theta));

    IVector exactStresses = new IVector(3);

    exactStresses.setElement(0, sigma_xx_1);
    exactStresses.setElement(1, sigma_yy_1);
    exactStresses.setElement(2, sigma_xy_1);

    return exactStresses;
  }

  /**
   * Returns the Asymptotic Solution for mode II in the gauss point. See Section
   * 6.2 of "Efficient and Accurate Stress Recovery Procedure and A-Posteriori
   * Error Estimator for the Stable Generalized/Extended Finite Element Method"
   * by Lins et al. (2019).
   * 
   * @author Gabriela Fonseca
   */
  public IVector getAsymptoticSolutionMode2(double[] naturalCoords, GFemElement element) {

    // Cartesian coordinates:
    IVector cartesianCoordinates = element.getCartesianPointCoords(naturalCoords);

    // Polar coordinates:
    ArrayList<Double> polarCoordinates = this.getPolarCoordinates(cartesianCoordinates);

    double r = polarCoordinates.get(0);

    double theta = polarCoordinates.get(1);

    if (theta > Math.PI) {
      theta = theta - 2.0 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2.0 * Math.PI;
    }

    // Stress components for mode II:

    double sigma_xx_2 = (-1.0 / (4.0 * Math.sqrt(r))) * (7.0 * Math.sin(0.5 * theta) + Math.sin(2.5 * theta));
    double sigma_yy_2 = (1.0 / (4.0 * Math.sqrt(r))) * (-1.0 * Math.sin(0.5 * theta) + Math.sin(2.5 * theta));
    double sigma_xy_2 = (1.0 / (4.0 * Math.sqrt(r))) * (Math.cos(2.5 * theta) + 3.0 * Math.cos(0.5 * theta));

    IVector exactStresses = new IVector(3);

    exactStresses.setElement(0, sigma_xx_2);
    exactStresses.setElement(1, sigma_yy_2);
    exactStresses.setElement(2, sigma_xy_2);

    return exactStresses;
  }

  /**
   * Returns the polar coordinates of the point. See Appendix A of the phd
   * thesis of Rafael Marques Lins.
   * 
   * @author Gabriela Fonseca
   * @param cartesianCoordinates vector in global cartesian coordinates
   */
  public ArrayList<Double> getPolarCoordinates(IVector cartesianCoordinates) {

    double theta0 = 0.0;
    double XcrackTip = 0.0;
    double YcrackTip = 0.0;

    if (this.enrichedGlobalProblem) {

      CrackErrorEstimation crackEnrichedGlP = model.getCrackErrorEstimation().get(0);

      theta0 = crackEnrichedGlP.getLastTheta0();
      XcrackTip = crackEnrichedGlP.getLastPoint().getX();
      YcrackTip = crackEnrichedGlP.getLastPoint().getY();

    } else {

      NewLefmCrackGrowthByGfem crack = this.getModel().getDiscontinuitiesNewLefmCrack().get(0);

      theta0 = crack.getLastTheta0();
      XcrackTip = crack.getLastPoint().getX();
      YcrackTip = crack.getLastPoint().getY();
    }

    double Xp = cartesianCoordinates.getElement(0);
    double Yp = cartesianCoordinates.getElement(1);

    double cosTheta0 = Math.cos(theta0);
    double sinTheta0 = Math.sin(theta0);

    // 1) Local coordinates x and y from global coordinates X and Y:

    double xp = (Xp - XcrackTip) * cosTheta0 + (Yp - YcrackTip) * sinTheta0;
    double yp = -(Xp - XcrackTip) * sinTheta0 + (Yp - YcrackTip) * cosTheta0;

    // 2) Polar coordinates r and theta from local coordinates x and y:

    double r = Math.sqrt(Math.pow(xp, 2.0) + Math.pow(yp, 2.0));

    double theta;

    if (Math.abs(xp) < 1E-6) {
      theta = 0.0;
    } else {

      theta = Math.acos(xp / r);

    }

    // Correcting theta in the 3rd and 4th quadrants:

    if (xp < 0 & yp < 0) { // 3rd quadrant

      theta = 2.0 * Math.PI - theta;

    } else if (xp > 0 & yp < 0) { // 4th quadrant

      theta = 2.0 * Math.PI - theta;

    } else if (Math.abs(xp) < 1E-9 & yp < 0) {

      theta = 3.0 * Math.PI / 2.0;
    }

    // Storing r and theta
    ArrayList<Double> polarCoords = new ArrayList<Double>();
    polarCoords.add(r);
    polarCoords.add(theta);

    return polarCoords;
  }

  /**
   * Returns the global relative error.
   * 
   * @author Gabriela Fonseca
   */
  public double getExactRelativeError(ArrayList<Element> elemList) {

    double errorSum2 = 0.0;
    double solutionSum2 = 0.0;

    for (Element element : elemList) {

      double errorNorm = 0.0;
      try {
        errorNorm = (double) ((GFemElement) element).getElementValues(GFemElement.EXACT_ERROR);
      } catch (Exception e) {
        e.printStackTrace();
      }
      double e2 = errorNorm * errorNorm;

      errorSum2 += e2;

      double solutionEnergyNorm = 0.0;

      try {
        solutionEnergyNorm = this.getElementExactSolutionEnergyNorm((GFemElement) element);
      } catch (Exception e1) {
        e1.printStackTrace();
      }

      double u2 = solutionEnergyNorm * solutionEnergyNorm;

      solutionSum2 += u2;

    }

    double relativeError = Math.sqrt(errorSum2) / Math.sqrt(solutionSum2);

    return relativeError;
  }

  /**
   * Returns the global relative error.
   * 
   * @author Gabriela Fonseca
   */
  public double getEstimatedRelativeError(ArrayList<Element> elemList) {

    double errorSum2 = 0.0;
    double solutionSum2 = 0.0;

    for (Element element : elemList) {

      double errorNorm = 0.0;
      try {
        errorNorm = (double) ((GFemElement) element).getElementValues(GFemElement.ERROR_SPR);
      } catch (Exception e) {
        e.printStackTrace();
      }
      double e2 = errorNorm * errorNorm;

      errorSum2 += e2;

      double solutionEnergyNorm = 0.0;

      try {
        solutionEnergyNorm = (double) ((GFemElement) element).getElementValues(GFemElement.APROX_SOLUTION_ENERGY_NORM);
      } catch (Exception e1) {
        e1.printStackTrace();
      }

      double u2 = solutionEnergyNorm * solutionEnergyNorm;

      solutionSum2 += u2;

    }

    double estimatedSolutionNorm = solutionSum2 + errorSum2;
    double relativeError = Math.sqrt(errorSum2) / Math.sqrt(estimatedSolutionNorm);

    return relativeError;
  }

  /**
   * Returns the energy norm of the approximated solution of the desired
   * element.
   * 
   * @author Gabriela Fonseca
   */

  public double getElementExactSolutionEnergyNorm(GFemElement element) {

    double energyError = 0.0;

    GFemAnalysisModel analysisModel = (GFemAnalysisModel) element.getAnalysisModel();

    IMatrix cN = element.getLocalCartesianNodalCoordsMatrix();

    ListIterator<GFemElement> le = ((ArrayList<GFemElement>) element.getElementValues("LOCAL_ELEMENTS")).listIterator();
    while (le.hasNext()) {

      GFemElement sonElement = le.next();

      ListIterator<Degeneration> gns = sonElement.getDegenerations().listIterator();

      while (gns.hasNext()) { // Loop over the integration points

        Degeneration degeneration = gns.next();

        // Natural coordinates in localCloudElement (son):
        double[] naturalCoordsSon = degeneration.getRepresentation().getNaturalcoords().toDouble();

        // Cartesian coordinates:
        IVector cartesianCoords = sonElement.getCartesianPointCoords(naturalCoordsSon);

        // Natural coordinates in cloudElement (father):
        double[] naturalCoordsFather = element.getNaturalCoords(new IPoint3d(cartesianCoords.getElement(0), cartesianCoords.getElement(1), cartesianCoords.getElement(2))).getCoords();

        // 2) Getting the exact stresses:

        IVector exactStresses = new IVector(3);

        int mode = ((GFemElement) element).getMode();

        if (mode == 1) {
          exactStresses = this.getAsymptoticSolutionMode1(naturalCoordsFather, element);
        } else if (mode == 2) {
          exactStresses = this.getAsymptoticSolutionMode2(naturalCoordsFather, element);
        } else if (mode == 3) {
          exactStresses = this.getAsymptoticSolutionMixedMode(naturalCoordsFather, element);
        }

        // 3) Getting the C matrix (Compliance matrix: {strain} = [C] {Stress})
        IMatrix C = null;

        if (analysisModel instanceof GFemPlaneStress) {
          PlaneStress auxAnalysisModel = new PlaneStress();

          C = auxAnalysisModel.getCompliance(degeneration.getMaterial().getPs());

        } else if (analysisModel instanceof GFemPlaneStrain) {

          PlaneStrain auxAnalysisModel = new PlaneStrain();

          C = auxAnalysisModel.getCompliance(degeneration.getMaterial().getPs());

        }

        // 4) Multiplying by C

        IVector cxStresses = C.mul(exactStresses);

        // Computing the error in energy norm:

        double tempEnergyNormError = IVector.mul(exactStresses, cxStresses);

        // Getting the integration factors

        double integrationFactor = analysisModel.getIntegrationFactor(null, cN, degeneration.getGeometricProperties());
        double weight = degeneration.getRepresentation().getWeight();
        double jac = analysisModel.getJacobianTransformation(sonElement.getShape().getOriginalShape().getDerivedShapeFunction(naturalCoordsSon, sonElement.getLocalCartesianNodalCoordsMatrix()),
            sonElement.getLocalCartesianNodalCoordsMatrix());
        // if (element.isRedefined()) {
        // jac = 1.0;
        // }
        double coeff = element.getElmCoefficient();

        tempEnergyNormError = tempEnergyNormError * weight * jac * integrationFactor * coeff;

        energyError += tempEnergyNormError;

      }

    }

    double energyNormError = Math.sqrt(energyError);

    return energyNormError;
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
   * Returns the global estimated relative error.
   * 
   * @author Gabriela Fonseca
   */
  public double getGlobalEstimatedRelativeError() {

    double solutionEnergyNorm = this.getGlobalSolutionNorm();
    double errorEnergyNorm = this.getGlobalEstError();

    double aux = Math.pow(solutionEnergyNorm, 2.0) + Math.pow(errorEnergyNorm, 2.0);
    aux = Math.sqrt(aux);

    double relativeError = errorEnergyNorm / aux;

    return relativeError;
  }

  /**
   * Returns the global relative error.
   * 
   * @author Gabriela Fonseca
   */
  public double getGlobalExactRelativeError() {

    double exactSolutionEnergyNorm = this.getGlobalExactSolutionNorm();
    double exactErrorEnergyNorm = this.getGlobalExactError();

    double relativeError = exactErrorEnergyNorm / exactSolutionEnergyNorm;

    return relativeError;
  }

  /**
   * This method stores the cloud error in each node of the model.
   */
  public void setCloudError() {

    double maxCloudError = 0.0;

    for (Node node : this.getModel().getNodesList()) {
      double cloudError = 0.0;
      ArrayList<Element> nodalCloud = this.getNodeCloud(node);

      for (Element cloudElement : nodalCloud) {
        double estError = (double) ((GFemElement) cloudElement).getElementValues(GFemElement.ERROR_SPR);
        cloudError += estError;
      }
      cloudError = cloudError / nodalCloud.size();

      node.setCloudError(cloudError);

      if (cloudError > maxCloudError) {
        maxCloudError = cloudError;
      }

    }

    this.setMaxCloudEstError(maxCloudError);
  }

  /**
   * This method calculates the local effectivity index of each element. See
   * R�denas et al. (2008): A recovery-type error estimator for the extended
   * finite element method based on singular + smooth stress field splitting.
   * 
   * @author Gabriela Fonseca
   */
  public void calculateDIndex() {

    double d = 0;

    double averageD = 0.0;

    for (Element element : this.getModel().getElementsList()) {

      double estimatedError = (Double) ((GFemElement) element).getElementValues(GFemElement.ERROR_SPR);
      double exactError = (Double) ((GFemElement) element).getElementValues(GFemElement.EXACT_ERROR);

      double effectivityIndex = estimatedError / exactError;
      if (effectivityIndex >= 1.0) {
        d = effectivityIndex - 1.0;
      } else {
        d = 1.0 - (1.0 / effectivityIndex);
      }

      ((GFemElement) element).setElementValues(GFemElement.LOCAL_EFFECTIVITY, d);

      // Used in the post processor:

      DoublePointValues aux = new DoublePointValues();

      aux.addDoublePointValue(0, d);

      for (ElementNode n : element.getIncidence()) {
        n.setElementNodeValues(ElementNode.LOCAL_EFFECTIVITY, aux);
      }

      averageD += d;
    }

    averageD = averageD / this.getModel().getElementsList().size();
    System.out.println("MEAN D INDEX = " + averageD);
  }

  public GFemModel getModel() {
    return model;
  }

  public void setModel(GFemModel model) {
    this.model = model;
  }

  public boolean isEnrichedGlobalProblem() {
    return enrichedGlobalProblem;
  }

  public void setEnrichedGlobalProblem(boolean enrichedGlobalProblem) {
    this.enrichedGlobalProblem = enrichedGlobalProblem;
  }

  public CrackErrorEstimation getCrackInEnrichedGlobalProblem() {
    return crackInEnrichedGlobalProblem;
  }

  public void setCrackInEnrichedGlobalProblem(CrackErrorEstimation crackInEnrichedGlobalProblem) {
    this.crackInEnrichedGlobalProblem = crackInEnrichedGlobalProblem;
  }

  public boolean isAsymptoticProblem() {
    return asymptoticProblem;
  }

  public void setAsymptoticProblem(boolean asymptoticProblem) {
    this.asymptoticProblem = asymptoticProblem;
  }

  public double getGlobalEstError() {
    return globalEstError;
  }

  public void setGlobalEstError(double globalEstError) {
    this.globalEstError = globalEstError;
  }

  public double getGlobalSolutionNorm() {
    return globalSolutionNorm;
  }

  public void setGlobalSolutionNorm(double globalSolutionNorm) {
    this.globalSolutionNorm = globalSolutionNorm;
  }

  public double getGlobalExactSolutionNorm() {
    return globalExactSolutionNorm;
  }

  public void setGlobalExactSolutionNorm(double globalExactSolutionNorm) {
    this.globalExactSolutionNorm = globalExactSolutionNorm;
  }

  public double getGlobalExactError() {
    return globalExactError;
  }

  public void setGlobalExactError(double globalExactError) {
    this.globalExactError = globalExactError;
  }

  public double getRelativeExactError() {
    return relativeExactError;
  }

  public void setRelativeExactError(double relativeExactError) {
    this.relativeExactError = relativeExactError;
  }

  public double getRelativeEstimatedError() {
    return relativeEstimatedError;
  }

  public void setRelativeEstimatedError(double relativeEstimatedError) {
    this.relativeEstimatedError = relativeEstimatedError;
  }

  public double getEffectivityIndex() {
    return effectivityIndex;
  }

  public void setEffectivityIndex(double effectivityIndex) {
    this.effectivityIndex = effectivityIndex;
  }

  public boolean isDualProblem() {
    return dualProblem;
  }

  public void setDualProblem(boolean dualProblem) {
    this.dualProblem = dualProblem;
  }

  public LinearEquationSystems getSel() {
    return sel;
  }

  @Override
  public IMatrix getCoefficientsMatrix() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getIndependentVector() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getNodalParameters() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  public int getSolverType() {
    return solverType;
  }

  public void setSolverType(int solverType) {
    this.solverType = solverType;
  }

  public ArrayList<Double> getErrorList() {
    return errorList;
  }

  public void setErrorList(ArrayList<Double> errorList) {
    this.errorList = errorList;
  }

  public double getMaxElementEstError() {
    return maxElementEstError;
  }

  public void setMaxElementEstError(double maxElementEstError) {
    this.maxElementEstError = maxElementEstError;
  }

  public double getMaxCloudEstError() {
    return maxCloudEstError;
  }

  public void setMaxCloudEstError(double maxCloudEstError) {
    this.maxCloudEstError = maxCloudEstError;
  }

  // END CONSTRUCTORS

  // BEGIN METHODS

}
