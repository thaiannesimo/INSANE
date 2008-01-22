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

import br.ufmg.dees.insane.continuousPointModel.ContinuousPointModel;
import br.ufmg.dees.insane.continuousPointModel.MicroplanePointModelPTV;
import br.ufmg.dees.insane.materialMedia.material.CarolPTV;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.MicroplaneDamageMaterial;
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
		IMatrix m = new IMatrix(3, 5);
		m.setZero();
		IVector stressMicroplane = new IVector(5);
		m.setElement(0, 0, ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(0));
		m.setElement(1, 0, ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(1));
		m.setElement(2, 0, ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(2));
		m.setElement(2, 1, ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(3));
		m.setElement(2, 2, ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(4));
		m.setElement(2, 3, Math.sqrt(((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(2) * ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(2) + ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(3) * ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(3) + ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(4) * ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(4)));
		m.setElement(2, 4, Math.sqrt(((IVector) cv.get(MicroplaneConstModelPTV.INC_STRAINS)).getElement(2) * ((IVector) cv.get(MicroplaneConstModelPTV.INC_STRAINS)).getElement(2) + ((IVector) cv.get(MicroplaneConstModelPTV.INC_STRAINS)).getElement(3) * ((IVector) cv.get(MicroplaneConstModelPTV.INC_STRAINS)).getElement(3) + ((IVector) cv.get(MicroplaneConstModelPTV.INC_STRAINS)).getElement(4) * ((IVector) cv.get(MicroplaneConstModelPTV.INC_STRAINS)).getElement(4)));
		((MicroplaneDamageMaterial) mat).checkTanLoading(m, am); 
		stressMicroplane = am.getDualInternalVariableOperator(mat.getPs(m)).mul(((IVector) cv.get(MicroplaneConstModel.STRAINS)));
		cv.put(MicroplaneConstModel.STRESS, stressMicroplane);
		return stressMicroplane;
	}

	/** {@inheritDoc} */
	public IMatrix mountCt(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		this.check(am, mat);
		IMatrix ct = new IMatrix(6, 6);
		ct.setZero();
		IMatrix aux1 = new IMatrix(6, 6);
		aux1.setZero();
		double devGrad = ((MicroplaneDamageMaterial) mat).getEdo() * ((MicroplaneDamageMaterial) mat).devDamageGrad(0.0, ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(1));
		aux1.scale(devGrad, this.mulND(cv));
		double gama = Math.sqrt(((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(2) * ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(2) + ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(3) * ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(3) + ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(4) * ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(4));
		double tal = Math.sqrt(((IVector) cv.get(MicroplaneConstModel.STRESS)).getElement(2) * ((IVector) cv.get(MicroplaneConstModel.STRESS)).getElement(2) + ((IVector) cv.get(MicroplaneConstModel.STRESS)).getElement(3) * ((IVector) cv.get(MicroplaneConstModel.STRESS)).getElement(3) + ((IVector) cv.get(MicroplaneConstModel.STRESS)).getElement(4) * ((IVector) cv.get(MicroplaneConstModel.STRESS)).getElement(4));
		IMatrix h = this.getH(gama, tal, mat, cv);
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
		double devGrad = ((MicroplaneDamageMaterial) mat).getEdo() * ((MicroplaneDamageMaterial) mat).devDamageGrad(0.0, ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(1));
		aux1.scale(devGrad, this.mulND(cv));
		double gama = Math.sqrt(((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(2) * ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(2) + ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(3) * ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(3) + ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(4) * ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(4));
		double tal = Math.sqrt(((IVector) cv.get(MicroplaneConstModel.STRESS)).getElement(2) * ((IVector) cv.get(MicroplaneConstModel.STRESS)).getElement(2) + ((IVector) cv.get(MicroplaneConstModel.STRESS)).getElement(3) * ((IVector) cv.get(MicroplaneConstModel.STRESS)).getElement(3) + ((IVector) cv.get(MicroplaneConstModel.STRESS)).getElement(4) * ((IVector) cv.get(MicroplaneConstModel.STRESS)).getElement(4));
		IMatrix h = this.getH(gama, tal, mat, cv);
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
		double devGrad = ((MicroplaneDamageMaterial) mat).getEdo() * ((MicroplaneDamageMaterial) mat).devDamageGrad(0.0, ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(1));
		aux1.scale(devGrad, this.mulND(cv));
		double gama = Math.sqrt(((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(2) * ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(2) + ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(3) * ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(3) + ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(4) * ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(4));
		double tal = Math.sqrt(((IVector) cv.get(MicroplaneConstModel.STRESS)).getElement(2) * ((IVector) cv.get(MicroplaneConstModel.STRESS)).getElement(2) + ((IVector) cv.get(MicroplaneConstModel.STRESS)).getElement(3) * ((IVector) cv.get(MicroplaneConstModel.STRESS)).getElement(3) + ((IVector) cv.get(MicroplaneConstModel.STRESS)).getElement(4) * ((IVector) cv.get(MicroplaneConstModel.STRESS)).getElement(4));
		IMatrix h = this.getH(gama, tal, mat, cv);
		IMatrix aux2 = this.mulTEtT(h, cv);
		c.add(aux1, aux2);
		return c;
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
		cv.put(MicroplaneConstModelPTV.STRAINS, new IVector(5));
		cv.put(MicroplaneConstModelPTV.STRESS, new IVector(5));
		cv.put(MicroplaneConstModelPTV.NORMAL, new IVector(3));
	}

	/** {@inheritDoc} */
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(MicroplaneConstModelPTV.STRAINS, cv.get(MicroplaneConstModelPTV.STRAINS));
	}

	/** {@inheritDoc} */
	public int getNumberOfVariables() {
		return 4;
	}

	/** {@inheritDoc} */
	public int getNumberOfPreviousVariables() {
		return 1;
	}

	/** Returns the result of multiplying the normal projection vector with the deviatoric projection vector.
	 * @param cv  The map with the constitutive variables
	 * @return The result of multiplying the normal projection vector with the deviatoric projection vector.
	 */
	public IMatrix mulND(HashMap<Object, Object> cv) {
		IMatrix nd = new IMatrix(6, 6);
		nd.setZero();
		double n1 = ((IVector) cv.get(MicroplaneConstModel.NORMAL)).getElement(0);
		double n2 = ((IVector) cv.get(MicroplaneConstModel.NORMAL)).getElement(1);
		double n3 = ((IVector) cv.get(MicroplaneConstModel.NORMAL)).getElement(2);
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
	 * @param gama  The module of the vector of tangential strain
	 * @param tal  The module of the vector of tangential stress
	 * @param mat  The material
	 * @param cv  The map with the constitutive variables
	 * @return The result of multiplying the normal projection vector with the deviatoric projection vector.
	 */
	public IMatrix getH(double gama, double tal, Material mat, HashMap<Object, Object> cv) {
		IMatrix h = new IMatrix(3, 3);
		h.setZero();
		if (gama == 0.0) {
			return h;
		} else {
			double tanGrad = ((MicroplaneDamageMaterial) mat).getEto().getElement(0, 0) * ((MicroplaneDamageMaterial) mat).shearDamageGrad(gama, ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(1));
			double aux1 = tanGrad - (tal / gama);
		h.setElement(0, 0, (tal / gama) + (aux1 * (((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(2) * ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(2)) / (gama * gama)));
		h.setElement(1, 1, (tal / gama) + (aux1 * (((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(3) * ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(3)) / (gama * gama))); 
		h.setElement(2, 2, (tal / gama) + (aux1 * (((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(4) * ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(4)) / (gama * gama)));
		h.setElement(1, 0, (aux1 * (((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(3) * ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(2)) / (gama * gama)));
		h.setElement(0, 1, h.getElement(1, 0));
		h.setElement(2, 0, (aux1 * (((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(4) * ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(2)) / (gama * gama)));
		h.setElement(0, 2, h.getElement(2, 0));
		h.setElement(2, 1, (aux1 * (((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(4) * ((IVector) cv.get(MicroplaneConstModel.STRAINS)).getElement(3)) / (gama * gama)));
		h.setElement(1, 2, h.getElement(2, 1));
		}
		return h;
	}
	
	

}
