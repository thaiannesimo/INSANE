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

/**
 * A class which is responsible for 2D regular integrations of triangular
 * constant elements.
 * 
 * @author Rodrigo Peixoto
 * @since July 2013
 */
public class NearWeakly2DSemiAnalyticalTellesCe extends Weakly2DSemiAnalyticalTelles {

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

    IntegrationPoint.fillArrayWithIntegrationPoints(1, 25, IntegrationPoint.GAUSS, gaussPoints, gaussWeights);

    HashMap<String, IPoint3d> limitPoints = ((BemConstantElement) e).getLimitPoints();

    IPoint3d gamma = cp.getPoint();

    // (* Phi1, Phi2 and Phi3: limits for integration in Figure 4.7.3 *)

    IVector phiP0DirectionCos = new IVector(2);
    IVector phiP1DirectionCos = new IVector(2);
    IVector phiP2DirectionCos = new IVector(2);

    gamma.computeRadiusAndDirectionData(limitPoints.get("p0"), phiP0DirectionCos);
    gamma.computeRadiusAndDirectionData(limitPoints.get("p1"), phiP1DirectionCos);
    gamma.computeRadiusAndDirectionData(limitPoints.get("p2"), phiP2DirectionCos);

    double phiP0 = Math.atan2(phiP0DirectionCos.getElement(1), phiP0DirectionCos.getElement(0));
    double phiP1 = Math.atan2(phiP1DirectionCos.getElement(1), phiP1DirectionCos.getElement(0));
    double phiP2 = Math.atan2(phiP2DirectionCos.getElement(1), phiP2DirectionCos.getElement(0));

    if (phiP0 < 0.0) {
      phiP0 = (2.0 * Math.PI) + phiP0;
    }
    if (phiP1 < 0.0) {
      phiP1 = (2.0 * Math.PI) + phiP1;
    }
    if (phiP2 < 0.0) {
      phiP2 = (2.0 * Math.PI) + phiP2;
    }

    double phi1 = 0.0;
    double phi2 = 0.0;
    double phi3 = 0.0;
    IPoint3d p1;
    IPoint3d p2;
    IPoint3d p3;

    // Ordaining angles:

    if ((phiP0 < phiP1 && phiP0 < phiP2)) {
      phi1 = phiP0;
      p1 = limitPoints.get("p0");
      if (phiP1 < phiP2) {
        phi3 = phiP1; // *************************** prohibited
        phi2 = phiP2;
        p3 = limitPoints.get("p1");
        p2 = limitPoints.get("p2");
      } else {
        phi2 = phiP1;
        phi3 = phiP2;
        p2 = limitPoints.get("p1");
        p3 = limitPoints.get("p2");
      }
    } else {
      if (phiP1 < phiP2) {
        phi1 = phiP1;
        p1 = limitPoints.get("p1");
        if (phiP0 < phiP2) {
          phi3 = phiP0;
          phi2 = phiP2;
          p3 = limitPoints.get("p0");
          p2 = limitPoints.get("p2");
        } else {
          phi2 = phiP0;
          phi3 = phiP2;
          p2 = limitPoints.get("p0"); // *************************** prohibited
          p3 = limitPoints.get("p2");
        }
      } else {
        phi1 = phiP2;
        p1 = limitPoints.get("p2");
        if (phiP0 < phiP1) {
          phi3 = phiP0; // *************************** prohibited
          phi2 = phiP1;
          p3 = limitPoints.get("p0");
          p2 = limitPoints.get("p1");
        } else {
          phi2 = phiP0;
          phi3 = phiP1;
          p2 = limitPoints.get("p0");
          p3 = limitPoints.get("p1");
        }
      }
    }

    if (Math.abs(phi3 - phi1) > Math.PI) {
      if (phi1 < 0.0) {
        phi1 = (2.0 * Math.PI) + phi1;
      }
      if (phi3 < 0.0) {
        phi3 = (2.0 * Math.PI) + phi3;
      }
    }

    if (Math.abs(phi2 - phi3) > Math.PI) {
      if (phi3 < 0.0) {
        phi3 = (2.0 * Math.PI) + phi3;
      }
      if (phi2 < 0.0) {
        phi2 = (2.0 * Math.PI) + phi2;
      }
    }

    double jac13 = Math.abs(phi3 - phi1) / 2.0;
    double jac32 = Math.abs(phi2 - phi3) / 2.0;

    // (* Eqs. 4.7.4 and 4.7.6. *)

    IVector a = new IVector(3);
    IVector b = new IVector(3);

