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

package br.ufmg.dees.insane.util.diagrams;

import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.plotmodel.ISequence;
import br.ufmg.dees.insane.util.pointvalues.PointValueArray;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;
import br.ufmg.dees.insane.util.scalarfunction.Increment;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * 
 * A class to evaluate force and displacement diagrams in a given space truss
 * bar.
 * 
 * @author Pitangueira, Roque
 * @since 15.05.2011
 * @version 1.0
 * @see IVector, PointValues, PointValueArray
 *
 */
public class SpaceTrussDiagrams extends BarDiagrams {

  /**
   * Constructs an instance of SpaceTrussDiagrams.
   */
  public SpaceTrussDiagrams() {
    super();
  }

  /** {@inheritDoc} */
  public HashMap<String, ISequence> getDisplacementDiagrams(HashMap<String, ISequence> forceDiagrams,
      IVector globalDisp, SectionProperties crossSection) {
    IVector localDisp = this.getLocalDisplacements(globalDisp);
    StringPointValues displacementLabels = this.getDisplacementLabels();
    HashMap<String, ISequence> dispDiagrams = new HashMap<String, ISequence>();
    double l = this.getLength();
    double min1 = localDisp.getElement(0);
    double max1 = localDisp.getElement(0);
    if (localDisp.getElement(3) > max1) {
      max1 = localDisp.getElement(3);
    }
    if (localDisp.getElement(3) < min1) {
      min1 = localDisp.getElement(3);
    }
    dispDiagrams.put(displacementLabels.getStringPointValue(0), new ISequence());
    dispDiagrams.get(displacementLabels.getStringPointValue(0)).add(new IPoint3d(0.0, localDisp.getElement(0), 0.0));
    dispDiagrams.get(displacementLabels.getStringPointValue(0)).add(new IPoint3d(l, localDisp.getElement(3), 0.0));
    dispDiagrams.get(displacementLabels.getStringPointValue(0)).setMin(min1);
    dispDiagrams.get(displacementLabels.getStringPointValue(0)).setMax(max1);

    double min2 = localDisp.getElement(1);
    double max2 = localDisp.getElement(1);
    if (localDisp.getElement(4) > max2) {
      max2 = localDisp.getElement(4);
    }
    if (localDisp.getElement(4) < min2) {
      min2 = localDisp.getElement(4);
    }
    dispDiagrams.put(displacementLabels.getStringPointValue(1), new ISequence());
    dispDiagrams.get(displacementLabels.getStringPointValue(1)).add(new IPoint3d(0.0, localDisp.getElement(1), 0.0));
    dispDiagrams.get(displacementLabels.getStringPointValue(1)).add(new IPoint3d(l, localDisp.getElement(4), 0.0));
    dispDiagrams.get(displacementLabels.getStringPointValue(1)).setMin(min2);
    dispDiagrams.get(displacementLabels.getStringPointValue(1)).setMax(max2);

    double min3 = localDisp.getElement(2);
    double max3 = localDisp.getElement(2);
    if (localDisp.getElement(5) > max3) {
      max3 = localDisp.getElement(5);
    }
    if (localDisp.getElement(5) < min3) {
      min3 = localDisp.getElement(5);
    }
    dispDiagrams.put(displacementLabels.getStringPointValue(2), new ISequence());
    dispDiagrams.get(displacementLabels.getStringPointValue(2)).add(new IPoint3d(0.0, localDisp.getElement(2), 0.0));
    dispDiagrams.get(displacementLabels.getStringPointValue(2)).add(new IPoint3d(l, localDisp.getElement(5), 0.0));
    dispDiagrams.get(displacementLabels.getStringPointValue(2)).setMin(min3);
    dispDiagrams.get(displacementLabels.getStringPointValue(2)).setMax(max3);

    return dispDiagrams;
  }

