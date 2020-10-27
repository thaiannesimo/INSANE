package errorEstimation;

import br.ufmg.dees.insane.analysismodel.GFemAnalysisModel;
import br.ufmg.dees.insane.analysismodel.GFemPlaneStrain;
import br.ufmg.dees.insane.analysismodel.GFemPlaneStress;
import br.ufmg.dees.insane.analysismodel.PlaneStrain;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.assembler.GFemAssembler;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementLine;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.NewLefmCrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.BranchFunctionsEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.linearalgebra.SparseMatrix;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * A class representing the ZZ-BD error estimator. Used for 2D GFEM models
 * containing a crack (class NewLEFMCrackGrowthByGFem). See "Efficient and
 * Accurate Stress Recovery Procedure and A-Posteriori Error Estimator for the
 * Stable Generalized/Extended Finite Element Method" by Lins et al (2019).
 * 
 * @author Gabriela Fonseca
 * @since October 2020
 */
public class ZZBDErrorEstimator implements RecoveryBasedErrorEstimator {

  /**
   * The assembler for error calculation.
   */
  private GFemModel model;

  /**
   * Identifies the stress component: 1 for sigma_xx, 2 for sigma_yy and 3 for
   * 3.
   */
  private int d;

  /**
   * The linear system of equations to be solved.
   */
  private final LinearEquationSystems sel = new LinearEquationSystems();

  /**
   * Identifies the solver for error calculation.
   */
  private int solverType;

  /**
   * The size of the vector X for error estimation. //GMF
   */
  private int sizeOfXerror;

  // BEGIN CONSTRUCTORS

  /**
   * The default constructor
   */
  public ZZBDErrorEstimator() {

  }

  /**
   * The constructor
   */
  public ZZBDErrorEstimator(GFemModel model, int d, int solverType) {
    this.model = model;
    this.d = d;
    this.solverType = solverType;

  }

  // END CONSTRUCTORS

  // BEGIN METHODS

  /**
   * Init the error calculation.
   * 
   * @author Gabriela Fonseca
   */
  @Override
  public void initError() {

    this.enrichWithBranchFunctions();

    // for (Node node : this.getModel().getNodesList()) {
    // ArrayList<EnrichmentType> enrich =
    // node.getArrayNodeValues(Node.ENRICHMENT_ERROR);
    //
    // if (enrich != null) {
    // for (int a = 0; a < enrich.size(); a++) {
    // System.out.println("Node " + node.getLabel() + " " +
    // enrich.get(a).getLabel());
    // }
    // }
    // }

    ((GFemModel) this.getModel()).initErrorZZBD();
    this.numberEquationsErrorZZBD();
  }

  /**
   * This method triggers the error calculation and prints the local and global
   * errors.
   * 
   * @author Gabriela Fonseca
   */
  public void calculateError() throws Exception {

    // Init the assembler
    this.initError();

    // Calculating the nodal parameters:

    System.out.println("\n Calculating nodal parameters for d=1 \n");
    this.getNodalParameters(1);

    System.out.println("\n Calculating nodal parameters for d=2 \n");
    this.getNodalParameters(2);

    System.out.println("\n Calculating nodal parameters for d=3 \n");
    this.getNodalParameters(3);

    // Calculating the global error in energy norm:

    this.getGlobalEnergyNormError();
    this.getExactGlobalEnergyNormErrorCantileverBeam();
    this.getGlobalRecoveredStressesErrorCantileverBeam();
  }

  /**
   * Returns the nodal parameters of the recovered stresses. Integer d
   * identifies the stress component.
   * 
   * @author Gabriela Fonseca
   */
  public void getNodalParameters(int d) throws Exception {

    IMatrix ad = this.getAd(d);
    IVector fd = this.getFd(d);

    sel.setBVector(fd);
    sel.setAMatrix(ad);

    // Babuska with pre-conditioned conjugate gradients
    if (this.getSolverType() == 1) {

      System.out.println("Solver type = 1 (Babuska With PCCGDiag)");

      sel.babuskaSolverWithPccgDiag(ad, fd);

    }
    // Suite Sparse
    else if (this.getSolverType() == 201) {

      System.out.println("Solver type = 201 (Suite Sparse + Babuska)");

      double[] w = new double[fd.getSize()];

      w = ((SparseMatrix) ad).babuskaSparseSolver(fd.getVector(), w);
      sel.setXVector(new IVector(w));

    }

    // Stores the nodal parameters in the model:
    this.setXErrorZZBD(sel.getXVector(), d);

  }

