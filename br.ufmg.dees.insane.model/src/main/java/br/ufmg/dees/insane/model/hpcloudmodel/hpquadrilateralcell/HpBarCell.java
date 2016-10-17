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
import br.ufmg.dees.insane.model.femmodel.element.Bar;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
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
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;
import br.ufmg.dees.insane.util.xfem.Segment;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.TreeSet;

/**
 * A class representing a H-p Cloud Bar cell.
 * 
 * @author Hudson C. Reis Pereira, Fel�cio Bruzzi Barros, Roque Pitangueira
 * @since Jun 2014
 **/
public class HpBarCell extends Bar {

  /**
   * 
   */
  private static final long serialVersionUID = 1L;

  private ParametricElement parametricElement;

  private int crackTreatment;

  // public HpBarCell() {
  // super();
  // // TODO Auto-generated constructor stub
  // }

  /** {@inheritDoc} */
  public void setParametricElm(Element parametricElement) {
    this.parametricElement = ((ParametricElement) parametricElement);
  }

  /** {@inheritDoc} */
  public Element getParametricElm() {
    return this.parametricElement;
  }

  /** A list of protected inner boundaries. */
  private List<Segment> listOfSegments = new ArrayList<Segment>();

  /**
   * 
   * @return A list of inner boundaries.
   */
  public List<Segment> getListOfSegments() {
    return listOfSegments;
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

  /**
   * Sets the list of inner boundaries.
   * 
   * @param listOfSegments segments
   */
  public void setListOfSegments(List<Segment> listOfSegments) {
    this.listOfSegments = listOfSegments;
  }

  /** {@inheritDoc} */
  @Override
  public void init() {

    // this.initIntegrationOrder();

    // creating correct number of degenerations
    // int dgNumber = this.integrationOrder[0];
    // if (this.integrationOrder[1] != 0) {
    // dgNumber = dgNumber * this.integrationOrder[1];
    // }
    // if (this.integrationOrder[2] != 0) {
    // dgNumber = dgNumber * this.integrationOrder[2];
    // }
    // for (int i = 1; i < dgNumber; i++) {
    // this.addDegeneration(this.getDegenerations().get(0));
    // }
    this.setProblemDriver();
    this.setDOFLabels();
    this.initDegenerations();
    ListIterator<Degeneration> dgs = this.getDegenerations().listIterator();
    while (dgs.hasNext()) {
      Degeneration dgn = dgs.next();
      dgn.init();
    }

    this.setElementGlobalIndexes();

  }

  /** The Integration Order of this Element. */
  private int[] integrationOrder;

  /**
   * Constructs a HpBarCell.
   */
  public HpBarCell() {
    integrationOrder = new int[3];
  }

  /**
   * Gets the integration order of this element.
   * 
   * @return Returns the integration order of this element.
   */
  public int[] getIntegrationOrder() {
    return this.integrationOrder;
  }

  /**
   * Sets the integration order of this element.
   * 
   * @param io The IntegrationOrder to set.
   */
  public void setIntegrationOrder(int[] io) {
    this.integrationOrder = io;
  }

  /**
   * Inits the integration order of this element with the default integration
   * order informed by the shape. If another integration order was previously
   * informed, as to reduce it, this method does nothing.
   */
  private void initIntegrationOrder() {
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
   * Sets DOF labels.
   */
  @Override
  public void setDOFLabels() {
    ArrayList<MfreeNode> incidence = getSupportDomain();
    ArrayList<StringPointValues> nodalDOFlabels = this.getAnalysisModel().getDOFLabels(incidence.size());
    Iterator<MfreeNode> nodes = incidence.iterator();
    int i = 0;
    StringPointValues oldDOFs = new StringPointValues();
    StringPointValues newDOFs = new StringPointValues();
    while (nodes.hasNext()) {
      MfreeNode node = nodes.next();
      newDOFs = nodalDOFlabels.get(i);
      node.setDofLables(newDOFs);
      if ((node.getNodeValues(Node.DOF_LABELS) == null)) {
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
    ArrayList<ElementNode> shapeIncidence = getIncidence(); // Aqui
    nodalDOFlabels = getAnalysisModel().getDOFLabels(shapeIncidence.size());
    oldDOFs = new StringPointValues();
    newDOFs = new StringPointValues();
    Iterator<ElementNode> elmNodes = shapeIncidence.iterator();
    i = 0;
    while (elmNodes.hasNext()) {
      MfreeNode mfNode = elmNodes.next().getMfreeNode();
      if (!(mfNode == null)) {
        newDOFs = nodalDOFlabels.get(i);
        mfNode.setDofLables(newDOFs);
        if ((mfNode.getNodeValues(Node.DOF_LABELS) == null)) {
          this.getNode(i).getMfreeNode().init(newDOFs);
        } else {
          oldDOFs = (StringPointValues) mfNode.getNodeValues(Node.DOF_LABELS);
          if (newDOFs.getSize() > oldDOFs.getSize()) {
            this.getNode(i).getMfreeNode().init(newDOFs);
          } else {
            this.getNode(i).getMfreeNode().init(oldDOFs); // HpCloud
          }
        }
        i++;
      }
    }
  }

  /** {@inheritDoc} */
  public ArrayList<MfreeNode> findCellSupportDomain(ArrayList<MfreeNode> domainNodes) {
    ArrayList<ElementNode> incidence = getIncidence();
    TreeSet<MfreeNode> sn = new TreeSet<MfreeNode>();
    ListIterator<MfreeNode> nodes = domainNodes.listIterator();

    while (nodes.hasNext()) {
      MfreeNode node = nodes.next();
      for (int i = 0; i < incidence.size(); i++) {
        if (node.isInside(incidence.get(i).getPoint())) {
          sn.add(node);
        }
      }
    }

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
  public ArrayList<MfreeNode> findCellSupportDomain(ArrayList<MfreeNode> domainNodes, List<Segment> listOfSegments) {
    ArrayList<ElementNode> incidence = getIncidence();
    TreeSet<MfreeNode> sn = new TreeSet<MfreeNode>();
    ListIterator<MfreeNode> nodes = domainNodes.listIterator();

    while (nodes.hasNext()) {
      MfreeNode node = nodes.next();
      for (int i = 0; i < incidence.size(); i++) {
        MfreeNode mfNode = new MfreeNode(incidence.get(i).getNode());
        if (node.isInside(mfNode)) {
          Segment sAB = new Segment(node.getPoint(), mfNode.getPoint());
          ListIterator<Segment> segments = listOfSegments.listIterator();
          boolean intersects = false;
          while (segments.hasNext() && !intersects) {
            Segment seg = segments.next();
            if (sAB.properIntersection(seg)) {
              intersects = true;
            }
          }
          if (!intersects) {
            sn.add(node);
          }
        }
      }
    }

    ArrayList<MfreeNode> dn = new ArrayList<MfreeNode>(sn.size());
    Iterator<MfreeNode> nodeIterator = sn.iterator();
    while (nodeIterator.hasNext()) {
      MfreeNode node = nodeIterator.next();
      dn.add(node);
    }

    // altera��o d�bora 31/08/2015
    // boolean deb = false;
    // if (deb) {
    // return domainNodes;
    // } else {
    return dn;
    // }

  }

  /** {@inheritDoc} */
  @Override
  public TreeSet<MfreeNode> findCellSupportDomain(TreeSet<MfreeNode> domainNodes) {
    ArrayList<ElementNode> incidence = getIncidence();
    TreeSet<MfreeNode> sn = new TreeSet<MfreeNode>();
    Iterator<MfreeNode> nodes = domainNodes.iterator();

    while (nodes.hasNext()) {
      MfreeNode node = nodes.next();
      for (int i = 0; i < incidence.size(); i++) {
        MfreeNode mfNode = new MfreeNode(incidence.get(i).getNode());
        if (mfNode.isInside(node)) {
          sn.add(node);
        }
      }
    }

    return sn;
  }

  /** {@inheritDoc} */
  @Override
  public ArrayList<MfreeNode> findPointSupportDomain(IPoint3d x, ArrayList<MfreeNode> cellSupportNodes) {
    TreeSet<MfreeNode> sn = new TreeSet<MfreeNode>();
    ListIterator<MfreeNode> nodes = cellSupportNodes.listIterator();

    while (nodes.hasNext()) {
      MfreeNode node = nodes.next();
      if (node.isInside(x)) {
        sn.add(node);
      }
    }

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
    TreeSet<MfreeNode> sn = new TreeSet<MfreeNode>();
    ListIterator<MfreeNode> nodes = cellSupportNodes.listIterator();

    while (nodes.hasNext()) {
      MfreeNode node = nodes.next();
      if (node.isInside(x)) {
        Segment sAB = new Segment(node.getPoint(), x);
        ListIterator<Segment> segments = listOfSegments.listIterator();
        boolean intersects = false;
        while (segments.hasNext() && !intersects) {
          Segment seg = segments.next();
          if (sAB.properIntersection(seg)) {
            intersects = true;
          }
        }
        if (!intersects) {
          sn.add(node);
        }
      }
    }

    ArrayList<MfreeNode> dn = new ArrayList<MfreeNode>(sn.size());
    Iterator<MfreeNode> nodeIterator = sn.iterator();
    while (nodeIterator.hasNext()) {
      MfreeNode node = nodeIterator.next();
      dn.add(node);
    }

    // altera��o d�bora 13/08/2015
    boolean deb = false;
    if (deb) {
      return cellSupportNodes;
    } else {
      return dn;
    }

  }

  /** {@inheritDoc} */
  @Override
  public TreeSet<MfreeNode> findPointSupportDomain(IPoint3d x, TreeSet<MfreeNode> cellSupportNodes) {
    TreeSet<MfreeNode> sn = new TreeSet<MfreeNode>();
    Iterator<MfreeNode> nodes = cellSupportNodes.iterator();

    while (nodes.hasNext()) {
      MfreeNode node = nodes.next();
      if (node.isInside(x)) {
        sn.add(node);
      }
    }

    return sn;
  }

  /** {@inheritDoc} */
  @Override
  public int[] getCellLocalEquationsNumber() {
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
                                                   // de liberdade dentro do
                                                   // dom�nio de suporte do n�
    }
    // return
    // this.getAnalysisModel().getNumberOfDOF(this.getSupportDomain().size());
    return ndf;
  }

  /**
   * Sets the dof indexes in the element according with global analysis model.
   * <p>
   * Method must be called after the method init() of the element.
   * 
   */
  @Override
  public void setElementGlobalIndexes() {
    MfreeNode node;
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

    Iterator<ElementNode> elmNodes = getIncidence().iterator();
    while (elmNodes.hasNext()) {
      node = elmNodes.next().getMfreeNode();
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
  public MfreeNode getMfreeNode(int a) {
    return getSupportDomain().get(a);
  }

  /**
   * Returns the Node with the specified label.
   * 
   * @param a The label of the desired Node.
   * @return The Node with the specified label.
   */
  public MfreeNode getMfreeNode(String a) {
    MfreeNode node;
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
    // MfreeShape mfShape = this.getMfreeShape();
    if (this.getProblemDriver().getLabel().equals("HpCloudParametricSCNI")) { // 01/03/2014
      MfreeShape mfShape = this.getMfreeShape();
      int k = 1;
      for (int i = 0; i < (this.getIntegrationOrder()[0]); i++) {
        Degeneration deg = (this.getDegenerations().get(k - 1));
        INaturalCoords nc = deg.getRepresentation().getNaturalcoords();
        HashMap<String, Object> meshFreeValues = new HashMap<String, Object>(4);
        meshFreeValues.put(Degeneration.COUPLING_ELEMENT, this.getCouplingElement());
        IPoint3d xq = new IPoint3d(this.getCartesianPointCoords(nc.toDouble()).toDoubleArray());
        ArrayList<MfreeNode> degsd = findPointSupportDomain(xq, getSupportDomain(), getListOfSegments());
        meshFreeValues.put(Degeneration.SUPPORT_DOMAIN, degsd);
        meshFreeValues.put(Degeneration.SHAPE_FUNCTIONS, mfShape.getShapeFunction(xq, degsd, couplingElement,
            parametricElement, parametricElement.getAnalysisModel()));
        if ((i == 0 || i == (this.getIntegrationOrder()[0] - 1))) {
          meshFreeValues.put(Degeneration.SHOULD_PERSIST, true);
        } else {
          meshFreeValues.put(Degeneration.SHOULD_PERSIST, false);
        }
        deg.setMeshFreeValues(meshFreeValues);
        k++;
      }
      initNodalIntegrationWeight();

    } else {
      HpCloudEnrichedShape enrichedShape = (HpCloudEnrichedShape) this.getMfreeShape();
      int k = 1;
      IntegrationPoint ip = new GaussPoint();
      for (int i = 0; i < (this.getIntegrationOrder()[0]); i++) {
        Representation representation = new Representation();
        INaturalCoords nc = new INaturalCoords();
        nc.setCsi1(ip.getCoord(this.getIntegrationOrder()[0] - 1, i));
        representation.setNaturalcoords(nc);
        representation.setWeight(ip.getWeight(this.getIntegrationOrder()[0] - 1, i));
        representation.setAnalysisModel(this.getAnalysisModel());
        representation.setCm(this.getConstitutiveModel());
        (this.getDegenerations().get(k - 1)).setRepresentation(representation);
        (this.getDegenerations().get(k - 1)).setLabel("IP-" + k);

        HashMap<String, Object> meshFreeValues = new HashMap<String, Object>(4);
        meshFreeValues.put(Degeneration.COUPLING_ELEMENT, this.getCouplingElement());
        IPoint3d xq = new IPoint3d(this.getCartesianPointCoords(nc.toDouble()).toDoubleArray());
        ArrayList<MfreeNode> degsd = findPointSupportDomain(xq, getSupportDomain(), getListOfSegments());

        meshFreeValues.put(Degeneration.SUPPORT_DOMAIN, degsd);

        meshFreeValues.put(Degeneration.SHAPE_FUNCTIONS, enrichedShape.getShapeFunction(xq, degsd, couplingElement,
            parametricElement, parametricElement.getAnalysisModel()));
        if ((i == 0 || i == (this.getIntegrationOrder()[0] - 1))) {
          meshFreeValues.put(Degeneration.SHOULD_PERSIST, true);
        } else {
          meshFreeValues.put(Degeneration.SHOULD_PERSIST, false);
        }
        (this.getDegenerations().get(k - 1)).setMeshFreeValues(meshFreeValues);
        k++;
      }
    }
  }

  /**
   * Initializes the nodal integration weights for line integration.
   */
  public void initNodalIntegrationWeight() {
    ArrayList<Double> weights = this.getShape().getNodeIntegrationWeigths(this.getLength());
    for (int i = 0; i < this.getIncidence().size(); ++i) {
      this.getIncidence().get(i).getMfreeNode().setNodalIntegrationWeight(weights.get(i));
    }
  }

  /**
   * Return the IMatrix containing the Internal Variables in all element nodes.
   * This method places all Internal Variables at each node in one column of
   * output matrix.
   * 
   * @return nodalInternalVar The Internal Variables in all element nodes.
   */
  public IMatrix getNodalPointInternalVariables() {
    IMatrix c = this.getCartesianNodalCoordsMatrix();
    IMatrix natCoords = getShape().getNaturalNodalCoords();
    IMatrix nodalInternalVar = new IMatrix(getAnalysisModel().getNumberOfInternalVariables(), natCoords.getNumCol());
    double[] aNodeNatCoord = new double[natCoords.getNumRow()];
    for (int i = 0; i < natCoords.getNumCol(); i++) {
      for (int j = 0; j < natCoords.getNumRow(); j++) {
        aNodeNatCoord[j] = c.getElement(i, j);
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
    IMatrix c = this.getCartesianNodalCoordsMatrix();
    IMatrix natCoords = getShape().getNaturalNodalCoords();
    IMatrix nodalDualInternalVar = new IMatrix(getAnalysisModel().getNumberOfDualInternalVariables(),
        natCoords.getNumCol());
    double[] aNodeNatCoord = new double[natCoords.getNumRow()];
    for (int i = 0; i < natCoords.getNumCol(); i++) {
      for (int j = 0; j < natCoords.getNumRow(); j++) {
        aNodeNatCoord[j] = c.getElement(i, j);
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
    IMatrix allValues = new IMatrix(getAnalysisModel().getNumberOfInternalVariables(), numDegToExtrapolate);
    int count = 0;
    for (int i = 0; i < degenerations.size(); i++) {
      Degeneration dg = (degenerations.get(i));
      if ((Boolean) dg.getMeshFreeValues().get(Degeneration.SHOULD_PERSIST)) {
        coords.add(dg.getRepresentation().getNaturalcoords());
        IVector iv = (IVector) dg.getRepresentation().getConstitutiveVariables().get(Degeneration.IVAR);
        for (int j = 0; j < iv.getSize(); j++) {
          allValues.setElement(j, count, iv.getElement(j));
        }
        count++;
      }
    }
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
    double[] elmNodeStateVariables = new double[(this.getNumberOfDegreesOfFreedom())];
    ListIterator<MfreeNode> nodes = getSupportDomain().listIterator();
    int j = 0;
    while (nodes.hasNext()) {
      int k = 0;
      MfreeNode node = nodes.next();
      StringPointValues dofLabels = node.getDofLables();
      int nDOF = dofLabels.getSize();
      for (int i = 0; i < nDOF; i++) {
        if (nDOF == getGlobalAnalysisModel().getNumberOfDOF(1)) {
          elmNodeStateVariables[k + j] = node.getNodeValues(MfreeNode.MLS_PARAMETERS)
              .getDoublePointValue(node.getGlobalDOFIndexes().getIntPointValue(i));
        } else {
          elmNodeStateVariables[k + j] = node.getNodeValues(MfreeNode.MLS_PARAMETERS).getDoublePointValue(i);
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
    double[] elmNodeStateVariables = new double[this.getAnalysisModel().getNumberOfDOF(sd.size())];
    ListIterator<MfreeNode> nodes = sd.listIterator();
    int j = 0;
    while (nodes.hasNext()) {
      int k = 0;
      MfreeNode node = nodes.next();
      StringPointValues dofLabels = node.getDofLables();
      int nDOF = dofLabels.getSize();
      for (int i = 0; i < nDOF; i++) {
        if (nDOF == getGlobalAnalysisModel().getNumberOfDOF(1)) {
          elmNodeStateVariables[k + j] = node.getNodeValues(MfreeNode.MLS_PARAMETERS)
              .getDoublePointValue(node.getGlobalDOFIndexes().getIntPointValue(i));
        } else {
          elmNodeStateVariables[k + j] = node.getNodeValues(MfreeNode.MLS_PARAMETERS).getDoublePointValue(i);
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
    IMatrix c = this.getCartesianNodalCoordsMatrix();
    IPoint3d xq = new IPoint3d(a[0], a[1]);
    ArrayList<MfreeNode> sd = this.findPointSupportDomain(xq, getSupportDomain());
    IVector displ = new IVector(this.getStateVariables(sd));
    AnalysisModel am = getAnalysisModel();
    Element couplingElement = this.getElementContainingPoint(xq, this.getCouplingElementsList());
    IMatrix aux = getMfreeShape().getShapeFunction(xq, sd, couplingElement);
    IVector phi = new IVector(aux.getNumCol());
    aux.getRow(0, phi);
    IMatrix dphi = new IMatrix(aux.getNumRow() - 1, aux.getNumCol());
    aux.copySubMatrix(1, 0, aux.getNumRow() - 1, aux.getNumCol(), 0, 0, dphi);
    IMatrix matrixB;
    if (am instanceof PlaneShell) {
      Shape ms = ((FlatShellShape) this.getShape()).getMembraneShapeFunction();
      Shape bs = ((FlatShellShape) this.getShape()).getBendingShapeFunction();
      IMatrix cl = ((PlaneShell) am).getLocalCoords(am.getRotationMatrix(null, c), c);
      matrixB = ((PlaneShell) am).getInternalVariablesOperator(ms.getDerivedShapeFunction(a, cl),
          ms.getSecondDerivedShapeFunction(a, cl), ms.getShapeFunction(a, cl), bs.getDerivedShapeFunction(a, cl),
          bs.getSecondDerivedShapeFunction(a, cl), bs.getShapeFunction(a, cl), c);
    } else {
      matrixB = am.getInternalVariablesOperator(dphi, null, phi, c);
    }
    matrixB = getDegenerations().get(0).internalVariableOperatorModifier(matrixB);
    IVector intVarMls = matrixB.mul(displ);
    IVector intVarFem = new IVector(intVarMls.getSize());

    if (couplingElement != null) {
      double[] elemNaturalCoords = couplingElement.getNaturalCoords(xq).getCoords();
      boolean insideElement = true;
      for (int i = 0; i < elemNaturalCoords.length; i++) {
        insideElement = insideElement && (Math.abs(elemNaturalCoords[i]) <= (1.0 + 1.0e-8));
      }

      if (insideElement) {
        Shape femShape = couplingElement.getShape();
        IMatrix elemCartesianNodalCoordsMatrix = couplingElement.getLocalCartesianNodalCoordsMatrix();
        IVector femShapeFunction = femShape.getShapeFunction(elemNaturalCoords, elemCartesianNodalCoordsMatrix);
        IMatrix femDerivedShapeFunction = femShape.getDerivedShapeFunction(elemNaturalCoords,
            elemCartesianNodalCoordsMatrix);
        IMatrix femSecondDerivedShapeFunction = femShape.getSecondDerivedShapeFunction(elemNaturalCoords,
            elemCartesianNodalCoordsMatrix);

        AnalysisModel femAnalysisModel = couplingElement.getAnalysisModel();
        IMatrix femB = femAnalysisModel.getInternalVariablesOperator(femDerivedShapeFunction,
            femSecondDerivedShapeFunction, femShapeFunction, elemCartesianNodalCoordsMatrix);
        femB = couplingElement.getDegenerations().get(0).internalVariableOperatorModifier(femB);

        IMatrix femMatrixB = new IMatrix(femB.getNumRow(), femB.getNumCol());
        IVector femDispl = new IVector(couplingElement.getStateVariables());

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
      }
    }

    intVarMls.add(intVarFem);

    return intVarMls;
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
    Element couplingElement = this.getElementContainingPoint(xq, this.getCouplingElementsList());
    IMatrix aux = node.getShapeFunctions();
    IVector phi = new IVector(aux.getNumCol()); // shape function in global
    aux.getRow(0, phi);
    IMatrix dphi = new IMatrix(aux.getNumRow() - 1, aux.getNumCol()); // first
    aux.copySubMatrix(1, 0, aux.getNumRow() - 1, aux.getNumCol(), 0, 0, dphi);
    IMatrix matrixB;
    if (am instanceof PlaneShell) {
      Shape ms = ((FlatShellShape) this.getShape()).getMembraneShapeFunction();
      Shape bs = ((FlatShellShape) this.getShape()).getBendingShapeFunction();
      IMatrix cl = ((PlaneShell) am).getLocalCoords(am.getRotationMatrix(null, c), c);
      matrixB = ((PlaneShell) am).getInternalVariablesOperator(ms.getDerivedShapeFunction(a, cl),
          ms.getSecondDerivedShapeFunction(a, cl), ms.getShapeFunction(a, cl), bs.getDerivedShapeFunction(a, cl),
          bs.getSecondDerivedShapeFunction(a, cl), bs.getShapeFunction(a, cl), c);
    } else {
      matrixB = am.getInternalVariablesOperator(dphi, null, phi, c);
    }
    matrixB = getDegenerations().get(0).internalVariableOperatorModifier(matrixB);
    IVector intVarMls = matrixB.mul(displ);
    IVector intVarFem = new IVector(intVarMls.getSize());

    if (couplingElement != null) {
      double[] elemNaturalCoords = a;

      Shape femShape = couplingElement.getShape();
      IMatrix elemCartesianNodalCoordsMatrix = couplingElement.getLocalCartesianNodalCoordsMatrix();
      IVector femShapeFunction = femShape.getShapeFunction(elemNaturalCoords, elemCartesianNodalCoordsMatrix);
      IMatrix femDerivedShapeFunction = femShape.getDerivedShapeFunction(elemNaturalCoords,
          elemCartesianNodalCoordsMatrix);
      IMatrix femSecondDerivedShapeFunction = femShape.getSecondDerivedShapeFunction(elemNaturalCoords,
          elemCartesianNodalCoordsMatrix);

      AnalysisModel femAnalysisModel = couplingElement.getAnalysisModel();
      IMatrix femB = femAnalysisModel.getInternalVariablesOperator(femDerivedShapeFunction,
          femSecondDerivedShapeFunction, femShapeFunction, elemCartesianNodalCoordsMatrix);
      femB = couplingElement.getDegenerations().get(0).internalVariableOperatorModifier(femB);

      IMatrix femMatrixB = new IMatrix(femB.getNumRow(), femB.getNumCol());
      IVector femDispl = new IVector(couplingElement.getStateVariables());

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
    }
    intVarMls.add(intVarFem);
    return intVarMls;
  }

  /**
   * Return the Internal Variables in a provided point.
   * 
   * @param dg The Degeneration located in the point.
   * @return The IVector containing the Internal Variables in a provided point
   */
  @SuppressWarnings("unchecked")
  public IVector getPointInternalVariables(Degeneration dg) {
    double[] a = dg.getRepresentation().getNaturalcoords().toDouble();
    IMatrix c = this.getCartesianNodalCoordsMatrix();
    ArrayList<MfreeNode> degsd = (ArrayList<MfreeNode>) dg.getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
    IVector displ = new IVector(this.getStateVariables(degsd));
    AnalysisModel am = getAnalysisModel();
    IPoint3d xq = new IPoint3d(getCartesianPointCoords(a).toDoubleArray());

    Element couplingElement = (Element) dg.getMeshFreeValues().get(Degeneration.COUPLING_ELEMENT);
    IMatrix aux = (IMatrix) dg.getMeshFreeValues().get(Degeneration.SHAPE_FUNCTIONS);
    IVector phi = new IVector(aux.getNumCol()); // shape function in global
    aux.getRow(0, phi);
    IMatrix dphi = new IMatrix(aux.getNumRow() - 1, aux.getNumCol()); // first
    aux.copySubMatrix(1, 0, aux.getNumRow() - 1, aux.getNumCol(), 0, 0, dphi);
    IMatrix matrixB;
    if (am instanceof PlaneShell) {
      Shape ms = ((FlatShellShape) this.getShape()).getMembraneShapeFunction();
      Shape bs = ((FlatShellShape) this.getShape()).getBendingShapeFunction();
      matrixB = ((PlaneShell) am).getInternalVariablesOperator(ms.getDerivedShapeFunction(a, c),
          ms.getSecondDerivedShapeFunction(a, c), ms.getShapeFunction(a, c), bs.getDerivedShapeFunction(a, c),
          bs.getSecondDerivedShapeFunction(a, c), bs.getShapeFunction(a, c), c);
    } else {
      matrixB = am.getInternalVariablesOperator(dphi, null, phi, c);
    }
    matrixB = dg.internalVariableOperatorModifier(matrixB);
    IVector intVarMls = matrixB.mul(displ);
    IVector intVarFem = new IVector(intVarMls.getSize());

    if (couplingElement != null) {
      double[] elemNaturalCoords = couplingElement.getNaturalCoords(xq).getCoords();
      boolean insideElement = true;
      for (int i = 0; i < elemNaturalCoords.length; i++) {
        insideElement = insideElement && (Math.abs(elemNaturalCoords[i]) <= (1.0 + 1.0e-8));
      }

      if (insideElement) {
        Shape femShape = couplingElement.getShape();
        IMatrix elemCartesianNodalCoordsMatrix = couplingElement.getLocalCartesianNodalCoordsMatrix();
        IVector femShapeFunction = femShape.getShapeFunction(elemNaturalCoords, elemCartesianNodalCoordsMatrix);
        IMatrix femDerivedShapeFunction = femShape.getDerivedShapeFunction(elemNaturalCoords,
            elemCartesianNodalCoordsMatrix);
        IMatrix femSecondDerivedShapeFunction = femShape.getSecondDerivedShapeFunction(elemNaturalCoords,
            elemCartesianNodalCoordsMatrix);

        AnalysisModel femAnalysisModel = couplingElement.getAnalysisModel();
        IMatrix femB = femAnalysisModel.getInternalVariablesOperator(femDerivedShapeFunction,
            femSecondDerivedShapeFunction, femShapeFunction, elemCartesianNodalCoordsMatrix);
        femB = dg.internalVariableOperatorModifier(femB);
        IMatrix femMatrixB = new IMatrix(femB.getNumRow(), femB.getNumCol());
        IVector femDispl = new IVector(couplingElement.getStateVariables());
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
      }
    }
    intVarMls.add(intVarFem);
    return intVarMls;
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
   * 
   * @return the length of this colinear nodes element
   */
  public double getLength() {
    double l = 0.0;
    double aux = 0.0;
    double dx = 0.0;
    double dy = 0.0;
    IPoint3d n1 = this.getIncidence().get(0);
    for (int i = 1; i < this.getIncidence().size(); ++i) {
      IPoint3d n2 = this.getIncidence().get(i);
      dx = n1.getX() - n2.getX();
      dy = n1.getY() - n2.getY();
      aux = Math.sqrt(dx * dx + dy * dy);
      if (aux > l) {
        l = aux;
      }
    }
    return l;
  }

  /**
   * Pre Initializes the BarCell degenerations. This method is necessary because
   * the way the domain support of a long bar must be set, not by the nodes
   * domain support, but by the degenerations AND nodes domain supports. Must be
   * called before BarCell.init().
   */
  public void preInitDegenerations() {
    int dgNumber = this.getIntegrationOrder()[0];
    for (int i = 1; i < dgNumber; i++) {
      this.addDegeneration(this.getDegenerations().get(0));
    }
    int k = 1;
    IntegrationPoint ip = new GaussPoint();
    for (int i = 0; i < (this.getIntegrationOrder()[0]); i++) {
      Representation representation = new Representation();
      INaturalCoords nc = new INaturalCoords();
      nc.setCsi1(ip.getCoord(this.getIntegrationOrder()[0] - 1, i));
      representation.setNaturalcoords(nc);
      representation.setWeight(ip.getWeight(this.getIntegrationOrder()[0] - 1, i));
      representation.setAnalysisModel(this.getAnalysisModel());
      representation.setCm(this.getConstitutiveModel());
      IPoint3d xq = new IPoint3d(this.getCartesianPointCoords(nc.toDouble()).toDoubleArray());
      (this.getDegenerations().get(k - 1)).setRepresentation(representation);
      (this.getDegenerations().get(k - 1)).setLabel("IP-" + k);
      (this.getDegenerations().get(k - 1)).getRepresentation().setCartesianCoords(xq);
      k++;
    }
  }

}
