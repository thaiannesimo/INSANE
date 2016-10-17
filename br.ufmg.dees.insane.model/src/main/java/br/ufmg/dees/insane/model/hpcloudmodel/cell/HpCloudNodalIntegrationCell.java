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
import br.ufmg.dees.insane.analysismodel.KirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.Plane;
import br.ufmg.dees.insane.analysismodel.PolarPlane;
import br.ufmg.dees.insane.analysismodel.ReissnerMindlinPlate;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationLeukart;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationLeukartSimo;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationLeukartVree;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationMicropolar;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationMicrostretch;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationOzbolt;
import br.ufmg.dees.insane.materialmedia.degeneration.PlaneShellThickness;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.materialmedia.degeneration.Thickness;
import br.ufmg.dees.insane.materialmedia.degeneration.UnifiedMicroplaneDegeneration;
import br.ufmg.dees.insane.materialmedia.materialpoint.MaterialPoint;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.NodalIntegrationCell;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.hpcloudmodel.problemdriver.HpCloudParametricSCNI;
import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
import br.ufmg.dees.insane.model.mfreemodel.shape.MfreeShape;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.numericalintegration.GaussPoint;
import br.ufmg.dees.insane.util.numericalintegration.IntegrationPoint;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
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
 * A class representing a Mesh Free Nodal Integration Cell, which is the
 * integration domain of a node in nodal integration schemes.
 * 
 * @author Breno Faria, Roque Pitangueira adapted by Hudson C. R. Pereira,
 *         Felicio B. Barros.
 * @since jan 2015
 **/
public class HpCloudNodalIntegrationCell extends NodalIntegrationCell {

  private static final long serialVersionUID = 1L;

  private ParametricElement parametricElement;

  /** A list of protected inner boundaries. */
  private List<Segment> listOfSegments = new ArrayList<Segment>();

  /**
   * A list of the boundaries of this cell. The list is in counterclockwise
   * direction. The last point is the same as the first one, in another words,
   * the segments set a closed domain.
   */
  private List<Segment> listOfBoundaries = new ArrayList<Segment>();

  /**
   * The list of integration points which will be used to obtain the matrix B of
   * this node.
   */
  private List<Degeneration> boundariesIntegrationPoints = new ArrayList<Degeneration>();

  /**
   * @return The list of boundaries integration points.
   */
  public List<Degeneration> getBoundariesIntegrationPoints() {
    return boundariesIntegrationPoints;
  }

  /**
   * @param boundariesIntegrationPoints The boundaries integration points to
   *          set.
   */
  public void setBoundariesIntegrationPoints(List<Degeneration> boundariesIntegrationPoints) {
    this.boundariesIntegrationPoints = boundariesIntegrationPoints;
  }

  @Override
  public String getLabel() {
    return "HpCloudNodalIntegrationCell";
  }

