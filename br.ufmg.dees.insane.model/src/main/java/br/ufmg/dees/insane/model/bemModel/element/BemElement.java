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

package br.ufmg.dees.insane.model.bemModel.element;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.ListIterator;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.BemAnalysisModel;
import br.ufmg.dees.insane.analysisModel.BemPlateReissnerMindlin;
import br.ufmg.dees.insane.fundamentalSolution.FundamentalSolution;
import br.ufmg.dees.insane.fundamentalSolution.ReissnerMindlinPlate;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.bemModel.integration.BemSingularIntegrator;
import br.ufmg.dees.insane.model.bemModel.integration.Strongly1DGuiggianiCasalini;
import br.ufmg.dees.insane.model.bemModel.integration.Strongly2DGuiggianiGigante;
import br.ufmg.dees.insane.model.bemModel.integration.Weakly1DHuang;
import br.ufmg.dees.insane.model.bemModel.integration.Weakly2D3DLachatWatson;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.element.ParametricElement;
import br.ufmg.dees.insane.model.femModel.load.ElementLoad;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.femModel.shape.BH20;
import br.ufmg.dees.insane.model.femModel.shape.BH8;
import br.ufmg.dees.insane.model.femModel.shape.BL2;
import br.ufmg.dees.insane.model.femModel.shape.BL3;
import br.ufmg.dees.insane.model.femModel.shape.BQ4;
import br.ufmg.dees.insane.model.femModel.shape.BQ8;
import br.ufmg.dees.insane.model.femModel.shape.BU1;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.model.femModel.shape.SubElementable;
import br.ufmg.dees.insane.model.femModel.shape.T3;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;
import br.ufmg.dees.insane.util.pointValues.IntPointValues;
import br.ufmg.dees.insane.util.xfem.Segment;

/** A class representing a BEM elements (Domain or boundary).
 * @author Filipe Emanuel
 * @since April 2012 */
public class BemElement extends ParametricElement {

	private static final long serialVersionUID = 1L;	

	// (* The possible keys for (HashMap) matrices. *)
	// (* SR implies terms used for the SELF REGULAR formulation. *)

	public static final String FIRST_BIE_FIRST_KERNEL = "FIRST_BIE_FIRST_KERNEL";
	public static final String FIRST_BIE_SECOND_KERNEL = "FIRST_BIE_SECOND_KERNEL";
	public static final String FIRST_BIE_THIRD_KERNEL = "FIRST_BIE_THIRD_KERNEL";

	public static final String SECOND_BIE_FIRST_KERNEL = "SECOND_BIE_FIRST_KERNEL";
	public static final String SECOND_BIE_SECOND_KERNEL = "SECOND_BIE_SECOND_KERNEL";
	public static final String SECOND_BIE_THIRD_KERNEL = "SECOND_BIE_THIRD_KERNEL";

	public static final String SR_FIRST_BIE_SECOND_KERNEL = "SR_FIRST_BIE_SECOND_KERNEL";
	public static final String SR_SECOND_BIE_SECOND_KERNEL = "SR_SECOND_BIE_SECOND_KERNEL";
	public static final String SR_NORMAL_SECOND_BIE_FIRST_KERNEL = "SR_NORMAL_SECOND_BIE_FIRST_KERNEL";
	public static final String SR_COORDINATE_SECOND_BIE_SECOND_KERNEL = "SR_COORDINATE_SECOND_BIE_SECOND_KERNEL";	

	// (* Displacement gradient matrices. *)

	public static final String GRADIENT_A = "GRADIENT_A";
	public static final String GRADIENT_B = "GRADIENT_B";
	public static final String GRADIENT_C = "GRADIENT_C";

	// (* This element singular integrations techniques. *)

	private BemSingularIntegrator intWeaklySingular;
	private BemSingularIntegrator intStronglySingular;

	// --------------------------------------------------------------------

	private boolean internal = false;
	private boolean active = false;

	private String fieldLabel;

	private int currentBieFieldFundSol;
	private BemSingularIntegrator currentBieSingularIntegrator;

	// (* Possible internal field labels. *)

	public static final String PRESCRIBED_DUAL_VARIABLE_FIELD = "PRESCRIBED_DUAL_VARIABLE_FIELD";
	public static final String PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD = "PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD";
	public static final String PRESCRIBED_INTERNAL_VARIABLE_FIELD = "PRESCRIBED_INTERNAL_VARIABLE_FIELD";

	public static final String INITIAL_FIELD = "INITIAL_FIELD";

	// --------------------------------------------------------------------

	public static final String FIRST_BIE_CONTRIBUTION = "FIRST_BIE_CONTRIBUTION";
	public static final String SECOND_BIE_CONTRIBUTION = "SECOND_BIE_CONTRIBUTION";




	/** @param fieldLabel The label to be set. */
	public void setFieldLabel(String fieldLabel) { this.fieldLabel = fieldLabel; }

	/** @return The element's fieldLabel*/
	public String getFieldLabel() { return fieldLabel; }

	/** @return The element's firstBieFieldFundSol. */
	public int getCurrentFieldFundSol() { return currentBieFieldFundSol; }

	/** @return The element's firstBieSingularIntegrator. */
	public BemSingularIntegrator getCurrentSingularIntegrator() { return currentBieSingularIntegrator; }

	// --------------------------------------------------------------------

