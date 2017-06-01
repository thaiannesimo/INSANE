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
import br.ufmg.dees.insane.analysismodel.ContactAnalysisModel;
import br.ufmg.dees.insane.materialmedia.material.BondMaterial;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.HashMap;

/**
 * A class representing constitutiveModel of bond-slip problem.
 * @author Saulo Silvestre, Roque Pitangueira, Samuel Penna
 * @since August 2012,last modified July 2012
 */

public class ContactConstitutiveModelDe extends ConstitutiveModel {

  private static final String LOADING_FUNCTION = "LOAD-FUNCTION";
  private static final String HISTORY_SLIP = "HISTORY_SLIP";
  private static final String TANGENT_MODULUS = "TANGENT_MODULUS";
  private static final String SECANT_MODULUS = "SECANT_MODULUS";
  private static final String SLIP_CURRENT = "SLIP_CURRENT";
  private static final String FIELD_STRESS = "SLIP_CURRENT";

  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {

    int nIv = am.getNumberOfInternalVariables();

    cv.put(ContactConstitutiveModelDe.LOADING_FUNCTION, new IVector(nIv));
    cv.put(ContactConstitutiveModelDe.TANGENT_MODULUS, new IVector(nIv));
    cv.put(ContactConstitutiveModelDe.SECANT_MODULUS, new IVector(nIv));
    cv.put(ContactConstitutiveModelDe.HISTORY_SLIP, new IVector(nIv));
    cv.put(ContactConstitutiveModelDe.FIELD_STRESS, new IVector(nIv));
    previous.put(ContactConstitutiveModelDe.LOADING_FUNCTION, new IVector(nIv));
    previous.put(ContactConstitutiveModelDe.HISTORY_SLIP, new IVector(nIv));

  }

  /**
   * The method computes the unload law.
   * @param mat material.
   * @param cv constitutive variables.
   * @param previous constitutive variables.
   */
  protected void unLoadLaw(HashMap<Object, Object> cv, HashMap<Object, Object> previous, Material mat) {

    BondMaterial bondMat = (BondMaterial) mat;
    IVector slipCurrent = (IVector) cv.get(ContactConstitutiveModelDe.SLIP_CURRENT);
    IVector f = (IVector) cv.get(ContactConstitutiveModelDe.LOADING_FUNCTION);
    IVector k = (IVector) previous.get(ContactConstitutiveModelDe.HISTORY_SLIP);
    IVector f1 = (IVector) previous.get(ContactConstitutiveModelDe.LOADING_FUNCTION);
    IVector fPonto = new IVector(f1.getSize());

    // Historical variable update
    for (int i = 0; i < k.getSize(); i++) {
      if (Math.abs(slipCurrent.getElement(i)) > k.getElement(i)) {
        k.setElement(i, Math.abs(slipCurrent.getElement(i)));
      }
    }

    // Point and load function update
    for (int i = 0; i < f.getSize(); i++) {
      f.setElement(i, Math.abs(slipCurrent.getElement(i)) - k.getElement(i));
      fPonto.setElement(i, f.getElement(i) - f1.getElement(i));
    }

    // Load case values
    IVector secModulus = bondMat.getPs(k);
    IVector tangModulus = bondMat.getPt(k);
    IVector stress = bondMat.getStress(k);

    // Load regime verification
    for (int i = 0; i < f.getSize(); i++) {

      // Load
      if ((f.getElement(i) == 0) && (fPonto.getElement(i) == 0)) {
        //TODO
      }

      // Unload
      if ((f.getElement(i) < 0) && (fPonto.getElement(i) < 0)) {

        double tang = bondMat.getPt().getElement(i, i);
        double delta = tang * f.getElement(i);
        double auxStress = stress.getElement(i) + delta;

        if ((auxStress == 0) || (auxStress < 0)) {
          auxStress = 0.0001;
        }
        stress.setElement(i, auxStress);
        secModulus.setElement(i, bondMat.getPt().getElement(i, i));
        tangModulus.setElement(i, bondMat.getPt().getElement(i, i));

      }

      // Reload
      if ((f.getElement(i) < 0) && (fPonto.getElement(i) > 0)) {
        System.out.println("recarregamento");

        double tang = bondMat.getPt().getElement(i, i);
        double delta = tang * f.getElement(i);
        double auxStress = stress.getElement(i) + delta;

        if ((auxStress == 0) || (auxStress < 0)) {
          auxStress = 0.0001;
        }
        stress.setElement(i, auxStress);
        secModulus.setElement(i, bondMat.getPt().getElement(i, i));
        tangModulus.setElement(i, bondMat.getPt().getElement(i, i));

      }
    }

    cv.put(ContactConstitutiveModelDe.HISTORY_SLIP, k);
    cv.put(ContactConstitutiveModelDe.LOADING_FUNCTION, f);
    cv.put(ContactConstitutiveModelDe.SECANT_MODULUS, secModulus);
    cv.put(ContactConstitutiveModelDe.TANGENT_MODULUS, tangModulus);
    cv.put(ContactConstitutiveModelDe.FIELD_STRESS, stress);

  }

