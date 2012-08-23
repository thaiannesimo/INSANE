/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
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
import java.util.HashMap;

import br.ufmg.dees.insane.util.geometricProperties.GeometricProperties;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/** A class representing a BemAnalysisModel for Plane problems.
 * Temporary.
 * @author Filipe Emanuel
 * @since September 2011 */
public abstract class BemPlane extends BemAnalysisModel {

	/**	 */
	private static final long serialVersionUID = 1L;

	/** {@inheritDoc} */
	public int getDominion() {
		return 2;
	}

	/** {@inheritDoc} */
	public int getNumberOfDOF(int n) {
		return 2 * n;
	}

	/** {@inheritDoc} */
	public int getNumberOfInternalVariables() {
		return 3;
	}

	/** {@inheritDoc} */
	public int getNumberOfDualInternalVariables() {
		return 3;
	}

	/** {@inheritDoc}*/
	public StringPointValues getDOFLabels() {
		StringPointValues spv = new StringPointValues();
		spv.addPointValue("Dx");
		spv.addPointValue("Dy");

		return spv;
	}

	/** {@inheritDoc} */
	public boolean containsDOFlabel(String s) {
		boolean b = false;
		if (s.trim().equals("Dx") 
				|| s.trim().equals("Dy")) {
			b = true;
		}
		return b;
	}

	/** {@inheritDoc} */
	public int getDOFindex(String s) {
		if (s.trim().equals("Dx")) {
			return 0;
		} else if (s.trim().equals("Dy")) {
			return 1;
		} else {
			return -1;
		}
	}

	/** {@inheritDoc} */
	public String[] getInternalVariablesLabels() {
		//EPSILONxx, EPSILONyy, GAMMAxy
		String[] dLabels = {"\u03b5xx", "\u03b5yy", "\u03b3xy"};
		return dLabels;
	}

	/** {@inheritDoc} */
	public String[] getDualInternalVariablesLabels() {
		//SIGMAxx, SIGMAyy, TAUxy
		String[] dLabels = {"\u03c3xx", "\u03c3yy", "\u03c4xy"};
		return dLabels;
	}

	/** {@inheritDoc}*/
	public IVector getNormal(IMatrix derivedShapeFunction, IMatrix cartesianNodalCoordsMatrix) {		
		IMatrix tangentVectors = derivedShapeFunction.mul2(cartesianNodalCoordsMatrix);
		IVector vNormal = new IVector(2);
		vNormal.setElement(0, tangentVectors.getElement(0, 1));
		vNormal.setElement(1, -tangentVectors.getElement(0, 0));
		vNormal.scale(1 / vNormal.norm());
		return vNormal;		
	}

	/** {@inheritDoc}*/
	public double getJacobianTransformation(IMatrix dl, IMatrix cN) {

		int nIntrinsicCoords = dl.getNumRow();
		
		IMatrix jacobian;

		switch (nIntrinsicCoords) {

		case 1:
			
			jacobian = new IMatrix(dl.getNumRow(), cN.getNumCol()); 
			jacobian.mul(dl, cN);
			double j = 0;
			for (int i = 0; i < jacobian.getNumCol(); i++) {
				j += jacobian.getElement(0, i) * jacobian.getElement(0, i);
			}		
			return Math.sqrt(j);

		case 2:
			
			jacobian = dl.mul2(cN);
			double detJ = jacobian.determinantLU();
			return detJ;
			
		default:
			throw new UnsupportedOperationException("Operation not supported");

		}

	}


	/** {@inheritDoc}*/
	public ArrayList<StringPointValues> getDOFLabels(int n) {
		ArrayList<StringPointValues> al = new ArrayList<StringPointValues>();
		StringPointValues spv = this.getDOFLabels();
		for (int i = 0; i < n; i++) {
			al.add(i, spv);
		}
		return al;
	}

