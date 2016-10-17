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

package br.ufmg.dees.insane.model.bemmodel.problemdriver;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.BemAnalysisModel;
import br.ufmg.dees.insane.fundamentalsolution.FundamentalSolution;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.integration.BemIntegrationCriteria;
import br.ufmg.dees.insane.model.bemmodel.integration.BemIntegrator;
import br.ufmg.dees.insane.model.bemmodel.integration.BemRegularIntegrator;
import br.ufmg.dees.insane.model.bemmodel.integration.BemRegularTriangularElementsIntegrator;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.femmodel.shape.BT3;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.HashMap;
import java.util.Iterator;

/**
 * A class defining a BEM problem driver.
 * 
 * @author Filipe Emanuel, Rodrigo Peixoto
 * @since June 2011
 */
public class BemProblemDriver extends ProblemDriver {

  /** */
  private static final long serialVersionUID = 1L;

  private String label;

  public static final String CLASSICAL = "C";
  public static final String SELFREGULAR = "SR";
  public static final String INDIRECTCPV = "ICPV";
  public static final String BOUNDARY_RECOVERY = "BR";

  // ---------------------------------------------------------

  public static final String STATE_VARIABLE_BIE = "SBIE";

  public static final String INTERNAL_VARIABLE = "IVBIE";
  public static final String DUAL_INTERNAL_VARIABLE = "DIVBIE";

  public static final String NONE = "NONE";

  // ---------------------------------------------------------

  private String firstBIEKey;
  private String firstBIEBoundaryFormulationKey;
  private String firstBIEDomainFormulationKey;

  private int dispBieFirstFundSol;
  private int dispBieSecondFundSol;

  // ---------------------------------------------------------

  private String secondBIEKey;
  private String secondBIEBoundaryFormulationKey;
  private String secondBIEDomainFormulationKey;

  private int secondBieFirstFundSol;
  private int secondBieSecondFundSol;

  private String secondBIEVariableLabel;

  // ---------------------------------------------------------

  private String initialFieldLabel;

  // ---------------------------------------------------------

  private FundamentalSolution fundamentalSolution;
  private BemIntegrationCriteria integrationCriteria;

  // ---------------------------------------------------------

  @Override
  public String getLabel() {
    return label;
  }

  /** @param label The label to be set. */
  public void setLabel(String label) {
    this.label = label;
  }

  /**
   * @param firstBIE A String which defines the first BIE to be used.
   * @param boundaryFormulation A String which defines which formulation to use
   *          for boundary nodes.
   * @param domainFormulation A String which defines which formulation to use
   *          for domain nodes.
   */
  public void setFirstBIE(String firstBIE, String boundaryFormulation, String domainFormulation) {

    firstBIEKey = firstBIE;

    if (firstBIE.equals(BemProblemDriver.STATE_VARIABLE_BIE)) {

      setDispBieFirstFundSol(FundamentalSolution.U);
      setDispBieSecondFundSol(FundamentalSolution.T);

    }

    firstBIEBoundaryFormulationKey = boundaryFormulation;
    firstBIEDomainFormulationKey = domainFormulation;

  }

  /**
   * @param secondBIE An String which defines the second BIE to be used.
   * @param boundaryFormulation A String which defines which formulation to use
   *          for boundary nodes.
   * @param domainFormulation A String which defines which formulation to use
   *          for domain nodes.
   */
  public void setSecondBIE(String secondBIE, String boundaryFormulation, String domainFormulation) {

    secondBIEKey = secondBIE;

    if (secondBIE.equals(BemProblemDriver.DUAL_INTERNAL_VARIABLE)) {
      setSecondBieFirstFundSol(FundamentalSolution.D);
      setSecondBieSecondFundSol(FundamentalSolution.S);
      setSecondBIEVariableLabel(Degeneration.DIVAR);
    }

    if (secondBIE.equals(BemProblemDriver.INTERNAL_VARIABLE)) {
      setSecondBieFirstFundSol(FundamentalSolution.DE);
      setSecondBieSecondFundSol(FundamentalSolution.SE);
      setSecondBIEVariableLabel(Degeneration.IVAR);
    }

    secondBIEBoundaryFormulationKey = boundaryFormulation;
    secondBIEDomainFormulationKey = domainFormulation;

  }

