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

import br.ufmg.dees.insane.util.geometricProperties.GeometricProperties;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/** 
 * A class representing a shell.
 * @author Flavio Ajeje, Roque Pitangueira
 * @since 20/05/2008
 */
public abstract class PlaneShellDrilling extends AnalysisModel {

	/**
	 * @uml.property  name="planeAnalysisModel"
	 * @uml.associationEnd  multiplicity="(1 1)"
	 */
	private AnalysisModel planeAnalysisModel = new PlaneStressWithDrillingRotation();
	/**
	 * @uml.property  name="plateAnalysisModel"
	 * @uml.associationEnd  
	 */
	private AnalysisModel plateAnalysisModel = null;

	
	/** {@inheritDoc} */
	@Override
	public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
		int i = 0;
		int j = 1;
		int m = cN.getNumRow() - 1;
		double xi = cN.getElement(i, 0);
		double yi = cN.getElement(i, 1);
		double zi = cN.getElement(i, 2);
		double xj = cN.getElement(j, 0);
		double yj = cN.getElement(j, 1);
		double zj = cN.getElement(j, 2);
		double xm = cN.getElement(m, 0);
		double ym = cN.getElement(m, 1);
		double zm = cN.getElement(m, 2);

		// Calculates the direction cosines of the x local axis 
		double xij = xj - xi;
		double yij = yj - yi;
		double zij = zj - zi;
		double lij = Math.sqrt(xij * xij + yij * yij + zij * zij);
		double lxx = xij / lij;
		double lxy = yij / lij;
		double lxz = zij / lij;

		// Calculates the direction cosines of the z local axis
		double xim = xm - xi;
		double yim = ym - yi;
		double zim = zm - zi;
		double lzx = yij * zim - zij * yim;
		double lzy = xim * zij - zim * xij;
		double lzz = xij * yim - yij * xim;
		double dz = Math.sqrt(lzx * lzx + lzy * lzy + lzz * lzz);
		lzx = lzx / dz;
		lzy = lzy / dz;
		lzz = lzz / dz;

		// Calculates the direction cosines of the y local axis
		double lyx = lzy * lxz - lxy * lzz;
		double lyy = lxx * lzz - lzx * lxz;
		double lyz = lzx * lxy - lzy * lxx;

		IMatrix l = new IMatrix(5, 6);
		l.setZero();
		l.setElement(0, 0, lxx);
		l.setElement(0, 1, lxy);
		l.setElement(0, 2, lxz);
		l.setElement(1, 0, lyx);
		l.setElement(1, 1, lyy);
		l.setElement(1, 2, lyz);
		l.setElement(2, 0, lzx);
		l.setElement(2, 1, lzy);
		l.setElement(2, 2, lzz);
		l.setElement(3, 3, -lyx);
		l.setElement(3, 4, -lyy);
		l.setElement(3, 5, -lyz);
		l.setElement(4, 3, lxx);
		l.setElement(4, 4, lxy);
		l.setElement(4, 5, lxz);

		int nNos = cN.getNumRow();
		IMatrix transf = new IMatrix(nNos * 5, nNos * 6);
		transf.setZero();
		// Inserting the l matrix at the node positions
		for (int k = 0; k < nNos; k++) {
			l.copySubMatrix(0, 0, 5, 6, 5 * k, 6 * k, transf);
		}
		return (transf);
	}
	
	/** {@inheritDoc} */
