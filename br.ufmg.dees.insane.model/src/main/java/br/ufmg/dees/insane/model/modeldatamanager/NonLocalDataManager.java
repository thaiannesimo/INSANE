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

package br.ufmg.dees.insane.model.modeldatamanager;

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.ContinuousDiscontinuousApproach;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * A class representing a spatial average applied to nonLocalModels, mfreeModels, xfemModel, gfemModels etc.
 * @author Samuel Silva Penna
 * @since October 2010 (13/10/2010)
 */
public class NonLocalDataManager extends ModelDataManager {

  private double dimL;
  private double dimLNode = dimL;

  /**
   * The constructor of this class..
   */
  public NonLocalDataManager() {

  }

  /**
   * The constructor of this class.
   * @param model fem model.
   */
  public NonLocalDataManager(FemModel model) {
    this.setModel(model);
  }

  /**
   * Initialize.
   */
  public void init() {
    // computing the nonlocal domain of each degeneration.
    ListIterator<Element> elms = this.getModel().getElementsList().listIterator();
    while (elms.hasNext()) {
      Element elm = elms.next();

      ListIterator<Degeneration> elmDgs = elm.getDegenerations().listIterator();
      while (elmDgs.hasNext()) {
        Degeneration current = elmDgs.next();
        IPoint3d o = current.getRepresentation().getCartesianCoords();
        ArrayList<Degeneration> nonLocalDomain = new ArrayList<Degeneration>();

        ListIterator<Element> it = this.getModel().getElementsList().listIterator();
        while (it.hasNext()) {
          Element aux = it.next();
          ListIterator<Degeneration> itdg = aux.getDegenerations().listIterator();
          while (itdg.hasNext()) {
            Degeneration dgn = itdg.next();
            IPoint3d s = dgn.getRepresentation().getCartesianCoords();
            double dist = o.distance(s);
            if (dist < dimL) {
              nonLocalDomain.add(dgn);
            }
          }
        }
        current.getRepresentation().setConstitutiveVariables(Degeneration.DOMAIN, nonLocalDomain);
        current.getRepresentation().setConstitutiveVariables(Degeneration.ORIGIN, current.getRepresentation().getCartesianCoords());
      }
    }
    if(this.getModel() instanceof ContinuousDiscontinuousApproach) {
      if(((ContinuousDiscontinuousApproach) this.getModel()).getPropagationCriterion() == 5)
      this.initNodeNonLocalDomain();
    }
  }
  
  public void initNodeNonLocalDomain() { //Domain of degenerations
 // computing the nonlocal domain of each node.
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      Node currentNode = nodes.next();
      IPoint3d nodePoint = currentNode.getPoint();
      ArrayList<Degeneration> nonLocalNodeDomain = new ArrayList<Degeneration>();
      ListIterator<Element> elmNode = this.getModel().getElementsList().listIterator();
      while (elmNode.hasNext()) {
        Element currentElm = elmNode.next();
        ListIterator<Degeneration> elmDegenerations = currentElm.getDegenerations().listIterator();
        while(elmDegenerations.hasNext()) {
          Degeneration currentDegeneration = elmDegenerations.next();
          IPoint3d degenerationPoint = currentDegeneration.getRepresentation().getCartesianCoords();
          double dist = nodePoint.distance(degenerationPoint);
          if (dist < dimL && (!nonLocalNodeDomain.contains(currentDegeneration))) {
            nonLocalNodeDomain.add(currentDegeneration);
          }
        }
      }
      currentNode.setNodeValues(Node.NODAL_DOMAIN, nonLocalNodeDomain);
    }
  }
  
  public void initNodeNonLocalDomain2() { // Domain of nodes
 // computing the nonlocal domain of each node.
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      Node node = nodes.next();
      IPoint3d nodePoint = node.getPoint();
      ArrayList<Node> nonLocalNodeDomain = new ArrayList<Node>();
      ListIterator<Node> nodesDomain = this.getModel().getNodesList().listIterator();
      while (nodesDomain.hasNext()) {
        Node currentNode = nodesDomain.next();
          IPoint3d currentNodePoint = currentNode.getPoint();
          double dist = nodePoint.distance(currentNodePoint);
          if (dist <= dimL) {
            nonLocalNodeDomain.add(currentNode);
          }
        
      }
      node.setNodeValues(Node.NODAL_DOMAIN, nonLocalNodeDomain);
    }
  }
  
  /**
   * Initialize With Phase Distinction.
   */
  public void initWithPhaseDistinction() {
    // computing the nonlocal domain of each degeneration.
    ListIterator<Element> elms = this.getModel().getElementsList().listIterator();
    while (elms.hasNext()) {
      Element elm = elms.next();

      ListIterator<Degeneration> elmDgs = elm.getDegenerations().listIterator();
      while (elmDgs.hasNext()) {
        Degeneration current = elmDgs.next();
        IPoint3d o = current.getRepresentation().getCartesianCoords();
        ArrayList<Degeneration> nonLocalDomain = new ArrayList<Degeneration>();

        ListIterator<Element> it = this.getModel().getElementsList().listIterator();
        while (it.hasNext()) {
          Element aux = it.next();
          ListIterator<Degeneration> itdg = aux.getDegenerations().listIterator();
          while (itdg.hasNext()) {
            Degeneration dgn = itdg.next();
            IPoint3d s = dgn.getRepresentation().getCartesianCoords();
            if(current.getMaterial().getLabel().equals(dgn.getMaterial().getLabel())) {
                double dist = o.distance(s);
                if (dist < dimL) {
                  nonLocalDomain.add(dgn);
                }
            }     
          }
        }
        current.getRepresentation().setConstitutiveVariables(Degeneration.DOMAIN, nonLocalDomain);
        current.getRepresentation().setConstitutiveVariables(Degeneration.ORIGIN, current.getRepresentation().getCartesianCoords());
      }
    }
  }

  /**
   * Returns the dimL.
   * @return the dimL
   */
  public double getDimL() {
    return dimL;
  }

  /**
   * Sets the dimL.
   * @param dimL the dimL to set
   */
  public void setDimL(double dimL) {
    this.dimL = dimL;
  }
  
  /**
   * Returns the dimLNode.
   * @return the dimLNode
   */
  public double getDimLNode() {
    return dimLNode;
  }

  /**
   * Sets the dimLNode.
   * @param dimL the dimLNode to set
   */
  public void setDimLNode(double dimLNode) {
    this.dimLNode = dimLNode;
  }

}