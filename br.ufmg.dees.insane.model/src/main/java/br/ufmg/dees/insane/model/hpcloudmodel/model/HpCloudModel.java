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

package br.ufmg.dees.insane.model.hpcloudmodel.model;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.HexahedralCell;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.element.QuadrilateralCell;
import br.ufmg.dees.insane.model.femmodel.element.TriangularCell;
import br.ufmg.dees.insane.model.femmodel.generalvalue.ElementValue;
import br.ufmg.dees.insane.model.femmodel.generalvalue.FEMValues;
import br.ufmg.dees.insane.model.femmodel.load.ElementLineLoad;
import br.ufmg.dees.insane.model.femmodel.load.FEMLoading;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.hpcloudmodel.cell.HpCloudNodalIntegrationCell;
import br.ufmg.dees.insane.model.hpcloudmodel.hpquadrilateralcell.HpBarCell;
import br.ufmg.dees.insane.model.hpcloudmodel.hpquadrilateralcell.HpQuadrilateralCell;
import br.ufmg.dees.insane.model.hpcloudmodel.shape.HpCloudEnrichedShape;
import br.ufmg.dees.insane.model.mfreemodel.MfreeModel;
import br.ufmg.dees.insane.model.mfreemodel.influencedomain.InfluenceDomain;
import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
import br.ufmg.dees.insane.model.mfreemodel.shape.MfreeShape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.values.PointValue;
import br.ufmg.dees.insane.util.xfem.Segment;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

/**
 * Class representing a H-p Cloud model.
 * 
 * @author Hudson C. Reis Pereira, Fel�cio B. Barros, Roque Pitangueira
 * @since May 2014
 */
public class HpCloudModel extends MfreeModel {

  private static final long serialVersionUID = 1L;

  private double penaltyParameter;

  private final ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();

  /** The Mesh Free Boundary Elements. */
  private HashMap<String, ArrayList<Element>> mfBoundaryElements = new HashMap<String, ArrayList<Element>>(2);

  /** The Mesh Free Boundary Nodes. */
  private HashMap<String, ArrayList<MfreeNode>> mfBoundaryNodes = new HashMap<String, ArrayList<MfreeNode>>(2);
  /** This MfreeModel's Nodes list. */

  private ArrayList<MfreeNode> mfNodes = new ArrayList<MfreeNode>();
  /** A list of protected inner boundaries. */
  private List<Segment> listOfSegments = new ArrayList<Segment>();

  /** This MfreeModel's Elements list. */
  // private TreeSet<Element> mfElements = new TreeSet<Element>();
  private ArrayList<Element> mfElements = new ArrayList<Element>();

  /** A HpCloudMfreeCell's elements list. */
  // private TreeSet<Element> mfElements = new TreeSet<Element>();
  private ArrayList<Element> generalCell = new ArrayList<Element>();
  /** This MfreeModel's InfluenceDomain list. */

  // private TreeSet<InfluenceDomain> influenceDomains = new
  // TreeSet<InfluenceDomain>();
  private ArrayList<InfluenceDomain> influenceDomains = new ArrayList<InfluenceDomain>();

  /** This MfreeModel's shape. */
  private MfreeShape mfShape;

  /** This Hp-cloud's enriched shape function. */
  private HpCloudEnrichedShape hpCloudEnrichedShape;

  private ParametricElement parametricElement;

  /** This MfreeModel's crack treatment. */
  private int mfCrack;

  /** This MfreeModel's restraints list. */
  private final ArrayList<FEMValues> restraints = new ArrayList<FEMValues>();

  /**
   * The key for essential boundaries conditions, like prescribed displacements.
   */
  public static final String ESSENTIAL_BOUNDARIES = "ESSENTIAL_BOUNDARIES";

  /**
   * The key for natural boundaries conditions, like prescribed forces.
   */
  public static final String NATURAL_BOUNDARIES = "NATURAL_BOUNDARIES";
  /**
   * The tag that defines which elements list will be shown by the INSANE post
   * processor. False: it shows triangular elements. True: it shows the Voronoi
   * cells.
   */
  private boolean voronoiPostProcessor = false;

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
   * @param listOfSegments segments.
   */
  public void setListOfSegments(List<Segment> listOfSegments) {
    this.listOfSegments = listOfSegments;
  }

  /**
   * @param key The type of Boundary Condition.
   * @return A list of Boundary Nodes with the specified key.
   */
  public ArrayList<MfreeNode> getMfreeBoundaryNodesList(String key) {
    return mfBoundaryNodes.get(key);
  }

  /**
   * Sets the list of Mfree Boundary Nodes with the specified key.
   * 
   * @param key The type of Boundary Condition.
   * @param mfBoundaryNode The Boundary Node to be added.
   */
  public void setMfreeBoundaryNodesList(String key, MfreeNode mfBoundaryNode) {
    ArrayList<MfreeNode> boundaryNodes = this.mfBoundaryNodes.get(key);
    boundaryNodes.add(mfBoundaryNode);
  }

  /**
   * @param key The type of Boundary Condition.
   * @return A list of Boundary Elements with the specified key.
   */
  public ArrayList<Element> getMfreeBoundaryElementsList(String key) {
    return mfBoundaryElements.get(key);
  }

  /**
   * Sets the list of Mfree Boundary Elements with the specified key.
   * 
   * @param key The type of Boundary Condition.
   * @param mfBoundaryElement The Boundary Element to be added.
   */
  public void setMfreeBoundaryElementsList(String key, Element mfBoundaryElement) {
    ArrayList<Element> boundaryElements = this.mfBoundaryElements.get(key);
    boundaryElements.add(mfBoundaryElement);
  }

  public ArrayList<MfreeNode> getMfreeNodesList() {
    return this.mfNodes;
  }

  // /** This FemModel's current restraintCombination. */
  // private String currentRestraintCombination;

  // /** This FemModel's restraintCombination list. */
  // private final ArrayList<ValueCombination> restraintCombinations = new
  // ArrayList<ValueCombination>();

  // /** This FemModel's restraints list. */
  // private final ArrayList<FEMValues> restraints = new ArrayList<FEMValues>();

  /**
   * @return Enrichment's list.
   */
  public ArrayList<EnrichmentType> getEnrichList() {
    return enrich;
  }

  /**
   * @param enrich A kind of enrichment
   */
  public void add(EnrichmentType enrich) {
    this.enrich.add(enrich);
  }

  /** {@inheritDoc} */
  public EnrichmentType getEnrichmentType(String label) {
    ListIterator<EnrichmentType> enrich = this.enrich.listIterator();
    while (enrich.hasNext()) {
      EnrichmentType enrichType = (EnrichmentType) enrich.next();
      if (enrichType.getLabel().equals(label)) {
        return (enrichType);
      }
    }
    return null;
  }

