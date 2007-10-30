/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.inasne.dees.ufmg.br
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

import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;

/** 
 * A class representing a PolarPlaneStress
 * @author Jamile Fuina
 * @since 17/11/2005
 */
public class PolarPlaneStress extends PolarPlane implements Serializable{

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs a Polar Plane Stress Analysis Model.
	 */
	public PolarPlaneStress(){
		super();
	}

	@Override
	public IMatrix getInternalVariableOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
		int nNos = d.getNumCol();
		IMatrix dG = new IMatrix(2,d.getNumCol());
		IMatrix b = new IMatrix(6,(3*nNos));
		dG.setZero();
		b.setZero();
		IMatrix J1 = this.invertJacobian(this.getJacobian(d, c));
		dG.mul(J1,d);
		for(int i=0; i<nNos; i++) {
			b.setElement(0,(3*i),dG.getElement(0,i));
			b.setElement(1,((3*i)+1),dG.getElement(0,i));
			b.setElement(1,((3*i)+2),-n.getElement(i));
			b.setElement(2,(3*i),dG.getElement(1,i));
			b.setElement(2,((3*i)+2),n.getElement(i));
			b.setElement(3,((3*i)+1),dG.getElement(1,i));
			b.setElement(4,((3*i)+2),dG.getElement(0,i));
			b.setElement(5,((3*i)+2),dG.getElement(1,i));
		}
		return(b);
	}

	@Override
	public IMatrix modifyInternalVariableOperator(IMatrix e, IMatrix p) {
		double lf = p.getElement(3,0);
		int nNos = (e.getNumCol())/3;
		for(int i=0; i<nNos; i++){
			e.setElement(4,((3*i)+2),lf * (e.getElement(4,((3*i)+2))));
			e.setElement(5,((3*i)+2),lf * (e.getElement(5,((3*i)+2))));
		}
		return e;
	}

	@Override
	public IMatrix getInternalVariableOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c,
			IMatrix u) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix getDualInternalVariableOperator(IMatrix e) {
		IMatrix d = new IMatrix(6,6);
		d.setZero();
		double G = e.getElement(3,3);
		double E = e.getElement(0,0);
		double ni = e.getElement(0,1);
		double alpha = e.getElement(3,1);
		d.setElement(0,0,(E/(1.0 - ni*ni)));
		d.setElement(0,3,(E*ni/(1.0 - ni*ni)));
		d.setElement(1,1,G + alpha);
		d.setElement(1,2,G - alpha);
		d.setElement(2,1,G - alpha);
		d.setElement(2,2,G + alpha);
		d.setElement(3,0,(E*ni/(1.0 - ni*ni)));
		d.setElement(3,3,(E/(1.0 - ni*ni)));       
		d.setElement(4,4,2.0*G);
		d.setElement(5,5,2.0*G);        
		return(d);
	}

	@Override
	public int getNumberOfInternalVariables() {
		return 6;
	}

	@Override
	public int getNumberOfDualInternalVariables() {
		return 6;
	}

	public IVector getInternalVariablesVector(IVector a, IMatrix b) {
		IVector strainVector = new IVector(7);
		strainVector.setElement(0, a.getElement(0)); 
		strainVector.setElement(1, a.getElement(1));
		strainVector.setElement(2, a.getElement(2));
		strainVector.setElement(3, a.getElement(3));
		strainVector.setElement(4, (-b.getElement(2,0)/(1 - b.getElement(2,0)))*(a.getElement(0)+a.getElement(3)));
		strainVector.setElement(5, a.getElement(4));
		strainVector.setElement(6, a.getElement(5));
		return strainVector;
	}

	public IVector getDualInternalVariablesVector(IVector a, IMatrix b) {
		return a;
	}

	@Override
	public IMatrix getInternalVariablesTensor(IVector a, IMatrix b) {
		IMatrix Tensor = new IMatrix(6,6);
		Tensor.setZero();
		Tensor.setElement(0,0,a.getElement(0));
		Tensor.setElement(0,1,a.getElement(1));
		Tensor.setElement(1,0,a.getElement(2));
		Tensor.setElement(1,1,a.getElement(3));
		Tensor.setElement(2,2,(-b.getElement(2,0)/(1 - b.getElement(2,0)))*(a.getElement(0)+a.getElement(3)));
		Tensor.setElement(3,5,a.getElement(4));
		Tensor.setElement(4,5,a.getElement(5));        
		return Tensor;
	}

	@Override
	public IMatrix getDualInternalVariablesTensor(IVector a, IMatrix b) {
		return toTensor(a);
	}

	@Override
	public String[] getInternalVariablesLabels() {
		String[] Dlabels = {"\u03b3xx", "\u03b3xy", "\u03b3yx", "\u03b3yy", "\u03baxzLf", "\u03bayzLf"};
		return Dlabels;
	}

	@Override
	public String[] getDualInternalVariablesLabels() {
		String[] Dlabels = {"\u03c3xx", "\u03c3xy", "\u03c3yx", "\u03c3yy", "\u03bcxz/Lf", "\u03bcyz/Lf"};
		return Dlabels;
	}

	@Override
	public IVector expandVector(IVector a) {
		IVector Vector = new IVector(18);
		Vector.setElement(0,a.getElement(0));
		Vector.setElement(1,a.getElement(1));
		Vector.setElement(3,a.getElement(2));
		Vector.setElement(4,a.getElement(3));
		Vector.setElement(11,a.getElement(4));
		Vector.setElement(14,a.getElement(5));
		return Vector;
	}

	@Override
	public IMatrix toTensor(IVector a) {
		IMatrix Tensor = new IMatrix(6,6);
		Tensor.setZero();
		Tensor.setElement(0,0,a.getElement(0));
		Tensor.setElement(0,1,a.getElement(1));
		Tensor.setElement(1,0,a.getElement(2));
		Tensor.setElement(1,1,a.getElement(3));        
		Tensor.setElement(3,5,a.getElement(4));
		Tensor.setElement(4,5,a.getElement(5));        
		return Tensor;
	}

	@Override
	public IVector reducedVector(IVector a) {
		IVector Vector = new IVector(6);
		Vector.setElement(0,a.getElement(0));
		Vector.setElement(1,a.getElement(1));
		Vector.setElement(2,a.getElement(3));
		Vector.setElement(3,a.getElement(4));
		Vector.setElement(4,a.getElement(11));
		Vector.setElement(5,a.getElement(14));
		return Vector;
	}

	@Override
	public IVector toVector(IMatrix a) {
		IVector Vector = new IVector(6);
		Vector.setElement(0,a.getElement(0,0));
		Vector.setElement(1,a.getElement(0,1));
		Vector.setElement(2,a.getElement(1,0));
		Vector.setElement(3,a.getElement(1,1));
		Vector.setElement(4,a.getElement(3,5));
		Vector.setElement(5,a.getElement(4,5));
		return Vector;
	}

	@Override
	public IMatrix expandTensor(IMatrix a) {
		IMatrix Tensor = new IMatrix(12,12);
		Tensor.setZero();
		Tensor.setElement(0,0,a.getElement(0,0));
		Tensor.setElement(0,1,a.getElement(0,1));
		Tensor.setElement(1,0,a.getElement(0,2));
		Tensor.setElement(1,1,a.getElement(0,3));
		Tensor.setElement(6,8,a.getElement(0,4));
		Tensor.setElement(7,8,a.getElement(0,5));
		return Tensor;
	}

	@Override
	public IMatrix reducedTensor(IMatrix a) {
		IMatrix Tensor = new IMatrix(6,6);
		Tensor.setZero();
		Tensor.setElement(0,0,a.getElement(0,0));
		Tensor.setElement(0,1,a.getElement(0,1));
		Tensor.setElement(0,2,a.getElement(1,0));
		Tensor.setElement(0,3,a.getElement(1,1));
		Tensor.setElement(0,4,a.getElement(6,8));
		Tensor.setElement(0,5,a.getElement(7,8));
		Tensor.setElement(1,0,a.getElement(0,1));
		Tensor.setElement(2,0,a.getElement(1,0));
		Tensor.setElement(3,0,a.getElement(1,1));
		Tensor.setElement(4,0,a.getElement(6,8));
		Tensor.setElement(5,0,a.getElement(7,8));
		return Tensor;
	}

	@Override
	public String getLabel() {
		return "PolarPlaneStress";
	}

	@Override
	public double getJ2(IVector s) {
		double J2 = 0.0;
		IMatrix P = this.getPMatrix();
		for(int i=0; i<this.getNumberOfInternalVariables(); i++)
			for(int j=0; j<this.getNumberOfInternalVariables(); j++)
				J2 += s.getElement(i) * P.getElement(i,j) * s.getElement(j);
		J2 *= 0.5;
		return(J2);
	}

	@Override
	public IVector getdJ2dSIG(IVector s) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public double getJ3(IVector s) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public IVector getdJ3dSIG(IVector s) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public double getI1(IVector s) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public IVector getdI1dSIG(IVector s) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public double getI2(IVector s) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public IVector getdI2dSIG(IVector s) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public double getI3(IVector s) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public IVector getdI3dSIG(IVector s) {
		// TODO Auto-generated method stub
		return null;
	}
	
	@Override
	public IMatrix getPMatrix(){
		IMatrix P = new IMatrix(6,6);
		P.setZero();
		P.setElement(0,0, 2.0/3.0);
		P.setElement(3,3, 2.0/3.0);
		P.setElement(0,3, -1.0/3.0);        
		P.setElement(3,0, -1.0/3.0);        
		P.setElement(1,1, 1.0/2.0);
		P.setElement(1,2, 1.0/2.0);
		P.setElement(2,1, 1.0/2.0);
		P.setElement(2,2, 1.0/2.0);
		P.setElement(4,4, 1.0);
		P.setElement(5,5, 1.0);
		return P;
	}   

}