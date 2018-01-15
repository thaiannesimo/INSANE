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

package br.ufmg.dees.insane.model.xfemmodel.integrationrule;

import br.ufmg.dees.insane.model.femmodel.shape.L2;
import br.ufmg.dees.insane.model.femmodel.shape.NcsTriangular;
import br.ufmg.dees.insane.model.femmodel.shape.NcsUnidimensional;
import br.ufmg.dees.insane.model.femmodel.shape.T3;
import br.ufmg.dees.insane.model.xfemmodel.enrichmentitem.CrackTip;
import br.ufmg.dees.insane.model.xfemmodel.enrichmentitem.EnrichmentItem;
import br.ufmg.dees.insane.model.xfemmodel.xfemelement.XfemElement;
import br.ufmg.dees.insane.model.xfemmodel.xfemelement.XfemTriangular;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.numericalintegration.AreaGaussPoint;
import br.ufmg.dees.insane.util.numericalintegration.GaussPoint;
import br.ufmg.dees.insane.util.numericalintegration.IntegrationPoint;
import br.ufmg.dees.insane.util.xfem.Segment;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;

/**
 * SplitGaussLegendreQuadrature.
 * @author Kelson Wolff
 */
public class SplitGaussLegendreQuadrature extends IntegrationRule {

  private static final long serialVersionUID = 1L;

  private int numberOfIntegrationPointsOn2dDomain;
  private int numberOfIntegrationPointsOn1dDomain;
  // private int numberOfIntegrationPointsOn1dDomainFor1dComputations;
  private int numberOfIntegrationPointsOn1dDomainFor2dComputations;
  private Map<String, List<IPoint3d>> integrationPointsListOn2dDomain;
  private Map<String, List<IPoint3d>> integrationPointsListOn2dDomainAboveCrack;
  private Map<String, List<IPoint3d>> integrationPointsListOn2dDomainBelowCrack;
  private List<IPoint3d> integrationPointsListOn1dDomain;
  // private List<IPoint3d> integrationPointsListOn1dDomainFor1dComputations;
  private List<IPoint3d> integrationPointsListOn1dDomainFor2dComputations;
  private Map<String, List<Double>> weightListOn2dDomain;
  private Map<String, List<Double>> weightListOn2dDomainAboveCrack;
  private Map<String, List<Double>> weightListOn2dDomainBelowCrack;
  private List<Double> weightListOn1dDomain;
  // private List<Double> weightListOn1dDomainFor1dComputations;
  private List<Double> weightListOn1dDomainFor2dComputations;
  private boolean computedNewGaussPointOn2dDomain;

  /**
   * Constructor.
   */
  public SplitGaussLegendreQuadrature() {
    super();
    // TODO Auto-generated constructor stub
    this.numberOfIntegrationPointsOn2dDomain = 0;
    this.numberOfIntegrationPointsOn1dDomain = 0;
    // this.numberOfIntegrationPointsOn1dDomainFor1dComputations = 0;
    this.numberOfIntegrationPointsOn1dDomainFor2dComputations = 0;
    this.integrationPointsListOn2dDomain = new HashMap<String, List<IPoint3d>>();
    this.integrationPointsListOn2dDomainAboveCrack = new HashMap<String, List<IPoint3d>>();
    this.integrationPointsListOn2dDomainBelowCrack = new HashMap<String, List<IPoint3d>>();
    this.integrationPointsListOn1dDomain = new ArrayList<IPoint3d>();
    // this.integrationPointsListOn1dDomainFor1dComputations = new
    // ArrayList<IPoint3d>();
    this.integrationPointsListOn1dDomainFor2dComputations = new ArrayList<IPoint3d>();
    this.weightListOn2dDomain = new HashMap<String, List<Double>>();
    this.weightListOn2dDomainAboveCrack = new HashMap<String, List<Double>>();
    this.weightListOn2dDomainBelowCrack = new HashMap<String, List<Double>>();
    this.weightListOn1dDomain = new ArrayList<Double>();
    // this.weightListOn1dDomainFor1dComputations = new ArrayList<Double>();
    this.weightListOn1dDomainFor2dComputations = new ArrayList<Double>();
    this.computedNewGaussPointOn2dDomain = false;
  }

