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

package br.ufmg.dees.insane.solution.iterativestrategy;

import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.solution.step.Step;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.IntPointValues;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * A class defining a Maximum Displacement Control.
 * 
 * @author Álefe Figueiredo, Hugo Leão and Pâmela Nogueira
 * @since October 2019
 */
public class MaxDisplacementControl extends IterativeStrategyAdapter implements IterativeStrategy, Serializable {

  private static final long serialVersionUID = 1L;

  public static final int DIRECTION_X = 1;
  public static final int DIRECTION_Y = 2;
  public static final int DIRECTION_Z = 3;
  public static final String LOAD_FACTOR = "LOAD_FACTOR";
  public static final String NODE_CONTROL = "NODE_CONTROL";
  public static final String DIRECTION_CONTROL = "DIRECTION_CONTROL";

  private Step step;
  private double loadFactor;
  private String nodeControl;
  private int directionControl;
  private int eqCtrl;
  private double lambda;
  private int stepCount;
  private IVector lastDisp;
  private IVector penDisp;

  /**
   * Constructor method.
   */
  public MaxDisplacementControl() {

  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.solution.iterativestrategy.IterativeStrategy#setIterativeStrategy(java.util.HashMap)
   * @param map map
   */
  public void setIterativeStrategy(HashMap<String, Object> map) {
    this.loadFactor = (Double) map.get(MaxDisplacementControl.LOAD_FACTOR);
    this.nodeControl = (String) map.get(MaxDisplacementControl.NODE_CONTROL);
    this.directionControl = (Integer) map.get(MaxDisplacementControl.DIRECTION_CONTROL);
    stepCount = 0;
  }

  public IVector getLastDisp() {
    return lastDisp;
  }

  public void setLastDisp(IVector lastDisp) {
    this.penDisp = this.lastDisp;
    this.lastDisp = lastDisp;
  }

  public IVector getPenDisp() {
    return penDisp;
  }

  public void setPenDisp(IVector penDisp) {
    this.penDisp = penDisp;
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.solution.iterativestrategy.IterativeStrategy#getKeys()
   * @return keys
   */
  public String[] getKeys() {
    String[] keys = new String[3];
    keys[0] = MaxDisplacementControl.LOAD_FACTOR;
    keys[1] = MaxDisplacementControl.NODE_CONTROL;
    keys[2] = MaxDisplacementControl.DIRECTION_CONTROL;

    return keys;
  }

  /**
   * Creates new Displacement Control with given attributes.
   * 
   * @param loadFactor the displacement adopted to the Displacement Control
   *          Strategy
   * @param nodeControl node label
   * @param directionControl direction
   */
  public MaxDisplacementControl(double loadFactor, String nodeControl, int directionControl) {
    this.loadFactor = loadFactor;
    this.nodeControl = nodeControl;
    this.directionControl = directionControl;
    stepCount = 0;
  }

  @Override

  public double getPredictor() {
    IVector dxp = this.step.getDxp();
    if (this.stepCount == 0) {
      eqCtrl = this.getDisplacementControlEquation();
      lambda = (loadFactor / dxp.getElement(eqCtrl - 1));
    } else {
      IVector xu = this.step.getAssembler().getXu();
      double max = 0;
      double aux;
      // IVector dx = this.step.getDx();
      for (int i = 0; i < xu.getSize(); i++) {
        double ratio = (this.lastDisp.getElement(i) - this.penDisp.getElement(i)) / this.penDisp.getElement(i);
        aux = Math.abs(ratio);
        if (aux > max && lastDisp.getElement(i) > 10e-9) {
          max = aux;
          eqCtrl = i + 1;
        }
      }

      if (this.lastDisp.getElement(eqCtrl - 1) < this.penDisp.getElement(eqCtrl - 1)) {
        loadFactor = -Math.abs(loadFactor);
      } else {
        loadFactor = Math.abs(loadFactor);
      }

      lambda = (loadFactor / dxp.getElement(eqCtrl - 1));
    }
    stepCount++;

    // Percorre a lista de nós do modelo
    ArrayList<Node> nodeList = step.getAssembler().getModel().getNodesList();
    for (int j = 0; j < nodeList.size(); j++) {
      Node auxNode = nodeList.get(j);
      IntPointValues nodeEquations = (IntPointValues) auxNode.getNodeValues(Node.EQUATIONS);
      int equationX = nodeEquations.getIntPointValue(0);
      int equationY = nodeEquations.getIntPointValue(1);

      // Encontra a equação e determina o nó de controle
      if (equationX == eqCtrl || equationY == eqCtrl) {
        this.setNodeControl(auxNode.getLabel());
        break;
      }
    }

    return lambda;
  }

  @Override

  public double getCorrector() throws Exception {
    eqCtrl = this.getDisplacementControlEquation();
    double control = this.getLoadFactorControl();
    lambda = (-this.step.getDxq().getElement(eqCtrl - 1) / this.step.getDxp().getElement(eqCtrl - 1));
    lambda = lambda * control;
    return lambda;
  }

  @Override

  public double getLoadFactor() {
    return loadFactor;
  }

  @Override

  public void setLoadFactor(double lf) {
    this.loadFactor = lf;
  }

  @Override

  public double getLambda() {
    return lambda;
  }

  public void setLambda(double lambda) {
    this.lambda = lambda;
  }

  /**
   * getNodeControl.
   * 
   * @return Returns the nodeControl.
   */
  public String getNodeControl() {
    return nodeControl;
  }

  /**
   * Sets node control.
   * 
   * @param no node label
   */
  public void setNodeControl(String no) {
    this.nodeControl = no;
  }

  /**
   * getDirectionControl.
   * 
   * @return Returns the directionControl.
   */
  public int getDirectionControl() {
    return directionControl;
  }

  /**
   * Sets direction control.
   * 
   * @param dir direction
   */
  public void setDirectionControl(int dir) {
    this.directionControl = dir;
  }

  @Override

  public void setStep(Step sp) {
    this.step = sp;
  }

  @Override

  public Step getStep() {
    return step;
  }

  /**
   * Returns the displacement control equation number.
   * 
   * @return the eqCtrl.
   */
  public int getDisplacementControlEquation() {
    int eqNumber = this.step.getAssembler().getModel().getNode(nodeControl).getNodeValues(Node.EQUATIONS).getIntPointValue(directionControl - 1);
    if (this.step.getAssembler().getModel() instanceof BemModel) {
      return eqNumber - ((BemModel) this.step.getAssembler().getModel()).getNumberOfRestrictedDoFsUntilADefinedEqNumber(eqNumber);
    } else {
      return eqNumber;
    }
  }

}