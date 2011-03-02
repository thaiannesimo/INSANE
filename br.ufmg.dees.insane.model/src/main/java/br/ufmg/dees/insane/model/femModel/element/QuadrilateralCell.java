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
package br.ufmg.dees.insane.model.femModel.element;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.TreeSet;

import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.mfreeModel.node.MfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.pointValues.IntPointValues;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;


/**
 * A class representing a Mesh Free Quadrilateral cell.
 *
 * @author Ramon Silva, Roque Pitangueira
 * @since May 2009, last modified October 2009
 **/

public class QuadrilateralCell extends Quadrilateral { //implements Cell {

	private static final long serialVersionUID = 1L;

	/** {@inheritDoc} */
	@Override
	public ArrayList<MfreeNode> findCellSupportDomain(ArrayList<MfreeNode> domainNodes) {
		ArrayList<ElementNode> incidence = getIncidence();				// this cell's incidence
		TreeSet<MfreeNode> sn = new TreeSet<MfreeNode>();				// the set of nodes making the cell's support domain 
		ListIterator<MfreeNode> nodes = domainNodes.listIterator();		// a node iterator
		
		// Asks each domain node whether it is inside the influence domain of cell's incidence nodes   
		while (nodes.hasNext()) {
			MfreeNode node = nodes.next();
			for (int i = 0; i < incidence.size(); i++) {
					if (node.isInside(incidence.get(i).getPoint())) {
						sn.add(node);
				}
			}
		}
//		// Asks each incidence node whether it is inside the influence domain of cell's incidence nodes   
//		for (int i = 0; i < incidence.size(); i++) {
//			Iterator<MfreeNode> in = (((MfreeNode) incidence.get(i)).getSupportDomain()).iterator();
//			while (nodes.hasNext()) {
//				sn.add(nodes.next());
//			}
//		}

		// Eventually, I should convert the TreeSet to an ArrayList since some methods
		// expect such an object
		// TODO Think about changing this decision by replacing these methods' signatures
		ArrayList<MfreeNode> dn = new ArrayList<MfreeNode>(sn.size());
		Iterator<MfreeNode> nodeIterator = sn.iterator();
//		int eqn = 0;
		while (nodeIterator.hasNext()) {
			MfreeNode node = nodeIterator.next();
			// Number the equations of this node
//			int nDOF = node.getNumberOfDegreesOfFreedom();
//			for (int j = 0; j < nDOF; j++) {
//					node.getNodeValues(MfreeNode.EQUATIONS).setPointValueAsInt(j, eqn);
//					eqn++;
//			}
			dn.add(node);
		}
		return dn;
	}

	/** {@inheritDoc} */
	@Override
	public TreeSet<MfreeNode> findCellSupportDomain(TreeSet<MfreeNode> domainNodes) {
		ArrayList<ElementNode> incidence = getIncidence();				// this cell's incidence
		TreeSet<MfreeNode> sn = new TreeSet<MfreeNode>();				// the set of nodes making the cell's support domain 
		Iterator<MfreeNode> nodes = domainNodes.iterator();		// a node iterator
		
		// Asks each domain node whether it is inside the influence domain of cell's incidence nodes
		while (nodes.hasNext()) {
			MfreeNode node = nodes.next();
			for (int i = 0; i < incidence.size(); i++) {
					if (node.isInside(incidence.get(i).getPoint())) {
						sn.add(node);
				}
			}
		}

//		System.out.println("cell # " + this.getLabel() + " contains :");
//		Iterator<MfreeNode> sni = sn.iterator();
//		while (sni.hasNext()) {
//			MfreeNode node = sni.next();
//			System.out.print("  " + node.getLabel());
//		}
//		System.out.println();
		
		// Eventually, I should convert the TreeSet to an ArrayList since some methods
		// expect such an object
		// TODO Think about changing this decision by replacing these methods' signatures
//		ArrayList<MfreeNode> dn = new ArrayList<MfreeNode>(sn.size());
//		Iterator<MfreeNode> nodeIterator = sn.iterator();
//		int eqn = 0;
//		while (nodeIterator.hasNext()) {
//			MfreeNode node = nodeIterator.next();
//			// Number the equations of this node
//			int nDOF = node.getNumberOfDegreesOfFreedom();
//			for (int j = 0; j < nDOF; j++) {
//					node.getNodeValues(MfreeNode.EQUATIONS).setPointValueAsInt(j, eqn);
//					eqn++;
//			}
//			dn.add(node);
//		}
		return sn;
	}

	/** {@inheritDoc} */
	@Override
	public ArrayList<MfreeNode> findPointSupportDomain(IPoint3d x, ArrayList<MfreeNode> cellSupportNodes) {
		TreeSet<MfreeNode> sn = new TreeSet<MfreeNode>();				// the set of nodes making the cell's support domain 
		ListIterator<MfreeNode> nodes = cellSupportNodes.listIterator();		// a node iterator
		
		// Asks whether point x is inside the influence domain of each node given in domainNodes
		while (nodes.hasNext()) {
			MfreeNode node = nodes.next();
			if (node.isInside(x)) {
				sn.add(node);
			}
		}
		
		// Eventually, I should convert the TreeSet to an ArrayList since some methods
		// expect such an object
		// TODO Think about changing this decision by replacing these methods' signatures
		ArrayList<MfreeNode> dn = new ArrayList<MfreeNode>(sn.size());
		Iterator<MfreeNode> nodeIterator = sn.iterator(); 
		while (nodeIterator.hasNext()) {
			MfreeNode node = nodeIterator.next();
			dn.add(node);
		}
		return dn;
	}