	/** {@inheritDoc} */
	public IMatrix getRotationMatrix(IMatrix dl, IMatrix cN) {		

		IVector vNormal = this.getNormal(dl, cN);
		double n1 = vNormal.getElement(0);
		double n2 = vNormal.getElement(1);

		IMatrix ml = new IMatrix(2, 2);
		ml.setElement(0, 0, -n2);
		ml.setElement(0, 1, n1);
		ml.setElement(1, 0, n1);
		ml.setElement(1, 1, n2);

		return ml;
	}

	/** {@inheritDoc} */
	public IMatrix reduceToMatrix(Tensor tensor) {
		IMatrix s = new IMatrix(3, 3);

		s.setElement(0, 0, tensor.getElement(0, 0));
		s.setElement(0, 1, tensor.getElement(1, 1));
		s.setElement(0, 2, tensor.getElement(0, 1));

		s.setElement(1, 0, tensor.getElement(3, 3));
		s.setElement(1, 1, tensor.getElement(4, 4));
		s.setElement(1, 2, tensor.getElement(3, 4));

		s.setElement(2, 0, tensor.getElement(0, 3));
		s.setElement(2, 1, tensor.getElement(1, 4));
		s.setElement(2, 2, 2 * tensor.getElement(0, 4));

		return s;
	}

	/** {@inheritDoc}*/
	public IMatrix getDisplacementGradientMatrixAkmi(HashMap<String, Double> matValues) {

		double dE = matValues.get("ELASTICITY");
		double dNu = getPoissonCoefficient(matValues);
		double dMi	= dE / (2.0 * (1.0 + dNu));
		double dLambda	= (dNu * dE) / ((1.0 + dNu) * (1.0 - 2.0 * dNu));

		IMatrix mAklr = new IMatrix(4, 2);

		mAklr.setElement(0, 0, 0);
		mAklr.setElement(1, 0, 1 / dMi);
		mAklr.setElement(2, 0, 0);
		mAklr.setElement(3, 0, 0);

		mAklr.setElement(0, 1, 0);
		mAklr.setElement(1, 1, 0);
		mAklr.setElement(2, 1, 0);
		mAklr.setElement(3, 1, 1 / (dLambda + 2 * dMi));

		return mAklr;

	}

	/** {@inheritDoc}*/
	public IMatrix getDisplacementGradientMatrixBkmia(HashMap<String, Double> matValues, IMatrix dl, IMatrix cN) {

		int iNodesPerElem = cN.getNumRow();
		int iDoF = cN.getNumCol();

		double dE = matValues.get("ELASTICITY");
		double dNu = getPoissonCoefficient(matValues);
		double dMi	= dE / (2.0 * (1.0 + dNu));
		double dLambda	= (dNu * dE) / ((1.0 + dNu) * (1.0 - 2.0 * dNu));

		IMatrix mJac = dl.mul2(cN);

		double jac11 = mJac.getElement(0, 0); // x1/xsi1
		double jac21 = mJac.getElement(0, 1); // x2/xsi1

		double m1 = Math.pow(jac11 * jac11 + jac21 * jac21, 0.5);

		double xsi1xl1 = 1 / m1;

		IMatrix mBkmia = new IMatrix(iDoF * iDoF, iDoF * iNodesPerElem);

		for (int alpha = 0; alpha < iNodesPerElem; alpha++) {

			mBkmia.setElement(0, alpha * iDoF, dl.getElement(0, alpha) * xsi1xl1);
			mBkmia.setElement(1, alpha * iDoF, 0);
			mBkmia.setElement(2, alpha * iDoF, 0);
			mBkmia.setElement(3, alpha * iDoF, -(dLambda / (dLambda + 2 * dMi)) * xsi1xl1 * dl.getElement(0, alpha));

			mBkmia.setElement(0, alpha * iDoF + 1, 0);
			mBkmia.setElement(1, alpha * iDoF + 1, -dl.getElement(0, alpha) * xsi1xl1);
			mBkmia.setElement(2, alpha * iDoF + 1, dl.getElement(0, alpha) * xsi1xl1);
			mBkmia.setElement(3, alpha * iDoF + 1, 0);			

		}

		return mBkmia;		
	}

