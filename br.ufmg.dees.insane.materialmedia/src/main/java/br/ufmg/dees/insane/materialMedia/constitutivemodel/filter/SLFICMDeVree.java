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

package br.ufmg.dees.insane.materialMedia.constitutivemodel.filter;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.material.DeVreeMaterial;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a isotropic de Vree constitutive model.
 * 
 * @author Samuel Silva Penna
 * @since 12/05/2010
 */
public class SLFICMDeVree extends IsotropicConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";
  public static final String STRAIN_TENSOR = "STRAIN_TENSOR";
  public static final String HARDENING_SOFTENING_POTENTIAL = "HARDENING_SOFTENING_POTENTIAL";

  /** Constructs this Constitutive Model. */
  public SLFICMDeVree() {

  }

  /** {@inheritDoc} */
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    Tensor strainTensor = new Tensor(((Tensor) cv.get(SLFICMDeVree.STRAIN_TENSOR)));
    Tensor m = new Tensor(elasticTensor.ijklDOTkl(strainTensor));
    m.scale(-1.0);
    return m;
  }

  /** {@inheritDoc} */
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor strainTensor = (Tensor) cv.get(SLFICMDeVree.STRAIN_TENSOR);
    double k = ((DeVreeMaterial) mat).getMaterialValues(DeVreeMaterial.K_R);
    double v = ((DeVreeMaterial) mat).getMaterialValues(Material.POISSON);
    double tre = strainTensor.getValue(1, 1) + strainTensor.getValue(2, 2) + strainTensor.getValue(3, 3);

    Tensor delta = new Tensor(2);
    delta.setElement(0, 0, 1.0);
    delta.setElement(1, 1, 1.0);
    delta.setElement(2, 2, 1.0);

    Tensor e = new Tensor(2);
    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        double value = strainTensor.getValue(i, j) - delta.getValue(i, j) * (tre / 3.0);
        e.setValue(i, j, value);
      }
    }

    // ao considerar je = eij eij e n�o 0.5 eij eij, e apenas as componentes de
    // deformacao
    // energeticamente ativas, o equil�brio tangente fica mais estavel.
    // double je = e.ijDOTij(e).getValue();
    double je = 0.5 * e.ijDOTij(e).getValue();

    Tensor dJeDe = e.scale(2.0);
    /*
     * depsDeps is the 4th order identity tensor: depsDeps = I(ijkl) = (1/2) *
     * [d(ik) * d(jl) + d(il) * d(jk)] where d(ij) is the Kronecker Delta
     */
    // Tensor depsDeps = new Tensor(4);
    // depsDeps.setValue(1, 1, 1, 1, 1.0);depsDeps.setValue(1, 2, 1, 2,
    // 1.0);depsDeps.setValue(1, 3, 1, 3, 1.0);
    // depsDeps.setValue(2, 1, 2, 1, 1.0);depsDeps.setValue(2, 2, 2, 2,
    // 1.0);depsDeps.setValue(2, 3, 2, 3, 1.0);
    // depsDeps.setValue(3, 1, 3, 1, 1.0);depsDeps.setValue(3, 2, 3, 2,
    // 1.0);depsDeps.setValue(3, 3, 3, 3, 1.0);

    Tensor depsDeps = delta.ikVECjl(delta).add2(delta.ilVECjk(delta)).scale2(0.5);
    Tensor deDeps1 = delta.ijVECkl(delta).scale(1.0 / 3.0);
    /*
     * deDeps1 = I(ijkl) - (1/3) * 1(ij) VEC 1(kl)
     */
    Tensor deDeps = depsDeps.sub3(deDeps1);

    Tensor dJeDeps = dJeDe.klDOTklij(deDeps);

    Tensor n = new Tensor(2);
    if (je != 0.0 && tre != 0.0) {
      for (int i = 1; i <= 3; i++) {
        for (int j = 1; j <= 3; j++) {
          double value = ((k - 1.0) / (2.0 * k * (1.0 - v))) * delta.getValue(i, j) + 0.5 * (1.0 / (2.0 * k))
              * (Math.pow(Math.pow(((k - 1.0) / (1.0 - 2.0 * v)) * tre, 2) + ((12.0 * k) / Math.pow(1.0 + v, 2)) * je,
                  -0.5))
              * (Math.pow(((k - 1.0) / (1.0 - 2.0 * v)), 2) * 2.0 * tre * delta.getValue(i, j)
                  + ((12.0 * k) / (Math.pow(1.0 + v, 2))) * dJeDeps.getValue(i, j));
          n.setValue(i, j, value);
        }
      }
    }

    return n;
  }

  /** {@inheritDoc} */
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(0);
    double dwdk = ((Double) cv.get(SLFICMDeVree.TDAMAGE));
    h.setElement(0, 0, dwdk); // USING setValue.
    return h;
  }

  /**
   * @param strainTensor strain
   * @param am am
   * @param mat mat
   * @return eqv strain
   */
  protected double getEquivalentStrain(Tensor strainTensor, AnalysisModel am, Material mat) {
    double k = ((DeVreeMaterial) mat).getMaterialValues(DeVreeMaterial.K_R);
    double v = ((DeVreeMaterial) mat).getMaterialValues(Material.POISSON);
    double tre = strainTensor.getValue(1, 1) + strainTensor.getValue(2, 2); // +
                                                                            // strainTensor.getValue(3,
                                                                            // 3);

    Tensor delta = new Tensor(2);
    delta.setElement(0, 0, 1.0);
    delta.setElement(1, 1, 1.0);
    delta.setElement(2, 2, 1.0);

    Tensor e = new Tensor(2);
    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        double value = strainTensor.getValue(i, j) - delta.getValue(i, j) * (tre / 3.0);
        e.setValue(i, j, value);
      }
    }

    // ao considerar je = eij eij e n�o 0.5 eij eij, e apenas as componentes de
    // deformacao
    // energeticamente ativas, o equil�brio tangente fica mais estavel.
    // double je = e.ijDOTij(e).getValue();

    double je = 0.5 * e.ijDOTij(e).getValue();
    double value = ((k - 1.0) / (2.0 * k * (1.0 - 2.0 * v))) * tre
        + ((1.0 / (2.0 * k)) * Math.sqrt(((Math.pow(k - 1.0, 2)) / (Math.pow(1.0 - 2.0 * v, 2))) * Math.pow(tre, 2)
            + ((12.0 * k) / (Math.pow(1.0 + v, 2))) * je));
    return value;
  }

  /**
   * {@inheritDoc}
   * 
   * @throws Exception
   */
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) throws Exception {
    Tensor strainTensor = new Tensor(2);
    strainTensor.setTensor(am.getInternalVariablesTensor(e, mat.getPs()));
    cv.put(SLFICMDeVree.STRAIN_TENSOR, strainTensor);

    double eqvs = this.getEquivalentStrain(strainTensor, am, mat);
    cv.put(SLFICMDeVree.EQUIVALENT_STRAIN, eqvs);

    // Persist the hardening softening potential
    // Tensor aux = this.getHardeningSofteningPotential(am, mat, cv);
    // double hspot = aux.getValue();
    // cv.put(SLFICMDeVree.HARDENING_SOFTENING_POTENTIAL, hspot);

    // Computing the historical variable.
    double preMaxStrain = (Double) previous.get(SLFICMDeVree.KAPPA);
    double curEQVS = eqvs;
    if (preMaxStrain <= curEQVS) {
      cv.put(SLFICMDeVree.KAPPA, curEQVS);
    } else {
      cv.put(SLFICMDeVree.KAPPA, preMaxStrain);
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
    double curEQVStrain = (Double) cv.get(SLFICMDeVree.EQUIVALENT_STRAIN);
    double curSDAMAGE = (Double) cv.get(SLFICMDeVree.SDAMAGE);
    double curTDAMAGE = (Double) cv.get(SLFICMDeVree.TDAMAGE);
    double prevSDAMAGE = (Double) previous.get(SLFICMDeVree.SDAMAGE);

    double k0 = ((DeVreeMaterial) mat).getDamageLaw().getKappa0();
    double kcur = (Double) cv.get(SLFICMDeVree.KAPPA);
    double kprev = (Double) previous.get(SLFICMDeVree.KAPPA);

    double f = curEQVStrain - kcur;
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(SLFICMDeVree.LOADING_FUNCTION));

    if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
      // Elastic behavior
      curSDAMAGE = ((DeVreeMaterial) mat).getDamage(curEQVStrain);
      curTDAMAGE = ((DeVreeMaterial) mat).getInelasticModulus(curEQVStrain);
    } else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
      // Loading with damage
      curSDAMAGE = ((DeVreeMaterial) mat).getDamage(curEQVStrain);
      curTDAMAGE = ((DeVreeMaterial) mat).getInelasticModulus(curEQVStrain);
    } else if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
      // Unloading
      curSDAMAGE = prevSDAMAGE;
      curTDAMAGE = prevSDAMAGE;
    } else if (f <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
      // Reloading
      curSDAMAGE = prevSDAMAGE;
      curTDAMAGE = prevSDAMAGE;
    } else {
      curSDAMAGE = ((DeVreeMaterial) mat).getDamage(curEQVStrain);
      curTDAMAGE = ((DeVreeMaterial) mat).getInelasticModulus(curEQVStrain);
    }

    cv.put(SLFICMDeVree.LOADING_FUNCTION, f);
    cv.put(SLFICMDeVree.SDAMAGE, curSDAMAGE);
    cv.put(SLFICMDeVree.TDAMAGE, curTDAMAGE);

    double[] consVar = new double[3];
    consVar[0] = curEQVStrain;
    consVar[1] = curSDAMAGE;
    consVar[2] = (Double) cv.get(SLFICMDeVree.HARDENING_SOFTENING_POTENTIAL);
    IVector aux = new IVector(consVar);
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, aux);
  }

  /**
   * Heavyside function.
   * 
   * @param x value
   * @return 0 or 1.
   */
  protected double getHeavyside(double x) {
    double r = 0;
    if (x >= 0.0) {
      r = 1.0;
    } else {
      r = 0.0;
    }
    return r;
  }

  /** {@inheritDoc} */
  public int getNumberOfPreviousVariables() {
    return 5;
  }

  /** {@inheritDoc} */
  public int getNumberOfVariables() {
    return 9;
  }

  /**
   * Returns the constitutive variables labels.
   * 
   * @return Returns the constitutive variables labels.
   */
  public String[] getConstitutiveVariablesLabels() {
    String[] labels = new String[3];
    labels[0] = "EquivalentStrain";
    labels[1] = "Damage";
    labels[2] = "HardeningSofteningPotential";
    return labels;
  }

  /** {@inheritDoc} */
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    previous.put(SLFICMDeVree.EQUIVALENT_STRAIN, new Double(0.0));
    previous.put(SLFICMDeVree.SDAMAGE, new Double(0.0));
    previous.put(SLFICMDeVree.TDAMAGE, new Double(0.0));

    previous.put(SLFICMDeVree.HARDENING_SOFTENING_POTENTIAL, new Double(0.0));

    previous.put(SLFICMDeVree.LOADING_FUNCTION, new Double(0.0));
    double k0 = ((DeVreeMaterial) mat).getDamageLaw().getKappa0();
    previous.put(SLFICMDeVree.KAPPA, k0);

    cv.put(SLFICMDeVree.EQUIVALENT_STRAIN, new Double(0.0));
    cv.put(SLFICMDeVree.SDAMAGE, new Double(0.0));
    cv.put(SLFICMDeVree.TDAMAGE, new Double(0.0));
    Tensor strcv = new Tensor(2);
    cv.put(SLFICMDeVree.STRAIN_TENSOR, strcv);

    cv.put(SLFICMDeVree.LOADING_FUNCTION, new Double(0.0));
    cv.put(SLFICMDeVree.KAPPA, k0);

    cv.put(SLFICMDeVree.HARDENING_SOFTENING_POTENTIAL, new Double(0.0));

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  /** {@inheritDoc} */
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SLFICMDeVree.EQUIVALENT_STRAIN, cv.get(SLFICMDeVree.EQUIVALENT_STRAIN));
    previous.put(SLFICMDeVree.SDAMAGE, cv.get(SLFICMDeVree.SDAMAGE));
    previous.put(SLFICMDeVree.TDAMAGE, cv.get(SLFICMDeVree.TDAMAGE));
    previous.put(SLFICMDeVree.LOADING_FUNCTION, cv.get(SLFICMDeVree.LOADING_FUNCTION));
    previous.put(SLFICMDeVree.KAPPA, cv.get(SLFICMDeVree.KAPPA));
    previous.put(SLFICMSimoJu.HARDENING_SOFTENING_POTENTIAL, cv.get(SLFICMSimoJu.HARDENING_SOFTENING_POTENTIAL)); ///////
  }

}
