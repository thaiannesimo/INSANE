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

package br.ufmg.dees.insane.model.mfreemodel.node;

import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.mfreemodel.MfreeModel;
import br.ufmg.dees.insane.model.mfreemodel.influencedomain.InfluenceDomain;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.IntPointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;
import br.ufmg.dees.insane.util.weightfunction.WeightFunction;
import br.ufmg.dees.insane.util.xfem.Segment;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.TreeSet;

/**
 * A class representing a Mesh Free node (or field node).
 *
 * @author Ramon Silva, Roque Pitangueira
 * @since April 2008, last modified September 2009
 */

public class MfreeNode extends Node implements java.io.Serializable, Comparable<MfreeNode> {

  private static final long serialVersionUID = 1L;

  /** The DOF Labels. */
  private StringPointValues dofLables;

  /** The DOF indexes of this node according with global analysis model. */
  private IntPointValues globalDOFIndexes;

  // /** Flag indicating whether this node is active or not. */
  // private BooleanPointValues activeNode;

  /** Whether this mesh free node is active or not. */
  public static final String ACTIVE = "ACTIVE";

  /** Crack treatment strategy in meshfree. */
  private int crackTreatment;

  /** Nodes MLS solution parameters. */
  public static final String MLS_PARAMETERS = "MLS_PARAMETERS";

  /** Nodes MLS solution parameters. */
  public static final String VORONOIVERTICES = "VORONOI_VERTICES";

  /** The integration domain of this free node. */
  private Element nodalIntegrationCell;

  /** The matrixes B of the support domain of this node availed at this node. */
  private IMatrix matrixesB;

  /** The nodal integration weight for line integration. */
  private double nodalIntegrationWeight = 0.0;

  /**
   * The nodal integration weight to set.
   * 
   * @param nodalIntegrationWeight the weight
   */
  public void setNodalIntegrationWeight(double nodalIntegrationWeight) {
    this.nodalIntegrationWeight = nodalIntegrationWeight;
  }

  /**
   * 
   * @return The nodal integration weight
   */
  public double getNodalIntegrationWeight() {
    return nodalIntegrationWeight;
  }

  /**
   * Constructs a free node.
   */
  public MfreeNode() {
    super();
    // super.clone();
    // this.elementNodeValues = new HashMap<String, Object>(3);
  }

  /**
   * Constructs a free node given a 3D point.
   * 
   * @param n point 3d.
   */
  public MfreeNode(IPoint3d n) {
    super(n);
    // this.setPoint(n);
    // this.setNodeValues(new HashMap<String, Object>(3));
  }

  /**
   * Constructs a free node given a Node.
   * 
   * @param n Node used to construct a mesh free node.
   */
  public MfreeNode(Node n) {
    super(n);
    this.setNodeValues(n.getNodeValues());
    this.setLabel(n.getLabel());
  }

  /**
   * Constructs a mesh free node given a MfreeNode.
   * 
   * @param n MfreeNode used to construct a mesh free node.
   */
  public MfreeNode(MfreeNode n) {
    super(n);
    this.setNodeValues(n.getNodeValues());
    this.setLabel(n.getLabel());
    this.setShapeFunctions(n.getShapeFunctions());
    this.setInfluenceDomain(n.getInfluenceDomain());
    this.setGlobalDOFIndexes(n.getGlobalDOFIndexes());
    this.setSupportDomain(n.getSupportDomain());
    this.setWeightFunction(n.getWeightFunction());
  }

  /**
   * The weight function.
   */
  private WeightFunction wf;

  /**
   * @return the dofLables
   */
  public StringPointValues getDofLables() {
    return dofLables;
  }

  /**
   * @param dofLables the dofLables to set
   */
  public void setDofLables(StringPointValues dofLables) {
    this.dofLables = dofLables;
  }

  /**
   * @return the globalDOFIndexes
   */
  public IntPointValues getGlobalDOFIndexes() {
    return globalDOFIndexes;
  }

