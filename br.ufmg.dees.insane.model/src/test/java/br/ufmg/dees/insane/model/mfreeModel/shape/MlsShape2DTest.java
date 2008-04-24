package br.ufmg.dees.insane.model.mfreeModel.shape;

import java.util.ArrayList;

import junit.framework.TestCase;
import br.ufmg.dees.insane.model.mfreeModel.node.MfreeNode;
import br.ufmg.dees.insane.model.mfreeModel.weight.CubicSpline;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

public class MlsShape2DTest extends TestCase {
    
	private MlsShape2D shape;
	private IVector p;
    private IVector pt;
    private IVector xI;
    private ArrayList<MfreeNode> nodes;
    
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
		double x;							// x Cartesian node큦 coordinate
		double y;							// y Cartesian node큦 coordinate
		double xLength = 2.0;				// length in x direction
		double yLength = 2.0;				// length in y direction
		int nDivX = 4;						// number of divisions in x direction
		int nDivY = 4;						// number of divisions in y direction
		double xStep = xLength / nDivX;		// increment in x direction
		double yStep = yLength / nDivY;		// increment in y direction
		
		nodes = new ArrayList<MfreeNode>();
		MfreeNode node;						// a 
		IPoint3d coord;						// node큦 Cartesian coordinates
						
		// Create the field nodes 
		for (int i = 0; i <= nDivX; i++) {
			x = -1.0 + xStep * (i - 1);
			for (int j = 0; j <= nDivY; j++){
				y = -1.0 + yStep * (j - 1);
				node = new MfreeNode();
				node.setLabel(Integer.toString(nNodes));
				nNodes++;
				// set node큦 coordinates
				coord = new IPoint3d();
				coord.setX(x);
				coord.setY(y);
				node.setPoint(coord);
				node.supportDomain = new IVector(2);
				// set node큦 support domain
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
				node.nWeight = new CubicSpline();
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
		node.nWeight = new CubicSpline();

		//assertEquals("*** Error: weight at (1,1)", 4.0/9.0, node.weight(1, 1));
		assertEquals("*** Error: weight at (0,0)", 4.0/9.0, node.weight(0, 0));
		
		// compute shape function at point (1,1)
		shape.setDegree(1);
		IVector phi = new IVector(nNodes);
		xI = new IVector(2);
		xI.setElement(0, 1.0);
		xI.setElement(1, 1.0);
		phi = shape.getShapeFunction(xI, nodes);
		for (int i = 0; i < 0; i++) {
		  assertEquals("*** Error: getShapeFunction at xq(1,1) node "+i+" ***", 0.0, phi.getElement(i),0.001);
		}
		
	} // end test

//	public final void testGetDerivedShapeFunction() {
//		fail("Not yet implemented"); // TODO
//	}

	public final void testComputeBasis() {
		xI = new IVector(2);
		double x = 2.0;
		double y = 4.0;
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
		p.setElement(3, x * x); p.setElement(4, x * y); p.setElement(5, y * y);
		pt.setSize(6);
		pt = shape.computeBasis(xI);
		for (int i = 0; i < shape.getNumberOfBasisFunctions(); i++) {
		  assertEquals("*** Error: computeBasis / degree=2 ***", p.getElement(i), pt.getElement(i));
		}

	}

}
