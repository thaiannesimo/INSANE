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
import br.ufmg.dees.insane.materialMedia.material.DamageMaterial;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.eigenvalueSolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * This class represents a seared constitutive model.
 * @author Samuel Silva Penna
 * @since 12/06/2008
 */
public class SLFOCMFixedEPTScalarDamageFilter extends OrthotropicConstitutiveModelFilter implements Serializable {

	private static final long serialVersionUID = 1L;

	/** The transformation matrix. */
	public static final String TRANSFORMATION_MATRIX = "TRANSFORMATION_MATRIX";

	/** The strain eigenvalues matrix. */
	public static final String STRAIN_EIGENVALUES = "STRAIN_EIGENVALUES";

	/** The strain eigenvalues matrix. */
	public static final String STRAIN_EIGENVECTORS = "STRAIN_EIGENVECTORS";

	/** The strain local strains. */
	public static final String LOCAL_STRAINS = "LOCAL_STRAINS";

	/** The strain eigenvalues matrix. */
	public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";

	public static final String IS_DAMAGE = "IS_DAMAGE";

	public static final String IS_LOADING = "IS_LOADING";

	/** Constructs this Constitutive Model. */
	public SLFOCMFixedEPTScalarDamageFilter() {

	}

	/** {@inheritDoc} */
	public Tensor getSecantTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor secantTensor = new Tensor(4);
		IMatrix material = ((DamageMaterial) mat).getPs();
		double w = (Double) cv.get(SLFOCMFixedEPTScalarDamageFilter.SDAMAGE);

		double e0 = material.getElement(0, 0);
		double v = material.getElement(0, 1);

		double e1 = (1.0 - w) * material.getElement(0, 0);
		double vxy = material.getElement(0, 1);

		double vyx = material.getElement(1, 0);
		double e2 = material.getElement(1, 1);

		double k = 1.0 / (1.0 - (1.0 - w) * vxy * vyx);

		double gxy = (e2 * e1 * e0) / (e0 * e1 + e0 * e2 + 2.0 * v * e1 * e2);
		double bth = mat.getMaterialValues(DamageMaterial.BTH);
		double g = e0 / (2.0 * (1.0 + v));
		if (gxy < bth * g) {
			gxy = g * bth;
		}

		secantTensor.setElement(0, 0, k * e1);
		secantTensor.setElement(1, 1, k * vxy * e1);
		secantTensor.setElement(3, 3, k * vyx * e1);
		secantTensor.setElement(4, 4, k * e2);
		secantTensor.setElement(0, 4, gxy);

