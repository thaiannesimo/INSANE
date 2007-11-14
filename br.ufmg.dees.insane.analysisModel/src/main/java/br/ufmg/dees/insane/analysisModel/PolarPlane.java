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

import java.util.ArrayList;

import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;
import br.ufmg.dees.insane.util.geometricProperties.GeometricProperties;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/** 
 * A class representing a PolarPlaneStrain
 * @author Jamile Fuina
 * @since 17/11/2005
 */
public abstract class PolarPlane implements AnalysisModel {

	/**
	 * Constructs a Polar Plane Analysis Model.
	 */
	public PolarPlane(){
	}

	/** 
	 * Returns the jacobian matrix.
	 * @param dl The matrix of local derivates.
	 * @param cN The matrix of nodal coordinates.
	 * @return dl * cN The jacobian matrix.
	 */
	protected IMatrix getJacobian(IMatrix dl, IMatrix cN) {
		IMatrix jacobian = new IMatrix(this.getDominion(),this.getDominion());
		jacobian.setZero();
		jacobian.mul(dl, cN);
		return(jacobian);
	}

	/** 
	 * Returns the inverse of jacobian matrix.
	 * @param a The jacobian matrix.
	 * @return the inverse of jacobian matrix.
	 */
	protected IMatrix invertJacobian(IMatrix a)	{
		IMatrix b = new IMatrix(2,2);
		b.setZero();
		b.setElement(0,0,a.getElement(1,1));
		b.setElement(0,1,((-1)*(a.getElement(1,0))));
		b.setElement(1,0,((-1)*(a.getElement(0,1))));
		b.setElement(1,1,a.getElement(0,0));
		b.transpose();
		b.setScale(1.0/a.determinantLU());
		return (b);
	}

	@Override
	public IMatrix getStateVariableOperator(IMatrix d, IVector n, IMatrix c) {
		IMatrix matrixN = new IMatrix(3,(3*(n.getSize())));
		matrixN.setZero();
		for(int i = 0; i < (n.getSize()); i++)		{
			for(int j = 0; j < 3; j++)			{
				matrixN.setElement( j, (3*i)+j, (n.getElement(i)));
			}
		}
		return matrixN;
	}

	@Override
	public IMatrix getInternalVariableOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c, IMatrix u) {
		// TODO Auto-generated method stub
		return null;
	}
	
	@Override
	public IMatrix getGeometricOperator(IVector n1) {    	
		IMatrix matrixN = new IMatrix(3,(3*(n1.getSize())));
		matrixN.setZero();
		for(int i = 0; i < (n1.getSize()); i++)		{
			for(int j = 0; j < 3; j++)			{
				matrixN.setElement( j, (3*i)+j, (n1.getElement(i)));
			}
		}
		return matrixN;
	}

	@Override
	public int getDominion() {
		return 2;
	}	    

	@Override
	public double getIntegrationFactor(IVector n, IMatrix cN, GeometricProperties gps) {
		return 1.0;
	}
	
	@Override
	public double getJacobianTransformation(IMatrix dl, IMatrix cN) {
		IMatrix jacobian = new IMatrix(this.getDominion(),this.getDominion());
		jacobian.setZero();
		jacobian.mul(dl, cN);
		double detJ = jacobian.determinantLU();
		return(detJ);
	}

	@Override
	public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
		IMatrix transf = new IMatrix(dl.getNumCol()*3,dl.getNumCol()*3);
		transf.setIdentity();
		return transf;
	} 

	@Override
	public IMatrix getRotationMatrix(IMatrix dl, IMatrix cN) {
		IMatrix r = new IMatrix(3,3);
		r.setIdentity();
		return r;
	}

	@Override
	public IMatrix getTranslationMatrix(IMatrix dl, IMatrix cN) {
		IMatrix r = new IMatrix(3,3);
		r.setIdentity();
		return r;
	}

	@Override
	public double[] getSpaceAngles(IMatrix dl, IMatrix cN){
		double[] angles = {0,0,0};
		return angles;
	}

	@Override
	public ArrayList<StringPointValues> getDOFLabels(int n){
		ArrayList<StringPointValues> al = new ArrayList<StringPointValues>();
		StringPointValues spv = new StringPointValues();
		spv.addPointValue("Dx");
		spv.addPointValue("Dy");
		spv.addPointValue("MRz");
		for(int i=0; i<n; i++) {
			al.add(i,spv);
		}
		return al;
	}

	@Override    
	public abstract String getLabel();

	@Override
	public abstract IMatrix getDualInternalVariableOperator(IMatrix e);

	@Override
	public IMatrix modifyDualInternalVariableOperator(IMatrix e, GeometricProperties gps){
		e.setScale(gps.getThickness());
		return e;
	}

	@Override
	public IVector modifyDualInternalVariableVector(IVector s, GeometricProperties gps) {
		s.scale(gps.getThickness());
		return s;
	}

	@Override
	public abstract int getNumberOfInternalVariables();

	@Override
	public abstract int getNumberOfDualInternalVariables();

	@Override
	public abstract IMatrix getInternalVariablesTensor(IVector a, IMatrix b);

	@Override
	public abstract IMatrix getDualInternalVariablesTensor(IVector a, IMatrix b);

	@Override
	public abstract String[] getInternalVariablesLabels();

	@Override
	public abstract String[] getDualInternalVariablesLabels();

	@Override
	public abstract IVector expandVector(IVector a);

	@Override
	public abstract IMatrix toTensor(IVector a);

	@Override
	public abstract IVector reducedVector(IVector a);

	@Override
	public abstract IVector toVector(IMatrix a);	        

	@Override
	public abstract double getJ2(IVector s);

	@Override
	public abstract IVector getdJ2dSIG (IVector s);

	@Override
	public abstract double getJ3(IVector s);

	@Override
	public abstract IVector getdJ3dSIG (IVector s);

	@Override
	public abstract double getI1(IVector s);

	@Override
	public abstract IVector getdI1dSIG (IVector s);

	@Override
	public abstract double getI2(IVector s);

	@Override
	public abstract IVector getdI2dSIG (IVector s);

	@Override
	public abstract double getI3(IVector s);

	@Override
	public abstract IVector getdI3dSIG (IVector s);

	@Override
	public IMatrix getNonLinearInternalVariableOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
		// TODO Auto-generated method stub
		return null;
	}
	
	@Override
	public IMatrix modifyNonLinearInternalVariableOperator(IMatrix e, IMatrix p) {
		// TODO Auto-generated method stub
		return null;
	}
	
	@Override
	public IMatrix getNonLinearDualInternalVariablesMatrix(IVector a) {
		// TODO Auto-generated method stub
		return null;
	}
	
	@Override
	public  IVector getEigenValues(IVector e){
		return null;	
	}

	@Override
	public  IMatrix getEigenVectors(IVector e){
		return null;
	}
	
}