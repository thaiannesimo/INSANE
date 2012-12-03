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
//import br.ufmg.dees.insane.analysisModel.PlaneStress; 28/11
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.material.LemaitreMaterial;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;
//import br.ufmg.dees.insane.materialMedia.material.ElastoPlasticMaterial;

/**
 * This class represents the Lemaitre's Elastoplastic Damage Constitutive Model (1985). 
 * The papers "A continuous damage mechanics model for ductile fracture" and "Coupled elasto-plasticity and damage constitutive equations" (Lemaitre 1985 a,b) are used.
 * The book "Computational Methods for Plasticity: Theory and Applications" (Neto et al., 2008) describes this model (chapter 12). The item 12.4 - A simplified version of Lemaitre's model - presents the "Two-equation system" (Return Mapping Algorithm).
 * The Section 6.14 - Isotropic and Anisotropic Damage Law of Evolution (Lemaitre and Desmorat, 2001) - of the Handbook of Materials Behavior Models presents the  Lemaitre's parameters r and s to concrete.
 * The paper "An one-dimensional implementation of a coupled elasto-plastic model for ductile damage" (Esmaeili and Öchsner, 2011) presents the matrix scheme and the Newton-Raphson iteration.
 * @author Anelize Borges Monteiro, Samuel Silva Penna, Roque Pitangueira
 * @since 25/06/2012; last modified 03/12/2012
 */
public class SLFEPCMLemaitre extends ElastoPlasticConstitutiveModelFilter implements Serializable {

	private static final long serialVersionUID = 1L;

	public static final String SCALAR_DAMAGE = "SCALAR_DAMAGE";
	private int numHardeningInternalVar = 1; 
	private int numDamageInternalVar = 1; // verificar

	/** The tolerance used to verify plastification. */
	private final double tol = 0.00000001;
	/** The number maximum of iteractions. */
	private final int maxIte = 1000;
	private boolean conv = false;

	/** Constructs this Constitutive Model. */
	public SLFEPCMLemaitre() {

	}

