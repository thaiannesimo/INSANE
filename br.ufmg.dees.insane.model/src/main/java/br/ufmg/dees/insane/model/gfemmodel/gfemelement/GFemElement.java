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

package br.ufmg.dees.insane.model.gfemmodel.gfemelement;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.GFemAnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.materialpoint.MaterialPoint;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.CrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.DiscontinuityByGfem;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.SurfaceDiscontinuityByGfem;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.GlobalLocalEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.problemdriver.GFemPhysicallyNonLinearForCohesiveCrackSurface;
import br.ufmg.dees.insane.model.gfemmodel.problemdriver.GFemPhysicallyNonLinearForCrackSurface;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape3D;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;
import br.ufmg.dees.insane.util.xfem.NodeDof;
import br.ufmg.dees.insane.util.xfem.Segment;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.ListIterator;

import CGAL.Kernel.Point_3;

/**
 * A class representing a generalized finite element method.
 * @author Felicio Barros, Phillipe Alves, Roque Pitangueira
 * @since October 2010
 */
public class GFemElement extends ParametricElement {

  private ParametricElement elm;

  private HashMap<String, ArrayList<Degeneration>> cracksIntegrationPoints = new HashMap<String, ArrayList<Degeneration>>();

  private static final long serialVersionUID = 1L;

  /**
   * The key talking for do values interpolation (load, restraints, ...) from element shape function.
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
   * The key informing how boundary from global element will transfer to local element. 0->don't transfer any
   * information 1->transfer original Dirichlet boundary 2->transfer original Neumann boundary 3->transfer Dirichlet
   * global answer 4->transfer Neumann global answer 5->transfer Dirichlet and Neumann global answer
   */
  public static final String BOUNDARY_INFORMATION = "BOUNDARY_INFORMATION";

  /**
   * The key informing in which step the element is been analysed. step 1-->global analysis step 2-->local analysis step
   * 3-->global analysis using local enrichment
   */
  public static final String STEP_GL = "STEP_GL";

  /**
   * The key informing what is the local name that the element is inside. null-->global element (no information about
   * local) something-->the name of the local model (which was informed in input file)
   */
  public static final String LOCAL_NAME = "LOCAL_NAME";

  /**
   * The key informing what local elements are twins with the slave local element. null-->global element (no information
   * about local) something-->twins elements
   */
  public static final String LOCAL_TWINS = "LOCAL_TWINS";

  /** DiscontinuityType. */
  private String discontinuityType;

  /**
   * Return the Internal Variables in a provided point.
   * @param dg The Degeneration located in the point.
   * @return The IVector containing the Internal Variables in a provided point
   */
  public IVector getPointInternalVariables(Degeneration dg) {
    double[] a = dg.getRepresentation().getNaturalcoords().toDouble();
    IVector displ = new IVector(this.getStateVariables());
    IMatrix t = elm.getAnalysisModel().getTransformationMatrix(((EnrichedShape) elm.getShape()).getDerivedShapeFunction(a, this), this.getCartesianNodalCoordsMatrix());
    IMatrix matrixB;
    IMatrix dG = ((EnrichedShape) this.getShape()).getDerivedShapeFunction(a, this);
    matrixB = ((GFemAnalysisModel) this.getAnalysisModel()).getInternalVariablesOperator(dG, elm.getShape().getSecondDerivedShapeFunction(a, this.getCartesianNodalCoordsMatrix()),
        ((EnrichedShape) this.getShape()).getShapeFunction(a, this), this.getCartesianNodalCoordsMatrix());
    matrixB = dg.internalVariableOperatorModifier(matrixB);
    return (matrixB.mul(t.mul(displ)));
  }

  /**
   * Return the Internal Variables in a provided point.
   * @param a The array containing the tree natural coordinates of the point.
   * @return iv The IVector containing the internal variables in a provided point
   */
  public IVector getPointInternalVariables(double[] a) {
    IMatrix c = this.getCartesianNodalCoordsMatrix();

    IMatrix t = new IMatrix(this.getNumberOfDegreesOfFreedom(), this.getNumberOfDegreesOfFreedom());
    t.setIdentity();

    IMatrix matrixB;
    IMatrix dG = ((EnrichedShape) this.getShape()).getDerivedShapeFunction(a, this);
    IMatrix d2 = this.getShape().getSecondDerivedShapeFunction(a, c);
    IMatrix n = ((EnrichedShape) this.getShape()).getShapeFunction(a, this);
    matrixB = ((GFemAnalysisModel) this.getAnalysisModel()).getInternalVariablesOperator(dG, d2, n, c);
    matrixB = this.getDegenerations().get(0).internalVariableOperatorModifier(matrixB);

    IVector displ = new IVector(this.getStateVariables());
    return (matrixB.mul(t.mul(displ)));
  }

  /**
   * Return the Internal Variables in a provided point.
   * @param a The array containing the tree natural coordinates of the point (GlobalElement).
   * @param e ElementSon where parameter a can be found.
   * @return iv The IVector containing the internal variables in a provided point
   */
  public IVector getPointInternalVariables(double[] a, Element e) {
    IMatrix c = this.getCartesianNodalCoordsMatrix();

    IMatrix t = new IMatrix(this.getNumberOfDegreesOfFreedom(), this.getNumberOfDegreesOfFreedom());
    t.setIdentity();

    // a no elemento filho
    // a em coord global
    IMatrix cN = this.getLocalCartesianNodalCoordsMatrix();
    Shape originalShape = ((EnrichedShape) this.getShape()).getOriginalShape();
    IVector originalShapeFunction = originalShape.getShapeFunction(a, cN);
    IVector locFatherInGlobal = new IVector(cN.getNumCol());
    locFatherInGlobal.mul(originalShapeFunction, cN);

    // --/--passndo a coordenada g do global para o local
    double[] b = e.getNaturalCoords(new IPoint3d(locFatherInGlobal.getElement(0), locFatherInGlobal.getElement(1))).getCoords();
    // --/--

    IMatrix matrixB;
    IMatrix dG = ((EnrichedShape) e.getShape()).getDerivedShapeFunction(b, e);
    IMatrix d2 = e.getShape().getSecondDerivedShapeFunction(b, c);
    IMatrix n = ((EnrichedShape) e.getShape()).getShapeFunction(b, e);
    matrixB = ((GFemAnalysisModel) e.getAnalysisModel()).getInternalVariablesOperator(dG, d2, n, c);
    matrixB = e.getDegenerations().get(0).internalVariableOperatorModifier(matrixB);

    IVector displ = new IVector(this.getStateVariables());
    return (matrixB.mul(t.mul(displ)));
  }

