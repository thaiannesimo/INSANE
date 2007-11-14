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

import java.io.Serializable;

import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;
import br.ufmg.dees.insane.util.xfem.IEigenvalueDecomposition;

/** 
 * A class representing PlaneStress
 * @author Jamile Fuina, Alda Carolina Carvalho
 * @since 06/05/2005
 */
public class PlaneStrain extends Plane implements Serializable{

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs a Plane Strain Analysis Model.
	 */
	public PlaneStrain() {
		super();
	}

	@Override
	public String getLabel() {
		return "PlaneStrain";
	}

	@Override
	public IMatrix getDualInternalVariableOperator(IMatrix e){
		IMatrix D = new IMatrix(4,4);

		double Ex  = e.getElement(0,0);
		double vxy = e.getElement(0,1);
		double vxz = e.getElement(0,2);

		double vyx = e.getElement(1,0);
		double Ey  = e.getElement(1,1);
		double vyz = e.getElement(1,2);

		double vzx = e.getElement(2,0);
		double vzy = e.getElement(2,1);
		double Ez  = e.getElement(2,2);

		double Gxy = e.getElement(3,3);

		double ax = 1.0 - vyz*vzy;
		double ay = vxy + vxz*vzy;
		double az = vxz + vyz*vxy;

		double bx = vyx + vyz*vzx; 
		double by = 1.0 - vxz*vzx;
		double bz = vyz + vxz*vyx;

		double cx = vzx + vyx*vzy;
		double cy = vzy + vxy*vzx;
		double cz = 1.0 - vxy*vyx;

		double k = 1.0 /(ax*by - ay*bx);

		D.setElement(0,0, ax*Ex);
		D.setElement(0,1, ay*Ex);
		D.setElement(0,2, 0.0);
		D.setElement(0,3, az*Ex);

		D.setElement(1,0, bx*Ey);
		D.setElement(1,1, by*Ey);
		D.setElement(1,2, 0.0);
		D.setElement(1,3, bz*Ey);

		D.setElement(2,0, 0.0);
		D.setElement(2,1, 0.0);
		D.setElement(2,2, Gxy/k);
		D.setElement(2,3, 0.0);

		D.setElement(3,0, cx*Ez);
		D.setElement(3,1, cy*Ez);
		D.setElement(3,2, 0.0);
		D.setElement(3,3, cz*Ez);

		D.setScale(k);

		return (D);
	}

	@Override
	public IMatrix getInternalVariablesTensor(IVector a, IMatrix b){
		return toTensor(a); 	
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
		Vector.setElement(2,a.getElement(3));
		return Vector;
	}

	@Override
	public IMatrix toTensor(IVector a){
		IMatrix Tensor = new IMatrix(3,3);
		Tensor.setElement(0,0,a.getElement(0));
		Tensor.setElement(0,1,a.getElement(2));
		Tensor.setElement(1,1,a.getElement(1));
		Tensor.setElement(1,0,a.getElement(2));
		Tensor.setElement(2,2,a.getElement(3));
		return Tensor;
	}

	@Override
	public IVector reducedVector(IVector a){
		IVector Vector = new IVector(4);
		Vector.setElement(0,a.getElement(0));
		Vector.setElement(1,a.getElement(1));
		Vector.setElement(2,a.getElement(3));
		Vector.setElement(3,a.getElement(2));
		return Vector;
	}

	@Override
	public IVector toVector(IMatrix a){
		IVector Vector = new IVector(4);
		Vector.setElement(0,a.getElement(0,0));
		Vector.setElement(1,a.getElement(1,1));
		Vector.setElement(2,a.getElement(0,1));
		Vector.setElement(3,a.getElement(2,2));
		return Vector;
	}

	@Override
	public IMatrix expandTensor(IMatrix a) {
		IMatrix Tensor = new IMatrix(6,6);
		Tensor.setZero();
		Tensor.setElement(0,0,a.getElement(0,0));
		Tensor.setElement(0,1,a.getElement(0,1));
		Tensor.setElement(1,0,a.getElement(1,0));
		Tensor.setElement(1,1,a.getElement(1,1));
		Tensor.setElement(2,2,a.getElement(2,2));
		return Tensor;
	}

	@Override
	public IMatrix reducedTensor(IMatrix a) {
		IMatrix Tensor = new IMatrix(3,3);
		Tensor.setZero();
		Tensor.setElement(0,0,a.getElement(0,0));
		Tensor.setElement(0,1,a.getElement(0,1));
		Tensor.setElement(1,0,a.getElement(1,0));
		Tensor.setElement(1,1,a.getElement(1,1));
		Tensor.setElement(2,2,a.getElement(2,2));
		return Tensor;
	}

