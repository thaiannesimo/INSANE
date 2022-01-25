package br.ufmg.dees.insane.solution.globallocal.simulationmanager;

import br.ufmg.dees.insane.analysismodel.GFemAnalysisModel;
import br.ufmg.dees.insane.analysismodel.GFemPlaneStrain;
import br.ufmg.dees.insane.analysismodel.GFemPlaneStress;
import br.ufmg.dees.insane.analysismodel.PlaneStrain;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.assembler.GFemAssembler;
import br.ufmg.dees.insane.assembler.GFemAssemblerSparse;
import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementLine;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.NewLefmCrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.BranchFunctionsEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.CrackEnrichmentMode1;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.CrackEnrichmentMode2;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.PolynomialEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.StableEnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape;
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
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.ListIterator;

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
  private int selectedNodesNumber = 0;

  private ZZBDErrorEstimator zz_GlobalProblem;
  private ZZBDErrorEstimator zz_DualGlobalProblem;

  ArrayList<Node> currentEnrichedNodes = new ArrayList<Node>();

  private static final DecimalFormat df = new DecimalFormat("0.00");

  ArrayList<IVector> stateVariablesPrimal = new ArrayList<IVector>();
  ArrayList<IVector> errorParamPrimal1 = new ArrayList<IVector>();
  ArrayList<IVector> errorParamPrimal2 = new ArrayList<IVector>();
  ArrayList<IVector> errorParamPrimal3 = new ArrayList<IVector>();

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

    // SOLVING THE PRIMAL PROBLEM:

    this.solveGlobalProblem();

    ArrayList<Double> sifs = this.getStressIntensityFactors();
    System.out.println("KI= " + sifs.get(0));
    System.out.println("KII= " + sifs.get(1));
    
    double kI = 0.0;
    Model globalModel = this.getGlobalLocalDataManager().getGlobalModel();
    double elasti = globalModel.getMaterialsList().get(0).getMaterialValues(Material.ELASTICITY);
    double poisson = globalModel.getMaterialsList().get(0).getMaterialValues(Material.POISSON);
    double radiusMultiplier = this.getInteractIntegRadiusMultiplier();
    NewLefmCrackGrowthByGfem crack = ((GFemModel) globalModel).getDiscontinuitiesNewLefmCrack().get(0);
    
    for(Element element: globalModel.getElementsList()) {
      
      ((GFemElement) element).setElementValues(GFemElement.MATERIAL_E, elasti);
      ((GFemElement) element).setElementValues(GFemElement.MATERIAL_POISSON, poisson);
      ((GFemElement) element).setElementValues(GFemElement.CRACK, crack);
      ((GFemElement) element).setElementValues(GFemElement.RADIUS_MULTIPLIER, radiusMultiplier);
      double k = this.getKi(element, 1);
      kI += k;
      
    }
    System.out.println("   KI = " + kI);
   

    // this.printLatex(0);

    if (this.isWriteOutputFile()) {
//       sendMessage();
    }

    // SOLVING THE DUAL PROBLEM:
    try {
      this.solveDualProblem();
    } catch (Exception e) {
      e.printStackTrace();
    }
    
   

    // CALCULATING THE GOAL ORIENTED ERROR:
    double goalOrientedError = 0.0;
    try {
      goalOrientedError = this.calculateGoalOrientedEstimatedError();
    } catch (Exception e) {
      e.printStackTrace();
    }
    System.out.println("\n\nGOAL ORIENTED = " + goalOrientedError);
    
