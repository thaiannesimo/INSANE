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

import br.ufmg.dees.insane.util.geometricProperties.GeometricProperties;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/** 
 * A class representing EulerSpaceFrame.
 * @author Marcos Fonseca, Roque Pitangueira
 * @since 14/12/2005
 */
public class EulerSpaceFrame extends  AnalysisModel implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs a TimoSpaceFrame Analysis Model and sets its label.
	 */
	public EulerSpaceFrame() {
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
		double jac = this.getJacobianTransformation(d, c);
		IMatrix b = new IMatrix(4, 2 * d.getNumCol());
		b.setZero();
		for (int i = 0; i < (d.getNumCol() / 3.0); i++) {
			b.setElement(0, 6 * i, d.getElement(0, 3 * i) * (1.0 / jac));
			b.setElement(3, 6 * i + 1, d2.getElement(0, 3 * i + 1) * (Math.pow(1.0 / jac, 2.0)));
			b.setElement(2, 6 * i + 2, -d2.getElement(0, 3 * i + 1) * (Math.pow(1.0 / jac, 2.0)));
			b.setElement(1, 6 * i + 3, d.getElement(0, 3 * i) * (1.0 / jac));
			b.setElement(2, 6 * i + 4, d2.getElement(0, 3 * i + 2) * jac * (Math.pow(1.0 / jac, 2.0)));
			b.setElement(3, 6 * i + 5, d2.getElement(0, 3 * i + 2) * jac * (Math.pow(1.0 / jac, 2.0)));
		}
		return b;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c, IMatrix u) {
		double jac = this.getJacobianTransformation(d, c);
		IMatrix b = new IMatrix(4, 2 * d.getNumCol());
		b.setZero();
		for (int i = 0; i < (d.getNumCol() / 3.0); i++) {
			b.setElement(0, 6 * i, d.getElement(0, 3 * i) * (1.0 / jac));
			b.setElement(3, 6 * i + 1, d2.getElement(0, 3 * i + 1) * (Math.pow(1.0 / jac, 2.0)));
			b.setElement(2, 6 * i + 2, -d2.getElement(0 , 3 * i + 1) * (Math.pow(1.0 / jac, 2.0)));
			b.setElement(1, 6 * i + 3, d.getElement(0, 3 * i) * (1.0 / jac));
			b.setElement(2, 6 * i + 4, d2.getElement(0, 3 * i + 2) * jac * (Math.pow(1.0 / jac, 2.0)));
			b.setElement(3, 6 * i + 5, d2.getElement(0, 3 * i + 2) * jac * (Math.pow(1.0 / jac, 2.0)));
		}
		return b;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getDualInternalVariablesOperator(IMatrix e) {
		IMatrix d = new IMatrix(4, 4);
		d.setZero();
		d.setElement(0, 0, e.getElement(0, 0));
		d.setElement(1, 1, e.getElement(5, 5));
		d.setElement(2, 2, e.getElement(1, 1));
		d.setElement(3, 3, e.getElement(2, 2));
		return d;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix modifyDualInternalVariablesOperator(IMatrix e, GeometricProperties gps) {
		e.setElement(0, 0, e.getElement(0, 0) * gps.getArea());
		e.setElement(1, 1, e.getElement(1, 1) * gps.getInertiaX());
		e.setElement(2, 2, e.getElement(2, 2) * gps.getInertiaY());
		e.setElement(3, 3, e.getElement(3, 3) * gps.getInertiaZ());
		return e;
	}

	/** {@inheritDoc} */
	@Override
	public IVector modifyDualInternalVariablesVector(IVector s, GeometricProperties gps) {
		s.setElement(0, s.getElement(0) * gps.getArea());
		s.setElement(1, s.getElement(1) * gps.getInertiaX());
		s.setElement(2, s.getElement(2) * gps.getInertiaY());
		s.setElement(3, s.getElement(3) * gps.getInertiaZ());
		return s;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getStateVariablesOperator(IMatrix d, IVector n, IMatrix c) {
		double jac = this.getJacobianTransformation(d, c);
		IMatrix n1 = new IMatrix(6, 2 * n.getSize());
		n1.setZero();
		for (int i = 0; i < (n.getSize() / 3.0); i++) {
			n1.setElement(0, 6 * i, n.getElement(3 * i));
			n1.setElement(1, 6 * i + 1, n.getElement(3 * i + 1));
			n1.setElement(1, 6 * i + 5, n.getElement(3 * i + 2) * jac);
			n1.setElement(2, 6 * i + 2, n.getElement(3 * i + 1));
			n1.setElement(2, 6 * i + 4, n.getElement(3 * i + 2) * jac);
			n1.setElement(3, 6 * i + 3, n.getElement(3 * i));
			n1.setElement(4, 6 * i + 4, d.getElement(0, 3 * i + 2) * jac * (1.0 / jac));
			n1.setElement(4, 6 * i + 2, d.getElement(0, 3 * i + 1) * (1.0 / jac));
			n1.setElement(5, 6 * i + 5, d.getElement(0, 3 * i + 2) * jac * (1.0 / jac));
			n1.setElement(5, 6 * i + 1, d.getElement(0, 3 * i + 1) * (1.0 / jac));
		}
		return n1;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getGeometricOperator(IVector n1) {
		IMatrix g = new IMatrix(3, n1.getSize());
		g.setZero();
		for (int i = 0; i < (n1.getSize() / 3.0); i++) {
			g.setElement(0, 3 * i, n1.getElement(i * 3));
			g.setElement(1, 3 * i + 1, n1.getElement(i * 3));
			g.setElement(2, 3 * i + 2, n1.getElement(i * 3));
		}
		return g;
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfInternalVariables() {
		return 4;
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfDualInternalVariables() {
		return 4;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getInternalVariablesTensor(IVector a, IMatrix b) {
		IMatrix chiTensor = new IMatrix(3, 3);
		chiTensor.setZero();
		chiTensor.setElement(0, 0, a.getElement(3));
		chiTensor.setElement(0, 1, a.getElement(0));
		chiTensor.setElement(1, 0, a.getElement(0));
		chiTensor.setElement(1, 1, a.getElement(4));
		chiTensor.setElement(2, 2, a.getElement(5));
		return chiTensor; 
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getDualInternalVariablesTensor(IVector a, IMatrix b) {
		return getActiveDualInternalVariablesTensor(a); 
	}

	/** {@inheritDoc} */
	@Override
	public String[] getInternalVariablesLabels() {
		String[] dLabels = {"\u03b5a", "\u03c8x", "\u03bay", "\u03baz"};
		return dLabels;
	}

	/** {@inheritDoc} */
	@Override
	public String[] getDualInternalVariablesLabels() {
		String[] dLabels = {"Nx", "Tx", "My", "Mz"};
		return dLabels;
	}

	/** {@inheritDoc} */
	@Override
	public IVector expandVector(IVector a) {
		IVector vector = new IVector(6);
		vector.zero();
		vector.setElement(0, a.getElement(0));
		vector.setElement(1, 0);
		vector.setElement(2, 0);
		vector.setElement(3, a.getElement(1));
		vector.setElement(4, a.getElement(2));
		vector.setElement(5, a.getElement(3));
		return vector; 
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getActiveInternalVariablesTensor(IVector a) {
		IMatrix tensor = new IMatrix(3, 3);
		tensor.setZero();
		tensor.setElement(0, 0, a.getElement(1));
		tensor.setElement(0, 1, a.getElement(0));
		tensor.setElement(0, 2, 0);
		tensor.setElement(1, 0, a.getElement(0));
		tensor.setElement(1, 1, a.getElement(2));
		tensor.setElement(1, 2, 0);
		tensor.setElement(2, 0, 0);
		tensor.setElement(2, 1, 0);
		tensor.setElement(2, 2, a.getElement(3));
		return tensor; 
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix getActiveDualInternalVariablesTensor(IVector a) {
		IMatrix tensor = new IMatrix(3, 3);
		tensor.setZero();
		tensor.setElement(0, 0, a.getElement(1));
		tensor.setElement(0, 1, a.getElement(0));
		tensor.setElement(0, 2, 0);
		tensor.setElement(1, 0, a.getElement(0));
		tensor.setElement(1, 1, a.getElement(2));
		tensor.setElement(1, 2, 0);
		tensor.setElement(2, 0, 0);
		tensor.setElement(2, 1, 0);
		tensor.setElement(2, 2, a.getElement(3));
		return tensor; 
	}

	/** {@inheritDoc} */
	@Override
	public IVector reducedVector(IVector a) {
		IVector vector = new IVector(4);
		vector.zero();
		vector.setElement(0, a.getElement(0));
		vector.setElement(1, a.getElement(3));
		vector.setElement(2, a.getElement(4));
		vector.setElement(3, a.getElement(5));
		return vector; 
	}

	/** {@inheritDoc} */
	@Override
	public IVector getInternalVariablesVector(IMatrix a, IMatrix b) {
		IVector vector = new IVector(6);
		vector.zero();
		vector.setElement(0, a.getElement(0, 1));
		vector.setElement(3, a.getElement(0, 0));
		vector.setElement(4, a.getElement(1, 1));
		vector.setElement(5, a.getElement(2, 2));		
		return vector;
	}
	
	/** {@inheritDoc} */
	@Override
	public IVector getDualInternalVariablesVector(IMatrix a, IMatrix b) {
		IVector vector = new IVector(6);
		vector.zero();
		vector.setElement(0, a.getElement(0, 1));
		vector.setElement(3, a.getElement(0, 0));
		vector.setElement(4, a.getElement(1, 1));
		vector.setElement(5, a.getElement(2, 2));		
		return vector;
	}

	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return "EulerSpaceFrame";
	}

	/** {@inheritDoc} */
	@Override
	public int getDominion() {
		return 3;
	}

	/** {@inheritDoc} */
	@Override
	public double getIntegrationFactor(IVector n, IMatrix cN, GeometricProperties gps) {
		return 1.0;
	}

	/** {@inheritDoc} */
	@Override
	public double getJacobianTransformation(IMatrix dl, IMatrix cN) {
		IMatrix aux = new IMatrix(1, 3);
		IMatrix dl2 = new IMatrix(1, cN.getNumRow());
		for (int i = 0; i < cN.getNumRow(); i++) {
			dl2.setElement(0, i, dl.getElement(0, 3 * i));
		}
		aux.mul(dl2, cN);
		return Math.sqrt(Math.pow(aux.getElement(0, 0), 2.0) + Math.pow(aux.getElement(0, 1), 2.0) + Math.pow(aux.getElement(0, 2), 2.0));
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
		IMatrix transf = new IMatrix((dl.getNumCol() / 3) * 6, (dl.getNumCol() / 3) * 6);
		transf.setZero();
		IMatrix dl2 = new IMatrix(1, cN.getNumRow());
		for (int i = 0; i < cN.getNumRow(); i++) {
			dl2.setElement(0, i, dl.getElement(0, 3 * i));
		}
		IMatrix r = new IMatrix(1, 3);
		r.mul(dl2, cN);
		double moduloR = Math.sqrt(Math.pow(r.getElement(0, 0), 2.0) + Math.pow(r.getElement(0, 1), 2.0) + Math.pow(r.getElement(0, 2), 2.0)); 
		double n = (r.getElement(0, 2) / moduloR);
		IMatrix aux = new IMatrix(3, 3);
		aux.setZero();

		//Setting the value of the matrix for an element whose local x axis is not parallel to the global z axis
		if (n != 1 && n != -1) {

			//Setting the value of the variable l, m, n and d
			double l = (r.getElement(0, 0) / moduloR);
			double m = (r.getElement(0, 1) / moduloR);
			double d = Math.sqrt(Math.pow(l, 2) + Math.pow(m, 2));

			//Setting the value of the aux matrix
			aux.setElement(0, 0, l);
			aux.setElement(0, 1, m);
			aux.setElement(0, 2, n);
			aux.setElement(1, 0, -m / d);
			aux.setElement(1, 1, l / d);
			aux.setElement(2, 0, -l * n / d);
			aux.setElement(2, 1, -m * n / d);
			aux.setElement(2, 2, d);
		
		//Setting the value of the matrix for an element whose positive local x axis is parallel to the global positive z axis
		} else if (n == 1) {
			//Setting the value of the aux matrix
			aux.setElement(0, 2, 1);
			aux.setElement(1, 1, 1);
			aux.setElement(2, 0, -1);
		
		//Setting the value of the matrix for an element whose positive local x axis opposites the global positive z axis
		} else {
			//Setting the value of the aux matrix
			aux.setElement(0, 2, -1);
			aux.setElement(1, 1, 1);
			aux.setElement(2, 0, 1);

		}

		//Inserting the aux matrix at the postions (0,0) til (dl.getNumCol()*this.getNdf()-3,dl.getNumCol()*this.getNdf()-3) of the matrix
		for (int i = 0; i < ((dl.getNumCol() / 3) * 6) / 3; i++) {
			aux.copySubMatrix(0, 0, 3, 3, 3 * i, 3 * i, transf);
		}
		return (transf);
	}
	
	/** {@inheritDoc}*/
	@Override
	public IMatrix getRotationMatrix(IMatrix dl, IMatrix cN) {
		IMatrix r = new IMatrix(3, 3);
		r.setIdentity();
		return r;
	}

	/** {@inheritDoc}*/
	@Override
	public IMatrix getTranslationMatrix(IMatrix dl, IMatrix cN) {
		IMatrix r = new IMatrix(3, 3);
		r.setZero();
		return r;
	}
	
	/** {@inheritDoc} */
	@Override
	public double[] getSpaceAngles(IMatrix dl, IMatrix cN) {
		double[] angles = {0, 0, 0};
		return angles;
	}

	/** {@inheritDoc} */
	@Override
	public double getJ2(IVector s) {
		// TODO Auto-generated method stub
		return 0;
	}

	/** {@inheritDoc} */
	@Override
	public IVector getdJ2dSIG(IVector s) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public double getJ3(IVector s) {
		// TODO Auto-generated method stub
		return 0;
	}

	/** {@inheritDoc} */
	@Override
	public IVector getdJ3dSIG(IVector s) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public double getI1(IVector s) {
		// TODO Auto-generated method stub
		return 0;
	}

	/** {@inheritDoc} */
	@Override
	public IVector getdI1dSIG(IVector s) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public double getI2(IVector s) {
		// TODO Auto-generated method stub
		return 0;
	}

	/** {@inheritDoc} */
	@Override
	public IVector getdI2dSIG(IVector s) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public double getI3(IVector s) {
		// TODO Auto-generated method stub
		return 0;
	}

	/** {@inheritDoc} */
	@Override
	public IVector getdI3dSIG(IVector s) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix modifyInternalVariablesOperator(IMatrix e, IMatrix p) {
		// TODO Auto-generated method stub
		return e;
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
		ArrayList <StringPointValues> al = new ArrayList<StringPointValues>();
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
	public boolean containsDOFlabel(String s) {
		boolean b = false;
		if (s.trim().equals("Dx") 
				|| s.trim().equals("Dy")
				|| s.trim().equals("Dz")
				|| s.trim().equals("Rx")
				|| s.trim().equals("Ry")
				|| s.trim().equals("Rz")) {
			b = true;
		}
		return b;
	}
	
	/** {@inheritDoc} */
	@Override
	public int getNumberOfDOF(int n) {
		return 6 * n;
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix getPMatrix() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix expandDualInternalVariablesOperator(IMatrix a) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix reducedDualInternalVariablesOperator(IMatrix a) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getNonLinearInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix modifyNonLinearInternalVariablesOperator(IMatrix e, IMatrix p) {
		// TODO Auto-generated method stub
		return null;
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix getNonLinearDualInternalVariablesMatrix(IVector a) {
		// TODO Auto-generated method stub
		return null;
	}
	
	/** {@inheritDoc} */
	@Override
	public IVector getAlmansiInternalVariables(IMatrix d, IMatrix d2, IVector n, IMatrix c, IMatrix u) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IVector getGreenInternalVariables(IMatrix d, IMatrix d2, IVector n, IMatrix c, IMatrix u) {
		// TODO Auto-generated method stub
		return null;
	}
	
	/** {@inheritDoc} */
	@Override
	public IVector getPrincipalDualInternalVariables(IVector s) {
		// TODO Auto-generated method stub
		return null;
	}
}
