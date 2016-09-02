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

import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.solution.solveradapter.BEMSolverAdapter;
import br.ufmg.dees.insane.solution.step.Step;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.io.Serializable;
import java.util.HashMap;

/**
 * A class defining an iterative strategy which control strain components.
 * 
 * @author Rodrigo Peixoto, Filipe Emanuel, Jamile Fuina, Roque Pitangueira,
 *         Samuel Penna
 * @since June 2013
 */
public class StrainControl implements IterativeStrategy, Serializable {

  private static final long serialVersionUID = 1L;

  public static final String LOAD_FACTOR = "LOAD_FACTOR";
  public static final String NODE_CONTROL = "NODE_CONTROL";
  public static final String COMPONENTS_CONTROL = "COMPONENTS_CONTROL";

  private Step step;
  private double loadFactor;

  private String nodeControl;
  private IVector mC;

  private double lambda;

  /**
   * Creates new Displacement Control with given attributes.
   * 
   * @param loadFactor the displacement adopted to the Displacement Control
   *          Strategy
   * @param nodeControl node label
   * @param mC A vector which defines which components to consider.
   */
  public StrainControl(double loadFactor, String nodeControl, IVector mC) {
    this.loadFactor = loadFactor;
    this.nodeControl = nodeControl;
    this.mC = mC;

  }

  /**
   * @see br.ufmg.dees.insane.solution.iterativestrategy.IterativeStrategy#setIterativeStrategy(java.util.HashMap)
   * @param map map
   */
  public void setIterativeStrategy(HashMap<String, Object> map) {
    this.loadFactor = (Double) map.get(StrainControl.LOAD_FACTOR);
    this.nodeControl = (String) map.get(StrainControl.NODE_CONTROL);
    this.mC = (IVector) map.get(StrainControl.COMPONENTS_CONTROL);
  }

  /**
   * @see br.ufmg.dees.insane.solution.iterativestrategy.IterativeStrategy#getKeys()
   * @return keys
   */
  public String[] getKeys() {
    String[] keys = new String[3];
    keys[0] = StrainControl.LOAD_FACTOR;
    keys[1] = StrainControl.NODE_CONTROL;
    keys[2] = StrainControl.COMPONENTS_CONTROL;
    return keys;
  }

  /** {@inheritDoc} */
  public double getPredictor() {

    IVector ep = ((BEMSolverAdapter) this.step.getSolverAdapter()).getEp();

    int position = this.step.getAssembler().getModel().getNode(nodeControl)
        .getNodeValues(Node.DIVEQUATIONS).getIntPointValue(0) - 1;
    int size = this.step.getAssembler().getModel().getNode(nodeControl)
        .getNodeValues(Node.DIVEQUATIONS).getSize();

    IVector strainCtrl = ep.getVector(position, size);

    lambda = loadFactor / mC.dot(strainCtrl);

    return lambda;
  }

  /** {@inheritDoc} */
  public double getCorrector() throws Exception {

    IVector deq = ((BEMSolverAdapter) this.step.getSolverAdapter()).getdEq();
    IVector ep = ((BEMSolverAdapter) this.step.getSolverAdapter()).getEp();

    int position = this.step.getAssembler().getModel().getNode(nodeControl)
        .getNodeValues(Node.DIVEQUATIONS).getIntPointValue(0) - 1;
    int size = this.step.getAssembler().getModel().getNode(nodeControl)
        .getNodeValues(Node.DIVEQUATIONS).getSize();

    IVector strainCtrlQ = deq.getVector(position, size);
    IVector strainCtrlP = ep.getVector(position, size);

    lambda = -mC.dot(strainCtrlQ) / mC.dot(strainCtrlP);
    return lambda;
  }

  /** {@inheritDoc} */
  public double getLoadFactor() {
    return loadFactor;
  }

  /** {@inheritDoc} */
  public void setLoadFactor(double lf) {
    this.loadFactor = lf;
  }

  /** {@inheritDoc} */
  public double getLambda() {
    return lambda;
  }

  /** {@inheritDoc} */
  public void setLambda(double lambda) {
    this.lambda = lambda;
  }

  /** @return Returns the nodeControl. */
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

  /** @return Returns the directionControl. */
  public IVector getComponentsControl() {
    return mC;
  }

  /**
   * Sets mC control vector.
   * 
   * @param mC A IVector
   */
  public void setComponentsControl(IVector mC) {
    this.mC = mC;
  }

  /** {@inheritDoc} */
  public void setStep(Step sp) {
    this.step = sp;
  }

  /** {@inheritDoc} */
  public Step getStep() {
    return step;
  }

}
