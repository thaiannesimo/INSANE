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
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.GlobalLocalEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * A class representing a parametric element.
 * 
 * @author Marcelo Lucas, Roque Pitangueira, Flavio Fonseca
 * @since June 2004, last modified September 2007
 */
public abstract class ParametricElement extends Element {

  private static final long serialVersionUID = 1L;

  /**
   * The key talking for do values interpolation (load, restraints, ...) from
   * element shape function.
   */
  public static final String VALUES_INTERPOLATION_FROM_ELEMENT = "VALUES_INTERPOLATION_FROM_ELEMENT";

  /**
   * The key informing who is the global element from local element.
   */
  public static final String GLOBAL_ELEMENT = "GLOBAL_ELEMENT";

  /**
   * The key informing who are the local element from global element.
   */
  public static final String LOCAL_ELEMENTS = "LOCAL_ELEMENTS";

  /**
   * The key informing how boundary from global element will transfer to local
   * element. 0->don't transfer any information 1->transfer original Dirichlet
   * boundary 2->transfer original Neumann boundary 3->transfer Dirichlet global
   * answer 4->transfer Neumann global answer 5->transfer Dirichlet and Neumann
   * global answer
   */
  public static final String BOUNDARY_INFORMATION = "BOUNDARY_INFORMATION";

  /**
   * The key informing in which step the element is been analysed. step
   * 1-->global analysis step 2-->local analysis step 3-->global analysis using
   * local enrichment
   */
  public static final String STEP_GL = "STEP_GL";

  /**
   * The key informing what is the local name that the element is inside.
   * null-->global element (no information about local) something-->the name of
   * the local model (which was informed in input file)
   */
  public static final String LOCAL_NAME = "LOCAL_NAME";

  /**
   * The key informing what local elements are twins with the slave local
   * element. null-->global element (no information about local)
   * something-->twins elements
   */
  public static final String LOCAL_TWINS = "LOCAL_TWINS";

 

  /**
   * The key informing who is the global element from local element.
   */
  public static final String SUB_GLOBAL_ELEMENT = "SUB_GLOBAL_ELEMENT";

  /**
   * The key informing who are the sub-local element from local element.
   */
  public static final String SUB_LOCAL_ELEMENTS = "SUB_LOCAL_ELEMENTS";

  /**
   * The key informing in which step the element is been analysed. step
   * 2-->Sub-local analysis step 3-->local analysis using sub-local enrichment
   */
  public static final String STEP_GL_SUB = "STEP_GL_SUB";

  /**
   * The key informing what is the subLocal name that the element is inside.
   * null-->local element (no information about subLocal) something-->the name
   * of the subLocal model (which was informed in input file)
   */
  public static final String SUB_LOCAL_NAME = "SUB_LOCAL_NAME";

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
   * 
   * @return Returns the integration order of this element.
   */
  public int[] getIntegrationOrder() {
    return this.integrationOrder;
  }

  /**
   * Sets the integration order of this element.
   * 
   * @param io The IntegrationOrder to set.
   */
  public void setIntegrationOrder(int[] io) {
    this.integrationOrder = io;
  }

  @Override
  public IVector getDegenerationInternalVariables(Degeneration dg) {
    return this.getPointInternalVariables(dg);
  }

  /**
   * Returns the Dual Internal Variables in a degeneration.
   * 
   * @param dg The degeneration.
   * @return The IVector containing the Dual Internal Variables in a material
   *         point
   * @throws Exception An Exception can be thrown
   */
  public IVector getDegenerationDualInternalVariables(Degeneration dg) throws Exception {
    return dg.mountDualInternalVariableVector(this.getPointInternalVariables(dg));
  }

  /**
   * Returns the Cauchy Dual Internal Variables in a degeneration.
   * 
   * @param dg The degeneration.
   * @return The IVector containing the Cauchy Dual Internal Variables in a
   *         material point
   * @throws Exception An Exception can be thrown
   */
  public IVector getDegenerationCauchyDualInternalVariables(Degeneration dg) throws Exception {
    return dg.mountDualInternalVariableVector(this.getPointAlmansiInternalVariables(dg));
  }

  /**
   * Returns the Second Piola-Kirchhoff Dual Internal Variables in a
   * degeneration.
   * 
   * @param dg The degeneration.
   * @return The IVector containing the Second Piola-Kirchhoff Dual Internal
   *         Variables in a material point
   * @throws Exception An Exception can be thrown
   */
  public IVector getDegenerationPiolaDualInternalVariables(Degeneration dg) throws Exception {
    return dg.mountDualInternalVariableVector(this.getPointGreenInternalVariables(dg));
  }

