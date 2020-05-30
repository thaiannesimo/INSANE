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

package br.ufmg.dees.insane.model.femmodel.element;

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.shape.Q12;
import br.ufmg.dees.insane.model.femmodel.shape.Q16;
import br.ufmg.dees.insane.model.femmodel.shape.Q4;
import br.ufmg.dees.insane.model.femmodel.shape.Q8;
import br.ufmg.dees.insane.model.femmodel.shape.Q9;
import br.ufmg.dees.insane.model.femmodel.shape.T10;
import br.ufmg.dees.insane.model.femmodel.shape.T3;
import br.ufmg.dees.insane.model.femmodel.shape.T6;
import br.ufmg.dees.insane.materialmedia.degeneration.GlobalLocalDegeneration;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * A class representing a parametric element.
 * @author Marcelo Lucas, Roque Pitangueira, Flavio Fonseca
 * @since June 2004, last modified September 2007
 */
public abstract class ParametricElement extends Element {

  private static final long serialVersionUID = 1L;

  /** The Integration Order of this Element. */
  private int[] integrationOrder;

  /**
   * Constructs a Parametric Element.
   */
  public ParametricElement() {
    integrationOrder = new int[3];
  }

  /**
   * Gets the integration order of this element.
   * @return Returns the integration order of this element.
   */
  public int[] getIntegrationOrder() {
    return this.integrationOrder;
  }

  /**
   * Sets the integration order of this element.
   * @param io The IntegrationOrder to set.
   */
  public void setIntegrationOrder(int[] io) {
    this.integrationOrder = io;
  }
  
  public void setIntegrationOrder(int i, int io) {
    this.integrationOrder[i] = io;
  }

  @Override
  public IVector getDegenerationInternalVariables(Degeneration dg) {
    return this.getPointInternalVariables(dg);
  }

  /**
   * Returns the Dual Internal Variables in a degeneration.
   * @param dg The degeneration.
   * @return The IVector containing the Dual Internal Variables in a material point
   * @throws Exception An Exception can be thrown
   */
  public IVector getDegenerationDualInternalVariables(Degeneration dg) throws Exception {
    IVector aux = this.getPointInternalVariables(dg);
    return dg.mountDualInternalVariableVector(aux);
  }

  /**
   * Returns the Cauchy Dual Internal Variables in a degeneration.
   * @param dg The degeneration.
   * @return The IVector containing the Cauchy Dual Internal Variables in a material point
   * @throws Exception An Exception can be thrown
   */
  public IVector getDegenerationCauchyDualInternalVariables(Degeneration dg) throws Exception {
    return dg.mountDualInternalVariableVector(this.getPointAlmansiInternalVariables(dg));
  }

  /**
   * Returns the Second Piola-Kirchhoff Dual Internal Variables in a degeneration.
   * @param dg The degeneration.
   * @return The IVector containing the Second Piola-Kirchhoff Dual Internal Variables in a material point
   * @throws Exception An Exception can be thrown
   */
  public IVector getDegenerationPiolaDualInternalVariables(Degeneration dg) throws Exception {
    return dg.mountDualInternalVariableVector(this.getPointGreenInternalVariables(dg));
  }

  @Override
  public IVector getMpInternalVariables(Degeneration dg, String mplabel) {
    return dg.getMpInternalVariables(mplabel, this.getDegenerationInternalVariables(dg));
  }

  @Override
  public IVector getMpDualInternalVariables(Degeneration dg, String mplabel) throws Exception {
    return dg.getMpDualInternalVariables(mplabel, this.getMpInternalVariables(dg, mplabel));
  }

  /**
   * Returns the array containing the DualInternalVariables in all degenerations.
   * @return mpDualInternalVariables The active stress in all degenerations.
   * @throws Exception An Exception can be thrown
   */
  public double[][] getDegenerationsDualInternalVariables() throws Exception {
    Degeneration degeneration;
    double[][] dgDualInternalVariables = new double[getDegenerations().size()][(this.getAnalysisModel().getNumberOfDualInternalVariables())];
    ListIterator<Degeneration> dgs = getDegenerations().listIterator();
    int i = 0;
    while (dgs.hasNext()) {
      degeneration = dgs.next();
      for (int j = 0; j < (this.getAnalysisModel().getNumberOfDualInternalVariables()); j++) {
        dgDualInternalVariables[i][j] = (this.getDegenerationDualInternalVariables(degeneration)).getElement(j);
      }
      i++;
    }
    return dgDualInternalVariables;
  }

