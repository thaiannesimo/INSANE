/**
 * 
 */
package br.ufmg.dees.insane.model.meshfreemodel.problemdriver;

import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.Test;

import br.ufmg.dees.insane.analysismodel.meshfree.PlaneStressMeshFreeTotalLagrangianGreenLagrangeStrain;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.EdgeBasedSmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.SmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportDomain;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * @author lapo
 *
 */
public class TestGeometricallyNonlinearTotalLagrangianSmoothedPim {

	private TestSupportDomain generalSupportDomain;
	private MeshfreeNode node1;
	private MeshfreeNode node2;
	private MeshfreeNode node3;
	private PlaneStressMeshFreeTotalLagrangianGreenLagrangeStrain analysisModel;
	private TestSmoothingDomain smoothingDomain;
	private TestDegeneration degeneration;
	private IMatrix smoothedDerivatives;
	private GeometricallyNonlinearTotalLagrangianSmoothedPim problemDriver;
	private final double toll = 1.0E-10;

	/**
	 * @throws java.lang.Exception
	 */
	@Before
	public void setUp() throws Exception {

		this.analysisModel = new PlaneStressMeshFreeTotalLagrangianGreenLagrangeStrain();

		degeneration = new TestDegeneration();
		((PrescribedDegeneration) degeneration).setThickness(2.0);

		this.node1 = new MeshfreeNode(new IPoint3d(0.0, 0.0));
		this.node2 = new MeshfreeNode(new IPoint3d(1.0, 0.0));
		this.node3 = new MeshfreeNode(new IPoint3d(1.0, 1.0));

		this.generalSupportDomain = new TestSupportDomain();
		this.generalSupportDomain.getStateVariables();
		this.generalSupportDomain.addNode(this.node1);
		this.generalSupportDomain.addNode(this.node2);
		this.generalSupportDomain.addNode(this.node3);
		this.generalSupportDomain.setAnalysisModel(this.analysisModel);
		this.generalSupportDomain.setDegeneration(this.degeneration);
		this.generalSupportDomain.init();

		this.smoothingDomain = new TestSmoothingDomain();

		this.smoothingDomain.setDg(degeneration);
		this.smoothingDomain.getDg().addMeshFreeValue(Degeneration.SUPPORT_DOMAIN, this.generalSupportDomain);
		this.smoothingDomain.setAnalysisModel(this.analysisModel);

		this.smoothedDerivatives = new IMatrix(2, 3);
		this.smoothedDerivatives.setElement(0, 0, 2.66697318101318);
		this.smoothedDerivatives.setElement(0, 1, 7.39440746096539);
		this.smoothedDerivatives.setElement(0, 2, 6.77765124925406);
		this.smoothedDerivatives.setElement(1, 0, 3.83512357997153);
		this.smoothedDerivatives.setElement(1, 1, 5.70438521370453);
		this.smoothedDerivatives.setElement(1, 2, 9.35113981963094);

		this.smoothingDomain.getDg().addMeshFreeValue(Degeneration.MESHFREE_SHAPE_FUNCTIONS_SMOOTHED_DERIVATIVES, this.smoothedDerivatives);

		this.smoothingDomain.getValues().put(SmoothingDomain.SMOOTHING_AREA, 5.0);

		this.problemDriver = new GeometricallyNonlinearTotalLagrangianSmoothedPim();

	}