  /** {@inheritDoc} */
  public void init() {
    this.initKeys();

    if ((getConstraintImpositionMethod().equals(""))) {
      mfBoundaryNodes.put(NATURAL_BOUNDARIES, new ArrayList<MfreeNode>());
      mfBoundaryNodes.put(ESSENTIAL_BOUNDARIES, new ArrayList<MfreeNode>());
      mfBoundaryElements.put(NATURAL_BOUNDARIES, new ArrayList<Element>());
      mfBoundaryElements.put(ESSENTIAL_BOUNDARIES, new ArrayList<Element>());
    }
    Iterator<MfreeNode> k = getMfreeNodesList().iterator();
    while (k.hasNext()) {
      Node node = k.next();
      // node.clearDOFLables();
      // ((MfreeNode) node).init(node.getDofLables());
      // ((MfreeNode) node).setSupportDomain(((MfreeNode)
      // node).findNodeSupportDomain(mfNodes));
      ((MfreeNode) node).setSupportDomain(((MfreeNode) node).findNodeSupportDomain(mfNodes, this.listOfSegments));
      // begin debug
      // ArrayList<MfreeNode> nsd = ((MfreeNode) node).getSupportDomain();
      // System.out.print("Support domain for node " + node.getLabel() + ": [");
      // for (int is = 0; is < nsd.size(); is++) {
      // System.out.print(nsd.get(is).getLabel() + " ");
      // }
      // System.out.println("]");
      // end debug
      // node.setSupportDomain(node.findNodeSupportDomain(mfNodes));
    }

    Iterator<MfreeNode> kr = getMfreeBoundaryNodesList(NATURAL_BOUNDARIES).iterator();
    while (kr.hasNext()) {
      MfreeNode boundaryNode = (kr.next());
      boundaryNode.setSupportDomain(boundaryNode.findNodeSupportDomain(mfNodes, this.listOfSegments));
    }

    kr = getMfreeBoundaryNodesList(ESSENTIAL_BOUNDARIES).iterator();
    while (kr.hasNext()) {
      MfreeNode boundaryNode = (kr.next());
      boundaryNode.setSupportDomain(boundaryNode.findNodeSupportDomain(mfNodes, this.listOfSegments));
    }

    ListIterator<Element> j = getElementsList().listIterator();
    // while (j.hasNext()) {
    // Element elem = j.next();
    // elem.setGlobalAnalysisModel(getGlobalAnalysisModel());
    // // elem.setSupportDomain(elem.findCellSupportDomain(mfNodes));
    // // elem.setSupportDomain(elem.findCellSupportDomain(mfNodes,
    // this.listOfSegments));
    // elem.init();
    // // Find elements attached to each mesh free node
    // for (int ie = 0; ie < elem.getIncidence().size(); ie++) {
    // this.getMfreeNode(elem.getIncidence().get(ie).getLabel()).addElement(elem);
    // }
    // }

    // List of integration cells
    // TODO set the support domain for each degeneration
    ListIterator<Element> jm = getMfreeElementsList().listIterator();
    // ListIterator<Element> jmGeneral = getGeneralCellList().listIterator();
    int count = 0;
    while (jm.hasNext()) {
      // Element cell = jm.next();
      Element general = jm.next();
      Element cell;
      String labelGeneralCell = general.getLabel();
      if (labelGeneralCell.equals("HpCloudNodalIntegrationCell")) {
        cell = general;
      } else {
        cell = general.getParametricElm();
      }

      cell.setMfreeShape(this.getMfreeShape());
      cell.setGlobalAnalysisModel(getGlobalAnalysisModel());
      // cell.setSupportDomain(cell.findCellSupportDomain(mfNodes));
      if (getGlobalAnalysisModel().getDominion() == 2) {
        if (cell instanceof HpQuadrilateralCell) {
          ((HpQuadrilateralCell) cell).setListOfSegments(listOfSegments);
        } else if (cell instanceof QuadrilateralCell) {
          ((QuadrilateralCell) cell).setListOfSegments(listOfSegments);
        } else if (cell instanceof TriangularCell) {
          ((TriangularCell) cell).setListOfSegments(listOfSegments);
        } else if (cell instanceof HpCloudNodalIntegrationCell) {
          ((HpCloudNodalIntegrationCell) cell).setListOfSegments(listOfSegments);
        }
      } else {
        ((HexahedralCell) cell).setListOfSegments(listOfSegments);
      }
      if (cell instanceof HpCloudNodalIntegrationCell) {
        ((HpCloudNodalIntegrationCell) cell).initBoundariesIntegrationPoints();
      }
      cell.setSupportDomain(cell.findCellSupportDomain(mfNodes, this.listOfSegments));

      // cell.init();

      // // Find elements attached to each mesh free node
      // for (int ie = 0; ie < elem.getIncidence().size(); ie++) {
      // this.getMfreeNode(elem.getIncidence().get(ie).getLabel()).addElement(elem);
      // }

      // Sets the list of coupling elements to this cell
      if (getGlobalAnalysisModel().getDominion() == 2) {
        if (cell instanceof HpQuadrilateralCell) {
          ((HpQuadrilateralCell) cell).setCouplingElementsList(getElementsList());
        } else if (cell instanceof QuadrilateralCell) {
          ((QuadrilateralCell) cell).setCouplingElementsList(getElementsList());
        } else if (cell instanceof TriangularCell) {
          ((TriangularCell) cell).setCouplingElementsList(getElementsList());
        }
      } else {
        ((HexahedralCell) cell).setCouplingElementsList(getElementsList());
      }
      // Instead, finds which coupling element is associated to this cell
      j = getElementsList().listIterator();
      boolean foundElement;

      if (count <= getElementsList().size() && getElementsList().size() > 0) {
        do {
          Element couplingElement = j.next();
          ArrayList<ElementNode> incidence = couplingElement.getIncidence();
          foundElement = true;
          int cellNumNodes = cell.getIncidence().size();
          int index = incidence.size() / cellNumNodes;
          for (int ie = 0; ie < cellNumNodes; ie++) {
            foundElement = foundElement && (incidence.get(index * ie).getNode().getLabel()
                .equalsIgnoreCase(cell.getIncidence().get(ie).getNode().getLabel()));
          }
          if (foundElement) {
            if (getGlobalAnalysisModel().getDominion() == 2) {
              if (cell instanceof QuadrilateralCell) {
                ((QuadrilateralCell) cell).setCouplingElement(couplingElement);
              } else if (cell instanceof TriangularCell) {
                ((TriangularCell) cell).setCouplingElement(couplingElement);
              }
            } else {
              ((HexahedralCell) cell).setCouplingElement(couplingElement);
            }
            count++;
            // System.out.println("Coupling element " + ((QuadrilateralCell)
            // cell).getCouplingElement().getLabel() + " belongs to cell " +
            // cell.getLabel());
          } // endif
        } while (j.hasNext() && !foundElement);
      }
      // cell.init();
      general.init();

      // System.out.println();

      // Evaluates the cell's nodes shape functions
      HpCloudEnrichedShape enrichedShape = (HpCloudEnrichedShape) cell.getMfreeShape();
      MfreeShape mfShape = this.getMfreeShape();
      // HpCloudEnrichedShape enrichedShape = (HpCloudEnrichedShape)
      // this.getMfreeShape();
      // Find elements attached to each mesh free node

      int cou = cell.getIncidence().size();
      for (int ie = 0; ie < cou; ie++) {
        MfreeNode node = this.getMfreeNode(cell.getIncidence().get(ie).getLabel());
        if (node.getShapeFunctions() == null) {
          System.out.print("N" + node.getLabel() + "(" + node.getSupportDomain().size() + ") ");
          // node.setShapeFunctions(mfShape.getShapeFunction(node.getPoint(),
          // node.getSupportDomain(), node.getConnectedElement()));
          // Avalia as fun��es de forma com o dom�nio de influ�ncia centrado nos
          // n�s e n�o nos pontos de gauss
          // como feito anteriormente na obten��o das fun��es de forma.
          // node.setShapeFunctions(enrichedShape.getShapeFunction(node.getPoint(),
          // node.getSupportDomain(), node.getConnectedElement(),
          // parametricElement, cell.getAnalysisModel()));
          // a passagem da vari�vel cell abaixo inviabiliza o acomplamento com o
          // MEF
          node.setShapeFunctions(enrichedShape.getShapeFunction(node.getPoint(), node.getSupportDomain(), cell,
              parametricElement, cell.getAnalysisModel()));
          // node.setShapeFunctions(mfShape.getShapeFunction(node.getPoint(),
          // node.getSupportDomain(), ((QuadrilateralCell)
          // cell).getCouplingElement()));
        }
      }
    } // end while jm

    ListIterator<Element> jmr = this.getMfreeBoundaryElementsList(ESSENTIAL_BOUNDARIES).listIterator();
    while (jmr.hasNext()) {
      Element boundaryCell = jmr.next();
      boundaryCell.setMfreeShape(this.getMfreeShape());
      boundaryCell.setGlobalAnalysisModel(getGlobalAnalysisModel());
      boundaryCell.setListOfSegments(listOfSegments);
      ((HpBarCell) boundaryCell).preInitDegenerations(); // 01/03/0215
      boundaryCell.setSupportDomain(boundaryCell.findCellSupportDomain(mfNodes, this.listOfSegments));
      boundaryCell.init();
    }
    jmr = this.getMfreeBoundaryElementsList(NATURAL_BOUNDARIES).listIterator();
    while (jmr.hasNext()) {
      Element boundaryCell = jmr.next();
      boundaryCell.setMfreeShape(this.getMfreeShape());
      boundaryCell.setGlobalAnalysisModel(getGlobalAnalysisModel());
      boundaryCell.setListOfSegments(listOfSegments);
      ((HpBarCell) boundaryCell).preInitDegenerations(); // 01/03/0215
      boundaryCell.setSupportDomain(boundaryCell.findCellSupportDomain(mfNodes, this.listOfSegments));
      boundaryCell.init();
    }

    // begin debug
    // int nx = 20;
    // double lx = 5.0;
    // double dx = lx / nx;
    // IPoint3d p = new IPoint3d(0.0, 0.5, 0.0);
    // MfreeShape mfShape = this.getMfreeShape();
    // QuadrilateralCell elem = new QuadrilateralCell();
    //// MfreeNode node = this.getMfreeNode("11");
    //// System.out.println("Connected element for node 11: " +
    // node.getConnectedElement().getLabel());
    // for (int ix = 0; ix <= nx; ix++) {
    // double x = dx * ix;
    // p.setX(x);
    //// IMatrix aux = mfShape.getShapeFunction(p, this.getMfreeNodesList(),
    // node.getConnectedElement());
    // IMatrix aux = mfShape.getShapeFunction(p, this.getMfreeNodesList(),
    // elem.getElementContainingPoint(p, getElementsList()));
    // IVector phi = new IVector(aux.getNumCol());
    // aux.getRow(1, phi);
    // System.out.format("[ %6.2f, %6.2f] ", x, p.getY());
    // for (int ip = 0; ip < phi.getSize(); ip++) {
    // System.out.format("%10e ", phi.getElement(ip));
    // }
    // System.out.println();
    // }
    // end debug

  } // end init()

