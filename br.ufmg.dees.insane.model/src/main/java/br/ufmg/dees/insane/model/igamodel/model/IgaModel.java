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

package br.ufmg.dees.insane.model.igamodel.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.element.BarCell;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.HexahedralCell;
import br.ufmg.dees.insane.model.femmodel.element.NodalIntegrationCell;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.element.QuadrilateralCell;
import br.ufmg.dees.insane.model.femmodel.element.TriangularCell;
import br.ufmg.dees.insane.model.femmodel.generalvalue.ElementValue;
import br.ufmg.dees.insane.model.femmodel.generalvalue.FemValues;
import br.ufmg.dees.insane.model.femmodel.load.ElementLineLoad;
import br.ufmg.dees.insane.model.femmodel.load.FemLoading;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.L1;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.igamodel.node.IgaControlPoint;
import br.ufmg.dees.insane.model.igamodel.shape.IgaShape;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.mfreemodel.MfreeModel;
import br.ufmg.dees.insane.model.mfreemodel.influencedomain.InfluenceDomain;
import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
import br.ufmg.dees.insane.model.mfreemodel.shape.MfreeShape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.notifications.OutputEvent;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.values.PointValue;
import br.ufmg.dees.insane.util.xfem.Segment;

/**
 * A class representing a IGA model.
 * 
 * @author Karla Santos, Fel�cio Barros
 * @since June 2020, last modified June 2020
 **/

public class IgaModel extends FemModel {

  private static final long serialVersionUID = 1L;

  /** This IgaModel's Nodes list. */
//	private ArrayList<IgaControlPoint> igaControlPoints = new ArrayList<IgaControlPoint>();

  /** This IgaModel's Elements list. */
  private ArrayList<Element> igaElements = new ArrayList<Element>();

  private IVector knotVectorX;
  private IVector knotVectorY;

  private ArrayList<IMatrix> cEs;

  private int pRefinament;

  private IVector knotsToBeInsertedX;
  private IVector knotsToBeInsertedY;

  public IVector getKnotsToBeInsertedX() {
    return knotsToBeInsertedX;
  }

  public void setKnotsToBeInsertedX(IVector knotsToBeInsertedX) {
    this.knotsToBeInsertedX = knotsToBeInsertedX;
  }

  public IVector getKnotsToBeInsertedY() {
    return knotsToBeInsertedY;
  }

  public void setKnotsToBeInsertedY(IVector knotsToBeInsertedY) {
    this.knotsToBeInsertedY = knotsToBeInsertedY;
  }

  public IVector createKnotVectorX(ArrayList<Double> knots) {

    int size = knots.size();

    this.knotVectorX = new IVector(size);

    for (int i = 0; i < size; i++) {
      double knot = knots.get(i);
      this.knotVectorX.addElement(i, knot);
    }

    return this.knotVectorX;
  }

  public IVector createKnotsToBeInsertedX(ArrayList<Double> knots) {

    int size = knots.size();

    this.knotsToBeInsertedX = new IVector(size);

    for (int i = 0; i < size; i++) {
      double knot = knots.get(i);
      this.knotsToBeInsertedX.addElement(i, knot);
    }

    return this.knotsToBeInsertedX;
  }

  public IVector createKnotsToBeInsertedY(ArrayList<Double> knots) {

    int size = knots.size();

    this.knotsToBeInsertedY = new IVector(size);

    for (int i = 0; i < size; i++) {
      double knot = knots.get(i);
      this.knotsToBeInsertedY.addElement(i, knot);
    }

    return this.knotsToBeInsertedY;
  }

  public IVector createKnotVectorY(ArrayList<Double> knots) {

    int size = knots.size();

    this.knotVectorY = new IVector(size);

    for (int i = 0; i < size; i++) {
      double knot = knots.get(i);
      this.knotVectorY.addElement(i, knot);
    }

    return this.knotVectorY;
  }

  private int poly;

  public int getPoly() {
    return poly;
  }

  public void setPoly(int poly) {
    this.poly = poly;
  }

  public ArrayList<IMatrix> getExtractionOperadorX() {

    int poly = this.getPoly();
    IVector knotVectorX = this.getKnotVectorX();

    int m = knotVectorX.getSize();
    int a = poly + 1;
    int b = a + 1;
    int nb = 1;

    ArrayList<IMatrix> c = new ArrayList<IMatrix>();

    IMatrix c0 = new IMatrix(poly + 1, poly + 1);
    c0.setIdentity();

    c.add(c0);

    while (b < m) {
      if (b < m - poly) {
        IMatrix cNext = new IMatrix(poly + 1, poly + 1);
        cNext.setIdentity();
        c.add(cNext);
      }

      int i = b;

      while (b < m && knotVectorX.getElement(b) == knotVectorX.getElement(b - 1)) {
        b = b + 1;
      }
      int mult = b - i + 1;

      if (mult < poly) {
        double numer = knotVectorX.getElement(b - 1) - knotVectorX.getElement(a - 1);
        IVector alphas = new IVector(poly - mult);

        for (int j = poly; j >= mult + 1; j--) {

          alphas.setElement(j - mult - 1, numer / (knotVectorX.getElement(a + j - 1) - knotVectorX.getElement(a - 1)));
        }

        int r = poly - mult;

        for (int j = 1; j <= r; j++) {
          int save = r - j + 1;
          int s = mult + j;

          for (int k = poly + 1; k >= s + 1; k--) {
            double alpha = alphas.getElement(k - s - 1);

            IVector coluna = new IVector(poly + 1);

            coluna = c.get(nb - 1).getColumn(k - 1).scaleVector(alpha)
                .add2(c.get(nb - 1).getColumn(k - 2).scaleVector(1 - alpha));

            c.get(nb - 1).setColumn(k - 1, coluna);

          }
          if (b < m) {
            // for(int k=save-1;k<j+save-1;k++)
            // {
            int k = save - 1;
            for (int loop1 = poly - j; loop1 < poly + 1; loop1++) {
              double element = c.get(nb - 1).getElement(loop1, poly);
              c.get(nb).setElement(k, save - 1, element);
              if (k < j + save - 1) {
                k++;
              }
            }

            // }
          }
        }
        nb = nb + 1;
        if (b < m) {
          a = b;
          b = b + 1;
        }

      } // end if
      if (poly == 1 & b < m) {
        a = b;
        b = b + 1;
      }
    } // end while
    return c;
  } // end method

