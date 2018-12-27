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
import br.ufmg.dees.insane.solution.step.MfreeStandardNewtonRaphson;

import java.io.Serializable;

/**
 * A class defining a Displacement Control.
 * @author Jamile Fuina, Roque Pitangueira, Samuel Penna
 * @since July 2005
 */
public class MfreeDisplacementControl extends DisplacementControl implements IterativeStrategy, Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * Constructor method.
   */
  public MfreeDisplacementControl() {
  }

  /**
   * Creates new Displacement Control with given attributes.
   * @param loadFactor the displacement adopted to the Displacement Control Strategy
   * @param nodeControl node label
   * @param directionControl direction
   */
  public MfreeDisplacementControl(double loadFactor, String nodeControl, int directionControl) {
    setLoadFactor(loadFactor);
    setNodeControl(nodeControl);
    setDirectionControl(directionControl);
  }

  @Override
  public double getPredictor() {
    int eqCtrl = getStep().getAssembler().getModel().getNode(getNodeControl()).getNodeValues(Node.EQUATIONS).getIntPointValue(getDirectionControl() - 1);
    // IVector xp = ((MfreeStandardNewtonRaphson) this.step).getDxpMfree();
    double dxp = ((MfreeStandardNewtonRaphson) getStep()).getDxpMfree().getElement(eqCtrl - 1);
    double lambda = getLoadFactor() / dxp;
    setLambda(lambda);
    // lambda = loadFactor / xp.getElement(eqCtrl - 1);
    return lambda;
  }

  @Override
  public double getCorrector() throws Exception {
    int eqCtrl = getStep().getAssembler().getModel().getNode(getNodeControl()).getNodeValues(Node.EQUATIONS).getIntPointValue(getDirectionControl() - 1);
    double dxq = ((MfreeStandardNewtonRaphson) getStep()).getDxqMfree().getElement(eqCtrl - 1);
    double dxp = ((MfreeStandardNewtonRaphson) getStep()).getDxpMfree().getElement(eqCtrl - 1);
    double lambda = -dxq / dxp;
    setLambda(lambda);
    // lambda = -this.step.getDxq().getElement(eqCtrl - 1) /
    // this.step.getDxp().getElement(eqCtrl - 1);
    return lambda;
  }

}