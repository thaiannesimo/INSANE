package br.ufmg.dees.insane.analysisModel;

import java.util.ArrayList;

import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

public class DiscreteKirchhoffPlate extends KirchhoffPlate {

	private static final long serialVersionUID = 1L;

	/** {@inheritDoc} */
	@Override
	public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
		//TODO
		return null;
	}
	
	
	/** {@inheritDoc} */
	@Override
	public IMatrix getStateVariablesOperator(IMatrix d, IVector n, IMatrix c) {
		//TODO
		return null;
	}
	
	/** {@inheritDoc} */
	@Override
	public double getJacobianTransformation(IMatrix dl, IMatrix cN) {
		//TODO
		return 0.0;
	}
	
	
	@Override
	public IMatrix getDampingMatrix(IMatrix cn, double[] properties) {
		return null;
	}

	@Override
	public IMatrix getMassMatrix(IMatrix cn, double[] properties) {
		return null;
	}

	@Override
	public IMatrix getStiffnessMatrix(IMatrix cn, double[] properties) {
		return null;
	}

	@Override
	public boolean containsDOFlabel(String d) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public StringPointValues getDOFLabels() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<StringPointValues> getDOFLabels(int n) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public int getDOFindex(String s) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public String getLabel() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public int getNumberOfDOF(int n) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cn) {
		// TODO Auto-generated method stub
		return null;
	}

}
