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
import br.ufmg.dees.insane.analysisModel.StretchPolarPlaneStress;
import br.ufmg.dees.insane.continuousPointModel.ContinuousPointModel;
import br.ufmg.dees.insane.continuousPointModel.MicroplanePointMicrostretch;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.StretchPolarMicroplaneDamage;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/** A class representing a MicroplaneConstModel.
 * @author Jamile Fuina
 * 30/01/2007
 */
public class MicroplaneConstModelMicrostretch extends MicroplaneConstModel {

	private static final long serialVersionUID = 1L;
	
	/** The equivalent strain described for Simo & Ju (1987) related with the translatory motions.*/ 
	public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";
	
	/** The equivalent strain described for Simo & Ju (1987) related with the micropolar rotations.*/ 
	public static final String EQUIVALENT_CURVATURE = "EQUIVALENT_CURVATURE";
	
	/** The equivalent strain described for Simo & Ju (1987) related with the volumetric microexpansion.*/ 
	public static final String EQUIVALENT_MICROEXPANSION = "EQUIVALENT_MICROEXPANSION";
	
	/** The equivalent strain described for Simo & Ju (1987) related with the gradient of the volumetric microexpansion.*/ 
	public static final String EQUIVALENT_MICROEXPANSION_GRAD = "EQUIVALENT_MICROEXPANSION_GRAD";
	
	/** The equivalent strain described for Simo & Ju (1987) related with the translatory motions and volumetric microexpansion.*/ 
	public static final String EQUIVALENT_MICROEXPANSION_STRAIN = "EQUIVALENT_MICROEXPANSION_STRAIN";

	/** The damage multiplier related with the translatory motions .*/ 
	public static final String KMIC_STRAIN = "KMIC_STRAIN";
	
	/** The damage multiplier related with the micropolar rotations.*/ 
	public static final String KMIC_CURVATURE = "KMIC_CURVATURE";
	
	/** The damage multiplier related with the volumetric microexpansion.*/ 
	public static final String KMIC_MICROEXPANSION = "KMIC_MICROEXPANSION";
	
	/** The damage multiplier related with the gradient of the volumetric microexpansion.*/ 
	public static final String KMIC_MICROEXPANSION_GRAD = "KMIC_MICROEXPANSION_GRAD";
	
	/** The damage multiplier related with the translatory motions and volumetric microexpansion.*/ 
	public static final String KMIC_MICROEXPANSION_STRAIN = "KMIC_MICROEXPANSION_STRAIN";
	
	/** The damage multiplier increment related with the translatory motions .*/ 
	public static final String D_KMIC_STRAIN = "D_KMIC_STRAIN";
	
	/** The damage multiplier increment related with the micropolar rotations.*/ 
	public static final String D_KMIC_CURVATURE = "D_KMIC_CURVATURE";
	
	/** The damage multiplier increment related with the volumetric microexpansion.*/ 
	public static final String D_KMIC_MICROEXPANSION = "D_KMIC_MICROEXPANSION";
	
	/** The damage multiplier increment related with the gradient of the volumetric microexpansion.*/ 
	public static final String D_KMIC_MICROEXPANSION_GRAD = "D_KMIC_MICROEXPANSION_GRAD";
	
	/** The damage multiplier increment related with the translatory motions and volumetric microexpansion.*/ 
	public static final String D_KMIC_MICROEXPANSION_STRAIN = "D_KMIC_MICROEXPANSION_STRAIN";	
	
	/** The damage variable related with the translatory motions .*/ 
	public static final String DMIC_STRAIN = "DMIC_STRAIN";
	
	/** The damage variable related with the micropolar rotations.*/ 
	public static final String DMIC_CURVATURE = "DMIC_CURVATURE";
	
	/** The damage variable related with the volumetric microexpansion.*/ 
	public static final String DMIC_MICROEXPANSION = "DMIC_MICROEXPANSION";
	
	/** The damage variable related with the gradient of the volumetric microexpansion.*/ 
	public static final String DMIC_MICROEXPANSION_GRAD = "DMIC_MICROEXPANSION_GRAD";
	