  /**
   * Returns the estimated error in energy norm of the element.
   * 
   * @author Gabriela Fonseca
   */
  @Override
  public double getEnergyNormError(GFemElement element) throws Exception {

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

        // 1) Getting the GFEM stresses:

        IVector stresses = sonElement.getPointDualInternalVariables(naturalCoordsSon); // filho

        // 2) Getting the recovered stresses:

        // Corrigir aqui para os elementos filhos no GL 20/10/20
        IVector recoveredStresses = this.getRecoveredStressesAtGaussPoint(element, naturalCoordsFather, cartesianCoords);

        // 3) Subtracting Sigma* - Sigma

        IVector diff = recoveredStresses.sub2(stresses);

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
   * Returns the recovered stress component at the gauss point.
   * 
   * @author Gabriela Fonseca
   */
  public IVector getRecoveredStressesAtGaussPoint(GFemElement element, double[] naturalCoordsFather, IVector cartesianCoords) {

    IVector recoveredStresses = new IVector(3);

    // The shape functions of the recovered stress field:
    IVector shapeRecov_xx = this.getShapeFunctionRecoveredStresses(element, naturalCoordsFather, cartesianCoords).get(0);
    IVector shapeRecov_yy = this.getShapeFunctionRecoveredStresses(element, naturalCoordsFather, cartesianCoords).get(1);
    IVector shapeRecov_xy = this.getShapeFunctionRecoveredStresses(element, naturalCoordsFather, cartesianCoords).get(2);

    // The nodal parameters of the recovered solution:
    IVector nodalParameters_xx = new IVector(element.getNodalParametersErrorZZBD(1));
    IVector nodalParameters_yy = new IVector(element.getNodalParametersErrorZZBD(2));
    IVector nodalParameters_xy = new IVector(element.getNodalParametersErrorZZBD(3));

    // Shape functions x nodal parameters for each stress component:
    double recoveredStress_xx = IVector.mul(shapeRecov_xx, nodalParameters_xx);
    double recoveredStress_yy = IVector.mul(shapeRecov_yy, nodalParameters_yy);
    double recoveredStress_xy = IVector.mul(shapeRecov_xy, nodalParameters_xy);

    // Setting the recovered stresses vector
    recoveredStresses.setElement(0, recoveredStress_xx);
    recoveredStresses.setElement(1, recoveredStress_yy);
    recoveredStresses.setElement(2, recoveredStress_xy);

    return recoveredStresses;
  }

  /**
   * Returns the shape function for the recovered stresses, evaluated at the
   * gauss point. Follows the incidence of the element.
   * 
   * @author Gabriela Fonseca
   */
  public ArrayList<IVector> getShapeFunctionRecoveredStresses(GFemElement element, double[] naturalCoordsFather, IVector cartesianCoords) {

    ArrayList<IVector> shapeFunctionsList = new ArrayList<IVector>(3);

    IVector shapeFunctionVector_xx = new IVector(element.getNumberOfDegreesOfFreedomError());
    IVector shapeFunctionVector_yy = new IVector(element.getNumberOfDegreesOfFreedomError());
    IVector shapeFunctionVector_xy = new IVector(element.getNumberOfDegreesOfFreedomError());

    IMatrix cN = element.getLocalCartesianNodalCoordsMatrix();

    // Getting the incidence:
    ArrayList<ElementNode> incidence = element.getIncidence();

    int numberOfNodes = incidence.size();

    double pU = 0.0;

    int aux = 0;

    IVector shapeFunctionAtGaussPoint = element.getShape().getOriginalShape().getShapeFunction(naturalCoordsFather, cN);

    for (int contNode = 0; contNode < numberOfNodes; contNode++) {

      // Current node
      Node node = incidence.get(contNode).getNode();

      // PU of the current node in the current gauss point:
      pU = shapeFunctionAtGaussPoint.getElement(contNode);

      // Getting the branch functions:

      ArrayList<EnrichmentType> enrichmentArray = node.getArrayNodeValues(Node.ENRICHMENT_ERROR);

      ArrayList<Double> g_xx = new ArrayList<Double>();
      ArrayList<Double> g_yy = new ArrayList<Double>();
      ArrayList<Double> g_xy = new ArrayList<Double>();

      double g0 = 1.0;
      g_xx.add(g0);
      g_yy.add(g0);
      g_xy.add(g0);

      if (enrichmentArray != null) {
        for (int contEnrich = 0; contEnrich < enrichmentArray.size(); contEnrich++) {

          if (enrichmentArray.get(contEnrich) instanceof BranchFunctionsEnrichment) {

            IVector gModeI = ((BranchFunctionsEnrichment) enrichmentArray.get(contEnrich)).getG1(cartesianCoords, node);
            IVector gModeII = ((BranchFunctionsEnrichment) enrichmentArray.get(contEnrich)).getG2(cartesianCoords, node);

            g_xx.add(gModeI.getElement(0));
            g_xx.add(gModeII.getElement(0));

            g_yy.add(gModeI.getElement(1));
            g_yy.add(gModeII.getElement(1));

            g_xy.add(gModeI.getElement(2));
            g_xy.add(gModeII.getElement(2));

          }
        }
      }

      // Storing pU*g in shapeFunctionVector:

      for (int m = 0; m < g_xx.size(); m++) {
        double auxShape_xx = pU * g_xx.get(m);
        double auxShape_yy = pU * g_yy.get(m);
        double auxShape_xy = pU * g_xy.get(m);

        shapeFunctionVector_xx.setElement(aux, auxShape_xx);
        shapeFunctionVector_yy.setElement(aux, auxShape_yy);
        shapeFunctionVector_xy.setElement(aux, auxShape_xy);

        aux++;
      }

    }

    shapeFunctionsList.add(shapeFunctionVector_xx);
    shapeFunctionsList.add(shapeFunctionVector_yy);
    shapeFunctionsList.add(shapeFunctionVector_xy);

    return shapeFunctionsList;
  }

  /**
   * Returns the estimated global error in energy norm.
   * 
   * @author Gabriela Fonseca
   */
  @Override
  public double getGlobalEnergyNormError() throws Exception {

    double globalError = 0.0;

    // Calculating the error in each element:
    for (Element element : this.getModel().getElementsList()) {

      double e = this.getEnergyNormError((GFemElement) element);

      // Printing the error in each element:
      // System.out.println("\n Error in element " + element.getLabel() + " = "
      // + e);

      double e2 = Math.pow(e, 2);

      // Adding the contribution of each element
      globalError += e2;

    }

    double globalErrorNorm = Math.sqrt(globalError);

    // Printing the global error
    System.out.println("\n GLOBAL ERROR = " + globalErrorNorm);

    return globalErrorNorm;
  }

  /**
   * Returns the global Ad matrix of the ZZ-BD error estimator. See "Efficient
   * and Accurate Stress Recovery Procedure and A-Posteriori Error Estimator for
   * the Stable Generalized/Extended Finite Element Method", by Lins et al.
   * (2019)
   * 
   * @author Gabriela Fonseca
   * @param d 1 for Sigma_xx, 2 for Sigma_yy, 3 for Sigma_xy
   * @return global matrix �d
   * @throws Exception
   */
  public IMatrix getAd(int d) throws Exception {

    IMatrix aD = new IMatrix(this.getSizeOfXerror(), this.getSizeOfXerror());

    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();

    while (nodes.hasNext()) { // Loop over the nodes

      Node node = nodes.next();

      int dofsError = node.getNumberOfDegreesOfFreedomErrorZZBD();

      // Getting Ad for the stress component "d":
      IMatrix nodeAd = node.getAd(this.getModel()).get(d - 1);

      PointValues equations = node.getNodeValues(Node.EQUATIONS_ERROR);

      // Adding node's Ad matrix to model's Ad matrix
      for (int i = 0; i < dofsError; i++) {
        for (int j = 0; j < dofsError; j++) {

          int a = equations.getIntPointValue(i);
          int b = equations.getIntPointValue(j);

          aD.setElement(a - 1, b - 1, aD.getElement(a - 1, b - 1) + nodeAd.getElement(i, j));

        }
      }
    }

    return (aD);
  }

  /**
   * Returns the global Fd vector of the ZZ-BD error estimator. See "Efficient
   * and Accurate Stress Recovery Procedure and A-Posteriori Error Estimator for
   * the Stable Generalized/Extended Finite Element Method", by Lins et al.
   * (2019)
   * 
   * @author Gabriela Fonseca
   * @param d 1 for Sigma_xx, 2 for Sigma_yy, 3 for Sigma_xy
   * @return global vector Fd
   * @throws Exception
   */
  public IVector getFd(int d) throws Exception {

    IVector fD = new IVector(this.getSizeOfXerror());

    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();

    while (nodes.hasNext()) { // Loop over the nodes

      Node node = nodes.next();

      int dofsError = node.getNumberOfDegreesOfFreedomErrorZZBD();

      // Getting Fd for the stress component "d":
      IVector nodeFd = node.getFd(this.getModel()).get(d - 1);

      PointValues equations = node.getNodeValues(Node.EQUATIONS_ERROR);

      // Adding node' Fd matrix to model's Fd matrix
      for (int j = 0; j < dofsError; j++) {

        int a = equations.getIntPointValue(j);

        fD.setElement(a - 1, fD.getElement(a - 1) + nodeFd.getElement(j));

      }
    }

    return (fD);
  }

  /**
   * Adds the branch functions for the recovered stresses.
   */
  public void enrichWithBranchFunctions() {

    GFemModel model = (GFemModel) this.getModel();

    // All the crack segments:
    ArrayList<NewLefmCrackGrowthByGfem> listOfCracks = model.getDiscontinuitiesNewLefmCrack();

    if (!listOfCracks.isEmpty()) {

      // The last crack segment (contains the tip) // GMF: CONSIDERANDO TRINCA
      // QUE
      // CRESCE EM UMA PONTA APENAS!
      NewLefmCrackGrowthByGfem tipSegment = listOfCracks.get(listOfCracks.size() - 1);

      BranchFunctionsEnrichment branchFunctions = new BranchFunctionsEnrichment();

      branchFunctions.setCrackTip(tipSegment.getLastPoint());
      branchFunctions.setTheta0(tipSegment.getLastTheta0());
      branchFunctions.setLabel("BranchFunction");

      for (NewLefmCrackGrowthByGfem crack : listOfCracks) {

        // The nodes to be enriched with branch functions:
        ArrayList<Node> nodesToBeEnriched = new ArrayList<Node>();

        // The nodes previously enriched with the Heaviside function:
        ArrayList<Node> nodesEnrichedWithHeaviside = crack.getEnrichedNodesByHeaviside();
        if (nodesEnrichedWithHeaviside.size() != 0) {
          for (Node aux1 : nodesEnrichedWithHeaviside) {

            if (!nodesToBeEnriched.contains(aux1)) {
              nodesToBeEnriched.add(aux1);
            }
          }
        }

        // The nodes previously enriched with crack enrichment functions:
        ArrayList<Node> nodesEnrichedWithCrackEnr = crack.getEnrichedNodesByCrackEnrLastPoint();

        if (nodesEnrichedWithCrackEnr.size() != 0) {

          for (Node aux2 : nodesEnrichedWithCrackEnr) {
            if (!nodesToBeEnriched.contains(aux2)) {
              nodesToBeEnriched.add(aux2);
            }
          }
        }

        // // Raio de enriquecimento = 2 h:
        //
        // ArrayList<Element> radiusElements = new ArrayList<Element>();
        // double diameter =
        // this.getDiameter(this.getModel().getElementsList().get(0));
        // // Diametro
        // // de
        // // 1
        // // elemento
        // // qualquer
        // double radius = 2 * diameter;
        //
        // for (Element element :
        // this.getModel().getElementsList()) {
        //
        // for (int i = 0; i < element.getIncidence().size(); i++) {
        //
        // double xp = element.getIncidence().get(i).getX();
        // double yp = element.getIncidence().get(i).getY();
        //
        // double rad = Math.sqrt(Math.pow((tipSegment.getLastPoint().getX() -
        // xp), 2) + Math.pow((tipSegment.getLastPoint().getY() - yp), 2));
        //
        // if (rad <= radius) {
        // radiusElements.add(element);
        // break;
        // }
        // }
        // }
        //
        // // Percorre radiusElements:
        //
        // for (Element element : radiusElements) {
        // ArrayList<ElementNode> inc = element.getIncidence();
        //
        // for (int k = 0; k < inc.size(); k++) {
        // Node n = inc.get(k).getNode();
        // if (!nodesToBeEnriched.contains(n)) {
        // nodesToBeEnriched.add(n);
        // }
        //
        // }
        // }

        for (Node node : nodesToBeEnriched) {

          // Adds the branch functions:

          if (node.nodeValuesContainsKey(Node.ENRICHMENT_ERROR)) {

            ArrayList<EnrichmentType> newEnrichment = new ArrayList<EnrichmentType>();
            newEnrichment.add(branchFunctions);
            node.setNodeValues(Node.ENRICHMENT_ERROR, newEnrichment);

          } else {
            ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();
            enrich.add(branchFunctions);
            node.setNodeValues(Node.ENRICHMENT_ERROR, enrich);
          }

          // Includes DOFLabels
          if (node.nodeValuesContainsKey(Node.DOF_LABELS_ERROR)) {
            ((StringPointValues) node.getNodeValues().get(Node.DOF_LABELS_ERROR)).addPointValue("D1");
            ((StringPointValues) node.getNodeValues().get(Node.DOF_LABELS_ERROR)).addPointValue("D2");
          } else {
            StringPointValues spv = new StringPointValues();
            spv.addPointValue("D0");
            spv.addPointValue("D1");
            spv.addPointValue("D2");

            node.setNodeValues(Node.DOF_LABELS_ERROR, spv);
          }

        }
      }
    }
  }

  /**
   * Returns the diameter of the element
   * 
   * @param e
   * @return
   */
  public double getDiameter(Element e) {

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

    return diameter;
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
   * Sets the nodal parameters of the recovered solution by the ZZ-BD error
   * estimator.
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
        node.getNodeValues(Node.NODAL_PARAM_ZZBD_1).setPointValueAsDouble(tempStateVariable);
      } else if (d == 2) {
        node.getNodeValues(Node.NODAL_PARAM_ZZBD_2).setPointValueAsDouble(tempStateVariable);
      } else if (d == 3) {
        node.getNodeValues(Node.NODAL_PARAM_ZZBD_3).setPointValueAsDouble(tempStateVariable);
      }

    }
  }
  // END METHODS

  // BEGIN GETTERS AND SETTERS

  public int getD() {
    return d;
  }

  public void setD(int d) {
    this.d = d;
  }

  public LinearEquationSystems getSel() {
    return sel;
  }

  public int getSolverType() {
    return solverType;
  }

  public void setSolverType(int solverType) {
    this.solverType = solverType;
  }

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

  /**
   * Returns the exact error in energy norm of the element. Cantilever beam:
   * Lins et al. 2019
   * 
   * @author Gabriela Fonseca
   */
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

        IVector stresses = sonElement.getPointDualInternalVariables(naturalCoordsSon); // filho

        // 2) Getting the exact stresses:

        // Corrigindo o eixo y para a equação das tensões:
        double x = cartesianCoords.getElement(0);
        double y = cartesianCoords.getElement(1) - 0.5;

        double sigma_xx = 12.0 * x * y;
        double sigma_yy = 0.0;
        double sigma_xy = 1.5 - 6 * y * y;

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

    // Printing the global error
    System.out.println("\n EXACT GLOBAL ERROR = " + globalErrorNorm);

    return globalErrorNorm;
  }

  /**
   * Returns the exact error of the recovered stresses.
   * 
   * @author Gabriela Fonseca
   */
  public double getRecoveredStressesErrorCantileverBeam(GFemElement element) throws Exception {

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

        // 2) Getting the recovered stresses:

        IVector recoveredStresses = this.getRecoveredStressesAtGaussPoint(element, naturalCoordsFather, cartesianCoords);

        // 2) Getting the exact stresses:

        // Corrigindo o eixo y para a equação das tensões:
        double x = cartesianCoords.getElement(0);
        double y = cartesianCoords.getElement(1) - 0.5;

        double sigma_xx = 12.0 * x * y;
        double sigma_yy = 0.0;
        double sigma_xy = 1.5 - 6 * y * y;

        IVector exactStresses = new IVector(3);
        exactStresses.setElement(0, sigma_xx);
        exactStresses.setElement(1, sigma_yy);
        exactStresses.setElement(2, sigma_xy);

        // 3) Subtracting Sigma* - Sigma

        IVector diff = exactStresses.sub2(recoveredStresses);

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
   * Global error of the recovered stresses. See Lins et al (2019).
   */
  public double getGlobalRecoveredStressesErrorCantileverBeam() throws Exception {

    double globalError = 0.0;

    // Calculating the error in each element:
    for (Element element : this.getModel().getElementsList()) {

      double e = this.getRecoveredStressesErrorCantileverBeam((GFemElement) element);

      // Printing the error in each element:
      // System.out.println("\n Exact Error in element " + element.getLabel() +
      // " = " + e);

      double e2 = Math.pow(e, 2);

      // Adding the contribution of each element
      globalError += e2;

    }

    double globalErrorNorm = Math.sqrt(globalError);

    // Printing the global error
    System.out.println("\n GLOBAL ERROR OF THE RECOVERED STRESSES  = " + globalErrorNorm);

    return globalErrorNorm;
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
} // end class
