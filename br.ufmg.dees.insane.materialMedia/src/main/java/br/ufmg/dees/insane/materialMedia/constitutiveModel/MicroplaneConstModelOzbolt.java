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
import br.ufmg.dees.insane.continuousPointModel.MicroplanePointOzbolt;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.MicroplaneMaterial;
import br.ufmg.dees.insane.materialMedia.material.Ozbolt;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/** A class representing a MicroplaneConstModel.
 * @author Jamile Fuina
 * 30/01/2007
 */
public class MicroplaneConstModelOzbolt extends MicroplaneConstModel {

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

	/** The volumetric tangent modulu.*/ 
	public static final String EVTAN = "EVTAN";

	/** The deviatoric tangent modulu.*/ 
	public static final String EDTAN = "EDTAN";

	/** The shear tangent modulu of the component M.*/ 
	public static final String EMTAN = "EMTAN";

	/** The shear tangent modulu of the component L.*/ 
	public static final String ELTAN = "ELTAN";
	
	/** The tolerance used to verify zeros.*/ 
//	private final double zero = 1.0e-14; 
	
	/**Constructs this Constitutive Model.*/
	public MicroplaneConstModelOzbolt() {

	}

	/** {@inheritDoc} */
	public String getLabel() {
		return "MicroplaneConstModelOzbolt";
	}

	/** {@inheritDoc} */
	public void check(ContinuousPointModel am) throws ContinuousPointModelNotValid {
		if (!(am instanceof MicroplanePointOzbolt)) {
			throw new ContinuousPointModelNotValid(this.getLabel() + " and " + am.getLabel());
		}
	}

	/** {@inheritDoc} */
	public void check(Material mat) throws MaterialNotValid {
		if (!(mat instanceof Ozbolt)) {
			throw new MaterialNotValid(this.getLabel() + " and " + mat.getClass());
		}
	}

