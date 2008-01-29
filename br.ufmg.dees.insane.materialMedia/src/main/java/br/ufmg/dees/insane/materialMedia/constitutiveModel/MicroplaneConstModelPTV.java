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
import br.ufmg.dees.insane.continuousPointModel.ContinuousPointModel;
import br.ufmg.dees.insane.continuousPointModel.MicroplanePointModelPTV;
import br.ufmg.dees.insane.materialMedia.material.CarolPTV;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.MicroplaneDamageMaterial;
import br.ufmg.dees.insane.materialMedia.material.MicroplaneMaterial;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;

/** A class representing a MicroplaneConstModel.
 * @author Jamile Fuina
 * 18/01/2007
 */
public class MicroplaneConstModelPTV extends MicroplaneConstModel {

	private static final long serialVersionUID = 1L;
	
	/** The increment of strain vector of a microplane.*/
	public static final String INC_STRAINS = "INC_STRAINS";
	
	/** The maximum volumetric strain.*/ 
	public static final String VOLSTRAIN_MAX = "VOLSTRAIN_MAX"; 
	
	/** The minimum volumetric strain.*/ 
	public static final String VOLSTRAIN_MIN = "VOLSTRAIN_MIN";
	
	/** The corresponding volumetric stress to the maximum volumetric strain .*/ 
	public static final String STRESS_VOLSTRAIN_MAX = "STRESS_VOLSTRAIN_MAX";
	
	/** The corresponding volumetric stress to the minimum volumetric strain .*/ 
	public static final String STRESS_VOLSTRAIN_MIN = "STRESS_VOLSTRAIN_MIN";
	
	/** The maximum deviatoric strain.*/ 
	public static final String DEVSTRAIN_MAX = "DEVSTRAIN_MAX"; 
	
	/** The minimum deviatoric strain.*/ 
	public static final String DEVSTRAIN_MIN = "DEVSTRAIN_MIN"; 
	
	/** The corresponding desviatoric stress to the maximum desviatoric strain .*/ 
	public static final String STRESS_DEVSTRAIN_MAX = "STRESS_DEVSTRAIN_MAX";
	
	/** The corresponding desviatoric stress to the minimum desviatoric strain .*/ 
	public static final String STRESS_DEVSTRAIN_MIN = "STRESS_DEVSTRAIN_MIN";
	
	/** The maximum tangential strain.*/ 
	public static final String GAMA_MAX = "GAMA_MAX";
	
	/** The previous strain .*/ 
	public static final String GAMA_PREVIOUS = "GAMA_PREVIOUS"; 
	
	/** The corresponding tangential stress to the previous strain .*/ 
	public static final String TAL_GAMA_PREVIOUS = "TAL_GAMA_PREVIOUS";
	 
	
	/**Constructs this Constitutive Model.*/
	public MicroplaneConstModelPTV() {

	}

	/** {@inheritDoc} */
	public String getLabel() {
		return "MicroplaneConstModelPTV";
	}
	

	/** {@inheritDoc} */
	public void check(ContinuousPointModel am) throws ContinuousPointModelNotValid {
		if (!(am instanceof MicroplanePointModelPTV)) {
			throw new ContinuousPointModelNotValid(this.getLabel() + " and " + am.getLabel());
		}
	}

	/** {@inheritDoc} */
	public void check(Material mat) throws MaterialNotValid {
		if (!(mat instanceof CarolPTV)) {
			throw new MaterialNotValid(this.getLabel() + " and " + mat.getClass());
		}
	}

	/** {@inheritDoc} */
	public IVector mountDualInternalVariableVector(IVector et, ContinuousPointModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		this.check(am, mat);
		IVector stressMicroplane = new IVector(5);
		IVector aux = new IVector(4);
		IMatrix m = this.getM(cv);
		stressMicroplane.setElement(0, this.checkVolLoading(mat, am, cv).getElement(0));
		stressMicroplane.setElement(1, this.checkDevLoading(mat, am, cv).getElement(0));
		aux = this.checkTanLoading(mat, am, cv);
		stressMicroplane.setElement(2, aux.getElement(0) * m.getElement(2, 0));
		stressMicroplane.setElement(3, aux.getElement(1) * m.getElement(2, 1));
		stressMicroplane.setElement(4, aux.getElement(2) * m.getElement(2, 2));
		cv.put(MicroplaneConstModelPTV.STRESS, stressMicroplane);
		return stressMicroplane;
	}

