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
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.SurfaceDiscontinuityByGfem;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.solution.step.StandardNewtonRaphson;
import br.ufmg.dees.insane.solution.step.Step;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;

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
  
  private StandardNewtonRaphson step;
  private double loadFactor;
  private double lambda;
  private SignControl signControl;
  private double arcLength;
  private IVector incXinicial;
  private IVector incX;
  private IVector stepIncX;
  private int a = 1;
  private int nCrackTipElms;
  private LinearEquationSystems sel;
  
  protected LoadFactorChange loadFactorChange = new LoadFactorChange(false);

  /**
   * Constructor method.
   */
  public SphericalArcLengthControlWithZeroSIFCondition() {
    
  }
  
  @Override
  public double getPredictor() throws Exception {
    IVector xp = this.step.getDxp();
    int n = xp.getSize();
    incXinicial = new IVector(n);
    incX = new IVector(n);

    if (a == 1) {
      this.arcLength = this.loadFactor * Math.sqrt(xp.dot(xp));
    }

    lambda = this.arcLength / Math.sqrt(xp.dot(xp));
    
    nCrackTipElms = 0;
    ListIterator<Element> elements = step.getAssembler().getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      if (element.getElementValues().containsKey("CRACK_TIP_POINTS")) {
        nCrackTipElms++;
      }
    }
    
    //signControl = new StepIncrementSignControl(this.step, this.stepIncX); //size don't match when new DOFs are added
    signControl = new PivotSignControl(this.step.getCuu());
    double sign = signControl.getSign();
    lambda = lambda * sign;
    
    incXinicial.scale(lambda, xp);
    incX.add(incX, incXinicial);
    a++;

    stepIncX = new IVector(n);
    stepIncX.zero();

    return lambda;
  }

  @Override
  public double getCorrector() throws Exception {
    
    //////////////////////////////////////////////
    if (sel == null) {
      sel = new LinearEquationSystems(step.getSolverType());
    }
    sel.setSystem(step.getCuu(), step.getR());
    sel.solveEquations();
    IVector dq = sel.getXVector();
    //////////////////////////////////////////////
    
    IVector q = step.getX();
    //IVector dq = step.getDxq();
    IVector qi = new IVector(q.getSize());
    qi.add(q, dq);
    IVector qe = step.getDxp();
    double ft = 0;
    ListIterator<Material> materials = step.getAssembler().getModel().getMaterialsList().listIterator();
    while (materials.hasNext()) {
      Material material = materials.next();
      if (material instanceof ConcreteCohesiveCrack) {
        ft = material.getMaterialValues(ConcreteCohesiveCrack.TENSILE_STRENGTH);
      }
    }
    
    //SurfaceDiscontinuityByGfem sd = ((SurfaceDiscontinuityByGfem)((GFemModel) step.getAssembler().getModel()).getDiscontinuities2().get(0));
    
    // teste 1
    /*int position = 0;
    if (nCrackTipElms > 2) {
      position = (int) Math.round(step.getAssembler().getS().size() / 2.0);
    }
    IVector s = step.getAssembler().getS().get(position);
    double sqi = s.dot(qi);
    double sqe = s.dot(qe);
    if (sqe != 0) {
      lambda = (ft - sqi) / sqe;
    }*/
    // teste 1
    
    // teste 2
    IVector s = step.getAssembler().getS().get(0);
    double sqi = s.dot(qi);
    double sqe = s.dot(qe);
    if (sqe != 0) {
      lambda = ((((double) nCrackTipElms) * ft) - sqi) / sqe;
    }
    // teste 2
    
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
    step = (StandardNewtonRaphson)sp;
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
  
  
  public LoadFactorChange getLoadFactorChange() {
    return loadFactorChange;
  }
  
  public void setLoadFactorChange(LoadFactorChange loadFactorChange) {
    this.loadFactorChange = loadFactorChange;
  }

}
