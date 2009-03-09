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
package br.ufmg.dees.insane.model.femModel.element;

import java.util.ListIterator;

import br.ufmg.dees.insane.analysisModel.PlaneShell;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/** 
 * A class representing a quadrilateral flat shell element.
 * @author Flavio Ajeje, Roque Pitangueira
 * @since 20/10/2008
 */
public class QuadrilateralFlatShell extends Quadrilateral {

	private static final long serialVersionUID = 1L;

	private Shape bendingShapeFunction;

	private ProblemDriver bendingProblemDriver;

	/**
	 * Gets the bending shape function of this element.
	 * @return Returns bending shape function of this element.
	 */
	public Shape getBendingShapeFunction() {
		return bendingShapeFunction;
	}
	
	/**
	 * Sets the bending shape function of this element.
	 * @param bendingShapeFunction The bending shape function to set.
	 */
	public void setBendingShapeFunction(Shape bendingShapeFunction) {
		this.bendingShapeFunction = bendingShapeFunction;
	}
	
	/** 
	 * Mounts the element equation's matrix C.
	 * @return a matrix with the C values
	 * @throws Exception An Exception can be thrown
	 */
	public IMatrix getC() throws Exception {

		PlaneShell initialAnalysisModel = (PlaneShell) this.getAnalysisModel();
		ProblemDriver initialProblemDriver = this.getProblemDriver();
		Shape initialShape = this.getShape();

		this.setAnalysisModel(initialAnalysisModel.getPlaneAnalysisModel());
		this.setProblemDriver(initialProblemDriver);

		for (int i = 0; i < this.getDegenerations().size(); i++) {
			Degeneration dgn = this.getDegenerations().get(i);
			dgn.getRepresentation().setAnalysisModel(this.getAnalysisModel());
		}

		IMatrix km = this.getProblemDriver().getC(this);

		this.setAnalysisModel(initialAnalysisModel.getPlateAnalysisModel());
		this.setProblemDriver(this.getBendingProblemDriver());
		this.setShape(this.getBendingShapeFunction());

		for (int i = 0; i < this.getDegenerations().size(); i++) {
			Degeneration dgn = this.getDegenerations().get(i);
			dgn.getRepresentation().setAnalysisModel(this.getAnalysisModel());
		}

		IMatrix kf = this.getProblemDriver().getC(this);

		this.setAnalysisModel(initialAnalysisModel);
		this.setProblemDriver(initialProblemDriver);
		this.setShape(initialShape);

		for (int i = 0; i < this.getDegenerations().size(); i++) {
			Degeneration dgn = this.getDegenerations().get(i);
			dgn.getRepresentation().setAnalysisModel(this.getAnalysisModel());
		}
		
		int nNodes = this.getIncidence().size();
		int numberOfDegreesOfFreedom = 5 * nNodes;
		IMatrix globalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom,
				numberOfDegreesOfFreedom);
		globalStiffnessMatrix.setZero();

		for (int i = 0; i < nNodes; i++) {
			for (int j = 0; j < nNodes; j++) {
				km.copySubMatrix(2 * i, 2 * j, 2, 2, 5 * i, 5 * j,
						globalStiffnessMatrix);
				kf.copySubMatrix(3 * i, 3 * j, 3, 3, 5 * i + 2, 5 * j + 2,
						globalStiffnessMatrix);
			}
		}

		IMatrix matrixT = this.getTransformationMatrix(this
				.getGlobalCartesianNodalCoordsMatrix());
		globalStiffnessMatrix.mul(matrixT);
		matrixT.transpose();
		matrixT.mul(globalStiffnessMatrix);

