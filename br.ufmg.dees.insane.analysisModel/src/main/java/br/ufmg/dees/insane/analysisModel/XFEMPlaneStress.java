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

import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;

/**
 * @author Kelson Wolff
 */
public class XFEMPlaneStress extends XFEMPlane {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs a Plane Stress Analysis Model.
	 */
	public XFEMPlaneStress(){
		super();
	}

	@Override
	public String getLabel() {
		return "PlaneStress";
	}

	@Override
	public IMatrix getDualInternalVariableOperator(IMatrix e){
		IMatrix d = new IMatrix(3,3);
		d.setZero();
		double elast = e.getElement(0,0);
		double ni = e.getElement(2,0);
		double k = ((elast)/(1.0-(ni*ni)));
		d.setElement(0,0,(k));
		d.setElement(0,1,(ni*k));
		d.setElement(0,2,0);
		d.setElement(1,0,(ni*k));
		d.setElement(1,1,(k));
		d.setElement(1,2,0);
		d.setElement(2,0,0);
		d.setElement(2,1,0);
		d.setElement(2,2,(((1.0-ni)/2.0)*k));
		return(d);
	}

	@Override
	public IMatrix getInternalVariablesTensor(IVector a, IMatrix b){
		IMatrix Tensor = new IMatrix(3,3);
		Tensor.setElement(0,0,a.getElement(0));
		Tensor.setElement(0,1,a.getElement(2));
		Tensor.setElement(1,1,a.getElement(1));
		Tensor.setElement(1,0,a.getElement(2));
		Tensor.setElement(2,2,(-b.getElement(2,0)/(1.0 - b.getElement(2,0)))*(a.getElement(0)+a.getElement(1)));
		return Tensor;	
	}

	@Override
	public IMatrix getDualInternalVariablesTensor(IVector a, IMatrix b){
		return toTensor(a); 
	}

	@Override
	public IVector expandVector(IVector a){
		IVector Vector = new IVector(6);
		Vector.setElement(0,a.getElement(0));
		Vector.setElement(1,a.getElement(1));
		Vector.setElement(3,a.getElement(2));
		return Vector;
	}

	@Override
	public IMatrix toTensor(IVector a){
		IMatrix Tensor = new IMatrix(3,3);
		Tensor.setElement(0,0,a.getElement(0));
		Tensor.setElement(0,1,a.getElement(2));
		Tensor.setElement(1,1,a.getElement(1));
		Tensor.setElement(1,0,a.getElement(2));
		return Tensor;
	}

