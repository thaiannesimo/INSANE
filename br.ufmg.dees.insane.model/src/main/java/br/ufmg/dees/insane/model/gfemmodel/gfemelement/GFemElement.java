/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007 Universidade Federal de Minas Gerais Escola de Engenharia Departamento de
 * Engenharia de Estruturas
 * 
 * Author's email : insane@dees.ufmg.br Author's website : http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or modify it under the terms of the
 * GNU General Public License as published by the Free Software Foundation; either version 2 of the
 * License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without
 * even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License along with this program; if
 * not, write to the Free Software Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA
 * 02111-1307, USA.
 */

package br.ufmg.dees.insane.model.gfemmodel.gfemelement;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.GFemAnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.GlobalLocalDegeneration;
import br.ufmg.dees.insane.materialmedia.materialpoint.MaterialPoint;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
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
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.gfemmodel.problemdriver.GFemParametric;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape;
import br.ufmg.dees.insane.model.gfemmodel.shape.NewEnrichedShape;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.IntPointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;
import br.ufmg.dees.insane.util.xfem.Segment;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.ListIterator;

/**
 * A class representing a generalized finite element method.
 * 
 * @author Felicio Barros, Phillipe Alves, Roque Pitangueira
 * @since October 2010
 */
public class GFemElement extends ParametricElement {

  private ParametricElement elm;

  private HashMap<String, ArrayList<Degeneration>> cracksIntegrationPoints = new HashMap<String, ArrayList<Degeneration>>();

  private static final long serialVersionUID = 1L;

  /**
   * The key talking for do values interpolation (load, restraints, ...) from
   * element shape function.
   */
  public static final String VALUES_INTERPOLATION_FROM_ELEMENT = "VALUES_INTERPOLATION_FROM_ELEMENT";

  /**
   * The key informing who is the global element from local element.
   */
  public static final String GLOBAL_ELEMENT = "GLOBAL_ELEMENT";

  /**
   * The key informing who are the local element from global element.
   */
  public static final String LOCAL_ELEMENTS = "LOCAL_ELEMENTS";

  /**
   * The key informing how boundary from global element will transfer to local
   * element. 0->don't transfer any information 1->transfer original Dirichlet
   * boundary 2->transfer original Neumann boundary 3->transfer Dirichlet global
   * answer 4->transfer Neumann global answer 5->transfer Dirichlet and Neumann
   * global answer
   */
  public static final String BOUNDARY_INFORMATION = "BOUNDARY_INFORMATION";

  /**
   * The key informing in which step the element is been analysed. step
   * 1-->global analysis step 2-->local analysis step 3-->global analysis using
   * local enrichment
   */
  public static final String STEP_GL = "STEP_GL";

  /**
   * The key informing what is the local name that the element is inside.
   * null-->global element (no information about local) something-->the name of
   * the local model (which was informed in input file)
   */
  public static final String LOCAL_NAME = "LOCAL_NAME";

  /**
   * The key informing what local elements are twins with the slave local
   * element. null-->global element (no information about local)
   * something-->twins elements
   */
  public static final String LOCAL_TWINS = "LOCAL_TWINS";

  /** Spring boundary conditions in global-local analysis */
  public static final String KAPPA_PARAMETER = "KAPPA_PARAMETER";

  /** Dirichlet boundary conditions in global-local analysis */
  public static final String PENALTY_PARAMETER = "PENALTY_PARAMETER";

  public static final String DUAL_GLOBAL_ELEMENT = "DUAL_GLOBAL_ELEMENT";

  /** DiscontinuityType. */
  private String discontinuityType;

  // GMF
  private String discontTypeLabel;

  /** The Degeneration list of this Element. */
  private final ArrayList<Degeneration> additionalDegenerations = new ArrayList<Degeneration>();

  // GMF

  /**
   * A list of all the cracks that interacts with this element.
   */
  private ArrayList<NewLefmCrackGrowthByGfem> listOfCracks = new ArrayList<NewLefmCrackGrowthByGfem>();

  /**
   * Identifies the stress component for the ZZ-BD error estimator
   */
  private int d;

  /**
   * True to impose the asymptotic solution. \ GMF
   */
  private boolean asymptoticProblemBoundaryConditions;

  /**
   * The fracture mode of the asymptotic solution. \ GMF
   */
  private int mode;

  /**
   * The key informing the estimated error by the ZZ-BD /GMF.
   */
  public static final String ERROR_ZZBD = "ERROR_ZZBD";

  public static final String DUAL_ERROR_ZZBD = "DUAL_ERROR_ZZBD";

  public static final String ERROR_SPR = "ERROR_SPR";

  /**
   * The key informing the estimated error by the ZZ-BD /GMF.
   */
  public static final String APROX_SOLUTION_ENERGY_NORM = "APROX_SOLUTION_ENERGY_NORM";

  /**
   * The key informing the exact error in the asymptotic problem /GMF.
   */
  public static final String EXACT_ERROR = "EXACT_ERROR";

  /**
   * The key informing the exact error in the asymptotic problem /GMF.
   */
  public static final String LOCAL_EFFECTIVITY = "LOCAL_EFFECTIVITY";

  /**
   * The key informing the recovered solution transferring in global-local
   * analysis /GMF.
   */
  private boolean transferRecovSolution;

  private boolean transferRecovSPR;
  /**
   * The key informing the discontinuous stresses transferring in global-local
   * analysis /GMF.
   */
  private boolean transferDiscontinuousStresses;

  /**
   * The key informing the average stresses transferring in global-local
   * analysis /GMF.
   */
  private boolean transferAverageStresses;

  /**
   * The key informing the exact stresses transferring in global-local analysis
   * /GMF.
   */
  private boolean transferExactStresses;
  /**
   * The key informing the neighbors of this element.
   */
  public static final String NEIGHBORS = "NEIGHBORS";

  private Double estimatedErrorZZBD;
  private Double goalOrientedError;

  private Double estimatedErrorSPR;

  public static final String DUAL_PROBLEM_INTERACTION_INTEGRAL_ELEMENT = "DUAL_PROBLEM_INTERACTION_INTEGRAL_ELEMENT";

  public static final String DUAL_MODEL_ELEMENT = "DUAL_MODEL_ELEMENT";

  public static final String MATERIAL_E = "MATERIAL_E";
  public static final String MATERIAL_POISSON = "MATERIAL_POISSON";
  public static final String CRACK = "CRACK";
  public static final String RADIUS_SIFS = "RADIUS_SIFS";
  public static final String FRACTURE_MODE_DUAL_PROBLEM = "FRACTURE_MODE_DUAL_PROBLEM";

  public static final String GOAL_ORIENTED_ERROR_KI = "GOAL_ORIENTED_ERROR_KI";
  public static final String GOAL_ORIENTED_ERROR_KII = "GOAL_ORIENTED_ERROR_KII";
  public static final String NODAL_PARAM_ZZBD_1 = "NODAL_PARAM_ZZBD_1";

  public static final String NODAL_PARAM_ZZBD_2 = "NODAL_PARAM_ZZBD_2";

  public static final String NODAL_PARAM_ZZBD_3 = "NODAL_PARAM_ZZBD_3";

  public static final String DUAL_NODAL_PARAM_ZZBD_1 = "DUAL_NODAL_PARAM_ZZBD_1";

  public static final String DUAL_NODAL_PARAM_ZZBD_2 = "DUAL_NODAL_PARAM_ZZBD_2";

  public static final String DUAL_NODAL_PARAM_ZZBD_3 = "DUAL_NODAL_PARAM_ZZBD_3";

  public static final String NODAL_PARAM_SPR_1 = "NODAL_PARAM_SPR_1";

  public static final String NODAL_PARAM_SPR_2 = "NODAL_PARAM_SPR_2";
  public static final String NODAL_PARAM_SPR_3 = "NODAL_PARAM_SPR_3";

  private double kI = 0.0;
  private double kII = 0.0;

  private IPoint3d currentModelCrackTip = new IPoint3d();
  private double currentModelCrackTheta = 0.0;

  /**
   * Return the Internal Variables in a provided point.
   * 
   * @param dg The Degeneration located in the point.
   * @return The IVector containing the Internal Variables in a provided point
   */
  public IVector getPointInternalVariables(Degeneration dg) {
    double[] a = dg.getRepresentation().getNaturalcoords().toDouble();
    IVector displ = new IVector(this.getStateVariables());
    IMatrix t = elm.getAnalysisModel().getTransformationMatrix(((EnrichedShape) elm.getShape()).getDerivedShapeFunction(a, this), this.getCartesianNodalCoordsMatrix());
    IMatrix matrixB;
    IMatrix dG = ((EnrichedShape) this.getShape()).getDerivedShapeFunction(a, this);
    matrixB = ((GFemAnalysisModel) this.getAnalysisModel()).getInternalVariablesOperator(dG, elm.getShape().getSecondDerivedShapeFunction(a, this.getCartesianNodalCoordsMatrix()),
        ((EnrichedShape) this.getShape()).getShapeFunction(a, this), this.getCartesianNodalCoordsMatrix());
    matrixB = dg.internalVariableOperatorModifier(matrixB);
    return (matrixB.mul(t.mul(displ)));
  }

  /**
   * Return the Internal Variables in a provided point.
   * 
   * @param a The array containing the tree natural coordinates of the point.
   * @return iv The IVector containing the internal variables in a provided
   *         point
   * @author Modified by Gabriela Fonseca 06/08/2019 -- strain energy of each
   *         element.
   */
  // public IVector getPointInternalVariables(double[] a) {
  //
  // // The local element (son) calls this method //GMF
  // GFemElement e = null;
  // if (((GFemElement) this).isStep3()) {
  // GFemElement elementFather = ((GFemElement)
  // this.getElementValues("GLOBAL_ELEMENT"));
  // e = elementFather;
  // } else {
  // e = this;
  // }
  //
  // IMatrix c = e.getCartesianNodalCoordsMatrix();
  //
  // IMatrix t = new IMatrix(e.getNumberOfDegreesOfFreedom(),
  // e.getNumberOfDegreesOfFreedom());
  // t.setIdentity();
  //
  // // The local element (son) call this methods to calculate the B matrix of
  // // the global (father) element // GMF
  // IMatrix matrixB;
  // IMatrix dG = ((EnrichedShape) this.getShape()).getDerivedShapeFunction(a,
  // this);
  // IMatrix d2 = this.getShape().getSecondDerivedShapeFunction(a, c);
  // IMatrix n = ((EnrichedShape) this.getShape()).getShapeFunction(a, this);
  // matrixB = ((GFemAnalysisModel)
  // this.getAnalysisModel()).getInternalVariablesOperator(dG, d2, n, c);
  // matrixB =
  // this.getDegenerations().get(0).internalVariableOperatorModifier(matrixB);
  //
  // // Displacements of the global element:
  // IVector displ = new IVector(e.getStateVariables());
  //
  // return (matrixB.mul(t.mul(displ)));
  // }

