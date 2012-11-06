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
package br.ufmg.dees.insane.materialMedia.constitutiveModel.filter;

import java.io.Serializable;
import java.util.HashMap;

import br.ufmg.dees.insane.continuousPointModel.ContinuousPointModel;
import br.ufmg.dees.insane.continuousPointModel.MicroplanePointLeukart;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.equivalentStrain.VDSplitEqvStrain;
import br.ufmg.dees.insane.materialMedia.material.LeukartRammMaterial;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.damageLaw.Damagable;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * This class represents Microplane Constitutive Model from Leukart and Ramm.
 * 
 * See articles:
 * LEUKART, M and RAMM, E. An Alternative Split within the Microplane Material Model.
 * In: V World Congress on Computational Mechanics - WCCM, p. 01-16, 2002.
 * 
 * LEUKART, M and RAMM, E. A Comparison of Damage Models Formulated on Different Material Scales. 
 * In: Computational Materials Science, p. 749-762, 2003.
 * 
 * LEUKART, M and RAMM, E. Identification and Interpretation of Microplane Material Laws.
 * In: Journal of Engineering Mechanics - ASCE, p. 295-305, 2006.
 * 
 * @author Anderson Renato Vobornik Wolenski, Samuel Penna, Roque Pitangueira
 * @since 19/07/2012
 * @version 06/11/2012, last modified November 2012
 */
public class SLFMMLeukartRamm extends VDSplitToMicroplaneModelFilter implements Serializable {

	private static final long serialVersionUID = 1L;

	/** The Equivalent Strain of a microplane. */
	public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";

	/** The Derived of Equivalent Strain in relation the Volumetric Deformation. */
	public static final String DER_EQUIV_STRAIN_EV = "DER_EQUIV_STRAIN_EV";

	/** The Derived of Equivalent Strain in relation the Deviatoric Deformation. */
	public static final String DER_EQUIV_STRAIN_ED = "DER_EQUIV_STRAIN_ED";

	/** The secant material properties. */
	public static final String SDAMAGE = "SDAMAGE";

	/** The tangent material properties. */
	public static final String TDAMAGE = "TDAMAGE";

	/** Parameter that represents the damage threshold. */
	public static final String KMIC = "KMIC";

	/** The tangent material properties. */
	public static final String LOADING_FUNCTION = "LOADING_FUNCTION";

//	/** The value of used zero to verify the loading.*/
//	private final double zero = 1.0e-10;
	
	/**
	 * Constructs one null SLFMMLeukartRamm constitutive model.
	 */
	public SLFMMLeukartRamm() {
	}

