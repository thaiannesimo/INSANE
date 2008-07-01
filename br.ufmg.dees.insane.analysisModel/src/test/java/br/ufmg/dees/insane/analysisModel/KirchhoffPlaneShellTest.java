package br.ufmg.dees.insane.analysisModel;

import junit.framework.TestCase;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

public class KirchhoffPlaneShellTest extends TestCase {
	private KirchhoffPlaneShell kps;
	private IMatrix cN;
	
	/** {@inheritDoc} */
    @Override
	protected void setUp() throws Exception {
        kps = new KirchhoffPlaneShell();
        cN = new IMatrix(4, 3);
	    cN.setZero();
	    cN.setElement(0, 0, 1.0);
	    cN.setElement(0, 1, 1.0);
	    cN.setElement(0, 2, 1.0);
	    cN.setElement(1, 0, 3.0);
	    cN.setElement(1, 1, 1.0);
	    cN.setElement(1, 2, 1.0);
	    cN.setElement(2, 0, 4.0);
	    cN.setElement(2, 1, 1.0);
	    cN.setElement(2, 2, 4.0);
	    cN.setElement(3, 0, 2.0);
	    cN.setElement(3, 1, 1.0);
	    cN.setElement(3, 2, 4.0);
    }
    
    /**
     * Class under test for IVector getLocalInternalForceVector(double[] properties, IVector u).
     */
    public void testGetTransformationMatrix() {
        IMatrix t = new IMatrix(20,24);
        t.setZero();
        t.setElement(0, 0, 1.0);
        t.setElement(1, 2, 1.0);
        t.setElement(2, 1, -1.0);
        t.setElement(3, 5, -1.0);
        t.setElement(4, 3, 1.0);
        
        t.setElement(5, 6, 1.0);
        t.setElement(6, 8, 1.0);
        t.setElement(7, 7, -1.0);
        t.setElement(8, 11, -1.0);
        t.setElement(9, 9, 1.0);
        
        t.setElement(10, 12, 1.0);
        t.setElement(11, 14, 1.0);
        t.setElement(12, 13, -1.0);
        t.setElement(13, 17, -1.0);
        t.setElement(14, 15, 1.0);
        
        t.setElement(15, 18, 1.0);
        t.setElement(16, 20, 1.0);
        t.setElement(17, 19, -1.0);
        t.setElement(18, 23, -1.0);
        t.setElement(19, 21, 1.0);
        
        assertEquals(t, kps.getTransformationMatrix(null, cN));
    }
}
