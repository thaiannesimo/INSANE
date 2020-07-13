package br.ufmg.dees.insane.model.modeldatamanager;

import static org.junit.Assert.assertEquals;

import br.ufmg.dees.insane.geometry.computationalgeometry.triangulation.ConstrainedDelaunay;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructFace;
import br.ufmg.dees.insane.geometry.meshboundary.Boundary;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.Iterator;
import java.util.LinkedList;

import org.junit.Before;
import org.junit.Test;

public class CoupledMeshfreeFemDataManagerTest {

  private Vertex v1, v2, v3, v4, v5, v6, v7, v8, v9, v10, v11, v12, v13, v14, v15, v16, v17, v18, v19, v20, v21;
  private Edge e1, e2, e3, e4, e5, e6, e7;
  private HalfEdgeDataStructure originalHeds;
  private HalfEdgeDataStructure femHeds;
  
  
  /**
   * Set up the data.
   * @throws java.lang.Exception exception
   */
  @Before
  public void setup() {
    // List of vertex    
    v1 = new Vertex("1", new IPoint3d(0.0, 0.0));
    v2 = new Vertex("2", new IPoint3d(2.968, 0.0087));
    v3 = new Vertex("3", new IPoint3d(5.7627,  -0.1409));
    v4 = new Vertex("4", new IPoint3d(7.7776, -0.1914));
    v5 = new Vertex("5", new IPoint3d(-0.0249, 1.9834));
    v6 = new Vertex("6", new IPoint3d(2.9599, 2.0171));
    v7 = new Vertex("7", new IPoint3d(4.9294, 1.5804));
    v8 = new Vertex("8", new IPoint3d(7.1459, 1.4862));
    v9 = new Vertex("9", new IPoint3d(9.0202, 1.6217));
    v10 = new Vertex("10", new IPoint3d(-0.0508, 4.4374));
    v11 = new Vertex("11", new IPoint3d(1.7553, 3.7247));
    v12 = new Vertex("12", new IPoint3d(4.1958, 4.5194));
    v13 = new Vertex("13", new IPoint3d(6.0678, 3.3356));
    v14 = new Vertex("14", new IPoint3d(8.2697, 3.2919));
    v15 = new Vertex("15", new IPoint3d(9.7409, 3.5316));
    v16 = new Vertex("16", new IPoint3d(0.7759, 6.859));
    v17 = new Vertex("17", new IPoint3d(2.4499, 5.5845));
    v18 = new Vertex("18", new IPoint3d(6.4619, 4.9541));
    v19 = new Vertex("19", new IPoint3d(8.3097, 6.0226));
    v20 = new Vertex("20", new IPoint3d(3.2244, 7.4015));
    v21 = new Vertex("21", new IPoint3d(5.9776, 7.3111));
    
    // Vertex of boundary
    LinkedList<Vertex> vList = new LinkedList<Vertex>();
    vList.add(v1);
    vList.add(v2);
    vList.add(v3);
    vList.add(v4);
    vList.add(v9);
    vList.add(v15);
    vList.add(v19);
    vList.add(v21);
    vList.add(v20);
    vList.add(v16);
    vList.add(v10);
    vList.add(v5);
    
    this.originalHeds = new HalfEdgeDataStructure();
    this.femHeds = new HalfEdgeDataStructure();
    
    // Construct the half-edge data structure for entire domain without internal vertex
    ConstructFace cf = new ConstructFace(originalHeds);
    cf.addFaceByVertices(vList);
    
    Boundary boundary = new Boundary(originalHeds);
    boundary.divideBoundary(2.5);
    
    // Add internal vertex on the list of vertex
    vList.add(v6);
    vList.add(v7);
    vList.add(v8);
    vList.add(v11);
    vList.add(v12);
    vList.add(v13);
    vList.add(v14);
    vList.add(v17);
    vList.add(v18);
    
    double tol = 2.5 * 0.000000001;

    ConstrainedDelaunay delaunay = new ConstrainedDelaunay(vList);
    delaunay.setTolerance(tol);
    delaunay.compute();

    // Construct the half-edge data structure with all vertex
    delaunay.applyBoundaryRestrictions(boundary);
    femHeds = delaunay.fillHalfEdge();
    
    //CoupledSmoothedPimMeshfreeFemModel coupledModel = new CoupledSmoothedPimMeshfreeFemModel();
  }
  
  @Test
  public void testFindEdgeBoundaryMeshfreeRegion() {
    // Edges boundary meshefree region
    e1 = new Edge(v6, v7);
    e2 = new Edge(v12, v11);
    e3 = new Edge(v11, v6);
    e4 = new Edge(v7, v8);
    e5 = new Edge(v18, v12);
    e6 = new Edge(v14, v18);
    e7 = new Edge(v8, v14);
    
    // Edges list
    LinkedList<Edge> eList = new LinkedList<Edge>();
    eList.add(e1);
    eList.add(e2);
    eList.add(e3);
    eList.add(e4);
    eList.add(e5);
    eList.add(e6);
    eList.add(e7);
    
    CoupledMeshfreeFemDataManager cmfdm = new CoupledMeshfreeFemDataManager();
    cmfdm.findEdgeBoundaryMeshfreeRegion(this.femHeds.getFace("T16"));
    cmfdm.findEdgeBoundaryMeshfreeRegion(this.femHeds.getFace("T7"));
    cmfdm.findEdgeBoundaryMeshfreeRegion(this.femHeds.getFace("T11"));
    cmfdm.findEdgeBoundaryMeshfreeRegion(this.femHeds.getFace("T19"));
    cmfdm.findEdgeBoundaryMeshfreeRegion(this.femHeds.getFace("T28"));
    cmfdm.findEdgeBoundaryMeshfreeRegion(this.femHeds.getFace("T22"));
    cmfdm.findEdgeBoundaryMeshfreeRegion(this.femHeds.getFace("T21"));
    
    int numberOfTheCorrectEdgesOnBondary = 0;

    for (Edge edge : cmfdm.getEdgeBoundaryList()) {
      boolean isTheSame = false;
      Iterator<Edge> edgeList = eList.iterator();
      while (edgeList.hasNext() && !isTheSame) {
        Edge edgeTest = (Edge) edgeList.next();
        isTheSame = edgeTest.isSimilarTo(edge);
        if (isTheSame) {
          numberOfTheCorrectEdgesOnBondary ++;
        }
      }
    }
    assertEquals(numberOfTheCorrectEdgesOnBondary, cmfdm.getEdgeBoundaryList().size(), 0);
  }

}
