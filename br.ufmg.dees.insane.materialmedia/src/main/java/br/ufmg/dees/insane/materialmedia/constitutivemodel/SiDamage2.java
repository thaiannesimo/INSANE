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
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.ExponentialDamage;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a seared constitutive model.
 * @author Samuel Silva Penna
 * @since 12/06/2008
 */
public class SiDamage2 extends ScalarDamageConstitutiveModel implements Serializable {

  private static final long serialVersionUID = 1L;

  /** Constructs this Constitutive Model. */
  public SiDamage2() {

  }

  @Override
  public String getLabel() {
    return this.getClass().getSimpleName();
  }

  @Override
  public IMatrix mountC(AnalysisModel am, Material mat, HashMap<Object, Object> mp) throws Exception {
    this.check(am, mat);
    IMatrix ds = am.getDualInternalVariablesOperator(mat.getPs());
    return ds;
  }

  @Override
  public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    IMatrix eigenvalues = ((IMatrix) cv.get(ScalarDamageConstitutiveModel.STRAIN_EIGENVALUES));
    for (int i = 0; i < eigenvalues.getNumCol(); i++) {
      if (eigenvalues.getElement(i, i) < 0) {
        eigenvalues.setElement(i, i, 0);
      }
    }

    IVector strains = am.getActiveInternalVariablesVector(eigenvalues);
    IVector stress = am.getDualInternalVariablesOperator(mat.getPs()).mul(((IVector) cv.get(ScalarDamageConstitutiveModel.STRAINS)));

    double dwde = (Double) cv.get(ScalarDamageConstitutiveModel.TDAMAGE);
    double eqvStrain = (Double) cv.get(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN);

    IMatrix aux1 = stress.toMatrix();
    IMatrix aux2 = strains.toMatrix();
    aux2.transpose();

    aux1.mul(aux2);
    if (dwde > 0.0) {
      aux1.scale(dwde);
      if (eqvStrain > 0.0) {
        aux1.scale(1.0 / eqvStrain);
      } else {
        aux1.scale(0.0);
      }
    } else {
      aux1.scale(0.0);
    }

    IMatrix dS = mountCs(am, mat, cv);
    aux1.scale(-1.0);
    dS.add(aux1);

