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
//import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.VonMises;
import br.ufmg.dees.insane.materialMedia.material.inelasticLaw.Hardenable;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * This class represents a UnidimensionalPlastic  constitutive model.
 * @author Danilo B. Oliveira
 * @since 20/10/2014
 */
public class SLFEPCM_UnidimensionalPlasticity extends ElastoPlasticConstitutiveModelFilter implements Serializable {

	private static final long serialVersionUID = 1L;

	/** The strain of this owner used in physically nonlinear analysis. */
	public static final String STRAINS = "STRAINS";

	/** The stress of this owner used in physically nonlinear analysis. */
	public static final String STRESS = "STRESS";

	/**
	 * constructor.
	 */
	public SLFEPCM_UnidimensionalPlasticity() {

	}

	/** {@inheritDoc} */
	public Tensor getElasticTensor(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
	
		Tensor elasticTensor = new Tensor(4);
		double e0 = 0.0;
		e0 = mat.getMaterialValues(Material.ELASTICITY);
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
		double e0 = 0.0;
		e0 = mat.getMaterialValues(Material.ELASTICITY);
		double v = mat.getMaterialValues(Material.POISSON);
		double g0 = e0 / (2.0 * (1.0 + v));
		secantTensor.setElement(0, 0, e0);
		secantTensor.setElement(0, 4, g0);
		secantTensor.setElement(0, 8, g0);
		return secantTensor;
	}
	
	/** {@inheritDoc} */
	public Tensor getInelasticPotential(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
		Tensor m = this.getInelasticGrad(cpm, mat, cv); // m = stress based
		m.scale(-1.0);
		return m;
	}
	
	/** {@inheritDoc} */
	public Tensor getLoadingFunctionPotential(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
		Tensor n = this.getInelasticGrad(cpm, mat, cv); // n = stress based
		return n;
	}

	/**
	 * @param cpm	cpm
	 * @param mat 	mat
	 * @param cv	cv
	 * @return tensor
	 */
	
