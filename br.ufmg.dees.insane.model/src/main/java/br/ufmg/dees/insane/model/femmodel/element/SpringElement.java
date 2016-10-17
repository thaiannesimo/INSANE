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

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.Frame;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;
import br.ufmg.dees.insane.util.xfem.Segment;

import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;

/**
 * A class representing a frame element.
 * 
 * @author Flavio Fonseca, Roque Pitangueira, Samir Silva, Samuel Penna
 * @since September 2003, last modified October 2007
 */

public class SpringElement extends Element {

  private static final long serialVersionUID = 1L;

  /** The key for actions at extremities. */
  public static final String ACTIONS_AT_EXTREMITIES = "ACTIONS_AT_EXTREMITIES";

  /** The key for actions at extremities at previous step. */
  public static final String ACTIONS_AT_EXTREMITIES_PREVIOUS_ITERATION = "ACTIONS_AT_EXTREMITIES_PREVIOUS_ITERATION";

  /** The key for previous state variable. */
  public static final String STATE_VARIABLE_PREVIOUS_ITERATION = "STATE_VARIABLE_PREVIOUS_ITERATION";

  /** The key for previous transformation matrix. */
  public static final String TRANSFORMATION_MATRIX = "TRANSFORMATION_MATRIX";

  /**
   * Constructs a FrameElement.
   */
  public SpringElement() {
  }

  /** {@inheritDoc} */
  @Override
  public void update() {
  }

  /** {@inheritDoc} */
  @Override
  public double getElmCoefficient() {
    return 0;
  }

  /** {@inheritDoc} */
  @Override
  public void init() {
  }

  /** {@inheritDoc} */
  @Override
  public void addDegeneration(Degeneration dg) {

  }

  /** {@inheritDoc} */
  @Override
  public void initDegenerations() {
  }

  /**
   * Returns this FrameElement's PrescribedDegeneration's Material's Elasticity.
   * 
   * @return This FrameElement's PrescribedDegeneration's Material's Elasticity
   */
  public double getElasticity() {
    if (((PrescribedDegeneration) this.getDegenerations().get(0)).getMaterial()
        .getMaterialValues(Material.ELASTICITY) != null) {
      return (((PrescribedDegeneration) this.getDegenerations().get(0)).getMaterial()
          .getMaterialValues(Material.ELASTICITY));
    } else {
      return 0;
    }
  }

  /**
   * Returns this FrameElement's initial equivalent nodal forces.
   * 
   * @return This FrameElement's initial equivalent nodal forces
   */
  public double[] getInitialEquivalentNodalForces() {
    int ndf = this.getNumberOfDegreesOfFreedom();
    double[] eqForce = new double[ndf];

    ElementNode en = this.getIncidence().get(0);
    if (en.elementNodeValuesContainsKey(ElementNode.INITIAL_EQUIVALENT_NODAL_DUAL_STATE_VARIABLE)) {
      for (int i = 0; i < ndf / 2; i++) {
        eqForce[i] = en.getElementNodeValues(ElementNode.INITIAL_EQUIVALENT_NODAL_DUAL_STATE_VARIABLE)
            .getDoublePointValue(i);
      }
    }
    en = this.getIncidence().get(1);
    if (en.elementNodeValuesContainsKey(ElementNode.INITIAL_EQUIVALENT_NODAL_DUAL_STATE_VARIABLE)) {
      for (int i = 0; i < ndf / 2; i++) {
        eqForce[i + ndf / 2] = en.getElementNodeValues(ElementNode.INITIAL_EQUIVALENT_NODAL_DUAL_STATE_VARIABLE)
            .getDoublePointValue(i);
      }
    }
    return eqForce;
  }

  /**
   * Returns an array with this FrameElement's properties.
   * 
   * @return An array with this FrameElement's properties
   */
  public double[] getPropertiesArray() {
    double[] prop = new double[13];
    prop[1] = this.getElasticity();
    return prop;
  }

