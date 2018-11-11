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
import br.ufmg.dees.insane.model.mfreemodel.basis.Lagrange2d;
import br.ufmg.dees.insane.model.mfreemodel.basis.Poly2d;
import br.ufmg.dees.insane.model.mfreemodel.basis.Polynomial;
import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.Map;
import java.util.TreeSet;

/**
 * A class representing a Moving Least Square shape function in 2D space.
 * 
 * @author Ramon Silva, Roque Pitangueira
 * @since April 2008, last modified September 2009
 */

public class MlsShape2D extends MfreeShape {

  /**
   * Constructor for moving least square shape function in 2D space.
   * 
   * @param order The order of the polynomial approximation (1=linear,
   *          2=quadratic, ...)
   */
  public MlsShape2D(int order) {
    setBf(new Poly2d(order));
  }

  /**
   * Constructor for moving least square shape function in 2D space.
   * 
   * @param order The order of the polynomial approximation (1=linear,
   *          2=quadratic, ...)
   * @param lagrange If true, the polynomial basis function will be of Lagrange
   *          type. If not, Pascal type.
   */
  public MlsShape2D(int order, boolean lagrange) {
    if (lagrange) {
      setBf(new Lagrange2d(order));
    } else {
      setBf(new Poly2d(order));
    }
  }

