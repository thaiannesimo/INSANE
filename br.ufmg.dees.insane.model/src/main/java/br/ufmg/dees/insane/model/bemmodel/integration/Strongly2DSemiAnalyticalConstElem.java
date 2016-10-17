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

package br.ufmg.dees.insane.model.bemmodel.integration;

import br.ufmg.dees.insane.fundamentalsolution.FundamentalSolution;
import br.ufmg.dees.insane.model.bemmodel.element.BemConstantElement;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.numericalintegration.IntegrationPoint;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;

/**
 * A class which is responsible for 2D weakly singular integrations of
 * triangular constant elements.
 * 
 * @author Rodrigo Peixoto
 * @since June 2013
 */
public class Strongly2DSemiAnalyticalConstElem extends BemIntegrator {

  @Override
  public IMatrix integrate(int key, BemElement e, BemNode cp, FundamentalSolution fs) {

    Shape shape = e.getShape();
    HashMap<String, Double> materialvalues = cp.getDgn().getMaterial().getMaterialValues();
    int iNodesPerElem = shape.getNumberOfNodes();

    IMatrix coefficients = fs.getKernelSize(key);
    int numRow = coefficients.getNumRow();
    int numCol = coefficients.getNumCol();
    coefficients.setSize(numRow, numCol * iNodesPerElem);

    ArrayList<double[]> gaussPoints = new ArrayList<double[]>();
    ArrayList<Double> gaussWeights = new ArrayList<Double>();

    HashMap<String, IPoint3d> limitPoints = ((BemConstantElement) e).getLimitPoints();

    HashMap<String, IPoint3d[]> elementEdges = new HashMap<String, IPoint3d[]>();

    if (e.getIncidence().get(0).getNode().equals(cp)) {

      // (* The collocation point is the element's incidence. *)

      IntegrationPoint.fillArrayWithIntegrationPoints(1, 20, IntegrationPoint.GAUSS, gaussPoints, gaussWeights);

      for (int i = 0; i < limitPoints.size(); i++) {
        String point1 = "p" + i;
        String point2 = "p" + (i + 1);
        if (i == (limitPoints.size() - 1)) {
          point2 = "p0";
        }
        IPoint3d[] edgeLimits = new IPoint3d[2];
        edgeLimits[0] = limitPoints.get(point1);
        edgeLimits[1] = limitPoints.get(point2);
        elementEdges.put(("edge" + i), edgeLimits);
      }

    } else {

      // (* The collocation point coincides with an element corner. *)

      IntegrationPoint.fillArrayWithIntegrationPoints(1, 20, IntegrationPoint.GAUSS, gaussPoints, gaussWeights);

      int edgeCount = 0;

      for (int i = 0; i < limitPoints.size(); i++) {
        String point1 = "p" + i;
        String point2 = "p" + (i + 1);
        if (i == (limitPoints.size() - 1)) {
          point2 = "p0";
        }
        if (!(cp.getPoint().distance(limitPoints.get(point1)) == 0.0
            || cp.getPoint().distance(limitPoints.get(point2)) == 0.0)) {
          IPoint3d[] edgeLimits = new IPoint3d[2];
          edgeLimits[0] = limitPoints.get(point1);
          edgeLimits[1] = limitPoints.get(point2);
          elementEdges.put(("edge" + edgeCount), edgeLimits);
          edgeCount++;
        }
      }
    }

    // (* A loop on element edges. *)

    for (Iterator<String> edges = elementEdges.keySet().iterator(); edges.hasNext();) {

      String edgeKey = edges.next();
      IPoint3d[] edgeCorners = elementEdges.get(edgeKey);

      IVector tangentVector = new IVector(2);
      tangentVector.setElement(0, (edgeCorners[1].getX() - edgeCorners[0].getX()));
      tangentVector.setElement(1, (edgeCorners[1].getY() - edgeCorners[0].getY()));

      IVector vNormal = new IVector(2);
      vNormal.setElement(0, -tangentVector.getElement(1));
      vNormal.setElement(1, tangentVector.getElement(0));
      double dNormal = Math.sqrt(vNormal.dot(vNormal));
      vNormal.scale(1.0 / dNormal);

      IPoint3d[] subEdgesLimits = getEdgeSubDivisions(cp.getPoint(), edgeCorners[0], edgeCorners[1]);

      IPoint3d[] subEdgeCorners = new IPoint3d[2];

      // (* A loop on element edge subdivisions. *)

      for (int j = 0; j < subEdgesLimits.length - 1; j++) {

        subEdgeCorners[0] = subEdgesLimits[j];
        subEdgeCorners[1] = subEdgesLimits[j + 1];

        double jac = subEdgeCorners[0].distance(subEdgeCorners[1]) / 2.0;

        // (* A loop on integration points. *)

        for (int i = 0; i < gaussPoints.size(); i++) {

          double[] gaussPoint = gaussPoints.get(i);
          double gaussWeight = gaussWeights.get(i);

          IPoint3d cip = getCartesianIntegrationPoint(subEdgeCorners[0], subEdgeCorners[1], gaussPoint[0]);

          IVector ri = new IVector(2);
          double dR = cp.getPoint().computeRadiusAndDirectionData(cip, ri);
          double drdn = ri.dot(vNormal);

          if (drdn < 0.0) {
            drdn = -1.0 * drdn;
          } // Correcting the normal direction, if necessary.

          double lnR = Math.log(dR);

          IMatrix kernel = fs.getKernel(key, cp.getPoint(), cip, vNormal, materialvalues);

          for (int k = 0; k < iNodesPerElem; k++) {

            IMatrix scaledKernel = kernel.scale2(dR * lnR * drdn * jac * gaussWeight);
            coefficients.add(scaledKernel, 0, numCol * k);

          }
        }
      }
    }

    return coefficients;

  }

