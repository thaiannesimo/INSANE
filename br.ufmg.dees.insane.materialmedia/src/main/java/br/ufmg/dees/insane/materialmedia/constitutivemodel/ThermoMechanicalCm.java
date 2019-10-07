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

package br.ufmg.dees.insane.materialmedia.constitutivemodel;

import java.util.HashMap;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.ThermoMechanicalAm;
import br.ufmg.dees.insane.continuouspointmodel.ContinuousPointModel;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.ThermoMechanicalMaterial;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

/**
 * A class representing a thermo-structural constitutive model.
 * @author Guilherme Botelho, Rodrigo Peixoto, Roque Pitangueira
 * @since November 2018
 */
public class ThermoMechanicalCm extends MultiphysicsConstitutiveModel {
  
  //Keys to change the active behavior
  public static boolean THERMAL = true;
  public static boolean MECHANICAL = false;
  
  private boolean activePhysics;
  
  //Inner references to both Analysis Models
  private ConstitutiveModel thermalConstitutiveModel;
  private ConstitutiveModel mechanicalConstitutiveModel;

  /**
   * The empty constructor.
   */
  public ThermoMechanicalCm() {
    super();
    this.activePhysics = THERMAL;
  }

  /**
   * The complete constructor.
   */
  public ThermoMechanicalCm(ConstitutiveModel thermalConstitutiveModel,
      ConstitutiveModel mechanicalConstitutiveModel) {
    super();
    this.thermalConstitutiveModel = thermalConstitutiveModel;
    this.mechanicalConstitutiveModel = mechanicalConstitutiveModel;
    this.activePhysics = THERMAL;
  }
  
  /**
   * Set the mechanical constitutive model of this constitutive model object.
   * @param am The mechanical constitutive model.
   */
  public void setMechanicalMultiphysicsConstitutiveModel(ConstitutiveModel cm) {
    this.mechanicalConstitutiveModel = cm;
  }

  /**
   * Set the thermal constitutive model of this constitutive model object.
   * @param am The thermal constitutive model.
   */
  public void setThermalMultiphysicsConstitutiveModel(ConstitutiveModel cm) {
    this.thermalConstitutiveModel = cm;
  }
  
  /**
   * Get the thermal constitutive model of this constitutive model object.
   */
  public ConstitutiveModel getThermalConstitutiveModel() {
    return thermalConstitutiveModel;
  }

  /**
   * Get the mechanical constitutive model of this constitutive model object.
   */
  public ConstitutiveModel getMechanicalConstitutiveModel() {
    return mechanicalConstitutiveModel;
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
      return "MECHANICAL";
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
  public void check(Material mat) throws MaterialNotValid {
    if (activePhysics == THERMAL) {
      thermalConstitutiveModel.check(((ThermoMechanicalMaterial)mat).getThermalMaterial());
    } else {
      mechanicalConstitutiveModel.check(((ThermoMechanicalMaterial)mat).getMechanicalMaterial());
    }
  }
  
  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    if (activePhysics == THERMAL) {
      thermalConstitutiveModel.update(previous, cv);
    } else {
      mechanicalConstitutiveModel.update(previous, cv);
    }
  }
  
//  @Override
//  public String getLabel() {
//    if (activePhysics == THERMAL) {
//      return thermalConstitutiveModel.getLabel();
//    } else {
//      return mechanicalConstitutiveModel.getLabel();
//    }
//  }
  
  @Override
  public int getNumberOfVariables() {
    if (activePhysics == THERMAL) {
      return thermalConstitutiveModel.getNumberOfVariables();
    } else {
      return mechanicalConstitutiveModel.getNumberOfVariables();
    }
  }


  @Override
  public int getNumberOfPreviousVariables() {
    if (activePhysics == THERMAL) {
      return thermalConstitutiveModel.getNumberOfPreviousVariables();
    } else {
      return mechanicalConstitutiveModel.getNumberOfPreviousVariables();
    }
  }

  @Override
  public boolean isCombinable(AnalysisModel a) {
    if (activePhysics == THERMAL) {
      return thermalConstitutiveModel.isCombinable(a);
    } else {
      return mechanicalConstitutiveModel.isCombinable(a);
    }
  }
  
  public IMatrix mountC(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    if (activePhysics == THERMAL) {
      return thermalConstitutiveModel.mountC(((ThermoMechanicalAm)am).getThermalAnalysisModel(), ((ThermoMechanicalMaterial)mat).getThermalMaterial(), cv);
    } else {
      return mechanicalConstitutiveModel.mountC(((ThermoMechanicalAm)am).getMechanicalAnalysisModel(), ((ThermoMechanicalMaterial)mat).getMechanicalMaterial(), cv);
    }
  }
  
  public IMatrix mountC(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) throws Exception {
    if (activePhysics == THERMAL) {
      return thermalConstitutiveModel.mountC(cpm, ((ThermoMechanicalMaterial)mat).getThermalMaterial(), cv);
    } else {
      return mechanicalConstitutiveModel.mountC(cpm, ((ThermoMechanicalMaterial)mat).getMechanicalMaterial(), cv);
    }
  }
  
