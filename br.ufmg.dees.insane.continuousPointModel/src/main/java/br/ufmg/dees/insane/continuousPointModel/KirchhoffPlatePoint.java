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
 * A class representing analysis model referring to the
 * elements of Kirchhoff Plate
 * @author Samir Silva
 * @since 19/09/2006, last modified October 2007
 */
public class KirchhoffPlatePoint implements ContinuousPointModel, Serializable  {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs a KirchhoffPlate AnalysisModel.
	 */
	public KirchhoffPlatePoint(){
	}

	@Override
	public IMatrix getInternalVariableOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c){
		IMatrix l = new IMatrix(3,3);
		l.setZero();
		l.setElement(0,0,c.getElement(2,0));
		l.setElement(1,1,c.getElement(2,0));
		l.setElement(2,2,c.getElement(2,0));
		return l;
	}

	@Override
	public IMatrix modifyInternalVariableOperator(IMatrix e, IMatrix p) {
		return e;
	}

	@Override
	public IMatrix getDualInternalVariableOperator(IMatrix e){
		IMatrix d = new IMatrix(3,3);
		d.setZero();
		double Ex = e.getElement(0,0);
		double Ey = e.getElement(1,1);
		double vxy = e.getElement(0,1);
		double vyx = e.getElement(1,0);
		double Gxy = e.getElement(3,3);
		double k = (1/(1-(vxy*vyx)));

		d.setElement(0,0,(k*Ex));
		d.setElement(0,1,(k*vxy*Ex));
		d.setElement(1,0,(k*vyx*Ex));
		d.setElement(1,1,(k*Ey));
		d.setElement(2,2,(k*(1-(vyx*vxy))*Gxy));
		return(d); 
	}

	@Override
	public int getNumberOfInternalVariables(){
		return 3; 
	}

	@Override
	public int getNumberOfDualInternalVariables(){
		return 3; 
	}

	@Override
	public IMatrix getInternalVariablesTensor(IVector a, IMatrix b){
		return toTensor(a);	
	}

	@Override
	public String[] getInternalVariablesLabels(){
		//EPSILONxx, EPSILONyy, GAMAxy
		String[] Dlabels = {"\u03b5xx", "\u03b5yy", "\u03b3xy"};
		return Dlabels;
	}

	@Override
	public String[] getDualInternalVariablesLabels(){
		//SIGMAxx, SIGMAyy, TAUxy
		String[] Dlabels = {"\u03c3xx", "\u03c3yy", "\u03c4xy"};
		return Dlabels;
	}

	@Override
	public IVector expandVector(IVector a){
		IVector Vector = new IVector(6);
		Vector.setElement(0,a.getElement(0));
		Vector.setElement(1,a.getElement(1));
		Vector.setElement(2,a.getElement(2));
		return Vector;
	}

	@Override
	public IMatrix toTensor(IVector a){
		IMatrix Tensor = new IMatrix(3,3);
		Tensor.setZero();
		Tensor.setElement(0,0,a.getElement(0));
		Tensor.setElement(0,1,a.getElement(2));
		Tensor.setElement(1,0,a.getElement(2));
		Tensor.setElement(1,1,a.getElement(1));
		return Tensor;
	}

	@Override
	public IVector reducedVector(IVector a){
		IVector Vector = new IVector(3);
		Vector.setElement(0,a.getElement(0));
		Vector.setElement(1,a.getElement(1));
		Vector.setElement(2,a.getElement(2));
		return Vector;
	}

	@Override
	public IVector toVector(IMatrix a){
		IVector Vector = new IVector(3);
		Vector.setElement(0,a.getElement(0,0));
		Vector.setElement(1,a.getElement(1,1));
		Vector.setElement(2,a.getElement(0,1));
		return Vector;
	}

	@Override
	public String getLabel(){
		return "KirchhoffPlatePoint";
	}

}