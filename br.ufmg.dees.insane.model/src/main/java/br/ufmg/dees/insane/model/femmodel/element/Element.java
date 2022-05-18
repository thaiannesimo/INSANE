/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007 Universidade Federal de Minas Gerais Escola de
 * Engenharia Departamento de Engenharia de Estruturas
 * 
 * Author's email : insane@dees.ufmg.br Author's website :
 * http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or modify it under
 * the terms of the GNU General Public License as published by the Free Software
 * Foundation; either version 2 of the License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS
 * FOR A PARTICULAR PURPOSE. See the GNU General Public License for more
 * details.
 * 
 * You should have received a copy of the GNU General Public License along with
 * this program; if not, write to the Free Software Foundation, Inc., 59 Temple
 * Place - Suite 330, Boston, MA 02111-1307, USA.
 */

package br.ufmg.dees.insane.model.femmodel.element;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.PlaneShell;
import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.ConcreteCohesiveCrack;
import br.ufmg.dees.insane.materialmedia.materialpoint.MaterialPoint;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.femmodel.load.AreaInitialStrainEquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.AreaTemperatureVariationEquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.ElementAreaInitialStrainLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementAreaTemperatureVariationLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLineInitialStrainLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLineTemperatureVariationLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementVolumeInitialStrainLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementVolumeTemperatureVariationLoad;
import br.ufmg.dees.insane.model.femmodel.load.LineInitialStrainEquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.LineTemperatureVariationEquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.VolumeInitialStrainEquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.VolumeTemperatureVariationEquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.node.ElementLine;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.femmodel.shape.FlatShellShape;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.gfemmodel.problemdriver.GFemParametric;
import br.ufmg.dees.insane.model.gfemmodel.problemdriver.GFemPhysicallyNonLinear;
import br.ufmg.dees.insane.model.gfemmodel.problemdriver.globallocal.GfemParametricNotNestedIntegration;
import br.ufmg.dees.insane.model.gfemmodel.problemdriver.globallocal.GfemPhysicallyNonLinearNotNestedIntegration;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape;
import br.ufmg.dees.insane.model.gfemmodel.shape.NewEnrichedShape;
import br.ufmg.dees.insane.model.hpcloudmodel.cell.HpCloudHexahedralCell;
import br.ufmg.dees.insane.model.hpcloudmodel.cell.HpCloudNodalIntegrationCell;
import br.ufmg.dees.insane.model.hpcloudmodel.hpquadrilateralcell.HpBarCell;
import br.ufmg.dees.insane.model.hpcloudmodel.hpquadrilateralcell.HpQuadrilateralCell;
import br.ufmg.dees.insane.model.hpcloudmodel.shape.HpCloudEnrichedShape;
import br.ufmg.dees.insane.model.igamodel.shape.NurbsBasis2D;
import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
import br.ufmg.dees.insane.model.mfreemodel.shape.MfreeShape;
import br.ufmg.dees.insane.model.xfemmodel.xfemelement.XfemElementT6;
import br.ufmg.dees.insane.model.xiga.xigaelement.XigaElement;
import br.ufmg.dees.insane.model.xigamodel.shape.EnrichedShapeXiga;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.IntPointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;
import br.ufmg.dees.insane.util.xfem.Segment;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.TreeSet;

/**
 * A class representing an element.
 * 
 * @author Flavio Fonseca, Roque Pitangueira, Samuel Penna, Leandro Lopes
 * @since September 2003, last modified 25/06/2015
 */
public abstract class Element implements Serializable, Comparable<Element> {

  private static final long serialVersionUID = 1L;

  /** The label of this Element. */
  private String label;

  /** The label of this Element. */
  private String info;

  /** The incidence of this Element. */
  private ArrayList<ElementNode> incidence = new ArrayList<ElementNode>();

  /** The AnalysisModel of this Element. */
  private AnalysisModel analysisModel;

  /** The Global AnalysisModel of this Element. */
  private AnalysisModel globalAnalysisModel;

  /** The ConstitutiveModel of this Element. */
  private ConstitutiveModel constitutiveModel;

  /** The Shape of this Element. */
  private Shape shape;

  /** The Problem drive of this Element. */
  private ProblemDriver problemDriver;

  /** The Degeneration list of this Element. */
  private final ArrayList<Degeneration> degenerations = new ArrayList<Degeneration>();

  /** The values of this Element. */
  private HashMap<String, Object> elementValues = new HashMap<String, Object>(11);

  /**
   * The key for point dual variable (Ex.: Concentrated loads on structural
   * analysis) of this Element.
   */
  public static final String POINT_DUAL_VARIABLE = "POINT_DUAL_VARIABLE";

  /**
   * The key for line dual variable (Ex.: line loads on structural analysis) of
   * this Element.
   */
  public static final String LINE_DUAL_VARIABLE = "LINE_DUAL_VARIABLE";

  /**
   * The key for line initial internal variable (Ex.: line initial strain on
   * structural analysis) of this Element.
   */
  public static final String LINE_INITIAL_INTERNAL_VARIABLE = "LINE_INITIAL_INTERNAL_VARIABLE";

  /**
   * The key for line temperature variation.
   */
  public static final String LINE_TEMPERATURE_VARIATION = "LINE_TEMPERATURE_VARIATION";

  /**
   * The key for area dual variable (Ex.: surface loads on structural analysis)
   * of this Element.
   */
  public static final String AREA_DUAL_VARIABLE = "AREA_DUAL_VARIABLE";

  /**
   * The key for area initial internal variable (Ex.: line initial strain on
   * structural analysis) of this Element.
   */
  public static final String AREA_INITIAL_INTERNAL_VARIABLE = "AREA_INITIAL_INTERNAL_VARIABLE";

  /**
   * The key for area temperature variation.
   */
  public static final String AREA_TEMPERATURE_VARIATION = "AREA_TEMPERATURE_VARIATION";

  /**
   * The key for volume dual variable (Ex.: body loads on structural analysis)
   * of this Element.
   */
  public static final String VOLUME_DUAL_VARIABLE = "VOLUME_DUAL_VARIABLE";

  /**
   * The key for volume initial internal variable (Ex.: line initial strain on
   * structural analysis) of this Element.
   */
  public static final String VOLUME_INITIAL_INTERNAL_VARIABLE = "VOLUME_INITIAL_INTERNAL_VARIABLE";

  /**
   * The key for volume temperature variation.
   */
  public static final String VOLUME_TEMPERATURE_VARIATION = "VOLUME_TEMPERATURE_VARIATION";

  /**
   * The key for Frame Elements Temperature Variation.
   */
  public static final String TEMPERATURE_VARIATION = "TEMPERATURE_VARIATION";

  /**
   * The key for point dual variable (Ex.: Concentrated restraint on structural
   * analysis) of this Element.
   */
  public static final String POINT_DUAL_VARIABLE_RESTRAINT = "POINT_DUAL_VARIABLE_RESTRAINT";

  /**
   * The key for line dual variable (Ex.: line restraint on structural analysis)
   * of this Element.
   */
  public static final String LINE_DUAL_VARIABLE_RESTRAINT = "LINE_DUAL_VARIABLE_RESTRAINT";

  /**
   * The key for area dual variable (Ex.: surface restraint on structural
   * analysis) of this Element.
   */
  public static final String AREA_DUAL_VARIABLE_RESTRAINT = "AREA_DUAL_VARIABLE_RESTRAINT";

  /**
   * The key for volume dual variable (Ex.: body restraint on structural
   * analysis) of this Element.
   */
  public static final String VOLUME_DUAL_VARIABLE_RESTRAINT = "VOLUME_DUAL_VARIABLE_RESTRAINT";

  /**
   * The key for the shift in discontinuous elements in BEM analysis.
   */
  public static final String LAMBDA = "LAMBDA";

  /** Checker if this element is divided by a crack. */
  private boolean isSplit = false;

  private int integrationPointType = 0;

  /** Tag that indicates whether any dgn of this element had changed or not. */
  private boolean hasChangedDegeneration = false; // RandomParticleDistributionModel

  /**
   * Returns the label of this Element.
   * 
   * @return The label of this Element.
   */
  public String getLabel() {
    return (label);
  }

  /**
   * Sets the label of this Element.
   * 
   * @param a The label of this Element.
   */
  public void setLabel(String a) {
    label = a;
  }

  /**
   * Returns the AnalysisModel of this Element.
   * 
   * @return The AnalysisModel of this Element.
   */
  public AnalysisModel getAnalysisModel() {
    return (this.analysisModel);
  }

  /**
   * Sets the AnalysisModel of this Element.
   * 
   * @param a The AnalysisModel of this Element.
   */
  public void setAnalysisModel(AnalysisModel a) {
    this.analysisModel = a;
  }

  /**
   * Returns the constitutiveModel of this Element.
   * 
   * @return Returns the constitutiveModel.
   */
  public ConstitutiveModel getConstitutiveModel() {
    return constitutiveModel;
  }

  /**
   * Sets the constitutiveModel of this Element.
   * 
   * @param constitutiveModel The constitutiveModel to set.
   */
  public void setConstitutiveModel(ConstitutiveModel constitutiveModel) {
    this.constitutiveModel = constitutiveModel;
  }

  /**
   * Returns the Shape of this Element.
   * 
   * @return The Shape of this Element.
   */
  public Shape getShape() {
    return shape;
  }

  /**
   * Sets the Shape of this Element.
   * 
   * @param a The Shape of this Element.
   */
  public void setShape(Shape a) {
    shape = a;
  }

  /**
   * Gets the problem driver of this element.
   * 
   * @return Returns the problem driver of this element.
   */
  public ProblemDriver getMyProblemDriver() {
    return this.problemDriver;
  }

  /**
   * Sets the problem driver of this element.
   * 
   * @param myProblemDriver The ProblemDriver to set.
   */
  public void setMyProblemDriver(ProblemDriver myProblemDriver) {
    this.problemDriver = myProblemDriver;
  }

  /**
   * Returns the incidence of this Element.
   * 
   * @return The incidence of this Element.
   */
  public ArrayList<ElementNode> getIncidence() {
    return (incidence);
  }

  /**
   * Returns the vertices of this Element.
   * 
   * @return The vertices of this Element.
   */
  public ArrayList<ElementNode> getVertices() {
    ArrayList<ElementNode> vertices = new ArrayList<ElementNode>();
    ArrayList<ElementLine> edges = this.getShape().getLines(this.getIncidence());
    for (int i = 0; i < edges.size(); i++) {
      vertices.add(edges.get(i).getNodes().get(0));
    }
    return (vertices);
  }

  /**
   * Sets the incidence of this Element.
   * 
   * @param a The incidence of this Element.
   */
  public void setIncidence(ArrayList<ElementNode> a) {
    incidence = a;
  }

  /**
   * Returns the Node in the specified position of the incidence of this
   * Element.
   * 
   * @param a The position of the desired Node in the incidence.
   * @return The Node in the specified position of the incidence of this
   *         Element.
   */
  public ElementNode getNode(int a) {
    return (incidence.get(a));
  }

  /**
   * Returns the ElementNode which contains a Node with the specified label.
   * 
   * @param a The label of the Node of the desired ElementNode.
   * @return A ElementNode.
   */
  public ElementNode getNode(String a) {
    ElementNode node;
    ListIterator<ElementNode> nodes = incidence.listIterator();
    while (nodes.hasNext()) {
      node = nodes.next();
      if (node.getNode().getLabel().equals(a)) {
        return (node);
      }
    }
    return (null);
  }

  /**
   * Sets the node to this Element.
   * 
   * @param a A Node a in a specified position b.
   * @param b The position of the Node in the incidence.
   */
  public void setNode(ElementNode a, int b) {
    if (incidence.size() != b) {
      incidence.remove(b);
      incidence.add(b, a);
    } else {
      incidence.add(a);
    }
  }

