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

package br.ufmg.dees.insane.geometry.automaticNodalDistribution;

import java.util.ArrayList;
import java.util.List;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * A class to automatic nodal distribution.
 * @author Breno Faria & Pitangueira, Roque
 * @since 04/2014        
 */
public abstract class AutomaticNodalDistribution {

	private String label = "";
	private List<IPoint3d> domainVertices = new ArrayList<IPoint3d>();
	private List<Double> domainLimits = new ArrayList<Double>();
	private List<Node> domainNodes = new ArrayList<Node>();
	private List<Node> innerNodes = new ArrayList<Node>();
	private List<Node> outerNodes = new ArrayList<Node>();
	private double dx = 0.0;
	private double dy = 0.0;
	private List<Integer> borderNodesNumber = new ArrayList<Integer>();

	/**
	 * The constructor of this class.
	 */
	public AutomaticNodalDistribution() {

	}

	/**
	 * @param domainVertices The domain vertices
	 */
	public AutomaticNodalDistribution(List<IPoint3d> domainVertices) {
		this.domainVertices = domainVertices;
	}
	
	/**
	 * Compute!
	 */
	public void compute() {
		this.setInnerNodes(computeInnerNodes());
		this.setOuterNodes(computeOuterNodes());
		domainNodes.addAll(innerNodes);
		domainNodes.addAll(outerNodes);
	}
	
	/**
	 * Creates a instance of AutomaticNodalDistribution according with its label.
	 * 
	 * @param s The string label of the instance to be created
	 * @return A instance of AutomaticNodalDistribution according with its label
	 */
	public static AutomaticNodalDistribution createInstance(String s) {
		if (s.equals("RegularCartesianNodalDistribution")) {
			return new RegularCartesianNodalDistribution();
		}
		return null;
	}

	/**
	 * @return outer nodes
	 */
	protected abstract List<Node> computeOuterNodes();

	/**
	 * @return inner nodes
	 */
	protected abstract List<Node> computeInnerNodes();

	/**
	 * @return the domainVertices
	 */
	public List<IPoint3d> getDomainVertices() {
		return domainVertices;
	}

	/**
	 * @param domainVertices the domainVertices to set
	 */
	public void setDomainVertices(List<IPoint3d> domainVertices) {
		this.domainVertices = domainVertices;
	}

	/**
	 * @return the domainLimits, stored like (xMin, xMax, yMin, yMax)
	 */
	public List<Double> getDomainLimits() {
		if (domainLimits.isEmpty()) {

			double xMin = domainVertices.get(0).getX();
			double xMax = domainVertices.get(0).getX();
			double yMin = domainVertices.get(0).getY();
			double yMax = domainVertices.get(0).getY();

			for (int i = 1; i < domainVertices.size(); ++i) {
				IPoint3d v = domainVertices.get(i);
				if (v.getX() < xMin) {
					xMin = v.getX();
				}
				if (v.getX() > xMax) {
					xMax = v.getX();
				}
				if (v.getY() < yMin) {
					yMin = v.getY();
				}
				if (v.getY() > yMax) {
					yMax = v.getY();
				}
			}
			
			domainLimits.add(xMin);
			domainLimits.add(xMax);
			domainLimits.add(yMin);
			domainLimits.add(yMax);
		}
		return domainLimits;
	}

	/**
	 * @param domainLimits the domainLimits to set
	 */
	public void setDomainLimits(List<Double> domainLimits) {
		this.domainLimits = domainLimits;
	}

	/**
	 * The nodes of the domain, automatically distributed.
	 * @return the domainNodes
	 */
	public List<Node> getDomainNodes() {
		if (domainNodes.isEmpty()) {
			domainNodes.addAll(this.computeInnerNodes());
			domainNodes.addAll(this.computeOuterNodes());
		}
		return domainNodes;
	}

	/**
	 * @param domainNodes the domainNodes to set
	 */
	public void setDomainNodes(List<Node> domainNodes) {
		this.domainNodes = domainNodes;
	}

	/**
	 * @return the innerNodes
	 */
	public List<Node> getInnerNodes() {
		return innerNodes;
	}

	/**
	 * @param innerNodes the innerNodes to set
	 */
	public void setInnerNodes(List<Node> innerNodes) {
		this.innerNodes = innerNodes;
	}

	/**
	 * @return the outerNodes
	 */
	public List<Node> getOuterNodes() {
		return outerNodes;
	}

	/**
	 * @param outerNodes the outerNodes to set
	 */
	public void setOuterNodes(List<Node> outerNodes) {
		this.outerNodes = outerNodes;
	}

	/**
	 * @return the label
	 */
	public String getLabel() {
		return label;
	}

	/**
	 * @param label the label to set
	 */
	public void setLabel(String label) {
		this.label = label;
	}

	/**
	 * The distance between two nodes in the X direction,
	 * valid to cartesian regular distribution.
	 * @return the dx
	 */
	public double getDx() {
		return dx;
	}

	/**
	 * The distance between two nodes in the X direction,
	 * valid to cartesian regular distribution.
	 * @param dx the dx to set
	 */
	public void setDx(double dx) {
		this.dx = dx;
	}

	/**
	 * The distance between two nodes in the Y direction,
	 * valid to cartesian regular distribution.
	 * @return the dy
	 */
	public double getDy() {
		return dy;
	}

	/**
	 * The distance between two nodes in the Y direction,
	 * valid to cartesian regular distribution.
	 * @param dy the dy to set
	 */
	public void setDy(double dy) {
		this.dy = dy;
	}

	/**
	 * The number of nodes that there is on a domain border.
	 * @return the borderNodesNumber
	 */
	public List<Integer> getBorderNodesNumber() {
		return borderNodesNumber;
	}

	/**
	 * The number of nodes that there is on a domain border.
	 * @param borderNodesNumber the borderNodesNumber to set
	 */
	public void setBorderNodesNumber(List<Integer> borderNodesNumber) {
		this.borderNodesNumber = borderNodesNumber;
	}

}
