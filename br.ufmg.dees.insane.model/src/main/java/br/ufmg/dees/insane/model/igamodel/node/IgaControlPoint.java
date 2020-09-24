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

package br.ufmg.dees.insane.model.igamodel.node;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.TreeSet;

import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.mfreemodel.MfreeModel;
import br.ufmg.dees.insane.model.mfreemodel.influencedomain.InfluenceDomain;
import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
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

/**
 * A class representing a IGA Control Point.
 * @author Karla Santos, Felício Barros
 * @since June 2020, last modified June 2020
 */

public class IgaControlPoint extends Node implements java.io.Serializable, Comparable<MfreeNode> {
	
	private static final long serialVersionUID = 1L;

	  /** The DOF Labels. */
	  private StringPointValues dofLabels;

	  /** The DOF indexes of this node according with global analysis model. */
	  private IntPointValues globalDofIndexes;

	  /** Whether this mesh free node is active or not. */
//	  public static final String ACTIVE = "ACTIVE";

	  /** Crack treatment strategy in meshfree. */
//	  private int crackTreatment;

	  /** Nodes MLS solution parameters. */
//	  public static final String MLS_PARAMETERS = "MLS_PARAMETERS";

	  /** Nodes MLS solution parameters. */
//	  public static final String VORONOIVERTICES = "VORONOI_VERTICES";

	  /** The integration domain of this free node. */
//	  private Element nodalIntegrationCell;

	  /** The matrixes B of the support domain of this node availed at this node. */
//	  private IMatrix matrixesB;

	  /** The iga control point weight. */
	  private double controlPointWeight;

	  /**
	   * The iga control point weight to set.
	   * @param controlPointWeight the weight
	   */
	  public void setControlPointWeight(double controlPointWeight) {
	    this.controlPointWeight = controlPointWeight;
	  }

	  /**
	   * Returns The nodal integration weight.
	   * @return The nodal integration weight
	   */
	  public double getControlPointWeight() {
	    return controlPointWeight;
	  }

	  /**
	   * Constructs a Iga Control Point.
	   */
	  public IgaControlPoint() {
	    super();
	  }

	  /**
	   * Constructs a Iga Control Point given a 3D point.
	   * @param n point 3d.
	   */
	  public IgaControlPoint(IPoint3d n) {
	    super(n);
	  }

	  /**
	   * Constructs a Iga Control Point given a Node.
	   * @param n Node used to construct a Iga Control Point.
	   */
	  public IgaControlPoint(Node n) {
	    super(n);
	    this.setNodeValues(n.getNodeValues());
	    this.setLabel(n.getLabel());
	  }

	  /**
	   * Constructs a mesh free node given a MfreeNode.
	   * @param n MfreeNode used to construct a mesh free node.
	   */
	  public IgaControlPoint(IgaControlPoint n) {
	    super(n);
	    this.setNodeValues(n.getNodeValues());
	    this.setLabel(n.getLabel());
	    this.setShapeFunctions(n.getShapeFunctions());
//	    this.setInfluenceDomain(n.getInfluenceDomain());
	    this.setGlobalDofIndexes(n.getGlobalDofIndexes());
	//    this.setSupportDomain(n.getSupportDomain());
	//    this.setWeightFunction(n.getWeightFunction());
	  }

	  /**
	   * The weight function.
	   */
//	  private WeightFunction wf;

	  /**
	   * Returns the dofLabels.
	   * @return the dofLabels
	   */
	  public StringPointValues getDofLabels() {
	    return dofLabels;
	  }

	  /**
	   * Sets the dofLabels.
	   * @param dofLabels the dofLabels to set
	   */
	  public void setDofLabels(StringPointValues dofLabels) {
	    this.dofLabels = dofLabels;
	  }

	  /**
	   * Returns the globalDOFIndexes.
	   * @return the globalDOFIndexes
	   */
	  public IntPointValues getGlobalDofIndexes() {
	    return globalDofIndexes;
	  }

