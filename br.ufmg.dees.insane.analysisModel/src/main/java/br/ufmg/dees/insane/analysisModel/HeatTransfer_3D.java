package br.ufmg.dees.insane.analysisModel;

import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

public class HeatTransfer_3D extends HeatTransferAM {

	private static final long serialVersionUID = 1L;

	public String getLabel() {
		return "HeatTransfer_3D";
	}

	public int getNumberOfInternalVariables() {
		return 3;
	}

	public int getDominion() {
		return 3;
	}

	public String[] getInternalVariablesLabels() {
		String[] dLabels = {"dT/dx", "dT/dy", "dT/dz"};
		return dLabels;
	}

	public String[] getDualInternalVariablesLabels() {
		String[] dLabels = {"qx", "qy", "qz"};
		return dLabels;
	}

	public IMatrix getDualInternalVariablesOperator(IMatrix e) {
		int n = this.getDominion();
		IMatrix d = new IMatrix(n, n);
		d.setZero();
		double ex  = e.getElement(0,0);		
		double ey  = e.getElement(1,1);
		double ez  = e.getElement(2,2);	
		d.setElement(0, 0, ex);				
		d.setElement(1, 1, ey);
		d.setElement(2, 2, ez);
		return d;		
	}	

	public int getNumberOfDualInternalVariables() {
		return 3;
	}

	public IMatrix invertJacobian(IMatrix jac)	{
		IMatrix cof = new IMatrix(jac.getNumRow(),jac.getNumCol());
		double m00 = jac.getElement(1, 1)*jac.getElement(2, 2) - jac.getElement(1, 2)*jac.getElement(2, 1);						
		double m01 = -1*(jac.getElement(1, 0)*jac.getElement(2, 2) - jac.getElement(1, 2)*jac.getElement(2, 0));						
		double m02 = jac.getElement(1, 0)*jac.getElement(2, 1) - jac.getElement(1, 1)*jac.getElement(2, 0);			
		double m10 = -1*jac.getElement(0, 1)*jac.getElement(2, 2) - jac.getElement(0, 2)*jac.getElement(2, 1);	
		double m11 = jac.getElement(0, 0)*jac.getElement(2, 2) - jac.getElement(0, 2)*jac.getElement(2, 0);						
		double m12 = -1*jac.getElement(0, 0)*jac.getElement(2, 1) - jac.getElement(0, 1)*jac.getElement(2, 0);						
		double m20 = jac.getElement(0, 1)*jac.getElement(1, 2) - jac.getElement(0, 2)*jac.getElement(1, 1);			
		double m21 = -1*jac.getElement(0, 0)*jac.getElement(1, 2) - jac.getElement(0, 2)*jac.getElement(1, 0);
		double m22 = jac.getElement(0, 0)*jac.getElement(1, 1) - jac.getElement(0, 1)*jac.getElement(1, 0);
		cof.setElement(0, 0, m00);
		cof.setElement(0, 1, m01);
		cof.setElement(0, 2, m02);
		cof.setElement(1, 0, m10);
		cof.setElement(1, 1, m11);
		cof.setElement(1, 2, m12);
		cof.setElement(2, 0, m20);
		cof.setElement(2, 1, m21);
		cof.setElement(2, 2, m22);
		cof.transpose();
		double det = jac.determinantLU();
		cof.scale(1/det);
		return cof;
	}

}