  public ArrayList<IMatrix> getExtractionOperadorY() {
    int poly = this.getPoly();
    IVector knotVectorY = this.getKnotVectorY();

    int m = knotVectorY.getSize();
    int a = poly + 1;
    int b = a + 1;
    int nb = 1;

    ArrayList<IMatrix> c = new ArrayList<IMatrix>();

    IMatrix c0 = new IMatrix(poly + 1, poly + 1);
    c0.setIdentity();

    c.add(c0);

    while (b < m) {
      if (b < m - poly) {
        IMatrix cNext = new IMatrix(poly + 1, poly + 1);
        cNext.setIdentity();
        c.add(cNext);
      }

      int i = b;

      while (b < m && knotVectorY.getElement(b) == knotVectorY.getElement(b - 1)) {
        b = b + 1;
      }
      int mult = b - i + 1;

      if (mult < poly) {
        double numer = knotVectorY.getElement(b - 1) - knotVectorY.getElement(a - 1);
        IVector alphas = new IVector(poly - mult);

        for (int j = poly; j >= mult + 1; j--) {

          alphas.setElement(j - mult - 1, numer / (knotVectorY.getElement(a + j - 1) - knotVectorY.getElement(a - 1)));
        }

        int r = poly - mult;

        for (int j = 1; j <= r; j++) {
          int save = r - j + 1;
          int s = mult + j;

          for (int k = poly + 1; k >= s + 1; k--) {
            double alpha = alphas.getElement(k - s - 1);

            IVector coluna = new IVector(poly + 1);

            coluna = c.get(nb - 1).getColumn(k - 1).scaleVector(alpha)
                .add2(c.get(nb - 1).getColumn(k - 2).scaleVector(1 - alpha));

            c.get(nb - 1).setColumn(k - 1, coluna);

          }
          if (b < m) {
            // for(int k=save-1;k<j+save-1;k++)
            // {
            int k = save - 1;
            for (int loop1 = poly - j; loop1 < poly + 1; loop1++) {
              double element = c.get(nb - 1).getElement(loop1, poly);
              c.get(nb).setElement(k, save - 1, element);
              if (k < j + save - 1) {
                k++;
              }
            }

            // }
          }
        }
        nb = nb + 1;
        if (b < m) {
          a = b;
          b = b + 1;
        }

      } // end if
      if (poly == 1 & b < m) {
        a = b;
        b = b + 1;
      }
    } // end while
    return c;
  } // end method

  public void getExtractionOperatorBivariate() {

    ArrayList<IMatrix> cesx = this.getExtractionOperadorX();
    ArrayList<IMatrix> cesy = this.getExtractionOperadorY();

    ArrayList<IMatrix> ces = new ArrayList<IMatrix>();

    int dimension = (this.getPoly() + 1) * (this.getPoly() + 1);

    IMatrix ce = new IMatrix(dimension, dimension);

    for (int j = 0; j < cesy.size(); j++) {
      for (int i = 0; i < cesx.size(); i++) {
        ce = cesy.get(j).kroneckerProduct(cesx.get(i));
        ces.add(ce);
      }
    }

    this.setcEs(ces);

  }

  /** This MfreeModel's crack treatment. */
//	private int mfCrack;

  public ArrayList<IMatrix> getcEs() {
    return cEs;
  }

  public void setcEs(ArrayList<IMatrix> cEs) {
    this.cEs = cEs;
  }

  /** A list of protected inner boundaries. */
//	private List<Segment> listOfSegments = new ArrayList<Segment>();

  public IVector getKnotVectorX() {
    return knotVectorX;
  }

  public void setKnotVectorX(IVector knotVector) {
    this.knotVectorX = knotVector;
  }

  public IVector getKnotVectorY() {
    return knotVectorY;
  }

  public void setKnotVectorY(IVector knotVectorY) {
    this.knotVectorY = knotVectorY;
  }

  /** This IgaModel's restraints list. */
  private final ArrayList<FemValues> restraints = new ArrayList<FemValues>();

  /** The Mesh Free Boundary Elements. */
//	private HashMap<String, ArrayList<Element>> mfBoundaryElements = new HashMap<String, ArrayList<Element>>(2);

  /** The Mesh Free Boundary Nodes. */
//	private HashMap<String, ArrayList<MfreeNode>> mfBoundaryNodes = new HashMap<String, ArrayList<MfreeNode>>(2);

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
//	private boolean voronoiPostProcessor = false;

  /**
   * An auxiliary list which holds the domain limits nodes. Filled when automatic
   * distribution nodes is used.
   */
//	private List<Node> outerNodes;

  /**
   * An auxiliary list which holds the domain limits vertices. Filled when
   * automatic distribution nodes is used.
   */
//	private List<IPoint3d> outerVertices;

  /**
   * The tag that defines if the nodal distribution domain is going to be done by
   * automatic way (true) or manually (false).
   */
//	private boolean automaticNodalDistribution = false;

  /**
   * getListOfSegments.
   * 
   * @return A list of inner boundaries.
   */
  /*
   * public List<Segment> getListOfSegments() { return listOfSegments; }
   */

  /**
   * Sets the list of inner boundaries.
   * 
   * @param listOfSegments segments.
   */
  /*
   * public void setListOfSegments(List<Segment> listOfSegments) {
   * this.listOfSegments = listOfSegments; }
   */

  /**
   * getMfreeBoundaryNodesList.
   * 
   * @param key The type of Boundary Condition.
   * @return A list of Boundary Nodes with the specified key.
   */
  /*
   * public ArrayList<MfreeNode> getMfreeBoundaryNodesList(String key) { return
   * mfBoundaryNodes.get(key); }
   */

