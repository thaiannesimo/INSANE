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
import br.ufmg.dees.insane.continuousPointModel.MicroplanePointModelLeukart;
import br.ufmg.dees.insane.materialMedia.material.Leukart;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.MicroplaneMaterial;
import br.ufmg.dees.insane.materialMedia.material.MicroplaneNonLinearMaterial;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/** A class representing a MicroplaneConstModel.
 * @author Jamile Fuina
 * 30/01/2007
 */
public class MicroplaneConstModelLeukart extends MicroplaneConstModel {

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
	
	/** The equivalent strain described for modified von Mises.*/ 
	public static final String EQUIVALENTSTRAIN = "EQUIVALENTSTRAIN";
	
	/** The damage multiplier.*/ 
	public static final String KMIC = "KMIC";
	
	/** The damage variable.*/ 
	public static final String DMIC = "DMIC";
	
	/** The value of used zero to verify the loading.*/
	private final double zero = 1.0e-6;

	
	/**Constructs this Constitutive Model.*/
	public MicroplaneConstModelLeukart() {

	}

	/** {@inheritDoc} */
	public String getLabel() {
		return "MicroplaneConstModelLeukart";
	}

	/** {@inheritDoc} */
	public void check(ContinuousPointModel am) throws ContinuousPointModelNotValid {
		if (!(am instanceof MicroplanePointModelLeukart)) {
			throw new ContinuousPointModelNotValid(this.getLabel() + " and " + am.getLabel());
		}
	}

	/** {@inheritDoc} */
	public void check(Material mat) throws MaterialNotValid {
		if (!(mat instanceof Leukart)) {
			throw new MaterialNotValid(this.getLabel() + " and " + mat.getClass());
		}
	}

	/** {@inheritDoc} */
	public IVector mountDualInternalVariableVector(IVector et, ContinuousPointModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		this.check(am, mat);
		IVector stressMicroplane = new IVector(4);
		this.checkVolLoading(mat, am, cv, previous);
		stressMicroplane.setElement(0, ((IVector) cv.get(MicroplaneConstModelOzbolt.STRESS)).getElement(0));
		stressMicroplane.setElement(1, ((IVector) cv.get(MicroplaneConstModelOzbolt.STRESS)).getElement(1));
		stressMicroplane.setElement(2, ((IVector) cv.get(MicroplaneConstModelOzbolt.STRESS)).getElement(2));
		stressMicroplane.setElement(3, ((IVector) cv.get(MicroplaneConstModelOzbolt.STRESS)).getElement(3));
		return stressMicroplane;
	}

