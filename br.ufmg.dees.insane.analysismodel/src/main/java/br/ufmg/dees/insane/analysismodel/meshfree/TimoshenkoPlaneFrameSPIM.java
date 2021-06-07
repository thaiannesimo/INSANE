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

package br.ufmg.dees.insane.analysismodel.meshfree;

import br.ufmg.dees.insane.analysismodel.PlaneFrame;
import br.ufmg.dees.insane.util.geometricproperties.GeometricProperties;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * A class representing a Timoshenko plane frame for smoothing point
 * interpolation methods (SPIM)
 * @author Felipe Pereira
 * @since june 2021
 * @version june 2021
 */
public class TimoshenkoPlaneFrameSPIM extends PlaneFrame{
  
  private static final long serialVersionUID = 1L;

  /**
   * Constructs a new PlaneFrame.
   */
  public TimoshenkoPlaneFrameSPIM() {
  }
  
  // This method returns the label of this class (TimoshenkoPlaneFrameSPIM)
  @Override
  public String getLabel() {

    return "TimoshenkoPlaneFrameSPIM";
  }

  @Override
  public int getDominion() {
    return 1;
  }

  @Override
  public IMatrix getSmoothedInternalVariablesOperator(IMatrix shape, IMatrix smoothedShapes, IMatrix coords)  {
    // Initialization of the internal variables operator
    IMatrix b = new IMatrix(3, 2 * smoothedShapes.getNumCol());

    for (int i = 0; i < smoothedShapes.getNumCol(); i++) {
      b.setElement(0, (3*i), smoothedShapes.getElement(0, i)); //Related to normal strains
      b.setElement(1, (3 * i) + 1, smoothedShapes.getElement(0, i));  //Related to shear strains
      b.setElement(1, (3 * i) + 2, -shape.getElement(0, i)); //Related to shear strains
      b.setElement(2, (3 * i) + 2, smoothedShapes.getElement(0, i));
    }
    return b;
  }

//Returning the terms of the constitutive matrix
  @Override
  public IMatrix getDualInternalVariablesOperator(IMatrix e) {
    IMatrix d = new IMatrix(3, 3);
    d.setIdentity();
    d.setElement(0, 0, e.getElement(3, 3)); //Getting the shear modulus (G)
    d.setElement(1, 1, e.getElement(0, 0)); //Getting the Young modulus (E)
    d.setElement(2, 2, e.getElement(0, 0)); //Getting the Young modulus (E)
    return d;
  }

//Returning the terms of the constitutive matrix modified by the geometric properties
  @Override
  public IMatrix modifyDualInternalVariablesOperator(IMatrix e, GeometricProperties gps) {
    IMatrix eAux = new IMatrix(3, 3);
    eAux.setIdentity();
    eAux.setElement(0, 0, e.getElement(2, 2) * gps.getArea()); //E*A product
    eAux.setElement(1, 1, e.getElement(0, 0) * (gps.getArea()*gps.getFormFactorY())); //G*A*shearfactor product
    eAux.setElement(0, 0, e.getElement(1, 1) * gps.getInertiaZ()); //E*Iz product 
    return eAux;
  }
  
  @Override
  public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {

    // Calculating EDGE ("element") length, cos and sin
    IPoint3d point1 = new IPoint3d(cN.getElement(0, 0), cN.getElement(0, 1));
    IPoint3d point2 = new IPoint3d(cN.getElement(1, 0), cN.getElement(1, 1));
    double l = point1.distance(point2);
    double sin = (cN.getElement(1, 1) - cN.getElement(0, 1)) / l;
    double cos = (cN.getElement(1, 0) - cN.getElement(0, 0)) / l;

    // "Default" transformation matrix
    IMatrix t = new IMatrix(6, 6);
    t.setElement(0, 0, cos);
    t.setElement(0, 1, sin);
    t.setElement(1, 0, -sin);
    t.setElement(1, 1, cos);
    t.setElement(2, 2, 1.0);
    t.setElement(3, 3, cos);
    t.setElement(3, 4, sin);
    t.setElement(4, 3, -sin);
    t.setElement(4, 4, cos);
    t.setElement(5, 5, 1.0);

    return t;
  }
  
  @Override
  public IMatrix getRotationMatrix(IMatrix dl, IMatrix cN) {
    // Calculating EDGE (element) length, cos and sin
    IPoint3d point1 = new IPoint3d(cN.getElement(0, 0), cN.getElement(0, 1), cN.getElement(0, 2));
    IPoint3d point2 = new IPoint3d(cN.getElement(1, 0), cN.getElement(1, 1), cN.getElement(1, 2));
    double l = point1.distance(point2);
    double sin = (cN.getElement(1, 1) - cN.getElement(0, 1)) / l;
    double cos = (cN.getElement(1, 0) - cN.getElement(0, 0)) / l;

    // "Default" transformation matrix
    IMatrix t = new IMatrix(3, 3);
    t.setElement(0, 0, cos);
    t.setElement(0, 1, sin);
    t.setElement(1, 0, -sin);
    t.setElement(1, 1, cos);
    t.setElement(2, 2, 1.0);
    return t;
  }
  
  @Override
  public double[] getSpaceAngles(IMatrix dl, IMatrix cN) {
    // Calculating EDGE (element) length, cos and sin
    IPoint3d point1 = new IPoint3d(cN.getElement(0, 0), cN.getElement(0, 1), cN.getElement(0, 2));
    IPoint3d point2 = new IPoint3d(cN.getElement(1, 0), cN.getElement(1, 1), cN.getElement(1, 2));
    // double l = point1.distance(point2);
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

    double[] angles = { 0, 0, 0 };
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
      angles[2] = Math.PI;
    } else if (vy > 0.0 && vx == 0.0) {
      angles[2] = Math.PI / 2.0;
    } else if (vy < 0.0 && vx == 0.0) {
      angles[2] = 3.0 * (Math.PI / 2.0);
    } else {
      angles[2] = Math.atan(vy / vx);
    }

    return angles;
  }
  
  @Override
  public IMatrix getSmoothedInternalVariablesOperator(IMatrix shapes, IMatrix smoothedShapes, IMatrix coords, 
      IVector nodalFieldVariables) {
    return this.getSmoothedInternalVariablesOperator(shapes, smoothedShapes, coords);
  }

  @Override
  public double getMeshfreeIntegrationFactor(IMatrix shape, IMatrix cartesianNodalCoordsMatrix, GeometricProperties gps) {
    return (1.0);
  }

  /**
   * Getting the labels of the degrees of freedom of this model
   * @return spv degrees of freedom of the model
   */
  @Override
  public StringPointValues getDofLabels() {
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dx");
    spv.addPointValue("Dy");
    spv.addPointValue("Rz");
    return spv;
  }
  

}
