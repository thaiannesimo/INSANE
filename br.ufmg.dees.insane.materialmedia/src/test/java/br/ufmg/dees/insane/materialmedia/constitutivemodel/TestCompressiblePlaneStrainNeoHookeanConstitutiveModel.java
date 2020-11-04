/**
 * 
 */
package br.ufmg.dees.insane.materialmedia.constitutivemodel;

import static org.junit.Assert.*;

import java.util.HashMap;

import org.junit.Before;
import org.junit.Test;

import br.ufmg.dees.insane.analysismodel.meshfree.PlaneStrainMeshFreeTotalLagrangianGreenLagrangeStrain;
import br.ufmg.dees.insane.materialmedia.material.CompressibleIsotropicNeoHookeanMaterial;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * @author lapo
 *
 */
public class TestCompressiblePlaneStrainNeoHookeanConstitutiveModel {

	private CompressiblePlaneStrainNeoHookeanConstitutiveModel cm;
	private IVector internalVariables;
	private PlaneStrainMeshFreeTotalLagrangianGreenLagrangeStrain am;
	private CompressibleIsotropicNeoHookeanMaterial material;
	
	private final double tolerance = 1.0e-10;
	
	/**
	 * @throws java.lang.Exception
	 */
	@Before
	public void setUp() throws Exception {
		
		this.cm = new CompressiblePlaneStrainNeoHookeanConstitutiveModel();
		
		//The internal variables (E11 E22 2*E12)
		double[] ivar = {2.0e-4, 8.125E-05, 2.0e-5};
		this.internalVariables = new IVector(ivar);
		
		this.am = new PlaneStrainMeshFreeTotalLagrangianGreenLagrangeStrain();
		this.material = new CompressibleIsotropicNeoHookeanMaterial(1000.0, 5000.0);
		
	}

	/**
	 * Test method for {@link br.ufmg.dees.insane.materialmedia.constitutivemodel.CompressiblePlaneStrainNeoHookeanConstitutiveModel#mountCt(br.ufmg.dees.insane.analysismodel.AnalysisModel, br.ufmg.dees.insane.materialmedia.material.Material, java.util.HashMap)}.
	 */
	@Test
	public void testMountCtAnalysisModelMaterialHashMapOfObjectObject() {
//		fail("Not yet implemented");
	}

	/**
	 * Test method for {@link br.ufmg.dees.insane.materialmedia.constitutivemodel.CompressiblePlaneStrainNeoHookeanConstitutiveModel#mountDualInternalVariableVector(br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.analysismodel.AnalysisModel, br.ufmg.dees.insane.materialmedia.material.Material, java.util.HashMap, java.util.HashMap)}.
	 * @throws Exception 
	 */
	@Test
	public void testMountDualInternalVariableVectorIVectorAnalysisModelMaterialHashMapOfObjectObjectHashMapOfObjectObject() throws Exception {
		IVector spk = this.cm.mountDualInternalVariableVector(this.internalVariables, this.am, this.material, 
				new HashMap<Object, Object>(), new HashMap<Object, Object>());
		
		assertEquals(1.61842164245585, spk.getElement(0), this.tolerance);
		assertEquals(1.38138905505999, spk.getElement(1), this.tolerance);
		assertEquals(0.019960638938615, spk.getElement(2), this.tolerance);
	}

}