  @Override
  public void setUpIntegrationPoints(XfemElement e, int nPoints) {
    // TODO Auto-generated method stub
    if (e.isCohesiveCrackSplited() || e.isPartitioned()) {
      this.setUpPointsOn2dDomain(e, nPoints);
      this.setUpPointsOn1dDomainFor2dComputations(e, 2);
    } else if ((e.isCohesiveCrackOnEdge() || e.isCohesiveCrackOnNode()) && !e.isPartitioned()) {
      this.setUpPointsOn1dDomainFor2dComputations(e, 2);
    }

  }

  /**
   * setUpPointsOn1dDomainFor1dComputations.
   * @param e element
   * @param nPoints n points.
   */
  public void setUpPointsOn1dDomainFor1dComputations(XfemElement e, int nPoints) {

  }

  /**
   * setUpPointsOn1dDomainFor2dComputations.
   * @param e element
   * @param nPoints n points.
   */
  public void setUpPointsOn1dDomainFor2dComputations(XfemElement e, int nPoints) {
    // get the crack segment defined in the global coordinate system
    Segment tipSeg = null;
    IPoint3d firstCrackGlobalPoint = null;
    IPoint3d secondCrackGlobalPoint = null;
    ListIterator<EnrichmentItem> enrItems = e.getEnrichmentItemList().listIterator();
    while (enrItems.hasNext()) {
      EnrichmentItem enrItem = (EnrichmentItem) enrItems.next();
      if (enrItem instanceof CrackTip) {
        tipSeg = ((CrackTip) enrItem).getTipSegment();
      }
    }

    if (e instanceof XfemTriangular) {
      firstCrackGlobalPoint = tipSeg.getFirstPoint();
      secondCrackGlobalPoint = tipSeg.getSecondPoint();
    } else {
      // needs further implementation for other elements
    }

    IMatrix crackCoords = new IMatrix(2, 2);
    crackCoords.setElement(0, 0, firstCrackGlobalPoint.getX()); // coord. of first crack's point
    crackCoords.setElement(0, 1, firstCrackGlobalPoint.getY());

    crackCoords.setElement(1, 0, secondCrackGlobalPoint.getX()); // coord. of second crack's point
    crackCoords.setElement(1, 1, secondCrackGlobalPoint.getY());

    List<IPoint3d> newIntegrationPoints = new ArrayList<IPoint3d>();
    List<Double> newWeightArray = new ArrayList<Double>();

    // get the gauss point coordinates for a line integral defined in global coordinate system
    IntegrationPoint standardQuad = new GaussPoint();

    List<Double> gpCoordArray = new ArrayList<Double>(); // array containing the coordinates of the Gauss points
    List<Double> gpWeightArray = new ArrayList<Double>(); // array containing the weights of the Gauss points
    for (int i = 0; i < nPoints; i++) {
      double gpCoord = standardQuad.getCoord(nPoints - 1, i);
      gpCoordArray.add(gpCoord);
      double gpWeight = standardQuad.getWeight(nPoints - 1, i);
      gpWeightArray.add(gpWeight);
    }

    NcsUnidimensional feInterpol = new L2();

    for (int i = 0; i < gpCoordArray.size(); i++) {
      // transform this Gauss point to the global coord : \sum{N_i*x_i}
      double[] gpCoords = new double[1];
      gpCoords[0] = gpCoordArray.get(i);
      IVector ni = feInterpol.getShapeFunction(gpCoords, null);

      double xAux = 0.0;
      double yAux = 0.0;

      for (int k = 0; k < 2; k++) {
        double xCrackCoord = crackCoords.getElement(k, 0);
        double yCrackCoord = crackCoords.getElement(k, 1);
        xAux += ni.getElement(k) * xCrackCoord;
        yAux += ni.getElement(k) * yCrackCoord;
      }
      // transform the GP in global coords to local coords of parent plane (2D) element
      IPoint3d newGlobalIntegrationPoint = new IPoint3d(xAux, yAux);
      IPoint3d newLocalIntegrationPoint = null;
      if (e instanceof XfemTriangular) {
        newLocalIntegrationPoint = e.cartesianCoordsToNaturalCoords(newGlobalIntegrationPoint);
      } else {
        // needs further implementation for other elements
      }

      double jac = 0.5 * firstCrackGlobalPoint.distance(secondCrackGlobalPoint);
      double newWeight = jac * gpWeightArray.get(i);

      newIntegrationPoints.add(newLocalIntegrationPoint);
      newWeightArray.add(newWeight);
    }
    this.integrationPointsListOn1dDomainFor2dComputations.addAll(newIntegrationPoints);
    this.weightListOn1dDomainFor2dComputations.addAll(newWeightArray);
    this.numberOfIntegrationPointsOn1dDomainFor2dComputations = this.integrationPointsListOn1dDomainFor2dComputations.size();
  }

