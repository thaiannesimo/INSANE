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

package br.ufmg.dees.insane.materialmedia.degeneration;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.Axisymmetric;
import br.ufmg.dees.insane.analysismodel.Line1D;
import br.ufmg.dees.insane.analysismodel.Line2D;
import br.ufmg.dees.insane.analysismodel.Line3D;
import br.ufmg.dees.insane.analysismodel.PlaneStrain;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.analysismodel.PolarPlaneStrain;
import br.ufmg.dees.insane.analysismodel.PolarPlaneStress;
import br.ufmg.dees.insane.analysismodel.Solid;
import br.ufmg.dees.insane.analysismodel.StretchPolarPlaneStress;
import br.ufmg.dees.insane.continuouspointmodel.MicroplanePoint;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.MicroplaneConstModel;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.geometricproperties.GeometricProperties;
import br.ufmg.dees.insane.util.geometricproperties.PrescribedGeometricProperties;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.util.ArrayList;

/**
 * MicroplaneDegeneration.
 * @author Jamile Fuina, Roque Pitangueira
 */
public abstract class MicroplaneDegeneration extends Degeneration {

  private static final long serialVersionUID = 1L;

  /** The generalized strain of the MicroplaneDegeneration. */
  public static final String GENERALIZED_STRAINS = "GENERALIZED_STRAINS";

  /** The maximum number of microplanes. */
  private int numMaxMicroplanes;

  /** It says if the table of microplanes is symmetrical or not. */
  private boolean symmetric = false;

  /** The radius of the sphere of microplanes. */
  private double radius;

  /** The thickness of this degeneration. */
  private double thickness;

  /** The material of this Degeneration. */
  private Material material;

  /** The constitutive model of this Degeneration. */
  private MicroplaneConstModel microplaneCm;

  /** The analysis model of this Degeneration. */
  private MicroplanePoint microplanePm;

  /**
   * Returns the constitutive model of this Degeneration.
   * @return the constitutive model of this Degeneration
   */
  public MicroplaneConstModel getMicroplaneCm() {
    return microplaneCm;
  }

  /**
   * Sets the constitutive model of this Degeneration.
   * @param microplaneCm the constitutive model to set
   */
  public void setMicroplaneCm(MicroplaneConstModel microplaneCm) {
    this.microplaneCm = microplaneCm;
  }

  /**
   * Returns the analysis model of this Degeneration.
   * @return the analysis model of this Degeneration
   */
  public MicroplanePoint getMicroplanePm() {
    return microplanePm;
  }

  /**
   * Sets MicroplanePm.
   * @param microplanePm the analysis model to set
   */
  public void setMicroplanePm(MicroplanePoint microplanePm) {
    this.microplanePm = microplanePm;
  }

  /**
   * Returns the maximum number of microplanes of the Degeneration.
   * @return The maximum number of microplanes of the Degeneration.
   */
  public int getNumMaxMicroplanes() {
    return (numMaxMicroplanes);
  }

  /**
   * Sets the maximum number of microplanes of the Degeneration.
   * @param a The maximum number of microplanes of the Degeneration.
   */
  public void setNumMaxMicroplanes(int a) {
    numMaxMicroplanes = a;
  }

  /**
   * Returns if the table of microplanes is symmetrical or not.
   * @return If the table of microplanes is symmetrical or not.
   */
  public boolean getSymmetric() {
    return (symmetric);
  }

  /**
   * Sets if the table of microplanes is symmetrical or not.
   * @param a If the table of microplanes is symmetrical or not
   */
  public void setSymmetric(boolean a) {
    symmetric = a;
  }

  /**
   * Returns the sphere radius of microplanes of the Degeneration.
   * @return The sphere radius of microplanes of the Degeneration.
   */
  public double getRadius() {
    return (radius);
  }

  /**
   * Sets the sphere radius of microplanes of the Degeneration.
   * @param a The sphere radius of microplanes of the Degeneration.
   */
  public void setRadius(double a) {
    radius = a;
  }

  /**
   * Returns the thickness of this Degeneration.
   * @return The thickness of this Degeneration.
   */
  public double getThickness() {
    return (thickness);
  }

  /**
   * Sets the thickness of this Degeneration.
   * @param a The thickness of this Degeneration.
   */
  public void setThickness(double a) {
    thickness = a;
  }

  @Override
  public Material getMaterial() {
    return material;
  }

  /**
   * Sets Material.
   * @param material the material to set
   */
  public void setMaterial(Material material) {
    this.material = material;
  }

  @Override
  public int getNumberOfPoints() {
    return this.numMaxMicroplanes;
  }

  @Override
  public IMatrix internalVariableOperatorModifier(IMatrix b) {
    return this.getRepresentation().getAnalysisModel().modifyInternalVariablesOperator(b, this.getMaterial().getPt());
  }

  /**
   * Returns the GeometricProperties of this Degeneration.
   * @return Returns the GeometricProperties of this Degeneration.
   */
  public GeometricProperties getGeometricProperties() {
    ArrayList<Double> properties = new ArrayList<Double>();
    properties.add(0, 0.0);
    properties.add(1, 0.0);
    properties.add(2, 0.0);
    properties.add(3, 0.0);
    properties.add(4, this.getThickness());
    GeometricProperties gp = new PrescribedGeometricProperties(properties);
    return gp;
  }

  /**
   * It returns the fourth order tensor in a matrix 6 x 6.
   * @param t The fourth order tensor.
   * @return the fourth order tensor in a matrix 6 x 6.
   */
  public IMatrix fourthOrderTensorToMatrix6x6(Tensor t) {
    IMatrix m = new IMatrix(6, 6);
    int[] omj = new int[6];
    omj[0] = 0;
    omj[1] = 3;
    omj[2] = 4;
    omj[3] = 1;
    omj[4] = 5;
    omj[5] = 2;
    int auxL = -1;
    for (int a = 0; a < 3; a++) {
      for (int b = a; b < 3; b++) {
        auxL = auxL + 1;
        int auxC = -1;
        for (int c = 0; c < 3; c++) {
          for (int d = c; d < 3; d++) {
            auxC = auxC + 1;
            m.setElement(omj[auxL], omj[auxC], t.getElement(3 * a + c, 3 * b + d));
          }
        }
      }
    }
    return m;
  }

  /**
   * It returns the fourth order tensor in a matrix 9 x 9.
   * @param t The fourth order tensor.
   * @return the fourth order tensor in a matrix 9 x 9.
   */
  public IMatrix fourthOrderTensorToMatrix9x9(Tensor t) {
    IMatrix m = new IMatrix(9, 9);
    int aux = 0;
    for (int a = 0; a < 3; a++) {
      for (int b = 0; b < 3; b++) {
        int cont = 0;
        for (int c = 0; c < 3; c++) {
          for (int d = 0; d < 3; d++) {
            m.setElement(aux, cont, t.getElement(3 * a + c, 3 * b + d));
            cont++;

          }
        }
        aux++;
      }
    }
    return m;
  }

  @Override
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof PlaneStrain || am instanceof PlaneStress || am instanceof PolarPlaneStress || am instanceof PolarPlaneStrain || am instanceof StretchPolarPlaneStress || am instanceof Line1D
        || am instanceof Line2D || am instanceof Line3D || am instanceof Solid || am instanceof Axisymmetric) {
      return true;
    }
    return false;
  }

  @Override
  public boolean isSymmetricMicroplanes() {
    return this.symmetric;
  }

}