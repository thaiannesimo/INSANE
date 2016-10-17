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
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.SimoJuMaterial;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents an isotropic Oliver et al. constitutive model. see: J.
 * Oliver, M. Cervera, S. Oller and J. Lubliner, "Isotropic damage models and
 * smeared crack analysis of concrete" in N. B. et. al., editor, SCI-C Computer
 * Aided Analysis and Design of Concrete Structures, pages 945-957, Swansea,
 * 1990. Pineridge Press.
 * 
 * @author Rodrigo Peixoto
 * @since 15/06/2015
 */
public class SLFICMOliver extends IsotropicConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String STRAIN_EIGENVALUES = "STRAIN_EIGENVALUES";

  public static final String STRAIN_EIGENVECTORS = "STRAIN_EIGENVECTORS";

  public static final String STRAIN_TENSOR = "STRAIN_TENSOR";

  public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";

  /** Constructs this Constitutive Model. */
  public SLFICMOliver() {

  }

  /** {@inheritDoc} */
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    Tensor strainTensor = new Tensor(((Tensor) cv.get(SLFICMOliver.STRAIN_TENSOR)));
    Tensor m = new Tensor(elasticTensor.ijklDOTkl(strainTensor));
    m.scale(-1.0);
    return m;
  }

  /** {@inheritDoc} */
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    Tensor strainEigenvalues = (Tensor) cv.get(SLFICMOliver.STRAIN_EIGENVALUES);
    Tensor pEv = this.getPositiveStrainsEigenvalues(strainEigenvalues);
    IMatrix eigenVectors = (IMatrix) cv.get(SLFICMOliver.STRAIN_EIGENVECTORS);
    double eqvs = (Double) cv.get(SLFICMOliver.EQUIVALENT_STRAIN);
    Tensor n;
    if (eqvs != 0) {
      double c = 1.0 / eqvs;
      Tensor rot = new Tensor(2);
      IMatrix l = am.getStrainTransformationMatrix(eigenVectors);
      l.transpose();
      IVector eg = l.mul(am.getActiveInternalVariablesVector(pEv.getTensor()));
      rot.setTensor(am.getActiveInternalVariablesTensor(eg));
      Tensor stressTensor = new Tensor(elasticTensor.ijklDOTkl(rot));
      n = stressTensor.scale(c);
    } else {
      n = new Tensor(2);
    }
    return n;
  }

  /** {@inheritDoc} */
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(0);
    double dwdk = ((Double) cv.get(SLFICMOliver.TDAMAGE));
    h.setElement(0, 0, dwdk);
    return h;
  }

  /**
   * @param strainTensor strain.
   * @param am analysis model.
   * @param mat material.
   * @return eqv strain.
   */
  private double getEquivalentStrain(Tensor strainTensor, AnalysisModel am, Material mat) {
    Tensor elasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    Tensor strainTensor1 = new Tensor(getPositiveStrainsEigenvalues(strainTensor));
    Tensor strainTensor2 = new Tensor(getPositiveStrainsEigenvalues(strainTensor));
    Tensor delta = new Tensor(elasticTensor.ijklDOTkl(strainTensor1));
    Tensor deltaL = new Tensor(delta.ijDOTij(strainTensor2));
    double value = Math.sqrt(deltaL.getTensor().getElement(0, 0));
    return value;
  }

  /**
   * @param strainEigenvalues strain.
   * @return tensor.
   */
  private Tensor getPositiveStrainsEigenvalues(Tensor strainEigenvalues) {
    Tensor aux = new Tensor(strainEigenvalues);
    for (int i = 0; i < aux.getTensor().getNumRow(); i++) {
      for (int j = 0; j < aux.getTensor().getNumCol(); j++) {
        double v = strainEigenvalues.getElement(i, j);
        if (v < 0) {
          aux.setElement(i, j, 0.0);
        }
      }
    }
    return aux;
  }

  /** {@inheritDoc} */
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {

    Tensor strainTensor = new Tensor(2);
    IMatrix acv = am.getInternalVariablesTensor(e, mat.getPs());
    strainTensor.setTensor(acv);
    cv.put(SLFICMOliver.STRAIN_TENSOR, strainTensor);

    Tensor strainEigenvalues = new Tensor(2);
    IEigenvalueDecomposition r3 = new IEigenvalueDecomposition(acv);
    IMatrix values = r3.getD();
    strainEigenvalues.setTensor(values);
    cv.put(SLFICMOliver.STRAIN_EIGENVALUES, strainEigenvalues);

    IMatrix eigenvectors = new IMatrix(3, 3);
    eigenvectors = new IMatrix(r3.getV());
    eigenvectors.transpose();
    cv.put(SLFICMOliver.STRAIN_EIGENVECTORS, eigenvectors);

    double eqvs = this.getEquivalentStrain(strainEigenvalues, am, mat);
    cv.put(SLFICMOliver.EQUIVALENT_STRAIN, eqvs);

    // Computing the historical variable.
    double preMaxStrain = (Double) previous.get(SLFICMOliver.KAPPA);
    if (preMaxStrain <= eqvs) {
      cv.put(SLFICMOliver.KAPPA, eqvs);
    } else {
      cv.put(SLFICMOliver.KAPPA, preMaxStrain);
    }
    this.unLoadLaw(e, am, mat, cv, previous);
  }

  /**
   * The method computes the unload law.
   * 
   * @param e strain eigenvalues.
   * @param am analysis model.
   * @param mat material.
   * @param cv constitutive variables.
   * @param previous constitutive variables.
   */
  protected void unLoadLaw(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    double curEQVStrain = (Double) cv.get(SLFICMOliver.EQUIVALENT_STRAIN);
    double curSDAMAGE = (Double) cv.get(SLFICMOliver.SDAMAGE);
    double curTDAMAGE = (Double) cv.get(SLFICMOliver.TDAMAGE);
    double prevSDAMAGE = (Double) previous.get(SLFICMOliver.SDAMAGE);

    double k0 = ((SimoJuMaterial) mat).getDamageLaw().getKappa0();
    double kcur = (Double) cv.get(SLFICMOliver.KAPPA);
    double kprev = (Double) previous.get(SLFICMOliver.KAPPA);

    double f = curEQVStrain - kcur;
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(SLFICMOliver.LOADING_FUNCTION));

    if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
      // Elastic behavior
      curSDAMAGE = 0.0;
      curTDAMAGE = 0.0;
    } else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
      // Loading with damage
      curSDAMAGE = ((SimoJuMaterial) mat).getDamage(curEQVStrain);
      curTDAMAGE = ((SimoJuMaterial) mat).getInelasticModulus(curEQVStrain);
    } else if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
      // Unloading
      curSDAMAGE = prevSDAMAGE;
      curTDAMAGE = 0.0;
    } else if (f <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
      // Reloading
      curSDAMAGE = prevSDAMAGE;
      curTDAMAGE = 0.0;
    } else {
      curSDAMAGE = ((SimoJuMaterial) mat).getDamage(curEQVStrain);
      curTDAMAGE = ((SimoJuMaterial) mat).getInelasticModulus(curEQVStrain);
    }

    cv.put(SLFICMOliver.LOADING_FUNCTION, f);
    cv.put(SLFICMOliver.SDAMAGE, curSDAMAGE);
    cv.put(SLFICMOliver.TDAMAGE, curTDAMAGE);

    double[] dv = new double[1];
    dv[0] = curSDAMAGE;
    IVector dam = new IVector(dv);
    cv.put(Degeneration.DAMAGE_VALUES, dam);

    double[] consVar = new double[1];
    consVar[0] = curEQVStrain;
    IVector aux = new IVector(consVar);
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, aux);
  }

  /** {@inheritDoc} */
  public int getNumberOfPreviousVariables() {
    return 8;
  }

  /** {@inheritDoc} */
  public int getNumberOfVariables() {
    return 8;
  }

  /**
   * Returns the constitutive variables labels.
   * 
   * @return Returns the constitutive variables labels.
   */
  public String[] getConstitutiveVariablesLabels() {
    String[] labels = new String[1];
    labels[0] = "EquivalentStrain";
    return labels;
  }

  /** {@inheritDoc} */
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    previous.put(SLFICMOliver.EQUIVALENT_STRAIN, new Double(0.0));
    previous.put(SLFICMOliver.SDAMAGE, new Double(0.0));
    previous.put(SLFICMOliver.TDAMAGE, new Double(0.0));
    Tensor strp = new Tensor(2);
    previous.put(SLFICMOliver.STRAIN_TENSOR, strp);
    previous.put(SLFICMOliver.STRAIN_EIGENVALUES, strp);
    previous.put(SLFICMOliver.STRAIN_EIGENVECTORS, new IMatrix(3, 3));

    previous.put(SLFICMOliver.LOADING_FUNCTION, new Double(0.0));
    double k0 = ((SimoJuMaterial) mat).getDamageLaw().getKappa0();
    previous.put(SLFICMOliver.KAPPA, k0);

    cv.put(SLFICMOliver.EQUIVALENT_STRAIN, new Double(0.0));
    cv.put(SLFICMOliver.SDAMAGE, new Double(0.0));
    cv.put(SLFICMOliver.TDAMAGE, new Double(0.0));
    Tensor strcv = new Tensor(2);
    cv.put(SLFICMOliver.STRAIN_TENSOR, strcv);
    cv.put(SLFICMOliver.STRAIN_EIGENVALUES, strcv);
    cv.put(SLFICMOliver.STRAIN_EIGENVECTORS, new IMatrix(3, 3));

    cv.put(SLFICMOliver.LOADING_FUNCTION, new Double(0.0));
    cv.put(SLFICMOliver.KAPPA, k0);

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.DAMAGE_VALUES, new IVector(1));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  /** {@inheritDoc} */
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SLFICMOliver.EQUIVALENT_STRAIN, cv.get(SLFICMOliver.EQUIVALENT_STRAIN));
    previous.put(SLFICMOliver.SDAMAGE, cv.get(SLFICMOliver.SDAMAGE));
    previous.put(SLFICMOliver.TDAMAGE, cv.get(SLFICMOliver.TDAMAGE));
    previous.put(SLFICMOliver.STRAIN_EIGENVALUES, cv.get(SLFICMOliver.STRAIN_EIGENVALUES));
    previous.put(SLFICMOliver.STRAIN_EIGENVECTORS, cv.get(SLFICMOliver.STRAIN_EIGENVECTORS));
    previous.put(SLFICMOliver.STRAIN_TENSOR, cv.get(SLFICMOliver.STRAIN_TENSOR));
    previous.put(SLFICMOliver.LOADING_FUNCTION, cv.get(SLFICMOliver.LOADING_FUNCTION));
    previous.put(SLFICMOliver.KAPPA, cv.get(SLFICMOliver.KAPPA));
  }

}
