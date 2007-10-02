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

import java.io.Serializable;
import java.util.ArrayList;

import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;
import br.ufmg.dees.insane.util.geometricProperties.GeometricProperties;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;


/**
*A class representing an axisymmetric analysis model
*@author Fonseca, Flavio & Brugiolo, Marco & Lucas, Marcelo & Pitangueira, Roque & Silva, Ramon.
*@version 1.1
*@since September 2004, modified October 2006, September 2007
*/

public class Axisymmetric extends Plane implements Serializable 
{
	
	private static final long serialVersionUID = 1L;
	
	/** Constructs a Axisymmetric analysis model*/
	public Axisymmetric()
	{
		super();
	}
	
	/* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getLabel()
     */
	@Override
	public String getLabel() {
		return "Axisymmetric";
	}
	
	/* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getInternalVariableOperator(br.ufmg.dees.insane.util.IMatrix, br.ufmg.dees.insane.util.IVector, br.ufmg.dees.insane.util.IMatrix)
     */
	@Override
    public IMatrix getInternalVariableOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    	int nNos = n.getSize();
		IMatrix invertJacobian;
		IMatrix dG = new IMatrix(2,nNos);
		IMatrix b = new IMatrix(4,(2*nNos));
		IVector x = new IVector(nNos);
		dG.setZero();
		b.setZero();
		x.zero();
		
		invertJacobian = this.invertJacobian(this.getJacobian(d,c));
		dG.mul(invertJacobian, d);
		
		c.getColumn(0, x);    // nodal x-coordinates
		double r = x.dot(n);  // radius at the integration point
		
		for(int i = 0; i < nNos; i++) 
		{
			b.setElement(0,(2*i),     dG.getElement(0,i));     // du/dr
			b.setElement(1,((2*i)+1), dG.getElement(1,i));     // dv/dy
			b.setElement(2,(2*i),     ((n.getElement(i))/r));  // u/r -> hoop strain			
			b.setElement(3,(2*i),     dG.getElement(1,i));     // du/dy
			b.setElement(3,((2*i)+1), dG.getElement(0,i));     // dv/dr
		}
		