  /**
   * Return the IMatrix containing the Extrapolated Internal Variables in all element nodes. This method places all
   * Extrapolated Internal Variables at each node in one column of output matrix.
   * @param key The key of the internal values of the element (ex: strains -> Key = IVAR, stresses -> Key = DIVAR).
   * @param nRow number of values
   * @param nCols number of integration points
   * @param isNormalized indicates if the extrapolated values are normalized
   * @param supValue superior value of normalization
   * @param infValue inferior value of normalization
   * @return nodalInternalVar The Extrapolated Internal Variables in all element nodes.
   */
  public IMatrix getExtrapolatedValues(String key, int nRow, int nCols, boolean isNormalized, double supValue, double infValue) {
    ArrayList<INaturalCoords> coords = new ArrayList<INaturalCoords>();
    IMatrix allValues = new IMatrix(nRow, nCols);
    for (int i = 0; i < nCols; i++) {
      Degeneration dg = (this.elm.getDegenerations().get(i));
      coords.add(dg.getRepresentation().getNaturalcoords());
      IVector iv = (IVector) dg.getRepresentation().getConstitutiveVariables().get(key);
      // IVector iv = getPointInternalVariables(dg);
      for (int j = 0; j < iv.getSize(); j++) {
        allValues.setElement(j, i, iv.getElement(j));
      }
    }

    IMatrix values = new IMatrix(nRow, this.elm.getIncidence().size());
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
   * Return the nodal state variable of this Element.
   * @return state variables array
   */
  public double[] getStateVariables() {
    double[] elmNodeStateVariables = new double[(this.getNumberOfDegreesOfFreedom())];
    ListIterator<ElementNode> nodes = elm.getIncidence().listIterator();
    int j = 0;
    while (nodes.hasNext()) {
      int k = 0;
      ElementNode node = nodes.next();
      // PointValues pv = node.getNodeValues(Node.DOF_LABELS);
      PointValues dofLabels = node.getNode().getNodeValues(Node.DOF_LABELS);
      int nDof = dofLabels.getSize();
      for (int i = 0; i < nDof; i++) {
        if (nDof == elm.getGlobalAnalysisModel().getNumberOfDof(1)) {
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
   * Return the Internal Variables in a provided point.
   * @param a The array containing the tree natural coordinates of the point.
   * @param e element.
   * @return iv The IVector containing the internal variables in a provided point
   * @throws Exception e.
   */
  public IVector getPointDualInternalVariables(double[] a, Element e) throws Exception {
    IMatrix c = this.getCartesianNodalCoordsMatrix();

    IMatrix t = new IMatrix(this.getNumberOfDegreesOfFreedom(), this.getNumberOfDegreesOfFreedom());
    t.setIdentity();

    // a no elemento filho
    // a em coord global
    IMatrix cN = this.getLocalCartesianNodalCoordsMatrix();
    Shape originalShape = ((EnrichedShape) this.getShape()).getOriginalShape();
    IVector originalShapeFunction = originalShape.getShapeFunction(a, cN);
    IVector locFatherInGlobal = new IVector(cN.getNumCol());
    locFatherInGlobal.mul(originalShapeFunction, cN);

    // --/--passndo a coordenada g do global para o local
    double[] b = e.getNaturalCoords(new IPoint3d(locFatherInGlobal.getElement(0), locFatherInGlobal.getElement(1))).getCoords();
    // --/--

    IMatrix matrixB;
    IMatrix dG = ((EnrichedShape) e.getShape()).getDerivedShapeFunction(b, e);
    IMatrix d2 = e.getShape().getSecondDerivedShapeFunction(b, c);
    IMatrix n = ((EnrichedShape) e.getShape()).getShapeFunction(b, e);
    matrixB = ((GFemAnalysisModel) e.getAnalysisModel()).getInternalVariablesOperator(dG, d2, n, c);
    matrixB = e.getDegenerations().get(0).internalVariableOperatorModifier(matrixB);

    IVector displ = new IVector(this.getStateVariables());
    IVector strain = matrixB.mul(t.mul(displ));
    IVector dualVariable = e.getDegenerations().get(0).mountDualInternalVariableVector(strain);

    return dualVariable;
  }

  /**
   * Return the Stresses in a provided point.
   * @param a The array containing the tree natural coordinates of point.
   * @return sigma The IVector containing the dual internal variables in a provided point
   * @throws Exception An Exception can be thrown
   */
  public IVector getPointDualInternalVariables(double[] a) throws Exception {
    return this.getDegenerations().get(0).mountDualInternalVariableVector(this.getPointInternalVariables(a));
  }

  /**
   * Return the traction in a provided point.
   * @param a The array containing the tree natural coordinates of point.
   * @param directionVector direction.
   * @return sigma The IVector containing the dual internal variables in a provided point
   */
  public IVector getPointTraction(double[] a, IVector directionVector) {

    // dualInternalVariable
    IVector dualVariable = new IVector(3);
    try {
      IVector strain = this.getPointInternalVariables(a);
      dualVariable = this.getDegenerations().get(0).mountDualInternalVariableVector(strain);
    } catch (Exception e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
    } // only for linear case

    // mounting stress tensor
    IMatrix stressTensor = new IMatrix(2, 2);
    stressTensor.setElement(0, 0, dualVariable.getElement(0)); // sigmaxx
    stressTensor.setElement(0, 1, dualVariable.getElement(2)); // tauxy
    stressTensor.setElement(1, 0, dualVariable.getElement(2)); // tauxy
    stressTensor.setElement(1, 1, dualVariable.getElement(1)); // sigmayy

    // calculing traction vector
    IVector traction = new IVector(2);
    traction.mul(directionVector, stressTensor);

    return traction;
  }

  /**
   * Return the IMatrix containing the Internal Variables in all element nodes. This method places all Internal
   * Variables at each node in one column of output matrix. This method was modified from original because for Gfem
   * process is necessary add new parameters (incidence and naturalCoords in Global coords)
   * @return nodalInternalVar The Internal Variables in all element nodes.
   */
  public IMatrix getNodalPointInternalVariables() {
    IMatrix natCoords = this.getShape().getNaturalNodalCoords();
    IMatrix nodalInternalVar = new IMatrix(this.getAnalysisModel().getNumberOfInternalVariables(), natCoords.getNumCol());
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
   * Return the IMatrix containing the Internal Variables in all element nodes. This method places all Internal
   * Variables at each node in one column of output matrix.
   * @return nodalInternalVar The Internal Variables in all element nodes.
   * @throws Exception An Exception can be thrown
   */
  public IMatrix getNodalPointDualInternalVariables() throws Exception {
    IMatrix natCoords = this.getShape().getNaturalNodalCoords();
    IMatrix nodalDualInternalVar = new IMatrix(this.getAnalysisModel().getNumberOfDualInternalVariables(), natCoords.getNumCol());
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

  @Override
  public void setParametricElm(Element elm) {
    this.elm = ((ParametricElement) elm);
  }

  @Override
  public Element getParametricElm() {
    return this.elm;
  }

  /**
   * Returns the label of this Element.
   * @return The label of this Element.
   */
  public String getLabel() {
    return (this.elm.getLabel());
  }

  /**
   * Sets the label of this Element.
   * @param a The label of this Element.
   */
  public void setLabel(String a) {
    this.elm.setLabel(a);
  }

  /**
   * Returns the AnalysisModel of this Element.
   * @return The AnalysisModel of this Element.
   */
  public AnalysisModel getAnalysisModel() {
    return (this.elm.getAnalysisModel());
  }

  /**
   * Sets the AnalysisModel of this Element.
   * @param a The AnalysisModel of this Element.
   */
  public void setAnalysisModel(AnalysisModel a) {
    this.elm.setAnalysisModel(a);
  }

  /**
   * Returns the constitutiveModel of this Element.
   * @return Returns the constitutiveModel.
   */
  public ConstitutiveModel getConstitutiveModel() {
    return this.elm.getConstitutiveModel();
  }

  /**
   * Sets the constitutiveModel of this Element.
   * @param constitutiveModel The constitutiveModel to set.
   */
  public void setConstitutiveModel(ConstitutiveModel constitutiveModel) {
    this.elm.setConstitutiveModel(constitutiveModel);
  }

  /**
   * Returns the Shape of this Element.
   * @return The Shape of this Element.
   */
  public Shape getShape() {
    return this.elm.getShape();
  }

  /**
   * Sets the Shape of this Element.
   * @param a The Shape of this Element.
   */
  public void setShape(Shape a) {
    this.elm.setShape(a);
  }

  /**
   * Gets the problem driver of this element.
   * @return Returns the problem driver of this element.
   */
  public ProblemDriver getMyProblemDriver() {
    return this.elm.getMyProblemDriver();
  }

  /**
   * Sets the problem driver of this element.
   * @param myProblemDriver The ProblemDriver to set.
   */
  public void setMyProblemDriver(ProblemDriver myProblemDriver) {
    this.elm.setMyProblemDriver(myProblemDriver);
  }

  /**
   * Returns the incidence of this Element.
   * @return The incidence of this Element.
   */
  public ArrayList<ElementNode> getIncidence() {
    return this.elm.getIncidence();
  }

  /**
   * Sets the incidence of this Element.
   * @param a The incidence of this Element.
   */
  public void setIncidence(ArrayList<ElementNode> a) {
    this.elm.setIncidence(a);
  }

  /**
   * Returns the Node in the specified position of the incidence of this Element.
   * @param a The position of the desired Node in the incidence.
   * @return The Node in the specified position of the incidence of this Element.
   */
  public ElementNode getNode(int a) {
    return (this.elm.getNode(a));
  }

  /**
   * Returns the Node with the specified label.
   * @param a The label of the desired Node.
   * @return The Node with the specified label.
   */
  public ElementNode getNode(String a) {
    return this.elm.getNode(a);
  }

  /**
   * Sets the node to this Element.
   * @param a A Node a in a specified position b.
   * @param b The position of the Node in the incidence.
   */
  public void setNode(ElementNode a, int b) {
    this.elm.setNode(a, b);
  }

  /**
   * Adds the specified Node to the incidence.
   * @param a The Node to be added to the incidence.
   */
  public void addNode(Node a) {
    this.elm.addNode(a);
  }

  /**
   * Returns the degeneration list of this Element.
   * @return The degeneration list of this Element.
   */
  public ArrayList<Degeneration> getDegenerations() {
    return (this.elm.getDegenerations());
  }

  /**
   * Returns the degeneration with the specified label.
   * @param label The specified label.
   * @return The degeneration with the specified label.
   */
  public Degeneration getDegeneration(String label) {
    return this.elm.getDegeneration(label);
  }

  /**
   * Initiates this element.
   */
  public void init() {

    int[] integrationOrder = this.elm.getIntegrationOrder();

    // initializing integration order
    this.initIntegrationOrder();

    // creating correct number of degenerations
    int dgNumber = integrationOrder[0];
    if (integrationOrder[1] != 0) {
      dgNumber = dgNumber * integrationOrder[1];
    }
    if (integrationOrder[2] != 0) {
      dgNumber = dgNumber * integrationOrder[2];
    }
    
    if (this.getElementValues().containsKey("SurfaceDiscontinuityByGfem")) { //if the element belongs to a SurfaceDiscontinuityByGfem analysis, initiates it
      if ((boolean)this.getElementValues("SurfaceDiscontinuityByGfem") == true) {
        if (this.elm.getDegenerations().isEmpty()) {
          for (int i = 1; i < dgNumber; i++) {
            this.addDegeneration(this.getDegenerations().get(0));
          }
          this.initDegenerations();
        }
      }
    } else { // default initiation
      for (int i = 1; i < dgNumber; i++) {
        this.addDegeneration(this.getDegenerations().get(0));
      }
      this.initDegenerations();
    }
    
    this.elm.setIntegrationOrder(integrationOrder);

    ListIterator<Degeneration> dgs = this.elm.getDegenerations().listIterator();
    while (dgs.hasNext()) {
      Degeneration dgn = dgs.next();
      dgn.init();
    }
    this.setDofLabels();
    this.setElementGlobalIndexes();
    this.setProblemDriver();

    // setting local elements
    ArrayList<Element> localElements = new ArrayList<Element>();
    localElements.add(this);
    this.setElementValues("LOCAL_ELEMENTS", localElements);

  }
  
  /**
   * Inits this element. TEST!!!
   */
  /*public void init() {

    int[] integrationOrder = this.elm.getIntegrationOrder();

    // initializing integration order
    this.initIntegrationOrder();

    // creating correct number of degenerations
    int dgNumber = integrationOrder[0];
    if (integrationOrder[1] != 0) {
      dgNumber = dgNumber * integrationOrder[1];
    }
    if (integrationOrder[2] != 0) {
      dgNumber = dgNumber * integrationOrder[2];
    }
    this.elm.setIntegrationOrder(integrationOrder);
    
    if (this.elm.getDegenerations().isEmpty()) {
      for (int i = 1; i < dgNumber; i++) {
        this.addDegeneration(this.getDegenerations().get(0));
      }
      this.initDegenerations();
    }

    ListIterator<Degeneration> dgs = this.elm.getDegenerations().listIterator();
    while (dgs.hasNext()) {
      Degeneration dgn = dgs.next();
      dgn.init();
    }
    this.setDofLabels();
    this.setElementGlobalIndexes();
    this.setProblemDriver();

    // setting local elements
    ArrayList<Element> localElements = new ArrayList<Element>();
    localElements.add(this);
    this.setElementValues("LOCAL_ELEMENTS", localElements);

  }*/

  /**
   * Assigns initial state.
   */
  public void assignInitialState() {
    this.elm.assignInitialState();
  }

  /**
   * Returns the matrix A of this Element in the global coords.
   * @return The matrix A of this Element in the global coords.
   */
  public IMatrix getA() {
    return this.getProblemDriver().getA(this);
  }

  /**
   * Returns the matrix B of this Element in the global coords.
   * @return The matrix B of this Element in the global coords.
   */
  public IMatrix getB() {
    return this.getProblemDriver().getB(this);
  }

  /**
   * Returns the matrix C of this Element in the global coords.
   * @return The matrix C of this Element in the global coords.
   * @throws Exception An Exception can be thrown
   */
  public IMatrix getC() throws Exception {
    return this.getProblemDriver().getC(this);
  }

  /**
   * Returns the vector E of this Element in the global coords.
   * @return The vector E of this Element in the global coords.
   */
  public IVector getE() {
    return this.getProblemDriver().getE(this);
  }

  /**
   * Returns the vector F of this Element in the global coords.
   * @return The vector F of this Element in the global coords.
   * @throws Exception An Exception can be thrown
   */
  public IVector getF() throws Exception {
    return this.getProblemDriver().getF(this);
  }
  
  /**
   * Returns the cohesive vector F of this Element in the global coords.
   * @return The cohesive vector F of this Element in the global coords.
   * @throws Exception An Exception can be thrown
   */
  public IVector getCohesiveF() throws Exception {
    return this.getProblemDriver().getCohesiveF(this);
  }
  
  public double getIntegralOverSurface() {
    double area = 0;
    try {
      area = ((GFemPhysicallyNonLinearForCohesiveCrackSurface)this.getProblemDriver()).getIntegralOverSurface(this);
    } catch (Exception e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
    }
    return area;
  }

  /**
   * Returns the incremental form of matrix A of this Element in the global coords.
   * @return The incremental form of matrix A of this Element in the global coords.
   */
  public IMatrix getIncrementalA() {
    return this.getProblemDriver().getIncrementalA(this);
  }

  /**
   * Returns the incremental form of matrix B of this Element in the global coords.
   * @return The incremental form of matrix B of this Element in the global coords.
   */
  public IMatrix getIncrementalB() {
    return this.elm.getIncrementalB();
  }

  /**
   * Returns the incremental form of matrix C of this Element in the global coords.
   * @return The incremental form of matrix C of this Element in the global coords.
   * @throws Exception An Exception can be thrown
   */
  public IMatrix getIncrementalC() throws Exception {
    return this.elm.getProblemDriver().getIncrementalC(this);
  }
  
  /**
   * Returns the cohesive incremental form of matrix C of this Element in the global coords.
   * @return The cohesive incremental form of matrix C of this Element in the global coords.
   * @throws Exception An Exception can be thrown
   */
  public IMatrix getCohesiveIncrementalC() throws Exception {
    return this.elm.getProblemDriver().getCohesiveIncrementalC(this);
  }

  /**
   * Returns the total form of matrix A of this Element in the global coords.
   * @return The total form of matrix A of this Element in the global coords.
   */
  public IMatrix getTotalA() {
    return this.elm.getProblemDriver().getTotalA(this);
  }

  /**
   * Returns the total form of matrix B of this Element in the global coords.
   * @return The total form of matrix B of this Element in the global coords.
   */
  public IMatrix getTotalB() {
    return this.elm.getProblemDriver().getTotalB(this);
  }

  /**
   * Returns the total form of matrix C of this Element in the global coords.
   * @return The total form of matrix C of this Element in the global coords.
   * @throws Exception An Exception can be thrown
   */
  public IMatrix getTotalC() throws Exception {
    return this.elm.getProblemDriver().getTotalC(this);
  }

  /**
   * Return the number of degress of freedom of this Element.
   * @return The number of degrees of freedom.
   */
  public int getNumberOfDegreesOfFreedom() {
    ListIterator<ElementNode> nds = this.getIncidence().listIterator();
    int ndf = 0;
    while (nds.hasNext()) {
      Node node = (Node) nds.next();
      ndf += node.getNumberOfDegreesOfFreedom();
    }
    return ndf;
  }

  /**
   * Return the number of enriched degrees of freedom of this Element.
   * @return The number of degrees of freedom.
   */
  public int getNumberOfEnrichedDof() {
    return this.elm.getNumberOfEnrichedDof();
  }

  /**
   * Returns the cartesian nodal coordinates matrix of this Element.
   * @return The cartesian nodal coordinates matrix.
   */
  public IMatrix getCartesianNodalCoordsMatrix() {
    return this.elm.getCartesianNodalCoordsMatrix();
  }

  /**
   * Returns the cartesian nodal coordinates matrix of this Element.
   * @return The cartesian nodal coordinates matrix.
   */
  public IMatrix getLocalCartesianNodalCoordsMatrix() {
    return this.elm.getLocalCartesianNodalCoordsMatrix();
  }

  /**
   * Returns the cartesian nodal coordinates matrix of this Element.
   * @return The cartesian nodal coordinates matrix.
   */
  public IMatrix getGlobalCartesianNodalCoordsMatrix() {
    return this.elm.getGlobalCartesianNodalCoordsMatrix();
  }

  /**
   * Returns the cartesian nodal coordinates vector of this Element.
   * @return The cartesian nodal coordinates vector.
   */
  public IVector getCartesianNodalCoordsVector() {
    return this.elm.getCartesianNodalCoordsVector();
  }

  /**
   * Returns the updated cartesian nodal coordinates matrix of this Element.
   * @return The updated cartesian nodal coordinates matrix.
   */
  public IMatrix getUpdatedCartesianNodalCoordsMatrix() {
    return this.elm.getUpdatedCartesianNodalCoordsMatrix();
  }

  /**
   * Returns the cartesian nodal coordinates vector of this Element.
   * @return The cartesian nodal coordinates vector.
   */
  public IVector getUpdatedCartesianNodalCoordsVector() {
    return this.elm.getUpdatedCartesianNodalCoordsVector();
  }

  /**
   * Returns the cartesian nodal displacements matrix of this Element.
   * @return The cartesian nodal displacements matrix.
   */
  public IMatrix getCartesianNodalDisplacementsMatrix() {
    return this.getCartesianNodalDisplacementsMatrix();
  }

  /**
   * Returns the cartesian nodal displacements vector of this Element.
   * @return The cartesian nodal displacements vector.
   */
  public IVector getCartesianNodalDisplacementsVector() {
    return this.elm.getCartesianNodalDisplacementsVector();
  }

  /**
   * Sets DOF labels.
   */
  public void setDofLabels() {
    ArrayList<StringPointValues> nodalDoflabels = this.getAnalysisModel().getDofLabels(this.elm.getIncidence().size());
    ListIterator<ElementNode> nodes = this.elm.getIncidence().listIterator();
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
        } else { // gfem
          this.getNode(i).init(oldDofs); // gfem
        }
      }
      i++;
    }
  }

  /**
   * Return the IVector containing the cartesian coordinates of a point.
   * @param point The natural coordinates of the point.
   * @return The IVector containing the cartesian coordinates of a point.
   */
  public IVector getCartesianPointCoords(double[] point) {
    return this.elm.getCartesianPointCoords(point);
  }

  /**
   * Return the Almansi Internal Variables in a provided point.
   * @param dg The Degeneration located in the point.
   * @return The IVector containing the Almansi Internal Variables in a provided point
   */
  public IVector getPointAlmansiInternalVariables(Degeneration dg) {
    return this.elm.getPointAlmansiInternalVariables(dg);
  }

  /**
   * Return the Green Internal Variables in a provided point.
   * @param dg The Degeneration located in the point.
   * @return The IVector containing the Gree Internal Variables in a provided point
   */
  public IVector getPointGreenInternalVariables(Degeneration dg) {
    return this.elm.getPointGreenInternalVariables(dg);
  }

  /**
   * Return the Internal Variables in a provided degeneration.
   * @param dg The degeneration.
   * @return The IVector containing the InternalVariables in a provided degeneration
   */
  public IVector getDegenerationInternalVariables(Degeneration dg) {
    return this.elm.getDegenerationInternalVariables(dg);
  }

  /**
   * Return the Internal Variables in a provided material point of a degeneration.
   * @param dg The degeneration.
   * @param mplabel The material point label.
   * @param mp The material point label.
   * @return The IVector containing the InternalVariables in a provided material point of a degeneration.
   */
  public IVector getMpInternalVariables(Degeneration dg, String mplabel, MaterialPoint mp) {
    return this.elm.getMpInternalVariables(dg, mplabel, mp);
  }

  /**
   * Return the Internal Variables in a provided material point of a degeneration.
   * @param dg The degeneration.
   * @param mplabel The material point label.
   * @return The IVector containing the InternalVariables in a provided material point of a degeneration.
   */
  public IVector getMpInternalVariables(Degeneration dg, String mplabel) {
    return this.elm.getMpInternalVariables(dg, mplabel);
  }

  /**
   * Return the Dual Internal Variables in a provided material point of a degeneration.
   * @param dg The degeneration.
   * @param mplabel The material point label.
   * @return sigma The IVector containing the DualInternalVariables in a provided material point of a degeneration.
   * @throws Exception An Exception can be thrown
   */
  public IVector getMpDualInternalVariables(Degeneration dg, String mplabel) throws Exception {
    return this.elm.getMpDualInternalVariables(dg, mplabel);
  }

  @Override
  public IVector getMpDualInternalVariables(Degeneration dg, String mpLabel, MaterialPoint mp) throws Exception {
    return this.elm.getMpDualInternalVariables(dg, mpLabel, mp);
  }

  /**
   * The method returns the elementValues.
   * @return Returns The elementValues.
   */
  public HashMap<String, Object> getElementValues() {
    return this.elm.getElementValues();
  }

  /**
   * Returns the element point values.
   * @param key The key of the point values.
   * @return The node point values.
   */
  public Object getElementValues(String key) {
    return this.elm.getElementValues(key);
  }

  /**
   * The method set the field elementValues from the parameter elementValues.
   * @param elementValues The elementValues to set.
   */
  public void setElementValues(HashMap<String, Object> elementValues) {
    this.elm.setElementValues(elementValues);
  }

  /**
   * Sets an object at a key of Element Values.
   * @param key The key to set the object.
   * @param obj The object to set.
   */
  public void setElementValues(String key, Object obj) {
    this.elm.setElementValues(key, obj);
  }

  /**
   * Returns true if the element has the values for the key.
   * @param key The key of the values.
   * @return True if the element has the values for the key.
   */
  public boolean elementValuesContainsKey(String key) {
    return this.elm.elementValuesContainsKey(key);
  }

  /**
   * Returns the given point in natural coordinates.
   * @param aPoint The XYZ coordinates of the point.
   * @return natCoord The natural coordinates of the point.
   */
  public IPoint3d getNaturalCoords(IPoint3d aPoint) {
    return this.elm.getNaturalCoords(aPoint);
  }

  /**
   * Returns the problemDriver.
   * @return the problemDriver
   */
  public ProblemDriver getProblemDriver() {
    return this.elm.getProblemDriver();
  }

  /**
   * Sets the problemDriver.
   * @param problemDriver the problemDriver to set
   */
  public void setProblemDriver(ProblemDriver problemDriver) {
    this.elm.setProblemDriver(problemDriver);
  }

  /**
   * Sets the problem driver.
   */
  public void setProblemDriver() {
    this.elm.setProblemDriver();
    // Shape oldShape = this.getShape(); //store the old shape
    // Shape newShape = new EnrichedShape(); //make the new shape (now the
    // shape is enriched)
    // newShape.setOriginalShape(oldShape); //store the old shape into the
    // enrichedShape (will be important to construct the shapeFuction)
    // this.elm.setShape(newShape); //now the shape is enriched too
  }

  /**
   * Tells the element that the non-linear analysis iteration has ended. Then, the element makes what he is supposed to
   * do (default: does nothing).<br>
   * Used in FrameElement non-linear analysis.
   */
  public void setIterationEnd() {
  }

  /**
   * Returns the globalAnalysisModel.
   * @return the globalAnalysisModel
   */
  public AnalysisModel getGlobalAnalysisModel() {
    return this.elm.getGlobalAnalysisModel();
  }

  /**
   * Sets the globalAnalysisModel.
   * @param globalAnalysisModel the globalAnalysisModel to set
   */
  public void setGlobalAnalysisModel(AnalysisModel globalAnalysisModel) {
    this.elm.setGlobalAnalysisModel(globalAnalysisModel);
  }

  /**
   * Sets the dof indexes in the element according with global analysis model.<br>
   * Method must be called after the method init() of the element.
   */
  public void setElementGlobalIndexes() {
    this.elm.setElementGlobalIndexes();
  }

  /**
   * Generates a list of the elements that combine with a given analysis model.
   * @param am The given analysis model
   * @return An array with the elements that combine with the given analysis model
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
   * Creates a instance of Element according with its label.
   * @param s The string label of the Element to be created
   * @return A instance of Element according with its label
   */
  public static Element createInstance(String s) {
    ArrayList<Element> all = Element.getInstanciables();
    for (int i = 0; i < all.size(); i++) {
      Element e = all.get(i);
      if (e.getLabel().equals(s.trim())) {
        return e;
      }
    }
    return null;
  }

  /**
   * Returns the local stiffness.
   * @return localStifness
   */
  public IMatrix getLocalStiffness() {
    return this.elm.getLocalStiffness();
  }

  @Override
  public void addDegeneration(Degeneration dg) {
    this.elm.addDegeneration(dg);
  }

  @Override
  public IVector extrapolatesToNodes(ArrayList<INaturalCoords> a, ArrayList<Double> d) {
    return this.elm.extrapolatesToNodes(a, d);
  }

  @Override
  public double getElmCoefficient() {
    return this.elm.getElmCoefficient();
  }

  @Override
  public void initDegenerations() {
    this.elm.initDegenerations();
  }

  @Override
  public boolean isCombinable(AnalysisModel a) {
    return this.elm.isCombinable(a);
  }

  @Override
  public void update() {
    this.elm.update();

    ArrayList<String> keys = new ArrayList<String>();
    keys.addAll(cracksIntegrationPoints.keySet());
    for (int i = 0; i < keys.size(); i++) {
      ListIterator<Degeneration> mps = cracksIntegrationPoints.get(keys.get(i)).listIterator();
      while (mps.hasNext()) {
        Degeneration degeneration = mps.next();
        degeneration.update();
      }
    }
  }

  /**
   * Inits the integration order of this element with the default integration order informed by the shape. If another
   * integration order was previously informed, as to reduce it, this method does nothing.
   */
  private void initIntegrationOrder() {
    int[] integrationOrder = this.elm.getIntegrationOrder();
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

  /**
   * Gets the integration order of this element.
   * @return Returns the integration order of this element.
   */
  public int[] getIntegrationOrder() {
    return this.elm.getIntegrationOrder();
  }

  /**
   * Sets the integration order of this element.
   * @param io The IntegrationOrder to set.
   */
  public void setIntegrationOrder(int[] io) {
    this.elm.setIntegrationOrder(io);
  }

  /**
   * Getting penalty factor part from C Matrix.
   * @return penalty factor part from C Matrix
   * @throws Exception An Exception can be thrown
   */
  public IMatrix getCpm() throws Exception {
    return this.elm.getProblemDriver().getCpm(this);
  }

  /**
   * Getting penalty factor part from C Matrix.
   * @return penalty factor part from C Matrix
   * @throws Exception An Exception can be thrown
   */
  public IMatrix getCpmCauchy() throws Exception {
    return this.elm.getProblemDriver().getCpmCauchy(this);
  }

  /**
   * Getting penalty factor part from E (related with restraint, so Rpm) Matrix.
   * @return penalty factor part from e matrix
   */
  public IVector getRpm() {
    return this.elm.getProblemDriver().getRpm(this);
  }

  /**
   * Getting penalty factor part from E (related with restraint, so Rpm) Matrix.
   * @return penalty factor part from e matrix
   */
  public IVector getRpmCauchy() {
    return this.elm.getProblemDriver().getRpmCauchy(this);
  }

  /**
   * getElm.
   * @return element.
   */
  public ParametricElement getElm() {
    return elm;
  }

  /**
   * setElm.
   * @param elm element.
   */
  public void setElm(ParametricElement elm) {
    this.elm = elm;
  }

  /**
   * Verify if the element contains some node with Global Local Enrichment.
   * @return if exist some node with Global Local enrichment returns true
   */
  public boolean isEnrichedAsGlobalLocal() {
    boolean isEnriched = false;
    for (int i = 0; i < this.getIncidence().size(); i++) {
      for (int j = 0; j < this.getIncidence().get(i).getNode().getArrayNodeValues("ENRICHMENT_TYPE").size(); j++) {
        if (this.getIncidence().get(i).getNode().getArrayNodeValues("ENRICHMENT_TYPE").get(j) instanceof GlobalLocalEnrichment) {
          isEnriched = true;
        }
      }
    }
    return isEnriched;
  }

  /**
   * Verify if the element contains some node with Global Local Enrichment.
   * @return if exist some node with Global Local enrichment returns true
   */
  public ArrayList<ElementNode> getNodesWithGlEnrichment() {
    ArrayList<ElementNode> nodesEnriched = new ArrayList<ElementNode>();
    for (int i = 0; i < this.getIncidence().size(); i++) {
      for (int j = 0; j < this.getIncidence().get(i).getNode().getArrayNodeValues("ENRICHMENT_TYPE").size(); j++) {
        if (this.getIncidence().get(i).getNode().getArrayNodeValues("ENRICHMENT_TYPE").get(j) instanceof GlobalLocalEnrichment) {
          nodesEnriched.add(this.getIncidence().get(i));
        }
      }
    }
    return nodesEnriched;
  }

  /**
   * Verifies if the element is in step 3 from Global Local Analysis.
   * @return true = element in step 3, false = element in step 1 or 2.
   */
  public boolean isStep3() {
    boolean answer = false;
    if ((this.elementValuesContainsKey("GLOBAL_ELEMENT"))) {
      if (((GFemElement) this.getElementValues("GLOBAL_ELEMENT")).elementValuesContainsKey("STEP_GL")) {
        int step = ((Integer) ((GFemElement) this.getElementValues("GLOBAL_ELEMENT")).getElementValues("STEP_GL"));
        if (step == 3) {
          answer = true;
        }
      }
    }
    return answer;
  }

  @Override
  public void setListOfSegments(List<Segment> listOfSegments) {
    // TODO Auto-generated method stub

  }

  /**
   * Returns the cracksIntegrationPoints.
   * @return the cracksIntegrationPoints
   */
  public HashMap<String, ArrayList<Degeneration>> getCracksIntegrationPoints() {
    return cracksIntegrationPoints;
  }

  /**
   * Returns the normal and tangential displacements associated with separation of the surfaces of the crack in analysis
   * at provided point. Note: The normal and tangential displacements are computed in a local system coordinates
   * relative to normal and tangential direction, respectively, of the crack surface.
   * @param p The provided point, in local coordinates of this element, located at crack line domain.
   * @param crackLabel The label of the crack in analysis.
   * @return The normal and tangential displacements associated with separation of the surfaces of the analyzed crack at
   *         provided point.
   */
  public IVector getCrackOpening(double[] p, String crackLabel, String discontinuityType) {
    IMatrix cN = this.getCartesianNodalCoordsMatrix();
    IMatrix localDerivates = ((EnrichedShape) this.getShape()).getOriginalShape().getDerivedShapeFunction(p, cN);
    IVector shape = ((EnrichedShape) this.getShape()).getOriginalShape().getShapeFunction(p, cN);
    IMatrix n = this.getAnalysisModel().getStateVariablesOperator(localDerivates, shape, cN);

    IVector crackDofs = new IVector(n.getNumCol());

    int dominion = this.getAnalysisModel().getDominion();

    PointValues dofLabels;
    PointValues degreesOfFreedom;
    for (int i = 0; i < this.getIncidence().size(); i++) {
      dofLabels = this.getIncidence().get(i).getNode().getNodeValues(Node.DOF_LABELS);
      degreesOfFreedom = this.getIncidence().get(i).getNode().getNodeValues(Node.STATE_VARIABLE);
      int k = 0;
      for (int j = 0; j < dofLabels.getSize(); j++) {
        if (dofLabels.getStringPointValue(j).contains("-" + crackLabel + "-")) {
          crackDofs.setElement(dominion * i + k, degreesOfFreedom.getDoublePointValue(j));
          k++;
        }
      }
    }

    final IVector globalDisplacements = n.mul(crackDofs);
    IPoint3d pIni = null;
    IPoint3d pFin = null;
    if (discontinuityType.equals("DiscontinuityByGFEM")) {
      pIni = (IPoint3d) this.getElementValues(crackLabel + "-" + DiscontinuityByGfem.ELM_FIRST_POINT);
      pFin = (IPoint3d) this.getElementValues(crackLabel + "-" + DiscontinuityByGfem.ELM_SECOND_POINT);
    } else if (discontinuityType.equals("crackgrowthByGFEM")) {
      pIni = (IPoint3d) this.getElementValues(crackLabel + "-" + CrackGrowthByGfem.ELM_FIRST_POINT);
      pFin = (IPoint3d) this.getElementValues(crackLabel + "-" + CrackGrowthByGfem.ELM_SECOND_POINT);
    }

    IVector crackOrientation = new IVector(new IPoint3d(pFin.getX() - pIni.getX(), pFin.getY() - pIni.getY(), pFin.getZ() - pIni.getZ()));
    double scale = 1.0 / crackOrientation.norm();
    crackOrientation.scale(scale);

    // The transformation matrix of the global system (XYZ) to the crack local
    // system (normal x tangential).
    IMatrix l = new IMatrix(dominion, dominion);
    if (dominion == 2) {
      double cos = crackOrientation.getElement(1);
      double sin = -crackOrientation.getElement(0);
      l.setElement(0, 0, cos);
      l.setElement(0, 1, sin);
      l.setElement(1, 0, -sin);
      l.setElement(1, 1, cos);
    } else {
      throw new UnsupportedOperationException("Operation not supported");
    }

    IVector localDisplacements = l.mul(globalDisplacements);

    return localDisplacements;
  }

  public String getDiscontinuityType() {
    return discontinuityType;
  }

  public void setDiscontinuityType(String discontinuityType) {
    this.discontinuityType = discontinuityType;
  }
  
  /**
   * Adds the provided list of new crack integration points to the existing key into the map of 
   * crack integration points. If the key doesn't exist, creates the key and put the provided
   * list of integration points into the map.
   * @param key the existing key into the map of crack integration points
   * @param newCrackIPs the provided list of new crack integration points
   */
  public void addCohesiveCrackSurfaceIntegrationPoints(String key, List<Degeneration> newCrackIPs) {
    /*if (this.cracksIntegrationPoints.containsKey(key)) {
      List<Degeneration> currentCrackIPs = this.cracksIntegrationPoints.get(key);
      List<Degeneration> updatedCrackIPs = new ArrayList<Degeneration>();
      updatedCrackIPs.addAll(currentCrackIPs);
      updatedCrackIPs.addAll(newCrackIPs);
      this.cracksIntegrationPoints.replace(key, (ArrayList<Degeneration>) updatedCrackIPs);
    } else {
      this.cracksIntegrationPoints.put(key, (ArrayList<Degeneration>) newCrackIPs);
    }*/
    this.cracksIntegrationPoints.put(key, (ArrayList<Degeneration>) newCrackIPs);
  }
  
  /**
   * Computes the global displacement jump vector at provided point on surface discontinuity using the GXFEM approximation.
   * The displacement jump is computed as the enriched part of displacement approximation. This method works only for discontinuities
   * pertaining to the class SurfaceDiscontinuityByGfem.
   * @param pointInLocalCoord The provided point on surface discontinuity (provided in local coordinates of this element).
   * @param r the radius, in local system of the crack tip, measured from the provided point to the crack tip.
   * @return The displacement jump vector at provided point.
   */
  public IVector getGlobalDisplacementJumpOnSurfaceDiscontinuity(IPoint3d pointInLocalCoord, double r) {
    IVector globalDisplacementJump = null;
    if (this.getDiscontinuityType().equals("SurfaceDiscontinuityByGfem")) {
      int pointIsAbove = 1;
      IMatrix shape = ((EnrichedShape3D) this.getShape()).getShapeFunction(pointInLocalCoord.getCoords(), this, pointIsAbove);
      IMatrix n = this.getAnalysisModel().getStateVariablesOperator(null, shape, null);
      IVector variables = new IVector(n.getNumCol());
      IVector continuousVariables = new IVector(variables.getSize());
      IVector discontinuousVariables = new IVector(variables.getSize());
      continuousVariables.zero();
      discontinuousVariables.zero();
      int cont = 0;
      for (int i = 0; i < this.getIncidence().size(); i++) {
        for (int j = 0; j < this.getIncidence().get(i).getNode().getNodeValues(Node.STATE_VARIABLE).getSize(); j++) {
          variables.addElement(cont, elm.getIncidence().get(i).getNode().getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(j));
          String dofLabel = this.getIncidence().get(i).getNode().getNodeValues(Node.DOF_LABELS).getStringPointValue(j);
          if (dofLabel.startsWith("D") || dofLabel.startsWith("Poly")) {
            continuousVariables.addElement(cont, elm.getIncidence().get(i).getNode().getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(j));
          } else if (dofLabel.startsWith("Branch") || dofLabel.startsWith("Sign")) {
            discontinuousVariables.addElement(cont, elm.getIncidence().get(i).getNode().getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(j));
          } 
          cont++;
        }
      }
      globalDisplacementJump = n.mul(discontinuousVariables);
    }
    return globalDisplacementJump;
  }
  
  /**
   * Computes the global displacement jump vector at provided point on surface discontinuity using the GXFEM approximation.
   * The displacement jump is computed as the enriched part of displacement approximation. This method works only for discontinuities
   * pertaining to the class SurfaceDiscontinuityByGfem.
   * @param pointInLocalCoord The provided point on surface discontinuity (provided in local coordinates of this element).
   * @param r the radius, in local system of the crack tip, measured from the provided point to the crack tip.
   * @return The displacement jump vector at provided point.
   */
  public IVector getGlobalDisplacementJumpOnSurfaceDiscontinuity2(IPoint3d pointInLocalCoord, double r) {
    IVector globalDisplacementJump = null;
    if (this.getDiscontinuityType().equals("SurfaceDiscontinuityByGfem")) {
      //IMatrix shapeOnCrack = ((EnrichedShape3D) this.getShape()).getShapeFunctionOnSurfaceDiscontinuity(pointInLocalCoord.getCoords(), this, r); 
      //IMatrix shapeOnCrack = ((EnrichedShape3D) this.getShape()).getShapeFunctionOnSurfaceDiscontinuity(pointInLocalCoord.getCoords(), this, (Integer) 1, r);
      IMatrix shapeOnCrack = ((EnrichedShape3D) this.getShape()).getShapeFunctionOnSurfaceDiscontinuityForDisplacementJump(pointInLocalCoord.getCoords(), this, (Integer) 1, r);
      IMatrix nOnCrack = this.getAnalysisModel().getStateVariablesOperator(null, shapeOnCrack, null);
      IVector discontinuousVariables = new IVector(nOnCrack.getNumCol());
      discontinuousVariables.zero();
      //IVector totalVariables = new IVector(nOnCrack.getNumCol());
      //totalVariables.zero();
      int cont = 0;
      for (int i = 0; i < this.getIncidence().size(); i++) {
        for (int j = 0; j < this.getIncidence().get(i).getNode().getNodeValues(Node.STATE_VARIABLE).getSize(); j++) {
          String dofLabel = this.getIncidence().get(i).getNode().getNodeValues(Node.DOF_LABELS).getStringPointValue(j);
          if (dofLabel.startsWith("Branch") || dofLabel.startsWith("Sign")) {
            discontinuousVariables.setElement(cont, elm.getIncidence().get(i).getNode().getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(j));
          }
          //totalVariables.setElement(cont, elm.getIncidence().get(i).getNode().getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(j));
          cont++;
        }
      }
      globalDisplacementJump = nOnCrack.mul(discontinuousVariables); 
      //globalDisplacementJump = nOnCrack.mul(totalVariables); 
    }
    return globalDisplacementJump;
  }
  
  /**
   * Computes the global displacement jump vector at provided point on surface discontinuity using the GXFEM approximation.
   * The displacement jump is computed as the enriched part of displacement approximation. This method works only for discontinuities
   * pertaining to the class SurfaceDiscontinuityByGfem.
   * @param pointInLocalCoord The provided point on surface discontinuity (provided in local coordinates of this element).
   * @param r the radius, in local system of the crack tip, measured from the provided point to the crack tip.
   * @return The displacement jump vector at provided point.
   */
  public IVector getGlobalDisplacementJumpOnCohesiveSurfaceDiscontinuity(IPoint3d pointInLocalCoord, double r, Integer pointIsAbove) {
    IVector globalDisplacementJump = null;
    if (this.getDiscontinuityType().equals("SurfaceDiscontinuityByGfem")) {
      SurfaceDiscontinuityByGfem  sD = (SurfaceDiscontinuityByGfem) this.getElm().getElementValues("mSurfaceDiscontinuity");
      double phiCCWAboveFactor = sD.getPhiCCWAboveFactor();
      //IMatrix shapeOnCrack = ((EnrichedShape3D) this.getShape()).getShapeFunctionOnSurfaceDiscontinuity(pointInLocalCoord.getCoords(), this, (Integer) 1, r);
      //IMatrix shapeOnCrack = ((EnrichedShape3D) this.getShape()).getShapeFunctionOnSurfaceDiscontinuity(pointInLocalCoord.getCoords(), this, r);
      IMatrix shapeOnCrack = ((EnrichedShape3D) this.getShape()).getShapeFunctionOnCohesiveSurfaceDiscontinuity(pointInLocalCoord.getCoords(), this, r, phiCCWAboveFactor);
      IMatrix nOnCrack = this.getAnalysisModel().getStateVariablesOperator(null, shapeOnCrack, null);
      IVector discontinuousVariables = new IVector(nOnCrack.getNumCol());
      discontinuousVariables.zero();
      IVector totalVariables = new IVector(nOnCrack.getNumCol());
      totalVariables.zero();
      int cont = 0;
      for (int i = 0; i < this.getIncidence().size(); i++) {
        for (int j = 0; j < this.getIncidence().get(i).getNode().getNodeValues(Node.STATE_VARIABLE).getSize(); j++) {
          String dofLabel = this.getIncidence().get(i).getNode().getNodeValues(Node.DOF_LABELS).getStringPointValue(j);
          if (dofLabel.startsWith("Branch") || dofLabel.startsWith("Sign")) {
            double displacJump = elm.getIncidence().get(i).getNode().getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(j);
            discontinuousVariables.setElement(cont, displacJump);
          }
          totalVariables.setElement(cont, elm.getIncidence().get(i).getNode().getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(j));
          cont++;
        }
      }
      globalDisplacementJump = nOnCrack.mul(discontinuousVariables); 
      //globalDisplacementJump = nOnCrack.mul(totalVariables);
    }
    return globalDisplacementJump;
  }
  
  /**
   * Computes the global displacement jump vector at provided point on surface discontinuity using the GXFEM approximation.
   * The displacement jump is computed as the enriched part of displacement approximation associated only to the external loading (the 
   * cohesive displacements associated to the cohesive forces aren't included). This method works only for discontinuities pertaining to 
   * the class SurfaceDiscontinuityByGfem.
   * @param pointInLocalCoord The provided point on surface discontinuity (provided in local coordinates of this element).
   * @param r the radius, in local system of the crack tip, measured from the provided point to the crack tip.
   * @return The displacement jump vector at provided point.
   */
  public IVector getGlobalDisplacementJumpOnCohesiveSurfaceDiscontinuityForSIFsComputation(IPoint3d pointInLocalCoord, double r, Integer pointIsAbove) {
    IVector globalDisplacementJump = null;
    if (this.getDiscontinuityType().equals("SurfaceDiscontinuityByGfem")) {
      SurfaceDiscontinuityByGfem  sD = (SurfaceDiscontinuityByGfem) this.getElm().getElementValues("mSurfaceDiscontinuity");
      double phiCCWAboveFactor = sD.getPhiCCWAboveFactor();
      //IMatrix shapeOnCrack = ((EnrichedShape3D) this.getShape()).getShapeFunctionOnSurfaceDiscontinuity(pointInLocalCoord.getCoords(), this, (Integer) 1, r);
      //IMatrix shapeOnCrack = ((EnrichedShape3D) this.getShape()).getShapeFunctionOnSurfaceDiscontinuity(pointInLocalCoord.getCoords(), this, r);
      IMatrix shapeOnCrack = ((EnrichedShape3D) this.getShape()).getShapeFunctionOnCohesiveSurfaceDiscontinuity(pointInLocalCoord.getCoords(), this, r, phiCCWAboveFactor);
      IMatrix nOnCrack = this.getAnalysisModel().getStateVariablesOperator(null, shapeOnCrack, null);
      IVector discontinuousVariables = new IVector(nOnCrack.getNumCol());
      discontinuousVariables.zero();
      IVector totalVariables = new IVector(nOnCrack.getNumCol());
      totalVariables.zero();
      int cont = 0;
      for (int i = 0; i < this.getIncidence().size(); i++) {
        for (int j = 0; j < this.getIncidence().get(i).getNode().getNodeValues(Node.ADDITIONAL_STATE_VARIABLE).getSize(); j++) {
          String dofLabel = this.getIncidence().get(i).getNode().getNodeValues(Node.DOF_LABELS).getStringPointValue(j);
          if (dofLabel.startsWith("Branch") || dofLabel.startsWith("Sign")) {
            double displacJump = elm.getIncidence().get(i).getNode().getNodeValues(Node.ADDITIONAL_STATE_VARIABLE).getDoublePointValue(j);
            discontinuousVariables.setElement(cont, displacJump);
          }
          totalVariables.setElement(cont, elm.getIncidence().get(i).getNode().getNodeValues(Node.ADDITIONAL_STATE_VARIABLE).getDoublePointValue(j));
          cont++;
        }
      }
      globalDisplacementJump = nOnCrack.mul(discontinuousVariables); 
      //globalDisplacementJump = nOnCrack.mul(totalVariables);
    }
    return globalDisplacementJump;
  }
  
  /**
   * Computes the global displacement jump vector at provided point on surface discontinuity using the GXFEM approximation.
   * The displacement jump is computed as u(+) - u(-). This method works only for discontinuities
   * pertaining to the class SurfaceDiscontinuityByGfem.
   * @param pointInLocalCoord The provided point on surface discontinuity (provided in local coordinates of this element).
   * @param r the radius, in local system of the crack tip, measured from the provided point to the crack tip.
   * @return The displacement jump vector at provided point.
   */
  public IVector getGlobalDisplacementJumpOnSurfaceDiscontinuity3(IPoint3d pointInLocalCoord, double r) {
    IVector globalDisplacementJump = null;
    if (this.getDiscontinuityType().equals("SurfaceDiscontinuityByGfem")) {
      IMatrix shapeOnCrackAbove = ((EnrichedShape3D) this.getShape()).getShapeFunctionOnSurfaceDiscontinuityTipAbove(pointInLocalCoord.getCoords(), this, r);
      IMatrix shapeOnCrackBelow = ((EnrichedShape3D) this.getShape()).getShapeFunctionOnSurfaceDiscontinuityTipBelow(pointInLocalCoord.getCoords(), this, r);
      IMatrix nOnCrackAbove = this.getAnalysisModel().getStateVariablesOperator(null, shapeOnCrackAbove, null);
      IMatrix nOnCrackBelow = this.getAnalysisModel().getStateVariablesOperator(null, shapeOnCrackBelow, null);
      IVector u = new IVector(nOnCrackAbove.getNumCol());
      u.zero();
      int cont = 0;
      for (int i = 0; i < this.getIncidence().size(); i++) {
        for (int j = 0; j < this.getIncidence().get(i).getNode().getNodeValues(Node.STATE_VARIABLE).getSize(); j++) {
          u.setElement(cont, elm.getIncidence().get(i).getNode().getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(j));
          cont++;
        }
      }
      IVector uAbove = nOnCrackAbove.mul(u);
      IVector uBelow = nOnCrackBelow.mul(u);
      globalDisplacementJump = new IVector(uAbove.getSize());
      globalDisplacementJump.sub(uAbove, uBelow);
    }
    return globalDisplacementJump;
  }
  
  /**
   * Returns the row matrix S of this element in the global coords. 
   * If this element contains a cohesive crack tip, computes the nodal stress 
   * projection vector in the normal direction of the fictitious crack at its tip. 
   * For the cohesive crack problems, the stress projection at the crack tip is required 
   * to be equal to the tensile strength of the material.
   * @param point the crack tip point where the row matrix S is calculated
   * @return The row matrix S of this element in global coordinates.
   * @throws Exception 
   */
  public IMatrix getS(Point_3 point) throws Exception {
    IMatrix s = null;
    if (this.getProblemDriver() instanceof GFemPhysicallyNonLinearForCrackSurface) {
      s = ((GFemPhysicallyNonLinearForCrackSurface) this.getProblemDriver()).getS(this, point);
    }
    if (this.getProblemDriver() instanceof GFemPhysicallyNonLinearForCohesiveCrackSurface) {
      s = ((GFemPhysicallyNonLinearForCohesiveCrackSurface) this.getProblemDriver()).getS(this, point);
    }
    return s;
  }
  
  /**
   * Computes the branch enrichment displacement jump vector at provided point on node using the GXFEM approximation.
   * The displacement jump is computed as the branch enriched part of displacement approximation. This method works only for discontinuities
   * pertaining to the class SurfaceDiscontinuityByGfem.
   * @param node The provided node.
   * @param pointIsAbove the value for the provided point position: above or below the surface discontinuity.
   * @return The displacement jump vector at provided node.
   */
  public IVector getBranchEnrichmentDisplacementJumpOnNode(Node node, int pointIsAbove) {
    IVector branchDisplacementJump = null;
    if (this.getDiscontinuityType().equals("SurfaceDiscontinuityByGfem")) {
      double[] pointInLocalCoord = this.getNaturalCoords(node.getPoint()).getCoords();
      IMatrix shapeOnCrack = ((EnrichedShape3D) this.getShape()).getShapeFunction(pointInLocalCoord, this, pointIsAbove);
      IMatrix nOnCrack = this.getAnalysisModel().getStateVariablesOperator(null, shapeOnCrack, null);
      IVector discontinuousVariables = new IVector(nOnCrack.getNumCol());
      discontinuousVariables.zero();
      //IVector totalVariables = new IVector(nOnCrack.getNumCol());
      //totalVariables.zero();
      int cont = 0;
      for (int i = 0; i < this.getIncidence().size(); i++) {
        for (int j = 0; j < this.getIncidence().get(i).getNode().getNodeValues(Node.STATE_VARIABLE).getSize(); j++) {
          String dofLabel = this.getIncidence().get(i).getNode().getNodeValues(Node.DOF_LABELS).getStringPointValue(j);
          if (dofLabel.startsWith("Branch")) {
            discontinuousVariables.setElement(cont, elm.getIncidence().get(i).getNode().getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(j));
          }
          //totalVariables.setElement(cont, elm.getIncidence().get(i).getNode().getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(j));
          cont++;
        }
      }
      branchDisplacementJump = nOnCrack.mul(discontinuousVariables); 
      //globalDisplacementJump = nOnCrack.mul(totalVariables); 
    }
    return branchDisplacementJump;
  }

}