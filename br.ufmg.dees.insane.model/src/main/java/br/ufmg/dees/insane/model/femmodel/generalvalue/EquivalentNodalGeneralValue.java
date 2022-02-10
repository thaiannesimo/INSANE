/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007 Universidade Federal de Minas Gerais Escola de Engenharia Departamento de
 * Engenharia de Estruturas
 * 
 * Author's email : insane@dees.ufmg.br Author's website : http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or modify it under the terms of the
 * GNU General Public License as published by the Free Software Foundation; either version 2 of the
 * License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without
 * even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License along with this program; if
 * not, write to the Free Software Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA
 * 02111-1307, USA.
 */

package br.ufmg.dees.insane.model.femmodel.generalvalue;

import br.ufmg.dees.insane.analysismodel.Axisymmetric;
import br.ufmg.dees.insane.analysismodel.GFemAnalysisModel;
import br.ufmg.dees.insane.analysismodel.PlaneStrain;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementLine;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.shape.L2;
import br.ufmg.dees.insane.model.femmodel.shape.NaturalCoordsShape;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.numericalintegration.GaussPoint;
import br.ufmg.dees.insane.util.numericalintegration.IntegrationPoint;
import br.ufmg.dees.insane.util.values.PointValue;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.ListIterator;

/**
 * A class to obtain the equivalent nodal values associated with a dual value
 * prescribed in an element.
 * 
 * @author Felício Barros, Phillipe Alves, Roque Pitangueira
 * @since May 2011
 * @see Element
 * @see ElementValue
 */
public abstract class EquivalentNodalGeneralValue {

  private Element element;
  private ElementValue elmValue;

  /**
   * The Constructor.
   * 
   * @param element The element that contains the prescribed dual value
   * @param value The dual value prescribed in the element
   */
  public EquivalentNodalGeneralValue(Element element, ElementValue value) {
    this.element = element;
    this.elmValue = value;
  }

  // GMF BEGIN

  /**
   * Returns the equivalent nodal forces related to the boundary conditions from
   * the global model in global-local analysis.
   * 
   * @author Gabriela Fonseca in 01/2021, based on getCauchyIntegral() by
   *         Phillipe Daniel Alves.
   * @return The equivalent nodal forces vector.
   */
  @SuppressWarnings("unchecked")
  public IVector getRpmCauchy() {

    IVector feq = new IVector(this.element.getNumberOfDegreesOfFreedom());
    feq.zero();

    // The integration order of the local element:
    int integrationOrder = ((GFemElement) this.element).getIntegrationOrder()[0];

    IMatrix integrationPoints = new IMatrix(1, integrationOrder);
    IVector weights = new IVector(integrationOrder);

    IntegrationPoint ip = new GaussPoint();

    // Getting the unidimensional coordinates that are equivalent to the
    // integration order of the local element:
    for (int m = 0; m < (integrationOrder); m++) {
      integrationPoints.setElement(0, m, ip.getCoord(integrationOrder - 1, m));
    }

    // Getting the weights:
    for (int m = 0; m < (integrationOrder); m++) {
      weights.setElement(m, ip.getWeight(integrationOrder - 1, m));
    }

    // The integers related to the boundary conditions transferring (see
    // setGlobalElementAndBoundaryInfo() in the class "LocalSetuperGfem")
    ArrayList<Boolean> boundaryInfo = ((ArrayList<Boolean>) ((GFemElement) this.element).getElementValues("BOUNDARY_INFORMATION"));

    // Quadrilateral Element:
    if (boundaryInfo.size() == 4) {
      feq = this.getRpmCauchyQuadrilateralElem(boundaryInfo, integrationPoints, weights);

    }

    // Triangular Element:
    else if (boundaryInfo.size() == 3) {
      feq = this.getRpmCauchyTriangularElem(boundaryInfo, integrationPoints, weights);
    }

    return feq;
  }
  
  public IVector getRpmCauchy2() {

    IVector feq = new IVector(1);

    // The integration order of the local element:
    int integrationOrder = ((GFemElement) this.element).getIntegrationOrder()[0];

    IMatrix integrationPoints = new IMatrix(1, integrationOrder);
    IVector weights = new IVector(integrationOrder);

    IntegrationPoint ip = new GaussPoint();

    // Getting the unidimensional coordinates that are equivalent to the
    // integration order of the local element:
    for (int m = 0; m < (integrationOrder); m++) {
      integrationPoints.setElement(0, m, ip.getCoord(integrationOrder - 1, m));
    }

    // Getting the weights:
    for (int m = 0; m < (integrationOrder); m++) {
      weights.setElement(m, ip.getWeight(integrationOrder - 1, m));
    }

    // The integers related to the boundary conditions transferring (see
    // setGlobalElementAndBoundaryInfo() in the class "LocalSetuperGfem")
    ArrayList<Boolean> boundaryInfo = ((ArrayList<Boolean>) ((GFemElement) this.element).getElementValues("BOUNDARY_INFORMATION"));

    // Quadrilateral Element:
      feq = this.getRpmCauchyQuadrilateralElem2(boundaryInfo, integrationPoints, weights);



    return feq;
  }

  /**
   * Returns the Cauchy integral for quadrilateral elements.
   * 
   * @author Gabriela Fonseca, based on getCauchyIntegral() by Phillipe Daniel
   *         Alves
   * @param boundaryInfo The ArrayList<Integer> indicating the edges where the
   *          boundary conditions will be imposed
   * @param integrationPoints The matrix containing the line integration points
   * @param weights The vector containing the integration weights
   * @return The equivalent nodal forces vector
   */
  public IVector getRpmCauchyQuadrilateralElem(ArrayList<Boolean> boundaryInfo, IMatrix integrationPoints, IVector weights) {

    IVector feq = new IVector(this.element.getNumberOfDegreesOfFreedom());

    // Loop over the edges of the local element
    for (int countEdge = 0; countEdge < boundaryInfo.size(); countEdge++) {

      // Check whether the the boundary conditions are to be calculated:
      if (boundaryInfo.get(countEdge) == true) {

        // Loop over the integration points of the local element
        for (int i = 0; i < integrationPoints.getNumCol(); i++) {

          // The current integration point
          double[] naturalCoords = integrationPoints.getColumn(i).toDoubleArray();

          // Integration point of the line integral (to be defined)
          double[] edgeIntegrationPoint = new double[2];

          // Points to be used in the jacobian of the line integral
          IPoint3d p0 = new IPoint3d();
          IPoint3d p1 = new IPoint3d();

          if (countEdge == 0) {
            // The first edge
            edgeIntegrationPoint[0] = naturalCoords[0];
            edgeIntegrationPoint[1] = -1;

            p0 = this.element.getIncidence().get(0).getPoint();
            p1 = this.element.getIncidence().get(1).getPoint();

          } else if (countEdge == 1) {
            // The second edge
            edgeIntegrationPoint[0] = 1;
            edgeIntegrationPoint[1] = naturalCoords[0];

            p0 = this.element.getIncidence().get(1).getPoint();
            p1 = this.element.getIncidence().get(2).getPoint();

          } else if (countEdge == 2) {
            // The third edge
            edgeIntegrationPoint[0] = naturalCoords[0];
            edgeIntegrationPoint[1] = 1;

            p0 = this.element.getIncidence().get(2).getPoint();
            p1 = this.element.getIncidence().get(3).getPoint();

          } else if (countEdge == 3) {
            // The fourth edge
            edgeIntegrationPoint[0] = -1;
            edgeIntegrationPoint[1] = naturalCoords[0];

            p0 = this.element.getIncidence().get(3).getPoint();
            p1 = this.element.getIncidence().get(0).getPoint();

          }

          // The cartesian coordinates of the integration point:
          IVector cartesianCoords = this.element.getCartesianPointCoords(edgeIntegrationPoint);

          // The global element (father) of the local element:

          GFemElement globalElement = ((GFemElement) this.element.getElementValues(GFemElement.GLOBAL_ELEMENT));

          // The coordinates of the integration point in the global element's
          // parametric system:

          double[] naturalCoordsInGlobalElement = globalElement.getNaturalCoords(new IPoint3d(cartesianCoords.getElement(0), cartesianCoords.getElement(1), 0.0)).getCoords();

          // Calculating the global displacement to be imposed:

          IVector globalDisplacementOnPoint = this.getGlobalDisplacement(naturalCoordsInGlobalElement, globalElement, edgeIntegrationPoint);

          // Multiplying the global displacements by the spring stiffness

          globalDisplacementOnPoint.scale((Double) this.element.getElementValues(GFemElement.KAPPA_PARAMETER));

          // 2) Calculating the traction vector from the global element

          IVector traction = this.getTractionFromGlobalElement(cartesianCoords, naturalCoordsInGlobalElement, globalElement, edgeIntegrationPoint);

          // 3) Computing the equivalent nodal forces:

          // Jacobian of the line integral: L/2
          double j = (p0.distance(p1)) / 2.0;

          // The shape functions of the local element:

          // Aqui: // enrichedShape precisa tirar isStep3
          IMatrix n = this.getStateVariableFunctionMatrix(edgeIntegrationPoint, this.element.getIncidence());

          n.transpose();

          IVector feqi = null;

          // F_eq = N(local) * (traction + u (global)*kappa):

          feqi = n.mul(traction.add2(globalDisplacementOnPoint));

          // feqi = n.mul(traction.add2(globalDisplacementOnPoint));
          feqi.scale(weights.getElement(i) * (j));
          feq.add(feqi); // adds the contribution of each Gauss point and
                         // edge

        }
      }

    }

    return feq;
  }

  
  public IVector getRpmCauchyQuadrilateralElem2(ArrayList<Boolean> boundaryInfo, IMatrix integrationPoints, IVector weights) {

    double feq = 0.0;
    IVector feqV = new IVector(1);

    // Loop over the edges of the local element
    for (int countEdge = 0; countEdge < boundaryInfo.size(); countEdge++) {

      // Check whether the the boundary conditions are to be calculated:
      if (boundaryInfo.get(countEdge) == true) {

        // Loop over the integration points of the local element
        for (int i = 0; i < integrationPoints.getNumCol(); i++) {

          // The current integration point
          double[] naturalCoords = integrationPoints.getColumn(i).toDoubleArray();

          // Integration point of the line integral (to be defined)
          double[] edgeIntegrationPoint = new double[2];

          // Points to be used in the jacobian of the line integral
          IPoint3d p0 = new IPoint3d();
          IPoint3d p1 = new IPoint3d();

          if (countEdge == 0) {
            // The first edge
            edgeIntegrationPoint[0] = naturalCoords[0];
            edgeIntegrationPoint[1] = -1;

            p0 = this.element.getIncidence().get(0).getPoint();
            p1 = this.element.getIncidence().get(1).getPoint();

          } else if (countEdge == 1) {
            // The second edge
            edgeIntegrationPoint[0] = 1;
            edgeIntegrationPoint[1] = naturalCoords[0];

            p0 = this.element.getIncidence().get(1).getPoint();
            p1 = this.element.getIncidence().get(2).getPoint();

          } else if (countEdge == 2) {
            // The third edge
            edgeIntegrationPoint[0] = naturalCoords[0];
            edgeIntegrationPoint[1] = 1;

            p0 = this.element.getIncidence().get(2).getPoint();
            p1 = this.element.getIncidence().get(3).getPoint();

          } else if (countEdge == 3) {
            // The fourth edge
            edgeIntegrationPoint[0] = -1;
            edgeIntegrationPoint[1] = naturalCoords[0];

            p0 = this.element.getIncidence().get(3).getPoint();
            p1 = this.element.getIncidence().get(0).getPoint();

          }

          // The cartesian coordinates of the integration point:
          IVector cartesianCoords = this.element.getCartesianPointCoords(edgeIntegrationPoint);

          // The global element (father) of the local element:

          GFemElement globalElement = ((GFemElement) this.element.getElementValues(GFemElement.GLOBAL_ELEMENT));

          // The coordinates of the integration point in the global element's
          // parametric system:

          double[] naturalCoordsInGlobalElement = globalElement.getNaturalCoords(new IPoint3d(cartesianCoords.getElement(0), cartesianCoords.getElement(1), 0.0)).getCoords();

          // Calculating the global displacement to be imposed:

          IVector globalDisplacementOnPoint = this.getGlobalDisplacement(naturalCoordsInGlobalElement, globalElement, edgeIntegrationPoint);

          // Multiplying the global displacements by the spring stiffness

          globalDisplacementOnPoint.scale((Double) this.element.getElementValues(GFemElement.KAPPA_PARAMETER));

          // 2) Calculating the traction vector from the global element

         
          
//          IVector traction = this.getTractionFromGlobalElement(cartesianCoords, naturalCoordsInGlobalElement, globalElement, edgeIntegrationPoint);
//          globalDisplacementOnPoint.add(traction);
          // 3) Computing the equivalent nodal forces:

          // Jacobian of the line integral: L/2
          double j = (p0.distance(p1)) / 2.0;

          // The shape functions of the local element:

          // Aqui: // enrichedShape precisa tirar isStep3
          IMatrix n = this.getStateVariableFunctionMatrix(edgeIntegrationPoint, this.element.getIncidence());
          
        
          // 8x1
          IVector nodalDisplacements = new IVector(element.getStateVariables());

          // The global displacements in the integration point: [u,v]: 2x1
          IVector dualU = n.mul(nodalDisplacements);


          double feqi = 0.0;

          // F_eq = N(local) * (traction + u (global)*kappa):

          feq = dualU.dot(globalDisplacementOnPoint);

          // feqi = n.mul(traction.add2(globalDisplacementOnPoint));
          feqi = feqi *weights.getElement(i) * (j);
          feq+= feqi; // adds the contribution of each Gauss point and
                         // edge

        }
      }

    }
    
    feqV.addElement(0, feq);

    return feqV;
  }

  