	/** {@inheritDoc} */
	public IMatrix mountCt(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		this.check(am, mat);
		IMatrix ct = new IMatrix(6, 6);
		ct.setZero();
		IMatrix aux1 = new IMatrix(6, 6);
		aux1.setZero();
		double volGrad = (Double) cv.get(MicroplaneConstModelOzbolt.EVTAN);
		double devGrad = (Double) cv.get(MicroplaneConstModelOzbolt.EDTAN);
		double tanMGrad = (Double) cv.get(MicroplaneConstModelOzbolt.EMTAN);
		double tanLGrad = (Double) cv.get(MicroplaneConstModelOzbolt.ELTAN);
		double m1 = (Double) cv.get(MicroplaneConstModelOzbolt.M1);
		double m2 = (Double) cv.get(MicroplaneConstModelOzbolt.M2);
		double m3 = (Double) cv.get(MicroplaneConstModelOzbolt.M3);
		double k1 = (Double) cv.get(MicroplaneConstModelOzbolt.K1);
		double k2 = (Double) cv.get(MicroplaneConstModelOzbolt.K2);
		double k3 = (Double) cv.get(MicroplaneConstModelOzbolt.K3);
		double n1 = ((IVector) cv.get(MicroplaneConstModelOzbolt.NORMAL)).getElement(0);
		double n2 = ((IVector) cv.get(MicroplaneConstModelOzbolt.NORMAL)).getElement(1);
		double n3 = ((IVector) cv.get(MicroplaneConstModelOzbolt.NORMAL)).getElement(2);
		ct.setElement(0, 0, (devGrad * (n1 * n1 * n1 * n1) + (1.0 / 3.0) * n1 * n1 * (volGrad - devGrad) + (m1 * m1 * n1 * n1) * tanMGrad + (k1 * k1 * n1 * n1) * tanLGrad));
		ct.setElement(1, 1, (devGrad * (n2 * n2 * n2 * n2) + (1.0 / 3.0) * n2 * n2 * (volGrad - devGrad) + (m2 * m2 * n2 * n2) * tanMGrad + (k2 * k2 * n2 * n2) * tanLGrad));
		ct.setElement(2, 2, (devGrad * (n3 * n3 * n3 * n3) + (1.0 / 3.0) * n3 * n3 * (volGrad - devGrad) + (m3 * m3 * n3 * n3) * tanMGrad + (k3 * k3 * n3 * n3) * tanLGrad));
		ct.setElement(3, 3, (devGrad * (n1 * n1 * n2 * n2) + (m1 * n2 + m2 * n1) * (m1 * n2 + m2 * n1) * (tanMGrad / 4.0) + (k1 * n2 + k2 * n1) * (k1 * n2 + k2 * n1) * (tanLGrad / 4.0)));
		ct.setElement(4, 4, (devGrad * (n1 * n1 * n3 * n3) + (m1 * n3 + m3 * n1) * (m1 * n3 + m3 * n1) * (tanMGrad / 4.0) + (k1 * n3 + k3 * n1) * (k1 * n3 + k3 * n1) * (tanLGrad / 4.0)));
		ct.setElement(5, 5, (devGrad * (n2 * n2 * n3 * n3) + (m2 * n3 + m3 * n2) * (m2 * n3 + m3 * n2) * (tanMGrad / 4.0) + (k2 * n3 + k3 * n2) * (k2 * n3 + k3 * n2) * (tanLGrad / 4.0)));
		ct.setElement(1, 0, (devGrad * (n1 * n1 * n2 * n2) + (1.0 / 6.0) * (n2 * n2 + n1 * n1) * (volGrad - devGrad) + (m1 * m2 * n1 * n2) * tanMGrad + (k1 * k2 * n1 * n2) * tanLGrad));
		ct.setElement(0, 1, (devGrad * (n1 * n1 * n2 * n2) + (1.0 / 6.0) * (n2 * n2 + n1 * n1) * (volGrad - devGrad) + (m1 * m2 * n1 * n2) * tanMGrad + (k1 * k2 * n1 * n2) * tanLGrad));
		ct.setElement(2, 0, (devGrad * (n3 * n3 * n1 * n1) + (1.0 / 6.0) * (n3 * n3 + n1 * n1) * (volGrad - devGrad) + (m3 * m1 * n3 * n1) * tanMGrad + (k3 * k1 * n3 * n1) * tanLGrad));
		ct.setElement(0, 2, (devGrad * (n3 * n3 * n1 * n1) + (1.0 / 6.0) * (n3 * n3 + n1 * n1) * (volGrad - devGrad) + (m3 * m1 * n3 * n1) * tanMGrad + (k3 * k1 * n3 * n1) * tanLGrad));
		ct.setElement(3, 0, (devGrad * (n1 * n1 * n1 * n2) + (1.0 / 6.0) * (n1 * n2) * (volGrad - devGrad) + (m1 * n2 + m2 * n1) * (2.0 * m1 * n1) * (tanMGrad / 4.0) + (k1 * n2 + k2 * n1) * (2.0 * k1 * n1) * (tanLGrad / 4.0)));
		ct.setElement(0, 3, (devGrad * (n1 * n1 * n1 * n2) + (1.0 / 6.0) * (n1 * n2) * (volGrad - devGrad) + (m1 * n2 + m2 * n1) * (2.0 * m1 * n1) * (tanMGrad / 4.0) + (k1 * n2 + k2 * n1) * (2.0 * k1 * n1) * (tanLGrad / 4.0)));
		ct.setElement(4, 0, (devGrad * (n1 * n1 * n1 * n3) + (1.0 / 6.0) * (n1 * n3) * (volGrad - devGrad) + (m1 * n3 + m3 * n1) * (2.0 * m1 * n1) * (tanMGrad / 4.0) + (k1 * n3 + k3 * n1) * (2.0 * k1 * n1) * (tanLGrad / 4.0)));
		ct.setElement(0, 4, (devGrad * (n1 * n1 * n1 * n3) + (1.0 / 6.0) * (n1 * n3) * (volGrad - devGrad) + (m1 * n3 + m3 * n1) * (2.0 * m1 * n1) * (tanMGrad / 4.0) + (k1 * n3 + k3 * n1) * (2.0 * k1 * n1) * (tanLGrad / 4.0)));
		ct.setElement(5, 0, (devGrad * (n1 * n1 * n2 * n3) + (1.0 / 6.0) * (n2 * n3) * (volGrad - devGrad) + (m2 * n3 + m3 * n2) * (2.0 * m1 * n1) * (tanMGrad / 4.0) + (k2 * n3 + k3 * n2) * (2.0 * k1 * n1) * (tanLGrad / 4.0)));
		ct.setElement(0, 5, (devGrad * (n1 * n1 * n2 * n3) + (1.0 / 6.0) * (n2 * n3) * (volGrad - devGrad) + (m2 * n3 + m3 * n2) * (2.0 * m1 * n1) * (tanMGrad / 4.0) + (k2 * n3 + k3 * n2) * (2.0 * k1 * n1) * (tanLGrad / 4.0)));
		ct.setElement(2, 1, (devGrad * (n3 * n3 * n2 * n2) + (1.0 / 6.0) * (n3 * n3 + n2 * n2) * (volGrad - devGrad) + (m3 * m2 * n3 * n2) * tanMGrad + (k3 * k2 * n3 * n2) * tanLGrad));
		ct.setElement(1, 2, (devGrad * (n3 * n3 * n2 * n2) + (1.0 / 6.0) * (n3 * n3 + n2 * n2) * (volGrad - devGrad) + (m3 * m2 * n3 * n2) * tanMGrad + (k3 * k2 * n3 * n2) * tanLGrad));
		ct.setElement(3, 1, (devGrad * (n1 * n2 * n2 * n2) + (1.0 / 6.0) * (n1 * n2) * (volGrad - devGrad) + (m1 * n2 + m2 * n1) * (2.0 * m2 * n2) * (tanMGrad / 4.0) + (k1 * n2 + k2 * n1) * (2.0 * k2 * n2) * (tanLGrad / 4.0)));
		ct.setElement(1, 3, (devGrad * (n1 * n2 * n2 * n2) + (1.0 / 6.0) * (n1 * n2) * (volGrad - devGrad) + (m1 * n2 + m2 * n1) * (2.0 * m2 * n2) * (tanMGrad / 4.0) + (k1 * n2 + k2 * n1) * (2.0 * k2 * n2) * (tanLGrad / 4.0)));
		ct.setElement(4, 1, (devGrad * (n1 * n2 * n2 * n3) + (1.0 / 6.0) * (n1 * n3) * (volGrad - devGrad) + (m1 * n3 + m3 * n1) * (2.0 * m2 * n2) * (tanMGrad / 4.0) + (k1 * n3 + k3 * n1) * (2.0 * k2 * n2) * (tanLGrad / 4.0)));
		ct.setElement(1, 4, (devGrad * (n1 * n2 * n2 * n3) + (1.0 / 6.0) * (n1 * n3) * (volGrad - devGrad) + (m1 * n3 + m3 * n1) * (2.0 * m2 * n2) * (tanMGrad / 4.0) + (k1 * n3 + k3 * n1) * (2.0 * k2 * n2) * (tanLGrad / 4.0)));
		ct.setElement(5, 1, (devGrad * (n2 * n2 * n2 * n3) + (1.0 / 6.0) * (n2 * n3) * (volGrad - devGrad) + (m2 * n3 + m3 * n2) * (2.0 * m2 * n2) * (tanMGrad / 4.0) + (k2 * n3 + k3 * n2) * (2.0 * k2 * n2) * (tanLGrad / 4.0)));
		ct.setElement(1, 5, (devGrad * (n2 * n2 * n2 * n3) + (1.0 / 6.0) * (n2 * n3) * (volGrad - devGrad) + (m2 * n3 + m3 * n2) * (2.0 * m2 * n2) * (tanMGrad / 4.0) + (k2 * n3 + k3 * n2) * (2.0 * k2 * n2) * (tanLGrad / 4.0)));
		ct.setElement(3, 2, (devGrad * (n1 * n2 * n3 * n3) + (1.0 / 6.0) * (n1 * n2) * (volGrad - devGrad) + (m1 * n2 + m2 * n1) * (2.0 * m3 * n3) * (tanMGrad / 4.0) + (k1 * n2 + k2 * n1) * (2.0 * k3 * n3) * (tanLGrad / 4.0)));
		ct.setElement(2, 3, (devGrad * (n1 * n2 * n3 * n3) + (1.0 / 6.0) * (n1 * n2) * (volGrad - devGrad) + (m1 * n2 + m2 * n1) * (2.0 * m3 * n3) * (tanMGrad / 4.0) + (k1 * n2 + k2 * n1) * (2.0 * k3 * n3) * (tanLGrad / 4.0)));
		ct.setElement(4, 2, (devGrad * (n1 * n3 * n3 * n3) + (1.0 / 6.0) * (n1 * n3) * (volGrad - devGrad) + (m1 * n3 + m3 * n1) * (2.0 * m3 * n3) * (tanMGrad / 4.0) + (k1 * n3 + k3 * n1) * (2.0 * k3 * n3) * (tanLGrad / 4.0)));
		ct.setElement(2, 4, (devGrad * (n1 * n3 * n3 * n3) + (1.0 / 6.0) * (n1 * n3) * (volGrad - devGrad) + (m1 * n3 + m3 * n1) * (2.0 * m3 * n3) * (tanMGrad / 4.0) + (k1 * n3 + k3 * n1) * (2.0 * k3 * n3) * (tanLGrad / 4.0)));
		ct.setElement(5, 2, (devGrad * (n2 * n3 * n3 * n3) + (1.0 / 6.0) * (n2 * n3) * (volGrad - devGrad) + (m2 * n3 + m3 * n2) * (2.0 * m3 * n3) * (tanMGrad / 4.0) + (k2 * n3 + k3 * n2) * (2.0 * k3 * n3) * (tanLGrad / 4.0)));
		ct.setElement(2, 5, (devGrad * (n2 * n3 * n3 * n3) + (1.0 / 6.0) * (n2 * n3) * (volGrad - devGrad) + (m2 * n3 + m3 * n2) * (2.0 * m3 * n3) * (tanMGrad / 4.0) + (k2 * n3 + k3 * n2) * (2.0 * k3 * n3) * (tanLGrad / 4.0)));
		ct.setElement(4, 3, (devGrad * (n1 * n1 * n2 * n3) + (m1 * n3 + m3 * n1) * (m1 * n2 + m2 * n1) * (tanMGrad / 4.0) + (k1 * n3 + k3 * n1) * (k1 * n2 + k2 * n1) * (tanLGrad / 4.0)));
		ct.setElement(3, 4, (devGrad * (n1 * n1 * n2 * n3) + (m1 * n3 + m3 * n1) * (m1 * n2 + m2 * n1) * (tanMGrad / 4.0) + (k1 * n3 + k3 * n1) * (k1 * n2 + k2 * n1) * (tanLGrad / 4.0)));
		ct.setElement(5, 3, (devGrad * (n1 * n2 * n2 * n3) + (m2 * n3 + m3 * n2) * (m1 * n2 + m2 * n1) * (tanMGrad / 4.0) + (k2 * n3 + k3 * n2) * (k1 * n2 + k2 * n1) * (tanLGrad / 4.0)));
		ct.setElement(3, 5, (devGrad * (n1 * n2 * n2 * n3) + (m2 * n3 + m3 * n2) * (m1 * n2 + m2 * n1) * (tanMGrad / 4.0) + (k2 * n3 + k3 * n2) * (k1 * n2 + k2 * n1) * (tanLGrad / 4.0)));
		ct.setElement(5, 4, (devGrad * (n1 * n2 * n3 * n3) + (m2 * n3 + m3 * n2) * (m1 * n3 + m3 * n1) * (tanMGrad / 4.0) + (k2 * n3 + k3 * n2) * (k1 * n3 + k3 * n1) * (tanLGrad / 4.0)));
		ct.setElement(4, 5, (devGrad * (n1 * n2 * n3 * n3) + (m2 * n3 + m3 * n2) * (m1 * n3 + m3 * n1) * (tanMGrad / 4.0) + (k2 * n3 + k3 * n2) * (k1 * n3 + k3 * n1) * (tanLGrad / 4.0)));
		return ct;
	}