  /**
   * @param globalDOFIndexes the globalDOFIndexes to set
   */
  public void setGlobalDOFIndexes(IntPointValues globalDOFIndexes) {
    this.globalDOFIndexes = globalDOFIndexes;
  }

  // /**
  // * @return Returns true if Mfree node is active, false otherwise.
  // */
  // public BooleanPointValues getNodeActive() {
  // return activeNode;
  // }
  //
  // /**
  // * @param active Sets this mfree node is active.
  // */
  // public void setNodeActive(BooleanPointValues active) {
  // this.activeNode = active;
  // }

  // /**
  // * The geometry of this Influence Domain.
  // */
  // private Geometry geom;
  //
  // /**
  // * Returns the geometry of this Influence Domain.
  // * @return the geometry of this Influence Domain.
  // */
  // public Geometry getGeometry() {
  // return this.geom;
  // }
  //
  // /**
  // * Sets the geometry of this Influence Domain.
  // * @param idGeom the geometry of this Influence Domain to set.
  // */
  // public void setGeometry(Geometry idGeom) {
  // this.geom = idGeom;
  // }

  /**
   * @param weightFunction the weight function to set.
   */
  public void setWeightFunction(WeightFunction weightFunction) {
    this.wf = weightFunction;
  }

  /**
   * @return The weight function.
   */
  public WeightFunction getWeightFunction() {
    return this.wf;
  }

  // /**
  // * Copy constructor for a free node.
  // * @param n the node to be copied.
  // */
  // public MfreeNode(MfreeNode n) {
  // this.nodeWeight = n.getWeight();
  // }
  //

  /** Node's support domain. */
  private ArrayList<MfreeNode> sd;

  /**
   * Gets the node's support domain.
   * 
   * @return The support domain for this node.
   */
  public ArrayList<MfreeNode> getSupportDomain() {
    return this.sd;
  }

  /**
   * Sets the node's support domain.
   * 
   * @param nsd This node support domain.
   */
  public void setSupportDomain(ArrayList<MfreeNode> nsd) {
    this.sd = nsd;
  }

  /** Node's mesh free shape functions and their first derivatives. */
  private IMatrix shapeFunctions;

  /**
   * Gets the node's mesh free shape functions and their first derivatives.
   * 
   * @return The node's mesh free shape functions and their first derivatives.
   */
  public IMatrix getShapeFunctions() {
    return shapeFunctions;
  }

  /**
   * Sets the node's mesh free shape functions and their first derivatives.
   * 
   * @param shapeFunctions
   */
  public void setShapeFunctions(IMatrix shapeFunctions) {
    this.shapeFunctions = shapeFunctions;
  }

