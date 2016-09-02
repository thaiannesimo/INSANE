/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */

package br.ufmg.dees.insane.model.bemmodel.element;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.BemAnalysisModel;
import br.ufmg.dees.insane.analysismodel.BemPlateReissnerMindlin;
import br.ufmg.dees.insane.fundamentalsolution.FundamentalSolution;
import br.ufmg.dees.insane.fundamentalsolution.ReissnerMindlinPlate;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.bemmodel.integration.BemIntegrator;
import br.ufmg.dees.insane.model.bemmodel.integration.BemRegularIntegrator;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.load.ElementLoad;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.BH20;
import br.ufmg.dees.insane.model.femmodel.shape.BH8;
import br.ufmg.dees.insane.model.femmodel.shape.BL1;
import br.ufmg.dees.insane.model.femmodel.shape.BL2;
import br.ufmg.dees.insane.model.femmodel.shape.BL3;
import br.ufmg.dees.insane.model.femmodel.shape.BQ4;
import br.ufmg.dees.insane.model.femmodel.shape.BQ8;
import br.ufmg.dees.insane.model.femmodel.shape.BT1;
import br.ufmg.dees.insane.model.femmodel.shape.BT3;
import br.ufmg.dees.insane.model.femmodel.shape.BU1;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.femmodel.shape.SubElementable;
import br.ufmg.dees.insane.model.femmodel.shape.T3;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.IntPointValues;
import br.ufmg.dees.insane.util.xfem.Segment;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.ListIterator;

/**
 * A class representing a BEM elements (Domain or boundary).
 * 
 * @since April 2012
 */
public class BemElement extends ParametricElement {

  private static final long serialVersionUID = 1L;

  // (* Keys for (HashMap) matrices. *)

  public static final String SR_FIRST_BIE_SECOND_KERNEL = "SR_FIRST_BIE_SECOND_KERNEL";
  public static final String SR_SECOND_BIE_SECOND_KERNEL = "SR_SECOND_BIE_SECOND_KERNEL";
  public static final String SR_NORMAL_SECOND_BIE_FIRST_KERNEL = "SR_NORMAL_SECOND_BIE_FIRST_KERNEL";
  public static final String SR_COORDINATE_SECOND_BIE_SECOND_KERNEL = "SR_COORDINATE_SECOND_BIE_SECOND_KERNEL";

  // --------------------------------------------------------------------

  public static final String FIRST_BIE = "FIRST_BIE";
  public static final String SECOND_BIE = "SECOND_BIE";

  public static final String FIRST_KERNEL = "FIRST_KERNEL";
  public static final String SECOND_KERNEL = "SECOND_KERNEL";
  public static final String THIRD_KERNEL = "THIRD_KERNEL";

  public static final String CDLTB_KERNEL = "CONSTANT_DOMAIN_LOAD_TO_BOUNDARY_KERNEL";

  // (* Displacement gradient matrices. *)

  public static final String GRADIENT_A = "GRADIENT_A";
  public static final String GRADIENT_B = "GRADIENT_B";
  public static final String GRADIENT_C = "GRADIENT_C";

  // --------------------------------------------------------------------

  private boolean internal = false;
  private boolean active = true;

  // --------------------------------------------------------------------

  // (* If the element is not to be used as an element to approximate
  // a non-linear analysis 'initial field' must be explicitly specified. *)

  private String fieldLabel;

  // (* Possible internal field labels. *)

  public static final String PRESCRIBED_DUAL_VARIABLE_FIELD = "PRESCRIBED_DUAL_VARIABLE_FIELD";
  public static final String PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD = "PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD";
  public static final String PRESCRIBED_INTERNAL_VARIABLE_FIELD = "PRESCRIBED_INTERNAL_VARIABLE_FIELD";
  public static final String INITIAL_FIELD = "INITIAL_FIELD";

  // --------------------------------------------------------------------

  /** @param fieldLabel The label to be set. */
  public void setFieldLabel(String fieldLabel) {
    this.fieldLabel = fieldLabel;
  }

  /** @return The element's fieldLabel */
  public String getFieldLabel() {
    return fieldLabel;
  }

  // --------------------------------------------------------------------

  /**
   * Get if this element is internal or not.
   * 
   * @return This element internal status (true/false).
   */
  public boolean isInternal() {
    return internal;
  }

  /**
   * Set this element internal status (true/false).
   * 
   * @param internal The boolean value to be set.
   */
  public void setInternal(boolean internal) {
    this.internal = internal;
  }

  /**
   * Get if this element is active-to-be-taken-into-account or not.
   * 
   * @return This element internal status (true/false).
   */
  public boolean isActive() {
    return active;
  }

  /**
   * Set this element active-to-be-taken-into-account status (true/false).
   * * @param internal The boolean value to be set.
   */
  public void setActive(boolean internal) {
    active = internal;
  }

  // --------------------------------------------------------------------

  /**
   * Sets the prescribed element conditions (tractions and initial domain
   * fields) on the elements ElmentNodes map. If discontinuous elements are
   * used, that is, a lambda parameter different from 1, the adequate value is
   * evaluated for the discontinuous node position.
   */
  public void setElementPrescribedConditionsOnMapElementNodesMap() {

    if (isActive()) {

      if (this.getElementValues().containsKey(Element.LINE_DUAL_VARIABLE)) {

        @SuppressWarnings("unchecked")
        ElementLoad eload = ((ArrayList<ElementLoad>) this.getElementValues()
            .get(Element.LINE_DUAL_VARIABLE)).get(0);

        assert (getIncidence().size() == eload.getPointLoadsList().size());

        double[][] definedNodalValues = new double[eload.getPointLoadsList().size()][eload
            .getPointLoadsList().get(0).getSize()];

        for (int i = 0; i < definedNodalValues.length; i++) {
          for (int j = 0; j < definedNodalValues[0].length; j++) {
            definedNodalValues[i][j] = eload.getPointLoadsList().get(i).getLoad(j);
          }
        }

        double[][] nodesNaturalCoords = ((SubElementable) getShape())
            .getNaturalNodalCoords(getShiftLambda()).transpose3().getMatrix();

        double[][] evaluatedNodalValues = new double[definedNodalValues.length][definedNodalValues[0].length];

        for (int i = 0; i < evaluatedNodalValues.length; i++) {
          evaluatedNodalValues[i] = getElementFieldApproximatedPointValue(nodesNaturalCoords[i],
              definedNodalValues, null);
        }

        for (int i = 0; i < evaluatedNodalValues.length; i++) {
          for (int j = 0; j < evaluatedNodalValues[0].length; j++) {

            if (isInternal()) {
              getIncidence().get(i).getElementNodeValues(fieldLabel).setPointValueAsDouble(j,
                  evaluatedNodalValues[i][j]);
            } else {
              getIncidence().get(i).getElementNodeValues(ElementNode.DUAL_VARIABLE)
                  .setPointValueAsDouble(j, evaluatedNodalValues[i][j]);
            }

          }
        }

      }
    }
  }

  /**
   * Gets the element node internal element field. Attention! If the field value
   * is not in the ElementNode map, the same field is searched in the BemNode
   * map. So mind to erased unwanted fields in the BemNode / ElementNode maps.
   * 
   * @param elmnode The element node.
   * @return The element node internal element field.
   */
  public ArrayList<Double> getElementNodeInternalElementField(ElementNode elmnode) {

    // (* Attention! If the field value is not in the ElementNode map, the same
    // field is searched in the BemNode map.
    // So mind to erase unwanted fields in the BemNode map. *)

    ArrayList<Double> dpv = null;
    if (elmnode.getElementNodeValues().containsKey(fieldLabel)) {
      dpv = elmnode.getElementNodeValues(fieldLabel).getDoublePointValue();
    } else if (elmnode.getNode().getNodeValues().containsKey(fieldLabel)) {
      dpv = elmnode.getNode().getNodeValues(fieldLabel).getDoublePointValue();
    }

    return dpv;

  }

  /**
   * Evaluates and return the approximate value of a field at a given point. The
   * field is defined by its nodal values. The point is defined in natural
   * coordinates.
   * 
   * @param pointNaturalCoords The natural coordinates which defines the point
   *          to be approximated the field.
   * @param nodalFieldValues The field nodal values. Each line is an incidence.
   *          Each column is a nodal value component. If the field is an scalar
   *          quantity, then only one column.
   * @param lb The discontinuous shift parameters.
   * @return The element node internal element field.
   */
  public double[] getElementFieldApproximatedPointValue(double[] pointNaturalCoords,
      double[][] nodalFieldValues, double[] lb) {

    IVector vecN = getShape().getShapeFunction(pointNaturalCoords, null);

    if (lb != null) {
      vecN = getShape().getShapeFunction(pointNaturalCoords, null, lb);
    }

    double[] var = new double[nodalFieldValues[0].length];

    assert (nodalFieldValues.length == vecN.getSize());

    for (int i = 0; i < nodalFieldValues.length; i++) {
      for (int j = 0; j < nodalFieldValues[0].length; j++) {
        var[j] += vecN.getElement(i) * nodalFieldValues[i][j];
      }
    }

    return var;

  }

