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
import br.ufmg.dees.insane.model.mfreeModel.influenceDomain.InfluenceDomain;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.weightFunction.WeightFunction;

/**
 * A class representing a Mesh Free node (or field node).
 *
 * @author Ramon Silva, Roque Pitangueira
 * @since April 2008, last modified September 2009
 */

public class MfreeNode extends Node implements java.io.Serializable {

	private static final long serialVersionUID = 1L;
	
	/**
	 * Constructs a free node.
	 */
	public MfreeNode() {
		super.clone();
	}
	/**
	 * The weight function.
	 */	
	private WeightFunction wf;

//	/**
//	 * The geometry of this Influence Domain.
//	 */	
//	private Geometry geom;
//	
//	/**
//	 * Returns the geometry of this Influence Domain.
//	 * @return the geometry of this Influence Domain.
//	 */
//	public Geometry getGeometry() {
//		return this.geom;
//	}
//	
//	/**
//	 * Sets the geometry of this Influence Domain.
//	 * @param idGeom the geometry of this Influence Domain to set.
//	 */
//	public void setGeometry(Geometry idGeom) {
//		this.geom = idGeom;
//	}
	
	/**
	 * @param weightFunction the weight function to set.
	 */
	public void setWeightFunction(WeightFunction weightFunction) {
		this.wf = weightFunction;
	}	

	/**
	 * @return The weight function.
	 */
	public WeightFunction getWeightFunction() {
		return this.wf;
	}	
	
//	/**
//	 * Copy constructor for a free node.
//	 * @param n the node to be copied.
//	 */
//	public MfreeNode(MfreeNode n) {
//		this.nodeWeight = n.getWeight();
//	}
//

	/** Node's influence domain. */
	private InfluenceDomain id;
		
	/**
	 * Gets the node's influence domain.
	 * @return The influence domain for this node.
	 */
	public InfluenceDomain getInfluenceDomain() {
		return this.id;
	}

	/**
	 * Sets this node's influence domain. If the influence domain is tensorial,
	 * each component determines half the size in positive axis direction. Otherwise,
	 * the influence domain is radial, and the first component determines its radius.
	 * @param id The IVector containing the influence domain to set.
	 */
	public void setInfluenceDomain(InfluenceDomain id) {
		this.id = id;
	}
	
	/**
	 * @param x The point x.
	 * @return The weight function value for this node.
	 */
	public double getNodeWeight(IPoint3d x) {
		return this.id.getPointWeight(x, this);
	}

	/**
	 * @param x The point x.
	 * @return the nodeWeight first derivative w.r.t. (x,y,z)
	 */
	public IVector getNodeWeightFirstDerivative(IPoint3d x) {
		return this.id.getPointWeightFirstDerivative(x, this);
	}
	
	/**
	 * Asks whether point x is inside the influence domain of
	 * the current free node.
	 * @param x A point.
	 * @return true or false.
	 */	
	public boolean isInside(IPoint3d x) {
		return this.id.isInside(x, this);
	}
}