  /** {@inheritDoc} */
  public void setMfreeNodesList(ArrayList<MfreeNode> n) {
    this.mfNodes = n;
  }

  /** {@inheritDoc} */
  public MfreeNode getMfreeNode(String a) {
    MfreeNode node;
    ListIterator<MfreeNode> nds = mfNodes.listIterator();
    while (nds.hasNext()) {
      node = nds.next();
      if (node.getLabel().equals(a)) {
        return (node);
      }
    }
    return (null);
  }

  /** {@inheritDoc} */
  public void add(MfreeNode node) {
    this.mfNodes.add(node);
  }

  /** {@inheritDoc} */
  public void remove(MfreeNode a) {
    // Iterator<MfreeNode> nodeIterator = mfNodes.iterator();
    ListIterator<MfreeNode> nodeIterator = mfNodes.listIterator();
    while (nodeIterator.hasNext()) {
      MfreeNode node = nodeIterator.next();
      if (node.getLabel().equalsIgnoreCase(a.getLabel())) {
        mfNodes.remove(a);
      }
    }
  }

  /** {@inheritDoc} */
  public int getNumberOfMfreeElements() {
    return (mfElements.size());
  }

  /**
   * Return the number of generalCells
   * 
   * @return number of generalCells
   */

  public int getNumberOfGeneralCell() {
    return (generalCell.size());
  }

  /**
   * Returns this Mesh Free Model's mfreeElements list.
   * 
   * @return This Mesh Free Model's mfreeElements list.
   */
  public ArrayList<Element> getMfreeElementsList() {
    return (mfElements);
  }

  /**
   * Returns this generalCell list.
   * 
   * @return Returns this generalCell list.
   */
  public ArrayList<Element> getGeneralCellList() {
    return (generalCell);
  }

  /**
   * Sets this Mesh Free Model's mfreeElements list.
   * 
   * @param el The Mesh Free Element's list.
   */
  public void setMfreeElementsList(ArrayList<Element> el) {
    this.mfElements = el;
  }

  /**
   * Sets this generalCell list.
   * 
   * @param ge The GeneralCell list.
   */
  public void setGeneralCellList(ArrayList<Element> ge) {
    this.generalCell = ge;
  }

