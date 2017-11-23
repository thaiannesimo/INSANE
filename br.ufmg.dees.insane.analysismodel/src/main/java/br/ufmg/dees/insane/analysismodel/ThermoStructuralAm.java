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
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

/**
 * A class representing a thermo-structural analysis model.
 * @author Guilherme Botelho, Rodrigo Peixoto, Roque Pitangueira
 * @since November 2017
 */
public class ThermoStructuralAm extends AnalysisModel {
  
  private static final long serialVersionUID = 1L;
  
  //Keys to change the active behavior
  public static boolean THERMAL = true;
  public static boolean STRUCTURAL = false;
  
  private boolean activePhysics;
  
  //Inner references to both Analysis Models
  private AnalysisModel thermalAnalysisModel;
  private AnalysisModel structuralAnalysisModel;
  
  /**
   * The empty constructor.
   */
  public ThermoStructuralAm() {
    super();
    this.activePhysics = THERMAL;
  }

  /**
   * The complete constructor.
   */
  public ThermoStructuralAm(AnalysisModel thermalAnalysisModel,
      AnalysisModel structuralAnalysisModel) {
    super();
    this.thermalAnalysisModel = thermalAnalysisModel;
    this.structuralAnalysisModel = structuralAnalysisModel;
    this.activePhysics = THERMAL;
  }  
  
  /**
   * Set the structural analysis model of this analysis model object.
   * @param am The structural analysis model.
   */
  public void setStructuralMultiphysicsAnalysisModel(AnalysisModel am) {
    this.structuralAnalysisModel = am;
  }

  /**
   * Set the thermal analysis model of this analysis model object.
   * @param am The thermal analysis model.
   */
  public void setThermalMultiphysicsAnalysisModel(AnalysisModel am) {
    this.thermalAnalysisModel = am;
  }

  /**
   * Get the thermal analysis model of this analysis model object.
   */
  public AnalysisModel getThermalAnalysisModel() {
    return thermalAnalysisModel;
  }

  /**
   * Get the structural analysis model of this analysis model object.
   */
  public AnalysisModel getStructuralAnalysisModel() {
    return structuralAnalysisModel;
  }
  
  /**
   * Inform the user whether the active physics is the thermal or not.
   */
  public boolean isActivePhysicsThermal() {
    if (activePhysics == THERMAL) {
      return true;
    } else {
      return false;
    }
  }

  /**
   * Inform the user the active physics as a String.
   * @return The active physics.
   */
  public String getActivePhysics() {
    if (activePhysics == THERMAL) {
      return "THERMAL";
    } else {
      return "STRUCTURAL";
    }
  }

  /**
   * Set the active physics. Use one of the static variables of this class as the parameter.
   * @param activePhysics The physics to be activated. 
   */
  public void setActivePhysics(boolean activePhysics) {
    this.activePhysics = activePhysics;
  }
  
  @Override
  public BooleanPointValues getTemperatureAffectedInternalVariables() {
    if (activePhysics == THERMAL) {
      return null;
    } else {
      return structuralAnalysisModel.getTemperatureAffectedInternalVariables();
    }
  }