  @Override
  public void update() {
    ListIterator<Degeneration> mps = getDegenerations().listIterator();
    while (mps.hasNext()) {
      Degeneration degeneration = mps.next();
      degeneration.update();
    }
  }

  @Override
  public IVector getCartesianPointCoords(double[] point) {
    IMatrix matrixN = this.getAnalysisModel().getGeometricOperator(this.getShape().getShapeFunction(point, this.getCartesianNodalCoordsMatrix()));
    IVector pointCoords = new IVector(matrixN.getNumRow());

    pointCoords.mul(matrixN, this.getCartesianNodalCoordsVector());
    return pointCoords;
  }

  @Override
  public void init() {
    // initializing integration order
    this.initIntegrationOrder();

    // creating correct number of degenerations
    int dgNumber = this.integrationOrder[0];
    if (this.integrationOrder[1] != 0) {
      dgNumber = dgNumber * this.integrationOrder[1];
    }
    if (this.integrationOrder[2] != 0) {
      dgNumber = dgNumber * this.integrationOrder[2];
    }
    for (int i = 1; i < dgNumber; i++) {
      this.addDegeneration(this.getDegenerations().get(0));
    }
    super.init();
  }

  /**
   * Inits the integration order of this element with the default integration order informed by the shape. If another
   * integration order was previously informed, as to reduce it, this method does nothing.
   */
  private void initIntegrationOrder() {
    if (integrationOrder == null) {
      integrationOrder = this.getShape().getDerivedIntegrationOrder();
    }
    if (integrationOrder[0] == 0) {
      int[] defaultIo = this.getShape().getDerivedIntegrationOrder();
      for (int i = 0; i < defaultIo.length; i++) {
        integrationOrder[i] = defaultIo[i];
      }
    }
  }

  @Override
  public void setIterationEnd() {
    ListIterator<Degeneration> mps = getDegenerations().listIterator();
    while (mps.hasNext()) {
      Degeneration degeneration = mps.next();
      degeneration.setIterationEnd();
    }
  }
  
  public ArrayList<ElementNode> getCornerVertices(){
	  ArrayList<ElementNode> cornerVertices = new ArrayList<ElementNode>();
	  
	  if(this.getShape().getOriginalShape().getClass().getSimpleName().equals(Q4.class.getSimpleName())){
		  cornerVertices = this.getIncidence();
		  }	  
	  else if(this.getShape().getOriginalShape().getClass().getSimpleName().equals(Q8.class.getSimpleName()) ||
	      this.getShape().getOriginalShape().getClass().getSimpleName().equals(Q9.class.getSimpleName())){
		  cornerVertices.add(this.getIncidence().get(0));
		  cornerVertices.add(this.getIncidence().get(2));
		  cornerVertices.add(this.getIncidence().get(4));
		  cornerVertices.add(this.getIncidence().get(6));
		  }  
	  else if(this.getShape().getOriginalShape().getClass().getSimpleName().equals(Q12.class.getSimpleName()) ||
	      this.getShape().getOriginalShape().getClass().getSimpleName().equals(Q16.class.getSimpleName())){
	     cornerVertices.add(this.getIncidence().get(0));
	     cornerVertices.add(this.getIncidence().get(3));
	     cornerVertices.add(this.getIncidence().get(6));
	     cornerVertices.add(this.getIncidence().get(9));
	     } 
	  else if(this.getShape().getOriginalShape().getClass().getSimpleName().equals(T3.class.getSimpleName())) {
	    cornerVertices = this.getIncidence();
	    }
	  else if(this.getShape().getOriginalShape().getClass().getSimpleName().equals(T6.class.getSimpleName())) {
	    cornerVertices.add(this.getIncidence().get(0));
	    cornerVertices.add(this.getIncidence().get(2));
	    cornerVertices.add(this.getIncidence().get(4));
	    }
	  else if(this.getShape().getOriginalShape().getClass().getSimpleName().equals(T10.class.getSimpleName())) {
	    cornerVertices.add(this.getIncidence().get(0));
	    cornerVertices.add(this.getIncidence().get(3));
	    cornerVertices.add(this.getIncidence().get(6));
	    }
	  return cornerVertices;
  }

}