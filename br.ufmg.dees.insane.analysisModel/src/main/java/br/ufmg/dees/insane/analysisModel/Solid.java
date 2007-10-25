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
*A class representing a solid analysis model of a ParametricElement.
*@author Lucas, Marcelo & Pitangueira, Roque & Fonseca, Flavio & Silva, Ramon
*@version 1.0
*@since September 2004, modified October 2006, September 2007
*/
public class Solid implements AnalysisModel, Serializable {

	private static final long serialVersionUID = 1L;
	
	/** Constructs a Solid analysis model*/
	public Solid()
	{
		super();
	}
	
	/* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getLabel()
     */
	@Override
	public String getLabel() {
		return "Solid";
	}
	
	/* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getInternalVariableOperator(br.ufmg.dees.insane.util.IMatrix, br.ufmg.dees.insane.util.IVector, br.ufmg.dees.insane.util.IMatrix)
     */
	@Override
    public IMatrix getInternalVariableOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    	int nNos = d.getNumCol();
		IMatrix invertJacobian;
		IMatrix dG = new IMatrix(3,d.getNumCol());
		IMatrix b = new IMatrix(6,(3*nNos));
		dG.setZero();
		b.setZero();
		
		invertJacobian = this.invertJacobian(this.getJacobian(d, c));
		dG.mul(invertJacobian, d);
		
