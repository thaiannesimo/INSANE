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
import br.ufmg.dees.insane.materialmedia.material.LinearThermoStructuralIsotropicMaterial;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.NonLinearThermalIsotropicMaterial;
import br.ufmg.dees.insane.materialmedia.material.ThermalIsotropicMaterial;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

/**
 * Class representing a physically nonlinear constitutive model for heat transfer problems.
 * @author Guilherme Botelho, Rodrigo Peixoto, Roque Pitangueira
 * @since January 2018
 */
public class NonLinearHeatTransferCm extends LinearHeatTransferConstitutiveModel {

  @Override
  public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    this.check(am, mat);
    
    IMatrix constitutiveMatrix = ((NonLinearThermalIsotropicMaterial)mat).getPs((double)cv.get("TEMPERATURE"));
    return am.getDualInternalVariablesOperator(constitutiveMatrix);
  }

  @Override
  public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    IMatrix constitutiveMatrix = ((NonLinearThermalIsotropicMaterial)mat).getPt((double)cv.get("TEMPERATURE"));
    return am.getDualInternalVariablesOperator(constitutiveMatrix);
  }
  
  /**
   * check.
   */
  public void check(Material mat) throws MaterialNotValid {
    if (!(mat instanceof ThermalIsotropicMaterial
        || mat instanceof LinearThermoStructuralIsotropicMaterial)) {
      throw new MaterialNotValid(this.getLabel() + " and " + mat.getClass());
    }
  }

  /**
   * check.
   */
  public void check(AnalysisModel am) throws AnalysisModelNotValid {
    if (!(this.isCombinable(am))) {
      throw new AnalysisModelNotValid(this.getLabel() + " and " + am.getLabel());
    }
  }

  /**
   * check.
   * @param am am
   * @param mat mat
   * @throws Exception exception
   */
  private void check(AnalysisModel am, Material mat) throws Exception {
    try {
      this.check(am);
      this.check(mat);
    } catch (AnalysisModelNotValid e) {
      e.printStackTrace();
      throw new Exception("Error: Analysis Model not valid: " + e.getLocalizedMessage());
    } catch (MaterialNotValid e) {
      e.printStackTrace();
      throw new Exception("Error: Material not valid: " + e.getLocalizedMessage());
    }
  }
  
  @Override
  public String getLabel() {
    return "NonLinearHeatTransferCm";
  }
}
