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
<<<<<<< HEAD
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
=======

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
>>>>>>> refs/heads/style
 * A class to evaluate force and displacement diagrams in a given plane truss
 * bar.
 * 
 * @author Pitangueira, Roque
 * @since 15.05.2011
 * @version 1.0
 * @see IVector, PointValues, PointValueArray
 *
 */
public class PlaneTrussDiagrams extends BarDiagrams {

  /**
   * Constructs an instance of PlaneTrussDiagrams.
   */
  public PlaneTrussDiagrams() {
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
    if (localDisp.getElement(2) > max1) {
      max1 = localDisp.getElement(2);
    }
    if (localDisp.getElement(2) < min1) {
      min1 = localDisp.getElement(2);
    }
    dispDiagrams.put(displacementLabels.getStringPointValue(0), new ISequence());
    dispDiagrams.get(displacementLabels.getStringPointValue(0)).add(new IPoint3d(0.0, localDisp.getElement(0), 0.0));
    dispDiagrams.get(displacementLabels.getStringPointValue(0)).add(new IPoint3d(l, localDisp.getElement(2), 0.0));
    dispDiagrams.get(displacementLabels.getStringPointValue(0)).setMin(min1);
    dispDiagrams.get(displacementLabels.getStringPointValue(0)).setMax(max1);

    double min2 = localDisp.getElement(1);
    double max2 = localDisp.getElement(1);
    if (localDisp.getElement(3) > max2) {
      max2 = localDisp.getElement(3);
    }
    if (localDisp.getElement(3) < min2) {
      min2 = localDisp.getElement(3);
    }
    dispDiagrams.put(displacementLabels.getStringPointValue(1), new ISequence());
    dispDiagrams.get(displacementLabels.getStringPointValue(1)).add(new IPoint3d(0.0, localDisp.getElement(1), 0.0));
    dispDiagrams.get(displacementLabels.getStringPointValue(1)).add(new IPoint3d(l, localDisp.getElement(3), 0.0));
    dispDiagrams.get(displacementLabels.getStringPointValue(1)).setMin(min2);
    dispDiagrams.get(displacementLabels.getStringPointValue(1)).setMax(max2);

    return dispDiagrams;
  }

  /** {@inheritDoc} */
  @Override
  protected IVector getLocalSectionForces(double x, IVector ifs, ArrayList<PointValues> pfs,
      ArrayList<PointValueArray> lfs) {
    // Adding the initial node forces
    double fx = ifs.getElement(0);
    double fy = ifs.getElement(1);

    // Adding the point loads
    for (int i = 0; i < pfs.size(); i++) {
      PointValues pointForce = pfs.get(i);
      double xP = pointForce.getPoint().getX();
      if (xP < x) {
        fx += pointForce.getDoublePointValue(0);
        fy += pointForce.getDoublePointValue(1);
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
  protected String[] getForceLabels() {
    String[] dLabels = { "Nx", "Vy" };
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
    return spv;
  }

  /** {@inheritDoc} */
  @Override
  protected IVector getLocalDisplacements(IVector globalDisplacements) {
    double l = this.getLength();
    double sin = (this.getFinalPoint().getY() - this.getInitialPoint().getY()) / l;
    double cos = (this.getFinalPoint().getX() - this.getInitialPoint().getX()) / l;

    IMatrix t = new IMatrix(4, 4);
    t.setElement(0, 0, cos);
    t.setElement(0, 1, sin);
    t.setElement(1, 0, -sin);
    t.setElement(1, 1, cos);
    t.setElement(2, 2, cos);
    t.setElement(2, 3, sin);
    t.setElement(3, 2, -sin);
    t.setElement(3, 3, cos);

    return t.mul(globalDisplacements);
  }

  /** {@inheritDoc} */
  @Override
  public Increment getDeformedShape(HashMap<String, ISequence> displacementDiagrams) {
    ISequence dx = displacementDiagrams.get("Dx");
    ISequence dy = displacementDiagrams.get("Dy");
    ArrayList<IPoint3d> points = new ArrayList<IPoint3d>();
    ArrayList<IPoint3d> delta = new ArrayList<IPoint3d>();
    for (int i = 0; i < dy.getNumberOfPoints(); i++) {
      IPoint3d pd = new IPoint3d(dx.getPoint(i).getY(), dy.getPoint(i).getY(), 0.0);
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
    double sin = (this.getFinalPoint().getY() - this.getInitialPoint().getY()) / l;
    double cos = (this.getFinalPoint().getX() - this.getInitialPoint().getX()) / l;

    IMatrix t = new IMatrix(3, 3);
    t.setElement(0, 0, cos);
    t.setElement(0, 1, sin);
    t.setElement(1, 0, -sin);
    t.setElement(1, 1, cos);
    t.setElement(2, 2, 1.0);
    return t;
  }

}