		return(b);
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getDualInternalVariableOperator(br.ufmg.dees.insane.util.IMatrix)
     */
	@Override
    public IMatrix getDualInternalVariableOperator(IMatrix e) {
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
		D.setElement(0,2, az*Ex);
		D.setElement(0,3, 0.0);
		D.setElement(1,0, bx*Ey);
		D.setElement(1,1, by*Ey);
		D.setElement(1,2, bz*Ey);
		D.setElement(1,3, 0.0);
		D.setElement(2,0, cx*Ez);
		D.setElement(2,1, cy*Ez);
		D.setElement(2,2, cz*Ez);
		D.setElement(2,3, 0.0);
		D.setElement(3,0, 0.0);
		D.setElement(3,1, 0.0);
		D.setElement(3,2, 0.0);
		D.setElement(3,3, Gxy/k);

		D.setScale(k);
		
		return (D);
    }
     
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getDualInternalVariablesLabels()
     */
	@Override
    public String[] getDualInternalVariablesLabels() {
		// Sigma_rr, Sigma_yy, Sigma_theta_theta, Sigma_ry
        String[] Dlabels = {"\u03c3rr", "\u03c3yy", "\u03c3\u03b8\u03b8", "\u03c3ry"};
        return Dlabels;
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getInternalVariablesLabels()
     */
	@Override
    public String[] getInternalVariablesLabels() {
    // Epsilon_rr, Epsilon_yy, Epsilon_theta_theta, 2*Epsilon_ry
        String[] Dlabels = {"\u03b5rr", "\u03b5yy", "\u03b5\u03b8\u03b8", "2\u03b5ry"};
        return Dlabels;
    }
    
//	public IMatrix getGeometricOperator(IVector n1) {
		// TODO Auto-generated method stub
//		return null;
//	}

	@Override
	public double getIntegrationFactor(IVector n, IMatrix cN, GeometricProperties gps) {
    	int nNos = n.getSize();
		IVector x = new IVector(nNos);
		x.zero();
		cN.getColumn(0, x);    // nodal x-coordinates
		double r = x.dot(n);   // radius at the integration point
		// r acts like the element's thickness for dVe=(1 rad)*r dx dy
		return (r);
	}
	
	@Override
    public ArrayList<StringPointValues> getDOFLabels(int n){
		ArrayList<StringPointValues> al = new ArrayList<StringPointValues>();
		StringPointValues spv = new StringPointValues();
		spv.addPointValue("Dx");
		spv.addPointValue("Dy");
		for(int i=0; i<n; i++) {
			al.add(i,spv);
		}
		return al;
    }
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getInternalVariablesTensor(br.ufmg.dees.insane.util.IVector, br.ufmg.dees.insane.util.IMatrix)
     */
    @Override
	public IMatrix getInternalVariablesTensor(IVector a, IMatrix b){
    	return toTensor(a); 	
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getInternalDualVariablesTensor(br.ufmg.dees.insane.util.IVector, br.ufmg.dees.insane.util.IMatrix)
     */
    @Override
	public IMatrix getDualInternalVariablesTensor(IVector a, IMatrix b){
        return toTensor(a);   
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#expandVector(br.ufmg.dees.insane.util.IVector)
     */
    @Override
	public IVector expandVector(IVector a){
    	IVector Vector = new IVector(6);
        Vector.setElement(0, a.getElement(0));
        Vector.setElement(1, a.getElement(1));
        Vector.setElement(2, a.getElement(2));
        Vector.setElement(3, a.getElement(3));
        Vector.setElement(4, 0.0);
        Vector.setElement(5, 0.0);
        return Vector;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#expandTensor(br.ufmg.dees.insane.util.IVector)
     */
    @Override
	public IMatrix toTensor(IVector a){
    	IMatrix Tensor = new IMatrix(3,3);
    	Tensor.setZero();
        Tensor.setElement(0,0, a.getElement(0));
        Tensor.setElement(1,1, a.getElement(1));
        Tensor.setElement(2,2, a.getElement(2));
        Tensor.setElement(0,1, a.getElement(3));
        Tensor.setElement(1,0, a.getElement(3));
        return Tensor;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#reduceVector(br.ufmg.dees.insane.util.IVector)
     */
    @Override
	public IVector reducedVector(IVector a){
    	IVector Vector = new IVector(4);
        Vector.setElement(0, a.getElement(0));
        Vector.setElement(1, a.getElement(1));
        Vector.setElement(2, a.getElement(2));
        Vector.setElement(3, a.getElement(3));
        return Vector;
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#reduceTensor(br.ufmg.dees.insane.util.IMatrix)
     */
    @Override
	public IVector toVector(IMatrix a){
    	IVector Vector = new IVector(4);
        Vector.setElement(0, a.getElement(0,0));
        Vector.setElement(1, a.getElement(1,1));
        Vector.setElement(2, a.getElement(2,2));
        Vector.setElement(3, a.getElement(0,1));
        return Vector;
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getDeviatoricDualInternalVariable(br.ufmg.dees.insane.util.IMatrix)
     */
    @Override
	public IVector getDeviatoricDualInternalVariable(IVector s){
        IVector deviatoric = new IVector(4);            
        double p = (s.getElement(0) + s.getElement(1) + s.getElement(2))/3.0;
        deviatoric.setElement(0, s.getElement(0)- p);
        deviatoric.setElement(1, s.getElement(1)- p);
        deviatoric.setElement(2, s.getElement(2)- p);
        deviatoric.setElement(3, s.getElement(3));
        return deviatoric;
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getDeviatoricInternalVariable(br.ufmg.dees.insane.util.IMatrix)
     */
    @Override
	public IVector getDeviatoricInternalVariable(IVector e, IMatrix b){	
        IVector deviatoric = new IVector(4);
        double p = (e.getElement(0) + e.getElement(1) + e.getElement(2))/3.0;
        deviatoric.setElement(0, e.getElement(0)- p);
        deviatoric.setElement(1, e.getElement(1)- p);
        deviatoric.setElement(2, e.getElement(2)- p);
        deviatoric.setElement(3, e.getElement(3));
        return deviatoric;
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getJ2(br.ufmg.dees.insane.util.IMatrix)
     */
    @Override
	public double getJ2(IVector s){
    	IVector dev = this.getDeviatoricDualInternalVariable(s);
    	double s0 = dev.getElement(0);
    	double s1 = dev.getElement(1);
    	double s2 = dev.getElement(2);
    	double s3 = dev.getElement(3);
		return (-s0*s1 - s0*s2 - s1*s2 + s3*s3);
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getdJ2dSIG(br.ufmg.dees.insane.util.IMatrix)
     */
    @Override
	public IVector getdJ2dSIG (IVector s){
    	IVector derivate = new IVector(4);
    	double s0 = s.getElement(0);
    	double s1 = s.getElement(1);
    	double s2 = s.getElement(2);
    	double s3 = s.getElement(3);

        derivate.setElement(0, (2.0*s0 - s1 - s2)/3.0);
        derivate.setElement(1, (2.0*s1 - s0 - s2)/3.0);        
        derivate.setElement(2, (2.0*s2 - s0 - s1)/3.0);
        derivate.setElement(3, (2.0*s3));
        return derivate;
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getJ3(br.ufmg.dees.insane.util.IMatrix)
     */
    @Override
	public double getJ3(IVector s){
    	IVector dev = this.getDeviatoricDualInternalVariable(s);
    	double s0 = dev.getElement(0);
    	double s1 = dev.getElement(1);
    	double s2 = dev.getElement(2);
    	double s3 = dev.getElement(3);
    	return (s0*s1*s2 - s2*s3*s3);
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getdJ3dSIG(br.ufmg.dees.insane.util.IMatrix)
     */
    @Override
	public IVector getdJ3dSIG (IVector s){
    	IVector derivate = new IVector(4);
    	double s0 = s.getElement(0);
    	double s1 = s.getElement(1);
    	double s2 = s.getElement(2);
    	double s3 = s.getElement(3);
    	
    	double dJ3dsx  = (4.0*s1*s2 + 2.0*s0*(s0 - s1 - s2) - s1*s1 - s2*s2 + 3.0*s3*s3) / 9.0;
    	double dJ3dsy  = (4.0*s0*s2 + 2.0*s1*(s1 - s0 - s2) - s0*s0 - s2*s2 + 3.0*s3*s3) / 9.0;
    	double dJ3dsz  = (4.0*s0*s1 + 2.0*s2*(s2 - s0 - s1) - s0*s0 - s1*s1 - 6.0*s3*s3) / 9.0;
    	double dJ3dsxy = (s3*(s0 + s1 -2.0*s2)) *2.0/3.0;
        
        derivate.setElement(0, dJ3dsx);
        derivate.setElement(1, dJ3dsy);
        derivate.setElement(2, dJ3dsz);
        derivate.setElement(3, dJ3dsxy);
        return derivate;
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getI1(br.ufmg.dees.insane.util.IMatrix)
     */
    @Override
	public double getI1(IVector s){
    	return (s.getElement(0) + s.getElement(1)+ s.getElement(2));
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getdI1dSIG(br.ufmg.dees.insane.util.IMatrix)
     */
    @Override
	public IVector getdI1dSIG (IVector s){
    	IVector derivate = new IVector(3);
        derivate.setElement(0, 1.0);
        derivate.setElement(1, 1.0);
        derivate.setElement(2, 1.0);
        return derivate;
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getI2(br.ufmg.dees.insane.util.IMatrix)
     */
    @Override
	public double getI2(IVector s){
    	double s0 = s.getElement(0);
    	double s1 = s.getElement(1);
    	double s2 = s.getElement(2);
    	double s3 = s.getElement(3);
    	return (-s0*s1 - s0*s2 - s1*s2 + s3*s3);
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getdI2dSIG(br.ufmg.dees.insane.util.IMatrix)
     */
    @Override
	public IVector getdI2dSIG (IVector s){
    	IVector derivate = new IVector(4);
    	double s0 = s.getElement(0);
    	double s1 = s.getElement(1);
    	double s2 = s.getElement(2);
    	double s3 = s.getElement(3);

        derivate.setElement(0, -(s1 + s2));
        derivate.setElement(1, -(s0 + s2));        
        derivate.setElement(2, -(s0 + s1));
        derivate.setElement(3, 2.0*s3);
        return derivate;
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getI3(br.ufmg.dees.insane.util.IMatrix)
     */
    @Override
	public double getI3(IVector s){
    	double s0 = s.getElement(0);
    	double s1 = s.getElement(1);
    	double s2 = s.getElement(2);
    	double s3 = s.getElement(3);
    	return (s0*s1*s2 - s2*s3*s3);
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getdI3dSIG(br.ufmg.dees.insane.util.IMatrix)
     */
    @Override
	public IVector getdI3dSIG (IVector s){
    	IVector derivate = new IVector(4);
    	double s0 = s.getElement(0);
    	double s1 = s.getElement(1);
    	double s2 = s.getElement(2);
    	double s3 = s.getElement(3);

        derivate.setElement(0, s1*s2);
        derivate.setElement(1, s0*s2);
        derivate.setElement(2, s0*s1 - s3*s3);
        derivate.setElement(3, -2.0*s2*s3);
        return derivate;
    }

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#modifyInternalVariableOperator(br.ufmg.dees.insane.util.IMatrix, br.ufmg.dees.insane.util.IMatrix)
	 */
	public IMatrix modifyInternalVariableOperator(IMatrix e, IMatrix p) {
		return e;
	}

	public IMatrix getPMatrix() {
		// TODO Auto-generated method stub
		return null;
	}
	/* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getNumberOfInternalVariables()
     */
    @Override
	public int getNumberOfInternalVariables(){
		return 4;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getNumberOfDualInternalVariables()
     */
    @Override
	public int getNumberOfDualInternalVariables(){
		return 4;
    }

	@Override
	public IMatrix expandTensor(IMatrix a) {
		IMatrix b = new IMatrix(6,6);
		b.setZero();
		b.setElement(0,0, a.getElement(0,0));
		b.setElement(1,1, a.getElement(1,1));
		b.setElement(2,2, a.getElement(2,2));
		b.setElement(0,1, a.getElement(0,1));
		b.setElement(1,0, a.getElement(1,0));
		return b;
	}

	@Override
	public IMatrix reducedTensor(IMatrix a) {
		IMatrix b = new IMatrix(3,3);
		b.setZero();
		b.setElement(0,0, a.getElement(0,0));
		b.setElement(1,1, a.getElement(1,1));
		b.setElement(2,2, a.getElement(2,2));
		b.setElement(0,1, a.getElement(0,1));
		b.setElement(1,0, a.getElement(1,0));
		return b;	
	}
    
}
