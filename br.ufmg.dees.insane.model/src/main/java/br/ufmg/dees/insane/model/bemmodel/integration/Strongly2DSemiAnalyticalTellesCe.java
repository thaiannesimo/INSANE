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
 * A class which is responsible for 2D strongly singular integrations of
 * triangular constant elements.
 * 
 * @author Rodrigo Peixoto
 * @since June 2013
 */
public class Strongly2DSemiAnalyticalTellesCe extends Strongly2DSemiAnalyticalTelles {

  @Override
  public IMatrix integrate(int key, BemElement e, BemNode cp, FundamentalSolution fs) {

    // (* Adapted from: J. C. F. Telles. The Boundary Element Method Applied to
    // Inelastic Problems -
    // Lecture Notes in Engineering. Edited by C. A. Brebbia and S. A. Orszag.
    // Springer-Verlag, 1983.
    // See Chapter 4, Section 4.7, pages 130-139. *)

    Shape shape = e.getShape();
    HashMap<String, Double> materialvalues = cp.getDgn().getMaterial().getMaterialValues();
    int iNodesPerElem = shape.getNumberOfNodes();

    IMatrix coefficients = fs.getKernelSize(key);
    int numRow = coefficients.getNumRow();
    int numCol = coefficients.getNumCol();
    coefficients.setSize(numRow, numCol * iNodesPerElem);

    ArrayList<double[]> gaussPoints = new ArrayList<double[]>();
    ArrayList<Double> gaussWeights = new ArrayList<Double>();

    IntegrationPoint.fillArrayWithIntegrationPoints(1, 64, IntegrationPoint.GAUSS, gaussPoints, gaussWeights);

    HashMap<String, IPoint3d> eLimitPoints = ((BemConstantElement) e).getLimitPoints();

    HashMap<String, BemConstantElement> subElements = new HashMap<String, BemConstantElement>();

    if (e.getIncidence().get(0).getNode().equals(cp)) {

      // (* If the collocation point is the element's incidence, generates local
      // subelements for integration. *)

      BemConstantElement e1 = new BemConstantElement();
      e1.setShape(shape);
      e1.setIncidence(e.getIncidence());
      IMatrix e1Limits = new IMatrix(3, 2);
      e1.setLabel("LocalE1");
      e1Limits.setElement(0, 0, cp.getPoint().getX());
      e1Limits.setElement(0, 1, cp.getPoint().getY());
      e1Limits.setElement(1, 0, eLimitPoints.get("p0").getX());
      e1Limits.setElement(1, 1, eLimitPoints.get("p0").getY());
      e1Limits.setElement(2, 0, eLimitPoints.get("p1").getX());
      e1Limits.setElement(2, 1, eLimitPoints.get("p1").getY());
      e1.getElementValues().put("GEOMETRY_LIMITS", e1Limits);

      BemConstantElement e2 = new BemConstantElement();
      e2.setShape(shape);
      e2.setIncidence(e.getIncidence());
      IMatrix e2Limits = new IMatrix(3, 2);
      e2.setLabel("LocalE2");
      e2Limits.setElement(0, 0, cp.getPoint().getX());
      e2Limits.setElement(0, 1, cp.getPoint().getY());
      e2Limits.setElement(1, 0, eLimitPoints.get("p1").getX());
      e2Limits.setElement(1, 1, eLimitPoints.get("p1").getY());
      e2Limits.setElement(2, 0, eLimitPoints.get("p2").getX());
      e2Limits.setElement(2, 1, eLimitPoints.get("p2").getY());
      e2.getElementValues().put("GEOMETRY_LIMITS", e2Limits);

      BemConstantElement e3 = new BemConstantElement();
      e3.setShape(shape);
      e3.setIncidence(e.getIncidence());
      IMatrix e3Limits = new IMatrix(3, 2);
      e3.setLabel("LocalE3");
      e3Limits.setElement(0, 0, cp.getPoint().getX());
      e3Limits.setElement(0, 1, cp.getPoint().getY());
      e3Limits.setElement(1, 0, eLimitPoints.get("p2").getX());
      e3Limits.setElement(1, 1, eLimitPoints.get("p2").getY());
      e3Limits.setElement(2, 0, eLimitPoints.get("p0").getX());
      e3Limits.setElement(2, 1, eLimitPoints.get("p0").getY());
      e3.getElementValues().put("GEOMETRY_LIMITS", e3Limits);

      subElements.put("e1", e1);
      subElements.put("e2", e2);
      subElements.put("e3", e3);

    } else {

      // (* Collocation point coincides with a triangle corner. *)

      subElements.put("e", (BemConstantElement) e);

    }

    for (Iterator<String> localSubElements = subElements.keySet().iterator(); localSubElements.hasNext();) {

      String elementKey = localSubElements.next();
      BemConstantElement elem = subElements.get(elementKey);

      HashMap<String, IPoint3d> limitPoints = ((BemConstantElement) elem).getLimitPoints();

      // (* Eqs. 4.7.4 *)

      IVector a = new IVector(3);
      IVector b = new IVector(3);

      a.setElement(0, limitPoints.get("p2").getX() - limitPoints.get("p1").getX());
      a.setElement(1, limitPoints.get("p0").getX() - limitPoints.get("p2").getX());
      a.setElement(2, limitPoints.get("p1").getX() - limitPoints.get("p0").getX());

      b.setElement(0, limitPoints.get("p1").getY() - limitPoints.get("p2").getY());
      b.setElement(1, limitPoints.get("p2").getY() - limitPoints.get("p0").getY());
      b.setElement(2, limitPoints.get("p0").getY() - limitPoints.get("p1").getY());

      // (* Eq. 4.7.6 *)

      double elemArea = 0.5 * (b.getElement(1) * a.getElement(2) - b.getElement(2) * a.getElement(1));

      // (* Phi1 and Phi2: limits for integration in Figure 4.7.2 *)

      IVector phi1DirectionCos = new IVector(2);
      IVector phi2DirectionCos = new IVector(2);

      int aux = 0;
      int singularPointPosition = 3;

      for (Iterator<String> points = limitPoints.keySet().iterator(); points.hasNext();) {

        String pointKey = points.next();
        IPoint3d p = limitPoints.get(pointKey);
        if (!(p.distance(cp.getPoint()) == 0.0)) {
          if (aux == 0) {
            cp.getPoint().computeRadiusAndDirectionData(p, phi1DirectionCos);
            aux = 1;
          } else {
            cp.getPoint().computeRadiusAndDirectionData(p, phi2DirectionCos);
          }
        } else {
          if (pointKey.equals("p0")) {
            singularPointPosition = 0;
          }
          if (pointKey.equals("p1")) {
            singularPointPosition = 1;
          }
          if (pointKey.equals("p2")) {
            singularPointPosition = 2;
          }
        }

      }

      double phi1 = Math.atan2(phi1DirectionCos.getElement(1), phi1DirectionCos.getElement(0));
      double phi2 = Math.atan2(phi2DirectionCos.getElement(1), phi2DirectionCos.getElement(0));

      if (Math.abs(phi2 - phi1) > Math.PI) {
        if (phi1 < 0.0) {
          phi1 = (2.0 * Math.PI) + phi1;
        }
        if (phi2 < 0.0) {
          phi2 = (2.0 * Math.PI) + phi2;
        }
      }

      double jac = Math.abs(phi2 - phi1) / 2.0;

      // (* Evaluation of Eqs. 4.7.14 and 4.7.15 for construction of
      // coefficients IMatrix. *)

      for (int i = 0; i < gaussPoints.size(); i++) {

        double[] gaussPoint = gaussPoints.get(i);
        double gaussWeight = gaussWeights.get(i);

        double phi = getPhi(phi1, phi2, gaussPoint[0]);

        double bt = Math.log((-2.0 * elemArea) / (b.getElement(singularPointPosition) * Math.cos(phi)
            + a.getElement(singularPointPosition) * Math.sin(phi)));

        IVector vNormal = new IVector(2);

        IMatrix kernel = fs.getKernel(key, cp.getPoint(),
            getAuxiliarPointForFSEvaluation(phi1, phi2, gaussPoint[0], cp.getPoint()), vNormal, materialvalues);

        // double dist =
        // cp.getPoint().distance(getAuxiliarPointForFSEvaluation(phi1, phi2,
        // gaussPoint[0], cp.getPoint()));
        //
        // kernel.scale(dist);

        for (int k = 0; k < iNodesPerElem; k++) {

          IMatrix scaledKernel = kernel.scale2(bt * jac * gaussWeight);
          coefficients.add(scaledKernel, 0, numCol * k);

        }
      }
    }

    return coefficients;

  }

}
