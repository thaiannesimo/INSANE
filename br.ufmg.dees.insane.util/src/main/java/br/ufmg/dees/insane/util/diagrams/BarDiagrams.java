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
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValueArray;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;
import br.ufmg.dees.insane.util.scalarfunction.Increment;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;

/**
 * A class to evaluate force and displacement diagrams on a given bar.
 * 
 * @author Pitangueira, Roque
 * @since 15.05.2011
 * @version 1.0
 * @see IVector, PointValues, PointValueArray
 */
public abstract class BarDiagrams {

  private IVector initialForces = null;
  private ArrayList<PointValues> pointForces = null;
  private ArrayList<PointValueArray> lineForces = null;
  private IPoint3d initialPoint = null;
  private IPoint3d finalPoint = null;

  /**
   * Constructs a instance of BarDiagram.
   */
  public BarDiagrams() {
    this.initialForces = new IVector(6);
    this.pointForces = new ArrayList<PointValues>();
    this.lineForces = new ArrayList<PointValueArray>();
    this.initialPoint = new IPoint3d();
    this.finalPoint = new IPoint3d();
  }

  /**
   * Returns the initialForces.
   * @return the initialForces
   */
  public IVector getInitialForces() {
    return initialForces;
  }

  /**
   * Sets the initialForces.
   * @param initialForces the initialForces to set
   */
  public void setInitialForces(IVector initialForces) {
    this.initialForces = initialForces;
  }

  /**
   * Returns the pointForces.
   * @return the pointForces
   */
  public ArrayList<PointValues> getPointForces() {
    return pointForces;
  }

  /**
   * Sets the pointForces.
   * @param pointForces the pointForces to set
   */
  public void setPointForces(ArrayList<PointValues> pointForces) {
    this.pointForces = pointForces;
  }

  /**
   * Returns the lineForces.
   * @return the lineForces
   */
  public ArrayList<PointValueArray> getLineForces() {
    return lineForces;
  }

  /**
   * Sets the lineForces.
   * @param lineForces the lineForces to set
   */
  public void setLineForces(ArrayList<PointValueArray> lineForces) {
    this.lineForces = lineForces;
  }

  /**
   * Returns the initialPoint.
   * @return the initialPoint
   */
  public IPoint3d getInitialPoint() {
    return initialPoint;
  }

  /**
   * Sets the initialPoint.
   * @param initialPoint the initialPoint to set
   */
  public void setInitialPoint(IPoint3d initialPoint) {
    this.initialPoint = initialPoint;
  }

  /**
   * Returns the finalPoint.
   * @return the finalPoint
   */
  public IPoint3d getFinalPoint() {
    return finalPoint;
  }

  /**
   * Sets the finalPoint.
   * @param finalPoint the finalPoint to set
   */
  public void setFinalPoint(IPoint3d finalPoint) {
    this.finalPoint = finalPoint;
  }

  /**
   * Returns the length.
   * @return the length
   */
  public double getLength() {
    return this.initialPoint.distance(finalPoint);
  }

  /**
   * Returns a bar Force Diagrams.
   * 
   * @param inc The precision of the diagram related to the bar length (in percent)
   * @return the bar Force Diagrams.
   */
  public HashMap<String, ISequence> getForceDiagrams(double inc) {

    // Initializing the map
    HashMap<String, ISequence> diagrams = new HashMap<String, ISequence>();
    String[] labels = this.getForceLabels();
    for (int i = 0; i < labels.length; i++) {
      diagrams.put(labels[i], new ISequence());
    }

    // calculates the number of sections
    double l = this.getLength();
    double dX = inc * l;
    int nPoints = (int) (l / dX) + 1;

    // calculates the forces for all sections
    double x = 0.0;
    for (int i = 0; i < nPoints; i++) {
      // calculates the forces at section x
      IVector forces = this.getLocalSectionForces(x, initialForces, pointForces, lineForces);
      // puts the forces at section x into the map according with the
      // label
      // double min = forces.getElement(0);
      // double max = forces.getElement(0);
      for (int j = 0; j < forces.getSize(); j++) {
        double val = forces.getElement(j);
        IPoint3d pt = new IPoint3d(x, val, 0.0);
        ISequence seq = diagrams.get(labels[j]);
        // if (val > max) {
        // max = val;
        // }
        // if (val < min) {
        // min = val;
        // }
        // seq.setMax(max);
        // seq.setMin(min);
        seq.add(pt);
      }
      x += dX;
    }

    Iterator<String> it = diagrams.keySet().iterator();
    while (it.hasNext()) {
      String key = (String) it.next();
      ISequence seq = diagrams.get(key);
      ArrayList<IPoint3d> pl = (ArrayList<IPoint3d>) seq.getPointsList();
      double max = seq.getPoint(0).getY();
      double min = seq.getPoint(0).getY();
      for (int i = 0; i < pl.size(); i++) {
        double val = pl.get(i).getY();
        if (val > max) {
          max = val;
        }
        if (val < min) {
          min = val;
        }
      }
      seq.setMax(max);
      seq.setMin(min);
    }

    return diagrams;
  }

