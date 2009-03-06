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
 * @author Flavio Ajeje, Roque Pitangueira
 */
public class QuadrilateralFlatShell extends Quadrilateral {

	private static final long serialVersionUID = 1L;

	private Shape bendingShapeFunction;

	private ProblemDriver bendingProblemDriver;

	public Shape getBendingShapeFunction() {
		return bendingShapeFunction;
	}

	public void setBendingShapeFunction(Shape bendingShapeFunction) {
		this.bendingShapeFunction = bendingShapeFunction;
	}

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

		/*
		 * int nNodes = this.getIncidence().size(); int numberOfDegreesOfFreedom =
		 * 5 * nNodes; IMatrix globalStiffnessMatrix = new
		 * IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
		 * globalStiffnessMatrix.setZero();
		 * 
		 * for (int i = 0; i < nNodes; i++) { for (int j = 0; j < nNodes; j++) {
		 * km.copySubMatrix(2 * i, 2 * j, 2, 2, 5 * i, 5 * j,
		 * globalStiffnessMatrix); kf.copySubMatrix(3 * i, 3 * j, 3, 3, 5 * i +
		 * 2, 5 * j + 2, globalStiffnessMatrix); } } IMatrix matrixT =
		 * this.getAnalysisModel().getTransformationMatrix(null,
		 * this.getGlobalCartesianNodalCoordsMatrix());
		 * globalStiffnessMatrix.mul(matrixT); matrixT.transpose();
		 * matrixT.mul(globalStiffnessMatrix);
		 * 
		 * IMatrix k2 = this.getL(this.getGlobalCartesianNodalCoordsMatrix());
		 * k2.scale(this.getMax(matrixT) / 1000);
		 * 
		 * matrixT.add(k2); return matrixT;
		 */
		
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
				//globalStiffnessMatrix.setElement(6 * i + 5, 6 * j + 5, 19314.0);
			}
		}

		IMatrix matrixT = this.getTransformationMatrix(null, this
				.getGlobalCartesianNodalCoordsMatrix());
		globalStiffnessMatrix.mul(matrixT);
		matrixT.transpose();
		matrixT.mul(globalStiffnessMatrix);

		return matrixT;
	}

	public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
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

		// Calculo dos cossenos de x local
		double xij = xj - xi;
		double yij = yj - yi;
		double zij = zj - zi;
		double lij = Math.sqrt(xij * xij + yij * yij + zij * zij);
		double lxx = xij / lij;
		double lxy = yij / lij;
		double lxz = zij / lij;

		// calculo dos cossenos de z local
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

		// calculo dos cossenos de y local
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
		//l.setElement(5, 3, lzx);
		//l.setElement(5, 4, lzy);
		//l.setElement(5, 5, lzz);

		int nNos = cN.getNumRow();
		IMatrix transf = new IMatrix(nNos * 5, nNos * 6);
		transf.setZero();
		// Inserting the l matrix at the node positions
		for (int k = 0; k < nNos; k++) {
			l.copySubMatrix(0, 0, 5, 6, 5 * k, 6 * k, transf);
		}
		return (transf);
	}

	private double getMax(IMatrix k) {
		double maxK = 0.0;
		for (int i = 0; i < k.getNumRow(); i++) {
			if (k.getElement(i, i) > maxK) {
				maxK = k.getElement(i, i);
			}
		}
		return maxK;
	}

	private IMatrix getL(IMatrix cN) {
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

		// Calculo dos cossenos de x local
		double xij = xj - xi;
		double yij = yj - yi;
		double zij = zj - zi;

		// calculo dos cossenos de z local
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

		IMatrix l = new IMatrix(6, 6);
		l.setZero();
		l.setElement(3, 3, lzx * lzx);
		l.setElement(3, 4, lzx * lzy);
		l.setElement(3, 5, lzx * lzz);
		l.setElement(4, 3, lzy * lzx);
		l.setElement(4, 4, lzy * lzy);
		l.setElement(4, 5, lzy * lzz);
		l.setElement(5, 3, lzz * lzx);
		l.setElement(5, 4, lzz * lzy);
		l.setElement(5, 5, lzz * lzz);

		double ficStiff = 1.0;
		l.scale(ficStiff);

		int nNos = cN.getNumRow();
		IMatrix transf = new IMatrix(nNos * 6, nNos * 6);
		transf.setZero();
		// Inserting the l matrix at the node positions
		for (int k = 0; k < nNos; k++) {
			for (int n = 0; n < nNos; n++) {
				l.copySubMatrix(0, 0, 6, 6, 6 * n, 6 * k, transf);
			}
		}
		return (transf);
	}

	public ProblemDriver getBendingProblemDriver() {
		return bendingProblemDriver;
	}

	public void setBendingProblemDriver(ProblemDriver bendingProblemDriver) {
		this.bendingProblemDriver = bendingProblemDriver;
	}

	/**
	 * Returns the cartesian nodal coordinates matrix of this Element.
	 * 
	 * @return The cartesian nodal coordinates matrix.
	 */
	public IMatrix getLocalCartesianNodalCoordsMatrix() {

		IMatrix cl = this.getLocalCoords(this
				.getGlobalCartesianNodalCoordsMatrix());
		return (cl);
	}

	/**
	 * Returns the cartesian nodal coordinates matrix of this Element.
	 * 
	 * @return The cartesian nodal coordinates matrix.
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

	/** {@inheritDoc} */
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

		// Calculo dos cossenos de x local
		double xij = xj - xi;
		double yij = yj - yi;
		double zij = zj - zi;
		double lij = Math.sqrt(xij * xij + yij * yij + zij * zij);
		double lxx = xij / lij;
		double lxy = yij / lij;
		double lxz = zij / lij;

		// calculo dos cossenos de z local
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

		// calculo dos cossenos de y local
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

	/**
	 * Returns a A matrix with the local coordinates.
	 * 
	 * @param r
	 *            The rotation matrix
	 * @param c
	 *            The global coordinates matrix
	 * @return A matrix with the local coordinates
	 */
	private IMatrix getLocalCoords(IMatrix c) {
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
}
