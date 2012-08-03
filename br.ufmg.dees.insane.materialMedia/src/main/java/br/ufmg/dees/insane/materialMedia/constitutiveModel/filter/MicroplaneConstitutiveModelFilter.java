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

import br.ufmg.dees.insane.continuousPointModel.ContinuousPointModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ContinuousPointModelNotValid;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.MaterialNotValid;
import br.ufmg.dees.insane.materialMedia.material.Material;

/**
 * This class represents a Microplane Constitutive Model Filter.
 * @author Anderson Renato Vobornik Wolenski
 * @since 19/07/2012, last modified August 2012
 */
public class MicroplaneConstitutiveModelFilter extends UnifiedConstitutiveModelFilter implements Serializable {

	private static final long serialVersionUID = 1L;
	
	/** Represents one microplane this constitutive model.*/
	public static final String MICROPLANE = "MICROPLANE";

	/** The Strain Tensor of a microplane.*/
	public static final String STRAIN_TENSOR = "STRAIN_TENSOR";

	/** The Stress Tensor of a microplane.*/
	public static final String STRESS_TENSOR = "STRESS_TENSOR";

	/** The Normal Tensor of a microplane.*/
	public static final String NORMAL = "NORMAL";
	
	/** The [...] of a microplane.*/ // [Look this String]
	public static final String LOADING_FUNCTION = "LOADING_FUNCTION";
	
	
	/** 
	 * Constructs this Microplane Constitutive Model Filter.
	 * Constructs one null MicroplaneConstitutiveModelFilter.
	 */
	public MicroplaneConstitutiveModelFilter() {
	}
	
	
	/** 
	 * Checks the ContinuousPointModel and Material of the constitutiveModel owner, and throws the exception, if necessary.
	 * @param cpm The ContinuousPointModel to check.
	 * @param mat The Material to check.
	 * @throws Exception - An exception to the not valid materials.
	 */
	public void check(ContinuousPointModel cpm, Material mat) throws Exception {
		try {
			this.check(cpm, mat);
		} catch (ContinuousPointModelNotValid e) {
			e.printStackTrace();
			throw new Exception("Error ContinuousPointModelNotValid: " + e.getLocalizedMessage());
		} catch (MaterialNotValid e) {
			e.printStackTrace();
			throw new Exception("Error MaterialNotValid: " + e.getLocalizedMessage());
		}
	}
	
//	/** 
//	 * Checks the AnalysisModel and Material of the constitutiveModel owner, and throws the exception, if necessary.
//	 * @param am The AnalysisModel to check.
//	 * @param mat The Material to check.
//	 * @throws Exception - An exception to the not valid materials
//	 */
//	public void check(AnalysisModel am, Material mat) throws Exception {
//		try {
//			this.check(am);
//			this.check(mat);
//		} catch (AnalysisModelNotValid e) {
//			e.printStackTrace();
//			throw new Exception("Error AnalysisModelNotValid: " + e.getLocalizedMessage());
//		} catch (MaterialNotValid e) {
//			e.printStackTrace();
//			throw new Exception("Error MaterialNotValid: " + e.getLocalizedMessage());
//		}
//	}
	
}
