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

package br.ufmg.dees.insane.model.automaticnodaldistribution;

import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;
import java.util.List;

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
   * Constructor. 
   * @param domainVertices The domain vertices
   */
  public AutomaticNodalDistribution(List<IPoint3d> domainVertices) {
    this.domainVertices = domainVertices;
  }

  /**
   * Compute.
   */
  public void compute() {
    computeDomainLimits();
    this.setInnerNodes(computeInnerNodes());
    this.setOuterNodes(computeOuterNodes());
    domainNodes.addAll(innerNodes);
    domainNodes.addAll(outerNodes);
  }

  /**
   * Creates an instance of AutomaticNodalDistribution according with its label.
   * @param s The string label of the instance to be created
   * @return A instance of AutomaticNodalDistribution according with its label
   */
  public static AutomaticNodalDistribution createInstance(String s) {
    if (s.equals("RegularCartesianNodalDistribution")) {
      return new RegularCartesianNodalDistribution();
    } else if (s.equals("IrregularCartesianNodalDistribution")) {
      return new IrregularCartesianNodalDistribution();
    } else if (s.equals("RegularPolarNodalDistribution")) {
      return new RegularPolarNodalDistribution();
    }
    return null;
  }

  /**
   * Returns outer nodes.
   * @return outer nodes
   */
  protected abstract List<Node> computeOuterNodes();

  /**
   * Returns inner nodes.
   * @return inner nodes
   */
  protected abstract List<Node> computeInnerNodes();

  /**
   * Returns the domain limits.
   * @return the domain limits
   */
  public List<Double> getDomainLimits() {
    return domainLimits;
  }

  /**
   * Computes the domain limits vertices.
   */
  protected abstract void computeDomainLimits();

  /**
   * Returns true if domainLimits is empty. False if otherwise.
   * @return true if domainLimits is empty. False if otherwise.
   */
  public boolean isDomainLimitsEmpty() {
    boolean emptyDomainLimits = true;
    if (!(this.domainLimits.isEmpty())) {
      emptyDomainLimits = false;
    }
    return emptyDomainLimits;
  }

  /**
   * Returns the domainVertices.
   * @return the domainVertices
   */
  public List<IPoint3d> getDomainVertices() {
    return domainVertices;
  }

  /**
   * Sets the domainVertices.
   * @param domainVertices the domainVertices to set
   */
  public void setDomainVertices(List<IPoint3d> domainVertices) {
    this.domainVertices = domainVertices;
  }

  /**
   * Sets DomainLimits.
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
   * Sets DomainNodes.
   * @param domainNodes the domainNodes to set
   */
  public void setDomainNodes(List<Node> domainNodes) {
    this.domainNodes = domainNodes;
  }

  /**
   * Returns the innerNodes.
   * @return the innerNodes
   */
  public List<Node> getInnerNodes() {
    return innerNodes;
  }

  /**
   * Sets the innerNodes.
   * @param innerNodes the innerNodes to set
   */
  public void setInnerNodes(List<Node> innerNodes) {
    this.innerNodes = innerNodes;
  }

  /**
   * Returns the outerNodes.
   * @return the outerNodes
   */
  public List<Node> getOuterNodes() {
    return outerNodes;
  }

  /**
   * Sets the outerNodes.
   * @param outerNodes the outerNodes to set
   */
  public void setOuterNodes(List<Node> outerNodes) {
    this.outerNodes = outerNodes;
  }

  /**
   * Returns the label.
   * @return the label
   */
  public String getLabel() {
    return label;
  }

  /**
   * Sets the label.
   * @param label the label to set
   */
  public void setLabel(String label) {
    this.label = label;
  }

  /**
   * The distance between two nodes in the X direction, valid to cartesian regular distribution.
   * @return the dx
   */
  public double getDx() {
    return dx;
  }

  /**
   * The distance between two nodes in the X direction, valid to cartesian regular distribution.
   * @param dx the dx to set
   */
  public void setDx(double dx) {
    this.dx = dx;
  }

  /**
   * The distance between two nodes in the Y direction, valid to cartesian regular distribution.
   * @return the dy
   */
  public double getDy() {
    return dy;
  }

  /**
   * The distance between two nodes in the Y direction, valid to cartesian regular distribution.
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