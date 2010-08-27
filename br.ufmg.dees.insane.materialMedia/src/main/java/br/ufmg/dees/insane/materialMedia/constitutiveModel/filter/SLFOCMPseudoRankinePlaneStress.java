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
import br.ufmg.dees.insane.materialMedia.material.Damagable;
import br.ufmg.dees.insane.materialMedia.material.FractureMechanicsBasedMaterials;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.PseudoRankineDamage;
import br.ufmg.dees.insane.util.eigenvalueSolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * This class represents a Pseudo-Rankine constitutive model. '
 * @author Samuel Silva Penna
 * @since 21/07/2010
 */
public class SLFOCMPseudoRankinePlaneStress extends OrthotropicConstitutiveModelFilter implements Serializable {

	private static final long serialVersionUID = 1L;

	public static final String INTEGRITY_TENSOR = "INTEGRITY_TENSOR";

	public static final String STRAIN_EIGENVALUES = "STRAIN_EIGENVALUES";

	public static final String STRESS_EIGENVALUES = "STRESS_EIGENVALUES";
	
	public static final String EFF_STRAIN_EIGENVALUES = "EFF_STRAIN_EIGENVALUES";

	public static final String EFF_STRESS_EIGENVALUES = "EFF_STRESS_EIGENVALUES";

	public static final String TRANSFORMATION_MATRIX = "TRANSFORMATION_MATRIX";

	public static final String THERMODYNAMIC_FORCES = "THERMODYNAMIC_FORCES";

	public static final String HARDENING_SOFTENING_VAR = "HARDENING_SOFTENING_VAR";
	
	public static final String HARDENING_SOFTENING_MOD = "HARDENING_SOFTENING_MOD";

	public static final String HISTORICAL_VAR = "HISTORICAL_VAR";

	public static final String SURFACE_FUNCTION = "SURFACE_FUNCTION";
	
	/** Constructs this Constitutive Model. */
	public SLFOCMPseudoRankinePlaneStress() {

	}
		
	/** {@inheritDoc} */
	public Tensor getSecantTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor i = (Tensor) cv.get(SLFOCMPseudoRankinePlaneStress.INTEGRITY_TENSOR);
		double fi1 = i.getElement(0, 0);
		double fi2 = i.getElement(1, 1);
		double e0 = mat.getMaterialValues(PseudoRankineDamage.ELASTICITY);
		double v = mat.getMaterialValues(PseudoRankineDamage.POISSON);
		double coef = e0 / (1.0 - (v * v));
		Tensor secantTensor = new Tensor(4);
		secantTensor.setElement(0, 0, fi1 * fi1 * coef);
		secantTensor.setElement(1, 1, fi1 * fi2 * v * coef);
		secantTensor.setElement(3, 3, fi2 * fi1 * v * coef);
		secantTensor.setElement(4, 4,  fi2 * fi2 * coef);
		
		double g0 = (e0) / (2.0 * (1.0 + v));
		double g12 = 2.0*fi1*g0;
		double betha = mat.getMaterialValues(FractureMechanicsBasedMaterials.BTH);
		if(g12<g0*betha){
			g12 = g0*betha;
		}
		