  // --------------------------------------------------------------------

  /** {@inheritDoc} */
  public void init(AnalysisModel am, Material mat, ConstitutiveModel cm) {
    this.init();
  }

  @Override
  public void init() {

    if (isActive()) {
      if (!isInternal()) {

        // (* Boundary Element *)

        int nSize = getAnalysisModel().getDOFLabels().getSize();
        for (int n = 0; n < getIncidence().size(); n++) {
          IntPointValues equations = new IntPointValues();
          DoublePointValues dualVar = new DoublePointValues();
          for (int k = 0; k < nSize; k++) {
            equations.addPointValue(0);
            dualVar.addPointValue(0.0);
          }
          getIncidence().get(n).getElementNodeValues().put(ElementNode.EQUATIONS, equations);
          getIncidence().get(n).getElementNodeValues().put(ElementNode.DUAL_VARIABLE, dualVar);
        }
      } else {

        // (* Internal Element *)

        if (fieldLabel == null) {
          fieldLabel = INITIAL_FIELD;
        }

        int nSize = getNumberOfEquationsForInternalElementNodes();
        for (int n = 0; n < getIncidence().size(); n++) {
          IntPointValues equations = new IntPointValues();
          IntPointValues divEquations = new IntPointValues();
          for (int k = 0; k < nSize; k++) {
            equations.addPointValue(0);
            divEquations.addPointValue(0);
          }
          DoublePointValues fieldVar = new DoublePointValues();
          for (int i = 0; i < getNumberOfEquationsForInternalElementNodes(); i++) {
            fieldVar.addPointValue(0.0);
          }
          getIncidence().get(n).getElementNodeValues().put(ElementNode.EQUATIONS, equations);
          getIncidence().get(n).getElementNodeValues().put(ElementNode.DIVEQUATIONS, divEquations);
          getIncidence().get(n).getElementNodeValues().put(fieldLabel, fieldVar);
        }
      }
    }

  }

  /**
   * Get given BIE coefficients of this element for given collocation point.
   * 
   * @param cp The current collocation node.
   * @param coefficients A matrix to hold the coefficients with the collocation
   *          point at cp.
   * @param bieKey The current BIE key.
   */
  public void getC(BemNode cp, HashMap<String, IMatrix> coefficients, String bieKey) {

    HashMap<String, int[]> bieKernels = new HashMap<String, int[]>();
    HashMap<String, BemIntegrator> bieKernelsSingularIntegrators = new HashMap<String, BemIntegrator>();

    if (bieKey.equals(FIRST_BIE) || bieKey.equals(FIRST_BIE + SECOND_BIE)) {
      getFirstBieKernelsForIntegration(cp, bieKernels, bieKernelsSingularIntegrators);
    }

    if (bieKey.equals(SECOND_BIE) || bieKey.equals(FIRST_BIE + SECOND_BIE)) {
      getSecondBieKernelsForIntegration(cp, bieKernels, bieKernelsSingularIntegrators);
    }

    if (bieKey.equals(FIRST_BIE + CDLTB_KERNEL)) {
      if (!isInternal()) {
        bieKernels.put(bieKey,
            new int[] { FundamentalSolution.P, BemRegularIntegrator.SHAPE_KERNEL });
        bieKernelsSingularIntegrators.put(bieKey,
            BemIntegrator.createInstance(FundamentalSolution.P, this));
      }
    }

    if (bieKey.equals(SECOND_BIE + CDLTB_KERNEL)) {
      if (!isInternal()) {
        if (((BemProblemDriver) getProblemDriver()).getSecondBieKey()
            .equals(BemProblemDriver.DUAL_INTERNAL_VARIABLE)) {
          bieKernels.put(bieKey,
              new int[] { FundamentalSolution.Q, BemRegularIntegrator.SHAPE_KERNEL });
          bieKernelsSingularIntegrators.put(bieKey,
              BemIntegrator.createInstance(FundamentalSolution.Q, this));
        }
        if (((BemProblemDriver) getProblemDriver()).getSecondBieKey()
            .equals(BemProblemDriver.INTERNAL_VARIABLE)) {
          bieKernels.put(bieKey,
              new int[] { FundamentalSolution.QE, BemRegularIntegrator.SHAPE_KERNEL });
          bieKernelsSingularIntegrators.put(bieKey,
              BemIntegrator.createInstance(FundamentalSolution.QE, this));
        }

      }
    }

    ((BemProblemDriver) getProblemDriver()).getC(this, cp, coefficients, bieKernels,
        bieKernelsSingularIntegrators);

  }

  /**
   * @param cp The collocation node.
   * @param bieKernels A HashMap<String, int[]> with the kernels to be
   *          integrated.
   * @param bieKernelsSingularIntegrators A HashMap<String,
   *          BemSingularIntegrator> with the singular integration techniques to
   *          use when the collocation point belongs to the element.
   */
  private void getFirstBieKernelsForIntegration(BemNode cp, HashMap<String, int[]> bieKernels,
      HashMap<String, BemIntegrator> bieKernelsSingularIntegrators) {

    BemProblemDriver pd = (BemProblemDriver) getProblemDriver();

    if (!isInternal()) {

      // (* Boundary Element *)

      String formulation = pd.getFirstBIEFormulationKey(cp);

      bieKernels.put(BemElement.FIRST_BIE + BemElement.FIRST_KERNEL,
          new int[] { pd.getFirstBieFirstFundSol(), BemRegularIntegrator.SHAPE_KERNEL });
      bieKernels.put(BemElement.FIRST_BIE + BemElement.SECOND_KERNEL,
          new int[] { pd.getFirstBieSecondFundSol(), BemRegularIntegrator.SHAPE_KERNEL });

      bieKernelsSingularIntegrators.put(BemElement.FIRST_BIE + BemElement.FIRST_KERNEL,
          BemIntegrator.createInstance(pd.getFirstBieFirstFundSol(), this));

      if (formulation.equals(BemProblemDriver.CLASSICAL)) {

        bieKernelsSingularIntegrators.put(BemElement.FIRST_BIE + BemElement.SECOND_KERNEL,
            BemIntegrator.createInstance(pd.getFirstBieSecondFundSol(), this));

      }

      if (formulation.equals(BemProblemDriver.SELFREGULAR)) {

        bieKernels.put(SR_FIRST_BIE_SECOND_KERNEL,
            new int[] { pd.getFirstBieSecondFundSol(), BemRegularIntegrator.KERNEL });

        bieKernelsSingularIntegrators.put(SR_FIRST_BIE_SECOND_KERNEL, new BemRegularIntegrator());
        bieKernelsSingularIntegrators.put(BemElement.FIRST_BIE + BemElement.SECOND_KERNEL,
            new BemRegularIntegrator());

      }

    } else {

      // (* Internal Element *)

      int thirdFundSolKeyFirstBie = getFirstBIEInternalElementFundamentalSolution();
      bieKernels.put(BemElement.FIRST_BIE + BemElement.THIRD_KERNEL,
          new int[] { thirdFundSolKeyFirstBie, BemRegularIntegrator.SHAPE_KERNEL });
      bieKernelsSingularIntegrators.put(BemElement.FIRST_BIE + BemElement.THIRD_KERNEL,
          BemIntegrator.createInstance(thirdFundSolKeyFirstBie, this));

    }
  }

