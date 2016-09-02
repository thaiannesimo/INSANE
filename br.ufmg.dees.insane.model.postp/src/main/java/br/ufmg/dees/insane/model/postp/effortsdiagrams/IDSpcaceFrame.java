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

package br.ufmg.dees.insane.model.postp.effortsdiagrams;

import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValueArray;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.scalarfunction.Increment;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * @author Samuel Silva Penna & Roque Pitangueira.
 * @since 18/06/2010
 */
public class IDSpcaceFrame extends IDiagrams {

  private static final long serialVersionUID = 1L;

  /** {@inheritDoc} */
  @Override
  public IVector getLocalSectionForces(double x, IVector ifs, ArrayList<PointValues> pfs,
      ArrayList<PointValueArray> lfs) {
    // Adding the initial node forces
    double fx = ifs.getElement(0);
    double fy = ifs.getElement(1);
    double fz = ifs.getElement(2);
    double mx = ifs.getElement(3);
    double my = ifs.getElement(4) + fz * x;
    double mz = ifs.getElement(5) - fy * x;

    // Adding the point loads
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

    // Adding the line loads (only linear)
    for (int i = 0; i < lfs.size(); i++) {
      PointValueArray lineForces = lfs.get(i);
      PointValues pointForceA = lineForces.getPointValuesArray().get(0);
      double xA = pointForceA.getPoint().getX();
      if (xA < x) {
        PointValues pointForceB = lineForces.getPointValuesArray().get(1);
        double xB = pointForceB.getPoint().getX();
        double dX = xB - xA;
        if (xB > x) {
          dX = x - xA;
        }

        double dfx = (pointForceB.getDoublePointValue(0) - pointForceA.getDoublePointValue(0)) * dX
            / (xB - xA);
        double dfy = (pointForceB.getDoublePointValue(1) - pointForceA.getDoublePointValue(1)) * dX
            / (xB - xA);
        double dfz = (pointForceB.getDoublePointValue(2) - pointForceA.getDoublePointValue(2)) * dX
            / (xB - xA);
        double dmx = (pointForceB.getDoublePointValue(3) - pointForceA.getDoublePointValue(3)) * dX
            / (xB - xA);
        double dmy = (pointForceB.getDoublePointValue(4) - pointForceA.getDoublePointValue(4)) * dX
            / (xB - xA);
        double dmz = (pointForceB.getDoublePointValue(5) - pointForceA.getDoublePointValue(5)) * dX
            / (xB - xA);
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
  public PointValues getLocalSectionDisplacements(double dx, PointValues fa, PointValues fb,
      IVector dn, PointValues da, double[] ps) {
    // forces at section A
    double fxA = fa.getDoublePointValue(0);
    double mxA = fa.getDoublePointValue(3);
    double myA = -fa.getDoublePointValue(4);
    double mzA = -fa.getDoublePointValue(5);

    // forces at section B
    double fxB = fb.getDoublePointValue(0);
    double mxB = fb.getDoublePointValue(3);
    double myB = -fb.getDoublePointValue(4);
    double mzB = -fb.getDoublePointValue(5);

    // displacements at section A
    double dxA = da.getDoublePointValue(0);
    double dyA = da.getDoublePointValue(1);
    double dzA = da.getDoublePointValue(2);
    double rxA = da.getDoublePointValue(3);
    double ryA = da.getDoublePointValue(4);
    double rzA = da.getDoublePointValue(5);

    // section and material properties
    double e = ps[1];
    double g = ps[2];
    double ix = ps[4];
    double iy = ps[5];
    double iz = ps[6];
    double a = ps[7];

    // incremental displacements
    double dDx = ((fxA + fxB) / (2.0 * e * a)) * dx;
    double dDy = (rzA + ((2 * mzA + mzB) * dx) / (6 * e * iz)) * dx;
    double dDz = -1.0 * (ryA + ((2 * myA + myB) * dx) / (6 * e * iy)) * dx;
    double dRx = ((mxA + mxB) / (2.0 * g * ix)) * dx;
    double dRy = ((myA + myB) / (2.0 * e * iy)) * dx;
    double dRz = ((mzA + mzB) / (2.0 * e * iz)) * dx;

    // Total displacements at section B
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
