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
import br.ufmg.dees.insane.analysismodel.Axisymmetric;
import br.ufmg.dees.insane.analysismodel.PlaneStrain;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFOCMSODamageDeBorstFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SOFixedDamageFilter;
import br.ufmg.dees.insane.materialmedia.material.ExponentialDamage;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a damage constitutive model.
 * 
 * @author Samuel Silva Penna
 * @since 12/06/2008
 */
public class SOFixedDamage extends ScalarDamageConstitutiveModel implements Serializable {

  private static final long serialVersionUID = 1L;

  private SOFixedDamageFilter filter;

  /**
   * The default constructor.
   */
  public SOFixedDamage() {
    filter = new SOFixedDamageFilter();
  }

  /** {@inheritDoc} */
  @Override
  public String getLabel() {
    return "SOFixedDamage";
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    IMatrix dSL = this.filter.getConstitutiveMatrix(am, mat, cv);
    IMatrix delta = this.filter.getTangetOperatorMatrix(am, mat, cv);
    dSL.add(delta);

    // the strains transformation matrix
    IMatrix te = (IMatrix) cv.get(ScalarDamageConstitutiveModel.TRANSFORMATION_MATRIX);
    IMatrix tet = new IMatrix(te);
    tet.transpose();

    // Operation local to global
    tet.mul(dSL);
    tet.mul(te);

    IMatrix temp = new IMatrix(tet);
    temp.transpose();
    temp.add(tet);
    temp.scale(0.5);

    return temp;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    // Local secant matrix
    IMatrix dSL = this.filter.getConstitutiveMatrix(am, mat, cv);

    // the strains transformation matrix
    IMatrix te = (IMatrix) cv.get(ScalarDamageConstitutiveModel.TRANSFORMATION_MATRIX);

    IMatrix tet = new IMatrix(te);
    tet.transpose();

    // Operation local to global
    tet.mul(dSL);
    tet.mul(te);

    IMatrix temp = new IMatrix(tet);
    temp.transpose();
    temp.add(tet);
    temp.scale(0.5);

    return temp;
  }

