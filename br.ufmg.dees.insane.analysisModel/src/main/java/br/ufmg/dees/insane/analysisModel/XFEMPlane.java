/**
 * 
 */
package br.ufmg.dees.insane.analysisModel;

import java.io.Serializable;

import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;

/**
 * @author Kelson Wolff
 *
 */
public class XFEMPlane extends Plane implements Serializable{
	
	private static final long serialVersionUID = 1L;

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.analysisModel.Plane#expandTensor(br.ufmg.dees.insane.util.IVector)
	 */
	@Override
	public IMatrix toTensor(IVector a) {
		// TODO Auto-generated method stub
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.analysisModel.Plane#expandVector(br.ufmg.dees.insane.util.IVector)
	 */
	@Override
	public IVector expandVector(IVector a) {
		// TODO Auto-generated method stub
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.analysisModel.Plane#getDeviatoricDualInternalVariable(br.ufmg.dees.insane.util.IVector)
	 */
	@Override
	public IVector getDeviatoricDualInternalVariable(IVector s) {
		// TODO Auto-generated method stub
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.analysisModel.Plane#getDeviatoricInternalVariable(br.ufmg.dees.insane.util.IVector, br.ufmg.dees.insane.util.IMatrix)
	 */
	@Override
	public IVector getDeviatoricInternalVariable(IVector e, IMatrix b) {
		// TODO Auto-generated method stub
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.analysisModel.Plane#getDualInternalVariableOperator(br.ufmg.dees.insane.util.IMatrix)
	 */
	@Override
	public IMatrix getDualInternalVariableOperator(IMatrix e) {
		// TODO Auto-generated method stub
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.analysisModel.Plane#getDualInternalVariablesLabels()
	 */
	@Override
	public String[] getDualInternalVariablesLabels() {
		// TODO Auto-generated method stub
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.analysisModel.Plane#getDualInternalVariablesTensor(br.ufmg.dees.insane.util.IVector, br.ufmg.dees.insane.util.IMatrix)
	 */
	@Override
	public IMatrix getDualInternalVariablesTensor(IVector a, IMatrix b) {
		// TODO Auto-generated method stub
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.analysisModel.Plane#getI1(br.ufmg.dees.insane.util.IVector)
	 */
	@Override
	public double getI1(IVector s) {
		// TODO Auto-generated method stub
		return 0;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.analysisModel.Plane#getI2(br.ufmg.dees.insane.util.IVector)
	 */
	@Override
	public double getI2(IVector s) {
		// TODO Auto-generated method stub
		return 0;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.analysisModel.Plane#getI3(br.ufmg.dees.insane.util.IVector)
	 */
	@Override
	public double getI3(IVector s) {
		// TODO Auto-generated method stub
		return 0;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.analysisModel.Plane#getInternalVariableOperator(br.ufmg.dees.insane.util.IMatrix, br.ufmg.dees.insane.util.IMatrix, br.ufmg.dees.insane.util.IVector, br.ufmg.dees.insane.util.IMatrix)
	 */
	@Override
	public IMatrix getInternalVariableOperator(IMatrix d, IMatrix d2,
			IVector n, IMatrix c) {
		// TODO Auto-generated method stub
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.analysisModel.Plane#getInternalVariablesLabels()
	 */
	@Override
	public String[] getInternalVariablesLabels() {
		// TODO Auto-generated method stub
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.analysisModel.Plane#getInternalVariablesTensor(br.ufmg.dees.insane.util.IVector, br.ufmg.dees.insane.util.IMatrix)
	 */
	@Override
	public IMatrix getInternalVariablesTensor(IVector a, IMatrix b) {
		// TODO Auto-generated method stub
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.analysisModel.Plane#getJ2(br.ufmg.dees.insane.util.IVector)
	 */
	@Override
	public double getJ2(IVector s) {
		// TODO Auto-generated method stub
		return 0;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.analysisModel.Plane#getJ3(br.ufmg.dees.insane.util.IVector)
	 */
	@Override
	public double getJ3(IVector s) {
		// TODO Auto-generated method stub
		return 0;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.analysisModel.Plane#getLabel()
	 */
	@Override
	public String getLabel() {
		// TODO Auto-generated method stub
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.analysisModel.Plane#getNumberOfDualInternalVariables()
	 */
	@Override
	public int getNumberOfDualInternalVariables() {
		// TODO Auto-generated method stub
		return 0;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.analysisModel.Plane#getNumberOfInternalVariables()
	 */
	@Override
	public int getNumberOfInternalVariables() {
		// TODO Auto-generated method stub
		return 0;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.analysisModel.Plane#getdI1dSIG(br.ufmg.dees.insane.util.IVector)
	 */
	@Override
	public IVector getdI1dSIG(IVector s) {
		// TODO Auto-generated method stub
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.analysisModel.Plane#getdI2dSIG(br.ufmg.dees.insane.util.IVector)
	 */
	@Override
	public IVector getdI2dSIG(IVector s) {
		// TODO Auto-generated method stub
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.analysisModel.Plane#getdI3dSIG(br.ufmg.dees.insane.util.IVector)
	 */
	@Override
	public IVector getdI3dSIG(IVector s) {
		// TODO Auto-generated method stub
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.analysisModel.Plane#getdJ2dSIG(br.ufmg.dees.insane.util.IVector)
	 */
	@Override
	public IVector getdJ2dSIG(IVector s) {
		// TODO Auto-generated method stub
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.analysisModel.Plane#getdJ3dSIG(br.ufmg.dees.insane.util.IVector)
	 */
	@Override
	public IVector getdJ3dSIG(IVector s) {
		// TODO Auto-generated method stub
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.analysisModel.Plane#reduceTensor(br.ufmg.dees.insane.util.IMatrix)
	 */
	@Override
	public IVector toVector(IMatrix a) {
		// TODO Auto-generated method stub
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.analysisModel.Plane#reduceVector(br.ufmg.dees.insane.util.IVector)
	 */
	@Override
	public IVector reducedVector(IVector a) {
		// TODO Auto-generated method stub
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getPMatrix()
	 */
	public IMatrix getPMatrix() {
		// TODO Auto-generated method stub
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#modifyInternalVariableOperator(br.ufmg.dees.insane.util.IMatrix, br.ufmg.dees.insane.util.IMatrix)
	 */
	public IMatrix modifyInternalVariableOperator(IMatrix e, IMatrix p) {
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
