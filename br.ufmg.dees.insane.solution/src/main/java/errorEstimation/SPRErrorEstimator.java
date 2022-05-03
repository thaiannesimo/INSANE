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

  public double getEstimatedErrorEnergyNorm() {

    double globalError = 0.0;

    // Calculating the error in each element:
    for (Element element : this.getModel().getElementsList()) {

      double elementError = 0.0;
      try {
        elementError = this.getElementEstimatedEnergyNormError((GFemElement) element);
      } catch (Exception e) {
        e.printStackTrace();
      }
      double e2 = Math.pow(elementError, 2.0);

      globalError += e2;

    }

    // Error norm:
    double globalErrorNorm = Math.sqrt(globalError);

    System.out.println("GLOBAL ESTIMATED ERROR = " + globalErrorNorm);
    return globalErrorNorm;
  }

  public double getElementEstimatedEnergyNormError(GFemElement element) throws Exception {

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
        // The local element must call this method, with its natural
        // coordinates.
        IVector stresses = null;
        if (this.getModel().isDualProblem() && this.enrichedGlobalProblem) {
          stresses = sonElement.getPointDualInternalVariablesDualEnriched(naturalCoordsSon);
        } else {

          stresses = sonElement.getPointDualInternalVariables(naturalCoordsSon);
        }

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

        // Computing the error in energy norm:

        double tempEnergyNormError = IVector.mul(diff, cxDiff);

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

    // Estimated error:
    energyError = Math.sqrt(energyError);

     element.setElementValues(GFemElement.ERROR_ZZBD, energyError);

     element.setEstimatedErrorZZBD(energyError);

    // Used in the post processor:

     DoublePointValues aux = new DoublePointValues();
    
     aux.addDoublePointValue(0, energyError);
    
     for (ElementNode n : element.getIncidence()) {
     n.setElementNodeValues(ElementNode.ERROR_ENERGY_NORM, aux);
     }

    return energyError;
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
    IVector shapeFunction = element.getShape().getOriginalShape().getShapeFunction(naturalCoordsFather, element.getCartesianNodalCoordsMatrix());

    // IVector nodalValuesXX = this.getNodalValuesRecoveredStresses(element, 1);
    // IVector nodalValuesYY = this.getNodalValuesRecoveredStresses(element, 2);
    // IVector nodalValuesXY = this.getNodalValuesRecoveredStresses(element, 3);

    for (int i = 0; i < element.getIncidence().size(); i++) {

      Node node = element.getIncidence().get(i).getNode();

      IVector p = new IVector(4);
      p.setElement(0, 1.0);
      p.setElement(1, cartesianCoords.getElement(0));
      p.setElement(2, cartesianCoords.getElement(1));
      p.setElement(3, cartesianCoords.getElement(0) * cartesianCoords.getElement(1));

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

      double sigmaP_xx = p.dot(a_xxVector);
      double sigmaP_yy = p.dot(a_yyVector);
      double sigmaP_xy = p.dot(a_xyVector);

      double singularValueXX = 0.0;
      double singularValueYY = 0.0;
      double singularValueXY = 0.0;

      double nodeShapeFunction = shapeFunction.getElement(i);

      // Checking if the node is enriched with crack functions:
      if (node.nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {
        if (!node.getArrayNodeValues(Node.ENRICHMENT_TYPE).isEmpty()) {
          for (EnrichmentType enrich : node.getArrayNodeValues(Node.ENRICHMENT_TYPE)) {
            if (enrich instanceof CrackEnrichmentMode1 || enrich instanceof CrackEnrichmentMode2 || enrich instanceof GlobalLocalEnrichment ||  enrich instanceof StableEnrichmentType) {

              // Getting the singular stress field:
              IVector singularStresses = this.getSingularStressField(cartesianCoords);

              singularValueXX = singularStresses.getElement(0);
              singularValueYY = singularStresses.getElement(1);
              singularValueXY = singularStresses.getElement(2);
              break;
            }
          }
        }
      }

      double recoveredStressXX = nodeShapeFunction * (sigmaP_xx + singularValueXX);
      double recoveredStressYY = nodeShapeFunction * (sigmaP_yy + singularValueYY);
      double recoveredStressXY = nodeShapeFunction * (sigmaP_xy + singularValueXY);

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

      IVector pNode = new IVector(4);
      pNode.setElement(0, 1.0);
      pNode.setElement(1, xNode);
      pNode.setElement(2, yNode);
      pNode.setElement(3, xNode * yNode);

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

      double sigma_xxNode = pNode.dot(a_xxVector);
      double sigma_yyNode = pNode.dot(a_yyVector);
      double sigma_xyNode = pNode.dot(a_xyVector);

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

     return this.getRecoveredSmoothStressesAtGaussPoint(element,
     naturalCoordsFather, cartesianCoords);
//    return this.getRecoveredSmoothStressesAtGaussPointNodes(element, naturalCoordsFather, cartesianCoords);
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

    double estError = this.getEstimatedErrorEnergyNorm();

    if (this.asymptoticProblem) {

      // Exact global error:
      double globalExactNorm = this.getGlobalExactEnergyNormError();
      System.out.println("EXACT GLOBAL ERROR = " + globalExactNorm);

      // Effectivity index:

      double theta = estError / globalExactNorm;
      System.out.println("EFFECTIVITY INDEX = " + theta);
      this.setEffectivityIndex(theta);

      // // Local effectivity index:
      // this.calculateDIndex();

    }

  }

  public IMatrix assembleA(Node node) {

    ArrayList<Element> cloudElements = this.getNodeCloud(node);
    IMatrix a = new IMatrix(4, 4);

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

          double x = cartesianCoords.getElement(0);
          double y = cartesianCoords.getElement(1);
          double xy = x * y;

          IMatrix pTransp = new IMatrix(4, 1);
          pTransp.setElement(0, 0, 1.0);
          pTransp.setElement(1, 0, x);
          pTransp.setElement(2, 0, y);
          pTransp.setElement(3, 0, xy);

          IMatrix p = new IMatrix(1, 4);
          p.setElement(0, 0, 1.0);
          p.setElement(0, 1, x);
          p.setElement(0, 2, y);
          p.setElement(0, 3, xy);

          IMatrix a_aux = new IMatrix(4, 4);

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

    IVector b_xx = new IVector(4);
    IVector b_yy = new IVector(4);
    IVector b_xy = new IVector(4);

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

          double x = cartesianCoords.getElement(0);
          double y = cartesianCoords.getElement(1);
          double xy = x * y;

          IVector p = new IVector(4);
          p.setElement(0, 1.0);
          p.setElement(1, x);
          p.setElement(2, y);
          p.setElement(3, xy);

          IVector aproxStresses = null;
          if (this.getModel().isDualProblem() && this.enrichedGlobalProblem) {
            // Aqui eu passo o global dual para ter acesso às tensões:
            try {
              aproxStresses = localCloudElement.getPointDualInternalVariablesDualEnriched(naturalCoordsSon);
            } catch (Exception e) {
              // TODO Auto-generated catch block
              e.printStackTrace();
            }
          } else {

            try {
              aproxStresses = localCloudElement.getPointDualInternalVariables(naturalCoordsSon);
            } catch (Exception e) {
              // TODO Auto-generated catch block
              e.printStackTrace();
            }
          }

          IVector smoothStresses = aproxStresses;

          // Checking if the node is enriched with crack functions:
          if (node.nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {
            if (!node.getArrayNodeValues(Node.ENRICHMENT_TYPE).isEmpty()) {
              for (EnrichmentType enrich : node.getArrayNodeValues(Node.ENRICHMENT_TYPE)) {
                if (enrich instanceof CrackEnrichmentMode1 || enrich instanceof CrackEnrichmentMode2 || enrich instanceof GlobalLocalEnrichment || enrich instanceof StableEnrichmentType) {

                  // Getting the singular stress field:
                  IVector singularStresses = this.getSingularStressField(cartesianCoords);

                  // Calculatin the smooth stress field:
                  smoothStresses = aproxStresses.sub2(singularStresses);
                  break;
                }
              }
            }
          }

          IVector b_aux_xx = new IVector(4);
          IVector b_aux_xy = new IVector(4);
          IVector b_aux_yy = new IVector(4);

          b_aux_xx = p.scale2(smoothStresses.getElement(0));
          b_aux_yy = p.scale2(smoothStresses.getElement(1));
          b_aux_xy = p.scale2(smoothStresses.getElement(2));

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

  public IVector getSingularStressField(IVector cartesianCoords) {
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

    double constant1 = kI / (Math.sqrt(2.0 * Math.PI * r));
    double constant2 = kII / (Math.sqrt(2.0 * Math.PI * r));

    // Stress components for mode I:

    double sigma_xx = constant1 * cos * (1.0 - sin * Math.sin(1.5 * theta)) - constant2 * (sin * (2.0 + cos * Math.cos(1.5 * theta)));
    double sigma_yy = constant1 * cos * (1.0 + sin * Math.sin(1.5 * theta)) + constant2 * (sin * cos * Math.cos(1.5 * theta));
    double sigma_xy = constant1 * cos * (sin * Math.cos(1.5 * theta)) + constant2 * (cos * (1.0 - sin * Math.sin(1.5 * theta)));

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
      node.getNodeValues(Node.NODAL_PARAM_SPR_1).setPointValueAsDouble(a);
    } else if (d == 2) {
      node.getNodeValues(Node.NODAL_PARAM_SPR_2).setPointValueAsDouble(a);
    } else if (d == 3) {
      node.getNodeValues(Node.NODAL_PARAM_SPR_3).setPointValueAsDouble(a);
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
  public double getGlobalExactEnergyNormError() throws Exception {

    double globalError = 0.0;

    // Calculating the error in each element:
    for (Element element : this.getModel().getElementsList()) {

      double elementNorm = this.getElementExactEnergyNormError((GFemElement) element);

      // Printing the error in each element:
      // System.out.println(" Exact Error in element " + element.getLabel() +
      // " = " + e);

      double e2 = Math.pow(elementNorm, 2.0);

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
  public double getElementExactEnergyNormError(GFemElement element) throws Exception {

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

        IVector stresses = null;
        if (this.getModel().isDualProblem() && this.enrichedGlobalProblem) {
          stresses = sonElement.getPointDualInternalVariablesDualEnriched(naturalCoordsSon);
        } else {

          stresses = sonElement.getPointDualInternalVariables(naturalCoordsSon);
        }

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

    DoublePointValues aux = new DoublePointValues();

    aux.addDoublePointValue(0, energyNormError);

    for (ElementNode n : element.getIncidence()) {
      n.setElementNodeValues(ElementNode.EXACT_ERROR, aux);
    }

    element.setElementValues(GFemElement.EXACT_ERROR, energyNormError);

    return energyNormError;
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
    double XcrackTip = 0.5;
    double YcrackTip = 0.5;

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

  // END CONSTRUCTORS

  // BEGIN METHODS

}
