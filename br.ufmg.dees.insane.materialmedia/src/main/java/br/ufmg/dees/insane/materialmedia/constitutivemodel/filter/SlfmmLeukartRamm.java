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
import br.ufmg.dees.insane.materialmedia.equivalentstrain.VdSplitEqvStrain;
import br.ufmg.dees.insane.materialmedia.material.LeukartRammMaterial;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.Damageable;
import br.ufmg.dees.insane.materialmedia.materialpoint.MicroplaneMaterialPoint;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents Microplane Constitutive Model from Leukart and Ramm.<br>
 * See articles:
 * 
 * <p>LEUKART, M and RAMM, E. An Alternative Split within the Microplane Material Model. In: V World Congress on
 * Computational Mechanics - WCCM, p. 01-16, 2002.<br>
 * 
 * <p>LEUKART, M and RAMM, E. A Comparison of Damage Models Formulated on Different Material Scales. In: Computational
 * Materials Science, p. 749-762, 2003.
 * 
 * <p>LEUKART, M and RAMM, E. Identification and Interpretation of Microplane Material Laws. In: Journal of Engineering
 * Mechanics - ASCE, p. 295-305, 2006.
 * @author Anderson Renato Vobornik Wolenski, Samuel Penna, Roque Pitangueira
 * @since 19/07/2012
 * @version 15/09/2013, last modified September 2013.
 */
public class SlfmmLeukartRamm extends VdSplitToMicroplaneModelFilter implements Serializable {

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
  public SlfmmLeukartRamm() {
  }

  @Override
  public void updateConstitutivesVariables(IVector splitStrain, ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    // Computing the Equivalent Strain.
    VdSplitEqvStrain eqvStrain = (VdSplitEqvStrain) this.getEquivalentStrain();
    double equivalentStrain = eqvStrain.getEquivalentStrain(splitStrain, mat, cv);
    cv.put(SlfmmLeukartRamm.EQUIVALENT_STRAIN, equivalentStrain);

    // Computing the derivatives of Equivalent Strain.
    double derEqvStrainEv = eqvStrain.getDerEqvStrainEv(splitStrain, mat, cv);
    cv.put(SlfmmLeukartRamm.DER_EQUIV_STRAIN_EV, derEqvStrainEv);
    Tensor derEqvStrainEd = eqvStrain.getDerEqvStrainEd(splitStrain, mat, cv);
    cv.put(SlfmmLeukartRamm.DER_EQUIV_STRAIN_ED, derEqvStrainEd);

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
    double integrity = 1.0 - ((Double) cv.get(SlfmmLeukartRamm.SDAMAGE));

    AnalysisModel anl = (AnalysisModel) cv.get(UnifiedMicroplaneDegeneration.ANALYSIS_MODEL);
    double e = mat.getMaterialValues(Material.ELASTICITY);
    double v = mat.getMaterialValues(Material.POISSON);
    double kMic = 0.0;
    double kMac = anl.getLamesFirstParameter(e, v);
    double gMic = anl.getLamesSecondParameter(e, v);
    if (anl instanceof PlaneStress) {
      kMic = (kMac * (1 + 2 * v)) / v;
    } else {
      kMic = (kMac * (1 + v)) / v;
    }
    Tensor sigmaV = new Tensor(0);
    sigmaV = eV.scale(integrity * kMic);
    Tensor sigmaD = new Tensor(1);
    sigmaD = eD.scale(integrity * 2.0 * gMic);
    IVector splitStress = new IVector(4);
    splitStress.setElement(0, sigmaV.getValue());
    splitStress.setElement(1, sigmaD.getValue(1));
    splitStress.setElement(2, sigmaD.getValue(2));
    splitStress.setElement(3, sigmaD.getValue(3));
    cv.put(SlfmmLeukartRamm.STRESS, splitStress);
  }

