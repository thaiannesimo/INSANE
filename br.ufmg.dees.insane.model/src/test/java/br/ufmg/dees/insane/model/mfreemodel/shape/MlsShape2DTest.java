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

import br.ufmg.dees.insane.model.mfreemodel.basis.Polynomial;
import br.ufmg.dees.insane.model.mfreemodel.influencedomain.InfluenceDomain;
import br.ufmg.dees.insane.model.mfreemodel.influencedomain.Rectangle;
import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.weightfunction.CubicSpline;
import br.ufmg.dees.insane.util.weightfunction.Gauss;
import br.ufmg.dees.insane.util.weightfunction.QuarticSpline;
import br.ufmg.dees.insane.util.weightfunction.WeightFunction;

import junit.framework.TestCase;

import java.util.ArrayList;

/**
 * Unit test for class MlsShape2D.
 * 
 * @author Ramon Silva, Roque Pitangueira
 * @since April 2008, last modified September 2009
 **/

public class MlsShape2DTest extends TestCase {

  private MlsShape2D shape; // a shape
  private MlsShape2DShifted shapeShift; // a shape
  private IVector p; // basis function known value
  private IVector pt; // basis function
  private IMatrix dp; // basis function known values
  private IMatrix dpt; // basis function
  private IPoint3d xI; // field node Cartesian coordinates
  private ArrayList<MfreeNode> nodes; // a list of nodes

  /** {@inheritDoc} */
  @Override
  protected void setUp() throws Exception {
    super.setUp();
  }

  /**
   * Unit test for class GetNumberOfBasisFunctions.
   **/
  public final void testGetNumberOfBasisFunctions() {
    shape = new MlsShape2D(1);
    assertEquals("*** Error: getNumberOfBasisFunctions(degree=1) ***", 3,
        ((Polynomial) shape.getBf()).getNumberOfBasisFunctions());
    shape = new MlsShape2D(2);
    assertEquals("*** Error: getNumberOfBasisFunctions(degree=2) ***", 6,
        ((Polynomial) shape.getBf()).getNumberOfBasisFunctions());
    shape = new MlsShape2D(3);
    assertEquals("*** Error: getNumberOfBasisFunctions(degree=3) ***", 10,
        ((Polynomial) shape.getBf()).getNumberOfBasisFunctions());
    shape = new MlsShape2D(1, true);
    assertEquals("*** Error: getNumberOfBasisFunctions(degree=1) Lagrange ***", 4,
        ((Polynomial) shape.getBf()).getNumberOfBasisFunctions());
    shape = new MlsShape2D(2, true);
    assertEquals("*** Error: getNumberOfBasisFunctions(degree=2) Lagrange ***", 9,
        ((Polynomial) shape.getBf()).getNumberOfBasisFunctions());
  }

  /**
   * Unit test for class GetNumberOfMonomials.
   **/
  public final void testGetNumberOfMonomials() {
    shape = new MlsShape2D(1);
    assertEquals("** Error: getNumberOfMonomials(degree=1) ***", 2,
        ((Polynomial) shape.getBf()).getNumberOfMonomials());
    shape = new MlsShape2D(2);
    assertEquals("** Error: getNumberOfMonomials(degree=2) ***", 3,
        ((Polynomial) shape.getBf()).getNumberOfMonomials());
    shape = new MlsShape2D(3);
    assertEquals("** Error: getNumberOfMonomials(degree=3) ***", 4,
        ((Polynomial) shape.getBf()).getNumberOfMonomials());
    shape = new MlsShape2D(1, true);
    assertEquals("** Error: getNumberOfMonomials(degree=1) Lagrange ***", 2,
        ((Polynomial) shape.getBf()).getNumberOfMonomials());
  }

