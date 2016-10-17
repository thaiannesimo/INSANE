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

package br.ufmg.dees.insane.materialMedia.constitutivemodel;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.ContactAnalysisModel;
import br.ufmg.dees.insane.materialMedia.material.BondMaterial;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.HashMap;

/**
 * A class representing constitutiveModel of bond-slip problem.
 * 
 * @author Saulo Silvestre, Roque Pitangueira, Samuel Penna
 * @since August 2012,last modified July 2012
 */

public class CohesiveContactConstitutiveModel extends ConstitutiveModel {

  private static final String SLIP_CURRENT = "SLIP_CURRENT";
  private static final String TANGENT_MODULUS = "TANGENT_MODULUS";
  private static final String SECANT_MODULUS = "SECANT_MODULUS";
  private static final String HISTORY_STRESS = "STRESS_REFERENCE";
  private static final String HISTORY_SLIP = "SLIP_REFERENCE";
  private static final String LOADING_FUNCTION = "LOAD-FUNCTION";

  /** {@inheritDoc} */
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {

    int nIV = am.getNumberOfInternalVariables();

    cv.put(CohesiveContactConstitutiveModel.HISTORY_STRESS, new IVector(nIV));
    cv.put(CohesiveContactConstitutiveModel.HISTORY_SLIP, new IVector(nIV));
    cv.put(CohesiveContactConstitutiveModel.SLIP_CURRENT, new IVector(nIV));
    cv.put(CohesiveContactConstitutiveModel.TANGENT_MODULUS, new IVector(nIV));
    cv.put(CohesiveContactConstitutiveModel.SECANT_MODULUS, new IVector(nIV));
    cv.put(CohesiveContactConstitutiveModel.LOADING_FUNCTION, new IVector(nIV));

    previous.put(CohesiveContactConstitutiveModel.HISTORY_STRESS, new IVector(nIV));
    previous.put(CohesiveContactConstitutiveModel.HISTORY_SLIP, new IVector(nIV));
    previous.put(CohesiveContactConstitutiveModel.LOADING_FUNCTION, new Double(0.0));

  }

  /**
   * The method computes the unload law.
   * 
   * @param mat material.
   * @param cv constitutive variables.
   * @param previous constitutive variables.
   */
  protected void kuhnTucker(HashMap<Object, Object> cv, HashMap<Object, Object> previous, Material mat) {

    BondMaterial bondMat = (BondMaterial) mat;
    IVector k = (IVector) previous.get(CohesiveContactConstitutiveModel.HISTORY_SLIP);
    IVector slip = (IVector) cv.get(CohesiveContactConstitutiveModel.SLIP_CURRENT);

    IVector loadingFunction = new IVector(k.getSize());
    IVector secModulus = new IVector(k.getSize());
    IVector tangModulus = new IVector(k.getSize());

    for (int i = 0; i < k.getSize(); i++) {
      if (k.getElement(i) < slip.getElement(i)) {
        k.setElement(i, slip.getElement(i));
      }

      loadingFunction.setElement(i, slip.getElement(i) - k.getElement(i));

      if (loadingFunction.getElement(i) < 0) {
        secModulus.setElement(i, bondMat.getPt().getElement(i, i));
        tangModulus.setElement(i, bondMat.getPt().getElement(i, i));
      } else {

        secModulus.setElement(i, bondMat.getPs(slip).getElement(i));
        tangModulus.setElement(i, bondMat.getPt(slip).getElement(i));
      }

    }

    cv.put(CohesiveContactConstitutiveModel.HISTORY_SLIP, k);
    cv.put(CohesiveContactConstitutiveModel.TANGENT_MODULUS, tangModulus);
    cv.put(CohesiveContactConstitutiveModel.SECANT_MODULUS, secModulus);
    cv.put(CohesiveContactConstitutiveModel.LOADING_FUNCTION, loadingFunction);

  };

