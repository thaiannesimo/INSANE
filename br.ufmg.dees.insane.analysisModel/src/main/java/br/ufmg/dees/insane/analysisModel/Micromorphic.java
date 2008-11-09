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
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;


/** 
 * A class representing a MicromorphicPlane.
 * @author Jamile Fuina
 * @since 05/08/2008
 */
public abstract class Micromorphic extends AnalysisModel {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs a Plane Analysis Model to Micromorphic continuum.
	 */
	public Micromorphic() {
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
	
	/**
	 * Returns the P matrix used to calculate J2 and the gradient of yield surface w.r.t. the stress components in associative plasticity.
	 * @return The P matrix used to calculate J2 and the gradient of yield surface w.r.t. the stress components in associative plasticity.
	 */
	public IMatrix getPMatrix() {
		throw new UnsupportedOperationException("Operation not supported");
	}
	
	/** 
	 * Expands the full vector containing internal variables and dual internal variables of the microstretch continuum to a second order tensor
	 * containing strain or stress associated to change of dimensions and distortion. 
	 * @param a The IVector containing internal variables and dual internal variables of the microstretch continuum.
	 * @return The second order tensor containing strain or stress associated to change of dimensions and distortion. 	 
	 */
	public Tensor getStressOrStrainTensor(IVector a) {
		Tensor aux = new Tensor(2);
		aux.setElement(0, 0, a.getElement(0));
		aux.setElement(0, 1, a.getElement(1));
		aux.setElement(0, 2, a.getElement(2));
		aux.setElement(1, 0, a.getElement(3));
		aux.setElement(1, 1, a.getElement(4));
		aux.setElement(1, 2, a.getElement(5));
		aux.setElement(2, 0, a.getElement(6));
		aux.setElement(2, 1, a.getElement(7));
		aux.setElement(2, 2, a.getElement(8));
		return aux;
	}
	
	/** 
	 * Expands the full vector containing internal variables and dual internal variables of the microstretch continuum to a second order tensor
	 * containing curvatures or couple-stress associated to curvatures and twist of microstructure. 
	 * @param a The IVector containing internal variables and dual internal variables of the microstretch continuum.
	 * @return The second order tensor containing curvatures or couple-stress associated to curvatures and twist of microstructure. 	 
	 */
	public Tensor getCoupleStressOrCurvaturesTensor(IVector a) {
		Tensor aux = new Tensor(2);
		aux.setElement(0, 0, a.getElement(9));
		aux.setElement(0, 1, a.getElement(10));
		aux.setElement(0, 2, a.getElement(11));
		aux.setElement(1, 0, a.getElement(12));
		aux.setElement(1, 1, a.getElement(13));
		aux.setElement(1, 2, a.getElement(14));
		aux.setElement(2, 0, a.getElement(15));
		aux.setElement(2, 1, a.getElement(16));
		aux.setElement(2, 2, a.getElement(17));
		return aux;
	}
	
	/** 
	 * Expands the full vector containing internal variables and dual internal variables of the microstretch continuum to a first order tensor
	 * containing gradient of the volumetric microexpansion or microforce. 
	 * @param a The IVector containing internal variables and dual internal variables of the microstretch continuum.
	 * @return The first order tensor containing gradient of the volumetric microexpansion or microforce.  	 
	 */
	public Tensor getMicroforceOrGradMicroexpansionTensor(IVector a) {
		Tensor aux = new Tensor(1);
		aux.setElement(0, 0, a.getElement(19));
		aux.setElement(1, 0, a.getElement(20));
		aux.setElement(2, 0, a.getElement(21));
		return aux;
	}
	
}
