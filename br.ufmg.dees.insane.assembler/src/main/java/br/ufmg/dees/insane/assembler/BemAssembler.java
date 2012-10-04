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

package br.ufmg.dees.insane.assembler;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.Set;

import br.ufmg.dees.insane.assembler.bemDiagonalEvaluation.DiagonalTerms;
import br.ufmg.dees.insane.assembler.bemDiagonalEvaluation.DirectCPVDiagonalTerms;
import br.ufmg.dees.insane.assembler.bemDiagonalEvaluation.IndirectCPVDiagonalTerms;
import br.ufmg.dees.insane.assembler.bemDiagonalEvaluation.SelfRegularDiagonalTerms;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.load.ElementAreaLoad;
import br.ufmg.dees.insane.model.femModel.load.ElementLineLoad;
import br.ufmg.dees.insane.model.femModel.load.ElementLoad;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;

/** A abstract class representing an assembler for a BemModel.
 * @author Filipe Emanuel, Tatiana Ribeiro, Roque Pitangueira
 * @since October 2012 */
public abstract class BemAssembler implements Assembler {

	/**The BemModel of this Assembler.*/
	private BemModel bemModel;

	/** Represents the matrix Cuu in the smaller equation: CuuXu + CupXp = Np + Ep, derived from the state
	 * variable boundary integral equation. Holds the coefficients relatives to
	 * the UNKNOWN state variable and dual variable at the boundary of the model
	 * for the boundary nodes. */
	private IMatrix mCuu;

	/** Represents the matrix Cup in the smaller equation: CuuXu + CupXp = Np + Ep, derived from the state
	 * variable boundary integral equation. Holds the coefficients relatives to
	 * the KNOWN state variable and dual variable at the boundary of the model
	 * for the boundary nodes. */
	private IMatrix mCup;

	/** Represents the vector Xu in the smaller equation: CpuXu + CppXp = Nu + Eu, derived from the state
	 * variable boundary integral equation. May hold the values of the UNKNOWN boundary values after the solution
	 * of this assembler for the state variable and dual variable at the boundary of the model. */
	private IVector vXu;

	/** Represents the vector Xp in the smaller equation: CuuXu + CupXp = Np + Ep, derived from the state
	 * variable boundary integral equation. Holds the KNOWN boundary values of this assembler for
	 * the state variable and dual variable at the boundary of the model. */
	private IVector vXp;

	/** The number of EqBoundaryDoF. */
	private int iSizeEqBoundaryDoF;

	/** The number of EqInternalDoF. */
	private int iSizeEqInternalDoF;

	/** The number of ExpEqBoundaryElementNodesDoF. */
	private int iSizeExpEqBoundaryElementNodesDoF;

	/** The size of the vector Xu 
	 * It is the same of the number of unknown degrees of freedom of the getModel(). */
	private int sizeOfXu;

	/** The size of the vector Xp
	 * It is the same of the number of prescribed degrees of freedom of the getModel(). */
	private int sizeOfXp;

	/** The size of the vector X 
	 * It is the same of the number of total degrees of freedom of the getModel(). */
	private int sizeOfX;

	/** Indicates if the equation system is singular or not.*/
	private boolean isSingular = false;	

	/**For the diagonal terms evaluation. It is defined and set in init() method.*/
	private DiagonalTerms diagonalTerms;
	
	/** Temporary. For timing tests.*/
	private boolean print = false;	
	private long firstStartingTime;	
	private long secondStartingTime;
	
	/** {@inheritDoc} */
	public Model getModel() { return this.bemModel; }

	/** {@inheritDoc} */
	public void setModel(Model a) { this.bemModel = (BemModel) a; }
	
	/** @return The diagonalTerms attribute.*/	
	public DiagonalTerms getDiagonalTerms() { return diagonalTerms; }

	/** @param diagonalTerms The diagonalTerms to be set as attribute.*/
	public void setDiagonalTerms(DiagonalTerms diagonalTerms) { this.diagonalTerms = diagonalTerms; }
	
	/** Gets the print variable current value.
	 * @return The print variable current value.*/
	public boolean getPrintStatus() { return print; }
	
	/** Sets the print variable value.
	 * @param a A boolean. */
	public void setPrint(boolean a) { print = a; }
	
	/** {@inheritDoc} */
	public boolean isSingular() { return isSingular; }
	
	/** {@inheritDoc} */
	public void setSingular(boolean a) { isSingular = a; }	

	/** {@inheritDoc} */
	public int getSizeOfX() { return this.sizeOfX; }	

