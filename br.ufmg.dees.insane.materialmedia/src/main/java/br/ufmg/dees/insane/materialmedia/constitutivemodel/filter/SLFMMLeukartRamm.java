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
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.continuouspointmodel.ContinuousPointModel;
import br.ufmg.dees.insane.continuouspointmodel.MicroplanePointLeukart;
import br.ufmg.dees.insane.materialmedia.degeneration.UnifiedMicroplaneDegeneration;
import br.ufmg.dees.insane.materialmedia.equivalentstrain.VDSplitEqvStrain;
import br.ufmg.dees.insane.materialmedia.material.LeukartRammMaterial;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.Damageable;
import br.ufmg.dees.insane.materialmedia.materialpoint.MicroplaneMaterialPoint;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents Microplane Constitutive Model from Leukart and Ramm.
 * 
 * See articles: LEUKART, M and RAMM, E. An Alternative Split within the
 * Microplane Material Model. In: V World Congress on Computational Mechanics -
 * WCCM, p. 01-16, 2002.
 * 
 * LEUKART, M and RAMM, E. A Comparison of Damage Models Formulated on Different
 * Material Scales. In: Computational Materials Science, p. 749-762, 2003.
 * 
 * LEUKART, M and RAMM, E. Identification and Interpretation of Microplane
 * Material Laws. In: Journal of Engineering Mechanics - ASCE, p. 295-305, 2006.
 * 
 * @author Anderson Renato Vobornik Wolenski, Samuel Penna, Roque Pitangueira
 * @since 19/07/2012
 * @version 15/09/2013, last modified September 2013.
 */
