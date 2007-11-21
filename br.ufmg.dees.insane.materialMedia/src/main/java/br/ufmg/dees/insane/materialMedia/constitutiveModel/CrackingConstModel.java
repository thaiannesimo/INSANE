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

import java.io.Serializable;
import java.util.HashMap;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;

/**
 * @author Kelson Wolff
 *
 */
public abstract class CrackingConstModel implements ConstitutiveModel, Serializable{
	
	private static final long serialVersionUID = 1L;

//	protected double crackLimit;
	
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#mountC(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap)
	 */
	public IMatrix mountC(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		// TODO Auto-generated method stub
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#mountCt(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap)
	 */
	public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		// TODO Auto-generated method stub
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#mountCs(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap)
	 */
	public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		// TODO Auto-generated method stub
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#mountDualInternalVariableVector(br.ufmg.dees.insane.util.IVector, br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap)
	 */
	public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am,
			Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> pr) {
		// TODO Auto-generated method stub
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#check(br.ufmg.dees.insane.analysisModel.AnalysisModel)
	 */
	public void check(AnalysisModel am) throws AnalysisModelNotValid {
		// TODO Auto-generated method stub

	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#check(br.ufmg.dees.insane.materialMedia.material.Material)
	 */
	public void check(Material mat) throws MaterialNotValid {
		// TODO Auto-generated method stub

	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#getLabel()
	 */
	public String getLabel() {
		// TODO Auto-generated method stub
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#update(java.util.HashMap, java.util.HashMap)
	 */
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> vm) {
		// TODO Auto-generated method stub

	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#init(java.util.HashMap, java.util.HashMap, br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material)
	 */
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am,
			Material mat) {
		// TODO Auto-generated method stub

	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#getNumberOfVariables()
	 */
	public int getNumberOfVariables() {
		// TODO Auto-generated method stub
		return 0;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#getNumberOfPreviousVariables()
	 */
	public int getNumberOfPreviousVariables() {
		// TODO Auto-generated method stub
		return 0;
	}

//	/**
//	 * @return Returns the crackLimit.
//	 */
//	public double getCrackLimit() {
//		return crackLimit;
//	}
//
//	/**
//	 * @param crackLimit The crackLimit to set.
//	 */
//	public void setCrackLimit(double crackLimit) {
//		this.crackLimit = crackLimit;
//	}

}