		for(int i = 0; i < nNos; i++) 
		{
			b.setElement(0,(3*i),     dG.getElement(0,i));  // du/dx
			b.setElement(1,((3*i)+1), dG.getElement(1,i));  // dv/dy
			b.setElement(2,((3*i)+2), dG.getElement(2,i));  // dw/dz
			b.setElement(3,(3*i),     dG.getElement(1,i));  // du/dy
			b.setElement(3,((3*i)+1), dG.getElement(0,i));  // dv/dx
			b.setElement(4,(3*i),     dG.getElement(2,i));  // du/dz
			b.setElement(4,((3*i)+2), dG.getElement(0,i));  // dw/dx
			b.setElement(5,((3*i)+1), dG.getElement(2,i));  // dv/dz
			b.setElement(5,((3*i)+2), dG.getElement(1,i));  // dw/dy
		}
		return(b);
    }

	@Override
    public IMatrix getInternalVariableOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c, IMatrix u) {
    	return getInternalVariableOperator(d, d2, n, c);
    }
	
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getDualInternalVariableOperator(br.ufmg.dees.insane.util.IMatrix)
     */
	@Override
    public IMatrix getDualInternalVariableOperator(IMatrix e) {
       	IMatrix D = new IMatrix(6,6);
   		D.setZero();
    		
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
   		double Gxz = e.getElement(4,4);
   		double Gyz = e.getElement(5,5);
    		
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
    		
   		// all non-zero elastic constants are set
   		D.setElement(0,0, ax*Ex);
   		D.setElement(0,1, ay*Ex);
   		D.setElement(0,2, az*Ex);
   		
   		D.setElement(1,0, bx*Ey);
   		D.setElement(1,1, by*Ey);
   		D.setElement(1,2, bz*Ey);
    		
   		D.setElement(2,0, cx*Ez);
   		D.setElement(2,1, cy*Ez);
   		D.setElement(2,2, cz*Ez);
    		
   		D.setElement(3,3, Gxy/k);
   		D.setElement(4,4, Gxz/k);
   		D.setElement(5,5, Gyz/k);
    		
   		D.setScale(k);
   		
   		return (D);
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getStateVariableOperator(br.ufmg.dees.insane.util.IVector)
     */
	@Override
    public IMatrix getStateVariableOperator(IMatrix d, IVector n, IMatrix c) {
    	IMatrix matrixN = new IMatrix(3,(3*(n.getSize())));
		matrixN.setZero();
		
		for(int i = 0; i < (n.getSize()); i++)
		{
			for(int j = 0; j < 3; j++)
			{
				matrixN.setElement( j, (3*i)+j, (n.getElement(i)));
			}
		}
			return matrixN;
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getNumberOfDualInternalVariables()
     */
	@Override
    public int getNumberOfDualInternalVariables()
	{
		return 6;
	}

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getNumberOfInternalVariables()
     */
	@Override
    public int getNumberOfInternalVariables()
	{
		return 6;
	}
	
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getDualInternalVariablesDirLabels()
     */
	@Override
    public String[] getDualInternalVariablesLabels() {
    	// "sigmaXX", "sigmaYY", "sigmaZZ", "tauXY", "tauXZ", "tauYZ"
    	String[] Dlabels = {"\u03c3xx", "\u03c3yy", "\u03c3zz", "\u03c3xy", "\u03c3xz", "\u03c3yz"};
        return Dlabels;
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getInternalVariablesDirLabels()
     */
	@Override
    public String[] getInternalVariablesLabels() {
    	// "epsilonXX", "epsilonYY", "epsilonZZ", "gammaXY", "gammaXZ", "gammaYZ"
        String[] Dlabels = {"\u03b5xx", "\u03b5yy", "\u03b5zz", "2\u03b5xy", "2\u03b5xz", "2\u03b5yz"};
        return Dlabels;
    }
    
	/* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getJacobianTransformation(br.ufmg.dees.insane.util.IMatrix, br.ufmg.dees.insane.util.IMatrix)
     */
	@Override
	public double getJacobianTransformation(IMatrix dl, IMatrix cN)
	{
		IMatrix jacobian = new IMatrix(this.getDominion(),this.getDominion());
		jacobian.setZero();
		jacobian.mul(dl, cN);
		
		return(jacobian.determinantLU());
	}
	
	/** Return the jacobian matrix.
	*@param dl The matrix of local derivates.
	*@param cN The matrix of nodal coordinates.
	*@return dl * cN The jacobian matrix.
	*/
	
	public IMatrix getJacobian(IMatrix dl, IMatrix cN)
	{
		IMatrix jacobian = new IMatrix(this.getDominion(),this.getDominion());
		jacobian.setZero();
		jacobian.mul(dl, cN);
		
		return(jacobian);
	}
	
	/** Return the inverse of jacobian matrix.
	*@param a The jacobian matrix.
	*@return the inverse of jacobian matrix.
	*/
	protected IMatrix invertJacobian(IMatrix a)
	{
		IMatrix b = new IMatrix(3,3);
		b.setZero();
		
		b.setElement(0,0, (((a.getElement(1,1))*(a.getElement(2,2)))-((a.getElement(1,2))*(a.getElement(2,1)))));
		b.setElement(0,1, (-1)*(((a.getElement(1,0))*(a.getElement(2,2)))-((a.getElement(1,2))*(a.getElement(2,0)))));
		b.setElement(0,2, (((a.getElement(1,0))*(a.getElement(2,1)))-((a.getElement(1,1))*(a.getElement(2,0)))));
		b.setElement(1,0, (-1)*(((a.getElement(0,1))*(a.getElement(2,2)))-((a.getElement(0,2))*(a.getElement(2,1)))));
		b.setElement(1,1, (((a.getElement(0,0))*(a.getElement(2,2)))-((a.getElement(0,2))*(a.getElement(2,0)))));
		b.setElement(1,2, (-1)*(((a.getElement(0,0))*(a.getElement(2,1)))-((a.getElement(0,1))*(a.getElement(2,0)))));
		b.setElement(2,0, (((a.getElement(0,1))*(a.getElement(1,2)))-((a.getElement(0,2))*(a.getElement(1,1)))));
		b.setElement(2,1, (-1)*(((a.getElement(0,0))*(a.getElement(1,2)))-((a.getElement(0,2))*(a.getElement(1,0)))));
		b.setElement(2,2, (((a.getElement(0,0))*(a.getElement(1,1)))-((a.getElement(0,1))*(a.getElement(1,0)))));
		
		b.transpose();
		b.setScale((1.0/(a.determinantLU())));
		
		return b;
	}
	
	@Override
	public IMatrix modifyInternalVariableOperator(IMatrix e, IMatrix p) {
		// TODO Auto-generated method stub
		return e;
	}

	@Override
	public IMatrix modifyDualInternalVariableOperator(IMatrix e, GeometricProperties gps) {
		// TODO Auto-generated method stub
		return e;
	}
	
	@Override
	public IVector modifyDualInternalVariableVector(IVector s, GeometricProperties gps) {
		// TODO Auto-generated method stub
		return s;
	}

	@Override
    public IMatrix getGeometricOperator(IVector n) { 
   	  IMatrix matrixN = new IMatrix(3,(3*(n.getSize())));
         matrixN.setZero();
	          for(int i = 0; i < (n.getSize()); i++)
	          {
	              for(int j = 0; j < 3; j++)
	              {
	                  matrixN.setElement( j, ((3*i)+j), (n.getElement(i)));
	              }
	          }
	          return matrixN;
	    }

	@Override
	public IMatrix getInternalVariablesTensor(IVector a, IMatrix b) {
    	return toTensor(a);
	}

	@Override
	public IMatrix getDualInternalVariablesTensor(IVector a, IMatrix b) {
		return toTensor(a);
	}

    @Override
	public IVector expandVector(IVector a){
    	return a;
    }

    @Override
	public IMatrix toTensor(IVector a){
    	IMatrix Tensor = new IMatrix(3,3);
        Tensor.setElement(0,0, a.getElement(0));
        Tensor.setElement(0,1, a.getElement(3));
        Tensor.setElement(0,2, a.getElement(4));
        
        Tensor.setElement(1,0, a.getElement(3));
        Tensor.setElement(1,1, a.getElement(1));
        Tensor.setElement(1,2, a.getElement(5));
        
        Tensor.setElement(2,0, a.getElement(4));
        Tensor.setElement(2,1, a.getElement(5));
        Tensor.setElement(2,2, a.getElement(2));
        
        return Tensor;
    }

    @Override
	public IVector reducedVector(IVector a) {
		return a;
	}

    @Override
	public IVector toVector(IMatrix a){
    	IVector Vector = new IVector(6);
        Vector.setElement(0, a.getElement(0,0));
        Vector.setElement(1, a.getElement(1,1));
        Vector.setElement(2, a.getElement(2,2));
        Vector.setElement(3, a.getElement(0,1));
        Vector.setElement(4, a.getElement(0,2));
        Vector.setElement(5, a.getElement(1,2));
        return Vector;
    }

    @Override
	public int getDominion() {
		return 3;
	}

    @Override
	public double getIntegrationFactor(IVector n, IMatrix cN, GeometricProperties gps) {
		return 1.0;
	}

    @Override
    public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
    	IMatrix transf = new IMatrix(dl.getNumCol()*3,dl.getNumCol()*3);
    	transf.setIdentity();
        return transf;
    }
    
    public IMatrix getRotationMatrix(IMatrix dl, IMatrix cN){
		return null;
	}
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getDeviatoricDualInternalVariable(br.ufmg.dees.insane.util.IMatrix)
     */
    //@Override
	public IVector getDeviatoricDualInternalVariable(IVector s){
        IVector deviatoric = new IVector(6);            
        double p = (s.getElement(0) + s.getElement(1) + s.getElement(2))/3.0;
        deviatoric.setElement(0, s.getElement(0)- p);
        deviatoric.setElement(1, s.getElement(1)- p);
        deviatoric.setElement(2, s.getElement(2)- p);
        deviatoric.setElement(3, s.getElement(3));
        deviatoric.setElement(4, s.getElement(4));
        deviatoric.setElement(5, s.getElement(5));
        return deviatoric;
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getDeviatoricInternalVariable(br.ufmg.dees.insane.util.IMatrix)
     */
    //@Override
	public IVector getDeviatoricInternalVariable(IVector e, IMatrix b){	
        IVector deviatoric = new IVector(4);
        double p = (e.getElement(0) + e.getElement(1) + e.getElement(2))/3.0;
        deviatoric.setElement(0, e.getElement(0)- p);
        deviatoric.setElement(1, e.getElement(1)- p);
        deviatoric.setElement(2, e.getElement(2)- p);
        deviatoric.setElement(3, e.getElement(3));
        deviatoric.setElement(4, e.getElement(4));
        deviatoric.setElement(5, e.getElement(5));
        return deviatoric;
    }

    @Override
	public double getJ2(IVector s) {
    	IVector dev = this.getDeviatoricDualInternalVariable(s);
    	double s0 = dev.getElement(0);
    	double s1 = dev.getElement(1);
    	double s2 = dev.getElement(2);
    	double s3 = dev.getElement(3);
    	double s4 = dev.getElement(4);
    	double s5 = dev.getElement(5);
    	return (-(s1*s2 - s5*s5) - (s0*s2 - s4*s4) - (s0*s1 - s3*s3));
	}

    @Override
    public IVector getdJ2dSIG(IVector s) {
    	IVector derivate = new IVector(6);
    	double s0 = s.getElement(0);
    	double s1 = s.getElement(1);
    	double s2 = s.getElement(2);
    	double s3 = s.getElement(3);
    	double s4 = s.getElement(4);
    	double s5 = s.getElement(5);

        derivate.setElement(0, (2.0*s0 - s1 - s2)/3.0);
        derivate.setElement(1, (2.0*s1 - s0 - s2)/3.0);        
        derivate.setElement(2, (2.0*s2 - s0 - s1)/3.0);
        derivate.setElement(3, (2.0*s3));
        derivate.setElement(4, (2.0*s4));
        derivate.setElement(5, (2.0*s5));
        return derivate;
	}

    @Override
	public double getJ3(IVector s) {
    	IVector dev = this.getDeviatoricDualInternalVariable(s);
    	double s0 = dev.getElement(0);
    	double s1 = dev.getElement(1);
    	double s2 = dev.getElement(2);
    	double s3 = dev.getElement(3);
    	double s4 = dev.getElement(4);
    	double s5 = dev.getElement(5);
    	return (s0*(s1*s2 - s5*s5) - s3*(s3*s2 - s5*s4) + s4*(s3*s5 - s1*s4));
	}

    @Override
	public IVector getdJ3dSIG(IVector s) {
    	IVector derivate = new IVector(6);
    	double s0 = s.getElement(0);
    	double s1 = s.getElement(1);
    	double s2 = s.getElement(2);
    	double s3 = s.getElement(3);
    	double s4 = s.getElement(4);
    	double s5 = s.getElement(5);
    	
    	double dJ3dsx  = (4.0*s1*s2 + 2.0*s0*(s0 - s1 - s2) - s1*s1 - s2*s2 + 3.0*(s3*s3 + s4*s4 - 2.0*s5*s5)) / 9.0;
    	double dJ3dsy  = (4.0*s0*s2 + 2.0*s1*(s1 - s0 - s2) - s0*s0 - s2*s2 + 3.0*(s3*s3 + s5*s5 - 2.0*s4*s4)) / 9.0;
    	double dJ3dsz  = (4.0*s0*s1 + 2.0*s2*(s2 - s0 - s1) - s0*s0 - s1*s1 + 3.0*(s4*s4 + s5*s5 - 2.0*s3*s3)) / 9.0;
    	double dJ3dsxy = (s3*(s0 + s1 -2.0*s2) + 3.0*s4*s5) *2.0/3.0;
    	double dJ3dsxz = (s4*(s0 + s2 -2.0*s1) + 3.0*s3*s5) *2.0/3.0;
    	double dJ3dsyz = (s5*(s1 + s2 -2.0*s0) + 3.0*s3*s4) *2.0/3.0;
        
        derivate.setElement(0, dJ3dsx);
        derivate.setElement(1, dJ3dsy);
        derivate.setElement(2, dJ3dsz);
        derivate.setElement(3, dJ3dsxy);
        derivate.setElement(4, dJ3dsxz);
        derivate.setElement(5, dJ3dsyz);
        return derivate;
	}

    @Override
	public double getI1(IVector s) {
		return (s.getElement(0) + s.getElement(1) + s.getElement(2));
	}

    @Override
	public IVector getdI1dSIG(IVector s) {
    	IVector derivate = new IVector(3);
        derivate.setElement(0, 1.0);
        derivate.setElement(1, 1.0);
        derivate.setElement(2, 1.0);
        return derivate;
	}

    @Override
	public double getI2(IVector s) {
    	double s0 = s.getElement(0);
    	double s1 = s.getElement(1);
    	double s2 = s.getElement(2);
    	double s3 = s.getElement(3);
    	double s4 = s.getElement(4);
    	double s5 = s.getElement(5);
    	return (-(s1*s2 - s5*s5) - (s0*s2 - s4*s4) -(s0*s1 - s3*s3));
	}

    @Override
	public IVector getdI2dSIG(IVector s) {
    	IVector derivate = new IVector(6);
    	double s0 = s.getElement(0);
    	double s1 = s.getElement(1);
    	double s2 = s.getElement(2);
    	double s3 = s.getElement(3);
    	double s4 = s.getElement(4);
    	double s5 = s.getElement(5);

        derivate.setElement(0, -(s1 + s2));
        derivate.setElement(1, -(s0 + s2));        
        derivate.setElement(2, -(s0 + s1));
        derivate.setElement(3, 2.0*s3);
        derivate.setElement(4, 2.0*s4);
        derivate.setElement(5, 2.0*s5);
        return derivate;
	}

    @Override
	public double getI3(IVector s) {
    	double s0 = s.getElement(0);
    	double s1 = s.getElement(1);
    	double s2 = s.getElement(2);
    	double s3 = s.getElement(3);
    	double s4 = s.getElement(4);
    	double s5 = s.getElement(5);
    	return  (s0*(s1*s2 - s5*s5) - s3*(s3*s2 - s5*s4) + s4*(s3*s5 - s1*s4) );
	}

    @Override
	public IVector getdI3dSIG(IVector s) {
    	IVector derivate = new IVector(6);
    	double s0 = s.getElement(0);
    	double s1 = s.getElement(1);
    	double s2 = s.getElement(2);
    	double s3 = s.getElement(3);
    	double s4 = s.getElement(4);
    	double s5 = s.getElement(5);

        derivate.setElement(0, s1*s2 - s5*s5);
        derivate.setElement(1, s0*s2 - s4*s4);
        derivate.setElement(2, s0*s1 - s3*s3);
        derivate.setElement(3, 2.0*(s4*s5 - s2*s3));
        derivate.setElement(4, 2.0*(s3*s5 - s1*s4));
        derivate.setElement(5, 2.0*(s3*s4 - s0*s5));
        return derivate;
	}

	@Override
    public ArrayList<StringPointValues> getDOFLabels(int n){
		ArrayList<StringPointValues> al = new ArrayList<StringPointValues>();
		StringPointValues spv = new StringPointValues();
		spv.addPointValue("Dx");
		spv.addPointValue("Dy");
		spv.addPointValue("Dz");
		for(int i=0; i<n; i++) {
			al.add(i,spv);
		}
		return al;
    }

	public IMatrix getPMatrix() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix expandTensor(IMatrix a) {
		IMatrix b = new IMatrix(6,6);
		b.setZero();
		for (int i = 0; i <3; i++) {
			for (int j = 0; j < 3; j++) {
				b.setElement(i,j, a.getElement(i,j));
			}
		}
		return b;
	}

	@Override
	public IMatrix reducedTensor(IMatrix a) {
		IMatrix b = new IMatrix(3,3);
		b.setZero();
		for (int i = 0; i <3; i++) {
			for (int j = 0; j < 3; j++) {
				b.setElement(i,j, a.getElement(i,j));
			}
		}
		return b;
	}

}