  /**
   * @return element.
   */
  public ParametricElement getElm() {
    return parametricElement;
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
   * @param dg The Degeneration point to be added to the boundaries integration
   *          points list.
   */
  public void addBoundaryIntegrationPoint(Degeneration dg) {
    if (dg instanceof PrescribedDegeneration) {
      try {
        this.getBoundariesIntegrationPoints().add((PrescribedDegeneration) (((PrescribedDegeneration) dg).clone()));
      } catch (CloneNotSupportedException e) {
        e.printStackTrace();
      }
    } else if (dg instanceof UnifiedMicroplaneDegeneration) {
      UnifiedMicroplaneDegeneration dgn = (UnifiedMicroplaneDegeneration) dg;
      try {
        dgn = (UnifiedMicroplaneDegeneration) ((UnifiedMicroplaneDegeneration) dg).clone();
        for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
          try {
            dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
          } catch (CloneNotSupportedException e) {
            e.printStackTrace();
          }
        }
      } catch (CloneNotSupportedException e1) {
        e1.printStackTrace();
      }
      this.getBoundariesIntegrationPoints().add(dgn);
    } else if (dg instanceof MicroplaneDegenerationOzbolt) {
      MicroplaneDegenerationOzbolt dgn = (MicroplaneDegenerationOzbolt) dg;
      try {
        dgn = (MicroplaneDegenerationOzbolt) ((MicroplaneDegenerationOzbolt) dg).clone();
        for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
          try {
            dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
          } catch (CloneNotSupportedException e) {
            e.printStackTrace();
          }
        }
      } catch (CloneNotSupportedException e1) {
        e1.printStackTrace();
      }
      this.getBoundariesIntegrationPoints().add(dgn);
    } else if (dg instanceof MicroplaneDegenerationLeukartVree || dg instanceof MicroplaneDegenerationLeukartSimo) {
      MicroplaneDegenerationLeukart dgn = (MicroplaneDegenerationLeukart) dg;
      try {
        dgn = (MicroplaneDegenerationLeukart) ((MicroplaneDegenerationLeukart) dg).clone();
        for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
          try {
            dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
          } catch (CloneNotSupportedException e) {
            e.printStackTrace();
          }
        }
      } catch (CloneNotSupportedException e1) {
        e1.printStackTrace();
      }
      this.getBoundariesIntegrationPoints().add(dgn);
    } else if (dg instanceof MicroplaneDegenerationMicrostretch) {
      MicroplaneDegenerationMicrostretch dgn = (MicroplaneDegenerationMicrostretch) dg;
      try {
        dgn = (MicroplaneDegenerationMicrostretch) ((MicroplaneDegenerationMicrostretch) dg).clone();
        for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
          try {
            dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
          } catch (CloneNotSupportedException e) {
            e.printStackTrace();
          }
        }
      } catch (CloneNotSupportedException e1) {
        e1.printStackTrace();
      }
      this.getBoundariesIntegrationPoints().add(dgn);
    } else if (dg instanceof MicroplaneDegenerationMicropolar) {
      MicroplaneDegenerationMicropolar dgn = (MicroplaneDegenerationMicropolar) dg;
      try {
        dgn = (MicroplaneDegenerationMicropolar) ((MicroplaneDegenerationMicropolar) dg).clone();
        for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
          try {
            dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
          } catch (CloneNotSupportedException e) {
            e.printStackTrace();
          }
        }
      } catch (CloneNotSupportedException e1) {
        e1.printStackTrace();
      }
      this.getBoundariesIntegrationPoints().add(dgn);
    } else if (dg instanceof Thickness) {
      Degeneration dgn;
      dgn = new Thickness();
      dgn.setOriginalLabel(dg.getOriginalLabel());
      for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
        try {
          (dgn).add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
        } catch (CloneNotSupportedException e) {
          e.printStackTrace();
        }
      }
      this.getBoundariesIntegrationPoints().add(dgn);
    } else if (dg instanceof PlaneShellThickness) {
      Degeneration dgn;
      dgn = new PlaneShellThickness();
      dgn.setOriginalLabel(dg.getOriginalLabel());
      for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
        try {
          (dgn).add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
        } catch (CloneNotSupportedException e) {
          e.printStackTrace();
        }
      }
      this.getBoundariesIntegrationPoints().add(dgn);
    }
  }

  /**
   * A list of the boundaries of this cell. The list is in counterclockwise
   * direction. The last point is the same as the first one, in another words,
   * the segments set a closed domain.
   * 
   * @return the listOfBoundaries of this cell
   */
  public List<Segment> getListOfBoundaries() {
    return listOfBoundaries;
  }

  /**
   * A list of the boundaries of this cell. The list must be in counterclockwise
   * direction. The last point must be the same from the first one, in another
   * words, the segments set a closed domain.
   * 
   * @param listOfBoundaries the listOfBoundaries to set
   */
  public void setListOfBoundaries(List<Segment> listOfBoundaries) {
    this.listOfBoundaries = listOfBoundaries;
  }

  /**
   * 
   * @return The list of vertices of this integration cell
   */
  public ArrayList<IPoint3d> getListOfBoundariesVertices() {
    ArrayList<IPoint3d> points = new ArrayList<IPoint3d>();
    ListIterator<Segment> segs = this.listOfBoundaries.listIterator();
    while (segs.hasNext()) {
      Segment seg = segs.next();
      points.add(seg.getSecondPoint());
    }
    return points;
  }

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
   * Return the number of enriched degrees of freedom of this Element.
   * 
   * @return The number of enriched degrees of freedom.
   */
  public int getNumberOfEnrichedDOF() {
    ListIterator<ElementNode> nds = this.getIncidence().listIterator();

    int ndf = 0;
    while (nds.hasNext()) {
      Node node = nds.next();
      ndf += node.getNumberOfDegreesOfFreedom();
    }
    // return ndf - this.getNumberOfDegreesOfFreedom();
    return ndf;
  }

  /** {@inheritDoc} */
  public ArrayList<MfreeNode> findCellSupportDomain(ArrayList<MfreeNode> domainNodes) {
    List<Degeneration> incidence = this.getBoundariesIntegrationPoints();
    TreeSet<MfreeNode> sn = new TreeSet<MfreeNode>();
    ListIterator<MfreeNode> nodes = domainNodes.listIterator();

    while (nodes.hasNext()) {
      MfreeNode node = nodes.next();
      for (int i = 0; i < incidence.size(); i++) {
        if (node.isInside(incidence.get(i).getRepresentation().getCartesianCoords())) {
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
    List<Degeneration> incidence = this.getBoundariesIntegrationPoints();
    TreeSet<MfreeNode> sn = new TreeSet<MfreeNode>();
    ListIterator<MfreeNode> nodes = domainNodes.listIterator();

    while (nodes.hasNext()) {
      MfreeNode node = nodes.next();
      for (int i = 0; i < incidence.size(); i++) {
        IPoint3d mfNode = incidence.get(i).getRepresentation().getCartesianCoords();
        if (node.isInside(mfNode)) {
          Segment sAB = new Segment(node.getPoint(), mfNode);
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

    return dn;
  }

  /** {@inheritDoc} */
  @Override
  public TreeSet<MfreeNode> findCellSupportDomain(TreeSet<MfreeNode> domainNodes) {
    List<Degeneration> incidence = this.getBoundariesIntegrationPoints();
    TreeSet<MfreeNode> sn = new TreeSet<MfreeNode>();
    Iterator<MfreeNode> nodes = domainNodes.iterator();

    while (nodes.hasNext()) {
      MfreeNode node = nodes.next();
      for (int i = 0; i < incidence.size(); i++) {
        IPoint3d mfNode = (MfreeNode) incidence.get(i).getRepresentation().getCartesianCoords();
        if (node.isInside(mfNode)) {
          sn.add(node);
        }
      }
    }

    return sn;
  }

  /** {@inheritDoc} */
  @Override
  public ArrayList<MfreeNode> findPointSupportDomain(IPoint3d x, ArrayList<MfreeNode> domainNodes) {
    return findCellSupportDomain(domainNodes);
  }

  /**
   * @param x point 3d
   * @param domainNodes domain nodes
   * @param listOfSegments segments
   * @return mf nodes.
   */
  public ArrayList<MfreeNode> findPointSupportDomain(IPoint3d x, ArrayList<MfreeNode> domainNodes,
      List<Segment> listOfSegments) {
    return findCellSupportDomain(domainNodes, listOfSegments);
  }

  /** {@inheritDoc} */
  @Override
  public TreeSet<MfreeNode> findPointSupportDomain(IPoint3d x, TreeSet<MfreeNode> domainNodes) {
    return findCellSupportDomain(domainNodes);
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

  // /** {@inheritDoc} */
  // @Override
  // public int getNumberOfDegreesOfFreedom() {
  // return
  // this.getAnalysisModel().getNumberOfDOF(this.getSupportDomain().size());
  // }
  /** {@inheritDoc} */
  @Override
  public int getNumberOfDegreesOfFreedom() {
    ListIterator<MfreeNode> nds = this.getSupportDomain().listIterator();
    int ndf = 0;
    while (nds.hasNext()) {
      MfreeNode mfNode = (MfreeNode) nds.next();
      ndf += mfNode.getNumberOfDegreesOfFreedom(); // retorna o numero de graus
                                                   // de liberdade dentro do
                                                   // domínio de suporte do nó
    }
    // return
    // this.getAnalysisModel().getNumberOfDOF(this.getSupportDomain().size());
    return ndf;
  }

  /**
   * Sets DOF labels.
   */
  @Override
  public void setDOFLabels() {
    ArrayList<MfreeNode> sd = getSupportDomain();
    ArrayList<StringPointValues> nodalDOFlabels = this.getAnalysisModel().getDOFLabels(sd.size());
    Iterator<MfreeNode> nodes = sd.iterator();
    int i = 0;
    StringPointValues oldDOFs = new StringPointValues();
    StringPointValues newDOFs = new StringPointValues();

    while (nodes.hasNext()) {
      MfreeNode node = nodes.next();
      newDOFs = nodalDOFlabels.get(i);
      node.setDofLables(newDOFs);

      if ((node.getNodeValues(Node.DOF_LABELS) == null)) { // ||
                                                           // (node.getNodeValues(MfreeNode.MLS_PARAMETERS)
                                                           // == null)) {
        this.getMfreeNode(i).init(newDOFs);
      } else {
        oldDOFs = (StringPointValues) node.getNodeValues(Node.DOF_LABELS);
        if (newDOFs.getSize() > oldDOFs.getSize()) {
          this.getMfreeNode(i).init(newDOFs);
        } else {
          this.getMfreeNode(i).init(oldDOFs); // 18/04/2014
        }
      }
      i++;

      DoublePointValues strains = new DoublePointValues();
      DoublePointValues stresses = new DoublePointValues();
      int intVar = this.getAnalysisModel().getNumberOfInternalVariables();
      for (int j = 0; j < intVar; ++j) {
        strains.addPointValue(0.0);
        stresses.addPointValue(0.0);
      }
      this.getIncidence().get(0).getNode().setNodeValues(MfreeNode.MFREE_NODAL_STRAINS, strains);
      this.getIncidence().get(0).getNode().setNodeValues(MfreeNode.MFREE_NODAL_STRESSES, stresses);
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
  }

  /**
   * Returns the Node in the specified position of the support domain of this
   * cell.
   * 
   * @param a The position of the desired Node in the support domain of the
   *          cell.
   * @return The Node in the specified position of the support domain of this
   *         cell.
   */
  // @Override
  public MfreeNode getMfreeNode(int a) {
    return getSupportDomain().get(a);
  }

  /**
   * Returns the Node of the support domain of this cell with the specified
   * label.
   * 
   * @param a The label of the desired Node.
   * @return The Node with the specified label in this cell's support domain.
   */
  // @Override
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
   * Gets this cell's list of all coupling elements.
   * 
   * @return This cell's list of all coupling elements.
   */
  public ArrayList<Element> getCouplingElementsList() {
    return new ArrayList<Element>();
  }

  /**
   * Sets the list of coupling elements to this cell.
   * 
   * @param el This cell's list of all coupling elements.
   */
  public void setCouplingElementsList(ArrayList<Element> el) {

  }

  /**
   * Gets this cell's coupling element.
   * 
   * @return couplingElement This cell's coupling element.
   */
  public Element getCouplingElement() {
    return null;
  }

  /**
   * Sets this cell's coupling element.
   * 
   * @param couplingElement This cell coupling element.
   */
  public void setCouplingElement(Element couplingElement) {

  }

  /** {@inheritDoc} */
  @Override
  public void init() {
    ListIterator<Degeneration> boudariesDgs = this.getBoundariesIntegrationPoints().listIterator();
    while (boudariesDgs.hasNext()) {
      Degeneration dgn = boudariesDgs.next();
      dgn.init();
    }
    this.setProblemDriver();
    this.setDOFLabels();
    this.initDegenerations();
    this.getDegenerations().get(0).init();
    // this.setDOFLabels();
    this.setElementGlobalIndexes();
    ((MfreeNode) this.getIncidence().get(0).getNode()).setNodalIntegrationCell(this);
  }

  /**
   * This method calculates and sets the ListOfBoundaries of this class. This
   * method uses the ArrayList of IPoint3d under the key "VORONOIVERTICES" of a
   * Mesh Free Node. The Boundaries are of Segment type and are in
   * counterclockwise way.
   */
  @SuppressWarnings("unchecked")
  private void initBoundaries() {
    MfreeNode node = (MfreeNode) this.getIncidence().get(0).getNode();
    ArrayList<IPoint3d> points = (ArrayList<IPoint3d>) node.getNodeValues().get(MfreeNode.VORONOIVERTICES);
    IPoint3d p1 = new IPoint3d();
    IPoint3d p2 = new IPoint3d();
    for (int i = 0; i < points.size(); ++i) {
      p1 = points.get(i);
      if (i + 1 == points.size()) {
        p2 = points.get(0);
      } else {
        p2 = points.get(i + 1);
      }
      Segment border = new Segment(p1, p2);
      this.listOfBoundaries.add(border);
    }
  }

  /** {@inheritDoc} */
  @Override
  public void initDegenerations() {
    MfreeShape mfShape = this.getMfreeShape();
    // HpCloudEnrichedShape enrichedShape = (HpCloudEnrichedShape)
    // this.getMfreeShape();
    // String labelProblemDriver = this.getProblemDriver().getLabel();
    // //acrescentado 29/01/2015 - Hudson
    Representation representation = new Representation();
    INaturalCoords nc = new INaturalCoords();
    nc.setCsi1(0.0);
    representation.setNaturalcoords(nc);
    representation.setWeight(this.getArea());
    representation.setAnalysisModel(this.getAnalysisModel());
    representation.setCm(this.getConstitutiveModel());
    (this.getDegenerations().get(0)).setRepresentation(representation);
    (this.getDegenerations().get(0)).setLabel("IP-0");

    HashMap<String, Object> meshFreeValues = new HashMap<String, Object>(4);
    IPoint3d xq = new IPoint3d(this.getIncidence().get(0).getCoords());
    ArrayList<MfreeNode> degsd = getSupportDomain();
    meshFreeValues.put(Degeneration.SUPPORT_DOMAIN, degsd);
    meshFreeValues.put(Degeneration.SHAPE_FUNCTIONS,
        mfShape.getShapeFunction(xq, degsd, null, null, this.getAnalysisModel()));

    // if (labelProblemDriver == "HpCloudParametricSCNI") { //acrescentado
    // 29/01/2015 - Hudson
    meshFreeValues.put(Degeneration.INTERNAL_VAR_OPERATOR,
        ((HpCloudParametricSCNI) this.getProblemDriver()).getInternalVariablesOperator(this)); // acrescentado
                                                                                               // 29/01/2015
                                                                                               // -
                                                                                               // Hudson
    // } else {
    // meshFreeValues.put(Degeneration.INTERNAL_VAR_OPERATOR,
    // ((MfreeParametricSCNI)
    // this.getProblemDriver()).getInternalVariablesOperator(this));
    // }
    meshFreeValues.put(Degeneration.SHOULD_PERSIST, true);
    (this.getDegenerations().get(0)).setMeshFreeValues(meshFreeValues);
  }

  /**
   * @return The area of this integration cell.
   */
  public double getArea() {
    double area = 0.0;
    double s1 = 0.0;
    double s2 = 0.0;

    ArrayList<IPoint3d> coords = new ArrayList<IPoint3d>();

    coords.add(this.listOfBoundaries.get(0).getFirstPoint());
    coords.add(this.listOfBoundaries.get(0).getSecondPoint());

    for (int i = 1; i < this.listOfBoundaries.size(); ++i) {
      coords.add(this.listOfBoundaries.get(i).getSecondPoint());
    }

    for (int i = 0; i < coords.size() - 1; ++i) {
      s1 = s1 + coords.get(i).getX() * coords.get(i + 1).getY();
      s2 = s2 + coords.get(i).getY() * coords.get(i + 1).getX();
    }

    area = 0.5 * (s1 - s2);

    return area;
  }

  /**
   * Inits the boundaries integration points of this cell.
   */
  public void initBoundariesIntegrationPoints() {
    initBoundaries();
    int dgNumber = this.getIntegrationOrder()[0];
    for (int j = 0; j < this.getListOfBoundaries().size(); ++j) {
      for (int i = 0; i < dgNumber; i++) {
        this.addBoundaryIntegrationPoint(this.getDegenerations().get(0));
      }
    }

    IPoint3d p1 = new IPoint3d();
    IPoint3d p2 = new IPoint3d();
    IntegrationPoint ip = new GaussPoint();
    int k = 1;

    for (int j = 0; j < this.getListOfBoundaries().size(); j++) {

      p1 = this.getListOfBoundaries().get(j).getFirstPoint();
      p2 = this.getListOfBoundaries().get(j).getSecondPoint();

      ArrayList<IPoint3d> points = new ArrayList<IPoint3d>();
      points.add(p1);
      points.add(p2);

      for (int i = 0; i < (this.getIntegrationOrder()[0]); i++) {
        Representation representation = new Representation();
        INaturalCoords nc = new INaturalCoords();
        nc.setCsi1(ip.getCoord(this.getIntegrationOrder()[0] - 1, i));
        representation.setNaturalcoords(nc);
        representation.setWeight(ip.getWeight(this.getIntegrationOrder()[0] - 1, i));
        representation.setAnalysisModel(this.getAnalysisModel());
        representation.setCm(this.getConstitutiveModel());

        (this.getBoundariesIntegrationPoints().get(k - 1)).setRepresentation(representation);
        (this.getBoundariesIntegrationPoints().get(k - 1)).setLabel("IP-" + k);

        HashMap<String, Object> meshFreeValues = new HashMap<String, Object>(1);
        IPoint3d xq = new IPoint3d(this.getCartesianPointCoords(points, nc.toDouble()).toDoubleArray());
        (this.getBoundariesIntegrationPoints().get(k - 1)).getRepresentation().setCartesianCoords(xq);
        meshFreeValues.put(Degeneration.SHOULD_PERSIST, true);
        (this.getBoundariesIntegrationPoints().get(k - 1)).setMeshFreeValues(meshFreeValues);
        k++;
      }
    }
  }

  /**
   * Return the IVector containing the cartesian coordinates of a specified
   * point.
   * 
   * @param points The boundary segment points.
   * @param point The natural coordinates of the specified point.
   * 
   * @return The IVector containing the cartesian coordinates of the specified
   *         point.
   */
  private IVector getCartesianPointCoords(ArrayList<IPoint3d> points, double[] point) {
    IMatrix pointsCartesianCoords = this.getCartesianNodalCoordsMatrix(points);
    IVector shapeFunctions = this.getShape().getShapeFunction(point, pointsCartesianCoords);
    IVector pointCoords = new IVector(shapeFunctions.getSize());
    pointCoords.mul(shapeFunctions, pointsCartesianCoords);
    return pointCoords;
  }

  /**
   * Returns the cartesian point coordinates matrix of a list of IPoint3d.
   * 
   * @param points The list of IPoint3d.
   * @return The cartesian point coordinates matrix.
   */
  private IMatrix getCartesianNodalCoordsMatrix(ArrayList<IPoint3d> points) {
    IMatrix cN = new IMatrix(points.size(), this.getAnalysisModel().getDominion());
    ListIterator<IPoint3d> nds = points.listIterator();
    int position = 0;
    while (nds.hasNext()) {
      IPoint3d p = nds.next();
      for (int i = 0; i < this.getAnalysisModel().getDominion(); i++) {
        cN.setElement((position), i, p.getCoords()[i]);
      }
      position++;
    }
    return (cN);
  }

  /**
   * Return the IMatrix containing the constant Internal Variables in the
   * element. This method places the Internal Variables in one column of output
   * matrix.
   * 
   * @return elementInternalVariable The constant Internal Variables in the
   *         element.
   */
  public IMatrix getNodalPointInternalVariables() {
    double[] a = null;
    IVector p = this.getPointInternalVariables(a);
    IMatrix elementInternalVariable = new IMatrix(p.getSize(), 1);
    elementInternalVariable.setColumn(0, p);
    return elementInternalVariable;
  }

  /**
   * Return the IMatrix containing the constant Dual Internal Variables in the
   * element. This method places the Dual Internal Variables in one column of
   * output matrix.
   * 
   * @return elementDualInternalVariable The constant Dual Internal Variables in
   *         the element.
   */
  public IMatrix getNodalPointDualInternalVariables() {
    double[] a = null;
    IVector p = null;
    try {
      p = this.getPointDualInternalVariables(a);
    } catch (Exception e) {
      e.printStackTrace();
    }
    IMatrix elementDualInternalVariable = new IMatrix(p.getSize(), 1);
    elementDualInternalVariable.setColumn(0, p);
    return elementDualInternalVariable;
  }

  /**
   * Return the IMatrix containing the constant Internal Variables in the
   * element. This method places the Internal Variables in one column of output
   * matrix.
   * 
   * @return The constant Internal Variables in the element
   */
  public IMatrix getExtrapolatedNodalPointInternalVariables() {
    return getNodalPointInternalVariables();
  }

  /**
   * Return the IMatrix containing the constant Dual Internal Variables in the
   * element. This method places the Dual Internal Variables in one column of
   * output matrix.
   * 
   * @return The constant Dual Internal Variables in the element.
   * @throws Exception An Exception can be thrown
   */
  public IMatrix getExtrapolatedNodalPointDualInternalVariables() throws Exception {
    return getNodalPointDualInternalVariables();
  }

  /**
   * Return the IMatrix containing the constant Damage Variables in the element.
   * This method places all constant Damage Variables in one column of output
   * matrix.
   * 
   * @return values The constant Damage Variables in the element.
   * @throws Exception An Exception can be thrown
   */
  public IMatrix getExtrapolatedNodalPointDamageVariables() throws Exception {
    return null;
  }

  /**
   * Returns the support domain MLS Parameters of this mesh free cell.
   * 
   * @return MLS Parameters array.
   */
  public double[] getStateVariables() {
    double[] elmNodeStateVariables = new double[(this.getNumberOfDegreesOfFreedom())];
    ListIterator<MfreeNode> nodes = getSupportDomain().listIterator();
    int j = 0;
    while (nodes.hasNext()) {
      int k = 0;
      MfreeNode node = nodes.next();
      // StringPointValues dofLabels = node.getDofLables();
      PointValues pv = node.getNodeValues(Node.DOF_LABELS);
      // int nDOF = dofLabels.getSize();
      int nDOF = pv.getSize();
      int ka = getGlobalAnalysisModel().getNumberOfDOF(1);

      // int nDOF = dofLabels.getSize();
      for (int i = 0; i < nDOF; i++) {
        if (nDOF == getGlobalAnalysisModel().getNumberOfDOF(1)) {
          // elmNodeStateVariables[k + j] =
          // node.getNodeValues(MfreeNode.MLS_PARAMETERS).getDoublePointValue(node.getGlobalDOFIndexes().getIntPointValue(i));
          elmNodeStateVariables[k + j] = node.getNodeValues(MfreeNode.STATE_VARIABLE)
              .getDoublePointValue(node.getGlobalDOFIndexes().getIntPointValue(i));
        } else {
          // elmNodeStateVariables[k + j] =
          // node.getNodeValues(MfreeNode.MLS_PARAMETERS).getDoublePointValue(i);
          // System.out.println("Xq in node " + node.getLabel());
          // if (node.getNodeValues(MfreeNode.STATE_VARIABLE) == null) {
          // System.out.println("Nodal state Variable null in node " +
          // node.getLabel()); }
          elmNodeStateVariables[k + j] = node.getNodeValues(MfreeNode.STATE_VARIABLE).getDoublePointValue(i);
        }
        k++;
      }
      j = (j + nDOF);
    }
    return (elmNodeStateVariables);
  }

  /**
   * Returns the MLS Parameters of the specified MfreeNode array.
   * 
   * @param sd The MfreeNode array.
   * @return MLS Parameters array.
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
          // elmNodeStateVariables[k + j] =
          // node.getNodeValues(MfreeNode.MLS_PARAMETERS).getDoublePointValue(node.getGlobalDOFIndexes().getIntPointValue(i));
          elmNodeStateVariables[k + j] = node.getNodeValues(MfreeNode.STATE_VARIABLE)
              .getDoublePointValue(node.getGlobalDOFIndexes().getIntPointValue(i));
        } else {
          // elmNodeStateVariables[k + j] =
          // node.getNodeValues(MfreeNode.MLS_PARAMETERS).getDoublePointValue(i);
          elmNodeStateVariables[k + j] = node.getNodeValues(MfreeNode.STATE_VARIABLE).getDoublePointValue(i);
        }
        k++;
      }
      j = (j + nDOF);
    }
    return (elmNodeStateVariables);
  }

  /**
   * Return the Internal Variables at the node point. This Internal Variables is
   * NOT availed using the shape functions derivatives. This is the standard
   * procedure at SCNI.
   * 
   * @param a A null array.
   * @return The IVector containing the Internal Variables at the node point.
   */
  public IVector getPointInternalVariables(double[] a) {
    /**
     * IPoint3d xq = new
     * IPoint3d(this.getIncidence().get(0).getNode().getCoords());
     * ArrayList<MfreeNode> sd = this.getSupportDomain(); IVector displ = new
     * IVector(this.getStateVariables()); AnalysisModel am = getAnalysisModel();
     * IMatrix aux = getMfreeShape().getShapeFunction(xq, sd, null); IVector phi
     * = new IVector(aux.getNumCol()); aux.getRow(0, phi); IMatrix dphi = new
     * IMatrix(aux.getNumRow() - 1, aux.getNumCol()); aux.copySubMatrix(1, 0,
     * aux.getNumRow() - 1, aux.getNumCol(), 0, 0, dphi); IMatrix matrixB =
     * am.getInternalVariablesOperator(dphi, null, phi, null); matrixB =
     * getDegenerations().get(0).internalVariableOperatorModifier(matrixB);
     * IVector intVarMls = matrixB.mul(displ);
     * 
     * return intVarMls;
     **/

    IVector displ = new IVector(this.getStateVariables());
    IMatrix matrixB;
    matrixB = (IMatrix) this.getDegenerations().get(0).getMeshFreeValues().get(Degeneration.INTERNAL_VAR_OPERATOR);
    matrixB = getDegenerations().get(0).internalVariableOperatorModifier(matrixB);
    IVector intVarMls = matrixB.mul(displ);

    return intVarMls;

  }

  /**
   * Return the Internal Variables at the node point. This Internal Variables is
   * availed using the shape functions derivatives. This procedure is just
   * additional to the SCNI, not required.
   * 
   * @return The IVector containing the Internal Variables at the node point.
   */
  public IVector getPointInternalVariablesB() {
    IPoint3d xq = new IPoint3d(this.getIncidence().get(0).getNode().getCoords());
    ArrayList<MfreeNode> sd = this.getSupportDomain();
    IVector displ = new IVector(this.getStateVariables());
    AnalysisModel am = getAnalysisModel();
    IMatrix aux = getMfreeShape().getShapeFunction(xq, sd, null);
    IVector phi = new IVector(aux.getNumCol());
    aux.getRow(0, phi);
    IMatrix dphi = new IMatrix(aux.getNumRow() - 1, aux.getNumCol());
    aux.copySubMatrix(1, 0, aux.getNumRow() - 1, aux.getNumCol(), 0, 0, dphi);
    IMatrix matrixB = am.getInternalVariablesOperator(dphi, null, phi, null);
    matrixB = getDegenerations().get(0).internalVariableOperatorModifier(matrixB);
    IVector intVarMls = matrixB.mul(displ);

    return intVarMls;
  }

  /**
   * Return the IVector containing the Dual Internal Variables at the node
   * point. This IVector is computed using shape functions derivatives. This
   * procedure is just additional to the SCNI, not required.
   * 
   * @return p The Dual Internal Variables at the node point.
   */
  public IVector getPointDualInternalVariablesB() {
    IVector p = null;
    try {
      p = this.getDegenerations().get(0).mountDualInternalVariableVector(this.getPointInternalVariablesB());
    } catch (Exception e) {
      e.printStackTrace();
    }
    return p;
  }

  /**
   * Return the constant Internal Variables in the element.
   * 
   * @param node A MfreeNode, unnecessary at this class.
   * @return The IVector containing the constant Internal Variables in the
   *         element.
   */
  public IVector getPointInternalVariables(MfreeNode node) {
    double[] a = null;
    return this.getPointInternalVariables(a);
  }

  /**
   * Return the constant Internal Variables in the element.
   * 
   * @param dg A Degeneration, unnecessary at this class.
   * @return The IVector containing the constant Internal Variables in the
   *         element.
   */
  public IVector getPointInternalVariables(Degeneration dg) {
    double[] a = null;
    return this.getPointInternalVariables(a);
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
    return null;
  }

  @Override
  public IVector extrapolatesToNodes(ArrayList<INaturalCoords> a, ArrayList<Double> d) {
    // TODO Auto-generated method stub
    return null;
  }

  /** {@inheritDoc} */
  @Override
  public double getElmCoefficient() {
    return 1.0;
  }

  /** {@inheritDoc} */
  @Override
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof Plane || am instanceof PolarPlane || am instanceof KirchhoffPlate
        || am instanceof ReissnerMindlinPlate) {
      return true;
    }
    return false;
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
    } else if (dg instanceof UnifiedMicroplaneDegeneration) {
      UnifiedMicroplaneDegeneration dgn = (UnifiedMicroplaneDegeneration) dg;
      try {
        dgn = (UnifiedMicroplaneDegeneration) ((UnifiedMicroplaneDegeneration) dg).clone();
        for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
          try {
            dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
          } catch (CloneNotSupportedException e) {
            e.printStackTrace();
          }
        }
      } catch (CloneNotSupportedException e1) {
        e1.printStackTrace();
      }
      this.getDegenerations().add(dgn);
    } else if (dg instanceof MicroplaneDegenerationOzbolt) {
      MicroplaneDegenerationOzbolt dgn = (MicroplaneDegenerationOzbolt) dg;
      try {
        dgn = (MicroplaneDegenerationOzbolt) ((MicroplaneDegenerationOzbolt) dg).clone();
        for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
          try {
            dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
          } catch (CloneNotSupportedException e) {
            e.printStackTrace();
          }
        }
      } catch (CloneNotSupportedException e1) {
        e1.printStackTrace();
      }
      this.getDegenerations().add(dgn);
    } else if (dg instanceof MicroplaneDegenerationLeukartVree || dg instanceof MicroplaneDegenerationLeukartSimo) {
      MicroplaneDegenerationLeukart dgn = (MicroplaneDegenerationLeukart) dg;
      try {
        dgn = (MicroplaneDegenerationLeukart) ((MicroplaneDegenerationLeukart) dg).clone();
        for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
          try {
            dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
          } catch (CloneNotSupportedException e) {
            e.printStackTrace();
          }
        }
      } catch (CloneNotSupportedException e1) {
        e1.printStackTrace();
      }
      this.getDegenerations().add(dgn);
    } else if (dg instanceof MicroplaneDegenerationMicrostretch) {
      MicroplaneDegenerationMicrostretch dgn = (MicroplaneDegenerationMicrostretch) dg;
      try {
        dgn = (MicroplaneDegenerationMicrostretch) ((MicroplaneDegenerationMicrostretch) dg).clone();
        for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
          try {
            dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
          } catch (CloneNotSupportedException e) {
            e.printStackTrace();
          }
        }
      } catch (CloneNotSupportedException e1) {
        e1.printStackTrace();
      }
      this.getDegenerations().add(dgn);
    } else if (dg instanceof MicroplaneDegenerationMicropolar) {
      MicroplaneDegenerationMicropolar dgn = (MicroplaneDegenerationMicropolar) dg;
      try {
        dgn = (MicroplaneDegenerationMicropolar) ((MicroplaneDegenerationMicropolar) dg).clone();
        for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
          try {
            dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
          } catch (CloneNotSupportedException e) {
            e.printStackTrace();
          }
        }
      } catch (CloneNotSupportedException e1) {
        e1.printStackTrace();
      }
      this.getDegenerations().add(dgn);
    } else if (dg instanceof Thickness) {
      Degeneration dgn;
      dgn = new Thickness();
      dgn.setOriginalLabel(dg.getOriginalLabel());
      for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
        try {
          (dgn).add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
        } catch (CloneNotSupportedException e) {
          e.printStackTrace();
        }
      }
      this.getDegenerations().add(dgn);
    } else if (dg instanceof PlaneShellThickness) {
      Degeneration dgn;
      dgn = new PlaneShellThickness();
      dgn.setOriginalLabel(dg.getOriginalLabel());
      for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
        try {
          (dgn).add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
        } catch (CloneNotSupportedException e) {
          e.printStackTrace();
        }
      }
      this.getDegenerations().add(dgn);
    }
  }
}