//    Após salvar o erro goal oriented no problema dual:
    if (this.isWriteOutputFile()) {
      sendMessage();
    }

    long endTime = System.currentTimeMillis();

    System.out.println("\nTotal time (s) = " + (endTime - startTime) / 1000);

  }

  public void solveDualProblem() {
    System.out.println("\n------------------------ Solving the Dual Problem ------------------------");

    if (this.globalSolverType == 201) {
      this.setDualGlobalAssembler(new GFemAssemblerSparse());
    }

    else {
      this.setDualGlobalAssembler(new GFemAssembler());
    }

    this.setUpDualGlobalProblem();

    Model dualGlobalModel = globalLocalDataManager.getDualGlobalModel();

    dualGlobalAssembler.setModel(dualGlobalModel);

    dualGlobalSolution.setAssembler(dualGlobalAssembler);
    dualGlobalSolution.setLoadCombination(dualGlobalModel.getLoadCombination("LoadCombination1"));

    dualGlobalSolution.setSolverType(this.getGlobalSolverType());

    // Condition number calculation:
    if (this.isImposeAsymptoticSolution()) {
//      ((SteadyState) dualGlobalSolution).getSel().setAsymptoticProblem(true);
    }

    // ERROR ESTIMATION:
    ((GFemModel) dualGlobalModel).setEnergyNormErrorEstimation(true);

    // Tirei essa chave dos elementos no dual. Preciso manter no modelo?
    // if (this.isImposeAsymptoticSolution()) {
    // ((GFemModel) dualGlobalModel).setAsymptoticProblem(true);
    // }

    try {

      dualGlobalSolution.execute();

      // TRIGGERS THE ERROR CALCULATION:
      this.calculateDualGlobalProblemError();

    } catch (Exception e) {
      e.printStackTrace();
    }
    if (this.isWriteOutputFile()) {
      dualGlobalSolution.update(dualGlobalSolution, OutputEvent.CURRENT_SOLUTION);
    }

  }

  public void savePrimalProblemParameters() {

    Model globalModel = globalLocalDataManager.getGlobalModel();

    for (Element e : globalModel.getElementsList()) {
      IVector u = new IVector(e.getStateVariables());

      this.stateVariablesPrimal.add(u);

      IVector nodalParamZZBD1 = (IVector) ((GFemElement) e).getElementValues(Node.NODAL_PARAM_ZZBD_1);
      this.errorParamPrimal1.add(nodalParamZZBD1);

      IVector nodalParamZZBD2 = (IVector) ((GFemElement) e).getElementValues(Node.NODAL_PARAM_ZZBD_2);
      this.errorParamPrimal2.add(nodalParamZZBD2);

      IVector nodalParamZZBD3 = (IVector) ((GFemElement) e).getElementValues(Node.NODAL_PARAM_ZZBD_3);
      this.errorParamPrimal3.add(nodalParamZZBD3);

    }
  }

  public void calculateNodalParametersDualProblem(IMatrix cuu, IVector ep) throws Exception {

    LinearEquationSystems sel = new LinearEquationSystems();

    // Setting Ad and Fd:
    sel.setBVector(ep);
    sel.setAMatrix(cuu);

    // Getting the solver:

    // Babuska with pre-conditioned conjugate gradients
    if (this.getGlobalSolverType() == 1) {

      // sel.choleskySolver(cuu, ep);
      sel.babuskaSolverWithPccgDiag(cuu, ep);

    }
    // Suite Sparse
    else if (this.getGlobalSolverType() == 201) {

      double[] w = new double[ep.getSize()];

      w = ((SparseMatrix) cuu).babuskaSparseSolver(ep.getVector(), w);
      sel.setXVector(new IVector(w));

    }

    // Storing the nodal parameters of the dual solution:
    this.setXDualProblem(sel.getXVector());

  }

  public void setXDualProblem(IVector x) {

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
      node.getNodeValues(Node.DUAL_PROBLEM_PARAM).setPointValueAsDouble(tempStateVariable);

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

      // TRIGGERS THE ERROR CALCULATION:
      this.calculateGlobalProblemError();

    } catch (Exception e) {
      e.printStackTrace();
    }
    if (this.isWriteOutputFile()) {
      globalSolution.update(globalSolution, OutputEvent.CURRENT_SOLUTION);
    }
  }

  @Override
  public void setUpGlobalProblem() {
    globalSetuper.setUpGlobalProblem();

    // Por enquanto, seta true em todos os elementos globais. Para evitar de
    // procurar quais elementos estÃ£o no contorno.
    if (this.isImposeAsymptoticSolution()) {

      for (Element element : this.getGlobalLocalDataManager().getGlobalModel().getElementsList()) {

        ((GFemElement) element).setAsymptoticProblemBoundaryConditions(true);
        ((GFemElement) element).setMode(this.getMode());
      }
    }
    manageGlobalListening();
  }

  public void setUpDualGlobalProblem() {
    ((GlobalSetuperGfem) globalSetuper).setUpDualGlobalProblem();

    manageDualGlobalListening();
  }

  /**
   * This method calculates the error in the global problem using the ZZ-BD
   * error estimator.
   */
  public void calculateGlobalProblemError() {

    GFemModel globalModel = (GFemModel) globalLocalDataManager.getGlobalModel();
    globalModel.setEnergyNormErrorEstimation(true);

    this.zz_GlobalProblem = new ZZBDErrorEstimator((GFemModel) globalModel, 201);

    if (this.isLins2019()) {
      this.zz_GlobalProblem.setAsymptoticProblem(true);
    }

    if (this.islPanel()) {
      this.zz_GlobalProblem.setlPanel(true);
    }

    if (this.isGeometricalBranchFunctionsEnrichment()) {
      zz_GlobalProblem.setGeometricalBranchFunctionsEnrichment(true);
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

  /**
   * This method calculates the error in the dual global problem using the ZZ-BD
   * error estimator.
   */
  public void calculateDualGlobalProblemError() {

    GFemModel dualGlobalModel = (GFemModel) globalLocalDataManager.getDualGlobalModel();

    this.zz_DualGlobalProblem = new ZZBDErrorEstimator((GFemModel) dualGlobalModel, 201);
//    this.zz_DualGlobalProblem.setDualProblem(true);

//    if (this.isLins2019()) {
//      this.zz_DualGlobalProblem.setAsymptoticProblem(true);
//    }

    if (this.isGeometricalBranchFunctionsEnrichment()) {
      zz_DualGlobalProblem.setGeometricalBranchFunctionsEnrichment(true);
    }

    try {

      this.zz_DualGlobalProblem.calculateError();

    } catch (Exception e) {
      e.printStackTrace();
    }

  }

  public double calculateGoalOrientedEstimatedError() throws Exception {

    double globalError = 0.0;

    Model globalModel = this.getGlobalLocalDataManager().getGlobalModel();

    Model dualGlobalModel = this.getGlobalLocalDataManager().getDualGlobalModel();

    int numberOfElements = globalModel.getElementsList().size();

    for (int i = 0; i < numberOfElements; i++) {
      Element element = globalModel.getElementsList().get(i);
      Element dualElement = dualGlobalModel.getElementsList().get(i);

      double elementError = 0.0;

      GFemAnalysisModel analysisModel = (GFemAnalysisModel) element.getAnalysisModel();

      IMatrix cN = element.getLocalCartesianNodalCoordsMatrix();

      // Tirei o loop nos elementos filhos. Não vai funcionar a QoI, nesse
      // formato, no global enriquecido:

      ListIterator<Degeneration> gns = element.getDegenerations().listIterator();

      while (gns.hasNext()) { // Loop over the integration points

        Degeneration degeneration = gns.next();

        // Natural coordinates in localCloudElement (son):
        double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();

        // Cartesian coordinates:
        IVector cartesianCoords = element.getCartesianPointCoords(naturalCoords);

        // 1) Getting the GFEM stresses:
        // The local element must call this method, with its natural
        // coordinates.

        IVector stresses = element.getPointDualInternalVariables(naturalCoords);
        IVector dualStresses = dualElement.getPointDualInternalVariables(naturalCoords);

        // 2) Getting the recovered stresses:

        // Corrigir aqui para os elementos filhos no GL 20/10/20
        IVector recoveredStresses = this.zz_GlobalProblem.getRecoveredStressesAtGaussPoint((GFemElement) element, naturalCoords, cartesianCoords);
        IVector dualRecoveredStresses = this.zz_DualGlobalProblem.getRecoveredStressesAtGaussPoint((GFemElement) dualElement, naturalCoords, cartesianCoords);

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

        // 4) Multiplying by C: estimated error

        IVector cxDualDiff = C.mul(dualDiff);

        // Computing the error in energy norm:

        double tempError = IVector.mul(diff, cxDualDiff);

        // Getting the integration factors

        double integrationFactor = analysisModel.getIntegrationFactor(null, cN, degeneration.getGeometricProperties());
        double weight = degeneration.getRepresentation().getWeight();
        double jac = analysisModel.getJacobianTransformation(element.getShape().getOriginalShape().getDerivedShapeFunction(naturalCoords, element.getLocalCartesianNodalCoordsMatrix()),
            element.getLocalCartesianNodalCoordsMatrix());
        // if (element.isRedefined()) {
        // jac = 1.0;
        // }
        double coeff = element.getElmCoefficient();

        tempError = tempError * weight * jac * integrationFactor * coeff;

        elementError += tempError;

      }

      dualElement.setElementValues(GFemElement.GOAL_ORIENTED_ERROR, elementError);

      // Used in the post processor:

      DoublePointValues aux = new DoublePointValues();

      aux.addDoublePointValue(0, elementError);

      for (ElementNode n : dualElement.getIncidence()) {
        n.setElementNodeValues(ElementNode.GOAL_ORIENTED_ERROR, aux);
      }

      globalError += elementError;

    }

    return globalError;

  }

  public IVector getRecoveredStressesAtGaussPointPrimalProblem(GFemElement element, double[] naturalCoords, IVector cartesianCoords, int position) {

    IVector recoveredStresses = new IVector(3);

    // The shape functions of the recovered stress field:
    IVector shapeRecov_xx = this.getShapeFunctionRecoveredStresses(element, naturalCoords, cartesianCoords).get(0);
    IVector shapeRecov_yy = this.getShapeFunctionRecoveredStresses(element, naturalCoords, cartesianCoords).get(1);
    IVector shapeRecov_xy = this.getShapeFunctionRecoveredStresses(element, naturalCoords, cartesianCoords).get(2);

    // The nodal parameters of the recovered solution:
    // IVector nodalParameters_xx = new
    // IVector(element.getNodalParametersErrorZZBD(1));
    IVector nodalParameters_xx = this.errorParamPrimal1.get(position);

    // IVector nodalParameters_yy = new
    // IVector(element.getNodalParametersErrorZZBD(2));
    IVector nodalParameters_yy = this.errorParamPrimal2.get(position);
    // IVector nodalParameters_xy = new
    // IVector(element.getNodalParametersErrorZZBD(3));
    IVector nodalParameters_xy = this.errorParamPrimal3.get(position);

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

            IVector gModeI = ((BranchFunctionsEnrichment) enrich).getG1(cartesianCoords, node);
            IVector gModeII = ((BranchFunctionsEnrichment) enrich).getG2(cartesianCoords, node);

            enrichment_xx.add(gModeI.getElement(0));
            enrichment_xx.add(gModeII.getElement(0));

            enrichment_yy.add(gModeI.getElement(1));
            enrichment_yy.add(gModeII.getElement(1));

            enrichment_xy.add(gModeI.getElement(2));
            enrichment_xy.add(gModeII.getElement(2));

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

  public IVector getPointDualInternalVariablesPrimalProblem(double[] naturalCoords, GFemElement element, int position) {
    // // The local element (son) must call this method //GMF
    // GFemElement e = null;
    // if (element.isStep3()) {
    // GFemElement elementFather = ((GFemElement)
    // element.getElementValues("GLOBAL_ELEMENT"));
    // e = elementFather;
    // } else {
    // e = element;
    // }

    IMatrix c = element.getCartesianNodalCoordsMatrix();

    IMatrix t = new IMatrix(element.getNumberOfDegreesOfFreedom(), element.getNumberOfDegreesOfFreedom());
    t.setIdentity();

    // The local element (son) call this methods to calculate the B matrix of
    // the global (father) element // GMF
    IMatrix matrixB;
    IMatrix dG = ((EnrichedShape) element.getShape()).getDerivedShapeFunction(naturalCoords, element);
    IMatrix d2 = element.getShape().getSecondDerivedShapeFunction(naturalCoords, c);
    IMatrix n = ((EnrichedShape) element.getShape()).getShapeFunction(naturalCoords, element);
    matrixB = ((GFemAnalysisModel) element.getAnalysisModel()).getInternalVariablesOperator(dG, d2, n, c);
    matrixB = element.getDegenerations().get(0).internalVariableOperatorModifier(matrixB);

    // Displacements of the global element:
    // IVector displ = new IVector(e.getStateVariables());
    IVector displ = this.stateVariablesPrimal.get(position);

    return (matrixB.mul(t.mul(displ)));
  }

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
          this.enrichWithPolynomials(selectedCloudsChecked);
        }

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

        if (this.isOneLayerEnrichment() || this.isTwoLayersEnrichment()) {
          // Ao final da iteração, atualizar o grau de cada nó:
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

        if (this.isOneLayerEnrichment()) {
          // Ao final da iteração, atualizar o grau de cada nó:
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

    lastCrack.calculateStressIntensityFactors();

    // For simplicity, the sifs of the second crack tip will be used for the
    // convergence analysis
    // (even for double crack tip):
    sifs = lastCrack.getSifsSecondCrackTip();

    return sifs;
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

    double globalError = this.zz_GlobalProblem.getGlobalEstError();
    System.out.println("Global error = " + globalError);

    double solutionNorm = 0.0;
    try {
      solutionNorm = this.zz_GlobalProblem.getAproxSolutionEnergyNorm(this.getGlobalLocalDataManager().getGlobalModel().getElementsList());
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
    double maxCloudError = this.zz_GlobalProblem.getMaxCloudEstError();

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
      double cloudError = node.getCloudError();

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

          // Considerando que o poly adaptativo foi adicionado por último:
          // retiro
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

      // A ordem mínima já está calculada. Vou enriquecer apenas os nós que
      // possuem
      // essa ordem:

      // cloudNodes =
      // this.getGlobalLocalDataManager().getGlobalModel().getNodesList();
      for (Node node : cloudNodes) {
        int previousOrder = node.getPolynomialOrder();

        if (previousOrder == minOrder) {

          // Checar se o nó não foi enriquecido nessa mesma iteração,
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

          // Subir 1 grau em todos os nós:
          if (maxOrder < this.getMaxPolyOrder()) {
            this.enrichWithPolynomials(node, (maxOrder + 1));
            node.setEnrichedCurrentIteration(true);
          } else {

            // Máxima ordem = 3: subir os nós com ordem menor para 3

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

      double globalError = this.zz_GlobalProblem.getGlobalEstError();
      double solutionNorm = 0.0;
      try {
        solutionNorm = this.zz_GlobalProblem.getAproxSolutionEnergyNorm(this.getGlobalLocalDataManager().getGlobalModel().getElementsList());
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
    System.out.println("\n \n LOCAL PROBLEM ADAPTIVITY RESULTS:");

    for (int i = 0; i < kI_Adap.size(); i++) {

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

      System.out.println("\\end{axis}\n" + "      \\end{tikzpicture}\n" + "    \n" + "     \\label{energyGFEM}\n" + " \\caption{Iteração " + iter + " }");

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

      System.out.println("\\end{axis}\n" + "      \\end{tikzpicture}\n" + "    \n" + "     \\label{energyGFEM}\n" + " \\caption{Iteração " + iter + " }");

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

  public ArrayList<Node> getInteractionIntegrationNodes(double radius) {

    ArrayList<Node> nodeslist = new ArrayList<Node>();
    ArrayList<Element> integrationElements = new ArrayList<Element>();
    Model globalModel = this.getGlobalLocalDataManager().getGlobalModel();

    for (Element element : globalModel.getElementsList()) {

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

    Element e = this.getGlobalLocalDataManager().getGlobalModel().getElementsList().get(0);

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
      // EnrichedShape shape = (EnrichedShape) element.getShape();
      EnrichedShape shapeSon = (EnrichedShape) localElement.getShape();

      IMatrix cN = localElement.getLocalCartesianNodalCoordsMatrix();

      // Loop over integration points:
      while (gns.hasNext()) {
        Degeneration degeneration = gns.next();
        double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();

        // 1) The terms from the auxiliary field:
        IVector auxEpslonState2 = this.getAuxEpslonState2(localElement, naturalCoords, fractureMode); // eps_11;
        // eps_22;
        // eps_12
        IVector auxStressState2 = this.getAuxStressState2(localElement, naturalCoords, fractureMode);// sig_11;
        // sig_22;
        // sig_12
        IMatrix auxGradDisplacementsState2 = this.getAuxGradDisplacementsState2(localElement, naturalCoords, fractureMode); // [u,x1
        // u,x2];
        // [v,x1
        // v,x2]

        // Derivatives of weight function q
        IVector dqCrackTipSystem = this.getdQ(localElement, degeneration); // q,x1;
        // q,x2

        IVector aux1 = new IVector(3);

        aux1.setElement(0, auxGradDisplacementsState2.getElement(0, 0) * dqCrackTipSystem.getElement(0));
        aux1.setElement(1, auxGradDisplacementsState2.getElement(1, 0) * dqCrackTipSystem.getElement(1));
        aux1.setElement(2, auxGradDisplacementsState2.getElement(1, 0) * dqCrackTipSystem.getElement(0) + auxGradDisplacementsState2.getElement(0, 0) * dqCrackTipSystem.getElement(1));

        IVector aux2 = new IVector(3);

        aux2.setElement(0, -1.0 * auxEpslonState2.getElement(0) * dqCrackTipSystem.getElement(0));
        aux2.setElement(1, -1.0 * auxEpslonState2.getElement(1) * dqCrackTipSystem.getElement(0));
        aux2.setElement(2, -2.0 * auxEpslonState2.getElement(2) * dqCrackTipSystem.getElement(0));

        IVector eps_zero = aux1.add2(aux2);

        IVector b = new IVector(2);

        b.setElement(0, auxStressState2.getElement(0) * dqCrackTipSystem.getElement(0) + auxStressState2.getElement(2) * dqCrackTipSystem.getElement(1));
        b.setElement(1, auxStressState2.getElement(2) * dqCrackTipSystem.getElement(0) + auxStressState2.getElement(1) * dqCrackTipSystem.getElement(1));

        // 2) The terms from the shape functions:

        // 2-a) (DB)^T

        // IMatrix shapeFunction = shape.getShapeFunction(naturalCoords,
        // localElement);
        // final IMatrix originalDerivedShapeFunction =
        // shapeSon.getOriginalShape().getDerivedShapeFunction(naturalCoords,
        // cartesianNodalCoordsMatrix);
        // IMatrix derivedShapeFunction =
        // shape.getDerivedShapeFunction(naturalCoords, localElement);
        // IMatrix secondDerivedShapeFunction =
        // shape.getSecondDerivedShapeFunction(naturalCoords,
        // cartesianNodalCoordsMatrix);
        //
        // IMatrix matrixB =
        // analysisModel.getInternalVariablesOperator(derivedShapeFunction,
        // secondDerivedShapeFunction, shapeFunction,
        // cartesianNodalCoordsMatrix);// matrixB:
        // // 3x8
        // matrixB = degeneration.internalVariableOperatorModifier(matrixB);

        // The local element (son) call this methods to calculate the B matrix
        // of
        // the global (father) element // GMF
        IMatrix matrixB;
        IMatrix derivedShapeFunction = ((EnrichedShape) localElement.getShape()).getDerivedShapeFunction(naturalCoords, localElement);
        IMatrix secondDerivedShapeFunction = localElement.getShape().getSecondDerivedShapeFunction(naturalCoords, cN);
        IMatrix shapeFunction = ((EnrichedShape) localElement.getShape()).getShapeFunction(naturalCoords, localElement);
        matrixB = ((GFemAnalysisModel) localElement.getAnalysisModel()).getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cN);
        matrixB = localElement.getDegenerations().get(0).internalVariableOperatorModifier(matrixB);

        IMatrix matrixD = null;
        try {
          matrixD = degeneration.mountC();
        } catch (Exception e3) {
          // TODO Auto-generated catch block
          e3.printStackTrace();
        }
        IMatrix BTranspD = new IMatrix(matrixB.getNumCol(), matrixD.getNumCol());
        BTranspD.mulTransposeLeft(matrixB, matrixD);
        // dBTransp.mul(matrixC, matrixB);
        // dBTransp.transpose();

        // 2-b) LN

        // IMatrix lNtransp = this.getlN(matrixB);

        IMatrix lNtransp2 = this.getlN(localElement, degeneration);

        lNtransp2.transpose();

        // 3) Multiplying the terms from the auxiliary field and the shape
        // functions:

        IVector e1 = BTranspD.mul(eps_zero);

        IVector e2 = lNtransp2.mul(b);

        IVector e = e1.add2(e2);

        double integrationFactor = analysisModel.getIntegrationFactor(null, cN, degeneration.getGeometricProperties());
        double weight = degeneration.getRepresentation().getWeight();
        IMatrix originalDerivedShapeFunction = shapeSon.getOriginalShape().getDerivedShapeFunction(naturalCoords, cN);
        double jac = analysisModel.getJacobianTransformation(originalDerivedShapeFunction, cN);
        if (localElement.isRedefined()) {
          jac = 1.0;
        }
        double coeff = localElement.getElmCoefficient();

        // Computing vector e in the current integration point:
        e.scale(weight * jac * integrationFactor * coeff);

        // E*/2:

        double e_modified = this.getElasticModule(localElement);
        e.scale(e_modified / 2.0);

        feq.add(e);

      }
    }

    return feq;
  }

  public double getKi(Element element, int fractureMode) {
    double kI = 0.0;

    ListIterator<Element> le = ((ArrayList<Element>) element.getElementValues("LOCAL_ELEMENTS")).listIterator();
    while (le.hasNext()) {
      Element localElement = le.next();
      ListIterator<Degeneration> gns = localElement.getDegenerations().listIterator();
      GFemAnalysisModel analysisModel = (GFemAnalysisModel) localElement.getAnalysisModel();
      // EnrichedShape shape = (EnrichedShape) element.getShape();
      EnrichedShape shapeSon = (EnrichedShape) localElement.getShape();

      IMatrix cN = localElement.getLocalCartesianNodalCoordsMatrix();

      // Loop over integration points:
      while (gns.hasNext()) {
        Degeneration degeneration = gns.next();
        double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();

        // 1) The terms from the auxiliary field:
        IVector auxEpslonState2 = this.getAuxEpslonState2(localElement, naturalCoords, fractureMode); // eps_11;
        // eps_22;
        // eps_12
        IVector auxStressState2 = this.getAuxStressState2(localElement, naturalCoords, fractureMode);// sig_11;
        // sig_22;
        // sig_12
        IMatrix auxGradDisplacementsState2 = this.getAuxGradDisplacementsState2(localElement, naturalCoords, fractureMode); // [u,x1
        // u,x2];
        // [v,x1
        // v,x2]

        // Derivatives of weight function q
        IVector dqCrackTipSystem = this.getdQ(localElement, degeneration); // q,x1;
        // q,x2

        IVector aux1 = new IVector(3);

        aux1.setElement(0, auxGradDisplacementsState2.getElement(0, 0) * dqCrackTipSystem.getElement(0));
        aux1.setElement(1, auxGradDisplacementsState2.getElement(1, 0) * dqCrackTipSystem.getElement(1));
        aux1.setElement(2, auxGradDisplacementsState2.getElement(1, 0) * dqCrackTipSystem.getElement(0) + auxGradDisplacementsState2.getElement(0, 0) * dqCrackTipSystem.getElement(1));

        IVector aux2 = new IVector(3);

        aux2.setElement(0, -1.0 * auxEpslonState2.getElement(0) * dqCrackTipSystem.getElement(0));
        aux2.setElement(1, -1.0 * auxEpslonState2.getElement(1) * dqCrackTipSystem.getElement(0));
        aux2.setElement(2, -2.0 * auxEpslonState2.getElement(2) * dqCrackTipSystem.getElement(0));

        IVector eps_zero = aux1.add2(aux2);

        IVector b = new IVector(2);

        b.setElement(0, auxStressState2.getElement(0) * dqCrackTipSystem.getElement(0) + auxStressState2.getElement(2) * dqCrackTipSystem.getElement(1));
        b.setElement(1, auxStressState2.getElement(2) * dqCrackTipSystem.getElement(0) + auxStressState2.getElement(1) * dqCrackTipSystem.getElement(1));

        // 2) The terms from the shape functions:

        // 2-a) (DB)^T

        IMatrix matrixB;
        IMatrix derivedShapeFunction = ((EnrichedShape) localElement.getShape()).getDerivedShapeFunction(naturalCoords, localElement);
        IMatrix secondDerivedShapeFunction = localElement.getShape().getSecondDerivedShapeFunction(naturalCoords, cN);
        IMatrix shapeFunction = ((EnrichedShape) localElement.getShape()).getShapeFunction(naturalCoords, localElement);
        matrixB = ((GFemAnalysisModel) localElement.getAnalysisModel()).getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cN);
        matrixB = localElement.getDegenerations().get(0).internalVariableOperatorModifier(matrixB);

        IMatrix matrixD = null;
        try {
          matrixD = degeneration.mountC();
        } catch (Exception e3) {
          // TODO Auto-generated catch block
          e3.printStackTrace();
        }
        IMatrix BTranspD = new IMatrix(matrixB.getNumCol(), matrixD.getNumCol());
        BTranspD.mulTransposeLeft(matrixB, matrixD);
        // dBTransp.mul(matrixC, matrixB);
        // dBTransp.transpose();

        // 2-b) LN

//         IMatrix lNtransp = this.getlN(matrixB);

        IMatrix lNtransp = this.getlN(localElement, degeneration);

        lNtransp.transpose();

        // 3) Multiplying the terms from the auxiliary field and the shape
        // functions:

        IVector e1 = BTranspD.mul(eps_zero);

        IVector e2 = lNtransp.mul(b);

         IVector e = e1.add2(e2);
         
         IVector displ = new IVector(element.getStateVariables());
         double k = e.dot(displ);
       
        
        
        double integrationFactor = analysisModel.getIntegrationFactor(null, cN, degeneration.getGeometricProperties());
        double weight = degeneration.getRepresentation().getWeight();
        IMatrix originalDerivedShapeFunction = shapeSon.getOriginalShape().getDerivedShapeFunction(naturalCoords, cN);
        double jac = analysisModel.getJacobianTransformation(originalDerivedShapeFunction, cN);
        if (localElement.isRedefined()) {
          jac = 1.0;
        }
        double coeff = localElement.getElmCoefficient();

        // Computing vector e in the current integration point:
        k = k*weight * jac * integrationFactor * coeff;

        // E*/2:

        double e_modified = this.getElasticModule(localElement);
        k = k*(e_modified / 2.0);

        kI+= k;

      }
    }

    return kI;

  }

  public double getElasticModule(Element localElement) {

    double e_modified = 0;

    double e = (double) ((GFemElement) localElement).getElementValues(GFemElement.MATERIAL_E);
    double poisson = (double) ((GFemElement) localElement).getElementValues(GFemElement.MATERIAL_POISSON);

    if (localElement.getAnalysisModel() instanceof GFemPlaneStrain) {

      e_modified = e / (1 - poisson * poisson);
    } else {
      e_modified = e;
    }

    return e_modified;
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

  public IMatrix getlN(Element element, Degeneration deg) {

    double[] naturalCoords = deg.getRepresentation().getNaturalcoords().toDouble();

    // dG: calcular chamando o elemento filho e as coordenadas naturais do filho
    IMatrix dG = ((EnrichedShape) element.getShape()).getDerivedShapeFunction(naturalCoords, element);

    // DG matrix (considering enrichment)

    int nGl = dG.getNumCol();

    IMatrix matrixB = new IMatrix(4, nGl * 2);

    for (int i = 0; i < nGl; i++) {
      matrixB.setElement(0, (2 * i), dG.getElement(0, i)); // du/dx
      matrixB.setElement(1, ((2 * i) + 1), dG.getElement(1, i)); // dv/dx
      matrixB.setElement(2, ((2 * i)), dG.getElement(2, i)); // du/dy
      matrixB.setElement(3, ((2 * i) + 1), dG.getElement(3, i)); // dy/dy
    }

    IMatrix lN = new IMatrix(2, matrixB.getNumCol());
    lN.setRow(0, matrixB.getRowInVectorForm(0));
    lN.setRow(1, matrixB.getRowInVectorForm(1));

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

    // The rotation matrix:
    IMatrix rotationMatrix = new IMatrix(2, 2);

    NewLefmCrackGrowthByGfem crack = (NewLefmCrackGrowthByGfem) ((GFemElement) elm).getElementValues(GFemElement.CRACK);

    double theta = crack.getLastTheta0();

    rotationMatrix.setElement(0, 0, Math.cos(theta));
    rotationMatrix.setElement(0, 1, Math.sin(theta));
    rotationMatrix.setElement(1, 0, -Math.sin(theta));
    rotationMatrix.setElement(1, 1, Math.cos(theta));

    IMatrix aux = rotationMatrix.mul2(dispDerivativesGlobalMatrix);
    IMatrix dispDerivativesLocalMatrix = aux.mul2(rotationMatrix.transpose3());

    return dispDerivativesLocalMatrix;
  }

  // /**
  // * Returns the rotation matrix between the local crack tip system (x1, x2)
  // and
  // * the global coordinates system (X, Y).
  // *
  // * @author Gabriela Fonseca
  // * @return The rotation Matrix.
  // */
  // public IMatrix getRotationMatrix() {
  //
  // IMatrix rotationMatrix = new IMatrix(2, 2);
  //
  // Model globalModel =
  // this.simulationManager.getGlobalLocalDataManager().getGlobalModel();
  // NewLefmCrackGrowthByGfem crack = ((GFemModel)
  // globalModel).getDiscontinuitiesNewLefmCrack().get(0);
  //
  // double theta = crack.getLastTheta0();
  //
  // // Alterar para o angulo correto da trinca:
  //
  // rotationMatrix.setElement(0, 0, Math.cos(theta));
  // rotationMatrix.setElement(0, 1, Math.sin(theta));
  // rotationMatrix.setElement(1, 0, -Math.sin(theta));
  // rotationMatrix.setElement(1, 1, Math.cos(theta));
  //
  // return rotationMatrix;
  // }

  public IVector getAuxEpslonState2(Element element, double[] g, int n) {

    IVector auxEpslon = new IVector(3);

    NewLefmCrackGrowthByGfem crack = (NewLefmCrackGrowthByGfem) ((GFemElement) element).getElementValues(GFemElement.CRACK);

    double thetaCrack = crack.getLastTheta0();

    double poisson = (Double) ((GFemElement) element).getElementValues(GFemElement.MATERIAL_POISSON);

    double[] crackTipCoords = crack.getLastPoint().getCoords();

    // Aqui usamos o elemento filho, para transformar em coordenadas
    // cartesianas:

    double[] natCoordsInCartesian = element.getCartesianPointCoords(g).getVector();

    ArrayList<Double> geometricProperties = this.geometricProperties(crackTipCoords, natCoordsInCartesian);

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

    // double e = this.getElasticModule();
    double e = (Double) ((GFemElement) element).getElementValues(GFemElement.MATERIAL_E);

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

    NewLefmCrackGrowthByGfem crack = (NewLefmCrackGrowthByGfem) ((GFemElement) element).getElementValues(GFemElement.CRACK);

    double thetaCrack = crack.getLastTheta0();

    double poisson = (Double) ((GFemElement) element).getElementValues(GFemElement.MATERIAL_POISSON);

    double[] crackTipCoords = { crack.getLastPoint().getX(), crack.getLastPoint().getY() };

    // Aqui usamos o elemento local, para transformar em coordenadas
    // cartesianas:

    double[] natCoordsInCartesian = element.getCartesianPointCoords(g).getVector();

    ArrayList<Double> geometricProperties = this.geometricProperties(crackTipCoords, natCoordsInCartesian);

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

    double e = (Double) ((GFemElement) element).getElementValues(GFemElement.MATERIAL_E);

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

      auxGradDisplacements.setElement(0, 0, du1dr * drdx + du1dt * dtdx);// du_dx
      auxGradDisplacements.setElement(0, 1, du1dr * drdy + du1dt * dtdy);// du_dy
      auxGradDisplacements.setElement(1, 0, du2dr * drdx + du2dt * dtdx);// dv_dx
      auxGradDisplacements.setElement(1, 1, du2dr * drdy + du2dt * dtdy);// dv_dy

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

    NewLefmCrackGrowthByGfem crack = (NewLefmCrackGrowthByGfem) ((GFemElement) e).getElementValues(GFemElement.CRACK);

    double thetaCrack = crack.getLastTheta0();

    double[] crackTipCoords = { crack.getLastPoint().getX(), crack.getLastPoint().getY() };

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

    double radius = this.getRadius(element);

    ArrayList<Double> q = new ArrayList<Double>();

    // Aqui, coordenadas nodais do elemento global: usar element
    for (int i = 0; i < element.getIncidence().size(); i++) {

      // Definition of the weight function q:

      double xp = element.getIncidence().get(i).getX();
      double yp = element.getIncidence().get(i).getY();

      IPoint3d crackTipPoint = ((NewLefmCrackGrowthByGfem) ((GFemElement) element).getElementValues(GFemElement.CRACK)).getLastPoint();

      double rad = Math.sqrt(Math.pow((crackTipPoint.getX() - xp), 2) + Math.pow((crackTipPoint.getY() - yp), 2));

      if (rad <= radius) {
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
    // pois não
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

    // The rotation matrix:
    IMatrix rotationMatrix = new IMatrix(2, 2);

    double theta = ((NewLefmCrackGrowthByGfem) ((GFemElement) element).getElementValues(GFemElement.CRACK)).getLastTheta0();

    rotationMatrix.setElement(0, 0, Math.cos(theta));
    rotationMatrix.setElement(0, 1, Math.sin(theta));
    rotationMatrix.setElement(1, 0, -Math.sin(theta));
    rotationMatrix.setElement(1, 1, Math.cos(theta));

    // Rotation matrix - crack tip coordinate system:
    IVector dqCrackTipSystem = rotationMatrix.mul(dq);

    return dqCrackTipSystem;
  }

  public double getRadius(Element e) {

    // Considerando malha regular - qualquer elemento tem o mesmo tamanho do
    // elemento que contém a ponta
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

    double radiusMultiplier = (Double) ((GFemElement) e).getElementValues(GFemElement.RADIUS_MULTIPLIER);

    double radius = diameter * radiusMultiplier;

    return radius;
  }

} // end class