  /**
   * Unit test for class GetShapeFunction using Cubic Spline weight function.
   **/
  public final void testGetShapeFunction() {
    int nNodes = 0; // number of field nodes
    double x; // node x Cartesian coordinate
    double y; // node y Cartesian coordinate
    double xLength = 2.0; // length in x direction
    double yLength = 2.0; // length in y direction
    int nDivX = 4; // number of divisions in x direction
    int nDivY = 4; // number of divisions in y direction
    double xStep = xLength / nDivX; // increment in x direction
    double yStep = yLength / nDivY; // increment in y direction

    nodes = new ArrayList<MfreeNode>(); // list of nodes
    MfreeNode node; // a node
    IPoint3d coord; // node Cartesian coordinates
    InfluenceDomain id; // influence domain
    WeightFunction wf = new CubicSpline(); // weight function
    wf.setAlpha(1);
    double dx; // aux to length of inf. dom. x-axis
    double dy; // aux to length of inf. dom. y-axis

    System.out.println("Test Shape Function Cubic Spline");

    // Create the field nodes
    for (int i = 0; i <= nDivX; i++) {
      x = -1.0 + xStep * i;
      for (int j = 0; j <= nDivY; j++) {
        y = -1.0 + yStep * j;
        node = new MfreeNode();
        node.setLabel(Integer.toString(nNodes));
        nNodes++;

        // set this node coordinates
        coord = new IPoint3d();
        coord.setX(x);
        coord.setY(y);
        node.setPoint(coord);

        // set the support domain's geometry
        if (Math.abs(x - 1.0) < Math.abs(x + 1.0)) {
          dx = Math.abs(x + 1.0);
        } else {
          dx = Math.abs(x - 1.0);
        }
        if (Math.abs(y - 1.0) < Math.abs(y + 1.0)) {
          dy = Math.abs(y + 1.0);
        } else {
          dy = Math.abs(y - 1.0);
        }

        // set the this node's influence domain
        id = new Rectangle(dx, dy);
        id.setWeightFunction(wf);
        node.setInfluenceDomain(id);
        node.setWeightFunction(wf);

        // add this node to the list
        nodes.add(node);
      } // end j
    } // end i

    assertEquals("*** Error: number of field nodes ***", 25, nNodes);

    // test weight function
    node = new MfreeNode();
    coord = new IPoint3d();
    x = 0.0;
    y = 0.0;
    coord.setX(x);
    coord.setY(y);
    node.setPoint(coord);

    // set the support domain's geometry
    if (Math.abs(x - 1.0) < Math.abs(x + 1.0)) {
      dx = Math.abs(x + 1.0);
    } else {
      dx = Math.abs(x - 1.0);
    }
    if (Math.abs(y - 1.0) < Math.abs(y + 1.0)) {
      dy = Math.abs(y + 1.0);
    } else {
      dy = Math.abs(y - 1.0);
    }

    // set the this node's influence domain
    id = new Rectangle(dx, dy);
    id.setWeightFunction(wf);
    node.setInfluenceDomain(id);
    node.setWeightFunction(wf);

    // compute weight
    assertEquals("*** Error: weight at (0,0)", 4.0 / 9.0, node.getNodeWeight(coord));
    // assertEquals("*** Error: weight at (0,0)", 1.0,
    // node.getNodeWeight(coord));

    // compute shape function at every field point
    shape = new MlsShape2D(1);
    IVector phi = new IVector(nNodes);
    IMatrix dphi = new IMatrix(3, nNodes);
    xI = new IPoint3d();
    for (int i = 0; i < nNodes; i++) {
      xI.setX(nodes.get(i).getX());
      xI.setY(nodes.get(i).getY());
      dphi = shape.getShapeFunction(xI, nodes);
      dphi.getRow(0, phi);
      // dphi = shape.getShapeFunctionFirstDerivative(xI, nodes);
      // System.out.println("node x y phi dphidx dphidy point [" + xI.getX() +
      // "," + xI.getY() + "]");
      // for (int j = 0; j < nNodes; j++) {
      // System.out.println(j + " [" + nodes.get(j).getX() + "," +
      // nodes.get(j).getY() + "] " + dphi.getElement(0, j) + " " +
      // dphi.getElement(1, j) + " " + dphi.getElement(2, j));
      // }
      // System.out.println("-----------------------");
    }

    // compute shape function for point (1,1)
    for (int i = 0; i < 18; i++) {
      assertEquals("*** Error: getShapeFunction at xq(1,1) node " + i + " ***", 0.0, phi.getElement(i), 0.001);
    }

    assertEquals("*** Error: getShapeFunction at xq(1,1) node 19 ***", -0.12755, phi.getElement(18), 0.001);
    assertEquals("*** Error: getShapeFunction at xq(1,1) node 20 ***", 0.12755, phi.getElement(19), 0.001);
    assertEquals("*** Error: getShapeFunction at xq(1,1) node 21 ***", 0.00000, phi.getElement(20), 0.001);
    assertEquals("*** Error: getShapeFunction at xq(1,1) node 22 ***", 0.00000, phi.getElement(21), 0.001);
    assertEquals("*** Error: getShapeFunction at xq(1,1) node 23 ***", 0.00000, phi.getElement(22), 0.001);
    assertEquals("*** Error: getShapeFunction at xq(1,1) node 24 ***", 0.12755, phi.getElement(23), 0.001);
    assertEquals("*** Error: getShapeFunction at xq(1,1) node 25 ***", 0.87245, phi.getElement(24), 0.001);

  } // end test

