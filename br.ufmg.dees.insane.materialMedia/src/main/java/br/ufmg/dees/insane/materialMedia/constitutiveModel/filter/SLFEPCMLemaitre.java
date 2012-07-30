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
import br.ufmg.dees.insane.materialMedia.material.LemaitreMaterial;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * This class represents the Lemaitre's Elastoplastic Damage Constitutive Model (1985). 
 * "A continuous damage mechanics model for ductile fracture" and "Coupled elasto-plasticity and damage constitutive equations" (Lemaitre 1985 a,b).
 * The book "Computational Methods for Plasticity: Theory and Applications" (Neto et al., 2008) describes this model (chapter 12).
 * @author Anelize Borges Monteiro
 * @since 25/06/2012; last modified 26/07/2012
 */
public class SLFEPCMLemaitre extends ElastoPlasticConstitutiveModelFilter implements Serializable {

	private static final long serialVersionUID = 1L;

	public static final String SCALAR_DAMAGE = "SCALAR_DAMAGE";
	public static final String STRAIN_TENSOR = "STRAIN_TENSOR"; 
	private int numHardeningInternalVar = 1; 
	private int numDamageInternalVar = 1; 

	/** Constructs this Constitutive Model. */
	public SLFEPCMLemaitre() {

	}

	//��������������������������������������������������������������������������������������������������������������������������������������������
	// Secant tensor. See the equation (2.50) Monteiro (2012)
	// 09/07/2012
	//��������������������������������������������������������������������������������������������������������������������������������������������
	/**
	 * @param am The analysis model.
	 * @param mat The material model.
	 * @param cv The constitutive variables.
	 * @return The secant tensor.
	 */
	public Tensor getSecantTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) { 
		double d = ((Double) cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE)); 
		return this.getElasticTensor(am, mat, cv).scale(1.0 - d); 
	}

	//��������������������������������������������������������������������������������������������������������������������������������������������
	// Inelastic potential stress based m. See the equations (3.78), (3.94) and (3.143) (Penna, 2011) and the equation (2.71) (Monteiro, 2012)
	// 20/07/2012
	//��������������������������������������������������������������������������������������������������������������������������������������������
	/**
	 * @param am Analysis model
	 * @param mat Material
	 * @param cv Constitutive variables
	 * @return m It returns the inelastic potential stress based
	 */
	private Tensor getStressBasedInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) { 
		Tensor stressTensor = new Tensor(((Tensor) cv.get(SLFEPCMLemaitre.STRESS_TENSOR)));
		Tensor complianceTensor = this.getComplianceTensor(am, mat, cv); 
		double d = ((Double) cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE)); 
		double r = mat.getMaterialValues(LemaitreMaterial.CONSTANT_R); 
		double s = mat.getMaterialValues(LemaitreMaterial.CONSTANT_S); 

		double v1 = 1.0 / (1.0 - d); 
		double y = Math.pow(v1, 2) * (-(1.0 / 2.0)) * (stressTensor.ijDOTij(complianceTensor.ijklDOTkl(stressTensor))).getElement(0, 0); 
		double v2 = v1 * Math.pow(-y / r, s);  
		Tensor m = new Tensor(complianceTensor);
		m.ijklDOTkl(stressTensor).scale(v2);

		return m; 
	}

	//��������������������������������������������������������������������������������������������������������������������������������������������
	// Inelastic potential strain based mb. See the equation (3.69a) (Penna, 2011)
	// 20/07/2012
	//��������������������������������������������������������������������������������������������������������������������������������������������
	/**
	 * @param am Analysis model
	 * @param mat Material
	 * @param cv Constitutive variables
	 * @return mb It returns the inelastic potential strain based
	 */
	public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) { 
		Tensor elasticTensor = this.getElasticTensor(am, mat, cv); 
		Tensor mb = new Tensor(elasticTensor); 
		mb.scale(-1.0); 
		return mb.ijklDOTkl(this.getStressBasedInelasticPotential(am, mat, cv));
	}

	//��������������������������������������������������������������������������������������������������������������������������������������������
	// Loading function potential strain based n. See the equation (2.73) Monteiro (2012)
	// 20/07/2012
	//��������������������������������������������������������������������������������������������������������������������������������������������
	/**
	 * @param am Analysis model
	 * @param mat Material
	 * @param cv Constitutive variables
	 * @return n It returns the loading function potential stress based
	 */
	private Tensor getStressBasedLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor sig = new Tensor((Tensor) cv.get(SLFEPCMLemaitre.STRESS_TENSOR));
		double trSig = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
		if (trSig != 0) {
			Tensor dev = new Tensor(2); 
			double d = ((Double) cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE));
			dev.getTensor().setIdentity();
			dev.scale(-(1.0 / 3.0) * trSig);
			Tensor n = sig.add2(dev);
			double norm = Math.sqrt(n.ijDOTij(n).getElement(0, 0));
			n.scale(Math.sqrt(3.0 / 2.0) * (1.0 / (norm * (1.0 - d)))); 
			return n; 
		}
		return sig;
	}

	//��������������������������������������������������������������������������������������������������������������������������������������������
	// Loading function potential strain based nb. See the equation (3.69c) (Penna, 2011)
	// 20/07/2012
	//��������������������������������������������������������������������������������������������������������������������������������������������
	/**
	 * @param am Analysis model
	 * @param mat Material
	 * @param cv Constitutive variables
	 * @return nb It returns the loading function potential strain based
	 */
	public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor nb = new Tensor(2); 
		nb = this.getSecantTensor(am, mat, cv).ijklDOTkl(this.getStressBasedLoadingFunctionPotential(am, mat, cv)); 
		return nb; 
	}

	//��������������������������������������������������������������������������������������������������������������������������������������������
	// Hardening/softening potential H
	// 20/07/2012
	//��������������������������������������������������������������������������������������������������������������������������������������������
	/** {@inheritDoc} */
	public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor m = this.getStressBasedInelasticPotential(am, mat, cv);
		Tensor n = this.getStressBasedLoadingFunctionPotential(am, mat, cv);
		Tensor elasticTensor = this.getElasticTensor(am, mat, cv);

		Tensor dH = n.ijDOTij(elasticTensor.ijklDOTkl(m));

		Tensor h = new Tensor(0); // h = 1 / h 
		double hsModulus = mat.getMaterialValues(LemaitreMaterial.HARDENING_MODULUS);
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
		return h;
	}

	//��������������������������������������������������������������������������������������������������������������������������������������������
	// Segundo invariante do tensor desviador (J2). See the equation (4.11) Penna (2011).
	// To construct the loading function
	// 04/07/2012
	//��������������������������������������������������������������������������������������������������������������������������������������������
	/**
	 * @param cv cv.
	 * @return j2.
	 */
	private double getJ2(HashMap<Object, Object> cv) {
		Tensor sig = new Tensor((Tensor) cv.get(SLFEPCMLemaitre.STRESS_TENSOR));
		double tr = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
		Tensor aux = new Tensor(2);
		aux.setElement(0, 0, -(1.0 / 3.0) * tr);
		aux.setElement(1, 1, -(1.0 / 3.0) * tr);
		aux.setElement(2, 2, -(1.0 / 3.0) * tr);
		Tensor s = sig.add2(aux);
		Tensor fi = s.ijDOTij(s);
		fi.scale(1.0 / 2.0);
		return fi.getElement(0, 0);
	}

	//��������������������������������������������������������������������������������������������������������������������������������������������
	// Loading function F (loading surface; elastic boundary criterion). See the equation (2.52) (Monteiro, 2012).
	// 09/07/2012
	//��������������������������������������������������������������������������������������������������������������������������������������������
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getLoadingFunction(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return Loading function F
	 */
	protected double getLoadingFunction(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		double j2 = this.getJ2(cv);
		double d = ((Double) cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE));
		double v1 = 1.0 / (1.0 - d); 
		double p = ((IVector) cv.get(SLFEPCMLemaitre.INTERNAL_VARIABLES)).getElement(0); 
		double s0 = mat.getMaterialValues(LemaitreMaterial.YIELDING); 
		double f = (Math.sqrt(3.0 * j2) * v1) - s0 - p; 
		return f; 
	}

	//��������������������������������������������������������������������������������������������������������������������������������������������
	// Internal variables k = p (framework). Vide a dedu��o 2 no caderno.
	// 05/07/2012
	//��������������������������������������������������������������������������������������������������������������������������������������������
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getInternalVariables(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return vector.
	 */
	protected IVector getInternalVariables(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		IVector p = new IVector(1);
		double h = mat.getMaterialValues(LemaitreMaterial.HARDENING_MODULUS);    
		double alpha = ((IVector) cv.get(SLFEPCMLemaitre.ALPHA)).getElement(0); 
		double kappa = alpha * h; // Check the sign
		p.setElement(0, kappa);
		return p;
	}

	//��������������������������������������������������������������������������������������������������������������������������������������������
	// Residual plastic flow
	// 05/07/2012
	//��������������������������������������������������������������������������������������������������������������������������������������������
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return vector
	 */
	protected IVector getResidualPlasticFlow(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		double dGamma = (Double) cv.get(SLFEPCMLemaitre.PLASTIC_MULTIPLIER);
		IVector fYG = this.getYieldGrad(am, mat, cv, previous);
		fYG.scale(dGamma);

		IVector pPS = am.getActiveInternalVariablesVector(((Tensor) previous.get(SLFEPCMLemaitre.PLASTIC_STRAIN)).getTensor()); // deforma��o pl�stica pr�via
		IVector cPS = am.getActiveInternalVariablesVector(((Tensor) cv.get(SLFEPCMLemaitre.PLASTIC_STRAIN)).getTensor()); // deforma��o pl�stica corrente
		cPS = cPS.scale2(-1.0);

		IVector pAlpha = (IVector) previous.get(SLFEPCMLemaitre.ALPHA); // alfa previo
		IVector cAlpha = (IVector) cv.get(SLFEPCMLemaitre.ALPHA); // alfa corrente
		cAlpha = cAlpha.scale2(-1.0);
		
		IVector pD = (IVector) previous.get(SLFEPCMLemaitre.SCALAR_DAMAGE); // alfa previo
		IVector cD = (IVector) cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE); // alfa corrente
		cD = cD.scale2(-1.0);

		int size = am.getNumberOfInternalVariables() + this.getNumHardeningInternalVariables() + this.getNumDamageInternalVariables();;

		IVector vPPS = new IVector(size); // vetor de deformacao plastica previa
		for (int i = 0; i < am.getNumberOfInternalVariables(); i++) {
			vPPS.setElement(i, pPS.getElement(i));
		}
		for (int i = am.getNumberOfInternalVariables(); i < (am.getNumberOfInternalVariables() + this.getNumHardeningInternalVariables()); i++) {
			vPPS.setElement(i, pAlpha.getElement(i - am.getNumberOfInternalVariables()));
		}
		for (int i = (am.getNumberOfInternalVariables() + this.getNumHardeningInternalVariables()); i < size; i++) {
			vPPS.setElement(i, pD.getElement(i - (am.getNumberOfInternalVariables() + this.getNumHardeningInternalVariables())));
		}

		IVector vCPS = new IVector(size); // vetor de deformacao plastica corrente
		for (int i = 0; i < am.getNumberOfInternalVariables(); i++) {
			vCPS.setElement(i, cPS.getElement(i));
		}
		for (int i = am.getNumberOfInternalVariables(); i < (am.getNumberOfInternalVariables() + this.getNumHardeningInternalVariables()); i++) {
			vCPS.setElement(i, cAlpha.getElement(i - am.getNumberOfInternalVariables()));
		}
		for (int i = (am.getNumberOfInternalVariables() + this.getNumHardeningInternalVariables()); i < size; i++) {
			vCPS.setElement(i, cD.getElement(i - (am.getNumberOfInternalVariables() + this.getNumHardeningInternalVariables())));
		}

		IVector r = new IVector(fYG.getSize());
		IVector aux1 = vCPS.add2(vPPS);
		r = aux1.add2(fYG);

		return r;
	}

	//��������������������������������������������������������������������������������������������������������������������������������������������
	// See the equation (3.7) Penna (2011)
	// 23/07/2012
	//��������������������������������������������������������������������������������������������������������������������������������������������
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return vector
	 */
	protected IVector getYieldGrad(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		IVector dfds = this.getYieldGradStress(am, mat, cv, previous); 
		IVector dfdp = this.getYieldGradInternalVar(am, mat, cv, previous); 
		//IVector dqdy = this.get...
		int size = dfds.getSize() + dfdp.getSize();//+dqdy.getSize();
		IVector fYG = new IVector(size);
		for (int i = 0; i < dfds.getSize(); i++) {
			fYG.setElement(i, dfds.getElement(i));
		}
		for (int i = dfds.getSize(); i < (dfds.getSize() + dfdp.getSize()); i++) {
			fYG.setElement(i, dfdp.getElement(i - dfds.getSize()));
		}
		for (int i = (dfds.getSize() + dfdp.getSize()); i < fYG.getSize(); i++) {
			fYG.setElement(i, dfdp.getElement(i - (dfds.getSize() + dfdp.getSize())));
		}
		return fYG;
	}

	//��������������������������������������������������������������������������������������������������������������������������������������������
	// Stress gradient df/ds.
	// 23/07/2012
	//��������������������������������������������������������������������������������������������������������������������������������������������
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return vector
	 */
	public IVector getYieldGradStress(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		Tensor t = this.getStressBasedLoadingFunctionPotential(am, mat, cv); 
		IVector r = am.getActiveInternalVariablesVector(t.getTensor());
		// O m�todo getYieldGradStress(...) tem que ser reduzido pelo getActiveInternalVariablesVector(...)
		// para ser coerente com o algoritmo de retorno em rela��o �s componentes de
		// deforma��o.
		// Sigma12 = G*Epsilon12
		// Tau12 = G*Gamma12
		// onde: Gamma12 = 2*Epsilon12
		// ou: Gamma12/25 = Epsilon12
		return r;
	}

	//��������������������������������������������������������������������������������������������������������������������������������������������
	// Internal variables gradient df/dp = -1. See the equation (2.58) Monteiro (2012)
	// 19/07/2012
	//��������������������������������������������������������������������������������������������������������������������������������������������
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return vector
	 */
	private IVector getYieldGradInternalVar(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		IVector fYGIV = new IVector(1);
		fYGIV.setElement(0, -1.0); 
		return fYGIV;
	}

	//��������������������������������������������������������������������������������������������������������������������������������������������
	//      GENERAL CLOSEST POINT PROJECTION ITERATION. "Computational Inelasticity", chapters 3 (page 146) and 5. (Simo and Hughes, 1998)
	//��������������������������������������������������������������������������������������������������������������������������������������������

	//��������������������������������������������������������������������������������������������������������������������������������������������
	// Second derivative of F with respect to the sigma s  
	// 19/07/2012
	//�������������������������������������������������������������������������������������������������������������������������������������������� 
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return vector
	 */
	protected IMatrix getD2FDS2(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		double d = ((Double) cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE));
		double v1 = 1.0 / (1.0 - d); 
		double qvm = Math.sqrt(3.0 * this.getJ2(cv)) * v1;
		Tensor m = this.getStressBasedInelasticPotential(am, mat, cv); 
		double normM = Math.sqrt(m.ijDOTij(m).getElement(0, 0));
		Tensor a = m.scale2(1.0 / normM);

		Tensor g = new Tensor(2);
		g.getTensor().setIdentity();
		Tensor i = new Tensor(4);
		i.setTensor((g.ikVECjl(g)).getTensor());

		Tensor v2 = g.ijVECkl(g); 
		Tensor v3 = i.sub3(v2.scale2(1.0 / 3.0)); 
		Tensor v4 = v3.sub3(a.ijVECkl(a)); 
		Tensor d2fds2 = new Tensor(4);
		d2fds2 = v4.scale2(3.0 / (qvm * 2.0));

		return am.reduceToMatrix(d2fds2);
	}

	//��������������������������������������������������������������������������������������������������������������������������������������������
	// Second derivative of F with respect to the internal variable p 
	// 19/07/2012
	//��������������������������������������������������������������������������������������������������������������������������������������������  
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return matrix
	 */
	protected IMatrix getD2FDP2(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) { 
		Tensor d2fdp2 = new Tensor(4);
		return am.reduceToMatrix(d2fdp2);
	}

	//��������������������������������������������������������������������������������������������������������������������������������������������
	// Second derivative of F with respect to the sigma s and to the internal variable p 
	// 19/07/2012
	//��������������������������������������������������������������������������������������������������������������������������������������������
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return matrix
	 */
	protected IMatrix getD2FDSDP(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		Tensor d2fdsdp = new Tensor(4);
		return am.reduceToMatrix(d2fdsdp);
	}

	//��������������������������������������������������������������������������������������������������������������������������������������������
	// Second derivative of F with respect to the internal variable p and to the sigma s
	// 19/07/2012
	//�������������������������������������������������������������������������������������������������������������������������������������������� 
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return matrix
	 */
	protected IMatrix getD2FDPDS(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		Tensor d2fdpds = new Tensor(4);
		return am.reduceToMatrix(d2fdpds);
	}

	//��������������������������������������������������������������������������������������������������������������������������������������������
	// We have to add five new derivatives related to the damage surface (criterion to the intact material's boundary - function Q).
	// Check if it is necessary to show explicitly this function: attemp done below.
	// 23/07/2012: Degradation function Q. See the equation (2.54) (Monteiro, 2012).
	//��������������������������������������������������������������������������������������������������������������������������������������������
	/**(non-Javadoc).
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return Degradation function Q (damage surface)
	 */
	protected double getDamageFunction(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		Tensor stressTensor = new Tensor(((Tensor) cv.get(SLFEPCMLemaitre.STRESS_TENSOR)));
		Tensor complianceTensor = this.getComplianceTensor(am, mat, cv); 
		double d = ((Double) cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE));
		double r = mat.getMaterialValues(LemaitreMaterial.CONSTANT_R); 
		double s = mat.getMaterialValues(LemaitreMaterial.CONSTANT_S);
		double v1 = 1.0 / (1.0 - d); 
		double y = Math.pow(v1, 2) * (-(1.0 / 2.0)) * (stressTensor.ijDOTij(complianceTensor.ijklDOTkl(stressTensor))).getElement(0, 0); 
		double v2 = 1.0 / (s + 1.0);
		double v3 = Math.pow(-y / r, s + 1.0);
		double v4 = r * v1 * v2 * v3;
		return this.getLoadingFunction(am, mat, cv, previous) + v4; 
	}

	//�������������������������������������������������������������������������������������������������������������������������������������������� 
	// Second derivative of Q with respect to the thermodynamical force coupled with the damage variable -Y 
	// 24/07/2012
	//��������������������������������������������������������������������������������������������������������������������������������������������
	/**(non-Javadoc).
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return vector
	 */
	protected IMatrix getD2QDY2(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		Tensor stressTensor = new Tensor(((Tensor) cv.get(SLFEPCMLemaitre.STRESS_TENSOR)));
		Tensor complianceTensor = this.getComplianceTensor(am, mat, cv); 
		double d = ((Double) cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE));
		double r = mat.getMaterialValues(LemaitreMaterial.CONSTANT_R); 
		double s = mat.getMaterialValues(LemaitreMaterial.CONSTANT_S);
		double v1 = 1.0 / (1.0 - d);
		double v2 = 1.0 / (r);
		double y = Math.pow(v1, 2) * (-(1.0 / 2.0)) * (stressTensor.ijDOTij(complianceTensor.ijklDOTkl(stressTensor))).getElement(0, 0);
		double v3 = Math.pow(-y * v2, s - 1.0);
		double d2qdy2 = s * v1 * v2 * v3;
		IMatrix aux = new IMatrix(1,1);
		aux.setElement(0,0,d2qdy2);
		return aux;
	}
	
