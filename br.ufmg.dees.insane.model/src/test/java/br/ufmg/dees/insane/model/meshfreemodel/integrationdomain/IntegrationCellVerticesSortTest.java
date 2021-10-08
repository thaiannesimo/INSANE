/**
 * 
 */
package br.ufmg.dees.insane.model.meshfreemodel.integrationdomain;

import static org.junit.Assert.assertEquals;

import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;

import org.junit.Before;
import org.junit.Test;

/**
 * @author lapo
 *
 */
public class IntegrationCellVerticesSortTest {

  private IntegrationCellVertex v1;
  private IntegrationCellVertex v2;
  private IntegrationCellVertex v3;
  private IntegrationCellVertex v4;
  private IntegrationCellVertex v5;
  private IntegrationCellVertex v6;
  private IntegrationCellVertex v7;
  private IntegrationCellVertex v8;
  private IntegrationCellVertex v9;

  private IntegrationCellVertex v1s;
  private IntegrationCellVertex v2s;
  private IntegrationCellVertex v3s;
  private IntegrationCellVertex v4s;
  private IntegrationCellVertex v5s;
  private IntegrationCellVertex v6s;
  private IntegrationCellVertex v7s;
  private IntegrationCellVertex v8s;
  
  private IntegrationCellVertex v1s2;
  private IntegrationCellVertex v2s2;
  private IntegrationCellVertex v3s2;
  private IntegrationCellVertex v4s2;
  private IntegrationCellVertex v5s2;
  private IntegrationCellVertex v6s2;
  private IntegrationCellVertex v7s2;
  private IntegrationCellVertex v8s2;
  private IntegrationCellVertex v9s2;
  private IntegrationCellVertex v10s2;
  private IntegrationCellVertex v11s2;
  private IntegrationCellVertex v12s2;
  
  private ArrayList<IntegrationCellVertex> vertices;
  private ArrayList<IntegrationCellVertex> sortedVertices;
  
  private ArrayList<IntegrationCellVertex> vertices2;
  private ArrayList<IntegrationCellVertex> sortedVertices2;
  
  private ArrayList<IntegrationCellVertex> vertices3;
  private ArrayList<IntegrationCellVertex> sortedVertices3;
  
