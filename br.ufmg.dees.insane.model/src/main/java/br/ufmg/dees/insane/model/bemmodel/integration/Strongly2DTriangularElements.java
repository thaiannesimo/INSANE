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
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.numericalintegration.IntegrationPoint;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * A class which is responsible for 2D strongly singular integrations of
 * triangular linear and constant elements.
 * 
 * @author Rodrigo Peixoto
 * @since December 2013
 */
public class Strongly2DTriangularElements extends BemIntegrator {

  @Override
  public IMatrix integrate(int key, BemElement e, BemNode cp, FundamentalSolution fs) {

    // (* This procedure is based on semi-analytical integration:
    // 1 - A local system of cylindrical coordinates, centered in the
    // collocation point is defined;
    // 2 - The integration in the radial direction is analytically performed;
    // 3 - The angular coordinate is transformed to a linear one, along the
    // elements edges, using:
    // r d(Theta) = (dr/dn) d(Gamma);
    // 4 - The integration along the elements edges is performed by Gaussian
    // quadrature, considering
    // subdivision of each edge according a pre-established criterion. *)

    ArrayList<double[]> gaussPoints = new ArrayList<double[]>();
    ArrayList<Double> gaussWeights = new ArrayList<Double>();
    IntegrationPoint.fillArrayWithIntegrationPoints(1, 64, IntegrationPoint.GAUSS, gaussPoints, gaussWeights);

    Shape shape = e.getShape();
    HashMap<String, Double> materialvalues = cp.getDgn().getMaterial().getMaterialValues();
    int iNodesPerElem = shape.getNumberOfNodes();

    IMatrix coefficients = fs.getKernelSize(key);
    int numRow = coefficients.getNumRow();
    int numCol = coefficients.getNumCol();
    coefficients.setSize(numRow, numCol * iNodesPerElem);

    IMatrix lp = e.getElementsBoundaryPoints();

    // (* Definition of the local coordinates system, centered in cp. *)
    translateElementToLocalCoordsSystem(lp, cp.getPoint());

    // (* Collocation Point position in the local system. *)
    IPoint3d lcp = new IPoint3d();

    double d1 = lp.getElement(2, 0) - lp.getElement(0, 0);
    double d2 = lp.getElement(1, 1) - lp.getElement(0, 1);
    double d3 = lp.getElement(1, 0) - lp.getElement(0, 0);
    double d4 = lp.getElement(2, 1) - lp.getElement(0, 1);

    double elemArea = Math.abs(d1 * d2 - d3 * d4) / 2.0;

    IVector a = new IVector(3);
    IVector b = new IVector(3);
    IVector c = new IVector(3);

    a.setElement(0, lp.getElement(1, 1) - lp.getElement(2, 1));
    a.setElement(1, lp.getElement(2, 1) - lp.getElement(0, 1));
    a.setElement(2, lp.getElement(0, 1) - lp.getElement(1, 1));
    a.scale(1.0 / (2.0 * elemArea));

    b.setElement(0, lp.getElement(2, 0) - lp.getElement(1, 0));
    b.setElement(1, lp.getElement(0, 0) - lp.getElement(2, 0));
    b.setElement(2, lp.getElement(1, 0) - lp.getElement(0, 0));
    b.scale(1.0 / (2.0 * elemArea));

    c.setElement(0, lp.getElement(1, 0) * lp.getElement(2, 1) - lp.getElement(2, 0) * lp.getElement(1, 1));
    c.setElement(1, lp.getElement(2, 0) * lp.getElement(0, 1) - lp.getElement(0, 0) * lp.getElement(2, 1));
    c.setElement(2, lp.getElement(0, 0) * lp.getElement(1, 1) - lp.getElement(1, 0) * lp.getElement(0, 1));
    c.scale(1.0 / (2.0 * elemArea));

    // (* A loop on element's edges. *)

    for (int i = 0; i < 3; i++) {

      // (* p0 and p1 are the current edge limit points. *)
      IPoint3d p0 = new IPoint3d(lp.getElement(i, 0), lp.getElement(i, 1));
      IPoint3d p1 = new IPoint3d();
      if (i == 2) {
        p1.setX(lp.getElement(0, 0));
        p1.setY(lp.getElement(0, 1));
      } else {
        p1.setX(lp.getElement(i + 1, 0));
        p1.setY(lp.getElement(i + 1, 1));
      }

      IVector tangentVector = new IVector(2);
      tangentVector.setElement(0, (p1.getX() - p0.getX()));
      tangentVector.setElement(1, (p1.getY() - p0.getY()));

      IVector vNormal = new IVector(2);
      vNormal.setElement(0, tangentVector.getElement(1));
      vNormal.setElement(1, -tangentVector.getElement(0));
      double dNormal = Math.sqrt(vNormal.dot(vNormal));
      vNormal.scale(1.0 / dNormal);

      IPoint3d[] subEdgesLimits = getEdgeSubDivisions(lcp, p0, p1);

      IPoint3d[] subEdgeBoundary = new IPoint3d[2];

      // (* A loop on element edge subdivisions. *)

      for (int j = 0; j < subEdgesLimits.length - 1; j++) {

        subEdgeBoundary[0] = subEdgesLimits[j];
        subEdgeBoundary[1] = subEdgesLimits[j + 1];

        double jac = subEdgeBoundary[0].distance(subEdgeBoundary[1]) / 2.0;

        // (* A loop on integration points. *)

        for (int g = 0; g < gaussPoints.size(); g++) {

          double[] gaussPoint = gaussPoints.get(g);
          double gaussWeight = gaussWeights.get(g);

          IPoint3d cip = getCartesianIntegrationPoint(subEdgeBoundary[0], subEdgeBoundary[1], gaussPoint[0]);

          IVector ri = new IVector(2);
          double dR = lcp.computeRadiusAndDirectionData(cip, ri);
          double drdn = ri.dot(vNormal);

          if (drdn < 0.0) {
            drdn = -1.0 * drdn;
          }

          IVector vNormal2 = new IVector(2);

          IMatrix kernel = fs.getKernel(key, lcp, getAuxiliarPointForFSEvaluation(ri, lcp), vNormal2, materialvalues);
          kernel.scale(lcp.distance(getAuxiliarPointForFSEvaluation(ri, lcp)));

          int pos = 0;

          for (int k = 0; k < 3; k++) {

            double shf = (0.5 * a.getElement(k) * cip.getX()) + (0.5 * b.getElement(k) * cip.getY())
                + (c.getElement(k) * Math.log(dR));
            shf = shf / dR;
            IMatrix scaledKernel = kernel.scale2(shf * drdn * jac * gaussWeight);
            coefficients.add(scaledKernel, 0, numCol * pos);
            if (!(iNodesPerElem == 1)) {
              pos++;
            }

          }
        }

      }

    }

    return coefficients;

  }

  /**
   * Determines an auxiliar point for evaluation of fundamental solutions given
   * a local natural coordinate.
   * 
   * @param d The vector with director cosines.
   * @param cp The collocation point.
   * @return pAux The auxiliar point.
   */
  public IPoint3d getAuxiliarPointForFSEvaluation(IVector d, IPoint3d cp) {

    IPoint3d pAux = new IPoint3d(cp.getX() + d.getElement(0), cp.getY() + d.getElement(1));

    return pAux;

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
    // m = 10;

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

  /**
   * Translates the element to a local cartesian coordinates system.
   * 
   * @param limitPoints A matrix with element's boundary points to be
   *          translated.
   * @param p The point which is the origin of the local coordinates system.
   */
  public void translateElementToLocalCoordsSystem(IMatrix limitPoints, IPoint3d p) {

    double dX = p.getX();
    double dY = p.getY();

    for (int i = 0; i < limitPoints.getNumRow(); i++) {

      limitPoints.addElement(i, 0, -dX);
      limitPoints.addElement(i, 1, -dY);

    }

  }

}