	/** {@inheritDoc} */
	@Override
	public TreeSet<MfreeNode> findPointSupportDomain(IPoint3d x, TreeSet<MfreeNode> cellSupportNodes) {
		TreeSet<MfreeNode> sn = new TreeSet<MfreeNode>();				// the set of nodes making the cell's support domain 
		Iterator<MfreeNode> nodes = cellSupportNodes.iterator();		// a node iterator
		
		// Asks whether point x is inside the influence domain of each node given in domainNodes    
		while (nodes.hasNext()) {
			MfreeNode node = nodes.next();
			if (node.isInside(x)) {
				sn.add(node);
			}
		}
		
//		// Eventually, I should convert the TreeSet to an ArrayList since some methods
//		// expect such an object
//		// TODO Think about changing this decision by replacing these methods' signatures
//		ArrayList<MfreeNode> dn = new ArrayList<MfreeNode>(sn.size());
//		Iterator<MfreeNode> nodeIterator = sn.iterator(); 
//		while (nodeIterator.hasNext()) {
//			MfreeNode node = nodeIterator.next();
//			dn.add(node);
//		}
//		return dn;
		return sn;
	}
	
	/** {@inheritDoc} */
	@Override
	public int[] getCellLocalEquationsNumber() {
//		TreeSet<MfreeNode> csd = getSupportDomain();
		ArrayList<MfreeNode> csd = getSupportDomain();
		int [] localEquations = new int[csd.size()];
		int neq = 0;
		int j = 0;
		Iterator<MfreeNode> nodeIterator = csd.iterator(); 
		while (nodeIterator.hasNext()) {
			MfreeNode node = nodeIterator.next();
			int nDOF = node.getNumberOfDegreesOfFreedom();
			for (int i = 0; i < nDOF; i++) {
			  neq++;	
			  if (node.getNodeValues(MfreeNode.EQUATIONS).getIntPointValue(0) == 0) {
				  
			  }
			}
			localEquations[j] = neq;
			j++;
		}
		return localEquations;
	}
	
	/** {@inheritDoc} */
	@Override
	public int getNumberOfDegreesOfFreedom() {
		return this.getAnalysisModel().getNumberOfDOF(this.getSupportDomain().size());
	}

//	/**
//	 * Inits this element.
//	 */
//	@Override
//	public void init() {
//		super.init();
//		this.initDegenerations();
//		ListIterator<Degeneration> dgs = this.getDegenerations().listIterator(); // this.degenerations.listIterator();
//		while (dgs.hasNext()) {
//			Degeneration dgn = dgs.next();
//			dgn.init();
//		}
//		this.setDOFLabels();
//		this.setElementGlobalIndexes();
//	}

	/**
	 * Sets DOF labels.
	 */
	@Override
	public void setDOFLabels() {
//		TreeSet<MfreeNode> incidence = getSupportDomain();
		ArrayList<MfreeNode> incidence = getSupportDomain();
		ArrayList<StringPointValues> nodalDOFlabels = this.getAnalysisModel().getDOFLabels(incidence.size());
//		ListIterator<ElementNode> nodes = incidence.listIterator();
		Iterator<MfreeNode> nodes = incidence.iterator();
		int i = 0;
		StringPointValues oldDOFs = new StringPointValues();
		StringPointValues newDOFs = new StringPointValues();
		while (nodes.hasNext()) {
//			ElementNode node = nodes.next();
			MfreeNode node = nodes.next();
			newDOFs = nodalDOFlabels.get(i);
			node.setDofLables(newDOFs);
			if (node.getNodeValues(Node.DOF_LABELS) == null) {
				this.getMfreeNode(i).init(newDOFs);
			} else {
				oldDOFs = (StringPointValues) node.getNodeValues(Node.DOF_LABELS);
				if (newDOFs.getSize() > oldDOFs.getSize()) {
					this.getMfreeNode(i).init(newDOFs);
				}
			}
			i++;
		}
	}

	/**
	 * Sets the dof indexes in the element according with global analysis model.
	 * <p>
	 * Method must be called after the method init() of the element.
	 * 
	 */
	@Override
	public void setElementGlobalIndexes() {
//	private void setElementGlobalIndexes() {

		MfreeNode node;
//		ListIterator<ElementNode> nodes = this.getIncidence().listIterator();
		Iterator<MfreeNode> nodes = getSupportDomain().iterator();
		while (nodes.hasNext()) {
			node = nodes.next();
			StringPointValues dofLabels = node.getDofLables();
			int nDOF = dofLabels.getSize();
			IntPointValues indexes = new IntPointValues();
			for (int j = 0; j < nDOF; j++) {
				int index = this.getGlobalAnalysisModel().getDOFindex(dofLabels.getStringPointValue(j));
				indexes.addPointValue(index);
			}
			node.setGlobalDOFIndexes(indexes);
		}
	}

	/**
	 * Returns the Node in the specified position of the incidence of this
	 * Element.
	 * 
	 * @param a The position of the desired Node in the incidence.
	 * @return The Node in the specified position of the incidence of this
	 *         Element.
	 */
//	@Override
	public MfreeNode getMfreeNode(int a) {
//		return (incidence.get(a));
		return getSupportDomain().get(a);
	}

	/**
	 * Returns the Node with the specified label.
	 * 
	 * @param a The label of the desired Node.
	 * @return The Node with the specified label.
	 */
//	@Override
	public MfreeNode getMfreeNode(String a) {
		MfreeNode node;
//		ListIterator<MfreeNode> nodes = getSupportDomain().listIterator();
		Iterator<MfreeNode> nodes = getSupportDomain().iterator();
		while (nodes.hasNext()) {
			node = nodes.next();
			if (node.getLabel().equals(a)) {
				return (node);
			}
		}
		return (null);
	}

}
