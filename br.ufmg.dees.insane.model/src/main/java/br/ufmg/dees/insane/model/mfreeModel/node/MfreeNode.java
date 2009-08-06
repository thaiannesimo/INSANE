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

package br.ufmg.dees.insane.model.mfreeModel.node;

import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.mfreeModel.weight.MfreeWeight;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * A class representing a Mesh Free node (or field node).
 *
 * @author Ramon Silva, Roque Pitangueira
 * @since April 2008, last modified May 2009
 *
 */

public class MfreeNode extends Node implements java.io.Serializable {

	private static final long serialVersionUID = 1L;
	
	/** Nodal weight function. */
	private MfreeWeight nodeWeight;
	
	/**
	 * Constructs a free node.
	 */
	public MfreeNode() {
		super.clone();
	}
	
	/**
	 * Copy constructor for a free node.
	 * @param n the node to be copied.
	 */
	public MfreeNode(MfreeNode n) {
		this.nodeWeight = n.getWeight();
	}

	/**
	 * Returns the node's weight.
	 * @return The node's weight.
	 */
	public MfreeWeight getWeight() {
		return this.nodeWeight;
	}

	/**
	 * Sets the node's weight.
	 * @param w the node to be copied.
	 */
	public void setWeight(MfreeWeight w) {
		this.nodeWeight = w;
	}
	
//	/**
//	 * @param nodeWeight the nodeWeight to set
//	 */
//	public void setNodeWeight(MfreeWeight nodeWeight) {
//		this.nodeWeight = nodeWeight;
//	}

	
	/**
	 * @param x The point x.
	 * @return The weight function value for this node.
	 */
	public double getNodeWeight(IPoint3d x) {
		return this.nodeWeight.getPointWeight(x, this);
	}

	/**
	 * @param x The point x.
	 * @return the nodeWeight first derivative w.r.t. (x,y,z)
	 */
	public IVector getNodeWeightFirstDerivative(IPoint3d x) {
		return this.nodeWeight.getPointWeightFirstDerivative(x, this);
	}
	
}
