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

package br.ufmg.dees.insane.model.femmodel.node;

import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.xfemmodel.enrichmentitem.EnrichmentItem;
import br.ufmg.dees.insane.model.xfemmodel.xfemelement.XfemElement;
import br.ufmg.dees.insane.model.xfemmodel.xfemelementnode.XfemElementNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.IntPointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.ListIterator;

/**
 * A class representing a node.
 * 
 * @author Flavio Fonseca, Roque Pitangueira, Marcos Fonseca
 * @since September 2003, last modified September 2007
 */
public class Node extends IPoint3d {

  private static final long serialVersionUID = 1L;

  /** The label of this Node. */
  private String label;

  /** The point of this Node. */
  private IPoint3d point;

  /** The values of this Node. */
  private HashMap<String, Object> nodeValues;

  /** The labels of this Node. */
  private static HashMap<String, String> nodeLabels;

  /* The possible keys for the Map. */

  /** The stateVariables of this Node. */
  public static final String STATE_VARIABLE = "STATE_VARIABLE";

  /** The stateVariables derivatives of this Node. */
  public static final String DERIVED_STATE_VARIABLE = "DERIVED_STATE_VARIABLE";

  /** The stateVariables derivatives of this Node. */
  public static final String SECOND_DERIVED_STATE_VARIABLE = "SECOND_DERIVED_STATE_VARIABLE";

  /**
   * The key for six possible dualVariables on this Node.<br>
   * They are stored in this order: <i>Fx, Fy, Fz, Mx, My, Mz</i>
   * <p>
   * <i><b>It must be informed in this node's local axis.</b></i>
   */
  public static final String DUAL_VARIABLE = "DUAL_VARIABLE";

  /**
   * Variables related with Penalty Method.<br>
   * They are stored in this order: <i>u, v, w, fi(x), fi(y), fi(z)</i>
   * <p>
   * <i><b>It must be informed in this node's local axis.</b></i>
   */
  public static final String DUAL_VARIABLE_RESTRAINT = "DUAL_VARIABLE_RESTRAINT";

  /**
   * The key for six possible restraints of this Node.
   * <p>
   * <i>true</i> = There is a restriction.<br>
   * <i>false</i> = There is no restriction.
   * <p>
   * The restrictions in each position are related to these stateVariables:
   * <i>Dx, Dy, Dz, Rx, Ry, Rz</i>
   */
  public static final String RESTRAINTS = "RESTRAINTS";

  /**
   * The key for number of the equations of this Node.<br>
   * They are related to these stateVariables: <i>Dx, Dy, Dz, Rx, Ry, Rz</i>
   */
  public static final String EQUATIONS = "EQUATIONS";

  /**
   * The prescribed stateVariables of this Node. They are stored in this order:
   * <i>Dx, Dy, Dz, Rx, Ry, Rz</i>
   */
  public static final String PRE_STATE_VARIABLE = "PRE_STATE_VARIABLE";

  /** The prescribed stateVariables of this Node. */
  public static final String PRE_DERIVED_STATE_VARIABLE = "PRE_DERIVED_STATE_VARIABLE";

  /** The key for prescribed dualVariables of this Node. */
  public static final String PRE_DUAL_VARIABLE = "PRE_DUAL_VARIABLE";

  /**
   * The key for six possible unknow dualVariables on this Node.<br>
   * They are stored in this order: <i>Fx, Fy, Fz, Mx, My, Mz</i>
   * <p>
   * <i><b>It is informed in this node's local axis.</b></i>
   */
  public static final String UNKNOWN_DUAL_VARIABLE = "UNKNOWN_DUAL_VARIABLE";

  /** The possible DOF Labels of this Node. */
  public static final String DOF_LABELS = "DOF_LABELS";

  /** The coefficient A. */
  public static final String COEFFICIENTS_A = "COEFFICIENTS_A";

  /** The coefficient B. */
  public static final String COEFFICIENTS_B = "COEFFICIENTS_B";

  /** The coefficient C. */
  public static final String COEFFICIENTS_C = "COEFFICIENTS_C";

