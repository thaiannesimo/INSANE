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

package br.ufmg.dees.insane.model.hpcloudmodel.cell;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
import br.ufmg.dees.insane.model.mfreemodel.shape.MfreeShape;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;
import br.ufmg.dees.insane.util.xfem.Segment;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.TreeSet;

/**
 * This class representing a H-p Cloud Meshfree cell.
 * 
 * @author Hudson C. R. Pereira, Fel�cio B. Barros
 * @since 2014
 */
public class HpCloudMfreeCell extends ParametricElement {

  private ParametricElement parametricElement;
  /**
   * 
   */
  private static final long serialVersionUID = 1L;

  /** A list of protected inner boundaries. */
  private List<Segment> listOfSegments = new ArrayList<Segment>();
  /**
   * Cell's list of all coupling elements.
   */
  private ArrayList<Element> couplingElementsList;

  
  /**
   * Returns the incidence of this Element.
   * 
   * @return The incidence of this Element.
   */
  public ArrayList<ElementNode> getIncidence() {
    return this.parametricElement.getIncidence();
  }
  
  @Override
  public void addDegeneration(Degeneration dg) {
    this.parametricElement.addDegeneration(dg);
  }

  @Override
  public void initDegenerations() {
    this.parametricElement.initDegenerations();

  }

  @Override
  public IVector extrapolatesToNodes(ArrayList<INaturalCoords> a, ArrayList<Double> d) {
    return this.parametricElement.extrapolatesToNodes(a, d);
  }

  @Override
  public double getElmCoefficient() {
    return this.parametricElement.getElmCoefficient();
  }

  @Override
  public boolean isCombinable(AnalysisModel a) {
    return this.parametricElement.isCombinable(a);
  }

  /** The Mesh Free Shape of this Cell. */
  private MfreeShape mfShape;

  // /** The Element upon which this cell is based on. */
  // private Element e;

  /**
   * Cell's support domain, which is a list of all field nodes whose influence
   * domains touch the cell's interior or boundaries.
   */
  private ArrayList<MfreeNode> sd;
  // private TreeSet<MfreeNode> sd;

  // /**
  // * Default Mesh Free Cell constructor.
  // */
  // public MfreeCell() {
  // super();
  // }
  //
  // /**
  // * Mesh Free Cell constructor from a given Element.
  // */
  // public MfreeCell(Element e) {
  // this.e = e;
  // }

  /**
   * @return the mfShape
   */
  public MfreeShape getMfreeShape() {
    return mfShape;
  }

  /**
   * @param mfShape the mfShape to set
   */
  public void setMfreeShape(MfreeShape mfShape) {
    this.mfShape = mfShape;
  }

  // /**
  // * Sets this cell's element.
  // * @param e The Element on which the cell is based on.
  // */
  // public void setElement(Element e) {
  // this.e = e;
  // }
  //
  // /**
  // * Gets this cell's element.
  // * @return The element on which this cell is based on.
  // */
  // public Element getElement() {
  // return this.e;
  // }

  /**
   * Sets cell's support domain, which is comprised of all field nodes whose
   * influence domains touch the cell's interior or boundaries.
   * 
   * @param nodes The nodes.
   */
  // public void setSupportDomain(TreeSet<MfreeNode> nodes) {
  // this.sd = this.findCellSupportDomain(nodes);
  // }
  public void setSupportDomain(ArrayList<MfreeNode> nodes) {
    this.sd = this.findCellSupportDomain(nodes);
  }

  /**
   * Gets cell's support domain.
   * 
   * @return This cell's support domain.
   */
  public ArrayList<MfreeNode> getSupportDomain() {
    // public TreeSet<MfreeNode> getSupportDomain() {
    return (this.parametricElement.getSupportDomain());
  }

