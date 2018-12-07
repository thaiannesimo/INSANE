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

package br.ufmg.dees.insane.solution.step;

import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.linearalgebra.solver.Solver;

/**
 * Class representing an Orthogonal Residue Standard Newton-Raphson.
 * @author Jamile Fuina, Roque Pitangueira
 */
public class OrthogonalResidueStandardNewtonRaphson extends StandardNewtonRaphson {

  private static final long serialVersionUID = 1L;
  private IVector incXinicial;
  private IVector incX;
  private IVector incR;
  private double csi;
  private double dXmax;
  private double dIncFactor;

  /**
   * Constructor.
   */
  public OrthogonalResidueStandardNewtonRaphson() {
    super();
  }

  /**
   * Constructor.
   * @param numMaxIterations numMaxIterations
   * @param tolerance tolerance
   * @param convType convType
   * @param dXmax dXmax
   */
  public OrthogonalResidueStandardNewtonRaphson(int numMaxIterations, double tolerance, byte convType, double dXmax) {
    super(numMaxIterations, tolerance, convType);
    this.dXmax = dXmax;
  }

  @Override
  public void assignStepState(double lambda) {
    this.dIncFactor = lambda;
    incX.scale(this.dIncFactor, this.getDxp());
    this.correct(incX);
    double aux1 = incX.dot(incXinicial);
    if (this.getCurrentIteration() == 1 && this.getLabel() == 1) {
      this.setLoadFactorTotal(this.getLoadFactorTotal() + dIncFactor);
    }
    if (aux1 < 0.0) {
      this.dIncFactor = -1.0 * this.dIncFactor;
      incX.scale(-1.0);
    }
    this.getR().scale(this.getLoadFactorTotal(), this.getP());
    incR.scale(this.dIncFactor, this.getP());
    this.getX().add(this.getX(), incX);
    this.getAssembler().setXu(this.getX());
  }

  @Override
  public IVector getXq() throws Exception {
    LinearEquationSystems sel = new LinearEquationSystems(Solver.SolverType.Crout);
    this.setF(this.getAssembler().getFp());
    IVector aux1 = new IVector(this.getNumEq());
    aux1.sub(this.getR(), this.getF());
    double aux2 = aux1.dot(incX);
    double aux3 = incR.dot(incX);
    csi = -aux2 / aux3;
    incR.scale(csi);
    this.getQ().add(aux1, incR);
    sel.setSystem(this.getAssembler().getIncrementalCuu(), this.getQ());
    sel.solveEquations();
    this.setDx(sel.getXVector());
    //this.setDx(this.getLes().croutSolver(this.getAssembler().getIncrementalCuu(), this.getQ()));
    this.correct(this.getDx());
    return this.getDx();
  }

  /**
   * Corrects step.
   * @param x x
   */
  private void correct(IVector x) {
    double normX = x.norm();
    if (normX > dXmax) {
      x.scale(dXmax / normX);
    }
  }

  /**
   * Sets DXmax.
   * @param dx dx
   */
  public void setDXmax(double dx) {
    this.dXmax = dx;
  }

  /**
   * Returns Csi.
   * @return csi
   */
  public double getCsi() {
    return this.csi;
  }

  /**
   * Returns DIncFactor.
   * @return dIncFactor
   */
  public double getDIncFactor() {
    return this.dIncFactor;
  }

  @Override
  public void execute() throws Exception {
    this.setNumEq(this.getAssembler().getSizeOfXu());
    this.setDxp(new IVector(this.getNumEq()));
    this.setDx(new IVector(this.getNumEq()));
    this.setR(new IVector(this.getNumEq()));
    this.setP(new IVector(this.getNumEq()));
    this.setF(new IVector(this.getNumEq()));
    this.setQ(new IVector(this.getNumEq()));
    this.setX(this.getAssembler().getXu());

    this.incX = new IVector(this.getNumEq());
    this.incR = new IVector(this.getNumEq());
    this.incXinicial = new IVector(this.getNumEq());
    double lFactor;

    this.setP(this.getProportionalLoad());
    this.getR().scale(this.getLoadFactorTotal(), this.getP());
    this.getR().add(this.getConstantLoad());

    this.getDx().zero();
    incX.zero();
    incR.zero();
    incXinicial.zero();
    this.setCurrentIteration(1);
    for (int j = 0; j < this.getNumMaxIterations(); j++) {
      this.getXp();
      if (this.getCurrentIteration() == 1) {
        this.assignStepState(this.getIs().getPredictor());
        this.getXq();
      }
      if (this.getCurrentIteration() == 1) {
        this.assignStepState(this.getIs().getPredictor());
        this.getXq();
      } else {
        this.getXq();
      }
      lFactor = this.getIs().getCorrector();
      this.getX().add(this.getX(), this.getDx());
      incX.add(incX, this.getDx());
      this.getAssembler().setXu(this.getX());
      setConvergence();
      if (!this.getConvergence()) {
        this.setCurrentIteration(this.getCurrentIteration() + 1);
      } else {
        this.setLoadFactorTotal(this.getLoadFactorTotal() + lFactor);
        incXinicial = incX;
        return;
      }
    }
  }

}