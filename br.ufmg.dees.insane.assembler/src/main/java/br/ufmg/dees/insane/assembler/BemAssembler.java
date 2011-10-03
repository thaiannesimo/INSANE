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
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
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

/** A class representing an assembler BemModel equation Ax" + Bx' + Cx = R - F.
 * @author Filipe Emanuel, Tatiana Ribeiro, Roque Pitangueira
 * @since June 2011
 */

public class BemAssembler implements Assembler {

	/**The BemModel of this Assembler.*/
	private Model bemModel;	

	/** Represents the matrix Cuu in the smaller equation: CuuXu + CupXp = Np + Ep, derived from the state
	 * variable boundary integral equation. Holds the coefficients relatives to
	 * the UNKNOWN state variable and dual variable at the boundary of the model
	 * for the boundary nodes.
	 * */

	private IMatrix mCuu;

	/** Represents the matrix Cup in the smaller equation: CuuXu + CupXp = Np + Ep, derived from the state
	 * variable boundary integral equation. Holds the coefficients relatives to
	 * the KNOWN state variable and dual variable at the boundary of the model
	 * for the boundary nodes.
	 * */

	private IMatrix mCup;

	/** Represents the matrix Cuu in the smaller equation: CuuXu + CupXp = Np + Ep, derived from the state
	 * variable boundary integral equation. Holds the coefficients relatives to
	 * the UNKNOWN state variable and dual variable at the boundary of the model
	 * for the domain (internal) nodes.
	 * */

	private IMatrix mCpu;

	/** Represents the matrix Cup in the smaller equation: CpuXu + CppXp = Nu + Eu, derived from the state
	 * variable boundary integral equation. Holds the coefficients relatives to
	 * the KNOWN state variable and dual variable at the boundary of the model
	 * for the domain (internal) nodes.
	 * */

	private IMatrix mCpp;

	/** Represents the vector Xu in the smaller equation: CpuXu + CppXp = Nu + Eu, derived from the state
	 * variable boundary integral equation. May hold the values of the UNKNOWN boundary values after the solution
	 * of this assembler for the state variable and dual variable at the boundary of the model.
	 * */

	private IVector vXu;

	/** Represents the vector Xp in the smaller equation: CuuXu + CupXp = Np + Ep, derived from the state
	 * variable boundary integral equation. Holds the KNOWN boundary values of this assembler for
	 * the state variable and dual variable at the boundary of the model.
	 * */

	private IVector vXp;

	/** Represents the vector Ep in the smaller equation: CuuXu + CupXp = Np + Ep, derived from the state
	 * variable boundary integral equation. Holds the KNOWN boundary coefficients * values of this assembler for
	 * the self-regular integral term for boundary collocation points.
	 * */

	private IVector vEp;

	/** Represents the vector Eu in the smaller equation: CpuXu + CppXp = Nu + Eu, derived from the state
	 * variable boundary integral equation. Holds the KNOWN boundary coefficients * values of this assembler for
	 * the self-regular integral term for domain collocation points.
	 * */

	private IVector vEu;

	/** Represents the vector Np in the smaller equation: CuuXu + CupXp = Np + Ep, derived from the state
	 * variable boundary integral equation.
	 * */

	private IVector vNp;

	/** Represents the vector Nu in the smaller equation: CpuXu + CppXp = Nu + Eu, derived from the state
	 * variable boundary integral equation. Holds the evaluated displacements at internal nodes.
	 * */

	private IVector vNu;

	/** 
	 * The size of the vector Xu 
	 * It is the same of the number of unknown degrees of freedom of the FemModel.
	 */
	private int sizeOfXu;

	/** 
	 * The size of the vector Xp
	 * It is the same of the number of prescribed degrees of freedom of the FemModel.
	 */
	private int sizeOfXp;

	/** 
	 * The size of the vector X 
	 * It is the same of the number of total degrees of freedom of the FemModel.
	 */
	private int sizeOfX;

