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
 * A class representing a link analysis model.
 * 
 * @author Saulo de Castro
 * @since June 2012
 */
public class LinkAnalysisModel extends ContactAnalysisModel {

	private static final long serialVersionUID = 1L;

	/** {@inheritDoc} */
	public int getNdf() {
		return 2;
	}

	/** {@inheritDoc} */
	public String getLabel() {
		return "LinkAnalysisModel";
	}

	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getDOFLabels()
	 * @return dof
	 */
	public StringPointValues getDOFLabels() {
		StringPointValues spv = new StringPointValues();
		spv.addPointValue("u");
		spv.addPointValue("v");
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
		if (s.trim().equals("u")) {
			return 0;
		} else if (s.trim().equals("v")) {
			return 1;
		} else {
			return -1;
		}
	}

	/** {@inheritDoc} */
	@Override
	public boolean containsDOFlabel(String s) {
		boolean b = false;
		if (s.trim().equals("u") || s.trim().equals("v")
				) {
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
		public int getDominion() {
		return 2;
	}

	/** {@inheritDoc} */
	public IMatrix getTransformationMatrix(double teta) {
		IMatrix t = new IMatrix(4, 4);
		t.addElement(1, 1, Math.cos(teta));
		t.addElement(1, 2, Math.sin(teta));
		t.addElement(2, 1, -Math.sin(teta));
		t.addElement(2, 2, Math.cos(teta));
		
		t.addElement(3, 3, Math.cos(teta));
		t.addElement(3, 4, Math.sin(teta));
		t.addElement(4, 3, -Math.sin(teta));
		t.addElement(3, 3, Math.cos(teta));
	
		return t;
	}

	@Override
	public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public int getNumberOfInternalVariables() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public int getNumberOfDualInternalVariables() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public String[] getInternalVariablesLabels() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String[] getDualInternalVariablesLabels() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
		// TODO Auto-generated method stub
		return null;
	}
	
}
