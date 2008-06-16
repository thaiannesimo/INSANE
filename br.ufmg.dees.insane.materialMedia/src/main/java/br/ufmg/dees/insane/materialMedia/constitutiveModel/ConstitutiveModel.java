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

import java.util.ArrayList;
import java.util.HashMap;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.continuousPointModel.ContinuousPointModel;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * A class representing constitutiveModel.
 *
 * @author Marcos Fonseca, Roque Pitangueira
 * @since 04/05/2005
 */
public abstract class ConstitutiveModel {

	/** 
	 * Mounts the constitutive matrix for the non-informed internal variable.
	 * @param am The analysis model of the constitutiveModel owner.
	 * @param mat The material of the constitutiveModel owner.
	 * @param cv A HashMap with constitutive variables of the constitutiveModel owner.
	 * @return The constitutive matrix for the non-informed internal variable.
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned
	 * by web Service - substitution of system.exit)
	 */
	public IMatrix mountC(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		throw new UnsupportedOperationException("Constituive model not valid!");
	}

	/** 
	 * Mounts the constitutive matrix for the non-informed internal variable.
	 * @param am The analysis model of the constitutiveModel owner.
	 * @param mat The material of the constitutiveModel owner.
	 * @param cv A HashMap with constitutive variables of the constitutiveModel owner.
	 * @return The constitutive matrix for the non-informed internal variable.
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned
	 * by web Service - substitution of system.exit)
	 */
	public IMatrix mountC(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		throw new UnsupportedOperationException("Constituive model not valid!");
	}
	
	/** 
	 * Mounts the constitutive tensor for the non-informed internal variable.
	 * @param am The Continuous Point Model of the constitutiveModel owner.
	 * @param mat The material of the constitutiveModel owner.
	 * @param cv A HashMap with constitutive variables of the constitutiveModel owner.
	 * @return The constitutive tensor for the non-informed internal variable.
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned
	 * by web Service - substitution of system.exit)
	 */
	public Tensor mountCTensor(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		throw new UnsupportedOperationException("Constituive model not valid!");
	}

