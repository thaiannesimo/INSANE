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
import br.ufmg.dees.insane.materialmedia.constitutivemodel.failurecriterion.FailureCriterion;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.failurecriterion.strength.PrincipalStress;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.failurecriterion.strength.StrengthCriteria;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.BrittleMaterial;
import br.ufmg.dees.insane.materialmedia.material.ExponentialDamage;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.io.Serializable;
import java.util.HashMap;

/**
 * Class representing LinearElasticConstModel.
 * 
 * @author
 * @since
 */
public class BrittleCrackConstModel extends ConstitutiveModel implements Serializable {

  private static final long serialVersionUID = 1L;

  private String label = this.getClass().getSimpleName();
  private FailureCriterion criterion;

  /**
   * Constructs this Constitutive Model.
   */
  public BrittleCrackConstModel() {
  }

  public static final String IS_CRACK = "IS_CRACK";

  public static final String PRINCIPAL_STRESS = "PRINCIPAL_STRESS";

  @Override
  public String getLabel() {
    return this.label;
  }

  public void setLabel(String label) {
    this.label = label;
  }

  @Override
  public IMatrix mountC(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    this.check(am, mat);
    return am.getDualInternalVariablesOperator(mat.getPs());
  }

  @Override
  public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    this.check(am, mat);
    return am.getDualInternalVariablesOperator(mat.getPs());
  }

  @Override
  public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    this.check(am, mat);
    return am.getDualInternalVariablesOperator(mat.getPs());
  }

  @Override
  public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> pr) throws Exception {
    IVector s = new IVector(e.getSize());
    s.mul(this.mountCs(am, mat, cv), e);

    if (cv.containsKey(Degeneration.NODAL_DEGENERATION)) {

      double ft = mat.getMaterialValues().get(BrittleMaterial.F_T);

      FailureCriterion criterion = this.getCriterion();
      criterion.setStress(s);
      criterion.setStrain(e);
      criterion.setAnlModel(am);
      criterion.setMaterialResistance(ft);
      criterion.setMat(mat);
      
      double v = criterion.computeCriterion();
      double materialResistance = criterion.materialResistanceCalc();

      double alfa = criterion.principalDirection();
      IVector principalD = new IVector(2);
      principalD.setElement(0, Math.sin(alfa));
      principalD.setElement(1, Math.cos(alfa));
      
      cv.put("PrincipalDirection", principalD);
      cv.put("PRINCIPAL_STRESS", v);

      if (v > materialResistance) {
        cv.put(BrittleCrackConstModel.IS_CRACK, true);
      }

    }

    return s;
  }

  @Override
  public void check(AnalysisModel am) throws AnalysisModelNotValid {
    if (!(this.isCombinable(am))) {
      throw new AnalysisModelNotValid(this.getLabel() + " and " + am.getLabel());
    }
  }

  @Override
  public void check(Material mat) throws MaterialNotValid {

  }

  /**
   * check.
   * 
   * @param am am
   * @param mat mat
   * @throws Exception Exception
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
  public boolean isCombinable(AnalysisModel am) {
    return true;
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {

  }

  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    cv.put(ScalarDamageConstitutiveModel.IS_CRACK, false);

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
  }

  @Override
  public int getNumberOfVariables() {
    return 1;
  }

  @Override
  public int getNumberOfPreviousVariables() {
    return 1;
  }

  public FailureCriterion getCriterion() {
    return criterion;
  }

  public void setCriterion(FailureCriterion criterion) {
    this.criterion = criterion;
  }

}