//	protected IMatrix getD2QDY2(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
//		Tensor stressTensor = new Tensor(((Tensor) cv.get(SLFEPCMLemaitre.STRESS_TENSOR)));
//		Tensor complianceTensor = this.getComplianceTensor(am, mat, cv); 
//		double d = ((Double) cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE));
//		double r = mat.getMaterialValues(LemaitreMaterial.CONSTANT_R); 
//		double s = mat.getMaterialValues(LemaitreMaterial.CONSTANT_S);
//		double v1 = 1.0 / (1.0 - d);
//		double v2 = 1.0 / (r);
//		double y = Math.pow(v1, 2) * (-(1.0 / 2.0)) * (stressTensor.ijDOTij(complianceTensor.ijklDOTkl(stressTensor))).getElement(0, 0);
//		double v3 = Math.pow(-y * v2, s - 1.0);
//		Tensor d2qdy2 = new Tensor (4);
//		d2qdy2 = s * v1 * v2 * v3;
//		return am.reduceToMatrix(d2qdy2);
//	}
	
//	protected IMatrix getD2FDS2(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
//		double d = ((Double) cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE));
//		double v1 = 1.0 / (1.0 - d); 
//		double qvm = Math.sqrt(3.0 * this.getJ2(cv)) * v1;
//		Tensor m = this.getStressBasedInelasticPotential(am, mat, cv); 
//		double normM = Math.sqrt(m.ijDOTij(m).getElement(0, 0));
//		Tensor a = m.scale2(1.0 / normM);
//
//		Tensor g = new Tensor(2);
//		g.getTensor().setIdentity();
//		Tensor i = new Tensor(4);
//		i.setTensor((g.ikVECjl(g)).getTensor());
//
//		Tensor v2 = g.ijVECkl(g); 
//		Tensor v3 = i.sub3(v2.scale2(1.0 / 3.0)); 
//		Tensor v4 = v3.sub3(a.ijVECkl(a)); 
//		Tensor d2fds2 = new Tensor(4);
//		d2fds2 = v4.scale2(3.0 / (qvm * 2.0));
//
//		return am.reduceToMatrix(d2fds2);
//	}

	//�������������������������������������������������������������������������������������������������������������������������������������������� 
	// Second derivative of Q with respect to the thermodynamical force coupled with the damage variable -Y and to the sigma s
	// 24/07/2012
	//��������������������������������������������������������������������������������������������������������������������������������������������
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return matrix
	 */
	protected IMatrix getD2QDYDS(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) { 
		Tensor d2qdyds = new Tensor(0);
		return am.reduceToMatrix(d2qdyds);
	}

	//�������������������������������������������������������������������������������������������������������������������������������������������� 
	// Second derivative of Q with respect to the thermodynamical force coupled with the damage variable -Y and to the internal variable p
	// 24/07/2012
	//��������������������������������������������������������������������������������������������������������������������������������������������

	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return matrix
	 */
	protected IMatrix getD2QDYDP(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) { 
		Tensor d2qdydp = new Tensor(0);
		return am.reduceToMatrix(d2qdydp);
	}

	//�������������������������������������������������������������������������������������������������������������������������������������������� 
	// Second derivative of Q with respect to the sigma s and to the thermodynamical force coupled with the damage variable -Y
	//��������������������������������������������������������������������������������������������������������������������������������������������
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return matrix
	 */
	protected IMatrix getD2QDSDY(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) { 
		Tensor d2qdsdy = new Tensor(0);
		return am.reduceToMatrix(d2qdsdy);
	}

	//�������������������������������������������������������������������������������������������������������������������������������������������� 
	// Second derivative of Q with respect to the internal variable p and to the thermodynamical force coupled with the damage variable -Y 
	// 24/07/2012
	//��������������������������������������������������������������������������������������������������������������������������������������������
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return matrix
	 */
	protected IMatrix getD2QDPDY(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) { 
		Tensor d2qdpdy = new Tensor(0);
		return am.reduceToMatrix(d2qdpdy);
	}

	//	protected double getD2QDPDY(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) { 
	//		double d2qdpdy = 0;
	//		return d2qdpdy;

	
	//��������������������������������������������������������������������������������������������������������������������������������������������
	// Moduli tangent consistent D. Item 3 (closest point)
	// 17/07/2012
	//��������������������������������������������������������������������������������������������������������������������������������������������
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return matrix
	 */
	protected IMatrix getModuliTangentConsistent(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		IMatrix d = new IMatrix(this.getNumHardeningInternalVariables(), this.getNumHardeningInternalVariables());
		d.setZero();
		if (this.getNumHardeningInternalVariables() != 0) {
			double h = mat.getMaterialValues(LemaitreMaterial.HARDENING_MODULUS);
			d.setElement(0, 0, h);
		}
		return d;
	}


	//��������������������������������������������������������������������������������������������������������������������������������������������
	// Heissian matrix. Consistent tangent moduli called t
	// 25/07/2012
	//��������������������������������������������������������������������������������������������������������������������������������������������
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getHeissianMatrix(br.ufmg.dees.insane.util.linearAlgebra.IMatrix, br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param t matrix
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return matrix
	 */
	protected IMatrix getHeissianMatrix(IMatrix d, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		IMatrix compliance = am.getCompliance(mat.getPs());
		int size = compliance.getNumCol() + d.getNumCol(); // + y.getNumCol();

		double dGamma = (Double) cv.get(SLFEPCMLemaitre.PLASTIC_MULTIPLIER);
		IMatrix d2fds2 = this.getD2FDS2(am, mat, cv, previous);

		IMatrix heissian = new IMatrix(size, size);
		heissian.setZero();
		for (int i = 0; i < compliance.getNumRow(); i++) {
			for (int j = 0; j < compliance.getNumCol(); j++) {
				double delta = dGamma * d2fds2.getElement(i, j);
				double value = compliance.getElement(i, j) + delta;
				heissian.setElement(i, j, value);
			}
		}
		IMatrix v1 = d.inverse();
		IMatrix d2fdp2 = this.getD2FDP2(am, mat, cv, previous);
		for (int i = compliance.getNumRow(); i < (compliance.getNumCol() + d.getNumCol()); i++) {
			for (int j = compliance.getNumCol(); j < (compliance.getNumCol() + d.getNumCol()); j++) {
				double value = v1.getElement(i - compliance.getNumRow(), j - compliance.getNumCol()) + dGamma * d2fdp2.getElement(i - compliance.getNumRow(), j - compliance.getNumCol());
				heissian.setElement(i, j, value);
			}
		}
		
		IMatrix v2 = new IMatrix(1,1);//y.inverse();
		IMatrix d2qdy2 = this.getD2QDY2(am, mat, cv, previous);
		for (int i = (compliance.getNumCol() + d.getNumCol()); i < heissian.getNumRow(); i++) {
			for (int j = (compliance.getNumCol() + d.getNumCol()); j < heissian.getNumCol(); j++) {
				double value = v2.getElement(i - (compliance.getNumCol() + d.getNumCol()), j - (compliance.getNumCol() + d.getNumCol())) + dGamma * d2qdy2.getElement(i - (compliance.getNumCol() + d.getNumCol()), j - (compliance.getNumCol() + d.getNumCol()));
				heissian.setElement(i, j, value);
			}
		}

		return heissian;
	}

	//��������������������������������������������������������������������������������������������������������������������������������������������
	// Operator
	// 17/07/2012
	//��������������������������������������������������������������������������������������������������������������������������������������������
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getHeissianMatrix(br.ufmg.dees.insane.util.linearAlgebra.IMatrix, br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param d matrix
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return matrix
	 */
	protected IMatrix getOperator(IMatrix d, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		IMatrix compliance = am.getCompliance(mat.getPs());
		int size = compliance.getNumCol() + d.getNumCol(); // + y.getNumCol();;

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

		IMatrix v2 = new IMatrix(1,1);//y.inverse();
		for (int i = (compliance.getNumCol() + d.getNumCol()); i < heissian.getNumRow(); i++) {
			for (int j = (compliance.getNumCol() + d.getNumCol()); j < heissian.getNumCol(); j++) {
				double value = v2.getElement(i - (compliance.getNumCol() + d.getNumCol()), j - (compliance.getNumCol() + d.getNumCol()));
				heissian.setElement(i, j, value);
			}
		}
		
		return heissian;
	}

	@Override
	protected Tensor getPlasticStrainsIncrements(IVector vector, AnalysisModel am) { // incrementos de deforma��es pl�sticas
		Tensor dep = new Tensor(2);
		dep.setTensor(am.getActiveInternalVariablesTensor(vector));
		return dep;
	}

	@Override
	protected IVector getInternalVariblesIncrements(IVector vector, AnalysisModel am) { //incrementos das vari�veis internas
		int size = am.getNumberOfInternalVariables();
		IVector dalpha = new IVector(getNumHardeningInternalVariables()+getNumDamageInternalVariables());
		for (int i = size; i < vector.getSize()+getNumHardeningInternalVariables(); i++) {
			dalpha.setElement(i - size, vector.getElement(i));
		}
		for (int i = vector.getSize()+getNumHardeningInternalVariables(); i < vector.getSize(); i++) {
			dalpha.setElement(i - (vector.getSize()+getNumHardeningInternalVariables()), vector.getElement(i));
		}
		return dalpha;
	}


	//��������������������������������������������������������������������������������������������������������������������������������������������
	// Update
	// 19/07/2012
	//��������������������������������������������������������������������������������������������������������������������������������������������
	/**
	 * {@inheritDoc}
	 * @throws Exception
	 */
	public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		// this.unLoadLaw(e, am, mat, cv, previous);
	}


	/**
	 * The method computes the unload law. // Lei de descarregamento
	 * @param e strain eigenvalues.
	 * @param am analysis model.
	 * @param mat material.
	 * @param cv constitutive variables.
	 * @param previous constitutive variables.
	 */
	protected void unLoadLaw(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {

	}

	/** {@inheritDoc} */
	public int getNumberOfPreviousVariables() { // verificar quais e quantas s�o as vari�veis pr�vias do modelo
		return 6;
	}

	/** {@inheritDoc} */
	public int getNumberOfVariables() {
		return 6;
	}

	/**
	 * @return Return the number of hardening internal variables.
	 */
	public int getNumDamageInternalVariables() {
		return numDamageInternalVar;
	}
	
	/**
	 * @return Return the number of hardening internal variables.
	 */
	public int getNumHardeningInternalVariables() {
		return numHardeningInternalVar;
	}

	//��������������������������������������������������������������������������������������������������������������������������������������������
	// Init
	// 19/07/2012
	//��������������������������������������������������������������������������������������������������������������������������������������������
	/** {@inheritDoc} */
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
		if (mat.getMaterialValues(LemaitreMaterial.HARDENING_MODULUS) == 0.0) {
			this.numHardeningInternalVar = 0;
		}
		Tensor strp = new Tensor(2); 
		IVector aux = new IVector(getNumHardeningInternalVariables());
		previous.put(SLFEPCMLemaitre.TOTAL_STRAIN_VECTOR, new IVector(am.getNumberOfInternalVariables()));
		previous.put(SLFEPCMLemaitre.STRESS_TENSOR, strp); 
		previous.put(SLFEPCMLemaitre.PLASTIC_STRAIN, strp);
		previous.put(SLFEPCMLemaitre.INTERNAL_VARIABLES, aux);
		previous.put(SLFEPCMLemaitre.ALPHA, aux);
		previous.put(SLFEPCMLemaitre.PLASTIC_MULTIPLIER, 0.0); 
		previous.put(SLFEPCMLemaitre.LOADING_FUNCTION, new Double(0.0)); 
		previous.put(SLFEPCMLemaitre.SCALAR_DAMAGE, 0.0);
		double k0 = ((LemaitreMaterial) mat).getMaterialValues(LemaitreMaterial.YIELDING); 
		previous.put(SLFEPCMLemaitre.KAPPA, k0);

		cv.put(SLFEPCMLemaitre.TOTAL_STRAIN_VECTOR, new IVector(am.getNumberOfInternalVariables()));
		cv.put(SLFEPCMLemaitre.STRESS_TENSOR, strp);
		cv.put(SLFEPCMLemaitre.PLASTIC_STRAIN, strp);
		cv.put(SLFEPCMLemaitre.INTERNAL_VARIABLES, aux);
		cv.put(SLFEPCMLemaitre.ALPHA, aux);
		cv.put(SLFEPCMLemaitre.PLASTIC_MULTIPLIER, 0.0);
		cv.put(SLFEPCMLemaitre.LOADING_FUNCTION, new Double(0.0));
		cv.put(SLFEPCMLemaitre.SCALAR_DAMAGE, 0.0);
		cv.put(SLFEPCMLemaitre.KAPPA, k0);

		cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
		cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
	}




	/** {@inheritDoc} */
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(SLFEPCMLemaitre.LOADING_FUNCTION, cv.get(SLFEPCMLemaitre.LOADING_FUNCTION));
		previous.put(SLFEPCMLemaitre.KAPPA, cv.get(SLFEPCMLemaitre.KAPPA));
		previous.put(SLFEPCMLemaitre.PLASTIC_MULTIPLIER, cv.get(SLFEPCMLemaitre.PLASTIC_MULTIPLIER));
		previous.put(SLFEPCMLemaitre.ALPHA, cv.get(SLFEPCMLemaitre.ALPHA));
		previous.put(SLFEPCMLemaitre.INTERNAL_VARIABLES, cv.get(SLFEPCMLemaitre.INTERNAL_VARIABLES));
		previous.put(SLFEPCMLemaitre.PLASTIC_STRAIN, cv.get(SLFEPCMLemaitre.PLASTIC_STRAIN));
		previous.put(SLFEPCMLemaitre.STRESS_TENSOR, cv.get(SLFEPCMLemaitre.STRESS_TENSOR));
		previous.put(SLFEPCMLemaitre.TOTAL_STRAIN_VECTOR, cv.get(SLFEPCMLemaitre.TOTAL_STRAIN_VECTOR));
	}

}