	/** {@inheritDoc} */
	public int getSizeOfXu() { return this.sizeOfXu; }

	/** {@inheritDoc} */
	public int getSizeOfXp() { return this.sizeOfXp; }
	
	/** {@inheritDoc} */
	public void setSizeOfX(int a) { this.sizeOfX = a; }
	
	/** {@inheritDoc} */
	public void setSizeOfXu(int a) { this.sizeOfXu = a; }
	
	/** {@inheritDoc} */
	public void setSizeOfXp(int a) { this.sizeOfXp = a; }	
	
	/** @return The matrix iSizeEqBoundaryDoF.*/
	public int getiSizeEqBoundaryDoF() { return iSizeEqBoundaryDoF; }

	/** @param iSizeEqBoundaryDoF The number of equations.*/
	public void setiSizeEqBoundaryDoF(int iSizeEqBoundaryDoF) { this.iSizeEqBoundaryDoF = iSizeEqBoundaryDoF; }

	/** @return The matrix iSizeEqInternalDoF.*/
	public int getiSizeEqInternalDoF() { return iSizeEqInternalDoF; }

	/** @param iSizeEqInternalDoF The number of equations.*/
	public void setiSizeEqInternalDoF(int iSizeEqInternalDoF) { this.iSizeEqInternalDoF = iSizeEqInternalDoF; }
	
	/** @return The matrix iSizeExpEqBoundaryElementNodesDoF.*/
	public int getiSizeExpEqBoundaryElementNodesDoF() { return iSizeExpEqBoundaryElementNodesDoF; }
	
	/** @param iSizeExpEqBoundaryElementNodesDoF The number of equations.*/
	public void setiSizeExpEqBoundaryElementNodesDoF(int iSizeExpEqBoundaryElementNodesDoF) { this.iSizeExpEqBoundaryElementNodesDoF = iSizeExpEqBoundaryElementNodesDoF; }	

	/** {@inheritDoc}. */
	public IMatrix getCuu() {
		return mCuu;
	}
	/** {@inheritDoc}. */
	public void setCuu(IMatrix mCuu) {
		this.mCuu = mCuu;
	}

	/** {@inheritDoc}. */
	public IMatrix getCup() {
		return mCup;
	}
	/** {@inheritDoc}. */
	public void setCup(IMatrix mCup) {
		this.mCup = mCup;
	}

	/** {@inheritDoc}. */
	public IMatrix getCpu() {
		return new IMatrix(getSizeOfXu(), getSizeOfXu());
	}

	/** {@inheritDoc}. */
	public IMatrix getCpp() {
		return new IMatrix(getSizeOfXu(), getSizeOfXp());
	}

	/** {@inheritDoc}. */
	public IVector getNp() {
		return new IVector(getSizeOfXu());
	}

	/** {@inheritDoc} */
	public IVector getEp() {
		return new IVector(getSizeOfXu());
	}

	/** {@inheritDoc}. */
	public IVector getEu() {
		return new IVector(getSizeOfXu());
	}

	/** {@inheritDoc}. */
	public IVector getNu() {
		return new IVector(getSizeOfXu());
	}

	/** {@inheritDoc}. */
	public IVector getXu() {
		return vXu;
	}

	/** {@inheritDoc}. */
	public void zeroXu(IVector vXu) {
		this.vXu = vXu;
	}
	
	/** {@inheritDoc}. */
	public void init() {

		if (((BemProblemDriver) bemModel.getProblemDriver()).getFormulation().equals(BemProblemDriver.DIRECTCPV)) { diagonalTerms = new DirectCPVDiagonalTerms(); }
		if (((BemProblemDriver) bemModel.getProblemDriver()).getFormulation().equals(BemProblemDriver.INDIRECTCPV)) { diagonalTerms = new IndirectCPVDiagonalTerms(); }
		if (((BemProblemDriver) bemModel.getProblemDriver()).getFormulation().equals(BemProblemDriver.SELFREGULAR)) { diagonalTerms = new SelfRegularDiagonalTerms(); }

		bemModel.init();
		numberEquations();
		assembleMatrices();

	}
	
	/** Assemble the matrix system. */
	public abstract void assembleMatrices();
	
	/** {@inheritDoc}. */
	public void update() throws Exception {		
		this.bemModel.update();
	}
	
	/** Start timer (and print a heading if variable print is true). */	 
	public void startFirstTimer() {
		firstStartingTime = System.currentTimeMillis();
	}
	