  /**
   * Integrates the coefficients of a element.
   * 
   * @param e The internal element to be integrated.
   * @param cp The collocation node.
   * @param coefficients A matrix to hold the coefficients with the collocation
   *          point at cp.
   * @param bieKernelsToIntegrate A HashMap<String, int[]> with the kernels to
   *          be integrated.
   * @param singularIntegrators A HashMap<String, BemSingularIntegrator> with
   *          the singular integration techniques to use when the collocation
   *          point belongs to the element.
   */
  public void getC(BemElement e, BemNode cp, HashMap<String, IMatrix> coefficients,
      HashMap<String, int[]> bieKernelsToIntegrate, HashMap<String, BemIntegrator> singularIntegrators) {

    // if (e.containNodeAsIncidence(cp)) {
    if (e.coincidesWithAnElementIncidenceOrBoundaryPoint(cp)) {

      for (Iterator<String> kernels = singularIntegrators.keySet().iterator(); kernels.hasNext();) {

        String kernelKey = kernels.next();
        int[] kernelToIntegrate = bieKernelsToIntegrate.get(kernelKey);
        BemIntegrator singularIntegrator = singularIntegrators.get(kernelKey);

        singularIntegrator.integrate(coefficients, kernelKey, kernelToIntegrate, e, cp, fundamentalSolution);

      }

    } else {

      int io = getIntegrationCriteria().getNumberOfGaussPoints(e, cp, fundamentalSolution);

      if (e.getShape() instanceof BT3) {

        BemRegularTriangularElementsIntegrator.integrate(coefficients, bieKernelsToIntegrate, e, cp, io,
            fundamentalSolution);

      } else {

        BemRegularIntegrator.integrate(coefficients, bieKernelsToIntegrate, e, cp, io, fundamentalSolution);

      }

    }

  }

  /**
   * Get the matrix which relates the displacement gradient to the reduced
   * stress or strain vector for the second BIE.
   * 
   * @param n A BemNode.
   * @param am A BemAnalysisModel.
   * @return The correspondent matrix.
   */
  public IMatrix getDisplacementGradientSecondBIETMatrix(BemNode n, BemAnalysisModel am) {
    if (secondBIEVariableLabel.equals(Degeneration.DIVAR)) {
      return am.getDisplacementGradientTStressMatrix(n.getDgn().getMaterial().getMaterialValues());
    } else if (secondBIEVariableLabel.equals(Degeneration.IVAR)) {
      return am.getDisplacementGradientTStrainMatrix();
    } else {
      throw new UnsupportedOperationException("Operation not supported");
    }
  }

  /** @return The problemdriver's fundamental solution */
  public FundamentalSolution getFundamentalSolution() {
    return fundamentalSolution;
  }

  /**
   * @param fundamentalSolution The FundamentalSolution to be set as the
   *          problemdriver's
   */
  public void setFundamentalSolution(FundamentalSolution fundamentalSolution) {
    this.fundamentalSolution = fundamentalSolution;
  }

  /** @return The problemdriver's integration criteria */
  public BemIntegrationCriteria getIntegrationCriteria() {
    return integrationCriteria;
  }

  /**
   * @param integrationCriteria The integration criteria to be set as the
   *          problemdriver's
   */
  public void setIntegrationCriteria(BemIntegrationCriteria integrationCriteria) {
    this.integrationCriteria = integrationCriteria;
  }

  /** @return The problemdriver's firstBIEChoice */
  public String getFirstBieChoice() {
    return firstBIEKey;
  }

  /**
   * @param n A BemNode.
   * @return The problemdriver's firstBIEFormulationKey
   */
  public String getFirstBIEFormulationKey(BemNode n) {
    if (!n.isInternal()) {
      return firstBIEBoundaryFormulationKey;
    } else {
      return firstBIEDomainFormulationKey;
    }
  }

  /** @return The problemdriver's firstBIEBoundaryFormulationKey */
  public String getFirstBIEBoundaryFormulationKey() {
    return firstBIEBoundaryFormulationKey;
  }

  /** @return The problemdriver's firstBIEDomainFormulationKey */
  public String getFirstBIEDomainFormulationKey() {
    return firstBIEDomainFormulationKey;
  }

  /** @param firstBIEBoundaryFormulationKey The key to be set */
  public void setFirstBIEBoundaryFormulationKey(String firstBIEBoundaryFormulationKey) {
    this.firstBIEBoundaryFormulationKey = firstBIEBoundaryFormulationKey;
  }

  /** @param firstBIEDomainFormulationKey The key to be set */
  public void setFirstBIEDomainFormulationKey(String firstBIEDomainFormulationKey) {
    this.firstBIEDomainFormulationKey = firstBIEDomainFormulationKey;
  }

  /** @return The problemdriver's secondBIEChoice */
  public String getSecondBieKey() {
    return secondBIEKey;
  }

  /**
   * @param n A BemNode.
   * @return The problemdriver's secondBIEFormulationKey
   */
  public String getSecondBIEFormulationKey(BemNode n) {
    if (!n.isInternal()) {
      return secondBIEBoundaryFormulationKey;
    } else {
      return secondBIEDomainFormulationKey;
    }
  }

