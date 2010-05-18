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
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * This class represents a isotropic Mazars/Lemaitre constitutive model.
 *'
 * @author Samuel Silva Penna
 * @since 12/05/2010
 */
public class SLFICMMazarsLemaitre extends IsotropicConstitutiveModelFilter implements Serializable {

	private static final long serialVersionUID = 1L;
	
	public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";
	
	public static final String DAMAGE = "DAMAGE";
	
	public static final String STRAIN_TENSOR = "STRAIN_TENSOR";

	public static final String HARDENING_SOFTENING_TENSOR = "HARDENING_SOFTENING_TENSOR";
	
	/** Constructs this Constitutive Model. */
	public SLFICMMazarsLemaitre() {

	}
	
	/** {@inheritDoc} */
	public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor elasticTensor =  am.getDualInternalVariablesOperatorTensor(mat.getPs());
		Tensor strainTensor = (Tensor)cv.get(SLFICMMazarsLemaitre.STRAIN_TENSOR);
		Tensor m = elasticTensor.ijklDOTkl(strainTensor);
		m.scale(-1.0);
		return m;
	}
	
	/** {@inheritDoc} */
	public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor strainTensor = (Tensor)cv.get(SLFICMMazarsLemaitre.STRAIN_TENSOR);
		double eqvs = (Double)cv.get(SLFICMMazarsLemaitre.EQUIVALENT_STRAIN);
		Tensor n = strainTensor.scale(1.0/eqvs);
		return n;
	}
	
	/** {@inheritDoc} */
	public Tensor getHardeningSofteningTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor h = new Tensor(0);
		double dwdk = (Double)cv.get(SLFICMMazarsLemaitre.HARDENING_SOFTENING_TENSOR);
		h.setElement(0, 0, dwdk);
		return h;
	}

	/**
	 * @param strainTensor
	 * @return
	 */
	private double getEquivalentStrain(Tensor strainTensor){
		Tensor eqvs = strainTensor.ijDOTij(strainTensor);
		return eqvs.getTensor().getElement(0, 0);
	}
	
	/** {@inheritDoc} */
	public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous)throws Exception {
		
		Tensor strainTensor = new Tensor(2);
		strainTensor.setTensor(am.getInternalVariablesTensor(e, null));
		
		double eqvs = this.getEquivalentStrain(strainTensor);
		double damage = ((DamageMaterial)mat).getDamageS(eqvs);
		double hs = ((DamageMaterial)mat).getDamageT(eqvs);
		Tensor hsTensor = new Tensor(0);
		hsTensor.setElement(0, 0, hs);
		
		cv.put(SLFICMMazarsLemaitre.STRAIN_TENSOR, strainTensor);
		cv.put(SLFICMMazarsLemaitre.EQUIVALENT_STRAIN, eqvs);
		cv.put(SLFICMMazarsLemaitre.DAMAGE, damage);
		cv.put(SLFICMMazarsLemaitre.HARDENING_SOFTENING_TENSOR, hsTensor);
	}
	
	/** {@inheritDoc} */
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
		previous.put(SLFICMMazarsLemaitre.EQUIVALENT_STRAIN, new Double(0.0));
		previous.put(SLFICMMazarsLemaitre.DAMAGE, new Double(0.0));
		Tensor strp = new Tensor(2);
		previous.put(SLFICMMazarsLemaitre.STRAIN_TENSOR, strp);
		Tensor hsp = new Tensor(0);
		previous.put(SLFICMMazarsLemaitre.HARDENING_SOFTENING_TENSOR, hsp);
		
		cv.put(SLFICMMazarsLemaitre.EQUIVALENT_STRAIN, new Double(0.0));
		cv.put(SLFICMMazarsLemaitre.DAMAGE, new Double(0.0));
		Tensor strcv = new Tensor(2);
		cv.put(SLFICMMazarsLemaitre.STRAIN_TENSOR, strcv);
		Tensor hscv = new Tensor(0);
		cv.put(SLFICMMazarsLemaitre.HARDENING_SOFTENING_TENSOR, hscv);
	}
	
	/** {@inheritDoc} */
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(SLFICMMazarsLemaitre.EQUIVALENT_STRAIN,cv.get(SLFICMMazarsLemaitre.EQUIVALENT_STRAIN));
		previous.put(SLFICMMazarsLemaitre.DAMAGE,cv.get(SLFICMMazarsLemaitre.DAMAGE));
		previous.put(SLFICMMazarsLemaitre.STRAIN_TENSOR,cv.get(SLFICMMazarsLemaitre.STRAIN_TENSOR));
		previous.put(SLFICMMazarsLemaitre.HARDENING_SOFTENING_TENSOR,cv.get(SLFICMMazarsLemaitre.HARDENING_SOFTENING_TENSOR));
	}
	
}
