/**
 * 
 */
package br.ufmg.dees.insane.analysismodel.meshfree;

import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.Test;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * @author lapo
 *
 */
public class TestPlaneStressMeshFreeTotalLagrangianGreenLagrangeStrain {

	private PlaneStressMeshFreeTotalLagrangianGreenLagrangeStrain am;
	private IMatrix shapes;
	private IMatrix smoothedShapes;
	private IMatrix coords;
	private IVector nodalDisplacements;
	private IVector dualInternalVariablesVector;
	private final double tolerance = 1E-6;
	
	/**
	 * @throws java.lang.Exception
	 */
	@Before
	public void setUp() throws Exception {
		this.shapes = null;
		
		this.smoothedShapes = new IMatrix(2, 3);
		smoothedShapes.setElement(0, 0, 1.85799427);
		smoothedShapes.setElement(0, 1, 4.33668461);
		smoothedShapes.setElement(0, 2, 2.54475187);
		smoothedShapes.setElement(1, 0, 4.26921281);
		smoothedShapes.setElement(1, 1, 5.83470808);
		smoothedShapes.setElement(1, 2, 1.63709727);
		
		this.coords = null;
		
		this.nodalDisplacements = new IVector(6);
		nodalDisplacements.setElement(0, 3.46490826);
		nodalDisplacements.setElement(1, 3.08783454);
		nodalDisplacements.setElement(2, 0.27293688);
		nodalDisplacements.setElement(3, 3.79097723);
		nodalDisplacements.setElement(4, 2.74135535);
		nodalDisplacements.setElement(5, 3.87746540);
		
		this.dualInternalVariablesVector = new IVector(3);
		this.dualInternalVariablesVector.setElement(0, 5);
		this.dualInternalVariablesVector.setElement(1, 6);
		this.dualInternalVariablesVector.setElement(2, 7);
		
		this.am = new PlaneStressMeshFreeTotalLagrangianGreenLagrangeStrain();
	}

	@Test
	public void testGetSmoothedInternalVariablesOperator() {
		
		IMatrix b = am.getSmoothedInternalVariablesOperator(this.shapes, this.smoothedShapes, 
				this.coords, this.nodalDisplacements);
		
		assertEquals(27.1220528283152, b.getElement(0, 0), this.tolerance);
		assertEquals(59.5387552814872, b.getElement(0, 1), this.tolerance);
		assertEquals(89.110438326584, b.getElement(1, 0), this.tolerance);
		assertEquals(177.811245688405, b.getElement(1, 1), this.tolerance);
		assertEquals(101.101339938465, b.getElement(2, 0), this.tolerance);
		assertEquals(214.190204948224, b.getElement(2, 1), this.tolerance);
		
		assertEquals(63.3047104340459, b.getElement(0, 2), this.tolerance);
		assertEquals(138.967492120035, b.getElement(0, 3), this.tolerance);
		assertEquals(121.786712972644, b.getElement(1, 2), this.tolerance);
		assertEquals(243.013585710326, b.getElement(1, 3), this.tolerance);
		assertEquals(175.690857159577, b.getElement(2, 2), this.tolerance);
		assertEquals(367.592536360043, b.getElement(2, 3), this.tolerance);
		
		assertEquals(37.1469900274608, b.getElement(0, 4), this.tolerance);
		assertEquals(81.545654478626, b.getElement(0, 5), this.tolerance);
		assertEquals(34.1708089567674, b.getElement(1, 4), this.tolerance);
		assertEquals(68.1845384321344, b.getElement(1, 5), this.tolerance);
		assertEquals(77.0136157664149, b.getElement(2, 4), this.tolerance);
		assertEquals(158.448231146275, b.getElement(2, 5), this.tolerance);
		
	}
	
