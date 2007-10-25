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

import java.io.Serializable;

import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;
import br.ufmg.dees.insane.util.geometricProperties.GeometricProperties;

/**
 * A class representing a line analysis model.
 * @author Marcelo Lucas, Roque Pitangueira, Flavio Fonseca
 * @since September 2004, last modified September 2007
 */
public abstract class Line implements Serializable, AnalysisModel {

    private static final long serialVersionUID = 1L;

    /** 
     * Constructs a Line analysis model
     * */
    public Line(){
    }

    /**
     * Returns the number of degrees of freedom for this analysis model.
     * @return The number of degrees of freedom for this analysis model.
     */
    protected abstract int getNdf();

    /** 
     * Returns the normal vector according this analysis model.
     * @param a The IMatrix of local derivates.
     * @param b The IMatrix of nodal coordinates.
     * @return The normal vector according this analysis model.
     */
    protected abstract IVector getNormalVector(IMatrix a, IMatrix b);

    @Override
    public IMatrix getInternalVariableOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
	IMatrix invertJacobian;
	IMatrix dG = new IMatrix(1,d.getNumCol());
	IMatrix b = new IMatrix(1,(this.getNdf()*dG.getNumCol()));
	IMatrix normal = new IMatrix(1,this.getNdf());
	IVector aux = new IVector(dG.getNumCol());

	dG.setZero();
	b.setZero();
	normal.setZero();
	aux.zero();

	invertJacobian = this.invertJacobian(this.getJacobian(d, c));
	dG.mul(invertJacobian, d);
	dG.getRow(0,aux);
	normal.setRow(0,this.getNormalVector(d, c));
	b.mul(normal, this.getStateVariableOperator(null, aux, null));

