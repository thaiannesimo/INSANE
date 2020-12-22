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

package br.ufmg.dees.insane.continuouspointmodel;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

/**
 * A class representing an analysis model for a material point.
 * 
 * @author Roque Pitangueira, Marcos Fonseca, Jamile Fuina, Anderson Wolenski,
 *         Samuel Penna
 * @since September 2006
 * @version 13/05/2013, last modified may 2013
 */
public abstract class ContinuousPointModel {

  protected static final double ZERO = 0.000000001;

  /**
   * Obtains the matrix that transform the state variable to internal variable.
   * 
   * @param d The matrix with the first derivatives of the shape function
   * @param d2 The matrix with the second derivatives of the shape function
   * @param n The vector with the shape functions
   * @param c The matrix with the coordinates
   * @return The matrix that transform the state variable to internal variable
   */
  public IMatrix getInternalVariableOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    throw new UnsupportedOperationException("Operation not supported");
  }
  
  public IMatrix getNonLinearInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Obtains the matrix that transform the internal variable to dual internal
   * variable.
   * 
   * @param e The material properties.
   * @return The matrix that transform the internal variable to dual internal
   *         variable.
   */
  public IMatrix getDualInternalVariableOperator(IMatrix e) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Obtains the matrix that transform the internal variable to dual internal
   * variable.
   * 
   * @param e The material properties.
   * @return The matrix that transform the internal variable to dual internal
   *         variable.
   */
  public Tensor getDualInternalVariablesOperatorTensor(IMatrix e) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Mounts the compliance matrix of the material properties for the analysis
   * model type.
   * 
   * @param e The matrix of material properties.
   * @return The matrix representing the transformation between dual internal
   *         variable and the internal variable (D)
   */
  public IMatrix getCompliance(IMatrix e) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Mounts the compliance matrix of the material properties for the analysis
   * model type.
   * 
   * @param e The matrix of material properties.
   * @return The matrix representing the transformation between dual internal
   *         variable and the internal variable (D)
   */
  public Tensor getComplianceTensor(IMatrix e) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the transformation matrix.
   * @param angle material direction.
   * @return the transformation matrix
   */
  public IMatrix getMaterialDirectionMatrix(double angle) {
    IMatrix transformation = new IMatrix(this.getNumberOfInternalVariables(), this.getNumberOfInternalVariables());
    transformation.setIdentity();
    return transformation;
  }

  /**
   * Modifies the internal variable operator accordingly the material
   * properties.
   * 
   * @param e The material properties
   * @param p The geometric properties
   * @return The modified internal variable operator accordingly the material
   *         properties
   */
  public abstract IMatrix modifyInternalVariableOperator(IMatrix e, IMatrix p);

  /**
   * Returns the number of internal variables.
   * 
   * @return The number of internal variables
   */
  public abstract int getNumberOfInternalVariables();

  /**
   * Returns the number of dual internal variables.
   * 
   * @return The number of dual internal variables
   */
  public abstract int getNumberOfDualInternalVariables();

  /**
   * Returns the labels of the internal variables.
   * 
   * @return The labels of the internal variables
   */
  public abstract String[] getInternalVariablesLabels();

  /**
   * Returns the labels of the dual internal variables.
   * 
   * @return The labels of the dual internal variables
   */
  public abstract String[] getDualInternalVariablesLabels();

  /**
   * Expands a variable vector to the 3D size.
   * 
   * @param a A variable vector to be expanded
   * @return The expanded vector
   */
  public abstract IVector expandVector(IVector a);

  /**
   * Put a variable into a Tensor format.
   * 
   * @param a A variable in the vector format
   * @return The values of a tensor allocated on a vector.
   */
  public IMatrix toTensor(IVector a) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Reduces a variable vector to the smaller size.
   * 
   * @param a The 3D vector to be reduced
   * @return The reduced vector
   */
  public abstract IVector reducedVector(IVector a);

  /**
   * Put a variable into a Vector format.
   * 
   * @param a A variable in the Tensor format
   * @return The vector format
   */
  public IVector toVector(IMatrix a) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the Label of the point model.
   * 
   * @return The Label of the point model
   */
  public abstract String getLabel();

  /**
   * Obtains the internal variable in tensor format.
   * 
   * @param a The vector containing internal variables of the point.
   * @param b The Material that will be used to obtain material properties.
   * @return The internal variable tensor
   */
  public abstract IMatrix getInternalVariablesTensor(IVector a, IMatrix b);

  /**
   * This method active the Internal Variables Vector.
   * 
   * @param a The internal variable vector.
   * @return The active internal variable tensor.
   */
  public IMatrix getActiveInternalVariablesTensor(IVector a) {
    throw new UnsupportedOperationException("Operation not supported");
  }
  
  public IMatrix getActiveGradDeformationTensor(IVector e) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * This method active the Internal Variables Vector.
   * 
   * @param a The internal variable vector.
   * @return The active internal variable tensor.
   */
  public IMatrix getActiveDualInternalVariablesTensor(IVector a) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the active internal variable.
   * @param a The internal variable vector.
   * @return The active internal variable
   */
  public IVector getActiveInternalVariablesVector(IMatrix a) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the active internal variable.
   * @param a The internal variable vector.
   * @return The active internal variable
   */
  public IVector getActiveDualInternalVariablesVector(IMatrix a) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the strain transformation matrix.
   * @param eigenVectors vectors
   * @return The strain transformation matrix.
   */
  public IMatrix getStrainTransformationMatrix(IMatrix eigenVectors) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the vector with the current variables.
   * @param v The vector with all variables.
   * @return The vector with the current variables.
   */
  public IVector getCurrentVariables(IVector v) {
    return v;
  }

  /**
   * Reduce a tensor to a matrix.
   * 
   * @param tensor the tensor to be reduced.
   * @return the matrix correspondent to tensor
   */
  public abstract IMatrix reduceToMatrix(Tensor tensor);

  /**
   * This method is a factory of the ContinuousPointModel.
   * 
   * @param continuousPModel The label of the Continuous Point Model.
   * @return The Continuous Point Model.
   */
  public static ContinuousPointModel createInstance(String continuousPModel) {
    // Creating a instance of a Continuous Point Model.
    ContinuousPointModel cpm = null;
    if (EulerPoint.class.getSimpleName().equals(continuousPModel)) {
      cpm = new EulerPoint();
    }
    if (KirchhoffPlatePoint.class.getSimpleName().equals(continuousPModel)) {
      cpm = new KirchhoffPlatePoint();
    }
    if (MicroplanePointLeukart.class.getSimpleName().equals(continuousPModel)) {
      cpm = new MicroplanePointLeukart();
    }
    if (MicroplanePointMicropolar.class.getSimpleName().equals(continuousPModel)) {
      cpm = new MicroplanePointMicropolar();
    }
    if (MicroplanePointMicrostretch.class.getSimpleName().equals(continuousPModel)) {
      cpm = new MicroplanePointMicrostretch();
    }
    if (MicroplanePointOzbolt.class.getSimpleName().equals(continuousPModel)) {
      cpm = new MicroplanePointOzbolt();
    }
    if (ReissnerMindlinPlatePoint.class.getSimpleName().equals(continuousPModel)) {
      cpm = new ReissnerMindlinPlatePoint();
    }
    if (ReissnerMindlinPlaneShellPoint.class.getSimpleName().equals(continuousPModel)) {
      cpm = new ReissnerMindlinPlaneShellPoint();
    }
    if (KirchhoffPlaneShellPoint.class.getSimpleName().equals(continuousPModel)) {
      cpm = new KirchhoffPlaneShellPoint();
    }
    if (TimoPoint.class.getSimpleName().equals(continuousPModel)) {
      cpm = new TimoPoint();
    }
    return cpm;
  }
}