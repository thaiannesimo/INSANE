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
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;
import br.ufmg.dees.insane.util.pointValues.PointValueArray;
import br.ufmg.dees.insane.util.pointValues.PointValues;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;
import br.ufmg.dees.insane.util.scalarFunction.Increment;

/**
 * A class representing a PlaneTruss analysis model of a FrameElement.
 *
 * @author Flavio Fonseca, Roque Pitangueira, Jamile Fuina 
 * @since September 2003, last modified June 2008
 */
public class SpaceTruss extends FrameElmAnalysis {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs a new SpaceTruss.
	 */
	public SpaceTruss() {
	}

	/** {@inheritDoc} */
	@Override
	public int getDominion() {
		return 3;
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
		IMatrix b = new IMatrix(3,  6);
		b.setElement(0, 0, d.getElement(0, 0));
		b.setElement(0, 3, d.getElement(3, 0));
		b.setElement(1, 1, d.getElement(0, 0));
		b.setElement(1, 4, d.getElement(3, 0));
		b.setElement(2, 2, d.getElement(0, 0));
		b.setElement(2, 5, d.getElement(3, 0));
		return b;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getDualInternalVariablesOperator(IMatrix e) {
		IMatrix d = new IMatrix(3, 3);
		d.setElement(0, 0, e.getElement(0, 0));
		d.setElement(1, 1, e.getElement(0, 0));
		d.setElement(2, 2, e.getElement(0, 0));
		return d;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix modifyDualInternalVariablesOperator(IMatrix e, GeometricProperties gps) {
		e.setElement(0, 0, e.getElement(0, 0) * gps.getArea());
		e.setElement(1, 1, e.getElement(1, 1) * gps.getArea());
		e.setElement(2, 2, e.getElement(2, 2) * gps.getArea());
		return e;
	}

	/** {@inheritDoc} */
	@Override
	public IVector modifyDualInternalVariablesVector(IVector s, GeometricProperties gps) {
		s.setElement(0, s.getElement(0) * gps.getArea());
		s.setElement(1, s.getElement(1) * gps.getArea());
		s.setElement(2, s.getElement(2) * gps.getArea());
		return s;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getStateVariablesOperator(IMatrix n2, IVector n1, IMatrix c) {
		if (n2 == null) {
			n2 = new IMatrix(2, 1);
		}
		IMatrix n = new IMatrix(3, 6);
		n.setZero();
		n.setElement(0, 0, n1.getElement(0));
		n.setElement(1, 1, n1.getElement(0));
		n.setElement(2, 2, n1.getElement(0));
		n.setElement(0, 3, n1.getElement(3));
		n.setElement(1, 4, n1.getElement(3));
		n.setElement(2, 5, n1.getElement(3));
		return (n);
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfInternalVariables() {
		return 3;
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfDualInternalVariables() {
		return 3;
	}

	/** {@inheritDoc} */
	@Override
	public String[] getInternalVariablesLabels() {
		//EPSILONa, GAMAy, GAMAz
		String[] dLabels = {"\u03b5a", "\u03b3y", "\u03b3z"};
		return dLabels;
	}

	/** {@inheritDoc} */
	@Override
	public String[] getDualInternalVariablesLabels() {
		String[] dLabels = {"Nx", "Vy", "Vz"};
		return dLabels;
	}

	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return "SpaceTruss";
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {

		//Calculating element length, cx, cy, cz and cxz
		IPoint3d point1 = new IPoint3d(cN.getElement(0, 0), cN.getElement(0, 1), cN.getElement(0, 2));
		IPoint3d point2 = new IPoint3d(cN.getElement(1, 0), cN.getElement(1, 1), cN.getElement(1, 2));
		double l = point1.distance(point2);
		double cx = (cN.getElement(1, 0) - cN.getElement(0, 0)) / l;
		double cy = (cN.getElement(1, 1) - cN.getElement(0, 1)) / l;
		double cz = (cN.getElement(1, 2) - cN.getElement(0, 2)) / l;
		double cxz = java.lang.Math.sqrt(cx * cx + cz * cz);

		//"Default" transformation matrix
		IMatrix t = new IMatrix(6, 6);
		//Setting the value of the matrix for a non-vertical element
		if (cy != 1 && cy != -1) {
			t.setElement(0, 0, cx);
			t.setElement(0, 1, cy);
			t.setElement(0, 2, cz);
			t.setElement(1, 0, -cx * cy / cxz);
			t.setElement(1, 1, cxz);
			t.setElement(1, 2, -cy * cz / cxz);
			t.setElement(2, 0, -cz / cxz);
			t.setElement(2, 2, cx / cxz);
			t.setElement(3, 3, cx);
			t.setElement(3, 4, cy);
			t.setElement(3, 5, cz);
			t.setElement(4, 3, -cx * cy / cxz);
			t.setElement(4, 4, cxz);
			t.setElement(4, 5, -cy * cz / cxz);
			t.setElement(5, 3, -cz / cxz);
			t.setElement(5, 5, cx / cxz);
		
		//Setting the value of the matrix for a vertical element
		} else {
			t.setElement(0, 1, cy);
			t.setElement(1, 0, -cy);
			t.setElement(2, 2, 1);
			t.setElement(3, 4, cy);
			t.setElement(4, 3, -cy);
			t.setElement(5, 5, 1);
		}

		return t;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getRotationMatrix(IMatrix dl, IMatrix cN) {
		//Calculating element length, cx, cy, cz and cxz
		IPoint3d point1 = new IPoint3d(cN.getElement(0, 0), cN.getElement(0, 1), cN.getElement(0, 2));
		IPoint3d point2 = new IPoint3d(cN.getElement(1, 0), cN.getElement(1, 1), cN.getElement(1, 2));
		double l = point1.distance(point2);
		double cx = (cN.getElement(1, 0) - cN.getElement(0, 0)) / l;
		double cy = (cN.getElement(1, 1) - cN.getElement(0, 1)) / l;
		double cz = (cN.getElement(1, 2) - cN.getElement(0, 2)) / l;
		double cxz = java.lang.Math.sqrt(cx * cx + cz * cz);

		//"Default" transformation matrix
		IMatrix t = new IMatrix(3, 3);
		//Setting the value of the matrix for a non-vertical element
		if (cy != 1 && cy != -1) {
			t.setElement(0, 0, cx);
			t.setElement(0, 1, cy);
			t.setElement(0, 2, cz);
			t.setElement(1, 0, -cx * cy / cxz);
			t.setElement(1, 1, cxz);
			t.setElement(1, 2, -cy * cz / cxz);
			t.setElement(2, 0, -cz / cxz);
			t.setElement(2, 2, cx / cxz);
		
		//Setting the value of the matrix for a vertical element
		} else {
			t.setElement(0, 1, cy);
			t.setElement(1, 0, -cy);
			t.setElement(2, 2, 1);
		}

		return t;
	}

	/** {@inheritDoc} */
	@Override
	public double[] getSpaceAngles(IMatrix dl, IMatrix cN) {
		double[] angles = { 0, 0, 0 };
		IPoint3d point1 = new IPoint3d(cN.getElement(0, 0), cN.getElement(0, 1), cN.getElement(0, 2));
		IPoint3d point2 = new IPoint3d(cN.getElement(1, 0), cN.getElement(1, 1), cN.getElement(1, 2));
		double vx = point2.getX() - point1.getX();
		double vy = point2.getY() - point1.getY();
		double vz = point2.getZ() - point1.getZ();

		double tol = 0.0000001;
		if (Math.abs(vx) < tol) {
			vx = 0.0;
		}
		if (Math.abs(vy) < tol) {
			vy = 0.0;
		}
		if (Math.abs(vz) < tol) {
			vz = 0.0;
		}
			
		// in the space
		// In ZY plane
		if (vy > 0 && vz < 0) {
			angles[0] = 3.0 * (Math.PI / 2.0) + Math.atan(Math.abs(vy / vz));
		} else if (vy < 0 && vz < 0) {
			angles[0] = Math.PI + Math.atan(Math.abs(vz / vy));
		} else if (vy < 0 && vz > 0) {
			angles[0] = (Math.PI / 2.0) + Math.atan(Math.abs(vy / vz));
		} else if (vy > 0.0 && vz == 0.0) {
			angles[0] = 0.0;
		} else if (vy < 0.0 && vz == 0.0) {
			angles[0] = Math.PI;
		} else if (vz > 0.0 && vy == 0.0) {
			angles[0] = (Math.PI / 2.0);
		} else if (vz < 0.0 && vy == 0.0) {
			angles[0] = 3.0 * (Math.PI / 2.0);
		} else {
			angles[0] = Math.atan(vz / vy);
		}

		// In XZ plane
		if (vz > 0 && vx < 0) {
			angles[1] = Math.PI + Math.atan(Math.abs(vz / vx));
		} else if (vz < 0 && vx < 0) {
			angles[1] = (Math.PI / 2.0) + Math.atan(Math.abs(vx / vz));
		} else if (vz < 0 && vx > 0) {
			angles[1] = Math.atan(Math.abs(vz / vx));
		} else if (vx > 0.0 && vz == 0.0) {
			angles[1] = 0.0;
		} else if (vx < 0.0 && vz == 0.0) {
			angles[1] = Math.PI;
		} else if (vz < 0.0 && vx == 0.0) {
			angles[1] = Math.PI / 2.0;
		} else if (vz > 0.0 && vx == 0.0) {
			angles[1] = 3.0 * (Math.PI / 2.0);
		} else {
			angles[1] = 3.0 * (Math.PI / 2.0) + Math.atan(vx / vz);
		}

		// In XY plane
		if (vy > 0 && vx < 0) {
			angles[2] = (Math.PI / 2.0) + Math.atan(Math.abs(vx / vy));
		} else if (vy < 0 && vx < 0) {
			angles[2] = Math.PI + Math.atan(Math.abs(vy / vx));
		} else if (vy < 0 && vx > 0) {
			angles[2] = 3.0 * (Math.PI / 2.0) + Math.atan(Math.abs(vx / vy));
		} else if (vx > 0 && vy == 0.0) {
			angles[2] = 0.0;
		} else if (vx < 0 && vy == 0.0) {
			angles[2] = Math.PI;
		} else if (vy > 0 && vx == 0.0) {
			angles[2] = Math.PI / 2.0;
		} else if (vy < 0 && vx == 0.0) {
			angles[2] = 3.0 * (Math.PI / 2.0);
		} else {
			angles[2] = Math.atan(vy / vx);
		}
		
		return angles;
	}
	
	/** {@inheritDoc} */
	@Override
	public StringPointValues getDOFLabels() {
		StringPointValues spv = new StringPointValues();
		spv.addPointValue("Dx");
		spv.addPointValue("Dy");
		spv.addPointValue("Dz");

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
				|| s.trim().equals("Dz")) {
			b = true;
		}
		return b;
	}
	
	/** {@inheritDoc} */
	@Override
	public int getNumberOfDOF(int n) {
		return 3 * n;
	}


	/** {@inheritDoc} */
	@Override
	public IMatrix getLocalStiffnessMatrix(double[] properties) {
		IMatrix mat = new IMatrix(6, 6);
		mat.setZero();

		double l = properties [0];
		double e = properties[1];
		double a = properties[7];

		//Setting the value of factor = (A*E/L)
		double factor = a * e / l;

		//Setting the value of the matrix
		mat.setElement(0, 0, factor);
		mat.setElement(0, 3, -factor);
		mat.setElement(3, 0, -factor);
		mat.setElement(3, 3, factor);

		return mat;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getLocalMassMatrix(double[] properties) {
		IMatrix mat = new IMatrix(6, 6);
		mat.setZero();

		double l = properties [0];
		double a = properties[7];
		double rho = properties[11];

		//Setting the value of factor = (rho*A*L/6)
		double factor = rho * a * l / 6;

		//Setting the value of the matrix
		mat.setElement(0, 0, 2 * factor);
		mat.setElement(1, 1, 2 * factor);
		mat.setElement(2, 2, 2 * factor);
		mat.setElement(3, 3, 2 * factor);
		mat.setElement(4, 4, 2 * factor);
		mat.setElement(5, 5, 2 * factor);

		mat.setElement(0, 3, factor);
		mat.setElement(1, 4, factor);
		mat.setElement(2, 5, factor);
		mat.setElement(3, 0, factor);
		mat.setElement(4, 1, factor);
		mat.setElement(5, 2, factor);

		return mat;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getLocalDampingMatrix(double[] properties) {
		IMatrix mat = new IMatrix(6, 6);
		mat.setZero();

		double l = properties [0];
		double a = properties[7];
		double damp = properties[12];

		//Setting the value of factor = (damp*A*L/6)
		double factor = damp * a * l / 6;

		//Setting the value of the matrix
		mat.setElement(0, 0, 2 * factor);
		mat.setElement(1, 1, 2 * factor);
		mat.setElement(2, 2, 2 * factor);
		mat.setElement(3, 3, 2 * factor);
		mat.setElement(4, 4, 2 * factor);
		mat.setElement(5, 5, 2 * factor);

		mat.setElement(0, 3, factor);
		mat.setElement(1, 4, factor);
		mat.setElement(2, 5, factor);
		mat.setElement(3, 0, factor);
		mat.setElement(4, 1, factor);
		mat.setElement(5, 2, factor);

		return (mat);
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix nodalRotationMatrix(double angle1, double angle2) {
		//A SpaceTruss element do not accept inclined supports (in this program)
		IMatrix mat = new IMatrix(6, 6);
		return (mat);
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getLocalGeoNonLinearStiffnessMatrix(double[] properties, IVector u, IVector f) {

		IMatrix ke = new IMatrix(6, 6);
		IMatrix kg = new IMatrix(6, 6);
		IMatrix s1 = new IMatrix(6, 6);
		IMatrix s2 = new IMatrix(6, 6);
		IMatrix s3 = new IMatrix(6, 6);
		ke.setZero();
		kg.setZero();
		s1.setZero();
		s2.setZero();
		s3.setZero();
		
		double l = properties [0];
		double e = properties[1];
		double a = properties[7];

		double deltaU = u.getElement(3) - u.getElement(0);
		double deltaV = u.getElement(4) - u.getElement(1);
		double deltaW = u.getElement(5) - u.getElement(2);
		double deltaU2 = deltaU * deltaU;
		double deltaV2 = deltaV * deltaV;
		double deltaW2 = deltaW * deltaW;
		
		//Setting the value of factor = (A*E/L)
		double factor = a * e / l;
		//Setting the value of factor1 = (Fxb/L)
		double fxb = f.getElement(2);
		double factor1 = fxb / l;
		//Setting the value of factor2 = (A*E/2L^2)
		double factor2 = a * e / (2 * l * l);
		//Setting the value of factor3 = (A*E/6L^3)
		double factor3 = a * e / (6 * l * l * l);
		
		//Setting the value of ke
		ke.setElement(0, 0, factor);
		ke.setElement(0, 3, -factor);
		ke.setElement(3, 0, -factor);
		ke.setElement(3, 3, factor);

		//Setting the value of kg
		kg.setElement(0, 0, factor1);
		kg.setElement(0, 3, -factor1);
		kg.setElement(1, 1, factor1);
		kg.setElement(1, 4, -factor1);
		kg.setElement(2, 2, -factor1);
		kg.setElement(2, 5, factor1);
		kg.setElement(3, 0, -factor1);
		kg.setElement(3, 3, factor1);
		kg.setElement(4, 1, -factor1);
		kg.setElement(4, 4, factor1);
		kg.setElement(5, 2, -factor1);
		kg.setElement(5, 5, factor1);
		
		//Setting the value of s1
		s1.setElement(0, 0, deltaU);
		s1.setElement(0, 1, deltaV);
		s1.setElement(0, 2, deltaW);
		s1.setElement(0, 3, -deltaU);
		s1.setElement(0, 4, -deltaV);
		s1.setElement(0, 5, -deltaW);
		s1.setElement(3, 0, -deltaU);
		s1.setElement(3, 1, -deltaV);
		s1.setElement(3, 2, -deltaW);
		s1.setElement(3, 3, deltaU);
		s1.setElement(3, 4, deltaV);
		s1.setElement(3, 5, deltaW);
		s1.scale(factor2);
		
		//Setting the value of s2
		s2.setElement(0, 0, 2 * deltaU);
		s2.setElement(0, 3, -2 * deltaU);
		s2.setElement(1, 0, deltaV);
		s2.setElement(1, 1, deltaU);
		s2.setElement(1, 3, -deltaV);
		s2.setElement(1, 4, -deltaU);
		s2.setElement(2, 0, deltaW);
		s2.setElement(2, 2, deltaU);
		s2.setElement(2, 3, -deltaW);
		s2.setElement(2, 5, -deltaU);
		s2.setElement(3, 0, -2 * deltaU);
		s2.setElement(3, 3, 2 * deltaU);
		s2.setElement(4, 0, -deltaV);
		s2.setElement(4, 1, -deltaU);
		s2.setElement(4, 3, deltaV);
		s2.setElement(4, 4, deltaU);
		s2.setElement(5, 0, -deltaW);
		s2.setElement(5, 2, -deltaU);
		s2.setElement(5, 3, deltaW);
		s2.setElement(5, 5, deltaU);
		s2.scale(factor2);
		
		//Setting the value of s3
		s3.setElement(0, 0, 3 * deltaU2 + deltaV2 + deltaW2);
		s3.setElement(0, 1, 2 * deltaU * deltaV);
		s3.setElement(0, 2, 2 * deltaU * deltaW);
		s3.setElement(0, 3, -3 * deltaU2 - deltaV2 - deltaW2);
		s3.setElement(0, 4, -2 * deltaU * deltaV);
		s3.setElement(0, 5, -2 * deltaU * deltaW);
		s3.setElement(1, 0, 2 * deltaU * deltaV);
		s3.setElement(1, 1, 3 * deltaV2 + deltaU2 + deltaW2);
		s3.setElement(1, 2, 2 * deltaV * deltaW);
		s3.setElement(1, 3, -2 * deltaU * deltaV);
		s3.setElement(1, 4, -3 * deltaV2 - deltaU2 - deltaW2);
		s3.setElement(1, 5, -2 * deltaV * deltaW);
		s3.setElement(2, 0, 2 * deltaU * deltaW);
		s3.setElement(2, 1, 2 * deltaV * deltaW);
		s3.setElement(2, 2, 3 * deltaW2 + deltaU2 + deltaV2);
		s3.setElement(2, 3, -2 * deltaU * deltaW);
		s3.setElement(2, 4, -2 * deltaV * deltaW);
		s3.setElement(2, 5, -3 * deltaW2 - deltaU2 - deltaV2);
		s3.setElement(3, 0, -3 * deltaU2 - deltaV2 - deltaW2);
		s3.setElement(3, 1, -2 * deltaU * deltaV);
		s3.setElement(3, 2, -2 * deltaU * deltaW);
		s3.setElement(3, 3, 3 * deltaU2 + deltaV2 + deltaW2);
		s3.setElement(3, 4, 2 * deltaU * deltaV);
		s3.setElement(3, 5, 2 * deltaU * deltaW);
		s3.setElement(4, 0, -2 * deltaU * deltaV);
		s3.setElement(4, 1, -3 * deltaV2 - deltaU2 - deltaW2);
		s3.setElement(4, 2, -2 * deltaV * deltaW);
		s3.setElement(4, 3, 2 * deltaU * deltaV);
		s3.setElement(4, 4, 3 * deltaV2 + deltaU2 + deltaW2);
		s3.setElement(4, 5, 2 * deltaV * deltaW);
		s3.setElement(5, 0, -2 * deltaU * deltaW);
		s3.setElement(5, 1, -2 * deltaV * deltaW);
		s3.setElement(5, 2, -3 * deltaW2 - deltaU2 - deltaV2);
		s3.setElement(5, 3, 2 * deltaU * deltaW);
		s3.setElement(5, 4, 2 * deltaV * deltaW);
		s3.setElement(5, 5, 3 * deltaW2 + deltaU2 + deltaV2);
		s3.scale(factor3);
		
		IMatrix mat = new IMatrix(6, 6);
		mat.setZero();
		mat.add(ke, kg);
		mat.add(s1);
		mat.add(s2);
		mat.add(s3);
		
		return mat;
	}

	/** {@inheritDoc} */
	@Override
	public IVector getLocalInternalForceVector(double[] properties, IVector prevU, IVector u, IVector prevF, IVector f) {

		IVector f1 = new IVector(6);
		double l = properties [0];
		double e = properties[1];
		double a = properties[7];
		double deltaU = u.getElement(3) - u.getElement(0);
		double deltaV = u.getElement(4) - u.getElement(1);
		double deltaW = u.getElement(5) - u.getElement(2);
		double fxb = e * a * deltaU / l + (0.5 * e * a * (deltaU * deltaU / (l * l) + deltaV * deltaV / (l * l) + deltaW * deltaW / (l * l)));
		
		f1.setElement(0, -1 - deltaU / l);
		f1.setElement(1, -deltaV / l);
		f1.setElement(1, -deltaW / l);
		f1.setElement(3, 1 + deltaU / l);
		f1.setElement(4, deltaV / l);
		f1.setElement(5, deltaW / l);
		
		f1.scale(fxb);
		
		return f1;
	}

	/** {@inheritDoc} */
	@Override
	public IVector getLocalSectionForces(double x, IVector ifs, ArrayList<PointValues> pfs, ArrayList<PointValueArray> lfs) {
		//Adding the initial node forces
		double fx = ifs.getElement(0);
		double fy = ifs.getElement(1);
		double fz = ifs.getElement(2);
		
		//Adding the point loads
		for (int i = 0; i < pfs.size(); i++) {
			PointValues pointForce = pfs.get(i);
			double xP = pointForce.getPoint().getX();
			if (xP < x) {
				fx += pointForce.getDoublePointValue(0);
				fy += pointForce.getDoublePointValue(1);
				fz += pointForce.getDoublePointValue(2);
			}
		}
		
		//Adding the line loads (only linear)
		for (int i = 0; i < lfs.size(); i++) {
			PointValueArray  lineForces = lfs.get(i);
			PointValues pointForceA = lineForces.getPointValuesArray().get(0);
			double xA = pointForceA.getPoint().getX();
			if (xA < x) {
				PointValues pointForceB = lineForces.getPointValuesArray().get(1);
				double xB = pointForceB.getPoint().getX();
				double dX =  xB - xA;
				if (xB > x) {
					dX = x - xA;
				}
				
				double dfx = (pointForceB.getDoublePointValue(0) -  pointForceA.getDoublePointValue(0)) * dX / (xB - xA);
				double dfy = (pointForceB.getDoublePointValue(1) -  pointForceA.getDoublePointValue(1)) * dX / (xB - xA);
				double dfz = (pointForceB.getDoublePointValue(2) -  pointForceA.getDoublePointValue(2)) * dX / (xB - xA);
				fx += pointForceA.getDoublePointValue(0) * dX + dfx * dX / 2.0;
				fy += pointForceA.getDoublePointValue(1) * dX + dfy * dX / 2.0;
				fz += pointForceA.getDoublePointValue(2) * dX + dfz * dX / 2.0;
			}
		}
		
		IVector f = new IVector(3);
		f.setElement(0, fx);
		f.setElement(1, fy);
		f.setElement(2, fz);
		f.scale(-1.0);
		return f;
	}

	/** {@inheritDoc} */
	@Override
	public PointValues getLocalSectionDisplacements(double dx, PointValues fa, PointValues fb, IVector dn, PointValues da, double[] ps) {
		//forces at section A
		double fxA = fa.getDoublePointValue(0);
		
		//forces at section B
		double fxB = fb.getDoublePointValue(0);
		
		//displacements at section A
		double dxA = da.getDoublePointValue(0);
		double dyA = da.getDoublePointValue(1);
		double dzA = da.getDoublePointValue(2);
		double ryA = da.getDoublePointValue(3);
		double rzA = da.getDoublePointValue(4);
		
		//section and material properties
		double l =  ps[0];
		double e  = ps[1];
		double a  = ps[7];
	    
		//nodal local displacements
		double d1y = dn.getElement(1);
		double d1z = dn.getElement(2);
		double d2y = dn.getElement(4);
		double d2z = dn.getElement(5);
		
	    //incremental displacements
		double dDx = ((fxA + fxB) / (2.0 * e * a)) * dx;
		double dDy = rzA * dx;
		double dDz = ryA * dx;
		
		//rigid body rotations
		double ry = (d2z - d1z) / l;
		double rz = (d2y - d1y) / l;
		
		//Total displacements at section B
		DoublePointValues dB = new DoublePointValues();
		dB.addDoublePointValue(0, dxA + dDx);
		dB.addDoublePointValue(1, dyA + dDy);
		dB.addDoublePointValue(2, dzA + dDz);
		dB.addDoublePointValue(3, ry);
		dB.addDoublePointValue(4, rz);
		return dB;
	}
	
	/** {@inheritDoc} */
	@Override
	public Increment getDeformedShape(HashMap<String, ArrayList<IPoint3d>> displacementDiagrams) {
		ArrayList<IPoint3d> dx = (ArrayList<IPoint3d>) displacementDiagrams.get("Dx");
		ArrayList<IPoint3d> dy = (ArrayList<IPoint3d>) displacementDiagrams.get("Dy");
		ArrayList<IPoint3d> dz = (ArrayList<IPoint3d>) displacementDiagrams.get("Dz");
		ArrayList<IPoint3d> points = new ArrayList<IPoint3d>();
		ArrayList<IPoint3d> delta = new ArrayList<IPoint3d>();
		for (int i = 0; i < dy.size(); i++) {
			IPoint3d pd = new IPoint3d(dx.get(i).getY(), dy.get(i).getY(), dz.get(i).getY());
			IPoint3d po = new IPoint3d(dx.get(i).getX(), 0.0, 0.0);
			delta.add(pd);
			points.add(po);
		}
		Increment deform = new Increment("DeformedShape", points, delta);

		return deform;
	}
	
}
