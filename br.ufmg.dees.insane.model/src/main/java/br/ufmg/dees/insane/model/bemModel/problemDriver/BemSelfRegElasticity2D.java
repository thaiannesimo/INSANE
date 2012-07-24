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

/**  A class defining a BEM problem driver for the Self Regular formulation.
 * @author Filipe Emanuel, Tatiana Ribeiro, Roque Pitangueira
 * @since June 2011
 */

public class BemSelfRegElasticity2D extends BemProblemDriver {

	/** */
	private static final long serialVersionUID = 1L;

	@Override
	public String getLabel() {
		return "BemSelfRegElasticity2D";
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
		integrations.put(BemBoundaryElement.T, new int[] {FundamentalSolution.T, BemRegularIntegrator.SHAPE_KERNEL});
		integrations.put(BemBoundaryElement.SR_T, new int[] {FundamentalSolution.T, BemRegularIntegrator.KERNEL});

		if (singular) {
			coefficients.put(BemBoundaryElement.U, BemWeaklySingularIntegrator.integrateShapeFundSol1D(FundamentalSolution.U , be, cp, fs));				
		} else {
			integrations.put(BemBoundaryElement.U, new int[] {FundamentalSolution.U, BemRegularIntegrator.SHAPE_KERNEL});
		}
		
		BemRegularIntegrator.initMatrices(coefficients, integrations, be, fs);			
		BemRegularIntegrator.integrate1D(coefficients, integrations, be, cp, io0, fs);

		return coefficients;

	}

	@Override
	public HashMap<String, IMatrix> getInternalVariableBIECoefficients(BemBoundaryElement be, BemNode cp) {

		HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
		FundamentalSolution fs = getFundamentalSolution();
		boolean singular = be.containNode(cp);

		int io0 = 12;
		if (getIntegrationCriteria() != null && !singular) {
			io0 = getIntegrationCriteria().getNumberOfGaussPoints(be, cp, BemIntegrationCriteria.ELASTICITY_KERNELS, BemIntegrationCriteria.SINGULARITY_O1);
		}

		HashMap<String, int[]> integrations = new HashMap<String, int[]>();
		integrations.put(BemBoundaryElement.SE, new int[] {FundamentalSolution.SE, BemRegularIntegrator.SHAPE_KERNEL});
		integrations.put(BemBoundaryElement.DE, new int[] {FundamentalSolution.DE, BemRegularIntegrator.SHAPE_KERNEL});
		integrations.put(BemBoundaryElement.SR_SE, new int[] {FundamentalSolution.SE, BemRegularIntegrator.KERNEL});
		integrations.put(BemBoundaryElement.SR_COORDINATE_SE, new int[] {FundamentalSolution.SE, BemRegularIntegrator.COORDINATE_KERNEL});
		integrations.put(BemBoundaryElement.SR_NORMAL_DE, new int[] {FundamentalSolution.DE, BemRegularIntegrator.NORMAL_KERNEL});

		BemRegularIntegrator.initMatrices(coefficients, integrations, be, fs);
		BemRegularIntegrator.integrate1D(coefficients, integrations, be, cp, io0, fs);

		return coefficients;

	}

	@Override
	public HashMap<String, IMatrix> getDualInternalVariableBIECoefficients(BemBoundaryElement be, BemNode cp) {

		HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
		FundamentalSolution fs = getFundamentalSolution();
		boolean singular = be.containNode(cp);

		int io0 = 12;
		if (getIntegrationCriteria() != null && !singular) {
			io0 = getIntegrationCriteria().getNumberOfGaussPoints(be, cp, BemIntegrationCriteria.ELASTICITY_KERNELS, BemIntegrationCriteria.SINGULARITY_O1);
		}

		HashMap<String, int[]> integrations = new HashMap<String, int[]>();
		integrations.put(BemBoundaryElement.S, new int[] {FundamentalSolution.S, BemRegularIntegrator.SHAPE_KERNEL});
		integrations.put(BemBoundaryElement.D, new int[] {FundamentalSolution.D, BemRegularIntegrator.SHAPE_KERNEL});
		integrations.put(BemBoundaryElement.SR_S, new int[] {FundamentalSolution.S, BemRegularIntegrator.KERNEL});
		integrations.put(BemBoundaryElement.SR_COORDINATE_S, new int[] {FundamentalSolution.S, BemRegularIntegrator.COORDINATE_KERNEL});
		integrations.put(BemBoundaryElement.SR_NORMAL_D, new int[] {FundamentalSolution.D, BemRegularIntegrator.NORMAL_KERNEL});

		BemRegularIntegrator.initMatrices(coefficients, integrations, be, fs);
		BemRegularIntegrator.integrate1D(coefficients, integrations, be, cp, io0, fs);

		return coefficients;
	}

	@Override
	public HashMap<String, IMatrix> getC(BemDomainCell dc, BemNode cp) {

		HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
		FundamentalSolution fs = getFundamentalSolution();
		boolean singular = dc.containNode(cp);

		int io0 = 10;

		if (singular) { coefficients.put(BemDomainCell.E, BemWeaklySingularIntegrator.integrateShapeFundSol2D(FundamentalSolution.E , dc, cp, fs));
		} else {
			HashMap<String, int[]> integrations = new HashMap<String, int[]>();
			integrations.put(BemDomainCell.E, new int[] {FundamentalSolution.E, BemRegularIntegrator.SHAPE_KERNEL});				
			BemRegularIntegrator.initMatrices(coefficients, integrations, dc, fs);
			BemRegularIntegrator.integrate2D(coefficients, integrations, dc, cp, io0, fs);		
		}			

		return coefficients;

	}

	@Override
	public HashMap<String, IMatrix> getInternalVariableBIECoefficients(BemDomainCell dc, BemNode cp) {

		HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
		FundamentalSolution fs = getFundamentalSolution();
		boolean singular = dc.containNode(cp);

		int io0 = 10;

		if (singular) {
			coefficients.put(BemDomainCell.WE, BemStronglySingularIntegrator.integrateShapeFundSol2D(FundamentalSolution.WE , dc, cp, fs));
		} else {
			HashMap<String, int[]> integrations = new HashMap<String, int[]>();
			integrations.put(BemDomainCell.WE, new int[] {FundamentalSolution.WE, BemRegularIntegrator.SHAPE_KERNEL});				
			BemRegularIntegrator.initMatrices(coefficients, integrations, dc, fs);
			BemRegularIntegrator.integrate2D(coefficients, integrations, dc, cp, io0, fs);				
		}

		return coefficients;

	}

	@Override
	public HashMap<String, IMatrix> getDualInternalVariableBIECoefficients(BemDomainCell dc, BemNode cp) {

		HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
		FundamentalSolution fs = getFundamentalSolution();
		boolean singular = dc.containNode(cp);

		int io0 = 10;

		if (singular) {
			coefficients.put(BemDomainCell.W, BemStronglySingularIntegrator.integrateShapeFundSol2D(FundamentalSolution.W, dc, cp, fs));
		} else {
			HashMap<String, int[]> integrations = new HashMap<String, int[]>();
			integrations.put(BemDomainCell.W, new int[] {FundamentalSolution.W, BemRegularIntegrator.SHAPE_KERNEL});				
			BemRegularIntegrator.initMatrices(coefficients, integrations, dc, fs);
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

}