  /**
   * Finds this node's support domain given an ArrayList of mesh free nodes.
   * 
   * @param domainNodes The ArrayList of all domain mesh free nodes.
   * @return An ArrayList of mesh free nodes forming this node's support domain.
   */
  public ArrayList<MfreeNode> findNodeSupportDomain(ArrayList<MfreeNode> domainNodes) {
    TreeSet<MfreeNode> sn = new TreeSet<MfreeNode>(); // the set of nodes making
                                                      // the cell's support
                                                      // domain
    ListIterator<MfreeNode> nodes = domainNodes.listIterator(); // a node
                                                                // iterator

    // Asks whether point x is inside the influence domain of each node given in
    // domainNodes
    while (nodes.hasNext()) {
      MfreeNode node = nodes.next();
      // if (this.isInside(node)) {
      if (node.isInside(this)) {
        // if (node.isInside(this) &&
        // !(node.getNodeValues(MfreeNode.ACTIVE).getBooleanPointValue(0))) {
        sn.add(node);
      }
    }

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
   * Finds this node's support domain given an ArrayList of mesh free nodes.
   * 
   * @param domainNodes The ArrayList of all domain mesh free nodes.
   * @param listOfSegments A list of segments defining an inner boundary.
   * @return An ArrayList of mesh free nodes forming this node's support domain.
   */
  public ArrayList<MfreeNode> findNodeSupportDomain(ArrayList<MfreeNode> domainNodes, List<Segment> listOfSegments) {
    TreeSet<MfreeNode> sn = new TreeSet<MfreeNode>(); // the set of nodes making
                                                      // the cell's support
                                                      // domain
    ListIterator<MfreeNode> nodes = domainNodes.listIterator(); // a node
                                                                // iterator

    // Asks whether point x is inside the influence domain of each node given in
    // domainNodes
    // System.out.println("MfreeNode # " + this.getLabel());
    while (nodes.hasNext()) {
      MfreeNode node = nodes.next();
      if (node.isInside(this)) {
        // if (this.isInside(node)) {
        Segment sAB = new Segment(node.getPoint(), this.getPoint());
        ListIterator<Segment> segments = listOfSegments.listIterator(); // protected
                                                                        // segment
                                                                        // list
        boolean intersects = false;
        boolean diffractionC = false; // diffraction method point C
        boolean diffractionD = false; // diffraction method point D
        while (segments.hasNext() && !intersects) {
          Segment seg = segments.next();
          if (sAB.properIntersection(seg)) {
            intersects = true;
          }

          if (this.getCrackTreatment() == 2) {
            Segment sAC = new Segment(this.getPoint(), seg.getFirstPoint());
            Segment sAD = new Segment(this.getPoint(), seg.getSecondPoint());

            Segment sCB = new Segment(seg.getFirstPoint(), node.getPoint());
            Segment sDB = new Segment(seg.getSecondPoint(), node.getPoint());

            if ((sAC.getLength() + sCB.getLength()) <= this.getRho()) {
              diffractionC = true;
            }
            if ((sAD.getLength() + sDB.getLength()) <= this.getRho()) {
              diffractionD = true;
            }
          }
          // intersects || true;
          /// System.out.println("Segment (" + node.getLabel() + "," +
          // this.getLabel() + ") intercepts segment ([" +
          // System.out.println(" Node " + node.getLabel() + " is inside the
          // domain of influence of node " + this.getLabel() +
          // " their segment intercepts segment ([" +
          // seg.getFirstPoint().getX() + "," + seg.getFirstPoint().getY() +
          // "],["+
          // seg.getSecondPoint().getX() + "," + seg.getSecondPoint().getY() +
          // "]) ==> node " + node.getLabel() + " not added");

        }
        if (!intersects) {
          sn.add(node);
        }
        if (intersects && (diffractionC || diffractionD)) {
          sn.add(node);
        }
      }
    }

    // // Debug
    // System.out.print("Support for node # " + this.getLabel() + " [");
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
    // System.out.println("] (" + dn.size() + ")");
    return dn;
  }

  /**
   * @return MfCrack
   */
  public int getMfCrack() {
    // TODO Auto-generated method stub
    MfreeModel model = new MfreeModel();
    return model.getMfCrack();
  }

  /** Elements connected to this node. */
  // private ArrayList<Element> elemList;
  private TreeSet<Element> elemList;

  /**
   * Gets the node's connected elements.
   * 
   * @return The list of elements connected to this node.
   */
  public TreeSet<Element> getConnectedElements() {
    // public ArrayList<Element> getConnectedElements() {
    return this.elemList;
  }

  /**
   * Sets the node's connected elements.
   * 
   * @param el This node support domain.
   */
  public void setConnectElements(TreeSet<Element> el) {
    // public void setConnectElements(ArrayList<Element> el) {
    this.elemList = el;
  }

  /**
   * Gets this node's connected element.
   * 
   * @return The the first element connected to this node, if one exists. Return
   *         null otherwise.
   */
  public Element getConnectedElement() {
    if (this.elemList != null) {
      return this.elemList.first();
    } else {
      return null;
    }
  }

  /**
   * Adds an element at this node's connected elements.
   * 
   * @param elem An element to be added.
   */
  public void addElement(Element elem) {
    if (this.elemList == null) {
      this.elemList = new TreeSet<Element>();
      this.elemList.add(elem);
    } else {
      this.elemList.add(elem);
    }
  }

  /** Node's influence domain. */
  private InfluenceDomain id;

  /**
   * Gets the node's influence domain.
   * 
   * @return The influence domain for this node.
   */
  public InfluenceDomain getInfluenceDomain() {
    return this.id;
  }

  /**
   * Sets this node's influence domain. If the influence domain is tensorial,
   * each component determines half the size in positive axis direction.
   * Otherwise, the influence domain is radial, and the first component
   * determines its radius.
   * 
   * @param id The IVector containing the influence domain to set.
   */
  public void setInfluenceDomain(InfluenceDomain id) {
    this.id = id;
  }

  /**
   * @param x The point x.
   * @return The weight function value for this node.
   */
  public double getNodeWeight(IPoint3d x) {
    return this.id.getPointWeight(x, this);
  }

  /**
   * @param x The point x.
   * @return the nodeWeight first derivative w.r.t. (x,y,z)
   */
  public IVector getNodeWeightFirstDerivative(IPoint3d x) {
    return this.id.getPointWeightFirstDerivative(x, this);
  }

  /**
   * Gets the shifted point = (x - this) / rho.
   * 
   * @param x The point x.
   * @return The shifted point corresponding to this node.
   */
  public IPoint3d getShift(IPoint3d x) {
    return this.id.getPointShift(x, this);
  }

  /**
   * Gets rho.
   * 
   * @return rho.
   */
  public double getRho() {
    return this.id.getRho();
  }

  /**
   * Gets rho in "dir" direction.
   * 
   * @param dir
   * @return rho_dir.
   */
  public double getRho(int dir) {
    return this.id.getRho(dir);
  }

  /**
   * Gets rho in "x" direction.
   * 
   * @return rho_x.
   */
  public double getRhoX() {
    return this.id.getRhoX();
  }

  /**
   * Gets rho in "y" direction.
   * 
   * @return rho_y.
   */
  public double getRhoY() {
    return this.id.getRhoY();
  }

  /**
   * Gets rho in "z" direction.
   * 
   * @return rho_z.
   */
  public double getRhoZ() {
    return this.id.getRhoZ();
  }

  /**
   * Asks whether this node is restrained, i.e., if it has at least one
   * restraint.
   * 
   * @return true or false.
   */
  public boolean isRestrained() {
    boolean restrained = false;
    for (int i = 0; i < this.getNumberOfDegreesOfFreedom(); i++) {
      restrained = restrained || this.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(i);
    }
    return restrained;
  }

  /**
   * Asks whether point x is inside the influence domain of the current free
   * node.
   * 
   * @param x A point.
   * @return true or false.
   */
  public boolean isInside(IPoint3d x) {
    return this.id.isInside(x, this);
  }

  /** {@inheritDoc} */
  public int compareTo(MfreeNode x) { // throws ClassCastException {
    // public int compareTo(Object x) throws ClassCastException {
    // return this.getLabel().compareTo(((MfreeNode) x).getLabel());
    // TODO Should explore better ways to compare two nodes
    if (!(x instanceof MfreeNode)) {
      throw new ClassCastException("A Mesh Free Node object expected.");
    }
    // int n = this.getLabel().compareToIgnoreCase(x.getLabel());
    // System.out.println("this " + this.getLabel() + " compares to " +
    // x.getLabel() + " = " + n);
    // int n2 = Integer.parseInt(this.getLabel()) -
    // Integer.parseInt(x.getLabel());
    // System.out.println("this (Integer) " + Integer.parseInt(this.getLabel())
    // + " compares to (Integer)" + Integer.parseInt(x.getLabel()) + " = " +
    // n2);
    return (Integer.parseInt(this.getLabel()) - Integer.parseInt(x.getLabel()));
    // return this.getLabel().compareToIgnoreCase(x.getLabel());
    // return this.hashCode() - x.hashCode();
  }

  /**
   * The method initilizes the unknown variables of the node.
   */
  public void init() {
    // this.setNodeValues(DOF_LABELS, dofLabels);
    StringPointValues dofLabels = this.getDofLables();
    DoublePointValues stateVar = new DoublePointValues();
    DoublePointValues derivedStateVar = new DoublePointValues();
    DoublePointValues secondDerivedStateVar = new DoublePointValues();
    DoublePointValues dualVar = new DoublePointValues();
    DoublePointValues unknowDualVar = new DoublePointValues();
    IntPointValues equations = new IntPointValues();
    DoublePointValues statePar = new DoublePointValues();
    for (int i = 0; i < dofLabels.getSize(); i++) {
      stateVar.addPointValue(0.0);
      derivedStateVar.addPointValue(0.0);
      secondDerivedStateVar.addPointValue(0.0);
      dualVar.addPointValue(0.0);
      unknowDualVar.addPointValue(0.0);
      equations.addPointValue(0);
      statePar.addPointValue(0.0);
    }
    this.setNodeValues(Node.STATE_VARIABLE, stateVar);
    this.setNodeValues(Node.DERIVED_STATE_VARIABLE, derivedStateVar);
    this.setNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE, secondDerivedStateVar);
    this.setNodeValues(Node.UNKNOWN_DUAL_VARIABLE, unknowDualVar);
    this.setNodeValues(Node.EQUATIONS, equations);
    this.setNodeValues(Node.DUAL_VARIABLE, dualVar);
    this.setNodeValues(MfreeNode.MLS_PARAMETERS, statePar);
  }