  public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    if (activePhysics == THERMAL) {
      return thermalConstitutiveModel.mountCt(((ThermoMechanicalAm)am).getThermalAnalysisModel(), ((ThermoMechanicalMaterial)mat).getThermalMaterial(), cv);
    } else {
      return mechanicalConstitutiveModel.mountCt(((ThermoMechanicalAm)am).getMechanicalAnalysisModel(), ((ThermoMechanicalMaterial)mat).getMechanicalMaterial(), cv);
    }
  }
  
  public IMatrix mountCt(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    if (activePhysics == THERMAL) {
      return thermalConstitutiveModel.mountCt(cpm, ((ThermoMechanicalMaterial)mat).getThermalMaterial(), cv,previous);
    } else {
      return mechanicalConstitutiveModel.mountCt(cpm, ((ThermoMechanicalMaterial)mat).getMechanicalMaterial(), cv,previous);
    }
  }
  
  public Tensor mountCtTensor(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) throws Exception {
    if (activePhysics == THERMAL) {
      return thermalConstitutiveModel.mountCtTensor(cpm, ((ThermoMechanicalMaterial)mat).getThermalMaterial(), cv);
    } else {
      return mechanicalConstitutiveModel.mountCtTensor(cpm, ((ThermoMechanicalMaterial)mat).getMechanicalMaterial(), cv);
    }
  }
  
  public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    if (activePhysics == THERMAL) {
      return thermalConstitutiveModel.mountCs(((ThermoMechanicalAm)am).getThermalAnalysisModel(), ((ThermoMechanicalMaterial)mat).getThermalMaterial(), cv);
    } else {
      return mechanicalConstitutiveModel.mountCs(((ThermoMechanicalAm)am).getMechanicalAnalysisModel(), ((ThermoMechanicalMaterial)mat).getMechanicalMaterial(), cv);
    }
  }
  
  public IMatrix mountCs(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) throws Exception {
    if (activePhysics == THERMAL) {
      return thermalConstitutiveModel.mountCs(cpm, ((ThermoMechanicalMaterial)mat).getThermalMaterial(), cv);
    } else {
      return mechanicalConstitutiveModel.mountCs(cpm, ((ThermoMechanicalMaterial)mat).getMechanicalMaterial(), cv);
    }
  }
    
  public Tensor mountCsTensor(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) throws Exception {
    if (activePhysics == THERMAL) {
      return thermalConstitutiveModel.mountCsTensor(cpm, ((ThermoMechanicalMaterial)mat).getThermalMaterial(), cv);
    } else {
      return mechanicalConstitutiveModel.mountCsTensor(cpm, ((ThermoMechanicalMaterial)mat).getMechanicalMaterial(), cv);
    }
  }
  
  public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    if (activePhysics == THERMAL) {
      return thermalConstitutiveModel.mountDualInternalVariableVector(e, ((ThermoMechanicalAm)am).getThermalAnalysisModel(), ((ThermoMechanicalMaterial)mat).getThermalMaterial(), cv, previous);
    } else {
      return mechanicalConstitutiveModel.mountDualInternalVariableVector(e, ((ThermoMechanicalAm)am).getMechanicalAnalysisModel(), ((ThermoMechanicalMaterial)mat).getMechanicalMaterial(), cv, previous);
    }
  }
  
  public IVector mountDualInternalVariableVector(IVector e, ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    if (activePhysics == THERMAL) {
      return thermalConstitutiveModel.mountDualInternalVariableVector(e, cpm, ((ThermoMechanicalMaterial)mat).getThermalMaterial(), cv, previous);
    } else {
      return mechanicalConstitutiveModel.mountDualInternalVariableVector(e, cpm, ((ThermoMechanicalMaterial)mat).getMechanicalMaterial(), cv, previous);
    }
  }
  
  public void check(AnalysisModel am) throws AnalysisModelNotValid {
    if (activePhysics == THERMAL) {
      thermalConstitutiveModel.check(((ThermoMechanicalAm)am).getThermalAnalysisModel());
    } else {
      mechanicalConstitutiveModel.check(((ThermoMechanicalAm)am).getMechanicalAnalysisModel());
    }
  }
  
  public void check(ContinuousPointModel cpm) throws ContinuousPointModelNotValid {
    if (activePhysics == THERMAL) {
      thermalConstitutiveModel.check(cpm);
    } else {
      mechanicalConstitutiveModel.check(cpm);
    }
  }
  
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    if (activePhysics == THERMAL) {
      thermalConstitutiveModel.init(previous, cv, ((ThermoMechanicalAm)am).getThermalAnalysisModel(), ((ThermoMechanicalMaterial)mat).getThermalMaterial());
    } else {
      mechanicalConstitutiveModel.init(previous, cv, ((ThermoMechanicalAm)am).getMechanicalAnalysisModel() , ((ThermoMechanicalMaterial)mat).getMechanicalMaterial());
    }
  }
  
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, ContinuousPointModel cpm, Material mat) {
    if (activePhysics == THERMAL) {
      thermalConstitutiveModel.init(previous, cv, cpm, ((ThermoMechanicalMaterial)mat).getThermalMaterial());
    } else {
      mechanicalConstitutiveModel.init(previous, cv, cpm, ((ThermoMechanicalMaterial)mat).getMechanicalMaterial());
    }
  }
  
  public String[] getConstitutiveVariablesLabels() {
    if (activePhysics == THERMAL) {
      return thermalConstitutiveModel.getConstitutiveVariablesLabels();
    } else {
      return mechanicalConstitutiveModel.getConstitutiveVariablesLabels();
    }
  }
  

}
