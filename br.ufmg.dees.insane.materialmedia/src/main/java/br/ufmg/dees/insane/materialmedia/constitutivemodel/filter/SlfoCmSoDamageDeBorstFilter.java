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
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.DeBorstMaterial;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;
import br.ufmg.dees.insane.util.statistics.SpatialAverage;
import br.ufmg.dees.insane.util.statistics.distributionfunction.DistributionFunction;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * This class represents a seared constitutive model.
 * 
 * @author Samuel Silva Penna
 * @since 26/05/2010
 */
public class SlfoCmSoDamageDeBorstFilter extends SlfConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  /** The strain eigenvalues matrix. */
  public static final String STRAIN_EIGENVALUES = "STRAIN_EIGENVALUES";

  /** The strain eigenvalues matrix. */
  public static final String STRAIN_EIGENVECTORS = "STRAIN_EIGENVECTORS";

  /** The strain eigenvalues matrix. */
  public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";
  /** The strain eigenvalues matrix. */
  public static final String EQUIVALENT_STRAIN_LOCAL = "EQUIVALENT_STRAIN_LOCAL";

  public static final String IS_DAMAGE = "IS_DAMAGE";

  public static final String IS_LOADING = "IS_LOADING";

  /** Constructs this Constitutive Model. */
  public SlfoCmSoDamageDeBorstFilter() {

  }

  @Override
  public Tensor getSecantTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    double w = (Double) cv.get(SlfoCmSoDamageDeBorstFilter.SDAMAGE);
    double e0 = mat.getMaterialValues(DeBorstMaterial.E0);
    double v = mat.getMaterialValues(DeBorstMaterial.POISSON);
    double e1 = (1.0 - w) * e0;
    double vxy = v;
    double vyx = v;
    double e2 = e0;
    double k = 1.0 / (1.0 - (1.0 - w) * vxy * vyx);
    double gxy = (e2 * e1 * e0) / (e0 * e1 + e0 * e2 + 2.0 * v * e1 * e2);
    double bth = mat.getMaterialValues(DeBorstMaterial.BTH);
    double g = e0 / (2.0 * (1.0 + v));
    if (gxy < bth * g) {
      gxy = g * bth;
    }

    Tensor secantTensor = new Tensor(4);
    secantTensor.setElement(0, 0, k * e1);
    secantTensor.setElement(1, 1, k * vxy * e1);
    secantTensor.setElement(3, 3, k * vyx * e1);
    secantTensor.setElement(4, 4, k * e2);
    secantTensor.setElement(0, 4, gxy);

    return secantTensor;
  }

  @Override
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    double w = (Double) cv.get(SlfoCmSoDamageDeBorstFilter.SDAMAGE);
    double e0 = mat.getMaterialValues(DeBorstMaterial.E0);
    double v = mat.getMaterialValues(DeBorstMaterial.POISSON);
    double e1 = (1.0 - w) * e0;
    double e2 = e0;
    double gxy = (e2 * e1 * e0) / (e0 * e1 + e0 * e2 + 2.0 * v * e1 * e2);
    double bth = mat.getMaterialValues(DeBorstMaterial.BTH);
    double g = e0 / (2.0 * (1.0 + v));
    if (gxy < bth * g) {
      gxy = g * bth;
    }

    Tensor strains = new Tensor((Tensor) cv.get(SlfoCmSoDamageDeBorstFilter.STRAIN_EIGENVALUES));
    double enn = strains.getElement(0, 0);
    double ess = strains.getElement(1, 1);
    double ens = strains.getElement(0, 1) * 2.0;
    Tensor dCs = getSecantTensor(am, mat, cv);
    Tensor res = dCs.ijkldotkl((Tensor) cv.get(SlfoCmSoDamageDeBorstFilter.STRAIN_EIGENVALUES));
    double d33 = 0.0;
    if ((enn - ess) != 0.0) {
      d33 = (-1.0) * (res.getElement(0, 0) - res.getElement(1, 1)) / (2.0 * (enn - ess));
    }

    Tensor sD = new Tensor(4);
    double dkde = 1.0;
    if (((Boolean) cv.get(SlfoCmSoDamageDeBorstFilter.IS_LOADING)).booleanValue()) {
      dkde = 0.0;
    }
    double d11 = dkde * e0 * (enn + v * ess) / Math.pow((1.0 - (1.0 - w) * v * v), 2);
    double d31 = dkde * gxy * ens;
    sD.setElement(0, 0, d11);
    sD.setElement(3, 3, v * d11);
    sD.setElement(0, 3, v * d31);
    sD.setElement(4, 4, v * v * d11);
    sD.setElement(0, 4, v * d33);
    sD.scale(-1.0);

    Tensor m = new Tensor(sD.ijkldotkl(strains));

    return m;
  }

  @Override
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor n = new Tensor(2);
    n.setElement(0, 0, 1.0);
    return n;
  }

  @Override
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(0);
    double dwdk = ((Double) cv.get(SlfoCmSoDamageDeBorstFilter.TDAMAGE));
    h.setElement(0, 0, dwdk);
    return h;
  }

  /**
   * getEquivalentStrain.
   * 
   * @param strainTensor strain
   * @return eqv strain
   */
  protected double getEquivalentStrain(Tensor strainTensor) {
    // Getting the maximum positive eigenvalue
    double evCur = strainTensor.getElement(0, 0);
    for (int i = 0; i < strainTensor.getTensor().getNumCol(); i++) {
      double aux = strainTensor.getElement(i, i);
      if (evCur <= aux && aux > 0.0) {
        evCur = aux;
      }
    }
    return evCur;
  }

  @Override
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    Tensor strainEigenvalues = new Tensor(2);
    double eqvStrain = 0.0;
    if (!((Boolean) cv.get(SlfoCmSoDamageDeBorstFilter.IS_DAMAGE))) {
      IMatrix aux = am.getActiveInternalVariablesTensor(e);
      aux.trim(2, 2);
      IEigenvalueDecomposition ievd = new IEigenvalueDecomposition(aux);
      IMatrix values = ievd.getD();

      strainEigenvalues = new Tensor(2);
      strainEigenvalues.setTensor(values);
      cv.put(SlfoCmSoDamageDeBorstFilter.STRAIN_EIGENVALUES, strainEigenvalues);
      IMatrix ev = new IMatrix(ievd.getV());
      ev.transpose();
      IMatrix transMatrix = am.getStrainTransformationMatrix(ev);

      eqvStrain = this.getEquivalentStrain(strainEigenvalues);
      cv.put(SlfoCmSoDamageDeBorstFilter.EQUIVALENT_STRAIN, eqvStrain);

      // Computing the crack limit
      double et = ((DeBorstMaterial) mat).getDamageLaw().getKappa0();

      // Checking if starts cracking
      if (Math.abs(et) - Math.abs(eqvStrain) < SlfoCmSoDamageDeBorstFilter.ZERO && eqvStrain > 0.0) {
        cv.put(SlfoCmSoDamageDeBorstFilter.IS_DAMAGE, true);
        previous.put(UnifiedConstitutiveModelFilter.TRANSFORMATION_MATRIX, transMatrix);
      }
    } else {
      cv.put(MlfoCmFixedScPlaneStressFilter.TRANSFORMATION_MATRIX, previous.get(MlfoCmFixedScPlaneStressFilter.TRANSFORMATION_MATRIX));
      IVector localStrain = ((IMatrix) cv.get(MlfoCmFixedScPlaneStressFilter.TRANSFORMATION_MATRIX)).mul(e);

      IMatrix values = am.getActiveInternalVariablesTensor(localStrain);
      values.trim(2, 2);
      strainEigenvalues = new Tensor(2);
      strainEigenvalues.setTensor(values);

      cv.put(MlfoCmFixedScPlaneStressFilter.STRAIN_EIGENVALUES, strainEigenvalues);

      eqvStrain = this.getEquivalentStrain(strainEigenvalues);
      cv.put(SlfoCmSoDamageDeBorstFilter.EQUIVALENT_STRAIN, eqvStrain);
    }

    // Computing the historical variable.
    double preMaxStrain = (Double) previous.get(SlfoCmSoDamageDeBorstFilter.KAPPA);
    if (preMaxStrain <= eqvStrain) {
      cv.put(SlfoCmSoDamageDeBorstFilter.KAPPA, eqvStrain);
    } else {
      cv.put(SlfoCmSoDamageDeBorstFilter.KAPPA, preMaxStrain);
    }
    this.unLoadLaw(e, am, mat, cv, previous);
  }

  /**
   * The method computes the unload law.
   * 
   * @param eigenvalues strain eigenvalues.
   * @param am analysis model.
   * @param mat material.
   * @param cv constitutive variables.
   * @param previous constitutive variables.
   */
  protected void unLoadLaw(IVector eigenvalues, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    double curEqvStrain = (Double) cv.get(SlfoCmSoDamageDeBorstFilter.EQUIVALENT_STRAIN);
    double evCur = curEqvStrain;
    double curSDamage = 0.0;
    double curTDamage = 0.0;
    double prevSDamage = (Double) previous.get(SlfoCmSoDamageDeBorstFilter.SDAMAGE);

    double k0 = ((DeBorstMaterial) mat).getDamageLaw().getKappa0();
    double kcur = (Double) cv.get(SlfoCmSoDamageDeBorstFilter.KAPPA);
    double kprev = (Double) previous.get(SlfoCmSoDamageDeBorstFilter.KAPPA);

    double f = evCur - kcur;
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(SlfoCmSoDamageDeBorstFilter.LOADING_FUNCTION));

    if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && Math.abs(kcur - k0) < UnifiedConstitutiveModelFilter.ZERO) {
      // Elastic behavior
      cv.put(SlfoCmSoDamageDeBorstFilter.IS_LOADING, true);
      curSDamage = ((DeBorstMaterial) mat).getDamage(curEqvStrain);
      curTDamage = ((DeBorstMaterial) mat).getInelasticModulus(curEqvStrain);
    } else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
      // Loading with damage
      cv.put(SlfoCmSoDamageDeBorstFilter.IS_LOADING, true);
      curSDamage = ((DeBorstMaterial) mat).getDamage(curEqvStrain);
      curTDamage = ((DeBorstMaterial) mat).getInelasticModulus(curEqvStrain);
    } else if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
      // Unloading
      cv.put(SlfoCmSoDamageDeBorstFilter.IS_LOADING, false);
      curSDamage = prevSDamage;
      curTDamage = 0.0;
    } else if (f <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
      // Reloading
      cv.put(SlfoCmSoDamageDeBorstFilter.IS_LOADING, false);
      curSDamage = prevSDamage;
      curTDamage = 0.0;
    } else {
      // Loading with damage
      cv.put(SlfoCmSoDamageDeBorstFilter.IS_LOADING, true);
      curSDamage = ((DeBorstMaterial) mat).getDamage(curEqvStrain);
      curTDamage = ((DeBorstMaterial) mat).getInelasticModulus(curEqvStrain);
    }

    cv.put(SlfoCmSoDamageDeBorstFilter.LOADING_FUNCTION, f);
    cv.put(SlfoCmSoDamageDeBorstFilter.SDAMAGE, curSDamage);
    cv.put(SlfoCmSoDamageDeBorstFilter.TDAMAGE, curTDamage);

    double[] dv = new double[1];
    dv[0] = curSDamage;
    IVector dam = new IVector(dv);
    cv.put(Degeneration.DAMAGE_VALUES, dam);
    
    double[] consVar = new double[1];
    consVar[0] = (Double) cv.get(SlfoCmSoDamageDeBorstFilter.EQUIVALENT_STRAIN_LOCAL);
    IVector aux = new IVector(consVar);
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, aux);
    
  }
  
  /**
   * Returns the constitutive variables labels.
   * @return Returns the constitutive variables labels.
   */
  public String[] getConstitutiveVariablesLabels() {
    String[] labels = new String[1];
    labels[0] = "LocalEquivalentStrain";
    return labels;
  }

  @Override
  public int getNumberOfPreviousVariables() {
    return 9;
  }

  @Override
  public int getNumberOfVariables() {
    return 9;
  }

  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {

    cv.put(SlfoCmSoDamageDeBorstFilter.IS_LOADING, true);

    int nIv = am.getNumberOfInternalVariables();

    Tensor sEVp = new Tensor(2);
    previous.put(SlfoCmSoDamageDeBorstFilter.STRAIN_EIGENVALUES, sEVp);
    previous.put(SlfoCmSoDamageDeBorstFilter.EQUIVALENT_STRAIN, 0.0);
    previous.put(SlfoCmSoDamageDeBorstFilter.EQUIVALENT_STRAIN_LOCAL, 0.0);
    IMatrix itmp = new IMatrix(nIv, nIv);
    itmp.setIdentity();
    previous.put(UnifiedConstitutiveModelFilter.TRANSFORMATION_MATRIX, itmp);
    previous.put(SlfoCmSoDamageDeBorstFilter.IS_DAMAGE, false);
    previous.put(SlfoCmSoDamageDeBorstFilter.SDAMAGE, 0.0);
    previous.put(SlfoCmSoDamageDeBorstFilter.TDAMAGE, 0.0);

    double k0 = ((DeBorstMaterial) mat).getDamageLaw().getKappa0();

    previous.put(SlfoCmSoDamageDeBorstFilter.LOADING_FUNCTION, 0.0);
    previous.put(SlfoCmSoDamageDeBorstFilter.KAPPA, k0);

    Tensor sEVc = new Tensor(2);
    cv.put(SlfoCmSoDamageDeBorstFilter.STRAIN_EIGENVALUES, sEVc);
    cv.put(SlfoCmSoDamageDeBorstFilter.EQUIVALENT_STRAIN_LOCAL, 0.0);
    cv.put(SlfoCmSoDamageDeBorstFilter.EQUIVALENT_STRAIN, 0.0);
    IMatrix itmc = new IMatrix(nIv, nIv);
    itmc.setIdentity();
    cv.put(UnifiedConstitutiveModelFilter.TRANSFORMATION_MATRIX, itmc);
    cv.put(SlfoCmSoDamageDeBorstFilter.SDAMAGE, 0.0);
    cv.put(SlfoCmSoDamageDeBorstFilter.TDAMAGE, 0.0);
    cv.put(SlfoCmSoDamageDeBorstFilter.IS_DAMAGE, false);

    cv.put(SlfoCmSoDamageDeBorstFilter.LOADING_FUNCTION, 0.0);
    cv.put(SlfoCmSoDamageDeBorstFilter.KAPPA, k0);

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.DAMAGE_VALUES, new IVector(1));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SlfoCmSoDamageDeBorstFilter.STRAIN_EIGENVALUES, cv.get(SlfoCmSoDamageDeBorstFilter.STRAIN_EIGENVALUES));
    previous.put(SlfoCmSoDamageDeBorstFilter.EQUIVALENT_STRAIN, cv.get(SlfoCmSoDamageDeBorstFilter.EQUIVALENT_STRAIN));
    previous.put(UnifiedConstitutiveModelFilter.TRANSFORMATION_MATRIX, cv.get(UnifiedConstitutiveModelFilter.TRANSFORMATION_MATRIX));
    previous.put(SlfoCmSoDamageDeBorstFilter.IS_DAMAGE, cv.get(SlfoCmSoDamageDeBorstFilter.IS_DAMAGE));
    previous.put(SlfoCmSoDamageDeBorstFilter.SDAMAGE, cv.get(SlfoCmSoDamageDeBorstFilter.SDAMAGE));
    previous.put(SlfoCmSoDamageDeBorstFilter.TDAMAGE, cv.get(SlfoCmSoDamageDeBorstFilter.TDAMAGE));
    previous.put(SlfoCmSoDamageDeBorstFilter.LOADING_FUNCTION, cv.get(SlfoCmSoDamageDeBorstFilter.LOADING_FUNCTION));
    previous.put(SlfoCmSoDamageDeBorstFilter.KAPPA, cv.get(SlfoCmSoDamageDeBorstFilter.KAPPA));
  }
  
  @Override
  public void getDegenerationAverageValues(Degeneration dgn, ArrayList<Degeneration> previousDegenerations) {
    ArrayList<IPoint3d> points = new ArrayList<IPoint3d>();
    ArrayList<Object> values = new ArrayList<Object>();
    ArrayList<Object> currentValues = new ArrayList<Object>();
    ArrayList<Object> weights = new ArrayList<Object>();
    
    for (int i = 0; i<previousDegenerations.size(); i++) {
      Degeneration dg = previousDegenerations.get(i);
      points.add(i, dg.getRepresentation().getCartesianCoords());
      double eqvStrain = (Double) dg.getRepresentation().getPreviousVariables(SlfoCmSoDamageDeBorstFilter.EQUIVALENT_STRAIN);
      double sdamage = (Double) dg.getRepresentation().getPreviousVariables(SlfoCmSoDamageDeBorstFilter.SDAMAGE);
      double tdamage = (Double) dg.getRepresentation().getPreviousVariables(SlfoCmSoDamageDeBorstFilter.TDAMAGE);
      double kappa = (Double) dg.getRepresentation().getPreviousVariables(SlfoCmSoDamageDeBorstFilter.KAPPA);
      double loadingFunction = (Double) dg.getRepresentation().getPreviousVariables(SlfoCmSoDamageDeBorstFilter.LOADING_FUNCTION);
      
      double[] vec = new double[5];
      vec[0] = eqvStrain;
      vec[1] = sdamage;
      vec[2] = tdamage;
      vec[3] = kappa;
      vec[4] = loadingFunction;

      IVector localValues = new IVector(vec);
      values.add(i, localValues);
      
      if (previousDegenerations.get(0).getRepresentation().getCm() instanceof LinearElasticConstModel) {
        
        double currentEqvStrain = (Double) dg.getRepresentation().getConstitutiveVariables(SlfoCmSoDamageDeBorstFilter.EQUIVALENT_STRAIN);
        double currentSdamage = (Double) dg.getRepresentation().getConstitutiveVariables(SlfoCmSoDamageDeBorstFilter.SDAMAGE);
        double currentTdamage = (Double) dg.getRepresentation().getConstitutiveVariables(SlfoCmSoDamageDeBorstFilter.TDAMAGE);
        double currentKappa = (Double) dg.getRepresentation().getConstitutiveVariables(SlfoCmSoDamageDeBorstFilter.KAPPA);
        double currentLoadingFunction = (Double) dg.getRepresentation().getConstitutiveVariables(SlfoCmSoDamageDeBorstFilter.LOADING_FUNCTION);
      
      vec[0] = currentEqvStrain;
      vec[1] = currentSdamage;
      vec[2] = currentTdamage;
      vec[3] = currentKappa;
      vec[4] = currentLoadingFunction;
      
      IVector currentLocalValues = new IVector(vec);
      currentValues.add(i, currentLocalValues);
    }

      double w = (Double) dg.getRepresentation().getConstitutiveVariables(Degeneration.W);
      double j = (Double) dg.getRepresentation().getConstitutiveVariables(Degeneration.J);
      weights.add(i, w * j);
    }
    SpatialAverage nlocal = new SpatialAverage();
    nlocal.setPoints(points);
    nlocal.setValues(values);
    nlocal.setWeight(weights);
    nlocal.setOrigin((IPoint3d) dgn.getRepresentation().getCartesianCoords());
    nlocal.setDistributionFunction((DistributionFunction) dgn.getRepresentation().getConstitutiveVariables().get(Degeneration.ALPHA_NUM_INTEGRATION));
    IVector nonLocalValues = nlocal.getSpatialAverageVector();
    
    IVector currentNonLocalValues = nonLocalValues;
    if (previousDegenerations.get(0).getRepresentation().getCm() instanceof LinearElasticConstModel) {
    nlocal.setValues(currentValues);
    currentNonLocalValues = nlocal.getSpatialAverageVector();
    }
    
//    if (previousDegenerations.get(0).getRepresentation().getCm() instanceof LinearElasticConstModel) {
//      double sDamage = (Double) previousDegenerations.get(0).getRepresentation().getConstitutiveVariables("SDAMAGE");
//      nonLocalValues.setElement(1, sDamage);
//      double eqvStrain = (Double) previousDegenerations.get(0).getRepresentation().getConstitutiveVariables("EQUIVALENT_STRAIN");
//      nonLocalValues.setElement(0, eqvStrain);
//      double kappa = (Double) previousDegenerations.get(0).getRepresentation().getConstitutiveVariables("KAPPA");
//      nonLocalValues.setElement(3, kappa);
//      double tdamage = (Double) previousDegenerations.get(0).getRepresentation().getConstitutiveVariables("TDAMAGE");
//      nonLocalValues.setElement(2, tdamage);
//    }
   
    dgn.getRepresentation().getPreviousVariables().put(SlfoCmSoDamageDeBorstFilter.EQUIVALENT_STRAIN, nonLocalValues.getElement(0));
    dgn.getRepresentation().getPreviousVariables().put(SlfoCmSoDamageDeBorstFilter.SDAMAGE, nonLocalValues.getElement(1));
    dgn.getRepresentation().getPreviousVariables().put(SlfoCmSoDamageDeBorstFilter.TDAMAGE, nonLocalValues.getElement(2));
    dgn.getRepresentation().getPreviousVariables().put(SlfoCmSoDamageDeBorstFilter.KAPPA, nonLocalValues.getElement(3));
    dgn.getRepresentation().getPreviousVariables().put(SlfoCmSoDamageDeBorstFilter.LOADING_FUNCTION, nonLocalValues.getElement(4));
    if (previousDegenerations.get(0).getRepresentation().getCm() instanceof LinearElasticConstModel) {
    dgn.getRepresentation().getConstitutiveVariables().put(SlfoCmSoDamageDeBorstFilter.SDAMAGE, currentNonLocalValues.getElement(1));
    dgn.getRepresentation().getConstitutiveVariables().put(SlfoCmSoDamageDeBorstFilter.EQUIVALENT_STRAIN, currentNonLocalValues.getElement(0));
    dgn.getRepresentation().getConstitutiveVariables().put(SlfoCmSoDamageDeBorstFilter.KAPPA, currentNonLocalValues.getElement(3));
    dgn.getRepresentation().getConstitutiveVariables().put(SlfoCmSoDamageDeBorstFilter.TDAMAGE, currentNonLocalValues.getElement(2));
    dgn.getRepresentation().getPreviousVariables().put(SlfoCmSoDamageDeBorstFilter.LOADING_FUNCTION, currentNonLocalValues.getElement(4));
    }
    

  }


}