	/** {@inheritDoc} */
	public Tensor mountConstSec(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		this.check(am, mat);
		Tensor cs = new Tensor(4);
		Tensor v = ((MicroplanePointModelLeukart) am).getVolInternalVariableOperator();
		Tensor aux1 = (v.kroneckerProduct(v)).scale(((MicroplaneNonLinearMaterial) mat).getEvo());
		Tensor dev = ((MicroplanePointModelLeukart) am).getDevInternalVariableOperator((IVector) cv.get(MicroplaneConstModelLeukart.NORMAL));
		Tensor aux2 = (dev.transpose().ijkDOTimn(dev)).scale(((MicroplaneNonLinearMaterial) mat).getEdo());	
		cs = (aux1.add(aux2)).scale(1.0 - (Double) cv.get(MicroplaneConstModelLeukart.DMIC));
		return cs;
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
		previous.put(MicroplaneConstModelLeukart.STRAINS, new IVector(4));
		previous.put(MicroplaneConstModelLeukart.VOLSTRAIN_MAX, new Double(0.0));
		previous.put(MicroplaneConstModelLeukart.VOLSTRAIN_MIN, new Double(0.0));
		previous.put(MicroplaneConstModelLeukart.STRESS_VOLSTRAIN_MAX, new Double(0.0));
		previous.put(MicroplaneConstModelLeukart.STRESS_VOLSTRAIN_MIN, new Double(0.0));
		previous.put(MicroplaneConstModelLeukart.KMIC, new Double(mat.getMaterialValues(MicroplaneMaterial.KO)));
		
		cv.put(MicroplaneConstModelLeukart.STRAINS, new IVector(4));
		cv.put(MicroplaneConstModelLeukart.INC_STRAINS, new IVector(4));
		cv.put(MicroplaneConstModelLeukart.STRESS, new IVector(4));
		cv.put(MicroplaneConstModelLeukart.NORMAL, new IVector(3));
		cv.put(MicroplaneConstModelLeukart.EQUIVALENTSTRAIN, new Double(0.0));
		cv.put(MicroplaneConstModelLeukart.KMIC, new Double(mat.getMaterialValues(MicroplaneMaterial.KO)));
		cv.put(MicroplaneConstModelLeukart.DMIC, new Double(0.0));
		
	}

