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

package br.ufmg.dees.insane.model.mfreemodel.shape;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.mfreemodel.basis.Lagrange3d;
import br.ufmg.dees.insane.model.mfreemodel.basis.Poly3d;
import br.ufmg.dees.insane.model.mfreemodel.basis.Polynomial;
import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;
import java.util.ListIterator;
import java.util.Map;

/**
 * A class representing a Moving Least Square shape function in 3D space.
 *
 * @author Ramon Silva, Roque Pitangueira
 * @since April 2008, last modified September 2012
 */

public class MlsShape3DShifted extends MfreeShape {

  /**
   * Constructor for moving least square shape function in 2D space, applying a
   * shift.
   * 
   * @param order The order of the polynomial approximation (1=linear,
   *          2=quadratic, ...)
   */
  public MlsShape3DShifted(int order) {
    setBf(new Poly3d(order));
  }

  /**
   * Constructor for moving least square shape function in 2D space.
   * 
   * @param order The order of the polynomial approximation (1=linear,
   *          2=quadratic, ...)
   * @param lagrange If true, the polynomial basis function will be of Lagrange
   *          type. If not, Pascal type.
   */
  public MlsShape3DShifted(int order, boolean lagrange) {
    if (lagrange) {
      setBf(new Lagrange3d(order));
    } else {
      setBf(new Poly3d(order));
    }
  }

  /**
   * Constructor for moving least square shape function in 2D space.
   * 
   * @param order The order of the polynomial approximation (1=linear,
   *          2=quadratic, ...)
   * @param lagrange If true, the polynomial basis function will be of Lagrange
   *          type. If not, Pascal type.
   * @param ortho flag to use orthogonal basis (test)
   */
  public MlsShape3DShifted(int order, boolean lagrange, boolean ortho) {
    if (lagrange) {
      setBf(new Lagrange3d(order));
    } else {
      setBf(new Poly3d(order));
    }
    // if (Lagrange) {
    // if (ortho) {
    // setBf(new LegendreTensorial3d(order));
    // } else {
    // setBf(new Lagrange3d(order));
    // }
    // } else {
    // if (ortho) {
    // setBf(new LegendreSerendipity3d(order));
    // } else {
    // setBf(new Poly3d(order));
    // }
    // }
  }

