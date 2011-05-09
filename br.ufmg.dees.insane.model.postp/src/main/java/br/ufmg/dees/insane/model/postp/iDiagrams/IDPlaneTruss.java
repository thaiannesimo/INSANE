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
package br.ufmg.dees.insane.model.postp.iDiagrams;

import java.util.ArrayList;
import java.util.HashMap;

import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.pointValues.PointValueArray;
import br.ufmg.dees.insane.util.pointValues.PointValues;
import br.ufmg.dees.insane.util.scalarFunction.Increment;

public class IDPlaneTruss extends IDiagrams{

	private static final long serialVersionUID = 1L;
	
//	/** {@inheritDoc} */
//	@Override
//	public IVector getLocalInternalForceVector(double[] properties, IVector prevU, IVector u, IVector prevF, IVector f) {
//		
//		IVector f1 = new IVector(4);
//		double l = properties [0];
//		double e = properties[1];
//		double a = properties[7];
//		double deltaU = u.getElement(2) - u.getElement(0);
//		double deltaV = u.getElement(3) - u.getElement(1);
//		double fxb = e * a * deltaU / l + (0.5 * e * a * (deltaU * deltaU / (l * l) + deltaV * deltaV / (l * l)));
//		
//		f1.setElement(0, -1 - deltaU / l);
//		f1.setElement(1, -deltaV / l);
//		f1.setElement(2, 1 + deltaU / l);
//		f1.setElement(3, deltaV / l);
//		
//		f1.scale(fxb);
//		
//		return f1;
//		
//		/*
//		IVector f1 = new IVector(6);
//		IVector deltaU = new IVector(6);
//		deltaU.sub(u, prevU);
//		IMatrix k = this.getLocalGeoNonLinearStiffnessMatrix(properties, u, prevF);
//		f1.mul(k, deltaU);
//		f1.add(prevF);
//
//		return f1;*/
//	}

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
	public Increment getDeformedShape(HashMap<String, ArrayList<IPoint3d>> displacementDiagrams) {
		ArrayList<IPoint3d> dx = displacementDiagrams.get("Dx");
		ArrayList<IPoint3d> dy = displacementDiagrams.get("Dy");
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
