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

import java.util.HashMap;
import java.util.Iterator;

import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.femModel.shape.BL1;
import br.ufmg.dees.insane.model.femModel.shape.BL2;
import br.ufmg.dees.insane.model.femModel.shape.BT1;
import br.ufmg.dees.insane.model.femModel.shape.BT3;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.pointValues.BooleanPointValues;

/** */
public class BemConstantElement extends BemElement {

	/** */
	private static final long serialVersionUID = 1L;

	public static final String GEOMETRY_LIMITS = "GEOMETRY_LIMITS";

	private ElementNode elmNode;

	@Override
	public IMatrix getCartesianNodalCoordsMatrix() {

		IMatrix cN = (IMatrix) this.getElementValues().get(BemConstantElement.GEOMETRY_LIMITS);
		return cN;

	}

	/** Check if singular.
	 * @param n A BemNode.
	 * @return A boolean. */
	public boolean checkIfSingular(BemNode n) {

		if (this.coincidesWithAnElementIncidence(n)) { return true; }

		IPoint3d[] limitPoints = getElementsBoundaryPointsList();

		for (int i = 0; i < limitPoints.length; i++) {

			IPoint3d p = limitPoints[i];
			//			double l = this.getElementLength().getElement(0);
			//			if (Math.abs(p.distance(n.getPoint()) / l) < 1.0e-6) { return true; }
			if (p.distance(n.getPoint()) == 0.0) { return true; }

		}

		return false;

	}

	/** Returns a map with the limit points of a constant Boundary Element or Cell.
	 * @return limitPoints A HashMap<String, IPoint3d> with the limit points of the constant element. */
	public HashMap<String, IPoint3d> getLimitPoints() {

		IMatrix mLimitPoints = (IMatrix) this.getElementValues().get(BemConstantElement.GEOMETRY_LIMITS);
		HashMap<String, IPoint3d> limitPoints = new HashMap<String, IPoint3d>();

		for (int i = 0; i < mLimitPoints.getNumRow(); i++) {
			IPoint3d p = new IPoint3d();
			p.setX(mLimitPoints.getElement(i, 0));
			p.setY(mLimitPoints.getElement(i, 1));
			if (mLimitPoints.getNumCol() > 2) { p.setZ(mLimitPoints.getElement(i, 2)); }
			String point = "p" + i;
			limitPoints.put(point, p);
		}

		return limitPoints;

	}

	@Override
	public IMatrix getGlobalCartesianNodalCoordsMatrix() {
		if (this.getIncidence().size() == 1) {
			return getCartesianNodalCoordsMatrix();
		} else {
			return super.getGlobalCartesianNodalCoordsMatrix();
		}
	}

	@Override
	public IVector getCartesianPointCoords(double[] point, double [] lb) {

		if (getShape() instanceof BL1) {

			IVector vectorN = (new BL2()).getShapeFunction(point, getCartesianNodalCoordsMatrix());
			IMatrix cN = getCartesianNodalCoordsMatrix();
			IVector pointCoords = new IVector(cN.getNumCol());
			pointCoords.mul(vectorN, cN);
			return pointCoords;

		} else if (getShape() instanceof BT1) {

			IVector vectorN = (new BT3()).getShapeFunction(point, getCartesianNodalCoordsMatrix());
			IMatrix cN = getCartesianNodalCoordsMatrix();
			IVector pointCoords = new IVector(cN.getNumCol());
			pointCoords.mult(vectorN, cN);
			return pointCoords;

		} else {

			throw new UnsupportedOperationException("\nConstant shape " + getShape().getClass().getSimpleName() + " not defined not defined.\n\n");

		}

	}

	@Override
	public IVector getCartesianPointCoords(IMatrix mNaturalCoordsTransf, double[] point, double [] lb) {

		if (getShape() instanceof BT1) {

			IVector localNaturalCoords = (new BT3()).getShapeFunction(point, getCartesianNodalCoordsMatrix());
			IVector naturalCoords = mNaturalCoordsTransf.mul(localNaturalCoords);
			IMatrix cN = getCartesianNodalCoordsMatrix();
			IVector pointCoords = new IVector(cN.getNumCol());
			pointCoords.mult(naturalCoords, cN);
			return pointCoords;

		} else {

			throw new UnsupportedOperationException("\nConstant shape " + getShape().getClass().getSimpleName() + " not defined not defined.\n\n");

		}

	}