  @Override
  public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {

    cv.put(ContactConstitutiveModelDe.SLIP_CURRENT, e);
    this.unLoadLaw(cv, previous, mat);
    IVector stress = (IVector) cv.get(ContactConstitutiveModelDe.FIELD_STRESS);
    return stress;
  }

  @Override
  public String getLabel() {
    return "ContactConstitutiveModelDE";
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {

    previous.put(ContactConstitutiveModelDe.HISTORY_SLIP, cv.get(ContactConstitutiveModelDe.HISTORY_SLIP));
    previous.put(ContactConstitutiveModelDe.LOADING_FUNCTION, cv.get(ContactConstitutiveModelDe.LOADING_FUNCTION));

  }

  @Override
  public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {

    AnalysisModel contact = am;
    IVector b = (IVector) cv.get(ContactConstitutiveModelDe.TANGENT_MODULUS);
    IMatrix tanMod = new IMatrix(3, 3);

    for (int i = 0; i < b.getSize(); i++) {
      tanMod.setElement(i, i, b.getElement(i));
    }

    IMatrix c = contact.getDualInternalVariablesOperator(tanMod);

    return c;
  }

  @Override
  public IMatrix mountC(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {

    AnalysisModel contact = am;
    BondMaterial bondMat = (BondMaterial) mat;
    IMatrix c = contact.getDualInternalVariablesOperator(bondMat.getPt());

    return c;

  }

  @Override
  public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {

    AnalysisModel contact = am;
    IVector elasticModulus = (IVector) cv.get(ContactConstitutiveModelDe.SECANT_MODULUS);
    IMatrix k = new IMatrix(elasticModulus.getSize(), elasticModulus.getSize());
    for (int i = 0; i < elasticModulus.getSize(); i++) {
      k.setElement(i, i, elasticModulus.getElement(i));
    }
    IMatrix c = contact.getDualInternalVariablesOperator(k);
    return c;

  }

  @Override
  public int getNumberOfPreviousVariables() {

    return 1;
  }

  @Override
  public int getNumberOfVariables() {
    return 1;
  }

  @Override
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof ContactAnalysisModel) {
      return true;
    }
    return true;
  }

  @Override
  public void check(Material mat) throws MaterialNotValid {
    if (!(mat instanceof BondMaterial)) {
      throw new MaterialNotValid(this.getLabel() + " and " + mat.getClass());
    }
  }

  @Override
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
  public void check(AnalysisModel am, Material mat) throws Exception {
    try {
      this.check(am);
      this.check(mat);
    } catch (AnalysisModelNotValid e) {
      e.printStackTrace();
      // System.exit(0);
      throw new Exception("Error AnalysisModelNotValid: " + e.getLocalizedMessage());
    } catch (MaterialNotValid e) {
      e.printStackTrace();
      // System.exit(0);
      throw new Exception("Error AnalysisModelNotValid: " + e.getLocalizedMessage());
    }
  }

}