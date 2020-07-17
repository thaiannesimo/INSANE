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
import br.ufmg.dees.insane.materialmedia.material.MazarsDamage;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.extrapolation.LagrangeanExtrapolation2D;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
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
 * This class represents a isotropic Mazars/Lemaitre constitutive model. '
 * 
 * @author Samuel Silva Penna
 * @since 12/05/2010
 */
public class SLFICMMazars extends IsotropicConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String STRAIN_EIGENVALUES = "STRAIN_EIGENVALUES";

  public static final String STRAIN_EIGENVECTORS = "STRAIN_EIGENVECTORS";

  public static final String STRESS_EIGENVALUES = "STRESS_EIGENVALUES";

  public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";

  public static final String STRAIN_TENSOR = "STRAIN_TENSOR";

  public static final String STRESS_TENSOR = "STRESS_TENSOR";

  public static final String ALPHA_T = "ALPHA_S_T";

  public static final String ALPHA_C = "ALPHA_S_C";

  public static final String D_ALPHA_T = "ALPHA_T_T";

  public static final String D_ALPHA_C = "ALPHA_T_C";

  /** Constructs this Constitutive Model. */
  public SLFICMMazars() {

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
    Tensor strainEigenvalues = (Tensor) cv.get(SLFICMMazars.STRAIN_EIGENVALUES);
    Tensor pEv = this.getPositiveStrainsEigenvalues(strainEigenvalues);
    IMatrix eigenVectors = (IMatrix) cv.get(SLFICMMazars.STRAIN_EIGENVECTORS);
    double eqvs = (Double) cv.get(SLFICMSIDamageMazars.EQUIVALENT_STRAIN);
    Tensor n;
    if (eqvs != 0) {
      double c = 1.0 / eqvs;
      Tensor rot = new Tensor(2);
      IMatrix l = am.getStrainTransformationMatrix(eigenVectors);
      l.transpose();
      IVector eg = l.mul(am.getActiveInternalVariablesVector(pEv.getTensor()));
      rot.setTensor(am.getActiveInternalVariablesTensor(eg));
      n = rot.scale(c);
    } else {
      n = new Tensor(2);
    }
    return n;
  }

  @Override
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(0);
    double dwdk = ((Double) cv.get(SLFICMMazars.TDAMAGE));
    h.setElement(0, 0, dwdk);
    return h;
  }

  /**
   * @param strainTensor strain.
   * @return eqv strain.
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
   * @param strainEigenvalues strain.
   * @return tensor.
   */
  protected Tensor getPositiveStrainsEigenvalues(Tensor strainEigenvalues) {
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

  /**
   * @param stress stress.
   * @param sign 1 or -1.
   * @return tensor
   */
  protected Tensor getDecomposedStress(Tensor stress, int sign) {
    Tensor decomposed = new Tensor(2);
    IMatrix aux = stress.getTensor();
    for (int i = 0; i < aux.getNumRow(); i++) {
      for (int j = 0; j < aux.getNumCol(); j++) {
        if (sign > 0) {
          double v = aux.getElement(i, j);
          if (v > 0) {
            decomposed.setElement(i, j, v);
          } else {
            decomposed.setElement(i, j, 0.0);
          }
        } else {
          double v = aux.getElement(i, j);
          if (v < 0) {
            decomposed.setElement(i, j, v);
          } else {
            decomposed.setElement(i, j, 0.0);
          }
        }
      }
    }
    return decomposed;
  }

  /**
   * @param tStrains tensor
   * @param cStrains tensor
   * @param cv cv
   * @return weight
   */
  protected double getAlphaTension(Tensor tStrains, Tensor cStrains, HashMap<Object, Object> cv) {
    double alphaT = 0.0;
    IVector h = this.getActivationVector(tStrains, cStrains);
    double eqvs = (Double) cv.get(SLFICMMazars.EQUIVALENT_STRAIN);
    if (eqvs != 0) {
      for (int i = 0; i < 3; i++) {
        alphaT += h.getElement(i)
            * (tStrains.getElement(i, i) * (tStrains.getElement(i, i) + cStrains.getElement(i, i)))
            * (1.0 / (eqvs * eqvs));
      }
    }

    return alphaT;
  }

  /**
   * @param tStrains tesnion strains
   * @param cStrains compression strains
   * @param cv cv
   * @return alpha
   */
  protected double getAlphaTensioTangent(Tensor tStrains, Tensor cStrains, HashMap<Object, Object> cv) {
    double alphaT = 0.0;
    IVector h = this.getActivationVector(tStrains, cStrains);
    double eqvs = (Double) cv.get(SLFICMMazars.EQUIVALENT_STRAIN);
    if (eqvs != 0) {
      for (int i = 0; i < 3; i++) {
        alphaT += h.getElement(i)
            * (tStrains.getElement(i, i) * (tStrains.getElement(i, i) + cStrains.getElement(i, i)));
      }
      alphaT = (-2.0 / (eqvs * eqvs)) * alphaT;
    }

    return alphaT;
  }

  /**
   * @param tStrains tensor
   * @param cStrains tensor
   * @param cv cv
   * @return weight
   */
  protected double getAlphaCompression(Tensor tStrains, Tensor cStrains, HashMap<Object, Object> cv) {
    double alphaC = 0.0;
    IVector h = this.getActivationVector(tStrains, cStrains);
    double eqvs = (Double) cv.get(SLFICMMazars.EQUIVALENT_STRAIN);
    if (eqvs != 0) {
      for (int i = 0; i < 3; i++) {
        alphaC += h.getElement(i)
            * (cStrains.getElement(i, i) * (tStrains.getElement(i, i) + cStrains.getElement(i, i)))
            * (1.0 / (eqvs * eqvs));
      }
    }
    return alphaC;
  }

  /**
   * @param tStrains tesnion strains
   * @param cStrains compression strains
   * @param cv cv
   * @return alpha
   */
  protected double getAlphaCompressionTangent(Tensor tStrains, Tensor cStrains, HashMap<Object, Object> cv) {
    Tensor strainEigenvalues = new Tensor((Tensor) cv.get(SLFICMSIDamageMazars.STRAIN_EIGENVALUES));
    for (int i = 0; i < strainEigenvalues.getTensor().getNumCol(); i++) {
      if (strainEigenvalues.getTensor().getElement(i, i) < 0) {
        strainEigenvalues.getTensor().setElement(i, i, 0);
      }
    }

    double alphaTT = 0.0;
    IVector h = this.getActivationVector(tStrains, cStrains);
    double eqvs = (Double) cv.get(SLFICMMazars.EQUIVALENT_STRAIN);
    if (eqvs != 0) {
      for (int i = 0; i < 3; i++) {
        alphaTT += h.getElement(i)
            * (cStrains.getElement(i, i) * (tStrains.getElement(i, i) + cStrains.getElement(i, i)))
            * (1.0 / (eqvs * eqvs));
      }
    }
    alphaTT = -2.0 * alphaTT;
    return alphaTT;
  }

  /**
   * @param tStrains tension strains
   * @param cStrains copmpression strains
   * @return vector.
   */
  protected IVector getActivationVector(Tensor tStrains, Tensor cStrains) {
    IVector h = new IVector(3);
    for (int i = 0; i < 3; i++) {
      double e = tStrains.getElement(i, i) + cStrains.getElement(i, i);
      if (e > 0) {
        h.setElement(i, 1.0);
      } else {
        h.setElement(i, 0.0);
      }
    }
    return h;
  }

  /**
   * @throws Exception
   */
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) throws Exception {
    Tensor strainTensor = new Tensor(2);
    IMatrix acv = am.getInternalVariablesTensor(e, mat.getPs());
    strainTensor.setTensor(acv);
    cv.put(SLFICMMazars.STRAIN_TENSOR, strainTensor);

    Tensor strainEigenvalues = new Tensor(2);
    IEigenvalueDecomposition r3 = new IEigenvalueDecomposition(acv);
    IMatrix values = r3.getD();
    strainEigenvalues.setTensor(values);
    cv.put(SLFICMMazars.STRAIN_EIGENVALUES, strainEigenvalues);

    IMatrix eigenvectors = new IMatrix(3, 3);
    eigenvectors = new IMatrix(r3.getV());
    eigenvectors.transpose();
    cv.put(SLFICMMazars.STRAIN_EIGENVECTORS, eigenvectors);

    double eqvs = this.getEquivalentStrain(strainEigenvalues);
    cv.put(SLFICMMazars.EQUIVALENT_STRAIN, eqvs);

    Tensor elasticTensor = this.getElasticTensor(am, mat, cv);
    Tensor stress = elasticTensor.ijklDOTkl(strainTensor);
    cv.put(SLFICMMazars.STRESS_TENSOR, stress);

    Tensor principalStress = new Tensor(2);
    principalStress = elasticTensor.ijklDOTkl(strainEigenvalues);
    cv.put(SLFICMMazars.STRESS_EIGENVALUES, principalStress);

    Tensor positiveStress = getDecomposedStress(principalStress, 1);
    Tensor negativeStress = getDecomposedStress(principalStress, -1);

    Tensor compliance = new Tensor(am.getComplianceTensor(mat.getPs()));
    Tensor tStrains = compliance.ijklDOTkl(positiveStress);
    Tensor cStrains = compliance.ijklDOTkl(negativeStress);

    double alphaT = this.getAlphaTension(tStrains, cStrains, cv);
    double dAlphaT = this.getAlphaTensioTangent(tStrains, cStrains, cv);
    if (alphaT > 1.0) {
      alphaT = 1.0;
      dAlphaT = 0.0;
    } else if (alphaT < 0) {
      alphaT = 0.0;
      dAlphaT = 0.0;
    }

    double alphaC = 1.0 - alphaT;
    double dAlphaC = -dAlphaT;

    cv.put(SLFICMMazars.ALPHA_T, alphaT);
    cv.put(SLFICMMazars.ALPHA_C, alphaC);
    cv.put(SLFICMMazars.D_ALPHA_T, dAlphaT);
    cv.put(SLFICMMazars.D_ALPHA_C, dAlphaC);

    // Computing the historical variable.
    double preMaxStrain = (Double) previous.get(SLFICMMazars.KAPPA);
    if (preMaxStrain <= eqvs) {
      cv.put(SLFICMMazars.KAPPA, eqvs);
    } else {
      cv.put(SLFICMMazars.KAPPA, preMaxStrain);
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
    double curEQVStrain = (Double) cv.get(SLFICMMazars.EQUIVALENT_STRAIN);
    double curSDAMAGE = (Double) cv.get(SLFICMMazars.SDAMAGE);
    double curTDAMAGE = (Double) cv.get(SLFICMMazars.TDAMAGE);
    double prevSDAMAGE = (Double) previous.get(SLFICMMazars.SDAMAGE);

    double dST = 0.0;
    double dSC = 0.0;
    double dTT = 0.0;
    double dTC = 0.0;
    double alphaTS = (Double) cv.get(SLFICMMazars.ALPHA_T);
    double alphaCS = (Double) cv.get(SLFICMMazars.ALPHA_C);

    double aT = mat.getMaterialValues(MazarsDamage.ALPHA_T);
    double aC = mat.getMaterialValues(MazarsDamage.ALPHA_C);
    double bT = mat.getMaterialValues(MazarsDamage.BETHA_T);
    double bC = mat.getMaterialValues(MazarsDamage.BETHA_C);
    double koT = mat.getMaterialValues(MazarsDamage.KAPPA_0);
    double koC = koT;

    double k0 = ((MazarsDamage) mat).getMaterialValues(MazarsDamage.KAPPA_0);
    double kcur = (Double) cv.get(SLFICMMazars.KAPPA);
    double kprev = (Double) previous.get(SLFICMMazars.KAPPA);

    double f = curEQVStrain - kcur;
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(SLFICMMazars.LOADING_FUNCTION));

    if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
      // Elastic behavior
      curSDAMAGE = 0.0;
      curTDAMAGE = 0.0;
    } else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
      // Loading with damage
      dST = ((MazarsDamage) mat).getDamageS(curEQVStrain, aT, bT, koT);
      dSC = ((MazarsDamage) mat).getDamageS(curEQVStrain, aC, bC, koC);
      dTT = ((MazarsDamage) mat).getDamageT(curEQVStrain, aT, bT, koT);
      dTC = ((MazarsDamage) mat).getDamageT(curEQVStrain, aC, bC, koC);
      curSDAMAGE = alphaTS * dST + alphaCS * dSC;
      curTDAMAGE = alphaTS * dTT + alphaCS * dTC; // (ver Alvares,1993
                                                  // pag.52-diss. mestrado USP
                                                  // Sao Carlos)
    } else if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
      // Unloading
      curSDAMAGE = prevSDAMAGE;
      curTDAMAGE = prevSDAMAGE;
    } else if (f <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
      // Reloading
      curSDAMAGE = prevSDAMAGE;
      curTDAMAGE = prevSDAMAGE;
    } else {
      dST = ((MazarsDamage) mat).getDamageS(curEQVStrain, aT, bT, koT);
      dSC = ((MazarsDamage) mat).getDamageS(curEQVStrain, aC, bC, koC);
      dTT = ((MazarsDamage) mat).getDamageT(curEQVStrain, aT, bT, koT);
      dTC = ((MazarsDamage) mat).getDamageT(curEQVStrain, aC, bC, koC);
      curSDAMAGE = alphaTS * dST + alphaCS * dSC;
      curTDAMAGE = alphaTS * dTT + alphaCS * dTC; // (ver Alvares,1993
                                                  // pag.52-diss. mestrado USP
                                                  // Sao Carlos)
    }

    cv.put(SLFICMMazars.LOADING_FUNCTION, f);
    cv.put(SLFICMMazars.SDAMAGE, curSDAMAGE);
    cv.put(SLFICMMazars.TDAMAGE, curTDAMAGE);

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
    return 17;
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
    previous.put(SLFICMMazars.EQUIVALENT_STRAIN, new Double(0.0));
    previous.put(SLFICMMazars.SDAMAGE, new Double(0.0));
    previous.put(SLFICMMazars.TDAMAGE, new Double(0.0));

    previous.put(SLFICMMazars.LOADING_FUNCTION, new Double(0.0));
    double k0 = ((MazarsDamage) mat).getMaterialValues(MazarsDamage.KAPPA_0);
    previous.put(SLFICMMazars.KAPPA, k0);

    cv.put(SLFICMMazars.EQUIVALENT_STRAIN, new Double(0.0));
    cv.put(SLFICMMazars.SDAMAGE, new Double(0.0));
    cv.put(SLFICMMazars.TDAMAGE, new Double(0.0));
    Tensor strcv = new Tensor(2);
    cv.put(SLFICMMazars.STRAIN_TENSOR, strcv);
    cv.put(SLFICMMazars.STRESS_TENSOR, strcv);
    cv.put(SLFICMMazars.STRAIN_EIGENVALUES, strcv);
    cv.put(SLFICMMazars.STRESS_EIGENVALUES, strcv);
    cv.put(SLFICMMazars.STRAIN_EIGENVECTORS, new IMatrix(3, 3));

    cv.put(SLFICMMazars.ALPHA_T, 0.0);
    cv.put(SLFICMMazars.ALPHA_C, 0.0);
    cv.put(SLFICMMazars.D_ALPHA_T, 0.0);
    cv.put(SLFICMMazars.D_ALPHA_C, 0.0);

    cv.put(SLFICMMazars.LOADING_FUNCTION, new Double(0.0));
    cv.put(SLFICMMazars.KAPPA, k0);

    cv.put(Degeneration.IVAR, new IVector(am.getInternalVariablesLabels().length));
    cv.put(Degeneration.DIVAR, new IVector(am.getDualInternalVariablesLabels().length));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SLFICMMazars.EQUIVALENT_STRAIN, cv.get(SLFICMMazars.EQUIVALENT_STRAIN));
    previous.put(SLFICMMazars.SDAMAGE, cv.get(SLFICMMazars.SDAMAGE));
    previous.put(SLFICMMazars.TDAMAGE, cv.get(SLFICMMazars.TDAMAGE));
    previous.put(SLFICMMazars.LOADING_FUNCTION, cv.get(SLFICMMazars.LOADING_FUNCTION));
    previous.put(SLFICMMazars.KAPPA, cv.get(SLFICMMazars.KAPPA));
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
      //double sdamageCurrent = (Double) dg.getRepresentation().getConstitutiveVariables(SLFICMMazars.SDAMAGE);
      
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
    
    //Degeneration teste = previousDegenerations.get(0);
    //dgn.getRepresentation().getConstitutiveVariables().put(SLFICMMazars.EQUIVALENT_STRAIN, teste.getRepresentation().getConstitutiveVariables(SLFICMMazars.EQUIVALENT_STRAIN));
    //dgn.getRepresentation().getConstitutiveVariables().put(SLFICMMazars.SDAMAGE, teste.getRepresentation().getConstitutiveVariables(SLFICMMazars.SDAMAGE));
    //dgn.getRepresentation().getConstitutiveVariables().put(SLFICMMazars.TDAMAGE, teste.getRepresentation().getConstitutiveVariables(SLFICMMazars.TDAMAGE));
    //dgn.getRepresentation().getConstitutiveVariables().put(SLFICMMazars.KAPPA, teste.getRepresentation().getConstitutiveVariables(SLFICMMazars.KAPPA));
    //dgn.getRepresentation().getConstitutiveVariables().put(SLFICMMazars.LOADING_FUNCTION, teste.getRepresentation().getConstitutiveVariables(SLFICMMazars.LOADING_FUNCTION));
    
    //dgn.getRepresentation().getPreviousVariables().put(SLFICMMazars.EQUIVALENT_STRAIN, teste.getRepresentation().getConstitutiveVariables(SLFICMMazars.EQUIVALENT_STRAIN));
    //dgn.getRepresentation().getPreviousVariables().put(SLFICMMazars.SDAMAGE, teste.getRepresentation().getConstitutiveVariables(SLFICMMazars.SDAMAGE));
    //dgn.getRepresentation().getPreviousVariables().put(SLFICMMazars.TDAMAGE, teste.getRepresentation().getConstitutiveVariables(SLFICMMazars.TDAMAGE));
    //dgn.getRepresentation().getPreviousVariables().put(SLFICMMazars.KAPPA, teste.getRepresentation().getConstitutiveVariables(SLFICMMazars.KAPPA));
    //dgn.getRepresentation().getPreviousVariables().put(SLFICMMazars.LOADING_FUNCTION, teste.getRepresentation().getConstitutiveVariables(SLFICMMazars.LOADING_FUNCTION));
 
  }
  
  public void extrapolate(Degeneration currentDgn, ArrayList<Degeneration> previousDegenerations) {
    ArrayList<INaturalCoords> dgnNatCoords = new ArrayList<INaturalCoords>();
    ArrayList<Double> valuesEqvStrain = new ArrayList<Double>();
    ArrayList<Double> valuesSdamage = new ArrayList<Double>();
    ArrayList<Double> valuesTdamage = new ArrayList<Double>();
    ArrayList<Double> valuesKappa = new ArrayList<Double>();
    ArrayList<Double> valuesLoadingFunction = new ArrayList<Double>();
    
    for (int i = 0; i<previousDegenerations.size(); i++) {
      Degeneration dgn = previousDegenerations.get(i);
      dgnNatCoords.add(dgn.getRepresentation().getNaturalcoords());
      double eqvStrain = (Double) dgn.getRepresentation().getConstitutiveVariables(SLFICMMazars.EQUIVALENT_STRAIN);
      double sdamage = (Double) dgn.getRepresentation().getConstitutiveVariables(SLFICMMazars.SDAMAGE);
      double tdamage = (Double) dgn.getRepresentation().getConstitutiveVariables(SLFICMMazars.TDAMAGE);
      double kappa = (Double) dgn.getRepresentation().getConstitutiveVariables(SLFICMMazars.KAPPA);
      double loadingFunction = (Double) dgn.getRepresentation().getConstitutiveVariables(SLFICMMazars.LOADING_FUNCTION);
      
      valuesEqvStrain.add(eqvStrain);
      valuesSdamage.add(sdamage);
      valuesTdamage.add(tdamage);
      valuesKappa.add(kappa);
      valuesLoadingFunction.add(loadingFunction);
    }
    
    LagrangeanExtrapolation2D extraEqvStrain = new LagrangeanExtrapolation2D(dgnNatCoords, valuesEqvStrain);
    LagrangeanExtrapolation2D extraSdamage = new LagrangeanExtrapolation2D(dgnNatCoords, valuesSdamage);
    LagrangeanExtrapolation2D extraTdamage = new LagrangeanExtrapolation2D(dgnNatCoords, valuesTdamage);
    LagrangeanExtrapolation2D extraKappa = new LagrangeanExtrapolation2D(dgnNatCoords, valuesKappa);
    LagrangeanExtrapolation2D extraLoadingFunction = new LagrangeanExtrapolation2D(dgnNatCoords, valuesLoadingFunction);
    
    IPoint3d currentDgnNatCoords = new IPoint3d(currentDgn.getRepresentation().getNaturalcoords().getCsi1(), currentDgn.getRepresentation().getNaturalcoords().getCsi2());
    
    double extrapolatedValueEqvStrain = extraEqvStrain.extrapolateTo(currentDgnNatCoords);
    double extrapolatedValueSdamage = extraSdamage.extrapolateTo(currentDgnNatCoords);
    double extrapolatedValueTdamage = extraTdamage.extrapolateTo(currentDgnNatCoords);
    double extrapolatedValueKappa = extraKappa.extrapolateTo(currentDgnNatCoords);
    double extrapolatedValueLoadingFunction = extraLoadingFunction.extrapolateTo(currentDgnNatCoords);


    currentDgn.getRepresentation().getConstitutiveVariables().put(SLFICMMazars.EQUIVALENT_STRAIN, extrapolatedValueEqvStrain);
    currentDgn.getRepresentation().getConstitutiveVariables().put(SLFICMMazars.SDAMAGE, extrapolatedValueSdamage);
    currentDgn.getRepresentation().getConstitutiveVariables().put(SLFICMMazars.TDAMAGE, extrapolatedValueTdamage);
    currentDgn.getRepresentation().getConstitutiveVariables().put(SLFICMMazars.KAPPA, extrapolatedValueKappa);
    currentDgn.getRepresentation().getConstitutiveVariables().put(SLFICMMazars.LOADING_FUNCTION, extrapolatedValueLoadingFunction);
    
    currentDgn.getRepresentation().getPreviousVariables().put(SLFICMMazars.EQUIVALENT_STRAIN, extrapolatedValueEqvStrain);
    currentDgn.getRepresentation().getPreviousVariables().put(SLFICMMazars.SDAMAGE, extrapolatedValueSdamage);
    currentDgn.getRepresentation().getPreviousVariables().put(SLFICMMazars.TDAMAGE, extrapolatedValueTdamage);
    currentDgn.getRepresentation().getPreviousVariables().put(SLFICMMazars.KAPPA, extrapolatedValueKappa);
    currentDgn.getRepresentation().getPreviousVariables().put(SLFICMMazars.LOADING_FUNCTION, extrapolatedValueLoadingFunction);
    
  }
  
}
