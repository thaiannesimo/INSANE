package br.ufmg.dees.insane.analysisModel;

import br.ufmg.dees.insane.util.geometricProperties.GeometricProperties;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

public class HeatTransfer_1D extends HeatTransferAM{

	private static final long serialVersionUID = 1L;

	public String getLabel() {
		return "HeatTransfer_1D";
	}

	public int getNumberOfInternalVariables() {
		return 1;
	}

	public int getDominion() {
		return 1;
	}

	public String[] getInternalVariablesLabels() {
		String[] dLabels = {"dT/dx"};
		return dLabels;
	}

	public String[] getDualInternalVariablesLabels() {
		String[] dLabels = {"qx"};
		return dLabels;
	}

	public IMatrix getDualInternalVariablesOperator(IMatrix e) {
		int n = this.getDominion();
		IMatrix d = new IMatrix(n, n);
		d.setZero();
		double ex  = e.getElement(0,0);		
		d.setElement(0, 0, ex);					
		return d;		
	}	

	public int getNumberOfDualInternalVariables() {
		return 1;
	}
	
	public IMatrix invertJacobian(IMatrix jac)	{
		IMatrix b = new IMatrix(1, 1);
		b.setElement(0, 0, 1.0/jac.getElement(0, 0));
		return b;
	}

	public double getIntegrationFactor(IVector n, IMatrix cN, GeometricProperties gps) {
		return (gps.getArea());
	}

}
