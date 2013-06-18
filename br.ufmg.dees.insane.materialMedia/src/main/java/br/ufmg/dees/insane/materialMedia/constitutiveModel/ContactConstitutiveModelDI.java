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
package br.ufmg.dees.insane.materialMedia.constitutiveModel;

import java.util.HashMap;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.ContactAnalysisModel;
import br.ufmg.dees.insane.materialMedia.material.BondMaterial;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * A class representing constitutiveModel of bond-slip problem.
 * 
 * @author Saulo Silvestre, Roque Pitangueira, Samuel Penna
 * @since August 2012,last modified July 2012
 */

public class ContactConstitutiveModelDI extends ConstitutiveModel {
	
	private static final String LOADING_FUNCTION = "LOAD-FUNCTION";
	private static final String HISTORY_SLIP = "HISTORY_SLIP";
	private static final String TANGENT_MODULUS = "TANGENT_MODULUS";
	private static final String SECANT_MODULUS = "SECANT_MODULUS";
	private static final String SLIP_CURRENT = "SLIP_CURRENT";
	

	/** {@inheritDoc} */
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {

		int nIV = am.getNumberOfInternalVariables();
				
		cv.put(ContactConstitutiveModelDI.LOADING_FUNCTION, new IVector(nIV));
		cv.put(ContactConstitutiveModelDI.TANGENT_MODULUS, new IVector(nIV));
		cv.put(ContactConstitutiveModelDI.SECANT_MODULUS , new IVector(nIV));
		cv.put(ContactConstitutiveModelDI.HISTORY_SLIP, new IVector(nIV));

		previous.put(ContactConstitutiveModelDI.LOADING_FUNCTION, new IVector(nIV));
		previous.put(ContactConstitutiveModelDI.HISTORY_SLIP, new IVector(nIV));

	}

	/**
	 * The method computes the unload law.
	 * @param mat material.
	 * @param cv constitutive variables.
	 * @param previous constitutive variables.
	 */
	protected void unLoadLaw(HashMap<Object, Object> cv, HashMap<Object, Object> previous, Material mat) {

		BondMaterial bondMat = (BondMaterial) mat;
		IVector slipCurrent = (IVector) cv.get(ContactConstitutiveModelDI.SLIP_CURRENT);
		IVector f = (IVector) cv.get(ContactConstitutiveModelDI.LOADING_FUNCTION);
		IVector k = (IVector) previous.get(ContactConstitutiveModelDI.HISTORY_SLIP);
		IVector f1 = (IVector) previous.get(ContactConstitutiveModelDI.LOADING_FUNCTION);
		IVector fPonto = new IVector(f1.getSize());

		// Atualização da variável Histórica
		for (int i = 0; i < k.getSize(); i++) {
			if (Math.abs(slipCurrent.getElement(i)) > k.getElement(i)) {
				k.setElement(i, Math.abs(slipCurrent.getElement(i)));
			}
		}

		// Atualização da função de carregamento e do fponto
		for (int i = 0; i < f.getSize(); i++) {
			f.setElement(i, Math.abs(slipCurrent.getElement(i)) - k.getElement(i));
			fPonto.setElement(i, f.getElement(i) - f1.getElement(i));
		}

		// valores para o caso de carregamento
		IVector secModulus = bondMat.getPs(k);
		IVector tangModulus = bondMat.getPt(k);
		IVector stress = bondMat.getStress(k);

		// Verificação no regimente de carregamento
		for (int i = 0; i < f.getSize(); i++) {

			// Carregamento
			if ((f.getElement(i) == 0) && (fPonto.getElement(i) == 0)) {

			}

			// Descarregamento
			if ((f.getElement(i) < 0) && (fPonto.getElement(i) < 0)) {
				
				secModulus.setElement(i, stress.getElement(i) / Math.abs(slipCurrent.getElement(i)));
				tangModulus.setElement(i, stress.getElement(i) / Math.abs(slipCurrent.getElement(i)));
				
				
			}

			// Recarregamento
			if ((f.getElement(i) < 0) && (fPonto.getElement(i) > 0)) {

				secModulus.setElement(i, stress.getElement(i) / Math.abs(slipCurrent.getElement(i)));
				tangModulus.setElement(i, stress.getElement(i) / Math.abs(slipCurrent.getElement(i)));

			}	
		}

		cv.put(ContactConstitutiveModelDI.HISTORY_SLIP, k);
		cv.put(ContactConstitutiveModelDI.LOADING_FUNCTION, f);
		cv.put(ContactConstitutiveModelDI.SECANT_MODULUS, secModulus);
		cv.put(ContactConstitutiveModelDI.TANGENT_MODULUS, tangModulus);

	};
			
			
	/** {@inheritDoc} */
	public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {

		cv.put(ContactConstitutiveModelDI.SLIP_CURRENT, e);
		AnalysisModel contact = am;
		this.unLoadLaw(cv, previous, mat);
		IMatrix cs = this.mountCs(contact, mat, cv);
		IVector stress = cs.mul(e);
		return stress;
	}

