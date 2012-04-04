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

import br.ufmg.dees.insane.analysisModel.BemAnalysisModel;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.model.bemModel.element.BemCell;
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

/** A class representing an assembler BemModel equation Ax" + Bx' + Cx = R - F.
 * @author Filipe Emanuel, Tatiana Ribeiro, Roque Pitangueira
 * @since June 2011
 */

public class BemAssembler implements Assembler {

	/**The BemModel of this Assembler.*/
	private BemModel bemModel;	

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

	/** TEMPORARY - Holds the equations numbers of vXu.	
	 * */
	private IVector vXuEquations;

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
	 * variable boundary integral equation. Currently holds nothing.
	 * */
	private IVector vEu;

	/** Represents the vector Np in the smaller equation: CuuXu + CupXp = Np + Ep, derived from the state
	 * variable boundary integral equation. Currently holds nothing.
	 * */
	private IVector vNp;

	/** Represents the vector Nu in the smaller equation: CpuXu + CppXp = Nu + Eu, derived from the state
	 * variable boundary integral equation. Holds the evaluated displacements at internal nodes.
	 * */
	private IVector vNu;
	
	/** The number of EqBoundaryDoF. */
	private int iSizeEqBoundaryDoF = 0;

	/** The number of EqInternalDoF. */
	private int iSizeEqInternalDoF = 0;

	/** The number of ExpEqBoundaryElementNodesDoF. */
	private int iSizeExpEqBoundaryElementNodesDoF = 0;

	/** The number of BoundaryAndInternalDIV. */
	private int iSizeBoundaryAndInternalDIV = 0;	

	/** 
	 * The size of the vector Xu 
	 * It is the same of the number of unknown degrees of freedom of the BemModel.
	 */
	private int sizeOfXu;

	/** 
	 * The size of the vector Xp
	 * It is the same of the number of prescribed degrees of freedom of the BemModel.
	 */
	private int sizeOfXp;

	/** 
	 * The size of the vector X 
	 * It is the same of the number of total degrees of freedom of the BemModel.
	 */
	private int sizeOfX;


	/** Indicates if the equation system is singular or not.*/
	private boolean isSingular = false;

	// throw new UnsupportedOperationException("Operation not supported");

	/** {@inheritDoc} */

	public Model getModel() {
		return this.bemModel;
	}

	/** {@inheritDoc} */