	@Override
	public IVector getDeviatoricDualInternalVariable(IVector s){
		IVector deviatoric = new IVector(4);            
		double p = (s.getElement(0) + s.getElement(1) + s.getElement(3))/3.0;
		deviatoric.setElement(0,s.getElement(0)- p);
		deviatoric.setElement(1,s.getElement(1)- p);
		deviatoric.setElement(2,s.getElement(2));    
		deviatoric.setElement(3,s.getElement(3)- p);
		return deviatoric;
	}

	@Override
	public IVector getDeviatoricInternalVariable(IVector e,IMatrix b){	
		IVector deviatoric = new IVector(4);
		double p = (e.getElement(0) + e.getElement(1))/3.0;
		deviatoric.setElement(0,e.getElement(0)- p);
		deviatoric.setElement(1,e.getElement(1)- p);
		deviatoric.setElement(2,e.getElement(2));
		deviatoric.setElement(3,-p);
		return deviatoric;
	}

	@Override
	public double getJ2(IVector s){
		IVector dev = this.getDeviatoricDualInternalVariable(s);
		double J2  = (dev.getElement(0)* dev.getElement(0)+ dev.getElement(1)* dev.getElement(1)+ dev.getElement(3)* dev.getElement(3))/2.0 + dev.getElement(2)* dev.getElement(2);
		return(J2);
	}

	@Override
	public IVector getdJ2dSIG (IVector s){
		IVector derivate = new IVector(4);
		derivate.setElement(0,(2.0*s.getElement(0)-s.getElement(1)-s.getElement(3))/3.0);
		derivate.setElement(1,(2.0*s.getElement(1)-s.getElement(0)-s.getElement(3))/3.0);        
		derivate.setElement(2,(2.0*s.getElement(2)));
		derivate.setElement(3,(2.0*s.getElement(3)-s.getElement(1)-s.getElement(0))/3.0);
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
		IVector derivate = new IVector(4);
		double dJ3dsx = ((1.0/9.0) * (4.0*s.getElement(1)*s.getElement(2)-2.0*s.getElement(0)*s.getElement(2)-s.getElement(2)*s.getElement(2)-2.0*s.getElement(0)*s.getElement(1)-s.getElement(1)*s.getElement(1)+2.0*s.getElement(0)*s.getElement(0)))+ ((1.0/3.0) * (s.getElement(3)*s.getElement(3)));
		double dJ3dsy = ((1.0/9.0) * (4.0*s.getElement(0)*s.getElement(2)-2.0*s.getElement(1)*s.getElement(2)-s.getElement(2)*s.getElement(2)-2.0*s.getElement(0)*s.getElement(1)-s.getElement(0)*s.getElement(0)+2.0*s.getElement(1)*s.getElement(1)))+ ((1.0/3.0) * (s.getElement(3)*s.getElement(3)));
		double dJ3dsz = ((1.0/9.0) * (4.0*s.getElement(0)*s.getElement(1)-2.0*s.getElement(0)*s.getElement(2)-s.getElement(0)*s.getElement(0)-2.0*s.getElement(2)*s.getElement(1)-s.getElement(1)*s.getElement(1)+2.0*s.getElement(2)*s.getElement(2)))- ((1.0/3.0) * (2.0*s.getElement(3)*s.getElement(3)));
		double dJ3dsxy = - ((1.0/3.0) * (4.0*s.getElement(3)*s.getElement(2)-2.0*s.getElement(3)*s.getElement(0)-2.0*s.getElement(3)*s.getElement(1)));
		derivate.setElement(0,dJ3dsx);
		derivate.setElement(1,dJ3dsy);
		derivate.setElement(2,dJ3dsz);
		derivate.setElement(3,dJ3dsxy);
		return derivate;
	}

	@Override
	public double getI1(IVector s){
		return(s.getElement(0) + s.getElement(1)+ s.getElement(2));
	}

	@Override
	public IVector getdI1dSIG (IVector s){
		IVector derivate = new IVector(3);
		derivate.setElement(0,1.0);
		derivate.setElement(1,1.0);
		derivate.setElement(2,1.0);
		return derivate;
	}

	@Override
	public double getI2(IVector s){
		return(s.getElement(0) * s.getElement(1)+ s.getElement(0) * s.getElement(2)+ s.getElement(1) * s.getElement(2) - s.getElement(3) * s.getElement(3));
	}

	@Override
	public IVector getdI2dSIG (IVector s){
		IVector derivate = new IVector(4);
		derivate.setElement(0, s.getElement(1) + s.getElement(2));
		derivate.setElement(1, s.getElement(0) + s.getElement(2));
		derivate.setElement(2, s.getElement(0) + s.getElement(1));
		derivate.setElement(3, -2.0*s.getElement(3));
		return derivate;
	}

	@Override
	public double getI3(IVector s){
		return (s.getElement(0) * s.getElement(1)* s.getElement(2)- s.getElement(2) * s.getElement(3)* s.getElement(3));
	}