  public IMatrix getShapeFunction(IPoint3d xq, ArrayList<MfreeNode> nodes) {
    // get the system environment variables
    Map<String, String> envMap = System.getenv();
    boolean debug = false;
    if (envMap.get("INSANE_DEBUG") != null && envMap.get("INSANE_DEBUG").toLowerCase().equals("true")) {
      debug = true;
    }

    boolean foundElement = false;
    // Check whether there is at least one element attached to a MfreeNode
    // TODO Here I could check if xq is inside an element, so the shape
    // function
    // evaluation would eliminate a loop over the list created here.
    TreeSet<Element> essentialElm = new TreeSet<Element>();
    // ArrayList<Element> essentialElm = new ArrayList<Element>();
    ListIterator<MfreeNode> nodeIter = nodes.listIterator();
    while (nodeIter.hasNext()) {
      MfreeNode mfNode = nodeIter.next();
      if (mfNode.getConnectedElements() != null) {
        if (debug) {
          System.out.println(" ** Support domain node number: " + mfNode.getLabel());
        }
        Iterator<Element> elemIter = mfNode.getConnectedElements().iterator();
        while (elemIter.hasNext()) {
          Element elem = elemIter.next();
          if (debug) {
            System.out.print(elem.getLabel() + " ");
          }
          essentialElm.add(elem); // Could this end up with repeated
          // elements?
        }
        if (debug) {
          System.out.println();
        }
      }
    }

    // If there is at least one element affecting the shape functions,
    // compute such contribution

    // Setup element contribution
    // TODO Check dimensions of matrices
    int m = ((Polynomial) getBf()).getNumberOfBasisFunctions();
    IVector ph = new IVector(m); // basis functions
    IVector phnh = new IVector(m); // element contribution
    IMatrix dph = new IMatrix(m, 2); // basis functions first derivative
    IVector phdnx = new IVector(m); // basis functions times derived fem
    // shape function w.r.t. x
    IVector phdny = new IVector(m); // basis functions times derived fem
    // shape function w.r.t. y
    IMatrix dphnh = new IMatrix(m, 2); // derived basis functions times fem
    // shape function
    dphnh.setZero();
    dph.setZero();

    MfreeNode mfNode;
    // IPoint3d xqShift = new IPoint3d();

    Iterator<Element> j = essentialElm.iterator();
    Element el = null;
    while (j.hasNext() && !foundElement) {
      el = j.next();
      double[] naturalCoords = el.getNaturalCoords(xq).getCoords();

      // Check whether xq is inside element
      // TODO What if a point is on the boundary of an element?
      // TODO Truncation errors. Computational geometry algorithms???
      boolean insideElement = true;
      for (int i = 0; i < naturalCoords.length; i++) {
        insideElement = insideElement && (Math.abs(naturalCoords[i]) <= (1.0 + 1.0e-8));
        // insideElement = insideElement && (Math.abs(naturalCoords[i])
        // <= 1.0);
        // insideElement = insideElement &&
        // (Math.abs(Math.abs(naturalCoords[i]) - 1.0) >= 1.0e-8);
      }

      // Evaluate element contribution to form the mesh free shape
      // function
      if (insideElement) {
        // foundElement = true;
        IMatrix cartesianNodalCoordsMatrix = el.getLocalCartesianNodalCoordsMatrix();
        IVector femShapeFunction = el.getShape().getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        IMatrix femDerivedShapeFunction = el.getShape().getDerivedShapeFunction(naturalCoords,
            cartesianNodalCoordsMatrix);
        IMatrix aux = new IMatrix(femDerivedShapeFunction);
        IMatrix jacobian = new IMatrix(femDerivedShapeFunction.getNumRow(), femDerivedShapeFunction.getNumRow());
        jacobian.setZero();
        jacobian.mul(femDerivedShapeFunction, cartesianNodalCoordsMatrix);
        aux.mul(jacobian.inverse(), femDerivedShapeFunction);
        femDerivedShapeFunction.set(aux);
        // femDerivedShapeFunction.write("*** Element (" + el.getLabel() + ")
        // global derived shape function");
        // femShapeFunction.write("*** Element (" + el.getLabel() + ") shape
        // function ");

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
        dphnh.setZero();
        // xq.toVector().write(" --> (xq): = ");

        for (int i = 0; i < el.getIncidence().size(); i++) {
          mfNode = (MfreeNode) el.getIncidence().get(i).getNode();
          // xqShift = mfNode.getShift(xq);
          // if
          // (el.getIncidence().get(i).getNodeValues(MfreeNode.ACTIVE).getBooleanPointValue(0))
          // {
          if (mfNode.getNodeValues(MfreeNode.ACTIVE).getBooleanPointValue(0)) {
            ph = ((Polynomial) getBf()).computeBasis(el.getIncidence().get(i).getPoint());
            dph = ((Polynomial) getBf()).computeBasisFirstDerivative(el.getIncidence().get(i).getPoint());
            // ph = ((Polynomial) getBf()).computeBasis(xqShift);
            // dph = ((Polynomial)
            // getBf()).computeBasisFirstDerivative(xqShift);
            // ph = ((Polynomial)
            // getBf()).computeBasis(mfNode.getPoint());
            // dph = ((Polynomial)
            // getBf()).computeBasisFirstDerivative(mfNode.getPoint());
            // ph = ((Polynomial) getBf()).computeBasis(xq);
            // dph = ((Polynomial)
            // getBf()).computeBasisFirstDerivative(xq);
            phnh.add(ph.scale2(femShapeFunction.getElement(i)));
            dphnh.add(dph.scale2(femShapeFunction.getElement(i)));
            phdnx.add(ph.scale2(femDerivedShapeFunction.getElement(0, i)));
            phdny.add(ph.scale2(femDerivedShapeFunction.getElement(1, i)));

            if (debug) {
              System.out.println(" *** ElementNode: " + el.getIncidence().get(i).getLabel());
              System.out.println(" --> shape(" + (i + 1) + "): " + femShapeFunction.getElement(i));
              ph.write(" --> (ph): ");
              phnh.write(" --> (phnh): ");
              dph.write(" --> (dph): ");
              dphnh.write(" --> (dphnh): ");
              phdnx.write(" --> (phdnx): ");
              phdny.write(" --> (phdny): ");
            }
          } // end if
        } // end element contribution
        phdnx.add(dphnh.getColumn(0));
        phdny.add(dphnh.getColumn(1));
        // phdnx.write(" --> (phdnx): ");
        // phdny.write(" --> (phdny): ");
        // dphnh now holds dnh.ph + nh.dph
        dphnh.setColumn(0, phdnx);
        dphnh.setColumn(1, phdny);
        // dphnh.write(" --> (dphnh): ");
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
    IMatrix dAdx = new IMatrix(m, m); // first derivative of the moment
    // matrix w.r.t. x
    dAdx.setZero();
    IMatrix dAdy = new IMatrix(m, m); // first derivative of the moment
    // matrix w.r.t. y
    dAdy.setZero();
    IMatrix aux = new IMatrix(m, m); // holds the inverse of the moment
    // matrix
    aux.setZero();
    IMatrix b = new IMatrix(m, nNodes); // matrix B
    b.setZero();
    IMatrix dBdx = new IMatrix(m, nNodes); // first derivative of the moment
    // matrix w.r.t. x
    dBdx.setZero();
    IMatrix dBdy = new IMatrix(m, nNodes); // first derivative of the moment
    // matrix w.r.t. y
    dBdy.setZero();
    IMatrix bt = new IMatrix(nNodes, m); // auxiliary matrix holding the
    // transpose of matrices like
    // matrix B
    bt.setZero();
    IVector gamma = new IVector(m); // [gamma] = [A]^-1 . [p]^T
    IVector dGamma = new IVector(m); // [dGamma]
    IVector p = new IVector(m); // basis functions
    IMatrix pp = new IMatrix(m, m); // [p]^T . [p]
    pp.setZero();
    IMatrix dp = new IMatrix(m, 2); // basis functions first derivative
    dp.setZero();
    IVector paux = new IVector(m); // auxiliary variable to hold vector like
    // quantities
    double w; // node weight
    IVector dw = new IVector(2); // first derivative of node weight

    // Loop over mesh free nodes in order to evaluate all variables needed
    // calculate the shape function and its first spatial derivative
    nodeIter = nodes.listIterator();
    int i = -1;
    while (nodeIter.hasNext()) {
      mfNode = nodeIter.next();
      i++;
      // xqShift = mfNode.getShift(xq);
      // p = ((Polynomial) getBf()).computeBasis(xqShift);
      p = ((Polynomial) getBf()).computeBasis(mfNode.getPoint());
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
      w = dw.getElement(0); // dwdx
      aux.scale(w, pp); // dwdx . [p]^T . [p]
      dAdx.add(aux); // [dAdx]_I

      // dBdx
      paux.scale(w, p); // dwdx . [p]
      dBdx.setColumn(i, paux); // [dBdx]_I

      // dAdy
      w = dw.getElement(1); // dwdy
      aux.scale(w, pp); // dwdy . [p]^T . [p]
      dAdy.add(aux); // [dAdy]_I

      // dBdy
      paux.scale(w, p); // dwdy . [p]
      dBdy.setColumn(i, paux); // [dBdy]_I
    }

    // compute the shape function first derivative
    // xqShift.setX(0);
    // xqShift.setY(0);
    // p = ((Polynomial) getBf()).computeBasis(xqShift);
    // dp = ((Polynomial) getBf()).computeBasisFirstDerivative(xqShift);
    p = ((Polynomial) getBf()).computeBasis(xq);
    dp = ((Polynomial) getBf()).computeBasisFirstDerivative(xq);
    IVector phi = new IVector(nodes.size());
    IMatrix dphi = new IMatrix(nodes.size(), 3);

    // TODO Consider Ted's improvements, i.e., use LU decomposition to speed
    // up
    // shape function
    // if (mfNode.getLabel().equals("22")) {
    //
    // }
    aux = a.inverse(); // Here I should have used a LU decomposition
    // begin debug
    // if (xq.getX() == 0) {
    // System.out.format("xQ [%8.3f, %8.3f]%n", xq.getX(), xq.getY());
    // for (int ia = 0; ia < aux.getNumRow(); ia++) {
    // for (int ja = 0; ja < aux.getNumCol(); ja++) {
    // System.out.format(" %12.9f", aux.getElement(ia, ja));
    // }
    // System.out.println();
    // }
    // System.out.format(" p=[");
    // for (int ja = 0; ja < p.getSize(); ja++) {
    // System.out.format(" %e", p.getElement(ja));
    // }
    // System.out.println("]");
    // System.out.format("phnh=[");
    // for (int ja = 0; ja < phnh.getSize(); ja++) {
    // System.out.format(" %e", phnh.getElement(ja));
    // }
    // System.out.println("]");
    // }
    // end debug
    phnh.negate(); // -[ph.nh] (ph here stands for the fem contribution)
    p.add(phnh); // [p_aux] = [p] - [ph . nh]
    // begin debug
    // if (xq.getX() == 0) {
    // System.out.format("p-ph=[");
    // for (int ja = 0; ja < p.getSize(); ja++) {
    // System.out.format(" %e", p.getElement(ja));
    // }
    // System.out.println("]");
    // }
    // end debug
    gamma.mul(p, aux); // [gamma] = [A]^-1 . [p_aux]^T
    bt.transpose(b);
    phi.mul(bt, gamma); // [phi]^T = [B]^T . [gamma]
    dphi.setColumn(0, phi);

    // dphidx
    p.mul(dAdx, gamma); // [p] = [dAdx] . [gamma]
    p.negate(); // [p] = -[dAdx] . [gamma]
    paux.set(dphnh.getColumn(0)); // [paux] = dnhdx . [ph] + nh . [dphdx]
    paux.negate(); // [paux] = -(dnhdx . [ph] + nh . [dphdx])
    paux.add(dp.getColumn(0)); // [paux] = dpdx - (dnhdx . [ph] + nh .
    // [dphdx])
    p.add(paux); // [p] = [dpdx] - [dAdx] . [gamma]
    dGamma.mul(p, aux); // [dGammaDx]
    // bt.transpose(b);
    phi.mul(bt, dGamma); // [B]^T . [dGammaDx]
    dphi.setColumn(1, phi);
    bt.transpose(dBdx);
    phi.mul(bt, gamma); // [dBdx]^T . [gamma]
    phi.add(dphi.getColumn(1)); // [B]^T . [dGammaDx] + [dBdx]^T . [gamma]
    dphi.setColumn(1, phi); // dphidx

    // dphidy
    p.mul(dAdy, gamma); // [p] = [dAdy] . [gamma]
    p.negate(); // [p] = -[dAdy] . [gamma]
    paux.set(dphnh.getColumn(1)); // [paux] = dnhdy . [ph] + nh . [dphdy]
    paux.negate(); // [paux] = -(dnhdy . [ph] + nh . [dphdy])
    paux.add(dp.getColumn(1)); // [paux] = dpdy - (dnhdy . [ph] + nh .
    // [dphdy])
    p.add(paux); // [p] = [dpdy] - [dAdy] . [gamma]
    dGamma.mul(p, aux); // [dGammaDy]
    bt.transpose(b);
    phi.mul(bt, dGamma); // [B]^T . [dGammaDy]
    dphi.setColumn(2, phi);
    bt.transpose(dBdy);
    phi.mul(bt, gamma); // [dBdy]^T . [gamma]
    phi.add(dphi.getColumn(2)); // [B]^T . [dGammaDy] + [dBdy]^T . [gamma]
    dphi.setColumn(2, phi); // dphidy

    // TODO Should have stored the transposed matrix
    // A quick fix, although not efficient, follows
    IMatrix dphiT = new IMatrix(dphi.getNumCol(), dphi.getNumRow());
    dphiT.transpose(dphi);

    return dphiT;
  }

  @Override
  public IMatrix getShapeFunction(IPoint3d xq, ArrayList<MfreeNode> nodes, Element el) {
    // get the system environment variables
    Map<String, String> envMap = System.getenv();
    boolean debug = false;
    if (envMap.get("INSANE_DEBUG") != null && envMap.get("INSANE_DEBUG").toLowerCase().equals("true")) {
      debug = true;
    }
    
//    if(el.getElementValues().containsKey("GLOBAL_ELEMENT")){
//      Element elementSon = el;
//
//      // verifying if is global-local step 3 analysis - if is step 3, now the
//      // element is global - to verify if the element is in step 3, observe if
//      // there is more than 1 element son
//      if (((ParametricElement) elementSon).isStep3()) {
//        ParametricElement elementFather = ((ParametricElement) el.getElementValues("GLOBAL_ELEMENT"));
//        el = elementFather;
//      }
//      
//      return new IMatrix();
//    
//    } else {
    // Setup element contribution
    // TODO Check dimensions of matrices
    int m = ((Polynomial) getBf()).getNumberOfBasisFunctions();
    IVector ph = new IVector(m); // basis functions
    IVector phnh = new IVector(m); // element contribution
    IMatrix dph = new IMatrix(m, 2); // basis functions first derivative
    IVector phdnx = new IVector(m); // basis functions times derived fem
    // shape function w.r.t. x
    IVector phdny = new IVector(m); // basis functions times derived fem
    // shape function w.r.t. y
    IMatrix dphnh = new IMatrix(m, 2); // derived basis functions times fem
    // shape function
    dphnh.setZero();
    dph.setZero();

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

      // Evaluate element contribution to form the mesh free shape
      // function
      if (insideElement) {
        IMatrix cartesianNodalCoordsMatrix = el.getLocalCartesianNodalCoordsMatrix();
        IVector femShapeFunction = el.getShape().getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        IMatrix femDerivedShapeFunction = el.getShape().getDerivedShapeFunction(naturalCoords,
            cartesianNodalCoordsMatrix);
        IMatrix aux = new IMatrix(femDerivedShapeFunction);
        IMatrix jacobian = new IMatrix(femDerivedShapeFunction.getNumRow(), femDerivedShapeFunction.getNumRow());
        jacobian.setZero();
        jacobian.mul(femDerivedShapeFunction, cartesianNodalCoordsMatrix);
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
        dphnh.setZero();
        xq.toVector().write(" --> (xq): = ");

        for (int i = 0; i < el.getIncidence().size(); i++) {
          mfNode = (MfreeNode) el.getIncidence().get(i).getNode();
          // xqShift = mfNode.getShift(xq);
          // if
          // (el.getIncidence().get(i).getNodeValues(MfreeNode.ACTIVE).getBooleanPointValue(0))
          // {
          if (mfNode.getNodeValues(MfreeNode.ACTIVE).getBooleanPointValue(0)) {
            ph = ((Polynomial) getBf()).computeBasis(el.getIncidence().get(i).getPoint());
            dph = ((Polynomial) getBf()).computeBasisFirstDerivative(el.getIncidence().get(i).getPoint());
            // ph = ((Polynomial) getBf()).computeBasis(xqShift);
            // dph = ((Polynomial)
            // getBf()).computeBasisFirstDerivative(xqShift);
            // ph = ((Polynomial)
            // getBf()).computeBasis(mfNode.getPoint());
            // dph = ((Polynomial)
            // getBf()).computeBasisFirstDerivative(mfNode.getPoint());
            // ph = ((Polynomial) getBf()).computeBasis(xq);
            // dph = ((Polynomial)
            // getBf()).computeBasisFirstDerivative(xq);
            phnh.add(ph.scale2(femShapeFunction.getElement(i)));
            // dphnh.add(dph.scale2(femShapeFunction.getElement(i)));
            phdnx.add(ph.scale2(femDerivedShapeFunction.getElement(0, i)));
            phdny.add(ph.scale2(femDerivedShapeFunction.getElement(1, i)));

            if (debug) {
              System.out.println(" *** ElementNode: " + el.getIncidence().get(i).getLabel());
              System.out.println(" --> shape(" + (i + 1) + "): " + femShapeFunction.getElement(i));
              ph.write(" --> (ph): ");
              phnh.write(" --> (phnh): ");
              dph.write(" --> (dph): ");
              dphnh.write(" --> (dphnh): ");
              phdnx.write(" --> (phdnx): ");
              phdny.write(" --> (phdny): ");
            }
          } // end if
        } // end element contribution
          // begin test
          // phdnx.add(dphnh.getColumn(0));
          // phdny.add(dphnh.getColumn(1));
          // phdnx.write(" --> (phdnx): ");
          // phdny.write(" --> (phdny): ");
          // end test
          // dphnh now holds dnh.ph + (nh.dph) * 0 <== incluir qdo
          // usar
          // shift
        dphnh.setColumn(0, phdnx);
        dphnh.setColumn(1, phdny);
        dphnh.write(" --> (dphnh): ");
      } // end if outOfBoundary
    } // end while

    int nNodes = nodes.size();

    IMatrix a = new IMatrix(m, m); // moment matrix
    a.setZero();
    IMatrix dAdx = new IMatrix(m, m); // first derivative of the moment
    // matrix w.r.t. x
    dAdx.setZero();
    IMatrix dAdy = new IMatrix(m, m); // first derivative of the moment
    // matrix w.r.t. y
    dAdy.setZero();
    IMatrix aux = new IMatrix(m, m); // holds the inverse of the moment
    // matrix
    aux.setZero();
    IMatrix b = new IMatrix(m, nNodes); // matrix B
    b.setZero();
    IMatrix dBdx = new IMatrix(m, nNodes); // first derivative of the moment
    // matrix w.r.t. x
    dBdx.setZero();
    IMatrix dBdy = new IMatrix(m, nNodes); // first derivative of the moment
    // matrix w.r.t. y
    dBdy.setZero();
    IMatrix bt = new IMatrix(nNodes, m); // auxiliary matrix holding the
    // transpose of matrices like
    // matrix B
    bt.setZero();
    IVector gamma = new IVector(m); // [gamma] = [A]^-1 . [p]^T
    IVector dGamma = new IVector(m); // [dGamma]
    IVector p = new IVector(m); // basis functions
    IMatrix pp = new IMatrix(m, m); // [p]^T . [p]
    pp.setZero();
    IMatrix dp = new IMatrix(m, 2); // basis functions first derivative
    dp.setZero();
    IVector paux = new IVector(m); // auxiliary variable to hold vector like
    // quantities
    double w; // node weight
    IVector dw = new IVector(2); // first derivative of node weight

    // Loop over mesh free nodes in order to evaluate all variables needed
    // calculate the shape function and its first spatial derivative
    ListIterator<MfreeNode> nodeIter = nodes.listIterator();
    // nodeIter = nodes.listIterator();
    int i = -1;
    while (nodeIter.hasNext()) {
      mfNode = nodeIter.next();
      i++;
      // xqShift = mfNode.getShift(xq);
      // p = ((Polynomial) getBf()).computeBasis(xqShift);
      p = ((Polynomial) getBf()).computeBasis(mfNode.getPoint());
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
      w = dw.getElement(0); // dwdx
      aux.scale(w, pp); // dwdx . [p]^T . [p]
      dAdx.add(aux); // [dAdx]_I

      // dBdx
      paux.scale(w, p); // dwdx . [p]
      dBdx.setColumn(i, paux); // [dBdx]_I

      // dAdy
      w = dw.getElement(1); // dwdy
      aux.scale(w, pp); // dwdy . [p]^T . [p]
      dAdy.add(aux); // [dAdy]_I

      // dBdy
      paux.scale(w, p); // dwdy . [p]
      dBdy.setColumn(i, paux); // [dBdy]_I
    }

    // compute the shape function first derivative
    // xqShift.setX(0);
    // xqShift.setY(0);
    // p = ((Polynomial) getBf()).computeBasis(xqShift);
    // dp = ((Polynomial) getBf()).computeBasisFirstDerivative(xqShift);
    p = ((Polynomial) getBf()).computeBasis(xq);
    dp = ((Polynomial) getBf()).computeBasisFirstDerivative(xq);
    IVector phi = new IVector(nodes.size());
    IMatrix dphi = new IMatrix(nodes.size(), 3);

    // TODO Consider Ted's improvements, i.e., use LU decomposition to speed
    // up
    // shape function
    // if (mfNode.getLabel().equals("22")) {
    //
    // }
    // aux = a.pseudoInverse(); // Here I should have used a LU
    // decomposition
    // aux = a.inverse();
    IVector perm = new IVector(a.getNumRow());
    aux.setZero();
    a.lud(aux, perm); // aux stores the LU decomposition of A

    // begin debug
    // if (xq.getX() == 0) {
    // System.out.format("xQ [%8.3f, %8.3f]%n", xq.getX(), xq.getY());
    // for (int ia = 0; ia < aux.getNumRow(); ia++) {
    // for (int ja = 0; ja < aux.getNumCol(); ja++) {
    // System.out.format(" %12.9f", aux.getElement(ia, ja));
    // }
    // System.out.println();
    // }
    // System.out.format(" p=[");
    // for (int ja = 0; ja < p.getSize(); ja++) {
    // System.out.format(" %e", p.getElement(ja));
    // }
    // System.out.println("]");
    // System.out.format("phnh=[");
    // for (int ja = 0; ja < phnh.getSize(); ja++) {
    // System.out.format(" %e", phnh.getElement(ja));
    // }
    // System.out.println("]");
    // }
    // end debug
    phnh.negate(); // -[ph.nh] (ph here stands for the fem contribution)
    p.add(phnh); // [p_aux] = [p] - [ph . nh]
    // begin debug
    // if (xq.getX() == 0) {
    // System.out.format("p-ph=[");
    // for (int ja = 0; ja < p.getSize(); ja++) {
    // System.out.format(" %e", p.getElement(ja));
    // }
    // System.out.println("]");
    // }
    // end debug
    // gamma.mul(p, aux); // [gamma] = [A]^-1 . [p_aux]^T
    gamma.ludBackSolve(aux, p, perm); // [gamma] = [A]^-1 . [p_aux]^T
    bt.transpose(b);
    phi.mul(bt, gamma); // [phi]^T = [B]^T . [gamma]
    dphi.setColumn(0, phi);

    // dphidx
    p.mul(dAdx, gamma); // [p] = [dAdx] . [gamma]
    p.negate(); // [p] = -[dAdx] . [gamma]
    paux.set(dphnh.getColumn(0)); // [paux] = dnhdx . [ph] + nh . [dphdx]
    paux.negate(); // [paux] = -(dnhdx . [ph] + nh . [dphdx])
    paux.add(dp.getColumn(0)); // [paux] = dpdx - (dnhdx . [ph] + nh .
    // [dphdx])
    p.add(paux); // [p] = [dpdx] - [dAdx] . [gamma]
    // dGamma.mul(p, aux); // [dGammaDx]
    dGamma.ludBackSolve(aux, p, perm);
    // bt.transpose(b);
    phi.mul(bt, dGamma); // [B]^T . [dGammaDx]
    dphi.setColumn(1, phi);
    bt.transpose(dBdx);
    phi.mul(bt, gamma); // [dBdx]^T . [gamma]
    phi.add(dphi.getColumn(1)); // [B]^T . [dGammaDx] + [dBdx]^T . [gamma]
    dphi.setColumn(1, phi); // dphidx

    // dphidy
    p.mul(dAdy, gamma); // [p] = [dAdy] . [gamma]
    p.negate(); // [p] = -[dAdy] . [gamma]
    paux.set(dphnh.getColumn(1)); // [paux] = dnhdy . [ph] + nh . [dphdy]
    paux.negate(); // [paux] = -(dnhdy . [ph] + nh . [dphdy])
    paux.add(dp.getColumn(1)); // [paux] = dpdy - (dnhdy . [ph] + nh .
    // [dphdy])
    p.add(paux); // [p] = [dpdy] - [dAdy] . [gamma]
    // dGamma.mul(p, aux); // [dGammaDy]
    dGamma.ludBackSolve(aux, p, perm);
    bt.transpose(b);
    phi.mul(bt, dGamma); // [B]^T . [dGammaDy]
    dphi.setColumn(2, phi);
    bt.transpose(dBdy);
    phi.mul(bt, gamma); // [dBdy]^T . [gamma]
    phi.add(dphi.getColumn(2)); // [B]^T . [dGammaDy] + [dBdy]^T . [gamma]
    dphi.setColumn(2, phi); // dphidy

    // TODO Should have stored the transposed matrix
    // A quick fix, although not efficient, follows
    IMatrix dphiT = new IMatrix(dphi.getNumCol(), dphi.getNumRow());
    dphiT.transpose(dphi);
    
    return dphiT;
  //  }
    }

  @Override
  public double getShapeFunctionOnly(IPoint3d xq, MfreeNode node) {
    int m = ((Polynomial) getBf()).getNumberOfBasisFunctions();
    MfreeNode mfNode;
    ArrayList<MfreeNode> nodes = node.getSupportDomain();

    IMatrix a = new IMatrix(m, m); // moment matrix
    a.setZero();

    IMatrix aux = new IMatrix(m, m); // holds the inverse of the moment matrix
    aux.setZero();

    IVector gamma = new IVector(m); // [gamma] = [A]^-1 . [p]^T

    IVector p = new IVector(m); // basis functions

    IMatrix pp = new IMatrix(m, m); // [p]^T . [p]
    pp.setZero();

    IVector bI = new IVector(m); // B_I = B_I = w . [p]
    double w; // node weight

    ListIterator<MfreeNode> nodeIter = nodes.listIterator();
    while (nodeIter.hasNext()) {
      mfNode = nodeIter.next();
      p = ((Polynomial) getBf()).computeBasis(mfNode.getPoint());
      w = mfNode.getNodeWeight(xq);

      // compute the moment matrix A
      pp.mul(p, p); // [p]^T . [p]
      aux.scale(w, pp); // w . [p]^T . [p]
      a.add(aux); // A_I
    }

    p = ((Polynomial) getBf()).computeBasis(node.getPoint());
    w = node.getNodeWeight(xq);
    // compute the matrix B
    bI.scale(w, p); // B_I = w . [p]

    double phi;

    IVector perm = new IVector(a.getNumRow());
    aux.setZero();
    a.lud(aux, perm); // aux stores the LU decomposition of A

    p = ((Polynomial) getBf()).computeBasis(xq);
    gamma.ludBackSolve(aux, p, perm); // [gamma] = [A]^-1 . [p_aux]^T
    phi = IVector.mul(bI, gamma); // [phi]^T = [B_I] . [gamma]

    return phi;
  }

  public IMatrix getShapeFunction(IPoint3d xq, ArrayList<MfreeNode> nodes, ArrayList<Element> elements) {
    // get the system environment variables
    Map<String, String> envMap = System.getenv();
    boolean debug = false;
    if (envMap.get("INSANE_DEBUG") != null && envMap.get("INSANE_DEBUG").toLowerCase().equals("true")) {
      debug = true;
    }

    // Check whether there is at least one element attached to a MfreeNode
    // TODO Here I could check if xq is inside an element, so the shape
    // function
    // evaluation would eliminate a loop over the list created here.

    Iterator<Element> elemIter = elements.iterator();
    Element elem = null;
    boolean foundElement = false;
    while (elemIter.hasNext() && !foundElement) {
      elem = elemIter.next();
      double[] naturalCoords = elem.getNaturalCoords(xq).getCoords();
      boolean insideElement = true;
      for (int i = 0; i < naturalCoords.length; i++) {
        insideElement = insideElement && (Math.abs(naturalCoords[i]) <= (1.0 + 1.0e-8));
      }
      if (insideElement) {
        foundElement = true;
      } else {
        elem = null;
      }
      if (debug) {
        System.out.print(elem.getLabel() + " ");
      }
    }
    if (debug) {
      System.out.println();
    }

    // If there is at least one element affecting the shape functions,
    // compute such contribution

    // Setup element contribution
    // TODO Check dimensions of matrices
    int m = ((Polynomial) getBf()).getNumberOfBasisFunctions();
    IVector ph = new IVector(m); // basis functions
    IVector phnh = new IVector(m); // element contribution
    IMatrix dph = new IMatrix(m, 2); // basis functions first derivative
    IVector phdnx = new IVector(m); // basis functions times derived fem
    // shape function w.r.t. x
    IVector phdny = new IVector(m); // basis functions times derived fem
    // shape function w.r.t. y
    IMatrix dphnh = new IMatrix(m, 2); // derived basis functions times fem
    // shape function
    dphnh.setZero();
    dph.setZero();

    MfreeNode mfNode;
    // IPoint3d xqShift = new IPoint3d();
    if (foundElement) {
      double[] naturalCoords = elem.getNaturalCoords(xq).getCoords();

      // Check whether xq is inside element
      // TODO What if a point is on the boundary of an element?
      // TODO Truncation errors. Computational geometry algorithms???
      boolean insideElement = true;
      for (int i = 0; i < naturalCoords.length; i++) {
        insideElement = insideElement && (Math.abs(naturalCoords[i]) <= (1.0 + 1.0e-8));
        // insideElement = insideElement && (Math.abs(naturalCoords[i])
        // <= 1.0);
        // insideElement = insideElement &&
        // (Math.abs(Math.abs(naturalCoords[i]) - 1.0) >= 1.0e-8);
      }

      // Evaluate element contribution to form the mesh free shape
      // function
      if (insideElement) {
        // foundElement = true;
        IMatrix cartesianNodalCoordsMatrix = elem.getLocalCartesianNodalCoordsMatrix();
        IVector femShapeFunction = elem.getShape().getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        IMatrix femDerivedShapeFunction = elem.getShape().getDerivedShapeFunction(naturalCoords,
            cartesianNodalCoordsMatrix);
        IMatrix aux = new IMatrix(femDerivedShapeFunction);
        IMatrix jacobian = new IMatrix(femDerivedShapeFunction.getNumRow(), femDerivedShapeFunction.getNumRow());
        jacobian.setZero();
        jacobian.mul(femDerivedShapeFunction, cartesianNodalCoordsMatrix);
        aux.mul(jacobian.inverse(), femDerivedShapeFunction);
        femDerivedShapeFunction.set(aux);
        femDerivedShapeFunction.write("*** Element (" + elem.getLabel() + ") global derived shape function");
        femShapeFunction.write("*** Element (" + elem.getLabel() + ") shape function ");

        if (debug) {
          System.out.println(" *** Element: " + elem.getLabel());
          System.out.print(" *** ElementNode: ");
          for (int i = 0; i < elem.getIncidence().size(); i++) {
            System.out.print("[" + elem.getIncidence().get(i).getLabel() + " (" + elem.getIncidence().get(i).getX()
                + ", " + elem.getIncidence().get(i).getY() + ") "
                + elem.getIncidence().get(i).getNodeValues(MfreeNode.ACTIVE).getBooleanPointValue(0) + "], ");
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
        dphnh.setZero();
        xq.toVector().write(" --> (xq): = ");

        for (int i = 0; i < elem.getIncidence().size(); i++) {
          mfNode = (MfreeNode) elem.getIncidence().get(i).getNode();
          // xqShift = mfNode.getShift(xq);
          // if
          // (el.getIncidence().get(i).getNodeValues(MfreeNode.ACTIVE).getBooleanPointValue(0))
          // {
          if (mfNode.getNodeValues(MfreeNode.ACTIVE).getBooleanPointValue(0)) {
            ph = ((Polynomial) getBf()).computeBasis(elem.getIncidence().get(i).getPoint());
            dph = ((Polynomial) getBf()).computeBasisFirstDerivative(elem.getIncidence().get(i).getPoint());
            // ph = ((Polynomial) getBf()).computeBasis(xqShift);
            // dph = ((Polynomial)
            // getBf()).computeBasisFirstDerivative(xqShift);
            // ph = ((Polynomial)
            // getBf()).computeBasis(mfNode.getPoint());
            // dph = ((Polynomial)
            // getBf()).computeBasisFirstDerivative(mfNode.getPoint());
            // ph = ((Polynomial) getBf()).computeBasis(xq);
            // dph = ((Polynomial)
            // getBf()).computeBasisFirstDerivative(xq);
            phnh.add(ph.scale2(femShapeFunction.getElement(i)));
            dphnh.add(dph.scale2(femShapeFunction.getElement(i)));
            phdnx.add(ph.scale2(femDerivedShapeFunction.getElement(0, i)));
            phdny.add(ph.scale2(femDerivedShapeFunction.getElement(1, i)));

            if (debug) {
              System.out.println(" *** ElementNode: " + elem.getIncidence().get(i).getLabel());
              System.out.println(" --> shape(" + (i + 1) + "): " + femShapeFunction.getElement(i));
              ph.write(" --> (ph): ");
              phnh.write(" --> (phnh): ");
              dph.write(" --> (dph): ");
              dphnh.write(" --> (dphnh): ");
              phdnx.write(" --> (phdnx): ");
              phdny.write(" --> (phdny): ");
            }
          } // end if
        } // end element contribution
        phdnx.add(dphnh.getColumn(0));
        phdny.add(dphnh.getColumn(1));
        phdnx.write(" --> (phdnx): ");
        phdny.write(" --> (phdny): ");
        // dphnh now holds dnh.ph + nh.dph
        dphnh.setColumn(0, phdnx);
        dphnh.setColumn(1, phdny);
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
    IMatrix dAdx = new IMatrix(m, m); // first derivative of the moment
    // matrix w.r.t. x
    dAdx.setZero();
    IMatrix dAdy = new IMatrix(m, m); // first derivative of the moment
    // matrix w.r.t. y
    dAdy.setZero();
    IMatrix aux = new IMatrix(m, m); // holds the inverse of the moment
    // matrix
    aux.setZero();
    IMatrix b = new IMatrix(m, nNodes); // matrix B
    b.setZero();
    IMatrix dBdx = new IMatrix(m, nNodes); // first derivative of the moment
    // matrix w.r.t. x
    dBdx.setZero();
    IMatrix dBdy = new IMatrix(m, nNodes); // first derivative of the moment
    // matrix w.r.t. y
    dBdy.setZero();
    IMatrix bt = new IMatrix(nNodes, m); // auxiliary matrix holding the
    // transpose of matrices like
    // matrix B
    bt.setZero();
    IVector gamma = new IVector(m); // [gamma] = [A]^-1 . [p]^T
    IVector dGamma = new IVector(m); // [dGamma]
    IVector p = new IVector(m); // basis functions
    IMatrix pp = new IMatrix(m, m); // [p]^T . [p]
    pp.setZero();
    IMatrix dp = new IMatrix(m, 2); // basis functions first derivative
    dp.setZero();
    IVector paux = new IVector(m); // auxiliary variable to hold vector like
    // quantities
    double w; // node weight
    IVector dw = new IVector(2); // first derivative of node weight

    // Loop over mesh free nodes in order to evaluate all variables needed
    // calculate the shape function and its first spatial derivative
    ListIterator<MfreeNode> nodeIter = nodes.listIterator();
    int i = -1;
    while (nodeIter.hasNext()) {
      mfNode = nodeIter.next();
      i++;
      // xqShift = mfNode.getShift(xq);
      // p = ((Polynomial) getBf()).computeBasis(xqShift);
      p = ((Polynomial) getBf()).computeBasis(mfNode.getPoint());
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
      w = dw.getElement(0); // dwdx
      aux.scale(w, pp); // dwdx . [p]^T . [p]
      dAdx.add(aux); // [dAdx]_I

      // dBdx
      paux.scale(w, p); // dwdx . [p]
      dBdx.setColumn(i, paux); // [dBdx]_I

      // dAdy
      w = dw.getElement(1); // dwdy
      aux.scale(w, pp); // dwdy . [p]^T . [p]
      dAdy.add(aux); // [dAdy]_I

      // dBdy
      paux.scale(w, p); // dwdy . [p]
      dBdy.setColumn(i, paux); // [dBdy]_I
    }

    // compute the shape function first derivative
    // xqShift.setX(0);
    // xqShift.setY(0);
    // p = ((Polynomial) getBf()).computeBasis(xqShift);
    // dp = ((Polynomial) getBf()).computeBasisFirstDerivative(xqShift);
    p = ((Polynomial) getBf()).computeBasis(xq);
    dp = ((Polynomial) getBf()).computeBasisFirstDerivative(xq);
    IVector phi = new IVector(nodes.size());
    IMatrix dphi = new IMatrix(nodes.size(), 3);

    // TODO Consider Ted's improvements, i.e., use LU decomposition to speed
    // up
    // shape function
    // if (mfNode.getLabel().equals("22")) {
    //
    // }
    aux = a.inverse(); // Here I should have used a LU decomposition
    // begin debug
    // if (xq.getX() == 0) {
    // System.out.format("xQ [%8.3f, %8.3f]%n", xq.getX(), xq.getY());
    // for (int ia = 0; ia < aux.getNumRow(); ia++) {
    // for (int ja = 0; ja < aux.getNumCol(); ja++) {
    // System.out.format(" %12.9f", aux.getElement(ia, ja));
    // }
    // System.out.println();
    // }
    // System.out.format(" p=[");
    // for (int ja = 0; ja < p.getSize(); ja++) {
    // System.out.format(" %e", p.getElement(ja));
    // }
    // System.out.println("]");
    // System.out.format("phnh=[");
    // for (int ja = 0; ja < phnh.getSize(); ja++) {
    // System.out.format(" %e", phnh.getElement(ja));
    // }
    // System.out.println("]");
    // }
    // end debug
    phnh.negate(); // -[ph.nh] (ph here stands for the fem contribution)
    p.add(phnh); // [p_aux] = [p] - [ph . nh]
    // begin debug
    // if (xq.getX() == 0) {
    // System.out.format("p-ph=[");
    // for (int ja = 0; ja < p.getSize(); ja++) {
    // System.out.format(" %e", p.getElement(ja));
    // }
    // System.out.println("]");
    // }
    // end debug
    gamma.mul(p, aux); // [gamma] = [A]^-1 . [p_aux]^T
    bt.transpose(b);
    phi.mul(bt, gamma); // [phi]^T = [B]^T . [gamma]
    dphi.setColumn(0, phi);

    // dphidx
    p.mul(dAdx, gamma); // [p] = [dAdx] . [gamma]
    p.negate(); // [p] = -[dAdx] . [gamma]
    paux.set(dphnh.getColumn(0)); // [paux] = dnhdx . [ph] + nh . [dphdx]
    paux.negate(); // [paux] = -(dnhdx . [ph] + nh . [dphdx])
    paux.add(dp.getColumn(0)); // [paux] = dpdx - (dnhdx . [ph] + nh .
    // [dphdx])
    p.add(paux); // [p] = [dpdx] - [dAdx] . [gamma]
    dGamma.mul(p, aux); // [dGammaDx]
    // bt.transpose(b);
    phi.mul(bt, dGamma); // [B]^T . [dGammaDx]
    dphi.setColumn(1, phi);
    bt.transpose(dBdx);
    phi.mul(bt, gamma); // [dBdx]^T . [gamma]
    phi.add(dphi.getColumn(1)); // [B]^T . [dGammaDx] + [dBdx]^T . [gamma]
    dphi.setColumn(1, phi); // dphidx

    // dphidy
    p.mul(dAdy, gamma); // [p] = [dAdy] . [gamma]
    p.negate(); // [p] = -[dAdy] . [gamma]
    paux.set(dphnh.getColumn(1)); // [paux] = dnhdy . [ph] + nh . [dphdy]
    paux.negate(); // [paux] = -(dnhdy . [ph] + nh . [dphdy])
    paux.add(dp.getColumn(1)); // [paux] = dpdy - (dnhdy . [ph] + nh .
    // [dphdy])
    p.add(paux); // [p] = [dpdy] - [dAdy] . [gamma]
    dGamma.mul(p, aux); // [dGammaDy]
    bt.transpose(b);
    phi.mul(bt, dGamma); // [B]^T . [dGammaDy]
    dphi.setColumn(2, phi);
    bt.transpose(dBdy);
    phi.mul(bt, gamma); // [dBdy]^T . [gamma]
    phi.add(dphi.getColumn(2)); // [B]^T . [dGammaDy] + [dBdy]^T . [gamma]
    dphi.setColumn(2, phi); // dphidy

    // TODO Should have stored the transposed matrix
    // A quick fix, although not efficient, follows
    IMatrix dphiT = new IMatrix(dphi.getNumCol(), dphi.getNumRow());
    dphiT.transpose(dphi);

    return dphiT;
  }

  @Override
  public IVector getShapeFunctionOnly(IPoint3d xq, ArrayList<MfreeNode> nodes, Element couplingElement) {
    // TODO Right now, use the complete version. After this.getShapeFunction
    // is
    // fully tested, remove the evaluation of the first derivative to speed
    // up.
    IMatrix aux = this.getShapeFunction(xq, nodes, couplingElement);
    IVector phi = new IVector(aux.getNumCol());
    aux.getRow(0, phi);
    return phi;
  }

  public IVector getShapeFunctionOnly(IPoint3d xq, ArrayList<MfreeNode> nodes, ArrayList<Element> couplingElements) {
    // TODO Right now, use the complete version. After this.getShapeFunction
    // is
    // fully tested, remove the evaluation of the first derivative to speed
    // up.
    IMatrix aux = this.getShapeFunction(xq, nodes, couplingElements);
    IVector phi = new IVector(aux.getNumCol());
    aux.getRow(0, phi);
    return phi;
  }

  public IMatrix getShapeFunction(IPoint3d xq, TreeSet<MfreeNode> nodes) {
    int m = ((Polynomial) getBf()).getNumberOfBasisFunctions();
    int nNodes = nodes.size();
    IMatrix a = new IMatrix(m, m); // moment matrix
    a.setZero();
    IMatrix dAdx = new IMatrix(m, m); // first derivative of the moment
    // matrix w.r.t. x
    dAdx.setZero();
    IMatrix dAdy = new IMatrix(m, m); // first derivative of the moment
    // matrix w.r.t. y
    dAdy.setZero();
    IMatrix aux = new IMatrix(m, m);
    aux.setZero();
    IMatrix b = new IMatrix(m, nNodes);
    b.setZero();
    IMatrix dBdx = new IMatrix(m, nNodes); // first derivative of the moment
    // matrix w.r.t. x
    dBdx.setZero();
    IMatrix dBdy = new IMatrix(m, nNodes); // first derivative of the moment
    // matrix w.r.t. y
    dBdy.setZero();
    IMatrix bt = new IMatrix(nNodes, m);
    bt.setZero();
    IVector gamma = new IVector(m);
    IVector dGamma = new IVector(m);
    IVector p = new IVector(m); // basis functions
    IMatrix pp = new IMatrix(m, m); // [p]^T . [p]
    pp.setZero();
    IMatrix dp = new IMatrix(m, 2); // basis functions first derivative
    dp.setZero();
    IVector paux = new IVector(m);
    double w;
    IVector dw = new IVector(2);
    MfreeNode node;
    // IPoint3d xqShift = new IPoint3d();
    int i = -1;
    Iterator<MfreeNode> nodeIterator = nodes.iterator();
    while (nodeIterator.hasNext()) {
      node = nodeIterator.next();
      // xqShift = node.getShift(xq);
      i++;
      // p = ((Polynomial) getBf()).computeBasis(xqShift);
      p = ((Polynomial) getBf()).computeBasis(node.getPoint());
      w = node.getNodeWeight(xq);
      dw = node.getNodeWeightFirstDerivative(xq);

      // compute the moment matrix A
      pp.mul(p, p); // [p]^T . [p]
      aux.scale(w, pp); // w . [p]^T . [p]
      a.add(aux); // A_I

      // compute the matrix B
      paux.scale(w, p); // w . [p]
      b.setColumn(i, paux); // B_I

      // dAdx
      w = dw.getElement(0); // dwdx
      aux.scale(w, pp); // dwdx . [p]^T . [p]
      dAdx.add(aux); // [dAdx]_I

      // dBdx
      paux.scale(w, p); // dwdx . [p]
      dBdx.setColumn(i, paux); // [dBdx]_I

      // dAdy
      w = dw.getElement(1); // dwdy
      aux.scale(w, pp); // dwdy . [p]^T . [p]
      dAdy.add(aux); // [dAdy]_I

      // dBdy
      paux.scale(w, p); // dwdy . [p]
      dBdy.setColumn(i, paux); // [dBdy]_I
    }

    // compute the shape function first derivative
    // xqShift.setX(0.0);
    // xqShift.setY(0.0);
    // p = ((Polynomial) getBf()).computeBasis(xqShift);
    // dp = ((Polynomial) getBf()).computeBasisFirstDerivative(xqShift);
    p = ((Polynomial) getBf()).computeBasis(xq);
    dp = ((Polynomial) getBf()).computeBasisFirstDerivative(xq);
    IVector phi = new IVector(nodes.size());
    IMatrix dphi = new IMatrix(nodes.size(), 3);

    // shape function
    aux = a.inverse();
    gamma.mul(p, aux); // [gamma] = [A]^-1 . [p]^T
    bt.transpose(b);
    phi.mul(bt, gamma); // [phi]^T = [B]^T . [gamma]
    // dph = ((Polynomial) getBf()).computeBasisFirst
    dphi.setColumn(0, phi);

    // dphidx
    p.mul(dAdx, gamma); // [dAdx] . [gamma]
    p.negate();
    p.add(dp.getColumn(0)); // [dpdx] - [dAdx] . [gamma]
    dGamma.mul(p, aux); // [dGammaDx]
    bt.transpose(b);
    phi.mul(bt, dGamma); // [B]^T . [dGammaDx]
    dphi.setColumn(1, phi);
    bt.transpose(dBdx);
    phi.mul(bt, gamma); // [dBdx]^T . [gamma]
    phi.add(dphi.getColumn(1)); // [B]^T . [dGammaDx] + [dBdx]^T . [gamma]
    dphi.setColumn(1, phi); // dphidx

    // dphidy
    p.mul(dAdy, gamma); // [dAdy] . [gamma]
    p.negate();
    p.add(dp.getColumn(1)); // [dpdy] - [dAdy] . [gamma]
    dGamma.mul(p, aux); // [dGammaDy]
    bt.transpose(b);
    phi.mul(bt, dGamma); // [B]^T . [dGammaDy]
    dphi.setColumn(2, phi);
    bt.transpose(dBdy);
    phi.mul(bt, gamma); // [dBdy]^T . [gamma]
    phi.add(dphi.getColumn(2)); // [B]^T . [dGammaDy] + [dBdy]^T . [gamma]
    dphi.setColumn(2, phi); // dphidy

    // TODO Should have stored the transposed matrix
    // A quick fix, although not efficient, follows
    IMatrix dphiT = new IMatrix(dphi.getNumCol(), dphi.getNumRow());
    dphiT.transpose(dphi);

    return dphiT;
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