//	@Override
//	public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
//		int i = 0;
//		int j = 1;
//		int m = cN.getNumRow() - 1;
//		double xi = cN.getElement(i, 0);
//		double yi = cN.getElement(i, 1);
//		double zi = cN.getElement(i, 2);
//		double xj = cN.getElement(j, 0);
//		double yj = cN.getElement(j, 1);
//		double zj = cN.getElement(j, 2);
//		double xm = cN.getElement(m, 0);
//		double ym = cN.getElement(m, 1);
//		double zm = cN.getElement(m, 2);
//
//		// Calculates the direction cosines of the x local axis 
//		double xij = xj - xi;
//		double yij = yj - yi;
//		double zij = zj - zi;
//		double lij = Math.sqrt(xij * xij + yij * yij + zij * zij);
//		double lxx = xij / lij;
//		double lxy = yij / lij;
//		double lxz = zij / lij;
//
//		// Calculates the direction cosines of the z local axis
//		double xim = xm - xi;
//		double yim = ym - yi;
//		double zim = zm - zi;
//		double lzx = yij * zim - zij * yim;
//		double lzy = xim * zij - zim * xij;
//		double lzz = xij * yim - yij * xim;
//		double dz = Math.sqrt(lzx * lzx + lzy * lzy + lzz * lzz);
//		lzx = lzx / dz;
//		lzy = lzy / dz;
//		lzz = lzz / dz;
//
//		// Calculates the direction cosines of the y local axis
//		double lyx = lzy * lxz - lxy * lzz;
//		double lyy = lxx * lzz - lzx * lxz;
//		double lyz = lzx * lxy - lzy * lxx;
//
//		IMatrix l = new IMatrix(5, 6);
//		l.setZero();
//		l.setElement(0, 0, lxx);
//		l.setElement(0, 1, lxy);
//		l.setElement(0, 2, lxz);
//		l.setElement(1, 0, lyx);
//		l.setElement(1, 1, lyy);
//		l.setElement(1, 2, lyz);
//		l.setElement(2, 0, lzx);
//		l.setElement(2, 1, lzy);
//		l.setElement(2, 2, lzz);
//		l.setElement(3, 3, -lyx);
//		l.setElement(3, 4, -lyy);
//		l.setElement(3, 5, -lyz);
//		l.setElement(4, 3, lxx);
//		l.setElement(4, 4, lxy);
//		l.setElement(4, 5, lxz);
//
//		int nNos = cN.getNumRow();
//		IMatrix transf = new IMatrix(nNos * 5, nNos * 6);
//		transf.setZero();
//		// Inserting the l matrix at the node positions
//		for (int k = 0; k < nNos; k++) {
//			l.copySubMatrix(0, 0, 5, 6, 5 * k, 6 * k, transf);
//		}
//		return (transf);
//	}
	
	/**
	 * Gets the plane analysis model of this shell.
	 * @return  The plane analysis model of this shell
	 * @uml.property  name="planeAnalysisModel"
	 */
	public AnalysisModel getPlaneAnalysisModel() {
		return planeAnalysisModel;
	}

	/**
	 * Gets the plate analysis model of this shell.
	 * @return  The plate analysis model of this shell
	 * @uml.property  name="plateAnalysisModel"
	 */
	public AnalysisModel getPlateAnalysisModel() {
		return plateAnalysisModel;
	}

	/**
	 * Sets the plate analysis model to be included in this shell.
	 * @param plateAnalysisModel  The plate analysis model to be set.
	 * @uml.property  name="plateAnalysisModel"
	 */
	public void setPlateAnalysisModel(AnalysisModel plateAnalysisModel) {
		this.plateAnalysisModel = plateAnalysisModel;
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix getDualInternalVariablesOperator(IMatrix e) {

		IMatrix dm = this.getPlaneAnalysisModel().getDualInternalVariablesOperator(e);
		IMatrix df = this.getPlateAnalysisModel().getDualInternalVariablesOperator(e);

		IMatrix d = new IMatrix(dm.getNumRow() + df.getNumRow(), dm.getNumCol() + df.getNumCol());
		d.setZero();

		dm.copySubMatrix(0, 0, dm.getNumRow(), dm.getNumCol(), 0, 0, d);
		df.copySubMatrix(0, 0, df.getNumRow(), df.getNumCol(), dm.getNumRow(), dm.getNumCol(), d);

		return d;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix modifyDualInternalVariablesOperator(IMatrix e, GeometricProperties gps) {

		int sizeOfDm = this.getPlaneAnalysisModel().getNumberOfDualInternalVariables();
		int sizeOfDf = this.getPlateAnalysisModel().getNumberOfDualInternalVariables();

		IMatrix df = new IMatrix(sizeOfDf, sizeOfDf);
		e.copySubMatrix(sizeOfDm, sizeOfDm, sizeOfDf, sizeOfDf, 0, 0, df);
		this.getPlateAnalysisModel().modifyDualInternalVariablesOperator(df, gps);

		df.copySubMatrix(0, 0, sizeOfDf, sizeOfDf, sizeOfDm, sizeOfDm, e);

		return e;
	}

	/** {@inheritDoc} */
	@Override
	public double getJacobianTransformation(IMatrix dl, IMatrix cN) {
		IMatrix cl = this.getLocalCoords(this.getRotationMatrix(dl, cN), cN);
		return this.getPlaneAnalysisModel().getJacobianTransformation(dl, cl);
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
		IMatrix cl = this.getLocalCoords(this.getRotationMatrix(d, c), c);
		IMatrix bm = this.getPlaneAnalysisModel().getInternalVariablesOperator(d, d2, n, cl);
		IMatrix bf = this.getPlateAnalysisModel().getInternalVariablesOperator(d, d2, n, cl);
		int numberOfMembraneDOF = this.getPlaneAnalysisModel().getDOFLabels().getSize();
		int numberOfPlateDOF = this.getPlateAnalysisModel().getDOFLabels().getSize();

		IMatrix b = new IMatrix(bm.getNumRow() + bf.getNumRow(), bm.getNumCol() + bf.getNumCol());
		b.setZero();

		int contM = 0;
		int contF = 0;
		for (int i = 0; i < c.getNumRow(); i++) {
			bm.copySubMatrix(0, contM, bm.getNumRow(), numberOfMembraneDOF, 0, contM + contF, b);
			bf.copySubMatrix(0, contF, bf.getNumRow(), numberOfPlateDOF, bm.getNumRow(), numberOfMembraneDOF + contM + contF, b);

			contM = contM + numberOfMembraneDOF;
			contF = contF + numberOfPlateDOF;
		}

		return b;
	}

	/** {@inheritDoc} */
	@Override
	public boolean containsDOFlabel(String s) {
		return (this.getPlaneAnalysisModel().containsDOFlabel(s) || this.getPlateAnalysisModel().containsDOFlabel(s));

	}

	/** {@inheritDoc} */
	@Override
	public StringPointValues getDOFLabels() {
		StringPointValues spv = new StringPointValues();
		spv.addPointValue("Dx");
		spv.addPointValue("Dy");
		spv.addPointValue("Dz");
		spv.addPointValue("Rx");
		spv.addPointValue("Ry");
		spv.addPointValue("Rz");

		return spv;
	}

	/** {@inheritDoc} */
	@Override
	public ArrayList<StringPointValues> getDOFLabels(int n) {
		ArrayList<StringPointValues> al = new ArrayList<StringPointValues>();
		StringPointValues spv = this.getDOFLabels();
		for (int i = 0; i < n; i++) {
			al.add(i, spv);
		}
		return al;
	}

	/** {@inheritDoc} */
	@Override
	public int getDOFindex(String s) {
		if (s.trim().equals("Dx")) {
			return 0;
		} else if (s.trim().equals("Dy")) {
			return 1;
		} else if (s.trim().equals("Dz")) {
			return 2;
		} else if (s.trim().equals("Rx")) {
			return 3;
		} else if (s.trim().equals("Ry")) {
			return 4;
		} else if (s.trim().equals("Rz")) {
			return 5;
		} else {
			return -1;
		}
	}

	/** {@inheritDoc} */
	@Override
	public int getDominion() {
		return 3;
	}

	/** {@inheritDoc} */
	@Override
	public String[] getInternalVariablesLabels() {

		String[] planeLabels = this.getPlaneAnalysisModel().getInternalVariablesLabels();
		String[] plateLabels = this.getPlateAnalysisModel().getInternalVariablesLabels();

		String[] dLabels = new String[planeLabels.length + plateLabels.length];

		for (int i = 0; i < planeLabels.length; i++) {
			dLabels[i] = planeLabels[i];
		}

		for (int i = 0; i < plateLabels.length; i++) {
			dLabels[i + planeLabels.length] = plateLabels[i];
		}

		return dLabels;
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfDualInternalVariables() {
		return this.getPlaneAnalysisModel().getNumberOfDualInternalVariables() + this.getPlateAnalysisModel().getNumberOfDualInternalVariables();
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfInternalVariables() {
		return this.getPlaneAnalysisModel().getNumberOfInternalVariables() + this.getPlateAnalysisModel().getNumberOfInternalVariables();
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getStateVariablesOperator(IMatrix d, IVector n, IMatrix c) {

		IMatrix nm = this.getPlaneAnalysisModel().getStateVariablesOperator(d, n, c);
		IMatrix nf = this.getPlateAnalysisModel().getStateVariablesOperator(d, n, c);
		int numberOfMembraneDOF = this.getPlaneAnalysisModel().getDOFLabels().getSize();
		int numberOfPlateDOF = this.getPlateAnalysisModel().getDOFLabels().getSize();

		IMatrix matrixN = new IMatrix(nm.getNumRow() + nf.getNumRow(), nm.getNumCol() + nf.getNumCol());
		matrixN.setZero();

		int contM = 0;
		int contF = 0;
		for (int i = 0; i < c.getNumRow(); i++) {
			nm.copySubMatrix(0, contM, nm.getNumRow(), numberOfMembraneDOF, 0, contM + contF, matrixN);
			nf.copySubMatrix(0, contF, nf.getNumRow(), numberOfPlateDOF, nm.getNumRow(), numberOfMembraneDOF + contF, matrixN);
			contM = contM + numberOfMembraneDOF;
			contF = contF + numberOfPlateDOF;
		}
		return matrixN;
	}

	/** {@inheritDoc} */
	@Override
	public IVector modifyDualInternalVariablesVector(IVector s, GeometricProperties gps) {

		double t = gps.getThickness();
		double cf = t * t / 12;
		for (int i = 3; i < s.getSize(); i++) {
			s.setElement(i, s.getElement(i) * cf);
		}
		return s;

	}

	/** {@inheritDoc} */
	@Override
	public IMatrix modifyInternalVariablesOperator(IMatrix e, IMatrix p) {
		return e;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getGeometricOperator(IVector n1) {
		return this.getPlateAnalysisModel().getGeometricOperator(n1);
	}

	/** {@inheritDoc} */
	@Override
	public double getIntegrationFactor(IVector n, IMatrix cn, GeometricProperties gps) {
		return gps.getThickness();
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfDOF(int n) {
		return 6 * n;
	}

	/** {@inheritDoc} */
	public IMatrix getRotationMatrix(IMatrix dl, IMatrix cN) {
		int i = 0;
		int j = 1;
		int m = cN.getNumRow() - 1;
		double xi = cN.getElement(i, 0);
		double yi = cN.getElement(i, 1);
		double zi = cN.getElement(i, 2);
		double xj = cN.getElement(j, 0);
		double yj = cN.getElement(j, 1);
		double zj = cN.getElement(j, 2);
		double xm = cN.getElement(m, 0);
		double ym = cN.getElement(m, 1);
		double zm = cN.getElement(m, 2);

		// Calculates the direction cosines of the x local axis 
		double xij = xj - xi;
		double yij = yj - yi;
		double zij = zj - zi;
		double lij = Math.sqrt(xij * xij + yij * yij + zij * zij);
		double lxx = xij / lij;
		double lxy = yij / lij;
		double lxz = zij / lij;

		// Calculates the direction cosines of the z local axis 
		double xim = xm - xi;
		double yim = ym - yi;
		double zim = zm - zi;
		double lzx = yij * zim - zij * yim;
		double lzy = xim * zij - zim * xij;
		double lzz = xij * yim - yij * xim;
		double dz = Math.sqrt(lzx * lzx + lzy * lzy + lzz * lzz);
		lzx = lzx / dz;
		lzy = lzy / dz;
		lzz = lzz / dz;

		// Calculates the direction cosines of the y local axis 
		double lyx = lzy * lxz - lxy * lzz;
		double lyy = lxx * lzz - lzx * lxz;
		double lyz = lzx * lxy - lzy * lxx;

		IMatrix l = new IMatrix(3, 3);
		l.setZero();
		l.setElement(0, 0, lxx);
		l.setElement(0, 1, lxy);
		l.setElement(0, 2, lxz);
		l.setElement(1, 0, lyx);
		l.setElement(1, 1, lyy);
		l.setElement(1, 2, lyz);
		l.setElement(2, 0, lzx);
		l.setElement(2, 1, lzy);
		l.setElement(2, 2, lzz);

		return l;
	}

	/**
	 * Returns a matrix with the local coordinates.
	 * @param r The rotation matrix
	 * @param c The global coordinates matrix
	 * @return A matrix with the local coordinates
	 */
	private IMatrix getLocalCoords(IMatrix r, IMatrix c) {
		int nNos = c.getNumRow();
		IMatrix localCoords = new IMatrix(nNos, 2);
		for (int i = 0; i < nNos; i++) {
			IVector gc = new IVector(3);
			c.getRow(i, gc);
			IVector lc = new IVector(3);
			lc.mul(r, gc);
			localCoords.setElement(i, 0, lc.getElement(0));
			localCoords.setElement(i, 1, lc.getElement(1));
		}
		return localCoords;
	}

}
