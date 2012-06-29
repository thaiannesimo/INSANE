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
import br.ufmg.dees.insane.fundamentalSolution.FundamentalSolution;
import br.ufmg.dees.insane.model.bemModel.element.BemBoundaryElement;
import br.ufmg.dees.insane.model.bemModel.element.BemDomainCell;
import br.ufmg.dees.insane.model.bemModel.integration.BemIntegrationCriteria;
import br.ufmg.dees.insane.model.bemModel.integration.BemRegularIntegrator;
import br.ufmg.dees.insane.model.bemModel.integration.BemStronglySingularIntegrator;
import br.ufmg.dees.insane.model.bemModel.integration.BemWeaklySingularIntegrator;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**  A class defining a BEM Self Regular Implicit Problem Driver for the 2D formulation.
 * @author Filipe Emanuel, Rodrigo Peixoto
 * @since June 2012
 */

public class BemSelfRegImplicitElasticity2D extends BemProblemDriver {

	/** */
	private static final long serialVersionUID = 1L;

	/** @param secondBIE An int which defines the BIE to be used. */
	public BemSelfRegImplicitElasticity2D(int secondBIE) {
		
		BemProblemDriver.BIE_CHOICE = secondBIE;
		
		BemProblemDriver.DISP_BIE_FIRST_FUNDSOL = FundamentalSolution.U;
		BemProblemDriver.DISP_BIE_SECOND_FUNDSOL = FundamentalSolution.T;		

		switch (secondBIE) {

		case BemProblemDriver.STRESS_BIE_INITIAL_STRESS:			

			BemProblemDriver.DISP_BIE_THIRD_FUNDSOL = FundamentalSolution.E;			
			BemProblemDriver.SECOND_BIE_FIRST_FUNDSOL = FundamentalSolution.D;
			BemProblemDriver.SECOND_BIE_SECOND_FUNDSOL = FundamentalSolution.S;			
			BemProblemDriver.SECOND_BIE_THIRD_FUNDSOL = FundamentalSolution.W;
			BemProblemDriver.FREETERM = FundamentalSolution.F;
			
			break;

		case BemProblemDriver.STRESS_BIE_INITIAL_STRAIN:
			
			BemProblemDriver.DISP_BIE_THIRD_FUNDSOL = FundamentalSolution.R;			
			BemProblemDriver.SECOND_BIE_FIRST_FUNDSOL = FundamentalSolution.D;
			BemProblemDriver.SECOND_BIE_SECOND_FUNDSOL = FundamentalSolution.S;			
			BemProblemDriver.SECOND_BIE_THIRD_FUNDSOL = FundamentalSolution.V;
			BemProblemDriver.FREETERM = FundamentalSolution.H;

			break;

		case BemProblemDriver.STRAIN_BIE_INITIAL_STRESS:
			
			BemProblemDriver.DISP_BIE_THIRD_FUNDSOL = FundamentalSolution.E;			
			BemProblemDriver.SECOND_BIE_FIRST_FUNDSOL = FundamentalSolution.DE;
			BemProblemDriver.SECOND_BIE_SECOND_FUNDSOL = FundamentalSolution.SE;			
			BemProblemDriver.SECOND_BIE_THIRD_FUNDSOL = FundamentalSolution.WE;
			BemProblemDriver.FREETERM = FundamentalSolution.FE;

			break;

		case BemProblemDriver.STRAIN_BIE_INITIAL_STRAIN:
			
			BemProblemDriver.DISP_BIE_THIRD_FUNDSOL = FundamentalSolution.R;			
			BemProblemDriver.SECOND_BIE_FIRST_FUNDSOL = FundamentalSolution.DE;
			BemProblemDriver.SECOND_BIE_SECOND_FUNDSOL = FundamentalSolution.SE;			
			BemProblemDriver.SECOND_BIE_THIRD_FUNDSOL = FundamentalSolution.VE;
			BemProblemDriver.FREETERM = FundamentalSolution.HE;

			break;
			
		default:
			break;
			
		}

	}

	@Override
	public String getLabel() {
		return "BemSelfRegImplicitElasticity2D";
	}

