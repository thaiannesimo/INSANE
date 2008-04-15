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

import java.io.Serializable;
import java.util.ArrayList;

import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/** 
 * A class representing analysis model referring to the
 * triagular plate-bending element nonconforming of 
 * three node developed by Cheung, king and Zienkiewicz
 * called CKZ triangle.
 * @author Samir Silva
 * @since 18/08/2006
 */
public class CKZKirchhoffPlate extends KirchhoffPlate implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs a new CKZKirchhoffPlate.
	 */
	public CKZKirchhoffPlate() {
	}

	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return "CKZKirchhoffPlate";
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getGeometricOperator(IVector n1) {
		IMatrix n = new IMatrix(3, 9);
		n.setZero();
		if (n1.getSize() == 9) {
			n.setElement(0, 0, n1.getElement(0));
			n.setElement(1, 1, n1.getElement(0));
			n.setElement(2, 2, n1.getElement(0));
			n.setElement(0, 3, n1.getElement(3));
			n.setElement(1, 4, n1.getElement(3));
			n.setElement(2, 5, n1.getElement(3));
			n.setElement(0, 6, n1.getElement(6));
			n.setElement(1, 7, n1.getElement(6));
			n.setElement(2, 8, n1.getElement(6));
		} else {
			n.setElement(0, 0, n1.getElement(0));
			n.setElement(1, 1, n1.getElement(0));
			n.setElement(2, 2, n1.getElement(0));
			n.setElement(0, 3, n1.getElement(1));
			n.setElement(1, 4, n1.getElement(1));
			n.setElement(2, 5, n1.getElement(1));
			n.setElement(0, 6, n1.getElement(2));
			n.setElement(1, 7, n1.getElement(2));
			n.setElement(2, 8, n1.getElement(2));
		}
		return n;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
		IMatrix transf = new IMatrix(9, 9);
		transf.setIdentity();
		return transf;
	}

	/** {@inheritDoc} */
	@Override
	public ArrayList<StringPointValues> getDOFLabels(int n) {
		ArrayList<StringPointValues> al = new ArrayList<StringPointValues>();
		StringPointValues spv = new StringPointValues();
		spv.addPointValue("Dz");
		spv.addPointValue("Rx");
		spv.addPointValue("Ry");
		for (int i = 0; i < n; i++) {
			al.add(i, spv);
		}
		return al;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getStiffnessMatrix(IMatrix cN, double[] properties) {
		int numberOfDegreesOfFreedom = this.getDOFLabels(1).get(0).getSize() * cN.getNumRow();
		IMatrix finalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
		finalStiffnessMatrix.setZero();
		IVector centroid = this.getCentroid(cN);

		double x1 = cN.getElement(0, 0) - centroid.getElement(0);
		double x2 = cN.getElement(1, 0) - centroid.getElement(0);
		double x3 = cN.getElement(2, 0) - centroid.getElement(0);

		double y1 = cN.getElement(0, 1) - centroid.getElement(1);
		double y2 = cN.getElement(1, 1) - centroid.getElement(1);
		double y3 = cN.getElement(2, 1) - centroid.getElement(1);

		double t = properties[0];
		double elast = properties[1];
		double v = properties[2];
		
		IMatrix b = this.getB(x1, x2, x3, y1, y2, y3);
		IMatrix t1 = this.getT(x1, x2, x3, y1, y2, y3);
		IMatrix ada = this.getADA(x1, x2, x3, y1, y2, y3, elast, v, t);

		double a = 0.5 * (x2 * y3 + x3 * y1 + x1 * y2 - x2 * y1 - x1 * y3 - x3 * y2);
		double cte = 1 / (64 * Math.pow(a, 6));

		IMatrix bt = new IMatrix(b.getNumRow(), t1.getNumCol());
		bt.setZero();
		bt.mul(b, t1);

		IMatrix k1 = new IMatrix(bt.getNumCol(), ada.getNumCol());
		k1.mulTransposeLeft(bt, ada);

		finalStiffnessMatrix.mul(k1, bt);
		finalStiffnessMatrix.setScale(cte);

		return (this.signal(this.adjustMatrix(finalStiffnessMatrix)));
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getMassMatrix(IMatrix cN, double[] properties) {
		IVector centroid = this.getCentroid(cN);

		double x1 = cN.getElement(0, 0) - centroid.getElement(0);
		double x2 = cN.getElement(1, 0) - centroid.getElement(0);
		double x3 = cN.getElement(2, 0) - centroid.getElement(0);

		double y1 = cN.getElement(0, 1) - centroid.getElement(1);
		double y2 = cN.getElement(1, 1) - centroid.getElement(1);
		double y3 = cN.getElement(2, 1) - centroid.getElement(1);

		double a1 = x3 - x2;
		double a2 = x1 - x3;
		double a3 = x2 - x1;

		double b1 = y2 - y3;
		double b2 = y3 - y1;
		double b3 = y1 - y2;

		double a = 0.5 * (x2 * y3 + x3 * y1 + x1 * y2 - x2 * y1 - x1 * y3 - x3 * y2);

		double t = properties[0];
		double d = properties[3];
		
		double c = d * t * a;

		IMatrix m = new IMatrix(9, 9);
		m.setZero();

		m.setElement(0, 0, 0.096031746031747836018);
		m.setElement(1, 0, 0.010317460317222143774 * a3 - 0.010317460317222143774 * a2);
		m.setElement(1, 1, 0.0015376984127441456636 * a2 * a2 - 0.0018849206346815138204 * a2 * a3 + 0.0015376984127441456636 * a2 * a2);
		m.setElement(2, 0, 0.010317460317222143774 * b3 - 0.010317460317222143774 * b2);
		m.setElement(2, 1, 0.0015376984127441456636 * a2 * b2 - 0.00094246031734075691019 * a2 * b3 - 0.00094246031734075691019 * a3 * b2 + 0.0015376984127441456636 * a3 * b3);
		m.setElement(2, 2, 0.0015376984127441456636 * b2 * b2 - 0.0018849206346815138204 * b2 * b3 + 0.0015376984127441456636 * b3 * b3);
		m.setElement(3, 0, 0.035317460317492676998);
		m.setElement(3, 1, 0.0067460317461161429145 * a3 - 0.0037698412697332625705 * a2);
		m.setElement(3, 2, 0.0067460317461161429145 * b3 - 0.0037698412697332625705 * b2);
		m.setElement(3, 3, 0.096031746031747836018);
		m.setElement(4, 0, 0.0037698412697332625705 * a1 - 0.0067460317461161429145 * a3);
		m.setElement(4, 1, 0.00064484126981733939884 * a2 * a3 + 0.00064484126981733939884 * a1 * a3 - 0.00054563492064545429379 * a1 * a2 - 0.0012400793651308123202 * a3 * a3);
		m.setElement(4, 2, 0.00064484126981733939884 * a1 * b3 + 0.00064484126981733939884 * a3 * b2 - 0.00054563492064545429379 * a1 * b2 - 0.0012400793651308123202 * a3 * b3);
		m.setElement(4, 3, 0.010317460317222143774 * a1 - 0.010317460317222143774 * a3);
		m.setElement(4, 4, 0.0015376984127441456636 * a1 * a1 - 0.0018849206346815138204 * a1 * a3 + 0.0015376984127441456636 * a3 * a3);
		m.setElement(5, 0, 0.0037698412697332625705 * b1 - 0.0067460317461161429145 * b3);
		m.setElement(5, 1, - 0.00054563492064545429379 * a2 * b1 + 0.00064484126981733939884 * a3 * b1 + 0.00064484126981733939884 * a2 * b3 - 0.0012400793651308123202 * a3 * b3);
		m.setElement(5, 2, - 0.0012400793651308123202 * b3 * b3 - 0.00054563492064545429379 * b1 * b2 + 0.00064484126981733939884 * b1 * b3 + 0.00064484126981733939884 * b2 * b3);
		m.setElement(5, 3, 0.010317460317222143774 * b1 - 0.010317460317222143774 * b3);
		m.setElement(5, 4, 0.0015376984127441456636 * a1 * b1 - 0.00094246031734075691019 * a1 * b3 - 0.00094246031734075691019 * a3 * b1 + 0.0015376984127441456636 * a3 * b3);
		m.setElement(5, 5, 0.0015376984127441456636 * b1 * b1 - 0.0018849206346815138204 * b1 * b3 + 0.0015376984127441456636 * b3 * b3);
		m.setElement(6, 0, 0.035317460317492676998);
		m.setElement(6, 1, 0.0037698412697332625705 * a3 - 0.0067460317461161429145 * a2);
		m.setElement(6, 2, - 0.0067460317461161429145 * b2 + 0.0037698412697332625705 * b3);
		m.setElement(6, 3, 0.035317460317492676998);
		m.setElement(6, 4, 0.0067460317461161429145 * a1 - 0.0037698412697332625705 * a3);
		m.setElement(6, 5, 0.0067460317461161429145 * b1 - 0.0037698412697332625705 * b3);
		m.setElement(6, 6, 0.096031746031747836018);
		m.setElement(7, 0, 0.0067460317461161429145 * a2 - 0.0037698412697332625705 * a1);
		m.setElement(7, 1, - 0.0012400793651308123202 * a2 * a2 + 0.00064484126981733939884 * a1 * a2 - 0.00054563492064545429379 * a1 * a3 + 0.00064484126981733939884 * a2 * a3);
		m.setElement(7, 2, - 0.00054563492064545429379 * a1 * b3 + 0.00064484126981733939884 * a1 * b2 - 0.0012400793651308123202 * a2 * b2 + 0.00064484126981733939884 * a2 * b3);
		m.setElement(7, 3, - 0.0067460317461161429145 * a1 + 0.0037698412697332625705 * a2);
		m.setElement(7, 4, - 0.0012400793651308123202 * a1 * a1 + 0.00064484126981733939884 * a1 * a2 - 0.00054563492064545429379 * a2 * a3 + 0.00064484126981733939884 * a1 * a3);
		m.setElement(7, 5, - 0.0012400793651308123202 * a1 * b1 + 0.00064484126981733939884 * b1 * a2 - 0.00054563492064545429379 * a2 * b3 + 0.00064484126981733939884 * a1 * b3);
		m.setElement(7, 6, - 0.010317460317222143774 * a1 + 0.010317460317222143774 * a2);
		m.setElement(7, 7, 0.0015376984127441456636 * a1 * a1 - 0.0018849206346815138204 * a1 * a2 + 0.0015376984127441456636 * a2 * a2);
		m.setElement(8, 0, 0.0067460317461161429145 * b2 - 0.0037698412697332625705 * b1);
		m.setElement(8, 1, - 0.0012400793651308123202 * a2 * b2 + 0.00064484126981733939884 * b1 * a2 - 0.00054563492064545429379 * b1 * a3 + 0.00064484126981733939884 * b2 * a3);
		m.setElement(8, 2, - 0.0012400793651308123202 * b2 * b2 + 0.00064484126981733939884 * b1 * b2 - 0.00054563492064545429379 * b1 * b3 + 0.00064484126981733939884 * b2 * b3);
		m.setElement(8, 3, - 0.0067460317461161429145 * b1 + 0.0037698412697332625705 * b2);
		m.setElement(8, 4, - 0.0012400793651308123202 * a1 * b1 + 0.00064484126981733939884 * a1 * b2 - 0.00054563492064545429379 * b2 * a3 + 0.00064484126981733939884 * b1 * a3);
		m.setElement(8, 5, - 0.0012400793651308123202 * b1 * b1 + 0.00064484126981733939884 * b1 * b2 - 0.00054563492064545429379 * b2 * b3 + 0.00064484126981733939884 * b1 * b3);
		m.setElement(8, 6, - 0.010317460317222143774 * b1 + 0.010317460317222143774 * b2);
		m.setElement(8, 7, 0.0015376984127441456636 * a1 * b1 - 0.00094246031734075691019 * a1 * b2 - 0.00094246031734075691019 * a2 * b1 + 0.0015376984127441456636 * a2 * b2);
		m.setElement(8, 8, 0.0015376984127441456636 * b1 * b1 - 0.0018849206346815138204 * b1 * b2 + 0.0015376984127441456636 * b2 * b2);

		for (int i = 0; i < 9; i++) {
			for (int j = 0; j < 9; j++) {
				m.setElement(i, j, (m.getElement(j, i)));
			}
		}

		m.setScale(c);
		return m;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getDampingMatrix(IMatrix cN, double[] properties) {
		IVector centroid = this.getCentroid(cN);

		double x1 = cN.getElement(0, 0) - centroid.getElement(0);
		double x2 = cN.getElement(1, 0) - centroid.getElement(0);
		double x3 = cN.getElement(2, 0) - centroid.getElement(0);

		double y1 = cN.getElement(0, 1) - centroid.getElement(1);
		double y2 = cN.getElement(1, 1) - centroid.getElement(1);
		double y3 = cN.getElement(2, 1) - centroid.getElement(1);

		double a1 = x3 - x2;
		double a2 = x1 - x3;
		double a3 = x2 - x1;

		double b1 = y2 - y3;
		double b2 = y3 - y1;
		double b3 = y1 - y2;

		double a = 0.5 * (x2 * y3 + x3 * y1 + x1 * y2 - x2 * y1 - x1 * y3 - x3 * y2);

		double t = properties[0];
		double d = properties[4];
		
		double c = d * t * a;

		IMatrix m = new IMatrix(9, 9);
		m.setZero();

		m.setElement(0, 0, 0.096031746031747836018);
		m.setElement(1, 0, 0.010317460317222143774 * a3 - 0.010317460317222143774 * a2);
		m.setElement(1, 1, 0.0015376984127441456636 * a2 * a2 - 0.0018849206346815138204 * a2 * a3 + 0.0015376984127441456636 * a2 * a2);
		m.setElement(2, 0, 0.010317460317222143774 * b3 - 0.010317460317222143774 * b2);
		m.setElement(2, 1, 0.0015376984127441456636 * a2 * b2 - 0.00094246031734075691019 * a2 * b3 - 0.00094246031734075691019 * a3 * b2 + 0.0015376984127441456636 * a3 * b3);
		m.setElement(2, 2, 0.0015376984127441456636 * b2 * b2 - 0.0018849206346815138204 * b2 * b3 + 0.0015376984127441456636 * b3 * b3);
		m.setElement(3, 0, 0.035317460317492676998);
		m.setElement(3, 1, 0.0067460317461161429145 * a3 - 0.0037698412697332625705 * a2);
		m.setElement(3, 2, 0.0067460317461161429145 * b3 - 0.0037698412697332625705 * b2);
		m.setElement(3, 3, 0.096031746031747836018);
		m.setElement(4, 0, 0.0037698412697332625705 * a1 - 0.0067460317461161429145 * a3);
		m.setElement(4, 1, 0.00064484126981733939884 * a2 * a3 + 0.00064484126981733939884 * a1 * a3 - 0.00054563492064545429379 * a1 * a2 - 0.0012400793651308123202 * a3 * a3);
		m.setElement(4, 2, 0.00064484126981733939884 * a1 * b3 + 0.00064484126981733939884 * a3 * b2 - 0.00054563492064545429379 * a1 * b2 - 0.0012400793651308123202 * a3 * b3);
		m.setElement(4, 3, 0.010317460317222143774 * a1 - 0.010317460317222143774 * a3);
		m.setElement(4, 4, 0.0015376984127441456636 * a1 * a1 - 0.0018849206346815138204 * a1 * a3 + 0.0015376984127441456636 * a3 * a3);
		m.setElement(5, 0, 0.0037698412697332625705 * b1 - 0.0067460317461161429145 * b3);
		m.setElement(5, 1, - 0.00054563492064545429379 * a2 * b1 + 0.00064484126981733939884 * a3 * b1 + 0.00064484126981733939884 * a2 * b3 - 0.0012400793651308123202 * a3 * b3);
		m.setElement(5, 2, - 0.0012400793651308123202 * b3 * b3 - 0.00054563492064545429379 * b1 * b2 + 0.00064484126981733939884 * b1 * b3 + 0.00064484126981733939884 * b2 * b3);
		m.setElement(5, 3, 0.010317460317222143774 * b1 - 0.010317460317222143774 * b3);
		m.setElement(5, 4, 0.0015376984127441456636 * a1 * b1 - 0.00094246031734075691019 * a1 * b3 - 0.00094246031734075691019 * a3 * b1 + 0.0015376984127441456636 * a3 * b3);
		m.setElement(5, 5, 0.0015376984127441456636 * b1 * b1 - 0.0018849206346815138204 * b1 * b3 + 0.0015376984127441456636 * b3 * b3);
		m.setElement(6, 0, 0.035317460317492676998);
		m.setElement(6, 1, 0.0037698412697332625705 * a3 - 0.0067460317461161429145 * a2);
		m.setElement(6, 2, - 0.0067460317461161429145 * b2 + 0.0037698412697332625705 * b3);
		m.setElement(6, 3, 0.035317460317492676998);
		m.setElement(6, 4, 0.0067460317461161429145 * a1 - 0.0037698412697332625705 * a3);
		m.setElement(6, 5, 0.0067460317461161429145 * b1 - 0.0037698412697332625705 * b3);
		m.setElement(6, 6, 0.096031746031747836018);
		m.setElement(7, 0, 0.0067460317461161429145 * a2 - 0.0037698412697332625705 * a1);
		m.setElement(7, 1, - 0.0012400793651308123202 * a2 * a2 + 0.00064484126981733939884 * a1 * a2 - 0.00054563492064545429379 * a1 * a3 + 0.00064484126981733939884 * a2 * a3);
		m.setElement(7, 2, - 0.00054563492064545429379 * a1 * b3 + 0.00064484126981733939884 * a1 * b2 - 0.0012400793651308123202 * a2 * b2 + 0.00064484126981733939884 * a2 * b3);
		m.setElement(7, 3, - 0.0067460317461161429145 * a1 + 0.0037698412697332625705 * a2);
		m.setElement(7, 4, - 0.0012400793651308123202 * a1 * a1 + 0.00064484126981733939884 * a1 * a2 - 0.00054563492064545429379 * a2 * a3 + 0.00064484126981733939884 * a1 * a3);
		m.setElement(7, 5, - 0.0012400793651308123202 * a1 * b1 + 0.00064484126981733939884 * b1 * a2 - 0.00054563492064545429379 * a2 * b3 + 0.00064484126981733939884 * a1 * b3);
		m.setElement(7, 6, - 0.010317460317222143774 * a1 + 0.010317460317222143774 * a2);
		m.setElement(7, 7, 0.0015376984127441456636 * a1 * a1 - 0.0018849206346815138204 * a1 * a2 + 0.0015376984127441456636 * a2 * a2);
		m.setElement(8, 0, 0.0067460317461161429145 * b2 - 0.0037698412697332625705 * b1);
		m.setElement(8, 1, - 0.0012400793651308123202 * a2 * b2 + 0.00064484126981733939884 * b1 * a2 - 0.00054563492064545429379 * b1 * a3 + 0.00064484126981733939884 * b2 * a3);
		m.setElement(8, 2, - 0.0012400793651308123202 * b2 * b2 + 0.00064484126981733939884 * b1 * b2 - 0.00054563492064545429379 * b1 * b3 + 0.00064484126981733939884 * b2 * b3);
		m.setElement(8, 3, - 0.0067460317461161429145 * b1 + 0.0037698412697332625705 * b2);
		m.setElement(8, 4, - 0.0012400793651308123202 * a1 * b1 + 0.00064484126981733939884 * a1 * b2 - 0.00054563492064545429379 * b2 * a3 + 0.00064484126981733939884 * b1 * a3);
		m.setElement(8, 5, - 0.0012400793651308123202 * b1 * b1 + 0.00064484126981733939884 * b1 * b2 - 0.00054563492064545429379 * b2 * b3 + 0.00064484126981733939884 * b1 * b3);
		m.setElement(8, 6, - 0.010317460317222143774 * b1 + 0.010317460317222143774 * b2);
		m.setElement(8, 7, 0.0015376984127441456636 * a1 * b1 - 0.00094246031734075691019 * a1 * b2 - 0.00094246031734075691019 * a2 * b1 + 0.0015376984127441456636 * a2 * b2);
		m.setElement(8, 8, 0.0015376984127441456636 * b1 * b1 - 0.0018849206346815138204 * b1 * b2 + 0.0015376984127441456636 * b2 * b2);

		for (int i = 0; i < 9; i++) {
			for (int j = 0; j < 9; j++) {
				m.setElement(i, j, (m.getElement(j, i)));
			}
		}

		m.setScale(c);
		return m;
	}

	/**
	 * Mounts the geometric properties matrix.
	 * @param x1 nodal coordinate of the corner 1 in direction x in cartesian system.
	 * @param x2 nodal coordinate of the corner 2 in direction x in cartesian system.
	 * @param x3 nodal coordinate of the corner 3 in direction x in cartesian system.
	 * @param y1 nodal coordinate of the corner 1 in direction y in cartesian system.
	 * @param y2 nodal coordinate of the corner 2 in direction y in cartesian system.
	 * @param y3 nodal coordinate of the corner 3 in direction y in cartesian system.
	 * @return B matrix.
	 */
	private IMatrix getB(double x1, double x2, double x3, double y1, double y2, double y3) {
		double b1 = y2 - y3;
		double b2 = y3 - y1;
		double b3 = y1 - y2;
		double c1 = x3 - x2;
		double c2 = x1 - x3;
		double c3 = x2 - x1;

		double a1 = 0.5 * (x2 * y3 + x3 * y1 + x1 * y2 - x2 * y1 - x1 * y3 - x3 * y2);
		double a = a1 / 1.5;

		double x11 = b1 * b1 * a + 2 * a * b1 * b2;
		double x21 = 2 * b1 * c1 * a + 2 * b2 * c1 * a + 2 * b1 * c2 * a;
		double x31 = c1 * c1 * a + 2 * a * c1 * c2;
		double x41 = b1 * b1 * b2;
		double x51 = 2 * b1 * c1 * b2 + b1 * b1 * c2;
		double x61 = c1 * c1 * b2 + 2 * b1 * c1 * c2;
		double x71 = c1 * c1 * c2;

		double x12 = b2 * b2 * a + 2 * a * b2 * b3;
		double x22 = 2 * b2 * c2 * a + 2 * b3 * c2 * a + 2 * b2 * c3 * a;
		double x32 = c2 * c2 * a + 2 * a * c2 * c3;
		double x42 = b2 * b2 * b3;
		double x52 = 2 * b2 * c2 * b3 + b2 * b2 * c3;
		double x62 = c2 * c2 * b3 + 2 * b2 * c2 * c3;
		double x72 = c2 * c2 * c3;

		double x13 = b3 * b3 * a + 2 * a * b3 * b1;
		double x23 = 2 * b3 * c3 * a + 2 * b1 * c3 * a + 2 * b3 * c1 * a;
		double x33 = c3 * c3 * a + 2 * a * c3 * c1;
		double x43 = b3 * b3 * b1;
		double x53 = 2 * b3 * c3 * b1 + b3 * b3 * c1;
		double x63 = c3 * c3 * b1 + 2 * b3 * c3 * c1;
		double x73 = c3 * c3 * c1;

		double y11 = b1 * b1 * a + 2 * a * b1 * b3;
		double y21 = 2 * b1 * c1 * a + 2 * b3 * c1 * a + 2 * b1 * c3 * a;
		double y31 = c1 * c1 * a + 2 * a * c1 * c3;
		double y41 = b1 * b1 * b3;
		double y51 = 2 * b1 * c1 * b3 + b1 * b1 * c3;
		double y61 = c1 * c1 * b3 + 2 * b1 * c1 * c3;
		double y71 = c1 * c1 * c3;

		double y12 = b2 * b2 * a + 2 * a * b2 * b1;
		double y22 = 2 * b2 * c2 * a + 2 * b1 * c2 * a + 2 * b2 * c1 * a;
		double y32 = c2 * c2 * a + 2 * a * c2 * c1;
		double y42 = b2 * b2 * b1;
		double y52 = 2 * b2 * c2 * b1 + b2 * b2 * c1;
		double y62 = c2 * c2 * b1 + 2 * b2 * c2 * c1;
		double y72 = c2 * c2 * c1;

		double y13 = b3 * b3 * a + 2 * a * b3 * b2;
		double y23 = 2 * b3 * c3 * a + 2 * b2 * c3 * a + 2 * b3 * c2 * a;
		double y33 = c3 * c3 * a + 2 * a * c3 * c2;
		double y43 = b3 * b3 * b2;
		double y53 = 2 * b3 * c3 * b2 + b3 * b3 * c2;
		double y63 = c3 * c3 * b2 + 2 * b3 * c3 * c2;
		double y73 = c3 * c3 * c2;

		double e1 = a * (b1 * b2 + b2 * b3 + b3 * b1);
		double e2 = a * ((c1 * b2 + b1 * c2) + (c2 * b3 + b2 * c3) + (c3 * b1 + b3 * c1));
		double e3 = a * (c1 * c2 + c2 * c3 + c3 * c1);
		double e4 = b1 * b2 * b3;
		double e5 = c1 * b2 * b3 + c2 * b3 * b1 + c3 * b1 * b2;
		double e6 = c1 * c2 * b3 + c2 * c3 * b1 + c3 * c1 * b2;
		double e7 = c1 * c2 * c3;

		double f1 = 0.5 * (b3 - b2);
		double g1 = 0.5 * (c3 - c2);

		double f2 = 0.5 * (b1 - b3);
		double g2 = 0.5 * (c1 - c3);

		double f3 = 0.5 * (b2 - b1);
		double g3 = 0.5 * (c2 - c1);

		double bx11 = x11 * b3 - y11 * b2 + e1 * f1;
		double bx21 = x21 * b3 - y21 * b2 + e2 * f1;
		double bx31 = x31 * b3 - y31 * b2 + e3 * f1;
		double bx41 = x41 * b3 - y41 * b2 + e4 * f1;
		double bx51 = x51 * b3 - y51 * b2 + e5 * f1;
		double bx61 = x61 * b3 - y61 * b2 + e6 * f1;
		double bx71 = x71 * b3 - y71 * b2 + e7 * f1;

		double bx12 = x12 * b1 - y12 * b3 + e1 * f2;
		double bx22 = x22 * b1 - y22 * b3 + e2 * f2;
		double bx32 = x32 * b1 - y32 * b3 + e3 * f2;
		double bx42 = x42 * b1 - y42 * b3 + e4 * f2;
		double bx52 = x52 * b1 - y52 * b3 + e5 * f2;
		double bx62 = x62 * b1 - y62 * b3 + e6 * f2;
		double bx72 = x72 * b1 - y72 * b3 + e7 * f2;

		double bx13 = x13 * b2 - y13 * b1 + e1 * f3;
		double bx23 = x23 * b2 - y23 * b1 + e2 * f3;
		double bx33 = x33 * b2 - y33 * b1 + e3 * f3;
		double bx43 = x43 * b2 - y43 * b1 + e4 * f3;
		double bx53 = x53 * b2 - y53 * b1 + e5 * f3;
		double bx63 = x63 * b2 - y63 * b1 + e6 * f3;
		double bx73 = x73 * b2 - y73 * b1 + e7 * f3;

		double by11 = x11 * c3 - y11 * c2 + e1 * g1;
		double by21 = x21 * c3 - y21 * c2 + e2 * g1;
		double by31 = x31 * c3 - y31 * c2 + e3 * g1;
		double by41 = x41 * c3 - y41 * c2 + e4 * g1;
		double by51 = x51 * c3 - y51 * c2 + e5 * g1;
		double by61 = x61 * c3 - y61 * c2 + e6 * g1;
		double by71 = x71 * c3 - y71 * c2 + e7 * g1;

		double by12 = x12 * c1 - y12 * c3 + e1 * g2;
		double by22 = x22 * c1 - y22 * c3 + e2 * g2;
		double by32 = x32 * c1 - y32 * c3 + e3 * g2;
		double by42 = x42 * c1 - y42 * c3 + e4 * g2;
		double by52 = x52 * c1 - y52 * c3 + e5 * g2;
		double by62 = x62 * c1 - y62 * c3 + e6 * g2;
		double by72 = x72 * c1 - y72 * c3 + e7 * g2;

		double by13 = x13 * c2 - y13 * c1 + e1 * g3;
		double by23 = x23 * c2 - y23 * c1 + e2 * g3;
		double by33 = x33 * c2 - y33 * c1 + e3 * g3;
		double by43 = x43 * c2 - y43 * c1 + e4 * g3;
		double by53 = x53 * c2 - y53 * c1 + e5 * g3;
		double by63 = x63 * c2 - y63 * c1 + e6 * g3;
		double by73 = x73 * c2 - y73 * c1 + e7 * g3;

		IMatrix b = new IMatrix(7, 6);
		b.setZero();

		b.setElement(0, 0, bx11);
		b.setElement(0, 1, by11);
		b.setElement(0, 2, bx12);
		b.setElement(0, 3, by12);
		b.setElement(0, 4, bx13);
		b.setElement(0, 5, by13);
		b.setElement(1, 0, bx21);
		b.setElement(1, 1, by21);
		b.setElement(1, 2, bx22);
		b.setElement(1, 3, by22);
		b.setElement(1, 4, bx23);
		b.setElement(1, 5, by23);
		b.setElement(2, 0, bx31);
		b.setElement(2, 1, by31);
		b.setElement(2, 2, bx32);
		b.setElement(2, 3, by32);
		b.setElement(2, 4, bx33);
		b.setElement(2, 5, by33);
		b.setElement(3, 0, bx41);
		b.setElement(3, 1, by41);
		b.setElement(3, 2, bx42);
		b.setElement(3, 3, by42);
		b.setElement(3, 4, bx43);
		b.setElement(3, 5, by43);
		b.setElement(4, 0, bx51);
		b.setElement(4, 1, by51);
		b.setElement(4, 2, bx52);
		b.setElement(4, 3, by52);
		b.setElement(4, 4, bx53);
		b.setElement(4, 5, by53);
		b.setElement(5, 0, bx61);
		b.setElement(5, 1, by61);
		b.setElement(5, 2, bx62);
		b.setElement(5, 3, by62);
		b.setElement(5, 4, bx63);
		b.setElement(5, 5, by63);
		b.setElement(6, 0, bx71);
		b.setElement(6, 1, by71);
		b.setElement(6, 2, bx72);
		b.setElement(6, 3, by72);
		b.setElement(6, 4, bx73);
		b.setElement(6, 5, by73);

		return b;
	}

	/**
	 * Mounts the transformation matrix.
	 * @param x1 nodal coordinate of the corner 1 in direction x in cartesian system.
	 * @param x2 nodal coordinate of the corner 2 in direction x in cartesian system.
	 * @param x3 nodal coordinate of the corner 3 in direction x in cartesian system.
	 * @param y1 nodal coordinate of the corner 1 in direction y in cartesian system.
	 * @param y2 nodal coordinate of the corner 2 in direction y in cartesian system.
	 * @param y3 nodal coordinate of the corner 3 in direction y in cartesian system.
	 * @return T matrix.
	 */
	private IMatrix getT(double x1, double x2, double x3, double y1, double y2, double y3) {
		double b1 = y2 - y3;
		double b2 = y3 - y1;
		double b3 = y1 - y2;
		double c1 = x3 - x2;
		double c2 = x1 - x3;
		double c3 = x2 - x1;

		double a = 0.5 * (x2 * y3 + x3 * y1 + x1 * y2 - x2 * y1 - x1 * y3 - x3 * y2);

		IMatrix t = new IMatrix(6, 9);
		t.setZero();

		t.setElement(0, 0, (c1 / (2 * a)));
		t.setElement(0, 1, 1);
		t.setElement(0, 3, (c2 / (2 * a)));
		t.setElement(0, 6, (c3 / (2 * a)));
		t.setElement(1, 0, (-b1 / (2 * a)));
		t.setElement(1, 2, 1);
		t.setElement(1, 3, (-b2 / (2 * a)));
		t.setElement(1, 6, (-b3 / (2 * a)));

		t.setElement(2, 0, (c1 / (2 * a)));
		t.setElement(2, 3, (c2 / (2 * a)));
		t.setElement(2, 4, 1);
		t.setElement(2, 6, (c3 / (2 * a)));
		t.setElement(3, 0, (-b1 / (2 * a)));
		t.setElement(3, 3, (-b2 / (2 * a)));
		t.setElement(3, 5, 1);
		t.setElement(3, 6, (-b3 / (2 * a)));

		t.setElement(4, 0, (c1 / (2 * a)));
		t.setElement(4, 3, (c2 / (2 * a)));
		t.setElement(4, 6, (c3 / (2 * a)));
		t.setElement(4, 7, 1);
		t.setElement(5, 0, (-b1 / (2 * a)));
		t.setElement(5, 3, (-b2 / (2 * a)));
		t.setElement(5, 6, (-b3 / (2 * a)));
		t.setElement(5, 8, 1);

		return t;
	}

	/**
	 * Mounts the material properties matrix.
	 * @param x1 nodal coordinate of the corner 1 in direction x in cartesian system.
	 * @param x2 nodal coordinate of the corner 2 in direction x in cartesian system.
	 * @param x3 nodal coordinate of the corner 3 in direction x in cartesian system.
	 * @param y1 nodal coordinate of the corner 1 in direction y in cartesian system.
	 * @param y2 nodal coordinate of the corner 2 in direction y in cartesian system.
	 * @param y3 nodal coordinate of the corner 3 in direction y in cartesian system.
	 * @param e young's modulus.
	 * @param v Poisson's ratio.
	 * @param t thickness of the plate.
	 * @return B matrix.
	 */
	private IMatrix getADA(double x1, double x2, double x3, double y1, double y2, double y3, double e, double v, double t) {
		IMatrix ada = new IMatrix(7, 7);
		ada.setZero();

		double a = 0.5 * (x2 * y3 + x3 * y1 + x1 * y2 - x2 * y1 - x1 * y3 - x3 * y2);
		double d0 = (e * t * t * t) / (12 * (1 - v * v));
		double d1 = v * d0;
		double dxy = d0 * (1 - v) / 2;
		double i1 = a * (x1 * x1 + x2 * x2 + x3 * x3) / 12;
		double i2 = a * (y1 * y1 + y2 * y2 + y3 * y3) / 12;
		double i3 = a * (x1 * y1 + x2 * y2 + x3 * y3) / 12;

		ada.setElement(0, 0, 4 * d0 * a);
		ada.setElement(1, 0, 0);
		ada.setElement(2, 0, 4 * d1 * a);
		ada.setElement(3, 0, 0);
		ada.setElement(4, 0, 0);
		ada.setElement(5, 0, 0);
		ada.setElement(6, 0, 0);

		ada.setElement(0, 1, 0);
		ada.setElement(1, 1, 4 * dxy * a);
		ada.setElement(2, 1, 0);
		ada.setElement(3, 1, 0);
		ada.setElement(4, 1, 0);
		ada.setElement(5, 1, 0);
		ada.setElement(6, 1, 0);

		ada.setElement(0, 2, 4 * d1 * a);
		ada.setElement(1, 2, 0);
		ada.setElement(2, 2, 4 * d0 * a);
		ada.setElement(3, 2, 0);
		ada.setElement(4, 2, 0);
		ada.setElement(5, 2, 0);
		ada.setElement(6, 2, 0);

		ada.setElement(0, 3, 0);
		ada.setElement(1, 3, 0);
		ada.setElement(2, 3, 0);
		ada.setElement(3, 3, 36 * d0 * i1);
		ada.setElement(4, 3, 12 * d0 * i3);
		ada.setElement(5, 3, 12 * d1 * i1);
		ada.setElement(6, 3, 36 * d1 * i3);

		ada.setElement(0, 4, 0);
		ada.setElement(1, 4, 0);
		ada.setElement(2, 4, 0);
		ada.setElement(3, 4, 12 * d0 * i3);
		ada.setElement(4, 4, (4 * d0 * i2 + 16 * dxy * i1));
		ada.setElement(5, 4, (4 * d1 + 16 * dxy) * i3);
		ada.setElement(6, 4, 12 * d1 * i2);

		ada.setElement(0, 5, 0);
		ada.setElement(1, 5, 0);
		ada.setElement(2, 5, 0);
		ada.setElement(3, 5, 12 * d1 * i1);
		ada.setElement(4, 5, (4 * d1 + 16 * dxy) * i3);
		ada.setElement(5, 5, (4 * d0 * i1 + 16 * dxy * i2));
		ada.setElement(6, 5, 12 * d0 * i3);

		ada.setElement(0, 6, 0);
		ada.setElement(1, 6, 0);
		ada.setElement(2, 6, 0);
		ada.setElement(3, 6, 36 * d1 * i3);
		ada.setElement(4, 6, 12 * d1 * i2);
		ada.setElement(5, 6, 12 * d0 * i3);
		ada.setElement(6, 6, 36 * d0 * i2);

		return ada;
	}

	/**
	 * Correct the stiffness matrix for INSANE standard (dz, Rx, Ry).
	 * @param k stiffness matrix.
	 * @return k2 correct stiffness matrix.
	 */
	private IMatrix adjustMatrix(IMatrix k) {
		IMatrix k1 = new IMatrix(9, 9);
		k1.setZero();

		IVector c1 = new IVector(9);
		IVector c2 = new IVector(9);
		IVector c3 = new IVector(9);
		IVector c4 = new IVector(9);
		IVector c5 = new IVector(9);
		IVector c6 = new IVector(9);
		IVector c7 = new IVector(9);
		IVector c8 = new IVector(9);
		IVector c9 = new IVector(9);

		IMatrix k2 = new IMatrix(9, 9);
		k2.setZero();

		IVector l1 = new IVector(9);
		IVector l2 = new IVector(9);
		IVector l3 = new IVector(9);
		IVector l4 = new IVector(9);
		IVector l5 = new IVector(9);
		IVector l6 = new IVector(9);
		IVector l7 = new IVector(9);
		IVector l8 = new IVector(9);
		IVector l9 = new IVector(9);

		for (int i = 0; i < 9; i++) {
			c1.setElement(i, k.getElement(i, 0));
			c2.setElement(i, k.getElement(i, 1));
			c3.setElement(i, k.getElement(i, 2));
			c4.setElement(i, k.getElement(i, 3));
			c5.setElement(i, k.getElement(i, 4));
			c6.setElement(i, k.getElement(i, 5));
			c7.setElement(i, k.getElement(i, 6));
			c8.setElement(i, k.getElement(i, 7));
			c9.setElement(i, k.getElement(i, 8));
		}

		for (int i = 0; i < 9; i++) {
			k1.setElement(i, 0, c1.getElement(i));
			k1.setElement(i, 1, c3.getElement(i));
			k1.setElement(i, 2, c2.getElement(i));
			k1.setElement(i, 3, c4.getElement(i));
			k1.setElement(i, 4, c6.getElement(i));
			k1.setElement(i, 5, c5.getElement(i));
			k1.setElement(i, 6, c7.getElement(i));
			k1.setElement(i, 7, c9.getElement(i));
			k1.setElement(i, 8, c8.getElement(i));
		}

		for (int i = 0; i < 9; i++) {
			l1.setElement(i, k1.getElement(0, i));
			l2.setElement(i, k1.getElement(1, i));
			l3.setElement(i, k1.getElement(2, i));
			l4.setElement(i, k1.getElement(3, i));
			l5.setElement(i, k1.getElement(4, i));
			l6.setElement(i, k1.getElement(5, i));
			l7.setElement(i, k1.getElement(6, i));
			l8.setElement(i, k1.getElement(7, i));
			l9.setElement(i, k1.getElement(8, i));
		}

		for (int i = 0; i < 9; i++) {
			k2.setElement(0, i, l1.getElement(i));
			k2.setElement(1, i, l3.getElement(i));
			k2.setElement(2, i, l2.getElement(i));
			k2.setElement(3, i, l4.getElement(i));
			k2.setElement(4, i, l6.getElement(i));
			k2.setElement(5, i, l5.getElement(i));
			k2.setElement(6, i, l7.getElement(i));
			k2.setElement(7, i, l9.getElement(i));
			k2.setElement(8, i, l8.getElement(i));
		}

		return k2;
	}

	/**
	 * 
	 * @param k k
	 * @return signal
	 */
	private IMatrix signal(IMatrix k) {
		IMatrix k1 = new IMatrix(9, 9);
		k1.setZero();
		IMatrix l = new IMatrix(9, 9);
		l.setIdentity();
		l.setElement(2, 2, -1);
		l.setElement(5, 5, -1);
		l.setElement(8, 8, -1);

		IMatrix aux = new IMatrix(9, 9);
		aux.setZero();
		aux.mulTransposeLeft(k, l);
		k1.mulTransposeLeft(aux, l);

		return k1;
	}
	
}
