package br.ufmg.dees.insane.materialmedia.constitutivemodel;

import static org.junit.Assert.assertEquals;

import br.ufmg.dees.insane.analysismodel.PlaneStressPhaseFieldStaggeredSolver;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldMaterial;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import org.junit.Before;
import org.junit.Test;

public class StgPfMieheConstModelTest {

  IVector e = new IVector(3);
  @Before
  public void setUp() throws Exception {
    e.setElement(0, 0.1);
    e.setElement(1, -0.5);
    e.setElement(2, 0.4);
    
  }

  @Test
  public void testGetPPos() {
    StgPfMieheConstModel cm = new StgPfMieheConstModel();
    PlaneStressPhaseFieldStaggeredSolver am = new PlaneStressPhaseFieldStaggeredSolver();
    PhaseFieldMaterial mat = new PhaseFieldMaterial(1.0, 0.5, 0.03, 1.0e-3);
    IMatrix matProp = mat.getPt();
    IMatrix def = am.getInternalVariablesTensor(e, matProp);
    Tensor pPos = ((StgPfMieheConstModel) cm).getPPos(def);
    
    //Verifying P positive
    assertEquals(pPos.getValue(1, 1, 1, 1), 0.8391, 0.0001);
    assertEquals(pPos.getValue(1, 2, 1, 1), 0.2541, 0.0001);
    assertEquals(pPos.getValue(2, 1, 1, 1), 0.2541, 0.0001);
    assertEquals(pPos.getValue(2, 2, 1, 1), 0.0769, 0.0001);
    
    assertEquals(pPos.getValue(1, 1, 2, 1), 0.2541, 0.0001);
    assertEquals(pPos.getValue(1, 2, 2, 1), 0.0769, 0.0001);
    assertEquals(pPos.getValue(2, 1, 2, 1), 0.0769, 0.0001);
    assertEquals(pPos.getValue(2, 2, 2, 1), 0.0233, 0.0001);
    
    assertEquals(pPos.getValue(1, 1, 1, 2), 0.2541, 0.0001);
    assertEquals(pPos.getValue(1, 2, 1, 2), 0.0769, 0.0001);
    assertEquals(pPos.getValue(2, 1, 1, 2), 0.0769, 0.0001);
    assertEquals(pPos.getValue(2, 2, 1, 2), 0.0233, 0.0001);
    
    assertEquals(pPos.getValue(1, 1, 2, 2), 0.0769, 0.0001);
    assertEquals(pPos.getValue(1, 2, 2, 2), 0.0233, 0.0001);
    assertEquals(pPos.getValue(2, 1, 2, 2), 0.0233, 0.0001);
    assertEquals(pPos.getValue(2, 2, 2, 2), 0.0071, 0.0001);
    
    assertEquals(pPos.getValue(3, 3, 3, 3), 1.0, 0.0001);

    
  }
  
  @Test
  public void testGetPNeg() {
    StgPfMieheConstModel cm = new StgPfMieheConstModel();
    PlaneStressPhaseFieldStaggeredSolver am = new PlaneStressPhaseFieldStaggeredSolver();
    PhaseFieldMaterial mat = new PhaseFieldMaterial(1.0, 0.5, 0.03, 1.0e-3);
    IMatrix matProp = mat.getPt();
    IMatrix def = am.getInternalVariablesTensor(e, matProp);
    Tensor pNeg = ((StgPfMieheConstModel) cm).getPNeg(def);
    
    //Verifying P negative
    assertEquals(pNeg.getValue(1, 1, 1, 1), 0.1609, 0.0001);
    assertEquals(pNeg.getValue(1, 2, 1, 1), -0.2541, 0.0001);
    assertEquals(pNeg.getValue(2, 1, 1, 1), -0.2541, 0.0001);
    assertEquals(pNeg.getValue(2, 2, 1, 1), -0.0769, 0.0001);
    
    assertEquals(pNeg.getValue(1, 1, 2, 1), -0.2541, 0.0001);
    assertEquals(pNeg.getValue(1, 2, 2, 1), 0.4231, 0.0001);
    assertEquals(pNeg.getValue(2, 1, 2, 1), 0.4231, 0.0001);
    assertEquals(pNeg.getValue(2, 2, 2, 1), -0.0233, 0.0001);
    
    assertEquals(pNeg.getValue(1, 3, 3, 1), 0.5, 0.0001);
    assertEquals(pNeg.getValue(3, 1, 3, 1), 0.5, 0.0001);
    
    assertEquals(pNeg.getValue(1, 1, 1, 2), -0.2541, 0.0001);
    assertEquals(pNeg.getValue(1, 2, 1, 2), 0.4231, 0.0001);
    assertEquals(pNeg.getValue(2, 1, 1, 2), 0.4231, 0.0001);
    assertEquals(pNeg.getValue(2, 2, 1, 2), -0.0233, 0.0001);
    
    assertEquals(pNeg.getValue(1, 1, 2, 2), -0.0769, 0.0001);
    assertEquals(pNeg.getValue(1, 2, 2, 2), -0.0233, 0.0001);
    assertEquals(pNeg.getValue(2, 1, 2, 2), -0.0233, 0.0001);
    assertEquals(pNeg.getValue(2, 2, 2, 2), 0.9929, 0.0001);
    
    assertEquals(pNeg.getValue(2, 3, 3, 2), 0.5, 0.0001);
    assertEquals(pNeg.getValue(3, 2, 3, 2), 0.5, 0.0001);
    
    assertEquals(pNeg.getValue(1, 3, 1, 3), 0.5, 0.0001);
    assertEquals(pNeg.getValue(3, 1, 1, 3), 0.5, 0.0001);
    
    assertEquals(pNeg.getValue(2, 3, 2, 3), 0.5, 0.0001);
    assertEquals(pNeg.getValue(3, 2, 2, 3), 0.5, 0.0001);
  }

}
