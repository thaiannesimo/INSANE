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
package br.ufmg.dees.insane.materialMedia.material;

import java.util.ArrayList;
import java.util.HashMap;

import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModelMicrostretch;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/** 
 * A class representing a microplane damage material to the microstretch continuum  .
 * @author Jamile Fuina
 * @since 04/08/2008
 */
public class StretchPolarMicroplaneDamage extends MicromorphicMaterial {

	private static final long serialVersionUID = 1L;
	
	/* The keys for the Map. */
	/** Parameter that represents the maximum possible degradation related with the translatory motions.*/
	public static final String ALFA_STRAIN = "ALFA_STRAIN";
	
	/** Parameter that represents the maximum possible degradation related with the micropolar rotations.*/
	public static final String ALFA_CURVATURE = "ALFA_CURVATURE";
	
	/** Parameter that represents the maximum possible degradation related with the volumetric microexpansion.*/
	public static final String ALFA_MICROEXPANSION = "ALFA_MICROEXPANSION";
	
	/** Parameter that represents the maximum possible degradation related with the gradient of the volumetric microexpansion.*/
	public static final String ALFA_MICROEXPANSION_GRAD = "ALFA_MICROEXPANSION_GRAD";
	
	/** Parameter that represents the maximum possible degradation related with the translatory motions and volumetric microexpansion.*/
	public static final String ALFA_MICROEXPANSION_STRAIN = "ALFA_MICROEXPANSION_STRAIN";
	
	/** Parameter that governs the shape of the softening branch related with the translatory motions.*/
	public static final String BETA_STRAIN = "BETA_STRAIN";
	
	/** Parameter that governs the shape of the softening branch related with the micropolar rotations.*/
	public static final String BETA_CURVATURE = "BETA_CURVATURE";
	
	/** Parameter that governs the shape of the softening branch related with the volumetric microexpansion.*/
	public static final String BETA_MICROEXPANSION = "BETA_MICROEXPANSION";
	
	/** Parameter that governs the shape of the softening branch related with the gradient of the volumetric microexpansion.*/
	public static final String BETA_MICROEXPANSION_GRAD = "BETA_MICROEXPANSION_GRAD";
	
	/** Parameter that governs the shape of the softening branch related with the translatory motions and volumetric microexpansion.*/
	public static final String BETA_MICROEXPANSION_STRAIN = "BETA_MICROEXPANSION_STRAIN";
	
	/** Parameter that represents the damage threshold related with the translatory motions .*/
	public static final String KO_STRAIN = "KO_STRAIN";
	
	/** Parameter that represents the damage threshold related with the micropolar rotations.*/
	public static final String KO_CURVATURE = "KO_CURVATURE";
	
	/** Parameter that represents the damage threshold related with the volumetric microexpansion.*/
	public static final String KO_MICROEXPANSION = "KO_MICROEXPANSION";	
	
	/** Parameter that represents the damage threshold related with the gradient of the volumetric microexpansion.*/
	public static final String KO_MICROEXPANSION_GRAD = "KO_MICROEXPANSION_GRAD";
	
	/** Parameter that represents the damage threshold related with the translatory motions and volumetric microexpansion.*/
	public static final String KO_MICROEXPANSION_STRAIN = "KO_MICROEXPANSION_STRAIN";	
	
	

	/**
	 * Constructs a material with the microstretch continuum used in the microplane damage constitutive model.
	 */
	public StretchPolarMicroplaneDamage() {
		this.setLabel("StretchPolarMicroplaneDamage");
		this.setMaterialValues(new HashMap<String, Double>(30));
	}

