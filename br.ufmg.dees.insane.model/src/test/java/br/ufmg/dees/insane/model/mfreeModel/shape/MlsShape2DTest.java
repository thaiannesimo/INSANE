package br.ufmg.dees.insane.model.mfreeModel.shape;

import java.util.ArrayList;

import junit.framework.TestCase;
import br.ufmg.dees.insane.model.mfreeModel.node.MfreeNode;
import br.ufmg.dees.insane.model.mfreeModel.weight.CubicSpline;
import br.ufmg.dees.insane.model.mfreeModel.weight.QuarticSpline;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

public class MlsShape2DTest extends TestCase {
    
	private MlsShape2D shape;					// a shape
	private IVector p;							// basis function known value
    private IVector pt;							// basis function
	private IMatrix dp;							// basis function known values
    private IMatrix dpt;						// basis function
    private IVector xI;							// field node Cartesian coordinates
    private ArrayList<MfreeNode> nodes;			// a list of nodes
    
	protected void setUp() throws Exception {
		shape = new MlsShape2D();
		super.setUp();
	}

	public final void testGetNumberOfBasisFunctions() {
		shape.setDegree(1);
		assertEquals("*** Error: getNumberOfBasisFunctions(degree=1) ***", 3, shape.getNumberOfBasisFunctions());
		shape.setDegree(2);
		assertEquals("*** Error: getNumberOfBasisFunctions(degree=2) ***", 6, shape.getNumberOfBasisFunctions());
		shape.setDegree(3);
		assertEquals("*** Error: getNumberOfBasisFunctions(degree=3) ***", 10, shape.getNumberOfBasisFunctions());
	}

	public final void testGetNumberOfMonomials() {
		shape.setDegree(1);
		assertEquals("** Error: getNumberOfMonomials(degree=1) ***", 2, shape.getNumberOfMonomials());
		shape.setDegree(2);
		assertEquals("** Error: getNumberOfMonomials(degree=2) ***", 3, shape.getNumberOfMonomials());
		shape.setDegree(3);
		assertEquals("** Error: getNumberOfMonomials(degree=3) ***", 4, shape.getNumberOfMonomials());
	}

