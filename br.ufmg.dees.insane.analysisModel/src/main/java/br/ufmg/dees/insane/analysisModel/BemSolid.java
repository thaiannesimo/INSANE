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

/**
 * A class representing a BemAnalysisModel for Plane problems.
 * Temporary.
 * @author Filipe Emanuel
 * @since September 2011
 */

public class BemSolid extends BemAnalysisModel {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	/** {@inheritDoc}*/
	@Override
	public String getLabel() {
		return "BemSolid";
	}

	/** {@inheritDoc} */
	@Override
	public String[] getDualInternalVariablesLabels() {
		// "sigmaXX", "sigmaYY", "sigmaZZ", "tauXY", "tauXZ", "tauYZ"
		String[] dLabels = {"Stress_Sxx", "Stress_Syy", "Stress_Szz", "Stress_Sxy", "Stress_Sxz", "Stress_Syz"};
//		String[] dLabels = {"\u03c3xx", "\u03c3yy", "\u03c3zz", "\u03c3xy", "\u03c3xz", "\u03c3yz"};
		return dLabels;
	}

	/** {@inheritDoc} */
	@Override
	public String[] getInternalVariablesLabels() {
		// "epsilonXX", "epsilonYY", "epsilonZZ", "gammaXY", "gammaXZ", "gammaYZ"
		String[] dLabels = {"Strain_exx", "Strain_eyy", "Strain_ezz", "Strain_2exy", "Strain_2exz", "Strain_2eyz"};
//		String[] dLabels = {"\u03b5xx", "\u03b5yy", "\u03b5zz", "2\u03b5xy", "2\u03b5xz", "2\u03b5yz"};
		return dLabels;
	}

	/** {@inheritDoc} */
	@Override
	public int getDominion() {
		return 3;
	}


	/** {@inheritDoc}*/
	@Override
	public StringPointValues getDOFLabels() {
		StringPointValues spv = new StringPointValues();
		spv.addPointValue("Dx");
		spv.addPointValue("Dy");
		spv.addPointValue("Dz");
		return spv;
	}

	@Override
	public int getNumberOfInternalVariables() {
		return 6;
	}

