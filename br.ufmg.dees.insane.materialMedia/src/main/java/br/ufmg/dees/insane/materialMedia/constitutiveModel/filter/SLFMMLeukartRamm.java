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
import br.ufmg.dees.insane.materialMedia.equivalentStrain.EquivalentStrain;
import br.ufmg.dees.insane.materialMedia.equivalentStrain.VDSplitEqvStrain;
import br.ufmg.dees.insane.materialMedia.material.Leukart;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.MicroplaneMaterial;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * This class represents the Leukart's and Ramm's Constitutive Model (2006), here referred to as Constitutive Model from Leukart and Ramm.
 * @author Anderson Renato Vobornik Wolenski
 * @since 19/07/2012, last modified August 2012
 */
public class SLFMMLeukartRamm extends VDSplitToMicroplaneModelFilter implements Serializable {

	private static final long serialVersionUID = 1L;


//	/** The value of used zero to verify the loading.*/
//	private final double zero = 1.0e-10;


	/** 
	 * Constructs one null SLFMMLeukartRamm constitutive model.
	 */
	public SLFMMLeukartRamm() {
	}


	/** {@inheritDoc} */
	public Tensor getInelasticPotential(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {

		Tensor vol = ((MicroplanePointLeukart) cpm).getVolInternalVariableOperator(); // Implementing Unit Test
		Tensor devT = ((MicroplanePointLeukart) cpm).getDevInternalVariableOperator((IVector) cv.get(SLFMMLeukartRamm.NORMAL)); // Implementing Unit Test
//		Tensor devTranspose = ((MicroplanePointLeukart) cpm).getDevTransposeInternalVariableOperator((IVector) cv.get(SLFMMLeukartRamm.NORMAL));

		Tensor aux0 = (vol.scale(((IVector) cv.get(SLFMMLeukartRamm.STRESS_TENSOR)).getElement(0))); // Implementing Unit Test

		Tensor devStress = new Tensor(1);
		devStress.setElement(0, 0, ((IVector) cv.get(SLFMMLeukartRamm.STRESS_TENSOR)).getElement(1));
		devStress.setElement(1, 0, ((IVector) cv.get(SLFMMLeukartRamm.STRESS_TENSOR)).getElement(2));
		devStress.setElement(2, 0, ((IVector) cv.get(SLFMMLeukartRamm.STRESS_TENSOR)).getElement(3));

		Tensor aux1 = devT.pijDOTp(devStress); // Implementing Unit Test
		Tensor aux2 = (aux0.add2(aux1)).scale(1.0 / (1.0 - ((Double) cv.get(SLFMMLeukartRamm.DMIC)))); // Implementing Unit Test

		aux2.scale(-1.0);

		return aux2;
	}


	/** {@inheritDoc} */
	public Tensor getLoadingFunctionPotential(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {

		Tensor vol = ((MicroplanePointLeukart) cpm).getVolInternalVariableOperator(); // Implementing Unit Test
		Tensor dev = ((MicroplanePointLeukart) cpm).getDevInternalVariableOperator((IVector) cv.get(SLFMMLeukartRamm.NORMAL)); // Implementing Unit Test

		double derEqvStrainEv = ((Double) cv.get(SLFMMLeukartRamm.DER_EQUIV_STRAIN_EV));

		Tensor derEqvStrainEd = new Tensor(1);
		derEqvStrainEd.setElement(0, 0, ((IVector) cv.get(SLFMMLeukartRamm.DER_EQUIV_STRAIN_ED)).getElement(0));
		derEqvStrainEd.setElement(1, 0, ((IVector) cv.get(SLFMMLeukartRamm.DER_EQUIV_STRAIN_ED)).getElement(1));
		derEqvStrainEd.setElement(2, 0, ((IVector) cv.get(SLFMMLeukartRamm.DER_EQUIV_STRAIN_ED)).getElement(2));

		Tensor aux = vol.scale(derEqvStrainEv).add2(derEqvStrainEd.pDOTpkl(dev));  // nkl   // Implementing Unit Test

		return aux;
	}


	/** {@inheritDoc} */
	public Tensor getHardeningSofteningPotential(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
		Tensor h = new Tensor(0);

		double dkdfiMIC = ((Double) cv.get(SLFMMLeukartRamm.TDAMAGE));
//		double dkdfiMIC = ((Double) cv.get(this.derivedDamageFunction(mat, cv))); // Verificar como generalizar.

		h.setElement(0, 0, dkdfiMIC);
		return h;
	}

//	/** 
//	 * Returns the partial derivative of the damage loading function w.r.t. their history parameters (equivalent strain).
//	 * @param mat The material.
//	 * @param cv The map with the constitutive variables.
//	 * @return The partial derivative of the damage loading function w.r.t. their history parameters.
//	 */
//	public double derivedDamageFunction(Material mat, HashMap<Object, Object> cv) {
//		double aux1 = mat.getMaterialValues(MicroplaneMaterial.KO) / ((Double) cv.get(SLFMMLeukartRamm.KMIC));
//		double aux2 = (1.0 / ((Double) cv.get(SLFMMLeukartRamm.KMIC)));
//		double aux3 = (mat.getMaterialValues(MicroplaneMaterial.ALFA) / ((Double) cv.get(SLFMMLeukartRamm.KMIC)));
//		double aux4 = (aux2 + mat.getMaterialValues(MicroplaneMaterial.BETA)) * mat.getMaterialValues(MicroplaneMaterial.ALFA)
//				* Math.exp(mat.getMaterialValues(MicroplaneMaterial.BETA) * (mat.getMaterialValues(MicroplaneMaterial.KO)
//						- ((Double) cv.get(SLFMMLeukartRamm.KMIC))));
//		return (aux1 * (aux2 - aux3 + aux4));
//	}


	/** {@inheritDoc} */
	@Override
	public Tensor mountCtTensor(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) throws Exception {
		this.check(cpm, mat);
		Tensor ct = new Tensor(4);
		Tensor cs = this.mountCsTensor(cpm, mat, cv);
		if ((Double) cv.get(SLFMMLeukartRamm.EQUIVALENT_STRAIN) < mat.getMaterialValues(MicroplaneMaterial.KO)) { // Looking ko in DamageLaw
			return cs;
		} else {
//			double derived = this.derivedDamageFunction(mat, cv);
			double derived = ((Double) cv.get(SLFMMLeukartRamm.TDAMAGE)); // Verified 1/derived

			Tensor vol = ((MicroplanePointLeukart) cpm).getVolInternalVariableOperator(); // Implementing Unit Test
			Tensor dev = ((MicroplanePointLeukart) cpm).getDevInternalVariableOperator((IVector) cv.get(SLFMMLeukartRamm.NORMAL)); // Implementing Unit Test
			Tensor devT = dev; // Implementing Unit Test
//			Tensor devTranspose = ((MicroplanePointLeukart) cpm).getDevTransposeInternalVariableOperator((IVector) cv.get(SLFMMLeukartRamm.NORMAL));
			Tensor devStress = new Tensor(1);
			devStress.setElement(0, 0, ((IVector) cv.get(SLFMMLeukartRamm.STRESS_TENSOR)).getElement(1));
			devStress.setElement(1, 0, ((IVector) cv.get(SLFMMLeukartRamm.STRESS_TENSOR)).getElement(2));
			devStress.setElement(2, 0, ((IVector) cv.get(SLFMMLeukartRamm.STRESS_TENSOR)).getElement(3));

			Tensor aux0 = (vol.scale(((IVector) cv.get(SLFMMLeukartRamm.STRESS_TENSOR)).getElement(0))); // Implementing Unit Test
			Tensor aux1 = devT.pijDOTp(devStress); // Implementing Unit Test
			Tensor aux2 = (aux0.add2(aux1)).scale(1.0 / (1.0 - ((Double) cv.get(SLFMMLeukartRamm.DMIC)))); // mij // Implementing Unit Test

			double derEqvStrainEv = ((Double) cv.get(SLFMMLeukartRamm.DER_EQUIV_STRAIN_EV));

			Tensor derEqvStrainEd = new Tensor(1);
			derEqvStrainEd.setElement(0, 0, ((IVector) cv.get(SLFMMLeukartRamm.DER_EQUIV_STRAIN_ED)).getElement(0));
			derEqvStrainEd.setElement(1, 0, ((IVector) cv.get(SLFMMLeukartRamm.DER_EQUIV_STRAIN_ED)).getElement(1));
			derEqvStrainEd.setElement(2, 0, ((IVector) cv.get(SLFMMLeukartRamm.DER_EQUIV_STRAIN_ED)).getElement(2));

			Tensor aux3 = vol.scale(derEqvStrainEv).add2(derEqvStrainEd.pDOTpkl(dev));  // nkl  // Implementing Unit Test

			Tensor aux4 = aux2.ijVECkl2(aux3);
			Tensor aux5 = aux4.scale(derived);
			ct = ct.sub(cs, aux5);
			return ct;
		}
	}
	

	/** {@inheritDoc} */
	public String getLabel() {
		return "SLFMMLeukartRamm";
	}


	/** {@inheritDoc} */
	public void check(ContinuousPointModel cpm) throws ContinuousPointModelNotValid {
		if (!(cpm instanceof MicroplanePointLeukart)) {
			throw new ContinuousPointModelNotValid(this.getLabel() + " and " + cpm.getLabel());
		}
	}


	/** {@inheritDoc} */
	public void check(Material mat) throws MaterialNotValid {
		if (!(mat instanceof Leukart)) {
			throw new MaterialNotValid(this.getLabel() + " and " + mat.getClass());
		}
	}


	/** {@inheritDoc} */
	public int getNumberOfVariables() { // Verified the number of variables
		return 20;
	}


	/** {@inheritDoc} */
	public int getNumberOfPreviousVariables() { // Verified the number of previous variables
		return 6;
	}

	/** {@inheritDoc} */
	public void updateConstitutivesVariables(IVector e, ContinuousPointModel cpm, Material mat, EquivalentStrain eqv, VDSplitEqvStrain derEqvStrain,
			HashMap<Object, Object> cv, HashMap<Object, Object> previous) {

		Tensor strainTensor = new Tensor(4);
		strainTensor.setTensor(cpm.getActiveInternalVariablesTensor(e));
		cv.put(SLFMMLeukartRamm.STRAIN_TENSOR, strainTensor);
		
		// V-D Split of the Strain Tensor
		Tensor vol = ((MicroplanePointLeukart) cpm).getVolInternalVariableOperator();
		Tensor eV = vol.ijDOTij(strainTensor);

		Tensor dev = ((MicroplanePointLeukart) cpm).getDevInternalVariableOperator((IVector) cv.get(SLFMMLeukartRamm.NORMAL));		
		Tensor eD = dev.ijkDOTij(strainTensor);
		
		double equivalentStrain = ((Double) ((EquivalentStrain) eqv).getEquivalentStrain(strainTensor, eV, eD, cpm, mat, cv));
		cv.put(SLFMMLeukartRamm.EQUIVALENT_STRAIN, equivalentStrain);
				
		double derEqvStrainEv = ((Double) ((VDSplitEqvStrain) derEqvStrain).getDerEqvStrainEv(strainTensor, eV, eD, cpm, mat, cv));
		cv.put(SLFMMLeukartRamm.DER_EQUIV_STRAIN_EV, derEqvStrainEv);

		double derEqvStrainEd = ((Double) ((VDSplitEqvStrain) derEqvStrain).getDerEqvStrainEd(strainTensor, eV, eD, cpm, mat, cv));
		cv.put(SLFMMLeukartRamm.DER_EQUIV_STRAIN_ED, derEqvStrainEd);			
		
		// Computing the historical variable.
		double preMaxStrain = (Double) previous.get(SLFMMLeukartRamm.KMIC);
		
		double curEQVS = equivalentStrain;

		if (preMaxStrain <= curEQVS) {
			cv.put(SLFMMLeukartRamm.KMIC, curEQVS);
		} else {
			cv.put(SLFMMLeukartRamm.KMIC, preMaxStrain);
		}

		this.unLoadLaw(e, cpm, mat, cv, previous);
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
		
		double k0 = ((MicroplaneMaterial) mat).getDamageLaw().getKappa0();
		
		double kCur = ((Double) cv.get(SLFMMLeukartRamm.KMIC));
		double kPrev = ((Double) previous.get(SLFMMLeukartRamm.KMIC));

		double f = curEqvStrain - kCur;
		double kp = kCur - kPrev;
		double fp = f - ((Double) previous.get(SLFMMLeukartRamm.LOADING_FUNCTION));

		if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && kCur == k0) {
			// Elastic behavior
			curTDAMAGE = ((MicroplaneMaterial) mat).getSecantDamage(curEqvStrain);
		} else
			if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
				// Loading with damage
				curTDAMAGE = ((MicroplaneMaterial) mat).getSecantDamage(curEqvStrain);
			} else
				if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
					// Unloading
					curTDAMAGE = prevSDAMAGE;
				} else
					if (f <= 0.0 && kp == 0.0 && fp > 0.0 && kCur != k0) {
						// Reloading
						curTDAMAGE = prevSDAMAGE;
					} else {
						curTDAMAGE = ((MicroplaneMaterial) mat).getSecantDamage(curEqvStrain);
					}

