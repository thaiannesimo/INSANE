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
package br.ufmg.dees.insane.analysismodel;

import br.ufmg.dees.insane.util.geometricproperties.GeometricProperties;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValueArray;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;
import br.ufmg.dees.insane.util.scalarfunction.Increment;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * A class representing a Timoshenko beam model
 * @author Felipe Pereira
 * @since may 2021
 * @version august 2021
 */
public class TimoshenkoBeam extends Beam {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a new TimoshenkoBeam.
   */
  public TimoshenkoBeam() {
  }

  @Override
  public String getLabel() {
    return "TimoshenkoBeam";
  }

  @Override
  public int getDominion() {
    return 2;
  }

  @Override
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    double jac = this.getJacobianTransformation(d, c); // For the coordinate
                                                       // transformation:
                                                       // cartesian to natural
    // 1/jac is the inverse of the jacobian that appears in the coordinate
    // transformation

    // Initialization of the internal variables operator
    IMatrix b = new IMatrix(2, 2 * d.getNumCol());
    for (int i = 0; i < d.getNumCol(); i++) {

      b.setElement(0, (2 * i) + 1, d.getElement(0, i) * (1 / jac));
      b.setElement(1, (2 * i), d.getElement(0, i) * (1 / jac));
      b.setElement(1, (2 * i) + 1, -n.getElement(i));

    }

    return b;
  }

  // Returning the terms of the constitutive matrix (E,G)
  @Override
  public IMatrix getDualInternalVariablesOperator(IMatrix e) {
    IMatrix d = new IMatrix(2, 2);
    d.setIdentity();
    d.setElement(0, 0, e.getElement(3, 3)); // Getting the shear modulus (G)
    d.setElement(1, 1, e.getElement(0, 0)); // Getting the Young modulus (E)
    return d;
  }

  // Returning the terms of the constitutive matrix modified by the geometric
  // properties
  @Override
  public IMatrix modifyDualInternalVariablesOperator(IMatrix e, GeometricProperties gps) {
    IMatrix eAux = new IMatrix(2, 2);
    eAux.setIdentity();
    eAux.setElement(0, 0, e.getElement(1, 1) * gps.getInertiaZ()); // E*Iz
                                                                   // product
    eAux.setElement(1, 1, e.getElement(0, 0) * (gps.getArea() * gps.getFormFactorY())); // G*A*shearfactor
                                                                                        // product
    return eAux;
  }

  @Override
  public double getIntegrationFactor(IVector n, IMatrix cN, GeometricProperties gps) {
    return 1.0;
  }

  public double getJacobianTransformation(IMatrix dl, IMatrix cN) {
    IMatrix aux = new IMatrix(1, 2);
    aux.mul(dl, cN);
    double detJac = 0.0;
    for (int i = 0; i < aux.getNumCol(); i++) {
      detJac = detJac + Math.pow(aux.getElement(0, i), 2.0);
    }
    detJac = Math.sqrt(detJac);
    return detJac;
  }

  @Override
  public int getNumberOfDof(int n) {
    return 2 * n;
  }

  @Override
  public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
    // TODO
    IMatrix transf = new IMatrix(dl.getNumCol() * 2, dl.getNumCol() * 2);
    transf.setIdentity();
    return transf;
  }
  
  @Override
  public String[] getInternalVariablesLabels() {
    String[] dLabels = {"GeneralizedStrain_gz","GeneralizedStrain_ky"};
    return dLabels;
  }

  @Override
  public String[] getDualInternalVariablesLabels() {
    String[] dLabels = { "GeneralizedStress_Vy","GeneralizedStress_Mz" };
    return dLabels;
  }


  @Override
  public int getNumberOfInternalVariables() {
    return 2;
  }

  @Override
  public int getNumberOfDualInternalVariables() {
    return 2;
  }

  /**
   * Getting the labels of the degrees of freedom of this model
   * @return spv degrees of freedom of the model
   */
  @Override
  public StringPointValues getDofLabels() {
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dy");
    spv.addPointValue("Rz");
    return spv;
  }

}