	/**
	 * Constructs a material with the microstretch continuum used in the microplane damage constitutive model.
	 * @param elast The modulus of elasticity of this Material.
	 * @param nu The modulus of Poisson of this Material.
	 * @param alpha The proportionality coefficient among strain and stress skew-symmetric tensors.
	 * @param eta The proportionality coefficient among strain and couple-stress skew-symmetric tensors.
	 * @param lf The characteristic length of the Material to the bending.
	 * @param lt The characteristic length of the Material to the torsion.
	 * @param h The proportionality coefficient among the microstress and the increment of microstretch.
	 * @param c The parameter that relates the normal strains with the microstretch.
	 * @param la The characteristic length of the Material to the tension.
	 * @param alfaStrain Parameter that represents the maximum possible degradation related with the translatory motions.
	 * @param alfaCurvature Parameter that represents the maximum possible degradation elated with the micropolar rotations.
	 * @param alfaMicroexpansion Parameter that represents the maximum possible degradation related with the volumetric microexpansion.
	 * @param alfaMicroexpansionGrad Parameter that represents the maximum possible degradation related with the gradient of the volumetric microexpansion.
	 * @param alfaMicroexpansionStrain Parameter that represents the maximum possible degradation related with the translatory motions and volumetric microexpansion.
	 * @param betaStrain Parameter that governs the shape of the softening branch related with the translatory motions.
	 * @param betaCurvature Parameter that governs the shape of the softening branch related with the micropolar rotations.
	 * @param betaMicroexpansion Parameter that governs the shape of the softening branch related with the volumetric microexpansion.
	 * @param betaMicroexpansionGrad Parameter that governs the shape of the softening branch related with the gradient of the volumetric microexpansion.
	 * @param betaMicroexpansionStrain Parameter that governs the shape of the softening branch related with the translatory motions and volumetric microexpansion.
	 * @param koStrain Parameter that represents the damage threshold related with the translatory motions.	 
	 * @param koCurvature Parameter that represents the damage threshold related with the micropolar rotations.
	 * @param koMicroexpansion Parameter that represents the damage threshold related with the volumetric microexpansion.
	 * @param koMicroexpansionGrad Parameter that represents the damage threshold related with the gradient of the volumetric microexpansion.
	 * @param koMicroexpansionStrain Parameter that represents the damage threshold related with the translatory motions and volumetric microexpansion.
	 */
	public StretchPolarMicroplaneDamage(double elast, double nu, double alpha, double alfaStrain, double alfaCurvature, double alfaMicroexpansion, double alfaMicroexpansionGrad, double alfaMicroexpansionStrain, double eta, double lf, double lt, double h, double c,
			double la, double betaStrain, double betaCurvature, double betaMicroexpansion, double betaMicroexpansionGrad, double betaMicroexpansionStrain, double koStrain, double koCurvature, double koMicroexpansion, double koMicroexpansionGrad, double koMicroexpansionStrain) {
		this.setLabel("StretchPolarMicroplaneDamage");
		this.setMaterialValues(new HashMap<String, Double>(30));
		this.setMaterialValues(Material.ELASTICITY, elast);
		this.setMaterialValues(Material.POISSON, nu);
		this.setMaterialValues(MicromorphicMaterial.ALPHA, alpha);
		this.setMaterialValues(MicromorphicMaterial.ETA, eta);
		this.setMaterialValues(MicromorphicMaterial.LENGTH_BENDING, lf);
		this.setMaterialValues(MicromorphicMaterial.LENGTH_TORSION, lt);
		this.setMaterialValues(MicromorphicMaterial.H, h);
		this.setMaterialValues(MicromorphicMaterial.C, c);
		this.setMaterialValues(MicromorphicMaterial.LENGTH_TENSION, la);
		this.setMaterialValues(StretchPolarMicroplaneDamage.ALFA_STRAIN, alfaStrain);
		this.setMaterialValues(StretchPolarMicroplaneDamage.ALFA_CURVATURE, alfaCurvature);
		this.setMaterialValues(StretchPolarMicroplaneDamage.ALFA_MICROEXPANSION, alfaMicroexpansion);
		this.setMaterialValues(StretchPolarMicroplaneDamage.ALFA_MICROEXPANSION_GRAD, alfaMicroexpansionGrad);
		this.setMaterialValues(StretchPolarMicroplaneDamage.ALFA_MICROEXPANSION_STRAIN, alfaMicroexpansionStrain);
		this.setMaterialValues(StretchPolarMicroplaneDamage.BETA_STRAIN, betaStrain);
		this.setMaterialValues(StretchPolarMicroplaneDamage.BETA_CURVATURE, betaCurvature);
		this.setMaterialValues(StretchPolarMicroplaneDamage.BETA_MICROEXPANSION, betaMicroexpansion);
		this.setMaterialValues(StretchPolarMicroplaneDamage.BETA_MICROEXPANSION_GRAD, betaMicroexpansionGrad);
		this.setMaterialValues(StretchPolarMicroplaneDamage.BETA_MICROEXPANSION_STRAIN, betaMicroexpansionStrain);
		this.setMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN, koStrain);		
		this.setMaterialValues(StretchPolarMicroplaneDamage.KO_CURVATURE, koCurvature);
		this.setMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION, koMicroexpansion);
		this.setMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION_GRAD, koMicroexpansionGrad);
		this.setMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION_STRAIN, koMicroexpansionStrain);
	}

	/** 
	 * Returns the elasticity modulus in the normal direction to the microplane related with the translatory motions .
	 * @return the elasticity modulus in the normal direction to the microplane related with the translatory motions .
	 */
	public double getEnu() {
		double lambda =  (this.getMaterialValues(Material.ELASTICITY) * this.getMaterialValues(Material.POISSON)) / ((1.0 - 2.0 * this.getMaterialValues(Material.POISSON)) * (1.0 + this.getMaterialValues(Material.POISSON)));
		double g = this.getShearModulus();
		double enu = 3.0 * (lambda + (this.getMaterialValues(MicromorphicMaterial.C) * this.getMaterialValues(MicromorphicMaterial.C) / this.getMaterialValues(MicromorphicMaterial.H))) + 2.0 * g;
		return enu;
	}

	/** 
	 * Returns the elasticity modulus responsible for the coupling between the largenesses in the normal direction to the microplane and due to volumetric expansion.
	 * @return the elasticity modulus responsible for the coupling between the largenesses in the normal direction to the microplane and due to volumetric expansion.
	 */
	public double getEphiGamma() {
		return this.getMaterialValues(MicromorphicMaterial.C);
	}
	
	/** 
	 * Returns the symmetric elasticity modulus in the tangential direction to the microplane related with the translatory motions .
	 * @return the symmetric elasticity modulus in the tangential direction to the microplane related with the translatory motions .
	 */
	public double getEtuSym() {
		double lambda =  (this.getMaterialValues(Material.ELASTICITY) * this.getMaterialValues(Material.POISSON)) / ((1.0 - 2.0 * this.getMaterialValues(Material.POISSON)) * (1.0 + this.getMaterialValues(Material.POISSON)));
		double g = this.getShearModulus();
		double etuSym = (2.0 * g) - 2.0 * (lambda + (this.getMaterialValues(MicromorphicMaterial.C) * this.getMaterialValues(MicromorphicMaterial.C) / this.getMaterialValues(MicromorphicMaterial.H)));
		return etuSym;
	}
	
	/** 
	 * Returns the skew-symmetric elasticity modulus in the tangential direction to the microplane related with the translatory motions .
	 * @return the skew-symmetric elasticity modulus in the tangential direction to the microplane related with the translatory motions .
	 */
	public double getEtuSkw() {
		return (2.0 * this.getMaterialValues(MicromorphicMaterial.ALPHA));
	}
	
	/** 
	 * Returns the elasticity modulus in the normal direction to the microplane related with the micropolar rotations.
	 * @return the elasticity modulus in the normal direction to the microplane related with the micropolar rotations.
	 */
	public double getEnphi() {
		double g = this.getShearModulus();
		double num =  (2.0 * g * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING) * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING) * this.getMaterialValues(MicromorphicMaterial.ETA)) * (this.getMaterialValues(MicromorphicMaterial.ETA) * (this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING) * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING) - 2.0 * this.getMaterialValues(MicromorphicMaterial.LENGTH_TORSION) * this.getMaterialValues(MicromorphicMaterial.LENGTH_TORSION)) + g * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING) * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING) * this.getMaterialValues(MicromorphicMaterial.LENGTH_TORSION) * this.getMaterialValues(MicromorphicMaterial.LENGTH_TORSION));
		double denom = (g * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING) * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING) - 2.0 * this.getMaterialValues(MicromorphicMaterial.ETA)) * (this.getMaterialValues(MicromorphicMaterial.ETA) * (3.0 * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING) * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING) - 4.0 * this.getMaterialValues(MicromorphicMaterial.LENGTH_TORSION) * this.getMaterialValues(MicromorphicMaterial.LENGTH_TORSION)) + 2.0 * g * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING) * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING) * this.getMaterialValues(MicromorphicMaterial.LENGTH_TORSION) * this.getMaterialValues(MicromorphicMaterial.LENGTH_TORSION));
		double e1 = num / denom;		
		double enphi = (3.0 * e1) + (2.0 * g * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING) * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING) * this.getMaterialValues(MicromorphicMaterial.ETA)) / (2.0 * this.getMaterialValues(MicromorphicMaterial.ETA) - g * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING) * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING));
		return enphi;
	}
	
	/** 
	 * Returns the symmetric elasticity modulus in the tangential direction to the microplane related with the micropolar rotations.
	 * @return the symmetric elasticity modulus in the tangential direction to the microplane related with the micropolar rotations.
	 */
	public double getEtphiSym() {
		double g = this.getShearModulus();
		double num =  (2.0 * g * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING) * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING) * this.getMaterialValues(MicromorphicMaterial.ETA)) * (this.getMaterialValues(MicromorphicMaterial.ETA) * (this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING) * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING) - 2.0 * this.getMaterialValues(MicromorphicMaterial.LENGTH_TORSION) * this.getMaterialValues(MicromorphicMaterial.LENGTH_TORSION)) + g * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING) * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING) * this.getMaterialValues(MicromorphicMaterial.LENGTH_TORSION) * this.getMaterialValues(MicromorphicMaterial.LENGTH_TORSION));
		double denom = (g * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING) * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING) - 2.0 * this.getMaterialValues(MicromorphicMaterial.ETA)) * (this.getMaterialValues(MicromorphicMaterial.ETA) * (3.0 * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING) * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING) - 4.0 * this.getMaterialValues(MicromorphicMaterial.LENGTH_TORSION) * this.getMaterialValues(MicromorphicMaterial.LENGTH_TORSION)) + 2.0 * g * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING) * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING) * this.getMaterialValues(MicromorphicMaterial.LENGTH_TORSION) * this.getMaterialValues(MicromorphicMaterial.LENGTH_TORSION));
		double e1 = num / denom;		
		double etphiSym = (2.0 * g * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING) * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING) * this.getMaterialValues(MicromorphicMaterial.ETA)) / (2.0 * this.getMaterialValues(MicromorphicMaterial.ETA) - g * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING) * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING)) - (2.0 * e1);
		return etphiSym;
	}
	
	/** 
	 * Returns the skew-symmetric elasticity modulus in the tangential direction to the microplane related with the micropolar rotations.
	 * @return the skew-symmetric elasticity modulus in the tangential direction to the microplane related with the micropolar rotations.
	 */
	public double getEtphiSkw() {
		return (2.0 * this.getMaterialValues(MicromorphicMaterial.ETA));
	}
	
	/** 
	 * Returns the elasticity modulus due to volumetric expansion.
	 * @return the elasticity modulus due to volumetric expansion.
	 */
	public double getEphi() {
		return (this.getMaterialValues(MicromorphicMaterial.H) / 3.0);
	}
	
	/** 
	 * Returns the elasticity modulus due to volumetric expansion gradient.
	 * @return the elasticity modulus due to volumetric expansion gradient.
	 */
	public double getEphiGrad() {
		double g = this.getShearModulus();
		return (2.0 * g * this.getMaterialValues(MicromorphicMaterial.LENGTH_TENSION) * this.getMaterialValues(MicromorphicMaterial.LENGTH_TENSION));
	}
	
	
	
	/** {@inheritDoc} */
	@Override
	public ArrayList<ConstitutiveModel> getConstitutiveModels() {
		ArrayList<ConstitutiveModel> al = new ArrayList<ConstitutiveModel>();
		al.add(new MicroplaneConstModelMicrostretch());	
		return al;
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix getPt() {
		IMatrix pt = new IMatrix(6, 6);
		pt.setZero();
		pt.setElement(0, 0, (this.getMaterialValues(Material.ELASTICITY).doubleValue()));
		pt.setElement(0, 1, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(0, 2, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(0, 3, (this.getMaterialValues(MicromorphicMaterial.LENGTH_TORSION).doubleValue()));
		pt.setElement(0, 4, (this.getMaterialValues(MicromorphicMaterial.ETA).doubleValue()));
		pt.setElement(0, 5, (this.getMaterialValues(MicromorphicMaterial.ETA).doubleValue()));
		pt.setElement(1, 0, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(1, 1, (this.getMaterialValues(Material.ELASTICITY).doubleValue()));
		pt.setElement(1, 2, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(1, 3, (this.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_STRAIN).doubleValue()));
		pt.setElement(1, 4, (this.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_CURVATURE).doubleValue()));
		pt.setElement(1, 5, (this.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_MICROEXPANSION).doubleValue()));
		pt.setElement(2, 0, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(2, 1, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(2, 2, (this.getMaterialValues(Material.ELASTICITY).doubleValue()));
		pt.setElement(2, 3, (this.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_MICROEXPANSION_GRAD).doubleValue()));
		pt.setElement(2, 4, (this.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_MICROEXPANSION_STRAIN).doubleValue()));
		pt.setElement(2, 5, (this.getMaterialValues(StretchPolarMicroplaneDamage.BETA_STRAIN).doubleValue()));
		pt.setElement(3, 0, (this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING).doubleValue()));
		pt.setElement(3, 1, (this.getMaterialValues(MicromorphicMaterial.ALPHA).doubleValue()));
		pt.setElement(3, 2, (this.getMaterialValues(MicromorphicMaterial.ALPHA).doubleValue()));
		pt.setElement(3, 3, this.getShearModulus());
		pt.setElement(3, 4, (this.getMaterialValues(MicromorphicMaterial.H).doubleValue()));
		pt.setElement(3, 5, (this.getMaterialValues(MicromorphicMaterial.C).doubleValue()));
		pt.setElement(4, 0, (this.getMaterialValues(StretchPolarMicroplaneDamage.BETA_CURVATURE).doubleValue()));
		pt.setElement(4, 1, (this.getMaterialValues(StretchPolarMicroplaneDamage.BETA_MICROEXPANSION).doubleValue()));
		pt.setElement(4, 2, (this.getMaterialValues(StretchPolarMicroplaneDamage.BETA_MICROEXPANSION_GRAD).doubleValue()));
		pt.setElement(4, 3, (this.getMaterialValues(StretchPolarMicroplaneDamage.BETA_MICROEXPANSION_STRAIN).doubleValue()));
		pt.setElement(4, 4, this.getShearModulus());
		pt.setElement(4, 5, (this.getMaterialValues(MicromorphicMaterial.LENGTH_TENSION).doubleValue()));
		pt.setElement(5, 0, (this.getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN).doubleValue()));
		pt.setElement(5, 1, (this.getMaterialValues(StretchPolarMicroplaneDamage.KO_CURVATURE).doubleValue()));
		pt.setElement(5, 2, (this.getMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION).doubleValue()));
		pt.setElement(5, 3, (this.getMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION_GRAD).doubleValue()));
		pt.setElement(5, 4, (this.getMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION_STRAIN).doubleValue()));
		pt.setElement(5, 5, this.getShearModulus());
		return pt;
	}	

}