	/**
	 * the number of internal equations (Dof).
	 */	
	private int sizeOfInternalEqs;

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
	public int getSizeOfInternalEqs() {
		return sizeOfInternalEqs;
	}
	/** {@inheritDoc} */
	public void setSizeOfInternalEqs(int sizeOfInternalEqs) {
		this.sizeOfInternalEqs = sizeOfInternalEqs;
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
		return mCpu;
	}
	/** {@inheritDoc}. */
	public void setCpu(IMatrix mCpu) {
		this.mCpu = mCpu;
	}


	/** {@inheritDoc}. */
	public IMatrix getCpp() {
		return mCpp;
	}
	/** {@inheritDoc}. */
	public void setCpp(IMatrix mCpp) {
		this.mCpp = mCpp;
	}


	/** {@inheritDoc}. */
	public IVector getNp() {
		this.assembleMatrices();
		return vNp;
	}
	/** {@inheritDoc}. */
	public void setNp(IVector vNp) {
		this.vNp = vNp;
	}


	/** {@inheritDoc}. */
	public IVector getNu() {
		return vNu;
	}
	/** {@inheritDoc}. */
	public void setNu(IVector vNu) {
		this.vNu = vNu;
	}


	/** {@inheritDoc} */
	public IVector getEp() {
		return vEp;
	}
	/** {@inheritDoc}. */
	public void setEp(IVector vEp) {
		this.vEp = vEp;
	}

	/** {@inheritDoc} */
	public IVector getEu() {
		return vEu;
	}
	/** {@inheritDoc}. */
	public void setEu(IVector vEu) {
		this.vEu = vEu;
	}


	/** {@inheritDoc}. */
	public IVector getXu() {
		return vXu;
	}
	/** {@inheritDoc}. */
	public void setXu(IVector vXu) {

		this.vXu = vXu;

	}


