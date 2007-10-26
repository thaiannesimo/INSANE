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
 * A class representing a element geometric entity (Ex.: an Line, an Area or a Volume).
 * @author Samuel Penna, Roque Pitangueira
 * @since  October 2007, last modified October 2007
 */

public abstract class MeshElementGeometricEntity implements java.io.Serializable {

	private static final long serialVersionUID = 1L;

	/**The nodes of this geometric entity.*/
	protected ArrayList<MeshElementNode> nodes = new ArrayList<MeshElementNode>();
	
	/**The shape function of this geometric entity*/
	protected Shape shape;
	
	/**The integration points natural coordinates of this geometric entity in the parent element coordinates system*/
	protected IMatrix integrationPoints;
	
	/**The integration points weights of this geometric entity*/
	protected IVector integrationWeights;
	
	/**
	 * Constructs a ElementGeometricEntity and sets its list of nodes.
	 * @param nodes The nodes of this ElementGeometricEntity.
	 */
	public MeshElementGeometricEntity(ArrayList<MeshElementNode> nodes) {
		this.nodes = nodes;
	}
	
	/**
	 * Constructs a ElementGeometricEntity and sets its attributes
	 * @param nodes The nodes of this geometric entity
	 * @param shape The shape function of this geometric entity
	 * @param integrationPoints The integration points natural coordinates of this geometric entity in the parent element coordinates system
	 * @param weights The integration points weights of this geometric entity
	 */
	public MeshElementGeometricEntity(ArrayList<MeshElementNode> nodes, Shape shape, IMatrix integrationPoints, IVector weights){
		this.nodes = nodes;
		this.shape = shape;
		this.integrationPoints = integrationPoints;
		this.integrationWeights = weights;
	}
	
	public MeshElementGeometricEntity() {
	}

	/**
	 * @return the nodes
	 */
	public ArrayList<MeshElementNode> getNodes() {
		return nodes;
	}

	/**
	 * @param nodes the nodes to set
	 */
	public void setNodes(ArrayList<MeshElementNode> nodes) {
		this.nodes = nodes;
	}

	/**
	 * @return the shape
	 */
	public Shape getShape() {
		return shape;
	}

	/**
	 * @param shape the shape to set
	 */
	public void setShape(Shape shape) {
		this.shape = shape;
	}

	/**
	 * @return the integrationPoints
	 */
	public IMatrix getIntegrationPoints() {
		return integrationPoints;
	}

	/**
	 * @param integrationPoints the integrationPoints to set
	 */
	public void setIntegrationPoints(IMatrix integrationPoints) {
		this.integrationPoints = integrationPoints;
	}

	/**
	 * @return the integrationWeights
	 */
	public IVector getIntegrationWeights() {
		return integrationWeights;
	}

	/**
	 * @param integrationWeights the integrationWeights to set
	 */
	public void setIntegrationWeights(IVector integrationWeights) {
		this.integrationWeights = integrationWeights;
	}
	
}
