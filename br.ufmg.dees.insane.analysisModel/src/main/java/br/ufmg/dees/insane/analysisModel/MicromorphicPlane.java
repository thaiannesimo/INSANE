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
 * A class representing a MicromorphicPlane.
 * @author Jamile Fuina
 * @since 12/06/2008
 */
public abstract class MicromorphicPlane extends AnalysisModel {

	/**
	 * Constructs a Plane Analysis Model to Micromorphic continuum.
	 */
	public MicromorphicPlane() {
	}
	
	/** 
	 * Returns the jacobian matrix.
	 * @param dl The matrix of local derivates.
	 * @param cN The matrix of nodal coordinates.
	 * @return dl * cN The jacobian matrix.
	 */
	protected IMatrix getJacobian(IMatrix dl, IMatrix cN) {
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
	protected IMatrix invertJacobian(IMatrix a)	{
		IMatrix b = new IMatrix(2, 2);
		b.setZero();
		b.setElement(0, 0, a.getElement(1, 1));
		b.setElement(0, 1, ((-1) * (a.getElement(1, 0))));
		b.setElement(1, 0, ((-1) * (a.getElement(0, 1))));
		b.setElement(1, 1, a.getElement(0, 0));
		b.transpose();
		b.setScale(1.0 / a.determinantLU());
		return (b);
	}
	
	/** {@inheritDoc} */
	@Override
	public int getDominion() {
		return 2;
	}	
	
	/** {@inheritDoc} */
	@Override
	public double getIntegrationFactor(IVector n, IMatrix cN, GeometricProperties gps) {
		return (gps.getThickness());
	}
	
	/** {@inheritDoc} */
	@Override
	public double getJacobianTransformation(IMatrix dl, IMatrix cN) {
		IMatrix jacobian = new IMatrix(this.getDominion(), this.getDominion());
		jacobian.setZero();
		jacobian.mul(dl, cN);
		double detJ = jacobian.determinantLU();
		return detJ;
	}
	
	/** {@inheritDoc} */
	@Override
	public double[] getSpaceAngles(IMatrix dl, IMatrix cN) {
		double[] angles = {0, 0, 0};
		return angles;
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
	public IMatrix modifyDualInternalVariablesOperator(IMatrix e, GeometricProperties gps) {
		return e;
	}

	/** {@inheritDoc} */
	@Override
	public IVector modifyDualInternalVariablesVector(IVector s, GeometricProperties gps) {
		return s;
	}	


	}
