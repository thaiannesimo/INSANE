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
import br.ufmg.dees.insane.continuousPointModel.MicroplanePointModelOzboltPTV;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.MicroplaneDamageMaterial;
import br.ufmg.dees.insane.materialMedia.material.MicroplaneMaterial;
import br.ufmg.dees.insane.materialMedia.material.OzboltPTV;
//import br.ufmg.dees.insane.materialMedia.materialPoint.MicroplaneMaterialPoint;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;

/** A class representing a MicroplaneConstModel.
 * @author Jamile Fuina
 * 30/01/2007
 */
public class MicroplaneConstModelOzboltPTV extends MicroplaneConstModel {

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

	/** The maximum tangential strain component M.*/ 
	public static final String STRAIN_M_MAX = "STRAIN_M_MAX";

	/** The maximum tangential strain component L.*/ 
	public static final String STRAIN_L_MAX = "STRAIN_L_MAX";

	/** The minimum tangential strain component M.*/ 
	public static final String STRAIN_M_MIN = "STRAIN_M_MIN";

	/** The minimum tangential strain component L.*/ 
	public static final String STRAIN_L_MIN = "STRAIN_L_MIN";

	/** The corresponding tangential stress component to the maximum tangential strain component M .*/ 
	public static final String STRESS_MSTRAIN_MAX = "STRESS_MSTRAIN_MAX";

	/** The corresponding tangential stress component to the maximum tangential strain component L .*/ 
	public static final String STRESS_LSTRAIN_MAX = "STRESS_LSTRAIN_MAX";

	/** The corresponding tangential stress component to the minimum tangential strain component M .*/ 
	public static final String STRESS_MSTRAIN_MIN = "STRESS_MSTRAIN_MIN";

	/** The corresponding tangential stress component to the minimum tangential strain component L .*/ 
	public static final String STRESS_LSTRAIN_MIN = "STRESS_LSTRAIN_MIN";

	/** The first component of the unitary vector of tangential direction L.*/ 
	public static final String K1 = "K1";

	/** The second component of the unitary vector of tangential direction L.*/ 
	public static final String K2 = "K2";

	/** The third component of the unitary vector of tangential direction L.*/ 
	public static final String K3 = "K3";

	/** The first component of the unitary vector of tangential direction M.*/ 
	public static final String M1 = "M1";

	/** The second component of the unitary vector of tangential direction M.*/ 
	public static final String M2 = "M2";

	/** The third component of the unitary vector of tangential direction M.*/ 
	public static final String M3 = "M3";

	/** It indicates the result of the loading test carried through for the volumetric law in the first iteration of each step.*/ 
	public static final String ISLOADING_VOL = "ISLOADING_VOL"; 

	/** It indicates the result of the loading test carried through for the deviatoric law in the first iteration of each step.*/ 
	public static final String ISLOADING_DEV = "ISLOADING_DEV"; 

	/** It indicates the result of the loading test carried through for the component M of the tangential law in the first iteration of each step.*/ 
	public static final String ISLOADING_TANGM = "ISLOADING_TANGM"; 

	/** It indicates the result of the loading test carried through for the component L of the tangential law in the first iteration of each step.*/ 
	public static final String ISLOADING_TANGL = "ISLOADING_TANGL"; 



	/**Constructs this Constitutive Model.*/
	public MicroplaneConstModelOzboltPTV() {

	}

	/** {@inheritDoc} */
	public String getLabel() {
		return "MicroplaneConstModelOzboltPTV";
	}


	/** {@inheritDoc} */
	public void check(ContinuousPointModel am) throws ContinuousPointModelNotValid {
		if (!(am instanceof MicroplanePointModelOzboltPTV)) {
			throw new ContinuousPointModelNotValid(this.getLabel() + " and " + am.getLabel());
		}
	}

	/** {@inheritDoc} */
	public void check(Material mat) throws MaterialNotValid {
		if (!(mat instanceof OzboltPTV)) {
			throw new MaterialNotValid(this.getLabel() + " and " + mat.getClass());
		}
	}

	/** {@inheritDoc} */
	public IVector mountDualInternalVariableVector(IVector et, ContinuousPointModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		this.check(am, mat);
		IVector stressMicroplane = new IVector(4);
		stressMicroplane.setElement(0, this.checkVolStressLoading(mat, am, cv, previous));
		stressMicroplane.setElement(1, this.checkDevStressLoading(mat, am, cv, previous));
		stressMicroplane.setElement(2, this.checkCompMStressLoading(mat, am, cv, previous));
		stressMicroplane.setElement(3, this.checkCompLStressLoading(mat, am, cv, previous));
		cv.put(MicroplaneConstModelOzboltPTV.STRESS, stressMicroplane);
		return stressMicroplane;
	}