		return secantTensor;
	}

	/** {@inheritDoc} */
	public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor strains = new Tensor((Tensor) cv.get(SLFOCMFixedEPTScalarDamageFilter.LOCAL_STRAINS));
		double enn = strains.getElement(0, 0);
		double ess = strains.getElement(1, 1);
		double ens = strains.getElement(0, 1) * 2.0;

		IMatrix material = ((DamageMaterial) mat).getPs();
		double e0 = mat.getMaterialValues(DamageMaterial.E0);
		double v = mat.getMaterialValues(DamageMaterial.POISSON);
		double w = (Double) cv.get(SLFOCMFixedEPTScalarDamageFilter.SDAMAGE);
		double e1 = (1.0 - w) * material.getElement(0, 0);
		double e2 = material.getElement(1, 1);
		double gxy = (e2 * e1 * e0) / (e0 * e1 + e0 * e2 + 2.0 * v * e1 * e2);

		double bth = mat.getMaterialValues(DamageMaterial.BTH);
		double g = e0 / (2.0 * (1.0 + v));
		if (gxy < bth * g) {
			gxy = g * bth;
		}

		double dkde = 1.0;

		if (((Boolean) cv.get(SLFOCMFixedEPTScalarDamageFilter.IS_LOADING)).booleanValue()) {
			dkde = 0.0;
		}

		Tensor sD = new Tensor(4);
		double d11 = dkde * e0 * (enn + v * ess) / Math.pow((1.0 - (1.0 - w) * v * v), 2);
		double d31 = dkde * gxy * ens;
		sD.setElement(0, 0, d11);
		sD.setElement(3, 3, v * d11);
		sD.setElement(0, 3, v * d31);
		// sD.setElement(4, 4, v * v * d11);
		sD.scale(-1.0);

		Tensor m = new Tensor(sD.ijklDOTkl(strains));

		return m;
	}

	/** {@inheritDoc} */
	public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor n = new Tensor(2);
		n.setElement(0, 0, 1.0);
		return n;
	}

	/** {@inheritDoc} */
	public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor h = new Tensor(0);
		double dwdk = ((Double) cv.get(SLFOCMFixedEPTScalarDamageFilter.TDAMAGE));
		h.setElement(0, 0, dwdk);
		return h;
	}

	/**
	 * @param strainTensor
	 * @return
	 */
	private double getEquivalentStrain(Tensor strainTensor) {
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

	/** {@inheritDoc} */
	public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		Tensor strainEigenvalues = new Tensor(2);

		double eqvStrain = 0.0;
		// if (!((Boolean) previous.get(SLFOCMFixedEPTScalarDamageFilter.IS_DAMAGE)).booleanValue())
		// {

		 IMatrix aux = am.getActiveInternalVariablesTensor(e);
		 aux.trim(2, 2);
		 IEigenvalueDecomposition ievd = new IEigenvalueDecomposition(aux);
		 IMatrix values = ievd.getD();
				
		 strainEigenvalues = new Tensor(2);
		 strainEigenvalues.setTensor(values);
		 cv.put(SLFOCMFixedEPTScalarDamageFilter.STRAIN_EIGENVALUES, strainEigenvalues);
		 cv.put(SLFOCMFixedEPTScalarDamageFilter.LOCAL_STRAINS, strainEigenvalues);
		 IMatrix ev = new IMatrix(ievd.getV());
		 ev.transpose();
		 IMatrix transMatrix = am.getStrainTransformationMatrix(ev);

		// IMatrix aux = am.getActiveInternalVariablesTensor(e);
		// aux.trim(2, 2);
//		IMatrix values1 = this.getPrincipalValues(e);
//		Tensor strainEigenvalues1 = new Tensor(2);
//		strainEigenvalues1.setTensor(values1);
//		cv.put(SLFOCMFixedEPTScalarDamageFilter.STRAIN_EIGENVALUES, strainEigenvalues);
//		cv.put(SLFOCMFixedEPTScalarDamageFilter.LOCAL_STRAINS, strainEigenvalues);
//		IMatrix transMatrix1 = getStrainTransformationMatrix(getPrincipalDirection(e));
//		cv.put(SLFOCMFixedEPTScalarDamageFilter.TRANSFORMATION_MATRIX, transMatrix);
		
		eqvStrain = this.getEquivalentStrain(strainEigenvalues);
		cv.put(SLFOCMFixedEPTScalarDamageFilter.EQUIVALENT_STRAIN, eqvStrain);

		// Computing the crack limit
		double et = ((DamageMaterial) mat).getMaterialValues(DamageMaterial.KAPPA_0);

		// Checking if starts cracking
		if (Math.abs(et) - Math.abs(eqvStrain) < SLFOCMFixedEPTScalarDamageFilter.ZERO && eqvStrain > 0.0) {
			cv.put(SLFOCMFixedEPTScalarDamageFilter.IS_DAMAGE, new Boolean(true));
			previous.put(SLFOCMFixedEPTScalarDamageFilter.TRANSFORMATION_MATRIX, transMatrix);
		}

		// } else {
		// cv.put(SLFOCMFixedEPTScalarDamageFilter.TRANSFORMATION_MATRIX,
		// previous.get(SLFOCMFixedEPTScalarDamageFilter.TRANSFORMATION_MATRIX));
		//
		// // IMatrix values = r3.getD();
		// // IMatrix values = this.getPrincipalValues(e);
		// // strainEigenvalues.setTensor(values);
		// // cv.put(SLFOCMFixedEPTScalarDamageFilter.STRAIN_EIGENVALUES, strainEigenvalues);
		//
		// IMatrix lS;
		// lS = am.getActiveInternalVariablesTensor(((IMatrix)
		// cv.get(SmearedCrackingConstitutiveModel.TRANSFORMATION_MATRIX)).mul(e));
		// Tensor localStrain = new Tensor(2);
		// localStrain.setTensor(lS);
		//			
		// cv.put(SLFOCMFixedEPTScalarDamageFilter.LOCAL_STRAINS, localStrain);
		// cv.put(SLFOCMFixedEPTScalarDamageFilter.STRAIN_EIGENVALUES, localStrain);
		// eqvStrain = this.getEquivalentStrain(localStrain);
		// cv.put(SLFOCMFixedEPTScalarDamageFilter.EQUIVALENT_STRAIN, eqvStrain);
		// }

		// Computing the history variable.
		double preMaxStrain = (Double) previous.get(SLFOCMFixedEPTScalarDamageFilter.KAPPA);
		if (preMaxStrain <= eqvStrain) {
			cv.put(SLFOCMFixedEPTScalarDamageFilter.KAPPA, eqvStrain);
		} else {
			cv.put(SLFOCMFixedEPTScalarDamageFilter.KAPPA, preMaxStrain);
		}
		this.unLoadLaw(e, am, mat, cv, previous);
	}

	/**
	 * The method computes the unload law.
	 * @param eigenvalues strain eigenvalues.
	 * @param am analysis model.
	 * @param mat material.
	 * @param cv constitutive variables.
	 * @param previous constitutive variables.
	 */
	protected void unLoadLaw(IVector eigenvalues, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		double curEQVStrain = (Double) cv.get(SLFOCMFixedEPTScalarDamageFilter.EQUIVALENT_STRAIN);
		double evCur = curEQVStrain;
		double curSDAMAGE = 0.0;
		double curTDamage = 0.0;
		double prevSDAMAGE = (Double) previous.get(SLFOCMFixedEPTScalarDamageFilter.SDAMAGE);

		double k0 = ((DamageMaterial) mat).getMaterialValues(DamageMaterial.KAPPA_0);
		double kcur = (Double) cv.get(SLFOCMFixedEPTScalarDamageFilter.KAPPA);
		double kprev = (Double) previous.get(SLFOCMFixedEPTScalarDamageFilter.KAPPA);

		double f = evCur - kcur;
		double kp = kcur - kprev;
		double fp = f - ((Double) previous.get(SLFOCMFixedEPTScalarDamageFilter.LOADING_FUNCTION));

		if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
			// Elastic behavior
			cv.put(SLFOCMFixedEPTScalarDamageFilter.IS_LOADING, new Boolean(true));
			curSDAMAGE = 0.0;
			curTDamage = 0.0;
		} else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
			// Loading with damage
			cv.put(SLFOCMFixedEPTScalarDamageFilter.IS_LOADING, new Boolean(true));
			curSDAMAGE = ((DamageMaterial) mat).getDamageS(curEQVStrain);
			curTDamage = ((DamageMaterial) mat).getDamageT(curEQVStrain);
		} else if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
			// Unloading
			cv.put(SLFOCMFixedEPTScalarDamageFilter.IS_LOADING, new Boolean(false));
			curSDAMAGE = prevSDAMAGE;
			curTDamage = 0.0;
		} else if (f <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
			// Reloading
			cv.put(SLFOCMFixedEPTScalarDamageFilter.IS_LOADING, new Boolean(true));
			curSDAMAGE = prevSDAMAGE;
			curTDamage = 0.0;
		} else {
			System.out.println("Tilt");
		}

		cv.put(SLFOCMFixedEPTScalarDamageFilter.LOADING_FUNCTION, f);
		cv.put(SLFOCMFixedEPTScalarDamageFilter.SDAMAGE, curSDAMAGE);
		cv.put(SLFOCMFixedEPTScalarDamageFilter.TDAMAGE, curTDamage);
	}

	/** {@inheritDoc} */
	public int getNumberOfPreviousVariables() {
		return 9;
	}

	/** {@inheritDoc} */
	public int getNumberOfVariables() {
		return 9;
	}

	/** {@inheritDoc} */
	@Override
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
		int nIV = am.getNumberOfInternalVariables();

		cv.put(SLFOCMFixedEPTScalarDamageFilter.IS_LOADING, new Boolean(true));

		Tensor sEVp = new Tensor(2);
		previous.put(SLFOCMFixedEPTScalarDamageFilter.STRAIN_EIGENVALUES, sEVp);
		previous.put(SLFOCMFixedEPTScalarDamageFilter.LOCAL_STRAINS, sEVp);
		previous.put(SLFOCMFixedEPTScalarDamageFilter.EQUIVALENT_STRAIN, new Double(0.0));
		IMatrix itmp = new IMatrix(nIV, nIV);
		itmp.setIdentity();
		previous.put(SLFOCMFixedEPTScalarDamageFilter.TRANSFORMATION_MATRIX, itmp);
		previous.put(SLFOCMFixedEPTScalarDamageFilter.IS_DAMAGE, new Boolean(false));
		previous.put(SLFOCMFixedEPTScalarDamageFilter.SDAMAGE, new Double(0.0));
		previous.put(SLFOCMFixedEPTScalarDamageFilter.TDAMAGE, new Double(0.0));

		double k0 = ((DamageMaterial) mat).getMaterialValues(DamageMaterial.KAPPA_0);

		previous.put(SLFOCMFixedEPTScalarDamageFilter.LOADING_FUNCTION, new Double(0.0));
		previous.put(SLFOCMFixedEPTScalarDamageFilter.KAPPA, k0);

		Tensor sEVc = new Tensor(2);
		cv.put(SLFOCMFixedEPTScalarDamageFilter.STRAIN_EIGENVALUES, sEVc);
		cv.put(SLFOCMFixedEPTScalarDamageFilter.LOCAL_STRAINS, sEVc);
		cv.put(SLFOCMFixedEPTScalarDamageFilter.EQUIVALENT_STRAIN, new Double(0.0));
		IMatrix itmc = new IMatrix(nIV, nIV);
		itmc.setIdentity();
		cv.put(SLFOCMFixedEPTScalarDamageFilter.TRANSFORMATION_MATRIX, itmc);
		cv.put(SLFOCMFixedEPTScalarDamageFilter.SDAMAGE, new Double(0.0));
		cv.put(SLFOCMFixedEPTScalarDamageFilter.TDAMAGE, new Double(0.0));
		cv.put(SLFOCMFixedEPTScalarDamageFilter.IS_DAMAGE, new Boolean(false));

		cv.put(SLFOCMFixedEPTScalarDamageFilter.LOADING_FUNCTION, new Double(0.0));
		cv.put(SLFOCMFixedEPTScalarDamageFilter.KAPPA, k0);
	}

	/** {@inheritDoc} */
	@Override
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(SLFOCMFixedEPTScalarDamageFilter.STRAIN_EIGENVALUES, cv.get(SLFOCMFixedEPTScalarDamageFilter.STRAIN_EIGENVALUES));
		previous.put(SLFOCMFixedEPTScalarDamageFilter.LOCAL_STRAINS, cv.get(SLFOCMFixedEPTScalarDamageFilter.LOCAL_STRAINS));
		previous.put(SLFOCMFixedEPTScalarDamageFilter.EQUIVALENT_STRAIN, cv.get(SLFOCMFixedEPTScalarDamageFilter.EQUIVALENT_STRAIN));
		previous.put(SLFOCMFixedEPTScalarDamageFilter.TRANSFORMATION_MATRIX, cv.get(SLFOCMFixedEPTScalarDamageFilter.TRANSFORMATION_MATRIX));
		previous.put(SLFOCMFixedEPTScalarDamageFilter.IS_DAMAGE, cv.get(SLFOCMFixedEPTScalarDamageFilter.IS_DAMAGE));
		previous.put(SLFOCMFixedEPTScalarDamageFilter.SDAMAGE, cv.get(SLFOCMFixedEPTScalarDamageFilter.SDAMAGE));
		previous.put(SLFOCMFixedEPTScalarDamageFilter.TDAMAGE, cv.get(SLFOCMFixedEPTScalarDamageFilter.TDAMAGE));
		previous.put(SLFOCMFixedEPTScalarDamageFilter.LOADING_FUNCTION, cv.get(SLFOCMFixedEPTScalarDamageFilter.LOADING_FUNCTION));
		previous.put(SLFOCMFixedEPTScalarDamageFilter.KAPPA, cv.get(SLFOCMFixedEPTScalarDamageFilter.KAPPA));

	}

	public IMatrix getPrincipalValues(IVector s) {
		double ex = s.getElement(0);
		double ey = s.getElement(1);
		double exy = s.getElement(2) * 0.5;

		double em = (ex + ey) * 0.5;

		double p1 = Math.pow((ex - ey) * 0.5, 2);
		double p2 = exy * exy;
		double rr = Math.sqrt(p1 + p2);

		double e1 = em + rr;
		double e2 = em - rr;

		double[][] r = new double[3][3];
		r[0][0] = e1;
		r[1][1] = e2;

		IMatrix res = new IMatrix(r);
		return res;
	}

	public double getPrincipalDirection(IVector s) {
		double ex = s.getElement(0);
		double ey = s.getElement(1);
		double exy = s.getElement(2);
		double angle = 0.0;

		if (Math.abs(ex) < SLFOCMFixedEPTScalarDamageFilter.ZERO) {
			ex = 0.0;
		}
		if (Math.abs(ey) < SLFOCMFixedEPTScalarDamageFilter.ZERO) {
			ey = 0.0;
		}
		if (Math.abs(exy) < SLFOCMFixedEPTScalarDamageFilter.ZERO) {
			exy = 0.0;
		}

		if (exy > 0.0 && ex > ey) {
			angle = 0.5 * Math.atan(exy / (ex - ey));
		} else if (exy < 0.0 && ex > ey) {
			angle = -0.5 * Math.atan(exy / (ex - ey));
		} else if (exy > 0.0 && ex < ey) {
			angle = 0.5 * Math.atan(exy / (ex - ey));
		} else if (exy == 0.0 && ex < ey) {
			angle = 0.5 * Math.PI;
		} else if (exy == 0.0 && ex > ey) {
			angle = 0.0;
		} else if (exy == 0.0 && ex < ey) {
			angle = 0.5 * Math.PI;
		} else if (exy < 0.0 && ex < ey) {
			angle = -0.5 * Math.atan(exy / (ex - ey));
		}
		// else if (exy > 0.0 && ex == 0.0 && ey == 0.0) {
		// angle = 0.25 * Math.PI;
		// }else if (exy < 0.0 && ex == 0.0 && ey == 0.0) {
		// angle = -0.25 * Math.PI;
		// }

		return angle;
	}

	public IMatrix getStrainTransformationMatrix(double angle) {

		// .................[ ...c*c ..s*s .....s*c ]
		// transformation = [ ...s*s ..c*c ....-s*c ]
		// .................[ -2*s*c 2*s*c  c*c-s*s ]

		double c = Math.cos(angle);
		double s = Math.sin(angle);

		if (Math.abs(c) < SLFOCMFixedEPTScalarDamageFilter.ZERO) {
			c = 0.0;
		}
		if (Math.abs(s) < SLFOCMFixedEPTScalarDamageFilter.ZERO) {
			s = 0.0;
		}

		IMatrix te = new IMatrix(3, 3);
		te.setZero();
		te.setElement(0, 0, c * c);
		te.setElement(0, 1, s * s);
		te.setElement(0, 2, s * c);

		te.setElement(1, 0, s * s);
		te.setElement(1, 1, c * c);
		te.setElement(1, 2, -s * c);

		te.setElement(2, 0, -2 * c * s);
		te.setElement(2, 1, 2 * c * s);
		te.setElement(2, 2, c * c - s * s);

		return te;
	}

}