	/** {@inheritDoc} */
	public IVector mountDualInternalVariableVector(IVector et, ContinuousPointModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		this.check(am, mat);
		IVector stressMicroplane = new IVector(4);
		this.checkVolLoading(mat, am, cv, previous);
		this.checkDevLoading(mat, am, cv, previous);
		this.checkCompMLoading(mat, am, cv, previous);
		this.checkCompLLoading(mat, am, cv, previous);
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
		/*
		ct.setElement(0, 0, (devGrad * (n1 * n1 * n1 * n1) + (1.0 / 3.0) * n1 * n1 * (volGrad - devGrad) + (m1 * m1 * n1 * n1) * tanMGrad + (k1 * k1 * n1 * n1) * tanLGrad));
		ct.setElement(1, 1, (devGrad * (n2 * n2 * n2 * n2) + (1.0 / 3.0) * n2 * n2 * (volGrad - devGrad) + (m2 * m2 * n2 * n2) * tanMGrad + (k2 * k2 * n2 * n2) * tanLGrad));
		ct.setElement(2, 2, (devGrad * (n3 * n3 * n3 * n3) + (1.0 / 3.0) * n3 * n3 * (volGrad - devGrad) + (m3 * m3 * n3 * n3) * tanMGrad + (k3 * k3 * n3 * n3) * tanLGrad));
		ct.setElement(3, 3, (devGrad * (n1 * n1 * n2 * n2) + (m1 * n2 + m2 * n1) * (m1 * n2 + m2 * n1) * (tanMGrad / 4.0) + (k1 * n2 + k2 * n1) * (k1 * n2 + k2 * n1) * (tanLGrad / 4.0)));
		ct.setElement(4, 4, (devGrad * (n1 * n1 * n3 * n3) + (m1 * n3 + m3 * n1) * (m1 * n3 + m3 * n1) * (tanMGrad / 4.0) + (k1 * n3 + k3 * n1) * (k1 * n3 + k3 * n1) * (tanLGrad / 4.0)));
		ct.setElement(5, 5, (devGrad * (n2 * n2 * n3 * n3) + (m2 * n3 + m3 * n2) * (m2 * n3 + m3 * n2) * (tanMGrad / 4.0) + (k2 * n3 + k3 * n2) * (k2 * n3 + k3 * n2) * (tanLGrad / 4.0)));
		ct.setElement(0, 1, (devGrad * (n1 * n1 * n2 * n2) + (1.0 / 3.0) * (n1 * n1) * (volGrad - devGrad) + (m1 * m2 * n1 * n2) * tanMGrad + (k1 * k2 * n1 * n2) * tanLGrad));
		ct.setElement(1, 0, (devGrad * (n1 * n1 * n2 * n2) + (1.0 / 3.0) * (n2 * n2) * (volGrad - devGrad) + (m1 * m2 * n1 * n2) * tanMGrad + (k1 * k2 * n1 * n2) * tanLGrad));
		ct.setElement(0, 2, (devGrad * (n3 * n3 * n1 * n1) + (1.0 / 3.0) * (n1 * n1) * (volGrad - devGrad) + (m3 * m1 * n3 * n1) * tanMGrad + (k3 * k1 * n3 * n1) * tanLGrad));
		ct.setElement(2, 0, (devGrad * (n3 * n3 * n1 * n1) + (1.0 / 3.0) * (n3 * n3) * (volGrad - devGrad) + (m3 * m1 * n3 * n1) * tanMGrad + (k3 * k1 * n3 * n1) * tanLGrad));
		ct.setElement(0, 3, (devGrad * (n1 * n1 * n1 * n2) + (m1 * n2 + m2 * n1) * (2.0 * m1 * n1) * (tanMGrad / 4.0) + (k1 * n2 + k2 * n1) * (2.0 * k1 * n1) * (tanLGrad / 4.0)));
		ct.setElement(3, 0, (devGrad * (n1 * n1 * n1 * n2) + (1.0 / 3.0) * (n1 * n2) * (volGrad - devGrad) + (m1 * n2 + m2 * n1) * (2.0 * m1 * n1) * (tanMGrad / 4.0) + (k1 * n2 + k2 * n1) * (2.0 * k1 * n1) * (tanLGrad / 4.0)));
		ct.setElement(0, 4, (devGrad * (n1 * n1 * n1 * n3) + (m1 * n3 + m3 * n1) * (2.0 * m1 * n1) * (tanMGrad / 4.0) + (k1 * n3 + k3 * n1) * (2.0 * k1 * n1) * (tanLGrad / 4.0)));
		ct.setElement(4, 0, (devGrad * (n1 * n1 * n1 * n3) + (1.0 / 3.0) * (n1 * n3) * (volGrad - devGrad) + (m1 * n3 + m3 * n1) * (2.0 * m1 * n1) * (tanMGrad / 4.0) + (k1 * n3 + k3 * n1) * (2.0 * k1 * n1) * (tanLGrad / 4.0)));
		ct.setElement(0, 5, (devGrad * (n1 * n1 * n2 * n3) + (m2 * n3 + m3 * n2) * (2.0 * m1 * n1) * (tanMGrad / 4.0) + (k2 * n3 + k3 * n2) * (2.0 * k1 * n1) * (tanLGrad / 4.0)));
		ct.setElement(5, 0, (devGrad * (n1 * n1 * n2 * n3) + (1.0 / 3.0) * (n2 * n3) * (volGrad - devGrad) + (m2 * n3 + m3 * n2) * (2.0 * m1 * n1) * (tanMGrad / 4.0) + (k2 * n3 + k3 * n2) * (2.0 * k1 * n1) * (tanLGrad / 4.0)));
		ct.setElement(1, 2, (devGrad * (n3 * n3 * n2 * n2) + (1.0 / 3.0) * (n2 * n2) * (volGrad - devGrad) + (m3 * m2 * n3 * n2) * tanMGrad + (k3 * k2 * n3 * n2) * tanLGrad));
		ct.setElement(2, 1, (devGrad * (n3 * n3 * n2 * n2) + (1.0 / 3.0) * (n3 * n3) * (volGrad - devGrad) + (m3 * m2 * n3 * n2) * tanMGrad + (k3 * k2 * n3 * n2) * tanLGrad));
		ct.setElement(1, 3, (devGrad * (n1 * n2 * n2 * n2) + (m1 * n2 + m2 * n1) * (2.0 * m2 * n2) * (tanMGrad / 4.0) + (k1 * n2 + k2 * n1) * (2.0 * k2 * n2) * (tanLGrad / 4.0)));
		ct.setElement(3, 1, (devGrad * (n1 * n2 * n2 * n2) + (1.0 / 3.0) * (n1 * n2) * (volGrad - devGrad) + (m1 * n2 + m2 * n1) * (2.0 * m2 * n2) * (tanMGrad / 4.0) + (k1 * n2 + k2 * n1) * (2.0 * k2 * n2) * (tanLGrad / 4.0)));
		ct.setElement(1, 4, (devGrad * (n1 * n2 * n2 * n3) + (m1 * n3 + m3 * n1) * (2.0 * m2 * n2) * (tanMGrad / 4.0) + (k1 * n3 + k3 * n1) * (2.0 * k2 * n2) * (tanLGrad / 4.0)));
		ct.setElement(4, 1, (devGrad * (n1 * n2 * n2 * n3) + (1.0 / 3.0) * (n1 * n3) * (volGrad - devGrad) + (m1 * n3 + m3 * n1) * (2.0 * m2 * n2) * (tanMGrad / 4.0) + (k1 * n3 + k3 * n1) * (2.0 * k2 * n2) * (tanLGrad / 4.0)));
		ct.setElement(1, 5, (devGrad * (n2 * n2 * n2 * n3) + (m2 * n3 + m3 * n2) * (2.0 * m2 * n2) * (tanMGrad / 4.0) + (k2 * n3 + k3 * n2) * (2.0 * k2 * n2) * (tanLGrad / 4.0)));
		ct.setElement(5, 1, (devGrad * (n2 * n2 * n2 * n3) + (1.0 / 3.0) * (n2 * n3) * (volGrad - devGrad) + (m2 * n3 + m3 * n2) * (2.0 * m2 * n2) * (tanMGrad / 4.0) + (k2 * n3 + k3 * n2) * (2.0 * k2 * n2) * (tanLGrad / 4.0)));
		ct.setElement(2, 3, (devGrad * (n1 * n2 * n3 * n3) + (m1 * n2 + m2 * n1) * (2.0 * m3 * n3) * (tanMGrad / 4.0) + (k1 * n2 + k2 * n1) * (2.0 * k3 * n3) * (tanLGrad / 4.0)));
		ct.setElement(3, 2, (devGrad * (n1 * n2 * n3 * n3) + (1.0 / 3.0) * (n1 * n2) * (volGrad - devGrad) + (m1 * n2 + m2 * n1) * (2.0 * m3 * n3) * (tanMGrad / 4.0) + (k1 * n2 + k2 * n1) * (2.0 * k3 * n3) * (tanLGrad / 4.0)));
		ct.setElement(2, 4, (devGrad * (n1 * n3 * n3 * n3) + (m1 * n3 + m3 * n1) * (2.0 * m3 * n3) * (tanMGrad / 4.0) + (k1 * n3 + k3 * n1) * (2.0 * k3 * n3) * (tanLGrad / 4.0)));
		ct.setElement(4, 2, (devGrad * (n1 * n3 * n3 * n3) + (1.0 / 3.0) * (n1 * n3) * (volGrad - devGrad) + (m1 * n3 + m3 * n1) * (2.0 * m3 * n3) * (tanMGrad / 4.0) + (k1 * n3 + k3 * n1) * (2.0 * k3 * n3) * (tanLGrad / 4.0)));
		ct.setElement(2, 5, (devGrad * (n2 * n3 * n3 * n3) + (m2 * n3 + m3 * n2) * (2.0 * m3 * n3) * (tanMGrad / 4.0) + (k2 * n3 + k3 * n2) * (2.0 * k3 * n3) * (tanLGrad / 4.0)));
		ct.setElement(5, 2, (devGrad * (n2 * n3 * n3 * n3) + (1.0 / 3.0) * (n2 * n3) * (volGrad - devGrad) + (m2 * n3 + m3 * n2) * (2.0 * m3 * n3) * (tanMGrad / 4.0) + (k2 * n3 + k3 * n2) * (2.0 * k3 * n3) * (tanLGrad / 4.0)));
		ct.setElement(3, 4, (devGrad * (n1 * n1 * n2 * n3) + (m1 * n3 + m3 * n1) * (m1 * n2 + m2 * n1) * (tanMGrad / 4.0) + (k1 * n3 + k3 * n1) * (k1 * n2 + k2 * n1) * (tanLGrad / 4.0)));
		ct.setElement(4, 3, (devGrad * (n1 * n1 * n2 * n3) + (m1 * n3 + m3 * n1) * (m1 * n2 + m2 * n1) * (tanMGrad / 4.0) + (k1 * n3 + k3 * n1) * (k1 * n2 + k2 * n1) * (tanLGrad / 4.0)));
		ct.setElement(3, 5, (devGrad * (n1 * n2 * n2 * n3) + (m2 * n3 + m3 * n2) * (m1 * n2 + m2 * n1) * (tanMGrad / 4.0) + (k2 * n3 + k3 * n2) * (k1 * n2 + k2 * n1) * (tanLGrad / 4.0)));
		ct.setElement(5, 3, (devGrad * (n1 * n2 * n2 * n3) + (m2 * n3 + m3 * n2) * (m1 * n2 + m2 * n1) * (tanMGrad / 4.0) + (k2 * n3 + k3 * n2) * (k1 * n2 + k2 * n1) * (tanLGrad / 4.0)));
		ct.setElement(4, 5, (devGrad * (n1 * n2 * n3 * n3) + (m2 * n3 + m3 * n2) * (m1 * n3 + m3 * n1) * (tanMGrad / 4.0) + (k2 * n3 + k3 * n2) * (k1 * n3 + k3 * n1) * (tanLGrad / 4.0)));
		ct.setElement(5, 4, (devGrad * (n1 * n2 * n3 * n3) + (m2 * n3 + m3 * n2) * (m1 * n3 + m3 * n1) * (tanMGrad / 4.0) + (k2 * n3 + k3 * n2) * (k1 * n3 + k3 * n1) * (tanLGrad / 4.0)));
		*/
		return ct;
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
		previous.put(MicroplaneConstModelOzbolt.STRAINS, new IVector(4));
		previous.put(MicroplaneConstModelOzbolt.VOLSTRAIN_MAX, new Double(0.0));
		previous.put(MicroplaneConstModelOzbolt.VOLSTRAIN_MIN, new Double(0.0));
		previous.put(MicroplaneConstModelOzbolt.STRESS_VOLSTRAIN_MAX, new Double(0.0));
		previous.put(MicroplaneConstModelOzbolt.STRESS_VOLSTRAIN_MIN, new Double(0.0));
		previous.put(MicroplaneConstModelOzbolt.DEVSTRAIN_MAX, new Double(0.0));
		previous.put(MicroplaneConstModelOzbolt.DEVSTRAIN_MIN, new Double(0.0));
		previous.put(MicroplaneConstModelOzbolt.STRESS_DEVSTRAIN_MAX, new Double(0.0));
		previous.put(MicroplaneConstModelOzbolt.STRESS_DEVSTRAIN_MIN, new Double(0.0));
		previous.put(MicroplaneConstModelOzbolt.STRAIN_L_MAX, new Double(0.0));
		previous.put(MicroplaneConstModelOzbolt.STRAIN_L_MIN, new Double(0.0));
		previous.put(MicroplaneConstModelOzbolt.STRAIN_M_MAX, new Double(0.0));
		previous.put(MicroplaneConstModelOzbolt.STRAIN_M_MIN, new Double(0.0));
		previous.put(MicroplaneConstModelOzbolt.STRESS_LSTRAIN_MAX, new Double(0.0));
		previous.put(MicroplaneConstModelOzbolt.STRESS_LSTRAIN_MIN, new Double(0.0));
		previous.put(MicroplaneConstModelOzbolt.STRESS_MSTRAIN_MAX, new Double(0.0));
		previous.put(MicroplaneConstModelOzbolt.STRESS_MSTRAIN_MIN, new Double(0.0));
		cv.put(MicroplaneConstModelOzbolt.STRAINS, new IVector(4));
		cv.put(MicroplaneConstModelOzbolt.INC_STRAINS, new IVector(4));
		cv.put(MicroplaneConstModelOzbolt.STRESS, new IVector(4));
		cv.put(MicroplaneConstModelOzbolt.NORMAL, new IVector(3));
		cv.put(MicroplaneConstModelOzbolt.K1, new Double(0.0));
		cv.put(MicroplaneConstModelOzbolt.K2, new Double(0.0));
		cv.put(MicroplaneConstModelOzbolt.K3, new Double(0.0));
		cv.put(MicroplaneConstModelOzbolt.M1, new Double(0.0));
		cv.put(MicroplaneConstModelOzbolt.M2, new Double(0.0));
		cv.put(MicroplaneConstModelOzbolt.M3, new Double(0.0));
		cv.put(MicroplaneConstModelOzbolt.EVTAN, new Double(0.0));
		cv.put(MicroplaneConstModelOzbolt.EDTAN, new Double(0.0));
		cv.put(MicroplaneConstModelOzbolt.EMTAN, new Double(0.0));
		cv.put(MicroplaneConstModelOzbolt.ELTAN, new Double(0.0));
		
	}

