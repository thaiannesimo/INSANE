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
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ElastoPlasticConstModel;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.VonMises;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * This class represents a ElastoPlastic VonMises constitutive model.
 * @author Samuel Silva Penna
 * @since 13/09/2010
 */
public class SLFEPCMVonMises extends ElastoPlasticConstitutiveModelFilter implements Serializable {

	private static final long serialVersionUID = 1L;

	public static final String ALPHA = "ALPHA";
	public static final String TOTAL_STRAIN_VECTOR = "TOTAL_STRAIN_VECTOR";
	private int numHardeningInternalVar = 1;
	
	/** Constructs this Constitutive Model. */
	public SLFEPCMVonMises() {

	}

	/** {@inheritDoc} */
	public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor m = this.getInelasticGrad(am, mat, cv); // m = stress based
		Tensor mb = this.getElasticTensor(am, mat, cv).ijklDOTkl(m); // mb = strain based
		mb.scale(-1.0);
		return mb;
	}
	
	/** {@inheritDoc} */
	public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor n = this.getInelasticGrad(am, mat, cv); // n = stress based
		Tensor nb = this.getElasticTensor(am, mat, cv).ijklDOTkl(n); // nb = strain based
		return nb;
	}
	
	/**
	 * Associated plasticity the inelastic gradient n=m;
	 * @param am
	 * @param mat
	 * @param cv
	 * @return
	 */
	private Tensor getInelasticGrad(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		IVector dfds; 
		Tensor sig = new Tensor((Tensor)cv.get(SLFEPCMVonMises.STRESS_TENSOR));
		IVector s = am.getActiveDualInternalVariablesVector(sig.getTensor());
		IVector dJ2dSIG = am.getdJ2dSIG(s);
		double j2 = am.getJ2(s);
		double dFdJ2 = 0.5 * Math.sqrt(3.0 / j2);
		dJ2dSIG.scale(dFdJ2);
		dfds = dJ2dSIG;
		Tensor ss = new Tensor(2);
		ss.setTensor(am.getActiveInternalVariablesTensor(dfds));
		return ss;
	}
//	private Tensor getInelasticGrad(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
//		Tensor sig = new Tensor((Tensor)cv.get(SLFEPCMVonMises.STRESS_TENSOR));
//		double tr = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
//		Tensor vol = new Tensor(2);
//		vol.setElement(0, 0, (1.0/3.0)*tr);
//		vol.setElement(1, 1, (1.0/3.0)*tr);
//		vol.setElement(2, 2, (1.0/3.0)*tr);
//		Tensor s = sig.sub3(vol);
//		double norm = Math.sqrt((s.ijDOTij(s)).getElement(0, 0));
//		if(norm!=0){
//			s.scale(Math.sqrt(3.0/2.0)*1.0/norm);
//		} else{
//			s.scale(0.0);
//		}
//		return s;
//	}
	
	/** {@inheritDoc} */
	public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		//strain based
		Tensor m = this.getInelasticGrad(am, mat, cv);
		Tensor n = this.getInelasticGrad(am, mat, cv);
		Tensor elasticTensor = this.getElasticTensor(am, mat, cv);

		Tensor dH = n.ijDOTij(elasticTensor.ijklDOTkl(m));

		Tensor h = new Tensor(0);
		double hsModulus = mat.getMaterialValues(VonMises.HARDENING_MODULUS);
		h.setElement(0, 0, hsModulus);

		h.add(dH);
		if (hsModulus < 0.0) {
			h.scale(-1.0);
		}
		if (h.getElement(0, 0) != 0) {
			h.setElement(0, 0, 1.0 / h.getElement(0, 0));
		} else {
			h.setElement(0, 0, 0.0);
		}
		
//		Tensor h =  new Tensor(0);
//		h.setElement(0, 0, 1.0/((Double)cv.get(SLFEPCMVonMises.DENON)));
		
		return h;
	}
	
	/** {@inheritDoc} 
	 * @throws Exception */
	public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
//		cv.put(SLFEPCMVonMises.TOTAL_STRAIN_VECTOR, e);

