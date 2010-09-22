package br.ufmg.dees.insane.analysisModel;

import java.util.ArrayList;

import br.ufmg.dees.insane.util.geometricProperties.GeometricProperties;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;


public class HeatTransferAM extends AnalysisModel {
	
	private static final long serialVersionUID = 1L;
	
	
	
	public String getLabel() {
		return "HeatTransferAM";
	}
	
	public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
		int nNos = d.getNumCol();
		IMatrix b = new IMatrix(d.getNumRow(), nNos);
		b.setZero();
		IMatrix j1 = this.invertJacobian(this.getJacobian(d, c));
		b.mul(j1, d);
		return b;
	}
	
	public IMatrix getJacobian(IMatrix dl, IMatrix cN) {
		IMatrix jacobian = new IMatrix(dl.getNumRow(), dl.getNumRow());
		jacobian.setZero();
		jacobian.mul(dl, cN);
		return jacobian;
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
		return 1;
	}
	
	public int getNumberOfDOF(int n) {
		return n;
	}
	
	public int getDOFindex(String s) {
		if (s.trim().equals("T")) {
			return 0;

		} else {
			return -1;
		}
			
	}

	public StringPointValues getDOFLabels() {
		StringPointValues spv = new StringPointValues();
		spv.addPointValue("T");
		return spv;
	}
	
	
	public ArrayList<StringPointValues> getDOFLabels(int n) {
		ArrayList<StringPointValues> al = new ArrayList<StringPointValues>();
		StringPointValues spv = this.getDOFLabels();
		for (int i = 0; i < n; i++) {
			al.add(i, spv);
		}
		return al;
	}
	
	public boolean containsDOFlabel(String s) {
		boolean b = false;
		if (s.trim().equals("T") ) {
			b = true;
		}
		return b;
	}
	
	public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
		IMatrix transf = new IMatrix(cN.getNumRow(), cN.getNumRow());
		transf.setIdentity();
		return transf;
	}
	
	public int getDominion() {
		//TO DO
		return 2;
	}
	
	public IMatrix modifyDualInternalVariablesOperator(IMatrix e, GeometricProperties gps) {
		return e;
	}

	public String[] getInternalVariablesLabels() {

		String[] dLabels = {"dT/dx", "dT/dy", "dT/dz"};
		return dLabels;
	}
	
	public String[] getDualInternalVariablesLabels() {
		//SIGMAxx, SIGMAyy, TAUxy
		String[] dLabels = {"qx", "qy", "qy"};
		return dLabels;
	}
	
	public IVector modifyDualInternalVariablesVector(IVector s, GeometricProperties gps) {
		return s;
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
	
	public IMatrix getStateVariablesOperator(IMatrix d, IVector n, IMatrix c) {
		IMatrix matrixN = new IMatrix(1,(n.getSize()));
		matrixN.setZero();
		for (int i = 0; i < (n.getSize()); i++) {
			matrixN.setElement(1, i, n.getElement(i)) ;
			}
		
		return matrixN;
	}
	
	public IMatrix modifyInternalVariablesOperator(IMatrix e, IMatrix p) {
		return e;	
	}

	@Override
	public int getNumberOfDualInternalVariables() {
		return 2;
	}

	public double getJacobianTransformation(IMatrix dl, IMatrix cN)	{
		IMatrix jacobian = new IMatrix(2, 2);
		jacobian.setZero();
		jacobian.mul(dl, cN);
		double detJ = jacobian.determinantLU();
		return detJ;
	}
	
	public double getIntegrationFactor(IVector n, IMatrix cN, GeometricProperties gps) {
		return (gps.getThickness());
	}
	
	
}