	/** {@inheritDoc}. */
	public IVector getXp() {
		return vXp;
	}
	/** {@inheritDoc}. */
	public void setXp(IVector vXp) {
		this.vXp = vXp;
	}
	/** {@inheritDoc}. */
	public void setXp() {

		Node node;
		ElementNode elmnode;
		Element element;

		ListIterator<Element> elements = bemModel.getElementsList().listIterator();
		while (elements.hasNext()) {
			element = elements.next();
			for (int i = 0; i < element.getIncidence().size(); i++) {
				elmnode = element.getIncidence().get(i);
				node = elmnode.getNode();
				for (int j = 0; j < node.getNumberOfDegreesOfFreedom(); j++) {

					if (elmnode.getElementNodeValues(ElementNode.LIBERATIONS).getBooleanPointValue(j)) {

						double dt = 0;
						if (element.getElementValues().containsKey(Element.LINE_DUAL_VARIABLE))	{

							@SuppressWarnings("unchecked")
							ElementLoad eload = ((ArrayList<ElementLoad>) element.getElementValues().get(Element.LINE_DUAL_VARIABLE)).get(0);

							PointLoad pload = eload.getPointLoadsList().get(i);
							dt = pload.getLoad(j);
						}

						int tempRow = elmnode.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue(j);
						vXp.setElement(tempRow - 1, dt);

					} else {

						if (node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(j)) {

							double du = node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(j);

							int tempRow = elmnode.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue(j);
							vXp.setElement(tempRow - 1, du);
						}

					}
				}
			}
		}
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

	/** Assemble the system matrices. As:
	 * 
	 * |  Cuu  |  Cup  | |Xu|   |Ep|   |Np|   |Fp|
	 * |-------|-------| |--| = |--| + |--| - |--|
	 * |  Cpu  |  Cpp  | |Xp|   |Eu|   |Nu|   |Fu|
	 * 
	 * */

	public void assembleMatrices() {

		setXp();

		ListIterator<Node> nodeslist = bemModel.getNodesList().listIterator();
		while (nodeslist.hasNext()) {

			// ccp = current collocation point
			BemNode ccp = (BemNode) nodeslist.next();
			int ccpDoF = ccp.getNumberOfDegreesOfFreedom();
			int ccpNoDIV = bemModel.getGlobalAnalysisModel().getNumberOfDualInternalVariables();
			int [] ccpEquations = getNodeEquations(ccp);

			// -----------------------------------------
			// self-regular BIEs needed information
			// -----------------------------------------
			
			BemNode nearestBoundaryNode = getNearestBoundaryNode(ccp);
			int [] nbnEquations = getNodeEquations(nearestBoundaryNode);
			ArrayList<BemElement> nbnElements = getNearestBoundaryNodeElements(nearestBoundaryNode);
			
			ArrayList<IMatrix> mAklrs = new ArrayList<IMatrix>();
			ArrayList<IMatrix> mBklrs = new ArrayList<IMatrix>();
			
			IVector vMedianNormal = new IVector(bemModel.getGlobalAnalysisModel().getDominion());					
			
			for (int i = 0; i < nbnElements.size(); i++) {
				
				BemElement be = nbnElements.get(i);
				
				vMedianNormal.add(be.getNodeNormal(nearestBoundaryNode));
				
				mAklrs.add(i, be.getDisplacementGradientAklrMatrix(nearestBoundaryNode));
				mAklrs.get(i).scale(1.0 / nbnElements.size());
				
				mBklrs.add(i, be.getDisplacementGradientBklrMatrices(nearestBoundaryNode));				
				mBklrs.get(i).scale(1.0 / nbnElements.size());
				
			}			

			vMedianNormal.scale(1.0 / vMedianNormal.norm());
			
			// -----------------------------------------
			// -----------------------------------------

			ListIterator<Element> elementslist = bemModel.getElementsList().listIterator();
			while (elementslist.hasNext()) {

				BemElement element = (BemElement) elementslist.next();
				int elementNodes = element.getIncidence().size();

				// OBS. Considering that all nodes in an element has the same number of DoF.
				int iDoFPerElemNode = element.getNode(0).getNumberOfDegreesOfFreedom();

				// Get element coefficients
				//   | Tij(n1)  | Tij(n2)  | ... | Tij(nn) |
				//   | -------- | -------- |-----| ------- |
				//   | Uij(n1)  | Uij(n2)  | ... | Uij(nn) |
				//   | -------- | -------- |-----| ------- |
				//   | Tij(sr)  |          | ... |         |
				//   | -------- | -------- |-----| ------- |
				//   | Sij(n1)  | Sij(n2)  | ... | Sij(nn) |
				//   | -------- | -------- |-----| ------- |
				//   | Dij(n1)  | Dij(n2)  | ... | Dij(nn) |
				//   | -------- | -------- |-----| ------- |
				//   | Sij(sr)  | xSij(sr) | ... |         |
				//   | -------- | -------- |-----| ------- |
				//   | Dij(sr)  |          | ... |         |

				// Exclusive element: Cast BemElement

				IMatrix mCofficients = element.getCoefficients(ccp);

				for (int i = 0; i < elementNodes; i++) {

					// cen = current element node
					ElementNode cen = element.getIncidence().get(i);
					int cenDoF = cen.getNumberOfDegreesOfFreedom();
					int [] cenEquations = getNodeEquations(cen);
					int [] cenExpEquations = getElementNodeExpEquations(cen);

					for (int j = 0; j < cenDoF; j++) {

						// -------------------------------------------------------------
						// asking node i if it is restrained in the j direction.
						// -------------------------------------------------------------
						if (cen.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(j)) {

							// >> DISPLACEMENT PRESCRIBED

							for (int k = 0; k < ccpDoF; k++) {

								// allocating displacement BIE coefficients (for internal and boundary collocation points)

								int tempRow = k;
								int tempColumn = iDoFPerElemNode * i + j;
								double coefficient = mCofficients.getElement(tempRow, tempColumn);

								if (ccp.isInternal()) {
									tempRow = ccpEquations[k] - 1;
									tempColumn = cenExpEquations[j] - 1;
									mCpp.addElement(tempRow, tempColumn, -coefficient);
								} else {
									tempRow = ccpEquations[k] - 1;
									tempColumn = cenExpEquations[j] - 1;
									mCup.addElement(tempRow, tempColumn, coefficient);
								}

							}

							for (int k = 0; k < ccpNoDIV; k++) {

								// allocating stress BIE coefficients (for internal and boundary collocation points)

								int tempRow = 3 * ccpDoF + k;
								int tempColumn = iDoFPerElemNode * i + j;
								double coefficient = mCofficients.getElement(tempRow, tempColumn);

								tempRow = ccpEquations[ccpDoF + k] - 1;
								tempColumn = cenExpEquations[j] - 1;
								mCpp.addElement(tempRow, tempColumn, -coefficient);

							}

						} else {

							// >> DISPLACEMENT NOT PRESCRIBED

							for (int k = 0; k < ccpDoF; k++) {

								// allocating displacement BIE coefficients (for internal and boundary collocation points)

								int tempRow = k;
								int tempColumn = iDoFPerElemNode * i + j;								
								double coefficient = mCofficients.getElement(tempRow, tempColumn);

								if (ccp.isInternal()) {
									tempRow = ccpEquations[k] - 1;
									tempColumn = cenEquations[j] - 1;
									mCpu.addElement(tempRow, tempColumn, -coefficient);
								} else {
									tempRow = ccpEquations[k] - 1;
									tempColumn = cenEquations[j] - 1;
									mCuu.addElement(tempRow, tempColumn, coefficient);
								}

							}

							for (int k = 0; k < ccpNoDIV; k++) {

								// allocating stress BIE coefficients (for internal and boundary collocation points)

								int tempRow = 3 * ccpDoF + k;
								int tempColumn = iDoFPerElemNode * i + j;
								double coefficient = mCofficients.getElement(tempRow, tempColumn);

								tempRow = ccpEquations[ccpDoF + k] - 1;
								tempColumn = cenEquations[j] - 1;
								mCpu.addElement(tempRow, tempColumn, -coefficient);	

							}

						}

						// -------------------------------------------------------------------------------
						// asking element node if it has tractions prescribed in direction j.
						// -------------------------------------------------------------------------------


						if (cen.getElementNodeValues(ElementNode.LIBERATIONS).getBooleanPointValue(j)) {

							// >> TRACTION PRESCRIBED

							for (int k = 0; k < ccpDoF; k++) {

								// allocating displacement BIE coefficients (for internal and boundary collocation points)

								int tempRow = ccpDoF + k;
								int tempColumn = iDoFPerElemNode * i + j;								
								double coefficient = mCofficients.getElement(tempRow, tempColumn);

								if (ccp.isInternal()) {
									tempRow = ccpEquations[k] - 1;
									tempColumn = cenExpEquations[j] - 1;
									mCpp.addElement(tempRow, tempColumn, coefficient);
								} else {
									tempRow = ccpEquations[k] - 1;
									tempColumn = cenExpEquations[j] - 1;
									mCup.addElement(tempRow, tempColumn, -coefficient);
								}

							}

							for (int k = 0; k < ccpNoDIV; k++) {

								// allocating stress BIE coefficients (for internal and boundary collocation points)

								int tempRow = 3 * ccpDoF + ccpNoDIV + k;
								int tempColumn = iDoFPerElemNode * i + j;
								double coefficient = mCofficients.getElement(tempRow, tempColumn);

								tempRow = ccpEquations[ccpDoF + k] - 1;
								tempColumn = cenExpEquations[j] - 1;
								mCpp.addElement(tempRow, tempColumn, coefficient);	

							}

						} else {

							// >> TRACTION NOT PRESCRIBED

							for (int k = 0; k < ccpDoF; k++) {

								// allocating displacement BIE coefficients (for internal and boundary collocation points)

								int tempRow = ccpDoF + k;
								int tempColumn = iDoFPerElemNode * i + j;								
								double coefficient = mCofficients.getElement(tempRow, tempColumn);

								if (ccp.isInternal()) {
									tempRow = ccpEquations[k] - 1;
									tempColumn = cenEquations[j] - 1;
									mCpu.addElement(tempRow, tempColumn, coefficient);
								} else {
									tempRow = ccpEquations[k] - 1;
									tempColumn = cenEquations[j] - 1;
									mCuu.addElement(tempRow, tempColumn, -coefficient);
								}

							}

							for (int k = 0; k < ccpNoDIV; k++) {

								// allocating stress BIE coefficients (for internal and boundary collocation points)

								int tempRow = 3 * ccpDoF + ccpNoDIV + k;
								int tempColumn = iDoFPerElemNode * i + j;
								double coefficient = mCofficients.getElement(tempRow, tempColumn);

								tempRow = ccpEquations[ccpDoF + k] - 1;
								tempColumn = cenEquations[j] - 1;
								mCpu.addElement(tempRow, tempColumn, coefficient);	

							}

						}


						// -------------------------------------------------------------
						// asking collocation node if it is restrained in the j direction.
						//(self regular displacement formulation term - for boundary nodes)
						// -------------------------------------------------------------

						if (!ccp.isInternal()) {

							if (i == 0) {
								if (ccp.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(j)) {

									for (int k = 0; k < ccpDoF; k++) {

										int tempRow = 2 * ccpDoF + k;
										int tempColumn = j;
										double coefficient = mCofficients.getElement(tempRow, tempColumn);

										double du = ccp.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(j);

										tempRow = ccpEquations[k] - 1;
										double aux = (coefficient * du);
										vEp.addElement(tempRow, aux);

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


						// -------------------------------------------------------------
						// asking nearest boundary node if it is restrained in the j direction.
						// (self regular displacement formulation term - for internal nodes)
						// -------------------------------------------------------------

						if (ccp.isInternal()) {

							if (i == 0) {

								if (nearestBoundaryNode.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(j)) {

									for (int k = 0; k < ccpDoF; k++) {

										int tempRow = 2 * ccpDoF + k;
										int tempColumn = j;
										IMatrix mtemp = new IMatrix(ccpDoF, ccpDoF);
										mtemp.scale(1.0 / bemModel.getElementsList().size());
										double coefficient = mtemp.getElement(k, tempColumn) + mCofficients.getElement(tempRow, tempColumn);

										double du = nearestBoundaryNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(j);

										tempRow = ccpEquations[k] - 1;
										double aux = (coefficient * du);
										vEu.addElement(tempRow, aux);

									}

								} else {

									for (int k = 0; k < ccpDoF; k++) {										

										int tempRow = 2 * ccpDoF + k;
										int tempColumn = j;
										IMatrix mtemp = new IMatrix(ccpDoF, ccpDoF);
										mtemp.scale(1.0 / bemModel.getElementsList().size());
										double coefficient = mtemp.getElement(k, tempColumn) + mCofficients.getElement(tempRow, tempColumn);

										tempRow = ccpEquations[k] - 1;
										tempColumn = nbnEquations[j] - 1;
										mCpu.addElement(tempRow, tempColumn, coefficient);


									}
								}							
							}
						}


						// end line of j (DoF) loop.						
					}

					// end line of i (number of element nodes) loop.
				}

				// end line of current element loop.
			}

			// end line of current collocation node loop.
		}
	}

	/** {@inheritDoc}. */

	public void init() {

		bemModel.init();
		numberEquations();		

	}

	/** {@inheritDoc} */

	public void numberEquations() {

		initEquations();

		BemNode node;
		ElementNode elmnode;
		Element element;

		int nunEqBoundaryNodes = 0;
		int nunEqInternalNodes = 0;
		int nunExpEqBoundaryElementNodes = 0;

		ListIterator<Node> nodes = bemModel.getNodesList().listIterator();
		while (nodes.hasNext()) {
			node = (BemNode) nodes.next();

			if (!node.isInternal())  {
				for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
					nunEqBoundaryNodes++;					
					node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, nunEqBoundaryNodes);
				}
				for (int i = node.getNumberOfDegreesOfFreedom(); i < node.getNumberOfDegreesOfFreedom() + bemModel.getGlobalAnalysisModel().getNumberOfDualInternalVariables(); i++) {
					nunEqInternalNodes++;
					node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, nunEqInternalNodes);
				}
			}

			if (node.isInternal()) {
				for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
					nunEqInternalNodes++;
					node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, nunEqInternalNodes);
				}
				for (int i = node.getNumberOfDegreesOfFreedom(); i < node.getNumberOfDegreesOfFreedom() + bemModel.getGlobalAnalysisModel().getNumberOfDualInternalVariables(); i++) {
					nunEqInternalNodes++;
					node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, nunEqInternalNodes);
				}

			}

		}


