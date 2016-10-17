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
 * triangular elements.
 * 
 * @author Rodrigo Peixoto
 * @since May 2013
 */
public class Strongly2DSemiAnalyticalTelles extends BemIntegrator {

  @Override
  public IMatrix integrate(int key, BemElement e, BemNode cp, FundamentalSolution fs) {

    // (* J. C. F. Telles. The Boundary Element Method Applied to Inelastic
    // Problems - Lecture
    // Notes in Engineering. Edited by C. A. Brebbia and S. A. Orszag.
    // Springer-Verlag, 1983.
    // See Chapter 4, Section 4.7, pages 130-139. *)

    ArrayList<double[]> gaussPoints = new ArrayList<double[]>();
    ArrayList<Double> gaussWeights = new ArrayList<Double>();

    Shape shape = e.getShape();
    HashMap<String, Double> materialvalues = cp.getDgn().getMaterial().getMaterialValues();
    int iNodesPerElem = shape.getNumberOfNodes();

    IMatrix coefficients = fs.getKernelSize(key);
    int numRow = coefficients.getNumRow();
    int numCol = coefficients.getNumCol();
    coefficients.setSize(numRow, numCol * iNodesPerElem);

    // (* iSingularNode represents node Gamma in Figure 4.7.2 of the reference
    // *)

    int iSingularNode = e.coincidesWithWhichIncidence(cp);

    IPoint3d nodeGamma = e.getIncidence().get(iSingularNode).getNode().getPoint();

    // (* Eqs. 4.7.4 *)

    IVector a = new IVector(3);
    IVector b = new IVector(3);

    a.setElement(0, e.getIncidence().get(2).getX() - e.getIncidence().get(1).getX());
    a.setElement(1, e.getIncidence().get(0).getX() - e.getIncidence().get(2).getX());
    a.setElement(2, e.getIncidence().get(1).getX() - e.getIncidence().get(0).getX());

    b.setElement(0, e.getIncidence().get(1).getY() - e.getIncidence().get(2).getY());
    b.setElement(1, e.getIncidence().get(2).getY() - e.getIncidence().get(0).getY());
    b.setElement(2, e.getIncidence().get(0).getY() - e.getIncidence().get(1).getY());

    // (* Eq. 4.7.6 *)

    double elemArea = 0.5 * (b.getElement(1) * a.getElement(2) - b.getElement(2) * a.getElement(1));

    // (* Phi1 and Phi2: limits for integration in Figure 4.7.2 *)

    IVector phi1DirectionCos = new IVector(2);
    IVector phi2DirectionCos = new IVector(2);

    int aux = 0;

    for (int i = 0; i < iNodesPerElem; i++) {
      if (!(i == iSingularNode)) {
        if (aux == 0) {
          nodeGamma.computeRadiusAndDirectionData(e.getIncidence().get(i).getNode().getPoint(), phi1DirectionCos);
          aux = 1;
        } else {
          nodeGamma.computeRadiusAndDirectionData(e.getIncidence().get(i).getNode().getPoint(), phi2DirectionCos);
        }
      }
    }

    double phi1 = Math.atan2(phi1DirectionCos.getElement(1), phi1DirectionCos.getElement(0));
    double phi2 = Math.atan2(phi2DirectionCos.getElement(1), phi2DirectionCos.getElement(0));

    // if ((phi1 == Math.PI && phi2 < 0.0) || (phi1 == -Math.PI && phi2 > 0.0))
    // { phi1 = -1.0 * phi1; }
    // if ((phi2 == Math.PI && phi1 < 0.0) || (phi2 == -Math.PI && phi1 > 0.0))
    // { phi2 = -1.0 * phi2; }

    if (Math.abs(phi2 - phi1) > Math.PI) {
      if (phi1 < 0.0) {
        phi1 = (2.0 * Math.PI) + phi1;
      }
      if (phi2 < 0.0) {
        phi2 = (2.0 * Math.PI) + phi2;
      }
    }

    double jac = Math.abs(phi2 - phi1) / 2.0;

    // (* Evaluation of Eqs. 4.7.14 and 4.7.15 for construction of coefficients
    // IMatrix. *)

    IntegrationPoint.fillArrayWithIntegrationPoints(1, 25, IntegrationPoint.GAUSS, gaussPoints, gaussWeights);

    for (int i = 0; i < gaussPoints.size(); i++) {

      double[] gaussPoint = gaussPoints.get(i);
      double gaussWeight = gaussWeights.get(i);

      double phi = getPhi(phi1, phi2, gaussPoint[0]);

      double den = b.getElement(iSingularNode) * Math.cos(phi) + a.getElement(iSingularNode) * Math.sin(phi);

      double bt = 0.0;

      IVector vNormal = new IVector(2);

      IMatrix kernel = fs.getKernel(key, cp.getPoint(),
          getAuxiliarPointForFSEvaluation(phi1, phi2, gaussPoint[0], cp.getPoint()), vNormal, materialvalues);

      // double dist =
      // cp.getPoint().distance(getAuxiliarPointForFSEvaluation(phi1, phi2,
      // gaussPoint[0], cp.getPoint()));
      //
      // kernel.scale(dist);

      for (int k = 0; k < iNodesPerElem; k++) {

        if (k == iSingularNode) {
          bt = Math.log(-2.0 * elemArea / den);
        } else {
          bt = -1.0 * (b.getElement(k) * Math.cos(phi) + a.getElement(k) * Math.sin(phi)) / den;
        }

        IMatrix scaledKernel = kernel.scale2(bt * jac * gaussWeight);
        coefficients.add(scaledKernel, 0, numCol * k);
      }
    }

    return coefficients;

  }

  /**
   * Evaluates the angle phi from local natural coordinate.
   * 
   * @param phi1 The first angle.
   * @param phi2 The second angle.
   * @param localNaturalCoord The natural coordinate.
   * @return phi The angle.
   */
  public double getPhi(double phi1, double phi2, double localNaturalCoord) {

    // (* Eq. 4.7.16 *)

    double phi = (0.5 * localNaturalCoord * (phi2 - phi1)) + (0.5 * (phi2 + phi1));
    return phi;

  }

  /**
   * Determines an auxiliar point for evaluation of fundamental solutions given
   * a local natural coordinate.
   * 
   * @param phi1 The first angle.
   * @param phi2 The second angle.
   * @param localNaturalCoord The natural coordinate.
   * @param cp The collocation point.
   * @return pAux The auxiliar point.
   */
  public IPoint3d getAuxiliarPointForFSEvaluation(double phi1, double phi2, double localNaturalCoord, IPoint3d cp) {

    double phi = this.getPhi(phi1, phi2, localNaturalCoord);
    double dx = Math.cos(phi);
    double dy = Math.sin(phi);

    IPoint3d pAux = new IPoint3d(cp.getX() + dx, cp.getY() + dy);

    return pAux;

  }

}