	/** {@inheritDoc} */
	public IMatrix getDisplacementGradientReducedStressRelationMatrix(HashMap<String, Double> matValues) {

		double dE = matValues.get("ELASTICITY");
		double dNu = getPoissonCoefficient(matValues);
		double dG	= dE / (2.0 * (1.0 + dNu));	
		double dmc = (2.0 * dG * dNu) / (1.0 - 2.0 * dNu);

		IMatrix coefficients = new IMatrix(6, 2);

		coefficients.setElement(0, 0, 2.0 * dG + dmc);
		coefficients.setElement(0, 1, 0.0);
		coefficients.setElement(1, 0, 0.0);
		coefficients.setElement(1, 1, dmc);

		coefficients.setElement(2, 0, dmc);
		coefficients.setElement(2, 1, 0.0);
		coefficients.setElement(3, 0, 0.0);
		coefficients.setElement(3, 1, 2.0 * dG + dmc);

		coefficients.setElement(4, 0, 0.0);
		coefficients.setElement(4, 1, dG);
		coefficients.setElement(5, 0, dG);
		coefficients.setElement(5, 1, 0.0);

		return coefficients;		

	}

	/** {@inheritDoc} */
	public IMatrix getDisplacementGradientExpandedStressRelationMatrix(HashMap<String, Double> matValues) {

		double dE = matValues.get("ELASTICITY");
		double dNu = getPoissonCoefficient(matValues);
		double dG	= dE / (2.0 * (1.0 + dNu));	
		double dmc = (2.0 * dG * dNu) / (1.0 - 2.0 * dNu);

		IMatrix coefficients = new IMatrix(4, 4);

		coefficients.setElement(0, 0, 2.0 * dG + dmc);
		coefficients.setElement(0, 1, 0.0);
		coefficients.setElement(1, 0, 0.0);
		coefficients.setElement(1, 1, dmc);

		coefficients.setElement(0, 2, 0.0);
		coefficients.setElement(0, 3, dG);
		coefficients.setElement(1, 2, dG);
		coefficients.setElement(1, 3, 0.0);

		coefficients.setElement(2, 0, 0.0);
		coefficients.setElement(2, 1, dG);
		coefficients.setElement(3, 0, dG);
		coefficients.setElement(3, 1, 0.0);

		coefficients.setElement(2, 2, dmc);
		coefficients.setElement(2, 3, 0.0);
		coefficients.setElement(3, 2, 0.0);
		coefficients.setElement(3, 3, 2.0 * dG + dmc);

		return coefficients;		

	}

	/** {@inheritDoc} */
	public IMatrix getDisplacementGradientReducedStrainRelationMatrix() {

		IMatrix coefficients = new IMatrix(6, 2);

		coefficients.setElement(0, 0, 1.0);
		coefficients.setElement(0, 1, 0.0);
		coefficients.setElement(1, 0, 0.0);
		coefficients.setElement(1, 1, 0.0);

		coefficients.setElement(2, 0, 0.0);
		coefficients.setElement(2, 1, 0.0);
		coefficients.setElement(3, 0, 0.0);
		coefficients.setElement(3, 1, 1.0);

		coefficients.setElement(4, 0, 0.0);
		coefficients.setElement(4, 1, 0.5);
		coefficients.setElement(5, 0, 0.5);
		coefficients.setElement(5, 1, 0.0);

		return coefficients;

	}

