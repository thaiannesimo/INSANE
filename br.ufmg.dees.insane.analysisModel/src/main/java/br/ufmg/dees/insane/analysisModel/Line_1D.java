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

import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/**
 * A class representing a line analysis model in 1D.
 * @author Marcelo Lucas, Roque Pitangueira, Flavio Fonseca
 * @since September 2004, last modified December 2007
 */
public class Line_1D extends Line {

	private static final long serialVersionUID = 1L;

	/** {@inheritDoc}*/
	@Override
	protected int getNdf() {
		return 1;
	}
	
	/** {@inheritDoc}*/
	@Override
	public String getLabel() {
		return "Line_1D";
	}
	
	/** {@inheritDoc}*/
	@Override
	public StringPointValues getDOFLabels() {
		StringPointValues spv = new StringPointValues();
	    spv.addPointValue("Dx");
		
		return spv;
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
	public boolean containsDOFlabel(String s) {
		boolean b = false;
		if (s.trim().equals("Dx")) {
			b = true;
		}
		return b;
	}
	
	/** {@inheritDoc} */
	@Override
	public int getDOFindex(String s) {
		if (s.trim().equals("Dx")) {
			return 0;
		} else {
			return -1;
		}
	}
	
	/** {@inheritDoc} */
	@Override
	public int getNumberOfDOF(int n) {
		return n;
	}
	
	/** {@inheritDoc}*/
	@Override
	public int getDominion() {
		return 1;
	}

	/** {@inheritDoc}*/
	@Override
	public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cn) {
		IMatrix t = new IMatrix(this.getNdf() * cn.getNumRow(), this.getNdf() * cn.getNumRow());
		t.setIdentity();
		return t;
	}
	
	/** {@inheritDoc}*/
	@Override
	public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
		
		IMatrix b = new IMatrix(1, d.getNumCol());
		b.setZero();
		for (int i = 0; i < b.getNumCol(); i++) {
			b.setElement(0, i, d.getElement(0, i));
		}
				
		double jacobian = this.getJacobianTransformation(d, c);
		b.scale(1 / jacobian);
		
		return b;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c, IMatrix u) {
		// Geometrically non-linear analysis not possible 
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getNonLinearDualInternalVariablesMatrix(IVector a) {
		// Geometrically non-linear analysis not possible
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getNonLinearInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
		// Geometrically non-linear analysis not possible
		return null;
	}
	
	/** {@inheritDoc} */
	@Override
	public IVector getAlmansiInternalVariables(IMatrix d, IMatrix d2, IVector n, IMatrix c, IMatrix u) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IVector getGreenInternalVariables(IMatrix d, IMatrix d2, IVector n, IMatrix c, IMatrix u) {
		// TODO Auto-generated method stub
		return null;
	}
	
}
