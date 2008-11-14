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
import br.ufmg.dees.insane.analysisModel.LineStretch;
import br.ufmg.dees.insane.analysisModel.StretchPolarPlaneStrain;
import br.ufmg.dees.insane.analysisModel.StretchPolarPlaneStress;
import br.ufmg.dees.insane.analysisModel.StretchPolarPlaneStressMicroplane;
import br.ufmg.dees.insane.continuousPointModel.ContinuousPointModel;
import br.ufmg.dees.insane.continuousPointModel.MicroplanePointMicrostretch;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.StretchPolarMicroplaneDamage;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/** A class representing a MicroplaneConstModel.
 * @author Jamile Fuina
 * 27/08/2008
 */
public class MicroplaneConstModelMicrostretch extends MicroplaneConstModel {

	private static final long serialVersionUID = 1L;
	
	/** The equivalent volumetric strain described for Simo & Ju (1987) related with the translatory motions and with the volumetric microexpansion.*/ 
	public static final String EQUIVALENT_STRAIN_VOLUMETRIC = "EQUIVALENT_STRAIN_VOLUMETRIC";
	
	/** The equivalent deviatoric strain described for Simo & Ju (1987) related with the translatory motions.*/ 
	public static final String EQUIVALENT_STRAIN_DEVIATORIC = "EQUIVALENT_STRAIN_DEVIATORIC";
	
	/** The equivalent tangential strain described for Simo & Ju (1987) related with the translatory motions.*/ 
	public static final String EQUIVALENT_STRAIN_TANGENTIAL = "EQUIVALENT_STRAIN_TANGENTIAL";
	
	/** The equivalent strain described for Simo & Ju (1987) related with the micropolar rotations.*/ 
	public static final String EQUIVALENT_CURVATURE = "EQUIVALENT_CURVATURE";
	
	/** The equivalent strain described for Simo & Ju (1987) related with the gradient of the volumetric microexpansion.*/ 
	public static final String EQUIVALENT_MICROEXPANSION_GRAD = "EQUIVALENT_MICROEXPANSION_GRAD";
	
	/** The damage multiplier related with the deriving volumetric strain of the translatory motions and with the volumetric microexpansion.*/ 
	public static final String KMIC_STRAIN_VOLUMETRIC = "KMIC_STRAIN_VOLUMETRIC";
	
	/** The damage multiplier related with the deriving deviatoric strain of the translatory motions .*/ 
	public static final String KMIC_STRAIN_DEVIATORIC = "KMIC_STRAIN_DEVIATORIC";
	
	/** The damage multiplier related with the deriving tangential strain of the translatory motions .*/ 
	public static final String KMIC_STRAIN_TANGENTIAL = "KMIC_STRAIN_TANGENTIAL";
	
	/** The damage multiplier related with the micropolar rotations.*/ 
	public static final String KMIC_CURVATURE = "KMIC_CURVATURE";
	
	/** The damage multiplier related with the gradient of the volumetric microexpansion.*/ 
	public static final String KMIC_MICROEXPANSION_GRAD = "KMIC_MICROEXPANSION_GRAD";
	
	/** The damage multiplier increment related with the deriving volumetric strain of the translatory motions and with the volumetric microexpansion.*/ 
	public static final String D_KMIC_STRAIN_VOLUMETRIC = "D_KMIC_STRAIN_VOLUMETRIC";
	
	/** The damage multiplier increment related with the deriving deviatoric strain of the translatory motions.*/ 
	public static final String D_KMIC_STRAIN_DEVIATORIC = "D_KMIC_STRAIN_DEVIATORIC";
	
	/** The damage multiplier increment related with the deriving tangential strain of the translatory motions.*/ 
	public static final String D_KMIC_STRAIN_TANGENTIAL = "D_KMIC_STRAIN_TANGENTIAL";
	
	/** The damage multiplier increment related with the micropolar rotations.*/ 
	public static final String D_KMIC_CURVATURE = "D_KMIC_CURVATURE";
	
	/** The damage multiplier increment related with the gradient of the volumetric microexpansion.*/ 
	public static final String D_KMIC_MICROEXPANSION_GRAD = "D_KMIC_MICROEXPANSION_GRAD";
	
	/** The damage variable related with the deriving volumetric strain of the translatory motions and with the volumetric microexpansion.*/ 
	public static final String DMIC_STRAIN_VOLUMETRIC = "DMIC_STRAIN_VOLUMETRIC";
	
	/** The damage variable related with the deriving deviatoric strain of the translatory motions.*/ 
	public static final String DMIC_STRAIN_DEVIATORIC = "DMIC_STRAIN_DEVIATORIC";
	
	/** The damage variable related with the deriving tangential strain of the translatory motions.*/ 
	public static final String DMIC_STRAIN_TANGENTIAL = "DMIC_STRAIN_TANGENTIAL";
	
	/** The damage variable related with the micropolar rotations.*/ 
	public static final String DMIC_CURVATURE = "DMIC_CURVATURE";
	
	/** The damage variable related with the gradient of the volumetric microexpansion.*/ 
	public static final String DMIC_MICROEXPANSION_GRAD = "DMIC_MICROEXPANSION_GRAD";
	
	/** The secant constitutive modulus related with the translatory motions.*/
	public static final String EU_SECANT = "EU_SECANT";
	
	/** The secant constitutive modulus related with the translatory motions and volumetric microexpansion.*/
	public static final String ESIGMAEXP_SECANT = "ESIGMAEXP_SECANT";
	
	/** The secant constitutive modulus related with the micropolar rotations.*/
	public static final String EPHI_SECANT = "EPHI_SECANT";
	
	/** The secant constitutive modulus related with the volumetric microexpansion.*/
	public static final String EMICROSTRESS_SECANT = "EMICROSTRESS_SECANT";
	
	/** The secant constitutive modulus related with the gradient of the volumetric microexpansion.*/
	public static final String EMICROFORCE_SECANT = "EMICROFORCE_SECANT";
	