	/** {@inheritDoc} */
	public IMatrix getDisplacementGradientExpandedStrainRelationMatrix() {

		IMatrix coefficients = new IMatrix(4, 4);

		coefficients.setElement(0, 0, 1.0);
		coefficients.setElement(0, 1, 0.0);
		coefficients.setElement(1, 0, 0.0);
		coefficients.setElement(1, 1, 0.0);

		coefficients.setElement(0, 2, 0.0);
		coefficients.setElement(0, 3, 0.5);
		coefficients.setElement(1, 2, 0.5);
		coefficients.setElement(1, 3, 0.0);

		coefficients.setElement(2, 0, 0.0);
		coefficients.setElement(2, 1, 0.5);
		coefficients.setElement(3, 0, 0.5);
		coefficients.setElement(3, 1, 0.0);

		coefficients.setElement(2, 2, 0.0);
		coefficients.setElement(2, 3, 0.0);
		coefficients.setElement(3, 2, 0.0);
		coefficients.setElement(3, 3, 1.0);

		return coefficients;	

	}

	/** {@inheritDoc} */
	public IMatrix getStressRecoveryInitialStressTerms(IVector vNormal, HashMap<String, Double> matValues) {

		double dNu = getPoissonCoefficient(matValues);
		double dc1 = 1 / (1 - dNu);
		double n0 = vNormal.getElement(0);
		double n1 = vNormal.getElement(1);

		IMatrix coefficients = new IMatrix(3, 3);

		coefficients.setElement(0, 0, -n1 * n1 * (1 - dc1 * n0 * n0));
		coefficients.setElement(0, 1, -n1 * n1 * (1 - dc1 * n1 * n1));
		coefficients.setElement(0, 2, -2.0 * n1 * n1 * (-dc1 * n0 * n1));	

		coefficients.setElement(1, 0, -n0 * n0 * (1 - dc1 * n0 * n0));
		coefficients.setElement(1, 1, -n0 * n0 * (1 - dc1 * n1 * n1));
		coefficients.setElement(1, 2, -2.0 * n0 * n0 * (-dc1 * n0 * n1));

		coefficients.setElement(2, 0, n0 * n1 * (1 - dc1 * n0 * n0));
		coefficients.setElement(2, 1, n0 * n1 * (1 - dc1 * n1 * n1));
		coefficients.setElement(2, 2, 2.0 * n0 * n1 * (-dc1 * n0 * n1));

		return coefficients;

	}
	
	/** {@inheritDoc} */
	public IMatrix getStressRecoveryInitialStrainTerms(IVector vNormal, HashMap<String, Double> matValues) {
	throw new UnsupportedOperationException("TO DO!");
	}

	/** {@inheritDoc} */
	public IMatrix getStrainRecoveryInitialStressTerms(IVector vNormal, HashMap<String, Double> matValues) {

		double dE = matValues.get("ELASTICITY");
		double dNu = getPoissonCoefficient(matValues);
		double c1 = (1.0 + dNu) / dE;
		double c2 = 1.0 / (1.0 - dNu);

		double n0 = vNormal.getElement(0);
		double n1 = vNormal.getElement(1);

		IMatrix coefficients = new IMatrix(3, 3);

		coefficients.setElement(0, 0, c1 * (dNu - n1 * n1) * (1 - c2 * n0 * n0));
		coefficients.setElement(0, 1, c1 * (dNu - n1 * n1) * (1 - c2 * n1 * n1));
		coefficients.setElement(0, 2, 2.0 * c1 * (dNu - n1 * n1) * (-c2 * n0 * n1));		

		coefficients.setElement(1, 0, c1 * (dNu - n0 * n0) * (1 - c2 * n0 * n0));
		coefficients.setElement(1, 1, c1 * (dNu - n0 * n0) * (1 - c2 * n1 * n1));
		coefficients.setElement(1, 2, 2.0 * c1 * (dNu - n0 * n0) * (-c2 * n0 * n1));

		coefficients.setElement(2, 0, c1 * n0 * n1 * (1 - c2 * n0 * n0));
		coefficients.setElement(2, 1, c1 * n0 * n1 * (1 - c2 * n1 * n1));
		coefficients.setElement(2, 2, -2.0 * c1 * n0 * n1 * c2 * n0 * n1);

		return coefficients;

	}
	