  /** {@inheritDoc} */
  @Override
  protected IVector getLocalSectionForces(double x, IVector ifs, ArrayList<PointValues> pfs,
      ArrayList<PointValueArray> lfs) {
    // Adding the initial node forces
    double fx = ifs.getElement(0);
    double fy = ifs.getElement(1);
    double fz = ifs.getElement(2);

    // Adding the point loads
    for (int i = 0; i < pfs.size(); i++) {
      PointValues pointForce = pfs.get(i);
      double xP = pointForce.getPoint().getX();
      if (xP < x) {
        fx += pointForce.getDoublePointValue(0);
        fy += pointForce.getDoublePointValue(1);
        fz += pointForce.getDoublePointValue(2);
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

        double dfx = (pointForceB.getDoublePointValue(0) - pointForceA.getDoublePointValue(0)) * dX / (xB - xA);
        double dfy = (pointForceB.getDoublePointValue(1) - pointForceA.getDoublePointValue(1)) * dX / (xB - xA);
        double dfz = (pointForceB.getDoublePointValue(2) - pointForceA.getDoublePointValue(2)) * dX / (xB - xA);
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
  protected String[] getForceLabels() {
    String[] dLabels = { "Nx", "Vy", "Vz" };
    return dLabels;
  }

  /** {@inheritDoc} */
  @Override
  protected PointValues getLocalSectionDisplacements(double dx, PointValues fa, PointValues fb, PointValues da,
      SectionProperties cs) {
    return null;
  }

  /** {@inheritDoc} */
  @Override
  protected StringPointValues getDisplacementLabels() {
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dx");
    spv.addPointValue("Dy");
    spv.addPointValue("Dz");
    return spv;
  }

  /** {@inheritDoc} */
  @Override
  protected IVector getLocalDisplacements(IVector globalDisplacements) {
    double l = this.getLength();
    double cx = (this.getFinalPoint().getX() - this.getInitialPoint().getX()) / l;
    double cy = (this.getFinalPoint().getY() - this.getInitialPoint().getY()) / l;
    double cz = (this.getFinalPoint().getZ() - this.getInitialPoint().getZ()) / l;
    double cxz = java.lang.Math.sqrt(cx * cx + cz * cz);

    // "Default" transformation matrix
    IMatrix t = new IMatrix(6, 6);
    // Setting the value of the matrix for a non-vertical element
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

      // Setting the value of the matrix for a vertical element
    } else {
      t.setElement(0, 1, cy);
      t.setElement(1, 0, -cy);
      t.setElement(2, 2, 1);
      t.setElement(3, 4, cy);
      t.setElement(4, 3, -cy);
      t.setElement(5, 5, 1);
    }

    return t.mul(globalDisplacements);
  }

  /** {@inheritDoc} */
  @Override
  public Increment getDeformedShape(HashMap<String, ISequence> displacementDiagrams) {
    ISequence dx = displacementDiagrams.get("Dx");
    ISequence dy = displacementDiagrams.get("Dy");
    ISequence dz = displacementDiagrams.get("Dz");
    ArrayList<IPoint3d> points = new ArrayList<IPoint3d>();
    ArrayList<IPoint3d> delta = new ArrayList<IPoint3d>();
    for (int i = 0; i < dy.getNumberOfPoints(); i++) {
      IPoint3d pd = new IPoint3d(dx.getPoint(i).getY(), dy.getPoint(i).getY(), dz.getPoint(i).getY());
      IPoint3d po = new IPoint3d(dx.getPoint(i).getX(), 0.0, 0.0);
      delta.add(pd);
      points.add(po);
    }
    Increment deform = new Increment("DeformedShape", points, delta);

    return deform;
  }

  @Override
  public IMatrix getRotationMatrix() {
    double l = this.getLength();
    double cx = (this.getFinalPoint().getX() - this.getInitialPoint().getX()) / l;
    double cy = (this.getFinalPoint().getY() - this.getInitialPoint().getY()) / l;
    double cz = (this.getFinalPoint().getZ() - this.getInitialPoint().getZ()) / l;
    double cxz = java.lang.Math.sqrt(cx * cx + cz * cz);

    // "Default" transformation matrix
    IMatrix t = new IMatrix(3, 3);
    // Setting the value of the matrix for a non-vertical element
    if (cy != 1 && cy != -1) {
      t.setElement(0, 0, cx);
      t.setElement(0, 1, cy);
      t.setElement(0, 2, cz);
      t.setElement(1, 0, -cx * cy / cxz);
      t.setElement(1, 1, cxz);
      t.setElement(1, 2, -cy * cz / cxz);
      t.setElement(2, 0, -cz / cxz);
      t.setElement(2, 2, cx / cxz);

      // Setting the value of the matrix for a vertical element
    } else {
      t.setElement(0, 1, cy);
      t.setElement(1, 0, -cy);
      t.setElement(2, 2, 1);
    }
    return t;
  }

}
