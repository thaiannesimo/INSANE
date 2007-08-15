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
package br.ufmg.dees.insane.analysisModel;

import java.util.ArrayList;

import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.IVector;
import br.ufmg.dees.insane.util.geometricProperties.GeometricProperties;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/**
*A class representing a PlaneTruss analysis model of a FrameElement.
*
*@author Fonseca, Flavio & Pitangueira, Roque
*@version 1.1
*@since September 2003, modified October 2006
*/
public class PlaneFrame extends FrameElmAnalysis {

	private static final long serialVersionUID = 1L;

	public PlaneFrame() {
	}
	
	@Override
	public IMatrix getInternalVariableOperator(IMatrix d, IMatrix d2, IMatrix d3, IVector n, IMatrix c) {
		IMatrix b = new IMatrix(3,6);
		
		b.setElement(0,0, d.getElement(0,0));
		b.setElement(0,3, d.getElement(3,0));
		
		b.setElement(1,1, d3.getElement(1,0));
		b.setElement(1,2, d3.getElement(2,0));
		b.setElement(1,4, d3.getElement(4,0));
		b.setElement(1,5, d3.getElement(5,0));
		
		b.setElement(2,1, d2.getElement(1,0));
		b.setElement(2,2, d2.getElement(2,0));
		b.setElement(2,4, d2.getElement(3,0));
		b.setElement(2,5, d2.getElement(4,0));
		return b;
	}
	