	/** {@inheritDoc} */
	public IMatrix getStrainRecoveryInitialStrainTerms(IVector vNormal, HashMap<String, Double> matValues) {
	throw new UnsupportedOperationException("TO DO!");
	}

	/** {@inheritDoc} */
	public IMatrix getDualInternalVariablesOperator(IMatrix e) {

		IMatrix d = new IMatrix(3, 3);

		double ex = e.getElement(0, 0);
		double vxy = e.getElement(0, 1);
		double vxz = e.getElement(0, 2);

		double vyx = e.getElement(1, 0);
		double ey = e.getElement(1, 1);
		double vyz = e.getElement(1, 2);

		double vzx = e.getElement(2, 0);
		double vzy = e.getElement(2, 1);

		double gxy = e.getElement(3, 3);

		double ax = 1.0 - vyz * vzy;
		double ay = vxy + vxz * vzy;

		double bx = vyx + vyz * vzx;
		double by = 1.0 - vxz * vzx;


		double k = 1.0 / (ax * by - ay * bx);

		d.setElement(0, 0, ax * ex);
		d.setElement(0, 1, ay * ex);
		d.setElement(0, 2, 0.0);

		d.setElement(1, 0, bx * ey);
		d.setElement(1, 1, by * ey);
		d.setElement(1, 2, 0.0);

		d.setElement(2, 0, 0.0);
		d.setElement(2, 1, 0.0);
		d.setElement(2, 2, 2 * gxy / k);

		d.setScale(k);

		return (d);

	}

	/** {@inheritDoc} */
	public Tensor getDualInternalVariablesOperatorTensor(IMatrix e) {

		Tensor s = new Tensor(4);

		double ex = e.getElement(0, 0);
		double vxy = e.getElement(0, 1);
		double vxz = e.getElement(0, 2);

		double vyx = e.getElement(1, 0);
		double ey = e.getElement(1, 1);
		double vyz = e.getElement(1, 2);

		double vzx = e.getElement(2, 0);
		double vzy = e.getElement(2, 1);
		double ez = e.getElement(2, 2);

		double gxy = e.getElement(3, 3);

		double ax = 1.0 - vyz * vzy;
		double ay = vxy + vxz * vzy;
		double az = vxz + vyz * vxy;

		double bx = vyx + vyz * vzx;
		double by = 1.0 - vxz * vzx;
		double bz = vyz + vxz * vyx;

		double cx = vzx + vyx * vzy;
		double cy = vzy + vxy * vzx;
		double cz = 1.0 - vxy * vyx;

		double k = 1.0 / (ax * by - ay * bx);

		s.setElement(0, 0, k * ax * ex);
		s.setElement(1, 1, k * ay * ex);
		s.setElement(2, 2, k * az * ex);

		s.setElement(3, 3, k * bx * ey);
		s.setElement(4, 4, k * by * ey);
		s.setElement(5, 5, k * bz * ey);

		s.setElement(6, 6, k * cx * ez);
		s.setElement(7, 7, k * cy * ez);
		s.setElement(8, 8, k * cz * ez);

		s.setElement(0, 4, gxy);
		s.setElement(1, 3, gxy);
		s.setElement(4, 0, gxy);
		s.setElement(3, 1, gxy);

		return s;

	}

	/** {@inheritDoc} */
	public IVector modifyDualInternalVariablesVector(IVector s, GeometricProperties gps) {
		return s;
	}

	/** {@inheritDoc}*/
	public IMatrix modifyDualInternalVariablesOperator(IMatrix e, GeometricProperties gps) {
		return e;
	}

	/** Gets the Young's modulus from the HashMap altered due to plane stress state or plane strain state analysis.
	 * @param matValues A map containing the material properties values
	 * @return The altered Young's modulus as a double. */
	public abstract double getPoissonCoefficient(HashMap<String, Double> matValues);

}