  /** The type of enrichment. */
  public static final String ENRICHMENT_TYPE = "ENRICHMENT_TYPE";

  /** Enrichment for the ZZ-BD error estimador //GMF. */
  public static final String ENRICHMENT_ERROR = "ENRICHMENT_ERROR";

  /** The scaling factor "h". */
  public static final String SCALING_FACTOR = "SCALING_FACTOR";

  /** localEnricher. */
  public static final String LOCAL_ENRICHER = "LOCAL_ENRICHER";

  /** The nodal strains. */
  public static final String MFREE_NODAL_STRAINS = "MFREE_NODAL_STRAINS";

  /** The nodal stresses. */
  public static final String MFREE_NODAL_STRESSES = "MFREE_NODAL_STRESSES";

  public static final String DIVEQUATIONS = "DIVEQUATIONS";

  /** The nodal cloud. */
  public static final String CLOUD = "CLOUD";

  /** The local problem of this node (Global-Local Analysis) - HM. */
  public static final String MY_LOCAL_MODEL = "MY_LOCAL_MODEL";

  /**
   * The key for possible master-slave restraints of this Node. False indicates
   * the there is no master-slave relation for the considered dof. Otherwise, a
   * string indicates which node is the master for the dof of the present node.
   */
  public static final String MASTER_SLAVE_DOF = "MASTER_SLAVE_DOF";

  /**
   * The key for numbering the equations of this Node, used in the ZZ-BD error
   * estimator.<br>
   * There is no separation in x and y directions. //GMF
   */
  public static final String EQUATIONS_ERROR = "EQUATIONS_ERROR";

  public static final String EQUATIONS_ERROR_SPR = "EQUATIONS_ERROR_SPR";

  /** The possible DOF Labels of this Node, for error calculation. //GMF */
  public static final String DOF_LABELS_ERROR = "DOF_LABELS_ERROR";

  public static final String DOF_LABELS_ERROR_SPR = "DOF_LABELS_ERROR_SPR";

  /**
   * The nodal parameters of the ZZ-BD error estimador (stress component
   * sigma_xx) //GMF
   */
  public static final String NODAL_PARAM_ZZBD_1 = "NODAL_PARAM_ZZBD_1";
  public static final String DUAL_NODAL_PARAM_ZZBD_1 = "DUAL_NODAL_PARAM_ZZBD_1";
  public static final String NODAL_PARAM_SPR_1 = "NODAL_PARAM_SPR_1";
  public static final String DUAL_NODAL_PARAM_SPR_1 = "DUAL_NODAL_PARAM_SPR_1";
  
  

  /**
   * The nodal parameters of the ZZ-BD error estimador (stress component
   * sigma_yy//GMF
   */
  public static final String NODAL_PARAM_ZZBD_2 = "NODAL_PARAM_ZZBD_2";
  public static final String DUAL_NODAL_PARAM_ZZBD_2 = "DUAL_NODAL_PARAM_ZZBD_2";
  public static final String NODAL_PARAM_SPR_2 = "NODAL_PARAM_SPR_2";
  public static final String DUAL_NODAL_PARAM_SPR_2 = "DUAL_NODAL_PARAM_SPR_2";
  

  /**
   * The nodal parameters of the ZZ-BD error estimador (stress component
   * sigma_xy)//GMF
   */
  public static final String NODAL_PARAM_ZZBD_3 = "NODAL_PARAM_ZZBD_3";
  public static final String DUAL_NODAL_PARAM_ZZBD_3 = "DUAL_NODAL_PARAM_ZZBD_3";
  public static final String NODAL_PARAM_SPR_3 = "NODAL_PARAM_SPR_3";
  public static final String DUAL_NODAL_PARAM_SPR_3 = "DUAL_NODAL_PARAM_SPR_3";

  public static final String DUAL_PROBLEM_PARAM = "DUAL_PROBLEM_PARAM";
  public static final String DUAL_PROBLEM_STATE_VARIABLES = "DUAL_PROBLEM_STATE_VARIABLES";

  private int polynomialOrder = 0;