	@Override
	public HashMap<String, IMatrix> getC(BemBoundaryElement be, BemNode cp) {

		HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
		FundamentalSolution fs = getFundamentalSolution();
		boolean singular = be.containNode(cp);

		int io0 = 12;
		if (getIntegrationCriteria() != null && !singular) {
			io0 = getIntegrationCriteria().getNumberOfGaussPoints(be, cp, BemIntegrationCriteria.ELASTICITY_KERNELS, BemIntegrationCriteria.SINGULARITY_O1);
		}

		HashMap<String, int[]> integrations = new HashMap<String, int[]>();
		integrations.put(BemBoundaryElement.DISP_BIE_SECOND_KERNEL, new int[] {BemProblemDriver.DISP_BIE_SECOND_FUNDSOL, BemRegularIntegrator.SHAPE_KERNEL});
		integrations.put(BemBoundaryElement.SR_DISP_BIE_SECOND_FUNDSOL, new int[] {BemProblemDriver.DISP_BIE_SECOND_FUNDSOL, BemRegularIntegrator.KERNEL});
		integrations.put(BemBoundaryElement.SECOND_BIE_SECOND_KERNEL, new int[] {BemProblemDriver.SECOND_BIE_SECOND_FUNDSOL, BemRegularIntegrator.SHAPE_KERNEL});
		integrations.put(BemBoundaryElement.SECOND_BIE_FIRST_KERNEL, new int[] {BemProblemDriver.SECOND_BIE_FIRST_FUNDSOL, BemRegularIntegrator.SHAPE_KERNEL});		
		integrations.put(BemBoundaryElement.SR_SECOND_BIE_SECOND_KERNEL, new int[] {BemProblemDriver.SECOND_BIE_SECOND_FUNDSOL, BemRegularIntegrator.KERNEL});
		integrations.put(BemBoundaryElement.SR_COORDINATE_SECOND_BIE_SECOND_KERNEL, new int[] {BemProblemDriver.SECOND_BIE_SECOND_FUNDSOL, BemRegularIntegrator.COORDINATE_KERNEL});
		integrations.put(BemBoundaryElement.SR_NORMAL_SECOND_BIE_FIRST_KERNEL, new int[] {BemProblemDriver.SECOND_BIE_FIRST_FUNDSOL, BemRegularIntegrator.NORMAL_KERNEL});
		
		if (singular) {
			coefficients.put(BemBoundaryElement.DISP_BIE_FIRST_KERNEL, BemWeaklySingularIntegrator.integrateShapeFundSol1D(BemProblemDriver.DISP_BIE_FIRST_FUNDSOL, be, cp, fs));
		} else {
			integrations.put(BemBoundaryElement.DISP_BIE_FIRST_KERNEL, new int[] {BemProblemDriver.DISP_BIE_FIRST_FUNDSOL, BemRegularIntegrator.SHAPE_KERNEL});
		}

		initMatrices(coefficients, integrations, be);	
		BemRegularIntegrator.integrate1D(coefficients, integrations, be, cp, io0, fs);


		return coefficients;

	}

	@Override
	public HashMap<String, IMatrix> getC(BemDomainCell dc, BemNode cp) {

		HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
		FundamentalSolution fs = getFundamentalSolution();
		boolean singular = dc.containNode(cp);

		int io0 = 10;

		if (singular) {
			coefficients.put(BemDomainCell.DISP_BIE_THIRD_KERNEL, BemWeaklySingularIntegrator.integrateShapeFundSol2D(BemProblemDriver.DISP_BIE_THIRD_FUNDSOL, dc, cp, fs));
			coefficients.put(BemDomainCell.SECOND_BIE_THIRD_KERNEL, BemStronglySingularIntegrator.integrateShapeFundSol2D(BemProblemDriver.SECOND_BIE_THIRD_FUNDSOL, dc, cp, fs));
		} else {
			HashMap<String, int[]> integrations = new HashMap<String, int[]>();
			integrations.put(BemDomainCell.DISP_BIE_THIRD_KERNEL, new int[] {BemProblemDriver.DISP_BIE_THIRD_FUNDSOL, BemRegularIntegrator.SHAPE_KERNEL});
			integrations.put(BemDomainCell.SECOND_BIE_THIRD_KERNEL, new int[] {BemProblemDriver.SECOND_BIE_THIRD_FUNDSOL, BemRegularIntegrator.SHAPE_KERNEL});				
			initMatrices(coefficients, integrations, dc);
			BemRegularIntegrator.integrate2D(coefficients, integrations, dc, cp, io0, fs);
		}			

		return coefficients;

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
	public HashMap<String, IMatrix> getInternalVariableBIECoefficients(
			BemBoundaryElement e, BemNode cp) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public HashMap<String, IMatrix> getDualInternalVariableBIECoefficients(
			BemBoundaryElement e, BemNode cp) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public HashMap<String, IMatrix> getInternalVariableBIECoefficients(
			BemDomainCell dc, BemNode cp) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public HashMap<String, IMatrix> getDualInternalVariableBIECoefficients(
			BemDomainCell dc, BemNode cp) {
		// TODO Auto-generated method stub
		return null;
	}

}
