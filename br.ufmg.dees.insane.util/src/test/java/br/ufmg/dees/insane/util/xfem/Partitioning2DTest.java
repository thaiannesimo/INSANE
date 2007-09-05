package br.ufmg.dees.insane.util.xfem;

import junit.framework.TestCase;


public class Partitioning2DTest extends TestCase { 
	
	protected Partitioning2D test;
	
	protected double[] p; protected double[] m;
	protected int nNodes; protected int nFaces; protected int nNodesFace;
	protected String[] nodIncid; protected double[][] nodCoords; protected String[][] facIncid;
	
	protected void setUp() throws Exception {
		
		p = new double[3];
		p[0] = 2.0;
		p[1] = 1.0;
		p[2] = 0.0;
		m = new double[3];
		m[0] = 1.0;
		m[1] = 0.0;
		m[2] = 0.0;
		
		nNodes = 6;
		nFaces = 3;
		nNodesFace = 3;
		
		nodIncid = new String[nNodes];
		nodIncid[0] = "Node 1";
		nodIncid[1] = "Node 4";
		nodIncid[2] = "Node 2";
		nodIncid[3] = "Node 5";
		nodIncid[4] = "Node 3";
		nodIncid[5] = "Node 6";
		
		nodCoords = new double[nNodes][3];
		nodCoords[0][0] = 0.0;		nodCoords[0][1] = 0.0;		nodCoords[0][2] = 0.0;
		nodCoords[1][0] = 2.0;		nodCoords[1][1] = 0.0;		nodCoords[1][2] = 0.0;
		nodCoords[2][0] = 4.0;		nodCoords[2][1] = 0.0;		nodCoords[2][2] = 0.0;
		nodCoords[3][0] = 3.0;		nodCoords[3][1] = 1.0;		nodCoords[3][2] = 0.0;
		nodCoords[4][0] = 2.0;		nodCoords[4][1] = 2.0;		nodCoords[4][2] = 0.0;
		nodCoords[5][0] = 1.0;		nodCoords[5][1] = 1.0;		nodCoords[5][2] = 0.0;
		
		facIncid = new String[nFaces][nNodesFace];
		facIncid[0][0] = "Node 1";		facIncid[0][1] = "Node 4";		facIncid[0][2] = "Node 2";
		facIncid[1][0] = "Node 2";		facIncid[1][1] = "Node 5";		facIncid[1][2] = "Node 3";
		facIncid[2][0] = "Node 3";		facIncid[2][1] = "Node 6";		facIncid[2][2] = "Node 1";
	
	}


	/*
	 * Test method for 'br.ufmg.dees.insane.util.xfem.Partitioning2D.Partitioning2D(XFEMElement, double[], double[])'
	 */
	public void testPartitioning2D() {
		//test = new Partitioning2D(nodIncid, nodCoords, facIncid, nNodes, nFaces, nNodesFace, p, m);
	}

	protected void tearDown() throws Exception {
		System.out.print(test);
	}

}
