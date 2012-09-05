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

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.continuousPointModel.ContinuousPointModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.OnePointConstModel;
import br.ufmg.dees.insane.materialMedia.material.FractureMechanicsBasedMaterials;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.Steel;
import br.ufmg.dees.insane.materialMedia.material.damageLaw.Damagable;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * This class represents a isotropic Mazars/Lemaitre constitutive model. '
 * @author Samuel Silva Penna
 * @since 12/05/2010
 */
public class SLFOCMSpaceFrameFilter extends OrthotropicConstitutiveModelFilter implements Serializable {

	private static final long serialVersionUID = 1L;

	public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";

	public static final String STRAIN_TENSOR = "STRAIN_TENSOR";

	public static final String COORDS = "COORDS";

//	private boolean isFirst1 = true;

	/** Constructs this Constitutive Model. */
	public SLFOCMSpaceFrameFilter() {

	}

	/**
	 * @param cpm The analysis model.
	 * @param mat The material model.
	 * @param cv The constitutives variables.
	 * @return the secant tensor.
	 */
	public Tensor getElasticTensor(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
		Tensor elasticTensor = new Tensor(4);
		double e0 = 0.0;
		if (mat instanceof Steel) {
			e0 = mat.getMaterialValues(Steel.ELASTICITY);
		} else {
			e0 = mat.getMaterialValues(FractureMechanicsBasedMaterials.E0);
		}
		double v = mat.getMaterialValues(Material.POISSON);
		double g0 = e0 / (2.0 * (1.0 + v));
		elasticTensor.setElement(0, 0, e0);
		elasticTensor.setElement(0, 4, g0);
		elasticTensor.setElement(0, 8, g0);
		return elasticTensor;
	}

	/** {@inheritDoc} */
	public Tensor getSecantTensor(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
		Tensor secantTensor = new Tensor(4);
		// double w =
		// ((Damagable)mat).getDamageS((cpm.toTensor((IVector)cv.get(OnePointConstModel.STRAINS))).getElement(0,
		// 0));
		double w = (Double) cv.get(SLFOCMSpaceFrameFilter.SDAMAGE);
		double e0 = 0.0;
		if (mat instanceof Steel) {
			e0 = mat.getMaterialValues(Steel.ELASTICITY);
		} else {
			e0 = mat.getMaterialValues(FractureMechanicsBasedMaterials.E0);
		}
		double v = mat.getMaterialValues(Material.POISSON);
		double g0 = e0 / (2.0 * (1.0 + v));
		secantTensor.setElement(0, 0, (1.0 - w) * e0);
		secantTensor.setElement(0, 4, g0);
		secantTensor.setElement(0, 8, g0);
		return secantTensor;
	}

	/** {@inheritDoc} */
	public Tensor getInelasticPotential(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
		Tensor elasticTensor = this.getElasticTensor(cpm, mat, cv);
		elasticTensor.scale(-1.0);
		elasticTensor.setElement(0, 4, 0.0);
		elasticTensor.setElement(0, 8, 0.0);
		Tensor strainTensor = (Tensor) cv.get(SLFOCMSpaceFrameFilter.STRAIN_TENSOR);
		Tensor m = new Tensor(elasticTensor.ijklDOTkl(strainTensor));
		return m;
	}