  /**
   * Sets the list of Mfree Boundary Nodes with the specified key.
   * 
   * @param key            The type of Boundary Condition.
   * @param mfBoundaryNode The Boundary Node to be added.
   */
  /*
   * public void setMfreeBoundaryNodesList(String key, MfreeNode mfBoundaryNode) {
   * ArrayList<MfreeNode> boundaryNodes = this.mfBoundaryNodes.get(key);
   * boundaryNodes.add(mfBoundaryNode); }
   */

  /**
   * getMfreeBoundaryElementsList.
   * 
   * @param key The type of Boundary Condition.
   * @return A list of Boundary Elements with the specified key.
   */
  /*
   * public ArrayList<Element> getMfreeBoundaryElementsList(String key) { return
   * mfBoundaryElements.get(key); }
   */

  /**
   * Sets the list of Mfree Boundary Elements with the specified key.
   * 
   * @param key               The type of Boundary Condition.
   * @param mfBoundaryElement The Boundary Element to be added.
   */
  /*
   * public void setMfreeBoundaryElementsList(String key, Element
   * mfBoundaryElement) { ArrayList<Element> boundaryElements =
   * this.mfBoundaryElements.get(key); boundaryElements.add(mfBoundaryElement); }
   */

  /**
   * Returns the IgaModel's field control points (or iga nodes).
   * 
   * @return The field nodes list.
   */
  /*
   * public ArrayList<IgaControlPoint> getIgaControlPointsList() { return
   * this.igaControlPoints; }
   */

  /**
   * Sets the MfreeModel's field nodes (or mesh free nodes).
   * 
   * @param n The field nodes list.
   */
  /*
   * public void setIgaControlPointsList(ArrayList<IgaControlPoint> n) {
   * this.igaControlPoints = n; }
   */

  /**
   * Returns the Iga Control Point with the specified label.
   * 
   * @param a The label of the desired Control point.
   * @return The Control point with the specified label.
   */
  /*
   * public IgaControlPoint getIgaControlPoint(String a) { IgaControlPoint
   * controlPoint; ListIterator<IgaControlPoint> nds =
   * igaControlPoints.listIterator(); while (nds.hasNext()) { controlPoint =
   * nds.next(); if (controlPoint.getLabel().equals(a)) { return (controlPoint); }
   * } return (null); }
   */

  /**
   * Returns the Iga Control Point with the specified coords.
   * 
   * @param x The coordinate X of the desired Control Point.
   * @param y The coordinate Y of the desired Control Point.
   * @return The Control Point with the specified coords.
   */
  /*
   * public IgaControlPoint getIgaControlPoint(double x, double y) {
   * IgaControlPoint controlPoint; ListIterator<IgaControlPoint> nds =
   * igaControlPoints.listIterator(); while (nds.hasNext()) { controlPoint =
   * nds.next(); if (controlPoint.getPoint().getX() == x &&
   * controlPoint.getPoint().getY() == y && controlPoint.getPoint().getZ() == 0) {
   * return (controlPoint); } } return (null); }
   */

  /**
   * Returns the number of Iga elements of this Iga Model.
   * 
   * @return The number of Iga Elements of this Model.
   */

  public int getNumberOfIgaElements() {
    return (igaElements.size());
  }

  /**
   * Returns this Iga Model's igaElements list.
   * 
   * @return This Iga Model's igaElements list.
   */
  public ArrayList<Element> getIgaElementsList() {
    return (igaElements);
  }

  /**
   * Sets this Iga Model's igaElements list.
   * 
   * @param el The iga Element's list.
   */
  public void setIgaElementsList(ArrayList<Element> el) {
    this.igaElements = el;
  }

  /**
   * Returns the IGA Element with the specified label.
   * 
   * @param a The label of the desired IgaElement.
   * @return The IgaElement with the specified label.
   */
  public Element getIgaElement(String a) {
    Element elm;
    ListIterator<Element> elms = igaElements.listIterator();
    while (elms.hasNext()) {
      elm = elms.next();
      if (elm.getLabel().equals(a)) {
        return (elm);
      }
    }
    return (null);
  }

  /**
   * Adds the specified IgaElement to the IgaElement list.
   * 
   * @param a The IgaElement to be added to the MfreeElement list.
   */
  public void addIgaElement(Element a) {
    igaElements.add(a);
  }

  /**
   * Creates an MfreeElement with the ElementValue parameter and adds this new
   * MfreeElement to the MfreeBoundaryElements list with the adequate Boundary
   * Condition type and integration order. If the integration order is not
   * specified, the integration order of the element shape is used (not always
   * good).
   * 
   * @param a        The MfreeElement to be added to the MfreeBoundary list.
   * @param label    The title for this new MfreeElement.
   * @param type     The type of boundary condition. True if essential
   * @param intOrder The order of integration of this boundary element condition,
   *                 false if not.
   * @return The Boundary Element just created.
   */
  /*
   * public Element addMfreeBoundaryElement(ElementValue a, String label, boolean
   * type, int intOrder) { Element elm;
   * 
   * String boundaryConditionType = ""; String boundaryElementType =
   * a.getBoundaryElementType(MfreeModel.class.getSimpleName());
   * 
   * int[] io = new int[3]; for (int i = 0; i <
   * a.getShape().getNumberOfNaturalCoords(); ++i) { if (intOrder == 0) { io[i] =
   * a.getShape().getIntegrationOrder(); } else { io[i] = intOrder; } }
   * 
   * String boundaryElementAnalysisModelLabel =
   * a.getBoundaryElementAnalysisModelLabel( MfreeModel.class.getSimpleName(),
   * this.getGlobalAnalysisModel().getDominion()); elm =
   * Element.createInstance(boundaryElementType); elm.setShape(a.getShape());
   * AnalysisModel boundaryElementAnalysisModel =
   * AnalysisModel.createInstance(boundaryElementAnalysisModelLabel);
   * elm.setGlobalAnalysisModel(this.getGlobalAnalysisModel());
   * elm.setAnalysisModel(boundaryElementAnalysisModel);
   * elm.setMyProblemDriver(this.getProblemDriver()); elm.setLabel(label);
   * ConstitutiveModel cm = this.getConstitutiveModelsList().get(0);
   * elm.setConstitutiveModel(cm);
   * elm.addDegeneration(this.getDegenerationsList().get(0));
   * 
   * ArrayList<PointValue> pvList = a.getPointValuesList(); ArrayList<ElementNode>
   * nodeList = new ArrayList<ElementNode>(); Node node;
   * 
   * for (int i = 0; i < pvList.size(); ++i) { node = new
   * Node(pvList.get(i).getCoord()); String lab = label + " " + i;
   * node.setLabel(lab);
   * 
   * if (type) { node.setNodeValues(Node.PRE_STATE_VARIABLE,
   * pvList.get(i).getValues()); node.setNodeValues(Node.RESTRAINTS,
   * pvList.get(i).getNatures()); boundaryConditionType = ESSENTIAL_BOUNDARIES; }
   * else { node.setNodeValues(Node.PRE_DUAL_VARIABLE, pvList.get(i).getValues());
   * boundaryConditionType = NATURAL_BOUNDARIES; }
   * 
   * ElementNode elNode = new ElementNode(node); MfreeNode mfNode = new
   * MfreeNode(node); elNode.setMfreeNode(mfNode); nodeList.add(elNode);
   * 
   * if (mfBoundaryNodes.containsKey(boundaryConditionType)) {
   * this.getMfreeBoundaryNodesList(boundaryConditionType).add(mfNode); } else {
   * mfBoundaryNodes.put(boundaryConditionType, new ArrayList<MfreeNode>());
   * mfBoundaryNodes.get(boundaryConditionType).add(mfNode); } }
   * 
   * elm.setIncidence(nodeList); ((ParametricElement)
   * elm).setIntegrationOrder(io);
   * 
   * if (mfBoundaryElements.containsKey(boundaryConditionType)) {
   * this.getMfreeBoundaryElementsList(boundaryConditionType).add(elm); } else {
   * mfBoundaryElements.put(boundaryConditionType, new ArrayList<Element>());
   * mfBoundaryElements.get(boundaryConditionType).add(elm); }
   * 
   * return elm; }
   */