  private double cloudError;
  private double cloudGoalOrientedError;

  private ArrayList<IMatrix> adList;

  private ArrayList<IVector> fdList;

  private boolean enrichedCurrentIteration = false;

  private int polyOrderCurrentIteration = 0;
  
  private ArrayList<ArrayList<Double>> multiplierSgfem = new ArrayList<ArrayList<Double>>();

  /**
   * The angle between the local X axis and the global X axis.
   * <p>
   * It is positive in the counter-clockwise way.
   */
  private double angle;

  /**
   * Constructs a Node and sets its Point and initalize the map.
   * 
   * @param p The point of this Node.
   */
  public Node(IPoint3d p) {
    super();
    this.point = p;
    this.nodeValues = new HashMap<String, Object>(3);
    nodeLabels = new HashMap<String, String>(3);
  }

  /**
   * Constructs a Node and and initialize the map.
   */
  public Node() {
    super();
    point = new IPoint3d(super.getX(), super.getY(), super.getZ());
    this.nodeValues = new HashMap<String, Object>(3);
    nodeLabels = new HashMap<String, String>(3);
  }

  /**
   * Returns the label of this Node.
   * 
   * @return The label of this Node.
   */
  public String getLabel() {
    return (label);
  }

  /**
   * Sets the label of this Node.
   * 
   * @param a The label of this Node.
   */
  public void setLabel(String a) {
    label = a;
  }

  /**
   * Returns the point of this Node.
   * 
   * @return The point of this Node.
   */
  public IPoint3d getPoint() {
    return (point);
  }

  /**
   * Sets the point of this Node.
   * 
   * @param a The point of this Node.
   */
  public void setPoint(IPoint3d a) {
    point = a;
  }

  /**
   * Returns this Node's angle.
   * 
   * @return This Node's angle.
   */
  public double getAngle() {
    return (angle);
  }

  /**
   * Sets this Node's angle.
   * 
   * @param a This Node's angle.
   */
  public void setAngle(double a) {
    angle = a;
  }

  /**
   * Sets to zero all the results calculated.
   */
  public void cleanResults() {
  }

  /**
   * Returns the node point values.
   * 
   * @param key The key of the point values.
   * @return The node point values.
   */
  public PointValues getNodeValues(String key) {
    return (PointValues) nodeValues.get(key);
  }

  /**
   * The method return the nodeValues.
   * 
   * @return Returns The nodeValues.
   */
  public HashMap<String, Object> getNodeValues() {
    return this.nodeValues;
  }

  /**
   * Returns true if the node has the point values for the key.
   * 
   * @param key The key of the point values.
   * @return True if the node has the point values for the key.
   */
  public boolean nodeValuesContainsKey(String key) {
    return nodeValues.containsKey(key);
  }

  /**
   * Sets a point value at a key of Node Values.
   * 
   * @param key The key to set the point values.
   * @param pv The node point values to set.
   */
  public void setNodeValues(String key, PointValues pv) {
    this.nodeValues.put(key, pv);
  }

  /**
   * Sets an object value at a key of Node Values.
   * 
   * @param key The key to set the point values.
   * @param o The object to set.
   */
  public void setNodeValues(String key, Object o) {
    this.nodeValues.put(key, o);
  }

  /**
   * Sets a point value at a key of Node Values.
   * 
   * @param key The key to set the point values.
   * @param enrichmentType The node point values to set.
   */
  public void setNodeValues(String key, ArrayList<EnrichmentType> enrichmentType) {
    this.nodeValues.put(key, enrichmentType);

  }

  /**
   * Sets a hashMap at a key of Node Values.
   * 
   * @param key The key to set the point values.
   * @param hm The node hashMap to set.
   */
  public void setNodeValues(String key, HashMap<?, ?> hm) {
    nodeValues.put(key, hm);
  }

  /**
   * The method set the field nodeValues from the parameter nodeValues.
   * 
   * @param nodeValues The nodeValues to set.
   */
  public void setNodeValues(HashMap<String, Object> nodeValues) {
    this.nodeValues = nodeValues;
  }