		secantTensor.setElement(0, 4, g12);
		return secantTensor;
	}

	/** {@inheritDoc} */
	public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor m = this.getStiffnessInelasticGrad(am, mat, cv);
		return m;
	}

	/** {@inheritDoc} */
	public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor n = this.getStiffnessInelasticGrad(am, mat, cv);
		return n;
	}

	/** {@inheritDoc} */
	public Tensor getStiffnessInelasticGrad(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		//gradiente inelastico n, m em tensao.
		double e0 = mat.getMaterialValues(PseudoRankineDamage.ELASTICITY);
		double v = mat.getMaterialValues(PseudoRankineDamage.POISSON);
	
		Tensor i = (Tensor) cv.get(SLFOCMPseudoRankinePlaneStress.INTEGRITY_TENSOR);
		double fi1 = i.getElement(0, 0);
		double fi2 = i.getElement(1, 1);
		
		double dE1111dL11 = (2.0 * fi1 * fi1 * e0) / (1.0 - (v * v));
		double dE1122dL11 = (fi1 * fi2 * v * e0) / (2.0 * (1.0 - (v * v)));
		double dE2211dL11 = dE1122dL11;
		double dE1212dL11 = (fi1 * fi2 * e0) / (4.0 * (1.0 + v));
		
		double dE1122dL22 = dE1122dL11;
		double dE2211dL22 = dE1122dL11;
		double dE2222dL22 = (2.0 * fi2 * fi2 * e0) / (1.0 - (v * v));
		double dE1212dL22 = dE1212dL11;
		
		double dE1112dL12 = (fi1 * fi1 * Math.sqrt(fi2) * e0) / (4.0 * (1.0 - (v * v)));
		double dE2212dL12 = (fi2 * fi2 * Math.sqrt(fi1) * e0) / (4.0 * (1.0 - (v * v)));
		double dE1211dL12 = dE1112dL12;
		double dE1222dL12 = dE1112dL12;
	
		Tensor dEdL = new Tensor(6);
		dEdL.setElement(0, 0, dE1111dL11);
		dEdL.setElement(1, 1, dE1122dL11);
		dEdL.setElement(3, 3, dE2211dL11);
		dEdL.setElement(0, 4, dE1212dL11);

		dEdL.setElement(9, 9, dE1122dL22);
		dEdL.setElement(10, 10, dE2211dL22);
		dEdL.setElement(12, 12, dE2222dL22);
		dEdL.setElement(9, 13, dE1212dL22);
		
		dEdL.setElement(0, 19, dE1112dL12);
		dEdL.setElement(3, 22, dE2212dL12);
		dEdL.setElement(0, 21, dE1211dL12);
		dEdL.setElement(1, 22, dE1222dL12);
		
		Tensor fGrad = this.getFGrad(am, mat, cv);
		Tensor aux = fGrad.nmDOTnmijkl(dEdL);

		Tensor str = (Tensor) cv.get(SLFOCMPseudoRankinePlaneStress.EFF_STRAIN_EIGENVALUES);
		Tensor m = aux.ijklDOTkl(str);

		return m;
	}
	
	private Tensor getFGrad(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor y = (Tensor) cv.get(SLFOCMPseudoRankinePlaneStress.THERMODYNAMIC_FORCES);
		double y1 = y.getElement(0, 0);
		double y2 = y.getElement(1, 1);
		double y3 = y.getElement(2, 2);
		double b = mat.getMaterialValues(PseudoRankineDamage.SURFACE_SHAPE);
		double denom = Math.pow(Math.pow(y1, b + 1.0) + Math.pow(y2, b + 1.0) + Math.pow(y3, b + 1.0), b / (b + 1.0));

		Tensor fGrad = new Tensor(2);
		if (denom != 0) {
			fGrad.setElement(0, 0, Math.pow(y1, b) / denom);
			fGrad.setElement(1, 1, Math.pow(y2, b) / denom);
			fGrad.setElement(2, 2, Math.pow(y3, b) / denom);
		}

		return fGrad;
	}

	/** {@inheritDoc} */
	public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		return (Tensor)cv.get(SLFOCMPseudoRankinePlaneStress.HARDENING_SOFTENING_MOD);
	}
	
	/** {@inheritDoc} */
	public Tensor computeHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor n = this.getFGrad(am, mat, cv);
		Tensor m = this.getFGrad(am, mat, cv);
		Tensor dYdL = this.getDYDL(am, mat, cv);
		Tensor aux = dYdL.ijklDOTkl(m);
		double f1 = (n.ijDOTij(aux)).getElement(0, 0);
		