	/** The damage variable related with the translatory motions and volumetric microexpansion.*/ 
	public static final String DMIC_MICROEXPANSION_STRAIN = "DMIC_MICROEXPANSION_STRAIN";
	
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
		if ((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_STRAIN) < mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN)) {
			return aux14;
		} else {
			double derived = this.derivedDamageFunction(mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN).doubleValue(), (Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_STRAIN), mat.getMaterialValues(StretchPolarMicroplaneDamage.BETA_STRAIN).doubleValue(), mat.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_STRAIN).doubleValue());
			IVector normal = (IVector) cv.get(MicroplaneConstModelMicrostretch.NORMAL);
			Tensor nn = ((MicroplanePointMicrostretch) am).getNormalInternalVariableOperator(normal);
			Tensor tanSym = ((MicroplanePointMicrostretch) am).getTanSymInternalVariableOperator(normal);
			Tensor tanSkewSym = ((MicroplanePointMicrostretch) am).getTanSkewSymInternalVariableOperator(normal);
			Tensor tanSymStress = new Tensor(1);
			tanSymStress.setElement(0, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(1));
			tanSymStress.setElement(1, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(2));
			tanSymStress.setElement(2, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(3));
			Tensor tanSkewSymStress = new Tensor(1);
			tanSkewSymStress.setElement(0, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(4));
			tanSkewSymStress.setElement(1, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(5));
			tanSkewSymStress.setElement(2, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(6));			
			Tensor aux1 = tanSym.ijkTransposeDOTi(tanSymStress);			
			Tensor aux2 = tanSkewSym.ijkTransposeDOTi(tanSkewSymStress);
			Tensor aux3 = nn.scale(((StretchPolarMicroplaneDamage) mat).getEnu() * ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(0));
			Tensor aux4 = aux1.scale(1.0 / (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN)));
			Tensor aux5 = aux2.scale(1.0 / (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN)));
			Tensor aux6 = aux3.add2(aux4).sub3(aux5);			
			Tensor aux7 = nn.scale(3.0 * ((StretchPolarMicroplaneDamage) mat).getEnu() * ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(0) / ((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_STRAIN)));
			Tensor tanSymStrain = new Tensor(1);
			tanSymStrain.setElement(0, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(1));
			tanSymStrain.setElement(1, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(2));
			tanSymStrain.setElement(2, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(3));
			Tensor aux8 = tanSymStrain.scale(3.0 * ((StretchPolarMicroplaneDamage) mat).getEtuSym() / ((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_STRAIN)));
			Tensor aux9 = aux8.iDOTijk(tanSym);
			Tensor tanSkewSymStrain = new Tensor(1);
			tanSkewSymStrain.setElement(0, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(4));
			tanSkewSymStrain.setElement(1, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(5));
			tanSkewSymStrain.setElement(2, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(6));
			Tensor aux10 = tanSkewSymStrain.scale(3.0 * ((StretchPolarMicroplaneDamage) mat).getEtuSkw() / ((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_STRAIN)));
			Tensor aux11 = aux10.iDOTijk(tanSkewSym);
			Tensor aux12 = aux7.add2(aux9).sub3(aux11);
			Tensor aux13 = aux6.kroneckerProduct(aux12);
			aux14 = aux13.scale(derived);			
			return aux14;	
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
		if ((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_MICROEXPANSION_STRAIN) < mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION_STRAIN)) {
			return aux4;
		} else {
			double derived = this.derivedDamageFunction(mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION_STRAIN).doubleValue(), (Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION_STRAIN), mat.getMaterialValues(StretchPolarMicroplaneDamage.BETA_MICROEXPANSION_STRAIN).doubleValue(), mat.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_MICROEXPANSION_STRAIN).doubleValue());
			IVector normal = (IVector) cv.get(MicroplaneConstModelMicrostretch.NORMAL);
			Tensor nn = ((MicroplanePointMicrostretch) am).getNormalInternalVariableOperator(normal);
			Tensor aux1 = nn.kroneckerProduct(nn);
			Tensor aux2 = aux1.scale(((StretchPolarMicroplaneDamage) mat).getEphiGamma() * ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(14));
			Tensor aux3 = aux2.scale(3.0 * ((StretchPolarMicroplaneDamage) mat).getEphiGamma() * ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(14) / ((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_MICROEXPANSION_STRAIN)));
			aux4 = aux3.scale(derived);			
			return aux4;	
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
		if ((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_MICROEXPANSION_STRAIN) < mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION_STRAIN)) {
			return aux3;
		} else {
			double derived = this.derivedDamageFunction(mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION_STRAIN).doubleValue(), (Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION_STRAIN), mat.getMaterialValues(StretchPolarMicroplaneDamage.BETA_MICROEXPANSION_STRAIN).doubleValue(), mat.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_MICROEXPANSION_STRAIN).doubleValue());
			IVector normal = (IVector) cv.get(MicroplaneConstModelMicrostretch.NORMAL);
			Tensor nn = ((MicroplanePointMicrostretch) am).getNormalInternalVariableOperator(normal);
			Tensor aux1 = nn.scale(((StretchPolarMicroplaneDamage) mat).getEphiGamma() * ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(14));
			Tensor aux2 = aux1.scale(3.0 * ((StretchPolarMicroplaneDamage) mat).getEphiGamma() * ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(0) / ((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_MICROEXPANSION_STRAIN)));
			aux3 = aux2.scale(derived);			
			return aux3;	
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
		Tensor aux14 = new Tensor(4);
		if ((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_CURVATURE) < mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_CURVATURE)) {
			return aux14;
		} else {
			double derived = this.derivedDamageFunction(mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_CURVATURE).doubleValue(), (Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_CURVATURE), mat.getMaterialValues(StretchPolarMicroplaneDamage.BETA_CURVATURE).doubleValue(), mat.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_CURVATURE).doubleValue());
			IVector normal = (IVector) cv.get(MicroplaneConstModelMicrostretch.NORMAL);
			Tensor nn = ((MicroplanePointMicrostretch) am).getNormalInternalVariableOperator(normal);
			Tensor tanSym = ((MicroplanePointMicrostretch) am).getTanSymInternalVariableOperator(normal);
			Tensor tanSkewSym = ((MicroplanePointMicrostretch) am).getTanSkewSymInternalVariableOperator(normal);
			Tensor tanSymCoupleStress = new Tensor(1);
			tanSymCoupleStress.setElement(0, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(8));
			tanSymCoupleStress.setElement(1, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(9));
			tanSymCoupleStress.setElement(2, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(10));
			Tensor tanSkewSymCoupleStress = new Tensor(1);
			tanSkewSymCoupleStress.setElement(0, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(11));
			tanSkewSymCoupleStress.setElement(1, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(12));
			tanSkewSymCoupleStress.setElement(2, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(13));			
			Tensor aux1 = tanSym.ijkTransposeDOTi(tanSymCoupleStress);			
			Tensor aux2 = tanSkewSym.ijkTransposeDOTi(tanSkewSymCoupleStress);			
			Tensor aux3 = nn.scale(((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(7) / (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_CURVATURE)));			
			Tensor aux4 = aux1.scale(1.0 / (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_CURVATURE)));
			Tensor aux5 = aux2.scale(1.0 / (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_CURVATURE)));
			Tensor aux6 = aux3.add2(aux4).sub3(aux5);	
			Tensor aux7 = nn.scale(3.0 * ((StretchPolarMicroplaneDamage) mat).getEnphi() * ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(7) / ((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_CURVATURE)));
			Tensor tanSymCurvature = new Tensor(1);
			tanSymCurvature.setElement(0, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(8));
			tanSymCurvature.setElement(1, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(9));
			tanSymCurvature.setElement(2, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(10));
			Tensor aux8 = tanSymCurvature.scale(3.0 * ((StretchPolarMicroplaneDamage) mat).getEtphiSym() / ((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_CURVATURE)));
			Tensor aux9 = aux8.iDOTijk(tanSym);
			Tensor tanSkewSymCurvature = new Tensor(1);
			tanSkewSymCurvature.setElement(0, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(11));
			tanSkewSymCurvature.setElement(1, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(12));
			tanSkewSymCurvature.setElement(2, 0, ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(13));
			Tensor aux10 = tanSkewSymCurvature.scale(3.0 * ((StretchPolarMicroplaneDamage) mat).getEtphiSkw() / ((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_CURVATURE)));
			Tensor aux11 = aux10.iDOTijk(tanSkewSym);
			Tensor aux12 = aux7.add2(aux9).sub3(aux11);
			Tensor aux13 = aux6.kroneckerProduct(aux12);
			aux14 = aux13.scale(derived);			
			return aux14;	
		} 
		 		
	}
	
	/** 
	 * Mounts the second term of the tangent constitutive modulus related with the volumetric microexpansion (microstress x microexpansion).
	 * @param am The continuous point model of the constitutiveModel owner.
	 * @param mat The material of the constitutiveModel owner.
	 * @param cv A HashMap with constitutive variables of the constitutiveModel owner.
	 * @return The second term of the tangent constitutive modulus related with the volumetric microexpansion.
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned
	 * by web Service - substitution of system.exit)
	 */
	public double mount2TermEMicrostressTan(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		double aux2 = 0.0;
		if ((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_MICROEXPANSION) < mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION)) {
			return aux2;
		} else {
			double derived = this.derivedDamageFunction(mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION).doubleValue(), (Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION), mat.getMaterialValues(StretchPolarMicroplaneDamage.BETA_MICROEXPANSION).doubleValue(), mat.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_MICROEXPANSION).doubleValue());
			double aux1 = 3.0 * ((StretchPolarMicroplaneDamage) mat).getEphi() * ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(14) / ((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_MICROEXPANSION));
			aux2 = derived * aux1 * ((StretchPolarMicroplaneDamage) mat).getEphi() * ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(14);
			return aux2;	
		} 
		 		
	}
	
	/** 
	 * Mounts the third term of the tangent constitutive modulus related with the volumetric microexpansion (microstress x microexpansion).
	 * @param am The continuous point model of the constitutiveModel owner.
	 * @param mat The material of the constitutiveModel owner.
	 * @param cv A HashMap with constitutive variables of the constitutiveModel owner.
	 * @return The third term of the tangent constitutive modulus related with the volumetric microexpansion.
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned
	 * by web Service - substitution of system.exit)
	 */
	public double mount3TermEMicrostressTan(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		double aux2 = 0.0;
		if ((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_MICROEXPANSION_STRAIN) < mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION_STRAIN)) {
			return aux2;
		} else {
			double derived = this.derivedDamageFunction(mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION_STRAIN).doubleValue(), (Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION_STRAIN), mat.getMaterialValues(StretchPolarMicroplaneDamage.BETA_MICROEXPANSION_STRAIN).doubleValue(), mat.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_MICROEXPANSION_STRAIN).doubleValue());
			double aux1 = 3.0 * ((StretchPolarMicroplaneDamage) mat).getEphiGamma() * ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(0) / ((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_MICROEXPANSION_STRAIN));
			aux2 = derived * aux1 * ((StretchPolarMicroplaneDamage) mat).getEphiGamma() * ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(0);
			return aux2;	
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
		if ((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_MICROEXPANSION_STRAIN) < mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION_STRAIN)) {
			return aux3;
		} else {
			double derived = this.derivedDamageFunction(mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION_STRAIN).doubleValue(), (Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION_STRAIN), mat.getMaterialValues(StretchPolarMicroplaneDamage.BETA_MICROEXPANSION_STRAIN).doubleValue(), mat.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_MICROEXPANSION_STRAIN).doubleValue());
			IVector normal = (IVector) cv.get(MicroplaneConstModelMicrostretch.NORMAL);
			Tensor nn = ((MicroplanePointMicrostretch) am).getNormalInternalVariableOperator(normal);
			Tensor aux1 = nn.scale(((StretchPolarMicroplaneDamage) mat).getEphiGamma() * ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(0));
			Tensor aux2 = aux1.scale(3.0 * ((StretchPolarMicroplaneDamage) mat).getEphiGamma() * ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(14) / ((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_MICROEXPANSION_STRAIN)));
			aux3 = aux2.scale(derived);			
			return aux3;	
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
			Tensor aux2 = 	nn.scale(((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).getElement(15) / (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION_GRAD)));
			Tensor aux3 = aux2.scale(3.0 * ((StretchPolarMicroplaneDamage) mat).getEphiGrad() * ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(15) / ((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_MICROEXPANSION_GRAD)));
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
		Tensor nn = ((MicroplanePointMicrostretch) am).getNormalInternalVariableOperator(normal);
		Tensor aux1 = (nn.kroneckerProduct(nn)).scale(((StretchPolarMicroplaneDamage) mat).getEnu());
		Tensor tanSym = ((MicroplanePointMicrostretch) am).getTanSymInternalVariableOperator(normal);
		Tensor aux2 = (tanSym.ijkDOTimn(tanSym)).scale(((StretchPolarMicroplaneDamage) mat).getEtuSym());
		Tensor tanSkewSym = ((MicroplanePointMicrostretch) am).getTanSkewSymInternalVariableOperator(normal);
		Tensor aux3 = (tanSkewSym.ijkDOTimn(tanSkewSym)).scale(((StretchPolarMicroplaneDamage) mat).getEtuSkw());
		csU = (aux1.add2(aux2)).add2(aux3).scale(1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN));
		cv.put(MicroplaneConstModelMicrostretch.EU_SECANT, csU);
		Tensor aux4 = (nn).scale(((StretchPolarMicroplaneDamage) mat).getEphiGamma());
		csSIGMAEXP = (aux4).scale(1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION_STRAIN));
		cv.put(MicroplaneConstModelMicrostretch.ESIGMAEXP_SECANT, csSIGMAEXP);
		Tensor aux5 = (nn.kroneckerProduct(nn)).scale(((StretchPolarMicroplaneDamage) mat).getEnphi());
		Tensor aux6 = (tanSym.ijkDOTimn(tanSym)).scale(((StretchPolarMicroplaneDamage) mat).getEtphiSym());
		Tensor aux7 = (tanSkewSym.ijkDOTimn(tanSkewSym)).scale(((StretchPolarMicroplaneDamage) mat).getEtphiSkw());
		csPHI = (aux5.add2(aux6)).add2(aux7).scale(1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_CURVATURE));
		cv.put(MicroplaneConstModelMicrostretch.EPHI_SECANT, csPHI);
		csMICROSTRESS.setElement(0, 0, (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION)) * ((StretchPolarMicroplaneDamage) mat).getEphi());
		cv.put(MicroplaneConstModelMicrostretch.EMICROSTRESS_SECANT, csMICROSTRESS);
		Tensor aux8 = (nn).scale(((StretchPolarMicroplaneDamage) mat).getEphiGrad());
		csMICROFORCE = (aux8).scale(1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION_GRAD));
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
		previous.put(MicroplaneConstModelMicrostretch.STRAINS, new IVector(16));
		previous.put(MicroplaneConstModelMicrostretch.KMIC_STRAIN, new Double(mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN)));
		previous.put(MicroplaneConstModelMicrostretch.KMIC_CURVATURE, new Double(mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_CURVATURE)));
		previous.put(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION, new Double(mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION)));
		previous.put(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION_GRAD, new Double(mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION_GRAD)));
		previous.put(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION_STRAIN, new Double(mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION_STRAIN)));
		previous.put(MicroplaneConstModelMicrostretch.DMIC_STRAIN, new Double(0.0));
		previous.put(MicroplaneConstModelMicrostretch.DMIC_CURVATURE, new Double(0.0));
		previous.put(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION, new Double(0.0));
		previous.put(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION_GRAD, new Double(0.0));
		previous.put(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION_STRAIN, new Double(0.0));
		cv.put(MicroplaneConstModelMicrostretch.STRAINS, new IVector(16));
		cv.put(MicroplaneConstModelMicrostretch.STRESS, new IVector(16));
		cv.put(MicroplaneConstModelMicrostretch.NORMAL, new IVector(3));
		cv.put(MicroplaneConstModelMicrostretch.EQUIVALENT_STRAIN, new Double(0.0));
		cv.put(MicroplaneConstModelMicrostretch.EQUIVALENT_CURVATURE, new Double(0.0));
		cv.put(MicroplaneConstModelMicrostretch.EQUIVALENT_MICROEXPANSION, new Double(0.0));
		cv.put(MicroplaneConstModelMicrostretch.EQUIVALENT_MICROEXPANSION_GRAD, new Double(0.0));
		cv.put(MicroplaneConstModelMicrostretch.EQUIVALENT_MICROEXPANSION_STRAIN, new Double(0.0));
		cv.put(MicroplaneConstModelMicrostretch.KMIC_STRAIN, new Double(mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN)));
		cv.put(MicroplaneConstModelMicrostretch.KMIC_CURVATURE, new Double(mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_CURVATURE)));
		cv.put(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION, new Double(mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION)));
		cv.put(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION_GRAD, new Double(mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION_GRAD)));
		cv.put(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION_STRAIN, new Double(mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION_STRAIN)));
		cv.put(MicroplaneConstModelMicrostretch.D_KMIC_STRAIN, new Double(0.0));
		cv.put(MicroplaneConstModelMicrostretch.D_KMIC_CURVATURE, new Double(0.0));
		cv.put(MicroplaneConstModelMicrostretch.D_KMIC_MICROEXPANSION, new Double(0.0));
		cv.put(MicroplaneConstModelMicrostretch.D_KMIC_MICROEXPANSION_GRAD, new Double(0.0));
		cv.put(MicroplaneConstModelMicrostretch.D_KMIC_MICROEXPANSION_STRAIN, new Double(0.0));
		cv.put(MicroplaneConstModelMicrostretch.DMIC_STRAIN, new Double(0.0));
		cv.put(MicroplaneConstModelMicrostretch.DMIC_CURVATURE, new Double(0.0));
		cv.put(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION, new Double(0.0));
		cv.put(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION_GRAD, new Double(0.0));
		cv.put(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION_STRAIN, new Double(0.0));
		cv.put(MicroplaneConstModelMicrostretch.EU_SECANT, new Tensor(4));
		cv.put(MicroplaneConstModelMicrostretch.ESIGMAEXP_SECANT, new Tensor(2));
		cv.put(MicroplaneConstModelMicrostretch.EPHI_SECANT, new Tensor(4));
		cv.put(MicroplaneConstModelMicrostretch.EMICROSTRESS_SECANT, new Tensor(0));
		cv.put(MicroplaneConstModelMicrostretch.EMICROFORCE_SECANT, new Tensor(2));
		
	}

	/** {@inheritDoc} */
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(MicroplaneConstModelMicrostretch.STRAINS, cv.get(MicroplaneConstModelMicrostretch.STRAINS));
		previous.put(MicroplaneConstModelMicrostretch.KMIC_STRAIN, cv.get(MicroplaneConstModelMicrostretch.KMIC_STRAIN));
		previous.put(MicroplaneConstModelMicrostretch.KMIC_CURVATURE, cv.get(MicroplaneConstModelMicrostretch.KMIC_CURVATURE));
		previous.put(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION, cv.get(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION));
		previous.put(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION_GRAD, cv.get(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION_GRAD));
		previous.put(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION_STRAIN, cv.get(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION_STRAIN));
		previous.put(MicroplaneConstModelMicrostretch.DMIC_STRAIN, cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN));
		previous.put(MicroplaneConstModelMicrostretch.DMIC_CURVATURE, cv.get(MicroplaneConstModelMicrostretch.DMIC_CURVATURE));
		previous.put(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION, cv.get(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION));
		previous.put(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION_GRAD, cv.get(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION_GRAD));
		previous.put(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION_STRAIN, cv.get(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION_STRAIN));
		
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
		cv.put(MicroplaneConstModelMicrostretch.D_KMIC_STRAIN, ((Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_STRAIN)) - ((Double) previous.get(MicroplaneConstModelMicrostretch.KMIC_STRAIN)));
		if ((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_STRAIN) < mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN)) {
			cv.put(MicroplaneConstModelMicrostretch.D_KMIC_STRAIN, 0.0);
		} else if ((Double) cv.get(MicroplaneConstModelMicrostretch.D_KMIC_STRAIN) > 0.0) {
			double aux1 = mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN) / (Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_STRAIN);
			double aux2 = mat.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_STRAIN) * Math.exp(mat.getMaterialValues(StretchPolarMicroplaneDamage.BETA_STRAIN) * (mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN) - (Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_STRAIN)));
			double aux3 = 1.0 - aux1 * (1.0 - mat.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_STRAIN) + aux2);
			cv.put(MicroplaneConstModelMicrostretch.DMIC_STRAIN, aux3);
		} else if (Math.abs((Double) cv.get(MicroplaneConstModelMicrostretch.D_KMIC_STRAIN)) <= this.zero) {
			cv.put(MicroplaneConstModelMicrostretch.DMIC_STRAIN, previous.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN));
		}
		cv.put(MicroplaneConstModelMicrostretch.D_KMIC_CURVATURE, ((Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_CURVATURE)) - ((Double) previous.get(MicroplaneConstModelMicrostretch.KMIC_CURVATURE)));
		if ((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_CURVATURE) < mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_CURVATURE)) {
			cv.put(MicroplaneConstModelMicrostretch.D_KMIC_CURVATURE, 0.0);
		} else if ((Double) cv.get(MicroplaneConstModelMicrostretch.D_KMIC_CURVATURE) > 0.0) {
			double aux4 = mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_CURVATURE) / (Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_CURVATURE);
			double aux5 = mat.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_CURVATURE) * Math.exp(mat.getMaterialValues(StretchPolarMicroplaneDamage.BETA_CURVATURE) * (mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_CURVATURE) - (Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_CURVATURE)));
			double aux6 = 1.0 - aux4 * (1.0 - mat.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_CURVATURE) + aux5);
			cv.put(MicroplaneConstModelMicrostretch.DMIC_CURVATURE, aux6);
		} else if (Math.abs((Double) cv.get(MicroplaneConstModelMicrostretch.D_KMIC_CURVATURE)) <= this.zero) {
			cv.put(MicroplaneConstModelMicrostretch.DMIC_CURVATURE, previous.get(MicroplaneConstModelMicrostretch.DMIC_CURVATURE));
		}
		cv.put(MicroplaneConstModelMicrostretch.D_KMIC_MICROEXPANSION, ((Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION)) - ((Double) previous.get(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION)));
		if ((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_MICROEXPANSION) < mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION)) {
			cv.put(MicroplaneConstModelMicrostretch.D_KMIC_MICROEXPANSION, 0.0);
		} else if ((Double) cv.get(MicroplaneConstModelMicrostretch.D_KMIC_MICROEXPANSION) > 0.0) {
			double aux7 = mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION) / (Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION);
			double aux8 = mat.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_MICROEXPANSION) * Math.exp(mat.getMaterialValues(StretchPolarMicroplaneDamage.BETA_MICROEXPANSION) * (mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION) - (Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION)));
			double aux9 = 1.0 - aux7 * (1.0 - mat.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_MICROEXPANSION) + aux8);
			cv.put(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION, aux9);
		} else if (Math.abs((Double) cv.get(MicroplaneConstModelMicrostretch.D_KMIC_MICROEXPANSION)) <= this.zero) {
			cv.put(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION, previous.get(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION));
		}
		cv.put(MicroplaneConstModelMicrostretch.D_KMIC_MICROEXPANSION_GRAD, ((Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION_GRAD)) - ((Double) previous.get(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION_GRAD)));
		if ((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_MICROEXPANSION_GRAD) < mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION_GRAD)) {
			cv.put(MicroplaneConstModelMicrostretch.D_KMIC_MICROEXPANSION_GRAD, 0.0);
		} else if ((Double) cv.get(MicroplaneConstModelMicrostretch.D_KMIC_MICROEXPANSION_GRAD) > 0.0) {
			double aux10 = mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION_GRAD) / (Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION_GRAD);
			double aux11 = mat.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_MICROEXPANSION_GRAD) * Math.exp(mat.getMaterialValues(StretchPolarMicroplaneDamage.BETA_MICROEXPANSION_GRAD) * (mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION_GRAD) - (Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION_GRAD)));
			double aux12 = 1.0 - aux10 * (1.0 - mat.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_MICROEXPANSION_GRAD) + aux11);
			cv.put(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION_GRAD, aux12);
		} else if (Math.abs((Double) cv.get(MicroplaneConstModelMicrostretch.D_KMIC_MICROEXPANSION_GRAD)) <= this.zero) {
			cv.put(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION_GRAD, previous.get(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION_GRAD));
		}
		cv.put(MicroplaneConstModelMicrostretch.D_KMIC_MICROEXPANSION_STRAIN, ((Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION_STRAIN)) - ((Double) previous.get(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION_STRAIN)));
		if ((Double) cv.get(MicroplaneConstModelMicrostretch.EQUIVALENT_MICROEXPANSION_STRAIN) < mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION_STRAIN)) {
			cv.put(MicroplaneConstModelMicrostretch.D_KMIC_MICROEXPANSION_STRAIN, 0.0);
		} else if ((Double) cv.get(MicroplaneConstModelMicrostretch.D_KMIC_MICROEXPANSION_STRAIN) > 0.0) {
			double aux13 = mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION_STRAIN) / (Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION_STRAIN);
			double aux14 = mat.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_MICROEXPANSION_STRAIN) * Math.exp(mat.getMaterialValues(StretchPolarMicroplaneDamage.BETA_MICROEXPANSION_STRAIN) * (mat.getMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION_STRAIN) - (Double) cv.get(MicroplaneConstModelMicrostretch.KMIC_MICROEXPANSION_STRAIN)));
			double aux15 = 1.0 - aux13 * (1.0 - mat.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_MICROEXPANSION_STRAIN) + aux14);
			cv.put(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION_STRAIN, aux15);
		} else if (Math.abs((Double) cv.get(MicroplaneConstModelMicrostretch.D_KMIC_MICROEXPANSION_STRAIN)) <= this.zero) {
			cv.put(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION_STRAIN, previous.get(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION_STRAIN));
		}
	}
	
	/** 
	 * Returns the skew-symmetric tangential, symmetric tangential and normal stress in the microplanes.
	 * @param mat  The material.
	 * @param cv  The map with the constitutive variables
	 * @param previous  The map with the previous constitutive variables
	 */
	private void getStress(Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		double stressNormal = 0.0;
		double stressTanSym1 = 0.0;
		double stressTanSym2 = 0.0;
		double stressTanSym3 = 0.0;
		double stressTanSkewSym1 = 0.0;
		double stressTanSkewSym2 = 0.0;
		double stressTanSkewSym3 = 0.0;
		double strainNormal = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(0);
		double strainTanSym1 = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(1);
		double strainTanSym2 = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(2);
		double strainTanSym3 = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(3);
		double strainTanSkewSym1 = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(4);
		double strainTanSkewSym2 = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(5);
		double strainTanSkewSym3 = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(6);
		double microexpansion = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(14);		
		stressNormal = (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN)) * (((StretchPolarMicroplaneDamage) mat).getEnu() * strainNormal) + (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION_STRAIN)) * (((StretchPolarMicroplaneDamage) mat).getEphiGamma() * microexpansion);
		stressTanSym1 = (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN)) * ((StretchPolarMicroplaneDamage) mat).getEtuSym() * strainTanSym1;
		stressTanSym2 = (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN)) * ((StretchPolarMicroplaneDamage) mat).getEtuSym() * strainTanSym2;
		stressTanSym3 = (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN)) * ((StretchPolarMicroplaneDamage) mat).getEtuSym() * strainTanSym3;
		stressTanSkewSym1 = (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN)) * ((StretchPolarMicroplaneDamage) mat).getEtuSkw() * strainTanSkewSym1;
		stressTanSkewSym2 = (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN)) * ((StretchPolarMicroplaneDamage) mat).getEtuSkw() * strainTanSkewSym2;
		stressTanSkewSym3 = (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_STRAIN)) * ((StretchPolarMicroplaneDamage) mat).getEtuSkw() * strainTanSkewSym3;
		((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).setElement(0, stressNormal);
		((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).setElement(1, stressTanSym1);
		((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).setElement(2, stressTanSym2);
		((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).setElement(3, stressTanSym3);
		((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).setElement(4, stressTanSkewSym1);
		((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).setElement(5, stressTanSkewSym2);
		((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).setElement(6, stressTanSkewSym3);			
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
		double curvatureNormal = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(7);
		double curvatureTanSym1 = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(8);
		double curvatureTanSym2 = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(9);
		double curvatureTanSym3 = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(10);
		double curvatureTanSkewSym1 = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(11);
		double curvatureTanSkewSym2 = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(12);
		double curvatureTanSkewSym3 = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(13);
		coupleStressNormal = (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_CURVATURE)) * ((StretchPolarMicroplaneDamage) mat).getEnphi() * curvatureNormal;
		coupleStressTanSym1 = (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_CURVATURE)) * ((StretchPolarMicroplaneDamage) mat).getEtphiSym() * curvatureTanSym1;
		coupleStressTanSym2 = (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_CURVATURE)) * ((StretchPolarMicroplaneDamage) mat).getEtphiSym() * curvatureTanSym2;
		coupleStressTanSym3 = (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_CURVATURE)) * ((StretchPolarMicroplaneDamage) mat).getEtphiSym() * curvatureTanSym3;
		coupleStressTanSkewSym1 = (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_CURVATURE)) * ((StretchPolarMicroplaneDamage) mat).getEtphiSkw() * curvatureTanSkewSym1;
		coupleStressTanSkewSym2 = (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_CURVATURE)) * ((StretchPolarMicroplaneDamage) mat).getEtphiSkw() * curvatureTanSkewSym2;
		coupleStressTanSkewSym3 = (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_CURVATURE)) * ((StretchPolarMicroplaneDamage) mat).getEtphiSkw() * curvatureTanSkewSym3;
		((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).setElement(7, coupleStressNormal);
		((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).setElement(8, coupleStressTanSym1);
		((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).setElement(9, coupleStressTanSym2);
		((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).setElement(10, coupleStressTanSym3);
		((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).setElement(11, coupleStressTanSkewSym1);
		((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).setElement(12, coupleStressTanSkewSym2);
		((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).setElement(13, coupleStressTanSkewSym3);			
	}
	
	/** 
	 * Returns the microstress in the microplanes.
	 * @param mat  The material.
	 * @param cv  The map with the constitutive variables
	 * @param previous  The map with the previous constitutive variables
	 */
	private void getMicrostress(Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		double microstress = 0.0;
		double strainNormal = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(0);
		double microexpansion = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(14);
		microstress = (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION)) * (((StretchPolarMicroplaneDamage) mat).getEphi() * microexpansion) + (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION_STRAIN)) * (((StretchPolarMicroplaneDamage) mat).getEphiGamma() * strainNormal);
		((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).setElement(14, microstress);
					
	}
	
	/** 
	 * Returns the microforce in the microplanes.
	 * @param mat  The material.
	 * @param cv  The map with the constitutive variables
	 * @param previous  The map with the previous constitutive variables
	 */
	private void getMicroforce(Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		double microforce = 0.0;
		double microexpansionGrad = ((IVector) cv.get(MicroplaneConstModelMicrostretch.STRAINS)).getElement(15);
		microforce = (1.0 - (Double) cv.get(MicroplaneConstModelMicrostretch.DMIC_MICROEXPANSION_GRAD)) * ((StretchPolarMicroplaneDamage) mat).getEphiGrad() * microexpansionGrad;			
		((IVector) cv.get(MicroplaneConstModelMicrostretch.STRESS)).setElement(15, microforce);					
	}
	
	/** {@inheritDoc} */
	public boolean isCombinable(AnalysisModel am) {
		if (am instanceof LineStretch 
			|| am instanceof StretchPolarPlaneStress) {
			return true;
		}
		return false;
	}

}