	@Test
	public void testGetSmoothedInternalVariablesOperator2() {
		
		IMatrix phi = am.getSmoothedInternalVariablesOperator(this.shapes, this.smoothedShapes, this.coords);
		
		assertEquals(1.85799426947248000, phi.getElement(0, 0), this.tolerance);
		assertEquals(4.26921280511998000, phi.getElement(1, 0), this.tolerance);
		assertEquals(0, phi.getElement(2, 0), this.tolerance);
		assertEquals(0, phi.getElement(3, 0), this.tolerance);
		
		assertEquals(0, phi.getElement(0, 1), this.tolerance);
		assertEquals(0, phi.getElement(1, 1), this.tolerance);
		assertEquals(1.85799426947248000, phi.getElement(2, 1), this.tolerance);
		assertEquals(4.26921280511998000, phi.getElement(3, 1), this.tolerance);
		
		assertEquals(4.33668461460549000, phi.getElement(0, 2), this.tolerance);
		assertEquals(5.83470807999800000, phi.getElement(1, 2), this.tolerance);
		assertEquals(0, phi.getElement(2, 2), this.tolerance);
		assertEquals(0, phi.getElement(3, 2), this.tolerance);
		
		assertEquals(0, phi.getElement(0, 3), this.tolerance);
		assertEquals(0, phi.getElement(1, 3), this.tolerance);
		assertEquals(4.33668461460549000, phi.getElement(2, 3), this.tolerance);
		assertEquals(5.83470807999800000, phi.getElement(3, 3), this.tolerance);
		
		assertEquals(2.54475186801193000, phi.getElement(0, 4), this.tolerance);
		assertEquals(1.63709726827838000, phi.getElement(1, 4), this.tolerance);
		assertEquals(0, phi.getElement(2, 4), this.tolerance);
		assertEquals(0, phi.getElement(3, 4), this.tolerance);
		
		assertEquals(0, phi.getElement(0, 5), this.tolerance);
		assertEquals(0, phi.getElement(1, 5), this.tolerance);
		assertEquals(2.54475186801193000, phi.getElement(2, 5), this.tolerance);
		assertEquals(1.63709726827838000, phi.getElement(3, 5), this.tolerance);
		
	}
	
	@Test
	public void testGetNonLinearDualInternalVariablesMatrix() {
		IMatrix dualInternalVariablesMatrix = am.getNonLinearDualInternalVariablesMatrix(
				this.dualInternalVariablesVector);
		
		assertEquals(5, dualInternalVariablesMatrix.getElement(0, 0), this.tolerance);
		assertEquals(7, dualInternalVariablesMatrix.getElement(0, 1), this.tolerance);
		assertEquals(0, dualInternalVariablesMatrix.getElement(0, 2), this.tolerance);
		assertEquals(0, dualInternalVariablesMatrix.getElement(0, 3), this.tolerance);
		assertEquals(7, dualInternalVariablesMatrix.getElement(1, 0), this.tolerance);
		assertEquals(6, dualInternalVariablesMatrix.getElement(1, 1), this.tolerance);
		assertEquals(0, dualInternalVariablesMatrix.getElement(1, 2), this.tolerance);
		assertEquals(0, dualInternalVariablesMatrix.getElement(1, 3), this.tolerance);
		assertEquals(0, dualInternalVariablesMatrix.getElement(2, 0), this.tolerance);
		assertEquals(0, dualInternalVariablesMatrix.getElement(2, 1), this.tolerance);
		assertEquals(5, dualInternalVariablesMatrix.getElement(2, 2), this.tolerance);
		assertEquals(7, dualInternalVariablesMatrix.getElement(2, 3), this.tolerance);
		assertEquals(0, dualInternalVariablesMatrix.getElement(3, 0), this.tolerance);
		assertEquals(0, dualInternalVariablesMatrix.getElement(3, 1), this.tolerance);
		assertEquals(7, dualInternalVariablesMatrix.getElement(3, 2), this.tolerance);
		assertEquals(6, dualInternalVariablesMatrix.getElement(3, 3), this.tolerance);
	}

}