//		Tensor strains = (Tensor) cv.get(SLFOCMPseudoRankinePlaneStress.EFF_STRAIN_EIGENVALUES);
//		Tensor stress = (Tensor) cv.get(SLFOCMPseudoRankinePlaneStress.EFF_STRESS_EIGENVALUES);
//		double e0 = mat.getMaterialValues(PseudoRankineDamage.ELASTICITY);
//		double v = mat.getMaterialValues(PseudoRankineDamage.POISSON);
//		double c0 = v*e0/(1.0-(v*v));
//		double g0 = e0/(2.0*(1.0+v));
//		double f2 = (1.0/4.0)*( stress.getElement(0, 0)*strains.getElement(0, 0)+(c0+2.0*g0)*
//				(strains.getElement(0, 0)*strains.getElement(0, 0))   );
				
		double dr = getDerivedHistoryFactor(am, mat, cv);
		
		Tensor h = new Tensor(0);
		double dwdk = dr -f1;
		
		System.out.print("f1: "+f1);
		System.out.print(" dr: "+dr);
		System.out.println(" dwdk: "+dwdk);
		
		if (dwdk == 0.0) {
			h.setElement(0, 0, 0.0);
		} else {
			h.setElement(0, 0, 1.0/dwdk);
			System.out.println("" + h.getElement(0, 0));
		}
		
		return h;
	}

	private Tensor getDYDL(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor dydw = this.getDYDW(am, mat, cv);
		double dydw1111 = dydw.getElement(0, 0);
		double dydw1122 = dydw.getElement(1, 1);
		double dydw2211 = dydw.getElement(3, 3);
		double dydw2222 = dydw.getElement(4, 4);
		double dydw1212 = dydw.getElement(0, 4);

		Tensor dwdl = this.getDWDL(am, mat, cv);
		double dwdl1111 = dwdl.getElement(0, 0);
		double dwdl1122 = dwdl.getElement(1, 1);
		double dwdl2211 = dwdl.getElement(3, 3);
		double dwdl2222 = dwdl.getElement(4, 4);
		double dwdl1212 = dwdl.getElement(0, 4);
				
		Tensor dYdL = new Tensor(4);
		dYdL.setElement(0, 0, dydw1111 * dwdl1111 + dydw1122 * dwdl2211);
		dYdL.setElement(1, 1, dydw1111 * dwdl1122 + dydw1122 * dwdl2222);
		dYdL.setElement(3, 3, dydw2211 * dwdl1111 + dydw2222 * dwdl2211);
		dYdL.setElement(4, 4, dydw2211 * dwdl1122 + dydw2222 * dwdl2222);
		dYdL.setElement(0, 4, dydw1212 * dwdl1212);

		return dYdL;
	}

	private Tensor getDYDW(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor str = (Tensor) cv.get(SLFOCMPseudoRankinePlaneStress.STRAIN_EIGENVALUES);
		double s11 = str.getElement(0, 0);
		double s22 = str.getElement(1, 1);

		Tensor integrity = (Tensor) cv.get(SLFOCMPseudoRankinePlaneStress.INTEGRITY_TENSOR);
		double w11 = Math.sqrt(1.0/integrity.getElement(0, 0));
		double w22 = Math.sqrt(1.0/integrity.getElement(1, 1));

		double e0 = mat.getMaterialValues(PseudoRankineDamage.ELASTICITY);
		double v = mat.getMaterialValues(PseudoRankineDamage.POISSON);
		double c0 = (v*e0)/(1.0-(v*v));
		double g0 = e0/(2.0*(1.0+v));

		double skk = str.getElement(0, 0) + str.getElement(1, 1) + str.getElement(2, 2);

		double dwdy1111 = c0/4.0 * (2.0 * (s11 * w11 + w11 * s11) * s11 + skk * ((w11 + w11) * s11 + (w11 + w11) * s11)) 
							+ (g0/2.0) * ((w11 + w11) * (s11 * s11) + s11 * (w11 * s11 + w11 * s11) + (w11 + w11) * (s11 * s11) + s11 * (w11 * s11 + w11 * s11));
		double dwdy1122 = c0/4.0 * (2.0 * (s22 * w22 + w22 * s22) * s11);
		double dwdy2211 = c0/4.0 * (2.0 * (s11 * w11 + w11 * s11) * s22);
		double dwdy2222 = c0/4.0 * (2.0 * (s22 * w22 + w22 * s22) * s22 + skk * ((w22 + w22) * s22 + (w22 + w22) * s22)) 
							+ (g0/2.0) * ((w22 + w22) * (s22 * s22) + s22 * (w22 * s22 + w22 * s22) + (w22 + w22) * (s22 * s22) + s22 * (w22 * s22 + w22 * s22));
		double dwdy1212 = c0/4.0 * (skk * ((w22) * s22 + (w11) * s11)) 
							+ (g0/2.0) * ( (w22)*(s22*s22) + (s11)*(w11) +(w11)*(s11*s11) + (s22)*(w22));
		
		Tensor dydw = new Tensor(4);
		dydw.setElement(0, 0, dwdy1111);
		dydw.setElement(1, 1, dwdy1122);
		dydw.setElement(3, 3, dwdy2211);
		dydw.setElement(4, 4, dwdy2222);
		dydw.setElement(0, 4, dwdy1212);

		return dydw;
	}

	private Tensor getDWDL(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor integrity = (Tensor) cv.get(SLFOCMPseudoRankinePlaneStress.INTEGRITY_TENSOR);
		double w11 = Math.sqrt(1.0/integrity.getElement(0, 0));
		double w22 = Math.sqrt(1.0/integrity.getElement(1, 1));

		double dWdL1111 = -(1.0 / 8.0) * (1.0/(w11 + w11))*(1.0+1.0)*(1.0*1.0);
		double dWdL2222 = -(1.0 / 8.0) * (1.0/(w22 + w22))*(1.0+1.0)*(1.0*1.0);
		double dWdL1212 = -(1.0/8.0)*((1.0/(w11+w22))*(1.0)*(1.0) + (1.0/(w11+w22))*(1.0)*(1.0));

		Tensor dWdL = new Tensor(4);
		dWdL.setElement(0, 0, dWdL1111);
		dWdL.setElement(4, 4, dWdL2222);
		dWdL.setElement(0, 4, dWdL1212);

		return dWdL;
	}
	
	private Tensor getIntegrityTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor i = new Tensor(2);
		Tensor strains = (Tensor) cv.get(SLFOCMPseudoRankinePlaneStress.STRAIN_EIGENVALUES);
		double fi1 = 1.0 - ((Damagable) mat).getDamageS(strains.getElement(0, 0));
		double fi2 = 1.0 - ((Damagable) mat).getDamageS(strains.getElement(1, 1));
		double fi3 = 1.0 - ((Damagable) mat).getDamageS(strains.getElement(2, 2));
		i.setElement(0, 0, fi1);
		i.setElement(1, 1, fi2);
		i.setElement(2, 2, fi3);
		return i;
	}

	private Tensor getEffectiveStrains(AnalysisModel am, Material mat, HashMap<Object, Object> cv){
		Tensor integrity = (Tensor) cv.get(SLFOCMPseudoRankinePlaneStress.INTEGRITY_TENSOR);
		double fi1 = integrity.getElement(0, 0);
		double fi2 = integrity.getElement(1, 1);
		//double fi3 = integrity.getElement(2, 2);
		
		Tensor alpha = new Tensor(4);
		alpha.setElement(0, 0, fi1);
		alpha.setElement(4, 4, fi2);
		alpha.setElement(0, 4, Math.sqrt(fi1*fi2));
		
		Tensor strain = (Tensor) cv.get(SLFOCMPseudoRankinePlaneStress.STRAIN_EIGENVALUES);
		Tensor effStrain = alpha.ijklDOTkl(strain);
		
		return effStrain;
	}
	
	/** {@inheritDoc} */
	public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		Tensor strainTensor = new Tensor(2);
		strainTensor.setTensor(am.getActiveInternalVariablesTensor(e));

		Tensor strainEigenvalues = new Tensor(2);
		IMatrix aux = strainTensor.getTensor();
		aux.trim(2, 2);
		IEigenvalueDecomposition ev = new IEigenvalueDecomposition(aux);
		IMatrix values = ev.getD();
		for (int i = 0; i < values.getNumRow(); i++) {
			for (int j = 0; j < values.getNumCol(); j++) {
				strainEigenvalues.setElement(i, j, values.getElement(i, j));
			}
		}
		cv.put(SLFOCMPseudoRankinePlaneStress.STRAIN_EIGENVALUES, strainEigenvalues);

		Tensor integrity = this.getIntegrityTensor(am, mat, cv);

		Tensor effStrain = this.getEffectiveStrains(am, mat, cv);
		cv.put(SLFOCMPseudoRankinePlaneStress.EFF_STRAIN_EIGENVALUES, effStrain);

		IMatrix eigenvectors = new IMatrix(ev.getV());
		eigenvectors.transpose();
		IMatrix transMatrix = am.getStrainTransformationMatrix(eigenvectors);
		cv.put(SLFOCMPseudoRankinePlaneStress.TRANSFORMATION_MATRIX, transMatrix);

		Tensor stress = this.getSecantTensor(am, mat, cv).ijklDOTkl(strainEigenvalues);
		cv.put(SLFOCMPseudoRankinePlaneStress.STRESS_EIGENVALUES, stress);

		Tensor effStress = this.getElasticTensor(am, mat, cv).ijklDOTkl(effStrain);
		cv.put(SLFOCMPseudoRankinePlaneStress.EFF_STRESS_EIGENVALUES, effStress);

		Tensor ymod = this.getYMod(am, mat, cv);
		cv.put(SLFOCMPseudoRankinePlaneStress.THERMODYNAMIC_FORCES, ymod);

		double sf = this.getSurfaceFunction(am, mat, cv);
		cv.put(SLFOCMPseudoRankinePlaneStress.SURFACE_FUNCTION, sf);

		double fi1 = integrity.getElement(0, 0);
		double fi2 = integrity.getElement(1, 1);
		double fi3 = integrity.getElement(2, 2);
		double l = (1.0 / 3.0) * (Math.log((fi1) * (fi1)) 
				+ Math.log((fi2) * (fi2)) 
				+ Math.log((fi3) * (fi3)));
		cv.put(SLFOCMPseudoRankinePlaneStress.HARDENING_SOFTENING_VAR, l);
		double r = this.getHistoryFactor(am, mat, cv);
		cv.put(SLFOCMPseudoRankinePlaneStress.HISTORICAL_VAR, r);

		this.unLoadLaw(e, am, mat, cv, previous);
	}

	/**
	 * @param tensor
	 * @return
	 */
	private Tensor getPositiveTensor(Tensor tensor) {
		Tensor aux = new Tensor(2);
		for (int i = 0; i < aux.getTensor().getNumRow(); i++) {
			for (int j = 0; j < aux.getTensor().getNumCol(); j++) {
				double v = tensor.getElement(i, j);
				if (v > 0) {
					aux.setElement(i, j, v);
				}
			}
		}
		return aux;
	}

	private Tensor getYMod(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor r = new Tensor(2);
		Tensor stress = this.getPositiveTensor((Tensor) cv.get(SLFOCMPseudoRankinePlaneStress.EFF_STRESS_EIGENVALUES));
		Tensor strains = this.getPositiveTensor((Tensor) cv.get(SLFOCMPseudoRankinePlaneStress.EFF_STRAIN_EIGENVALUES));
		r.setElement(0, 0, 0.5 * stress.getElement(0, 0) * strains.getElement(0, 0));
		r.setElement(1, 1, 0.5 * stress.getElement(1, 1) * strains.getElement(1, 1));
		r.setElement(2, 2, 0.5 * stress.getElement(2, 2) * strains.getElement(2, 2));
		return r;
	}

	private double getSurfaceFunction(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor ymod = (Tensor) cv.get(SLFOCMPseudoRankinePlaneStress.THERMODYNAMIC_FORCES);
		double b = mat.getMaterialValues(PseudoRankineDamage.SURFACE_SHAPE);
		double a = Math.pow(ymod.getElement(0, 0), b + 1.0) + Math.pow(ymod.getElement(1, 1), b + 1.0) + Math.pow(ymod.getElement(2, 2), b + 1.0);
		double f = Math.pow(a, 1.0 / (b + 1.0));
		return f;
	}

	private double getHistoryFactor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		double b = mat.getMaterialValues(PseudoRankineDamage.SURFACE_SHAPE);
		double lhs = (Double) cv.get(SLFOCMPseudoRankinePlaneStress.HARDENING_SOFTENING_VAR);
		double r0 = mat.getMaterialValues(PseudoRankineDamage.R_0).doubleValue();
		double gf = mat.getMaterialValues(FractureMechanicsBasedMaterials.GF).doubleValue();
		double gft = r0 + gf;
		double k = 0;
		if (b == 0) {
			k = r0 / (3.0 * gft);
		} else if (b > 0) {
			k = r0 / gft;
		}
		double r = r0 * Math.exp(-3.0 * k * lhs);
		return r;
	}

	private double getDerivedHistoryFactor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		double b = mat.getMaterialValues(PseudoRankineDamage.SURFACE_SHAPE);
		double lhs = (Double) cv.get(SLFOCMPseudoRankinePlaneStress.HARDENING_SOFTENING_VAR);
		double r0 = mat.getMaterialValues(PseudoRankineDamage.R_0).doubleValue();
		double gf = mat.getMaterialValues(FractureMechanicsBasedMaterials.GF).doubleValue();
		double gft = r0 + gf;
		double k = 0;
		if (b == 0) {
			k = r0 / (3.0 * gft);
		} else if (b > 0) {
			k = r0 / gft;
		}
		
		Tensor i = (Tensor)cv.get(SLFOCMPseudoRankinePlaneStress.INTEGRITY_TENSOR);
		double f1 = i.getElement(0, 0);
		double f2 = i.getElement(1, 1);
		double f3 = i.getElement(2, 2);
		Tensor strains = (Tensor)cv.get(SLFOCMPseudoRankinePlaneStress.STRAIN_EIGENVALUES);
		double df1 = ((Damagable)mat).getDamageT(strains.getElement(0, 0));
		double df2 = ((Damagable)mat).getDamageT(strains.getElement(1, 1));
		double df3 = ((Damagable)mat).getDamageT(strains.getElement(2, 2));
