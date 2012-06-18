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
import br.ufmg.dees.insane.model.femModel.shape.L2;
import br.ufmg.dees.insane.model.femModel.shape.L3type2;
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

	/** Evaluate the minimum distance between this element and the given node. 
	 * @param node A node.
	 * @return The smallest distance between this element and the given node.
	 */
	public double getMinDistance(Node node) {
		
		double dR = 0.0;
		
//		int iDim = getIntrinsicDimension();
//
//		IMatrix mNCo = this.getCartesianNodalCoordsMatrix();
//
//		double[] vdS = node.getCoords();
//
//		IVector vXi  = new IVector(iDim); // vector of size intrinsic dimension
//		CIntrinsic intrPt( vXi );				
//		IVector vdQ;									
//		getCartesianCoordinates(vdQ, intrPt);  // cartesian coordinates of point zero
//
//		IVector vDiff = vdQ;
//		
//		IVector vDiff = vdQ.sub(vdS); // diff vector to source point
//
//		IVector dL = getElementLength();
//
//		double dR1 = vDiff.norm();
//
//		if( ((dR1 - dL.getElement(0) / 2) / dL.getElement(0) > 4.0) && ((dR1 - dL.getElement(1) / 2) / dL.getElement(1) > 4.0) ) {
//			return (dR1 - dL.getElement(0) / 2);
//		}
//
//		IMatrix mK;
//		IMatrix mK_T;
//		IMatrix mKsys;
//		IVector vDXi = new IVector(iDim);
//		IVector vXi1 = new IVector(iDim);
//		double dR = 0.;
//		int n = 1;
//
//		while( n < 10 )
//		{
//			if ( n > 1 )	dR1 = dR;
//			getMappingFunctionDeriv(mK, intrPt);				// mapping function deriv at point zero
//			mK = mNCo*mK;
//			mK_T = mK.Transposed();								// transposed of mapping function deriv
//			mKsys = mK_T *mK;
//			vDiff = mK_T.multiplyByVector( vDiff );
//			vDiff = -1.*vDiff;
//			switch ( iDim )
//			{
//			case (1):
//			{
//				vDXi(0) = vDiff(0) / mKsys(0,0);
//				break;
//			}
//			case (2):
//			{
//				double detKsys = mKsys(0,0) * mKsys(1,1) - mKsys(0,1)*mKsys(1,0);
//				vDXi(0) = ( vDiff(0)*mKsys(1,1)-vDiff(1)*mKsys(0,1) )/detKsys;
//				vDXi(1) = ( vDiff(1)*mKsys(0,0)-vDiff(0)*mKsys(1,0) )/detKsys;
//				break;
//			}
//			}
//			//			CGaussSolver<double> EqSys; EqSys.Solve(mKsys, vDiff, vDXi);	//!!!!!!!!!!!!!!!!
//			vXi += vDXi;
//			for( int i=0; i<iDim; i++)
//			{
//				if ( fabs( vXi(i) ) > 1. ) 	vXi(i) = vXi(i)/fabs( vXi(i) ); 
//			}
//			intrPt.setIntrCoordinate( vXi );
//			getCartesianCoordinates( vdQ, intrPt );
//			vDiff = vdQ - vdS;							// diff vector to source point
//			dR = vDiff.getNorm();						// norm of distance
//			if( dR > dR1)	return dR1;
//			if( ((vXi1-vXi).getNorm()) < 0.01 )	return dR;
//			vXi1 = vXi;
//			++n;
//		}

		return dR;

	}

	/** Evaluate the length of this element.
	 * @return The length of this element.
	 */
	public IVector getElementLength() {		

		if (this.getShape() instanceof L2) {

			IVector vLength = new IVector(1);
			double distance = getIncidence().get(0).distance(getIncidence().get(1));
			vLength.setElement(0, distance);
			return vLength;

		} else if (this.getShape() instanceof L3type2) {

			IVector vLength = new IVector(1);
			double distance = getIncidence().get(0).distance(getIncidence().get(2)) + getIncidence().get(2).distance(getIncidence().get(1));
			vLength.setElement(0, distance);
			return vLength;

		} else if (this.getShape() instanceof Q4) {

			double distance1 = 0;
			double distance2 = 0;

			IVector vLength = new IVector(2);

			distance1 = getIncidence().get(0).distance(getIncidence().get(1));
			distance1 = getIncidence().get(3).distance(getIncidence().get(2));

			if (distance1 > distance2) {
				vLength.setElement(0, distance1);
			} else {
				vLength.setElement(0, distance2);
			}

			distance1 = getIncidence().get(0).distance(getIncidence().get(3));
			distance1 = getIncidence().get(1).distance(getIncidence().get(2));

			if (distance1 > distance2) {
				vLength.setElement(1, distance1);
			} else {
				vLength.setElement(1, distance2);
			}

			return vLength;

		} else if (this.getShape() instanceof Q8type2) {			

			double distance1 = 0;
			double distance2 = 0;

			IVector vLength = new IVector(2);

			distance1 = getIncidence().get(0).distance(getIncidence().get(4)) + getIncidence().get(4).distance(getIncidence().get(1));
			distance1 = getIncidence().get(3).distance(getIncidence().get(6)) + getIncidence().get(6).distance(getIncidence().get(2));

			if (distance1 > distance2) {
				vLength.setElement(0, distance1);
			} else {
				vLength.setElement(0, distance2);
			}

			distance1 = getIncidence().get(0).distance(getIncidence().get(7)) + getIncidence().get(7).distance(getIncidence().get(3));
			distance1 = getIncidence().get(1).distance(getIncidence().get(5)) + getIncidence().get(5).distance(getIncidence().get(2));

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
			return BemAuxiliaryForShapeQ4.getSubCells(cp, this);			
		} else if (this.getShape() instanceof Q8type2) {			
			return BemAuxiliaryForShapeQ8Type2.getSubCells(cp, this);			
		} else if (this.getShape() instanceof H8) {			
			return BemAuxiliaryForShapeH8.getSubCells(cp, this);			
		} else if (this.getShape() instanceof H20type2) {			
			return BemAuxiliaryForShapeH20Type2.getSubCells(cp, this);			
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
			return BemAuxiliaryForShapeQ4.getSInterpolation(rIntrCoords);			
		} else if (this.getShape() instanceof Q8type2) {			
			return BemAuxiliaryForShapeQ8Type2.getSInterpolation(rIntrCoords);			
		} else if (this.getShape() instanceof H8) {			
			return BemAuxiliaryForShapeH8.getSInterpolation(rIntrCoords);			
		} else if (this.getShape() instanceof H20type2) {			
			return BemAuxiliaryForShapeH20Type2.getSInterpolation(rIntrCoords);			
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
			return BemAuxiliaryForShapeQ4.getOuterBoundaries(cp, this);			
		} else if (this.getShape() instanceof Q8type2) {			
			return BemAuxiliaryForShapeQ8Type2.getOuterBoundaries(cp, this);			
		} else if (this.getShape() instanceof H8) {			
			return BemAuxiliaryForShapeH8.getOuterBoundaries(cp, this);			
		} else if (this.getShape() instanceof H20type2) {			
			return BemAuxiliaryForShapeH20Type2.getOuterBoundaries(cp, this);			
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