  /**
   * setUpPointsOn1dDomain.
   * @param e element
   * @param nPoints n points.
   */
  public void setUpPointsOn1dDomain(XfemElement e, int nPoints) {
    // get the crack segment defined in the global coordinate system
    Segment tipSeg = null;
    IPoint3d firstGlobalPoint = null;
    IPoint3d secondGlobalPoint = null;
    ListIterator<EnrichmentItem> enrItems = e.getEnrichmentItemList().listIterator();
    while (enrItems.hasNext()) {
      EnrichmentItem enrItem = (EnrichmentItem) enrItems.next();
      if (enrItem instanceof CrackTip) {
        tipSeg = ((CrackTip) enrItem).getTipSegment();
      }
    }

    // Modifies the coordinate system of crack segment from global to local
    // system of parent triangular element.
    List<IPoint3d> localCrackPoints = new ArrayList<IPoint3d>();
    if (e instanceof XfemTriangular) {
      firstGlobalPoint = tipSeg.getFirstPoint();
      secondGlobalPoint = tipSeg.getSecondPoint();
      IPoint3d firstLocalPoint = e.cartesianCoordsToNaturalCoords(firstGlobalPoint);
      IPoint3d secondLocalPoint = e.cartesianCoordsToNaturalCoords(secondGlobalPoint);
      localCrackPoints.add(firstLocalPoint);
      localCrackPoints.add(secondLocalPoint);
    } else {
      // needs further implementation for other elements
    }

    // get Gauss points for crack segment
    IntegrationPoint standardQuad = new GaussPoint();

    List<Double> coordArray = new ArrayList<Double>(); // array containing the coordinates of the Gauss points
    List<Double> weight = new ArrayList<Double>(); // array containing the weights of the Gauss points
    for (int i = 0; i < nPoints; i++) {
      double x = standardQuad.getCoord(nPoints - 1, i);
      coordArray.add(x);
      double w = standardQuad.getWeight(nPoints - 1, i);
      weight.add(w);
    }

    // initialization ...
    List<IPoint3d> integrationPointVector = new ArrayList<IPoint3d>();
    List<Double> weightArray = new ArrayList<Double>();
    NcsUnidimensional feInterpol = new L2();

    // ********************************************************************************
    // ****** GET THE CRACK COORDS ******
    // ********************************************************************************

    IMatrix coord = new IMatrix(2, 2);
    coord.setElement(0, 0, localCrackPoints.get(0).getX()); // coord. of first crack's point
    coord.setElement(0, 1, localCrackPoints.get(0).getY());

    coord.setElement(1, 0, localCrackPoints.get(1).getX()); // coord. of second crack's point
    coord.setElement(1, 1, localCrackPoints.get(1).getY());

    // ********************************************************************************
    // ****** LOOP ON GAUSS POINTS OF CRACK SEGMENT ******
    // ********************************************************************************
    for (int i = 0; i < coordArray.size(); i++) {
      // transform this Gauss point to the global coord : \sum{N_i*x_i}
      double[] coords = new double[1];
      coords[0] = coordArray.get(i);
      IVector temp = feInterpol.getShapeFunction(coords, null);

      double xAux = 0.0;
      double yAux = 0.0;

      for (int k = 0; k < 2; k++) {
        double x = coord.getElement(k, 0);
        double y = coord.getElement(k, 1);
        xAux += temp.getElement(k) * x;
        yAux += temp.getElement(k) * y;
      }
      IPoint3d newIntPoint = new IPoint3d(xAux, yAux);

      double jac = 0.5 * firstGlobalPoint.distance(secondGlobalPoint);
      double newWeight = jac * weight.get(i);

      integrationPointVector.add(newIntPoint);
      weightArray.add(newWeight);
    }

    this.integrationPointsListOn1dDomain.addAll(integrationPointVector);
    this.weightListOn1dDomain.addAll(weightArray);
    this.numberOfIntegrationPointsOn1dDomain = this.integrationPointsListOn1dDomain.size();
  }