  /**
   * @param cp The collocation node.
   * @param bieKernels A HashMap<String, int[]> with the kernels to be
   *          integrated.
   * @param bieKernelsSingularIntegrators A HashMap<String,
   *          BemSingularIntegrator> with the singular integration techniques to
   *          use when the collocation point belongs to the element.
   */
  private void getSecondBieKernelsForIntegration(BemNode cp, HashMap<String, int[]> bieKernels,
      HashMap<String, BemIntegrator> bieKernelsSingularIntegrators) {

    BemProblemDriver pd = (BemProblemDriver) getProblemDriver();
    String formulation = pd.getSecondBIEFormulationKey(cp);

    String secondBIE = pd.getSecondBieKey();
    if (secondBIE != null && !secondBIE.equals(BemProblemDriver.NONE)) {

      if (!isInternal()) {

        // ----------------------
        // (* Boundary Element *)
        // ----------------------

        if (formulation.equals(BemProblemDriver.CLASSICAL)
            || formulation.equals(BemProblemDriver.SELFREGULAR)) {

          bieKernels.put(BemElement.SECOND_BIE + BemElement.FIRST_KERNEL,
              new int[] { pd.getSecondBieFirstFundSol(), BemRegularIntegrator.SHAPE_KERNEL });
          bieKernels.put(BemElement.SECOND_BIE + BemElement.SECOND_KERNEL,
              new int[] { pd.getSecondBieSecondFundSol(), BemRegularIntegrator.SHAPE_KERNEL });

          bieKernelsSingularIntegrators.put(BemElement.SECOND_BIE + BemElement.FIRST_KERNEL,
              new BemRegularIntegrator());
          bieKernelsSingularIntegrators.put(BemElement.SECOND_BIE + BemElement.SECOND_KERNEL,
              new BemRegularIntegrator());

        }

        if (formulation.equals(BemProblemDriver.SELFREGULAR)) {

          bieKernels.put(BemElement.SR_SECOND_BIE_SECOND_KERNEL,
              new int[] { pd.getSecondBieSecondFundSol(), BemRegularIntegrator.KERNEL });
          bieKernels.put(BemElement.SR_COORDINATE_SECOND_BIE_SECOND_KERNEL,
              new int[] { pd.getSecondBieSecondFundSol(), BemRegularIntegrator.COORDINATE_KERNEL });
          bieKernels.put(BemElement.SR_NORMAL_SECOND_BIE_FIRST_KERNEL,
              new int[] { pd.getSecondBieFirstFundSol(), BemRegularIntegrator.NORMAL_KERNEL });

          bieKernelsSingularIntegrators.put(BemElement.SR_SECOND_BIE_SECOND_KERNEL,
              new BemRegularIntegrator());
          bieKernelsSingularIntegrators.put(BemElement.SR_COORDINATE_SECOND_BIE_SECOND_KERNEL,
              new BemRegularIntegrator());
          bieKernelsSingularIntegrators.put(BemElement.SR_NORMAL_SECOND_BIE_FIRST_KERNEL,
              new BemRegularIntegrator());

        }

      } else {

        // ----------------------
        // (* Internal Element *)
        // ----------------------

        if (formulation.equals(BemProblemDriver.CLASSICAL)
            || formulation.equals(BemProblemDriver.SELFREGULAR)) {

          int thirdFundSolKeySecondBie = getSecondBIEInternalElementFundamentalSolution();
          bieKernels.put(BemElement.SECOND_BIE + BemElement.THIRD_KERNEL,
              new int[] { thirdFundSolKeySecondBie, BemRegularIntegrator.SHAPE_KERNEL });
          bieKernelsSingularIntegrators.put(BemElement.SECOND_BIE + BemElement.THIRD_KERNEL,
              BemIntegrator.createInstance(thirdFundSolKeySecondBie, this));

        }
      }
    }
  }

  // --------------------------------------------------------------------

  /**
   * Gets the first BIE fundamental solution key for the current field.
   * 
   * @return The first BIE fundamental solution key for the current field.
   */
  private int getFirstBIEInternalElementFundamentalSolution() {

    if (fieldLabel.equals(BemElement.PRESCRIBED_DUAL_VARIABLE_FIELD)) {
      if (getAnalysisModel() instanceof BemPlateReissnerMindlin) {
        return ReissnerMindlinPlate.U3;
      } else {
        return FundamentalSolution.U;
      }
    }
    if (fieldLabel.equals(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD)) {
      return FundamentalSolution.E;
    }
    if (fieldLabel.equals(BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD)) {
      return FundamentalSolution.R;
    }
    if (fieldLabel.equals(BemElement.INITIAL_FIELD)) {
      BemProblemDriver pd = (BemProblemDriver) getProblemDriver();
      if (pd.getInitialFieldLabel().equals(Degeneration.DIVAR)) {
        return FundamentalSolution.E;
      }
      if (pd.getInitialFieldLabel().equals(Degeneration.IVAR)) {
        return FundamentalSolution.R;
      }
    }

    throw new UnsupportedOperationException("Undefined fundamental solution for the first BIE.");

  }

  /**
   * Gets the second BIE fundamental solution key for the current field.
   * 
   * @return The second BIE fundamental solution key for the current field.
   */
  private int getSecondBIEInternalElementFundamentalSolution() {

    BemProblemDriver pd = (BemProblemDriver) getProblemDriver();

    if (pd.getSecondBieKey().equals(BemProblemDriver.DUAL_INTERNAL_VARIABLE)) {
      if (fieldLabel.equals(BemElement.PRESCRIBED_DUAL_VARIABLE_FIELD)) {
        if (getAnalysisModel() instanceof BemPlateReissnerMindlin) {
          return ReissnerMindlinPlate.D3;
        } else {
          return FundamentalSolution.D;
        }
      }
      if (fieldLabel.equals(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD)) {
        return FundamentalSolution.W;
      }
      if (fieldLabel.equals(BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD)) {
        return FundamentalSolution.V;
      }
      if (fieldLabel.equals(BemElement.INITIAL_FIELD)) {
        if (pd.getInitialFieldLabel().equals(Degeneration.DIVAR)) {
          return FundamentalSolution.W;
        }
        if (pd.getInitialFieldLabel().equals(Degeneration.IVAR)) {
          return FundamentalSolution.V;
        }
      }
    }

    if (pd.getSecondBieKey().equals(BemProblemDriver.INTERNAL_VARIABLE)) {
      if (fieldLabel.equals(BemElement.PRESCRIBED_DUAL_VARIABLE_FIELD)) {
        return FundamentalSolution.DE;
      }
      if (fieldLabel.equals(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD)) {
        return FundamentalSolution.WE;
      }
      if (fieldLabel.equals(BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD)) {
        return FundamentalSolution.VE;
      }
      if (fieldLabel.equals(BemElement.INITIAL_FIELD)) {
        if (pd.getInitialFieldLabel().equals(Degeneration.DIVAR)) {
          return FundamentalSolution.WE;
        }
        if (pd.getInitialFieldLabel().equals(Degeneration.IVAR)) {
          return FundamentalSolution.VE;
        }
      }
    }

    throw new UnsupportedOperationException("Undefined fundamental solution for the second BIE.");

  }

  /**
   * Gets the second BIE free term fundamental solution key for the current
   * field.
   * 
   * @return The second BIE free term fundamental solution key for the current
   *         field.
   */
  public int getSecondBIEInternalElementFreeTerm() {

    String secondBIE = ((BemProblemDriver) getProblemDriver()).getSecondBieKey();

    if (fieldLabel.equals(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD)) {
      if (secondBIE.equals(BemProblemDriver.DUAL_INTERNAL_VARIABLE)) {
        return FundamentalSolution.F;
      }
      if (secondBIE.equals(BemProblemDriver.INTERNAL_VARIABLE)) {
        return FundamentalSolution.FE;
      }
    }
    if (fieldLabel.equals(BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD)) {
      if (secondBIE.equals(BemProblemDriver.DUAL_INTERNAL_VARIABLE)) {
        return FundamentalSolution.H;
      }
      if (secondBIE.equals(BemProblemDriver.INTERNAL_VARIABLE)) {
        return FundamentalSolution.HE;
      }
    }
    if (fieldLabel.equals(BemElement.INITIAL_FIELD)) {
      BemProblemDriver pd = (BemProblemDriver) getProblemDriver();
      if (pd.getInitialFieldLabel().equals(Degeneration.DIVAR)) {
        if (secondBIE.equals(BemProblemDriver.DUAL_INTERNAL_VARIABLE)) {
          return FundamentalSolution.F;
        }
        if (secondBIE.equals(BemProblemDriver.INTERNAL_VARIABLE)) {
          return FundamentalSolution.FE;
        }
      }
      if (pd.getInitialFieldLabel().equals(Degeneration.IVAR)) {
        if (secondBIE.equals(BemProblemDriver.DUAL_INTERNAL_VARIABLE)) {
          return FundamentalSolution.H;
        }
        if (secondBIE.equals(BemProblemDriver.INTERNAL_VARIABLE)) {
          return FundamentalSolution.HE;
        }
      }
    }

    throw new UnsupportedOperationException(
        "Undefined free term fundamental solution for the second BIE.");
  }