  /** {@inheritDoc} */
  @Override
  public IVector getCartesianPointCoords(double[] point) {
    IVector pointCoords = new IVector(3);
    ElementNode node = this.getIncidence().get(0);
    if (point[0] == 1) {
      node = this.getIncidence().get(1);
    }
    pointCoords.setElement(0, node.getX());
    pointCoords.setElement(1, node.getY());
    pointCoords.setElement(2, node.getZ());
    return pointCoords;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getCartesianNodalCoordsMatrix() {
    IMatrix cN = new IMatrix(this.getIncidence().size(), 3);
    ListIterator<ElementNode> nds = this.getIncidence().listIterator();
    int position = 0;
    while (nds.hasNext()) {
      Node node = nds.next();
      for (int i = 0; i < 3; i++) {
        cN.setElement((position), i, node.getCoords()[i]);
      }
      position++;
    }
    return (cN);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getUpdatedCartesianNodalCoordsMatrix() {
    IMatrix cN = new IMatrix(this.getIncidence().size(), 3);
    ListIterator<ElementNode> nds = this.getIncidence().listIterator();
    int position = 0;

    StringPointValues dof = this.getAnalysisModel().getDOFLabels(1).get(0);
    int indexDx = -1;
    int indexDy = -1;
    int indexDz = -1;
    for (int i = 0; i < dof.getSize(); i++) {
      if (dof.getStringPointValue(i).equals("dx")) {
        indexDx = i;
      } else if (dof.getStringPointValue(i).equals("dy")) {
        indexDy = i;
      } else if (dof.getStringPointValue(i).equals("dz")) {
        indexDz = i;
      }
    }
    while (nds.hasNext()) {
      Node node = nds.next();
      double dx = 0;
      double dy = 0;
      double dz = 0;
      if (indexDx >= 0) {
        dx = node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(indexDx);
      }
      if (indexDy >= 0) {
        dy = node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(indexDy);
      }
      if (indexDz >= 0) {
        dz = node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(indexDz);
      }
      cN.setElement((position), 0, node.getCoords()[0] + dx);
      cN.setElement((position), 1, node.getCoords()[1] + dy);
      cN.setElement((position), 2, node.getCoords()[2] + dz);
      position++;
    }
    return (cN);
  }

  /** {@inheritDoc} */
  @Override
  public IVector getUpdatedCartesianNodalCoordsVector() {
    IVector elmNodeCoords = new IVector(3 * this.getIncidence().size());
    ListIterator<ElementNode> nodes = this.getIncidence().listIterator();
    int j = 0;
    while (nodes.hasNext()) {
      ElementNode node = nodes.next();
      for (int i = 0; i < 3; i++) {
        elmNodeCoords.setElement(i + j,
            node.getCoords()[i] + node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i));
      }
      j = j + 3;
    }
    return (elmNodeCoords);
  }

  /**
   * Sets this Frame Element's actions at extremities.
   * 
   * @param f An IVector containing the actions at extremities
   */
  public void setActionsAtExtremities(IVector f) {
    this.setElementValues(SpringElement.ACTIONS_AT_EXTREMITIES, f);
  }

  /**
   * Returns this Frame Element's actions at extremities.
   * 
   * @return An IVector containing the actions at extremities
   */
  public IVector getActionsAtExtremities() {
    if (this.elementValuesContainsKey(SpringElement.ACTIONS_AT_EXTREMITIES)) {
      return ((IVector) this.getElementValues(SpringElement.ACTIONS_AT_EXTREMITIES));
    } else {
      return new IVector(this.getNumberOfDegreesOfFreedom());
    }
  }

  /**
   * Sets this Frame Element's actions at extremities at previous iteration as
   * the current actions at extremities.<br>
   * Used in non-linear analysis.
   */
  public void setActionsAtExtremitiesPreviousIteration() {
    this.setElementValues(SpringElement.ACTIONS_AT_EXTREMITIES_PREVIOUS_ITERATION, this.getActionsAtExtremities());
  }

  /**
   * Returns this Frame Element's actions at extremities at previous
   * iteration.<br>
   * Used in non-linear analysis.
   * 
   * @return An IVector containing the actions at extremities
   */
  public IVector getActionsAtExtremitiesPreviousIteration() {
    if (this.elementValuesContainsKey(SpringElement.ACTIONS_AT_EXTREMITIES_PREVIOUS_ITERATION)) {
      return ((IVector) this.getElementValues(SpringElement.ACTIONS_AT_EXTREMITIES_PREVIOUS_ITERATION));
    } else {
      return new IVector(this.getNumberOfDegreesOfFreedom());
    }
  }

  /** {@inheritDoc} */
  @Override
  public void setIterationEnd() {
    this.setActionsAtExtremitiesPreviousIteration();
    this.setCartesianNodalDisplacementsVectorPreviousIteration();
  }

  /**
   * Returns the previous cartesian nodal displacements vector of this Element.
   * 
   * @return The previous cartesian nodal displacements vector.
   */
  public IVector getCartesianNodalDisplacementsVectorPreviousIteration() {
    if (this.elementValuesContainsKey(SpringElement.STATE_VARIABLE_PREVIOUS_ITERATION)) {
      return ((IVector) this.getElementValues(SpringElement.STATE_VARIABLE_PREVIOUS_ITERATION));
    } else {
      return new IVector(this.getNumberOfDegreesOfFreedom());
    }
  }

  /**
   * Sets this Frame Element's previous cartesian nodal displacements vector.
   */
  public void setCartesianNodalDisplacementsVectorPreviousIteration() {
    this.setElementValues(SpringElement.STATE_VARIABLE_PREVIOUS_ITERATION, this.getCartesianNodalDisplacementsVector());

  }

  /**
   * Transforms a point from local to global coordinate system.
   * 
   * @param p A point in local coordinate system
   * @return The point in global coordinate system.
   */
  public IPoint3d toGlobal(IPoint3d p) {
    IVector pVector = p.toVector();
    IPoint3d initialNode = this.getIncidence().get(0).getPoint();
    IMatrix rotation = this.getAnalysisModel().getRotationMatrix(null, this.getCartesianNodalCoordsMatrix());
    rotation.transpose();
    IVector temp = new IVector(pVector.getSize());
    temp.mul(rotation, pVector);
    temp.add(initialNode.toVector());
    return (new IPoint3d(temp.getElement(0), temp.getElement(1), temp.getElement(2)));
  }

  /**
   * Transforms a point from global to local coordinate system.
   * 
   * @param p A point in global coordinate system
   * @return The point in local coordinate system.
   */
  public IPoint3d toLocal(IPoint3d p) {
    IVector pVector = p.toVector();
    IPoint3d initialNode = this.getIncidence().get(0).getPoint();
    IMatrix rotation = this.getAnalysisModel().getRotationMatrix(null, this.getCartesianNodalCoordsMatrix());
    IVector aux = initialNode.toVector();
    aux.scale(-1.0);
    pVector.add(aux);
    pVector.mul(rotation, pVector);
    return (new IPoint3d(pVector.getElement(0), pVector.getElement(1), pVector.getElement(2)));
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getNodalPointDualInternalVariables() throws Exception {
    // get the element nodal internal forces
    IVector initialForces;
    try {
      initialForces = ((Frame) this.getProblemDriver()).getLocalF(this);
    } catch (Exception e) {
      e.printStackTrace();
      return null;
    }
    int nDOF = this.getAnalysisModel().getDOFLabels().getSize();
    IMatrix forces = new IMatrix(nDOF, 2);
    for (int i = 0; i < nDOF; i++) {
      forces.setElement(i, 0, initialForces.getElement(i));
      forces.setElement(i, 1, initialForces.getElement(i + nDOF));
    }
    return forces;
  }

  @Override
  public IVector extrapolatesToNodes(ArrayList<INaturalCoords> a, ArrayList<Double> d) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public boolean isCombinable(AnalysisModel a) {
    // TODO Auto-generated method stub
    return false;
  }

  @Override
  public void setListOfSegments(List<Segment> listOfSegments) {
    // TODO Auto-generated method stub

  }
}