		cv.put(SLFMMLeukartRamm.LOADING_FUNCTION, f);
		cv.put(SLFMMLeukartRamm.SDAMAGE, curSDAMAGE);
		cv.put(SLFMMLeukartRamm.TDAMAGE, curTDAMAGE);

		double [] dv = new double[1];
		dv[0] = curSDAMAGE;
		IVector dam = new IVector(dv);
		cv.put(Degeneration.DAMAGE_VALUES, dam); // Verified!!!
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
		previous.put(SLFMMLeukartRamm.EQUIVALENT_STRAIN, new Double(0.0));		
		previous.put(SLFMMLeukartRamm.SDAMAGE, new Double(0.0));
		previous.put(SLFMMLeukartRamm.TDAMAGE, new Double(0.0));
		previous.put(SLFMMLeukartRamm.STRAIN_TENSOR, new IVector(4));
		previous.put(SLFMMLeukartRamm.LOADING_FUNCTION, new Double(0.0)); // VERIFIED
		previous.put(SLFMMLeukartRamm.KMIC, new Double(((MicroplaneMaterial) mat).getDamageLaw().getKappa0()));

		cv.put(SLFMMLeukartRamm.EQUIVALENT_STRAIN, new Double(0.0));
		cv.put(SLFMMLeukartRamm.SDAMAGE, new Double(0.0));
		cv.put(SLFMMLeukartRamm.TDAMAGE, new Double(0.0));
		cv.put(SLFMMLeukartRamm.STRAIN_TENSOR, new IVector(4));
		cv.put(SLFMMLeukartRamm.KMIC, new Double(((MicroplaneMaterial) mat).getDamageLaw().getKappa0()));
		cv.put(SLFMMLeukartRamm.LOADING_FUNCTION, new Double(0.0)); // VERIFIED
		cv.put(SLFMMLeukartRamm.STRESS_TENSOR, new IVector(4));
		cv.put(SLFMMLeukartRamm.NORMAL, new IVector(3));
		cv.put(SLFMMLeukartRamm.DER_EQUIV_STRAIN_EV, new Double(0.0));
		cv.put(SLFMMLeukartRamm.DER_EQUIV_STRAIN_ED, new IVector(3));
		cv.put(SLFMMLeukartRamm.DELTA_KMIC, new Double(0.0));
		