  /**
   * Creates an MfreeElement with the ElementValue parameter and adds this new
   * MfreeElement to the MfreeBoundaryElements list with the adequate Boundary
   * Condition type and integration order. If the integration order is not
   * specified, the integration order of the element shape is used (not always
   * good).
   * 
   * @param a        The MfreeElement to be added to the MfreeBoundary list.
   * @param label    The title for this new MfreeElement.
   * @param type     The type of boundary condition. True if essential
   * @param intOrder The order of integration of this boundary element
   * @param cell     the cell attached to this restraint line condition, false if
   *                 not.
   * @return The Boundary Element just created.
   */
  /*
   * public Element addMfreeBoundaryElement(ElementValue a, String label, boolean
   * type, int intOrder, Element cell) { Element elm; String boundaryConditionType
   * = ""; String boundaryElementType =
   * a.getBoundaryElementType(MfreeModel.class.getSimpleName());
   * 
   * int[] io = new int[3]; for (int i = 0; i <
   * a.getShape().getNumberOfNaturalCoords(); ++i) { if (intOrder == 0) { io[i] =
   * a.getShape().getIntegrationOrder(); } else { io[i] = intOrder; } }
   * 
   * String boundaryElementAnalysisModelLabel =
   * a.getBoundaryElementAnalysisModelLabel( MfreeModel.class.getSimpleName(),
   * this.getGlobalAnalysisModel().getDominion()); elm =
   * Element.createInstance(boundaryElementType); elm.setShape(a.getShape());
   * AnalysisModel boundaryElementAnalysisModel =
   * AnalysisModel.createInstance(boundaryElementAnalysisModelLabel);
   * elm.setGlobalAnalysisModel(this.getGlobalAnalysisModel());
   * elm.setAnalysisModel(boundaryElementAnalysisModel);
   * elm.setMyProblemDriver(this.getProblemDriver()); elm.setLabel(label);
   * ConstitutiveModel cm; if (cell != null) { cm = cell.getConstitutiveModel(); }
   * else { cm = this.getConstitutiveModelsList().get(0); }
   * elm.setConstitutiveModel(cm);
   * elm.addDegeneration(this.getDegenerationsList().get(0)); ((BarCell)
   * elm).setCell(cell);
   * 
   * ArrayList<PointValue> pvList = a.getPointValuesList(); ArrayList<ElementNode>
   * nodeList = new ArrayList<ElementNode>(); Node node;
   * 
   * for (int i = 0; i < pvList.size(); ++i) { node = new
   * Node(pvList.get(i).getCoord()); String lab = label + " " + i;
   * node.setLabel(lab);
   * 
   * if (type) { node.setNodeValues(Node.PRE_STATE_VARIABLE,
   * pvList.get(i).getValues()); node.setNodeValues(Node.RESTRAINTS,
   * pvList.get(i).getNatures()); boundaryConditionType = ESSENTIAL_BOUNDARIES; }
   * else { node.setNodeValues(Node.PRE_DUAL_VARIABLE, pvList.get(i).getValues());
   * boundaryConditionType = NATURAL_BOUNDARIES; }
   * 
   * ElementNode elNode = new ElementNode(node); MfreeNode mfNode = new
   * MfreeNode(node); elNode.setMfreeNode(mfNode); nodeList.add(elNode);
   * 
   * if (mfBoundaryNodes.containsKey(boundaryConditionType)) {
   * this.getMfreeBoundaryNodesList(boundaryConditionType).add(mfNode); } else {
   * mfBoundaryNodes.put(boundaryConditionType, new ArrayList<MfreeNode>());
   * mfBoundaryNodes.get(boundaryConditionType).add(mfNode); } }
   * 
   * elm.setIncidence(nodeList); ((ParametricElement)
   * elm).setIntegrationOrder(io);
   * 
   * if (mfBoundaryElements.containsKey(boundaryConditionType)) {
   * this.getMfreeBoundaryElementsList(boundaryConditionType).add(elm); } else {
   * mfBoundaryElements.put(boundaryConditionType, new ArrayList<Element>());
   * mfBoundaryElements.get(boundaryConditionType).add(elm); }
   * 
   * return elm; }
   */