	/** Gets the second BIE free term fundamental solution key for the current field.
	 * @return The second BIE free term fundamental solution key for the current field. */
	public int getInternalElementContributionFreeTermForSecondBIEKey() {

		String secondBIELabel = ((BemProblemDriver) this.getProblemDriver()).getSecondBIEVariableLabel();

		if (fieldLabel.equals(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD)) {
			if (secondBIELabel.equals(Degeneration.DIVAR)) { return FundamentalSolution.F; }
			if (secondBIELabel.equals(Degeneration.IVAR)) { return FundamentalSolution.FE; }
		}
		if (fieldLabel.equals(BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD)) {
			if (secondBIELabel.equals(Degeneration.DIVAR)) { return FundamentalSolution.H; }
			if (secondBIELabel.equals(Degeneration.IVAR)) { return FundamentalSolution.HE; }
		}
		if (fieldLabel.equals(BemElement.INITIAL_FIELD)) {
			BemProblemDriver pd = (BemProblemDriver) this.getProblemDriver();
			if (pd.getInitialFieldLabel().equals(Degeneration.DIVAR)) {
				if (secondBIELabel.equals(Degeneration.DIVAR)) { return FundamentalSolution.F; }
				if (secondBIELabel.equals(Degeneration.IVAR)) { return FundamentalSolution.FE; }
			}
			if (pd.getInitialFieldLabel().equals(Degeneration.IVAR)) {
				if (secondBIELabel.equals(Degeneration.DIVAR)) { return FundamentalSolution.H; }
				if (secondBIELabel.equals(Degeneration.IVAR)) { return FundamentalSolution.HE; }
			}
		}

		throw new UnsupportedOperationException("Undefined free term fundamental solution for the second BIE.");
	}

	/** Sets the current BIE information.
	 * @param currentBie The current BIE key. */
	public void setCurrentBIE(String currentBie) {

		int nNaturalCoords = this.getShape().getNumberOfNaturalCoords();
		int domain = this.getAnalysisModel().getDominion();

		if (currentBie.equals(BemElement.FIRST_BIE_CONTRIBUTION)) {
			currentBieFieldFundSol = getFirstBIEFundamentalSolutionsKeys();
			String firstSing = getElementIntegrationSingularity(currentBieFieldFundSol, nNaturalCoords);			
			currentBieSingularIntegrator = BemSingularIntegrator.createInstance(firstSing, nNaturalCoords, domain);			
		}

		if (currentBie.equals(BemElement.SECOND_BIE_CONTRIBUTION)) {			
			currentBieFieldFundSol = getSecondBIEFundamentalSolutionsKeys();
			String secondSing = getElementIntegrationSingularity(currentBieFieldFundSol, nNaturalCoords);			
			currentBieSingularIntegrator = BemSingularIntegrator.createInstance(secondSing, nNaturalCoords, domain);		
		}

	}

	/** Gets the first BIE fundamental solution key for the current field.
	 * @return The first BIE fundamental solution key for the current field. */
	private int getFirstBIEFundamentalSolutionsKeys() {

		if (fieldLabel.equals(BemElement.PRESCRIBED_DUAL_VARIABLE_FIELD)) {
			if (getAnalysisModel() instanceof BemPlateReissnerMindlin) {
				return ReissnerMindlinPlate.U3;
			} else {
				return FundamentalSolution.U;
			}
		}
		if (fieldLabel.equals(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD)) { return FundamentalSolution.E; }
		if (fieldLabel.equals(BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD)) { return FundamentalSolution.R; }
		if (fieldLabel.equals(BemElement.INITIAL_FIELD)) {
			BemProblemDriver pd = (BemProblemDriver) this.getProblemDriver();
			if (pd.getInitialFieldLabel().equals(Degeneration.DIVAR)) { return FundamentalSolution.E; }
			if (pd.getInitialFieldLabel().equals(Degeneration.IVAR)) { return FundamentalSolution.R; }
		}

		throw new UnsupportedOperationException("Undefined fundamental solution for the first BIE.");

	}

	/** Gets the second BIE fundamental solution key for the current field.
	 * @return The second BIE fundamental solution key for the current field. */
	private int getSecondBIEFundamentalSolutionsKeys() {

		BemProblemDriver pd = (BemProblemDriver) this.getProblemDriver();

		if (pd.getSecondBIEVariableLabel().equals(Degeneration.DIVAR)) {
			if (fieldLabel.equals(BemElement.PRESCRIBED_DUAL_VARIABLE_FIELD)) { return FundamentalSolution.D; }
			if (fieldLabel.equals(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD)) { return FundamentalSolution.W; }
			if (fieldLabel.equals(BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD)) { return FundamentalSolution.V; }
			if (fieldLabel.equals(BemElement.INITIAL_FIELD)) {
				if (pd.getInitialFieldLabel().equals(Degeneration.DIVAR)) { return FundamentalSolution.W; }
				if (pd.getInitialFieldLabel().equals(Degeneration.IVAR)) { return FundamentalSolution.V; }
			}
		}

		if (pd.getSecondBIEVariableLabel().equals(Degeneration.IVAR)) {
			if (fieldLabel.equals(BemElement.PRESCRIBED_DUAL_VARIABLE_FIELD)) { return FundamentalSolution.DE; }
			if (fieldLabel.equals(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD)) { return FundamentalSolution.WE; }
			if (fieldLabel.equals(BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD)) { return FundamentalSolution.VE; }
			if (fieldLabel.equals(BemElement.INITIAL_FIELD)) {
				if (pd.getInitialFieldLabel().equals(Degeneration.DIVAR)) { return FundamentalSolution.WE; }
				if (pd.getInitialFieldLabel().equals(Degeneration.IVAR)) { return FundamentalSolution.VE; }
			}
		}

		throw new UnsupportedOperationException("Undefined fundamental solution for the second BIE.");

	}	

	/** Gets the element singularity for given fundamental solution.
	 * @param key A fundamental solution key.
	 * @param nNaturalCoords Number of natural coordinates used for discretization.
	 * @return The element singularity. */
	private String getElementIntegrationSingularity(int key, int nNaturalCoords) {

		int order = ((BemProblemDriver) this.getProblemDriver()).getFundamentalSolution().getKernelSingularityOrder(key);
		String sing = null;

		switch (nNaturalCoords) {
		case 0: // (* Singular integration not defined for one node elements. *)
			break;
		case 1:
			switch (order) {
			case 1: sing = BemSingularIntegrator.WEAKLY_SINGULAR; break;
			case 2: sing = BemSingularIntegrator.STRONGLY_SINGULAR; break;
			default: throw new UnsupportedOperationException("Undefined type of singularity.");
			}
			break;
		case 2:
			switch (order) {
			case 1: sing = BemSingularIntegrator.WEAKLY_SINGULAR; break; // yet to check!
			case 2: sing = BemSingularIntegrator.WEAKLY_SINGULAR; break;
			case 3: sing = BemSingularIntegrator.STRONGLY_SINGULAR; break;
			default: throw new UnsupportedOperationException("Undefined type of singularity.");
			}
			break;
		case 3:
			switch (order) {
			case 3: sing = BemSingularIntegrator.WEAKLY_SINGULAR; break;
			case 4: sing = BemSingularIntegrator.STRONGLY_SINGULAR; break;
			default: throw new UnsupportedOperationException("Undefined type of singularity.");
			}
			break;
		default:
			throw new UnsupportedOperationException("Too many natural coordinates.");
		}

		return sing;

	}

