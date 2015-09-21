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
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.MazarsMicropolarDamage;
import br.ufmg.dees.insane.util.eigenvalueSolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * A class representing the extention of the scalar Mazars' constitutive model 
 * to the micro-polar continuum theory.
 * 
 * @author Lapo Gori
 * @since September 2015
 */
public class SLFICMMicropolarMazars extends IsotropicConstitutiveModelFilter implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * The eigenvalues of the strain tensor <b>gamma</b>, a second-order 
	 * tensor with dimension 2.
	 */
	public static final String STRAIN_EIGENVALUES = "STRAIN_EIGENVALUES";
	
	/**
	 * The eigenvectors of the strain tensor <b>gamma</b>, a second-order 
	 * tensor with dimension 2.
	 */
	public static final String STRAIN_EIGENVECTORS = "STRAIN_EIGENVECTORS";

	/**
	 * The eigenvalues of the stress tensor <b>sigma</b>, a second-order 
	 * tensor with dimension 2.
	 */
	public static final String STRESS_EIGENVALUES = "STRESS_EIGENVALUES";

	public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";

	/**
	 * The generalized strain tensor <b>Gamma</b>, a second-order 
	 * order tensor with dimension 6.
	 */
	public static final String GENERALIZED_STRAIN_TENSOR = "GENERALIZED_STRAIN_TENSOR";

	/**
	 * The generalized stress tensor <b>Sigma</b>, a second-order 
	 * order tensor with dimension 6.
	 */
	public static final String GENERALIZED_STRESS_TENSOR = "GENERALIZED_STRESS_TENSOR";

	public static final String ALPHA_T = "ALPHA_S_T";

	public static final String ALPHA_C = "ALPHA_S_C";

	public static final String D_ALPHA_T = "ALPHA_T_T";

	public static final String D_ALPHA_C = "ALPHA_T_C";

	/** Constructs this Constitutive Model. */
	public SLFICMMicropolarMazars() {

	}

	/** {@inheritDoc} */
	public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor generalizedElasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
		Tensor generalizedStrainTensor = new Tensor(((Tensor) cv.get(SLFICMMicropolarMazars.GENERALIZED_STRAIN_TENSOR)));
		Tensor m = new Tensor(generalizedElasticTensor.cont(generalizedStrainTensor)); //ijklDOTkl replaced by cont
		m.scale(-1.0);
		return m;
	}

	/** {@inheritDoc} */
	public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		
		/*
		 * The representation in the local principal system of 
		 * the strain tensor gamma.
		 */
		Tensor gammaEigenvalues = (Tensor) cv.get(SLFICMMicropolarMazars.STRAIN_EIGENVALUES);
		
		/*
		 * The representation in the local principal system of 
		 * the strain tensor gamma, containing only the 
		 * positive parts of the eigenvalues.
		 */
		Tensor  pEv = this.getPositiveStrainsEigenvalues(gammaEigenvalues);
		IMatrix eigenVectors = (IMatrix) cv.get(SLFICMMicropolarMazars.STRAIN_EIGENVECTORS);
		double eqvs = (Double) cv.get(SLFICMMicropolarMazars.EQUIVALENT_STRAIN);
		Tensor n = new Tensor(2, 6);
		if (eqvs != 0) {
			double c = 1.0 / eqvs;
			Tensor rot = new Tensor(2, 3);
			/* The transformation matrix of the strain vector gamma, from the 
			 * global system to the local one
			 */
			IMatrix l = am.getStrainTransformationMatrix(eigenVectors, 1);
			l.transpose();
			IVector eg = l.mul(am.getActiveInternalVariablesVector(pEv.getTensor()));
			rot.setTensor(am.getActiveInternalVariablesTensor(eg));
			Tensor nA = rot.scale(c);
			n.setMicropolarSubTensor(nA, 1);
		}
		return n;
	}

	/** {@inheritDoc} */
	public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor h = new Tensor(0);
		double dwdk = ((Double) cv.get(SLFICMMicropolarMazars.TDAMAGE));
		h.setElement(0, 0, dwdk);
		return h;
	}

	/**
	 * @param strainEigenvalues strain tensor gamma in the local principal system
	 * @return eqv strain.
	 */
	protected double getEquivalentStrain(Tensor strainEigenvalues) {
		double es = 0.0;
		for (int i = 0; i < strainEigenvalues.getTensor().getNumCol(); i++) {
			double aux = strainEigenvalues.getTensor().getElement(i, i);
			if (aux > 0) {
				aux = Math.pow(strainEigenvalues.getTensor().getElement(i, i), 2);
			} else {
				aux = 0.0;
			}
			es += aux;
		}
		es = Math.sqrt(es);
		return es;
	}

	/**
	 * @param strainEigenvalues strain tensor gamma in the local principal system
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
	 * @param stress the stress tensor in the local principal system
	 * @param sign 1 or -1.
	 * @return tensor
	 */
	protected Tensor getDecomposedStress(Tensor stress, int sign) {
		Tensor decomposed = new Tensor(2, 3);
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
		double eqvs = (Double) cv.get(SLFICMMicropolarMazars.EQUIVALENT_STRAIN);
		if (eqvs != 0) {
			for (int i = 0; i < 3; i++) {
				alphaT += h.getElement(i) * (tStrains.getElement(i, i) * (tStrains.getElement(i, i) + cStrains.getElement(i, i))) * (1.0 / (eqvs * eqvs));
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
	protected double getAlphaTensionTangent(Tensor tStrains, Tensor cStrains, HashMap<Object, Object> cv) {
		double alphaTT = 0.0;
		IVector h = this.getActivationVector(tStrains, cStrains);
		double eqvs = (Double) cv.get(SLFICMMicropolarMazars.EQUIVALENT_STRAIN);
		if (eqvs != 0) {
			for (int i = 0; i < 3; i++) {
				alphaTT += h.getElement(i) * (tStrains.getElement(i, i) * (tStrains.getElement(i, i) + cStrains.getElement(i, i)));
			}
			alphaTT = (-2.0 / (eqvs * eqvs * eqvs)) * alphaTT;
		}

		return alphaTT;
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
		double eqvs = (Double) cv.get(SLFICMMicropolarMazars.EQUIVALENT_STRAIN);
		if (eqvs != 0) {
			for (int i = 0; i < 3; i++) {
				alphaC += h.getElement(i) * (cStrains.getElement(i, i) * (tStrains.getElement(i, i) + cStrains.getElement(i, i))) * (1.0 / (eqvs * eqvs));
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
	
		double alphaCT = 0.0;
		IVector h = this.getActivationVector(tStrains, cStrains);
		double eqvs = (Double) cv.get(SLFICMMicropolarMazars.EQUIVALENT_STRAIN);
		if (eqvs != 0) {
			for (int i = 0; i < 3; i++) {
				alphaCT += h.getElement(i) * (cStrains.getElement(i, i) * (tStrains.getElement(i, i) + cStrains.getElement(i, i)));
			}
		}
		alphaCT = (-2.0 / (eqvs * eqvs * eqvs)) * alphaCT;
		return alphaCT;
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

	/** {@inheritDoc} 
	 * @throws Exception */
	public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		
		//The generalized strain tensor
		Tensor generalizedStrainTensor = new Tensor(2, 6);
		IMatrix acv = am.getInternalVariablesTensor(e, mat.getPs());
		generalizedStrainTensor.setTensor(acv);
		cv.put(SLFICMMicropolarMazars.GENERALIZED_STRAIN_TENSOR, generalizedStrainTensor);

		//Eigenvalues decomposition of the strain tensor gamma
		Tensor strainEigenvalues = new Tensor(2, 3);
		IEigenvalueDecomposition r3 = new IEigenvalueDecomposition(generalizedStrainTensor.getMicropolarSubTensor(1).getTensor());
		IMatrix values = r3.getD();
		strainEigenvalues.setTensor(values);
		cv.put(SLFICMMicropolarMazars.STRAIN_EIGENVALUES, strainEigenvalues);
		
		IMatrix eigenvectors = new IMatrix(3, 3);
		eigenvectors = new IMatrix(r3.getV());
		eigenvectors.transpose();
		cv.put(SLFICMMicropolarMazars.STRAIN_EIGENVECTORS, eigenvectors);
		
		//Equivalent strain
		double eqvs = this.getEquivalentStrain(strainEigenvalues);
		cv.put(SLFICMMicropolarMazars.EQUIVALENT_STRAIN, eqvs);

		//The generalized stress tensor
		Tensor elasticTensor = this.getElasticTensor(am, mat, cv);
		Tensor generalizedStressTensor = elasticTensor.cont(generalizedStrainTensor);
		cv.put(SLFICMMicropolarMazars.GENERALIZED_STRESS_TENSOR, generalizedStressTensor);

		//The stress tensor and its decomposition
		Tensor principalStress = new Tensor(2, 3);
		principalStress = elasticTensor.getMicropolarSubTensor(1).cont(strainEigenvalues);
		cv.put(SLFICMMicropolarMazars.STRESS_EIGENVALUES, principalStress);

		Tensor positiveStress = getDecomposedStress(principalStress, 1);
		Tensor negativeStress = getDecomposedStress(principalStress, -1);

		Tensor compliance = new Tensor(am.getComplianceTensor(mat.getPs()));
		Tensor complianceA = compliance.getSubTensor1();
		Tensor tStrains = complianceA.cont(positiveStress);
		Tensor cStrains = complianceA.cont(negativeStress);
		
		double alphaT = this.getAlphaTension(tStrains, cStrains, cv);
		double dAlphaT = this.getAlphaTensionTangent(tStrains, cStrains, cv);
		if (alphaT > 1.0) {
			alphaT = 1.0;
			dAlphaT = 0.0;
		} else if (alphaT < 0) {
			alphaT = 0.0;
			dAlphaT = 0.0;
		}
		
		double alphaC = 1.0 - alphaT;
		double dAlphaC = -dAlphaT;
		
		cv.put(SLFICMMicropolarMazars.ALPHA_T, alphaT);
		cv.put(SLFICMMicropolarMazars.ALPHA_C, alphaC);
		cv.put(SLFICMMicropolarMazars.D_ALPHA_T, dAlphaT);
		cv.put(SLFICMMicropolarMazars.D_ALPHA_C, dAlphaC);

		// Computing the historical variable.
		double preMaxStrain = (Double) previous.get(SLFICMMicropolarMazars.KAPPA);
		if (preMaxStrain <= eqvs) {
			cv.put(SLFICMMicropolarMazars.KAPPA, eqvs);
		} else {
			cv.put(SLFICMMicropolarMazars.KAPPA, preMaxStrain);
		}
		this.unLoadLaw(e, am, mat, cv, previous);
	}

	/**
	 * The method computes the unload law.
	 * @param e strain eigenvalues.
	 * @param am analysis model.
	 * @param mat material.
	 * @param cv constitutive variables.
	 * @param previous constitutive variables.
	 */
	protected void unLoadLaw(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		double curEQVStrain = (Double) cv.get(SLFICMMicropolarMazars.EQUIVALENT_STRAIN);
		double curSDAMAGE = (Double) cv.get(SLFICMMicropolarMazars.SDAMAGE);
		double curTDAMAGE = (Double) cv.get(SLFICMMicropolarMazars.TDAMAGE);
		double prevSDAMAGE = (Double) previous.get(SLFICMMicropolarMazars.SDAMAGE);

		double dST = 0.0;
		double dSC = 0.0;
		double dTT = 0.0;
		double dTC = 0.0;
		double alphaTS = (Double) cv.get(SLFICMMicropolarMazars.ALPHA_T);
		double alphaCS = (Double) cv.get(SLFICMMicropolarMazars.ALPHA_C);

		double aT = mat.getMaterialValues(MazarsMicropolarDamage.ALPHA_T);
		double aC = mat.getMaterialValues(MazarsMicropolarDamage.ALPHA_C);
		double bT = mat.getMaterialValues(MazarsMicropolarDamage.BETHA_T);
		double bC = mat.getMaterialValues(MazarsMicropolarDamage.BETHA_C);
		double koT = mat.getMaterialValues(MazarsMicropolarDamage.KAPPA_0);
		double koC = koT;

		double k0 = ((MazarsMicropolarDamage) mat).getMaterialValues(MazarsMicropolarDamage.KAPPA_0);
		double kcur = (Double) cv.get(SLFICMMicropolarMazars.KAPPA);
		double kprev = (Double) previous.get(SLFICMMicropolarMazars.KAPPA);

		double f = curEQVStrain - kcur;
		double kp = kcur - kprev;
		double fp = f - ((Double) previous.get(SLFICMMicropolarMazars.LOADING_FUNCTION));

		if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
			// Elastic behavior
			curSDAMAGE = 0.0;
			curTDAMAGE = 0.0;
		} else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
			// Loading with damage
			dST = ((MazarsMicropolarDamage) mat).getDamageS(curEQVStrain, aT, bT, koT);
			dSC = ((MazarsMicropolarDamage) mat).getDamageS(curEQVStrain, aC, bC, koC);
			dTT = ((MazarsMicropolarDamage) mat).getDamageT(curEQVStrain, aT, bT, koT);
			dTC = ((MazarsMicropolarDamage) mat).getDamageT(curEQVStrain, aC, bC, koC);
			curSDAMAGE = alphaTS * dST + alphaCS * dSC;
			curTDAMAGE = alphaTS * dTT + alphaCS * dTC; //(ver Alvares,1993 pag.52-diss. mestrado USP S�o Carlos)
		} else if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
			// Unloading
			curSDAMAGE = prevSDAMAGE;
			curTDAMAGE = prevSDAMAGE;
		} else if (f <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
			// Reloading
			curSDAMAGE = prevSDAMAGE;
			curTDAMAGE = prevSDAMAGE;
		} else {
			dST = ((MazarsMicropolarDamage) mat).getDamageS(curEQVStrain, aT, bT, koT);
			dSC = ((MazarsMicropolarDamage) mat).getDamageS(curEQVStrain, aC, bC, koC);
			dTT = ((MazarsMicropolarDamage) mat).getDamageT(curEQVStrain, aT, bT, koT);
			dTC = ((MazarsMicropolarDamage) mat).getDamageT(curEQVStrain, aC, bC, koC);
			curSDAMAGE = alphaTS * dST + alphaCS * dSC;
			curTDAMAGE = alphaTS * dTT + alphaCS * dTC; //(ver Alvares,1993 pag.52-diss. mestrado USP S�o Carlos)
		}

		cv.put(SLFICMMicropolarMazars.LOADING_FUNCTION, f);
		cv.put(SLFICMMicropolarMazars.SDAMAGE, curSDAMAGE);
		cv.put(SLFICMMicropolarMazars.TDAMAGE, curTDAMAGE);
		
		double[] dv = new double[1];
		dv[0] = curSDAMAGE;
		IVector dam = new IVector(dv);
		cv.put(Degeneration.DAMAGE_VALUES, dam);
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
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
		previous.put(SLFICMMicropolarMazars.EQUIVALENT_STRAIN, new Double(0.0));
		previous.put(SLFICMMicropolarMazars.SDAMAGE, new Double(0.0));
		previous.put(SLFICMMicropolarMazars.TDAMAGE, new Double(0.0));
		//Tensor strp = new Tensor(2);
		previous.put(SLFICMMicropolarMazars.GENERALIZED_STRAIN_TENSOR, new Tensor(2, 6));
		previous.put(SLFICMMicropolarMazars.GENERALIZED_STRESS_TENSOR, new Tensor(2, 6));
		previous.put(SLFICMMicropolarMazars.STRAIN_EIGENVALUES, new Tensor(2, 3));
		previous.put(SLFICMMicropolarMazars.STRESS_EIGENVALUES, new Tensor(2, 3));
		previous.put(SLFICMMicropolarMazars.STRAIN_EIGENVECTORS, new IMatrix(3, 3));

		previous.put(SLFICMMicropolarMazars.ALPHA_T, 0.0);
		previous.put(SLFICMMicropolarMazars.ALPHA_C, 0.0);
		previous.put(SLFICMMicropolarMazars.D_ALPHA_T, 0.0);
		previous.put(SLFICMMicropolarMazars.D_ALPHA_C, 0.0);

		previous.put(SLFICMMicropolarMazars.LOADING_FUNCTION, new Double(0.0));
		double k0 = ((MazarsMicropolarDamage) mat).getMaterialValues(MazarsMicropolarDamage.KAPPA_0);
		previous.put(SLFICMMicropolarMazars.KAPPA, k0);

		cv.put(SLFICMMicropolarMazars.EQUIVALENT_STRAIN, new Double(0.0));
		cv.put(SLFICMMicropolarMazars.SDAMAGE, new Double(0.0));
		cv.put(SLFICMMicropolarMazars.TDAMAGE, new Double(0.0));
		//Tensor strcv = new Tensor(2);
		cv.put(SLFICMMicropolarMazars.GENERALIZED_STRAIN_TENSOR, new Tensor(2, 6));
		cv.put(SLFICMMicropolarMazars.GENERALIZED_STRESS_TENSOR, new Tensor(2, 6));
		cv.put(SLFICMMicropolarMazars.STRAIN_EIGENVALUES, new Tensor(2, 3));
		cv.put(SLFICMMicropolarMazars.STRESS_EIGENVALUES, new Tensor(2, 3));
		cv.put(SLFICMMicropolarMazars.STRAIN_EIGENVECTORS, new IMatrix(3, 3));

		cv.put(SLFICMMicropolarMazars.ALPHA_T, 0.0);
		cv.put(SLFICMMicropolarMazars.ALPHA_C, 0.0);
		cv.put(SLFICMMicropolarMazars.D_ALPHA_T, 0.0);
		cv.put(SLFICMMicropolarMazars.D_ALPHA_C, 0.0);

		cv.put(SLFICMMicropolarMazars.LOADING_FUNCTION, new Double(0.0));
		cv.put(SLFICMMicropolarMazars.KAPPA, k0);

		cv.put(Degeneration.IVAR, new IVector(am.getInternalVariablesLabels().length));
		cv.put(Degeneration.DIVAR, new IVector(am.getDualInternalVariablesLabels().length));
		cv.put(Degeneration.DAMAGE_VALUES, new IVector(1));
	}

	/** {@inheritDoc} */
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(SLFICMMicropolarMazars.EQUIVALENT_STRAIN, cv.get(SLFICMMicropolarMazars.EQUIVALENT_STRAIN));
		previous.put(SLFICMMicropolarMazars.SDAMAGE, cv.get(SLFICMMicropolarMazars.SDAMAGE));
		previous.put(SLFICMMicropolarMazars.TDAMAGE, cv.get(SLFICMMicropolarMazars.TDAMAGE));
		previous.put(SLFICMMicropolarMazars.STRAIN_EIGENVALUES, cv.get(SLFICMMicropolarMazars.STRAIN_EIGENVALUES));
		previous.put(SLFICMMicropolarMazars.STRAIN_EIGENVECTORS, cv.get(SLFICMMicropolarMazars.STRAIN_EIGENVECTORS));
		previous.put(SLFICMMicropolarMazars.STRESS_EIGENVALUES, cv.get(SLFICMMicropolarMazars.STRESS_EIGENVALUES));
		previous.put(SLFICMMicropolarMazars.GENERALIZED_STRAIN_TENSOR, cv.get(SLFICMMicropolarMazars.GENERALIZED_STRAIN_TENSOR));
		previous.put(SLFICMMicropolarMazars.GENERALIZED_STRESS_TENSOR, cv.get(SLFICMMicropolarMazars.GENERALIZED_STRESS_TENSOR));
		previous.put(SLFICMMicropolarMazars.LOADING_FUNCTION, cv.get(SLFICMMicropolarMazars.LOADING_FUNCTION));
		previous.put(SLFICMMicropolarMazars.KAPPA, cv.get(SLFICMMicropolarMazars.KAPPA));
	}

//	/**
//	 * @param e vector.
//	 * @param am am
//	 * @param mat mat
//	 * @param cv cv
//	 * @param previous pr
//	 * @return vector
//	 */
//	@SuppressWarnings("unchecked")
//	public IVector computeNonLocalVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
//		ArrayList<IPoint3d> points = new ArrayList<IPoint3d>();
//		ArrayList<Object> values = new ArrayList<Object>();
//		ArrayList<Object> weights = new ArrayList<Object>();
//		ArrayList<Degeneration> degenerations = (ArrayList<Degeneration>) cv.get(Degeneration.DOMAIN);
//		for (int i = 0; i < degenerations.size(); i++) {
//			Degeneration dg = degenerations.get(i);
//			points.add(i, dg.getRepresentation().getCartesianCoords());
//			IVector nlv = new IVector((IVector) dg.getRepresentation().getConstitutiveVariables(Degeneration.STRAINS_FOR_NON_LOCAL_VARIABLE));
//			values.add(i, nlv);
//			double w = (Double) dg.getRepresentation().getConstitutiveVariables(Degeneration.W);
//			double j = (Double) dg.getRepresentation().getConstitutiveVariables(Degeneration.J);
//			weights.add(i, w * j);
//		}
//		SpatialAverage nlocal = new SpatialAverage();
//		nlocal.setPoints(points);
//		nlocal.setValues(values);
//		nlocal.setWeight(weights);
//		nlocal.setOrigin((IPoint3d) cv.get(Degeneration.ORIGIN));
//		DistributionFunction alpha = (DistributionFunction) cv.get(Degeneration.ALPHA);
//		nlocal.setDistributionFunction(alpha);
//		IVector enl = nlocal.getSpatialAverageVector();
//
//		return enl;
//	}

}
