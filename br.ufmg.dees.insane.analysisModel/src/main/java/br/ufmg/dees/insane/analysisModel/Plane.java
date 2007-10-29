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

import java.util.ArrayList;

import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;
import br.ufmg.dees.insane.util.geometricProperties.GeometricProperties;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/** A class representing Plane
 * @author Jamile Fuina
 * @since 05/05/2005
 */
public abstract class Plane implements AnalysisModel {
	
	/**Constructs a Plane Analysis Model.*/
    public Plane()
	{
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getInternalVariableOperator(br.ufmg.dees.insane.util.IMatrix, br.ufmg.dees.insane.util.IVector, br.ufmg.dees.insane.util.IMatrix)
     */
    public abstract IMatrix getInternalVariableOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c); 

    /* (non-Javadoc)
     * @see lr.ufmg.dees.insane.analysisModel.AnalysisModel#getInternalVarialleOperator(lr.ufmg.dees.insane.util.IMatrix, lr.ufmg.dees.insane.util.IVector, lr.ufmg.dees.insane.util.IMatrix, lr.ufmg.dees.insane.util.IMatrix)
     */
    public IMatrix getInternalVariableOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c,
            IMatrix u) {
        // TODO Auto-generated method stub
        return null;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getShapeMatrix(br.ufmg.dees.insane.util.IVector)
     */
    public IMatrix getStateVariableOperator(IMatrix d, IVector n, IMatrix c) {
        IMatrix matrixN = new IMatrix(2,(2*(n.getSize())));
        matrixN.setZero();
        for(int i = 0; i < (n.getSize()); i++)
        {
            for(int j = 0; j < 2; j++)
            {
                matrixN.setElement( j, ((2*i)+j), (n.getElement(i)));
            }
        }
        return matrixN;
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getIntegrationFactor(br.ufmg.dees.insane.util.IVector, br.ufmg.dees.insane.util.IMatrix)
     */
    public double getIntegrationFactor(IVector n, IMatrix cN, GeometricProperties gps) {
    	//return gps.getThickness();
    	return 1.0;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getDominion()
     */
    public int getDominion() {
        return 2;
    }
    
    /* (non-Javadoc)
	 * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getGeometricOperator(br.ufmg.dees.insane.util.IVector)
	 */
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
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getType()
     */
    public abstract String getLabel();
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getDualInternalVariableOperator(br.ufmg.dees.insane.util.IMatrix)
     */
    public abstract IMatrix getDualInternalVariableOperator(IMatrix e);

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getDualInternalVariableOperator(br.ufmg.dees.insane.util.IMatrix)
     */
	public IMatrix modifyDualInternalVariableOperator(IMatrix e, GeometricProperties gps){
		e.setScale(gps.getThickness());
		return e;
	}
	
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#modifyDualInternalVariableVector(br.ufmg.dees.insane.util.IVector, br.ufmg.dees.insane.util.geometricProperties.GeometricProperties)
	 */
	public IVector modifyDualInternalVariableVector(IVector s, GeometricProperties gps) {
		s.scale(gps.getThickness());
		return s;
	}
	
	/* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getNumberOfInternalVariables()
     */
    public abstract int getNumberOfInternalVariables();

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getNumberOfDualInternalVariables()
     */
    public abstract int getNumberOfDualInternalVariables();

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getInternalVariablesTensor(br.ufmg.dees.insane.util.IVector, br.ufmg.dees.insane.util.IMatrix)
     */
    public abstract IMatrix getInternalVariablesTensor(IVector a, IMatrix b);

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getInternalDualVariablesTensor(br.ufmg.dees.insane.util.IVector, br.ufmg.dees.insane.util.IMatrix)
     */
    public abstract IMatrix getDualInternalVariablesTensor(IVector a, IMatrix b);

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getInternalVariablesDirLabels()
     */
    public abstract String[] getInternalVariablesLabels();
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getInternalDualVariablesDirLabels()
     */
    public abstract String[] getDualInternalVariablesLabels();
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#expandVector(br.ufmg.dees.insane.util.IVector)
     */
    public abstract IVector expandVector(IVector a);

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#expandTensor(br.ufmg.dees.insane.util.IVector)
     */
    public abstract IMatrix toTensor(IVector a);

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#reduceVector(br.ufmg.dees.insane.util.IVector)
     */
    public abstract IVector reducedVector(IVector a);
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#reduceTensor(br.ufmg.dees.insane.util.IMatrix)
     */
    public abstract IVector toVector(IMatrix a);
        
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getDeviatoricDualInternalVariable(br.ufmg.dees.insane.util.IMatrix)
     */
    public abstract IVector getDeviatoricDualInternalVariable(IVector s);
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getDeviatoricInternalVariable(br.ufmg.dees.insane.util.IMatrix)
     */
    public abstract IVector getDeviatoricInternalVariable(IVector e, IMatrix b);
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getJ2(br.ufmg.dees.insane.util.IMatrix)
     */
    public abstract double getJ2(IVector s);
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getdJ2dSIG(br.ufmg.dees.insane.util.IMatrix)
     */
    public abstract IVector getdJ2dSIG (IVector s);
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getJ3(br.ufmg.dees.insane.util.IMatrix)
     */
    public abstract double getJ3(IVector s);
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getdJ3dSIG(br.ufmg.dees.insane.util.IMatrix)
     */
    public abstract IVector getdJ3dSIG (IVector s);
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getI1(br.ufmg.dees.insane.util.IMatrix)
     */
    public abstract double getI1(IVector s);
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getdI1dSIG(br.ufmg.dees.insane.util.IMatrix)
     */
    public abstract IVector getdI1dSIG (IVector s);
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getI2(br.ufmg.dees.insane.util.IMatrix)
     */
    public abstract double getI2(IVector s);
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getdI2dSIG(br.ufmg.dees.insane.util.IMatrix)
     */
    public abstract IVector getdI2dSIG (IVector s);
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getI3(br.ufmg.dees.insane.util.IMatrix)
     */
    public abstract double getI3(IVector s);
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getdI3dSIG(br.ufmg.dees.insane.util.IMatrix)
     */
    public abstract IVector getdI3dSIG (IVector s);
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getJacobianTransformation(br.ufmg.dees.insane.util.IMatrix)
     */
    public double getJacobianTransformation(IMatrix dl, IMatrix cN)	
    {
        IMatrix jacobian = new IMatrix(this.getDominion(),this.getDominion());
        jacobian.setZero();
        jacobian.mul(dl, cN);
        double detJ = jacobian.determinantLU();
        return(detJ);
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
    public IMatrix invertJacobian(IMatrix a)
    {
        IMatrix b = new IMatrix(2,2);
        b.setZero();
        b.setElement(0,0,a.getElement(1,1));
        b.setElement(0,1,((-1)*(a.getElement(1,0))));
        b.setElement(1,0,((-1)*(a.getElement(0,1))));
        b.setElement(1,1,a.getElement(0,0));
        b.transpose();
        b.setScale(1/a.determinantLU());
        return (b);
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getTransformationMatrix(br.ufmg.dees.insane.util.IMatrix, br.ufmg.dees.insane.util.IMatrix)
     */
    public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
    	IMatrix transf = new IMatrix(dl.getNumCol()*2,dl.getNumCol()*2);
    	transf.setIdentity();
        return transf;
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
}
