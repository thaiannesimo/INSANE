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
 * @author Flavio Fonseca, Roque Pitangueira, Jamile Fuina
 * @since September 2003, last modified June 2008
 */
public class PlaneTruss extends FrameElmAnalysis {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs a new PlaneTruss.
	 */
	public PlaneTruss() {
	}

	/** {@inheritDoc} */
	@Override
	public int getDominion() {
		return 2;
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
		IMatrix b = new IMatrix(2, 4);
		b.setElement(0, 0, d.getElement(0, 0));
		b.setElement(1, 1, d.getElement(0, 0));
		b.setElement(0, 2, d.getElement(3, 0));
		b.setElement(1, 3, d.getElement(3, 0));
		return b;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getDualInternalVariablesOperator(IMatrix e) {
		IMatrix d = new IMatrix(2, 2);
		d.setElement(0, 0, e.getElement(0, 0));
		d.setElement(1, 1, e.getElement(0, 0));
		return d;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix modifyDualInternalVariablesOperator(IMatrix e, GeometricProperties gps) {
		e.setElement(0, 0, e.getElement(0, 0) * gps.getArea());
		e.setElement(1, 1, e.getElement(1, 1) * gps.getArea());
		return e;
	}

	/** {@inheritDoc} */
	@Override
	public IVector modifyDualInternalVariablesVector(IVector s, GeometricProperties gps) {
		s.setElement(0, s.getElement(0) * gps.getArea());
		s.setElement(1, s.getElement(1) * gps.getArea());
		return s;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getStateVariablesOperator(IMatrix n2, IVector n1, IMatrix c) {
		if (n2 == null) {
			n2 = new IMatrix(2, 1);
		}

		IMatrix n = new IMatrix(2, 4);
		n.setZero();
		n.setElement(0, 0, n1.getElement(0));
		n.setElement(1, 1, n1.getElement(0));
		n.setElement(0, 2, n1.getElement(3));
		n.setElement(1, 3, n1.getElement(3));
		return (n);
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfInternalVariables() {
		return 2;
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfDualInternalVariables() {
		return 2;
	}

	/** {@inheritDoc} */
	@Override
	public String[] getInternalVariablesLabels() {
		//EPSILONa, GAMAy
		String[] dLabels = {"\u03b5a", "\u03b3y"};
		return dLabels;
	}

	/** {@inheritDoc} */
	@Override
	public String[] getDualInternalVariablesLabels() {
		String[] dLabels = {"Nx", "Vy"};
		return dLabels;
	}

	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return "PlaneTruss";
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {

		//Calculating element length, cos and sin
		IPoint3d point1 = new IPoint3d(cN.getElement(0, 0), cN.getElement(0, 1));
		IPoint3d point2 = new IPoint3d(cN.getElement(1, 0), cN.getElement(1, 1));
		double l = point1.distance(point2);
		double sin = (cN.getElement(1, 1) - cN.getElement(0, 1)) / l;
		double cos = (cN.getElement(1, 0) - cN.getElement(0, 0)) / l;

		//"Default" transformation matrix
		IMatrix t = new IMatrix(4, 4);
		t.setElement(0, 0, cos);
		t.setElement(0, 1, sin);
		t.setElement(1, 0, -sin);
		t.setElement(1, 1, cos);
		t.setElement(2, 2, cos);
		t.setElement(2, 3, sin);
		t.setElement(3, 2, -sin);
		t.setElement(3, 3, cos);

		return t;
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix getRotationMatrix(IMatrix dl, IMatrix cN) {
		//Calculating element length, cos and sin
		IPoint3d point1 = new IPoint3d(cN.getElement(0, 0), cN.getElement(0, 1), cN.getElement(0, 2));
		IPoint3d point2 = new IPoint3d(cN.getElement(1, 0), cN.getElement(1, 1), cN.getElement(1, 2));
		double l = point1.distance(point2);
		double sin = (cN.getElement(1, 1) - cN.getElement(0, 1)) / l;
		double cos = (cN.getElement(1, 0) - cN.getElement(0, 0)) / l;

		//"Default" transformation matrix
		IMatrix t = new IMatrix(3, 3);
		t.setElement(0, 0, cos);
		t.setElement(0, 1, sin);
		t.setElement(1, 0, -sin);
		t.setElement(1, 1, cos);
		t.setElement(2, 2, 1);

		return t;
	}

	/** {@inheritDoc} */
	@Override
	public double[] getSpaceAngles(IMatrix dl, IMatrix cN) {
		double[] angles = { 0, 0, 0 };
		//Calculating element length, cos and sin
		IPoint3d point1 = new IPoint3d(cN.getElement(0, 0), cN.getElement(0, 1), cN.getElement(0, 2));
		IPoint3d point2 = new IPoint3d(cN.getElement(1, 0), cN.getElement(1, 1), cN.getElement(1, 2));
		//double l = point1.distance(point2);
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
		
		angles[0] = 0.0;
		angles[1] = 0.0;
		if (vy > 0.0 && vx < 0.0) {
			angles[2] = (Math.PI / 2.0) + Math.atan(Math.abs(vx / vy));
		} else if (vy < 0.0 && vx < 0.0) {
			angles[2] = Math.PI + Math.atan(Math.abs(vy / vx));
		} else if (vy < 0.0 && vx > 0.0) {
			angles[2] = 3.0 * (Math.PI / 2.0) + Math.atan(Math.abs(vx / vy));
		} else if (vx > 0.0 && vy == 0.0) {
			angles[2] = 0.0;
		} else if (vx < 0.0 && vy == 0.0) {
			angles[2] =  Math.PI;
		} else if (vy > 0.0 && vx == 0.0) {
			angles[2] = Math.PI / 2.0;
		} else if (vy < 0.0 && vx == 0.0) {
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
		} else {
			return -1;
		}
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
	public int getNumberOfDOF(int n) {
		return 2 * n;
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix getLocalStiffnessMatrix(double[] properties) {
		IMatrix mat = new IMatrix(4, 4);
		mat.setZero();

		double l = properties [0];
		double e = properties[1];
		double a = properties[7];

		//Setting the value of factor = (A*E/L)
		double factor = a * e / l;

		//Setting the value of the matrix
		mat.setElement(0, 0, factor);
		mat.setElement(0, 2, -factor);
		mat.setElement(2, 0, -factor);
		mat.setElement(2, 2, factor);

		return (mat);
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getLocalMassMatrix(double[] properties) {
		IMatrix mat = new IMatrix(4, 4);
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

		mat.setElement(0, 2, factor);
		mat.setElement(1, 3, factor);
		mat.setElement(2, 0, factor);
		mat.setElement(3, 1, factor);

		return (mat);
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getLocalDampingMatrix(double[] properties) {
		IMatrix mat = new IMatrix(4, 4);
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

		mat.setElement(0, 2, factor);
		mat.setElement(1, 3, factor);
		mat.setElement(2, 0, factor);
		mat.setElement(3, 1, factor);

		return (mat);
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix nodalRotationMatrix(double angle1, double angle2) {
		IMatrix mat = new IMatrix(4, 4);
		double ia = angle1 * Math.PI / 180;
		double fa = angle2 * Math.PI / 180;
		mat.setElement(0, 0, Math.cos(ia));
		mat.setElement(0, 1, Math.sin(ia));
		mat.setElement(1, 0, -Math.sin(ia));
		mat.setElement(1, 1, Math.cos(ia));
		mat.setElement(2, 2, Math.cos(fa));
		mat.setElement(2, 3, Math.sin(fa));
		mat.setElement(3, 2, -Math.sin(fa));
		mat.setElement(3, 3, Math.cos(fa));
		return (mat);
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getLocalGeoNonLinearStiffnessMatrix(double[] properties, IVector u, IVector f) {
		
		IMatrix ke = new IMatrix(4, 4);
		IMatrix kg = new IMatrix(4, 4);
		IMatrix s1 = new IMatrix(4, 4);
		IMatrix s2 = new IMatrix(4, 4);
		IMatrix s3 = new IMatrix(4, 4);
		ke.setZero();
		kg.setZero();
		s1.setZero();
		s2.setZero();
		s3.setZero();
		
		double l = properties [0];
		double e = properties[1];
		double a = properties[7];

		double deltaU = u.getElement(2) - u.getElement(0);
		double deltaV = u.getElement(3) - u.getElement(1);
		double deltaU2 = deltaU * deltaU;
		double deltaV2 = deltaV * deltaV;
		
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
		ke.setElement(0, 2, -factor);
		ke.setElement(2, 0, -factor);
		ke.setElement(2, 2, factor);

		//Setting the value of kg
		kg.setElement(0, 0, factor1);
		kg.setElement(0, 2, -factor1);
		kg.setElement(1, 1, factor1);
		kg.setElement(1, 3, -factor1);
		kg.setElement(2, 0, -factor1);
		kg.setElement(2, 2, factor1);
		kg.setElement(3, 1, -factor1);
		kg.setElement(3, 3, factor1);
		
		//Setting the value of s1
		s1.setElement(0, 0, deltaU);
		s1.setElement(0, 1, deltaV);
		s1.setElement(0, 2, -deltaU);
		s1.setElement(0, 3, -deltaV);
		s1.setElement(2, 0, -deltaU);
		s1.setElement(2, 1, -deltaV);
		s1.setElement(2, 2, deltaU);
		s1.setElement(2, 3, deltaV);
		s1.scale(factor2);
		
		//Setting the value of s2
		s2.setElement(0, 0, 2 * deltaU);
		s2.setElement(0, 2, -2 * deltaU);
		s2.setElement(1, 0, deltaV);
		s2.setElement(1, 1, deltaU);
		s2.setElement(1, 2, -deltaV);
		s2.setElement(1, 3, -deltaU);
		s2.setElement(2, 0, -2 * deltaU);
		s2.setElement(2, 2, 2 * deltaU);
		s2.setElement(3, 0, -deltaV);
		s2.setElement(3, 1, -deltaU);
		s2.setElement(3, 2, deltaV);
		s2.setElement(3, 3, deltaU);
		s2.scale(factor2);
		
		//Setting the value of s3
		s3.setElement(0, 0, 3 * deltaU2 + deltaV2);
		s3.setElement(0, 1, 2 * deltaU * deltaV);
		s3.setElement(0, 2, -3 * deltaU2 - deltaV2);
		s3.setElement(0, 3, -2 * deltaU * deltaV);
		s3.setElement(1, 0, 2 * deltaU * deltaV);
		s3.setElement(1, 1, 3 * deltaV2 + deltaU2);
		s3.setElement(1, 2, -2 * deltaU * deltaV);
		s3.setElement(1, 3, -3 * deltaV2 - deltaU2);
		s3.setElement(2, 0, -3 * deltaU2 - deltaV2);
		s3.setElement(2, 1, -2 * deltaU * deltaV);
		s3.setElement(2, 2, 3 * deltaU2 + deltaV2);
		s3.setElement(2, 3, 2 * deltaU * deltaV);
		s3.setElement(3, 0, -2 * deltaU * deltaV);
		s3.setElement(3, 1, -3 * deltaV2 - deltaU2);
		s3.setElement(3, 2, 2 * deltaU * deltaV);
		s3.setElement(3, 3, 3 * deltaV2 + deltaU2);
		s3.scale(factor3);
		
		IMatrix mat = new IMatrix(4, 4);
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
		
		IVector f1 = new IVector(4);
		double l = properties [0];
		double e = properties[1];
		double a = properties[7];
		double deltaU = u.getElement(2) - u.getElement(0);
		double deltaV = u.getElement(3) - u.getElement(1);
		double fxb = e * a * deltaU / l + (0.5 * e * a * (deltaU * deltaU / (l * l) + deltaV * deltaV / (l * l)));
		
		f1.setElement(0, -1 - deltaU / l);
		f1.setElement(1, -deltaV / l);
		f1.setElement(2, 1 + deltaU / l);
		f1.setElement(3, deltaV / l);
		
		f1.scale(fxb);
		
		return f1;
	}

	/** {@inheritDoc} */
	@Override
	public IVector getLocalSectionForces(double x, IVector ifs, ArrayList<PointValues> pfs, ArrayList<PointValueArray> lfs) {
		//Adding the initial node forces
		double fx = ifs.getElement(0);
		double fy = ifs.getElement(1);
		
		//Adding the point loads
		for (int i = 0; i < pfs.size(); i++) {
			PointValues pointForce = pfs.get(i);
			double xP = pointForce.getPoint().getX();
			if (xP < x) {
				fx += pointForce.getDoublePointValue(0);
				fy += pointForce.getDoublePointValue(1);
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
				fx += pointForceA.getDoublePointValue(0) * dX + dfx * dX / 2.0;
				fy += pointForceA.getDoublePointValue(1) * dX + dfy * dX / 2.0;
			}
		}
		
		IVector f = new IVector(2);
		f.setElement(0, fx);
		f.setElement(1, fy);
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
		//double rzA = da.getDoublePointValue(2);
		
		//section and material properties
		double l =  ps[0];
		double e  = ps[1];
		double a  = ps[7];
	    
		//nodal local displacements
		double d1y = dn.getElement(1);
		double d2y = dn.getElement(3);
		
		//rigid body rotations
		double rz = (d2y - d1y) / l;
	    //incremental displacements
		double dDx = ((fxA + fxB) / (2.0 * e * a)) * dx;
		double dDy = rz * dx;
		
		
		
		//Total displacements at section B
		DoublePointValues dB = new DoublePointValues();
		dB.addDoublePointValue(0, dxA + dDx);
		dB.addDoublePointValue(1, dyA + dDy);
		//dB.addDoublePointValue(2, rz);
		return dB;
	}

	/** {@inheritDoc} */
	@Override
	public Increment getDeformedShape(HashMap<String, ArrayList<IPoint3d>> displacementDiagrams) {
		ArrayList<IPoint3d> dx = (ArrayList<IPoint3d>) displacementDiagrams.get("Dx");
		ArrayList<IPoint3d> dy = (ArrayList<IPoint3d>) displacementDiagrams.get("Dy");
		ArrayList<IPoint3d> points = new ArrayList<IPoint3d>();
		ArrayList<IPoint3d> delta = new ArrayList<IPoint3d>();
		for (int i = 0; i < dy.size(); i++) {
			IPoint3d pd = new IPoint3d(dx.get(i).getY(), dy.get(i).getY(), 0.0);
			IPoint3d po = new IPoint3d(dx.get(i).getX(), 0.0, 0.0);
			delta.add(pd);
			points.add(po);
		}
		Increment deform = new Increment("DeformedShape", points, delta);

		return deform;
	}
	
}
