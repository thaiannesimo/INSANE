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

package br.ufmg.dees.insane.model.gfemmodel.enrichmenttype;

import java.util.ArrayList;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.DiscontinuityByGfem;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElementDiscreteCrack;
import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.PointValues;

/**
 * A class representing an enrichment function of the discontinuity type.
 * 
 * @author Thaianne Oliveira, Felício Barros
 * @since August 2017
 * @see GUPTA; V.; DUARTE, C. A.; BABUSKA, I.; BANERJEE, U. A stable and
 *      optimally convergent generalized FEM (SGFEM) for linear elastic fracture
 *      mechanics. Computer Methods in Applied Mechanics and Engineering 266, p.
 *      23-39, 2013.
 */

public class LinearDiscontinuousEnrichment extends EnrichmentType {

  /** The label of this Enrichment. */
  private String label;

  /** The discontinuity represented by this discontinuous enrichment. */

  private DiscontinuityByGfem discontinuity;
  private String discontinuityType;
  
  /**
   * String that identifies the discontinuity that belongs to
   * StableDiscontinuousEnrichment
   */
  private String discontinuityLabel;

  /**
   * ArrayLists containing lists of crack first and last points
   */

  private ArrayList<IPoint3d> listOfFirstPoints = new ArrayList<IPoint3d>();
  private ArrayList<IPoint3d> listOfLastPoints = new ArrayList<IPoint3d>();

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element element) {

    ArrayList<Double> multipliers = new ArrayList<Double>();

    double xI = currentNode.getX();
    double yI = currentNode.getY();
    double x = naturalCoordsInGlobalCoords.getVector()[0];
    double y = naturalCoordsInGlobalCoords.getVector()[1];

    PointValues scf = currentNode.getNode().getNodeValues("SCALING_FACTOR");
    double h = scf.getDoublePointValue(0);

    double abxac = this.locateIntegPoint(element, naturalCoordsInGlobalCoords, currentNode);

    if (discontinuity.isCrackOnEdgeAndElementsOnRight()) {
      if (abxac < 0) { // On the right of the vector ab.
        multipliers.add(1.0);
        multipliers.add((x - xI) / h);
        multipliers.add((y - yI) / h);
      } else { // On the left or on the vector ab.
        multipliers.add(0.0);
        multipliers.add(0.0);
        multipliers.add(0.0);
      }
    } else {
      if (abxac <= 0) { // On the right of the vector ab.
        multipliers.add(1.0);
        multipliers.add((x - xI) / h);
        multipliers.add((y - yI) / h);
      } else { // On the left or on the vector ab.
        multipliers.add(0.0);
        multipliers.add(0.0);
        multipliers.add(0.0);
      }
    }

    // all nodal dofs have the same multiplier, then:

    ArrayList<ArrayList<Double>> generalMul = new ArrayList<ArrayList<Double>>();

    int originalDofs = currentNode.getNumberOfOnlyFemDofs();

    for (int i = 0; i < originalDofs; i++) {
      generalMul.add(multipliers);
    }

    return generalMul;

  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element localElement) {
    ArrayList<Double> xDerivedMult = new ArrayList<Double>();

    PointValues scf = currentNode.getNode().getNodeValues("SCALING_FACTOR");
    double h = scf.getDoublePointValue(0);

    double abxac = this.locateIntegPoint(localElement, naturalCoordsInGlobalCoords, currentNode);
    if (discontinuity.isCrackOnEdgeAndElementsOnRight()) {
      if (abxac < 0) { // On the right of the vector ab.
        xDerivedMult.add(0.0);
        xDerivedMult.add(1 / h);
        xDerivedMult.add(0.0);
      } else { // On the left or on the vector ab.
        xDerivedMult.add(0.0);
        xDerivedMult.add(0.0);
        xDerivedMult.add(0.0);
      }
    } else {
      if (abxac <= 0) { // On the right of the vector ab.
        xDerivedMult.add(0.0);
        xDerivedMult.add(1 / h);
        xDerivedMult.add(0.0);
      } else { // On the left or on the vector ab.
        xDerivedMult.add(0.0);
        xDerivedMult.add(0.0);
        xDerivedMult.add(0.0);
      }
    }

    // all nodal dofs have the same multiplier, then:

    ArrayList<ArrayList<Double>> generalXDerivedMult = new ArrayList<ArrayList<Double>>();

    int originalDofs = currentNode.getNumberOfOnlyFemDofs();

    for (int i = 0; i < originalDofs; i++) {
      generalXDerivedMult.add(xDerivedMult);
    }

    return generalXDerivedMult;
  }

  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element localElement) {
    ArrayList<Double> yDerivedMult = new ArrayList<Double>();

    PointValues scf = currentNode.getNode().getNodeValues("SCALING_FACTOR");
    double h = scf.getDoublePointValue(0);

    double abxac = this.locateIntegPoint(localElement, naturalCoordsInGlobalCoords, currentNode);

    if (discontinuity.isCrackOnEdgeAndElementsOnRight()) {
      if (abxac < 0) { // On the right of the vector ab.
        yDerivedMult.add(0.0);
        yDerivedMult.add(0.0);
        yDerivedMult.add(1 / h);
      } else { // On the left or on the vector ab.
        yDerivedMult.add(0.0);
        yDerivedMult.add(0.0);
        yDerivedMult.add(0.0);
      }
    } else {
      if (abxac <= 0) { // On the right of the vector ab.
        yDerivedMult.add(0.0);
        yDerivedMult.add(0.0);
        yDerivedMult.add(1 / h);
      } else { // On the left or on the vector ab.
        yDerivedMult.add(0.0);
        yDerivedMult.add(0.0);
        yDerivedMult.add(0.0);
      }
    }

    // all nodal dofs have the same multiplier, then:

    ArrayList<ArrayList<Double>> generalYDerivedMult = new ArrayList<ArrayList<Double>>();

    int originalDofs = currentNode.getNumberOfOnlyFemDofs();

    for (int i = 0; i < originalDofs; i++) {
      generalYDerivedMult.add(yDerivedMult);
    }

    return generalYDerivedMult;
  }

  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element localElement) {
    ArrayList<Double> zDerivedMult = new ArrayList<Double>();

    zDerivedMult.add(0.0);
    zDerivedMult.add(0.0);
    zDerivedMult.add(0.0);

    // all nodal dofs have the same multiplier, then:

    ArrayList<ArrayList<Double>> generalZDerivedMult = new ArrayList<ArrayList<Double>>();

    int originalDofs = currentNode.getNumberOfOnlyFemDofs();

    for (int i = 0; i < originalDofs; i++) {
      generalZDerivedMult.add(zDerivedMult);
    }

    return generalZDerivedMult;
  }

  @Override
  public void setLabel(String label) {
    this.label = label;
  }

  @Override
  public String getLabel() {
    return this.label;
  }

  @Override
  public int getNumberOfParameters() {
    // TODO Auto-generated method stub
    return 0;
  }

  /**
   * 
   * @return discontinuityLabel
   */

  public String getDiscontinuityLabel() {
    return discontinuityLabel;
  }

  /**
   * @param discontinuityLabel Label of discontinuity used
   */

  public void setDiscontinuityLabel(String discontinuityLabel) {
    this.discontinuityLabel = discontinuityLabel;
  }

  @Override
  public int getAddedDofs() {
    return 3;
  }

  /**
   * @param discontinuity the discontinuity to set
   */
  public void setDiscontinuity(DiscontinuityByGfem discontinuity) {
    this.discontinuity = discontinuity;
    this.discontinuityType = "DiscontinuityByGfem";
  }
  
  @Override
  public ArrayList<Double> getJumpAtEnrichmentFunctionOnCrack(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode) {
    ArrayList<Double> enrichmentJump = new ArrayList<Double>();
    double x = naturalCoordsInGlobalCoords.getVector()[0];
    double y = naturalCoordsInGlobalCoords.getVector()[1];
    double xI = currentNode.getX();
    double yI = currentNode.getY();
    PointValues scf = currentNode.getNode().getNodeValues("SCALING_FACTOR");
    double h = scf.getDoublePointValue(0);
    enrichmentJump.add(1.0);
    enrichmentJump.add(1.0);
    enrichmentJump.add((x - xI) / h);
    enrichmentJump.add((x - xI) / h);
    enrichmentJump.add((y - yI) / h);
    enrichmentJump.add((y - yI) / h);
    enrichmentJump.trimToSize();
    return enrichmentJump;
  }

  @Override
  public boolean isThisACohesiveCrackEnrichment() {
    return true;
  }

  /**
   * This method determines the relative location between a Gauss point and the
   * crack, using cross product. Treats at most two crack segments with different
   * directions per element. Adapted from Gabriela Fonseca's implementation on
   * Humberto_GLPropagation_Bruna branch.
   * 
   * @param e                           element enriched by Heaviside functions
   * @param naturalCoordsInGlobalCoords a vector that represents the integration
   *                                    point coordinates in the global system
   * @param currentNode                 node to be enriched
   * @return finalAbxAc cross product that indicates the position of the
   *         integration point relatively to the crack.
   */

  public double locateIntegPoint(Element e, IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {

    IPoint3d firstPoint = null;
    IPoint3d secondPoint = null;
    IPoint3d referenceFirstPoint = null;
    IPoint3d referenceSecondPoint = null;
    IPoint3d analysisPoint = null;
    double finalAbxAc = 0.0;

    ArrayList<DiscontinuityByGfem> listOfCracks = ((GFemElementDiscreteCrack) e).getListOfCracks();

    if (!listOfCracks.isEmpty()) {

      finalAbxAc = this.computeCrossProductRelativelyToTheClosestCrackSegment(listOfCracks, e,
          naturalCoordsInGlobalCoords);
    }

    // Element is not crossed by the crack (but has a node enriched with
    // Heaviside)

    else if (listOfCracks.isEmpty()) {

      ArrayList<DiscontinuityByGfem> listOfCracksBlending = new ArrayList<DiscontinuityByGfem>();
      Element crackedElm = new GFemElement();

      for (int i = 0; i < this.discontinuity.getElemDiscontinuity().size(); i++) {
        if (this.discontinuity.getElemDiscontinuity().get(i).getIncidence().contains(currentNode)) {
          crackedElm = this.discontinuity.getElemDiscontinuity().get(i);
          listOfCracksBlending = ((GFemElementDiscreteCrack) crackedElm).getListOfCracks();
          break;
        }
      }

      IVector currentNodeCoords = new IVector(currentNode.getCoords());
      finalAbxAc = this.computeCrossProductRelativelyToTheClosestCrackSegment(listOfCracksBlending, crackedElm,
          currentNodeCoords);

    }

    return finalAbxAc;
  }

  /**
   * This method generalizes the computation of the cross product, required to
   * obtain the correct value of Heaviside functions, to allow this calculation
   * for n discontinuity segments. The closest segment is taken as the reference
   * in order to evaluate the cross product.
   * 
   * @param listOfCracks                ArrayList of cracks that cross the element
   *                                    e
   * @param e                           finite element crossed by one or more
   *                                    discontinuities
   * @param naturalCoordsInGlobalCoords analysis point coordinates
   * @return cross product value
   */

  public double computeCrossProductRelativelyToTheClosestCrackSegment(ArrayList<DiscontinuityByGfem> listOfCracks,
      Element e, IVector naturalCoordsInGlobalCoords) {

    IPoint3d firstPoint = null;
    IPoint3d secondPoint = null;
    IPoint3d referenceFirstPoint = null;
    IPoint3d referenceSecondPoint = null;
    IPoint3d analysisPoint = null;

    DiscontinuityByGfem crack = listOfCracks.get(0);

    String crackLabel = crack.getLabel();

    referenceFirstPoint = (IPoint3d) e.getElementValues(crackLabel + "-" + DiscontinuityByGfem.ELM_FIRST_POINT);
    referenceSecondPoint = (IPoint3d) e.getElementValues(crackLabel + "-" + DiscontinuityByGfem.ELM_SECOND_POINT);

    analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());

    double shortestDistanceToCrack = ComputationalGeometry.shortestDistanceToPoint(analysisPoint,
        referenceFirstPoint, referenceSecondPoint);

    for (int i = 1; i < listOfCracks.size(); i++) {

      crack = listOfCracks.get(i);

      crackLabel = crack.getLabel();

      firstPoint = (IPoint3d) e.getElementValues(crackLabel + "-" + DiscontinuityByGfem.ELM_FIRST_POINT);
      secondPoint = (IPoint3d) e.getElementValues(crackLabel + "-" + DiscontinuityByGfem.ELM_SECOND_POINT);

      double distanceToCrack = ComputationalGeometry.shortestDistanceToPoint(analysisPoint, firstPoint,
          secondPoint);

      if (distanceToCrack < shortestDistanceToCrack) {
        shortestDistanceToCrack = distanceToCrack;
        referenceFirstPoint = firstPoint;
        referenceSecondPoint = secondPoint;
      }

    }
    IPoint3d ab = new IPoint3d(referenceSecondPoint.getX() - referenceFirstPoint.getX(),
        referenceSecondPoint.getY() - referenceFirstPoint.getY(),
        referenceSecondPoint.getZ() - referenceFirstPoint.getZ());

    IPoint3d ac = new IPoint3d(analysisPoint.getX() - referenceFirstPoint.getX(),
        analysisPoint.getY() - referenceFirstPoint.getY(), analysisPoint.getZ() - referenceFirstPoint.getZ());

    return ab.getX() * ac.getY() - ab.getY() * ac.getX();

  }

  /**
   * Checks the crack segment orientation on x axis
   * 
   * @param firstPoint  first crack point stored in the element using the keys of
   *                    DiscontinuityByGfem
   * @param secondPoint second crack point stored in the element using the keys of
   *                    DiscontinuityByGfem
   * @return realPoints ArrayList containing realFirstPoint and realSecondPoint on
   *         global x axis system
   */

  public ArrayList<IPoint3d> getCrackOrientationOnXAxis(IPoint3d firstPoint, IPoint3d secondPoint) {

    IPoint3d realFirstPoint = new IPoint3d();
    IPoint3d realSecondPoint = new IPoint3d();
    ArrayList<IPoint3d> realPoints = new ArrayList<IPoint3d>();
    double tol = 1e-10;

    // Crack segment from left to right, and from above to up
    if (firstPoint.getX() < secondPoint.getX()) {
      realFirstPoint = firstPoint;
      this.listOfFirstPoints.add(realFirstPoint);

      realSecondPoint = secondPoint;
      this.listOfLastPoints.add(realSecondPoint);

//    } else if (Math.abs(firstPoint.getX() - secondPoint.getX()) < tol) {
//      if (firstPoint.getY() < secondPoint.getY()) {
//        realFirstPoint = firstPoint;
//        this.listOfFirstPoints.add(realFirstPoint);
//
//        realSecondPoint = secondPoint;
//        this.listOfLastPoints.add(realSecondPoint);
//      }
    } else {
      realFirstPoint = secondPoint;
      this.listOfFirstPoints.add(realFirstPoint);

      realSecondPoint = firstPoint;
      this.listOfLastPoints.add(realSecondPoint);
    }
    realPoints.add(realFirstPoint);
    realPoints.add(realSecondPoint);
    return realPoints;

  }

  @Override
  public ArrayList<Double> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, Element element) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<Double> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, Element element) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<Double> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, Element element) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      double[] integPoint, ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      double[] integPoint, ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      double[] integPoint, ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector coordsOfxq, MfreeNode currentMfreeNode,
      Element element, ParametricElement parametricElement, AnalysisModel analysisModel) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode,
      Element element, ParametricElement parametricElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode,
      Element element, ParametricElement parametricElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode,
      Element element, ParametricElement parametricElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public Shape getOriginalShape() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void setOriginalShape(Shape originalShape) {
    // TODO Auto-generated method stube
  }

  @Override
  public void setEnrichmentParameters(ArrayList<Integer> parX, ArrayList<Integer> parY, ArrayList<Integer> parZ) {
    // TODO Auto-generated method stub

  }

  @Override
  public void setEnrichmentParameterX(ArrayList<Integer> parX) {
    // TODO Auto-generated method stub

  }

  @Override
  public void setEnrichmentParameterY(ArrayList<Integer> parY) {
    // TODO Auto-generated method stub

  }

  @Override
  public void setEnrichmentParameterZ(ArrayList<Integer> parZ) {
    // TODO Auto-generated method stub

  }

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      double[] integPoint, ElementNode currentNode, Element element) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getStandardEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element element) {
    // TODO Auto-generated method stub
    return null;
  }

}