	/** {@inheritDoc} */
	@Override
	public void updateConstitutivesVariables(IVector eMac, ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		// V-D Split of the Strain Tensor
		Tensor strainTensor = new Tensor(2);
		strainTensor.setTensor(cpm.getActiveInternalVariablesTensor(eMac));
		Tensor eV = new Tensor(0);
		eV = this.getVolumetricStrain(strainTensor, cpm);
		Tensor eD = new Tensor(1);
		eD = this.getDeviatoricStrain(strainTensor, cpm, cv);
		Tensor splitStrainTensor = new Tensor(2);
		splitStrainTensor.setValue(1, 1, eV.getValue());
		splitStrainTensor.setValue(2, 2, eD.getValue(1));
		splitStrainTensor.setValue(1, 2, eD.getValue(2) / 2.0);
		splitStrainTensor.setValue(2, 1, eD.getValue(2) / 2.0);
		splitStrainTensor.setValue(3, 3, eD.getValue(3));
		
		// V-D Split of the Strain Vector
		IVector mpIntVar = new IVector(4);
		mpIntVar.setElement(0, splitStrainTensor.getValue(1, 1));
		mpIntVar.setElement(1, splitStrainTensor.getValue(2, 2));
		mpIntVar.setElement(2, splitStrainTensor.getValue(1, 2) + splitStrainTensor.getValue(2, 1));
		mpIntVar.setElement(3, splitStrainTensor.getValue(3, 3));
		cv.put(SLFMMLeukartRamm.STRAINS, mpIntVar);

		// Computing the Equivalent Strain.
		VDSplitEqvStrain eqvStrain = (VDSplitEqvStrain) this.getEquivalentStrain();
		double equivalentStrain = eqvStrain.getEquivalentStrain(splitStrainTensor, mat);
		cv.put(SLFMMLeukartRamm.EQUIVALENT_STRAIN, equivalentStrain);

		// Computing the derivatives of Equivalent Strain.
		double derEqvStrainEv = eqvStrain.getDerEqvStrainEv(splitStrainTensor, mat);
		cv.put(SLFMMLeukartRamm.DER_EQUIV_STRAIN_EV, derEqvStrainEv);
		Tensor derEqvStrainEd = eqvStrain.getDerEqvStrainEd(splitStrainTensor, mat);
		cv.put(SLFMMLeukartRamm.DER_EQUIV_STRAIN_ED, derEqvStrainEd);

		// Computing the historical variable.
		double preMaxStrain = (Double) previous.get(SLFMMLeukartRamm.KMIC);
		double curEQVS = equivalentStrain;
		if (curEQVS > preMaxStrain) {
			cv.put(SLFMMLeukartRamm.KMIC, curEQVS);
		} else {
			cv.put(SLFMMLeukartRamm.KMIC, preMaxStrain);
		}
		// Computing the Evolution Damage Function.
		this.unLoadLaw(eMac, cpm, mat, cv, previous);
		
		// V-D Split of the Stress Tensor
		double sDamage = (Double) cv.get(SLFMMLeukartRamm.SDAMAGE);
		double kMIC = ((LeukartRammMaterial) mat).getEvo();
		double gMIC = ((LeukartRammMaterial) mat).getEdo();
		Tensor sigmaV = new Tensor(0);
		sigmaV = eV.scale((1.0 - sDamage) * kMIC);
		Tensor sigmaD = new Tensor(1);
		sigmaD = eD.scale((1.0 - sDamage) * gMIC);
		Tensor splitStressTensor = new Tensor(2);
		splitStressTensor.setValue(1, 1, sigmaV.getValue());
		splitStressTensor.setValue(1, 2, sigmaD.getValue(2) / 2.0);
		splitStressTensor.setValue(2, 2, sigmaD.getValue(1));
		splitStressTensor.setValue(2, 1, sigmaD.getValue(2) / 2.0);
		splitStressTensor.setValue(3, 3, sigmaD.getValue(3));
		cv.put(SLFMMLeukartRamm.STRESS_TENSOR, splitStressTensor);
	}

	/** {@inheritDoc} */
	@Override
	public Tensor getInelasticPotential(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
		Tensor vol = ((MicroplanePointLeukart) cpm).getVolInternalVariableOperator();
		double sVol = 0.0;
		sVol = ((Tensor) cv.get(SLFMMLeukartRamm.STRESS_TENSOR)).getValue(1, 1);
		Tensor aux0 = (vol.scale(sVol));
		Tensor devT = ((MicroplanePointLeukart) cpm).getDevInternalVariableOperator((IVector) cv.get(SLFMMLeukartRamm.NORMAL));
		Tensor sDev = new Tensor(1);
		sDev.setValue(1, ((Tensor) cv.get(SLFMMLeukartRamm.STRESS_TENSOR)).getValue(2, 2));
		sDev.setValue(2, ((Tensor) cv.get(SLFMMLeukartRamm.STRESS_TENSOR)).getValue(1, 2) + ((Tensor) cv.get(SLFMMLeukartRamm.STRESS_TENSOR)).getValue(2, 1));
		sDev.setValue(3, ((Tensor) cv.get(SLFMMLeukartRamm.STRESS_TENSOR)).getValue(3, 3));
		Tensor aux1 = devT.pijDOTp(sDev);
		Tensor aux2 = (aux0.add2(aux1)).scale(1.0 / (1.0 - ((Double) cv.get(SLFMMLeukartRamm.SDAMAGE))));
		aux2.scale(-1.0);
		return aux2;
	}