		ListIterator<Element> elements = bemModel.getElementsList().listIterator();
		while (elements.hasNext()) {
			element = elements.next();
			for (int i = 0; i < element.getIncidence().size(); i++) {
				elmnode = element.getIncidence().get(i);
				for (int j = 0; j < elmnode.getNumberOfDegreesOfFreedom(); j++) {
					nunExpEqBoundaryElementNodes++;					
					elmnode.getElementNodeValues(ElementNode.EQUATIONS).setPointValueAsInt(j, nunExpEqBoundaryElementNodes);
				}

			}
		}		

		IMatrix mCuu = new IMatrix(nunEqBoundaryNodes, nunEqBoundaryNodes);		
		mCuu.setZero();
		setCuu(mCuu);	

		IMatrix mCup = new IMatrix(nunEqBoundaryNodes, nunExpEqBoundaryElementNodes);		
		mCup.setZero();
		setCup(mCup);

		IMatrix mCpu = new IMatrix(nunEqInternalNodes, nunEqBoundaryNodes);		
		mCpu.setZero();
		setCpu(mCpu);	

		IMatrix mCpp = new IMatrix(nunEqInternalNodes, nunExpEqBoundaryElementNodes);		
		mCpp.setZero();
		setCpp(mCpp);

		IVector vXu = new IVector(nunEqBoundaryNodes);		
		vXu.zero();
		setXu(vXu);

