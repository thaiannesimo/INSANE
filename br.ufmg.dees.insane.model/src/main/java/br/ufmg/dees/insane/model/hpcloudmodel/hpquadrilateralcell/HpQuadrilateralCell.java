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

package br.ufmg.dees.insane.model.hpcloudmodel.hpquadrilateralcell;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.PlaneShell;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.element.QuadrilateralCell;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.FlatShellShape;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.hpcloudmodel.shape.HpCloudEnrichedShape;
import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
import br.ufmg.dees.insane.model.mfreemodel.shape.MfreeShape;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.numericalintegration.GaussPoint;
import br.ufmg.dees.insane.util.numericalintegration.IntegrationPoint;
import br.ufmg.dees.insane.util.pointvalues.IntPointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;
import br.ufmg.dees.insane.util.xfem.Segment;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.TreeSet;

/**
 * A class representing a H-p Cloud Quadrilateral cell.
 * 
 * @author Hudson C. Reis Pereira, Felicio Bruzzi Barros, Roque Pitangueira
 * @since Jun 2014
 **/

public class HpQuadrilateralCell extends QuadrilateralCell {

  private static final long serialVersionUID = 1L;

  private ParametricElement parametricElement;

  /** A list of protected inner boundaries. */
  private List<Segment> listOfSegments = new ArrayList<Segment>();

  /** Crack treatment strategy in meshfree. */

  private int crackTreatment;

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
   * Inits this element.
   */
  public void init() {

    // super.init();
    ////////////////////////////////////////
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

    this.setProblemDriver();
    this.setDOFLabels();
    this.initDegenerations();

    ListIterator<Degeneration> dgs = this.getDegenerations().listIterator();
    while (dgs.hasNext()) {
      Degeneration dgn = dgs.next();
      dgn.init();
    }
    // this.setDOFLabels();
    this.setElementGlobalIndexes();
    // this.setProblemDriver

  }

  /**
   * Inits the integration order of this element with the default integration
   * order informed by the shape. If another integration order was previously
   * informed, as to reduce it, this method does nothing.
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

  // /** {@inheritDoc} */
  // @Override
  // public void init() {
  //// initializing integration order
  // int [] integrationOrder = this.parametricElement.getIntegrationOrder();
  //
  //
  // this.initIntegrationOrder();
  //
  // //creating correct number of degenerations
  // int dgNumber = integrationOrder[0];
  // if (integrationOrder[1] != 0) {
  // dgNumber = dgNumber * integrationOrder[1];
  // }
  // if (integrationOrder[2] != 0) {
  // dgNumber = dgNumber * integrationOrder[2];
  // }
  // for (int i = 1; i < dgNumber; i++) {
  // this.addDegeneration(this.getDegenerations().get(0));
  // }
  //
  // super.init();
  // }

  /** {@inheritDoc} */
  public ArrayList<MfreeNode> findCellSupportDomain(ArrayList<MfreeNode> domainNodes) {
    ArrayList<ElementNode> incidence = getIncidence(); // this cell's
    // incidence
    TreeSet<MfreeNode> sn = new TreeSet<MfreeNode>(); // the set of nodes making
                                                      // the cell's
    // support domain
    ListIterator<MfreeNode> nodes = domainNodes.listIterator(); // a node
                                                                // iterator

    // Asks each domain node whether it is inside the influence domain of
    // cell's incidence nodes
    while (nodes.hasNext()) {
      MfreeNode node = nodes.next();
      for (int i = 0; i < incidence.size(); i++) {
        if (node.isInside(incidence.get(i).getPoint())) {
          // if (node.isInside(incidence.get(i).getPoint()) &&
          // !(node.getNodeValues(MfreeNode.ACTIVE).getBooleanPointValue(0)))
          // {
          sn.add(node);
        }
      }
    }
    // // Asks each incidence node whether it is inside the influence domain
    // of cell's incidence nodes
    // for (int i = 0; i < incidence.size(); i++) {
    // Iterator<MfreeNode> in = (((MfreeNode)
    // incidence.get(i)).getSupportDomain()).iterator();
    // while (nodes.hasNext()) {
    // sn.add(nodes.next());
    // }
    // }

    // Eventually, I should convert the TreeSet to an ArrayList since some
    // methods
    // expect such an object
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

  /** {@inheritDoc} */
  public ArrayList<MfreeNode> findCellSupportDomain(ArrayList<MfreeNode> domainNodes, List<Segment> listOfSegments) {
    ArrayList<ElementNode> incidence = getIncidence(); // this cell's
    // incidence
    TreeSet<MfreeNode> sn = new TreeSet<MfreeNode>(); // the set of nodes
    // making the cell's
    // support domain
    ListIterator<MfreeNode> nodes = domainNodes.listIterator(); // a node
    // iterator

    // Asks each domain node whether it is inside the influence domain of
    // cell's incidence nodes
    // System.out.println("Checking intersection for Cell # " +
    // this.getLabel());
    while (nodes.hasNext()) {
      MfreeNode node = nodes.next();
      for (int i = 0; i < incidence.size(); i++) {
        MfreeNode mfNode = (MfreeNode) incidence.get(i).getNode();
        // if (node.isInside(incidence.get(i).getPoint())) {
        // if (mfNode.isInside(node)) {
        if (node.isInside(mfNode)) {
          Segment sAB = new Segment(node.getPoint(), mfNode.getPoint());
          ListIterator<Segment> segments = listOfSegments.listIterator();
          boolean intersects = false;
          boolean diffractionC = false; // diffraction method point C
          boolean diffractionD = false; // diffraction method point D
          while (segments.hasNext() && !intersects) {
            Segment seg = segments.next();
            if (sAB.properIntersection(seg)) {
              intersects = true;
            }

            if (this.getCrackTreatment() == 2) {

              Segment sAC = new Segment(mfNode.getPoint(), seg.getFirstPoint());
              Segment sAD = new Segment(mfNode.getPoint(), seg.getSecondPoint());

              Segment sCB = new Segment(seg.getFirstPoint(), node.getPoint());
              Segment sDB = new Segment(seg.getSecondPoint(), node.getPoint());

              if ((sAC.getLength() + sCB.getLength()) <= mfNode.getRho()) {
                diffractionC = true;
              }
              if ((sAD.getLength() + sDB.getLength()) <= mfNode.getRho()) {
                diffractionD = true;
              }

            }

          }
          if (!intersects) {
            sn.add(node);
          }
          if (intersects && (diffractionC || diffractionD)) {
            sn.add(node);
          }
        }
      }
    }

    // // Debug
    // System.out.print("Support for cell # " + this.getLabel() + " [");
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
      // System.out.print(" " + node.getLabel());
    }
    // System.out.println("]");
    return dn;
  }

