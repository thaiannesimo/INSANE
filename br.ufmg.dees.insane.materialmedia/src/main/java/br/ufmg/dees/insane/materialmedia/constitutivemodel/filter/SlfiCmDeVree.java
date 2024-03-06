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
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.DeVreeMaterial;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a isotropic de Vree constitutive model.
 * @author Samuel Silva Penna
 * @since 12/05/2010
 */
public class SlfiCmDeVree extends IsotropicConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";
  public static final String STRAIN_TENSOR = "STRAIN_TENSOR";
  public static final String HARDENING_SOFTENING_POTENTIAL = "HARDENING_SOFTENING_POTENTIAL";
  
  /** The strain eigenvalues matrix. */
  public static final String STRAIN_EIGENVALUES = "STRAIN_EIGENVALUES";

  /** The strain eigenvalues matrix. */
  public static final String STRAIN_EIGENVECTORS = "STRAIN_EIGENVECTORS";

  /** Constructs this Constitutive Model. */
  public SlfiCmDeVree() {

  }

  @Override
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    Tensor strainTensor = new Tensor(((Tensor) cv.get(SlfiCmDeVree.STRAIN_TENSOR)));
    Tensor m = new Tensor(elasticTensor.ijkldotkl(strainTensor));
    m.scale(-1.0);
    return m;
  }

  @Override
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor strainTensor = (Tensor) cv.get(SlfiCmDeVree.STRAIN_TENSOR);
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

    // ao considerar je = eij eij e nao 0.5 eij eij, e apenas as componentes de deformacao
    // energeticamente ativas, o equilibrio tangente fica mais estavel.
    // double je = e.ijDOTij(e).getValue();
    double je = 0.5 * e.ijdotij(e).getValue();

    Tensor dJeDe = e.scale(2.0);
    /*
     * depsDeps is the 4th order identity tensor: depsDeps = I(ijkl) = (1/2) * [d(ik) * d(jl) + d(il) * d(jk)] where
     * d(ij) is the Kronecker Delta
     */
    // Tensor depsDeps = new Tensor(4);
    // depsDeps.setValue(1, 1, 1, 1, 1.0);depsDeps.setValue(1, 2, 1, 2,
    // 1.0);depsDeps.setValue(1, 3, 1, 3, 1.0);
    // depsDeps.setValue(2, 1, 2, 1, 1.0);depsDeps.setValue(2, 2, 2, 2,
    // 1.0);depsDeps.setValue(2, 3, 2, 3, 1.0);
    // depsDeps.setValue(3, 1, 3, 1, 1.0);depsDeps.setValue(3, 2, 3, 2,
    // 1.0);depsDeps.setValue(3, 3, 3, 3, 1.0);

    Tensor depsDeps = delta.ikvecjl(delta).add2(delta.ilvecjk(delta)).scale2(0.5);
    Tensor deDeps1 = delta.ijveckl(delta).scale(1.0 / 3.0);
    /*
     * deDeps1 = I(ijkl) - (1/3) * 1(ij) VEC 1(kl)
     */
    Tensor deDeps = depsDeps.sub3(deDeps1);

    Tensor dJeDeps = dJeDe.kldotklij(deDeps);

    Tensor n = new Tensor(2);
    if (je != 0.0 && tre != 0.0) {
      for (int i = 1; i <= 3; i++) {
        for (int j = 1; j <= 3; j++) {
          double value = ((k - 1.0) / (2.0 * k * (1.0 - v))) * delta.getValue(i, j)
              + 0.5 * (1.0 / (2.0 * k)) * (Math.pow(Math.pow(((k - 1.0) / (1.0 - 2.0 * v)) * tre, 2) + ((12.0 * k) / Math.pow(1.0 + v, 2)) * je, -0.5))
                  * (Math.pow(((k - 1.0) / (1.0 - 2.0 * v)), 2) * 2.0 * tre * delta.getValue(i, j) + ((12.0 * k) / (Math.pow(1.0 + v, 2))) * dJeDeps.getValue(i, j));
          n.setValue(i, j, value);
        }
      }
    }

    return n;
  }

  @Override
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(0);
    double dwdk = ((Double) cv.get(SlfiCmDeVree.TDAMAGE));
    h.setElement(0, 0, dwdk); // USING setValue.
    return h;
  }

  /**
   * getEquivalentStrain.
   * @param strainTensor strain
   * @param am am
   * @param mat mat
   * @return eqv strain
   */
  protected double getEquivalentStrain(Tensor strainTensor, AnalysisModel am, Material mat) {
    double tre = strainTensor.getSecondOrderTrace();
    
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

    double k = ((DeVreeMaterial) mat).getMaterialValues(DeVreeMaterial.K_R);
    double v = ((DeVreeMaterial) mat).getMaterialValues(Material.POISSON);
    
    // ao considerar je = eij eij e nao 0.5 eij eij, e apenas as componentes de deformacao
    // energeticamente ativas, o equilibrio tangente fica mais estavel.
    // double je = e.ijDOTij(e).getValue();
    
    double je = 0.5 * e.ijdotij(e).getValue();
    double value = ((k - 1.0) / (2.0 * k * (1.0 - 2.0 * v))) * tre
        + ((1.0 / (2.0 * k)) * Math.sqrt(((Math.pow(k - 1.0, 2)) / (Math.pow(1.0 - 2.0 * v, 2))) * Math.pow(tre, 2) + ((12.0 * k) / (Math.pow(1.0 + v, 2))) * je));
    return value;
  }

  @Override
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    Tensor strainTensor = new Tensor(2);
    strainTensor.setTensor(am.getActiveInternalVariablesTensor(e));
    cv.put(SlfiCmDeVree.STRAIN_TENSOR, strainTensor);
    
    //new livia start --> this is a provisional implementation just to test the nodal duplication
    IMatrix aux = am.getActiveInternalVariablesTensor(e);
    aux.trim(2, 2);
    IEigenvalueDecomposition ievd = new IEigenvalueDecomposition(aux);
    IMatrix values = ievd.getD();

    Tensor strainEigenvalues = new Tensor(2);
    strainEigenvalues.setTensor(values);
    cv.put(SlfiCmDeVree.STRAIN_EIGENVALUES, strainEigenvalues);
    IMatrix ev = new IMatrix(ievd.getV());
    ev.transpose();
    IMatrix transMatrix = am.getStrainTransformationMatrix(ev);
    cv.put(SlfiCmDeVree.STRAIN_EIGENVECTORS, ev); 
    //new livia end

    double eqvs = this.getEquivalentStrain(strainTensor, am, mat);
    cv.put(SlfiCmDeVree.EQUIVALENT_STRAIN, eqvs);

    // Persist the hardening softening potential
    // Tensor aux = this.getHardeningSofteningPotential(am, mat, cv);
    // double hspot = aux.getValue();
    // cv.put(SLFICMDeVree.HARDENING_SOFTENING_POTENTIAL, hspot);

    // Computing the historical variable.
    double preMaxStrain = (Double) previous.get(SlfiCmDeVree.KAPPA);
    double curEqvS = eqvs;
    if (preMaxStrain <= curEqvS) {
      cv.put(SlfiCmDeVree.KAPPA, curEqvS);
    } else {
      cv.put(SlfiCmDeVree.KAPPA, preMaxStrain);
    }

    this.unLoadLaw(e, am, mat, cv, previous);
    
    double damage = (Double) cv.get(SlfiCmDeVree.SDAMAGE);
    if(damage == 0) {
     
      IVector direction = new IVector(2);
      double[] dc = {ev.getElement(0,0),ev.getElement(0,1)};
      direction.set(dc);
      cv.put(UnifiedConstitutiveModelFilter.DIRECTION_COSINES, direction);

    } else {
      cv.put(UnifiedConstitutiveModelFilter.DIRECTION_COSINES, previous.get(UnifiedConstitutiveModelFilter.DIRECTION_COSINES));
    }
    
    Tensor stressTensor = computeStress(am, mat, cv);
    cv.put(UnifiedConstitutiveModelFilter.STRESS_TENSOR, stressTensor);
  }

  /**
   * The method computes the unload law.
   * @param e strain eigenvalues.
   * @param am analysis model.
   * @param mat material.
   * @param cv constitutive variables.
   * @param previous constitutive variables.
   */
  protected void unLoadLaw(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    double curEqvStrain = (Double) cv.get(SlfiCmDeVree.EQUIVALENT_STRAIN);
    double curSDamage = (Double) cv.get(SlfiCmDeVree.SDAMAGE);
    double curTDamage = (Double) cv.get(SlfiCmDeVree.TDAMAGE);
    double prevSDamage = (Double) previous.get(SlfiCmDeVree.SDAMAGE);

    double k0 = ((DeVreeMaterial) mat).getDamageLaw().getKappa0();
    double kcur = (Double) cv.get(SlfiCmDeVree.KAPPA);
    double kprev = (Double) previous.get(SlfiCmDeVree.KAPPA);

    double f = curEqvStrain - kcur;
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(SlfiCmDeVree.LOADING_FUNCTION));

    if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
      // Elastic behavior
      curSDamage = ((DeVreeMaterial) mat).getDamage(curEqvStrain);
      curTDamage = ((DeVreeMaterial) mat).getInelasticModulus(curEqvStrain);
    } else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
      // Loading with damage
      curSDamage = ((DeVreeMaterial) mat).getDamage(curEqvStrain);
      curTDamage = ((DeVreeMaterial) mat).getInelasticModulus(curEqvStrain);
    } else if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
      // Unloading
      curSDamage = prevSDamage;
      curTDamage = prevSDamage;
    } else if (f <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
      // Reloading
      curSDamage = prevSDamage;
      curTDamage = prevSDamage;
    } else {
      curSDamage = ((DeVreeMaterial) mat).getDamage(curEqvStrain);
      curTDamage = ((DeVreeMaterial) mat).getInelasticModulus(curEqvStrain);
    }

    cv.put(SlfiCmDeVree.LOADING_FUNCTION, f);
    cv.put(SlfiCmDeVree.SDAMAGE, curSDamage);
    cv.put(SlfiCmDeVree.TDAMAGE, curTDamage);
    cv.put(UnifiedConstitutiveModelFilter.DAMAGE_CRACK, curSDamage);
    

    double[] dv = new double[1];
    dv[0] = curSDamage;
    IVector dam = new IVector(dv);
    cv.put(Degeneration.DAMAGE_VALUES, dam);
    
    double[] consVar = new double[2];
    consVar[0] = curEqvStrain;
    consVar[1] = (Double) cv.get(SlfiCmSiDamageMazars.HARDENING_SOFTENING_POTENTIAL);
    IVector aux = new IVector(consVar);
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, aux);
  }

  /**
   * Returns the constitutive variables labels.
   * @return Returns the constitutive variables labels.
   */
  public String[] getConstitutiveVariablesLabels() {
    String[] labels = new String[2];
    labels[0] = SlfiCmDeVree.EQUIVALENT_STRAIN;
    labels[1] = SlfiCmDeVree.HARDENING_SOFTENING_POTENTIAL;
    return labels;
  }
 
  /**
   * Returns the constitutive variables labels.
   * @return Returns the constitutive variables labels.
   */             
  public String[] getDamageVariablesLabels() {
    String[] labels = new String[1];
    labels[0] = SlfiCmSiDamageMazars.SDAMAGE;
    return labels;
  }
  
  /**
   * Heavyside function.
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

  @Override
  public int getNumberOfPreviousVariables() {
    return 5;
  }

  @Override
  public int getNumberOfVariables() {
    return 9;
  }



  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    //LIVIA START this is a provisional implementation just to test the nodal duplication
	 int nIv = am.getNumberOfInternalVariables();
	 Tensor sEVp = new Tensor(2);
	 previous.put(SlfiCmDeVree.STRAIN_EIGENVALUES, sEVp);
	 IMatrix itmp = new IMatrix(nIv, nIv);
	 itmp.setIdentity();
	 IMatrix eingenvectorMatrix = new IMatrix(nIv, nIv);
	 eingenvectorMatrix.setIdentity();
	 previous.put(SlfiCmDeVree.STRAIN_EIGENVECTORS, eingenvectorMatrix);
	 
	 Tensor sEVc = new Tensor(2);
	 cv.put(SlfiCmDeVree.STRAIN_EIGENVALUES, sEVc);
	 cv.put(SlfiCmDeVree.STRAIN_EIGENVECTORS, eingenvectorMatrix);
	//LIVIA END
	previous.put(SlfiCmDeVree.EQUIVALENT_STRAIN, 0.0);
    previous.put(SlfiCmDeVree.SDAMAGE, 0.0);
    previous.put(SlfiCmDeVree.TDAMAGE, 0.0);

    cv.put(UnifiedConstitutiveModelFilter.DAMAGE_CRACK, 0.0);
    previous.put(UnifiedConstitutiveModelFilter.DAMAGE_CRACK, 0.0);
    
    previous.put(SlfiCmDeVree.HARDENING_SOFTENING_POTENTIAL, 0.0);

    previous.put(SlfiCmDeVree.LOADING_FUNCTION, 0.0);
    double k0 = ((DeVreeMaterial) mat).getDamageLaw().getKappa0();
    previous.put(SlfiCmDeVree.KAPPA, k0);
    
    previous.put(UnifiedConstitutiveModelFilter.DIRECTION_COSINES, new IVector(2));

    cv.put(SlfiCmDeVree.EQUIVALENT_STRAIN, 0.0);
    cv.put(SlfiCmDeVree.SDAMAGE, 0.0);
    cv.put(SlfiCmDeVree.TDAMAGE, 0.0);
    Tensor strcv = new Tensor(2);
    cv.put(SlfiCmDeVree.STRAIN_TENSOR, strcv);

    cv.put(SlfiCmDeVree.LOADING_FUNCTION, 0.0);
    cv.put(SlfiCmDeVree.KAPPA, k0);

    cv.put(SlfiCmDeVree.HARDENING_SOFTENING_POTENTIAL, 0.0);
    
    cv.put(UnifiedConstitutiveModelFilter.DIRECTION_COSINES, new IVector(2));

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
    cv.put(Degeneration.DAMAGE_VALUES, new IVector(this.getDamageVariablesLabels().length));
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
	//LIVIA START this is a provisional implementation just to test the nodal duplication
	previous.put(SlfiCmDeVree.STRAIN_EIGENVALUES, cv.get(SlfiCmDeVree.STRAIN_EIGENVALUES));
    previous.put(SlfiCmDeVree.STRAIN_EIGENVECTORS, cv.get(SlfiCmDeVree.STRAIN_EIGENVECTORS));
	//LIVIA END
    previous.put(SlfiCmDeVree.EQUIVALENT_STRAIN, cv.get(SlfiCmDeVree.EQUIVALENT_STRAIN));
    previous.put(SlfiCmDeVree.SDAMAGE, cv.get(SlfiCmDeVree.SDAMAGE));
    previous.put(SlfiCmDeVree.TDAMAGE, cv.get(SlfiCmDeVree.TDAMAGE));
    previous.put(SlfiCmDeVree.LOADING_FUNCTION, cv.get(SlfiCmDeVree.LOADING_FUNCTION));
    previous.put(SlfiCmDeVree.KAPPA, cv.get(SlfiCmDeVree.KAPPA));
    previous.put(SlfiCmDeVree.HARDENING_SOFTENING_POTENTIAL, cv.get(SlfiCmDeVree.HARDENING_SOFTENING_POTENTIAL)); ///////
    previous.put(UnifiedConstitutiveModelFilter.DAMAGE_CRACK, cv.get(UnifiedConstitutiveModelFilter.DAMAGE_CRACK));
    previous.put(SlfiCmSimoJu.HARDENING_SOFTENING_POTENTIAL, cv.get(SlfiCmSimoJu.HARDENING_SOFTENING_POTENTIAL)); 
    previous.put(SlfoCmSoDamageDeBorstFilter.DIRECTION_COSINES, cv.get(SlfoCmSoDamageDeBorstFilter.DIRECTION_COSINES));
    previous.put(SlfiCmSimoJu.HARDENING_SOFTENING_POTENTIAL, cv.get(SlfiCmSimoJu.HARDENING_SOFTENING_POTENTIAL)); 
    previous.put(SlfoCmSoDamageDeBorstFilter.DIRECTION_COSINES, cv.get(SlfoCmSoDamageDeBorstFilter.DIRECTION_COSINES));
  }

}