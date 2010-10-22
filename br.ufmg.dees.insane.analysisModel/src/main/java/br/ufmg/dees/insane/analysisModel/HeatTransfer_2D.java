package br.ufmg.dees.insane.analysisModel;

import br.ufmg.dees.insane.util.geometricProperties.GeometricProperties;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;


public class HeatTransfer_2D extends HeatTransferAM {
	
	private static final long serialVersionUID = 1L;
	
	public String getLabel() {
		return "HeatTransfer_2D";
	}
	
	public IMatrix invertJacobian(IMatrix a)	{
		IMatrix b = new IMatrix(2, 2);
		double det = a.getElement(0,0)*a.getElement(1,1)-a.getElement(0,1)*a.getElement(1,0);
		b.setZero();
		b.setElement(0, 0, a.getElement(1, 1));
		b.setElement(0, 1, -1.0 * a.getElement(1, 0));
		b.setElement(1, 0, -1.0 * a.getElement(0, 1));
		b.setElement(1, 1, a.getElement(0, 0));
		b.transpose();
		b.setScale(1.0 / det);
		return b;
	}
	
	public int getNumberOfInternalVariables() {
		return 2;
	}
	
	public int getDominion() {
		return 2;
	}
	
	public String[] getInternalVariablesLabels() {
		String[] dLabels = {"dT/dx", "dT/dy"};
		return dLabels;
	}
	
	public String[] getDualInternalVariablesLabels() {
		String[] dLabels = {"qx", "qy"};
		return dLabels;
	}
	
	public IMatrix getDualInternalVariablesOperator(IMatrix e) {
		int n = this.getDominion();
		IMatrix d = new IMatrix(n, n);
		d.setZero();

		double ex  = e.getElement(0, 0);		
		double ey  = e.getElement(1, 1);	

		d.setElement(0, 0, ex);				
		d.setElement(1, 1, ey);
		
		return d;		
	}
	
	@Override
	public int getNumberOfDualInternalVariables() {
		return 2;
	}
	
	public double getIntegrationFactor(IVector n, IMatrix cN, GeometricProperties gps) {
		return (gps.getThickness());
	}
	
	
}
