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

package br.ufmg.dees.insane.model.mfreeModel;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;

import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.mfreeModel.influenceDomain.InfluenceDomain;
import br.ufmg.dees.insane.model.mfreeModel.node.MfreeNode;
import br.ufmg.dees.insane.model.mfreeModel.shape.MfreeShape;


/**
 * A class representing a Mesh Free model.
 *
 * @author Ramon Silva, Roque Pitangueira
 * @since April 2008, last modified September 2009
 * @see MfreeNode
 * @see Element
// * @see AnalysisModel
// * @see ContinuousPointModel
// * @see Shape
// * @see Degeneration
// * @see ProblemDriver 
// * @see MaterialMedia
 **/

public class MfreeModel extends FemModel {
	
	private static final long serialVersionUID = 1L;
	
	/** This MfreeModel's Nodes list. */
//	private TreeSet<MfreeNode> mfNodes = new TreeSet<MfreeNode>();
	private ArrayList<MfreeNode> mfNodes = new ArrayList<MfreeNode>();
	
	/** This MfreeModel's InfluenceDomain list. */
//	private TreeSet<InfluenceDomain> influenceDomains = new TreeSet<InfluenceDomain>();
	private ArrayList<InfluenceDomain> influenceDomains = new ArrayList<InfluenceDomain>();
	
	/** This MfreeModel's shape. */
	private MfreeShape mfShape;

//	/** This MfreeModel's weight. */
//	private MfreeWeight weight;

//	/**
//	 * Mesh Model Constructor. 
//	 */
//	public MfreeModel() {
//		super();
//	}
	
	/**
	 * Returns the MfreeModel's field nodes (or mesh free nodes).
	 * @return The field nodes list.
	 */
//	public TreeSet<MfreeNode> getMfreeNodesList() {
//		return this.mfNodes;
//	}
	public ArrayList<MfreeNode> getMfreeNodesList() {
		return this.mfNodes;
	}
	
	/**
	 * Sets the MfreeModel's field nodes (or mesh free nodes).
	 * @param n The field nodes list.
	 */
//	public void setMfreeNodesList(TreeSet<MfreeNode> n) {
//		this.mfNodes = n;
//	}
	public void setMfreeNodesList(ArrayList<MfreeNode> n) {
		this.mfNodes = n;
	}
	
	/**
	 * Returns the MfreeModel's Influence Domains list.
	 * @return The Influence Domains list.
	 */
//	public TreeSet<InfluenceDomain> getInfluenceDomainList() {
//		return this.influenceDomains;
//	}
	public ArrayList<InfluenceDomain> getInfluenceDomainList() {
		return this.influenceDomains;
	}
	
	/**
	 * Sets the MfreeModel's Influence Domains list.
	 * @param id The cells list.
	 */
//	public void setInfluenceDomainList(TreeSet<InfluenceDomain> id) {
//		this.influenceDomains = id;
//	}
	public void setInfluenceDomainList(ArrayList<InfluenceDomain> id) {
		this.influenceDomains = id;
	}
	
	/**
	 * Returns an Influence Domain by its label on the list of Influence Domains.
	 * @param label The label of this influence domain.
	 * @return The Influence Domain.
	 */
	// TODO Try to implement a binary search algorithm
	public InfluenceDomain getInfluenceDomain(String label) {
//		Iterator<InfluenceDomain> idIterator = influenceDomains.iterator();
		ListIterator<InfluenceDomain> idIterator = influenceDomains.listIterator();
		while (idIterator.hasNext()) {
			InfluenceDomain id = idIterator.next();
			if (id.getLabel().equalsIgnoreCase(label)) {
				return id;
			}
		}
		return null;
	}

	/**
	 * Adds an influence domain to its corresponding list.
	 * @param id The influence domain to add.
	 */
	public void add(InfluenceDomain id) {
		this.influenceDomains.add(id);
	}

	/**
	 * Removes an Influence Domain by its label from the list of Influence Domains.
	 * @param a The influence domain to be removed.
	 */
	public void remove(InfluenceDomain a) {
//		Iterator<InfluenceDomain> idIterator = influenceDomains.iterator();
		ListIterator<InfluenceDomain> idIterator = influenceDomains.listIterator();
		while (idIterator.hasNext()) {
			InfluenceDomain id = idIterator.next();
			if (id.getLabel().equalsIgnoreCase(a.getLabel())) {
				influenceDomains.remove(a);
			}
		}
	}

//	/** {@inheritDoc} */
//	@Override	
//	public void add(Node a) {
//		mfNodes.add((MfreeNode) a);
//	}
//
//	/** {@inheritDoc} */
//	@Override
//	public void remove(Node a) {
//		Node node;
//		Iterator<MfreeNode> nds = mfNodes.iterator();
//		while (nds.hasNext()) {
//			node = nds.next();
//			if (node.getLabel().equals(a.getLabel())) {
//				mfNodes.remove(node);
//			}
//		}
//	}