	return(b);
    }

    @Override
    public IMatrix getDualInternalVariableOperator(IMatrix e) {
	IMatrix d = new IMatrix(this.getNdf(),this.getNdf());
	d.setZero();
	for (int i=0; i<this.getNdf(); i++) {
	    d.setElement(i, i, e.getElement(0, 0));
	}

	return d;
    }

    @Override
    public IMatrix modifyDualInternalVariableOperator(IMatrix e, GeometricProperties gps) {
	for (int i=0; i<this.getNdf(); i++) {
	    e.setElement(i,i,e.getElement(i,i)*gps.getArea());
	}
	return e;
    }


    @Override
    public IVector modifyDualInternalVariableVector(IVector s, GeometricProperties gps) {
	for (int i=0; i<this.getNdf(); i++) {
	    s.setElement(i,s.getElement(i)*gps.getArea());
	}
	return s;
    }

    @Override
    public IMatrix modifyInternalVariableOperator(IMatrix e, IMatrix p) {
	return e;
    }

    @Override
    public IMatrix getStateVariableOperator(IMatrix d, IVector n, IMatrix c) {
	IMatrix matrixN = new IMatrix(this.getNdf(),(this.getNdf()*n.getSize()));
	matrixN.setZero();

	for(int i = 0; i < (n.getSize()); i++) {
	    for(int j = 0; j < (this.getNdf()); j++) {
		matrixN.setElement(j, (((this.getNdf())*i)+j), (n.getElement(i)));
	    }
	}
	return matrixN;
    }

    @Override
    public int getNumberOfDualInternalVariables() {
	return 1;
    }

    @Override
    public int getNumberOfInternalVariables() {
	return 1;
    }

    @Override
    public String[] getDualInternalVariablesLabels() {
	//SIGMAxx
	String[] Dlabels = {"\u03c3XX"};
	return Dlabels;
    }

    @Override
    public String[] getInternalVariablesLabels() {
	//EPSILONxx
	String[] Dlabels = {"\u03b5xx"};
	return Dlabels;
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

    @Override
    public double getJacobianTransformation(IMatrix dl, IMatrix cN) {
	IVector n_Xi = new IVector(dl.getNumCol());
	IMatrix aux = new IMatrix(this.getNdf(),1);
	IMatrix jacobian = new IMatrix(1,1);
	double j1 = 0;
	double j2 = 0;
	double j3 = 0;

	n_Xi.zero();
	aux.setZero();
	jacobian.setZero();

	IVector normalVector = this.getNormalVector(dl,cN);
	dl.getRow(0,n_Xi);
	aux.mul((this.getStateVariableOperator(null, n_Xi, null)),cN);

	j1 = (normalVector.getElement(0)*aux.getElement(0,0));
	if(this instanceof Line_2D || this instanceof Line_3D)
	    j2 = (normalVector.getElement(1)*aux.getElement(1,0));
	if(this instanceof Line_3D)
	    j3 = (normalVector.getElement(2)*aux.getElement(2,0));

	jacobian.setElement(0,0,(j1+j2+j3));

	return(jacobian.determinantLU());
    }

    /** 
     * Returns the jacobian matrix.
     * @param dl The matrix of local derivates.
     * @param cN The matrix of nodal coordinates.
     * @return dl * cN The jacobian matrix.
     */
    public IMatrix getJacobian(IMatrix dl, IMatrix cN) {
	IVector n_Xi = new IVector(dl.getNumCol());
	IMatrix aux = new IMatrix(this.getNdf(),1);
	IMatrix jacobian = new IMatrix(1,1);
	double j1 = 0;
	double j2 = 0;
	double j3 = 0;

	n_Xi.zero();
	aux.setZero();
	jacobian.setZero();

	IVector normalVector = this.getNormalVector(dl,cN);
	dl.getRow(0,n_Xi);
	aux.mul((this.getStateVariableOperator(null, n_Xi, null)),cN);

	j1 = (normalVector.getElement(0)*aux.getElement(0,0));
	if(this.getNdf()>1)
	    j2 = (normalVector.getElement(1)*aux.getElement(1,0));
	if(this.getNdf()==3)
	    j3 = (normalVector.getElement(2)*aux.getElement(2,0));

	jacobian.setElement(0,0,(j1+j2+j3));

	return(jacobian);
    }

    /** 
     * Returns the inverse of jacobian matrix.
     * @param a The jacobian matrix.
     * @return the inverse of jacobian matrix.
     */
    protected IMatrix invertJacobian(IMatrix a) {
	double inv = 1/(a.getElement(0,0));
	IMatrix b = new IMatrix(1,1);
	b.setZero();
	b.setElement(0,0,inv);

	return (b);
    }

    @Override
    public IMatrix getGeometricOperator(IVector n1) {
	IMatrix geoOp = new IMatrix(3, 3*n1.getSize());
	geoOp.setZero();
	for(int i = 0; i < (n1.getSize()); i++) {
	    for(int j = 0; j < 3; j++) {
		geoOp.setElement( j, ((3*i)+j), (n1.getElement(i)));
	    }
	}

	return geoOp;
    }

    @Override
    public double getIntegrationFactor(IVector n, IMatrix cn, GeometricProperties gps) {
	return 1;
    }

    @Override
    public IMatrix expandTensor(IMatrix a) {
	// TODO Auto-generated method stub
	return null;
    }

    @Override
    public IVector expandVector(IVector a) {
	// TODO Auto-generated method stub
	return null;
    }

    @Override
    public IMatrix getDualInternalVariablesTensor(IVector a, IMatrix b) {
	// TODO Auto-generated method stub
	return null;
    }

    @Override
    public double getI1(IVector s) {
	// TODO Auto-generated method stub
	return 0;
    }

    @Override
    public double getI2(IVector s) {
	// TODO Auto-generated method stub
	return 0;
    }

    @Override
    public double getI3(IVector s) {
	// TODO Auto-generated method stub
	return 0;
    }

    @Override
    public IMatrix getInternalVariableOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c, IMatrix u) {
	// TODO Auto-generated method stub
	return null;
    }

    @Override
    public IMatrix getInternalVariablesTensor(IVector a, IMatrix b) {
	// TODO Auto-generated method stub
	return null;
    }

    @Override
    public double getJ2(IVector s) {
	// TODO Auto-generated method stub
	return 0;
    }

    @Override
    public double getJ3(IVector s) {
	// TODO Auto-generated method stub
	return 0;
    }

    @Override
    public IMatrix getPMatrix() {
	// TODO Auto-generated method stub
	return null;
    }

    @Override
    public IVector getdI1dSIG(IVector s) {
	// TODO Auto-generated method stub
	return null;
    }

    @Override
    public IVector getdI2dSIG(IVector s) {
	// TODO Auto-generated method stub
	return null;
    }

    @Override
    public IVector getdI3dSIG(IVector s) {
	// TODO Auto-generated method stub
	return null;
    }

    @Override
    public IVector getdJ2dSIG(IVector s) {
	// TODO Auto-generated method stub
	return null;
    }

    @Override
    public IVector getdJ3dSIG(IVector s) {
	// TODO Auto-generated method stub
	return null;
    }

    @Override
    public IMatrix reducedTensor(IMatrix a) {
	// TODO Auto-generated method stub
	return null;
    }

    @Override
    public IVector reducedVector(IVector a) {
	// TODO Auto-generated method stub
	return null;
    }

    @Override
    public IMatrix toTensor(IVector a) {
	// TODO Auto-generated method stub
	return null;
    }

    @Override
    public IVector toVector(IMatrix a) {
	// TODO Auto-generated method stub
	return null;
    }

}