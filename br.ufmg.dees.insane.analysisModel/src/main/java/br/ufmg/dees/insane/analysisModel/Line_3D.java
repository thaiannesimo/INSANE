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
 * A class representing a line analysis model in 3D.
 * @author Marcelo Lucas, Roque Pitangueira, Flavio Fonseca
 * @since September 2004, last modified September 2007
 */
public class Line_3D extends Line {

	private static final long serialVersionUID = 1L;

	@Override
	protected int getNdf() {
		return 3;
	}

	@Override
	protected IVector getNormalVector(IMatrix a, IMatrix b) {
		int nNos = (a.getNumCol());
		IVector normal = new IVector(3);
		IVector vectorX = new IVector(nNos);
		IVector vectorY = new IVector(nNos);
		IVector vectorZ = new IVector(nNos);
		IVector n_Xi = new IVector(nNos);

		normal.zero();
		vectorX.zero();
		vectorY.zero();
		vectorZ.zero();
		n_Xi.zero();

		for(int i = 0; i < nNos; i++)
		{
			vectorX.setElement(i,b.getElement(3*i,0));
			vectorY.setElement(i,b.getElement(3*i+1,0));
			vectorZ.setElement(i,b.getElement(3*i+2,0));
		}

		a.getRow(0,n_Xi);

		double dX_dXi = n_Xi.dot(vectorX);
		double dY_dXi = n_Xi.dot(vectorY);
		double dZ_dXi = n_Xi.dot(vectorZ);
		double dXi_dS = 1/(Math.sqrt((dX_dXi*dX_dXi)+(dY_dXi*dY_dXi)+(dZ_dXi*dZ_dXi)));

		normal.setElement(0,(dX_dXi*dXi_dS));
		normal.setElement(1,(dY_dXi*dXi_dS));
		normal.setElement(2,(dZ_dXi*dXi_dS));

		return normal;
	}

	@Override
	public String getLabel() {
		return "Line_3D";
	}

	@Override
	public ArrayList<StringPointValues> getDOFLabels(int n) {
		ArrayList<StringPointValues> al = new ArrayList<StringPointValues>();
		StringPointValues spv = new StringPointValues();
		spv.addPointValue("Dx");
		spv.addPointValue("Dy");
		spv.addPointValue("Dz");
		for(int i=0; i<n; i++) {
			al.add(i,spv);
		}
		return al;
	}
	
	@Override
	public int getDominion() {
		return 3;
	}

	@Override
	public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cn) {
		// TODO Auto-generated method stub
		return null;
	}

}