  /**
   * Sets a point value at a key of Node Values.
   * 
   * @param key The key to set the point values.
   * @return ArrayNodeValues
   */
  @SuppressWarnings("unchecked")
  public ArrayList<EnrichmentType> getArrayNodeValues(String key) {
    return (ArrayList<EnrichmentType>) this.nodeValues.get(key);
  }

  /**
   * Adds a point value at a key of Node Values.
   * 
   * @param key The key to set the point values.
   * @param dpv The node point values to set.
   */
  public void addNodeValues(String key, DoublePointValues dpv) {
    DoublePointValues pv = (DoublePointValues) this.getNodeValues(key);
    pv.add(dpv);
    this.setNodeValues(key, pv);
  }

  /**
   * Adds a point value at a key of Node Values.
   * 
   * @param key The key to set the point values.
   * @param dpv The node point values to set.
   */
  public void initNodeValues(String key, DoublePointValues dpv) {
    DoublePointValues pv = (DoublePointValues) this.getNodeValues(key);
    pv.set(dpv);
    this.setNodeValues(key, pv);
  }

  /**
   * Returns the node label.
   * 
   * @param key The key of the label.
   * @return The node label.
   */
  public static String getNodeLabels(String key) {
    return nodeLabels.get(key);
  }

  /**
   * Returns the nodeLabels.
   * 
   * @return the nodeLabels
   */
  public static HashMap<String, String> getNodeLabels() {
    return nodeLabels;
  }

  /**
   * Returns true if the node has the label for the key.
   * 
   * @param key The key of the label.
   * @return True if the node has the label for the key.
   */
  public static boolean nodeLabelsContainsKey(String key) {
    return nodeLabels.containsKey(key);
  }

  /**
   * Sets a label at a key of Node Labels.
   * 
   * @param key The key to set the label.
   * @param label The node label to set.
   */
  public static void setNodeLabels(String key, String label) {
    nodeLabels.put(key, label);
  }

  /**
   * Sets the nodeLabels.
   * 
   * @param nodeLabels the nodeLabels to set
   */
  public static void setNodeLabels(HashMap<String, String> nodeLabels) {
    Node.nodeLabels = nodeLabels;
  }

  @Override
  public double[] getCoords() {
    return this.getPoint().getCoords();
  }

  @Override
  public double getX() {
    return this.getPoint().getX();
  }

  @Override
  public double getY() {
    return this.getPoint().getY();
  }

  @Override
  public double getZ() {
    return this.getPoint().getZ();
  }

  @Override
  public void setX(double x) {
    this.getPoint().setX(x);
  }

  @Override
  public void setY(double y) {
    this.getPoint().setY(y);
  }

  @Override
  public void setZ(double z) {
    this.getPoint().setZ(z);
  }

  /**
   * Return the number of degrees of freedom of this Node.
   * 
   * @return The number of degrees of freedom.
   */
  public int getNumberOfDegreesOfFreedom() {
    PointValues pv = this.getNodeValues(DOF_LABELS);
    return pv.getSize();
  }

  /**
   * Return the number of degrees of freedom of this Node, considering the error
   * calculation
   * 
   * @author Gabriela Fonseca
   * @return The number of degrees of freedom.
   */
  public int getNumberOfDegreesOfFreedomErrorZZBD() {
    PointValues pv = this.getNodeValues(DOF_LABELS_ERROR);
    return pv.getSize();
  }

  public int getNumberOfDegreesOfFreedomErrorSPR() {
    PointValues pv = this.getNodeValues(DOF_LABELS_ERROR_SPR);
    return pv.getSize();
  }

  /**
   * Return the number of enriched degrees of freedom of this Node.
   * 
   * @return The number of degrees of freedom.
   */
  public int getNumberOfEnrichedDof() {
    ArrayList<EnrichmentType> enrichmentArray = new ArrayList<EnrichmentType>();
    enrichmentArray = this.getArrayNodeValues("ENRICHMENT_TYPE");
    int numberOfEnrichmentTypes = enrichmentArray.size();
    int numberOfEnrichmentParameters = 0;
    for (int contEnrich = 0; contEnrich < numberOfEnrichmentTypes; contEnrich++) {
      numberOfEnrichmentParameters += enrichmentArray.get(contEnrich).getNumberOfParameters() * this.getNumberOfDegreesOfFreedom();
    }
    int numberOfEnrichedDof = numberOfEnrichmentParameters;
    return numberOfEnrichedDof;
  }

