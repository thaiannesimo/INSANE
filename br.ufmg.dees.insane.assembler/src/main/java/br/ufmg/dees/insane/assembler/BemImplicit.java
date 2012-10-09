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
import java.util.ListIterator;

import br.ufmg.dees.insane.analysisModel.BemAnalysisModel;
import br.ufmg.dees.insane.fundamentalSolution.FundamentalSolution;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.SLFEPCMVonMises;
import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.load.ElementLoad;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;
import br.ufmg.dees.insane.util.loads.PointLoad;

/** A class representing an implicit assembler for a getModel().
 * @author Filipe Emanuel, Tatiana Ribeiro, Roque Pitangueira
 * @since June 2011 */
public class BemImplicit extends BemAssembler {

	/** Represents the matrix Nx in the equation: {X} = [Nx]{y} + [Mx]{So}, derived from the state variable boundary integral equation. */
	private IMatrix mNx;

	/** Represents the matrix Mx in the equation: {X} = [Nx]{y} + [Mx]{So}, derived from the state variable boundary integral equation. */
	private IMatrix mMx;

	/** Represents the matrix Nid in the equation: {iD} = [Nid]{y} + [Mid]{So}, derived from the state variable boundary integral equation. */
	private IMatrix mNui;

	/** Represents the matrix Mid in the equation: {iD} = [Nid]{y} + [Mid]{So}, derived from the state variable boundary integral equation. */
	private IMatrix mMui;

	/** Represents the matrix Ns in the equation: {S} = [Ns]{y} + [Ms]{So}, derived from second boundary integral equation used for implicit formulation. */
	private IMatrix mNs;

	/** Represents the matrix Ms in the equation: {S} = [Ns]{y} + [Ms]{So}, derived from second boundary integral equation used for implicit formulation. */
	private IMatrix mMs;

	/** Represents the vector Y in the equation: [A]{X} = [B]{Y} + [Q]{So}, derived from the state variable boundary integral equation. */
	private IVector vY;

	/** Represents the initial field vector So in the equation: [A]{X} = [B]{Y} + [Q]{So}, derived from the state variable boundary integral equation. */
	private IVector vSo;

	/** @return The matrix mNx.*/
	public IMatrix getmNx() { return mNx; }

	/** @return The matrix mMx.*/
	public IMatrix getmMx() { return mMx; }	

	/** @return The matrix mNui.*/
	public IMatrix getmNui() { return mNui; }	

	/** @return The matrix mMui.*/
	public IMatrix getmMui() { return mMui; }	

	/** @return The matrix mNs.*/
	public IMatrix getmNs() { return mNs; }	

	/** @return The matrix mMs.*/
	public IMatrix getmMs() { return mMs; }

	/** @param mNx A matrix.*/
	public void setmNx(IMatrix mNx) { this.mNx = mNx; }

	/** @param mMx A matrix.*/
	public void setmMx(IMatrix mMx) { this.mMx = mMx; }

	/** @param mNui A matrix.*/
	public void setmNui(IMatrix mNui) { this.mNui = mNui; }

	/** @param mMui A matrix.*/
	public void setmMui(IMatrix mMui) { this.mMui = mMui; }

	/** @param mNs A matrix.*/
	public void setmNs(IMatrix mNs) { this.mNs = mNs; }

	/** @param mMs A matrix.*/
	public void setmMs(IMatrix mMs) { this.mMs = mMs; }

	/** @param vY A vector.*/
	public void setvY(IVector vY) { this.vY = vY; }

	/** @param vSo A vector.*/
	public void setvSo(IVector vSo) { this.vSo = vSo; }

	/** {@inheritDoc}. */
	public void setXu(IVector vXu) {
		((BemModel) getModel()).addIncrementalStrainSolutionToCM(vXu);
	}	

	/** {@inheritDoc}. */
	public IVector getXu() {

		IVector vXu = new IVector(getSizeOfXu());

		ListIterator<Node> nodes = getModel().getNodesList().listIterator();
		while (nodes.hasNext()) {

			BemNode node = (BemNode) nodes.next();

			if (node.isActive()) {

				IVector nodalEn = (IVector) node.getDgn().getRepresentation().getPreviousVariables(SLFEPCMVonMises.TOTAL_STRAIN_VECTOR);
				vXu.add(nodalEn,  node.getNodeValues(Node.EQUATIONS).getIntPointValue().get(0) - 1);

			}
		}

		return vXu;

	}

	/** {@inheritDoc} */
	public IMatrix getIncrementalCuu() throws Exception {

		// strain 2ndBIE with initial stress Mukherjee (22) 		

		IMatrix mC = getmC();

		IMatrix mDSDE = getmdSde();

		IMatrix mMs = getmMs();

		IMatrix mI = new IMatrix(getSizeOfXu(), getSizeOfXu());
		mI.setIdentity();

		IMatrix auxI = mC.sub2(mDSDE);

		IMatrix auxII = mMs.mul2(auxI);

		IMatrix c = auxII.sub2(mI);

		return c;

	}

	/** {@inheritDoc} */
	public IVector getFp() throws Exception {

		// strain 2ndBIE with initial stress Mukherjee (22) 

		IVector vDEn = getDEn();

		IVector vSo = getvSoForTangentOperator();

		IMatrix mMs = getmMs();

		IVector fp = (mMs.mul(vSo)).add2(vDEn);

		fp.scale(-1.0);

		return fp;
	}