  /**
   * Unit test for class GetShapeFunction using Quartic Spline weight function.
   **/
  public final void testGetShapeFunctionQuarticSpline() {
    int nNodes = 0; // number of field nodes
    double x; // node x Cartesian coordinate
    double y; // node y Cartesian coordinate
    double xLength = 2.0; // length in x direction
    double yLength = 2.0; // length in y direction
    int nDivX = 4; // number of divisions in x direction
    int nDivY = 4; // number of divisions in y direction
    double xStep = xLength / nDivX; // increment in x direction
    double yStep = yLength / nDivY; // increment in y direction

    nodes = new ArrayList<MfreeNode>(); // list of nodes
    MfreeNode node; // a node
    IPoint3d coord; // node Cartesian coordinates
    InfluenceDomain id; // influence domain
    WeightFunction wf = new QuarticSpline(); // weight function
    wf.setAlpha(1);
    double dx; // aux to length of inf. dom. x-axis
    double dy; // aux to length of inf. dom. y-axis

    System.out.println("Test Shape Function Quartic Spline");

    // Create the field nodes
    for (int i = 0; i <= nDivX; i++) {
      x = -1.0 + xStep * i;
      for (int j = 0; j <= nDivY; j++) {
        y = -1.0 + yStep * j;
        node = new MfreeNode();
        node.setLabel(Integer.toString(nNodes));
        nNodes++;

        // set this node coordinates
        coord = new IPoint3d();
        coord.setX(x);
        coord.setY(y);
        node.setPoint(coord);

        // set the support domain's geometry
        if (Math.abs(x - 1.0) < Math.abs(x + 1.0)) {
          dx = Math.abs(x + 1.0);
        } else {
          dx = Math.abs(x - 1.0);
        }
        if (Math.abs(y - 1.0) < Math.abs(y + 1.0)) {
          dy = Math.abs(y + 1.0);
        } else {
          dy = Math.abs(y - 1.0);
        }

        // set the this node's influence domain
        id = new Rectangle(dx, dy);
        id.setWeightFunction(wf);
        node.setInfluenceDomain(id);
        node.setWeightFunction(wf);

        // add this node to the list
        nodes.add(node);
      } // end j
    } // end i

    assertEquals("*** Error: number of field nodes ***", 25, nNodes);

    // test weight function
    node = new MfreeNode();
    coord = new IPoint3d();
    x = 0.0;
    y = 0.0;
    coord.setX(x);
    coord.setY(y);
    node.setPoint(coord);

    // set the support domain's geometry
    if (Math.abs(x - 1.0) < Math.abs(x + 1.0)) {
      dx = Math.abs(x + 1.0);
    } else {
      dx = Math.abs(x - 1.0);
    }
    if (Math.abs(y - 1.0) < Math.abs(y + 1.0)) {
      dy = Math.abs(y + 1.0);
    } else {
      dy = Math.abs(y - 1.0);
    }

    // set the this node's influence domain
    id = new Rectangle(dx, dy);
    id.setWeightFunction(wf);
    node.setInfluenceDomain(id);
    node.setWeightFunction(wf);

    // compute weight
    assertEquals("*** Error: Quartic Spline weight at node (0,0) for x(0,0)", 1.0, node.getNodeWeight(coord));

    // compute shape function at every field point
    shape = new MlsShape2D(1);
    IVector phi = new IVector(nNodes);
    IMatrix dphi = new IMatrix(3, nNodes);
    xI = new IPoint3d();
    for (int i = 0; i < nNodes; i++) {
      xI.setX(nodes.get(i).getX());
      xI.setY(nodes.get(i).getY());
      dphi = shape.getShapeFunction(xI, nodes);
      dphi.getRow(0, phi);
      // dphi = shape.getShapeFunctionFirstDerivative(xI, nodes);
      // System.out.println("node x y phi dphidx dphidy point [" + xI.getX() +
      // "," + xI.getY() + "]");
      // for (int j = 0; j < nNodes; j++) {
      // System.out.println(j + " [" + nodes.get(j).getX() + "," +
      // nodes.get(j).getY() + "] " + dphi.getElement(0, j) + " " +
      // dphi.getElement(1, j) + " " + dphi.getElement(2, j));
      // }
      // System.out.println("-----------------------");
    }

    // compute shape function for point (1,1)
    for (int i = 0; i < 18; i++) {
      assertEquals("*** Error: getShapeFunction at xq(1,1) node " + i + " ***", 0.0, phi.getElement(i), 0.001);
    }

    assertEquals("*** Error: getShapeFunction at xq(1,1) node 19 ***", -0.13845, phi.getElement(18), 0.001);
    assertEquals("*** Error: getShapeFunction at xq(1,1) node 20 ***", 0.13845, phi.getElement(19), 0.001);
    assertEquals("*** Error: getShapeFunction at xq(1,1) node 21 ***", 0.00000, phi.getElement(20), 0.001);
    assertEquals("*** Error: getShapeFunction at xq(1,1) node 22 ***", 0.00000, phi.getElement(21), 0.001);
    assertEquals("*** Error: getShapeFunction at xq(1,1) node 23 ***", 0.00000, phi.getElement(22), 0.001);
    assertEquals("*** Error: getShapeFunction at xq(1,1) node 24 ***", 0.13845, phi.getElement(23), 0.001);
    assertEquals("*** Error: getShapeFunction at xq(1,1) node 25 ***", 0.86155, phi.getElement(24), 0.001);

  } // end test

