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

import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.element.Quadrilateral;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * A class representing a quadrilateral parametric BEM Cell.
 * @author Filipe Emanuel, Roque Pitangueira, Tatiana Ribeiro
 * @since October 2011
 */

public abstract class BemCell extends Quadrilateral {

	private static final long serialVersionUID = 1L;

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
	
	/** Get the cell's shift lambda.
	 * @return The cell's shift lambda. */
	
	public double[] getShiftLambda() {
		
		double[] lb = new double[0];
		if (this.getElementValues().containsKey(Element.LAMBDA)) {
			lb = (double []) this.getElementValues(Element.LAMBDA);
		}
		
		return lb;		
	}
	
	/** Get the coefficients of this cell.
	 * @param cp The current collocation node.
	 * @return The cell's coefficients with the collocation point at cp.
	 */
	public HashMap<String, IMatrix> getCoefficients(BemNode cp) {

		// Exclusive ProblemDriver: Cast BemProblemDriver		
		return ((BemProblemDriver) this.getProblemDriver()).getCoefficients(this, cp);

	}
	
	/**
	 * Evaluate the ENF (equivalent nodal forces) matrix of the corresponding cell.
	 * @return The ENF matrix of the corresponding cell. 
	 */ 
	public IMatrix evaluateENFMatrix() {		
		// Exclusive ProblemDriver: Cast BemProblemDriver		
		return ((BemProblemDriver) this.getProblemDriver()).getENFMatrix(this);
	
	}

	/** {@inheritDoc} */

	public IMatrix getNodalPointInternalVariables() {
		IMatrix natCoords = this.getShape().getNaturalNodalCoords();
		IMatrix nodalInternalVar = new IMatrix(this.getAnalysisModel().getNumberOfInternalVariables(), natCoords.getNumCol());
		nodalInternalVar.setZero();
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

			@SuppressWarnings("unchecked")
			ArrayList<IVector> nodalMapofDualInternalVariables = (ArrayList<IVector>) node.getDgn().getRepresentation().getPreviousVariables("STRESSES");			
			IVector nodalDualInternalVariables = nodalMapofDualInternalVariables.get(nodalMapofDualInternalVariables.size() - 1);

			for (int j = 0; j < iNoDIV; j++) {
				double value = nodalDualInternalVariables.getElement(j);
				nodalDualInternalVar.setElement(j, i, value);				
			}
		}

		return nodalDualInternalVar;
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

	/** Return the subcells used in the singular integration of this cell considering the respective collocation point. 
	 * @param cp The current collocation point.
	 * @return An array of subcells.
	 */
	public abstract ArrayList<BemSubCell> getSubCells(BemNode cp);

	
	/** Get the S interpolation at a given point.
	 * @param rIntrCoords Intrinsic coordinates of the respective point.
	 * @return The S interpolation values.
	 * */
	public abstract IVector getSInterpolation(double[] rIntrCoords);
	
	
	
	/** Return the outer boundaries used in the singular integration of this cell considering the respective collocation point. 
	 * @param cp The current collocation point.
	 * @return An array of outer boundaries.
	 */
	public abstract ArrayList<BemCellOuterBoundary> getOuterBoundaries(BemNode cp);



}