	/** {@inheritDoc} */
	public IVector getDEn() throws Exception {
		IVector vDEn = new IVector(getSizeOfXu());
		ListIterator<Node> nodes = getModel().getNodesList().listIterator();
		while (nodes.hasNext()) {
			BemNode node;
			node = (BemNode) nodes.next();
			IVector nodalEnn = (IVector) node.getDgn().getRepresentation().getConstitutiveVariables(SLFEPCMVonMises.TOTAL_STRAIN_VECTOR);
			IVector nodalEn = (IVector) node.getDgn().getRepresentation().getPreviousVariables(SLFEPCMVonMises.TOTAL_STRAIN_VECTOR);
			IVector nodalDEn = nodalEnn.sub2(nodalEn);
			vDEn.add(nodalDEn , node.getNodeValues(Node.DIVEQUATIONS).getIntPointValue().get(0) - 1);
		}
		return vDEn;
	}

	/** {@inheritDoc} */
	public IVector getvSoForTangentOperator() throws Exception {

		IVector vSo = new IVector(getiSizeExpEqDomainElementNodesDIV());

		ListIterator<Element> elements = getModel().getElementsList().listIterator();
		while (elements.hasNext()) {

			BemElement element = (BemElement) elements.next();

			if (element.isActive()) {

				if (element.isInternal()) {

					for (int i = 0; i < element.getIncidence().size(); i++) {
						ElementNode elmnode = element.getIncidence().get(i);
						BemNode node = (BemNode) elmnode.getNode();

						// (* Attention! If the field value is not in the ElementNode map, the same field is searched in the BemNode map.
						// So mind to erased unwanted fields in the BemNode map. *)

						IVector nodalEnn = (IVector) node.getDgn().getRepresentation().getConstitutiveVariables(SLFEPCMVonMises.TOTAL_STRAIN_VECTOR);
						IVector nodalEn = (IVector) node.getDgn().getRepresentation().getPreviousVariables(SLFEPCMVonMises.TOTAL_STRAIN_VECTOR);
						IVector nodalDEn = nodalEnn.sub2(nodalEn);

						IMatrix nodalC = getModel().getGlobalAnalysisModel().getDualInternalVariablesOperator(node.getDgn().getMaterial().getPs());

						IVector nodalSnn = (IVector) node.getDgn().mountDualInternalVariableVector(nodalEnn);
						IVector nodalSn = ((BemAnalysisModel) getModel().getGlobalAnalysisModel()).reduceToVector((Tensor) node.getDgn().getRepresentation().getPreviousVariables(SLFEPCMVonMises.STRESS_TENSOR));
						IVector nodalDSn = nodalSnn.sub2(nodalSn);

						IVector nodalSo = nodalDSn.add2(nodalC.mul(nodalDEn));

						vSo.add(nodalSo , node.getNodeValues(Node.DIVEQUATIONS).getIntPointValue().get(0) - 1);

					}
				}
			}
		}

		return vSo;

	}



	/** @return The matrix mdSde.of the tangent operator. 
	 * @throws Exception */
	public IMatrix getmdSde() throws Exception {

		IMatrix mdSde = new IMatrix(getSizeOfXu(), getSizeOfXu());
		ListIterator<Node> nodes = getModel().getNodesList().listIterator();
		while (nodes.hasNext()) {
			BemNode node;
			node = (BemNode) nodes.next();
			IMatrix nodaldSde = node.getDgn().mountCt();
			mdSde.add(nodaldSde, node.getNodeValues(Node.DIVEQUATIONS).getIntPointValue().get(0) - 1, node.getNodeValues(Node.DIVEQUATIONS).getIntPointValue().get(0) - 1);
		}
		return mdSde;
	}

	/** This method returns the assembler mE matrix (initial stiffness matrix).
	 * @return mE Matrix. */
	public IMatrix getmC() {

		IMatrix mC = new IMatrix(getSizeOfXu(), getSizeOfXu());
		BemNode node;
		ListIterator<Node> nodes = getModel().getNodesList().listIterator();
		while (nodes.hasNext()) {
			node = (BemNode) nodes.next();
			IMatrix initialElastic = getModel().getGlobalAnalysisModel().getDualInternalVariablesOperator(node.getDgn().getMaterial().getPs());
			mC.add(initialElastic, node.getNodeValues(Node.DIVEQUATIONS).getIntPointValue().get(0) - 1, node.getNodeValues(Node.DIVEQUATIONS).getIntPointValue().get(0) - 1);
		}
		return mC;

	}

	/** @return The vector vSo.*/
	public IVector getvSo() {
		this.setvSo();
		return vSo;
	}	

	/** This method sets up the assembler vSo vector (initial field vector) using the information stored in the "PreviousVariables"
    map of each cell's element nodes with the key BemElement.INITIAL_FIELD. */
	private void setvSo() {

		IVector vSo = new IVector(getiSizeExpEqDomainElementNodesDIV());

		ListIterator<Element> elements = getModel().getElementsList().listIterator();
		while (elements.hasNext()) {

			BemElement element = (BemElement) elements.next();

			if (element.isActive()) {

				if (element.isInternal()) {

					for (int i = 0; i < element.getIncidence().size(); i++) {
						ElementNode elmnode = element.getIncidence().get(i);

						// (* Attention! If the field value is not in the ElementNode map, the same field is searched in the BemNode map.
						// So mind to erased unwanted fields in the BemNode map. *)

						ArrayList<Double> dpv = element.getElementNodeInternalElementField(elmnode);

						if (dpv != null) {
							for (int j = 0; j < dpv.size(); j++) {
								int tempRow = elmnode.getElementNodeValues(ElementNode.DIVEQUATIONS).getIntPointValue(j);
								vSo.setElement(tempRow - 1, dpv.get(j));
							}
						}
					}
				}
			}
		}

		setvSo(vSo);

	}

