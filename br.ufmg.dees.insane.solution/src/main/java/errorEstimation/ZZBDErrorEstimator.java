package errorEstimation;

import br.ufmg.dees.insane.analysismodel.GFemAnalysisModel;
import br.ufmg.dees.insane.analysismodel.GFemPlaneStrain;
import br.ufmg.dees.insane.analysismodel.GFemPlaneStress;
import br.ufmg.dees.insane.analysismodel.PlaneStrain;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.CrackErrorEstimation;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.NewLefmCrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.BranchFunctionsEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.CrackEnrichmentMode1;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.CrackEnrichmentMode2;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.DiscontinuousEnrichment;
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
import br.ufmg.dees.insane.util.linearalgebra.SparseMatrix;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.TreeSet;

/**
 * A class representing the ZZ-BD error estimator. Used on 2D GFEM models that
 * may contain a crack (class NewLEFMCrackGrowthByGFem). See "Efficient and
 * Accurate Stress Recovery Procedure and A-Posteriori Error Estimator for the
 * Stable Generalized/Extended Finite Element Method" by Lins et al (2019).
 * 
 * @author Gabriela Fonseca
 * @since October 2020 /**
 */
public class ZZBDErrorEstimator implements RecoveryBasedErrorEstimator {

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
   * The Ad matrix for the stress component sigma_xx
   */
  private IMatrix aD_xx;

  /**
   * The Ad matrix for the stress component sigma_yy
   */
  private IMatrix aD_yy;

  /**
   * The Ad matrix for the stress component sigma_xxy
   */
  private IMatrix aD_xy;

  /**
   * The Fd vector for the stress component sigma_xx
   */
  private IVector fd_xx;

  /**
   * The Fd vector for the stress component sigma_xx
   */
  private IVector fd_yy;

  /**
   * The Fd vector for the stress component sigma_xx
   */
  private IVector fd_xy;

  /**
   * The size of the vector X for error estimation.
   */
  private int sizeOfXerror;

  /**
   * Row pointers of the sparse data structure for error calculation.
   */
  private int[] aiError;

  /**
   * Columns pointers of the sparse data structure for error calculation.
   */
  private int[] apError;

  /**
   * True for the 3rd step of GFEM global-local analysis.
   */
  private boolean enrichedGlobalProblem;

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

  /** A list with the estimated errors of each element */
  private ArrayList<Double> errorList;

  /** The maximum element error */
  private double maxElementEstError;

  /** The minimum element error */
  private double minElementEstError;

  /** The minimum element error */
  private double recovSolutionError;

  private boolean lPanel = false;

  private ArrayList<Node> nodesEnrichedWithGL;

  private double effectivityIndex;

  private double maxCloudEstError;

  private boolean dualProblem = false;

  // END ATTRIBUTES

  // BEGIN CONSTRUCTORS

  /**
   * The default constructor
   */
  public ZZBDErrorEstimator() {

  }

  /**
   * The constructor
   */
  public ZZBDErrorEstimator(GFemModel model, int solverType) {
    this.model = model;
    this.solverType = solverType;

  }

  // END CONSTRUCTORS

  // BEGIN METHODS

  /**
   * Initializes the error calculation.
   * 
   * @author Gabriela Fonseca
   */
  @Override
  public void initError() {

    // Clearing DOFs in the enriched global problem:
    if (this.enrichedGlobalProblem || this.isDualProblem()) {
      this.clearErrorDOFS();
    }
    // já ficam armazenados na classe node:
//    this.enrichWithHeavisideFunctions();
    this.enrichWithBranchFunctions();

    this.enrichWithPolynomials();

    // Initializing DOF Labels:
    ((GFemModel) this.getModel()).initErrorZZBD();

    // Numbering equations:
    this.numberEquationsErrorZZBD();

    // Initializing the sparse matrices:
    this.setSparseDsError();
  }

