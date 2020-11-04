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

import br.ufmg.dees.insane.materialmedia.material.ConcreteCohesiveCrack;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.solution.step.Step;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.HashMap;
import java.util.ListIterator;

/**
 * A IterativeStrategy class similar to that of a “spherical arc-length” for nonlinear cohesive cracks problems, 
 * where the zero stress intensity factor condition is imposed. For cohesive cracks, the stress intensity factor 
 * at the crack front should vanish, which implies that the crack closes smoothly.
 * @author Kelson Wolff
 * @since November 2020
 * @see https://doi.org/10.1002/nme.849
 * @see https://doi.org/10.1108/EC-08-2013-0203
 */
public class SphericalArcLengthControlWithZeroSIFCondition extends IterativeStrategyAdapter implements IterativeStrategy {

  private static final long serialVersionUID = 1L;
  
  private Step step;
  private double loadFactor;
  private double lambda;

  /**
   * Constructor method.
   */
  public SphericalArcLengthControlWithZeroSIFCondition() {
    // TODO Auto-generated constructor stub
  }

  @Override
  public double getPredictor() throws Exception {
    lambda = loadFactor;
    return lambda;
  }

  @Override
  public double getCorrector() throws Exception {
    IVector q = step.getX();
    IVector dq = step.getDxq();
    IVector qi = new IVector(q.getSize());
    qi.add(q, dq);
    IVector qe = step.getDxp();
    IVector s = step.getAssembler().getS();
    double sqi = s.dot(qi);
    double sqe = s.dot(qe);
    double ft = 0;
    ListIterator<Material> materials = step.getAssembler().getModel().getMaterialsList().listIterator();
    while (materials.hasNext()) {
      Material material = materials.next();
      if (material instanceof ConcreteCohesiveCrack) {
        ft = material.getMaterialValues(ConcreteCohesiveCrack.TENSILE_STRENGTH);
      }
    }
    lambda = (ft - sqi) / sqe;
    return lambda;
  }

  @Override
  public double getLoadFactor() {
    return loadFactor;
  }

  @Override
  public void setLoadFactor(double lf) {
    loadFactor = lf;

  }

  @Override
  public double getLambda() {
    return lambda;
  }

  @Override
  public void setStep(Step sp) {
    step = sp;
  }

  @Override
  public Step getStep() {
    return step;
  }

  @Override
  public void setIterativeStrategy(HashMap<String, Object> map) {
    // TODO Auto-generated method stub

  }

  @Override
  public String[] getKeys() {
    // TODO Auto-generated method stub
    return null;
  }

}