  /** @return The problemdriver's secondBIEBoundaryFormulationKey */
  public String getSecondBIEBoundaryFormulationKey() {
    return secondBIEBoundaryFormulationKey;
  }

  /** @return The problemdriver's secondBIEDomainFormulationKey */
  public String getSecondBIEDomainFormulationKey() {
    return secondBIEDomainFormulationKey;
  }

  /** @param secondBIEBoundaryFormulationKey The key to be set */
  public void setSecondBIEBoundaryFormulationKey(String secondBIEBoundaryFormulationKey) {
    this.secondBIEBoundaryFormulationKey = secondBIEBoundaryFormulationKey;
  }

  /** @param secondBIEDomainFormulationKey The key to be set */
  public void setSecondBIEDomainFormulationKey(String secondBIEDomainFormulationKey) {
    this.secondBIEDomainFormulationKey = secondBIEDomainFormulationKey;
  }

  /** @return The problemdriver's initialFieldLabel */
  public String getInitialFieldLabel() {
    return initialFieldLabel;
  }

  /** @param initialFieldLabel The key to be set */
  public void setInitialFieldLabel(String initialFieldLabel) {
    this.initialFieldLabel = initialFieldLabel;
  }

  /** @return The problemdriver's dispBieFirstFundSol */
  public int getFirstBieFirstFundSol() {
    return dispBieFirstFundSol;
  }

  /** @param dispBieFirstFundSol The key to be set */
  public void setDispBieFirstFundSol(int dispBieFirstFundSol) {
    this.dispBieFirstFundSol = dispBieFirstFundSol;
  }

  /** @return The problemdriver's dispBieSecondFundSol */
  public int getFirstBieSecondFundSol() {
    return dispBieSecondFundSol;
  }

  /** @param dispBieSecondFundSol The key to be set */
  public void setDispBieSecondFundSol(int dispBieSecondFundSol) {
    this.dispBieSecondFundSol = dispBieSecondFundSol;
  }

  /** @return The problemdriver's secondBieFirstFundSol */
  public int getSecondBieFirstFundSol() {
    return secondBieFirstFundSol;
  }

  /** @param secondBieFirstFundSol The key to be set */
  public void setSecondBieFirstFundSol(int secondBieFirstFundSol) {
    this.secondBieFirstFundSol = secondBieFirstFundSol;
  }

  /** @return The problemdriver's secondBieSecondFundSol */
  public int getSecondBieSecondFundSol() {
    return secondBieSecondFundSol;
  }

  /** @param secondBieSecondFundSol The key to be set */
  public void setSecondBieSecondFundSol(int secondBieSecondFundSol) {
    this.secondBieSecondFundSol = secondBieSecondFundSol;
  }

  /** @return The problemdriver's secondBIEVariableLabel */
  public String getSecondBIEVariableLabel() {
    return secondBIEVariableLabel;
  }

  /** @param secondBIEVariableLabel The label to be set */
  public void setSecondBIEVariableLabel(String secondBIEVariableLabel) {
    this.secondBIEVariableLabel = secondBIEVariableLabel;
  }

  @Override
  public String getStateVariableLabel() {
    return "Displacements";
  }

  @Override
  public String getDerivedStateVariableLabel() {
    return "Velocities";
  }

  @Override
  public String getSecondDerivedStateVariableLabel() {
    return "Accelerations";
  }

  @Override
  public String getDualVariableLabel() {
    return "Force";
  }

  @Override
  public String getUnknownDualVariableLabel() {
    return "Reactions";
  }

  @Override
  public String getInternalVariableLabel() {
    return "GeneralizedStrains";
  }

  @Override
  public String getInternalDualVariableLabel() {
    return "GeneralizedStresses";
  }

  @Override
  public String getMPInternalVariableLabel() {
    return "Strain";
  }

  @Override
  public String getMPInternalDualVariableLabel() {
    return "Stress";
  }

  @Override
  public String getCoefficientALabel() {
    return "Mass";
  }

  @Override
  public String getCoefficientBLabel() {
    return "Damping";
  }

  @Override
  public String getCoefficientCLabel() {
    return "Stiffness";
  }

  @Override
  public IMatrix getA(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getB(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getC(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getE(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getF(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getIncrementalA(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getIncrementalB(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getIncrementalC(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getTotalA(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getTotalB(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getTotalC(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public boolean isCombinable(AnalysisModel a) {
    // TODO Auto-generated method stub
    return false;
  }

  @Override
  public IVector getRpm(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getRpmCauchy(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getCpm(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getCpmCauchy(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getGlm(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getQlm(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getCnm(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getCpn(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getRNm(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getRNmComplementary(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getIncrementalCnm(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getTotalCnm(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getIncrementalRNmComplementary(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getTotalRNmComplementary(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

}
