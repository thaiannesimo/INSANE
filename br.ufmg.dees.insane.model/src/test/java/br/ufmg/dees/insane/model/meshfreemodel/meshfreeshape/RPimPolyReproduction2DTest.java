/**
 * 
 */
package br.ufmg.dees.insane.model.meshfreemodel.meshfreeshape;

import static org.junit.Assert.assertEquals;

import br.ufmg.dees.insane.model.meshfreemodel.basisfunctions.BasisFunctions;
import br.ufmg.dees.insane.model.meshfreemodel.basisfunctions.Polynomial2D;
import br.ufmg.dees.insane.model.meshfreemodel.basisfunctions.RadialBasisFunctions2D;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.model.meshfreemodel.shape.RPimPolyReproductionShape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.radialfunction.MultiquadricRf;
import br.ufmg.dees.insane.util.radialfunction.RadialFunction;

import java.util.ArrayList;

import org.junit.Before;
import org.junit.Test;

/**
 * A JUnit test case for the class RPimPolyReproductionShape.
 * @author Lapo Gori
 * @since september 2017
 *
 */
public class RPimPolyReproduction2DTest {

  /**
   * The nodes.
   */
  private MeshfreeNode n1;
  private MeshfreeNode n2;
  private MeshfreeNode n3;
  private MeshfreeNode n4;
  private MeshfreeNode n5;
  private MeshfreeNode n6;
  private ArrayList<MeshfreeNode> supportNodes;
  
  /**
   * The point at which the shape functions will be evaluated.
   */
  private IPoint3d point;
  
  /**
   * The shape function.
   */
  private RPimPolyReproductionShape shape;
  
  /**
   * The radial basis functions.
   */
  private BasisFunctions radialBasis;
  
  /**
   * The radial function.
   */
  private RadialFunction rf;
  
  /**
   * The polynomial basis.
   */
  private BasisFunctions polynomialBasis;
  
  
  
  /**
   * @throws java.lang.Exception
   */
  @Before
  public void setUp() throws Exception {
    
    //Setting the nodes
    this.n1 = new MeshfreeNode(new IPoint3d(0.0, 0.0));
    this.n2 = new MeshfreeNode(new IPoint3d(0.0, 5.0));
    this.n3 = new MeshfreeNode(new IPoint3d(1.0, 3.0));
    this.n4 = new MeshfreeNode(new IPoint3d(5.0, 1.0));
    this.n5 = new MeshfreeNode(new IPoint3d(8.0, 0.0));
    this.n6 = new MeshfreeNode(new IPoint3d(6.0, 4.0));
    
    //Setting the nodes list
    this.supportNodes = new ArrayList<>();
    this.supportNodes.add(this.n1);
    this.supportNodes.add(this.n2);
    this.supportNodes.add(this.n3);
    this.supportNodes.add(this.n4);
    this.supportNodes.add(this.n5);
    this.supportNodes.add(this.n6);
    
    //Setting the point at which the shape functions will be evaluated
    this.point = new IPoint3d(3.0, 2.0);
    
    //Creation of the radial function
    this.rf = new MultiquadricRf(1.0, 0.5);
    
    //Creation of the radial basis functions
    this.radialBasis = new RadialBasisFunctions2D(rf);
    
    //Creation of the polynomial basis
    this.polynomialBasis = new Polynomial2D();
    
    //Creation of the shape function
    this.shape = new RPimPolyReproductionShape();
    this.shape.setBasisFunction(radialBasis);
    this.shape.setPolynomialBasis(polynomialBasis);
    this.shape.setNumPolynomialTerms(3);
    
  }

  /**
   * Test method for {@link br.ufmg.dees.insane.model.meshfreemodel.shape.RPimPolyReproductionShape#getShapeFunction(br.ufmg.dees.insane.util.geometry.IPoint3d, java.util.ArrayList)}.
   */
  @Test
  public void testGetShapeFunction() {
    
    //The matrix of shape functions
    IMatrix functions = this.shape.getShapeFunction(this.point, this.supportNodes);

    System.out.println("----------------------------------------");
    System.out.println("Testing the method getShapeFunction of the class RPimPolyReproductionShape");

    System.out.println("Shape functions: \n" + functions.toString());

    System.out.println("----------------------------------------");

    assertEquals(0.0535, functions.getElement(0, 0), 0.0001);
    assertEquals(-0.1071, functions.getElement(0, 1), 0.0001);
    assertEquals(0.5282, functions.getElement(0, 2), 0.0001);
    assertEquals(0.5023, functions.getElement(0, 3), 0.0001);
    assertEquals(-0.0891, functions.getElement(0, 4), 0.0001);
    assertEquals(0.1122, functions.getElement(0, 5), 0.0001);
    
  }

  /**
   * Test method for {@link br.ufmg.dees.insane.model.meshfreemodel.shape.RPimPolyReproductionShape#getShapeFunctionAndDerivative(br.ufmg.dees.insane.util.geometry.IPoint3d, java.util.ArrayList)}.
   */
  @Test
  public void testGetShapeFunctionAndDerivative() {
    
    //The matrix of shape functions and derivatives
    IMatrix functions = this.shape.getShapeFunctionAndDerivative(this.point, this.supportNodes);

    System.out.println("----------------------------------------");
    System.out.println("Testing the method getShapeFunctionAndDerivative of the class RPimPolyReproductionShape");

    System.out.println("Shape functions: \n" + functions.toString());

    System.out.println("----------------------------------------");

    assertEquals(0.0535, functions.getElement(0, 0), 0.0001);
    assertEquals(-0.1071, functions.getElement(0, 1), 0.0001);
    assertEquals(0.5282, functions.getElement(0, 2), 0.0001);
    assertEquals(0.5023, functions.getElement(0, 3), 0.0001);
    assertEquals(-0.0891, functions.getElement(0, 4), 0.0001);
    assertEquals(0.1122, functions.getElement(0, 5), 0.0001);
    
    assertEquals(-0.0595, functions.getElement(1, 0), 0.0001);
    assertEquals(0.0557, functions.getElement(1, 1), 0.0001);
    assertEquals(-0.2592, functions.getElement(1, 2), 0.0001);
    assertEquals(0.2380, functions.getElement(1, 3), 0.0001);
    assertEquals(-0.0403, functions.getElement(1, 4), 0.0001);
    assertEquals(0.0653, functions.getElement(1, 5), 0.0001);
    
    assertEquals(-0.1372, functions.getElement(2, 0), 0.0001);
    assertEquals(0.0332, functions.getElement(2, 1), 0.0001);
    assertEquals(0.1546, functions.getElement(2, 2), 0.0001);
    assertEquals(-0.1741, functions.getElement(2, 3), 0.0001);
    assertEquals(-0.0126, functions.getElement(2, 4), 0.0001);
    assertEquals(0.1361, functions.getElement(2, 5), 0.0001);
    
  }

}