	/** {@inheritDoc} */
	@Override
	public Tensor getLoadingFunctionPotential(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
		Tensor n = new Tensor(2);
		Tensor vol = ((MicroplanePointLeukart) cpm).getVolInternalVariableOperator();
		Tensor dev = ((MicroplanePointLeukart) cpm).getDevInternalVariableOperator((IVector) cv.get(SLFMMLeukartRamm.NORMAL));
		double derEqvStrainEv = (Double) cv.get(SLFMMLeukartRamm.DER_EQUIV_STRAIN_EV);
		Tensor derEqvStrainEd = new Tensor(1);
		derEqvStrainEd = (Tensor) cv.get(SLFMMLeukartRamm.DER_EQUIV_STRAIN_ED);
		n = vol.scale(derEqvStrainEv).add2(derEqvStrainEd.pDOTpkl(dev));
		return n;
	}

	/** {@inheritDoc} */
	@Override
	public Tensor getHardeningSofteningPotential(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
		Tensor h = new Tensor(0);
		double tDamage = (Double) cv.get(SLFMMLeukartRamm.TDAMAGE);
		if (tDamage == 0.0) {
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
		Tensor secantTensor = new Tensor(4);
		Tensor productVol = ((MicroplanePointLeukart) cpm).getVolFourthOrderInternalVariableOperator();
		Tensor aux1 = productVol.scale(((LeukartRammMaterial) mat).getEvo());
		Tensor dev = ((MicroplanePointLeukart) cpm).getDevInternalVariableOperator((IVector) cv.get(SLFMMLeukartRamm.NORMAL));
		Tensor aux2 = (dev.pijDOTpkl(dev)).scale(((LeukartRammMaterial) mat).getEdo());
		secantTensor = (aux1.add2(aux2)).scale(1.0 - ((Double) cv.get(SLFMMLeukartRamm.SDAMAGE)));
		return secantTensor;
	}

	/** {@inheritDoc} */
	@Override
	public Tensor getElasticTensor(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
		double e0 = mat.getMaterialValues(Material.ELASTICITY);
		double v = mat.getMaterialValues(Material.POISSON);
		double lambda = (v * e0) / ((1.0 + v) * (1.0 - 2.0 * v));
		double g = e0 / (2.0 * (1.0 + v));
		Tensor elasticOperator = new Tensor(4);
		Tensor delta = new Tensor(2);
		delta.setValue(1, 1, 1.0);
		delta.setValue(2, 2, 1.0);
		delta.setValue(3, 3, 1.0);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				for (int k = 1; k <= 3; k++) {
					for (int l = 1; l <= 3; l++) {
						double aux = lambda * delta.getValue(i, j) * delta.getValue(k, l) + g * (delta.getValue(i, k) * delta.getValue(j, l) + delta.getValue(i, l) * delta.getValue(j, k));
						elasticOperator.setValue(i, j, k, l, aux);
					}
				}
			}
		}
		return elasticOperator;
	}
	
	/**
	 * Returns the label of this Constitutive Model.
	 * 
	 * @return Returns the label of this Constitutive Model.
	 */
	public String getLabel() {
		return "SLFMMLeukartRamm";
	}

	/**
	 * Its method computes the unload law.
	 * 
	 * @param e Strain Vector.
	 * @param cpm ContinuousPointModel.
	 * @param mat Material.
	 * @param cv Constitutive Variables.
	 * @param previous Constitutive Variables.
	 */
	protected void unLoadLaw(IVector e, ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
//		double cvEquivalentStrain = (Double) cv.get(SLFMMLeukartRamm.EQUIVALENT_STRAIN);
//		double cvSDAMAGE = (Double) cv.get(SLFMMLeukartRamm.SDAMAGE);
//		double cvTDAMAGE = (Double) cv.get(SLFMMLeukartRamm.TDAMAGE);
//		double previousSDAMAGE = (Double) previous.get(SLFMMLeukartRamm.SDAMAGE);
//
//		double kappa0 = ((LeukartRammMaterial) mat).getDamageLaw().getKappa0();
//		double cvKmic = (Double) cv.get(SLFMMLeukartRamm.KMIC);
//		double previusKmic = (Double) previous.get(SLFMMLeukartRamm.KMIC);
//
//		double f = cvEquivalentStrain - cvKmic;
//		double deltaKmic = cvKmic - previusKmic;
//		double fp = f - ((Double) previous.get(SLFMMLeukartRamm.LOADING_FUNCTION));
//
//		if (f <= 0.0 & deltaKmic == 0.0 & fp >= 0.0 & cvKmic == kappa0) {
//			// Elastic behavior
//			cvSDAMAGE = 0.0;
//			cvTDAMAGE = 0.0;
//		} else if (f == 0.0 & deltaKmic >= 0.0 & fp == 0.0 || f == 0.0 & deltaKmic >= 0.0 & fp > 0.0) {
//			// Loading with damage
//			cvSDAMAGE = ((Damagable) mat).getSecantDamage(cvEquivalentStrain);
//			cvTDAMAGE = ((Damagable) mat).getTangentDamage(cvEquivalentStrain);
//		} else if (f <= 0.0 & deltaKmic == 0.0 & fp < 0.0) {
//			// Unloading
//			cvSDAMAGE = previousSDAMAGE;
//			cvTDAMAGE = 0.0;
//		} else if (f <= 0.0 & deltaKmic == 0.0 & fp > 0.0 & cvKmic != kappa0) {
//			// Reloading
//			cvSDAMAGE = previousSDAMAGE;
//			cvTDAMAGE = 0.0;
//		} else {
////			System.out.println("Tilt");
//			cvSDAMAGE = ((Damagable) mat).getSecantDamage(cvEquivalentStrain);
//			cvTDAMAGE = ((Damagable) mat).getTangentDamage(cvEquivalentStrain);
//		}
//		cv.put(SLFMMLeukartRamm.LOADING_FUNCTION, f);
//		cv.put(SLFMMLeukartRamm.SDAMAGE, cvSDAMAGE);
//		cv.put(SLFMMLeukartRamm.TDAMAGE, cvTDAMAGE);
//		double[] dv = new double[1];
//		dv[0] = cvSDAMAGE;
//		IVector damage = new IVector(dv);
//		cv.put(Degeneration.DAMAGE_VALUES, damage);
		
//		double deltaKmic = ((Double) cv.get(SLFMMLeukartRamm.KMIC) - (Double) previous.get(SLFMMLeukartRamm.KMIC));
//		double cvEquivStrain = (Double) cv.get(SLFMMLeukartRamm.EQUIVALENT_STRAIN);
//		double kappa0 = ((LeukartRammMaterial) mat).getDamageLaw().getKappa0();
//		if (cvEquivStrain < kappa0) {
//			cv.put(SLFMMLeukartRamm.SDAMAGE, (Double) 0.0);
//		} else if (deltaKmic > 0.0) {
//			cv.put(SLFMMLeukartRamm.SDAMAGE, ((Damagable) mat).getSecantDamage(cvEquivStrain));
//		} else if (Math.abs(deltaKmic) <= (Double) this.zero) {
//			cv.put(SLFMMLeukartRamm.SDAMAGE, previous.get(SLFMMLeukartRamm.SDAMAGE));
//		}
//		double[] dv = new double[1];
//		dv[0] = (Double) cv.get(SLFMMLeukartRamm.SDAMAGE);
//		IVector damage = new IVector(dv);
//		cv.put(Degeneration.DAMAGE_VALUES, damage);
		
		double eqvs = (Double) cv.get(SLFMMLeukartRamm.EQUIVALENT_STRAIN);
		double cW1 = ((Damagable) mat).getSecantDamage(eqvs);
		double cDW1 = ((Damagable) mat).getTangentDamage(eqvs);
		cv.put(SLFMMLeukartRamm.SDAMAGE, cW1);
		cv.put(SLFMMLeukartRamm.TDAMAGE, cDW1);
		double[] dv = new double[1];
		dv[0] = cW1;
		IVector damage = new IVector(dv);
		cv.put(Degeneration.DAMAGE_VALUES, damage);
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfVariables() {
		return 19;
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfPreviousVariables() {
		return 7;
	}

	/** {@inheritDoc} */
	@Override
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, ContinuousPointModel cpm, Material mat) {
		previous.put(SLFMMLeukartRamm.EQUIVALENT_STRAIN, new Double(0.0));
		previous.put(SLFMMLeukartRamm.SDAMAGE, new Double(0.0));
		previous.put(SLFMMLeukartRamm.TDAMAGE, new Double(0.0));
		previous.put(SLFMMLeukartRamm.LOADING_FUNCTION, new Double(0.0));
		previous.put(SLFMMLeukartRamm.STRESS_TENSOR, new Tensor(2));
		previous.put(SLFMMLeukartRamm.STRAINS, new IVector(4));
		double k0 = ((LeukartRammMaterial) mat).getDamageLaw().getKappa0();
		previous.put(SLFMMLeukartRamm.KMIC, k0);
		cv.put(SLFMMLeukartRamm.NORMAL, new IVector(3));
		cv.put(SLFMMLeukartRamm.EQUIVALENT_STRAIN, new Double(0.0));
		cv.put(SLFMMLeukartRamm.KMIC, k0);
		cv.put(SLFMMLeukartRamm.SDAMAGE, new Double(0.0));
		cv.put(SLFMMLeukartRamm.TDAMAGE, new Double(0.0));
		cv.put(SLFMMLeukartRamm.LOADING_FUNCTION, new Double(0.0));
		cv.put(SLFMMLeukartRamm.STRESS_TENSOR, new Tensor(2));
		cv.put(SLFMMLeukartRamm.STRAINS, new IVector(4));
		cv.put(SLFMMLeukartRamm.DER_EQUIV_STRAIN_EV, new Double(0.0));
		cv.put(SLFMMLeukartRamm.DER_EQUIV_STRAIN_ED, new Tensor(1));
		cv.put(Degeneration.IVAR, new IVector(cpm.getNumberOfInternalVariables()));
		cv.put(Degeneration.DIVAR, new IVector(cpm.getNumberOfDualInternalVariables()));
		cv.put(Degeneration.DAMAGE_VALUES, new IVector(1));
	}

	/** {@inheritDoc} */
	@Override
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(SLFMMLeukartRamm.EQUIVALENT_STRAIN, cv.get(SLFMMLeukartRamm.EQUIVALENT_STRAIN));
		previous.put(SLFMMLeukartRamm.KMIC, cv.get(SLFMMLeukartRamm.KMIC));
		previous.put(SLFMMLeukartRamm.SDAMAGE, cv.get(SLFMMLeukartRamm.SDAMAGE));
		previous.put(SLFMMLeukartRamm.TDAMAGE, cv.get(SLFMMLeukartRamm.TDAMAGE));
		previous.put(SLFMMLeukartRamm.LOADING_FUNCTION, cv.get(SLFMMLeukartRamm.LOADING_FUNCTION));
		previous.put(SLFMMLeukartRamm.STRESS_TENSOR, cv.get(SLFMMLeukartRamm.STRESS_TENSOR));
		previous.put(SLFMMLeukartRamm.STRAINS, cv.get(SLFMMLeukartRamm.STRAINS));
	}
}