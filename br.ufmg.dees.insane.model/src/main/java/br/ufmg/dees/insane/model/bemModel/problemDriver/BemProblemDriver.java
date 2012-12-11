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

package br.ufmg.dees.insane.model.bemModel.problemDriver;

import java.util.HashMap;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.BemAnalysisModel;
import br.ufmg.dees.insane.fundamentalSolution.FundamentalSolution;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.bemModel.integration.BemIntegrationCriteria;
import br.ufmg.dees.insane.model.bemModel.integration.BemRegularIntegrator;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/** A class defining a BEM problem driver.
 * @author Filipe Emanuel, Rodrigo Peixoto
 * @since June 2011 */
public class BemProblemDriver extends ProblemDriver {

	/** */
	private static final long serialVersionUID = 1L;

	public static final String CLASSICAL = "C";
	public static final String SELFREGULAR = "SR";
	public static final String INDIRECTCPV = "ICPV";
	public static final String BOUNDARY_RECOVERY = "BR";

	//---------------------------------------------------------

	public static final String STATE_VARIABLE_BIE = "SBIE";

	public static final String INTERNAL_VARIABLE_BIE = "IVBIE";
	public static final String DUAL_INTERNAL_VARIABLE_BIE = "DIVBIE";
	public static final String PLATE_INTERNAL_FORCES_BIE = "PLATE_INTERNAL_FORCES";

	public static final String NONE = "NONE";

	//---------------------------------------------------------

	private String firstBIEKey;
	private String firstBIEBoundaryFormulationKey;
	private String firstBIEDomainFormulationKey;	
	private int dispBieFirstFundSol;
	private int dispBieSecondFundSol;

	//---------------------------------------------------------

	private String secondBIEKey;	
	private int secondBieFirstFundSol;
	private int secondBieSecondFundSol;	
	private String secondBIEBoundaryFormulationKey;
	private String secondBIEDomainFormulationKey;	
	private String secondBIEVariableLabel;

	//---------------------------------------------------------	

	private String initialFieldLabel;

	//---------------------------------------------------------

	private FundamentalSolution fundamentalSolution;
	private BemIntegrationCriteria integrationCriteria;

	//---------------------------------------------------------

	/** {@inheritDoc} */
	public String getLabel() { return this.getClass().getSimpleName(); }

	/** @param firstBIE A String which defines the first BIE to be used.
	 * @param boundaryFormulation A String which defines which formulation to use for boundary nodes.
	 * @param domainFormulation A String which defines which formulation to use for domain nodes. */
	public void setFirstBIE(String firstBIE, String boundaryFormulation,  String domainFormulation) {

		firstBIEKey = firstBIE;		

		if (firstBIE.equals(BemProblemDriver.STATE_VARIABLE_BIE)) {

			this.setDispBieFirstFundSol(FundamentalSolution.U);
			this.setDispBieSecondFundSol(FundamentalSolution.T);

		}

		firstBIEBoundaryFormulationKey = boundaryFormulation;
		firstBIEDomainFormulationKey = domainFormulation;

	}

	/** @param secondBIE An String which defines the second BIE to be used.
	 * @param boundaryFormulation A String which defines which formulation to use for boundary nodes.
	 * @param domainFormulation A String which defines which formulation to use for domain nodes. */
	public void setSecondBIE(String secondBIE, String boundaryFormulation,  String domainFormulation) {

		secondBIEKey = secondBIE;

		if (secondBIE.equals(BemProblemDriver.DUAL_INTERNAL_VARIABLE_BIE)) {
			this.setSecondBieFirstFundSol(FundamentalSolution.D);
			this.setSecondBieSecondFundSol(FundamentalSolution.S);
			this.setSecondBIEVariableLabel(Degeneration.DIVAR);
		}

		if (secondBIE.equals(BemProblemDriver.INTERNAL_VARIABLE_BIE)) {
			this.setSecondBieFirstFundSol(FundamentalSolution.DE);
			this.setSecondBieSecondFundSol(FundamentalSolution.SE);
			this.setSecondBIEVariableLabel(Degeneration.IVAR);
		}
		
		if (secondBIE.equals(BemProblemDriver.PLATE_INTERNAL_FORCES_BIE)) {
			this.setSecondBieFirstFundSol(FundamentalSolution.D);
			this.setSecondBieSecondFundSol(FundamentalSolution.S);
			this.setSecondBIEVariableLabel(BemProblemDriver.PLATE_INTERNAL_FORCES_BIE);
		}

		secondBIEBoundaryFormulationKey = boundaryFormulation;
		secondBIEDomainFormulationKey = domainFormulation;

	}

