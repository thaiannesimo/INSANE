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

import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;

/**
 * A class representing an ReissnerMindlinPlatePoint analysis model.
 * @author Samir Silva
 * @since 19/09/2006, last modified October 2007
 */
public class ReissnerMindlinPlatePoint implements ContinuousPointModel, Serializable  {

	private static final long serialVersionUID = 1L;

	@Override
	public IMatrix getInternalVariableOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
		IMatrix l = new IMatrix(5,5);
		l.setZero();
		l.setElement(0,0,c.getElement(2,0));
		l.setElement(1,1,c.getElement(2,0));
		l.setElement(2,2,c.getElement(2,0));
		l.setElement(3,3,1);
		l.setElement(4,4,1);
		return l;
	}

	@Override
	public IMatrix modifyInternalVariableOperator(IMatrix e, IMatrix m) {
		return e;
	}

	@Override
	public IMatrix getDualInternalVariableOperator(IMatrix e) {
		IMatrix d = new IMatrix(5,5);
		d.setZero();
		double Ex = e.getElement(0,0);
		double Ey = e.getElement(1,1);
		double vxy = e.getElement(0,1);
		double vyx = e.getElement(1,0);
		double Gxy = e.getElement(3,3);
		double Gxz = e.getElement(4,4);
		double Gyz = e.getElement(5,5);
		double k = (1/(1-(vxy*vyx)));

		d.setElement(0,0,(k*Ex));
		d.setElement(0,1,(k*vxy*Ex));
		d.setElement(1,0,(k*vyx*Ex));
		d.setElement(1,1,(k*Ey));
		d.setElement(2,2,(k*(1-(vyx*vxy))*Gxy));

		d.setElement(3,3,(5*Gxz/6));
		d.setElement(4,4,(5*Gyz/6));
		return(d); 
	}

	@Override
	public int getNumberOfInternalVariables(){
		return 5; 
	}

	@Override
	public int getNumberOfDualInternalVariables(){
		return 5; 
	}

	@Override
	public IMatrix getInternalVariablesTensor(IVector a, IMatrix b){
		return toTensor(a);	
	}

	@Override
	public String[] getInternalVariablesLabels() {
		//EPSILONxx, EPSILONyy, EPSILONxy, GAMAxz, GAMAyz
		String[] Dlabels = {"\u03b5xx", "\u03b5yy", "\u03b5xy", "\u03b3xz", "\u03b3yz"};
		return Dlabels;
	}

	@Override
	public String[] getDualInternalVariablesLabels() {
		//SIGMAxx, SIGMAyy, TAUxy, TAUxz, TAUyz
		String[] Dlabels = {"\u03c3xx", "\u03c3yy", "\u03c4xy", "\u03c4xz", "\u03c4yz"};
		return Dlabels;
	}

	@Override
	public IVector expandVector(IVector a){
		IVector Vector = new IVector(6);
		Vector.setElement(0,a.getElement(0));
		Vector.setElement(1,a.getElement(1));
		Vector.setElement(2,a.getElement(2));
		Vector.setElement(3,a.getElement(3));
		Vector.setElement(4,a.getElement(4));
		return Vector;
	}

	@Override
	public IMatrix toTensor(IVector a){
		IMatrix Tensor = new IMatrix(3,3);
		Tensor.setZero();
		Tensor.setElement(0,0,a.getElement(0));
		Tensor.setElement(0,1,a.getElement(2));
		Tensor.setElement(0,2,a.getElement(3));
		Tensor.setElement(1,0,a.getElement(2));
		Tensor.setElement(1,1,a.getElement(1));
		Tensor.setElement(1,2,a.getElement(4));
		Tensor.setElement(2,0,a.getElement(3));
		Tensor.setElement(2,1,a.getElement(4));
		return Tensor;
	}

	@Override
	public IVector reducedVector(IVector a){
		IVector Vector = new IVector(5);
		Vector.setElement(0,a.getElement(0));
		Vector.setElement(1,a.getElement(1));
		Vector.setElement(2,a.getElement(2));
		Vector.setElement(3,a.getElement(3));
		Vector.setElement(4,a.getElement(4));
		return Vector;
	}

	@Override
	public IVector toVector(IMatrix a){
		IVector Vector = new IVector(5);
		Vector.setElement(0,a.getElement(0,0));
		Vector.setElement(1,a.getElement(1,1));
		Vector.setElement(2,a.getElement(0,1));
		Vector.setElement(3,a.getElement(0,2));
		Vector.setElement(4,a.getElement(1,2));
		return Vector;
	}

	@Override
	public String getLabel() {
		return "ReissnerMindlinPlatePoint";
	}

}