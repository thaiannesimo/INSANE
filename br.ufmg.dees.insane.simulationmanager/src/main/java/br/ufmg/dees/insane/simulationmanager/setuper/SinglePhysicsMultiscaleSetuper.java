package br.ufmg.dees.insane.simulationmanager.setuper;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.PhaseFieldStaggeredAnalysisModel;
import br.ufmg.dees.insane.assembler.FemAssembler;
import br.ufmg.dees.insane.assembler.PhaseFieldFemAssembler;
import br.ufmg.dees.insane.conditions.Conditions;
import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.initialconditions.InitialConditionSet;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldMacroscaleConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldStaggeredConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.MultiscaleDegeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementLine;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.simulationmanager.MultiscaleSimulationManager;
import br.ufmg.dees.insane.simulationmanager.SimulationManager;
import br.ufmg.dees.insane.simulationmanager.datamanager.MultiscaleDataManager;
import br.ufmg.dees.insane.simulationmanager.setuper.boundarygetter.BoundaryGetter;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.statevarboundaryconditions.StateVariableBoundaryConditionCombination;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.linearalgebra.solver.Solver.SolverType;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.ListIterator;

public class SinglePhysicsMultiscaleSetuper extends SinglePhysicsSetuper {

  private static final long serialVersionUID = 1L;

  private boolean useFluctuation;
  private boolean useSelectiveHomogenization;
  private boolean fixPhaseFieldOnBoundary;
  private double pfLimit;
  private double shaoLimit;

  @Override
  protected void applyStateVarBoundaryCondition(Model model, StateVariableBoundaryConditionCombination svbcc, double time) {
    // TODO Auto-generated method stub

  }

  @Override
  public void resetToDefaultValues(Model model) {

    if (model instanceof FemModel) {
      SinglePhysicsFemSetuper setuper = new SinglePhysicsFemSetuper();
      setuper.resetToDefaultValues(model);
      for (Node node : model.getNodesList()) {
        DoublePointValues defValues = (DoublePointValues) node.getNodeValues(Node.EQUILIBRIUM_ADDITIONAL_STATE_VARIABLE);
        node.setNodeValues(Node.ADDITIONAL_STATE_VARIABLE, new DoublePointValues(defValues));
      }
    }

  }

  public void resetPfToDefaultValues(Model model) {

    if (model instanceof FemModel) {
      for (Node node : model.getNodesList()) {
        DoublePointValues defValues = (DoublePointValues) node.getNodeValues(Node.EQUILIBRIUM_ADDITIONAL_STATE_VARIABLE);
        node.setNodeValues(Node.ADDITIONAL_STATE_VARIABLE, new DoublePointValues(defValues));
      }
    }

  }

  public void resetDpToDefaultValues(Model model) {
    if (model instanceof FemModel) {
      for (Node node : model.getNodesList()) {
        DoublePointValues defValues = (DoublePointValues) node.getNodeValues(Node.EQUILIBRIUM_STATE_VARIABLE);
        node.setNodeValues(Node.STATE_VARIABLE, new DoublePointValues(defValues));
      }
    }

  }

  public void resetHomogenizationFlagToDefaultValues(Model model) {
    if (model instanceof FemModel) {
      for (Element element : model.getElementsList()) {
        element.setHomogenizationFlag(element.isLastEquilibriumHomogenizationFlag());
      }
    }

  }

  @Override
  public void applyBoundaryConditions(Model model, Solution solution, Conditions conditions, String stateVarBcId, String dualVarBcId) {
    if (model instanceof FemModel) {
      SinglePhysicsFemSetuper setuper = new SinglePhysicsFemSetuper();
      setuper.applyBoundaryConditions(model, solution, conditions, stateVarBcId, dualVarBcId);
    }

  }

  @Override
  public void applyStateVarBoundaryCondition(Model model, StateVariableBoundaryConditionCombination svbcc) {
    if (model instanceof FemModel) {
      SinglePhysicsFemSetuper setuper = new SinglePhysicsFemSetuper();
      setuper.applyStateVarBoundaryCondition(model, svbcc);
    }

  }

  @Override
  public void applyInitialCondition(Model model, InitialConditionSet ics) {
    // TODO Auto-generated method stub

  }