	/** Gets the number of equations per node for the current field.
	 * @return The number of equations per node for the current field. */
	public int getNumberOfEquationsForInternalElementNodes() {

		if (fieldLabel.equals(BemElement.PRESCRIBED_DUAL_VARIABLE_FIELD)) {
			return this.getAnalysisModel().getDOFLabels().getSize();
		}

		if (fieldLabel.equals(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD)) {
			return this.getAnalysisModel().getNumberOfDualInternalVariables();
		}

		if (fieldLabel.equals(BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD)) {
			return this.getAnalysisModel().getNumberOfInternalVariables();
		}

		if (fieldLabel.equals(BemElement.INITIAL_FIELD)) {
			BemProblemDriver pd = (BemProblemDriver) this.getProblemDriver();
			if (pd.getInitialFieldLabel().equals(Degeneration.DIVAR)) {
				return this.getAnalysisModel().getNumberOfDualInternalVariables();
			}
			if (pd.getInitialFieldLabel().equals(Degeneration.IVAR)) {
				return this.getAnalysisModel().getNumberOfInternalVariables();
			}
		}

		throw new UnsupportedOperationException("Undefined fundamental solution for the first BIE.");

	}

	// --------------------------------------------------------------------

	/** Get if this element is internal or not.
	 *  @return This element internal status (true/false). */	
	public boolean isInternal() { return internal; }

	/** Set this element internal status (true/false).
	 *  @param internal The boolean value to be set. */	
	public void setInternal(boolean internal) { this.internal = internal; }

	/** Get if this element is active-to-be-taken-into-account or not.
	 *  @return This element internal status (true/false). */
	public boolean isActive() { return active; }

	/** Set this element active-to-be-taken-into-account status (true/false).
	 * *  @param internal The boolean value to be set. */
	public void setActive(boolean internal) { this.active = internal; }

	// --------------------------------------------------------------------

	/** Init for a internal elements. */
	public void setElementPrescribedConditionsOnMapElementNodesMap() {

		if (this.isActive()) {	

			if (!this.isInternal()) {

				for (int i = 0; i < this.getIncidence().size(); i++) {

					ElementNode elmnode = this.getIncidence().get(i);
					BemNode node = (BemNode) elmnode.getNode();

					for (int j = 0; j < node.getNumberOfDegreesOfFreedom(); j++) {

						if (elmnode.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(j)) {

							double dt = 0;

							if (this.getElementValues().containsKey(Element.LINE_DUAL_VARIABLE))	{
								@SuppressWarnings("unchecked")
								ElementLoad eload = ((ArrayList<ElementLoad>) this.getElementValues().get(Element.LINE_DUAL_VARIABLE)).get(0);
								PointLoad pload = eload.getPointLoadsList().get(i);
								dt = pload.getLoad(j);
							}

							elmnode.getElementNodeValues(ElementNode.DUAL_VARIABLE).setPointValueAsDouble(j, dt);

						}
					}
				}
			}

			if (this.isInternal()) {


				for (int i = 0; i < this.getIncidence().size(); i++) {

					ElementNode elmnode = this.getIncidence().get(i);

					elmnode.getElementNodeValues().put(fieldLabel, new DoublePointValues());

					if (this.getElementValues().containsKey(Element.LINE_DUAL_VARIABLE)) {

						@SuppressWarnings("unchecked")
						ElementLoad eload = ((ArrayList<ElementLoad>) this.getElementValues().get(Element.LINE_DUAL_VARIABLE)).get(0);
						PointLoad pload = eload.getPointLoadsList().get(i);

						for (int j = 0; j < pload.getSize(); j++) {
							elmnode.getElementNodeValues(fieldLabel).addPointValue(pload.getLoad(j));
						}
					}
				}
			}
		}
	}

	/** Gets the element node internal element field.
	 * Attention! If the field value is not in the ElementNode map, the same field is searched in the BemNode map.
	 * So mind to erased unwanted fields in the BemNode / ElementNode maps.
	 * @param elmnode The element node.
	 * @return The element node internal element field. */
	public ArrayList<Double> getElementNodeInternalElementField(ElementNode elmnode) {

		// (* Attention! If the field value is not in the ElementNode map, the same field is searched in the BemNode map.
		// So mind to erased unwanted fields in the BemNode map. *)

		ArrayList<Double> dpv = null;
		if (elmnode.getElementNodeValues().containsKey(fieldLabel)) {			
			dpv = elmnode.getElementNodeValues(fieldLabel).getDoublePointValue();			
		} else if (elmnode.getNode().getNodeValues().containsKey(fieldLabel)) {			
			dpv = elmnode.getNode().getNodeValues(fieldLabel).getDoublePointValue();			
		}

		return dpv;

	}

	// --------------------------------------------------------------------

	/** Init for a internal elements. */
	public void initInternalElement() {

		int nSize = getNumberOfEquationsForInternalElementNodes();

		for (int n = 0; n < this.getIncidence().size(); n++) {
			IntPointValues equations = new IntPointValues();
			IntPointValues divEquations = new IntPointValues();
			for (int k = 0; k < nSize; k++) {
				equations.addPointValue(0);
				divEquations.addPointValue(0);
			}
			this.getIncidence().get(n).getElementNodeValues().put(ElementNode.EQUATIONS, equations);
			this.getIncidence().get(n).getElementNodeValues().put(ElementNode.DIVEQUATIONS, divEquations);
		}

	}

