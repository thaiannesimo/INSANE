/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br/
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

import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/**
 * A class representing a line analysis model in 1D.
 * @author Marcelo Lucas, Roque Pitangueira, Flavio Fonseca
 * @since September 2004, last modified September 2007
 */
public class Line_1D extends Line {

	private static final long serialVersionUID = 1L;

	@Override
	protected int getNdf() {
		return 1;
	}

	@Override
	protected IVector getNormalVector(IMatrix a, IMatrix b) {
		int nNos = (a.getNumCol());
		IVector normal = new IVector(1);
		IVector vectorX = new IVector(nNos);
		IVector n_Xi = new IVector(nNos);
		
		normal.zero();
		vectorX.zero();
		n_Xi.zero();
 
		b.getColumn(0,vectorX);

		a.getRow(0,n_Xi);
		
		double dX_dXi = n_Xi.dot(vectorX);
		double dXi_dS = 1/(Math.sqrt((dX_dXi*dX_dXi)));
		
		normal.setElement(0,(dX_dXi*dXi_dS));
		
		return normal;
	}

	@Override
	public String getLabel() {
		return "Line_1D";
	}
	
	@Override
	public ArrayList<StringPointValues> getDOFLabels(int n) {
		ArrayList<StringPointValues> al = new ArrayList<StringPointValues>();
		StringPointValues spv = new StringPointValues();
	    spv.addPointValue("Dx");
		for(int i=0; i<n; i++) {
			al.add(i,spv);
		}
		return al;
	}

	@Override
	public int getDominion() {
		return 1;
	}

	@Override
	public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cn) {
		IMatrix t = new IMatrix(this.getNdf()*cn.getNumRow(), this.getNdf()*cn.getNumRow());
		t.setIdentity();
		return t;
	}

	
}