  /**
   * Search inside the vector of Mfree Boundary Elements by an element with the
   * specified label.
   * 
   * @param key   The type of Boundary Condition.
   * @param label The title of the wanted Boundary Element.
   * @return The Boundary Mfree Element with the label.
   */
  /*
   * public Element getMfreeBoundaryElement(String key, String label) {
   * ListIterator<Element> mfBoundaryElemIter =
   * mfBoundaryElements.get(key).listIterator(); while
   * (mfBoundaryElemIter.hasNext()) { Element mfBoundaryActualElem =
   * mfBoundaryElemIter.next(); if
   * (mfBoundaryActualElem.getLabel().equalsIgnoreCase(label)) { return
   * mfBoundaryActualElem; } } return null; }
   */

  /**
   * Removes the specified IgaElement.
   * 
   * @param a The IgaElement to be removed.
   */
  public void removeMfreeElement(Element a) {
    Element elm;
    ListIterator<Element> elms = igaElements.listIterator();
    while (elms.hasNext()) {
      elm = elms.next();
      if (elm.getLabel().equals(a.getLabel())) {
        igaElements.remove(elm);
      }
    }
  }

  /**
   * Returns the MfreeModel's Influence Domains list.
   * 
   * @return The Influence Domains list.
   */
  /*
   * public ArrayList<InfluenceDomain> getInfluenceDomainList() { return
   * this.influenceDomains; }
   */

  /**
   * Sets the MfreeModel's Influence Domains list.
   * 
   * @param id The cells list.
   */
  /*
   * public void setInfluenceDomainList(ArrayList<InfluenceDomain> id) {
   * this.influenceDomains = id; }
   */

  /**
   * Returns an Influence Domain by its label on the list of Influence Domains.
   * 
   * @param label The label of this influence domain.
   * @return The Influence Domain.
   */
  // TODO Try to implement a binary search algorithm
  /*
   * public InfluenceDomain getInfluenceDomain(String label) {
   * ListIterator<InfluenceDomain> idIterator = influenceDomains.listIterator();
   * while (idIterator.hasNext()) { InfluenceDomain id = idIterator.next(); if
   * (id.getLabel().equalsIgnoreCase(label)) { return id; } } return null; }
   */

  /**
   * Adds an influence domain to its corresponding list.
   * 
   * @param id The influence domain to add.
   */
  /*
   * public void add(InfluenceDomain id) { this.influenceDomains.add(id); }
   */

  /**
   * Adds a Iga Control Point to its corresponding list.
   * 
   * @param node The mesh free node to add.
   */
  /*
   * public void add(IgaControlPoint controlPoint) {
   * this.igaControlPoints.add(controlPoint); }
   */