	/**
	 * @throws java.lang.Exception
	 */
	@Before
	public void setUp() throws Exception {
		
    this.v1 = new IntegrationCellVertex("v1", new IPoint3d(0.0, -2.0));
    this.v2 = new IntegrationCellVertex("v2", new IPoint3d(0.5, -1.0));
    this.v3 = new IntegrationCellVertex("v3", new IPoint3d(1.0, -0.05));
    this.v4 = new IntegrationCellVertex("v4", new IPoint3d(2.0, 0.05));
    this.v5 = new IntegrationCellVertex("v5", new IPoint3d(2.5, 1.0));
    this.v6 = new IntegrationCellVertex("v6", new IPoint3d(0.05, 2.0));
    this.v7 = new IntegrationCellVertex("v7", new IPoint3d(-0.05, 1.0));
    this.v8 = new IntegrationCellVertex("v8", new IPoint3d(-2.0, 0.05));
    this.v9 = new IntegrationCellVertex("v9", new IPoint3d(-1.0, -0.05));
    
    this.v5s = new IntegrationCellVertex("v5s", new IPoint3d(1.33, 0.33));
    this.v3s = new IntegrationCellVertex("v3s", new IPoint3d(1.56, 0.11));
    this.v7s = new IntegrationCellVertex("v7s", new IPoint3d(1.11, 0.56));
    this.v4s = new IntegrationCellVertex("v4s", new IPoint3d(1.33, 0.17));
    this.v6s = new IntegrationCellVertex("v6s", new IPoint3d(1.17, 0.33));
    this.v2s = new IntegrationCellVertex("v2s", new IPoint3d(1.50, 0.00));
    this.v8s = new IntegrationCellVertex("v8s", new IPoint3d(1.00, 0.50));
    this.v1s = new IntegrationCellVertex("v1s", new IPoint3d(1.00, 0.00));
    
    this.v5s2 = new IntegrationCellVertex("v5s2", new IPoint3d(282.8483721110085,84.90943933156521));
    this.v3s2 = new IntegrationCellVertex("v3s2", new IPoint3d(272.24003511055565,104.16666666562521));
    this.v7s2 = new IntegrationCellVertex("v7s2", new IPoint3d(297.8551506680505,74.61085833215752));
    this.v4s2 = new IntegrationCellVertex("v4s2", new IPoint3d(283.36005266583265,93.7499999984375));
    this.v6s2 = new IntegrationCellVertex("v6s2", new IPoint3d(290.93254500068053,80.48915899891034));
    this.v2s2 = new IntegrationCellVertex("v2s2", new IPoint3d(275.0200395,109.375));
    this.v8s2 = new IntegrationCellVertex("v8s2", new IPoint3d(305.87022050139626,78.30212849932619));
    this.v1s2 = new IntegrationCellVertex("v1s2", new IPoint3d(300.040079,93.75));
    this.v12s2 = new IntegrationCellVertex("v12s2", new IPoint3d(330.8183705,97.334953));
    this.v10s2 = new IntegrationCellVertex("v10s2", new IPoint3d(316.8971718316476,87.54962050062004));
    this.v11s2 = new IntegrationCellVertex("v11s2", new IPoint3d(331.79700188776485,92.0063823337466));
    this.v9s2 = new IntegrationCellVertex("v9s2", new IPoint3d(315.16490188869574,79.31783266663075));
    
		//Adding the vertices unorderly
    this.vertices = new ArrayList<IntegrationCellVertex>();
    this.vertices.add(v4);
    this.vertices.add(v1);
    this.vertices.add(v9);
    this.vertices.add(v2);
    this.vertices.add(v5);
    this.vertices.add(v7);
    this.vertices.add(v3);
    this.vertices.add(v8);
    this.vertices.add(v6);

    this.vertices2 = new ArrayList<IntegrationCellVertex>();
    this.vertices2.add(v5s);
    this.vertices2.add(v3s);
    this.vertices2.add(v7s);
    this.vertices2.add(v4s);
    this.vertices2.add(v6s);
    this.vertices2.add(v2s);
    this.vertices2.add(v8s);
    this.vertices2.add(v1s);
    
    this.vertices3 = new ArrayList<IntegrationCellVertex>();
    this.vertices3.add(v5s2);
    this.vertices3.add(v3s2);
    this.vertices3.add(v7s2);
    this.vertices3.add(v4s2);
    this.vertices3.add(v6s2);
    this.vertices3.add(v2s2);
    this.vertices3.add(v8s2);
    this.vertices3.add(v1s2);
    this.vertices3.add(v12s2);
    this.vertices3.add(v10s2);
    this.vertices3.add(v11s2);
    this.vertices3.add(v9s2);
    
		//Calling the sort algorithm
    this.sortedVertices = IntegrationCellVertex.sortVertices(vertices);
    System.out.println("Sorted vertices");
    for (IntegrationCellVertex vertex : sortedVertices) {
      System.out.println(vertex.getLabel());
    }
    
//    this.sortedVertices2 = IntegrationCellVertex.sortVertices(vertices2, v1s);
//    System.out.println("\n-------------------------------------------------\nSorted vertices #2");
//    for (IntegrationCellVertex vertex2 : sortedVertices2) {
//      System.out.println(vertex2.getLabel());
//    }
//    
//    this.sortedVertices3 = IntegrationCellVertex.sortVertices(vertices3, v1s2);
//    System.out.println("\n-------------------------------------------------\nSorted vertices #3");
//    for (IntegrationCellVertex vertex3 : sortedVertices3) {
//      System.out.println(vertex3.getLabel());
//    }
    
	}

	/**
	 * Test method for {@link br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCellVertex#sortVertices(java.util.ArrayList)}.
	 */
	@Test
	public void testSortVertices() {
		assertEquals(sortedVertices.get(0).getLabel(), v8.getLabel());
		assertEquals(sortedVertices.get(1).getLabel(), v9.getLabel());
		assertEquals(sortedVertices.get(2).getLabel(), v1.getLabel());
		assertEquals(sortedVertices.get(3).getLabel(), v2.getLabel());
		assertEquals(sortedVertices.get(4).getLabel(), v3.getLabel());
		assertEquals(sortedVertices.get(5).getLabel(), v4.getLabel());
		assertEquals(sortedVertices.get(6).getLabel(), v5.getLabel());
		assertEquals(sortedVertices.get(7).getLabel(), v6.getLabel());
		assertEquals(sortedVertices.get(8).getLabel(), v7.getLabel());
	}

}