	@Override
	public IVector reducedVector(IVector a){
		IVector Vector = new IVector(3);
		Vector.setElement(0,a.getElement(0));
		Vector.setElement(1,a.getElement(1));
		Vector.setElement(2,a.getElement(3));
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
	public IVector getDeviatoricDualInternalVariable(IVector s){
		IVector deviatoric = new IVector(4);
		double p = (s.getElement(0) + s.getElement(1))/3.0;
		deviatoric.setElement(0,s.getElement(0)- p);
		deviatoric.setElement(1,s.getElement(1)- p);
		deviatoric.setElement(2,s.getElement(2));
		deviatoric.setElement(3,-p);
		return deviatoric;
	}

	@Override
	public IVector getDeviatoricInternalVariable(IVector e, IMatrix b){	
		IVector deviatoric = new IVector(4);
		double p = (e.getElement(0) + e.getElement(1) + (-b.getElement(2,0)/(1.0 - b.getElement(2,0)))*(e.getElement(0)+e.getElement(1)))/3.0;	
		deviatoric.setElement(0,e.getElement(0)- p);
		deviatoric.setElement(1,e.getElement(1)- p);
		deviatoric.setElement(2,e.getElement(2));
		deviatoric.setElement(3,((-b.getElement(2,0)/(1.0 - b.getElement(2,0)))*(e.getElement(0)+e.getElement(1)))- p);
		return deviatoric;
	}

	@Override
	public double getJ2(IVector s){
		IVector dev = this.getDeviatoricDualInternalVariable(s);
		double J2  = (dev.getElement(0)* dev.getElement(0)+dev.getElement(1)* dev.getElement(1)+dev.getElement(3)* dev.getElement(3))/2.0 + dev.getElement(2)* dev.getElement(2);
		return(J2);
	}

	@Override
	public IVector getdJ2dSIG (IVector s){
		IVector derivate = new IVector(3);
		derivate.setElement(0,(2.0*s.getElement(0)-s.getElement(1))/3.0);
		derivate.setElement(1,(2.0*s.getElement(1)-s.getElement(0))/3.0);
		derivate.setElement(2,(2.0*s.getElement(2)));
		return derivate;
	}
	
	@Override
	public double getJ3(IVector s){
		IVector dev = this.getDeviatoricDualInternalVariable(s);
		double J3  = dev.getElement(0)* dev.getElement(1)* dev.getElement(2) - dev.getElement(3)* dev.getElement(3)* dev.getElement(2);
		return(J3);
	}

	@Override
	public IVector getdJ3dSIG (IVector s){
		IVector derivate = new IVector(3);
		double dJ3dsx = ((1.0/9.0) * (-2.0*s.getElement(0)*s.getElement(1)-s.getElement(1)*s.getElement(1)+2.0*s.getElement(0)*s.getElement(0)))+ ((1.0/3.0) * (s.getElement(2)*s.getElement(2)));
		double dJ3dsy = ((1.0/9.0) * (-2.0*s.getElement(0)*s.getElement(1)-s.getElement(0)*s.getElement(0)+2.0*s.getElement(1)*s.getElement(1)))+ ((1.0/3.0) * (s.getElement(2)*s.getElement(2)));
		double dJ3dsxy = ((2.0/3.0) * s.getElement(2) * (s.getElement(0)+s.getElement(1)));
		derivate.setElement(0,dJ3dsx);
		derivate.setElement(1,dJ3dsy);
		derivate.setElement(2,dJ3dsxy);
		return derivate;
	}

	@Override
	public double getI1(IVector s){
		return(s.getElement(0) + s.getElement(1));
	}

	@Override
	public IVector getdI1dSIG (IVector s){
		IVector derivate = new IVector(2);
		derivate.setElement(0,1.0);
		derivate.setElement(1,1.0);
		return derivate;
	}

	@Override
	public double getI2(IVector s){
		return(s.getElement(0) * s.getElement(1) - s.getElement(2) * s.getElement(2));
	}

	@Override
	public IVector getdI2dSIG (IVector s){
		IVector derivate = new IVector(3);
		derivate.setElement(0, s.getElement(1));
		derivate.setElement(1, s.getElement(0));
		derivate.setElement(2, -2.0*s.getElement(2));
		return derivate;
	}

	@Override
	public double getI3(IVector s){
		return 0.0;
	}

	@Override
	public IVector getdI3dSIG (IVector s){
		return null;
	}

	@Override
	public IMatrix modifyInternalVariableOperator(IMatrix e, IMatrix p) {
		return e;
	}

	@Override
	public IMatrix getPMatrix() {
		// TODO Auto-generated method stub
		return null;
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
	public IMatrix getInternalVariableOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
		int nNos = d.getNumCol();
		IMatrix dG = new IMatrix(2,d.getNumCol());
		IMatrix b = new IMatrix(3,(2*nNos));
		dG.setZero();
		b.setZero();
		IMatrix J1 = this.invertJacobian(this.getJacobian(d, c));
		dG.mul(J1,d);
		for(int i=0; i<nNos; i++) {
			b.setElement(0,(2*i),dG.getElement(0,i));
			b.setElement(1,((2*i)+1),dG.getElement(1,i));
			b.setElement(2,(2*i),dG.getElement(1,i));
			b.setElement(2,((2*i)+1),dG.getElement(0,i));
		}
		return(b);
	}

	@Override
	public String[] getInternalVariablesLabels(){
		String[] Dlabels = {"EpsilonXX", "EpsilonYY", "GamaXY"};
		return Dlabels;
	}

	@Override
	public String[] getDualInternalVariablesLabels(){
		String[] Dlabels = {"SigmaXX", "SigmaYY", "TauXY"};
		return Dlabels;
	}

}