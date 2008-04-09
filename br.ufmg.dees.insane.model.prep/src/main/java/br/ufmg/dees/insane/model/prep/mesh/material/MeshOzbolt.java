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
 * A class representing Ozbolt.
 * @author Jamile Fuina
 * @since 09/04/2008
 */
public class MeshOzbolt extends MeshMicroplaneMaterial implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs a material used in the microplane constitutive model and sets its type to "Ozbolt",
	 * its elasticity modulus to elast, its poisson ratio to nu and empirical constants of the material.
	 * @param elast elast
	 * @param nu nu
	 * @param a1 a1
	 * @param p1 p1
	 * @param a a
	 * @param b b
	 * @param p p
	 * @param q q
	 * @param a2 a2
	 * @param p2 p2
	 * @param p3 p3
	 * @param etaO eta0
	 * @param ka ka
	 * @param a30 a30
	 */
	public MeshOzbolt(double elast, double nu, double a1, double p1, double a, double b, double p, double q, double a2, double p2, double p3, double etaO, double ka, double a30) {
		this.setLabel("Ozbolt");
		this.setMatContitutiveModel("MicroplaneConstModelOzbolt");
		this.setMaterialValues(new HashMap<String, Double>(14, 1)); 
		this.setMaterialValues(MeshMicroplaneMaterial.A1, a1);
		this.setMaterialValues(MeshMicroplaneMaterial.P1, p1);
		this.setMaterialValues(MeshMicroplaneMaterial.A, a);
		this.setMaterialValues(MeshMicroplaneMaterial.B, b);
		this.setMaterialValues(MeshMicroplaneMaterial.P, p);
		this.setMaterialValues(MeshMicroplaneMaterial.Q, q);
		this.setMaterialValues(MeshMicroplaneMaterial.A2, a2);
		this.setMaterialValues(MeshMicroplaneMaterial.P2, p2);
		this.setMaterialValues(MeshMicroplaneMaterial.P3, p3);
		this.setMaterialValues(MeshMicroplaneMaterial.ETAO, etaO);
		this.setMaterialValues(MeshMicroplaneMaterial.KA, ka);
		this.setMaterialValues(MeshMicroplaneMaterial.A30, a30);
		this.setMaterialValues(MeshMaterial.POISSON, nu);
		this.setMaterialValues(MeshMaterial.ELASTICITY, elast);
	}

}