	  /**
	   * Sets the globalDOFIndexes.
	   * @param globalDofIndexes the globalDOFIndexes to set
	   */
	  public void setGlobalDofIndexes(IntPointValues globalDofIndexes) {
	    this.globalDofIndexes = globalDofIndexes;
	  }

	  /**
	   * setWeightFunction.
	   * @param weightFunction the weight function to set.
	   */
	/*  public void setWeightFunction(WeightFunction weightFunction) {
	    this.wf = weightFunction;
	  }*/

	  /**
	   * getWeightFunction.
	   * @return The weight function.
	   */
	/*  public WeightFunction getWeightFunction() {
	    return this.wf;
	  }*/

	  /** Node's support domain. */
	//  private ArrayList<MfreeNode> sd;

	  /**
	   * Gets the node's support domain.
	   * @return The support domain for this node.
	   */
	/*  public ArrayList<MfreeNode> getSupportDomain() {
	    return this.sd;
	  }*/

	  /**
	   * Sets the node's support domain.
	   * @param nsd This node support domain.
	   */
	/*  public void setSupportDomain(ArrayList<MfreeNode> nsd) {
	    this.sd = nsd;
	  }*/

	  /** Node's mesh free shape functions and their first derivatives. */
	  private IMatrix shapeFunctions;

	  /**
	   * Gets the node's mesh free shape functions and their first derivatives.
	   * @return The node's mesh free shape functions and their first derivatives.
	   */
	  public IMatrix getShapeFunctions() {
	    return shapeFunctions;
	  }

	  /**
	   * Sets the node's mesh free shape functions and their first derivatives.
	   * @param shapeFunctions shapeFunctions
	   */
	  public void setShapeFunctions(IMatrix shapeFunctions) {
	    this.shapeFunctions = shapeFunctions;
	  }

	  /**
	   * Finds this node's support domain given an ArrayList of mesh free nodes.
	   * @param domainNodes The ArrayList of all domain mesh free nodes.
	   * @return An ArrayList of mesh free nodes forming this node's support domain.
	   */
/*	  public ArrayList<MfreeNode> findNodeSupportDomain(ArrayList<MfreeNode> domainNodes) {
	    TreeSet<MfreeNode> sn = new TreeSet<MfreeNode>(); // the set of nodes making the cell's support domain
	    ListIterator<MfreeNode> nodes = domainNodes.listIterator(); // a node iterator

	    // Asks whether point x is inside the influence domain of each node given in domainNodes
	    while (nodes.hasNext()) {
	      MfreeNode node = nodes.next();
	      if (node.isInside(this)) {
	        sn.add(node);
	      }
	    }

	    // Eventually, I should convert the TreeSet to an ArrayList since some methods expect such an object
	    // TODO Think about changing this decision by replacing these methods' signatures
	    ArrayList<MfreeNode> dn = new ArrayList<MfreeNode>(sn.size());
	    Iterator<MfreeNode> nodeIterator = sn.iterator();
	    while (nodeIterator.hasNext()) {
	      MfreeNode node = nodeIterator.next();
	      dn.add(node);
	    }
	    return dn;
	  }*/