    IVector a1 = new IVector(3);
    IVector a2 = new IVector(3);
    IVector b1 = new IVector(3);
    IVector b2 = new IVector(3);

    IVector areas = new IVector(3);

    // Triangle Gamma-3-2. See figure 4.7.3.

    a.setElement(0, p2.getX() - p3.getX());
    b.setElement(0, p3.getY() - p2.getY());

    b1.setElement(0, p2.getY() - gamma.getY());
    b2.setElement(0, gamma.getY() - p3.getY());
    a1.setElement(0, gamma.getX() - p2.getX());
    a2.setElement(0, p3.getX() - gamma.getX());

    areas.setElement(0, 0.5 * (b1.getElement(0) * a2.getElement(0) - b2.getElement(0) * a1.getElement(0)));

    // Triangle Gamma-1-3. See figure 4.7.3.

    a.setElement(1, p3.getX() - p1.getX());
    b.setElement(1, p1.getY() - p3.getY());

    b1.setElement(1, p3.getY() - gamma.getY());
    b2.setElement(1, gamma.getY() - p1.getY());
    a1.setElement(1, gamma.getX() - p3.getX());
    a2.setElement(1, p1.getX() - gamma.getX());

    areas.setElement(1, 0.5 * (b1.getElement(1) * a2.getElement(1) - b2.getElement(1) * a1.getElement(1)));

    // Triangle Gamma-1-2. See figure 4.7.3.

    a.setElement(2, p2.getX() - p1.getX());
    b.setElement(2, p1.getY() - p2.getY());

    b1.setElement(2, p2.getY() - gamma.getY());
    b2.setElement(2, gamma.getY() - p1.getY());
    a1.setElement(2, gamma.getX() - p2.getX());
    a2.setElement(2, p1.getX() - gamma.getX());

    areas.setElement(2, 0.5 * (b1.getElement(2) * a2.getElement(2) - b2.getElement(2) * a1.getElement(2)));

    // (* Evaluation of Eq. 4.7.27 for construction of coefficients IMatrix. *)

    for (int i = 0; i < gaussPoints.size(); i++) {

      double[] gaussPoint = gaussPoints.get(i);
      double gaussWeight = gaussWeights.get(i);

      // First integral: phi1 to phi3.

      double phi13 = getPhi(phi1, phi3, gaussPoint[0]);

      double r2 = (-2.0 * areas.getElement(1))
          / (b.getElement(1) * Math.cos(phi13) + a.getElement(1) * Math.sin(phi13));
      double r3 = (-2.0 * areas.getElement(2))
          / (b.getElement(2) * Math.cos(phi13) + a.getElement(2) * Math.sin(phi13));

      double radlim13 = Math.abs(r3 - r2);

      IVector vNormal = new IVector(2);

      IMatrix kernel13 = fs.getKernel(key, cp.getPoint(),
          getAuxiliarPointForFSEvaluation(phi1, phi3, gaussPoint[0], cp.getPoint()), vNormal, materialvalues);

      // double dist =
      // cp.getPoint().distance(getAuxiliarPointForFSEvaluation(phi1, phi3,
      // gaussPoint[0], cp.getPoint()));
      // kernel13.scale(dist);

      // Second integral: phi3 to phi2.

      double phi32 = getPhi(phi3, phi2, gaussPoint[0]);

      double r1 = (-2.0 * areas.getElement(0))
          / (b.getElement(0) * Math.cos(phi32) + a.getElement(0) * Math.sin(phi32));
      double cr3 = (-2.0 * areas.getElement(2))
          / (b.getElement(2) * Math.cos(phi32) + a.getElement(2) * Math.sin(phi32));

      double radlim32 = Math.abs(cr3 - r1);

      IMatrix kernel32 = fs.getKernel(key, cp.getPoint(),
          getAuxiliarPointForFSEvaluation(phi3, phi2, gaussPoint[0], cp.getPoint()), vNormal, materialvalues);

      // double dist =
      // cp.getPoint().distance(getAuxiliarPointForFSEvaluation(phi3, phi2,
      // gaussPoint[0], cp.getPoint()));
      // kernel132.scale(dist);

      for (int k = 0; k < iNodesPerElem; k++) {

        IMatrix scaledKernel13 = kernel13.scale2(radlim13 * jac13 * gaussWeight);
        IMatrix scaledKernel32 = kernel32.scale2(radlim32 * jac32 * gaussWeight);
        coefficients.add(scaledKernel13, 0, numCol * k);
        coefficients.add(scaledKernel32, 0, numCol * k);

      }
    }

    return coefficients;

  }

}
