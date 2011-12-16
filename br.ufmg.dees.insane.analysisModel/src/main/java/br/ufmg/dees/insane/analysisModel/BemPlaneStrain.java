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

import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/**
 * A class representing an two-dimensional Plane Strain analysis model for line elements.
 * Temporary.
 * @author Filipe Emanuel
 * @since August 2011
 */
public class BemPlaneStrain extends BemPlaneAnalysisModel {

	private static final long serialVersionUID = 1L;

	/** {@inheritDoc}*/
	@Override
	public String getLabel() {
		return "BemPlaneStrain";
	}
	
	/** {@inheritDoc}*/
	@Override
	public StringPointValues getDOFLabels() {
		StringPointValues spv = new StringPointValues();
	    spv.addPointValue("Dx");
	    spv.addPointValue("Dy");

		return spv;
	}
	
	/** {@inheritDoc} */
	@Override
	public boolean containsDOFlabel(String s) {
		boolean b = false;
		if (s.trim().equals("Dx") 
				|| s.trim().equals("Dy")) {
			b = true;
		}
		return b;
	}
	
	/** {@inheritDoc} */
	@Override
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

	/** {@inheritDoc} */
	@Override
	public String[] getInternalVariablesLabels() {
		//EPSILONxx, EPSILONyy, GAMMAxy
		String[] dLabels = {"\u03b5xx", "\u03b5yy", "\u03b3xy"};
		return dLabels;
	}

	/** {@inheritDoc} */
	@Override
	public String[] getDualInternalVariablesLabels() {
		//SIGMAxx, SIGMAyy, TAUxy
		String[] dLabels = {"\u03c3xx", "\u03c3yy", "\u03c4xy"};
		return dLabels;
	}
	
	/** {@inheritDoc}*/
	@Override
	public IMatrix getDisplacementGradientMatrixAklr(IVector vNormal, HashMap<String, Double> matValues) {
		
		double n1 = vNormal.getElement(0);
		double n2 = vNormal.getElement(1);
		double n1n1 = Math.pow(n1, 2);
		double n2n2 = Math.pow(n2, 2);
		
		double dE = matValues.get("ELASTICITY");
		double dNu = matValues.get("POISSON");
		double dG = dE / (2.0 * (1.0 + dNu));	// shear modulus
		
		double c1 = 2 * dG * (dNu - 1) * Math.pow(n1n1 + n2n2, 2);
		
		IMatrix mAklr = new IMatrix(4, 2);
		
		mAklr.setElement(0, 0, n1 * (n1n1 * (2 * dNu - 1) + n2n2 * (2 * dNu - 2)) / c1);
		mAklr.setElement(1, 0, n1n1 * n2 / c1);
		mAklr.setElement(2, 0, n2 * (n1n1 * (2 * dNu - 1) + n2n2 * (2 * dNu - 2)) / c1);
		mAklr.setElement(3, 0, n2n2 * n1 / c1);
		
		mAklr.setElement(0, 1, n1n1 * n2 / c1);
		mAklr.setElement(1, 1, n1 * (n1n1 * (2 * dNu - 2) + n2n2 * (2 * dNu - 1)) / c1);
		mAklr.setElement(2, 1, n2n2 * n1 / c1);
		mAklr.setElement(3, 1, n2 * (n1n1 * (2 * dNu - 2) + n2n2 * (2 * dNu - 1)) / c1);
		
		return mAklr;
		
	}
	
	/** {@inheritDoc}*/
	@Override
	public IMatrix getDisplacementGradientMatrixBklr(double dJacobian, IVector vNormal, HashMap<String, Double> matValues) {
		
		double n1 = vNormal.getElement(0);
		double n2 = vNormal.getElement(1);
		double n1n1 = Math.pow(n1, 2);
		double n2n2 = Math.pow(n2, 2);
		
		double dNu = matValues.get("POISSON");
		
		double c1 = dJacobian * (dNu - 1) * Math.pow(n1n1 + n2n2, 2);
		
		IMatrix mBklr = new IMatrix(4, 2);
		
		mBklr.setElement(0, 0, -n2 * (n1n1 * dNu + n2n2 * (dNu - 1)) / c1);
		mBklr.setElement(1, 0,  n1 * (n1n1 * (1 - dNu) - n2n2 * dNu) / c1);
		mBklr.setElement(2, 0,  n1 * (n1n1 * (dNu - 1) + n2n2 * (dNu - 2)) / c1);
		mBklr.setElement(3, 0,  n2 * (n1n1 * (1 - dNu) - n2n2 * dNu) / c1);
		
		mBklr.setElement(0, 1,  n1 * (n1n1 * dNu + n2n2 * (dNu - 1)) / c1);
		mBklr.setElement(1, 1,  n2 * (n1n1 * (2 - dNu) + n2n2 * (1 - dNu)) / c1);
		mBklr.setElement(2, 1,  n2 * (n1n1 * dNu + n2n2 * (dNu - 1)) / c1);
		mBklr.setElement(3, 1,  n1 * (n1n1 * (dNu - 1) + n2n2 * dNu) / c1);
		
		return mBklr;		
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix getDualInternalVariablesOperator(IMatrix e) {
		IMatrix d = new IMatrix(4, 4);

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

		d.setElement(0, 0, ax * ex);
		d.setElement(0, 1, ay * ex);
		d.setElement(0, 2, 0.0);
		d.setElement(0, 3, az * ex);

		d.setElement(1, 0, bx * ey);
		d.setElement(1, 1, by * ey);
		d.setElement(1, 2, 0.0);
		d.setElement(1, 3, bz * ey);

		d.setElement(2, 0, 0.0);
		d.setElement(2, 1, 0.0);
		d.setElement(2, 2, gxy / k);
		d.setElement(2, 3, 0.0);

		d.setElement(3, 0, cx * ez);
		d.setElement(3, 1, cy * ez);
		d.setElement(3, 2, 0.0);
		d.setElement(3, 3, cz * ez);

		d.setScale(k);

		return (d);
	}
	
}
