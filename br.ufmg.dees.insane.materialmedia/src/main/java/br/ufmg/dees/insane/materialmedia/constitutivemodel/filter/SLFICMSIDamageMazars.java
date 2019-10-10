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
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.Damageable;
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
 * This class represents a standard isotropic damage proposed by de Borst using
 * Mazars equivalent strain.
 * 
 * See article: A unified framework for concrete damage and fractuire models
 * including size effects by Rene de Borst and Miguel A. Gutierrez, in
 * International Journal of Fracture, vol 95, pp 261-277, 1999.
 * 
 * @author Samuel Silva Penna
 * @since 25/05/2010
 */
public class SLFICMSIDamageMazars extends IsotropicConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String STRAIN_EIGENVALUES = "STRAIN_EIGENVALUES";

  public static final String STRAINS = "STRAINS";

  public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";

  public static final String STRAIN_TENSOR = "STRAIN_TENSOR";

  /** Constructs this Constitutive Model. */
  public SLFICMSIDamageMazars() {

  }

  @Override
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    Tensor strains = new Tensor(((Tensor) cv.get(SLFICMSIDamageMazars.STRAIN_TENSOR)));
    Tensor m = new Tensor(elasticTensor.ijklDOTkl(strains));
    m.scale(-1.0);
    return m;
  }

  @Override
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor strainEigenvalues = this
        .getPositiveStrainsEigenvalues((Tensor) cv.get(SLFICMSIDamageMazars.STRAIN_EIGENVALUES));
    double eqvs = (Double) cv.get(SLFICMSIDamageMazars.EQUIVALENT_STRAIN);
    Tensor n;
    if (eqvs > 0) {
      n = new Tensor(strainEigenvalues.scale(1.0 / eqvs));
    } else {
      n = new Tensor(2);
    }
    return n;
  }

  @Override
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(0);
    double dwdk = ((Double) cv.get(SLFICMSIDamageMazars.TDAMAGE));
    h.setElement(0, 0, dwdk);
    return h;
  }

  /**
   * @param strainTensor strain
   * @return eqv strain
   */
  protected double getEquivalentStrain(Tensor strainTensor) {
    double es = 0.0;
    for (int i = 0; i < strainTensor.getTensor().getNumCol(); i++) {
      double aux = strainTensor.getTensor().getElement(i, i);
      if (aux > 0) {
        aux = Math.pow(strainTensor.getTensor().getElement(i, i), 2);
      } else {
        aux = 0.0;
      }
      es += aux;
    }
    es = Math.sqrt(es);
    return es;
  }

  /**
   * @param strainEigenvalues ev
   * @return tensor
   */
  private Tensor getPositiveStrainsEigenvalues(Tensor strainEigenvalues) {
    Tensor aux = new Tensor(2);
    for (int i = 0; i < aux.getTensor().getNumRow(); i++) {
      for (int j = 0; j < aux.getTensor().getNumCol(); j++) {
        double v = strainEigenvalues.getElement(i, j);
        if (v > 0) {
          aux.setElement(i, j, v);
        } else {
          aux.setElement(i, j, 0.0);
        }
      }
    }
    return aux;
  }

  /**
   * @throws Exception
   */
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) throws Exception {
    Tensor strainTensor = new Tensor(2);
    strainTensor.setTensor(am.getActiveInternalVariablesTensor(e));
    cv.put(SLFICMSIDamageMazars.STRAIN_TENSOR, strainTensor);

    Tensor strainEigenvalues = new Tensor(2);
    IEigenvalueDecomposition r3 = new IEigenvalueDecomposition(am.getActiveInternalVariablesTensor(e));
    IMatrix values = r3.getD();
    strainEigenvalues.setTensor(values);
    cv.put(SLFICMSIDamageMazars.STRAIN_EIGENVALUES, strainEigenvalues);

    double eqvs = this.getEquivalentStrain(strainEigenvalues);
    cv.put(SLFICMSIDamageMazars.EQUIVALENT_STRAIN, eqvs);

    // Computing the historical variable.
    double preMaxStrain = (Double) previous.get(SLFICMSIDamageMazars.KAPPA);
    if (preMaxStrain <= eqvs) {
      cv.put(SLFICMSIDamageMazars.KAPPA, eqvs);
    } else {
      cv.put(SLFICMSIDamageMazars.KAPPA, preMaxStrain);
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
    double curEQVStrain = (Double) cv.get(SLFICMSIDamageMazars.EQUIVALENT_STRAIN);
    double curSDAMAGE = (Double) cv.get(SLFICMSIDamageMazars.SDAMAGE);
    double curTDAMAGE = (Double) cv.get(SLFICMSIDamageMazars.TDAMAGE);
    double prevSDAMAGE = (Double) previous.get(SLFICMSIDamageMazars.SDAMAGE);

    double k0 = mat.getDamageLaw().getKappa0();
    double kcur = (Double) cv.get(SLFICMSIDamageMazars.KAPPA);
    double kprev = (Double) previous.get(SLFICMSIDamageMazars.KAPPA);

    double f = curEQVStrain - kcur;
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(SLFICMSIDamageMazars.LOADING_FUNCTION));

    if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
      // Elastic behavior
      curSDAMAGE = ((Damageable) mat).getDamage(curEQVStrain);
      curTDAMAGE = ((Damageable) mat).getInelasticModulus(curEQVStrain);
    } else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
      // Loading with damage
      curSDAMAGE = ((Damageable) mat).getDamage(curEQVStrain);
      curTDAMAGE = ((Damageable) mat).getInelasticModulus(curEQVStrain);
    } else if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
      // Unloading
      curSDAMAGE = prevSDAMAGE;
      curTDAMAGE = 0.0;
    } else if (f <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
      // Reloading
      curSDAMAGE = prevSDAMAGE;
      curTDAMAGE = 0.0;
    } else {
      System.out.println("Loading/Unloading default case: SLFICMSIDamageMazars");
      curSDAMAGE = ((Damageable) mat).getDamage(curEQVStrain);
      curTDAMAGE = ((Damageable) mat).getInelasticModulus(curEQVStrain);
    }

    cv.put(SLFICMSIDamageMazars.LOADING_FUNCTION, f);
    cv.put(SLFICMSIDamageMazars.SDAMAGE, curSDAMAGE);
    cv.put(SLFICMSIDamageMazars.TDAMAGE, curTDAMAGE);

    double[] consVar = new double[2];
    consVar[0] = curEQVStrain;
    consVar[1] = curSDAMAGE;
    IVector aux = new IVector(consVar);
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, aux);
  }

  @Override
  public int getNumberOfPreviousVariables() {
    return 5;
  }

  @Override
  public int getNumberOfVariables() {
    return 10;
  }

  /**
   * Returns the constitutive variables labels.
   * 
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
    previous.put(SLFICMSIDamageMazars.EQUIVALENT_STRAIN, new Double(0.0));
    previous.put(SLFICMSIDamageMazars.SDAMAGE, new Double(0.0));
    previous.put(SLFICMSIDamageMazars.TDAMAGE, new Double(0.0));

    previous.put(SLFICMSIDamageMazars.LOADING_FUNCTION, new Double(0.0));
    double k0 = mat.getDamageLaw().getKappa0();
    previous.put(SLFICMSIDamageMazars.KAPPA, k0);

    cv.put(SLFICMSIDamageMazars.EQUIVALENT_STRAIN, new Double(0.0));
    cv.put(SLFICMSIDamageMazars.SDAMAGE, new Double(0.0));
    cv.put(SLFICMSIDamageMazars.TDAMAGE, new Double(0.0));
    Tensor strcv = new Tensor(2);
    cv.put(SLFICMSIDamageMazars.STRAIN_TENSOR, strcv);
    Tensor evC = new Tensor(2);
    cv.put(SLFICMSIDamageMazars.STRAIN_EIGENVALUES, evC);

    cv.put(SLFICMSIDamageMazars.LOADING_FUNCTION, new Double(0.0));
    cv.put(SLFICMSIDamageMazars.KAPPA, k0);

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SLFICMSIDamageMazars.EQUIVALENT_STRAIN, cv.get(SLFICMSIDamageMazars.EQUIVALENT_STRAIN));
    previous.put(SLFICMSIDamageMazars.SDAMAGE, cv.get(SLFICMSIDamageMazars.SDAMAGE));
    previous.put(SLFICMSIDamageMazars.TDAMAGE, cv.get(SLFICMSIDamageMazars.TDAMAGE));
    previous.put(SLFICMSIDamageMazars.LOADING_FUNCTION, cv.get(SLFICMSIDamageMazars.LOADING_FUNCTION));
    previous.put(SLFICMSIDamageMazars.KAPPA, cv.get(SLFICMSIDamageMazars.KAPPA));
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.UnifiedConstitutiveModelFilter#getDegenerationAverageValues(br.ufmg.dees.insane.materialmedia.degeneration.Degeneration, java.util.ArrayList)
   */
  public void getDegenerationAverageValues(Degeneration dgn, ArrayList<Degeneration> previousDegenerations) {
    ArrayList<IPoint3d> points = new ArrayList<IPoint3d>();
    ArrayList<Object> values = new ArrayList<Object>();
    ArrayList<Object> weights = new ArrayList<Object>();
    
    for (int i = 0; i<previousDegenerations.size(); i++) {
      Degeneration dg = previousDegenerations.get(i);
      points.add(i, dg.getRepresentation().getCartesianCoords());
      double eqvStrain = (Double) dg.getRepresentation().getPreviousVariables(SLFICMMazars.EQUIVALENT_STRAIN);
      double sdamage = (Double) dg.getRepresentation().getPreviousVariables(SLFICMMazars.SDAMAGE);
      double tdamage = (Double) dg.getRepresentation().getPreviousVariables(SLFICMMazars.TDAMAGE);
      double kappa = (Double) dg.getRepresentation().getPreviousVariables(SLFICMMazars.KAPPA);
      double loadingFunction = (Double) dg.getRepresentation().getPreviousVariables(SLFICMMazars.LOADING_FUNCTION);

      double[] vec = new double[5];
      vec[0] = eqvStrain;
      vec[1] = sdamage;
      vec[2] = tdamage;
      vec[3] = kappa;
      vec[4] = loadingFunction;
     
      IVector localValues = new IVector(vec);
      values.add(i, localValues);

      double w = (Double) dg.getRepresentation().getConstitutiveVariables(Degeneration.W);
      double j = (Double) dg.getRepresentation().getConstitutiveVariables(Degeneration.J);
      weights.add(i, w * j);
    }
    SpatialAverage nlocal = new SpatialAverage();
    nlocal.setPoints(points);
    nlocal.setValues(values);
    nlocal.setWeight(weights);
    nlocal.setOrigin((IPoint3d) dgn.getRepresentation().getCartesianCoords());
    nlocal.setDistributionFunction((DistributionFunction) dgn.getRepresentation().getConstitutiveVariables().get(Degeneration.ALPHA));
    IVector nonLocalValues = nlocal.getSpatialAverageVector();
    
    dgn.getRepresentation().getPreviousVariables().put(SLFICMMazars.EQUIVALENT_STRAIN, nonLocalValues.getElement(0));
    dgn.getRepresentation().getPreviousVariables().put(SLFICMMazars.SDAMAGE, nonLocalValues.getElement(1));
    dgn.getRepresentation().getPreviousVariables().put(SLFICMMazars.TDAMAGE, nonLocalValues.getElement(2));
    dgn.getRepresentation().getPreviousVariables().put(SLFICMMazars.KAPPA, nonLocalValues.getElement(3));
    dgn.getRepresentation().getPreviousVariables().put(SLFICMMazars.LOADING_FUNCTION, nonLocalValues.getElement(4));
    dgn.getRepresentation().getConstitutiveVariables().put(SLFICMMazars.SDAMAGE, nonLocalValues.getElement(1));
    
  }
}
