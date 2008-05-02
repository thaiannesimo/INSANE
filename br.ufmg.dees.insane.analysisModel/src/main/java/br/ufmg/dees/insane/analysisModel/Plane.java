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
package br.ufmg.dees.insane.analysisModel;

import java.util.ArrayList;

import br.ufmg.dees.insane.util.geometricProperties.GeometricProperties;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/** 
 * A class representing Plane.
 * @author Jamile Fuina
 * @since 05/05/2005
 */
public abstract class Plane implements AnalysisModel {

	/**
	 * Constructs a Plane Analysis Model.
	 */
	public Plane() {
	}

	/** {@inheritDoc}*/
	@Override
	public IMatrix getStateVariablesOperator(IMatrix d, IVector n, IMatrix c) {
		IMatrix matrixN = new IMatrix(2, 2 * (n.getSize()));
		matrixN.setZero();
		for (int i = 0; i < (n.getSize()); i++) {
			for (int j = 0; j < 2; j++) {
				matrixN.setElement(j, (2 * i) + j, n.getElement(i));
			}
		}
		return matrixN;
	}

	/** {@inheritDoc}*/
	@Override
	public double getIntegrationFactor(IVector n, IMatrix cN, GeometricProperties gps) {
		return (gps.getThickness());
	}

	/** {@inheritDoc}*/
	@Override
	public int getDominion() {
		return 2;
	}

	/** {@inheritDoc}*/
	@Override
	public IMatrix getGeometricOperator(IVector n) { 
		IMatrix matrixN = new IMatrix(3, 3 * n.getSize());
		matrixN.setZero();
		for (int i = 0; i < (n.getSize()); i++) {
			for (int j = 0; j < 3; j++) {
				matrixN.setElement(j, (3 * i) + j, n.getElement(i));
			}
		}
		return matrixN;
	}

	/** {@inheritDoc}*/
	@Override
	public IMatrix modifyDualInternalVariablesOperator(IMatrix e, GeometricProperties gps) {
		return e;
	}

