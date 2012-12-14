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

import java.util.HashMap;

import br.ufmg.dees.insane.util.geometricProperties.GeometricProperties;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/** A abstract class for BemPlaneElasticity analysis models.
 * @author Filipe Emanuel, Rodrigo Peixoto.
 * @since August 2011. */
public abstract class BemPlaneElasticity extends BemPlane {

	private static final long serialVersionUID = 1L;

	@Override
	public int getNumberOfDOF(int n) {
		return 2 * n;
	}

	@Override
	public int getNumberOfInternalVariables() {
		return 3;
	}

	@Override
	public int getNumberOfDualInternalVariables() {
		return 3;
	}

	@Override
	public StringPointValues getDOFLabels() {
		StringPointValues spv = new StringPointValues();
		spv.addPointValue("Dx");
		spv.addPointValue("Dy");

		return spv;
	}

	@Override
	public String[] getInternalVariablesLabels() {
		String[] dLabels = {"Strain_exx", "Strain_eyy", "Strain_exy"};
		return dLabels;
	}

	@Override
	public String[] getDualInternalVariablesLabels() {
		String[] dLabels = {"Stress_Sxx", "Stress_Syy", "Stress_Sxy"};
		return dLabels;
	}
	
	@Override
	public IMatrix getDisplacementGradientAMatrix(HashMap<String, Double> matValues) {

		double dE = matValues.get("ELASTICITY");
		double dNu = matValues.get("POISSON");
		double dMi	= dE / (2.0 * (1.0 + dNu));
		double dLambdal	= this.getLambda(dE, dNu);

		IMatrix mAklr = new IMatrix(4, 2);

		mAklr.setElement(0, 0, 0);
		mAklr.setElement(1, 0, 1 / dMi);
		mAklr.setElement(2, 0, 0);
		mAklr.setElement(3, 0, 0);

		mAklr.setElement(0, 1, 0);
		mAklr.setElement(1, 1, 0);
		mAklr.setElement(2, 1, 0);
		mAklr.setElement(3, 1, 1 / (dLambdal + 2 * dMi));

		return mAklr;

	}

	@Override
	public IMatrix getDisplacementGradientBMatrix(HashMap<String, Double> matValues, IMatrix dl, IMatrix cN) {

		int iNodesPerElem = cN.getNumRow();
		int iDoF = cN.getNumCol();

		double dE = matValues.get("ELASTICITY");
		double dNu = matValues.get("POISSON");
		double dMi	= dE / (2.0 * (1.0 + dNu));
		double dLambdal	= this.getLambda(dE, dNu);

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
			mBkmia.setElement(3, alpha * iDoF, -(dLambdal / (dLambdal + 2 * dMi)) * xsi1xl1 * dl.getElement(0, alpha));

			mBkmia.setElement(0, alpha * iDoF + 1, 0);
			mBkmia.setElement(1, alpha * iDoF + 1, -dl.getElement(0, alpha) * xsi1xl1);
			mBkmia.setElement(2, alpha * iDoF + 1, dl.getElement(0, alpha) * xsi1xl1);
			mBkmia.setElement(3, alpha * iDoF + 1, 0);			

		}

