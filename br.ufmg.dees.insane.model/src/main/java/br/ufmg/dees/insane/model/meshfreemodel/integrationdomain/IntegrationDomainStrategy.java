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

package br.ufmg.dees.insane.model.meshfreemodel.integrationdomain;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.datamodel.DataModel;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.shape.MeshfreeShape;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportNodesStrategy;

/**
 * A class representing a strategy for the integration domains 
 * construction.
 * @author Lapo Gori
 * @since march 2017
 *
 */
public abstract class IntegrationDomainStrategy {

	/**
	 * The meshfree model which this integration domain 
	 * strategy is associated to.
	 */
	private MeshfreeModel model;

	/**
	 * The data structure of the domain.
	 */
	private HalfEdgeDataStructure domainDataStructure;

	/**
	 * The integration order for the integration cells.
	 */
	private int[] integrationOrder;

	/**
	 * The integration order for the cells on the boundary.
	 */
	private int[] boundaryInterationOrder;


	/**
	 * Returns the models which this integration domain 
	 * strategy is associated to.
	 * @return the model which this integration domain strategy is associated to
	 */
	public MeshfreeModel getModel() {
		return model;
	}


	/**
	 * Set the model which this integration domain strategy is associated to.
	 * @param model the model to set
	 */
	public void setModel(MeshfreeModel model) {
		this.model = model;
	}


	/**
	 * Returns the data structure of the domain.
	 * @return the data structure of the domain
	 */
	public HalfEdgeDataStructure getDomainDataStructure() {
		return domainDataStructure;
	}


	/**
	 * Set the data structure of the domain.
	 * @param heds the data structure to set
	 */
	public void setDomainDataStructure(HalfEdgeDataStructure heds) {
		this.domainDataStructure = heds;
	}

	/**
	 * Returns the integration order of the integration cells.
	 * @return the integration order of the cells
	 */
	public int[] getIntegrationOrder() {
		return integrationOrder;
	}


	/**
	 * Set the integration order of the cells.
	 * @param integrationOrder the integration order to set
	 */
	public void setIntegrationOrder(int[] integrationOrder) {
		this.integrationOrder = integrationOrder;
	}


	/**
	 * Returns the integration order for the cells on the boundary.
	 * @return the integration order of the cells on the boundary
	 */
	public int[] getBoundaryInterationOrder() {
		return boundaryInterationOrder;
	}


	/**
	 * Set the integration order for the cells on the boundary.
	 * @param boundaryInterationOrder the integration order to set
	 */
	public void setBoundaryInterationOrder(int[] boundaryInterationOrder) {
		this.boundaryInterationOrder = boundaryInterationOrder;
	}


	/**
	 * Generates the integration domains according to the 
	 * adopted strategy.
	 */
	public abstract void generateIntegrationDomains();

	/**
	 * Return and instance of this class according to the 
	 * selected strategy for integration domains generation.
	 * @return and instance of this class
	 */
	public IntegrationDomainStrategy createInstance() {
		return null;
	}


	/**
	 * 
	 * @param integrationDomain
	 * @param face
	 */
	protected void transferFaceProperties(IntegrationDomain integrationDomain, Face face) {
		integrationDomain.setShapeFunction((MeshfreeShape) face.getValue(DataModel.SHAPE_FUNCTION));
		integrationDomain.setSupportNodesStrategy((SupportNodesStrategy) face.getValue(DataModel.SUPPORT_NODES_SCHEME));
	}


}