  /**
   * Computes the Gauss points for provided XFEMElement e (splited by a crack on 2D domain) using the triangular
   * sub-elements got from class Partitioning2D.
   * @param e The provided XFEMElement.
   * @param nPoints The number of integration points for provided XFEMElement e.
   */
  public void setUpPointsOn2dDomain(XfemElement e, int nPoints) {
    // get the subtriangles defined in the global coordinate system
    Map<String, List<List<IPoint3d>>> globalSubTri = e.partitionMySelfInGlobalCoords();
    if (!globalSubTri.isEmpty()) {
      this.setComputedNewGaussPointOn2dDomain(true);
      // Modifies the coordinate system of subtriangles from global to
      // local system of parent triangular element.
      List<List<IPoint3d>> localSubTriAbove = new ArrayList<List<IPoint3d>>();
      List<List<IPoint3d>> localSubTriBelow = new ArrayList<List<IPoint3d>>();
      if (e instanceof XfemTriangular) {
        ListIterator<List<IPoint3d>> gSubTriAbove = globalSubTri.get("SubTrianglesCoordsAbove").listIterator();
        while (gSubTriAbove.hasNext()) {
          List<IPoint3d> ndsGSubTri = gSubTriAbove.next();
          List<IPoint3d> ndsLSubTri = new ArrayList<IPoint3d>();
          ListIterator<IPoint3d> ndGSubTri = ndsGSubTri.listIterator();
          while (ndGSubTri.hasNext()) {
            IPoint3d ndG = (IPoint3d) ndGSubTri.next();
            IPoint3d ndL = e.cartesianCoordsToNaturalCoords(ndG);
            ndsLSubTri.add(ndL);
          }
          localSubTriAbove.add(ndsLSubTri);
        }

        ListIterator<List<IPoint3d>> gSubTriBelow = globalSubTri.get("SubTrianglesCoordsBelow").listIterator();
        while (gSubTriBelow.hasNext()) {
          List<IPoint3d> ndsGSubTri = gSubTriBelow.next();
          List<IPoint3d> ndsLSubTri = new ArrayList<IPoint3d>();
          ListIterator<IPoint3d> ndGSubTri = ndsGSubTri.listIterator();
          while (ndGSubTri.hasNext()) {
            IPoint3d ndG = (IPoint3d) ndGSubTri.next();
            IPoint3d ndL = e.cartesianCoordsToNaturalCoords(ndG);
            ndsLSubTri.add(ndL);
          }
          localSubTriBelow.add(ndsLSubTri);
        }
      } else {
        // needs further implementation for other elements
      }

      // get Gauss points for each sub-triangles
      IntegrationPoint standardQuad = new AreaGaussPoint();

      List<IPoint3d> coordArray = new ArrayList<IPoint3d>(); // array containing the coordinates of the Gauss points
      List<Double> weight = new ArrayList<Double>(); // array containing the weights of the Gauss points
      for (int i = 0; i < nPoints; i++) {
        double x = standardQuad.getCoord(nPoints - 1, 3 * i);
        double y = standardQuad.getCoord(nPoints - 1, (3 * i) + 1);
        double z = standardQuad.getCoord(nPoints - 1, (3 * i) + 2);
        IPoint3d stdGp = new IPoint3d(x, y, z);
        coordArray.add(stdGp);

        double w = standardQuad.getWeight(nPoints - 1, i);
        weight.add(w);
      }

      // initialization ...
      List<IPoint3d> integrationPointAboveVector = new ArrayList<IPoint3d>();
      List<Double> weightAboveArray = new ArrayList<Double>();
      List<IPoint3d> integrationPointBelowVector = new ArrayList<IPoint3d>();
      List<Double> weightBelowArray = new ArrayList<Double>();
      NcsTriangular feInterpol = new T3();

      // ********************************************************************************
      // ****** LOOP ON SUB-TRIANGLES ******
      // ********************************************************************************
      for (int j = 0; j < localSubTriAbove.size(); j++) {
        IMatrix coord = new IMatrix(3, 2);
        coord.setElement(0, 0, localSubTriAbove.get(j).get(0).getX()); // coord. of first vertex
        coord.setElement(0, 1, localSubTriAbove.get(j).get(0).getY());

        coord.setElement(1, 0, localSubTriAbove.get(j).get(1).getX()); // coord. of second vertex
        coord.setElement(1, 1, localSubTriAbove.get(j).get(1).getY());

        coord.setElement(2, 0, localSubTriAbove.get(j).get(2).getX()); // coord. of third vertex
        coord.setElement(2, 1, localSubTriAbove.get(j).get(2).getY());

        // compute area of sub-triangle
        IMatrix areaSub = new IMatrix(3, 3);
        for (int a = 0; a < 3; a++) {
          for (int b = 0; b < 2; b++) {
            areaSub.setElement(a, b, coord.getElement(a, b));
          }
        }
        areaSub.setElement(0, 2, 1.0);
        areaSub.setElement(1, 2, 1.0);
        areaSub.setElement(2, 2, 1.0);
        double area = 0.5 * areaSub.determinantLu(); // area of
        // subtriangle

        // ********************************************************************************
        // ****** LOOP ON GAUSS POINTS OF EACH SUB-TRIANGLE ******
        // ********************************************************************************
        for (int i = 0; i < coordArray.size(); i++) {
          // transform this Gauss point to the global coord :
          // \sum{N_i*x_i}
          double[] coords = new double[3];
          coords[0] = coordArray.get(i).getX();
          coords[1] = coordArray.get(i).getY();
          coords[2] = coordArray.get(i).getZ();
          IVector temp = feInterpol.getShapeFunction(coords, null);

          double xAux = 0.0;
          double yAux = 0.0;

          for (int k = 0; k < 3; k++) {
            double x = coord.getElement(k, 0);
            double y = coord.getElement(k, 1);
            xAux += temp.getElement(k) * x;
            yAux += temp.getElement(k) * y;
          }
          IPoint3d newIntPoint = new IPoint3d(xAux, yAux);

          double newWeight = 2.0 * weight.get(i) * area; // !!! 2.0 *

          integrationPointAboveVector.add(newIntPoint);
          weightAboveArray.add(newWeight);
        }
      }
      this.integrationPointsListOn2dDomain.put("IPsAboveCrack", integrationPointAboveVector);
      this.integrationPointsListOn2dDomainAboveCrack.put("IPsAboveCrack", integrationPointAboveVector);
      this.weightListOn2dDomain.put("IPsWeightAbove", weightAboveArray);
      this.weightListOn2dDomainAboveCrack.put("IPsWeightAbove", weightAboveArray);

      for (int j = 0; j < localSubTriBelow.size(); j++) {
        IMatrix coord = new IMatrix(3, 2);
        coord.setElement(0, 0, localSubTriBelow.get(j).get(0).getX()); // coord. of first vertex
        coord.setElement(0, 1, localSubTriBelow.get(j).get(0).getY());

        coord.setElement(1, 0, localSubTriBelow.get(j).get(1).getX()); // coord. of second vertex
        coord.setElement(1, 1, localSubTriBelow.get(j).get(1).getY());

        coord.setElement(2, 0, localSubTriBelow.get(j).get(2).getX()); // coord. of third vertex
        coord.setElement(2, 1, localSubTriBelow.get(j).get(2).getY());

        // compute area of sub-triangle
        IMatrix areaSub = new IMatrix(3, 3);
        for (int a = 0; a < 3; a++) {
          for (int b = 0; b < 2; b++) {
            areaSub.setElement(a, b, coord.getElement(a, b));
          }
        }
        areaSub.setElement(0, 2, 1.0);
        areaSub.setElement(1, 2, 1.0);
        areaSub.setElement(2, 2, 1.0);
        double area = 0.5 * areaSub.determinantLu(); // area of subtriangle

        // ********************************************************************************
        // ****** LOOP ON GAUSS POINTS OF EACH SUB-TRIANGLE ******
        // ********************************************************************************
        for (int i = 0; i < coordArray.size(); i++) {
          // transform this Gauss point to the global coord :
          // \sum{N_i*x_i}
          double[] coords = new double[3];
          coords[0] = coordArray.get(i).getX();
          coords[1] = coordArray.get(i).getY();
          coords[2] = coordArray.get(i).getZ();
          IVector temp = feInterpol.getShapeFunction(coords, null);

          double xAux = 0.0;
          double yAux = 0.0;

          for (int k = 0; k < 3; k++) {
            double x = coord.getElement(k, 0);
            double y = coord.getElement(k, 1);
            xAux += temp.getElement(k) * x;
            yAux += temp.getElement(k) * y;
          }
          IPoint3d newIntPoint = new IPoint3d(xAux, yAux);

          double newWeight = 2.0 * weight.get(i) * area; // !!! 2.0 *

          integrationPointBelowVector.add(newIntPoint);
          weightBelowArray.add(newWeight);
        }
      }
      this.integrationPointsListOn2dDomain.put("IPsBelowCrack", integrationPointBelowVector);
      this.integrationPointsListOn2dDomainBelowCrack.put("IPsBelowCrack", integrationPointBelowVector);
      this.weightListOn2dDomain.put("IPsWeightBelow", weightBelowArray);
      this.weightListOn2dDomainBelowCrack.put("IPsWeightBelow", weightBelowArray);

      this.numberOfIntegrationPointsOn2dDomain = this.integrationPointsListOn2dDomain.get("IPsAboveCrack").size() + this.integrationPointsListOn2dDomain.get("IPsBelowCrack").size();
    } else {
      this.setComputedNewGaussPointOn2dDomain(false);
    }
  }

