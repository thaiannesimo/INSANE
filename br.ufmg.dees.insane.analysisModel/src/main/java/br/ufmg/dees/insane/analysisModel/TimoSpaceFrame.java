/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2005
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
import java.io.Serializable;
import java.util.ArrayList;

import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;
import br.ufmg.dees.insane.util.geometricProperties.GeometricProperties;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/** 
 * A class representing TimoSpaceFrame
 * @author Marcos Fonseca, Roque Pitangueira
 * @since 31/05/2005
 */
public class TimoSpaceFrame implements AnalysisModel, Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Constructs a TimoSpaceFrame Analysis Model and sets its label.
     */
    public TimoSpaceFrame() {
    }

    @Override
    public IMatrix getInternalVariableOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
	double jac = this.getJacobianTransformation(d,c);
	IMatrix B = new IMatrix(6,6*d.getNumCol());
	B.setZero();
	for(int i=0; i<d.getNumCol(); i++){
	    B.setElement(0,6*i,d.getElement(0,i)*(1.0/jac));
	    B.setElement(1,6*i+1,d.getElement(0,i)*(1.0/jac));
	    B.setElement(1,6*i+5,-n.getElement(i));
	    B.setElement(2,6*i+2,d.getElement(0,i)*(1.0/jac));
	    B.setElement(2,6*i+4,n.getElement(i));
	    B.setElement(3,6*i+3,d.getElement(0,i)*(1.0/jac));
	    B.setElement(4,6*i+4,d.getElement(0,i)*(1.0/jac));
	    B.setElement(5,6*i+5,d.getElement(0,i)*(1.0/jac));
	}
	return B;
    }

    @Override
    public IMatrix getInternalVariableOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c,
	    IMatrix u) {
	d.setScale((1.0/this.getJacobianTransformation(d,c)));
	IMatrix B = new IMatrix(6,6*d.getNumCol());
	B.setZero();
	for(int i=0; i<d.getNumCol(); i++){
	    B.setElement(0,6*i,d.getElement(0,i));
	    B.setElement(1,6*i+1,d.getElement(0,i));
	    B.setElement(1,6*i+5,-n.getElement(i));
	    B.setElement(2,6*i+2,d.getElement(0,i));
	    B.setElement(2,6*i+4,n.getElement(i));
	    B.setElement(3,6*i+3,d.getElement(0,i));
	    B.setElement(4,6*i+4,d.getElement(0,i));
	    B.setElement(5,6*i+5,d.getElement(0,i));
	}
	return B;
    }

    @Override
    public IMatrix getDualInternalVariableOperator(IMatrix e) {
	IMatrix D = new IMatrix(6,6);
	D.setZero();
	D.setElement(0,0,e.getElement(0,0));
	D.setElement(1,1,e.getElement(3,3));
	D.setElement(2,2,e.getElement(4,4));
	D.setElement(3,3,e.getElement(5,5));
	D.setElement(4,4,e.getElement(1,1));
	D.setElement(5,5,e.getElement(2,2));
	return D;
    }

    @Override
    public IMatrix modifyDualInternalVariableOperator(IMatrix e, GeometricProperties gps)	{
	e.setElement(0,0,e.getElement(0,0)*gps.getArea());
	e.setElement(1,1,e.getElement(1,1)*gps.getArea());
	e.setElement(2,2,e.getElement(2,2)*gps.getArea());
	e.setElement(3,3,e.getElement(3,3)*gps.getInertiaX());
	e.setElement(4,4,e.getElement(4,4)*gps.getInertiaY());
	e.setElement(5,5,e.getElement(5,5)*gps.getInertiaZ());
	return e;
    }

    @Override
    public IVector modifyDualInternalVariableVector(IVector s, GeometricProperties gps) {
	s.setElement(0,s.getElement(0)*gps.getArea());
	s.setElement(1,s.getElement(1)*gps.getArea());
	s.setElement(2,s.getElement(2)*gps.getArea());
	s.setElement(3,s.getElement(3)*gps.getInertiaX());
	s.setElement(4,s.getElement(4)*gps.getInertiaY());
	s.setElement(5,s.getElement(5)*gps.getInertiaZ());
	return s;
    }

    @Override
    public IMatrix getStateVariableOperator(IMatrix d, IVector n, IMatrix c) {
	IMatrix N = new IMatrix(6,6*n.getSize());
	N.setZero();
	for(int i=0; i<n.getSize(); i++){
	    N.setElement(0,6*i,n.getElement(i));
	    N.setElement(1,6*i+1,n.getElement(i));
	    N.setElement(2,6*i+2,n.getElement(i));
	    N.setElement(3,6*i+3,n.getElement(i));
	    N.setElement(4,6*i+4,n.getElement(i));
	    N.setElement(5,6*i+5,n.getElement(i));
	}
	return N;
    }

    @Override
    public IMatrix getGeometricOperator(IVector n1) {
	IMatrix G = new IMatrix(3,3*n1.getSize());
	G.setZero();
	for(int i=0; i<n1.getSize(); i++){
	    G.setElement(0,3*i,n1.getElement(i));
	    G.setElement(1,3*i+1,n1.getElement(i));
	    G.setElement(2,3*i+2,n1.getElement(i));
	}
	return G;
    }

    @Override
    public int getNumberOfInternalVariables() {
	return 6;
    }

    @Override
    public int getNumberOfDualInternalVariables() {
	return 6;
    }

    @Override
    public IMatrix getInternalVariablesTensor(IVector a, IMatrix b) {
	IMatrix chiTensor = new IMatrix(3,3);
	chiTensor.setZero();
	chiTensor.setElement(0,0,a.getElement(3));
	chiTensor.setElement(0,1,a.getElement(0));
	chiTensor.setElement(0,2,a.getElement(1));
	chiTensor.setElement(1,0,a.getElement(0));
	chiTensor.setElement(1,1,a.getElement(4));
	chiTensor.setElement(1,2,a.getElement(2));
	chiTensor.setElement(2,0,a.getElement(1));
	chiTensor.setElement(2,1,a.getElement(2));
	chiTensor.setElement(2,2,a.getElement(5));
	return chiTensor; 
    }

    @Override
    public IMatrix getDualInternalVariablesTensor(IVector a, IMatrix b) {
	return toTensor(a); 
    }

    @Override
    public String[] getInternalVariablesLabels() {
	String[] Dlabels = {"\u03b5a", "\u03b3y", "\u03b3z", "\u03c8x", "\u03bay", "\u03baz"};
	return Dlabels;
    }

    @Override
    public String[] getDualInternalVariablesLabels() {
	String[] Dlabels = {"Nx", "Vy", "Vz", "Tx", "My", "Mz"};
	return Dlabels;
    }

    @Override
    public IVector expandVector(IVector a) {
	return a;
    }

    @Override
    public IMatrix toTensor(IVector a) {
	IMatrix Tensor = new IMatrix(3,3);
	Tensor.setZero();
	Tensor.setElement(0,0,a.getElement(3));
	Tensor.setElement(0,1,a.getElement(0));
	Tensor.setElement(0,2,a.getElement(1));
	Tensor.setElement(1,0,a.getElement(0));
	Tensor.setElement(1,1,a.getElement(4));
	Tensor.setElement(1,2,a.getElement(2));
	Tensor.setElement(2,0,a.getElement(1));
	Tensor.setElement(2,1,a.getElement(2));
	Tensor.setElement(2,2,a.getElement(5));
	return Tensor; 
    }

    @Override
    public IVector reducedVector(IVector a) {
	return a;
    }

    @Override
    public IVector toVector(IMatrix a) {
	IVector Vector = new IVector(6);
	Vector.zero();
	Vector.setElement(0,a.getElement(0,1));
	Vector.setElement(1,a.getElement(0,2));
	Vector.setElement(2,a.getElement(1,2));
	Vector.setElement(3,a.getElement(0,0));
	Vector.setElement(4,a.getElement(1,1));
	Vector.setElement(5,a.getElement(2,2));
	return Vector;
    }

    @Override
    public String getLabel() {
	return "TimoshenkoSpaceFrame";
    }

    @Override
    public double getIntegrationFactor(IVector n, IMatrix cN, GeometricProperties gps) {
	return 1.0;
    }

    @Override
    public double getJacobianTransformation(IMatrix dl, IMatrix cN) {
	IMatrix aux = new IMatrix(1,3);
	aux.mul(dl,cN);
	return Math.sqrt(Math.pow(aux.getElement(0,0),2.0)+Math.pow(aux.getElement(0,1),2.0)+Math.pow(aux.getElement(0,2),2.0));
    }

    @Override
    public int getDominion() {
	return 3;
    }

    @Override
    public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN){
	IMatrix transf = new IMatrix(dl.getNumCol()*6,dl.getNumCol()*6);
	transf.setZero();
	IMatrix r = new IMatrix(1,3);
	r.mul(dl,cN);
	double moduloR = Math.sqrt(Math.pow(r.getElement(0,0),2.0)+Math.pow(r.getElement(0,1),2.0)+Math.pow(r.getElement(0,2),2.0)); 
	double n = (r.getElement(0,2) / moduloR);
	IMatrix aux = new IMatrix(3,3);
	aux.setZero();

	//Setting the value of the matrix for an element whose local x axis is not parallel to the global z axis
	if (n!=1 && n!=-1) {

	    //Setting the value of the variable l, m, n and d
	    double l = (r.getElement(0,0)/ moduloR);
	    double m = (r.getElement(0,1) / moduloR);
	    double d = Math.sqrt(Math.pow(l, 2) + Math.pow(m, 2));

	    //Setting the value of the aux matrix
	    aux.setElement(0, 0, l);
	    aux.setElement(0, 1, m);
	    aux.setElement(0, 2, n);
	    aux.setElement(1, 0, -m/d);
	    aux.setElement(1, 1, l/d);
	    aux.setElement(2, 0, -l*n/d);
	    aux.setElement(2, 1, -m*n/d);
	    aux.setElement(2, 2, d);
	}

	//Setting the value of the matrix for an element whose positive local x axis is parallel to the global positive z axis
	else if(n==1) {
	    //Setting the value of the aux matrix
	    aux.setElement(0, 2, 1);
	    aux.setElement(1, 1, 1);
	    aux.setElement(2, 0, -1);
	}

	//Setting the value of the matrix for an element whose positive local x axis opposites the global positive z axis
	else {
	    //Setting the value of the aux matrix
	    aux.setElement(0, 2, -1);
	    aux.setElement(1, 1, 1);
	    aux.setElement(2, 0, 1);

	}

	//Inserting the aux matrix at the postions (0,0) til (dl.getNumCol()*this.getNdf()-3,dl.getNumCol()*this.getNdf()-3) of the matrix
	for (int i = 0; i < (dl.getNumCol()*6)/3; i++) {
	    aux.copySubMatrix(0, 0, 3, 3, 3*i, 3*i, transf);
	}
	return (transf);
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getTransformationMatrix(br.ufmg.dees.insane.util.IMatrix, br.ufmg.dees.insane.util.IMatrix)
     */
    public IMatrix getRotationMatrix(IMatrix dl, IMatrix cN) {
	IMatrix r = new IMatrix(3,3);
	r.setIdentity();
	return r;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getTransformationMatrix(br.ufmg.dees.insane.util.IMatrix, br.ufmg.dees.insane.util.IMatrix)
     */
    public IMatrix getTranslationMatrix(IMatrix dl, IMatrix cN) {
	IMatrix r = new IMatrix(3,3);
	r.setIdentity();
	return r;
    }

    public double[] getSpaceAngles(IMatrix dl, IMatrix cN){
	double[] angles = {0,0,0};
	return angles;
    }

    @Override
    public double getJ2(IVector s) {
	// TODO Auto-generated method stub
	return 0;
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
    public IMatrix modifyInternalVariableOperator(IMatrix e, IMatrix p) {
	// TODO Auto-generated method stub
	return e;
    }

    @Override
    public ArrayList<StringPointValues> getDOFLabels(int n){
	ArrayList<StringPointValues> al = new ArrayList<StringPointValues>();
	StringPointValues spv = new StringPointValues();
	spv.addPointValue("Dx");
	spv.addPointValue("Dy");
	spv.addPointValue("Dz");
	spv.addPointValue("Rx");
	spv.addPointValue("Ry");
	spv.addPointValue("Rz");
	for(int i=0; i<n; i++) {
	    al.add(i,spv);
	}
	return al;
    }

    @Override
    public IMatrix getPMatrix() {
	// TODO Auto-generated method stub
	return null;
    }

    @Override
    public IMatrix expandTensor(IMatrix a) {
	// TODO Auto-generated method stub
	return null;
    }

    @Override
    public IMatrix reducedTensor(IMatrix a) {
	// TODO Auto-generated method stub
	return null;
    }

}