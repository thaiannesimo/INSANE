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
import br.ufmg.dees.insane.analysismodel.FrameElmAnalysis;
import br.ufmg.dees.insane.analysismodel.PlaneTruss;
import br.ufmg.dees.insane.analysismodel.SpaceTruss;
import br.ufmg.dees.insane.materialMedia.degeneration.CrossSection;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.Representation;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.materialpoint.MaterialPoint;
import br.ufmg.dees.insane.model.femmodel.load.ElementLoad;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.Frame;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValueArray;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;
import br.ufmg.dees.insane.util.scalarfunction.Increment;
import br.ufmg.dees.insane.util.xfem.Segment;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.ListIterator;

/**
 * A class representing a frame element.
 * 
 * @author Flavio Fonseca, Roque Pitangueira, Samir Silva, Samuel Penna
 * @since September 2003, last modified October 2007
 */

public class FrameElement extends Element {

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
  public FrameElement() {
  }

  /** {@inheritDoc} */
  @Override
  public void update() {
  }

  /** {@inheritDoc} */
  @Override
  public double getElmCoefficient() {
    return 1;
  }

  /** {@inheritDoc} */
  @Override
  public void init() {
    this.addDegeneration(this.getDegenerations().get(0));
    super.init();
  }

  /** {@inheritDoc} */
  @Override
  public void addDegeneration(Degeneration dg) {
    if (dg instanceof PrescribedDegeneration) {
      try {
        this.getDegenerations().add((PrescribedDegeneration) (((PrescribedDegeneration) dg).clone()));
      } catch (CloneNotSupportedException e) {
        e.printStackTrace();
      }
    } else {
      Degeneration dgn = new CrossSection();
      dgn.setOriginalLabel(dg.getOriginalLabel());

      for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
        try {
          dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
        } catch (CloneNotSupportedException e) {
          e.printStackTrace();
        }
      }
      this.getDegenerations().add(dgn);
    }
  }

  /** {@inheritDoc} */
  @Override
  public void initDegenerations() {

    for (int i = 0; i < 2; i++) {
      Representation representation = new Representation();
      INaturalCoords nc = new INaturalCoords();
      if (i == 0) {
        nc.setCsi1(-1.0);
      } else if (i == 1) {
        nc.setCsi1(1.0);
      }
      representation.setNaturalcoords(nc);
      representation.setWeight(0.5);
      representation.setAnalysisModel(this.getAnalysisModel());
      representation.setCm(this.getConstitutiveModel());
      this.getDegenerations().get(i).setRepresentation(representation);
      if (i == 0) {
        this.getDegenerations().get(i).setLabel("INITIAL NODE");
      } else if (i == 1) {
        this.getDegenerations().get(i).setLabel("FINAL NODE");
      }
    }
  }

  /**
   * Returns this FrameElement's length.
   * 
   * @return This FrameElement's length
   */
  public double getLength() {
    IPoint3d point1 = ((Node) this.getIncidence().get(0)).getPoint();
    IPoint3d point2 = ((Node) this.getIncidence().get(1)).getPoint();
    double length = point1.distance(point2);
    return length;
  }

  /**
   * Returns this FrameElement's PrescribedDegeneration's Ix.
   * 
   * @return This FrameElement's PrescribedDegeneration's Ix
   */
  public double getIx() {
    return (((PrescribedDegeneration) this.getDegenerations().get(0)).getIx());
  }

  /**
   * Returns this FrameElement's PrescribedDegeneration's Iy.
   * 
   * @return This FrameElement's PrescribedDegeneration's Iy
   */
  public double getIy() {
    return (((PrescribedDegeneration) this.getDegenerations().get(0)).getIy());
  }

  /**
   * Returns this FrameElement's PrescribedDegeneration's Iz.
   * 
   * @return This FrameElement's PrescribedDegeneration's Iz
   */
  public double getIz() {
    return (((PrescribedDegeneration) this.getDegenerations().get(0)).getIz());
  }

  /**
   * Returns this FrameElement's PrescribedDegeneration's Area.
   * 
   * @return This FrameElement's PrescribedDegeneration's Area
   */
  public double getArea() {
    return (((PrescribedDegeneration) this.getDegenerations().get(0)).getArea());
  }

  /**
   * Returns this FrameElement's PrescribedDegeneration's Height.
   * 
   * @return This FrameElement's PrescribedDegeneration's Height
   */
  public double getHeight() {
    return (((PrescribedDegeneration) this.getDegenerations().get(0)).getHeight());
  }

  /**
   * Returns this FrameElement's PrescribedDegeneration's Form Factor for Y
   * direction.
   * 
   * @return This FrameElement's PrescribedDegeneration's Form Factor for Y
   *         direction
   */
  public double getFormFactorY() {
    return (((PrescribedDegeneration) this.getDegenerations().get(0)).getFormFactorY());
  }

  /**
   * Returns this FrameElement's PrescribedDegeneration's Form Factor for Z
   * direction.
   * 
   * @return This FrameElement's PrescribedDegeneration's Form Factor for Z
   *         direction
   */
  public double getFormFactorZ() {
    return (((PrescribedDegeneration) this.getDegenerations().get(0)).getFormFactorZ());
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
   * Returns this FrameElement's PrescribedDegeneration's Material's Shear
   * Modulus.
   * 
   * @return This FrameElement's PrescribedDegeneration's Material's Shear
   *         Modulus
   */
  public double getShearModulus() {
    if (((PrescribedDegeneration) this.getDegenerations().get(0)).getMaterial()
        .getMaterialValues(Material.SHEAR_MODULUS) != null) {
      return (((PrescribedDegeneration) this.getDegenerations().get(0)).getMaterial()
          .getMaterialValues(Material.SHEAR_MODULUS));
    } else {
      return 0;
    }
  }

  /**
   * Returns this FrameElement's PrescribedDegeneration's Material's Thermal
   * Coefficient.
   * 
   * @return This FrameElement's PrescribedDegeneration's Material's Thermal
   *         Coefficient
   */
  public double getThermalCoefficient() {
    if (((PrescribedDegeneration) this.getDegenerations().get(0)).getMaterial()
        .getMaterialValues(Material.THERMAL_COEFF) != null) {
      return (((PrescribedDegeneration) this.getDegenerations().get(0)).getMaterial()
          .getMaterialValues(Material.THERMAL_COEFF));
    } else {
      return 0;
    }
  }

  /**
   * Returns this FrameElement's PrescribedDegeneration's Material's density.
   * 
   * @return This FrameElement's PrescribedDegeneration's Material's density
   */
  public double getDensity() {
    if (((PrescribedDegeneration) this.getDegenerations().get(0)).getMaterial()
        .getMaterialValues(Material.DENSITY) != null) {
      return (((PrescribedDegeneration) this.getDegenerations().get(0)).getMaterial()
          .getMaterialValues(Material.DENSITY));
    } else {
      return 0;
    }
  }

  /**
   * Returns this FrameElement's PrescribedDegeneration's Material's damping
   * factor.
   * 
   * @return This FrameElement's PrescribedDegeneration's Material's damping
   *         factor
   */
  public double getDampingFactor() {
    if (((PrescribedDegeneration) this.getDegenerations().get(0)).getMaterial()
        .getMaterialValues(Material.DAMPING_FACTOR) != null) {
      return (((PrescribedDegeneration) this.getDegenerations().get(0)).getMaterial()
          .getMaterialValues(Material.DAMPING_FACTOR));
    } else {
      return 0;
    }
  }

  /**
   * Returns this FrameElement's liberations.
   * 
   * @return This FrameElement's liberations
   */
  public boolean[] getLiberations() {
    int ndf = this.getNumberOfDegreesOfFreedom();
    boolean[] lib = new boolean[ndf];

    ElementNode en = this.getIncidence().get(0);
    if (en.elementNodeValuesContainsKey(ElementNode.LIBERATIONS)) {
      for (int i = 0; i < ndf / 2; i++) {
        lib[i] = en.getElementNodeValues(ElementNode.LIBERATIONS).getBooleanPointValue(i);
      }
    }
    en = this.getIncidence().get(1);
    if (en.elementNodeValuesContainsKey(ElementNode.LIBERATIONS)) {
      for (int i = 0; i < ndf / 2; i++) {
        lib[i + ndf / 2] = en.getElementNodeValues(ElementNode.LIBERATIONS).getBooleanPointValue(i);
      }
    }
    return lib;
  }

  /**
   * Returns true if this FrameElement has liberations at its extremities<br>
   * or false if it doesn't have.
   * 
   * @return true if this FrameElement has liberations at its extremities or
   *         false if it doesn't have
   */
  public boolean hasLiberations() {
    boolean answer = false;

    ElementNode en = this.getIncidence().get(0);
    if (en.elementNodeValuesContainsKey(ElementNode.LIBERATIONS)) {
      answer = true;
    }
    en = this.getIncidence().get(1);
    if (en.elementNodeValuesContainsKey(ElementNode.LIBERATIONS)) {
      answer = true;
    }
    return answer;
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
   * Returns true if this FrameElement has initial equivalent nodal forces at
   * its extremities<br>
   * or false if it doesn't have.
   * 
   * @return true if this FrameElement has initial equivalent nodal forces at
   *         its extremities or false if it doesn't have
   */
  public boolean hasInitialEquivalentNodalForces() {
    boolean answer = false;

    ElementNode en = this.getIncidence().get(0);
    if (en.elementNodeValuesContainsKey(ElementNode.INITIAL_EQUIVALENT_NODAL_DUAL_STATE_VARIABLE)) {
      answer = true;
    }
    en = this.getIncidence().get(1);
    if (en.elementNodeValuesContainsKey(ElementNode.INITIAL_EQUIVALENT_NODAL_DUAL_STATE_VARIABLE)) {
      answer = true;
    }
    return answer;
  }

  /**
   * Returns this FrameElement's pre-displacements.
   * 
   * @return This FrameElement's pre-displacements
   */
  public IVector getElmPreDisplacements() {
    int ndf = this.getNumberOfDegreesOfFreedom();
    IVector preDisp = new IVector(ndf);

    ElementNode en = this.getIncidence().get(0);
    if (en.elementNodeValuesContainsKey(ElementNode.ELEMENT_PRE_STATE_VARIABLE)) {
      for (int i = 0; i < ndf / 2; i++) {
        preDisp.setElement(i, en.getElementNodeValues(ElementNode.ELEMENT_PRE_STATE_VARIABLE).getDoublePointValue(i));
      }
    }
    en = this.getIncidence().get(1);
    if (en.elementNodeValuesContainsKey(ElementNode.ELEMENT_PRE_STATE_VARIABLE)) {
      for (int i = 0; i < ndf / 2; i++) {
        preDisp.setElement(i + ndf / 2,
            en.getElementNodeValues(ElementNode.ELEMENT_PRE_STATE_VARIABLE).getDoublePointValue(i));
      }
    }
    return preDisp;
  }

  /**
   * Returns true if this FrameElement has initial equivalent nodal forces at
   * its extremities<br>
   * or false if it doesn't have.
   * 
   * @return true if this FrameElement has initial equivalent nodal forces at
   *         its extremities or false if it doesn't have
   */
  public boolean hasElmPreDisplacements() {
    boolean answer = false;

    ElementNode en = this.getIncidence().get(0);
    if (en.elementNodeValuesContainsKey(ElementNode.ELEMENT_PRE_STATE_VARIABLE)) {
      answer = true;
    }
    en = this.getIncidence().get(1);
    if (en.elementNodeValuesContainsKey(ElementNode.ELEMENT_PRE_STATE_VARIABLE)) {
      answer = true;
    }
    return answer;
  }

  /**
   * Returns an array with this FrameElement's properties.
   * 
   * @return An array with this FrameElement's properties
   */
  public double[] getPropertiesArray() {
    double[] prop = new double[13];
    prop[0] = this.getLength();
    prop[1] = this.getElasticity();
    prop[2] = this.getShearModulus();
    prop[3] = this.getThermalCoefficient();
    prop[4] = this.getIx();
    prop[5] = this.getIy();
    prop[6] = this.getIz();
    prop[7] = this.getArea();
    prop[8] = this.getHeight();
    prop[9] = this.getFormFactorY();
    prop[10] = this.getFormFactorZ();
    prop[11] = this.getDensity();
    prop[12] = this.getDampingFactor();
    return prop;
  }

  /** {@inheritDoc} */
  @Override
  public IVector extrapolatesToNodes(ArrayList<INaturalCoords> a, ArrayList<Double> d) {
    // TODO
    IVector values = new IVector(d.size());
    int i = 0;
    ListIterator<Double> val = d.listIterator();
    while (val.hasNext()) {
      double d1 = val.next();
      values.setElement(i, d1);
      i++;
    }
    return values;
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

  /**
   * Returns the given point in natural coordinates.
   * 
   * @param cartCoord The cartesian coordinates of the point.
   * @return natCoord The natural coordinates of the point.
   */
  @Override
  public IPoint3d getNaturalCoords(IPoint3d cartCoord) {
    IPoint3d p1 = this.getIncidence().get(0).getPoint();
    IPoint3d p2 = this.getIncidence().get(1).getPoint();

    double l = p1.distance(p2);
    double d = p1.distance(cartCoord) - l / 2;

    double ksi = (2 / l) * d;

    return (new IPoint3d(ksi, 0.0, 0.0));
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
    this.setElementValues(FrameElement.ACTIONS_AT_EXTREMITIES, f);
  }

  /**
   * Returns this Frame Element's actions at extremities.
   * 
   * @return An IVector containing the actions at extremities
   */
  public IVector getActionsAtExtremities() {
    if (this.elementValuesContainsKey(FrameElement.ACTIONS_AT_EXTREMITIES)) {
      return ((IVector) this.getElementValues(FrameElement.ACTIONS_AT_EXTREMITIES));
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
    this.setElementValues(FrameElement.ACTIONS_AT_EXTREMITIES_PREVIOUS_ITERATION, this.getActionsAtExtremities());
  }

  /**
   * Returns this Frame Element's actions at extremities at previous
   * iteration.<br>
   * Used in non-linear analysis.
   * 
   * @return An IVector containing the actions at extremities
   */
  public IVector getActionsAtExtremitiesPreviousIteration() {
    if (this.elementValuesContainsKey(FrameElement.ACTIONS_AT_EXTREMITIES_PREVIOUS_ITERATION)) {
      return ((IVector) this.getElementValues(FrameElement.ACTIONS_AT_EXTREMITIES_PREVIOUS_ITERATION));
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
    if (this.elementValuesContainsKey(FrameElement.STATE_VARIABLE_PREVIOUS_ITERATION)) {
      return ((IVector) this.getElementValues(FrameElement.STATE_VARIABLE_PREVIOUS_ITERATION));
    } else {
      return new IVector(this.getNumberOfDegreesOfFreedom());
    }
  }

  /**
   * Sets this Frame Element's previous cartesian nodal displacements vector.
   */
  public void setCartesianNodalDisplacementsVectorPreviousIteration() {
    this.setElementValues(FrameElement.STATE_VARIABLE_PREVIOUS_ITERATION, this.getCartesianNodalDisplacementsVector());

  }

  /** {@inheritDoc} */
  @Override
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof FrameElmAnalysis) {
      return true;
    }
    return false;
  }

  /**
   * Returns this FrameElement's deformed shape.
   * 
   * @param displacementDiagrams the displacement diagrams.
   * @return This FrameElement's deformed shape.
   */
  public Increment getDeformedShape(HashMap<String, ArrayList<IPoint3d>> displacementDiagrams) {
    return ((FrameElmAnalysis) this.getAnalysisModel()).getDeformedShape(displacementDiagrams);
  }

  /**
   * Returns this FrameElement's displacement Diagrams.
   * 
   * @param forceDiagrams The force diagrams
   * @return This FrameElement's displacement Diagrams.
   */
  public HashMap<String, ArrayList<IPoint3d>> getDisplacementDiagrams(
      HashMap<String, ArrayList<IPoint3d>> forceDiagrams) {
    String[] forceLabels = this.getAnalysisModel().getDualInternalVariablesLabels();
    int numberOfForces = forceLabels.length;
    StringPointValues displacementLabels = this.getAnalysisModel().getDOFLabels();
    int numberOfDisplacements = displacementLabels.getSize();

    // calculates the local displacements
    IVector globalDisp = this.getCartesianNodalDisplacementsVector();
    IMatrix t = this.getAnalysisModel().getTransformationMatrix(null, this.getCartesianNodalCoordsMatrix());
    IVector localDisp = new IVector(t.getNumRow());
    localDisp.mul(t, globalDisp);

    HashMap<String, ArrayList<IPoint3d>> dispDiagrams = new HashMap<String, ArrayList<IPoint3d>>();
    if (this.getAnalysisModel() instanceof PlaneTruss) {
      double l = this.getPropertiesArray()[0];
      dispDiagrams.put(displacementLabels.getStringPointValue(0), new ArrayList<IPoint3d>());
      dispDiagrams.get(displacementLabels.getStringPointValue(0)).add(new IPoint3d(0.0, localDisp.getElement(0), 0.0));
      dispDiagrams.get(displacementLabels.getStringPointValue(0)).add(new IPoint3d(l, localDisp.getElement(2), 0.0));

      dispDiagrams.put(displacementLabels.getStringPointValue(1), new ArrayList<IPoint3d>());
      dispDiagrams.get(displacementLabels.getStringPointValue(1)).add(new IPoint3d(0.0, localDisp.getElement(1), 0.0));
      dispDiagrams.get(displacementLabels.getStringPointValue(1)).add(new IPoint3d(l, localDisp.getElement(3), 0.0));

    } else if (this.getAnalysisModel() instanceof SpaceTruss) {
      double l = this.getPropertiesArray()[0];
      dispDiagrams.put(displacementLabels.getStringPointValue(0), new ArrayList<IPoint3d>());
      dispDiagrams.get(displacementLabels.getStringPointValue(0)).add(new IPoint3d(0.0, localDisp.getElement(0), 0.0));
      dispDiagrams.get(displacementLabels.getStringPointValue(0)).add(new IPoint3d(l, localDisp.getElement(3), 0.0));

      dispDiagrams.put(displacementLabels.getStringPointValue(1), new ArrayList<IPoint3d>());
      dispDiagrams.get(displacementLabels.getStringPointValue(1)).add(new IPoint3d(0.0, localDisp.getElement(1), 0.0));
      dispDiagrams.get(displacementLabels.getStringPointValue(1)).add(new IPoint3d(l, localDisp.getElement(4), 0.0));

      dispDiagrams.put(displacementLabels.getStringPointValue(2), new ArrayList<IPoint3d>());
      dispDiagrams.get(displacementLabels.getStringPointValue(2)).add(new IPoint3d(0.0, localDisp.getElement(2), 0.0));
      dispDiagrams.get(displacementLabels.getStringPointValue(2)).add(new IPoint3d(l, localDisp.getElement(5), 0.0));

    } else {

      // initializes displacements at section B as the initial node
      // displacements
      PointValues displacementsB = new DoublePointValues();
      for (int i = 0; i < numberOfDisplacements; i++) {
        displacementsB.addPointValue(localDisp.getElement(i));
      }

      // Initializing the output map

      for (int i = 0; i < numberOfDisplacements; i++) {
        dispDiagrams.put(displacementLabels.getStringPointValue(i), new ArrayList<IPoint3d>());
        IPoint3d pt = new IPoint3d(0.0, displacementsB.getDoublePointValue(i), 0.0);
        dispDiagrams.get(displacementLabels.getStringPointValue(i)).add(pt);
      }

      // calculates the displacements at section B, given the forces at A and
      // B and the displacements at A
      for (int i = 0; i < forceDiagrams.get(forceLabels[0]).size() - 1; i++) {
        PointValues forcesA = new DoublePointValues();
        PointValues forcesB = new DoublePointValues();
        PointValues displacementsA = displacementsB;
        for (int j = 0; j < numberOfForces; j++) {
          ArrayList<IPoint3d> force = forceDiagrams.get(forceLabels[j]);
          forcesA.addPointValue(force.get(i).getY());
          forcesA.setPoint(force.get(i));
          forcesB.addPointValue(force.get(i + 1).getY());
          forcesB.setPoint(force.get(i + 1));
        }
        double dX = forcesB.getPoint().getX() - forcesA.getPoint().getX();
        displacementsB = ((FrameElmAnalysis) this.getAnalysisModel()).getLocalSectionDisplacements(dX, forcesA, forcesB,
            localDisp, displacementsA, this.getPropertiesArray());

        // put the displacements into the map
        for (int k = 0; k < displacementsB.getSize(); k++) {
          IPoint3d pt = new IPoint3d(forcesB.getPoint().getX(), displacementsB.getDoublePointValue(k), 0.0);
          dispDiagrams.get(displacementLabels.getStringPointValue(k)).add(pt);
        }
      }
    }

    return dispDiagrams;
  }

  /**
   * Returns this FrameElement's Force Diagrams.
   * 
   * @param inc The precision of the diagram related to the bar length (in
   *          percent)
   * @return This FrameElement's Force Diagrams.
   */
  @SuppressWarnings("unchecked")
  public HashMap<String, ArrayList<IPoint3d>> getForceDiagrams(double inc) {

    // get the element nodal internal forces
    IVector initialForces;
    try {
      initialForces = ((Frame) this.getProblemDriver()).getLocalF(this);
    } catch (Exception e) {
      e.printStackTrace();
      return null;
    }

    // get all point forces of this element
    ArrayList<PointValues> pointForces = new ArrayList<PointValues>();
    if (this.elementValuesContainsKey(Element.POINT_DUAL_VARIABLE)) {
      PointLoad elmPF;
      ListIterator<PointLoad> pfs = ((ArrayList<PointLoad>) this.getElementValues().get(Element.POINT_DUAL_VARIABLE))
          .listIterator();
      while (pfs.hasNext()) {
        elmPF = pfs.next();
        PointValues force = elmPF.getLoads();
        IPoint3d pt = new IPoint3d();
        pt.setX(elmPF.getCoord().getX());
        force.setPoint(pt);
        pointForces.add(force);
      }
    }

    // get all line forces in this element
    ArrayList<PointValueArray> lineForces = new ArrayList<PointValueArray>();
    if (this.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE)) {
      @SuppressWarnings("rawtypes")
      ListIterator<ElementLoad> bfs = ((ArrayList) this.getElementValues().get(Element.LINE_DUAL_VARIABLE))
          .listIterator();
      while (bfs.hasNext()) {
        ElementLoad bf = bfs.next();
        PointValueArray load = new PointValueArray();

        PointValues pf1 = bf.getPointLoadsList().get(0).getLoads();
        pf1.setPoint(bf.getPointLoadsList().get(0).getCoord());
        load.getPointValuesArray().add(pf1);

        PointValues pf2 = bf.getPointLoadsList().get(1).getLoads();
        pf2.setPoint(bf.getPointLoadsList().get(1).getCoord());
        load.getPointValuesArray().add(pf2);

        lineForces.add(load);
      }
    }

    // Initializing the map
    HashMap<String, ArrayList<IPoint3d>> diagrams = new HashMap<String, ArrayList<IPoint3d>>();
    String[] labels = this.getAnalysisModel().getDualInternalVariablesLabels();
    for (int i = 0; i < labels.length; i++) {
      diagrams.put(labels[i], new ArrayList<IPoint3d>());
    }

    // calculates the number of sections
    double l = this.getLength();
    double dX = inc * l;
    int nPoints = (int) (l / dX) + 1;

    // calculates the forces for all sections
    double x = 0.0;
    for (int i = 0; i < nPoints; i++) {
      // calculates the forces at section x
      IVector forces = ((FrameElmAnalysis) this.getAnalysisModel()).getLocalSectionForces(x, initialForces, pointForces,
          lineForces);
      // puts the forces at section x into the map according with the
      // label
      for (int j = 0; j < forces.getSize(); j++) {
        IPoint3d pt = new IPoint3d(x, forces.getElement(j), 0.0);
        diagrams.get(labels[j]).add(pt);
      }
      x += dX;
    }

    return diagrams;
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
  public void setListOfSegments(List<Segment> listOfSegments) {
    // TODO Auto-generated method stub

  }
}