  /**
   * Return the Internal Variables in a provided point.
   * 
   * @param a The array containing the tree natural coordinates of the point.
   * @return iv The IVector containing the internal variables in a provided
   *         point
   * @author Modified by Gabriela Fonseca 06/08/2019 -- strain energy of each
   *         element.
   */
  public IVector getPointInternalVariables(double[] a) {

    // The local element (son) calls this method //GMF
    GFemElement e = null;
    if (((GFemElement) this).isStep3()) {
      GFemElement elementFather = ((GFemElement) this.getElementValues("GLOBAL_ELEMENT"));
      e = elementFather;
    } else {
      e = this;
    }

    IMatrix c = e.getCartesianNodalCoordsMatrix();

    IMatrix t = new IMatrix(e.getNumberOfDegreesOfFreedom(), e.getNumberOfDegreesOfFreedom());
    t.setIdentity();

    // The local element (son) call this methods to calculate the B matrix of
    // the global (father) element // GMF
    IMatrix matrixB;
    IMatrix dG = ((EnrichedShape) this.getShape()).getDerivedShapeFunction(a, this);
    IMatrix d2 = this.getShape().getSecondDerivedShapeFunction(a, c);
    IMatrix n = ((EnrichedShape) this.getShape()).getShapeFunction(a, this);
    matrixB = ((GFemAnalysisModel) this.getAnalysisModel()).getInternalVariablesOperator(dG, d2, n, c);
    matrixB = this.getDegenerations().get(0).internalVariableOperatorModifier(matrixB);

    // Displacements of the global element:
    IVector displ = new IVector(e.getStateVariables());

    if (e.elementValuesContainsKey(GFemElement.DUAL_MODEL_ELEMENT)) {
      if ((Boolean) e.getElementValues(GFemElement.DUAL_MODEL_ELEMENT) == true) {
        displ = new IVector(e.getDualElementStateVariables());
      }
    }

    return (matrixB.mul(t.mul(displ)));
  }

  /**
   * Return the Internal Variables in a provided point of a dual element. Used
   * in goal oriented error estimation.
   * 
   * @author Gabriela Fonseca
   */
  // public IVector getPointInternalVariablesDualEnriched(double[]
  // naturalCoordsLocalElement) {
  //
  // // The local element calls this method.
  //
  // // The local element (son) calls this method //GMF
  // GFemElement e = null;
  // if (((GFemElement) this).isStep3()) {
  // GFemElement elementFather = (GFemElement)
  // this.getElementValues(GFemElement.DUAL_GLOBAL_ELEMENT);
  // e = elementFather;
  // } else {
  // e = this;
  // }
  //
  // IMatrix c = e.getCartesianNodalCoordsMatrix();
  //
  // IMatrix t = new IMatrix(e.getNumberOfDegreesOfFreedom(),
  // e.getNumberOfDegreesOfFreedom());
  // t.setIdentity();
  //
  // // The local element (son) call this methods to calculate the B matrix of
  // // the global (father) element // GMF
  // IMatrix matrixB;
  // IMatrix dG = ((EnrichedShape)
  // this.getShape()).getDerivedShapeFunction(naturalCoordsLocalElement, this);
  // IMatrix d2 =
  // this.getShape().getSecondDerivedShapeFunction(naturalCoordsLocalElement,
  // c);
  // IMatrix n = ((EnrichedShape)
  // this.getShape()).getShapeFunction(naturalCoordsLocalElement, this);
  // matrixB = ((GFemAnalysisModel)
  // this.getAnalysisModel()).getInternalVariablesOperator(dG, d2, n, c);
  // matrixB =
  // this.getDegenerations().get(0).internalVariableOperatorModifier(matrixB);
  //
  // // Displacements of the global element:
  // IVector displ = new IVector(e.getStateVariables());
  //
  // return (matrixB.mul(t.mul(displ)));
  // }

  /**
   * Return the Internal Variables in a provided point.
   * 
   * @param a The array containing the tree natural coordinates of the point
   *          (GlobalElement).
   * @param e ElementSon where parameter a can be found.
   * @return iv The IVector containing the internal variables in a provided
   *         point
   */
  public IVector getPointInternalVariables(double[] a, Element e) {
    IMatrix c = this.getCartesianNodalCoordsMatrix();

    IMatrix t = new IMatrix(this.getNumberOfDegreesOfFreedom(), this.getNumberOfDegreesOfFreedom());
    t.setIdentity();

    // a no elemento filho
    // a em coord global
    IMatrix cN = this.getLocalCartesianNodalCoordsMatrix();
    Shape originalShape = ((EnrichedShape) this.getShape()).getOriginalShape();
    IVector originalShapeFunction = originalShape.getShapeFunction(a, cN);
    IVector locFatherInGlobal = new IVector(cN.getNumCol());
    locFatherInGlobal.mult(originalShapeFunction, cN);

    // --/--passndo a coordenada g do global para o local
    double[] b = e.getNaturalCoords(new IPoint3d(locFatherInGlobal.getElement(0), locFatherInGlobal.getElement(1))).getCoords();
    // --/--

    IMatrix matrixB;
    IMatrix dG = ((EnrichedShape) e.getShape()).getDerivedShapeFunction(b, e);
    IMatrix d2 = e.getShape().getSecondDerivedShapeFunction(b, c);
    IMatrix n = ((EnrichedShape) e.getShape()).getShapeFunction(b, e);
    matrixB = ((GFemAnalysisModel) e.getAnalysisModel()).getInternalVariablesOperator(dG, d2, n, c);
    matrixB = e.getDegenerations().get(0).internalVariableOperatorModifier(matrixB);

    IVector displ = new IVector(this.getStateVariables());
    return (matrixB.mul(t.mul(displ)));
  }

  /**
   * Return the IMatrix containing the Extrapolated Internal Variables in all
   * element nodes. This method places all Extrapolated Internal Variables at
   * each node in one column of output matrix.
   * 
   * @param key The key of the internal values of the element (ex: strains ->
   *          Key = IVAR, stresses -> Key = DIVAR).
   * @param nRow number of values
   * @param nCols number of integration points
   * @param isNormalized indicates if the extrapolated values are normalized
   * @param supValue superior value of normalization
   * @param infValue inferior value of normalization
   * @return nodalInternalVar The Extrapolated Internal Variables in all element
   *         nodes.
   */

  public IMatrix getExtrapolatedValues(String key, int nRow, int nCols, boolean isNormalized, double supValue, double infValue, ArrayList<Degeneration> dgs) {
    ArrayList<INaturalCoords> coords = new ArrayList<INaturalCoords>();
    IMatrix allValues = new IMatrix(nRow, nCols);
    for (int i = 0; i < nCols; i++) {
      Degeneration dg = (dgs.get(i));
      coords.add(dg.getRepresentation().getNaturalcoords());
      IVector iv = (IVector) dg.getRepresentation().getConstitutiveVariables().get(key);
      // IVector iv = getPointInternalVariables(dg);
      for (int j = 0; j < iv.getSize(); j++) {
        allValues.setElement(j, i, iv.getElement(j));
      }
    }

    IMatrix values = new IMatrix(nRow, this.elm.getIncidence().size());
    for (int i = 0; i < allValues.getNumRow(); i++) {
      ArrayList<Double> a = allValues.getRow(i);
      IVector extrapolated = extrapolatesToNodes(coords, a);
      if (isNormalized) {
        double[] normalizing = new double[extrapolated.getSize()];
        for (int cont = 0; cont < extrapolated.getSize(); cont++) {
          double value = extrapolated.getElement(cont);
          if (value > supValue) {
            value = supValue;
          }
          if (value < infValue) {
            value = infValue;
          }
          normalizing[cont] = value;
        }
        extrapolated = new IVector(normalizing);
      }
      values.setRow(i, extrapolated);
    }

    return values;
  }

