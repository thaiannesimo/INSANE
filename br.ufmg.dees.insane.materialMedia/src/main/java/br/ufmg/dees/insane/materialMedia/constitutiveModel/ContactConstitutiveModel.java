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

public class ContactConstitutiveModel extends ConstitutiveModel {

	
	private static final String SLIP_CURRENT = "SLIP_CURRENT";
	private static final String TANGENT_MODULUS = "TANGENT_MODULUS";
	private static final String SECANT_MODULUS = "SECANT_MODULUS";
	private static final String HISTORY_STRESS = "STRESS_REFERENCE";
	private static final String HISTORY_SLIP = "SLIP_REFERENCE";
	private static final String LOADING_FUNCTION = "LOAD-FUNCTION";

	/** {@inheritDoc} */
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {

		int nIV = am.getNumberOfInternalVariables();

		cv.put(ContactConstitutiveModel.HISTORY_STRESS, new IVector(nIV));
		cv.put(ContactConstitutiveModel.HISTORY_SLIP, new IVector(nIV));
		cv.put(ContactConstitutiveModel.SLIP_CURRENT, new IVector(nIV));
		cv.put(ContactConstitutiveModel.TANGENT_MODULUS, new IVector(nIV));
		cv.put(ContactConstitutiveModel.SECANT_MODULUS, new IVector(nIV));
		cv.put(ContactConstitutiveModel.LOADING_FUNCTION, new IVector(nIV));
				
		previous.put(ContactConstitutiveModel.HISTORY_STRESS, new IVector(nIV));
		previous.put(ContactConstitutiveModel.HISTORY_SLIP, new IVector(nIV));
		previous.put(ContactConstitutiveModel.LOADING_FUNCTION, new IVector(nIV));

	}

	/**
	 * The method computes the unload law.
	 * @param mat material.
	 * @param cv constitutive variables.
	 * @param previous constitutive variables.
	 */
	protected void unLoadLaw(HashMap<Object, Object> cv, HashMap<Object, Object> previous, Material mat) {
		
		System.out.println("verificação do regime de carregamento");
		BondMaterial bondMat = (BondMaterial) mat;
		IVector k = (IVector) previous.get(ContactConstitutiveModel.HISTORY_SLIP);
		IVector f1 = (IVector) previous.get(ContactConstitutiveModel.LOADING_FUNCTION);
		IVector e = (IVector) cv.get(ContactConstitutiveModel.SLIP_CURRENT);
		IVector f2 = new IVector(k.getSize());
		IVector secModulus = new IVector(k.getSize());
		IVector tangModulus = new IVector(k.getSize());
		double f;

		for (int i = 0; i < k.getSize(); i++) {

			//verificação da variável histórica (verifica se já ouve escorregamento superior)
			if (k.getElement(i) < Math.abs(e.getElement(i))) {
				k.setElement(i, Math.abs(e.getElement(i)));
			}
			
            //determinação da função de carga atual
			f2.setElement(i, Math.abs(e.getElement(i)) - k.getElement(i));
			
			//Determinação da variação da função de carga (função de carga atual menos a função anterior)
			f = f2.getElement(i) - f1.getElement(i);

			//verificação se ocorre carregamento
			if ((f2.getElement(i) == 0) && (f == 0)) {
				System.out.println("Carregamento - sentido" + (i + 1));
				secModulus.setElement(i, bondMat.getPs(e).getElement(i));
				tangModulus.setElement(i, bondMat.getPt(e).getElement(i));
		
				System.out.println("Escorregamento Máximo:" + k.getElement(i));
				System.out.println("Escorregamento Atual:" + Math.abs(e.getElement(i)));
				System.out.println("Modulo Tang:" + bondMat.getPt().getElement(i, i));
				System.out.println("Modulo Sec:" + bondMat.getPs(e).getElement(i));
			}

			//Verificação se ocorre descarregamento
			if (f2.getElement(i) < 0 && f < 0) {
				
				System.out.println("Descarregamento sentido" + (i + 1));
				double tang = bondMat.getPt().getElement(i, i);
				double stressHistorico = bondMat.getStress(k).getElement(i);
				double stressCorrente = stressHistorico - tang * (k.getElement(i) - e.getElement(i));
				double secant = 0;
				if (stressCorrente < 0 || stressCorrente == 0) {
					stressCorrente = 0.000001;
					secant = 0.000001;
				} else {
					secant = Math.abs(stressCorrente / e.getElement(i));
				}
				secModulus.setElement(i, secant);
				tangModulus.setElement(i, -bondMat.getPt().getElement(i, i));

				System.out.println("Escorregamento Máximo:" + k.getElement(i));
				System.out.println("Escorregamento Atual:" + Math.abs(e.getElement(i)));
				System.out.println("tensão:" + stressCorrente);
				System.out.println("Modulo Tang:" + -bondMat.getPt().getElement(i, i));
				System.out.println("Modulo Sec:" + secant);
			}
			
			//Verificação se ocorre recarregamento

			if (f2.getElement(i) < 0 && f > 0) {

				System.out.println("Recarregamento sentido" + (i + 1));
				double tang = bondMat.getPt().getElement(i, i);
				double stressHistorico = bondMat.getStress(k).getElement(i);
				double stressCorrente = stressHistorico - tang * (k.getElement(i) - e.getElement(i));
				double secant = 0;
				if (stressCorrente < 0 || stressCorrente == 0) {
					stressCorrente = 0.000001;
					secant = 0.000001;
				} else {
					secant = Math.abs(stressCorrente / e.getElement(i));
				}
				secModulus.setElement(i, secant);
				tangModulus.setElement(i, bondMat.getPt().getElement(i, i));

				System.out.println("Escorregamento Máximo:" + k.getElement(i));
				System.out.println("Escorregamento Atual:" + Math.abs(e.getElement(i)));
				System.out.println("tensão:" + stressCorrente);
				System.out.println("Modulo Tang:" + bondMat.getPt().getElement(i, i));
				System.out.println("Modulo Sec:" + secant);
			}
		}

		cv.put(ContactConstitutiveModel.HISTORY_SLIP, k);
		cv.put(ContactConstitutiveModel.SECANT_MODULUS, secModulus);
		cv.put(ContactConstitutiveModel.LOADING_FUNCTION, f2);

	};
			
			
	/** {@inheritDoc} */
	public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {

		cv.put(ContactConstitutiveModel.SLIP_CURRENT, e);
		BondMaterial material = (BondMaterial) mat;
		this.unLoadLaw(cv, previous, mat);

		IVector historyStress = (IVector) previous.get(ContactConstitutiveModel.HISTORY_STRESS);
		IVector loadingFunction = (IVector) cv.get(ContactConstitutiveModel.LOADING_FUNCTION);
		IVector elasticModulus = (IVector) cv.get(ContactConstitutiveModel.SECANT_MODULUS);
		IVector cStress = material.getStress(e);
		
		double aux;

		for (int i = 0; i < loadingFunction.getSize(); i++) {

			if (loadingFunction.getElement(i) < 0) {

				double slipLimite = historyStress.getElement(i) / elasticModulus.getElement(i);
				if (e.getElement(i) < Math.abs(slipLimite)) {
					aux = 0;
				} else {
					aux = (Math.abs(e.getElement(i)) - Math.abs(slipLimite)) * elasticModulus.getElement(i);
				}

				cStress.setElement(i, aux);
			} else {

				historyStress.setElement(i, cStress.getElement(i));
			}
		}

		cv.put(ContactConstitutiveModel.HISTORY_STRESS, historyStress);

		return cStress;
	}

