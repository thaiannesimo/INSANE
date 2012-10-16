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
 * LEUKART, M and RAMM, E. Identification and Interpretation of Microplane Material Laws.
 * In: Journal of Engineering Mechanics - ASCE, p. 295-305, 2002.
 * 
 * LEUKART, M and RAMM, E. Identification and Interpretation of Microplane Material Laws.
 * In: Journal of Engineering Mechanics - ASCE, p. 295-305, 2003.
 * 
 * LEUKART, M and RAMM, E. Identification and Interpretation of Microplane Material Laws.
 * In: Journal of Engineering Mechanics - ASCE, p. 295-305, 2006.
 * 
 * @author Anderson Renato Vobornik Wolenski, Samuel Penna, Roque Pitangueira
 * @since 19/07/2012
 * @version 15/10/2012, last modified October 2012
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

	/** Parameter that represents the damage threshold.*/
	public static final String KMIC = "KMIC";

	/** The tangent material properties. */
	public static final String LOADING_FUNCTION = "LOADING_FUNCTION";
	
	/**
	 * Constructs one null SLFMMLeukartRamm constitutive model.
	 */
	public SLFMMLeukartRamm() {
	}

	/** {@inheritDoc} */
	@Override
	public void updateConstitutivesVariables(IVector eMac, ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv,
			HashMap<Object, Object> previous) throws Exception {
		// V-D Split of the Strain Tensor
		Tensor strainTensor = new Tensor(2);
		strainTensor.setTensor(cpm.getActiveInternalVariablesTensor(eMac));
		Tensor eV = new Tensor(0);
		eV = this.getVolumetricStrain(strainTensor, cpm);
		Tensor eD = new Tensor(1);
		eD = this.getDeviatoricStrain(strainTensor, cpm, cv);
		Tensor splitStrainTensor = new Tensor(2);
		splitStrainTensor.setValue(1, 1, eV.getValue() / 3.0);
		splitStrainTensor.setValue(2, 2, eV.getValue() / 3.0);
		splitStrainTensor.setValue(3, 3, eV.getValue() / 3.0);
		splitStrainTensor.setValue(1, 2, eD.getValue(1) / 2.0);
		splitStrainTensor.setValue(2, 1, eD.getValue(1) / 2.0);
		splitStrainTensor.setValue(1, 3, eD.getValue(2) / 2.0);
		splitStrainTensor.setValue(3, 1, eD.getValue(2) / 2.0);
		splitStrainTensor.setValue(2, 3, eD.getValue(3) / 2.0);
		splitStrainTensor.setValue(3, 2, eD.getValue(3) / 2.0);

		// Computing the Equivalent Strain.
		VDSplitEqvStrain eqvStrain = (VDSplitEqvStrain) this.getEquivalentStrain();
		double equivalentStrain = eqvStrain.getEquivalentStrain(splitStrainTensor, mat);
		cv.put(SLFMMLeukartRamm.EQUIVALENT_STRAIN, equivalentStrain);
		
		// Computing the derivatives of Equivalent Strain.
		if (equivalentStrain > (Double) previous.get(SLFMMLeukartRamm.KMIC)) {
			double derEqvStrainEv = eqvStrain.getDerEqvStrainEv(splitStrainTensor, mat);
			cv.put(SLFMMLeukartRamm.DER_EQUIV_STRAIN_EV, derEqvStrainEv);
			Tensor derEqvStrainEd = eqvStrain.getDerEqvStrainEd(splitStrainTensor, mat, cv);
			cv.put(SLFMMLeukartRamm.DER_EQUIV_STRAIN_ED, derEqvStrainEd);
//		} else {
//			cv.put(SLFMMLeukartRamm.DER_EQUIV_STRAIN_EV, previous.get(SLFMMLeukartRamm.DER_EQUIV_STRAIN_EV));
//			cv.put(SLFMMLeukartRamm.DER_EQUIV_STRAIN_ED, previous.get(SLFMMLeukartRamm.DER_EQUIV_STRAIN_ED));			
		}
		
		// Computing the Evolution Damage Function. // OK!!! Realized the check in the method "mountCtTensor"
		double sDamage = ((Damagable) mat).getSecantDamage(equivalentStrain);
		double tDamage = ((Damagable) mat).getTangentDamage(equivalentStrain);
		cv.put(SLFMMLeukartRamm.SDAMAGE, sDamage);
		cv.put(SLFMMLeukartRamm.TDAMAGE, tDamage);

		// V-D Split of the Stress Tensor
		double kMIC = ((LeukartRammMaterial) mat).getEvo();
		double gMIC = ((LeukartRammMaterial) mat).getEdo();
		Tensor sigmaV = new Tensor(0);
		sigmaV = eV.scale(kMIC).scale((1.0 - sDamage));
		Tensor sigmaD = new Tensor(1);
		sigmaD = eD.scale(2.0 * gMIC).scale((1.0 - sDamage));
		Tensor splitStressTensor = new Tensor(2);
		splitStressTensor.setValue(1, 1, sigmaV.getValue() / 3.0);
		splitStressTensor.setValue(2, 2, sigmaV.getValue() / 3.0);
		splitStressTensor.setValue(3, 3, sigmaV.getValue() / 3.0);
		splitStressTensor.setValue(1, 2, sigmaD.getValue(1) / 2.0);
		splitStressTensor.setValue(2, 1, sigmaD.getValue(1) / 2.0);
		splitStressTensor.setValue(1, 3, sigmaD.getValue(2) / 2.0);
		splitStressTensor.setValue(3, 1, sigmaD.getValue(2) / 2.0);
		splitStressTensor.setValue(2, 3, sigmaD.getValue(3) / 2.0);
		splitStressTensor.setValue(3, 2, sigmaD.getValue(3) / 2.0);
		cv.put(SLFMMLeukartRamm.STRESS_TENSOR, splitStressTensor);
		
		// Computing the historical variable.
		double preMaxStrain = (Double) previous.get(SLFMMLeukartRamm.KMIC);
		double curEQVS = equivalentStrain;
		if (equivalentStrain > preMaxStrain) {
			cv.put(SLFMMLeukartRamm.KMIC, curEQVS);
		} else {
			cv.put(SLFMMLeukartRamm.KMIC, preMaxStrain);
		}
		this.unLoadLaw(eMac, cpm, mat, cv, previous);
	}
	
	/** {@inheritDoc} */
	@Override
	public Tensor getInelasticPotential(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
		Tensor vol = ((MicroplanePointLeukart) cpm).getVolInternalVariableOperator();
		Tensor volStress = new Tensor(0);
		volStress.setValue(((Tensor) cv.get(SLFMMLeukartRamm.STRESS_TENSOR)).getValue(1, 1)
				+ ((Tensor) cv.get(SLFMMLeukartRamm.STRESS_TENSOR)).getValue(2, 2) + ((Tensor) cv.get(SLFMMLeukartRamm.STRESS_TENSOR)).getValue(3, 3));
		Tensor aux0 = (vol.scale(volStress.getValue()));
		Tensor devT = ((MicroplanePointLeukart) cpm).getDevInternalVariableOperator((IVector) cv.get(SLFMMLeukartRamm.NORMAL));
		Tensor devStress = new Tensor(1);
		devStress.setValue(1, ((Tensor) cv.get(SLFMMLeukartRamm.STRESS_TENSOR)).getValue(1, 2)
				+ ((Tensor) cv.get(SLFMMLeukartRamm.STRESS_TENSOR)).getValue(2, 1));
		devStress.setValue(2, ((Tensor) cv.get(SLFMMLeukartRamm.STRESS_TENSOR)).getValue(1, 3)
				+ ((Tensor) cv.get(SLFMMLeukartRamm.STRESS_TENSOR)).getValue(3, 1));
		devStress.setValue(3, ((Tensor) cv.get(SLFMMLeukartRamm.STRESS_TENSOR)).getValue(2, 3)
				+ ((Tensor) cv.get(SLFMMLeukartRamm.STRESS_TENSOR)).getValue(3, 2));
		Tensor aux1 = devT.pijDOTp(devStress);
		Tensor aux2 = (aux0.add2(aux1)).scale(1.0 / (1.0 - ((Double) cv.get(SLFMMLeukartRamm.SDAMAGE))));
		aux2.scale(-1.0);
		return aux2;
	}

	/** {@inheritDoc} */
	@Override
	public Tensor getLoadingFunctionPotential(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
		Tensor vol = ((MicroplanePointLeukart) cpm).getVolInternalVariableOperator();
		Tensor dev = ((MicroplanePointLeukart) cpm).getDevInternalVariableOperator((IVector) cv.get(SLFMMLeukartRamm.NORMAL));
		double derEqvStrainEv = ((Double) cv.get(SLFMMLeukartRamm.DER_EQUIV_STRAIN_EV));
		Tensor derEqvStrainEd = new Tensor(1);		
		derEqvStrainEd = (Tensor) cv.get(SLFMMLeukartRamm.DER_EQUIV_STRAIN_ED);		
//		Tensor derEqvStrainEd = new Tensor(1);		
//		derEqvStrainEd.setValue(1, ((Tensor) cv.get(SLFMMLeukartRamm.DER_EQUIV_STRAIN_ED)).getValue(1));
//		derEqvStrainEd.setValue(2, ((Tensor) cv.get(SLFMMLeukartRamm.DER_EQUIV_STRAIN_ED)).getValue(2));
//		derEqvStrainEd.setValue(3, ((Tensor) cv.get(SLFMMLeukartRamm.DER_EQUIV_STRAIN_ED)).getValue(3));
		Tensor aux = vol.scale(derEqvStrainEv).add2(derEqvStrainEd.pDOTpkl(dev));
		return aux;
	}

	/** {@inheritDoc} */
	@Override
	public Tensor getHardeningSofteningPotential(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
		Tensor h = new Tensor(0);
		double dkdfiMIC = (Double) cv.get(SLFMMLeukartRamm.TDAMAGE);
		h.setValue(dkdfiMIC);
		return h;
	}
	
	/** {@inheritDoc} */
	@Override
	public Tensor getSecantTensor(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
		Tensor secantTensor = new Tensor(4);
		Tensor productVol = ((MicroplanePointLeukart) cpm).getVolFourthOrderInternalVariableOperator();
		Tensor aux1 = productVol.scale(((LeukartRammMaterial) mat).getEvo());
		Tensor productDev = ((MicroplanePointLeukart) cpm).getDeviatoricFourthOrderOperator((IVector) cv.get(SLFMMLeukartRamm.NORMAL));
		Tensor aux2 = productDev.scale(((LeukartRammMaterial) mat).getEdo());
		secantTensor = (aux1.add2(aux2)).scale(1.0 - ((Double) cv.get(SLFMMLeukartRamm.SDAMAGE)));
		return secantTensor;
	}
	
	/** {@inheritDoc} */
	@Override
	public Tensor getElasticTensor(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {		
		double e0 = mat.getMaterialValues(Material.ELASTICITY);
		double v = mat.getMaterialValues(Material.POISSON);
		double g0 = e0 / (2.0 * (1.0 + v));
		Tensor elasticTensor = new Tensor(4);
		elasticTensor.setValue(1, 1, e0);
		elasticTensor.setValue(1, 2, v);
		elasticTensor.setValue(1, 3, v);
		elasticTensor.setValue(2, 1, v);
		elasticTensor.setValue(2, 2, e0);
		elasticTensor.setValue(2, 3, v);
		elasticTensor.setValue(3, 1, v);
		elasticTensor.setValue(3, 2, v);
		elasticTensor.setValue(3, 3, e0);
		elasticTensor.setValue(4, 4, g0);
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

	/**
	 * The method computes the unload law.
	 * 
	 * @param e Strain Vector.
	 * @param cpm ContinuousPointModel.
	 * @param mat Material.
	 * @param cv Constitutive Variables.
	 * @param previous Constitutive Variables.
	 */
	protected void unLoadLaw(IVector e, ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		double cvEquivalentStrain = (Double) cv.get(SLFMMLeukartRamm.EQUIVALENT_STRAIN);
		double cvSDAMAGE = (Double) cv.get(SLFMMLeukartRamm.SDAMAGE);
		double cvTDAMAGE = (Double) cv.get(SLFMMLeukartRamm.TDAMAGE);
		double previousSDAMAGE = (Double) previous.get(SLFMMLeukartRamm.SDAMAGE);
		
		double kappa0 = ((LeukartRammMaterial) mat).getDamageLaw().getKappa0();
		double cvKappa = (Double) cv.get(SLFMMLeukartRamm.KMIC);
		double previusKappa = (Double) previous.get(SLFMMLeukartRamm.KMIC);
		
		double f = cvEquivalentStrain - cvKappa;
		double kp = cvKappa - previusKappa;
		double fp = f - ((Double) previous.get(SLFMMLeukartRamm.LOADING_FUNCTION));

		if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && cvKappa == kappa0) {
			// Elastic behavior
			cvSDAMAGE = ((LeukartRammMaterial) mat).getSecantDamage(cvEquivalentStrain);
			cvTDAMAGE = ((LeukartRammMaterial) mat).getTangentDamage(cvEquivalentStrain);
		} else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
			// Loading with damage
			cvSDAMAGE = ((LeukartRammMaterial) mat).getSecantDamage(cvEquivalentStrain);
			cvTDAMAGE = ((LeukartRammMaterial) mat).getTangentDamage(cvEquivalentStrain);
		} else if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
			// Unloading
			cvSDAMAGE = previousSDAMAGE;
			cvTDAMAGE = previousSDAMAGE;
		} else if (f <= 0.0 && kp == 0.0 && fp > 0.0 && cvKappa != kappa0) {
			// Reloading
			cvSDAMAGE = previousSDAMAGE;
			cvTDAMAGE = previousSDAMAGE;
		} else {
			cvSDAMAGE = ((LeukartRammMaterial) mat).getSecantDamage(cvEquivalentStrain);
			cvTDAMAGE = ((LeukartRammMaterial) mat).getTangentDamage(cvEquivalentStrain);
		}
		cv.put(SLFMMLeukartRamm.LOADING_FUNCTION, f);
		cv.put(SLFMMLeukartRamm.SDAMAGE, cvSDAMAGE);
		cv.put(SLFMMLeukartRamm.TDAMAGE, cvTDAMAGE);
		double[] dv = new double[1];
		dv[0] = cvSDAMAGE;
		IVector damage = new IVector(dv);
		cv.put(Degeneration.DAMAGE_VALUES, damage);
	}
	
	/** {@inheritDoc} */
	@Override
	public int getNumberOfVariables() { // Verified
		return 19;
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfPreviousVariables() { // Verified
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
		double k0 = ((LeukartRammMaterial) mat).getDamageLaw().getKappa0();
		previous.put(SLFMMLeukartRamm.KMIC, k0);

		cv.put(SLFMMLeukartRamm.NORMAL, new IVector(3));
		cv.put(SLFMMLeukartRamm.EQUIVALENT_STRAIN, new Double(0.0));
		cv.put(SLFMMLeukartRamm.KMIC, k0);
		cv.put(SLFMMLeukartRamm.SDAMAGE, new Double(0.0));
		cv.put(SLFMMLeukartRamm.TDAMAGE, new Double(0.0));
		cv.put(SLFMMLeukartRamm.LOADING_FUNCTION, new Double(0.0));
		cv.put(SLFMMLeukartRamm.STRESS_TENSOR, new Tensor(2));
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
	}
}