	@Override
	public IVector getdI3dSIG (IVector s){
		IVector derivate = new IVector(4);
		derivate.setElement(0, s.getElement(1) * s.getElement(2));
		derivate.setElement(1, s.getElement(0) * s.getElement(2));
		derivate.setElement(2, s.getElement(0) * s.getElement(1)- s.getElement(3)* s.getElement(3));
		derivate.setElement(3, -2.0*s.getElement(2)*s.getElement(3));
		return derivate;
	}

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
		return 4;
	}

	@Override
	public int getNumberOfDualInternalVariables(){
		return 4;
	}

	@Override
	public IMatrix getInternalVariableOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
		int nNos = d.getNumCol();
		IMatrix dG = new IMatrix(2,d.getNumCol());
		IMatrix b = new IMatrix(4,(2*nNos));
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
		//EPSILONxx, EPSILONyy, GAMMAxy, EPSILONzz
		String[] Dlabels = {"\u03b5xx", "\u03b5yy", "\u03b3xy", "\u03b5zz"};
		return Dlabels;
	}

	@Override
	public String[] getDualInternalVariablesLabels(){
		//SIGMAxx, SIGMAyy, TAUxy, SIGMAzz
		String[] Dlabels = {"\u03c3xx", "\u03c3yy", "\u03c4xy", "\u03c3zz"};
		return Dlabels;
	}

	@Override
	public IMatrix getInternalVariableOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c, IMatrix u) {
		int nNos = d.getNumCol();
		IMatrix dG = new IMatrix(2,d.getNumCol());
		IMatrix b = new IMatrix(4,(2*nNos));
		dG.setZero();
		b.setZero();
		IMatrix J1 = this.invertJacobian(this.getJacobian(d, c));
		dG.mul(J1,d);
		
		IMatrix l = new IMatrix(2,2);
		l.mul(dG, u);
		l.transpose();
		
		for(int i=0; i<nNos; i++) {
			b.setElement(0, 2*i, dG.getElement(0,i)*l.getElement(0,0));
			b.setElement(0, 2*i+1, dG.getElement(0,i)*l.getElement(1,0));
			b.setElement(1, 2*i, dG.getElement(1,i)*l.getElement(0,1));
			b.setElement(1, 2*i+1, dG.getElement(1,i)*l.getElement(1,1));
			b.setElement(2, 2*i, dG.getElement(0,i)*l.getElement(0,1)+ dG.getElement(1,i)*l.getElement(0,0));
			b.setElement(2, 2*i+1, dG.getElement(0,i)*l.getElement(1,1)+dG.getElement(1,i)*l.getElement(1,0));
		}
		return(b);
	}
	
	@Override
	public IMatrix getNonLinearDualInternalVariablesMatrix(IVector a) {
		IMatrix mat = new IMatrix(4,4);
		mat.setZero();
		mat.setElement(0,0,a.getElement(0));
		mat.setElement(0,1,a.getElement(2));
		mat.setElement(1,1,a.getElement(1));
		mat.setElement(1,0,a.getElement(2));
		mat.setElement(2,2,a.getElement(0));
		mat.setElement(2,3,a.getElement(2));
		mat.setElement(3,3,a.getElement(1));
		mat.setElement(3,2,a.getElement(2));
		return mat;
	}
	
	@Override
	public  IMatrix getEigenVectors(IVector e){
		IMatrix def = toTensor(e);	
		IMatrix d = new IMatrix(2,2);
		d.setElement(0, 0, def.getElement(0, 0));
		d.setElement(1, 1, def.getElement(1,1));
		IEigenvalueDecomposition ievd = new IEigenvalueDecomposition(d);
		IVector eP = new IVector (ievd.getRealEigenvalues());

		IMatrix aux = ievd.getV();
		IMatrix Te = new IMatrix(3,3);
		Te.setElement(0, 0, aux.getElement(0, 0));
		Te.setElement(1, 0, aux.getElement(1, 0));
		Te.setElement(0, 1, aux.getElement(0, 1));
		Te.setElement(1, 1, aux.getElement(1, 1));

		IVector defP = new IVector(3);
		defP.setElement(0, eP.getElement(0));
		defP.setElement(1, eP.getElement(1));
		defP.setElement(2, 0.0);
		return Te;
	}

	@Override
	public IVector getEigenValues(IVector e){
		IMatrix def = toTensor(e);
		IMatrix d = new IMatrix(2,2);
		d.setElement(0, 0, def.getElement(0, 0));
		d.setElement(1, 1, def.getElement(1,1));
		IEigenvalueDecomposition ievd = new IEigenvalueDecomposition(d);
		IVector eP = new IVector (ievd.getRealEigenvalues());
		IVector defP = new IVector(3);
		defP.setElement(0, eP.getElement(0));
		defP.setElement(1, eP.getElement(1));
		defP.setElement(2, 0.0);
		return defP;
	}
	
}