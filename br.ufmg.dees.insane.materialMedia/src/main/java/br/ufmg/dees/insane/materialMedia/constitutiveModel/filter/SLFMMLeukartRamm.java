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
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ContinuousPointModelNotValid;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.MaterialNotValid;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.equivalentStrain.VDSplitEqvStrain;
import br.ufmg.dees.insane.materialMedia.material.LeukartRammMaterial;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.damageLaw.Damagable;
import br.ufmg.dees.insane.materialMedia.materialPoint.MicroplaneMaterialPoint;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * This class represents the Leukart's and Ramm's Constitutive Model (2006),
 * here referred as Microplane Constitutive Model from Leukart and Ramm.
 * 
 * @author Anderson Renato Vobornik Wolenski, Samuel Penna, Roque Pitangueira
 * @since 19/07/2012
 * @version 25/09/2012, last modified September 2012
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

	/** The tangent material properties. */
	public static final String LOADING_FUNCTION = "LOADING_FUNCTION";

	/**
	 * Constructs one null SLFMMLeukartRamm constitutive model.
	 */
	public SLFMMLeukartRamm() {
	}

	/** {@inheritDoc} */
	public void updateConstitutivesVariables(IVector e, ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv,
			HashMap<Object, Object> previous) throws Exception {
		// V-D Split of the Strain Tensor
		Tensor strainTensor = new Tensor(2);
		strainTensor.setTensor(cpm.getActiveInternalVariablesTensor(e));
//		IMatrix strainMatrix = new IMatrix(3, 3);
//		strainMatrix.set(cpm.getActiveInternalVariablesTensor(e));
//		Tensor strainTensor = ((MicroplanePoint) cpm).toTensor(strainMatrix);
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
//		splitStrainTensor.setValue(1, 1, eV.getValue());
//		splitStrainTensor.setValue(1, 2, eD.getValue(1));
//		splitStrainTensor.setValue(1, 3, eD.getValue(2));
//		splitStrainTensor.setValue(2, 3, eD.getValue(3));
		cv.put(SLFMMLeukartRamm.STRAIN_TENSOR, splitStrainTensor);
		
		// Computing the Equivalent Strain.
		VDSplitEqvStrain eqvStrain = (VDSplitEqvStrain) this.getEquivalentStrain();
		double equivalentStrain = eqvStrain.getEquivalentStrain(splitStrainTensor, mat);
		cv.put(SLFMMLeukartRamm.EQUIVALENT_STRAIN, equivalentStrain);
		double derEqvStrainEv = eqvStrain.getDerEqvStrainEv(splitStrainTensor, mat);
		cv.put(SLFMMLeukartRamm.DER_EQUIV_STRAIN_EV, derEqvStrainEv);
		Tensor derEqvStrainEd = eqvStrain.getDerEqvStrainEd(splitStrainTensor, mat);
		cv.put(SLFMMLeukartRamm.DER_EQUIV_STRAIN_ED, derEqvStrainEd);
		
		// Computing the Evolution Damage Function.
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
//		splitStressTensor.setValue(1, 1, sigmaV.getValue());
//		splitStressTensor.setValue(1, 2, sigmaD.getValue(1));
//		splitStressTensor.setValue(1, 3, sigmaD.getValue(2));
//		splitStressTensor.setValue(2, 3, sigmaD.getValue(3));
		cv.put(SLFMMLeukartRamm.STRESS_TENSOR, splitStressTensor);
		
		// Computing the historical variable.
		double preMaxStrain = (Double) previous.get(SLFMMLeukartRamm.EQUIVALENT_STRAIN);
		if (preMaxStrain <= equivalentStrain) {
			cv.put(SLFMMLeukartRamm.EQUIVALENT_STRAIN, equivalentStrain);
		} else {
			cv.put(SLFMMLeukartRamm.EQUIVALENT_STRAIN, preMaxStrain);
		}
		this.unLoadLaw(e, cpm, mat, cv, previous);
	}

	/** {@inheritDoc} */
	public Tensor getInelasticPotential(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
		Tensor vol = ((MicroplanePointLeukart) cpm).getVolInternalVariableOperator();
		Tensor volStress = new Tensor(0);
		volStress.setValue(((Tensor) cv.get(SLFMMLeukartRamm.STRESS_TENSOR)).getValue(1, 1)
				+ ((Tensor) cv.get(SLFMMLeukartRamm.STRESS_TENSOR)).getValue(2, 2) + ((Tensor) cv.get(SLFMMLeukartRamm.STRESS_TENSOR)).getValue(3, 3));
		Tensor aux0 = (vol.scale(volStress.getValue()));
		MicroplaneMaterialPoint mp = (MicroplaneMaterialPoint) cv.get(SLFMMLeukartRamm.MICROPLANE);
		Tensor devT = ((MicroplanePointLeukart) cpm).getDevInternalVariableOperator(mp.getNormal());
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
	public Tensor getLoadingFunctionPotential(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
		Tensor vol = ((MicroplanePointLeukart) cpm).getVolInternalVariableOperator();
		MicroplaneMaterialPoint mp = (MicroplaneMaterialPoint) cv.get(SLFMMLeukartRamm.MICROPLANE);
		Tensor dev = ((MicroplanePointLeukart) cpm).getDevInternalVariableOperator(mp.getNormal());
		double derEqvStrainEv = ((Double) cv.get(SLFMMLeukartRamm.DER_EQUIV_STRAIN_EV));
		Tensor derEqvStrainEd = new Tensor(1);
		derEqvStrainEd.setValue(1, ((Tensor) cv.get(SLFMMLeukartRamm.DER_EQUIV_STRAIN_ED)).getValue(1));
		derEqvStrainEd.setValue(2, ((Tensor) cv.get(SLFMMLeukartRamm.DER_EQUIV_STRAIN_ED)).getValue(2));
		derEqvStrainEd.setValue(3, ((Tensor) cv.get(SLFMMLeukartRamm.DER_EQUIV_STRAIN_ED)).getValue(3));
		Tensor aux = vol.scale(derEqvStrainEv).add2(derEqvStrainEd.pDOTpkl(dev));
		return aux;
	}

	/** {@inheritDoc} */
	public Tensor getHardeningSofteningPotential(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
		Tensor h = new Tensor(0);
		double dkdfiMIC = (1.0 / (Double) cv.get(SLFMMLeukartRamm.TDAMAGE)); // VERIFIED 1/H
		h.setValue(dkdfiMIC);
		return h;
	}
	
	/** {@inheritDoc} */
	@Override
	public Tensor getSecantTensor(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
		Tensor secantTensor = new Tensor(4);
		Tensor productVol = ((MicroplanePointLeukart) cpm).getVolFourthOrderInternalVariableOperator();
		Tensor aux1 = productVol.scale(((LeukartRammMaterial) mat).getEvo());
		MicroplaneMaterialPoint mp = (MicroplaneMaterialPoint) cv.get(SLFMMLeukartRamm.MICROPLANE);
		Tensor productDev = ((MicroplanePointLeukart) cpm).getDeviatoricFourthOrderOperator(mp.getNormal());
		Tensor aux2 = productDev.scale(((LeukartRammMaterial) mat).getEdo());
		secantTensor = (aux1.add2(aux2)).scale(1.0 - ((Double) cv.get(SLFMMLeukartRamm.SDAMAGE)));
		return secantTensor;
	}
	
	/** {@inheritDoc} */
	public String getLabel() {
		return "SLFMMLeukartRamm";
	}
	
	/** 
	 * Checks the ContinuousPointModel of the constitutiveModel owner, and throws the exception, if necessary.
	 * 
	 * @param cpm The ContinuousPointModel to check.
	 * @throws ContinuousPointModelNotValid - An exception to the not valid Continuous Point Models
	 */
	public void check(ContinuousPointModel cpm) throws ContinuousPointModelNotValid {
		if (!(cpm instanceof MicroplanePointLeukart)) {
			throw new ContinuousPointModelNotValid(this.getLabel() + " and " + cpm.getLabel());
		}
	}

	/** 
	 * Checks the Material of the constitutiveModel owner, and throws the exception, if necessary.
	 * 
	 * @param mat The Material to check.
	 * @throws MaterialNotValid - An exception to the not valid materials
	 */
	public void check(Material mat) throws MaterialNotValid {
		if (!(mat instanceof LeukartRammMaterial)) {
			throw new MaterialNotValid(this.getLabel() + " and " + mat.getClass());
		}
	}

	/**
	 * The method computes the unload law.
	 * @param e Strain Eigenvalues.
	 * @param cpm ContinuousPointModel.
	 * @param mat Material.
	 * @param cv Constitutive Variables.
	 * @param previous Constitutive Variables.
	 */
	protected void unLoadLaw(IVector e, ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		double curEqvStrain = (Double) cv.get(SLFMMLeukartRamm.EQUIVALENT_STRAIN);
		double curSDAMAGE = (Double) cv.get(SLFMMLeukartRamm.SDAMAGE);
		double curTDAMAGE = (Double) cv.get(SLFMMLeukartRamm.TDAMAGE);
		double prevSDAMAGE = (Double) previous.get(SLFMMLeukartRamm.SDAMAGE);
		
		double k0 = ((LeukartRammMaterial) mat).getDamageLaw().getKappa0();
		double kCur = (Double) cv.get(SLFMMLeukartRamm.SDAMAGE);
		double kPrev = (Double) previous.get(SLFMMLeukartRamm.SDAMAGE);
		double f = curEqvStrain - kCur;
		double kp = kCur - kPrev;
		double fp = f - ((Double) previous.get(SLFMMLeukartRamm.LOADING_FUNCTION));

		if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && kCur == k0) {
			// Elastic behavior
			curSDAMAGE = ((LeukartRammMaterial) mat).getSecantDamage(curEqvStrain);
			curTDAMAGE = ((LeukartRammMaterial) mat).getTangentDamage(curEqvStrain);
		} else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
			// Loading with damage
			curSDAMAGE = ((LeukartRammMaterial) mat).getSecantDamage(curEqvStrain);
			curTDAMAGE = ((LeukartRammMaterial) mat).getTangentDamage(curEqvStrain);
		} else if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
			// Unloading
			curSDAMAGE = prevSDAMAGE;
			curTDAMAGE = prevSDAMAGE;
		} else if (f <= 0.0 && kp == 0.0 && fp > 0.0 && kCur != k0) {
			// Reloading
			curSDAMAGE = prevSDAMAGE;
			curTDAMAGE = prevSDAMAGE;
		} else {
			curSDAMAGE = ((LeukartRammMaterial) mat).getSecantDamage(curEqvStrain);
			curTDAMAGE = ((LeukartRammMaterial) mat).getTangentDamage(curEqvStrain);
		}
		cv.put(SLFMMLeukartRamm.LOADING_FUNCTION, f);
		cv.put(SLFMMLeukartRamm.SDAMAGE, curSDAMAGE);
		cv.put(SLFMMLeukartRamm.TDAMAGE, curTDAMAGE);
		double[] dv = new double[1];
		dv[0] = curSDAMAGE;
		IVector dam = new IVector(dv);
		cv.put(Degeneration.DAMAGE_VALUES, dam); // Verified!!!
	}

	/** {@inheritDoc} */
	public int getNumberOfVariables() { // Verified
		return 14;
	}

	/** {@inheritDoc} */
	public int getNumberOfPreviousVariables() { // Verified
		return 4;
	}

	/** {@inheritDoc} */
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, ContinuousPointModel cpm, Material mat) {
		try {
			this.check(cpm);
			this.check(mat);
		} catch (ContinuousPointModelNotValid e) {
			e.printStackTrace();
		} catch (MaterialNotValid e) {
			e.printStackTrace();
		}
		previous.put(SLFMMLeukartRamm.EQUIVALENT_STRAIN, new Double(((LeukartRammMaterial) mat).getDamageLaw().getKappa0()));
		previous.put(SLFMMLeukartRamm.SDAMAGE, new Double(0.0));
		previous.put(SLFMMLeukartRamm.TDAMAGE, new Double(0.0));
		previous.put(SLFMMLeukartRamm.LOADING_FUNCTION, new Double(0.0));
		cv.put(SLFMMLeukartRamm.EQUIVALENT_STRAIN, new Double(0.0));
		cv.put(SLFMMLeukartRamm.SDAMAGE, new Double(0.0));
		cv.put(SLFMMLeukartRamm.TDAMAGE, new Double(0.0));
		cv.put(SLFMMLeukartRamm.LOADING_FUNCTION, new Double(0.0));
		cv.put(SLFMMLeukartRamm.STRESS_TENSOR, new IVector(4));
		cv.put(SLFMMLeukartRamm.DER_EQUIV_STRAIN_EV, new Double(0.0));
		cv.put(SLFMMLeukartRamm.DER_EQUIV_STRAIN_ED, new IVector(3));
		cv.put(Degeneration.IVAR, new IVector(cpm.getNumberOfInternalVariables())); // VERIFIED
		cv.put(Degeneration.DIVAR, new IVector(cpm.getNumberOfDualInternalVariables())); // VERIFIED
		cv.put(Degeneration.DAMAGE_VALUES, new IVector(1)); // VERIFIED
	}

	/** {@inheritDoc} */
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(SLFMMLeukartRamm.EQUIVALENT_STRAIN, cv.get(SLFMMLeukartRamm.EQUIVALENT_STRAIN));
		previous.put(SLFMMLeukartRamm.SDAMAGE, cv.get(SLFMMLeukartRamm.SDAMAGE));
		previous.put(SLFMMLeukartRamm.TDAMAGE, cv.get(SLFMMLeukartRamm.TDAMAGE));
		previous.put(SLFMMLeukartRamm.LOADING_FUNCTION, cv.get(SLFMMLeukartRamm.LOADING_FUNCTION));
	}
}