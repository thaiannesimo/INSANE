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
import br.ufmg.dees.insane.materialMedia.materialPoint.MicroplaneMaterialPoint;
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

	/** The equivalent strain described for modified von Mises.*/ 
	public static final String EQUIVALENTSTRAIN = "EQUIVALENTSTRAIN";

	/** The damage multiplier.*/ 
	public static final String KMIC = "KMIC";

	/** The damage variable.*/ 
	public static final String DMIC = "DMIC";

	/** The damage variable that corresponds to the last stress state before initiating the unloading.*/ 
	public static final String DMIC_UNLOAD = "DMIC_UNLOAD";

	/** The value of used zero to verify the loading.*/
	private final double zero = 1.0e-6;

	/** The maximum volumetric strain.*/ 
	public static final String VOLSTRAIN_MAX = "VOLSTRAIN_MAX"; 

	/** The maximum deviatoric strain vector.*/ 
	public static final String DEVSTRAIN_MAX = "DEVSTRAIN_MAX";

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
		double volStress = 0.0;
		IVector devStress = new IVector(3);
		double ev = ((IVector) cv.get(MicroplaneConstModelLeukart.STRAINS)).getElement(0);
		IVector devStrain = new IVector(3);
		devStrain.setElement(0, ((IVector) cv.get(MicroplaneConstModelLeukart.STRAINS)).getElement(1));
		devStrain.setElement(1, ((IVector) cv.get(MicroplaneConstModelLeukart.STRAINS)).getElement(2));
		devStrain.setElement(2, ((IVector) cv.get(MicroplaneConstModelLeukart.STRAINS)).getElement(3));
		double deltaKmic = ((Double) cv.get(MicroplaneConstModelLeukart.KMIC)) - ((Double) previous.get(MicroplaneConstModelLeukart.KMIC));	
		if ((Double) cv.get(MicroplaneConstModelLeukart.EQUIVALENTSTRAIN) < mat.getMaterialValues(MicroplaneMaterial.KO)) {
			volStress = ((MicroplaneNonLinearMaterial) mat).getEvo() * ev;
			devStress.scale(((MicroplaneNonLinearMaterial) mat).getEdo(), devStrain);
		} else if (deltaKmic > 0.0) {
			volStress = (1.0 - (Double) cv.get(MicroplaneConstModelLeukart.DMIC)) * ((MicroplaneNonLinearMaterial) mat).getEvo() * ev;
			devStress.scale((1.0 - (Double) cv.get(MicroplaneConstModelLeukart.DMIC)) * ((MicroplaneNonLinearMaterial) mat).getEdo(), devStrain);
		} else if (deltaKmic <= this.zero) {
			if (((MicroplaneMaterialPoint) cv.get(MicroplaneConstModelLeukart.MICROPLANE)).getUnloadingFirst() != 1) {
				volStress = ((MicroplaneNonLinearMaterial) mat).getEvo() * (ev - (Double) cv.get(MicroplaneConstModelLeukart.DMIC_UNLOAD) * (Double) cv.get(MicroplaneConstModelLeukart.VOLSTRAIN_MAX));
				devStress.scaleAdd(-(Double) cv.get(MicroplaneConstModelLeukart.DMIC_UNLOAD), (IVector) cv.get(MicroplaneConstModelLeukart.DEVSTRAIN_MAX), devStrain);
				devStress.scale(((MicroplaneNonLinearMaterial) mat).getEdo());
			} else {
				((MicroplaneMaterialPoint) cv.get(MicroplaneConstModelLeukart.MICROPLANE)).setUnloadingFirst(0);
				cv.put(MicroplaneConstModelLeukart.DMIC_UNLOAD, previous.get(MicroplaneConstModelLeukart.DMIC));
				cv.put(MicroplaneConstModelLeukart.VOLSTRAIN_MAX, ((IVector) previous.get(MicroplaneConstModelLeukart.STRAINS)).getElement(0));
				IVector previousDevStrain = new IVector(3);
				previousDevStrain.setElement(0, ((IVector) previous.get(MicroplaneConstModelLeukart.STRAINS)).getElement(1));
				previousDevStrain.setElement(1, ((IVector) previous.get(MicroplaneConstModelLeukart.STRAINS)).getElement(2));
				previousDevStrain.setElement(2, ((IVector) previous.get(MicroplaneConstModelLeukart.STRAINS)).getElement(3));
				cv.put(MicroplaneConstModelLeukart.DEVSTRAIN_MAX, previousDevStrain);
				volStress = ((MicroplaneNonLinearMaterial) mat).getEvo() * (ev - (Double) cv.get(MicroplaneConstModelLeukart.DMIC_UNLOAD) * (Double) cv.get(MicroplaneConstModelLeukart.VOLSTRAIN_MAX));
				devStress.scaleAdd(-(Double) cv.get(MicroplaneConstModelLeukart.DMIC_UNLOAD), (IVector) cv.get(MicroplaneConstModelLeukart.DEVSTRAIN_MAX), devStrain);
				devStress.scale(((MicroplaneNonLinearMaterial) mat).getEdo());
			}

		}
		((IVector) cv.get(MicroplaneConstModelLeukart.STRESS)).setElement(0, volStress);
		((IVector) cv.get(MicroplaneConstModelLeukart.STRESS)).setElement(1, devStress.getElement(0));
		((IVector) cv.get(MicroplaneConstModelLeukart.STRESS)).setElement(2, devStress.getElement(1));
		((IVector) cv.get(MicroplaneConstModelLeukart.STRESS)).setElement(3, devStress.getElement(2));
		return ((IVector) cv.get(MicroplaneConstModelLeukart.STRESS));
	}

	/** {@inheritDoc} */
	public Tensor mountConstTan(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		this.check(am, mat);
		Tensor ct = new Tensor(4);
		Tensor cs = this.mountConstSec(am, mat, cv);
		if ((Double) cv.get(MicroplaneConstModelLeukart.EQUIVALENTSTRAIN) < mat.getMaterialValues(MicroplaneMaterial.KO) || ((IVector) cv.get(MicroplaneConstModelLeukart.STRAINS)).getElement(0) < 0.0) {
			return cs; 
		} else {
			double derived = this.derivedDamageFunction(mat, cv);
			Tensor v = ((MicroplanePointModelLeukart) am).getVolInternalVariableOperator();
			Tensor dev = ((MicroplanePointModelLeukart) am).getDevInternalVariableOperator((IVector) cv.get(MicroplaneConstModelLeukart.NORMAL));
			Tensor devStress = new Tensor(1);
			devStress.setElement(0, 0, ((IVector) cv.get(MicroplaneConstModelLeukart.STRESS)).getElement(1));
			devStress.setElement(1, 0, ((IVector) cv.get(MicroplaneConstModelLeukart.STRESS)).getElement(2));
			devStress.setElement(2, 0, ((IVector) cv.get(MicroplaneConstModelLeukart.STRESS)).getElement(3));
			Tensor aux1 = dev.ijkTransposeDOTi(devStress);	
			Tensor aux2 = (v.scale(((IVector) cv.get(MicroplaneConstModelLeukart.STRESS)).getElement(0)).add(aux1)).scale(1.0 / (1.0 - (Double) cv.get(MicroplaneConstModelLeukart.DMIC)));
			double aux3 = (3.0 * ((Leukart) mat).getK0K1()) + ((9.0 * Math.pow(((Leukart) mat).getK0K1(), 2.0) * ((IVector) cv.get(MicroplaneConstModelLeukart.STRAINS)).getElement(0)) / ((Double) cv.get(MicroplaneConstModelLeukart.EQUIVALENTSTRAIN) - 3.0 * ((Leukart) mat).getK0K1() * ((IVector) cv.get(MicroplaneConstModelLeukart.STRAINS)).getElement(0)));
			double aux4 = (3.0 * ((Leukart) mat).getK2()) / (2.0 * ((Double) cv.get(MicroplaneConstModelLeukart.EQUIVALENTSTRAIN) - 3.0 * ((Leukart) mat).getK0K1() * ((IVector) cv.get(MicroplaneConstModelLeukart.STRAINS)).getElement(0))); 
			Tensor devStrain = new Tensor(1);
			devStrain.setElement(0, 0, ((IVector) cv.get(MicroplaneConstModelLeukart.STRAINS)).getElement(1));
			devStrain.setElement(1, 0, ((IVector) cv.get(MicroplaneConstModelLeukart.STRAINS)).getElement(2));
			devStrain.setElement(2, 0, ((IVector) cv.get(MicroplaneConstModelLeukart.STRAINS)).getElement(3));
			Tensor aux5 = devStrain.iDOTijk(dev);
			Tensor aux6 = v.scale(aux3).add(aux5.scale(aux4));
			Tensor aux7 = aux2.kroneckerProduct(aux6);
			Tensor aux8 = aux7.scale(derived);
			ct = ct.sub(cs, aux8);
		}
		return ct;
	}

	/** {@inheritDoc} */
	public Tensor mountConstSec(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		this.check(am, mat);
		Tensor cs = new Tensor(4);
		Tensor v = ((MicroplanePointModelLeukart) am).getVolInternalVariableOperator();
		Tensor aux1 = (v.kroneckerProduct(v)).scale(((MicroplaneNonLinearMaterial) mat).getEvo());
		Tensor dev = ((MicroplanePointModelLeukart) am).getDevInternalVariableOperator((IVector) cv.get(MicroplaneConstModelLeukart.NORMAL));
		Tensor aux2 = (dev.ijkDOTimn(dev)).scale(((MicroplaneNonLinearMaterial) mat).getEdo());	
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
		previous.put(MicroplaneConstModelLeukart.KMIC, new Double(mat.getMaterialValues(MicroplaneMaterial.KO)));
		previous.put(MicroplaneConstModelLeukart.DMIC, new Double(0.0));
		cv.put(MicroplaneConstModelLeukart.VOLSTRAIN_MAX, new Double(0.0));
		cv.put(MicroplaneConstModelLeukart.DEVSTRAIN_MAX, new IVector(3));
		cv.put(MicroplaneConstModelLeukart.STRAINS, new IVector(4));
		cv.put(MicroplaneConstModelLeukart.INC_STRAINS, new IVector(4));
		cv.put(MicroplaneConstModelLeukart.STRESS, new IVector(4));
		cv.put(MicroplaneConstModelLeukart.NORMAL, new IVector(3));
		cv.put(MicroplaneConstModelLeukart.EQUIVALENTSTRAIN, new Double(0.0));
		cv.put(MicroplaneConstModelLeukart.KMIC, new Double(mat.getMaterialValues(MicroplaneMaterial.KO)));
		cv.put(MicroplaneConstModelLeukart.DMIC, new Double(0.0));
		cv.put(MicroplaneConstModelLeukart.DMIC_UNLOAD, new Double(0.0));
	}

	/** {@inheritDoc} */
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(MicroplaneConstModelLeukart.STRAINS, cv.get(MicroplaneConstModelLeukart.STRAINS));
		previous.put(MicroplaneConstModelLeukart.KMIC, cv.get(MicroplaneConstModelLeukart.KMIC));
		previous.put(MicroplaneConstModelLeukart.DMIC, cv.get(MicroplaneConstModelLeukart.DMIC));
	}

	/** {@inheritDoc} */
	public int getNumberOfVariables() {
		return 10;
	}

	/** {@inheritDoc} */
	public int getNumberOfPreviousVariables() {
		return 3;
	}

	/** 
	 * Returns the partial derivative of the damage loading function w.r.t. their history parameters (equivalent strain).
	 * @param mat  The material.
	 * @param cv  The map with the constitutive variables
	 * @return the partial derivative of the damage loading function w.r.t. their history parameters.
	 */
	private double derivedDamageFunction(Material mat, HashMap<Object, Object> cv) {
		double aux1 = mat.getMaterialValues(MicroplaneMaterial.KO) / ((Double) cv.get(MicroplaneConstModelLeukart.KMIC));
		double aux2 = (1.0 / ((Double) cv.get(MicroplaneConstModelLeukart.KMIC)));
		double aux3 = (mat.getMaterialValues(MicroplaneMaterial.ALFA) / ((Double) cv.get(MicroplaneConstModelLeukart.KMIC)));
		double aux4 = (aux2 + mat.getMaterialValues(MicroplaneMaterial.BETA)) * mat.getMaterialValues(MicroplaneMaterial.ALFA) * Math.exp(mat.getMaterialValues(MicroplaneMaterial.BETA) * (mat.getMaterialValues(MicroplaneMaterial.KO) - ((Double) cv.get(MicroplaneConstModelLeukart.KMIC))));
		return (aux1 * (aux2 - aux3 + aux4));
	}


}