  /**
   * Returns the Mesh Free Element with the specified label.
   * 
   * @param a The label of the desired MfreeElement.
   * @return The MfreeElement with the specified label.
   */
  public Element getMfreeElement(String a) {
    Element elm;
    ListIterator<Element> elms = mfElements.listIterator();
    while (elms.hasNext()) {
      elm = elms.next();
      if (elm.getLabel().equals(a)) {
        return (elm);
      }
    }
    return (null);
  }

  /**
   * Adds the specified MfreeElement to the MfreeElement list.
   * 
   * @param a The MfreeElement to be added to the MfreeElement list.
   */
  public void addMfreeElement(Element a) {
    mfElements.add(a);
  }

  /**
   * Adds the specified generalCell to the generalCell list.
   * 
   * @param a The generalCell to be added to the generalCell list.
   */
  public void addGeneralCell(Element a) {
    generalCell.add(a);
  }

  /**
   * Creates an MfreeElement with the ElementValue parameter and adds this new
   * MfreeElement to the MfreeBoundaryElements list with the adequate Boundary
   * Condition type.
   * 
   * @param a The MfreeElement to be added to the MfreeBoundary list.
   * @param label The title for this new MfreeElement.
   * @param type The type of boundary condition. True if essential condition,
   *          false if not.
   * @return The Boundary Element just created.
   */
  // public Element addMfreeBoundaryElement(ElementValue a, String label,
  // boolean type) {
  // Element elm;
  // String boundaryConditionType = "";
  // String boundaryElemetType =
  // a.getBoundaryElementType(HpCloudModel.class.getSimpleName());
  // String boundaryElementAnalysisModelLabel =
  // a.getBoundaryElementAnalysisModelLabel(HpCloudModel.class.getSimpleName(),
  // this.getGlobalAnalysisModel().getDominion());
  //
  // int[] io = new int[3];
  // for (int i = 0; i < a.getShape().getNumberOfNaturalCoords(); ++i) {
  // //io[i] = 5;
  // io[i] = a.getShape().getIntegrationOrder();
  // }
  //
  // elm = Element.createInstance(boundaryElemetType);
  // elm.setShape(a.getShape());
  // AnalysisModel boundaryElementAnalysisModel =
  // AnalysisModel.createInstance(boundaryElementAnalysisModelLabel);
  // elm.setGlobalAnalysisModel(this.getGlobalAnalysisModel());
  // elm.setAnalysisModel(boundaryElementAnalysisModel);
  // elm.setMyProblemDriver(this.getProblemDriver());
  // elm.setLabel(label);
  // ConstitutiveModel cm = this.getConstitutiveModelsList().get(0);
  // elm.setConstitutiveModel(cm);
  // elm.addDegeneration(this.getDegenerationsList().get(0));
  //
  // ArrayList<PointValue> pvList = a.getPointValuesList();
  // ArrayList<ElementNode> nodeList = new ArrayList<ElementNode>();
  // Node node;
  //
  // for (int i = 0; i < pvList.size(); ++i) {
  // node = new Node(pvList.get(i).getCoord());
  // String lab = label + " " + i;
  // node.setLabel(lab);
  //
  // if (type) {
  // node.setNodeValues(Node.PRE_STATE_VARIABLE, pvList.get(i).getValues());
  // node.setNodeValues(Node.RESTRAINTS, pvList.get(i).getNatures());
  // boundaryConditionType = ESSENTIAL_BOUNDARIES;
  // } else {
  // node.setNodeValues(Node.PRE_DUAL_VARIABLE, pvList.get(i).getValues());
  // boundaryConditionType = NATURAL_BOUNDARIES;
  // }
  //
  // ElementNode elNode = new ElementNode(node);
  // MfreeNode mfNode = new MfreeNode(node);
  // elNode.setMfreeNode(mfNode);
  // nodeList.add(elNode);
  //
  // if (mfBoundaryNodes.containsKey(boundaryConditionType)) {
  // this.getMfreeBoundaryNodesList(boundaryConditionType).add(mfNode);
  // } else {
  // mfBoundaryNodes.put(boundaryConditionType, new ArrayList<MfreeNode>());
  // mfBoundaryNodes.get(boundaryConditionType).add(mfNode);
  // }
  // }
  //
  // elm.setIncidence(nodeList);
  // ((ParametricElement) elm).setIntegrationOrder(io);
  //
  // if (mfBoundaryElements.containsKey(boundaryConditionType)) {
  // this.getMfreeBoundaryElementsList(boundaryConditionType).add(elm);
  // } else {
  // mfBoundaryElements.put(boundaryConditionType, new ArrayList<Element>());
  // mfBoundaryElements.get(boundaryConditionType).add(elm);
  // }
  //
  // return elm;
  // }

  /**
   * Search inside the vector of Mfree Boundary Elements by an element with the
   * specified label.
   * 
   * @param key The type of Boundary Condition.
   * @param label The title of the wanted Boundary Element.
   * @return The Boundary Mfree Element with the label.
   */
  public Element getMfreeBoundaryElement(String key, String label) {
    ListIterator<Element> mfBoundaryElemIter = mfBoundaryElements.get(key).listIterator();
    while (mfBoundaryElemIter.hasNext()) {
      Element mfBoundaryActualElem = mfBoundaryElemIter.next();
      if (mfBoundaryActualElem.getLabel().equalsIgnoreCase(label)) {
        return mfBoundaryActualElem;
      }
    }
    return null;
  }

  /**
   * Removes the specified MfreeElement.
   * 
   * @param a The MfreeElement to be removed.
   */
  public void removeMfreeElement(Element a) {
    Element elm;
    ListIterator<Element> elms = mfElements.listIterator();
    while (elms.hasNext()) {
      elm = elms.next();
      if (elm.getLabel().equals(a.getLabel())) {
        mfElements.remove(elm);
      }
    }
  }

  /**
   * Returns the MfreeModel's Influence Domains list.
   * 
   * @return The Influence Domains list.
   */
  // public TreeSet<InfluenceDomain> getInfluenceDomainList() {
  // return this.influenceDomains;
  // }
  public ArrayList<InfluenceDomain> getInfluenceDomainList() {
    return this.influenceDomains;
  }

  /**
   * Sets the MfreeModel's Influence Domains list.
   * 
   * @param id The cells list.
   */
  // public void setInfluenceDomainList(TreeSet<InfluenceDomain> id) {
  // this.influenceDomains = id;
  // }
  public void setInfluenceDomainList(ArrayList<InfluenceDomain> id) {
    this.influenceDomains = id;
  }

