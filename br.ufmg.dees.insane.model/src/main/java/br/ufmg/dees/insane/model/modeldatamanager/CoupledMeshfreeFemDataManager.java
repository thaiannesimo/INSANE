package br.ufmg.dees.insane.model.modeldatamanager;

import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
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
    HalfEdgeDataStructure heds = delaunay.fillHalfEdge();
    this.checkTriangulation(edgeBoundaryList, heds);
    ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getDomainTopologies().put(String.valueOf(key), heds);
  }
  
  private void checkTriangulation(LinkedList<Edge> edgeBoundaryList, HalfEdgeDataStructure heds) {
    Iterator<Edge> edgeBoundaryIterator = edgeBoundaryList.iterator();
    
    while (edgeBoundaryIterator.hasNext()) {
      Edge edge = (Edge) edgeBoundaryIterator.next();
      boolean aux = false;
      if (heds.verifyEdge(edge)) {
          aux = true;
      }
      
      if (aux) {
        Vertex vStart = edge.getVStart();
        Vertex vEnd = edge.getVEnd();
        Vertex vNew;
        LinkedList<Edge> edgesStartList = heds.getEdges(vStart);
        LinkedList<Edge> edgesEndList = heds.getEdges(vEnd);
        
        Iterator<Edge> edgesStartIterator = edgesStartList.iterator();
        boolean aux2 = false;
        while (edgesStartIterator.hasNext() && !aux2) {
          Edge edgeStart = (Edge) edgesStartIterator.next();
          Iterator<Edge> edgesEndIterator = edgesEndList.iterator();
          while (edgesEndIterator.hasNext() && !aux2) {
            Edge edgeEnd = (Edge) edgesEndIterator.next();
            vNew = edgeStart.isAdjacentEdge(edgeEnd);
            if (vNew != null) {
              aux2 = true;
              this.includeFaceToHalfEdge(edge, edgeStart, edgeEnd, heds);
              this.removeFaceToLoopOfOuterEdge(edge, vNew);
            }
          }
        }
      }
    }
  }
  
  private void includeFaceToHalfEdge(Edge outer, Edge inner1, Edge inner2, HalfEdgeDataStructure hEds) {
    int contEdge = hEds.getEdgesList().size() + 1;
    int contFace = hEds.getFacesList().size() + 1;

    inner1.setValue("isInnerEdge", true);
    inner2.setValue("isInnerEdge", true);

    hEds.getEdgesList().add(contEdge - 1, outer);

    ArrayList<Edge> aux = new ArrayList<Edge>();

    aux.add(outer);
    aux.add(inner1);
    aux.add(inner2);

    LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
    heList = this.getHalfEdgesToFace(aux);

    String id = "" + contFace;
    Loop loopAux = new Loop(id);
    loopAux.setHalfEdgeList(heList);

    heList.get(0).setLoop(loopAux);
    heList.get(1).setLoop(loopAux);
    heList.get(2).setLoop(loopAux);

    Face faceAux = new Face(id, loopAux);
    loopAux.setFace(faceAux);

    hEds.addFace(faceAux);
    
  }
  
  private LinkedList<HalfEdge> getHalfEdgesToFace(ArrayList<Edge> edgeList) {

    // Step 1: put in order the edgeList.
    ArrayList<Edge> edgeSortedList = new ArrayList<Edge>();
    ArrayList<Vertex> vertexList = new ArrayList<Vertex>();

    Vertex vLast = edgeList.get(0).getVStart();
    vertexList.add(vLast);

    int maxLoop = edgeList.size();
    for (int i = 0; i < maxLoop; i++) {
      for (int j = 0; j < edgeList.size(); j++) {
        Edge ed = edgeList.get(j);

        if ((ed.getVStart().isTheSame(vLast)) || (ed.getVEnd().isTheSame(vLast))) {
          if (ed.getVStart().isTheSame(vLast)) {
            vLast = ed.getVEnd();
          } else {
            vLast = ed.getVStart();
          }
          if (!edgeSortedList.contains(ed)) {
            edgeSortedList.add(ed);
          }
          if (!vertexList.contains(vLast)) {
            vertexList.add(vLast);
          }
        }
      }

      if (edgeSortedList.size() == edgeList.size()) {
        maxLoop = i + 1;
      }
    }

    if (vertexList.size() < edgeList.size() + 1) {
      vertexList.add(vertexList.get(0));
    }

    // Step 2: make the half-edge list.
    HalfEdge heL;
    HalfEdge heR;
    LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
    LinkedList<HalfEdge> heListTemp = new LinkedList<HalfEdge>();
    Vertex vI;
    Vertex vF;
    Edge edge;

    Vertex v1 = vertexList.get(0);
    Vertex v2 = vertexList.get(1);
    Vertex v3 = vertexList.get(2);

    double deter = ComputationalGeometry.crossProductAtVectorPlane(v1, v2, v3);

    int size = vertexList.size() - 1;

    for (int i = 0; i < size; i++) {
      vI = vertexList.get(i);
      vF = vertexList.get(i + 1);

      for (int j = 0; j < edgeSortedList.size(); j++) {
        edge = edgeSortedList.get(j);
        heL = edge.getLeftHalfEdge();
        heR = edge.getRightHalfEdge();

        if (edge.getVStart().isTheSame(vI) && edge.getVEnd().isTheSame(vF) || edge.getVStart().isTheSame(vF) && edge.getVEnd().isTheSame(vI)) {
          if (Math.abs(deter) < 0.000000001) {
            deter = 0;
          }

          if (deter > 0) {
            if (heL.getVertex().isTheSame(vI)) {
              heListTemp.add(heL);
            } else {
              heListTemp.add(heR);
            }
          } else {
            if (heL.getVertex().isTheSame(vI)) {
              heListTemp.add(heR);
            } else {
              heListTemp.add(heL);
            }
          }
        }
      } // end for j
    } // end for i

    if (deter > 0) {
      heList = heListTemp;
    } else {
      Iterator<HalfEdge> itr = heListTemp.descendingIterator();
      while (itr.hasNext()) {
        heList.add(itr.next());
      }
    }
    return heList;
  }  
  
  private void removeFaceToLoopOfOuterEdge(Edge edge, Vertex vNew) {
    Vertex vStart = edge.getVStart();
    Vertex vEnd = edge.getVEnd();
    
    ArrayList<Vertex> vList = new ArrayList<>();
    vList.add(vNew);
    vList.add(vStart);
    vList.add(vEnd);
    
    ArrayList<Vertex> vListRight = null;
    ArrayList<Vertex> vListLeft = null;
    
    if (edge.getRightHalfEdge() != null) {
      if (edge.getRightHalfEdge().getLoop() != null) {
        if (edge.getRightHalfEdge().getLoop().getFace() != null) {
          vListRight = edge.getRightHalfEdge().getLoop().getFace().getVertices();
          if (this.compareVertexList(vList, vListRight)) {
            if (edge.getLeftHalfEdge() != null) {
              if (edge.getLeftHalfEdge().getLoop() != null) {
                if (edge.getLeftHalfEdge().getLoop().getFace() != null) {
                  edge.getLeftHalfEdge().getLoop().setFace(null);
                }
              }
            }
          }      
        }
      }
    }
    
    if (edge.getLeftHalfEdge() != null) {
      if (edge.getLeftHalfEdge().getLoop() != null) {
        if (edge.getLeftHalfEdge().getLoop().getFace() != null) {
          vListLeft = edge.getLeftHalfEdge().getLoop().getFace().getVertices();
          if (this.compareVertexList(vList, vListLeft)) {
            if (edge.getRightHalfEdge() != null) {
              if (edge.getRightHalfEdge().getLoop() != null) {
                if (edge.getRightHalfEdge().getLoop().getFace() != null) {
                  edge.getRightHalfEdge().getLoop().setFace(null);
                }
              }
            }
          }
        }
      }
    }
  }
  
  private boolean compareVertexList(ArrayList<Vertex> vl1, ArrayList<Vertex> vl2) {
    boolean aux = false;
    
    int num = 0;
    for (int i = 0; i < vl1.size(); i++) {
      for (int j = 0; j < vl2.size(); j++) {
        if (vl1.get(i).isTheSame(vl2.get(j))) {
          num++;
        }
      }
    }
    
    if (num == vl1.size()) {
      aux = true;
    }
    return aux;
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