//		IVector de = new IVector(e.getSize());
//		de.sub(e,(IVector)previous.get(SLFEPCMVonMises.STRAIN_VECTOR));
//		Tensor sT = new Tensor(2);
//		sT.setTensor(am.getActiveInternalVariablesTensor(de));
//		cv.put(SLFEPCMVonMises.DELTA_STRAIN_TENSOR, sT);
//		
//		double plasticMultiplier = this.getPlasticMultiplier(am, mat, cv);
//		Tensor plasticStrain = this.getInelasticGrad(am, mat, cv).scale(plasticMultiplier);
//		
//		cv.put(SLFEPCMVonMises.STRAIN_TENSOR, sT.add2((Tensor)previous.get(SLFEPCMVonMises.STRAIN_TENSOR)));
//		
//		Tensor dstress = this.getTangentTensor(am, mat, cv).ijklDOTkl(sT);
//		Tensor dstress2 = this.getElasticTensor(am, mat, cv).ijklDOTkl(sT.sub3(plasticStrain));
//		Tensor stress = dstress.add2((Tensor)previous.get(SLFEPCMVonMises.STRESS_TENSOR));
//		cv.put(SLFEPCMVonMises.STRESS_TENSOR, stress);
//		cv.put(SLFEPCMVonMises.DELTA_STRESS_TENSOR, dstress);
//		
//		
//		IVector stressVector = new IVector(am.getNumberOfDualInternalVariables());
//		stressVector.setElement(0,stress.getElement(0, 0));
//		stressVector.setElement(1,stress.getElement(1, 1));
//		stressVector.setElement(2,stress.getElement(1, 0));
//		cv.put(SLFEPCMVonMises.STRESS_VECTOR, stressVector);

		// Computing the historical variable.
//		double preMaxFi = (Double) previous.get(SLFEPCMVonMises.KAPPA);
		
		//cv.put(SLFEPCMVonMises.KAPPA, this.getKappa(mat, cv));
		//cv.put(SLFEPCMVonMises.LOADING_FUNCTION, this.getLoadingFunction(cv));
		
