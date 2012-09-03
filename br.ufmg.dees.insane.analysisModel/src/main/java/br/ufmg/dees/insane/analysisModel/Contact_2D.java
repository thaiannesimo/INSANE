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

import javax.swing.text.StyledEditorKit.ForegroundAction;

import br.ufmg.dees.insane.util.geometricProperties.GeometricProperties;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/**
 * A class representing a Bond analysis model in 1D.
 * 
 * @author Saulo Silvestre
 * @since July 2012
 */

public class Contact_2D extends BondAnalysisModel {

	private static final long serialVersionUID = 1L;

	/**
	 * Returns the number of degrees of freedom of one node.
	 * @return the number of degrees of freedom.
	 */
	public int getNdf() {
		return 3;
	}

	/**
	 * Returns the number of degrees of freedom.
	 * @param n  The number of nodes.
	 * @return the number of degrees of freedom.
	 */
	public int getNumberOfDOF(int n) {
		return n * this.getNdf();
	}

	/**
	 * Returns the type of this Analysis Model.
	 * @return The type of this Analysis Model.
	 */
	public String getLabel() {
		return "Contact_2D";
	}

	/**
	 * Returns the labels of this analysis model degrees of freedom.
	 * @return the labels of this analysis model degrees of freedom.
	 */
	public StringPointValues getDOFLabels() {
		StringPointValues spv = new StringPointValues();
		spv.addPointValue("Dx");
		spv.addPointValue("Dy");
		spv.addPointValue("Dz");
		return spv;
	}

	/**
	 * Returns the labels of this analysis model degrees of freedom.
	 * @param n  The number of nodes.
	 * @return the labels of this analysis model degrees of freedom.
	 */
	public ArrayList<StringPointValues> getDOFLabels(int n) {
		ArrayList<StringPointValues> al = new ArrayList<StringPointValues>();
		StringPointValues spv = this.getDOFLabels();
		for (int i = 0; i < n; i++) {
			al.add(i, spv);
		}
		return al;
	}

	/**
	 * Checks if the analysisModel contains a DOF label.
	 * @param d The dof label to be checked.
	 * @return Returns true if the analysis model contains the DOf label
	 */
	public boolean containsDOFlabel(String d) {
		boolean b = false;
		if (d.trim().equals("Dx") || d.trim().equals("Dy")
				|| d.trim().equals("Dy")) {
			b = true;
		}
		return b;
	}

	/**
	 * Returns the number of degrees of freedom.
	 * @param s The DOF label string.
	 * @return the index of the DOF label.
	 */
	public int getDOFindex(String s) {
		if (s.trim().equals("Dx")) {
			return 0;
		} else if (s.trim().equals("Dy")) {
			return 1;
		} else if (s.trim().equals("Dz")) {
			return 2;
		} else {
			return -1;
		}
	}

	/**
	 * Returns the Dominion of this Analysis Model.
	 * @return The Dominion of this Analysis Model.
	 */
	public int getDominion() {
		return 3;
	}


	/** 
	 * Returns the transformation matrix between local and global axis accordingly to this AnalysisModel type.
	 * @param dl the matrix containing the natural derivates in a point.
	 * @param cN The matrix containing the nodal coordinates in cartesian system.
	 * @return The transformation matrix between local and global axis accordingly to this AnalysisModel type.
	 */

	public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
		IMatrix t = new IMatrix(cN.getNumRow() * 2, cN.getNumRow() * 2);
		t.setIdentity();
		return t;
	}

	/**
	 * Returns the Internal Variable Operator matrix related to analysis model
	 * type (Ex: matrix B).
	 * @param d The matrix containing local derivates of shape functions.
	 * @param d2 The matrix containing local second derivates of shape functions.
	 * @param n The vector containing shape functions in natural coordinates.
	 * @param c The matrix containing nodal coordinates in cartesian system.
	 * @return The matrix representing the transformation between internal variable and state variable (B)
	 */
	
	public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2,
			IVector n, IMatrix c) {

		IMatrix l = new IMatrix(3, n.getSize() * 3 / 2);
		l.setZero();
		int aux1 = 0;

		for (int i = 0; i < l.getNumRow(); i++) {
			int inter2 = 0;
			int inter = i;
			for (int j = inter; j < (int) (l.getNumCol()); j = j + 3) {
				l.setElement(i, j, n.getElement(inter2));
				inter2++;
			}
		}

		IMatrix m = new IMatrix(3, n.getSize() * 3 / 2);
		m.setZero();

		for (int i = 0; i < m.getNumRow(); i++) {
			int inter2 = 4;
			int inter = i;
			for (int j = inter; j < (int) (m.getNumCol()); j = j + 3) {
				m.setElement(i, j, n.getElement(inter2));
				inter2++;
			}
		}

		IMatrix e = new IMatrix(6, this.getNumberOfDOF(n.getSize()));
		e.setZero();
		e.add(l, 0, 0);
		e.add(m, 3, (int) (n.getSize() * 0.5));

		IMatrix a = new IMatrix(3, 6);
		a.setZero();
		a.setElement(0, 0, -1);
		a.setElement(0, 3, 1);

		a.setElement(1, 1, -1);
		a.setElement(1, 4, 1);

		a.setElement(2, 2, -1);
		a.setElement(2, 5, 1);

		IMatrix b = new IMatrix(2, this.getNumberOfDOF(c.getNumRow()));
		b.setZero();
		b.mul(a, e);
		b.scale(2);
		return b;
	}

	/**
	 * Returns the number of internal variables according to this Analysis model
	 * type.
	 * @return the number of internal variables according to this Analysis model
	 * type.
	 */
	public int getNumberOfInternalVariables() {
		return 2;
	}

	/**
	 * Returns the jacobian transformation according to analysis model type.
	 * @param dl The matrix containing local derivates of shape functions.
	 * @param cN The matrix containing the nodal coordinates in cartesian system.
	 * @return The jacobian transformation according to analysis model type.
	 */
	public double getJacobianTransformation(IMatrix dl, IMatrix cN) {

		IMatrix jacobian = new IMatrix(2, 2);
		
		IMatrix cNR=new IMatrix((int)(cN.getNumRow()*0.5),2);
		cNR.setZero();
		IMatrix dlR=new IMatrix(2,(int)(cN.getNumRow()*0.5));
		dlR.setZero();
		jacobian.setZero();
		
		for (int i = 0; i < cNR.getNumRow(); i++) {
			
			cNR.setElement(i, 0, cN.getElement(i, 0));
			cNR.setElement(i, 1, cN.getElement(i, 1));
		}
		
	for (int i = 0; i < dlR.getNumCol(); i++) {
			
			cNR.setElement(0, i, cN.getElement(0, i));
			cNR.setElement(1, i, cN.getElement(1, i));
		}
		
		jacobian.mul(dlR, cNR);
		double detJ = jacobian.determinantLU();
		return detJ;
	
	}

	/**
	 * Returns the integration factor according to analysis model type.
	 * 
	 * @param n The vector containing the shape functions.
	 * @param cN  The matrix containing the nodal coordinates in cartesian system.
	 * @param gps The GeometricProperties of Degeneration.
	 * @return The integration factor according to analysis model type.
	 */

	public double getIntegrationFactor(IVector n, IMatrix cN,
			GeometricProperties gps) {
		return 1.0;
	}

	@Override
	public IMatrix getTransformationMatrix(IMatrix angle) {
		// TODO Auto-generated method stub
		return null;
	}
}