	/** {@inheritDoc} */
	public void init() {

		if (this.isActive()) {

			Shape shape = this.getShape();

			// Yet to see a nice place to put this initialization!!		
			BemSingularIntegrator w1D = new Weakly1DHuang();		
			BemSingularIntegrator s1D = new Strongly1DGuiggianiCasalini();
			BemSingularIntegrator s2D = new Strongly2DGuiggianiGigante();
			BemSingularIntegrator w2D3D = new Weakly2D3DLachatWatson();

			if (!this.isInternal()) {

				if (shape instanceof BL2 || shape instanceof BL3) {
					this.setIntWeaklySingular(w1D);
					this.setIntStronglySingular(s1D);
				} else if (shape instanceof BQ4 || shape instanceof BQ8 || shape instanceof T3) {
					this.setIntWeaklySingular(w2D3D);
					this.setIntStronglySingular(s2D);
				} else {
					throw new UnsupportedOperationException("Could not instantiate integration technique for boundary element!");
				}

				// (* Initializing the ElementNode equations keys. *)

				for (int n = 0; n < this.getIncidence().size(); n++) {

					DoublePointValues dualVar = new DoublePointValues();
					IntPointValues equations = new IntPointValues();

					for (int k = 0; k < this.getAnalysisModel().getDOFLabels().getSize(); k++) {
						dualVar.addPointValue(0.0);
						equations.addPointValue(0);						
					}

					this.getIncidence().get(n).getElementNodeValues().put(ElementNode.EQUATIONS, equations);
					this.getIncidence().get(n).getElementNodeValues().put(ElementNode.DUAL_VARIABLE, dualVar);

				}			

			} else {

				initInternalElement();

			}
		}

	}

	/** Initializes the lambda values considering the element to be continuous, i.e. lambda values = 1.0. */
	public void initDefaultLambdaValues() {

		Shape shape = this.getShape();

		if (this.getElementValues().get(Element.LAMBDA) == null) {
			double[] lb = null;
			if (shape instanceof BL2 || shape instanceof BL3) {
				lb = new double[2];
				for (int i = 0; i < 2; i++) { lb[i] = 1.0; }
			} else if (shape instanceof BQ4 || shape instanceof BQ8 || shape instanceof T3) {
				lb = new double[4];
				for (int i = 0; i < 4; i++) { lb[i] = 1.0; }
			} else if (shape instanceof BH8 || shape instanceof BH20) {
				lb = new double[8];
				for (int i = 0; i < 8; i++) { lb[i] = 1.0; }
			}
			this.getElementValues().put(Element.LAMBDA, lb);
		}

	}

	/** Get the element's shift lambda.
	 * @return The element's shift lambda. */
	public double[] getShiftLambda() {
		return (double []) this.getElementValues(Element.LAMBDA);
	}

	/** Evaluate the minimum distance between this element and the given node. 
	 * @param node A node.
	 * @return The smallest distance between this element and the given node. */
	public double getMinDistance(Node node) {

		int iDim = this.getShape().getNumberOfNaturalCoords();

		//System.out.println("\n\n" + node.getLabel() + "-" + this.getLabel());
		double[] naturalGaussCoords = new double[iDim];		
		IPoint3d cartesianGaussPoint = new IPoint3d(this.getCartesianPointCoords(naturalGaussCoords).toDoubleArray());

		double dR1 = node.getPoint().distance(cartesianGaussPoint);
		IVector dL = getElementLength();

		int ratio = 0;

		for (int i = 0; i < dL.getSize(); i++) {
			double aux = (dR1 - dL.getElement(i) / 2) / dL.getElement(i);
			if (aux > 4.0) {
				ratio++;
			}
		}

		if (ratio == dL.getSize()) {
			//System.out.print("\n" + node.getLabel() + "-" + this.getLabel() + "It.NOT.needed");
			return (dR1 - dL.getElement(0) / 2);			
		} else {
			//System.out.print("\n" + node.getLabel() + "-" + this.getLabel() + "It.needed");
			return 0.0;
		}

	}

	/** Get the Cartesian Coordinates of the point defined by the given natural coords.
	 * @param point the given natural coords.
	 * @return A IVector containing the respective Cartesian coordinates.
	 * @param lb The shift parameter. */ 
	public IVector getCartesianPointCoords(double[] point, double [] lb) {
		IMatrix matrixN = this.getAnalysisModel().getGeometricOperator(this.getShape().getShapeFunction(point, this.getCartesianNodalCoordsMatrix(), lb));
		IVector pointCoords = new IVector(matrixN.getNumRow());
		pointCoords.mul(matrixN, this.getCartesianNodalCoordsVector());
		return pointCoords;
	}

	/** Get the value of the outward normal of the boundary of the corresponding BemNode considering this element.
	 * @param n A BemNode
	 * @return A IVector containing the values of the outward normal. */ 
	public IVector getNodeNormal(BemNode n) {	

		int loc = whichNode(n);

		IMatrix nodalnaturalCoords = this.getShape().getNaturalNodalCoords();		
		double[] naturalCoords = new double[nodalnaturalCoords.getNumRow()];		
		for (int i = 0; i < naturalCoords.length; i++) {
			naturalCoords [i] = nodalnaturalCoords.getElement(i, loc);
		}	

		double[] lb = this.getShiftLambda();

		IMatrix cartesianNodalCoordsMatrix = this.getLocalCartesianNodalCoordsMatrix();
		IMatrix derivedShapeFunction = this.getShape().getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix, lb);