//		this.unLoadLaw(e, am, mat, cv, previous);
	}

	/**
	 * @param cv
	 * @return
	 */
	private double getJ2(HashMap<Object, Object> cv){
		Tensor sig = new Tensor((Tensor)cv.get(SLFEPCMVonMises.STRESS_TENSOR));
		double tr = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
		Tensor aux = new Tensor(2);
		aux.setElement(0, 0, -(1.0/3.0)*tr);
		aux.setElement(1, 1, -(1.0/3.0)*tr);
		aux.setElement(2, 2, -(1.0/3.0)*tr);
		Tensor s = sig.add2(aux);
		Tensor fi = s.ijDOTij(s);
		fi.scale(1.0/2.0);
		return fi.getElement(0, 0);
	}
	
	/**
	 * @param cv
	 * @return
	 */
	protected double getYieldingFunction(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous){
		double j2 = this.getJ2(cv);
		double q  = ((IVector)cv.get(SLFEPCMVonMises.INTERNAL_VARIABLES)).getElement(0);
		double sy = mat.getMaterialValues(VonMises.YIELDING);
		double phi = Math.sqrt(3.0 * j2) + q - sy;
		return phi;
	}
	
	/**
	 * @param cv
	 * @return
	 */
	protected IVector getInternalVariables(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous){
		IVector q = new IVector(1);
		double h = mat.getMaterialValues(VonMises.HARDENING_MODULUS);
		double alpha = ((IVector)cv.get(SLFEPCMVonMises.ALPHA)).getElement(0);
		double kappa = -alpha*h;
		q.setElement(0, kappa);
		return q;
	}
	
	protected IVector getResidualPlasticFlow(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous){
		double dGamma = (Double)cv.get(SLFEPCMVonMises.PLASTIC_MULTIPLIER);
		IVector fYG = this.getYieldGrad(am, mat, cv, previous);
		fYG.scale(dGamma);

		Tensor pPS = (Tensor)previous.get(SLFEPCMVonMises.PLASTIC_STRAIN);
		Tensor cPS = (Tensor)cv.get(SLFEPCMVonMises.PLASTIC_STRAIN);
		cPS = cPS.scale2(-1.0);
		IVector pAlpha = (IVector)previous.get(SLFEPCMVonMises.ALPHA);
		IVector cAlpha = (IVector)cv.get(SLFEPCMVonMises.ALPHA);
		cAlpha = cAlpha.scale2(-1.0);
		IVector vPPS = new IVector(4);
		vPPS.setElement(0, pPS.getElement(0, 0));
		vPPS.setElement(1, pPS.getElement(1, 1));
		vPPS.setElement(2, 2.0*pPS.getElement(0, 1));
		vPPS.setElement(3, pAlpha.getElement(0));
		IVector vCPS = new IVector(4);
		vCPS.setElement(0, cPS.getElement(0, 0));
		vCPS.setElement(1, cPS.getElement(1, 1));
		vCPS.setElement(2, 2.0*cPS.getElement(0, 1));
		vCPS.setElement(3, cAlpha.getElement(0));
		
		IVector r = new IVector(fYG.getSize());
		IVector aux1 = vCPS.add2(vPPS);
		r = aux1.add2(fYG);
		
		return r;
	}
	
	protected IVector getYieldGrad(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		Tensor sig = new Tensor((Tensor)cv.get(SLFEPCMVonMises.STRESS_TENSOR));
		IVector s = am.getActiveDualInternalVariablesVector(sig.getTensor());
		IVector dJ2dSIG = am.getdJ2dSIG(s);
		double j2 = am.getJ2(s);
		double dFdJ2 = 0.5 * Math.sqrt(3.0 / j2);
		dJ2dSIG.scale(dFdJ2);
		
		IVector dfdq = this.getYieldGradInternalVar(am, mat, cv, previous);
		int size = dJ2dSIG.getSize() + dfdq.getSize();
		IVector fYG = new IVector(size);
		for (int i = 0; i < dJ2dSIG.getSize(); i++) {
			fYG.setElement(i, dJ2dSIG.getElement(i));
		}
		for (int i = dJ2dSIG.getSize(); i < fYG.getSize(); i++) {
			fYG.setElement(i, dfdq.getElement(i-dJ2dSIG.getSize()));
		}
		return fYG;
	}