  /**
   * Returns an Influence Domain by its label on the list of Influence Domains.
   * 
   * @param label The label of this influence domain.
   * @return The Influence Domain.
   */
  // TODO Try to implement a binary search algorithm
  public InfluenceDomain getInfluenceDomain(String label) {
    // Iterator<InfluenceDomain> idIterator = influenceDomains.iterator();
    ListIterator<InfluenceDomain> idIterator = influenceDomains.listIterator();
    while (idIterator.hasNext()) {
      InfluenceDomain id = idIterator.next();
      if (id.getLabel().equalsIgnoreCase(label)) {
        return id;
      }
    }
    return null;
  }

  /**
   * Adds an influence domain to its corresponding list.
   * 
   * @param id The influence domain to add.
   */
  public void add(InfluenceDomain id) {
    this.influenceDomains.add(id);
  }

  /**
   * Removes an Influence Domain by its label from the list of Influence
   * Domains.
   * 
   * @param a The influence domain to be removed.
   */
  public void remove(InfluenceDomain a) {
    // Iterator<InfluenceDomain> idIterator = influenceDomains.iterator();
    ListIterator<InfluenceDomain> idIterator = influenceDomains.listIterator();
    while (idIterator.hasNext()) {
      InfluenceDomain id = idIterator.next();
      if (id.getLabel().equalsIgnoreCase(a.getLabel())) {
        influenceDomains.remove(a);
      }
    }
  }

  // /** {@inheritDoc} */
  // @Override
  // public void add(Node a) {
  // mfNodes.add((MfreeNode) a);
  // }
  //
  // /** {@inheritDoc} */
  // @Override
  // public void remove(Node a) {
  // Node node;
  // Iterator<MfreeNode> nds = mfNodes.iterator();
  // while (nds.hasNext()) {
  // node = nds.next();
  // if (node.getLabel().equals(a.getLabel())) {
  // mfNodes.remove(node);
  // }
  // }
  // }

  /**
   * Returns the mesh free model's shape.
   * 
   * @return The shape
   */
  public MfreeShape getMfreeShape() {
    return this.mfShape;
  }

  /**
   * Sets the mesh free model's shape.
   * 
   * @param shp The shape to set.
   */
  public void setMfreeShape(MfreeShape shp) {
    this.mfShape = shp;
  }

  // /**
  // * Returns the mesh free model's weight.
  // * @return The weight
  // */
  // public MfreeWeight getWeight() {
  // return this.weight;
  // }
  //
  // /**
  // * Sets the mesh free model's weight.
  // * @param w The weight to set.
  // */
  // public void setWeight(MfreeWeight w) {
  // this.weight = w;
  // }
  // /**
  // * Inits the static variables of the node, according the Model Problem
  // Driver.
  // */

  /** {@inheritDoc} */
  @Override
  public void initKeys() {
    MfreeNode.setNodeLabels(MfreeNode.STATE_VARIABLE, this.getProblemDriver().getStateVariableLabel());
    MfreeNode.setNodeLabels(MfreeNode.DERIVED_STATE_VARIABLE, this.getProblemDriver().getDerivedStateVariableLabel());
    MfreeNode.setNodeLabels(MfreeNode.SECOND_DERIVED_STATE_VARIABLE,
        this.getProblemDriver().getSecondDerivedStateVariableLabel());
    MfreeNode.setNodeLabels(MfreeNode.DUAL_VARIABLE, this.getProblemDriver().getDualVariableLabel());
    MfreeNode.setNodeLabels(MfreeNode.PRE_STATE_VARIABLE,
        "Prescribed " + this.getProblemDriver().getStateVariableLabel());
    MfreeNode.setNodeLabels(MfreeNode.PRE_DERIVED_STATE_VARIABLE,
        "Prescribed " + this.getProblemDriver().getDerivedStateVariableLabel());
    MfreeNode.setNodeLabels(MfreeNode.PRE_DUAL_VARIABLE,
        "Prescribed " + this.getProblemDriver().getDualVariableLabel());
    MfreeNode.setNodeLabels(MfreeNode.UNKNOWN_DUAL_VARIABLE,
        "Unknown " + this.getProblemDriver().getDualVariableLabel());
    MfreeNode.setNodeLabels(MfreeNode.COEFFICIENTS_A, this.getProblemDriver().getCoefficientALabel());
    MfreeNode.setNodeLabels(MfreeNode.COEFFICIENTS_B, this.getProblemDriver().getCoefficientBLabel());
    MfreeNode.setNodeLabels(MfreeNode.COEFFICIENTS_C, this.getProblemDriver().getCoefficientCLabel());
    MfreeNode.setNodeLabels(MfreeNode.ACTIVE, "ACTIVE");
    MfreeNode.setNodeLabels(MfreeNode.MLS_PARAMETERS, this.getProblemDriver().getStateVariableLabel() + " Parameters");
    MfreeNode.setNodeLabels(MfreeNode.VORONOIVERTICES, "VORONOI_VERTICES");
    MfreeNode.setNodeLabels(MfreeNode.MFREE_NODAL_STRAINS, "MFREE_NODAL_STRAINS");
    MfreeNode.setNodeLabels(MfreeNode.MFREE_NODAL_STRESSES, "MFREE_NODAL_STRESSES");
  }

  /**
   * Gets the enriched shape functions.
   * 
   * @return hp cloud enriched shape functions
   */
  public HpCloudEnrichedShape getHpCloudEnrichedShape() {
    return hpCloudEnrichedShape;
  }

  /**
   * Gets the enriched shape functions.
   * 
   * @param hpCloudEnrichedShape hp cloud enriched shape functions
   */
  public void setHpCloudEnrichedShape(HpCloudEnrichedShape hpCloudEnrichedShape) {
    this.hpCloudEnrichedShape = hpCloudEnrichedShape;
  }

  /** {@inheritDoc} */
  @Override
  public void update() throws Exception {
    this.setChanged();
    this.hasChanged();
    this.notifyObservers(this);
    // ListIterator<Element> elements = this.getElementsList().listIterator();
    // while (elements.hasNext()) {
    // Element elm = elements.next();
    // elm.update();
    // }

    ListIterator<Element> cells = this.getMfreeElementsList().listIterator();
    while (cells.hasNext()) {
      Element cell = cells.next();
      cell.update();
    }

  }

  /**
   * Adds the specified ValueCase to the Values list.
   * 
   * @param a The Values to be added to the Values list.
   */
  public void add(FEMValues a) {
    if (restraints.isEmpty()) {
      restraints.add(a);
      return;
    } else {
      FEMValues lc;
      ListIterator<FEMValues> lcs = restraints.listIterator();
      while (lcs.hasNext()) {
        lc = lcs.next();
        if (!lc.getLabel().equals(a.getLabel())) {
          restraints.add(a);
          return;
        }
      }
    }
  }

  /**
   * @return mfCrack
   */
  public int getMfCrack() {
    return this.mfCrack;
  }

  /**
   * @param crack crack
   */
  public void setMfCrack(int crack) {
    this.mfCrack = crack;
  }

