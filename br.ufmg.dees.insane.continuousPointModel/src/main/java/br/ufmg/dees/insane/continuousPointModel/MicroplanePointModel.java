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
package br.ufmg.dees.insane.continuousPointModel;

import java.io.Serializable;

import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;

/** A class representing MicroplanePointModel.
 * @author Jamile Fuina
 * @since 26/09/2007
 */
public class MicroplanePointModel implements ContinuousPointModel, Serializable {
    
	private static final long serialVersionUID = 1L;

	/**Constructs a Microplane Point Analysis Model.*/
    public MicroplanePointModel()
    {
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getInternalVariableOperator(br.ufmg.dees.insane.util.IMatrix, br.ufmg.dees.insane.util.IVector, br.ufmg.dees.insane.util.IMatrix)
     */
    public IMatrix getInternalVariableOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
       return null;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getDualInternalVariableOperator(br.ufmg.dees.insane.util.IMatrix)
     */
    public IMatrix getDualInternalVariableOperator(IMatrix e) {
    	IMatrix D = new IMatrix(5,5);
        D.setZero();
        D.setElement(0,0,(1.0 - e.getElement(0,0))*e.getElement(0,1));
        D.setElement(1,1,(1.0 - e.getElement(1,0))*e.getElement(1,1));
        D.setElement(2,2,(1.0 - e.getElement(2,0))*e.getElement(2,1));
        D.setElement(3,3,(1.0 - e.getElement(2,0))*e.getElement(2,1));
        D.setElement(4,4,(1.0 - e.getElement(2,0))*e.getElement(2,1));
    	return D;
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#modifyInternalVariableOperator(br.ufmg.dees.insane.util.IMatrix, br.ufmg.dees.insane.util.IMatrix)
     */
    public IMatrix modifyInternalVariableOperator(IMatrix e, IMatrix m) {
        return e;
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getNumberOfInternalVariables()
     */
    public int getNumberOfInternalVariables() {
        return 5;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getNumberOfDualInternalVariables()
     */
    public int getNumberOfDualInternalVariables() {
        return 5;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getInternalVariablesTensor(br.ufmg.dees.insane.util.IVector, br.ufmg.dees.insane.util.IMatrix)
     */
    public IMatrix getInternalVariablesTensor(IVector a, IMatrix b) {
       return this.toTensor(a); 
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getInternalVariablesDirLabels()
     */
    public String[] getInternalVariablesLabels() {
        String[] Dlabels = {"EPSILONvol", "EPSILONdev", "EPSILONtan1", "EPSILONtan2", "EPSILONtan3"};
        return Dlabels;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getDualInternalVariablesDirLabels()
     */
    public String[] getDualInternalVariablesLabels() {
        String[] Tlabels =  {"SIGMAvol", "SIGMAdev", "SIGMAtan1", "SIGMAtan2", "SIGMAtan3"};
        return Tlabels;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#expandVector(br.ufmg.dees.insane.util.IVector)
     */
    public IVector expandVector(IVector a) {
        return a;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#expandTensor(br.ufmg.dees.insane.util.IVector)
     */
    public IMatrix toTensor(IVector a) {
    	IMatrix Tensor = new IMatrix(3,3);
    	Tensor.setZero();
    	Tensor.setElement(0,0,a.getElement(0));
    	Tensor.setElement(1,0,a.getElement(1));
    	Tensor.setElement(2,0,a.getElement(2));
    	Tensor.setElement(2,1,a.getElement(3));
    	Tensor.setElement(2,2,a.getElement(4));
        return Tensor;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#reduceVector(br.ufmg.dees.insane.util.IVector)
     */
    public IVector reducedVector(IVector a) {
        return a;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#reduceTensor(br.ufmg.dees.insane.util.IMatrix)
     */
    public IVector toVector(IMatrix a) {
        IVector Vector = new IVector(3);
        Vector.zero();
        Vector.setElement(0,a.getElement(0,0));
        Vector.setElement(1,a.getElement(1,0));
        Vector.setElement(2,a.getElement(2,0));
        Vector.setElement(3,a.getElement(2,1));
        Vector.setElement(4,a.getElement(2,2));
        return Vector;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getLabel()
     */
    public String getLabel() {
        return "MicroplanePointModel";
    }
	
	/** Returns the volumetric projection vector.
     * @return The volumetric projection vector.
     */
	 public IVector getVolInternalVariableOperator() {
		 	IVector V = new IVector(6);
		 	V.setElement(0,1.0/3.0); //s11
	    	V.setElement(1,1.0/3.0); //s22
	    	V.setElement(2,1.0/3.0); //s33
	        return V;
	    }
	 /** Returns the deviatoric projection vector.
	     * @return The deviatoric projection vector.
	     */
	 public IVector getDevInternalVariableOperator(IVector normal) {
		 	IVector D = new IVector(6);
		 	D.setElement(0, normal.getElement(0) * normal.getElement(0) - 1.0/3.0); //s11
	    	D.setElement(1, normal.getElement(1) * normal.getElement(1) - 1.0/3.0); //s22
	    	D.setElement(2, normal.getElement(2) * normal.getElement(2) - 1.0/3.0); //s33
	    	D.setElement(3, normal.getElement(0) * normal.getElement(1)); //s12
	    	D.setElement(4, normal.getElement(0) * normal.getElement(2)); //s13
	    	D.setElement(5, normal.getElement(1) * normal.getElement(2)); //s23
	        return D;
	    }
	 /** Returns the tangential strain vector this microplane.
		 * @param def A vector representing the material point internal variable.
		 * @param normal A vector representing the normal to microplane.
		 * @return The tangential strain vector this microplane.
		 */
	 public IVector getTanInternalVariable(IMatrix def, IVector normal) {
		 IVector TanDef = new IVector(3);
		 double dn  = def.getElement(0,0) * normal.getElement(0)*normal.getElement(0)  +   def.getElement(0,1)*normal.getElement(0)*normal.getElement(1) + def.getElement(0,2)* normal.getElement(0)*normal.getElement(2)  +
		 def.getElement(1,0)*normal.getElement(1)*normal.getElement(0) + def.getElement(1,1)*normal.getElement(1)*normal.getElement(1)  +   def.getElement(1,2)*normal.getElement(1)*normal.getElement(2)  +
		 def.getElement(2,0)*normal.getElement(2)*normal.getElement(0) + def.getElement(2,1)*normal.getElement(2)*normal.getElement(1) + def.getElement(2,2)*normal.getElement(2)*normal.getElement(2);
		 TanDef.setElement(0, (def.getElement(0,0)* normal.getElement(0) + def.getElement(0,1)*normal.getElement(1) + def.getElement(0,2)*normal.getElement(2)-dn*normal.getElement(0))); 
		 TanDef.setElement(1, (def.getElement(1,0)* normal.getElement(0) + def.getElement(1,1)*normal.getElement(1) + def.getElement(1,2)*normal.getElement(2)-dn*normal.getElement(1)));
		 TanDef.setElement(2, (def.getElement(2,0)* normal.getElement(0) + def.getElement(2,1)*normal.getElement(1) + def.getElement(2,2)*normal.getElement(2)-dn*normal.getElement(2)));  
		 return TanDef;
	 }
	 
	    /** Returns the result of multiplying the tangential projection tranposed tensor with stress vector.
	     * @return The result of multiplying the tangential projection tensor with stress vector.
	     */
	    public IMatrix getTmulStress(IVector s,IVector normal){
	    	IMatrix TmulStress = new IMatrix(3,3);         	
	    	TmulStress.setElement(0, 0, (normal.getElement(0) - normal.getElement(0) * normal.getElement(0) * normal.getElement(0))* s.getElement(0) + (-normal.getElement(0) * normal.getElement(1) * normal.getElement(0))* s.getElement(1) + (-normal.getElement(0) * normal.getElement(2) * normal.getElement(0))* s.getElement(2));
	    	TmulStress.setElement(1, 0, (-normal.getElement(1) * normal.getElement(0) * normal.getElement(0))* s.getElement(0) + (normal.getElement(0) - normal.getElement(1) * normal.getElement(1) * normal.getElement(0))* s.getElement(1) + (-normal.getElement(1) * normal.getElement(2) * normal.getElement(0))* s.getElement(2));
	    	TmulStress.setElement(2, 0, (-normal.getElement(2) * normal.getElement(0) * normal.getElement(0))* s.getElement(0) +  (-normal.getElement(2) * normal.getElement(1) * normal.getElement(0))* s.getElement(1) + (normal.getElement(0) - normal.getElement(2) * normal.getElement(2) * normal.getElement(0))* s.getElement(2));    	
	    	TmulStress.setElement(0, 1, (normal.getElement(1) - normal.getElement(0) * normal.getElement(0) * normal.getElement(1))* s.getElement(0) + (-normal.getElement(0) * normal.getElement(1) * normal.getElement(1))* s.getElement(1) + (-normal.getElement(0) * normal.getElement(2) * normal.getElement(1))* s.getElement(2));
	    	TmulStress.setElement(1, 1, (-normal.getElement(1) * normal.getElement(0) * normal.getElement(1))* s.getElement(0) + (normal.getElement(1) - normal.getElement(1) * normal.getElement(1) * normal.getElement(1))* s.getElement(1) + (-normal.getElement(1) * normal.getElement(2) * normal.getElement(1))* s.getElement(2));
	    	TmulStress.setElement(2, 1, (-normal.getElement(2) * normal.getElement(0) * normal.getElement(1))* s.getElement(0) + (-normal.getElement(2) * normal.getElement(1) * normal.getElement(1))* s.getElement(1) + (normal.getElement(1) - normal.getElement(2) * normal.getElement(2) * normal.getElement(1))* s.getElement(2));    	
	    	TmulStress.setElement(0, 2, (normal.getElement(2) - normal.getElement(0) * normal.getElement(0) * normal.getElement(2))* s.getElement(0) + (-normal.getElement(0) * normal.getElement(1) * normal.getElement(2))* s.getElement(1) + (- normal.getElement(0) * normal.getElement(2) * normal.getElement(2))* s.getElement(2));
	    	TmulStress.setElement(1, 2, (-normal.getElement(1) * normal.getElement(0) * normal.getElement(2))* s.getElement(0) + (normal.getElement(2) - normal.getElement(1) * normal.getElement(1) * normal.getElement(2))* s.getElement(1) + (- normal.getElement(1) * normal.getElement(2) * normal.getElement(2))* s.getElement(2));
	    	TmulStress.setElement(2, 2, (-normal.getElement(2) * normal.getElement(0) * normal.getElement(2))* s.getElement(0) + (-normal.getElement(2) * normal.getElement(1) * normal.getElement(2))* s.getElement(1) + (normal.getElement(2) - normal.getElement(2) * normal.getElement(2) * normal.getElement(2))* s.getElement(2));
	    	return TmulStress;
	    }
	    
	    /** Returns the result of multiplying the tangential projection symmetric tensor with stress vector.
	     * @return The result of multiplying the tangential projection symmetric tensor with stress vector.
	     */
	    public IVector getTSimMulStress(IVector s, IVector normal){
	    	IVector TSimMulStress = new IVector(6);         	
	    	TSimMulStress.setElement(0, (normal.getElement(0) - normal.getElement(0) * normal.getElement(0) * normal.getElement(0))* s.getElement(0) + (-normal.getElement(0) * normal.getElement(1) * normal.getElement(0))* s.getElement(1) + (-normal.getElement(0) * normal.getElement(2) * normal.getElement(0))* s.getElement(2));	//s11
	    	TSimMulStress.setElement(1, (-normal.getElement(1) * normal.getElement(0) * normal.getElement(1))* s.getElement(0) + (normal.getElement(1) - normal.getElement(1) * normal.getElement(1) * normal.getElement(1))* s.getElement(1) + (-normal.getElement(1) * normal.getElement(2) * normal.getElement(1))* s.getElement(2));	//s22
	    	TSimMulStress.setElement(2, (-normal.getElement(2) * normal.getElement(0) * normal.getElement(2))* s.getElement(0) + (-normal.getElement(2) * normal.getElement(1) * normal.getElement(2))* s.getElement(1) + (normal.getElement(2) - normal.getElement(2) * normal.getElement(2) * normal.getElement(2))* s.getElement(2));	//s33
	    	TSimMulStress.setElement(3, 0.5*(normal.getElement(1) - 2.0*normal.getElement(1) * normal.getElement(0) * normal.getElement(0))* s.getElement(0) + 0.5*(normal.getElement(0) - 2.0*normal.getElement(1) * normal.getElement(1) * normal.getElement(0))* s.getElement(1) + (-normal.getElement(1) * normal.getElement(2) * normal.getElement(0))* s.getElement(2));	//s12
	    	TSimMulStress.setElement(4, 0.5*(normal.getElement(2) - 2.0*normal.getElement(2) * normal.getElement(0) * normal.getElement(0))* s.getElement(0) +  (-normal.getElement(2) * normal.getElement(1) * normal.getElement(0))* s.getElement(1) + 0.5*(normal.getElement(0) - 2.0*normal.getElement(2) * normal.getElement(2) * normal.getElement(0))* s.getElement(2));	//s13
	    	TSimMulStress.setElement(5, (-normal.getElement(1) * normal.getElement(0) * normal.getElement(2))* s.getElement(0) + 0.5*(normal.getElement(2) - 2.0*normal.getElement(1) * normal.getElement(1) * normal.getElement(2))* s.getElement(1) + 0.5*(normal.getElement(1) - 2.0*normal.getElement(1) * normal.getElement(2) * normal.getElement(2))* s.getElement(2));	//s23
	    	return TSimMulStress;
	    }

}