  /**
   * Unit test for class GetShapeFunction using Quartic Spline weight function.
   **/
  public final void testGetShapeFunctionGauss() {
    int nNodes = 0; // number of field nodes
    double x; // node x Cartesian coordinate
    double y; // node y Cartesian coordinate
    double xLength = 2.0; // length in x direction
    double yLength = 2.0; // length in y direction
    int nDivX = 4; // number of divisions in x direction
    int nDivY = 4; // number of divisions in y direction
    double xStep = xLength / nDivX; // increment in x direction
    double yStep = yLength / nDivY; // increment in y direction

    nodes = new ArrayList<MfreeNode>(); // list of nodes
    MfreeNode node; // a node
    IPoint3d coord; // node Cartesian coordinates
    InfluenceDomain id; // influence domain
    WeightFunction wf = new Gauss(); // weight function
    wf.setAlpha(1);
    double dx; // aux to length of inf. dom. x-axis
    double dy; // aux to length of inf. dom. y-axis

    System.out.println("Test Shape Function Gauss");

    // Create the field nodes
    for (int i = 0; i <= nDivX; i++) {
      x = -1.0 + xStep * i;
      for (int j = 0; j <= nDivY; j++) {
        y = -1.0 + yStep * j;
        node = new MfreeNode();
        node.setLabel(Integer.toString(nNodes));
        nNodes++;

        // set this node coordinates
        coord = new IPoint3d();
        coord.setX(x);
        coord.setY(y);
        node.setPoint(coord);

        // set the support domain's geometry
        if (Math.abs(x - 1.0) < Math.abs(x + 1.0)) {
          dx = Math.abs(x + 1.0);
        } else {
          dx = Math.abs(x - 1.0);
        }
        if (Math.abs(y - 1.0) < Math.abs(y + 1.0)) {
          dy = Math.abs(y + 1.0);
        } else {
          dy = Math.abs(y - 1.0);
        }

        // set the this node's influence domain
        id = new Rectangle(dx, dy);
        id.setWeightFunction(wf);
        node.setInfluenceDomain(id);
        node.setWeightFunction(wf);

        // add this node to the list
        nodes.add(node);
      } // end j
    } // end i

    assertEquals("*** Error: number of field nodes ***", 25, nNodes);

    // test weight function
    node = new MfreeNode();
    coord = new IPoint3d();
    x = 0.0;
    y = 0.0;
    coord.setX(x);
    coord.setY(y);
    node.setPoint(coord);

    // set the support domain's geometry
    if (Math.abs(x - 1.0) < Math.abs(x + 1.0)) {
      dx = Math.abs(x + 1.0);
    } else {
      dx = Math.abs(x - 1.0);
    }
    if (Math.abs(y - 1.0) < Math.abs(y + 1.0)) {
      dy = Math.abs(y + 1.0);
    } else {
      dy = Math.abs(y - 1.0);
    }

    // set the this node's influence domain
    id = new Rectangle(dx, dy);
    id.setWeightFunction(wf);
    node.setInfluenceDomain(id);
    node.setWeightFunction(wf);

    // compute weight
    assertEquals("*** Error: Gauss weight at node (0,0) for x(0,0)", 1.0, node.getNodeWeight(coord));

    // compute shape function at every field point
    shape = new MlsShape2D(1);
    IVector phi = new IVector(nNodes);
    IMatrix dphi = new IMatrix(3, nNodes);
    xI = new IPoint3d();
    for (int i = 0; i < nNodes; i++) {
      xI.setX(nodes.get(i).getX());
      xI.setY(nodes.get(i).getY());
      dphi = shape.getShapeFunction(xI, nodes);
      dphi.getRow(0, phi);
      // System.out.println("node x y phi dphidx dphidy point [" + xI.getX() +
      // "," + xI.getY() + "]");
      // for (int j = 0; j < nNodes; j++) {
      // System.out.println(j + " [" + nodes.get(j).getX() + "," +
      // nodes.get(j).getY() + "] " + dphi.getElement(0, j) + " " +
      // dphi.getElement(1, j) + " " + dphi.getElement(2, j));
      // }
      // System.out.println("-----------------------");
    }

    // compute shape function for point (1,1)
    // for (int i = 0; i < 18; i++) {
    // assertEquals("*** Error: getShapeFunction at xq(1,1) node " + i + " ***",
    // 0.0, phi.getElement(i), 0.001);
    // }
    //
    // assertEquals("*** Error: getShapeFunction at xq(1,1) node 19 ***",
    // -0.13845, phi.getElement(18), 0.001);
    // assertEquals("*** Error: getShapeFunction at xq(1,1) node 20 ***",
    // 0.13845, phi.getElement(19), 0.001);
    // assertEquals("*** Error: getShapeFunction at xq(1,1) node 21 ***",
    // 0.00000, phi.getElement(20), 0.001);
    // assertEquals("*** Error: getShapeFunction at xq(1,1) node 22 ***",
    // 0.00000, phi.getElement(21), 0.001);
    // assertEquals("*** Error: getShapeFunction at xq(1,1) node 23 ***",
    // 0.00000, phi.getElement(22), 0.001);
    // assertEquals("*** Error: getShapeFunction at xq(1,1) node 24 ***",
    // 0.13845, phi.getElement(23), 0.001);
    // assertEquals("*** Error: getShapeFunction at xq(1,1) node 25 ***",
    // 0.86155, phi.getElement(24), 0.001);

  } // end test