  /**
   * Creates an MfreeElement with the ElementValue parameter and adds this new
   * MfreeElement to the MfreeBoundaryElements list with the adequate Boundary
   * Condition type and integration order. If the integration order is not
   * specified, the integration order of the element shape is used (not always
   * good).
   * 
   * @param a The MfreeElement to be added to the MfreeBoundary list.
   * @param label The title for this new MfreeElement.
   * @param type The type of boundary condition. True if essential
   * @param intOrder The order of integration of this boundary element
   *          condition, false if not.
   * @return The Boundary Element just created.
   */
  public Element addMfreeBoundaryElement(ElementValue a, String label, boolean type, int intOrder) {
    Element elm;
    String boundaryConditionType = "";
    // if (model instanceof HpCloudModel){
    String boundaryElemetType = a.getBoundaryElementType(HpCloudModel.class.getSimpleName());
    String boundaryElementAnalysisModelLabel = a.getBoundaryElementAnalysisModelLabel(
        HpCloudModel.class.getSimpleName(), this.getGlobalAnalysisModel().getDominion());
    // } else if()
    int[] io = new int[3];
    for (int i = 0; i < a.getShape().getNumberOfNaturalCoords(); ++i) {
      if (intOrder == 0) {
        io[i] = a.getShape().getIntegrationOrder();
      } else {
        io[i] = intOrder;
      }
    }

    elm = Element.createInstance(boundaryElemetType);
    elm.setShape(a.getShape());
    AnalysisModel boundaryElementAnalysisModel = AnalysisModel.createInstance(boundaryElementAnalysisModelLabel);
    elm.setGlobalAnalysisModel(this.getGlobalAnalysisModel());
    elm.setAnalysisModel(boundaryElementAnalysisModel);
    elm.setMyProblemDriver(this.getProblemDriver());
    elm.setLabel(label);
    ConstitutiveModel cm = this.getConstitutiveModelsList().get(0);
    elm.setConstitutiveModel(cm);
    elm.addDegeneration(this.getDegenerationsList().get(0));

    ArrayList<PointValue> pvList = a.getPointValuesList();
    ArrayList<ElementNode> nodeList = new ArrayList<ElementNode>();
    Node node;

    for (int i = 0; i < pvList.size(); ++i) {
      node = new Node(pvList.get(i).getCoord());
      String lab = label + " " + i;
      node.setLabel(lab);

      if (type) {
        node.setNodeValues(Node.PRE_STATE_VARIABLE, pvList.get(i).getValues());
        node.setNodeValues(Node.RESTRAINTS, pvList.get(i).getNatures());
        boundaryConditionType = ESSENTIAL_BOUNDARIES;
      } else {
        node.setNodeValues(Node.PRE_DUAL_VARIABLE, pvList.get(i).getValues());
        boundaryConditionType = NATURAL_BOUNDARIES;
      }

      ElementNode elNode = new ElementNode(node);
      MfreeNode mfNode = new MfreeNode(node);
      elNode.setMfreeNode(mfNode);
      nodeList.add(elNode);

      if (mfBoundaryNodes.containsKey(boundaryConditionType)) {
        this.getMfreeBoundaryNodesList(boundaryConditionType).add(mfNode);
      } else {
        mfBoundaryNodes.put(boundaryConditionType, new ArrayList<MfreeNode>());
        mfBoundaryNodes.get(boundaryConditionType).add(mfNode);
      }
    }

    elm.setIncidence(nodeList);
    ((ParametricElement) elm).setIntegrationOrder(io);

    if (mfBoundaryElements.containsKey(boundaryConditionType)) {
      this.getMfreeBoundaryElementsList(boundaryConditionType).add(elm);
    } else {
      mfBoundaryElements.put(boundaryConditionType, new ArrayList<Element>());
      mfBoundaryElements.get(boundaryConditionType).add(elm);
    }

    return elm;
  }

