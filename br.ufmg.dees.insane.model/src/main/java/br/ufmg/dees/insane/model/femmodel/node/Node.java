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

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.BranchFunctionsEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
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
public class Node extends IPoint3d implements java.io.Serializable {

  private static final long serialVersionUID = 1L;

  /** The label of this Node. */
  private String label;

  /** The point of this Node. */
  private IPoint3d point;

  /** The values of this Node. */
  private HashMap<String, Object> nodeValues;

  /** The labels of this Node. */
  private static HashMap<String, String> nodeLabels = new HashMap<String, String>(3);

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

  /** The possible DOF Labels of this Node, for error calculation. //GMF */
  public static final String DOF_LABELS_ERROR = "DOF_LABELS_ERROR";

  /**
   * The nodal parameters of the ZZ-BD error estimador (stress component
   * sigma_xx) //GMF
   */
  public static final String NODAL_PARAM_ZZBD_1 = "NODAL_PARAM_ZZBD_1";

  /**
   * The nodal parameters of the ZZ-BD error estimador (stress component
   * sigma_yy//GMF
   */
  public static final String NODAL_PARAM_ZZBD_2 = "NODAL_PARAM_ZZBD_2";

  /**
   * The nodal parameters of the ZZ-BD error estimador (stress component
   * sigma_xy)//GMF
   */
  public static final String NODAL_PARAM_ZZBD_3 = "NODAL_PARAM_ZZBD_3";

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
    this.point = p;
    this.nodeValues = new HashMap<String, Object>(3);
  }

  /**
   * Constructs a Node and and initialize the map.
   */
  public Node() {
    this.nodeValues = new HashMap<String, Object>(3);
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
    DoublePointValues derivedStateVar = new DoublePointValues();
    DoublePointValues secondDerivedStateVar = new DoublePointValues();
    DoublePointValues dualVar = new DoublePointValues();
    DoublePointValues unknowDualVar = new DoublePointValues();
    IntPointValues equations = new IntPointValues();
    for (int i = 0; i < dofLabels.getSize(); i++) {
      stateVar.addPointValue(0.0);
      derivedStateVar.addPointValue(0.0);
      secondDerivedStateVar.addPointValue(0.0);
      dualVar.addPointValue(0.0);
      unknowDualVar.addPointValue(0.0);
      equations.addPointValue(0);
    }
    this.setNodeValues(Node.STATE_VARIABLE, stateVar);
    this.setNodeValues(Node.DERIVED_STATE_VARIABLE, derivedStateVar);
    this.setNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE, secondDerivedStateVar);
    this.setNodeValues(Node.UNKNOWN_DUAL_VARIABLE, unknowDualVar);
    this.setNodeValues(Node.EQUATIONS, equations);
    this.setNodeValues(Node.DUAL_VARIABLE, dualVar);
  }

  /**
   * The method initializes the unknown variables of the node for error
   * calculation by the ZZ-BD error estimator.
   * 
   * @author Gabriela Fonseca
   */
  public void initErrorZZBD(PointValues dofLabelsError) {

    this.setNodeValues(DOF_LABELS_ERROR, dofLabelsError);

    DoublePointValues nodalParam1 = new DoublePointValues();
    DoublePointValues nodalParam2 = new DoublePointValues();
    DoublePointValues nodalParam3 = new DoublePointValues();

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

  /**
   * Writes Object.
   * 
   * @param stream stream
   * @throws IOException IOException
   */
  @SuppressWarnings("unchecked")
  private void writeObject(ObjectOutputStream stream) throws IOException {
    HashMap<String, Object> hm1 = this.getNodeValues();
    if (hm1.containsKey(XfemElementNode.XFEM_NODE_VALUES)) {
      HashMap<String, Object> hm2 = (HashMap<String, Object>) hm1.get(XfemElementNode.XFEM_NODE_VALUES);

      // ENRICHMENT_ITEM_LIST_OF_NODE ==> ACTIONS BEFORE defaultWriteObject()
      List<EnrichmentItem> enrichmentItemListOfNode = (List<EnrichmentItem>) hm2.get(XfemElementNode.ENRICHMENT_ITEM_LIST_OF_NODE);
      ListIterator<EnrichmentItem> enrichmentItemListOfNodeIterator = enrichmentItemListOfNode.listIterator();
      List<List<XfemElement>> listOfenrichmentItemInteractedElements = new ArrayList<List<XfemElement>>();
      while (enrichmentItemListOfNodeIterator.hasNext()) {
        EnrichmentItem enrichmentItem = enrichmentItemListOfNodeIterator.next();
        List<XfemElement> interactedElements = enrichmentItem.getInteractedElements();
        listOfenrichmentItemInteractedElements.add(interactedElements);
        enrichmentItem.getInteractedElements().clear();
      }

      stream.defaultWriteObject();

      // ELEMENTS_THAT_I_BELONG_TO ==> ACTIONS BEFORE defaultWriteObject()
      List<XfemElement> elementsThatIBelongTo = (List<XfemElement>) hm2.get(XfemElementNode.ELEMENTS_THAT_I_BELONG_TO);
      hm2.remove(XfemElementNode.ELEMENTS_THAT_I_BELONG_TO);

      // ELEMENTS_THAT_I_BELONG_TO ==> ACTIONS AFTER defaultWriteObject()
      hm2.put(XfemElementNode.ELEMENTS_THAT_I_BELONG_TO, elementsThatIBelongTo);

      // ENRICHMENT_ITEM_LIST_OF_NODE ==> ACTIONS AFTER defaultWriteObject()
      int i = 0;
      enrichmentItemListOfNodeIterator = enrichmentItemListOfNode.listIterator();
      while (enrichmentItemListOfNodeIterator.hasNext()) {
        EnrichmentItem enrichmentItem = enrichmentItemListOfNodeIterator.next();
        List<XfemElement> interactedElements = listOfenrichmentItemInteractedElements.get(i);
        enrichmentItem.setInteractedElements(interactedElements);
        i++;
      }
    } else {
      stream.defaultWriteObject();
    }
  }

  /**
   * readObject.
   * 
   * @param stream stream.
   * @throws IOException exception
   * @throws ClassNotFoundException exception
   */
  private void readObject(ObjectInputStream stream) throws IOException, ClassNotFoundException {
    stream.defaultReadObject();
  }

  /**
   * Returns the contributions of this node to the Ad matrices of the ZZ-BD
   * error estimator. See "Efficient and Accurate Stress Recovery Procedure and
   * A-Posteriori Error Estimator for the Stable Generalized/Extended Finite
   * Element Method", by Lins et al. (2019)
   * 
   * @author Gabriela Fonseca
   * @return ArrayList<IMatrix> that contains the contributions of this node to
   *         the Ad matrices considering d=1, d=2 and d=3, respectively.
   */
  public ArrayList<IMatrix> getAd(Model model) {

    ArrayList<IMatrix> aDList = new ArrayList<IMatrix>(3);

    int numberOfDOFsError = this.getNumberOfDegreesOfFreedomErrorZZBD();

    // 3 matrices will be defined:
    IMatrix finalBlockAd_xx = new IMatrix(numberOfDOFsError, numberOfDOFsError);
    IMatrix finalBlockAd_yy = new IMatrix(numberOfDOFsError, numberOfDOFsError);
    IMatrix finalBlockAd_xy = new IMatrix(numberOfDOFsError, numberOfDOFsError);

    // The cloud of the current node
    ArrayList<Element> cloud = this.getNodeCloud(model);

    for (Element cloudElement : cloud) { // integration over the cloud

      // Getting the local elements (for the 3rd step of global-local
      // analysis)

      ListIterator<GFemElement> le = ((ArrayList<GFemElement>) cloudElement.getElementValues("LOCAL_ELEMENTS")).listIterator();
      while (le.hasNext()) {

        GFemElement localCloudElement = le.next();

        ListIterator<Degeneration> gns = localCloudElement.getDegenerations().listIterator();

        while (gns.hasNext()) { // Loop over the integration points

          IMatrix auxAd_xx = new IMatrix(numberOfDOFsError, numberOfDOFsError);
          IMatrix auxAd_yy = new IMatrix(numberOfDOFsError, numberOfDOFsError);
          IMatrix auxAd_xy = new IMatrix(numberOfDOFsError, numberOfDOFsError);

          Degeneration degeneration = gns.next();

          // Natural coordinates in localCloudElement (son):
          double[] naturalCoordsSon = degeneration.getRepresentation().getNaturalcoords().toDouble();

          // Cartesian coordinates:
          IVector cartesianCoords = localCloudElement.getCartesianPointCoords(naturalCoordsSon);

          // Natural coordinates in cloudElement (father):
          double[] naturalCoordsFather = cloudElement.getNaturalCoords(new IPoint3d(cartesianCoords.getElement(0), cartesianCoords.getElement(1), cartesianCoords.getElement(2))).getCoords();

          // Shape Functions (PU) of cloudElement
          IVector shapePU = cloudElement.getShape().getOriginalShape().getShapeFunction(naturalCoordsFather, cloudElement.getCartesianNodalCoordsMatrix()); // cN
          // is
          // not
          // used

          // Position of Node "node" in the incidence of "cloudElement":
          int positionInCloudElement = ((GFemElement) cloudElement).getIncidencePosition(this);

          // PU of the current node in the current gauss point:
          double pU = shapePU.getElement(positionInCloudElement);

          // Getting the branch functions:

          ArrayList<EnrichmentType> enrichmentArray = this.getArrayNodeValues(Node.ENRICHMENT_ERROR);

          ArrayList<Double> g_xx = new ArrayList<Double>();
          ArrayList<Double> g_yy = new ArrayList<Double>();
          ArrayList<Double> g_xy = new ArrayList<Double>();

          double g0 = 1.0;
          g_xx.add(g0);
          g_yy.add(g0);
          g_xy.add(g0);

          if (enrichmentArray != null) {
            for (int contEnrich = 0; contEnrich < enrichmentArray.size(); contEnrich++) {

              if (enrichmentArray.get(contEnrich) instanceof BranchFunctionsEnrichment) {

                IVector gModeI = ((BranchFunctionsEnrichment) enrichmentArray.get(contEnrich)).getG1(cartesianCoords, this);
                IVector gModeII = ((BranchFunctionsEnrichment) enrichmentArray.get(contEnrich)).getG2(cartesianCoords, this);

                g_xx.add(gModeI.getElement(0));
                g_xx.add(gModeII.getElement(0));

                g_yy.add(gModeI.getElement(1));
                g_yy.add(gModeII.getElement(1));

                g_xy.add(gModeI.getElement(2));
                g_xy.add(gModeII.getElement(2));

              }
            }
          }

          // Positioning in Ad:
          for (int n = 0; n < g_xx.size(); n++) {
            for (int m = 0; m < g_xx.size(); m++) {

              double a_xx = pU * g_xx.get(n) * g_xx.get(m);
              double a_yy = pU * g_yy.get(n) * g_yy.get(m);
              double a_xy = pU * g_xy.get(n) * g_xy.get(m);

              // integration considering the localCloudElement:

              double integrationFactor = localCloudElement.getAnalysisModel().getIntegrationFactor(null, localCloudElement.getCartesianNodalCoordsMatrix(), degeneration.getGeometricProperties());
              double weight = degeneration.getRepresentation().getWeight();
              double jac = localCloudElement.getAnalysisModel().getJacobianTransformation(
                  localCloudElement.getShape().getOriginalShape().getDerivedShapeFunction(naturalCoordsSon, localCloudElement.getLocalCartesianNodalCoordsMatrix()),
                  localCloudElement.getLocalCartesianNodalCoordsMatrix());
              if (localCloudElement.isRedefined()) {
                jac = 1.0;
              }
              double coeff = localCloudElement.getElmCoefficient();

              a_xx = a_xx * weight * jac * integrationFactor * coeff;
              a_yy = a_yy * weight * jac * integrationFactor * coeff;
              a_xy = a_xy * weight * jac * integrationFactor * coeff;

              auxAd_xx.setElement(n, m, a_xx);
              auxAd_yy.setElement(n, m, a_yy);
              auxAd_xy.setElement(n, m, a_xy);

            }

          }

          finalBlockAd_xx.add(auxAd_xx);
          finalBlockAd_yy.add(auxAd_yy);
          finalBlockAd_xy.add(auxAd_xy);
        }
      }
    }

    aDList.add(finalBlockAd_xx);
    aDList.add(finalBlockAd_yy);
    aDList.add(finalBlockAd_xy);

    return (aDList);
  }

  /**
   * Returns the matrix fd of the ZZ-BD error estimator. See "Efficient and
   * Accurate Stress Recovery Procedure and A-Posteriori Error Estimator for the
   * Stable Generalized/Extended Finite Element Method", by Lins et al. (2019)
   * 
   * @author Gabriela Fonseca
   * @throws Exception
   */
  public ArrayList<IVector> getFd(Model model) throws Exception {

    ArrayList<IVector> fDList = new ArrayList<IVector>(3);

    int numberOfDOFsError = this.getNumberOfDegreesOfFreedomErrorZZBD();

    IVector finalFdVector_xx = new IVector(numberOfDOFsError);
    IVector finalFdVector_yy = new IVector(numberOfDOFsError);
    IVector finalFdVector_xy = new IVector(numberOfDOFsError);

    // Auxiliary variables for the block-diagonal matrix

    ArrayList<Element> cloud = this.getNodeCloud(model);

    for (Element cloudElement : cloud) { // integration over the cloud

      // Getting the local elements (for the 3rd step of global-local
      // analysis)

      ListIterator<GFemElement> le = ((ArrayList<GFemElement>) cloudElement.getElementValues("LOCAL_ELEMENTS")).listIterator();
      while (le.hasNext()) {

        GFemElement localCloudElement = le.next();

        ListIterator<Degeneration> gns = localCloudElement.getDegenerations().listIterator();

        while (gns.hasNext()) { // Loop over the integration points

          IVector auxFd_xx = new IVector(numberOfDOFsError);
          IVector auxFd_yy = new IVector(numberOfDOFsError);
          IVector auxFd_xy = new IVector(numberOfDOFsError);

          Degeneration degeneration = gns.next();

          // Natural coordinates in localCloudElement (son):
          double[] naturalCoordsSon = degeneration.getRepresentation().getNaturalcoords().toDouble();

          // Cartesian coordinates:
          IVector cartesianCoords = localCloudElement.getCartesianPointCoords(naturalCoordsSon);

          // Natural coordinates in cloudElement (father):
          double[] naturalCoordsFather = cloudElement.getNaturalCoords(new IPoint3d(cartesianCoords.getElement(0), cartesianCoords.getElement(1), cartesianCoords.getElement(2))).getCoords();

          // Shape Functions (PU) of cloudElement
          IVector shapePU = cloudElement.getShape().getOriginalShape().getShapeFunction(naturalCoordsFather, cloudElement.getCartesianNodalCoordsMatrix()); // cN
          // is
          // not
          // used

          // Position of Node "node" in the incidence of "cloudElement":
          int positionInCloudElement = ((GFemElement) cloudElement).getIncidencePosition(this);

          // PU of the current node in the current gauss point:
          double pU = shapePU.getElement(positionInCloudElement);

          // Stress component at the current gauss point: obtained in
          // localCloudElement (the son)
          IVector stresses = localCloudElement.getPointDualInternalVariables(naturalCoordsSon);

          // Getting the branch functions:

          ArrayList<EnrichmentType> enrichmentArray = this.getArrayNodeValues(Node.ENRICHMENT_ERROR);

          ArrayList<Double> g_xx = new ArrayList<Double>();
          ArrayList<Double> g_yy = new ArrayList<Double>();
          ArrayList<Double> g_xy = new ArrayList<Double>();

          double g0 = 1.0;
          g_xx.add(g0);
          g_yy.add(g0);
          g_xy.add(g0);

          double g1;
          double g2;

          if (enrichmentArray != null) {
            for (int contEnrich = 0; contEnrich < enrichmentArray.size(); contEnrich++) {

              if (enrichmentArray.get(contEnrich) instanceof BranchFunctionsEnrichment) {

                IVector gModeI = ((BranchFunctionsEnrichment) enrichmentArray.get(contEnrich)).getG1(cartesianCoords, this);
                IVector gModeII = ((BranchFunctionsEnrichment) enrichmentArray.get(contEnrich)).getG2(cartesianCoords, this);

                g_xx.add(gModeI.getElement(0));
                g_xx.add(gModeII.getElement(0));

                g_yy.add(gModeI.getElement(1));
                g_yy.add(gModeII.getElement(1));

                g_xy.add(gModeI.getElement(2));
                g_xy.add(gModeII.getElement(2));

              }
            }
          }

          // Positioning in Fd:
          for (int m = 0; m < g_xx.size(); m++) {

            double f_xx = pU * stresses.getElement(0) * g_xx.get(m);
            double f_yy = pU * stresses.getElement(1) * g_yy.get(m);
            double f_xy = pU * stresses.getElement(2) * g_xy.get(m);

            double integrationFactor = localCloudElement.getAnalysisModel().getIntegrationFactor(null, localCloudElement.getCartesianNodalCoordsMatrix(), degeneration.getGeometricProperties());
            double weight = degeneration.getRepresentation().getWeight();
            double jac = localCloudElement.getAnalysisModel().getJacobianTransformation(
                localCloudElement.getShape().getOriginalShape().getDerivedShapeFunction(naturalCoordsSon, localCloudElement.getLocalCartesianNodalCoordsMatrix()),
                localCloudElement.getLocalCartesianNodalCoordsMatrix());
            if (localCloudElement.isRedefined()) {
              jac = 1.0;
            }
            double coeff = localCloudElement.getElmCoefficient();

            f_xx = f_xx * weight * jac * integrationFactor * coeff;
            f_yy = f_yy * weight * jac * integrationFactor * coeff;
            f_xy = f_xy * weight * jac * integrationFactor * coeff;

            auxFd_xx.setElement(m, f_xx);
            auxFd_yy.setElement(m, f_yy);
            auxFd_xy.setElement(m, f_xy);

          }

          finalFdVector_xx.add(auxFd_xx);
          finalFdVector_yy.add(auxFd_yy);
          finalFdVector_xy.add(auxFd_xy);
        }
      }
    }

    fDList.add(finalFdVector_xx);
    fDList.add(finalFdVector_yy);
    fDList.add(finalFdVector_xy);

    return (fDList);
  }

  /**
   * Given a model and a node, returns the node cloud (all the elements that
   * contain this node).
   * 
   * @author Humberto Monteiro
   * @param node Some node.
   * @param model A model.
   * @return A list with the cloud elements.
   */
  public ArrayList<Element> getNodeCloud(Model model) {
    ArrayList<Element> cloud = new ArrayList<Element>();

    for (Element element : model.getElementsList()) {
      for (ElementNode elementNode : element.getIncidence()) {
        // Comparing the node coordinates instead of the labels
        IPoint3d nodeCoords = elementNode.getNode().getPoint();
        if (this.getPoint().equals(nodeCoords)) {
          cloud.add(element);

        }
      }
    }
    return cloud;
  }

}