  /**
   * Adds the specified Node to the incidence.
   * 
   * @param a The Node to be added to the incidence.
   */
  public void addNode(Node a) {
    incidence.add(new ElementNode(a));
  }

  /**
   * Returns the degeneration list of this Element.
   * 
   * @return The degeneration list of this Element.
   */
  public ArrayList<Degeneration> getDegenerations() {
    return (degenerations);
  }

  /**
   * Returns the degeneration with the specified label.
   * 
   * @param label The specified label.
   * @return The degeneration with the specified label.
   */
  public Degeneration getDegeneration(String label) {
    ListIterator<Degeneration> degenerations = this.getDegenerations().listIterator();
    while (degenerations.hasNext()) {
      Degeneration dg = degenerations.next();
      if (dg.getLabel().equals(label)) {
        return dg;
      }
    }
    return null;
  }

  /**
   * Add a degeneration to this Element(cloned from model).
   * 
   * @param dg The Degeneration to clone.
   */
  public abstract void addDegeneration(Degeneration dg);

  /** Init Degenerations of this Element. */
  public abstract void initDegenerations();

  /**
   * The method return a IVector with the extrapolated values.
   * 
   * @param a The natural coords of a set of points.
   * @param d The values of a set of points.
   * @return values The extrapolated values to the element nodes.
   */
  public abstract IVector extrapolatesToNodes(ArrayList<INaturalCoords> a, ArrayList<Double> d);

  /**
   * Updates all variables of this element based on the nodal variables state.
   */
  public abstract void update();

  /**
   * Inits this element.
   */
  public void init() {
    this.initDegenerations();
    ListIterator<Degeneration> dgs = this.degenerations.listIterator();
    while (dgs.hasNext()) {
      Degeneration dgn = dgs.next();
      dgn.init();
    }
    this.setDofLabels();
    this.setElementGlobalIndexes();
    this.setProblemDriver();
  }

  /**
   * Assigns initial state.
   */
  public void assignInitialState() {
    this.initDegenerations();
    ListIterator<Degeneration> dgs = this.degenerations.listIterator();
    while (dgs.hasNext()) {
      Degeneration dgn = dgs.next();
      dgn.init();
    }
  }

  /**
   * Returns the matrix A of this Element in the global coords.
   * 
   * @return The matrix A of this Element in the global coords.
   */
  public IMatrix getA() {
    return this.problemDriver.getA(this);
  }

  /**
   * Returns the matrix B of this Element in the global coords.
   * 
   * @return The matrix B of this Element in the global coords.
   */
  public IMatrix getB() {
    return this.problemDriver.getB(this);
  }

  /**
   * Returns the matrix C of this Element in the global coords.
   * 
   * @return The matrix C of this Element in the global coords.
   * @throws Exception An Exception can be thrown
   */
  public IMatrix getC() throws Exception {
    return this.problemDriver.getC(this);
  }

  /**
   * Returns the vector E of this Element in the global coords.
   * 
   * @return The vector E of this Element in the global coords.
   */
  public IVector getE() {
    return this.problemDriver.getE(this);
  }

  /**
   * Returns the vector F of this Element in the global coords.
   * 
   * @return The vector F of this Element in the global coords.
   * @throws Exception An Exception can be thrown
   */
  public IVector getF() throws Exception {
    return this.problemDriver.getF(this);
  }

  /**
   * Returns the incremental form of matrix A of this Element in the global
   * coords.
   * 
   * @return The incremental form of matrix A of this Element in the global
   *         coords.
   */
  public IMatrix getIncrementalA() {
    return this.problemDriver.getIncrementalA(this);
  }

  /**
   * Returns the incremental form of matrix B of this Element in the global
   * coords.
   * 
   * @return The incremental form of matrix B of this Element in the global
   *         coords.
   */
  public IMatrix getIncrementalB() {
    return this.problemDriver.getIncrementalB(this);
  }

  /**
   * Returns the incremental form of matrix C of this Element in the global
   * coords.
   * 
   * @return The incremental form of matrix C of this Element in the global
   *         coords.
   * @throws Exception An Exception can be thrown
   */
  public IMatrix getIncrementalC() throws Exception {
    return this.problemDriver.getIncrementalC(this);
  }

  /**
   * Returns the total form of matrix A of this Element in the global coords.
   * 
   * @return The total form of matrix A of this Element in the global coords.
   */
  public IMatrix getTotalA() {
    return this.problemDriver.getTotalA(this);
  }

  /**
   * Returns the total form of matrix B of this Element in the global coords.
   * 
   * @return The total form of matrix B of this Element in the global coords.
   */
  public IMatrix getTotalB() {
    return this.problemDriver.getTotalB(this);
  }

  /**
   * Returns the total form of matrix C of this Element in the global coords.
   * 
   * @return The total form of matrix C of this Element in the global coords.
   * @throws Exception An Exception can be thrown
   */
  public IMatrix getTotalC() throws Exception {
    return this.problemDriver.getTotalC(this);
  }

  /**
   * Returns the matrix Cpm (C of the Penalty Method) of this Element in the
   * global coords.
   * 
   * @return The matrix Cpm (C of the Penalty Method) of this Element in the
   *         global coords.
   * @throws Exception An Exception can be thrown
   */
  public IMatrix getCpm() throws Exception {
    return this.problemDriver.getCpm(this);
  }

  /**
   * Returns the matrix Cnm (C of the Nitsche Method) of this Element in the
   * global coords.
   * 
   * @return The matrix Cnm (C of the Nitsche Method) of this Element in the
   *         global coords.
   * @throws Exception An Exception can be thrown
   */
  public IMatrix getCnm() throws Exception {
    return this.problemDriver.getCnm(this);
  }

  /**
   * Returns the incremental form of matrix Cnm (C of the Nitsche Method) of
   * this Element in the global coords.
   * 
   * @return The incremental form of matrix Cnm (C of the Nitsche Method) of
   *         this Element in the global coords.
   * @throws Exception An Exception can be thrown
   */
  public IMatrix getIncrementalCnm() throws Exception {
    return this.problemDriver.getIncrementalCnm(this);
  }

  /**
   * Returns the total form of matrix Cnm (C of the Nitsche Method) of this
   * Element in the global coords.
   * 
   * @return The total form of matrix Cnm (C of the Nitsche Method) of this
   *         Element in the global coords.
   * @throws Exception An Exception can be thrown
   */
  public IMatrix getTotalCnm() throws Exception {
    return this.problemDriver.getTotalCnm(this);
  }

  /**
   * Returns the matrix Cpn (C of the Nitsche Method) of this Element in the
   * global coords.
   * 
   * @return The matrix Cpn (C of the Nitsche Method) of this Element in the
   *         global coords.
   * @throws Exception An Exception can be thrown
   */
  public IMatrix getCpn() throws Exception {
    return this.problemDriver.getCpn(this);
  }

  /**
   * Returns the matrix Glm (G of the Lagrange Multipliers Method) of this
   * Element in the global coords.
   * 
   * @return The matrix Glm (G of the Lagrange Multipliers Method) of this
   *         Element in the global coords.
   * @throws Exception An Exception can be thrown
   */
  public IMatrix getGlm() throws Exception {
    return this.problemDriver.getGlm(this);
  }

  /**
   * Return the number of degrees of freedom of this Element.
   * 
   * @return The number of degrees of freedom.
   */
  public int getNumberOfDegreesOfFreedom() {
    // ListIterator<ElementNode> nds = this.getIncidence().listIterator();
    // int ndf = 0;
    // while (nds.hasNext()) {
    // Node node = (Node) nds.next();
    // ndf += node.getNumberOfDegreesOfFreedom();
    // }
    // return ndf;
    return this.getAnalysisModel().getNumberOfDof(this.getIncidence().size());
  }

  /**
   * Return the number of enriched degrees of freedom of this Element.
   * 
   * @return The number of enriched degrees of freedom.
   */
  public int getNumberOfEnrichedDof() {
    ListIterator<ElementNode> nds = this.getIncidence().listIterator();
    int ndf = 0;
    while (nds.hasNext()) {
      Node node = nds.next();
      ndf += node.getNumberOfDegreesOfFreedom();
    }
    return ndf - this.getNumberOfDegreesOfFreedom();
  }

  /**
   * Returns the cartesian nodal coordinates matrix of this Element.
   * 
   * @return The cartesian nodal coordinates matrix.
   */
  public IMatrix getCartesianNodalCoordsMatrix() {
    IMatrix cN = new IMatrix(this.getIncidence().size(), this.getAnalysisModel().getDominion());
    ListIterator<ElementNode> nds = this.getIncidence().listIterator();
    int position = 0;
    while (nds.hasNext()) {
      Node node = nds.next();
      for (int i = 0; i < this.getAnalysisModel().getDominion(); i++) {
        cN.setElement((position), i, node.getCoords()[i]);
      }
      position++;
    }
    return (cN);
  }

  /**
   * Returns the cartesian nodal coordinates matrix of this Element.
   * 
   * @return The cartesian nodal coordinates matrix.
   */
  public IMatrix getLocalCartesianNodalCoordsMatrix() {
    return this.getAnalysisModel().getLocalCartesianNodalCoordsMatrix(this.getGlobalCartesianNodalCoordsMatrix());
  }

  /**
   * Returns the cartesian nodal coordinates matrix of this Element.
   * 
   * @return The cartesian nodal coordinates matrix.
   */
  public IMatrix getGlobalCartesianNodalCoordsMatrix() {
    IMatrix cN = new IMatrix(this.getIncidence().size(), this.getAnalysisModel().getGeometricDominion());
    ListIterator<ElementNode> nds = this.getIncidence().listIterator();
    int position = 0;
    while (nds.hasNext()) {
      Node node = nds.next();
      for (int i = 0; i < this.getAnalysisModel().getGeometricDominion(); i++) {
        cN.setElement((position), i, node.getCoords()[i]);
      }
      position++;
    }
    return (cN);
  }

  /**
   * Returns the cartesian nodal coordinates vector of this Element.
   * 
   * @return The cartesian nodal coordinates vector.
   */
  public IVector getCartesianNodalCoordsVector() {
    // IVector elmNodeCoords = new
    // IVector(this.getAnalysisModel().getDominion() *
    // this.getIncidence().size());
    IVector elmNodeCoords = new IVector(3 * this.getIncidence().size());
    ListIterator<ElementNode> nodes = incidence.listIterator();
    int j = 0;
    while (nodes.hasNext()) {
      ElementNode node = nodes.next();
      // for (int i = 0; i < this.getAnalysisModel().getDominion(); i++) {
      for (int i = 0; i < 3; i++) {
        elmNodeCoords.setElement(i + j, node.getCoords()[i]);
      }
      // j = j + this.getAnalysisModel().getDominion();
      j = j + 3;
    }
    return (elmNodeCoords);
  }