  @Override
  public IVector getMPInternalVariables(Degeneration dg, String mplabel) {
    return dg.getMpInternalVariables(mplabel, this.getDegenerationInternalVariables(dg));
  }

  @Override
  public IVector getMPDualInternalVariables(Degeneration dg, String mplabel) throws Exception {
    return dg.getMpDualInternalVariables(mplabel, this.getMPInternalVariables(dg, mplabel));
  }

  /**
   * Returns the array containing the DualInternalVariables in all
   * degenerations.
   * 
   * @return mpDualInternalVariables The active stress in all degenerations.
   * @throws Exception An Exception can be thrown
   */
  public double[][] getDegenerationsDualInternalVariables() throws Exception {
    Degeneration degeneration;
    double[][] dgDualInternalVariables = new double[getDegenerations()
        .size()][(this.getAnalysisModel().getNumberOfDualInternalVariables())];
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
    IMatrix matrixN = this.getAnalysisModel()
        .getGeometricOperator(this.getShape().getShapeFunction(point, this.getCartesianNodalCoordsMatrix()));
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
    
    if(this.getDegenerations().size()<dgNumber) {
    for (int i = 1; i < dgNumber; i++) {
      this.addDegeneration(this.getDegenerations().get(0));
    }
    }
    super.init();
  }

  /**
   * Inits the integration order of this element with the default integration
   * order informed by the shape. If another integration order was previously
   * informed, as to reduce it, this method does nothing.
   */
  private void initIntegrationOrder() {
    if (integrationOrder == null) {
      integrationOrder = this.getShape().getDerivedIntegrationOrder();
    }
    if (integrationOrder[0] == 0) {
      int[] defaultIO = this.getShape().getDerivedIntegrationOrder();
      for (int i = 0; i < defaultIO.length; i++) {
        integrationOrder[i] = defaultIO[i];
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
  
  /**
   * Verify if the element contains some node with Global Local Enrichment.
   * 
   * @return if exist some node with Global Local enrichment returns true
   */
  public boolean isEnrichedAsGlobalLocal() {
    boolean isEnriched = false;
    for (int i = 0; i < this.getIncidence().size(); i++) {
      for (int j = 0; j < this.getIncidence().get(i).getNode().getArrayNodeValues("ENRICHMENT_TYPE").size(); j++) {
        if (this.getIncidence().get(i).getNode().getArrayNodeValues("ENRICHMENT_TYPE")
            .get(j) instanceof GlobalLocalEnrichment) {
          isEnriched = true;
        }
      }
    }
    return isEnriched;
  }

  /**
   * Verify if the element contains some node with Global Local Enrichment.
   * 
   * @return if exist some node with Global Local enrichment returns true
   */
  public ArrayList<ElementNode> getNodesWithGLEnrichment() {
    ArrayList<ElementNode> nodesEnriched = new ArrayList<ElementNode>();
    for (int i = 0; i < this.getIncidence().size(); i++) {
      for (int j = 0; j < this.getIncidence().get(i).getNode().getArrayNodeValues("ENRICHMENT_TYPE").size(); j++) {
        if (this.getIncidence().get(i).getNode().getArrayNodeValues("ENRICHMENT_TYPE")
            .get(j) instanceof GlobalLocalEnrichment) {
          nodesEnriched.add(this.getIncidence().get(i));
        }
      }
    }
    return nodesEnriched;
  }

  /**
   * Verifies if the element is in step 3 from Global Local Analysis.
   * 
   * @return true = element in step 3, false = element in step 1 or 2.
   */
  public boolean isStep3() {
    boolean answer = false;
    if ((this.elementValuesContainsKey("GLOBAL_ELEMENT"))) {
      if (((ParametricElement) this.getElementValues("GLOBAL_ELEMENT")).elementValuesContainsKey("STEP_GL")) {
        int step = ((Integer) ((ParametricElement) this.getElementValues("GLOBAL_ELEMENT")).getElementValues("STEP_GL"));
        if (step == 3) {
          answer = true;
        }
      }
    }
    return answer;
  }

  /**
   * Verifies if the element is in step 3 from Local-SubLocal Analysis.
   * 
   * @return true = element in step 3, false = element in step 2.
   */
  public boolean isStep3SubLocal() {
    boolean answer = false;
    if ((this.elementValuesContainsKey("SUB_GLOBAL_ELEMENT"))) {
      if (((ParametricElement) this.getElementValues("SUB_GLOBAL_ELEMENT")).elementValuesContainsKey("STEP_GL_SUB")) {
        int step = ((Integer) ((ParametricElement) this.getElementValues("SUB_GLOBAL_ELEMENT"))
            .getElementValues("STEP_GL_SUB"));
        if (step == 3) {
          answer = true;
        }
      }
    }
    return answer;
  }
  
}