  /**
   * Returns a bar displacement Diagrams.
   * 
   * @param forceDiagrams The force diagrams
   * @param globalDisp The bar nodal displacements in global coordinates
   * @param crossSection The properties of the bar cross section
   * @return A bar displacement Diagrams.
   */
  public HashMap<String, ISequence> getDisplacementDiagrams(HashMap<String, ISequence> forceDiagrams,
      IVector globalDisp, SectionProperties crossSection) {
    String[] forceLabels = this.getForceLabels();
    int numberOfForces = forceLabels.length;
    StringPointValues displacementLabels = this.getDisplacementLabels();
    int numberOfDisplacements = displacementLabels.getSize();

    HashMap<String, ISequence> dispDiagrams = new HashMap<String, ISequence>();

    // initializes displacements at section B as the initial node displacements
    IVector localDisp = this.getLocalDisplacements(globalDisp);
    PointValues displacementsB = new DoublePointValues();
    for (int i = 0; i < numberOfDisplacements; i++) {
      displacementsB.addPointValue(localDisp.getElement(i));
    }

    // Initializing the output map
    for (int i = 0; i < numberOfDisplacements; i++) {
      dispDiagrams.put(displacementLabels.getStringPointValue(i), new ISequence());
      IPoint3d pt = new IPoint3d(0.0, displacementsB.getDoublePointValue(i), 0.0);
      ISequence seq = new ISequence();
      seq.add(pt);
      dispDiagrams.get(displacementLabels.getStringPointValue(i)).add(pt);
    }

    // calculates the displacements at section B, given the forces at A and
    // B and the displacements at A
    for (int i = 0; i < forceDiagrams.get(forceLabels[0]).getNumberOfPoints() - 1; i++) {
      PointValues forcesA = new DoublePointValues();
      PointValues forcesB = new DoublePointValues();
      PointValues displacementsA = displacementsB;
      for (int j = 0; j < numberOfForces; j++) {
        ISequence force = forceDiagrams.get(forceLabels[j]);
        forcesA.addPointValue(force.getPoint(i).getY());
        forcesA.setPoint(force.getPoint(i));
        forcesB.addPointValue(force.getPoint(i + 1).getY());
        forcesB.setPoint(force.getPoint(i + 1));
      }
      double dX = forcesB.getPoint().getX() - forcesA.getPoint().getX();
      displacementsB = this.getLocalSectionDisplacements(dX, forcesA, forcesB, displacementsA, crossSection);

      // put the displacements into the map
      double min = displacementsB.getDoublePointValue(0);
      double max = displacementsB.getDoublePointValue(0);
      for (int k = 0; k < displacementsB.getSize(); k++) {
        IPoint3d pt = new IPoint3d(forcesB.getPoint().getX(), displacementsB.getDoublePointValue(k), 0.0);
        ISequence seq = dispDiagrams.get(displacementLabels.getStringPointValue(k));
        seq.add(pt);
        if (displacementsB.getDoublePointValue(k) > max) {
          max = displacementsB.getDoublePointValue(k);
        }
        if (displacementsB.getDoublePointValue(k) < min) {
          min = displacementsB.getDoublePointValue(k);
        }
        seq.setMax(max);
        seq.setMin(min);
        dispDiagrams.get(displacementLabels.getStringPointValue(k)).add(pt);
      }
    }

    return dispDiagrams;
  }

  /**
   * Returns a bar deformed shape.
   * 
   * @param displacementDiagrams The displacement diagrams.
   * @return A bar deformed shape.
   */
  public abstract Increment getDeformedShape(HashMap<String, ISequence> displacementDiagrams);

  /**
   * Returns The local forces at the section.
   * @param x The section position
   * @param initialForces The forces at the ends of the bar
   * @param pointForces The list of point forces in the bar body
   * @param lineForces The list of line forces (linear) in the bar body
   * @return The local forces at the section
   */
  protected abstract IVector getLocalSectionForces(double x, IVector initialForces, ArrayList<PointValues> pointForces,
      ArrayList<PointValueArray> lineForces);

  /**
   * Calculates the displacement at section B using Euler Theorem.
   * 
   * @param dx The increment from section A
   * @param fa The forces at section A
   * @param fb The Forces at section B
   * @param da The displacements at section A
   * @param cs The section properties
   * @return The displacement at section B using Euler Theorem.
   */
  protected abstract PointValues getLocalSectionDisplacements(double dx, PointValues fa, PointValues fb, PointValues da,
      SectionProperties cs);

  /**
   * Returns the Force labels.
   * @return the Force labels
   */
  protected abstract String[] getForceLabels();

  /**
   * Returns the Force labels.
   * @return the Force labels
   */
  protected abstract StringPointValues getDisplacementLabels();

  /**
   * Returns the displacements related to the local axis of the bar.
   * 
   * @param globalDisplacements The bar displacements in glogal coordinates
   * @return The displacements related to the local axis of the bar
   */
  protected abstract IVector getLocalDisplacements(IVector globalDisplacements);

  /**
   * Instance factory for BarDiagrams.
   * 
   * @param type The bar type: Beam, Grid, Plane Frame, Plane Truss, Space Frame or Space Truss
   * @return An instance of BarDiagrams
   */
  public static BarDiagrams createInstance(String type) {
    BarDiagrams diagrams = null;
    if (type.equals("Beam")) {
      diagrams = new BeamDiagrams();
    } else if (type.equals("Grid")) {
      diagrams = new GridDiagrams();
    } else if (type.equals("PlaneFrame")) {
      diagrams = new PlaneFrameDiagrams();
    } else if (type.equals("PlaneTruss")) {
      diagrams = new PlaneTrussDiagrams();
    } else if (type.equals("SpaceFrame")) {
      diagrams = new SpaceFrameDiagrams();
    } else if (type.equals("SpaceTruss")) {
      diagrams = new SpaceTrussDiagrams();
    }
    return diagrams;

  }

  /**
   * Calculates the rotation matrix of a bar.
   * 
   * @return The rotation matrix of a bar
   */
  public abstract IMatrix getRotationMatrix();

}
