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

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.load.ElementLineLoad;
import br.ufmg.dees.insane.model.femModel.load.ElementLoad;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;
import br.ufmg.dees.insane.util.pointValues.IntPointValues;

/**
 * A class representing an assembler BemModel equation Ax" + Bx' + Cx = R - F.
 *
 * @author Tatiana Ribeiro, Filipe Emanuel (Roque Pitangueira, Marcos Fonseca, Samir Silva, Flavio Fonseca, Jamile Fuina)
 * @since June 2011, last modified June 2011
 */

public class BemAssemblerOLD implements Assembler {

	/**The BemModel of this Assembler.*/
	private Model bemModel;	

	/** Represents the matrix A in the smaller equation: Ax = B, derived from the state
	 * variable boundary integral equation and holding the coefficients relatives to
	 * the unknown state variable and dual variable at the boundary of the model.
	 * */

	private IMatrix mCuu;

	/** Represents the vector B in the smaller equation: Ax = B, derived from the state
	 * variable boundary integral equation and holding the values of the multiplication of
	 * the coefficients relatives to the known state variable and dual variable at the boundary
	 * of the model .
	 * */

	private IVector mR;

	/** 
	 * The size of the vector Xu 
	 * It is the same of the number of unknown degrees of freedom of the FemModel.
	 */
	private int sizeOfXu;

	/** 
	 * The size of the vector X 
	 * It is the same of the number of total degrees of freedom of the FemModel.
	 */
	private int sizeOfX;

	/** 
	 * The size of the vector Xp
	 * It is the same of the number of prescribed degrees of freedom of the FemModel.
	 */
	private int sizeOfXp;

	/** Indicates if the equation system is singular or not.*/
	private boolean isSingular = false;

	// throw new UnsupportedOperationException("Operation not supported");

	/** {@inheritDoc} */

	public Model getModel() {
		return this.bemModel;
	}

	/** {@inheritDoc} */

	public void setModel(Model a) {
		this.bemModel = a;
	}

	/** {@inheritDoc} */

	public int getSizeOfX() {
		return this.sizeOfX;
	}

	/** {@inheritDoc} */

	public void setSizeOfX(int a) {
		this.sizeOfX = a;
	}

	/** {@inheritDoc} */

	public int getSizeOfXu() {
		return this.sizeOfXu;
	}

	/** {@inheritDoc} */

	public void setSizeOfXu(int a) {
		this.sizeOfXu = a;
	}

	/** {@inheritDoc} */

	public int getSizeOfXp() {
		return this.sizeOfXp;
	}

	/** {@inheritDoc} */

	public void setSizeOfXp(int a) {
		this.sizeOfXp = a;
	}

	/** {@inheritDoc} */

	public void setSingular(boolean a) {
		isSingular = a;
	}

	/** {@inheritDoc} */

	public boolean isSingular() {
		return isSingular;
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

	public IMatrix getCpu() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc}. */

