/**
 * 
 */
package br.ufmg.dees.insane.model.meshfreemodel.problemdriver;

import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.Test;

import br.ufmg.dees.insane.analysismodel.meshfree.PlaneStrainMeshFreeTotalLagrangianGreenLagrangeStrain;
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
	private PlaneStrainMeshFreeTotalLagrangianGreenLagrangeStrain analysisModel;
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

		this.analysisModel = new PlaneStrainMeshFreeTotalLagrangianGreenLagrangeStrain();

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
		
		assertEquals(15713.0152098982, k.getElement(0, 0), toll);
		assertEquals(13846.3434346953, k.getElement(0, 1), toll);
		assertEquals(29976.9817183576, k.getElement(0, 2), toll);
		assertEquals(27772.0946595862, k.getElement(0, 3), toll);
		assertEquals(38842.4512370068, k.getElement(0, 4), toll);
		assertEquals(34336.7943493329, k.getElement(0, 5), toll);

		assertEquals(13846.3434346953, k.getElement(1, 0), toll);
		assertEquals(12483.7801857979, k.getElement(1, 1), toll);
		assertEquals(26377.259644794, k.getElement(1, 2), toll);
		assertEquals(25005.8272251602, k.getElement(1, 3), toll);
		assertEquals(34224.9646500155, k.getElement(1, 4), toll);
		assertEquals(30955.1758797133, k.getElement(1, 5), toll);

		assertEquals(29976.9817183576, k.getElement(2, 0), toll);
		assertEquals(26377.259644794, k.getElement(2, 1), toll);
		assertEquals(57151.714936524, k.getElement(2, 2), toll);
		assertEquals(52953.2805320594, k.getElement(2, 3), toll);
		assertEquals(74099.8362403933, k.getElement(2, 4), toll);
		assertEquals(65415.3396688305, k.getElement(2, 5), toll);

		assertEquals(27772.0946595862, k.getElement(3, 0), toll);
		assertEquals(25005.8272251602, k.getElement(3, 1), toll);
		assertEquals(52953.2805320594, k.getElement(3, 2), toll);
		assertEquals(50098.5114737038, k.getElement(3, 3), toll);
		assertEquals(68650.0144600642, k.getElement(3, 4), toll);
		assertEquals(62006.0577174485, k.getElement(3, 5), toll);

		assertEquals(38842.4512370068, k.getElement(4, 0), toll);
		assertEquals(34224.9646500155, k.getElement(4, 1), toll);
		assertEquals(74099.8362403933, k.getElement(4, 2), toll);
		assertEquals(68650.0144600642, k.getElement(4, 3), toll);
		assertEquals(96017.9941225899, k.getElement(4, 4), toll);
		assertEquals(84872.9345076762, k.getElement(4, 5), toll);

		assertEquals(34336.7943493329, k.getElement(5, 0), toll);
		assertEquals(30955.1758797133, k.getElement(5, 1), toll);
		assertEquals(65415.3396688305, k.getElement(5, 2), toll);
		assertEquals(62006.0577174485, k.getElement(5, 3), toll);
		assertEquals(84872.9345076762, k.getElement(5, 4), toll);
		assertEquals(76757.4980060723, k.getElement(5, 5), toll);
		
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