  /**
   * The method reset the node DOF_LABELS as null.
   */
  public void clearDofLables() {
    this.setNodeValues(DOF_LABELS, new StringPointValues());

  }

  /**
   * The method initializes the unknown variables of the node.
   * 
   * @param dofLabels The labels of the degrees of freedom of this Node.
   */
  public void init(PointValues dofLabels) {
    this.setNodeValues(DOF_LABELS, dofLabels);
    DoublePointValues stateVar = new DoublePointValues();
    DoublePointValues dualStateVar = new DoublePointValues();
    // DoublePointValues derivedStateVar = new DoublePointValues();
    // DoublePointValues secondDerivedStateVar = new DoublePointValues();
    // DoublePointValues dualVar = new DoublePointValues();
    DoublePointValues unknowDualVar = new DoublePointValues();
    IntPointValues equations = new IntPointValues();
    for (int i = 0; i < dofLabels.getSize(); i++) {
      stateVar.addPointValue(0.0);
      dualStateVar.addPointValue(0.0);
      // derivedStateVar.addPointValue(0.0);
      // secondDerivedStateVar.addPointValue(0.0);
      // dualVar.addPointValue(0.0);
      unknowDualVar.addPointValue(0.0);
      equations.addPointValue(0);
    }
    this.setNodeValues(Node.STATE_VARIABLE, stateVar);
    this.setNodeValues(Node.DUAL_PROBLEM_STATE_VARIABLES,dualStateVar);
    // this.setNodeValues(Node.DERIVED_STATE_VARIABLE, derivedStateVar);
    // this.setNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE,
    // secondDerivedStateVar);
    this.setNodeValues(Node.UNKNOWN_DUAL_VARIABLE, unknowDualVar);
    this.setNodeValues(Node.EQUATIONS, equations);
    // this.setNodeValues(Node.DUAL_VARIABLE, dualVar);
  }

  /**
   * The method initializes the unknown variables of the node for error
   * calculation by the ZZ-BD error estimator.
   * 
   * @author Gabriela Fonseca
   */
  public void initErrorZZBD(PointValues dofLabelsError) {

    this.setNodeValues(DOF_LABELS_ERROR, dofLabelsError);
    // System.out.println("N�: " + this.getLabel());
    // for(int i=0; i <dofLabelsError.getSize(); i++) {
    // System.out.println(dofLabelsError.getStringPointValue(i));
    // }

    DoublePointValues nodalParam1 = new DoublePointValues();
    DoublePointValues nodalParam2 = new DoublePointValues();
    DoublePointValues nodalParam3 = new DoublePointValues();
    
    DoublePointValues dualNodalParam1 = new DoublePointValues();
    DoublePointValues dualNodalParam2 = new DoublePointValues();
    DoublePointValues dualNodalParam3 = new DoublePointValues();

    IntPointValues equations = new IntPointValues();
    for (int i = 0; i < dofLabelsError.getSize(); i++) {
      equations.addPointValue(0);
      nodalParam1.addPointValue(0.0);
      nodalParam2.addPointValue(0.0);
      nodalParam3.addPointValue(0.0);
    }
    this.setNodeValues(Node.EQUATIONS_ERROR, equations);
    this.setNodeValues(Node.NODAL_PARAM_ZZBD_1, nodalParam1);
    this.setNodeValues(Node.NODAL_PARAM_ZZBD_2, nodalParam2);
    this.setNodeValues(Node.NODAL_PARAM_ZZBD_3, nodalParam3);
    
    this.setNodeValues(Node.DUAL_NODAL_PARAM_ZZBD_1, dualNodalParam1);
    this.setNodeValues(Node.DUAL_NODAL_PARAM_ZZBD_2, dualNodalParam2);
    this.setNodeValues(Node.DUAL_NODAL_PARAM_ZZBD_3, dualNodalParam3);
  }

