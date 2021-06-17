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
   * Constructs a new TimoshenkoPlaneFrameSPIM.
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
    IMatrix b = new IMatrix(3, 3 * smoothedShapes.getNumCol());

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
    eAux.setElement(2, 2, e.getElement(1, 1) * gps.getInertiaZ()); //E*Iz product 
    return eAux;
  }
  
  
  /*
   * @Override public IMatrix getLocalCartesianNodalCoordsMatrix(IMatrix cn) {
   * // Cn is the global nodal coordinates IMatrix localNodalCoordinates = new
   * IMatrix(cn.getNumRow(), cn.getNumCol());
   * 
   * // Getting the first two nodes of the support domain as a reference double
   * x1 = cn.getElement(0, 0); double y1 = cn.getElement(0, 1); double x2 =
   * cn.getElement(1, 0); double y2 = cn.getElement(1, 1); double distance =
   * Math.pow(Math.pow((x2 - x1), 2) + Math.pow((y2 - y1), 2), 0.5); double sin
   * = (y2 - y1) / distance; double cos = (x2 - x1) / distance;
   * 
   * // Defining the rotation matrix in two dimensional IMatrix rotationMatrix2D
   * = new IMatrix(2, 2); rotationMatrix2D.setElement(0, 0, cos);
   * rotationMatrix2D.setElement(0, 1, sin); rotationMatrix2D.setElement(1, 0,
   * -sin); rotationMatrix2D.setElement(1, 1, cos);
   * 
   * 
   * // Rotating nodal coordinates for (int i = 0; i < cn.getNumRow(); i++) {
   * IVector auxVector = new IVector(2); auxVector = cn.getRowInVectorForm(i);
   * localNodalCoordinates.setRow(i, rotationMatrix2D.mul(auxVector)); } return
   * localNodalCoordinates; }
   */
  
 // 
  @Override
  public IMatrix  getLocalCartesianNodalCoordsMatrix(IMatrix cN) {

    //Global unity vectors (defining the global axis)
    double[] X = {1.0,0.0,0.0};
    double[] Y = {0.0,1.0,0.0};
    double[] Z = {0.0,0.0,1.0};
    
    //Global unity vectors
    IVector globalX = new IVector(X);
    IVector globalY = new IVector(Y);
    IVector globalZ = new IVector(Z);
    
    //Vector (auxiliary) on the local plane 'xz'
    IVector auxVxz = new IVector(3);
    //Vector with its components defined as the difference between the first two rows
    IVector auxCn = new IVector(3);
    for(int i = 0;i < cN.getNumCol();i++) {
    auxCn.setElement(i, cN.getElement(1, i) - cN.getElement(0, i));
    }   
    //Distance between the first two rows (points) of the matrix cn
    double distance = 0.0;
    for(int i = 0;i < cN.getNumCol();i++) {
    distance = distance + Math.pow(auxCn.getElement(i), 2);
    }   
   distance = Math.pow(distance, 0.5);
   
    //Defining the local axis 'x'
    double[] x = {auxCn.getElement(0)/distance,auxCn.getElement(1)/distance,
        auxCn.getElement(2)/distance};
   
    IVector localX = new IVector(x);
    IVector localY = new IVector(3);
    IVector localZ = new IVector(3);
    
    auxVxz.setElement(0, 0.0);
    auxVxz.setElement(1, 0.0);
    auxVxz.setElement(2, 1.0);
    
    localY.set(auxVxz.cross(localX).scale2((1/auxVxz.norm())));
    localZ.set(localX.cross(localY));
    
    //Matrix of the local coordinates (after the transformation)
    IMatrix transform = new IMatrix(3,3);
    
    transform.setElement(0, 0, localX.dot(globalX));
    transform.setElement(0, 1, localX.dot(globalY));
    transform.setElement(0, 2, localX.dot(globalZ));
    
    transform.setElement(1, 0, localY.dot(globalX));
    transform.setElement(1, 1, localY.dot(globalY));
    transform.setElement(1, 2, localY.dot(globalZ));
    
    transform.setElement(2, 0, localZ.dot(globalX));
    transform.setElement(2, 1, localZ.dot(globalY)); 
    transform.setElement(2, 2, localZ.dot(globalZ));
    
    for(int i = 0;i < cN.getNumRow();i++) {
      cN.setRow(i, transform.mul(cN.getRowInVectorForm(i)));
    }   
    return cN;
  }
  
  //@Override
  public IMatrix getRotationMatrixStiffness(IMatrix cN) {
  //Global unity vectors (defining the global axis)
    double[] X = {1.0,0.0,0.0};
    double[] Y = {0.0,1.0,0.0};
    double[] Z = {0.0,0.0,1.0};
    
    //Global unity vectors
    IVector globalX = new IVector(X);
    IVector globalY = new IVector(Y);
    IVector globalZ = new IVector(Z);
    
    //Vector (auxiliary) on the local plane 'xz'
    IVector auxVxz = new IVector(3);
    //Vector with its components defined as the difference between the first two rows
    IVector auxCn = new IVector(3);
    for(int i = 0;i < cN.getNumCol();i++) {
    auxCn.setElement(i, cN.getElement(1, i) - cN.getElement(0, i));
    }   
    //Distance between the first two rows (points) of the matrix cn
    double distance = 0.0;
    for(int i = 0;i < cN.getNumCol();i++) {
    distance = distance + Math.pow(auxCn.getElement(i), 2);
    }   
   distance = Math.pow(distance, 0.5);
   
    //Defining the local axis 'x'
    double[] x = {auxCn.getElement(0)/distance,auxCn.getElement(1)/distance,
        auxCn.getElement(2)/distance};
   
    IVector localX = new IVector(x);
    IVector localY = new IVector(3);
    IVector localZ = new IVector(3);
    
    auxVxz.setElement(0, 0.0);
    auxVxz.setElement(1, 0.0);
    auxVxz.setElement(2, 1.0);
    
    localY.set(auxVxz.cross(localX).scale2((1/auxVxz.norm())));
    localZ.set(localX.cross(localY));
    
    //Matrix of the local coordinates (after the transformation)
    IMatrix transform = new IMatrix(3,3);
    
    transform.setElement(0, 0, localX.dot(globalX));
    transform.setElement(0, 1, localX.dot(globalY));
    transform.setElement(0, 2, localX.dot(globalZ));
    
    transform.setElement(1, 0, localY.dot(globalX));
    transform.setElement(1, 1, localY.dot(globalY));
    transform.setElement(1, 2, localY.dot(globalZ));
    
    transform.setElement(2, 0, localZ.dot(globalX));
    transform.setElement(2, 1, localZ.dot(globalY)); 
    transform.setElement(2, 2, localZ.dot(globalZ));  
    
    return transform;
    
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
