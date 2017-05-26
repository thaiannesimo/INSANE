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

import java.util.ArrayList;

import br.ufmg.dees.insane.util.geometricproperties.GeometricProperties;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

/**
 * A class representing an analysis models for a general value applied on 
 * a model, e.g., a load line value applied on a plane stress model (the 
 * so-called base analysis model). The inherited classes define the operations 
 * associated to the Jacobian transformation. Further operations, like the 
 * definition of the state variable operator or the DOFs labels should be 
 * performed by the analysis model defined with the attribute analysis model. 
 * 
 * @author Lapo Gori
 * @since may 2017
 *
 */
public abstract class ValueAnalysisModel extends AnalysisModel {

  private static final long serialVersionUID = 1L;
  
  /**
   * The base analysis model of this value analysis model. This analysis model 
   * is the one associated to the element/support domain which this value is 
   * placed upon. 
   */
  private AnalysisModel baseAnalysisModel;
  
  /**
   * Returns the base analysis model.
   * @return the base analysis model
   */
  public AnalysisModel getBaseAnalysisModel() {
    return baseAnalysisModel;
  }

  /**
   * Set the base analysis model.
   * @param baseAnalysisModel the base analysis model to set
   */
  public void setBaseAnalysisModel(AnalysisModel baseAnalysisModel) {
    this.baseAnalysisModel = baseAnalysisModel;
  }
  
  @Override
  public abstract double getJacobianTransformation(IMatrix dl, IMatrix cN);
  
  /**
   * Returns the jacobian matrix.
   * @param dl The matrix of local derivates
   * @param cN The matrix of nodal coordinates.
   * @return dl * cN The jacobian matrix.
   */
  public abstract IMatrix getJacobian(IMatrix dl, IMatrix cN);
  
  /**
   * Returns the inverse of jacobian matrix.
   * @param a The jacobian matrix.
   * @return the inverse of jacobian matrix.
   */
  public abstract IMatrix invertJacobian(IMatrix a);
  
  @Override
  public IMatrix getStateVariablesOperator(IMatrix d, IVector n, IMatrix c) {
    return this.baseAnalysisModel.getStateVariablesOperator(d, n, c);
  }

  @Override
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  @Override
  public IMatrix getDualInternalVariablesOperator(IMatrix e) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  @Override
  public IMatrix modifyDualInternalVariablesOperator(IMatrix e, GeometricProperties gps) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  @Override
  public IVector modifyDualInternalVariablesVector(IVector s, GeometricProperties gps) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  @Override
  public int getNumberOfInternalVariables() {
    throw new UnsupportedOperationException("Operation not supported");
  }

  @Override
  public int getNumberOfDualInternalVariables() {
    throw new UnsupportedOperationException("Operation not supported");
  }

  @Override
  public String[] getInternalVariablesLabels() {
    throw new UnsupportedOperationException("Operation not supported");
  }

  @Override
  public String[] getDualInternalVariablesLabels() {
    throw new UnsupportedOperationException("Operation not supported");
  }

  @Override
  public String getLabel() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public int getDominion() {
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  @Override
  public StringPointValues getDofLabels() {
    throw new UnsupportedOperationException("Operation not supported");
  }

  @Override
  public ArrayList<StringPointValues> getDofLabels(int n) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  @Override
  public int getNumberOfDof(int n) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  @Override
  public int getDofIndex(String s, int nDof) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  @Override
  public boolean containsDofLabel(String d) {
    throw new UnsupportedOperationException("Operation not supported");
  }

}