  /**
   * The method initializes the unknown variables of the node for error
   * calculation by the ZZ-BD error estimator.
   * 
   * @author Gabriela Fonseca
   */
  public void initErrorZZBDDualProblem(PointValues dofLabelsError) {

    this.setNodeValues(DOF_LABELS_ERROR, dofLabelsError);
    // System.out.println("N�: " + this.getLabel());
    // for(int i=0; i <dofLabelsError.getSize(); i++) {
    // System.out.println(dofLabelsError.getStringPointValue(i));
    // }

    
    DoublePointValues dualNodalParam1 = new DoublePointValues();
    DoublePointValues dualNodalParam2 = new DoublePointValues();
    DoublePointValues dualNodalParam3 = new DoublePointValues();

    IntPointValues equations = new IntPointValues();
    for (int i = 0; i < dofLabelsError.getSize(); i++) {
      equations.addPointValue(0);
      dualNodalParam1.addPointValue(0.0);
      dualNodalParam2.addPointValue(0.0);
      dualNodalParam3.addPointValue(0.0);
    }
    this.setNodeValues(Node.EQUATIONS_ERROR, equations);
    
    this.setNodeValues(Node.DUAL_NODAL_PARAM_ZZBD_1, dualNodalParam1);
    this.setNodeValues(Node.DUAL_NODAL_PARAM_ZZBD_2, dualNodalParam2);
    this.setNodeValues(Node.DUAL_NODAL_PARAM_ZZBD_3, dualNodalParam3);
  }
  public void initErrorSPR() {

    StringPointValues dofLabelsError = new StringPointValues();
    dofLabelsError.addPointValue("D0");
    dofLabelsError.addPointValue("D1");
    dofLabelsError.addPointValue("D2");
    dofLabelsError.addPointValue("D3");

    this.setNodeValues(DOF_LABELS_ERROR_SPR, dofLabelsError);
    // System.out.println("N�: " + this.getLabel());
    // for(int i=0; i <dofLabelsError.getSize(); i++) {
    // System.out.println(dofLabelsError.getStringPointValue(i));
    // }

    DoublePointValues nodalParam1 = new DoublePointValues();
    DoublePointValues nodalParam2 = new DoublePointValues();
    DoublePointValues nodalParam3 = new DoublePointValues();

    IntPointValues equations = new IntPointValues();
    for (int i = 0; i < dofLabelsError.getSize(); i++) {
      equations.addPointValue(i+1);
      nodalParam1.addPointValue(0.0);
      nodalParam2.addPointValue(0.0);
      nodalParam3.addPointValue(0.0);
    }
    this.setNodeValues(Node.EQUATIONS_ERROR_SPR, equations);
    this.setNodeValues(Node.NODAL_PARAM_SPR_1, nodalParam1);
    this.setNodeValues(Node.NODAL_PARAM_SPR_2, nodalParam2);
    this.setNodeValues(Node.NODAL_PARAM_SPR_3, nodalParam3);
  }

  public void initErrorSPRDualProblem() {

    StringPointValues dofLabelsError = new StringPointValues();
    dofLabelsError.addPointValue("D0");
    dofLabelsError.addPointValue("D1");
    dofLabelsError.addPointValue("D2");
    dofLabelsError.addPointValue("D3");

    this.setNodeValues(DOF_LABELS_ERROR_SPR, dofLabelsError);
    // System.out.println("N�: " + this.getLabel());
    // for(int i=0; i <dofLabelsError.getSize(); i++) {
    // System.out.println(dofLabelsError.getStringPointValue(i));
    // }

    DoublePointValues nodalParam1 = new DoublePointValues();
    DoublePointValues nodalParam2 = new DoublePointValues();
    DoublePointValues nodalParam3 = new DoublePointValues();

    IntPointValues equations = new IntPointValues();
    for (int i = 0; i < dofLabelsError.getSize(); i++) {
      equations.addPointValue(i+1);
      nodalParam1.addPointValue(0.0);
      nodalParam2.addPointValue(0.0);
      nodalParam3.addPointValue(0.0);
    }
    this.setNodeValues(Node.EQUATIONS_ERROR_SPR, equations);
    this.setNodeValues(Node.DUAL_NODAL_PARAM_SPR_1, nodalParam1);
    this.setNodeValues(Node.DUAL_NODAL_PARAM_SPR_2, nodalParam2);
    this.setNodeValues(Node.DUAL_NODAL_PARAM_SPR_3, nodalParam3);
  }