//	protected IVector getYieldGrad(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
//	IVector dfds = this.getYieldGradStress(am, mat, cv, previous);
//	IVector dfdq = this.getYieldGradInternalVar(am, mat, cv, previous);
//	int size = dfds.getSize() + dfdq.getSize();
//	IVector fYG = new IVector(size);
//	for (int i = 0; i < dfds.getSize(); i++) {
//		fYG.setElement(i, dfds.getElement(i));
//	}
//	for (int i = dfds.getSize(); i < fYG.getSize(); i++) {
//		fYG.setElement(i, dfdq.getElement(i-dfds.getSize()));
//	}
//	return fYG;
//}
	
	public IVector getYieldGradStress(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous){
		Tensor t = this.getInelasticGrad(am, mat, cv);
		IVector r = am.getActiveDualInternalVariablesVector(t.getTensor());
		return r;
	}
	
	private IVector getYieldGradInternalVar(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous){
		//df/dq = 1.0 -> see book "Computational Methods for Plasticity: Theory and Applications" - 
		//                             authors: Souza Neto; Peric; Owen page 204
		IVector fYGIV = new IVector(1);
		fYGIV.setElement(0, 1.0);
		return fYGIV;
	}
	
	private IMatrix getD2FDS2(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous){
		double qvm = Math.sqrt(3.0 *  this.getJ2(cv));
		Tensor m = this.getInelasticPotential(am, mat, cv);
		double normM = Math.sqrt(m.ijDOTij(m).getElement(0, 0));
		m.scale(1.0/normM);
		Tensor i = new Tensor(4);
		i.getTensor().setIdentity();
		Tensor d = new Tensor(2);
		d.getTensor().setIdentity();
		
		Tensor aux = d.ijVECkl(d);
		Tensor aux1 = i.sub3(aux.scale2(1.0/3.0));
		Tensor aux2 = aux1.sub3(m.ijVECkl(m));
		Tensor d2fds2 = new Tensor(4);
		d2fds2 = aux2.scale2(3.0/(qvm*2.0));
		
		return am.reduceToMatrix(d2fds2);
	}
	
	private IMatrix getD2FDQ2(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous){
		Tensor d2fdq2 = new Tensor(4);
		return am.reduceToMatrix(d2fdq2);
	}
	
	private IMatrix getD2FDSDQ(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous){
		Tensor d2fdsdq = new Tensor(4);
		return am.reduceToMatrix(d2fdsdq);
	}
	
	private IMatrix getD2FDQDS(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous){
		Tensor d2fdqds = new Tensor(4);
		return am.reduceToMatrix(d2fdqds);
	}
	
	protected IMatrix getModuliTangentConsistent(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous){
		IMatrix d = new IMatrix(this.getNumHardeningInternalVariables(), this.getNumHardeningInternalVariables());
		d.setZero();
		if(this.getNumHardeningInternalVariables()!=0){
		double h = mat.getMaterialValues(VonMises.HARDENING_MODULUS);
		d.setElement(0, 0, h);
		}
		return d;
	}
	
	protected IMatrix getHeissianMatrix2(IMatrix d, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		IMatrix compliance = am.getCompliance(mat.getPs());
		int size = compliance.getNumCol() + d.getNumCol();

		double dGamma = (Double) cv.get(SLFEPCMVonMises.PLASTIC_MULTIPLIER);
		IMatrix d2fds2 = this.getD2FDS2(am, mat, cv, previous);

		IMatrix algorMod = new IMatrix(compliance.getNumCol(), compliance.getNumCol());
		IMatrix heissian = new IMatrix(size, size);
		heissian.setZero();
		for (int i = 0; i < compliance.getNumRow(); i++) {
			for (int j = 0; j < compliance.getNumCol(); j++) {
				double delta = dGamma * d2fds2.getElement(i, j);
				double value = compliance.getElement(i, j) + delta;
				heissian.setElement(i, j, value);
				algorMod.setElement(i, j, value);
			}
		}
		IMatrix aux = d.inverse();
		IMatrix d2fdq2 = this.getD2FDQ2(am, mat, cv, previous);
		for (int i = compliance.getNumRow(); i < heissian.getNumRow(); i++) {
			for (int j = compliance.getNumCol(); j < heissian.getNumCol(); j++) {
				double value = aux.getElement(i - compliance.getNumRow(), j - compliance.getNumCol()) + dGamma * d2fdq2.getElement(i - compliance.getNumRow(), j - compliance.getNumCol());
				heissian.setElement(i, j, value);
			}
		}

//		cv.put(SLFEPCMVonMises.ALGOR_MOD, algorMod.inverse());
		return heissian;
	}
	
	public IMatrix getHeissianMatrix(IVector s, IVector q, AnalysisModel am, HashMap<Object, Object> cv, Material mat) {
		IMatrix d1 = this.getModuliTangentConsistent(am, mat, cv, null);
		IMatrix c1 = am.getCompliance(mat.getPs());
		int size = c1.getNumCol() + d1.getNumCol();
		
		double j2 = this.getJ2(cv);
		double seq = Math.sqrt(3.0 * j2);
		double seq3 = seq * seq * seq;
		IMatrix a = new IMatrix(6, 6);
		a.setZero();
		IMatrix b = new IMatrix(am.getNumberOfDualInternalVariables(), am.getNumberOfDualInternalVariables());
		b.setZero();
		IMatrix h = new IMatrix(size, size);
		h.setZero();
		IMatrix t = new IMatrix(3, 3);
		t.setZero();
		t = am.getDualInternalVariablesTensor(s, mat.getPt());
		a.setElement(0, 0, -Math.pow(2.0 * t.getElement(0, 0) - t.getElement(1, 1) - t.getElement(2, 2), 2.0) / (4.0 * seq3) + 1.0 / seq);
		a.setElement(1, 0, -(2.0 * t.getElement(0, 0) - t.getElement(1, 1) - t.getElement(2, 2)) * (2.0 * t.getElement(1, 1) - t.getElement(0, 0) - t.getElement(2, 2)) / (4.0 * seq3) - 1.0 / (2.0 * seq));
		a.setElement(2, 0, -(2.0 * t.getElement(0, 0) - t.getElement(1, 1) - t.getElement(2, 2)) * (2.0 * t.getElement(2, 2) - t.getElement(0, 0) - t.getElement(1, 1)) / (4.0 * seq3) - 1.0 / (2.0 * seq));
		a.setElement(3, 0, -3.0 * (2.0 * t.getElement(0, 0) - t.getElement(1, 1) - t.getElement(2, 2)) * t.getElement(0, 1) / (2.0 * seq3));
		a.setElement(4, 0, -3.0 * (2.0 * t.getElement(0, 0) - t.getElement(1, 1) - t.getElement(2, 2)) * t.getElement(0, 2) / (2.0 * seq3));
		a.setElement(5, 0, -3.0 * (2.0 * t.getElement(0, 0) - t.getElement(1, 1) - t.getElement(2, 2)) * t.getElement(1, 2) / (2.0 * seq3));
		a.setElement(1, 1, -Math.pow(2.0 * t.getElement(1, 1) - t.getElement(0, 0) - t.getElement(2, 2), 2.0) / (4.0 * seq3) + 1.0 / seq);
		a.setElement(2, 1, -(2.0 * t.getElement(1, 1) - t.getElement(0, 0) - t.getElement(2, 2)) * (2.0 * t.getElement(2, 2) - t.getElement(0, 0) - t.getElement(1, 1)) / (4.0 * seq3) - 1.0 / (2.0 * seq));
		a.setElement(3, 1, -3.0 * (2.0 * t.getElement(1, 1) - t.getElement(0, 0) - t.getElement(2, 2)) * t.getElement(0, 1) / (2.0 * seq3));
		a.setElement(4, 1, -3.0 * (2.0 * t.getElement(1, 1) - t.getElement(0, 0) - t.getElement(2, 2)) * t.getElement(0, 2) / (2.0 * seq3));
		a.setElement(5, 1, -3.0 * (2.0 * t.getElement(1, 1) - t.getElement(0, 0) - t.getElement(2, 2)) * t.getElement(1, 2) / (2.0 * seq3));
		a.setElement(2, 2, -Math.pow(2.0 * t.getElement(2, 2) - t.getElement(0, 0) - t.getElement(1, 1), 2.0) / (4.0 * seq3) + 1.0 / seq);
		a.setElement(3, 2, -3.0 * (2.0 * t.getElement(2, 2) - t.getElement(0, 0) - t.getElement(1, 1)) * t.getElement(0, 1) / (2.0 * seq3));
		a.setElement(4, 2, -3.0 * (2.0 * t.getElement(2, 2) - t.getElement(0, 0) - t.getElement(1, 1)) * t.getElement(0, 2) / (2.0 * seq3));
		a.setElement(5, 2, -3.0 * (2.0 * t.getElement(2, 2) - t.getElement(0, 0) - t.getElement(1, 1)) * t.getElement(1, 2) / (2.0 * seq3));
		a.setElement(3, 3, -9.0 * t.getElement(0, 1) * t.getElement(0, 1) / (seq3) + 3.0 / seq);
		a.setElement(4, 3, -9.0 * t.getElement(0, 1) * t.getElement(0, 2) / (seq3));
		a.setElement(5, 3, -9.0 * t.getElement(0, 1) * t.getElement(1, 2) / (seq3));
		a.setElement(4, 4, -9.0 * t.getElement(0, 2) * t.getElement(0, 2) / (seq3) + 3.0 / seq);
		a.setElement(5, 4, -9.0 * t.getElement(0, 2) * t.getElement(1, 2) / (seq3));
		a.setElement(5, 5, -9.0 * t.getElement(1, 2) * t.getElement(1, 2) / (seq3) + 3.0 / seq);
		for (int i = 0; i < 6; i++) {
			for (int j = i; j < 6; j++) {
				a.setElement(i, j, a.getElement(j, i));
			}
		}
		b = am.reducedMatrix(a);
		for (int i = 0; i < am.getNumberOfDualInternalVariables(); i++) {
			for (int j = 0; j < am.getNumberOfDualInternalVariables(); j++) {
				h.setElement(i, j, b.getElement(i, j));
			}
		}
		
		
		IMatrix algorMod = new IMatrix(c1.getNumCol(), c1.getNumCol());
		h.scale(((Double) cv.get(ElastoPlasticConstModel.PLASTIC_MULTIPLIER)).doubleValue());
		for (int i = 0; i < am.getNumberOfDualInternalVariables(); i++) {
			for (int j = 0; j < am.getNumberOfDualInternalVariables(); j++) {
				h.setElement(i, j, h.getElement(i, j) + c1.getElement(i, j));
				algorMod.setElement(i, j, h.getElement(i, j));
			}
		}
		for (int i = 0; i < this.getNumHardeningInternalVariables(); i++) {
			for (int j = 0; j < this.getNumHardeningInternalVariables(); j++) {
				h.setElement(i + am.getNumberOfDualInternalVariables(), j + am.getNumberOfDualInternalVariables(), 
						h.getElement(i + am.getNumberOfDualInternalVariables(), j + am.getNumberOfDualInternalVariables()) + 1.0/d1.getElement(i, j));
			}
		}
//		cv.put(SLFEPCMVonMises.ALGOR_MOD, algorMod);
		
		return h;
	}
	
	protected IMatrix getOperator(IMatrix d, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		IMatrix compliance = am.getCompliance(mat.getPs());
		int size = compliance.getNumCol() + d.getNumCol();

		IMatrix heissian = new IMatrix(size, size);
		heissian.setZero();
		for (int i = 0; i < compliance.getNumRow(); i++) {
			for (int j = 0; j < compliance.getNumCol(); j++) {
				double value = compliance.getElement(i, j);
				heissian.setElement(i, j, value);
			}
		}
		IMatrix aux = d.inverse();

		for (int i = compliance.getNumRow(); i < heissian.getNumRow(); i++) {
			for (int j = compliance.getNumCol(); j < heissian.getNumCol(); j++) {
				double value = aux.getElement(i - compliance.getNumRow(), j - compliance.getNumCol());
				heissian.setElement(i, j, value);
			}
		}

		return heissian;
	}
	
	@Override
	protected Tensor getPlasticStrainsIncrements(IVector vector, AnalysisModel am) {
		int size = am.getNumberOfInternalVariables();
		IVector aux = new IVector(size);
		for(int i=0;i<size;i++){
			aux.setElement(i, vector.getElement(i));
		}
		Tensor dep = new Tensor(2);
		dep.setTensor(am.getActiveInternalVariablesTensor(aux));
		return dep;
	}

	@Override
	protected IVector getInternalVariblesIncrements(IVector vector, AnalysisModel am) {
		int size = am.getNumberOfInternalVariables();
		IVector dalpha = new IVector(getNumHardeningInternalVariables());
		for(int i = size;i<vector.getSize();i++){
			dalpha.setElement(i-size, vector.getElement(i));
		}
		return dalpha;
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
		double k0 = ((VonMises) mat).getMaterialValues(VonMises.YIELDING);
		double kcur = (Double) cv.get(SLFEPCMVonMises.KAPPA);
		double kprev = (Double) previous.get(SLFEPCMVonMises.KAPPA);

		double f = Math.sqrt(3.0*this.getJ2(cv)) - kcur;
		double kp = kcur - kprev;
		double fp = f - ((Double) previous.get(SLFEPCMVonMises.LOADING_FUNCTION));

//		if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
//			// Elastic behavior
//			cv.put(SLFOCMPlasticityVonMises.MAT_PS, mat.getPs());
//			cv.put(SLFOCMPlasticityVonMises.MAT_PT, mat.getPt());
//		} else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
//			// Loading with damage
//			cv.put(SLFOCMPlasticityVonMises.MAT_PS, mat.getPs(strainEingenvalues.getTensor()));
//			cv.put(SLFOCMPlasticityVonMises.MAT_PT, mat.getPt(strainEingenvalues.getTensor()));
//		} else if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
//			// Unloading
//			cv.put(SLFOCMPlasticityVonMises.MAT_PS, previous.get(SLFOCMPlasticityVonMises.MAT_PS));
//			cv.put(SLFOCMPlasticityVonMises.MAT_PT, previous.get(SLFOCMPlasticityVonMises.MAT_PS));
//		} else if (f <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
//			// Reloading
//			cv.put(SLFOCMPlasticityVonMises.MAT_PS, previous.get(SLFOCMPlasticityVonMises.MAT_PS));
//			cv.put(SLFOCMPlasticityVonMises.MAT_PT, previous.get(SLFOCMPlasticityVonMises.MAT_PS));
//		} else {
//			cv.put(SLFOCMPlasticityVonMises.MAT_PS, mat.getPs(strainEingenvalues.getTensor()));
//			cv.put(SLFOCMPlasticityVonMises.MAT_PT, mat.getPt(strainEingenvalues.getTensor()));
//		}

		cv.put(SLFEPCMVonMises.LOADING_FUNCTION, f);
	}

	/** {@inheritDoc} */
	public int getNumberOfPreviousVariables() {
		return 6;
	}

	/** {@inheritDoc} */
	public int getNumberOfVariables() {
		return 6;
	}
	
	/** 
	* Return the number of hardening internal variables
	*/
	public int getNumHardeningInternalVariables() {	
		return numHardeningInternalVar;
	}

	/** {@inheritDoc} */
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
		if(mat.getMaterialValues(VonMises.HARDENING_MODULUS)==0.0){
			this.numHardeningInternalVar = 0;
		}
		Tensor strp = new Tensor(2);
		IVector aux = new IVector(getNumHardeningInternalVariables());
		previous.put(SLFEPCMVonMises.TOTAL_STRAIN_VECTOR, new IVector(am.getNumberOfInternalVariables()));
		previous.put(SLFEPCMVonMises.STRESS_TENSOR, strp);
		previous.put(SLFEPCMVonMises.PLASTIC_STRAIN, strp);
		previous.put(SLFEPCMVonMises.INTERNAL_VARIABLES, aux);
		previous.put(SLFEPCMVonMises.ALPHA, aux);
		previous.put(SLFEPCMVonMises.PLASTIC_MULTIPLIER, 0.0);
		previous.put(SLFEPCMVonMises.LOADING_FUNCTION, new Double(0.0));
		double k0 = ((VonMises) mat).getMaterialValues(VonMises.YIELDING);
		previous.put(SLFEPCMVonMises.KAPPA, k0);
		
		//previous.put(SLFEPCMVonMises.ALGOR_MOD, new IMatrix(1, 1));

		cv.put(SLFEPCMVonMises.TOTAL_STRAIN_VECTOR, new IVector(am.getNumberOfInternalVariables()));
		cv.put(SLFEPCMVonMises.STRESS_TENSOR, strp);
		cv.put(SLFEPCMVonMises.PLASTIC_STRAIN, strp);
		cv.put(SLFEPCMVonMises.INTERNAL_VARIABLES, aux);
		cv.put(SLFEPCMVonMises.ALPHA, aux);
		cv.put(SLFEPCMVonMises.PLASTIC_MULTIPLIER, 0.0);
		cv.put(SLFEPCMVonMises.LOADING_FUNCTION, new Double(0.0));
		cv.put(SLFEPCMVonMises.KAPPA, k0);
		//cv.put(SLFEPCMVonMises.ALGOR_MOD, new IMatrix(1, 1));
		Tensor denon = new Tensor(0);
		denon.setElement(0, 0, 1.0);