	/** Manages the different types of integration needed and returns a map with the matrices
	 * of the given boundary element for the first BIE coefficients with the collocation point at cp.
	 * @param cp The current collocation node.
	 * @param be The boundary element to be integrated.
	 * @param coefficients A matrix to hold the coefficients with the collocation point at cp. */
	public void getFirstBIEBoundaryCoefficients(BemElement be, BemNode cp, HashMap<String, IMatrix> coefficients) {

		FundamentalSolution fs = getFundamentalSolution();
		boolean singular = be.containNode(cp);

		if (singular) {

			coefficients.put(BemElement.FIRST_BIE + BemElement.FIRST_KERNEL, be.getIntWeaklySingular().integrate(this.getFirstBieFirstFundSol(), be, cp, fs));			

		} else {

			int io0 = getIntegrationCriteria().getNumberOfGaussPoints(be, cp, fs);			
			HashMap<String, int[]> integrations = new HashMap<String, int[]>();
			integrations.put(BemElement.FIRST_BIE + BemElement.SECOND_KERNEL, new int[] {this.getFirstBieSecondFundSol(), BemRegularIntegrator.SHAPE_KERNEL});
			integrations.put(BemElement.FIRST_BIE + BemElement.FIRST_KERNEL, new int[] {this.getFirstBieFirstFundSol(), BemRegularIntegrator.SHAPE_KERNEL});			
			BemRegularIntegrator.integrate(coefficients, integrations, be, cp, io0, fs);

		}

	}

	/** Manages the different types of integration needed and returns a map with the matrices
	 * of the given boundary element for the second BIE coefficients with the collocation point at cp.
	 * @param cp The current collocation node.
	 * @param be The boundary element to be integrated.
	 * @param coefficients A matrix to hold the coefficients with the collocation point at cp. */
	public void getSecondBIEBoundaryCoefficients(BemElement be, BemNode cp, HashMap<String, IMatrix> coefficients) {

		FundamentalSolution fs = getFundamentalSolution();

		int	io = getIntegrationCriteria().getNumberOfGaussPoints(be, cp, fs);

		BemRegularIntegrator.integrate(coefficients, getBIEMatricesToIntegrateBoundary(be, cp, BemElement.SECOND_BIE), be, cp, io, fs);

	}

	/** Returns a HashMap with the matrices to be integrated.
	 * @param cp The current collocation node.
	 * @param be The boundary element to be integrated.
	 * @param bieKey The current BIE key.
	 * @return A HashMap with the matrices to be integrated. */
	public HashMap<String, int[]> getBIEMatricesToIntegrateBoundary(BemElement be, BemNode cp, String bieKey) {

		HashMap<String, int[]> integrations = new HashMap<String, int[]>();
		
		if (bieKey.equals(BemElement.SECOND_BIE)) {

			String formulation = getSecondBIEFormulationKey(cp);
			
			if (formulation.equals(BemProblemDriver.CLASSICAL) || formulation.equals(BemProblemDriver.SELFREGULAR)) {

				integrations.put(BemElement.SECOND_BIE + BemElement.SECOND_KERNEL, new int[] {this.getSecondBieSecondFundSol(), BemRegularIntegrator.SHAPE_KERNEL});
				integrations.put(BemElement.SECOND_BIE + BemElement.FIRST_KERNEL, new int[] {this.getSecondBieFirstFundSol(), BemRegularIntegrator.SHAPE_KERNEL});

			}

			if (formulation.equals(BemProblemDriver.SELFREGULAR)) {				

				integrations.put(BemElement.SR_SECOND_BIE_SECOND_KERNEL, new int[] {this.getSecondBieSecondFundSol(), BemRegularIntegrator.KERNEL});
				integrations.put(BemElement.SR_COORDINATE_SECOND_BIE_SECOND_KERNEL, new int[] {this.getSecondBieSecondFundSol(), BemRegularIntegrator.COORDINATE_KERNEL});
				integrations.put(BemElement.SR_NORMAL_SECOND_BIE_FIRST_KERNEL, new int[] {this.getSecondBieFirstFundSol(), BemRegularIntegrator.NORMAL_KERNEL});

			}
			
		}

		return integrations;

	}

	/** Integrates the coefficients of a internal element the given set:.
	 * @param e The internal element to be integrated.
	 * @param cp The collocation node.
	 * @return A matrix with the integration coefficients. */
	public IMatrix getInternalElementContribution(BemElement e, BemNode cp) {

		HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>(1);
		FundamentalSolution fs = getFundamentalSolution();
		boolean singular = e.containNode(cp);

		if (singular) {	
			coefficients.put("Coefficients", e.getCurrentSingularIntegrator().integrate(e.getCurrentFieldFundSol(), e, cp, fs));			
		} else {
			HashMap<String, int[]> integrations = new HashMap<String, int[]>();
			integrations.put("Coefficients", new int[] {e.getCurrentFieldFundSol(), BemRegularIntegrator.SHAPE_KERNEL});			
			BemRegularIntegrator.integrate(coefficients, integrations, e, cp, 10, fs);
		}

		return coefficients.get("Coefficients");

	}