	/**
	 * Test method for {@link br.ufmg.dees.insane.model.meshfreemodel.problemdriver.GeometricallyNonlinearTotalLagrangianSmoothedPim#getIncrementalC(br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.SmoothingDomain)}.
	 * @throws Exception 
	 */
	@Test
	public void testGetIncrementalCSmoothingDomain() throws Exception {

		IMatrix k = this.problemDriver.getIncrementalC(this.smoothingDomain);

		assertEquals(6, k.getNumRow());
		assertEquals(6, k.getNumCol());
		
		System.out.println(k.toString());
		
		assertEquals(7416.20100872807, k.getElement(0, 0), toll);
		assertEquals(5631.64650695395, k.getElement(0, 1), toll);
		assertEquals(14523.8802371949, k.getElement(0, 2), toll);
		assertEquals(10984.7340194689, k.getElement(0, 3), toll);
		assertEquals(18362.8883257691, k.getElement(0, 4), toll);
		assertEquals(13940.6913975118, k.getElement(0, 5), toll);

		assertEquals(5631.64650695395, k.getElement(1, 0), toll);
		assertEquals(4499.13299031782, k.getElement(1, 1), toll);
		assertEquals(11026.183947037, k.getElement(1, 2), toll);
		assertEquals(8782.3672397389, k.getElement(1, 3), toll);
		assertEquals(13944.0146098541, k.getElement(1, 4), toll);
		assertEquals(11137.7771486602, k.getElement(1, 5), toll);

		assertEquals(14523.8802371949, k.getElement(2, 0), toll);
		assertEquals(11026.183947037, k.getElement(2, 1), toll);
		assertEquals(28443.9147436666, k.getElement(2, 2), toll);
		assertEquals(21516.021344789, k.getElement(2, 3), toll);
		assertEquals(35961.8902417772, k.getElement(2, 4), toll);
		assertEquals(27295.1632635579, k.getElement(2, 5), toll);

		assertEquals(10984.7340194689, k.getElement(3, 0), toll);
		assertEquals(8782.3672397389, k.getElement(3, 1), toll);
		assertEquals(21516.021344789, k.getElement(3, 2), toll);
		assertEquals(17137.5547346624, k.getElement(3, 3), toll);
		assertEquals(27199.0393246108, k.getElement(3, 4), toll);
		assertEquals(21740.6282385807, k.getElement(3, 5), toll);

		assertEquals(18362.8883257691, k.getElement(4, 0), toll);
		assertEquals(13944.0146098541, k.getElement(4, 1), toll);
		assertEquals(35961.8902417772, k.getElement(4, 2), toll);
		assertEquals(27199.0393246108, k.getElement(4, 3), toll);
		assertEquals(45467.4414261643, k.getElement(4, 4), toll);
		assertEquals(34517.3532538935, k.getElement(4, 5), toll);

		assertEquals(13940.6913975118, k.getElement(5, 0), toll);
		assertEquals(11137.7771486602, k.getElement(5, 1), toll);
		assertEquals(27295.1632635579, k.getElement(5, 2), toll);
		assertEquals(21740.6282385807, k.getElement(5, 3), toll);
		assertEquals(34517.3532538935, k.getElement(5, 4), toll);
		assertEquals(27571.9597545167, k.getElement(5, 5), toll);
		
//		assertEquals(, k.getElement(0, 0), toll);
//		assertEquals(, k.getElement(0, 1), toll);
//		assertEquals(, k.getElement(0, 2), toll);
//		assertEquals(, k.getElement(0, 3), toll);
//		assertEquals(, k.getElement(0, 4), toll);
//		assertEquals(, k.getElement(0, 5), toll);
//
//		assertEquals(, k.getElement(1, 0), toll);
//		assertEquals(, k.getElement(1, 1), toll);
//		assertEquals(, k.getElement(1, 2), toll);
//		assertEquals(, k.getElement(1, 3), toll);
//		assertEquals(, k.getElement(1, 4), toll);
//		assertEquals(, k.getElement(1, 5), toll);
//
//		assertEquals(, k.getElement(2, 0), toll);
//		assertEquals(, k.getElement(2, 1), toll);
//		assertEquals(, k.getElement(2, 2), toll);
//		assertEquals(, k.getElement(2, 3), toll);
//		assertEquals(, k.getElement(2, 4), toll);
//		assertEquals(, k.getElement(2, 5), toll);
//
//		assertEquals(, k.getElement(3, 0), toll);
//		assertEquals(, k.getElement(3, 1), toll);
//		assertEquals(, k.getElement(3, 2), toll);
//		assertEquals(, k.getElement(3, 3), toll);
//		assertEquals(, k.getElement(3, 4), toll);
//		assertEquals(, k.getElement(3, 5), toll);
//
//		assertEquals(, k.getElement(4, 0), toll);
//		assertEquals(, k.getElement(4, 1), toll);
//		assertEquals(, k.getElement(4, 2), toll);
//		assertEquals(, k.getElement(4, 3), toll);
//		assertEquals(, k.getElement(4, 4), toll);
//		assertEquals(, k.getElement(4, 5), toll);
//
//		assertEquals(, k.getElement(5, 0), toll);
//		assertEquals(, k.getElement(5, 1), toll);
//		assertEquals(, k.getElement(5, 2), toll);
//		assertEquals(, k.getElement(5, 3), toll);
//		assertEquals(, k.getElement(5, 4), toll);
//		assertEquals(, k.getElement(5, 5), toll);

	}

	private class TestSmoothingDomain extends EdgeBasedSmoothingDomain {

		@Override
		public IVector getPointDualInternalVariables() throws Exception {
			IVector dualInternaVariables = new IVector(3);
			dualInternaVariables.setElement(0, 0.2);
			dualInternaVariables.setElement(1, 0.3);
			dualInternaVariables.setElement(2, 0.4);
			return dualInternaVariables;
		}
	}

	private class TestDegeneration extends PrescribedDegeneration {

		@Override
		public IMatrix mountCt() throws Exception {
			IMatrix constitutiveMatrix = new IMatrix(3, 3);

			constitutiveMatrix.setElement(0, 0, 1.0);
			constitutiveMatrix.setElement(0, 1, 2.0);
			constitutiveMatrix.setElement(0, 2, 3.0);

			constitutiveMatrix.setElement(1, 0, 2.0);
			constitutiveMatrix.setElement(1, 1, 4.0);
			constitutiveMatrix.setElement(1, 2, 5.0);

			constitutiveMatrix.setElement(2, 0, 3.0);
			constitutiveMatrix.setElement(2, 1, 5.0);
			constitutiveMatrix.setElement(2, 2, 6.0);

			return constitutiveMatrix;
		}

	}
	
	private class TestSupportDomain extends SupportDomain {

		@Override
		public IVector getStateVariables() {
			double[] stateVariablesArray = {0.01, 0.02, 0.05, 0.06, 0.08, 0.04};
			IVector stateVariables = new IVector(stateVariablesArray);
			return stateVariables;
		}
		
	}

}