  /** {@inheritDoc} */
  @Override
  public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) throws Exception {
    IMatrix aux = am.getActiveInternalVariablesTensor(e);
    aux.trim(2, 2);
    IEigenvalueDecomposition ievd = new IEigenvalueDecomposition(aux);
    IMatrix eigenvalues = ievd.getD();

    // Getting the maximum positive eigenvalue
    double evCur = eigenvalues.getElement(0, 0);
    for (int i = 0; i < eigenvalues.getNumCol(); i++) {
      double v = eigenvalues.getElement(i, i);
      if (evCur <= v && v > 0.0) {
        evCur = v;
      }
    }

    if (!((Boolean) previous.get(ScalarDamageConstitutiveModel.IS_DAMAGE)).booleanValue()) {

      cv.put(SLFOCMSODamageDeBorstFilter.STRAIN_EIGENVALUES, eigenvalues);

      IMatrix ev = ievd.getV();
      ev.transpose();
      IMatrix transMatrix = am.getStrainTransformationMatrix(ev);
      cv.put(ScalarDamageConstitutiveModel.TRANSFORMATION_MATRIX, transMatrix);

      double eqvStrain = this.getEquivalentStrain(eigenvalues);
      cv.put(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN, eqvStrain);

      // Computing the crack limit
      double et = ((ExponentialDamage) mat).getMaterialValues(ExponentialDamage.KAPPA_0);

      // Checking if starts cracking
      if (Math.abs(et) - Math.abs(evCur) < ScalarDamageConstitutiveModel.ZERO && evCur > 0.0) {
        cv.put(ScalarDamageConstitutiveModel.IS_DAMAGE, new Boolean(true));
        previous.put(ScalarDamageConstitutiveModel.TRANSFORMATION_MATRIX, transMatrix);
      }

    } else {
      cv.put(ScalarDamageConstitutiveModel.TRANSFORMATION_MATRIX,
          previous.get(ScalarDamageConstitutiveModel.TRANSFORMATION_MATRIX));
      cv.put(ScalarDamageConstitutiveModel.STRAIN_EIGENVALUES, eigenvalues);

      IMatrix localStrain;
      if (Math.abs(am.getPrincipalDirection(e)) < SmearedCrackingConstitutiveModel.ZERO) {
        localStrain = eigenvalues;
      } else {
        localStrain = am.getActiveInternalVariablesTensor(
            ((IMatrix) cv.get(SmearedCrackingConstitutiveModel.TRANSFORMATION_MATRIX)).mul(e));
      }
      cv.put(ScalarDamageConstitutiveModel.LOCAL_STRAINS, localStrain);

      double eqvStrain = this.getEquivalentStrain(localStrain);
      cv.put(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN, eqvStrain);
      cv.put(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN, eqvStrain);
    }

    // Computing the history variable.
    double preMaxStrain = (Double) previous.get(ScalarDamageConstitutiveModel.KAPPA);
    double curEQVS = evCur;
    if (preMaxStrain <= curEQVS) {
      cv.put(ScalarDamageConstitutiveModel.KAPPA, curEQVS);
    } else {
      cv.put(ScalarDamageConstitutiveModel.KAPPA, preMaxStrain);
    }

    this.unLoadLaw((IMatrix) cv.get(ScalarDamageConstitutiveModel.STRAIN_EIGENVALUES), am, mat, cv, previous);

    IMatrix dCS = mountCs(am, mat, cv);
    IVector res = dCS.mul(e);

    return res;
  }

  /**
   * The eqv starin.
   * 
   * @param eigenvalues IMatrix eigenvalues
   * @return Mazar's equivalent strain
   */
  public double getEquivalentStrain(IMatrix eigenvalues) {
    double es = 0.0;
    for (int i = 0; i < eigenvalues.getNumCol(); i++) {
      double aux = eigenvalues.getElement(i, i);
      if (aux > 0) {
        aux = Math.pow(eigenvalues.getElement(i, i), 2);
      } else {
        aux = 0.0;
      }
      es += aux;
    }
    es = Math.sqrt(es);

    return es;
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfPreviousVariables() {
    return 6;
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfVariables() {
    return 6;
  }

  /** {@inheritDoc} */
  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    int nIV = am.getNumberOfInternalVariables();

    cv.put("IS_LOADING", new Boolean(true));

    previous.put(ScalarDamageConstitutiveModel.STRAIN_EIGENVALUES, new IMatrix(nIV, nIV));
    previous.put(ScalarDamageConstitutiveModel.LOCAL_STRAINS, new IMatrix(nIV, nIV));
    previous.put(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN, new Double(0.0));
    IMatrix itmp = new IMatrix(nIV, nIV);
    itmp.setIdentity();
    previous.put(ScalarDamageConstitutiveModel.TRANSFORMATION_MATRIX, itmp);
    previous.put(ScalarDamageConstitutiveModel.IS_DAMAGE, new Boolean(false));

    // IMatrix e1 = new IMatrix(3, 3);
    // e1.setZero();
    previous.put(ScalarDamageConstitutiveModel.SDAMAGE, ((ExponentialDamage) mat).getDamage(0.0));
    previous.put(ScalarDamageConstitutiveModel.TDAMAGE, ((ExponentialDamage) mat).getInelasticModulus(0.0));

    double k0 = ((ExponentialDamage) mat).getMaterialValues(ExponentialDamage.KAPPA_0);

    previous.put(ScalarDamageConstitutiveModel.LOADING_FUNCTION, new Double(0.0));
    previous.put(ScalarDamageConstitutiveModel.KAPPA, k0);
    IMatrix itmc = new IMatrix(nIV, nIV);
    itmc.setIdentity();
    cv.put(ScalarDamageConstitutiveModel.TRANSFORMATION_MATRIX, itmc);
    cv.put(ScalarDamageConstitutiveModel.STRAIN_EIGENVALUES, new IMatrix(nIV, nIV));
    cv.put(ScalarDamageConstitutiveModel.LOCAL_STRAINS, new IMatrix(nIV, nIV));
    cv.put(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN, new Double(0.0));
    cv.put(ScalarDamageConstitutiveModel.SDAMAGE, new Double(0.0));
    cv.put(ScalarDamageConstitutiveModel.TDAMAGE, new Double(0.0));
    cv.put(ScalarDamageConstitutiveModel.IS_DAMAGE, new Boolean(false));

    cv.put(ScalarDamageConstitutiveModel.LOADING_FUNCTION, new Double(0.0));
    cv.put(ScalarDamageConstitutiveModel.KAPPA, k0);
  }

  /** {@inheritDoc} */
  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(ScalarDamageConstitutiveModel.STRAIN_EIGENVALUES,
        cv.get(ScalarDamageConstitutiveModel.STRAIN_EIGENVALUES));
    previous.put(ScalarDamageConstitutiveModel.TRANSFORMATION_MATRIX,
        cv.get(ScalarDamageConstitutiveModel.TRANSFORMATION_MATRIX));
    previous.put(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN,
        cv.get(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN));
    previous.put(ScalarDamageConstitutiveModel.SDAMAGE, cv.get(ScalarDamageConstitutiveModel.SDAMAGE));
    previous.put(ScalarDamageConstitutiveModel.TDAMAGE, cv.get(ScalarDamageConstitutiveModel.TDAMAGE));
    previous.put(ScalarDamageConstitutiveModel.IS_DAMAGE, cv.get(ScalarDamageConstitutiveModel.IS_DAMAGE));
    previous.put(ScalarDamageConstitutiveModel.LOADING_FUNCTION,
        cv.get(ScalarDamageConstitutiveModel.LOADING_FUNCTION));
    previous.put(ScalarDamageConstitutiveModel.KAPPA, cv.get(ScalarDamageConstitutiveModel.KAPPA));
    previous.put(ScalarDamageConstitutiveModel.LOCAL_STRAINS, cv.get(ScalarDamageConstitutiveModel.LOCAL_STRAINS));
  }

  /**
   * Checks the AnalysisModel and Material of the constitutiveModel owner, and
   * throws the exception, if necessary.
   * 
   * @param am The AnalysisModel to check.
   * @param mat The Material to check.
   * @throws Exception An Exception can be thrown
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

  /** {@inheritDoc} */
  @Override
  public void check(AnalysisModel am) throws AnalysisModelNotValid {
    if (!(this.isCombinable(am))) {
      throw new AnalysisModelNotValid(this.getLabel() + " and " + am.getLabel());
    }
  }

  /** {@inheritDoc} */
  @Override
  public void check(Material mat) throws MaterialNotValid {
    if (!(mat instanceof ExponentialDamage)) {
      throw new MaterialNotValid(this.getLabel() + " and " + mat.getClass());
    }
  }

  /** {@inheritDoc} */
  @Override
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof PlaneStrain || am instanceof PlaneStress || am instanceof Axisymmetric) {
      return true;
    }
    return true;
  }

}
