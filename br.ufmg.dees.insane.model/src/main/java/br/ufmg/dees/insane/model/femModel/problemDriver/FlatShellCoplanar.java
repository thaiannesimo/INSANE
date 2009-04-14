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
package br.ufmg.dees.insane.model.femModel.problemDriver;

import java.util.ListIterator;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.PlaneShell;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * Class representing a FlatShellCoplanar problem driver.
 * 
 * @author Samuel Penna, Roque Pitangueira, Flavio Ajeje
 * @since 23/03/2009
 */
public class FlatShellCoplanar extends SolidMech {

	private static final long serialVersionUID = 1L;
	private ProblemDriver bendingProblemDriver;
	private ProblemDriver membraneProblemDriver;

	/** {@inheritDoc} */
	public IMatrix getA(Element e) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getB(Element e) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getC(Element e) throws Exception {
		PlaneShell initialAnalysisModel = (PlaneShell) e.getAnalysisModel();
		ProblemDriver initialProblemDriver = e.getProblemDriver();
		Shape initialShape = e.getShape();

		e.setAnalysisModel(initialAnalysisModel.getPlaneAnalysisModel());
		e.setProblemDriver(this.getMembraneProblemDriver());

		for (int i = 0; i < e.getDegenerations().size(); i++) {
			Degeneration dgn = e.getDegenerations().get(i);
			dgn.getRepresentation().setAnalysisModel(e.getAnalysisModel());
		}

		IMatrix km = e.getProblemDriver().getC(e);

		e.setAnalysisModel(initialAnalysisModel.getPlateAnalysisModel());
		e.setProblemDriver(this.getBendingProblemDriver());
		e.setShape(e.getBendingShapeFunction());

		for (int i = 0; i < e.getDegenerations().size(); i++) {
			Degeneration dgn = e.getDegenerations().get(i);
			dgn.getRepresentation().setAnalysisModel(e.getAnalysisModel());
		}

		IMatrix kf = e.getProblemDriver().getC(e);

		e.setAnalysisModel(initialAnalysisModel);
		e.setProblemDriver(initialProblemDriver);
		e.setShape(initialShape);

		for (int i = 0; i < e.getDegenerations().size(); i++) {
			Degeneration dgn = e.getDegenerations().get(i);
			dgn.getRepresentation().setAnalysisModel(e.getAnalysisModel());
		}

		int nNodes = e.getIncidence().size();
		int numberOfDegreesOfFreedom = 6 * nNodes;
		IMatrix globalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
		globalStiffnessMatrix.setZero();

		double elasticity = e.getDegenerations().get(0).getMaterial().getMaterialValues(Material.ELASTICITY);
		double vol = this.getVol(e);
		
		for (int i = 0; i < nNodes; i++) {
			for (int j = 0; j < nNodes; j++) {
				km.copySubMatrix(2 * i, 2 * j, 2, 2, 6 * i, 6 * j, globalStiffnessMatrix);
				kf.copySubMatrix(3 * i, 3 * j, 3, 3, 6 * i + 2, 6 * j + 2, globalStiffnessMatrix);
				globalStiffnessMatrix.setElement(6 * i + 5, 6 * j + 5, vol * elasticity);
			}
		}

		IMatrix matrixT = this.getTransformationMatrix(null, e.getGlobalCartesianNodalCoordsMatrix());
		globalStiffnessMatrix.mul(matrixT);
		matrixT.transpose();
		matrixT.mul(globalStiffnessMatrix);

		return matrixT;
	}

	/** {@inheritDoc} */
	public IVector getE(Element e) {
		IVector e1 = new IVector(e.getNumberOfDegreesOfFreedom());
		return e1;
	}

	/** {@inheritDoc} */
	public IVector getF(Element e) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getIncrementalA(Element e) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getIncrementalB(Element e) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getIncrementalC(Element e) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getTotalA(Element e) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getTotalB(Element e) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getTotalC(Element e) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public boolean isCombinable(AnalysisModel a) {
		// TODO Auto-generated method stub
		return false;
	}


	/**
	 * Return the bending problemdriver.
	 * @return the problemDrive
	 */
	public ProblemDriver getBendingProblemDriver() {
		return bendingProblemDriver;
	}

	/**
	 * @param bendingProblemDriver the problemDriver
	 */
	public void setBendingProblemDriver(ProblemDriver bendingProblemDriver) {
		this.bendingProblemDriver = bendingProblemDriver;
	}

	/**
	 * Return the membrane problemdriver.
	 * @return the problemDrive
	 */
	public ProblemDriver getMembraneProblemDriver() {
		return membraneProblemDriver;
	}

	/**
	 * @param membraneProblemDriver the problemDriver
	 */
	public void setMembraneProblemDriver(ProblemDriver membraneProblemDriver) {
		this.membraneProblemDriver = membraneProblemDriver;
	}

	/** {@inheritDoc} */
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

		IMatrix l = new IMatrix(6, 6);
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
		l.setElement(5, 3, lzx);
		l.setElement(5, 4, lzy);
		l.setElement(5, 5, lzz);

		int nNos = cN.getNumRow();
		IMatrix transf = new IMatrix(nNos * 6, nNos * 6);
		transf.setZero();
		
		// Inserting the l matrix at the node positions
		for (int k = 0; k < nNos; k++) {
			l.copySubMatrix(0, 0, 6, 6, 6 * k, 6 * k, transf);
		}
		return (transf);
	}
	
	/**
	 * Return the volume of the element.
	 * @param e The element for which the volume will be calculated
	 * @return the volume
	 */
	private double getVol(Element e) {
		int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
		IMatrix finalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
		finalStiffnessMatrix.setZero();
		ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
		AnalysisModel analysisModel = e.getAnalysisModel();
		Shape shape = e.getShape();    
		IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
		double vol = 0.0;
		while (gns.hasNext()) {
			Degeneration degeneration = gns.next();
			double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
			IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			double weight = degeneration.getRepresentation().getWeight();
			double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
			double integrationFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties()); 
			double coeff = e.getElmCoefficient() * integrationFactor;
			vol += weight * jac * coeff;
			}
		return vol;
	}

}