  /** {@inheritDoc} */
  public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {

    cv.put(CohesiveContactConstitutiveModel.SLIP_CURRENT, e);
    ContactAnalysisModel contact = (ContactAnalysisModel) am;

    this.kuhnTucker(cv, previous, mat);

    IVector historyStress = (IVector) cv.get(CohesiveContactConstitutiveModel.HISTORY_STRESS);
    IVector loadingFunction = (IVector) cv.get(CohesiveContactConstitutiveModel.LOADING_FUNCTION);
    IVector elasticModulus = (IVector) cv.get(CohesiveContactConstitutiveModel.SECANT_MODULUS);

    IMatrix cs = this.mountCs(contact, mat, cv);
    IVector cStress = cs.mul(e);

    for (int i = 0; i < loadingFunction.getSize(); i++) {

      if (loadingFunction.getElement(i) < 0) {

        double aux = historyStress.getElement(i) + loadingFunction.getElement(i) * elasticModulus.getElement(i);

        if (aux < 0.0) {
          aux = 0.0;

        }

        cStress.setElement(i, aux);
      }
    }

    cv.put(CohesiveContactConstitutiveModel.HISTORY_STRESS, cStress);

    return cStress;
  }

  /** {@inheritDoc} */
  public String getLabel() {
    return "ContactConstitutiveModel";
  }

  /** {@inheritDoc} */
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {

    previous.put(CohesiveContactConstitutiveModel.HISTORY_STRESS,
        cv.get(CohesiveContactConstitutiveModel.HISTORY_STRESS));
    previous.put(CohesiveContactConstitutiveModel.HISTORY_SLIP, cv.get(CohesiveContactConstitutiveModel.HISTORY_SLIP));
    previous.put(CohesiveContactConstitutiveModel.LOADING_FUNCTION,
        cv.get(CohesiveContactConstitutiveModel.LOADING_FUNCTION));

  }

  /** {@inheritDoc} */
  public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {

    ContactAnalysisModel contact = (ContactAnalysisModel) am;

    IVector e = (IVector) cv.get(CohesiveContactConstitutiveModel.TANGENT_MODULUS);
    IMatrix tangModulus = new IMatrix(e.getSize(), e.getSize());

    for (int i = 0; i < e.getSize(); i++) {

      tangModulus.setElement(i, i, e.getElement(i));
    }

    IMatrix c = contact.getDualInternalVariablesOperator(tangModulus);

    return c;
  }

  /** {@inheritDoc} */
  public IMatrix mountC(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {

    ContactAnalysisModel contact = (ContactAnalysisModel) am;
    BondMaterial bondMat = (BondMaterial) mat;
    IMatrix c = contact.getDualInternalVariablesOperator(bondMat.getPs());

    return c;

  }

  /** {@inheritDoc} */
  public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {

    ContactAnalysisModel contact = (ContactAnalysisModel) am;

    IVector e = (IVector) cv.get(CohesiveContactConstitutiveModel.SECANT_MODULUS);
    IMatrix secModulus = new IMatrix(e.getSize(), e.getSize());

    for (int i = 0; i < e.getSize(); i++) {

      secModulus.setElement(i, i, e.getElement(i));
    }

    IMatrix c = contact.getDualInternalVariablesOperator(secModulus);

    return c;

  }

  /** {@inheritDoc} */
  public int getNumberOfPreviousVariables() {

    return 1;
  }

  /** {@inheritDoc} */
  public int getNumberOfVariables() {
    return 1;
  }

  /** {@inheritDoc} */
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof ContactAnalysisModel) {
      return true;
    }
    return true;
  }

  /** {@inheritDoc} */
  public void check(Material mat) throws MaterialNotValid {
    if (!(mat instanceof BondMaterial)) {
      throw new MaterialNotValid(this.getLabel() + " and " + mat.getClass());
    }
  }

  /** {@inheritDoc} */
  public void check(AnalysisModel am) throws AnalysisModelNotValid {
    if (!(this.isCombinable(am))) {
      throw new AnalysisModelNotValid(this.getLabel() + " and " + am.getLabel());
    }
  }

  /** {@inheritDoc} */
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