  /**
   * Return the nodal state variable of this Element.
   * 
   * @return state variables array
   */
  public double[] getStateVariables() {
    double[] elmNodeStateVariables = new double[(this.getNumberOfDegreesOfFreedom())];
    ListIterator<ElementNode> nodes = elm.getIncidence().listIterator();
    int j = 0;
    while (nodes.hasNext()) {
      int k = 0;
      ElementNode node = nodes.next();
      // PointValues pv = node.getNodeValues(Node.DOF_LABELS);
      PointValues dofLabels = node.getNode().getNodeValues(Node.DOF_LABELS);
      int nDof = dofLabels.getSize();
      for (int i = 0; i < nDof; i++) {
        if (nDof == elm.getGlobalAnalysisModel().getNumberOfDof(1)) {
          elmNodeStateVariables[k + j] = node.getNode().getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(node.getGlobalDofIndexes().getIntPointValue(i));
        } else {
          elmNodeStateVariables[k + j] = node.getNode().getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i);
        }
        k++;
      }
      j = (j + nDof);
    }
    return (elmNodeStateVariables);
  }

  /**
   * Return the nodal state variable of this Element.
   * 
   * @return state variables array
   */
  public double[] getDualElementStateVariables() {
    double[] elmNodeStateVariables = new double[(this.getNumberOfDegreesOfFreedom())];
    ListIterator<ElementNode> nodes = elm.getIncidence().listIterator();
    int j = 0;
    while (nodes.hasNext()) {
      int k = 0;
      ElementNode node = nodes.next();
      // PointValues pv = node.getNodeValues(Node.DOF_LABELS);
      PointValues dofLabels = node.getNode().getNodeValues(Node.DOF_LABELS);
      int nDof = dofLabels.getSize();
      for (int i = 0; i < nDof; i++) {
        if (nDof == elm.getGlobalAnalysisModel().getNumberOfDof(1)) {
          elmNodeStateVariables[k + j] = node.getNode().getNodeValues(Node.DUAL_PROBLEM_STATE_VARIABLES).getDoublePointValue(node.getGlobalDofIndexes().getIntPointValue(i));
        } else {
          elmNodeStateVariables[k + j] = node.getNode().getNodeValues(Node.DUAL_PROBLEM_STATE_VARIABLES).getDoublePointValue(i);
        }
        k++;
      }
      j = (j + nDof);
    }
    return (elmNodeStateVariables);
  }

  /**
   * Returns the nodal parameters of the recovered stresses computed by the
   * ZZ-BD error estimator.
   * 
   * @author Gabriela Fonseca
   * @return state variables array
   */
  public double[] getNodalParametersErrorZZBD(int d) {

    double[] elmNodeStateVariables = new double[(this.getNumberOfDegreesOfFreedomError())];

    // Reorganizing the incidence:
    ArrayList<ElementNode> incidence = this.getIncidence();

    ListIterator<ElementNode> nodes = incidence.listIterator();
    int j = 0;

    while (nodes.hasNext()) {

      int k = 0;

      ElementNode node = nodes.next();

      PointValues dofLabels = node.getNode().getNodeValues(Node.DOF_LABELS_ERROR);

      int nDof = dofLabels.getSize();
      int a=0;
      if(this.getLabel().equals("E107")) {
        a=2;
      }

      for (int i = 0; i < nDof; i++) {

        if (d == 1) {
          elmNodeStateVariables[k + j] = node.getNode().getNodeValues(Node.NODAL_PARAM_ZZBD_1).getDoublePointValue(i);
          k++;
        } else if (d == 2) {
          elmNodeStateVariables[k + j] = node.getNode().getNodeValues(Node.NODAL_PARAM_ZZBD_2).getDoublePointValue(i);
          k++;
        } else if (d == 3) {
          elmNodeStateVariables[k + j] = node.getNode().getNodeValues(Node.NODAL_PARAM_ZZBD_3).getDoublePointValue(i);
          k++;
        }

      }
      j = (j + nDof);
    }

    if (d == 1) {
      this.setElementValues(NODAL_PARAM_ZZBD_1, new IVector(elmNodeStateVariables));
    } else if (d == 2) {
      this.setElementValues(NODAL_PARAM_ZZBD_2, new IVector(elmNodeStateVariables));
    } else if (d == 3) {
      this.setElementValues(NODAL_PARAM_ZZBD_3, new IVector(elmNodeStateVariables));
    }
    return (elmNodeStateVariables);
  }

  /**
   * Returns the nodal parameters of the recovered stresses computed by the
   * ZZ-BD error estimator.
   * 
   * @author Gabriela Fonseca
   * @return state variables array
   */
  public double[] getNodalParametersErrorZZBDDualElement(int d) {

    double[] elmNodeStateVariables = new double[(this.getNumberOfDegreesOfFreedomError())];

    // Reorganizing the incidence:
    ArrayList<ElementNode> incidence = this.getIncidence();

    ListIterator<ElementNode> nodes = incidence.listIterator();
    int j = 0;

    while (nodes.hasNext()) {

      int k = 0;

      ElementNode node = nodes.next();

      PointValues dofLabels = node.getNode().getNodeValues(Node.DOF_LABELS_ERROR);

      int nDof = dofLabels.getSize();

      for (int i = 0; i < nDof; i++) {

        if (d == 1) {
          elmNodeStateVariables[k + j] = node.getNode().getNodeValues(Node.DUAL_NODAL_PARAM_ZZBD_1).getDoublePointValue(i);
          k++;
        } else if (d == 2) {
          elmNodeStateVariables[k + j] = node.getNode().getNodeValues(Node.DUAL_NODAL_PARAM_ZZBD_2).getDoublePointValue(i);
          k++;
        } else if (d == 3) {
          elmNodeStateVariables[k + j] = node.getNode().getNodeValues(Node.DUAL_NODAL_PARAM_ZZBD_3).getDoublePointValue(i);
          k++;
        }

      }
      j = (j + nDof);
    }

    if (d == 1) {
      this.setElementValues(DUAL_NODAL_PARAM_ZZBD_1, new IVector(elmNodeStateVariables));
    } else if (d == 2) {
      this.setElementValues(DUAL_NODAL_PARAM_ZZBD_2, new IVector(elmNodeStateVariables));
    } else if (d == 3) {
      this.setElementValues(DUAL_NODAL_PARAM_ZZBD_3, new IVector(elmNodeStateVariables));
    }
    return (elmNodeStateVariables);
  }

  /**
   * Returns the nodal parameters of the recovered stresses computed by the
   * ZZ-BD error estimator.
   * 
   * @author Gabriela Fonseca
   * @return state variables array
   */
  public double[] getNodalParametersErrorSPR(int d) {

    double[] elmNodeStateVariables = new double[(this.getNumberOfDegreesOfFreedomErrorSPR())];

    // Reorganizing the incidence:
    ArrayList<ElementNode> incidence = this.getIncidence();

    ListIterator<ElementNode> nodes = incidence.listIterator();
    int j = 0;

    while (nodes.hasNext()) {

      int k = 0;

      ElementNode node = nodes.next();

      PointValues dofLabels = node.getNode().getNodeValues(Node.DOF_LABELS_ERROR_SPR);

      int nDof = dofLabels.getSize();

      for (int i = 0; i < nDof; i++) {

        if (d == 1) {
          elmNodeStateVariables[k + j] = node.getNode().getNodeValues(Node.NODAL_PARAM_SPR_1).getDoublePointValue(i);
          k++;
        } else if (d == 2) {
          elmNodeStateVariables[k + j] = node.getNode().getNodeValues(Node.NODAL_PARAM_SPR_2).getDoublePointValue(i);
          k++;
        } else if (d == 3) {
          elmNodeStateVariables[k + j] = node.getNode().getNodeValues(Node.NODAL_PARAM_SPR_3).getDoublePointValue(i);
          k++;
        }

      }
      j = (j + nDof);
    }

    if (d == 1) {
      this.setElementValues(NODAL_PARAM_SPR_1, new IVector(elmNodeStateVariables));
    } else if (d == 2) {
      this.setElementValues(NODAL_PARAM_SPR_2, new IVector(elmNodeStateVariables));
    } else if (d == 3) {
      this.setElementValues(NODAL_PARAM_SPR_3, new IVector(elmNodeStateVariables));
    }
    return (elmNodeStateVariables);
  }

  /**
   * Return the Internal Variables in a provided point.
   * 
   * @param a The array containing the tree natural coordinates of the point.
   * @param e element.
   * @return iv The IVector containing the internal variables in a provided
   *         point
   * @throws Exception e.
   */
  public IVector getPointDualInternalVariables(double[] a, Element e) throws Exception {
    IMatrix c = this.getCartesianNodalCoordsMatrix();

    IMatrix t = new IMatrix(this.getNumberOfDegreesOfFreedom(), this.getNumberOfDegreesOfFreedom());
    t.setIdentity();

    // a no elemento filho
    // a em coord global
    IMatrix cN = this.getLocalCartesianNodalCoordsMatrix();
    Shape originalShape = ((EnrichedShape) this.getShape()).getOriginalShape();
    IVector originalShapeFunction = originalShape.getShapeFunction(a, cN);
    IVector locFatherInGlobal = new IVector(cN.getNumCol());
    locFatherInGlobal.mult(originalShapeFunction, cN);

    // --/--passndo a coordenada g do global para o local
    double[] b = e.getNaturalCoords(new IPoint3d(locFatherInGlobal.getElement(0), locFatherInGlobal.getElement(1))).getCoords();
    // --/--

    IMatrix matrixB;
    IMatrix dG = ((EnrichedShape) e.getShape()).getDerivedShapeFunction(b, e);
    IMatrix d2 = e.getShape().getSecondDerivedShapeFunction(b, c);
    IMatrix n = ((EnrichedShape) e.getShape()).getShapeFunction(b, e);
    matrixB = ((GFemAnalysisModel) e.getAnalysisModel()).getInternalVariablesOperator(dG, d2, n, c);
    matrixB = e.getDegenerations().get(0).internalVariableOperatorModifier(matrixB);

    IVector displ = new IVector(this.getStateVariables());
    IVector strain = matrixB.mul(t.mul(displ));
    IVector dualVariable = e.getDegenerations().get(0).mountDualInternalVariableVector(strain);

    return dualVariable;
  }

  /**
   * Return the Stresses in a provided point.
   * 
   * @param a The array containing the tree natural coordinates of point.
   * @return sigma The IVector containing the dual internal variables in a
   *         provided point
   * @throws Exception An Exception can be thrown
   */
  public IVector getPointDualInternalVariables(double[] a) throws Exception {
    return this.getDegenerations().get(0).mountDualInternalVariableVector(this.getPointInternalVariables(a));
  }

  // public IVector getPointDualInternalVariablesDualEnriched(double[] a) throws
  // Exception {
  // return
  // this.getDegenerations().get(0).mountDualInternalVariableVector(this.getPointInternalVariablesDualEnriched(a));
  // }

  /**
   * Return the traction in a provided point. This method is no longer used /GMF
   * 28-01-21
   * 
   * @param a The array containing the tree natural coordinates of point.
   * @param directionVector direction.
   * @return sigma The IVector containing the dual internal variables in a
   *         provided point
   */
  public IVector getPointTraction(double[] a, IVector directionVector) {

    IVector traction = new IVector(2);
    IMatrix stressTensor = new IMatrix(2, 2);

    // Standard traction calculation:
    if (!this.isTransferRecovSolution()) {

      // Dual Internal Variable
      IVector dualVariable = new IVector(3);
      try {
        IVector strain = this.getPointInternalVariables(a);
        dualVariable = this.getDegenerations().get(0).mountDualInternalVariableVector(strain);
      } catch (Exception e) {
        // TODO Auto-generated catch block
        e.printStackTrace();
      } // only for linear case

      // Assembling the stress tensor
      stressTensor = new IMatrix(2, 2);
      stressTensor.setElement(0, 0, dualVariable.getElement(0)); // sigma_xx
      stressTensor.setElement(0, 1, dualVariable.getElement(2)); // sigma_xy
      stressTensor.setElement(1, 0, dualVariable.getElement(2)); // sigma_xy
      stressTensor.setElement(1, 1, dualVariable.getElement(1)); // sigma_yy

      // Traction computed with the recovered solution // GMF
    } else {

      // Cartesian coordinates:
      IVector cartesianCoords = this.getCartesianPointCoords(a);
      IVector recoveredStresses = this.getRecoveredStressesAtGaussPoint(a, cartesianCoords);

      // Assembling the stress tensor
      stressTensor.setElement(0, 0, recoveredStresses.getElement(0)); // sigma_xx
      stressTensor.setElement(0, 1, recoveredStresses.getElement(2)); // sigma_xy
      stressTensor.setElement(1, 0, recoveredStresses.getElement(2)); // sigma_xy
      stressTensor.setElement(1, 1, recoveredStresses.getElement(1)); // sigma_yy

    }

    // Calculing the traction vector

    traction.mult(directionVector, stressTensor);

    return traction;
  }

  /**
   * Return the IMatrix containing the Internal Variables in all element nodes.
   * This method places all Internal Variables at each node in one column of
   * output matrix. This method was modified from original because for Gfem
   * process is necessary add new parameters (incidence and naturalCoords in
   * Global coords)
   * 
   * @return nodalInternalVar The Internal Variables in all element nodes.
   */
  public IMatrix getNodalPointInternalVariables() {
    IMatrix natCoords = this.getShape().getNaturalNodalCoords();
    IMatrix nodalInternalVar = new IMatrix(this.getAnalysisModel().getNumberOfInternalVariables(), natCoords.getNumCol());
    double[] aNodeNatCoord = new double[natCoords.getNumRow()];
    // to nodal points
    for (int i = 0; i < natCoords.getNumCol(); i++) {
      // to natural coords. (xi, eta, zeta)
      for (int j = 0; j < natCoords.getNumRow(); j++) {
        aNodeNatCoord[j] = natCoords.getElement(j, i);
      }
      nodalInternalVar.setColumn(i, this.getPointInternalVariables(aNodeNatCoord));
    }
    return nodalInternalVar;
  }

  /**
   * Return the IMatrix containing the Internal Variables in all element nodes.
   * This method places all Internal Variables at each node in one column of
   * output matrix.
   * 
   * @return nodalInternalVar The Internal Variables in all element nodes.
   * @throws Exception An Exception can be thrown
   */
  public IMatrix getNodalPointDualInternalVariables() throws Exception {
    IMatrix natCoords = this.getShape().getNaturalNodalCoords();
    IMatrix nodalDualInternalVar = new IMatrix(this.getAnalysisModel().getNumberOfDualInternalVariables(), natCoords.getNumCol());
    double[] aNodeNatCoord = new double[natCoords.getNumRow()];
    // this for is to look for all nodal points
    for (int i = 0; i < natCoords.getNumCol(); i++) {
      // this for is to look for the coordinates xi, eta, zeta.
      for (int j = 0; j < natCoords.getNumRow(); j++) {
        aNodeNatCoord[j] = natCoords.getElement(j, i);
      }
      nodalDualInternalVar.setColumn(i, this.getPointDualInternalVariables(aNodeNatCoord));
    }
    return nodalDualInternalVar;
  }

  @Override
  public void setParametricElm(Element elm) {
    this.elm = ((ParametricElement) elm);
  }

  @Override
  public Element getParametricElm() {
    return this.elm;
  }

  /**
   * Returns the label of this Element.
   * 
   * @return The label of this Element.
   */
  public String getLabel() {
    return (this.elm.getLabel());
  }

  /**
   * Sets the label of this Element.
   * 
   * @param a The label of this Element.
   */
  public void setLabel(String a) {
    this.elm.setLabel(a);
  }

  /**
   * Returns the AnalysisModel of this Element.
   * 
   * @return The AnalysisModel of this Element.
   */
  public AnalysisModel getAnalysisModel() {
    return (this.elm.getAnalysisModel());
  }

  /**
   * Sets the AnalysisModel of this Element.
   * 
   * @param a The AnalysisModel of this Element.
   */
  public void setAnalysisModel(AnalysisModel a) {
    this.elm.setAnalysisModel(a);
  }

  /**
   * Returns the constitutiveModel of this Element.
   * 
   * @return Returns the constitutiveModel.
   */
  public ConstitutiveModel getConstitutiveModel() {
    return this.elm.getConstitutiveModel();
  }

  /**
   * Sets the constitutiveModel of this Element.
   * 
   * @param constitutiveModel The constitutiveModel to set.
   */
  public void setConstitutiveModel(ConstitutiveModel constitutiveModel) {
    this.elm.setConstitutiveModel(constitutiveModel);
  }

  /**
   * Returns the Shape of this Element.
   * 
   * @return The Shape of this Element.
   */
  public Shape getShape() {
    return this.elm.getShape();
  }

  /**
   * Sets the Shape of this Element.
   * 
   * @param a The Shape of this Element.
   */
  public void setShape(Shape a) {
    this.elm.setShape(a);
  }

  /**
   * Gets the problem driver of this element.
   * 
   * @return Returns the problem driver of this element.
   */
  public ProblemDriver getMyProblemDriver() {
    return this.elm.getMyProblemDriver();
  }

  /**
   * Sets the problem driver of this element.
   * 
   * @param myProblemDriver The ProblemDriver to set.
   */
  public void setMyProblemDriver(ProblemDriver myProblemDriver) {
    this.elm.setMyProblemDriver(myProblemDriver);
  }

  /**
   * Returns the incidence of this Element.
   * 
   * @return The incidence of this Element.
   */
  public ArrayList<ElementNode> getIncidence() {
    return this.elm.getIncidence();
  }

  /**
   * Sets the incidence of this Element.
   * 
   * @param a The incidence of this Element.
   */
  public void setIncidence(ArrayList<ElementNode> a) {
    this.elm.setIncidence(a);
  }

  /**
   * Returns the Node in the specified position of the incidence of this
   * Element.
   * 
   * @param a The position of the desired Node in the incidence.
   * @return The Node in the specified position of the incidence of this
   *         Element.
   */
  public ElementNode getNode(int a) {
    return (this.elm.getNode(a));
  }

  /**
   * Returns the Node with the specified label.
   * 
   * @param a The label of the desired Node.
   * @return The Node with the specified label.
   */
  public ElementNode getNode(String a) {
    return this.elm.getNode(a);
  }

  /**
   * Sets the node to this Element.
   * 
   * @param a A Node a in a specified position b.
   * @param b The position of the Node in the incidence.
   */
  public void setNode(ElementNode a, int b) {
    this.elm.setNode(a, b);
  }

  /**
   * Adds the specified Node to the incidence.
   * 
   * @param a The Node to be added to the incidence.
   */
  public void addNode(Node a) {
    this.elm.addNode(a);
  }

  /**
   * Returns the degeneration list of this Element.
   * 
   * @return The degeneration list of this Element.
   */
  public ArrayList<Degeneration> getDegenerations() {
    return (this.elm.getDegenerations());
  }

  /**
   * Returns the degeneration with the specified label.
   * 
   * @param label The specified label.
   * @return The degeneration with the specified label.
   */
  public Degeneration getDegeneration(String label) {
    return this.elm.getDegeneration(label);
  }

  /**
   * Inits this element.
   */
  public void init() {

    int[] integrationOrder = this.elm.getIntegrationOrder();

    // initializing integration order
    this.initIntegrationOrder();

    // creating correct number of degenerations
    int dgNumber = integrationOrder[0];
    if (integrationOrder[1] != 0) {
      dgNumber = dgNumber * integrationOrder[1];
    }
    if (integrationOrder[2] != 0) {
      dgNumber = dgNumber * integrationOrder[2];
    }
    for (int i = 1; i < dgNumber; i++) {
      this.addDegeneration(this.getDegenerations().get(0));
    }

    this.elm.setIntegrationOrder(integrationOrder);

    this.initDegenerations();
    ListIterator<Degeneration> dgs = this.elm.getDegenerations().listIterator();
    while (dgs.hasNext()) {
      Degeneration dgn = dgs.next();
      dgn.init();
    }
    this.setDofLabels();
    this.setElementGlobalIndexes();
    this.setProblemDriver();

    // setting local elements - //GMF
    // ArrayList<Element> localElements = new ArrayList<Element>();
    // localElements.add(this);
    // this.setElementValues("LOCAL_ELEMENTS", localElements);

  }

  /**
   * Initializes the element for the ZZ-BD error estimator.
   * 
   * @author Gabriela Fonseca
   */
  public void initErrorZZBD() {
    int step = (int) this.getElementValues(STEP_GL);
    if (step == 3) {
      this.setDofLabelsErrorZZBDEnrichedGlobalProblem();
    } else {

      this.setDofLabelsErrorZZBD();
    }
  }

  public void initErrorSPR() {

    this.setDofLabelsErrorSPR();
  }

  /**
   * Erases the degrees of freedom associated to the error calculation.
   * 
   * @author Gabriela Fonseca
   */
  public void clearErrorDofsZZBD() {
    ArrayList<ElementNode> incidence = this.getIncidence();

    for (ElementNode elmNode : incidence) {
      Node node = elmNode.getNode();
      StringPointValues dofLabelsError = new StringPointValues();

      node.setNodeValues(Node.DOF_LABELS_ERROR, dofLabelsError);

      DoublePointValues nodalParam1 = new DoublePointValues();
      DoublePointValues nodalParam2 = new DoublePointValues();
      DoublePointValues nodalParam3 = new DoublePointValues();

      IntPointValues equations = new IntPointValues();
      node.setNodeValues(Node.EQUATIONS_ERROR, equations);
      node.setNodeValues(Node.NODAL_PARAM_ZZBD_1, nodalParam1);
      node.setNodeValues(Node.NODAL_PARAM_ZZBD_2, nodalParam2);
      node.setNodeValues(Node.NODAL_PARAM_ZZBD_3, nodalParam3);

      // Removes the branch functions in Node.ENRICHMENT_ERROR
      ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();
      node.setNodeValues(Node.ENRICHMENT_ERROR, enrich);

    }
    ;
  }

  /**
   * Erases the degrees of freedom associated to the error calculation.
   * 
   * @author Gabriela Fonseca
   */
  public void clearErrorDofsZZBDDualProblem() {
    ArrayList<ElementNode> incidence = this.getIncidence();

    for (ElementNode elmNode : incidence) {
      Node node = elmNode.getNode();
      StringPointValues dofLabelsError = new StringPointValues();

      node.setNodeValues(Node.DOF_LABELS_ERROR, dofLabelsError);

      DoublePointValues nodalParam1 = new DoublePointValues();
      DoublePointValues nodalParam2 = new DoublePointValues();
      DoublePointValues nodalParam3 = new DoublePointValues();

      IntPointValues equations = new IntPointValues();
      node.setNodeValues(Node.EQUATIONS_ERROR, equations);
      node.setNodeValues(Node.DUAL_NODAL_PARAM_ZZBD_1, nodalParam1);
      node.setNodeValues(Node.DUAL_NODAL_PARAM_ZZBD_2, nodalParam2);
      node.setNodeValues(Node.DUAL_NODAL_PARAM_ZZBD_3, nodalParam3);

      // Removes the branch functions in Node.ENRICHMENT_ERROR
      ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();
      node.setNodeValues(Node.ENRICHMENT_ERROR, enrich);

    }
    ;
  }

  /**
   * Assigns initial state.
   */
  public void assignInitialState() {
    this.elm.assignInitialState();
  }

  /**
   * Returns the matrix A of this Element in the global coords.
   * 
   * @return The matrix A of this Element in the global coords.
   */
  public IMatrix getA() {
    return this.getProblemDriver().getA(this);
  }

  /**
   * Returns the matrix B of this Element in the global coords.
   * 
   * @return The matrix B of this Element in the global coords.
   */
  public IMatrix getB() {
    return this.getProblemDriver().getB(this);
  }

  /**
   * Returns the matrix C of this Element in the global coords.
   * 
   * @return The matrix C of this Element in the global coords.
   * @throws Exception An Exception can be thrown
   */
  public IMatrix getC() throws Exception {
    return this.getProblemDriver().getC(this);
  }

  /**
   * Returns the vector E of this Element in the global coords.
   * 
   * @return The vector E of this Element in the global coords.
   */
  public IVector getE() {
    return this.getProblemDriver().getE(this);
  }

  public IVector getEDualProblem() {
    int fractureMode = (int) this.getElementValues(FRACTURE_MODE_DUAL_PROBLEM);
    return ((GFemParametric) this.getProblemDriver()).getEDualProblem(this, fractureMode);
  }

  /**
   * Returns the vector F of this Element in the global coords.
   * 
   * @return The vector F of this Element in the global coords.
   * @throws Exception An Exception can be thrown
   */
  public IVector getF() throws Exception {
    return this.getProblemDriver().getF(this);
  }

  /**
   * Returns the incremental form of matrix A of this Element in the global
   * coords.
   * 
   * @return The incremental form of matrix A of this Element in the global
   *         coords.
   */
  public IMatrix getIncrementalA() {
    return this.getProblemDriver().getIncrementalA(this);
  }

  /**
   * Returns the incremental form of matrix B of this Element in the global
   * coords.
   * 
   * @return The incremental form of matrix B of this Element in the global
   *         coords.
   */
  public IMatrix getIncrementalB() {
    return this.elm.getIncrementalB();
  }

  /**
   * Returns the incremental form of matrix C of this Element in the global
   * coords.
   * 
   * @return The incremental form of matrix C of this Element in the global
   *         coords.
   * @throws Exception An Exception can be thrown
   */
  public IMatrix getIncrementalC() throws Exception {
    return this.elm.getProblemDriver().getIncrementalC(this);
  }

  /**
   * Returns the total form of matrix A of this Element in the global coords.
   * 
   * @return The total form of matrix A of this Element in the global coords.
   */
  public IMatrix getTotalA() {
    return this.elm.getProblemDriver().getTotalA(this);
  }

  /**
   * Returns the total form of matrix B of this Element in the global coords.
   * 
   * @return The total form of matrix B of this Element in the global coords.
   */
  public IMatrix getTotalB() {
    return this.elm.getProblemDriver().getTotalB(this);
  }

  /**
   * Returns the total form of matrix C of this Element in the global coords.
   * 
   * @return The total form of matrix C of this Element in the global coords.
   * @throws Exception An Exception can be thrown
   */
  public IMatrix getTotalC() throws Exception {
    return this.elm.getProblemDriver().getTotalC(this);
  }

  /**
   * Return the number of degress of freedom of this Element.
   * 
   * @return The number of degrees of freedom.
   */
  public int getNumberOfDegreesOfFreedom() {
    ListIterator<ElementNode> nds = this.getIncidence().listIterator();
    int ndf = 0;
    while (nds.hasNext()) {
      Node node = (Node) nds.next();
      ndf += node.getNumberOfDegreesOfFreedom();
    }
    return ndf;
  }

  /**
   * Return the number of degrees of freedom of this Element, considering the
   * error calculation.
   * 
   * @author Gabriela Fonseca
   */
  public int getNumberOfDegreesOfFreedomError() {
    ListIterator<ElementNode> nds = this.getIncidence().listIterator();
    int ndf = 0;
    while (nds.hasNext()) {
      Node node = (Node) nds.next();
      ndf += node.getNumberOfDegreesOfFreedomErrorZZBD();
    }
    return ndf;
  }

  public int getNumberOfDegreesOfFreedomErrorSPR() {
    ListIterator<ElementNode> nds = this.getIncidence().listIterator();
    int ndf = 0;
    while (nds.hasNext()) {
      Node node = (Node) nds.next();
      ndf += node.getNumberOfDegreesOfFreedomErrorSPR();
    }
    return ndf;
  }

  /**
   * Return the number of enriched degrees of freedom of this Element.
   * 
   * @return The number of degrees of freedom.
   */
  public int getNumberOfEnrichedDof() {
    return this.elm.getNumberOfEnrichedDof();
  }

  /**
   * Returns the cartesian nodal coordinates matrix of this Element.
   * 
   * @return The cartesian nodal coordinates matrix.
   */
  public IMatrix getCartesianNodalCoordsMatrix() {
    return this.elm.getCartesianNodalCoordsMatrix();
  }

  /**
   * Returns the cartesian nodal coordinates matrix of this Element.
   * 
   * @return The cartesian nodal coordinates matrix.
   */
  public IMatrix getLocalCartesianNodalCoordsMatrix() {
    return this.elm.getLocalCartesianNodalCoordsMatrix();
  }

  /**
   * Returns the cartesian nodal coordinates matrix of this Element.
   * 
   * @return The cartesian nodal coordinates matrix.
   */
  public IMatrix getGlobalCartesianNodalCoordsMatrix() {
    return this.elm.getGlobalCartesianNodalCoordsMatrix();
  }

  /**
   * Returns the cartesian nodal coordinates vector of this Element.
   * 
   * @return The cartesian nodal coordinates vector.
   */
  public IVector getCartesianNodalCoordsVector() {
    return this.elm.getCartesianNodalCoordsVector();
  }

  /**
   * Returns the updated cartesian nodal coordinates matrix of this Element.
   * 
   * @return The updated cartesian nodal coordinates matrix.
   */
  public IMatrix getUpdatedCartesianNodalCoordsMatrix() {
    return this.elm.getUpdatedCartesianNodalCoordsMatrix();
  }

  /**
   * Returns the cartesian nodal coordinates vector of this Element.
   * 
   * @return The cartesian nodal coordinates vector.
   */
  public IVector getUpdatedCartesianNodalCoordsVector() {
    return this.elm.getUpdatedCartesianNodalCoordsVector();
  }

  /**
   * Returns the cartesian nodal displacements matrix of this Element.
   * 
   * @return The cartesian nodal displacements matrix.
   */
  public IMatrix getCartesianNodalDisplacementsMatrix() {
    return this.getCartesianNodalDisplacementsMatrix();
  }

  /**
   * Returns the cartesian nodal displacements vector of this Element.
   * 
   * @return The cartesian nodal displacements vector.
   */
  public IVector getCartesianNodalDisplacementsVector() {
    return this.elm.getCartesianNodalDisplacementsVector();
  }

  /**
   * Sets DOF labels.
   */
  public void setDofLabels() {
    ArrayList<StringPointValues> nodalDoflabels = this.getAnalysisModel().getDofLabels(this.elm.getIncidence().size());
    ListIterator<ElementNode> nodes = this.elm.getIncidence().listIterator();
    int i = 0;
    StringPointValues oldDofs = new StringPointValues();
    StringPointValues newDofs = new StringPointValues();
    while (nodes.hasNext()) {
      ElementNode node = nodes.next();
      newDofs = nodalDoflabels.get(i);
      node.setDofLables(newDofs); // diferente de setar na chave
      if (node.getNodeValues(Node.DOF_LABELS) == null) {
        this.getNode(i).init(newDofs);
      } else {
        oldDofs = (StringPointValues) node.getNodeValues(Node.DOF_LABELS);
        if (newDofs.getSize() > oldDofs.getSize()) {
          this.getNode(i).init(newDofs);
        } else { // gfem
          this.getNode(i).init(oldDofs); // gfem
        }
      }
      i++;
    }
  }

  /**
   * Sets the DOF labels for the ZZ-BD error estimator.
   * 
   * @author Gabriela Fonseca
   */
  public void setDofLabelsErrorZZBD() {

    // Creating the standard DOF label
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("D0");

    // Adding the DOF label over the incidence
    ArrayList<StringPointValues> nodalDoflabels = new ArrayList<StringPointValues>();
    for (int i = 0; i < this.elm.getIncidence().size(); i++) {
      nodalDoflabels.add(i, spv);
    }

    ListIterator<ElementNode> nodes = this.elm.getIncidence().listIterator();

    int i = 0;

    StringPointValues oldDofs = new StringPointValues();
    StringPointValues newDofs = new StringPointValues();

    while (nodes.hasNext()) {

      ElementNode node = nodes.next();

      newDofs = nodalDoflabels.get(i); // spv: "D0"

      if (node.getNodeValues(Node.DOF_LABELS_ERROR) == null) {

        if (this.elementValuesContainsKey(GFemElement.DUAL_MODEL_ELEMENT)) {
          this.getNode(i).initErrorZZBDDualProblem(newDofs);
        } else {
          this.getNode(i).initErrorZZBD(newDofs); // Adds zeros to
          // Equations_Erros
        }

      } else { // DOF labels previously defined (enrichWithBranchFunctions or poly
               // method).

        oldDofs = (StringPointValues) node.getNodeValues(Node.DOF_LABELS_ERROR);

        if (newDofs.getSize() > oldDofs.getSize()) {
          if (this.elementValuesContainsKey(GFemElement.DUAL_MODEL_ELEMENT)) {
            this.getNode(i).initErrorZZBDDualProblem(newDofs);
          } else {
            this.getNode(i).initErrorZZBD(newDofs); // Adds zeros to
            // Equations_Erros
          }

        } else {
          if (this.elementValuesContainsKey(GFemElement.DUAL_MODEL_ELEMENT)) {
            this.getNode(i).initErrorZZBDDualProblem(oldDofs);
          } else {
            this.getNode(i).initErrorZZBD(oldDofs); // Adds zeros to
            // Equations_Erros
          }

        }
      }
      i++;
    }

  }

  public void setDofLabelsErrorSPR() {

    for (ElementNode elmN : this.getIncidence()) {

      Node node = elmN.getNode();
      
      if(this.elementValuesContainsKey(GFemElement.DUAL_MODEL_ELEMENT)) {
        node.initErrorSPRDualProblem();
      }else {
        node.initErrorSPR();
      }
      
    }

  }

  /**
   * Sets the DOF labels for the ZZ-BD error estimator.
   * 
   * @author Gabriela Fonseca
   */
  public void setDofLabelsErrorZZBDEnrichedGlobalProblem() {

    // Creating the standard DOF label
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("D0");

    // Adding the DOF label over the incidence
    ArrayList<StringPointValues> nodalDoflabels = new ArrayList<StringPointValues>();
    for (int i = 0; i < this.elm.getIncidence().size(); i++) {
      nodalDoflabels.add(i, spv);
    }

    ListIterator<ElementNode> nodes = this.elm.getIncidence().listIterator();

    int i = 0;

    StringPointValues oldDofs = new StringPointValues();
    StringPointValues newDofs = new StringPointValues();

    while (nodes.hasNext()) {

      ElementNode node = nodes.next();

      newDofs = nodalDoflabels.get(i); // spv: "D0"

      if (node.getNodeValues(Node.DOF_LABELS_ERROR).getStringPointValue().isEmpty()) {
        if (this.elementValuesContainsKey(GFemElement.DUAL_MODEL_ELEMENT)) {
          this.getNode(i).initErrorZZBDDualProblem(newDofs);
        } else {
          this.getNode(i).initErrorZZBD(newDofs); // Adds zeros to
          // Equations_Erros
        }

      } else { // DOF labels previously defined (enrichWithBranchFunctions
               // method).

        oldDofs = (StringPointValues) node.getNodeValues(Node.DOF_LABELS_ERROR);

        if (newDofs.getSize() > oldDofs.getSize()) {
          if (this.elementValuesContainsKey(GFemElement.DUAL_MODEL_ELEMENT)) {
            this.getNode(i).initErrorZZBDDualProblem(newDofs);
          } else {
            this.getNode(i).initErrorZZBD(newDofs); // Adds zeros to
            // Equations_Erros
          }

        } else {

          if (this.elementValuesContainsKey(GFemElement.DUAL_MODEL_ELEMENT)) {
            this.getNode(i).initErrorZZBDDualProblem(oldDofs);
          } else {
            this.getNode(i).initErrorZZBD(oldDofs); // Adds zeros to
            // Equations_Erros
          }
        }
      }
      i++;
    }
  }

  /**
   * Return the IVector containing the cartesian coordinates of a point.
   * 
   * @param point The natural coordinates of the point.
   * @return The IVector containing the cartesian coordinates of a point.
   */
  public IVector getCartesianPointCoords(double[] point) {
    return this.elm.getCartesianPointCoords(point);
  }

  /**
   * Return the Almansi Internal Variables in a provided point.
   * 
   * @param dg The Degeneration located in the point.
   * @return The IVector containing the Almansi Internal Variables in a provided
   *         point
   */
  public IVector getPointAlmansiInternalVariables(Degeneration dg) {
    return this.elm.getPointAlmansiInternalVariables(dg);
  }

  /**
   * Return the Green Internal Variables in a provided point.
   * 
   * @param dg The Degeneration located in the point.
   * @return The IVector containing the Gree Internal Variables in a provided
   *         point
   */
  public IVector getPointGreenInternalVariables(Degeneration dg) {
    return this.elm.getPointGreenInternalVariables(dg);
  }

  /**
   * Return the Internal Variables in a provided degeneration.
   * 
   * @param dg The degeneration.
   * @return The IVector containing the InternalVariables in a provided
   *         degeneration
   */
  public IVector getDegenerationInternalVariables(Degeneration dg) {
    return this.elm.getDegenerationInternalVariables(dg);
  }

  /**
   * Return the Internal Variables in a provided material point of a
   * degeneration.
   * 
   * @param dg The degeneration.
   * @param mplabel The material point label.
   * @param mp The material point label.
   * @return The IVector containing the InternalVariables in a provided material
   *         point of a degeneration.
   */
  public IVector getMpInternalVariables(Degeneration dg, String mplabel, MaterialPoint mp) {
    return this.elm.getMpInternalVariables(dg, mplabel, mp);
  }

  /**
   * Return the Internal Variables in a provided material point of a
   * degeneration.
   * 
   * @param dg The degeneration.
   * @param mplabel The material point label.
   * @return The IVector containing the InternalVariables in a provided material
   *         point of a degeneration.
   */
  public IVector getMpInternalVariables(Degeneration dg, String mplabel) {
    return this.elm.getMpInternalVariables(dg, mplabel);
  }

  /**
   * Return the Dual Internal Variables in a provided material point of a
   * degeneration.
   * 
   * @param dg The degeneration.
   * @param mplabel The material point label.
   * @return sigma The IVector containing the DualInternalVariables in a
   *         provided material point of a degeneration.
   * @throws Exception An Exception can be thrown
   */
  public IVector getMpDualInternalVariables(Degeneration dg, String mplabel) throws Exception {
    return this.elm.getMpDualInternalVariables(dg, mplabel);
  }

  @Override
  public IVector getMpDualInternalVariables(Degeneration dg, String mpLabel, MaterialPoint mp) throws Exception {
    return this.elm.getMpDualInternalVariables(dg, mpLabel, mp);
  }

  /**
   * The method returns the elementValues.
   * 
   * @return Returns The elementValues.
   */
  public HashMap<String, Object> getElementValues() {
    return this.elm.getElementValues();
  }

  /**
   * Returns the element point values.
   * 
   * @param key The key of the point values.
   * @return The node point values.
   */
  public Object getElementValues(String key) {
    return this.elm.getElementValues(key);
  }

  /**
   * The method set the field elementValues from the parameter elementValues.
   * 
   * @param elementValues The elementValues to set.
   */
  public void setElementValues(HashMap<String, Object> elementValues) {
    this.elm.setElementValues(elementValues);
  }

  /**
   * Sets an object at a key of Element Values.
   * 
   * @param key The key to set the object.
   * @param obj The object to set.
   */
  public void setElementValues(String key, Object obj) {
    this.elm.setElementValues(key, obj);
  }

  /**
   * Returns true if the element has the values for the key.
   * 
   * @param key The key of the values.
   * @return True if the element has the values for the key.
   */
  public boolean elementValuesContainsKey(String key) {
    return this.elm.elementValuesContainsKey(key);
  }

  /**
   * Returns the given point in natural coordinates.
   * 
   * @param aPoint The XYZ coordinates of the point.
   * @return natCoord The natural coordinates of the point.
   */
  public IPoint3d getNaturalCoords(IPoint3d aPoint) {
    return this.elm.getNaturalCoords(aPoint);
  }

  /**
   * Returns the problemDriver.
   * 
   * @return the problemDriver
   */
  public ProblemDriver getProblemDriver() {
    return this.elm.getProblemDriver();
  }

  /**
   * Sets the problemDriver.
   * 
   * @param problemDriver the problemDriver to set
   */
  public void setProblemDriver(ProblemDriver problemDriver) {
    this.elm.setProblemDriver(problemDriver);
  }

  /**
   * Sets the problem driver.
   */
  public void setProblemDriver() {
    this.elm.setProblemDriver();
    // Shape oldShape = this.getShape(); //store the old shape
    // Shape newShape = new EnrichedShape(); //make the new shape (now the
    // shape is enriched)
    // newShape.setOriginalShape(oldShape); //store the old shape into the
    // enrichedShape (will be important to construct the shapeFuction)
    // this.elm.setShape(newShape); //now the shape is enriched too
  }

  /**
   * Tells the element that the non-linear analysis iteration has ended. Then,
   * the element makes what he is supposed to do (default: does nothing).<br>
   * Used in FrameElement non-linear analysis.
   */
  public void setIterationEnd() {
  }

  /**
   * Returns the globalAnalysisModel.
   * 
   * @return the globalAnalysisModel
   */
  public AnalysisModel getGlobalAnalysisModel() {
    return this.elm.getGlobalAnalysisModel();
  }

  /**
   * Sets the globalAnalysisModel.
   * 
   * @param globalAnalysisModel the globalAnalysisModel to set
   */
  public void setGlobalAnalysisModel(AnalysisModel globalAnalysisModel) {
    this.elm.setGlobalAnalysisModel(globalAnalysisModel);
  }

  /**
   * Sets the dof indexes in the element according with global analysis
   * model.<br>
   * Method must be called after the method init() of the element.
   */
  public void setElementGlobalIndexes() {
    this.elm.setElementGlobalIndexes();
  }

  /**
   * Generates a list of the elements that combine with a given analysis model.
   * 
   * @param am The given analysis model
   * @return An array with the elements that combine with the given analysis
   *         model
   */
  public static ArrayList<Element> getCombinables(AnalysisModel am) {
    ArrayList<Element> elementList = new ArrayList<Element>();
    ArrayList<Element> all = Element.getInstanciables();
    for (int i = 0; i < all.size(); i++) {
      Element e = all.get(i);
      if (e.isCombinable(am)) {
        elementList.add(e);
      }
    }
    return elementList;
  }

  /**
   * Creates a instance of Element according with its label.
   * 
   * @param s The string label of the Element to be created
   * @return A instance of Element according with its label
   */
  public static Element createInstance(String s) {
    ArrayList<Element> all = Element.getInstanciables();
    for (int i = 0; i < all.size(); i++) {
      Element e = all.get(i);
      if (e.getLabel().equals(s.trim())) {
        return e;
      }
    }
    return null;
  }

  /**
   * Returns the local stiffness.
   * 
   * @return localStifness
   */
  public IMatrix getLocalStiffness() {
    return this.elm.getLocalStiffness();
  }

  @Override
  public void addDegeneration(Degeneration dg) {
    this.elm.addDegeneration(dg);
  }

  @Override
  public IVector extrapolatesToNodes(ArrayList<INaturalCoords> a, ArrayList<Double> d) {
    return this.elm.extrapolatesToNodes(a, d);
  }

  @Override
  public double getElmCoefficient() {
    return this.elm.getElmCoefficient();
  }

  @Override
  public void initDegenerations() {
    this.elm.initDegenerations();
  }

  @Override
  public boolean isCombinable(AnalysisModel a) {
    return this.elm.isCombinable(a);
  }

  @Override
  public void update() {
    this.elm.update();

    ArrayList<String> keys = new ArrayList<String>();
    keys.addAll(cracksIntegrationPoints.keySet());
    for (int i = 0; i < keys.size(); i++) {
      ListIterator<Degeneration> mps = cracksIntegrationPoints.get(keys.get(i)).listIterator();
      while (mps.hasNext()) {
        Degeneration degeneration = mps.next();
        degeneration.update();
      }
    }

    ListIterator<Degeneration> mps2 = getAdditionalDegenerations().listIterator();
    while (mps2.hasNext()) {
      Degeneration degeneration = mps2.next();
      ((GlobalLocalDegeneration) degeneration).additionalUpdate();
    }

  }

  /**
   * Inits the integration order of this element with the default integration
   * order informed by the shape. If another integration order was previously
   * informed, as to reduce it, this method does nothing.
   */
  private void initIntegrationOrder() {
    int[] integrationOrder = this.elm.getIntegrationOrder();
    if (integrationOrder == null) {
      integrationOrder = this.getShape().getDerivedIntegrationOrder();
    }
    if (integrationOrder[0] == 0) {
      int[] defaultIo = this.getShape().getDerivedIntegrationOrder();
      for (int i = 0; i < defaultIo.length; i++) {
        integrationOrder[i] = defaultIo[i];
      }
    }
  }

  /**
   * Gets the integration order of this element.
   * 
   * @return Returns the integration order of this element.
   */
  public int[] getIntegrationOrder() {
    return this.elm.getIntegrationOrder();
  }

  /**
   * Sets the integration order of this element.
   * 
   * @param io The IntegrationOrder to set.
   */
  public void setIntegrationOrder(int[] io) {
    this.elm.setIntegrationOrder(io);
  }

  /**
   * Getting penalty factor part from C Matrix.
   * 
   * @return penalty factor part from C Matrix
   * @throws Exception An Exception can be thrown
   */
  public IMatrix getCpm() throws Exception {
    return this.elm.getProblemDriver().getCpm(this);
  }

  /**
   * Returns the stiffness matrix related to the boundary conditions from the
   * global model in global-local analysis.
   */
  public IMatrix getCpmCauchy() throws Exception {
    return this.elm.getProblemDriver().getCpmCauchy(this);
  }

  /**
   * Returns the equivalent nodal forces related to the boundary conditions from
   * the global model in global-local analysis.
   * 
   * @return penalty factor part from e matrix
   */
  public IVector getRpm() {
    return this.elm.getProblemDriver().getRpm(this);
  }

  /**
   * Getting penalty factor part from E (related with restraint, so Rpm) Matrix.
   * 
   * @return penalty factor part from e matrix
   */
  public IVector getRpmCauchy() {
    return this.elm.getProblemDriver().getRpmCauchy(this);
  }

  public IVector getRpmCauchy2() {
    return ((GFemParametric) this.elm.getProblemDriver()).getRpmCauchy2(this);
  }

  /**
   * getElm.
   * 
   * @return element.
   */
  public ParametricElement getElm() {
    return elm;
  }

  /**
   * setElm.
   * 
   * @param elm element.
   */
  public void setElm(ParametricElement elm) {
    this.elm = elm;
  }

  /**
   * Verify if the element contains some node with Global Local Enrichment.
   * 
   * @return if exist some node with Global Local enrichment returns true
   */
  public boolean isEnrichedAsGlobalLocal() {
    boolean isEnriched = false;
    for (int i = 0; i < this.getIncidence().size(); i++) {
      for (int j = 0; j < this.getIncidence().get(i).getNode().getArrayNodeValues("ENRICHMENT_TYPE").size(); j++) {
        if (this.getIncidence().get(i).getNode().getArrayNodeValues("ENRICHMENT_TYPE").get(j) instanceof GlobalLocalEnrichment) {
          isEnriched = true;
        } else {

          // GMF - Stable Global-Local Enrichment:

          if (this.getIncidence().get(i).getNode().getArrayNodeValues("ENRICHMENT_TYPE").get(j) instanceof StableEnrichmentType) {
            StableEnrichmentType stableEnrich = (StableEnrichmentType) this.getIncidence().get(i).getNode().getArrayNodeValues("ENRICHMENT_TYPE").get(j);
            if (stableEnrich.getEnrich() instanceof GlobalLocalEnrichment) {
              isEnriched = true;
            }

          }
        }
      }
    }
    return isEnriched;
  }

  /**
   * Verify if the element contains some node with Global Local Enrichment.
   * 
   * @return if exist some node with Global Local enrichment returns true
   */
  public ArrayList<ElementNode> getNodesWithGlEnrichment() {
    ArrayList<ElementNode> nodesEnriched = new ArrayList<ElementNode>();
    for (int i = 0; i < this.getIncidence().size(); i++) {
      for (int j = 0; j < this.getIncidence().get(i).getNode().getArrayNodeValues("ENRICHMENT_TYPE").size(); j++) {
        if (this.getIncidence().get(i).getNode().getArrayNodeValues("ENRICHMENT_TYPE").get(j) instanceof GlobalLocalEnrichment) {
          nodesEnriched.add(this.getIncidence().get(i));
        }
      }
    }
    return nodesEnriched;
  }

  /**
   * Verifies if the element is in step 3 from Global Local Analysis.
   * 
   * @return true = element in step 3, false = element in step 1 or 2.
   */
  public boolean isStep3() {
    boolean answer = false;
    if ((this.elementValuesContainsKey("GLOBAL_ELEMENT"))) {
      if (((GFemElement) this.getElementValues("GLOBAL_ELEMENT")).elementValuesContainsKey("STEP_GL")) {
        int step = ((Integer) ((GFemElement) this.getElementValues("GLOBAL_ELEMENT")).getElementValues("STEP_GL"));
        if (step == 3) {
          answer = true;
        }
      }
    }

    // if(this.elementValuesContainsKey(STEP_GL)) {
    // int step = (int) this.getElementValues(STEP_GL);
    // if(step == 3) {
    // answer = true;
    // }
    // }
    return answer;
  }

  @Override
  public void setListOfSegments(List<Segment> listOfSegments) {
    // TODO Auto-generated method stub

  }

  /**
   * Returns the cracksIntegrationPoints.
   * 
   * @return the cracksIntegrationPoints
   */
  public HashMap<String, ArrayList<Degeneration>> getCracksIntegrationPoints() {
    return cracksIntegrationPoints;
  }

  public String getDiscontinuityType() {
    return discontinuityType;
  }

  public void setDiscontinuityType(String discontinuityType) {
    this.discontinuityType = discontinuityType;
  }

  /**
   * Return the traction in a provided point.
   * 
   * @author Larissa Novelli
   * @param a The array containing the tree natural coordinates of point.
   * @param directionVector direction.
   * @return sigma The IVector containing the dual internal variables in a
   *         provided point
   */
  public IVector getPointTraction2(double[] a, IVector directionVector, Element eSon) {

    // dualInternalVariable
    IVector dualVariable = new IVector(3);
    try {
      IVector strain = this.getPointInternalVariables2(a, eSon);
      dualVariable = this.getDegenerations().get(0).mountDualInternalVariableVector(strain);
    } catch (Exception e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
    } // only for linear case

    // mounting stress tensor
    IMatrix stressTensor = new IMatrix(2, 2);
    stressTensor.setElement(0, 0, dualVariable.getElement(0)); // sigmaxx
    stressTensor.setElement(0, 1, dualVariable.getElement(2)); // tauxy
    stressTensor.setElement(1, 0, dualVariable.getElement(2)); // tauxy
    stressTensor.setElement(1, 1, dualVariable.getElement(1)); // sigmayy

    // calculing traction vector
    IVector traction = new IVector(2);
    traction.mult(directionVector, stressTensor);

    return traction;
  }

  /**
   * Return the Internal Variables in a provided point.
   * 
   * @author Larissa Novelli
   * @param a The array containing the tree natural coordinates of the point.
   * @return iv The IVector containing the internal variables in a provided
   *         point
   */
  public IVector getPointInternalVariables2(double[] a, Element eSon) {
    IMatrix c = this.getCartesianNodalCoordsMatrix();

    IMatrix t = new IMatrix(this.getNumberOfDegreesOfFreedom(), this.getNumberOfDegreesOfFreedom());
    t.setIdentity();

    IMatrix matrixB;
    IMatrix dG = ((NewEnrichedShape) this.getShape()).getDerivedShapeFunction(a, this, eSon);
    IMatrix d2 = this.getShape().getSecondDerivedShapeFunction(a, c);
    IMatrix n = ((NewEnrichedShape) this.getShape()).getShapeFunction(a, this, eSon);
    matrixB = ((GFemAnalysisModel) this.getAnalysisModel()).getInternalVariablesOperator(dG, d2, n, c);
    matrixB = this.getDegenerations().get(0).internalVariableOperatorModifier(matrixB);

    IVector displ = new IVector(this.getStateVariables());
    return (matrixB.mul(t.mul(displ)));
  }

  /**
   * Return the Internal Variables in a provided point.
   * 
   * @author Larissa Novelli
   * @param dg The Degeneration located in the point.
   * @return The IVector containing the Internal Variables in a provided point
   */
  public IVector getPointInternalVariables2(Degeneration dg, Element eSon) {
    double[] a = dg.getRepresentation().getNaturalcoords().toDouble();
    IVector displ = new IVector(this.getStateVariables());
    IMatrix t = elm.getAnalysisModel().getTransformationMatrix(((NewEnrichedShape) elm.getShape()).getDerivedShapeFunction(a, this, eSon), this.getCartesianNodalCoordsMatrix());
    IMatrix matrixB;
    IMatrix dG = ((NewEnrichedShape) this.getShape()).getDerivedShapeFunction(a, this, eSon);
    matrixB = ((GFemAnalysisModel) this.getAnalysisModel()).getInternalVariablesOperator(dG, elm.getShape().getSecondDerivedShapeFunction(a, this.getCartesianNodalCoordsMatrix()),
        ((NewEnrichedShape) this.getShape()).getShapeFunction(a, this, eSon), this.getCartesianNodalCoordsMatrix());
    matrixB = dg.internalVariableOperatorModifier(matrixB);
    return (matrixB.mul(t.mul(displ)));
  }

  /**
   * Return the Internal Variables in a provided point.
   * 
   * @author Larissa Novelli
   * @param dg The Degeneration located in the point.
   * @return The IVector containing the Internal Variables in a provided point
   */
  public IVector getPointInternalVariablesAdditionalRepresentation(Degeneration dg, Element eSon) {
    double[] a = ((GlobalLocalDegeneration) dg).getAdditionalRepresentation().getNaturalcoords().toDouble();
    IVector displ = new IVector(this.getStateVariables());
    IMatrix t = elm.getAnalysisModel().getTransformationMatrix(((NewEnrichedShape) elm.getShape()).getDerivedShapeFunction(a, this, eSon), this.getCartesianNodalCoordsMatrix());
    IMatrix matrixB;
    IMatrix dG = ((NewEnrichedShape) this.getShape()).getDerivedShapeFunction(a, this, eSon);
    matrixB = ((GFemAnalysisModel) this.getAnalysisModel()).getInternalVariablesOperator(dG, elm.getShape().getSecondDerivedShapeFunction(a, this.getCartesianNodalCoordsMatrix()),
        ((NewEnrichedShape) this.getShape()).getShapeFunction(a, this, eSon), this.getCartesianNodalCoordsMatrix());
    matrixB = dg.internalVariableOperatorModifier(matrixB);
    return (matrixB.mul(t.mul(displ)));
  }

  /**
   * Returns the Mt matrix for kappa calculation in global-local analysis
   * 
   * @author Lais Benevides, modified by Gabriela Fonseca
   */
  public IMatrix getKappaCalculation() {
    GFemParametric pd = (GFemParametric) this.getProblemDriver();
    return pd.getKappaCalculation(this);
  }

  /**
   * Returns the Ad matrix of the ZZ-BD error estimator.
   * 
   * @author Gabriela Fonseca
   * @param model
   * @param d
   * @return
   * @throws Exception
   */
  // public IMatrix getAd(int d, Model model) throws Exception {
  // return ((GFemParametric) this.getProblemDriver()).getAd(d, this, model);
  // }

  /**
   * Returns the Ad matrix of the ZZ-BD error estimator.
   * 
   * @param model
   * @param d
   * @return
   * @throws Exception
   */
  // public IVector getFd(int d, Model model) throws Exception {
  // return ((GFemParametric) this.getProblemDriver()).getFd(d, this, model);
  // }

  // /**
  // * Changes the order of the incidence, according to the order of
  // * getShapeFunction() from class Q4. The first node is always the one in the
  // * lower right corner. Used in the ZZ-BD error estimator.
  // *
  // * @author Gabriela Fonseca * @return
  // */
  // public ArrayList<ElementNode> reorganizeIncidence() {
  //
  // ArrayList<ElementNode> oldIncidence = this.getIncidence();
  //
  // ArrayList<ElementNode> newIncidence = new ArrayList<ElementNode>();
  //
  // Node firstNode = oldIncidence.get(0);
  // double yFirstNode = firstNode.getY();
  //
  // Node secondNode = oldIncidence.get(1);
  // double ySecondNode = secondNode.getY();
  //
  // if (yFirstNode > ySecondNode) { // Trocar a ordem
  //
  // newIncidence.add(oldIncidence.get(1));
  // newIncidence.add(oldIncidence.get(2));
  // newIncidence.add(oldIncidence.get(3));
  // newIncidence.add(oldIncidence.get(0));
  //
  // } else {
  // newIncidence = oldIncidence;
  // }
  //
  // return newIncidence;
  //
  // }

  /**
   * Returns the position of a node in the incidence of this element. Used in
   * the ZZ-BD error estimator.
   * 
   * @author Gabriela Fonseca
   * @param node
   * @return
   */
  public int getIncidencePosition(Node node) {

    ArrayList<ElementNode> incidence = this.getIncidence();

    int position = 0;

    for (int i = 0; i < incidence.size(); i++) {
      Node aux = incidence.get(i).getNode();
      String label = aux.getLabel();
      if (label == node.getLabel()) {
        position = i;
      }

    }

    return position;
  }

  /**
   * Returns the recovered stresses at the gauss point.
   * 
   * @author Gabriela Fonseca
   */
  public IVector getRecoveredStressesAtGaussPoint(double[] naturalCoordsFather, IVector cartesianCoords) {

    IVector recoveredStresses = new IVector(3);

    if (this.isTransferRecovSPR()) {
      recoveredStresses = this.getRecoveredStressesAtGaussPointSPR(naturalCoordsFather, cartesianCoords);
    } else {

      // The shape functions of the recovered stress field:
      IVector shapeRecov_xx = this.getShapeFunctionRecoveredStresses(naturalCoordsFather, cartesianCoords).get(0);
      IVector shapeRecov_yy = this.getShapeFunctionRecoveredStresses(naturalCoordsFather, cartesianCoords).get(1);
      IVector shapeRecov_xy = this.getShapeFunctionRecoveredStresses(naturalCoordsFather, cartesianCoords).get(2);

      // The nodal parameters of the recovered solution:
      IVector nodalParameters_xx = new IVector(this.getNodalParametersErrorZZBD(1));
      IVector nodalParameters_yy = new IVector(this.getNodalParametersErrorZZBD(2));
      IVector nodalParameters_xy = new IVector(this.getNodalParametersErrorZZBD(3));

      // Shape functions x nodal parameters for each stress component:
      double recoveredStress_xx = IVector.mul(shapeRecov_xx, nodalParameters_xx);
      double recoveredStress_yy = IVector.mul(shapeRecov_yy, nodalParameters_yy);
      double recoveredStress_xy = IVector.mul(shapeRecov_xy, nodalParameters_xy);

      // Assembling the vector of the recovered stresses:
      recoveredStresses.setElement(0, recoveredStress_xx);
      recoveredStresses.setElement(1, recoveredStress_yy);
      recoveredStresses.setElement(2, recoveredStress_xy);
    }

    return recoveredStresses;

  }

  public IVector getRecoveredStressesAtGaussPointSPR(double[] naturalCoordsFather, IVector cartesianCoords) {

    IVector recoveredStresses = new IVector(3);

    // The shape functions of the recovered stress field:
    IVector pU = this.getShape().getOriginalShape().getShapeFunction(naturalCoordsFather, this.getCartesianNodalCoordsMatrix());

    // IVector nodalValuesXX = this.getNodalValuesRecoveredStresses(element, 1);
    // IVector nodalValuesYY = this.getNodalValuesRecoveredStresses(element, 2);
    // IVector nodalValuesXY = this.getNodalValuesRecoveredStresses(element, 3);

    for (int i = 0; i < this.getIncidence().size(); i++) {

      Node node = this.getIncidence().get(i).getNode();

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

      double sigmaP_xx = pVector.dot(a_xxVector);
      double sigmaP_yy = pVector.dot(a_yyVector);
      double sigmaP_xy = pVector.dot(a_xyVector);

      double singularValueXX = 0.0;
      double singularValueYY = 0.0;
      double singularValueXY = 0.0;

      double nodePU = pU.getElement(i);

      // Checking if the node is enriched with crack functions:
            if (node.nodeValuesContainsKey("EnrichedWithGL")) {

              IVector singularStresses = null;
              if (this.getMode()==1) {
                singularStresses = this.getSingularStressFieldMode1(cartesianCoords);

              } else if (this.getMode()==2) {
                singularStresses = this.getSingularStressFieldMode2(cartesianCoords);

              } else if (this.getMode()==3) {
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

    double kI = this.getkI();

    double kII = this.getkII();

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

    double kI = this.getkI();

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

    double kII = this.getkII();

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
          if (numberOfParam == 3 || numberOfParam == 2) {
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

    double kI = this.getkI();

    double kII = this.getkII();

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

  /**
   * Returns the polar coordinates of the point. See Appendix A of the phd
   * thesis of Rafael Marques Lins.
   * 
   * @author Gabriela Fonseca
   * @param cartesianCoordinates vector in global cartesian coordinates
   */
  public ArrayList<Double> getPolarCoordinates(IVector cartesianCoordinates) {

    double theta0 = 0.0;

    theta0 = this.getCurrentModelCrackTheta();
    IPoint3d crackTip = this.getCurrentModelCrackTip();

    double XcrackTip = crackTip.getX();
    double YcrackTip = crackTip.getY();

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
   * Returns the shapes functions of the recovered solution, evaluated at the
   * gauss point, following the incidence of the element.
   * 
   * @return ArrayList<IVector> that contains the shape function vectors for
   *         d=1, d=2 and d=3, respectively.
   * @author Gabriela Fonseca
   */
  public ArrayList<IVector> getShapeFunctionRecoveredStresses(double[] naturalCoordsFather, IVector cartesianCoords) {

    ArrayList<IVector> shapeFunctionsList = new ArrayList<IVector>(3);

    // One shape function vector for each stress component:
    IVector shapeFunctionVector_xx = new IVector(this.getNumberOfDegreesOfFreedomError());
    IVector shapeFunctionVector_yy = new IVector(this.getNumberOfDegreesOfFreedomError());
    IVector shapeFunctionVector_xy = new IVector(this.getNumberOfDegreesOfFreedomError());

    IMatrix cN = this.getLocalCartesianNodalCoordsMatrix();

    // Getting the incidence:
    ArrayList<ElementNode> incidence = this.getIncidence();

    int numberOfNodes = incidence.size();

    double pU = 0.0;

    int aux = 0;

    // The PU of the current element in the current gauss point:
    IVector shapeFunctionAtGaussPoint = this.getShape().getOriginalShape().getShapeFunction(naturalCoordsFather, cN);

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

            // Pensar em chamar de outra forma: GMF 07-06-22
            int mode = this.getMode();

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

            } else if (mode == 4 || mode == 3) {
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
          else if (enrich instanceof DiscontinuousEnrichment) {

            ArrayList<Double> multipliers = ((DiscontinuousEnrichment)enrich).getEnrichmentMultipliers(cartesianCoords, node, this).get(0);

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

  public String getDiscontTypeLabel() {
    return discontTypeLabel;
  }

  public void setDiscontTypeLabel(String discontTypeLabel) {
    this.discontTypeLabel = discontTypeLabel;
  }

  public ArrayList<Degeneration> getAdditionalDegenerations() {
    return additionalDegenerations;
  }

  public boolean simplifiedIsStep3() {
    boolean isStep3 = false;
    if (this.elm.getElementValues().containsKey(this.STEP_GL)) {
      int stepGl = (int) this.elm.getElementValues(this.STEP_GL);
      if (stepGl == 3) {
        isStep3 = true;
      }
    }
    return isStep3;
  }

  public ArrayList<NewLefmCrackGrowthByGfem> getListOfCracks() {
    return listOfCracks;
  }

  public void setListOfCracks(ArrayList<NewLefmCrackGrowthByGfem> listOfCracks) {
    this.listOfCracks = listOfCracks;
  }

  public int getD() {
    return d;
  }

  public void setD(int d) {
    this.d = d;
  }

  public boolean isAsymptoticProblemBoundaryConditions() {
    return asymptoticProblemBoundaryConditions;
  }

  public void setAsymptoticProblemBoundaryConditions(boolean asymptoticProblemBoundaryConditions) {
    this.asymptoticProblemBoundaryConditions = asymptoticProblemBoundaryConditions;
  }

  public boolean isTransferRecovSolution() {
    return transferRecovSolution;
  }

  public void setTransferRecovSolution(boolean transferRecovSolution) {
    this.transferRecovSolution = transferRecovSolution;
  }

  public int getMode() {
    return mode;
  }

  public void setMode(int mode) {
    this.mode = mode;
  }

  public boolean isTransferDiscontinuousStresses() {
    return transferDiscontinuousStresses;
  }

  public void setTransferDiscontinuousStresses(boolean transferDiscontinuousStresses) {
    this.transferDiscontinuousStresses = transferDiscontinuousStresses;
  }

  public boolean isTransferAverageStresses() {
    return transferAverageStresses;
  }

  public void setTransferAverageStresses(boolean transferAverageStresses) {
    this.transferAverageStresses = transferAverageStresses;
  }

  public boolean isTransferExactStresses() {
    return transferExactStresses;
  }

  public void setTransferExactStresses(boolean transferExactStresses) {
    this.transferExactStresses = transferExactStresses;
  }

//  public Double getEstimatedErrorZZBD() {
//    return estimatedErrorZZBD;
//  }
//
//  public void setEstimatedErrorZZBD(double estimatedErrorZZBD) {
//    this.estimatedErrorZZBD = estimatedErrorZZBD;
//  }

  public boolean isTransferRecovSPR() {
    return transferRecovSPR;
  }

  public void setTransferRecovSPR(boolean transferRecovSPR) {
    this.transferRecovSPR = transferRecovSPR;
  }

  public double getkI() {
    return kI;
  }

  public void setkI(double kI) {
    this.kI = kI;
  }

  public double getkII() {
    return kII;
  }

  public void setkII(double kII) {
    this.kII = kII;
  }

  public IPoint3d getCurrentModelCrackTip() {
    return currentModelCrackTip;
  }

  public void setCurrentModelCrackTip(IPoint3d currentModelCrackTip) {
    this.currentModelCrackTip = currentModelCrackTip;
  }

  public double getCurrentModelCrackTheta() {
    return currentModelCrackTheta;
  }

  public void setCurrentModelCrackTheta(double currentModelCrackTheta) {
    this.currentModelCrackTheta = currentModelCrackTheta;
  }

//  public Double getEstimatedErrorSPR() {
//    return estimatedErrorSPR;
//  }
//
//  public void setEstimatedErrorSPR(Double estimatedErrorSPR) {
//    this.estimatedErrorSPR = estimatedErrorSPR;
//  }
//
//  public Double getGoalOrientedError() {
//    return goalOrientedError;
//  }
//
//  public void setGoalOrientedError(Double goalOrientedError) {
//    this.goalOrientedError = goalOrientedError;
//  }

  // public boolean isCycle2() {
  // return cycle2;
  // }
  //
  // public void setCycle2(boolean cycle2) {
  // this.cycle2 = cycle2;
  // }

}