//		
//		Tensor vol = new Tensor(2);
//		vol.setElement(0, 0, -3.0*k*r0*(Math.exp(-3.0*k*lhs)));
//		vol.setElement(1, 1, -3.0*k*r0*(Math.exp(-3.0*k*lhs)));
//		vol.setElement(2, 2, -3.0*k*r0*(Math.exp(-3.0*k*lhs)));
//		Tensor dL = new Tensor(4);
//		dL.setElement(0, 0, (2.0/3.0)*f1);
//		dL.setElement(4, 4, (2.0/3.0)*f2);
//		dL.setElement(8, 8, (2.0/3.0)*f3);
//		Tensor damT = new Tensor(4);
//		damT.setElement(0, 0, df1);
//		damT.setElement(4, 4, df2);
//		damT.setElement(8, 8, df3);
//		Tensor m  = this.getFGrad(am, mat, cv);
//		double dr = (vol.ijDOTij((dL.ijklDOTkl((damT.ijklDOTkl(m)))))).getElement(0, 0);
				
		Tensor vol = new Tensor(2);
		vol.setElement(0, 0, -3.0*k*r0*(Math.exp(-3.0*k*lhs))*(2.0/f1)*(1.0/(3.0))*df1);
		vol.setElement(1, 1, -3.0*k*r0*(Math.exp(-3.0*k*lhs))*(2.0/f2)*(1.0/(3.0))*df2);
		vol.setElement(2, 2, -3.0*k*r0*(Math.exp(-3.0*k*lhs))*(2.0/f3)*(1.0/(3.0))*df3);
		double dr = vol.ijDOTij(this.getFGrad(am, mat, cv)).getElement(0, 0);
		