	/** The value of used zero to verify the loading.*/
	private final double zero = 1.0e-10;


	/**Constructs this Constitutive Model.*/
	public MicroplaneConstModelMicrostretch() {

	}

	/** {@inheritDoc} */
	public String getLabel() {
		return "MicroplaneConstModelMicrostretch";
	}

	/** {@inheritDoc} */
	public void check(ContinuousPointModel am) throws ContinuousPointModelNotValid {
		if (!(am instanceof MicroplanePointMicrostretch)) {
			throw new ContinuousPointModelNotValid(this.getLabel() + " and " + am.getLabel());
		}
	}

	/** {@inheritDoc} */
	public void check(Material mat) throws MaterialNotValid {
		if (!(mat instanceof StretchPolarMicroplaneDamage)) {
			throw new MaterialNotValid(this.getLabel() + " and " + mat.getClass());
		}
	}

	/** {@inheritDoc} */
	public IVector mountDualInternalVariableVector(IVector et, ContinuousPointModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		this.check(am, mat);
		this.checkDamageLoading(mat, cv, previous);
		this.getStress(mat, cv, previous);
		this.getCoupleStress(mat, cv, previous);
		this.getMicrostress(mat, cv, previous);
		this.getMicroforce(mat, cv, previous);
		return ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS));
	}

	/** 
	 * Mounts the second term of the tangent constitutive modulus related with the translatory motions (stress x strain).
	 * @param am The continuous point model of the constitutiveModel owner.
	 * @param mat The material of the constitutiveModel owner.
	 * @param cv A HashMap with constitutive variables of the constitutiveModel owner.
	 * @return The second term of the tangent constitutive modulus related with the translatory motions.
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned
	 * by web Service - substitution of system.exit)
	 */
	public Tensor mount2TermEuTan(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		Tensor aux14 = new Tensor(4);
		if ((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_STRAIN_VOLUMETRIC) < mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN_VOLUMETRIC)) {
			return aux14;
		} else {
			double derived = this.derivedDamageFunction(mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN_VOLUMETRIC).doubleValue(), (Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_STRAIN_VOLUMETRIC), mat.getMaterialValues(StretchPolarMicroplaneDamage.BETA_STRAIN_VOLUMETRIC).doubleValue(), mat.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_STRAIN_VOLUMETRIC).doubleValue());
			double aux1 = (3.0 * ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(0)) / (((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_STRAIN_VOLUMETRIC)) * (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN_VOLUMETRIC)));
			Tensor v = ((MicroplanePointMicrostretch) am).getVolInternalVariableOperator();			
			Tensor aux2 = (v.kroneckerProduct(v)).scale(((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(0) / (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN_VOLUMETRIC)));
			return (aux2.scale(derived * aux1));
		} 
		 		
	}
	
	/** 
	 * Mounts the third term of the tangent constitutive modulus related with the translatory motions (stress x strain).
	 * @param am The continuous point model of the constitutiveModel owner.
	 * @param mat The material of the constitutiveModel owner.
	 * @param cv A HashMap with constitutive variables of the constitutiveModel owner.
	 * @return The third term of the tangent constitutive modulus related with the translatory motions.
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned
	 * by web Service - substitution of system.exit)
	 */
	public Tensor mount3TermEuTan(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		Tensor aux4 = new Tensor(4);
		if ((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_STRAIN_DEVIATORIC) < mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN_DEVIATORIC)) {
			return aux4;
		} else {
			double derived = this.derivedDamageFunction(mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN_DEVIATORIC).doubleValue(), (Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_STRAIN_DEVIATORIC), mat.getMaterialValues(StretchPolarMicroplaneDamage.BETA_STRAIN_DEVIATORIC).doubleValue(), mat.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_STRAIN_DEVIATORIC).doubleValue());
			double aux1 = (3.0 * ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(1)) / (((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_STRAIN_DEVIATORIC)) * (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN_DEVIATORIC)));
			IVector normal = (IVector) cv.get(MicroplaneConstModelMicrostretch.NORMAL);
			Tensor d = ((MicroplanePointMicrostretch) am).getDevInternalVariableOperator(normal);
			Tensor aux2 = (d.kroneckerProduct(d)).scale(((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(1) / (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN_DEVIATORIC)));
			return (aux2.scale(derived * aux1));
			
		} 
		 		
	}
	
	/** 
	 * Mounts the fourth term of the tangent constitutive modulus related with the translatory motions (stress x strain).
	 * @param am The continuous point model of the constitutiveModel owner.
	 * @param mat The material of the constitutiveModel owner.
	 * @param cv A HashMap with constitutive variables of the constitutiveModel owner.
	 * @return The fourth term of the tangent constitutive modulus related with the translatory motions.
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned
	 * by web Service - substitution of system.exit)
	 */
	public Tensor mount4TermEuTan(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		Tensor aux4 = new Tensor(4);
		if ((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_STRAIN_TANGENTIAL) < mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN_TANGENTIAL)) {
			return aux4;
		} else {
			double derived = this.derivedDamageFunction(mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN_TANGENTIAL).doubleValue(), (Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_STRAIN_TANGENTIAL), mat.getMaterialValues(StretchPolarMicroplaneDamage.BETA_STRAIN_TANGENTIAL).doubleValue(), mat.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_STRAIN_TANGENTIAL).doubleValue());
			IVector normal = (IVector) cv.get(MicroplaneConstModelMicrostretch.NORMAL);
			Tensor tanSym = ((MicroplanePointMicrostretch) am).getTanSymInternalVariableOperator(normal);
			Tensor tanSkewSym = ((MicroplanePointMicrostretch) am).getTanSkewSymInternalVariableOperator(normal);
			Tensor tanSymStress = new Tensor(1);
			tanSymStress.setElement(0, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(2));
			tanSymStress.setElement(1, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(3));
			tanSymStress.setElement(2, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(4));
			Tensor tanSkewSymStress = new Tensor(1);
			tanSkewSymStress.setElement(0, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(5));
			tanSkewSymStress.setElement(1, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(6));
			tanSkewSymStress.setElement(2, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(7));
			Tensor aux1 = (tanSym.ijkTransposeDOTi(tanSymStress)).scale(1.0 / (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN_TANGENTIAL)));			
			Tensor aux2 = (tanSkewSym.ijkTransposeDOTi(tanSkewSymStress)).scale(1.0 / (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN_TANGENTIAL)));
			Tensor aux3 = (aux1.sub3(aux2)).scale(derived);
			double aux5 = 3.0 / (((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_STRAIN_TANGENTIAL)) * (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN_TANGENTIAL)));
			Tensor aux6 = tanSymStress.scale(aux5);
			Tensor aux7 = tanSkewSymStress.scale(aux5);
			Tensor aux8 = (aux6.iDOTijk(tanSym)).sub3(aux7.iDOTijk(tanSkewSym));
			return (aux3.kroneckerProduct(aux8));
		} 
		 		
	}
	
	/** 
	 * Mounts the tangent constitutive modulus related with the translatory motions and volumetric microexpansion and used to calculate the stress related with the translatory motions.
	 * @param am The continuous point model of the constitutiveModel owner.
	 * @param mat The material of the constitutiveModel owner.
	 * @param cv A HashMap with constitutive variables of the constitutiveModel owner.
	 * @return The tangent constitutive modulus related with the translatory motions and volumetric microexpansion and used to calculate the stress related with the translatory motions.
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned
	 * by web Service - substitution of system.exit)
	 */
	public Tensor mountEstressPhiTan(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		Tensor aux3 = new Tensor(2);
		if ((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_STRAIN_VOLUMETRIC) < mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN_VOLUMETRIC)) {
			return aux3;
		} else {
			double derived = this.derivedDamageFunction(mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN_VOLUMETRIC).doubleValue(), (Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_STRAIN_VOLUMETRIC), mat.getMaterialValues(StretchPolarMicroplaneDamage.BETA_STRAIN_VOLUMETRIC).doubleValue(), mat.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_STRAIN_VOLUMETRIC).doubleValue());
			double aux1 = (3.0 * ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(15)) / (((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_STRAIN_VOLUMETRIC)) * (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN_VOLUMETRIC)));
			Tensor v = ((MicroplanePointMicrostretch) am).getVolInternalVariableOperator();			
			Tensor aux2 = v.scale(((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(0) / (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN_VOLUMETRIC)));
			return (aux2.scale(derived * aux1));
		} 
		 		
	}
	
	/** 
	 * Mounts the tangent constitutive modulus related with the micropolar rotations (couplestress x microcurvature).
	 * @param am The continuous point model of the constitutiveModel owner.
	 * @param mat The material of the constitutiveModel owner.
	 * @param cv A HashMap with constitutive variables of the constitutiveModel owner.
	 * @return The tangent constitutive modulus related with the micropolar rotations.
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned
	 * by web Service - substitution of system.exit)
	 */
	public Tensor mountEPhiTan(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		Tensor aux15 = new Tensor(4);
		if ((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_CURVATURE) < mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_CURVATURE)) {
			return aux15;
		} else {
			double derived = this.derivedDamageFunction(mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_CURVATURE).doubleValue(), (Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_CURVATURE), mat.getMaterialValues(StretchPolarMicroplaneDamage.BETA_CURVATURE).doubleValue(), mat.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_CURVATURE).doubleValue());
			IVector normal = (IVector) cv.get(MicroplaneConstModelMicrostretch.NORMAL);
			Tensor nn = ((MicroplanePointMicrostretch) am).getNormalInternalVariableOperator(normal);
			Tensor tanSym = ((MicroplanePointMicrostretch) am).getTanSymInternalVariableOperator(normal);
			Tensor tanSkewSym = ((MicroplanePointMicrostretch) am).getTanSkewSymInternalVariableOperator(normal);
			Tensor tanSymCoupleStress = new Tensor(1);
			tanSymCoupleStress.setElement(0, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(9));
			tanSymCoupleStress.setElement(1, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(10));
			tanSymCoupleStress.setElement(2, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(11));
			Tensor tanSkewSymCoupleStress = new Tensor(1);
			tanSkewSymCoupleStress.setElement(0, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(12));
			tanSkewSymCoupleStress.setElement(1, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(13));
			tanSkewSymCoupleStress.setElement(2, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(14));			
			Tensor aux1 = tanSym.ijkTransposeDOTi(tanSymCoupleStress);			
			Tensor aux2 = tanSkewSym.ijkTransposeDOTi(tanSkewSymCoupleStress);			
			Tensor aux3 = nn.scale(((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(8) / (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_CURVATURE)));			
			Tensor aux4 = aux1.scale(1.0 / (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_CURVATURE)));
			Tensor aux5 = aux2.scale(1.0 / (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_CURVATURE)));
			Tensor aux6 = aux3.add2(aux4).sub3(aux5);	
			double aux7 = 3.0 / (((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_CURVATURE)) * (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_CURVATURE)));
			Tensor aux8 = nn.scale(aux7 * ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(8));
			Tensor aux9 = tanSymCoupleStress.scale(aux7);			
			Tensor aux10 = aux9.iDOTijk(tanSym);			
			Tensor aux11 = tanSkewSymCoupleStress.scale(aux7);			
			Tensor aux12 = aux11.iDOTijk(tanSkewSym);
			Tensor aux13 = aux8.add2(aux10).sub3(aux12);
			Tensor aux14 = aux6.kroneckerProduct(aux13);
			aux15 = aux14.scale(derived);			
			return aux15;	
		} 
		 		
	}
	
	/** 
	 * Mounts the tangent constitutive modulus related with the volumetric microexpansion (microstress x microexpansion).
	 * @param am The continuous point model of the constitutiveModel owner.
	 * @param mat The material of the constitutiveModel owner.
	 * @param cv A HashMap with constitutive variables of the constitutiveModel owner.
	 * @return The tangent constitutive modulus related with the volumetric microexpansion.
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned
	 * by web Service - substitution of system.exit)
	 */
	public double mountEMicrostressTan(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		double aux3 = 0.0;
		if ((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_STRAIN_VOLUMETRIC) < mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN_VOLUMETRIC)) {
			return aux3;
		} else {
			double derived = this.derivedDamageFunction(mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN_VOLUMETRIC).doubleValue(), (Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_STRAIN_VOLUMETRIC), mat.getMaterialValues(StretchPolarMicroplaneDamage.BETA_STRAIN_VOLUMETRIC).doubleValue(), mat.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_STRAIN_VOLUMETRIC).doubleValue());
			double aux1 = (3.0 * ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(15)) / (((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_STRAIN_VOLUMETRIC)) * (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN_VOLUMETRIC)));
			double aux2 = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(15) / (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN_VOLUMETRIC));
			return (derived * aux1 * aux2);
		}  
		 		
	}	
	
	/** 
	 * Mounts the tangent constitutive modulus related with the translatory motions and volumetric microexpansion and used to calculate the microstress related with the volumetric microexpansion.
	 * @param am The continuous point model of the constitutiveModel owner.
	 * @param mat The material of the constitutiveModel owner.
	 * @param cv A HashMap with constitutive variables of the constitutiveModel owner.
	 * @return The tangent constitutive modulus related with the translatory motions and volumetric microexpansion and used to calculate the microstress related with the volumetric microexpansion.
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned
	 * by web Service - substitution of system.exit)
	 */
	public Tensor mountEmicrostressGammaTan(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		Tensor aux3 = new Tensor(2);
		if ((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_STRAIN_VOLUMETRIC) < mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN_VOLUMETRIC)) {
			return aux3;
		} else {
			double derived = this.derivedDamageFunction(mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN_VOLUMETRIC).doubleValue(), (Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_STRAIN_VOLUMETRIC), mat.getMaterialValues(StretchPolarMicroplaneDamage.BETA_STRAIN_VOLUMETRIC).doubleValue(), mat.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_STRAIN_VOLUMETRIC).doubleValue());
			double aux1 = (3.0 * ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(0)) / (((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_STRAIN_VOLUMETRIC)) * (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN_VOLUMETRIC)));
			Tensor v = ((MicroplanePointMicrostretch) am).getVolInternalVariableOperator();			
			Tensor aux2 = v.scale(((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(15) / (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN_VOLUMETRIC)));
			return (aux2.scale(derived * aux1));
		}  
		 		
	}
	
	/** 
	 * Mounts the tangent constitutive modulus related with the gradient of the volumetric microexpansion (microforce x gradient of the volumetric microexpansion).
	 * @param am The continuous point model of the constitutiveModel owner.
	 * @param mat The material of the constitutiveModel owner.
	 * @param cv A HashMap with constitutive variables of the constitutiveModel owner.
	 * @return The tangent constitutive modulus related with the gradient of the volumetric microexpansion (microforce x gradient of the volumetric microexpansion).
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned
	 * by web Service - substitution of system.exit)
	 */
	public Tensor mountELambdaTan(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		Tensor aux4 = new Tensor(2);
		if ((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_MICROEXPANSION_GRAD) < mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION_GRAD)) {
			return aux4;
		} else {
			double derived = this.derivedDamageFunction(mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION_GRAD).doubleValue(), (Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION_GRAD), mat.getMaterialValues(StretchPolarMicroplaneDamage.BETA_MICROEXPANSION_GRAD).doubleValue(), mat.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_MICROEXPANSION_GRAD).doubleValue());
			IVector normal = (IVector) cv.get(MicroplaneConstModelMicrostretch.NORMAL);
			Tensor nn = ((MicroplanePointMicrostretch) am).getNormalInternalVariableOperator(normal);
			Tensor aux2 = 	nn.scale(((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(16) / (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION_GRAD)));
			Tensor aux3 = aux2.scale(3.0 * ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(16) / (Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_MICROEXPANSION_GRAD) * (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION_GRAD)));
			aux4 = aux3.scale(derived);			
			return aux4;	
		} 
		 		
	}

	/** 
	 * Mounts the secant constitutive modulus for the informed internal variable.
	 * @param am The continuous point model of the constitutiveModel owner.
	 * @param mat The material of the constitutiveModel owner.
	 * @param cv A HashMap with constitutive variables of the constitutiveModel owner.
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned
	 * by web Service - substitution of system.exit)
	 */
	public void mountModulusSecant(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		Tensor csU = new Tensor(4);
		Tensor csSIGMAEXP = new Tensor(2);
		Tensor csPHI = new Tensor(4);
		Tensor csMICROSTRESS = new Tensor(0);
		Tensor csMICROFORCE = new Tensor(2);
		IVector normal = (IVector) cv.get(MicroplaneConstModelMicrostretch.NORMAL);	
		Tensor v = ((MicroplanePointMicrostretch) am).getVolInternalVariableOperator();
		Tensor d = ((MicroplanePointMicrostretch) am).getDevInternalVariableOperator(normal);
		Tensor nn = ((MicroplanePointMicrostretch) am).getNormalInternalVariableOperator(normal);
		Tensor aux1 = (v.kroneckerProduct(v)).scale(((StretchPolarMicroplaneDamage) mat).getEvu() * (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN_VOLUMETRIC)));
		Tensor aux2 = (d.kroneckerProduct(d)).scale(((StretchPolarMicroplaneDamage) mat).getEdu() * (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN_DEVIATORIC)));
		Tensor tanSym = ((MicroplanePointMicrostretch) am).getTanSymInternalVariableOperator(normal);
		Tensor aux3 = (tanSym.ijkDOTimn(tanSym)).scale(((StretchPolarMicroplaneDamage) mat).getEtuSym() * (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN_TANGENTIAL)));
		Tensor tanSkewSym = ((MicroplanePointMicrostretch) am).getTanSkewSymInternalVariableOperator(normal);
		Tensor aux4 = (tanSkewSym.ijkDOTimn(tanSkewSym)).scale(((StretchPolarMicroplaneDamage) mat).getEtuSkw() * (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN_TANGENTIAL)));
		csU = (aux1.add2(aux2)).add2(aux3).add2(aux4);
		cv.put(MicroplaneConstModelMicrostretch.EU_SECANT, csU);
		Tensor aux5 = (v).scale(((StretchPolarMicroplaneDamage) mat).getEphiGamma());
		csSIGMAEXP = (aux5).scale(1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN_VOLUMETRIC));
		cv.put(MicroplaneConstModelMicrostretch.ESIGMAEXP_SECANT, csSIGMAEXP);
		Tensor aux6 = (nn.kroneckerProduct(nn)).scale(((StretchPolarMicroplaneDamage) mat).getEnphi());
		Tensor aux7 = (tanSym.ijkDOTimn(tanSym)).scale(((StretchPolarMicroplaneDamage) mat).getEtphiSym());
		Tensor aux8 = (tanSkewSym.ijkDOTimn(tanSkewSym)).scale(((StretchPolarMicroplaneDamage) mat).getEtphiSkw());
		csPHI = (aux6.add2(aux7)).add2(aux8).scale(1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_CURVATURE));
		cv.put(MicroplaneConstModelMicrostretch.EPHI_SECANT, csPHI);
		csMICROSTRESS.setElement(0, 0, (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN_VOLUMETRIC)) * ((StretchPolarMicroplaneDamage) mat).getEphi());
		cv.put(MicroplaneConstModelMicrostretch.EMICROSTRESS_SECANT, csMICROSTRESS);
		Tensor aux9 = (nn).scale(((StretchPolarMicroplaneDamage) mat).getEphiGrad());
		csMICROFORCE = (aux9).scale(1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION_GRAD));
		cv.put(MicroplaneConstModelMicrostretch.EMICROFORCE_SECANT, csMICROFORCE);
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
		previous.put(MicroplaneConstModelMicrostretch.STRAINS, new IVector(17));
		previous.put(MicroplaneConstModelMicrostretch.KMIC_STRAIN_VOLUMETRIC, new Double(mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN_VOLUMETRIC)));
		previous.put(MicroplaneConstModelMicrostretch.KMIC_STRAIN_DEVIATORIC, new Double(mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN_DEVIATORIC)));
		previous.put(MicroplaneConstModelMicrostretch.KMIC_STRAIN_TANGENTIAL, new Double(mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN_TANGENTIAL)));
		previous.put(MicroplaneConstModelMicrostretch.KMIC_CURVATURE, new Double(mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_CURVATURE)));
		previous.put(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION_GRAD, new Double(mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION_GRAD)));
		previous.put(MicroplaneConstModelMicrostretch.DMIC_STRAIN_VOLUMETRIC, new Double(0.0));
		previous.put(MicroplaneConstModelMicrostretch.DMIC_STRAIN_DEVIATORIC, new Double(0.0));
		previous.put(MicroplaneConstModelMicrostretch.DMIC_STRAIN_TANGENTIAL, new Double(0.0));
		previous.put(MicroplaneConstModelMicrostretch.DMIC_CURVATURE, new Double(0.0));
		previous.put(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION_GRAD, new Double(0.0));
		cv.put(MicroplaneConstModelMicrostretch.STRAINS, new IVector(17));
		cv.put(MicroplaneConstModelMicrostretch.STRESS, new IVector(17));
		cv.put(MicroplaneConstModelMicrostretch.NORMAL, new IVector(3));
		cv.put(MicroplaneConstModelMicrostretch.EQUIVALENT_STRAIN_VOLUMETRIC, new Double(0.0));
		cv.put(MicroplaneConstModelMicrostretch.EQUIVALENT_STRAIN_DEVIATORIC, new Double(0.0));
		cv.put(MicroplaneConstModelMicrostretch.EQUIVALENT_STRAIN_TANGENTIAL, new Double(0.0));
		cv.put(MicroplaneConstModelMicrostretch.EQUIVALENT_CURVATURE, new Double(0.0));
		cv.put(MicroplaneConstModelMicrostretch.EQUIVALENT_MICROEXPANSION_GRAD, new Double(0.0));
		cv.put(MicroplaneConstModelMicrostretch.KMIC_STRAIN_VOLUMETRIC, new Double(mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN_VOLUMETRIC)));
		cv.put(MicroplaneConstModelMicrostretch.KMIC_STRAIN_DEVIATORIC, new Double(mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN_DEVIATORIC)));
		cv.put(MicroplaneConstModelMicrostretch.KMIC_STRAIN_TANGENTIAL, new Double(mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN_TANGENTIAL)));
		cv.put(MicroplaneConstModelMicrostretch.KMIC_CURVATURE, new Double(mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_CURVATURE)));
		cv.put(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION_GRAD, new Double(mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION_GRAD)));
		cv.put(MicroplaneConstModelMicrostretch.D_KMIC_STRAIN_VOLUMETRIC, new Double(0.0));
		cv.put(MicroplaneConstModelMicrostretch.D_KMIC_STRAIN_DEVIATORIC, new Double(0.0));
		cv.put(MicroplaneConstModelMicrostretch.D_KMIC_STRAIN_TANGENTIAL, new Double(0.0));
		cv.put(MicroplaneConstModelMicrostretch.D_KMIC_CURVATURE, new Double(0.0));
		cv.put(MicroplaneConstModelMicrostretch.D_KMIC_MICROEXPANSION_GRAD, new Double(0.0));
		cv.put(MicroplaneConstModelMicrostretch.DMIC_STRAIN_VOLUMETRIC, new Double(0.0));
		cv.put(MicroplaneConstModelMicrostretch.DMIC_STRAIN_DEVIATORIC, new Double(0.0));
		cv.put(MicroplaneConstModelMicrostretch.DMIC_STRAIN_TANGENTIAL, new Double(0.0));
		cv.put(MicroplaneConstModelMicrostretch.DMIC_CURVATURE, new Double(0.0));
		cv.put(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION_GRAD, new Double(0.0));
		cv.put(MicroplaneConstModelMicrostretch.EU_SECANT, new Tensor(4));
		cv.put(MicroplaneConstModelMicrostretch.ESIGMAEXP_SECANT, new Tensor(2));
		cv.put(MicroplaneConstModelMicrostretch.EPHI_SECANT, new Tensor(4));
		cv.put(MicroplaneConstModelMicrostretch.EMICROSTRESS_SECANT, new Tensor(0));
		cv.put(MicroplaneConstModelMicrostretch.EMICROFORCE_SECANT, new Tensor(2));
		
	}

	/** {@inheritDoc} */
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(MicroplaneConstModelMicrostretch.STRAINS, cv.get(MicroplaneConstModelMicrostretch.STRAINS));
		previous.put(MicroplaneConstModelMicrostretch.KMIC_STRAIN_VOLUMETRIC, cv.get(MicroplaneConstModelMicrostretch.KMIC_STRAIN_VOLUMETRIC));
		previous.put(MicroplaneConstModelMicrostretch.KMIC_STRAIN_DEVIATORIC, cv.get(MicroplaneConstModelMicrostretch.KMIC_STRAIN_DEVIATORIC));
		previous.put(MicroplaneConstModelMicrostretch.KMIC_STRAIN_TANGENTIAL, cv.get(MicroplaneConstModelMicrostretch.KMIC_STRAIN_TANGENTIAL));
		previous.put(MicroplaneConstModelMicrostretch.KMIC_CURVATURE, cv.get(MicroplaneConstModelMicrostretch.KMIC_CURVATURE));
		previous.put(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION_GRAD, cv.get(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION_GRAD));
		previous.put(MicroplaneConstModelMicrostretch.DMIC_STRAIN_VOLUMETRIC, cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN_VOLUMETRIC));
		previous.put(MicroplaneConstModelMicrostretch.DMIC_STRAIN_DEVIATORIC, cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN_DEVIATORIC));
		previous.put(MicroplaneConstModelMicrostretch.DMIC_STRAIN_TANGENTIAL, cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN_TANGENTIAL));
		previous.put(MicroplaneConstModelMicrostretch.DMIC_CURVATURE, cv.get(MicroplaneConstModelMicrostretch.DMIC_CURVATURE));
		previous.put(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION_GRAD, cv.get(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION_GRAD));
		
	}

	/** {@inheritDoc} */
	public int getNumberOfVariables() {
		return 28;
	}

	/** {@inheritDoc} */
	public int getNumberOfPreviousVariables() {
		return 11;
	}

	/** 
	 * Returns the partial derivative of the damage loading function w.r.t. their history parameters (equivalent strain).
	 * @param k0 Material's parameter that represents the damage threshold. 
	 * @param kmic The damage multiplier. 
	 * @param alfa Material's parameter that represents the maximum possible degradation.
	 * @param beta Material's parameter that governs the shape of the softening branch.
	 * @return the partial derivative of the damage loading function w.r.t. their history parameters.
	 */
	private double derivedDamageFunction(double k0, double kmic, double beta, double alfa) {
		double aux1 = ((1.0 / kmic) + beta) * alfa * Math.exp(beta * (k0 - kmic));
		return ((k0 / kmic) * ((1.0 / kmic) - (alfa / kmic) + aux1));
	}
	
	/** 
	 * Returns the damage variable that bounds between the value zero, which corresponds to the undamaged state and the value
	 * one, which defines the complete rupture of the material.
	 * @param mat  The material.
	 * @param cv  The map with the constitutive variables
	 * @param previous  The map with the previous constitutive variables
	 */
	private void checkDamageLoading(Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		cv.put(MicroplaneConstModelMicrostretch.D_KMIC_STRAIN_VOLUMETRIC, ((Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_STRAIN_VOLUMETRIC)) - ((Double) previous.get(MicroplaneConstModelMicrostretch.KMIC_STRAIN_VOLUMETRIC)));
		if ((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_STRAIN_VOLUMETRIC) < mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN_VOLUMETRIC)) {
			cv.put(MicroplaneConstModelMicrostretch.DMIC_STRAIN_VOLUMETRIC, 0.0);
		} else if ((Double) cv.get(MicroplaneConstModelMicrostretch.D_KMIC_STRAIN_VOLUMETRIC) > 0.0) {
			double aux1 = mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN_VOLUMETRIC) / (Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_STRAIN_VOLUMETRIC);
			double aux2 = mat.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_STRAIN_VOLUMETRIC) * Math.exp(mat.getMaterialValues(StretchPolarMicroplaneDamage.BETA_STRAIN_VOLUMETRIC) * (mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN_VOLUMETRIC) - (Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_STRAIN_VOLUMETRIC)));
			double aux3 = 1.0 - aux1 * (1.0 - mat.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_STRAIN_VOLUMETRIC) + aux2);
			cv.put(MicroplaneConstModelMicrostretch.DMIC_STRAIN_VOLUMETRIC, aux3);
		} else if (Math.abs((Double) cv.get(MicroplaneConstModelMicrostretch.D_KMIC_STRAIN_VOLUMETRIC)) <= this.zero) {
			cv.put(MicroplaneConstModelMicrostretch.DMIC_STRAIN_VOLUMETRIC, previous.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN_VOLUMETRIC));
		}
		cv.put(MicroplaneConstModelMicrostretch.D_KMIC_STRAIN_DEVIATORIC, ((Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_STRAIN_DEVIATORIC)) - ((Double) previous.get(MicroplaneConstModelMicrostretch.KMIC_STRAIN_DEVIATORIC)));
		if ((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_STRAIN_DEVIATORIC) < mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN_DEVIATORIC)) {
			cv.put(MicroplaneConstModelMicrostretch.DMIC_STRAIN_DEVIATORIC, 0.0);
		} else if ((Double) cv.get(MicroplaneConstModelMicrostretch.D_KMIC_STRAIN_DEVIATORIC) > 0.0) {
			double aux1 = mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN_DEVIATORIC) / (Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_STRAIN_DEVIATORIC);
			double aux2 = mat.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_STRAIN_DEVIATORIC) * Math.exp(mat.getMaterialValues(StretchPolarMicroplaneDamage.BETA_STRAIN_DEVIATORIC) * (mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN_DEVIATORIC) - (Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_STRAIN_DEVIATORIC)));
			double aux3 = 1.0 - aux1 * (1.0 - mat.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_STRAIN_DEVIATORIC) + aux2);
			cv.put(MicroplaneConstModelMicrostretch.DMIC_STRAIN_DEVIATORIC, aux3);
		} else if (Math.abs((Double) cv.get(MicroplaneConstModelMicrostretch.D_KMIC_STRAIN_DEVIATORIC)) <= this.zero) {
			cv.put(MicroplaneConstModelMicrostretch.DMIC_STRAIN_DEVIATORIC, previous.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN_DEVIATORIC));
		}
		cv.put(MicroplaneConstModelMicrostretch.D_KMIC_STRAIN_TANGENTIAL, ((Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_STRAIN_TANGENTIAL)) - ((Double) previous.get(MicroplaneConstModelMicrostretch.KMIC_STRAIN_TANGENTIAL)));
		if ((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_STRAIN_TANGENTIAL) < mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN_TANGENTIAL)) {
			cv.put(MicroplaneConstModelMicrostretch.DMIC_STRAIN_TANGENTIAL, 0.0);
		} else if ((Double) cv.get(MicroplaneConstModelMicrostretch.D_KMIC_STRAIN_TANGENTIAL) > 0.0) {
			double aux1 = mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN_TANGENTIAL) / (Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_STRAIN_TANGENTIAL);
			double aux2 = mat.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_STRAIN_TANGENTIAL) * Math.exp(mat.getMaterialValues(StretchPolarMicroplaneDamage.BETA_STRAIN_TANGENTIAL) * (mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN_TANGENTIAL) - (Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_STRAIN_TANGENTIAL)));
			double aux3 = 1.0 - aux1 * (1.0 - mat.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_STRAIN_TANGENTIAL) + aux2);
			cv.put(MicroplaneConstModelMicrostretch.DMIC_STRAIN_TANGENTIAL, aux3);
		} else if (Math.abs((Double) cv.get(MicroplaneConstModelMicrostretch.D_KMIC_STRAIN_TANGENTIAL)) <= this.zero) {
			cv.put(MicroplaneConstModelMicrostretch.DMIC_STRAIN_TANGENTIAL, previous.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN_TANGENTIAL));
		}
		cv.put(MicroplaneConstModelMicrostretch.D_KMIC_CURVATURE, ((Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_CURVATURE)) - ((Double) previous.get(MicroplaneConstModelMicrostretch.KMIC_CURVATURE)));
		if ((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_CURVATURE) < mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_CURVATURE)) {
			cv.put(MicroplaneConstModelMicrostretch.DMIC_CURVATURE, 0.0);
		} else if ((Double) cv.get(MicroplaneConstModelMicrostretch.D_KMIC_CURVATURE) > 0.0) {
			double aux4 = mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_CURVATURE) / (Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_CURVATURE);
			double aux5 = mat.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_CURVATURE) * Math.exp(mat.getMaterialValues(StretchPolarMicroplaneDamage.BETA_CURVATURE) * (mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_CURVATURE) - (Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_CURVATURE)));
			double aux6 = 1.0 - aux4 * (1.0 - mat.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_CURVATURE) + aux5);
			cv.put(MicroplaneConstModelMicrostretch.DMIC_CURVATURE, aux6);
		} else if (Math.abs((Double) cv.get(MicroplaneConstModelMicrostretch.D_KMIC_CURVATURE)) <= this.zero) {
			cv.put(MicroplaneConstModelMicrostretch.DMIC_CURVATURE, previous.get(MicroplaneConstModelMicrostretch.DMIC_CURVATURE));
		}		
		cv.put(MicroplaneConstModelMicrostretch.D_KMIC_MICROEXPANSION_GRAD, ((Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION_GRAD)) - ((Double) previous.get(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION_GRAD)));
		if ((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_MICROEXPANSION_GRAD) < mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION_GRAD)) {
			cv.put(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION_GRAD, 0.0);
		} else if ((Double) cv.get(MicroplaneConstModelMicrostretch.D_KMIC_MICROEXPANSION_GRAD) > 0.0) {
			double aux10 = mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION_GRAD) / (Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION_GRAD);
			double aux11 = mat.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_MICROEXPANSION_GRAD) * Math.exp(mat.getMaterialValues(StretchPolarMicroplaneDamage.BETA_MICROEXPANSION_GRAD) * (mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION_GRAD) - (Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION_GRAD)));
			double aux12 = 1.0 - aux10 * (1.0 - mat.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_MICROEXPANSION_GRAD) + aux11);
			cv.put(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION_GRAD, aux12);
		} else if (Math.abs((Double) cv.get(MicroplaneConstModelMicrostretch.D_KMIC_MICROEXPANSION_GRAD)) <= this.zero) {
			cv.put(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION_GRAD, previous.get(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION_GRAD));
		}
		
	}
	
	/** 
	 * Returns the skew-symmetric tangential, symmetric tangential and normal stress in the microplanes.
	 * @param mat  The material.
	 * @param cv  The map with the constitutive variables
	 * @param previous  The map with the previous constitutive variables
	 */
	private void getStress(Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		double stressVolumetric = 0.0;
		double stressDeviatoric = 0.0;
		double stressTanSym1 = 0.0;
		double stressTanSym2 = 0.0;
		double stressTanSym3 = 0.0;
		double stressTanSkewSym1 = 0.0;
		double stressTanSkewSym2 = 0.0;
		double stressTanSkewSym3 = 0.0;
		double strainVolumetric = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(0);
		double strainDeviatoric = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(1);
		double strainTanSym1 = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(2);
		double strainTanSym2 = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(3);
		double strainTanSym3 = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(4);
		double strainTanSkewSym1 = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(5);
		double strainTanSkewSym2 = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(6);
		double strainTanSkewSym3 = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(7);
		double microexpansion = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(15);		
		stressVolumetric = (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN_VOLUMETRIC)) * (((StretchPolarMicroplaneDamage) mat).getEvu() * strainVolumetric + (((StretchPolarMicroplaneDamage) mat).getEphiGamma() * microexpansion));
		stressDeviatoric = (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN_DEVIATORIC)) * (((StretchPolarMicroplaneDamage) mat).getEdu() * strainDeviatoric);
		stressTanSym1 = (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN_TANGENTIAL)) * ((StretchPolarMicroplaneDamage) mat).getEtuSym() * strainTanSym1;
		stressTanSym2 = (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN_TANGENTIAL)) * ((StretchPolarMicroplaneDamage) mat).getEtuSym() * strainTanSym2;
		stressTanSym3 = (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN_TANGENTIAL)) * ((StretchPolarMicroplaneDamage) mat).getEtuSym() * strainTanSym3;
		stressTanSkewSym1 = (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN_TANGENTIAL)) * ((StretchPolarMicroplaneDamage) mat).getEtuSkw() * strainTanSkewSym1;
		stressTanSkewSym2 = (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN_TANGENTIAL)) * ((StretchPolarMicroplaneDamage) mat).getEtuSkw() * strainTanSkewSym2;
		stressTanSkewSym3 = (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN_TANGENTIAL)) * ((StretchPolarMicroplaneDamage) mat).getEtuSkw() * strainTanSkewSym3;
		((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).setElement(0, stressVolumetric);
		((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).setElement(1, stressDeviatoric);
		((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).setElement(2, stressTanSym1);
		((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).setElement(3, stressTanSym2);
		((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).setElement(4, stressTanSym3);
		((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).setElement(5, stressTanSkewSym1);
		((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).setElement(6, stressTanSkewSym2);
		((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).setElement(7, stressTanSkewSym3);			
	}
	
	/** 
	 * Returns the skew-symmetric tangential, symmetric tangential and normal couple stress in the microplanes.
	 * @param mat  The material.
	 * @param cv  The map with the constitutive variables
	 * @param previous  The map with the previous constitutive variables
	 */
	private void getCoupleStress(Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		double coupleStressNormal = 0.0;
		double coupleStressTanSym1 = 0.0;
		double coupleStressTanSym2 = 0.0;
		double coupleStressTanSym3 = 0.0;
		double coupleStressTanSkewSym1 = 0.0;
		double coupleStressTanSkewSym2 = 0.0;
		double coupleStressTanSkewSym3 = 0.0;
		double curvatureNormal = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(8);
		double curvatureTanSym1 = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(9);
		double curvatureTanSym2 = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(10);
		double curvatureTanSym3 = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(11);
		double curvatureTanSkewSym1 = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(12);
		double curvatureTanSkewSym2 = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(13);
		double curvatureTanSkewSym3 = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(14);
		coupleStressNormal = (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_CURVATURE)) * ((StretchPolarMicroplaneDamage) mat).getEnphi() * curvatureNormal;
		coupleStressTanSym1 = (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_CURVATURE)) * ((StretchPolarMicroplaneDamage) mat).getEtphiSym() * curvatureTanSym1;
		coupleStressTanSym2 = (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_CURVATURE)) * ((StretchPolarMicroplaneDamage) mat).getEtphiSym() * curvatureTanSym2;
		coupleStressTanSym3 = (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_CURVATURE)) * ((StretchPolarMicroplaneDamage) mat).getEtphiSym() * curvatureTanSym3;
		coupleStressTanSkewSym1 = (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_CURVATURE)) * ((StretchPolarMicroplaneDamage) mat).getEtphiSkw() * curvatureTanSkewSym1;
		coupleStressTanSkewSym2 = (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_CURVATURE)) * ((StretchPolarMicroplaneDamage) mat).getEtphiSkw() * curvatureTanSkewSym2;
		coupleStressTanSkewSym3 = (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_CURVATURE)) * ((StretchPolarMicroplaneDamage) mat).getEtphiSkw() * curvatureTanSkewSym3;
		((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).setElement(8, coupleStressNormal);
		((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).setElement(9, coupleStressTanSym1);
		((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).setElement(10, coupleStressTanSym2);
		((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).setElement(11, coupleStressTanSym3);
		((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).setElement(12, coupleStressTanSkewSym1);
		((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).setElement(13, coupleStressTanSkewSym2);
		((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).setElement(14, coupleStressTanSkewSym3);			
	}
	
	/** 
	 * Returns the microstress in the microplanes.
	 * @param mat  The material.
	 * @param cv  The map with the constitutive variables
	 * @param previous  The map with the previous constitutive variables
	 */
	private void getMicrostress(Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		double microstress = 0.0;
		double strainVolumetric = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(0);
		double microexpansion = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(15);
		microstress = (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN_VOLUMETRIC)) * (((StretchPolarMicroplaneDamage) mat).getEphi() * microexpansion + (((StretchPolarMicroplaneDamage) mat).getEphiGamma() * strainVolumetric));
		((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).setElement(15, microstress);
					
	}
	
	/** 
	 * Returns the microforce in the microplanes.
	 * @param mat  The material.
	 * @param cv  The map with the constitutive variables
	 * @param previous  The map with the previous constitutive variables
	 */
	private void getMicroforce(Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		double microforce = 0.0;
		double microexpansionGrad = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(16);
		microforce = (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION_GRAD)) * ((StretchPolarMicroplaneDamage) mat).getEphiGrad() * microexpansionGrad;			
		((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).setElement(16, microforce);					
	}
	
	/** {@inheritDoc} */
	public boolean isCombinable(AnalysisModel am) {
		if (am instanceof LineStretch 
			|| am instanceof StretchPolarPlaneStrain
			|| am instanceof StretchPolarPlaneStressMicroplane
			|| am instanceof StretchPolarPlaneStress) {
			return true;
		}
		return false;
	}

}