	/** @return The vector vY.*/
	public IVector getvY() {
		this.setvY();
		return vY;
	}

	/** This method sets up the assembler vY vector.
	 <p> Also sets up:
	 <p> - the prescribed displacements values in the correspondent NODE'S map with the key "STATE VARIABLE".
	 <p> - the prescribed tractions values in the correspondent ELEMENTNODE'S map with the key "DUAL VARIABLE".
	 <p> OBS. this procedure is done for the model unknowns values in the sister method setXu(), after the solving of the system. */
	private void setvY() {

		IVector vY = new IVector(getiSizeExpEqBoundaryElementNodesDoF());

		BemNode node;
		BemElement element;
		ElementNode elmnode;

		ListIterator<Element> elements = getModel().getElementsList().listIterator();
		while (elements.hasNext()) {

			element = (BemElement) elements.next();

			if (!element.isInternal()) {

				// (* Elements *)

				for (int i = 0; i < element.getIncidence().size(); i++) {

					elmnode = element.getIncidence().get(i);
					node = (BemNode) elmnode.getNode();

					for (int j = 0; j < node.getNumberOfDegreesOfFreedom(); j++) {

						if (elmnode.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(j)) {

							double dt = 0;

							if (element.getElementValues().containsKey(Element.LINE_DUAL_VARIABLE))	{
								@SuppressWarnings("unchecked")
								ElementLoad eload = ((ArrayList<ElementLoad>) element.getElementValues().get(Element.LINE_DUAL_VARIABLE)).get(0);
								PointLoad pload = eload.getPointLoadsList().get(i);
								dt = pload.getLoad(j);
							}
							if (element.getElementValues().containsKey(Element.AREA_DUAL_VARIABLE))	{
								@SuppressWarnings("unchecked")
								ElementLoad eload = ((ArrayList<ElementLoad>) element.getElementValues().get(Element.AREA_DUAL_VARIABLE)).get(0);
								PointLoad pload = eload.getPointLoadsList().get(i);
								dt = pload.getLoad(j);
							}

							elmnode.getElementNodeValues(ElementNode.DUAL_VARIABLE).setPointValueAsDouble(j, dt);

							int tempRow = elmnode.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue(j);						
							vY.setElement(tempRow - 1, dt);

						} else {

							if (node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(j)) {

								double du = node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(j);

								int tempRow = elmnode.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue(j);
								vY.setElement(tempRow - 1, du);
							}
						}
					}
				}
			}		
		}

		setvY(vY);	

	}

