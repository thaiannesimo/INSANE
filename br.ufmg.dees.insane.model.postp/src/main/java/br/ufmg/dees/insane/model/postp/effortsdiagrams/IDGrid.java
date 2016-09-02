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
 * 
 * @author Samuel Silva Penna & Roque Pitangueira.
 * @since 18/06/2010
 */
public class IDGrid extends IDiagrams {

  private static final long serialVersionUID = 1L;

  /** {@inheritDoc} */
  @Override
  public IVector getLocalSectionForces(double x, IVector ifs, ArrayList<PointValues> pfs,
      ArrayList<PointValueArray> lfs) {
    // Adding the initial node forces
    double fy = ifs.getElement(0);
    double mx = ifs.getElement(1);
    double mz = ifs.getElement(2) - fy * x;

    // Adding the point loads
    for (int i = 0; i < pfs.size(); i++) {
      PointValues pointForce = pfs.get(i);
      double xP = pointForce.getPoint().getX();
      if (xP < x) {
        fy += pointForce.getDoublePointValue(0);
        mx += pointForce.getDoublePointValue(1);
        mz += pointForce.getDoublePointValue(2);
        mz -= pointForce.getDoublePointValue(0) * (x - xP);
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

        double dfy = (pointForceB.getDoublePointValue(0) - pointForceA.getDoublePointValue(0)) * dX
            / (xB - xA);
        double dmx = (pointForceB.getDoublePointValue(1) - pointForceA.getDoublePointValue(1)) * dX
            / (xB - xA);
        double dmz = (pointForceB.getDoublePointValue(2) - pointForceA.getDoublePointValue(2)) * dX
            / (xB - xA);
        fy += pointForceA.getDoublePointValue(0) * dX + dfy * dX / 2.0;
        mx += pointForceA.getDoublePointValue(1) * dX + dmx * dX / 2.0;
        mz += pointForceA.getDoublePointValue(2) * dX + dmz * dX / 2.0;

        double xR = xA + dX / 2.0;
        double xT = xA + (2.0 / 3.0) * dX;
        mz -= pointForceA.getDoublePointValue(0) * dX * (x - xR);
        mz -= dfy * dX / 2.0 * (x - xT);
      }
    }

    IVector f = new IVector(3);
    f.setElement(0, fy);
    f.setElement(1, mx);
    f.setElement(2, -mz);
    f.scale(-1.0);
    return f;
  }

  /** {@inheritDoc} */
  @Override
  public PointValues getLocalSectionDisplacements(double dx, PointValues fa, PointValues fb,
      IVector dn, PointValues da, double[] ps) {
    // forces at section A
    double mxA = fa.getDoublePointValue(1);
    double mzA = -fa.getDoublePointValue(2);

    // forces at section B
    double mxB = fb.getDoublePointValue(1);
    double mzB = -fb.getDoublePointValue(2);

    // displacements at section A
    double dyA = da.getDoublePointValue(0);
    double rxA = da.getDoublePointValue(1);
    double rzA = da.getDoublePointValue(2);

    // section and material properties
    double e = ps[1];
    double g = ps[2];
    double ix = ps[4];
    double iz = ps[6];

    // incremental displacements
    double dDy = (rzA + ((2 * mzA + mzB) * dx) / (6 * e * iz)) * dx;
    double dRx = ((mxA + mxB) / (2.0 * g * ix)) * dx;
    double dRz = ((mzA + mzB) / (2.0 * e * iz)) * dx;

    // Total displacements at section B
    DoublePointValues dB = new DoublePointValues();
    dB.addDoublePointValue(0, dyA + dDy);
    dB.addDoublePointValue(1, rxA + dRx);
    dB.addDoublePointValue(2, rzA + dRz);
    return dB;
  }

  /** {@inheritDoc} */
  @Override
  public Increment getDeformedShape(HashMap<String, ArrayList<IPoint3d>> displacementDiagrams) {
    ArrayList<IPoint3d> dy = (ArrayList<IPoint3d>) displacementDiagrams.get("Dy");
    ArrayList<IPoint3d> points = new ArrayList<IPoint3d>();
    ArrayList<IPoint3d> delta = new ArrayList<IPoint3d>();
    for (int i = 0; i < dy.size(); i++) {
      IPoint3d pd = new IPoint3d(0.0, dy.get(i).getY(), 0.0);
      IPoint3d po = new IPoint3d(dy.get(i).getX(), 0.0, 0.0);
      delta.add(pd);
      points.add(po);
    }
    Increment deform = new Increment("DeformedShape", points, delta);

    return deform;
  }

}