  /**
   * Assigns initial state.
   */
  public void assignInitialState() {
    DoublePointValues stateVar = new DoublePointValues();
    DoublePointValues derivedStateVar = new DoublePointValues();
    DoublePointValues secondDerivedStateVar = new DoublePointValues();
    DoublePointValues unknowDualVar = new DoublePointValues();
    for (int i = 0; i < this.getNumberOfDegreesOfFreedom(); i++) {
      stateVar.addPointValue(0.0);
      derivedStateVar.addPointValue(0.0);
      secondDerivedStateVar.addPointValue(0.0);
      unknowDualVar.addPointValue(0.0);
    }
    this.setNodeValues(Node.STATE_VARIABLE, stateVar);
    this.setNodeValues(Node.DERIVED_STATE_VARIABLE, derivedStateVar);
    this.setNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE, secondDerivedStateVar);
    this.setNodeValues(Node.UNKNOWN_DUAL_VARIABLE, unknowDualVar);
  }

//  public double[] getNodalParametersErrorSPR(int d) {
//
//    double[] elmNodeStateVariables = new double[(this.getNumberOfDegreesOfFreedomErrorSPR())];
//
//    PointValues dofLabels = this.getNodeValues(Node.DOF_LABELS_ERROR_SPR);
//
//    int nDof = dofLabels.getSize();
//
//    for (int i = 0; i < nDof; i++) {
//
//      if (d == 1) {
//        elmNodeStateVariables[i] = this.getNodeValues(Node.NODAL_PARAM_SPR_1).getDoublePointValue(i);
//      } else if (d == 2) {
//        elmNodeStateVariables[i] = this.getNodeValues(Node.NODAL_PARAM_SPR_2).getDoublePointValue(i);
//      } else if (d == 3) {
//        elmNodeStateVariables[i] = this.getNodeValues(Node.NODAL_PARAM_SPR_3).getDoublePointValue(i);
//      }
//
//    }
//
//    if (d == 1) {
//      this.setNodeValues(NODAL_PARAM_SPR_1, new IVector(elmNodeStateVariables));
//    } else if (d == 2) {
//      this.setNodeValues(NODAL_PARAM_SPR_2, new IVector(elmNodeStateVariables));
//    } else if (d == 3) {
//      this.setNodeValues(NODAL_PARAM_SPR_3, new IVector(elmNodeStateVariables));
//    }
//    return (elmNodeStateVariables);
//  }

  // /**
  // * Writes Object.
  // *
  // * @param stream stream
  // * @throws IOException IOException
  // */
  // @SuppressWarnings("unchecked")
  // private void writeObject(ObjectOutputStream stream) throws IOException {
  // HashMap<String, Object> hm1 = this.getNodeValues();
  // if (hm1.containsKey(XfemElementNode.XFEM_NODE_VALUES)) {
  // HashMap<String, Object> hm2 = (HashMap<String, Object>)
  // hm1.get(XfemElementNode.XFEM_NODE_VALUES);
  //
  // // ENRICHMENT_ITEM_LIST_OF_NODE ==> ACTIONS BEFORE defaultWriteObject()
  // List<EnrichmentItem> enrichmentItemListOfNode = (List<EnrichmentItem>)
  // hm2.get(XfemElementNode.ENRICHMENT_ITEM_LIST_OF_NODE);
  // ListIterator<EnrichmentItem> enrichmentItemListOfNodeIterator =
  // enrichmentItemListOfNode.listIterator();
  // List<List<XfemElement>> listOfenrichmentItemInteractedElements = new
  // ArrayList<List<XfemElement>>();
  // while (enrichmentItemListOfNodeIterator.hasNext()) {
  // EnrichmentItem enrichmentItem = enrichmentItemListOfNodeIterator.next();
  // List<XfemElement> interactedElements =
  // enrichmentItem.getInteractedElements();
  // listOfenrichmentItemInteractedElements.add(interactedElements);
  // enrichmentItem.getInteractedElements().clear();
  // }
  //
  // stream.defaultWriteObject();
  //
  // // ELEMENTS_THAT_I_BELONG_TO ==> ACTIONS BEFORE defaultWriteObject()
  // List<XfemElement> elementsThatIBelongTo = (List<XfemElement>)
  // hm2.get(XfemElementNode.ELEMENTS_THAT_I_BELONG_TO);
  // hm2.remove(XfemElementNode.ELEMENTS_THAT_I_BELONG_TO);
  //
  // // ELEMENTS_THAT_I_BELONG_TO ==> ACTIONS AFTER defaultWriteObject()
  // hm2.put(XfemElementNode.ELEMENTS_THAT_I_BELONG_TO, elementsThatIBelongTo);
  //
  // // ENRICHMENT_ITEM_LIST_OF_NODE ==> ACTIONS AFTER defaultWriteObject()
  // int i = 0;
  // enrichmentItemListOfNodeIterator = enrichmentItemListOfNode.listIterator();
  // while (enrichmentItemListOfNodeIterator.hasNext()) {
  // EnrichmentItem enrichmentItem = enrichmentItemListOfNodeIterator.next();
  // List<XfemElement> interactedElements =
  // listOfenrichmentItemInteractedElements.get(i);
  // enrichmentItem.setInteractedElements(interactedElements);
  // i++;
  // }
  // } else {
  // stream.defaultWriteObject();
  // }
  // }

  // /**
  // * readObject.
  // *
  // * @param stream stream.
  // * @throws IOException exception
  // * @throws ClassNotFoundException exception
  // */
  // private void readObject(ObjectInputStream stream) throws IOException,
  // ClassNotFoundException {
  // stream.defaultReadObject();
  // }

  public String toString() {
    String info = super.toString();
    return info;
  }

  public int getPolynomialOrder() {
    return polynomialOrder;
  }

  public void setPolynomialOrder(int polynomialOrder) {
    this.polynomialOrder = polynomialOrder;
  }

  public double getCloudError() {
    return cloudError;
  }

  public void setCloudError(double cloudError) {
    this.cloudError = cloudError;
  }

  public ArrayList<IMatrix> getAdList() {
    return adList;
  }

  public void setAdList(ArrayList<IMatrix> adList) {
    this.adList = adList;
  }

  public ArrayList<IVector> getFdList() {
    return fdList;
  }

  public void setFdList(ArrayList<IVector> fdList) {
    this.fdList = fdList;
  }

  public boolean isEnrichedCurrentIteration() {
    return enrichedCurrentIteration;
  }

  public void setEnrichedCurrentIteration(boolean enrichedCurrentIteration) {
    this.enrichedCurrentIteration = enrichedCurrentIteration;
  }

  public int getPolyOrderCurrentIteration() {
    return polyOrderCurrentIteration;
  }

  public void setPolyOrderCurrentIteration(int polyOrderCurrentIteration) {
    this.polyOrderCurrentIteration = polyOrderCurrentIteration;
  }

  public ArrayList<ArrayList<Double>> getMultiplierSgfem() {
    return multiplierSgfem;
  }

  public void setMultiplierSgfem(ArrayList<ArrayList<Double>> multiplierSgfem) {
    this.multiplierSgfem = multiplierSgfem;
  }

  public double getCloudGoalOrientedError() {
    return cloudGoalOrientedError;
  }

  public void setCloudGoalOrientedError(double cloudGoalOrientedError) {
    this.cloudGoalOrientedError = cloudGoalOrientedError;
  }

}