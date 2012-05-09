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
 * A class representing a BemAnalysisModel for Plane problems.
 * Temporary.
 * @author Filipe Emanuel
 * @since September 2011
 */

public class BemSolid extends BemAnalysisModel {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	/** {@inheritDoc}*/
	@Override
	public String getLabel() {
		return "BemSolid";
	}
	
	/** {@inheritDoc} */
	@Override
	public String[] getDualInternalVariablesLabels() {
		// "sigmaXX", "sigmaYY", "sigmaZZ", "tauXY", "tauXZ", "tauYZ"
		String[] dLabels = {"\u03c3xx", "\u03c3yy", "\u03c3zz", "\u03c3xy", "\u03c3xz", "\u03c3yz"};
		return dLabels;
	}

	/** {@inheritDoc} */
	@Override
	public String[] getInternalVariablesLabels() {
		// "epsilonXX", "epsilonYY", "epsilonZZ", "gammaXY", "gammaXZ", "gammaYZ"
		String[] dLabels = {"\u03b5xx", "\u03b5yy", "\u03b5zz", "2\u03b5xy", "2\u03b5xz", "2\u03b5yz"};
		return dLabels;
	}
	
	/** {@inheritDoc} */
	@Override
	public int getDominion() {
		return 3;
	}
	

	/** {@inheritDoc}*/
	@Override
	public StringPointValues getDOFLabels() {
		StringPointValues spv = new StringPointValues();
		spv.addPointValue("Dx");
		spv.addPointValue("Dy");
		spv.addPointValue("Dz");
		return spv;
	}
	
	@Override
	public int getNumberOfInternalVariables() {
		return 6;
	}

	@Override
	public int getNumberOfDualInternalVariables() {
		return 6;
	}
	
	/** {@inheritDoc} */
	@Override
	public int getNumberOfDOF(int n) {
		return 3 * n;
	}

	/** {@inheritDoc}*/
	@Override
	public IVector getNormal(IMatrix derivedShapeFunction, IMatrix cartesianNodalCoordsMatrix) {		
		IMatrix tangentVectors = derivedShapeFunction.multMatrixByMatrix(cartesianNodalCoordsMatrix);
		IVector vNormal = new IVector(3);
		IVector tg1 = new IVector(3); tangentVectors.getRow(0, tg1);
		IVector tg2 = new IVector(3); tangentVectors.getRow(1, tg2);
		vNormal.cross(tg1, tg2);
		vNormal.scale(1 / vNormal.norm());
		return vNormal;		
	}

	/** {@inheritDoc}*/
	@Override
	public double getBoundaryElementJacobianTransformation(IMatrix dl, IMatrix cN) {
		
		IMatrix tangentVectors = dl.multMatrixByMatrix(cN);
		IVector vNormal = new IVector(3);
		IVector tg1 = new IVector(3); tangentVectors.getRow(0, tg1);
		IVector tg2 = new IVector(3); tangentVectors.getRow(1, tg2);
		vNormal.cross(tg1, tg2);
		
		return vNormal.norm();
	}
	
	/** {@inheritDoc}*/
	@Override
	public double getDomainCellJacobianTransformation(IMatrix dl, IMatrix cN) {
		
		IMatrix tangentVectors = dl.multMatrixByMatrix(cN);
		
		double jac = tangentVectors.determinantLU();
		
		return jac;
		
	}
	
	/** {@inheritDoc}*/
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
	public IVector modifyDualInternalVariablesVector(IVector s, GeometricProperties gps) {
		return s;
	}
	
	/** {@inheritDoc}*/
	@Override
	public IMatrix modifyDualInternalVariablesOperator(IMatrix e, GeometricProperties gps) {
		return e;
	}

}