	/** {@inheritDoc} */
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(MicroplaneConstModelOzbolt.STRAINS, cv.get(MicroplaneConstModelOzbolt.STRAINS));
		
		if (((IVector) cv.get(MicroplaneConstModelOzbolt.STRAINS)).getElement(0) > (Double) previous.get(MicroplaneConstModelOzbolt.VOLSTRAIN_MAX)) {
			previous.put(MicroplaneConstModelOzbolt.VOLSTRAIN_MAX, ((IVector) cv.get(MicroplaneConstModelOzbolt.STRAINS)).getElement(0));
			previous.put(MicroplaneConstModelOzbolt.STRESS_VOLSTRAIN_MAX, ((IVector) cv.get(MicroplaneConstModelOzbolt.STRESS)).getElement(0));
		}
		if (((IVector) cv.get(MicroplaneConstModelOzbolt.STRAINS)).getElement(0) < (Double) previous.get(MicroplaneConstModelOzbolt.VOLSTRAIN_MIN)) {
			previous.put(MicroplaneConstModelOzbolt.VOLSTRAIN_MIN, ((IVector) cv.get(MicroplaneConstModelOzbolt.STRAINS)).getElement(0));
			previous.put(MicroplaneConstModelOzbolt.STRESS_VOLSTRAIN_MIN, ((IVector) cv.get(MicroplaneConstModelOzbolt.STRESS)).getElement(0));
		}
		if (((IVector) cv.get(MicroplaneConstModelOzbolt.STRAINS)).getElement(1) > (Double) previous.get(MicroplaneConstModelOzbolt.DEVSTRAIN_MAX)) {
			previous.put(MicroplaneConstModelOzbolt.DEVSTRAIN_MAX, ((IVector) cv.get(MicroplaneConstModelOzbolt.STRAINS)).getElement(1));
			previous.put(MicroplaneConstModelOzbolt.STRESS_DEVSTRAIN_MAX, ((IVector) cv.get(MicroplaneConstModelOzbolt.STRESS)).getElement(1));
		}
		if (((IVector) cv.get(MicroplaneConstModelOzbolt.STRAINS)).getElement(1) < (Double) previous.get(MicroplaneConstModelOzbolt.DEVSTRAIN_MIN)) {
			previous.put(MicroplaneConstModelOzbolt.DEVSTRAIN_MIN, ((IVector) cv.get(MicroplaneConstModelOzbolt.STRAINS)).getElement(1));
			previous.put(MicroplaneConstModelOzbolt.STRESS_DEVSTRAIN_MIN, ((IVector) cv.get(MicroplaneConstModelOzbolt.STRESS)).getElement(1));
		}
		if (((IVector) cv.get(MicroplaneConstModelOzbolt.STRAINS)).getElement(2) > (Double) previous.get(MicroplaneConstModelOzbolt.STRAIN_M_MAX)) {
			previous.put(MicroplaneConstModelOzbolt.STRAIN_M_MAX, ((IVector) cv.get(MicroplaneConstModelOzbolt.STRAINS)).getElement(2));
			previous.put(MicroplaneConstModelOzbolt.STRESS_MSTRAIN_MAX, ((IVector) cv.get(MicroplaneConstModelOzbolt.STRESS)).getElement(2));
		}
		if (((IVector) cv.get(MicroplaneConstModelOzbolt.STRAINS)).getElement(2) < (Double) previous.get(MicroplaneConstModelOzbolt.STRAIN_M_MIN)) {
			previous.put(MicroplaneConstModelOzbolt.STRAIN_M_MIN, ((IVector) cv.get(MicroplaneConstModelOzbolt.STRAINS)).getElement(2));
			previous.put(MicroplaneConstModelOzbolt.STRESS_MSTRAIN_MIN, ((IVector) cv.get(MicroplaneConstModelOzbolt.STRESS)).getElement(2));
		}
		if (((IVector) cv.get(MicroplaneConstModelOzbolt.STRAINS)).getElement(3) > (Double) previous.get(MicroplaneConstModelOzbolt.STRAIN_L_MAX)) {
			previous.put(MicroplaneConstModelOzbolt.STRAIN_L_MAX, ((IVector) cv.get(MicroplaneConstModelOzbolt.STRAINS)).getElement(3));
			previous.put(MicroplaneConstModelOzbolt.STRESS_LSTRAIN_MAX, ((IVector) cv.get(MicroplaneConstModelOzbolt.STRESS)).getElement(3));
		}
		if (((IVector) cv.get(MicroplaneConstModelOzbolt.STRAINS)).getElement(3) < (Double) previous.get(MicroplaneConstModelOzbolt.STRAIN_L_MIN)) {
			previous.put(MicroplaneConstModelOzbolt.STRAIN_L_MIN, ((IVector) cv.get(MicroplaneConstModelOzbolt.STRAINS)).getElement(3));
			previous.put(MicroplaneConstModelOzbolt.STRESS_LSTRAIN_MIN, ((IVector) cv.get(MicroplaneConstModelOzbolt.STRESS)).getElement(3));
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
	 * Returns the volumetric stress and the constitutive module tangent volumetric.
	 * @param mat  The material.
	 * @param am The analysis model.
	 * @param cv  The map with the constitutive variables
	 * @param previous  The map with the previous constitutive variables
	 */
	private void checkVolLoading(Material mat, ContinuousPointModel am, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		double volStress = 0.0;
		double evTan = 0.0;
		double tol = 700;
		double ev = ((IVector) cv.get(MicroplaneConstModelOzbolt.STRAINS)).getElement(0);
		double dEv = ((IVector) cv.get(MicroplaneConstModelOzbolt.INC_STRAINS)).getElement(0);
		if ((ev * dEv >= 0.0) && ((ev - (Double) previous.get(MicroplaneConstModelOzbolt.VOLSTRAIN_MAX)) * (ev - (Double) previous.get(MicroplaneConstModelOzbolt.VOLSTRAIN_MIN)) >= 0.0)) {
				volStress = ((MicroplaneMaterial) mat).getEvo() * ev * ((Ozbolt) mat).volDamage(ev);
				evTan = ((MicroplaneMaterial) mat).getEvo() * ((Ozbolt) mat).volDamageGrad(ev);
			
			} else {
				// tension
				if (ev > 0.0) {
					volStress = (Double) previous.get(MicroplaneConstModelOzbolt.STRESS_VOLSTRAIN_MAX) -  ((MicroplaneMaterial) mat).getEvo() * ((Double) previous.get(MicroplaneConstModelOzbolt.VOLSTRAIN_MAX) - ev);
					evTan = ((MicroplaneMaterial) mat).getEvo();
					if (volStress < 0.0) {
						double h = (Double) previous.get(MicroplaneConstModelOzbolt.VOLSTRAIN_MAX) - ((Double) previous.get(MicroplaneConstModelOzbolt.STRESS_VOLSTRAIN_MAX) / ((MicroplaneMaterial) mat).getEvo());
						double a1 = Math.pow(1.0 + Math.abs(ev - h) / ((MicroplaneMaterial) mat).getMaterialValues(MicroplaneMaterial.A), -((MicroplaneMaterial) mat).getMaterialValues(MicroplaneMaterial.P));
						double b1 = Math.pow(Math.abs(ev - h) / ((MicroplaneMaterial) mat).getMaterialValues(MicroplaneMaterial.B), ((MicroplaneMaterial) mat).getMaterialValues(MicroplaneMaterial.Q));
						volStress = ((MicroplaneMaterial) mat).getEvo() * (ev - h) * (a1 + b1);
						double a2 = 1.0 + Math.abs(ev - h) / ((MicroplaneMaterial) mat).getMaterialValues(MicroplaneMaterial.A);
						double b2 = Math.abs(ev - h) / ((MicroplaneMaterial) mat).getMaterialValues(MicroplaneMaterial.B);
						evTan = ((MicroplaneMaterial) mat).getEvo() * (Math.pow(a2, -((MicroplaneMaterial) mat).getMaterialValues(MicroplaneMaterial.P)) + Math.pow(b2, ((MicroplaneMaterial) mat).getMaterialValues(MicroplaneMaterial.Q)) + (ev - h) * (((MicroplaneMaterial) mat).getMaterialValues(MicroplaneMaterial.P) / ((MicroplaneMaterial) mat).getMaterialValues(MicroplaneMaterial.A)) * Math.pow(a2, -((MicroplaneMaterial) mat).getMaterialValues(MicroplaneMaterial.P) - 1.0) + ((MicroplaneMaterial) mat).getMaterialValues(MicroplaneMaterial.Q) * Math.pow(b2, ((MicroplaneMaterial) mat).getMaterialValues(MicroplaneMaterial.Q)));
					}
				}
				// compression
				if (ev < 0.0) {
					volStress = (Double) previous.get(MicroplaneConstModelOzbolt.STRESS_VOLSTRAIN_MIN) -  ((MicroplaneMaterial) mat).getEvo() * ((Double) previous.get(MicroplaneConstModelOzbolt.VOLSTRAIN_MIN) - ev);
					evTan = ((MicroplaneMaterial) mat).getEvo();
					double h = (Double) previous.get(MicroplaneConstModelOzbolt.VOLSTRAIN_MIN) - ((Double) previous.get(MicroplaneConstModelOzbolt.STRESS_VOLSTRAIN_MIN) / ((MicroplaneMaterial) mat).getEvo());
					if (volStress > 0.0) {
						double c = Math.pow(Math.abs(ev - h) / ((MicroplaneMaterial) mat).getMaterialValues(MicroplaneMaterial.A1), ((MicroplaneMaterial) mat).getMaterialValues(MicroplaneMaterial.P1));
						if (c > tol) {
							c = tol;
						}
						volStress = ((MicroplaneMaterial) mat).getEvo() * (ev - h) * Math.exp(-c);
						evTan = ((MicroplaneMaterial) mat).getEvo() * Math.exp(-c) - ((MicroplaneMaterial) mat).getEvo() * ((MicroplaneMaterial) mat).getMaterialValues(MicroplaneMaterial.P1) * c * Math.exp(-c);
					}
				}
			
			}
		((IVector) cv.get(MicroplaneConstModelOzbolt.STRESS)).setElement(0, volStress);
		cv.put(MicroplaneConstModelOzbolt.EVTAN, evTan);
	}


	/** 
	 * Returns the deviatoric stress and the constitutive module tangent deviatoric.
	 * @param mat  The material.
	 * @param am The analysis model.
	 * @param cv  The map with the constitutive variables
	 * @param previous  The map with the previous constitutive variables
	 */
	private void checkDevLoading(Material mat, ContinuousPointModel am, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		double devStress = 0.0;
		double edTan = 0.0;
		double tol = 700;
		double ed = ((IVector) cv.get(MicroplaneConstModelOzbolt.STRAINS)).getElement(1);
		double dEd = ((IVector) cv.get(MicroplaneConstModelOzbolt.INC_STRAINS)).getElement(1);
		if ((ed * dEd >= 0.0) && ((ed - (Double) previous.get(MicroplaneConstModelOzbolt.DEVSTRAIN_MAX)) * (ed - (Double) previous.get(MicroplaneConstModelOzbolt.DEVSTRAIN_MIN)) >= 0.0)) {
				devStress = ((MicroplaneMaterial) mat).getEdo() * ed * ((Ozbolt) mat).devDamage(ed);
				edTan = ((MicroplaneMaterial) mat).getEdo() * ((Ozbolt) mat).devDamageGrad(ed);
				
			} else {
				// tension
				if (ed > 0.0) {
					devStress = (Double) previous.get(MicroplaneConstModelOzbolt.STRESS_DEVSTRAIN_MAX) -  ((MicroplaneMaterial) mat).getEdo() * ((Double) previous.get(MicroplaneConstModelOzbolt.DEVSTRAIN_MAX) - ed);
					edTan = ((MicroplaneMaterial) mat).getEdo();
					if (devStress < 0.0) {
						double h = (Double) previous.get(MicroplaneConstModelOzbolt.DEVSTRAIN_MAX) - ((Double) previous.get(MicroplaneConstModelOzbolt.STRESS_DEVSTRAIN_MAX) / ((MicroplaneMaterial) mat).getEdo());
						double c = Math.pow(Math.abs(ed - h) / ((MicroplaneMaterial) mat).getMaterialValues(MicroplaneMaterial.A2), ((MicroplaneMaterial) mat).getMaterialValues(MicroplaneMaterial.P2));
						if (c > tol) {
							c = tol;
						}
						devStress = ((MicroplaneMaterial) mat).getEdo() * (ed - h) * Math.exp(-c);
						edTan = ((MicroplaneMaterial) mat).getEdo() * Math.exp(-c) - ((MicroplaneMaterial) mat).getEdo() * ((MicroplaneMaterial) mat).getMaterialValues(MicroplaneMaterial.P2) * c * Math.exp(-c);
					}
				}
				// compression
				if (ed < 0.0) {
					devStress = (Double) previous.get(MicroplaneConstModelOzbolt.STRESS_DEVSTRAIN_MIN) -  ((MicroplaneMaterial) mat).getEdo() * ((Double) previous.get(MicroplaneConstModelOzbolt.DEVSTRAIN_MIN) - ed);
					edTan = ((MicroplaneMaterial) mat).getEdo();
					double h = (Double) previous.get(MicroplaneConstModelOzbolt.DEVSTRAIN_MIN) - ((Double) previous.get(MicroplaneConstModelOzbolt.STRESS_DEVSTRAIN_MIN) / ((MicroplaneMaterial) mat).getEdo());
					if (devStress > 0.0) {
						double c = Math.pow(Math.abs(ed - h) / ((MicroplaneMaterial) mat).getMaterialValues(MicroplaneMaterial.A1), ((MicroplaneMaterial) mat).getMaterialValues(MicroplaneMaterial.P1));
						if (c > tol) {
							c = tol;
						}
						devStress = ((MicroplaneMaterial) mat).getEdo() * (ed - h) * Math.exp(-c);
						edTan = ((MicroplaneMaterial) mat).getEdo() * Math.exp(-c) - ((MicroplaneMaterial) mat).getEdo() * ((MicroplaneMaterial) mat).getMaterialValues(MicroplaneMaterial.P1) * c * Math.exp(-c);
					}
				}
			
			}
		((IVector) cv.get(MicroplaneConstModelOzbolt.STRESS)).setElement(1, devStress);
		cv.put(MicroplaneConstModelOzbolt.EDTAN, edTan);
	}

	/** 
	 * Returns the stress and the constitutive module tangent correspondent to tangential component M.
	 * @param mat  The material.
	 * @param am The analysis model.
	 * @param cv  The map with the constitutive variables
	 * @param previous  The map with the previous constitutive variables
	 */
	private void checkCompMLoading(Material mat, ContinuousPointModel am, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		double tanCompMStress = 0.0;
		double eMTan = 0.0;
		double tol = 700;
		double a3;
		double ev = ((IVector) cv.get(MicroplaneConstModelOzbolt.STRAINS)).getElement(0);
		if (ev < 0.0) {
			a3 = ((MicroplaneMaterial) mat).getMaterialValues(MicroplaneMaterial.A30) - ((MicroplaneMaterial) mat).getMaterialValues(MicroplaneMaterial.KA) * ev;
		} else {
			a3 = ((MicroplaneMaterial) mat).getMaterialValues(MicroplaneMaterial.A30);
		}
		double eM = ((IVector) cv.get(MicroplaneConstModelOzbolt.STRAINS)).getElement(2);
		double deM = ((IVector) cv.get(MicroplaneConstModelOzbolt.INC_STRAINS)).getElement(2);
		if ((eM * deM >= 0.0) && ((eM - (Double) previous.get(MicroplaneConstModelOzbolt.STRAIN_M_MAX)) * (eM - (Double) previous.get(MicroplaneConstModelOzbolt.STRAIN_M_MIN)) >= 0.0)) {
				tanCompMStress = ((MicroplaneMaterial) mat).getEto() * eM * ((Ozbolt) mat).tanDamage(eM, a3);
				eMTan = ((MicroplaneMaterial) mat).getEto() * ((Ozbolt) mat).shearDamageGrad(eM, a3);
			
			} else {
				// tension
				if (eM > 0.0) {
					tanCompMStress = (Double) previous.get(MicroplaneConstModelOzbolt.STRESS_MSTRAIN_MAX) -  ((MicroplaneMaterial) mat).getEto() * ((Double) previous.get(MicroplaneConstModelOzbolt.STRAIN_M_MAX) - eM);
					eMTan = ((MicroplaneMaterial) mat).getEto();
					if (tanCompMStress < 0.0) {
						double h = (Double) previous.get(MicroplaneConstModelOzbolt.STRAIN_M_MAX) - ((Double) previous.get(MicroplaneConstModelOzbolt.STRESS_MSTRAIN_MAX) / ((MicroplaneMaterial) mat).getEto());
						double c = Math.pow(Math.abs(eM - h) / a3, ((MicroplaneMaterial) mat).getMaterialValues(MicroplaneMaterial.P3));
						if (c > tol) {
							c = tol;
						}
						tanCompMStress = ((MicroplaneMaterial) mat).getEto() * (eM - h) * Math.exp(-c);
						eMTan = ((MicroplaneMaterial) mat).getEto() * Math.exp(-c) - ((MicroplaneMaterial) mat).getEto() * ((MicroplaneMaterial) mat).getMaterialValues(MicroplaneMaterial.P3) * c * Math.exp(-c);
					}
				}
				// compression
				if (eM < 0.0) {
					tanCompMStress = (Double) previous.get(MicroplaneConstModelOzbolt.STRESS_MSTRAIN_MIN) -  ((MicroplaneMaterial) mat).getEto() * ((Double) previous.get(MicroplaneConstModelOzbolt.STRAIN_M_MIN) - eM);
					eMTan = ((MicroplaneMaterial) mat).getEto();
					double h = (Double) previous.get(MicroplaneConstModelOzbolt.STRAIN_M_MIN) - ((Double) previous.get(MicroplaneConstModelOzbolt.STRESS_MSTRAIN_MIN) / ((MicroplaneMaterial) mat).getEto());
					if (tanCompMStress > 0.0) {
						double c = Math.pow(Math.abs(eM - h) / a3, ((MicroplaneMaterial) mat).getMaterialValues(MicroplaneMaterial.P3));
						if (c > tol) {
							c = tol;
						}
						tanCompMStress = ((MicroplaneMaterial) mat).getEto() * (eM - h) * Math.exp(-c);
						eMTan = ((MicroplaneMaterial) mat).getEto() * Math.exp(-c) - ((MicroplaneMaterial) mat).getEto() * ((MicroplaneMaterial) mat).getMaterialValues(MicroplaneMaterial.P3) * c * Math.exp(-c);
					}
				}
			
			}
		((IVector) cv.get(MicroplaneConstModelOzbolt.STRESS)).setElement(2, tanCompMStress);
		cv.put(MicroplaneConstModelOzbolt.EMTAN, eMTan);
	}

	/** 
	 * Returns the stress and the constitutive module tangent correspondent to tangential component L.
	 * @param mat  The material.
	 * @param am The analysis model.
	 * @param cv  The map with the constitutive variables
	 * @param previous  The map with the previous constitutive variables
	 */
	private void checkCompLLoading(Material mat, ContinuousPointModel am, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {

		double tanCompLStress = 0.0;
		double eLTan = 0.0;
		double tol = 700;
		double a3;
		double ev = ((IVector) cv.get(MicroplaneConstModelOzbolt.STRAINS)).getElement(0);
		if (ev < 0.0) {
			a3 = ((MicroplaneMaterial) mat).getMaterialValues(MicroplaneMaterial.A30) - ((MicroplaneMaterial) mat).getMaterialValues(MicroplaneMaterial.KA) * ev;
		} else {
			a3 = ((MicroplaneMaterial) mat).getMaterialValues(MicroplaneMaterial.A30);
		}
		double eL = ((IVector) cv.get(MicroplaneConstModelOzbolt.STRAINS)).getElement(3);
		double deL = ((IVector) cv.get(MicroplaneConstModelOzbolt.INC_STRAINS)).getElement(3);
		if ((eL * deL >= 0.0) && ((eL - (Double) previous.get(MicroplaneConstModelOzbolt.STRAIN_L_MAX)) * (eL - (Double) previous.get(MicroplaneConstModelOzbolt.STRAIN_L_MIN)) >= 0.0)) {
				tanCompLStress = ((MicroplaneMaterial) mat).getEto() * eL * ((Ozbolt) mat).tanDamage(eL, a3);
				eLTan = ((MicroplaneMaterial) mat).getEto() * ((Ozbolt) mat).shearDamageGrad(eL, a3);
				
			} else {
				//tension
				if (eL > 0.0) {
					tanCompLStress = (Double) previous.get(MicroplaneConstModelOzbolt.STRESS_LSTRAIN_MAX) -  ((MicroplaneMaterial) mat).getEto() * ((Double) previous.get(MicroplaneConstModelOzbolt.STRAIN_L_MAX) - eL);
					eLTan = ((MicroplaneMaterial) mat).getEto();
					if (tanCompLStress < 0.0) {
						double h = (Double) previous.get(MicroplaneConstModelOzbolt.STRAIN_L_MAX) - ((Double) previous.get(MicroplaneConstModelOzbolt.STRESS_LSTRAIN_MAX) / ((MicroplaneMaterial) mat).getEto());
						double c = Math.pow(Math.abs(eL - h) / a3, ((MicroplaneMaterial) mat).getMaterialValues(MicroplaneMaterial.P3));
						if (c > tol) {
							c = tol;
						}
						tanCompLStress = ((MicroplaneMaterial) mat).getEto() * (eL - h) * Math.exp(-c);
						eLTan = ((MicroplaneMaterial) mat).getEto() * Math.exp(-c) - ((MicroplaneMaterial) mat).getEto() * ((MicroplaneMaterial) mat).getMaterialValues(MicroplaneMaterial.P3) * c * Math.exp(-c);
					}
				}
				// compression
				if (eL < 0.0) {
					tanCompLStress = (Double) previous.get(MicroplaneConstModelOzbolt.STRESS_LSTRAIN_MIN) -  ((MicroplaneMaterial) mat).getEto() * ((Double) previous.get(MicroplaneConstModelOzbolt.STRAIN_L_MIN) - eL);
					eLTan = ((MicroplaneMaterial) mat).getEto();
					double h = (Double) previous.get(MicroplaneConstModelOzbolt.STRAIN_L_MIN) - ((Double) previous.get(MicroplaneConstModelOzbolt.STRESS_LSTRAIN_MIN) / ((MicroplaneMaterial) mat).getEto());
					if (tanCompLStress > 0.0) {
						double c = Math.pow(Math.abs(eL - h) / a3, ((MicroplaneMaterial) mat).getMaterialValues(MicroplaneMaterial.P3));
						if (c > tol) {
							c = tol;
						}
						tanCompLStress = ((MicroplaneMaterial) mat).getEto() * (eL - h) * Math.exp(-c);
						eLTan = ((MicroplaneMaterial) mat).getEto() * Math.exp(-c) - ((MicroplaneMaterial) mat).getEto() * ((MicroplaneMaterial) mat).getMaterialValues(MicroplaneMaterial.P3) * c * Math.exp(-c);
					}
				}
				
			}
		((IVector) cv.get(MicroplaneConstModelOzbolt.STRESS)).setElement(3, tanCompLStress);
		cv.put(MicroplaneConstModelOzbolt.ELTAN, eLTan);
	}
}