		return matrixT;
	}
	
	/**
	 * Gets the transformation matrix of this element.
	 * @param cN the matrix containing the global axis coordinates of the nodes of this element.
	 * @return Returns the transformation matrix of this element.
	 */
	public IMatrix getTransformationMatrix(IMatrix cN) {
		int i = 0;
		int j = 1;
		int m = cN.getNumRow() - 1;
		double xi = cN.getElement(i, 0);
		double yi = cN.getElement(i, 1);
		double zi = cN.getElement(i, 2);
		double xj = cN.getElement(j, 0);
		double yj = cN.getElement(j, 1);
		double zj = cN.getElement(j, 2);
		double xm = cN.getElement(m, 0);
		double ym = cN.getElement(m, 1);
		double zm = cN.getElement(m, 2);

		// Calculates the direction cosines of the x local axis 
		double xij = xj - xi;
		double yij = yj - yi;
		double zij = zj - zi;
		double lij = Math.sqrt(xij * xij + yij * yij + zij * zij);
		double lxx = xij / lij;
		double lxy = yij / lij;
		double lxz = zij / lij;

		// Calculates the direction cosines of the z local axis
		double xim = xm - xi;
		double yim = ym - yi;
		double zim = zm - zi;
		double lzx = yij * zim - zij * yim;
		double lzy = xim * zij - zim * xij;
		double lzz = xij * yim - yij * xim;
		double dz = Math.sqrt(lzx * lzx + lzy * lzy + lzz * lzz);
		lzx = lzx / dz;
		lzy = lzy / dz;
		lzz = lzz / dz;

		// Calculates the direction cosines of the y local axis
		double lyx = lzy * lxz - lxy * lzz;
		double lyy = lxx * lzz - lzx * lxz;
		double lyz = lzx * lxy - lzy * lxx;

		IMatrix l = new IMatrix(5, 6);
		l.setZero();
		l.setElement(0, 0, lxx);
		l.setElement(0, 1, lxy);
		l.setElement(0, 2, lxz);
		l.setElement(1, 0, lyx);
		l.setElement(1, 1, lyy);
		l.setElement(1, 2, lyz);
		l.setElement(2, 0, lzx);
		l.setElement(2, 1, lzy);
		l.setElement(2, 2, lzz);
		l.setElement(3, 3, -lyx);
		l.setElement(3, 4, -lyy);
		l.setElement(3, 5, -lyz);
		l.setElement(4, 3, lxx);
		l.setElement(4, 4, lxy);
		l.setElement(4, 5, lxz);

		int nNos = cN.getNumRow();
		IMatrix transf = new IMatrix(nNos * 5, nNos * 6);
		transf.setZero();
		// Inserting the l matrix at the node positions
		for (int k = 0; k < nNos; k++) {
			l.copySubMatrix(0, 0, 5, 6, 5 * k, 6 * k, transf);
		}
		return (transf);
	}

	/**
	 * Gets the bending problem driver of this element.
	 * @return Returns bending problem driver of this element.
	 */
	public ProblemDriver getBendingProblemDriver() {
		return bendingProblemDriver;
	}

	/**
	 * Sets the bending problem driver of this element.
	 * @param bendingProblemDriver The bending problem driver to set.
	 */
	public void setBendingProblemDriver(ProblemDriver bendingProblemDriver) {
		this.bendingProblemDriver = bendingProblemDriver;
	}

	/**
	 * Returns the local cartesian nodal coordinates matrix of this Element.
	 * @return The local cartesian nodal coordinates matrix.
	 */
	public IMatrix getLocalCartesianNodalCoordsMatrix() {

		IMatrix c = this.getGlobalCartesianNodalCoordsMatrix();
		int nNos = c.getNumRow();
		IMatrix r = this.getRotationMatrix(c);
		IMatrix localCoords = new IMatrix(nNos, 2);
		for (int i = 0; i < nNos; i++) {
			IVector gc = new IVector(3);
			c.getRow(i, gc);
			IVector lc = new IVector(3);
			lc.mul(r, gc);
			localCoords.setElement(i, 0, lc.getElement(0));
			localCoords.setElement(i, 1, lc.getElement(1));
		}
		return localCoords;
	}

	/**
	 * Returns the global cartesian nodal coordinates matrix of this Element.
	 * @return The global cartesian nodal coordinates matrix.
	 */
	public IMatrix getGlobalCartesianNodalCoordsMatrix() {
		IMatrix cN = new IMatrix(this.getIncidence().size(), 3);
		ListIterator<ElementNode> nds = this.getIncidence().listIterator();
		int position = 0;
		while (nds.hasNext()) {
			Node node = nds.next();
			for (int i = 0; i < 3; i++) {
				cN.setElement((position), i, node.getCoords()[i]);
			}
			position++;
		}

		return (cN);
	}

	/**
	 * Returns the rotation matrix for a frame in the space.
	 * @param cN The matrix containing nodal coordinates in cartesian system.
	 * @return The local stiffness matrix for the type of FrameAnalysisModel.
	 */
	private IMatrix getRotationMatrix(IMatrix cN) {
		int i = 0;
		int j = 1;
		int m = cN.getNumRow() - 1;
		double xi = cN.getElement(i, 0);
		double yi = cN.getElement(i, 1);
		double zi = cN.getElement(i, 2);
		double xj = cN.getElement(j, 0);
		double yj = cN.getElement(j, 1);
		double zj = cN.getElement(j, 2);
		double xm = cN.getElement(m, 0);
		double ym = cN.getElement(m, 1);
		double zm = cN.getElement(m, 2);

		// Calculates the direction cosines of the x local axis 
		double xij = xj - xi;
		double yij = yj - yi;
		double zij = zj - zi;
		double lij = Math.sqrt(xij * xij + yij * yij + zij * zij);
		double lxx = xij / lij;
		double lxy = yij / lij;
		double lxz = zij / lij;

		// Calculates the direction cosines of the z local axis 
		double xim = xm - xi;
		double yim = ym - yi;
		double zim = zm - zi;
		double lzx = yij * zim - zij * yim;
		double lzy = xim * zij - zim * xij;
		double lzz = xij * yim - yij * xim;
		double dz = Math.sqrt(lzx * lzx + lzy * lzy + lzz * lzz);
		lzx = lzx / dz;
		lzy = lzy / dz;
		lzz = lzz / dz;

		// Calculates the direction cosines of the y local axis 
		double lyx = lzy * lxz - lxy * lzz;
		double lyy = lxx * lzz - lzx * lxz;
		double lyz = lzx * lxy - lzy * lxx;

		IMatrix l = new IMatrix(3, 3);
		l.setZero();
		l.setElement(0, 0, lxx);
		l.setElement(0, 1, lxy);
		l.setElement(0, 2, lxz);
		l.setElement(1, 0, lyx);
		l.setElement(1, 1, lyy);
		l.setElement(1, 2, lyz);
		l.setElement(2, 0, lzx);
		l.setElement(2, 1, lzy);
		l.setElement(2, 2, lzz);

		return l;
	} 
}
