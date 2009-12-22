/**
 * 
 */
package br.ufmg.dees.insane.analysisModel;

import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * @author ramon
 *
 */
public class PlaneStressMfree extends PlaneStress {

	private static final long serialVersionUID = 1L;
	
	/**
	 * 
	 */
	public PlaneStressMfree() {
		super();
	}
	
	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return "PlaneStressMfree";
	}
	
	/** 
	 * Returns the Internal Variable Operator matrix related to analysis model type (Ex: matrix B).
	 * @param dG The matrix containing global derivatives of shape functions.
	 * @param dG2 The matrix containing global second derivatives of shape functions.
	 * @param nG The vector containing shape functions in global coordinates.
	 * @param c The matrix containing nodal coordinates in Cartesian system.
	 * @return The matrix representing the transformation between internal variable and state variable (B). 
	 */
	@Override
	public IMatrix getInternalVariablesOperator(IMatrix dG, IMatrix dG2, IVector nG, IMatrix c) {
//		int nNos = d.getNumCol();
//		IMatrix dG = new IMatrix(2, d.getNumCol());
		int nNos = nG.getSize();
		IMatrix b = new IMatrix(3, (2 * nNos));
//		dG.setZero();
		b.setZero();
//		IMatrix j1 = this.invertJacobian(this.getJacobian(d, c));
//		dG.mul(j1, d);
		for (int i = 0; i < nNos; i++) {
			b.setElement(0, (2 * i), dG.getElement(0, i));
			b.setElement(1, ((2 * i) + 1), dG.getElement(1, i));
			b.setElement(2, (2 * i), dG.getElement(1, i));
			b.setElement(2, ((2 * i) + 1), dG.getElement(0, i));
		}
		return b;
	}
	
}