  /**
   * The method initilizes the unknown variables of the mesh free node.
   * 
   * @param dofLabels The labels of the degrees of freedom of this mesh free
   *          Node.
   */
  @Override
  public void init(PointValues dofLabels) {
    super.init(dofLabels);
    DoublePointValues statePar = new DoublePointValues();
    for (int i = 0; i < dofLabels.getSize(); i++) {
      statePar.addPointValue(0.0);
    }
    this.setNodeValues(MfreeNode.MLS_PARAMETERS, statePar);
    if (this.getNodeValues(MfreeNode.ACTIVE) == null) {
      BooleanPointValues bpv = new BooleanPointValues();
      bpv.addPointValue(false);
      this.setNodeValues(MfreeNode.ACTIVE, bpv);
    }
  }

  /**
   * Assigns initial state.
   */
  @Override
  public void assignInitialState() {
    super.assignInitialState();
    DoublePointValues statePar = new DoublePointValues();
    for (int i = 0; i < this.getNumberOfDegreesOfFreedom(); i++) {
      statePar.addPointValue(0.0);
    }
    this.setNodeValues(MfreeNode.MLS_PARAMETERS, statePar);
    // this.setNodeValues(MfreeNode.ACTIVE, false);
  }

  /**
   * @return crackTreatment
   */
  public int getCrackTreatment() {
    return crackTreatment;
  }

  /**
   * @param crackTreatment crackTreatment
   */
  public void setCrackTreatment(int crackTreatment) {
    this.crackTreatment = crackTreatment;
  }

  /**
   * The integration domain of this node.
   * 
   * @param nodalIntegrationCell The integration cell to set.
   */
  public void setNodalIntegrationCell(Element nodalIntegrationCell) {
    this.nodalIntegrationCell = nodalIntegrationCell;
  }

  /**
   * @return The integration domain of this node.
   */
  public Element getNodalIntegrationCell() {
    return this.nodalIntegrationCell;
  }

  /**
   * 
   * @param b The set of matrixes b of this node availed at this node. The
   *          matrixes are in support domain order.
   */
  public void setMatrixesB(IMatrix b) {
    this.matrixesB = b;
  }

  /**
   * @return The matrixes B of this node availed at this node. The matrixes are
   *         in support domain order.
   */
  public IMatrix getMatrixesB() {
    return matrixesB;
  }
}