  /**
   * setUpPointsOn3dDomain.
   * @param e element
   * @param nPoints n points.
   */
  public void setUpPointsOn3dDomain(XfemElement e, int nPoints) {

  }

  /**
   * getIntegrationPointsListOn2dDomain.
   * @return map.
   */
  public Map<String, List<IPoint3d>> getIntegrationPointsListOn2dDomain() {
    return this.integrationPointsListOn2dDomain;
  }

  /**
   * getWeightListOn2dDomain.
   * @return map.
   */
  public Map<String, List<Double>> getWeightListOn2dDomain() {
    return this.weightListOn2dDomain;
  }

  /**
   * Returns number of integration points.
   * @return number of integration points
   */
  public int getNumberOfIntegrationPointsOn2dDomain() {
    return this.numberOfIntegrationPointsOn2dDomain;
  }

  /**
   * getIntegrationPointsListOn1dDomain.
   * @return integration points
   */
  public List<IPoint3d> getIntegrationPointsListOn1dDomain() {
    return this.integrationPointsListOn1dDomain;
  }

  /**
   * getWeightListOn1dDomain.
   * @return weight
   */
  public List<Double> getWeightListOn1dDomain() {
    return this.weightListOn1dDomain;
  }

  /**
   * getNumberOfIntegrationPointsOn1dDomain.
   * @return integration point
   */
  public int getNumberOfIntegrationPointsOn1dDomain() {
    return this.numberOfIntegrationPointsOn1dDomain;
  }