	/**
	 * Adds a Mesh Free Node to its corresponding list.
	 * @param node The mesh free node to add.
	 */
	public void add(MfreeNode node) {
		this.mfNodes.add(node);
	}

	/**
	 * Removes a Mesh Free node by its label from its list.
	 * @param a The node to be removed.
	 */
	public void remove(MfreeNode a) {
//		Iterator<MfreeNode> nodeIterator = mfNodes.iterator();
		ListIterator<MfreeNode> nodeIterator = mfNodes.listIterator();
		while (nodeIterator.hasNext()) {
			MfreeNode node = nodeIterator.next();
			if (node.getLabel().equalsIgnoreCase(a.getLabel())) {
				mfNodes.remove(a);
			}
		}
	}

	/**
	 * Returns the mesh free model's shape.
	 * @return The shape
	 */
	public MfreeShape getMfreeShape() {
		return this.mfShape;
	}

	/**
	 * Sets the mesh free model's shape.
	 * @param shp The shape to set.
	 */
	public void setMfreeShape(MfreeShape shp) {
		this.mfShape = shp;
	}

//	/**
//	 * Returns the mesh free model's weight.
//	 * @return The weight
//	 */
//	public MfreeWeight getWeight() {
//		return this.weight;
//	}
//	
//	/**
//	 * Sets the mesh free model's weight.
//	 * @param w The weight to set.
//	 */
//	public void setWeight(MfreeWeight w) {
//		this.weight = w;
//	}

//	/**
//	 * Inits the static varibles of the node, according the Model Problem Driver. 
//	 */
	/** {@inheritDoc} */
	@Override
	public void initKeys() {
		MfreeNode.setNodeLabels(MfreeNode.STATE_VARIABLE, this.getProblemDriver().getStateVariableLabel());
		MfreeNode.setNodeLabels(MfreeNode.DERIVED_STATE_VARIABLE, this.getProblemDriver().getDerivedStateVariableLabel());
		MfreeNode.setNodeLabels(MfreeNode.SECOND_DERIVED_STATE_VARIABLE, this.getProblemDriver().getSecondDerivedStateVariableLabel());
		MfreeNode.setNodeLabels(MfreeNode.DUAL_VARIABLE, this.getProblemDriver().getDualVariableLabel());
		MfreeNode.setNodeLabels(MfreeNode.PRE_STATE_VARIABLE, "Prescribed " + this.getProblemDriver().getStateVariableLabel());
		MfreeNode.setNodeLabels(MfreeNode.PRE_DERIVED_STATE_VARIABLE, "Prescribed " + this.getProblemDriver().getDerivedStateVariableLabel());
		MfreeNode.setNodeLabels(MfreeNode.PRE_DUAL_VARIABLE, "Prescribed " + this.getProblemDriver().getDualVariableLabel());
		MfreeNode.setNodeLabels(MfreeNode.UNKNOWN_DUAL_VARIABLE, "Unknown " + this.getProblemDriver().getDualVariableLabel());
		MfreeNode.setNodeLabels(MfreeNode.COEFFICIENTS_A, this.getProblemDriver().getCoefficientALabel());
		MfreeNode.setNodeLabels(MfreeNode.COEFFICIENTS_B, this.getProblemDriver().getCoefficientBLabel());
		MfreeNode.setNodeLabels(MfreeNode.COEFFICIENTS_C, this.getProblemDriver().getCoefficientCLabel());
	}

	/** {@inheritDoc} */
	@Override	
	public void init() {
		this.initKeys();

		ListIterator<Node> i = getNodesList().listIterator();
		while (i.hasNext()) {
			Node node = i.next();
			node.clearDOFLables();
		}

//		ListIterator<MfreeNode> k = mfNodes.listIterator();
		Iterator<MfreeNode> k = mfNodes.iterator();
		while (k.hasNext()) {
			Node node = k.next();
			node.clearDOFLables();
			((MfreeNode) node).setSupportDomain(((MfreeNode) node).findNodeSupportDomain(mfNodes));
		}

		ListIterator<Element> j = getElementsList().listIterator();
//		TreeSet<MfreeNode> sd;
		while (j.hasNext()) {
			Element elem = j.next();
			elem.setGlobalAnalysisModel(getGlobalAnalysisModel());
			elem.setSupportDomain(elem.findCellSupportDomain(mfNodes));
			elem.init();
			
//			System.out.println("Cell # " + elem.getLabel());
//			Iterator<MfreeNode> sdNodes = elem.getSupportDomain().iterator();
//			while (sdNodes.hasNext()) {
//				MfreeNode node = sdNodes.next();
//				int nDOF = node.getNumberOfDegreesOfFreedom();
//				System.out.print("   supporting node # " + node.getLabel() + ": ");
//				for (int n = 0; n < nDOF; n++) {
//						System.out.print(node.getNodeValues(MfreeNode.EQUATIONS).getPointValue(n) + " ");
//				}
//				System.out.println();
//			}
		}
		
	}

}