		return mBkmia;		
	}
	
	@Override
	public IMatrix getDisplacementGradientCMatrix(HashMap<String, Double> matValues) {

		double dE = matValues.get("ELASTICITY");
		double dNu = matValues.get("POISSON");
		double dMi	= dE / (2.0 * (1.0 + dNu));
		double dLambdal	= this.getLambda(dE, dNu);

		IMatrix mCklr = new IMatrix(4, 3);

		mCklr.setElement(0, 0, 0);
		mCklr.setElement(1, 0, 0);
		mCklr.setElement(2, 0, 0);
		mCklr.setElement(3, 0, 0);

		mCklr.setElement(0, 1, 0);
		mCklr.setElement(1, 1, 0);
		mCklr.setElement(2, 1, 0);
		mCklr.setElement(3, 1, -1 / (dLambdal + 2 * dMi));
		
		mCklr.setElement(0, 2, 0);
		mCklr.setElement(1, 2, -1 / dMi);
		mCklr.setElement(2, 2, 0);
		mCklr.setElement(3, 2, 0);

		return mCklr;

	}

	@Override
	public IMatrix getDisplacementGradientTStressMatrix(HashMap<String, Double> matValues) {

		double dE = matValues.get("ELASTICITY");
		double dNu = matValues.get("POISSON");
		double dMi	= dE / (2.0 * (1.0 + dNu));
		double dLambdal	= this.getLambda(dE, dNu);

		IMatrix coefficients = new IMatrix(3, 4);

		coefficients.setElement(0, 0, dLambdal + 2.0 * dMi);
		coefficients.setElement(0, 1, 0.0);
		coefficients.setElement(0, 2, 0.0);
		coefficients.setElement(0, 3, dLambdal);

		coefficients.setElement(1, 0, dLambdal);
		coefficients.setElement(1, 1, 0.0);
		coefficients.setElement(1, 2, 0.0);
		coefficients.setElement(1, 3, dLambdal + 2.0 * dMi);

		coefficients.setElement(2, 0, 0.0);
		coefficients.setElement(2, 1, dMi);
		coefficients.setElement(2, 2, dMi);
		coefficients.setElement(2, 3, 0.0);

		return coefficients;		

	}

	@Override
	public IMatrix getDisplacementGradientTStrainMatrix() {

		IMatrix coefficients = new IMatrix(3, 4);

		coefficients.setElement(0, 0, 1.0);
		coefficients.setElement(0, 1, 0.0);
		coefficients.setElement(0, 2, 0.0);
		coefficients.setElement(0, 3, 0.0);

		coefficients.setElement(1, 0, 0.0);
		coefficients.setElement(1, 1, 0.0);
		coefficients.setElement(1, 2, 0.0);
		coefficients.setElement(1, 3, 1.0);

		coefficients.setElement(2, 0, 0.0);
		coefficients.setElement(2, 1, 0.5);
		coefficients.setElement(2, 2, 0.5);
		coefficients.setElement(2, 3, 0.0);

		return coefficients;

	}

	@Override
	public IMatrix getDisplacementGradientXMatrix(double[] x) {

		double dx1 = x[0];
		double dx2 = x[1];

		IMatrix coefficients = new IMatrix(2, 4);

		coefficients.setElement(0, 0, dx1);
		coefficients.setElement(0, 1, dx2);
		coefficients.setElement(0, 2, 0.0);
		coefficients.setElement(0, 3, 0.0);

		coefficients.setElement(1, 0, 0.0);
		coefficients.setElement(1, 1, 0.0);
		coefficients.setElement(1, 2, dx1);
		coefficients.setElement(1, 3, dx2);

		return coefficients;		

	}

	@Override
	public IMatrix getDisplacementGradientNMatrix(IVector n) {

		double dn1 = n.getElement(0);
		double dn2 = n.getElement(1);

		IMatrix coefficients = new IMatrix(2, 3);

		coefficients.setElement(0, 0, dn1);
		coefficients.setElement(0, 1, 0.0);
		coefficients.setElement(0, 2, dn2);

		coefficients.setElement(1, 0, 0.0);
		coefficients.setElement(1, 1, dn2);
		coefficients.setElement(1, 2, dn1);

		return coefficients;		

	}
	
	@Override
	public IMatrix getLocalSystemRotationLMatrix(IMatrix dl, IMatrix cN, IVector n) {

		double n1 = n.getElement(0);
		double n2 = n.getElement(1);

		IMatrix coefficients = new IMatrix(2, 2);
		coefficients.setElement(0, 0, -n2);
		coefficients.setElement(0, 1, n1);
		coefficients.setElement(1, 0, n1);
		coefficients.setElement(1, 1, n2);

		return coefficients;
		
	}

	/** {@inheritDoc} */
	public Tensor getComplianceTensor(IMatrix e) {
		Tensor c = new Tensor(4);

		// Need to verify the non isotropic modification of the Poisson C.

		double ex  = e.getElement(0, 0);
		double vxy = getPoissonCoefficient(e.getElement(0, 1));
		double vxz = getPoissonCoefficient(e.getElement(0, 2));

		double vyx = getPoissonCoefficient(e.getElement(1, 0));
		double ey  = e.getElement(1, 1);
		double vyz = getPoissonCoefficient(e.getElement(1, 2));

		double vzx = getPoissonCoefficient(e.getElement(2, 0));
		double vzy = getPoissonCoefficient(e.getElement(2, 1));
		double ez  = e.getElement(2, 2);

		double gxy = e.getElement(3, 3);
		double gxz = e.getElement(4, 4);
		double gyz = e.getElement(5, 5);

		// all non-zero elastic constants are set
		c.setElement(0, 0, 1.0 / ex);
		c.setElement(1, 1, -vyx / ey);
		c.setElement(2, 2, -vzx / ez);

		c.setElement(3, 3, -vxy / ex);
		c.setElement(4, 4, 1.0 / ey);
		c.setElement(5, 5, -vzy / ez);

		c.setElement(6, 6, -vxz / ex);
		c.setElement(7, 7, -vyz / ey);
		c.setElement(8, 8, 1.0 / ey);

		c.setElement(0, 4, 1.0 / gxy);
		c.setElement(1, 3, 1.0 / gxy);
		c.setElement(4, 0, 1.0 / gxy);
		c.setElement(3, 1, 1.0 / gxy);

		c.setElement(0, 8, 1.0 / gxz);
		c.setElement(2, 6, 1.0 / gxz);
		c.setElement(8, 0, 1.0 / gxz);
		c.setElement(6, 2, 1.0 / gxz);

		c.setElement(4, 8, 1.0 / gyz);
		c.setElement(5, 7, 1.0 / gyz);
		c.setElement(8, 4, 1.0 / gyz);
		c.setElement(7, 5, 1.0 / gyz);

		return c;
	}

	/** {@inheritDoc} */
	public IMatrix getActiveInternalVariablesTensor(IVector a) {
		IMatrix tensor = new IMatrix(3, 3);
		tensor.setElement(0, 0, a.getElement(0));
		tensor.setElement(0, 1, a.getElement(2));
		tensor.setElement(1, 1, a.getElement(1));
		tensor.setElement(1, 0, a.getElement(2));
		return tensor;
	}

	/** {@inheritDoc} */
	public IVector getActiveInternalVariablesVector(IMatrix a) {
		IVector vec = new IVector(3);
		vec.setElement(0, a.getElement(0, 0));
		vec.setElement(1, a.getElement(1, 1));
		vec.setElement(2, a.getElement(0, 1));
		return vec;
	}

	/** {@inheritDoc} */
	public IMatrix getActiveDualInternalVariablesTensor(IVector a) {
		IMatrix tensor = new IMatrix(3, 3);
		tensor.setElement(0, 0, a.getElement(0));
		tensor.setElement(0, 1, a.getElement(2));
		tensor.setElement(1, 1, a.getElement(1));
		tensor.setElement(1, 0, a.getElement(2));
		return tensor;
	}

	/** {@inheritDoc} */
	public IVector getActiveDualInternalVariablesVector(IMatrix a) {
		IVector vec = new IVector(3);
		vec.setElement(0, a.getElement(0, 0));
		vec.setElement(1, a.getElement(1, 1));
		vec.setElement(2, a.getElement(0, 1));
		return vec;
	}
	
	/** {@inheritDoc} */
	public IVector reduceToVector(Tensor tensor) {
		IVector vector = new IVector(3);
		vector.setElement(0, tensor.getElement(0, 0));
		vector.setElement(1, tensor.getElement(1, 1));
		vector.setElement(2, tensor.getElement(0, 1));
		return vector;				
	}



	@Override
	public IMatrix getStressRecoveryInitialStressTerms(IVector vNormal, IMatrix matValues) {

		// (* Yet to check. *)
		
		double vxy = matValues.getElement(0, 1);

		double dNu = getPoissonCoefficient(vxy);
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

	@Override
	public IMatrix getStressRecoveryInitialStrainTerms(IVector vNormal, IMatrix matValues) {
		
		// (* Yet to check. *)
		
		double ex = matValues.getElement(0, 0);
		double vxy = matValues.getElement(0, 1);

		double dE = getYoungModulus(ex, vxy);
		double dNu = getPoissonCoefficient(vxy);
		double dMi	= dE / (2.0 * (1.0 + dNu));
		double dLambdal	= this.getLambda(dE, dNu);

		IMatrix coefficients = new IMatrix(3, 3);

		coefficients.setElement(0, 0, dLambdal + 2 * dMi);
		coefficients.setElement(0, 1, dLambdal);
		coefficients.setElement(0, 2, 0.0);		

		coefficients.setElement(1, 0, dLambdal);
		coefficients.setElement(1, 1, dLambdal + 2 * dMi);
		coefficients.setElement(1, 2, 0.0);

		coefficients.setElement(2, 0, 0.0);
		coefficients.setElement(2, 1, 0.0);
		coefficients.setElement(2, 2, 2 * dMi);

		return coefficients;
	}

	@Override
	public IMatrix getStrainRecoveryInitialStressTerms(IVector vNormal, IMatrix matValues) {

		// (* Yet to check. *)
		
		double ex = matValues.getElement(0, 0);
		double vxy = matValues.getElement(0, 1);

		double dE = getYoungModulus(ex, vxy);
		double dNu = getPoissonCoefficient(vxy);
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
		
		coefficients.add(this.getDualInternalVariablesOperator(matValues).inverse());

		return coefficients;

	}

	@Override
	public IMatrix getStrainRecoveryInitialStrainTerms(IVector vNormal, IMatrix matValues) {
		throw new UnsupportedOperationException("TO DO!");
	}
	
	

	/** {@inheritDoc} */
	public IVector modifyDualInternalVariablesVector(IVector s, GeometricProperties gps) {
		return s;
	}

	/** {@inheritDoc}*/
	public IMatrix modifyDualInternalVariablesOperator(IMatrix e, GeometricProperties gps) {
		return e;
	}

	/** Gets the altered Poisson's coefficient due to plane stress state or plane strain state analysis.
	 *  * @param dNu The unaltered Poisson's coefficient.
	 * @return The altered Poisson's coefficient as a double. */
	public abstract double getPoissonCoefficient(double dNu);

	/** Gets the altered Young's modulus due to plane stress state or plane strain state analysis.
	 * @param dE The unaltered Young's modulus.
	 * @param dNu The unaltered Poisson's coefficient.
	 * @return The altered Young's modulus as a double. */
	public abstract double getYoungModulus(double dE, double dNu);

	/** Gets the altered Lamé Parameter \lambda due to plane stress state or plane strain state analysis.
	 * @param dE The unaltered Young's modulus.
	 * @param dNu The unaltered Poisson's coefficient.
	 * @return The altered Lamé Parameter \lambda as a double. */
	public abstract double getLambda(double dE, double dNu);

}
