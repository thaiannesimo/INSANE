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
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/**
 * A class representing a Line Contact analysis model with 3 DFO.
 * 
 * @author Saulo Silvestre, Roque Pitangueira, Samuel Penna
 * @since August 2012
 */

public class PlaneContact_Plane extends ContactAnalysisModel {

	private static final long serialVersionUID = 1L;

	/** {@inheritDoc}*/
	public int getNdf() {
		return 2;
	}

	/** {@inheritDoc}*/
	public int getNumberOfDOF(int n) {
		return n * this.getNdf();
	}

	/** {@inheritDoc}*/
	public String getLabel() {
		return "PlaneContact_Plane";
	}

	/** {@inheritDoc}*/
	public StringPointValues getDOFLabels() {
		StringPointValues spv = new StringPointValues();
		spv.addPointValue("Dx");
		spv.addPointValue("Dy");
		return spv;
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

	/** {@inheritDoc}*/
	public boolean containsDOFlabel(String d) {
		boolean b = false;
		if (d.trim().equals("Dx") || d.trim().equals("Dy")){
		b = true;
		}
		return b;
	}

	/** {@inheritDoc}*/
	public int getDOFindex(String s) {
		if (s.trim().equals("Dx")) {
			return 0;
		} else if (s.trim().equals("Dy")) {
			return 1;
		} else {
			return -1;
		}
	}

	/** {@inheritDoc}*/
	public int getDominion() {
		return 2;
	}


	/** {@inheritDoc}*/
	public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
		
		
		IMatrix prov= new IMatrix((int)(2*cN.getNumRow()),(int)(2*cN.getNumRow()));
		
		prov.identityMinus();
		int i = 0;
		int j = 1;
		int m = (int) (cN.getNumRow()*0.5 - 1);
		double xi = cN.getElement(i, 0);
		double yi = cN.getElement(i, 1);
		double zi = cN.getElement(i, 2);
		double xj = cN.getElement(j, 0);
		double yj = cN.getElement(j, 1);
		double zj = cN.getElement(j, 2);
		double xm = cN.getElement(m, 0);
		double ym = cN.getElement(m, 1);
		double zm = cN.getElement(m, 2);

		// Calculates the direction cosines of the z local axis
		double xim = xm - xi;
		double yim = ym - yi;
		double zim = zm - zi;
		double xij = xj - xi;
		double yij = yj - yi;
		double zij = zj - zi;
		double lzx = yij * zim - zij * yim;
		double lzy = xim * zij - zim * xij;
		double lzz = xij * yim - yij * xim;
		double dz = Math.sqrt(lzx * lzx + lzy * lzy + lzz * lzz);
		lzx = lzx / dz;
		lzy = lzy / dz;
		lzz = lzz / dz;
		
		double lxx = 0.0;
		double lxy = 0.0;
		double lxz = 0.0;
		double lyx = 0.0;
		double lyy = 0.0;
		double lyz = 0.0;
		
		
		// Calculates the direction cosines of the x local axis 
		if (lzx == 0.0 && lzy == 0) {
			lxx = 1.0;
			lxy = 0.0;
			lxz = 0.0;
		} else {
			lxx = -1.0 / Math.sqrt(1.0 + (lzx / lzy) * (lzx / lzy));
			lxy = 1.0 / Math.sqrt(1.0 + (lzy / lzx) * (lzy / lzx));
			lxz = 0.0;
		}
		
		// Calculates the direction cosines of the y local axis
		if (lzx == 0.0 && lzy == 0) {
			lyx = 0.0;
			lyy = 1.0;
			lyz = 0.0;
		} else {
			lyx = -lxy * lzz;
			lyy = lzz * lxx;
			lyz = lzx * lxy - lzy * lxx;
			double dy = Math.sqrt(lyx * lyx + lyy * lyy + lyz * lyz);
			lyx = lyx / dy;
			lyy = lyy / dy;
			lyz = lyz / dy;
		}
		

		
		IMatrix l = new IMatrix(5, 6);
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

		int nNos = (int) (cN.getNumRow()*0.5);
		IMatrix transf = new IMatrix(nNos * 5, nNos * 6);
		// Inserting the l matrix at the node positions
		for (int k = 0; k < nNos; k++) {
			l.copySubMatrix(0, 0, 5, 6, 5 * k, 6 * k, transf);
		}
		
		return prov;
	
	}

	/** {@inheritDoc}*/
	public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2,
			IVector n, IMatrix c) {


		IMatrix matrixN = getStateVariablesOperator(d, n, c);

		IMatrix a = new IMatrix(2, 4);
		a.setZero();
		a.setElement(0, 0, -1);
		a.setElement(0, 2, 1);

		a.setElement(1, 1, -1);
		a.setElement(1, 3, 1);
		
		IMatrix b = new IMatrix(2, this.getNumberOfDOF(c.getNumRow()));
		b.setZero();
		b.mul(a, matrixN);
		
		return b;
		
	}

	/** {@inheritDoc}*/
	public double getJacobianTransformation(IMatrix dl, IMatrix cN) {
		
		IMatrix jacobian = new IMatrix(2, 2);
		jacobian.mul(dl, cN);
		double detJ = jacobian.determinantLU();
		return detJ;
	}

	/** {@inheritDoc}*/
	public double getIntegrationFactor(IVector n, IMatrix cN,
			GeometricProperties gps) {
		return 1.0;
	}

	/** {@inheritDoc} */
	public String[] getDualInternalVariablesLabels() {
		String[] dLabels = { "SIGMAxx", "SIGMAyy" };
		return dLabels;
	}

	/** {@inheritDoc} */
		public String[] getInternalVariablesLabels() {
		String[] dLabels = { "EPSILONxx", "EPSILONyy"};
		return dLabels;
	}

	/** {@inheritDoc} */
	public int getNumberOfInternalVariables() {
		return 2;
	}

	/** {@inheritDoc} */
	public int getNumberOfDualInternalVariables() {
		return 2;
	}
	
	/** {@inheritDoc} */
	public IMatrix getTransformationMatrix(IMatrix angle) {
	return null;
	}
	
	/** {@inheritDoc} */
	public IMatrix getStateVariablesOperator(IMatrix d, IVector n, IMatrix c) {
		
		IMatrix matrixN = new IMatrix(4, this.getNumberOfDOF(n.getSize()));
		matrixN.setZero();

		IMatrix l = new IMatrix(2, n.getSize());
		l.setZero();
		for (int i = 0; i < l.getNumRow(); i++) {
			int inter2 = 0;
			int inter = i;
			for (int j = inter; j < (int) (l.getNumCol()); j = j + 2) {
				l.setElement(i, j, n.getElement(inter2));
				inter2++;
			}
		}

		matrixN.add(l, 0, 0);
		matrixN.add(l, 2, (int) (this.getNumberOfDOF(n.getSize()) * 0.5));

		return matrixN;

	}
	
	/** {@inheritDoc} */
	public IMatrix getGeometricOperator(IVector n1) {
		
		IMatrix geoOp = new IMatrix(3, 3 * n1.getSize());
		for (int i = 0; i < (n1.getSize()); i++) {
			for (int j = 0; j < 3; j++) {
				geoOp.setElement(j, (3 * i) + j, n1.getElement(i));
			}
		}
		geoOp.scale(0.5);
		return geoOp;
	};
}

