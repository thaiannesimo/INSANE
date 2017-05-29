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

package br.ufmg.dees.insane.model.mfreemodel.cell;

import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
import br.ufmg.dees.insane.model.mfreemodel.shape.MfreeShape;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.TreeSet;

/**
 * A class representing a Mesh Free cell.
 *
 * @author Ramon Silva, Roque Pitangueira
 * @since May 2009, last modified September 2009
 **/
public abstract class MfreeCell extends ParametricElement {
  // public interface MfreeCell { //extends ParametricElement {
  private static final long serialVersionUID = 1L;

  /** The Mesh Free Shape of this Cell. */
  private MfreeShape mfShape;

  // /** The Element upon which this cell is based on. */
  // private Element e;

  /**
   * Cell's support domain, which is a list of all field nodes whose influence
   * domains touch the cell's interior or boundaries.
   */
  private ArrayList<MfreeNode> sd;

  /**
   * @return the mfShape
   */
  public MfreeShape getMfreeShape() {
    return mfShape;
  }

  /**
   * @param mfShape the mfShape to set
   */
  public void setMfreeShape(MfreeShape mfShape) {
    this.mfShape = mfShape;
  }

  /**
   * Sets cell's support domain, which is comprised of all field nodes whose
   * influence domains touch the cell's interior or boundaries.
   * 
   * @param nodes The nodes.
   */
  public void setSupportDomain(ArrayList<MfreeNode> nodes) {
    this.sd = this.findCellSupportDomain(nodes);
  }

  /**
   * Gets cell's support domain.
   * 
   * @return This cell's support domain.
   */
  public ArrayList<MfreeNode> getSupportDomain() {
    // public TreeSet<MfreeNode> getSupportDomain() {
    return this.sd;
  }

  /**
   * Finds this cell's support domain.
   * 
   * @param domainNodes The ArrayList of MfreeNode of the problem domain.
   * @return This cell's support domain.
   */
  public ArrayList<MfreeNode> findCellSupportDomain(ArrayList<MfreeNode> domainNodes) {
    // public TreeSet<MfreeNode> findCellSupportDomain(ArrayList<MfreeNode>
    // domainNodes) {
    ArrayList<ElementNode> incidence = getIncidence(); // this cell's incidence
    TreeSet<MfreeNode> sn = new TreeSet<MfreeNode>(); // the set of nodes making
                                                      // the cell's support
                                                      // domain
    ListIterator<MfreeNode> nodes = domainNodes.listIterator(); // a node
                                                                // iterator

    // Asks each domain node whether it is inside the influence domain of cell's
    // incidence nodes
    while (nodes.hasNext()) {
      MfreeNode node = nodes.next();
      for (int i = 0; i < incidence.size(); i++) {
        if (node.isInside(incidence.get(i).getPoint())) {
          sn.add(node);
        }
      }
    }

    // Eventually, I should convert the TreeSet to an ArrayList
    ArrayList<MfreeNode> dn = new ArrayList<MfreeNode>(sn.size());
    Iterator<MfreeNode> nodeIterator = sn.iterator();
    while (nodeIterator.hasNext()) {
      MfreeNode node = nodeIterator.next();
      dn.add(node);
    }
    return dn;
  }

  /**
   * Finds this cell's support domain given a TreeSet of mesh free nodes.
   * 
   * @param domainNodes The TreeSet of MfreeNode of the problem domain.
   * @return A TreeSet containing this cell's support domain.
   */
  public TreeSet<MfreeNode> findCellSupportDomain(TreeSet<MfreeNode> domainNodes) {
    ArrayList<ElementNode> incidence = getIncidence(); // this cell's incidence
    TreeSet<MfreeNode> sn = new TreeSet<MfreeNode>(); // the set of nodes making
                                                      // the cell's support
                                                      // domain
    Iterator<MfreeNode> nodes = domainNodes.iterator(); // a node iterator

    // Asks each domain node whether it is inside the influence domain of cell's
    // incidence nodes
    while (nodes.hasNext()) {
      MfreeNode node = nodes.next();
      for (int i = 0; i < incidence.size(); i++) {
        if (node.isInside(incidence.get(i).getPoint())) {
          sn.add(node);
        }
      }
    }

    // Eventually, I should convert the TreeSet to an ArrayList since some
    // methods
    // expect such an object
    // TODO Think about changing this decision by replacing these methods'
    // signatures
    // ArrayList<MfreeNode> dn = new ArrayList<MfreeNode>(sn.size());
    // Iterator<MfreeNode> nodeIterator = sn.iterator();
    // int eqn = 0;
    // while (nodeIterator.hasNext()) {
    // MfreeNode node = nodeIterator.next();
    // // Number the equations of this node
    // int nDOF = node.getNumberOfDegreesOfFreedom();
    // for (int j = 0; j < nDOF; j++) {
    // node.getNodeValues(MfreeNode.EQUATIONS).setPointValueAsInt(j, eqn);
    // eqn++;
    // }
    // dn.add(node);
    // }
    return sn;
  }

  /**
   * Return the number of degress of freedom of this MfreeCell.
   * 
   * @return The number of degrees of freedom.
   */
  @Override
  public int getNumberOfDegreesOfFreedom() {
    return this.getAnalysisModel().getNumberOfDof(this.sd.size());
  }

  /**
   * Cell's list of all coupling elements.
   */
  private ArrayList<Element> elemList;

  /**
   * Gets this cell's list of all coupling elements.
   * 
   * @return elemList This cell's list of all coupling elements.
   */
  public ArrayList<Element> getElemenList() {
    return this.elemList;
  }

  /**
   * Sets the list of coupling elements to this cell.
   * 
   * @param el This cell's list of all coupling elements.
   */
  public void setElementList(ArrayList<Element> el) {
    this.elemList = el;
  }

}