  /**
   * Unit test for class computeBasis.
   */
  public final void testComputeBasis() {
    xI = new IPoint3d();
    double x = 2.0;
    double y = 5.0;
    xI.setX(x);
    xI.setY(y);
    int m;

    shape = new MlsShape2D(1, false);
    m = ((Polynomial) shape.getBf()).getNumberOfBasisFunctions();
    p = new IVector(m);
    p.setElement(0, 1.0);
    p.setElement(1, x);
    p.setElement(2, y);
    pt = new IVector(m);
    pt = shape.getBf().computeBasis(xI);
    for (int i = 0; i < m; i++) {
      assertEquals("*** Error: computeBasis / degree=1 ***", p.getElement(i), pt.getElement(i));
    }

    shape = new MlsShape2D(2, false);
    m = ((Polynomial) shape.getBf()).getNumberOfBasisFunctions();
    p = new IVector(m); // p.setSize(m);
    p.setElement(0, 1.0);
    p.setElement(1, x);
    p.setElement(2, x * x);
    p.setElement(3, y);
    p.setElement(4, x * y);
    p.setElement(5, y * y);
    pt = new IVector(m); // pt.setSize(m);
    pt = shape.getBf().computeBasis(xI);
    for (int i = 0; i < m; i++) {
      assertEquals("*** Error: computeBasis / degree=2 ***", p.getElement(i), pt.getElement(i));
    }

    // Lagrange polynomial
    shape = new MlsShape2D(1, true);
    m = ((Polynomial) shape.getBf()).getNumberOfBasisFunctions();
    p = new IVector(m);
    p.setElement(0, 1.0);
    p.setElement(1, x);
    p.setElement(2, y);
    p.setElement(3, x * y);
    pt = new IVector(m);
    pt = shape.getBf().computeBasis(xI);
    for (int i = 0; i < m; i++) {
      assertEquals("*** Error: computeBasis / degree=1 Lagrange ***", p.getElement(i), pt.getElement(i));
    }

    shape = new MlsShape2D(2, true);
    m = ((Polynomial) shape.getBf()).getNumberOfBasisFunctions();
    p = new IVector(m); // p.setSize(m);
    // p = [1, x, x^2, y, xy, x^2 y, y^2, x y^2, x^2 y^2]
    p.setElement(0, 1.0);
    p.setElement(1, x);
    p.setElement(2, x * x);
    p.setElement(3, y);
    p.setElement(4, x * y);
    p.setElement(5, x * x * y);
    p.setElement(6, y * y);
    p.setElement(7, x * y * y);
    p.setElement(8, x * x * y * y);
    pt = new IVector(m); // pt.setSize(m);
    pt = shape.getBf().computeBasis(xI);
    for (int i = 0; i < m; i++) {
      assertEquals("*** Error: computeBasis / degree=2 Lagrange ***", p.getElement(i), pt.getElement(i));
    }

  }

