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
	
	/** The equivalent strain described for modified von Mises.*/ 
	public static final String EQUIVALENTSTRAIN = "EQUIVALENTSTRAIN";

	/** The damage multiplier.*/ 
	public static final String KMIC = "KMIC";
	
	/** The damage multiplier increment.*/ 
	public static final String DELTA_KMIC = "DELTA_KMIC";

	/** The damage variable.*/ 
	public static final String DMIC = "DMIC";
	
	/** The value of used zero to verify the loading.*/
	private final double zero = 1.0e-6;

	/** The maximum volumetric strain.*/ 
	public static final String VOLSTRAIN_MAX = "VOLSTRAIN_MAX"; 

	/** The first component of the maximum deviatoric strain.*/ 
	public static final String DEVSTRAIN_MAX_1 = "DEVSTRAIN_MAX_1";
	
	/** The second component of the maximum deviatoric strain.*/ 
	public static final String DEVSTRAIN_MAX_2 = "DEVSTRAIN_MAX_2";
	
	/** The third component of the maximum deviatoric strain.*/ 
	public static final String DEVSTRAIN_MAX_3 = "DEVSTRAIN_MAX_3";
	
	/** The minimum volumetric strain.*/ 
	public static final String VOLSTRAIN_MIN = "VOLSTRAIN_MIN"; 

	/** The first component of the minimum deviatoric strain.*/ 
	public static final String DEVSTRAIN_MIN_1 = "DEVSTRAIN_MIN_1";
	
	/** The second component of the minimum deviatoric strain.*/ 
	public static final String DEVSTRAIN_MIN_2 = "DEVSTRAIN_MIN_2";
	
	/** The third component of the minimum deviatoric strain.*/ 
	public static final String DEVSTRAIN_MIN_3 = "DEVSTRAIN_MIN_3";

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
		this.checkDamageLoading(mat, cv, previous);
		this.checkVolLoading(mat, cv, previous);
		this.checkDev1Loading(mat, cv, previous);
		this.checkDev2Loading(mat, cv, previous);
		this.checkDev3Loading(mat, cv, previous);
		return ((IVector) cv.get(MicroplaneConstModelLeukart.STRESS));
	}

	/** {@inheritDoc} */
	public Tensor mountConstTan(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		this.check(am, mat);
		Tensor ct = new Tensor(4);
		Tensor cs = this.mountConstSec(am, mat, cv);
		// compressao linear - tirar
		//if ((Double) cv.get(MicroplaneConstModelLeukart.EQUIVALENTSTRAIN) < mat.getMaterialValues(MicroplaneMaterial.KO) || ((IVector) cv.get(MicroplaneConstModelLeukart.STRAINS)).getElement(0) < 0.0) {
		if ((Double) cv.get(MicroplaneConstModelLeukart.EQUIVALENTSTRAIN) < mat.getMaterialValues(MicroplaneMaterial.KO)) {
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
			return ct;	
		} 
		 		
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
		previous.put(MicroplaneConstModelLeukart.VOLSTRAIN_MAX, new Double(0.0));
		previous.put(MicroplaneConstModelLeukart.DEVSTRAIN_MAX_1, new Double(0.0));
		previous.put(MicroplaneConstModelLeukart.DEVSTRAIN_MAX_2, new Double(0.0));
		previous.put(MicroplaneConstModelLeukart.DEVSTRAIN_MAX_3, new Double(0.0));
		previous.put(MicroplaneConstModelLeukart.VOLSTRAIN_MIN, new Double(0.0));
		previous.put(MicroplaneConstModelLeukart.DEVSTRAIN_MIN_1, new Double(0.0));
		previous.put(MicroplaneConstModelLeukart.DEVSTRAIN_MIN_2, new Double(0.0));
		previous.put(MicroplaneConstModelLeukart.DEVSTRAIN_MIN_3, new Double(0.0));
		cv.put(MicroplaneConstModelLeukart.STRAINS, new IVector(4));
		cv.put(MicroplaneConstModelLeukart.STRESS, new IVector(4));
		cv.put(MicroplaneConstModelLeukart.NORMAL, new IVector(3));
		cv.put(MicroplaneConstModelLeukart.EQUIVALENTSTRAIN, new Double(0.0));
		cv.put(MicroplaneConstModelLeukart.KMIC, new Double(mat.getMaterialValues(MicroplaneMaterial.KO)));
		cv.put(MicroplaneConstModelLeukart.DELTA_KMIC, new Double(0.0));
		cv.put(MicroplaneConstModelLeukart.DMIC, new Double(0.0));
	}

	/** {@inheritDoc} */
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(MicroplaneConstModelLeukart.STRAINS, cv.get(MicroplaneConstModelLeukart.STRAINS));
		previous.put(MicroplaneConstModelLeukart.KMIC, cv.get(MicroplaneConstModelLeukart.KMIC));
		previous.put(MicroplaneConstModelLeukart.DMIC, cv.get(MicroplaneConstModelLeukart.DMIC));
		if (((IVector) cv.get(MicroplaneConstModelLeukart.STRAINS)).getElement(0) > (Double) previous.get(MicroplaneConstModelLeukart.VOLSTRAIN_MAX)) {
			previous.put(MicroplaneConstModelLeukart.VOLSTRAIN_MAX, ((IVector) cv.get(MicroplaneConstModelLeukart.STRAINS)).getElement(0));
		}
		if (((IVector) cv.get(MicroplaneConstModelLeukart.STRAINS)).getElement(0) < (Double) previous.get(MicroplaneConstModelLeukart.VOLSTRAIN_MIN)) {
			previous.put(MicroplaneConstModelLeukart.VOLSTRAIN_MIN, ((IVector) cv.get(MicroplaneConstModelLeukart.STRAINS)).getElement(0));			
		}
		if (((IVector) cv.get(MicroplaneConstModelLeukart.STRAINS)).getElement(1) > (Double) previous.get(MicroplaneConstModelLeukart.DEVSTRAIN_MAX_1)) {
			previous.put(MicroplaneConstModelLeukart.DEVSTRAIN_MAX_1, ((IVector) cv.get(MicroplaneConstModelLeukart.STRAINS)).getElement(1));
		}
		if (((IVector) cv.get(MicroplaneConstModelLeukart.STRAINS)).getElement(1) < (Double) previous.get(MicroplaneConstModelLeukart.DEVSTRAIN_MIN_1)) {
			previous.put(MicroplaneConstModelLeukart.DEVSTRAIN_MIN_1, ((IVector) cv.get(MicroplaneConstModelLeukart.STRAINS)).getElement(1));			
		}
		if (((IVector) cv.get(MicroplaneConstModelLeukart.STRAINS)).getElement(2) > (Double) previous.get(MicroplaneConstModelLeukart.DEVSTRAIN_MAX_2)) {
			previous.put(MicroplaneConstModelLeukart.DEVSTRAIN_MAX_2, ((IVector) cv.get(MicroplaneConstModelLeukart.STRAINS)).getElement(2));
		}
		if (((IVector) cv.get(MicroplaneConstModelLeukart.STRAINS)).getElement(2) < (Double) previous.get(MicroplaneConstModelLeukart.DEVSTRAIN_MIN_2)) {
			previous.put(MicroplaneConstModelLeukart.DEVSTRAIN_MIN_2, ((IVector) cv.get(MicroplaneConstModelLeukart.STRAINS)).getElement(2));			
		}
		if (((IVector) cv.get(MicroplaneConstModelLeukart.STRAINS)).getElement(3) > (Double) previous.get(MicroplaneConstModelLeukart.DEVSTRAIN_MAX_3)) {
			previous.put(MicroplaneConstModelLeukart.DEVSTRAIN_MAX_3, ((IVector) cv.get(MicroplaneConstModelLeukart.STRAINS)).getElement(3));
		}
		if (((IVector) cv.get(MicroplaneConstModelLeukart.STRAINS)).getElement(3) < (Double) previous.get(MicroplaneConstModelLeukart.DEVSTRAIN_MIN_3)) {
			previous.put(MicroplaneConstModelLeukart.DEVSTRAIN_MIN_3, ((IVector) cv.get(MicroplaneConstModelLeukart.STRAINS)).getElement(3));			
		}
		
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
	
	/** 
	 * Returns the damage variable that bounds between the value zero, which corresponds to the undamaged state and the value
	 * one, which defines the complete rupture of the material.
	 * @param mat  The material.
	 * @param cv  The map with the constitutive variables
	 * @param previous  The map with the previous constitutive variables
	 */
	public void checkDamageLoading(Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		cv.put(MicroplaneConstModelLeukart.DELTA_KMIC, ((Double) cv.get(MicroplaneConstModelLeukart.KMIC)) - ((Double) previous.get(MicroplaneConstModelLeukart.KMIC)));
		// compressao linear - tirar
		//if ((Double) cv.get(MicroplaneConstModelLeukart.EQUIVALENTSTRAIN) < mat.getMaterialValues(MicroplaneMaterial.KO) || ((IVector) cv.get(MicroplaneConstModelLeukart.STRAINS)).getElement(0) < 0.0) {
		if ((Double) cv.get(MicroplaneConstModelLeukart.EQUIVALENTSTRAIN) < mat.getMaterialValues(MicroplaneMaterial.KO)) {
			cv.put(MicroplaneConstModelLeukart.DMIC, 0.0);
		} else if ((Double) cv.get(MicroplaneConstModelLeukart.DELTA_KMIC) > 0.0) {
			double aux1 = mat.getMaterialValues(MicroplaneMaterial.KO) / (Double) cv.get(MicroplaneConstModelLeukart.KMIC);
			double aux2 = mat.getMaterialValues(MicroplaneMaterial.ALFA) * Math.exp(mat.getMaterialValues(MicroplaneMaterial.BETA) * (mat.getMaterialValues(MicroplaneMaterial.KO) - (Double) cv.get(MicroplaneConstModelLeukart.KMIC)));
			cv.put(MicroplaneConstModelLeukart.DMIC, 1.0 - aux1 * (1.0 - mat.getMaterialValues(MicroplaneMaterial.ALFA) + aux2));
		} else if ((Double) cv.get(MicroplaneConstModelLeukart.DELTA_KMIC) <= this.zero) {
			cv.put(MicroplaneConstModelLeukart.DMIC, previous.get(MicroplaneConstModelLeukart.DMIC));
		}
	}
	
	/** 
	 * Returns the volumetric stress in the microplanes.
	 * @param mat  The material.
	 * @param cv  The map with the constitutive variables
	 * @param previous  The map with the previous constitutive variables
	 */
	public void checkVolLoading(Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		double volStress = 0.0;
		double ev = ((IVector) cv.get(MicroplaneConstModelLeukart.STRAINS)).getElement(0);
		// compressao linear - tirar
		//if ((Double) cv.get(MicroplaneConstModelLeukart.EQUIVALENTSTRAIN) < mat.getMaterialValues(MicroplaneMaterial.KO)  || ((IVector) cv.get(MicroplaneConstModelLeukart.STRAINS)).getElement(0) < 0.0) {
		if ((Double) cv.get(MicroplaneConstModelLeukart.EQUIVALENTSTRAIN) < mat.getMaterialValues(MicroplaneMaterial.KO)) {
			volStress = ((MicroplaneNonLinearMaterial) mat).getEvo() * ev;
		} else if ((Double) cv.get(MicroplaneConstModelLeukart.DELTA_KMIC) > 0.0) {
			volStress = (1.0 - (Double) cv.get(MicroplaneConstModelLeukart.DMIC)) * ((MicroplaneNonLinearMaterial) mat).getEvo() * ev;
		} else if ((Double) cv.get(MicroplaneConstModelLeukart.DELTA_KMIC) <= this.zero) {
			// tension
			if (ev > 0.0) {
				volStress = ((MicroplaneNonLinearMaterial) mat).getEvo() * (ev - (Double) cv.get(MicroplaneConstModelLeukart.DMIC) * (Double) previous.get(MicroplaneConstModelLeukart.VOLSTRAIN_MAX));
			}
			// compression
			if (ev < 0.0) {
				volStress = ((MicroplaneNonLinearMaterial) mat).getEvo() * (ev - (Double) cv.get(MicroplaneConstModelLeukart.DMIC) * (Double) previous.get(MicroplaneConstModelLeukart.VOLSTRAIN_MIN));
			}
		}
		((IVector) cv.get(MicroplaneConstModelLeukart.STRESS)).setElement(0, volStress);
	}
	
	/** 
	 * Returns the first component deviatoric stress in the microplanes.
	 * @param mat  The material.
	 * @param cv  The map with the constitutive variables
	 * @param previous  The map with the previous constitutive variables
	 */
	public void checkDev1Loading(Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		double devStress1 = 0.0;
		double ed1 = ((IVector) cv.get(MicroplaneConstModelLeukart.STRAINS)).getElement(1);
		// compressao linear - tirar
		//if ((Double) cv.get(MicroplaneConstModelLeukart.EQUIVALENTSTRAIN) < mat.getMaterialValues(MicroplaneMaterial.KO) || ((IVector) cv.get(MicroplaneConstModelLeukart.STRAINS)).getElement(0) < 0.0) {
		if ((Double) cv.get(MicroplaneConstModelLeukart.EQUIVALENTSTRAIN) < mat.getMaterialValues(MicroplaneMaterial.KO)) {
			devStress1 = ((MicroplaneNonLinearMaterial) mat).getEdo() * ed1;
		} else if ((Double) cv.get(MicroplaneConstModelLeukart.DELTA_KMIC) > 0.0) {
			devStress1 = (1.0 - (Double) cv.get(MicroplaneConstModelLeukart.DMIC)) * ((MicroplaneNonLinearMaterial) mat).getEdo() * ed1;
		} else if ((Double) cv.get(MicroplaneConstModelLeukart.DELTA_KMIC) <= this.zero) {
			// tension
			if (ed1 > 0.0) {
				devStress1 = ((MicroplaneNonLinearMaterial) mat).getEdo() * (ed1 - (Double) cv.get(MicroplaneConstModelLeukart.DMIC) * (Double) previous.get(MicroplaneConstModelLeukart.DEVSTRAIN_MAX_1));
			}
			// compression
			if (ed1 < 0.0) {
				devStress1 = ((MicroplaneNonLinearMaterial) mat).getEdo() * (ed1 - (Double) cv.get(MicroplaneConstModelLeukart.DMIC) * (Double) previous.get(MicroplaneConstModelLeukart.DEVSTRAIN_MIN_1));				
			}
		}
		((IVector) cv.get(MicroplaneConstModelLeukart.STRESS)).setElement(1, devStress1);
	}
	
	/** 
	 * Returns the second component deviatoric stress in the microplanes.
	 * @param mat  The material.
	 * @param cv  The map with the constitutive variables
	 * @param previous  The map with the previous constitutive variables
	 */
	public void checkDev2Loading(Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		double devStress2 = 0.0;
		double ed2 = ((IVector) cv.get(MicroplaneConstModelLeukart.STRAINS)).getElement(2);
		// compressao linear - tirar
		//if ((Double) cv.get(MicroplaneConstModelLeukart.EQUIVALENTSTRAIN) < mat.getMaterialValues(MicroplaneMaterial.KO) || ((IVector) cv.get(MicroplaneConstModelLeukart.STRAINS)).getElement(0) < 0.0) {
		if ((Double) cv.get(MicroplaneConstModelLeukart.EQUIVALENTSTRAIN) < mat.getMaterialValues(MicroplaneMaterial.KO)) {
			devStress2 = ((MicroplaneNonLinearMaterial) mat).getEdo() * ed2;
		} else if ((Double) cv.get(MicroplaneConstModelLeukart.DELTA_KMIC) > 0.0) {
			devStress2 = (1.0 - (Double) cv.get(MicroplaneConstModelLeukart.DMIC)) * ((MicroplaneNonLinearMaterial) mat).getEdo() * ed2;
		} else if ((Double) cv.get(MicroplaneConstModelLeukart.DELTA_KMIC) <= this.zero) {
			// tension
			if (ed2 > 0.0) {					
				devStress2 = ((MicroplaneNonLinearMaterial) mat).getEdo() * (ed2 - (Double) cv.get(MicroplaneConstModelLeukart.DMIC) * (Double) previous.get(MicroplaneConstModelLeukart.DEVSTRAIN_MAX_2));				
			}
			// compression
			if (ed2 < 0.0) {	
				devStress2 = ((MicroplaneNonLinearMaterial) mat).getEdo() * (ed2 - (Double) cv.get(MicroplaneConstModelLeukart.DMIC) * (Double) previous.get(MicroplaneConstModelLeukart.DEVSTRAIN_MIN_2));
			}
		}
		((IVector) cv.get(MicroplaneConstModelLeukart.STRESS)).setElement(2, devStress2);
	}
	
	/** 
	 * Returns the third component deviatoric stress in the microplanes.
	 * @param mat  The material.
	 * @param cv  The map with the constitutive variables
	 * @param previous  The map with the previous constitutive variables
	 */
	public void checkDev3Loading(Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		double devStress3 = 0.0;
		double ed3 = ((IVector) cv.get(MicroplaneConstModelLeukart.STRAINS)).getElement(3);
		// compressao linear - tirar
		//if ((Double) cv.get(MicroplaneConstModelLeukart.EQUIVALENTSTRAIN) < mat.getMaterialValues(MicroplaneMaterial.KO) || ((IVector) cv.get(MicroplaneConstModelLeukart.STRAINS)).getElement(0) < 0.0) {
		if ((Double) cv.get(MicroplaneConstModelLeukart.EQUIVALENTSTRAIN) < mat.getMaterialValues(MicroplaneMaterial.KO)) {
			devStress3 = ((MicroplaneNonLinearMaterial) mat).getEdo() * ed3;
		} else if ((Double) cv.get(MicroplaneConstModelLeukart.DELTA_KMIC) > 0.0) {
			devStress3 = (1.0 - (Double) cv.get(MicroplaneConstModelLeukart.DMIC)) * ((MicroplaneNonLinearMaterial) mat).getEdo() * ed3;
		} else if ((Double) cv.get(MicroplaneConstModelLeukart.DELTA_KMIC) <= this.zero) {
			// tension
			if (ed3 > 0.0) {
				devStress3 = ((MicroplaneNonLinearMaterial) mat).getEdo() * (ed3 - (Double) cv.get(MicroplaneConstModelLeukart.DMIC) * (Double) previous.get(MicroplaneConstModelLeukart.DEVSTRAIN_MAX_3));
			}
			// compression
			if (ed3 < 0.0) {
				devStress3 = ((MicroplaneNonLinearMaterial) mat).getEdo() * (ed3 - (Double) cv.get(MicroplaneConstModelLeukart.DMIC) * (Double) previous.get(MicroplaneConstModelLeukart.DEVSTRAIN_MIN_3));
			}
		}
		((IVector) cv.get(MicroplaneConstModelLeukart.STRESS)).setElement(3, devStress3);
	}





}