		return this.getNormal(derivedShapeFunction, cartesianNodalCoordsMatrix);

	}

	/** Get the value of the outward normal.
	 * @param derivedShapeFunction The derivative of the shape function at the desired point.
	 * @param cartesianNodalCoordsMatrix The matrix containing nodal coordinates in Cartesian system.
	 * @return A IVector containing the values of the outward normal. */ 
	public IVector getNormal(IMatrix derivedShapeFunction, IMatrix cartesianNodalCoordsMatrix) {

		int numNaturalCoords = this.getShape().getNumberOfNaturalCoords();
		int dominion = this.getAnalysisModel().getDominion();

		switch (numNaturalCoords) {

		case 0:
			switch (dominion) {
			case 2: return new IVector(2);
			case 3: return new IVector(3);
			default: throw new UnsupportedOperationException("\nUndefined dominion for outward normal evaluation. \n\n");
			}
		case 1:
			switch (dominion) {
			case 2:

				IMatrix tangentVectors = derivedShapeFunction.mul2(cartesianNodalCoordsMatrix);
				IVector vNormal = new IVector(2);
				vNormal.setElement(0, tangentVectors.getElement(0, 1));
				vNormal.setElement(1, -tangentVectors.getElement(0, 0));
				vNormal.scale(1 / vNormal.norm());
				return vNormal;

			case 3: return new IVector(3);
			default: throw new UnsupportedOperationException("\nUndefined dominion for outward normal evaluation. \n\n");
			}
		case 2:
			switch (dominion) {
			case 2: return new IVector(2);
			case 3:

				IMatrix tangentVectors = derivedShapeFunction.mul2(cartesianNodalCoordsMatrix);
				IVector vNormal = new IVector(3);
				IVector tg1 = new IVector(3); tangentVectors.getRow(0, tg1);
				IVector tg2 = new IVector(3); tangentVectors.getRow(1, tg2);
				vNormal.cross(tg1, tg2);
				vNormal.scale(1 / vNormal.norm());
				return vNormal;

			default: throw new UnsupportedOperationException("\nUndefined dominion for outward normal evaluation. \n\n");
			}
		case 3:
			switch (dominion) {
			case 2: return new IVector(2);
			case 3: return new IVector(3);
			default: throw new UnsupportedOperationException("\nUndefined dominion for outward normal evaluation. \n\n");
			}
		default:  throw new UnsupportedOperationException("\nUndefined number of natural coordinates for outward normal evaluation. \n\n");			
		}

	}

	/** Get the angle between the outward normal of the boundary of the corresponding BemNode considering  the elements given.
	 * @param n A BemNode.
	 * @param elements A ArrayList with BemElement.
	 * @return A IVector containing the values of the outward normal. */ 
	public double getAngleBetweenElementsOutwardNormalVectors(BemNode n, ArrayList<BemElement> elements) {

		double dTheta = 0.0;

		if (elements.size() == 2) {

			BemElement b0 = elements.get(0); b0.initDefaultLambdaValues();
			BemElement b1 = elements.get(1); b1.initDefaultLambdaValues();

			IVector vNormalb0 = b0.getNodeNormal(n);
			IVector vNormalb1 = b1.getNodeNormal(n);

			double dThetab0 = Math.atan2(vNormalb0.getElement(1), vNormalb0.getElement(0));
			double dThetab1 = Math.atan2(vNormalb1.getElement(1), vNormalb1.getElement(0));

			dTheta = dThetab1 - dThetab0;
			if ((Math.abs(dTheta) - Math.PI) > 1.0E-6) {
				if (dTheta >= 0.0) {
					dTheta = dTheta - 2.0 * Math.PI;
				} else {
					dTheta = dTheta + 2.0 * Math.PI;
				}
			}
		}

		if (elements.size() > 2) { throw new UnsupportedOperationException("\nOperation not defined.\n\n"); }

		return dTheta;

	}


	/** Evaluate the displacement gradient at given boundary node.
	 * @param nbn A boundary node.
	 * @return A IVector containing the displacement gradient values.*/
	public IVector getDisplacementGradient(BemNode nbn) {

		int iDoF = nbn.getNumberOfDegreesOfFreedom();
		ElementNode nbnElementNode = this.getIncidence().get(this.whichNode(nbn));

		HashMap<String, IMatrix> displacementGradientMatrices = this.getDisplacementGradientMatrices(nbn);
		IMatrix mAij = displacementGradientMatrices.get(BemElement.GRADIENT_A);
		IMatrix mBija = displacementGradientMatrices.get(BemElement.GRADIENT_B);

		IVector dGrad = new IVector(iDoF * iDoF);

		for (int i = 0; i < iDoF * iDoF; i++) {
			for (int j = 0; j < iDoF; j++) {

				double dAij = mAij.getElement(i, j);
				double dtj = nbnElementNode.getElementNodeValues(ElementNode.DUAL_VARIABLE).getDoublePointValue(j);
				dGrad.addElement(i, dAij * dtj);

				for (int alpha = 0; alpha < this.getShape().getNumberOfNodes(); alpha++) {

					double dBija = mBija.getElement(i, iDoF * alpha + j);
					double duja = this.getIncidence().get(alpha).getNode().getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(j);
					dGrad.addElement(i, dBija * duja);	

				}
			}
		}

		return dGrad;

	}

	/** Evaluate the displacement gradient at given boundary node.
	 * @param nbn A boundary node.
	 * @return A IMatrix containing the gradient values.*/
	public HashMap<String, IMatrix> getDisplacementGradientMatrices(BemNode nbn) {

		int iDoF = nbn.getNumberOfDegreesOfFreedom();
		int loc = this.whichNode(nbn);
		int iNodesPerElem = this.getShape().getNumberOfNodes();

		BemAnalysisModel analysisModel = (BemAnalysisModel) this.getAnalysisModel();
		HashMap<String, Double> matValues = nbn.getDgn().getMaterial().getMaterialValues();

		IMatrix nodalnaturalCoords = this.getShape().getNaturalNodalCoords();		
		double[] naturalCoords = new double[nodalnaturalCoords.getNumRow()];		
		for (int i = 0; i < naturalCoords.length; i++) {
			naturalCoords [i] = nodalnaturalCoords.getElement(i, loc);
		}	

		double[] lb = this.getShiftLambda();		
		IMatrix cartesianNodalCoordsMatrix = this.getLocalCartesianNodalCoordsMatrix();
		IMatrix derivedShapeFunction = this.getShape().getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix, lb);
		IVector normal = this.getNormal(derivedShapeFunction, cartesianNodalCoordsMatrix);

		IMatrix mAkmi = analysisModel.getDisplacementGradientAMatrix(matValues);
		IMatrix mBkmia = analysisModel.getDisplacementGradientBMatrix(matValues, derivedShapeFunction, cartesianNodalCoordsMatrix);

		IMatrix mLij = analysisModel.getLocalSystemRotationLMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix, normal);

		IMatrix mArsj = new IMatrix(mAkmi.getNumRow(), mAkmi.getNumCol());
		IMatrix mNsBrsj = new IMatrix(mBkmia.getNumRow(), mBkmia.getNumCol());		

		for (int r = 0; r < iDoF; r++) {
			for (int s = 0; s < iDoF; s++) {
				for (int k = 0; k < iDoF; k++) {
					for (int m = 0; m < iDoF; m++) {
						for (int i = 0; i < iDoF; i++) {
							for (int j = 0; j < iDoF; j++) {

								double dLkr = mLij.getElement(k, r);
								double dLms = mLij.getElement(m, s);
								double dLij = mLij.getElement(i, j);
								
								double dAkmi = mAkmi.getElement(iDoF * k + m, i);
								mArsj.addElement(iDoF * r + s, j, dLkr * dLms * dAkmi * dLij);

								for (int alpha = 0; alpha < iNodesPerElem; alpha++) {
									double dBkmia = mBkmia.getElement(iDoF * k + m, iDoF * alpha + i);
									mNsBrsj.addElement(iDoF * r + s, iDoF * alpha + j, dLkr * dLms * dBkmia * dLij);
								}

							}
						}
					}
				}
			}
		}

		HashMap<String, IMatrix> displacementGradientMatrices = new HashMap<String, IMatrix>();
		displacementGradientMatrices.put(BemElement.GRADIENT_A, mArsj);
		displacementGradientMatrices.put(BemElement.GRADIENT_B, mNsBrsj);

		return displacementGradientMatrices;

	}

	/** Get the value of the tractions of the boundary of the corresponding BemNode considering this element.
	 * @param n A BemNode
	 * @return A IVector containing the values of the tractions. */
	public IVector getNodeTraction(BemNode n) {		
		int iDoF = n.getNumberOfDegreesOfFreedom();
		int loc = whichNode(n);		
		IVector vTractions = new IVector(iDoF);				
		for (int i = 0; i < iDoF; i++) {					
			vTractions.setElement(i, this.getIncidence().get(loc).getElementNodeValues(ElementNode.DUAL_VARIABLE).getDoublePointValue(i));					
		}			

		return vTractions;

	}

	/** Evaluate the length of this element.
	 * @return The length of this element. */
	public IVector getElementLength() {

		if (this.getShape() instanceof BU1) {

			IVector vLength = new IVector(1);
			vLength.setElement(0, 0);
			return vLength;

		} else if (this.getShape() instanceof BL2) {

			IVector vLength = new IVector(1);
			double distance = getIncidence().get(0).getNode().getPoint().distance(getIncidence().get(1).getNode().getPoint());
			vLength.setElement(0, distance);
			return vLength;

		} else if (this.getShape() instanceof BL3) {

			IVector vLength = new IVector(1);
			double distance = getIncidence().get(0).getNode().getPoint().distance(getIncidence().get(2).getNode().getPoint()) + getIncidence().get(2).getNode().getPoint().distance(getIncidence().get(1).getNode().getPoint());
			vLength.setElement(0, distance);
			return vLength;

		} else if (this.getShape() instanceof BQ4) {

			double distance1 = 0;
			double distance2 = 0;

			IVector vLength = new IVector(2);

			distance1 = getIncidence().get(0).getNode().getPoint().distance(getIncidence().get(1).getNode().getPoint());
			distance2 = getIncidence().get(3).getNode().getPoint().distance(getIncidence().get(2).getNode().getPoint());

			if (distance1 > distance2) {
				vLength.setElement(0, distance1);
			} else {
				vLength.setElement(0, distance2);
			}

			distance1 = getIncidence().get(0).getNode().getPoint().distance(getIncidence().get(3).getNode().getPoint());
			distance2 = getIncidence().get(1).getNode().getPoint().distance(getIncidence().get(2).getNode().getPoint());

			if (distance1 > distance2) {
				vLength.setElement(1, distance1);
			} else {
				vLength.setElement(1, distance2);
			}

			return vLength;

		} else if (this.getShape() instanceof T3) {

			double distance1 = 0;
			double distance2 = 0;
			double distance3 = 0;

			IVector vLength = new IVector(2);

			distance1 = getIncidence().get(0).getNode().getPoint().distance(getIncidence().get(1).getNode().getPoint());
			distance2 = getIncidence().get(0).getNode().getPoint().distance(getIncidence().get(2).getNode().getPoint());
			distance3 = getIncidence().get(1).getNode().getPoint().distance(getIncidence().get(2).getNode().getPoint());

			if (distance1 > distance2) {
				if (distance1 > distance3) {
					vLength.setElement(0, distance1);
				} else {
					vLength.setElement(0, distance3);
				}
			} else {
				if (distance2 > distance3) {
					vLength.setElement(0, distance2);
				} else {
					vLength.setElement(0, distance3);
				}
			}

			return vLength;

		} else if (this.getShape() instanceof BQ8) {			

			double distance1 = 0;
			double distance2 = 0;

			IVector vLength = new IVector(2);

			distance1 = getIncidence().get(0).getNode().getPoint().distance(getIncidence().get(4).getNode().getPoint()) + getIncidence().get(4).getNode().getPoint().distance(getIncidence().get(1).getNode().getPoint());
			distance2 = getIncidence().get(3).getNode().getPoint().distance(getIncidence().get(6).getNode().getPoint()) + getIncidence().get(6).getNode().getPoint().distance(getIncidence().get(2).getNode().getPoint());

			if (distance1 > distance2) {
				vLength.setElement(0, distance1);
			} else {
				vLength.setElement(0, distance2);
			}

			distance1 = getIncidence().get(0).getNode().getPoint().distance(getIncidence().get(7).getNode().getPoint()) + getIncidence().get(7).getNode().getPoint().distance(getIncidence().get(3).getNode().getPoint());
			distance2 = getIncidence().get(1).getNode().getPoint().distance(getIncidence().get(5).getNode().getPoint()) + getIncidence().get(5).getNode().getPoint().distance(getIncidence().get(2).getNode().getPoint());

			if (distance1 > distance2) {
				vLength.setElement(1, distance1);
			} else {
				vLength.setElement(1, distance2);
			}

			return vLength;

		} else {

			return null;
		}

	}

	/** {@inheritDoc} */
	public IMatrix getNodalPointInternalVariables() {

		int iNoDIV = this.getAnalysisModel().getNumberOfDualInternalVariables();
		int iNoInc = this.getIncidence().size();		

		IMatrix nodalInternalVar = new IMatrix(iNoDIV, iNoInc);

		for (int i = 0; i < iNoInc; i++) {

			ElementNode elementNode = this.getIncidence().get(i);
			BemNode node = (BemNode) elementNode.getNode();

			IVector nodalInternalVariables = new IVector(iNoDIV);
			if (node.getDgn().getRepresentation().getPreviousVariables().containsKey(Degeneration.IVAR)) {
				nodalInternalVariables = (IVector) node.getDgn().getRepresentation().getPreviousVariables(Degeneration.IVAR);
			}

			for (int j = 0; j < iNoDIV; j++) {
				double value = nodalInternalVariables.getElement(j);
				nodalInternalVar.setElement(j, i, value);				
			}
		}

		return nodalInternalVar;

	}

	/** {@inheritDoc} */
	public IMatrix getNodalPointDualInternalVariables() throws Exception {

		int iNoDIV = this.getAnalysisModel().getNumberOfDualInternalVariables();
		int iNoInc = this.getIncidence().size();		

		IMatrix nodalDualInternalVar = new IMatrix(iNoDIV, iNoInc);

		for (int i = 0; i < iNoInc; i++) {

			ElementNode elementNode = this.getIncidence().get(i);
			BemNode node = (BemNode) elementNode.getNode();

			IVector nodalDualInternalVariables = new IVector(iNoDIV);
			if (node.getDgn().getRepresentation().getPreviousVariables().containsKey(Degeneration.DIVAR)) {
				nodalDualInternalVariables = (IVector) node.getDgn().getRepresentation().getPreviousVariables(Degeneration.DIVAR);
			}

			for (int j = 0; j < iNoDIV; j++) {
				double value = nodalDualInternalVariables.getElement(j);
				nodalDualInternalVar.setElement(j, i, value);				
			}
		}

		return nodalDualInternalVar;
	}

	/** Get the first BIE boundary coefficients of this element.
	 * @param cp The current collocation node.
	 * @param coefficients A matrix to hold the coefficients with the collocation point at cp. */
	public void getFirstBIEBoundaryCoefficients(BemNode cp, HashMap<String, IMatrix> coefficients) {
		((BemProblemDriver) this.getProblemDriver()).getFirstBIEBoundaryCoefficients(this, cp, coefficients);
	}

	/** Get the second BIE boundary coefficients of this element.
	 * @param cp The current collocation node.
	 * @param coefficients A matrix to hold the coefficients with the collocation point at cp. */
	public void getSecondBIEBoundaryCoefficients(BemNode cp, HashMap<String, IMatrix> coefficients) {
		((BemProblemDriver) this.getProblemDriver()).getSecondBIEBoundaryCoefficients(this, cp, coefficients);
	}

	/** Gets the contribution of this (internal) element for the given collocation point with the current set BIE.
	 * @param cp The collocation node.
	 * @return The contribution of this (internal) element. */
	public IMatrix getInternalElementContribution(BemNode cp) {
		return ((BemProblemDriver) this.getProblemDriver()).getInternalElementContribution(this, cp);
	}
	
	/** Get the matrix which relates the locally recovered second variable to the initial field at the evaluation point.
	 * @param n A BemNode.
	 * @param vNormal Outward normal.
	 * @return The correspondent matrix. */ 	
	public IMatrix getInternalElementContributionToRecoveryDueToInitialFieldTerms(BemNode n, IVector vNormal) {

		BemAnalysisModel am = (BemAnalysisModel) this.getAnalysisModel();
		BemProblemDriver pd = (BemProblemDriver) this.getProblemDriver();
		String secondBIELabel = pd.getSecondBIEVariableLabel();

		if (fieldLabel.equals(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD) || (fieldLabel.equals(BemElement.INITIAL_FIELD) && pd.getInitialFieldLabel().equals(Degeneration.DIVAR))) {
			if (secondBIELabel.equals(Degeneration.DIVAR)) { return am.getStressRecoveryInitialStressTerms(vNormal, n.getDgn().getMaterial().getMaterialValues()); }
			if (secondBIELabel.equals(Degeneration.IVAR)) { return am.getStrainRecoveryInitialStressTerms(vNormal, n.getDgn().getMaterial().getMaterialValues()); }
		}
		
		if (fieldLabel.equals(BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD) || (fieldLabel.equals(BemElement.INITIAL_FIELD) && pd.getInitialFieldLabel().equals(Degeneration.IVAR))) {
			if (secondBIELabel.equals(Degeneration.DIVAR)) { return am.getStressRecoveryInitialStrainTerms(vNormal, n.getDgn().getMaterial().getMaterialValues()); }
			if (secondBIELabel.equals(Degeneration.IVAR)) { return null; }			
		}

		throw new UnsupportedOperationException("Undefined free term fundamental solution for the second BIE.");
	}

	/** {@inheritDoc} */
	public void addDegeneration(Degeneration dg) {
		this.getDegenerations().add(dg);		
	}

	/** {@inheritDoc} */
	public void initDegenerations() {
		// TODO Auto-generated method stub		
	}

	/** {@inheritDoc} */
	public IVector extrapolatesToNodes(ArrayList<INaturalCoords> a, ArrayList<Double> d) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public double getElmCoefficient() {
		// TODO Auto-generated method stub
		return 0;
	}

	/** {@inheritDoc} */
	public boolean isCombinable(AnalysisModel a) {
		// TODO Auto-generated method stub
		return false;
	}

	/** Instantiate an array of elements corresponding to the boundaries of this element.
	 * @return An array list of elements. */
	public ArrayList<BemElement> instanciateElementBoundaries() {

		ArrayList<BemElement> eBoundaries = new ArrayList<BemElement>();		

		assert (this.getShape() instanceof SubElementable);
		ArrayList<ArrayList<Integer>> nodesCoords = ((SubElementable) this.getShape()).getBoundariesNodesNumbers();

		ListIterator<ArrayList<Integer>> nodesIterator = nodesCoords.listIterator();
		while (nodesIterator.hasNext()) {					

			ArrayList<Integer> nodes = nodesIterator.next();
			BemElement be = new BemElement();
			be.setShape(((SubElementable) this.getShape()).getBoundaryShape());			

			for (int i = 0; i < nodes.size(); i++) {
				be.addNode(this.getIncidence().get(nodes.get(i) - 1).getNode());
			}

			be.setAnalysisModel(getAnalysisModel());
			be.init();

			eBoundaries.add(be);

		}

		return eBoundaries;

	}

	/** Instantiate an array of sub-elements corresponding to the incidence given.
	 * @param n The reference incidence.
	 * @param coords A IMatrix with the original coordinates (Cartesian or Natural).
	 * @return An array list of sub-elements. */
	public ArrayList<BemElement> instanciateSubElements(int n, IMatrix coords) {

		ArrayList<BemElement> eSubElements = new ArrayList<BemElement>();		

		assert (this.getShape() instanceof SubElementable);
		ArrayList<ArrayList<Integer>> nodesCoords = ((SubElementable) this.getShape()).getSubElementsNodesNumbers(n + 1);

		ListIterator<ArrayList<Integer>> nodesIterator = nodesCoords.listIterator();
		while (nodesIterator.hasNext()) {					

			ArrayList<Integer> nodes = nodesIterator.next();
			BemElement be = new BemElement();
			be.setShape(((SubElementable) this.getShape()).getSubElementShape());						

			for (int i = 0; i < nodes.size(); i++) {
				be.addNode(new Node(new IPoint3d(coords.getColumn(nodes.get(i) - 1).toDoubleArray())));
			}

			be.setInternal(this.isInternal());
			be.setAnalysisModel(getAnalysisModel());

			eSubElements.add(be);

		}

		return eSubElements;

	}

	/** Get the element's BemSingularIntegrator responsible for the weakly singular integration.
	 * @return The element's BemRegularIntegrator. */
	public BemSingularIntegrator getIntWeaklySingular() {
		return intWeaklySingular;
	}

	/** Sets the element's BemSingularIntegrator responsible for the weakly singular integration.
	 * @param intWeaklySingular The BemRegularIntegrator to be set. */
	public void setIntWeaklySingular(BemSingularIntegrator intWeaklySingular) {
		this.intWeaklySingular = intWeaklySingular;
	}

	/** Get the element's BemSingularIntegrator responsible for the strongly singular integration.
	 * @return The element's BemSingularIntegrator. */
	public BemSingularIntegrator getIntStronglySingular() {
		return intStronglySingular;
	}

	/** Sets the element's BemSingularIntegrator responsible for the strongly singular integration.
	 * @param intStronglySingular The BemSingularIntegrator to be set. */
	public void setIntStronglySingular(BemSingularIntegrator intStronglySingular) {
		this.intStronglySingular = intStronglySingular;
	}

	@Override
	public String toString() {
		String s = "\n";
		s += this.getLabel();
		if (this.isActive()) { s += " >> Active"; } else { s += " >> Inactive"; }
		s += " >> " + this.getShape().getClass().getSimpleName();
		if (this.getElementValues().containsKey(Element.LAMBDA) && this.getElementValues(Element.LAMBDA) != null) {
			s += " >>";
			double[] lb = (double[]) this.getElementValues(Element.LAMBDA);
			for (int j = 0; j < lb.length; j++) {
				s += " " + lb[j];
			}			
		}		
		if (this.isInternal()) { s += " >> Internal"; }					
		if (this.getFieldLabel() != null) { s += " >> Field label: " + this.getFieldLabel(); }			
		if (!this.isInternal()) {
			for (int i = 0; i < this.getIncidence().size(); i++) {
				s += "\n" + this.getIncidence().get(i).getNode().getLabel();
				if (this.getIncidence().get(i).getElementNodeValues().containsKey(ElementNode.TRACTION_PRESCRIBED)) {
					ArrayList<Boolean> bpv = this.getIncidence().get(i).getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue();
					for (int j = 0; j < bpv.size(); j++) {
						s += "\t" + bpv.get(j);
					}
				}
				s += "\tExpEqs: ";
				if (this.getIncidence().get(i).getElementNodeValues().containsKey(ElementNode.EQUATIONS)) {
					ArrayList<Integer> ipv = this.getIncidence().get(i).getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();
					for (int j = 0; j < ipv.size(); j++) {
						s +=  "\t" + ipv.get(j);
					}					
				}
				s += "\tDualVariale: ";
				if (this.getIncidence().get(i).getElementNodeValues().containsKey(ElementNode.DUAL_VARIABLE)) {
					ArrayList<Double> array = this.getIncidence().get(i).getElementNodeValues(ElementNode.DUAL_VARIABLE).getDoublePointValue();
					for (int j = 0; j < array.size(); j++) {
						s +=  "\t" + array.get(j);
					}					
				}
			}
		} else {
			for (int i = 0; i < this.getIncidence().size(); i++) {
				s += "\n" + this.getIncidence().get(i).getNode().getLabel();
				s += "\tDIVEqs: ";
				if (this.getIncidence().get(i).getNode().getNodeValues().containsKey(Node.DIVEQUATIONS)) {
					ArrayList<Integer> ipv = this.getIncidence().get(i).getNode().getNodeValues(Node.DIVEQUATIONS).getIntPointValue();
					for (int j = 0; j < ipv.size(); j++) {
						s +=  "\t" + ipv.get(j);
					}					
				}
			}
		}
		s += "\n";
		return s;
	}

	@Override
	public void setListOfSegments(List<Segment> listOfSegments) {
		// TODO Auto-generated method stub

	}

}
