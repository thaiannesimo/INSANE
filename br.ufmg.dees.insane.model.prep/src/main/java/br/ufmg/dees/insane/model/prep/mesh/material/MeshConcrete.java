/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.dees.ufmg.br/insane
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

/**
 * A class representing MicroplaneMaterial.
 *
 * @author Flavio Fonseca, Roque Pitangueira
 * @since September 2007
 */
public class MeshConcrete extends MeshMaterial implements Serializable {
	
	private static final long serialVersionUID = 1L;

	/** The Concrete Fck (MPa). */
	public static final String Fck = "Fck";
	
	/** The Concrete Fc. */
	public static final String Fc= "Fc";

	/** The Concrete crushing limit. */
	public static final String Ec0 = "Ec0";
	
	/** The Concrete Fcm. */
	public static final String Fcm = "Fcm";

	/** The Concrete Ecm. */
	public static final String Ecm = "Ecm";

	/** The Concrete Dc1. */
	public static final String Dc1 = "Dc1";

	/** The Concrete Dcu. */
	public static final String Dcu = "Dcu";
	
	/** The initial modulus of elasticity of this Material.*/
	public static final String E0 = "E0";
	
	/** The deformation relative to maximum compression stress of this Material.*/
	public static final String EpsilonC = "EpsilonC";

	/** The modulus of Poisson of this Material.*/
	public static final String POISSON = "POISSON";

	/**The factor of retention of this Material .*/
	public static final String BETA = "BETA";
		
	/**The tension resistance limit of this Material .*/
	public static final String Ft = "Ft";
	
	/**The fracture energy of this Material .*/
	public static final String gf = "gf";
	
	/** The modulus of elasticity of compression descending branch of this Material.*/
	public static final String Es = "Es";
	
	public static final String ec = "ec";
    public static final String et = "et";
    
		
}