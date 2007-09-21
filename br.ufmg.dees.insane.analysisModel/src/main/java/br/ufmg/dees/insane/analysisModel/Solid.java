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
			b.setElement(4,((3*i)+1), dG.getElement(2,i));  // dv/dz
			b.setElement(4,((3*i)+2), dG.getElement(1,i));  // dw/dy
			b.setElement(5,(3*i),     dG.getElement(2,i));  // du/dz
			b.setElement(5,((3*i)+2), dG.getElement(0,i));  // dw/dx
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
   		D.setElement(4,4, Gyz/k);
   		D.setElement(5,5, Gxz/k);
    		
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
    	// "sigmaXX", "sigmaYY", "sigmaZZ", "tauXY", "tauYZ", "tauZX"
    	String[] Dlabels = {"\u03c3xx", "\u03c3yy", "\u03c3zz", "\u03c3xy", "\u03c3yz", "\u03c3zx"};
        return Dlabels;
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getInternalVariablesDirLabels()
     */
	@Override
    public String[] getInternalVariablesLabels() {
    	// "epsilonXX", "epsilonYY", "epsilonZZ", "gammaXY", "gammaYZ", "gammaZX"
        String[] Dlabels = {"\u03b5xx", "\u03b5yy", "\u03b5zz", "2\u03b5xy", "2\u03b5yz", "2\u03b5zx"};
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
		b.setScale((1/(a.determinantLU())));
		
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
    	//IVector Vector = new IVector(6);
    	//for (int i = 0; i < 6; i++) {
        //  Vector.setElement(i, a.getElement(i));
    	//}
        //return Vector;
    	return a;
    }

    @Override
	public IMatrix toTensor(IVector a){
    	IMatrix Tensor = new IMatrix(3,3);
        Tensor.setElement(0,0, a.getElement(0));
        Tensor.setElement(0,1, a.getElement(3));
        Tensor.setElement(0,2, a.getElement(5));
        
        Tensor.setElement(1,0, a.getElement(3));
        Tensor.setElement(1,1, a.getElement(1));
        Tensor.setElement(1,2, a.getElement(4));
        
        Tensor.setElement(2,0, a.getElement(5));
        Tensor.setElement(2,1, a.getElement(4));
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
        Vector.setElement(3, a.getElement(2,1));
        Vector.setElement(4, a.getElement(2,3));
        Vector.setElement(5, a.getElement(3,1));
        return Vector;
    }

    @Override
	public int getDominion() {
		return 3;
	}

    @Override
	public double getIntegrationFactor(IVector n, IMatrix cN, GeometricProperties gps) {
		// TODO Auto-generated method stub
		return 1.0;
	}

    @Override
    public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
    	IMatrix transf = new IMatrix(dl.getNumCol()*3,dl.getNumCol()*3);
    	transf.setIdentity();
        return transf;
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
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix reducedTensor(IMatrix a) {
		// TODO Auto-generated method stub
		return null;
	}

}