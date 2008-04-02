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
 * A class representing material CarreiraIngraffea.
 * @author Carvalho,Alda Carolina 
 * @since 01/05/2007
 */

public class MeshCarreiraIngraffea extends MeshConcrete implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs a BilinearDamage Material and sets its type to "CarreiraIngraffea",
	 * its elasticity modulus to E, its poisson ratio to ni and its beta to beta.
	 * @param e0 e0
	 * @param es es
	 * @param nu nu
	 * @param fc fc
	 * @param ec ec
	 * @param ft ft
	 * @param gf gf
	 * @param b b
	 */
	public MeshCarreiraIngraffea(double e0, double es, double nu, double fc, double ec, double ft, double gf, double b) {
		this.setLabel("CarreiraIngraffea");
		this.setMatContitutiveModel("LinearElasticConstModel");
		this.setMaterialValues(new HashMap<String, Double>(6)); 
		this.setMaterialValues(MeshConcrete.E0, e0);
		this.setMaterialValues(MeshConcrete.E_S, es);
		this.setMaterialValues(MeshMaterial.POISSON, nu);
		this.setMaterialValues(MeshConcrete.F_C, fc);
		this.setMaterialValues(MeshConcrete.E_C, fc);
		this.setMaterialValues(MeshConcrete.F_T, ft);
		this.setMaterialValues(MeshConcrete.GF, gf);
		this.setMaterialValues(MeshConcrete.BETA, b);
	}
}