	/** Assemble the matrix system.
	<p> [Adisp]{X} = [Bdisp]{Y} + [Qdisp]{So}
	<p> {Int.Disp} = [Aidisp]{X} + [Bidisp]{Y} + [Qidisp]{So}
	<p> {Second Variable} = [As]{X} + [Bs]{Y} + [Qs]{So} */
	public void assembleMatrices() {

		startFirstTimer();

		// -----------------------------------------------------------------------------------
		// (* Creating first level matrices [A, B and Q] for the implicit formulation. *)
		// -----------------------------------------------------------------------------------		

		IMatrix mAdisp = new IMatrix(getiSizeEqBoundaryDoF(), getiSizeEqBoundaryDoF());		
		IMatrix mBdisp = new IMatrix(getiSizeEqBoundaryDoF(), getiSizeExpEqBoundaryElementNodesDoF());		
		IMatrix mQdisp = new IMatrix(getiSizeEqBoundaryDoF(), getiSizeExpEqDomainElementNodesDIV());

		IMatrix mAidisp = new IMatrix(getiSizeEqInternalDoF(), getiSizeEqBoundaryDoF());				
		IMatrix mBidisp = new IMatrix(getiSizeEqInternalDoF(), getiSizeExpEqBoundaryElementNodesDoF());		
		IMatrix mQidisp = new IMatrix(getiSizeEqInternalDoF(), getiSizeExpEqDomainElementNodesDIV());

		IMatrix mAs = new IMatrix(getSizeOfXu(), getiSizeEqBoundaryDoF());		
		IMatrix mBs = new IMatrix(getSizeOfXu(), getiSizeExpEqBoundaryElementNodesDoF());		
		IMatrix mQs = new IMatrix(getSizeOfXu(), getiSizeExpEqDomainElementNodesDIV());

		// (* Loop over all nodes, collocation points. Boundary and internal. *).
		ListIterator<Node> nodeslist = getModel().getNodesList().listIterator();
		while (nodeslist.hasNext()) {

			// (* 'ccp' = current collocation point. *)			
			BemNode ccp = (BemNode) nodeslist.next();

			if (ccp.isActive()) {

				startSecondTimer("CP: " + ccp.getLabel());

				ArrayList<Integer> ccpEquations = ccp.getNodeValues(Node.EQUATIONS).getIntPointValue();			
				ArrayList<Integer> ccpDIVEquations = ccp.getNodeValues(Node.DIVEQUATIONS).getIntPointValue();			

				// (* 'nbn' = the nearest boundary node from 'ccp'. If 'ccp' is a boundary node, 'nbn' = 'ccp'. *)
				BemNode nbn = ((BemModel) getModel()).getNearestBoundaryNode(ccp);			
				ArrayList<Integer> nbnEquations = nbn.getNodeValues(Node.EQUATIONS).getIntPointValue();

				BemAnalysisModel am = (BemAnalysisModel) getModel().getGlobalAnalysisModel();
				int ccpDoF = ccp.getNumberOfDegreesOfFreedom();
				int ccpDIV = am.getNumberOfDualInternalVariables();			

				// (* 'nbnElements' = a list with all the boundary elements which share nbn. *)
				ArrayList<BemElement> nbnElements = ((BemModel) getModel()).getNodeBoundaryElements(nbn);

				getDiagonalTerms().contributionForBoundaryDiagonalClassicalFreeTermImplicit(mAdisp, mBdisp, ccp, nbnElements);

				// (* Referencing transformation matrices of the displacement gradient. See AnalysisModel classes. *)
				IMatrix mT = am.getDisplacementGradientTStressMatrix(ccp.getDgn().getMaterial().getMaterialValues());
				IMatrix mRecoveryT = ((BemProblemDriver) getModel().getProblemDriver()).getDisplacementGradientSecondBIETMatrix(ccp, am);

				// (* Loop over elements. Boundary and internal elements, cells. *).
				ListIterator<Element> elementslist = getModel().getElementsList().listIterator();
				while (elementslist.hasNext()) {	

					BemElement element = (BemElement) elementslist.next();

					if (element.isActive()) {

						if (!element.isInternal()) {

							// (* Elements *)
							// (* Evaluating the boundary coefficients of the first and second integral equations. *)
							HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
							element.getFirstBIEBoundaryCoefficients(ccp, coefficients);
							element.getSecondBIEBoundaryCoefficients(ccp, coefficients);

							getDiagonalTerms().contributionForDiagonalTermsImplicit(mAdisp, mBdisp, mAidisp, mBidisp, ccp, nbn, element, coefficients, nbnElements, ((BemModel) getModel()).getNumberOfActiveBoundaryElements());

							IMatrix mUij = coefficients.get(BemElement.FIRST_BIE_FIRST_KERNEL);
							IMatrix mTij = coefficients.get(BemElement.FIRST_BIE_SECOND_KERNEL);				
							IMatrix mSij = coefficients.get(BemElement.SECOND_BIE_SECOND_KERNEL);
							IMatrix mDij = coefficients.get(BemElement.SECOND_BIE_FIRST_KERNEL);
							IMatrix mS = coefficients.get(BemElement.SR_SECOND_BIE_SECOND_KERNEL);
							IMatrix mSX = coefficients.get(BemElement.SR_COORDINATE_SECOND_BIE_SECOND_KERNEL);
							IMatrix mDN = coefficients.get(BemElement.SR_NORMAL_SECOND_BIE_FIRST_KERNEL);

							// (* 'sharenbn' = a boolean which informs if the element being integrated contains the 'nbn' ( = true) or not ( = false). *)
							boolean sharenbn = element.containNode(nbn);

							for (int alpha = 0; alpha < element.getIncidence().size(); alpha++) {

								// (* 'cen' = current element node. *)
								ElementNode cen = element.getIncidence().get(alpha);
								int cenDoF = cen.getNumberOfDegreesOfFreedom();

								ArrayList<Integer> cenEquations = cen.getNode().getNodeValues(Node.EQUATIONS).getIntPointValue();
								ArrayList<Integer> cenExpEquations = cen.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();

								// (*Allocating first integral equation boundary coefficients. *)
								if (!ccp.isInternal()) {

									// (* The 'ccp' is a boundary point. *)
									for (int k = 0; k < ccpDoF; k++) {
										for (int r = 0; r < cenDoF; r++) {

											// ----------------------------------------------------------------------------------------------
											// (* Checking if the element node "alpha"'s node is restrained in the "r" DOF direction. *)
											// ----------------------------------------------------------------------------------------------
											if (cen.getNode().getNodeValues(Node.RESTRAINTS).getBooleanPointValue(r)) {
												// >> (* DISPLACEMENT PRESCRIBED. *)
												mBdisp.addElement(ccpEquations.get(k) - 1, cenExpEquations.get(r) - 1, -mTij.getElement(k, cenDoF * alpha + r));
											} else {
												// >> (* DISPLACEMENT NOT PRESCRIBED. *)
												mAdisp.addElement(ccpEquations.get(k) - 1, cenEquations.get(r) - 1, mTij.getElement(k, cenDoF * alpha + r));
											}

											// --------------------------------------------------------------------------------------------------
											// (* Checking if the element node "alpha" has tractions prescribed in the "r" DOF direction. *)
											// --------------------------------------------------------------------------------------------------
											if (cen.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(r)) {
												// >> (* TRACTION PRESCRIBED. *)
												mBdisp.addElement(ccpEquations.get(k) - 1, cenExpEquations.get(r) - 1, mUij.getElement(k, cenDoF * alpha + r));
											} else {
												// >> (* TRACTION NOT PRESCRIBED. *)
												mAdisp.addElement(ccpEquations.get(k) - 1, cenEquations.get(r) - 1, -mUij.getElement(k, cenDoF * alpha + r));
											}
										}								
									}			

								} else {

									// (* The 'ccp' is a internal point. *)
									for (int k = 0; k < ccpDoF; k++) {
										for (int r = 0; r < cenDoF; r++) {

											// ----------------------------------------------------------------------------------------------
											// (* Checking if the element node "alpha"'s node is restrained in the "r" DOF direction. *)
											// ----------------------------------------------------------------------------------------------
											if (cen.getNode().getNodeValues(Node.RESTRAINTS).getBooleanPointValue(r)) {
												// >> (* DISPLACEMENT PRESCRIBED. *)
												mBidisp.addElement(ccpEquations.get(k) - 1, cenExpEquations.get(r) - 1, -mTij.getElement(k, cenDoF * alpha + r));
											} else {
												// >> (* DISPLACEMENT NOT PRESCRIBED. *)
												mAidisp.addElement(ccpEquations.get(k) - 1, cenEquations.get(r) - 1, -mTij.getElement(k, cenDoF * alpha + r));
											}

											// --------------------------------------------------------------------------------------------------
											// (* Checking if the element node "alpha" has tractions prescribed in the "r" DOF direction. *)
											// --------------------------------------------------------------------------------------------------
											if (cen.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(r)) {
												// >> (* TRACTION PRESCRIBED. *)
												mBidisp.addElement(ccpEquations.get(k) - 1, cenExpEquations.get(r) - 1, mUij.getElement(k, cenDoF * alpha + r));
											} else {
												// >> (* TRACTION NOT PRESCRIBED. *)
												mAidisp.addElement(ccpEquations.get(k) - 1, cenEquations.get(r) - 1, mUij.getElement(k, cenDoF * alpha + r));
											}
										}
									}
								}

								// (* Allocating second integral equation boundary coefficients. *)
								// (* For boundary and internal collocation points. *)
								for (int i = 0; i < ccpDIV; i++) {
									for (int r = 0; r < cenDoF; r++) {

										// ----------------------------------------------------------------------------------------------
										// (* Checking if the element node "alpha"'s node is restrained in the "r" DOF direction. *)
										// ----------------------------------------------------------------------------------------------
										if (cen.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(r)) {
											// >> (* DISPLACEMENT PRESCRIBED. *)
											mBs.addElement(ccpDIVEquations.get(i) - 1, cenExpEquations.get(r) - 1, -mSij.getElement(i, cenDoF * alpha + r));
										} else {
											// >> (* DISPLACEMENT NOT PRESCRIBED. *)
											mAs.addElement(ccpDIVEquations.get(i) - 1, cenEquations.get(r) - 1, -mSij.getElement(i, cenDoF * alpha + r));
										}

										// --------------------------------------------------------------------------------------------------
										// (* Checking if the element node "alpha" has tractions prescribed in the "r" DOF direction. *)
										// --------------------------------------------------------------------------------------------------
										if (cen.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(r)) {
											// >> (* TRACTION PRESCRIBED. *)
											mBs.addElement(ccpDIVEquations.get(i) - 1, cenExpEquations.get(r) - 1, mDij.getElement(i, cenDoF * alpha + r));								
										} else {
											// >> (* TRACTION NOT PRESCRIBED. *)
											mAs.addElement(ccpDIVEquations.get(i) - 1, cenEquations.get(r) - 1, mDij.getElement(i, cenDoF * alpha + r));
										}
									}
								}
							}

							// (* Allocating second integral equation self-regular formulation boundary coefficients. *)
							// (* For boundary and internal collocation points. *)
							for (int r = 0; r < ccpDoF; r++) {

								// ----------------------------------------------------------------------------------------------
								// (* Checking if the nearest boundary node is restrained in the "r" DOF direction. *)
								// ----------------------------------------------------------------------------------------------						
								if (nbn.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(r)) {
									// >> (* DISPLACEMENT PRESCRIBED. *)
									for (int t = 0; t < nbnElements.size(); t++) {
										ElementNode nearestBoundaryElementNode = nbnElements.get(t).getIncidence().get(nbnElements.get(t).whichNode(nbn));
										ArrayList<Integer> nbnExpEquations = nearestBoundaryElementNode.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();
										for (int k = 0; k < ccpDIV; k++) {
											double coefficient = mS.getElement(k, r);
											mBs.addElement(ccpDIVEquations.get(k) - 1, nbnExpEquations.get(r) - 1, coefficient / nbnElements.size());
										}
									}
								} else {
									// >> (* DISPLACEMENT NOT PRESCRIBED. *)
									for (int i = 0; i < ccpDIV; i++) {
										mAs.addElement(ccpDIVEquations.get(i) - 1, nbnEquations.get(r) - 1, mS.getElement(i, r));
									}
								}
							}				 

							// (* 'auxUkmNbnElements' = auxiliary list of elements which share the nearest boundary for the displacement gradient evaluation. *)

							ArrayList<BemElement> auxUkmNbnElements = new ArrayList<BemElement>();
							if (sharenbn) {
								auxUkmNbnElements.add(element);
							} else {
								auxUkmNbnElements = nbnElements;
							}

							// (* Allocating all second integral equation self-regular formulation displacement gradient related coefficients. *)
							// (* For boundary and internal collocation points. *) 
							// (* Loop on boundary elements which share regularizing point P. *)

							for (int nbes = 0; nbes < auxUkmNbnElements.size(); nbes++) {

								BemElement be = auxUkmNbnElements.get(nbes);										
								ElementNode nearestBoundaryElementNode = be.getIncidence().get(be.whichNode(nbn));						
								ArrayList<Integer> nbnExpEquations = nearestBoundaryElementNode.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();

								HashMap<String, IMatrix> displacementGradientMatrices = be.getDisplacementGradientMatrices(nbn);
								IMatrix mA = displacementGradientMatrices.get(BemElement.GRADIENT_A);
								IMatrix mB = displacementGradientMatrices.get(BemElement.GRADIENT_B);

								IMatrix mXP = am.getDisplacementGradientXMatrix(nbn.getPoint().getCoords());

								IMatrix mSXpA = (mS.mul2(mXP)).mul2(mA);
								IMatrix mSXxiA = mSX.mul2(mA);
								IMatrix mDNTA = (mDN.mul2(mT)).mul2(mA);
								IMatrix mRecoveryTA = mRecoveryT.mul2(mA);

								// (* Allocating second integral equation boundary coefficients. *)
								// (* For boundary and internal collocation points. *)
								for (int i = 0; i < ccpDIV; i++) {
									for (int r = 0; r < ccpDoF; r++) {

										double coefficient = mSXxiA.getElement(i, r) - mSXpA.getElement(i, r) - mDNTA.getElement(i, r);								
										coefficient = coefficient / auxUkmNbnElements.size();

										if (sharenbn) {	coefficient = coefficient + mRecoveryTA.getElement(i, r) / nbnElements.size(); }

										// --------------------------------------------------------------------------------------------------
										// (* Checking if the element node "alpha" has tractions prescribed in the "r" DOF direction. *)
										// --------------------------------------------------------------------------------------------------
										if (nearestBoundaryElementNode.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(r)) {
											// >> (* TRACTION PRESCRIBED. *)
											mBs.addElement(ccpDIVEquations.get(i) - 1, nbnExpEquations.get(r) - 1, coefficient);								
										} else {
											// >> (* TRACTION NOT PRESCRIBED. *)
											mAs.addElement(ccpDIVEquations.get(i) - 1, nbnEquations.get(r) - 1, coefficient);
										}
									}
								}

								for (int alpha = 0; alpha < be.getIncidence().size(); alpha++) {
									ElementNode nbenalpha = be.getIncidence().get(alpha);
									ArrayList<Integer> nbenalphaEqs = nbenalpha.getNodeValues(Node.EQUATIONS).getIntPointValue();
									ArrayList<Integer> nbenalphaExpEqs = nbenalpha.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();

									IMatrix mBalpha = new IMatrix(ccpDoF * ccpDoF, ccpDoF);
									mB.copySubMatrix(0, alpha * ccpDoF, mBalpha.getNumRow(), mBalpha.getNumCol(), 0, 0, mBalpha);							

									IMatrix mSXpB = (mS.mul2(mXP)).mul2(mBalpha);
									IMatrix mSXxiB = mSX.mul2(mBalpha);
									IMatrix mDNTB = (mDN.mul2(mT)).mul2(mBalpha);
									IMatrix mRecoveryTB = mRecoveryT.mul2(mBalpha);

									// (* Allocating second integral equation boundary coefficients. *)
									// (* For boundary and internal collocation points. *)
									for (int i = 0; i < ccpDIV; i++) {
										for (int r = 0; r < ccpDoF; r++) {

											double coefficient = mSXxiB.getElement(i, r) - mSXpB.getElement(i, r) - mDNTB.getElement(i, r);									
											coefficient = coefficient / auxUkmNbnElements.size();

											if (sharenbn) { coefficient = coefficient + mRecoveryTB.getElement(i, r) / nbnElements.size(); }

											// ----------------------------------------------------------------------------------------------
											// (* Checking if the element node "alpha"'s node is restrained in the "r" DOF direction. *)
											// ----------------------------------------------------------------------------------------------
											if (nbenalpha.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(r)) {
												// >> (* DISPLACEMENT PRESCRIBED. *)
												mBs.addElement(ccpDIVEquations.get(i) - 1, nbenalphaExpEqs.get(r) - 1, coefficient);
											} else {
												// >> (* DISPLACEMENT NOT PRESCRIBED. *)
												mAs.addElement(ccpDIVEquations.get(i) - 1, nbenalphaEqs.get(r) - 1, coefficient);
											}
										}
									}
								}
							}

						} else {

							// (* Cells *)
							// (* Evaluating the domain coefficients of the first and second integral equations. *)

							element.setCurrentBIE(BemElement.FIRST_BIE_CONTRIBUTION);
							IMatrix mRijk = element.getInternalElementContribution(ccp);

							element.setCurrentBIE(BemElement.SECOND_BIE_CONTRIBUTION);
							IMatrix mVeijkl = element.getInternalElementContribution(ccp);

							int iDIV = element.getAnalysisModel().getNumberOfDualInternalVariables();

							for (int i = 0; i < element.getIncidence().size(); i++) {

								// (* 'ccn' = current cell node. *)
								ElementNode ccn = element.getIncidence().get(i);
								ArrayList<Integer> ccnDIVEquations = ccn.getElementNodeValues(Node.DIVEQUATIONS).getIntPointValue();

								for (int r = 0; r < iDIV; r++) {

									// (* Allocating first integral equation domain coefficients. For boundary and internal collocation points. *)							
									for (int k = 0; k < ccpDoF; k++) {
										if (ccp.isInternal()) {
											mQidisp.addElement(ccpEquations.get(k) - 1, ccnDIVEquations.get(r) - 1, mRijk.getElement(k, iDIV * i + r));
										} else {									
											mQdisp.addElement(ccpEquations.get(k) - 1, ccnDIVEquations.get(r) - 1, mRijk.getElement(k, iDIV * i + r));
										}
									}

									// (* Allocating second integral equation domain coefficients. For boundary and internal collocation points. *)							
									for (int k = 0; k < ccpDIV; k++) {	
										mQs.addElement(ccpDIVEquations.get(k) - 1, ccnDIVEquations.get(r) - 1, mVeijkl.getElement(k, iDIV * i + r));								
									}
								}
							}
						}
					}
				}				

				// (* Allocating second integral equation initial field free-term coefficients. *).

				ArrayList<BemElement> cppInternalElements = ((BemModel) getModel()).getNodeInternalElements(ccp);
				for (int j = 0; j < cppInternalElements.size(); j++) {

					BemElement e = cppInternalElements.get(j);

					if (e.isActive()) {

						if (e.getFieldLabel().equals(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD) || e.getFieldLabel().equals(BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD)) {

							double aux = 0.0;
							if (ccp.isInternal()) { aux = 1.0; } else { aux = 0.5; }

							ElementNode elmNode = cppInternalElements.get(j).getIncidence().get(cppInternalElements.get(j).whichNode(ccp));
							ArrayList<Integer> ccnDIVEquations = elmNode.getElementNodeValues(Node.DIVEQUATIONS).getIntPointValue();

							FundamentalSolution fs = ((BemProblemDriver) getModel().getProblemDriver()).getFundamentalSolution();
							IMatrix mFreeTerm = fs.getSecondBIEFreeTerm(e.getInternalElementContributionFreeTermForSecondBIEKey(), ccp.getDgn().getMaterial().getMaterialValues());

							for (int i = 0; i < ccpDIV; i++) {
								for (int k = 0; k < ccpDIV; k++) {
									mQs.addElement(ccpDIVEquations.get(i) - 1, ccnDIVEquations.get(k) - 1, aux * mFreeTerm.getElement(i, k) / cppInternalElements.size());
								}
							}
						}
					}
				}				

				endSecondTimer();

			}
		}

		endFirstTimer("Assembled in ");

		setmNsAndmMs(mAdisp, mBdisp, mQdisp, mAidisp, mBidisp, mQidisp, mAs, mBs, mQs);

	}