	/** {@inheritDoc} */
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(MicroplaneConstModelLeukart.STRAINS, cv.get(MicroplaneConstModelLeukart.STRAINS));
		previous.put(MicroplaneConstModelLeukart.KMIC, cv.get(MicroplaneConstModelLeukart.KMIC));
		if (((IVector) cv.get(MicroplaneConstModelLeukart.STRAINS)).getElement(0) > (Double) previous.get(MicroplaneConstModelLeukart.VOLSTRAIN_MAX)) {
			previous.put(MicroplaneConstModelLeukart.VOLSTRAIN_MAX, ((IVector) cv.get(MicroplaneConstModelLeukart.STRAINS)).getElement(0));
			previous.put(MicroplaneConstModelLeukart.STRESS_VOLSTRAIN_MAX, ((IVector) cv.get(MicroplaneConstModelLeukart.STRESS)).getElement(0));
		}
		if (((IVector) cv.get(MicroplaneConstModelLeukart.STRAINS)).getElement(0) < (Double) previous.get(MicroplaneConstModelLeukart.VOLSTRAIN_MIN)) {
			previous.put(MicroplaneConstModelLeukart.VOLSTRAIN_MIN, ((IVector) cv.get(MicroplaneConstModelLeukart.STRAINS)).getElement(0));
			previous.put(MicroplaneConstModelLeukart.STRESS_VOLSTRAIN_MIN, ((IVector) cv.get(MicroplaneConstModelLeukart.STRESS)).getElement(0));
		}
		
	}

	/** {@inheritDoc} */
	public int getNumberOfVariables() {
		return 14;
	}

	/** {@inheritDoc} */
	public int getNumberOfPreviousVariables() {
		return 17;
	}
	
	
	
	

	/** 
	 * Returns the vector that contains the volumetric stress and the constitutive module tangent volumetric.
	 * @param mat  The material.
	 * @param am The analysis model.
	 * @param cv  The map with the constitutive variables
	 * @param previous  The map with the previous constitutive variables
	 */
	public void checkVolLoading(Material mat, ContinuousPointModel am, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		double volStress = 0.0;
		double ev = ((IVector) cv.get(MicroplaneConstModelLeukart.STRAINS)).getElement(0);
		double deltaKmic = ((Double) cv.get(MicroplaneConstModelLeukart.KMIC)) - ((Double) previous.get(MicroplaneConstModelLeukart.KMIC));	
		if ((Double) cv.get(MicroplaneConstModelLeukart.EQUIVALENTSTRAIN) < mat.getMaterialValues(MicroplaneMaterial.KO)) {
				volStress = ((MicroplaneNonLinearMaterial) mat).getEvo() * ev;
		} else if (deltaKmic > 0.0) {
			volStress = (1.0 - (Double) cv.get(MicroplaneConstModelLeukart.DMIC)) * ((MicroplaneNonLinearMaterial) mat).getEvo() * ev;
		} else if (deltaKmic <= this.zero) {
			// tension
			if (ev > 0.0) {
				volStress = (Double) previous.get(MicroplaneConstModelOzbolt.STRESS_VOLSTRAIN_MAX) -  ((MicroplaneNonLinearMaterial) mat).getEvo() * ((Double) previous.get(MicroplaneConstModelOzbolt.VOLSTRAIN_MAX) - ev);
				if (volStress < 0.0) {
					double h = (Double) previous.get(MicroplaneConstModelOzbolt.VOLSTRAIN_MAX) - ((Double) previous.get(MicroplaneConstModelOzbolt.STRESS_VOLSTRAIN_MAX) / ((MicroplaneNonLinearMaterial) mat).getEvo());
					volStress = (1.0 - (Double) cv.get(MicroplaneConstModelLeukart.DMIC)) * ((MicroplaneNonLinearMaterial) mat).getEvo() * (ev - h);
				}
			}
			// compression
			if (ev < 0.0) {
				volStress = (Double) previous.get(MicroplaneConstModelOzbolt.STRESS_VOLSTRAIN_MIN) -  ((MicroplaneNonLinearMaterial) mat).getEvo() * ((Double) previous.get(MicroplaneConstModelOzbolt.VOLSTRAIN_MIN) - ev);
				if (volStress > 0.0) {
					double h = (Double) previous.get(MicroplaneConstModelOzbolt.VOLSTRAIN_MIN) - ((Double) previous.get(MicroplaneConstModelOzbolt.STRESS_VOLSTRAIN_MIN) / ((MicroplaneNonLinearMaterial) mat).getEvo());
					volStress = (1.0 - (Double) cv.get(MicroplaneConstModelLeukart.DMIC)) * ((MicroplaneNonLinearMaterial) mat).getEvo() * (ev - h);
				}
			}
		}
	}
	

	}
