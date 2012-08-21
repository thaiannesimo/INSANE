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

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

import br.ufmg.dees.insane.util.geometricProperties.GeometricProperties;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;
import br.ufmg.dees.insane.util.scalarFunction.Increment;

/**
 * A class representing an analysis model of a LinkElement.
 * 
 * @author Saulo Silvestre, Roque Pitangueira, Samuel Penna
 * @since modified July 2012
 */
public abstract class BondAnalysisModel extends Line implements Serializable {

	private static final long serialVersionUID = 1L;

	@Override
	public abstract int getNdf();

	@Override
	public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getLabel() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public int getDominion() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public StringPointValues getDOFLabels() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<StringPointValues> getDOFLabels(int n) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public int getNumberOfDOF(int n) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public int getDOFindex(String s) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public boolean containsDOFlabel(String d) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public IMatrix modifyDualInternalVariablesOperator(IMatrix e, GeometricProperties gps) {
		return e;
	}

	/** {@inheritDoc} */
	public IVector modifyDualInternalVariablesVector(IVector s, GeometricProperties gps) {
		return s;
	}

	/**
	 * Returns the transformation matrix for the type of BondAnalysisModel.
	 * 
	 * @param angle Matrix with the Orientation of the local axis.
	 * @return The local stiffness matrix for the type of BondAnalysisModel.
	 */
	public abstract IMatrix getTransformationMatrix(IMatrix angle);

	/**
	 * M�todo respons�vel por montar a matriz de rigidez do sistema local
	 * 
	 * @param properties
	 * @return
	 */
	public IMatrix getLocalStiffnessMatrix(double[] properties) {
		// TODO Auto-generated method stub
		return null;
	}

	/**
	 * ????
	 * 
	 * @param
	 * @return
	 */
	public Increment getDeformedShape(HashMap<String, ArrayList<IPoint3d>> displacementDiagrams) {
		return null;
	}

	/**
	 * Retorna a Matriz B - descartar
	 * 
	 * @param
	 * @return
	 */
	public IMatrix getDualInternalVariablesOperator(IMatrix e) {
		// TODO Auto-generated method stub
		return null;
	}

	/**
	 * Retorna ?????
	 * 
	 * @param
	 * @return
	 */
	public IMatrix getStateVariablesOperator(IMatrix d, IVector n, IMatrix c) {
		// TODO Auto-generated method stub
		return null;
	}

	/**
	 * Retorna ?????
	 * 
	 * @param
	 * @return
	 */
	public int getNumberOfInternalVariables() {
		// TODO Auto-generated method stub
		return 0;
	}

	/**
	 * Retorna ?????
	 * 
	 * @param
	 * @return
	 */
	public int getNumberOfDualInternalVariables() {
		// TODO Auto-generated method stub
		return 0;
	}

	/**
	 * Retorna ?????
	 * 
	 * @param
	 * @return
	 */
	public String[] getInternalVariablesLabels() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String[] getDualInternalVariablesLabels() {
		// TODO Auto-generated method stub
		return null;
	}

}