  /**
   * Unit test for class computeBasisFirstDerivative.
   */
  public final void testComputeBasisFirstDerivative() {
    xI = new IPoint3d();
    double x = 2.0;
    double y = 5.0;
    xI.setX(x);
    xI.setY(y);
    int m;

    shape = new MlsShape2D(1);
    m = ((Polynomial) shape.getBf()).getNumberOfBasisFunctions();
    dp = new IMatrix(m, 2);
    // p = [1, x, y]
    dp.setElement(0, 0, 0.0);
    dp.setElement(1, 0, 1.0);
    dp.setElement(2, 0, 0.0);
    dp.setElement(0, 1, 0.0);
    dp.setElement(1, 1, 0.0);
    dp.setElement(2, 1, 1.0);
    dpt = new IMatrix(m, 2);
    dpt = shape.getBf().computeBasisFirstDerivative(xI);
    for (int i = 0; i < m; i++) {
      assertEquals("*** Error: computeBasisFirstDerivative(" + i + ")@x / degree=1 ***", dp.getElement(i, 0),
          dpt.getElement(i, 0));
      assertEquals("*** Error: computeBasisFirstDerivative(" + i + ")@y / degree=1 ***", dp.getElement(i, 1),
          dpt.getElement(i, 1));
    }

    shape = new MlsShape2D(2, false);
    m = ((Polynomial) shape.getBf()).getNumberOfBasisFunctions();
    dp = new IMatrix(m, 2);
    // p = [1, x, x^2, y, xy, y^2]
    dp.setElement(0, 0, 0.0);
    dp.setElement(1, 0, 1.0);
    dp.setElement(2, 0, 2 * x);
    dp.setElement(3, 0, 0.0);
    dp.setElement(4, 0, y);
    dp.setElement(5, 0, 0.0);
    dp.setElement(0, 1, 0.0);
    dp.setElement(1, 1, 0.0);
    dp.setElement(2, 1, 0.0);
    dp.setElement(3, 1, 1.0);
    dp.setElement(4, 1, x);
    dp.setElement(5, 1, 2 * y);
    dpt = new IMatrix(m, 2);
    dpt = shape.getBf().computeBasisFirstDerivative(xI);
    for (int i = 0; i < m; i++) {
      assertEquals("*** Error: computeBasisFirstDerivative(" + i + ")@x / degree=2 ***", dp.getElement(i, 0),
          dpt.getElement(i, 0));
      assertEquals("*** Error: computeBasisFirstDerivative(" + i + ")@y / degree=2 ***", dp.getElement(i, 1),
          dpt.getElement(i, 1));
    }

    // Lagrange polynomial
    shape = new MlsShape2D(1, true);
    m = ((Polynomial) shape.getBf()).getNumberOfBasisFunctions();
    // p = [1, x, y, xy]
    dp = new IMatrix(m, 2);
    dp.setElement(0, 0, 0.0);
    dp.setElement(1, 0, 1.0);
    dp.setElement(2, 0, 0.0);
    dp.setElement(3, 0, y);
    dp.setElement(0, 1, 0.0);
    dp.setElement(1, 1, 0.0);
    dp.setElement(2, 1, 1.0);
    dp.setElement(3, 1, x);
    dpt = new IMatrix(m, 2);
    dpt = shape.getBf().computeBasisFirstDerivative(xI);
    for (int i = 0; i < m; i++) {
      assertEquals("*** Error: computeBasisFirstDerivative(" + i + ")@x / degree=1 Lagrange ***", dp.getElement(i, 0),
          dpt.getElement(i, 0));
      assertEquals("*** Error: computeBasisFirstDerivative(" + i + ")@y / degree=1 Lagrange ***", dp.getElement(i, 1),
          dpt.getElement(i, 1));
    }

    shape = new MlsShape2D(2, true);
    m = ((Polynomial) shape.getBf()).getNumberOfBasisFunctions();
    dp = new IMatrix(m, 2);
    // p = [1, x, x^2, y, xy, x^2 y, y^2, x y^2, x^2 y^2]
    // dp/dx
    dp.setElement(0, 0, 0.0);
    dp.setElement(1, 0, 1.0);
    dp.setElement(2, 0, 2.0 * x);
    dp.setElement(3, 0, 0.0);
    dp.setElement(4, 0, y);
    dp.setElement(5, 0, 2.0 * x * y);
    dp.setElement(6, 0, 0.0);
    dp.setElement(7, 0, y * y);
    dp.setElement(8, 0, 2.0 * x * y * y);
    // dp/dy
    dp.setElement(0, 1, 0.0);
    dp.setElement(1, 1, 0.0);
    dp.setElement(2, 1, 0.0);
    dp.setElement(3, 1, 1.0);
    dp.setElement(4, 1, x);
    dp.setElement(5, 1, x * x);
    dp.setElement(6, 1, 2.0 * y);
    dp.setElement(7, 1, 2.0 * y * x);
    dp.setElement(8, 1, 2.0 * y * x * x);

    dpt = new IMatrix(m, 2);
    dpt = shape.getBf().computeBasisFirstDerivative(xI);
    for (int i = 0; i < m; i++) {
      assertEquals("*** Error: computeBasisFirstDerivative(" + i + ")@x / degree=1 Lagrange ***", dp.getElement(i, 0),
          dpt.getElement(i, 0));
      assertEquals("*** Error: computeBasisFirstDerivative(" + i + ")@y / degree=1 Lagrange ***", dp.getElement(i, 1),
          dpt.getElement(i, 1));
    }

    // Shift approach
    shapeShift = new MlsShape2DShifted(2, false);
    x = 0;
    y = 0;
    xI.setX(x);
    xI.setY(y);
    m = ((Polynomial) shapeShift.getBf()).getNumberOfBasisFunctions();
    dp = new IMatrix(m, 2);
    // p = [1, x, x^2, y, xy, y^2]
    dp.setElement(0, 0, 0.0);
    dp.setElement(1, 0, 1.0);
    dp.setElement(2, 0, 2 * x);
    dp.setElement(3, 0, 0.0);
    dp.setElement(4, 0, y);
    dp.setElement(5, 0, 0.0);
    dp.setElement(0, 1, 0.0);
    dp.setElement(1, 1, 0.0);
    dp.setElement(2, 1, 0.0);
    dp.setElement(3, 1, 1.0);
    dp.setElement(4, 1, x);
    dp.setElement(5, 1, 2 * y);
    dpt = new IMatrix(m, 2);
    dpt = shapeShift.getBf().computeBasisFirstDerivative(xI);
    for (int i = 0; i < m; i++) {
      assertEquals("*** Error: computeBasisFirstDerivative(" + i + ")@x / degree=2 ***", dp.getElement(i, 0),
          dpt.getElement(i, 0));
      assertEquals("*** Error: computeBasisFirstDerivative(" + i + ")@y / degree=2 ***", dp.getElement(i, 1),
          dpt.getElement(i, 1));
    }

  }

}