  /**
   * Finds this cell's support domain.
   * 
   * @param domainNodes The ArrayList of MfreeNode of the problem domain.
   * @return This cell's support domain.
   */
  public ArrayList<MfreeNode> findCellSupportDomain(ArrayList<MfreeNode> domainNodes) {
    // public TreeSet<MfreeNode> findCellSupportDomain(ArrayList<MfreeNode>
    // domainNodes) {
    ArrayList<ElementNode> incidence = getIncidence(); // this cell's incidence
    TreeSet<MfreeNode> sn = new TreeSet<MfreeNode>(); // the set of nodes making
                                                      // the cell's support
                                                      // domain
    ListIterator<MfreeNode> nodes = domainNodes.listIterator(); // a node
                                                                // iterator

    // Asks each domain node whether it is inside the influence domain of cell's
    // incidence nodes
    while (nodes.hasNext()) {
      MfreeNode node = nodes.next();
      for (int i = 0; i < incidence.size(); i++) {
        if (node.isInside(incidence.get(i).getPoint())) {
          sn.add(node);
        }
      }
    }

    // Eventually, I should convert the TreeSet to an ArrayList
    ArrayList<MfreeNode> dn = new ArrayList<MfreeNode>(sn.size());
    Iterator<MfreeNode> nodeIterator = sn.iterator();
    while (nodeIterator.hasNext()) {
      MfreeNode node = nodeIterator.next();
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
    ArrayList<ElementNode> incidence = getIncidence(); // this cell's incidence
    TreeSet<MfreeNode> sn = new TreeSet<MfreeNode>(); // the set of nodes making
                                                      // the cell's support
                                                      // domain
    Iterator<MfreeNode> nodes = domainNodes.iterator(); // a node iterator

    // Asks each domain node whether it is inside the influence domain of cell's
    // incidence nodes
    while (nodes.hasNext()) {
      MfreeNode node = nodes.next();
      for (int i = 0; i < incidence.size(); i++) {
        if (node.isInside(incidence.get(i).getPoint())) {
          sn.add(node);
        }
      }
    }

    // Eventually, I should convert the TreeSet to an ArrayList since some
    // methods
    // expect such an object
    // TODO Think about changing this decision by replacing these methods'
    // signatures
    // ArrayList<MfreeNode> dn = new ArrayList<MfreeNode>(sn.size());
    // Iterator<MfreeNode> nodeIterator = sn.iterator();
    // int eqn = 0;
    // while (nodeIterator.hasNext()) {
    // MfreeNode node = nodeIterator.next();
    // // Number the equations of this node
    // int nDOF = node.getNumberOfDegreesOfFreedom();
    // for (int j = 0; j < nDOF; j++) {
    // node.getNodeValues(MfreeNode.EQUATIONS).setPointValueAsInt(j, eqn);
    // eqn++;
    // }
    // dn.add(node);
    // }
    return sn;
  }

  /**
   * Inits this element.
   */
  public void init() {

    int[] integrationOrder = this.parametricElement.getIntegrationOrder();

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
    for (int i = 1; i < dgNumber; i++) {
      this.addDegeneration(this.getDegenerations().get(0));
    }

    this.parametricElement.setIntegrationOrder(integrationOrder);

    this.parametricElement.setProblemDriver();
    this.parametricElement.setDOFLabels();
    this.parametricElement.initDegenerations();

    // this.initDegenerations();
    ListIterator<Degeneration> dgs = this.parametricElement.getDegenerations().listIterator();
    while (dgs.hasNext()) {
      Degeneration dgn = dgs.next();
      dgn.init();
    }
    // this.setDOFLabels();
    this.parametricElement.setElementGlobalIndexes();
    // this.setProblemDriver();
  }

  /**
   * Returns the nodal state variable of this mesh free cell.
   * 
   * @return state variables array (e.g. displacements).
   */
  public double[] getStateVariables() {
    // System.out.println("getStateVariables() called for cell # " +
    // this.getLabel());
    double[] elmNodeStateVariables = new double[(this.getNumberOfDegreesOfFreedom())];
    ListIterator<MfreeNode> nodes = getSupportDomain().listIterator();
    // ListIterator<ElementNode> nodes = getIncidence().listIterator();
    int j = 0;
    while (nodes.hasNext()) {
      int k = 0;
      MfreeNode node = nodes.next();
      // ElementNode node = nodes.next();
      // PointValues pv = node.getNodeValues(Node.DOF_LABELS);
      StringPointValues dofLabels = node.getDofLables();
      int nDOF = dofLabels.getSize();
      for (int i = 0; i < nDOF; i++) {
        if (nDOF == this.getParametricElm().getGlobalAnalysisModel().getNumberOfDof(1)) {
          elmNodeStateVariables[k + j] = node.getNodeValues(MfreeNode.MLS_PARAMETERS)
              .getDoublePointValue(node.getGlobalDOFIndexes().getIntPointValue(i));
          // elmNodeStateVariables[k + j] =
          // node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(node.getGlobalDOFIndexes().getIntPointValue(i));
        } else {
          elmNodeStateVariables[k + j] = node.getNodeValues(MfreeNode.MLS_PARAMETERS).getDoublePointValue(i);
          // elmNodeStateVariables[k + j] =
          // node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i);
        }
        k++;
      }
      j = (j + nDOF);
    }
    return (elmNodeStateVariables);
  }

  // /**
  // * Return the Internal Variables in a provided point.
  // *
  // * @param a The array containing the tree natural coordinates of the point.
  // * @return iv The IVector containing the internal variables in a provided
  // * point
  // */
  // public IVector getPointInternalVariables(double[] a) {
  // // System.out.println("getPointInternalVariables(double[" + a[0] + "," +
  // // a[1] + "]) called for cell # " + this.getLabel());
  // IMatrix c = this.getCartesianNodalCoordsMatrix();
  // IPoint3d xq = new IPoint3d(a[0], a[1]);
  // //ArrayList<MfreeNode> sd = this.findPointSupportDomain(xq,
  // getSupportDomain());
  // ArrayList<MfreeNode> sd = findPointSupportDomain(xq, getSupportDomain(),
  // getListOfSegments());
  // IVector displ = new IVector(this.getStateVariables(sd));
  // // IVector displ = new IVector(this.getStateVariables());
  // AnalysisModel am = getAnalysisModel();
  // // Element couplingElement = ((QuadrilateralCell)
  // // this).getCouplingElement();
  // Element couplingElement = this.getElementContainingPoint(xq,
  // this.getCouplingElementsList());
  // IMatrix aux = getMfreeShape().getShapeFunction(xq, sd, couplingElement); //
  // aux
  // // to
  // // phi,
  // // dphi
  // // IMatrix aux = getMfreeShape().getShapeFunction(xq,
  // // getSupportDomain(), couplingElement); // aux to phi, dphi
  // // IMatrix aux = getMfreeShape().getShapeFunction(xq,
  // // getSupportDomain(), this.getCouplingElementsList()); // aux to phi,
  // // dphi
  // IVector phi = new IVector(aux.getNumCol()); // shape function in global
  // // coordinates
  // aux.getRow(0, phi);
  // IMatrix dphi = new IMatrix(aux.getNumRow() - 1, aux.getNumCol()); // first
  // // derivatives
  // // of
  // // phi
  // aux.copySubMatrix(1, 0, aux.getNumRow() - 1, aux.getNumCol(), 0, 0, dphi);
  // // IMatrix t = am.getTransformationMatrix(sh.getDerivedShapeFunction(a,
  // // c), c);
  // IMatrix matrixB;
  // if (am instanceof PlaneShell) {
  // Shape ms = ((FlatShellShape) this.getShape()).getMembraneShapeFunction();
  // Shape bs = ((FlatShellShape) this.getShape()).getBendingShapeFunction();
  // IMatrix cl = ((PlaneShell) am).getLocalCoords(am.getRotationMatrix(null,
  // c), c);
  // matrixB = ((PlaneShell)
  // am).getInternalVariablesOperator(ms.getDerivedShapeFunction(a, cl),
  // ms.getSecondDerivedShapeFunction(a, cl), ms.getShapeFunction(a, cl),
  // bs.getDerivedShapeFunction(a, cl), bs.getSecondDerivedShapeFunction(a, cl),
  // bs.getShapeFunction(a, cl), c);
  // } else {
  // matrixB = am.getInternalVariablesOperator(dphi, null, phi, c);
  // // matrixB =
  // // am.getInternalVariablesOperator(sh.getDerivedShapeFunction(a, c),
  // // sh.getSecondDerivedShapeFunction(a, c), sh.getShapeFunction(a,
  // // c), c);
  // }
  // matrixB =
  // getDegenerations().get(0).internalVariableOperatorModifier(matrixB);
  // // IVector intVarFem = matrixB.mul(t.mul(displ));
  // IVector intVarMls = matrixB.mul(displ);
  // IVector intVarFem = new IVector(intVarMls.getSize());
  //
  // // Gathers element's contribution
  // if (couplingElement != null) {
  // // Since couplingElement coincides with the integration cell, there
  // // is no
  // // need to map global to natural space. Use the
  // double[] elemNaturalCoords =
  // couplingElement.getNaturalCoords(xq).getCoords();
  // // double[] elemNaturalCoords = a;
  //
  // // Check whether node is inside this element
  // // No need anymore, since if it is a coupled element and coincides
  // // with the integration cell,
  // // then xq is already inside it.
  // boolean insideElement = true;
  // for (int i = 0; i < elemNaturalCoords.length; i++) {
  // insideElement = insideElement && (Math.abs(elemNaturalCoords[i]) <= (1.0 +
  // 1.0e-8));
  // // insideElement = insideElement &&
  // // (Math.abs(elemNaturalCoords[i]) <= 1.0);
  // // insideElement = insideElement &&
  // // (Math.abs(Math.abs(elemNaturalCoords[i]) - 1.0) <= 1.0e-16);
  // }
  //
  // if (insideElement) {
  // Shape femShape = couplingElement.getShape();
  // IMatrix elemCartesianNodalCoordsMatrix =
  // couplingElement.getLocalCartesianNodalCoordsMatrix();
  // IVector femShapeFunction = femShape.getShapeFunction(elemNaturalCoords,
  // elemCartesianNodalCoordsMatrix);
  // IMatrix femDerivedShapeFunction =
  // femShape.getDerivedShapeFunction(elemNaturalCoords,
  // elemCartesianNodalCoordsMatrix);
  // IMatrix femSecondDerivedShapeFunction =
  // femShape.getSecondDerivedShapeFunction(elemNaturalCoords,
  // elemCartesianNodalCoordsMatrix);
  //
  // // Evaluate matrix B for FEM
  // AnalysisModel femAnalysisModel = couplingElement.getAnalysisModel();
  // IMatrix femB =
  // femAnalysisModel.getInternalVariablesOperator(femDerivedShapeFunction,
  // femSecondDerivedShapeFunction, femShapeFunction,
  // elemCartesianNodalCoordsMatrix);
  // femB =
  // couplingElement.getDegenerations().get(0).internalVariableOperatorModifier(femB);
  // // femB =
  // //
  // couplingElement.getDegenerations().get(0).internalVariableOperatorModifier(femB);
  // IMatrix femMatrixB = new IMatrix(femB.getNumRow(), femB.getNumCol());
  // IVector femDispl = new IVector(couplingElement.getStateVariables());
  //
  // // Gather element's ACTIVE nodes displacements
  // int nodeDOF;
  // for (int i = 0; i < couplingElement.getIncidence().size(); i++) {
  // nodeDOF =
  // couplingElement.getIncidence().get(i).getNumberOfDegreesOfFreedom();
  // if
  // (couplingElement.getIncidence().get(i).getNodeValues(MfreeNode.ACTIVE).getBooleanPointValue(0))
  // {
  // for (int n = 0; n < nodeDOF; n++) {
  // for (int j = 0; j < femB.getNumRow(); j++) {
  // femMatrixB.setElement(j, i * nodeDOF + n, femB.getElement(j, i * nodeDOF +
  // n));
  // }
  // }
  // }
  // }
  // intVarFem = femMatrixB.mul(femDispl);
  // } // end inside
  // } // end while
  //
  // intVarMls.add(intVarFem);
  //
  // return intVarMls;
  // return (matrixB.mul(displ));
  // return (matrixB.mul(t.mul(displ)));
  // }
  @Override
  public ArrayList<MfreeNode> findPointSupportDomain(IPoint3d x, ArrayList<MfreeNode> cellSupportNodes) {
    TreeSet<MfreeNode> sn = new TreeSet<MfreeNode>(); // the set of nodes
    // making the cell's
    // support domain
    ListIterator<MfreeNode> nodes = cellSupportNodes.listIterator(); // a
    // node
    // iterator

    // Asks whether point x is inside the influence domain of each node
    // given in domainNodes
    String str = "";

    while (nodes.hasNext()) {
      MfreeNode node = nodes.next();
      if (node.isInside(x)) {
        // if (node.isInside(x) &&
        // !(node.getNodeValues(MfreeNode.ACTIVE).getBooleanPointValue(0)))
        // {

        sn.add(node);

        str = str + node.getLabel() + " ";
      }
    }

    System.out.println("Point: " + x.getX() + " " + x.getY() + " Domain: " + str);

    // Eventually, I should convert the TreeSet to an ArrayList since some
    // methods
    // expect such an object
    // TODO Think about changing this decision by replacing these methods'
    // signatures
    ArrayList<MfreeNode> dn = new ArrayList<MfreeNode>(sn.size());
    Iterator<MfreeNode> nodeIterator = sn.iterator();
    while (nodeIterator.hasNext()) {
      MfreeNode node = nodeIterator.next();
      dn.add(node);
    }
    return dn;
  }

  // /**
  // * Return the number of degress of freedom of this MfreeCell.
  // *
  // * @return The number of degrees of freedom.
  // */
  // @Override
  // public int getNumberOfDegreesOfFreedom() {
  // return this.getAnalysisModel().getNumberOfDOF(this.sd.size());
  // }
  //
  // /**
  // * Cell's list of all coupling elements.
  // */
  // private ArrayList<Element> elemList;
  //
  // /**
  // * Gets this cell's list of all coupling elements.
  // * @return elemList This cell's list of all coupling elements.
  // */
  // public ArrayList<Element> getElemenList() {
  // return this.elemList;
  // }
  //
  // /**
  // * Sets the list of coupling elements to this cell.
  // * @param el This cell's list of all coupling elements.
  // */
  // public void setElementList(ArrayList<Element> el) {
  // this.elemList = el;
  // }
  // public void setParametricElm(Element elm) {
  // this.parametricElement = ((ParametricElement) elm);
  // }
  //
  // public Element getParametricElm() {
  // return this.parametricElement;
  // }
  //
  // /**
  // * Returns the label of this Element.
  // *
  // * @return The label of this Element.
  // */
  // public String getLabel() {
  // return (this.parametricElement.getLabel());
  // }
  //
  // /**
  // * Sets the label of this Element.
  // *
  // * @param a The label of this Element.
  // */
  // public void setLabel(String a) {
  // this.parametricElement.setLabel(a);
  // }
  //
  // /**
  // * Returns the AnalysisModel of this Element.
  // *
  // * @return The AnalysisModel of this Element.
  // */
  // public AnalysisModel getAnalysisModel() {
  // return (this.parametricElement.getAnalysisModel());
  // }
  //
  // /**
  // * Sets the AnalysisModel of this Element.
  // *
  // * @param a The AnalysisModel of this Element.
  // */
  // public void setAnalysisModel(AnalysisModel a) {
  // this.parametricElement.setAnalysisModel(a);
  // }
  //
  // /**
  // * Returns the constitutiveModel of this Element.
  // *
  // * @return Returns the constitutiveModel.
  // */
  // public ConstitutiveModel getConstitutiveModel() {
  // return this.parametricElement.getConstitutiveModel();
  // }
  //
  // /**
  // * Sets the constitutiveModel of this Element.
  // *
  // * @param constitutiveModel The constitutiveModel to set.
  // */
  // public void setConstitutiveModel(ConstitutiveModel constitutiveModel) {
  // this.parametricElement.setConstitutiveModel(constitutiveModel);
  // }
  /**
   * Gets the problem driver of this element.
   * 
   * @return Returns the problem driver of this element.
   */
  public ProblemDriver getMyProblemDriver() {
    return this.parametricElement.getMyProblemDriver();
  }

  /**
   * Sets the problem driver of this element.
   * 
   * @param myProblemDriver The ProblemDriver to set.
   */
  public void setMyProblemDriver(ProblemDriver myProblemDriver) {
    this.parametricElement.setMyProblemDriver(myProblemDriver);
  }

  /**
   * Return the number of degress of freedom of this Element.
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
    return (this.parametricElement.getNumberOfDegreesOfFreedom());
  }
  //
  // /**
  // * Return the number of enriched degrees of freedom of this Element.
  // *
  // * @return The number of degrees of freedom.
  // */
  // public int getNumberOfEnrichedDOF() {
  // return this.parametricElement.getNumberOfEnrichedDOF();
  // }
  //
  // /**
  // * Returns the cartesian nodal coordinates matrix of this Element.
  // *
  // * @return The cartesian nodal coordinates matrix.
  // */
  // public IMatrix getCartesianNodalCoordsMatrix() {
  // return this.parametricElement.getCartesianNodalCoordsMatrix();
  // }
  //
  // /**
  // * Returns the cartesian nodal coordinates matrix of this Element.
  // *
  // * @return The cartesian nodal coordinates matrix.
  // */
  // public IMatrix getLocalCartesianNodalCoordsMatrix() {
  // return this.parametricElement.getLocalCartesianNodalCoordsMatrix();
  // }
  //
  // /**
  // * Returns the cartesian nodal coordinates matrix of this Element.
  // *
  // * @return The cartesian nodal coordinates matrix.
  // */
  // public IMatrix getGlobalCartesianNodalCoordsMatrix() {
  // return this.parametricElement.getGlobalCartesianNodalCoordsMatrix();
  // }
  //
  // /**
  // * Returns the cartesian nodal coordinates vector of this Element.
  // *
  // * @return The cartesian nodal coordinates vector.
  // */
  // public IVector getCartesianNodalCoordsVector() {
  // return this.parametricElement.getCartesianNodalCoordsVector();
  // }
  //
  // /**
  // * Returns the updated cartesian nodal coordinates matrix of this Element.
  // *
  // * @return The updated cartesian nodal coordinates matrix.
  // */
  // public IMatrix getUpdatedCartesianNodalCoordsMatrix() {
  // return this.parametricElement.getUpdatedCartesianNodalCoordsMatrix();
  // }
  //
  // /**
  // * Returns the cartesian nodal coordinates vector of this Element.
  // *
  // * @return The cartesian nodal coordinates vector.
  // */
  // public IVector getUpdatedCartesianNodalCoordsVector() {
  // return this.parametricElement.getUpdatedCartesianNodalCoordsVector();
  // }
  //
  // /**
  // * Returns the cartesian nodal displacements matrix of this Element.
  // *
  // * @return The cartesian nodal displacements matrix.
  // */
  // public IMatrix getCartesianNodalDisplacementsMatrix() {
  // return this.getCartesianNodalDisplacementsMatrix();
  // }
  //
  // /**
  // * Returns the cartesian nodal displacements vector of this Element.
  // *
  // * @return The cartesian nodal displacements vector.
  // */
  // public IVector getCartesianNodalDisplacementsVector() {
  // return this.parametricElement.getCartesianNodalDisplacementsVector();
  // }
  //
  // /**
  // * Sets DOF labels.
  // */
  // public void setDOFLabels() {
  // ArrayList<StringPointValues> nodalDOFlabels =
  // this.getAnalysisModel().getDOFLabels(this.parametricElement.getIncidence().size());
  // ListIterator<ElementNode> nodes =
  // this.parametricElement.getIncidence().listIterator();
  // int i = 0;
  // StringPointValues oldDOFs = new StringPointValues();
  // StringPointValues newDOFs = new StringPointValues();
  // while (nodes.hasNext()) {
  // ElementNode node = nodes.next();
  // newDOFs = nodalDOFlabels.get(i);
  // node.setDofLables(newDOFs);
  // if (node.getNodeValues(Node.DOF_LABELS) == null) {
  // this.getNode(i).init(newDOFs);
  // } else {
  // oldDOFs = (StringPointValues) node.getNodeValues(Node.DOF_LABELS);
  // if (newDOFs.getSize() > oldDOFs.getSize()) {
  // this.getNode(i).init(newDOFs);
  // } else { // gfem
  // this.getNode(i).init(oldDOFs); // gfem
  // }
  // }
  // i++;
  // }
  // }
  // /**
  // * Returns the given point in natural coordinates.
  // *
  // * @param aPoint The XYZ coordinates of the point.
  // * @return natCoord The natural coordinates of the point.
  // */
  // public IPoint3d getNaturalCoords(IPoint3d aPoint) {
  // return this.parametricElement.getNaturalCoords(aPoint);
  // }
  //
  // /**
  // * @return the problemDriver
  // */
  // public ProblemDriver getProblemDriver() {
  // return this.parametricElement.getProblemDriver();
  // }
  //
  // /**
  // * @param problemDriver the problemDriver to set
  // */
  // public void setProblemDriver(ProblemDriver problemDriver) {
  // this.parametricElement.setProblemDriver(problemDriver);
  // }
  //
  // /**
  // * Sets the problem driver.
  // */
  // public void setProblemDriver() {
  // this.parametricElement.setProblemDriver();
  // // Shape oldShape = this.getShape(); //store the old shape
  // // Shape newShape = new EnrichedShape(); //make the new shape (now the
  // // shape is enriched)
  // // newShape.setOriginalShape(oldShape); //store the old shape into the
  // // enrichedShape (will be important to construct the shapeFuction)
  // // this.elm.setShape(newShape); //now the shape is enriched too
  // }
  //
  // /**
  // * Tells the element that the non-linear analysis iteration has ended. Then,
  // * the element makes what he is supposed to do (default: does nothing).<br>
  // * Used in FrameElement non-linear analysis.
  // */
  // public void setIterationEnd() {
  // }
  //
  // /**
  // * @return the globalAnalysisModel
  // */
  // public AnalysisModel getGlobalAnalysisModel() {
  // return this.parametricElement.getGlobalAnalysisModel();
  // }
  //
  // /**
  // * @param globalAnalysisModel the globalAnalysisModel to set
  // */
  // public void setGlobalAnalysisModel(AnalysisModel globalAnalysisModel) {
  // this.parametricElement.setGlobalAnalysisModel(globalAnalysisModel);
  // }
  //
  // /**
  // * Sets the dof indexes in the element according with global analysis model.
  // * <p>
  // * Method must be called after the method init() of the element.
  // *
  // */
  // public void setElementGlobalIndexes() {
  // this.parametricElement.setElementGlobalIndexes();
  // }

  // public void initDegenerations() {
  // this.parametricElement.initDegenerations();
  // }
  /**
   * Gets this cell's list of all coupling elements.
   * 
   * @return This cell's list of all coupling elements.
   */
  public ArrayList<Element> getCouplingElementsList() {
    return this.couplingElementsList;
  }

  /**
   * Sets the list of coupling elements to this cell.
   * 
   * @param el This cell's list of all coupling elements.
   */
  public void setCouplingElementsList(ArrayList<Element> el) {
    this.couplingElementsList = el;
  }

  /**
   * Inits the integration order of this element with the default integration
   * order informed by the shape. If another integration order was previously
   * informed, as to reduce it, this method does nothing.
   */
  /**
   * 
   * @return A list of inner boundaries.
   */
  public List<Segment> getListOfSegments() {
    return listOfSegments;
  }

  /**
   * Sets the list of inner boundaries.
   * 
   * @param listOfSegments segments
   */
  public void setListOfSegments(List<Segment> listOfSegments) {
    this.listOfSegments = listOfSegments;
  }

  /**
   * Initialize the integration order.
   */
  private void initIntegrationOrder() {
    int[] integrationOrder = this.parametricElement.getIntegrationOrder();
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

  /**
   * Gets the integration order of this element.
   * 
   * @return Returns the integration order of this element.
   */
  public int[] getIntegrationOrder() {
    return this.parametricElement.getIntegrationOrder();
  }

  /**
   * Sets the integration order of this element.
   * 
   * @param io The IntegrationOrder to set.
   */
  public void setIntegrationOrder(int[] io) {
    this.parametricElement.setIntegrationOrder(io);
  }

  /**
   * Returns the AnalysisModel of this Element.
   * 
   * @return The AnalysisModel of this Element.
   */
  public AnalysisModel getAnalysisModel() {
    return (this.parametricElement.getAnalysisModel());
  }

  /**
   * Sets the AnalysisModel of this Element.
   * 
   * @param a The AnalysisModel of this Element.
   */
  public void setAnalysisModel(AnalysisModel a) {
    this.parametricElement.setAnalysisModel(a);
  }

  /**
   * Returns the constitutiveModel of this Element.
   * 
   * @return Returns the constitutiveModel.
   */
  public ConstitutiveModel getConstitutiveModel() {
    return this.parametricElement.getConstitutiveModel();
  }

  /**
   * Sets the constitutiveModel of this Element.
   * 
   * @param constitutiveModel The constitutiveModel to set.
   */
  public void setConstitutiveModel(ConstitutiveModel constitutiveModel) {
    this.parametricElement.setConstitutiveModel(constitutiveModel);
  }

  /**
   * Geting penalty factor part from C Matrix.
   * 
   * @return penalty factor part from C Matrix
   * @throws Exception An Exception can be thrown
   */
  /**
   * @return element.
   */
  public ParametricElement getElm() {
    return parametricElement;
  }

  @Override
  public void setParametricElm(Element parametricElement) {
    this.parametricElement = ((ParametricElement) parametricElement);
  }

  @Override
  public Element getParametricElm() {
    return this.parametricElement;
  }

  /**
   * Returns the label of this Element.
   * 
   * @return The label of this Element.
   */
  public String getLabel() {
    return (this.parametricElement.getLabel());
  }

  /**
   * Sets the label of this Element.
   * 
   * @param a The label of this Element.
   */
  public void setLabel(String a) {
    this.parametricElement.setLabel(a);
  }

  /**
   * Adds the specified Node to the incidence.
   * 
   * @param a The Node to be added to the incidence.
   */
  public void addNode(Node a) {
    this.parametricElement.addNode(a);
  }

  /**
   * Returns the degeneration list of this Element.
   * 
   * @return The degeneration list of this Element.
   */
  public ArrayList<Degeneration> getDegenerations() {
    return (this.parametricElement.getDegenerations());
  }

  /**
   * Returns the degeneration with the specified label.
   * 
   * @param label The specified label.
   * @return The degeneration with the specified label.
   */
  public Degeneration getDegeneration(String label) {
    return this.parametricElement.getDegeneration(label);
  }

  /**
   * 
   * @param parametricElement element.
   */
  public void setElm(ParametricElement parametricElement) {
    this.parametricElement = parametricElement;
  }

  /**
   * Returns the matrix A of this Element in the global coords.
   * 
   * @return The matrix A of this Element in the global coords.
   */
  public IMatrix getA() {
    return this.getProblemDriver().getA(this);
  }

  /**
   * Returns the matrix B of this Element in the global coords.
   * 
   * @return The matrix B of this Element in the global coords.
   */
  public IMatrix getB() {
    return this.getProblemDriver().getB(this);
  }

  /**
   * Returns the matrix C of this Element in the global coords.
   * 
   * @return The matrix C of this Element in the global coords.
   * @throws Exception An Exception can be thrown
   */
  public IMatrix getC() throws Exception {
    return this.getProblemDriver().getC(this);
  }

  /**
   * Returns the vector E of this Element in the global coords.
   * 
   * @return The vector E of this Element in the global coords.
   */
  public IVector getE() {
    return this.getProblemDriver().getE(this);
  }

  /**
   * Returns the vector F of this Element in the global coords.
   * 
   * @return The vector F of this Element in the global coords.
   * @throws Exception An Exception can be thrown
   */
  public IVector getF() throws Exception {
    return this.getProblemDriver().getF(this);
  }

  /**
   * Returns the incremental form of matrix A of this Element in the global
   * coords.
   * 
   * @return The incremental form of matrix A of this Element in the global
   *         coords.
   */
  public IMatrix getIncrementalA() {
    return this.getProblemDriver().getIncrementalA(this);
  }

  /**
   * Returns the incremental form of matrix B of this Element in the global
   * coords.
   * 
   * @return The incremental form of matrix B of this Element in the global
   *         coords.
   */
  public IMatrix getIncrementalB() {
    return this.parametricElement.getIncrementalB();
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
    return this.parametricElement.getProblemDriver().getIncrementalC(this);
  }

  /**
   * Returns the total form of matrix A of this Element in the global coords.
   * 
   * @return The total form of matrix A of this Element in the global coords.
   */
  public IMatrix getTotalA() {
    return this.parametricElement.getProblemDriver().getTotalA(this);
  }

  /**
   * Returns the total form of matrix B of this Element in the global coords.
   * 
   * @return The total form of matrix B of this Element in the global coords.
   */
  public IMatrix getTotalB() {
    return this.parametricElement.getProblemDriver().getTotalB(this);
  }

  /**
   * Returns the total form of matrix C of this Element in the global coords.
   * 
   * @return The total form of matrix C of this Element in the global coords.
   * @throws Exception An Exception can be thrown
   */
  public IMatrix getTotalC() throws Exception {
    return this.parametricElement.getProblemDriver().getTotalC(this);
  }

  /**
   * Return the number of enriched degrees of freedom of this Element.
   * 
   * @return The number of degrees of freedom.
   */
  public int getNumberOfEnrichedDOF() {
    return this.parametricElement.getNumberOfEnrichedDOF();
  }

  /**
   * Returns the cartesian nodal coordinates matrix of this Element.
   * 
   * @return The cartesian nodal coordinates matrix.
   */
  public IMatrix getCartesianNodalCoordsMatrix() {
    return this.parametricElement.getCartesianNodalCoordsMatrix();
  }

  /**
   * Returns the cartesian nodal coordinates matrix of this Element.
   * 
   * @return The cartesian nodal coordinates matrix.
   */
  public IMatrix getLocalCartesianNodalCoordsMatrix() {
    return this.parametricElement.getLocalCartesianNodalCoordsMatrix();
  }

  /**
   * Returns the cartesian nodal coordinates matrix of this Element.
   * 
   * @return The cartesian nodal coordinates matrix.
   */
  public IMatrix getGlobalCartesianNodalCoordsMatrix() {
    return this.parametricElement.getGlobalCartesianNodalCoordsMatrix();
  }

  /**
   * Returns the cartesian nodal coordinates vector of this Element.
   * 
   * @return The cartesian nodal coordinates vector.
   */
  public IVector getCartesianNodalCoordsVector() {
    return this.parametricElement.getCartesianNodalCoordsVector();
  }

  /**
   * Returns the updated cartesian nodal coordinates matrix of this Element.
   * 
   * @return The updated cartesian nodal coordinates matrix.
   */
  public IMatrix getUpdatedCartesianNodalCoordsMatrix() {
    return this.parametricElement.getUpdatedCartesianNodalCoordsMatrix();
  }

  /**
   * Returns the cartesian nodal coordinates vector of this Element.
   * 
   * @return The cartesian nodal coordinates vector.
   */
  public IVector getUpdatedCartesianNodalCoordsVector() {
    return this.parametricElement.getUpdatedCartesianNodalCoordsVector();
  }

  /**
   * Returns the cartesian nodal displacements matrix of this Element.
   * 
   * @return The cartesian nodal displacements matrix.
   */
  public IMatrix getCartesianNodalDisplacementsMatrix() {
    return this.getCartesianNodalDisplacementsMatrix();
  }

  /**
   * Returns the cartesian nodal displacements vector of this Element.
   * 
   * @return The cartesian nodal displacements vector.
   */
  public IVector getCartesianNodalDisplacementsVector() {
    return this.parametricElement.getCartesianNodalDisplacementsVector();
  }

  /**
   * Returns the given point in natural coordinates.
   * 
   * @param aPoint The XYZ coordinates of the point.
   * @return natCoord The natural coordinates of the point.
   */
  public IPoint3d getNaturalCoords(IPoint3d aPoint) {
    return this.parametricElement.getNaturalCoords(aPoint);
  }

  /**
   * @return the problemDriver
   */
  public ProblemDriver getProblemDriver() {
    return this.parametricElement.getProblemDriver();
  }

  /**
   * @param problemDriver the problemDriver to set
   */
  public void setProblemDriver(ProblemDriver problemDriver) {
    this.parametricElement.setProblemDriver(problemDriver);
  }

  /**
   * Sets the problem driver.
   */
  public void setProblemDriver() {
    this.parametricElement.setProblemDriver();
    // Shape oldShape = this.getShape(); //store the old shape
    // Shape newShape = new EnrichedShape(); //make the new shape (now the
    // shape is enriched)
    // newShape.setOriginalShape(oldShape); //store the old shape into the
    // enrichedShape (will be important to construct the shapeFuction)
    // this.elm.setShape(newShape); //now the shape is enriched too
  }

  /**
   * Returns the Shape of this Element.
   * 
   * @return The Shape of this Element.
   */
  public Shape getShape() {
    return this.parametricElement.getShape();
  }

  /**
   * Sets the Shape of this Element.
   * 
   * @param a The Shape of this Element.
   */
  public void setShape(Shape a) {
    this.parametricElement.setShape(a);
  }

  /**
   * Return the Internal Variables in a provided point.
   * 
   * @param dg The Degeneration located in the point.
   * @return The IVector containing the Internal Variables in a provided point
   */
  public IVector getPointInternalVariables(Degeneration dg) {
    return this.parametricElement.getPointInternalVariables(dg);
  }

  /**
   * Return the IMatrix containing the Internal Variables in all element nodes.
   * This method places all Internal Variables at each node in one column of
   * output matrix.
   * 
   * @return nodalInternalVar The Internal Variables in all element nodes.
   */
  public IMatrix getNodalPointInternalVariables() {
    IMatrix c = this.parametricElement.getCartesianNodalCoordsMatrix();
    // IMatrix nat = this.getShape().getNaturalNodalCoords();
    IMatrix natCoords = getShape().getNaturalNodalCoords();
    int numberRow = getAnalysisModel().getNumberOfInternalVariables();
    int numberColumn = natCoords.getNumCol();
    IMatrix nodalInternalVar = new IMatrix(numberRow, numberColumn);
    double[] aNodeNatCoord = new double[natCoords.getNumRow()];
    // to nodal points
    // for (int i = 0; i < this.getIncidence().size(); i++) {
    for (int i = 0; i < natCoords.getNumCol(); i++) {
      // to natural coords. (xi, eta, zeta)
      for (int j = 0; j < natCoords.getNumRow(); j++) {
        // aNodeNatCoord[j] = natCoords.getElement(j, i);
        aNodeNatCoord[j] = c.getElement(i, j);
      }
      // nodalInternalVar.setColumn(i,
      // this.getPointInternalVariables((MfreeNode)
      // this.getIncidence().get(i).getNode()));
      nodalInternalVar.setColumn(i, this.parametricElement.getPointInternalVariables(aNodeNatCoord));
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
    IMatrix c = this.parametricElement.getCartesianNodalCoordsMatrix();
    // TODO instead, passes the incidence node
    IMatrix natCoords = getShape().getNaturalNodalCoords();
    IMatrix nodalDualInternalVar = new IMatrix(getAnalysisModel().getNumberOfDualInternalVariables(),
        natCoords.getNumCol());
    double[] aNodeNatCoord = new double[natCoords.getNumRow()];
    // this for is to look for all nodal points
    for (int i = 0; i < natCoords.getNumCol(); i++) {
      // this for is to look for the coordinates xi, eta, zeta.
      for (int j = 0; j < natCoords.getNumRow(); j++) {
        // aNodeNatCoord[j] = natCoords.getElement(i, j);
        aNodeNatCoord[j] = c.getElement(i, j);
      }
      nodalDualInternalVar.setColumn(i, this.parametricElement.getPointDualInternalVariables(aNodeNatCoord));
    }
    return nodalDualInternalVar;
  }
}
