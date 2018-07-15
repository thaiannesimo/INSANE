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

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import java.util.HashMap;

/**
 * A class representing a thermo-structural constitutive model.
 * @author Guilherme Botelho, Rodrigo Peixoto, Roque Pitangueira
 * @since November 2017
 */
public class LinearThermoMechanicalConstModel extends ConstitutiveModel {
  
  //Keys to change the active properties
  public static boolean THERMAL = true;
  public static boolean MECHANICAL = false;  
  private boolean activePhysics;
  
  //Inner references to both Constitutive Models
  private LinearElasticConstModel mechanicalCm;
  private LinearHeatTransferConstitutiveModel thermalCm;  
  
  /**
   * Constructs this Constitutive Model.
   */
  public LinearThermoMechanicalConstModel() {
    this.mechanicalCm = new LinearElasticConstModel();
    this.thermalCm = new LinearHeatTransferConstitutiveModel();
    this.activePhysics = THERMAL;
  }
  
  
  /**
   * Returns the active physics into a string.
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
  public IMatrix mountC(AnalysisModel am, Material mat, HashMap<Object, Object> cv)
      throws Exception {
    if (activePhysics == THERMAL) {
      return thermalCm.mountC(am, mat, cv);
    } else {
      return mechanicalCm.mountC(am, mat, cv);
    }
  }
  
  @Override
  public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv)
      throws Exception {
    if (activePhysics == THERMAL) {
      return thermalCm.mountCs(am, mat, cv);
    } else {
      return mechanicalCm.mountCs(am, mat, cv);
    }
  }

  @Override
  public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv)
      throws Exception {
    if (activePhysics == THERMAL) {
      return thermalCm.mountCt(am, mat, cv);
    } else {
      return mechanicalCm.mountCt(am, mat, cv);
    }
  }
  
  @Override
  public IVector mountDualInternalVariableVector(
      IVector e, AnalysisModel am, Material mat,
      HashMap<Object, Object> cv, HashMap<Object, Object> pr) throws Exception {          
    if (activePhysics == THERMAL) {
      return thermalCm.mountDualInternalVariableVector(e, am, mat, cv, pr);
    } else {
      return mechanicalCm.mountDualInternalVariableVector(e, am, mat, cv, pr);
    }
  }
  
  @Override
  public void init(HashMap<Object, Object> previous,
      HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    if (activePhysics == THERMAL) {
      thermalCm.init(previous, cv, am, mat);
    } else {
      mechanicalCm.init(previous, cv, am, mat);
    }
  }
  
  @Override
  public void check(Material mat) throws MaterialNotValid {
    if (activePhysics == THERMAL) {
      thermalCm.check(mat);
    } else {
      mechanicalCm.check(mat);
    }
  }
  
  
  
  @Override
  public void check(AnalysisModel am) throws AnalysisModelNotValid {
    if (activePhysics == THERMAL) {
      thermalCm.check(am);
    } else {
      mechanicalCm.check(am);
    }
  } 
  

  @Override
  public String getLabel() {
    return "LinearThermoMechanicalConstModel";    
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    if (activePhysics == THERMAL) {
      thermalCm.update(previous, cv);
    } else {
      mechanicalCm.update(previous, cv);
    }

  }

  @Override
  public int getNumberOfVariables() {
    if (activePhysics == THERMAL) {
      return thermalCm.getNumberOfVariables();
    } else {
      return mechanicalCm.getNumberOfVariables();
    }
  }

  @Override
  public int getNumberOfPreviousVariables() {
    if (activePhysics == THERMAL) {
      return thermalCm.getNumberOfPreviousVariables();
    } else {
      return mechanicalCm.getNumberOfPreviousVariables();
    }
  }

  @Override
  public boolean isCombinable(AnalysisModel a) {
    if (activePhysics == THERMAL) {
      return thermalCm.isCombinable(a);
    } else {
      return mechanicalCm.isCombinable(a);
    }
  }

}