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

package br.ufmg.dees.insane.materialmedia.constitutivemodel.filter;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.BemPlaneStrain;
import br.ufmg.dees.insane.analysismodel.BemPlaneStress;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.BemDegenerationForCsda;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.SimoJuMaterial;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents an isotropic Oliver et al. constitutive model. see: J. Oliver, M. Cervera, S. Oller and J.
 * Lubliner, "Isotropic damage models and smeared crack analysis of concrete" in N. B. et. al., editor, SCI-C Computer
 * Aided Analysis and Design of Concrete Structures, pages 945-957, Swansea, 1990. Pineridge Press.
 * 
 * <p>Note: the equivalent strain was modified according:
 * 
 * <p>J. Oliver, A. E. Huespe, S. Blanco and D. L. Linero, "Stability and robustness issues in numerical modeling of
 * material failure with the strong discontinuity approach". Computer Methods in Applied Mechanics and Engineering, v.
 * 195, pp. 7093-7114.
 * @author Rodrigo Peixoto
 * @since june 2015
 */
public class SlfiCmOliver extends IsotropicConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String STRAIN_EIGENVALUES = "STRAIN_EIGENVALUES";

  public static final String STRAIN_EIGENVECTORS = "STRAIN_EIGENVECTORS";

  public static final String STRAIN_TENSOR = "STRAIN_TENSOR";

  public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";

  /** Constructs this Constitutive Model. */
  public SlfiCmOliver() {

  }

  @Override
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    Tensor strainTensor = new Tensor(((Tensor) cv.get(SlfiCmOliver.STRAIN_TENSOR)));
    Tensor mij = new Tensor(elasticTensor.ijkldotkl(strainTensor));
    mij.scale(-1.0);
    return mij;
  }

  @Override
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    Tensor strainEigenvalues = (Tensor) cv.get(SlfiCmOliver.STRAIN_EIGENVALUES);
    Tensor posEv = this.getPositiveStrainsEigenvalues(strainEigenvalues);
    IMatrix eigenVectors = (IMatrix) cv.get(SlfiCmOliver.STRAIN_EIGENVECTORS);
    double eqvs = (Double) cv.get(SlfiCmOliver.EQUIVALENT_STRAIN);
    Tensor nij;
    if (eqvs != 0) {
      double con = 1.0 / eqvs;
      Tensor rot = new Tensor(2);
      IMatrix lt = am.getStrainTransformationMatrix(eigenVectors);
      lt.transpose();
      IVector eg = lt.mul(am.getActiveInternalVariablesVector(posEv.getTensor()));
      rot.setTensor(am.getActiveInternalVariablesTensor(eg));
      Tensor stressTensor = new Tensor(elasticTensor.ijkldotkl(rot));
      nij = stressTensor.scale(con);
    } else {
      nij = new Tensor(2);
    }
    return nij;
  }

  @Override
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor har = new Tensor(0);
    double dwdk = ((Double) cv.get(SlfiCmOliver.TDAMAGE));
    har.setElement(0, 0, dwdk);
    return har;
  }

  /**
   * getEquivalentStrain.
   * @param strainTensor strain.
   * @param am analysis model.
   * @param mat material.
   * @return eqv strain.
   */
  protected double getEquivalentStrain(Tensor strainTensor, AnalysisModel am, Material mat) {
    Tensor elasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    Tensor strainTensor1 = new Tensor(getPositiveStrainsEigenvalues(strainTensor));
    Tensor strainTensor2 = new Tensor(strainTensor);
    Tensor delta = new Tensor(elasticTensor.ijkldotkl(strainTensor1));
    Tensor deltaL = new Tensor(delta.ijdotij(strainTensor2));
    if (deltaL.getElement(0, 0) < 0.0) {
      // System.out.print("\n\n ***** Negative value during evaluation of equiv. strain ***** \n\n");
      deltaL.scale(-1.0);
    }
    double value = Math.sqrt(deltaL.getTensor().getElement(0, 0));
    return value;
  }

  /**
   * getPositiveStrainsEigenvalues.
   * @param strainEigenvalues strain.
   * @return tensor.
   */
  private Tensor getPositiveStrainsEigenvalues(Tensor strainEigenvalues) {
    Tensor aux = new Tensor(strainEigenvalues);
    for (int i = 0; i < aux.getTensor().getNumRow(); i++) {
      for (int j = 0; j < aux.getTensor().getNumCol(); j++) {
        double val = strainEigenvalues.getElement(i, j);
        if (val < 0) {
          aux.setElement(i, j, 0.0);
        }
      }
    }
    return aux;
  }

  @Override
  public void updateConstitutivesVariables(IVector strain, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {

    Tensor strainTensor = new Tensor(2);
    IMatrix acv = am.getInternalVariablesTensor(strain, mat.getPs());
    strainTensor.setTensor(acv);
    cv.put(SlfiCmOliver.STRAIN_TENSOR, strainTensor);

    Tensor strainEigenvalues = new Tensor(2);
    IEigenvalueDecomposition r3 = new IEigenvalueDecomposition(acv);
    IMatrix values = r3.getD();
    strainEigenvalues.setTensor(values);
    cv.put(SlfiCmOliver.STRAIN_EIGENVALUES, strainEigenvalues);

    IMatrix eigenvectors = new IMatrix(3, 3);
    eigenvectors = new IMatrix(r3.getV());
    eigenvectors.transpose();
    cv.put(SlfiCmOliver.STRAIN_EIGENVECTORS, eigenvectors);

    double eqvs = this.getEquivalentStrain(strainEigenvalues, am, mat);
    cv.put(SlfiCmOliver.EQUIVALENT_STRAIN, eqvs);

    // Computing the historical variable.
    double preMaxStrain = (Double) previous.get(SlfiCmOliver.KAPPA);
    if (preMaxStrain <= eqvs) {
      cv.put(SlfiCmOliver.KAPPA, eqvs);
    } else {
      cv.put(SlfiCmOliver.KAPPA, preMaxStrain);
    }
    this.unLoadLaw(strain, am, mat, cv, previous);
  }

  /**
   * The method computes the unload law.
   * @param e strain eigenvalues.
   * @param am analysis model.
   * @param mat material.
   * @param cv constitutive variables.
   * @param previous constitutive variables.
   */
  protected void unLoadLaw(IVector strain, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    double curEqvStrain = (Double) cv.get(SlfiCmOliver.EQUIVALENT_STRAIN);
    double curSdamage = (Double) cv.get(SlfiCmOliver.SDAMAGE);
    double curTdamage = (Double) cv.get(SlfiCmOliver.TDAMAGE);
    double prevSdamage = (Double) previous.get(SlfiCmOliver.SDAMAGE);

    double k0 = ((SimoJuMaterial) mat).getDamageLaw().getKappa0();
    double kcur = (Double) cv.get(SlfiCmOliver.KAPPA);
    double kprev = (Double) previous.get(SlfiCmOliver.KAPPA);

    double fc = curEqvStrain - kcur;
    double kp = kcur - kprev;
    double fp = fc - ((Double) previous.get(SlfiCmOliver.LOADING_FUNCTION));

    if (fc <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
      // Elastic behavior
      curSdamage = 0.0;
      curTdamage = 0.0;
    } else if (fc == 0.0 && kp >= 0.0 && fp == 0.0 || fc == 0.0 && kp >= 0.0 && fp > 0.0) {
      // Loading with damage
      curSdamage = ((SimoJuMaterial) mat).getDamage(curEqvStrain);
      curTdamage = ((SimoJuMaterial) mat).getInelasticModulus(curEqvStrain);
    } else if (fc <= 0.0 && kp == 0.0 && fp < 0.0) {
      // Unloading
      curSdamage = prevSdamage;
      curTdamage = 0.0;
    } else if (fc <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
      // Reloading
      curSdamage = prevSdamage;
      curTdamage = 0.0;
    } else {
      curSdamage = ((SimoJuMaterial) mat).getDamage(curEqvStrain);
      curTdamage = ((SimoJuMaterial) mat).getInelasticModulus(curEqvStrain);
    }

    cv.put(SlfiCmOliver.LOADING_FUNCTION, fc);
    cv.put(SlfiCmOliver.SDAMAGE, curSdamage);
    cv.put(SlfiCmOliver.TDAMAGE, curTdamage);

    double[] dv = new double[1];
    dv[0] = curSdamage;
    IVector dam = new IVector(dv);
    cv.put(Degeneration.DAMAGE_VALUES, dam);

    double[] consVar = new double[2];
    consVar[0] = curEqvStrain;
    consVar[1] = curSdamage;
    IVector aux = new IVector(consVar);
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, aux);
  }

  @Override
  public int getNumberOfPreviousVariables() {
    return 8;
  }

  @Override
  public int getNumberOfVariables() {
    return 8;
  }

  /**
   * Returns the constitutive variables labels.
   * @return Returns the constitutive variables labels.
   */
  public String[] getConstitutiveVariablesLabels() {
    String[] labels = new String[2];
    labels[0] = "EquivalentStrain";
    labels[1] = "Damage";
    return labels;
  }

  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    previous.put(SlfiCmOliver.EQUIVALENT_STRAIN, new Double(0.0));
    previous.put(SlfiCmOliver.SDAMAGE, new Double(0.0));
    previous.put(SlfiCmOliver.TDAMAGE, new Double(0.0));
    Tensor strp = new Tensor(2);
    previous.put(SlfiCmOliver.STRAIN_TENSOR, strp);
    previous.put(SlfiCmOliver.STRAIN_EIGENVALUES, strp);
    previous.put(SlfiCmOliver.STRAIN_EIGENVECTORS, new IMatrix(3, 3));

    previous.put(SlfiCmOliver.LOADING_FUNCTION, new Double(0.0));
    double k0 = ((SimoJuMaterial) mat).getDamageLaw().getKappa0();
    previous.put(SlfiCmOliver.KAPPA, k0);

    cv.put(SlfiCmOliver.EQUIVALENT_STRAIN, new Double(0.0));
    cv.put(SlfiCmOliver.SDAMAGE, new Double(0.0));
    cv.put(SlfiCmOliver.TDAMAGE, new Double(0.0));
    Tensor strcv = new Tensor(2);
    cv.put(SlfiCmOliver.STRAIN_TENSOR, strcv);
    cv.put(SlfiCmOliver.STRAIN_EIGENVALUES, strcv);
    cv.put(SlfiCmOliver.STRAIN_EIGENVECTORS, new IMatrix(3, 3));

    cv.put(SlfiCmOliver.LOADING_FUNCTION, new Double(0.0));
    cv.put(SlfiCmOliver.KAPPA, k0);

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.DAMAGE_VALUES, new IVector(1));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SlfiCmOliver.EQUIVALENT_STRAIN, cv.get(SlfiCmOliver.EQUIVALENT_STRAIN));
    previous.put(SlfiCmOliver.SDAMAGE, cv.get(SlfiCmOliver.SDAMAGE));
    previous.put(SlfiCmOliver.TDAMAGE, cv.get(SlfiCmOliver.TDAMAGE));
    previous.put(SlfiCmOliver.STRAIN_EIGENVALUES, cv.get(SlfiCmOliver.STRAIN_EIGENVALUES));
    previous.put(SlfiCmOliver.STRAIN_EIGENVECTORS, cv.get(SlfiCmOliver.STRAIN_EIGENVECTORS));
    previous.put(SlfiCmOliver.STRAIN_TENSOR, cv.get(SlfiCmOliver.STRAIN_TENSOR));
    previous.put(SlfiCmOliver.LOADING_FUNCTION, cv.get(SlfiCmOliver.LOADING_FUNCTION));
    previous.put(SlfiCmOliver.KAPPA, cv.get(SlfiCmOliver.KAPPA));
  }

}