  /**
   * Gets the number of equations per node for the current field.
   * 
   * @return The number of equations per node for the current field.
   */
  public int getNumberOfEquationsForInternalElementNodes() {

    if (fieldLabel.equals(BemElement.PRESCRIBED_DUAL_VARIABLE_FIELD)) {
      return getAnalysisModel().getDOFLabels().getSize();
    }

    if (fieldLabel.equals(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD)) {
      return getAnalysisModel().getNumberOfDualInternalVariables();
    }

    if (fieldLabel.equals(BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD)) {
      return getAnalysisModel().getNumberOfInternalVariables();
    }

    if (fieldLabel.equals(BemElement.INITIAL_FIELD)) {
      BemProblemDriver pd = (BemProblemDriver) getProblemDriver();
      if (pd.getInitialFieldLabel().equals(Degeneration.DIVAR)) {
        return getAnalysisModel().getNumberOfDualInternalVariables();
      }
      if (pd.getInitialFieldLabel().equals(Degeneration.IVAR)) {
        return getAnalysisModel().getNumberOfInternalVariables();
      }
    }

    throw new UnsupportedOperationException("Undefined fundamental solution for the first BIE.");

  }

  /**
   * Get the matrix which relates the locally recovered second variable to the
   * initial field at the evaluation point.
   * 
   * @param n A BemNode.
   * @param vNormal Outward normal.
   * @return The correspondent matrix.
   */
  public IMatrix getInternalElementContributionToRecoveryDueToInitialFieldTerms(BemNode n,
      IVector vNormal) {

    Material m = n.getDgn().getMaterial();
    BemAnalysisModel am = (BemAnalysisModel) getAnalysisModel();
    BemProblemDriver pd = (BemProblemDriver) getProblemDriver();

    String secondBIE = pd.getSecondBieKey();
    String initialField = pd.getInitialFieldLabel();

    if (fieldLabel.equals(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD)
        || (fieldLabel.equals(BemElement.INITIAL_FIELD)
            && initialField.equals(Degeneration.DIVAR))) {
      if (secondBIE.equals(BemProblemDriver.DUAL_INTERNAL_VARIABLE)) {
        return am.getStressRecoveryInitialStressTerms(vNormal, m.getPs());
      }
      if (secondBIE.equals(BemProblemDriver.INTERNAL_VARIABLE)) {
        return am.getStrainRecoveryInitialStressTerms(vNormal, m.getPs());
      }
    }

    if (fieldLabel.equals(BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD)
        || (fieldLabel.equals(BemElement.INITIAL_FIELD)
            && initialField.equals(Degeneration.IVAR))) {
      if (secondBIE.equals(BemProblemDriver.DUAL_INTERNAL_VARIABLE)) {
        return am.getStressRecoveryInitialStrainTerms(vNormal, m.getPs());
      }
      if (secondBIE.equals(BemProblemDriver.INTERNAL_VARIABLE)) {
        return am.getStrainRecoveryInitialStrainTerms(vNormal, m.getPs());
      }
    }

    throw new UnsupportedOperationException(
        "Undefined free term fundamental solution for the second BIE.");
  }

  // --------------------------------------------------------------------

  /**
   * Initializes the lambda values considering the element to be continuous,
   * i.e. lambda values = 1.0.
   */
  public void initDefaultLambdaValues() {

    Shape shape = getShape();

    if (this.getElementValues().get(Element.LAMBDA) == null) {
      double[] lb = null;
      if (shape instanceof BL2 || shape instanceof BL3) {
        lb = new double[2];
        for (int i = 0; i < 2; i++) {
          lb[i] = 1.0;
        }
      } else if (shape instanceof BT3) {
        lb = new double[3];
        for (int i = 0; i < 3; i++) {
          lb[i] = 0.0;
        }
      } else if (shape instanceof BQ4 || shape instanceof BQ8) {
        lb = new double[4];
        for (int i = 0; i < 4; i++) {
          lb[i] = 1.0;
        }
      } else if (shape instanceof BH8 || shape instanceof BH20) {
        lb = new double[8];
        for (int i = 0; i < 8; i++) {
          lb[i] = 1.0;
        }
      }
      this.getElementValues().put(Element.LAMBDA, lb);
    }

  }

  /**
   * Get the element's shift lambda.
   * 
   * @return The element's shift lambda.
   */
  public double[] getShiftLambda() {
    return (double[]) this.getElementValues(Element.LAMBDA);
  }

  /**
   * Evaluate the minimum distance between this element and the given node.
   * 
   * @param node A node.
   * @return The smallest distance between this element and the given node.
   */
  public double getMinDistance(Node node) {

    int iDim = getShape().getNumberOfNaturalCoords();

    double[] naturalGaussCoords = new double[iDim];
    IPoint3d cartesianGaussPoint = new IPoint3d(
        this.getCartesianPointCoords(naturalGaussCoords).toDoubleArray());

    double dR1 = node.getPoint().distance(cartesianGaussPoint);
    IVector dL = getElementLength();

    return (dR1 / dL.norm());

  }

  /**
   * Get the number of non-internal element's incidences.
   * 
   * @return An int nbi.
   */
  public int getNumberOfBoundaryIncidences() {

    int nbi = 0;

    for (int i = 0; i < this.getIncidence().size(); i++) {
      if (!((BemNode) this.getIncidence().get(i).getNode()).isInternal()) {
        nbi++;
      }
    }

    return nbi;
  }

  /**
   * Evaluate the mean value of element's sides length.
   * 
   * @return The mean value of element's sides length.
   */
  public double getElementMeanLengthOfSides() {

    IPoint3d[] bPoints = getElementsBoundaryPointsList();

    if (getShape() instanceof BU1) {

      return 0.0;

    } else if (getShape() instanceof BL2 || getShape() instanceof BL1) {

      return bPoints[0].distance(bPoints[1]);

    } else if (getShape() instanceof BL3) {

      return bPoints[0].distance(bPoints[2]) + bPoints[1].distance(bPoints[2]);

    } else if (getShape() instanceof BQ4) {

      double l1 = bPoints[0].distance(bPoints[1]);
      double l2 = bPoints[1].distance(bPoints[2]);
      double l3 = bPoints[2].distance(bPoints[3]);
      double l4 = bPoints[3].distance(bPoints[0]);
      return (l1 + l2 + l3 + l4) / 4.0;

    } else if (getShape() instanceof BQ8) {

      double l1 = bPoints[0].distance(bPoints[4]) + bPoints[1].distance(bPoints[4]);
      double l2 = bPoints[1].distance(bPoints[5]) + bPoints[2].distance(bPoints[5]);
      double l3 = bPoints[2].distance(bPoints[6]) + bPoints[3].distance(bPoints[6]);
      double l4 = bPoints[3].distance(bPoints[7]) + bPoints[0].distance(bPoints[7]);
      return (l1 + l2 + l3 + l4) / 4.0;

    } else if (getShape() instanceof BT3 || getShape() instanceof BT1) {

      double l1 = bPoints[0].distance(bPoints[1]);
      double l2 = bPoints[0].distance(bPoints[2]);
      double l3 = bPoints[1].distance(bPoints[2]);
      return (l1 + l2 + l3) / 3.0;

      // double l1 =
      // getIncidence().get(0).getNode().getPoint().distance(getIncidence().get(1).getNode().getPoint());
      // double l2 =
      // getIncidence().get(0).getNode().getPoint().distance(getIncidence().get(2).getNode().getPoint());
      // double l3 =
      // getIncidence().get(1).getNode().getPoint().distance(getIncidence().get(2).getNode().getPoint());
      // return (l1 + l2 + l3) / 3.0;

    } else {
      return 0.0;
    }

  }

  /**
   * Get the less distance from a given point to the element's incidences and
   * element's boundary points.
   * 
   * @param p An IPoint3d p.
   * @return A double dR.
   */
  public double getMinDistanceToAnIncidenceOrBoundaryPoint(IPoint3d p) {

    double dR = p.distance(this.getIncidence().get(0).getPoint());
    for (int i = 1; i < this.getIncidence().size(); i++) {
      if (dR > p.distance(this.getIncidence().get(i).getPoint())) {
        dR = p.distance(this.getIncidence().get(i).getPoint());
      }
    }

    IPoint3d[] bPoints = getElementsBoundaryPointsList();
    for (int i = 0; i < bPoints.length; i++) {
      if (dR > p.distance(bPoints[i])) {
        dR = p.distance(bPoints[i]);
      }
    }

    return dR;
  }

  /**
   * Get the Cartesian Coordinates of the point defined by the given natural
   * coords.
   * 
   * @param point the given natural coords.
   * @return A IVector containing the respective Cartesian coordinates.
   * @param lb The shift parameter.
   */
  public IVector getCartesianPointCoords(double[] point, double[] lb) {
    IMatrix matrixN = getAnalysisModel().getGeometricOperator(
        getShape().getShapeFunction(point, getCartesianNodalCoordsMatrix(), lb));
    IVector pointCoords = new IVector(matrixN.getNumRow());
    pointCoords.mul(matrixN, getCartesianNodalCoordsVector());
    return pointCoords;
  }