  /**
   * getIntegrationPointsListOn1dDomainFor2dComputations.
   * @return the integrationPointsListOn1dDomainFor2dComputations
   */
  public List<IPoint3d> getIntegrationPointsListOn1dDomainFor2dComputations() {
    return integrationPointsListOn1dDomainFor2dComputations;
  }

  /**
   * getNumberOfIntegrationPointsOn1dDomainFor2dComputations.
   * @return the numberOfIntegrationPointsOn1dDomainFor2dComputations
   */
  public int getNumberOfIntegrationPointsOn1dDomainFor2dComputations() {
    return numberOfIntegrationPointsOn1dDomainFor2dComputations;
  }

  /**
   * getWeightListOn1dDomainFor2dComputations.
   * @return the weightListOn1dDomainFor2dComputations
   */
  public List<Double> getWeightListOn1dDomainFor2dComputations() {
    return weightListOn1dDomainFor2dComputations;
  }

  /**
   * getIntegrationPointsListOn2dDomainAboveCrack.
   * @return the integrationPointsListOn2dDomainAboveCrack
   */
  public Map<String, List<IPoint3d>> getIntegrationPointsListOn2dDomainAboveCrack() {
    return integrationPointsListOn2dDomainAboveCrack;
  }

  /**
   * setIntegrationPointsListOn2dDomainAboveCrack.
   * @param integrationPointsListOn2dDomainAboveCrack the integrationPointsListOn2dDomainAboveCrack to set
   */
  public void setIntegrationPointsListOn2dDomainAboveCrack(Map<String, List<IPoint3d>> integrationPointsListOn2dDomainAboveCrack) {
    this.integrationPointsListOn2dDomainAboveCrack = integrationPointsListOn2dDomainAboveCrack;
  }

