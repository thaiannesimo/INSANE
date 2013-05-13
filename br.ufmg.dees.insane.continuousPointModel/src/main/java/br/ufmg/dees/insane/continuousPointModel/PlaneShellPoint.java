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
package br.ufmg.dees.insane.continuousPointModel;

import java.io.Serializable;

import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * A class representing an PlaneShellPoint analysis model.
 * @author Samuel Penna, Roque Pitangueira
 * @since 13/05/2013
 */
public class PlaneShellPoint extends ContinuousPointModel implements Serializable  {

	private static final long serialVersionUID = 1L;
	private ContinuousPointModel bendingPointModel;
	private ContinuousPointModel membranePointModel;
	
	/** {@inheritDoc} */
	@Override
	public IMatrix getInternalVariableOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
		return this.bendingPointModel.getInternalVariableOperator(d, d2, n, c);
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix modifyInternalVariableOperator(IMatrix e, IMatrix m) {
		return e;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getDualInternalVariableOperator(IMatrix e) {
		return this.bendingPointModel.getDualInternalVariableOperator(e);
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfInternalVariables() {
		return this.bendingPointModel.getNumberOfInternalVariables(); 
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfDualInternalVariables() {
		return this.bendingPointModel.getNumberOfDualInternalVariables(); 
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getInternalVariablesTensor(IVector a, IMatrix b) {
		return toTensor(a);	
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix getActiveInternalVariablesTensor(IVector a) {
		return this.bendingPointModel.getActiveInternalVariablesTensor(a);
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getStrainTransformationMatrix(IMatrix eigenVectors) {
		return this.bendingPointModel.getStrainTransformationMatrix(eigenVectors);
	}
	
	/** {@inheritDoc} */
	@Override
	public String[] getInternalVariablesLabels() {
		return this.bendingPointModel.getInternalVariablesLabels();
	}

	/** {@inheritDoc} */
	@Override
	public String[] getDualInternalVariablesLabels() {
		return this.bendingPointModel.getDualInternalVariablesLabels();
	}

	/** {@inheritDoc} */
	@Override
	public IVector expandVector(IVector a) {
		return this.bendingPointModel.expandVector(a);
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix toTensor(IVector a) {
		return this.bendingPointModel.toTensor(a);
	}

	/** {@inheritDoc} */
	@Override
	public IVector reducedVector(IVector a) {
		return this.bendingPointModel.reducedVector(a);
	}

	/** {@inheritDoc} */
	@Override
	public IVector toVector(IMatrix a) {
		return this.bendingPointModel.toVector(a);
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix reduceToMatrix(Tensor tensor) {
		return this.bendingPointModel.reduceToMatrix(tensor);
	}
	
	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return this.bendingPointModel.getLabel();
	}

	public ContinuousPointModel getBendingPointModel() {
		return this.bendingPointModel;
	}

	public void setBendingPointModel(ContinuousPointModel bendingPointModel) {
		this.bendingPointModel = bendingPointModel;
	}

	public ContinuousPointModel getMembranePointModel() {
		return this.membranePointModel;
	}

	public void setMembranePointModel(ContinuousPointModel membranePointModel) {
		this.membranePointModel = membranePointModel;
	}
	
}