	public IMatrix getInternalVariableOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
		//This method should not be used
		//because it is needed the third order shape functions derivates
		//to form the B matrix for a PlaneFrame element
		return null;
	}

	public IMatrix getInternalVariableOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c, IMatrix u) {
		//This method should not be used
		//because it is needed the third order shape functions derivates
		//to form the B matrix for a PlaneFrame element
		return null;
	}

	public IMatrix getDualInternalVariableOperator(IMatrix e) {
		IMatrix d = new IMatrix(3,3);
		double elast = e.getElement(0,0);
		double g = e.getElement(3,3);
		d.setElement(0, 0, elast);
		d.setElement(1, 1, elast*elast/g);
		d.setElement(2, 2, elast);
		return d;
	}
	
	@Override
	public IMatrix modifyDualInternalVariableOperator(IMatrix e, GeometricProperties gps) {
		double area = gps.getArea();
		double iz = gps.getInertiaZ();
		double fy = gps.getFormFactorY();
		e.setElement(0,0,e.getElement(0,0)*area);
		e.setElement(1,1,e.getElement(1,1)*iz*iz*fy/area);
		e.setElement(2,2,e.getElement(2,2)*iz);
		return e;
	}

	public IMatrix getStateVariableOperator(IMatrix n2, IVector n1, IMatrix c) {
		if (n2 == null) {
			n2 = new IMatrix(6,1);
		}
		
		IMatrix n = new IMatrix(3, 6);
		n.setZero();
		n.setElement(0, 0, n1.getElement(0));
		n.setElement(0, 3, n1.getElement(3));
		n.setElement(1, 1, n1.getElement(1));
		n.setElement(1, 2, n1.getElement(2));
		n.setElement(1, 4, n1.getElement(4));
		n.setElement(1, 5, n1.getElement(5));
		n.setElement(2, 1, n2.getElement(1, 0));
		n.setElement(2, 2, n2.getElement(2, 0));
		n.setElement(2, 4, n2.getElement(4, 0));
		n.setElement(2, 5, n2.getElement(5, 0));
		return (n);
	}

	public int getNumberOfInternalVariables() {
		return 3;
	}

	public int getNumberOfDualInternalVariables() {
		return 3;
	}

	public String[] getInternalVariablesLabels() {
		String[] Dlabels = {"Ea", "GAMAy", "Kz"};
        return Dlabels;
	}

	public String[] getDualInternalVariablesLabels() {
		String[] Dlabels = {"Nx", "Vy", "Mz"};
        return Dlabels;
	}

	public String getLabel() {
		return "PlaneFrame";
	}

	public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
		
		//Calculating element length, cos and sin
		IPoint3d point1 = new IPoint3d(cN.getElement(0,0), cN.getElement(0,1), cN.getElement(0,2));
		IPoint3d point2 = new IPoint3d(cN.getElement(1,0), cN.getElement(1,1), cN.getElement(1,2));
		double l = point1.distance(point2);
		double sin = (cN.getElement(1,1) - cN.getElement(0,1)) / l;
		double cos = (cN.getElement(1,0) - cN.getElement(0,0)) / l;
		
		//"Default" transformation matrix
		IMatrix t = new IMatrix (6, 6);
		t.setElement(0, 0, cos);
		t.setElement(0, 1, sin);
		t.setElement(1, 0, -sin);
		t.setElement(1, 1, cos);
		t.setElement(2, 2, 1.0);
		t.setElement(3, 3, cos);
		t.setElement(3, 4, sin);
		t.setElement(4, 3, -sin);
		t.setElement(4, 4, cos);
		t.setElement(5, 5, 1.0);
				
		return t;
	}

	public ArrayList<StringPointValues> getDOFLabels(int n) {
		ArrayList<StringPointValues> al = new ArrayList<StringPointValues>();
		StringPointValues spv = new StringPointValues();
	    spv.addPointValue("Dx");
	    spv.addPointValue("Dy");
	    spv.addPointValue("Rz");
		for(int i=0; i<n; i++) {
			al.add(i,spv);
		}
		return al;
	}

	@Override
	public IMatrix getLocalStiffnessMatrix(double[] properties) {
		IMatrix mat = new IMatrix(6,6);
		mat.setZero();
		
		double l = properties [0];
		double e = properties[1];
		double g = properties[2];
		double iz = properties[6];
		double a = properties[7];
		double fy = properties[9];
		
		//Setting the value of ei = (E*Iz)
		double ei = e * iz;
		//Setting the value of eal = E * a /l
		double eal = e * a / l;
		//Setting the value of gy = 6*fy*ei/(g*a*l)
		double gy = 0;
		if (fy!=0)
			gy = 6*fy*ei/(g*a*l);
		//Setting the value of l3 = l^3 and l2 = l^2
		double l3 = Math.pow(l, 3);
		double l2 = Math.pow(l, 2);
		//Setting the value of factor = 1 + 2*gy
		double factor = 1 + 2*gy;
		
		//Setting the value of the upper triangular part of the matrix
		mat.setElement(0, 0, eal);
		mat.setElement(0, 3, -eal);
		mat.setElement(1, 1, 12.0*ei/(l3*factor));
		mat.setElement(1, 2, 6.0*ei/(l2*factor));
		mat.setElement(1, 4, -12.0*ei/(l3*factor));
		mat.setElement(1, 5, 6.0*ei/(l2*factor));
		mat.setElement(2, 2, 4.0*ei*(1+gy/2)/(l*factor));
		mat.setElement(2, 4, -6.0*ei/(l2*factor));
		mat.setElement(2, 5, 2.0*ei*(1-gy)/(l*factor));
		mat.setElement(3, 3, eal);
		mat.setElement(4, 4, 12.0*ei/(l3*factor));
		mat.setElement(4, 5, -6.0*ei/(l2*factor));
		mat.setElement(5, 5, 4.0*ei*(1+gy/2)/(l*factor));
		
		//Setting the value of the lower triangular part od the matrix (symmetry)
		for (int i=0; i<6; i++)
			for (int j=0; j<i; j++)
				mat.setElement(i, j, mat.getElement(j, i));
		
		return (mat);
	}

	@Override
	public IMatrix nodalRotationMatrix(double angle1, double angle2) {
		IMatrix mat = new IMatrix(6, 6);
		double ia = angle1 * Math.PI / 180;
		double fa = angle2 * Math.PI / 180;
		mat.setElement(0, 0, Math.cos(ia));
		mat.setElement(0, 1, Math.sin(ia));
		mat.setElement(1, 0, -Math.sin(ia));
		mat.setElement(1, 1, Math.cos(ia));
		mat.setElement(3, 3, Math.cos(fa));
		mat.setElement(3, 4, Math.sin(fa));
		mat.setElement(4, 3, -Math.sin(fa));
		mat.setElement(4, 4, Math.cos(fa));
		return (mat);
	}

	public IMatrix getPMatrix() {
		// TODO Auto-generated method stub
		return null;
	}
	
}