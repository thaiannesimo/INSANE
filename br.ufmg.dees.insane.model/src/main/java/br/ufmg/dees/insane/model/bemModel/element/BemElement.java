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

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.element.ParametricElement;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.femModel.shape.H20type2;
import br.ufmg.dees.insane.model.femModel.shape.H8;
import br.ufmg.dees.insane.model.femModel.shape.Q4;
import br.ufmg.dees.insane.model.femModel.shape.Q8type2;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;


/** A class representing a BEM elements (Domain or boundary).
 * @author Filipe Emanuel
 * @since April 2012
 */
public abstract class BemElement  extends ParametricElement {

	private static final long serialVersionUID = 1L;

	/** Get the element's shift lambda.
	 * @return The element's shift lambda. */	
	public double[] getShiftLambda() {		
		double[] lb = new double[0];
		if (this.getElementValues().containsKey(Element.LAMBDA)) {
			lb = (double []) this.getElementValues(Element.LAMBDA);
		}		
		return lb;		
	}

	/** Check if the sent node is one of this element ElementNodes.
	 * @param n A node.
	 * @return If this element has it as a ElementNode or no.
	 */
	public boolean containNode(Node n) {		
		for (int i = 0; i < this.getIncidence().size(); i++) {			
			if (n.equals(this.getIncidence().get(i).getNode())) {
				return true;
			}
		}
		return false;
	}

	/** Check in which natural location the sent node is on this element ElementNodes.
	 * @param n A node.
	 * @return In which the sent node is.
	 */
	public int whichNode(BemNode n) {		
		int iNodeLocId = 0;		
		for (int i = 0; i < this.getIncidence().size(); i++) {			
			if (n.getPoint().equals(this.getNode(i).getPoint())) {
				iNodeLocId = i;
			}			
		}
		return iNodeLocId;
	}



	/** {@inheritDoc} */
	public IMatrix getNodalPointInternalVariables() {

		int iNoDIV = this.getAnalysisModel().getNumberOfDualInternalVariables();
		int iNoInc = this.getIncidence().size();		

		IMatrix nodalInternalVar = new IMatrix(iNoDIV, iNoInc);

		for (int i = 0; i < iNoInc; i++) {

			ElementNode elementNode = this.getIncidence().get(i);
			BemNode node = (BemNode) elementNode.getNode();

			IVector nodalInternalVariables = (IVector) node.getDgn().getRepresentation().getPreviousVariables("STRAINS");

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

			IVector nodalDualInternalVariables = (IVector) node.getDgn().getRepresentation().getPreviousVariables("STRESSES");

			for (int j = 0; j < iNoDIV; j++) {
				double value = nodalDualInternalVariables.getElement(j);
				nodalDualInternalVar.setElement(j, i, value);				
			}
		}

		return nodalDualInternalVar;
	}

	/** Return the subcells used in the singular integration of this element/cell considering the respective collocation point. 
	 * @param cp The current collocation point.
	 * @return An array of subcells.
	 */
	public ArrayList<BemAuxiliarySubElement> getSubCells(BemNode cp) {

		if (this.getShape() instanceof Q4) {			
			return BemAuxiliaryForShape2D4Nodes.getSubCells(cp, this);			
		} else if (this.getShape() instanceof Q8type2) {			
			return BemAuxiliaryForShape2D8Nodes.getSubCells(cp, this);			
		} else if (this.getShape() instanceof H8) {			
			return BemAuxiliaryForShape3D8Nodes.getSubCells(cp, this);			
		} else if (this.getShape() instanceof H20type2) {			
			return BemAuxiliaryForShape3D20Nodes.getSubCells(cp, this);			
		} else {			
			return null;
		}		
	}

	/** Get the S interpolation at a given point.
	 * @param rIntrCoords Intrinsic coordinates of the respective point.
	 * @return The S interpolation values.
	 * */
	public IVector getSInterpolation(double[] rIntrCoords) {

		if (this.getShape() instanceof Q4) {			
			return BemAuxiliaryForShape2D4Nodes.getSInterpolation(rIntrCoords);			
		} else if (this.getShape() instanceof Q8type2) {			
			return BemAuxiliaryForShape2D8Nodes.getSInterpolation(rIntrCoords);			
		} else if (this.getShape() instanceof H8) {			
			return BemAuxiliaryForShape3D8Nodes.getSInterpolation(rIntrCoords);			
		} else if (this.getShape() instanceof H20type2) {			
			return BemAuxiliaryForShape3D20Nodes.getSInterpolation(rIntrCoords);			
		} else {			
			return null;
		}
	}

	/** Return the outer boundaries used in the singular integration of this element/cell considering the respective collocation point. 
	 * @param cp The current collocation point.
	 * @return An array of outer boundaries.
	 */
	public ArrayList<BemAuxiliaryOuterBoundary> getOuterBoundaries(BemNode cp) {

		if (this.getShape() instanceof Q4) {			
			return BemAuxiliaryForShape2D4Nodes.getOuterBoundaries(cp, this);			
		} else if (this.getShape() instanceof Q8type2) {			
			return BemAuxiliaryForShape2D8Nodes.getOuterBoundaries(cp, this);			
		} else if (this.getShape() instanceof H8) {			
			return BemAuxiliaryForShape3D8Nodes.getOuterBoundaries(cp, this);			
		} else if (this.getShape() instanceof H20type2) {			
			return BemAuxiliaryForShape3D20Nodes.getOuterBoundaries(cp, this);			
		} else {			
			return null;
		}
	}

	/** 
	 * Returns the jacobian transformation according to analysis model type.
	 * @param dl The matrix containing local derivatives of shape functions.
	 * @param cN The matrix containing the nodal coordinates in Cartesian system.
	 * @return The jacobian transformation according to analysis model type.
	 */	
	public abstract double getJacobianTransformation(IMatrix dl, IMatrix cN);

	@Override
	public void addDegeneration(Degeneration dg) {
		this.getDegenerations().add(dg);		
	}

	@Override
	public void initDegenerations() {
		// TODO Auto-generated method stub		
	}

	@Override
	public IVector extrapolatesToNodes(ArrayList<INaturalCoords> a,
			ArrayList<Double> d) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public double getElmCoefficient() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public boolean isCombinable(AnalysisModel a) {
		// TODO Auto-generated method stub
		return false;
	}

	/** Get the coefficients of this boundary element for the state variable BIE.
	 * @param cp The current collocation node.
	 * @return The boundary element's coefficients for the state variable BIE with the collocation point at cp.
	 */
	public abstract HashMap<String, IMatrix> getC(BemNode cp);
	
	/** Get the coefficients of this boundary element for the state variable BIE.
	 * @param cp The current collocation node.
	 * @return The boundary element's coefficients for the state variable BIE with the collocation point at cp.
	 */
	public abstract HashMap<String, IMatrix> getImplicitC(BemNode cp);
	
	/** Get the coefficients of this boundary element for the dual internal variable BIE.
	 * @param cp The current collocation node.
	 * @return The boundary element's coefficients for the dual internal variable BIE with the collocation point at cp.
	 */
	public abstract HashMap<String, IMatrix> getDualInternalVariableBIECoefficients(BemNode cp);
	
	/** Get the coefficients of this boundary element for the internal variable BIE.
	 * @param cp The current collocation node.
	 * @return The boundary element's coefficients for the internal variable BIE with the collocation point at cp.
	 */
	public abstract HashMap<String, IMatrix> getInternalVariableBIECoefficients(BemNode cp);

}