	@Override
	public void init() {

		// (* Store geometric coords and create new node *)

		BemNode n = new BemNode();

		n.setLabel("N" + this.getLabel());

		double[] nodeCoords = new double[this.getAnalysisModel().getDominion()];
		double[][] geometricNodeCoords = new double[this.getIncidence().size()][this.getAnalysisModel().getDominion()];

		for (int i = 0; i < this.getIncidence().size(); i++) {
			for (int k = 0; k < nodeCoords.length; k++) {
				geometricNodeCoords[i][k] = this.getIncidence().get(i).getNode().getCoords()[k];
				nodeCoords[k] = nodeCoords[k] + geometricNodeCoords[i][k];
			}
		}

		for (int k = 0; k < nodeCoords.length; k++) {
			nodeCoords[k] = nodeCoords[k] / this.getIncidence().size();
		}

		n.setPoint(new IPoint3d(nodeCoords));

		// (* TEMPORARY CODE:

		if (!(getShape() instanceof BL1)) {
			n.setInternal(true);
		} else {
			BooleanPointValues bpv0 = (BooleanPointValues) this.getIncidence().get(0).getNode().getNodeValues(Node.RESTRAINTS);
			BooleanPointValues bpv1 = (BooleanPointValues) this.getIncidence().get(1).getNode().getNodeValues(Node.RESTRAINTS);
			BooleanPointValues bpvN = new BooleanPointValues();
			if (bpv0.getPointValue(0) && bpv1.getBooleanPointValue(0)) {
				bpvN.addPointValue(true);
			} else {
				bpvN.addPointValue(false);
			}
			if (bpv0.getPointValue(1) && bpv1.getBooleanPointValue(1)) {
				bpvN.addPointValue(true);
			} else {
				bpvN.addPointValue(false);
			}
			n.setNodeValues(Node.RESTRAINTS, bpv1);
		}

		// *)

		this.getElementValues().put(GEOMETRY_LIMITS, new IMatrix(geometricNodeCoords));

		elmNode = new ElementNode();
		elmNode.setNode(n);
		this.getIncidence().add(elmNode);

		// --------------------------------
		//

		super.init();

	}

	/** Method to return internal nodes with no more elements.
	 * @param model A BemModel. */
	public void removeInternalNodesWithNoMoreElement(BemModel model) {

		HashMap<String, BemNode> localNodes = new HashMap<String, BemNode>();

		for (int i = 0; i < this.getIncidence().size(); i++) {
			BemNode n = (BemNode) this.getIncidence().get(i).getNode();
			localNodes.put(n.getLabel(), n);
		}

		this.getIncidence().clear();

		for (Iterator<String> ln = localNodes.keySet().iterator(); ln.hasNext();) {

			String nodeLabel = ln.next();
			BemNode node = localNodes.get(nodeLabel);
			if (model.getNodeElements(node).size() == 0) { model.getNodesList().remove(node); }

		}

		this.getIncidence().add(elmNode);

	}

	@Override
	public IVector getElementLength() {

		if (getShape() instanceof BL1) {

			IVector vLength = new IVector(1);
			IMatrix lim = (IMatrix) this.getElementValues(GEOMETRY_LIMITS);
			IPoint3d p1 = new IPoint3d(lim.getElement(0, 0), lim.getElement(0, 1));
			IPoint3d p2 = new IPoint3d(lim.getElement(1, 0), lim.getElement(1, 1));
			double distance = p2.distance(p1);
			vLength.setElement(0, distance);
			return vLength;

		} else if (getShape() instanceof BT1) {

			double distance1 = 0;
			double distance2 = 0;
			double distance3 = 0;

			IVector vLength = new IVector(2);

			IMatrix lim = (IMatrix) this.getElementValues(GEOMETRY_LIMITS);
			IPoint3d p1 = new IPoint3d(lim.getElement(0, 0), lim.getElement(0, 1));
			IPoint3d p2 = new IPoint3d(lim.getElement(1, 0), lim.getElement(1, 1));
			IPoint3d p3 = new IPoint3d(lim.getElement(2, 0), lim.getElement(2, 1));

			distance1 = p1.distance(p2);
			distance2 = p1.distance(p3);
			distance3 = p2.distance(p3);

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

		} else {

			throw new UnsupportedOperationException("\nConstant shape " + getShape().getClass().getSimpleName() + " not defined.\n\n");

		}

	}

	@Override
	public IPoint3d[] getElementsBoundaryPointsList() {

		IMatrix mLimitPoints = (IMatrix) this.getElementValues().get(BemConstantElement.GEOMETRY_LIMITS);
		IPoint3d[] bPoints = new IPoint3d[mLimitPoints.getNumRow()];

		for (int i = 0; i < mLimitPoints.getNumRow(); i++) {
			IPoint3d p = new IPoint3d();
			p.setX(mLimitPoints.getElement(i, 0));
			p.setY(mLimitPoints.getElement(i, 1));
			if (mLimitPoints.getNumCol() > 2) { p.setZ(mLimitPoints.getElement(i, 2)); }
			bPoints[i] = p;
		}

		return bPoints;
	}

	@Override
	public IMatrix getElementsBoundaryPoints() {

		IMatrix cN = getCartesianNodalCoordsMatrix();
		IMatrix bPoints = new IMatrix(cN);
		return bPoints;

	}

}