  /**
   * It method computes the unload law.
   * @param e The Strain Vector.
   * @param cpm The Continuous Point Model.
   * @param mat The Material.
   * @param cv The Constitutive Variables.
   * @param previous The Constitutive Variables.
   */
  protected void unLoadLaw(IVector e, ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    double equivStrainCv = (Double) cv.get(SlfmmLeukartRamm.EQUIVALENT_STRAIN);
    double kMicCv = (Double) cv.get(SlfmmLeukartRamm.KMIC);

    double sDamageCv = (Double) cv.get(SlfmmLeukartRamm.SDAMAGE);
    double tDamageCv = (Double) cv.get(SlfmmLeukartRamm.TDAMAGE);
    double k0 = ((LeukartRammMaterial) mat).getDamageLaw().getKappa0();

    if (Math.abs(equivStrainCv - kMicCv) > this.zero) {
      kMicCv = equivStrainCv;
    }
    if (kMicCv < k0) {
      kMicCv = k0;
    }
    cv.put(SlfmmLeukartRamm.KMIC, kMicCv);

    double fiMic = equivStrainCv - kMicCv;
    if (Math.abs(fiMic) < this.zero) {
      fiMic = 0.0;
    }
    double kMicPrevious = (Double) previous.get(SlfmmLeukartRamm.KMIC);
    double fiMicPoint = fiMic - (Double) previous.get(SlfmmLeukartRamm.LOADING_FUNCTION);
    double kMicPoint = kMicCv - kMicPrevious;

    if (fiMic <= this.zero && kMicPoint == 0.0 && fiMicPoint >= 0.0 && kMicCv == k0) {
      // Elastic behavior
      sDamageCv = ((Damageable) mat).getDamage(equivStrainCv);
      tDamageCv = ((Damageable) mat).getInelasticModulus(equivStrainCv);
    } else if (fiMic == 0.0 && kMicPoint >= 0.0 && fiMicPoint == 0.0 || fiMic == 0.0 && kMicPoint >= 0.0 && fiMicPoint > 0.0) {
      // Loading with damage
      sDamageCv = ((Damageable) mat).getDamage(equivStrainCv);
      tDamageCv = ((Damageable) mat).getInelasticModulus(equivStrainCv);
    } else if (fiMic <= 0.0 && kMicPoint == 0.0 && fiMicPoint < 0.0) {
      // Unloading
      sDamageCv = (Double) previous.get(SlfmmLeukartRamm.SDAMAGE);
      tDamageCv = (Double) previous.get(SlfmmLeukartRamm.TDAMAGE);
    } else if (fiMic <= this.zero && kMicPoint == 0.0 && fiMicPoint > 0.0 && kMicCv != k0) {
      // Reloading
      sDamageCv = (Double) previous.get(SlfmmLeukartRamm.SDAMAGE);
      tDamageCv = (Double) previous.get(SlfmmLeukartRamm.TDAMAGE);
    }
    cv.put(SlfmmLeukartRamm.LOADING_FUNCTION, fiMic);
    cv.put(SlfmmLeukartRamm.SDAMAGE, sDamageCv);
    cv.put(SlfmmLeukartRamm.TDAMAGE, tDamageCv);
  }

  @Override
  public Tensor getInelasticPotential(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
    AnalysisModel anl = (AnalysisModel) cv.get(UnifiedMicroplaneDegeneration.ANALYSIS_MODEL);
    double e = mat.getMaterialValues(Material.ELASTICITY);
    double v = mat.getMaterialValues(Material.POISSON);
    double kMic = 0.0;
    double kMac = anl.getLamesFirstParameter(e, v);
    if (anl instanceof PlaneStress) {
      kMic = (kMac * (1 + 2 * v)) / v;
    } else {
      kMic = (kMac * (1 + v)) / v;
    }
    // Parcel Volumetric
    Tensor vol = ((MicroplanePointLeukart) cpm).getVolInternalVariableOperator();
    double eVol = ((IVector) cv.get(SlfmmLeukartRamm.STRAINS)).getElement(0);
    Tensor aux0 = vol.scale2(eVol * kMic);
    // Parcel Deviatoric
    Tensor devT = ((MicroplanePointLeukart) cpm).getDevInternalVariableOperator((IVector) cv.get(MicroplaneMaterialPoint.NORMAL));
    Tensor eDev = new Tensor(1);
    eDev.setValue(1, ((IVector) cv.get(SlfmmLeukartRamm.STRAINS)).getElement(1));
    eDev.setValue(2, ((IVector) cv.get(SlfmmLeukartRamm.STRAINS)).getElement(2));
    eDev.setValue(3, ((IVector) cv.get(SlfmmLeukartRamm.STRAINS)).getElement(3));
    double gMic = anl.getLamesSecondParameter(e, v);
    Tensor aux1 = (devT.pijdotp(eDev)).scale2(2.0 * gMic);
    // Product between Parcels Volumetric and Deviatoric
    Tensor m = aux0.ijaddij(aux1);
    m.scale2(-1.0);
    return m;
  }

  @Override
  public Tensor getLoadingFunctionPotential(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
    // Parcel Volumetric
    Tensor vol = ((MicroplanePointLeukart) cpm).getVolInternalVariableOperator();
    double derEqvStrainEv = (Double) cv.get(SlfmmLeukartRamm.DER_EQUIV_STRAIN_EV);
    Tensor aux0 = vol.scale2(derEqvStrainEv);
    // Parcel Deviatoric
    Tensor dev = ((MicroplanePointLeukart) cpm).getDevInternalVariableOperator((IVector) cv.get(MicroplaneMaterialPoint.NORMAL));
    Tensor derEqvStrainEd = new Tensor(1);
    derEqvStrainEd = (Tensor) cv.get(SlfmmLeukartRamm.DER_EQUIV_STRAIN_ED);
    Tensor aux1 = derEqvStrainEd.pdotpkl(dev);
    // Product between Parcels Volumetric and Deviatoric
    Tensor n = aux0.ijaddij(aux1);
    return n;
  }

  @Override
  public Tensor getHardeningSofteningPotential(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(0);
    double tDamage = (Double) cv.get(SlfmmLeukartRamm.TDAMAGE);
    double sDamage = (Double) cv.get(SlfmmLeukartRamm.SDAMAGE);
    if (Math.abs(sDamage) < this.zero) {
      h.setZero();
    } else {
      double dkdfiMic = (1.0 / tDamage);
      h.setValue(dkdfiMic);
    }
    return h;
  }

