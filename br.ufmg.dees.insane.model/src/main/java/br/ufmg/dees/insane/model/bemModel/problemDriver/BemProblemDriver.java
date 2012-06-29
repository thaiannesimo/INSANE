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
import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.bemModel.integration.BemIntegrationCriteria;
import br.ufmg.dees.insane.model.bemModel.integration.BemRegularIntegrator;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/** A class defining a BEM problem driver.
 * @author Filipe Emanuel, Tatiana Ribeiro, Roque Pitangueira
 * @since June 2011
 */
public abstract class BemProblemDriver extends ProblemDriver {
	
	/** */
	private static final long serialVersionUID = 1L;
	
	// Second BIEs.
	public static final int STRESS_BIE_INITIAL_STRESS = 0;
	public static final int STRESS_BIE_INITIAL_STRAIN = 1;
	public static final int STRAIN_BIE_INITIAL_STRESS = 2;
	public static final int STRAIN_BIE_INITIAL_STRAIN = 3;
	
	public static int BIE_CHOICE;
	
	public static int DISP_BIE_FIRST_FUNDSOL;
	public static int DISP_BIE_SECOND_FUNDSOL;
	public static int DISP_BIE_THIRD_FUNDSOL;
	
	public static int SECOND_BIE_FIRST_FUNDSOL;
	public static int SECOND_BIE_SECOND_FUNDSOL;
	public static int SECOND_BIE_THIRD_FUNDSOL;
	public static int FREETERM;
	
	private FundamentalSolution fundamentalSolution;
	private BemIntegrationCriteria integrationCriteria;

	@Override
	public String getLabel() {
		// TODO Auto-generated method stub
		return null;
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
	public abstract IMatrix getC(Element e) throws Exception;
	
	
	/**
	 * The method responsible to manage the different types of integration needed
	 * and return a map of matrices with the boundary element state variable BIE coefficients with the collocation point at cp.
	 * @param cp The current collocation node.
	 * @param e The boundary element to be integrated.
	 * @return The boundary element coefficients with the collocation point at cp.
	 */	
	public abstract HashMap<String, IMatrix> getC(BemBoundaryElement e, BemNode cp);
	
	/**
	 * The method responsible to manage the different types of integration needed
	 * and return a map of matrices with the boundary element internal variable BIE coefficients with the collocation point at cp.
	 * @param cp The current collocation node.
	 * @param e The boundary element to be integrated.
	 * @return The boundary element coefficients with the collocation point at cp.
	 */	
	public abstract HashMap<String, IMatrix> getInternalVariableBIECoefficients(BemBoundaryElement e, BemNode cp);
	
	/**
	 * The method responsible to manage the different types of integration needed
	 * and return a map of matrices with the boundary element dual internal variable BIE coefficients with the collocation point at cp.
	 * @param cp The current collocation node.
	 * @param e The boundary element to be integrated.
	 * @return The boundary element coefficients with the collocation point at cp.
	 */	
	public abstract HashMap<String, IMatrix> getDualInternalVariableBIECoefficients(BemBoundaryElement e, BemNode cp);
	
	/**
	 * The method responsible to manage the different types of integration needed
	 * and return a map of matrices with the domain cell state variable BIE coefficients with the collocation point at cp.
	 * @param cp The current collocation node.
	 * @param dc The domain cell to be integrated.
	 * @return The domain cell coefficients with the collocation point at cp.
	 */	
	public abstract HashMap<String, IMatrix> getC(BemDomainCell dc, BemNode cp);

	/**
	 * The method responsible to manage the different types of integration needed
	 * and return a map of matrices with the domain cell internal variable BIE coefficients with the collocation point at cp.
	 * @param cp The current collocation node.
	 * @param dc The domain cell to be integrated.
	 * @return The domain cell coefficients with the collocation point at cp.
	 */	
	public abstract HashMap<String, IMatrix> getInternalVariableBIECoefficients(BemDomainCell dc, BemNode cp);	

	/**
	 * The method responsible to manage the different types of integration needed
	 * and return a map of matrices with the domain cell dual internal variable BIE coefficients with the collocation point at cp.
	 * @param cp The current collocation node.
	 * @param dc The domain cell to be integrated.
	 * @return The domain cell coefficients with the collocation point at cp.
	 */	
	public abstract HashMap<String, IMatrix> getDualInternalVariableBIECoefficients(BemDomainCell dc, BemNode cp);
	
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
	/** Initiates the integration matrices setting the size of each one. 
	 * @param coefficients A hash map which will hold the integration coefficients.
	 * @param integrations A hash map containing various id key tags to identify what to integrate, which type of regular integration to perform, and where to store.
	 * @param be The boundary element or cell to be integrated. */
	public void initMatrices(HashMap<String, IMatrix> coefficients, HashMap<String, int[]> integrations, BemElement be) {
		
		for (int r = 0; r < integrations.size(); r++) {			
			
			int kernelkey = integrations.get(integrations.keySet().toArray()[r])[0];
			int typekey = integrations.get(integrations.keySet().toArray()[r])[1];
			int iDoF = be.getAnalysisModel().getNumberOfDOF(1);
			int iNodesPerElem = be.getIncidence().size();

			IMatrix aux = fundamentalSolution.getKernelSize(kernelkey);			
			
			switch (typekey) {

			case BemRegularIntegrator.KERNEL:	
				break;

			case BemRegularIntegrator.SHAPE_KERNEL:
				aux.setSize(aux.getNumRow(), aux.getNumCol() * iNodesPerElem);				
				break;

			case BemRegularIntegrator.NORMAL_KERNEL:
				aux.setSize(aux.getNumRow(), aux.getNumCol() * iDoF);			
				break;

			case BemRegularIntegrator.COORDINATE_KERNEL:
				aux.setSize(aux.getNumRow(), aux.getNumCol() * iDoF);				
				break;

			default:
				System.out.print("Integration type undefined!!");
				break;
			}
			
			coefficients.put(integrations.keySet().toArray()[r].toString(), aux);

		}		
		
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
	public IVector getRpm(Element e) {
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
	public String getStateVariableLabel() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getDerivedStateVariableLabel() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getSecondDerivedStateVariableLabel() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getDualVariableLabel() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getInternalVariableLabel() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getInternalDualVariableLabel() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getMPInternalVariableLabel() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getMPInternalDualVariableLabel() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getUnknownDualVariableLabel() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getCoefficientALabel() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getCoefficientBLabel() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getCoefficientCLabel() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public boolean isCombinable(AnalysisModel a) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public IMatrix getCpm(Element e) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}
	
	@Override
	public IVector getRpmCauchy(Element e) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix getCpmCauchy(Element e) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

}