  /**
   * Get the Cartesian Coordinates of the point defined by the given natural
   * coords.
   * 
   * @param mNaturalCoordsTransf A IMatrix containing a transformation matrix
   *          for the natural coordinates.
   * @param point the given natural coords.
   * @param lb The shift parameter.
   * @return A IVector containing the respective Cartesian coordinates.
   */
  public IVector getCartesianPointCoords(IMatrix mNaturalCoordsTransf, double[] point,
      double[] lb) {
    IVector localNaturalCoords = getShape().getShapeFunction(point,
        getCartesianNodalCoordsMatrix());
    IVector naturalCoords = mNaturalCoordsTransf.mul(localNaturalCoords);
    IMatrix matrixN = getAnalysisModel().getGeometricOperator(naturalCoords);
    IVector pointCoords = new IVector(matrixN.getNumRow());
    pointCoords.mul(matrixN, getCartesianNodalCoordsVector());
    return pointCoords;
  }

  /**
   * Get the value of the outward normal of the boundary of the corresponding
   * BemNode considering this element.
   * 
   * @param n A BemNode
   * @return A IVector containing the values of the outward normal.
   */
  public IVector getNodeNormal(Node n) {

    int loc = coincidesWithWhichIncidence(n);

    IMatrix nodalnaturalCoords = getShape().getNaturalNodalCoords();
    double[] naturalCoords = new double[nodalnaturalCoords.getNumRow()];
    for (int i = 0; i < naturalCoords.length; i++) {
      naturalCoords[i] = nodalnaturalCoords.getElement(i, loc);
    }

    double[] lb = getShiftLambda();

    IMatrix cartesianNodalCoordsMatrix = getLocalCartesianNodalCoordsMatrix();
    IMatrix derivedShapeFunction = getShape().getDerivedShapeFunction(naturalCoords,
        cartesianNodalCoordsMatrix, lb);

    return getNormal(derivedShapeFunction, cartesianNodalCoordsMatrix);

  }

  /**
   * Get the value of the outward normal.
   * 
   * @param derivedShapeFunction The derivative of the shape function at the
   *          desired point.
   * @param cartesianNodalCoordsMatrix The matrix containing nodal coordinates
   *          in Cartesian system.
   * @return A IVector containing the values of the outward normal.
   */
  public IVector getNormal(IMatrix derivedShapeFunction, IMatrix cartesianNodalCoordsMatrix) {

    int numNaturalCoords = getShape().getNumberOfNaturalCoords();
    int dominion = getAnalysisModel().getDominion();

    switch (numNaturalCoords) {

    case 0:
      switch (dominion) {
      case 2:
        return new IVector(2);
      case 3:
        return new IVector(3);
      default:
        throw new UnsupportedOperationException(
            "\nUndefined dominion for outward normal evaluation. \n\n");
      }
    case 1:
      switch (dominion) {
      case 2:

        IMatrix tangentVectors = derivedShapeFunction.mul2(cartesianNodalCoordsMatrix);
        IVector vNormal = new IVector(2);
        vNormal.setElement(0, tangentVectors.getElement(0, 1));
        vNormal.setElement(1, -tangentVectors.getElement(0, 0));
        vNormal.scale(1 / vNormal.norm());
        return vNormal;

      case 3:
        return new IVector(3);
      default:
        throw new UnsupportedOperationException(
            "\nUndefined dominion for outward normal evaluation. \n\n");
      }
    case 2:
      switch (dominion) {
      case 2:
        return new IVector(2);
      case 3:

        IMatrix tangentVectors = derivedShapeFunction.mul2(cartesianNodalCoordsMatrix);
        IVector vNormal = new IVector(3);
        IVector tg1 = new IVector(3);
        tangentVectors.getRow(0, tg1);
        IVector tg2 = new IVector(3);
        tangentVectors.getRow(1, tg2);
        vNormal.cross(tg1, tg2);
        vNormal.scale(1 / vNormal.norm());
        return vNormal;

      default:
        throw new UnsupportedOperationException(
            "\nUndefined dominion for outward normal evaluation. \n\n");
      }
    case 3:
      switch (dominion) {
      case 2:
        return new IVector(2);
      case 3:
        return new IVector(3);
      default:
        throw new UnsupportedOperationException(
            "\nUndefined dominion for outward normal evaluation. \n\n");
      }
    default:
      throw new UnsupportedOperationException(
          "\nUndefined number of natural coordinates for outward normal evaluation. \n\n");
    }

  }

  /**
   * Get the angle between the outward normal of the boundary of the
   * corresponding BemNode considering the elements given.
   * 
   * @param n A BemNode.
   * @param elements A ArrayList with BemElement.
   * @return A IVector containing the values of the outward normal.
   */
  public double getAngleBetweenElementsOutwardNormalVectors(BemNode n,
      ArrayList<BemElement> elements) {

    double dTheta = 0.0;

    if (elements.size() == 2) {

      BemElement b0 = elements.get(0);
      b0.initDefaultLambdaValues();
      BemElement b1 = elements.get(1);
      b1.initDefaultLambdaValues();

      IVector vNormalb0 = b0.getNodeNormal(n);
      IVector vNormalb1 = b1.getNodeNormal(n);

      double dThetab0 = Math.atan2(vNormalb0.getElement(1), vNormalb0.getElement(0));
      double dThetab1 = Math.atan2(vNormalb1.getElement(1), vNormalb1.getElement(0));

      dTheta = dThetab1 - dThetab0;
      if ((Math.abs(dTheta) - Math.PI) > 1.0E-6) {
        if (dTheta >= 0.0) {
          dTheta = dTheta - 2.0 * Math.PI;
        } else {
          dTheta = dTheta + 2.0 * Math.PI;
        }
      }
    }

    if (elements.size() > 2) {
      throw new UnsupportedOperationException("\nOperation not defined.\n\n");
    }

    return dTheta;

  }

  /**
   * Evaluate the displacement gradient at given boundary node.
   * 
   * @param nbn A boundary node.
   * @return A IVector containing the displacement gradient values.
   */
  public IVector getDisplacementGradient(BemNode nbn) {

    int iDoF = nbn.getNumberOfDegreesOfFreedom();
    ElementNode nbnElementNode = getIncidence().get(coincidesWithWhichIncidence(nbn));

    HashMap<String, IMatrix> displacementGradientMatrices = getDisplacementGradientMatrices(nbn);
    IMatrix mAij = displacementGradientMatrices.get(BemElement.GRADIENT_A);
    IMatrix mBija = displacementGradientMatrices.get(BemElement.GRADIENT_B);

    IVector dGrad = new IVector(iDoF * iDoF);

    for (int i = 0; i < iDoF * iDoF; i++) {
      for (int j = 0; j < iDoF; j++) {

        double dAij = mAij.getElement(i, j);
        double dtj = nbnElementNode.getElementNodeValues(ElementNode.DUAL_VARIABLE)
            .getDoublePointValue(j);
        dGrad.addElement(i, dAij * dtj);

        for (int alpha = 0; alpha < getShape().getNumberOfNodes(); alpha++) {

          double dBija = mBija.getElement(i, iDoF * alpha + j);
          double duja = getIncidence().get(alpha).getNode().getNodeValues(Node.STATE_VARIABLE)
              .getDoublePointValue(j);
          dGrad.addElement(i, dBija * duja);

        }
      }
    }

    return dGrad;

  }

