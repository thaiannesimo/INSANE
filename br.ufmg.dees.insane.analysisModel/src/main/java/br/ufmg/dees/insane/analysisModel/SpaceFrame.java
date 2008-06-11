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
 * A class representing a SpaceFrame analysis model of a FrameElement.
 *
 * @author Flavio Fonseca, Roque Pitangueira, Samuel Penna
 * @since September 2003, last modified October 2007
 */
public class SpaceFrame extends FrameElmAnalysis {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs a new SpaceFrame.
	 */
	public SpaceFrame() {
	}

	/** {@inheritDoc} */
	@Override
	public int getDominion() {
		return 3;
	}
	
	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return "SpaceFrame";
	}

	/** {@inheritDoc} */
	@Override
	public String[] getInternalVariablesLabels() {
		//EPSILONa, GAMAy, GAMAz, PSIx, KAPAy, KAPAz
		String[] dLabels = {"\u03b5a", "\u03b3y", "\u03b3z", "\u03c8x", "\u03bay", "\u03baz"};
		return dLabels;
	}

	/** {@inheritDoc} */
	@Override
	public String[] getDualInternalVariablesLabels() {
		String[] dLabels = {"Nx", "Vy", "Vz", "Tx", "My", "Mz"};
		return dLabels;
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfInternalVariables() {
		return 6;
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfDualInternalVariables() {
		return 6;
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
	public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
		IMatrix b = new IMatrix(6, 12);

		b.setElement(0, 0, d.getElement(0, 0));
		b.setElement(0, 6, d.getElement(3, 0));

		b.setElement(1, 1, d.getElement(1, 0));
		b.setElement(1, 5, d.getElement(2, 0));
		b.setElement(1, 7, d.getElement(4, 0));
		b.setElement(1, 11, d.getElement(5, 0));

		b.setElement(2, 2, -d.getElement(1, 0));
		b.setElement(2, 4, d.getElement(2, 0));
		b.setElement(2, 8, -d.getElement(4, 0));
		b.setElement(2, 10, d.getElement(5, 0));

		b.setElement(3, 3, d.getElement(0, 0));
		b.setElement(3, 9, d.getElement(3, 0));

		b.setElement(4, 2, -d2.getElement(1, 0));
		b.setElement(4, 4, d2.getElement(2, 0));
		b.setElement(4, 8, -d2.getElement(4, 0));
		b.setElement(4, 10, d2.getElement(5, 0));

		b.setElement(5, 1, d2.getElement(1, 0));
		b.setElement(5, 5, d2.getElement(2, 0));
		b.setElement(5, 7, d2.getElement(4, 0));
		b.setElement(5, 11, d2.getElement(5, 0));

		return b;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getDualInternalVariablesOperator(IMatrix e) {
		IMatrix d = new IMatrix(6, 6);
		d.setElement(0, 0, e.getElement(0, 0));
		d.setElement(3, 3, e.getElement(3, 3));
		d.setElement(4, 4, e.getElement(0, 0));
		d.setElement(5, 5, e.getElement(0, 0));
		return d;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix modifyDualInternalVariablesOperator(IMatrix e, GeometricProperties gps) {
		e.setElement(0, 0, e.getElement(0, 0) * gps.getArea());
		e.setElement(3, 3, e.getElement(3, 3) * gps.getInertiaX());
		e.setElement(4, 4, e.getElement(4, 4) * gps.getInertiaY());
		e.setElement(4, 4, e.getElement(4, 4) * gps.getInertiaZ());
		return e;
	}

	/** {@inheritDoc} */
	@Override
	public IVector modifyDualInternalVariablesVector(IVector s, GeometricProperties gps) {
		s.setElement(0, s.getElement(0) * gps.getArea());
		s.setElement(1, 0);
		s.setElement(2, 0);
		s.setElement(3, s.getElement(3) * gps.getInertiaX());
		s.setElement(4, s.getElement(4) * gps.getInertiaY());
		s.setElement(5, s.getElement(5) * gps.getInertiaZ());
		return s;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getStateVariablesOperator(IMatrix n2, IVector n1, IMatrix c) {
		if (n2 == null) {
			n2 = new IMatrix(6, 1);
		}
		IMatrix n = new IMatrix(6, 12);
		n.setZero();
		n.setElement(0, 0, n1.getElement(0));
		n.setElement(1, 1, n1.getElement(1));
		n.setElement(2, 2, n1.getElement(1));
		n.setElement(1, 5, n1.getElement(2));
		n.setElement(2, 4, n1.getElement(2));
		n.setElement(3, 3, n1.getElement(0));
		n.setElement(4, 2, n2.getElement(1, 0));
		n.setElement(5, 1, n2.getElement(1, 0));
		n.setElement(4, 4, n2.getElement(2, 0));
		n.setElement(5, 5, n2.getElement(2, 0));
		n.setElement(0, 6, n1.getElement(3));
		n.setElement(1, 7, n1.getElement(4));
		n.setElement(2, 8, n1.getElement(4));
		n.setElement(2, 10, n1.getElement(5));
		n.setElement(1, 11, n1.getElement(5));
		n.setElement(3, 9, n1.getElement(3));
		n.setElement(4, 8, n2.getElement(4, 0));
		n.setElement(5, 7, n2.getElement(4, 0));
		n.setElement(4, 10, -n2.getElement(5, 0));
		n.setElement(5, 11, n2.getElement(5, 0));
		return (n);
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
		IMatrix mat = new IMatrix(12, 12);
		mat.setZero();
		IMatrix aux = new IMatrix(3, 3);
		aux.setZero();
		IPoint3d point1 = new IPoint3d(cN.getElement(0, 0), cN.getElement(0, 1), cN.getElement(0, 2));
		IPoint3d point2 = new IPoint3d(cN.getElement(1, 0), cN.getElement(1, 1), cN.getElement(1, 2));
		double lenght = point1.distance(point2);

		//Setting the value of the variable l, m, n and d
		double l = (point2.getX() - point1.getX()) / lenght;
		double m = (point2.getY() - point1.getY()) / lenght;
		double n = (point2.getZ() - point1.getZ()) / lenght;
		double d = Math.sqrt(Math.pow(l, 2) + Math.pow(m, 2));

		//Setting the value of the matrix for an element whose local x axis is not parallel to the global z axis
		if (n != 1 && n != -1) {
			//Setting the value of the aux matrix
			aux.setElement(0, 0, l);
			aux.setElement(0, 1, m);
			aux.setElement(0, 2, n);
			aux.setElement(1, 0, -m / d);
			aux.setElement(1, 1, l / d);
			aux.setElement(2, 0, -l * n / d);
			aux.setElement(2, 1, -m * n / d);
			aux.setElement(2, 2, d);

			//Inserting the aux matrix at the postions (0,0), (3,3), (6,6) and (9,9) of the matrix
			aux.copySubMatrix(0, 0, 3, 3, 0, 0, mat);
			aux.copySubMatrix(0, 0, 3, 3, 3, 3, mat);
			aux.copySubMatrix(0, 0, 3, 3, 6, 6, mat);
			aux.copySubMatrix(0, 0, 3, 3, 9, 9, mat);
		
		//Setting the value of the matrix for an element whose positive local x axis is parallel to the global positive z axis
		} else if (n == 1) {
			//Setting the value of the aux matrix
			aux.setElement(0, 2, 1);
			aux.setElement(1, 1, 1);
			aux.setElement(2, 0, -1);

			//Inserting the aux matrix at the postions (0,0), (3,3), (6,6) and (9,9) of the matrix
			aux.copySubMatrix(0, 0, 3, 3, 0, 0, mat);
			aux.copySubMatrix(0, 0, 3, 3, 3, 3, mat);
			aux.copySubMatrix(0, 0, 3, 3, 6, 6, mat);
			aux.copySubMatrix(0, 0, 3, 3, 9, 9, mat);
		
		//Setting the value of the matrix for an element whose positive local x axis opposites the global positive z axis
		} else {
			//Setting the value of the aux matrix
			aux.setElement(0, 2, -1);
			aux.setElement(1, 1, 1);
			aux.setElement(2, 0, 1);

			//Inserting the aux matrix at the postions (0,0), (3,3), (6,6) and (9,9) of the matrix
			aux.copySubMatrix(0, 0, 3, 3, 0, 0, mat);
			aux.copySubMatrix(0, 0, 3, 3, 3, 3, mat);
			aux.copySubMatrix(0, 0, 3, 3, 6, 6, mat);
			aux.copySubMatrix(0, 0, 3, 3, 9, 9, mat);
		}

		return (mat);

	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getRotationMatrix(IMatrix dl, IMatrix cN) {
		IPoint3d point1 = new IPoint3d(cN.getElement(0, 0), cN.getElement(0, 1), cN.getElement(0, 2));
		IPoint3d point2 = new IPoint3d(cN.getElement(1, 0), cN.getElement(1, 1), cN.getElement(1, 2));
		double lenght = point1.distance(point2);

		//Setting the value of the variable l, m, n and d
		double l = (point2.getX() - point1.getX()) / lenght;
		double m = (point2.getY() - point1.getY()) / lenght;
		double n = (point2.getZ() - point1.getZ()) / lenght;
		double d = Math.sqrt(Math.pow(l, 2) + Math.pow(m, 2));

		IMatrix r = new IMatrix(3, 3);
		r.setZero();

		//Setting the value of the matrix for an element whose local x axis is not parallel to the global z axis
		if (n != 1 && n != -1) {
			r.setElement(0, 0, l);
			r.setElement(0, 1, m);
			r.setElement(0, 2, n);
			r.setElement(1, 0, -m / d);
			r.setElement(1, 1, l / d);
			r.setElement(2, 0, -l * n / d);
			r.setElement(2, 1, -m * n / d);
			r.setElement(2, 2, d);
		
		//Setting the value of the matrix for an element whose positive local x axis is parallel to the global positive z axis
		} else if (n == 1) {
			//Setting the value of the aux matrix
			r.setElement(0, 2, 1);
			r.setElement(1, 1, 1);
			r.setElement(2, 0, -1);
		//Setting the value of the matrix for an element whose positive local x axis opposites the global positive z axis
		} else {
			//Setting the value of the aux matrix
			r.setElement(0, 2, -1);
			r.setElement(1, 1, 1);
			r.setElement(2, 0, 1);
		}

		return (r);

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
		
		if (vz == 0) {
			// In XY plane
			angles[0] = 0;
			angles[1] = 0;
			if (vy > 0 && vx < 0) {
				angles[2] = (Math.PI / 2.0) + Math.atan(Math.abs(vx / vy));
			} else if (vy < 0 && vx < 0) {
				angles[2] = Math.PI + Math.atan(Math.abs(vy / vx));
			} else if (vy < 0 && vx > 0) {
				angles[2] = 3.0 * (Math.PI / 2.0) + Math.atan(Math.abs(vx / vy));
			} else {
				angles[2] = Math.atan(vy / vx);
			}
		} else if (vy == 0) {
			// In XZ plane
			angles[0] = 0;
			if (vz > 0.0 && vx < 0.0) {
				angles[1] = Math.PI + Math.atan(Math.abs(vz / vx));
			} else if (vz < 0.0 && vx < 0.0) {
				angles[1] = (Math.PI / 2.0) + Math.atan(Math.abs(vz / vx));
			} else if (vz < 0.0 && vx > 0.0) {
				angles[1] = Math.atan(Math.abs(vz / vx));
			} else if (vx > 0.0 && vz == 0.0) {
				angles[1] = 0.0;
			} else if (vx < 0.0 && vz == 0.0) {
				angles[1] = Math.PI;
			} else if (vz < 0.0 && vx == 0.0) {
				angles[1] = (Math.PI / 2.0);
			} else if (vz > 0.0 && vx == 0.0) {
				angles[1] =  3.0 * (Math.PI / 2.0);
			} else {
				angles[1] = 3.0 * (Math.PI / 2.0) + Math.atan(vx / vz);
			}
			angles[2] = 0;
		} else if (vx == 0) {
			//In ZY plane
			if (vy > 0 && vz < 0) {
				angles[0] = 3.0 * (Math.PI / 2.0) + Math.atan(Math.abs(vy / vz));
			} else if (vy < 0 && vz < 0) {
				angles[0] = Math.PI + Math.atan(Math.abs(vz / vy));
			} else if (vy < 0 && vz > 0) {
				angles[0] = (Math.PI / 2.0) + Math.atan(Math.abs(vy / vz));
			} else {
				angles[0] = Math.atan(vz / vy);
			}
			angles[1] = 0;
			angles[2] = 0;
			
		} else {
			//in the space
			//In ZY plane
			if (vy > 0 && vz < 0) {
				angles[0] = 3.0 * (Math.PI / 2.0) + Math.atan(Math.abs(vy / vz));
			} else if (vy < 0 && vz < 0) {
				angles[0] = Math.PI + Math.atan(Math.abs(vz / vy));
			} else if (vy < 0 && vz > 0) {
				angles[0] = (Math.PI / 2.0) + Math.atan(Math.abs(vy / vz));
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
			} else {
				angles[2] = Math.atan(vy / vx);
			}
 		}
		
		return angles;
	}
	
	
//	/** {@inheritDoc} */
//	@Override
//	public double[] getSpaceAngles(IMatrix dl, IMatrix cN) {
//		double[] angles = { 0, 0, 0 };
//		IPoint3d point1 = new IPoint3d(cN.getElement(0, 0), cN.getElement(0, 1), cN.getElement(0, 2));
//		IPoint3d point2 = new IPoint3d(cN.getElement(1, 0), cN.getElement(1, 1), cN.getElement(1, 2));
//		double vx = point2.getX() - point1.getX();
//		double vy = point2.getY() - point1.getY();
//		double vz = point2.getZ() - point1.getZ();
//
//		double tol = 0.0000001;
//		if (Math.abs(vx) < tol) {
//			vx = 0.0;
//		}
//		if (Math.abs(vy) < tol) {
//			vy = 0.0;
//		}
//		if (Math.abs(vz) < tol) {
//			vz = 0.0;
//		}
//			
////		// in the space
////		// In ZY plane
////		if (vy > 0 && vz < 0) {
////			angles[0] = 3.0 * (Math.PI / 2.0) + Math.atan(Math.abs(vy / vz));
////		} else if (vy < 0 && vz < 0) {
////			angles[0] = Math.PI + Math.atan(Math.abs(vz / vy));
////		} else if (vy < 0 && vz > 0) {
////			angles[0] = (Math.PI / 2.0) + Math.atan(Math.abs(vy / vz));
////		} else if (vy > 0.0 && vz == 0.0) {
////			angles[0] = 0.0;
////		} else if (vy < 0.0 && vz == 0.0) {
////			angles[0] = Math.PI;
////		} else if (vz > 0.0 && vy == 0.0) {
////			angles[0] = (Math.PI / 2.0);
////		} else if (vz < 0.0 && vy == 0.0) {
////			angles[0] = 3.0 * (Math.PI / 2.0);
////		} else {
////			angles[0] = Math.atan(vz / vy);
////		}
////
////		// In XZ plane
////		if (vz > 0 && vx < 0) {
////			angles[1] = Math.PI + Math.atan(Math.abs(vz / vx));
////		} else if (vz < 0 && vx < 0) {
////			angles[1] = (Math.PI / 2.0) + Math.atan(Math.abs(vx / vz));
////		} else if (vz < 0 && vx > 0) {
////			angles[1] = Math.atan(Math.abs(vz / vx));
////		} else if (vx > 0.0 && vz == 0.0) {
////			angles[1] = 0.0;
////		} else if (vx < 0.0 && vz == 0.0) {
////			angles[1] = Math.PI;
////		} else if (vz < 0.0 && vx == 0.0) {
////			angles[1] = Math.PI / 2.0;
////		} else if (vz > 0.0 && vx == 0.0) {
////			angles[1] = 3.0 * (Math.PI / 2.0);
////		} else {
////			angles[1] = 3.0 * (Math.PI / 2.0) + Math.atan(vx / vz);
////		}
////
////		// In XY plane
////		if (vy > 0 && vx < 0) {
////			angles[2] = (Math.PI / 2.0) + Math.atan(Math.abs(vx / vy));
////		} else if (vy < 0 && vx < 0) {
////			angles[2] = Math.PI + Math.atan(Math.abs(vy / vx));
////		} else if (vy < 0 && vx > 0) {
////			angles[2] = 3.0 * (Math.PI / 2.0) + Math.atan(Math.abs(vx / vy));
////		} else if (vx > 0 && vy == 0.0) {
////			angles[2] = 0.0;
////		} else if (vx < 0 && vy == 0.0) {
////			angles[2] = Math.PI;
////		} else if (vy > 0 && vx == 0.0) {
////			angles[2] = Math.PI / 2.0;
////		} else if (vy < 0 && vx == 0.0) {
////			angles[2] = 3.0 * (Math.PI / 2.0);
////		} else {
////			angles[2] = Math.atan(vy / vx);
////		}
//		
//		//in the space
////		//In ZY plane
//		if (vy > 0 && vz < 0) {
//			angles[0] = 3.0 * (Math.PI / 2.0) + Math.atan(Math.abs(vy / vz));
//		} else if (vy < 0 && vz < 0) {
//			angles[0] = Math.PI + Math.atan(Math.abs(vz / vy));
//		} else if (vy < 0 && vz > 0) {
//			angles[0] = (Math.PI / 2.0) + Math.atan(Math.abs(vy / vz));
//		} else {
//			angles[0] = Math.atan(vz / vy);
//		}
//
//		// In XZ plane
//		if (vz > 0 && vx < 0) {
//			angles[1] = Math.PI + Math.atan(Math.abs(vz / vx));
//		} else if (vz < 0 && vx < 0) {
//			angles[1] = (Math.PI / 2.0) + Math.atan(Math.abs(vx / vz));
//		} else if (vz < 0 && vx > 0) {
//			angles[1] = Math.atan(Math.abs(vz / vx));
//		} else {
//			angles[1] = 3.0 * (Math.PI / 2.0) + Math.atan(vx / vz);
//		}
//
//		// In XY plane
//		if (vy > 0 && vx < 0) {
//			angles[2] = (Math.PI / 2.0) + Math.atan(Math.abs(vx / vy));
//		} else if (vy < 0 && vx < 0) {
//			angles[2] = Math.PI + Math.atan(Math.abs(vy / vx));
//		} else if (vy < 0 && vx > 0) {
//			angles[2] = 3.0 * (Math.PI / 2.0) + Math.atan(Math.abs(vx / vy));
//		} else {
//			angles[2] = Math.atan(vy / vx);
//		}
//		
//		return angles;
//	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix getLocalStiffnessMatrix(double[] properties) {
		IMatrix mat = new IMatrix(12, 12);
		mat.setZero();

		double l = properties [0];
		double e = properties[1];
		double g = properties[2];
		double ix = properties[4];
		double iy = properties[5];
		double iz = properties[6];
		double a = properties[7];

		//Setting the value of ae = (A*E)
		double ae = a * e;
		//Setting the value of gj = (G*Ix)
		double gj = g * ix;
		//Setting the value of eiz = (E*Iz)
		double eiz = e * iz;
		//Setting the value of eiy = (E*Iy)
		double eiy = e * iy;
		//Setting the value of l3 = l^3 and l2 = l^2
		double l3 = Math.pow(l, 3);
		double l2 = Math.pow(l, 2);

		//Setting the value of the upper triangular part of the matrix
		mat.setElement(0, 0, ae / l);
		mat.setElement(0, 6, -ae / l);

		mat.setElement(1, 1, 12 * eiz / l3);
		mat.setElement(1, 5, 6 * eiz / l2);
		mat.setElement(1, 7, -12 * eiz / l3);
		mat.setElement(1, 11, 6 * eiz / l2);

		mat.setElement(2, 2, 12 * eiy / l3);
		mat.setElement(2, 4, -6 * eiy / l2);
		mat.setElement(2, 8, -12 * eiy / l3);
		mat.setElement(2, 10, -6 * eiy / l2);

		mat.setElement(3, 3, gj / l);
		mat.setElement(3, 9, -gj / l);

		mat.setElement(4, 4, 4 * eiy / l);
		mat.setElement(4, 8, 6 * eiy / l2);
		mat.setElement(4, 10, 2 * eiy / l);

		mat.setElement(5, 5, 4 * eiz / l);
		mat.setElement(5, 7, -6 * eiz / l2);
		mat.setElement(5, 11, 2 * eiz / l);

		mat.setElement(6, 6, ae / l);

		mat.setElement(7, 7, 12 * eiz / l3);
		mat.setElement(7, 11, -6 * eiz / l2);

		mat.setElement(8, 8, 12 * eiy / l3);
		mat.setElement(8, 10, 6 * eiy / l2);

		mat.setElement(9, 9, gj / l);

		mat.setElement(10, 10, 4 * eiy / l);

		mat.setElement(11, 11, 4 * e * iz / l);

		//Setting the value of the lower triangular part od the matrix (symmetry)
		for (int i = 0; i < 12; i++) {
			for (int j = 0; j < i; j++) {
				mat.setElement(i, j, mat.getElement(j, i));
			}
		}
		return (mat);
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getLocalMassMatrix(double[] properties) {
		IMatrix mat = new IMatrix(12, 12);
		mat.setZero();

		double l = properties [0];
		double ix = properties[4];
		double a = properties[7];
		double rho = properties[11];

		double rg = ix / a;

		//Setting the value of factor = (rho*A*L/420)
		double factor = rho * a * l / 420;

		//Setting the initial value of the lower triangular matrix
		mat.setElement(0, 0, 140);

		mat.setElement(1, 1, 156);
		mat.setElement(2, 2, 156);
		mat.setElement(3, 3, 140 * rg);

		mat.setElement(4, 2, -22 * l);
		mat.setElement(4, 4, 4 * l * l);

		mat.setElement(5, 1, 22 * l);
		mat.setElement(5, 5, 4 * l * l);

		mat.setElement(6, 0, 70);
		mat.setElement(6, 6, 140);

		mat.setElement(7, 1, 54);
		mat.setElement(7, 5, 13 * l);
		mat.setElement(7, 7, 156);

		mat.setElement(8, 2, 54);
		mat.setElement(8, 4, -13 * l);
		mat.setElement(8, 8, 156);

		mat.setElement(9, 3, 70 * rg);
		mat.setElement(9, 9, 140 * rg);

		mat.setElement(10, 2, 13 * l);
		mat.setElement(10, 4, -3 * l * l);
		mat.setElement(10, 8, 22 * l);
		mat.setElement(10, 10, 4 * l * l);

		mat.setElement(11, 1, -13 * l);
		mat.setElement(11, 5, -3 * l * l);
		mat.setElement(11, 7, -22 * l);
		mat.setElement(11, 11, 4 * l * l);

		//Multiplying the matrix by the factor
		for (int i = 0; i < 12; i++) {
			for (int j = 0; j <= i; j++) {
				mat.setElement(i, j, factor * mat.getElement(i, j));
			}
		}

		//Setting the value of the upper triangular part of the matrix (symmetry)
		for (int i = 0; i < 12; i++) {
			for (int j = 0; j < i; j++) {
				mat.setElement(j, i, mat.getElement(i, j));
			}
		}

		return (mat);
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getLocalDampingMatrix(double[] properties) {
		IMatrix mat = new IMatrix(12, 12);
		mat.setZero();

		double l = properties [0];
		double ix = properties[4];
		double a = properties[7];
		double damp = properties[12];

		double rg = ix / a;

		//Setting the value of factor = (damp*A*L/420)
		double factor = damp * a * l / 420;

		//Setting the initial value of the lower triangular matrix
		mat.setElement(0, 0, 140);

		mat.setElement(1, 1, 156);
		mat.setElement(2, 2, 156);
		mat.setElement(3, 3, 140 * rg);

		mat.setElement(4, 2, -22 * l);
		mat.setElement(4, 4, 4 * l * l);

		mat.setElement(5, 1, 22 * l);
		mat.setElement(5, 5, 4 * l * l);

		mat.setElement(6, 0, 70);
		mat.setElement(6, 6, 140);

		mat.setElement(7, 1, 54);
		mat.setElement(7, 5, 13 * l);
		mat.setElement(7, 7, 156);

		mat.setElement(8, 2, 54);
		mat.setElement(8, 4, -13 * l);
		mat.setElement(8, 8, 156);

		mat.setElement(9, 3, 70 * rg);
		mat.setElement(9, 9, 140 * rg);

		mat.setElement(10, 2, 13 * l);
		mat.setElement(10, 4, -3 * l * l);
		mat.setElement(10, 8, 22 * l);
		mat.setElement(10, 10, 4 * l * l);

		mat.setElement(11, 1, -13 * l);
		mat.setElement(11, 5, -3 * l * l);
		mat.setElement(11, 7, -22 * l);
		mat.setElement(11, 11, 4 * l * l);

		//Multiplying the matrix by the factor
		for (int i = 0; i < 12; i++) {
			for (int j = 0; j <= i; j++) {
				mat.setElement(i, j, factor * mat.getElement(i, j));
			}
		}

		//Setting the value of the upper triangular part of the matrix (symmetry)
		for (int i = 0; i < 12; i++) {
			for (int j = 0; j < i; j++) {
				mat.setElement(j, i, mat.getElement(i, j));
			}
		}

		return (mat);
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix nodalRotationMatrix(double angle1, double angle2) {
		//A SpaceFrame element do not accept inclined supports (in this program)
		IMatrix mat = new IMatrix(12, 12);
		return (mat);
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getLocalGeoNonLinearStiffnessMatrix(double[] properties, IVector u, IVector f) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IVector getLocalInternalForceVector(double[] properties, IVector prevU, IVector u, IVector prevF, IVector f) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IVector getLocalSectionForces(double x, IVector ifs, ArrayList<PointValues> pfs, ArrayList<PointValueArray> lfs) {
		//Adding the initial node forces
		double fx = ifs.getElement(0);
		double fy = ifs.getElement(1);
		double fz = ifs.getElement(2);
		double mx = ifs.getElement(3);
		double my = ifs.getElement(4) + fz * x;
		double mz = ifs.getElement(5) - fy * x;
		
		//Adding the point loads
		for (int i = 0; i < pfs.size(); i++) {
			PointValues pointForce = pfs.get(i);
			double xP = pointForce.getPoint().getX();
			if (xP < x) {
				fx += pointForce.getDoublePointValue(0);
				fy += pointForce.getDoublePointValue(1);
				fz += pointForce.getDoublePointValue(2);
				mx += pointForce.getDoublePointValue(3);
				
				my += pointForce.getDoublePointValue(4);
				my += pointForce.getDoublePointValue(2) * (x - xP);
				
				mz += pointForce.getDoublePointValue(5);
				mz -= pointForce.getDoublePointValue(1) * (x - xP);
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
				double dmx = (pointForceB.getDoublePointValue(3) -  pointForceA.getDoublePointValue(3)) * dX / (xB - xA);
				double dmy = (pointForceB.getDoublePointValue(4) -  pointForceA.getDoublePointValue(4)) * dX / (xB - xA);
				double dmz = (pointForceB.getDoublePointValue(5) -  pointForceA.getDoublePointValue(5)) * dX / (xB - xA);
				fx += pointForceA.getDoublePointValue(0) * dX + dfx * dX / 2.0;
				fy += pointForceA.getDoublePointValue(1) * dX + dfy * dX / 2.0;
				fz += pointForceA.getDoublePointValue(2) * dX + dfz * dX / 2.0;
				mx += pointForceA.getDoublePointValue(3) * dX + dmx * dX / 2.0;
				my += pointForceA.getDoublePointValue(4) * dX + dmy * dX / 2.0;
				mz += pointForceA.getDoublePointValue(5) * dX + dmz * dX / 2.0;
				
				double xR = xA + dX / 2.0;
				double xT = xA + (2.0 / 3.0) * dX;
				my += pointForceA.getDoublePointValue(2) * dX * (x - xR);
				my += dfz * dX / 2.0 * (x - xT);
				mz -= pointForceA.getDoublePointValue(1) * dX * (x - xR);
				mz -= dfy * dX / 2.0 * (x - xT);
			}
		}
		
		IVector f = new IVector(6);
		f.setElement(0, fx);
		f.setElement(1, fy);
		f.setElement(2, fz);
		f.setElement(3, mx);
		f.setElement(4, -my);
		f.setElement(5, -mz);
		f.scale(-1.0);
		return f;
	}

	/** {@inheritDoc} */
	@Override
	public PointValues getLocalSectionDisplacements(double dx, PointValues fa, PointValues fb, IVector dn, PointValues da, double[] ps) {
		//forces at section A
		double fxA = fa.getDoublePointValue(0);
		double mxA = fa.getDoublePointValue(3);
		double myA = -fa.getDoublePointValue(4);
		double mzA = -fa.getDoublePointValue(5);
		
		//forces at section B
		double fxB = fb.getDoublePointValue(0);
		double mxB = fb.getDoublePointValue(3);
		double myB = -fb.getDoublePointValue(4);
		double mzB = -fb.getDoublePointValue(5);
		
		//displacements at section A
		double dxA = da.getDoublePointValue(0);
		double dyA = da.getDoublePointValue(1);
		double dzA = da.getDoublePointValue(2);
		double rxA = da.getDoublePointValue(3);
		double ryA = da.getDoublePointValue(4);
		double rzA = da.getDoublePointValue(5);
		
		//section and material properties
		double e  = ps[1];
		double g  = ps[2];
		double ix = ps[4];
		double iy = ps[5];
		double iz = ps[6];
		double a  = ps[7];
	
	    //incremental displacements
		double dDx = ((fxA + fxB) / (2.0 * e * a)) * dx;
		double dDy = (rzA + ((2 * mzA + mzB) * dx) / (6 * e * iz)) * dx;
		double dDz = -1.0 * (ryA + ((2 * myA + myB) * dx) / (6 * e * iy)) * dx;
		double dRx = ((mxA + mxB) / (2.0 * g * ix)) * dx;
		double dRy = ((myA + myB) / (2.0 * e * iy)) * dx;
		double dRz = ((mzA + mzB) / (2.0 * e * iz)) * dx;
		
		//Total displacements at section B
		DoublePointValues dB = new DoublePointValues();
		dB.addDoublePointValue(0, dxA + dDx);
		dB.addDoublePointValue(1, dyA + dDy);
		dB.addDoublePointValue(2, dzA + dDz);
		dB.addDoublePointValue(3, rxA + dRx);
		dB.addDoublePointValue(4, ryA + dRy);
		dB.addDoublePointValue(5, rzA + dRz);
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