	private Tensor getInelasticGrad(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {

		Tensor sig = new Tensor(2);
		sig.setValue(1.0);
/*		Tensor sig = new Tensor((Tensor) cv.get(SLFEPCM_UnidimensionalPlasticity.STRESS_TENSOR));
		double trSig = sig.getElement(0, 0);
		if (trSig != 0) {
			Tensor d = new Tensor(0);
			d.getTensor().setIdentity();
			d.scale(-(1.0 / 3.0) * trSig);
			Tensor s = sig.add2(d);
			double norm = Math.sqrt(s.ijDOTij(s).getElement(0, 0));
			s.scale(Math.sqrt(3.0 / 2.0) * (1.0 / norm));
			return s;
		}*/
		return sig;
	}

	/** {@inheritDoc} */
	public Tensor getHardeningSofteningPotential(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
		// strain based
		Tensor m = this.getInelasticPotential(cpm, mat, cv);
		Tensor n = this.getLoadingFunctionPotential(cpm, mat, cv);
		Tensor elasticTensor = this.getElasticTensor(cpm, mat, cv);

		//Tensor dH = m.scale(n.scale(elasticTensor.getValue()).getValue());
		Tensor dH = n.ijDOTij(elasticTensor.ijklDOTkl(m));

		Tensor h = new Tensor(0);
		double alpha = (Double) (cv.get(SLFEPCM_UnidimensionalPlasticity.PLASTIC_STRAIN));
		double hsModulus = ((Hardenable) mat).getInelasticModulus(alpha);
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

	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getLoadingFunction(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param cpm cpm
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return yielding function
	 */
	protected double getLoadingFunction(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {

		//Tensor h = this.getHardeningSofteningPotential(cpm, mat, cv); h.getElement(0, 0)
		Tensor sig = (Tensor) cv.get(SLFEPCM_UnidimensionalPlasticity.STRESS);
		double alpha = (Double) (cv.get(SLFEPCM_UnidimensionalPlasticity.PLASTIC_STRAIN));
		//double hsModulus = ((Hardenable) mat).getInelasticModulus(alpha);
		double sy = mat.getMaterialValues(VonMises.YIELDING);
		double phi = sig.getValue(1) - (sy); //+ alpha * h.getElement(0, 0));
		return phi;
	}

	/**
	 * @param e vector
	 * @return tensor
	 */
	private Tensor getActiveInternalVariablesTensor(IVector e) {
		Tensor strains = new Tensor(1);
		strains.setElement(0, 0, e.getElement(0));
		//strains.setElement(0, 1, e.getElement(1));
		//strains.setElement(0, 2, e.getElement(2));
		strains.setElement(1, 0, e.getElement(1));
		strains.setElement(2, 0, e.getElement(2));
		return strains;
	}
	
	/**
	 * {@inheritDoc}
	 * @throws Exception
	 */
	public void updateConstitutivesVariables(IVector e, ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {

		/*Tensor strainTensor = new Tensor(1);
		for (int i = 0; i < e.getSize(); i++) {
			strainTensor.setElement(i, 0, e.getElement(i));
		}
		//strainTensor.setTensor(cpm.getActiveInternalVariablesTensor(e));
		cv.put(SLFEPCM_UnidimensionalPlasticity.STRAINS, e);*/
		cv.put(SLFOCMSpaceFrameFilter.STRAINS, e);
		IVector strains = e;
		Tensor strainTensor = getActiveInternalVariablesTensor(strains);
		

		// double hsModulus = ((Hardenable) mat).getInelasticModulus(alpha);
		//double plasticStrains = ((Tensor) previous.get(PLASTIC_STRAIN)).getValue();
		double plasticStrains = (Double) previous.get(SLFEPCM_UnidimensionalPlasticity.PLASTIC_STRAIN);
		double elasticStrains = strainTensor.getValue() - plasticStrains;

		double elasticModulus = mat.getMaterialValues(VonMises.ELASTICITY);
		double stress = elasticModulus * elasticStrains;
		Tensor stressTensor = new Tensor(1);
		stressTensor.setValue(1, stress);

		cv.put(SLFEPCM_UnidimensionalPlasticity.STRESS, stressTensor);

		double f = this.getLoadingFunction(cpm, mat, cv, previous);

		if (f <= 0.0) {
			cv.put(SLFEPCM_UnidimensionalPlasticity.PLASTIC_STRAIN, 0.0);
		} else {
			double alpha = strainTensor.getValue() - ((mat.getMaterialValues(VonMises.YIELDING)) / elasticModulus);
			cv.put(SLFEPCM_UnidimensionalPlasticity.PLASTIC_STRAIN, alpha);
			double hsModulus = ((Hardenable) mat).getInelasticModulus(alpha);
			double secantModulus = (alpha * hsModulus + (mat.getMaterialValues(VonMises.YIELDING))) / strainTensor.getValue();
			mat.setMaterialValues(VonMises.ELASTICITY, secantModulus);
			elasticStrains = strainTensor.getValue() - alpha;
			//stress = secantModulus * elasticStrains;
			stress = secantModulus * strainTensor.getValue();
			Tensor s = new Tensor(1);
			s.setValue(1, stress);
			cv.put(SLFEPCM_UnidimensionalPlasticity.STRESS, s);
			mat.setMaterialValues(VonMises.YIELDING,stress);
			
		}

		this.unLoadLaw(e, cpm, mat, cv, previous);
	}

	
	/*protected IVector getInternalVariables(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		IVector q = new IVector(1);
		double alpha = ((IVector) cv.get(SLFEPCM_UnidimensionalPlasticity.ALPHA)).getElement(0);
		double h = ((Hardenable) mat).getInelasticModulus(alpha);
		double kappa = -alpha * h;
		q.setElement(0, kappa);
		return q;
	}*/

	/**
	 * The method computes the unload law.
	 * @param e		e
	 * @param cpm	cpm
	 * @param mat	mat	
	 * @param cv	cv
	 * @param previous	pr
	 */
	protected void unLoadLaw(IVector e, ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
	}
		/*
		 * double curEQVStrain = (Double) cv.get(SLFEPCM_Danilo.STRAINS); double
		 * curConstituiveVariables = (Double)
		 * cv.get(SLFEPCM_Danilo.INTERNAL_VARIABLES); double
		 * prevConstituiveVariables = (Double)
		 * previous.get(SLFEPCM_Danilo.INTERNAL_VARIABLES);
		 */
		/*
		 * double elasticModulus = mat.getMaterialValues(VonMises.ELASTICITY);
		 * double alpha = (Double)(cv.get(SLFEPCM_Danilo.ALPHA)); double
		 * hsModulus = ((Hardenable) mat).getInelasticModulus(alpha);
		 * 
		 * double k0 = mat.getMaterialValues(VonMises.YIELDING); double kcur =
		 * mat.getMaterialValues(VonMises.YIELDING) + alpha*hsModulus; double
		 * kprev = (Double) previous.get(SLFEPCM_Danilo.KAPPA);
		 * 
		 * double f = this.getLoadingFunction(cpm, mat, cv, previous); double kp
		 * = kcur - kprev; double fp = f - ((Double)
		 * previous.get(SLFEPCM_Danilo.LOADING_FUNCTION));
		 * 
		 * if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) { // Elastic
		 * behavior curConstituiveVariables = prevConstituiveVariables;
		 * 
		 * } else if (f <= 0.0 && kp == 0.0 && fp < 0.0) { // Unloading
		 * curConstituiveVariables = prevConstituiveVariables;
		 * 
		 * } else if (f <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) { //
		 * Reloading curConstituiveVariables = prevConstituiveVariables;
		 * 
		 * }
		 * 
		 * cv.put(SLFEPCM_Danilo.LOADING_FUNCTION, f);
		 * cv.put(SLFEPCM_Danilo.INTERNAL_VARIABLES, curConstituiveVariables);
		 */ 

	/** {@inheritDoc} */
	public int getNumberOfPreviousVariables() {
		return 6;
	}

	/** {@inheritDoc} */
	public int getNumberOfVariables() {
		return 6;
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.
	 * UnifiedConstitutiveModelFilter#init(java.util.HashMap, java.util.HashMap,
	 * br.ufmg.dees.insane.continuousPointModel.ContinuousPointModel,
	 * br.ufmg.dees.insane.materialMedia.material.Material)
	 */
	/** {@inheritDoc} */
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, ContinuousPointModel cpm, Material mat) {

		Tensor aux = new Tensor(1);
		previous.put(SLFEPCM_UnidimensionalPlasticity.STRAINS, aux);
		previous.put(SLFEPCM_UnidimensionalPlasticity.STRESS, aux);
		previous.put(SLFEPCM_UnidimensionalPlasticity.LOADING_FUNCTION, new Double(0.0));
		previous.put(SLFEPCM_UnidimensionalPlasticity.PLASTIC_STRAIN, new Double(0.0));

		cv.put(SLFEPCM_UnidimensionalPlasticity.LOADING_FUNCTION, new Double(0.0));
		cv.put(SLFEPCM_UnidimensionalPlasticity.STRAINS, aux);
		cv.put(SLFEPCM_UnidimensionalPlasticity.STRESS, aux);
		cv.put(SLFEPCM_UnidimensionalPlasticity.PLASTIC_STRAIN, new Double(0.0));
	}

	/** {@inheritDoc} */
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(SLFEPCM_UnidimensionalPlasticity.STRAINS, cv.get(SLFEPCM_UnidimensionalPlasticity.STRAINS));
		previous.put(SLFEPCM_UnidimensionalPlasticity.PLASTIC_STRAIN, cv.get(SLFEPCM_UnidimensionalPlasticity.PLASTIC_STRAIN));
	//	previous.put(SLFEPCM_UnidimensionalPlasticity.LOADING_FUNCTION, cv.get(SLFEPCM_UnidimensionalPlasticity.LOADING_FUNCTION));
	}

	@Override
	protected double getLoadingFunction(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		throw new UnsupportedOperationException("Operation not supported");
	}

	@Override
	protected IVector getInternalVariables(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		throw new UnsupportedOperationException("Operation not supported");
	}

	@Override
	protected IVector getResidualPlasticFlow(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		throw new UnsupportedOperationException("Operation not supported");
	}

	@Override
	protected IVector getYieldGrad(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		throw new UnsupportedOperationException("Operation not supported");
	}

	@Override
	protected IMatrix getModuliTangentConsistent(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		throw new UnsupportedOperationException("Operation not supported");
	}

	@Override
	protected IMatrix getHeissianMatrix(IMatrix d, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		throw new UnsupportedOperationException("Operation not supported");
	}

	@Override
	protected IMatrix getOperator(IMatrix d, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		throw new UnsupportedOperationException("Operation not supported");
	}
}