  /**
   * Homogenize RVE information, saved in constitutive variables.
   * 
   * @param model The model to be homogenized
   * @param center The center of the model
   * @return The homogenized vector.
   */
  public static IVector getHomogenizedRveDwDnablaPhiVector(Model model, IPoint3d center) {
    int vectorSize = ((IVector) model.getElementsList().get(0).getDegenerations().get(0).getRepresentation().getConstitutiveVariables(PhaseFieldMacroscaleConstitutiveModel.DW_DNABLAPHI)).getSize();
    IVector integrating = new IVector(vectorSize);
    integrating.zero();

    double totalVolume = 0.0;

    for (Element e : model.getElementsList()) {
      if (!e.isHomogenizationFlag()) {
        continue;
      }
      totalVolume += e.getVolume();
      Shape shape = e.getShape();
      IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
      AnalysisModel analysisModel = e.getAnalysisModel();

      ListIterator<Degeneration> iterator = e.getDegenerations().listIterator();
      while (iterator.hasNext()) {
        Degeneration dg = iterator.next();
        double[] naturalCoords = dg.getRepresentation().getNaturalcoords().toDouble();
        IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);

        IVector dwdnablaphi = (IVector) dg.getRepresentation().getConstitutiveVariables(PhaseFieldMacroscaleConstitutiveModel.DW_DNABLAPHI);
        double dwdphi = (double) dg.getRepresentation().getConstitutiveVariables(PhaseFieldMacroscaleConstitutiveModel.DW_DPHI);

        IPoint3d point = dg.getRepresentation().getCartesianCoords();
        IVector x = new IVector(2);
        x.setElement(0, point.getX() - center.getX());
        x.setElement(1, point.getY() - center.getY());

        IVector aux = x.scaleVector(dwdphi);
        aux.add(dwdnablaphi);

        double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, dg.getGeometricProperties());
        double weight = dg.getRepresentation().getWeight();
        double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
        double coeff = e.getElmCoefficient();
        aux = aux.scale2(weight * jac * intFactor * coeff);

        integrating.add(aux);
      }
    }
    return integrating.scale2(1.0 / totalVolume);
  }

  /**
   * Homogenize RVE information, saved in constitutive variables.
   * 
   * @param model The model to be homogenized
   * @param center The center of the model
   * @return The homogenized vector.
   */
  public static IVector getHomogenizedQVector(Model model, IPoint3d center) {
    int vectorSize = ((IVector) model.getElementsList().get(0).getDegenerations().get(0).getRepresentation().getConstitutiveVariables(PhaseFieldMacroscaleConstitutiveModel.DW_DNABLAPHI)).getSize();
    IVector integrating = new IVector(vectorSize);
    integrating.zero();

    double totalVolume = 0.0;

    for (Element e : model.getElementsList()) {
      if (!e.isHomogenizationFlag()) {
        continue;
      }
      totalVolume += e.getVolume();
      Shape shape = e.getShape();
      IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
      AnalysisModel analysisModel = e.getAnalysisModel();

      ListIterator<Degeneration> iterator = e.getDegenerations().listIterator();
      while (iterator.hasNext()) {
        Degeneration dg = iterator.next();
        double[] naturalCoords = dg.getRepresentation().getNaturalcoords().toDouble();
        IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);

        double dwdphi = (double) dg.getRepresentation().getConstitutiveVariables(PhaseFieldMacroscaleConstitutiveModel.DW_DPHI);

        IPoint3d point = dg.getRepresentation().getCartesianCoords();
        IVector x = new IVector(2);
        x.setElement(0, point.getX() - center.getX());
        x.setElement(1, point.getY() - center.getY());

        IVector aux = x.scaleVector(dwdphi);

        double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, dg.getGeometricProperties());
        double weight = dg.getRepresentation().getWeight();
        double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
        double coeff = e.getElmCoefficient();
        aux = aux.scale2(weight * jac * intFactor * coeff);

        integrating.add(aux);
      }
    }
    return integrating.scale2(1.0 / totalVolume);
  }

  /**
   * Homogenize RVE information, saved in constitutive variables.
   * 
   * @param model The model to be homogenized
   * @param key The key of the value, in constitutive variables
   * @return The homogenized vector.
   */
  public static IVector getHomogenizedRVEVector(Model model, String key) {
    int vectorSize = ((IVector) model.getElementsList().get(0).getDegenerations().get(0).getRepresentation().getConstitutiveVariables(key)).getSize();
    IVector integrating = new IVector(vectorSize);
    integrating.zero();

    double totalVolume = 0.0;

    for (Element e : model.getElementsList()) {
      if (!e.isHomogenizationFlag()) {
        continue;
      }
      totalVolume += e.getVolume();
      Shape shape = e.getShape();
      IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
      AnalysisModel analysisModel = e.getAnalysisModel();

      ListIterator<Degeneration> iterator = e.getDegenerations().listIterator();
      while (iterator.hasNext()) {
        Degeneration dg = iterator.next();
        double[] naturalCoords = dg.getRepresentation().getNaturalcoords().toDouble();
        IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);

        IVector cv = (IVector) dg.getRepresentation().getConstitutiveVariables(key);

        double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, dg.getGeometricProperties());
        double weight = dg.getRepresentation().getWeight();
        double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
        double coeff = e.getElmCoefficient();
        cv = cv.scale2(weight * jac * intFactor * coeff);

        integrating.add(cv);
      }
    }
    return integrating.scale2(1.0 / totalVolume);
  }

  /**
   * Homogenize RVE information, saved in constitutive variables.
   * 
   * @param model The model to be homogenized
   * @param key The key of the value, in constitutive variables
   * @return The homogenized scalar.
   */
  public static double getHomogenizedRVEScalar(Model model, String key) {
    double integrating = 0.0;
    double totalVolume = 0.0;
    for (Element e : model.getElementsList()) {
      if (!e.isHomogenizationFlag()) {
        continue;
      }
      totalVolume += e.getVolume();
      Shape shape = e.getShape();
      IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
      AnalysisModel analysisModel = e.getAnalysisModel();

      ListIterator<Degeneration> iterator = e.getDegenerations().listIterator();
      while (iterator.hasNext()) {
        Degeneration dg = iterator.next();
        double[] naturalCoords = dg.getRepresentation().getNaturalcoords().toDouble();
        IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);

        double cv = (double) dg.getRepresentation().getConstitutiveVariables(key);

        double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, dg.getGeometricProperties());
        double weight = dg.getRepresentation().getWeight();
        double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
        double coeff = e.getElmCoefficient();
        cv = cv * weight * jac * intFactor * coeff;

        integrating += cv;
      }
    }
    return integrating / totalVolume;
  }

  /**
   * Get the displacement to be applied in boundary.
   * 
   * @param am The analysis model.
   * @param e The homogenized strains vector.
   * @param boundaryPoint The boundary point.
   * @param referencePoint The reference point.
   * @return The displacement of a point.
   */
  public IVector getBoundaryDisplacement(AnalysisModel am, IVector e, IPoint3d boundaryPoint, IPoint3d referencePoint) {
    IMatrix eMatrix = am.getActiveInternalVariablesTensor(e);

    IMatrix eMatrixRed = new IMatrix(2, 2);
    eMatrix.copySubMatrix(0, 0, 2, 2, 0, 0, eMatrixRed);

    IVector x = new IVector(am.getDominion());
    for (int i = 0; i < x.getSize(); i++) {
      x.setElement(i, boundaryPoint.getCoords()[i] - referencePoint.getCoords()[i]);
    }
    IVector disp = eMatrixRed.mul(x);
    return disp;
  }

  /**
   * Get the boundary phase-field.
   * 
   * @param am The analysis model.
   * @param homogenizedPhi The homogenized phase-field variable.
   * @param homogenizedNablaPhi The homogenized phase-field gradient.
   * @param boundaryPoint The boundary point.
   * @param referencePoint The reference point.
   * @return The homogenized phase-field.
   */
  public double getBoundaryPhaseField(AnalysisModel am, double homogenizedPhi, IVector homogenizedNablaPhi, IPoint3d boundaryPoint, IPoint3d referencePoint) {
    IVector x = new IVector(am.getDominion());
    for (int i = 0; i < x.getSize(); i++) {
      x.setElement(i, boundaryPoint.getCoords()[i] - referencePoint.getCoords()[i]);
    }
    double phi = homogenizedPhi + homogenizedNablaPhi.dot(x);
    return phi;
  }

  /**
   * Returns the boundary nodes of the model.
   * 
   * @param model The model.
   * @return Array list with the boundary nodes.
   */
  public static ArrayList<Node> getBoundaryNodes(Model model) {
    BoundaryGetter bg = new BoundaryGetter();
    for (Element e : model.getElementsList()) {
      ArrayList<ElementLine> lines = e.getShape().getLines(e.getIncidence());
      for (ElementLine line : lines) {
        var startNode = line.getNodes().get(0).getNode();
        var endNode = line.getNodes().get(1).getNode();
        bg.insertEdge(startNode, endNode);
      }
    }
    return bg.getBoundaryNodes();
  }

  /**
   * Returns the boundary nodes of the model.
   * 
   * @param model The model.
   * @return Array list with the boundary nodes.
   */
  public static ArrayList<Node> getSelectiveHomogenizationBoundaryNodes(Model model) {
    BoundaryGetter bg = new BoundaryGetter();
    for (Element e : model.getElementsList()) {

      if (!e.isHomogenizationFlag()) {
        continue;
      }

      ArrayList<ElementLine> lines = e.getShape().getLines(e.getIncidence());
      for (ElementLine line : lines) {
        var startNode = line.getNodes().get(0).getNode();
        var endNode = line.getNodes().get(1).getNode();
        bg.insertEdge(startNode, endNode);
      }
    }
    return bg.getBoundaryNodes();
  }

  /**
   * Returns the homogenized phase-field microscale constitutive matrix. See
   * Schröder, J. (2014). A numerical two-scale homogenization scheme: the
   * FE2-method. In: Schröder, J., Hackl, K. (eds) Plasticity and Beyond. CISM
   * International Centre for Mechanical Sciences, vol 550. Springer, Vienna.
   * https://doi.org/10.1007/978-3-7091-1625-8_1
   * 
   * @param microModel The microscale model.
   * @param solution The solution.
   * @return Homogenized constitutive matrix.
   * @throws Exception
   */
  public IMatrix getHomogenizedPfConstitutiveMatrix(Model microModel, Solution solution) throws Exception {

    // IMatrix F = getPfStiffnessMatrixFluctuation(microModel, solution);
    // IMatrix C = getPfTaylorHomogenizedConstitutiveMatrix(microModel);
    // return C.sub2(F);

    IMatrix C = getPfTaylorHomogenizedConstitutiveMatrix(microModel);
    return C;

  }

  /**
   * Returns the phase-field fluctuation of the stiffness matrix.
   * 
   * @param microModel The micro model.
   * @param solution The solution.
   * @return The stiffness matrix fluctuation.
   * @throws Exception
   */
  public IMatrix getPfStiffnessMatrixFluctuation(Model microModel, Solution solution) throws Exception {

    IMatrix l = getPfReducedLMatrix(microModel, solution);
    IMatrix k = ((PhaseFieldFemAssembler) solution.getAssembler()).getPfIncrementalCuu();

    // k = new IMatrix(k);
    // k = k.inverseJama();
    //
    // IMatrix ans = new IMatrix(l);
    // ans.transpose();
    // ans.mul(k);
    // ans.mul(l);
    // ans.scale(1.0 / getVolume(microModel));
    // return ans;

    IMatrix d = getD(k, l);

    IMatrix fluctuation = l.transpose3();
    fluctuation.mul(d);
    fluctuation.scale(1 / getVolume(microModel));

    return fluctuation;
  }

  public IMatrix getPfReducedLMatrix(Model microModel, Solution solution) throws Exception {
    PhaseFieldFemAssembler assembler = (PhaseFieldFemAssembler) solution.getAssembler();
    IMatrix reduced = new IMatrix(assembler.getSizeOfXufi(), 3);
    ListIterator<Element> elements = microModel.getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = assembler.getPfElementEquations(element);
      IMatrix l = getElementPfLMatrix(element);
      for (int i = 0; i < l.getNumRow(); i++) {
        int a = redEquations[i];
        if (a > 0) {
          IVector v = l.getRowInVectorForm(i);
          reduced.setRow(a - 1, reduced.getRowInVectorForm(a - 1).add2(v));
        }
      }
    }
    return (reduced);
  }

  /**
   * Returns the homogenized microscale constitutive matrix. See Schröder, J.
   * (2014). A numerical two-scale homogenization scheme: the FE2-method. In:
   * Schröder, J., Hackl, K. (eds) Plasticity and Beyond. CISM International
   * Centre for Mechanical Sciences, vol 550. Springer, Vienna.
   * https://doi.org/10.1007/978-3-7091-1625-8_1
   * 
   * @param microModel The microscale model.
   * @param solution The solution.
   * @return Homogenized constitutive matrix.
   * @throws Exception
   */
  public IMatrix getHomogenizedConstitutiveMatrix(Model microModel, Solution solution) throws Exception {
    IMatrix C = getTaylorHomogenizedConstitutiveMatrix(microModel);

    if (this.useFluctuation) {
      IMatrix F = getStiffnessMatrixFluctuation(microModel, solution);
      C.add(F);
    }
    return C;
  }

  /**
   * Returns the fluctuation of the stiffness matrix.
   * 
   * @param microModel The micro model.
   * @param solution The solution.
   * @return The stiffness matrix fluctuation.
   * @throws Exception
   */
  public IMatrix getStiffnessMatrixFluctuation(Model microModel, Solution solution) throws Exception {

    IMatrix l = getReducedLMatrix(microModel, solution);
    IMatrix k = solution.getAssembler().getCuu();

    IMatrix d = getD(k, l);

    IMatrix fluctuation = l.transpose3();
    fluctuation.mul(d);
    fluctuation.scale(1 / getVolume(microModel));

    return fluctuation;
  }

  /**
   * Returns matrix D to calculate the fluctuation of constitutive tensor in
   * homogenization process.
   * 
   * @param cuu The constitutive matrix.
   * @param l Matrix L.
   * @return D matrix.
   */
  private IMatrix getD(IMatrix cuu, IMatrix l) {
    IMatrix d = new IMatrix(l.getNumRow(), l.getNumCol());
    LinearEquationSystems sel = new LinearEquationSystems(SolverType.SuiteSparse);

    // Calculating d1
    IVector l1 = l.getColumn(0);
    sel.setSystem(cuu, l1);
    sel.solveEquations();
    IVector d1 = sel.getXVector();
    d.setColumn(0, d1);

    // Calculating d2
    IVector l2 = l.getColumn(1);
    sel.setSystem(cuu, l2);
    sel.solveEquations();
    IVector d2 = sel.getXVector();
    d.setColumn(1, d2);

    // Calculating d3
    IVector l3 = l.getColumn(2);
    sel.setSystem(cuu, l3);
    sel.solveEquations();
    IVector d3 = sel.getXVector();
    d.setColumn(2, d3);

    d.scale(-1);

    return d;
  }

  /**
   * Returns the Taylor homogenized microscale constitutive matrix. See
   * Schröder, J. (2014). A numerical two-scale homogenization scheme: the
   * FE2-method. In: Schröder, J., Hackl, K. (eds) Plasticity and Beyond. CISM
   * International Centre for Mechanical Sciences, vol 550. Springer, Vienna.
   * https://doi.org/10.1007/978-3-7091-1625-8_1
   * 
   * @param microModel The microscale model.
   * @return Homogenized tangent constitutive matrix.
   * @throws Exception
   */
  public IMatrix getTaylorHomogenizedConstitutiveMatrix(Model microModel) throws Exception {
    IMatrix integrating = new IMatrix(3, 3);
    integrating.setZero();
    double totalVolume = 0.0;

    for (Element e : microModel.getElementsList()) {

      if (!e.isHomogenizationFlag()) {
        continue;
      }

      totalVolume += e.getVolume();
      Shape shape = e.getShape();
      IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
      AnalysisModel analysisModel = e.getAnalysisModel();

      ListIterator<Degeneration> iterator = e.getDegenerations().listIterator();
      while (iterator.hasNext()) {
        Degeneration dg = iterator.next();
        double[] naturalCoords = dg.getRepresentation().getNaturalcoords().toDouble();
        IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);

        Material mat = dg.getMaterial();
        HashMap<Object, Object> cv = dg.getRepresentation().getConstitutiveVariables();

        IMatrix c = dg.getRepresentation().getCm().mountCt(analysisModel, mat, cv);

        double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, dg.getGeometricProperties());
        double weight = dg.getRepresentation().getWeight();
        double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
        double coeff = e.getElmCoefficient();
        c.scale(weight * jac * intFactor * coeff);

        integrating.add(c);
      }
    }
    return integrating.scale2(1.0 / totalVolume);
  }

  public IMatrix getReducedLMatrix(Model microModel, Solution solution) throws Exception {
    FemAssembler assembler = (FemAssembler) solution.getAssembler();
    IMatrix reduced = new IMatrix(assembler.getSizeOfXu(), 3);
    ListIterator<Element> elements = microModel.getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = assembler.getElementEquations(element);
      IMatrix l = getElementLMatrix(element);
      for (int i = 0; i < l.getNumRow(); i++) {
        int a = redEquations[i];
        if (a > 0) {
          IVector v = l.getRowInVectorForm(i);
          reduced.setRow(a - 1, reduced.getRowInVectorForm(a - 1).add2(v));
        }
      }
    }
    return (reduced);
  }

  /**
   * Get the volume of the model.
   * 
   * @param model The model.
   * @return A double with the volume of the model.
   */
  public double getVolume(Model model) {
    double totalVolume = 0.0;
    for (Element e : model.getElementsList()) {
      totalVolume += e.getVolume();
    }
    return totalVolume;
  }

  public IMatrix getPfTaylorHomogenizedConstitutiveMatrix(Model microModel) throws Exception {
    IMatrix integrating = new IMatrix(3, 3);
    integrating.setZero();
    double totalVolume = 0.0;

    for (Element e : microModel.getElementsList()) {

      if (!e.isHomogenizationFlag()) {
        continue;
      }

      totalVolume += e.getVolume();
      Shape shape = e.getShape();
      IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
      AnalysisModel analysisModel = e.getAnalysisModel();

      ListIterator<Degeneration> iterator = e.getDegenerations().listIterator();
      while (iterator.hasNext()) {
        Degeneration dg = iterator.next();
        double[] naturalCoords = dg.getRepresentation().getNaturalcoords().toDouble();
        IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);

        Material mat = dg.getMaterial();
        HashMap<Object, Object> cv = dg.getRepresentation().getConstitutiveVariables();

        PhaseFieldConstitutiveModel cm = (PhaseFieldConstitutiveModel) dg.getRepresentation().getCm();
        IMatrix c = cm.mountPfCt(analysisModel, mat, cv);

        double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, dg.getGeometricProperties());
        double weight = dg.getRepresentation().getWeight();
        double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
        double coeff = e.getElmCoefficient();
        c.scale(weight * jac * intFactor * coeff);

        integrating.add(c);
      }
    }
    return integrating.scale2(1.0 / totalVolume);
  }

  /**
   * Gets the L matrix of the element.
   * 
   * @param e The element
   * @return Matrix L.
   * @throws Exception
   */
  public static IMatrix getElementLMatrix(Element e) throws Exception {
    int nNodes = e.getIncidence().size();
    IMatrix l = new IMatrix(2 * nNodes, 3);
    Shape shape = e.getShape();
    IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
    AnalysisModel analysisModel = e.getAnalysisModel();

    ListIterator<Degeneration> iterator = e.getDegenerations().listIterator();
    while (iterator.hasNext()) {
      Degeneration dg = iterator.next();
      double[] naturalCoords = dg.getRepresentation().getNaturalcoords().toDouble();
      IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);

      Material mat = dg.getMaterial();
      HashMap<Object, Object> cv = dg.getRepresentation().getConstitutiveVariables();

      IMatrix c = dg.getRepresentation().getCm().mountCt(analysisModel, mat, cv);

      IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
      matrixB = dg.internalVariableOperatorModifier(matrixB);

      IMatrix aux = matrixB.transpose3();
      aux.mul(c);

      double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, dg.getGeometricProperties());
      double weight = dg.getRepresentation().getWeight();
      double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
      double coeff = e.getElmCoefficient();
      aux.scale(weight * jac * intFactor * coeff);

      l.add(aux);
    }
    return l;
  }

  /**
   * Gets the phase-field L matrix of the element.
   * 
   * @param e The element
   * @return Matrix L.
   * @throws Exception
   */
  public static IMatrix getElementPfLMatrix(Element e) throws Exception {
    int nNodes = e.getIncidence().size();
    IMatrix l = new IMatrix(nNodes, 3);
    Shape shape = e.getShape();
    IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
    AnalysisModel analysisModel = e.getAnalysisModel();

    ListIterator<Degeneration> iterator = e.getDegenerations().listIterator();
    while (iterator.hasNext()) {
      Degeneration dg = iterator.next();
      double[] naturalCoords = dg.getRepresentation().getNaturalcoords().toDouble();
      IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);

      Material mat = dg.getMaterial();
      HashMap<Object, Object> cv = dg.getRepresentation().getConstitutiveVariables();

      PhaseFieldConstitutiveModel cm = (PhaseFieldConstitutiveModel) dg.getRepresentation().getCm();
      IMatrix c = cm.mountPfCt(analysisModel, mat, cv);

      IMatrix matrixB = ((PhaseFieldStaggeredAnalysisModel) analysisModel).getAdditionalInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction,
          cartesianNodalCoordsMatrix);
      matrixB = dg.internalVariableOperatorModifier(matrixB);

      IMatrix aux = matrixB.transpose3();
      aux.mul(c);

      double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, dg.getGeometricProperties());
      double weight = dg.getRepresentation().getWeight();
      double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
      double coeff = e.getElmCoefficient();
      aux.scale(weight * jac * intFactor * coeff);

      l.add(aux);
    }
    return l;
  }

  /**
   * Set the models in the microscale.
   * 
   * @param dataManager The data manager.
   * @param microModels The micromodels to be set.
   * @throws Exception
   */
  public void setMicroscaleModels(MultiscaleDataManager dataManager, HashMap<String, Model> microModels) throws Exception {

    Model macroModel = dataManager.getModel();

    for (Element element : macroModel.getElementsList()) {
      for (Degeneration dg : element.getDegenerations()) {
        if(dg instanceof MultiscaleDegeneration) {
          String key = dg.getLabel();
          Model model = microModels.get(key);
          model.setLabel(key);
          dataManager.setMicroscaleModel(key, model);

          ArrayList<Node> bn = getBoundaryNodes(model);

          // Colocando restrição ao deslocamento da borda do evr
          for (Node node : bn) {
            BooleanPointValues bpv = new BooleanPointValues();
            bpv.addPointValue(true);
            bpv.addPointValue(true);
            bpv.addPointValue(this.fixPhaseFieldOnBoundary);
            node.setNodeValues(Node.RESTRAINTS, bpv);
          }

          dataManager.setBoundaryNodes(key, bn);

          IPoint3d center = getModelCenter(model);
          dataManager.setModelCenter(key, center);
        }
      }
    }

  }

  /**
   * Set the solutions in the microscale.
   * 
   * @param sm The multiscale simulation manager.
   * @param microSolutions The microsolutions to be set.
   * @throws Exception
   */
  public static void setMicroscaleSolutions(SimulationManager sm, HashMap<String, Solution> microSolutions) {

    Model macroModel = ((MultiscaleSimulationManager) sm).getDataManager().getModel();

    for (Element element : macroModel.getElementsList()) {
      for (Degeneration dg : element.getDegenerations()) {
        if(dg instanceof MultiscaleDegeneration) {
          String key = dg.getLabel();
          Solution solution = microSolutions.get(key);
          sm.addSolution(key, solution);
        }
      }
    }
  }

  public static IPoint3d getModelCenter(Model model) {

    double totalVolume = 0.0;
    double xCentroid = 0.0;
    double yCentroid = 0.0;

    for (Element e : model.getElementsList()) {
      IPoint3d elementCentroid = get2DElementCentroid(e);
      Double elementVolume = e.getVolume();

      xCentroid = xCentroid + elementCentroid.getX() * elementVolume;
      yCentroid = yCentroid + elementCentroid.getY() * elementVolume;

      totalVolume = totalVolume + elementVolume;
    }

    IPoint3d point = new IPoint3d(xCentroid / totalVolume, yCentroid / totalVolume);
    return point;

  }

  public static IPoint3d getSelectiveHomogenizationModelCenter(Model model) {

    double totalVolume = 0.0;
    double xCentroid = 0.0;
    double yCentroid = 0.0;

    for (Element e : model.getElementsList()) {

      if (!e.isHomogenizationFlag()) {
        continue;
      }

      IPoint3d elementCentroid = get2DElementCentroid(e);
      Double elementVolume = e.getVolume();

      xCentroid = xCentroid + elementCentroid.getX() * elementVolume;
      yCentroid = yCentroid + elementCentroid.getY() * elementVolume;

      totalVolume = totalVolume + elementVolume;
    }

    IPoint3d point = new IPoint3d(xCentroid / totalVolume, yCentroid / totalVolume);
    return point;

  }

  public static IPoint3d get2DElementCentroid(Element e) {
    ArrayList<IPoint3d> polygon = e.getVertices2();
    return ComputationalGeometry.getPolygonCentroid(polygon);
  }

  public static boolean hasPfBiggerThan(Element e, double value) {
    for (Degeneration dg : e.getDegenerations()) {
      double phi = (double) dg.getRepresentation().getConstitutiveVariables(PhaseFieldStaggeredConstitutiveModel.PHI);
      if (phi > value) {
        return true;
      }
    }
    return false;
  }

  public static boolean isYEqualsToYmax(Element e) {
    for (Degeneration dg : e.getDegenerations()) {
      double y = (double) dg.getRepresentation().getConstitutiveVariables(PhaseFieldStaggeredConstitutiveModel.Y);
      double yMax = (double) dg.getRepresentation().getConstitutiveVariables(PhaseFieldStaggeredConstitutiveModel.Y_MAX);
      if (Math.abs(y - yMax) < 0.0000000001) {
        return true;
      }
    }
    return false;
  }

  public boolean willHomogenize(Element e, double average) {
    if(!this.useSelectiveHomogenization) {
      return true;
    }
    
    for (Degeneration dg : e.getDegenerations()) {
      // double yp = (double)
      // dg.getRepresentation().getConstitutiveVariables(PhaseFieldStaggeredConstitutiveModel.YP);
      double shao = (double) dg.getRepresentation().getConstitutiveVariables(PhaseFieldStaggeredConstitutiveModel.SHAO);
      double phi = (double) dg.getRepresentation().getConstitutiveVariables(PhaseFieldStaggeredConstitutiveModel.PHI);

      dg.getRepresentation().getConstitutiveVariables().put(PhaseFieldStaggeredConstitutiveModel.AVERAGE_SHAO, average);

      // if(yp > 0 || shao > 0.3 * average || phi > 0.2) {
      boolean pfCriteria = phi > this.pfLimit;
      boolean shaoCriteria = shao > this.shaoLimit * average || Math.abs(shao - this.shaoLimit * average) < 0.000001;
      if (shaoCriteria || pfCriteria) {
        return true;
      }
    }
    return false;
  }

  public void setModelForHomogenization(Model model) {
    double average = getAverageRVEScalar(model, PhaseFieldStaggeredConstitutiveModel.SHAO);
    int count_elements = 0;
    for (Element e : model.getElementsList()) {

      // e.setPreviousHomogenizationFlag(e.isHomogenizationFlag());
      //
      // if(!e.isHomogenizationFlag()) {
      // continue;
      // }

      if (willHomogenize(e, average)) {
        e.setHomogenizationFlag(true);
        count_elements = count_elements + 1;
      } else {
        e.setHomogenizationFlag(false);
      }
    }
    if (count_elements < model.getNumberOfElements() * 0.1) {
      for (Element e : model.getElementsList()) {
        e.setHomogenizationFlag(true);
      }
    }
  }

  /**
   * Homogenize RVE information, saved in constitutive variables.
   * 
   * @param model The model to be homogenized
   * @param key The key of the value, in constitutive variables
   * @return The homogenized scalar.
   */
  public static double getAverageRVEScalar(Model model, String key) {
    double integrating = 0.0;
    double totalVolume = 0.0;
    for (Element e : model.getElementsList()) {
      totalVolume += e.getVolume();
      Shape shape = e.getShape();
      IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
      AnalysisModel analysisModel = e.getAnalysisModel();

      ListIterator<Degeneration> iterator = e.getDegenerations().listIterator();
      while (iterator.hasNext()) {
        Degeneration dg = iterator.next();      
        double[] naturalCoords = dg.getRepresentation().getNaturalcoords().toDouble();
        IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);

        double cv = (double) dg.getRepresentation().getConstitutiveVariables(key);

        double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, dg.getGeometricProperties());
        double weight = dg.getRepresentation().getWeight();
        double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
        double coeff = e.getElmCoefficient();
        cv = cv * weight * jac * intFactor * coeff;

        integrating += cv;
      }
    }
    return integrating / totalVolume;
  }

  public boolean isUseFluctuation() {
    return useFluctuation;
  }

  public void setUseFluctuation(boolean useFluctuation) {
    this.useFluctuation = useFluctuation;
  }

  public boolean isUseSelectiveHomogenization() {
    return useSelectiveHomogenization;
  }

  public void setUseSelectiveHomogenization(boolean useSelectiveHomogenization) {
    this.useSelectiveHomogenization = useSelectiveHomogenization;
  }

  public boolean isFixPhaseFieldOnBoundary() {
    return fixPhaseFieldOnBoundary;
  }

  public void setFixPhaseFieldOnBoundary(boolean fixPhaseFieldOnBoundary) {
    this.fixPhaseFieldOnBoundary = fixPhaseFieldOnBoundary;
  }
  
  public double getPfLimit() {
    return pfLimit;
  }

  public void setPfLimit(double pfLimit) {
    this.pfLimit = pfLimit;
  }

  public double getShaoLimit() {
    return shaoLimit;
  }

  public void setShaoLimit(double shaoLimit) {
    this.shaoLimit = shaoLimit;
  }
}
