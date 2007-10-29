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
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.IVector;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/**
 * A class representing a line analysis model in 2D.
 * @author Marcelo Lucas, Roque Pitangueira, Flavio Fonseca
 * @since September 2004, last modified September 2007
 */
public class Line_2D extends Line {

	private static final long serialVersionUID = 1L;

	@Override
	protected int getNdf() {
		return 2;
	}

	@Override
	protected IVector getNormalVector(IMatrix a, IMatrix b) {
		int nNos = (a.getNumCol());
		IVector normal = new IVector(2);
		IVector vectorX = new IVector(nNos);
		IVector vectorY = new IVector(nNos);
		IVector n_Xi = new IVector(nNos);
		
		normal.zero();
		vectorX.zero();
		vectorY.zero();
		n_Xi.zero();
		
		for(int i = 0; i < nNos; i++) {
			vectorX.setElement(i,b.getElement(i,0));
			vectorY.setElement(i,b.getElement(i,1));
		}
		
		a.getRow(0,n_Xi);
		
		double dX_dXi = n_Xi.dot(vectorX);
		double dY_dXi = n_Xi.dot(vectorY);
		double dXi_dS = 1/(Math.sqrt((dX_dXi*dX_dXi)+(dY_dXi*dY_dXi)));
		
		normal.setElement(0,(dX_dXi*dXi_dS));
		normal.setElement(1,(dY_dXi*dXi_dS));
		
		return normal;
	}
	
	@Override
	public String getLabel() {
		return "Line_2D";
	}
	
	@Override
	public ArrayList<StringPointValues> getDOFLabels(int n) {
		ArrayList<StringPointValues> al = new ArrayList<StringPointValues>();
		StringPointValues spv = new StringPointValues();
	    spv.addPointValue("Dx");
	    spv.addPointValue("Dy");
		for(int i=0; i<n; i++) {
			al.add(i,spv);
		}
		return al;
	}
	
	@Override
	public int getDominion() {
		return 2;
	}

	@Override
	public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cn) {
		IMatrix t = new IMatrix(2*cn.getNumRow(), 2*cn.getNumRow());
		t.setZero();
		
		IPoint3d point1 = new IPoint3d(cn.getElement(0,0), cn.getElement(0,1));
		IPoint3d point2 = new IPoint3d(cn.getElement(1,0), cn.getElement(1,1));
		double l = point1.distance(point2);
		double sin = (cn.getElement(1,1) - cn.getElement(0,1)) / l;
		double cos = (cn.getElement(1,0) - cn.getElement(0,0)) / l;
		
		//One node transformation matrix
		IMatrix r = new IMatrix(2,2);
		r.setElement(0,0, cos);
		r.setElement(0,1, sin);
		r.setElement(1,0, -sin);
		r.setElement(1,1, cos);
		
		for (int i=0; i<cn.getNumRow(); i++) {
			r.copySubMatrix(0, 0, 1, 1, 2*i, 2*i, t);
		}
		
		return t;
	}

}