  /**
   * This method gets the natural borders defined at the XML file and redefine
   * then in order to have more accurate results when using SCNI. This is
   * necessary because the SCNI scheme assumes only constant strain into the
   * Voronoi cell. So the traction (stress at the natural borders) also must be
   * constant.
   *
   * Attention: this method has some blind points, which can be fixed whith a
   * best algorithm (I don't have the time right now): 1 - It doesn't recognizes
   * when the line load is just tangent to the Voronoi cell or it cuts it; 2 -
   * It ignores when there is just one Voronoi vertice into a BarCell line load.
   * In other words, this method only works when there is two Voronoi vertices
   * over a line load. "Breno Rafael"
   */
  @SuppressWarnings("unchecked")
  public void improveSCNInaturalBorder() {
    ArrayList<Element> natElm = this.getMfreeBoundaryElementsList(NATURAL_BOUNDARIES);
    ArrayList<MfreeNode> mfNodes = this.getMfreeNodesList();
    ArrayList<ElementLineLoad> elementLoads = new ArrayList<ElementLineLoad>();
    ArrayList<Integer> intOrders = new ArrayList<Integer>();
    FEMLoading load = this.getLoadingList().get(0);

    for (int j = 0; j < mfNodes.size(); ++j) {
      for (int i = 0; i < natElm.size(); ++i) {
        HpBarCell elm = (HpBarCell) natElm.get(i); // alterado 29/01/2015
        ElementNode n1 = elm.getIncidence().get(0);
        ElementNode n2 = elm.getIncidence().get(elm.getIncidence().size() - 1);
        Segment seg = new Segment(n1, n2);

        Shape shapeFEM = elm.getShape();
        double length = elm.getLength();
        double jac = 2.0 / length;

        int nod = elm.getShape().getNumberOfNodes();
        int d = elm.getGlobalAnalysisModel().getDominion();
        IMatrix prescribedT = new IMatrix(nod, d);
        for (int dir = 0; dir < d; ++dir) {
          for (int node = 0; node < nod; ++node) {
            Node n = elm.getNode(node).getNode();
            prescribedT.addElement(node, dir, n.getNodeValues(Node.PRE_DUAL_VARIABLE).getDoublePointValue(dir));
          }
        }

        List<IPoint3d> vorVertices = (List<IPoint3d>) mfNodes.get(j).getNodeValues().get(MfreeNode.VORONOIVERTICES);
        ArrayList<IPoint3d> vertices = new ArrayList<IPoint3d>();
        IPoint3d v = new IPoint3d();
        for (int k = 0; k < vorVertices.size(); ++k) {
          v = vorVertices.get(k);
          if (seg.between(v)) {
            vertices.add(v);
          }
        }

        if (vertices.size() == 2) {
          ElementLineLoad elmLoad = new ElementLineLoad();
          DoublePointValues dpv1 = new DoublePointValues();
          DoublePointValues dpv2 = new DoublePointValues();
          PointLoad ptLoad1 = new PointLoad();
          PointLoad ptLoad2 = new PointLoad();
          double[] naturalCoords1 = new double[1];
          double[] naturalCoords2 = new double[1];
          double[] naturalCoords3 = new double[1];
          IVector force1 = new IVector(d);
          IVector force2 = new IVector(d);
          IVector force3 = new IVector(d);
          IVector force = new IVector(d);
          // double vorLength = 0.0;

          intOrders.add(elm.getIntegrationOrder()[0]);

          IPoint3d v1 = vertices.get(0);
          IPoint3d v2 = vertices.get(1);

          naturalCoords1[0] = (v1.distance(n1.getNode().getPoint()) - length * 0.5) * jac;
          naturalCoords2[0] = (v2.distance(n1.getNode().getPoint()) - length * 0.5) * jac;

          naturalCoords3[0] = (naturalCoords1[0] + naturalCoords2[0]) * 0.5;

          // vorLength = v1.distance(v2);

          IVector shapeFunction1 = shapeFEM.getShapeFunction(naturalCoords1, null);
          IVector shapeFunction2 = shapeFEM.getShapeFunction(naturalCoords2, null);

          IVector shapeFunction3 = shapeFEM.getShapeFunction(naturalCoords3, null);

          force1.mult(shapeFunction1, prescribedT);
          force2.mult(shapeFunction2, prescribedT);

          force3.mult(shapeFunction3, prescribedT);

          force.setElement(0, (force1.getElement(0) + force2.getElement(0)) * 0.5);
          force.setElement(1, (force1.getElement(1) + force2.getElement(1)) * 0.5);

          // force.setElement(0, (force1.getElement(0) / 3.0 +
          // force2.getElement(0) / 3.0 + force3.getElement(0) * 4.0 / 3.0) /
          // 2);
          // force.setElement(1, (force1.getElement(1) / 3.0 +
          // force2.getElement(1) / 3.0 + force3.getElement(1) * 4.0 / 3.0) /
          // 2);

          ptLoad1.setCoord(v1);
          ptLoad2.setCoord(v2);

          dpv1.addPointValue(force.getElement(0));
          dpv1.addPointValue(force.getElement(1));

          dpv2.addPointValue(force.getElement(0));
          dpv2.addPointValue(force.getElement(1));

          ptLoad1.setLoad(dpv1);
          ptLoad2.setLoad(dpv2);

          elmLoad.add(ptLoad1);
          elmLoad.add(ptLoad2);

          elementLoads.add(elmLoad);
        } else if (!(vertices.isEmpty()) && vertices.size() != 1) {
          System.out.println(
              "*** ERRO: N�mero de v�rtices de Voronoi por elemento de borda natural n�o previsto: " + vertices.size());
        }
      }
    }

    this.getMfreeBoundaryElementsList(NATURAL_BOUNDARIES).clear();
    this.getMfreeBoundaryNodesList(NATURAL_BOUNDARIES).clear();
    load.getElmLineLoads().clear();

    for (int i = 0; i < elementLoads.size(); ++i) {
      ElementLineLoad elmLoad = elementLoads.get(i);
      elmLoad.initShape();
      Element elm = addMfreeBoundaryElement(elmLoad.toElementValue(), "Nat " + i, false, intOrders.get(i));
      Element oldElm = elm; // 02/03/2015
      elm.setParametricElm(oldElm); // 02/03/2015
      load.addLineLoad(elm, elmLoad);
    }
  }

  /**
   * The voronoi post processor to set.
   * 
   * @param b true to show voronoi cells. False to show triangular elements.
   */
  public void setVoronoiPostProcessor(boolean b) {
    this.voronoiPostProcessor = b;
  }

  /**
   * @return true to show voronoi cells. False to show triangular elements.
   */
  public boolean getVoronoiPostProcessor() {
    return voronoiPostProcessor;
  }

  // /**
  // * @return the outerNodes
  // */
  // public List<Node> getOuterNodes() {
  // return outerNodes;
  // }
  //
  // /**
  // * @param outerNodes the outerNodes to set
  // */
  // public void setOuterNodes(List<Node> outerNodes) {
  // this.outerNodes = outerNodes;
  // }

  // /**
  // * The nodal distribution way to set.
  // * @param b true to automatic nodal distribution.
  // * False to manually nodal distribution.
  // */
  // public void setAutomaticNodalDistribution(boolean b) {
  // this.automaticNodalDistribution = b;
  // }
  //
  // /**
  // * @return true to automatic nodal distribution.
  // * False to manually nodal distribution.
  // */
  // public boolean getAutomaticNodalDistribution() {
  // return automaticNodalDistribution;
  // }

  // /**
  // * @return the outerVertices
  // */
  // public List<IPoint3d> getOuterVertices() {
  // return outerVertices;
  // }
  //
  // /**
  // * @param outerVertices the outerVertices to set
  // */
  // public void setOuterVertices(List<IPoint3d> outerVertices) {
  // this.outerVertices = outerVertices;
  // }

  /**
   * This method takes the list of nodes and reorganizes it in order to be
   * possible a automatic triangulation by Delaunay.
   */
  public void reorganizeNodesList() {
    List<Node> nodes = this.getNodesList();
    double dist = 0.0;
    List<Double> distances = new ArrayList<Double>();
    List<Node> ordenatedNodes = new ArrayList<Node>();
    List<Node> collinearNodes = new ArrayList<Node>();

    for (int k = 0; k < nodes.size(); ++k) {
      Node node = nodes.get(k);
      dist = nodes.get(k).getPoint().distance(nodes.get(0).getPoint());
      if (!(distances.size() == 0)) {
        for (int l = 0; l < distances.size(); ++l) {
          if (dist <= distances.get(l)) {
            distances.add(l, dist);
            ordenatedNodes.add(l, node);
            break;
          } else if (l == distances.size() - 1) {
            distances.add(dist);
            ordenatedNodes.add(node);
            break;
          }
        }
      } else {
        distances.add(dist);
        ordenatedNodes.add(node);
      }
    }

    Segment seg = new Segment();
    for (int i = 2; i < ordenatedNodes.size(); ++i) {
      if (seg.collinear(ordenatedNodes.get(0), ordenatedNodes.get(1), ordenatedNodes.get(i))) {
        collinearNodes.add(ordenatedNodes.get(i));
      } else if (collinearNodes.isEmpty()) {
        break;
      } else {
        for (int j = 0; j < collinearNodes.size(); ++j) {
          ordenatedNodes.add(i + 1 + j, collinearNodes.get(j));
        }
        for (int j = 0; j < collinearNodes.size(); ++j) {
          ordenatedNodes.remove(collinearNodes.get(j));
        }
        break;
      }
    }

    this.getNodesList().clear();
    for (int i = 0; i < ordenatedNodes.size(); ++i) {
      this.add(ordenatedNodes.get(i));
    }
  }

