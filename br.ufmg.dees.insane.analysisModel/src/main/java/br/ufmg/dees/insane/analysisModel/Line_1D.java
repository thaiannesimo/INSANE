package br.ufmg.dees.insane.analysisModel;

import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;

public class Line_1D extends Line {

	private static final long serialVersionUID = 1L;

	@Override
	protected int getNdf() {
		return 1;
	}

	@Override
	protected IVector getNormalVector(IMatrix a, IMatrix b) {
		int nNos = (a.getNumCol());
		IVector normal = new IVector(1);
		IVector vectorX = new IVector(nNos);
		IVector n_Xi = new IVector(nNos);
		
		normal.zero();
		vectorX.zero();
		n_Xi.zero();
 
		b.getColumn(0,vectorX);

		a.getRow(0,n_Xi);
		
		double dX_dXi = n_Xi.dot(vectorX);
		double dXi_dS = 1/(Math.sqrt((dX_dXi*dX_dXi)));
		
		normal.setElement(0,(dX_dXi*dXi_dS));
		
		return normal;
	}

	public String getLabel() {
		return "Line_1D";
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
