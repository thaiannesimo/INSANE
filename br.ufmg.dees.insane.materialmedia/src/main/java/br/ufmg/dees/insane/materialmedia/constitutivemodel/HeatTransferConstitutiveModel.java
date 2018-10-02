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
import br.ufmg.dees.insane.analysismodel.HeatTransfer;
import br.ufmg.dees.insane.analysismodel.ThermoMechanicalAm;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.LinearThermoMechanicalIsotropicMaterial;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.PolynomialTempDepMaterial;
import br.ufmg.dees.insane.materialmedia.material.PolynomialTempDepThermalIsotropicMaterial;
import br.ufmg.dees.insane.materialmedia.material.ThermalIsotropicMaterial;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public class HeatTransferConstitutiveModel extends ThermalConstitutiveModels {

  /**
   * Constructs this Constitutive Model.
   */
  public HeatTransferConstitutiveModel() {
  }

  @Override
  public String getLabel() {
    return "HeatTransferConstitutiveModel";
  }

  @Override
  public IMatrix mountC(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    this.check(am, mat);
    return am.getDualInternalVariablesOperator(mat.getPs());
  }

  @Override
  public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    this.check(am, mat);
    return am.getDualInternalVariablesOperator(mat.getPs());
  }

  @Override
  public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    this.check(am, mat);
    return am.getDualInternalVariablesOperator(mat.getPt());
  }

  /**
   * check.
   */
  public void check(Material mat) throws MaterialNotValid {
    if (!(mat instanceof ThermalIsotropicMaterial
      || mat instanceof PolynomialTempDepMaterial
      || mat instanceof PolynomialTempDepThermalIsotropicMaterial
      || mat instanceof LinearThermoMechanicalIsotropicMaterial)) {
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
  public int getNumberOfPreviousVariables() {
    return 0;
  }

  @Override
  public int getNumberOfVariables() {
    return 1;
  }

  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
  }

  @Override
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof HeatTransfer
      || am instanceof ThermoMechanicalAm) {
      return true;
    }
    return false;
  }

  @Override
  public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> pr) throws Exception {
    this.check(am, mat);
    IVector s = new IVector(e.getSize());
    s.mul(this.mountCs(am, mat, cv), e);
    //s.scale(-1.0); // Including the negative factor from constitutive law
    return s;
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> vm) {
  }

}