	/** {@inheritDoc} */
	public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor n = new Tensor(2);
		double curEQVStrain = (Double) cv.get(SLFOCMSpaceFrameFilter.EQUIVALENT_STRAIN);
		double x = 1.0;
		if (curEQVStrain < 0) {
			x = -1.0;
		}
		n.setElement(0, 0, x);
		return n;
	}

	/** {@inheritDoc} */
	public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor h = new Tensor(0);
		// double dwdk =
		// ((Damagable)mat).getDamageT((this.getActiveInternalVariablesTensor((IVector)
		// cv.get(OnePointConstModel.STRAINS))).getElement(0, 0));
		double dwdk = (Double) cv.get(SLFOCMSpaceFrameFilter.TDAMAGE);
		h.setElement(0, 0, dwdk);
		return h;
	}

	/**
	 * {@inheritDoc}
	 * @throws Exception
	 */
	public void updateConstitutivesVariables(IVector e, ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		IVector strains = (IVector) cv.get(OnePointConstModel.STRAINS);
		Tensor strainTensor = getActiveInternalVariablesTensor(strains);

		double eqvs = strainTensor.getElement(0, 0);
		cv.put(SLFOCMSpaceFrameFilter.STRAIN_TENSOR, strainTensor);
		cv.put(SLFOCMSpaceFrameFilter.EQUIVALENT_STRAIN, eqvs);

		double cW1 = ((Damagable) mat).getSecantDamage(eqvs);
		double cDW1 = ((Damagable) mat).getTangentDamage(eqvs);
		cv.put(SLFOCMSpaceFrameFilter.SDAMAGE, cW1);
		cv.put(SLFOCMSpaceFrameFilter.TDAMAGE, cDW1);
		// this.unLoadLaw(e, null, mat, cv, previous);
	}

	/**
	 * @param e vector
	 * @return tensor
	 */
	private Tensor getActiveInternalVariablesTensor(IVector e) {
		Tensor strains = new Tensor(2);
		strains.setElement(0, 0, e.getElement(0));
		strains.setElement(0, 1, e.getElement(1));
		strains.setElement(0, 2, e.getElement(2));
		strains.setElement(1, 0, e.getElement(1));
		strains.setElement(2, 0, e.getElement(2));
		return strains;
	}

	/**
	 * The method computes the unload law.
	 * @param e strain eigenvalues.
	 * @param am analysis model.
	 * @param mat material.
	 * @param cv constitutive variables.
	 * @param previous constitutive variables.
	 * @throws Exception exception
	 */
	protected void unLoadLaw(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		// double curEQVStrain = (Double) cv.get(SLFOCMSpaceFrameFilter.EQUIVALENT_STRAIN);
		//
		// // Getting the KAPPA values;
		// double et = 0.0;
		// double ec = 0.0;
		// if (mat instanceof Steel) {
		// et = mat.getMaterialValues(Steel.YIELDING) / mat.getMaterialValues(Steel.ELASTICITY);
		// ec = et;
		// } else {
		// et = mat.getMaterialValues(Concrete.E_T);
		// ec = mat.getMaterialValues(Concrete.E_C);
		// }
		//
		// double k0;
		// if (isFirst1) {
		// if (curEQVStrain >= 0.0) {
		// cv.put(SLFOCMSpaceFrameFilter.KAPPA, et);
		// previous.put(SLFOCMSpaceFrameFilter.KAPPA, et);
		// k0 = et;
		//
		// } else {
		// cv.put(SLFOCMSpaceFrameFilter.KAPPA, ec);
		// previous.put(SLFOCMSpaceFrameFilter.KAPPA, ec);
		// k0 = ec;
		// }
		// isFirst1 = false;
		// }
		//
		// if (curEQVStrain >= 0.0) {
		// k0 = et;
		// } else {
		// k0 = ec;
		// }
		//
		// // Computing the history variable in direction 1.
		// double preMaxStrain = (Double) previous.get(SLFOCMSpaceFrameFilter.KAPPA);
		// double curEQVS = curEQVStrain;
		// if (curEQVS >= 0.0) {
		// if (preMaxStrain <= curEQVS) {
		// cv.put(SLFOCMSpaceFrameFilter.KAPPA, curEQVS);
		// } else {
		// cv.put(SLFOCMSpaceFrameFilter.KAPPA, preMaxStrain);
		// }
		//
		// } else {
		// if (Math.abs(preMaxStrain) <= Math.abs(curEQVS)) {
		// cv.put(SLFOCMSpaceFrameFilter.KAPPA, curEQVS);
		// } else {
		// cv.put(SLFOCMSpaceFrameFilter.KAPPA, preMaxStrain);
		// }
		// }
		//
		// double cW1 = 0.0;
		// double cDW1 = 0.0;
		// double ev1Cur = Math.abs(curEQVStrain);
		//
		// double aux = curEQVStrain;
		// if (aux > 0.0) {
		// // Computing conditions in direction 1;
		// double k01 = k0;
		// double k1cur = (Double) cv.get(SLFOCMSpaceFrameFilter.KAPPA);
		// double k1prev = (Double) previous.get(SLFOCMSpaceFrameFilter.KAPPA);
		// double f1 = ev1Cur - k1cur;
		// double k1p = k1cur - k1prev;
		// double f1p = f1 - ((Double) previous.get(SLFOCMSpaceFrameFilter.LOADING_FUNCTION));
		//
		// if (f1 <= 0.0 && k1p == 0.0 && f1p >= 0.0 && k1cur == k01) {
		// // Elastic behavior
		// cW1 = ((Damagable) mat).getDamageS(curEQVStrain);
		// cDW1 = ((Damagable) mat).getDamageT(curEQVStrain);
		// } else if (f1 == 0.0 && k1p >= 0.0 && f1p == 0.0 || f1 == 0.0 && k1p >= 0.0 && f1p > 0.0)
		// {
		// // Loading with damage
		// cW1 = ((Damagable) mat).getDamageS(curEQVStrain);
		// cDW1 = ((Damagable) mat).getDamageT(curEQVStrain);
		// } else if (f1 <= 0.0 && k1p == 0.0 && f1p < 0.0) {
		// // Unloading
		// cW1 = (Double)previous.get(SLFOCMSpaceFrameFilter.SDAMAGE);
		// cDW1 = (Double)previous.get(SLFOCMSpaceFrameFilter.SDAMAGE);
		// } else if (f1 <= 0.0 && k1p == 0.0 && f1p > 0.0 && k1cur != k01) {
		// // Reloading
		// cW1 = (Double)previous.get(SLFOCMSpaceFrameFilter.SDAMAGE);
		// cDW1 = (Double)previous.get(SLFOCMSpaceFrameFilter.SDAMAGE);
		// } else {
		// //System.out.println("Tilt");
		// cW1 = ((Damagable) mat).getDamageS(curEQVStrain);
		// cDW1 = ((Damagable) mat).getDamageT(curEQVStrain);
		// }
		// cv.put(SLFOCMSpaceFrameFilter.LOADING_FUNCTION, f1);
		// } else {
		// // Computing conditions in direction 2;
		// double k01 = Math.abs(k0);
		// double k1cur = Math.abs((Double) cv.get(SLFOCMSpaceFrameFilter.KAPPA));
		// double k1prev = Math.abs((Double) previous.get(SLFOCMSpaceFrameFilter.KAPPA));
		// double f1 = ev1Cur - k1cur;
		// double k1p = k1cur - k1prev;
		// double f1p = f1 - ((Double) previous.get(SLFOCMSpaceFrameFilter.LOADING_FUNCTION));
		//
		// if (f1 <= 0.0 && k1p == 0.0 && f1p >= 0.0 && k1cur == k01) {
		// // Elastic behavior
		// System.out.println("Elastic Behavior");
		// cW1 = ((Damagable) mat).getDamageS(curEQVStrain);
		// cDW1 = ((Damagable) mat).getDamageT(curEQVStrain);
		// } else if (f1 == 0.0 && k1p >= 0.0 && f1p == 0.0 || f1 == 0.0 && k1p >= 0.0 && f1p > 0.0)
		// {
		// // Loading with damage
		// System.out.println("Loading with damage");
		// cW1 = ((Damagable) mat).getDamageS(curEQVStrain);
		// cDW1 = ((Damagable) mat).getDamageT(curEQVStrain);
		// } else if (f1 <= 0.0 && k1p == 0.0 && f1p < 0.0) {
		// // Unloading
		// System.out.println("Unloading");
		// cW1 = (Double)previous.get(SLFOCMSpaceFrameFilter.SDAMAGE);
		// cDW1 = (Double)previous.get(SLFOCMSpaceFrameFilter.SDAMAGE);
		// } else if (f1 <= 0.0 && k1p == 0.0 && f1p > 0.0 && k1cur != k01) {
		// // Reloading
		// System.out.println("Reloading");
		// cW1 = (Double)previous.get(SLFOCMSpaceFrameFilter.SDAMAGE);
		// cDW1 = (Double)previous.get(SLFOCMSpaceFrameFilter.SDAMAGE);
		// } else {
		// System.out.println("Tilt");
		// cW1 = ((Damagable) mat).getDamageS(curEQVStrain);
		// cDW1 = ((Damagable) mat).getDamageT(curEQVStrain);
		// }
		// cv.put(SLFOCMSpaceFrameFilter.LOADING_FUNCTION, f1);
		// }

		// double cW1 = ((Damagable) mat).getDamageS(curEQVStrain);
		// double cDW1 = ((Damagable) mat).getDamageT(curEQVStrain);
		// cv.put(SLFOCMSpaceFrameFilter.SDAMAGE, cW1);
		// cv.put(SLFOCMSpaceFrameFilter.TDAMAGE, cDW1);
	}

	/** {@inheritDoc} */
	public int getNumberOfPreviousVariables() {
		return 6;
	}

	/** {@inheritDoc} */
	public int getNumberOfVariables() {
		return 6;
	}

	/** {@inheritDoc} */
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, ContinuousPointModel cpm, Material mat) {
		previous.put(SLFOCMSpaceFrameFilter.COORDS, new IPoint3d());
		previous.put(SLFOCMSpaceFrameFilter.EQUIVALENT_STRAIN, new Double(0.0));
		previous.put(SLFOCMSpaceFrameFilter.SDAMAGE, new Double(0.0));
		previous.put(SLFOCMSpaceFrameFilter.TDAMAGE, new Double(0.0));
		Tensor strp = new Tensor(2);
		previous.put(SLFOCMSpaceFrameFilter.STRAIN_TENSOR, strp);

		previous.put(SLFOCMSpaceFrameFilter.LOADING_FUNCTION, new Double(0.0));
		previous.put(SLFOCMSpaceFrameFilter.KAPPA, 0.0);

		cv.put(SLFOCMSpaceFrameFilter.COORDS, new IPoint3d());
		cv.put(SLFOCMSpaceFrameFilter.EQUIVALENT_STRAIN, new Double(0.0));
		cv.put(SLFOCMSpaceFrameFilter.SDAMAGE, new Double(0.0));
		cv.put(SLFOCMSpaceFrameFilter.TDAMAGE, new Double(0.0));
		Tensor strcv = new Tensor(2);
		cv.put(SLFOCMSpaceFrameFilter.STRAIN_TENSOR, strcv);

		cv.put(SLFOCMSpaceFrameFilter.LOADING_FUNCTION, new Double(0.0));
		cv.put(SLFOCMSpaceFrameFilter.KAPPA, 0.0);

	}

	/** {@inheritDoc} */
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(SLFOCMSpaceFrameFilter.EQUIVALENT_STRAIN, cv.get(SLFOCMSpaceFrameFilter.EQUIVALENT_STRAIN));
		previous.put(SLFOCMSpaceFrameFilter.SDAMAGE, cv.get(SLFOCMSpaceFrameFilter.SDAMAGE));
		previous.put(SLFOCMSpaceFrameFilter.TDAMAGE, cv.get(SLFOCMSpaceFrameFilter.TDAMAGE));
		previous.put(SLFOCMSpaceFrameFilter.STRAIN_TENSOR, cv.get(SLFOCMSpaceFrameFilter.STRAIN_TENSOR));
		previous.put(SLFOCMSpaceFrameFilter.LOADING_FUNCTION, cv.get(SLFOCMSpaceFrameFilter.LOADING_FUNCTION));
		previous.put(SLFOCMSpaceFrameFilter.KAPPA, cv.get(SLFOCMSpaceFrameFilter.KAPPA));
	}

}
