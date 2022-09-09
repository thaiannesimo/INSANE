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

package br.ufmg.dees.insane.model.bemmodel.node;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.IntPointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * A class representing a BEM node.
 * @author Filipe Emanuel, Roque Pitangueira
 * @since September 2011
 */
public class BemNode extends Node {

  private static final long serialVersionUID = 1L;

  private boolean detached = false;
  private boolean internal = false;
  private boolean active = true;
  private boolean preAffectedNode = false;

  private Degeneration dgn;

  /**
   * Constructs a BemNode settings its point and initializing the map.
   * @param p The point of this Node.
   */
  public BemNode(IPoint3d p) {
    setPoint(p);
    this.setNodeValues(new HashMap<String, Object>());
  }

  /**
   * Constructs a BemNode settings its point and initializing the map.
   * @param p The point of this Node.
   * @param l The label of this Node.
   */
  public BemNode(IPoint3d p, String l) {
    setPoint(p);
    setLabel(l);
    this.setNodeValues(new HashMap<String, Object>());
  }

  /** Constructs a Node and and initialize the map. */
  public BemNode() {
    this.setNodeValues(new HashMap<String, Object>());
  }

  /** Updates all variables of the degeneration of this BemNode. */
  public void update() {
    getDgn().update();
  }

  /**
   * Get this node degeneration.
   * @return This node degeneration.
   */
  public Degeneration getDgn() {
    return dgn;
  }

  /**
   * Set this node degeneration.
   * @param dgn The degeneration to be set.
   */
  public void setDgn(Degeneration dgn) {
    this.dgn = dgn;
  }

  /**
   * Get if this node is internal or not.
   * @return This node internal status (true/false).
   */
  public boolean isInternal() {
    return internal;
  }

  /**
   * Set this node internal status (true/false).
   * @param internal The boolean value to be set.
   */
  public void setInternal(boolean internal) {
    this.internal = internal;
  }

  /**
   * Get if this node is active-as-collocation-point or not.
   * @return This node internal status (true/false).
   */
  public boolean isActive() {
    return active;
  }
  /**
   * Set this node active-as-collocation-point status (true/false).
   * @param active The boolean value to be set.
   */
  public void setActive(boolean active) {
    this.active = active;
  }

  
  public boolean isPreAffectedNode() {
    return preAffectedNode;
  }
  public void setPreAffectedNode(boolean preAffectedNode) {
    this.preAffectedNode = preAffectedNode;
  }


  /**
   * Set this node as detached from elements (true/false).
   * @param detached The boolean value to be set.
   */
  public void setDetached(boolean detached) {
    this.detached = detached;
  }

  /**
   * Get if this node is detached from elements.
   * @return This node internal status (true/false).
   */
  public boolean isDetached() {
    return detached;
  }

  /**
   * Initialize BemNodeDegeneration.
   * @param am AnalysisModel.
   * @param mat Material.
   * @param cm ConstitutiveModel.
   */
  public void init(AnalysisModel am, Material mat, ConstitutiveModel cm) {

    // node first initialization setting the same material,
    // constitutive and analysis model on all model nodes.
    // yet to check alternative ways!!

    if (this.getDgn() == null) {

      PrescribedDegeneration dgn = new PrescribedDegeneration();
      dgn.setOriginalLabel("PrescribedDegeneration");
      Representation rep = new Representation(cm, am);
      dgn.setMaterial(mat);
      rep.setCartesianCoords(getPoint());
      dgn.setRepresentation(rep);
      dgn.init();

      setDgn(dgn);

    }

    clearDofLables();
    ArrayList<StringPointValues> nodalDoflabels = am.getDofLabels(1);
    StringPointValues newDofs = new StringPointValues();
    newDofs = nodalDoflabels.get(0);
    init(newDofs);

  }

  @Override
  public void init(PointValues dofLabels) {

    this.setNodeValues(DOF_LABELS, dofLabels);

    DoublePointValues stateVar = new DoublePointValues();
    IntPointValues equations = new IntPointValues();
    IntPointValues divequations = new IntPointValues();

    for (int i = 0; i < dofLabels.getSize(); i++) {
      stateVar.addPointValue(0.0);
      equations.addPointValue(0);
    }

    for (int i = 0; i < dgn.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables(); i++) {
      divequations.addPointValue(0);
    }

    this.setNodeValues(Node.STATE_VARIABLE, stateVar);
    this.setNodeValues(Node.EQUATIONS, equations);
    this.setNodeValues(Node.DIVEQUATIONS, divequations);

  }

  /**
   * Check if a node coincides with another.
   * @param n A node.
   * @return A boolean.
   */
  public boolean coincides(BemNode n) {

    if ((n == null) || (n.getClass() != this.getClass())) {
      return false;
    }

    double tol = 1e-8;

    for (int i = 0; i < this.getCoords().length; i++) {
      if (Math.abs(this.getCoords()[i] - n.getCoords()[i]) > tol) {
        return false;
      }
    }

    return true;

  }

  /**
   * Check if a node coincides with another.
   * @param n1 A node.
   * @param n2 A node.
   * @return A boolean.
   */
  public static boolean coincides(Node n1, Node n2) {

    if (n1 == null || n2 == null || (n1.getClass() != n2.getClass())) {
      return false;
    }

    double tol = 1e-8;

    for (int i = 0; i < n1.getCoords().length; i++) {
      if (Math.abs(n1.getCoords()[i] - n2.getCoords()[i]) > tol) {
        return false;
      }
    }

    return true;

  }

  @Override
  public String toString() {
    String s = "\n";

    s += getLabel();

    if (isActive()) {
      s += " >> Active";
    } else {
      s += " >> Inactive";
    }
    if (isInternal()) {
      s += " >> Internal";
    }

    s += "\nCoordinates:\t";
    for (int i = 0; i < getCoords().length; i++) {
      s += getCoords()[i] + "   ";
    }

    if (!isInternal()) {

      if (this.getNodeValues().containsKey(Node.RESTRAINTS)) {
        s += "\nRESTRAINTS: \t";
        ArrayList<Boolean> bpv = this.getNodeValues(Node.RESTRAINTS).getBooleanPointValue();
        for (int i = 0; i < bpv.size(); i++) {
          s += bpv.get(i) + "   ";
        }
      }

      if (this.getNodeValues().containsKey(Node.EQUATIONS)) {
        s += "\nEQUATIONS:  ";
        ArrayList<Integer> ipv = this.getNodeValues(Node.EQUATIONS).getIntPointValue();
        for (int i = 0; i < ipv.size(); i++) {
          s += "\t" + ipv.get(i);
        }
      }

      if (this.getNodeValues().containsKey(Node.STATE_VARIABLE)) {
        s += "\nSTATE_VAR:  ";
        ArrayList<Double> dpv = this.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue();
        for (int i = 0; i < dpv.size(); i++) {
          s += "\t" + dpv.get(i);
        }
      }

    }

    if (this.getNodeValues().containsKey(Node.DIVEQUATIONS)) {
      s += "\nDIVEQUATIONS:";
      ArrayList<Integer> ipv = this.getNodeValues(Node.DIVEQUATIONS).getIntPointValue();
      for (int i = 0; i < ipv.size(); i++) {
        s += "\t" + ipv.get(i);
      }
    }

    s += "\n";

    return s;

  }

}