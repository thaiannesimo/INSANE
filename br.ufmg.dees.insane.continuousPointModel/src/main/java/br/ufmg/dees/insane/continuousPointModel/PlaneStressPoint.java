/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2006
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.dees.ufmg.br/insane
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

/** A class representing PlaneStressPoint
 * @author Jamile Fuina, Flavio
 * @since October, 2006
 */
public class PlaneStressPoint implements ContinuousPointModel, Serializable {

	private static final long serialVersionUID = 1L;

	/**Constructs a Plane Stress Analysis Model.*/
	public PlaneStressPoint()
	{
		super();
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getLabel()
	 */
	public String getLabel() {
		return "PlaneStressPoint";
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getDualInternalVariableOperator(br.ufmg.dees.insane.util.IMatrix)
	 */
	public IMatrix getDualInternalVariableOperator(IMatrix e){
		IMatrix d = new IMatrix(3,3);
		d.setZero();

		double Ex  = e.getElement(0,0);
		double vxy = e.getElement(0,1);

		double vyx = e.getElement(1,0);
		double Ey  = e.getElement(1,1);

		double Gxy = e.getElement(3,3);

		double k = (1/(1-vxy*vyx));

		d.setElement(0,0,k*Ex);
		d.setElement(0,1,k*vxy*Ex);
		d.setElement(0,2,0);
		d.setElement(1,0,k*vyx*Ey);
		d.setElement(1,1,k*Ey);
		d.setElement(1,2,0);
		d.setElement(2,0,0);
		d.setElement(2,1,0);
		d.setElement(2,2,k*(1-vxy*vyx)*Gxy);
		return(d);
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getNumberOfInternalVariables()
	 */
	public int getNumberOfInternalVariables(){
		return 3;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getNumberOfDualInternalVariables()
	 */
	public int getNumberOfDualInternalVariables(){
		return 3;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getInternalVariablesDirLabels()
	 */
	public String[] getInternalVariablesLabels(){
		String[] Dlabels = {"xx", "yy", "xy"};
		return Dlabels;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getInternalDualVariablesDirLabels()
	 */
	public String[] getDualInternalVariablesLabels(){
		String[] Dlabels = {"xx", "yy", "xy"};
		return Dlabels;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#expandVector(br.ufmg.dees.insane.util.IVector)
	 */
	public IVector expandVector(IVector a){
		IVector Vector = new IVector(6);
		Vector.setElement(0,a.getElement(0));
		Vector.setElement(1,a.getElement(1));
		Vector.setElement(3,a.getElement(2));
		return Vector;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#expandTensor(br.ufmg.dees.insane.util.IVector)
	 */
	public IMatrix toTensor(IVector a){
		IMatrix Tensor = new IMatrix(3,3);
		Tensor.setElement(0,0,a.getElement(0));
		Tensor.setElement(0,1,a.getElement(2));
		Tensor.setElement(1,1,a.getElement(1));
		Tensor.setElement(1,0,a.getElement(2));
		return Tensor;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#reduceVector(br.ufmg.dees.insane.util.IVector)
	 */
	public IVector reducedVector(IVector a){
		IVector Vector = new IVector(3);
		Vector.setElement(0,a.getElement(0));
		Vector.setElement(1,a.getElement(1));
		Vector.setElement(2,a.getElement(3));
		return Vector;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#reduceTensor(br.ufmg.dees.insane.util.IMatrix)
	 */
	public IVector toVector(IMatrix a){
		IVector Vector = new IVector(3);
		Vector.setElement(0,a.getElement(0,0));
		Vector.setElement(1,a.getElement(1,1));
		Vector.setElement(2,a.getElement(0,1));
		return Vector;
	}

	public IMatrix getInternalVariableOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
		IMatrix l = new IMatrix(3,3);
		l.setIdentity();
		return l;
	}

	public IMatrix modifyInternalVariableOperator(IMatrix e, IMatrix p) {
		return e;
	}

	@Override
	public IMatrix getInternalVariablesTensor(IVector a, IMatrix b) {
		IMatrix Tensor = new IMatrix(3,3);
		Tensor.setElement(0,0,a.getElement(0));
		Tensor.setElement(0,1,a.getElement(2));
		Tensor.setElement(1,1,a.getElement(1));
		Tensor.setElement(1,0,a.getElement(2));
		Tensor.setElement(2,2,(-b.getElement(2,0)/(1.0 - b.getElement(2,0)))*(a.getElement(0)+a.getElement(1)));
		return Tensor;
	}


}