  /**
   * Evaluate the displacement gradient at given boundary node.
   * 
   * @param nbn A boundary node.
   * @return A IMatrix containing the gradient values.
   */
  public HashMap<String, IMatrix> getDisplacementGradientMatrices(BemNode nbn) {

    int iDoF = nbn.getNumberOfDegreesOfFreedom();
    int loc = coincidesWithWhichIncidence(nbn);
    int iNodesPerElem = getShape().getNumberOfNodes();

    BemAnalysisModel analysisModel = (BemAnalysisModel) getAnalysisModel();
    HashMap<String, Double> matValues = nbn.getDgn().getMaterial().getMaterialValues();

    IMatrix nodalnaturalCoords = getShape().getNaturalNodalCoords();
    double[] naturalCoords = new double[nodalnaturalCoords.getNumRow()];
    for (int i = 0; i < naturalCoords.length; i++) {
      naturalCoords[i] = nodalnaturalCoords.getElement(i, loc);
    }

    double[] lb = getShiftLambda();
    IMatrix cartesianNodalCoordsMatrix = getLocalCartesianNodalCoordsMatrix();
    IMatrix derivedShapeFunction = getShape().getDerivedShapeFunction(naturalCoords,
        cartesianNodalCoordsMatrix, lb);
    IVector normal = getNormal(derivedShapeFunction, cartesianNodalCoordsMatrix);

    IMatrix mAkmi = analysisModel.getDisplacementGradientAMatrix(matValues);
    IMatrix mBkmia = analysisModel.getDisplacementGradientBMatrix(matValues, derivedShapeFunction,
        cartesianNodalCoordsMatrix);

    IMatrix mLij = analysisModel.getLocalSystemRotationLMatrix(derivedShapeFunction,
        cartesianNodalCoordsMatrix, normal);

    IMatrix mArsj = new IMatrix(mAkmi.getNumRow(), mAkmi.getNumCol());
    IMatrix mNsBrsj = new IMatrix(mBkmia.getNumRow(), mBkmia.getNumCol());

    for (int r = 0; r < iDoF; r++) {
      for (int s = 0; s < iDoF; s++) {
        for (int k = 0; k < iDoF; k++) {
          for (int m = 0; m < iDoF; m++) {
            for (int i = 0; i < iDoF; i++) {
              for (int j = 0; j < iDoF; j++) {

                double dLkr = mLij.getElement(k, r);
                double dLms = mLij.getElement(m, s);
                double dLij = mLij.getElement(i, j);

                double dAkmi = mAkmi.getElement(iDoF * k + m, i);
                mArsj.addElement(iDoF * r + s, j, dLkr * dLms * dAkmi * dLij);

                for (int alpha = 0; alpha < iNodesPerElem; alpha++) {
                  double dBkmia = mBkmia.getElement(iDoF * k + m, iDoF * alpha + i);
                  mNsBrsj.addElement(iDoF * r + s, iDoF * alpha + j, dLkr * dLms * dBkmia * dLij);
                }

              }
            }
          }
        }
      }
    }

    HashMap<String, IMatrix> displacementGradientMatrices = new HashMap<String, IMatrix>();
    displacementGradientMatrices.put(BemElement.GRADIENT_A, mArsj);
    displacementGradientMatrices.put(BemElement.GRADIENT_B, mNsBrsj);

    return displacementGradientMatrices;

  }

  /**
   * Get the value of the tractions of the boundary of the corresponding BemNode
   * considering this element.
   * 
   * @param n A BemNode
   * @return A IVector containing the values of the tractions.
   */
  public IVector getNodeTraction(BemNode n) {
    int iDoF = n.getNumberOfDegreesOfFreedom();
    int loc = coincidesWithWhichIncidence(n);
    IVector vTractions = new IVector(iDoF);
    for (int i = 0; i < iDoF; i++) {
      vTractions.setElement(i, getIncidence().get(loc)
          .getElementNodeValues(ElementNode.DUAL_VARIABLE).getDoublePointValue(i));
    }

    return vTractions;

  }

  /**
   * Get the geometric shape.
   * 
   * @return geometricShape The geometric shape.
   */
  public Shape getGeometricShape() {
    return getShape();
  }

  /**
   * Evaluate the element's centroid.
   * 
   * @return The centroid point.
   */
  public IPoint3d getElementCentroid() {

    IVector centroidCoords = new IVector(3);

    for (int i = 0; i < this.getIncidence().size(); i++) {
      centroidCoords.addElement(0,
          this.getIncidence().get(i).getNode().getPoint().getX() / this.getIncidence().size());
      centroidCoords.addElement(1,
          this.getIncidence().get(i).getNode().getPoint().getY() / this.getIncidence().size());
      centroidCoords.addElement(2,
          this.getIncidence().get(i).getNode().getPoint().getZ() / this.getIncidence().size());
    }

    IPoint3d centroidPoint = new IPoint3d(centroidCoords.getElement(0),
        centroidCoords.getElement(1), centroidCoords.getElement(2));
    return centroidPoint;

  }

  /**
   * Evaluate the length of this element.
   * 
   * @return The length of this element.
   */
  public IVector getElementLength() {

    if (getShape() instanceof BU1) {

      IVector vLength = new IVector(1);
      vLength.setElement(0, 0);
      return vLength;

    } else if (getShape() instanceof BL2) {

      IVector vLength = new IVector(1);
      double distance = getIncidence().get(0).getNode().getPoint()
          .distance(getIncidence().get(1).getNode().getPoint());
      vLength.setElement(0, distance);
      return vLength;

    } else if (getShape() instanceof BL3) {

      IVector vLength = new IVector(1);
      double distance = getIncidence().get(0).getNode().getPoint()
          .distance(getIncidence().get(2).getNode().getPoint())
          + getIncidence().get(2).getNode().getPoint()
              .distance(getIncidence().get(1).getNode().getPoint());
      vLength.setElement(0, distance);
      return vLength;

    } else if (getShape() instanceof BQ4) {

      double distance1 = 0;
      double distance2 = 0;

      IVector vLength = new IVector(2);

      distance1 = getIncidence().get(0).getNode().getPoint()
          .distance(getIncidence().get(1).getNode().getPoint());
      distance2 = getIncidence().get(3).getNode().getPoint()
          .distance(getIncidence().get(2).getNode().getPoint());

      if (distance1 > distance2) {
        vLength.setElement(0, distance1);
      } else {
        vLength.setElement(0, distance2);
      }

      distance1 = getIncidence().get(0).getNode().getPoint()
          .distance(getIncidence().get(3).getNode().getPoint());
      distance2 = getIncidence().get(1).getNode().getPoint()
          .distance(getIncidence().get(2).getNode().getPoint());

      if (distance1 > distance2) {
        vLength.setElement(1, distance1);
      } else {
        vLength.setElement(1, distance2);
      }

      return vLength;

    } else if (getShape() instanceof T3) {

      double distance1 = 0;
      double distance2 = 0;
      double distance3 = 0;

      IVector vLength = new IVector(2);

      distance1 = getIncidence().get(0).getNode().getPoint()
          .distance(getIncidence().get(1).getNode().getPoint());
      distance2 = getIncidence().get(0).getNode().getPoint()
          .distance(getIncidence().get(2).getNode().getPoint());
      distance3 = getIncidence().get(1).getNode().getPoint()
          .distance(getIncidence().get(2).getNode().getPoint());

      if (distance1 > distance2) {
        if (distance1 > distance3) {
          vLength.setElement(0, distance1);
        } else {
          vLength.setElement(0, distance3);
        }
      } else {
        if (distance2 > distance3) {
          vLength.setElement(0, distance2);
        } else {
          vLength.setElement(0, distance3);
        }
      }

      return vLength;

    } else if (getShape() instanceof BQ8) {

      double distance1 = 0;
      double distance2 = 0;

      IVector vLength = new IVector(2);

      distance1 = getIncidence().get(0).getNode().getPoint()
          .distance(getIncidence().get(4).getNode().getPoint())
          + getIncidence().get(4).getNode().getPoint()
              .distance(getIncidence().get(1).getNode().getPoint());
      distance2 = getIncidence().get(3).getNode().getPoint()
          .distance(getIncidence().get(6).getNode().getPoint())
          + getIncidence().get(6).getNode().getPoint()
              .distance(getIncidence().get(2).getNode().getPoint());

      if (distance1 > distance2) {
        vLength.setElement(0, distance1);
      } else {
        vLength.setElement(0, distance2);
      }

      distance1 = getIncidence().get(0).getNode().getPoint()
          .distance(getIncidence().get(7).getNode().getPoint())
          + getIncidence().get(7).getNode().getPoint()
              .distance(getIncidence().get(3).getNode().getPoint());
      distance2 = getIncidence().get(1).getNode().getPoint()
          .distance(getIncidence().get(5).getNode().getPoint())
          + getIncidence().get(5).getNode().getPoint()
              .distance(getIncidence().get(2).getNode().getPoint());

      if (distance1 > distance2) {
        vLength.setElement(1, distance1);
      } else {
        vLength.setElement(1, distance2);
      }

      return vLength;

    } else {

      return new IVector(1);

    }

  }

  @Override
  public IMatrix getNodalPointInternalVariables() {

    int iNoIV = getAnalysisModel().getNumberOfInternalVariables();
    IMatrix nodalInternalVar = new IMatrix(iNoIV, getIncidence().size());
    for (int i = 0; i < getIncidence().size(); i++) {
      BemNode node = (BemNode) getIncidence().get(i).getNode();
      IVector nodalInternalVariables = new IVector(iNoIV);
      if (node.getDgn().getRepresentation().getConstitutiveVariables()
          .containsKey(Degeneration.IVAR)) {
        nodalInternalVariables = (IVector) node.getDgn().getRepresentation()
            .getConstitutiveVariables(Degeneration.IVAR);
      }
      if (nodalInternalVariables != null) {
        for (int j = 0; j < iNoIV; j++) {
          nodalInternalVar.setElement(j, i, nodalInternalVariables.getElement(j));
        }
      }
    }
    return nodalInternalVar;

  }