  /**
   * getIntegrationPointsListOn2dDomainBelowCrack.
   * @return the integrationPointsListOn2dDomainBelowCrack
   */
  public Map<String, List<IPoint3d>> getIntegrationPointsListOn2dDomainBelowCrack() {
    return integrationPointsListOn2dDomainBelowCrack;
  }

  /**
   * setIntegrationPointsListOn2dDomainBelowCrack.
   * @param integrationPointsListOn2dDomainBelowCrack the integrationPointsListOn2dDomainBelowCrack to set
   */
  public void setIntegrationPointsListOn2dDomainBelowCrack(Map<String, List<IPoint3d>> integrationPointsListOn2dDomainBelowCrack) {
    this.integrationPointsListOn2dDomainBelowCrack = integrationPointsListOn2dDomainBelowCrack;
  }

  /**
   * getWeightListOn2dDomainAboveCrack.
   * @return the weightListOn2dDomainAboveCrack
   */
  public Map<String, List<Double>> getWeightListOn2dDomainAboveCrack() {
    return weightListOn2dDomainAboveCrack;
  }

  /**
   * setWeightListOn2dDomainAboveCrack.
   * @param weightListOn2dDomainAboveCrack the weightListOn2dDomainAboveCrack to set
   */
  public void setWeightListOn2dDomainAboveCrack(Map<String, List<Double>> weightListOn2dDomainAboveCrack) {
    this.weightListOn2dDomainAboveCrack = weightListOn2dDomainAboveCrack;
  }

  /**
   * getWeightListOn2dDomainBelowCrack.
   * @return the weightListOn2dDomainBelowCrack
   */
  public Map<String, List<Double>> getWeightListOn2dDomainBelowCrack() {
    return weightListOn2dDomainBelowCrack;
  }

  /**
   * setWeightListOn2dDomainBelowCrack.
   * @param weightListOn2dDomainBelowCrack the weightListOn2dDomainBelowCrack to set
   */
  public void setWeightListOn2dDomainBelowCrack(Map<String, List<Double>> weightListOn2dDomainBelowCrack) {
    this.weightListOn2dDomainBelowCrack = weightListOn2dDomainBelowCrack;
  }

  /**
   * isComputedNewGaussPointOn2dDomain.
   * @return the computedNewGaussPoint
   */
  public boolean isComputedNewGaussPointOn2dDomain() {
    return computedNewGaussPointOn2dDomain;
  }

  /**
   * setComputedNewGaussPointOn2dDomain.
   * @param computedNewGaussPoint the computedNewGaussPoint to set
   */
  public void setComputedNewGaussPointOn2dDomain(boolean computedNewGaussPoint) {
    this.computedNewGaussPointOn2dDomain = computedNewGaussPoint;
  }

}