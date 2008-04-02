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
package br.ufmg.dees.insane.model.prep.mesh.material;

import java.io.Serializable;
import java.util.HashMap;

/** 
 * A class representing Material's Polar Von Mises.
 * @author Jamile Fuina, Flavio Fonseca
 * @since 15/11/2005, last modified September 2007
 */
public class MeshPolarVonMises extends MeshVonMises implements Serializable {

	private static final long serialVersionUID = 1L;
	
	/* The keys for the Map. */
    /** Proportionality coefficient among strain and stress antisymmetric tensors.*/
	public static final String ALPHA = "ALPHA";
	
	/** Proportionality coefficient among strain and couple-stress antisymmetric tensors.*/
	public static final String ETA = "ETA";
	
	/** Characteristic length of the Material to the bending.*/
	public static final String LENGTH_BENDING = "LENGTH_BENDING";
	
	/** Characteristic length of the Material to the torsion. */
	public static final String LENGTH_TORSION = "LENGTH_TORSION";

	/**
	 * Constructs a Polar Von Mises Material and sets its label to "PolarVonMises". 
	 * @param elast The modulus of elasticity.
	 * @param hardening The hardening modulus.
	 * @param ni The Poisson's ratio.
	 * @param fy The yielding stress .
	 * @param alpha The proportionality coefficient among strain and stress antisymmetric tensors.
	 * @param eta The proportionality coefficient among strain and couple-stress antisymmetric tensors.
	 * @param lf The characteristic length of the Material to the bending.
	 * @param lt The characteristic length of the Material to the torsion.
	 */
	public MeshPolarVonMises(double elast, double hardening, double ni, double fy, double alpha, double eta, double lf, double lt) {
		this.setLabel("PolarVonMises");
		this.setMatContitutiveModel("ElastoPlasticConstModel");
		this.setMaterialValues(new HashMap<String, Double>(8)); 
		this.setMaterialValues(MeshVonMises.ELASTICITY, elast);
		this.setMaterialValues(MeshVonMises.HARDENING_MODULUS, hardening);
		this.setMaterialValues(MeshVonMises.POISSON, ni);
		this.setMaterialValues(MeshVonMises.YIELDING, fy);
		this.setMaterialValues(MeshPolarMaterial.ALPHA, alpha);
		this.setMaterialValues(MeshPolarMaterial.ETA, eta);
		this.setMaterialValues(MeshPolarMaterial.LENGTH_BENDING, lf);
		this.setMaterialValues(MeshPolarMaterial.LENGTH_TORSION, lt);
	}
}