  /**
   * Evaluates the cartesian integration point from local natural coordinate.
   * 
   * @param p1 The first point.
   * @param p2 The second point.
   * @param localNaturalCoord The natural coordinate.
   * @return integrationPoint The cartesian integration point.
   */
  public IPoint3d getCartesianIntegrationPoint(IPoint3d p1, IPoint3d p2, double localNaturalCoord) {

    IPoint3d integrationPoint = new IPoint3d();
    double dX = p2.getX() - p1.getX();
    double dY = p2.getY() - p1.getY();
    double dZ = p2.getZ() - p1.getZ();
    integrationPoint.setX(p1.getX() + 0.5 * dX * (1.0 + localNaturalCoord));
    integrationPoint.setY(p1.getY() + 0.5 * dY * (1.0 + localNaturalCoord));
    integrationPoint.setZ(p1.getZ() + 0.5 * dZ * (1.0 + localNaturalCoord));
    return integrationPoint;

  }

  /**
   * Divide an edge in segments for numerical integration.
   * 
   * @param cp The collocation point.
   * @param p1 The first point.
   * @param p2 The second point.
   * @return subEdgesLimits The array with limit points of sub edge's segments.
   */
  public IPoint3d[] getEdgeSubDivisions(IPoint3d cp, IPoint3d p1, IPoint3d p2) {

    double edgeLength = p1.distance(p2);
    double d1 = cp.distance(p1);
    double d2 = cp.distance(p2);
    int m = 1 + (int) ((2.0 * edgeLength) / (d1 + d2));
    // int m = 10;

    IPoint3d[] subEdgesLimits = new IPoint3d[m + 1];
    subEdgesLimits[0] = p1;
    subEdgesLimits[m] = p2;

    double dX = (p2.getX() - p1.getX()) / m;
    double dY = (p2.getY() - p1.getY()) / m;
    double dZ = (p2.getZ() - p1.getZ()) / m;

    for (int i = 1; i < m; i++) {
      IPoint3d p = new IPoint3d();
      p.setX(p1.getX() + i * dX);
      p.setY(p1.getY() + i * dY);
      p.setZ(p1.getZ() + i * dZ);
      subEdgesLimits[i] = p;
    }

    return subEdgesLimits;

  }

}