  /**
   * Returns the Cauchy integral for quadrilateral elements.
   * 
   * @author Gabriela Fonseca, based on getCauchyIntegral() by Phillipe Daniel
   *         Alves
   * @param boundaryInfo The ArrayList<Integer> indicating the edges where the
   *          boundary conditions will be imposed
   * @param integrationPoints The matrix containing the line integration points
   * @param weights The vector containing the integration weights
   * @return The equivalent nodal forces vector
   */

  /**
   * Returns the Cauchy integral for triangular elements. NEEDS REVISION
   * (01/2021)
   * 
   * @author Gabriela Fonseca, based on getCauchyIntegral() by Phillipe Daniel
   *         Alves
   * @param boundaryInfo The ArrayList<Integer> indicating the edges where the
   *          boundary conditions will be imposed
   * @param integrationPoints The matrix containing the line integration points
   * @param weights The vector containing the integration weights
   * @return The equivalent nodal forces vector
   */
  public IVector getRpmCauchyTriangularElem(ArrayList<Boolean> boundaryInfo, IMatrix integrationPoints, IVector weights) {

    IVector feq = new IVector(this.element.getNumberOfDegreesOfFreedom());

    if (boundaryInfo.get(0) == true) {

      for (int i = 0; i < integrationPoints.getNumCol(); i++) {
        double[] naturalCoords = integrationPoints.getColumn(i).toDoubleArray();

        Shape l2 = new L2();
        IMatrix cNL2 = new IMatrix(2, 2);
        cNL2.setElement(0, 0, this.element.getIncidence().get(0).getX());
        cNL2.setElement(0, 1, this.element.getIncidence().get(0).getY());
        cNL2.setElement(1, 0, this.element.getIncidence().get(1).getX());
        cNL2.setElement(1, 1, this.element.getIncidence().get(1).getY());
        IVector pointL2 = new IVector(2);
        IVector nL2 = l2.getShapeFunction(naturalCoords, null);
        pointL2.mult(nL2, cNL2);

        double[] rst = this.element.getNaturalCoords(new IPoint3d(pointL2.getElement(0), pointL2.getElement(1), 0.0)).getCoords();
        Shape localShape = this.element.getShape().getOriginalShape();

        IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

        IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
        IVector femShapeFunction = localShape.getShapeFunction(rst, cN);
        glCoordFromLocalElemOld.mult(femShapeFunction, cN);

        IVector glCoordFromLocalElem = new IVector(3);
        for (int a = 0; a < 2; a++) {
          glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
        }
        glCoordFromLocalElem.setElement(2, 0);

        IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1));
        GFemElement masterElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));
        double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();

        double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
        IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
        for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
          nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
          nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
        }

        Shape masterShape = masterElement.getShape();
        IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
        IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);
        displacementOnPoint.scale((Double) this.element.getElementValues(GFemElement.KAPPA_PARAMETER));

        // C-calculing traction
        // IVector directionVector = new IVector(2);
        // directionVector.setElement(0, p0.getX() - p3.getX());
        // directionVector.setElement(1, p0.getY() - p3.getY());
        IVector directionVector = new IVector(2);
        directionVector.setElement(0, -1);
        directionVector.setElement(1, 0);
        IVector traction = masterElement.getPointTraction(natCoordFromMasterElem, directionVector);

        IPoint3d p0T = this.element.getIncidence().get(0).getPoint();
        IPoint3d p1T = this.element.getIncidence().get(1).getPoint();
        double j = p0T.distance(p1T) / 2;

        IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

        n.transpose();
        IVector feqi = n.mul(traction.add2(displacementOnPoint));
        feqi.scale(weights.getElement(i) * (j));
        feq.add(feqi); // adds the contribution of each Gauss point for this
        // edge
      }
    }

    if (boundaryInfo.get(1) == true) {
      for (int i = 0; i < integrationPoints.getNumCol(); i++) {
        double[] naturalCoords = integrationPoints.getColumn(i).toDoubleArray();

        Shape l2 = new L2();
        IMatrix cNL2 = new IMatrix(2, 2);
        cNL2.setElement(0, 0, this.element.getIncidence().get(1).getX());
        cNL2.setElement(0, 1, this.element.getIncidence().get(1).getY());
        cNL2.setElement(1, 0, this.element.getIncidence().get(2).getX());
        cNL2.setElement(1, 1, this.element.getIncidence().get(2).getY());
        IVector pointL2 = new IVector(2);
        IVector nL2 = l2.getShapeFunction(naturalCoords, null);
        pointL2.mult(nL2, cNL2);
        double[] rst = this.element.getNaturalCoords(new IPoint3d(pointL2.getElement(0), pointL2.getElement(1), 0.0)).getCoords();

        Shape localShape = this.element.getShape().getOriginalShape();

        IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

        IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
        IVector femShapeFunction = localShape.getShapeFunction(rst, cN);
        glCoordFromLocalElemOld.mult(femShapeFunction, cN);

        IVector glCoordFromLocalElem = new IVector(3);
        for (int a = 0; a < 2; a++) {
          glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
        }
        glCoordFromLocalElem.setElement(2, 0);

        IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1));
        GFemElement masterElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));
        double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();

        double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
        IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
        for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
          nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
          nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
        }

        Shape masterShape = masterElement.getShape();
        IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
        IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);
        displacementOnPoint.scale((Double) this.element.getElementValues(GFemElement.KAPPA_PARAMETER));

        // C-calculing traction
        // IVector directionVector = new IVector(2);
        // directionVector.setElement(0, p0.getX() - p3.getX());
        // directionVector.setElement(1, p0.getY() - p3.getY());
        IVector directionVector = new IVector(2);
        directionVector.setElement(0, -1);
        directionVector.setElement(1, 0);
        IVector traction = masterElement.getPointTraction(natCoordFromMasterElem, directionVector);

        IPoint3d p1T = this.element.getIncidence().get(1).getPoint();
        IPoint3d p2T = this.element.getIncidence().get(2).getPoint();
        double j = p1T.distance(p2T) / 2;

        IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

        n.transpose();
        IVector feqi = n.mul(traction.add2(displacementOnPoint));
        feqi.scale(weights.getElement(i) * (j));
        feq.add(feqi); // adds the contribution of each Gauss point for this
        // edge
      }
    }

    if (boundaryInfo.get(2) == true) {
      for (int i = 0; i < integrationPoints.getNumCol(); i++) {
        double[] naturalCoords = integrationPoints.getColumn(i).toDoubleArray();

        Shape l2 = new L2();
        IMatrix cNL2 = new IMatrix(2, 2);
        cNL2.setElement(0, 0, this.element.getIncidence().get(2).getX());
        cNL2.setElement(0, 1, this.element.getIncidence().get(2).getY());
        cNL2.setElement(1, 0, this.element.getIncidence().get(0).getX());
        cNL2.setElement(1, 1, this.element.getIncidence().get(0).getY());
        IVector pointL2 = new IVector(2);
        IVector nL2 = l2.getShapeFunction(naturalCoords, null);
        pointL2.mult(nL2, cNL2);
        double[] rst = this.element.getNaturalCoords(new IPoint3d(pointL2.getElement(0), pointL2.getElement(1), 0.0)).getCoords();
        Shape localShape = this.element.getShape().getOriginalShape();

        IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

        IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
        IVector femShapeFunction = localShape.getShapeFunction(rst, cN);
        glCoordFromLocalElemOld.mult(femShapeFunction, cN);

        IVector glCoordFromLocalElem = new IVector(3);
        for (int a = 0; a < 2; a++) {
          glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
        }
        glCoordFromLocalElem.setElement(2, 0);

        IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1));
        GFemElement masterElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));
        double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();

        double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
        IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
        for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
          nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
          nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
        }

        Shape masterShape = masterElement.getShape();
        IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
        IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);
        displacementOnPoint.scale((Double) this.element.getElementValues(GFemElement.KAPPA_PARAMETER));

        // C-calculing traction
        // IVector directionVector = new IVector(2);
        // directionVector.setElement(0, p0.getX() - p3.getX());
        // directionVector.setElement(1, p0.getY() - p3.getY());
        IVector directionVector = new IVector(2);
        directionVector.setElement(0, -1);
        directionVector.setElement(1, 0);
        IVector traction = masterElement.getPointTraction(natCoordFromMasterElem, directionVector);

        IPoint3d p0T = this.element.getIncidence().get(0).getPoint();
        IPoint3d p2T = this.element.getIncidence().get(2).getPoint();
        double j = p2T.distance(p0T) / 2;

        IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

        n.transpose();
        IVector feqi = n.mul(traction.add2(displacementOnPoint));
        feqi.scale(weights.getElement(i) * (j));
        feq.add(feqi); // adds the contribution of each Gauss point for this
        // edge
      }
    }

    return feq;
  }

  /**
   * Returns the stiffness matrix related to the boundary conditions from the
   * global model in global-local analysis.
   * 
   * @author Gabriela Fonseca in 01/2021, based on the method
   *         getStiffnessMatrixCauchy() by Phillipe Daniel Alves.
   */
  @SuppressWarnings("unchecked")
  public IMatrix getCpmCauchy() {

    IMatrix cpmCauchy = new IMatrix(this.element.getNumberOfDegreesOfFreedom(), this.element.getNumberOfDegreesOfFreedom());
    cpmCauchy.setZero();

    // The integration order of the local element:
    int integrationOrder = ((GFemElement) this.element).getIntegrationOrder()[0];

    IMatrix integrationPoints = new IMatrix(1, integrationOrder);
    IVector weights = new IVector(integrationOrder);

    IntegrationPoint ip = new GaussPoint();

    // Getting the unidimensional coordinates that are equivalent to the
    // integration order of the local element:
    for (int m = 0; m < (integrationOrder); m++) {
      integrationPoints.setElement(0, m, ip.getCoord(integrationOrder - 1, m));
    }

    // Getting the weights:
    for (int m = 0; m < (integrationOrder); m++) {
      weights.setElement(m, ip.getWeight(integrationOrder - 1, m));
    }

    // The integers related to the boundary conditions transferring (see
    // setGlobalElementAndBoundaryInfo() in the class "LocalSetuperGfem")
    ArrayList<Boolean> boundaryInfo = ((ArrayList<Boolean>) ((GFemElement) this.element).getElementValues(GFemElement.BOUNDARY_INFORMATION));

    // Quadrilateral Element:
    if (boundaryInfo.size() == 4) {
      cpmCauchy = this.getCpmCauchyQuadrilateralElem(boundaryInfo, integrationPoints, weights);

    }

    // Triangular Element:
    else if (boundaryInfo.size() == 3) {
      cpmCauchy = this.getCpmCauchyTriangularElem(boundaryInfo, integrationPoints, weights);
    }

    // Multiplying by kappa:
    double kappa = (Double) ((GFemElement) element).getElementValues(GFemElement.KAPPA_PARAMETER);
    cpmCauchy.scale(kappa);

    return cpmCauchy;
  }

  /**
   * Returns the stiffness matrix related to the boundary conditions from the
   * global model in global-local analysis, considering quadrilateral elements.
   * 
   * @author Gabriela Fonseca in 01/2021, based on the method
   *         getStiffnessMatrixCauchy() by Phillipe Daniel Alves.
   */
  public IMatrix getCpmCauchyQuadrilateralElem(ArrayList<Boolean> boundaryInfo, IMatrix integrationPoints, IVector weights) {

    IMatrix cpmCauchy = new IMatrix(this.element.getNumberOfDegreesOfFreedom(), this.element.getNumberOfDegreesOfFreedom());
    // Loop over the edges of the local element
    for (int countEdge = 0; countEdge < boundaryInfo.size(); countEdge++) {

      // Check whether the the boundary conditions are to be calculated:
      if (boundaryInfo.get(countEdge) == true) {

        // Loop over the integration points of the local element
        for (int i = 0; i < integrationPoints.getNumCol(); i++) {

          // The current integration point
          double[] naturalCoords = integrationPoints.getColumn(i).toDoubleArray();

          // Integration point of the line integral (to be defined)
          double[] edgeIntegrationPoint = new double[2];

          // Points to be used in the jacobian of the line integral
          IPoint3d p0 = new IPoint3d();
          IPoint3d p1 = new IPoint3d();

          if (countEdge == 0) {
            // The first edge
            edgeIntegrationPoint[0] = naturalCoords[0];
            edgeIntegrationPoint[1] = -1;

            p0 = this.element.getIncidence().get(0).getPoint();
            p1 = this.element.getIncidence().get(1).getPoint();

          } else if (countEdge == 1) {
            // The second edge
            edgeIntegrationPoint[0] = 1;
            edgeIntegrationPoint[1] = naturalCoords[0];

            p0 = this.element.getIncidence().get(1).getPoint();
            p1 = this.element.getIncidence().get(2).getPoint();

          } else if (countEdge == 2) {
            // The third edge
            edgeIntegrationPoint[0] = naturalCoords[0];
            edgeIntegrationPoint[1] = 1;

            p0 = this.element.getIncidence().get(2).getPoint();
            p1 = this.element.getIncidence().get(3).getPoint();

          } else if (countEdge == 3) {
            // The fourth edge
            edgeIntegrationPoint[0] = -1;
            edgeIntegrationPoint[1] = naturalCoords[0];

            p0 = this.element.getIncidence().get(3).getPoint();
            p1 = this.element.getIncidence().get(0).getPoint();
          }

          // Aqui: // enrichedShape precisa tirar isStep3
          IMatrix n = this.getStateVariableFunctionMatrix(edgeIntegrationPoint, this.element.getIncidence());

          // The jacobian of the line integral - L/ 2
          double j = (p0.distance(p1)) / 2.0;

          IMatrix cpmCauchy_aux = new IMatrix(this.element.getNumberOfDegreesOfFreedom(), this.element.getNumberOfDegreesOfFreedom());
          cpmCauchy_aux.mulTransposeLeft(n, n);
          cpmCauchy_aux.scale(weights.getElement(i) * (j));
          cpmCauchy.add(cpmCauchy_aux);

        }
      }
    }

    return cpmCauchy;
  }

  /**
   * Returns the stiffness matrix related to the boundary conditions from the
   * global model in global-local analysis, considering triangular elements.
   * Needs revision!!
   * 
   * @author Gabriela Fonseca in 01/2021, based on the method
   *         getStiffnessMatrixCauchy() by Phillipe Daniel Alves.
   */
  public IMatrix getCpmCauchyTriangularElem(ArrayList<Boolean> boundaryInfo, IMatrix integrationPoints, IVector weights) {

    IMatrix cpmCauchy = new IMatrix(this.element.getNumberOfDegreesOfFreedom(), this.element.getNumberOfDegreesOfFreedom());
    // Loop over the edges of the local element
    for (int countEdge = 0; countEdge < boundaryInfo.size(); countEdge++) {

      // Check whether the the boundary conditions are to be calculated:
      if (boundaryInfo.get(countEdge) == true) {

        for (int i = 0; i < integrationPoints.getNumCol(); i++) {

          double[] naturalCoords = integrationPoints.getColumn(i).toDoubleArray();

          Shape l2 = new L2();
          IMatrix cNL2 = new IMatrix(2, 2);
          cNL2.setElement(0, 0, this.element.getIncidence().get(0).getX());
          cNL2.setElement(0, 1, this.element.getIncidence().get(0).getY());
          cNL2.setElement(1, 0, this.element.getIncidence().get(1).getX());
          cNL2.setElement(1, 1, this.element.getIncidence().get(1).getY());
          IVector pointL2 = new IVector(2);
          IVector nL2 = l2.getShapeFunction(naturalCoords, null);
          pointL2.mult(nL2, cNL2);
          double[] rst = this.element.getNaturalCoords(new IPoint3d(pointL2.getElement(0), pointL2.getElement(1), 0.0)).getCoords();

          IPoint3d p0 = new IPoint3d();
          IPoint3d p1 = new IPoint3d();

          if (countEdge == 0) {
            // The first edge

            p0 = this.element.getIncidence().get(0).getPoint();
            p1 = this.element.getIncidence().get(1).getPoint();

          } else if (countEdge == 1) {
            // The second edge

            p0 = this.element.getIncidence().get(1).getPoint();
            p1 = this.element.getIncidence().get(2).getPoint();

          } else if (countEdge == 2) {
            // The third edge

            p0 = this.element.getIncidence().get(2).getPoint();
            p1 = this.element.getIncidence().get(0).getPoint();

          }

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          p0 = this.element.getIncidence().get(0).getPoint();
          p1 = this.element.getIncidence().get(1).getPoint();
          double j = p0.distance(p1) / 2.0;

          IMatrix cpmCauchy_aux = new IMatrix(this.element.getNumberOfDegreesOfFreedom(), this.element.getNumberOfDegreesOfFreedom());
          cpmCauchy_aux.mulTransposeLeft(n, n);
          cpmCauchy_aux.scale(weights.getElement(i) * (j));
          cpmCauchy.add(cpmCauchy_aux);
        }
      }
    }
    return cpmCauchy;
  }

  /**
   * Returns the Mt matrix for kappa calculation in global-local analysis
   * 
   * @author Lais Benevides, modified by Gabriela Fonseca
   */
  @SuppressWarnings("unchecked")
  public IMatrix getMtKappaCalculation() {

    IMatrix feq_mt_md = new IMatrix();

    // The integration order of the local element:
    int integrationOrder = ((GFemElement) this.element).getIntegrationOrder()[0];

    IMatrix integrationPoints = new IMatrix(1, integrationOrder);
    IVector weights = new IVector(integrationOrder);

    IntegrationPoint ip = new GaussPoint();

    // Getting the unidimensional coordinates that are equivalent to the
    // integration order of the local element:
    for (int m = 0; m < (integrationOrder); m++) {
      integrationPoints.setElement(0, m, ip.getCoord(integrationOrder - 1, m));
    }

    // Getting the weights:
    for (int m = 0; m < (integrationOrder); m++) {
      weights.setElement(m, ip.getWeight(integrationOrder - 1, m));
    }

    // The integers related to the boundary conditions transferring (see
    // setGlobalElementAndBoundaryInfo() in the class "LocalSetuperGfem")
    ArrayList<Boolean> boundaryInfo = ((ArrayList<Boolean>) ((GFemElement) this.element).getElementValues(GFemElement.BOUNDARY_INFORMATION));

    // Quadrilateral Element:
    if (boundaryInfo.size() == 4) {
      feq_mt_md = this.getMtKappaCalcQuadElem(boundaryInfo, integrationPoints, weights);

    }

    // Triangular Element:
    else if (boundaryInfo.size() == 3) {
      feq_mt_md = this.getMtKappaCalcTriangElem(boundaryInfo, integrationPoints, weights);
    }

    return feq_mt_md;
  }

  /**
   * Returns a matrix for kappa calculation in global-local analysis,
   * considering quadrilateral elements.
   * 
   * @author Lais Benevides, modified by Gabriela Fonseca
   */
  public IMatrix getMtKappaCalcQuadElem(ArrayList<Boolean> boundaryInfo, IMatrix integrationPoints, IVector weights) {

    // The number of DOFs of the local element:
    int sizelocal = ((GFemElement) this.element).getNumberOfDegreesOfFreedom();

    // The global element (father) of the local element:
    GFemElement globalElement = ((GFemElement) element.getElementValues(GFemElement.GLOBAL_ELEMENT));

    // The number of DOFs of the global element:
    int sizeglobal = globalElement.getNumberOfDegreesOfFreedom();

    int ncolum_matrix = 0;

    if (sizeglobal > sizelocal) {
      ncolum_matrix = sizeglobal;
    } else {
      ncolum_matrix = sizelocal;
    }

    IMatrix kappaMatrix = new IMatrix(4, ncolum_matrix);
    kappaMatrix.setZero();

    // Loop over the edges of the local element
    for (int countEdge = 0; countEdge < boundaryInfo.size(); countEdge++) {

      // Check whether the the boundary conditions are to be calculated:
      if (boundaryInfo.get(countEdge) == true) {

        // Loop over the integration points of the local element
        for (int i = 0; i < integrationPoints.getNumCol(); i++) {

          // The current integration point
          double[] naturalCoords = integrationPoints.getColumn(i).toDoubleArray();

          // Integration point of the line integral (to be defined)
          double[] edgeIntegrationPoint = new double[2];

          // Points to be used in the jacobian of the line integral
          IPoint3d p0 = new IPoint3d();
          IPoint3d p1 = new IPoint3d();

          if (countEdge == 0) {
            // The first edge
            edgeIntegrationPoint[0] = naturalCoords[0];
            edgeIntegrationPoint[1] = -1;

            p0 = this.element.getIncidence().get(0).getPoint();
            p1 = this.element.getIncidence().get(1).getPoint();

          } else if (countEdge == 1) {
            // The second edge
            edgeIntegrationPoint[0] = 1;
            edgeIntegrationPoint[1] = naturalCoords[0];

            p0 = this.element.getIncidence().get(1).getPoint();
            p1 = this.element.getIncidence().get(2).getPoint();

          } else if (countEdge == 2) {
            // The third edge
            edgeIntegrationPoint[0] = naturalCoords[0];
            edgeIntegrationPoint[1] = 1;

            p0 = this.element.getIncidence().get(2).getPoint();
            p1 = this.element.getIncidence().get(3).getPoint();

          } else if (countEdge == 3) {
            // The fourth edge
            edgeIntegrationPoint[0] = -1;
            edgeIntegrationPoint[1] = naturalCoords[0];

            p0 = this.element.getIncidence().get(3).getPoint();
            p1 = this.element.getIncidence().get(0).getPoint();

          }

          // The cartesian coordinates of the integration point:
          IVector cartesianCoords = this.element.getCartesianPointCoords(edgeIntegrationPoint);

          // The coordinates of the integration point in the global element's
          // parametric system:
          double[] naturalCoordsInGlobalElement = globalElement.getNaturalCoords(new IPoint3d(cartesianCoords.getElement(0), cartesianCoords.getElement(1), 0.0)).getCoords();

          // Calculating the global displacement to be imposed:

          IVector globalDisplacementOnPoint = this.getGlobalDisplacement(naturalCoordsInGlobalElement, globalElement, edgeIntegrationPoint);

          // 2) Calculating the traction vector from the global element

          IVector traction = this.getTractionFromGlobalElement(cartesianCoords, naturalCoordsInGlobalElement, globalElement, edgeIntegrationPoint);

          // 3) Computing the equivalent nodal forces:

          // Jacobian of the line integral: L/2
          double j = (p0.distance(p1)) / 2.0;

          // The shape functions of the local element:
          IMatrix n = this.getStateVariableFunctionMatrix(edgeIntegrationPoint, this.element.getIncidence());
          n.transpose();

          // Assembling the matrices for kappa calculation:

          IVector feqi_t = n.mul(traction);
          IVector feqi_d = n.mul(globalDisplacementOnPoint);

          feqi_t.scale(weights.getElement(i) * (j));
          feqi_d.scale(weights.getElement(i) * (j));

          for (int c = 0; c < feqi_t.getSize(); c++) {

            // First row of kappaMatrix: N * traction
            kappaMatrix.addElement(0, c, feqi_t.getElement(c));

            // Second row of kappaMatrix: N * u_G, to be multiplied by kappa
            kappaMatrix.addElement(1, c, feqi_d.getElement(c));
          }

          // 4) Calculating MT
          IVector mti = new IVector(globalElement.getNumberOfDegreesOfFreedom());
          double tx = traction.getElement(0);
          double ty = traction.getElement(1);

          IMatrix shapeFunction = ((EnrichedShape) globalElement.getShape()).getShapeFunction(naturalCoordsInGlobalElement, globalElement);

          IVector nx = shapeFunction.getRowInVectorForm(0);
          nx.scale(tx);

          IVector ny = shapeFunction.getRowInVectorForm(1);
          ny.scale(ty);

          int bx = 0;
          int by = 1;

          for (int a = 0; a < globalElement.getNumberOfDegreesOfFreedom(); a++) {

            if (a % 2 == 0) {
              if (a == 0) {
                mti.addElement(a, nx.getElement(a));
              } else {
                bx++;
                mti.addElement(a, nx.getElement(a - bx));
              }
            } else {
              if (a == 1) {
                mti.addElement(a, ny.getElement(a - 1));
              } else {
                by++;
                mti.addElement(a, ny.getElement(a - by));
              }
            }
          }

          mti.scale(weights.getElement(i) * (j));
          for (int c = 0; c < mti.getSize(); c++) {

            // Third row of kappaMatrix: mT vector:
            kappaMatrix.addElement(2, c, mti.getElement(c));
          }

          // Calculating MD
          IVector mdi = new IVector(globalElement.getNumberOfDegreesOfFreedom());
          double ux = globalDisplacementOnPoint.getElement(0);
          double uy = globalDisplacementOnPoint.getElement(1);

          IVector nx_ = shapeFunction.getRowInVectorForm(0);
          nx_.scale(ux);

          IVector ny_ = shapeFunction.getRowInVectorForm(1);
          ny_.scale(uy);

          int cx = 0;
          int cy = 1;

          for (int a = 0; a < globalElement.getNumberOfDegreesOfFreedom(); a++) {

            if (a % 2 == 0) {
              if (a == 0) {
                mdi.addElement(a, nx_.getElement(a));
              } else {
                cx++;
                mdi.addElement(a, nx_.getElement(a - cx));
              }
            } else {
              if (a == 1) {
                mdi.addElement(a, ny_.getElement(a - 1));
              } else {
                cy++;
                mdi.addElement(a, ny_.getElement(a - cy));
              }
            }
          }

          mdi.scale(weights.getElement(i) * (j));
          for (int c = 0; c < mdi.getSize(); c++) {

            // Fourth row of kappaMatrix: mD vector:
            kappaMatrix.addElement(3, c, mdi.getElement(c));
          }

        }

      }
    }
    return kappaMatrix;

  }

  /**
   * Returns the Rpm matrix for kappa calculation in global-local analysis,
   * considering triangular elements. Needs revision!
   * 
   * @author Lais Benevides, modified by Gabriela Fonseca
   */
  public IMatrix getMtKappaCalcTriangElem(ArrayList<Boolean> boundaryInfo, IMatrix integrationPoints, IVector weights) {

    // The number of DOFs of the local element:
    int sizelocal = ((GFemElement) this.element).getNumberOfDegreesOfFreedom();

    // The global element (father) of the local element:
    GFemElement globalElement = ((GFemElement) element.getElementValues(GFemElement.GLOBAL_ELEMENT));

    // The number of DOFs of the global element:
    int sizeglobal = globalElement.getNumberOfDegreesOfFreedom();

    int ncolum_matrix = 0;

    if (sizeglobal > sizelocal) {
      ncolum_matrix = sizeglobal;
    } else {
      ncolum_matrix = sizelocal;
    }

    IMatrix feq_mt_md = new IMatrix(4, ncolum_matrix);
    feq_mt_md.setZero();

    if (boundaryInfo.get(0) == true) {

      for (int i = 0; i < integrationPoints.getNumCol(); i++) {
        double[] naturalCoords = integrationPoints.getColumn(i).toDoubleArray();

        Shape l2 = new L2();
        IMatrix cNL2 = new IMatrix(2, 2);
        cNL2.setElement(0, 0, this.element.getIncidence().get(0).getX());
        cNL2.setElement(0, 1, this.element.getIncidence().get(0).getY());
        cNL2.setElement(1, 0, this.element.getIncidence().get(1).getX());
        cNL2.setElement(1, 1, this.element.getIncidence().get(1).getY());
        IVector pointL2 = new IVector(2);
        IVector nL2 = l2.getShapeFunction(naturalCoords, null);
        pointL2.mult(nL2, cNL2);

        double[] rst = this.element.getNaturalCoords(new IPoint3d(pointL2.getElement(0), pointL2.getElement(1), 0.0)).getCoords();
        Shape localShape = this.element.getShape().getOriginalShape();

        IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

        IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
        IVector femShapeFunction = localShape.getShapeFunction(rst, cN);
        glCoordFromLocalElemOld.mult(femShapeFunction, cN);

        IVector glCoordFromLocalElem = new IVector(3);
        for (int a = 0; a < 2; a++) {
          glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
        }
        glCoordFromLocalElem.setElement(2, 0);

        IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1));
        GFemElement masterElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));
        double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();

        double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
        IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
        for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
          nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
          nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
        }

        Shape masterShape = masterElement.getShape();
        IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
        IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);

        // C-calculing traction
        // IVector directionVector = new IVector(2);
        // directionVector.setElement(0, p0.getX() - p3.getX());
        // directionVector.setElement(1, p0.getY() - p3.getY());
        IVector directionVector = new IVector(2);
        directionVector.setElement(0, -1);
        directionVector.setElement(1, 0);
        IVector traction = masterElement.getPointTraction(natCoordFromMasterElem, directionVector);

        IPoint3d p0T = this.element.getIncidence().get(0).getPoint();
        IPoint3d p1T = this.element.getIncidence().get(1).getPoint();
        double j = p0T.distance(p1T) / 2;

        IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

        n.transpose();

        IVector feqi_t = n.mul(traction);
        IVector feqi_d = n.mul(displacementOnPoint);

        feqi_t.scale(weights.getElement(i) * (j));
        feqi_d.scale(weights.getElement(i) * (j));
        for (int c = 0; c < feqi_t.getSize(); c++) {
          feq_mt_md.addElement(0, c, feqi_t.getElement(c));
          feq_mt_md.addElement(1, c, feqi_d.getElement(c));
        }

        // Calculating MT
        IVector mti = new IVector(masterElement.getNumberOfDegreesOfFreedom());
        double tx = traction.getElement(0);
        double ty = traction.getElement(1);

        IVector nx = shapeFunction.getRowInVectorForm(0);
        nx.scale(tx);

        IVector ny = shapeFunction.getRowInVectorForm(1);
        ny.scale(ty);

        int bx = 0;
        int by = 1;

        for (int a = 0; a < masterElement.getNumberOfDegreesOfFreedom(); a++) {

          if (a % 2 == 0) {
            if (a == 0) {
              mti.addElement(a, nx.getElement(a));
            } else {
              bx++;
              mti.addElement(a, nx.getElement(a - bx));
            }
          } else {
            if (a == 1) {
              mti.addElement(a, ny.getElement(a - 1));
            } else {
              by++;
              mti.addElement(a, ny.getElement(a - by));
            }
          }
        }

        mti.scale(weights.getElement(i) * (j));
        for (int c = 0; c < mti.getSize(); c++) {
          feq_mt_md.addElement(2, c, mti.getElement(c));
        }

        // Calculating MD
        IVector mdi = new IVector(masterElement.getNumberOfDegreesOfFreedom());
        double ux = displacementOnPoint.getElement(0);
        double uy = displacementOnPoint.getElement(1);

        IVector nx_ = shapeFunction.getRowInVectorForm(0);
        nx_.scale(ux);

        IVector ny_ = shapeFunction.getRowInVectorForm(1);
        ny_.scale(uy);

        int cx = 0;
        int cy = 1;

        for (int a = 0; a < masterElement.getNumberOfDegreesOfFreedom(); a++) {

          if (a % 2 == 0) {
            if (a == 0) {
              mdi.addElement(a, nx_.getElement(a));
            } else {
              cx++;
              mdi.addElement(a, nx_.getElement(a - cx));
            }
          } else {
            if (a == 1) {
              mdi.addElement(a, ny_.getElement(a - 1));
            } else {
              cy++;
              mdi.addElement(a, ny_.getElement(a - cy));
            }
          }
        }

        mdi.scale(weights.getElement(i) * (j));
        for (int c = 0; c < mdi.getSize(); c++) {
          feq_mt_md.addElement(3, c, mdi.getElement(c));
        }
      }
    }

    if (boundaryInfo.get(1) == true) {
      for (int i = 0; i < integrationPoints.getNumCol(); i++) {
        double[] naturalCoords = integrationPoints.getColumn(i).toDoubleArray();

        Shape l2 = new L2();
        IMatrix cNL2 = new IMatrix(2, 2);
        cNL2.setElement(0, 0, this.element.getIncidence().get(1).getX());
        cNL2.setElement(0, 1, this.element.getIncidence().get(1).getY());
        cNL2.setElement(1, 0, this.element.getIncidence().get(2).getX());
        cNL2.setElement(1, 1, this.element.getIncidence().get(2).getY());
        IVector pointL2 = new IVector(2);
        IVector nL2 = l2.getShapeFunction(naturalCoords, null);
        pointL2.mult(nL2, cNL2);
        double[] rst = this.element.getNaturalCoords(new IPoint3d(pointL2.getElement(0), pointL2.getElement(1), 0.0)).getCoords();

        Shape localShape = this.element.getShape().getOriginalShape();

        IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

        IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
        IVector femShapeFunction = localShape.getShapeFunction(rst, cN);
        glCoordFromLocalElemOld.mult(femShapeFunction, cN);

        IVector glCoordFromLocalElem = new IVector(3);
        for (int a = 0; a < 2; a++) {
          glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
        }
        glCoordFromLocalElem.setElement(2, 0);

        IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1));
        GFemElement masterElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));
        double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();

        double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
        IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
        for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
          nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
          nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
        }

        Shape masterShape = masterElement.getShape();
        IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
        IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);

        // C-calculing traction
        // IVector directionVector = new IVector(2);
        // directionVector.setElement(0, p0.getX() - p3.getX());
        // directionVector.setElement(1, p0.getY() - p3.getY());
        IVector directionVector = new IVector(2);
        directionVector.setElement(0, -1);
        directionVector.setElement(1, 0);
        IVector traction = masterElement.getPointTraction(natCoordFromMasterElem, directionVector);

        IPoint3d p1T = this.element.getIncidence().get(1).getPoint();
        IPoint3d p2T = this.element.getIncidence().get(2).getPoint();
        double j = p1T.distance(p2T) / 2;

        IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

        n.transpose();

        IVector feqi_t = n.mul(traction);
        IVector feqi_d = n.mul(displacementOnPoint);
        feqi_t.scale(weights.getElement(i) * (j));
        feqi_d.scale(weights.getElement(i) * (j));
        for (int c = 0; c < feqi_t.getSize(); c++) {
          feq_mt_md.addElement(0, c, feqi_t.getElement(c));
          feq_mt_md.addElement(1, c, feqi_d.getElement(c));
        }
        // Calculating MT
        IVector mti = new IVector(masterElement.getNumberOfDegreesOfFreedom());
        double tx = traction.getElement(0);
        double ty = traction.getElement(1);

        IVector nx = shapeFunction.getRowInVectorForm(0);
        nx.scale(tx);

        IVector ny = shapeFunction.getRowInVectorForm(1);
        ny.scale(ty);

        int bx = 0;
        int by = 1;

        for (int a = 0; a < masterElement.getNumberOfDegreesOfFreedom(); a++) {

          if (a % 2 == 0) {
            if (a == 0) {
              mti.addElement(a, nx.getElement(a));
            } else {
              bx++;
              mti.addElement(a, nx.getElement(a - bx));
            }
          } else {
            if (a == 1) {
              mti.addElement(a, ny.getElement(a - 1));
            } else {
              by++;
              mti.addElement(a, ny.getElement(a - by));
            }
          }
        }

        mti.scale(weights.getElement(i) * (j));
        for (int c = 0; c < mti.getSize(); c++) {
          feq_mt_md.addElement(2, c, mti.getElement(c));
        }

        // Calculating MD
        IVector mdi = new IVector(masterElement.getNumberOfDegreesOfFreedom());
        double ux = displacementOnPoint.getElement(0);
        double uy = displacementOnPoint.getElement(1);

        IVector nx_ = shapeFunction.getRowInVectorForm(0);
        nx_.scale(ux);

        IVector ny_ = shapeFunction.getRowInVectorForm(1);
        ny_.scale(uy);

        int cx = 0;
        int cy = 1;

        for (int a = 0; a < masterElement.getNumberOfDegreesOfFreedom(); a++) {

          if (a % 2 == 0) {
            if (a == 0) {
              mdi.addElement(a, nx_.getElement(a));
            } else {
              cx++;
              mdi.addElement(a, nx_.getElement(a - cx));
            }
          } else {
            if (a == 1) {
              mdi.addElement(a, ny_.getElement(a - 1));
            } else {
              cy++;
              mdi.addElement(a, ny_.getElement(a - cy));
            }
          }
        }

        mdi.scale(weights.getElement(i) * (j));
        for (int c = 0; c < mdi.getSize(); c++) {
          feq_mt_md.addElement(3, c, mdi.getElement(c));
        }
      }
    }

    if (boundaryInfo.get(2) == true) {
      for (int i = 0; i < integrationPoints.getNumCol(); i++) {
        double[] naturalCoords = integrationPoints.getColumn(i).toDoubleArray();

        Shape l2 = new L2();
        IMatrix cNL2 = new IMatrix(2, 2);
        cNL2.setElement(0, 0, this.element.getIncidence().get(2).getX());
        cNL2.setElement(0, 1, this.element.getIncidence().get(2).getY());
        cNL2.setElement(1, 0, this.element.getIncidence().get(0).getX());
        cNL2.setElement(1, 1, this.element.getIncidence().get(0).getY());
        IVector pointL2 = new IVector(2);
        IVector nL2 = l2.getShapeFunction(naturalCoords, null);
        pointL2.mult(nL2, cNL2);
        double[] rst = this.element.getNaturalCoords(new IPoint3d(pointL2.getElement(0), pointL2.getElement(1), 0.0)).getCoords();
        Shape localShape = this.element.getShape().getOriginalShape();

        IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

        IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
        IVector femShapeFunction = localShape.getShapeFunction(rst, cN);
        glCoordFromLocalElemOld.mult(femShapeFunction, cN);

        IVector glCoordFromLocalElem = new IVector(3);
        for (int a = 0; a < 2; a++) {
          glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
        }
        glCoordFromLocalElem.setElement(2, 0);

        IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1));
        GFemElement masterElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));
        double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();

        double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
        IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
        for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
          nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
          nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
        }

        Shape masterShape = masterElement.getShape();
        IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
        IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);

        // C-calculing traction
        // IVector directionVector = new IVector(2);
        // directionVector.setElement(0, p0.getX() - p3.getX());
        // directionVector.setElement(1, p0.getY() - p3.getY());
        IVector directionVector = new IVector(2);
        directionVector.setElement(0, -1);
        directionVector.setElement(1, 0);
        IVector traction = masterElement.getPointTraction(natCoordFromMasterElem, directionVector);

        IPoint3d p0T = this.element.getIncidence().get(0).getPoint();
        IPoint3d p2T = this.element.getIncidence().get(2).getPoint();
        double j = p2T.distance(p0T) / 2;

        IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());
        n.transpose();

        IVector feqi_t = n.mul(traction);
        IVector feqi_d = n.mul(displacementOnPoint);
        feqi_t.scale(weights.getElement(i) * (j));
        feqi_d.scale(weights.getElement(i) * (j));
        for (int c = 0; c < feqi_t.getSize(); c++) {
          feq_mt_md.addElement(0, c, feqi_t.getElement(c));
          feq_mt_md.addElement(1, c, feqi_d.getElement(c));
        }

        // Calculating MT
        IVector mti = new IVector(masterElement.getNumberOfDegreesOfFreedom());
        double tx = traction.getElement(0);
        double ty = traction.getElement(1);

        IVector nx = shapeFunction.getRowInVectorForm(0);
        nx.scale(tx);

        IVector ny = shapeFunction.getRowInVectorForm(1);
        ny.scale(ty);

        int bx = 0;
        int by = 1;

        for (int a = 0; a < masterElement.getNumberOfDegreesOfFreedom(); a++) {

          if (a % 2 == 0) {
            if (a == 0) {
              mti.addElement(a, nx.getElement(a));
            } else {
              bx++;
              mti.addElement(a, nx.getElement(a - bx));
            }
          } else {
            if (a == 1) {
              mti.addElement(a, ny.getElement(a - 1));
            } else {
              by++;
              mti.addElement(a, ny.getElement(a - by));
            }
          }
        }

        mti.scale(weights.getElement(i) * (j));
        for (int c = 0; c < mti.getSize(); c++) {
          feq_mt_md.addElement(2, c, mti.getElement(c));
        }

        // Calculating MD
        IVector mdi = new IVector(masterElement.getNumberOfDegreesOfFreedom());
        double ux = displacementOnPoint.getElement(0);
        double uy = displacementOnPoint.getElement(1);

        IVector nx_ = shapeFunction.getRowInVectorForm(0);
        nx_.scale(ux);

        IVector ny_ = shapeFunction.getRowInVectorForm(1);
        ny_.scale(uy);

        int cx = 0;
        int cy = 1;

        for (int a = 0; a < masterElement.getNumberOfDegreesOfFreedom(); a++) {

          if (a % 2 == 0) {
            if (a == 0) {
              mdi.addElement(a, nx_.getElement(a));
            } else {
              cx++;
              mdi.addElement(a, nx_.getElement(a - cx));
            }
          } else {
            if (a == 1) {
              mdi.addElement(a, ny_.getElement(a - 1));
            } else {
              cy++;
              mdi.addElement(a, ny_.getElement(a - cy));
            }
          }
        }

        mdi.scale(weights.getElement(i) * (j));
        for (int c = 0; c < mdi.getSize(); c++) {
          feq_mt_md.addElement(3, c, mdi.getElement(c));
        }

      }
    }
    return feq_mt_md;

  }

  /**
   * Returns the value of the outward normal of the element in the desired
   * point. NOTE: Works only for regular meshes.
   * 
   * @author Gabriela Fonseca
   * @param point the desired point.
   * @param element the desired element
   * @return A IVector containing the values of the outward normal.
   */
  public IVector getNormal(IPoint3d currentPoint, Element globalElement) {

    IVector vNormal = new IVector(2);

    HalfEdgeDataStructure globalElementHeds = this.getElementHalfEdgeDataStructure(globalElement);

    LinkedList<Edge> edgesList = globalElementHeds.getEdgesList();

    for (Edge edge : edgesList) {
      Vertex v1 = edge.getVStart();
      Vertex v2 = edge.getVEnd();

      IPoint3d p1 = v1.getCoords();
      IPoint3d p2 = v2.getCoords();

      if (ComputationalGeometry.isPointOnStraightLine(currentPoint, p1, p2)) {

        // Check if the edge is horizontal:

        if (Math.abs(p1.getY() - p2.getY()) < 1e-6) {

          // Check if it is the bottom edge:

          HalfEdge leftHalfEdge = edge.getLeftHalfEdge();

          Vertex aux = leftHalfEdge.getVertex();

          if (aux.getCoords().getX() >= p1.getX() && aux.getCoords().getX() >= p2.getX()) {
            // Bottom edge
            vNormal.setElement(0, 0.0);
            vNormal.setElement(1, -1.0);
            break;
          } else {
            // Top edge
            vNormal.setElement(0, 0.0);
            vNormal.setElement(1, 1.0);
            break;

          }

        } else {
          // Vertical edge

          // Check if it is the left edge:

          HalfEdge leftHalfEdge = edge.getLeftHalfEdge();

          Vertex aux = leftHalfEdge.getVertex();

          if (aux.getCoords().getY() <= p1.getY() && aux.getCoords().getY() <= p2.getY()) {
            // Left edge
            vNormal.setElement(0, -1.0);
            vNormal.setElement(1, 0.0);
            break;
          } else {
            // Right edge
            vNormal.setElement(0, 1.0);
            vNormal.setElement(1, 0.0);
            break;

          }

        }
      }

    }

    vNormal.scale(1 / vNormal.norm());
    return vNormal;

  }

  /**
   * Returns a Half Edge Data Structure (HEDS) of an Elment. This HEDS can be
   * used to perform geometric operations more easily. For example: get the
   * boundary of the domain.
   * <p>
   * *NOTE*: Works for FEM based Insane models. The filling of the HEDS here
   * might fail for other models (not sure).
   * 
   * @author Humberto Monteiro and Gabriela Fonseca
   * @return A Half Edge Data Structure of the inputed Element.
   */
  public HalfEdgeDataStructure getElementHalfEdgeDataStructure(Element element) {
    HalfEdgeDataStructure heds = new HalfEdgeDataStructure();

    // Fill vertices list

    int numNodes = element.getIncidence().size();
    for (int i = 0; i < numNodes; i++) {
      String id = element.getIncidence().get(i).getLabel();
      double[] coordsVector = element.getIncidence().get(i).getCoords();
      IPoint3d coordsIpoint = new IPoint3d(coordsVector);
      Vertex vertex = new Vertex(id, coordsIpoint);
      heds.getVerticesList().add(i, vertex);
    }

    // Fill edge, loop and face lists

    LinkedList<Vertex> vertices = new LinkedList<Vertex>();
    ArrayList<ElementNode> incidence = element.getIncidence();
    for (int j = 0; j < incidence.size(); j++) {

      Vertex vertex = heds.getVerticesList().get(j);
      vertices.add(vertex);
    }
    heds.fillHalfEdgeDataStructureFromFace(vertices, element.getLabel());

    return heds;
  }

  /**
   * Returns global element displacements in the desired point.
   * 
   * @author Gabriela Fonseca
   * @param naturalCoordsInGlobalElement the natural coordinates of the point
   * @param globalElement the global (father) element
   * @return
   */
  public IVector getGlobalDisplacement(double[] naturalCoordsInGlobalElement, Element globalElement, double[] naturalCoordsInLocalElement) {

    // The shape functions of the global element
    // Aqui: this.element no ciclo 2, globalElement no ciclo 1
    // enrichedShape precisa manter isStep3
    IMatrix globalElmShapeFunction = null;

    // Setting step 3:
    // if (((GFemElement) this.element).isCycle2()) {
    // ((GFemElement) globalElement).setElementValues(GFemElement.STEP_GL, 3);
    //
    // globalElmShapeFunction = ((EnrichedShape)
    // globalElement.getShape()).getShapeFunction(naturalCoordsInLocalElement,
    // this.element);
    //
    // } else {
    globalElmShapeFunction = ((EnrichedShape) globalElement.getShape()).getShapeFunction(naturalCoordsInGlobalElement, globalElement);
    // }

    // An auxiliary matrix:
    IMatrix identity_Aux = new IMatrix(IMatrix.identity(3));

    // Nodal coordinates matrix of the global element:
    IMatrix cN = globalElement.getCartesianNodalCoordsMatrix();

    // Rearranging the shape functions:

    IMatrix shapeFunc = globalElement.getAnalysisModel().getStateVariablesOperator(identity_Aux, globalElmShapeFunction, cN);

    // The nodal displacements of the global element:
    IVector nodalDisplacementsGlobalElm = new IVector(globalElement.getStateVariables());

    // The global displacements in the integration point:
    IVector globalDisplacementOnPoint = shapeFunc.mul(nodalDisplacementsGlobalElm);

    // if (((GFemElement) this.element).isCycle2()) {
    // ((GFemElement) globalElement).setElementValues(GFemElement.STEP_GL, 2);
    // }

    return globalDisplacementOnPoint;

  }

  /**
   * Returns the traction vector calculated in the global element
   * 
   * @author Gabriela Fonseca
   * @param cartesianCoords The cartesian coordinates of the desired point
   * @param naturalCoordsInGlobalElement The natural coordinates of the desired
   *          point
   * @param globalElement The global (father) element
   * @return
   */
  public IVector getTractionFromGlobalElement(IVector cartesianCoords, double[] naturalCoordsInGlobalElement, Element globalElement, double[] naturalCoordsInLocalElement) {

    IVector stresses = new IVector(3);
    IVector traction = null;

    // Setting step 3:

    // Transferring the recovered stresses:

    if (((GFemElement) globalElement).isTransferRecovSolution()) {

      stresses = ((GFemElement) globalElement).getRecoveredStressesAtGaussPoint(naturalCoordsInGlobalElement, cartesianCoords);

      // Transferring the Discontinuous stress field:
    } else if (((GFemElement) globalElement).isTransferDiscontinuousStresses()) {

      IVector currentElementStresses = null;
      try {

        // if (((GFemElement) this.element).isCycle2()) {
        // ((GFemElement) globalElement).setElementValues(GFemElement.STEP_GL,
        // 3);
        // currentElementStresses =
        // this.element.getPointDualInternalVariables(naturalCoordsInLocalElement);
        // }
        //
        // else {
        currentElementStresses = globalElement.getPointDualInternalVariables(naturalCoordsInGlobalElement);
        // }

      } catch (Exception e) {
        e.printStackTrace();
      }
      stresses = currentElementStresses;

      // Transferring the Average stress field:
    } else if (((GFemElement) globalElement).isTransferAverageStresses()) {

      IVector currentElementStresses = null;
      try {
        currentElementStresses = globalElement.getPointDualInternalVariables(naturalCoordsInGlobalElement);
      } catch (Exception e) {
        e.printStackTrace();
      }
      IVector neighborElementStresses = this.getNeighborStresses(globalElement, cartesianCoords);
      IVector sum = currentElementStresses.add2(neighborElementStresses);
      IVector meanStresses = sum.scale2(0.5);
      stresses = meanStresses;
    }

    // Assembling the stress tensor at the integration point:

    IMatrix stressTensor = new IMatrix(2, 2);
    stressTensor.setElement(0, 0, stresses.getElement(0)); // sigma_xx
    stressTensor.setElement(0, 1, stresses.getElement(2)); // sigma_xy
    stressTensor.setElement(1, 0, stresses.getElement(2)); // sigma_xy
    stressTensor.setElement(1, 1, stresses.getElement(1)); // sigma_yy

    // The outward normal vector:
    IVector normal = this.getNormal(new IPoint3d(cartesianCoords.getElement(0), cartesianCoords.getElement(1), 0.0), globalElement);

    // Calculating the traction vector:

    traction = stressTensor.mul(normal);

    // Setting step 2:

    // if (((GFemElement) this.element).isCycle2()) {
    // ((GFemElement) globalElement).setElementValues(GFemElement.STEP_GL, 2);
    // }

    return traction;
  }

  // GMF END

  /**
   * Obtains the equivalent nodal values based on the integration of the state
   * variable shape function matrix times the prescribed dual value vector.
   * 
   * @return A vector with the Equivalent Nodal value
   */
  public IVector getEquivalentNodalValues() {

    IVector feq = new IVector(this.element.getNumberOfDegreesOfFreedom());
    feq.zero();

    IMatrix integrationPointsNaturalCoords = ((NaturalCoordsShape) this.elmValue.getShape()).getIntegrationPointsNaturalCoords();
    IVector integrationPointsWeights = ((NaturalCoordsShape) this.elmValue.getShape()).getIntegrationPointsWeights();

    for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
      double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

      double[] rst = getParentElementNaturalCoords(naturalCoords);

      IMatrix n = this.getStateVariableFunctionMatrix(rst);

      IVector value = this.getValueVector(naturalCoords);

      double j = this.getTransformationFactor(naturalCoords);

      if (element.getAnalysisModel() instanceof Axisymmetric) {
        j *= this.getAxisymmetricFactor(naturalCoords);
      }
      n.transpose();
      IVector feqi = n.mul(value);
      feqi.scale(integrationPointsWeights.getElement(i) * (j));
      feq.add(feqi); // adds the contribution of each Gauss point
    }
    return feq;
  }

  /**
   * Returns the transformation factor to the natural system and cartesian
   * system.
   * 
   * @param naturalCoords The natural coordinates of the a point
   * @return the transformation factor to the natural system and cartesian
   *         system.
   */
  public double getTransformationFactor(double[] naturalCoords) {
    return 1.0;
  }

  /**
   * Mounts the state variable function matrix.
   * 
   * @param naturalCoords The natural coordinates of the a point
   * @return the state variable function matrix
   */
  public IMatrix getStateVariableFunctionMatrix(double[] naturalCoords) {
    IMatrix cN = null;
    IMatrix localDerivates = this.element.getShape().getDerivedShapeFunction(naturalCoords, cN);
    IVector shape = this.element.getShape().getShapeFunction(naturalCoords, cN);
    IMatrix n = this.element.getAnalysisModel().getStateVariablesOperator(localDerivates, shape, cN);
    return n;
  }

  /**
   * getStateVariableFunctionMatrix.
   * 
   * @param naturalCoords natural coords
   * @param incidence incidence.
   * @return state variables.
   */
  public IMatrix getStateVariableFunctionMatrix(double[] naturalCoords, ArrayList<ElementNode> incidence) {
    int numberOfNodes = incidence.size();
    int problemDimension = element.getNode(0).getDofLables().getSize();
    // Attention!! Taking problem dimension from number of dof labels in the
    // first node from
    // element!!
    IMatrix cN = new IMatrix(numberOfNodes, problemDimension);
    for (int i = 0; i < numberOfNodes; i++) {
      if (problemDimension == 1) {
        cN.setElement(i, 0, incidence.get(i).getNode().getPoint().getX());
      } else if (problemDimension == 2) {
        cN.setElement(i, 0, incidence.get(i).getNode().getPoint().getX());
        cN.setElement(i, 1, incidence.get(i).getNode().getPoint().getY());
      } else if (problemDimension == 3) {
        cN.setElement(i, 0, incidence.get(i).getNode().getPoint().getX());
        cN.setElement(i, 1, incidence.get(i).getNode().getPoint().getY());
        cN.setElement(i, 2, incidence.get(i).getNode().getPoint().getZ());
      }
    }

    // IVector naturalCoordsInGlobalCoords =
    // this.element.getCartesianPointCoords(naturalCoords);
    IMatrix localDerivates = ((EnrichedShape) this.element.getShape()).getDerivedShapeFunction(naturalCoords, this.element);
    IMatrix shape = ((EnrichedShape) this.element.getShape()).getShapeFunction(naturalCoords, this.element);
    IMatrix n = this.element.getAnalysisModel().getStateVariablesOperator(cN, shape, cN);
    return n;
  }

  /**
   * Returns axisymetric factor.
   * 
   * @param naturalCoords natural coords
   * @return axisymetric factor
   */
  private double getAxisymmetricFactor(double[] naturalCoords) {
    int nValues = this.elmValue.getPointValuesList().size();
    IVector vectorX = new IVector(nValues);
    PointValue pf;
    ListIterator<PointValue> pointValues = this.elmValue.getPointValuesList().listIterator();
    int a = 0;
    while (pointValues.hasNext()) {
      pf = pointValues.next();
      vectorX.setElement(a, pf.getCoord().getX());
      a++;
    }

    IVector n = this.elmValue.getShape().getShapeFunction(naturalCoords, null);
    double x = n.dot(vectorX);
    return x;
  }

  /**
   * Mounts the dual variable vector using an interpolation function.
   * 
   * @param naturalCoords The natural coordinates of the a point
   * @return the dual variable vector using an interpolation function
   */
  private IVector getValueVector(double[] naturalCoords) {
    IVector valueFunction = (this.elmValue.getShape()).getShapeFunction(naturalCoords, null);
    int nvalues = valueFunction.getSize();

    // if ((Boolean)
    // this.element.getElementValues("VALUES_INTERPOLATION_FROM_ELEMENT")) {
    // IMatrix cartesianNodalCoordsMatrix =
    // this.element.getLocalCartesianNodalCoordsMatrix();
    // IVector natCoordsInGlobCoords =
    // this.element.getCartesianPointCoords(naturalCoords);
    // ArrayList<ElementNode> incidence = new ArrayList<ElementNode>();
    // incidence = this.element.getIncidence();
    // loadFunction = ((GFemElement)
    // this.element).getShape().getShapeFunction(naturalCoords,
    // natCoordsInGlobCoords, cartesianNodalCoordsMatrix, incidence);
    // nloads = loadFunction.getSize();
    // }

    int ngdl = this.element.getIncidence().get(0).getDofLables().getSize();
    IVector t = new IVector(ngdl);
    for (int i = 0; i < ngdl; i++) { // for all degrees of freedom (DOF)
      IVector tnodal = new IVector(nvalues); // for each DOF, stores the
      // values of all point
      // values
      ListIterator<PointValue> pfs = this.elmValue.getPointValuesList().listIterator();
      int k = 0;
      while (pfs.hasNext()) {
        PointValue pf;
        pf = pfs.next();
        tnodal.setElement(k, ((pf.getValues()).getDoublePointValue(i))); // for
                                                                         // all
                                                                         // point
                                                                         // values,
                                                                         // puts
                                                                         // in k
                                                                         // position
                                                                         // of
                                                                         // tNi
                                                                         // the
                                                                         // values
                                                                         // associated
                                                                         // with
                                                                         // DOF
                                                                         // i
        k++;
      }
      double ti = valueFunction.dot(tnodal);
      t.setElement(i, ti);
    }
    return t;
  }

  /**
   * Obtains the natural coordinates of a point in the parent element system.
   * 
   * @param naturalCoords The natural coordinates of the a point
   * @return the natural coordinates of a point in the parent element system
   */
  public double[] getParentElementNaturalCoords(double[] naturalCoords) {
    PointValue pf;
    IVector n = new IVector(this.elmValue.getPointValuesList().size());
    IVector xp = new IVector(this.elmValue.getPointValuesList().size());
    IVector yp = new IVector(this.elmValue.getPointValuesList().size());
    IVector zp = new IVector(this.elmValue.getPointValuesList().size());

    n.zero();
    n = (this.elmValue.getShape()).getShapeFunction(naturalCoords, null);
    ListIterator<PointValue> pfs = this.elmValue.getPointValuesList().listIterator();
    int i = 0;
    while (pfs.hasNext()) {
      pf = pfs.next();
      xp.setElement(i, ((pf.getCoord()).getX()));
      yp.setElement(i, ((pf.getCoord()).getY()));
      zp.setElement(i, ((pf.getCoord()).getZ()));
      i++;
    }
    double x = n.dot(xp);
    double y = n.dot(yp);
    double z = n.dot(zp);

    return this.element.getNaturalCoords(new IPoint3d(x, y, z)).getCoords();
  }

  /**
   * Returns the element.
   * 
   * @return the element
   */
  public Element getElement() {
    return element;
  }

  /**
   * Sets the element.
   * 
   * @param element the element to set
   */
  public void setElement(Element element) {
    this.element = element;
  }

  /**
   * Returns the elmValue.
   * 
   * @return the elmValue
   */
  public ElementValue getElmValue() {
    return elmValue;
  }

  /**
   * Sets the elmValue.
   * 
   * @param elmValue the elmValue to set
   */
  public void setElmValue(ElementValue elmValue) {
    this.elmValue = elmValue;
  }

  /**
   * Returns the Asymptotic Solution for mode I in the gauss point. See Section
   * 6.2 of "Efficient and Accurate Stress Recovery Procedure and A-Posteriori
   * Error Estimator for the Stable Generalized/Extended Finite Element Method"
   * by Lins et al. (2019).
   * 
   * @author Gabriela Fonseca
   */
  public IVector getAsymptoticSolutionMode1(double[] naturalCoords, GFemElement element) {

    // Cartesian coordinates:
    IVector cartesianCoordinates = element.getCartesianPointCoords(naturalCoords);

    // Polar coordinates:
    ArrayList<Double> polarCoordinates = this.getPolarCoordinates(cartesianCoordinates);

    double r = polarCoordinates.get(0);

    double theta = polarCoordinates.get(1);

    if (theta > Math.PI) {
      theta = theta - 2.0 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2.0 * Math.PI;
    }

    // Stress components for mode I:

    double sigma_xx_1 = (1.0 / (4.0 * Math.sqrt(r))) * (3.0 * Math.cos(0.5 * theta) + Math.cos(2.5 * theta));
    double sigma_yy_1 = (1.0 / (4.0 * Math.sqrt(r))) * (5.0 * Math.cos(0.5 * theta) - Math.cos(2.5 * theta));
    double sigma_xy_1 = (1.0 / (4.0 * Math.sqrt(r))) * (Math.sin(2.5 * theta) - Math.sin(0.5 * theta));

    IVector exactStresses = new IVector(3);

    exactStresses.setElement(0, sigma_xx_1);
    exactStresses.setElement(1, sigma_yy_1);
    exactStresses.setElement(2, sigma_xy_1);

    return exactStresses;
  }

  /**
   * Returns the Asymptotic Solution for mode II in the gauss point. See Section
   * 6.2 of "Efficient and Accurate Stress Recovery Procedure and A-Posteriori
   * Error Estimator for the Stable Generalized/Extended Finite Element Method"
   * by Lins et al. (2019).
   * 
   * @author Gabriela Fonseca
   */
  public IVector getAsymptoticSolutionMode2(double[] naturalCoords, GFemElement element) {

    // Cartesian coordinates:
    IVector cartesianCoordinates = element.getCartesianPointCoords(naturalCoords);

    // Polar coordinates:
    ArrayList<Double> polarCoordinates = this.getPolarCoordinates(cartesianCoordinates);

    double r = polarCoordinates.get(0);

    double theta = polarCoordinates.get(1);

    if (theta > Math.PI) {
      theta = theta - 2.0 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2.0 * Math.PI;
    }

    // Stress components for mode II:

    double sigma_xx_2 = (-1.0 / (4.0 * Math.sqrt(r))) * (7.0 * Math.sin(0.5 * theta) + Math.sin(2.5 * theta));
    double sigma_yy_2 = (1.0 / (4.0 * Math.sqrt(r))) * (-1.0 * Math.sin(0.5 * theta) + Math.sin(2.5 * theta));
    double sigma_xy_2 = (1.0 / (4.0 * Math.sqrt(r))) * (Math.cos(2.5 * theta) + 3.0 * Math.cos(0.5 * theta));

    IVector exactStresses = new IVector(3);

    exactStresses.setElement(0, sigma_xx_2);
    exactStresses.setElement(1, sigma_yy_2);
    exactStresses.setElement(2, sigma_xy_2);

    return exactStresses;
  }

  /**
   * Returns the polar coordinates of the point. See Appendix A of the phd
   * thesis of Rafael Marques Lins.
   * 
   * @author Gabriela Fonseca
   * @param cartesianCoordinates vector in global cartesian coordinates
   */
  public ArrayList<Double> getPolarCoordinates(IVector cartesianCoordinates) {

    double theta0 = 0.0;
    double XcrackTip = 0.5;
    double YcrackTip = 0.5;

    double Xp = cartesianCoordinates.getElement(0);
    double Yp = cartesianCoordinates.getElement(1);

    double cosTheta0 = Math.cos(theta0);
    double sinTheta0 = Math.sin(theta0);

    // 1) Local coordinates x and y from global coordinates X and Y:

    double xp = (Xp - XcrackTip) * cosTheta0 + (Yp - YcrackTip) * sinTheta0;
    double yp = -(Xp - XcrackTip) * sinTheta0 + (Yp - YcrackTip) * cosTheta0;

    // 2) Polar coordinates r and theta from local coordinates x and y:

    double r = Math.sqrt(Math.pow(xp, 2) + Math.pow(yp, 2));

    double theta;

    if (Math.abs(xp) < 1E-6) {
      theta = 0.0;
    } else {

      theta = Math.acos(xp / r);

    }

    // Correcting theta in the 3rd and 4th quadrants:

    if (xp < 0 & yp < 0) { // 3rd quadrant

      theta = 2.0 * Math.PI - theta;

    } else if (xp > 0 & yp < 0) { // 4th quadrant

      theta = 2.0 * Math.PI - theta;

    } else if (Math.abs(xp) < 1E-9 & yp < 0) {

      theta = 3.0 * Math.PI / 2.0;
    }

    // Storing r and theta
    ArrayList<Double> polarCoords = new ArrayList<Double>();
    polarCoords.add(r);
    polarCoords.add(theta);

    return polarCoords;
  }

  /**
   * Returns the Asymptotic Solution in the gauss point. See Section 6.2 of
   * "Efficient and Accurate Stress Recovery Procedure and A-Posteriori Error
   * Estimator for the Stable Generalized/Extended Finite Element Method" by
   * Lins et al. (2019).
   * 
   * @author Gabriela Fonseca
   */
  public IVector getAsymptoticSolutionMixedMode(double[] naturalCoords, GFemElement element) {

    IVector modeI = this.getAsymptoticSolutionMode1(naturalCoords, element);
    IVector modeII = this.getAsymptoticSolutionMode2(naturalCoords, element);

    IVector mixedMode = new IVector(3);
    mixedMode.add(modeI, modeII);

    return mixedMode;
  }

  /**
   * Returns the element that shares the edge with the current element at the
   * current integration point.
   * 
   * @author Gabriela Fonseca
   * @param cartesianCoords the cartesian coordinates of the integration point
   * @param neighbors a list with all the elements around the current element.
   */
  public Element getNeighborElement(IVector cartesianCoords, ArrayList<Element> neighbors) {
    Element neighbor = null;

    IPoint3d cartesianPoint = new IPoint3d(cartesianCoords.getElement(0), cartesianCoords.getElement(1), cartesianCoords.getElement(2));

    for (Element auxElement : neighbors) {

      ArrayList<IPoint3d> incidence = auxElement.getVertices2();
      if (ComputationalGeometry.isPointOnPolygon(cartesianPoint, incidence)) {

        neighbor = auxElement;
        break;
      }
    }

    return neighbor;
  }

  /**
   * Returns the stresses at the specified point, calculated in the neighbor
   * element (the element that shares the edge with the current element).
   * 
   * @author Gabriela Fonseca
   * @param globalElement The current element
   * @param cartesianCoords Cartesian coordinates of the integration point
   */
  public IVector getNeighborStresses(Element globalElement, IVector cartesianCoords) {
    IVector neighborStresses = null;

    ArrayList<Element> allNeighbors = (ArrayList<Element>) globalElement.getElementValues(GFemElement.NEIGHBORS);
    Element neighborElement = this.getNeighborElement(cartesianCoords, allNeighbors);

    // System.out.println("ELEMENTO: " + globalElement.getLabel() + " PONTO: " +
    // cartesianCoords.getElement(0) + ", " + cartesianCoords.getElement(1) + "
    // VIZINHO: " + neighborElement.getLabel());

    double[] naturalCoordsInNeighborElement = neighborElement.getNaturalCoords(new IPoint3d(cartesianCoords.getElement(0), cartesianCoords.getElement(1), 0.0)).getCoords();
    try {

      neighborStresses = neighborElement.getPointDualInternalVariables(naturalCoordsInNeighborElement);

    } catch (Exception e) {
      e.printStackTrace();
    }
    return neighborStresses;
  }

  /**
   * Returns the Asymptotic Solution for mode I in the gauss point. See Section
   * 6.2 of "Efficient and Accurate Stress Recovery Procedure and A-Posteriori
   * Error Estimator for the Stable Generalized/Extended Finite Element Method"
   * by Lins et al. (2019).
   * 
   * @author Gabriela Fonseca
   */
  public IVector getAsymptoticSolutionMode1(IVector cartesianCoordinates) {

    double theta0 = 0.0;
    double XcrackTip = 0.5;
    double YcrackTip = 0.5;

    // Cartesian coordinates:

    // Polar coordinates:
    ArrayList<Double> polarCoordinates = this.getPolarCoordinates(cartesianCoordinates, theta0, XcrackTip, YcrackTip);

    double r = polarCoordinates.get(0);

    double theta = polarCoordinates.get(1);

    if (theta > Math.PI) {
      theta = theta - 2.0 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2.0 * Math.PI;
    }

    // Stress components for mode I:

    double sigma_xx_1 = (1.0 / (4.0 * Math.sqrt(r))) * (3.0 * Math.cos(0.5 * theta) + Math.cos(2.5 * theta));
    double sigma_yy_1 = (1.0 / (4.0 * Math.sqrt(r))) * (5.0 * Math.cos(0.5 * theta) - Math.cos(2.5 * theta));
    double sigma_xy_1 = (1.0 / (4.0 * Math.sqrt(r))) * (Math.sin(2.5 * theta) - Math.sin(0.5 * theta));

    // Assembling the Cauchy tensor
    IMatrix stressTensor = new IMatrix(2, 2);
    stressTensor.setElement(0, 0, sigma_xx_1);
    stressTensor.setElement(1, 1, sigma_yy_1);
    stressTensor.setElement(0, 1, sigma_xy_1);
    stressTensor.setElement(1, 0, sigma_xy_1);

    // Calculating the traction vector:
    IVector normal = this.getNormal(new IPoint3d(cartesianCoordinates.getElement(0), cartesianCoordinates.getElement(1), cartesianCoordinates.getElement(2)), this.element);
    IVector t = stressTensor.mul(normal);

    return t;
  }

  /**
   * Returns the Asymptotic Solution for mode II in the gauss point. See Section
   * 6.2 of "Efficient and Accurate Stress Recovery Procedure and A-Posteriori
   * Error Estimator for the Stable Generalized/Extended Finite Element Method"
   * by Lins et al. (2019).
   * 
   * @author Gabriela Fonseca
   */
  public IVector getAsymptoticSolutionMode2(IVector cartesianCoordinates) {

    double theta0 = 0.0;
    double XcrackTip = 0.5;
    double YcrackTip = 0.5;

    // Cartesian coordinates:

    // Polar coordinates:
    ArrayList<Double> polarCoordinates = this.getPolarCoordinates(cartesianCoordinates, theta0, XcrackTip, YcrackTip);

    double r = polarCoordinates.get(0);

    double theta = polarCoordinates.get(1);

    if (theta > Math.PI) {
      theta = theta - 2.0 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2.0 * Math.PI;
    }

    // Stress components for mode II:

    double sigma_xx_2 = (-1.0 / (4.0 * Math.sqrt(r))) * (7.0 * Math.sin(0.5 * theta) + Math.sin(2.5 * theta));
    double sigma_yy_2 = (1.0 / (4.0 * Math.sqrt(r))) * (-1.0 * Math.sin(0.5 * theta) + Math.sin(2.5 * theta));
    double sigma_xy_2 = (1.0 / (4.0 * Math.sqrt(r))) * (Math.cos(2.5 * theta) + 3.0 * Math.cos(0.5 * theta));

    // Assembling the Cauchy tensor
    IMatrix stressTensor = new IMatrix(2, 2);
    stressTensor.setElement(0, 0, sigma_xx_2);
    stressTensor.setElement(1, 1, sigma_yy_2);
    stressTensor.setElement(0, 1, sigma_xy_2);
    stressTensor.setElement(1, 0, sigma_xy_2);

    // Calculating the traction vector:
    IVector normal = this.getNormal(new IPoint3d(cartesianCoordinates.getElement(0), cartesianCoordinates.getElement(1), cartesianCoordinates.getElement(2)), this.element);
    IVector t = stressTensor.mul(normal);

    return t;

  }

  /**
   * Returns the Asymptotic Solution for mixed mode in the gauss point. See
   * Section 6.2 of "Efficient and Accurate Stress Recovery Procedure and
   * A-Posteriori Error Estimator for the Stable Generalized/Extended Finite
   * Element Method" by Lins et al. (2019).
   * 
   * @author Gabriela Fonseca
   */
  public IVector getAsymptoticSolutionMixedMode(IVector cartesianCoordinates) {

    IVector modeI = this.getAsymptoticSolutionMode1(cartesianCoordinates);
    IVector modeII = this.getAsymptoticSolutionMode2(cartesianCoordinates);

    IVector mixedMode = new IVector(2);
    mixedMode.add(modeI, modeII);

    return mixedMode;
  }

  /**
   * Returns the polar coordinates of the point. See Appendix A of the phd
   * thesis of Rafael Marques Lins.
   * 
   * @author Gabriela Fonseca
   * @param cartesianCoordinates vector in global cartesian coordinates
   */
  public ArrayList<Double> getPolarCoordinates(IVector cartesianCoordinates, double theta0, double XcrackTip, double YcrackTip) {

    double Xp = cartesianCoordinates.getElement(0);
    double Yp = cartesianCoordinates.getElement(1);

    double cosTheta0 = Math.cos(theta0);
    double sinTheta0 = Math.sin(theta0);

    // 1) Local coordinates x and y from global coordinates X and Y:

    double xp = (Xp - XcrackTip) * cosTheta0 + (Yp - YcrackTip) * sinTheta0;
    double yp = -(Xp - XcrackTip) * sinTheta0 + (Yp - YcrackTip) * cosTheta0;

    // 2) Polar coordinates r and theta from local coordinates x and y:

    double r = Math.sqrt(Math.pow(xp, 2) + Math.pow(yp, 2));

    double theta;

    if (Math.abs(xp) < 1E-6) {
      theta = 0.0;
    } else {

      theta = Math.acos(xp / r);

    }

    // Correcting theta in the 3rd and 4th quadrants:

    if (xp < 0 & yp < 0) { // 3rd quadrant

      theta = 2.0 * Math.PI - theta;

    } else if (xp > 0 & yp < 0) { // 4th quadrant

      theta = 2.0 * Math.PI - theta;

    } else if (Math.abs(xp) < 1E-9 & yp < 0) {

      theta = 3.0 * Math.PI / 2.0;
    }

    // Storing r and theta
    ArrayList<Double> polarCoords = new ArrayList<Double>();
    polarCoords.add(r);
    polarCoords.add(theta);

    return polarCoords;
  }

} // end class