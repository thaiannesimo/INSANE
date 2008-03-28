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
import br.ufmg.dees.insane.analysisModel.PlaneStrain;
import br.ufmg.dees.insane.analysisModel.PlaneStress;
import br.ufmg.dees.insane.continuousPointModel.ContinuousPointModel;
import br.ufmg.dees.insane.continuousPointModel.MicroplanePointModel;
import br.ufmg.dees.insane.materialMedia.material.Carol;
import br.ufmg.dees.insane.materialMedia.material.CarolPTV;
import br.ufmg.dees.insane.materialMedia.material.Kuhl;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.MicroplaneDamageMaterial;
import br.ufmg.dees.insane.materialMedia.material.OzboltPTV;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/** A class representing a MicroplaneConstModel.
 * @author Jamile Fuina
 * 01/08/2007
 */
public class MicroplaneConstModel implements ConstitutiveModel , Serializable {

	private static final long serialVersionUID = 1L;

	/** The tolerance used to verify damage.*/ 
	private final double mdTOL = 1.0e-6; 

	/** Represents one microplane this constitutive model.*/
	public static final String MICROPLANE = "MICROPLANE";

	/** The strain vector of a microplane.*/
	public static final String STRAINS = "STRAINS";

	/** The stress vector of a microplane.*/
	public static final String STRESS = "STRESS";

	/** The normal vector of a microplane.*/
	public static final String NORMAL = "NORMAL";

	/** The volumetric damage this microplane constitutive model.*/
	public static final String VOLUMETRIC_DAMAGE = "VOLUMETRIC_DAMAGE";

	/** The deviatoric damage this microplane constitutive model.*/
	public static final String DEVIATORIC_DAMAGE = "DEVIATORIC_DAMAGE";   

	/** The shear damage this microplane constitutive model.*/
	public static final String SHEAR_DAMAGE = "SHEAR_DAMAGE";   

	/** The volumetric damage multiplier that represents the history parameter of the damage loading function.*/
	public static final String VOL_DAMAGE_MULTIPLIER = "VOL_DAMAGE_MULTIPLIER";  

	/** The deviatoric damage multiplier that represents the history parameter of the damage loading function.*/
	public static final String DEV_DAMAGE_MULTIPLIER = "DEV_DAMAGE_MULTIPLIER";

	/** The shear damage multiplier that represents the history parameter of the damage loading function.*/
	public static final String SHEAR_DAMAGE_MULTIPLIER = "SHEAR_DAMAGE_MULTIPLIER"; 

	/**Constructs this Constitutive Model.*/    
	public MicroplaneConstModel() {

	}

	/** {@inheritDoc} */
	public String getLabel() {
		return "MicroplaneConstModel";
	}

	/** {@inheritDoc} */
	public IVector mountDualInternalVariableVector(IVector et, AnalysisModel am, Material mat, HashMap<Object, Object> mp, HashMap<Object, Object> previous) throws Exception {
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> hm) throws Exception {
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> hm) throws Exception {
		return null;
	}
	
	/** {@inheritDoc} */
	public IMatrix mountC(AnalysisModel am, Material mat, HashMap<Object, Object> hm) throws Exception {
		return null;
	}

	/** {@inheritDoc} */
	public void check(AnalysisModel am) throws AnalysisModelNotValid {
		if (!(am instanceof PlaneStrain 
			|| am instanceof PlaneStress)) {
			throw new AnalysisModelNotValid(this.getLabel() + " and " + am.getLabel());
		}

	}

	/** {@inheritDoc} */
	public void check(ContinuousPointModel am) throws ContinuousPointModelNotValid {
		if (!(am instanceof MicroplanePointModel)) {
			throw new ContinuousPointModelNotValid(this.getLabel() + " and " + am.getLabel());
		}
	}

	/** {@inheritDoc} */
	public void check(Material mat) throws MaterialNotValid {
		if (!(mat instanceof Kuhl || mat instanceof Carol || mat instanceof CarolPTV || mat instanceof OzboltPTV)) {
			throw new MaterialNotValid(this.getLabel() + " and " + mat.getClass());
		}
	} 
	