  /**
   * Adds the specified ValueCase to the Values list.
   * 
   * @param a The Values to be added to the Values list.
   */
  public void add(FemValues a) {
    if (restraints.isEmpty()) {
      restraints.add(a);
      return;
    } else {
      FemValues lc;
      ListIterator<FemValues> lcs = restraints.listIterator();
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
   * Removes an Influence Domain by its label from the list of Influence Domains.
   * 
   * @param a The influence domain to be removed.
   */
  /*
   * public void remove(InfluenceDomain a) { ListIterator<InfluenceDomain>
   * idIterator = influenceDomains.listIterator(); while (idIterator.hasNext()) {
   * InfluenceDomain id = idIterator.next(); if
   * (id.getLabel().equalsIgnoreCase(a.getLabel())) { influenceDomains.remove(a);
   * } } }
   */

  /**
   * Removes a IGA control point by its label from its list.
   * 
   * @param a The control point to be removed.
   */
  /*
   * public void remove(IgaControlPoint a) { ListIterator<IgaControlPoint>
   * cpIterator = igaControlPoints.listIterator(); while (cpIterator.hasNext()) {
   * IgaControlPoint controlPoint = cpIterator.next(); if
   * (controlPoint.getLabel().equalsIgnoreCase(a.getLabel())) {
   * igaControlPoints.remove(a); } } }
   */

  /**
   * Inits the static variables of the control point, according the Model Problem
   * Driver.
   */
  @Override
  public void initKeys() {
    IgaControlPoint.setNodeLabels(IgaControlPoint.STATE_VARIABLE, this.getProblemDriver().getStateVariableLabel());
    IgaControlPoint.setNodeLabels(IgaControlPoint.DERIVED_STATE_VARIABLE,
        this.getProblemDriver().getDerivedStateVariableLabel());
    IgaControlPoint.setNodeLabels(IgaControlPoint.SECOND_DERIVED_STATE_VARIABLE,
        this.getProblemDriver().getSecondDerivedStateVariableLabel());
    IgaControlPoint.setNodeLabels(IgaControlPoint.DUAL_VARIABLE, this.getProblemDriver().getDualVariableLabel());
    IgaControlPoint.setNodeLabels(IgaControlPoint.PRE_STATE_VARIABLE,
        "Prescribed " + this.getProblemDriver().getStateVariableLabel());
    IgaControlPoint.setNodeLabels(IgaControlPoint.PRE_DERIVED_STATE_VARIABLE,
        "Prescribed " + this.getProblemDriver().getDerivedStateVariableLabel());
    IgaControlPoint.setNodeLabels(IgaControlPoint.PRE_DUAL_VARIABLE,
        "Prescribed " + this.getProblemDriver().getDualVariableLabel());
    IgaControlPoint.setNodeLabels(IgaControlPoint.UNKNOWN_DUAL_VARIABLE,
        "Unknown " + this.getProblemDriver().getDualVariableLabel());
    IgaControlPoint.setNodeLabels(IgaControlPoint.COEFFICIENTS_A, this.getProblemDriver().getCoefficientALabel());
    IgaControlPoint.setNodeLabels(IgaControlPoint.COEFFICIENTS_B, this.getProblemDriver().getCoefficientBLabel());
    MfreeNode.setNodeLabels(MfreeNode.COEFFICIENTS_C, this.getProblemDriver().getCoefficientCLabel());
    MfreeNode.setNodeLabels(MfreeNode.ACTIVE, "ACTIVE");
    MfreeNode.setNodeLabels(MfreeNode.MLS_PARAMETERS, this.getProblemDriver().getStateVariableLabel() + " Parameters");
    MfreeNode.setNodeLabels(MfreeNode.VORONOIVERTICES, "VORONOI_VERTICES");
    MfreeNode.setNodeLabels(MfreeNode.MFREE_NODAL_STRAINS, "MFREE_NODAL_STRAINS");
    MfreeNode.setNodeLabels(MfreeNode.MFREE_NODAL_STRESSES, "MFREE_NODAL_STRESSES");
  }

  @Override
  public void init() {
    this.initKeys();

    if ((getConstraintImpositionMethod().equals(""))) {
      // mfBoundaryNodes.put(NATURAL_BOUNDARIES, new ArrayList<MfreeNode>());
      // mfBoundaryNodes.put(ESSENTIAL_BOUNDARIES, new ArrayList<MfreeNode>());
      // mfBoundaryElements.put(NATURAL_BOUNDARIES, new ArrayList<Element>());
      // mfBoundaryElements.put(ESSENTIAL_BOUNDARIES, new ArrayList<Element>());
    }

    ListIterator<Node> i = this.getNodesList().listIterator();
    while (i.hasNext()) {
      IgaControlPoint controlPoint = ((IgaControlPoint) i.next());
      controlPoint.clearDofLables();
    }

    // List of mesh free nodes.
    /*
     * Iterator<IgaControlPoint> k = getIgaControlPointsList().iterator(); while
     * (k.hasNext()) { Node node = k.next(); ((IgaControlPoint) node)
     * .setSupportDomain(((MfreeNode) node).findNodeSupportDomain(this.mfNodes,
     * this.listOfSegments)); }
     * 
     * Iterator<MfreeNode> kr =
     * getMfreeBoundaryNodesList(NATURAL_BOUNDARIES).iterator(); while
     * (kr.hasNext()) { MfreeNode boundaryNode = (kr.next());
     * boundaryNode.setSupportDomain(boundaryNode.findNodeSupportDomain(this.
     * mfNodes, this.listOfSegments)); }
     * 
     * kr = getMfreeBoundaryNodesList(ESSENTIAL_BOUNDARIES).iterator(); while
     * (kr.hasNext()) { MfreeNode boundaryNode = (kr.next());
     * boundaryNode.setSupportDomain(boundaryNode.findNodeSupportDomain(this.
     * mfNodes, this.listOfSegments)); }
     * 
     * ListIterator<Element> j = getElementsList().listIterator(); while
     * (j.hasNext()) { Element elem = j.next();
     * elem.setGlobalAnalysisModel(getGlobalAnalysisModel()); elem.init(); // Find
     * elements attached to each mesh free node for (int ie = 0; ie <
     * elem.getIncidence().size(); ie++) {
     * this.getMfreeNode(elem.getIncidence().get(ie).getLabel()).addElement(elem); }
     * }
     * 
     * // List of integration cells // TODO set the support domain for each
     * degeneration ListIterator<Element> jm =
     * getMfreeElementsList().listIterator(); int count = 0; while (jm.hasNext()) {
     * Element cell = jm.next(); cell.setMfreeShape(this.getMfreeShape());
     * cell.setGlobalAnalysisModel(getGlobalAnalysisModel()); if
     * (getGlobalAnalysisModel().getDominion() == 2) { if (cell instanceof
     * QuadrilateralCell) { ((QuadrilateralCell)
     * cell).setListOfSegments(listOfSegments); } else if (cell instanceof
     * TriangularCell) { ((TriangularCell) cell).setListOfSegments(listOfSegments);
     * } else if (cell instanceof NodalIntegrationCell) { ((NodalIntegrationCell)
     * cell).setListOfSegments(listOfSegments); } } else { ((HexahedralCell)
     * cell).setListOfSegments(listOfSegments); } if (cell instanceof
     * NodalIntegrationCell) { ((NodalIntegrationCell)
     * cell).initBoundariesIntegrationPoints(); }
     * cell.setSupportDomain(cell.findCellSupportDomain(this.mfNodes,
     * this.listOfSegments));
     * 
     * // Sets the list of coupling elements to this cell if
     * (getGlobalAnalysisModel().getDominion() == 2) { if (cell instanceof
     * QuadrilateralCell) { ((QuadrilateralCell)
     * cell).setCouplingElementsList(getElementsList()); } else if (cell instanceof
     * TriangularCell) { ((TriangularCell)
     * cell).setCouplingElementsList(getElementsList()); } } else {
     * ((HexahedralCell) cell).setCouplingElementsList(getElementsList()); } //
     * Instead, finds which coupling element is associated to this cell j =
     * getElementsList().listIterator(); boolean foundElement;
     * 
     * if (count <= getElementsList().size() && getElementsList().size() > 0) { do {
     * Element couplingElement = j.next(); ArrayList<ElementNode> incidence =
     * couplingElement.getIncidence(); foundElement = true; int cellNumNodes =
     * cell.getIncidence().size(); int index = incidence.size() / cellNumNodes; for
     * (int ie = 0; ie < cellNumNodes; ie++) { foundElement = foundElement &&
     * (incidence.get(index * ie).getNode().getLabel()
     * .equalsIgnoreCase(cell.getIncidence().get(ie).getNode().getLabel())); } if
     * (foundElement) { if (getGlobalAnalysisModel().getDominion() == 2) { if (cell
     * instanceof QuadrilateralCell) { ((QuadrilateralCell)
     * cell).setCouplingElement(couplingElement); } else if (cell instanceof
     * TriangularCell) { ((TriangularCell)
     * cell).setCouplingElement(couplingElement); } } else { ((HexahedralCell)
     * cell).setCouplingElement(couplingElement); } count++; } // endif } while
     * (j.hasNext() && !foundElement); }
     * 
     * cell.init();
     * 
     * // Evaluates the cell's nodes shape functions MfreeShape mfShape =
     * this.getMfreeShape(); // Find elements attached to each mesh free node for
     * (int ie = 0; ie < cell.getIncidence().size(); ie++) { MfreeNode node =
     * this.getMfreeNode(cell.getIncidence().get(ie).getLabel()); if
     * (node.getShapeFunctions() == null) {
     * node.setShapeFunctions(mfShape.getShapeFunction(node.getPoint(),
     * node.getSupportDomain(), node.getConnectedElement())); } } }
     */ // end while jm

    /*
     * ListIterator<Element> jmr =
     * this.getMfreeBoundaryElementsList(ESSENTIAL_BOUNDARIES).listIterator(); while
     * (jmr.hasNext()) { Element boundaryCell = jmr.next();
     * boundaryCell.setMfreeShape(this.getMfreeShape());
     * boundaryCell.setGlobalAnalysisModel(getGlobalAnalysisModel());
     * boundaryCell.setListOfSegments(listOfSegments); ((BarCell)
     * boundaryCell).preInitDegenerations();
     * boundaryCell.setSupportDomain(boundaryCell.findCellSupportDomain(mfNodes,
     * this.listOfSegments)); boundaryCell.init(); } jmr =
     * this.getMfreeBoundaryElementsList(NATURAL_BOUNDARIES).listIterator(); while
     * (jmr.hasNext()) { Element boundaryCell = jmr.next();
     * boundaryCell.setMfreeShape(this.getMfreeShape());
     * boundaryCell.setGlobalAnalysisModel(getGlobalAnalysisModel());
     * boundaryCell.setListOfSegments(listOfSegments); ((BarCell)
     * boundaryCell).preInitDegenerations();
     * boundaryCell.setSupportDomain(boundaryCell.findCellSupportDomain(mfNodes,
     * this.listOfSegments)); boundaryCell.init(); }
     */

    ListIterator<Element> j = this.getElementsList().listIterator();
    while (j.hasNext()) {
      Element elem = j.next();
      elem.setGlobalAnalysisModel(this.getGlobalAnalysisModel());
      elem.init();
    }

  } // end init()

  /*
   * @Override public void update() throws Exception { this.setChanged();
   * this.hasChanged(); this.notifyObservers(this);
   * 
   * ListIterator<Element> cells = this.getMfreeElementsList().listIterator();
   * while (cells.hasNext()) { Element cell = cells.next(); cell.update(); }
   * 
   * // Update essential boundary elements ListIterator<Element> boundaryElements
   * = this.getMfreeBoundaryElementsList(MfreeModel.ESSENTIAL_BOUNDARIES)
   * .listIterator(); while (boundaryElements.hasNext()) { Element bar =
   * boundaryElements.next(); bar.update(); } }
   */

  @Override
  public void update() throws Exception {
    this.setChanged();
    this.hasChanged();
    this.notifyObservers(OutputEvent.CURRENT_MODEL); // - HM
    ListIterator<Element> elements = this.getElementsList().listIterator();
    while (elements.hasNext()) {
      Element elm = elements.next();
      elm.update();
    }
  }

  /**
   * Returns mfCrack.
   * 
   * @return mfCrack
   */
  /*
   * public int getMfCrack() { return this.mfCrack; }
   */

  /**
   * Sets mfCrack.
   * 
   * @param crack crack
   */
  /*
   * public void setMfCrack(int crack) { this.mfCrack = crack; }
   */

  /**
   * The voronoi post processor to set.
   * 
   * @param b true to show voronoi cells. False to show triangular elements.
   */
  /*
   * public void setVoronoiPostProcessor(boolean b) { this.voronoiPostProcessor =
   * b; }
   */

  /**
   * getVoronoiPostProcessor.
   * 
   * @return true to show voronoi cells. False to show triangular elements.
   */
  /*
   * public boolean getVoronoiPostProcessor() { return voronoiPostProcessor; }
   */

  /**
   * Returns the outerNodes.
   * 
   * @return the outerNodes
   */
  /*
   * public List<Node> getOuterNodes() { return outerNodes; }
   */

  /**
   * Sets the outerNodes.
   * 
   * @param outerNodes the outerNodes to set
   */
  /*
   * public void setOuterNodes(List<Node> outerNodes) { this.outerNodes =
   * outerNodes; }
   */

  /**
   * The nodal distribution way to set.
   * 
   * @param b true to automatic nodal distribution. False to manually nodal
   *          distribution.
   */
  /*
   * public void setAutomaticNodalDistribution(boolean b) {
   * this.automaticNodalDistribution = b; }
   */

  /**
   * getAutomaticNodalDistribution.
   * 
   * @return true to automatic nodal distribution. False to manually nodal
   *         distribution.
   */
  /*
   * public boolean getAutomaticNodalDistribution() { return
   * automaticNodalDistribution; }
   */

  /**
   * Returns the outerVertices.
   * 
   * @return the outerVertices
   */
  /*
   * public List<IPoint3d> getOuterVertices() { return outerVertices; }
   */

  /**
   * Sets the outerVertices.
   * 
   * @param outerVertices the outerVertices to set
   */
  /*
   * public void setOuterVertices(List<IPoint3d> outerVertices) {
   * this.outerVertices = outerVertices; }
   */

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

  public ArrayList<FemValues> getRestraints() {
    return restraints;
  }

  /**
   * This method gets the natural borders defined at the XML file and redefine
   * then in order to have more accurate results when using SCNI. This is
   * necessary because the SCNI scheme assumes only constant strain into the
   * Voronoi cell. So the traction (stress at the natural borders) also must be
   * constant. Attention: this method has some blind points, which can be fixed
   * whith a best algorithm (I don't have the time right now): 1 - It doesn't
   * recognizes when the line load is just tangent to the Voronoi cell or it cuts
   * it; 2 - It ignores when there is just one Voronoi vertice into a BarCell line
   * load. In other words, this method only works when there is two Voronoi
   * vertices over a line load.
   */
  /*
   * @SuppressWarnings("unchecked") public void improveScniNaturalBorder() {
   * ArrayList<Element> natElm =
   * this.getMfreeBoundaryElementsList(NATURAL_BOUNDARIES); ArrayList<MfreeNode>
   * mfNodes = this.getMfreeNodesList(); ArrayList<ElementLineLoad> elementLoads =
   * new ArrayList<ElementLineLoad>(); ArrayList<Integer> intOrders = new
   * ArrayList<Integer>(); FemLoading load = this.getLoadingList().get(0);
   * 
   * for (int j = 0; j < mfNodes.size(); ++j) { for (int i = 0; i < natElm.size();
   * ++i) { if (natElm.get(i).getShape() instanceof L1) { break; } BarCell elm =
   * (BarCell) natElm.get(i); ElementNode n1 = elm.getIncidence().get(0);
   * ElementNode n2 = elm.getIncidence().get(elm.getIncidence().size() - 1);
   * Segment seg = new Segment(n1, n2);
   * 
   * Shape shapeFem = elm.getShape(); double length = elm.getLength(); double jac
   * = 2.0 / length;
   * 
   * int nod = elm.getShape().getNumberOfNodes(); int d =
   * elm.getGlobalAnalysisModel().getDominion(); IMatrix prescribedT = new
   * IMatrix(nod, d); for (int dir = 0; dir < d; ++dir) { for (int node = 0; node
   * < nod; ++node) { Node n = elm.getNode(node).getNode();
   * prescribedT.addElement(node, dir,
   * n.getNodeValues(Node.PRE_DUAL_VARIABLE).getDoublePointValue(dir)); } }
   * 
   * List<IPoint3d> vorVertices = (List<IPoint3d>) mfNodes.get(j).getNodeValues()
   * .get(MfreeNode.VORONOIVERTICES); ArrayList<IPoint3d> vertices = new
   * ArrayList<IPoint3d>(); IPoint3d v = new IPoint3d(); for (int k = 0; k <
   * vorVertices.size(); ++k) { v = vorVertices.get(k); if (seg.between(v)) {
   * vertices.add(v); } }
   * 
   * if (vertices.size() == 2) {
   * 
   * intOrders.add(elm.getIntegrationOrder()[0]);
   * 
   * IPoint3d v1 = vertices.get(0); IPoint3d v2 = vertices.get(1);
   * 
   * double[] naturalCoords1 = new double[1]; double[] naturalCoords2 = new
   * double[1]; double[] naturalCoords3 = new double[1]; naturalCoords1[0] =
   * (v1.distance(n1.getNode().getPoint()) - length * 0.5) * jac;
   * naturalCoords2[0] = (v2.distance(n1.getNode().getPoint()) - length * 0.5) *
   * jac; naturalCoords3[0] = (naturalCoords1[0] + naturalCoords2[0]) * 0.5;
   * 
   * IVector shapeFunction1 = shapeFem.getShapeFunction(naturalCoords1, null);
   * IVector shapeFunction2 = shapeFem.getShapeFunction(naturalCoords2, null);
   * 
   * IVector shapeFunction3 = shapeFem.getShapeFunction(naturalCoords3, null);
   * 
   * IVector force1 = new IVector(d); IVector force2 = new IVector(d); IVector
   * force3 = new IVector(d);
   * 
   * force1.mult(shapeFunction1, prescribedT); force2.mult(shapeFunction2,
   * prescribedT); force3.mult(shapeFunction3, prescribedT);
   * 
   * IVector force = new IVector(d); force.setElement(0, (force1.getElement(0) +
   * force2.getElement(0)) * 0.5); force.setElement(1, (force1.getElement(1) +
   * force2.getElement(1)) * 0.5);
   * 
   * PointLoad ptLoad1 = new PointLoad(); PointLoad ptLoad2 = new PointLoad();
   * ptLoad1.setCoord(v1); ptLoad2.setCoord(v2);
   * 
   * DoublePointValues dpv1 = new DoublePointValues();
   * dpv1.addPointValue(force.getElement(0));
   * dpv1.addPointValue(force.getElement(1));
   * 
   * DoublePointValues dpv2 = new DoublePointValues();
   * dpv2.addPointValue(force.getElement(0));
   * dpv2.addPointValue(force.getElement(1));
   * 
   * ptLoad1.setLoad(dpv1); ptLoad2.setLoad(dpv2);
   * 
   * ElementLineLoad elmLoad = new ElementLineLoad(); elmLoad.add(ptLoad1);
   * elmLoad.add(ptLoad2);
   * 
   * elementLoads.add(elmLoad); } else if (!(vertices.isEmpty()) &&
   * vertices.size() != 1) { System.out.println(
   * "*** ERRO: Número de vértices de Voronoi por elemento de borda natural não previsto: "
   * + vertices.size()); } } }
   * 
   * boolean pontual = false; boolean linear = false; for (int i = 0; i <
   * natElm.size(); ++i) { if ((natElm.get(i).getShape() instanceof L1)) { pontual
   * = true; } else { linear = true; } }
   * 
   * if (!pontual && linear) {
   * this.getMfreeBoundaryElementsList(NATURAL_BOUNDARIES).clear();
   * this.getMfreeBoundaryNodesList(NATURAL_BOUNDARIES).clear();
   * load.getElmLineLoads().clear();
   * 
   * for (int i = 0; i < elementLoads.size(); ++i) { ElementLineLoad elmLoad =
   * elementLoads.get(i); elmLoad.initShape(); Element elm =
   * addMfreeBoundaryElement(elmLoad.toElementValue(), "Nat " + i, false,
   * intOrders.get(i)); load.addLineLoad(elm, elmLoad); } } else if (pontual &&
   * linear) { System.out.println(
   * "*** ERRO: O sistema ainda não suporta cargas pontuais misturadas com cargas linearmente distribu�das."
   * ); } }
   */

  /**
   * Returns this Model's Nodes list.
   * 
   * @return This Model's Nodes list.
   */
  /*
   * public ArrayList<IgaControlPoint> getControlPointsList() { return
   * (igaControlPoints); }
   */

  public FemValues getRestraints(String a) {
    FemValues restraint;
    ListIterator<FemValues> lcs = restraints.listIterator();
    while (lcs.hasNext()) {
      restraint = lcs.next();
      if (restraint.getLabel().equals(a)) {
        return (restraint);
      }
    }
    return (null);
  }

  public int getpRefinament() {
    return pRefinament;
  }

  public void setpRefinament(int pRefinament) {
    this.pRefinament = pRefinament;
  }

}