  /** {@inheritDoc} */
  public IMatrix getShapeFunction(IPoint3d xq, ArrayList<MfreeNode> nodes, Element el) {
    // get the system environment variables
    Map<String, String> envMap = System.getenv();
    boolean debug = false;
    if (envMap.get("INSANE_DEBUG") != null && envMap.get("INSANE_DEBUG").toLowerCase().equals("true")) {
      debug = true;
    }

    // Setup element contribution
    // TODO Check dimensions of matrices
    int m = ((Polynomial) getBf()).getNumberOfBasisFunctions();
    // int domain = ((Polynomial) getBf()).get
    IVector ph = new IVector(m); // basis functions
    IVector phnh = new IVector(m); // element contribution
    IMatrix dph = new IMatrix(m, 3); // basis functions first derivative
    IVector phdnx = new IVector(m); // basis functions times derived fem shape
                                    // function w.r.t. x
    IVector phdny = new IVector(m); // basis functions times derived fem shape
                                    // function w.r.t. y
    IVector phdnz = new IVector(m); // basis functions times derived fem shape
                                    // function w.r.t. z
    IMatrix dphnh = new IMatrix(m, 3); // derived basis functions times fem
                                       // shape function
    dphnh.setZero();
    dph.setZero();
    IPoint3d xqShift = new IPoint3d();
    // double rho;

    MfreeNode mfNode;
    if (el != null) {
      double[] naturalCoords = el.getNaturalCoords(xq).getCoords();

      // Check whether xq is inside element
      // TODO What if a point is on the boundary of an element?
      // TODO Truncation errors. Computational geometry algorithms???
      boolean insideElement = true;
      for (int i = 0; i < naturalCoords.length; i++) {
        insideElement = insideElement && (Math.abs(naturalCoords[i]) <= (1.0 + 1.0e-8));
      }

      // Evaluate element contribution to form the mesh free shape function
      if (insideElement) {
        IMatrix cartesianNodalCoordsMatrix = el.getLocalCartesianNodalCoordsMatrix();
        IVector femShapeFunction = el.getShape().getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        IMatrix femDerivedShapeFunction = el.getShape().getDerivedShapeFunction(naturalCoords,
            cartesianNodalCoordsMatrix);
        IMatrix aux = new IMatrix(femDerivedShapeFunction);
        IMatrix jacobian = new IMatrix(femDerivedShapeFunction.getNumRow(), femDerivedShapeFunction.getNumRow());
        jacobian.setZero();
        jacobian.mul(femDerivedShapeFunction, cartesianNodalCoordsMatrix);
        // double det = jacobian.determinantLU();
        // if (Math.abs(det) < 1.0e-3) {
        // System.out.println("inside element " + el.getLabel() + " with
        // det(jacobian) = " + det);
        // }
        aux.mul(jacobian.inverse(), femDerivedShapeFunction);
        femDerivedShapeFunction.set(aux);
        femDerivedShapeFunction.write("*** Element (" + el.getLabel() + ") global derived shape function");
        femShapeFunction.write("*** Element (" + el.getLabel() + ") shape function ");

        if (debug) {
          System.out.println(" *** Element: " + el.getLabel());
          System.out.print(" *** ElementNode: ");
          for (int i = 0; i < el.getIncidence().size(); i++) {
            System.out.print("[" + el.getIncidence().get(i).getLabel() + " (" + el.getIncidence().get(i).getX() + ", "
                + el.getIncidence().get(i).getY() + ") "
                + el.getIncidence().get(i).getNodeValues(MfreeNode.ACTIVE).getBooleanPointValue(0) + "], ");
          }
          System.out.println();
        }

        // Element contribution
        // Zero all auxiliary variables
        ph.zero();
        dph.setZero();
        phnh.zero();
        phdnx.zero();
        phdny.zero();
        phdnz.zero();
        dphnh.setZero();
        xq.toVector().write(" --> (xq): = ");

        for (int i = 0; i < el.getIncidence().size(); i++) {
          mfNode = (MfreeNode) el.getIncidence().get(i).getNode();
          xqShift = mfNode.getShift(xq);
          // rho = mfNode.getRho();
          if (mfNode.getNodeValues(MfreeNode.ACTIVE).getBooleanPointValue(0)) {
            ph = ((Polynomial) getBf()).computeBasis(xqShift);
            dph = ((Polynomial) getBf()).computeBasisFirstDerivative(xqShift);
            // dph.scale(1.0 / rho);
            dph.setColumn(0, dph.getColumn(0).scaleVector(1.0 / mfNode.getRhoX()));
            dph.setColumn(1, dph.getColumn(1).scaleVector(1.0 / mfNode.getRhoY()));
            dph.setColumn(2, dph.getColumn(1).scaleVector(1.0 / mfNode.getRhoZ()));
            // ph = ((Polynomial) getBf()).computeBasis(xq);
            // dph = ((Polynomial) getBf()).computeBasisFirstDerivative(xq);
            phnh.add(ph.scale2(femShapeFunction.getElement(i)));
            dphnh.add(dph.scale2(femShapeFunction.getElement(i)));
            // dphnh.add(dph.scale2(femShapeFunction.getElement(i) / rho));
            phdnx.add(ph.scale2(femDerivedShapeFunction.getElement(0, i)));
            phdny.add(ph.scale2(femDerivedShapeFunction.getElement(1, i)));
            phdnz.add(ph.scale2(femDerivedShapeFunction.getElement(2, i)));

            if (debug) {
              System.out.println(" *** ElementNode: " + el.getIncidence().get(i).getLabel());
              System.out.println(" --> shape(" + (i + 1) + "): " + femShapeFunction.getElement(i));
              ph.write(" --> (ph): ");
              phnh.write(" --> (phnh): ");
              dph.write(" --> (dph): ");
              dphnh.write(" --> (dphnh): ");
              phdnx.write(" --> (phdnx): ");
              phdny.write(" --> (phdny): ");
              phdnz.write(" --> (phdnz): ");
            }
          } // end if
        } // end element contribution
        // begin test
        phdnx.add(dphnh.getColumn(0));
        phdny.add(dphnh.getColumn(1));
        phdnz.add(dphnh.getColumn(2));
        phdnx.write(" --> (phdnx): ");
        phdny.write(" --> (phdny): ");
        phdnz.write(" --> (phdnz): ");
        // end test
        // dphnh now holds dnh.ph + (nh.dph) * 0 <== incluir qdo usar shift
        dphnh.setColumn(0, phdnx);
        dphnh.setColumn(1, phdny);
        dphnh.setColumn(2, phdnz);
        dphnh.write(" --> (dphnh): ");
      } // end if outOfBoundary
    } // end while

    // if (!foundElement) {
    // System.out.format("** Point xq [%e, %e] is inside element %s%n",
    // xq.getX(), xq.getY(), el.getLabel());
    // } else {
    // System.out.format("** Point xq [%e, %e] is not inside any element %n",
    // xq.getX(), xq.getY());
    // }

    // int m = ((Polynomial) getBf()).getNumberOfBasisFunctions();
    int nNodes = nodes.size();

    IMatrix a = new IMatrix(m, m); // moment matrix
    a.setZero();
    IMatrix dAdx = new IMatrix(m, m); // first derivative of the moment matrix
                                      // w.r.t. x
    dAdx.setZero();
    IMatrix dAdy = new IMatrix(m, m); // first derivative of the moment matrix
                                      // w.r.t. y
    dAdy.setZero();
    IMatrix dAdz = new IMatrix(m, m); // first derivative of the moment matrix
                                      // w.r.t. z
    dAdz.setZero();
    IMatrix aux = new IMatrix(m, m); // holds the inverse of the moment matrix
    aux.setZero();
    IMatrix b = new IMatrix(m, nNodes); // matrix B
    b.setZero();
    IMatrix dBdx = new IMatrix(m, nNodes); // first derivative of the moment
                                           // matrix w.r.t. x
    dBdx.setZero();
    IMatrix dBdy = new IMatrix(m, nNodes); // first derivative of the moment
                                           // matrix w.r.t. y
    dBdy.setZero();
    IMatrix dBdz = new IMatrix(m, nNodes); // first derivative of the moment
                                           // matrix w.r.t. z
    dBdz.setZero();
    IMatrix bt = new IMatrix(nNodes, m); // auxiliary matrix holding the
                                         // transpose of matrices like matrix B
    bt.setZero();
    IVector gamma = new IVector(m); // [gamma] = [A]^-1 . [p]^T
    IVector dGamma = new IVector(m); // [dGamma]
    IVector p = new IVector(m); // basis functions
    IMatrix pp = new IMatrix(m, m); // [p]^T . [p]
    pp.setZero();
    IMatrix pdp = new IMatrix(m, m); // [dp]^T . [p]
    pdp.setZero();
    IMatrix dp = new IMatrix(m, 3); // basis functions first derivative
    dp.setZero();
    IVector paux = new IVector(m); // auxiliary variable to hold vector like
                                   // quantities
    double w; // node weight
    IVector dw = new IVector(3); // first derivative of node weight

    // Loop over mesh free nodes in order to evaluate all variables needed
    // calculate the shape function and its first spatial derivative
    ListIterator<MfreeNode> nodeIter = nodes.listIterator();
    // nodeIter = nodes.listIterator();
    int i = -1;
    while (nodeIter.hasNext()) {
      mfNode = nodeIter.next();
      // rho = mfNode.getRho();
      i++;
      xqShift = mfNode.getShift(xq);
      p = ((Polynomial) getBf()).computeBasis(xqShift);
      dp = ((Polynomial) getBf()).computeBasisFirstDerivative(xqShift);
      // dp.scale(1.0 / rho);
      dp.setColumn(0, dp.getColumn(0).scaleVector(1.0 / mfNode.getRhoX()));
      dp.setColumn(1, dp.getColumn(1).scaleVector(1.0 / mfNode.getRhoY()));
      dp.setColumn(2, dp.getColumn(2).scaleVector(1.0 / mfNode.getRhoZ()));
      // p = ((Polynomial) getBf()).computeBasis(mfNode.getPoint());
      w = mfNode.getNodeWeight(xq);
      dw = mfNode.getNodeWeightFirstDerivative(xq);

      // compute the moment matrix A
      pp.mul(p, p); // [p]^T . [p]
      aux.scale(w, pp); // w . [p]^T . [p]
      a.add(aux); // A_I

      // compute the matrix B
      paux.scale(w, p); // w . [p]
      b.setColumn(i, paux); // B_I

      // dAdx
      aux.scale(dw.getElement(0), pp); // dwdx . [p]^T . [p]
      dAdx.add(aux); // [dAdx]_I
      pdp.mul(dp.getColumn(0), p); // [p] . [dpdx]^T
      pdp.scale(w); // w . [p] . [dpdx]^T
      dAdx.add(pdp); // w . [p] . [dpdx]^T + dwdx . [p]^T . [p]
      pdp.transpose(); // w . [dpdx] . [p]^T
      dAdx.add(pdp); // w . [dpdx] . [p]^T + w . [p] . [dpdx]^T + dwdx . [p]^T .
                     // [p]

      // dBdx
      gamma.scale(dw.getElement(0), p); // dwdx . [p] (gamma temporally holds
                                        // this result)
      paux.scale(w, dp.getColumn(0)); // w . [dpdx]
      gamma.add(paux); // dwdx . [p] + w . [dpdx]
      dBdx.setColumn(i, gamma); // [dBdx]_I

      // dAdy
      aux.scale(dw.getElement(1), pp); // dwdy . [p]^T . [p]
      dAdy.add(aux); // [dAdy]_I
      pdp.mul(dp.getColumn(1), p); // [p] . [dpdy]^T
      pdp.scale(w); // w . [p] . [dpdy]^T
      dAdy.add(pdp); // w . [p] . [dpdy]^T + dwdy . [p]^T . [p]
      pdp.transpose(); // w . [dpdy] . [p]^T
      dAdy.add(pdp); // w . [dpdy] . [p]^T + w . [p] . [dpdy]^T + dwdy . [p]^T .
                     // [p]

      // dBdy
      gamma.scale(dw.getElement(1), p); // dwdy . [p] (gamma temporally holds
                                        // this result)
      paux.scale(w, dp.getColumn(1)); // w . [dpdy]
      gamma.add(paux); // dwdy . [p] + w . [dpdy]
      dBdy.setColumn(i, gamma); // [dBdy]_I

      // dAdz
      aux.scale(dw.getElement(2), pp); // dwdz . [p]^T . [p]
      dAdz.add(aux); // [dAdz]_I
      pdp.mul(dp.getColumn(2), p); // [p] . [dpdz]^T
      pdp.scale(w); // w . [p] . [dpdz]^T
      dAdz.add(pdp); // w . [p] . [dpdz]^T + dwdz . [p]^T . [p]
      pdp.transpose(); // w . [dpdz] . [p]^T
      dAdz.add(pdp); // w . [dpdz] . [p]^T + w . [p] . [dpdz]^T + dwdz . [p]^T .
                     // [p]

      // dBdz
      gamma.scale(dw.getElement(2), p); // dwdz . [p] (gamma temporally holds
                                        // this result)
      paux.scale(w, dp.getColumn(2)); // w . [dpdz]
      gamma.add(paux); // dwdz . [p] + w . [dpdz]
      dBdz.setColumn(i, gamma); // [dBdz]_I
    }

    // compute the shape function and its first derivative
    xqShift.setX(0);
    xqShift.setY(0);
    xqShift.setZ(0);
    p = ((Polynomial) getBf()).computeBasis(xqShift);
    dp = ((Polynomial) getBf()).computeBasisFirstDerivative(xqShift);
    // p = ((Polynomial) getBf()).computeBasis(xq);
    // dp = ((Polynomial) getBf()).computeBasisFirstDerivative(xq);
    IVector phi = new IVector(nodes.size());
    IMatrix dphi = new IMatrix(nodes.size(), 4);

    // Just issues a warning message
    if (nNodes < m) {
      String label;
      if (el != null) {
        label = el.getLabel();
      } else {
        label = "null";
      }
      System.out.format(
          " *** WARNING at MlsShape2DShifted xq(%10.6f, %10.6f) within cell (%s): # of support nodes (%d) is less than expected (%d)\n",
          xq.getX(), xq.getY(), label, nNodes, m);
    }

    // aux = a.pseudoInverse(); // Here I should have used a LU decomposition
    // aux = a.inverse();
    IVector perm = new IVector(a.getNumRow());
    aux.setZero();
    a.lud(aux, perm); // aux stores the LU decomposition of A

    phnh.negate(); // -sum([ph.nh]) (ph here stands for the fem contribution)
    p.add(phnh); // [p_aux] = [p] - sum([ph . nh])
    // gamma.mul(p, aux); // [gamma] = [A]^-1 . [p_aux]^T
    gamma.ludBackSolve(aux, p, perm); // [gamma] = [A]^-1 . [p_aux]^T
    bt.transpose(b);
    phi.mul(bt, gamma); // [phi]^T = [B]^T . [gamma]
    dphi.setColumn(0, phi);

    // dphidx
    p.mul(dAdx, gamma); // [p] = [dAdx] . [gamma]
    // p.negate(); // [p] = -[dAdx] . [gamma]
    // paux.set(dphnh.getColumn(0)); // [paux] = sum(dnhdx . [ph] + nh .
    // [dphdx])
    // paux.negate(); // [paux] = -sum(dnhdx . [ph] + nh . [dphdx])
    // paux.add(dp.getColumn(0)); // [paux] = dpdx - sum(dnhdx . [ph] + nh .
    // [dphdx])
    // p.add(paux); // [p_x] = [paux] - [dAdx] . [gamma]
    p.add(dphnh.getColumn(0)); // [p] = [dAdx] . [gamma] + sum(dnhdx . [ph] + nh
                               // . [dphdx])
    p.negate(); // [p] = -[p]
    // dGamma.mul(p, aux); // [dGammaDx] = [A]^(-1) . [p_x]
    dGamma.ludBackSolve(aux, p, perm); // [dGammaDx] = [A]^(-1) . [p_x]

    // no need bt.transpose(b);
    phi.mul(bt, dGamma); // [B]^T . [dGammaDx]
    dphi.setColumn(1, phi); // temporary result
    bt.transpose(dBdx); // [bt] = [dBdx]^T
    phi.mul(bt, gamma); // [dBdx]^T . [gamma]
    phi.add(dphi.getColumn(1)); // [B]^T . [dGammaDx] + [dBdx]^T . [gamma]
    dphi.setColumn(1, phi); // dphidx

    // dphidy
    p.mul(dAdy, gamma); // [p] = [dAdy] . [gamma]
    // p.negate(); // [p] = -[dAdy] . [gamma]
    // paux.set(dphnh.getColumn(1)); // [paux] = sum(dnhdy . [ph] + nh .
    // [dphdy])
    // paux.negate(); // [paux] = -sum(dnhdy . [ph] + nh . [dphdy])
    // paux.add(dp.getColumn(1)); // [paux] = dpdy - sum(dnhdy . [ph] + nh .
    // [dphdy])
    // p.add(paux); // [p_y] = [paux] - [dAdy] . [gamma]
    p.add(dphnh.getColumn(1)); // [p] = [dAdy] . [gamma] + sum(dnhdy . [ph] + nh
                               // . [dphdy])
    p.negate(); // [p] = -[p]
    // dGamma.mul(p, aux); // [dGammaDy] = [A]^(-1) . [p_y]
    dGamma.ludBackSolve(aux, p, perm); // [dGammaDy] = [A]^(-1) . [p_y]

    bt.transpose(b); // [bt] = [B]^T
    phi.mul(bt, dGamma); // [B]^T . [dGammaDy]
    dphi.setColumn(2, phi); // temporary result
    bt.transpose(dBdy); // [bt] = [dBdy]^T
    phi.mul(bt, gamma); // [dBdy]^T . [gamma]
    phi.add(dphi.getColumn(2)); // [B]^T . [dGammaDy] + [dBdy]^T . [gamma]
    dphi.setColumn(2, phi); // dphidy

    // dphidz
    p.mul(dAdz, gamma); // [p] = [dAdz] . [gamma]
    // p.negate(); // [p] = -[dAdz] . [gamma]
    // paux.set(dphnh.getColumn(1)); // [paux] = sum(dnhdy . [ph] + nh .
    // [dphdz])
    // paux.negate(); // [paux] = -sum(dnhdy . [ph] + nh . [dphdz])
    // paux.add(dp.getColumn(1)); // [paux] = dpdz - sum(dnhdz . [ph] + nh .
    // [dphdz])
    // p.add(paux); // [p_z] = [paux] - [dAdz] . [gamma]
    p.add(dphnh.getColumn(2)); // [p] = [dAdz] . [gamma] + sum(dnhdz . [ph] + nh
                               // . [dphdz])
    p.negate(); // [p] = -[p]
    // dGamma.mul(p, aux); // [dGammaDz] = [A]^(-1) . [p_z]
    dGamma.ludBackSolve(aux, p, perm); // [dGammaDz] = [A]^(-1) . [p_z]

    bt.transpose(b); // [bt] = [B]^T
    phi.mul(bt, dGamma); // [B]^T . [dGammaDz]
    dphi.setColumn(3, phi); // temporary result
    bt.transpose(dBdz); // [bt] = [dBdz]^T
    phi.mul(bt, gamma); // [dBdz]^T . [gamma]
    phi.add(dphi.getColumn(3)); // [B]^T . [dGammaDz] + [dBdz]^T . [gamma]
    dphi.setColumn(3, phi); // dphidz

    // TODO Should have stored the transposed matrix
    // A quick fix, although not efficient, follows
    IMatrix dphiT = new IMatrix(dphi.getNumCol(), dphi.getNumRow());
    dphiT.transpose(dphi);

    return dphiT;
  }

  @Override
  public double getShapeFunctionOnly(IPoint3d xq, MfreeNode node) {
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public IVector getShapeFunctionOnly(IPoint3d xq, ArrayList<MfreeNode> nodes, Element couplingElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getShapeFunction(IPoint3d xq, ArrayList<MfreeNode> nodesOfInfluenceDomain, Element elem,
      ParametricElement parametric, AnalysisModel analysisModel) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getShapeFunctionOnly(IPoint3d xq, ArrayList<MfreeNode> nodesOfInfluenceDomain, Element elem,
      ParametricElement parametric, AnalysisModel analysisModel) {
    // TODO Auto-generated method stub
    return null;
  }
}