	public final void testGetShapeFunction() {
		int nNodes = 0; 					// number of field nodes
		double x;							// node x Cartesian coordinate
		double y;							// node y Cartesian coordinate
		double xLength = 2.0;				// length in x direction
		double yLength = 2.0;				// length in y direction
		int nDivX = 4;						// number of divisions in x direction
		int nDivY = 4;						// number of divisions in y direction
		double xStep = xLength / nDivX;		// increment in x direction
		double yStep = yLength / nDivY;		// increment in y direction
		
		nodes = new ArrayList<MfreeNode>();	// list of nodes
		MfreeNode node;						// a node
		IPoint3d coord;						// node Cartesian coordinates

		System.out.println("Test Shape Function Cubic Spline");
		
		// Create the field nodes 
		for (int i = 0; i <= nDivX; i++) {
			x = -1.0 + xStep * i;
			for (int j = 0; j <= nDivY; j++){
				y = -1.0 + yStep * j;
				node = new MfreeNode();
				node.setLabel(Integer.toString(nNodes));
				nNodes++;
				// set this node coordinates
				coord = new IPoint3d();
				coord.setX(x);
				coord.setY(y);
				node.setPoint(coord);
				node.supportDomain = new IVector(2);
				// set this node support domain
				if (Math.abs(x - 1.0) < Math.abs(x + 1.0)) {
					node.supportDomain.setElement(0, Math.abs(x + 1.0));
				} else {
					node.supportDomain.setElement(0, Math.abs(x - 1.0));
				}
				if (Math.abs(y - 1.0) < Math.abs(y + 1.0)) {
					node.supportDomain.setElement(1, Math.abs(y + 1.0));
				} else {
					node.supportDomain.setElement(1, Math.abs(y - 1.0));
				}
				node.nodeWeight = new CubicSpline();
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
		node.supportDomain = new IVector(2);
		if (Math.abs(x - 1.0) < Math.abs(x + 1.0)) {
			node.supportDomain.setElement(0, Math.abs(x + 1.0));
		} else {
			node.supportDomain.setElement(0, Math.abs(x - 1.0));
		}
		if (Math.abs(y - 1.0) < Math.abs(y + 1.0)) {
			node.supportDomain.setElement(1, Math.abs(y + 1.0));
		} else {
			node.supportDomain.setElement(1, Math.abs(y - 1.0));
		}
		node.nodeWeight = new CubicSpline();

		// compute weight 
		assertEquals("*** Error: weight at (0,0)", 4.0/9.0, node.getWeight(0, 0));

		// compute shape function at every field point
		shape.setDegree(1);
		IVector phi = new IVector(nNodes);
		IMatrix dphi = new IMatrix(nNodes,2);
		xI = new IVector(2);
		for (int i = 0; i < nNodes; i++) {
		  xI.setElement(0, nodes.get(i).getX());
		  xI.setElement(1, nodes.get(i).getY());
		  phi = shape.getShapeFunction(xI, nodes);
		  dphi = shape.getShapeFunctionFirstDerivative(xI, nodes);
		  System.out.println("node  x    y    phi  dphidx  dphidy  point ["+xI.getElement(0)+","+xI.getElement(1)+"]");
		  for (int j = 0; j < nNodes; j++) {
			  System.out.println(j+"   ["+nodes.get(j).getX()+","+nodes.get(j).getY()+"]   "+phi.getElement(j)+"  "+dphi.getElement(j,0)+"  "+dphi.getElement(j,1));
		  }
		  System.out.println("-----------------------");
		}
		
		// compute shape function for point (1,1)
		for (int i = 0; i < 18; i++) {
		  assertEquals("*** Error: getShapeFunction at xq(1,1) node "+i+" ***", 0.0, phi.getElement(i),0.001);
		}

		assertEquals("*** Error: getShapeFunction at xq(1,1) node 19 ***", -0.12755, phi.getElement(18),0.001);
		assertEquals("*** Error: getShapeFunction at xq(1,1) node 20 ***",  0.12755, phi.getElement(19),0.001);
		assertEquals("*** Error: getShapeFunction at xq(1,1) node 21 ***",  0.00000, phi.getElement(20),0.001);
		assertEquals("*** Error: getShapeFunction at xq(1,1) node 22 ***",  0.00000, phi.getElement(21),0.001);
		assertEquals("*** Error: getShapeFunction at xq(1,1) node 23 ***",  0.00000, phi.getElement(22),0.001);
		assertEquals("*** Error: getShapeFunction at xq(1,1) node 24 ***",  0.12755, phi.getElement(23),0.001);
		assertEquals("*** Error: getShapeFunction at xq(1,1) node 25 ***",  0.87245, phi.getElement(24),0.001);
		
	} // end test

	public final void testGetShapeFunctionQuarticSpline() {
		int nNodes = 0; 					// number of field nodes
		double x;							// node x Cartesian coordinate
		double y;							// node y Cartesian coordinate
		double xLength = 2.0;				// length in x direction
		double yLength = 2.0;				// length in y direction
		int nDivX = 4;						// number of divisions in x direction
		int nDivY = 4;						// number of divisions in y direction
		double xStep = xLength / nDivX;		// increment in x direction
		double yStep = yLength / nDivY;		// increment in y direction
		
		nodes = new ArrayList<MfreeNode>();	// list of nodes
		MfreeNode node;						// a node
		IPoint3d coord;						// node Cartesian coordinates

		System.out.println("Test Shape Function Quartic Spline");
		
		// Create the field nodes 
		for (int i = 0; i <= nDivX; i++) {
			x = -1.0 + xStep * i;
			for (int j = 0; j <= nDivY; j++){
				y = -1.0 + yStep * j;
				node = new MfreeNode();
				node.setLabel(Integer.toString(nNodes));
				nNodes++;
				// set this node coordinates
				coord = new IPoint3d();
				coord.setX(x);
				coord.setY(y);
				node.setPoint(coord);
				node.supportDomain = new IVector(2);
				// set this node support domain
				if (Math.abs(x - 1.0) < Math.abs(x + 1.0)) {
					node.supportDomain.setElement(0, Math.abs(x + 1.0));
				} else {
					node.supportDomain.setElement(0, Math.abs(x - 1.0));
				}
				if (Math.abs(y - 1.0) < Math.abs(y + 1.0)) {
					node.supportDomain.setElement(1, Math.abs(y + 1.0));
				} else {
					node.supportDomain.setElement(1, Math.abs(y - 1.0));
				}
				node.nodeWeight = new QuarticSpline();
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
		node.supportDomain = new IVector(2);
		if (Math.abs(x - 1.0) < Math.abs(x + 1.0)) {
			node.supportDomain.setElement(0, Math.abs(x + 1.0));
		} else {
			node.supportDomain.setElement(0, Math.abs(x - 1.0));
		}
		if (Math.abs(y - 1.0) < Math.abs(y + 1.0)) {
			node.supportDomain.setElement(1, Math.abs(y + 1.0));
		} else {
			node.supportDomain.setElement(1, Math.abs(y - 1.0));
		}
		node.nodeWeight = new QuarticSpline();

		// compute weight 
		assertEquals("*** Error: Quartic Spline weight at node (0,0) for x(0,0)", 1.0, node.getWeight(0, 0));

		// compute shape function at every field point
		shape.setDegree(1);
		IVector phi = new IVector(nNodes);
		IMatrix dphi = new IMatrix(nNodes,2);
		xI = new IVector(2);
		for (int i = 0; i < nNodes; i++) {
		  xI.setElement(0, nodes.get(i).getX());
		  xI.setElement(1, nodes.get(i).getY());
		  phi = shape.getShapeFunction(xI, nodes);
		  dphi = shape.getShapeFunctionFirstDerivative(xI, nodes);
		  System.out.println("node  x    y    phi  dphidx  dphidy  point ["+xI.getElement(0)+","+xI.getElement(1)+"]");
		  for (int j = 0; j < nNodes; j++) {
			  System.out.println(j+"   ["+nodes.get(j).getX()+","+nodes.get(j).getY()+"]   "+phi.getElement(j)+"  "+dphi.getElement(j,0)+"  "+dphi.getElement(j,1));
		  }
		  System.out.println("-----------------------");
		}
		
		// compute shape function for point (1,1)
		for (int i = 0; i < 18; i++) {
		  assertEquals("*** Error: getShapeFunction at xq(1,1) node "+i+" ***", 0.0, phi.getElement(i),0.001);
		}

		assertEquals("*** Error: getShapeFunction at xq(1,1) node 19 ***", -0.13845, phi.getElement(18),0.001);
		assertEquals("*** Error: getShapeFunction at xq(1,1) node 20 ***",  0.13845, phi.getElement(19),0.001);
		assertEquals("*** Error: getShapeFunction at xq(1,1) node 21 ***",  0.00000, phi.getElement(20),0.001);
		assertEquals("*** Error: getShapeFunction at xq(1,1) node 22 ***",  0.00000, phi.getElement(21),0.001);
		assertEquals("*** Error: getShapeFunction at xq(1,1) node 23 ***",  0.00000, phi.getElement(22),0.001);
		assertEquals("*** Error: getShapeFunction at xq(1,1) node 24 ***",  0.13845, phi.getElement(23),0.001);
		assertEquals("*** Error: getShapeFunction at xq(1,1) node 25 ***",  0.86155, phi.getElement(24),0.001);
		
	} // end test	
//	public final void testGetDerivedShapeFunction() {
//		fail("Not yet implemented"); // TODO
//	}

	public final void testComputeBasis() {
		xI = new IVector(2);
		double x = 2.0;
		double y = 5.0;
		xI.setElement(0, x);
		xI.setElement(1, y);
		
		shape.setDegree(1);
		p = new IVector(3);
		p.setElement(0, 1.0); p.setElement(1, x); p.setElement(2, y);
		pt = new IVector(3);
		pt = shape.computeBasis(xI);
		for (int i = 0; i < shape.getNumberOfBasisFunctions(); i++) {
		  assertEquals("*** Error: computeBasis / degree=1 ***", p.getElement(i), pt.getElement(i));
		}
		
		shape.setDegree(2);
		p.setSize(6);
		p.setElement(0, 1.0); p.setElement(1, x); p.setElement(2, x * x);
		p.setElement(3, y); p.setElement(4, x * y); p.setElement(5, y * y);
		pt.setSize(6);
		pt = shape.computeBasis(xI);
		for (int i = 0; i < shape.getNumberOfBasisFunctions(); i++) {
		  assertEquals("*** Error: computeBasis / degree=2 ***", p.getElement(i), pt.getElement(i));
		}

	}

	public final void testComputeBasisFirstDerivative() {
		xI = new IVector(2);
		double x = 2.0;
		double y = 5.0;
		xI.setElement(0, x);
		xI.setElement(1, y);
		
		shape.setDegree(1);
		dp = new IMatrix(3,2);
		dp.setElement(0,0, 0.0); dp.setElement(1,0, 1.0); dp.setElement(2,0, 0.0);
		dp.setElement(0,1, 0.0); dp.setElement(1,1, 0.0); dp.setElement(2,1, 1.0);
		dpt = new IMatrix(3,2);
		dpt = shape.computeBasisFirstDerivative(xI);
		for (int i = 0; i < shape.getNumberOfBasisFunctions(); i++) {
		  assertEquals("*** Error: computeBasisFirstDerivative("+i+")@x / degree=1 ***", dp.getElement(i,0), dpt.getElement(i,0));
		  assertEquals("*** Error: computeBasisFirstDerivative("+i+")@y / degree=1 ***", dp.getElement(i,1), dpt.getElement(i,1));
		}
		
		shape.setDegree(2);
		dp.setSize(6,2);
		dp.setElement(0,0, 0.0); dp.setElement(1,0, 1.0); dp.setElement(2,0, 2 * x);
		dp.setElement(3,0, 0.0); dp.setElement(4,0, y);   dp.setElement(5,0, 0.0);
		dp.setElement(0,1, 0.0); dp.setElement(1,1, 0.0); dp.setElement(2,1, 0.0);
		dp.setElement(3,1, 1.0); dp.setElement(4,1, x);   dp.setElement(5,1, 2 * y);
		dpt.setSize(6,2);
		dpt = shape.computeBasisFirstDerivative(xI);
		for (int i = 0; i < shape.getNumberOfBasisFunctions(); i++) {
			  assertEquals("*** Error: computeBasisFirstDerivative("+i+")@x / degree=2 ***", dp.getElement(i,0), dpt.getElement(i,0));
			  assertEquals("*** Error: computeBasisFirstDerivative("+i+")@y / degree=2 ***", dp.getElement(i,1), dpt.getElement(i,1));
		}

	}
	
}