		IVector vXp = new IVector(nunExpEqBoundaryElementNodes);		
		vXp.zero();
		setXp(vXp);

		IVector vNp = new IVector(nunEqBoundaryNodes);		
		vNp.zero();
		setNp(vNp);

		IVector vNu = new IVector(nunEqInternalNodes);		
		vNu.zero();
		setNu(vNu);

		IVector vEp = new IVector(nunEqBoundaryNodes);		
		vEp.zero();
		setEp(vEp);

		IVector vEu = new IVector(nunEqInternalNodes);		
		vEu.zero();
		setEu(vEu);

		this.setSizeOfXu(nunEqBoundaryNodes);
		this.setSizeOfXp(nunExpEqBoundaryElementNodes);
		this.setSizeOfInternalEqs(nunEqInternalNodes);

	}

	/** {@inheritDoc} */

	public void initEquations() {

		this.setSizeOfX(0);
		this.setSizeOfXu(0);
		this.setSizeOfXp(0);

		// Adding IntPointValues to Equations PointValues.
		// The number of point values equal DoF + DualInetrnalVariable; In order to to enlarge the matrix
		// equation system to also evaluate the stresses.
		ListIterator<Node> nodes = bemModel.getNodesList().listIterator();
		while (nodes.hasNext()) {
			IntPointValues ipv = new IntPointValues();
			Node node = nodes.next();
			for (int i = 0; i < node.getNumberOfDegreesOfFreedom() + bemModel.getGlobalAnalysisModel().getNumberOfDualInternalVariables(); i++) {
				ipv.addPointValue(0);
			}
			node.setNodeValues(Node.EQUATIONS, ipv);
		}

		// Adding IntPointValues to ElementNodes Equations PointValues.
		ListIterator<Element> elements = bemModel.getElementsList().listIterator();
		while (elements.hasNext()) {
			Element element = elements.next();
			for (int i = 0; i < element.getIncidence().size(); i++) {
				ElementNode elmnode = element.getIncidence().get(i);

				HashMap<String, Object> hash = new HashMap<String, Object>();
				IntPointValues ipv = new IntPointValues();
				for (int j = 0; j < elmnode.getNumberOfDegreesOfFreedom(); j++) {
					ipv.addPointValue(0);
				}				
				hash.put(ElementNode.EQUATIONS, ipv);
				elmnode.getElementNodeValues().put(ElementNode.EQUATIONS, ipv);

			}
		}
	}	

	/** @param n A node
	 * @return An array with n's equations numbers  */

	private int[] getNodeEquations(Node n) {

		int nDOF = n.getNumberOfDegreesOfFreedom();
		int ccpNoDIV = bemModel.getGlobalAnalysisModel().getNumberOfDualInternalVariables();
		int[] equations = new int[nDOF + ccpNoDIV];

		for (int j = 0; j < nDOF + ccpNoDIV; j++) {
			equations[j] = n.getNodeValues(Node.EQUATIONS).getIntPointValue(j);
		}

		return equations;
	}

	/** @param en An Element Node
	 * @return An array with en's expanded equations numbers  */

	private int[] getElementNodeExpEquations(ElementNode en) {

		int nDOF = en.getNumberOfDegreesOfFreedom();
		int[] expequations = new int[nDOF];

		for (int j = 0; j < nDOF; j++) {
			expequations[j] = en.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue(j);
		}

		return expequations;
	}

	/** @param n A Node
	 * @return The nearest boundary node (self-regular BIEs)  */

	private BemNode getNearestBoundaryNode(BemNode n) {

		if (!n.isInternal()) {
			return n;
		} else {		

			BemNode nearestBoundaryNode = null;
			double distance = 0;

			ListIterator<Node> nodeslist = bemModel.getNodesList().listIterator();
			while (nodeslist.hasNext()) {
				BemNode tempNode = (BemNode) nodeslist.next();
				if (!tempNode.isInternal()) {
					double tempDistance = n.getPoint().distance(tempNode.getPoint());			
					if (distance > tempDistance || distance == 0) {
						nearestBoundaryNode = tempNode;
						distance = tempDistance;
					}
				}
			}		
			return nearestBoundaryNode;
		}
	}

	/** @param nearestBoundaryNode A BemNode
	 * @return The nearest boundary node's boundary elements (stress self-regular BIE)  */

	private ArrayList<BemElement> getNearestBoundaryNodeElements(BemNode nearestBoundaryNode) {

		ArrayList<BemElement> bes = new ArrayList<BemElement>();

		ListIterator<Element> elementslist = bemModel.getElementsList().listIterator();
		while (elementslist.hasNext()) {
			BemElement element = (BemElement) elementslist.next();
			if (element.containNode(nearestBoundaryNode)) {
				bes.add(element);
			}
		}
		return bes;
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

		BemNode node;
		ListIterator<Node> nodes = bemModel.getNodesList().listIterator();
		while (nodes.hasNext()) {
			node = (BemNode) nodes.next();
			int iNoDoF	= node.getNumberOfDegreesOfFreedom();
			int iNoDIV = bemModel.getGlobalAnalysisModel().getNumberOfDualInternalVariables();

			for (int i = 0; i < iNoDoF; i++) {

				if (!node.isInternal()) {				
					node.getNodeValues(Node.STATE_VARIABLE).setPointValueAsDouble(i, vXu.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1));
				} else {
					node.getNodeValues(Node.STATE_VARIABLE).setPointValueAsDouble(i, vNu.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1));					
				}

			}


			DoublePointValues dpvDualInternalVariables = new DoublePointValues();			

			for (int j = 0; j < iNoDIV; j++) {
				dpvDualInternalVariables.addPointValue(vNu.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(iNoDoF + j) - 1));
			}
			node.setNodeValues("DUAL_INTERNAL_VARIABLE", dpvDualInternalVariables);			
		}

		this.bemModel.update();		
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
