package br.ufmg.dees.insane.model.modeldatamanager;

import br.ufmg.dees.insane.geometry.computationalgeometry.triangulation.ConstrainedDelaunay;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Loop;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructFace;
import br.ufmg.dees.insane.geometry.meshboundary.Boundary;
import br.ufmg.dees.insane.model.coupledmodel.CoupledSmoothedPimMeshfreeFemModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.map.IHashMap;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

/**
 * This class provides the processes for modifying and refining the coupled models   
 * @author Samir Silva Saliba
 * @since 
 *
 */
public class CoupledMeshfreeFemDataManager extends ModelDataManager {

  // attributes for CoupledMeshfreeFemModification
  protected HalfEdgeDataStructure boundaryHE;
  protected IHashMap<Integer, ArrayList<Face>> regions;
  protected IHashMap<String, Node> newNodesList;
  protected HashSet<Element> complementaryList = new HashSet<Element>();
  //protected double angle = 120.0;
  protected static IHashMap<String, LinkedList<Edge>> edgeBoundary = new IHashMap<>();
  // attributes for CoupledMeshfreeFemRefinement  
//  protected List<Node> newNodesList;
  protected List<Vertex> newVerticesList;
  protected List<Edge> edgesSplitedList;
  
  public static final String VERTEX_CENTROID = "VERTEX_CENTROID";
  public static final String VERTEX_MID_POINT = "VERTEX_MID_POINT";
  public static final String VERTEX_END_POINTS = "VERTEX_END_POINTS";
  public static final String VERTEX_REFINED = "VERTEX_REFINED";
  public static final String VERTEX_REFINED_LEVEL = "VERTEX_REFINED_LEVEL";
  
//  /**
//   * Constructor of this class
//   * @param model
//   */
//  public CoupledMeshfreeFemDataManager(Model model) {
//    this.setModel(model);
//  }
//  
//  public CoupledMeshfreeFemDataManager() {
//  }
  
  /**
   * This method creates the meshfree half-edge data structure.
   */
  protected void createMeshfreeHalfedgeDataStructure(Integer key, HashSet<Vertex> vertexList, LinkedList<Edge> edgeBoundaryList, int numFaces) {
    // Construct the half-edge data structure for the boundary
    this.boundaryHE = new HalfEdgeDataStructure();
    double largerBoundaryLength = largerBoundaryLength(edgeBoundaryList);
    ConstructFace cf = new ConstructFace(this.boundaryHE);
    cf.addFaceByEdges(edgeBoundaryList);
    Boundary boundary = new Boundary(this.boundaryHE);
    boundary.divideBoundary(largerBoundaryLength);
    double tol = largerBoundaryLength * 0.000000001;
    ConstrainedDelaunay delaunay = new ConstrainedDelaunay(new LinkedList<Vertex>(vertexList));
    delaunay.setTolerance(tol);
    delaunay.setInitialLabel(numFaces);
    delaunay.compute();
    
    // Construct the half-edge data structure with all vertex
    delaunay.applyBoundaryRestrictions(boundary);
    ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getDomainTopologies().put(String.valueOf(key), delaunay.fillHalfEdge());
  }
  
  /**
   * Find the edges located in the boundary of the meshfree region and fill the edge boundary list.  
   * @param face for checking
   */
  protected void findEdgeBoundaryMeshfreeRegion(Face face, LinkedList<Edge> edgeBoundaryList) {
    Iterator<Loop> loopList = face.getLoopList().iterator();
    while (loopList.hasNext()) {
      Loop loop = (Loop) loopList.next();
      Iterator<HalfEdge> heList = loop.getHalfEdgeList().iterator();
      while (heList.hasNext()) {
        HalfEdge halfEdge = (HalfEdge) heList.next();
        Edge edge = halfEdge.getEdge();
        edge.setOuterEdge(false);
        if (!this.isInternalEdge(edge, edgeBoundaryList)) {
          edge.setOuterEdge(true);
          edgeBoundaryList.add(edge);
        }
      }
    }
  }
  
  /**
   * Check if the edge is inside the domain and remove it from the edge boundary list.
   * @param e Edge for checking
   * @return boolean
   */
  private boolean isInternalEdge(Edge e, LinkedList<Edge> edgeBoundaryList) {
    boolean isInternalEdge = false;
    Iterator<Edge> edgeList = edgeBoundaryList.iterator();
    while (edgeList.hasNext() && !isInternalEdge) {
      Edge edge = (Edge) edgeList.next();
      isInternalEdge = edge.isSimilarTo(e);
      if (isInternalEdge) {
        edgeBoundaryList.remove(edge);
      }
    }
    return isInternalEdge;
  }
  
  /**
   * Calculates the larger boundary length.
   * @return double larger boundary length
   */
  protected double largerBoundaryLength(LinkedList<Edge> edgeBoundaryList) {
    double lbl = 0.0;
    for (Edge edge : edgeBoundaryList) {
      double edgeLength = edge.getLength();
      if (lbl < edgeLength) {
        lbl = edgeLength;
      }
    }
    return lbl;
  }

  /**
   * This method is responsible to create the integration domains.
   */
  public void createIntegrationDomains(Integer key) {
    ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getIntegrationDomainStrategy().setDomainDataStructure(((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getDomainTopologies().get(String.valueOf(key)));
    ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getIntegrationDomainStrategy().setModel(((CoupledSmoothedPimMeshfreeFemModel) this.getModel()));
    ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getIntegrationDomainStrategy().generateIntegrationDomains();
  }

  /**
   * Get the edge boundary map.
   * @return edge boundary map.
   */
  public IHashMap<String, LinkedList<Edge>> getEdgeBoundary() {
    return edgeBoundary;
  }

  @Override
  public void init() {
    // TODO Auto-generated method stub
    
  }

//  public void setEdgeBoundary(IHashMap<String, LinkedList<Edge>> edgeBoundary) {
//    this.edgeBoundary = edgeBoundary;
//  }
  
}