public class SLFMMLeukartRamm extends VDSplitToMicroplaneModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  /** The Equivalent Strain of a microplane. */
  public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";

  /**
   * The Derived of Equivalent Strain in relation the Volumetric Deformation.
   */
  public static final String DER_EQUIV_STRAIN_EV = "DER_EQUIV_STRAIN_EV";

  /**
   * The Derived of Equivalent Strain in relation the Deviatoric Deformation.
   */
  public static final String DER_EQUIV_STRAIN_ED = "DER_EQUIV_STRAIN_ED";

  /** Parameter that represents the historical variable damage. */
  public static final String KMIC = "KMIC";

  /** The Loading Function used to unLoad Law. */
  public static final String LOADING_FUNCTION = "LOADING_FUNCTION";

  /** The value of used zero to verify the loading. */
  private final double zero = 1.0e-10;

  /**
   * Constructs one null SLFMMLeukartRamm constitutive model.
   */
  public SLFMMLeukartRamm() {
  }

  /** {@inheritDoc} */
  @Override
  public void updateConstitutivesVariables(IVector splitStrain, ContinuousPointModel cpm, Material mat,
      HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    // Computing the Equivalent Strain.
    VDSplitEqvStrain eqvStrain = (VDSplitEqvStrain) this.getEquivalentStrain();
    double equivalentStrain = eqvStrain.getEquivalentStrain(splitStrain, mat, cv);
    cv.put(SLFMMLeukartRamm.EQUIVALENT_STRAIN, equivalentStrain);

    // Computing the derivatives of Equivalent Strain.
    double derEqvStrainEv = eqvStrain.getDerEqvStrainEv(splitStrain, mat, cv);
    cv.put(SLFMMLeukartRamm.DER_EQUIV_STRAIN_EV, derEqvStrainEv);
    Tensor derEqvStrainEd = eqvStrain.getDerEqvStrainEd(splitStrain, mat, cv);
    cv.put(SLFMMLeukartRamm.DER_EQUIV_STRAIN_ED, derEqvStrainEd);

    // Computing the Evolution Damage Function.
    this.unLoadLaw(null, cpm, mat, cv, previous);

    // V-D Split of the Strain Tensor
    Tensor eV = new Tensor(0);
    eV.setValue(splitStrain.getElement(0));
    Tensor eD = new Tensor(1);
    eD.setValue(splitStrain.getElement(1));
    eD.setValue(splitStrain.getElement(2));
    eD.setValue(splitStrain.getElement(3));
    // V-D Split of the Stress Tensor
    double integrity = 1.0 - ((Double) cv.get(SLFMMLeukartRamm.SDAMAGE));

    AnalysisModel anl = (AnalysisModel) cv.get(UnifiedMicroplaneDegeneration.ANALYSIS_MODEL);
    double e = mat.getMaterialValues(Material.ELASTICITY);
    double v = mat.getMaterialValues(Material.POISSON);
    double kMIC = 0.0;
    double kMAC = anl.getLamesFirstParameter(e, v);
    double gMIC = anl.getLamesSecondParameter(e, v);
    if (anl instanceof PlaneStress) {
      kMIC = (kMAC * (1 + 2 * v)) / v;
    } else {
      kMIC = (kMAC * (1 + v)) / v;
    }
    Tensor sigmaV = new Tensor(0);
    sigmaV = eV.scale(integrity * kMIC);
    Tensor sigmaD = new Tensor(1);
    sigmaD = eD.scale(integrity * 2.0 * gMIC);
    IVector splitStress = new IVector(4);
    splitStress.setElement(0, sigmaV.getValue());
    splitStress.setElement(1, sigmaD.getValue(1));
    splitStress.setElement(2, sigmaD.getValue(2));
    splitStress.setElement(3, sigmaD.getValue(3));
    cv.put(SLFMMLeukartRamm.STRESS, splitStress);
  }

  /**
   * It method computes the unload law.
   * 
   * @param e The Strain Vector.
   * @param cpm The Continuous Point Model.
   * @param mat The Material.
   * @param cv The Constitutive Variables.
   * @param previous The Constitutive Variables.
   */
  protected void unLoadLaw(IVector e, ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    double equivStrainCv = (Double) cv.get(SLFMMLeukartRamm.EQUIVALENT_STRAIN);
    double kMICcv = (Double) cv.get(SLFMMLeukartRamm.KMIC);
    double kMICprevius = (Double) previous.get(SLFMMLeukartRamm.KMIC);

    double sDAMAGEcv = (Double) cv.get(SLFMMLeukartRamm.SDAMAGE);
    double tDAMAGEcv = (Double) cv.get(SLFMMLeukartRamm.TDAMAGE);
    double k0 = ((LeukartRammMaterial) mat).getDamageLaw().getKappa0();

    if (Math.abs(equivStrainCv - kMICcv) > this.zero) {
      kMICcv = equivStrainCv;
    }
    if (kMICcv < k0) {
      kMICcv = k0;
    }
    cv.put(SLFMMLeukartRamm.KMIC, kMICcv);

    double fiMIC = equivStrainCv - kMICcv;
    if (Math.abs(fiMIC) < this.zero) {
      fiMIC = 0.0;
    }
    double fiMICPoint = fiMIC - (Double) previous.get(SLFMMLeukartRamm.LOADING_FUNCTION);
    double kMICPoint = kMICcv - kMICprevius;

    if (fiMIC <= this.zero && kMICPoint == 0.0 && fiMICPoint >= 0.0 && kMICcv == k0) {
      // Elastic behavior
      sDAMAGEcv = ((Damageable) mat).getDamage(equivStrainCv);
      tDAMAGEcv = ((Damageable) mat).getInelasticModulus(equivStrainCv);
    } else if (fiMIC == 0.0 && kMICPoint >= 0.0 && fiMICPoint == 0.0
        || fiMIC == 0.0 && kMICPoint >= 0.0 && fiMICPoint > 0.0) {
      // Loading with damage
      sDAMAGEcv = ((Damageable) mat).getDamage(equivStrainCv);
      tDAMAGEcv = ((Damageable) mat).getInelasticModulus(equivStrainCv);
    } else if (fiMIC <= 0.0 && kMICPoint == 0.0 && fiMICPoint < 0.0) {
      // Unloading
      sDAMAGEcv = (Double) previous.get(SLFMMLeukartRamm.SDAMAGE);
      tDAMAGEcv = (Double) previous.get(SLFMMLeukartRamm.TDAMAGE);
    } else if (fiMIC <= this.zero && kMICPoint == 0.0 && fiMICPoint > 0.0 && kMICcv != k0) {
      // Reloading
      sDAMAGEcv = (Double) previous.get(SLFMMLeukartRamm.SDAMAGE);
      tDAMAGEcv = (Double) previous.get(SLFMMLeukartRamm.TDAMAGE);
    }
    cv.put(SLFMMLeukartRamm.LOADING_FUNCTION, fiMIC);
    cv.put(SLFMMLeukartRamm.SDAMAGE, sDAMAGEcv);
    cv.put(SLFMMLeukartRamm.TDAMAGE, tDAMAGEcv);
  }

  /** {@inheritDoc} */
  @Override
  public Tensor getInelasticPotential(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
    AnalysisModel anl = (AnalysisModel) cv.get(UnifiedMicroplaneDegeneration.ANALYSIS_MODEL);
    double e = mat.getMaterialValues(Material.ELASTICITY);
    double v = mat.getMaterialValues(Material.POISSON);
    double kMIC = 0.0;
    double kMAC = anl.getLamesFirstParameter(e, v);
    double gMIC = anl.getLamesSecondParameter(e, v);
    if (anl instanceof PlaneStress) {
      kMIC = (kMAC * (1 + 2 * v)) / v;
    } else {
      kMIC = (kMAC * (1 + v)) / v;
    }
    // Parcel Volumetric
    Tensor vol = ((MicroplanePointLeukart) cpm).getVolInternalVariableOperator();
    double eVol = ((IVector) cv.get(SLFMMLeukartRamm.STRAINS)).getElement(0);
    Tensor aux0 = vol.scale2(eVol * kMIC);
    // Parcel Deviatoric
    Tensor devT = ((MicroplanePointLeukart) cpm)
        .getDevInternalVariableOperator((IVector) cv.get(MicroplaneMaterialPoint.NORMAL));
    Tensor eDev = new Tensor(1);
    eDev.setValue(1, ((IVector) cv.get(SLFMMLeukartRamm.STRAINS)).getElement(1));
    eDev.setValue(2, ((IVector) cv.get(SLFMMLeukartRamm.STRAINS)).getElement(2));
    eDev.setValue(3, ((IVector) cv.get(SLFMMLeukartRamm.STRAINS)).getElement(3));
    Tensor aux1 = (devT.pijDOTp(eDev)).scale2(2.0 * gMIC);
    // Product between Parcels Volumetric and Deviatoric
    Tensor m = aux0.ijADDij(aux1);
    m.scale2(-1.0);
    return m;
  }

  /** {@inheritDoc} */
  @Override
  public Tensor getLoadingFunctionPotential(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
    // Parcel Volumetric
    Tensor vol = ((MicroplanePointLeukart) cpm).getVolInternalVariableOperator();
    double derEqvStrainEv = (Double) cv.get(SLFMMLeukartRamm.DER_EQUIV_STRAIN_EV);
    Tensor aux0 = vol.scale2(derEqvStrainEv);
    // Parcel Deviatoric
    Tensor dev = ((MicroplanePointLeukart) cpm)
        .getDevInternalVariableOperator((IVector) cv.get(MicroplaneMaterialPoint.NORMAL));
    Tensor derEqvStrainEd = new Tensor(1);
    derEqvStrainEd = (Tensor) cv.get(SLFMMLeukartRamm.DER_EQUIV_STRAIN_ED);
    Tensor aux1 = derEqvStrainEd.pDOTpkl(dev);
    // Product between Parcels Volumetric and Deviatoric
    Tensor n = aux0.ijADDij(aux1);
    return n;
  }

  /** {@inheritDoc} */
  @Override
  public Tensor getHardeningSofteningPotential(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(0);
    double tDamage = (Double) cv.get(SLFMMLeukartRamm.TDAMAGE);
    double sDamage = (Double) cv.get(SLFMMLeukartRamm.SDAMAGE);
    if (Math.abs(sDamage) < this.zero) {
      h.setZero();
    } else {
      double dkdfiMIC = (1.0 / tDamage);
      h.setValue(dkdfiMIC);
    }
    return h;
  }

  /** {@inheritDoc} */
  @Override
  public Tensor getSecantTensor(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
    AnalysisModel anl = (AnalysisModel) cv.get(UnifiedMicroplaneDegeneration.ANALYSIS_MODEL);
    double e = mat.getMaterialValues(Material.ELASTICITY);
    double v = mat.getMaterialValues(Material.POISSON);
    double kMIC = 0.0;
    double kMAC = anl.getLamesFirstParameter(e, v);
    double gMIC = anl.getLamesSecondParameter(e, v);
    if (anl instanceof PlaneStress) {
      kMIC = (kMAC * (1 + 2 * v)) / v;
    } else {
      kMIC = (kMAC * (1 + v)) / v;
    }
    // Parcel Volumetric
    Tensor productVol = ((MicroplanePointLeukart) cpm).getVolFourthOrderInternalVariableOperator();
    Tensor aux0 = productVol.scale2(kMIC);
    // Parcel Deviatoric
    Tensor dev = ((MicroplanePointLeukart) cpm)
        .getDevInternalVariableOperator((IVector) cv.get(MicroplaneMaterialPoint.NORMAL));
    Tensor aux1 = (dev.pijDOTpkl(dev)).scale2(2.0 * gMIC);
    // Product between Parcels Volumetric and Deviatoric
    Tensor aux2 = aux0.ijklADDijkl(aux1);
    double integrity = 1.0 - ((Double) cv.get(SLFMMLeukartRamm.SDAMAGE));
    Tensor secantTensor = aux2.scale2(integrity);
    return secantTensor;
  }

  /** {@inheritDoc} */
  @Override
  public Tensor getElasticTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    double e = mat.getMaterialValues(Material.ELASTICITY);
    double v = mat.getMaterialValues(Material.POISSON);
    double kMIC = 0.0;
    double kMAC = am.getLamesFirstParameter(e, v);
    double gMIC = am.getLamesSecondParameter(e, v);
    if (am instanceof PlaneStress) {
      kMIC = (kMAC * (1 + 2 * v)) / v;
    } else {
      kMIC = (kMAC * (1 + v)) / v;
    }
    // Parcel Volumetric
    Tensor iVol = new Tensor(4);
    Tensor aux0 = iVol.volumetricIdentity().scale2(kMIC);
    // Parcel Deviatoric
    Tensor iDev = new Tensor(4);
    Tensor aux1 = iDev.deviatoricIdentity().scale2(2.0 * gMIC);
    // Sum between Parcels Volumetric and Deviatoric
    Tensor elasticTensor = aux0.ijklADDijkl(aux1);
    return elasticTensor;
  }

  /**
   * Returns the label of this Constitutive Model.
   * 
   * @return Returns the label of this Constitutive Model.
   */
  public String getLabel() {
    return "SLFMMLeukartRamm";
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfVariables() {
    return 14;
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfPreviousVariables() {
    return 5;
  }

  /** {@inheritDoc} */
  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, ContinuousPointModel cpm,
      Material mat) {
    previous.put(SLFMMLeukartRamm.EQUIVALENT_STRAIN, new Double(0.0));
    previous.put(SLFMMLeukartRamm.SDAMAGE, new Double(0.0));
    previous.put(SLFMMLeukartRamm.TDAMAGE, new Double(0.0));
    double kappa0 = ((LeukartRammMaterial) mat).getDamageLaw().getKappa0();
    previous.put(SLFMMLeukartRamm.LOADING_FUNCTION, new Double(0.0));
    previous.put(SLFMMLeukartRamm.KMIC, kappa0);
    cv.put(SLFMMLeukartRamm.KMIC, kappa0);
    cv.put(SLFMMLeukartRamm.EQUIVALENT_STRAIN, new Double(0.0));
    cv.put(SLFMMLeukartRamm.SDAMAGE, new Double(0.0));
    cv.put(SLFMMLeukartRamm.TDAMAGE, new Double(0.0));
    cv.put(SLFMMLeukartRamm.LOADING_FUNCTION, new Double(0.0));
    cv.put(SLFMMLeukartRamm.STRESS, new IVector(4));
    cv.put(SLFMMLeukartRamm.STRAINS, new IVector(4));
    cv.put(SLFMMLeukartRamm.DER_EQUIV_STRAIN_EV, new Double(0.0));
    cv.put(SLFMMLeukartRamm.DER_EQUIV_STRAIN_ED, new Tensor(1));
  }

  /** {@inheritDoc} */
  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SLFMMLeukartRamm.EQUIVALENT_STRAIN, cv.get(SLFMMLeukartRamm.EQUIVALENT_STRAIN));
    previous.put(SLFMMLeukartRamm.KMIC, cv.get(SLFMMLeukartRamm.KMIC));
    previous.put(SLFMMLeukartRamm.SDAMAGE, cv.get(SLFMMLeukartRamm.SDAMAGE));
    previous.put(SLFMMLeukartRamm.TDAMAGE, cv.get(SLFMMLeukartRamm.TDAMAGE));
    previous.put(SLFMMLeukartRamm.LOADING_FUNCTION, cv.get(SLFMMLeukartRamm.LOADING_FUNCTION));
  }
}