	/** {@inheritDoc} */
	@Override
	public IVector modifyDualInternalVariablesVector(IVector s, GeometricProperties gps) {
		return s;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix modifyInternalVariablesOperator(IMatrix e, IMatrix p) {
		return e;
	}
	
	/**
	 * completar.
	 * @param s completar
	 * @return completar
	 */
	public abstract IVector getDeviatoricDualInternalVariable(IVector s);

	/**
	 * completar.
	 * @param e completar
	 * @param b completar
	 * @return completar
	 */
	public abstract IVector getDeviatoricInternalVariables(IVector e, IMatrix b);

	/** {@inheritDoc} */
	@Override
	public double getJacobianTransformation(IMatrix dl, IMatrix cN)	{
		IMatrix jacobian = new IMatrix(this.getDominion(), this.getDominion());
		jacobian.setZero();
		jacobian.mul(dl, cN);
		double detJ = jacobian.determinantLU();
		return detJ;
	}

	/** 
	 * Returns the jacobian matrix.
	 * @param dl The matrix of local derivates.
	 * @param cN The matrix of nodal coordinates.
	 * @return dl * cN The jacobian matrix.
	 */
	public IMatrix getJacobian(IMatrix dl, IMatrix cN) {
		IMatrix jacobian = new IMatrix(this.getDominion(), this.getDominion());
		jacobian.setZero();
		jacobian.mul(dl, cN);
		return jacobian;
	}

	/** 
	 * Returns the inverse of jacobian matrix.
	 * @param a The jacobian matrix.
	 * @return the inverse of jacobian matrix.
	 */
	public IMatrix invertJacobian(IMatrix a)	{
		IMatrix b = new IMatrix(2, 2);
		b.setZero();
		b.setElement(0, 0, a.getElement(1, 1));
		b.setElement(0, 1, -1.0 * a.getElement(1, 0));
		b.setElement(1, 0, -1.0 * a.getElement(0, 1));
		b.setElement(1, 1, a.getElement(0, 0));
		b.transpose();
		b.setScale(1.0 / a.determinantLU());
		return b;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
		IMatrix transf = new IMatrix(dl.getNumCol() * 2, dl.getNumCol() * 2);
		transf.setIdentity();
		return transf;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getRotationMatrix(IMatrix dl, IMatrix cN) {
		IMatrix r = new IMatrix(3, 3);
		r.setIdentity();
		return r;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getTranslationMatrix(IMatrix dl, IMatrix cN) {
		IMatrix r = new IMatrix(3, 3);
		r.setZero();
		return r;
	}

	/** {@inheritDoc} */
	@Override
	public double[] getSpaceAngles(IMatrix dl, IMatrix cN) {
		double[] angles = {0, 0, 0};
		return angles;
	}

	/** {@inheritDoc} */
	@Override
	public StringPointValues getDOFLabels() {
		StringPointValues spv = new StringPointValues();
		spv.addPointValue("Dx");
		spv.addPointValue("Dy");
		return spv;
	}

	/** {@inheritDoc} */
	@Override
	public ArrayList<StringPointValues> getDOFLabels(int n) {
		ArrayList<StringPointValues> al = new ArrayList<StringPointValues>();
		StringPointValues spv = this.getDOFLabels();
		for (int i = 0; i < n; i++) {
			al.add(i, spv);
		}
		return al;
	}
	
	/** {@inheritDoc} */
	@Override
	public int getDOFindex(String s) {
		if (s.trim().equals("Dx")) {
			return 0;
		} else if (s.trim().equals("Dy")) {
			return 1;
		} else {
			return -1;
		}
	}
	
	/** {@inheritDoc} */
	@Override
	public boolean containsDOFlabel(String s) {
		boolean b = false;
		if (s.trim().equals("Dx") 
				|| s.trim().equals("Dy")) {
			b = true;
		}
		return b;
	}
	
	/** {@inheritDoc} */
	@Override
	public int getNumberOfDOF(int n) {
		return 2 * n;
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix getNonLinearInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
		int nNos = d.getNumCol();
		IMatrix dG = new IMatrix(2, d.getNumCol());
		IMatrix b = new IMatrix(4, 2 * nNos);
		dG.setZero();
		b.setZero();
		IMatrix j1 = this.invertJacobian(this.getJacobian(d, c));
		dG.mul(j1, d);
		for (int i = 0; i < nNos; i++) {
			b.setElement(0, 2 * i, dG.getElement(0, i));
			b.setElement(1, 2 * i, dG.getElement(1, i));
			b.setElement(2, 2 * i + 1, dG.getElement(0, i));
			b.setElement(3, 2 * i + 1, dG.getElement(1, i));
		}
		return b;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix modifyNonLinearInternalVariablesOperator(IMatrix e, IMatrix p) {
		return e;
	}

	/** {@inheritDoc} */
	@Override
	public IVector getAlmansiInternalVariables(IMatrix d, IMatrix d2, IVector n, IMatrix c, IMatrix u) {
		IMatrix ucn = new IMatrix(c.getNumRow(), c.getNumCol());
		ucn.add(c, u);
		IVector displ = new IVector(u.getNumRow() * u.getNumCol());
		int k = 0;
		for (int i = 0; i < u.getNumRow(); i++) {
			for (int j = 0; j < u.getNumCol(); j++) {
				displ.setElement(k, u.getElement(i, j));
				k++;
			}
		}
		IMatrix t = this.getTransformationMatrix(d, ucn);
		IMatrix matrixB = this.getInternalVariablesOperator(d, d2, n, ucn);
		this.modifyInternalVariablesOperator(matrixB, null);
		IMatrix matrixB1 = this.getInternalVariablesOperator(d, d2, n, ucn, u);
		this.modifyInternalVariablesOperator(matrixB1, null);

		IVector displ2 = t.mul(displ);
		IVector linearIntVar = new IVector(matrixB.getNumRow());
		linearIntVar = matrixB.mul(displ2);
		IVector nonLinearIntVar = new IVector(matrixB.getNumRow());
		nonLinearIntVar = matrixB1.mul(displ2);
		nonLinearIntVar.scale(-0.5);
		linearIntVar.add(nonLinearIntVar);
		
		return linearIntVar;
		
	}

	/** {@inheritDoc} */
	@Override
	public IVector getGreenInternalVariables(IMatrix d, IMatrix d2, IVector n, IMatrix c, IMatrix u) {
		IVector displ = new IVector(u.getNumRow() * u.getNumCol());
		int k = 0;
		for (int i = 0; i < u.getNumRow(); i++) {
			for (int j = 0; j < u.getNumCol(); j++) {
				displ.setElement(k, u.getElement(i, j));
				k++;
			}
		}
		IMatrix t = this.getTransformationMatrix(d, c);
		IMatrix matrixB = this.getInternalVariablesOperator(d, d2, n, c);
		this.modifyInternalVariablesOperator(matrixB, null);
		IMatrix matrixB1 = this.getInternalVariablesOperator(d, d2, n, c, u);
		this.modifyInternalVariablesOperator(matrixB1, null);

		IVector displ2 = t.mul(displ);
		IVector linearIntVar = new IVector(matrixB.getNumRow());
		linearIntVar = matrixB.mul(displ2);
		IVector nonLinearIntVar = new IVector(matrixB.getNumRow());
		nonLinearIntVar = matrixB1.mul(displ2);
		nonLinearIntVar.scale(0.5);
		linearIntVar.add(nonLinearIntVar);
		
		return linearIntVar;
		
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getPMatrix() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IVector getPrincipalDualInternalVariables(IVector s) {
		IVector principalStress = new IVector(2);
		double aux = Math.pow((s.getElement(0) - s.getElement(1)) / 2.0, 2.0) + (s.getElement(2) * s.getElement(2));
		double aux2 = (s.getElement(0) + s.getElement(1)) / 2.0 + Math.sqrt(aux);
		double aux3 = (s.getElement(0) + s.getElement(1)) / 2.0 - Math.sqrt(aux);
		if (aux2 > aux3) {
			principalStress.setElement(0, aux2);
			principalStress.setElement(1, aux3);
		} else {
			principalStress.setElement(0, aux3);
			principalStress.setElement(1, aux2);
		}
		return principalStress;
	}
	
	
	
}
