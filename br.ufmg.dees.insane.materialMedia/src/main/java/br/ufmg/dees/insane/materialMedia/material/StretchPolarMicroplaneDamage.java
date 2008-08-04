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
import br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModelLeukart;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/** 
 * A class representing a microplane damage material to the microstretch continuum  .
 * @author Jamile Fuina
 * @since 04/08/2008
 */
public class StretchPolarMicroplaneDamage extends MicromorphicMaterial {

	private static final long serialVersionUID = 1L;
	
	/* The keys for the Map. */
	/** Parameter that represents the maximum possible degradation.*/
	public static final String ALFA = "alfa";
	
	/** Parameter that governs the shape of the softening branch.*/
	public static final String BETA = "beta";
	
	/** Parameter that represents the damage threshold.*/
	public static final String KO = "ko";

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
	 * @param alpha The proportionality coefficient among strain and stress antisymmetric tensors.
	 * @param eta The proportionality coefficient among strain and couple-stress antisymmetric tensors.
	 * @param lf The characteristic length of the Material to the bending.
	 * @param lt The characteristic length of the Material to the torsion.
	 * @param h The proportionality coefficient among the microstress and the increment of microstretch.
	 * @param c The parameter that relates the normal strains with the microstretch.
	 * @param la The characteristic length of the Material to the tension.
	 * @param alfa Parameter that represents the maximum possible degradation.
	 * @param beta Parameter that governs the shape of the softening branch.
	 * @param ko Parameter that represents the damage threshold.	 
	 */
	public StretchPolarMicroplaneDamage(double elast, double nu, double alpha, double eta, double lf, double lt, double h, double c, double la, double alfa, double beta, double ko) {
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
		this.setMaterialValues(StretchPolarMicroplaneDamage.ALFA, alfa);
		this.setMaterialValues(StretchPolarMicroplaneDamage.BETA, beta);
		this.setMaterialValues(StretchPolarMicroplaneDamage.KO, ko);		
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
	 * Returns the antisymmetric elasticity modulus in the tangential direction to the microplane related with the translatory motions .
	 * @return the antisymmetric elasticity modulus in the tangential direction to the microplane related with the translatory motions .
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
		pt.setElement(1, 3, (this.getMaterialValues(MicromorphicMaterial.ETA).doubleValue()));
		pt.setElement(1, 4, (this.getMaterialValues(MicromorphicMaterial.LENGTH_TORSION).doubleValue()));
		pt.setElement(1, 5, (this.getMaterialValues(MicromorphicMaterial.ETA).doubleValue()));
		pt.setElement(2, 0, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(2, 1, (this.getMaterialValues(Material.POISSON).doubleValue()));
		pt.setElement(2, 2, (this.getMaterialValues(Material.ELASTICITY).doubleValue()));
		pt.setElement(2, 3, (this.getMaterialValues(MicromorphicMaterial.ETA).doubleValue()));
		pt.setElement(2, 4, (this.getMaterialValues(MicromorphicMaterial.ETA).doubleValue()));
		pt.setElement(2, 5, (this.getMaterialValues(MicromorphicMaterial.LENGTH_TORSION).doubleValue()));
		pt.setElement(3, 0, (this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING).doubleValue()));
		pt.setElement(3, 1, (this.getMaterialValues(MicromorphicMaterial.ALPHA).doubleValue()));
		pt.setElement(3, 2, (this.getMaterialValues(MicromorphicMaterial.ALPHA).doubleValue()));
		pt.setElement(3, 3, this.getShearModulus());
		pt.setElement(3, 4, (this.getMaterialValues(MicromorphicMaterial.H).doubleValue()));
		pt.setElement(3, 5, (this.getMaterialValues(MicromorphicMaterial.C).doubleValue()));
		pt.setElement(4, 0, (this.getMaterialValues(MicromorphicMaterial.ALPHA).doubleValue()));
		pt.setElement(4, 1, (this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING).doubleValue()));
		pt.setElement(4, 2, (this.getMaterialValues(MicromorphicMaterial.ALPHA).doubleValue()));
		pt.setElement(4, 3, (this.getMaterialValues(StretchPolarMicroplaneDamage.ALFA).doubleValue()));
		pt.setElement(4, 4, this.getShearModulus());
		pt.setElement(4, 5, (this.getMaterialValues(MicromorphicMaterial.LENGTH_TENSION).doubleValue()));
		pt.setElement(5, 0, (this.getMaterialValues(MicromorphicMaterial.ALPHA).doubleValue()));
		pt.setElement(5, 1, (this.getMaterialValues(MicromorphicMaterial.ALPHA).doubleValue()));
		pt.setElement(5, 2, (this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING).doubleValue()));
		pt.setElement(5, 3, (this.getMaterialValues(StretchPolarMicroplaneDamage.BETA).doubleValue()));
		pt.setElement(5, 4, (this.getMaterialValues(StretchPolarMicroplaneDamage.KO).doubleValue()));
		pt.setElement(5, 5, this.getShearModulus());
		return pt;
	}
	
	/** {@inheritDoc} */
	@Override
	public ArrayList<ConstitutiveModel> getConstitutiveModels() {
		ArrayList<ConstitutiveModel> al = new ArrayList<ConstitutiveModel>();
		al.add(new MicroplaneConstModelLeukart());	// trocar para o modelo constitutivo correto
		return al;
	}

}
