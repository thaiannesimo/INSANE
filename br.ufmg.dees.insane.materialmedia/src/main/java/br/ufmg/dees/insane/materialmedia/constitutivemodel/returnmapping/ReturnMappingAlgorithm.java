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

package br.ufmg.dees.insane.materialmedia.constitutivemodel.returnmapping;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.continuouspointmodel.ContinuousPointModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.elastoplasticmodels.ElastoPlasticConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.HashMap;

/**
 * A class representing a return Mapping Algorithm.
 * @author Danilo Bento Oliveira, Samuel Silva Penna;
 * @since Abril 2015
 */
public abstract class ReturnMappingAlgorithm {

  private String label;

  /**
   * Returns the label of this ReturnMappingAlgorithm.
   * @return Returns the label.
   */
  public String getLabel() {
    return label;
  }

  /**
   * Sets Label.
   * @param label the label to set
   */

  public void setLabel(String label) {
    this.label = label;
  }

  /**
   * Return Mapping Algorithm algorithm.
   * @param e strain vector
   * @param filter the filter to set
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @throws ReturnNotAchieved exception
   */
  public abstract void returnMappingAlgorithm(IVector e, ElastoPlasticConstitutiveModelFilter filter, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous)
      throws ReturnNotAchieved;
  
  /**
   * Return Mapping Algorithm algorithm.
   * @param e strain vector
   * @param filter the filter to set
   * @param cpm cpm
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @throws ReturnNotAchieved exception
   */
  public abstract void returnMappingAlgorithm(IVector e, ElastoPlasticConstitutiveModelFilter filter, ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous)
      throws ReturnNotAchieved;

  /**
   * The method is a factory of the INSANE analysis models.
   * @param rm an string Identifying an analysis model.
   * @return a instance of an specified analysis model.
   */
  public static ReturnMappingAlgorithm createInstance(String rm) {
    ReturnMappingAlgorithm returnMappingAlgorithm = null;
    if (rm.equals("ClosestPointProjection")) {
      returnMappingAlgorithm = new ClosestPointProjection();
      return returnMappingAlgorithm;
    } else if (rm.equals("FSCPP")) {
      returnMappingAlgorithm = new FiniteStrainClosestPointProjection();
      return returnMappingAlgorithm;
    } else if (rm.equals("CuttingPlane")) {
      returnMappingAlgorithm = new CuttingPlane();
      return returnMappingAlgorithm;
    } else if (rm.equals("FSCuttingPlane")) {
      returnMappingAlgorithm = new FiniteStrainCuttingPlane();
      return returnMappingAlgorithm;
    } else if (rm.equals("Implex")) {
      returnMappingAlgorithm = new Implex();
      return returnMappingAlgorithm;
    } else if (rm.equals("FSImplex")) {
      returnMappingAlgorithm = new FiniteStrainImplex();
      return returnMappingAlgorithm;
    }else if (rm.equals("MicromorphicClosetPointProjection")) {
      returnMappingAlgorithm = new MicromorphicClosetPointProjection();
      return returnMappingAlgorithm;
    } else {
      returnMappingAlgorithm = new ClosestPointProjection();
      return returnMappingAlgorithm;
    }
  }

  /**
   * Checks if an given returnMappingAlgorithm is combinable with this constitutive model.
   * @param am The analysis model to be checked.
   * @return Returns true if the analysis model is combinable with this constitutive model.
   */
  public boolean isCombinable(AnalysisModel am) {
    throw new UnsupportedOperationException("This is not a valid parameter!");
  }
  
  /**
   * Checks if an given returnMappingAlgorithm is combinable with this constitutive model.
   * @param am The analysis model to be checked.
   * @return Returns true if the analysis model is combinable with this constitutive model.
   */
  public boolean isCombinable(ContinuousPointModel cpm) {
    throw new UnsupportedOperationException("This is not a valid parameter!");
  }

  /**
   * ReturnNotAchieved.
   * @author Samuel Silva Penna A class for a exception.
   */
  final class ReturnNotAchieved extends Exception {
    private static final long serialVersionUID = 1L;

    /**
     * Constructor.
     * @param message message
     */
    ReturnNotAchieved(String message) {
      super("Return not achieved with the " + message + " algorithm");
    }

  }

}