  // /**
  // *This method gets the natural borders defined at the XML file and
  // *redefine then in order to have more accurate results when using SCNI.
  // *This is necessary because the SCNI scheme assumes only constant strain
  // *into the Voronoi cell. So the traction (stress at the natural borders)
  // *also must be constant.
  // *
  // *Attention: this method has some blind points, which can be fixed whith a
  // *best algorithm (I don't have the time right now):
  // *1 - It doesn't recognizes when the line load is just tangent to
  // *the Voronoi cell or it cuts it;
  // *2 - It ignores when there is just one Voronoi vertice into a BarCell line
  // load. In
  // *other words, this method only works when there is two Voronoi vertices
  // over
  // *a line load.
  // */
  // @SuppressWarnings("unchecked")
  // public void improveSCNInaturalBorder() {
  // ArrayList<Element> natElm =
  // this.getMfreeBoundaryElementsList(NATURAL_BOUNDARIES);
  // ArrayList<MfreeNode> mfNodes = this.getMfreeNodesList();
  // ArrayList<ElementLineLoad> elementLoads = new ArrayList<ElementLineLoad>();
  // ArrayList<Integer> intOrders = new ArrayList<Integer>();
  // FEMLoading load = this.getLoadingList().get(0);
  //
  // for (int j = 0; j < mfNodes.size(); ++j) {
  // for (int i = 0; i < natElm.size(); ++i) {
  // BarCell elm = (BarCell) natElm.get(i);
  // ElementNode n1 = elm.getIncidence().get(0);
  // ElementNode n2 = elm.getIncidence().get(elm.getIncidence().size() - 1);
  // Segment seg = new Segment(n1, n2);
  //
  // Shape shapeFEM = elm.getShape();
  // double length = elm.getLength();
  // double jac = 2.0 / length;
  //
  // int nod = elm.getShape().getNumberOfNodes();
  // int d = elm.getGlobalAnalysisModel().getDominion();
  // IMatrix prescribedT = new IMatrix(nod, d);
  // for (int dir = 0; dir < d; ++dir) {
  // for (int node = 0; node < nod; ++node) {
  // Node n = elm.getNode(node).getNode();
  // prescribedT.addElement(node, dir,
  // n.getNodeValues(Node.PRE_DUAL_VARIABLE).getDoublePointValue(dir));
  // }
  // }
  //
  // List<IPoint3d> vorVertices = (List<IPoint3d>)
  // mfNodes.get(j).getNodeValues().get(MfreeNode.VORONOIVERTICES);
  // ArrayList<IPoint3d> vertices = new ArrayList<IPoint3d>();
  // IPoint3d v = new IPoint3d();
  // for (int k = 0; k < vorVertices.size(); ++k) {
  // v = vorVertices.get(k);
  // if (seg.between(v)) {
  // vertices.add(v);
  // }
  // }
  //
  // if (vertices.size() == 2) {
  // ElementLineLoad elmLoad = new ElementLineLoad();
  // DoublePointValues dpv1 = new DoublePointValues();
  // DoublePointValues dpv2 = new DoublePointValues();
  // PointLoad ptLoad1 = new PointLoad();
  // PointLoad ptLoad2 = new PointLoad();
  // double[] naturalCoords1 = new double[1];
  // double[] naturalCoords2 = new double[1];
  // double[] naturalCoords3 = new double[1];
  // IVector force1 = new IVector(d);
  // IVector force2 = new IVector(d);
  // IVector force3 = new IVector(d);
  // IVector force = new IVector(d);
  // //double vorLength = 0.0;
  //
  // intOrders.add(elm.getIntegrationOrder()[0]);
  //
  // IPoint3d v1 = vertices.get(0);
  // IPoint3d v2 = vertices.get(1);
  //
  // naturalCoords1[0] = (v1.distance(n1.getNode().getPoint()) - length * 0.5) *
  // jac;
  // naturalCoords2[0] = (v2.distance(n1.getNode().getPoint()) - length * 0.5) *
  // jac;
  //
  // naturalCoords3[0] = (naturalCoords1[0] + naturalCoords2[0]) * 0.5;
  //
  // //vorLength = v1.distance(v2);
  //
  // IVector shapeFunction1 = shapeFEM.getShapeFunction(naturalCoords1, null);
  // IVector shapeFunction2 = shapeFEM.getShapeFunction(naturalCoords2, null);
  //
  // IVector shapeFunction3 = shapeFEM.getShapeFunction(naturalCoords3, null);
  //
  // force1.mult(shapeFunction1, prescribedT);
  // force2.mult(shapeFunction2, prescribedT);
  //
  // force3.mult(shapeFunction3, prescribedT);
  //
  // force.setElement(0, (force1.getElement(0) + force2.getElement(0)) * 0.5);
  // force.setElement(1, (force1.getElement(1) + force2.getElement(1)) * 0.5);
  //
  // //force.setElement(0, (force1.getElement(0) / 3.0 + force2.getElement(0) /
  // 3.0 + force3.getElement(0) * 4.0 / 3.0) / 2);
  // //force.setElement(1, (force1.getElement(1) / 3.0 + force2.getElement(1) /
  // 3.0 + force3.getElement(1) * 4.0 / 3.0) / 2);
  //
  // ptLoad1.setCoord(v1);
  // ptLoad2.setCoord(v2);
  //
  // dpv1.addPointValue(force.getElement(0));
  // dpv1.addPointValue(force.getElement(1));
  //
  // dpv2.addPointValue(force.getElement(0));
  // dpv2.addPointValue(force.getElement(1));
  //
  // ptLoad1.setLoad(dpv1);
  // ptLoad2.setLoad(dpv2);
  //
  // elmLoad.add(ptLoad1);
  // elmLoad.add(ptLoad2);
  //
  // elementLoads.add(elmLoad);
  // } else if (!(vertices.isEmpty()) && vertices.size() != 1) {
  // System.out.println("*** ERRO: N�mero de v�rtices de Voronoi por elemento de
  // borda natural n�o previsto: " + vertices.size());
  // }
  // }
  // }
  //
  // this.getMfreeBoundaryElementsList(NATURAL_BOUNDARIES).clear();
  // this.getMfreeBoundaryNodesList(NATURAL_BOUNDARIES).clear();
  // load.getElmLineLoads().clear();
  //
  // for (int i = 0; i < elementLoads.size(); ++i) {
  // ElementLineLoad elmLoad = elementLoads.get(i);
  // elmLoad.initShape();
  // Element elm = addMfreeBoundaryElement(elmLoad.toElementValue(), "Nat " + i,
  // false, intOrders.get(i));
  // load.addLineLoad(elm, elmLoad);
  // }
  // }

}