	/** {@inheritDoc} */
	public void getFirstBIESecondKernelSingularCoefficientsForSelfRegular(BemElement be, BemNode cp, HashMap<String, IMatrix> coefficients) {

		HashMap<String, int[]> integrations = new HashMap<String, int[]>();
		integrations.put(BemElement.FIRST_BIE + BemElement.SECOND_KERNEL, new int[] {this.getFirstBieSecondFundSol(), BemRegularIntegrator.SHAPE_KERNEL});
		BemRegularIntegrator.integrate(coefficients, integrations, be, cp, 12, getFundamentalSolution());

	}

	/** Evaluates the first BIE additional coefficients adding them to the given boundary element coefficients map.
	 * @param cp The current collocation node.
	 * @param be The boundary element to be integrated.
	 * @param coefficients A matrix to hold the coefficients with the collocation point at cp. */
	public void getFirstBIESecondKernelAdditionalCoefficientsForSelfRegular(BemElement be, BemNode cp, HashMap<String, IMatrix> coefficients) {

		HashMap<String, int[]> integrations = new HashMap<String, int[]>();
		integrations.put(BemElement.SR_FIRST_BIE_SECOND_KERNEL, new int[] {this.getFirstBieSecondFundSol(), BemRegularIntegrator.KERNEL});
		BemRegularIntegrator.integrate(coefficients, integrations, be, cp, 12, getFundamentalSolution());


	}

	/** Evaluates the first BIE strongly singular integral coefficients needed for the each formulation adding
	 * them to the given boundary element coefficients map (IndirectCPV, DirectCPV, SelfRegular).
	 * @param cp The current collocation node.
	 * @param be The boundary element to be integrated.
	 * @param coefficients A matrix to hold the coefficients with the collocation point at cp. */
	public void getFirstBIESecondKernelSingularCoefficientsForDirectCPV(BemElement be, BemNode cp, HashMap<String, IMatrix> coefficients) {

		coefficients.put(BemElement.FIRST_BIE + BemElement.SECOND_KERNEL, be.getIntStronglySingular().integrate(this.getFirstBieSecondFundSol(), be, cp, getFundamentalSolution()));

	}

	/** Get the matrix which relates the displacement gradient to the reduced stress or strain vector for the second BIE.
	 * @param n A BemNode.
	 * @param am A BemAnalysisModel.
	 * @return The correspondent matrix. */ 	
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
	public FundamentalSolution getFundamentalSolution() { return fundamentalSolution; }

	/** @param fundamentalSolution The FundamentalSolution to be set as the problemdriver's */	
	public void setFundamentalSolution(FundamentalSolution fundamentalSolution) { this.fundamentalSolution = fundamentalSolution; }

	/** @return The problemdriver's integration criteria */
	public BemIntegrationCriteria getIntegrationCriteria() { return integrationCriteria; }

	/** @param integrationCriteria The integration criteria to be set as the problemdriver's */
	public void setIntegrationCriteria(BemIntegrationCriteria integrationCriteria) { this.integrationCriteria = integrationCriteria; }



	/** @return The problemdriver's firstBIEChoice*/
	public String getFirstBieChoice() { return firstBIEKey; }

	/** @param n A BemNode.
	 *  @return The problemdriver's firstBIEFormulationKey*/
	public String getFirstBIEFormulationKey(BemNode n)	{		
		if (!n.isInternal()) { return firstBIEBoundaryFormulationKey;
		} else { return firstBIEDomainFormulationKey; }	
	}

	/** @return The problemdriver's firstBIEBoundaryFormulationKey*/
	public String getFirstBIEBoundaryFormulationKey() { return firstBIEBoundaryFormulationKey; }

	/** @return The problemdriver's firstBIEDomainFormulationKey*/
	public String getFirstBIEDomainFormulationKey() { return firstBIEDomainFormulationKey; }

	/** @param firstBIEBoundaryFormulationKey The key to be set*/
	public void setFirstBIEBoundaryFormulationKey(String firstBIEBoundaryFormulationKey) { this.firstBIEBoundaryFormulationKey = firstBIEBoundaryFormulationKey; }

	/** @param firstBIEDomainFormulationKey The key to be set*/
	public void setFirstBIEDomainFormulationKey(String firstBIEDomainFormulationKey) { this.firstBIEDomainFormulationKey = firstBIEDomainFormulationKey; }



	/** @return The problemdriver's secondBIEChoice*/
	public String getSecondBieKey() { return secondBIEKey; }