  @Override
  public IMatrix getNodalPointDualInternalVariables() throws Exception {

    int iNoDIV = getAnalysisModel().getNumberOfDualInternalVariables();
    IMatrix nodalDualInternalVar = new IMatrix(iNoDIV, getIncidence().size());
    for (int i = 0; i < getIncidence().size(); i++) {
      BemNode node = (BemNode) getIncidence().get(i).getNode();
      IVector nodalDualInternalVariables = new IVector(iNoDIV);
      if (node.getDgn().getRepresentation().getConstitutiveVariables()
          .containsKey(Degeneration.DIVAR)) {

        nodalDualInternalVariables = (IVector) node.getDgn().getRepresentation()
            .getConstitutiveVariables(Degeneration.DIVAR);

      }
      if (nodalDualInternalVariables != null) {
        for (int j = 0; j < iNoDIV; j++) {
          nodalDualInternalVar.setElement(j, i, nodalDualInternalVariables.getElement(j));
        }
      }
    }
    return nodalDualInternalVar;

  }

  // @Override
  // public IMatrix getExtrapolatedNodalPointDamageVariables() {
  //
  // int numRows = ((IVector) ((BemNode)
  // getIncidence().get(0).getNode()).getDgn().getRepresentation().getConstitutiveVariables().get(Degeneration.DAMAGE_VALUES)).getSize();
  // IMatrix damageVariables = new IMatrix(numRows, getIncidence().size());
  // for (int i = 0; i < getIncidence().size(); i++) {
  // BemNode node = (BemNode) getIncidence().get(i).getNode();
  // Degeneration dg = node.getDgn();
  // IVector iv = (IVector)
  // dg.getRepresentation().getConstitutiveVariables().get(Degeneration.DAMAGE_VALUES);
  // for (int j = 0; j < iv.getSize(); j++) {
  // damageVariables.setElement(j, i, iv.getElement(j));
  // }
  // }
  // return damageVariables;
  //
  // }

  @Override
  public IMatrix getExtrapolatedValues(String key, int nRow, int nCols, boolean isNormalized,
      double supValue, double infValue) {

    int numRows = ((IVector) ((BemNode) getIncidence().get(0).getNode()).getDgn()
        .getRepresentation().getConstitutiveVariables().get(key)).getSize();
    IMatrix values = new IMatrix(numRows, getIncidence().size());
    for (int i = 0; i < getIncidence().size(); i++) {
      BemNode node = (BemNode) getIncidence().get(i).getNode();
      Degeneration dg = node.getDgn();
      IVector iv = (IVector) dg.getRepresentation().getConstitutiveVariables().get(key);
      for (int j = 0; j < iv.getSize(); j++) {
        values.setElement(j, i, iv.getElement(j));
      }
    }
    return values;

  }

  /**
   * Returns the internal variable values at the point defined by the given
   * natural coordinates.
   * 
   * @param pointNaturalCoords The point natural coordinates.
   * @return A vector.
   */
  public IVector getExtrapolatedInternalVariable(double[] pointNaturalCoords) {

    IVector vecN = getShape().getShapeFunction(pointNaturalCoords, null, this.getShiftLambda());
    IVector var = new IVector(getAnalysisModel().getNumberOfInternalVariables());

    for (int i = 0; i < getIncidence().size(); i++) {
      IVector nodalVar = ((IVector) ((BemNode) this.getIncidence().get(i).getNode()).getDgn()
          .getRepresentation().getConstitutiveVariables(Degeneration.IVAR));

      for (int j = 0; j < var.getSize(); j++) {
        var.addElement(j, vecN.getElement(i) * nodalVar.getElement(j));
      }
    }

    return var;

  }

  /**
   * Returns the dual internal variable values at the point defined by the given
   * natural coordinates.
   * 
   * @param pointNaturalCoords The point natural coordinates.
   * @return A vector.
   */
  public IVector getExtrapolatedDualInternalVariable(double[] pointNaturalCoords) {

    IVector vecN = getShape().getShapeFunction(pointNaturalCoords, null, this.getShiftLambda());
    IVector var = new IVector(getAnalysisModel().getNumberOfDualInternalVariables());

    for (int i = 0; i < getIncidence().size(); i++) {
      IVector nodalVar = ((IVector) ((BemNode) this.getIncidence().get(i).getNode()).getDgn()
          .getRepresentation().getConstitutiveVariables(Degeneration.DIVAR));

      for (int j = 0; j < var.getSize(); j++) {
        var.addElement(j, vecN.getElement(i) * nodalVar.getElement(j));
      }
    }

    return var;

  }

  /**
   * Instantiate an array of elements corresponding to the outer boundaries of
   * this element.
   * 
   * @param cp The reference incidence.
   * @return An array list of elements.
   */
  public ArrayList<BemElement> instanciateOuterElementBoundaries(BemNode cp) {

    assert (getShape() instanceof SubElementable);

    int iSingularNode = this.coincidesWithWhichIncidenceOrBoundaryPoint(cp);

    ArrayList<BemElement> eBoundaries = new ArrayList<BemElement>();

    double[] lambdas = this.getShiftLambda().clone();

    if (coincidesWithAnElementBoundaryPoint(cp)) {
      lambdas = ((SubElementable) getShape()).getNaturalCoordsArrayToMakeSubElements(iSingularNode,
          this.getShiftLambda());
    }

    ArrayList<double[][]> elmsNaturalCoords = ((SubElementable) getShape())
        .getOuterBoundaryNodesNaturalCoordinates(iSingularNode + 1, lambdas);
    ListIterator<double[][]> elIterator = elmsNaturalCoords.listIterator();
    while (elIterator.hasNext()) {

      double[][] elmNaturalCoords = elIterator.next();
      BemElement be = new BemElement();
      be.setShape(((SubElementable) getShape()).getBoundaryShape());

      for (int i = 0; i < elmNaturalCoords.length; i++) {
        be.addNode(new BemNode(new IPoint3d(
            getCartesianPointCoords(elmNaturalCoords[i], this.getShiftLambda()).toDoubleArray()),
            "-"));
      }

      be.setAnalysisModel(getAnalysisModel());

      eBoundaries.add(be);

    }

    return eBoundaries;

  }

  /**
   * Instantiate an array of sub-elements in natural coords corresponding to the
   * incidence given.
   * 
   * @param cp The reference incidence.
   * @return An array list of sub-elements.
   */
  public ArrayList<BemElement> instanciateSubElements(BemNode cp) {

    assert (getShape() instanceof SubElementable);

    int iSingularNode = this.coincidesWithWhichIncidenceOrBoundaryPoint(cp);

    ArrayList<BemElement> eSubElements = new ArrayList<BemElement>();

    double[] lambdas = this.getShiftLambda().clone();

    if (coincidesWithAnElementBoundaryPoint(cp)) {
      lambdas = ((SubElementable) getShape()).getNaturalCoordsArrayToMakeSubElements(iSingularNode,
          this.getShiftLambda());
    }

    ArrayList<double[][]> elmsNaturalCoords = ((SubElementable) getShape())
        .getSubElementsNodesNaturalCoordinates(iSingularNode + 1, lambdas);
    ListIterator<double[][]> elIterator = elmsNaturalCoords.listIterator();
    while (elIterator.hasNext()) {

      double[][] elmNaturalCoords = elIterator.next();
      BemElement be = new BemElement();
      be.setShape(((SubElementable) getShape()).getSubElementShape());

      for (int i = 0; i < elmNaturalCoords.length; i++) {
        be.addNode(new BemNode(new IPoint3d(elmNaturalCoords[i]), "-"));
      }

      be.setAnalysisModel(getAnalysisModel());

      eSubElements.add(be);

    }

    return eSubElements;

  }

  /**
   * Check if the given node coordinates coincides exactly with one of this
   * element incidences'.
   * 
   * @param n A node.
   * @return A boolean.
   */
  public boolean containNodeAsIncidence(BemNode n) {
    for (int i = 0; i < this.getIncidence().size(); i++) {
      if (n.equals(this.getIncidence().get(i).getNode())) {
        return true;
      }
    }
    return false;
  }

  /**
   * Check if the given node coordinates coincides with one of this element
   * incidences or boundary points.
   * 
   * @param n A node.
   * @return A boolean.
   */
  public boolean coincidesWithAnElementIncidenceOrBoundaryPoint(BemNode n) {

    if (coincidesWithAnElementIncidence(n)) {
      return true;
    }
    if (coincidesWithAnElementBoundaryPoint(n)) {
      return true;
    }

    return false;

  }

  /**
   * Check if the given node coordinates coincides with one of this element
   * incidences.
   * 
   * @param n A node.
   * @return A boolean.
   */
  public boolean coincidesWithAnElementIncidence(BemNode n) {

    for (int i = 0; i < this.getIncidence().size(); i++) {
      if (n.coincides((BemNode) this.getIncidence().get(i).getNode())) {
        return true;
      }
    }
    return false;

  }