	/** {@inheritDoc} */
	public String getLabel() {
		return "ContactConstitutiveModelDI";
	}

	/** {@inheritDoc} */
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		
		previous.put(ContactConstitutiveModelDI.HISTORY_SLIP, cv.get(ContactConstitutiveModelDI.HISTORY_SLIP));
		previous.put(ContactConstitutiveModelDI.LOADING_FUNCTION, cv.get(ContactConstitutiveModelDI.LOADING_FUNCTION));
		
	}

	/** {@inheritDoc} */
	public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {

		AnalysisModel contact =  am;
		IVector b = (IVector) cv.get(ContactConstitutiveModelDI.TANGENT_MODULUS);
		IMatrix tanMod = new IMatrix(3, 3);

		for (int i = 0; i < b.getSize(); i++) {
			tanMod.setElement(i, i, b.getElement(i));
		}

		IMatrix c = contact.getDualInternalVariablesOperator(tanMod);

		return c;
	}

	/** {@inheritDoc} */
	public IMatrix mountC(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {

		AnalysisModel contact = am;
		BondMaterial bondMat = (BondMaterial) mat;
		IMatrix c = contact.getDualInternalVariablesOperator(bondMat.getPt());

		return c;

	}

	/** {@inheritDoc} */
	public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {

		AnalysisModel contact =  am;
		IVector elasticModulus = (IVector) cv.get(ContactConstitutiveModelDI.SECANT_MODULUS);
		IMatrix k = new IMatrix(elasticModulus.getSize(), elasticModulus.getSize());
		for (int i = 0; i < elasticModulus.getSize(); i++) {
			k.setElement(i, i, elasticModulus.getElement(i));
		}
		IMatrix c = contact.getDualInternalVariablesOperator(k);
		return c;

	}

	/** {@inheritDoc} */
	public int getNumberOfPreviousVariables() {

		return 1;
	}

	/** {@inheritDoc} */
	public int getNumberOfVariables() {
		return 1;
	}

	/** {@inheritDoc} */
	public boolean isCombinable(AnalysisModel am) {
		if (am instanceof ContactAnalysisModel) {
			return true;
		}
		return true;
	}

	/** {@inheritDoc} */
	public void check(Material mat) throws MaterialNotValid {
		if (!(mat instanceof BondMaterial)) {
			throw new MaterialNotValid(this.getLabel() + " and " + mat.getClass());
		}
	}

	/** {@inheritDoc} */
	public void check(AnalysisModel am) throws AnalysisModelNotValid {
		if (!(this.isCombinable(am))) {
			throw new AnalysisModelNotValid(this.getLabel() + " and " + am.getLabel());
		}
	}

	/** {@inheritDoc} */
	public void check(AnalysisModel am, Material mat) throws Exception {
		try {
			this.check(am);
			this.check(mat);
		} catch (AnalysisModelNotValid e) {
			e.printStackTrace();
			// System.exit(0);
			throw new Exception("Error AnalysisModelNotValid: " + e.getLocalizedMessage());
		} catch (MaterialNotValid e) {
			e.printStackTrace();
			// System.exit(0);
			throw new Exception("Error AnalysisModelNotValid: " + e.getLocalizedMessage());
		}
	}

}