	/** {@inheritDoc} */
	public IMatrix mountCt(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		this.check(am, mat);
		IMatrix ct = new IMatrix(6, 6);
		ct.setZero();
		IMatrix aux1 = new IMatrix(6, 6);
		aux1.setZero();
		IMatrix m = this.getM(cv);
		double devGrad = this.checkVolLoading(mat, am, cv).getElement(1);
		aux1.scale(devGrad, this.mulND(cv));
		double tanGrad = this.checkTanLoading(mat, am, cv).getElement(3);
		IMatrix h = this.getH(tanGrad, m.getElement(2, 3), mat, cv);
		IMatrix aux2 = this.mulTEtT(h, cv);
		ct.add(aux1, aux2);
		return ct;
	}

	/** {@inheritDoc} */
	public IMatrix mountCs(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		this.check(am, mat);
		IMatrix cs = new IMatrix(6, 6);
		cs.setZero();
		IMatrix aux1 = new IMatrix(6, 6);
		aux1.setZero();
		IMatrix m = this.getM(cv);
		double devGrad = this.checkVolLoading(mat, am, cv).getElement(1);
		aux1.scale(devGrad, this.mulND(cv));
		double tanGrad = this.checkTanLoading(mat, am, cv).getElement(3);
		IMatrix h = this.getH(tanGrad, m.getElement(2, 3), mat, cv);
		IMatrix aux2 = this.mulTEtT(h, cv);
		cs.add(aux1, aux2);
		return cs;
	}

	/** {@inheritDoc} */
	public IMatrix mountC(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		this.check(am, mat);
		IMatrix c = new IMatrix(6, 6);
		c.setZero();
		IMatrix aux1 = new IMatrix(6, 6);
		aux1.setZero();
		IMatrix m = this.getM(cv);
		double devGrad = this.checkVolLoading(mat, am, cv).getElement(1);
		aux1.scale(devGrad, this.mulND(cv));
		double tanGrad = this.checkTanLoading(mat, am, cv).getElement(3);
		IMatrix h = this.getH(tanGrad, m.getElement(2, 3), mat, cv);
		IMatrix aux2 = this.mulTEtT(h, cv);
		c.add(aux1, aux2);
		return c;
	}
	
	/** {@inheritDoc} */
	public IMatrix mountC(AnalysisModel am, Material mat, HashMap<Object, Object> hm) throws Exception {
		this.check(am, mat);
		return (am.getDualInternalVariablesOperator(mat.getPs()));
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
		previous.put(MicroplaneConstModelPTV.STRAINS, new IVector(5));
		previous.put(MicroplaneConstModelPTV.VOLSTRAIN_MAX, new Double(0.0));
		previous.put(MicroplaneConstModelPTV.VOLSTRAIN_MIN, new Double(0.0));
		previous.put(MicroplaneConstModelPTV.STRESS_VOLSTRAIN_MAX, new Double(0.0));
		previous.put(MicroplaneConstModelPTV.STRESS_VOLSTRAIN_MIN, new Double(0.0));
		previous.put(MicroplaneConstModelPTV.DEVSTRAIN_MAX, new Double(0.0));
		previous.put(MicroplaneConstModelPTV.DEVSTRAIN_MIN, new Double(0.0));
		previous.put(MicroplaneConstModelPTV.STRESS_DEVSTRAIN_MAX, new Double(0.0));
		previous.put(MicroplaneConstModelPTV.STRESS_DEVSTRAIN_MIN, new Double(0.0));
		previous.put(MicroplaneConstModelPTV.GAMA_MAX, new Double(0.0));
		previous.put(MicroplaneConstModelPTV.GAMA_PREVIOUS, new Double(0.0));
		previous.put(MicroplaneConstModelPTV.TAL_GAMA_PREVIOUS, new Double(0.0));
		cv.put(MicroplaneConstModelPTV.VOLSTRAIN_MAX, new Double(0.0));
		cv.put(MicroplaneConstModelPTV.VOLSTRAIN_MIN, new Double(0.0));
		cv.put(MicroplaneConstModelPTV.STRESS_VOLSTRAIN_MAX, new Double(0.0));
		cv.put(MicroplaneConstModelPTV.STRESS_VOLSTRAIN_MIN, new Double(0.0));
		cv.put(MicroplaneConstModelPTV.DEVSTRAIN_MAX, new Double(0.0));
		cv.put(MicroplaneConstModelPTV.DEVSTRAIN_MIN, new Double(0.0));
		cv.put(MicroplaneConstModelPTV.STRESS_DEVSTRAIN_MAX, new Double(0.0));
		cv.put(MicroplaneConstModelPTV.STRESS_DEVSTRAIN_MIN, new Double(0.0));
		cv.put(MicroplaneConstModelPTV.INC_STRAINS, new IVector(5));
		cv.put(MicroplaneConstModelPTV.STRAINS, new IVector(5));
		cv.put(MicroplaneConstModelPTV.STRESS, new IVector(5));
		cv.put(MicroplaneConstModelPTV.NORMAL, new IVector(3));
		cv.put(MicroplaneConstModelPTV.GAMA_MAX, new Double(0.0));
		cv.put(MicroplaneConstModelPTV.GAMA_PREVIOUS, new Double(0.0));
		cv.put(MicroplaneConstModelPTV.TAL_GAMA_PREVIOUS, new Double(0.0));
	}

