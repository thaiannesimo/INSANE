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

import br.ufmg.dees.insane.solution.step.MfreeStandardNewtonRaphson;
import br.ufmg.dees.insane.solution.step.Step;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.HashMap;

/**
 * A class defining a Generalized Displacement Control.
 * @author Jamile Fuina, Roque Pitangueira, Samuel Penna
 * @since July 2005
 */
public class MfreeGeneralizedDisplacementControl  extends IterativeStrategyAdapter  implements IterativeStrategy {
  private static final long serialVersionUID = 1L;
  private Step step;
  private double loadFactor;
  private double lambda;
  private IVector dxi;
  private IVector dxi1;
  private IVector sumdx;
  private double aux1;
  private int q = 1;

  public static final String LOAD_FACTOR = "LOAD_FACTOR";
  
  protected LoadFactorChange loadFactorChange = new LoadFactorChange(false);

  /**
   * Constructor method.
   */
  public MfreeGeneralizedDisplacementControl() {
  }

  @Override
  public void setIterativeStrategy(HashMap<String, Object> map) {
    this.loadFactor = (Double) map.get(MfreeGeneralizedDisplacementControl.LOAD_FACTOR);
  }

  @Override
  public String[] getKeys() {
    String[] keys = new String[1];
    keys[0] = MfreeGeneralizedDisplacementControl.LOAD_FACTOR;
    return keys;
  }

  /**
   * Constructor.
   * @param loadFactor the displacement adopted to the Displacement Control Strategy
   */
  public MfreeGeneralizedDisplacementControl(double loadFactor) {
    this.loadFactor = loadFactor;
  }

  @Override
  public double getPredictor() {
    if (q == 1) {
      sumdx = new IVector(step.getAssembler().getSizeOfXu());
      dxi = new IVector(step.getAssembler().getSizeOfXu());
      dxi1 = new IVector(step.getAssembler().getSizeOfXu());
      IVector xp = ((MfreeStandardNewtonRaphson) getStep()).getDxpMfree();
      dxi = xp;
      dxi1 = xp;
      aux1 = xp.dot(xp);
      lambda = this.loadFactor;
    } else {
      IVector xp = ((MfreeStandardNewtonRaphson) getStep()).getDxpMfree();
      dxi1 = dxi;
      dxi = ((MfreeStandardNewtonRaphson) getStep()).getDxpMfree();
      double gsp = aux1 / dxi1.dot(xp);
      lambda = this.loadFactor * Math.sqrt(Math.abs(gsp));
      if ((sumdx.dot(xp)) < 0.0) {
        lambda *= -1;
      }
    }
    sumdx.scale(lambda, ((MfreeStandardNewtonRaphson) getStep()).getDxpMfree());
    q++;
    return lambda;
  }

  @Override
  public double getCorrector() throws Exception {
    IVector unbalancedX = ((MfreeStandardNewtonRaphson) getStep()).getDxqMfree();
    IVector xp = ((MfreeStandardNewtonRaphson) getStep()).getDxpMfree();
    lambda = -dxi1.dot(unbalancedX) / dxi1.dot(xp);
    IVector aux2 = new IVector(this.step.getAssembler().getSizeOfXu());
    IVector aux3 = new IVector(this.step.getAssembler().getSizeOfXu());
    aux2.scale(lambda, xp);
    aux3.add(aux2, unbalancedX);
    sumdx.add(sumdx, aux3);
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

  @Override
  public void setStep(Step sp) {
    this.step = sp;
  }

  @Override
  public Step getStep() {
    return step;
  }
  
  public LoadFactorChange getLoadFactorChange() {
    return loadFactorChange;
  }
  
  public void setLoadFactorChange(LoadFactorChange loadFactorChange) {
    this.loadFactorChange = loadFactorChange;
  }

}