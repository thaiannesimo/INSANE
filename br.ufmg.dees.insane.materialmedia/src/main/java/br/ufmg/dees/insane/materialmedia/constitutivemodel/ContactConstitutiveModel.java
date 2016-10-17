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
 * 
 * @author Saulo Silvestre, Roque Pitangueira, Samuel Penna
 * @since August 2012,last modified July 2012
 */

public class ContactConstitutiveModel extends ConstitutiveModel {

  private static final String SLIP_PREVIOUS = "SLIP_PREVIOUS";
  private static final String SLIP_CURRENT = "SLIP_CURRENT";
  private static final String ELASTIC_MODULUS = "ELASTIC_MODULUS";
  private static final String STRESS_REFERENCE = "STRESS_REFERENCE";
  private static final String SLIP_REFERENCE = "SLIP_REFERENCE";
  private static final String LOADING_FUNCTION = "LOAD-FUNCTION";

  /** {@inheritDoc} */
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {

    int nIV = am.getNumberOfInternalVariables();

    cv.put(ContactConstitutiveModel.SLIP_CURRENT, new IVector(nIV));
    cv.put(ContactConstitutiveModel.STRESS_REFERENCE, new IVector(nIV));
    cv.put(ContactConstitutiveModel.SLIP_REFERENCE, new IVector(nIV));
    cv.put(ContactConstitutiveModel.ELASTIC_MODULUS, new IVector(nIV));

    previous.put(ContactConstitutiveModel.SLIP_CURRENT, new IVector(nIV));
    previous.put(ContactConstitutiveModel.STRESS_REFERENCE, new IVector(nIV));
    previous.put(ContactConstitutiveModel.SLIP_REFERENCE, new IVector(nIV));
    previous.put(ContactConstitutiveModel.ELASTIC_MODULUS, new IVector(nIV));

    cv.put(ContactConstitutiveModel.LOADING_FUNCTION, new Double(0.0));

    previous.put(ContactConstitutiveModel.LOADING_FUNCTION, new Double(0.0));
    previous.put(ContactConstitutiveModel.SLIP_PREVIOUS, new IVector(nIV));

  }

  /**
   * The method computes the unload law.
   * 
   * @param mat material.
   * @param cv constitutive variables.
   * @param previous constitutive variables.
   */
  protected void unLoadLaw(HashMap<Object, Object> cv, HashMap<Object, Object> previous, Material mat) {

    BondMaterial bondMat = (BondMaterial) mat;
    IVector slipRef = (IVector) previous.get(ContactConstitutiveModel.SLIP_REFERENCE);
    IVector slipcurrent = (IVector) cv.get(ContactConstitutiveModel.SLIP_CURRENT);
    IVector elasticModulus = (IVector) cv.get(ContactConstitutiveModel.ELASTIC_MODULUS);
    IVector c = bondMat.getPs(slipcurrent);
    IMatrix t = bondMat.getPt();

    for (int i = 0; i < slipRef.getSize(); i++) {
      if (slipcurrent.getElement(i) < slipRef.getElement(i)) {
        elasticModulus.setElement(i, t.getElement(i, i));
      } else {
        elasticModulus.setElement(i, c.getElement(i));
        slipRef.setElement(i, slipcurrent.getElement(i));
      }
    }

    cv.put(ContactConstitutiveModel.ELASTIC_MODULUS, elasticModulus);
    cv.put(ContactConstitutiveModel.SLIP_REFERENCE, slipRef);

  };

  /** {@inheritDoc} */
  public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {

    cv.put(ContactConstitutiveModel.SLIP_CURRENT, e);
    ContactAnalysisModel contact = (ContactAnalysisModel) am;
    this.unLoadLaw(cv, previous, mat);
    IMatrix cs = this.mountCs(contact, mat, cv);
    IVector stress = cs.mul(e);

    IVector slipRef = (IVector) cv.get(ContactConstitutiveModel.SLIP_REFERENCE);
    IVector stressRef = (IVector) cv.get(ContactConstitutiveModel.STRESS_REFERENCE);

    for (int i = 0; i < e.getSize(); i++) {
      if (slipRef.getElement(i) > e.getElement(i)) {
        double delta = Math.abs(slipRef.getElement(i)) - Math.abs(e.getElement(i));
        double aux = stressRef.getElement(i) - Math.abs(delta * cs.getElement(i, i));

        if (aux < 0.0) {
          aux = 0.0;
        }
        stress.setElement(i, aux);
      } else {
        stressRef.setElement(i, stress.getElement(i));
      }
    }

    cv.put(ContactConstitutiveModel.SLIP_CURRENT, slipRef);
    cv.put(ContactConstitutiveModel.STRESS_REFERENCE, stressRef);

    return stress;
  }

  /** {@inheritDoc} */
  public String getLabel() {
    return "ContactConstitutiveModel";
  }

  /** {@inheritDoc} */
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {

    previous.put(ContactConstitutiveModel.STRESS_REFERENCE, cv.get(ContactConstitutiveModel.STRESS_REFERENCE));
    previous.put(ContactConstitutiveModel.SLIP_REFERENCE, cv.get(ContactConstitutiveModel.SLIP_REFERENCE));
    previous.put(ContactConstitutiveModel.ELASTIC_MODULUS, cv.get(ContactConstitutiveModel.ELASTIC_MODULUS));

  }

  /** {@inheritDoc} */
  public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {

    ContactAnalysisModel contact = (ContactAnalysisModel) am;

    BondMaterial bondMat = (BondMaterial) mat;
    IVector b = (IVector) cv.get(ContactConstitutiveModel.SLIP_CURRENT);
    IMatrix slip = new IMatrix(3, 3);

    for (int i = 0; i < b.getSize(); i++) {
      slip.setElement(i, i, b.getElement(i));
    }

    IMatrix c = contact.getDualInternalVariablesOperator(bondMat.getPt(slip));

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
    IVector elasticModulus = (IVector) cv.get(ContactConstitutiveModel.ELASTIC_MODULUS);
    IMatrix k = new IMatrix(elasticModulus.getSize(), elasticModulus.getSize());
    for (int i = 0; i < elasticModulus.getSize(); i++) {
      k.setElement(i, i, elasticModulus.getElement(i));
    }

    IMatrix c = contact.getDualInternalVariablesOperator(k);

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
