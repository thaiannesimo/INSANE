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
import br.ufmg.dees.insane.model.bemModel.element.BemCell;
import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/** A class defining a BEM problem driver.
 * @author Filipe Emanuel, Tatiana Ribeiro, Roque Pitangueira
 * @since June 2011
 */

public class BemProblemDriver extends ProblemDriver {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	private FundamentalSolution fundamentalSolution;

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
	public IMatrix getC(Element e) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}
	
	/**
	 * The method responsible to integrate the ENF (equivalent nodal forces) matrix of the given element.
	 * @param e The given element.
	 * @return The element's ENF matrix.
	 */
	
	public IMatrix getENFMatrix(BemElement e) {
		// TODO Auto-generated method stub
		return null;
	}
	
	/**
	 * The method responsible to integrate the ENF (equivalent nodal forces) matrix of the given cell.
	 * @param c The given cell.
	 * @return The cells's ENF matrix.
	 */
	
	public IMatrix getENFMatrix(BemCell c) {
		// TODO Auto-generated method stub
		return null;
	}
	
	/**
	 * The method responsible to manage the different types of integration needed
	 * and return a map of matrices with the element coefficients with the collocation point at cp.
	 * @param cp The current collocation node.
	 * @param e The element to be integrated.
	 * @return The element e coefficients with the collocation point at cp.
	 */
	
	public HashMap<String, IMatrix> getCoefficients(BemElement e, BemNode cp) {
		// TODO Auto-generated method stub
		return null;
	}
	
	/**
	 * The method responsible to manage the different types of integration needed
	 * and return a map of matrices with the cell coefficients with the collocation point at cp.
	 * @param cp The current collocation node.
	 * @param c The cell to be integrated.
	 * @return The cell c coefficients with the collocation point at cp.
	 */
	
	public HashMap<String, IMatrix> getCoefficients(BemCell c, BemNode cp) {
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
	
	/**
	 * @return The problemdriver's fundamental solution
	 * */
	
	public FundamentalSolution getFundamentalSolution() {
		return fundamentalSolution;
	}
	
	/**
	 * @param fundamentalSolution The FundamentalSolution to be set as the problemdriver's
	 * */
	
	public void setFundamentalSolution(FundamentalSolution fundamentalSolution) {
		this.fundamentalSolution = fundamentalSolution;
	}

}