  @Override
  public Tensor getSecantTensor(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
    AnalysisModel anl = (AnalysisModel) cv.get(UnifiedMicroplaneDegeneration.ANALYSIS_MODEL);
    double e = mat.getMaterialValues(Material.ELASTICITY);
    double v = mat.getMaterialValues(Material.POISSON);
    double kMic = 0.0;
    double kMac = anl.getLamesFirstParameter(e, v);
    double gMic = anl.getLamesSecondParameter(e, v);
    if (anl instanceof PlaneStress) {
      kMic = (kMac * (1 + 2 * v)) / v;
    } else {
      kMic = (kMac * (1 + v)) / v;
    }
    // Parcel Volumetric
    Tensor productVol = ((MicroplanePointLeukart) cpm).getVolFourthOrderInternalVariableOperator();
    Tensor aux0 = productVol.scale2(kMic);
    // Parcel Deviatoric
    Tensor dev = ((MicroplanePointLeukart) cpm).getDevInternalVariableOperator((IVector) cv.get(MicroplaneMaterialPoint.NORMAL));
    Tensor aux1 = (dev.pijdotpkl(dev)).scale2(2.0 * gMic);
    // Product between Parcels Volumetric and Deviatoric
    Tensor aux2 = aux0.ijkladdijkl(aux1);
    double integrity = 1.0 - ((Double) cv.get(SlfmmLeukartRamm.SDAMAGE));
    Tensor secantTensor = aux2.scale2(integrity);
    return secantTensor;
  }

  @Override
  public Tensor getElasticTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    double e = mat.getMaterialValues(Material.ELASTICITY);
    double v = mat.getMaterialValues(Material.POISSON);
    double kMic = 0.0;
    double kMac = am.getLamesFirstParameter(e, v);
    double gMic = am.getLamesSecondParameter(e, v);
    if (am instanceof PlaneStress) {
      kMic = (kMac * (1 + 2 * v)) / v;
    } else {
      kMic = (kMac * (1 + v)) / v;
    }
    // Parcel Volumetric
    Tensor iVol = new Tensor(4);
    Tensor aux0 = iVol.volumetricIdentity().scale2(kMic);
    // Parcel Deviatoric
    Tensor iDev = new Tensor(4);
    Tensor aux1 = iDev.deviatoricIdentity().scale2(2.0 * gMic);
    // Sum between Parcels Volumetric and Deviatoric
    Tensor elasticTensor = aux0.ijkladdijkl(aux1);
    return elasticTensor;
  }

  /**
   * Returns the label of this Constitutive Model.
   * @return Returns the label of this Constitutive Model.
   */
  public String getLabel() {
    return "SLFMMLeukartRamm";
  }

  @Override
  public int getNumberOfVariables() {
    return 14;
  }

  @Override
  public int getNumberOfPreviousVariables() {
    return 5;
  }

  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, ContinuousPointModel cpm, Material mat) {
    previous.put(SlfmmLeukartRamm.EQUIVALENT_STRAIN, new Double(0.0));
    previous.put(SlfmmLeukartRamm.SDAMAGE, new Double(0.0));
    previous.put(SlfmmLeukartRamm.TDAMAGE, new Double(0.0));
    double kappa0 = ((LeukartRammMaterial) mat).getDamageLaw().getKappa0();
    previous.put(SlfmmLeukartRamm.LOADING_FUNCTION, new Double(0.0));
    previous.put(SlfmmLeukartRamm.KMIC, kappa0);
    cv.put(SlfmmLeukartRamm.KMIC, kappa0);
    cv.put(SlfmmLeukartRamm.EQUIVALENT_STRAIN, new Double(0.0));
    cv.put(SlfmmLeukartRamm.SDAMAGE, new Double(0.0));
    cv.put(SlfmmLeukartRamm.TDAMAGE, new Double(0.0));
    cv.put(SlfmmLeukartRamm.LOADING_FUNCTION, new Double(0.0));
    cv.put(SlfmmLeukartRamm.STRESS, new IVector(4));
    cv.put(SlfmmLeukartRamm.STRAINS, new IVector(4));
    cv.put(SlfmmLeukartRamm.DER_EQUIV_STRAIN_EV, new Double(0.0));
    cv.put(SlfmmLeukartRamm.DER_EQUIV_STRAIN_ED, new Tensor(1));
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SlfmmLeukartRamm.EQUIVALENT_STRAIN, cv.get(SlfmmLeukartRamm.EQUIVALENT_STRAIN));
    previous.put(SlfmmLeukartRamm.KMIC, cv.get(SlfmmLeukartRamm.KMIC));
    previous.put(SlfmmLeukartRamm.SDAMAGE, cv.get(SlfmmLeukartRamm.SDAMAGE));
    previous.put(SlfmmLeukartRamm.TDAMAGE, cv.get(SlfmmLeukartRamm.TDAMAGE));
    previous.put(SlfmmLeukartRamm.LOADING_FUNCTION, cv.get(SlfmmLeukartRamm.LOADING_FUNCTION));
  }

}