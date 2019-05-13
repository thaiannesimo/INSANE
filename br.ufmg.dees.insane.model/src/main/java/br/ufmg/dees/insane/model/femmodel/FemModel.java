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

package br.ufmg.dees.insane.model.femmodel;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * A class representing a FEM model.
 * @author Flavio Fonseca, Roque Pitangueira, Luciana Camara
 * @since September 2003, last modified August 2012
 */
public class FemModel extends Model implements java.io.Serializable {

  private static final long serialVersionUID = 1L;

  private double penaltyParameter;
  
  private double kappaParameter;
  
  @Override
  public void init() {
    this.initKeys();
    ListIterator<Node> i = this.getNodesList().listIterator();
    while (i.hasNext()) {
      Node node = i.next();
      node.clearDOFLables();
    //  System.out.println("elem node " + node.getLabel());
    }
    ListIterator<Element> j = this.getElementsList().listIterator();
    while (j.hasNext()) {
      Element elem = j.next();
      System.out.println("elem label " + elem.getLabel());
      elem.setGlobalAnalysisModel(this.getGlobalAnalysisModel());
      elem.init();
     // System.out.println("elem label " + elem.getLabel());
    }
  }

  /**
   * Initiates the static variables of the node, according the Model Problem Driver.
   */
  public void initKeys() {
    Node.setNodeLabels(Node.STATE_VARIABLE, this.getProblemDriver().getStateVariableLabel());
    Node.setNodeLabels(Node.DERIVED_STATE_VARIABLE, this.getProblemDriver().getDerivedStateVariableLabel());
    Node.setNodeLabels(Node.SECOND_DERIVED_STATE_VARIABLE, this.getProblemDriver().getSecondDerivedStateVariableLabel());
    Node.setNodeLabels(Node.DUAL_VARIABLE, this.getProblemDriver().getDualVariableLabel());
    Node.setNodeLabels(Node.PRE_STATE_VARIABLE, "Prescribed " + this.getProblemDriver().getStateVariableLabel());
    Node.setNodeLabels(Node.PRE_DERIVED_STATE_VARIABLE, "Prescribed " + this.getProblemDriver().getDerivedStateVariableLabel());
    Node.setNodeLabels(Node.PRE_DUAL_VARIABLE, "Prescribed " + this.getProblemDriver().getDualVariableLabel());
    Node.setNodeLabels(Node.UNKNOWN_DUAL_VARIABLE, "Unknown " + this.getProblemDriver().getDualVariableLabel());
    Node.setNodeLabels(Node.COEFFICIENTS_A, this.getProblemDriver().getCoefficientALabel());
    Node.setNodeLabels(Node.COEFFICIENTS_B, this.getProblemDriver().getCoefficientBLabel());
    Node.setNodeLabels(Node.COEFFICIENTS_C, this.getProblemDriver().getCoefficientCLabel());
  }

  @Override
  public void clean() {
  }

  @Override
  public void cleanResults() {
    ListIterator<Node> i = this.getNodesList().listIterator();
    while (i.hasNext()) {
      Node no = i.next();
      no.cleanResults();
    }
  }

  @Override
  public void update() throws Exception {
    this.setChanged();
    this.hasChanged();
    this.notifyObservers(this);
    ListIterator<Element> elements = this.getElementsList().listIterator();
    while (elements.hasNext()) {
      Element elm = elements.next();
      elm.update();
    }
  }

  /**
   * Returns the keys for nodal values.
   * @return the keys for nodal values
   */
  public ArrayList<String> getNodeKeys() {
    ArrayList<String> keys = new ArrayList<String>();
    for (int i = 0; i < this.getAnalysisModelsList().size(); i++) {
      AnalysisModel anl = this.getAnalysisModelsList().get(i);
      StringPointValues dofLabels = anl.getDofLabels();
      for (int j = 0; j < dofLabels.getSize(); j++) {
        keys.add(this.getProblemDriver().getStateVariableLabel() + "-" + dofLabels.getPointValue(j));
        keys.add(this.getProblemDriver().getDualVariableLabel() + "-" + dofLabels.getPointValue(j));
      }
    }
    return keys;
  }

  /**
   * Returns the keys for element values.
   * @return the keys for element values
   */
  public ArrayList<String> getElementKeys() {
    ArrayList<String> keys = new ArrayList<String>();
    for (int i = 0; i < this.getAnalysisModelsList().size(); i++) {
      AnalysisModel anl = this.getAnalysisModelsList().get(i);
      for (int j = 0; j < anl.getInternalVariablesLabels().length; j++) {
        keys.add(anl.getInternalVariablesLabels()[j]);
      }
      for (int j = 0; j < anl.getDualInternalVariablesLabels().length; j++) {
        keys.add(anl.getDualInternalVariablesLabels()[j]);
      }
    }
    return keys;
  }


  /**
   * Gets the penalty parameter.
   * @return penalty parameter
   */
  public double getPenaltyParameter() {
    return penaltyParameter;
  }
  
  /**
   * Gets the kappa.
   * @return kappa
   */
  public double getKappaParameter() {
    return this.kappaParameter;
  }
  
  /**
   * Sets the kappa.
   * @param kappa kappa
   */
  public void setKappaParameter(double kappa) {
    this.kappaParameter = kappa;
  }

  /**
   * Sets the penalty parameter.
   * @param penaltyParameter penalty parameter
   */
  public void setPenaltyParameter(double penaltyParameter) {
    this.penaltyParameter = penaltyParameter;
  }
  
}

