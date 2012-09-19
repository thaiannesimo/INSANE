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

	public static final int DISP_BIE_INITIAL_STRESS = 0;
	public static final int DISP_BIE_INITIAL_STRAIN = 1;

	public static final int STRESS_BIE_INITIAL_STRESS = 2;
	public static final int STRESS_BIE_INITIAL_STRAIN = 3;
	
	public static final int STRAIN_BIE_INITIAL_STRESS = 4;
	public static final int STRAIN_BIE_INITIAL_STRAIN = 5;
	
	public static final String DirectCPV = "DirectCPV";
	public static final String IndirectCPV = "IndirectCPV";
	public static final String SelfRegular = "SelfRegular";
	
	private String formulation;

	private int firstBIEKey;
	private int secondBIEKey;

	private int dispBieFirstFundSol;
	private int dispBieSecondFundSol;
	private int dispBieThirdFundSol;

	private int secondBieFirstFundSol;
	private int secondBieSecondFundSol;
	private int secondBieThirdFundSol;
	private int secondBieFreeTerm;

	private String secondBIEVariableLabel;
	private String firstBIEInitialFieldLabel;
	private String secondBIEInitialFieldLabel;
	
	private FundamentalSolution fundamentalSolution;
	private BemIntegrationCriteria integrationCriteria;
	
	/** {@inheritDoc} */
	public String getLabel() {
		return this.getClass().getSimpleName();		
	}
	
	/** @param firstBIE An int which defines the first BIE to be used. */
	public void setFirstBIE(int firstBIE) {

		firstBIEKey = firstBIE;		

		switch (firstBIE) {

		case BemProblemDriver.DISP_BIE_INITIAL_STRESS:			

			this.setDispBieFirstFundSol(FundamentalSolution.U);
			this.setDispBieSecondFundSol(FundamentalSolution.T);		
			this.setDispBieThirdFundSol(FundamentalSolution.E);
			this.setFirstBIEInitialFieldLabel(Degeneration.DIVAR);

			break;

		case BemProblemDriver.DISP_BIE_INITIAL_STRAIN:

			this.setDispBieFirstFundSol(FundamentalSolution.U);
			this.setDispBieSecondFundSol(FundamentalSolution.T);		
			this.setDispBieThirdFundSol(FundamentalSolution.R);
			this.setFirstBIEInitialFieldLabel(Degeneration.IVAR);

			break;

		default:
			
			throw new UnsupportedOperationException("Operation not supported");

		}

	}

	/** @param secondBIE An int which defines the second BIE to be used. */
	public void setSecondBIE(int secondBIE) {

		secondBIEKey = secondBIE;		

		switch (secondBIE) {

		case BemProblemDriver.STRESS_BIE_INITIAL_STRESS:
			
			this.setSecondBieFirstFundSol(FundamentalSolution.D);
			this.setSecondBieSecondFundSol(FundamentalSolution.S);			
			this.setSecondBieThirdFundSol(FundamentalSolution.W);
			this.setSecondBIEFreeTerm(FundamentalSolution.F);
			this.setSecondBIEVariableLabel(Degeneration.DIVAR);
			this.setSecondBIEInitialFieldLabel(Degeneration.DIVAR);

			break;

		case BemProblemDriver.STRESS_BIE_INITIAL_STRAIN:
			
			this.setSecondBieFirstFundSol(FundamentalSolution.D);
			this.setSecondBieSecondFundSol(FundamentalSolution.S);			
			this.setSecondBieThirdFundSol(FundamentalSolution.V);
			this.setSecondBIEFreeTerm(FundamentalSolution.H);
			this.setSecondBIEVariableLabel(Degeneration.DIVAR);
			this.setSecondBIEInitialFieldLabel(Degeneration.IVAR);

			break;

		case BemProblemDriver.STRAIN_BIE_INITIAL_STRESS:
			
			this.setSecondBieFirstFundSol(FundamentalSolution.DE);
			this.setSecondBieSecondFundSol(FundamentalSolution.SE);			
			this.setSecondBieThirdFundSol(FundamentalSolution.WE);
			this.setSecondBIEFreeTerm(FundamentalSolution.FE);
			this.setSecondBIEVariableLabel(Degeneration.IVAR);
			this.setSecondBIEInitialFieldLabel(Degeneration.DIVAR);

			break;

		case BemProblemDriver.STRAIN_BIE_INITIAL_STRAIN:
			
			this.setSecondBieFirstFundSol(FundamentalSolution.DE);
			this.setSecondBieSecondFundSol(FundamentalSolution.SE);			
			this.setSecondBieThirdFundSol(FundamentalSolution.VE);
			this.setSecondBIEFreeTerm(FundamentalSolution.HE);
			this.setSecondBIEVariableLabel(Degeneration.IVAR);
			this.setSecondBIEInitialFieldLabel(Degeneration.IVAR);

			break;

		default:
			
			throw new UnsupportedOperationException("Operation not supported");

		}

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

			coefficients.put(BemElement.FIRST_BIE_FIRST_KERNEL, be.getIntWeaklySingular().integrate(this.getFirstBieFirstFundSol(), be, cp, fs));			
			
		} else {
			
			int io0 = getIntegrationCriteria().getNumberOfGaussPoints(be, cp, BemIntegrationCriteria.ELASTICITY_KERNELS, BemIntegrationCriteria.SINGULARITY_O1);			
			HashMap<String, int[]> integrations = new HashMap<String, int[]>();
			integrations.put(BemElement.FIRST_BIE_SECOND_KERNEL, new int[] {this.getFirstBieSecondFundSol(), BemRegularIntegrator.SHAPE_KERNEL});
			integrations.put(BemElement.FIRST_BIE_FIRST_KERNEL, new int[] {this.getFirstBieFirstFundSol(), BemRegularIntegrator.SHAPE_KERNEL});			
			BemRegularIntegrator.integrate(coefficients, integrations, be, cp, io0, fs);
			
		}
		
	}
	
	/** {@inheritDoc} */
	public void getFirstBIESecondKernelSingularCoefficientsForSelfRegular(BemElement be, BemNode cp, HashMap<String, IMatrix> coefficients) {
		
		HashMap<String, int[]> integrations = new HashMap<String, int[]>();
		integrations.put(BemElement.FIRST_BIE_SECOND_KERNEL, new int[] {this.getFirstBieSecondFundSol(), BemRegularIntegrator.SHAPE_KERNEL});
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
	 * them to the given boundary element coefficients map (IndirectCPV, DirectCPV, SelfRegular)
	 * @param cp The current collocation node.
	 * @param be The boundary element to be integrated.
	 * @param coefficients A matrix to hold the coefficients with the collocation point at cp. */
	public void getFirstBIESecondKernelSingularCoefficientsForDirectCPV(BemElement be, BemNode cp, HashMap<String, IMatrix> coefficients) {
		
		coefficients.put(BemElement.FIRST_BIE_SECOND_KERNEL, be.getIntStronglySingular().integrate(this.getFirstBieSecondFundSol(), be, cp, getFundamentalSolution()));
		
	}
	
	/** Evaluates the first BIE strongly singular integral coefficients needed for the each formulation adding
	 * them to the given boundary element coefficients map (IndirectCPV, DirectCPV, SelfRegular)
	 * @param cp The current collocation node.
	 * @param be The boundary element to be integrated.
	 * @param coefficients A matrix to hold the coefficients with the collocation point at cp. */
	public void getFirstBIESecondKernelSingularCoefficientsForIndirectCPV(BemElement be, BemNode cp, HashMap<String, IMatrix> coefficients) {
		
		HashMap<String, int[]> integrations = new HashMap<String, int[]>();
		integrations.put(BemElement.FIRST_BIE_SECOND_KERNEL, new int[] {this.getFirstBieSecondFundSol(), BemRegularIntegrator.SHAPE_KERNEL});			
		BemRegularIntegrator.integrate(coefficients, integrations, be, cp, 12, getFundamentalSolution());
		cancelStronglySingularContribution(be, cp, coefficients, BemElement.FIRST_BIE_SECOND_KERNEL);
		
	}
	
	/** Cancels the coefficients regularly integrated for the singular point (used when considering rigid body motion during the matrix system formulation). 
	 * @param cp The current collocation node.
	 * @param be The boundary element to be integrated.
	 * @param coefficients A matrix to hold the coefficients with the collocation point at cp.
	 * @param key A string to identified which matrix in the map.*/
	private void cancelStronglySingularContribution(BemElement be, BemNode cp, HashMap<String, IMatrix> coefficients, String key) {
		
		int iNodeLocId = be.whichNode(cp);
		for (int j = 0; j < cp.getNumberOfDegreesOfFreedom(); j++) {
			for (int k = 0; k < cp.getNumberOfDegreesOfFreedom(); k++) {						
				coefficients.get(key).setElement(j, cp.getNumberOfDegreesOfFreedom() * iNodeLocId + k, 0.0);						
			}
		}
		
	}
	
	/** Manages the different types of integration needed and returns a map with the matrices
	 * of the given boundary element for the second BIE coefficients with the collocation point at cp.
	 * @param cp The current collocation node.
	 * @param be The boundary element to be integrated.
	 * @param coefficients A matrix to hold the coefficients with the collocation point at cp. */
	public void getSecondBIEBoundaryCoefficients(BemElement be, BemNode cp, HashMap<String, IMatrix> coefficients) {
		
		FundamentalSolution fs = getFundamentalSolution();

		int	io = getIntegrationCriteria().getNumberOfGaussPoints(be, cp, BemIntegrationCriteria.ELASTICITY_KERNELS, BemIntegrationCriteria.SINGULARITY_O1);
		
		HashMap<String, int[]> integrations = new HashMap<String, int[]>();
		integrations.put(BemElement.SECOND_BIE_SECOND_KERNEL, new int[] {this.getSecondBieSecondFundSol(), BemRegularIntegrator.SHAPE_KERNEL});
		integrations.put(BemElement.SECOND_BIE_FIRST_KERNEL, new int[] {this.getSecondBieFirstFundSol(), BemRegularIntegrator.SHAPE_KERNEL});
		integrations.put(BemElement.SR_SECOND_BIE_SECOND_KERNEL, new int[] {this.getSecondBieSecondFundSol(), BemRegularIntegrator.KERNEL});
		integrations.put(BemElement.SR_COORDINATE_SECOND_BIE_SECOND_KERNEL, new int[] {this.getSecondBieSecondFundSol(), BemRegularIntegrator.COORDINATE_KERNEL});
		integrations.put(BemElement.SR_NORMAL_SECOND_BIE_FIRST_KERNEL, new int[] {this.getSecondBieFirstFundSol(), BemRegularIntegrator.NORMAL_KERNEL});
		
		BemRegularIntegrator.integrate(coefficients, integrations, be, cp, io, fs);
		
	}
	
	/** Manages the different types of integration needed and returns a map with the matrices
	 * of the given domain cell for the first BIE coefficients with the collocation point at cp.
	 * @param cp The current collocation node.
	 * @param dc The domain cell to be integrated.
	 * @param coefficients A matrix to hold the coefficients with the collocation point at cp. */
	public void getFirstBIEDomainCoefficients(BemElement dc, BemNode cp, HashMap<String, IMatrix> coefficients) {
		
		FundamentalSolution fs = getFundamentalSolution();
		boolean singular = dc.containNode(cp);		

		if (singular) {
			
			coefficients.put(BemElement.FIRST_BIE_THIRD_KERNEL, dc.getIntWeaklySingular().integrate(this.getFirstBieThirdFundSol(), dc, cp, fs));
			
		} else {
			
			HashMap<String, int[]> integrations = new HashMap<String, int[]>();
			integrations.put(BemElement.FIRST_BIE_THIRD_KERNEL, new int[] {this.getFirstBieThirdFundSol(), BemRegularIntegrator.SHAPE_KERNEL});				
			
			BemRegularIntegrator.integrate(coefficients, integrations, dc, cp, 10, fs);
			
		}
		
	}

	/** Manages the different types of integration needed and returns a map with the matrices
	 * of the given domain cell for the second BIE coefficients with the collocation point at cp.
	 * @param cp The current collocation node.
	 * @param dc The domain cell to be integrated.
	 * @param coefficients A matrix to hold the coefficients with the collocation point at cp. */
	public void getSecondBIEDomainCoefficients(BemElement dc, BemNode cp, HashMap<String, IMatrix> coefficients) {
		
		FundamentalSolution fs = getFundamentalSolution();
		boolean singular = dc.containNode(cp);

		if (singular) {
			
			coefficients.put(BemElement.SECOND_BIE_THIRD_KERNEL, dc.getIntStronglySingular().integrate(this.getSecondBieThirdFundSol(), dc, cp, fs));
			
		} else {
			
			HashMap<String, int[]> integrations = new HashMap<String, int[]>();
			integrations.put(BemElement.SECOND_BIE_THIRD_KERNEL, new int[] {this.getSecondBieThirdFundSol(), BemRegularIntegrator.SHAPE_KERNEL});				
			
			BemRegularIntegrator.integrate(coefficients, integrations, dc, cp, 10, fs);
			
		}
		
	}
	
	/** Get the matrix which relates the displacement gradient to the reduced stress or strain vector for the second BIE.
	 * @param n A BemNode.
	 * @param am A BemAnalysisModel.
	 * @return The correspondent matrix. */ 	
	public IMatrix getDisplacementGradientReducedSecondBIEVariableRelationMatrix(BemNode n, BemAnalysisModel am) {		
		if (secondBIEVariableLabel.equals(Degeneration.DIVAR)) {
			return am.getDisplacementGradientReducedStressRelationMatrix(n.getDgn().getMaterial().getMaterialValues());			
		} else if (secondBIEVariableLabel.equals(Degeneration.IVAR)) {			
			return am.getDisplacementGradientReducedStrainRelationMatrix();			
		} else {			
			throw new UnsupportedOperationException("Operation not supported");			
		}		
	}
	
	/** Get the matrix which relates the locally recovered second variable to the initial field at the evaluation point.
	 * @param n A BemNode.
	 * @param vNormal Outward normal.
	 * @param am A BemAnalysisModel.
	 * @return The correspondent matrix. */ 	
	public IMatrix getRecoveryDueInitialFieldTerms(BemNode n, IVector vNormal, BemAnalysisModel am) {
		
		switch (secondBIEKey) {

		case BemProblemDriver.STRESS_BIE_INITIAL_STRESS:			
			return am.getStressRecoveryInitialStressTerms(vNormal, n.getDgn().getMaterial().getMaterialValues());

		case BemProblemDriver.STRESS_BIE_INITIAL_STRAIN:			
			return am.getStressRecoveryInitialStrainTerms(vNormal, n.getDgn().getMaterial().getMaterialValues());

		case BemProblemDriver.STRAIN_BIE_INITIAL_STRESS:			
			return am.getStrainRecoveryInitialStressTerms(vNormal, n.getDgn().getMaterial().getMaterialValues());

		case BemProblemDriver.STRAIN_BIE_INITIAL_STRAIN:			
			return am.getStrainRecoveryInitialStrainTerms(vNormal, n.getDgn().getMaterial().getMaterialValues());

		default:			
			throw new UnsupportedOperationException("Operation not supported");
		}
	}

	/** @return The problemdriver's fundamental solution */	
	public FundamentalSolution getFundamentalSolution() {
		return fundamentalSolution;
	}

	/** @param fundamentalSolution The FundamentalSolution to be set as the problemdriver's */	
	public void setFundamentalSolution(FundamentalSolution fundamentalSolution) {
		this.fundamentalSolution = fundamentalSolution;
	}

	/** @return The problemdriver's integration criteria */
	public BemIntegrationCriteria getIntegrationCriteria() {
		return integrationCriteria;
	}

	/** @param integrationCriteria The integration criteria to be set as the problemdriver's */
	public void setIntegrationCriteria(BemIntegrationCriteria integrationCriteria) {
		this.integrationCriteria = integrationCriteria;
	}
	
	/** @return The problemdriver's formulation*/
	public String getFormulation() {
		return formulation;
	}
	
	/** @param formulation The key to be set*/
	public void setFormulation(String formulation) {
		this.formulation = formulation;
	}

	/** @return The problemdriver's firstBIEChoice*/
	public int getFirstBieChoice() {
		return firstBIEKey;
	}
	
	/** @return The problemdriver's secondBIEChoice*/
	public int getSecondBieChoice() {
		return secondBIEKey;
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

	/** @return The problemdriver's dispBieThirdFundSol*/
	public int getFirstBieThirdFundSol() {
		return dispBieThirdFundSol;
	}

	/** @param dispBieThirdFundSol The key to be set*/
	public void setDispBieThirdFundSol(int dispBieThirdFundSol) {
		this.dispBieThirdFundSol = dispBieThirdFundSol;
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

	/** @return The problemdriver's secondBieThirdFundSol*/
	public int getSecondBieThirdFundSol() {
		return secondBieThirdFundSol;
	}

	/** @param secondBieThirdFundSol The key to be set*/
	public void setSecondBieThirdFundSol(int secondBieThirdFundSol) {
		this.secondBieThirdFundSol = secondBieThirdFundSol;
	}

	/** @return The problemdriver's secondBieFreeTerm*/
	public int getSecondBIEFreeTerm() {
		return secondBieFreeTerm;
	}

	/** @param secondBieFreeTerm The key to be set*/
	public void setSecondBIEFreeTerm(int secondBieFreeTerm) {
		this.secondBieFreeTerm = secondBieFreeTerm;
	}

	/** @return The problemdriver's secondBIEVariableLabel*/
	public String getSecondBIEVariableLabel() {
		return this.secondBIEVariableLabel;
	}

	/** @param secondBIEVariableLabel The label to be set*/
	public void setSecondBIEVariableLabel(String secondBIEVariableLabel) {
		this.secondBIEVariableLabel = secondBIEVariableLabel;
	}

	/** @return The problemdriver's firstBIEInitialFieldLabel*/
	public String getFirstBIEInitialFieldLabel() {
		return firstBIEInitialFieldLabel;
	}

	/** @param firstBIEInitialFieldLabel The label to be set*/
	public void setFirstBIEInitialFieldLabel(String firstBIEInitialFieldLabel) {
		this.firstBIEInitialFieldLabel = firstBIEInitialFieldLabel;
	}

	/** @return The problemdriver's secondBIEInitialFieldLabel*/
	public String getSecondBIEInitialFieldLabel() {
		return secondBIEInitialFieldLabel;
	}

	/** @param secondBIEInitialFieldLabel The label to be set*/
	public void setSecondBIEInitialFieldLabel(String secondBIEInitialFieldLabel) {
		this.secondBIEInitialFieldLabel = secondBIEInitialFieldLabel;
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



}
