/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2005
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
import java.util.HashMap;

/** 
 * A class representing ConcreteSun1993
 * @author Marcos Fonseca, Flavio Fonseca
 * @since 11/12/2005, last modified September 2007
 */
public class MeshConcreteSun1993 extends  MeshConcrete implements Serializable {


	private static final long serialVersionUID = 1L;

	/**
	 * Constructs a ConcreteSun1993 Material and sets its keys.
	 */
	public MeshConcreteSun1993(double Fc, double ni, double shearfactor) {
		this.label="ConcreteSun1993";
		this.materialValues = new HashMap<String, Double>(4,1);
		this.setMaterialValues(MeshConcrete.Fc, Fc);
		this.setMaterialValues(MeshMaterial.POISSON, ni);
		this.setMaterialValues(MeshMaterial.SHEAR_FACTOR, shearfactor);
	}
}