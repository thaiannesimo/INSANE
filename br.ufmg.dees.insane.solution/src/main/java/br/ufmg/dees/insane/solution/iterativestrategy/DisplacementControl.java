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

import java.io.Serializable;
import java.util.HashMap;

/**
 * A class defining a Displacement Control.
 * @author Jamile Fuina, Roque Pitangueira, Samuel Penna
 * @since July 2005
 */
public class DisplacementControl extends IterativeStrategyAdapter implements IterativeStrategy, Serializable {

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
  
  /**
   * Constructor method.
   */
  public DisplacementControl() {
  }

  /**
   * (non-Javadoc).
   * @see br.ufmg.dees.insane.solution.iterativestrategy.IterativeStrategy#setIterativeStrategy(java.util.HashMap)
   * @param map map
   */
  public void setIterativeStrategy(HashMap<String, Object> map) {
    this.loadFactor = (Double) map.get(DisplacementControl.LOAD_FACTOR);
    this.nodeControl = (String) map.get(DisplacementControl.NODE_CONTROL);
    this.directionControl = (Integer) map.get(DisplacementControl.DIRECTION_CONTROL);
  }

  /**
   * (non-Javadoc).
   * @see br.ufmg.dees.insane.solution.iterativestrategy.IterativeStrategy#getKeys()
   * @return keys
   */
  public String[] getKeys() {
    String[] keys = new String[3];
    keys[0] = DisplacementControl.LOAD_FACTOR;
    keys[1] = DisplacementControl.NODE_CONTROL;
    keys[2] = DisplacementControl.DIRECTION_CONTROL;

    return keys;
  }

  /**
   * Creates new Displacement Control with given attributes.
   * @param loadFactor the displacement adopted to the Displacement Control Strategy
   * @param nodeControl node label
   * @param directionControl direction
   */
  public DisplacementControl(double loadFactor, String nodeControl, int directionControl) {
    this.loadFactor = loadFactor;
    this.nodeControl = nodeControl;
    this.directionControl = directionControl;

  }

  @Override

  public double getPredictor() {
    eqCtrl = this.getDisplacementControlEquation();
    IVector xp = this.step.getDxp();
    lambda = (loadFactor / xp.getElement(eqCtrl - 1));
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
   * @return Returns the nodeControl.
   */
  public String getNodeControl() {
    return nodeControl;
  }

  /**
   * Sets node control.
   * @param no node label
   */
  public void setNodeControl(String no) {
    this.nodeControl = no;
  }

  /**
   * getDirectionControl.
   * @return Returns the directionControl.
   */
  public int getDirectionControl() {
    return directionControl;
  }

  /**
   * Sets direction control.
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
   * @return the eqCtrl.
   */
  public int getDisplacementControlEquation() {
    // checar se o nó de controle está na lista de nós, se não, tentar transferir para outro próximo
    int eqNumber = 0;
    try {
      eqNumber = this.step.getAssembler().getModel().getNode(nodeControl).getNodeValues(Node.EQUATIONS).getIntPointValue(directionControl - 1);
    } catch (NullPointerException e) {
      System.out.print("\n\n   Error : check if the defined control node exists!\n\n");
    }
//    int eqNumber = this.step.getAssembler().getModel().getNode(nodeControl).getNodeValues(Node.EQUATIONS).getIntPointValue(directionControl - 1);
    if (this.step.getAssembler().getModel() instanceof BemModel) {
      return eqNumber - ((BemModel) this.step.getAssembler().getModel()).getNumberOfRestrictedDoFsUntilADefinedEqNumber(eqNumber);
    } else {
      return eqNumber;
    }
  }
  
}