	  /**
	   * Finds this node's support domain given an ArrayList of mesh free nodes.
	   * @param domainNodes The ArrayList of all domain mesh free nodes.
	   * @param listOfSegments A list of segments defining an inner boundary.
	   * @return An ArrayList of mesh free nodes forming this node's support domain.
	   */
	/*  public ArrayList<MfreeNode> findNodeSupportDomain(ArrayList<MfreeNode> domainNodes, List<Segment> listOfSegments) {
	    TreeSet<MfreeNode> sn = new TreeSet<MfreeNode>(); // the set of nodes making the cell's support domain
	    ListIterator<MfreeNode> nodes = domainNodes.listIterator(); // a node iterator

	    // Asks whether point x is inside the influence domain of each node given in domainNodes
	    while (nodes.hasNext()) {
	      MfreeNode node = nodes.next();
	      if (node.isInside(this)) {
	        Segment sAb = new Segment(node.getPoint(), this.getPoint());
	        ListIterator<Segment> segments = listOfSegments.listIterator(); // protected segment list
	        boolean intersects = false;
	        boolean diffractionC = false; // diffraction method point C
	        boolean diffractionD = false; // diffraction method point D
	        while (segments.hasNext() && !intersects) {
	          Segment seg = segments.next();
	          if (sAb.properIntersection(seg)) {
	            intersects = true;
	          }

	          if (this.getCrackTreatment() == 2) {
	            Segment sAc = new Segment(this.getPoint(), seg.getFirstPoint());
	            Segment sAd = new Segment(this.getPoint(), seg.getSecondPoint());

	            Segment sCb = new Segment(seg.getFirstPoint(), node.getPoint());
	            Segment sDb = new Segment(seg.getSecondPoint(), node.getPoint());

	            if ((sAc.getLength() + sCb.getLength()) <= this.getRho()) {
	              diffractionC = true;
	            }
	            if ((sAd.getLength() + sDb.getLength()) <= this.getRho()) {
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

	    // Eventually, I should convert the TreeSet to an ArrayList since some methods expect such an object
	    // TODO Think about changing this decision by replacing these methods' signatures
	    ArrayList<MfreeNode> dn = new ArrayList<MfreeNode>(sn.size());
	    Iterator<MfreeNode> nodeIterator = sn.iterator();
	    while (nodeIterator.hasNext()) {
	      MfreeNode node = nodeIterator.next();
	      dn.add(node);
	    }
	    return dn;
	  }*/

	  /**
	   * Returns MfCrack.
	   * @return MfCrack
	   */
/*	  public int getMfCrack() {
	    MfreeModel model = new MfreeModel();
	    return model.getMfCrack();
	  }*/

	  /** Elements connected to this node. */
//	  private TreeSet<Element> elemList;

	  /**
	   * Gets the node's connected elements.
	   * @return The list of elements connected to this node.
	   */
	/*  public TreeSet<Element> getConnectedElements() {
	    return this.elemList;
	  }*/

	  /**
	   * Sets the node's connected elements.
	   * @param el This node support domain.
	   */
/*	  public void setConnectElements(TreeSet<Element> el) {
	    this.elemList = el;
	  }*/

	  /**
	   * Gets this node's connected element.
	   * @return The the first element connected to this node, if one exists. Return null otherwise.
	   */
/*	  public Element getConnectedElement() {
	    if (this.elemList != null) {
	      return this.elemList.first();
	    } else {
	      return null;
	    }
	  }*/

	  /**
	   * Adds an element at this node's connected elements.
	   * @param elem An element to be added.
	   */
/*	  public void addElement(Element elem) {
	    if (this.elemList == null) {
	      this.elemList = new TreeSet<Element>();
	      this.elemList.add(elem);
	    } else {
	      this.elemList.add(elem);
	    }
	  }*/

	  /** Node's influence domain. */
//	  private InfluenceDomain id;

	  /**
	   * Gets the node's influence domain.
	   * @return The influence domain for this node.
	   */
/*	  public InfluenceDomain getInfluenceDomain() {
	    return this.id;
	  }*/

	  /**
	   * Sets this node's influence domain. If the influence domain is tensorial, each component determines half the size in
	   * positive axis direction. Otherwise, the influence domain is radial, and the first component determines its radius.
	   * @param id The IVector containing the influence domain to set.
	   */
/*	  public void setInfluenceDomain(InfluenceDomain id) {
	    this.id = id;
	  }*/

	  /**
	   * getNodeWeight.
	   * @param x The point x.
	   * @return The weight function value for this node.
	   */
	/*  public double getNodeWeight(IPoint3d x) {
	    return this.id.getPointWeight(x, this);
	  }*/