  @Override
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    if (activePhysics == THERMAL) {
      return thermalAnalysisModel.getInternalVariablesOperator(d, d2,n,c);
    } else {
      return structuralAnalysisModel.getInternalVariablesOperator(d, d2,n,c);
    }
  }

  @Override
  public IMatrix getDualInternalVariablesOperator(IMatrix e) {
    if (activePhysics == THERMAL) {
      return thermalAnalysisModel.getDualInternalVariablesOperator(e);
    } else {
      return structuralAnalysisModel.getDualInternalVariablesOperator(e);
    }
  }

  @Override
  public IMatrix modifyDualInternalVariablesOperator(IMatrix e, GeometricProperties gps) {
    if (activePhysics == THERMAL) {
      return thermalAnalysisModel.modifyDualInternalVariablesOperator(e,gps);
    } else {
      return structuralAnalysisModel.modifyDualInternalVariablesOperator(e,gps);
    }
  }

  @Override
  public IVector modifyDualInternalVariablesVector(IVector s, GeometricProperties gps) {
    if (activePhysics == THERMAL) {
      return thermalAnalysisModel.modifyDualInternalVariablesVector(s,gps);
    } else {
      return structuralAnalysisModel.modifyDualInternalVariablesVector(s,gps);
    }
  }

  @Override
  public IMatrix getStateVariablesOperator(IMatrix d, IVector n, IMatrix c) {
    if (activePhysics == THERMAL) {
      return thermalAnalysisModel.getStateVariablesOperator(d,n,c);
    } else {
      return structuralAnalysisModel.getStateVariablesOperator(d,n,c);
    }
  }

  @Override
  public int getNumberOfInternalVariables() {
    if (activePhysics == THERMAL) {
      return thermalAnalysisModel.getNumberOfInternalVariables();
    } else {
      return structuralAnalysisModel.getNumberOfInternalVariables();
    }
  }

  @Override
  public int getNumberOfDualInternalVariables() {
    if (activePhysics == THERMAL) {
      return thermalAnalysisModel.getNumberOfDualInternalVariables();
    } else {
      return structuralAnalysisModel.getNumberOfDualInternalVariables();
    }
  }

  @Override
  public String[] getInternalVariablesLabels() {
    if (activePhysics == THERMAL) {
      return thermalAnalysisModel.getInternalVariablesLabels();
    } else {
      return structuralAnalysisModel.getInternalVariablesLabels();
    }
  }

  @Override
  public String[] getDualInternalVariablesLabels() {
    if (activePhysics == THERMAL) {
      return thermalAnalysisModel.getDualInternalVariablesLabels();
    } else {
      return structuralAnalysisModel.getDualInternalVariablesLabels();
    }
  }

  @Override
  public String getLabel() {
    return "ThermoStructuralAm";
  }

  @Override
  public int getDominion() {
    if (activePhysics == THERMAL) {
      return thermalAnalysisModel.getDominion();
    } else {
      return structuralAnalysisModel.getDominion();
    }
  }

  @Override
  public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
    if (activePhysics == THERMAL) {
      return thermalAnalysisModel.getTransformationMatrix(dl,cN);
    } else {
      return structuralAnalysisModel.getTransformationMatrix(dl,cN);
    }
  }

  @Override
  public StringPointValues getDofLabels() {
    if (activePhysics == THERMAL) {
      return thermalAnalysisModel.getDofLabels();
    } else {
      return structuralAnalysisModel.getDofLabels();
    }
  }

  @Override
  public ArrayList<StringPointValues> getDofLabels(int n) {
    if (activePhysics == THERMAL) {
      return thermalAnalysisModel.getDofLabels(n);
    } else {
      return structuralAnalysisModel.getDofLabels(n);
    }
  }

  @Override
  public int getNumberOfDof(int n) {
    if (activePhysics == THERMAL) {
      return thermalAnalysisModel.getNumberOfDof(n);
    } else {
      return structuralAnalysisModel.getNumberOfDof(n);
    }
  }

  @Override
  public int getDofIndex(String s, int nDof) {
    if (activePhysics == THERMAL) {
      return thermalAnalysisModel.getDofIndex(s,nDof);
    } else {
      return structuralAnalysisModel.getDofIndex(s,nDof);
    }
  }

  @Override
  public boolean containsDofLabel(String d) {
    if (activePhysics == THERMAL) {
      return thermalAnalysisModel.containsDofLabel(d);
    } else {
      return structuralAnalysisModel.containsDofLabel(d);
    }
  }
  
  @Override
  public IMatrix modifyInternalVariablesOperator(IMatrix e, IMatrix p) {
    if (activePhysics == THERMAL) {
      return thermalAnalysisModel.modifyInternalVariablesOperator(e,p);
    } else {
      return structuralAnalysisModel.modifyInternalVariablesOperator(e,p);
    }
  }
  
  @Override
  public double getJacobianTransformation(IMatrix dl, IMatrix cN) {
    if (activePhysics == THERMAL) {
      return thermalAnalysisModel.getJacobianTransformation(dl,cN);
    } else {
      return structuralAnalysisModel.getJacobianTransformation(dl,cN);
    }
  }
  
  @Override
  public double getIntegrationFactor(IVector n, IMatrix cN, GeometricProperties gps) {
    if (activePhysics == THERMAL) {
      return thermalAnalysisModel.getIntegrationFactor(n,cN,gps);
    } else {
      return structuralAnalysisModel.getIntegrationFactor(n,cN,gps);
    }
  }
}