  /** {@inheritDoc} */
  @Override
  public TreeSet<MfreeNode> findCellSupportDomain(TreeSet<MfreeNode> domainNodes) {
    ArrayList<ElementNode> incidence = getIncidence(); // this cell's
    // incidence
    TreeSet<MfreeNode> sn = new TreeSet<MfreeNode>(); // the set of nodes
    // making the cell's
    // support domain
    Iterator<MfreeNode> nodes = domainNodes.iterator(); // a node iterator

    // Asks each domain node whether it is inside the influence domain of
    // cell's incidence nodes
    while (nodes.hasNext()) {
      MfreeNode node = nodes.next();
      for (int i = 0; i < incidence.size(); i++) {
        MfreeNode mfNode = (MfreeNode) incidence.get(i).getNode();
        // if (node.isInside(incidence.get(i).getPoint())) {
        if (mfNode.isInside(node)) {
          sn.add(node);
        }
      }
    }

    // System.out.println("cell # " + this.getLabel() + " contains :");
    // Iterator<MfreeNode> sni = sn.iterator();
    // while (sni.hasNext()) {
    // MfreeNode node = sni.next();
    // System.out.print(" " + node.getLabel());
    // }
    // System.out.println();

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

  /** {@inheritDoc} */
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

    // System.out.println("Point: " + x.getX() + " " + x.getY() + " Domain: " +
    // str);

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

  /**
   * @param x point 3d
   * @param cellSupportNodes support cells
   * @param listOfSegments segments
   * @return mf nodes.
   */
  public ArrayList<MfreeNode> findPointSupportDomain(IPoint3d x, ArrayList<MfreeNode> cellSupportNodes,
      List<Segment> listOfSegments) {
    TreeSet<MfreeNode> sn = new TreeSet<MfreeNode>(); // the set of nodes
    // making the cell's
    // support domain
    ListIterator<MfreeNode> nodes = cellSupportNodes.listIterator(); // a
    // node
    // iterator
    String str = "";
    // Asks whether point x is inside the influence domain of each node
    // given in domainNodes
    while (nodes.hasNext()) {
      MfreeNode node = nodes.next();
      if (node.isInside(x)) {
        // if (node.isInside(x) &&
        // !(node.getNodeValues(MfreeNode.ACTIVE).getBooleanPointValue(0)))
        // {
        Segment sAB = new Segment(node.getPoint(), x);
        ListIterator<Segment> segments = listOfSegments.listIterator();
        boolean intersects = false;
        boolean diffractionC = false; // diffraction method point C
        boolean diffractionD = false; // diffraction method point D
        while (segments.hasNext() && !intersects) {
          Segment seg = segments.next();
          if (sAB.properIntersection(seg)) {
            intersects = true;
          }

          if (this.getCrackTreatment() == 2) {

            Segment sAC = new Segment(x, seg.getFirstPoint());
            Segment sAD = new Segment(x, seg.getSecondPoint());

            Segment sCB = new Segment(seg.getFirstPoint(), node.getPoint());
            Segment sDB = new Segment(seg.getSecondPoint(), node.getPoint());

            if ((sAC.getLength() + sCB.getLength()) <= node.getRho()) {
              diffractionC = true;
            }
            if ((sAD.getLength() + sDB.getLength()) <= node.getRho()) {
              diffractionD = true;
            }
          }

        }
        if (!intersects) {
          sn.add(node);
          str = str + node.getLabel() + " ";
        }
        if (intersects && (diffractionC || diffractionD)) {
          sn.add(node);
        }
      }
    }
    // System.out.println("Point 3D: " + x.getX() + " " + x.getY() + " Domain: "
    // + str);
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

  /** {@inheritDoc} */
  @Override
  public TreeSet<MfreeNode> findPointSupportDomain(IPoint3d x, TreeSet<MfreeNode> cellSupportNodes) {
    TreeSet<MfreeNode> sn = new TreeSet<MfreeNode>(); // the set of nodes
    // making the cell's
    // support domain
    Iterator<MfreeNode> nodes = cellSupportNodes.iterator(); // a node
    // iterator

    // Asks whether point x is inside the influence domain of each node
    // given in domainNodes
    while (nodes.hasNext()) {
      MfreeNode node = nodes.next();
      if (node.isInside(x)) {
        sn.add(node);
      }
    }

    // // Eventually, I should convert the TreeSet to an ArrayList since
    // some methods
    // // expect such an object
    // // TODO Think about changing this decision by replacing these
    // methods' signatures
    // ArrayList<MfreeNode> dn = new ArrayList<MfreeNode>(sn.size());
    // Iterator<MfreeNode> nodeIterator = sn.iterator();
    // while (nodeIterator.hasNext()) {
    // MfreeNode node = nodeIterator.next();
    // dn.add(node);
    // }
    // return dn;
    return sn;
  }

  /** {@inheritDoc} */
  @Override
  public int[] getCellLocalEquationsNumber() {
    // TreeSet<MfreeNode> csd = getSupportDomain();
    ArrayList<MfreeNode> csd = getSupportDomain();
    int[] localEquations = new int[csd.size()];
    int neq = 0;
    int j = 0;
    Iterator<MfreeNode> nodeIterator = csd.iterator();
    while (nodeIterator.hasNext()) {
      MfreeNode node = nodeIterator.next();
      int nDOF = node.getNumberOfDegreesOfFreedom();
      for (int i = 0; i < nDOF; i++) {
        neq++;
        if (node.getNodeValues(MfreeNode.EQUATIONS).getIntPointValue(0) == 0) {

        }
      }
      localEquations[j] = neq;
      j++;
    }
    return localEquations;
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfDegreesOfFreedom() {

    ListIterator<MfreeNode> nds = this.getSupportDomain().listIterator();
    int ndf = 0;
    while (nds.hasNext()) {
      MfreeNode mfNode = (MfreeNode) nds.next();
      ndf += mfNode.getNumberOfDegreesOfFreedom(); // retorna o numero de graus
                                                   // de liberdade do elemento
    }
    // return
    // this.getAnalysisModel().getNumberOfDOF(this.getSupportDomain().size());
    return ndf;
  }

  // /**
  // * Inits this element.
  // */
  // @Override
  // public void init() {
  // super.init();
  // this.initDegenerations();
  // ListIterator<Degeneration> dgs = this.getDegenerations().listIterator();
  // // this.degenerations.listIterator();
  // while (dgs.hasNext()) {
  // Degeneration dgn = dgs.next();
  // dgn.init();
  // }
  // this.setDOFLabels();
  // this.setElementGlobalIndexes();
  // }

  /**
   * Sets DOF labels.
   */
  @Override
  public void setDOFLabels() {
    // TreeSet<MfreeNode> incidence = getSupportDomain();
    ArrayList<MfreeNode> incidence = getSupportDomain();
    ArrayList<StringPointValues> nodalDOFlabels = this.getAnalysisModel().getDOFLabels(incidence.size());
    // ListIterator<ElementNode> nodes = incidence.listIterator();
    Iterator<MfreeNode> nodes = incidence.iterator();
    int i = 0;
    StringPointValues oldDOFs = new StringPointValues();
    StringPointValues newDOFs = new StringPointValues();
    while (nodes.hasNext()) {
      // ElementNode node = nodes.next();
      MfreeNode node = nodes.next();
      newDOFs = nodalDOFlabels.get(i);
      node.setDofLables(newDOFs);
      // System.out.println(node.getNodeValues(Node.DOF_LABELS));
      // System.out.println(node.getNodeValues(MfreeNode.MLS_PARAMETERS));
      if (node.getNodeValues(Node.DOF_LABELS) == null) {
        this.getMfreeNode(i).init(newDOFs);
      } else {
        oldDOFs = (StringPointValues) node.getNodeValues(Node.DOF_LABELS);
        if (newDOFs.getSize() > oldDOFs.getSize()) {
          this.getMfreeNode(i).init(newDOFs);
        } else { // HpCloud
          this.getMfreeNode(i).init(oldDOFs); // HpCloud
        }
      }
      i++;
    }
  }

  /**
   * Sets the dof indexes in the element according with global analysis model.
   * <p>
   * Method must be called after the method init() of the element.
   * 
   */
  @Override
  public void setElementGlobalIndexes() {
    // private void setElementGlobalIndexes() {

    MfreeNode node;
    // ListIterator<ElementNode> nodes = this.getIncidence().listIterator();
    Iterator<MfreeNode> nodes = getSupportDomain().iterator();
    while (nodes.hasNext()) {
      node = nodes.next();
      StringPointValues dofLabels = node.getDofLables();
      int nDOF = dofLabels.getSize();
      IntPointValues indexes = new IntPointValues();
      for (int j = 0; j < nDOF; j++) {
        int index = this.getGlobalAnalysisModel().getDOFindex(dofLabels.getStringPointValue(j), nDOF);
        indexes.addPointValue(index);
      }
      node.setGlobalDOFIndexes(indexes);
    }
  }

  /**
   * Returns the Node in the specified position of the incidence of this
   * Element.
   * 
   * @param a The position of the desired Node in the incidence.
   * @return The Node in the specified position of the incidence of this
   *         Element.
   */
  // @Override
  public MfreeNode getMfreeNode(int a) {
    // return (incidence.get(a));
    return getSupportDomain().get(a);
  }

  /**
   * Returns the Node with the specified label.
   * 
   * @param a The label of the desired Node.
   * @return The Node with the specified label.
   */
  // @Override
  public MfreeNode getMfreeNode(String a) {
    MfreeNode node;
    // ListIterator<MfreeNode> nodes = getSupportDomain().listIterator();
    Iterator<MfreeNode> nodes = getSupportDomain().iterator();
    while (nodes.hasNext()) {
      node = nodes.next();
      if (node.getLabel().equals(a)) {
        return (node);
      }
    }
    return (null);
  }

  /**
   * Cell's list of all coupling elements.
   */
  private ArrayList<Element> couplingElementsList;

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
   * This cell's coupling element.
   */
  private Element couplingElement;

  /**
   * Gets this cell's coupling element.
   * 
   * @return couplingElement This cell's coupling element.
   */
  public Element getCouplingElement() {
    return couplingElement;
  }

  /**
   * Sets this cell's coupling element.
   * 
   * @param couplingElement This cell coupling element.
   */
  public void setCouplingElement(Element couplingElement) {
    this.couplingElement = couplingElement;
  }

  /** {@inheritDoc} */
  @Override
  public void initDegenerations() {
    // begin debug
    // if (this.getLabel().equalsIgnoreCase("C44")) {
    // System.exit(0);
    // }
    // System.out.print("Cell " + this.getLabel() + " has " +
    // this.getSupportDomain().size() +
    // " nodes inside its support domain: ");
    // Iterator <MfreeNode> cellSupp = this.getSupportDomain().iterator();
    // while (cellSupp.hasNext()) {
    // MfreeNode node = cellSupp.next();
    // System.out.print(node.getLabel() + " ");
    // }
    // System.out.println();
    // end debug
    MfreeShape mfShape = this.getMfreeShape();

    // HpCloudEnrichedShape enrichedShape = (HpCloudEnrichedShape)
    // this.getMfreeShape();
    // this.setProblemDriver();
    ////////////////////////////////////////////////////////////////////////

    HpCloudEnrichedShape enrichedShape = (HpCloudEnrichedShape) this.getMfreeShape();

    ///////////////////////////////////////////////////////////////////////

    int k = 1;
    IntegrationPoint ip = new GaussPoint();
    for (int i = 0; i < (this.getIntegrationOrder()[0]); i++) {
      for (int j = 0; j < (this.getIntegrationOrder()[1]); j++) {
        Representation representation = new Representation();
        INaturalCoords nc = new INaturalCoords();
        nc.setCsi1(ip.getCoord(this.getIntegrationOrder()[0] - 1, i));
        nc.setCsi2(ip.getCoord(this.getIntegrationOrder()[0] - 1, j));
        representation.setNaturalcoords(nc);
        representation.setWeight(
            ip.getWeight(this.getIntegrationOrder()[0] - 1, i) * ip.getWeight(this.getIntegrationOrder()[0] - 1, j));

        // Aqui é setado o analysis model da representation - Débora 11/08/2015
        representation.setAnalysisModel(this.getAnalysisModel());

        representation.setCm(this.getConstitutiveModel());
        (this.getDegenerations().get(k - 1)).setRepresentation(representation);
        (this.getDegenerations().get(k - 1)).setLabel("IP-" + k);
        // Mesh free settings
        HashMap<String, Object> meshFreeValues = new HashMap<String, Object>(4);
        meshFreeValues.put(Degeneration.COUPLING_ELEMENT, this.getCouplingElement());
        IPoint3d xq = new IPoint3d(this.getCartesianPointCoords(nc.toDouble()).toDoubleArray());
        // System.out.print("*");
        // TODO Pesquisa segmento (ponto gauss + n��) interceptando lista
        // de segmentos determinante pr��ximo de zero. verificar

        ArrayList<MfreeNode> degsd = findPointSupportDomain(xq, getSupportDomain(), getListOfSegments());

        // ArrayList<MfreeNode> degsd = new ArrayList<MfreeNode>();

        // for (int l = 0; l < this.getIncidence().size(); l++) {
        // degsd.add((MfreeNode) this.getIncidence().get(l).getNode());
        // }

        // System.out.println("Point 3D: " + xq.getX() + " " + xq.getY());

        // System.out.print("%");
        // ArrayList<MfreeNode> degsd = this.findPointSupportDomain(xq,
        // this.getSupportDomain());
        // ArrayList<MfreeNode> degsd = this.getSupportDomain();

        // // Begin debug
        // System.out.format("IP%d(%d) @(%6.3f, %6.3f) [", k,
        // degsd.size(), xq.getX(), xq.getY());
        // System.out.println((this.getDegenerations().get(k -
        // 1)).getLabel() + " (" + nc.getCsi1() + "," + nc.getCsi2() +
        // "): i = " + i + " j = " + j + " has => " + degsd.size() +
        // " nodes");
        // System.out.println((this.getDegenerations().get(k -
        // 1)).getLabel() + " (" + nc.getCsi1() + "," + nc.getCsi2() +
        // ") / (" + xq.getX() + "," + xq.getY() + ") => has " +
        // degsd.size() + " nodes inside its support domain");
        // Iterator <MfreeNode> itNodes = degsd.iterator();
        // while (itNodes.hasNext()) {
        // MfreeNode node = itNodes.next();
        // System.out.print(node.getLabel() + " ");
        // }
        // System.out.println("]");
        // End debug

        meshFreeValues.put(Degeneration.SUPPORT_DOMAIN, degsd);
        // meshFreeValues.put(Degeneration.SHAPE_FUNCTIONS,
        // mfShape.getShapeFunction(xq, degsd, couplingElement));
        IMatrix natCoords = getShape().getNaturalNodalCoords();
        Element superElement = getShape().getElement();
        // ArrayList<Degeneration> cellDegeneration = this.getDegenerations();
        // this.getParametricElm();
        enrichedShape.setElement(superElement);
        meshFreeValues.put(Degeneration.SHAPE_FUNCTIONS, enrichedShape.getShapeFunction(xq, degsd, couplingElement,
            parametricElement, parametricElement.getAnalysisModel()));
        //////////////////////////////////////////////////////////////////////////////////////////////////////

        if ((i == 0 || i == (this.getIntegrationOrder()[0] - 1))
            && (j == 0 || j == (this.getIntegrationOrder()[1] - 1))) {
          meshFreeValues.put(Degeneration.SHOULD_PERSIST, true); // persists
          // only
          // corners
          // values
        } else {
          meshFreeValues.put(Degeneration.SHOULD_PERSIST, false);
        }
        // System.out.println((this.getDegenerations().get(k -
        // 1)).getLabel() + " (" + nc.getCsi1() + "," + nc.getCsi2() +
        // "): i = " + i + " j = " + j + " => " +
        // meshFreeValues.get(Degeneration.SHOULD_PERSIST));
        (this.getDegenerations().get(k - 1)).setMeshFreeValues(meshFreeValues);
        // end mesh free settings
        k++;
      }
    }
    // System.out.println();
  }

  /**
   * // * Return the IMatrix containing the Internal Variables in all element //
   * * nodes. This method places all Internal Variables at each node in one // *
   * column of output matrix. // * // * @return nodalInternalVar The Internal
   * Variables in all element nodes. //
   */
  // public IMatrix getNodalPointInternalVariables() {
  // IMatrix c = this.getCartesianNodalCoordsMatrix();
  // //IMatrix nat = this.getShape().getNaturalNodalCoords();
  // IMatrix natCoords = getShape().getNaturalNodalCoords();
  // int numberRow = getAnalysisModel().getNumberOfInternalVariables();
  // int numberColumn = natCoords.getNumCol();
  // IMatrix nodalInternalVar = new IMatrix(numberRow, numberColumn);
  // double[] aNodeNatCoord = new double[natCoords.getNumRow()];
  // // to nodal points
  // // for (int i = 0; i < this.getIncidence().size(); i++) {
  // for (int i = 0; i < natCoords.getNumCol(); i++) {
  // // to natural coords. (xi, eta, zeta)
  // for (int j = 0; j < natCoords.getNumRow(); j++) {
  // // aNodeNatCoord[j] = natCoords.getElement(j, i);
  // aNodeNatCoord[j] = c.getElement(i, j);
  // }
  // // nodalInternalVar.setColumn(i,
  // // this.getPointInternalVariables((MfreeNode)
  // // this.getIncidence().get(i).getNode()));
  // nodalInternalVar.setColumn(i,
  // this.getPointInternalVariables(aNodeNatCoord));
  // }
  // return nodalInternalVar;
  // }

  // /**
  // * Return the Stresses in a provided point.
  // *
  // * @param a The array containing the tree natural coordinates of point.
  // * @return sigma The IVector containing the dual internal variables in a
  // provided point
  // * @throws Exception An Exception can be thrown
  // */
  // public IVector getPointDualInternalVariables(double[] a) throws Exception
  // {
  // return
  // degenerations.get(0).mountDualInternalVariableVector(this.getPointInternalVariables(a));
  // }

  // /**
  // * Return the IMatrix containing the Internal Variables in all element
  // * nodes. This method places all Internal Variables at each node in one
  // * column of output matrix.
  // *
  // * @return nodalInternalVar The Internal Variables in all element nodes.
  // * @throws Exception An Exception can be thrown
  // */
  // public IMatrix getNodalPointDualInternalVariables() throws Exception {
  // IMatrix c = this.getCartesianNodalCoordsMatrix();
  // // TODO instead, passes the incidence node
  // IMatrix natCoords = getShape().getNaturalNodalCoords();
  // IMatrix nodalDualInternalVar = new
  // IMatrix(getAnalysisModel().getNumberOfDualInternalVariables(),
  // natCoords.getNumCol());
  // double[] aNodeNatCoord = new double[natCoords.getNumRow()];
  // // this for is to look for all nodal points
  // for (int i = 0; i < natCoords.getNumCol(); i++) {
  // // this for is to look for the coordinates xi, eta, zeta.
  // for (int j = 0; j < natCoords.getNumRow(); j++) {
  // // aNodeNatCoord[j] = natCoords.getElement(i, j);
  // aNodeNatCoord[j] = c.getElement(i, j);
  // }
  // nodalDualInternalVar.setColumn(i,
  // this.getPointDualInternalVariables(aNodeNatCoord));
  // }
  // return nodalDualInternalVar;
  // }

  /**
   * Return the IMatrix containing the Extrapolated Internal Variables in all
   * element nodes. This method places all Extrapolated Internal Variables at
   * each node in one column of output matrix.
   * 
   * @return nodalInternalVar The Extrapolated Internal Variables in all element
   *         nodes.
   */
  public IMatrix getExtrapolatedNodalPointInternalVariables() {
    ArrayList<INaturalCoords> coords = new ArrayList<INaturalCoords>();
    ArrayList<Degeneration> degenerations = this.getDegenerations();
    int numDegToExtrapolate = 0;
    for (int i = 0; i < degenerations.size(); i++) {
      Degeneration dg = degenerations.get(i);
      if ((Boolean) dg.getMeshFreeValues().get(Degeneration.SHOULD_PERSIST)) {
        numDegToExtrapolate++;
      }
    }
    // System.out.println("Cell # " + this.getLabel() +
    // " number of data to extrapolate: " + numDegToExtrapolate);
    IMatrix allValues = new IMatrix(getAnalysisModel().getNumberOfInternalVariables(), numDegToExtrapolate);
    // IMatrix allValues = new
    // IMatrix(getAnalysisModel().getNumberOfInternalVariables(),
    // degenerations.size());
    int count = 0;
    for (int i = 0; i < degenerations.size(); i++) {
      Degeneration dg = (degenerations.get(i));
      if ((Boolean) dg.getMeshFreeValues().get(Degeneration.SHOULD_PERSIST)) {
        coords.add(dg.getRepresentation().getNaturalcoords());
        IVector iv = (IVector) dg.getRepresentation().getConstitutiveVariables().get(Degeneration.IVAR);
        for (int j = 0; j < iv.getSize(); j++) {
          allValues.setElement(j, count, iv.getElement(j));
        }
        // System.out.print(count + "[" + dg.getLabel() + "] ");
        count++;
      }
    }
    // System.out.println();
    IMatrix values = new IMatrix(getAnalysisModel().getNumberOfInternalVariables(), this.getIncidence().size());
    for (int i = 0; i < allValues.getNumRow(); i++) {
      ArrayList<Double> a = allValues.getRow(i);
      IVector extrapolated = extrapolatesToNodes(coords, a);
      values.setRow(i, extrapolated);
    }
    return values;
  }

  /**
   * Return the IMatrix containing the Extrapolated Internal Variables in all
   * element nodes. This method places all Extrapolated Internal Variables at
   * each node in one column of output matrix.
   * 
   * @return nodalInternalVar The Extrapolated Internal Variables in all element
   *         nodes.
   * @throws Exception An Exception can be thrown
   */
  public IMatrix getExtrapolatedNodalPointDualInternalVariables() throws Exception {
    ArrayList<INaturalCoords> coords = new ArrayList<INaturalCoords>();
    ArrayList<Degeneration> degenerations = this.getDegenerations();
    int numDegToExtrapolate = 0;
    for (int i = 0; i < degenerations.size(); i++) {
      Degeneration dg = degenerations.get(i);
      if ((Boolean) dg.getMeshFreeValues().get(Degeneration.SHOULD_PERSIST)) {
        numDegToExtrapolate++;
      }
    }
    IMatrix allValues = new IMatrix(getAnalysisModel().getNumberOfDualInternalVariables(), numDegToExtrapolate);
    // IMatrix allValues = new
    // IMatrix(getAnalysisModel().getNumberOfDualInternalVariables(),
    // degenerations.size());
    int count = 0;
    for (int i = 0; i < degenerations.size(); i++) {
      Degeneration dg = (degenerations.get(i));
      if ((Boolean) dg.getMeshFreeValues().get(Degeneration.SHOULD_PERSIST)) {
        coords.add(dg.getRepresentation().getNaturalcoords());
        IVector iv = (IVector) dg.getRepresentation().getConstitutiveVariables().get(Degeneration.DIVAR);
        for (int j = 0; j < iv.getSize(); j++) {
          allValues.setElement(j, count, iv.getElement(j));
        }
        count++;
      }
    }
    IMatrix values = new IMatrix(getAnalysisModel().getNumberOfDualInternalVariables(), this.getIncidence().size());
    for (int i = 0; i < allValues.getNumRow(); i++) {
      ArrayList<Double> a = allValues.getRow(i);
      IVector extrapolated = extrapolatesToNodes(coords, a);
      values.setRow(i, extrapolated);
    }
    return values;
  }

  /**
   * Return the IMatrix containing the Extrapolated damage Variables in all
   * element nodes. This method places all Extrapolated damage Variables at each
   * node in one column of output matrix.
   * 
   * @return nodalDamageVar The Extrapolated damage Variables in all element
   *         nodes.
   * @throws Exception An Exception can be thrown
   */
  public IMatrix getExtrapolatedNodalPointDamageVariables() throws Exception {
    ArrayList<INaturalCoords> coords = new ArrayList<INaturalCoords>();
    ArrayList<Degeneration> degenerations = this.getDegenerations();
    int numDegToExtrapolate = 0;
    for (int i = 0; i < degenerations.size(); i++) {
      Degeneration dg = degenerations.get(i);
      if ((Boolean) dg.getMeshFreeValues().get(Degeneration.SHOULD_PERSIST)) {
        numDegToExtrapolate++;
      }
    }
    IMatrix allValues = new IMatrix(
        ((IVector) degenerations.get(0).getRepresentation().getConstitutiveVariables().get(Degeneration.DAMAGE_VALUES))
            .getSize(),
        numDegToExtrapolate);
    // IMatrix allValues = new IMatrix(((IVector)
    // degenerations.get(0).getRepresentation().getConstitutiveVariables().get(Degeneration.DAMAGE_VALUES)).getSize(),
    // degenerations.size());
    int count = 0;
    for (int i = 0; i < degenerations.size(); i++) {
      Degeneration dg = degenerations.get(i);
      if ((Boolean) dg.getMeshFreeValues().get(Degeneration.SHOULD_PERSIST)) {
        coords.add(dg.getRepresentation().getNaturalcoords());
        IVector iv = (IVector) dg.getRepresentation().getConstitutiveVariables().get(Degeneration.DAMAGE_VALUES);
        for (int j = 0; j < iv.getSize(); j++) {
          allValues.setElement(j, count, iv.getElement(j));
        }
        count++;
      }
    }
    IMatrix values = new IMatrix(
        ((IVector) degenerations.get(0).getRepresentation().getConstitutiveVariables().get(Degeneration.DAMAGE_VALUES))
            .getSize(),
        this.getIncidence().size());
    for (int i = 0; i < allValues.getNumRow(); i++) {
      ArrayList<Double> a = allValues.getRow(i);
      IVector extrapolated = extrapolatesToNodes(coords, a);
      double[] normalizing = new double[extrapolated.getSize()];
      for (int cont = 0; cont < extrapolated.getSize(); cont++) {
        double value = extrapolated.getElement(cont);
        if (value > 1.0) {
          value = 1.0;
        }
        if (value < 0.0) {
          value = 0.0;
        }
        normalizing[cont] = value;
      }
      extrapolated = new IVector(normalizing);
      values.setRow(i, extrapolated);
    }
    return values;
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
        if (nDOF == getGlobalAnalysisModel().getNumberOfDOF(1)) {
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

  /**
   * Returns the nodal state variable of this mesh free cell.
   * 
   * @param sd mf nodes.
   * @return state variables array (e.g. displacements).
   */
  public double[] getStateVariables(ArrayList<MfreeNode> sd) {
    // double[] elmNodeStateVariables = new
    // double[this.getAnalysisModel().getNumberOfDOF(sd.size())];
    // double[] elmNodeStateVariables = new
    // double[this.getNumberOfDegreesOfFreedom()];
    ArrayList<Double> elmNodeStateVariablesArrayList = new ArrayList<Double>();
    ListIterator<MfreeNode> nodesAux = sd.listIterator();
    ListIterator<MfreeNode> nodes = sd.listIterator();
    while (nodesAux.hasNext()) {
      MfreeNode mfreeNode = nodesAux.next();
      int mfDOF = mfreeNode.getNumberOfDegreesOfFreedom();
      for (int i = 0; i < mfDOF; i++) {
        elmNodeStateVariablesArrayList.add(i, 0.0);
      }
    }
    double[] elmNodeStateVariables = new double[elmNodeStateVariablesArrayList.size()];
    // double[] elmNodeStateVariables = new
    // double[(this.getNumberOfDegreesOfFreedom())];
    // ListIterator<MfreeNode> nodes = getSupportDomain().listIterator();
    // ListIterator<ElementNode> nodes = getIncidence().listIterator();
    int j = 0;
    while (nodes.hasNext()) {
      int k = 0;
      MfreeNode node = nodes.next();
      // ElementNode node = nodes.next();
      // PointValues pv = node.getNodeValues(Node.DOF_LABELS);
      // StringPointValues dofLabels = node.getDofLables();
      PointValues pv = node.getNodeValues(Node.DOF_LABELS);
      // int nDOF = dofLabels.getSize();
      int nDOF = pv.getSize();
      int ka = getGlobalAnalysisModel().getNumberOfDOF(1);
      for (int i = 0; i < nDOF; i++) {
        if (nDOF == getGlobalAnalysisModel().getNumberOfDOF(1)) {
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

  /**
   * Return the Internal Variables in a provided point.
   * 
   * @param a The array containing the tree natural coordinates of the point.
   * @return iv The IVector containing the internal variables in a provided
   *         point
   */
  public IVector getPointInternalVariables(double[] a) {
    // System.out.println("getPointInternalVariables(double[" + a[0] + "," +
    // a[1] + "]) called for cell # " + this.getLabel());
    IMatrix c = this.getCartesianNodalCoordsMatrix();
    IPoint3d xq = new IPoint3d(a[0], a[1]);
    // ArrayList<MfreeNode> sd = this.findPointSupportDomain(xq,
    // getSupportDomain());
    ArrayList<MfreeNode> sd = findPointSupportDomain(xq, getSupportDomain(), getListOfSegments());
    IVector displ = new IVector(this.getStateVariables(sd));
    // IVector displ = new IVector(this.getStateVariables());
    AnalysisModel am = getAnalysisModel();
    // Element couplingElement = ((QuadrilateralCell)
    // this).getCouplingElement();
    Element couplingElement = this.getElementContainingPoint(xq, this.getCouplingElementsList());
    IMatrix aux = getMfreeShape().getShapeFunction(xq, sd, couplingElement, parametricElement, null); // aux
    // to
    // phi,
    // dphi
    // IMatrix aux = getMfreeShape().getShapeFunction(xq,
    // getSupportDomain(), couplingElement); // aux to phi, dphi
    // IMatrix aux = getMfreeShape().getShapeFunction(xq,
    // getSupportDomain(), this.getCouplingElementsList()); // aux to phi,
    // dphi
    // IVector phi = new IVector(aux.getNumCol()); // shape function in global
    // coordinates
    // aux.getRow(0, phi);
    // IMatrix dphi = new IMatrix(aux.getNumRow() - 1, aux.getNumCol()); //
    // first
    // derivatives
    // of
    // phi
    // aux.copySubMatrix(1, 0, aux.getNumRow() - 1, aux.getNumCol(), 0, 0,
    // dphi);
    // IMatrix t = am.getTransformationMatrix(sh.getDerivedShapeFunction(a,
    // c), c);
    int originalDOFs = c.getNumCol();
    IMatrix phi = new IMatrix(originalDOFs, aux.getNumCol()); // 11/01/2015
    IMatrix dphi = new IMatrix(aux.getNumRow() - originalDOFs, aux.getNumCol()); // 11/01/2015
    aux.copySubMatrix(0, 0, originalDOFs, aux.getNumCol(), 0, 0, phi); // 11/01/2015
    aux.copySubMatrix(originalDOFs, 0, aux.getNumRow() - originalDOFs, aux.getNumCol(), 0, 0, dphi); // 11/01/2015

    IMatrix matrixB;
    if (am instanceof PlaneShell) {
      Shape ms = ((FlatShellShape) this.getShape()).getMembraneShapeFunction();
      Shape bs = ((FlatShellShape) this.getShape()).getBendingShapeFunction();
      IMatrix cl = ((PlaneShell) am).getLocalCoords(am.getRotationMatrix(null, c), c);
      matrixB = ((PlaneShell) am).getInternalVariablesOperator(ms.getDerivedShapeFunction(a, cl),
          ms.getSecondDerivedShapeFunction(a, cl), ms.getShapeFunction(a, cl), bs.getDerivedShapeFunction(a, cl),
          bs.getSecondDerivedShapeFunction(a, cl), bs.getShapeFunction(a, cl), c);
    } else {
      matrixB = am.getInternalVariablesOperator(dphi, phi, null, c);
      // matrixB =
      // am.getInternalVariablesOperator(sh.getDerivedShapeFunction(a, c),
      // sh.getSecondDerivedShapeFunction(a, c), sh.getShapeFunction(a,
      // c), c);
    }
    matrixB = getDegenerations().get(0).internalVariableOperatorModifier(matrixB);
    // IVector intVarFem = matrixB.mul(t.mul(displ));
    IVector intVarMls = matrixB.mul(displ);
    IVector intVarFem = new IVector(intVarMls.getSize());

    // Gathers element's contribution
    if (couplingElement != null) {
      // Since couplingElement coincides with the integration cell, there
      // is no
      // need to map global to natural space. Use the
      double[] elemNaturalCoords = couplingElement.getNaturalCoords(xq).getCoords();
      // double[] elemNaturalCoords = a;

      // Check whether node is inside this element
      // No need anymore, since if it is a coupled element and coincides
      // with the integration cell,
      // then xq is already inside it.
      boolean insideElement = true;
      for (int i = 0; i < elemNaturalCoords.length; i++) {
        insideElement = insideElement && (Math.abs(elemNaturalCoords[i]) <= (1.0 + 1.0e-8));
        // insideElement = insideElement &&
        // (Math.abs(elemNaturalCoords[i]) <= 1.0);
        // insideElement = insideElement &&
        // (Math.abs(Math.abs(elemNaturalCoords[i]) - 1.0) <= 1.0e-16);
      }

      if (insideElement) {
        Shape femShape = couplingElement.getShape();
        IMatrix elemCartesianNodalCoordsMatrix = couplingElement.getLocalCartesianNodalCoordsMatrix();
        IVector femShapeFunction = femShape.getShapeFunction(elemNaturalCoords, elemCartesianNodalCoordsMatrix);
        IMatrix femDerivedShapeFunction = femShape.getDerivedShapeFunction(elemNaturalCoords,
            elemCartesianNodalCoordsMatrix);
        IMatrix femSecondDerivedShapeFunction = femShape.getSecondDerivedShapeFunction(elemNaturalCoords,
            elemCartesianNodalCoordsMatrix);

        // Evaluate matrix B for FEM
        AnalysisModel femAnalysisModel = couplingElement.getAnalysisModel();
        IMatrix femB = femAnalysisModel.getInternalVariablesOperator(femDerivedShapeFunction,
            femSecondDerivedShapeFunction, femShapeFunction, elemCartesianNodalCoordsMatrix);
        femB = couplingElement.getDegenerations().get(0).internalVariableOperatorModifier(femB);
        // femB =
        // couplingElement.getDegenerations().get(0).internalVariableOperatorModifier(femB);
        IMatrix femMatrixB = new IMatrix(femB.getNumRow(), femB.getNumCol());
        IVector femDispl = new IVector(couplingElement.getStateVariables());

        // Gather element's ACTIVE nodes displacements
        int nodeDOF;
        for (int i = 0; i < couplingElement.getIncidence().size(); i++) {
          nodeDOF = couplingElement.getIncidence().get(i).getNumberOfDegreesOfFreedom();
          if (couplingElement.getIncidence().get(i).getNodeValues(MfreeNode.ACTIVE).getBooleanPointValue(0)) {
            for (int n = 0; n < nodeDOF; n++) {
              for (int j = 0; j < femB.getNumRow(); j++) {
                femMatrixB.setElement(j, i * nodeDOF + n, femB.getElement(j, i * nodeDOF + n));
              }
            }
          }
        }
        intVarFem = femMatrixB.mul(femDispl);
      } // end inside
    } // end while

    intVarMls.add(intVarFem);

    return intVarMls;
    // return (matrixB.mul(displ));
    // return (matrixB.mul(t.mul(displ)));
  }

  /**
   * Return the Internal Variables in a provided point.
   * 
   * @param node The array containing the tree natural coordinates of the point.
   * @return iv The IVector containing the internal variables in a provided
   *         point
   */
  public IVector getPointInternalVariables(MfreeNode node) {
    System.out.println("getPointInternalVariables(MfreeNode node) called for cell # " + this.getLabel());
    IMatrix c = this.getCartesianNodalCoordsMatrix();
    IVector displ = new IVector(this.getStateVariables());
    AnalysisModel am = getAnalysisModel();
    IPoint3d xq = node.getPoint();
    double[] a = node.getCoords();
    // IPoint3d xq = new IPoint3d();
    // xq.setX(a[0]);
    // xq.setY(a[1]);
    // Element couplingElement = ((QuadrilateralCell)
    // this).getCouplingElement();
    Element couplingElement = this.getElementContainingPoint(xq, this.getCouplingElementsList());
    IMatrix aux = node.getShapeFunctions();
    // IMatrix aux = getMfreeShape().getShapeFunction(xq,
    // getSupportDomain(), couplingElement); // aux to phi, dphi
    // IMatrix aux = getMfreeShape().getShapeFunction(xq,
    // getSupportDomain(), this.getCouplingElementsList()); // aux to phi,
    // dphi
    // IVector phi = new IVector(aux.getNumCol()); // shape function in global
    // coordinates
    // aux.getRow(0, phi);
    // IMatrix dphi = new IMatrix(aux.getNumRow() - 1, aux.getNumCol()); //
    // first
    // derivatives
    // of
    // phi
    // aux.copySubMatrix(1, 0, aux.getNumRow() - 1, aux.getNumCol(), 0, 0,
    // dphi);
    // IMatrix t = am.getTransformationMatrix(sh.getDerivedShapeFunction(a,
    // c), c);
    int originalDOFs = c.getNumCol();
    IMatrix phi = new IMatrix(originalDOFs, aux.getNumCol()); // 11/01/2015
    IMatrix dphi = new IMatrix(aux.getNumRow() - originalDOFs, aux.getNumCol()); // 11/01/2015
    aux.copySubMatrix(0, 0, originalDOFs, aux.getNumCol(), 0, 0, phi); // 11/01/2015
    aux.copySubMatrix(originalDOFs, 0, aux.getNumRow() - originalDOFs, aux.getNumCol(), 0, 0, dphi); // 11/01/2015

    IMatrix matrixB;
    if (am instanceof PlaneShell) {
      Shape ms = ((FlatShellShape) this.getShape()).getMembraneShapeFunction();
      Shape bs = ((FlatShellShape) this.getShape()).getBendingShapeFunction();
      IMatrix cl = ((PlaneShell) am).getLocalCoords(am.getRotationMatrix(null, c), c);
      matrixB = ((PlaneShell) am).getInternalVariablesOperator(ms.getDerivedShapeFunction(a, cl),
          ms.getSecondDerivedShapeFunction(a, cl), ms.getShapeFunction(a, cl), bs.getDerivedShapeFunction(a, cl),
          bs.getSecondDerivedShapeFunction(a, cl), bs.getShapeFunction(a, cl), c);
    } else {
      matrixB = am.getInternalVariablesOperator(dphi, phi, null, c);
      // matrixB =
      // am.getInternalVariablesOperator(sh.getDerivedShapeFunction(a, c),
      // sh.getSecondDerivedShapeFunction(a, c), sh.getShapeFunction(a,
      // c), c);
    }
    matrixB = getDegenerations().get(0).internalVariableOperatorModifier(matrixB);
    // IVector intVarFem = matrixB.mul(t.mul(displ));
    IVector intVarMls = matrixB.mul(displ);
    IVector intVarFem = new IVector(intVarMls.getSize());

    // Gathers element's contribution
    if (couplingElement != null) {
      // Since couplingElement coincides with the integration cell, there
      // is no
      // need to map global to natural space. Use the
      // double[] elemNaturalCoords =
      // couplingElement.getNaturalCoords(xq).getCoords();
      double[] elemNaturalCoords = a;

      // Check whether node is inside this element
      // No need anymore, since if it is a coupled element and coincides
      // with the integration cell,
      // then xq is already inside it.
      // boolean insideElement = true;
      // for (int i = 0; i < elemNaturalCoords.length; i++) {
      // insideElement = insideElement && (Math.abs(elemNaturalCoords[i])
      // <= (1.0 + 1.0e-8));
      // // insideElement = insideElement &&
      // (Math.abs(elemNaturalCoords[i]) <= 1.0);
      // // insideElement = insideElement &&
      // (Math.abs(Math.abs(elemNaturalCoords[i]) - 1.0) <= 1.0e-16);
      // }

      // if (insideElement) {
      Shape femShape = couplingElement.getShape();
      IMatrix elemCartesianNodalCoordsMatrix = couplingElement.getLocalCartesianNodalCoordsMatrix();
      IVector femShapeFunction = femShape.getShapeFunction(elemNaturalCoords, elemCartesianNodalCoordsMatrix);
      IMatrix femDerivedShapeFunction = femShape.getDerivedShapeFunction(elemNaturalCoords,
          elemCartesianNodalCoordsMatrix);
      IMatrix femSecondDerivedShapeFunction = femShape.getSecondDerivedShapeFunction(elemNaturalCoords,
          elemCartesianNodalCoordsMatrix);

      // Evaluate matrix B for FEM
      AnalysisModel femAnalysisModel = couplingElement.getAnalysisModel();
      IMatrix femB = femAnalysisModel.getInternalVariablesOperator(femDerivedShapeFunction,
          femSecondDerivedShapeFunction, femShapeFunction, elemCartesianNodalCoordsMatrix);
      femB = couplingElement.getDegenerations().get(0).internalVariableOperatorModifier(femB);
      // femB =
      // couplingElement.getDegenerations().get(0).internalVariableOperatorModifier(femB);
      IMatrix femMatrixB = new IMatrix(femB.getNumRow(), femB.getNumCol());
      IVector femDispl = new IVector(couplingElement.getStateVariables());

      // Gather element's ACTIVE nodes displacements
      int nodeDOF;
      for (int i = 0; i < couplingElement.getIncidence().size(); i++) {
        nodeDOF = couplingElement.getIncidence().get(i).getNumberOfDegreesOfFreedom();
        if (couplingElement.getIncidence().get(i).getNodeValues(MfreeNode.ACTIVE).getBooleanPointValue(0)) {
          for (int n = 0; n < nodeDOF; n++) {
            for (int j = 0; j < femB.getNumRow(); j++) {
              femMatrixB.setElement(j, i * nodeDOF + n, femB.getElement(j, i * nodeDOF + n));
            }
          }
        }
      }
      intVarFem = femMatrixB.mul(femDispl);
      // } // end inside
    } // end while

    intVarMls.add(intVarFem);

    return intVarMls;
    // return (matrixB.mul(displ));
    // return (matrixB.mul(t.mul(displ)));
  }

  /**
   * Return the Internal Variables in a provided point.
   * 
   * @param dg The Degeneration located in the point.
   * @return The IVector containing the Internal Variables in a provided point
   */
  @SuppressWarnings("unchecked")
  public IVector getPointInternalVariables(Degeneration dg) {
    // System.out.println("getPointInternalVariables(Degeneration dg) called for
    // cell # "
    // + this.getLabel());
    double[] a = dg.getRepresentation().getNaturalcoords().toDouble();
    IMatrix c = this.getCartesianNodalCoordsMatrix();
    ArrayList<MfreeNode> degsd = (ArrayList<MfreeNode>) dg.getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
    IVector displ = new IVector(this.getStateVariables(degsd));
    AnalysisModel am = getAnalysisModel();
    IPoint3d xq = new IPoint3d(getCartesianPointCoords(a).toDoubleArray());

    // Element couplingElement = ((QuadrilateralCell)
    // this).getCouplingElement();
    // Element couplingElement = this.getElementContainingPoint(xq,
    // this.getCouplingElementsList());
    int dof = this.getNumberOfDegreesOfFreedom();
    int originalDOFs = this.getCartesianNodalCoordsMatrix().getNumCol();
    // this.getAnalysisModel().

    Element couplingElement = (Element) dg.getMeshFreeValues().get(Degeneration.COUPLING_ELEMENT);
    IMatrix aux = (IMatrix) dg.getMeshFreeValues().get(Degeneration.SHAPE_FUNCTIONS);

    // IMatrix aux = getMfreeShape().getShapeFunction(xq,
    // getSupportDomain(), couplingElement); // aux to phi, dphi
    // IMatrix aux = getMfreeShape().getShapeFunction(xq,
    // getSupportDomain(), getCouplingElementsList()); // aux to phi, dphi
    // IVector phi = new IVector(aux.getNumCol()); // shape function in global
    // coordinates
    // aux.getRow(0, phi);
    // IMatrix dphi = new IMatrix(aux.getNumRow() - 1, aux.getNumCol()); //
    // first
    // derivatives
    // of
    // phi
    // aux.copySubMatrix(1, 0, aux.getNumRow() - 1, aux.getNumCol(), 0, 0,
    // dphi);
    // IMatrix t =
    // am.getTransformationMatrix(shape.getDerivedShapeFunction(a, c), c);

    IMatrix phi = new IMatrix(originalDOFs, aux.getNumCol()); // 11/01/2015
    IMatrix dphi = new IMatrix(aux.getNumRow() - originalDOFs, aux.getNumCol()); // 11/01/2015
    aux.copySubMatrix(0, 0, originalDOFs, aux.getNumCol(), 0, 0, phi); // 11/01/2015
    aux.copySubMatrix(originalDOFs, 0, aux.getNumRow() - originalDOFs, aux.getNumCol(), 0, 0, dphi); // 11/01/2015

    IMatrix matrixB;
    if (am instanceof PlaneShell) {
      Shape ms = ((FlatShellShape) this.getShape()).getMembraneShapeFunction();
      Shape bs = ((FlatShellShape) this.getShape()).getBendingShapeFunction();
      matrixB = ((PlaneShell) am).getInternalVariablesOperator(ms.getDerivedShapeFunction(a, c),
          ms.getSecondDerivedShapeFunction(a, c), ms.getShapeFunction(a, c), bs.getDerivedShapeFunction(a, c),
          bs.getSecondDerivedShapeFunction(a, c), bs.getShapeFunction(a, c), c);
    } else {
      matrixB = am.getInternalVariablesOperator(dphi, phi, null, c);
      // matrixB =
      // am.getInternalVariablesOperator(shape.getDerivedShapeFunction(a,
      // c), shape.getSecondDerivedShapeFunction(a, c),
      // shape.getShapeFunction(a, b), b);
    }
    matrixB = dg.internalVariableOperatorModifier(matrixB);
    IVector intVarMls = matrixB.mul(displ);
    IVector intVarFem = new IVector(intVarMls.getSize());

    // Gathers element's contribution
    if (couplingElement != null) {
      // Since couplingElement coincides with the integration cell, there
      // is no
      // need to map global to natural space. Use the
      double[] elemNaturalCoords = couplingElement.getNaturalCoords(xq).getCoords();
      // double[] elemNaturalCoords = a;

      // Check whether node is inside this element
      // No need anymore, since if it is a coupled element and coincides
      // with the integration cell,
      // then xq is already inside it.
      boolean insideElement = true;
      for (int i = 0; i < elemNaturalCoords.length; i++) {
        insideElement = insideElement && (Math.abs(elemNaturalCoords[i]) <= (1.0 + 1.0e-8));
        // insideElement = insideElement &&
        // (Math.abs(elemNaturalCoords[i]) <= 1.0);
        // insideElement = insideElement &&
        // (Math.abs(Math.abs(elemNaturalCoords[i]) - 1.0) <= 1.0e-16);
      }

      if (insideElement) {
        // foundElement = true;
        Shape femShape = couplingElement.getShape();
        IMatrix elemCartesianNodalCoordsMatrix = couplingElement.getLocalCartesianNodalCoordsMatrix();
        IVector femShapeFunction = femShape.getShapeFunction(elemNaturalCoords, elemCartesianNodalCoordsMatrix);
        IMatrix femDerivedShapeFunction = femShape.getDerivedShapeFunction(elemNaturalCoords,
            elemCartesianNodalCoordsMatrix);
        IMatrix femSecondDerivedShapeFunction = femShape.getSecondDerivedShapeFunction(elemNaturalCoords,
            elemCartesianNodalCoordsMatrix);

        // Evaluate matrix B for FEM
        AnalysisModel femAnalysisModel = couplingElement.getAnalysisModel();
        IMatrix femB = femAnalysisModel.getInternalVariablesOperator(femDerivedShapeFunction,
            femSecondDerivedShapeFunction, femShapeFunction, elemCartesianNodalCoordsMatrix);
        femB = dg.internalVariableOperatorModifier(femB);
        // femB =
        // couplingElement.getDegenerations().get(0).internalVariableOperatorModifier(femB);
        IMatrix femMatrixB = new IMatrix(femB.getNumRow(), femB.getNumCol());
        IVector femDispl = new IVector(couplingElement.getStateVariables());

        // Gather element's ACTIVE nodes displacements
        int nodeDOF;
        for (int i = 0; i < couplingElement.getIncidence().size(); i++) {
          nodeDOF = couplingElement.getIncidence().get(i).getNumberOfDegreesOfFreedom();
          if (couplingElement.getIncidence().get(i).getNodeValues(MfreeNode.ACTIVE).getBooleanPointValue(0)) {
            for (int n = 0; n < nodeDOF; n++) {
              for (int j = 0; j < femB.getNumRow(); j++) {
                femMatrixB.setElement(j, i * nodeDOF + n, femB.getElement(j, i * nodeDOF + n));
              }
            }
          }
        }
        intVarFem = femMatrixB.mul(femDispl);
      } // end inside
    } // end while

    intVarMls.add(intVarFem);

    return intVarMls;

    // IVector res = (matrixB.mul(t.mul(displ)));
    // return res;
  }

  /**
   * Check whether point x is inside one of the elements of elemList.
   * 
   * @param x A query point.
   * @param elemList A list of elements to be searched.
   * @return Returns a reference to an element in case x is inside it, otherwise
   *         returns null.
   */
  public Element getElementContainingPoint(IPoint3d x, ArrayList<Element> elemList) {
    boolean foundElement = false;
    ListIterator<Element> elemIter = elemList.listIterator();
    Element elem = null;
    while (elemIter.hasNext() && !foundElement) {
      elem = elemIter.next();
      double[] elemNaturalCoords = elem.getNaturalCoords(x).getCoords();

      // Check whether x is inside element
      boolean insideElement = true;
      for (int i = 0; i < elemNaturalCoords.length; i++) {
        insideElement = insideElement && (Math.abs(elemNaturalCoords[i]) <= (1.0 + 1.0e-8));
      }
      if (insideElement) {
        foundElement = true;
      } else {
        elem = null;
      }
    }
    return elem;
  }

  /**
   * @return int
   */
  public int getCrackTreatment() {
    return crackTreatment;
  }

  /**
   * @param crackTreatment int
   */
  public void setCrackTreatment(int crackTreatment) {
    this.crackTreatment = crackTreatment;
  }

  /** {@inheritDoc} */
  public void setParametricElm(Element parametricElement) {
    this.parametricElement = ((ParametricElement) parametricElement);
  }

  /** {@inheritDoc} */
  public Element getParametricElm() {
    return this.parametricElement;
  }

  /**
   * Sets the integration order this element.
   * 
   * @param io The integration order to set
   */
  // public void setIntegrationOrder(int[] io) {
  // this.parametricElement.setIntegrationOrder(io);
  // }

  // /**
  // * Gets the integration order this element.
  // * @return The integration order this element
  // */
  // public int[] getIntegrationOrder() {
  // return this.parametricElement.getIntegrationOrder();
  // }

  /**
   * Inits the integration order this element with the default integration order
   * informed by shape. If another integration order was previously informed, as
   * to reduce it, this method does nothing.
   */
  // private void initIntegrationOrder() {
  // int[] integrationOrder = this.parametricElement.getIntegrationOrder();
  // if (integrationOrder == null) {
  // integrationOrder = this.getShape().getDerivedIntegrationOrder();
  // }
  // if (integrationOrder[0] == 0) {
  // int[] defaltIO = this.getShape().getDerivedIntegrationOrder();
  // for (int i = 0; i < defaltIO.length; i++) {
  // integrationOrder[i] = defaltIO[i];
  // }
  // }
  // }

}