//		cv.put(SLFEPCMVonMises.DENON,1.0 );
		cv.put(Degeneration.IVAR, new IVector(am.getInternalVariablesLabels().length));
		cv.put(Degeneration.DIVAR, new IVector(am.getDualInternalVariablesLabels().length));
	}

	/** {@inheritDoc} */
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(SLFEPCMVonMises.LOADING_FUNCTION, cv.get(SLFEPCMVonMises.LOADING_FUNCTION));
		previous.put(SLFEPCMVonMises.KAPPA, cv.get(SLFEPCMVonMises.KAPPA));
		previous.put(SLFEPCMVonMises.PLASTIC_MULTIPLIER, cv.get(SLFEPCMVonMises.PLASTIC_MULTIPLIER));
		previous.put(SLFEPCMVonMises.ALPHA, cv.get(SLFEPCMVonMises.ALPHA));
		previous.put(SLFEPCMVonMises.INTERNAL_VARIABLES, cv.get(SLFEPCMVonMises.INTERNAL_VARIABLES));
		previous.put(SLFEPCMVonMises.PLASTIC_STRAIN, cv.get(SLFEPCMVonMises.PLASTIC_STRAIN));
		previous.put(SLFEPCMVonMises.STRESS_TENSOR, cv.get(SLFEPCMVonMises.STRESS_TENSOR));
		previous.put(SLFEPCMVonMises.TOTAL_STRAIN_VECTOR, cv.get(SLFEPCMVonMises.TOTAL_STRAIN_VECTOR));
	}
	
	public HashMap<Object, Object> getCVClone(HashMap<Object, Object> cv1){
		HashMap<Object, Object> cv = new HashMap<Object, Object>();
		double f = (Double)cv1.get(SLFEPCMVonMises.LOADING_FUNCTION);
		double pm = (Double)cv1.get(SLFEPCMVonMises.PLASTIC_MULTIPLIER);
		double kappa = (Double)cv1.get(SLFEPCMVonMises.KAPPA);
		Tensor ep = new Tensor((Tensor)(cv1.get(SLFEPCMVonMises.PLASTIC_STRAIN)));
		Tensor sigma = new Tensor((Tensor)(cv1.get(SLFEPCMVonMises.STRESS_TENSOR)));
		IVector alpha = new IVector((IVector)cv1.get(SLFEPCMVonMises.ALPHA));
		IVector intVar = new IVector((IVector)cv1.get(SLFEPCMVonMises.INTERNAL_VARIABLES));
		cv.put(SLFEPCMVonMises.LOADING_FUNCTION, f);
		cv.put(SLFEPCMVonMises.PLASTIC_MULTIPLIER, pm);
		cv.put(SLFEPCMVonMises.KAPPA, kappa);
		cv.put(SLFEPCMVonMises.PLASTIC_STRAIN, ep);
		cv.put(SLFEPCMVonMises.STRESS_TENSOR, sigma);
		cv.put(SLFEPCMVonMises.ALPHA, alpha);
		cv.put(SLFEPCMVonMises.INTERNAL_VARIABLES, intVar);
		return cv;
	}
	public HashMap<Object, Object> getPRClone(HashMap<Object, Object> pr1){
		HashMap<Object, Object> pr = new HashMap<Object, Object>();
		double f = (Double)pr1.get(SLFEPCMVonMises.LOADING_FUNCTION);
		double pm = (Double)pr1.get(SLFEPCMVonMises.PLASTIC_MULTIPLIER);
		double kappa = (Double)pr1.get(SLFEPCMVonMises.KAPPA);
		Tensor ep = new Tensor((Tensor)(pr1.get(SLFEPCMVonMises.PLASTIC_STRAIN)));
		Tensor sigma = new Tensor((Tensor)(pr1.get(SLFEPCMVonMises.STRESS_TENSOR)));
		IVector alpha = new IVector((IVector)pr1.get(SLFEPCMVonMises.ALPHA));
		IVector intVar = new IVector((IVector)pr1.get(SLFEPCMVonMises.INTERNAL_VARIABLES));
		pr.put(SLFEPCMVonMises.LOADING_FUNCTION, f);
		pr.put(SLFEPCMVonMises.PLASTIC_MULTIPLIER, pm);
		pr.put(SLFEPCMVonMises.KAPPA, kappa);
		pr.put(SLFEPCMVonMises.PLASTIC_STRAIN, ep);
		pr.put(SLFEPCMVonMises.STRESS_TENSOR, sigma);
		pr.put(SLFEPCMVonMises.ALPHA, alpha);
		pr.put(SLFEPCMVonMises.INTERNAL_VARIABLES, intVar);
		return pr;
	}
	
}
