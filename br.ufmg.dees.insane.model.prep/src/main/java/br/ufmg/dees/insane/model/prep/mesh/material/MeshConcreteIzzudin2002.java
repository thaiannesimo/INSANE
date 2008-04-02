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
 * A class representing ConcreteIzzudin2002.
 * @author Marcos Fonseca, Flavio Fonseca
 * @since 07/12/2005, last modified September 2007
 */
public class MeshConcreteIzzudin2002 extends MeshConcrete implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs a ConcreteIzzudin2002 Material and sets its Keys. 
	 * @param fc fc
	 * @param ec0 ec0
	 * @param ni ni
	 * @param shearfactor shearfactor
	 */
	public MeshConcreteIzzudin2002(double fc, double ec0, double ni, double shearfactor) {
		this.setLabel("ConcreteIzzudin2002");
		this.setMatContitutiveModel("LinearElasticConstModel");
		this.setMaterialValues(new HashMap<String, Double>(4));
		this.setMaterialValues(MeshConcrete.F_C, fc);
		this.setMaterialValues(MeshConcrete.E_C0, ec0);
		this.setMaterialValues(MeshMaterial.POISSON, 0.2);
		this.setMaterialValues(MeshMaterial.SHEAR_FACTOR, 1.0);
	}	
}