	/** End timer (and print the time spent (difference) if variable print is true).
	* @param s A string containing the header to be printed. */
	public void endFirstTimer(String s) {
		long end = System.currentTimeMillis();
		float seconds = (end - firstStartingTime) / 1000F;				
		if (print) { System.out.print(s + " [" + Float.toString(seconds) + " seconds]\n\n"); }
	}
	
	/** Start timer (and print a heading if variable print is true).
	 * @param s A string containing the header to be printed. */
	public void startSecondTimer(String s) {
		secondStartingTime = System.currentTimeMillis();
		if (print) { System.out.print(s); }
	}
	
	/** End timer (and print the time spent (difference) if variable print is true). */
	public void endSecondTimer() {
		long end = System.currentTimeMillis();
		float seconds = (end - secondStartingTime) / 1000F;				
		if (print) { System.out.print(" [" + Float.toString(seconds) + " seconds]\n"); }
	}
	
	/** {@inheritDoc} */
	public IVector getXp() {
		return this.vXp;
	}
	
	/** {@inheritDoc} */
	public void setXp() {
		// TODO Auto-generated method stub		
	}

	/** {@inheritDoc}. */
	public void setCpu(IMatrix mCpu) {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc}. */
	public void setCpp(IMatrix mCpp) {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc} */
	public IMatrix getA() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getApu() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getAup() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getApp() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getAuu() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getB() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getBpu() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getBup() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getBpp() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getBuu() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc}. */
	public IMatrix getC() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc}. */
	public void setNu(IVector ru) {
		// TODO Auto-generated method stub		
	}
	
	/** {@inheritDoc}. */
	public IVector getX() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IVector getDerivedX() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public void setDerivedXu(IVector xu) {
		// TODO Auto-generated method stub

	}

	/** {@inheritDoc} */
	public IVector getDerivedXu() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public void setDerivedXp() {
		// TODO Auto-generated method stub

	}

	/** {@inheritDoc} */
	public IVector getDerivedXp() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IVector getSecondDerivedX() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public void setSecondDerivedXu(IVector xu) {
		// TODO Auto-generated method stub

	}

	/** {@inheritDoc} */
	public IVector getSecondDerivedXu() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public void setSecondDerivedXp() {
		// TODO Auto-generated method stub

	}

	/** {@inheritDoc} */
	public IVector getSecondDerivedXp() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IVector getN() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IVector getE() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IVector getFp() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getIncrementalC() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getIncrementalCpu() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getIncrementalCup() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getIncrementalCpp() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getIncrementalCuu() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getTotalC() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getTotalCpu() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getTotalCup() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getTotalCpp() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getTotalCuu() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getIncrementalA() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getIncrementalApu() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getIncrementalAup() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getIncrementalApp() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getIncrementalAuu() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getTotalA() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getTotalApu() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getTotalAup() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getTotalApp() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getTotalAuu() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getIncrementalB() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getIncrementalBpu() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getIncrementalBup() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getIncrementalBpp() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getIncrementalBuu() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getTotalB() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getTotalBpu() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getTotalBup() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getTotalBpp() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getTotalBuu() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public void initEquations() {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc}. */
	public void init(Node node) {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc}. */
	public void init(ArrayList<Node> nodesList) {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc}. */
	public void numberEquations(Node node) {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc}. */
	public void numberEquations(ArrayList<Node> nodesList) {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc} */
	public void assignInitialState() {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc}. */
	public IVector setProportionalLoad(double time) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc}. */
	public IVector setConstantLoad(double time) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}	

	/** {@inheritDoc}. */
	public void clean() {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc}. */
	public void setIterationEnd() {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc}. */
	public IVector setProportionalLoad() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc}. */
	public IVector setConstantLoad() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}
	
	/** {@inheritDoc}. */
	public void addLoading(LoadCombination lc) {
		addLoading(lc, 0.0);
	}

	/** {@inheritDoc}. */
	public void addLoading(LoadCombination lc, double time) {

		this.initLoading();

		Iterator<LoadCase> iterator = lc.getLoadCasesList().iterator();
		while (iterator.hasNext()) {
			LoadCase lcase = iterator.next();

			//Setting element line loads
			HashMap<Element, ArrayList<ElementLoad>> elmap = this.getModel().getLoading(lcase.getLabel()).getElmLineLoads();
			Set<Element> elmLineKeys = elmap.keySet();
			Iterator<Element> elmLineIter = elmLineKeys.iterator();
			while (elmLineIter.hasNext()) {
				Element elm = elmLineIter.next();
				ArrayList<ElementLoad> elList = elmap.get(elm);
				ListIterator<ElementLoad> elIter = elList.listIterator();
				ArrayList<ElementLoad> elLineList = new ArrayList<ElementLoad>();
				while (elIter.hasNext()) {
					ElementLineLoad el = new ElementLineLoad(elIter.next());
					el.scale(lcase.getValue(time));
					elLineList.add(el);
				}
				elm.getElementValues().put(Element.LINE_DUAL_VARIABLE, elLineList);
			}

			//Setting element area loads
			HashMap<Element, ArrayList<ElementLoad>> eamap = this.getModel().getLoading(lcase.getLabel()).getElmAreaLoads();
			Set<Element> elmAreaKeys = eamap.keySet();
			Iterator<Element> elmAreaIter = elmAreaKeys.iterator();
			while (elmAreaIter.hasNext()) {
				Element elm = elmAreaIter.next();
				ArrayList<ElementLoad> elList = eamap.get(elm);
				ListIterator<ElementLoad> elIter = elList.listIterator();
				ArrayList<ElementLoad> elAreaList = new ArrayList<ElementLoad>();
				while (elIter.hasNext()) {
					ElementAreaLoad el = new ElementAreaLoad(elIter.next());
					el.scale(lcase.getValue(time));
					elAreaList.add(el);
				}
				elm.getElementValues().put(Element.AREA_DUAL_VARIABLE, elAreaList);
			}


		}

	}

	/** {@inheritDoc}. */
	public void setLoading(LoadCase lcase) {
		setLoading(lcase, 0.0);
	}

	/** {@inheritDoc} */
	public void setLoading(LoadCase lcase, double time) {

		this.initLoading();

		//Setting element line loads
		HashMap<Element, ArrayList<ElementLoad>> elmap = this.getModel().getLoading(lcase.getLabel()).getElmLineLoads();
		Set<Element> elmLineKeys = elmap.keySet();
		Iterator<Element> elmLineIter = elmLineKeys.iterator();
		while (elmLineIter.hasNext()) {
			Element elm = elmLineIter.next();
			ArrayList<ElementLoad> elList = elmap.get(elm);
			ListIterator<ElementLoad> elIter = elList.listIterator();
			ArrayList<ElementLoad> elLineList = new ArrayList<ElementLoad>();
			while (elIter.hasNext()) {
				ElementLineLoad el = new ElementLineLoad(elIter.next());
				//el.setShape(this.getLineLoadFunction(el.getNumberOfLoads()));
				el.scale(lcase.getValue(time));
				elLineList.add(el);
			}
			elm.getElementValues().put(Element.LINE_DUAL_VARIABLE, elLineList);
		}

		//Setting element area loads
		HashMap<Element, ArrayList<ElementLoad>> eamap = this.getModel().getLoading(lcase.getLabel()).getElmAreaLoads();
		Set<Element> elmAreaKeys = eamap.keySet();
		Iterator<Element> elmAreaIter = elmAreaKeys.iterator();
		while (elmAreaIter.hasNext()) {
			Element elm = elmAreaIter.next();
			ArrayList<ElementLoad> elList = eamap.get(elm);
			ListIterator<ElementLoad> elIter = elList.listIterator();
			ArrayList<ElementLoad> elAreaList = new ArrayList<ElementLoad>();
			while (elIter.hasNext()) {
				ElementAreaLoad el = new ElementAreaLoad(elIter.next());
				//el.setShape(this.getAreaLoadFunction(el.getNumberOfLoads()));
				el.scale(lcase.getValue(time));
				elAreaList.add(el);
			}
			elm.getElementValues().put(Element.AREA_DUAL_VARIABLE, elAreaList);
		}

	}

	/** {@inheritDoc} */
	public void initLoading() {
		Iterator<Node> iterator = this.getModel().getNodesList().iterator();
		while (iterator.hasNext()) {
			Node node = iterator.next();
			DoublePointValues dualVar = new DoublePointValues();
			for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
				dualVar.addPointValue(0.0);
			}
			node.setNodeValues(Node.DUAL_VARIABLE, dualVar);
		}

		Iterator<Element> iteratorElm = this.getModel().getElementsList().iterator();
		while (iteratorElm.hasNext()) {
			Element elm = iteratorElm.next();
			elm.getElementValues().remove(Element.POINT_DUAL_VARIABLE);
			elm.getElementValues().remove(Element.LINE_DUAL_VARIABLE);
			elm.getElementValues().remove(Element.AREA_DUAL_VARIABLE);
		}
	}

}