	/** 
	 * Mounts the tangent constitutive matrix for the informed internal variable.
	 * @param am The analysis model of the constitutiveModel owner.
	 * @param mat The material of the constitutiveModel owner.
	 * @param cv A HashMap with constitutive variables of the constitutiveModel owner.
	 * @return The tangent constitutive matrix for the informed internal variable.
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned
	 * by web Service - substitution of system.exit)
	 */
	public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		throw new UnsupportedOperationException("Constituive model not valid!");
	}

	/** 
	 * Mounts the tangent constitutive matrix for the informed internal variable.
	 * @param am The continuous point model of the constitutiveModel owner.
	 * @param mat The material of the constitutiveModel owner.
	 * @param cv A HashMap with constitutive variables of the constitutiveModel owner.
	 * @param previous A HashMap with the previous constitutive variables
	 * @return The tangent constitutive matrix for the informed internal variable.
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned
	 * by web Service - substitution of system.exit)
	 */
	public IMatrix mountCt(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		throw new UnsupportedOperationException("Constituive model not valid!");
	}
	
	/** 
	 * Mounts the tangent constitutive tensor for the informed internal variable.
	 * @param am The Continuous Point Model of the constitutiveModel owner.
	 * @param mat The material of the constitutiveModel owner.
	 * @param cv A HashMap with constitutive variables of the constitutiveModel owner.
	 * @param previous A HashMap with the previous constitutive variables
	 * @return The tangent constitutive tensor for the informed internal variable.
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned
	 * by web Service - substitution of system.exit)
	 */
	public Tensor mountCtTensor(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		throw new UnsupportedOperationException("Constituive model not valid!");
	}

	/** 
	 * Mounts the secant constitutive matrix for the informed internal variable.
	 * @param am The analysis model of the constitutiveModel owner.
	 * @param mat The material of the constitutiveModel owner.
	 * @param cv A HashMap with constitutive variables of the constitutiveModel owner.
	 * @return The secant constitutive matrix for the informed internal variable.
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned
	 * by web Service - substitution of system.exit)
	 */
	public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		throw new UnsupportedOperationException("Constituive model not valid!");
	}

	/**
	 * Mounts the secant constitutive matrix for the informed internal variable.
	 * @param am The continuous point model of the constitutiveModel owner.
	 * @param mat The material of the constitutiveModel owner.
	 * @param cv A HashMap with constitutive variables of the constitutiveModel owner.
	 * @return The secant constitutive matrix for the informed internal variable.
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned
	 * by web Service - substitution of system.exit)
	 */
	public IMatrix mountCs(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		throw new UnsupportedOperationException("Constituive model not valid!");
	}
	
	/**
	 * Mounts the secant constitutive tensor for the informed internal variable.
	 * @param am The Continuous Point Model of the constitutiveModel owner.
	 * @param mat The material of the constitutiveModel owner.
	 * @param cv A HashMap with constitutive variables of the constitutiveModel owner.
	 * @return The secant constitutive tensor for the informed internal variable.
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned
	 * by web Service - substitution of system.exit)
	 */
	public Tensor mountCsTensor(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		throw new UnsupportedOperationException("Constituive model not valid!");
	}

	/** 
	 * Mounts the matrix of the dual internal variable for the informed internal variable.
	 * @param e A vector representing the material point internal variable.
	 * @param am The analysis model of the constitutiveModel owner.
	 * @param mat The material of the constitutiveModel owner.
	 * @param cv A HashMap with constitutive variables of the constitutiveModel owner. 
	 * @param previous A HashMap with constitutive variables that must be stored.
	 * @return The matrix of the dual internal variable for the informed internal variable.
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned
	 * by web Service - substitution of system.exit)
	 */
	public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		throw new UnsupportedOperationException("Constituive model not valid!");
	}

	/** 
	 * Mounts the matrix of the dual internal variable for the informed internal variable.
	 * @param e A vector representing the material point internal variable.
	 * @param am The Continuous Point Model of the constitutiveModel owner.
	 * @param mat The material of the constitutiveModel owner.
	 * @param cv A HashMap with constitutive variables of the constitutiveModel owner. 
	 * @param previous a HashMap with the previous constitutive variables
	 * @return The matrix of the dual internal variable for the informed internal variable.
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned
	 * by web Service - substitution of system.exit)
	 */
	public IVector mountDualInternalVariableVector(IVector e, ContinuousPointModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		throw new UnsupportedOperationException("Constituive model not valid!");
	}

	/** 
	 * Checks the AnalysisModel of the constitutiveModel owner.
	 * @param am The AnalysisModel to check.
	 * @throws AnalysisModelNotValid To prevent an invalid AnalysisModel for the ConstitutiveModel
	 */
	public void check(AnalysisModel am) throws AnalysisModelNotValid {
		throw new UnsupportedOperationException("Constituive model not valid!");
	}

	/** 
	 * Checks the the ContinuousPointModel of the constitutiveModel owner.
	 * @param am The ContinuousPointModel to check.
	 * @throws ContinuousPointModelNotValid To prevent an invalid ContinuousPointModel for the ConstitutiveModel
	 */
	public void check(ContinuousPointModel am) throws ContinuousPointModelNotValid {
		throw new UnsupportedOperationException("Constituive model not valid!");
	}

	/** 
	 * Checks the the material of the constitutiveModel owner.
	 * @param mat The material to check
	 * @throws MaterialNotValid To prevent a invalid Material for the ConstitutiveModel
	 */
	public abstract void check(Material mat) throws MaterialNotValid;

	/**
	 * Returns the label of this ConstitutiveModel.
	 * @return Returns the label.
	 */
	public abstract String getLabel();

	/** 
	 * The constitutive model updates the state of its owner's variables. 
	 * @param previous A map with the previous constitutive variables
	 * @param cv A map with the real constitutive variables
	 */
	public abstract void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv);

	/**
	 * Inits the state of the constitutiveModel owner's variables map.
	 * @param previous A map with the previous constitutive variables
	 * @param cv A map with the real constitutive variables
	 * @param am AnalysisModel
	 * @param mat A Material
	 * 
	 */
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
		throw new UnsupportedOperationException("Constituive model not valid!");
	}
	
	/**
	 * Inits the state of the constitutiveModel owner's variables map.
	 * @param previous A map with the previous constitutive variables
	 * @param cv A map with the real constitutive variables
	 * @param am AnalysisModel
	 * @param mat A Material
	 * 
	 */
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, ContinuousPointModel am, Material mat) {
		throw new UnsupportedOperationException("Constituive model not valid!");
	}

	/**
	 * Returns the number of previous variables of this ConstitutiveModel.
	 * @return Returns the number of previous variables.
	 */
	public abstract int getNumberOfVariables();

	/**
	 * Returns the number of previous variables of this ConstitutiveModel.
	 * @return Returns the number of previous variables.
	 */
	public abstract int getNumberOfPreviousVariables();

	/** 
	 * Checks if an given analysisModel is combinable with this constitutive model.
	 * @param a The analysis model to be checked.
	 * @return Returns true if the analysis model is combinable with this constitutive model.
	 */
	public abstract boolean isCombinable(AnalysisModel a);

	/**
	 * Generates a list of the constitutive models that combine with a given analysis model.
	 * @param am The given analysis model
	 * @return An array with the constitutive models that combine with the given analysis model
	 */
	public static ArrayList<ConstitutiveModel> getCombinables(AnalysisModel am) {
		ArrayList<ConstitutiveModel> constitutiveModelList  = new ArrayList<ConstitutiveModel>();
		ArrayList<ConstitutiveModel> all =  ConstitutiveModel.getInstanciables();
		for (int i = 0; i < all.size(); i++) {
			ConstitutiveModel cm = all.get(i);
			if (cm.isCombinable(am)) {
				constitutiveModelList.add(cm);
			}
		}
		return constitutiveModelList;
	}

	/**
	 * Returns a list with all instanciable constitutive models.
	 * @return A list with all instanciable constitutive models.
	 */
	public static ArrayList<ConstitutiveModel> getInstanciables() {
		ArrayList<ConstitutiveModel> icms = new ArrayList<ConstitutiveModel>();
		icms.add(new LinearElasticConstModel());
		icms.add(new MicroplaneConstModelLeukart());
		icms.add(new MicroplaneConstModelOzbolt());
		icms.add(new OnePointConstModel());
		icms.add(new PolarVonMisesConstModel());
		icms.add(new VonMisesConstModel());
		return icms;
	}

	/**
	 * Creates a instance of ConstitutiveModel according with its label.
	 * @param s The string label of the constitutive model to be created
	 * @return A instance of ConstitutiveModel according with its label
	 */
	public static ConstitutiveModel createInstance(String s) {
		ArrayList<ConstitutiveModel> all = ConstitutiveModel.getInstanciables();
		for (int i = 0; i < all.size(); i++) {
			ConstitutiveModel cm = all.get(i);
			if (cm.getLabel().equals(s.trim())) {
				return cm;
			}
		}
		return null;
	}

}