	  /**
	   * getNodeWeightFirstDerivative.
	   * @param x The point x.
	   * @return the nodeWeight first derivative w.r.t. (x,y,z)
	   */
	/*  public IVector getNodeWeightFirstDerivative(IPoint3d x) {
	    return this.id.getPointWeightFirstDerivative(x, this);
	  }*/

	  /**
	   * Gets the shifted point = (x - this) / rho.
	   * @param x The point x.
	   * @return The shifted point corresponding to this node.
	   */
	/*  public IPoint3d getShift(IPoint3d x) {
	    return this.id.getPointShift(x, this);
	  }*/

	  /**
	   * Gets rho.
	   * @return rho.
	   */
	/*  public double getRho() {
	    return this.id.getRho();
	  }*/

	  /**
	   * Gets rho in "dir" direction.
	   * @param dir dir
	   * @return rho_dir.
	   */
/*	  public double getRho(int dir) {
	    return this.id.getRho(dir);
	  }*/

	  /**
	   * Gets rho in "x" direction.
	   * @return rho_x.
	   */
/*	  public double getRhoX() {
	    return this.id.getRhoX();
	  }*/

	  /**
	   * Gets rho in "y" direction.
	   * @return rho_y.
	   */
	/*  public double getRhoY() {
	    return this.id.getRhoY();
	  }*/

	  /**
	   * Gets rho in "z" direction.
	   * @return rho_z.
	   */
	/*  public double getRhoZ() {
	    return this.id.getRhoZ();
	  }*/

	  /**
	   * Asks whether this node is restrained, i.e., if it has at least one restraint.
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
	   * Asks whether point x is inside the influence domain of the current free node.
	   * @param x A point.
	   * @return true or false.
	   */
/*	  public boolean isInside(IPoint3d x) {
	    return this.id.isInside(x, this);
	  }*/

	  @Override
	  public int compareTo(MfreeNode x) {
	    // TODO Should explore better ways to compare two nodes
	    if (!(x instanceof MfreeNode)) {
	      throw new ClassCastException("A Mesh Free Node object expected.");
	    }
	    return (Integer.parseInt(this.getLabel()) - Integer.parseInt(x.getLabel()));
	  }

	  /**
	   * The method initializes the unknown variables of the node.
	   */
	  public void init() {
	    StringPointValues dofLabels = this.getDofLabels();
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
	   * The method initializes the unknown variables of the mesh free node.
	   * @param dofLabels The labels of the degrees of freedom of this mesh free Node.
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
	  }

	  /**
	   * Returns crackTreatment.
	   * @return crackTreatment
	   */
	/*  public int getCrackTreatment() {
	    return crackTreatment;
	  }*/

	  /**
	   * Sets crackTreatment.
	   * @param crackTreatment crackTreatment
	   */
	/*  public void setCrackTreatment(int crackTreatment) {
	    this.crackTreatment = crackTreatment;
	  }*/

	  /**
	   * The integration domain of this node.
	   * @param nodalIntegrationCell The integration cell to set.
	   */
/*	  public void setNodalIntegrationCell(Element nodalIntegrationCell) {
	    this.nodalIntegrationCell = nodalIntegrationCell;
	  }*/

	  /**
	   * getNodalIntegrationCell.
	   * @return The integration domain of this node.
	   */
/*	  public Element getNodalIntegrationCell() {
	    return this.nodalIntegrationCell;
	  }*/

	  /**
	   * setMatrixesB.
	   * @param b The set of matrixes b of this node availed at this node. The matrixes are in support domain order.
	   */
	/*  public void setMatrixesB(IMatrix b) {
	    this.matrixesB = b;
	  }*/

	  /**
	   * getMatrixesB.
	   * @return The matrixes B of this node availed at this node. The matrixes are in support domain order.
	   */
	/*  public IMatrix getMatrixesB() {
	    return matrixesB;
	  }*/

	}