	//.........................................................
	// Secant tensor. See the equation (2.50) (Monteiro, 2012)
	// 09/07 - 22/11/2012
	//.........................................................
	/**
	 * @param am The analysis model.
	 * @param mat The material model.
	 * @param cv The constitutive variables.
	 * @return The secant tensor.
	 */
	@Override
	public Tensor getSecantTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		double d = ((Double) (cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE))); 
		Tensor secantTensor = this.getElasticTensor(am, mat, cv).scale(1.0 - d);
		return secantTensor;
	}


	//...................................................................................................
	// Thermodynamical force coupled with the damage variable Y. See the equation (2.49) (Monteiro, 2012)
	// 31/07/2012
	//...................................................................................................
	/**
	 * @param am Analysis model
	 * @param mat Material
	 * @param cv Constitutive variables
	 * @return The thermodynamical force coupled with the damage variable (Y)
	 */
	private IMatrix getY(AnalysisModel am, Material mat, HashMap<Object, Object> cv) { 
		Tensor stressTensor = new Tensor(((Tensor) cv.get(SLFEPCMLemaitre.STRESS_TENSOR)));
		Tensor complianceTensor = this.getComplianceTensor(am, mat, cv); 
		double d = ((Double) cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE)); 
		double v1 = 1.0 / (1.0 - d);  
		double aux = Math.pow(v1, 2) * ((-1.0 / 2.0)) * (stressTensor.ijDOTij(complianceTensor.ijklDOTkl(stressTensor))).getElement(0, 0); // Check the sign  
		IMatrix y = new IMatrix(1, 1);
		y.setElement(0, 0, aux);
		return y; 
	}

	//...................................................................................................
	// The first derivative of Q with respect to the Y (DQDY). See the equation (2.69) (Monteiro, 2012)
	// 31/07/2012
	//...................................................................................................
	/**
	 * @param am Analysis model
	 * @param mat Material
	 * @param cv Constitutive variables
	 * @return The first derivative of Q with respect to the -Y
	 */
	public IMatrix getDQDY(AnalysisModel am, Material mat, HashMap<Object, Object> cv) { 
		double d = ((Double) cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE)); 
		double r = mat.getMaterialValues(LemaitreMaterial.CONSTANT_R); // MPa/unidade similar 
		double s = mat.getMaterialValues(LemaitreMaterial.CONSTANT_S); // adimensional

		double v1 = 1.0 / (1.0 - d);  
		double aux = v1 * Math.pow(-this.getY(am, mat, cv).getElement(0, 0) / r, s); // Check the sign   
		IMatrix dqdy = new IMatrix(1, 1);
		dqdy.setElement(0, 0, aux);
		return dqdy; 

	}

	//..........................................................................................................................................
	// Inelastic potential stress based m. See the equations (3.78), (3.94) and (3.143) (Penna, 2011) and the equation (2.71) (Monteiro, 2012)
	// 20/07/2012 - 31/07
	//..........................................................................................................................................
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
		double v2 = v1 * Math.pow(-this.getY(am, mat, cv).getElement(0, 0) / r, s); // Check the sign - Utilizar y2!
		Tensor m = new Tensor(complianceTensor);
		return m.ijklDOTkl(stressTensor).scale(v2);
	}

	//..........................................................................................
	// Inelastic potential strain based mb. See the equation (3.69a) (Penna, 2011)
	// 20/07/2012
	//..........................................................................................
	/**
	 * @param am Analysis model
	 * @param mat Material
	 * @param cv Constitutive variables
	 * @return mb It returns the inelastic potential strain based
	 */
	@Override
	public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) { 
		Tensor elasticTensor = this.getElasticTensor(am, mat, cv); 
		Tensor mb = new Tensor(elasticTensor);
		mb.scale(-1.0); 
		return mb.ijklDOTkl(this.getStressBasedInelasticPotential(am, mat, cv));
	}

	//..........................................................................................
	// Loading function potential stress based n. See the equation (2.73) (Monteiro, 2012)
	// 20/07/2012
	//..........................................................................................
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

	//..........................................................................................
	// Loading function potential strain based nb. See the equation (3.69c) (Penna, 2011)
	// 20/07/2012
	//..........................................................................................
	/**
	 * @param am Analysis model
	 * @param mat Material
	 * @param cv Constitutive variables
	 * @return nb It returns the loading function potential strain based
	 */
	@Override
	public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor nb = new Tensor(2); 
		nb = this.getSecantTensor(am, mat, cv).ijklDOTkl(this.getStressBasedLoadingFunctionPotential(am, mat, cv)); 
		return nb; 
	}

	//....................................
	// Hardening/softening potential H
	// 05/09/2012
	//....................................
	/** {@inheritDoc} */
	@Override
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

	//	//	//..........................................................................................
	//	//	// Deviator tensor's second invariant (J2). See the equation (4.11) Penna (2011).
	//	//	// To construct the loading function
	//	//	// 04/07/2012
	//	//	//..........................................................................................
	//	/**
	//	 * @param cv cv.
	//	 * @return j2.
	//	 */
	//	private double getJ2(HashMap<Object, Object> cv) {
	//		Tensor sig = new Tensor((Tensor) cv.get(SLFEPCMLemaitre.STRESS_TENSOR));
	//		double tr = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
	//		Tensor aux = new Tensor(2);
	//		aux.setElement(0, 0, -(1.0 / 3.0) * tr);
	//		aux.setElement(1, 1, -(1.0 / 3.0) * tr);
	//		aux.setElement(2, 2, -(1.0 / 3.0) * tr);
	//		Tensor s = sig.add2(aux);
	//		Tensor fi = s.ijDOTij(s);
	//		fi.scale(1.0 / 2.0);
	//		return fi.getElement(0, 0);
	//	}

	//	//..............................................................................................................
	//	// Loading function F (loading surface; elastic boundary criterion). See the equation (2.52) (Monteiro, 2012).
	//	// 09/07/2012 - 28/11
	//	//..............................................................................................................
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getLoadingFunction(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return Loading function F
	 */
	@Override
	protected double getLoadingFunction(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		//			double j2 = this.getJ2(cv);
		//			double d = ((Double) cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE));
		//			double v1 = 1.0 / (1.0 - d); 
		//		//	double q = ((IVector) cv.get(SLFEPCMLemaitre.INTERNAL_VARIABLES)).getElement(0); 
		//			double s0 = mat.getMaterialValues(LemaitreMaterial.YIELDING); 
		//			double f = (Math.sqrt(3.0 * j2) * v1) - s0; // double f = (Math.sqrt(3.0 * j2) * v1) - s0 - q;  
		return 0; // return f;
	}


	//	//..............................................................................................................
	//	// Loading function F (loading surface; elastic boundary criterion). See the equation (2.52) (Monteiro, 2012).
	//	// 29/11
	//	//..............................................................................................................
	//	/**(non-Javadoc).
	//	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getLoadingFunction(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	//	 * @param am am
	//	 * @param mat mat
	//	 * @param cv cv
	//	 * @param previous pr
	//	 * @return Loading function F
	//	 */
	//	protected double getLoadingFunction(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
	//		double d = ((Double) cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE)); // previous
	//		double dGamma = ((Double) cv.get(SLFEPCMLemaitre.PLASTIC_MULTIPLIER)); // previous
	//		double v1 = (1.0 - d); 
	//		double shear = ((LemaitreMaterial) mat).getShearModulus();
	//		//	double q = ((IVector) cv.get(SLFEPCMLemaitre.INTERNAL_VARIABLES)).getElement(0); 
	//		double s0 = mat.getMaterialValues(LemaitreMaterial.YIELDING); 
	//		double qt = this.getEffElastic(cv);
	//		double f = qt - (3.0 * shear * dGamma / v1) - s0; // double f = (Math.sqrt(3.0 * j2) * v1) - s0 - q;  
	//		return f; 
	//
	//	}



	//..............................................................................................................
	// Loading function F (loading surface; elastic boundary criterion). See the equation (2.52) (Monteiro, 2012).
	// 29/11
	//..............................................................................................................
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getLoadingFunction(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param e e
	 * @param previous pr
	 * @return Loading function F
	 */
	public double getLoadingFunction2(Tensor e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		double d = ((Double) cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE)); // previous
		double dGamma = ((Double) cv.get(SLFEPCMLemaitre.PLASTIC_MULTIPLIER)); // previous
		double v1 = (1.0 - d); 
		double shear = ((LemaitreMaterial) mat).getShearModulus();
		//	double q = ((IVector) cv.get(SLFEPCMLemaitre.INTERNAL_VARIABLES)).getElement(0); 
		double s0 = mat.getMaterialValues(LemaitreMaterial.YIELDING); 
		double qt = this.getEffElastic(e, mat, cv);
		double f = qt - ((3.0 * shear * dGamma) / (v1)) - s0; // double f = (Math.sqrt(3.0 * j2) * v1) - s0 - q;  
		return f; 

	}


	//................................................................................................................................
	// We have to add five new derivatives related to the damage surface (criterion to the intact material's boundary - function Q).
	// Check if it is necessary to show explicitly this function: attemp done below.
	// 23/07/2012: Degradation function Q. See the equation (2.54) (Monteiro, 2012).
	//.................................................................................................................................
	//	/**(non-Javadoc).
	//	 * @param am am
	//	 * @param mat mat
	//	 * @param cv cv
	//	 * @param previous pr
	//	 * @return Degradation function Q (damage surface)
	//	 */
	//	protected double getDamageFunctionQ(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
	//		double d = ((Double) cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE));
	//		double r = mat.getMaterialValues(LemaitreMaterial.CONSTANT_R); 
	//		double s = mat.getMaterialValues(LemaitreMaterial.CONSTANT_S);
	//		double v1 = 1.0 / (1.0 - d); 
	//		double v2 = 1.0 / (s + 1.0);
	//		double v3 = Math.pow(-this.getY(am, mat, cv).getElement(0, 0) / r, s + 1.0); // Check the sign  
	//		double v4 = r * v1 * v2 * v3;
	//		return this.getLoadingFunction(am, mat, cv, previous) + v4; 
	//	}

	//..........................................................................................
	// Internal variables. 
	// 05/07/2012 - 28/11 - verificar
	//..........................................................................................
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getInternalVariables(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return vector.
	 */
	@Override
	protected IVector getInternalVariables(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		//		IVector q = new IVector(1);
		//		//		//IVector q = new IVector(2);
		//		double h = mat.getMaterialValues(LemaitreMaterial.HARDENING_MODULUS);  
		//		//		//double d = ((Double) cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE)); 
		//		double dGamma = ((IVector) cv.get(SLFEPCMLemaitre.PLASTIC_MULTIPLIER)).getElement(0); 
		//		double kappa = -dGamma * h; // Verificar o sinal
		//		q.setElement(0, kappa);
		//		//q.setElement(1, d);
		return null; // return null;
	}


	//	//..........................................................................................
	//	// Internal variables: Return-mapping algorithm
	//	// 03/12 
	//	//..........................................................................................
	//	/**(non-Javadoc).
	//	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getInternalVariables(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	//	 * @param am am
	//	 * @param mat mat
	//	 * @param cv cv
	//	 * @param previous pr
	//	 * @return vector.
	//	 */
	//	@Override
	//	protected IVector getInternalVariables(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
	//		IVector q = new IVector(1);
	//		//		//IVector q = new IVector(2);
	//		double h = mat.getMaterialValues(LemaitreMaterial.HARDENING_MODULUS);  
	//		//		//double d = ((Double) cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE)); 
	//		double dGamma = ((IVector) cv.get(SLFEPCMLemaitre.PLASTIC_MULTIPLIER)).getElement(0); 
	//		double kappa = -dGamma * h; // Verificar o sinal
	//		q.setElement(0, kappa);
	//		//		//q.setElement(1, d);
	//		return q; // return null;
	//	}


	//......................................................................................................................................
	//    GENERAL CLOSEST POINT PROJECTION ITERATION. "Computational Inelasticity", chapters 3 (page 146) and 5. (Simo and Hughes, 1998)
	//......................................................................................................................................

	//............
	//   ITEM 2
	//............

	//.................................
	// 1. Yield gradient stress df/ds 
	// 23/07/2012
	//.................................
	//	/**(non-Javadoc).
	//	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	//	 * @param am am
	//	 * @param mat mat
	//	 * @param cv cv
	//	 * @param previous pr
	//	 * @return The first derivative of F with respect to the sigma
	//	 */
	//	public IVector getYieldGradStress(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
	//		Tensor t = this.getStressBasedLoadingFunctionPotential(am, mat, cv); 
	//		IVector r = am.getActiveInternalVariablesVector(t.getTensor());
	//		// O mï¿½todo getYieldGradStress(...) tem que ser reduzido pelo getActiveInternalVariablesVector(...)
	//		// para ser coerente com o algoritmo de retorno em relaï¿½ï¿½o ï¿½s componentes de
	//		// deformaï¿½ï¿½o.
	//		// Sigma12 = G*Epsilon12
	//		// Tau12 = G*Gamma12
	//		// onde: Gamma12 = 2*Epsilon12
	//		// ou: Gamma12/25 = Epsilon12
	//		return r;
	//	}

	//.................................................
	// 2. Yield gradient internal variables df/dp = -1
	// 23/07/2012
	//.................................................
	//	/**(non-Javadoc).
	//	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	//	 * @param am am
	//	 * @param mat mat
	//	 * @param cv cv
	//	 * @param previous pr
	//	 * @return The first derivative of F with respect to the q
	//	 */
	//	private IVector getYieldGradInternalVar(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
	//		IVector fYGIV = new IVector(1);
	//		fYGIV.setElement(0, -1.0); 
	//		return fYGIV;
	//	}

	//.....................................................................
	// 3. Damage gradient dq/dy. See the equation (2.61) (Monteiro, 2012). 
	// 31/07/2012
	//.....................................................................
	//	/**(non-Javadoc).
	//	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	//	 * @param am am
	//	 * @param mat mat
	//	 * @param cv cv
	//	 * @param previous pr
	//	 * @return Function Q's damage gradient qDG
	//	 */
	//	private IVector getDamageGrad(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
	//		IVector qDG = new IVector(1);
	//		qDG.setElement(0, this.getDQDY(am, mat, cv).getElement(0, 0)); 
	//		return qDG;
	//	}

	//.........................
	// Yield gradient
	// 31/07/2012
	//.........................
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return Function F's yield gradient
	 */
	@Override
	protected IVector getYieldGrad(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		//		IVector dfds = this.getYieldGradStress(am, mat, cv, previous); 
		//		IVector dfdp = this.getYieldGradInternalVar(am, mat, cv, previous); 
		//		IVector dqdy = this.getDamageGrad(am, mat, cv, previous);
		//		int size = dfds.getSize() + dfdp.getSize() + dqdy.getSize();
		//		IVector fYG = new IVector(size);
		//		for (int i = 0; i < dfds.getSize(); i++) {
		//			fYG.setElement(i, dfds.getElement(i));
		//		}
		//		for (int i = dfds.getSize(); i < (dfds.getSize() + dfdp.getSize()); i++) {
		//			fYG.setElement(i, dfdp.getElement(i - dfds.getSize()));
		//		}
		//		for (int i = (dfds.getSize() + dfdp.getSize()); i < fYG.getSize(); i++) {
		//			fYG.setElement(i, dqdy.getElement(i - (dfds.getSize() + dfdp.getSize())));
		//		}
		//		return fYG;
		return null;
	}

	//...........................
	// Residual plastic flow R
	// 01/11/2012
	//...........................
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return vector
	 */
	@Override
	protected IVector getResidualPlasticFlow(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		//		double dGamma = (Double) cv.get(SLFEPCMLemaitre.PLASTIC_MULTIPLIER); // ElastoPlasticConstitutiveModelFilter
		//		IVector fYG = this.getYieldGrad(am, mat, cv, previous);
		//		fYG.scale(dGamma);
		//
		//		IVector pPS = am.getActiveInternalVariablesVector(((Tensor) previous.get(SLFEPCMLemaitre.PLASTIC_STRAIN)).getTensor()); // ElastoPlasticConstitutiveModelFilter
		//		IVector cPS = am.getActiveInternalVariablesVector(((Tensor) cv.get(SLFEPCMLemaitre.PLASTIC_STRAIN)).getTensor()); // ElastoPlasticConstitutiveModelFilter
		//		cPS = cPS.scale2(-1.0);
		//
		//		IVector pAlpha = (IVector) previous.get(SLFEPCMLemaitre.ALPHA); // ElastoPlasticConstitutiveModelFilter
		//		IVector cAlpha = (IVector) cv.get(SLFEPCMLemaitre.ALPHA); // ElastoPlasticConstitutiveModelFilter
		//		cAlpha = cAlpha.scale2(-1.0);
		//
		//		//		double pD = (Double) previous.get(SLFEPCMLemaitre.SCALAR_DAMAGE); 
		//		//		double cD = (Double) cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE);
		//		//		cD = cD * (-1.0);
		//
		//		int size = am.getNumberOfInternalVariables() + this.getNumHardeningInternalVariables() + this.getNumDamageInternalVariables();
		//
		//		IVector vPPS = new IVector(size); 
		//		for (int i = 0; i < am.getNumberOfInternalVariables(); i++) {
		//			vPPS.setElement(i, pPS.getElement(i));
		//		}
		//		for (int i = am.getNumberOfInternalVariables(); i < (am.getNumberOfInternalVariables() + this.getNumHardeningInternalVariables() + this.getNumDamageInternalVariables()); i++) {
		//			vPPS.setElement(i, pAlpha.getElement(i - am.getNumberOfInternalVariables()));
		//		}
		//		//		for (int i = (am.getNumberOfInternalVariables() + this.getNumHardeningInternalVariables()); i < size; i++) {
		//		//			vPPS.setElement(i, pD); 
		//		//		}
		//
		//		IVector vCPS = new IVector(size); 
		//		for (int i = 0; i < am.getNumberOfInternalVariables(); i++) {
		//			vCPS.setElement(i, cPS.getElement(i));
		//		}
		//		for (int i = am.getNumberOfInternalVariables(); i < (am.getNumberOfInternalVariables() + this.getNumHardeningInternalVariables() + this.getNumDamageInternalVariables()); i++) {
		//			vCPS.setElement(i, cAlpha.getElement((i - am.getNumberOfInternalVariables())));
		//		}
		//		//		for (int i = (am.getNumberOfInternalVariables() + this.getNumHardeningInternalVariables()); i < size; i++) {
		//		//			vCPS.setElement(i, cD); 
		//		//		}
		//
		//		IVector r = new IVector(fYG.getSize());
		//		IVector aux1 = vCPS.add2(vPPS);
		//		r = aux1.add2(fYG);
		//
		//		return r;
		return null;
	}

	//............
	//   ITEM 3
	//............

	//..........................................................................................
	// Second derivative of F with respect to the sigma s  
	// 05/09/2012
	//..........................................................................................
	//	/**(non-Javadoc).
	//	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	//	 * @param am am
	//	 * @param mat mat
	//	 * @param cv cv
	//	 * @param previous pr
	//	 * @return vector
	//	 */
	//	protected IMatrix getD2FDS2(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
	//		double d = ((Double) cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE));
	//		double v1 = 1.0 / (1.0 - d); 
	//		double qvm = Math.sqrt(3.0 * this.getJ2(cv)) * v1;
	//		Tensor n = this.getStressBasedLoadingFunctionPotential(am, mat, cv); 
	//		double normN = Math.sqrt(n.ijDOTij(n).getElement(0, 0));
	//		Tensor a = n.scale(1.0 / normN);
	//
	//		Tensor g = new Tensor(2);
	//		g.getTensor().setIdentity();
	//		Tensor i = new Tensor(4);
	//		i.setTensor((g.ikVECjl(g)).getTensor());
	//
	//		Tensor v2 = g.ijVECkl(g); 
	//		Tensor v3 = i.sub3(v2.scale(1.0 / 3.0));
	//		if (am instanceof PlaneStress) {
	//			Tensor p = new Tensor(4);
	//			p.setValue(1, 1, 1, 1, 2.0 / 3.0);
	//			p.setValue(1, 2, 1, 2, -1.0 / 3.0);
	//			p.setValue(2, 1, 2, 1, -1.0 / 3.0);
	//			p.setValue(2, 2, 2, 2, 2.0 / 3.0);
	//			p.setValue(3, 3, 3, 3, 2.0);
	//			v3 = p;
	//		}
	//		Tensor v4 = v3.sub3(a.ijVECkl(a)); 
	//		Tensor d2fds2 = new Tensor(4);
	//		d2fds2 = v4.scale(3.0 / (qvm * 2.0));
	//
	//		return am.reduceToMatrix(d2fds2);
	//	}

	//..........................................................................................
	// Second derivative of F with respect to the internal variable q 
	// 19/07/2012
	//..........................................................................................
	//	/**(non-Javadoc).
	//	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	//	 * @param am am
	//	 * @param mat mat
	//	 * @param cv cv
	//	 * @param previous pr
	//	 * @return matrix
	//	 */
	//	protected IMatrix getD2FDQ2(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) { 
	//		Tensor d2fdq2 = new Tensor(4);
	//		return am.reduceToMatrix(d2fdq2);
	//	}

	//..........................................................................................
	// Second derivative of F with respect to the sigma s and to the internal variable q 
	// 19/07/2012
	//..........................................................................................
	//	/**(non-Javadoc).
	//	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	//	 * @param am am
	//	 * @param mat mat
	//	 * @param cv cv
	//	 * @param previous pr
	//	 * @return matrix
	//	 */
	//	protected IMatrix getD2FDSDQ(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
	//		Tensor d2fdsdq = new Tensor(4);
	//		return am.reduceToMatrix(d2fdsdq);
	//	}

	//..........................................................................................
	// Second derivative of F with respect to the internal variable q and to the sigma s
	// 19/07/2012
	//..........................................................................................
	//	/**(non-Javadoc).
	//	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	//	 * @param am am
	//	 * @param mat mat
	//	 * @param cv cv
	//	 * @param previous pr
	//	 * @return matrix
	//	 */
	//	protected IMatrix getD2FDQDS(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
	//		Tensor d2fdqds = new Tensor(4);
	//		return am.reduceToMatrix(d2fdqds);
	//	}

	//.......................................................................................................
	// Second derivative of Q with respect to the thermodynamical force coupled with the damage variable -Y 
	// 03/08/2012
	//.......................................................................................................
	//	/**(non-Javadoc).
	//	 * @param am am
	//	 * @param mat mat
	//	 * @param cv cv
	//	 * @param previous pr
	//	 * @return vector
	//	 */
	//	protected IMatrix getD2QDY2(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
	//		double d = ((Double) cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE));
	//		double r = mat.getMaterialValues(LemaitreMaterial.CONSTANT_R); 
	//		double s = mat.getMaterialValues(LemaitreMaterial.CONSTANT_S);
	//		double v1 = 1.0 / (1.0 - d);
	//		double v2 = 1.0 / (r);
	//		double v3 = Math.pow(-this.getY(am, mat, cv).getElement(0, 0) * v2, s - 1.0); // Check the sign  
	//		double d2qdy2 = s * v1 * v2 * v3;
	//		IMatrix aux = new IMatrix(1, 1);
	//		aux.setElement(0, 0, d2qdy2);
	//		return aux; 
	//	}

	//.........................................................................................................................
	// Second derivative of Q with respect to the thermodynamical force coupled with the damage variable -Y and to the sigma s
	// 24/07/2012
	//.........................................................................................................................
	//	/**(non-Javadoc).
	//	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	//	 * @param am am
	//	 * @param mat mat
	//	 * @param cv cv
	//	 * @param previous pr
	//	 * @return matrix
	//	 */
	//	protected IMatrix getD2QDYDS(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) { 
	//		Tensor d2qdyds = new Tensor(0);
	//		return am.reduceToMatrix(d2qdyds);
	//	}

	//.....................................................................................................................................
	// Second derivative of Q with respect to the thermodynamical force coupled with the damage variable -Y and to the internal variable q
	// 24/07/2012
	//.....................................................................................................................................
	//	/**(non-Javadoc).
	//	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	//	 * @param am am
	//	 * @param mat mat
	//	 * @param cv cv
	//	 * @param previous pr
	//	 * @return matrix
	//	 */
	//	protected IMatrix getD2QDYDQ(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) { 
	//		Tensor d2qdydq = new Tensor(0);
	//		//		return d2qdydq.getTensor();
	//		return am.reduceToMatrix(d2qdydq);
	//	}

	//..........................................................................................................................
	// Second derivative of Q with respect to the sigma s and to the thermodynamical force coupled with the damage variable -Y
	//..........................................................................................................................
	//	/**(non-Javadoc).
	//	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	//	 * @param am am
	//	 * @param mat mat
	//	 * @param cv cv
	//	 * @param previous pr
	//	 * @return matrix
	//	 */
	//	protected IMatrix getD2QDSDY(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) { 
	//		Tensor d2qdsdy = new Tensor(0);
	//		return am.reduceToMatrix(d2qdsdy);
	//	}

	//......................................................................................................................................
	// Second derivative of Q with respect to the internal variable q and to the thermodynamical force coupled with the damage variable -Y 
	// 24/07/2012
	//......................................................................................................................................
	//	/**(non-Javadoc).
	//	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	//	 * @param am am
	//	 * @param mat mat
	//	 * @param cv cv
	//	 * @param previous pr
	//	 * @return matrix
	//	 */
	//	protected IMatrix getD2QDQDY(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) { 
	//		Tensor d2qdqdy = new Tensor(0);
	//		return am.reduceToMatrix(d2qdqdy);
	//	}

	//...............................
	// Moduli tangent consistent D
	// 17/07/2012
	//...............................
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return matrix
	 */
	@Override
	protected IMatrix getModuliTangentConsistent(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		//		IMatrix d = new IMatrix(this.getNumHardeningInternalVariables(), this.getNumHardeningInternalVariables());
		//		if (this.getNumHardeningInternalVariables() != 0) {
		//			double h = mat.getMaterialValues(LemaitreMaterial.HARDENING_MODULUS);
		//			d.setElement(0, 0, h);
		//		}
		//		return d;
		return null; //cuidado!!!
	}

	//.........................
	// Heissian matrix A
	// 31/07/2012
	//.........................
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getHeissianMatrix(br.ufmg.dees.insane.util.linearAlgebra.IMatrix, br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param d matrix
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return matrix
	 */
	@Override
	protected IMatrix getHeissianMatrix(IMatrix d, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		//		IMatrix compliance = am.getCompliance(mat.getPs());
		//		IMatrix y = this.getY(am, mat, cv);
		//		int size = compliance.getNumCol() + d.getNumCol() + y.getNumCol();
		//
		//		double dGamma = (Double) cv.get(SLFEPCMLemaitre.PLASTIC_MULTIPLIER);
		//		IMatrix d2fds2 = this.getD2FDS2(am, mat, cv, previous);
		//
		//		IMatrix heissian = new IMatrix(size, size);
		//		// First quadrant of the matrix Inv[A] of step 3 in the
		//		// general closest point algorithm - BOX 3.5, page 146
		//		for (int i = 0; i < compliance.getNumRow(); i++) {
		//			for (int j = 0; j < compliance.getNumCol(); j++) {
		//				double delta = dGamma * d2fds2.getElement(i, j);
		//				double value = compliance.getElement(i, j) + delta;
		//				heissian.setElement(i, j, value);
		//			}
		//		}
		//		// Fourth quadrant of the matrix Inv[A] of step 3 in the
		//		// general closest point algorithm - BOX 3.5, page 146
		//		IMatrix v1 = d.inverse();
		//		IMatrix d2fdq2 = this.getD2FDQ2(am, mat, cv, previous);
		//		for (int i = compliance.getNumRow(); i < (compliance.getNumCol() + d.getNumCol()); i++) {
		//			for (int j = compliance.getNumCol(); j < (compliance.getNumCol() + d.getNumCol()); j++) {
		//				double value = v1.getElement(i - compliance.getNumRow(), j - compliance.getNumCol()) + dGamma * d2fdq2.getElement(i - compliance.getNumRow(), j - compliance.getNumCol());
		//				heissian.setElement(i, j, value);
		//			}
		//		}
		//
		//		IMatrix v2 = y.inverse(); 
		//		IMatrix d2qdy2 = this.getD2QDY2(am, mat, cv, previous);
		//		for (int i = (compliance.getNumCol() + d.getNumCol()); i < heissian.getNumRow(); i++) {
		//			for (int j = (compliance.getNumCol() + d.getNumCol()); j < heissian.getNumCol(); j++) {
		//				double value = v2.getElement(i - (compliance.getNumCol() + d.getNumCol()), j - (compliance.getNumCol() + d.getNumCol())) + dGamma * d2qdy2.getElement(i - (compliance.getNumCol() + d.getNumCol()), j - (compliance.getNumCol() + d.getNumCol()));
		//				heissian.setElement(i, j, value);
		//			}
		//		}
		//
		//		return heissian;
		return null;
	}


	//.........................
	// Operator
	// 06/09/2012
	//.........................
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getHeissianMatrix(br.ufmg.dees.insane.util.linearAlgebra.IMatrix, br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param d matrix
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return matrix
	 */
	@Override
	protected IMatrix getOperator(IMatrix d, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		//		IMatrix compliance = am.getCompliance(mat.getPs());
		//		IMatrix y = this.getY(am, mat, cv); 
		//		int size = compliance.getNumCol() + d.getNumCol() + y.getNumCol();
		//
		//		IMatrix heissian = new IMatrix(size, size);
		//		for (int i = 0; i < compliance.getNumRow(); i++) {
		//			for (int j = 0; j < compliance.getNumCol(); j++) {
		//				double value = compliance.getElement(i, j);
		//				heissian.setElement(i, j, value);
		//			}
		//		}
		//		IMatrix aux = d.inverse();
		//
		//		for (int i = compliance.getNumRow(); i < heissian.getNumRow() - d.getNumRow(); i++) {
		//			for (int j = compliance.getNumCol(); j < heissian.getNumCol() - d.getNumCol(); j++) {
		//				double value = aux.getElement(i - compliance.getNumRow(), j - compliance.getNumCol());
		//				heissian.setElement(i, j, value);
		//			}
		//		}
		//
		//		IMatrix v2 = y.inverse();
		//		for (int i = (compliance.getNumRow() + d.getNumRow()); i < heissian.getNumRow(); i++) {
		//			for (int j = (compliance.getNumCol() + d.getNumCol()); j < heissian.getNumCol(); j++) {
		//				double value = v2.getElement(i - (compliance.getNumCol() + d.getNumCol()), j - (compliance.getNumCol() + d.getNumCol()));
		//				heissian.setElement(i, j, value);
		//			}
		//		}
		//
		//		return heissian;
		return null;
	}


	@Override
	protected Tensor getPlasticStrainsIncrements(IVector vector, AnalysisModel am) { 
		//		Tensor dep = new Tensor(2);
		//		dep.setTensor(am.getActiveInternalVariablesTensor(vector));
		//		return dep;
		return null;
	}

	@Override
	protected IVector getInternalVariblesIncrements(IVector vector, AnalysisModel am) { 
		//		int size = am.getNumberOfInternalVariables();
		//		IVector dalpha = new IVector(getNumHardeningInternalVariables() + getNumDamageInternalVariables());
		//		for (int i = size; i < vector.getSize() - getNumHardeningInternalVariables(); i++) {
		//			dalpha.setElement(i - size, vector.getElement(i));
		//		}
		//		for (int i = size + getNumHardeningInternalVariables(); i < vector.getSize(); i++) {
		//			dalpha.setElement(i - size, vector.getElement(i));
		//		}
		//		return dalpha;
		return null;
	}



	/**
	 * {@inheritDoc}
	 * @throws Exception
	 */
	@Override
	public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {

	}


	//......................................................................................
	//    RETURN MAPPING ALGORITHM. (Neto et. al., 2008) and (Esmaeili and Öchsner, 2011)
	//......................................................................................
	/**
	 * @param e Strain
	 * @param am Analysis Model
	 * @param mat Material
	 * @param cv Constitutive Variables
	 * @param previous Previous Variables
	 * @throws ReturnNotAchieved exception.
	 */
	public void returnMapping(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws ReturnNotAchieved {

		Tensor totalStrain = new Tensor(2);
		totalStrain.setTensor(am.getActiveInternalVariablesTensor(e));


		// 1. Initializing the variables
		
		int k = 0;
		double dGamma = 0.0;
		double d = new Double((Double) previous.get(SLFEPCMLemaitre.SCALAR_DAMAGE)); //>>> ou inicializa de 0?
		Tensor plasticStrain = new Tensor((Tensor) previous.get(ElastoPlasticConstitutiveModelFilter.PLASTIC_STRAIN));

		do { 
			// 2. Checking the yielding condition and evaluating the residuals flow rule and the
			// hardening law,computing the elastic stresses
			// Elastic predictor. Given the strain and the state variables at tn, evaluate the elastic trial state.

			Tensor elasticStrain = totalStrain.sub3(plasticStrain);
			double volElasticStrain = this.getVolElasticStrain(elasticStrain);
			double bulk = ((LemaitreMaterial) mat).getBulkModulus();			
			double volElasticStress = bulk * volElasticStrain;
			Tensor devElasticStress = this.getDevElasticStress(elasticStrain, mat);

			Tensor volElasticStressTensor = new Tensor(2);
			volElasticStressTensor.setValue(1, 1, volElasticStress);
			volElasticStressTensor.setValue(2, 2, volElasticStress);
			volElasticStressTensor.setValue(3, 3, volElasticStress);

			// Cálculo de q~ (effective elastic "trial" von Mises)			
			double v1 = (1.0 - (Double) cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE)); //previous
			double effElastic = this.getEffElastic(elasticStrain, mat, cv); //double effElastic = this.getEffElastic(elasticStrain, mat, cv);

			double shear = ((LemaitreMaterial) mat).getShearModulus();

			Tensor sigma = (((devElasticStress.scale(v1 - ((dGamma * 3.0 * shear) / (effElastic))))).add2(volElasticStressTensor.scale(v1))); 
			cv.put(ElastoPlasticConstitutiveModelFilter.STRESS_TENSOR, sigma);


			// computing hardening law - VERIFICAR
			//IVector q = this.getInternalVariables(am, mat, cv, previous);
			//cv.put(ElastoPlasticConstitutiveModelFilter.INTERNAL_VARIABLES, q);

			// computing the yielding condition
			double f = this.getLoadingFunction2(elasticStrain, am, mat, cv, previous);


			// Checking the convergence of the process and the plastic admissibility. Box 7.3, page 221. Neto et al. (2008).
			if (k == 0 && f <= tol) {
				conv = true;
				break;
			} else {
				conv = false; // Go to plastic step. Apply return mapping - use Newton-Raphson algorithm to solve the return mapping non linear system
			}
			if (k > maxIte) {
				conv = false;
				throw new ReturnNotAchieved(" Return Mapping ");
			}

			//...................................................................................................................................
			// 3. Cálculo de funções

			// Cálculo da função de carregamento residual (rF). Equação (12.42)
			//	double p = ((IVector) cv.get(SLFEPCMLemaitre.INTERNAL_VARIABLES)).getElement(0); 
			double s0 = mat.getMaterialValues(LemaitreMaterial.YIELDING);
			double residualF = effElastic - ((3.0 * shear * dGamma) / v1) - s0; //double residualF = effElastic - ((3 * shear * dGamma) / v1) - s0 - p;\


			// Cálculo da força termodinâmica acoplada ao dano Y. Equação (12.44)
			double aux1 = Math.pow((v1 * effElastic) - (3.0 * shear * dGamma), 2) / (6.0 * shear * Math.pow(v1, 2));
			double aux2 = Math.pow(volElasticStress, 2) / (2.0 * bulk);
			double y2 = aux1 + aux2;


			// Cálculo da função de dano residual (rD). Equação (12.43)
			double dprev = ((Double) previous.get(SLFEPCMLemaitre.SCALAR_DAMAGE));  //cv ou previous
			double r = mat.getMaterialValues(LemaitreMaterial.CONSTANT_R); 
			double s = mat.getMaterialValues(LemaitreMaterial.CONSTANT_S); 
			double residualD = (-d + dprev) + ((dGamma / v1) * (Math.pow(y2 / r, s))); 

			//...................................................................................................................................
			// 4. Cálculo das derivadas e da inversa do Jacobiano

			// First partial derivative of D with respect to dGamma
			double dDdgamma = ((1 / v1) * Math.pow((y2 / r), s) + (dGamma / v1) * (s / r) * Math.pow((y2 / r), s - 1) * (((-(v1) * effElastic) + 3 * shear * dGamma) / (Math.pow(v1, 2))));


			// First partial derivative of D with respect to D
			double aux3 = (dGamma * Math.pow((y2 / r), s)) / (Math.pow(v1, 2));
			double aux4 = (s * Math.pow(dGamma, 2) * ((v1 * effElastic) - 3 * shear * dGamma) * Math.pow((y2 / r), s - 1.0));
			double aux5 = (r * Math.pow(v1, 4));
			double dDdD = aux3 - (aux4 / (aux5)) - 1.0;

			// (dGamma * Math.pow((y2 / r), s)) / (Math.pow(v1, 2)) - (s * Math.pow(dGamma, 2) * ((v1 * effElastic) - 3 * shear * dGamma) * Math.pow((y2 / r), s - 1)) / (r * Math.pow(v1, 4) - 1);


			// First partial derivative of F with respect to dGamma  FALTA dsigma/ddgamma
			double dfdgamma = (-3 * shear / (v1));


			// First partial derivative of F with respect to D
			double dfdD = (-3 * shear * dGamma) / (Math.pow(v1, 2));


			// Inverse of Jacobian Matrix of the residual functions 
			IMatrix jacobianInverse = new IMatrix(2, 2);
			jacobianInverse.setElement(0, 0,  dDdD);
			jacobianInverse.setElement(0, 1, -dfdD);
			jacobianInverse.setElement(1, 0, -dDdgamma);
			jacobianInverse.setElement(1, 1, dfdgamma);
			double detJ = (dfdgamma * dDdD) - (dfdD * dDdgamma);
			jacobianInverse.scale(1 / detJ);

			//...................................................................................................................................
			// 5. Performing Newton-Raphson iteration: computing the increment of dGamma and D (vector delta v) 

			double d2Gamma = (-jacobianInverse.getElement(0, 0) * residualF) + (-jacobianInverse.getElement(0, 1) * residualD);
			double d2D = (-jacobianInverse.getElement(1, 0) * residualF) + (-jacobianInverse.getElement(1, 1) * residualD);

			//...................................................................................................................................
			// 6. Updating the state variables and the consistency parameters

			dGamma += d2Gamma;
			cv.put(ElastoPlasticConstitutiveModelFilter.PLASTIC_MULTIPLIER, dGamma);

			d += d2D;
			cv.put(SLFEPCMLemaitre.SCALAR_DAMAGE, d);


			Tensor al = (devElasticStress).ijDOTij(devElasticStress);
			Tensor plasticStrainINC = ((devElasticStress).scale2((1.0) / (Math.sqrt(al.getValue())))).scale2((Math.sqrt(3.0 / 2.0) * (dGamma) * (1.0 / v1)));

			plasticStrain = plasticStrain.add2(plasticStrainINC);
			cv.put(ElastoPlasticConstitutiveModelFilter.PLASTIC_STRAIN, plasticStrain);


			k++;
		} while (!conv);

		cv.put(ElastoPlasticConstitutiveModelFilter.PLASTIC_MULTIPLIER, dGamma);
		cv.put(SLFEPCMLemaitre.SCALAR_DAMAGE, d);
		cv.put(ElastoPlasticConstitutiveModelFilter.PLASTIC_STRAIN, plasticStrain);


		// end of "return mapping" method	
	}


	//...................................................
	//         RETURN MAPPING ALGORITHM'S METHODS
	//...................................................


	//	//	//.................................................................................................
	//	//	// Effective elastic trial von Mises equivalent stress (q~). Equation (12.32) (Neto et. al., 2008)
	//	//	// 28/11/2012
	//	//	//.................................................................................................
	//	/**
	//	 * @param cv cv
	//	 * @return Effective elastic trial von Mises equivalent stress
	//	 */
	//	private double getEffElastic(HashMap<Object, Object> cv) {
	//		double j2 = this.getJ2(cv);
	//		double v1 = 1.0 / (1.0 - (Double) cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE)); //verificar o dano
	//		double qt = (Math.sqrt(3.0 * j2) * v1); 
	//		return qt; 
	//	}


	//	//......................
	//	// Elastic strain trial
	//	// 28/11/2012
	//	//......................
	//	/**
	//	 * @param e e 
	//	 * @param am am
	//	 * @param previous previous
	//	 * @return The elastic strain - it will be performed the deviatoric/volumetric split
	//	 */
	//	private Tensor getElasticStrain(IVector e, AnalysisModel am, HashMap<Object, Object> previous) {
	//		Tensor totalStrain = new Tensor(2);
	//		totalStrain.setTensor(am.getActiveInternalVariablesTensor(e));
	//		Tensor plasticStrain = new Tensor((Tensor) previous.get(ElastoPlasticConstitutiveModelFilter.PLASTIC_STRAIN)); 
	//		Tensor elasticStrain = totalStrain.sub3(plasticStrain);
	//		return elasticStrain;
	//	}


	//........................................
	// Elastic strain's TRIAL volumetric part
	// 28/11/2012
	//........................................
	/**
	 * @param e e
	 * @return The trial volumetric elastic strain
	 * Equation (12.34) (Neto et. al., 2008)
	 */
	private double getVolElasticStrain(Tensor e) {
		double tr = e.getValue(1, 1) + e.getValue(2, 2) + e.getValue(3, 3);
		double volElasticStrain = ((1.0 / 3.0) * tr);
		return volElasticStrain;
	}


	//........................................
	// Elastic strain's TRIAL deviatoric part
	// 28/11/2012
	//........................................
	/**
	 * @param e e
	 * @return The trial deviatoric elastic strain
	 * Equation (12.34) (Neto et. al., 2008)
	 */
	private Tensor getDevElasticStrain(Tensor e) {
		Tensor volElasticStrain = new Tensor(2);
		volElasticStrain.setValue(1, 1, this.getVolElasticStrain(e));
		volElasticStrain.setValue(2, 2, this.getVolElasticStrain(e)); //.volumetricIdentity();
		volElasticStrain.setValue(3, 3, this.getVolElasticStrain(e));
		Tensor devElasticStrain = e.sub3(volElasticStrain); 
		return devElasticStrain;
	}

	//........................................
	// Elastic stress's deviatoric part
	// 29/11/2012
	//........................................
	/**
	 * @param e e
	 * @param mat mat
	 * @return The deviatoric elastic stress
	 * Equation () (Neto et. al., 2008)
	 */
	private Tensor getDevElasticStress(Tensor e, Material mat) {
		double shear = ((LemaitreMaterial) mat).getShearModulus();
		Tensor devElasticStrain = this.getDevElasticStrain(e);
		Tensor devElasticStress = devElasticStrain.scale2(2 * shear); 
		return devElasticStress;
	}



	//	......................................................
	//	 Cálculo de q~ (effective elastic "trial" von Mises)
	//	 30/11/2012 - comentado para teste - usado antes
	//	.....................................................
	/**
	 * @param e e
	 * @param mat mat
	 * @param cv cv
	 * @return effElastic q~
	 */
	private double getEffElastic(Tensor e, Material mat, HashMap<Object, Object> cv) {
		Tensor aux = this.getDevElasticStress(e, mat);
		Tensor al = (aux).ijDOTij(aux);
		double a = Math.sqrt(al.getValue());
		double v1 = (1.0 - (Double) cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE)); //previous
		double effElastic = a * Math.sqrt(3.0 / 2.0) * (1 / v1);
		return effElastic;

	}


	//
	//	//ESTES SETE MÉTODOS SERÃO ATUALIZADOS DENTRO DO RETURN-MAPPING
	//	//........................................
	//	// Elastic strain's volumetric part
	//	// 14/11/2012
	//	// Não utilizado (verificar protected)
	//	//........................................
	//	/**
	//	 * @param e e
	//	 * @param am am
	//	 * @param cv pr
	//	 * @return The volumetric elastic strain: equals to the volumetric elastic strain trial
	//	 * Equation (12.34) (Neto et. al., 2008)
	//	 */
	//	public double getVolElasticStrain(IVector e, AnalysisModel am, HashMap<Object, Object> cv) { //private
	//		double volElasticStrain = this.getVolElasticStrainTrial(e, am, cv);
	//		return volElasticStrain;
	//	}
	//
	//	//........................................
	//	// Elastic strain's deviatoric part
	//	// 14/11/2012
	//	// Não utilizado (verificar protected)
	//	//........................................
	//	/**
	//	 * @param e e
	//	 * @param am am
	//	 * @param cv cv
	//	 * @param mat mat
	//	 * @return The deviatoric elastic strain
	//	 * Equation (12.34) (Neto et. al., 2008)
	//	 */
	//	public Tensor getDevElasticStrain(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv) { // private
	//		double dGamma = 0.0; //verificar
	//		Tensor devElasticStrain = this.getDevElasticStrainTrial(e, am, cv).sub3((this.getStressBasedLoadingFunctionPotential(am, mat, cv)).scale(dGamma));
	//		return devElasticStrain;
	//	}
	//
	//
	//	//............................................
	//	// Stress tensor's TRIAL volumetric part (p~). 
	//	// 14/11/2012
	//	//...........................................
	//	/** 
	//	 * @param e e
	//	 * @param am am
	//	 * @param mat mat
	//	 * @param previous pr
	//	 * @return The trial volumetric stress
	//	 * Equation (12.36) (Neto et. al., 2008)
	//	 * 
	//	 */
	//	private double getVolStressTrial(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> previous) { 
	//		double volStressTrial = mat.getMaterialValues(LemaitreMaterial.BULK_MODULUS) * this.getVolElasticStrainTrial(e, am, previous);
	//		return volStressTrial;	
	//	}
	//
	//
	//	//............................................
	//	// Stress tensor's TRIAL deviatoric part (s~). 
	//	// 14/11/2012
	//	//...........................................
	//	/**
	//	 * @param e e
	//	 * @param am am
	//	 * @param mat mat
	//	 * @param cv pr
	//	 * @return The trial deviatoric stress
	//	 * Equation (12.38) (Neto et. al., 2008)
	//	 */
	//	private Tensor getDevStressTrial(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
	//		Tensor devStressTrial = this.getDevElasticStrainTrial(e, am, cv).scale(mat.getMaterialValues(LemaitreMaterial.SHEAR_MODULUS) * 2);
	//		return devStressTrial;
	//	}
	//
	//
	//	//............................................
	//	// Stress tensor's volumetric part (p). 
	//	// 14/11/2012
	//	//...........................................
	//	/** 
	//	 * @param e e
	//	 * @param am am
	//	 * @param mat mat
	//	 * @param cv cv
	//	 * @param previous previous
	//	 * @return The volumetric stress: será calculado/atualizado com dano e dgamma
	//	 * Equation (12.35) (Neto et. al., 2008)
	//	 * 
	//	 */
	//	private double getVolStress(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
	//		double d = ((Double) cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE)); // verificar
	//		double volStress = ((1 - d) * this.getVolStressTrial(e, am, mat, previous));
	//		return volStress;	
	//	}
	//
	//
	//	//............................................
	//	// Stress tensor's deviatoric part (s). 
	//	// 14/11/2012
	//	//...........................................
	//	/**
	//	 * @param e e
	//	 * @param am am
	//	 * @param mat mat
	//	 * @param cv cv
	//	 * @return The deviatoric stress: será calculado/atualizado com dano e dgamma
	//	 * Equation (12.40) (Neto et. al., 2008)
	//	 */
	//	private Tensor getDevStress(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
	//		double dGamma = 0.0; // verificar
	//		double v1 = ((1 - ((Double) cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE))) - (3 * mat.getMaterialValues(LemaitreMaterial.SHEAR_MODULUS) * dGamma / this.getEffectiveElastTrial(am, mat, cv)));
	//		Tensor devStress = this.getDevStressTrial(e, am, mat, cv).scale(v1); //scale ou scale2
	//		return devStress; //DANO E DGAMMA
	//	}


	//	//........................................
	//	// STRESS TENSOR
	//	// 14/11/2012
	//	//........................................
	//	/**
	//	 * @param e e
	//	 * @param am am
	//	 * @param mat mat
	//	 * @param cv cv
	//	 * @return The stress tensor updated
	//	 * Equation (3.113) (Neto et. al., 2008)
	//	 */
	//	private Tensor getStressTensor(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv) { //public
	//		Tensor volStress = new Tensor(2);
	//		volStress.setElement(0, 0, this.getVolStress(e, am, mat, cv));
	//		volStress.setElement(1, 1, this.getVolStress(e, am, mat, cv));
	//		volStress.setElement(2, 2, this.getVolStress(e, am, mat, cv));
	//		Tensor stressTensor = this.getDevStress(e, am, mat, cv).add2(volStress); 
	//		return stressTensor; // verificar
	//	}



	//
	//	//........................................
	//	// Loading Function - residual function rF
	//	// 26/11/2012
	//	//........................................	
	//	/**
	//	 * @param mat mat
	//	 * @param cv cv
	//	 * @return f
	//	 */
	//	protected double getResidualF(Double qf, Material mat, HashMap<Object, Object> cv) {
	//		double d = ((Double) cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE)); //cv ou previous
	//		double dGamma = ((Double) cv.get(SLFEPCMLemaitre.PLASTIC_MULTIPLIER)); //cv ou previous
	//		double v1 = 1.0 / (1.0 - d); 
	//		double p = ((IVector) cv.get(SLFEPCMLemaitre.INTERNAL_VARIABLES)).getElement(0); 
	//		double q = 
	//		//double q = this.getEffectiveElastTrial(cv); // VERIFICAR POIS ESTE MÉTODO SERÁ APAGADO
	//		double g = mat.getMaterialValues(LemaitreMaterial.SHEAR_MODULUS);
	//		double s0 = mat.getMaterialValues(LemaitreMaterial.YIELDING); 
	//		double rf = q - ((3 * g * dGamma) * v1) - s0 - p; 
	//		return rf; 
	//	}


	//	//........................................
	//	// Damage Function - residual function rD
	//	// 26/11/2012
	//	//........................................	
	//	/**
	//	 * @param e e
	//	 * @param am am
	//	 * @param mat mat
	//	 * @param cv cv
	//	 * @param previous pr
	//	 * @return f
	//	 */
	//	protected double getResidualDamage(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
	//		double d = ((Double) cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE));  //cv ou previous
	//		double dprev = ((Double) previous.get(SLFEPCMLemaitre.SCALAR_DAMAGE));  //cv ou previous
	//		double dGamma = ((Double) cv.get(SLFEPCMLemaitre.PLASTIC_MULTIPLIER)); //cv ou previous
	//		double v1 = 1.0 / (1.0 - d); 
	//		double y2 = this.getY2(e, am, mat, cv);
	//		double r = mat.getMaterialValues(LemaitreMaterial.CONSTANT_R); 
	//		double s = mat.getMaterialValues(LemaitreMaterial.CONSTANT_S); 
	//		double rd = (-d + dprev) + (dGamma * v1) * (Math.pow(y2 / r, s)); 
	//		return rd; 
	//	}

	//
	//	//..........................................................................................
	//	// First partial derivative of F with respect to dGamma  FALTA dsigma/ddgamma
	//	//..........................................................................................
	//	/**
	//	 * @param mat mat
	//	 * @param cv cv 
	//	 * @return dfddgamma
	//	 */
	//	protected double getDfDgamma(Material mat, HashMap<Object, Object> cv) {
	//		double d = ((Double) cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE)); // verificar previous
	//		double dfdgamma = (-3 * mat.getMaterialValues(LemaitreMaterial.SHEAR_MODULUS)) / (1 - d);
	//		return dfdgamma;
	//	}
	//
	//
	//	//..........................................................................................
	//	// First partial derivative of F with respect to D
	//	//..........................................................................................
	//	/**
	//	 * @param mat mat
	//	 * @param cv cv
	//	 * @return dfdD
	//	 */
	//	protected double getDfDD(Material mat, HashMap<Object, Object> cv) {
	//		double d = ((Double) cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE)); // verificar previous
	//		double dGamma = 0.0; // verificar tbm será variável cv e previous e aqui entra a prévia, tirar esse 0.0
	//		double dfdD = (-3 * mat.getMaterialValues(LemaitreMaterial.SHEAR_MODULUS) * dGamma) / Math.pow(1 - d, 2);
	//		return dfdD;
	//	}


	//...................................................................................................
	// Thermodynamical force coupled with the damage variable Y2. See the equation (12.44) (Souza, 2008)
	//...................................................................................................
	//	/**
	//	 * @param e e
	//	 * @param am am
	//	 * @param mat mat
	//	 * @param cv cv
	//	 * @return y2
	//	 */
	//	private double getY2(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv) { 
	//		double d = ((Double) cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE)); // verificar
	//		double dGamma = 0.0; // verificar, tirar esse 0.0
	//		double v1 = (1 - d);
	//		double g = mat.getMaterialValues(LemaitreMaterial.SHEAR_MODULUS);
	//		double k = mat.getMaterialValues(LemaitreMaterial.BULK_MODULUS);
	//		double q = this.getEffectiveElastTrial(cv); // VERIFICAR POIS ESTE MÉTODO SERÁ APAGADO
	//		double p = this.getVolStressTrial(e, am, mat, cv); // VERIFICAR POIS ESTE MÉTODO SERÁ APAGADO É SÓ VolStress
	//		double y2 = (Math.pow((((v1) * q) - 3 * g * dGamma) , 2) / (6 * g * Math.pow(v1, 2))) + Math.pow(p, 2) / 2 * k;  
	//		return y2; 
	//	}


	//	//..........................................................................................
	//	// First partial derivative of D with respect to dGamma
	//	//..........................................................................................
	//	/**
	//	 * @param e e
	//	 * @param am am
	//	 * @param mat mat
	//	 * @param cv cv
	//	 * @return dDdgamma
	//	 */
	//	protected double getDdDgamma(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
	//		double d = ((Double) cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE)); // verificar
	//		double dGamma = 0.0; // verificar, tirar esse 0.0, buscar da chave
	//		double s = mat.getMaterialValues(LemaitreMaterial.CONSTANT_S);
	//		double r = mat.getMaterialValues(LemaitreMaterial.CONSTANT_R);
	//		double g = mat.getMaterialValues(LemaitreMaterial.SHEAR_MODULUS);
	//		double q = this.getEffectiveElastTrial(am, mat, cv);
	//		double y2 = this.getY2(e, am, mat, cv);
	//		double v1 = (1 - d);
	//		double dDdgamma = ((1 / v1) * Math.pow((y2 / r), s) + (dGamma / v1) * (s / r) * Math.pow((y2 / r), s - 1) * (((-(v1) * q) + 3 * g * dGamma) / Math.pow(v1, 2)));
	//		return dDdgamma;
	//	}


	//	//..........................................................................................
	//	// First partial derivative of D with respect to D
	//	//..........................................................................................
	//	/**
	//	 * @param e e
	//	 * @param am am
	//	 * @param mat mat
	//	 * @param cv cv
	//	 * @return dDdD
	//	 */
	//	protected double getDdDD(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
	//		double d = ((Double) cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE)); // verificar
	//		double dGamma = 0.0; // verificar, tirar esse 0.0
	//		double s = mat.getMaterialValues(LemaitreMaterial.CONSTANT_S);
	//		double r = mat.getMaterialValues(LemaitreMaterial.CONSTANT_R);
	//		double g = mat.getMaterialValues(LemaitreMaterial.SHEAR_MODULUS);
	//		double q = this.getEffectiveElastTrial(am, mat, cv);
	//		double y2 = this.getY2(e, am, mat, cv);
	//		double v1 = (1 - d);
	//		double dDdD = ((dGamma * Math.pow((y2 / r), s)) / Math.pow(v1, 2)) - (s * Math.pow(dGamma, 2) * ((v1 * q) - 3 * g * dGamma) * Math.pow((y2 / r), s - 1)) / r * Math.pow(v1, 4) - (1);
	//		return dDdD;
	//	}

	//
	//	//............................................
	//	// Jacobian Matrix of the residual functions 
	//	//............................................
	//	/**
	//	 * @param e e
	//	 * @param am am
	//	 * @param mat mat
	//	 * @param cv cv
	//	 * @return The Jacobian matrix - 22/11/2012
	//	 */
	//	protected IMatrix getJacobian(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
	//		IMatrix jacobian = new IMatrix(2, 2);
	//		jacobian.setElement(0, 0, this.getDfDgamma(mat, cv));
	//		jacobian.setElement(0, 1, this.getDfDD(mat, cv));
	//		jacobian.setElement(1, 0, this.getDdDgamma(e, am, mat, cv));
	//		jacobian.setElement(1, 1, this.getDdDD(e, am, mat, cv));
	//		return jacobian;
	//
	//	}

	//	//......................................................
	//	// Inverse of Jacobian Matrix of the residual functions 
	//	//......................................................
	//	/**
	//	 * @param e e 
	//	 * @param am am
	//	 * @param mat mat
	//	 * @param cv cv
	//	 * @return The inverse of Jacobian matrix - 22/11/2012
	//	 */
	//	protected IMatrix getJacobianInverse(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
	//		IMatrix j = this.getJacobian(e, am, mat, cv);
	//		j.scale2(1);
	//		IMatrix jacobianInverse = new IMatrix(2, 2);
	//		jacobianInverse.setElement(0, 0,  this.getDdDD(e, am, mat, cv));
	//		jacobianInverse.setElement(0, 1, -this.getDfDD(mat, cv));
	//		jacobianInverse.setElement(1, 0, -this.getDdDgamma(e, am, mat, cv));
	//		jacobianInverse.setElement(1, 1, this.getDfDgamma(mat, cv));
	//		double detJ = (this.getDfDgamma(mat, cv) * this.getDdDD(e, am, mat, cv)) - (this.getDfDD(mat, cv) * this.getDdDgamma(e, am, mat, cv));
	//		jacobianInverse.scale(1 / detJ);
	//		return jacobianInverse;
	//
	//	}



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
	@Override
	public int getNumberOfPreviousVariables() { // verificar quais e quantas sï¿½o as variï¿½veis prï¿½vias do modelo 9
		return 9;
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfVariables() { // verificar quais e quantas sï¿½o as variï¿½veis do modelo 9
		return 9;
	}

	/**
	 * @return Return the number of damage internal variables.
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



	/** {@inheritDoc} */
	@Override
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
		if (mat.getMaterialValues(LemaitreMaterial.HARDENING_MODULUS) == 0.0) { // verificar
			this.numHardeningInternalVar = 0;
		}
		//IVector aux = new IVector(getNumHardeningInternalVariables());
		//IVector aux2 = new IVector(getNumHardeningInternalVariables()); //22/11
		//	previous.put(SLFEPCMLemaitre.TOTAL_STRAIN_VECTOR, new IVector(am.getNumberOfInternalVariables()));
		previous.put(SLFEPCMLemaitre.STRESS_TENSOR, new Tensor(2)); 
		//	previous.put(SLFEPCMLemaitre.STRESS_TENSOR, new Tensor(2)); 
		previous.put(SLFEPCMLemaitre.PLASTIC_STRAIN, new Tensor(2));
		//previous.put(SLFEPCMLemaitre.ELASTIC_STRAIN, strp); // VERIFICAR 21/11
		//	previous.put(SLFEPCMLemaitre.INTERNAL_VARIABLES, aux);
		//	previous.put(SLFEPCMLemaitre.ALPHA, aux);
		previous.put(SLFEPCMLemaitre.PLASTIC_MULTIPLIER, 0.0); 
		previous.put(SLFEPCMLemaitre.LOADING_FUNCTION, new Double(0.0)); 
		previous.put(SLFEPCMLemaitre.SCALAR_DAMAGE, new Double(0.0)); // inicializa de 0.0?
		//previous.put(SLFEPCMLemaitre.SCALAR_DAMAGE, aux2);
		double k0 = ((LemaitreMaterial) mat).getMaterialValues(LemaitreMaterial.YIELDING); 
		previous.put(SLFEPCMLemaitre.KAPPA, k0);  


		//	cv.put(SLFEPCMLemaitre.TOTAL_STRAIN_VECTOR, new IVector(am.getNumberOfInternalVariables()));
		cv.put(SLFEPCMLemaitre.STRESS_TENSOR, new Tensor(2));
		cv.put(SLFEPCMLemaitre.PLASTIC_STRAIN, new Tensor(2));
		//cv.put(SLFEPCMLemaitre.ELASTIC_STRAIN, strp); // VERIFICAR 21/11
		//cv.put(SLFEPCMLemaitre.INTERNAL_VARIABLES, aux);
		//cv.put(SLFEPCMLemaitre.ALPHA, aux);
		cv.put(SLFEPCMLemaitre.PLASTIC_MULTIPLIER, 0.0);
		cv.put(SLFEPCMLemaitre.LOADING_FUNCTION, new Double(0.0));
		//cv.put(SLFEPCMLemaitre.SCALAR_DAMAGE, aux2);
		cv.put(SLFEPCMLemaitre.SCALAR_DAMAGE, new Double(0.0)); //ver 22/11
		cv.put(SLFEPCMLemaitre.KAPPA, k0);

		//cv.put(Degeneration.DAMAGE_VALUES, new IVector(getNumDamageInternalVariables())); // 6 de setembro RETIRADO 22/11
		cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
		cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
		//cv.put(Degeneration.DAMAGE_VALUES, new IVector(1)); // VERIFICAR 31/10 

	}


	/** {@inheritDoc} */
	@Override
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(SLFEPCMLemaitre.LOADING_FUNCTION, cv.get(SLFEPCMLemaitre.LOADING_FUNCTION));
		previous.put(SLFEPCMLemaitre.KAPPA, cv.get(SLFEPCMLemaitre.KAPPA));
		previous.put(SLFEPCMLemaitre.PLASTIC_MULTIPLIER, cv.get(SLFEPCMLemaitre.PLASTIC_MULTIPLIER));
		//previous.put(SLFEPCMLemaitre.ALPHA, cv.get(SLFEPCMLemaitre.ALPHA));
		//previous.put(SLFEPCMLemaitre.INTERNAL_VARIABLES, cv.get(SLFEPCMLemaitre.INTERNAL_VARIABLES));
		previous.put(SLFEPCMLemaitre.PLASTIC_STRAIN, cv.get(SLFEPCMLemaitre.PLASTIC_STRAIN));
		//previous.put(SLFEPCMLemaitre.ELASTIC_STRAIN, cv.get(SLFEPCMLemaitre.ELASTIC_STRAIN)); // VERIFICAR 21/11
		previous.put(SLFEPCMLemaitre.STRESS_TENSOR, cv.get(SLFEPCMLemaitre.STRESS_TENSOR));
		//	previous.put(SLFEPCMLemaitre.TOTAL_STRAIN_VECTOR, cv.get(SLFEPCMLemaitre.TOTAL_STRAIN_VECTOR));
		previous.put(SLFEPCMLemaitre.SCALAR_DAMAGE, cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE));
	}

}