  /**
   * This method triggers the error calculation and prints the local and global
   * errors.
   * 
   * @author Gabriela Fonseca
   */
  public void calculateError() throws Exception {

    // DUAL PROBLEM:
    // Only the Fd vector needs to be recalculated:
    if (this.isDualProblem()) {

      System.out.println("ZZ-BD DUAL: Assembling Fd...");
      this.assembleFd();
      System.out.println("Calculating nodal parameters...");
      this.calculateNodalParameters();

      // Para ter mapa de erro do dual no arquivo de saída, chamar:
       double globalNorms[] =
       this.getGlobalEstimatedEnergyNormErrorAndSolutionNorm();
    }

    // PRIMAL PROBLEM:
    else {
      // Measuring the time:
      long startTime = System.currentTimeMillis();
      System.out.println("\n*********** ZZ-BD ERROR ESTIMATOR ***********");
      System.out.println("*** Starting the error calculation... *** ");

      // Initializing the equations:

      this.initError();

      // Assembling Ad and Fd for the 3 stress components:
      System.out.println("Assembling Ad and Fd...");

      if (!this.isDualProblem()) {
        if (this.solverType == 1) {
          this.assembleAd2();
        } else {
          this.assembleAd();
        }
      }

      this.assembleFd();
      // this.assembleAdFd();

      // Calculating the nodal parameters:

      System.out.println("Calculating nodal parameters...");
      this.calculateNodalParameters();

      // Calculating the global error in energy norm:

      double globalNorms[] = this.getGlobalEstimatedEnergyNormErrorAndSolutionNorm();
      System.out.println("\nGLOBAL ESTIMATED ERROR (ZZ-BD)= " + globalNorms[0]);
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
        System.out.println("EFFECTIVITY INDEX (ZZ-BD) = " + theta);
        this.setEffectivityIndex(theta);
        
//        double recovStressesError = this.getGlobalRecovSolutionError();
//        System.out.println("ERROR OF THE RECOVERED SOLUTION = " + recovStressesError);

        // Local effectivity index:
        // this.calculateDIndex();

      }

      // this.getExactGlobalEnergyNormErrorCantileverBeam();

      // Relative error:

      double relativeError = this.getGlobalEstimatedRelativeError();
      System.out.println("Relative global error (estimated) = " + relativeError);
      this.setRelativeEstimatedError(relativeError);

      // Relative exact error:
      if (this.asymptoticProblem && !this.isDualProblem()) {

        // Exact relative error:
        double exactRelativeError = this.getGlobalExactRelativeError();
        this.setRelativeExactError(exactRelativeError);
        System.out.println("Relative global error (exact) = " + exactRelativeError);

      }

      // Cloud error (used in the adaptive procedure):
      this.setMaxCloudError();

      // Printing the time spent in error calculation:
      long endTime = System.currentTimeMillis();
      // System.out.printf("\nTime spent in error calculation: " + (endTime -
      // startTime) + " ms \n");
    }
  }

  /**
   * Erases the degrees of freedom associated to the error calculation.
   * 
   * @author Gabriela Fonseca
   */
  public void clearErrorDOFS() {

    ((GFemModel) this.getModel()).clearErrorDofsZZBD();

  }

  /**
   * This method stores the cloud error in each node of the model.
   */
  public void setMaxCloudError() {

    double maxCloudError = 0.0;

    for (Node node : this.getModel().getNodesList()) {
      double cloudError = 0.0;
      ArrayList<Element> nodalCloud = this.getNodeCloud(node);

      for (Element cloudElement : nodalCloud) {
        double estError = (double) ((GFemElement) cloudElement).getElementValues(GFemElement.ERROR_ZZBD);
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
   * This method triggers the recovered solution nodal parameters calculation,
   * considering the 3 stress components of the 2D elasticity problem.
   * 
   * @author Gabriela Fonseca
   */
  public void calculateNodalParameters() throws Exception {

    this.calculateNodalParameters(this.aD_xx, this.fd_xx, 1);

    this.calculateNodalParameters(this.aD_yy, this.fd_yy, 2);

    this.calculateNodalParameters(this.aD_xy, this.fd_xy, 3);
  }

  /**
   * Returns the nodal parameters of the recovered stresses. Integer d
   * identifies the stress component.
   * 
   * @author Gabriela Fonseca
   */
  public void calculateNodalParameters(IMatrix ad, IVector fd, int d) throws Exception {

    // Setting Ad and Fd:
    sel.setBVector(fd);
    sel.setAMatrix(ad);

    // Getting the solver:

    // Babuska with pre-conditioned conjugate gradients
    if (this.getSolverType() == 1) {

      sel.choleskySolver(ad, fd);
      // sel.babuskaSolverWithPccgDiag(ad, fd);

    }
    // Suite Sparse
    else if (this.getSolverType() == 201) {

      // double[] w = new double[fd.getSize()];
      // w = ((SparseMatrix) ad).sparseSolver2(fd.getVector(), w);
      // sel.setXVector(new IVector(w));

      double[] w = new double[fd.getSize()];

      w = ((SparseMatrix) ad).babuskaSparseSolver(fd.getVector(), w);
      sel.setXVector(new IVector(w));

    }

    // Storing the nodal parameters of the recovered solution:
    this.setXErrorZZBD(sel.getXVector(), d);

  }

  // public double getGoalOrientedEstimatedError() throws Exception {
  //
  // double globalError = 0.0;
  //
  // // Calculating the error in each element:
  // for (Element element : this.getModel().getElementsList()) {
  //
  // double elementError =
  // this.getElementGoalOrientedEstimatedError((GFemElement) element);
  //
  // double e2 = Math.pow(elementError, 2.0);
  //
  // // Adding the contribution of each element
  // globalError += e2;
  //
  // }
  //
  // // Maximum error:
  //
  // // Error norm:
  // double globalErrorNorm = Math.sqrt(globalError);
  //
  // return globalErrorNorm;
  // }

  // public double getElementGoalOrientedEstimatedError(GFemElement element)
  // throws Exception {

  // double norms = 0.0;
  //
  // double energyError = 0.0;
  //
  // GFemAnalysisModel analysisModel = (GFemAnalysisModel)
  // element.getAnalysisModel();
  //
  // IMatrix cN = element.getLocalCartesianNodalCoordsMatrix();
  //
  // ListIterator<GFemElement> le = ((ArrayList<GFemElement>)
  // element.getElementValues("LOCAL_ELEMENTS")).listIterator();
  // while (le.hasNext()) {
  //
  // GFemElement sonElement = le.next();
  //
  // ListIterator<Degeneration> gns =
  // sonElement.getDegenerations().listIterator();
  //
  // while (gns.hasNext()) { // Loop over the integration points
  //
  // Degeneration degeneration = gns.next();
  //
  // // Natural coordinates in localCloudElement (son):
  // double[] naturalCoordsSon =
  // degeneration.getRepresentation().getNaturalcoords().toDouble();
  //
  // // Cartesian coordinates:
  // IVector cartesianCoords =
  // sonElement.getCartesianPointCoords(naturalCoordsSon);
  //
  // // Natural coordinates in cloudElement (father):
  // double[] naturalCoordsFather = element.getNaturalCoords(new
  // IPoint3d(cartesianCoords.getElement(0), cartesianCoords.getElement(1),
  // cartesianCoords.getElement(2))).getCoords();
  //
  // // 1) Getting the GFEM stresses:
  // // The local element must call this method, with its natural
  // // coordinates.
  // IVector stresses =
  // sonElement.getPointDualInternalVariables(naturalCoordsSon);
  //
  // // 2) Getting the recovered stresses:
  //
  // // Corrigir aqui para os elementos filhos no GL 20/10/20
  // IVector recoveredStresses = this.getRecoveredStressesAtGaussPoint(element,
  // naturalCoordsFather, cartesianCoords);
  //
  // // 3) Subtracting Sigma* - Sigma
  //
  // IVector diff = recoveredStresses.sub2(stresses);
  //
  // // 3) Getting the C matrix (Compliance matrix: {strains} = [C]
  // // {Stresses})
  // IMatrix C = null;
  //
  // if (analysisModel instanceof GFemPlaneStress) {
  // PlaneStress auxAnalysisModel = new PlaneStress();
  //
  // C = auxAnalysisModel.getCompliance(degeneration.getMaterial().getPs());
  //
  // } else if (analysisModel instanceof GFemPlaneStrain) {
  //
  // PlaneStrain auxAnalysisModel = new PlaneStrain();
  //
  // C = auxAnalysisModel.getCompliance(degeneration.getMaterial().getPs());
  //
  // }
  //
  // // 4) Multiplying by C: estimated error
  //
  // IVector cxDiff = C.mul(diff);
  //
  // // 4) Multiplying by C: aprox. solution norm
  //
  // IVector cxSigma = C.mul(stresses);
  //
  // // Computing the error in energy norm:
  //
  // double tempEnergyNormError = IVector.mul(diff, cxDiff);
  //
  // // Computing the aprox. solution norm:
  //
  // double tempSolutionNorm = IVector.mul(stresses, cxSigma);
  //
  // // Getting the integration factors
  //
  // double integrationFactor = analysisModel.getIntegrationFactor(null, cN,
  // degeneration.getGeometricProperties());
  // double weight = degeneration.getRepresentation().getWeight();
  // double jac =
  // analysisModel.getJacobianTransformation(sonElement.getShape().getOriginalShape().getDerivedShapeFunction(naturalCoordsSon,
  // sonElement.getLocalCartesianNodalCoordsMatrix()),
  // sonElement.getLocalCartesianNodalCoordsMatrix());
  // // if (element.isRedefined()) {
  // // jac = 1.0;
  // // }
  // double coeff = element.getElmCoefficient();
  //
  // tempEnergyNormError = tempEnergyNormError * weight * jac *
  // integrationFactor * coeff;
  // tempSolutionNorm = tempSolutionNorm * weight * jac * integrationFactor *
  // coeff;
  //
  // energyError += tempEnergyNormError;
  //
  // solutionNorm += tempSolutionNorm;
  //
  // }
  //
  // }
  //
  // // Estimated error:
  // energyError = Math.sqrt(energyError);
  //
  // element.setElementValues(GFemElement.ERROR_ZZBD, energyError);
  //
  // element.setEstimatedErrorZZBD(energyError);
  //
  // // Used in the post processor:
  //
  // DoublePointValues aux = new DoublePointValues();
  //
  // aux.addDoublePointValue(0, energyError);
  //
  // for (ElementNode n : element.getIncidence()) {
  // n.setElementNodeValues(ElementNode.ERROR_ENERGY_NORM, aux);
  // }
  //
  // // System.out.println("Elemento:" +element.getLabel() + " erro = " +
  // // energyNormError);
  //
  // norms[0] = energyError;
  //
  // // Solution norm:
  //
  // solutionNorm = Math.sqrt(solutionNorm);
  // element.setElementValues(GFemElement.APROX_SOLUTION_ENERGY_NORM,
  // solutionNorm);
  // norms[1] = solutionNorm;
  //
  // return norms;
  // }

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

  /**
   * Returns the estimated error in energy norm of the element.
   * 
   * @author Gabriela Fonseca
   */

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

    if (this.isDualProblem()) {
      element.setElementValues(GFemElement.DUAL_ERROR_ZZBD, energyError);
    } else {
      element.setElementValues(GFemElement.ERROR_ZZBD, energyError);
    }

    // element.setEstimatedErrorZZBD(energyError);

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

    // System.out.println("Elemento:" +element.getLabel() + " erro = " +
    // energyNormError);

    norms[0] = energyError;

    // Solution norm:

    solutionNorm = Math.sqrt(solutionNorm);
    element.setElementValues(GFemElement.APROX_SOLUTION_ENERGY_NORM, solutionNorm);
    norms[1] = solutionNorm;

    return norms;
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
   * This method returns the xact global error for the aysmptotic problem of
   * Lins et al. (2019).
   * 
   * @author Gabriela Fonseca
   * @throws Exception
   */
  public double getExactEnergyNormError(ArrayList<Element> elemList) throws Exception {

    double globalError = 0.0;

    // Calculating the error in each element:
    for (Element element : elemList) {

      double e = (double) ((GFemElement) element).getElementValues(GFemElement.EXACT_ERROR);

      // Printing the error in each element:
      // System.out.println(" Exact Error in element " + element.getLabel() +
      // " = " + e);

      double e2 = Math.pow(e, 2.0);

      // Adding the contribution of each element
      globalError += e2;

    }

    double globalErrorNorm = Math.sqrt(globalError);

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
   * Returns the estimated error in energy norm of the element.
   * 
   * @author Gabriela Fonseca
   */
  public double getElementRecovSolutionError(GFemElement element) throws Exception {

    double recovSolutionError = 0.0;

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

        // 2) Getting the recovered stresses:
        IVector recoveredStresses = this.getRecoveredStressesAtGaussPoint(element, naturalCoordsFather, cartesianCoords);
        IVector exactStresses = null;

        // Calculating the recovered stresses error:

        int mode = ((GFemElement) element).getMode();

        if (mode == 1) {
          exactStresses = this.getAsymptoticSolutionMode1(naturalCoordsFather, element);
        } else if (mode == 2) {
          exactStresses = this.getAsymptoticSolutionMode2(naturalCoordsFather, element);
        } else if (mode == 3) {
          exactStresses = this.getAsymptoticSolutionMixedMode(naturalCoordsFather, element);
        }

        // 3) Subtracting Sigma - Sigma*

        IVector diff2 = exactStresses.sub2(recoveredStresses);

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

        double tempRecovError = 0.0;
        // Recovered stresses error:
        IVector cxDiff2 = C.mul(diff2);

        tempRecovError = IVector.mul(diff2, cxDiff2);

        // Getting the integration factors

        double integrationFactor = analysisModel.getIntegrationFactor(null, cN, degeneration.getGeometricProperties());
        double weight = degeneration.getRepresentation().getWeight();
        double jac = analysisModel.getJacobianTransformation(sonElement.getShape().getOriginalShape().getDerivedShapeFunction(naturalCoordsSon, sonElement.getLocalCartesianNodalCoordsMatrix()),
            sonElement.getLocalCartesianNodalCoordsMatrix());
        // if (element.isRedefined()) {
        // jac = 1.0;
        // }
        double coeff = element.getElmCoefficient();

        tempRecovError = tempRecovError * weight * jac * integrationFactor * coeff;

        recovSolutionError += tempRecovError;

      }

    }

    // Recovered stresses error:
    double recovError = Math.sqrt(recovSolutionError);

    // element.setElementValues(GFemElement.ERROR_ZZBD, energyNormError);

    // Used in the post processor:

    DoublePointValues aux2 = new DoublePointValues();

    aux2.addDoublePointValue(0, recovError);

    for (ElementNode n : element.getIncidence()) {
      n.setElementNodeValues(ElementNode.RECOV_ERROR, aux2);
    }

    return recovError;
  }

  /**
   * Exact global error for the aysmptotic problem of Lins et al. (2019).
   * 
   * @author Gabriela Fonseca
   * @throws Exception
   */
  public double getGlobalRecovSolutionError() throws Exception {

    double globalError = 0.0;

    // Calculating the error in each element:
    for (Element element : this.getModel().getElementsList()) {

      double e = this.getElementRecovSolutionError((GFemElement) element);

      // Printing the error in each element:
      // System.out.println(" Exact Error in element " + element.getLabel() +
      // " = " + e);

      double e2 = Math.pow(e, 2.0);

      // Adding the contribution of each element
      globalError += e2;

    }

    double globalErrorNorm = Math.sqrt(globalError);

    return globalErrorNorm;
  }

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

    // Assembling the Cauchy tensor
    IMatrix stressTensor = new IMatrix(2, 2);
    stressTensor.setElement(0, 0, sigma_xx_1);
    stressTensor.setElement(1, 1, sigma_yy_1);
    stressTensor.setElement(0, 1, sigma_xy_1);
    stressTensor.setElement(1, 0, sigma_xy_1);

    // Axes rotation: back to the global coordinate system: sig(global) =
    // R^T*sig(local)*R

    NewLefmCrackGrowthByGfem crack = this.model.getDiscontinuitiesNewLefmCrack().get(this.model.getDiscontinuitiesNewLefmCrack().size() - 1);

    double theta0 = crack.getLastTheta0();
    double c = Math.cos(theta0);
    double s = Math.sin(theta0);

    IMatrix rotationMatrix = new IMatrix(2, 2);
    rotationMatrix.setElement(0, 0, c);
    rotationMatrix.setElement(0, 1, s);
    rotationMatrix.setElement(1, 0, -s);
    rotationMatrix.setElement(1, 1, c);

    IMatrix rotationMatrixT = rotationMatrix.transpose3();

    IMatrix aux = new IMatrix(2, 2);
    aux.mul(rotationMatrixT, stressTensor);
    IMatrix stressTensorGlobal = new IMatrix(2, 2);
    stressTensorGlobal.mul(aux, rotationMatrix);

    IVector exactStresses = new IVector(3);

    exactStresses.setElement(0, stressTensorGlobal.getElement(0, 0));
    exactStresses.setElement(1, stressTensorGlobal.getElement(1, 1));
    exactStresses.setElement(2, stressTensorGlobal.getElement(0, 1));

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

    // Assembling the Cauchy tensor
    IMatrix stressTensor = new IMatrix(2, 2);
    stressTensor.setElement(0, 0, sigma_xx_2);
    stressTensor.setElement(1, 1, sigma_yy_2);
    stressTensor.setElement(0, 1, sigma_xy_2);
    stressTensor.setElement(1, 0, sigma_xy_2);

    // Axes rotation: back to the global coordinate system: sig(global) =
    // R^T*sig(local)*R

    NewLefmCrackGrowthByGfem crack = this.model.getDiscontinuitiesNewLefmCrack().get(this.model.getDiscontinuitiesNewLefmCrack().size() - 1);

    double theta0 = crack.getLastTheta0();
    double c = Math.cos(theta0);
    double s = Math.sin(theta0);

    IMatrix rotationMatrix = new IMatrix(2, 2);
    rotationMatrix.setElement(0, 0, c);
    rotationMatrix.setElement(0, 1, s);
    rotationMatrix.setElement(1, 0, -s);
    rotationMatrix.setElement(1, 1, c);

    IMatrix rotationMatrixT = rotationMatrix.transpose3();

    IMatrix aux = new IMatrix(2, 2);
    aux.mul(rotationMatrixT, stressTensor);
    IMatrix stressTensorGlobal = new IMatrix(2, 2);
    stressTensorGlobal.mul(aux, rotationMatrix);

    IVector exactStresses = new IVector(3);

    exactStresses.setElement(0, stressTensorGlobal.getElement(0, 0));
    exactStresses.setElement(1, stressTensorGlobal.getElement(1, 1));
    exactStresses.setElement(2, stressTensorGlobal.getElement(0, 1));

    return exactStresses;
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
        errorNorm = (double) ((GFemElement) element).getElementValues(GFemElement.ERROR_ZZBD);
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
   * Returns the energy norm of the approximated solution.
   * 
   * @author Gabriela Fonseca
   */
  public double getGlobalAproxSolutionEnergyNorm() throws Exception {

    double globalEnergyNorm = 0.0;

    // Calculating the error in each element:
    for (Element element : this.getModel().getElementsList()) {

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

  /**
   * Returns the energy norm of the approximated solution.
   * 
   * @author Gabriela Fonseca
   */
  public double getGlobalExactSolutionEnergyNorm() throws Exception {

    double globalEnergyNorm = 0.0;

    // Calculating the error in each element:
    for (Element element : this.getModel().getElementsList()) {

      double e = this.getElementExactSolutionEnergyNorm((GFemElement) element);

      double e2 = Math.pow(e, 2.0);

      // Adding the contribution of each element
      globalEnergyNorm += e2;

    }

    // Error norm:
    double globalErrorNorm = Math.sqrt(globalEnergyNorm);

    return globalErrorNorm;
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
   * Returns the exact strain energy of this model.
   * 
   * @author Gabriela Fonseca
   * @return
   */
  public double getExactStrainEnergy() {

    double strainEnergy = 0.0;

    for (int i = 0; i < this.getModel().getElementsList().size(); i++) {

      Element element = this.getModel().getElementsList().get(i);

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
            exactStresses = this.getAsymptoticSolutionMode1(naturalCoordsFather, (GFemElement) element);
          } else if (mode == 2) {
            exactStresses = this.getAsymptoticSolutionMode2(naturalCoordsFather, (GFemElement) element);
          } else if (mode == 3) {
            exactStresses = this.getAsymptoticSolutionMixedMode(naturalCoordsFather, (GFemElement) element);
          }

          // 3) Getting the C matrix (Compliance matrix: {strain} = [C]
          // {Stress})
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

          double strainEnergy_temp = IVector.mul(exactStresses, cxStresses);

          // Getting the integration factors

          double integrationFactor = analysisModel.getIntegrationFactor(null, cN, degeneration.getGeometricProperties());
          double weight = degeneration.getRepresentation().getWeight();
          double jac = analysisModel.getJacobianTransformation(sonElement.getShape().getOriginalShape().getDerivedShapeFunction(naturalCoordsSon, sonElement.getLocalCartesianNodalCoordsMatrix()),
              sonElement.getLocalCartesianNodalCoordsMatrix());
          // if (element.isRedefined()) {
          // jac = 1.0;
          // }
          double coeff = element.getElmCoefficient();

          double strainEnergy_temp2 = 0.5 * strainEnergy_temp * weight * jac * integrationFactor * coeff;

          strainEnergy += strainEnergy_temp2;

        }

      }
    }

    return strainEnergy;
  }

  public double getAproximatedStrainEnergy() {
    // C�lculo igual ao da norma: sigmaCsigma
    double globalEnergyNorm = 0.0;

    // Calculating the error in each element:
    for (Element element : this.getModel().getElementsList()) {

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
          ;
          try {
            // if (this.getModel().isDualProblem() &&
            // this.enrichedGlobalProblem) {
            // stresses =
            // sonElement.getPointDualInternalVariablesDualEnriched(naturalCoordsSon);
            // } else {

            stresses = sonElement.getPointDualInternalVariables(naturalCoordsSon);
            // }
          } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
          }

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

          tempEnergyNorm = 0.5 * tempEnergyNorm * weight * jac * integrationFactor * coeff;

          globalEnergyNorm += tempEnergyNorm;

        }

      }

    }

    // Error norm:

    return globalEnergyNorm;

    // // c�lculo Thaianne
    // double strainEnergy2 = 0.0;
    // IMatrix originalDerivedShapeFunction = new IMatrix();
    // for (int i = 0; i < this.getModel().getElementsList().size(); i++) {
    // Element aux = this.getModel().getElementsList().get(i);
    // ListIterator<Degeneration> gns = aux.getDegenerations().listIterator();
    // GFemAnalysisModel analysisModel = (GFemAnalysisModel)
    // aux.getAnalysisModel();
    // IMatrix cartesianNodalCoordsMatrix =
    // aux.getLocalCartesianNodalCoordsMatrix();
    // EnrichedShape shape = (EnrichedShape) aux.getShape();
    // double strainEnergyElement = 0;
    // while (gns.hasNext()) {
    // Degeneration degeneration = gns.next();
    // double[] naturalCoords =
    // degeneration.getRepresentation().getNaturalcoords().toDouble();
    // originalDerivedShapeFunction =
    // shape.getOriginalShape().getDerivedShapeFunction(naturalCoords,
    // cartesianNodalCoordsMatrix);
    // double integrationFactor = analysisModel.getIntegrationFactor(null,
    // cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
    // double weight = degeneration.getRepresentation().getWeight();
    // double jac =
    // analysisModel.getJacobianTransformation(originalDerivedShapeFunction,
    // cartesianNodalCoordsMatrix);
    // double coeff = aux.getElmCoefficient();
    // IVector stresses = null;
    // try {
    // stresses = aux.getPointDualInternalVariables(naturalCoords);
    // } catch (Exception e) {
    // // TODO Auto-generated catch block
    // e.printStackTrace();
    // }
    // IVector strains = aux.getPointInternalVariables(naturalCoords);
    // double u = stresses.getElement(0) * strains.getElement(0) +
    // stresses.getElement(1) * strains.getElement(1) + stresses.getElement(2) *
    // strains.getElement(2);
    // u = u * 0.5 * jac * weight * coeff * integrationFactor;
    // strainEnergy2 += u;
    // strainEnergyElement += u;
    // }
    // // System.out.println(strainEnergyElement);
    // }
    // //// System.out.println("Strain Energy new = " + strainEnergy2);
    //
    // return strainEnergy2;
  }

  public double getAproximatedStrainEnergy(ArrayList<Element> elemList) {
    // C�lculo igual ao da norma: sigmaCsigma
    double globalEnergyNorm = 0.0;

    // Calculating the error in each element:
    for (Element element : elemList) {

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
          try {
            // if (this.getModel().isDualProblem() &&
            // this.enrichedGlobalProblem) {
            // stresses =
            // sonElement.getPointDualInternalVariablesDualEnriched(naturalCoordsSon);
            // } else {

            stresses = sonElement.getPointDualInternalVariables(naturalCoordsSon);
            // }
          } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
          }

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

          tempEnergyNorm = 0.5 * tempEnergyNorm * weight * jac * integrationFactor * coeff;

          globalEnergyNorm += tempEnergyNorm;

        }

      }

    }

    return globalEnergyNorm;

  }

  /**
   * Assembles the global Ad matrices of the ZZ-BD error estimator. The .See
   * "Efficient and Accurate Stress Recovery Procedure and A-Posteriori Error
   * Estimator for the Stable Generalized/Extended Finite Element Method", by
   * Lins et al. (2019)
   * 
   * @author Gabriela Fonseca
   */
  public void assembleAd() throws Exception {

    // One Ad matrix for each stress component:
    IMatrix aD_xx = new SparseMatrix(this.getApError(), this.getAiError());
    IMatrix aD_yy = new SparseMatrix(this.getApError(), this.getAiError());
    IMatrix aD_xy = new SparseMatrix(this.getApError(), this.getAiError());

    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();

    while (nodes.hasNext()) { // Loop over the nodes

      Node node = nodes.next();

      int dofsError = node.getNumberOfDegreesOfFreedomErrorZZBD();

      // The blocks of Ad, computed for the current node, for the 3 stress
      // components:
      ArrayList<IMatrix> nodeAdList = this.getAd(node);

      // Getting Ad for each stress component:
      IMatrix nodeAd_xx = nodeAdList.get(0);
      IMatrix nodeAd_yy = nodeAdList.get(1);
      IMatrix nodeAd_xy = nodeAdList.get(2);

      PointValues equations = node.getNodeValues(Node.EQUATIONS_ERROR);

      // Adding node's Ad matrix to model's Ad matrix
      for (int i = 0; i < dofsError; i++) {
        for (int j = 0; j < dofsError; j++) {

          int a = equations.getIntPointValue(i);
          int b = equations.getIntPointValue(j);

          aD_xx.setElement(a - 1, b - 1, aD_xx.getElement(a - 1, b - 1) + nodeAd_xx.getElement(i, j));
          aD_yy.setElement(a - 1, b - 1, aD_yy.getElement(a - 1, b - 1) + nodeAd_yy.getElement(i, j));
          aD_xy.setElement(a - 1, b - 1, aD_xy.getElement(a - 1, b - 1) + nodeAd_xy.getElement(i, j));

        }
      }
    }
    this.setaD_xx(aD_xx);
    this.setaD_yy(aD_yy);
    this.setaD_xy(aD_xy);

  }

  public void assembleAd2() throws Exception {

    // One Ad matrix for each stress component:
    IMatrix aD_xx = new IMatrix(this.getSizeOfXerror(), this.getSizeOfXerror());
    IMatrix aD_yy = new IMatrix(this.getSizeOfXerror(), this.getSizeOfXerror());
    IMatrix aD_xy = new IMatrix(this.getSizeOfXerror(), this.getSizeOfXerror());

    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();

    while (nodes.hasNext()) { // Loop over the nodes

      Node node = nodes.next();

      int dofsError = node.getNumberOfDegreesOfFreedomErrorZZBD();

      // The blocks of Ad, computed for the current node, for the 3 stress
      // components:
      ArrayList<IMatrix> nodeAdList = this.getAd(node);

      // Getting Ad for each stress component:
      IMatrix nodeAd_xx = nodeAdList.get(0);
      IMatrix nodeAd_yy = nodeAdList.get(1);
      IMatrix nodeAd_xy = nodeAdList.get(2);

      PointValues equations = node.getNodeValues(Node.EQUATIONS_ERROR);

      // Adding node's Ad matrix to model's Ad matrix
      for (int i = 0; i < dofsError; i++) {
        for (int j = 0; j < dofsError; j++) {

          int a = equations.getIntPointValue(i);
          int b = equations.getIntPointValue(j);

          aD_xx.setElement(a - 1, b - 1, aD_xx.getElement(a - 1, b - 1) + nodeAd_xx.getElement(i, j));
          aD_yy.setElement(a - 1, b - 1, aD_yy.getElement(a - 1, b - 1) + nodeAd_yy.getElement(i, j));
          aD_xy.setElement(a - 1, b - 1, aD_xy.getElement(a - 1, b - 1) + nodeAd_xy.getElement(i, j));

        }
      }
    }
    this.setaD_xx(aD_xx);
    this.setaD_yy(aD_yy);
    this.setaD_xy(aD_xy);

  }

  /**
   * Assembles the global Fd vector of the ZZ-BD error estimator. See "Efficient
   * and Accurate Stress Recovery Procedure and A-Posteriori Error Estimator for
   * the Stable Generalized/Extended Finite Element Method", by Lins et al.
   * (2019)
   * 
   * @author Gabriela Fonseca
   */
  public void assembleFd() throws Exception {

    // One Fd vector for each stress component:
    IVector fD_xx = new IVector(this.getSizeOfXerror());
    IVector fD_yy = new IVector(this.getSizeOfXerror());
    IVector fD_xy = new IVector(this.getSizeOfXerror());

    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();

    while (nodes.hasNext()) { // Loop over the nodes

      Node node = nodes.next();

      int dofsError = node.getNumberOfDegreesOfFreedomErrorZZBD();

      // The blocks of Fd, computed for the current node, for the 3 stress
      // components:
      ArrayList<IVector> nodeFdList = this.getFd(node);

      // Getting Fd for each stress component:
      IVector nodeFd_xx = nodeFdList.get(0);
      IVector nodeFd_yy = nodeFdList.get(1);
      IVector nodeFd_xy = nodeFdList.get(2);

      PointValues equations = node.getNodeValues(Node.EQUATIONS_ERROR);

      // Adding node' Fd matrix to model's Fd matrix
      for (int j = 0; j < dofsError; j++) {

        int a = equations.getIntPointValue(j);

        fD_xx.setElement(a - 1, fD_xx.getElement(a - 1) + nodeFd_xx.getElement(j));
        fD_yy.setElement(a - 1, fD_yy.getElement(a - 1) + nodeFd_yy.getElement(j));
        fD_xy.setElement(a - 1, fD_xy.getElement(a - 1) + nodeFd_xy.getElement(j));

      }
    }
    this.setFd_xx(fD_xx);
    this.setFd_yy(fD_yy);
    this.setFd_xy(fD_xy);

  }

  /**
   * Assembles the global Ad matrices of the ZZ-BD error estimator. The .See
   * "Efficient and Accurate Stress Recovery Procedure and A-Posteriori Error
   * Estimator for the Stable Generalized/Extended Finite Element Method", by
   * Lins et al. (2019)
   * 
   * @author Gabriela Fonseca
   */
  public void assembleAdFd() throws Exception {

    // One Ad matrix for each stress component:
    IMatrix aD_xx = new SparseMatrix(this.getApError(), this.getAiError());
    IMatrix aD_yy = new SparseMatrix(this.getApError(), this.getAiError());
    IMatrix aD_xy = new SparseMatrix(this.getApError(), this.getAiError());

    IVector fD_xx = new IVector(this.getSizeOfXerror());
    IVector fD_yy = new IVector(this.getSizeOfXerror());
    IVector fD_xy = new IVector(this.getSizeOfXerror());

    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();

    while (nodes.hasNext()) { // Loop over the nodes

      Node node = nodes.next();

      int dofsError = node.getNumberOfDegreesOfFreedomErrorZZBD();

      this.getAdFd(node);

      // The blocks of Ad, computed for the current node, for the 3 stress
      // components:
      ArrayList<IMatrix> nodeAdList = node.getAdList();

      // Getting Ad for each stress component:
      IMatrix nodeAd_xx = nodeAdList.get(0);
      IMatrix nodeAd_yy = nodeAdList.get(1);
      IMatrix nodeAd_xy = nodeAdList.get(2);

      // Getting Fd for each stress component:

      ArrayList<IVector> nodeFdList = node.getFdList();

      IVector nodeFd_xx = nodeFdList.get(0);
      IVector nodeFd_yy = nodeFdList.get(1);
      IVector nodeFd_xy = nodeFdList.get(2);

      PointValues equations = node.getNodeValues(Node.EQUATIONS_ERROR);

      // Adding node's Ad matrix to model's Ad matrix
      for (int i = 0; i < dofsError; i++) {
        for (int j = 0; j < dofsError; j++) {

          int a = equations.getIntPointValue(i);
          int b = equations.getIntPointValue(j);

          aD_xx.setElement(a - 1, b - 1, aD_xx.getElement(a - 1, b - 1) + nodeAd_xx.getElement(i, j));
          aD_yy.setElement(a - 1, b - 1, aD_yy.getElement(a - 1, b - 1) + nodeAd_yy.getElement(i, j));
          aD_xy.setElement(a - 1, b - 1, aD_xy.getElement(a - 1, b - 1) + nodeAd_xy.getElement(i, j));

          if (i == 0) {
            fD_xx.setElement(b - 1, fD_xx.getElement(b - 1) + nodeFd_xx.getElement(j));
            fD_yy.setElement(b - 1, fD_yy.getElement(b - 1) + nodeFd_yy.getElement(j));
            fD_xy.setElement(b - 1, fD_xy.getElement(b - 1) + nodeFd_xy.getElement(j));
          }

        }

      }
    }
    this.setaD_xx(aD_xx);
    this.setaD_yy(aD_yy);
    this.setaD_xy(aD_xy);

    this.setFd_xx(fD_xx);
    this.setFd_yy(fD_yy);
    this.setFd_xy(fD_xy);

  }

  /**
   * Returns the contributions of the node to the Ad matrices.
   * 
   * @author Gabriela Fonseca
   * @return ArrayList<IMatrix> that contains the contributions of this node to
   *         the Ad matrices considering d=1, d=2 and d=3, respectively.
   */
  public ArrayList<IMatrix> getAd(Node node) {

    ArrayList<IMatrix> aDList = new ArrayList<IMatrix>(3);

    int numberOfDOFsError = node.getNumberOfDegreesOfFreedomErrorZZBD();

    // 3 matrices will be defined:
    IMatrix finalBlockAd_xx = new IMatrix(numberOfDOFsError, numberOfDOFsError);
    IMatrix finalBlockAd_yy = new IMatrix(numberOfDOFsError, numberOfDOFsError);
    IMatrix finalBlockAd_xy = new IMatrix(numberOfDOFsError, numberOfDOFsError);

    // The cloud of the current node
    ArrayList<Element> cloud = this.getNodeCloud(node);

    for (Element cloudElement : cloud) { // integration over the cloud

      // Getting the local elements (for the 3rd step of global-local
      // analysis)

      ListIterator<GFemElement> le = ((ArrayList<GFemElement>) cloudElement.getElementValues("LOCAL_ELEMENTS")).listIterator();
      while (le.hasNext()) {

        GFemElement localCloudElement = le.next();

        ListIterator<Degeneration> gns = localCloudElement.getDegenerations().listIterator();

        while (gns.hasNext()) { // Loop over the integration points

          IMatrix auxAd_xx = new IMatrix(numberOfDOFsError, numberOfDOFsError);
          IMatrix auxAd_yy = new IMatrix(numberOfDOFsError, numberOfDOFsError);
          IMatrix auxAd_xy = new IMatrix(numberOfDOFsError, numberOfDOFsError);

          Degeneration degeneration = gns.next();

          // Natural coordinates in localCloudElement (son):
          double[] naturalCoordsSon = degeneration.getRepresentation().getNaturalcoords().toDouble();

          // Cartesian coordinates:
          IVector cartesianCoords = localCloudElement.getCartesianPointCoords(naturalCoordsSon);

          // Natural coordinates in cloudElement (father):
          double[] naturalCoordsFather = cloudElement.getNaturalCoords(new IPoint3d(cartesianCoords.getElement(0), cartesianCoords.getElement(1), cartesianCoords.getElement(2))).getCoords();

          // Shape Functions (PU) of cloudElement
          IVector shapePU = cloudElement.getShape().getOriginalShape().getShapeFunction(naturalCoordsFather, cloudElement.getCartesianNodalCoordsMatrix()); // cN
          // is
          // not
          // used

          // Position of Node "node" in the incidence of "cloudElement":
          int positionInCloudElement = ((GFemElement) cloudElement).getIncidencePosition(node);

          // PU of the current node in the current gauss point:
          double pU = shapePU.getElement(positionInCloudElement);

          // Initializing the enrichment functions:

          ArrayList<EnrichmentType> enrichmentArray = node.getArrayNodeValues(Node.ENRICHMENT_ERROR);

          ArrayList<Double> enrichment_xx = new ArrayList<Double>();
          ArrayList<Double> enrichment_yy = new ArrayList<Double>();
          ArrayList<Double> enrichment_xy = new ArrayList<Double>();

          double g0 = 1.0;
          enrichment_xx.add(g0);
          enrichment_yy.add(g0);
          enrichment_xy.add(g0);

          if (enrichmentArray != null) {
            for (EnrichmentType enrich : enrichmentArray) {

              // Evaluating the branch functions at the integration point:

              if (enrich instanceof BranchFunctionsEnrichment) {

                IVector gModeI = new IVector(3);

                IVector gModeII = new IVector(3);

                int mode = ((GFemModel) this.getModel()).getDiscontinuitiesNewLefmCrack().get(0).getFractureMode();

                if (mode == 1) {
                  gModeI = ((BranchFunctionsEnrichment) enrich).getG1(cartesianCoords, node);
                  enrichment_xx.add(gModeI.getElement(0));
                  enrichment_yy.add(gModeI.getElement(1));
                  enrichment_xy.add(gModeI.getElement(2));

                } else if (mode == 2) {
                  gModeII = ((BranchFunctionsEnrichment) enrich).getG2(cartesianCoords, node);

                  enrichment_xx.add(gModeII.getElement(0));
                  enrichment_yy.add(gModeII.getElement(1));
                  enrichment_xy.add(gModeII.getElement(2));

                } else if (mode == 3) {
                  gModeI = ((BranchFunctionsEnrichment) enrich).getG1(cartesianCoords, node);
                  gModeII = ((BranchFunctionsEnrichment) enrich).getG2(cartesianCoords, node);

                  enrichment_xx.add(gModeI.getElement(0));
                  enrichment_xx.add(gModeII.getElement(0));

                  enrichment_yy.add(gModeI.getElement(1));
                  enrichment_yy.add(gModeII.getElement(1));

                  enrichment_xy.add(gModeI.getElement(2));
                  enrichment_xy.add(gModeII.getElement(2));

                }

                // Evaluating the polynomial functions at the integration point:
              } else if (enrich instanceof PolynomialEnrichment) {

                ArrayList<Double> polynomialMultipliers = this.getPolynomialEnrichmentMultipliers(cartesianCoords, node, enrich);

                for (Double polyMult : polynomialMultipliers) {
                  enrichment_xx.add(polyMult);
                  enrichment_yy.add(polyMult);
                  enrichment_xy.add(polyMult);
                }

              } else if (enrich instanceof DiscontinuousEnrichment) {

                ArrayList<Double> multipliers = ((DiscontinuousEnrichment) enrich).getEnrichmentMultipliers(cartesianCoords, node, cloudElement).get(0);

                for (Double mult : multipliers) {
                  enrichment_xx.add(mult);
                  enrichment_yy.add(mult);
                  enrichment_xy.add(mult);
                }

              }
            }
          }
          // Same size:
          int size = enrichment_xx.size();

          // Positioning in Ad:
          for (int n = 0; n < size; n++) {
            for (int m = 0; m < size; m++) {

              double a_xx = pU * enrichment_xx.get(n) * enrichment_xx.get(m);
              double a_yy = pU * enrichment_yy.get(n) * enrichment_yy.get(m);
              double a_xy = pU * enrichment_xy.get(n) * enrichment_xy.get(m);

              // integration considering the localCloudElement:

              double integrationFactor = localCloudElement.getAnalysisModel().getIntegrationFactor(null, localCloudElement.getCartesianNodalCoordsMatrix(), degeneration.getGeometricProperties());
              double weight = degeneration.getRepresentation().getWeight();
              double jac = localCloudElement.getAnalysisModel().getJacobianTransformation(
                  localCloudElement.getShape().getOriginalShape().getDerivedShapeFunction(naturalCoordsSon, localCloudElement.getLocalCartesianNodalCoordsMatrix()),
                  localCloudElement.getLocalCartesianNodalCoordsMatrix());
              // if (localCloudElement.isRedefined()) {
              // jac = 1.0;
              // }
              double coeff = localCloudElement.getElmCoefficient();

              a_xx = a_xx * weight * jac * integrationFactor * coeff;
              a_yy = a_yy * weight * jac * integrationFactor * coeff;
              a_xy = a_xy * weight * jac * integrationFactor * coeff;

              auxAd_xx.setElement(n, m, a_xx);
              auxAd_yy.setElement(n, m, a_yy);
              auxAd_xy.setElement(n, m, a_xy);

            }

          }

          finalBlockAd_xx.add(auxAd_xx);
          finalBlockAd_yy.add(auxAd_yy);
          finalBlockAd_xy.add(auxAd_xy);
        }
      }
    }

    aDList.add(finalBlockAd_xx);
    aDList.add(finalBlockAd_yy);
    aDList.add(finalBlockAd_xy);

    aDList.trimToSize();
    return (aDList);
  }

  /**
   * Returns the contributions of the node to the Ad matrices.
   * 
   * @author Gabriela Fonseca
   * @return ArrayList<IMatrix> that contains the contributions of this node to
   *         the Ad matrices considering d=1, d=2 and d=3, respectively.
   * @throws Exception
   */
  public void getAdFd(Node node) throws Exception {

    ArrayList<IMatrix> aDList = new ArrayList<IMatrix>(3);

    ArrayList<IVector> fDList = new ArrayList<IVector>(3);

    int numberOfDOFsError = node.getNumberOfDegreesOfFreedomErrorZZBD();

    // 3 matrices will be calculated:
    IMatrix finalBlockAd_xx = new IMatrix(numberOfDOFsError, numberOfDOFsError);
    IMatrix finalBlockAd_yy = new IMatrix(numberOfDOFsError, numberOfDOFsError);
    IMatrix finalBlockAd_xy = new IMatrix(numberOfDOFsError, numberOfDOFsError);

    IVector finalFdVector_xx = new IVector(numberOfDOFsError);
    IVector finalFdVector_yy = new IVector(numberOfDOFsError);
    IVector finalFdVector_xy = new IVector(numberOfDOFsError);

    // The cloud of the current node
    ArrayList<Element> cloud = this.getNodeCloud(node);

    for (Element cloudElement : cloud) { // integration over the cloud

      // Getting the local elements (for the 3rd step of global-local
      // analysis)

      ListIterator<GFemElement> le = ((ArrayList<GFemElement>) cloudElement.getElementValues("LOCAL_ELEMENTS")).listIterator();
      while (le.hasNext()) {

        GFemElement localCloudElement = le.next();

        ListIterator<Degeneration> gns = localCloudElement.getDegenerations().listIterator();

        while (gns.hasNext()) { // Loop over the integration points

          IMatrix auxAd_xx = new IMatrix(numberOfDOFsError, numberOfDOFsError);
          IMatrix auxAd_yy = new IMatrix(numberOfDOFsError, numberOfDOFsError);
          IMatrix auxAd_xy = new IMatrix(numberOfDOFsError, numberOfDOFsError);

          IVector auxFd_xx = new IVector(numberOfDOFsError);
          IVector auxFd_yy = new IVector(numberOfDOFsError);
          IVector auxFd_xy = new IVector(numberOfDOFsError);

          Degeneration degeneration = gns.next();

          // Natural coordinates in localCloudElement (son):
          double[] naturalCoordsSon = degeneration.getRepresentation().getNaturalcoords().toDouble();

          // Cartesian coordinates:
          IVector cartesianCoords = localCloudElement.getCartesianPointCoords(naturalCoordsSon);

          // Natural coordinates in cloudElement (father):
          double[] naturalCoordsFather = cloudElement.getNaturalCoords(new IPoint3d(cartesianCoords.getElement(0), cartesianCoords.getElement(1), cartesianCoords.getElement(2))).getCoords();

          // Shape Functions (PU) of cloudElement
          IVector shapePU = cloudElement.getShape().getOriginalShape().getShapeFunction(naturalCoordsFather, cloudElement.getCartesianNodalCoordsMatrix()); // cN
          // is
          // not
          // used

          // Position of Node "node" in the incidence of "cloudElement":
          int positionInCloudElement = ((GFemElement) cloudElement).getIncidencePosition(node);

          // PU of the current node in the current gauss point:
          double pU = shapePU.getElement(positionInCloudElement);

          // Stress component at the current gauss point: obtained in
          // localCloudElement (the son)
          IVector stresses = null;
          // if (this.getModel().isDualProblem() && this.enrichedGlobalProblem)
          // {
          // stresses =
          // localCloudElement.getPointDualInternalVariablesDualEnriched(naturalCoordsSon);
          // } else {

          stresses = localCloudElement.getPointDualInternalVariables(naturalCoordsSon);
          // }
          // Initializing the enrichment functions:

          ArrayList<EnrichmentType> enrichmentArray = node.getArrayNodeValues(Node.ENRICHMENT_ERROR);

          ArrayList<Double> enrichment_xx = new ArrayList<Double>();
          ArrayList<Double> enrichment_yy = new ArrayList<Double>();
          ArrayList<Double> enrichment_xy = new ArrayList<Double>();

          double g0 = 1.0;
          enrichment_xx.add(g0);
          enrichment_yy.add(g0);
          enrichment_xy.add(g0);

          if (enrichmentArray != null) {
            for (EnrichmentType enrich : enrichmentArray) {

              // Evaluating the branch functions at the integration point:

              if (enrich instanceof BranchFunctionsEnrichment) {

                IVector gModeI = new IVector(3);

                IVector gModeII = new IVector(3);

                int mode = ((GFemModel) this.getModel()).getDiscontinuitiesNewLefmCrack().get(0).getFractureMode();

                if (mode == 1) {
                  gModeI = ((BranchFunctionsEnrichment) enrich).getG1(cartesianCoords, node);
                  enrichment_xx.add(gModeI.getElement(0));
                  enrichment_yy.add(gModeI.getElement(1));
                  enrichment_xy.add(gModeI.getElement(2));

                } else if (mode == 2) {
                  gModeII = ((BranchFunctionsEnrichment) enrich).getG2(cartesianCoords, node);

                  enrichment_xx.add(gModeII.getElement(0));
                  enrichment_yy.add(gModeII.getElement(1));
                  enrichment_xy.add(gModeII.getElement(2));

                } else if (mode == 3) {
                  gModeI = ((BranchFunctionsEnrichment) enrich).getG1(cartesianCoords, node);
                  gModeII = ((BranchFunctionsEnrichment) enrich).getG2(cartesianCoords, node);

                  enrichment_xx.add(gModeI.getElement(0));
                  enrichment_xx.add(gModeII.getElement(0));

                  enrichment_yy.add(gModeI.getElement(1));
                  enrichment_yy.add(gModeII.getElement(1));

                  enrichment_xy.add(gModeI.getElement(2));
                  enrichment_xy.add(gModeII.getElement(2));

                }

                // Evaluating the polynomial functions at the integration point:
              } else if (enrich instanceof PolynomialEnrichment) {

                ArrayList<Double> polynomialMultipliers = this.getPolynomialEnrichmentMultipliers(cartesianCoords, node, enrich);

                for (Double polyMult : polynomialMultipliers) {
                  enrichment_xx.add(polyMult);
                  enrichment_yy.add(polyMult);
                  enrichment_xy.add(polyMult);
                }

              }
            }
          }
          // Same size:
          int size = enrichment_xx.size();

          // Positioning in Ad:
          for (int n = 0; n < size; n++) {
            for (int m = 0; m < size; m++) {

              double a_xx = pU * enrichment_xx.get(n) * enrichment_xx.get(m);
              double a_yy = pU * enrichment_yy.get(n) * enrichment_yy.get(m);
              double a_xy = pU * enrichment_xy.get(n) * enrichment_xy.get(m);

              // integration considering the localCloudElement:

              double integrationFactor = localCloudElement.getAnalysisModel().getIntegrationFactor(null, localCloudElement.getCartesianNodalCoordsMatrix(), degeneration.getGeometricProperties());
              double weight = degeneration.getRepresentation().getWeight();
              double jac = localCloudElement.getAnalysisModel().getJacobianTransformation(
                  localCloudElement.getShape().getOriginalShape().getDerivedShapeFunction(naturalCoordsSon, localCloudElement.getLocalCartesianNodalCoordsMatrix()),
                  localCloudElement.getLocalCartesianNodalCoordsMatrix());
              // if (localCloudElement.isRedefined()) {
              // jac = 1.0;
              // }
              double coeff = localCloudElement.getElmCoefficient();

              a_xx = a_xx * weight * jac * integrationFactor * coeff;
              a_yy = a_yy * weight * jac * integrationFactor * coeff;
              a_xy = a_xy * weight * jac * integrationFactor * coeff;

              auxAd_xx.setElement(n, m, a_xx);
              auxAd_yy.setElement(n, m, a_yy);
              auxAd_xy.setElement(n, m, a_xy);

              if (n == 0) {
                double f_xx = pU * stresses.getElement(0) * enrichment_xx.get(m);
                double f_yy = pU * stresses.getElement(1) * enrichment_yy.get(m);
                double f_xy = pU * stresses.getElement(2) * enrichment_xy.get(m);

                f_xx = f_xx * weight * jac * integrationFactor * coeff;
                f_yy = f_yy * weight * jac * integrationFactor * coeff;
                f_xy = f_xy * weight * jac * integrationFactor * coeff;

                auxFd_xx.setElement(m, f_xx);
                auxFd_yy.setElement(m, f_yy);
                auxFd_xy.setElement(m, f_xy);

              }

            }

            if (n == 0) {
              finalFdVector_xx.add(auxFd_xx);
              finalFdVector_yy.add(auxFd_yy);
              finalFdVector_xy.add(auxFd_xy);

            }

          }

          finalBlockAd_xx.add(auxAd_xx);
          finalBlockAd_yy.add(auxAd_yy);
          finalBlockAd_xy.add(auxAd_xy);
        }
      }
    }

    aDList.add(finalBlockAd_xx);
    aDList.add(finalBlockAd_yy);
    aDList.add(finalBlockAd_xy);

    fDList.add(finalFdVector_xx);
    fDList.add(finalFdVector_yy);
    fDList.add(finalFdVector_xy);

    node.setAdList(aDList);
    node.setFdList(fDList);

  }

  /**
   * Returns the contributions of the node to the fd vectors.
   * 
   * @author Gabriela Fonseca
   * @throws Exception
   */
  public ArrayList<IVector> getFd(Node node) throws Exception {

    ArrayList<IVector> fDList = new ArrayList<IVector>(3);

    int numberOfDOFsError = node.getNumberOfDegreesOfFreedomErrorZZBD();

    IVector finalFdVector_xx = new IVector(numberOfDOFsError);
    IVector finalFdVector_yy = new IVector(numberOfDOFsError);
    IVector finalFdVector_xy = new IVector(numberOfDOFsError);

    // Auxiliary variables for the block-diagonal matrix

    ArrayList<Element> cloud = this.getNodeCloud(node);

    for (Element cloudElement : cloud) { // integration over the cloud

      // Getting the local elements (for the 3rd step of global-local
      // analysis)

      ListIterator<GFemElement> le = ((ArrayList<GFemElement>) cloudElement.getElementValues("LOCAL_ELEMENTS")).listIterator();
      while (le.hasNext()) {

        GFemElement localCloudElement = le.next();

        ListIterator<Degeneration> gns = localCloudElement.getDegenerations().listIterator();

        while (gns.hasNext()) { // Loop over the integration points

          IVector auxFd_xx = new IVector(numberOfDOFsError);
          IVector auxFd_yy = new IVector(numberOfDOFsError);
          IVector auxFd_xy = new IVector(numberOfDOFsError);

          Degeneration degeneration = gns.next();

          // Natural coordinates in localCloudElement (son):
          double[] naturalCoordsSon = degeneration.getRepresentation().getNaturalcoords().toDouble();

          // Cartesian coordinates:
          IVector cartesianCoords = localCloudElement.getCartesianPointCoords(naturalCoordsSon);

          // Natural coordinates in cloudElement (father):
          double[] naturalCoordsFather = cloudElement.getNaturalCoords(new IPoint3d(cartesianCoords.getElement(0), cartesianCoords.getElement(1), cartesianCoords.getElement(2))).getCoords();

          // Shape Functions (PU) of cloudElement
          IVector shapePU = cloudElement.getShape().getOriginalShape().getShapeFunction(naturalCoordsFather, cloudElement.getCartesianNodalCoordsMatrix()); // cN
          // is
          // not
          // used

          // Position of Node "node" in the incidence of "cloudElement":
          int positionInCloudElement = ((GFemElement) cloudElement).getIncidencePosition(node);

          // PU of the current node in the current gauss point:
          double pU = shapePU.getElement(positionInCloudElement);

          // Stress component at the current gauss point: obtained in
          // localCloudElement (the son)
          IVector stresses = null;
          // if (this.getModel().isDualProblem() && this.enrichedGlobalProblem)
          // {
          // // Aqui eu passo o global dual para ter acesso �s tens�es:
          // stresses =
          // localCloudElement.getPointDualInternalVariablesDualEnriched(naturalCoordsSon);
          // } else {

          stresses = localCloudElement.getPointDualInternalVariables(naturalCoordsSon);
          // }

          // Initializing the enrichment functions:

          ArrayList<EnrichmentType> enrichmentArray = node.getArrayNodeValues(Node.ENRICHMENT_ERROR);

          ArrayList<Double> enrichment_xx = new ArrayList<Double>();
          ArrayList<Double> enrichment_yy = new ArrayList<Double>();
          ArrayList<Double> enrichment_xy = new ArrayList<Double>();

          double g0 = 1.0;
          enrichment_xx.add(g0);
          enrichment_yy.add(g0);
          enrichment_xy.add(g0);

          if (enrichmentArray != null) {
            for (EnrichmentType enrich : enrichmentArray) {

              // Evaluating the branch functions at the integration point:

              if (enrich instanceof BranchFunctionsEnrichment) {

                IVector gModeI = new IVector(3);

                IVector gModeII = new IVector(3);

                int mode = ((GFemModel) this.getModel()).getDiscontinuitiesNewLefmCrack().get(0).getFractureMode();

                if (mode == 1) {
                  gModeI = ((BranchFunctionsEnrichment) enrich).getG1(cartesianCoords, node);
                  enrichment_xx.add(gModeI.getElement(0));
                  enrichment_yy.add(gModeI.getElement(1));
                  enrichment_xy.add(gModeI.getElement(2));

                } else if (mode == 2) {
                  gModeII = ((BranchFunctionsEnrichment) enrich).getG2(cartesianCoords, node);

                  enrichment_xx.add(gModeII.getElement(0));
                  enrichment_yy.add(gModeII.getElement(1));
                  enrichment_xy.add(gModeII.getElement(2));

                } else if (mode == 3) {
                  gModeI = ((BranchFunctionsEnrichment) enrich).getG1(cartesianCoords, node);
                  gModeII = ((BranchFunctionsEnrichment) enrich).getG2(cartesianCoords, node);

                  enrichment_xx.add(gModeI.getElement(0));
                  enrichment_xx.add(gModeII.getElement(0));

                  enrichment_yy.add(gModeI.getElement(1));
                  enrichment_yy.add(gModeII.getElement(1));

                  enrichment_xy.add(gModeI.getElement(2));
                  enrichment_xy.add(gModeII.getElement(2));

                }

                // Evaluating the polynomial functions at the integration point:
              } else if (enrich instanceof PolynomialEnrichment) {

                ArrayList<Double> polynomialMultipliers = this.getPolynomialEnrichmentMultipliers(cartesianCoords, node, enrich);

                for (Double polyMult : polynomialMultipliers) {
                  enrichment_xx.add(polyMult);
                  enrichment_yy.add(polyMult);
                  enrichment_xy.add(polyMult);
                }

              } else if (enrich instanceof DiscontinuousEnrichment) {

                ArrayList<Double> multipliers = ((DiscontinuousEnrichment) enrich).getEnrichmentMultipliers(cartesianCoords, node, cloudElement).get(0);

                for (Double mult : multipliers) {
                  enrichment_xx.add(mult);
                  enrichment_yy.add(mult);
                  enrichment_xy.add(mult);
                }

              }
            }
          }
          // Same size:
          int size = enrichment_xx.size();

          // Positioning in Fd:
          for (int m = 0; m < size; m++) {

            double f_xx = pU * stresses.getElement(0) * enrichment_xx.get(m);
            double f_yy = pU * stresses.getElement(1) * enrichment_yy.get(m);
            double f_xy = pU * stresses.getElement(2) * enrichment_xy.get(m);

            double integrationFactor = localCloudElement.getAnalysisModel().getIntegrationFactor(null, localCloudElement.getCartesianNodalCoordsMatrix(), degeneration.getGeometricProperties());
            double weight = degeneration.getRepresentation().getWeight();
            double jac = localCloudElement.getAnalysisModel().getJacobianTransformation(
                localCloudElement.getShape().getOriginalShape().getDerivedShapeFunction(naturalCoordsSon, localCloudElement.getLocalCartesianNodalCoordsMatrix()),
                localCloudElement.getLocalCartesianNodalCoordsMatrix());
            // if (localCloudElement.isRedefined()) {
            // jac = 1.0;
            // }
            double coeff = localCloudElement.getElmCoefficient();

            f_xx = f_xx * weight * jac * integrationFactor * coeff;
            f_yy = f_yy * weight * jac * integrationFactor * coeff;
            f_xy = f_xy * weight * jac * integrationFactor * coeff;

            auxFd_xx.setElement(m, f_xx);
            auxFd_yy.setElement(m, f_yy);
            auxFd_xy.setElement(m, f_xy);

          }

          finalFdVector_xx.add(auxFd_xx);
          finalFdVector_yy.add(auxFd_yy);
          finalFdVector_xy.add(auxFd_xy);
        }
      }
    }

    fDList.add(finalFdVector_xx);
    fDList.add(finalFdVector_yy);
    fDList.add(finalFdVector_xy);

    fDList.trimToSize();
    return (fDList);
  }

  /**
   * Returns the recovered stresses at the gauss point.
   * 
   * @author Gabriela Fonseca
   */
  public IVector getRecoveredStressesAtGaussPoint(GFemElement element, double[] naturalCoordsFather, IVector cartesianCoords) {

    IVector recoveredStresses = new IVector(3);

    // The shape functions of the recovered stress field:
    IVector shapeRecov_xx = this.getShapeFunctionRecoveredStresses(element, naturalCoordsFather, cartesianCoords).get(0);
    IVector shapeRecov_yy = this.getShapeFunctionRecoveredStresses(element, naturalCoordsFather, cartesianCoords).get(1);
    IVector shapeRecov_xy = this.getShapeFunctionRecoveredStresses(element, naturalCoordsFather, cartesianCoords).get(2);

    IVector nodalParameters_xx, nodalParameters_yy, nodalParameters_xy = null;

    if (!this.isDualProblem()) {
      // The nodal parameters of the recovered solution:
      nodalParameters_xx = new IVector(element.getNodalParametersErrorZZBD(1));
      nodalParameters_yy = new IVector(element.getNodalParametersErrorZZBD(2));
      nodalParameters_xy = new IVector(element.getNodalParametersErrorZZBD(3));
    } else {
      nodalParameters_xx = new IVector(element.getNodalParametersErrorZZBDDualElement(1));
      nodalParameters_yy = new IVector(element.getNodalParametersErrorZZBDDualElement(2));
      nodalParameters_xy = new IVector(element.getNodalParametersErrorZZBDDualElement(3));

    }

    // Shape functions x nodal parameters for each stress component:
    double recoveredStress_xx = IVector.mul(shapeRecov_xx, nodalParameters_xx);
    double recoveredStress_yy = IVector.mul(shapeRecov_yy, nodalParameters_yy);
    double recoveredStress_xy = IVector.mul(shapeRecov_xy, nodalParameters_xy);

    // Assembling the vector of the recovered stresses:
    recoveredStresses.setElement(0, recoveredStress_xx);
    recoveredStresses.setElement(1, recoveredStress_yy);
    recoveredStresses.setElement(2, recoveredStress_xy);

    return recoveredStresses;
  }

  /**
   * Returns the shapes functions of the recovered solution, evaluated at the
   * gauss point, following the incidence of the element.
   * 
   * @return ArrayList<IVector> that contains the shape function vectors for
   *         d=1, d=2 and d=3, respectively.
   * @author Gabriela Fonseca
   */
  public ArrayList<IVector> getShapeFunctionRecoveredStresses(GFemElement element, double[] naturalCoordsFather, IVector cartesianCoords) {

    ArrayList<IVector> shapeFunctionsList = new ArrayList<IVector>(3);

    // One shape function vector for each stress component:
    IVector shapeFunctionVector_xx = new IVector(element.getNumberOfDegreesOfFreedomError());
    IVector shapeFunctionVector_yy = new IVector(element.getNumberOfDegreesOfFreedomError());
    IVector shapeFunctionVector_xy = new IVector(element.getNumberOfDegreesOfFreedomError());

    IMatrix cN = element.getLocalCartesianNodalCoordsMatrix();

    // Getting the incidence:
    ArrayList<ElementNode> incidence = element.getIncidence();

    int numberOfNodes = incidence.size();

    double pU = 0.0;

    int aux = 0;

    // The PU of the current element in the current gauss point:
    IVector shapeFunctionAtGaussPoint = element.getShape().getOriginalShape().getShapeFunction(naturalCoordsFather, cN);

    for (int contNode = 0; contNode < numberOfNodes; contNode++) {

      // Current node
      Node node = incidence.get(contNode).getNode();

      // PU of the current node in the current gauss point:
      pU = shapeFunctionAtGaussPoint.getElement(contNode);

      // Initializing the enrichment functions:

      ArrayList<EnrichmentType> enrichmentArray = node.getArrayNodeValues(Node.ENRICHMENT_ERROR);

      ArrayList<Double> enrichment_xx = new ArrayList<Double>();
      ArrayList<Double> enrichment_yy = new ArrayList<Double>();
      ArrayList<Double> enrichment_xy = new ArrayList<Double>();

      double g0 = 1.0;
      enrichment_xx.add(g0);
      enrichment_yy.add(g0);
      enrichment_xy.add(g0);

      if (enrichmentArray != null) {
        for (EnrichmentType enrich : enrichmentArray) {

          // Evaluating the branch functions at the integration point:

          if (enrich instanceof BranchFunctionsEnrichment) {

            IVector gModeI = new IVector(3);

            IVector gModeII = new IVector(3);

            int mode = ((GFemModel) this.getModel()).getDiscontinuitiesNewLefmCrack().get(0).getFractureMode();

            if (mode == 1) {
              gModeI = ((BranchFunctionsEnrichment) enrich).getG1(cartesianCoords, node);
              enrichment_xx.add(gModeI.getElement(0));
              enrichment_yy.add(gModeI.getElement(1));
              enrichment_xy.add(gModeI.getElement(2));

            } else if (mode == 2) {
              gModeII = ((BranchFunctionsEnrichment) enrich).getG2(cartesianCoords, node);

              enrichment_xx.add(gModeII.getElement(0));
              enrichment_yy.add(gModeII.getElement(1));
              enrichment_xy.add(gModeII.getElement(2));

            } else if (mode == 3) {
              gModeI = ((BranchFunctionsEnrichment) enrich).getG1(cartesianCoords, node);
              gModeII = ((BranchFunctionsEnrichment) enrich).getG2(cartesianCoords, node);

              enrichment_xx.add(gModeI.getElement(0));
              enrichment_xx.add(gModeII.getElement(0));

              enrichment_yy.add(gModeI.getElement(1));
              enrichment_yy.add(gModeII.getElement(1));

              enrichment_xy.add(gModeI.getElement(2));
              enrichment_xy.add(gModeII.getElement(2));

            }

            // Evaluating the polynomial functions at the integration point:
          } else if (enrich instanceof PolynomialEnrichment) {

            ArrayList<Double> polynomialMultipliers = this.getPolynomialEnrichmentMultipliers(cartesianCoords, node, enrich);

            for (Double polyMult : polynomialMultipliers) {
              enrichment_xx.add(polyMult);
              enrichment_yy.add(polyMult);
              enrichment_xy.add(polyMult);
            }

          } else if (enrich instanceof DiscontinuousEnrichment) {

            ArrayList<Double> multipliers = ((DiscontinuousEnrichment) enrich).getEnrichmentMultipliers(cartesianCoords, node, element).get(0);

            for (Double mult : multipliers) {
              enrichment_xx.add(mult);
              enrichment_yy.add(mult);
              enrichment_xy.add(mult);
            }

          }
        }
      }
      // Same size:
      int size = enrichment_xx.size();

      // Storing pU*enrichments in the shape function vectors:

      for (int m = 0; m < size; m++) {

        double auxShape_xx = pU * enrichment_xx.get(m);
        double auxShape_yy = pU * enrichment_yy.get(m);
        double auxShape_xy = pU * enrichment_xy.get(m);

        shapeFunctionVector_xx.setElement(aux, auxShape_xx);
        shapeFunctionVector_yy.setElement(aux, auxShape_yy);
        shapeFunctionVector_xy.setElement(aux, auxShape_xy);

        aux++;
      }

    }

    // Adding to the list of vectors:
    shapeFunctionsList.add(shapeFunctionVector_xx);
    shapeFunctionsList.add(shapeFunctionVector_yy);
    shapeFunctionsList.add(shapeFunctionVector_xy);

    return shapeFunctionsList;
  }

  /**
   * This method enriches the recovered solution space with branch functions.
   * 
   * @author Gabriela Fonseca
   */
  public void enrichWithBranchFunctions() {

    // Selecting the nodes to be enriched:
    ArrayList<Node> nodesToBeEnriched = this.selectBranchFunctionsNodes();
    int mode = 0;

    System.out.println("Nodes enriched with branch functions: " + nodesToBeEnriched.size());

    BranchFunctionsEnrichment branchFunctions = new BranchFunctionsEnrichment();
    branchFunctions.setLabel("BranchFunction");

    // if (this.isEnrichedGlobalProblem()) {
    // CrackErrorEstimation crack = this.model.getCrackErrorEstimation().get(0);
    //
    //
    //
    // branchFunctions.setCrackTip(crack.getLastPoint());
    // branchFunctions.setTheta0(crack.getLastTheta0());
    // mode = crack.getFractureMode();
    //
    // }

    // else {

    NewLefmCrackGrowthByGfem crack = this.model.getDiscontinuitiesNewLefmCrack().get(this.model.getDiscontinuitiesNewLefmCrack().size() - 1);
    System.out.println("ZZ-BD: CRACK TIP = " + crack.getLastPoint().getX() + ";  " + crack.getLastPoint().getY());

    branchFunctions.setCrackTip(crack.getLastPoint());
    branchFunctions.setTheta0(crack.getLastTheta0());
    mode = crack.getFractureMode();

    // }

    for (Node node : nodesToBeEnriched) {

      // System.out.println(node.getLabel());

      ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();
      enrich.add(branchFunctions);
      // aqui ele limpa os enriquecimentos anteriores. Tem que ser chamado antes
      // de enrichwithpolynomias
      node.setNodeValues(Node.ENRICHMENT_ERROR, enrich);

      StringPointValues spv = new StringPointValues();
      spv.addPointValue("D0");
      spv.addPointValue("D1");

      if (mode == 3) {
        spv.addPointValue("D2");
      }

      node.setNodeValues(Node.DOF_LABELS_ERROR, spv);

    }
  }

  /**
   * This method enriches the recovered solution space with branch functions.
   * 
   * @author Gabriela Fonseca
   */
  public void enrichWithHeavisideFunctions() {

    // Selecting the nodes to be enriched:
    ArrayList<Node> nodesToBeEnriched = this.selectHeavisideNodes();

    System.out.println("Nodes enriched with heaviside functions: " + nodesToBeEnriched.size());

    DiscontinuousEnrichment heaviside = new DiscontinuousEnrichment();
    heaviside.setLabel("Heaviside");

    NewLefmCrackGrowthByGfem crack = this.model.getDiscontinuitiesNewLefmCrack().get(this.model.getDiscontinuitiesNewLefmCrack().size() - 1);

    heaviside.setDiscontinuity(crack);
    heaviside.setModel(this.getModel());

    // }

    for (Node node : nodesToBeEnriched) {

      // System.out.println(node.getLabel());

      ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();
      enrich.add(heaviside);
      // aqui ele limpa os enriquecimentos anteriores. Tem que ser chamado antes
      // de enrichwithpolynomias
      node.setNodeValues(Node.ENRICHMENT_ERROR, enrich);

      StringPointValues spv = new StringPointValues();
      spv.addPointValue("D0");
      spv.addPointValue("D1");

      node.setNodeValues(Node.DOF_LABELS_ERROR, spv);

    }
  }

  /**
   * This method selects the nodes to be enriched with the branch functions.
   * 
   * @author Gabriela Fonseca
   */
  public ArrayList<Node> selectBranchFunctionsNodes() {

    ArrayList<Node> nodesToBeEnriched = new ArrayList<Node>();

    // pegar nós com GL - Nós com GL - nós já enriquecidos com heaviside
    if (this.isEnrichedGlobalProblem()) {
      ArrayList<Node> nodesWithGL = this.getNodesEnrichedWithGL();
//      ArrayList<Node> nodesWithHeaviside = this.selectHeavisideNodes();
      for (Node n : nodesWithGL) {
//        if (!nodesWithHeaviside.contains(n)) {
          nodesToBeEnriched.add(n);
//        }

      }

    }

    else {

      // Nodes enriched with Heaviside or crack funcions:
//      nodesToBeEnriched = this.getNodesEnrichedWithCrackFunctions();
      nodesToBeEnriched = this.getNodesEnrichedWithCrackAndHeavisideFunctions();

    }
    nodesToBeEnriched.trimToSize();
    return nodesToBeEnriched;
  }

  /**
   * This method selects the nodes to be enriched with the branch functions.
   * 
   * @author Gabriela Fonseca
   */
  public ArrayList<Node> selectHeavisideNodes() {
    ArrayList<Node> nodesToBeEnriched = new ArrayList<Node>();
    nodesToBeEnriched = this.getNodesEnrichedWithHeavisideFunctions();

    nodesToBeEnriched.trimToSize();
    return nodesToBeEnriched;
  }

  /**
   * Returns the node enriched with Heaviside or crack enrichment functions.
   * 
   * @author Gabriela Fonseca
   * @return
   */
  public ArrayList<Node> getNodesEnrichedWithCrackAndHeavisideFunctions() {

    ArrayList<Node> nodesToBeEnriched = new ArrayList<Node>();

    for (Node node : this.model.getNodesList()) {
      int cont = 0;

      ArrayList<EnrichmentType> previousEnrichmentType = (ArrayList<EnrichmentType>) node.getNodeValues().get(Node.ENRICHMENT_TYPE);

      if (!previousEnrichmentType.isEmpty()) {

        for (EnrichmentType enrich : previousEnrichmentType) {

          if (enrich instanceof DiscontinuousEnrichment || enrich instanceof CrackEnrichmentMode1 || enrich instanceof CrackEnrichmentMode2) {
            cont++;
            break;
          }
        }
      }

      if (cont != 0) {
        if (!nodesToBeEnriched.contains(node)) {
          nodesToBeEnriched.add(node);
        }
      }
    }

    return nodesToBeEnriched;
  }

  /**
   * Returns the node enriched with Heaviside or crack enrichment functions.
   * 
   * @author Gabriela Fonseca
   * @return
   */
  public ArrayList<Node> getNodesEnrichedWithCrackFunctions() {

    ArrayList<Node> nodesToBeEnriched = new ArrayList<Node>();

    for (Node node : this.model.getNodesList()) {
      int cont = 0;

      ArrayList<EnrichmentType> previousEnrichmentType = (ArrayList<EnrichmentType>) node.getNodeValues().get(Node.ENRICHMENT_TYPE);

      if (!previousEnrichmentType.isEmpty()) {

        for (EnrichmentType enrich : previousEnrichmentType) {

          if (enrich instanceof CrackEnrichmentMode1 || enrich instanceof CrackEnrichmentMode2) {
            cont++;
            break;
          }
        }
      }

      if (cont != 0) {
        if (!nodesToBeEnriched.contains(node)) {
          nodesToBeEnriched.add(node);
        }
      }
    }

    return nodesToBeEnriched;
  }

  /**
   * Returns the node enriched with Heaviside or crack enrichment functions.
   * 
   * @author Gabriela Fonseca
   * @return
   */
  public ArrayList<Node> getNodesEnrichedWithHeavisideFunctions() {

    ArrayList<Node> nodesToBeEnriched = new ArrayList<Node>();

    for (Node node : this.model.getNodesList()) {
      int cont = 0;

      ArrayList<EnrichmentType> previousEnrichmentType = (ArrayList<EnrichmentType>) node.getNodeValues().get(Node.ENRICHMENT_TYPE);

      if (!previousEnrichmentType.isEmpty()) {

        for (EnrichmentType enrich : previousEnrichmentType) {

          if (enrich instanceof DiscontinuousEnrichment) {
            cont++;
            break;
          }
        }
      }

      if (cont != 0) {
        if (!nodesToBeEnriched.contains(node)) {
          nodesToBeEnriched.add(node);
        }
      }
    }

    return nodesToBeEnriched;
  }

  public ArrayList<Node> getEdgeNodes() {

    ArrayList<Node> nodesToBeEnriched = new ArrayList<Node>();

    for (Node node : this.model.getNodesList()) {

      double checkXSup = 0.5 - node.getX();

      if (Math.abs(node.getY() - 0.5) < 1e-6) {

        if (checkXSup > 0.0 || Math.abs(checkXSup) < 1e-6) {
          if (!nodesToBeEnriched.contains(node)) {
            nodesToBeEnriched.add(node);
          }
        }

      }
    }
    return nodesToBeEnriched;
  }

  /**
   * Returns the nodes to be enriched with branch functions, considering the
   * geometrical enrichment strategy.
   * 
   * @author Gabriela Fonseca
   * @return
   */
  public ArrayList<Node> getGeometricalEnrichmentNodes() {

    ArrayList<Node> nodesToBeEnriched = new ArrayList<Node>();

    NewLefmCrackGrowthByGfem crack = this.model.getDiscontinuitiesNewLefmCrack().get(this.model.getDiscontinuitiesNewLefmCrack().size() - 1);

    // if (crack.isLins2019()) {
    //
    // Element elm = this.model.getElementsList().get(0);
    //
    // double h = elm.getIncidence().get(0).getNode().getY() -
    // elm.getIncidence().get(2).getNode().getY();
    // h = Math.abs(h);
    //
    // double xDir = 0.625;
    // double xEsq = 0.375;
    //
    // double ySup = 0.625;
    // double yInf = 0.375;
    //
    // for (Node node : this.model.getNodesList()) {
    //
    // // SMALL GEOMETRICAL ENRICHMENT
    // double x = node.getX();
    // double y = node.getY();
    //
    // double limInfY = 0.5 - h;
    // double limSupY = 0.5 + h;
    //
    // double checkXSup = 0.5 - x;
    //
    // double checkYInf = y - limInfY;
    // double checkYSup = limSupY - y;
    //
    // double checkY = 0.5 - y;
    //
    // // Apenas Atravessados pela trinca
    // if (checkXSup > 0.0 || Math.abs(checkXSup) < 1e-6) { // x<=0.5
    // if (Math.abs(checkY) < 1e-6) { // y=0.5
    // if (!nodesToBeEnriched.contains(node)) {
    // nodesToBeEnriched.add(node);
    //
    // }
    //
    // }
    // }
    //
    // double radius = 0.05;
    //
    // double rad = Math.sqrt(Math.pow((crack.getLastPoint().getX() - x), 2) +
    // Math.pow((crack.getLastPoint().getY() - y), 2));
    //
    // if (rad <= radius) {
    //
    // if (!nodesToBeEnriched.contains(node)) {
    // nodesToBeEnriched.add(node);
    //
    // }
    // }
    // }
    //
    // // Lins 2019 COM RAIO DE ENRIQUECIMENTO + 3 ARESTAS
    //
    // // // Atravessados pela trinca
    // //
    // // if (checkXSup > 0.0 || Math.abs(checkXSup) < 1e-6) { // x<=0.5
    // // if (checkYInf > 0.0 || Math.abs(checkYInf) < 1e-6) { // y>=0.5-h
    // // if (checkYSup > 0.0 || Math.abs(checkYSup) < 1e-6) { // y<=0.5+h
    // // if (!nodesToBeEnriched.contains(node)) {
    // // nodesToBeEnriched.add(node);
    // //
    // // }
    // //
    // // }
    // // }
    // //
    // // }
    // //
    // // // Raio de enriquecimento
    // //
    // // if (x >= xEsq && x <= xDir) {
    // // if (y >= yInf && y <= ySup) {
    // //
    // // if (!nodesToBeEnriched.contains(node)) {
    // // nodesToBeEnriched.add(node);
    // //
    // // }
    // //
    // // }
    // //
    // // }
    // }

    // Not Lins 2019:
    // else {

    double radius = 1.6;

    for (Node n : this.model.getNodesList()) {
      double xp = n.getX();
      double yp = n.getY();

      double rad = Math.sqrt(Math.pow((crack.getLastPoint().getX() - xp), 2) + Math.pow((crack.getLastPoint().getY() - yp), 2));

      if (rad <= radius) {
        if (!nodesToBeEnriched.contains(n)) {
          nodesToBeEnriched.add(n);

        }
      }

    }

    // }
    return nodesToBeEnriched;

  }

  /**
   * Enriches the recovered solution space with polynomials of the same order as
   * the displacement field's shape functions.
   * 
   * @author Gabriela Fonseca
   */
  public void enrichWithPolynomials() {

    GFemModel model = (GFemModel) this.getModel();

    boolean polyEnr = false;

    for (Node node : model.getNodesList()) {

      ArrayList<EnrichmentType> enrichmentList = node.getArrayNodeValues(Node.ENRICHMENT_TYPE);

      if (!enrichmentList.isEmpty()) {

        for (EnrichmentType enrich : enrichmentList) {

          // Looking for the polynomial enrichment:
          if (enrich instanceof PolynomialEnrichment) {

            polyEnr = true;
            // System.out.println(node.getLabel());

            // Adding the polynomial enrichment:
            ArrayList<EnrichmentType> newEnrichment = new ArrayList<EnrichmentType>();
            newEnrichment.add(enrich);

            // Getting the previous enrichment (only branch functions)
            ArrayList<EnrichmentType> previousEnrichmentError = node.getArrayNodeValues(Node.ENRICHMENT_ERROR);

            // No previous enrichment:
            if (previousEnrichmentError == null || previousEnrichmentError.isEmpty()) {
              node.setNodeValues(Node.ENRICHMENT_ERROR, newEnrichment);

              // Including DOFLabels:
              int numberOfDofs = enrich.getNumberOfParameters();

              StringPointValues spv = new StringPointValues();
              spv.addPointValue("D0");
              for (int i = 0; i < numberOfDofs; i++) {
                spv.addPointValue("E" + (i + 1));
              }

              node.setNodeValues(Node.DOF_LABELS_ERROR, spv);

            } else {

              // Node previously enriched with branch functions or other
              // polynomials. Keep only the branch functions
              for (EnrichmentType enrichError_aux : previousEnrichmentError) {
                // if (enrichError_aux instanceof BranchFunctionsEnrichment) {
                newEnrichment.add(enrichError_aux);
                // }

                // else {
                // newEnrichment.add(enrichError_aux);
                // }

              }

              node.setNodeValues(Node.ENRICHMENT_ERROR, newEnrichment);

              // Including DOFLabels:
              int numberOfDofs = enrich.getNumberOfParameters();

              for (int i = 0; i < numberOfDofs; i++) {

                ((StringPointValues) node.getNodeValues().get(Node.DOF_LABELS_ERROR)).addPointValue("E" + (i + 1));
              }
            }
          }

        }

        // System.out.println("N�: " + node.getLabel());
        // for(EnrichmentType enrichError_aux:
        // node.getArrayNodeValues(Node.ENRICHMENT_ERROR)) {
        // System.out.println(enrichError_aux.getClass().getName());
        // }
      }
    }

  }

  /**
   * Returns the polynomial enrichments evaluated at the integration point.
   * Derived from the class PolynomialEnrichment.
   * 
   * @author Gabriela Fonseca
   * @param cartesianCoords The cartesian coordinates of the integration point
   * @param node The current node
   * @param enrich An instance of PolynomialEnrichment
   * @return The enrichment multipliers
   */
  public ArrayList<Double> getPolynomialEnrichmentMultipliers(IVector cartesianCoords, Node node, EnrichmentType enrich) {

    ArrayList<Double> multipliers = new ArrayList<Double>();

    double x = cartesianCoords.getElement(0);
    double y = cartesianCoords.getElement(1);
    double z = cartesianCoords.getElement(2);

    double xi = node.getX();
    double yi = node.getY();
    double zi = node.getZ();

    PointValues scf = node.getNodeValues(Node.SCALING_FACTOR);
    double h = scf.getDoublePointValue(0);

    ArrayList<Integer> exponents_x = ((PolynomialEnrichment) enrich).getEnrichmentParametersX();
    ArrayList<Integer> exponents_y = ((PolynomialEnrichment) enrich).getEnrichmentParametersY();
    ArrayList<Integer> exponents_z = ((PolynomialEnrichment) enrich).getEnrichmentParametersZ();

    // Same number of exponents:
    for (int i = 0; i < exponents_x.size(); i++) {

      double mult = Math.pow(((x - xi) / h), exponents_x.get(i)) * Math.pow(((y - yi) / h), exponents_y.get(i)) * Math.pow(((z - zi) / h), exponents_z.get(i));

      multipliers.add(mult);
    }

    return multipliers;
  }

  /**
   * Sets the nodal parameters of the recovered solution in the nodes.
   * 
   * @author Gabriela Fonseca
   * @param x the nodal parameters of the recovered stresses.
   */
  public void setXErrorZZBD(IVector x, int d) {

    Node node;

    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();

    while (nodes.hasNext()) {

      node = nodes.next();

      ArrayList<Double> tempStateVariable = new ArrayList<Double>();

      for (int i = 0; i < node.getNumberOfDegreesOfFreedomErrorZZBD(); i++) {

        tempStateVariable.add(x.getElement(node.getNodeValues(Node.EQUATIONS_ERROR).getIntPointValue(i) - 1));

      }

      if (d == 1) {

        if (this.isDualProblem()) {
          node.getNodeValues(Node.DUAL_NODAL_PARAM_ZZBD_1).setPointValueAsDouble(tempStateVariable);
        } else {
          node.getNodeValues(Node.NODAL_PARAM_ZZBD_1).setPointValueAsDouble(tempStateVariable);
        }

      } else if (d == 2) {
        if (this.isDualProblem()) {
          node.getNodeValues(Node.DUAL_NODAL_PARAM_ZZBD_2).setPointValueAsDouble(tempStateVariable);
        } else {
          node.getNodeValues(Node.NODAL_PARAM_ZZBD_2).setPointValueAsDouble(tempStateVariable);
        }
      } else if (d == 3) {
        if (this.isDualProblem()) {
          node.getNodeValues(Node.DUAL_NODAL_PARAM_ZZBD_3).setPointValueAsDouble(tempStateVariable);
        } else {
          node.getNodeValues(Node.NODAL_PARAM_ZZBD_3).setPointValueAsDouble(tempStateVariable);
        }
      }

    }
  }

  /**
   * Numbers the nodes's equations of the model, considering only one degree of
   * freedom for 2D models (no separation in x and y directions). Used in the
   * ZZ-BD error estimator.
   * 
   * @author Gabriela Fonseca
   */
  public void numberEquationsErrorZZBD() {

    ListIterator<Node> nodesModel = this.getModel().getNodesList().listIterator();
    this.setSizeOfXerror(0);
    while (nodesModel.hasNext()) {
      Node node = nodesModel.next();
      int dofsError = node.getNumberOfDegreesOfFreedomErrorZZBD();

      if (node.getNodeValues(Node.EQUATIONS_ERROR).getIntPointValue(0) == 0) {

        for (int i = 0; i < dofsError; i++) {

          this.setSizeOfXerror(1 + this.getSizeOfXerror());

          node.getNodeValues(Node.EQUATIONS_ERROR).setPointValueAsInt(i, this.getSizeOfXerror());

        }
      }
    }
  }

  /**
   * Sets the Sparse Data Structure (SDS) for eror calculation. Method adapted
   * from setSparseDs() in GFemAssemblerSparse.
   * 
   * @author Gabriela Fonseca
   */
  public void setSparseDsError() {

    // Auxiliary variables
    Iterator<Node> nodes = this.getModel().getNodesList().iterator();
    int n = this.getSizeOfXerror(); // number of equations
    Node node; // auxiliary
    // Node's equation numbers
    int nd; // Number of equations
    int a;
    int b; // auxiliary variables holding equations numbers
    int nnz = 0; // Number of non zeros

    // An entry in this array list refers to a column, which stores the number
    // all equations related to it.
    ArrayList<TreeSet<Integer>> graph = new ArrayList<TreeSet<Integer>>(n);

    // Init each row with a new Tree Set. A tree is a dynamic data structure
    // which avoids inserting repeated elements.
    for (int i = 0; i < n; i++) {
      graph.add(i, new TreeSet<Integer>());
    }

    // Loop over elements' DOF's
    while (nodes.hasNext()) {

      node = nodes.next();

      int nDof = node.getNodeValues(Node.DOF_LABELS_ERROR).getSize();

      int[] nodeEqs = new int[nDof];

      for (int k = 0; k < nDof; k++) {

        nodeEqs[k] = node.getNodeValues(Node.EQUATIONS_ERROR).getIntPointValue(k);

      }

      nd = nodeEqs.length;
      // Loop over element's equations
      for (int i = 0; i < nd; i++) {
        a = nodeEqs[i];
        for (int j = 0; j < nd; j++) {
          b = nodeEqs[j];
          if (graph.get(a - 1).add(b - 1)) { // equation a couples to unknown
                                             // b (or vice-versa)
            nnz++; // counts only if it's a new coupling
          }
        } // end for j
      } // end for i
    } // end while

    aiError = new int[nnz]; // Row pointers of the sparse data structure
    apError = new int[n + 1]; // Column pointers of the sparse data structure

    int count = 0; // counter
    // Loop over equations to build vectors Ap and Ai of the SDS
    for (int i = 0; i < n; i++) {
      // Copy the list of unknowns coupled to equation i
      while (!graph.get(i).isEmpty()) {
        aiError[count] = graph.get(i).pollFirst();
        count++;
      }
      apError[i + 1] = count;
    }

    double ratio = (n + 1.0) * 4.0 + nnz * 12.0;
    ratio = ratio / (n * n * 8.0) * 100.0;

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

    NewLefmCrackGrowthByGfem crack = this.model.getDiscontinuitiesNewLefmCrack().get(this.model.getDiscontinuitiesNewLefmCrack().size() - 1);

    theta0 = crack.getLastTheta0();
    XcrackTip = crack.getLastPoint().getX();
    YcrackTip = crack.getLastPoint().getY();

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

      double estimatedError = (Double) ((GFemElement) element).getElementValues(GFemElement.ERROR_ZZBD);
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

  /**
   * Returns the sum of the estimated errors in each element of the list.
   * 
   * @author Gabriela Fonseca
   */
  public double getEstimatedError(ArrayList<Element> elemList) {

    double errorSum = 0.0;
    double errorSum2 = 0.0;

    for (Element e : elemList) {
      double errorNorm = (Double) ((GFemElement) e).getElementValues(GFemElement.ERROR_ZZBD);
      double e2 = errorNorm * errorNorm;

      errorSum2 += e2;
    }

    errorSum = Math.sqrt(errorSum2);
    return errorSum;

  }

  /**
   * Returns the sum of the estimated errors in each element of the list.
   * 
   * @author Gabriela Fonseca
   */
  public double getEstimatedErrorWithoutSquare(ArrayList<Element> elemList) {

    double errorSum = 0.0;

    for (Element e : elemList) {
      double errorNorm = (Double) ((GFemElement) e).getElementValues(GFemElement.ERROR_ZZBD);

      errorSum += errorNorm;
    }

    return errorSum;

  }
  // END METHODS

  // BEGIN METHODS FROM SUPERCLASS

  @Override
  public IVector getNodalParameters() throws Exception {
    // TODO Auto-generated method stub
    return null;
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

  // BEGIN GETTERS AND SETTERS

  public LinearEquationSystems getSel() {
    return sel;
  }

  public int getSolverType() {
    return solverType;
  }

  public void setSolverType(int solverType) {
    this.solverType = solverType;
  }

  public int[] getAiError() {
    return aiError;
  }

  public void setAiError(int[] aiError) {
    this.aiError = aiError;
  }

  public int[] getApError() {
    return apError;
  }

  public void setApError(int[] apError) {
    this.apError = apError;
  }

  public int getSizeOfXerror() {
    return sizeOfXerror;
  }

  public void setSizeOfXerror(int sizeOfXerror) {
    this.sizeOfXerror = sizeOfXerror;
  }

  public GFemModel getModel() {
    return model;
  }

  public void setModel(GFemModel model) {
    this.model = model;
  }

  public IMatrix getaD_xx() {
    return aD_xx;
  }

  public void setaD_xx(IMatrix aD_xx) {
    this.aD_xx = aD_xx;
  }

  public IMatrix getaD_yy() {
    return aD_yy;
  }

  public void setaD_yy(IMatrix aD_yy) {
    this.aD_yy = aD_yy;
  }

  public IMatrix getaD_xy() {
    return aD_xy;
  }

  public void setaD_xy(IMatrix aD_xy) {
    this.aD_xy = aD_xy;
  }

  public IVector getFd_yy() {
    return fd_yy;
  }

  public void setFd_yy(IVector fd_yy) {
    this.fd_yy = fd_yy;
  }

  public IVector getFd_xy() {
    return fd_xy;
  }

  public void setFd_xy(IVector fd_xy) {
    this.fd_xy = fd_xy;
  }

  public IVector getFd_xx() {
    return fd_xx;
  }

  public void setFd_xx(IVector fd_xx) {
    this.fd_xx = fd_xx;
  }

  public boolean isEnrichedGlobalProblem() {
    return enrichedGlobalProblem;
  }

  public void setEnrichedGlobalProblem(boolean enrichedGlobalProblem) {
    this.enrichedGlobalProblem = enrichedGlobalProblem;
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

  public double getGlobalExactError() {
    return globalExactError;
  }

  public void setGlobalExactError(double globalExactError) {
    this.globalExactError = globalExactError;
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

  public void setMaxElementEstError(double maxError) {
    this.maxElementEstError = maxError;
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

  // END GETTERS AND SETTERS

  /// **
  // * Returns the exact error of the recovered stresses for the asymptotic
  // * problem of Lins et al. (2019).
  // *
  // * @author Gabriela Fonseca
  // */
  // public double getRecoveredStressesErrorAsymptoticProblem(GFemElement
  /// element, int mode) throws Exception {
  //
  // double energyError = 0.0;
  //
  // GFemAnalysisModel analysisModel = (GFemAnalysisModel)
  /// element.getAnalysisModel();
  //
  // IMatrix cN = element.getLocalCartesianNodalCoordsMatrix();
  //
  // ListIterator<GFemElement> le = ((ArrayList<GFemElement>)
  /// element.getElementValues("LOCAL_ELEMENTS")).listIterator();
  // while (le.hasNext()) {
  //
  // GFemElement sonElement = le.next();
  //
  // ListIterator<Degeneration> gns =
  /// sonElement.getDegenerations().listIterator();
  //
  // while (gns.hasNext()) { // Loop over the integration points
  //
  // Degeneration degeneration = gns.next();
  //
  // // Natural coordinates in localCloudElement (son):
  // double[] naturalCoordsSon =
  /// degeneration.getRepresentation().getNaturalcoords().toDouble();
  //
  // // Cartesian coordinates:
  // IVector cartesianCoords =
  /// sonElement.getCartesianPointCoords(naturalCoordsSon);
  //
  // // Natural coordinates in cloudElement (father):
  // double[] naturalCoordsFather = element.getNaturalCoords(new
  /// IPoint3d(cartesianCoords.getElement(0), cartesianCoords.getElement(1),
  /// cartesianCoords.getElement(2))).getCoords();
  //
  // // 2) Getting the recovered stresses:
  //
  // IVector recoveredStresses = this.getRecoveredStressesAtGaussPoint(element,
  /// naturalCoordsFather, cartesianCoords);
  //
  // // 2) Getting the exact stresses:
  //
  // IVector exactStresses = new IVector(3);
  //
  // if (mode == 1) {
  // exactStresses = this.getAsymptoticSolutionMode1(naturalCoordsSon,
  /// sonElement);
  // } else if (mode == 2) {
  // exactStresses = this.getAsymptoticSolutionMode2(naturalCoordsSon,
  /// sonElement);
  // } else if (mode == 3) {
  // exactStresses = this.getAsymptoticSolutionMixedMode(naturalCoordsSon,
  /// sonElement);
  // }
  //
  // // 3) Subtracting Sigma* - Sigma
  //
  // IVector diff = exactStresses.sub2(recoveredStresses);
  //
  // // 3) Getting the C matrix (Compliance matrix: {strain} = [C] {Stress})
  // IMatrix C = null;
  //
  // if (analysisModel instanceof GFemPlaneStress) {
  // PlaneStress auxAnalysisModel = new PlaneStress();
  //
  // C = auxAnalysisModel.getCompliance(degeneration.getMaterial().getPs());
  //
  // } else if (analysisModel instanceof GFemPlaneStrain) {
  //
  // PlaneStrain auxAnalysisModel = new PlaneStrain();
  //
  // C = auxAnalysisModel.getCompliance(degeneration.getMaterial().getPs());
  //
  // }
  //
  // // 4) Multiplying by C
  //
  // IVector diffxD = new IVector(diff.getSize());
  // diffxD.mul(diff, C); // Stores the multiplication in diffxD
  //
  // // Computing the error in energy norm:
  //
  // double tempEnergyNormError = IVector.mul(diffxD, diff);
  //
  // // Getting the integration factors
  //
  // double integrationFactor = analysisModel.getIntegrationFactor(null, cN,
  /// degeneration.getGeometricProperties());
  // double weight = degeneration.getRepresentation().getWeight();
  // double jac =
  /// analysisModel.getJacobianTransformation(sonElement.getShape().getOriginalShape().getDerivedShapeFunction(naturalCoordsSon,
  /// sonElement.getLocalCartesianNodalCoordsMatrix()),
  // sonElement.getLocalCartesianNodalCoordsMatrix());
  // if (element.isRedefined()) {
  // jac = 1.0;
  // }
  // double coeff = element.getElmCoefficient();
  //
  // tempEnergyNormError = tempEnergyNormError * weight * jac *
  /// integrationFactor * coeff;
  //
  // energyError += tempEnergyNormError;
  //
  // }
  //
  // }
  //
  // double energyNormError = Math.sqrt(energyError);
  //
  // return energyNormError;
  // }
  //
  /// **
  // * Global error of the recovered stresses for the asymptotic problem of Lins
  // * et al. (2019).
  // *
  // * @author Gabriela Fonseca
  // */
  // public double getRecoveredStressesErrorAysmptoticProblem(int mode) throws
  /// Exception {
  //
  // double globalError = 0.0;
  //
  // // Calculating the error in each element:
  // for (Element element : this.getModel().getElementsList()) {
  //
  // double e = this.getRecoveredStressesErrorAsymptoticProblem((GFemElement)
  /// element, mode);
  //
  // // Printing the error in each element:
  // // System.out.println("\n Exact Error in element " + element.getLabel() +
  // // " = " + e);
  //
  // double e2 = Math.pow(e, 2.0);
  //
  // // Adding the contribution of each element
  // globalError += e2;
  //
  // }
  //
  // double globalErrorNorm = Math.sqrt(globalError);
  //
  // return globalErrorNorm;
  // }

  public double getRecovSolutionError() {
    return recovSolutionError;
  }

  public void setRecovSolutionError(double recovSolutionError) {
    this.recovSolutionError = recovSolutionError;
  }

  /**
   * Enriches the recovered solution space with branch functions. The nodes to
   * be enriched are the ones previously enriched with Heaviside and
   * CrackEnrichment functions, according to the class NewLefmCrackGrowthByGfem.
   * 
   * @author Gabriela Fonseca
   */
  public void enrichWithBranchFunctions2() {

    GFemModel model = (GFemModel) this.getModel();

    Node edgeNode = model.getNodesList().get(80);
    IPoint3d edgePoint = edgeNode.getPoint();
    double theta = Math.PI * 1.5;

    double radius = 70.0;
    ArrayList<Node> nodesToBeEnriched = new ArrayList<Node>();
    BranchFunctionsEnrichment branchFunctions = new BranchFunctionsEnrichment();

    branchFunctions.setCrackTip(edgePoint);
    branchFunctions.setTheta0(theta);
    branchFunctions.setLabel("BranchFunction");

    for (Node node : model.getNodesList()) {

      double xp = node.getX();
      double yp = node.getY();

      double rad = Math.sqrt(Math.pow((edgeNode.getX() - xp), 2) + Math.pow((edgeNode.getY() - yp), 2));

      if (rad <= radius) {

        if (!nodesToBeEnriched.contains(node)) {
          nodesToBeEnriched.add(node);
          System.out.println(node.getLabel());
        }
      }
    }

  }

  public boolean islPanel() {
    return lPanel;
  }

  public void setlPanel(boolean lPanel) {
    this.lPanel = lPanel;
  }

  public ArrayList<Node> getNodesEnrichedWithGL() {
    return nodesEnrichedWithGL;
  }

  public void setNodesEnrichedWithGL(ArrayList<Node> nodesEnrichedWithGL) {
    this.nodesEnrichedWithGL = nodesEnrichedWithGL;
  }

  public double getExactEnergyNormErrorCantileverBeam(GFemElement element) throws Exception {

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

        // 1) Getting the GFEM stresses:

        IVector stresses = null;
        // if (this.getModel().isDualProblem() && this.enrichedGlobalProblem) {
        // stresses =
        // sonElement.getPointDualInternalVariablesDualEnriched(naturalCoordsSon);
        // } else {

        stresses = sonElement.getPointDualInternalVariables(naturalCoordsSon);
        // }

        // 2) Getting the exact stresses:

        // Corrigindo o eixo y para a equa��o das tens�es:
        double x = cartesianCoords.getElement(0);
        double y = cartesianCoords.getElement(1) - 0.5;

        double sigma_xx = 12.0 * x * y;
        double sigma_yy = 0.0;
        double sigma_xy = 1.5 - 6.0 * y * y;

        IVector exactStresses = new IVector(3);
        exactStresses.setElement(0, sigma_xx);
        exactStresses.setElement(1, sigma_yy);
        exactStresses.setElement(2, sigma_xy);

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

        // 4) Multiplying by C

        IVector diffxD = new IVector(diff.getSize());
        diffxD.mul(diff, C); // Stores the multiplication in diffxD

        // Computing the error in energy norm:

        double tempEnergyNormError = IVector.mul(diffxD, diff);

        // Getting the integration factors

        double integrationFactor = analysisModel.getIntegrationFactor(null, cN, degeneration.getGeometricProperties());
        double weight = degeneration.getRepresentation().getWeight();
        double jac = analysisModel.getJacobianTransformation(sonElement.getShape().getOriginalShape().getDerivedShapeFunction(naturalCoordsSon, sonElement.getLocalCartesianNodalCoordsMatrix()),
            sonElement.getLocalCartesianNodalCoordsMatrix());
        if (element.isRedefined()) {
          jac = 1.0;
        }
        double coeff = element.getElmCoefficient();

        tempEnergyNormError = tempEnergyNormError * weight * jac * integrationFactor * coeff;

        energyError += tempEnergyNormError;

      }

    }

    double energyNormError = Math.sqrt(energyError);

    return energyNormError;
  }

  /**
   * Exact global error for the cantilever beam.
   * 
   * @throws Exception
   */
  public double getExactGlobalEnergyNormErrorCantileverBeam() throws Exception {

    double globalError = 0.0;

    // Calculating the error in each element:
    for (Element element : this.getModel().getElementsList()) {

      double e = this.getExactEnergyNormErrorCantileverBeam((GFemElement) element);

      // Printing the error in each element:
      // System.out.println("\n Exact Error in element " + element.getLabel() +
      // " = " + e);

      double e2 = Math.pow(e, 2);

      // Adding the contribution of each element
      globalError += e2;

    }

    double globalErrorNorm = Math.sqrt(globalError);

    System.out.println("Exact error beam = " + globalErrorNorm);

    return globalErrorNorm;
  }

  public double getEffectivityIndex() {
    return effectivityIndex;
  }

  public void setEffectivityIndex(double effectivityIndex) {
    this.effectivityIndex = effectivityIndex;
  }

  public double getMaxCloudEstError() {
    return maxCloudEstError;
  }

  public void setMaxCloudEstError(double maxCloudEstError) {
    this.maxCloudEstError = maxCloudEstError;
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

  public boolean isDualProblem() {
    return dualProblem;
  }

  public void setDualProblem(boolean dualProblem) {
    this.dualProblem = dualProblem;
  }

} // end class