	/** This method sets up the assembler mNs and mMs matrices.
	 * @param mAdisp The displacement BIE A matrix for the boundary unknowns.
	 * @param mBdisp The displacement BIE B matrix for the boundary unknowns.
	 * @param mQdisp The displacement BIE Q matrix for the boundary unknowns.
	 * @param mAidisp The displacement BIE A matrix for the internal points.
	 * @param mBidisp The displacement BIE B matrix for the internal points.
	 * @param mQidisp The displacement BIE Q matrix for the internal points.
	 * @param mAs The second BIE A matrix for the boundary and internal points.
	 * @param mBs The second BIE B matrix for the boundary and internal points.
	 * @param mQs The second BIE Q matrix for the boundary and internal points.
	 */
	public void setmNsAndmMs(IMatrix mAdisp, IMatrix mBdisp, IMatrix mQdisp,
			IMatrix mAidisp, IMatrix mBidisp, IMatrix mQidisp,
			IMatrix mAs, IMatrix mBs, IMatrix mQs) {

		startSecondTimer("\n\nInverting matrix A...");
		IMatrix ai = mAdisp.inverse();
		endSecondTimer();

		startSecondTimer("Allocating boundary values' N matrix...");
		IMatrix mNx = new IMatrix(ai.getNumRow(), ai.getNumCol());
		mNx.set(ai);
		mNx.mul(mBdisp);
		setmNx(mNx);
		endSecondTimer();

		startSecondTimer("Allocating boundary values' M matrix...");
		IMatrix mMx = new IMatrix(ai.getNumRow(), ai.getNumCol());
		mMx.set(ai);
		mMx.mul(mQdisp);
		setmMx(mMx);
		endSecondTimer();

		startSecondTimer("Allocating internal displacements' N matrix...");
		IMatrix mNui = new IMatrix(mAidisp.getNumRow(), mAidisp.getNumCol());
		mNui.set(mAidisp);
		mNui.mul(ai);
		mNui.mul(mBdisp);
		mNui.add(mBidisp);
		setmNui(mNui);
		endSecondTimer();

		startSecondTimer("Allocating internal displacements' M matrix...");
		IMatrix mMui = new IMatrix(mAidisp.getNumRow(), mAidisp.getNumCol());
		mMui.set(mAidisp);
		mMui.mul(ai);
		mMui.mul(mQdisp);
		mMui.add(mQidisp);
		setmMui(mMui);
		endSecondTimer();

		startSecondTimer("Allocating second BIE variables' N matrices...");
		IMatrix mNs = new IMatrix(mAs.getNumRow(), mAs.getNumCol());
		mNs.set(mAs);
		mNs.mul(ai);
		mNs.mul(mBdisp);
		mNs.add(mBs);
		setmNs(mNs);
		endSecondTimer();

		startSecondTimer("Allocating second BIE variables' M matrices...");
		IMatrix mMs = new IMatrix(mAs.getNumRow(), mAs.getNumCol());
		mMs.set(mAs);
		mMs.mul(ai);
		mMs.mul(mQdisp);
		mMs.add(mQs);		
		setmMs(mMs);
		endSecondTimer();

//		int iDIV = getModel().getGlobalAnalysisModel().getNumberOfDualInternalVariables();
//		int mReducedSize = ((BemModel) getModel()).getNumberOfActiveNodesWhichBelongToAInternalElement() * iDIV;
//		startSecondTimer("Allocating reduced BIE variables' in Mreduced matrix...");
//		IMatrix mMreduced = new IMatrix(mReducedSize, mReducedSize);
//		reducedMallocation(mMreduced, mMs);

	}

//	private void reducedMallocation(IMatrix mMreduced, IMatrix mMs) {		
//
//		ListIterator<Node> nodes = getModel().getNodesList().listIterator();
//		while (nodes.hasNext()) {
//			BemNode node = (BemNode) nodes.next();
//
//			if (node.isActive()) {
//
//				if (node.getNodeValues().containsKey(BemNode.NonLinearFieldEquations)) {			
//
//					ArrayList<Integer> nodeNonLinearFieldEq = node.getNodeValues(BemNode.NonLinearFieldEquations).getIntPointValue();
//					
//					ArrayList<Integer> nEquations = node.getNodeValues(Node.EQUATIONS).getIntPointValue();
//					
//					ArrayList<BemElement> nElements = ((BemModel) getModel()).getNodeInternalElements(node);
//					
//					ArrayList<Integer> ccnDIVEquations = ccn.getElementNodeValues(Node.DIVEQUATIONS).getIntPointValue();
//
//
//
//				}
//			}
//		}
//	}