  /**
   * Check if the given node coordinates coincides with one of this element
   * boundary points.
   * 
   * @param n A node.
   * @return A boolean.
   */
  public boolean coincidesWithAnElementBoundaryPoint(BemNode n) {

    IPoint3d[] bpoints = getElementsBoundaryPointsList();
    for (int i = 0; i < bpoints.length; i++) {
      if (new BemNode(bpoints[i]).coincides(n)) {
        return true;
      }
    }
    return false;
  }

  /**
   * Get the incidence or boundary point position of the given node.
   * 
   * @param n A node.
   * @return An int.
   */
  public int coincidesWithWhichIncidenceOrBoundaryPoint(BemNode n) {

    if (coincidesWithAnElementIncidence(n)) {
      return coincidesWithWhichIncidence(n);
    }
    if (coincidesWithAnElementBoundaryPoint(n)) {
      return coincidesWithWhichBoundaryPoint(n);
    }
    throw new UnsupportedOperationException();

  }

  /**
   * Get the incidence position of the given node.
   * 
   * @param n A BemNode.
   * @return An int.
   */
  public int coincidesWithWhichIncidence(BemNode n) {

    for (int i = 0; i < this.getIncidence().size(); i++) {
      if (n.coincides((BemNode) this.getIncidence().get(i).getNode())) {
        return i;
      }
    }
    throw new UnsupportedOperationException();

  }

  /**
   * Get the incidence position of the given node.
   * 
   * @param n A Node.
   * @return An int.
   */
  public int coincidesWithWhichIncidence(Node n) {

    for (int i = 0; i < this.getIncidence().size(); i++) {
      if (BemNode.coincides(n, this.getIncidence().get(i).getNode())) {
        return i;
      }
    }
    throw new UnsupportedOperationException();

  }

  /**
   * Get the boundary point position of the given node.
   * 
   * @param n A node.
   * @return An int.
   */
  public int coincidesWithWhichBoundaryPoint(BemNode n) {

    IPoint3d[] bpoints = getElementsBoundaryPointsList();
    for (int i = 0; i < bpoints.length; i++) {
      if (new BemNode(bpoints[i]).coincides(n)) {
        return i;
      }
    }
    throw new UnsupportedOperationException();

  }

  /**
   * Get an array of points related with the nodes at the boundary of the
   * element. For continuous elements, these points are the same as the
   * element's nodes (incidences). For discontinuous elements, these points are
   * the original nodes (before "internalization") which can be different from
   * the incidences.
   * 
   * @return An array of points.
   */
  public IPoint3d[] getElementsBoundaryPointsList() {

    IPoint3d[] bPoints = new IPoint3d[getIncidence().size()];

    double[] lb = getShiftLambda();
    IMatrix bPointsNaturalCoords = getShape().getNaturalNodalCoords();
    IMatrix incidencesCoords = getCartesianNodalCoordsMatrix();

    for (int i = 0; i < getIncidence().size(); i++) {

      double[] coords = new double[getAnalysisModel().getDominion()];
      for (int j = 0; j < getAnalysisModel().getDominion(); j++) {

        double[] g = bPointsNaturalCoords.getColumn(i).toDoubleArray();
        IVector n = getShape().getShapeFunction(g, null, lb);
        IVector coord = incidencesCoords.getColumn(j);

        coords[j] = n.dot(coord);

      }

      bPoints[i] = new IPoint3d(coords);
    }

    return bPoints;
  }

  /**
   * Get a matrix which lines are points located at the boundary of the element.
   * For continuous elements, these points are the element's nodes (incidences).
   * For discontinuous elements, these points are the original nodes, before
   * "internalization".
   * 
   * @return A IMatrix.
   */
  public IMatrix getElementsBoundaryPoints() {

    IMatrix bPoints = new IMatrix(getIncidence().size(), getAnalysisModel().getDominion());

    double[] lb = getShiftLambda();
    IMatrix bPointsNaturalCoords = getShape().getNaturalNodalCoords();
    IMatrix incidencesCoords = getCartesianNodalCoordsMatrix();

    for (int i = 0; i < getIncidence().size(); i++) {
      for (int j = 0; j < getAnalysisModel().getDominion(); j++) {

        double[] g = bPointsNaturalCoords.getColumn(i).toDoubleArray();
        IVector n = getShape().getShapeFunction(g, null, lb);
        IVector coord = incidencesCoords.getColumn(j);

        bPoints.setElement(i, j, n.dot(coord));

      }
    }

    return bPoints;
  }

  @Override
  public String toString() {
    String s = "\n";
    s += getLabel();
    if (isActive()) {
      s += " >> Active";
    } else {
      s += " >> Inactive";
    }
    s += " >> " + getShape().getClass().getSimpleName();
    if (this.getElementValues().containsKey(Element.LAMBDA)
        && this.getElementValues(Element.LAMBDA) != null) {
      s += " >>";
      double[] lb = (double[]) this.getElementValues(Element.LAMBDA);
      for (int j = 0; j < lb.length; j++) {
        s += " " + lb[j];
      }
    }
    if (isInternal()) {
      s += " >> Internal";
    }
    if (getFieldLabel() != null) {
      s += " >> Field label: " + getFieldLabel();
    }
    if (!isInternal()) {
      for (int i = 0; i < getIncidence().size(); i++) {
        s += "\n     " + getIncidence().get(i).getNode().getLabel();
        if (getIncidence().get(i).getElementNodeValues()
            .containsKey(ElementNode.TRACTION_PRESCRIBED)) {
          ArrayList<Boolean> bpv = getIncidence().get(i)
              .getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue();
          for (int j = 0; j < bpv.size(); j++) {
            s += "\t" + bpv.get(j);
          }
        }
        s += "\tExpEqs: ";
        if (getIncidence().get(i).getElementNodeValues().containsKey(ElementNode.EQUATIONS)) {
          ArrayList<Integer> ipv = getIncidence().get(i).getElementNodeValues(ElementNode.EQUATIONS)
              .getIntPointValue();
          for (int j = 0; j < ipv.size(); j++) {
            s += "\t" + ipv.get(j);
          }
        }
        s += "\tDualVariale: ";
        if (getIncidence().get(i).getElementNodeValues().containsKey(ElementNode.DUAL_VARIABLE)) {
          ArrayList<Double> array = getIncidence().get(i)
              .getElementNodeValues(ElementNode.DUAL_VARIABLE).getDoublePointValue();
          for (int j = 0; j < array.size(); j++) {
            s += "\t" + array.get(j);
          }
        }
      }
    } else {
      for (int i = 0; i < getIncidence().size(); i++) {
        s += "\n" + getIncidence().get(i).getNode().getLabel();
        s += "\tDIVEqs: ";
        if (getIncidence().get(i).getNode().getNodeValues().containsKey(Node.DIVEQUATIONS)) {
          ArrayList<Integer> ipv = getIncidence().get(i).getNode().getNodeValues(Node.DIVEQUATIONS)
              .getIntPointValue();
          for (int j = 0; j < ipv.size(); j++) {
            s += "\t" + ipv.get(j);
          }
        }
      }
    }
    s += "\n";
    for (int i = 0; i < getIncidence().size(); i++) {
      s += getIncidence().get(i).getNode().toString();
    }
    return s;
  }

  /**
   * Create an array of IVector with the normal directions of each node.
   * 
   * @return An IVector[].
   */
  public IVector[] getBoudaryElementNodalNormals() {

    IVector[] dir = new IVector[this.getIncidence().size()];
    for (int i = 0; i < this.getIncidence().size(); i++) {
      dir[i] = this.getNodeNormal(this.getIncidence().get(i));
    }

    return dir;

  }

  /**
   * Create an array of IVector with the normal directions, scaled by a factor
   * of each node.
   * 
   * @param factor a double.
   * @return An IVector[].
   */
  public IVector[] getBoudaryElementNodalScaledNormals(double factor) {

    IVector[] dir = new IVector[this.getIncidence().size()];
    for (int i = 0; i < this.getIncidence().size(); i++) {
      dir[i] = this.getNodeNormal(this.getIncidence().get(i));
      dir[i].scale(factor);
    }

    return dir;

  }

  @Override
  public void addDegeneration(Degeneration dg) {
    getDegenerations().add(dg);
  }

  @Override
  public void initDegenerations() {
    // TODO Auto-generated method stub
  }

  @Override
  public IVector extrapolatesToNodes(ArrayList<INaturalCoords> a, ArrayList<Double> d) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public double getElmCoefficient() {
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public boolean isCombinable(AnalysisModel a) {
    // TODO Auto-generated method stub
    return false;
  }

  @Override
  public void setListOfSegments(List<Segment> listOfSegments) {
    // TODO Auto-generated method stub

  }

}