	public void setModel(Model a) {
		this.bemModel = (BemModel) a;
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
	
	/** @return The matrix iSizeEqBoundaryDoF.*/
	public int getiSizeEqBoundaryDoF() {
		return iSizeEqBoundaryDoF;
	}

	/** @param iSizeEqBoundaryDoF The number of equations.*/
	public void setiSizeEqBoundaryDoF(int iSizeEqBoundaryDoF) {
		this.iSizeEqBoundaryDoF = iSizeEqBoundaryDoF;
	}

	/** @return The matrix iSizeEqInternalDoF.*/
	public int getiSizeEqInternalDoF() {
		return iSizeEqInternalDoF;
	}

	/** @param iSizeEqInternalDoF The number of equations.*/
	public void setiSizeEqInternalDoF(int iSizeEqInternalDoF) {
		this.iSizeEqInternalDoF = iSizeEqInternalDoF;
	}

	/** @return The matrix iSizeExpEqBoundaryElementNodesDoF.*/
	public int getiSizeExpEqBoundaryElementNodesDoF() {
		return iSizeExpEqBoundaryElementNodesDoF;
	}

	/** @param iSizeExpEqBoundaryElementNodesDoF The number of equations.*/
	public void setiSizeExpEqBoundaryElementNodesDoF(int iSizeExpEqBoundaryElementNodesDoF) {
		this.iSizeExpEqBoundaryElementNodesDoF = iSizeExpEqBoundaryElementNodesDoF;
	}
	
	/** @return The matrix iSizeBoundaryAndInternalDIV.*/
	public int getiSizeBoundaryAndInternalDIV() {
		return iSizeBoundaryAndInternalDIV;
	}

	/** @param iSizeBoundaryAndInternalDIV The number of equations.*/
	public void setiSizeBoundaryAndInternalDIV(int iSizeBoundaryAndInternalDIV) {
		this.iSizeBoundaryAndInternalDIV = iSizeBoundaryAndInternalDIV;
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

	public IVector getvXuEquations() {
		return vXuEquations;
	}

	/** {@inheritDoc} */

	public void setvXuEquations(IVector vXuEquations) {
		this.vXuEquations = vXuEquations;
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

	/** This method sets up the assembler Nu vector and also sets up:
	 - the calculated internal displacements values in the correspondent internal NODE'S map with the key "STATE VARIABLE".
	 @param vNu The vector vNu. 
	 */

	public void setNu(IVector vNu) {

		BemNode node;

		ListIterator<Node> nodes = bemModel.getNodesList().listIterator();
		while (nodes.hasNext()) {
			node = (BemNode) nodes.next();

			if (node.isInternal()) {

				for (int j = 0; j < node.getNumberOfDegreesOfFreedom(); j++) {

					int tempRow = node.getNodeValues(Node.EQUATIONS).getIntPointValue(j) - 1;
					double du = vNu.getElement(tempRow);
					node.getNodeValues(ElementNode.STATE_VARIABLE).setPointValueAsDouble(j, du);

				}
			}
		}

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
	//temporary method.
	public void zeroXu(IVector vXu) {
		this.vXu = vXu;
	}

	/** This method sets up the assembler Xu vector and also sets up:
		 - the calculated displacements values in the correspondent NODE'S map with the key "STATE VARIABLE".
		 - the calculated tractions values in the correspondent ELEMENTNODE'S map with the key "DUAL VARIABLE".
		 OBS. this procedure is done for the model prescribed values in the sister method setXp(),
		 before the solving of the system.
		 @param vXu The vector vXu. 
	 */

	public void setXu(IVector vXu) {	

		Node node;
		ElementNode elmnode;
		Element element;

		ListIterator<Element> elements = bemModel.getElementsList().listIterator();
		while (elements.hasNext()) {

			element = elements.next();

			if (element instanceof BemElement) {

				for (int i = 0; i < element.getIncidence().size(); i++) {

					elmnode = element.getIncidence().get(i);
					node = elmnode.getNode();

					for (int j = 0; j < node.getNumberOfDegreesOfFreedom(); j++) {

						if (node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(j)) {

							if (!elmnode.getElementNodeValues(ElementNode.LIBERATIONS).getBooleanPointValue(j)) {

								int tempRow = node.getNodeValues(Node.EQUATIONS).getIntPointValue(j) - 1;
								double dt = vXu.getElement(tempRow);
								elmnode.getElementNodeValues(ElementNode.DUAL_VARIABLE).setPointValueAsDouble(j, dt);
							}


						} else {

							int tempRow = node.getNodeValues(Node.EQUATIONS).getIntPointValue(j) - 1;
							double du = vXu.getElement(tempRow);
							node.getNodeValues(ElementNode.STATE_VARIABLE).setPointValueAsDouble(j, du);

						}
					}
				}
			}
		}

		this.vXu = vXu;

		// COMPLETELY TEMPORARY!!
		if (bemModel.getGlobalAnalysisModel().getNumberOfDualInternalVariables() == 3) {
			this.evaluateDisplacementsInternalPoints();
			this.evaluateStressStates();
			this.evaluateStrainStates();
			this.evaluateEquivalentNodalForces();
		}


	}

	/** Evaluate the equivalent nodal forces at all nodes. */
	public void evaluateEquivalentNodalForces() {
		
		System.out.println("\n\n---------------");
		System.out.println("Evaluating ENF.");
		System.out.println("---------------\n");

		ListIterator<Element> elementslist = bemModel.getElementsList().listIterator();
		while (elementslist.hasNext()) {
			Element element = elementslist.next();
			int iNodesPerElem = element.getIncidence().size();
			
			System.out.print(element.getLabel() + " ");

			//boundary (traction) contribution:
			if (element instanceof BemElement) {
				BemElement bemElement = (BemElement) element;	
				
				IMatrix mENFij = bemElement.evaluateENFMatrix();

				for (int i = 0; i < iNodesPerElem; i++) {
					BemNode node = (BemNode) bemElement.getIncidence().get(i).getNode();
					int iDoF = node.getNumberOfDegreesOfFreedom();
					IVector vEquivalentNodalForces = (IVector) node.getDgn().getRepresentation().getPreviousVariables("EQUIVALENTNODALFORCES");

					for (int j = 0; j < iNodesPerElem; j++) {						
						for (int h = 0; h < iDoF; h++) {

							int tempRow = iDoF * i + h;
							int tempCol = iDoF * j + h;							
							double dENF = mENFij.getElement(tempRow, tempCol);
							double dt = bemElement.getIncidence().get(j).getElementNodeValues(ElementNode.DUAL_VARIABLE).getDoublePointValue(h);						

							vEquivalentNodalForces.addElement(h, dENF * dt);

						}
					}
				}
			}			

			//domain (stress) contribution:
			if (element instanceof BemCell) {
				BemCell bemCell = (BemCell) element;
				
				IMatrix mENFij = bemCell.evaluateENFMatrix();
				
				BemAnalysisModel analysisModel = (BemAnalysisModel) bemCell.getAnalysisModel();
				
				for (int i = 0; i < iNodesPerElem; i++) {
					BemNode node = (BemNode) bemCell.getIncidence().get(i).getNode();
					int iDoF = node.getNumberOfDegreesOfFreedom();
					int iDIV = analysisModel.getNumberOfDualInternalVariables();
					IVector vEquivalentNodalForces = (IVector) node.getDgn().getRepresentation().getPreviousVariables("EQUIVALENTNODALFORCES");

					for (int j = 0; j < iNodesPerElem; j++) {

						IVector residualDualInternalVariables = (IVector) ((BemNode) bemCell.getIncidence().get(j).getNode()).getDgn().getRepresentation().getPreviousVariables("RESIDUALSTRESSES");

						double dENF = 0.0;
						double dS = 0.0;

						//specific for 2D elasticity!
						dENF = mENFij.getElement(iDoF * i + 0, iDIV * j + 0);
						dS = residualDualInternalVariables.getElement(0);						
						vEquivalentNodalForces.addElement(0, dENF * dS);

						dENF = mENFij.getElement(iDoF * i + 0, iDIV * j + 2);
						dS = residualDualInternalVariables.getElement(2);						
						vEquivalentNodalForces.addElement(0, dENF * dS);

						dENF = mENFij.getElement(iDoF * i + 1, iDIV * j + 1);
						dS = residualDualInternalVariables.getElement(1);						
						vEquivalentNodalForces.addElement(1, dENF * dS);

						dENF = mENFij.getElement(iDoF * i + 1, iDIV * j + 2);
						dS = residualDualInternalVariables.getElement(2);						
						vEquivalentNodalForces.addElement(1, dENF * dS);						
					}
				}

			}			

		}	
	}

	/** Evaluate the stresses at all nodes. */
	public void evaluateDisplacementsInternalPoints() {
		
		System.out.println("\n-------------------------------------------");
		System.out.println("Evaluating displacements for internal nodes");
		System.out.println("-------------------------------------------\n");

		ListIterator<Node> nodeslist = bemModel.getNodesList().listIterator();
		while (nodeslist.hasNext()) {

			// ccp = current collocation point
			BemNode ccp = (BemNode) nodeslist.next();

			if (ccp.isInternal()) {
				
				System.out.print(ccp.getLabel() + " ");

				int iDoF = ccp.getNumberOfDegreesOfFreedom();
				int iDIV = bemModel.getGlobalAnalysisModel().getNumberOfDualInternalVariables();					

				@SuppressWarnings("unchecked")
				HashMap<String, HashMap<String, IMatrix>> nodalMapOfCofficients = (HashMap<String, HashMap<String, IMatrix>>) ccp.getDgn().getRepresentation().getPreviousVariables("COEFFICIENTS");

				ArrayList<Double> vInternalDisplacements = ccp.getNodeValues(ElementNode.STATE_VARIABLE).getDoublePointValue();

				BemNode nearestBoundaryNode = getNearestBoundaryNode(ccp);			

				//----------------------------------------------------------------------------------
				//----------------------------------------------------------------------------------
				// CLASSIC AND SELF-REG FORMULATION TERMS
				//----------------------------------------------------------------------------------
				//----------------------------------------------------------------------------------

				IVector classic = new IVector(iDoF);
				IVector selfreg = new IVector(iDoF);

				for (int i = 0; i < iDoF; i++) {

					selfreg.addElement(i, nearestBoundaryNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i));

					ListIterator<Element> elementslist = bemModel.getElementsList().listIterator();
					while (elementslist.hasNext()) {
						Element element = elementslist.next();

						if (element instanceof BemElement) {
							BemElement bemElement = (BemElement) element;							
							int elementNodes = bemElement.getIncidence().size();

							// integration matrices
							String eLabel = bemElement.getLabel();
							IMatrix mTij = nodalMapOfCofficients.get(eLabel).get("mTij");
							IMatrix mUij = nodalMapOfCofficients.get(eLabel).get("mUij");							
							IMatrix mTijSR = nodalMapOfCofficients.get(eLabel).get("mTijSR");

							// EVALUATION OF + Uk(P) TikSR(p,Q) INTEGRAL TERM
							for (int k = 0; k < iDoF; k++) {
								double dTikSR = mTijSR.getElement(i, k);																					
								double duPk = nearestBoundaryNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k);
								selfreg.addElement(i, duPk * dTikSR);
							}

							// EVALUATION OF - Uk(Q) Tik(p,Q) + Tk(Q) Uik(p,Q) INTEGRAL TERMS
							for (int j = 0; j < elementNodes; j++) {
								ElementNode cen = bemElement.getIncidence().get(j);
								int cenDoF = cen.getNumberOfDegreesOfFreedom();
								for (int k = 0; k < cenDoF; k++) {
									double du =  cen.getNode().getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k);
									double dTik = mTij.getElement(i, (cenDoF * j) + k);
									double dt =  cen.getElementNodeValues(ElementNode.DUAL_VARIABLE).getDoublePointValue(k);
									double dUik = mUij.getElement(i, (cenDoF * j) + k);
									classic.addElement(i, -du * dTik + dt * dUik);
								}
							}							
						}


						if (element instanceof BemCell) {
							BemCell bemCell = (BemCell) element;							
							int nCellNodes = bemCell.getIncidence().size();

							// integration matrix
							String cLabel = bemCell.getLabel();
							IMatrix mEijk = nodalMapOfCofficients.get(cLabel).get("mEijk");						

							// EVALUATION OF + Sojk(Q) Eijk(p,Q) INTEGRAL TERM
							for (int j = 0; j < nCellNodes; j++) {
								ElementNode ccn = bemCell.getIncidence().get(j);
								IVector ccnNodalResidualDualInternalVariables = (IVector) ((BemNode) ccn.getNode()).getDgn().getRepresentation().getPreviousVariables("RESIDUALSTRESSES");
								for (int k = 0; k < iDIV; k++) {
									double ds = ccnNodalResidualDualInternalVariables.getElement(k);
									double dEijk = mEijk.getElement(i, (iDIV * j) + k);
									classic.addElement(i, ds * dEijk);
								}
							}
						}


					}					

					vInternalDisplacements.set(i, vInternalDisplacements.get(i) + classic.getElement(i));
					vInternalDisplacements.set(i, vInternalDisplacements.get(i) + selfreg.getElement(i));

				}
			}
		}
	}


	/** Evaluate the stresses at all nodes. */
	public void evaluateStressStates() {
		
		System.out.println("\n\n-------------------------------");
		System.out.println("Evaluating stress for all nodes");
		System.out.println("-------------------------------\n");

		ListIterator<Node> nodeslist = bemModel.getNodesList().listIterator();
		while (nodeslist.hasNext()) {

			// ccp = current collocation point
			BemNode ccp = (BemNode) nodeslist.next();
			int iDoF = ccp.getNumberOfDegreesOfFreedom();
			int iDIV = bemModel.getGlobalAnalysisModel().getNumberOfDualInternalVariables();
			
			System.out.print(ccp.getLabel() + " ");

			@SuppressWarnings("unchecked")
			HashMap<String, HashMap<String, IMatrix>> nodalMapOfCofficients = (HashMap<String, HashMap<String, IMatrix>>) ccp.getDgn().getRepresentation().getPreviousVariables("COEFFICIENTS");
			IVector vDualInternalVariables = new IVector(iDIV);

			// -----------------------------------------
			// self-regular and stress recovery BIEs needed information
			// -----------------------------------------

			BemNode nearestBoundaryNode = getNearestBoundaryNode(ccp);
			ArrayList<BemElement> nbnElements = getBoundaryNodeElements(nearestBoundaryNode);

			HashMap<String, IVector> boundaryNormal = new HashMap<String, IVector>();
			IVector vNormal = new IVector(2);
			HashMap<String, IMatrix> nodalDisplacementGradient = new HashMap<String, IMatrix>();
			IMatrix mUkm = new IMatrix(iDoF, iDoF);			
			mUkm.setZero();			

			for (int i = 0; i < nbnElements.size(); i++) {

				BemElement be = nbnElements.get(i);
				String eLabel = be.getLabel();

				boundaryNormal.put(eLabel, be.getNodeNormal(nearestBoundaryNode));				
				vNormal.add(boundaryNormal.get(eLabel));

				nodalDisplacementGradient.put(eLabel, getDisplacementGradient(nearestBoundaryNode, be));
				mUkm.add(nodalDisplacementGradient.get(eLabel));

			}

			vNormal.scale(1.0 / vNormal.norm());			
			boundaryNormal.put("AVERAGE", vNormal);
			mUkm.scale(1.0 / nbnElements.size());
			nodalDisplacementGradient.put("AVERAGE", mUkm);

			//-----------------------------------------------------------------------------------
			// ----------------------------------------------------------------------------------
			// STRESS RECOVERY FORMULATION TERMS
			// ----------------------------------------------------------------------------------
			//-----------------------------------------------------------------------------------

			IVector recovered  = new IVector(iDIV);

			// auxiliary material constants (find a better place to put - now elasticity specific)
			Degeneration degeneration = nbnElements.get(0).getDegenerations().listIterator().next();
			HashMap<String, Double> matValues = degeneration.getMaterial().getMaterialValues();
			double dE = matValues.get("ELASTICITY");
			double dNu = matValues.get("POISSON");
			double dG	= dE / (2.0 * (1.0 + dNu));	
			double dmc = (2.0 * dG * dNu) / (1.0 - 2.0 * dNu);
			double dc1 = 1 / (1 - dNu);

			// still specific for 2D - YET TO FIND BETTER PLACE!			
			recovered.setElement(0, 2.0 * dG * mUkm.getElement(0, 0) + dmc * (mUkm.getElement(0, 0) + mUkm.getElement(1, 1)));
			recovered.setElement(1, 2.0 * dG * mUkm.getElement(1, 1) + dmc * (mUkm.getElement(0, 0) + mUkm.getElement(1, 1)));
			recovered.setElement(2, dG * (mUkm.getElement(0, 1) + mUkm.getElement(1, 0)));

			IVector nodalResidualDualInternalVariables = (IVector) nearestBoundaryNode.getDgn().getRepresentation().getPreviousVariables("RESIDUALSTRESSES");

			// RecoveredStress due to residual stress -- code still specific for 2D -- YET TO FIND BETTER PLACE!
			for (int i = 0; i < nbnElements.size(); i++) {

				BemElement be = nbnElements.get(i);
				String eLabel = be.getLabel();
				double nbn = nbnElements.size();
				//double nbn = 1.0;					

				double n0 = boundaryNormal.get(eLabel).getElement(0);
				double n1 = boundaryNormal.get(eLabel).getElement(1);

				double res0 = nodalResidualDualInternalVariables.getElement(0);
				double res1 = nodalResidualDualInternalVariables.getElement(1);
				double res2 = nodalResidualDualInternalVariables.getElement(2);

				double vCTerm0 = -n1 * n1 * (1 - dc1 * n0 * n0);
				double vCTerm1 = -n1 * n1 * (1 - dc1 * n1 * n1);
				double vCTerm2 = -n1 * n1 * (-dc1 * n0 * n1);

				recovered.addElement(0, (vCTerm0 * res0 + vCTerm1 * res1 + 2.0 * vCTerm2 * res2) / nbn);				

				double vCTerm3 = -n0 * n0 * (1 - dc1 * n0 * n0);
				double vCTerm4 = -n0 * n0 * (1 - dc1 * n1 * n1);
				double vCTerm5 = -n0 * n0 * (-dc1 * n0 * n1);

				recovered.addElement(1, (vCTerm3 * res0 + vCTerm4 * res1 + 2.0 * vCTerm5 * res2) / nbn);

				double vCTerm6 = n0 * n1 * (1 - dc1 * n0 * n0);
				double vCTerm7 = n0 * n1 * (1 - dc1 * n1 * n1);
				double vCTerm8 = n0 * n1 * (-dc1 * n0 * n1);

				recovered.addElement(2, (vCTerm6 * res0 + vCTerm7 * res1 + 2.0 * vCTerm8 * res2) / nbn);

			}

			IVector classic = new IVector(iDIV);
			IVector selfreg = new IVector(iDIV);

			for (int i = 0; i < iDIV; i++) {

				ListIterator<Element> elementslist = bemModel.getElementsList().listIterator();
				while (elementslist.hasNext()) {
					Element element = elementslist.next();

					if (element instanceof BemElement) {
						BemElement bemElement = (BemElement) element;
						String eLabel = bemElement.getLabel();
						int elementNodes = bemElement.getIncidence().size();
						
						// integration matrices
						IMatrix mSij = nodalMapOfCofficients.get(eLabel).get("mSij");
						IMatrix mDij = nodalMapOfCofficients.get(eLabel).get("mDij");
						IMatrix mxSijSR = nodalMapOfCofficients.get(eLabel).get("mxSijSR");
						IMatrix mnDijSR = nodalMapOfCofficients.get(eLabel).get("mnDijSR");
						IMatrix mSikSR = nodalMapOfCofficients.get(eLabel).get("mSijSR");						

						//----------------------------------------------------------------------------------
						//----------------------------------------------------------------------------------
						// CLASSIC FORMULATION TERMS - BOUNDARY
						//----------------------------------------------------------------------------------
						//----------------------------------------------------------------------------------

						// EVALUATION OF - Uk(Q) Sik(p,Q) + Tk(Q) Dik(p,Q) INTEGRAL TERMS
						for (int j = 0; j < elementNodes; j++) {

							// cen = current element node
							ElementNode cen = bemElement.getIncidence().get(j);
							int cenDoF = cen.getNumberOfDegreesOfFreedom();						

							for (int k = 0; k < cenDoF; k++) {

								double du =  cen.getNode().getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k);
								double dSik = mSij.getElement(i, (cenDoF * j) + k);
								double dt =  cen.getElementNodeValues(ElementNode.DUAL_VARIABLE).getDoublePointValue(k);
								double dDik = mDij.getElement(i, (cenDoF * j) + k);
								classic.addElement(i, -du * dSik + dt * dDik);

							}
						}

						//----------------------------------------------------------------------------------
						//----------------------------------------------------------------------------------
						// SELF-REGULAR FORMULATION TERMS
						//----------------------------------------------------------------------------------
						//----------------------------------------------------------------------------------

						boolean currentElement = false;
						for (int j = 0; j < nbnElements.size(); j++) {
							BemElement be = nbnElements.get(j);
							if (be.getLabel().equals(eLabel)) {
								mUkm = nodalDisplacementGradient.get(eLabel);
								currentElement = true;							
							} else {
								if (!currentElement) {
									mUkm = nodalDisplacementGradient.get("AVERAGE");
								}
							}
						}

						for (int k = 0; k < iDoF; k++) {				

							double dSikSR = mSikSR.getElement(i, k);

							// EVALUATION OF + Uk(P) SikSR(p,Q) INTEGRAL TERM													
							double duPk = nearestBoundaryNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k);
							selfreg.addElement(i, duPk * dSikSR);

							// EVALUATION OF - Uk,m(P) Xm(P) SikSR(p,Q) INTEGRAL TERM
							for (int m = 0; m < iDoF; m++) {
								double dukm = mUkm.getElement(k, m);
								double dxPm = nearestBoundaryNode.getPoint().getCoords()[m];						
								selfreg.addElement(i, -dukm * dxPm * dSikSR);
							}

							// EVALUATION OF + Uk,m(P) Xm(Q) SikSR(p,Q) INTEGRAL TERM
							for (int m = 0; m < iDoF; m++) {
								double dukm = mUkm.getElement(k, m);
								double dxSijSR = mxSijSR.getElement(i, 2 * m + k);
								selfreg.addElement(i, dukm * dxSijSR);
							}

							// EVALUATION OF - G (Um,k(P) + Uk,m(P)) Nm(Q) DikSR(p,Q) INTEGRAL TERMS
							// EVALUATION OF - dmc Ul,l(P) Dmk Nm(Q) DikSR(p,Q) INTEGRAL TERMS
							for (int m = 0; m < iDoF; m++) {
								double dumk = mUkm.getElement(m, k);
								double dukm = mUkm.getElement(k, m);
								double dnDijSR = mnDijSR.getElement(i, 2 * m + k);
								selfreg.addElement(i, -dG * (dumk + dukm) * dnDijSR);								
								if (m == k) { 
									for (int l = 0; l < iDoF; l++) {									
										double dull =  mUkm.getElement(l, l);
										selfreg.addElement(i, -dmc * dull * dnDijSR);									
									}
								}								
							}
							
						}
					}
					

					if (element instanceof BemCell) {
						BemCell bemCell = (BemCell) element;
						int nCellNodes = bemCell.getIncidence().size();						
						
						// integration matrix
						String cLabel = bemCell.getLabel();
						IMatrix mWijkl = nodalMapOfCofficients.get(cLabel).get("mWijkl");	

						//----------------------------------------------------------------------------------
						// CLASSIC FORMULATION TERMS - DOMAIN
						//----------------------------------------------------------------------------------

						for (int j = 0; j < nCellNodes; j++) {
							// ccn = current cell node
							ElementNode ccn = bemCell.getIncidence().get(j);
							IVector ccnNodalResidualDualInternalVariables = (IVector) ((BemNode) ccn.getNode()).getDgn().getRepresentation().getPreviousVariables("RESIDUALSTRESSES");
							for (int k = 0; k < iDIV; k++) {
								double ds = ccnNodalResidualDualInternalVariables.getElement(k);
								double dWijkl = mWijkl.getElement(i, (iDIV * j) + k);
								classic.addElement(i, ds * dWijkl);
							}
						}
					}
				}	

				IMatrix mFijkl = (IMatrix) ccp.getDgn().getRepresentation().getPreviousVariables("mFijkl");
				for (int k = 0; k < iDIV; k++) {
					double ds = ((IVector) ccp.getDgn().getRepresentation().getPreviousVariables("RESIDUALSTRESSES")).getElement(k);					
					double dFijkl = mFijkl.getElement(i, k);
					classic.addElement(i, ds * dFijkl);
				}
			}

			//if (!ccp.isInternal()) { vDualInternalVariables.add(recovered); }
			//if (ccp.isInternal()) { vDualInternalVariables.add(classic); }

			vDualInternalVariables.add(recovered);
			vDualInternalVariables.add(classic);			
			vDualInternalVariables.add(selfreg);
			
			ccp.getDgn().getRepresentation().setPreviousVariables("STRESSES", vDualInternalVariables);

		}
	}





	/** Evaluate the strains at all nodes. */
	public void evaluateStrainStates() {
		
		System.out.println("\n\n-------------------------------");
		System.out.println("Evaluating strain for all nodes");
		System.out.println("-------------------------------\n");

		ListIterator<Node> nodeslist = bemModel.getNodesList().listIterator();
		while (nodeslist.hasNext()) {

			// ccp = current collocation point
			BemNode ccp = (BemNode) nodeslist.next();
			int iDoF = ccp.getNumberOfDegreesOfFreedom();
			int iDIV = bemModel.getGlobalAnalysisModel().getNumberOfDualInternalVariables();
			
			System.out.print(ccp.getLabel() + " ");

			@SuppressWarnings("unchecked")
			HashMap<String, HashMap<String, IMatrix>> nodalMapOfCofficients = (HashMap<String, HashMap<String, IMatrix>>) ccp.getDgn().getRepresentation().getPreviousVariables("COEFFICIENTS");
			IVector vStateInternalVariables = new  IVector(iDIV); 

			// -----------------------------------------
			// self-regular and strain recovery BIEs needed information
			// -----------------------------------------

			BemNode nearestBoundaryNode = getNearestBoundaryNode(ccp);
			ArrayList<BemElement> nbnElements = getBoundaryNodeElements(nearestBoundaryNode);

			HashMap<String, IVector> boundaryNormal = new HashMap<String, IVector>();
			IVector vNormal = new IVector(2);
			HashMap<String, IMatrix> nodalDisplacementGradient = new HashMap<String, IMatrix>();
			IMatrix mUkm = new IMatrix(iDoF, iDoF);			
			mUkm.setZero();			

			for (int i = 0; i < nbnElements.size(); i++) {

				BemElement be = nbnElements.get(i);
				String eLabel = be.getLabel();

				boundaryNormal.put(eLabel, be.getNodeNormal(nearestBoundaryNode));				
				vNormal.add(boundaryNormal.get(eLabel));

				nodalDisplacementGradient.put(eLabel, getDisplacementGradient(nearestBoundaryNode, be));
				mUkm.add(nodalDisplacementGradient.get(eLabel));

			}

			vNormal.scale(1.0 / vNormal.norm());			
			boundaryNormal.put("AVERAGE", vNormal);
			mUkm.scale(1.0 / nbnElements.size());
			nodalDisplacementGradient.put("AVERAGE", mUkm);

			//-----------------------------------------------------------------------------------
			// ----------------------------------------------------------------------------------
			// STRAIN RECOVERY FORMULATION TERMS
			// ----------------------------------------------------------------------------------
			//-----------------------------------------------------------------------------------

			IVector recovered  = new IVector(iDIV);

			// auxiliary material constants (find a better place to put - now elasticity specific)
			Degeneration degeneration = nbnElements.get(0).getDegenerations().listIterator().next();
			HashMap<String, Double> matValues = degeneration.getMaterial().getMaterialValues();
			double dE = matValues.get("ELASTICITY");
			double dNu = matValues.get("POISSON");
			double dG	= dE / (2.0 * (1.0 + dNu));	
			double dmc = (2.0 * dG * dNu) / (1.0 - 2.0 * dNu);
			double c1 = (1.0 + dNu) / dE;
			double c2 = 1.0 / (1.0 - dNu);

			// still specific for 2D - YET TO FIND BETTER PLACE!			
			recovered.setElement(0, mUkm.getElement(0, 0));
			recovered.setElement(1, mUkm.getElement(1, 1));
			recovered.setElement(2, 0.5 * (mUkm.getElement(0, 1) + mUkm.getElement(1, 0)));

			IVector nodalResidualDualInternalVariables = (IVector) nearestBoundaryNode.getDgn().getRepresentation().getPreviousVariables("RESIDUALSTRESSES");

			// RecoveredStrain due to residual stress -- code still specific for 2D PLANE STRAIN-- YET TO FIND BETTER PLACE!
			for (int i = 0; i < nbnElements.size(); i++) {

				BemElement be = nbnElements.get(i);
				String eLabel = be.getLabel();
				double nbn = nbnElements.size();
				//double nbn = 1.0;					

				double n0 = boundaryNormal.get(eLabel).getElement(0);
				double n1 = boundaryNormal.get(eLabel).getElement(1);
				//double n0 = boundaryNormal.get("AVERAGE").getElement(0);
				//double n1 = boundaryNormal.get("AVERAGE").getElement(1);

				double res0 = nodalResidualDualInternalVariables.getElement(0);
				double res1 = nodalResidualDualInternalVariables.getElement(1);
				double res2 = nodalResidualDualInternalVariables.getElement(2);

				double vCTerm0 = c1 * (dNu - n1 * n1) * (1 - c2 * n0 * n0);
				double vCTerm1 = c1 * (dNu - n1 * n1) * (1 - c2 * n1 * n1);
				double vCTerm2 = 2.0 * c1 * (dNu - n1 * n1) * (-c2 * n0 * n1);

				recovered.addElement(0, (vCTerm0 * res0 + vCTerm1 * res1 + vCTerm2 * res2) / nbn);				

				double vCTerm3 = c1 * (dNu - n0 * n0) * (1 - c2 * n0 * n0);
				double vCTerm4 = c1 * (dNu - n0 * n0) * (1 - c2 * n1 * n1);
				double vCTerm5 = 2.0 * c1 * (dNu - n0 * n0) * (-c2 * n0 * n1);

				recovered.addElement(1, (vCTerm3 * res0 + vCTerm4 * res1 + vCTerm5 * res2) / nbn);

				double vCTerm6 = c1 * n0 * n1 * (1 - c2 * n0 * n0);
				double vCTerm7 = c1 * n0 * n1 * (1 - c2 * n1 * n1);
				double vCTerm8 = -2.0 * c1 * n0 * n1 * c2 * n0 * n1;

				recovered.addElement(2, (vCTerm6 * res0 + vCTerm7 * res1 + vCTerm8 * res2) / nbn);

			}

			IVector classic = new IVector(iDIV);
			IVector selfreg = new IVector(iDIV);

			for (int i = 0; i < iDIV; i++) {

				ListIterator<Element> elementslist = bemModel.getElementsList().listIterator();
				while (elementslist.hasNext()) {
					Element element = elementslist.next();

					if (element instanceof BemElement) {
						BemElement bemElement = (BemElement) element;

						String eLabel = bemElement.getLabel();
						int elementNodes = bemElement.getIncidence().size();
						
						// integration matrices
						IMatrix mSeij = nodalMapOfCofficients.get(eLabel).get("mSeij");
						IMatrix mDeij = nodalMapOfCofficients.get(eLabel).get("mDeij");
						IMatrix mxSeijSR = nodalMapOfCofficients.get(eLabel).get("mxSeijSR");
						IMatrix mnDeijSR = nodalMapOfCofficients.get(eLabel).get("mnDeijSR");
						IMatrix mSeijSR = nodalMapOfCofficients.get(eLabel).get("mSeijSR");

						//----------------------------------------------------------------------------------
						//----------------------------------------------------------------------------------
						// CLASSIC FORMULATION TERMS - BOUNDARY
						//----------------------------------------------------------------------------------
						//----------------------------------------------------------------------------------										

						// EVALUATION OF - Uk(Q) Sik(p,Q) + Tk(Q) Dik(p,Q) INTEGRAL TERMS
						for (int j = 0; j < elementNodes; j++) {

							// cen = current element node
							ElementNode cen = bemElement.getIncidence().get(j);
							int cenDoF = cen.getNumberOfDegreesOfFreedom();						

							for (int k = 0; k < cenDoF; k++) {

								double du =  cen.getNode().getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k);
								double dSeik = mSeij.getElement(i, (cenDoF * j) + k);
								double dt =  cen.getElementNodeValues(ElementNode.DUAL_VARIABLE).getDoublePointValue(k);
								double dDeik = mDeij.getElement(i, (cenDoF * j) + k);
								classic.addElement(i, -du * dSeik + dt * dDeik);

							}
						}
						
						//----------------------------------------------------------------------------------
						//----------------------------------------------------------------------------------
						// SELF-REGULAR FORMULATION TERMS
						//----------------------------------------------------------------------------------
						//----------------------------------------------------------------------------------

						boolean currentElement = false;
						for (int j = 0; j < nbnElements.size(); j++) {
							BemElement be = nbnElements.get(j);
							if (be.getLabel().equals(eLabel)) {
								mUkm = nodalDisplacementGradient.get(eLabel);
								currentElement = true;							
							} else {
								if (!currentElement) {
									mUkm = nodalDisplacementGradient.get("AVERAGE");
								}
							}
						}

						for (int k = 0; k < iDoF; k++) {					

							double dSeikSR = mSeijSR.getElement(i, k);

							// EVALUATION OF + Uk(P) SikSR(p,Q) INTEGRAL TERM													
							double duPk = nearestBoundaryNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k);
							selfreg.addElement(i, duPk * dSeikSR);

							// EVALUATION OF - Uk,m(P) Xm(P) SikSR(p,Q) INTEGRAL TERM
							for (int m = 0; m < iDoF; m++) {
								double dukm = mUkm.getElement(k, m);
								double dxPm = nearestBoundaryNode.getPoint().getCoords()[m];						
								selfreg.addElement(i, -dukm * dxPm * dSeikSR);
							}

							// EVALUATION OF + Uk,m(P) Xm(Q) SikSR(p,Q) INTEGRAL TERM
							for (int m = 0; m < iDoF; m++) {
								double dukm = mUkm.getElement(k, m);
								double dxSeijSR = mxSeijSR.getElement(i, 2 * m + k);
								selfreg.addElement(i, dukm * dxSeijSR);
							}

							// EVALUATION OF - dmc Ul,l(P) Dmk Nm(Q) DikSR(p,Q) INTEGRAL TERMS
							for (int m = 0; m < iDoF; m++) {
								if (m == k) { 
									for (int l = 0; l < iDoF; l++) {									
										double dull =  mUkm.getElement(l, l);
										double dnDeijSR = mnDeijSR.getElement(i, 2 * m + k);
										selfreg.addElement(i, -dmc * dull * dnDeijSR);									
									}
								}
							}

							// EVALUATION OF - G (Um,k(P) + Uk,m(P)) Nm(Q) DikSR(p,Q) INTEGRAL TERMS
							for (int m = 0; m < iDoF; m++) {
								double dumk = mUkm.getElement(m, k);
								double dukm = mUkm.getElement(k, m);
								double dnDeijSR = mnDeijSR.getElement(i, 2 * m + k);
								selfreg.addElement(i, -dG * (dumk + dukm) * dnDeijSR);
							}
						}						
					}
					
					

					if (element instanceof BemCell) {
						BemCell bemCell = (BemCell) element;						
						int nCellNodes = bemCell.getIncidence().size();
						
						// integration matrix
						String cLabel = bemCell.getLabel();
						IMatrix mWeijkl = nodalMapOfCofficients.get(cLabel).get("mWeijkl");

						//----------------------------------------------------------------------------------
						//----------------------------------------------------------------------------------
						// CLASSIC FORMULATION TERMS - DOMAIN
						//----------------------------------------------------------------------------------
						//----------------------------------------------------------------------------------

						
						
						for (int j = 0; j < nCellNodes; j++) {
							
							// ccn = current cell node
							ElementNode ccn = bemCell.getIncidence().get(j);
							IVector ccnNodalResidualDualInternalVariables = (IVector) ((BemNode) ccn.getNode()).getDgn().getRepresentation().getPreviousVariables("RESIDUALSTRESSES");	

							for (int k = 0; k < iDIV; k++) {

								double ds = ccnNodalResidualDualInternalVariables.getElement(k);
								double dWeijkl = mWeijkl.getElement(i, (iDIV * j) + k);
								classic.addElement(i, ds * dWeijkl);
							}

						}
					}
				}

				IMatrix mFeijkl = (IMatrix) ccp.getDgn().getRepresentation().getPreviousVariables("mFeijkl");
				for (int k = 0; k < iDIV; k++) {
					double ds = ((IVector) ccp.getDgn().getRepresentation().getPreviousVariables("RESIDUALSTRESSES")).getElement(k);
					double dFeijkl = mFeijkl.getElement(i, k);
					classic.addElement(i, ds * dFeijkl);
				}
			}			

			// if (!ccp.isInternal()) { vStateInternalVariables.add(recovered); }
			// if (ccp.isInternal()) { vStateInternalVariables.add(classic); }

			vStateInternalVariables.add(recovered);
			vStateInternalVariables.add(classic);		
			vStateInternalVariables.add(selfreg);
			
			ccp.getDgn().getRepresentation().setPreviousVariables("STRAINS", vStateInternalVariables);

		}
	}

	/** {@inheritDoc}. */
	public IVector getXp() {
		return vXp;
	}
	/** {@inheritDoc}. */
	public void setXp(IVector vXp) {
		this.vXp = vXp;
	}

	/**  This method sets up the assembler Xp vector and also sets up:
		 - the prescribed displacements values in the correspondent NODE'S map with the key "STATE VARIABLE".
		 - the prescribed tractions values in the correspondent ELEMENTNODE'S map with the key "DUAL VARIABLE".
		 OBS. this procedure is done for the model unknowns values in the sister method setXu(),
		 after the solving of the system. */

	public void setXp() {		

		BemNode node;
		ElementNode elmnode;
		Element element;

		ListIterator<Element> elements = bemModel.getElementsList().listIterator();
		while (elements.hasNext()) {

			element = elements.next();

			if (element instanceof BemElement) {

				BemElement bemElement = (BemElement) element;

				for (int i = 0; i < bemElement.getIncidence().size(); i++) {

					elmnode = bemElement.getIncidence().get(i);
					node = (BemNode) elmnode.getNode();

					for (int j = 0; j < node.getNumberOfDegreesOfFreedom(); j++) {

						if (elmnode.getElementNodeValues(ElementNode.LIBERATIONS).getBooleanPointValue(j)) {
							double dt = 0;
							if (bemElement.getElementValues().containsKey(Element.LINE_DUAL_VARIABLE))	{

								@SuppressWarnings("unchecked")
								ElementLoad eload = ((ArrayList<ElementLoad>) bemElement.getElementValues().get(Element.LINE_DUAL_VARIABLE)).get(0);
								PointLoad pload = eload.getPointLoadsList().get(i);
								dt = pload.getLoad(j);
							}

							elmnode.getElementNodeValues(ElementNode.DUAL_VARIABLE).setPointValueAsDouble(j, dt);

							int tempRow = elmnode.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue(j);						
							vXp.setElement(tempRow - 1, dt);

						} else {

							if (node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(j)) {

								double du = node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(j);

								node.getNodeValues(Node.STATE_VARIABLE).setPointValueAsDouble(j, du);

								int tempRow = elmnode.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue(j);
								vXp.setElement(tempRow - 1, du);
							}
						}
					}
				}
			}		



			// find a better way to add initial/residual stresses to the vector vXp;
			if (element instanceof BemCell) {

				BemCell bemCell = (BemCell) element;
				int cellNodes = bemCell.getIncidence().size();
				int iDIV = bemCell.getAnalysisModel().getNumberOfDualInternalVariables();

				for (int i = 0; i < cellNodes; i++) {
					elmnode = bemCell.getIncidence().get(i);
					node = (BemNode) elmnode.getNode();

					IVector nodalResidualDualInternalVariables = (IVector) node.getDgn().getRepresentation().getPreviousVariables("RESIDUALSTRESSES");

					for (int j = 0; j < iDIV; j++) {

						double dsigma = nodalResidualDualInternalVariables.getElement(j);
						int tempRow = elmnode.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue(j);
						vXp.setElement(tempRow - 1, dsigma);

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

		System.out.println("--------------------");
		System.out.println("Started to assemble.");
		System.out.println("--------------------");

		setXp();

		ListIterator<Node> nodeslist = bemModel.getNodesList().listIterator();
		while (nodeslist.hasNext()) {

			// ccp = current collocation point
			BemNode ccp = (BemNode) nodeslist.next();
			int ccpDoF = ccp.getNumberOfDegreesOfFreedom();
			int [] ccpEquations = getNodeEquations(ccp);

			System.out.print("\nCP: " + ccp.getLabel() + " > ");

			BemNode nearestBoundaryNode = getNearestBoundaryNode(ccp);
			int [] nbnEquations = getNodeEquations(nearestBoundaryNode);

			@SuppressWarnings("unchecked")
			HashMap<String, HashMap<String, IMatrix>> nodeMapOfCofficients = (HashMap<String, HashMap<String, IMatrix>>) ccp.getDgn().getRepresentation().getPreviousVariables("COEFFICIENTS");

			// Yet to find better way to access material properties! ideal those to be in the model! check with the idea of degeneration.
			ccp.getDgn().getRepresentation().setPreviousVariables("mFijkl", bemModel.getFundamentalSolution().getNonLinearFreeTermFs(bemModel.getMaterialsList().get(0).getMaterialValues()));
			ccp.getDgn().getRepresentation().setPreviousVariables("mFeijkl", bemModel.getFundamentalSolution().getNonLinearFreeTermFe(bemModel.getMaterialsList().get(0).getMaterialValues()));

			ListIterator<Element> elementslist = bemModel.getElementsList().listIterator();
			while (elementslist.hasNext()) {				

				Element element = elementslist.next();

				if (element instanceof BemElement) {

					BemElement bemElement = (BemElement) element;
					String eLabel = bemElement.getLabel();

					System.out.print(".");

					int elementNodes = bemElement.getIncidence().size();
					int iDoFPerElemNode = bemElement.getNode(0).getNumberOfDegreesOfFreedom();

					// Evaluating and saving the coefficients on the degeneration of the collocation point for future use.			
					nodeMapOfCofficients.put(bemElement.getLabel(), bemElement.getCoefficients(ccp));

					IMatrix mTij = nodeMapOfCofficients.get(eLabel).get("mTij");
					IMatrix mUij = nodeMapOfCofficients.get(eLabel).get("mUij");
					IMatrix mTijSR = nodeMapOfCofficients.get(eLabel).get("mTijSR");				

					for (int i = 0; i < elementNodes; i++) {

						// cen = current element node
						ElementNode cen = bemElement.getIncidence().get(i);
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
									double coefficient = mTij.getElement(tempRow, tempColumn);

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

							} else {

								// >> DISPLACEMENT NOT PRESCRIBED

								for (int k = 0; k < ccpDoF; k++) {

									// allocating displacement BIE coefficients (for internal and boundary collocation points)

									int tempRow = k;
									int tempColumn = iDoFPerElemNode * i + j;								
									double coefficient = mTij.getElement(tempRow, tempColumn);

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

							}

							// -------------------------------------------------------------------------------
							// asking element node if it has tractions prescribed in direction j.
							// -------------------------------------------------------------------------------


							if (cen.getElementNodeValues(ElementNode.LIBERATIONS).getBooleanPointValue(j)) {

								// >> TRACTION PRESCRIBED

								for (int k = 0; k < ccpDoF; k++) {

									// allocating displacement BIE coefficients (for internal and boundary collocation points)

									int tempRow = k;
									int tempColumn = iDoFPerElemNode * i + j;								
									double coefficient = mUij.getElement(tempRow, tempColumn);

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


							} else {

								// >> TRACTION NOT PRESCRIBED

								for (int k = 0; k < ccpDoF; k++) {

									// allocating displacement BIE coefficients (for internal and boundary collocation points)

									int tempRow = k;
									int tempColumn = iDoFPerElemNode * i + j;								
									double coefficient = mUij.getElement(tempRow, tempColumn);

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

							}


							// -------------------------------------------------------------
							// (self regular displacement formulation term --- for boundary nodes)
							// asking collocation node if it is restrained in the j direction.
							// -------------------------------------------------------------

							if (!ccp.isInternal()) {

								if (i == 0) {
									if (ccp.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(j)) {

										ArrayList<BemElement> nbnElements = getBoundaryNodeElements(nearestBoundaryNode);

										for (int k = 0; k < ccpDoF; k++) {

											int tempRow = k;
											int tempColumn = j;
											double coefficient = mTijSR.getElement(tempRow, tempColumn);
											coefficient = coefficient / nbnElements.size();

											for (int t = 0; t < nbnElements.size(); t++) {

												int iNodeLocId = nbnElements.get(t).whichNode(nearestBoundaryNode);
												ElementNode equivalentcen = nbnElements.get(t).getIncidence().get(iNodeLocId);
												int [] equivalentcenExpEquations = getElementNodeExpEquations(equivalentcen);

												tempRow = ccpEquations[k] - 1;
												tempColumn = equivalentcenExpEquations[j] - 1;
												mCup.addElement(tempRow, tempColumn, coefficient);

											}

										}



									} else {

										for (int k = 0; k < ccpDoF; k++) {										

											int tempRow = k;
											int tempColumn = j;								
											double coefficient = mTijSR.getElement(tempRow, tempColumn);

											tempRow = ccpEquations[k] - 1;
											tempColumn = ccpEquations[j] - 1;
											mCuu.addElement(tempRow, tempColumn, -coefficient);


										}
									}							
								}
							}


							// -------------------------------------------------------------
							// (self regular displacement formulation term --- for internal nodes)
							// asking nearest boundary node if it is restrained in the j direction.
							// -------------------------------------------------------------

							if (ccp.isInternal()) {

								if (i == 0) {

									if (nearestBoundaryNode.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(j)) {

										ArrayList<BemElement> nbnElements = getBoundaryNodeElements(nearestBoundaryNode);

										for (int k = 0; k < ccpDoF; k++) {

											int tempRow = k;
											int tempColumn = j;
											IMatrix mtemp = new IMatrix(ccpDoF, ccpDoF);
											mtemp.scale(1.0 / bemModel.getElementsListSize());
											double coefficient = mtemp.getElement(k, tempColumn) + mTijSR.getElement(tempRow, tempColumn);

											coefficient = coefficient / nbnElements.size();

											for (int t = 0; t < nbnElements.size(); t++) {

												int iNodeLocId = nbnElements.get(t).whichNode(nearestBoundaryNode);
												ElementNode equivalentcen = nbnElements.get(t).getIncidence().get(iNodeLocId);
												int [] equivalentcenExpEquations = getElementNodeExpEquations(equivalentcen);

												tempRow = ccpEquations[k] - 1;
												tempColumn = equivalentcenExpEquations[j] - 1;
												mCpp.addElement(tempRow, tempColumn, coefficient);

											}

										}

									} else {

										for (int k = 0; k < ccpDoF; k++) {										

											int tempRow = k;
											int tempColumn = j;
											IMatrix mtemp = new IMatrix(ccpDoF, ccpDoF);
											mtemp.scale(1.0 / bemModel.getElementsListSize());
											double coefficient = mtemp.getElement(k, tempColumn) + mTijSR.getElement(tempRow, tempColumn);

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

				}




				if (element instanceof BemCell) {

					BemCell bemCell = (BemCell) element;
					String cLabel = bemCell.getLabel();
					int cellNodes = bemCell.getIncidence().size();
					int iDIV = bemCell.getAnalysisModel().getNumberOfDualInternalVariables();

					// Evaluating and saving the all cell coefficients on the degeneration of the collocation point for future use.			
					nodeMapOfCofficients.put(bemCell.getLabel(), bemCell.getCoefficients(ccp));

					IMatrix mEijk = nodeMapOfCofficients.get(cLabel).get("mEijk");

					bemCell.getDegenerations().get(0).getRepresentation().setPreviousVariables("mENFij", bemCell.evaluateENFMatrix());

					for (int i = 0; i < cellNodes; i++) {

						// ccn = current cell node
						ElementNode ccn = bemCell.getIncidence().get(i);
						int [] ccnExpEquations = getElementNodeExpEquations(ccn);

						for (int j = 0; j < iDIV; j++) {

							if (!ccp.isInternal()) {

								for (int k = 0; k < ccpDoF; k++) {

									int tempRow = k;
									int tempColumn = iDIV * i + j;
									double coefficient = mEijk.getElement(tempRow, tempColumn);

									tempRow = ccpEquations[k] - 1;
									tempColumn = ccnExpEquations[j] - 1;
									mCup.addElement(tempRow, tempColumn, -coefficient);

								}
							} else {

								for (int k = 0; k < ccpDoF; k++) {										

									int tempRow = k;
									int tempColumn = iDIV * i + j;						
									double coefficient = mEijk.getElement(tempRow, tempColumn);

									tempRow = ccpEquations[k] - 1;
									tempColumn = ccnExpEquations[j] - 1;
									mCpp.addElement(tempRow, tempColumn, coefficient);


								}
							}							

						}

						// end line of j (DoF) loop.					
					}

					// end line of i (number of cell nodes) loop.
				}

				// end line of current element/cell loop.
			}

			// nodeMapOfCofficients.clear();

			// end line of current collocation node loop.
		}

		System.out.println("\n\n---------------------");
		System.out.println("Assembled. Solving...");
		System.out.println("---------------------");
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
			}

			if (node.isInternal()) {
				for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
					nunEqInternalNodes++;
					node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, nunEqInternalNodes);
				}
			}

		}


		ListIterator<Element> elements = bemModel.getElementsList().listIterator();
		while (elements.hasNext()) {

			element = elements.next();

			if (element instanceof BemElement) {

				for (int i = 0; i < element.getIncidence().size(); i++) {
					elmnode = element.getIncidence().get(i);
					for (int j = 0; j < elmnode.getNumberOfDegreesOfFreedom(); j++) {
						nunExpEqBoundaryElementNodes++;					
						elmnode.getElementNodeValues(ElementNode.EQUATIONS).setPointValueAsInt(j, nunExpEqBoundaryElementNodes);
					}
				}
			}

			if (element instanceof BemCell) {

				for (int i = 0; i < element.getIncidence().size(); i++) {
					elmnode = element.getIncidence().get(i);
					for (int j = 0; j < element.getAnalysisModel().getNumberOfDualInternalVariables(); j++) {
						nunExpEqBoundaryElementNodes++;					
						elmnode.getElementNodeValues(ElementNode.EQUATIONS).setPointValueAsInt(j, nunExpEqBoundaryElementNodes);
					}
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
		//temporary method to avoid unneeded loop.
		zeroXu(vXu);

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

	}

	/** {@inheritDoc} */

	public void initEquations() {

		//		this.setSizeOfX(0);
		//		this.setSizeOfXu(0);
		//		this.setSizeOfXp(0);
		//
		//		// Zeroing IntPointValuesin to Equations PointValues.
		//		// The number of point values equals DoF;
		//		ListIterator<Node> nodes = bemModel.getNodesList().listIterator();
		//		while (nodes.hasNext()) {
		//			IntPointValues ipv = new IntPointValues();
		//			Node node = nodes.next();
		//			for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
		//				ipv.addPointValue(0);
		//			}
		//			node.setNodeValues(Node.EQUATIONS, ipv);
		//		}
		//
		//		// Zeroing IntPointValues in ElementNodes Equations PointValues.
		//		ListIterator<Element> elements = bemModel.getElementsList().listIterator();
		//		while (elements.hasNext()) {
		//			Element element = elements.next();
		//			for (int i = 0; i < element.getIncidence().size(); i++) {
		//				ElementNode elmnode = element.getIncidence().get(i);
		//
		//				IntPointValues ipv = new IntPointValues();
		//				for (int j = 0; j < elmnode.getNumberOfDegreesOfFreedom(); j++) {
		//					ipv.addPointValue(0);
		//				}				
		//				elmnode.getElementNodeValues().put(ElementNode.EQUATIONS, ipv);
		//
		//			}
		//		}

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

	/** @param en An Element Node
	 * @return An array with en's expanded equations numbers  */

	private int[] getElementNodeExpEquations(ElementNode en) {

		int sizes = en.getElementNodeValues(ElementNode.EQUATIONS).getSize();

		int[] expequations = new int[sizes];

		for (int j = 0; j < sizes; j++) {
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
			boolean firstcheck = false; 
			double distance = 0.0;
			ListIterator<Node> nodeslist = bemModel.getNodesList().listIterator();
			while (nodeslist.hasNext()) {
				BemNode tempNode = (BemNode) nodeslist.next();
				if (!tempNode.isInternal()) {
					double tempDistance = n.getPoint().distance(tempNode.getPoint());			
					if (distance > tempDistance || !firstcheck) {
						nearestBoundaryNode = tempNode;
						distance = tempDistance;
						firstcheck = true;
					}
				}
			}		
			return nearestBoundaryNode;
		}
	}

	/** @param boundaryNode A BemNode
	 * @return The boundary node's boundary elements  */

	private ArrayList<BemElement> getBoundaryNodeElements(BemNode boundaryNode) {

		ArrayList<BemElement> bes = new ArrayList<BemElement>();

		ListIterator<Element> elementslist = bemModel.getElementsList().listIterator();
		while (elementslist.hasNext()) {

			Element element = elementslist.next();

			if (element instanceof BemElement) {

				BemElement bemElement = (BemElement) element;

				if (bemElement.containNode(boundaryNode)) {
					bes.add(bemElement);
				}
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


	/** Evaluate the displacement gradient at given boundary node.
	 * @param nbn A boundary node.
	 * @param be An element that share the given node.
	 * @return A IMatrix containing the gradient values.*/
	public IMatrix getDisplacementGradient(BemNode nbn, BemElement be) {

		int iDoF = nbn.getNumberOfDegreesOfFreedom();

		IMatrix mdukm = new IMatrix(iDoF, iDoF);
		mdukm.setZero();

		int loc = be.whichNode(nbn);
		ElementNode nbnElementNode = be.getIncidence().get(loc);

		IMatrix mAkmr = be.getDisplacementGradientAkmrMatrix(nbn);
		IMatrix mBkmri = be.getDisplacementGradientBkmriMatrices(nbn);		

		for (int k = 0; k < iDoF; k++) {

			for (int m = 0; m < iDoF; m++) {

				for (int r = 0; r < iDoF; r++) {

					double dTr =  nbnElementNode.getElementNodeValues(ElementNode.DUAL_VARIABLE).getDoublePointValue(r);
					double dAkmr = mAkmr.getElement(iDoF * m + k, r);
					mdukm.addElement(k, m, dAkmr * dTr);

					for (int i = 0; i < be.getIncidence().size(); i++) {

						double dUri = be.getIncidence().get(i).getNode().getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(r);
						double dBkmri = mBkmri.getElement(iDoF * m + k, iDoF * i + r);
						mdukm.addElement(k, m, dBkmri * dUri);		

					}

				}

			}

		}

		return mdukm;

	}



}