  /**
   * Returns the updated cartesian nodal coordinates matrix of this Element.
   * 
   * @return The updated cartesian nodal coordinates matrix.
   */
  public IMatrix getUpdatedCartesianNodalCoordsMatrix() {
    IMatrix cN = new IMatrix(this.getIncidence().size(), this.getAnalysisModel().getDominion());
    ListIterator<ElementNode> nds = this.getIncidence().listIterator();
    int position = 0;
    while (nds.hasNext()) {
      Node node = nds.next();
      for (int i = 0; i < this.getAnalysisModel().getDominion(); i++) {
        cN.setElement((position), i, node.getCoords()[i] + node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i));
      }
      position++;
    }
    return (cN);
  }

  /**
   * Returns the cartesian nodal coordinates vector of this Element.
   * 
   * @return The cartesian nodal coordinates vector.
   */
  public IVector getUpdatedCartesianNodalCoordsVector() {
    // IVector elmNodeCoords = new
    // IVector(this.getAnalysisModel().getDominion() *
    // this.getIncidence().size());
    IVector elmNodeCoords = new IVector(3 * this.getIncidence().size());
    ListIterator<ElementNode> nodes = incidence.listIterator();
    int j = 0;
    while (nodes.hasNext()) {
      ElementNode node = nodes.next();
      // for (int i = 0; i < this.getAnalysisModel().getDominion(); i++) {
      for (int i = 0; i < 3; i++) {
        elmNodeCoords.setElement(i + j, node.getCoords()[i] + node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i));
      }
      // j = j + this.getAnalysisModel().getDominion();
      j = j + 3;
    }
    return (elmNodeCoords);
  }

  /**
   * Returns the cartesian nodal displacements matrix of this Element.
   * 
   * @return The cartesian nodal displacements matrix.
   */
  public IMatrix getCartesianNodalDisplacementsMatrix() {
    IMatrix cN = new IMatrix(this.getIncidence().size(), this.getAnalysisModel().getDofLabels().getSize());
    ListIterator<ElementNode> nds = this.getIncidence().listIterator();
    int position = 0;
    while (nds.hasNext()) {
      Node node = nds.next();
      for (int i = 0; i < cN.getNumCol(); i++) {
        cN.setElement((position), i, node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i));
      }
      position++;
    }
    return (cN);
  }

  /**
   * Returns the cartesian nodal displacements vector of this Element.
   * 
   * @return The cartesian nodal displacements vector.
   */
  public IVector getCartesianNodalDisplacementsVector() {
    IVector elmNodeDisp = new IVector(this.getNumberOfDegreesOfFreedom());
    int ndfPerNode = this.getAnalysisModel().getDofLabels().getSize();
    ListIterator<ElementNode> nodes = incidence.listIterator();
    int j = 0;
    while (nodes.hasNext()) {
      ElementNode node = nodes.next();
      for (int i = 0; i < ndfPerNode; i++) {
        elmNodeDisp.setElement(i + j, node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i));
      }
      j = j + ndfPerNode;
    }
    return (elmNodeDisp);
  }

  /**
   * Return the element integration coefficient. For frame elements returns the
   * area of transversal section.
   * 
   * @return thickness * (1 or 1/2) for plane elements and (1 or 1/6) for solid
   *         elements.<br>
   */
  public abstract double getElmCoefficient();

  /**
   * Sets DOF labels.
   */
  public void setDofLabels() {
    ArrayList<StringPointValues> nodalDoflabels = this.getAnalysisModel().getDofLabels(incidence.size());
    ListIterator<ElementNode> nodes = incidence.listIterator();
    int i = 0;
    StringPointValues oldDofs = new StringPointValues();
    StringPointValues newDofs = new StringPointValues();
    while (nodes.hasNext()) {
      ElementNode node = nodes.next();
      newDofs = nodalDoflabels.get(i);
      node.setDofLables(newDofs);
      if (node.getNodeValues(Node.DOF_LABELS) == null) {
        this.getNode(i).init(newDofs);
      } else {
        oldDofs = (StringPointValues) node.getNodeValues(Node.DOF_LABELS);
        if (newDofs.getSize() > oldDofs.getSize()) {
          this.getNode(i).init(newDofs);
        }
      }
      i++;
    }
  }

  /**
   * Return the IVector containing the cartesian coordinates of a point.
   * 
   * @param point The natural coordinates of the point.
   * @return The IVector containing the cartesian coordinates of a point.
   */
  public IVector getCartesianPointCoords(double[] point) {
    return null;
  }

  /**
   * Return the Internal Variables in a provided point.
   * 
   * @param dg The Degeneration located in the point.
   * @return The IVector containing the Internal Variables in a provided point
   */
  public IVector getPointInternalVariables(Degeneration dg) {
    double[] a = dg.getRepresentation().getNaturalcoords().toDouble();
    IMatrix b = this.getCartesianNodalCoordsMatrix();
    IVector displ = new IVector(this.getStateVariables());
    IMatrix t = analysisModel.getTransformationMatrix(shape.getDerivedShapeFunction(a, b), b);
    IMatrix matrixB;
    if (analysisModel instanceof PlaneShell) {
      Shape ms = ((FlatShellShape) this.getShape()).getMembraneShapeFunction();
      Shape bs = ((FlatShellShape) this.getShape()).getBendingShapeFunction();
      matrixB = ((PlaneShell) analysisModel).getInternalVariablesOperator(ms.getDerivedShapeFunction(a, b), ms.getSecondDerivedShapeFunction(a, b), ms.getShapeFunction(a, b),
          bs.getDerivedShapeFunction(a, b), bs.getSecondDerivedShapeFunction(a, b), bs.getShapeFunction(a, b), b);
    } else {
      matrixB = analysisModel.getInternalVariablesOperator(shape.getDerivedShapeFunction(a, b), shape.getSecondDerivedShapeFunction(a, b), shape.getShapeFunction(a, b), b);
    }
    matrixB = dg.internalVariableOperatorModifier(matrixB);
    IVector res = (matrixB.mul(t.mul(displ)));
    return res;
  }

  /**
   * Return the Internal Variables in a provided point.
   * 
   * @param a The array containing the tree natural coordinates of the point.
   * @return iv The IVector containing the internal variables in a provided
   *         point
   */
  public IVector getPointInternalVariables(double[] a) {
    IMatrix c = this.getCartesianNodalCoordsMatrix();
    IVector displ = new IVector(this.getStateVariables());
    IMatrix t = analysisModel.getTransformationMatrix(shape.getDerivedShapeFunction(a, c), c);
    IMatrix matrixB;
    if (analysisModel instanceof PlaneShell) {
      Shape ms = ((FlatShellShape) this.getShape()).getMembraneShapeFunction();
      Shape bs = ((FlatShellShape) this.getShape()).getBendingShapeFunction();
      IMatrix cl = ((PlaneShell) analysisModel).getLocalCoords(analysisModel.getRotationMatrix(null, c), c);
      matrixB = ((PlaneShell) analysisModel).getInternalVariablesOperator(ms.getDerivedShapeFunction(a, cl), ms.getSecondDerivedShapeFunction(a, cl), ms.getShapeFunction(a, cl),
          bs.getDerivedShapeFunction(a, cl), bs.getSecondDerivedShapeFunction(a, cl), bs.getShapeFunction(a, cl), c);
    } else {
      matrixB = analysisModel.getInternalVariablesOperator(shape.getDerivedShapeFunction(a, c), shape.getSecondDerivedShapeFunction(a, c), shape.getShapeFunction(a, c), c);
    }
    matrixB = this.degenerations.get(0).internalVariableOperatorModifier(matrixB);
    IVector res = (matrixB.mul(t.mul(displ)));
    return res;
  }

  /**
   * Return the Almansi Internal Variables in a provided point.
   * 
   * @param dg The Degeneration located in the point.
   * @return The IVector containing the Almansi Internal Variables in a provided
   *         point
   */
  public IVector getPointAlmansiInternalVariables(Degeneration dg) {
    double[] a = dg.getRepresentation().getNaturalcoords().toDouble();
    IMatrix u = this.getCartesianNodalDisplacementsMatrix();
    IMatrix d = shape.getDerivedShapeFunction(a, this.getUpdatedCartesianNodalCoordsMatrix());
    IMatrix d2 = shape.getSecondDerivedShapeFunction(a, this.getUpdatedCartesianNodalCoordsMatrix());
    IVector n = shape.getShapeFunction(a, this.getUpdatedCartesianNodalCoordsMatrix());
    IMatrix c = this.getCartesianNodalCoordsMatrix();
    return analysisModel.getAlmansiInternalVariables(d, d2, n, c, u);
  }

  /**
   * Return the Green Internal Variables in a provided point.
   * 
   * @param dg The Degeneration located in the point.
   * @return The IVector containing the Gree Internal Variables in a provided
   *         point
   */
  public IVector getPointGreenInternalVariables(Degeneration dg) {
    double[] a = dg.getRepresentation().getNaturalcoords().toDouble();
    IMatrix u = this.getCartesianNodalDisplacementsMatrix();
    IMatrix d = shape.getDerivedShapeFunction(a, this.getCartesianNodalCoordsMatrix());
    IMatrix d2 = shape.getSecondDerivedShapeFunction(a, this.getCartesianNodalCoordsMatrix());
    IVector n = shape.getShapeFunction(a, this.getCartesianNodalCoordsMatrix());
    IMatrix c = this.getCartesianNodalCoordsMatrix();
    return analysisModel.getGreenInternalVariables(d, d2, n, c, u);
  }

  /**
   * Return the nodal state variable of this Element.
   * 
   * @return state variables array
   */
  public double[] getStateVariables() {
    double[] elmNodeStateVariables = new double[(this.getNumberOfDegreesOfFreedom())];
    ListIterator<ElementNode> nodes = incidence.listIterator();
    int j = 0;
    while (nodes.hasNext()) {
      int k = 0;
      ElementNode node = nodes.next();
      // PointValues pv = node.getNodeValues(Node.DOF_LABELS);
      StringPointValues dofLabels = node.getDofLables();
      int nDof = dofLabels.getSize();
      for (int i = 0; i < nDof; i++) {
        if (nDof == this.globalAnalysisModel.getNumberOfDof(1)) {
          elmNodeStateVariables[k + j] = node.getNode().getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(node.getGlobalDofIndexes().getIntPointValue(i));
        } else {
          elmNodeStateVariables[k + j] = node.getNode().getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i);
        }
        k++;
      }
      j = (j + nDof);
    }
    return (elmNodeStateVariables);
  }

  /**
   * Return the Stresses in a provided point.
   * 
   * @param a The array containing the tree natural coordinates of point.
   * @return sigma The IVector containing the dual internal variables in a
   *         provided point
   * @throws Exception An Exception can be thrown
   */
  @SuppressWarnings("unchecked")
  public IVector getPointDualInternalVariables(double[] a) throws Exception {
    IVector pointInternalVariables = this.getPointInternalVariables(a);
    // Verify if there are initial strains to be subtracted:
    if (this.elementValuesContainsKey(LINE_INITIAL_INTERNAL_VARIABLE)) {
      // prescribed initial strain fields
      ArrayList<ElementLineInitialStrainLoad> initialInternalVariables = (ArrayList<ElementLineInitialStrainLoad>) this.getElementValues().get(Element.LINE_INITIAL_INTERNAL_VARIABLE);
      Iterator<ElementLineInitialStrainLoad> it = initialInternalVariables.iterator();
      while (it.hasNext()) {
        ElementLoad el = it.next();
        LineInitialStrainEquivalentNodalValue equivalenteNodalValues = new LineInitialStrainEquivalentNodalValue(this, el);
        IVector initialStrainInternalVar = equivalenteNodalValues.getInitialStrainAtElementNaturalCoordinate(a);
        pointInternalVariables.sub(initialStrainInternalVar);
      }
    }
    if (this.elementValuesContainsKey(AREA_INITIAL_INTERNAL_VARIABLE)) {
      // prescribed initial strain fields
      ArrayList<ElementAreaInitialStrainLoad> initialInternalVariables = (ArrayList<ElementAreaInitialStrainLoad>) this.getElementValues().get(Element.AREA_INITIAL_INTERNAL_VARIABLE);
      Iterator<ElementAreaInitialStrainLoad> it = initialInternalVariables.iterator();
      while (it.hasNext()) {
        ElementLoad el = it.next();
        AreaInitialStrainEquivalentNodalValue equivalenteNodalValues = new AreaInitialStrainEquivalentNodalValue(this, el);
        IVector initialStrainInternalVar = equivalenteNodalValues.getInitialStrainAtElementNaturalCoordinate(a);
        pointInternalVariables.sub(initialStrainInternalVar);
      }
    }
    if (this.elementValuesContainsKey(VOLUME_INITIAL_INTERNAL_VARIABLE)) {
      // prescribed initial strain fields
      ArrayList<ElementVolumeInitialStrainLoad> initialInternalVariables = (ArrayList<ElementVolumeInitialStrainLoad>) this.getElementValues().get(Element.VOLUME_INITIAL_INTERNAL_VARIABLE);
      Iterator<ElementVolumeInitialStrainLoad> it = initialInternalVariables.iterator();
      while (it.hasNext()) {
        ElementLoad el = it.next();
        VolumeInitialStrainEquivalentNodalValue equivalenteNodalValues = new VolumeInitialStrainEquivalentNodalValue(this, el);
        IVector initialStrainInternalVar = equivalenteNodalValues.getInitialStrainAtElementNaturalCoordinate(a);
        pointInternalVariables.sub(initialStrainInternalVar);
      }
    }
    if (this.elementValuesContainsKey(LINE_TEMPERATURE_VARIATION)) {
      // strain fields due to temperature variation
      ArrayList<ElementLineTemperatureVariationLoad> temperatureVariation = (ArrayList<ElementLineTemperatureVariationLoad>) this.getElementValues().get(Element.LINE_TEMPERATURE_VARIATION);
      Iterator<ElementLineTemperatureVariationLoad> iterator = temperatureVariation.iterator();
      while (iterator.hasNext()) {
        ElementLoad el = iterator.next();
        LineTemperatureVariationEquivalentNodalValue equivalenteNodalValues = new LineTemperatureVariationEquivalentNodalValue(this, el);
        IVector initialStrainTempVar = equivalenteNodalValues.getInitialStrainAtElementNaturalCoordinate(a);
        pointInternalVariables.sub(initialStrainTempVar);
      }
    }
    if (this.elementValuesContainsKey(AREA_TEMPERATURE_VARIATION)) {
      // strain fields due to temperature variation
      ArrayList<ElementAreaTemperatureVariationLoad> temperatureVariation = (ArrayList<ElementAreaTemperatureVariationLoad>) this.getElementValues().get(Element.AREA_TEMPERATURE_VARIATION);
      Iterator<ElementAreaTemperatureVariationLoad> iterator = temperatureVariation.iterator();
      while (iterator.hasNext()) {
        ElementLoad el = iterator.next();
        AreaTemperatureVariationEquivalentNodalValue equivalenteNodalValues = new AreaTemperatureVariationEquivalentNodalValue(this, el);
        IVector initialStrainTempVar = equivalenteNodalValues.getInitialStrainAtElementNaturalCoordinate(a);
        pointInternalVariables.sub(initialStrainTempVar);
      }
    }
    if (this.elementValuesContainsKey(VOLUME_TEMPERATURE_VARIATION)) {
      // strain fields due to temperature variation
      ArrayList<ElementVolumeTemperatureVariationLoad> temperatureVariation = (ArrayList<ElementVolumeTemperatureVariationLoad>) this.getElementValues().get(Element.VOLUME_TEMPERATURE_VARIATION);
      Iterator<ElementVolumeTemperatureVariationLoad> iterator = temperatureVariation.iterator();
      while (iterator.hasNext()) {
        ElementLoad el = iterator.next();
        VolumeTemperatureVariationEquivalentNodalValue equivalenteNodalValues = new VolumeTemperatureVariationEquivalentNodalValue(this, el);
        IVector initialStrainTempVar = equivalenteNodalValues.getInitialStrainAtElementNaturalCoordinate(a);
        pointInternalVariables.sub(initialStrainTempVar);
      }
    }
    return degenerations.get(0).mountDualInternalVariableVector(pointInternalVariables);
  }

  /**
   * Return the IMatrix containing the Internal Variables in all element nodes.
   * This method places all Internal Variables at each node in one column of
   * output matrix.
   * 
   * @return nodalInternalVar The Internal Variables in all element nodes.
   */
  public IMatrix getNodalPointInternalVariables() {
    IMatrix natCoords = shape.getNaturalNodalCoords();
    IMatrix nodalInternalVar = new IMatrix(analysisModel.getNumberOfInternalVariables(), natCoords.getNumCol());
    double[] aNodeNatCoord = new double[natCoords.getNumRow()];
    // to nodal points
    for (int i = 0; i < natCoords.getNumCol(); i++) {
      // to natural coords. (xi, eta, zeta)
      for (int j = 0; j < natCoords.getNumRow(); j++) {
        aNodeNatCoord[j] = natCoords.getElement(j, i);
      }
      nodalInternalVar.setColumn(i, this.getPointInternalVariables(aNodeNatCoord));
    }
    return nodalInternalVar;
  }

  /**
   * Return the IMatrix containing the Internal Variables in all element nodes.
   * This method places all Internal Variables at each node in one column of
   * output matrix.
   * 
   * @return nodalInternalVar The Internal Variables in all element nodes.
   * @throws Exception An Exception can be thrown
   */
  public IMatrix getNodalPointDualInternalVariables() throws Exception {
    IMatrix natCoords = shape.getNaturalNodalCoords();
    IMatrix nodalDualInternalVar = new IMatrix(analysisModel.getNumberOfDualInternalVariables(), natCoords.getNumCol());
    double[] aNodeNatCoord = new double[natCoords.getNumRow()];
    // this for is to look for all nodal points
    for (int i = 0; i < natCoords.getNumCol(); i++) {
      // this for is to look for the coordinates xi, eta, zeta.
      for (int j = 0; j < natCoords.getNumRow(); j++) {
        aNodeNatCoord[j] = natCoords.getElement(j, i);
      }
      nodalDualInternalVar.setColumn(i, this.getPointDualInternalVariables(aNodeNatCoord));
    }
    return nodalDualInternalVar;
  }

  /**
   * Return the IMatrix containing the Extrapolated Internal Variables in all
   * element nodes. This method places all Extrapolated Internal Variables at
   * each node in one column of output matrix.
   * 
   * @param key The key of the internal values of the element (ex: strains ->
   *          Key = IVAR, stresses -> Key = DIVAR).
   * @param nRow number of values
   * @param nCols number of integration points
   * @param isNormalized indicates if the extrapolated values are normalized
   * @param supValue superior value of normalization
   * @param infValue inferior value of normalization
   * @return nodalInternalVar The Extrapolated Internal Variables in all element
   *         nodes.
   */
  public IMatrix getExtrapolatedValues(String key, int nRow, int nCols, boolean isNormalized, double supValue, double infValue) {
    ArrayList<INaturalCoords> coords = new ArrayList<INaturalCoords>();
    IMatrix allValues = new IMatrix(nRow, nCols);
    for (int i = 0; i < nCols; i++) {
      Degeneration dg = (this.getDegenerations().get(i));
      coords.add(dg.getRepresentation().getNaturalcoords());
      IVector iv = (IVector) dg.getRepresentation().getConstitutiveVariables().get(key);
      for (int j = 0; j < iv.getSize(); j++) {
        allValues.setElement(j, i, iv.getElement(j));
      }
    }

    IMatrix values = new IMatrix(nRow, this.incidence.size());
    for (int i = 0; i < allValues.getNumRow(); i++) {
      ArrayList<Double> a = allValues.getRow(i);
      IVector extrapolated = extrapolatesToNodes(coords, a);
      if (isNormalized) {
        double[] normalizing = new double[extrapolated.getSize()];
        for (int cont = 0; cont < extrapolated.getSize(); cont++) {
          double value = extrapolated.getElement(cont);
          if (value > supValue) {
            value = supValue;
          }
          if (value < infValue) {
            value = infValue;
          }
          normalizing[cont] = value;
        }
        extrapolated = new IVector(normalizing);
      }
      values.setRow(i, extrapolated);
    }

    return values;
  }

  /**
   * Return the Internal Variables in a provided degeneration.
   * 
   * @param dg The degeneration.
   * @return The IVector containing the InternalVariables in a provided
   *         degeneration
   */
  public IVector getDegenerationInternalVariables(Degeneration dg) {
    return this.getPointInternalVariables(dg);
  }

  /**
   * Return the Internal Variables in a provided material point of a
   * degeneration.
   * 
   * @param dg dg
   * @param mplabel label
   * @param mp mp
   * @return vector
   */
  public IVector getMpInternalVariables(Degeneration dg, String mplabel, MaterialPoint mp) {
    return dg.getMpInternalVariables(mplabel, this.getDegenerationInternalVariables(dg), mp);
  }

  /**
   * Return the Internal Variables in a provided material point of a
   * degeneration.
   * 
   * @param dg The degeneration.
   * @param mplabel The material point label.
   * @return The IVector containing the InternalVariables in a provided material
   *         point of a degeneration.
   */
  public IVector getMpInternalVariables(Degeneration dg, String mplabel) {
    return dg.getMpInternalVariables(mplabel, this.getDegenerationInternalVariables(dg));
  }

  /**
   * Return the Dual Internal Variables in a provided material point of a
   * degeneration.
   * 
   * @param dg The degeneration.
   * @param mplabel The material point label.
   * @return sigma The IVector containing the DualInternalVariables in a
   *         provided material point of a degeneration.
   * @throws Exception An Exception can be thrown
   */
  @SuppressWarnings("unchecked")
  public IVector getMpDualInternalVariables(Degeneration dg, String mplabel) throws Exception {
    IVector mpInternalVariables = this.getMpInternalVariables(dg, mplabel);
    double[] a = dg.getRepresentation().getNaturalcoords().toDouble();
    // Verify if there are initial strains to be subtracted:
    if (this.elementValuesContainsKey(LINE_INITIAL_INTERNAL_VARIABLE)) {
      // prescribed initial strain fields
      ArrayList<ElementLineInitialStrainLoad> initialInternalVariables = (ArrayList<ElementLineInitialStrainLoad>) this.getElementValues().get(Element.LINE_INITIAL_INTERNAL_VARIABLE);
      Iterator<ElementLineInitialStrainLoad> it = initialInternalVariables.iterator();
      while (it.hasNext()) {
        ElementLoad el = it.next();
        LineInitialStrainEquivalentNodalValue equivalenteNodalValues = new LineInitialStrainEquivalentNodalValue(this, el);
        IVector initialStrainInternalVar = equivalenteNodalValues.getInitialStrainAtElementNaturalCoordinate(a);
        mpInternalVariables.sub(initialStrainInternalVar);
      }
    }
    if (this.elementValuesContainsKey(AREA_INITIAL_INTERNAL_VARIABLE)) {
      // prescribed initial strain fields
      ArrayList<ElementAreaInitialStrainLoad> initialInternalVariables = (ArrayList<ElementAreaInitialStrainLoad>) this.getElementValues().get(Element.AREA_INITIAL_INTERNAL_VARIABLE);
      Iterator<ElementAreaInitialStrainLoad> it = initialInternalVariables.iterator();
      while (it.hasNext()) {
        ElementLoad el = it.next();
        AreaInitialStrainEquivalentNodalValue equivalenteNodalValues = new AreaInitialStrainEquivalentNodalValue(this, el);
        IVector initialStrainInternalVar = equivalenteNodalValues.getInitialStrainAtElementNaturalCoordinate(a);
        mpInternalVariables.sub(initialStrainInternalVar);
      }
    }
    if (this.elementValuesContainsKey(VOLUME_INITIAL_INTERNAL_VARIABLE)) {
      // prescribed initial strain fields
      ArrayList<ElementVolumeInitialStrainLoad> initialInternalVariables = (ArrayList<ElementVolumeInitialStrainLoad>) this.getElementValues().get(Element.VOLUME_INITIAL_INTERNAL_VARIABLE);
      Iterator<ElementVolumeInitialStrainLoad> it = initialInternalVariables.iterator();
      while (it.hasNext()) {
        ElementLoad el = it.next();
        VolumeInitialStrainEquivalentNodalValue equivalenteNodalValues = new VolumeInitialStrainEquivalentNodalValue(this, el);
        IVector initialStrainInternalVar = equivalenteNodalValues.getInitialStrainAtElementNaturalCoordinate(a);
        mpInternalVariables.sub(initialStrainInternalVar);
      }
    }
    if (this.elementValuesContainsKey(LINE_TEMPERATURE_VARIATION)) {
      // strain fields due to temperature variation
      ArrayList<ElementLineTemperatureVariationLoad> temperatureVariation = (ArrayList<ElementLineTemperatureVariationLoad>) this.getElementValues().get(Element.LINE_TEMPERATURE_VARIATION);
      Iterator<ElementLineTemperatureVariationLoad> iterator = temperatureVariation.iterator();
      while (iterator.hasNext()) {
        ElementLoad el = iterator.next();
        LineTemperatureVariationEquivalentNodalValue equivalenteNodalValues = new LineTemperatureVariationEquivalentNodalValue(this, el);
        IVector initialStrainTempVar = equivalenteNodalValues.getInitialStrainAtElementNaturalCoordinate(a);
        mpInternalVariables.sub(initialStrainTempVar);
      }
    }
    if (this.elementValuesContainsKey(AREA_TEMPERATURE_VARIATION)) {
      // strain fields due to temperature variation
      ArrayList<ElementAreaTemperatureVariationLoad> temperatureVariation = (ArrayList<ElementAreaTemperatureVariationLoad>) this.getElementValues().get(Element.AREA_TEMPERATURE_VARIATION);
      Iterator<ElementAreaTemperatureVariationLoad> iterator = temperatureVariation.iterator();
      while (iterator.hasNext()) {
        ElementLoad el = iterator.next();
        AreaTemperatureVariationEquivalentNodalValue equivalenteNodalValues = new AreaTemperatureVariationEquivalentNodalValue(this, el);
        IVector initialStrainTempVar = equivalenteNodalValues.getInitialStrainAtElementNaturalCoordinate(a);
        mpInternalVariables.sub(initialStrainTempVar);
      }
    }
    if (this.elementValuesContainsKey(VOLUME_TEMPERATURE_VARIATION)) {
      // strain fields due to temperature variation
      ArrayList<ElementVolumeTemperatureVariationLoad> temperatureVariation = (ArrayList<ElementVolumeTemperatureVariationLoad>) this.getElementValues().get(Element.VOLUME_TEMPERATURE_VARIATION);
      Iterator<ElementVolumeTemperatureVariationLoad> iterator = temperatureVariation.iterator();
      while (iterator.hasNext()) {
        ElementLoad el = iterator.next();
        VolumeTemperatureVariationEquivalentNodalValue equivalenteNodalValues = new VolumeTemperatureVariationEquivalentNodalValue(this, el);
        IVector initialStrainTempVar = equivalenteNodalValues.getInitialStrainAtElementNaturalCoordinate(a);
        mpInternalVariables.sub(initialStrainTempVar);
      }
    }
    return dg.getMpDualInternalVariables(mplabel, mpInternalVariables);
  }

  /**
   * Return the Dual Internal Variables in a provided material point of a
   * degeneration.
   * 
   * @param dg dg
   * @param mpLabel label
   * @param mp mp
   * @return vector.
   * @throws Exception exception.
   */
  @SuppressWarnings("unchecked")
  public IVector getMpDualInternalVariables(Degeneration dg, String mpLabel, MaterialPoint mp) throws Exception {
    IVector mpInternalVariables = this.getMpInternalVariables(dg, mpLabel, mp);
    double[] a = dg.getRepresentation().getNaturalcoords().toDouble();
    // Verify if there are initial strains to be subtracted:
    if (this.elementValuesContainsKey(LINE_INITIAL_INTERNAL_VARIABLE)) {
      // prescribed initial strain fields
      ArrayList<ElementLineInitialStrainLoad> initialInternalVariables = (ArrayList<ElementLineInitialStrainLoad>) this.getElementValues().get(Element.LINE_INITIAL_INTERNAL_VARIABLE);
      Iterator<ElementLineInitialStrainLoad> it = initialInternalVariables.iterator();
      while (it.hasNext()) {
        ElementLoad el = it.next();
        LineInitialStrainEquivalentNodalValue equivalenteNodalValues = new LineInitialStrainEquivalentNodalValue(this, el);
        IVector initialStrainInternalVar = equivalenteNodalValues.getInitialStrainAtElementNaturalCoordinate(a);
        mpInternalVariables.sub(initialStrainInternalVar);
      }
    }
    if (this.elementValuesContainsKey(AREA_INITIAL_INTERNAL_VARIABLE)) {
      // prescribed initial strain fields
      ArrayList<ElementAreaInitialStrainLoad> initialInternalVariables = (ArrayList<ElementAreaInitialStrainLoad>) this.getElementValues().get(Element.AREA_INITIAL_INTERNAL_VARIABLE);
      Iterator<ElementAreaInitialStrainLoad> it = initialInternalVariables.iterator();
      while (it.hasNext()) {
        ElementLoad el = it.next();
        AreaInitialStrainEquivalentNodalValue equivalenteNodalValues = new AreaInitialStrainEquivalentNodalValue(this, el);
        IVector initialStrainInternalVar = equivalenteNodalValues.getInitialStrainAtElementNaturalCoordinate(a);
        mpInternalVariables.sub(initialStrainInternalVar);
      }
    }
    if (this.elementValuesContainsKey(VOLUME_INITIAL_INTERNAL_VARIABLE)) {
      // prescribed initial strain fields
      ArrayList<ElementVolumeInitialStrainLoad> initialInternalVariables = (ArrayList<ElementVolumeInitialStrainLoad>) this.getElementValues().get(Element.VOLUME_INITIAL_INTERNAL_VARIABLE);
      Iterator<ElementVolumeInitialStrainLoad> it = initialInternalVariables.iterator();
      while (it.hasNext()) {
        ElementLoad el = it.next();
        VolumeInitialStrainEquivalentNodalValue equivalenteNodalValues = new VolumeInitialStrainEquivalentNodalValue(this, el);
        IVector initialStrainInternalVar = equivalenteNodalValues.getInitialStrainAtElementNaturalCoordinate(a);
        mpInternalVariables.sub(initialStrainInternalVar);
      }
    }
    if (this.elementValuesContainsKey(LINE_TEMPERATURE_VARIATION)) {
      // strain fields due to temperature variation
      ArrayList<ElementLineTemperatureVariationLoad> temperatureVariation = (ArrayList<ElementLineTemperatureVariationLoad>) this.getElementValues().get(Element.LINE_TEMPERATURE_VARIATION);
      Iterator<ElementLineTemperatureVariationLoad> iterator = temperatureVariation.iterator();
      while (iterator.hasNext()) {
        ElementLoad el = iterator.next();
        LineTemperatureVariationEquivalentNodalValue equivalenteNodalValues = new LineTemperatureVariationEquivalentNodalValue(this, el);
        IVector initialStrainTempVar = equivalenteNodalValues.getInitialStrainAtElementNaturalCoordinate(a);
        mpInternalVariables.sub(initialStrainTempVar);
      }
    }
    if (this.elementValuesContainsKey(AREA_TEMPERATURE_VARIATION)) {
      // strain fields due to temperature variation
      ArrayList<ElementAreaTemperatureVariationLoad> temperatureVariation = (ArrayList<ElementAreaTemperatureVariationLoad>) this.getElementValues().get(Element.AREA_TEMPERATURE_VARIATION);
      Iterator<ElementAreaTemperatureVariationLoad> iterator = temperatureVariation.iterator();
      while (iterator.hasNext()) {
        ElementLoad el = iterator.next();
        AreaTemperatureVariationEquivalentNodalValue equivalenteNodalValues = new AreaTemperatureVariationEquivalentNodalValue(this, el);
        IVector initialStrainTempVar = equivalenteNodalValues.getInitialStrainAtElementNaturalCoordinate(a);
        mpInternalVariables.sub(initialStrainTempVar);
      }
    }
    if (this.elementValuesContainsKey(VOLUME_TEMPERATURE_VARIATION)) {
      // strain fields due to temperature variation
      ArrayList<ElementVolumeTemperatureVariationLoad> temperatureVariation = (ArrayList<ElementVolumeTemperatureVariationLoad>) this.getElementValues().get(Element.VOLUME_TEMPERATURE_VARIATION);
      Iterator<ElementVolumeTemperatureVariationLoad> iterator = temperatureVariation.iterator();
      while (iterator.hasNext()) {
        ElementLoad el = iterator.next();
        VolumeTemperatureVariationEquivalentNodalValue equivalenteNodalValues = new VolumeTemperatureVariationEquivalentNodalValue(this, el);
        IVector initialStrainTempVar = equivalenteNodalValues.getInitialStrainAtElementNaturalCoordinate(a);
        mpInternalVariables.sub(initialStrainTempVar);
      }
    }
    return dg.getMpDualInternalVariables(mpLabel, mpInternalVariables);
  }

  /**
   * The method returns the elementValues.
   * 
   * @return Returns The elementValues.
   */
  public HashMap<String, Object> getElementValues() {
    return elementValues;
  }

  /**
   * Returns the element point values.
   * 
   * @param key The key of the point values.
   * @return The node point values.
   */
  public Object getElementValues(String key) {
    return elementValues.get(key);
  }

  /**
   * The method set the field elementValues from the parameter elementValues.
   * 
   * @param elementValues The elementValues to set.
   */
  public void setElementValues(HashMap<String, Object> elementValues) {
    this.elementValues = elementValues;
  }

  /**
   * Sets an object at a key of Element Values.
   * 
   * @param key The key to set the object.
   * @param obj The object to set.
   */
  public void setElementValues(String key, Object obj) {
    this.elementValues.put(key, obj);
  }

  /**
   * Returns true if the element has the values for the key.
   * 
   * @param key The key of the values.
   * @return True if the element has the values for the key.
   */
  public boolean elementValuesContainsKey(String key) {
    return elementValues.containsKey(key);
  }

  /**
   * Returns the given point in natural coordinates.
   * <p>
   * "*NOTE*: This method works for quadrilateral or hexahedral elements. For
   * triangular/tetahedral-like elements, which have different quadratures, this
   * method fails!" - HM
   * 
   * @param aPoint The XYZ coordinates of the point.
   * @return natCoord The natural coordinates of the point.
   */
  public IPoint3d getNaturalCoords(IPoint3d aPoint) {
    IMatrix cn = this.getCartesianNodalCoordsMatrix(); // Nodes Coordinates
    IMatrix dl = shape.getDerivedShapeFunction(new double[3], cn); // Local
                                                                   // derivatives
    int numberOfComponents = dl.getNumRow();
    IVector stepXyz = aPoint.toVector(); // Cartesian coordinates
    stepXyz.setSize(numberOfComponents);
    IVector stepRst = new IVector(numberOfComponents); // Natural coordinates
    IVector rstInc = new IVector(numberOfComponents); // Natural coordinates
                                                      // increment

    double tol = 1.0e-8; // Tolerance for convergence
    int numberOfIterations = 100;
    for (int j = 0; j < numberOfIterations; j++) {
      IMatrix tangent = shape.getDerivedShapeFunction(stepRst.toDoubleArray(), cn);
      tangent.mul(cn);
      double detOfTangent = tangent.determinantLu();
      if (Math.abs(detOfTangent) < 1.0e-8) {
        System.out.println("*** Warning @ getNaturalCoords(@Element # " + this.getLabel() + "): determinant of this matrix (" + tangent.getNumRow() + "x" + tangent.getNumCol() + ") = " + detOfTangent
            + " < 10^-8 at (" + aPoint.getX() + "," + aPoint.getY() + ")");
      }
      IMatrix inverseOfTangent = tangent.pseudoInverse();

      if (Math.abs(detOfTangent) <= tol) {
        rstInc.zero();
      } else {
        IVector iterationXyz = this.getCartesianPointCoords(stepRst.toDoubleArray());
        iterationXyz.setSize(numberOfComponents);
        IVector xyzInc = new IVector(numberOfComponents);
        xyzInc.sub(stepXyz, iterationXyz);
        inverseOfTangent.transpose();
        rstInc = inverseOfTangent.mul(xyzInc);
        stepRst.add(rstInc);
        if (convergence(rstInc, stepRst, tol) && convergence(xyzInc, stepXyz, tol)) {
          break;
        }
      }
    }
    stepRst.setSize(3);
    return (new IPoint3d(stepRst.getElement(0), stepRst.getElement(1), stepRst.getElement(2)));
  }

  /**
   * convergence.
   * 
   * @param dV dv
   * @param v v
   * @param tol tol
   * @return convergence
   */
  private boolean convergence(IVector dV, IVector v, double tol) {
    return dV.norm() / v.norm() < tol;
  }

  /**
   * Returns the problemDriver.
   * 
   * @return the problemDriver
   */
  public ProblemDriver getProblemDriver() {
    return problemDriver;
  }

  /**
   * Sets the problemDriver.
   * 
   * @param problemDriver the problemDriver to set
   */
  public void setProblemDriver(ProblemDriver problemDriver) {
    this.problemDriver = problemDriver;
  }

  /**
   * Sets the problemDriver in the element according with global analysis model.
   * In case of gfem analysis is necessary store the old shape and replance the
   * real shape.<br>
   * Method must be called after the method init() of the element.
   */
  public void setProblemDriver() {
    if (this.problemDriver.getLabel().equals(GfemParametricNotNestedIntegration.class.getSimpleName())
        || this.problemDriver.getLabel().equals(GfemPhysicallyNonLinearNotNestedIntegration.class.getSimpleName())) {
      // changing simple shape to enriched shape
      Shape oldShape = this.getShape(); // store the old shape
      Shape newShape = new NewEnrichedShape(); // make the new shape (now the
                                               // shape is enriched)
      newShape.setOriginalShape(oldShape); // store the old shape into the
                                           // enrichedShape (will be important
                                           // to construct the shapeFuction)
      this.shape = newShape; // now the shape is enriched too
    }
    if (this.problemDriver.getLabel().equals(GFemParametric.class.getSimpleName()) || this.problemDriver.getLabel().equals(GFemPhysicallyNonLinear.class.getSimpleName())) {
      // changing simple shape to enriched shape
      Shape oldShape = this.getShape(); // store the old shape
      Shape newShape = new EnrichedShape(); // make the new shape (now the shape
                                            // is enriched)
      newShape.setOriginalShape(oldShape); // store the old shape into the
                                           // enrichedShape (will be important
                                           // to construct the shapeFuction)
      this.shape = newShape; // now the shape is enriched too
    } else if (this.problemDriver.getLabel().equals("HpCloudParametric") || this.problemDriver.getLabel().equals("HpCloudParametricSCNI")
        || this.problemDriver.getLabel().equals("HpCloudPhysicallyNonLinear")) {
      // changing simple shape to enriched shape
      MfreeShape oldShape = this.getMfreeShape(); // store the old shape
      MfreeShape newShape = new HpCloudEnrichedShape(); // make the new shape
                                                        // (now the shape is
                                                        // enriched)
      newShape.setOriginalShape(oldShape); // store the old shape into the
                                           // enrichedShape (will be important
                                           // to construct the shapeFuction)
      this.mfShape = newShape; // now the shape is enriched too
    }

    // karla doutorado
    else if (this.problemDriver.getLabel().equals("XigaParametric")) {

      if (this.getShape() instanceof EnrichedShapeXiga) {

      } else {

        // changing simple shape to enriched shape
        Shape oldShape = this.getShape(); // store the old shape
        Shape newShape = new EnrichedShapeXiga(); // make the new shape (now the
                                                  // shape
        // is enriched)
        newShape.setOriginalShape(oldShape); // store the old shape into the
                                             // enrichedShape (will be important
                                             // to construct the shapeFuction)
        this.shape = newShape; // now the shape is enriched too
      }
    }

    // karla doutorado
  }

  /**
   * Tells the element that the non-linear analysis iteration has ended. Then,
   * the element makes what he is supposed to do (default: does nothing).<br>
   * Used in FrameElement non-linear analysis.
   */
  public void setIterationEnd() {
  }

  /**
   * Returns the globalAnalysisModel.
   * 
   * @return the globalAnalysisModel
   */
  public AnalysisModel getGlobalAnalysisModel() {
    return globalAnalysisModel;
  }

  /**
   * Sets the globalAnalysisModel.
   * 
   * @param globalAnalysisModel the globalAnalysisModel to set
   */
  public void setGlobalAnalysisModel(AnalysisModel globalAnalysisModel) {
    this.globalAnalysisModel = globalAnalysisModel;
  }

  /**
   * Sets the dof indexes in the element according with global analysis
   * model.<br>
   * Method must be called after the method init() of the element.
   */
  public void setElementGlobalIndexes() {

    ElementNode node;
    ListIterator<ElementNode> nodes = this.getIncidence().listIterator();
    while (nodes.hasNext()) {
      node = nodes.next();
      StringPointValues dofLabels = node.getDofLables();
      int nDof = dofLabels.getSize();
      IntPointValues indexes = new IntPointValues();
      for (int j = 0; j < nDof; j++) {
        int index = this.getGlobalAnalysisModel().getDofIndex(dofLabels.getStringPointValue(j), nDof);
        indexes.addPointValue(index);
      }
      node.setGlobalDofIndexes(indexes);
    }
  }

  /**
   * Returns the local stiffness.
   * 
   * @return localStifness
   */
  public IMatrix getLocalStiffness() {
    return this.problemDriver.getLocalC(this);
  }

  /**
   * Sets the element.
   * 
   * @param elm element
   */
  public void setParametricElm(Element elm) {
    // TODO Auto-generated method stub
  }

  /**
   * Gets the element. * @return null
   */
  public Element getParametricElm() {
    // TODO Auto-generated method stub
    return null;
  }

  /**
   * Checks if an given analysisModel is combinable with this element.
   * 
   * @param a The analysis model to be checked.
   * @return Returns true if the analysis model is combinable with this element.
   */
  public abstract boolean isCombinable(AnalysisModel a);

  /**
   * Generates a list of the elements that combine with a given analysis model.
   * 
   * @param am The given analysis model
   * @return An array with the elements that combine with the given analysis
   *         model
   */
  public static ArrayList<Element> getCombinables(AnalysisModel am) {
    ArrayList<Element> elementList = new ArrayList<Element>();
    ArrayList<Element> all = Element.getInstanciables();
    for (int i = 0; i < all.size(); i++) {
      Element e = all.get(i);
      if (e.isCombinable(am)) {
        elementList.add(e);
      }
    }
    return elementList;
  }

  /**
   * Returns a list with all instanciable elements.
   * 
   * @return A list with all instanciable elements.
   */
  public static ArrayList<Element> getInstanciables() {
    ArrayList<Element> ies = new ArrayList<Element>();
    ies.add(new Bar());
    ies.add(new FrameElement());
    ies.add(new Hexahedral());
    ies.add(new Quadrilateral());
    ies.add(new Tetrahedral());
    ies.add(new ThinPlateElementQuadrilateral());
    ies.add(new ThinPlateElementTriangular());
    ies.add(new Triangular());
    ies.add(new BemElement());
    return ies;
  }

  /**
   * Creates a instance of Element according with its label.
   * 
   * @param s The string label of the Element to be created
   * @return A instance of Element according with its label
   */
  public static Element createInstance(String s) {
    if (s.equals("ParametricElement.Quadrilateral")) {
      return new Quadrilateral();
    }

    // Inicio Karla doutorado

    if (s.equals("ParametricElement.QuadrilateralIga")) {
      return new QuadrilateralIga();
    }

    // Fim Karla doutorado

    if (s.equals("SubParametricElement.Quadrilateral")) {
      return new Quadrilateral();
    }

    if (s.equals("CompositeElement.ReinforcedElement")) {
      return new ReinforcedElement();
    }

    if (s.equals("ParametricElement.QuadrilateralCell")) {
      return new QuadrilateralCell();
    }
    if (s.equals("ParametricElement.HpQuadrilateralCell")) {
      return new HpQuadrilateralCell();
    }
    if (s.equals("ParametricElement.HpBarCell")) {
      return new HpBarCell();
    }
    if (s.equals("ParametricElement.BarCell")) {
      return new BarCell();
    }
    if (s.equals("ParametricElement.TriangularCell")) {
      return new TriangularCell();
    }
    if (s.equals("ParametricElement.Triangular")) {
      return new Triangular();
    }
    if (s.equals("SubParametricElement.Triangular")) {
      return new Triangular();
    }
    if (s.equals("ParametricElement.Hexahedral")) {
      return new Hexahedral();
    }
    if (s.equals("ParametricElement.HexahedralCell")) {
      return new HexahedralCell();
    }
    if (s.equals("ParametricElement.HpCloudHexahedralCell")) {
      return new HpCloudHexahedralCell();
    }
    if (s.equals("ParametricElement.Tetrahedral")) {
      return new Tetrahedral();
    }
    if (s.equals("ParametricElement.Bar")) {
      return new Bar();
    }

    if (s.equals("FrameElement")) {
      return new FrameElement();
    }

    if (s.equals("ThinPlateElementQuadrilateral")) {
      return new ThinPlateElementQuadrilateral();
    }
    if (s.equals("ThinPlateElementTriangular")) {
      return new ThinPlateElementTriangular();
    }

    if (s.equals("ParametricElement.Quadrilateral.FlatShell")) {
      return new Quadrilateral();
    }
    if (s.equals("ParametricElement.Triangular.FlatShell")) {
      return new Triangular();
    }

    if (s.equals("ParametricElement.BemCell")) {
      BemElement e = new BemElement();
      e.setInternal(true);
      return e;
    }
    if (s.equals("ParametricElement.BemElement")) {
      return new BemElement();
    }

    if (s.equals("ParametricElement.XFEMElement.XFEMTriangular.XFEMElementT6")) {
      return new XfemElementT6();
    }

    if (s.equals("ParametricElement.NodalIntegrationCell")) {
      return new NodalIntegrationCell();
    }
    if (s.equals("ParametricElement.HpCloudNodalIntegrationCell")) {
      return new HpCloudNodalIntegrationCell();
    }

    return null;
  }

  /* MESHFREE */

  // TODO To be decided where to implement cell's methods or use an interface
  /** The Mesh Free Shape of this Cell. */
  private MfreeShape mfShape;

  /**
   * Cell's support domain, which is a list of all field nodes whose influence
   * domains touch the cell's interior or boundaries.
   */
  private ArrayList<MfreeNode> sd;

  // private TreeSet<MfreeNode> sd;

  public MfreeShape getMfreeShape() {
    return mfShape;
  }

  public void setMfreeShape(MfreeShape mfShape) {
    this.mfShape = mfShape;
  }

  /**
   * Sets the list of inner boundaries.
   * 
   * @param listOfSegments segments
   */
  public abstract void setListOfSegments(List<Segment> listOfSegments);

  /**
   * Finds this cell's support domain given an ArrayList of mesh free nodes.
   * 
   * @param domainNodes The ArrayList of MfreeNode of the problem domain.
   * @param listOfSegments A list of segments defining an inner boundary.
   * @return An ArrayList containing this cell's support domain.
   */
  public ArrayList<MfreeNode> findCellSupportDomain(ArrayList<MfreeNode> domainNodes, List<Segment> listOfSegments) {
    ArrayList<ElementNode> incidence = getIncidence(); // this cell's incidence
    TreeSet<MfreeNode> sn = new TreeSet<MfreeNode>(); // the set of nodes making
                                                      // the cell's support
                                                      // domain
    ListIterator<MfreeNode> nodes = domainNodes.listIterator(); // a node
                                                                // iterator

    // Asks each domain node whether it is inside the influence domain of cell's
    // incidence nodes
    System.out.println("Element # " + this.getLabel());
    while (nodes.hasNext()) {
      MfreeNode node = nodes.next();
      for (int i = 0; i < incidence.size(); i++) {
        if (node.isInside(incidence.get(i).getPoint())) {
          // if (node.isInside(incidence.get(i).getPoint()) &&
          // !(node.getNodeValues(MfreeNode.ACTIVE).getBooleanPointValue(0))) {
          Segment sAb = new Segment(node.getPoint(), incidence.get(i).getPoint());
          ListIterator<Segment> segments = listOfSegments.listIterator();
          boolean intersects = false;
          while (segments.hasNext()) { // && !intersects) {
            Segment seg = segments.next();
            if (sAb.intersects(seg)) {
              intersects = true; // intersects || true;
              System.out.println("Segment (" + node.getLabel() + "," + incidence.get(i).getLabel() + ") intercepts segment ([" + seg.getFirstPoint().getX() + "," + seg.getFirstPoint().getY() + "],["
                  + seg.getSecondPoint().getX() + "," + seg.getSecondPoint().getY() + "])");
            } else {
              // System.out.println("Segment (" + node.getLabel() + "," +
              // incidence.get(i).getLabel() + ") does not intercept segment (["
              // +
              // seg.getFirstPoint().getX() + "," +
              // seg.getFirstPoint().getY() + "],["+
              // seg.getSecondPoint().getX() + "," +
              // seg.getSecondPoint().getY() + "])");
            }

          }

          if (!intersects) {
            sn.add(node);
          }
          // sn.add(node);
        }
      }
    }
    // // Asks each incidence node whether it is inside the influence domain of
    // cell's incidence nodes
    // for (int i = 0; i < incidence.size(); i++) {
    // Iterator<MfreeNode> in = (((MfreeNode)
    // incidence.get(i)).getSupportDomain()).iterator();
    // while (nodes.hasNext()) {
    // sn.add(nodes.next());
    // }
    // }

    // Eventually, I should convert the TreeSet to an ArrayList since some
    // methods expect such an object
    // TODO Think about changing this decision by replacing these methods'
    // signatures
    ArrayList<MfreeNode> dn = new ArrayList<MfreeNode>(sn.size());
    Iterator<MfreeNode> nodeIterator = sn.iterator();
    // int eqn = 0;
    while (nodeIterator.hasNext()) {
      MfreeNode node = nodeIterator.next();
      // Number the equations of this node
      // int nDOF = node.getNumberOfDegreesOfFreedom();
      // for (int j = 0; j < nDOF; j++) {
      // node.getNodeValues(MfreeNode.EQUATIONS).setPointValueAsInt(j,
      // eqn);
      // eqn++;
      // }
      dn.add(node);
    }
    return dn;
  }

  /**
   * Finds this cell's support domain given a TreeSet of mesh free nodes.
   * 
   * @param domainNodes The TreeSet of MfreeNode of the problem domain.
   * @return A TreeSet containing this cell's support domain.
   */
  public TreeSet<MfreeNode> findCellSupportDomain(TreeSet<MfreeNode> domainNodes) {
    return null;
  }

  /**
   * Finds a point's support domain given an ArrayList of mesh free nodes.
   * 
   * @param x The Cartesian Coordinates of the point of interest, i.e., a
   *          degeneration.
   * @param cellSupportNodes The ArrayList of mesh free nodes comprising the
   *          support domain of a cell.
   * @return An ArrayList of mesh free nodes forming its support domain.
   */
  public ArrayList<MfreeNode> findPointSupportDomain(IPoint3d x, ArrayList<MfreeNode> cellSupportNodes) {
    // TreeSet<MfreeNode> sn = new TreeSet<MfreeNode>(); // the set of nodes
    // making the cell's support domain
    // ListIterator<MfreeNode> nodes = domainNodes.listIterator(); // a node
    // iterator
    //
    // // Asks whether point x is inside the influence domain of each node given
    // in domainNodes
    // while (nodes.hasNext()) {
    // MfreeNode node = nodes.next();
    // if (node.isInside(x)) {
    // sn.add(node);
    // }
    // }
    //
    // // Eventually, I should convert the TreeSet to an ArrayList since some
    // methods // expect such an object
    // // TODO Think about changing this decision by replacing these methods'
    // signatures
    // ArrayList<MfreeNode> dn = new ArrayList<MfreeNode>(sn.size());
    // Iterator<MfreeNode> nodeIterator = sn.iterator();
    // while (nodeIterator.hasNext()) {
    // MfreeNode node = nodeIterator.next();
    // dn.add(node);
    // }
    // return dn;
    return null;
  }

  /**
   * Finds a point's support domain given a set of mesh free nodes.
   * 
   * @param x The Cartesian Coordinates of the point of interest, i.e., a
   *          degeneration.
   * @param cellSupportNodes The set of mesh free nodes comprising the support
   *          domain of a cell.
   * @return A set of mesh free nodes forming its support domain.
   */
  public TreeSet<MfreeNode> findPointSupportDomain(IPoint3d x, TreeSet<MfreeNode> cellSupportNodes) {
    return null;
  }

  /**
   * Finds this cell's local number of equations.
   * 
   * @return This cell's local number of equations.
   */
  public int[] getCellLocalEquationsNumber() {
    // int [] localEquations = new int[csd.size()];
    // int neq = 0;
    // int j = 0;
    // Iterator<MfreeNode> nodeIterator = csd.iterator();
    // while (nodeIterator.hasNext()) {
    // MfreeNode node = nodeIterator.next();
    // int nDOF = node.getNumberOfDegreesOfFreedom();
    // for (int i = 0; i < nDOF; i++) {
    // neq++;
    // if (node.getNodeValues(MfreeNode.EQUATIONS).getIntPointValue(0) == 0)
    // {
    //
    // }
    // }
    // localEquations[j] = neq;
    // j++;
    // }
    // return localEquations;
    return null;
  }

  /**
   * Gets cell's support domain.
   * 
   * @return This cell's support domain.
   */
  public ArrayList<MfreeNode> getSupportDomain() {
    // public TreeSet<MfreeNode> getSupportDomain() {

    return this.sd;
  }

  /**
   * Sets cell's support domain, which is comprised of all field nodes whose
   * influence domains touch the cell's interior or boundaries.
   * 
   * @param nodes The nodes.
   */
  // public void setSupportDomain(TreeSet<MfreeNode> nodes) {
  public void setSupportDomain(ArrayList<MfreeNode> nodes) {
    // this.sd = this.findCellSupportDomain(nodes);
    this.sd = (nodes);
  }

  @Override
  public int compareTo(Element x) { // throws ClassCastException {
    // public int compareTo(Object x) throws ClassCastException {
    // return this.getLabel().compareTo(((MfreeNode) x).getLabel());
    // TODO Should explore better ways to compare two nodes
    // if (!(x instanceof MfreeNode)) {
    // throw new ClassCastException("A Mesh Free Node object expected.");
    // }
    return this.getLabel().compareToIgnoreCase(x.getLabel());
    // return this.hashCode() - x.hashCode();
  }

  /**
   * Returns the vector Rpm (force vector R of the Penalty Method) of this
   * Element in the global coords.
   * 
   * @return The vector Rpm (force vector R of the Penalty Method) of this
   *         Element in the global coords.
   * @throws Exception An Exception can be thrown
   */
  public IVector getRpm() throws Exception {
    return this.problemDriver.getRpm(this);
  }

  /**
   * Returns the vector RNm (force vector R of the Nitsche's Method) of this
   * Element in the global coords.
   * 
   * @return The vector RNm (force vector R of the Nitsche's Method) of this
   *         Element in the global coords.
   * @throws Exception An Exception can be thrown
   */
  public IVector getRNm() throws Exception {
    return this.problemDriver.getRNm(this);
  }

  /**
   * Returns the complementary force vector Rnm (force vector R of the Nitsche
   * Method) of this Element in the global coords.
   * 
   * @return The vector Rpm (force vector R of the Nitsche Method) of this
   *         Element in the global coords.
   * @throws Exception An Exception can be thrown
   */
  public IVector getRNmComplementary() throws Exception {
    return this.problemDriver.getRNmComplementary(this);
  }

  /**
   * Returns the incremental form or the complementary force vector Rnm (force
   * vector R of the Nitsche Method) of this Element in the global coords.
   * 
   * @return The vector Rpm (force vector R of the Nitsche Method) of this
   *         Element in the global coords.
   * @throws Exception An Exception can be thrown
   */
  public IVector getIncrementalRNmComplementary() throws Exception {
    return this.problemDriver.getIncrementalRNmComplementary(this);
  }

  /**
   * Returns the total form or the complementary force vector Rnm (force vector
   * R of the Nitsche Method) of this Element in the global coords.
   * 
   * @return The vector Rpm (force vector R of the Nitsche Method) of this
   *         Element in the global coords.
   * @throws Exception An Exception can be thrown
   */
  public IVector getTotalRNmComplementary() throws Exception {
    return this.problemDriver.getTotalRNmComplementary(this);
  }

  /**
   * Returns the vector Qlm (force vector Q of the Lagrange Multipliers Method)
   * of this Element in the global coords.
   * 
   * @return The vector Qlm (force vector Q of the Lagrange Multipliers Method)
   *         of this Element in the global coords.
   * @throws Exception An Exception can be thrown
   */
  public IVector getQlm() throws Exception {
    return this.problemDriver.getQlm(this);
  }

  /**
   * Returns info of this element.
   * 
   * @return info of this element
   */
  public String getInfo() {
    return info;
  }

  /**
   * Sets info of this element.
   * 
   * @param info return info of this element
   */
  public void setInfo(String info) {
    this.info = info;
  }

  /**
   * Checks, by singularity of acoustical tensor, if the strain localization
   * phenomenon occurs in any Gauss point. Note: If the medium is linear
   * isotropic (ConcreteCohesiveCrack), checks by tensile strength.
   * 
   * @return True if the strain localization phenomenon occurs in any Gauss
   *         point.
   */
  public boolean checksStrainLocalization() {
    ListIterator<Degeneration> mps = getDegenerations().listIterator();
    if (this.getDegenerations().get(0).getMaterial() instanceof ConcreteCohesiveCrack) {
      double ft = this.getDegenerations().get(0).getMaterial().getMaterialValues(ConcreteCohesiveCrack.TENSILE_STRENGTH);
      while (mps.hasNext()) {
        Degeneration degeneration = mps.next();
        IVector stress = null;
        try {
          stress = degeneration.mountDualInternalVariableVector(this.getPointInternalVariables(degeneration));
        } catch (Exception e) {
          e.printStackTrace();
        }
        IMatrix stressTensor = this.getAnalysisModel().getActiveDualInternalVariablesTensor(stress);
        IEigenvalueDecomposition ievd = new IEigenvalueDecomposition(stressTensor);
        IMatrix eigenvalues = ievd.getD();
        for (int i = 0; i < eigenvalues.getNumRow(); i++) {
          if (eigenvalues.getElement(i, i) >= (ft - 1.0e-6)) {
            return true;
          }
        }
      }
      return false;
    } else {
      while (mps.hasNext()) {
        Degeneration degeneration = mps.next();
        try {
          if (getAnalysisModel().checksStrainLocalization(degeneration.mountCt())) {
            return true;
          }
        } catch (Exception e) {
          e.printStackTrace();
          return false;
        }
      }
      return false;
    }
  }

  /**
   * Returns if is Split.
   * 
   * @return the isSplit
   */
  public boolean isSplit() {
    return isSplit;
  }

  /**
   * Sets if is Split.
   * 
   * @param isSplit the isSplit to set
   */
  public void setSplit(boolean isSplit) {
    this.isSplit = isSplit;
  }

  /**
   * Returns the IntegrationPointType of this Element (working for
   * ParametricElement.Bar).
   * 
   * @return The IntegrationPointType of this Element.
   */
  public int getIntegrationPointType() {
    return integrationPointType;
  }

  /**
   * Sets the IntegrationPointType of this Element (working for
   * ParametricElement.Bar - 0 for GaussPoint, 2 for GuassLobattoPoint).
   * 
   * @param integrationPointType will be 0 for GaussPoint and 2 for
   *          GaussLobattoPoint.
   */
  public void setIntegrationPointType(int integrationPointType) {
    this.integrationPointType = integrationPointType;
  }

  public boolean hasChangedDegeneration() {
    return hasChangedDegeneration;
  }

  public void setHasChangedDegeneration(boolean hasChangedDegeneration) {
    this.hasChangedDegeneration = hasChangedDegeneration;
  }

  /**
   * Returns the volume of the element.
   * 
   * @author Humberto Monteiro
   * @return The volume of the element.
   */
  public double getVolume() {
    ArrayList<IPoint3d> elmPts = new ArrayList<IPoint3d>();
    double volume = 0.0;
    // Checking if element is 2D or 3D
    int[] integrationOrder = this.getShape().getDerivedIntegrationOrder();
    // 2D; intOrder = [x,x]
    if (integrationOrder.length == 2) {
      for (ElementNode elmNode : this.getIncidence()) {
        elmPts.add(elmNode.getPoint());
      }
      // Picking thickness and computing the volume
      double thick = this.getDegenerations().get(0).getDegenerationValues().get(Degeneration.THICKNESS);
      volume = thick * ComputationalGeometry.getPolygonArea(elmPts);

      // 3D; intOrder = [x,x,x]
    } else if (integrationOrder.length == 3) {
      // TODO
    }

    return volume;
  }

  /**
   * Returns the vertices of this Element in a IPoint3d list
   * 
   * @author Humberto Monteiro
   * @return The vertices of this Element (IPoint3d).
   */
  public ArrayList<IPoint3d> getVertices2() {
    // Same as this.getVertices()
    ArrayList<ElementNode> verticesElementNode = new ArrayList<ElementNode>();
    ArrayList<ElementLine> edges = this.getShape().getLines(this.getIncidence());
    for (int i = 0; i < edges.size(); i++) {
      verticesElementNode.add(edges.get(i).getNodes().get(0));
    }

    // Changing ElmentNode to IPoint3d
    ArrayList<IPoint3d> verticesIPoint = new ArrayList<IPoint3d>();
    for (int i = 0; i < verticesElementNode.size(); i++) {
      verticesIPoint.add(verticesElementNode.get(i).getPoint());
    }

    return verticesIPoint;
  }

  /**
   * Returns the natural coordinates of a given point.
   * <p>
   * *NOTE 1*: This method is equal to {@link #getNaturalCoords(IPoint3d)}, but
   * returns a INaturalCoords object, instead of a IPoint3d, which makes more
   * sense. Like {@link #getNaturalCoords(IPoint3d)}, it assumes that 'point'
   * belongs to the element.
   * <p>
   * *NOTE 2*: As {@link #getNaturalCoords(IPoint3d)} works properly just for
   * quadrilateral/tetrahedral elements, which have regular quadratures, this
   * method will fail for triangular-like elements. So, it might be override by
   * these element types.
   * 
   * @author Humberto Monteiro
   * @param point The XYZ coordinates of the point.
   * @return naturalCoords The natural coordinates of the point.
   */
  public INaturalCoords getNaturalCoords2(IPoint3d point) {
    /*
     * This is a workaround to transform the IPoint3d object to a INaturalCoords
     * object.
     */
    IPoint3d naturalCoordsInPoint3d = getNaturalCoords(point);
    INaturalCoords naturalCoords = new INaturalCoords();
    naturalCoords.setCsi1(naturalCoordsInPoint3d.getX());
    naturalCoords.setCsi2(naturalCoordsInPoint3d.getY());
    naturalCoords.setCsi3(naturalCoordsInPoint3d.getZ());
    return naturalCoords;
  }

  // Karla doutorado in�cio

  public IVector getWeightElement() {
    return null;
  }

  public void setWeightElement(IVector weightElement) {

  }

  public IMatrix getcE() {
    return null;
  }

  public void setcE(IMatrix cE) {

  }

  /**
   * Get the value of the outward normal.
   * 
   * @param derivedShapeFunction The derivative of the shape function at the
   *          desired point.
   * @param cartesianNodalCoordsMatrix The matrix containing nodal coordinates
   *          in Cartesian system.
   * @return A IVector containing the values of the outward normal.
   */
  public IVector getNormal(IMatrix derivedShapeFunction, IMatrix cartesianNodalCoordsMatrix) {

    int numNaturalCoords = getShape().getNumberOfNaturalCoords();
    int dominion = getAnalysisModel().getDominion();

    switch (numNaturalCoords) {

      case 0:
        switch (dominion) {
          case 2:
            return new IVector(2);
          case 3:
            return new IVector(3);
          default:
            throw new UnsupportedOperationException("\nUndefined dominion for outward normal evaluation. \n\n");
        }
      case 1:
        switch (dominion) {
          case 2:

            IMatrix tangentVectors = derivedShapeFunction.mul2(cartesianNodalCoordsMatrix);
            IVector vNormal = new IVector(2);
            vNormal.setElement(0, tangentVectors.getElement(0, 1));
            vNormal.setElement(1, -tangentVectors.getElement(0, 0));
            vNormal.scale(1 / vNormal.norm());
            return vNormal;

          case 3:
            return new IVector(3);
          default:
            throw new UnsupportedOperationException("\nUndefined dominion for outward normal evaluation. \n\n");
        }
      case 2:
        switch (dominion) {
          case 2:
            return new IVector(2);
          case 3:

            IMatrix tangentVectors = derivedShapeFunction.mul2(cartesianNodalCoordsMatrix);
            IVector vNormal = new IVector(3);
            IVector tg1 = new IVector(3);
            tangentVectors.getRow(0, tg1);
            IVector tg2 = new IVector(3);
            tangentVectors.getRow(1, tg2);
            vNormal.cross(tg1, tg2);
            vNormal.scale(1 / vNormal.norm());
            return vNormal;

          default:
            throw new UnsupportedOperationException("\nUndefined dominion for outward normal evaluation. \n\n");
        }
      case 3:
        switch (dominion) {
          case 2:
            return new IVector(2);
          case 3:
            return new IVector(3);
          default:
            throw new UnsupportedOperationException("\nUndefined dominion for outward normal evaluation. \n\n");
        }
      default:
        throw new UnsupportedOperationException("\nUndefined number of natural coordinates for outward normal evaluation. \n\n");
    }

  }

  public ArrayList<IPoint3d> getVerticesXiga1() {

    double[] xList = new double[4];
    double[] yList = new double[4];
    double[] degAux = new double[2];

    IMatrix cN2 = new IMatrix(4, 2);

    for (int count = 0; count < 4; count++) {

      switch (count) {
        case 0:
          degAux[0] = -1;
          degAux[1] = -1;
          break;

        case 1:
          degAux[0] = 1;
          degAux[1] = -1;
          break;

        case 2:
          degAux[0] = 1;
          degAux[1] = 1;
          break;

        case 3:
          degAux[0] = -1;
          degAux[1] = 1;
          break;
      }

      double[] naturalCoords = degAux;

      IMatrix cE = ((QuadrilateralIga) ((XigaElement) this).getParametricElm()).getcE();
      IVector wE = ((QuadrilateralIga) ((XigaElement) this).getParametricElm()).getWeightElement();

      EnrichedShapeXiga shape = (EnrichedShapeXiga) this.getShape();

      IMatrix cN = this.getLocalCartesianNodalCoordsMatrix();
      IVector ShapeFunction = shape.getOriginalShape().getShapeFunction(naturalCoords, cN, cE, wE);

      double xAux = 0;
      double yAux = 0;

      for (int i = 0; i < this.getIncidence().size(); i++) {
        xAux = xAux + this.getIncidence().get(i).getX() * ShapeFunction.getElement(i);
        yAux = yAux + this.getIncidence().get(i).getY() * ShapeFunction.getElement(i);
      }

      xList[count] = xAux;
      yList[count] = yAux;

    }

    cN2.setColumn(0, xList);
    cN2.setColumn(1, yList);

    // Changing ElmentNode to IPoint3d
    ArrayList<IPoint3d> verticesIPoint = new ArrayList<IPoint3d>();
    for (int i = 0; i < cN2.getNumRow(); i++) {

      IPoint3d aux = new IPoint3d();

      aux.setX(cN2.getElement(i, 0));
      aux.setY(cN2.getElement(i, 1));

      verticesIPoint.add(aux);
    }

    return verticesIPoint;
  }

  public ArrayList<IPoint3d> getVerticesXiga2() {

    double[] xList = new double[4];
    double[] yList = new double[4];
    double[] degAux = new double[2];

    IMatrix cN2 = new IMatrix(4, 2);

    for (int count = 0; count < 4; count++) {

      switch (count) {
        case 0:
          degAux[0] = -1;
          degAux[1] = -1;
          break;

        case 1:
          degAux[0] = 1;
          degAux[1] = -1;
          break;

        case 2:
          degAux[0] = 1;
          degAux[1] = 1;
          break;

        case 3:
          degAux[0] = -1;
          degAux[1] = 1;
          break;
      }

      double[] naturalCoords = degAux;

      IMatrix cE = ((QuadrilateralIga) ((XigaElement) this).getParametricElm()).getcE();
      IVector wE = ((QuadrilateralIga) ((XigaElement) this).getParametricElm()).getWeightElement();

      NurbsBasis2D shape = (NurbsBasis2D) this.getShape();

      IMatrix cN = this.getLocalCartesianNodalCoordsMatrix();
      IVector ShapeFunction = shape.getShapeFunction(naturalCoords, cN, cE, wE);

      double xAux = 0;
      double yAux = 0;

      for (int i = 0; i < this.getIncidence().size(); i++) {
        xAux = xAux + this.getIncidence().get(i).getX() * ShapeFunction.getElement(i);
        yAux = yAux + this.getIncidence().get(i).getY() * ShapeFunction.getElement(i);
      }

      xList[count] = xAux;
      yList[count] = yAux;

    }

    cN2.setColumn(0, xList);
    cN2.setColumn(1, yList);

    // Changing ElmentNode to IPoint3d
    ArrayList<IPoint3d> verticesIPoint = new ArrayList<IPoint3d>();
    for (int i = 0; i < cN2.getNumRow(); i++) {

      IPoint3d aux = new IPoint3d();

      //aux.setX(Math.round(cN2.getElement(i, 0)));
      //aux.setY(Math.round(cN2.getElement(i, 1)));
      
      aux.setX(cN2.getElement(i, 0));
      aux.setY(cN2.getElement(i, 1));

      verticesIPoint.add(aux);
    }

    return verticesIPoint;
  }

  // Karla doutorado fim

}