	/** {@inheritDoc} */
	public void numberEquations() {

		BemNode node;
		BemElement element;
		ElementNode elmnode;

		int nunEqBoundaryDoF = 0;
		int nunExpEqBoundaryElementNodesDoF = 0;

		int nunBoundaryAndInternalDIV = 0;
		int nunExpEqDomainElementNodesDIV = 0;

		int nunEqInternalDoF = 0;

		int nunEqinitialFieldNodes = 0;

		ListIterator<Node> nodes = getModel().getNodesList().listIterator();
		while (nodes.hasNext()) {
			node = (BemNode) nodes.next();

			if (node.isActive()) {

				if (!node.isInternal()) {
					for (int i = 0; i < node.getNodeValues(Node.EQUATIONS).getSize(); i++) {
						nunEqBoundaryDoF++;
						node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, nunEqBoundaryDoF);
					}
				}

				if (node.isInternal()) {
					for (int i = 0; i < node.getNodeValues(Node.EQUATIONS).getSize(); i++) {
						nunEqInternalDoF++;
						node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, nunEqInternalDoF);
					}
				}				

				for (int j = 0; j < node.getNodeValues(Node.DIVEQUATIONS).getSize(); j++) {
					nunBoundaryAndInternalDIV++;
					node.getNodeValues(Node.DIVEQUATIONS).setPointValueAsInt(j, nunBoundaryAndInternalDIV);
				}

				if (node.getNodeValues().containsKey(BemNode.NON_LINEAR_FIELD_EQS)) {
					for (int j = 0; j < node.getNodeValues(BemNode.NON_LINEAR_FIELD_EQS).getSize(); j++) {
						nunEqinitialFieldNodes++;
						node.getNodeValues(BemNode.NON_LINEAR_FIELD_EQS).setPointValueAsInt(j, nunEqinitialFieldNodes);
					}
				}

			}
		}

		ListIterator<Element> elements = getModel().getElementsList().listIterator();
		while (elements.hasNext()) {
			element = (BemElement) elements.next();

			if (element.isActive()) {

				for (int i = 0; i < element.getIncidence().size(); i++) {
					elmnode = element.getIncidence().get(i);

					if (!element.isInternal()) {
						for (int j = 0; j < elmnode.getElementNodeValues(ElementNode.EQUATIONS).getSize(); j++) {
							nunExpEqBoundaryElementNodesDoF++;
							elmnode.getElementNodeValues(ElementNode.EQUATIONS).setPointValueAsInt(j, nunExpEqBoundaryElementNodesDoF);
						}
					}

					if (element.isInternal()) {
						for (int j = 0; j < elmnode.getElementNodeValues(ElementNode.DIVEQUATIONS).getSize(); j++) {
							nunExpEqDomainElementNodesDIV++;
							elmnode.getElementNodeValues(ElementNode.DIVEQUATIONS).setPointValueAsInt(j, nunExpEqDomainElementNodesDIV);
						}
					}

				}
			}
		}

		setiSizeEqBoundaryDoF(nunEqBoundaryDoF);
		setiSizeEqInternalDoF(nunEqInternalDoF);				

		setSizeOfXu(nunBoundaryAndInternalDIV);

		setiSizeExpEqBoundaryElementNodesDoF(nunExpEqBoundaryElementNodesDoF);
		setiSizeExpEqDomainElementNodesDIV(nunExpEqDomainElementNodesDIV);

	}

	/** {@inheritDoc} */
	public IVector setProportionalLoad() throws Exception {

		IVector p = new IVector(getSizeOfXu());

		p = getmNs().mul(getvY());

		p.scale(-1.0);

		return p;

	}

	/** {@inheritDoc} */	
	public IVector setProportionalLoad(double time) throws Exception {
		IVector efv = new IVector(this.getSizeOfXu());
		efv.zero();
		efv.mul(this.getmNs(), this.getvY());
		return efv;
	}

	/** {@inheritDoc} */	
	public IVector setConstantLoad() throws Exception {
		return this.setConstantLoad(0.0);
	}

	/** {@inheritDoc} */	
	public IVector setConstantLoad(double time) throws Exception {
		IVector efv = new IVector(this.getSizeOfXu());
		efv.zero();
		return efv;
	}



}