//		Tensor vol = new Tensor(2);
//		vol.setElement(0, 0, -3.0*k*r0*(Math.exp(-3.0*k*lhs))*(2.0/f1)*(1.0/(3.0)));
//		vol.setElement(1, 1, -3.0*k*r0*(Math.exp(-3.0*k*lhs))*(2.0/f2)*(1.0/(3.0)));
//		vol.setElement(2, 2, -3.0*k*r0*(Math.exp(-3.0*k*lhs))*(2.0/f3)*(1.0/(3.0)));
//		double dr = vol.ijDOTij(this.getFGrad(am, mat, cv)).getElement(0, 0);
		
//		Tensor vol = new Tensor(2);
//		vol.setElement(0, 0, -3.0*k*r0*(Math.exp(-3.0*k*lhs))*(2.0/(3.0))*df1);
//		vol.setElement(1, 1, -3.0*k*r0*(Math.exp(-3.0*k*lhs))*(2.0/(3.0))*df2);
//		vol.setElement(2, 2, -3.0*k*r0*(Math.exp(-3.0*k*lhs))*(2.0/(3.0))*df3);
//		double dr = vol.ijDOTij(this.getFGrad(am, mat, cv)).getElement(0, 0);
		
//		Tensor vol = new Tensor(2);
//		vol.setElement(0, 0, -3.0*k*r0*(Math.exp(-3.0*k*lhs))*(1.0/(3.0)));
//		vol.setElement(1, 1, -3.0*k*r0*(Math.exp(-3.0*k*lhs))*(1.0/(3.0)));
//		vol.setElement(2, 2, -3.0*k*r0*(Math.exp(-3.0*k*lhs))*(1.0/(3.0)));
//		double dr = vol.ijDOTij(this.getFGrad(am, mat, cv)).getElement(0, 0);
		
		return dr;
	}
	
	/**
	 * The method computes the unload law.
	 * @param eigenvalues strain eigenvalues.
	 * @param am analysis model.
	 * @param mat material.
	 * @param cv constitutive variables.
	 * @param previous constitutive variables.
	 */
	protected void unLoadLaw(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		double curSF = (Double) cv.get(SLFOCMPseudoRankinePlaneStress.SURFACE_FUNCTION);

		double k0 = mat.getMaterialValues(PseudoRankineDamage.R_0).doubleValue();
		double kcur = (Double) cv.get(SLFOCMPseudoRankinePlaneStress.HISTORICAL_VAR);
		double kprev = (Double) previous.get(SLFOCMPseudoRankinePlaneStress.KAPPA);

		if (kcur < k0) {
			kcur = k0;
		}
		cv.put(SLFOCMPseudoRankinePlaneStress.KAPPA, kcur);

		double f = curSF - kcur;
		double kp = kcur - kprev;
		double fp = f - ((Double) previous.get(SLFOCMPseudoRankinePlaneStress.LOADING_FUNCTION));
		Tensor i = new Tensor(2);
		Tensor h = new Tensor(0);
			
		
		if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
			// Elastic behavior
			i.setElement(0, 0, 1.0);
			i.setElement(1, 1, 1.0);
			i.setElement(2, 2, 1.0);
		} else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
			// Loading with damage
			i = this.getIntegrityTensor(am, mat, cv);
			h = this.computeHardeningSofteningPotential(am, mat, cv);
		} else if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
			// Unloading
			i = (Tensor) previous.get(SLFOCMPseudoRankinePlaneStress.INTEGRITY_TENSOR);
		} else if (f <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
			// Reloading
			i = (Tensor) previous.get(SLFOCMPseudoRankinePlaneStress.INTEGRITY_TENSOR);
		} else {
//			System.out.println("Tilt");
			i = this.getIntegrityTensor(am, mat, cv);
			h = this.computeHardeningSofteningPotential(am, mat, cv);
		}
		cv.put(SLFOCMPseudoRankinePlaneStress.HARDENING_SOFTENING_MOD, h);
		cv.put(SLFOCMPseudoRankinePlaneStress.LOADING_FUNCTION, f);
		cv.put(SLFOCMPseudoRankinePlaneStress.INTEGRITY_TENSOR, i);
	}

	/** {@inheritDoc} */
	public int getNumberOfPreviousVariables() {
		return 5;
	}

	/** {@inheritDoc} */
	public int getNumberOfVariables() {
		return 9;
	}

	/** {@inheritDoc} */
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
		double e0 = mat.getMaterialValues(Material.ELASTICITY);
		double ft = mat.getMaterialValues(FractureMechanicsBasedMaterials.F_T);
		double r0 = 0.5*ft*ft/e0;
		mat.setMaterialValues(PseudoRankineDamage.R_0, r0);
		Tensor strp = new Tensor(2);
		Tensor integrity = new Tensor(2);
		integrity.setElement(0, 0, 1.0);
		integrity.setElement(1, 1, 1.0);
		integrity.setElement(2, 2, 1.0);
		previous.put(SLFOCMPseudoRankinePlaneStress.STRAIN_EIGENVALUES, strp);
		previous.put(SLFOCMPseudoRankinePlaneStress.EFF_STRAIN_EIGENVALUES, strp);
		previous.put(SLFOCMPseudoRankinePlaneStress.EFF_STRESS_EIGENVALUES, strp);
		previous.put(SLFOCMPseudoRankinePlaneStress.STRESS_EIGENVALUES, strp);
		previous.put(SLFOCMPseudoRankinePlaneStress.INTEGRITY_TENSOR, integrity);
		previous.put(SLFOCMPseudoRankinePlaneStress.THERMODYNAMIC_FORCES, strp);
		previous.put(SLFOCMPseudoRankinePlaneStress.HARDENING_SOFTENING_MOD, strp);
		previous.put(SLFOCMPseudoRankinePlaneStress.HARDENING_SOFTENING_VAR, new Double(0.0));
		previous.put(SLFOCMPseudoRankinePlaneStress.HISTORICAL_VAR, new Double(0.0));
		previous.put(SLFOCMPseudoRankinePlaneStress.SURFACE_FUNCTION, new Double(0.0));

		previous.put(SLFOCMPseudoRankinePlaneStress.LOADING_FUNCTION, new Double(0.0));
		double k0 = r0;
		previous.put(SLFOCMPseudoRankinePlaneStress.KAPPA, k0);

		cv.put(SLFOCMPseudoRankinePlaneStress.STRAIN_EIGENVALUES, strp);
		cv.put(SLFOCMPseudoRankinePlaneStress.EFF_STRAIN_EIGENVALUES, strp);
		cv.put(SLFOCMPseudoRankinePlaneStress.EFF_STRESS_EIGENVALUES, strp);
		cv.put(SLFOCMPseudoRankinePlaneStress.STRESS_EIGENVALUES, strp);
		cv.put(SLFOCMPseudoRankinePlaneStress.INTEGRITY_TENSOR, integrity);
		cv.put(SLFOCMPseudoRankinePlaneStress.THERMODYNAMIC_FORCES, strp);
		cv.put(SLFOCMPseudoRankinePlaneStress.HARDENING_SOFTENING_MOD, strp);
		cv.put(SLFOCMPseudoRankinePlaneStress.HARDENING_SOFTENING_VAR, new Double(0.0));
		cv.put(SLFOCMPseudoRankinePlaneStress.HISTORICAL_VAR, new Double(0.0));
		cv.put(SLFOCMPseudoRankinePlaneStress.SURFACE_FUNCTION, new Double(0.0));

		cv.put(SLFOCMPseudoRankinePlaneStress.LOADING_FUNCTION, new Double(0.0));
		cv.put(SLFOCMPseudoRankinePlaneStress.KAPPA, k0);
	}

	/** {@inheritDoc} */
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(SLFOCMPseudoRankinePlaneStress.LOADING_FUNCTION, cv.get(SLFOCMPseudoRankinePlaneStress.LOADING_FUNCTION));
		previous.put(SLFOCMPseudoRankinePlaneStress.KAPPA, cv.get(SLFOCMPseudoRankinePlaneStress.KAPPA));
		previous.put(SLFOCMPseudoRankinePlaneStress.INTEGRITY_TENSOR, cv.get(SLFOCMPseudoRankinePlaneStress.INTEGRITY_TENSOR));
		previous.put(SLFOCMPseudoRankinePlaneStress.HISTORICAL_VAR, cv.get(SLFOCMPseudoRankinePlaneStress.HISTORICAL_VAR));
		previous.put(SLFOCMPseudoRankinePlaneStress.SURFACE_FUNCTION, cv.get(SLFOCMPseudoRankinePlaneStress.SURFACE_FUNCTION));
		previous.put(SLFOCMPseudoRankinePlaneStress.TRANSFORMATION_MATRIX, cv.get(SLFOCMPseudoRankinePlaneStress.TRANSFORMATION_MATRIX));
		previous.put(SLFOCMPseudoRankinePlaneStress.HARDENING_SOFTENING_MOD, cv.get(SLFOCMPseudoRankinePlaneStress.HARDENING_SOFTENING_MOD));
	}

}
