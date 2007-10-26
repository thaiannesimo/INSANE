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
package br.ufmg.dees.insane.model.prep.mesh.node;

import java.util.ArrayList;

import br.ufmg.dees.insane.model.prep.mesh.shape.Shape;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;

/**
 * A class representing a element Volume.
 * @author Samuel Penna, Roque Pitangueira
 * @since  October 2007, last modified October 2007
 */

public class MeshElementVolume extends MeshElementGeometricEntity implements java.io.Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs a ElementVolume and sets its list of nodes.
	 * @param nodes The nodes of this ElementVolume.
	 */
	public MeshElementVolume(ArrayList<MeshElementNode> nodes) {
		super(nodes);
	}

	/**
	 * Constructs a ElementVolume and sets its attributes
	 * @param nodes The nodes of this Volume
	 * @param shape The shape function of this Volume
	 * @param integrationPoints The integration points natural coordinates of this Volume in the parent element coordinates system
	 * @param weights The integration points weights of this Volume
	 */
	public MeshElementVolume(ArrayList<MeshElementNode> nodes, Shape shape, IMatrix integrationPoints, IVector weights){
		super(nodes, shape, integrationPoints, weights);
	}

	public MeshElementVolume() {
	}

}