	/** @param n A BemNode.
	 *  @return The problemdriver's secondBIEFormulationKey*/
	public String getSecondBIEFormulationKey(BemNode n)	{
		if (!n.isInternal()) { return secondBIEBoundaryFormulationKey;
		} else { return secondBIEDomainFormulationKey; }	
	}

	/** @return The problemdriver's secondBIEBoundaryFormulationKey*/
	public String getSecondBIEBoundaryFormulationKey() { return secondBIEBoundaryFormulationKey; }

	/** @return The problemdriver's secondBIEDomainFormulationKey*/
	public String getSecondBIEDomainFormulationKey() { return secondBIEDomainFormulationKey; }

	/** @param secondBIEBoundaryFormulationKey The key to be set*/
	public void setSecondBIEBoundaryFormulationKey(String secondBIEBoundaryFormulationKey) { this.secondBIEBoundaryFormulationKey = secondBIEBoundaryFormulationKey; }

	/** @param secondBIEDomainFormulationKey The key to be set*/
	public void setSecondBIEDomainFormulationKey(String secondBIEDomainFormulationKey) { this.secondBIEDomainFormulationKey = secondBIEDomainFormulationKey; }



	/** @return The problemdriver's initialFieldLabel*/
	public String getInitialFieldLabel() {
		return initialFieldLabel;
	}

	/** @param initialFieldLabel The key to be set*/
	public void setInitialFieldLabel(String initialFieldLabel) {
		this.initialFieldLabel = initialFieldLabel;
	}

	/** @return The problemdriver's dispBieFirstFundSol*/
	public int getFirstBieFirstFundSol() {
		return dispBieFirstFundSol;
	}

	/** @param dispBieFirstFundSol The key to be set*/
	public void setDispBieFirstFundSol(int dispBieFirstFundSol) {
		this.dispBieFirstFundSol = dispBieFirstFundSol;
	}

	/** @return The problemdriver's dispBieSecondFundSol*/
	public int getFirstBieSecondFundSol() {
		return dispBieSecondFundSol;
	}

	/** @param dispBieSecondFundSol The key to be set*/
	public void setDispBieSecondFundSol(int dispBieSecondFundSol) {
		this.dispBieSecondFundSol = dispBieSecondFundSol;
	}

	/** @return The problemdriver's secondBieFirstFundSol*/
	public int getSecondBieFirstFundSol() {
		return secondBieFirstFundSol;
	}

	/** @param secondBieFirstFundSol The key to be set*/
	public void setSecondBieFirstFundSol(int secondBieFirstFundSol) {
		this.secondBieFirstFundSol = secondBieFirstFundSol;
	}

	/** @return The problemdriver's secondBieSecondFundSol*/
	public int getSecondBieSecondFundSol() {
		return secondBieSecondFundSol;
	}

	/** @param secondBieSecondFundSol The key to be set*/
	public void setSecondBieSecondFundSol(int secondBieSecondFundSol) {
		this.secondBieSecondFundSol = secondBieSecondFundSol;
	}

	/** @return The problemdriver's secondBIEVariableLabel*/
	public String getSecondBIEVariableLabel() {
		return this.secondBIEVariableLabel;
	}

	/** @param secondBIEVariableLabel The label to be set*/
	public void setSecondBIEVariableLabel(String secondBIEVariableLabel) {
		this.secondBIEVariableLabel = secondBIEVariableLabel;
	}

	/** {@inheritDoc} */
	@Override
	public String getStateVariableLabel() {
		return "Displacements";
	}

	/** {@inheritDoc} */
	@Override
	public String getDerivedStateVariableLabel() {
		return "Velocities";
	}

	/** {@inheritDoc} */
	@Override
	public String getSecondDerivedStateVariableLabel() {
		return "Accelerations";
	}

	/** {@inheritDoc} */
	@Override
	public String getDualVariableLabel() {
		return "Force";
	}

	/** {@inheritDoc} */
	@Override
	public String getUnknownDualVariableLabel() {
		return "Reactions";
	}

	/** {@inheritDoc} */
	@Override
	public String getInternalVariableLabel() {
		return "GeneralizedStrains";
	}

	/** {@inheritDoc} */
	@Override
	public String getInternalDualVariableLabel() {
		return "GeneralizedStresses";
	}

	/** {@inheritDoc} */
	@Override
	public String getMPInternalVariableLabel() {
		return "Strain";
	}

	/** {@inheritDoc} */
	@Override
	public String getMPInternalDualVariableLabel() {
		return "Stress";
	}

	/** {@inheritDoc} */
	@Override
	public String getCoefficientALabel() {
		return "Mass";
	}

	/** {@inheritDoc} */
	@Override
	public String getCoefficientBLabel() {
		return "Damping";
	}

	/** {@inheritDoc} */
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



}