	/** {@inheritDoc} */
	public String getLabel() {
		return "ContactConstitutiveModel";
	}

	/** {@inheritDoc} */
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		
		previous.put(ContactConstitutiveModel.HISTORY_STRESS, cv.get(ContactConstitutiveModel.HISTORY_STRESS));
		previous.put(ContactConstitutiveModel.HISTORY_SLIP, cv.get(ContactConstitutiveModel.HISTORY_SLIP));
		previous.put(ContactConstitutiveModel.LOADING_FUNCTION, cv.get(ContactConstitutiveModel.LOADING_FUNCTION));
				
	}

	/** {@inheritDoc} */
	public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {

		AnalysisModel contact = am;
	    IVector e = (IVector) cv.get(ContactConstitutiveModel.TANGENT_MODULUS);
		IMatrix tangModulus = new IMatrix(e.getSize(), e.getSize());
      
        for (int i = 0; i < e.getSize(); i++) {
			
        	tangModulus.setElement(i, i, e.getElement(i));
        	}
		
		IMatrix c = contact.getDualInternalVariablesOperator(tangModulus);

		return c;
	}

	/** {@inheritDoc} */
	public IMatrix mountC(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {

		ContactAnalysisModel contact = (ContactAnalysisModel) am;
		BondMaterial bondMat = (BondMaterial) mat;
		IMatrix c = contact.getDualInternalVariablesOperator(bondMat.getPs());

		return c;

	}

	/** {@inheritDoc} */
	public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {

		
		AnalysisModel contact = am;
		IVector e = (IVector) cv.get(ContactConstitutiveModel.SECANT_MODULUS);
		IMatrix secModulus = new IMatrix(e.getSize(), e.getSize());
		
        for (int i = 0; i < e.getSize(); i++) {
			
        	secModulus.setElement(i, i, e.getElement(i));
		}
		
		IMatrix c = contact.getDualInternalVariablesOperator(secModulus);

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
