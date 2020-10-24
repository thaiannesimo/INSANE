/**
 * 
 */
package br.ufmg.dees.insane.model.meshfreemodel.problemdriver;

import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.Test;

import br.ufmg.dees.insane.analysismodel.meshfree.PlaneStressMeshfree;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.EdgeBasedSmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.SmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportDomain;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * @author Lapo Gori
 * @since october 2020
 *
 */
public class TestSmoothedPim2 {

	private SupportDomain generalSupportDomain;
	private MeshfreeNode node1;
	private MeshfreeNode node2;
	private MeshfreeNode node3;
	private PlaneStressMeshfree analysisModel;
	private TestSmoothingDomain smoothingDomain;
	private Degeneration degeneration;
	private IMatrix smoothedDerivatives;
	private SmoothedPim problemDriver;
	private final double toll = 1.0E-11;


	/**
	 * @throws java.lang.Exception
	 */
	@Before
	public void setUp() throws Exception {

		this.analysisModel = new PlaneStressMeshfree();
		
		degeneration = new PrescribedDegeneration();
		((PrescribedDegeneration) degeneration).setThickness(2.0);
		
		this.node1 = new MeshfreeNode(new IPoint3d(0.0, 0.0));
		this.node2 = new MeshfreeNode(new IPoint3d(1.0, 0.0));
		this.node3 = new MeshfreeNode(new IPoint3d(1.0, 1.0));

		this.generalSupportDomain = new SupportDomain();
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
		
		this.problemDriver = new SmoothedPim();

	}

	/**
	 * Test method for {@link br.ufmg.dees.insane.model.meshfreemodel.problemdriver.SmoothedPim#getF(br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.SmoothingDomain)}.
	 * @throws Exception 
	 */
	@Test
	public void testGetFSmoothingDomain() throws Exception {
		
		IVector internalForces = this.problemDriver.getF(this.smoothingDomain);
		
		assertEquals(6, internalForces.getSize());
		
		assertEquals(1033.72203409562, internalForces.getElement(0), toll);
		assertEquals(1108.66317319837, internalForces.getElement(1), toll);
		assertEquals(1880.31778883745, internalForces.getElement(2), toll);
		assertEquals(2334.53927424876, internalForces.getElement(3), toll);
		assertEquals(2547.99308885159, internalForces.getElement(4), toll);
		assertEquals(2758.20122279545, internalForces.getElement(5), toll);
		
	}

	private class TestSmoothingDomain extends EdgeBasedSmoothingDomain {

		@Override
		public IVector getPointDualInternalVariables() throws Exception {
			IVector dualInternaVariables = new IVector(3);
			dualInternaVariables.setElement(0, 10);
			dualInternaVariables.setElement(1, 15);
			dualInternaVariables.setElement(2, 20);
			return dualInternaVariables;
		}



	}

}