		cv.put(Degeneration.IVAR, new IVector(cpm.getNumberOfInternalVariables())); // VERIFIED
		cv.put(Degeneration.DIVAR, new IVector(cpm.getNumberOfDualInternalVariables())); // VERIFIED
		cv.put(Degeneration.DAMAGE_VALUES, new IVector(1)); // VERIFIED
	}
	
	/** {@inheritDoc} */
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(SLFMMLeukartRamm.EQUIVALENT_STRAIN, cv.get(SLFMMLeukartRamm.EQUIVALENT_STRAIN)); // VERIFIED
		previous.put(SLFMMLeukartRamm.SDAMAGE, cv.get(SLFMMLeukartRamm.SDAMAGE));
		previous.put(SLFMMLeukartRamm.TDAMAGE, cv.get(SLFMMLeukartRamm.TDAMAGE));		
		previous.put(SLFMMLeukartRamm.STRAIN_TENSOR, cv.get(SLFMMLeukartRamm.STRAIN_TENSOR));
		previous.put(SLFMMLeukartRamm.LOADING_FUNCTION, cv.get(SLFMMLeukartRamm.LOADING_FUNCTION)); // VERIFIED
		previous.put(SLFMMLeukartRamm.KMIC, cv.get(SLFMMLeukartRamm.KMIC));
	}
	
	