    return dS;
  }

  @Override
  public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    // Local secant matrix
    IMatrix dSl = am.getDualInternalVariablesOperator(mat.getPs());
    dSl.scale((1.0 - (Double) cv.get(ScalarDamageConstitutiveModel.SDAMAGE)));
    return dSl;
  }

  @Override
  public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    IEigenvalueDecomposition r3 = new IEigenvalueDecomposition(am.getActiveInternalVariablesTensor(e));
    IMatrix vectors = r3.getV();
    IMatrix values = r3.getD();

    // IVector eigenvalues = am.getPrincipalValues(e);
    cv.put(ScalarDamageConstitutiveModel.STRAIN_EIGENVALUES, values);
    cv.put(ScalarDamageConstitutiveModel.STRAIN_EIGENVECTORS, vectors);
    cv.put(ScalarDamageConstitutiveModel.STRAINS, e);

    double eqvStrain = this.getEquivalentStrain(values);
    cv.put(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN, eqvStrain);

    // Computing the history variable.
    double preMaxStrain = (Double) previous.get(ScalarDamageConstitutiveModel.KAPPA);
    double curEqvS = eqvStrain;
    if (preMaxStrain <= curEqvS) {
      cv.put(ScalarDamageConstitutiveModel.KAPPA, curEqvS);
    } else {
      cv.put(ScalarDamageConstitutiveModel.KAPPA, preMaxStrain);
    }

    this.unLoadLaw((IMatrix) cv.get(ScalarDamageConstitutiveModel.STRAIN_EIGENVALUES), am, mat, cv, previous);

    IMatrix dCs = mountCs(am, mat, cv);
    IVector res = dCs.mul(e);
    
    IVector principais = new IVector(3);
    
     
    if (cv.containsKey(Degeneration.NODAL_DEGENERATION)) {
        
        double aux1 = res.getElement(0);
        double aux2 = res.getElement(1);
        double aux3 = res.getElement(2);
    
        principais.setElement(0, (aux1+aux2)/2 + Math.pow((Math.pow((aux1-aux2)/2, 2) + Math.pow(aux3, 2)), 0.5));
        principais.setElement(1,(aux1+aux2)/2 - Math.pow((Math.pow((aux1-aux2)/2, 2) + Math.pow(aux3, 2)), 0.5));
        principais.setElement(2, 0);
        cv.put(ScalarDamageConstitutiveModel.PRINCIPAL_STRESS, principais);
        
        double ft = mat.getMaterialValues().get(ExponentialDamage.F_T);
       
        if (principais.getElement(0) > 0) {
          if (principais.getElement(0) > ft) {
            cv.put(SiDamage2.IS_CRACK, true);
          } 
        }
     
        if (principais.getElement(1) > 0) {
          if (principais.getElement(1) > ft) {
            cv.put(SiDamage2.IS_CRACK, true);
          } 
        }
        
    }

    
    return res;
  }

  /**
   * The method computes the unload law.
   * @param eigenvalues strain eigenvalues.
   * @param am analysis model.
   * @param mat material.
   * @param cv constitutive variables.
   * @param previous constitutive variables.
   */
  protected void unLoadLaw(IMatrix eigenvalues, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    double curEqvStrain = (Double) cv.get(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN);
    double curSDamage = 0.0;
    double curTDamage = 0.0;
    double prevSDamage = (Double) previous.get(ScalarDamageConstitutiveModel.SDAMAGE);

    double k0 = ((ExponentialDamage) mat).getMaterialValues(ExponentialDamage.KAPPA_0);
    double kcur = (Double) cv.get(ScalarDamageConstitutiveModel.KAPPA);
    double kprev = (Double) previous.get(ScalarDamageConstitutiveModel.KAPPA);

    double f = curEqvStrain - kcur;
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(ScalarDamageConstitutiveModel.LOADING_FUNCTION));

    if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
      // Elastic behavior
      curSDamage = 0.0;
      curTDamage = 0.0;
    } else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
      // Loading with damage
      curSDamage = ((ExponentialDamage) mat).getDamage(curEqvStrain);
      curTDamage = ((ExponentialDamage) mat).getInelasticModulus(curEqvStrain);
    } else if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
      // Unloading
      curSDamage = prevSDamage;
      curTDamage = 0.0;
    } else if (f <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
      // Reloading
      curSDamage = prevSDamage;
      curTDamage = 0.0;
    } else {
      System.out.println("Tilt");
    }

    cv.put(ScalarDamageConstitutiveModel.LOADING_FUNCTION, f);
    cv.put(ScalarDamageConstitutiveModel.SDAMAGE, curSDamage);
    cv.put(ScalarDamageConstitutiveModel.TDAMAGE, curTDamage);
  }

  /**
   * The eqv starin.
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

  @Override
  public int getNumberOfPreviousVariables() {
    return 6;
  }

  @Override
  public int getNumberOfVariables() {
    return 6;
  }

  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    int nIv = am.getNumberOfInternalVariables();

    previous.put(ScalarDamageConstitutiveModel.STRAIN_EIGENVALUES, new IMatrix(nIv, nIv));
    previous.put(ScalarDamageConstitutiveModel.STRAIN_EIGENVECTORS, new IMatrix(nIv, nIv));
    previous.put(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN, 0.0);

    previous.put(ScalarDamageConstitutiveModel.SDAMAGE, ((ExponentialDamage) mat).getDamage(0.0));
    previous.put(ScalarDamageConstitutiveModel.TDAMAGE, ((ExponentialDamage) mat).getInelasticModulus(0.0));

    double k0 = ((ExponentialDamage) mat).getMaterialValues(ExponentialDamage.KAPPA_0);

    previous.put(ScalarDamageConstitutiveModel.LOADING_FUNCTION, 0.0);
    previous.put(ScalarDamageConstitutiveModel.KAPPA, k0);
    previous.put(ScalarDamageConstitutiveModel.IS_CRACK, false);

    cv.put(ScalarDamageConstitutiveModel.STRAIN_EIGENVALUES, new IMatrix(nIv, nIv));
    cv.put(ScalarDamageConstitutiveModel.STRAIN_EIGENVECTORS, new IMatrix(nIv, nIv));
    cv.put(ScalarDamageConstitutiveModel.STRAINS, new IVector(nIv));
    cv.put(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN, 0.0);
    cv.put(ScalarDamageConstitutiveModel.SDAMAGE, 0.0);
    cv.put(ScalarDamageConstitutiveModel.TDAMAGE, 0.0);

    cv.put(ScalarDamageConstitutiveModel.LOADING_FUNCTION, 0.0);
    cv.put(ScalarDamageConstitutiveModel.KAPPA, k0);
    cv.put(ScalarDamageConstitutiveModel.IS_CRACK, false);
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(ScalarDamageConstitutiveModel.STRAIN_EIGENVALUES, cv.get(ScalarDamageConstitutiveModel.STRAIN_EIGENVALUES));
    previous.put(ScalarDamageConstitutiveModel.STRAIN_EIGENVECTORS, cv.get(ScalarDamageConstitutiveModel.STRAIN_EIGENVECTORS));
    previous.put(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN, cv.get(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN));
    previous.put(ScalarDamageConstitutiveModel.SDAMAGE, cv.get(ScalarDamageConstitutiveModel.SDAMAGE));
    previous.put(ScalarDamageConstitutiveModel.TDAMAGE, cv.get(ScalarDamageConstitutiveModel.TDAMAGE));
    previous.put(ScalarDamageConstitutiveModel.LOADING_FUNCTION, cv.get(ScalarDamageConstitutiveModel.LOADING_FUNCTION));
    previous.put(ScalarDamageConstitutiveModel.KAPPA, cv.get(ScalarDamageConstitutiveModel.KAPPA));
  }

  /**
   * Checks the AnalysisModel and Material of the constitutiveModel owner, and throws the exception, if necessary.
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

  @Override
  public void check(AnalysisModel am) throws AnalysisModelNotValid {
    if (!(this.isCombinable(am))) {
      throw new AnalysisModelNotValid(this.getLabel() + " and " + am.getLabel());
    }
  }

  @Override
  public void check(Material mat) throws MaterialNotValid {
    if (!(mat instanceof ExponentialDamage)) {
      throw new MaterialNotValid(this.getLabel() + " and " + mat.getClass());
    }
  }

  @Override
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof PlaneStrain || am instanceof PlaneStress || am instanceof Axisymmetric) {
      return true;
    }
    return true;
  }

}