	public IMatrix getCup() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc}. */

	public IMatrix getCpp() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc}. */

	public IMatrix getCuu() throws Exception {
		return mCuu;
	}

	/** {@inheritDoc}. */

	public void setCuu(IMatrix mCuu) throws Exception {
		this.mCuu = mCuu;
	}

	/** {@inheritDoc}. */

	public IVector getR() throws Exception {
		return mR;
	}

	/** {@inheritDoc}. */

	public void setR(IVector mR) throws Exception {
		this.mR = mR;
	}

	/** {@inheritDoc}. */

	public IVector getX() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */

	public void setXu(IVector xu) {
		// TODO Auto-generated method stub

	}

	/** {@inheritDoc} */

	public IVector getXu() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */

	public void setXp() {
		// TODO Auto-generated method stub

	}

	/** {@inheritDoc} */

	public IVector getXp() {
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

	public IVector getNp() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */

	public void setNu(IVector ru) {
		// TODO Auto-generated method stub

	}

	/** {@inheritDoc} */

	public IVector getNu() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */

	public IVector getE() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */

	public IVector getEp() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */

	public IVector getEu() {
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

	/** {@inheritDoc}. */

	public void init() {

		bemModel.init();
		numberEquations();		

	}

	/** Assemble matrices A and B in the smaller equation: Ax = B, derived from the state
	 * variable boundary integral equation. Matrix A is kept in the class variable mCuu and
	 * Matrix B in the class variable mR.  
	 * */

	public void assembleMatrices() {

		ListIterator<Node> boundarynodes = bemModel.getNodesList().listIterator();
		while (boundarynodes.hasNext()) {

			// ccp = current collocation point
			Node ccp = boundarynodes.next();
			int ccpDoF = ccp.getNumberOfDegreesOfFreedom();	
			int [] ccpEquations = getNodeEquations(ccp);

			ListIterator<Element> elements = bemModel.getElementsList().listIterator();
			while (elements.hasNext()) {

				Element element = elements.next();
				int elementNodes = element.getIncidence().size();

				// OBS. Considering that all nodes in an element has the same number of DoF.
				int iDoFPerElemNode = element.getNode(0).getNumberOfDegreesOfFreedom();

				// Get element coefficients H, G and sef-reg term Tij.
				//   | Hij(n1) | Hij(n2) | ... | Hij(nn) |
				//   | ------- | ------- |-----| ------- |
				//   | Gij(n1) | Gij(n2) | ... | Gij(nn) |
				//   | ------- | ------- |-----| ------- |
				//   | Tij(sr) | ------- | ... | ------- |

				// Exclusive element: Cast BemElement
				IMatrix mCofficients = ((BemElement) element).getCoefficients(ccp);

				for (int i = 0; i < elementNodes; i++) {

					// cen = current element node
					ElementNode cen = element.getIncidence().get(i);
					int cenDoF = cen.getNumberOfDegreesOfFreedom();
					int [] cenEquations = getNodeEquations(cen);

					for (int j = 0; j < cenDoF; j++) {

						// -------------------------------------------------------------
						// asking node i if it is restrained in the j direction.
						// -------------------------------------------------------------
						if (cen.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(j)) {

							double du = cen.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(j);
							
							for (int k = 0; k < ccpDoF; k++) {

								int tempRow = k;
								int tempColumn = iDoFPerElemNode * i + j;
								double coefficient = mCofficients.getElement(tempRow, tempColumn);
								tempRow = ccpEquations[k] - 1;
								double aux = -coefficient * du;
								mR.addElement(tempRow, aux);

							}

						} else {

							for (int k = 0; k < ccpDoF; k++) {

								int tempRow = k;
								int tempColumn = iDoFPerElemNode * i + j;								
								double coefficient = mCofficients.getElement(tempRow, tempColumn);
								tempRow = ccpEquations[k] - 1;
								tempColumn = cenEquations[j] - 1;
								mCuu.addElement(tempRow, tempColumn, coefficient); 

							}
						}

						// -------------------------------------------------------------------------------
						// asking element node if it has tractions prescribed in direction j.
						// -------------------------------------------------------------------------------


						if (cen.getElementNodeValues(ElementNode.LIBERATIONS).getBooleanPointValue(j)) {

							double dt = 0;
							
							if (element.getElementValues().containsKey(Element.LINE_DUAL_VARIABLE))	{
							ElementLoad eload = ((ArrayList<ElementLoad>) element.getElementValues().get(Element.LINE_DUAL_VARIABLE)).get(0);
							PointLoad pload = eload.getPointLoadsList().get(i);
							dt = pload.getLoad(j);
							}
							
							for (int k = 0; k < ccpDoF; k++) {
								
								
								
								int tempRow = ccpDoF + k;
								int tempColumn = iDoFPerElemNode * i + j;								
								double coefficient = mCofficients.getElement(tempRow, tempColumn);
								tempRow = ccpEquations[k] - 1;
								double aux = +coefficient * dt;
								mR.addElement(tempRow, aux);

							}

						} else {

							for (int k = 0; k < ccpDoF; k++) {

								int tempRow = ccpDoF + k;
								int tempColumn = iDoFPerElemNode * i + j;								
								double coefficient = mCofficients.getElement(tempRow, tempColumn);
								tempRow = ccpEquations[k] - 1;
								tempColumn = cenEquations[j] - 1;
								mCuu.addElement(tempRow, tempColumn, -coefficient);						

							}
						}



						// -------------------------------------------------------------
						// asking collocation node if it is restrained in the j direction.
						// -------------------------------------------------------------

						if (i == 0) {
							if (ccp.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(j)) {

								for (int k = 0; k < ccpDoF; k++) {

									int tempRow = 2 * ccpDoF + k;
									int tempColumn = j;
									double du = ccp.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(j);
									double coefficient = mCofficients.getElement(tempRow, tempColumn);
									tempRow = ccpEquations[k] - 1;
									double aux = (coefficient * du);
									mR.addElement(tempRow, aux);

								}

							} else {

								for (int k = 0; k < ccpDoF; k++) {

									int tempRow = 2 * ccpDoF + k;
									int tempColumn = j;								
									double coefficient = mCofficients.getElement(tempRow, tempColumn);
									tempRow = ccpEquations[k] - 1;
									tempColumn = ccpEquations[j] - 1;
									mCuu.addElement(tempRow, tempColumn, -coefficient); 

								}
							}							
						}
						
						
					}
				}
			}
		}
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

	public void initEquations() {

		this.setSizeOfX(0);
		this.setSizeOfXu(0);
		this.setSizeOfXp(0);
		Node node;
		ListIterator<Node> nodes = bemModel.getNodesList().listIterator();
		while (nodes.hasNext()) {
			IntPointValues ipv = new IntPointValues();
			node = nodes.next();
			for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
				ipv.addPointValue(0);
			}
			node.setNodeValues(Node.EQUATIONS, ipv);
		}
	}

	/** {@inheritDoc} */

	public void numberEquations() {

		initEquations();
		Node node;			
		ListIterator<Node> nodes = bemModel.getNodesList().listIterator();
		while (nodes.hasNext()) {
			node = nodes.next();
			for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
				this.setSizeOfXu(this.getSizeOfXu() + 1);
				node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, this.getSizeOfXu());
			}
		}

		try {		
			IMatrix mCuu = new IMatrix(this.getSizeOfXu(), this.getSizeOfXu());		
			mCuu.setZero();
			setCuu(mCuu);

			IVector mR = new IVector(this.getSizeOfXu());		
			mR.zero();
			setR(mR);

		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	/** @param n A node
	 * @return An array with n's equations numbers  */

	private int[] getNodeEquations(Node n) {

		int nDOF = n.getNumberOfDegreesOfFreedom();
		int[] equations = new int[nDOF];

		for (int j = 0; j < nDOF; j++) {
			equations[j] = n.getNodeValues(Node.EQUATIONS).getIntPointValue(j);
		}

		return equations;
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
			elm.getElementValues().remove(Element.VOLUME_DUAL_VARIABLE);
			elm.getElementValues().remove(Element.TEMPERATURE_VARIATION);
			Iterator<ElementNode> iteratorElmNode = elm.getIncidence().iterator();
			while (iteratorElmNode.hasNext()) {
				ElementNode elmNode = iteratorElmNode.next();
				elmNode.getElementNodeValues().remove(ElementNode.INITIAL_EQUIVALENT_NODAL_DUAL_STATE_VARIABLE);
			}
		}
	}

	/** {@inheritDoc} */
	public void assignInitialState() {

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

	public void update() throws Exception {
		// TODO Auto-generated method stub

	}

	/** {@inheritDoc}. */

	public void clean() {
		// TODO Auto-generated method stub

	}

	/** {@inheritDoc}. */

	public void setIterationEnd() {
		// TODO Auto-generated method stub

	}

}
