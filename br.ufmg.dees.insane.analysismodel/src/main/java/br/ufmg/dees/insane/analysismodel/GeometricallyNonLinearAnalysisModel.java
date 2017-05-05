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
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;
import java.io.Serializable;

/**
 * A class representing a ParametricPlaneFrameAnalysis analysis model.
 * @author Joo Felipe Melo, Roque Pitangueira
 * @since April 2016, last modified April 2016
 */
public abstract class GeometricallyNonLinearAnalysisModel extends AnalysisModel implements Serializable {

  private static final long serialVersionUID = 1L;

  /** 
   * Constructs a Line analysis model.
   */
  public GeometricallyNonLinearAnalysisModel() {
  }

  /**
   * Returns the number of degrees of freedom for this analysis model.
   * @return The number of degrees of freedom for this analysis model.
   */
  protected abstract int getNdf();

  /** {@inheritDoc}*/
  @Override
  public IMatrix modifyInternalVariablesOperator(IMatrix e, IMatrix p) {
    IMatrix aux = new IMatrix(1, 6);
    aux.setElement(0, 0, e.getElement(0, 0));
    aux.setElement(0, 1, e.getElement(1, 1));
    aux.setElement(0, 2, e.getElement(1, 2));
    aux.setElement(0, 3, e.getElement(0, 3));
    aux.setElement(0, 4, e.getElement(1, 4));
    aux.setElement(0, 5, e.getElement(1, 5));
    return e;
  }

//  @Override
//  public double getJacobianTransformation() {
//    // TODO Auto-generated method stub
//    return 0;
//  }

  /** {@inheritDoc}*/
  @Override
  public IMatrix getGeometricOperator(IVector n1) {
    IVector n1l = new IVector(2);
    n1l.setElement(0, n1.getElement(0));
    n1l.setElement(1, n1.getElement(3));
    IMatrix geoOp = new IMatrix(3, 3 * n1l.getSize());
    for (int i = 0; i < (n1l.getSize()); i++) {
      for (int j = 0; j < 3; j++) {
        geoOp.setElement(j, (3 * i) + j, n1l.getElement(i));
      }
    }
    return geoOp;
  }

  @Override
  public double getIntegrationFactor(IVector n, IMatrix cn, GeometricProperties gps) {
    return 1.0;
  }

  @Override
  public IMatrix modifyNonLinearInternalVariablesOperator(IMatrix e, IMatrix p) {
    return e;
  }

  @Override
  public IMatrix getStateVariablesOperator(IMatrix d, IVector n, IMatrix c) {
    IMatrix matrixN = new IMatrix(this.getNdf(), this.getNdf() * n.getSize());
    for (int i = 0; i < (n.getSize()); i++) {
      for (int j = 0; j < (this.getNdf()); j++) {
        matrixN.setElement(j, ((this.getNdf()) * i) + j, n.getElement(i));
      }
    }
    return matrixN;
  }
  
///**
// * 
// * @param d derived shape functions
// * @param d2 second derived shape functions
// * @param n 
// * @param c 
// * @param u displacements
// * @param t transformation matrix
// * @return hue
// */
//  public IVector getAlmansiInternalVariables(IMatrix d, IMatrix d2, IVector n, IMatrix c, IMatrix u, IMatrix t) {
//    // TODO Auto-generated method stub
//    return null;
//  }

///**
// * 
// * @param d asas
// * @param d2 asas
// * @param n asas
// * @param c asas
// * @param rotation asas
// * @return hue
// */
//public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c, double rotation) {
//  // TODO Auto-generated method stub
//  return null;
//}

///** {@inheritDoc} */
//public IMatrix getUpdatedDisplacements(IMatrix u, double a1Global, double alfa10) {
//  // TODO Auto-generated method stub
//  return null;
//}

///** {@inheritDoc} */
//public IMatrix getUpdatedDisplacements(IMatrix u, double alfa10) {
//  // TODO Auto-generated method stub
//  return null;
//}

///** {@inheritDoc} */
//public double getRotation(IMatrix dN, IVector uUpd, double jac) {
//  // TODO Auto-generated method stub
//  return 0;
//}

///** {@inheritDoc} */
//public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN, double rotation) {
//  // TODO Auto-generated method stub
//  return null;
//}

///** {@inheritDoc} */
//public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN, IMatrix displacements) {
//  // TODO Auto-generated method stub
//  return null;
//}

///** {@inheritDoc} */
//public double getRotation(IMatrix dN, IMatrix uGlobal, IMatrix matrixT, double jac) {
//  // TODO Auto-generated method stub
//  return 0;
//}
  
  
  
  
  
  
  
  
  
  
  

/** {@inheritDoc} */
public IVector getInternalVariables(IVector u, IMatrix c) {
  // TODO Auto-generated method stub
  return null;
}

///** {@inheritDoc} */
//public IMatrix getTransformationMatrix(IMatrix u, IMatrix cn, IVector quadrants) {
//  // TODO Auto-generated method stub
//  return null;
//}

/** {@inheritDoc} */
public IMatrix nodalRotationMatrix(double angle1, double angle2) {
  // TODO Auto-generated method stub
  return null;
}

/** {@inheritDoc} */
public double getJacobianTransformation(IMatrix cn) {
  // TODO Auto-generated method stub
  return 0;
}

/** {@inheritDoc} */
public IVector getInternalVariablesVector(IMatrix u, IMatrix cn, double nc, IVector quadrants) {
  // TODO Auto-generated method stub
  return null;
}

///** {@inheritDoc} */
//public IMatrix getCoRotationalTransformationMatrix(IMatrix u, IMatrix cn, IVector quadrants) {
//  // TODO Auto-generated method stub
//  return null;
//}

/** {@inheritDoc} */
public double getIntegrationFactor() {
  // TODO Auto-generated method stub
  return 0;
}

public IMatrix getSecondDerivativeOfStrains(int i) {
  // TODO Auto-generated method stub
  return null;
}

public IVector getStressStrainApproximationOrder() {
  // TODO Auto-generated method stub
  return null;
}

public IMatrix getCoRotationalTransformationMatrix(IMatrix u, IMatrix cn, double alfa) {
  // TODO Auto-generated method stub
  return null;
}

public IMatrix getTransformationMatrix(double angle) {
  // TODO Auto-generated method stub
  return null;
}

public IMatrix getInternalVariablesOperator(IMatrix u, IMatrix cn, double nc, IVector quadrants) {
  // TODO Auto-generated method stub
  return null;
}

public double getCoRotatedAxialDeformation(IMatrix u, IMatrix cn) {
  // TODO Auto-generated method stub
  return 0;
}

public IMatrix getR(double alfa) {
  // TODO Auto-generated method stub
  return null;
}

public IMatrix getZ(double alfa) {
  // TODO Auto-generated method stub
  return null;
}

@Override
public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cn) {
// TODO Auto-generated method stub
return null;
}

@Override
public IMatrix modifyDualInternalVariablesOperator(IMatrix e, GeometricProperties gps) {
// TODO Auto-generated method stub
return null;
}

@Override
public IVector modifyDualInternalVariablesVector(IVector s, GeometricProperties gps) {
// TODO Auto-generated method stub
return null;
}

@Override
public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
  // TODO Auto-generated method stub
  return null;
}

@Override
public IMatrix getDualInternalVariablesOperator(IMatrix e) {
  // TODO Auto-generated method stub
  return null;
}
}