	/** {@inheritDoc} */
	public IMatrix mountCt(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		this.check(am, mat);
		IMatrix ct = new IMatrix(6, 6);
		ct.setZero();
		IMatrix aux1 = new IMatrix(6, 6);
		aux1.setZero();
		double volGrad = this.checkVolModulusLoading(mat, am, cv, previous);
		double devGrad = this.checkDevModulusLoading(mat, am, cv, previous);
		double tanMGrad = this.checkCompMModulusLoading(mat, am, cv, previous);
		double tanLGrad = this.checkCompLModulusLoading(mat, am, cv, previous);
		double m1 = (Double) cv.get(MicroplaneConstModelOzboltPTV.M1);
		double m2 = (Double) cv.get(MicroplaneConstModelOzboltPTV.M2);
		double m3 = (Double) cv.get(MicroplaneConstModelOzboltPTV.M3);
		double k1 = (Double) cv.get(MicroplaneConstModelOzboltPTV.K1);
		double k2 = (Double) cv.get(MicroplaneConstModelOzboltPTV.K2);
		double k3 = (Double) cv.get(MicroplaneConstModelOzboltPTV.K3);
		double n1 = ((IVector) cv.get(MicroplaneConstModelOzboltPTV.NORMAL)).getElement(0);
		double n2 = ((IVector) cv.get(MicroplaneConstModelOzboltPTV.NORMAL)).getElement(1);
		double n3 = ((IVector) cv.get(MicroplaneConstModelOzboltPTV.NORMAL)).getElement(2);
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
	public IMatrix mountCs(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix mountC(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		return null;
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
		previous.put(MicroplaneConstModelOzboltPTV.STRAINS, new IVector(5));
		previous.put(MicroplaneConstModelOzboltPTV.VOLSTRAIN_MAX, new Double(0.0));
		previous.put(MicroplaneConstModelOzboltPTV.VOLSTRAIN_MIN, new Double(0.0));
		previous.put(MicroplaneConstModelOzboltPTV.STRESS_VOLSTRAIN_MAX, new Double(0.0));
		previous.put(MicroplaneConstModelOzboltPTV.STRESS_VOLSTRAIN_MIN, new Double(0.0));
		previous.put(MicroplaneConstModelOzboltPTV.DEVSTRAIN_MAX, new Double(0.0));
		previous.put(MicroplaneConstModelOzboltPTV.DEVSTRAIN_MIN, new Double(0.0));
		previous.put(MicroplaneConstModelOzboltPTV.STRESS_DEVSTRAIN_MAX, new Double(0.0));
		previous.put(MicroplaneConstModelOzboltPTV.STRESS_DEVSTRAIN_MIN, new Double(0.0));
		previous.put(MicroplaneConstModelOzboltPTV.STRAIN_L_MAX, new Double(0.0));
		previous.put(MicroplaneConstModelOzboltPTV.STRAIN_L_MIN, new Double(0.0));
		previous.put(MicroplaneConstModelOzboltPTV.STRAIN_M_MAX, new Double(0.0));
		previous.put(MicroplaneConstModelOzboltPTV.STRAIN_M_MIN, new Double(0.0));
		previous.put(MicroplaneConstModelOzboltPTV.STRESS_LSTRAIN_MAX, new Double(0.0));
		previous.put(MicroplaneConstModelOzboltPTV.STRESS_LSTRAIN_MIN, new Double(0.0));
		previous.put(MicroplaneConstModelOzboltPTV.STRESS_MSTRAIN_MAX, new Double(0.0));
		previous.put(MicroplaneConstModelOzboltPTV.STRESS_MSTRAIN_MIN, new Double(0.0));
		cv.put(MicroplaneConstModelOzboltPTV.INC_STRAINS, new IVector(5));
		cv.put(MicroplaneConstModelOzboltPTV.STRAINS, new IVector(5));
		cv.put(MicroplaneConstModelOzboltPTV.STRESS, new IVector(5));
		cv.put(MicroplaneConstModelOzboltPTV.NORMAL, new IVector(3));
		cv.put(MicroplaneConstModelOzboltPTV.K1, new Double(0.0));
		cv.put(MicroplaneConstModelOzboltPTV.K2, new Double(0.0));
		cv.put(MicroplaneConstModelOzboltPTV.K3, new Double(0.0));
		cv.put(MicroplaneConstModelOzboltPTV.M1, new Double(0.0));
		cv.put(MicroplaneConstModelOzboltPTV.M2, new Double(0.0));
		cv.put(MicroplaneConstModelOzboltPTV.M3, new Double(0.0));


	}

	/** {@inheritDoc} */
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(MicroplaneConstModelOzboltPTV.STRAINS, cv.get(MicroplaneConstModelOzboltPTV.STRAINS));
		if (((IVector) cv.get(MicroplaneConstModelOzboltPTV.STRAINS)).getElement(0) > (Double) previous.get(MicroplaneConstModelOzboltPTV.VOLSTRAIN_MAX)) {
			previous.put(MicroplaneConstModelOzboltPTV.VOLSTRAIN_MAX, ((IVector) cv.get(MicroplaneConstModelOzboltPTV.STRAINS)).getElement(0));
			previous.put(MicroplaneConstModelOzboltPTV.STRESS_VOLSTRAIN_MAX, ((IVector) cv.get(MicroplaneConstModelOzboltPTV.STRESS)).getElement(0));
		}
		if (((IVector) cv.get(MicroplaneConstModelOzboltPTV.STRAINS)).getElement(0) < (Double) previous.get(MicroplaneConstModelOzboltPTV.VOLSTRAIN_MIN)) {
			previous.put(MicroplaneConstModelOzboltPTV.VOLSTRAIN_MIN, ((IVector) cv.get(MicroplaneConstModelOzboltPTV.STRAINS)).getElement(0));
			previous.put(MicroplaneConstModelOzboltPTV.STRESS_VOLSTRAIN_MIN, ((IVector) cv.get(MicroplaneConstModelOzboltPTV.STRESS)).getElement(0));
		}
		if (((IVector) cv.get(MicroplaneConstModelOzboltPTV.STRAINS)).getElement(1) > (Double) previous.get(MicroplaneConstModelOzboltPTV.DEVSTRAIN_MAX)) {
			previous.put(MicroplaneConstModelOzboltPTV.DEVSTRAIN_MAX, ((IVector) cv.get(MicroplaneConstModelOzboltPTV.STRAINS)).getElement(1));
			previous.put(MicroplaneConstModelOzboltPTV.STRESS_DEVSTRAIN_MAX, ((IVector) cv.get(MicroplaneConstModelOzboltPTV.STRESS)).getElement(1));
		}
		if (((IVector) cv.get(MicroplaneConstModelOzboltPTV.STRAINS)).getElement(1) < (Double) previous.get(MicroplaneConstModelOzboltPTV.DEVSTRAIN_MIN)) {
			previous.put(MicroplaneConstModelOzboltPTV.DEVSTRAIN_MIN, ((IVector) cv.get(MicroplaneConstModelOzboltPTV.STRAINS)).getElement(1));
			previous.put(MicroplaneConstModelOzboltPTV.STRESS_DEVSTRAIN_MIN, ((IVector) cv.get(MicroplaneConstModelOzboltPTV.STRESS)).getElement(1));
		}
		if (((IVector) cv.get(MicroplaneConstModelOzboltPTV.STRAINS)).getElement(2) > (Double) previous.get(MicroplaneConstModelOzboltPTV.STRAIN_M_MAX)) {
			previous.put(MicroplaneConstModelOzboltPTV.STRAIN_M_MAX, ((IVector) cv.get(MicroplaneConstModelOzboltPTV.STRAINS)).getElement(2));
			previous.put(MicroplaneConstModelOzboltPTV.STRESS_MSTRAIN_MAX, ((IVector) cv.get(MicroplaneConstModelOzboltPTV.STRESS)).getElement(2));
		}
		if (((IVector) cv.get(MicroplaneConstModelOzboltPTV.STRAINS)).getElement(2) < (Double) previous.get(MicroplaneConstModelOzboltPTV.STRAIN_M_MIN)) {
			previous.put(MicroplaneConstModelOzboltPTV.STRAIN_M_MIN, ((IVector) cv.get(MicroplaneConstModelOzboltPTV.STRAINS)).getElement(2));
			previous.put(MicroplaneConstModelOzboltPTV.STRESS_MSTRAIN_MIN, ((IVector) cv.get(MicroplaneConstModelOzboltPTV.STRESS)).getElement(2));
		}
		if (((IVector) cv.get(MicroplaneConstModelOzboltPTV.STRAINS)).getElement(3) > (Double) previous.get(MicroplaneConstModelOzboltPTV.STRAIN_L_MAX)) {
			previous.put(MicroplaneConstModelOzboltPTV.STRAIN_L_MAX, ((IVector) cv.get(MicroplaneConstModelOzboltPTV.STRAINS)).getElement(3));
			previous.put(MicroplaneConstModelOzboltPTV.STRESS_LSTRAIN_MAX, ((IVector) cv.get(MicroplaneConstModelOzboltPTV.STRESS)).getElement(3));
		}
		if (((IVector) cv.get(MicroplaneConstModelOzboltPTV.STRAINS)).getElement(3) < (Double) previous.get(MicroplaneConstModelOzboltPTV.STRAIN_L_MIN)) {
			previous.put(MicroplaneConstModelOzboltPTV.STRAIN_L_MIN, ((IVector) cv.get(MicroplaneConstModelOzboltPTV.STRAINS)).getElement(3));
			previous.put(MicroplaneConstModelOzboltPTV.STRESS_LSTRAIN_MIN, ((IVector) cv.get(MicroplaneConstModelOzboltPTV.STRESS)).getElement(3));
		}
	}

	/** {@inheritDoc} */
	public int getNumberOfVariables() {
		return 26;
	}

	/** {@inheritDoc} */
	public int getNumberOfPreviousVariables() {
		return 10;
	}

	/** Returns the result of multiplying the normal projection vector with the deviatoric projection vector.
	 * @param cv  The map with the constitutive variables
	 * @return The result of multiplying the normal projection vector with the deviatoric projection vector.
	 */
	public IMatrix mulND(HashMap<Object, Object> cv) {
		IMatrix nd = new IMatrix(6, 6);
		nd.setZero();
		double n1 = ((IVector) cv.get(MicroplaneConstModelOzboltPTV.NORMAL)).getElement(0);
		double n2 = ((IVector) cv.get(MicroplaneConstModelOzboltPTV.NORMAL)).getElement(1);
		double n3 = ((IVector) cv.get(MicroplaneConstModelOzboltPTV.NORMAL)).getElement(2);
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

	/** 
	 * Returns the vector that contains the volumetric stress and the constitutive module tangent volumetric.
	 * @param mat  The material.
	 * @param am The analysis model.
	 * @param cv  The map with the constitutive variables
	 * @param previous  The map with the previous constitutive variables
	 * @return The vector that contains the volumetric stress and the constitutive module tangent volumetric.
	 */
	public double checkVolStressLoading(Material mat, ContinuousPointModel am, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		double volStress = 0.0;
		double tol = 700;
		double ev = ((IVector) cv.get(MicroplaneConstModelOzboltPTV.STRAINS)).getElement(0);
		double dEv = ((IVector) cv.get(MicroplaneConstModelOzboltPTV.INC_STRAINS)).getElement(0);
		if (Math.abs((Double) previous.get(MicroplaneConstModelOzboltPTV.VOLSTRAIN_MAX)) != 0.0 && Math.abs((Double) previous.get(MicroplaneConstModelOzboltPTV.VOLSTRAIN_MAX)) < 1.0e-15) {
			previous.put(MicroplaneConstModelOzboltPTV.VOLSTRAIN_MAX, 0.0);
		}
		if (Math.abs((Double) previous.get(MicroplaneConstModelOzboltPTV.VOLSTRAIN_MIN)) != 0.0 && Math.abs((Double) previous.get(MicroplaneConstModelOzboltPTV.VOLSTRAIN_MIN)) < 1.0e-15) {
			previous.put(MicroplaneConstModelOzboltPTV.VOLSTRAIN_MIN, 0.0);
		}
			if ((ev * dEv >= 0.0) && ((ev - (Double) previous.get(MicroplaneConstModelOzboltPTV.VOLSTRAIN_MAX)) * (ev - (Double) previous.get(MicroplaneConstModelOzboltPTV.VOLSTRAIN_MIN)) >= 0.0)) {
				volStress = ((MicroplaneDamageMaterial) mat).getEvo() * ev * ((MicroplaneDamageMaterial) mat).volDamage(0.0, ev);
		
			} else {
				// tension
				if (ev > 0.0) {
					volStress = (Double) previous.get(MicroplaneConstModelOzboltPTV.STRESS_VOLSTRAIN_MAX) -  ((MicroplaneDamageMaterial) mat).getEvo() * ((Double) previous.get(MicroplaneConstModelOzboltPTV.VOLSTRAIN_MAX) - ev);
					if (volStress < 0.0) {
						double h = (Double) previous.get(MicroplaneConstModelOzboltPTV.VOLSTRAIN_MAX) - ((Double) previous.get(MicroplaneConstModelOzboltPTV.STRESS_VOLSTRAIN_MAX) / ((MicroplaneDamageMaterial) mat).getEvo());
						double a1 = Math.pow(1.0 + Math.abs(ev - h) / ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.A), -((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.P));
						double b1 = Math.pow(Math.abs(ev - h) / ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.B), ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.Q));
						volStress = ((MicroplaneDamageMaterial) mat).getEvo() * (ev - h) * (a1 + b1);
					}
				}
				// compression
				if (ev < 0.0) {
					volStress = (Double) previous.get(MicroplaneConstModelOzboltPTV.STRESS_VOLSTRAIN_MIN) -  ((MicroplaneDamageMaterial) mat).getEvo() * ((Double) previous.get(MicroplaneConstModelOzboltPTV.VOLSTRAIN_MIN) - ev);
					if (volStress > 0.0) {
						double h = (Double) previous.get(MicroplaneConstModelOzboltPTV.VOLSTRAIN_MIN) - ((Double) previous.get(MicroplaneConstModelOzboltPTV.STRESS_VOLSTRAIN_MIN) / ((MicroplaneDamageMaterial) mat).getEvo());
						double c = Math.pow(Math.abs(ev - h) / ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.A1), ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.P1));
						if (c > tol) {
							c = tol;
						}
						volStress = ((MicroplaneDamageMaterial) mat).getEvo() * (ev - h) * Math.exp(-c);
					}
				}
		
			}
	return volStress;
	}

	/** 
	 * Returns the vector that contains the volumetric stress and the constitutive module tangent volumetric.
	 * @param mat  The material.
	 * @param am The analysis model.
	 * @param cv  The map with the constitutive variables
	 * @param previous  The map with the previous constitutive variables
	 * @return The vector that contains the volumetric stress and the constitutive module tangent volumetric.
	 */
	public double checkVolModulusLoading(Material mat, ContinuousPointModel am, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		double evTan = 0.0;
		double tol = 700;
		double ev = ((IVector) cv.get(MicroplaneConstModelOzboltPTV.STRAINS)).getElement(0);	
		double dEv = ((IVector) cv.get(MicroplaneConstModelOzboltPTV.INC_STRAINS)).getElement(0);
	
		if (Math.abs((Double) previous.get(MicroplaneConstModelOzboltPTV.VOLSTRAIN_MAX)) != 0.0 && Math.abs((Double) previous.get(MicroplaneConstModelOzboltPTV.VOLSTRAIN_MAX)) < 1.0e-15) {
			previous.put(MicroplaneConstModelOzboltPTV.VOLSTRAIN_MAX, 0.0);
		}
		if (Math.abs((Double) previous.get(MicroplaneConstModelOzboltPTV.VOLSTRAIN_MIN)) != 0.0 && Math.abs((Double) previous.get(MicroplaneConstModelOzboltPTV.VOLSTRAIN_MIN)) < 1.0e-15) {
			previous.put(MicroplaneConstModelOzboltPTV.VOLSTRAIN_MIN, 0.0);
		}
		if ((ev * dEv >= 0.0) && ((ev - (Double) previous.get(MicroplaneConstModelOzboltPTV.VOLSTRAIN_MAX)) * (ev - (Double) previous.get(MicroplaneConstModelOzboltPTV.VOLSTRAIN_MIN)) >= 0.0)) {
			evTan = ((MicroplaneDamageMaterial) mat).getEvo() * ((MicroplaneDamageMaterial) mat).volDamageGrad(0.0, ev);
		} else {
			// tension
			if (ev > 0.0) {
				evTan = ((MicroplaneDamageMaterial) mat).getEvo();
				double volStress = (Double) previous.get(MicroplaneConstModelOzboltPTV.STRESS_VOLSTRAIN_MAX) -  ((MicroplaneDamageMaterial) mat).getEvo() * ((Double) previous.get(MicroplaneConstModelOzboltPTV.VOLSTRAIN_MAX) - ev);
				if (volStress < 0.0) {
					double h = (Double) previous.get(MicroplaneConstModelOzboltPTV.VOLSTRAIN_MAX) - ((Double) previous.get(MicroplaneConstModelOzboltPTV.STRESS_VOLSTRAIN_MAX) / ((MicroplaneDamageMaterial) mat).getEvo());
					double a2 = 1.0 + Math.abs(ev - h) / ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.A);
					double b2 = Math.abs(ev - h) / ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.B);
					evTan = ((MicroplaneDamageMaterial) mat).getEvo() * (Math.pow(a2, -((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.P)) + Math.pow(b2, ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.Q)) + (ev - h) * (((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.P) / ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.A)) * Math.pow(a2, -((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.P) - 1.0) + ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.Q) * Math.pow(b2, ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.Q)));
				}
			}
			// compression
			if (ev < 0.0) {
				evTan = ((MicroplaneDamageMaterial) mat).getEvo();
				double volStress = (Double) previous.get(MicroplaneConstModelOzboltPTV.STRESS_VOLSTRAIN_MIN) -  ((MicroplaneDamageMaterial) mat).getEvo() * ((Double) previous.get(MicroplaneConstModelOzboltPTV.VOLSTRAIN_MIN) - ev);
				if (volStress > 0.0) {
					double h = (Double) previous.get(MicroplaneConstModelOzboltPTV.VOLSTRAIN_MIN) - ((Double) previous.get(MicroplaneConstModelOzboltPTV.STRESS_VOLSTRAIN_MIN) / ((MicroplaneDamageMaterial) mat).getEvo());
					double c = Math.pow(Math.abs(ev - h) / ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.A1), ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.P1));
					if (c > tol) {
						c = tol;
					}
					evTan = ((MicroplaneDamageMaterial) mat).getEvo() * Math.exp(-c) - ((MicroplaneDamageMaterial) mat).getEvo() * ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.P1) * c * Math.exp(-c);
				}
			}


		}

		return evTan;
	}

	/** 
	 * Returns the vector that contains the deviatoric stress and the constitutive module tangent deviatoric.
	 * @param mat  The material.
	 * @param am The analysis model.
	 * @param cv  The map with the constitutive variables
	 * @param previous  The map with the previous constitutive variables
	 * @return The vector that contains the deviatoric stress and the constitutive module tangent deviatoric.
	 */
	public double checkDevStressLoading(Material mat, ContinuousPointModel am, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		double devStress = 0.0;
		double tol = 700;
		double ed = ((IVector) cv.get(MicroplaneConstModelOzboltPTV.STRAINS)).getElement(1);
		double dEd = ((IVector) cv.get(MicroplaneConstModelOzboltPTV.INC_STRAINS)).getElement(1);
		
		if (Math.abs((Double) previous.get(MicroplaneConstModelOzboltPTV.DEVSTRAIN_MAX)) != 0.0 && Math.abs((Double) previous.get(MicroplaneConstModelOzboltPTV.DEVSTRAIN_MAX)) < 1.0e-15) {
			previous.put(MicroplaneConstModelOzboltPTV.DEVSTRAIN_MAX, 0.0);
		}
		if (Math.abs((Double) previous.get(MicroplaneConstModelOzboltPTV.DEVSTRAIN_MIN)) != 0.0 && Math.abs((Double) previous.get(MicroplaneConstModelOzboltPTV.DEVSTRAIN_MIN)) < 1.0e-15) {
			previous.put(MicroplaneConstModelOzboltPTV.DEVSTRAIN_MIN, 0.0);
		}
			if ((ed * dEd >= 0.0) && ((ed - (Double) previous.get(MicroplaneConstModelOzboltPTV.DEVSTRAIN_MAX)) * (ed - (Double) previous.get(MicroplaneConstModelOzboltPTV.DEVSTRAIN_MIN)) >= 0.0)) {

				devStress = ((MicroplaneDamageMaterial) mat).getEdo() * ed * ((MicroplaneDamageMaterial) mat).devDamage(0.0, ed);				
				
			} else {
				// tension
				if (ed > 0.0) {
					devStress = (Double) previous.get(MicroplaneConstModelOzboltPTV.STRESS_DEVSTRAIN_MAX) -  ((MicroplaneDamageMaterial) mat).getEdo() * ((Double) previous.get(MicroplaneConstModelOzboltPTV.DEVSTRAIN_MAX) - ed);
					if (devStress < 0.0) {
						double h = (Double) previous.get(MicroplaneConstModelOzboltPTV.DEVSTRAIN_MAX) - ((Double) previous.get(MicroplaneConstModelOzboltPTV.STRESS_DEVSTRAIN_MAX) / ((MicroplaneDamageMaterial) mat).getEdo());
						double c = Math.pow(Math.abs(ed - h) / ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.A2), ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.P2));
						if (c > tol) {
							c = tol;
						}
						devStress = ((MicroplaneDamageMaterial) mat).getEdo() * (ed - h) * Math.exp(-c);
					}
				}
				// compression
				if (ed < 0.0) {
					devStress = (Double) previous.get(MicroplaneConstModelOzboltPTV.STRESS_DEVSTRAIN_MIN) -  ((MicroplaneDamageMaterial) mat).getEdo() * ((Double) previous.get(MicroplaneConstModelOzboltPTV.DEVSTRAIN_MIN) - ed);
					if (devStress > 0.0) {
						double h = (Double) previous.get(MicroplaneConstModelOzboltPTV.DEVSTRAIN_MIN) - ((Double) previous.get(MicroplaneConstModelOzboltPTV.STRESS_DEVSTRAIN_MIN) / ((MicroplaneDamageMaterial) mat).getEdo());
						double c = Math.pow(Math.abs(ed - h) / ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.A1), ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.P1));
						if (c > tol) {
							c = tol;
						}
						devStress = ((MicroplaneDamageMaterial) mat).getEdo() * (ed - h) * Math.exp(-c);
					}
				}
		
			}
	
		return devStress;
	}

	/** 
	 * Returns the vector that contains the deviatoric stress and the constitutive module tangent deviatoric.
	 * @param mat  The material.
	 * @param am The analysis model.
	 * @param cv  The map with the constitutive variables
	 * @param previous  The map with the previous constitutive variables
	 * @return The vector that contains the deviatoric stress and the constitutive module tangent deviatoric.
	 */
	public double checkDevModulusLoading(Material mat, ContinuousPointModel am, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		double edTan = 0.0;
		double tol = 700;
		double ed = ((IVector) cv.get(MicroplaneConstModelOzboltPTV.STRAINS)).getElement(1);
		double dEd = ((IVector) cv.get(MicroplaneConstModelOzboltPTV.INC_STRAINS)).getElement(1);
	
		if (Math.abs((Double) previous.get(MicroplaneConstModelOzboltPTV.DEVSTRAIN_MAX)) != 0.0 && Math.abs((Double) previous.get(MicroplaneConstModelOzboltPTV.DEVSTRAIN_MAX)) < 1.0e-15) {
			previous.put(MicroplaneConstModelOzboltPTV.DEVSTRAIN_MAX, 0.0);
		}
		if (Math.abs((Double) previous.get(MicroplaneConstModelOzboltPTV.DEVSTRAIN_MIN)) != 0.0 && Math.abs((Double) previous.get(MicroplaneConstModelOzboltPTV.DEVSTRAIN_MIN)) < 1.0e-15) {
			previous.put(MicroplaneConstModelOzboltPTV.DEVSTRAIN_MIN, 0.0);
		}
		if ((ed * dEd >= 0.0) && ((ed - (Double) previous.get(MicroplaneConstModelOzboltPTV.DEVSTRAIN_MAX)) * (ed - (Double) previous.get(MicroplaneConstModelOzboltPTV.DEVSTRAIN_MIN)) >= 0.0)) {
		
			edTan = ((MicroplaneDamageMaterial) mat).getEdo() * ((MicroplaneDamageMaterial) mat).devDamageGrad(0.0, ed);
		} else {
			// tension
			if (ed > 0.0) {
				edTan = ((MicroplaneDamageMaterial) mat).getEdo();
				double devStress = (Double) previous.get(MicroplaneConstModelOzboltPTV.STRESS_DEVSTRAIN_MAX) -  ((MicroplaneDamageMaterial) mat).getEdo() * ((Double) previous.get(MicroplaneConstModelOzboltPTV.DEVSTRAIN_MAX) - ed);
				if (devStress < 0.0) {
					double h = (Double) previous.get(MicroplaneConstModelOzboltPTV.DEVSTRAIN_MAX) - ((Double) previous.get(MicroplaneConstModelOzboltPTV.STRESS_DEVSTRAIN_MAX) / ((MicroplaneDamageMaterial) mat).getEdo());
					double c = Math.pow(Math.abs(ed - h) / ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.A2), ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.P2));
					if (c > tol) {
						c = tol;
					}
					edTan = ((MicroplaneDamageMaterial) mat).getEdo() * Math.exp(-c) - ((MicroplaneDamageMaterial) mat).getEdo() * ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.P2) * c * Math.exp(-c);
				}
			}
			// compression
			if (ed < 0.0) {
				edTan = ((MicroplaneDamageMaterial) mat).getEdo();
				double devStress = (Double) previous.get(MicroplaneConstModelOzboltPTV.STRESS_DEVSTRAIN_MIN) -  ((MicroplaneDamageMaterial) mat).getEdo() * ((Double) previous.get(MicroplaneConstModelOzboltPTV.DEVSTRAIN_MIN) - ed);
				if (devStress > 0.0) {
					double h = (Double) previous.get(MicroplaneConstModelOzboltPTV.DEVSTRAIN_MIN) - ((Double) previous.get(MicroplaneConstModelOzboltPTV.STRESS_DEVSTRAIN_MIN) / ((MicroplaneDamageMaterial) mat).getEdo());
					double c = Math.pow(Math.abs(ed - h) / ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.A1), ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.P1));
					if (c > tol) {
						c = tol;
					}
					edTan = ((MicroplaneDamageMaterial) mat).getEdo() * Math.exp(-c) - ((MicroplaneDamageMaterial) mat).getEdo() * ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.P1) * c * Math.exp(-c);
				}
			}

		}
	
		return edTan;
	}


	/** 
	 * Returns the vector that contains the stress and the constitutive module tangent correspondent to tangential component M.
	 * @param mat  The material.
	 * @param am The analysis model.
	 * @param cv  The map with the constitutive variables
	 * @param previous  The map with the previous constitutive variables
	 * @return The vector that contains the stress and the constitutive module tangent correspondent to tangential component M.
	 */
	public double checkCompMStressLoading(Material mat, ContinuousPointModel am, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		double tanCompMStress = 0.0;
		double tol = 700;
		double a3;
		double ev = ((IVector) cv.get(MicroplaneConstModelOzboltPTV.STRAINS)).getElement(0);
		if (ev < 0.0) {
			a3 = ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.A30) - ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.KA) * ev;
		} else {
			a3 = ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.A30);
		}
		double eM = ((IVector) cv.get(MicroplaneConstModelOzboltPTV.STRAINS)).getElement(2);
		double deM = ((IVector) cv.get(MicroplaneConstModelOzboltPTV.INC_STRAINS)).getElement(2);
	
		if (Math.abs((Double) previous.get(MicroplaneConstModelOzboltPTV.STRAIN_M_MAX)) != 0.0 && Math.abs((Double) previous.get(MicroplaneConstModelOzboltPTV.STRAIN_M_MAX)) < 1.0e-15) {
			previous.put(MicroplaneConstModelOzboltPTV.STRAIN_M_MAX, 0.0);
		}
		if (Math.abs((Double) previous.get(MicroplaneConstModelOzboltPTV.STRAIN_M_MIN)) != 0.0 && Math.abs((Double) previous.get(MicroplaneConstModelOzboltPTV.STRAIN_M_MIN)) < 1.0e-15) {
			previous.put(MicroplaneConstModelOzboltPTV.STRAIN_M_MIN, 0.0);
		}
			if ((eM * deM >= 0.0) && ((eM - (Double) previous.get(MicroplaneConstModelOzboltPTV.STRAIN_M_MAX)) * (eM - (Double) previous.get(MicroplaneConstModelOzboltPTV.STRAIN_M_MIN)) >= 0.0)) {
				tanCompMStress = ((MicroplaneDamageMaterial) mat).getEto().getElement(0, 0) * eM * ((MicroplaneDamageMaterial) mat).tanDamage(eM, a3);
		
			} else {
				// tension
				if (eM > 0.0) {
					tanCompMStress = (Double) previous.get(MicroplaneConstModelOzboltPTV.STRESS_MSTRAIN_MAX) -  ((MicroplaneDamageMaterial) mat).getEto().getElement(0, 0) * ((Double) previous.get(MicroplaneConstModelOzboltPTV.STRAIN_M_MAX) - eM);
					if (tanCompMStress < 0.0) {
						double h = (Double) previous.get(MicroplaneConstModelOzboltPTV.STRAIN_M_MAX) - ((Double) previous.get(MicroplaneConstModelOzboltPTV.STRESS_MSTRAIN_MAX) / ((MicroplaneDamageMaterial) mat).getEto().getElement(0, 0));
						double c = Math.pow(Math.abs(eM - h) / a3, ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.P3));
						if (c > tol) {
							c = tol;
						}
						tanCompMStress = ((MicroplaneDamageMaterial) mat).getEto().getElement(0, 0) * (eM - h) * Math.exp(-c);
					}
				}
				// compression
				if (eM < 0.0) {
					tanCompMStress = (Double) previous.get(MicroplaneConstModelOzboltPTV.STRESS_MSTRAIN_MIN) -  ((MicroplaneDamageMaterial) mat).getEto().getElement(0, 0) * ((Double) previous.get(MicroplaneConstModelOzboltPTV.STRAIN_M_MIN) - eM);
					if (tanCompMStress > 0.0) {
						double h = (Double) previous.get(MicroplaneConstModelOzboltPTV.STRAIN_M_MIN) - ((Double) previous.get(MicroplaneConstModelOzboltPTV.STRESS_MSTRAIN_MIN) / ((MicroplaneDamageMaterial) mat).getEto().getElement(0, 0));
						double c = Math.pow(Math.abs(eM - h) / a3, ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.P3));
						if (c > tol) {
							c = tol;
						}
						tanCompMStress = ((MicroplaneDamageMaterial) mat).getEto().getElement(0, 0) * (eM - h) * Math.exp(-c);
					}
				}
		
			}

		return tanCompMStress;
	}

	/** 
	 * Returns the vector that contains the stress and the constitutive module tangent correspondent to tangential component M.
	 * @param mat  The material.
	 * @param am The analysis model.
	 * @param cv  The map with the constitutive variables
	 * @param previous  The map with the previous constitutive variables
	 * @return The vector that contains the stress and the constitutive module tangent correspondent to tangential component M.
	 */
	public double checkCompMModulusLoading(Material mat, ContinuousPointModel am, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		double eMTan = 0.0;
		double tol = 700;
		double a3;
		double ev = ((IVector) cv.get(MicroplaneConstModelOzboltPTV.STRAINS)).getElement(0);
		if (ev < 0.0) {
			a3 = ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.A30) - ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.KA) * ev;
		} else {
			a3 = ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.A30);
		}
		double eM = ((IVector) cv.get(MicroplaneConstModelOzboltPTV.STRAINS)).getElement(2);
		double deM = ((IVector) cv.get(MicroplaneConstModelOzboltPTV.INC_STRAINS)).getElement(2);
	
		if (Math.abs((Double) previous.get(MicroplaneConstModelOzboltPTV.STRAIN_M_MAX)) != 0.0 && Math.abs((Double) previous.get(MicroplaneConstModelOzboltPTV.STRAIN_M_MAX)) < 1.0e-15) {
			previous.put(MicroplaneConstModelOzboltPTV.STRAIN_M_MAX, 0.0);
		}
		if (Math.abs((Double) previous.get(MicroplaneConstModelOzboltPTV.STRAIN_M_MIN)) != 0.0 && Math.abs((Double) previous.get(MicroplaneConstModelOzboltPTV.STRAIN_M_MIN)) < 1.0e-15) {
			previous.put(MicroplaneConstModelOzboltPTV.STRAIN_M_MIN, 0.0);
		}
		if ((eM * deM >= 0.0) && ((eM - (Double) previous.get(MicroplaneConstModelOzboltPTV.STRAIN_M_MAX)) * (eM - (Double) previous.get(MicroplaneConstModelOzboltPTV.STRAIN_M_MIN)) >= 0.0)) {
		
			eMTan = ((MicroplaneDamageMaterial) mat).getEto().getElement(0, 0) * ((MicroplaneDamageMaterial) mat).shearDamageGrad(eM, a3);
		} else {
			// tension
			if (eM > 0.0) {
				eMTan = ((MicroplaneDamageMaterial) mat).getEto().getElement(0, 0);
				double tanCompMStress = (Double) previous.get(MicroplaneConstModelOzboltPTV.STRESS_MSTRAIN_MAX) -  ((MicroplaneDamageMaterial) mat).getEto().getElement(0, 0) * ((Double) previous.get(MicroplaneConstModelOzboltPTV.STRAIN_M_MAX) - eM);
				if (tanCompMStress < 0.0) {
					double h = (Double) previous.get(MicroplaneConstModelOzboltPTV.STRAIN_M_MAX) - ((Double) previous.get(MicroplaneConstModelOzboltPTV.STRESS_MSTRAIN_MAX) / ((MicroplaneDamageMaterial) mat).getEto().getElement(0, 0));
					double c = Math.pow(Math.abs(eM - h) / a3, ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.P3));
					if (c > tol) {
						c = tol;
					}
					eMTan = ((MicroplaneDamageMaterial) mat).getEto().getElement(0, 0) * Math.exp(-c) - ((MicroplaneDamageMaterial) mat).getEto().getElement(0, 0) * ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.P3) * c * Math.exp(-c);
				}
			}
			// compression
			if (eM < 0.0) {
				eMTan = ((MicroplaneDamageMaterial) mat).getEto().getElement(0, 0);
				double tanCompMStress = (Double) previous.get(MicroplaneConstModelOzboltPTV.STRESS_MSTRAIN_MIN) -  ((MicroplaneDamageMaterial) mat).getEto().getElement(0, 0) * ((Double) previous.get(MicroplaneConstModelOzboltPTV.STRAIN_M_MIN) - eM);
				if (tanCompMStress > 0.0) {
					double h = (Double) previous.get(MicroplaneConstModelOzboltPTV.STRAIN_M_MIN) - ((Double) previous.get(MicroplaneConstModelOzboltPTV.STRESS_MSTRAIN_MIN) / ((MicroplaneDamageMaterial) mat).getEto().getElement(0, 0));
					double c = Math.pow(Math.abs(eM - h) / a3, ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.P3));
					if (c > tol) {
						c = tol;
					}
					eMTan = ((MicroplaneDamageMaterial) mat).getEto().getElement(0, 0) * Math.exp(-c) - ((MicroplaneDamageMaterial) mat).getEto().getElement(0, 0) * ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.P3) * c * Math.exp(-c);
				}
			}
		}

		return eMTan;
	}

	/** 
	 * Returns the vector that contains the stress and the constitutive module tangent correspondent to tangential component L.
	 * @param mat  The material.
	 * @param am The analysis model.
	 * @param cv  The map with the constitutive variables
	 * @param previous  The map with the previous constitutive variables
	 * @return The vector that contains the stress and the constitutive module tangent correspondent to tangential component L.
	 */
	public double checkCompLStressLoading(Material mat, ContinuousPointModel am, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		double tanCompLStress = 0.0;
		double tol = 700;
		double a3;
		double ev = ((IVector) cv.get(MicroplaneConstModelOzboltPTV.STRAINS)).getElement(0);
		if (ev < 0.0) {
			a3 = ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.A30) - ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.KA) * ev;
		} else {
			a3 = ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.A30);
		}
		double eL = ((IVector) cv.get(MicroplaneConstModelOzboltPTV.STRAINS)).getElement(3);
		double deL = ((IVector) cv.get(MicroplaneConstModelOzboltPTV.INC_STRAINS)).getElement(3);
	
		if (Math.abs((Double) previous.get(MicroplaneConstModelOzboltPTV.STRAIN_L_MAX)) != 0.0 && Math.abs((Double) previous.get(MicroplaneConstModelOzboltPTV.STRAIN_L_MAX)) < 1.0e-15) {
			previous.put(MicroplaneConstModelOzboltPTV.STRAIN_L_MAX, 0.0);
		}
		if (Math.abs((Double) previous.get(MicroplaneConstModelOzboltPTV.STRAIN_L_MIN)) != 0.0 && Math.abs((Double) previous.get(MicroplaneConstModelOzboltPTV.STRAIN_L_MIN)) < 1.0e-15) {
			previous.put(MicroplaneConstModelOzboltPTV.STRAIN_L_MIN, 0.0);
		}
			if ((eL * deL >= 0.0) && ((eL - (Double) previous.get(MicroplaneConstModelOzboltPTV.STRAIN_L_MAX)) * (eL - (Double) previous.get(MicroplaneConstModelOzboltPTV.STRAIN_L_MIN)) >= 0.0)) {

				tanCompLStress = ((MicroplaneDamageMaterial) mat).getEto().getElement(0, 0) * eL * ((MicroplaneDamageMaterial) mat).tanDamage(eL, a3);
			
			} else {
				// tension
				if (eL > 0.0) {
					tanCompLStress = (Double) previous.get(MicroplaneConstModelOzboltPTV.STRESS_LSTRAIN_MAX) -  ((MicroplaneDamageMaterial) mat).getEto().getElement(0, 0) * ((Double) previous.get(MicroplaneConstModelOzboltPTV.STRAIN_L_MAX) - eL);
					if (tanCompLStress < 0.0) {
						double h = (Double) previous.get(MicroplaneConstModelOzboltPTV.STRAIN_L_MAX) - ((Double) previous.get(MicroplaneConstModelOzboltPTV.STRESS_LSTRAIN_MAX) / ((MicroplaneDamageMaterial) mat).getEto().getElement(0, 0));
						double c = Math.pow(Math.abs(eL - h) / a3, ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.P3));
						if (c > tol) {
							c = tol;
						}
						tanCompLStress = ((MicroplaneDamageMaterial) mat).getEto().getElement(0, 0) * (eL - h) * Math.exp(-c);
					}
				}
				// compression
				if (eL < 0.0) {
					tanCompLStress = (Double) previous.get(MicroplaneConstModelOzboltPTV.STRESS_LSTRAIN_MIN) -  ((MicroplaneDamageMaterial) mat).getEto().getElement(0, 0) * ((Double) previous.get(MicroplaneConstModelOzboltPTV.STRAIN_L_MIN) - eL);
					if (tanCompLStress > 0.0) {
						double h = (Double) previous.get(MicroplaneConstModelOzboltPTV.STRAIN_L_MIN) - ((Double) previous.get(MicroplaneConstModelOzboltPTV.STRESS_LSTRAIN_MIN) / ((MicroplaneDamageMaterial) mat).getEto().getElement(0, 0));
						double c = Math.pow(Math.abs(eL - h) / a3, ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.P3));
						if (c > tol) {
							c = tol;
						}
						tanCompLStress = ((MicroplaneDamageMaterial) mat).getEto().getElement(0, 0) * (eL - h) * Math.exp(-c);
					}
				}
			
			}

		return tanCompLStress;
	}

	/** 
	 * Returns the vector that contains the stress and the constitutive module tangent correspondent to tangential component L.
	 * @param mat  The material.
	 * @param am The analysis model.
	 * @param cv  The map with the constitutive variables
	 * @param previous  The map with the previous constitutive variables
	 * @return The vector that contains the stress and the constitutive module tangent correspondent to tangential component L.
	 */
	public double checkCompLModulusLoading(Material mat, ContinuousPointModel am, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		double eLTan = 0.0;
		double tol = 700;
		double a3;
		double ev = ((IVector) cv.get(MicroplaneConstModelOzboltPTV.STRAINS)).getElement(0);
		if (ev < 0.0) {
			a3 = ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.A30) - ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.KA) * ev;
		} else {
			a3 = ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.A30);
		}
		double eL = ((IVector) cv.get(MicroplaneConstModelOzboltPTV.STRAINS)).getElement(3);
		double deL = ((IVector) cv.get(MicroplaneConstModelOzboltPTV.INC_STRAINS)).getElement(3);
		
		if (Math.abs((Double) previous.get(MicroplaneConstModelOzboltPTV.STRAIN_L_MAX)) != 0.0 && Math.abs((Double) previous.get(MicroplaneConstModelOzboltPTV.STRAIN_L_MAX)) < 1.0e-15) {
			previous.put(MicroplaneConstModelOzboltPTV.STRAIN_L_MAX, 0.0);
		}
		if (Math.abs((Double) previous.get(MicroplaneConstModelOzboltPTV.STRAIN_L_MIN)) != 0.0 && Math.abs((Double) previous.get(MicroplaneConstModelOzboltPTV.STRAIN_L_MIN)) < 1.0e-15) {
			previous.put(MicroplaneConstModelOzboltPTV.STRAIN_L_MIN, 0.0);
		}
		if ((eL * deL >= 0.0) && ((eL - (Double) previous.get(MicroplaneConstModelOzboltPTV.STRAIN_L_MAX)) * (eL - (Double) previous.get(MicroplaneConstModelOzboltPTV.STRAIN_L_MIN)) >= 0.0)) {
		
			eLTan = ((MicroplaneDamageMaterial) mat).getEto().getElement(0, 0) * ((MicroplaneDamageMaterial) mat).shearDamageGrad(eL, a3);
		} else {
			// tension
			if (eL > 0.0) {
				eLTan = ((MicroplaneDamageMaterial) mat).getEto().getElement(0, 0);
				double tanCompLStress = (Double) previous.get(MicroplaneConstModelOzboltPTV.STRESS_LSTRAIN_MAX) -  ((MicroplaneDamageMaterial) mat).getEto().getElement(0, 0) * ((Double) previous.get(MicroplaneConstModelOzboltPTV.STRAIN_L_MAX) - eL);
				if (tanCompLStress < 0.0) {
					double h = (Double) previous.get(MicroplaneConstModelOzboltPTV.STRAIN_L_MAX) - ((Double) previous.get(MicroplaneConstModelOzboltPTV.STRESS_LSTRAIN_MAX) / ((MicroplaneDamageMaterial) mat).getEto().getElement(0, 0));
					double c = Math.pow(Math.abs(eL - h) / a3, ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.P3));
					if (c > tol) {
						c = tol;
					}
					eLTan = ((MicroplaneDamageMaterial) mat).getEto().getElement(0, 0) * Math.exp(-c) - ((MicroplaneDamageMaterial) mat).getEto().getElement(0, 0) * ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.P3) * c * Math.exp(-c);
				}
			}
			// compression
			if (eL < 0.0) {
				eLTan = ((MicroplaneDamageMaterial) mat).getEto().getElement(0, 0);
				double tanCompLStress = (Double) previous.get(MicroplaneConstModelOzboltPTV.STRESS_LSTRAIN_MIN) -  ((MicroplaneDamageMaterial) mat).getEto().getElement(0, 0) * ((Double) previous.get(MicroplaneConstModelOzboltPTV.STRAIN_L_MIN) - eL);
				if (tanCompLStress > 0.0) {
					double h = (Double) previous.get(MicroplaneConstModelOzboltPTV.STRAIN_L_MIN) - ((Double) previous.get(MicroplaneConstModelOzboltPTV.STRESS_LSTRAIN_MIN) / ((MicroplaneDamageMaterial) mat).getEto().getElement(0, 0));
					double c = Math.pow(Math.abs(eL - h) / a3, ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.P3));
					if (c > tol) {
						c = tol;
					}
					eLTan = ((MicroplaneDamageMaterial) mat).getEto().getElement(0, 0) * Math.exp(-c) - ((MicroplaneDamageMaterial) mat).getEto().getElement(0, 0) * ((MicroplaneDamageMaterial) mat).getMaterialValues(MicroplaneMaterial.P3) * c * Math.exp(-c);
				}
			}

		}

		return eLTan;
	}
}