	@Override
	public int getNumberOfDualInternalVariables() {
		return 6;
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfDOF(int n) {
		return 3 * n;
	}

	/** {@inheritDoc}*/
	@Override
	public IVector getNormal(IMatrix derivedShapeFunction, IMatrix cartesianNodalCoordsMatrix) {

		IMatrix tangentVectors3D = derivedShapeFunction.mul2(cartesianNodalCoordsMatrix);
		IVector vNormal3D = new IVector(3);
		IVector tg1 = new IVector(3); tangentVectors3D.getRow(0, tg1);
		IVector tg2 = new IVector(3); tangentVectors3D.getRow(1, tg2);
		vNormal3D.cross(tg1, tg2);
		vNormal3D.scale(1 / vNormal3D.norm());
		return vNormal3D;

	}


	/** {@inheritDoc}*/
	public double getJacobianTransformation(IMatrix dl, IMatrix cN) {

		int nIntrinsicCoords = dl.getNumRow();

		switch (nIntrinsicCoords) {

		case 1:

			IMatrix jacobian1D = new IMatrix(dl.getNumRow(), cN.getNumCol()); 
			jacobian1D.mul(dl, cN);
			double j = 0;
			for (int i = 0; i < jacobian1D.getNumCol(); i++) {
				j += jacobian1D.getElement(0, i) * jacobian1D.getElement(0, i);
			}		
			return Math.sqrt(j);

		case 2:

			IMatrix tangentVectors = dl.mul2(cN);
			IVector vNormal = new IVector(3);
			IVector tg1 = new IVector(3); tangentVectors.getRow(0, tg1);
			IVector tg2 = new IVector(3); tangentVectors.getRow(1, tg2);
			vNormal.cross(tg1, tg2);
			return vNormal.norm();	

		case 3:

			IMatrix jacobian3D = dl.mul2(cN);
			double detJ = jacobian3D.determinantLU();
			return detJ;

		default:
			throw new UnsupportedOperationException("Operation not supported");

		}

	}

	/** {@inheritDoc}*/
	@Override
	public ArrayList<StringPointValues> getDOFLabels(int n) {
		ArrayList<StringPointValues> al = new ArrayList<StringPointValues>();
		StringPointValues spv = this.getDOFLabels();
		for (int i = 0; i < n; i++) {
			al.add(i, spv);
		}
		return al;
	}

	/** {@inheritDoc}*/
	@Override
	public IMatrix getDisplacementGradientMatrixAkmi(HashMap<String, Double> matValues) {

		double dE = matValues.get("ELASTICITY");
		double dNu = matValues.get("POISSON");
		double dMi	= dE / (2.0 * (1.0 + dNu));
		double dLambda	= (dNu * dE) / ((1.0 + dNu) * (1.0 - 2.0 * dNu));

		IMatrix mAklr = new IMatrix(9, 3);

		mAklr.setElement(0, 0, 0);
		mAklr.setElement(1, 0, 0);
		mAklr.setElement(2, 0, 1 / dMi);
		mAklr.setElement(3, 0, 0);
		mAklr.setElement(4, 0, 0);
		mAklr.setElement(5, 0, 0);
		mAklr.setElement(6, 0, 0);
		mAklr.setElement(7, 0, 0);
		mAklr.setElement(8, 0, 0);

		mAklr.setElement(0, 1, 0);
		mAklr.setElement(1, 1, 0);
		mAklr.setElement(2, 1, 0);
		mAklr.setElement(3, 1, 0);
		mAklr.setElement(4, 1, 0);
		mAklr.setElement(5, 1, 1 / dMi);
		mAklr.setElement(6, 1, 0);
		mAklr.setElement(7, 1, 0);
		mAklr.setElement(8, 1, 0);

		mAklr.setElement(0, 2, 0);
		mAklr.setElement(1, 2, 0);
		mAklr.setElement(2, 2, 0);
		mAklr.setElement(3, 2, 0);
		mAklr.setElement(4, 2, 0);
		mAklr.setElement(5, 2, 0);
		mAklr.setElement(6, 2, 0);
		mAklr.setElement(7, 2, 0);
		mAklr.setElement(8, 2, 1 / (dLambda + 2 * dMi));

		return mAklr;

	}

	/** {@inheritDoc}*/
	@Override
	public IMatrix getDisplacementGradientMatrixBkmia(HashMap<String, Double> matValues, IMatrix dl, IMatrix cN) {

		int iNodesPerElem = cN.getNumRow();
		int iDoF = cN.getNumCol();
		double dE = matValues.get("ELASTICITY");
		double dNu = matValues.get("POISSON");
		double dMi	= dE / (2.0 * (1.0 + dNu));
		double dLambda	= (dNu * dE) / ((1.0 + dNu) * (1.0 - 2.0 * dNu));

		IMatrix mJac = dl.mul2(cN);

		double jac11 = mJac.getElement(0, 0); // x1/xsi1
		double jac21 = mJac.getElement(0, 1); // x2/xsi1
		double jac31 = mJac.getElement(0, 2); // x3/xsi1

		double m1 = Math.pow(jac11 * jac11 + jac21 * jac21 + jac31 * jac31, 0.5);

		double jac12 = mJac.getElement(1, 0); // x1/xsi2
		double jac22 = mJac.getElement(1, 1); // x2/xsi2
		double jac32 = mJac.getElement(1, 2); // x3/xsi2

		double m2 = Math.pow(jac12 * jac12 + jac22 * jac22 + jac32 * jac32, 0.5);

		double cos = (1 / (m1 * m2)) * (jac11 * jac12 + jac21 * jac22 + jac31 * jac31);

		double sin = Math.sin(Math.acos(cos));

		double xsi1xl1 = 1 / m1;
		double xsi1xl2 = -cos / (m1 * sin);
		double xsi2xl1 = 0;
		double xsi2xl2 = 1 / (m2 * sin);

		IMatrix mBkmia = new IMatrix(iDoF * iDoF, iDoF * iNodesPerElem);

		for (int alpha = 0; alpha < iNodesPerElem; alpha++) {

			mBkmia.setElement(0, alpha * iDoF, xsi1xl1 * dl.getElement(0, alpha) + xsi2xl1 * dl.getElement(1, alpha));
			mBkmia.setElement(1, alpha * iDoF, xsi1xl2 * dl.getElement(0, alpha) + xsi2xl2 * dl.getElement(1, alpha));
			mBkmia.setElement(2, alpha * iDoF, 0);
			mBkmia.setElement(3, alpha * iDoF, 0);
			mBkmia.setElement(4, alpha * iDoF, 0);
			mBkmia.setElement(5, alpha * iDoF, 0);
			mBkmia.setElement(6, alpha * iDoF, 0);
			mBkmia.setElement(7, alpha * iDoF, 0);
			mBkmia.setElement(8, alpha * iDoF, -(dLambda / (dLambda + 2 * dMi)) * (xsi1xl1 * dl.getElement(0, alpha) + xsi2xl1 * dl.getElement(1, alpha)));

			mBkmia.setElement(0, alpha * iDoF + 1, 0);
			mBkmia.setElement(1, alpha * iDoF + 1, 0);
			mBkmia.setElement(2, alpha * iDoF + 1, 0);
			mBkmia.setElement(3, alpha * iDoF + 1, xsi1xl1 * dl.getElement(0, alpha) + xsi2xl1 * dl.getElement(1, alpha));
			mBkmia.setElement(4, alpha * iDoF + 1, xsi1xl2 * dl.getElement(0, alpha) + xsi2xl2 * dl.getElement(1, alpha));
			mBkmia.setElement(5, alpha * iDoF + 1, 0);
			mBkmia.setElement(6, alpha * iDoF + 1, 0);
			mBkmia.setElement(7, alpha * iDoF + 1, 0);
			mBkmia.setElement(8, alpha * iDoF + 1, -(dLambda / (dLambda + 2 * dMi)) * (xsi1xl2 * dl.getElement(0, alpha) + xsi2xl2 * dl.getElement(1, alpha)));

			mBkmia.setElement(0, alpha * iDoF + 2, 0);
			mBkmia.setElement(1, alpha * iDoF + 2, 0);
			mBkmia.setElement(2, alpha * iDoF + 2, -(xsi1xl1 * dl.getElement(0, alpha) + xsi2xl1 * dl.getElement(1, alpha)));
			mBkmia.setElement(3, alpha * iDoF + 2, 0);
			mBkmia.setElement(4, alpha * iDoF + 2, 0);
			mBkmia.setElement(5, alpha * iDoF + 2, -(xsi1xl2 * dl.getElement(0, alpha) + xsi2xl2 * dl.getElement(1, alpha)));
			mBkmia.setElement(6, alpha * iDoF + 2, xsi1xl1 * dl.getElement(0, alpha) + xsi2xl1 * dl.getElement(1, alpha));
			mBkmia.setElement(7, alpha * iDoF + 2, xsi1xl2 * dl.getElement(0, alpha) + xsi2xl2 * dl.getElement(1, alpha));
			mBkmia.setElement(8, alpha * iDoF + 2, 0);

		}

		return mBkmia;		
	}

	/** {@inheritDoc} */
	public IMatrix getRotationMatrix(IMatrix dl, IMatrix cN) {		

		IVector vNormal = this.getNormal(dl, cN);
		double n1 = vNormal.getElement(0);
		double n2 = vNormal.getElement(1);
		double n3 = vNormal.getElement(2);

		IMatrix mJac = dl.mul2(cN);

		double jac11 = mJac.getElement(0, 0); // x1/xsi1
		double jac21 = mJac.getElement(0, 1); // x2/xsi1
		double jac31 = mJac.getElement(0, 2); // x3/xsi1

		double m1 = Math.pow(jac11 * jac11 + jac21 * jac21 + jac31 * jac31, 0.5);

		IMatrix ml = new IMatrix(3, 3);
		ml.setElement(0, 0, (1 / m1) * jac11);
		ml.setElement(0, 1, (1 / m1) * jac21);
		ml.setElement(0, 2, (1 / m1) * jac31);
		ml.setElement(1, 0, n2 * ml.getElement(0, 2) - n3 * ml.getElement(0, 1));
		ml.setElement(1, 1, n3 * ml.getElement(0, 0) - n1 * ml.getElement(0, 2));
		ml.setElement(1, 2, n1 * ml.getElement(0, 1) - n2 * ml.getElement(0, 0));
		ml.setElement(2, 0, n1);
		ml.setElement(2, 1, n2);
		ml.setElement(2, 2, n3);

		return ml;
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix getCompliance(IMatrix e) {
		IMatrix c = new IMatrix(6, 6);

		double ex  = e.getElement(0, 0);
		double vxy = e.getElement(0, 1);
		double vxz = e.getElement(0, 2);

		double vyx = e.getElement(1, 0);
		double ey  = e.getElement(1, 1);
		double vyz = e.getElement(1, 2);

		double vzx = e.getElement(2, 0);
		double vzy = e.getElement(2, 1);
		double ez  = e.getElement(2, 2);

		double gxy = e.getElement(3, 3);
		double gxz = e.getElement(4, 4);
		double gyz = e.getElement(5, 5);

		// all non-zero elastic constants are set
		c.setElement(0, 0, 1.0 / ex);
		c.setElement(0, 1, -vyx / ey);
		c.setElement(0, 2, -vzx / ez);

		c.setElement(1, 0, -vxy / ex);
		c.setElement(1, 1, 1.0 / ey);
		c.setElement(1, 2, -vzy / ez);

		c.setElement(2, 0, -vxz / ex);
		c.setElement(2, 1, -vyz / ey);
		c.setElement(2, 2, 1.0 / ey);

		c.setElement(3, 3, 1.0 / gxy);
		c.setElement(4, 4, 1.0 / gxz);
		c.setElement(5, 5, 1.0 / gyz);

		return c;
	}

	/** {@inheritDoc} */
	public IMatrix reduceToMatrix(Tensor tensor) {

		IMatrix s = new IMatrix(6, 6);

		s.setElement(0, 0, tensor.getElement(0, 0));
		s.setElement(0, 1, tensor.getElement(1, 1));
		s.setElement(0, 2, tensor.getElement(2, 2));
		s.setElement(0, 3, tensor.getElement(0, 1));
		s.setElement(0, 4, tensor.getElement(0, 2));
		s.setElement(0, 5, tensor.getElement(1, 2));

		s.setElement(1, 0, tensor.getElement(3, 3));
		s.setElement(1, 1, tensor.getElement(4, 4));
		s.setElement(1, 2, tensor.getElement(5, 5));
		s.setElement(1, 3, tensor.getElement(3, 4));
		s.setElement(1, 4, tensor.getElement(3, 5));
		s.setElement(1, 5, tensor.getElement(4, 5));

		s.setElement(2, 0, tensor.getElement(6, 6));
		s.setElement(2, 1, tensor.getElement(7, 7));
		s.setElement(2, 2, tensor.getElement(8, 8));
		s.setElement(2, 3, tensor.getElement(6, 7));
		s.setElement(2, 4, tensor.getElement(6, 8));
		s.setElement(2, 5, tensor.getElement(7, 8));


		s.setElement(3, 0, tensor.getElement(0, 3));
		s.setElement(3, 1, tensor.getElement(1, 4));
		s.setElement(3, 2, tensor.getElement(2, 5));
		s.setElement(3, 3, tensor.getElement(0, 4));
		s.setElement(3, 4, tensor.getElement(0, 5));
		s.setElement(3, 5, tensor.getElement(1, 5));

		s.setElement(4, 0, tensor.getElement(0, 6));
		s.setElement(4, 1, tensor.getElement(1, 7));
		s.setElement(4, 2, tensor.getElement(2, 8));
		s.setElement(4, 3, tensor.getElement(0, 7));
		s.setElement(4, 4, tensor.getElement(0, 8));
		s.setElement(4, 5, tensor.getElement(1, 8));

		s.setElement(5, 0, tensor.getElement(3, 6));
		s.setElement(5, 1, tensor.getElement(4, 7));
		s.setElement(5, 2, tensor.getElement(5, 8));
		s.setElement(5, 3, tensor.getElement(3, 7));
		s.setElement(5, 4, tensor.getElement(3, 8));
		s.setElement(5, 5, tensor.getElement(4, 8));

		return s;

	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getDualInternalVariablesOperator(IMatrix e) {
		IMatrix d = new IMatrix(6, 6);

		double ex  = e.getElement(0, 0);
		double vxy = e.getElement(0, 1);
		double vxz = e.getElement(0, 2);

		double vyx = e.getElement(1, 0);
		double ey  = e.getElement(1, 1);
		double vyz = e.getElement(1, 2);

		double vzx = e.getElement(2, 0);
		double vzy = e.getElement(2, 1);
		double ez  = e.getElement(2, 2);

		double gxy = e.getElement(3, 3);
		double gxz = e.getElement(4, 4);
		double gyz = e.getElement(5, 5);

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

		// all non-zero elastic constants are set
		d.setElement(0, 0, ax * ex);
		d.setElement(0, 1, ay * ex);
		d.setElement(0, 2, az * ex);

		d.setElement(1, 0, bx * ey);
		d.setElement(1, 1, by * ey);
		d.setElement(1, 2, bz * ey);

		d.setElement(2, 0, cx * ez);
		d.setElement(2, 1, cy * ez);
		d.setElement(2, 2, cz * ez);

		d.setElement(3, 3, 2 * gxy / k);
		d.setElement(4, 4, 2 * gxz / k);
		d.setElement(5, 5, 2 * gyz / k);

		d.setScale(k);

		return (d);
	}
	
	/** {@inheritDoc} */
	@Override
	public Tensor getComplianceTensor(IMatrix e) {
		Tensor c = new Tensor(4);

		double ex  = e.getElement(0, 0);
		double vxy = e.getElement(0, 1);
		double vxz = e.getElement(0, 2);

		double vyx = e.getElement(1, 0);
		double ey  = e.getElement(1, 1);
		double vyz = e.getElement(1, 2);

		double vzx = e.getElement(2, 0);
		double vzy = e.getElement(2, 1);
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
	@Override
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
		double gxz = e.getElement(4, 4);
		double gyz = e.getElement(5, 5);

		double delta = (1.0 - vxy * vyx - vyz * vzy - vzx * vxz - 2 * vxy * vyz * vzx) / (ex * ey * ez);

		s.setElement(0, 0, (1 - vyz * vzy) / (ey * ez * delta));
		s.setElement(1, 1, (vyx + -vzx * vyz) / (ey * ez * delta));
		s.setElement(2, 2, (vzx + -vyx * vzy) / (ey * ez * delta));

		s.setElement(3, 3, (vxy + vxz * vzy) / (ez * ex * delta));
		s.setElement(4, 4, (1 - vzx * vxz) / (ez * ex * delta));
		s.setElement(5, 5, (vzy + vzx * vxy) / (ez * ex * delta));

		s.setElement(6, 6, (vxz + vxy * vyz) / (ex * ey * delta));
		s.setElement(7, 7, (vyz + vxz * vyx) / (ex * ey * delta));
		s.setElement(8, 8, (1 - vxy * vyx) / (ex * ey * delta));

		s.setElement(0, 4, gxy);
		s.setElement(1, 3, gxy);
		s.setElement(4, 0, gxy);
		s.setElement(3, 1, gxy);

		s.setElement(0, 8, gxz);
		s.setElement(2, 6, gxz);
		s.setElement(8, 0, gxz);
		s.setElement(6, 2, gxz);

		s.setElement(4, 8, gyz);
		s.setElement(5, 7, gyz);
		s.setElement(8, 4, gyz);
		s.setElement(7, 5, gyz);

		return s;
	}

	/** {@inheritDoc} */
	public IVector modifyDualInternalVariablesVector(IVector s, GeometricProperties gps) {
		// TODO Auto-generated method stub				
		return s;
	}

	/** {@inheritDoc}*/
	public IMatrix modifyDualInternalVariablesOperator(IMatrix e, GeometricProperties gps) {
		// TODO Auto-generated method stub
		return e;
	}

	/** {@inheritDoc} */
	public IMatrix getDisplacementGradientReducedStressRelationMatrix(HashMap<String, Double> matValues) {

		double dE = matValues.get("ELASTICITY");
		double dNu = matValues.get("POISSON");
		double dMi = dE / (2.0 * (1.0 + dNu));
		double dLa = (dNu * dE) / ((1.0 + dNu) * (1.0 - 2.0 * dNu));		
		double ca1 = dLa + 2 * dMi;

		IMatrix m = new IMatrix(18, 3);

		m.setElement(0, 0, ca1); m.setElement(0, 1, 0.0); m.setElement(0, 2, 0.0);				
		m.setElement(1, 0, 0.0); m.setElement(1, 1, dLa); m.setElement(1, 2, 0.0);
		m.setElement(2, 0, 0.0); m.setElement(2, 1, 0.0); m.setElement(2, 2, dLa);

		m.setElement(3, 0, dLa); m.setElement(3, 1, 0.0); m.setElement(3, 2, 0.0);
		m.setElement(4, 0, 0.0); m.setElement(4, 1, ca1); m.setElement(4, 2, 0.0);
		m.setElement(5, 0, 0.0); m.setElement(5, 1, 0.0); m.setElement(5, 2, dLa);

		m.setElement(6, 0, dLa); m.setElement(6, 1, 0.0); m.setElement(6, 2, 0.0);
		m.setElement(7, 0, 0.0); m.setElement(7, 1, dLa); m.setElement(7, 2, 0.0);
		m.setElement(8, 0, 0.0); m.setElement(8, 1, 0.0); m.setElement(8, 2, ca1);

		m.setElement(9, 0, 0.0); m.setElement(9, 1, dMi); m.setElement(9, 2, 0.0);
		m.setElement(10, 0, dMi); m.setElement(10, 1, 0.0); m.setElement(10, 2, 0.0);
		m.setElement(11, 0, 0.0); m.setElement(11, 1, 0.0); m.setElement(11, 2, 0.0);

		m.setElement(12, 0, 0.0); m.setElement(12, 1, 0.0); m.setElement(12, 2, dMi);
		m.setElement(13, 0, 0.0); m.setElement(13, 1, 0.0); m.setElement(13, 2, 0.0);
		m.setElement(14, 0, dMi); m.setElement(14, 1, 0.0); m.setElement(14, 2, 0.0);

		m.setElement(15, 0, 0.0); m.setElement(15, 1, 0.0); m.setElement(15, 2, 0.0);
		m.setElement(16, 0, 0.0); m.setElement(16, 1, 0.0); m.setElement(16, 2, dMi);
		m.setElement(17, 0, 0.0); m.setElement(17, 1, dMi); m.setElement(17, 2, 0.0);

		return m;		

	}

	/** {@inheritDoc} */
	public IMatrix getDisplacementGradientExpandedStressRelationMatrix(HashMap<String, Double> matValues) {

		double dE = matValues.get("ELASTICITY");
		double dNu = matValues.get("POISSON");
		double dMi = dE / (2.0 * (1.0 + dNu));
		double dLa = (dNu * dE) / ((1.0 + dNu) * (1.0 - 2.0 * dNu));		
		double ca1 = dLa + 2 * dMi;

		IMatrix m = new IMatrix(9, 9);

		m.setElement(0, 0, ca1); m.setElement(0, 1, 0.0); m.setElement(0, 2, 0.0);				
		m.setElement(1, 0, 0.0); m.setElement(1, 1, dLa); m.setElement(1, 2, 0.0);
		m.setElement(2, 0, 0.0); m.setElement(2, 1, 0.0); m.setElement(2, 2, dLa);

		m.setElement(3, 0, 0.0); m.setElement(3, 1, dMi); m.setElement(3, 2, 0.0);
		m.setElement(4, 0, dMi); m.setElement(4, 1, 0.0); m.setElement(4, 2, 0.0);
		m.setElement(5, 0, 0.0); m.setElement(5, 1, 0.0); m.setElement(5, 2, 0.0);

		m.setElement(6, 0, 0.0); m.setElement(6, 1, 0.0); m.setElement(6, 2, dMi);
		m.setElement(7, 0, 0.0); m.setElement(7, 1, 0.0); m.setElement(7, 2, 0.0);
		m.setElement(8, 0, dMi); m.setElement(8, 1, 0.0); m.setElement(8, 2, 0.0);		

		//-------------------------------------------------------

		m.setElement(0, 3, 0.0); m.setElement(0, 4, dMi); m.setElement(0, 5, 0.0);
		m.setElement(1, 3, dMi); m.setElement(1, 4, 0.0); m.setElement(1, 5, 0.0);
		m.setElement(2, 3, 0.0); m.setElement(2, 4, 0.0); m.setElement(2, 5, 0.0);

		m.setElement(3, 3, dLa); m.setElement(3, 4, 0.0); m.setElement(3, 5, 0.0);
		m.setElement(4, 3, 0.0); m.setElement(4, 4, ca1); m.setElement(4, 5, 0.0);
		m.setElement(5, 3, 0.0); m.setElement(5, 4, 0.0); m.setElement(5, 5, dLa);		

		m.setElement(6, 3, 0.0); m.setElement(6, 4, 0.0); m.setElement(6, 5, 0.0);
		m.setElement(7, 3, 0.0); m.setElement(7, 4, 0.0); m.setElement(7, 5, dMi);
		m.setElement(8, 3, 0.0); m.setElement(8, 4, dMi); m.setElement(8, 5, 0.0);

		//-------------------------------------------------------

		m.setElement(0, 6, 0.0); m.setElement(0, 7, 0.0); m.setElement(0, 8, dMi);
		m.setElement(1, 6, 0.0); m.setElement(1, 7, 0.0); m.setElement(1, 8, 0.0);
		m.setElement(2, 6, dMi); m.setElement(2, 7, 0.0); m.setElement(2, 8, 0.0);

		m.setElement(3, 6, 0.0); m.setElement(3, 7, 0.0); m.setElement(3, 8, 0.0);
		m.setElement(4, 6, 0.0); m.setElement(4, 7, 0.0); m.setElement(4, 8, dMi);
		m.setElement(5, 6, 0.0); m.setElement(5, 7, dMi); m.setElement(5, 8, 0.0);

		m.setElement(6, 6, dLa); m.setElement(6, 7, 0.0); m.setElement(6, 8, 0.0);
		m.setElement(7, 6, 0.0); m.setElement(7, 7, dLa); m.setElement(7, 8, 0.0);
		m.setElement(8, 6, 0.0); m.setElement(8, 7, 0.0); m.setElement(8, 8, ca1);

		return m;		

	}

	/** {@inheritDoc} */
	public IMatrix getDisplacementGradientReducedStrainRelationMatrix() {

		IMatrix m = new IMatrix(18, 3);

		m.setElement(0, 0, 1.0); m.setElement(0, 1, 0.0); m.setElement(0, 2, 0.0);				
		m.setElement(1, 0, 0.0); m.setElement(1, 1, 0.0); m.setElement(1, 2, 0.0);
		m.setElement(2, 0, 0.0); m.setElement(2, 1, 0.0); m.setElement(2, 2, 0.0);

		m.setElement(3, 0, 0.0); m.setElement(3, 1, 0.0); m.setElement(3, 2, 0.0);
		m.setElement(4, 0, 0.0); m.setElement(4, 1, 1.0); m.setElement(4, 2, 0.0);
		m.setElement(5, 0, 0.0); m.setElement(5, 1, 0.0); m.setElement(5, 2, 0.0);

		m.setElement(6, 0, 0.0); m.setElement(6, 1, 0.0); m.setElement(6, 2, 0.0);
		m.setElement(7, 0, 0.0); m.setElement(7, 1, 0.0); m.setElement(7, 2, 0.0);
		m.setElement(8, 0, 0.0); m.setElement(8, 1, 0.0); m.setElement(8, 2, 1.0);

		m.setElement(9, 0, 0.0); m.setElement(9, 1, 0.5); m.setElement(9, 2, 0.0);
		m.setElement(10, 0, 0.5); m.setElement(10, 1, 0.0); m.setElement(10, 2, 0.0);
		m.setElement(11, 0, 0.0); m.setElement(11, 1, 0.0); m.setElement(11, 2, 0.0);

		m.setElement(12, 0, 0.0); m.setElement(12, 1, 0.0); m.setElement(12, 2, 0.5);
		m.setElement(13, 0, 0.0); m.setElement(13, 1, 0.0); m.setElement(13, 2, 0.0);
		m.setElement(14, 0, 0.5); m.setElement(14, 1, 0.0); m.setElement(14, 2, 0.0);

		m.setElement(15, 0, 0.0); m.setElement(15, 1, 0.0); m.setElement(15, 2, 0.0);
		m.setElement(16, 0, 0.0); m.setElement(16, 1, 0.0); m.setElement(16, 2, 0.5);
		m.setElement(17, 0, 0.0); m.setElement(17, 1, 0.5); m.setElement(17, 2, 0.0);

		return m;	

	}

	/** {@inheritDoc} */
	public IMatrix getDisplacementGradientExpandedStrainRelationMatrix() {

		IMatrix m = new IMatrix(9, 9);

		m.setElement(0, 0, 1.0); m.setElement(0, 1, 0.0); m.setElement(0, 2, 0.0);				
		m.setElement(1, 0, 0.0); m.setElement(1, 1, 0.0); m.setElement(1, 2, 0.0);
		m.setElement(2, 0, 0.0); m.setElement(2, 1, 0.0); m.setElement(2, 2, 0.0);

		m.setElement(3, 0, 0.0); m.setElement(3, 1, 0.5); m.setElement(3, 2, 0.0);
		m.setElement(4, 0, 0.5); m.setElement(4, 1, 0.0); m.setElement(4, 2, 0.0);
		m.setElement(5, 0, 0.0); m.setElement(5, 1, 0.0); m.setElement(5, 2, 0.0);

		m.setElement(6, 0, 0.0); m.setElement(6, 1, 0.0); m.setElement(6, 2, 0.5);
		m.setElement(7, 0, 0.0); m.setElement(7, 1, 0.0); m.setElement(7, 2, 0.0);
		m.setElement(8, 0, 0.5); m.setElement(8, 1, 0.0); m.setElement(8, 2, 0.0);		

		//-------------------------------------------------------

		m.setElement(0, 3, 0.0); m.setElement(0, 4, 0.5); m.setElement(0, 5, 0.0);
		m.setElement(1, 3, 0.5); m.setElement(1, 4, 0.0); m.setElement(1, 5, 0.0);
		m.setElement(2, 3, 0.0); m.setElement(2, 4, 0.0); m.setElement(2, 5, 0.0);

		m.setElement(3, 3, 0.0); m.setElement(3, 4, 0.0); m.setElement(3, 5, 0.0);
		m.setElement(4, 3, 0.0); m.setElement(4, 4, 1.0); m.setElement(4, 5, 0.0);
		m.setElement(5, 3, 0.0); m.setElement(5, 4, 0.0); m.setElement(5, 5, 0.0);		

		m.setElement(6, 3, 0.0); m.setElement(6, 4, 0.0); m.setElement(6, 5, 0.0);
		m.setElement(7, 3, 0.0); m.setElement(7, 4, 0.0); m.setElement(7, 5, 0.5);
		m.setElement(8, 3, 0.0); m.setElement(8, 4, 0.5); m.setElement(8, 5, 0.0);

		//-------------------------------------------------------

		m.setElement(0, 6, 0.0); m.setElement(0, 7, 0.0); m.setElement(0, 8, 0.5);
		m.setElement(1, 6, 0.0); m.setElement(1, 7, 0.0); m.setElement(1, 8, 0.0);
		m.setElement(2, 6, 0.5); m.setElement(2, 7, 0.0); m.setElement(2, 8, 0.0);

		m.setElement(3, 6, 0.0); m.setElement(3, 7, 0.0); m.setElement(3, 8, 0.0);
		m.setElement(4, 6, 0.0); m.setElement(4, 7, 0.0); m.setElement(4, 8, 0.5);
		m.setElement(5, 6, 0.0); m.setElement(5, 7, 0.5); m.setElement(5, 8, 0.0);

		m.setElement(6, 6, 0.0); m.setElement(6, 7, 0.0); m.setElement(6, 8, 0.0);
		m.setElement(7, 6, 0.0); m.setElement(7, 7, 0.0); m.setElement(7, 8, 0.0);
		m.setElement(8, 6, 0.0); m.setElement(8, 7, 0.0); m.setElement(8, 8, 1.0);

		return m;	

	}

	/** {@inheritDoc} */
	public IMatrix getStressRecoveryInitialStressTerms(IVector vNormal, HashMap<String, Double> matValues) {
		throw new UnsupportedOperationException("TO DO!");
	}


	/** {@inheritDoc} */
	public IMatrix getStrainRecoveryInitialStressTerms(IVector vNormal, HashMap<String, Double> matValues) {
		throw new UnsupportedOperationException("TO DO!");
	}

}