	/** {@inheritDoc} */
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(MicroplaneConstModelPTV.STRAINS, cv.get(MicroplaneConstModelPTV.STRAINS));
		previous.put(MicroplaneConstModelPTV.STRESS_VOLSTRAIN_MAX, cv.get(MicroplaneConstModelPTV.STRESS_VOLSTRAIN_MAX));
		previous.put(MicroplaneConstModelPTV.STRESS_VOLSTRAIN_MIN, cv.get(MicroplaneConstModelPTV.STRESS_VOLSTRAIN_MIN));
		previous.put(MicroplaneConstModelPTV.VOLSTRAIN_MAX, cv.get(MicroplaneConstModelPTV.VOLSTRAIN_MAX));
		previous.put(MicroplaneConstModelPTV.VOLSTRAIN_MIN, cv.get(MicroplaneConstModelPTV.VOLSTRAIN_MIN));
		previous.put(MicroplaneConstModelPTV.STRESS_DEVSTRAIN_MAX, cv.get(MicroplaneConstModelPTV.STRESS_DEVSTRAIN_MAX));
		previous.put(MicroplaneConstModelPTV.STRESS_DEVSTRAIN_MIN, cv.get(MicroplaneConstModelPTV.STRESS_DEVSTRAIN_MIN));
		previous.put(MicroplaneConstModelPTV.DEVSTRAIN_MAX, cv.get(MicroplaneConstModelPTV.DEVSTRAIN_MAX));
		previous.put(MicroplaneConstModelPTV.DEVSTRAIN_MIN, cv.get(MicroplaneConstModelPTV.DEVSTRAIN_MIN));
		previous.put(MicroplaneConstModelPTV.GAMA_MAX, cv.get(MicroplaneConstModelPTV.GAMA_MAX));
		previous.put(MicroplaneConstModelPTV.GAMA_PREVIOUS, cv.get(MicroplaneConstModelPTV.GAMA_PREVIOUS));
		previous.put(MicroplaneConstModelPTV.TAL_GAMA_PREVIOUS, cv.get(MicroplaneConstModelPTV.TAL_GAMA_PREVIOUS));
	}

	/** {@inheritDoc} */
	public int getNumberOfVariables() {
		return 15;
	}

	/** {@inheritDoc} */
	public int getNumberOfPreviousVariables() {
		return 12;
	}

	/** Returns the result of multiplying the normal projection vector with the deviatoric projection vector.
	 * @param cv  The map with the constitutive variables
	 * @return The result of multiplying the normal projection vector with the deviatoric projection vector.
	 */
	public IMatrix mulND(HashMap<Object, Object> cv) {
		IMatrix nd = new IMatrix(6, 6);
		nd.setZero();
		double n1 = ((IVector) cv.get(MicroplaneConstModelPTV.NORMAL)).getElement(0);
		double n2 = ((IVector) cv.get(MicroplaneConstModelPTV.NORMAL)).getElement(1);
		double n3 = ((IVector) cv.get(MicroplaneConstModelPTV.NORMAL)).getElement(2);
		nd.setElement(0, 0, n1 * n1 * (n1 * n1 - 1.0 / 3.0));
		nd.setElement(1, 1, n2 * n2 * (n2 * n2 - 1.0 / 3.0)); 
		nd.setElement(2, 2, n3 * n3 * (n3 * n3 - 1.0 / 3.0));
		nd.setElement(3, 3, n1 * n1 * n2 * n2);
		nd.setElement(4, 4, n1 * n1 * n3 * n3);
		nd.setElement(5, 5, n2 * n2 * n3 * n3);
		nd.setElement(1, 0, n2 * n2 * (n1 * n1 - 1.0 / 3.0));
		nd.setElement(0, 1, n1 * n1 * (n2 * n2 - 1.0 / 3.0));
		nd.setElement(2, 0, n3 * n3 * (n1 * n1 - 1.0 / 3.0));
		nd.setElement(0, 2, n1 * n1 * (n3 * n3 - 1.0 / 3.0));
		nd.setElement(3, 0, n1 * n2 * (n1 * n1 - 1.0 / 3.0));
		nd.setElement(0, 3, n1 * n1 * (n1 * n2));
		nd.setElement(4, 0, n1 * n3 * (n1 * n1 - 1.0 / 3.0));
		nd.setElement(0, 4, n1 * n1 * n1 * n3);
		nd.setElement(5, 0, n2 * n3 * (n1 * n1 - 1.0 / 3.0));
		nd.setElement(0, 5, n1 * n1 * n2 * n3);
		nd.setElement(2, 1, n3 * n3 * (n2 * n2 - 1.0 / 3.0));
		nd.setElement(1, 2, n2 * n2 * (n3 * n3 - 1.0 / 3.0));
		nd.setElement(3, 1, n1 * n2 * (n2 * n2 - 1.0 / 3.0));
		nd.setElement(1, 3, n2 * n2 * (n1 * n2));
		nd.setElement(4, 1, n3 * n1 * (n2 * n2 - 1.0 / 3.0));
		nd.setElement(1, 4, n2 * n2 * n1 * n3);
		nd.setElement(5, 1, n2 * n3 * (n2 * n2 - 1.0 / 3.0));
		nd.setElement(1, 5, n2 * n2 * n2 * n3);
		nd.setElement(2, 3, n3 * n3 * (n1 * n2));
		nd.setElement(3, 2, n1 * n2 * (n3 * n3 - 1.0 / 3.0));
		nd.setElement(2, 4, n3 * n3 * n1 * n3);
		nd.setElement(4, 2, n1 * n3 * (n3 * n3 - 1.0 / 3.0));
		nd.setElement(2, 5, n3 * n3 * n2 * n3);
		nd.setElement(5, 2, n2 * n3 * (n3 * n3 - 1.0 / 3.0));
		nd.setElement(3, 4, n1 * n2 * n1 * n3);
		nd.setElement(4, 3, n1 * n3 * n1 * n2);
		nd.setElement(3, 5, n1 * n2 * n2 * n3);
		nd.setElement(5, 3, n2 * n3 * n1 * n2);
		nd.setElement(4, 5, n1 * n3 * n2 * n3);
		nd.setElement(5, 4, n2 * n3 * n1 * n3);
		return nd;
	}
	
	/** Returns The matrix that relates the increments of tangential stress and strain.
	 * @param tanGrad The partial derivative of the tangential loading function w.r.t. their history parameters.
	 * @param gama  The module of the vector of tangential strain
	 * @param mat  The material
	 * @param cv  The map with the constitutive variables
	 * @return The result of multiplying the normal projection vector with the deviatoric projection vector.
	 */
	public IMatrix getH(double tanGrad, double gama, Material mat, HashMap<Object, Object> cv) {
		double tal = (Double) cv.get(MicroplaneConstModelPTV.TAL_GAMA_PREVIOUS);
		IMatrix h = new IMatrix(3, 3);
		h.setZero();
		if (gama == 0.0) {
			return h;
		} else {
			double aux1 = tanGrad - (tal / gama);
		h.setElement(0, 0, (tal / gama) + (aux1 * (((IVector) cv.get(MicroplaneConstModelPTV.STRAINS)).getElement(2) * ((IVector) cv.get(MicroplaneConstModelPTV.STRAINS)).getElement(2)) / (gama * gama)));
		h.setElement(1, 1, (tal / gama) + (aux1 * (((IVector) cv.get(MicroplaneConstModelPTV.STRAINS)).getElement(3) * ((IVector) cv.get(MicroplaneConstModelPTV.STRAINS)).getElement(3)) / (gama * gama))); 
		h.setElement(2, 2, (tal / gama) + (aux1 * (((IVector) cv.get(MicroplaneConstModelPTV.STRAINS)).getElement(4) * ((IVector) cv.get(MicroplaneConstModelPTV.STRAINS)).getElement(4)) / (gama * gama)));
		h.setElement(1, 0, (aux1 * (((IVector) cv.get(MicroplaneConstModelPTV.STRAINS)).getElement(3) * ((IVector) cv.get(MicroplaneConstModelPTV.STRAINS)).getElement(2)) / (gama * gama)));
		h.setElement(0, 1, h.getElement(1, 0));
		h.setElement(2, 0, (aux1 * (((IVector) cv.get(MicroplaneConstModelPTV.STRAINS)).getElement(4) * ((IVector) cv.get(MicroplaneConstModelPTV.STRAINS)).getElement(2)) / (gama * gama)));
		h.setElement(0, 2, h.getElement(2, 0));
		h.setElement(2, 1, (aux1 * (((IVector) cv.get(MicroplaneConstModelPTV.STRAINS)).getElement(4) * ((IVector) cv.get(MicroplaneConstModelPTV.STRAINS)).getElement(3)) / (gama * gama)));
		h.setElement(1, 2, h.getElement(2, 1));
		}
		return h;
	}
	
	/** 
	 * Returns the vector that contains the volumetric stress and the constitutive module tangent volumetric.
	 * @param mat  The material.
	 * @param am The analysis model.
	 * @param cv  The map with the constitutive variables
	 * @return The vector that contains the volumetric stress and the constitutive module tangent volumetric.
	 */
	public IVector checkVolLoading(Material mat, ContinuousPointModel am, HashMap<Object, Object> cv) {
		IVector volumetric = new IVector(2);
		double volStress = 0.0;
		double evTan = 0.0;
		double tol = 700;
		IMatrix m = this.getM(cv);
		if ((m.getElement(0, 0) * m.getElement(0, 4) >= 0.0) && ((m.getElement(0, 0) - (Double) cv.get(MicroplaneConstModelPTV.VOLSTRAIN_MAX)) * (m.getElement(0, 0) - (Double) cv.get(MicroplaneConstModelPTV.VOLSTRAIN_MIN)) >= 0.0)) {
			volStress = am.getDualInternalVariableOperator(mat.getPs(m)).getElement(0, 0) * m.getElement(0, 0);
			evTan = ((MicroplaneDamageMaterial) mat).getEvo() * ((MicroplaneDamageMaterial) mat).volDamageGrad(0.0, m.getElement(0, 0));
		} else {
			// tension
			if (m.getElement(0, 0) >= 0.0) {
				double evsec = (Double) cv.get(MicroplaneConstModelPTV.STRESS_VOLSTRAIN_MAX) / (Double) cv.get(MicroplaneConstModelPTV.VOLSTRAIN_MAX);
				volStress = evsec * m.getElement(0, 0);
				evTan = evsec;
			}
			// compression
			if (m.getElement(0, 0) < 0.0) {
				volStress = (Double) cv.get(MicroplaneConstModelPTV.STRESS_VOLSTRAIN_MIN) -  ((MicroplaneDamageMaterial) mat).getEvo() * ((Double) cv.get(MicroplaneConstModelPTV.VOLSTRAIN_MIN) - m.getElement(0, 0));
				evTan = ((MicroplaneDamageMaterial) mat).getEvo();
				double h = (Double) cv.get(MicroplaneConstModelPTV.VOLSTRAIN_MIN) - ((Double) cv.get(MicroplaneConstModelPTV.STRESS_VOLSTRAIN_MIN) / ((MicroplaneDamageMaterial) mat).getEvo());
				if (volStress > 0.0) {
					double c = Math.pow(Math.abs(m.getElement(0, 0) - h) / ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.A1), ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.P1));
					if (c > tol) {
						c = tol;
					}
					volStress = ((MicroplaneDamageMaterial) mat).getEvo() * (m.getElement(0, 0) - h) * Math.exp(-c);
					evTan = ((MicroplaneDamageMaterial) mat).getEvo() * Math.exp(-c) - ((MicroplaneDamageMaterial) mat).getEvo() * ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.P1) * c * Math.exp(-c);
				}
			}
		}
		if (m.getElement(0, 0) > (Double) cv.get(MicroplaneConstModelPTV.VOLSTRAIN_MAX)) {
			cv.put(MicroplaneConstModelPTV.VOLSTRAIN_MAX, m.getElement(0, 0));
			cv.put(MicroplaneConstModelPTV.STRESS_VOLSTRAIN_MAX, volStress);
		}
		if (m.getElement(0, 0) < (Double) cv.get(MicroplaneConstModelPTV.VOLSTRAIN_MIN)) {
			cv.put(MicroplaneConstModelPTV.VOLSTRAIN_MIN, m.getElement(0, 0));
			cv.put(MicroplaneConstModelPTV.STRESS_VOLSTRAIN_MIN, volStress);
		}
		volumetric.setElement(0, volStress);
		volumetric.setElement(1, evTan);
		return volumetric;
	}
	
	/** 
	 * Returns the vector that contains the deviatoric stress and the constitutive module tangent deviatoric.
	 * @param mat  The material.
	 * @param am The analysis model.
	 * @param cv  The map with the constitutive variables
	 * @return The vector that contains the deviatoric stress and the constitutive module tangent deviatoric.
	 */
	public IVector checkDevLoading(Material mat, ContinuousPointModel am, HashMap<Object, Object> cv) {
		IVector deviatoric = new IVector(2);
		double devStress = 0.0;
		double edTan = 0.0;
		double tol = 700;
		IMatrix m = this.getM(cv);
		if ((m.getElement(1, 0) * m.getElement(1, 4) >= 0.0) && ((m.getElement(1, 0) - (Double) cv.get(MicroplaneConstModelPTV.DEVSTRAIN_MAX)) * (m.getElement(1, 0) - (Double) cv.get(MicroplaneConstModelPTV.DEVSTRAIN_MIN)) >= 0.0)) {
			devStress = am.getDualInternalVariableOperator(((MicroplaneDamageMaterial) mat).getPs(m)).getElement(1, 1) * m.getElement(1, 0);
			edTan = ((MicroplaneDamageMaterial) mat).getEdo() * ((MicroplaneDamageMaterial) mat).devDamageGrad(0.0, m.getElement(1, 0));
		} else {
			// tension
			if (m.getElement(1, 0) >= 0.0) {
				double edsec = (Double) cv.get(MicroplaneConstModelPTV.STRESS_DEVSTRAIN_MAX) / (Double) cv.get(MicroplaneConstModelPTV.DEVSTRAIN_MAX);
				devStress = edsec * m.getElement(1, 0);
				edTan = edsec;
			}
			// compression
			if (m.getElement(1, 0) < 0.0) {
				devStress = (Double) cv.get(MicroplaneConstModelPTV.STRESS_DEVSTRAIN_MIN) -  ((MicroplaneDamageMaterial) mat).getEdo() * ((Double) cv.get(MicroplaneConstModelPTV.DEVSTRAIN_MIN) - m.getElement(1, 0));
				edTan = ((MicroplaneDamageMaterial) mat).getEdo();
				double h = (Double) cv.get(MicroplaneConstModelPTV.DEVSTRAIN_MIN) - ((Double) cv.get(MicroplaneConstModelPTV.STRESS_DEVSTRAIN_MIN) / ((MicroplaneDamageMaterial) mat).getEdo());
				if (devStress > 0.0) {
					double c = Math.pow(Math.abs(m.getElement(1, 0) - h) / ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.A1), ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.P1));
					if (c > tol) {
						c = tol;
					}
					devStress = ((MicroplaneDamageMaterial) mat).getEdo() * (m.getElement(1, 0) - h) * Math.exp(-c);
					edTan = ((MicroplaneDamageMaterial) mat).getEdo() * Math.exp(-c) - ((MicroplaneDamageMaterial) mat).getEdo() * ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.P1) * c * Math.exp(-c);
				}
			}
		}
		if (m.getElement(1, 0) > (Double) cv.get(MicroplaneConstModelPTV.DEVSTRAIN_MAX)) {
			cv.put(MicroplaneConstModelPTV.DEVSTRAIN_MAX, m.getElement(1, 0));
			cv.put(MicroplaneConstModelPTV.STRESS_DEVSTRAIN_MAX, devStress);
		}
		if (m.getElement(1, 0) < (Double) cv.get(MicroplaneConstModelPTV.DEVSTRAIN_MIN)) {
			cv.put(MicroplaneConstModelPTV.DEVSTRAIN_MIN, m.getElement(1, 0));
			cv.put(MicroplaneConstModelPTV.STRESS_DEVSTRAIN_MIN, devStress);
		}
		deviatoric.setElement(0, devStress);
		deviatoric.setElement(1, edTan);
		return deviatoric;
	}
	
	/** 
	 * Returns the vector that contains the tangential stress and the constitutive module tangent tangential.
	 * @param mat  The material.
	 * @param am The analysis model.
	 * @param cv  The map with the constitutive variables
	 * @return The vector that contains the tangential stress and the constitutive module tangent tangential.
	 */
	public IVector checkTanLoading(Material mat, ContinuousPointModel am, HashMap<Object, Object> cv) {
		double tal, x;
		double etTan = 0.0;
		IMatrix m = this.getM(cv);
		x = ((MicroplaneDamageMaterial) mat).getEto().getElement(0, 0) * m.getElement(2, 3) * ((MicroplaneDamageMaterial) mat).tanDamage(m.getElement(2, 3), m.getElement(0, 0));
		IVector constitutive = new IVector(4);
		if ((m.getElement(2, 3) * m.getElement(2, 4) >= 0.0) && ((m.getElement(2, 3) - (Double) cv.get(MicroplaneConstModelPTV.GAMA_MAX)) * m.getElement(2, 3) >= 0.0)) {
			tal = ((MicroplaneDamageMaterial) mat).getEto().getElement(0, 0) * m.getElement(2, 3) * ((MicroplaneDamageMaterial) mat).tanDamage(m.getElement(2, 3), m.getElement(0, 0));
			etTan = ((MicroplaneDamageMaterial) mat).getEto().getElement(0, 0) * ((MicroplaneDamageMaterial) mat).shearDamageGrad(m.getElement(2, 3), m.getElement(0, 0));
			if (m.getElement(2, 3) == 0.0) {
				constitutive.setElement(0, 0.0);
				constitutive.setElement(1, 0.0);
				constitutive.setElement(2, 0.0);
			} else {
				constitutive.setElement(0, tal / m.getElement(2, 3));
				constitutive.setElement(1, tal / m.getElement(2, 3));
				constitutive.setElement(2, tal / m.getElement(2, 3));
			}
		} else {
			tal = (Double) cv.get(MicroplaneConstModelPTV.TAL_GAMA_PREVIOUS) +  ((MicroplaneDamageMaterial) mat).getEto().getElement(0, 0) * (m.getElement(2, 3) - (Double) cv.get(MicroplaneConstModelPTV.GAMA_PREVIOUS));
			etTan = ((MicroplaneDamageMaterial) mat).getEto().getElement(0, 0);
			if (tal < 0.0) {
				tal = 0.0;
				etTan = 0.0;
			}
			if (tal > x) {
				cv.put(MicroplaneConstModelPTV.GAMA_MAX, m.getElement(2, 3));
				tal = x;
			}
			if (m.getElement(2, 3) == 0.0) {
				constitutive.setElement(0, 0.0);
				constitutive.setElement(1, 0.0);
				constitutive.setElement(2, 0.0);
			} else {
				constitutive.setElement(0, tal / m.getElement(2, 3));
				constitutive.setElement(1, tal / m.getElement(2, 3));
				constitutive.setElement(2, tal / m.getElement(2, 3));
			}
		}
		if (m.getElement(2, 3) > (Double) cv.get(MicroplaneConstModelPTV.GAMA_MAX)) {
			cv.put(MicroplaneConstModelPTV.GAMA_MAX, m.getElement(2, 3));
		}
		cv.put(MicroplaneConstModelPTV.GAMA_PREVIOUS, m.getElement(2, 3));
		cv.put(MicroplaneConstModelPTV.TAL_GAMA_PREVIOUS, tal);
		constitutive.setElement(3, etTan);
		return constitutive;
	}

	
	
	
	
	

}
