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
 * A class representing Material's Von Mises.
 * @author Jamile Fuina, Flavio Fonseca
 * @since 04/10/2005, last modified September 2007
 */
public class MeshVonMises extends MeshMaterial implements Serializable {

	private static final long serialVersionUID = 1L;

	/* The keys for the Map. */
	/** The isotropic hardening modulus of this Material.*/
	public static final String HARDENING_MODULUS = "HARDENING_MODULUS";
	
	/**
	 * 
	 * Default constructor.
	 */
	public MeshVonMises() {
	}

	/**
	 * Constructs a Von Mises Material and sets its type to "VonMises",
	 * its elasticity modulus to elast, its poisson ratio to ni, 
	 * its yielding stress to fy and its hardening modulus to hardening.
	 * @param elast elast
	 * @param hardening hardening
	 * @param ni ni
	 * @param fy fy
	 */
	public MeshVonMises(double elast, double hardening, double ni, double fy) {
		this.setLabel("VonMises");
		this.setMatContitutiveModel("ElastoPlasticConstModel");
		this.setMaterialValues(new HashMap<String, Double>(4));
		this.setMaterialValues(MeshVonMises.ELASTICITY, elast);
		this.setMaterialValues(MeshVonMises.HARDENING_MODULUS, hardening);
		this.setMaterialValues(MeshVonMises.POISSON, ni);
		this.setMaterialValues(MeshVonMises.YIELDING, fy);
	}
}