//	/** {@inheritDoc} */
//	public IVector mountDualInternalVariableVector(IVector et, ContinuousPointModel cpm, Material mat,
//			HashMap<Object, Object> cv, HashMap<Object, Object> previous)throws Exception {
//		this.check(cpm, mat);
//		this.checkDamageLoading(mat, cv, previous);
//		this.checkVolLoading(mat, cv, previous);
//		this.checkDev1Loading(mat, cv, previous);
//		this.checkDev2Loading(mat, cv, previous);
//		this.checkDev3Loading(mat, cv, previous);
//		return ((IVector) cv.get(SLFMMLeukartRamm.STRESS_TENSOR));  // Implementing Unit Test
//	}
//
//	/** 
//	 * Returns the damage variable bounded between the value zero and one.
//	 * @param mat The material.
//	 * @param cv The map with the constitutive variables.
//	 * @param previous The map with the previous constitutive variables.
//	 */
//	private void checkDamageLoading(Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
//		cv.put(SLFMMLeukartRamm.DELTA_KMIC, (((Double) cv.get(SLFMMLeukartRamm.KMIC)) - ((Double) previous.get(SLFMMLeukartRamm.KMIC))));
//		if ((Double) cv.get(SLFMMLeukartRamm.EQUIVALENT_STRAIN) < ((Double) ((MicroplaneMaterial) mat).getDamageLaw().getKappa0())) {
////				mat.getMaterialValues(MicroplaneMaterial.KO)) { // Looking ko in DamageLaw
//			cv.put(SLFMMLeukartRamm.DMIC, 0.0);
//		} else
//			if ((Double) cv.get(SLFMMLeukartRamm.DELTA_KMIC) > 0.0) {
//
//				double dMIC = ((Double) cv.get(SLFMMLeukartRamm.SDAMAGE));
//				cv.put(SLFMMLeukartRamm.DMIC, dMIC);
//				
////				Este método está implementado apenas para devolver a variável de dano para uma função de evolução exponencial.
////				double aux1 = mat.getMaterialValues(MicroplaneMaterial.KO) / (Double) cv.get(SLFMMLeukartRamm.KMIC);
////				double aux2 = mat.getMaterialValues(MicroplaneMaterial.ALFA) * Math.exp(mat.getMaterialValues(MicroplaneMaterial.BETA)
////						* (mat.getMaterialValues(MicroplaneMaterial.KO) - (Double) cv.get(SLFMMLeukartRamm.KMIC)));
////				double aux3 = 1.0 - aux1 * (1.0 - mat.getMaterialValues(MicroplaneMaterial.ALFA) + aux2);
////				cv.put(SLFMMLeukartRamm.DMIC, aux3);
//				
//			} else
//				if (Math.abs((Double) cv.get(SLFMMLeukartRamm.DELTA_KMIC)) <= this.zero) {
//					cv.put(SLFMMLeukartRamm.DMIC, previous.get(SLFMMLeukartRamm.DMIC));
//				}
//	}
//
//	/** 
//	 * Returns the Volumetric Stress Tensor in the microplanes.
//	 * @param mat The material.
//	 * @param cv The map with the constitutive variables.
//	 * @param previous The map with the previous constitutive variables.
//	 */
//	private void checkVolLoading(Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
//		double volStress = 0.0;
//		double ev = ((IVector) cv.get(SLFMMLeukartRamm.STRAIN_TENSOR)).getElement(0);
//		if ((Double) cv.get(SLFMMLeukartRamm.EQUIVALENT_STRAIN) < ((Double) ((MicroplaneMaterial) mat).getDamageLaw().getKappa0())) {
////				mat.getMaterialValues(MicroplaneMaterial.KO)) { // Looking ko in DamageLaw
//			volStress = ((MicroplaneMaterial) mat).getEvo() * ev;
//		} else
//			if ((Double) cv.get(SLFMMLeukartRamm.DELTA_KMIC) > 0.0) {
//				volStress = (1.0 - (Double) cv.get(SLFMMLeukartRamm.DMIC)) * ((MicroplaneMaterial) mat).getEvo() * ev;
//			} else
//				if (Math.abs((Double) cv.get(SLFMMLeukartRamm.DELTA_KMIC)) <= this.zero) {
//					volStress = (1.0 - (Double) cv.get(SLFMMLeukartRamm.DMIC)) * ((MicroplaneMaterial) mat).getEvo() * ev;
//				}
//		((IVector) cv.get(SLFMMLeukartRamm.STRESS_TENSOR)).setElement(0, volStress);
//	}
//
//
//	/** 
//	 * Returns the first component of the Deviatoric Stress Tensor in the microplanes.
//	 * @param mat The material.
//	 * @param cv The map with the constitutive variables
//	 * @param previous The map with the previous constitutive variables
//	 */
//	private void checkDev1Loading(Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
//		double devStress1 = 0.0;
//		double ed1 = ((IVector) cv.get(SLFMMLeukartRamm.STRAIN_TENSOR)).getElement(1);
//		if ((Double) cv.get(SLFMMLeukartRamm.EQUIVALENT_STRAIN) < ((Double) ((MicroplaneMaterial) mat).getDamageLaw().getKappa0())) {
////				mat.getMaterialValues(MicroplaneMaterial.KO)) { // Looking ko in DamageLaw
//			devStress1 = ((MicroplaneMaterial) mat).getEdo() * ed1;
//		} else
//			if ((Double) cv.get(SLFMMLeukartRamm.DELTA_KMIC) > 0.0) {
//				devStress1 = (1.0 - (Double) cv.get(SLFMMLeukartRamm.DMIC)) * ((MicroplaneMaterial) mat).getEdo() * ed1;
//			} else
//				if (Math.abs((Double) cv.get(SLFMMLeukartRamm.DELTA_KMIC)) <= this.zero) {
//					devStress1 = (1.0 - (Double) cv.get(SLFMMLeukartRamm.DMIC)) * ((MicroplaneMaterial) mat).getEdo() * ed1;
//				}
//		((IVector) cv.get(SLFMMLeukartRamm.STRESS_TENSOR)).setElement(1, devStress1);
//	}
//
//
//	/** 
//	 * Returns the second component of the Deviatoric Stress Tensor in the microplanes.
//	 * @param mat  The material.
//	 * @param cv  The map with the constitutive variables
//	 * @param previous  The map with the previous constitutive variables
//	 */
//	private void checkDev2Loading(Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
//		double devStress2 = 0.0;
//		double ed2 = ((IVector) cv.get(SLFMMLeukartRamm.STRAIN_TENSOR)).getElement(2);
//		if ((Double) cv.get(SLFMMLeukartRamm.EQUIVALENT_STRAIN) < ((Double) ((MicroplaneMaterial) mat).getDamageLaw().getKappa0())) {
////			mat.getMaterialValues(MicroplaneMaterial.KO)) { // Looking ko in DamageLaw
//			devStress2 = ((MicroplaneMaterial) mat).getEdo() * ed2;
//		} else
//			if ((Double) cv.get(SLFMMLeukartRamm.DELTA_KMIC) > 0.0) {
//				devStress2 = (1.0 - (Double) cv.get(SLFMMLeukartRamm.DMIC)) * ((MicroplaneMaterial) mat).getEdo() * ed2;
//			} else
//				if (Math.abs((Double) cv.get(SLFMMLeukartRamm.DELTA_KMIC)) <= this.zero) {
//					devStress2 = (1.0 - (Double) cv.get(SLFMMLeukartRamm.DMIC)) * ((MicroplaneMaterial) mat).getEdo() * ed2;
//				}
//		((IVector) cv.get(SLFMMLeukartRamm.STRESS_TENSOR)).setElement(2, devStress2);
//	}
//
//
//	/** 
//	 * Returns the third component of the Deviatoric Stress Tensor in the microplanes.
//	 * @param mat  The material.
//	 * @param cv  The map with the constitutive variables
//	 * @param previous  The map with the previous constitutive variables
//	 */
//	private void checkDev3Loading(Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
//		double devStress3 = 0.0;
//		double ed3 = ((IVector) cv.get(SLFMMLeukartRamm.STRAIN_TENSOR)).getElement(3);
//		if ((Double) cv.get(SLFMMLeukartRamm.EQUIVALENT_STRAIN) < ((Double) ((MicroplaneMaterial) mat).getDamageLaw().getKappa0())) {
////				mat.getMaterialValues(MicroplaneMaterial.KO)) { // Looking ko in DamageLaw
//			devStress3 = ((MicroplaneMaterial) mat).getEdo() * ed3;
//		} else
//			if ((Double) cv.get(SLFMMLeukartRamm.DELTA_KMIC) > 0.0) {
//				devStress3 = (1.0 - (Double) cv.get(SLFMMLeukartRamm.DMIC)) * ((MicroplaneMaterial) mat).getEdo() * ed3;
//			} else
//				if (Math.abs((Double) cv.get(SLFMMLeukartRamm.DELTA_KMIC)) <= this.zero) {
//					devStress3 = (1.0 - (Double) cv.get(SLFMMLeukartRamm.DMIC)) * ((MicroplaneMaterial) mat).getEdo() * ed3;
//				}
//		((IVector) cv.get(SLFMMLeukartRamm.STRESS_TENSOR)).setElement(3, devStress3);
//	}
	
}