	/** {@inheritDoc} */
	public IVector mountDualInternalVariableVector(IVector et, ContinuousPointModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		this.check(am, mat);
		IMatrix m = new IMatrix(3, 4);
		m.setZero();
		IVector stressMicroplane = new IVector(5);
		double dv = ((Double) previous.get(MicroplaneConstModel.VOLUMETRIC_DAMAGE));	
		double dd = ((Double) previous.get(MicroplaneConstModel.DEVIATORIC_DAMAGE));	// estou em duvidas se utilizo o mapa do previous ou o do cv
		double dt = ((Double) previous.get(MicroplaneConstModel.SHEAR_DAMAGE));	// do jeito que está estou atualizando d e k de passo em passo
		double kv = ((Double) previous.get(MicroplaneConstModel.VOL_DAMAGE_MULTIPLIER));
		double kd = ((Double) previous.get(MicroplaneConstModel.DEV_DAMAGE_MULTIPLIER));	
		double kt = ((Double) previous.get(MicroplaneConstModel.SHEAR_DAMAGE_MULTIPLIER));
		double volEnergy = ((MicroplaneDamageMaterial) mat).volEnergy(((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(0), cv);
		double devEnergy = ((MicroplaneDamageMaterial) mat).devEnergy(((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(1), cv);
		double tanEnergy = ((MicroplaneDamageMaterial) mat).tanEnergy(((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(2), ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(3), ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(4), cv);
		double fv = this.volLoadFunction(volEnergy, ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(0), mat, dv);
		double fd = this.devLoadFunction(devEnergy, ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(1), mat, dd);
		double fs = this.shearLoadFunction(tanEnergy, mat, dt, ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(0));
		if (fv > this.mdTOL) {
			if (volEnergy > kv) {
				cv.put(MicroplaneConstModel.VOL_DAMAGE_MULTIPLIER, volEnergy);
			} else {
				cv.put(MicroplaneConstModel.VOL_DAMAGE_MULTIPLIER, kv);
			}
		}

		if (fd > this.mdTOL) { 
			if (devEnergy > kd) {
				cv.put(MicroplaneConstModel.DEV_DAMAGE_MULTIPLIER, devEnergy);
			} else {
				cv.put(MicroplaneConstModel.DEV_DAMAGE_MULTIPLIER, kd);
			}
		}

		if (fs > this.mdTOL) {
			if (tanEnergy > kt) {
				cv.put(MicroplaneConstModel.SHEAR_DAMAGE_MULTIPLIER, tanEnergy);
			} else {
				cv.put(MicroplaneConstModel.SHEAR_DAMAGE_MULTIPLIER, kt);
			}
		}
		m.setElement(0, 0, ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(0));
		m.setElement(1, 0, ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(1));
		m.setElement(2, 0, ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(2));
		m.setElement(2, 1, ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(3));
		m.setElement(2, 2, ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(4));
		m.setElement(0, 1, ((Double) cv.get(MicroplaneConstModel.VOL_DAMAGE_MULTIPLIER)));
		m.setElement(1, 1, ((Double) cv.get(MicroplaneConstModel.DEV_DAMAGE_MULTIPLIER)));
		m.setElement(2, 3, ((Double) cv.get(MicroplaneConstModel.SHEAR_DAMAGE_MULTIPLIER)));
		cv.put(MicroplaneConstModel.VOLUMETRIC_DAMAGE, mat.getPs(m).getElement(0, 0));
		cv.put(MicroplaneConstModel.DEVIATORIC_DAMAGE, mat.getPs(m).getElement(1, 0));
		cv.put(MicroplaneConstModel.SHEAR_DAMAGE, mat.getPs(m).getElement(2, 0));
		stressMicroplane = am.getDualInternalVariableOperator(mat.getPs(m)).mul(((IVector) cv.get(MicroplaneConstModel.STRAINS)));
		cv.put(MicroplaneConstModel.STRESS, stressMicroplane);
		return stressMicroplane;
	}

	/** {@inheritDoc} */
	public IMatrix mountCt(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous)throws Exception {
		this.check(am, mat);
		IMatrix ct = new IMatrix(6, 6);
		ct.setZero();
		double dfdkv = ((MicroplaneDamageMaterial) mat).volDamageGrad(((Double) cv.get(MicroplaneConstModel.VOL_DAMAGE_MULTIPLIER)), ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(0));
		double frac1 = (((IVector) cv.get(MicroplaneConstModel.STRESS)).getElement(0) * ((IVector) cv.get(MicroplaneConstModel.STRESS)).getElement(0)) / ((1.0 - ((Double) cv.get(MicroplaneConstModel.VOLUMETRIC_DAMAGE))) * (1.0 - ((Double) cv.get(MicroplaneConstModel.VOLUMETRIC_DAMAGE))));
		IMatrix aux11 = new IMatrix(6, 1);
		IMatrix aux12 = ((MicroplanePointModel) am).getVolInternalVariableOperator().toMatrix();
		aux11.transpose(aux12);	
		IMatrix aux1 = aux12.kroneckerProduct(aux11);
		aux1.scale(dfdkv * frac1);
		double dfdkd = ((MicroplaneDamageMaterial) mat).devDamageGrad(((Double) cv.get(MicroplaneConstModel.DEV_DAMAGE_MULTIPLIER)), ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(1));
		double frac2 = (((IVector) cv.get(MicroplaneConstModel.STRESS)).getElement(1) * ((IVector) cv.get(MicroplaneConstModel.STRESS)).getElement(1)) / ((1.0 - ((Double) cv.get(MicroplaneConstModel.DEVIATORIC_DAMAGE))) * (1.0 - ((Double) cv.get(MicroplaneConstModel.DEVIATORIC_DAMAGE))));
		IMatrix aux22 = new IMatrix(6, 1);
		IMatrix aux21 = ((MicroplanePointModel) am).getDevInternalVariableOperator((IVector) cv.get(MicroplaneConstModel.NORMAL)).toMatrix();
		aux22.transpose(aux21);
		IMatrix aux2 = aux21.kroneckerProduct(aux22);
		aux2.scale(dfdkd * frac2);
		ct.add(aux1, aux2);
		double dfdkt = ((MicroplaneDamageMaterial) mat).shearDamageGrad(((Double) cv.get(MicroplaneConstModel.SHEAR_DAMAGE_MULTIPLIER)), ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(0));
		IVector shearStress = new IVector(3);
		shearStress.setElement(0, ((IVector) cv.get(MicroplaneConstModel.STRESS)).getElement(2));
		shearStress.setElement(1, ((IVector) cv.get(MicroplaneConstModel.STRESS)).getElement(3));
		shearStress.setElement(2, ((IVector) cv.get(MicroplaneConstModel.STRESS)).getElement(4));
		IMatrix aux33 = new IMatrix(1, 3); 
		IMatrix aux13 = shearStress.toMatrix();
		aux33.transpose(aux13);	
		IMatrix h = aux13.kroneckerProduct(aux33);
		h.scale(1.0 / ((1.0 - ((Double) cv.get(MicroplaneConstModel.SHEAR_DAMAGE))) * (1.0 - ((Double) cv.get(MicroplaneConstModel.SHEAR_DAMAGE)))));
		IMatrix aux3 = this.mulTEtT(h, cv);
		aux3.scale(dfdkt);
		ct.add(aux3);
		ct.sub(this.mountCs(am, mat, cv), ct);
		return ct;
	}

	/** {@inheritDoc} */
	public IMatrix mountCs(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		this.check(am, mat);
		IMatrix cs = new IMatrix(6, 6);
		cs.setZero();
		IMatrix aux11 = new IMatrix(6, 1);
		IMatrix aux12 = ((MicroplanePointModel) am).getVolInternalVariableOperator().toMatrix();
		aux11.transpose(aux12);	
		IMatrix aux1 = aux12.kroneckerProduct(aux11);
		double f1 = (1.0 - (Double) cv.get(MicroplaneConstModel.VOLUMETRIC_DAMAGE)) * ((MicroplaneDamageMaterial) mat).getEvo();
		aux1.scale(f1);
		IMatrix aux22 = new IMatrix(6, 1);
		IMatrix aux21 = ((MicroplanePointModel) am).getDevInternalVariableOperator((IVector) cv.get(MicroplaneConstModel.NORMAL)).toMatrix();
		aux22.transpose(aux21);
		IMatrix aux2 = aux21.kroneckerProduct(aux22);
		double f2 = (1.0 - (Double) cv.get(MicroplaneConstModel.DEVIATORIC_DAMAGE)) * ((MicroplaneDamageMaterial) mat).getEdo();
		aux2.scale(f2);
		cs.add(aux1, aux2);
		IMatrix h = ((MicroplaneDamageMaterial) mat).getEto();
		h.scale(1.0 - ((Double) cv.get(MicroplaneConstModel.SHEAR_DAMAGE)));
		IMatrix aux3 = this.mulTEtT(h, cv);
		cs.add(aux3);
		return cs;
	}

	/** {@inheritDoc} */
	public IMatrix mountC(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		this.check(am, mat);
		IMatrix c = new IMatrix(6, 6);
		c.setZero();
		IMatrix aux11 = new IMatrix(6, 1);
		IMatrix aux12 = ((MicroplanePointModel) am).getVolInternalVariableOperator().toMatrix();
		aux11.transpose(aux12);	
		IMatrix aux1 = aux12.kroneckerProduct(aux11);
		aux1.scale(((MicroplaneDamageMaterial) mat).getEvo());
		IMatrix aux22 = new IMatrix(6, 1);
		IMatrix aux21 = ((MicroplanePointModel) am).getDevInternalVariableOperator((IVector) cv.get(MicroplaneConstModel.NORMAL)).toMatrix();
		aux22.transpose(aux21);
		IMatrix aux2 = aux21.kroneckerProduct(aux22);
		aux2.scale(((MicroplaneDamageMaterial) mat).getEdo());
		c.add(aux1, aux2);
		IMatrix h = ((MicroplaneDamageMaterial) mat).getEto();
		IMatrix aux3 = this.mulTEtT(h, cv);
		c.add(aux3);
		return c;
	}

	/** 
	 * Checks the ContinuousPointModel and Material of the constitutiveModel owner, and throws the exception, if necessary.
	 * @param am The ContinuousPointModel to check.
	 * @param mat The Material to check.
	 * @throws Exception - An exception to the not valid materials
	 */
	public void check(ContinuousPointModel am, Material mat) throws Exception {
		try {
			this.check(am);
			this.check(mat);
		} catch (ContinuousPointModelNotValid e) {
			e.printStackTrace();
			throw new Exception("Error ContinuousPointModelNotValid: " + e.getLocalizedMessage());
		} catch (MaterialNotValid e) {
			e.printStackTrace();
			throw new Exception("Error MaterialNotValid: " + e.getLocalizedMessage());
		}
	}
	
	/** 
	 * Checks the AnalysisModel and Material of the constitutiveModel owner, and throws the exception, if necessary.
	 * @param am The AnalysisModel to check.
	 * @param mat The Material to check.
	 * @throws Exception - An exception to the not valid materials
	 */
	public void check(AnalysisModel am, Material mat) throws Exception {
		try {
			this.check(am);
			this.check(mat);
		} catch (AnalysisModelNotValid e) {
			e.printStackTrace();
			throw new Exception("Error AnalysisModelNotValid: " + e.getLocalizedMessage());
		} catch (MaterialNotValid e) {
			e.printStackTrace();
			throw new Exception("Error MaterialNotValid: " + e.getLocalizedMessage());
		}
	}

	/** Returns the result of multiplying the third-order transposed tensor with a second-order tensor with a third-order tensor. 
	 * @param h The matrix that relates the increments of tangential stress and strain 
	 * @param cv  The map with the osntitutive variables
	 * @return The result of multiplying the third-order transposed tensor with a second-order tensor with a third-order tensor.
	 */
	public IMatrix mulTEtT(IMatrix h, HashMap<Object, Object> cv) {
		IMatrix tet = new IMatrix(6, 6);
		tet.setZero();
		double n1 = ((IVector) cv.get(MicroplaneConstModel.NORMAL)).getElement(0);
		double n2 = ((IVector) cv.get(MicroplaneConstModel.NORMAL)).getElement(1);
		double n3 = ((IVector) cv.get(MicroplaneConstModel.NORMAL)).getElement(2);
		tet.setElement(0, 0, (h.getElement(0, 0) / 4.0) * (2.0 * n1 - 2.0 * n1 * n1 * n1) * (2.0 * n1 - 2.0 * n1 * n1 * n1)
				+ (h.getElement(1, 1) / 4.0) * (-2.0 * n1 * n1 * n2) * (-2.0 * n1 * n1 * n2)
				+ (h.getElement(2, 2) / 4.0) * (-2.0 * n1 * n1 * n3) * (-2.0 * n1 * n1 * n3)
				+ (h.getElement(0, 1) / 2.0) * (2.0 * n1 - 2.0 * n1 * n1 * n1) * (-2.0 * n1 * n1 * n2)
				+ (h.getElement(0, 2) / 2.0) * (2.0 * n1 - 2.0 * n1 * n1 * n1) * (-2.0 * n1 * n1 * n3)
				+ (h.getElement(1, 2) / 2.0) * (-2.0 * n1 * n1 * n2) * (-2.0 * n1 * n1 * n3));
		tet.setElement(1, 1, (h.getElement(0, 0) / 4.0) * (-2.0 * n2 * n2 * n1) * (-2.0 * n2 * n2 * n1)
				+ (h.getElement(1, 1) / 4.0) * (2.0 * n2 - 2.0 * n2 * n2 * n2) * (2.0 * n2 - 2.0 * n2 * n2 * n2)
				+ (h.getElement(2, 2) / 4.0) * (-2.0 * n2 * n2 * n3) * (-2.0 * n2 * n2 * n3)
				+ (h.getElement(0, 1) / 2.0) * (2.0 * n2 - 2.0 * n2 * n2 * n2) * (-2.0 * n2 * n2 * n1)
				+ (h.getElement(0, 2) / 2.0) * (-2.0 * n2 * n2 * n1) * (-2.0 * n2 * n2 * n3)
				+ (h.getElement(1, 2) / 2.0) * (2.0 * n2 - 2.0 * n2 * n2 * n2) * (-2.0 * n2 * n2 * n3)); 
		tet.setElement(2, 2, (h.getElement(0, 0) / 4.0) * (-2.0 * n3 * n3 * n1) * (-2.0 * n3 * n3 * n1)
				+ (h.getElement(1, 1) / 4.0) * (-2.0 * n3 * n3 * n2) * (-2.0 * n3 * n3 * n2)
				+ (h.getElement(2, 2) / 4.0) * (2.0 * n3 - 2.0 * n3 * n3 * n3) * (2.0 * n3 - 2.0 * n3 * n3 * n3)
				+ (h.getElement(0, 1) / 2.0) * (-2.0 * n3 * n3 * n1) * (-2.0 * n3 * n3 * n2)
				+ (h.getElement(0, 2) / 2.0) * (-2.0 * n3 * n3 * n1) * (2.0 * n3 - 2.0 * n3 * n3 * n3)
				+ (h.getElement(1, 2) / 2.0) * (-2.0 * n3 * n3 * n2) * (2.0 * n3 - 2.0 * n3 * n3 * n3));
		tet.setElement(3, 3, (h.getElement(0, 0) / 4.0) * (n2 - 2.0 * n1 * n1 * n2) * (n2 - 2.0 * n1 * n1 * n2)
				+ (h.getElement(1, 1) / 4.0) * (n1 - 2.0 * n2 * n2 * n1) * (n1 - 2.0 * n2 * n2 * n1)
				+ (h.getElement(2, 2) / 4.0) * (-2.0 * n1 * n2 * n3) * (-2.0 * n1 * n2 * n3)
				+ (h.getElement(0, 1) / 2.0) * (n2 - 2.0 * n1 * n1 * n2) * (n1 - 2.0 * n2 * n2 * n1)
				+ (h.getElement(0, 2) / 2.0) * (n2 - 2.0 * n1 * n1 * n2) * (-2.0 * n1 * n2 * n3)
				+ (h.getElement(1, 2) / 2.0) * (-2.0 * n1 * n2 * n3) * (n1 - 2.0 * n2 * n2 * n1));
		tet.setElement(4, 4, (h.getElement(0, 0) / 4.0) * (n3 - 2.0 * n1 * n1 * n3) * (n3 - 2.0 * n1 * n1 * n3)
				+ (h.getElement(1, 1) / 4.0) * (-2.0 * n1 * n2 * n3) * (-2.0 * n1 * n2 * n3)
				+ (h.getElement(2, 2) / 4.0) * (n1 - 2.0 * n3 * n3 * n1) * (n1 - 2.0 * n3 * n3 * n1)
				+ (h.getElement(0, 1) / 2.0) * (n3 - 2.0 * n1 * n1 * n3) * (-2.0 * n1 * n2 * n3)
				+ (h.getElement(0, 2) / 2.0) * (n3 - 2.0 * n1 * n1 * n3) * (n1 - 2.0 * n3 * n3 * n1)
				+ (h.getElement(1, 2) / 2.0) * (-2.0 * n1 * n2 * n3) * (n1 - 2.0 * n3 * n3 * n1));
		tet.setElement(5, 5, (h.getElement(0, 0) / 4.0) * (-2.0 * n1 * n2 * n3) * (-2.0 * n1 * n2 * n3)
				+ (h.getElement(1, 1) / 4.0) * (n3 - 2.0 * n2 * n2 * n3) * (n3 - 2.0 * n2 * n2 * n3)
				+ (h.getElement(2, 2) / 4.0) * (n2 - 2.0 * n3 * n3 * n2) * (n2 - 2.0 * n3 * n3 * n2)
				+ (h.getElement(0, 1) / 2.0) * (-2.0 * n1 * n2 * n3) * (n3 - 2.0 * n2 * n2 * n3)
				+ (h.getElement(0, 2) / 2.0) * (-2.0 * n1 * n2 * n3) * (n2 - 2.0 * n3 * n3 * n2)
				+ (h.getElement(1, 2) / 2.0) * (n3 - 2.0 * n2 * n2 * n3) * (n2 - 2.0 * n3 * n3 * n2));
		tet.setElement(1, 0, (h.getElement(0, 0) / 4.0) * (2.0 * n1 - 2.0 * n1 * n1 * n1) * (-2.0 * n1 * n2 * n2)
				+ (h.getElement(1, 1) / 4.0) * (-2.0 * n1 * n1 * n2) * (2.0 * n2 - 2.0 * n2 * n2 * n2)
				+ (h.getElement(2, 2) / 4.0) * (-2.0 * n1 * n1 * n3) * (-2.0 * n2 * n2 * n3)
				+ (h.getElement(0, 1) / 4.0) * (2.0 * n1 - 2.0 * n1 * n1 * n1) * (2.0 * n2 - 2.0 * n2 * n2 * n2)
				+ (h.getElement(0, 1) / 4.0) * (-2.0 * n1 * n1 * n2) * (-2.0 * n2 * n2 * n1)
				+ (h.getElement(0, 2) / 4.0) * (2.0 * n1 - 2.0 * n1 * n1 * n1) * (-2.0 * n2 * n2 * n3)
				+ (h.getElement(0, 2) / 4.0) * (-2.0 * n1 * n1 * n3) * (-2.0 * n2 * n2 * n1)
				+ (h.getElement(1, 2) / 4.0) * (-2.0 * n1 * n1 * n2) * (-2.0 * n2 * n2 * n3)
				+ (h.getElement(1, 2) / 4.0) * (-2.0 * n1 * n1 * n3) * (2.0 * n2 - 2.0 * n2 * n2 * n2));
		tet.setElement(0, 1, tet.getElement(1, 0));
		tet.setElement(2, 0, (h.getElement(0, 0) / 4.0) * (-2.0 * n3 * n3 * n1) * (2.0 * n1 - 2.0 * n1 * n1 * n1)
				+ (h.getElement(1, 1) / 4.0) * (-2.0 * n3 * n3 * n2) * (-2.0 * n1 * n1 * n2)
				+ (h.getElement(2, 2) / 4.0) * (2.0 * n3 - 2.0 * n3 * n3 * n3) * (-2.0 * n1 * n1 * n3)
				+ (h.getElement(0, 1) / 4.0) * (-2.0 * n3 * n3 * n1) * (-2.0 * n1 * n1 * n2)
				+ (h.getElement(0, 1) / 4.0) * (-2.0 * n3 * n3 * n2) * (2.0 * n1 - 2.0 * n1 * n1 * n1)
				+ (h.getElement(0, 2) / 4.0) * (-2.0 * n3 * n3 * n1) * (-2.0 * n1 * n1 * n3)
				+ (h.getElement(0, 2) / 4.0) * (2.0 * n3 - 2.0 * n3 * n3 * n3) * (2.0 * n1 - 2.0 * n1 * n1 * n1)
				+ (h.getElement(1, 2) / 4.0) * (-2.0 * n3 * n3 * n2) * (-2.0 * n1 * n1 * n3)
				+ (h.getElement(1, 2) / 4.0) * (2.0 * n3 - 2.0 * n3 * n3 * n3) * (-2.0 * n1 * n1 * n2));
		tet.setElement(0, 2, tet.getElement(2, 0));
		tet.setElement(3, 0, (h.getElement(0, 0) / 4.0) * (n2 - 2.0 * n1 * n1 * n2) * (2.0 * n1 - 2.0 * n1 * n1 * n1)
				+ (h.getElement(1, 1) / 4.0) * (n1 - 2.0 * n2 * n2 * n1) * (-2.0 * n1 * n1 * n2)
				+ (h.getElement(2, 2) / 4.0) * (-2.0 * n1 * n2 * n3) * (-2.0 * n1 * n1 * n3)
				+ (h.getElement(0, 1) / 4.0) * (n2 - 2.0 * n1 * n1 * n2) * (-2.0 * n1 * n1 * n2)
				+ (h.getElement(0, 1) / 4.0) * (n1 - 2.0 * n2 * n2 * n1) * (2.0 * n1 - 2.0 * n1 * n1 * n1)
				+ (h.getElement(0, 2) / 4.0) * (n2 - 2.0 * n1 * n1 * n2) * (-2.0 * n1 * n1 * n3)
				+ (h.getElement(0, 2) / 4.0) * (-2.0 * n1 * n2 * n3) * (2.0 * n1 - 2.0 * n1 * n1 * n1)
				+ (h.getElement(1, 2) / 4.0) * (n1 - 2.0 * n2 * n2 * n1) * (-2.0 * n1 * n1 * n3)
				+ (h.getElement(1, 2) / 4.0) * (-2.0 * n1 * n2 * n3) * (-2.0 * n1 * n1 * n2));
		tet.setElement(0, 3, tet.getElement(3, 0));
		tet.setElement(4, 0, (h.getElement(0, 0) / 4.0) * (n3 - 2.0 * n1 * n1 * n3) * (2.0 * n1 - 2.0 * n1 * n1 * n1)
				+ (h.getElement(1, 1) / 4.0) * (-2.0 * n1 * n2 * n3) * (-2.0 * n1 * n1 * n2)
				+ (h.getElement(2, 2) / 4.0) * (n1 - 2.0 * n3 * n3 * n1) * (-2.0 * n1 * n1 * n3)
				+ (h.getElement(0, 1) / 4.0) * (n3 - 2.0 * n1 * n1 * n3) * (-2.0 * n1 * n1 * n2)
				+ (h.getElement(0, 1) / 4.0) * (-2.0 * n1 * n2 * n3) * (2.0 * n1 - 2.0 * n1 * n1 * n1)
				+ (h.getElement(0, 2) / 4.0) * (n3 - 2.0 * n1 * n1 * n3) * (-2.0 * n1 * n1 * n3)
				+ (h.getElement(0, 2) / 4.0) * (n1 - 2.0 * n3 * n3 * n1) * (2.0 * n1 - 2.0 * n1 * n1 * n1)
				+ (h.getElement(1, 2) / 4.0) * (-2.0 * n1 * n2 * n3) * (-2.0 * n1 * n1 * n3)
				+ (h.getElement(1, 2) / 4.0) * (n1 - 2.0 * n3 * n3 * n1) * (-2.0 * n1 * n1 * n2));
		tet.setElement(0, 4, tet.getElement(4, 0));
		tet.setElement(5, 0, (h.getElement(0, 0) / 4.0) * (-2.0 * n1 * n2 * n3) * (2.0 * n1 - 2.0 * n1 * n1 * n1)
				+ (h.getElement(1, 1) / 4.0) * (n3 - 2.0 * n2 * n2 * n3) * (-2.0 * n1 * n1 * n2)
				+ (h.getElement(2, 2) / 4.0) * (n2 - 2.0 * n3 * n3 * n2) * (-2.0 * n1 * n1 * n3)
				+ (h.getElement(0, 1) / 4.0) * (-2.0 * n1 * n2 * n3) * (-2.0 * n1 * n1 * n2)
				+ (h.getElement(0, 1) / 4.0) * (n3 - 2.0 * n2 * n2 * n3) * (2.0 * n1 - 2.0 * n1 * n1 * n1)
				+ (h.getElement(0, 2) / 4.0) * (-2.0 * n1 * n2 * n3) * (-2.0 * n1 * n1 * n3)
				+ (h.getElement(0, 2) / 4.0) * (n2 - 2.0 * n3 * n3 * n2) * (2.0 * n1 - 2.0 * n1 * n1 * n1)
				+ (h.getElement(1, 2) / 4.0) * (n3 - 2.0 * n2 * n2 * n3) * (-2.0 * n1 * n1 * n3)
				+ (h.getElement(1, 2) / 4.0) * (n2 - 2.0 * n3 * n3 * n2) * (-2.0 * n1 * n1 * n2));
		tet.setElement(0, 5, tet.getElement(5, 0));
		tet.setElement(2, 1, (h.getElement(0, 0) / 4.0) * (-2.0 * n3 * n3 * n1) * (-2.0 * n2 * n2 * n1)
				+ (h.getElement(1, 1) / 4.0) * (-2.0 * n3 * n3 * n2) * (2.0 * n2 - 2.0 * n2 * n2 * n2)
				+ (h.getElement(2, 2) / 4.0) * (2.0 * n3 - 2.0 * n3 * n3 * n3) * (-2.0 * n2 * n2 * n3)
				+ (h.getElement(0, 1) / 4.0) * (-2.0 * n3 * n3 * n1) * (2.0 * n2 - 2.0 * n2 * n2 * n2)
				+ (h.getElement(0, 1) / 4.0) * (-2.0 * n3 * n3 * n2) * (-2.0 * n2 * n2 * n1)
				+ (h.getElement(0, 2) / 4.0) * (-2.0 * n3 * n3 * n1) * (-2.0 * n2 * n2 * n3)
				+ (h.getElement(0, 2) / 4.0) * (2.0 * n3 - 2.0 * n3 * n3 * n3) * (-2.0 * n2 * n2 * n1)
				+ (h.getElement(1, 2) / 4.0) * (-2.0 * n3 * n3 * n2) * (-2.0 * n2 * n2 * n3)
				+ (h.getElement(1, 2) / 4.0) * (2.0 * n3 - 2.0 * n3 * n3 * n3) * (2.0 * n2 - 2.0 * n2 * n2 * n2));
		tet.setElement(1, 2, tet.getElement(2, 1));
		tet.setElement(3, 1, (h.getElement(0, 0) / 4.0) * (n2 - 2.0 * n1 * n1 * n2) * (-2.0 * n2 * n2 * n1)
				+ (h.getElement(1, 1) / 4.0) * (n1 - 2.0 * n2 * n2 * n1) * (2.0 * n2 - 2.0 * n2 * n2 * n2)
				+ (h.getElement(2, 2) / 4.0) * (-2.0 * n1 * n2 * n3) * (-2.0 * n2 * n2 * n3)
				+ (h.getElement(0, 1) / 4.0) * (n2 - 2.0 * n1 * n1 * n2) * (2.0 * n2 - 2.0 * n2 * n2 * n2)
				+ (h.getElement(0, 1) / 4.0) * (n1 - 2.0 * n2 * n2 * n1) * (-2.0 * n2 * n2 * n1)
				+ (h.getElement(0, 2) / 4.0) * (n2 - 2.0 * n1 * n1 * n2) * (-2.0 * n2 * n2 * n3)
				+ (h.getElement(0, 2) / 4.0) * (-2.0 * n1 * n2 * n3) * (-2.0 * n2 * n2 * n1)
				+ (h.getElement(1, 2) / 4.0) * (n1 - 2.0 * n2 * n2 * n1) * (-2.0 * n2 * n2 * n3)
				+ (h.getElement(1, 2) / 4.0) * (-2.0 * n1 * n2 * n3) * (2.0 * n2 - 2.0 * n2 * n2 * n2));
		tet.setElement(1, 3, tet.getElement(3, 1));
		tet.setElement(4, 1, (h.getElement(0, 0) / 4.0) * (n3 - 2.0 * n1 * n1 * n3) * (-2.0 * n2 * n2 * n1)
				+ (h.getElement(1, 1) / 4.0) * (-2.0 * n1 * n2 * n3) * (2.0 * n2 - 2.0 * n2 * n2 * n2)
				+ (h.getElement(2, 2) / 4.0) * (n1 - 2.0 * n3 * n3 * n1) * (-2.0 * n2 * n2 * n3)
				+ (h.getElement(0, 1) / 4.0) * (n3 - 2.0 * n1 * n1 * n3) * (2.0 * n2 - 2.0 * n2 * n2 * n2)
				+ (h.getElement(0, 1) / 4.0) * (-2.0 * n1 * n2 * n3) * (-2.0 * n2 * n2 * n1)
				+ (h.getElement(0, 2) / 4.0) * (n3 - 2.0 * n1 * n1 * n3) * (-2.0 * n2 * n2 * n3)
				+ (h.getElement(0, 2) / 4.0) * (n1 - 2.0 * n3 * n3 * n1) * (-2.0 * n2 * n2 * n1)
				+ (h.getElement(1, 2) / 4.0) * (-2.0 * n1 * n2 * n3) * (-2.0 * n2 * n2 * n3)
				+ (h.getElement(1, 2) / 4.0) * (n1 - 2.0 * n3 * n3 * n1) * (2.0 * n2 - 2.0 * n2 * n2 * n2));
		tet.setElement(1, 4, tet.getElement(4, 1));
		tet.setElement(5, 1, (h.getElement(0, 0) / 4.0) * (-2.0 * n1 * n2 * n3) * (-2.0 * n2 * n2 * n1)
				+ (h.getElement(1, 1) / 4.0) * (n3 - 2.0 * n2 * n2 * n3) * (2.0 * n2 - 2.0 * n2 * n2 * n2)
				+ (h.getElement(2, 2) / 4.0) * (n2 - 2.0 * n3 * n3 * n2) * (-2.0 * n2 * n2 * n3)
				+ (h.getElement(0, 1) / 4.0) * (-2.0 * n1 * n2 * n3) * (2.0 * n2 - 2.0 * n2 * n2 * n2)
				+ (h.getElement(0, 1) / 4.0) * (n3 - 2.0 * n2 * n2 * n3) * (-2.0 * n2 * n2 * n1)
				+ (h.getElement(0, 2) / 4.0) * (-2.0 * n1 * n2 * n3) * (-2.0 * n2 * n2 * n3)
				+ (h.getElement(0, 2) / 4.0) * (n2 - 2.0 * n3 * n3 * n2) * (-2.0 * n2 * n2 * n1)
				+ (h.getElement(1, 2) / 4.0) * (n3 - 2.0 * n2 * n2 * n3) * (-2.0 * n2 * n2 * n3)
				+ (h.getElement(1, 2) / 4.0) * (n2 - 2.0 * n3 * n3 * n2) * (2.0 * n2 - 2.0 * n2 * n2 * n2));
		tet.setElement(1, 5, tet.getElement(5, 1));
		tet.setElement(2, 3, (h.getElement(0, 0) / 4.0) * (n2 - 2.0 * n1 * n1 * n2) * (-2.0 * n3 * n3 * n1)
				+ (h.getElement(1, 1) / 4.0) * (n1 - 2.0 * n2 * n2 * n1) * (-2.0 * n3 * n3 * n2)
				+ (h.getElement(2, 2) / 4.0) * (-2.0 * n1 * n2 * n3) * (2.0 * n3 - 2.0 * n3 * n3 * n3)
				+ (h.getElement(0, 1) / 4.0) * (n2 - 2.0 * n1 * n1 * n2) * (-2.0 * n3 * n3 * n2)
				+ (h.getElement(0, 1) / 4.0) * (n1 - 2.0 * n2 * n2 * n1) * (-2.0 * n3 * n3 * n1)
				+ (h.getElement(0, 2) / 4.0) * (n2 - 2.0 * n1 * n1 * n2) * (2.0 * n3 - 2.0 * n3 * n3 * n3)
				+ (h.getElement(0, 2) / 4.0) * (-2.0 * n1 * n2 * n3) * (-2.0 * n3 * n3 * n1)
				+ (h.getElement(1, 2) / 4.0) * (n1 - 2.0 * n2 * n2 * n1) * (2.0 * n3 - 2.0 * n3 * n3 * n3)
				+ (h.getElement(1, 2) / 4.0) * (-2.0 * n1 * n2 * n3) * (-2.0 * n3 * n3 * n2));
		tet.setElement(3, 2, tet.getElement(2, 3));
		tet.setElement(2, 4, (h.getElement(0, 0) / 4.0) * (n3 - 2.0 * n1 * n1 * n3) * (-2.0 * n3 * n3 * n1)
				+ (h.getElement(1, 1) / 4.0) * (-2.0 * n1 * n2 * n3) * (-2.0 * n3 * n3 * n2)
				+ (h.getElement(2, 2) / 4.0) * (n1 - 2.0 * n3 * n3 * n1) * (2.0 * n3 - 2.0 * n3 * n3 * n3)
				+ (h.getElement(0, 1) / 4.0) * (n3 - 2.0 * n1 * n1 * n3) * (-2.0 * n3 * n3 * n2)
				+ (h.getElement(0, 1) / 4.0) * (-2.0 * n1 * n2 * n3) * (-2.0 * n3 * n3 * n1)
				+ (h.getElement(0, 2) / 4.0) * (n3 - 2.0 * n1 * n1 * n3) * (2.0 * n3 - 2.0 * n3 * n3 * n3)
				+ (h.getElement(0, 2) / 4.0) * (n1 - 2.0 * n3 * n3 * n1) * (-2.0 * n3 * n3 * n1)
				+ (h.getElement(1, 2) / 4.0) * (-2.0 * n1 * n2 * n3) * (2.0 * n3 - 2.0 * n3 * n3 * n3)
				+ (h.getElement(1, 2) / 4.0) * (n1 - 2.0 * n3 * n3 * n1) * (-2.0 * n3 * n3 * n2));
		tet.setElement(4, 2, tet.getElement(2, 4));
		tet.setElement(2, 5, (h.getElement(0, 0) / 4.0) * (n3 - 2.0 * n1 * n1 * n3) * (-2.0 * n3 * n3 * n1)
				+ (h.getElement(1, 1) / 4.0) * (-2.0 * n1 * n2 * n3) * (-2.0 * n3 * n3 * n2)
				+ (h.getElement(2, 2) / 4.0) * (n1 - 2.0 * n3 * n3 * n1) * (2.0 * n3 - 2.0 * n3 * n3 * n3)
				+ (h.getElement(0, 1) / 4.0) * (n3 - 2.0 * n1 * n1 * n3) * (-2.0 * n3 * n3 * n2)
				+ (h.getElement(0, 1) / 4.0) * (-2.0 * n1 * n2 * n3) * (-2.0 * n3 * n3 * n1)
				+ (h.getElement(0, 2) / 4.0) * (n3 - 2.0 * n1 * n1 * n3) * (2.0 * n3 - 2.0 * n3 * n3 * n3)
				+ (h.getElement(0, 2) / 4.0) * (n1 - 2.0 * n3 * n3 * n1) * (-2.0 * n3 * n3 * n1)
				+ (h.getElement(1, 2) / 4.0) * (-2.0 * n1 * n2 * n3) * (2.0 * n3 - 2.0 * n3 * n3 * n3)
				+ (h.getElement(1, 2) / 4.0) * (n1 - 2.0 * n3 * n3 * n1) * (-2.0 * n3 * n3 * n2));
		tet.setElement(5, 2, tet.getElement(2, 5));

		tet.setElement(3, 4, (h.getElement(0, 0) / 4.0) * (n3 - 2.0 * n1 * n1 * n3) * (n2 - 2.0 * n1 * n1 * n2)
				+ (h.getElement(1, 1) / 4.0) * (-2.0 * n1 * n2 * n3) * (n1 - 2.0 * n2 * n2 * n1)
				+ (h.getElement(2, 2) / 4.0) * (n1 - 2.0 * n3 * n3 * n1) * (-2.0 * n1 * n2 * n3)
				+ (h.getElement(0, 1) / 4.0) * (n3 - 2.0 * n1 * n1 * n3) * (n1 - 2.0 * n2 * n2 * n1)
				+ (h.getElement(0, 1) / 4.0) * (-2.0 * n1 * n2 * n3) * (n2 - 2.0 * n1 * n1 * n2)
				+ (h.getElement(0, 2) / 4.0) * (n3 - 2.0 * n1 * n1 * n3) * (-2.0 * n1 * n2 * n3)
				+ (h.getElement(0, 2) / 4.0) * (n1 - 2.0 * n3 * n3 * n1) * (n2 - 2.0 * n1 * n1 * n2)
				+ (h.getElement(1, 2) / 4.0) * (-2.0 * n1 * n2 * n3) * (-2.0 * n1 * n2 * n3)
				+ (h.getElement(1, 2) / 4.0) * (n1 - 2.0 * n3 * n3 * n1) * (n1 - 2.0 * n2 * n2 * n1));
		tet.setElement(4, 3, tet.getElement(3, 4));
		tet.setElement(3, 5, (h.getElement(0, 0) / 4.0) * (-2.0 * n1 * n2 * n3) * (n2 - 2.0 * n1 * n1 * n2)
				+ (h.getElement(1, 1) / 4.0) * (n3 - 2.0 * n2 * n2 * n3) * (n1 - 2.0 * n2 * n2 * n1)
				+ (h.getElement(2, 2) / 4.0) * (n2 - 2.0 * n3 * n3 * n2) * (-2.0 * n1 * n2 * n3)
				+ (h.getElement(0, 1) / 4.0) * (-2.0 * n1 * n2 * n3) * (n1 - 2.0 * n2 * n2 * n1)
				+ (h.getElement(0, 1) / 4.0) * (n3 - 2.0 * n2 * n2 * n3) * (n2 - 2.0 * n1 * n1 * n2)
				+ (h.getElement(0, 2) / 4.0) * (-2.0 * n1 * n2 * n3) * (-2.0 * n1 * n2 * n3)
				+ (h.getElement(0, 2) / 4.0) * (n2 - 2.0 * n3 * n3 * n2) * (n2 - 2.0 * n1 * n1 * n2)
				+ (h.getElement(1, 2) / 4.0) * (n3 - 2.0 * n2 * n2 * n3) * (-2.0 * n1 * n2 * n3)
				+ (h.getElement(1, 2) / 4.0) * (n2 - 2.0 * n3 * n3 * n2) * (n1 - 2.0 * n2 * n2 * n1));
		tet.setElement(5, 3, tet.getElement(3, 5));
		tet.setElement(4, 5, (h.getElement(0, 0) / 4.0) * (n3 - 2.0 * n1 * n1 * n3) * (-2.0 * n1 * n2 * n3)
				+ (h.getElement(1, 1) / 4.0) * (-2.0 * n1 * n2 * n3) * (n3 - 2.0 * n2 * n2 *  n3)
				+ (h.getElement(2, 2) / 4.0) * (n1 - 2.0 * n3 * n3 * n1) * (n2 - 2.0 * n3 * n3 * n2)
				+ (h.getElement(0, 1) / 4.0) * (n3 - 2.0 * n1 * n1 * n3) * (n3 - 2.0 * n2 * n2 * n3)
				+ (h.getElement(0, 1) / 4.0) * (-2.0 * n1 * n2 * n3) * (-2.0 * n1 * n2 * n3)
				+ (h.getElement(0, 2) / 4.0) * (n3 - 2.0 * n1 * n1 * n3) * (n2 - 2.0 * n3 * n3 * n2)
				+ (h.getElement(0, 2) / 4.0) * (n1 - 2.0 * n3 * n3 * n1) * (-2.0 * n1 * n2 * n3)
				+ (h.getElement(1, 2) / 4.0) * (-2.0 * n1 * n2 * n3) * (n2 - 2.0 * n3 * n3 * n2)
				+ (h.getElement(1, 2) / 4.0) * (n1 - 2.0 * n3 * n3 * n1) * (n3 - 2.0 * n2 * n2 * n3));
		tet.setElement(5, 4, tet.getElement(4, 5));
		return tet;
	}
	
	/** {@inheritDoc} */
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {

	}
	
	/** {@inheritDoc} */
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, ContinuousPointModel am, Material mat) {
		try {
			this.check(am);
			this.check(mat);
		} catch (ContinuousPointModelNotValid e) {
			e.printStackTrace();
		} catch (MaterialNotValid e) {
			e.printStackTrace();
		}
		previous.put(MicroplaneConstModel.VOLUMETRIC_DAMAGE, new Double(0.0));
		previous.put(MicroplaneConstModel.DEVIATORIC_DAMAGE, new Double(0.0));
		previous.put(MicroplaneConstModel.SHEAR_DAMAGE, new Double(0.0));
		previous.put(MicroplaneConstModel.VOL_DAMAGE_MULTIPLIER, new Double(0.0));
		previous.put(MicroplaneConstModel.DEV_DAMAGE_MULTIPLIER, new Double(0.0));
		previous.put(MicroplaneConstModel.SHEAR_DAMAGE_MULTIPLIER, new Double(0.0));
		cv.put(MicroplaneConstModel.STRAINS, new IVector(5));
		cv.put(MicroplaneConstModel.STRESS, new IVector(5));
		cv.put(MicroplaneConstModel.NORMAL, new IVector(3));
		cv.put(MicroplaneConstModel.VOLUMETRIC_DAMAGE, new Double(0.0));
		cv.put(MicroplaneConstModel.DEVIATORIC_DAMAGE, new Double(0.0));
		cv.put(MicroplaneConstModel.SHEAR_DAMAGE, new Double(0.0));
		cv.put(MicroplaneConstModel.VOL_DAMAGE_MULTIPLIER, new Double(0.0));
		cv.put(MicroplaneConstModel.DEV_DAMAGE_MULTIPLIER, new Double(0.0));
		cv.put(MicroplaneConstModel.SHEAR_DAMAGE_MULTIPLIER, new Double(0.0));
	}
	
	/** {@inheritDoc} */
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(MicroplaneConstModel.VOLUMETRIC_DAMAGE, cv.get(MicroplaneConstModel.VOLUMETRIC_DAMAGE));
		previous.put(MicroplaneConstModel.DEVIATORIC_DAMAGE, cv.get(MicroplaneConstModel.DEVIATORIC_DAMAGE));
		previous.put(MicroplaneConstModel.SHEAR_DAMAGE, cv.get(MicroplaneConstModel.SHEAR_DAMAGE));
		previous.put(MicroplaneConstModel.VOL_DAMAGE_MULTIPLIER, cv.get(MicroplaneConstModel.VOL_DAMAGE_MULTIPLIER));
		previous.put(MicroplaneConstModel.DEV_DAMAGE_MULTIPLIER, cv.get(MicroplaneConstModel.DEV_DAMAGE_MULTIPLIER));
		previous.put(MicroplaneConstModel.SHEAR_DAMAGE_MULTIPLIER, cv.get(MicroplaneConstModel.SHEAR_DAMAGE_MULTIPLIER));
	}  

	/** {@inheritDoc} */
	public int getNumberOfVariables() {
		return 10;
	}

	/** {@inheritDoc} */
	public int getNumberOfPreviousVariables() {
		return 6;
	}


	/** 
	 * Returns the volumetric damage loading function value.
	 * @param var var
	 * @param ev ev
	 * @param mat mat 
	 * @param dv dv
	 * @return The volumetric damage loading function value.
	 */
	public double volLoadFunction(double var, double ev, Material mat, double dv) {
		double fv = ((MicroplaneDamageMaterial) mat).volDamage(var, ev) - dv;
		return fv;
	}

	/** 
	 * Returns the deviatoric damage loading function value. 
	 * @param var var
	 * @param ed ed
	 * @param mat mat
	 * @param dd dd
	 * @return The deviatoric damage loading function value.
	 */
	public double devLoadFunction(double var, double ed, Material mat, double dd) {
		double fd = ((MicroplaneDamageMaterial) mat).devDamage(var, ed) - dd;
		return fd;
	}

	/** 
	 * Returns the shear damage loading function value. 
	 * @param var var
	 * @param mat mat
	 * @param dt dt
	 * @param ev ev
	 * @return The shear damage loading function value.
	 */
	public double shearLoadFunction(double var, Material mat, double dt, double ev) {
		double fs = ((MicroplaneDamageMaterial) mat).tanDamage(var, ev) - dt;
		return fs;
	}
	
	/** Returns the matrix with the components of strain in the microplanes. 
	 * @param cv  The map with the constitutive variables.
	 * @return The matrix with the components of strain in the microplanes.
	 */
	public IMatrix getM(HashMap<Object, Object> cv) {
		IMatrix m = new IMatrix(3, 5);
		m.setZero();
		m.setElement(0, 0, ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(0));
		m.setElement(0, 4, ((IVector) cv.get(MicroplaneConstModelPTV.INC_STRAINS)).getElement(0));
		m.setElement(1, 0, ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(1));
		m.setElement(1, 4, ((IVector) cv.get(MicroplaneConstModelPTV.INC_STRAINS)).getElement(1));
		m.setElement(2, 0, ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(2));
		m.setElement(2, 1, ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(3));
		m.setElement(2, 2, ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(4));
		m.setElement(2, 3, Math.sqrt(((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(2) * ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(2) + ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(3) * ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(3) + ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(4) * ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(4)));
		m.setElement(2, 4, Math.sqrt(((IVector) cv.get(MicroplaneConstModelPTV.INC_STRAINS)).getElement(2) * ((IVector) cv.get(MicroplaneConstModelPTV.INC_STRAINS)).getElement(2) + ((IVector) cv.get(MicroplaneConstModelPTV.INC_STRAINS)).getElement(3) * ((IVector) cv.get(MicroplaneConstModelPTV.INC_STRAINS)).getElement(3) + ((IVector) cv.get(MicroplaneConstModelPTV.INC_STRAINS)).getElement(4) * ((IVector) cv.get(MicroplaneConstModelPTV.INC_STRAINS)).getElement(4)));
		return m;
	}

}
