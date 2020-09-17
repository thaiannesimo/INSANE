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

package br.ufmg.dees.insane.materialmedia.constitutivemodel.filter;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.continuouspointmodel.ContinuousPointModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * This class represents a unified constitutive model filter.
 * @author Samuel Silva Penna
 * @since 12/05/2010
 * @version 22/11/2012, last modified November 2012
 */
public class UnifiedConstitutiveModelFilter extends ConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  /** The transformation matrix. */
  public static final String TRANSFORMATION_MATRIX = "TRANSFORMATION_MATRIX";
  
  /** The strain tensor. */
  public static final String STRAIN_TENSOR = "STRAIN_TENSOR";
  
  /** The stress tensor. */
  public static final String STRESS_TENSOR = "STRESS_TENSOR";

  public static final double ZERO = 0.000000001;
  
  private boolean isSymmetrized = false;

  /** Constructs this Constitutive Model. */
  public UnifiedConstitutiveModelFilter() {
  }

  /**
   * getElasticTensor.
   * @param am The analysis model.
   * @param mat The material model.
   * @param cv The constitutives variables.
   * @return the secant tensor.
   */
  public Tensor getElasticTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor secantOperator = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    return secantOperator;
  }

  /**
   * getElasticTensor.
   * @param cpm The Continuous Point Model.
   * @param mat The material model.
   * @param cv The constitutives variables.
   * @return The elastic tensor for Continuous Point Model.
   */
  public Tensor getElasticTensor(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
    Tensor secantOperator = new Tensor(cpm.getDualInternalVariablesOperatorTensor(mat.getPs()));
    return secantOperator;
  }

  /**
   * getSecantTensor.
   * @param am The analysis model.
   * @param mat The material model.
   * @param cv The constitutives variables.
   * @return The secant tensor for Analysis Model.
   */
  public Tensor getSecantTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    throw new UnsupportedOperationException("This is not a valid operation!");
  }

  /**
   * getSecantTensor.
   * Mounts the secant constitutive tensor for the informed internal variable.
   * @param cpm The ContinuousPointModel.
   * @param mat The material model.
   * @param cv The constitutives variables.
   * @return The secant tensor for Continuous Point Model.
   */
  public Tensor getSecantTensor(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
    throw new UnsupportedOperationException("This is not a valid operation!");
  }

  /**
   * getInelasticPotential.
   * @param am The analysis model.
   * @param mat The material model.
   * @param cv The constitutives variables.
   * @return The Inelastic Potential tensor.
   */
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    throw new UnsupportedOperationException("This is not a valid operation!");
  }

  /**
   * getInelasticPotential.
   * @param cpm The analysis model.
   * @param mat The material model.
   * @param cv The constitutives variables.
   * @return The Inelastic Potential tensor.
   */
  public Tensor getInelasticPotential(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
    throw new UnsupportedOperationException("This is not a valid operation!");
  }
  
  /**
   * @param am The analysis model.
   * @param mat The material model.
   * @param cv The constitutives variables.
   * @return The Algor mod matrix.
   */
  public IMatrix getp(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    throw new UnsupportedOperationException("This is not a valid operation!");
  }

  /**
   * getInelasticGrad.
   * @param am The analysis model.
   * @param mat The material model.
   * @param cv The constitutives variables.
   * @return The Inelastic Grad tensor.
   */
  public Tensor getInelasticGrad(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    throw new UnsupportedOperationException("This is not a valid operation!");
  }

  /**
   * getLoadingFunctionPotential.
   * @param am The analysis model.
   * @param mat The material model.
   * @param cv The constitutives variables.
   * @return The loading function potential tensor.
   */
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    throw new UnsupportedOperationException("This is not a valid operation!");
  }

  /**
   * This method calculated the Loading Function Potential.
   * @param cpm The Continuous Point Model.
   * @param mat The material model.
   * @param cv The constitutives variables.
   * @return The loading function potential tensor.
   */
  public Tensor getLoadingFunctionPotential(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
    throw new UnsupportedOperationException("This is not a valid operation!");
  }

  /**
   * This method calculated the Hardening Softening Potential.
   * @param cpm The Continuous Point Model.
   * @param mat The material model.
   * @param cv The constitutives variables.
   * @return The Hardening/Softening Potential tensor.
   */
  public Tensor getHardeningSofteningPotential(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
    throw new UnsupportedOperationException("This is not a valid operation!");
  }

  /**
   * getHardeningSofteningPotential.
   * @param am The analysis model.
   * @param mat The material model.
   * @param cv The constitutives variables.
   * @return The Hardening/Softening Potential tensor.
   */
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    throw new UnsupportedOperationException("This is not a valid operation!");
  }

  /**
   * Update the constitutives variables.
   * @param e A vector representing the material point internal variable.
   * @param am The analysis model of the constitutiveModel owner.
   * @param mat The material of the constitutiveModel owner.
   * @param cv A HashMap with constitutive variables of the constitutiveModel owner.
   * @param previous A HashMap with constitutive variables that must be stored.
   * @throws Exception unsupported operation exception.
   */
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    throw new UnsupportedOperationException("Constituive model not valid!");
  }

  /**
   * Update the constitutives variables.
   * @param e A vector representing the material point internal variable.
   * @param cpm The continuous point model of the constitutiveModel owner.
   * @param mat The material of the constitutiveModel owner.
   * @param cv A HashMap with constitutive variables of the constitutiveModel owner.
   * @param previous A HashMap with constitutive variables that must be stored.
   * @throws Exception unsupported operation exception.
   */
  public void updateConstitutivesVariables(IVector e, ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    throw new UnsupportedOperationException("Constituive model not valid!");
  }

  public int getNumberOfPreviousVariables() {
    throw new UnsupportedOperationException("This is not a valid parameter!");
  }

  public int getNumberOfVariables() {
    throw new UnsupportedOperationException("This is not a valid parameter!");
  }

  /**
   * Returns the constitutive variables labels.
   * @return Returns the constitutive variables labels.
   */
  public String[] getConstitutiveVariablesLabels() {
    throw new UnsupportedOperationException("This is not a valid parameter!");
  }

  /**
   * init.
   * @param previous The previous constitutives variables.
   * @param cv The constitutives variables.
   * @param am The analysis model.
   * @param mat The material model.
   */
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    throw new UnsupportedOperationException("This is not a valid operation!");
  }

  /**
   * init.
   * @param previous The previous constitutives variables.
   * @param cv The constitutives variables.
   * @param cpm the continuous point model.
   * @param mat The material model.
   */
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, ContinuousPointModel cpm, Material mat) {
    throw new UnsupportedOperationException("This is not a valid operation!");
  }

  /**
   * update.
   * @param previous The previous constitutives variables.
   * @param cv The constitutives variables.
   */
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    throw new UnsupportedOperationException("This is not a valid operation!");
  }

  /**
   * Return the boolean.
   * @return The isSymmetrized the boolean.
   */
  public boolean isSymmetrized() {
    return isSymmetrized;
  }

  /**
   * Set the boolean to isSymmetrized.
   * @param isSymmetrized the isSymmetrized to set
   */
  public void setSymmetrized(boolean isSymmetrized) {
    this.isSymmetrized = isSymmetrized;
  }

  @Override
  public void getDegenerationAverageValues(Degeneration dgn, ArrayList<Degeneration> previousDegenerations) {
    // TODO Auto-generated method stub
    
  }

  @Override
  public void extrapolate(Degeneration dgn, ArrayList<Degeneration> previousDegenerations) {
    // TODO Auto-generated method stub
    
  }

}