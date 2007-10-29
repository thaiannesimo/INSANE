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

import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;
import br.ufmg.dees.insane.util.geometricProperties.GeometricProperties;

/** 
 * A class representing analysis model referring to the
 * elements of Kirchhoff Plate
 * @author Samir Silva
 * @since 30/05/2006
 */
public abstract class KirchhoffPlate implements AnalysisModel {

    /**
     * Constructs a KirchhoffPlate AnalysisModel.
     */
    public KirchhoffPlate(){
    }

    @Override
    public IMatrix getInternalVariableOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c){
	IMatrix B = new IMatrix(3, n.getSize());
	B.setZero();
	for(int i = 0; i < n.getSize(); i++){
	    B.setElement(0,i,(d2.getElement(0,i)));
	    B.setElement(1,i,(d2.getElement(1,i)));
	    B.setElement(2,i,(2.0*d2.getElement(2,i)));
	}
	return(B);
    }

    @Override
    public IMatrix getInternalVariableOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c, IMatrix u){
	IMatrix B = new IMatrix(3, n.getSize());
	B.setZero();
	for(int i = 0; i < n.getSize(); i++){
	    B.setElement(0,i,(d2.getElement(0,i)));
	    B.setElement(1,i,(d2.getElement(1,i)));
	    B.setElement(2,i,(2*d2.getElement(2,i)));
	}
	return(B);
    }

    @Override
    public IMatrix getStateVariableOperator(IMatrix d, IVector n, IMatrix c) {
	IMatrix matrixN = new IMatrix(1, n.getSize());
	matrixN.setZero();
	for(int i = 0; i < n.getSize(); i++){
	    matrixN.setElement(0, i, n.getElement(i));
	}
	return matrixN;
    }

    @Override
    public double getIntegrationFactor(IVector n, IMatrix cN, GeometricProperties gps) {
	return 1.0;
    }

    @Override
    public int getDominion() {
	return 2; 
    }

    @Override
    public abstract String getLabel();

    @Override
    public abstract IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN);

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
    public IMatrix modifyDualInternalVariableOperator(IMatrix e, GeometricProperties gps)	{
	double t = gps.getThickness();
	double cf = t*t*t/12;
	e.setScale(cf);
	return e;
    }

    @Override
    public IVector modifyDualInternalVariableVector(IVector s, GeometricProperties gps) {
	double t = gps.getThickness();
	double cf = t*t*t/12;
	s.scale(cf);
	return s;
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
    public IMatrix getDualInternalVariablesTensor(IVector a, IMatrix b){
	return toTensor(a);
    }

    @Override
    public String[] getInternalVariablesLabels(){
	String[] Dlabels = {"\u03c7xx", "\u03c7yy", "2\u03c7xy"};
	return Dlabels;
    }

    @Override
    public String[] getDualInternalVariablesLabels(){
	String[] Dlabels = {"Mxx", "Myy", "Mxy"};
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
    public double getJacobianTransformation(IMatrix dl, IMatrix cN) {
	IMatrix jacobian = new IMatrix(this.getDominion(),this.getDominion());
	jacobian.setZero();
	jacobian.mul(dl, cN);
	double detJ = jacobian.determinantLU();
	return(detJ);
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
	return e;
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