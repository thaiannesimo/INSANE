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

import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.shape.BL1;
import br.ufmg.dees.insane.model.femModel.shape.BL2;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/** */
public class BemConstantElement extends BemElement {

	/** */
	private static final long serialVersionUID = 1L;

	public static final String GEOMETRY_LIMITS = "GEOMETRY_LIMITS";

	@Override
	public IMatrix getCartesianNodalCoordsMatrix() {

		IMatrix cN = (IMatrix) this.getElementValues().get(BemConstantElement.GEOMETRY_LIMITS);
		return cN;

	}

	@Override
	public IVector getCartesianPointCoords(double[] point, double [] lb) {

		if (getShape() instanceof BL1) {

			IVector vectorN = (new BL2()).getShapeFunction(point, getCartesianNodalCoordsMatrix());
			IMatrix cN = getCartesianNodalCoordsMatrix();
			IVector pointCoords = new IVector(cN.getNumCol());
			pointCoords.mul(vectorN, cN);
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



		this.getElementValues().put(GEOMETRY_LIMITS, new IMatrix(geometricNodeCoords));

		// (* Deleting old incidences and setting new one. *)

		ElementNode elmNode = this.getIncidence().get(0);
		elmNode.setNode(n);
		this.getIncidence().clear();
		this.getIncidence().add(elmNode);

		// --------------------------------

		super.init();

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

		} else {

			throw new UnsupportedOperationException("\nConstant shape " + getShape().getClass().getSimpleName() + " not defined not defined.\n\n");

		}

	}


}
