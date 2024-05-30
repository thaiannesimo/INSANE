package br.ufmg.dees.insane.model.modeldatamanager;

import br.ufmg.dees.insane.analysismodel.PhaseFieldStaggeredAnalysisModel;
import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Loop;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.coupledmodel.CoupledSmoothedPimMeshfreeFemModel;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.influencedomain.InfluenceDomain;
import br.ufmg.dees.insane.model.meshfreemodel.influencedomain.Radial;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.model.meshfreemodel.shape.MeshfreeShape;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportNodesStrategy;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.map.IHashMap;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

/**
 * This class refines the 2D coupled FEM-meshfree models. 
 *  
 * @author Samir Silva Saliba
 * @since April 2021
 *
 */
public class CoupledMeshfreeFemRefinement extends CoupledMeshfreeFemDataManager {
  
  private List<Node> newNodesList;
//  private List<Vertex> newVerticesList;
//  private List<Edge> edgesSplitedList;
  
  /**
   * Constructor of this class.
   * @param model CoupledSmoothedPimMeshfreeFemModel
   */
  public CoupledMeshfreeFemRefinement(Model model) {
//    super(model);
    this.setModel(model);
    this.newNodesList = new ArrayList<>();
    this.edgesSplitedList = new ArrayList<>();
//    this.edgeBoundary = new IHashMap<>();
  }
  
  /**
   * Constructor of this class.
   */
  public CoupledMeshfreeFemRefinement() {
//    super();
    this.newNodesList = new ArrayList<>();
    this.edgesSplitedList = new ArrayList<>();
//    this.edgeBoundary = new IHashMap<>();
  }
  
  /**
   * This method refines the domain formed by the faces, create a new halfedge data structure
   * and create the integration domains based on the new halfedge. 
   * @param faceList list of faces to be refine
   * @param key map key referring to face list
   */
  public void refineModelByListOfFaces(List<Face> faceList, String key) {
    this.edgesSplitedList.clear();
    this.newVerticesList = new ArrayList<>();    
    
    // add new vertices on the faces from the list
    this.addVerticesMeshfreeRegion(faceList, key);
    
    // list of all faces of the domain topology number "key"
    List<Face> completeFaceList = ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getDomainTopologies().get(key).getFacesList();
    
    // split the edges of the boundary list
    LinkedList<Edge> edgeBoundaryList = this.getEdgeBoundary().get(key);
    if (!edgesSplitedList.isEmpty()) {
      this.editEdgeBoundaryList(edgeBoundaryList, edgesSplitedList);
    }

    // create a new halfedge data structure
    this.createNewHalfEdgeDataStructure(completeFaceList, Integer.valueOf(key), edgeBoundaryList);
        
    // create and add the new nodes in the model
    this.createAndAddNewNodesToModel(newVerticesList);
    
    // create the integrations domains
    this.createIntegrationDomains(Integer.valueOf(key));
    
  }
  

  /**
   * This method adds new nodes on the centroid of the faces or on the edges of the domain boundary.
   * @param faceList list of faces to be refine
   * @param key map key referring to face list
   */
  public void addVerticesMeshfreeRegion(List<Face> faceList, String key) {
    int auxId = this.getModel().getNodesList().size() + 1;
    IHashMap<String, LinkedList<Edge>> edgeBoundaryLists = this.getEdgeBoundary();
    LinkedList<Edge> edgeBoundaryList = edgeBoundaryLists.get(key);
    Set<Edge> edgeList = new HashSet<>();
    Set<Vertex> vertexList = new HashSet<Vertex>();
//    if (faceList.size() > 3) {
      for (Face face : faceList) {
        boolean isOuter = false;
        boolean isTransition = false;
          Iterator<Loop> loopList = face.getLoopList().iterator();
          while (loopList.hasNext() && !isOuter && !isTransition) {
            Loop loop = (Loop) loopList.next();
            Iterator<HalfEdge> halfEdgeList = loop.getHalfEdgeList().iterator();
            while (halfEdgeList.hasNext() && !isOuter && !isTransition) {
              HalfEdge halfEdge = (HalfEdge) halfEdgeList.next();
              Edge e = halfEdge.getEdge();
              if (e.isOuterEdge()) {
                isOuter = true;
                e.setOuterEdge(true);
                edgeList.add(e);
              } else if (e.isTransitionEdge()) {
                isTransition = true;
                e.setTransitionEdge(true);
              }
            }
          }
        if (!isOuter && !isTransition) {
          face.setIValue(VERTEX_CENTROID, this.createVertexToCentroidOfFace(face, String.valueOf(auxId)));
          auxId ++;
          for (Vertex v : face.getVertices()) {
            vertexList.add(v);
          }
          vertexList.add((Vertex) face.getIValue(VERTEX_CENTROID));
        }
      }
    
      // add new vertex on the edge
      if (edgeList.size() > 0) {
//        List<Face> newFaceList =  this.addVertexToMidPointOfEdge(vertexList, edgeList, edgeBoundaryList, key, auxId);
        List<Face> newFaceList =  this.addVertexToMidPointOfEdge(vertexList, edgeBoundaryList, key, auxId);
        
        // add new faces due to split boundary domain
        if (newFaceList.size() > 0) {
          this.updateFaceList(faceList, newFaceList);   
        }
      }
//    }
    
    for (Vertex vertex : vertexList) {
      vertex.getValues().put(VERTEX_REFINED, true);
      int levelv = (int) vertex.getValue(VERTEX_REFINED_LEVEL);
      vertex.getValues().put(VERTEX_REFINED_LEVEL, levelv +1);
    }
    
  }
 
  
  /**
   * Find the boundary of region, create halfedge data structure and set the face attributes.
   * @param faceList ArrayList of faces that represent a new meshfree region
   * @param key key of the meshfree halfedge data structure
   */
  public void createNewHalfEdgeDataStructure(List<Face> faceList, Integer key, LinkedList<Edge> edgeBoundaryList) {
    List<Face> replacedFaceList = new LinkedList<Face>();
    Iterator<Face> faceListIterator = faceList.iterator();
    HashSet<Vertex> vertexList = new HashSet<Vertex>();
    
    while (faceListIterator.hasNext()) {
      Face f = (Face) faceListIterator.next();
      
      // add to vertex list the vertex from the face
      for (Vertex vertex : f.getVertices()) {
        vertex.setValue(MeshfreeModel.NODE, ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getNode(vertex.getId()));
        vertexList.add(vertex);
      }
      
      // add to vertex list the vertex created from the integration point conversion
      if (f.getIValue(VERTEX_CENTROID) != null) {
        vertexList.add((Vertex) f.getIValue(VERTEX_CENTROID));
      } else if (f.getIValue(VERTEX_MID_POINT) != null) {
        vertexList.add((Vertex) f.getIValue(VERTEX_MID_POINT));
      }
      
      replacedFaceList.add(f);
    }
    
    // create the meshfree heds
    int numFaces = 0;
    if (key != 1) {
      for (int i = 1; i < key; i++) {
        numFaces += ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getDomainTopologies().get(String.valueOf(i)).getFacesList().size();
      } 
    }
    
    ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getDomainTopologies().remove(String.valueOf(key));
    
    this.createMeshfreeHalfedgeDataStructure(key, vertexList, edgeBoundaryList, numFaces);

    // set face attributes to new faces created
    this.setNewFaceAttributes(key, replacedFaceList);
  }
  
//  /**
//   * This method create a new vertex on the centroid of the face.
//   * @param face face used to create a new vertex
//   * @return a new vertex
//   */
//  private Vertex createVertexToCentroidOfFace(Face face) {
//    IPoint3d point = face.faceToPolygon().getCentroid();
//    Vertex vertex = new Vertex();
//    vertex.setCoords(point);
//    return vertex;
//  }

  /**
   * This method create a new vertex on the centroid of the face.
   * @param face face used to create a new vertex
   * @param id id to be used in a new vertex
   * @return a new vertex
   */
  private Vertex createVertexToCentroidOfFace(Face face, String id) {
    
    int levelFace = 1000;
    for (Vertex v : face.getVertices()) {
      int levelv = (int) v.getValue(VERTEX_REFINED_LEVEL);
      if (levelv < levelFace) {
        levelFace= levelv;
      }
    }
    IPoint3d point = face.faceToPolygon().getCentroid();
    Vertex vertex = new Vertex(id, point);
    vertex.getValues().put(VERTEX_REFINED_LEVEL, levelFace);
//    vertex.getValues().put("VERTEX_REFINED", true);
    this.newVerticesList.add(vertex);
    return vertex;
  }

  /**
   * This method adds a new vertex on the mid point of the edges localized on the domain boundary.
   * @param vertexList list of the vertices
   * @param edgeBoundaryList edge boundary list
   * @param key map key referring to vertex list
   * @param id initial id to be used in a new vertices
   * @return a list of face
   */
  public List<Face> addVertexToMidPointOfEdge(Set<Vertex> vertexList, LinkedList<Edge> edgeBoundaryList, String key, int id) {
    List<Edge> updatedRefineEdgeList = new ArrayList<>();
    
    HalfEdgeDataStructure heds = ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getDomainTopologies().get(String.valueOf(key));
    List<Edge> edgeList = heds.getEdgesList();
    
    for (Edge edgeBoundary : edgeBoundaryList) {
      if (edgeBoundary.isOuterEdge()) {
        boolean aux = true;
        Iterator<Edge> edgeListIterator = edgeList.iterator();
        while (edgeListIterator.hasNext() && aux) {
          Edge edge = (Edge) edgeListIterator.next();
          if (edgeBoundary.isSimilarTo(edge)) {
            updatedRefineEdgeList.add(edgeBoundary);
            aux = false;
          }
        }
      }
    }

    List<Face> fList = new ArrayList<>();
    for (Edge edge : updatedRefineEdgeList) {
      
      // verify if both nodes of edge has boundary conditions
      Vertex vStart = edge.getVStart();
      Vertex vEnd = edge.getVEnd();
      
      Node nStart = this.getModel().getNode(vStart.getId());
      Node nEnd = this.getModel().getNode(vEnd.getId());
      
      PointValues nSRest = nStart.getNodeValues(Node.RESTRAINTS);
      PointValues nERest = nEnd.getNodeValues(Node.RESTRAINTS);
      
      boolean nodeRestraint = false;
      if (nSRest != null && nERest != null) {
        boolean auxStart = false;
        List<Boolean> nSStatus = nSRest.getBooleanPointValue();
        List<Boolean> nEStatus = nERest.getBooleanPointValue();
        for (Boolean sStatus : nSStatus) {
          if (sStatus) {
            auxStart = true;
            vStart.getValues().put(VERTEX_REFINED, true);
            vStart.getValues().put(VERTEX_REFINED_LEVEL, ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getLevelOfRefinement());
          }
        }
        if (auxStart) {
          for (Boolean eStatus : nEStatus) {
            if (eStatus) {
              nodeRestraint = true;
              vEnd.getValues().put(VERTEX_REFINED, true);
              vEnd.getValues().put(VERTEX_REFINED_LEVEL, ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getLevelOfRefinement());
            }
          }
        }
      }
      
      // this face list must contain only one face, because the edge is a domain boundary
      if (!nodeRestraint) {
        List<Face> faceList = heds.getFaces(edge);
        if (faceList.size() == 1) {
          boolean aux = false;
          for (Face face : faceList) {
            Iterator<Vertex> vertexListIterator = face.getVertices().iterator();
            while (vertexListIterator.hasNext() && !aux) {
              Vertex vertex = (Vertex) vertexListIterator.next();
              
              if (((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getGlobalAnalysisModel() instanceof PhaseFieldStaggeredAnalysisModel) {
                if ((int) vertex.getValue(CoupledMeshfreeFemDataManager.VERTEX_REFINED_LEVEL) < ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getLevelOfRefinement()) {
                  aux = true;
                }
              } else {
                if ((Boolean) vertex.getValue(VERTEX_REFINED) == null) {
                  aux = true;
                }
              }
            }
            
            if (aux) {
              List<Vertex> vList = new ArrayList<>();
              vList.add(edge.getVStart());
              vList.add(edge.getVEnd());
              face.setIValue(VERTEX_MID_POINT, this.createVertexToMidPointOfEdge(edge, String.valueOf(id)));
              face.setIValue(VERTEX_END_POINTS, vList);
              fList.add(face);
              this.edgesSplitedList.add(edge);
              id ++;
              for (Vertex v : face.getVertices()) {
                vertexList.add(v);
              }
              vertexList.add((Vertex) face.getIValue(VERTEX_MID_POINT));
            }
          }
        }
      }
    }
    return fList;
  }
  
//  public List<Face> addVertexToMidPointOfEdge(Set<Vertex> vertexList, Set<Edge> edgeList, LinkedList<Edge> edgeBoundaryList, String key, int auxId) {
//    HalfEdgeDataStructure heds = ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getDomainTopologies().get(String.valueOf(key));
//    this.updateEdgeList(edgeList, edgeBoundaryList, heds);
//    List<Face> fList = new ArrayList<>();
//    for (Edge edge : edgeList) {
//      
//      // verify if both nodes of edge has boundary conditions
//      Node nStart = this.getModel().getNode(edge.getVStart().getId());
//      Node nEnd = this.getModel().getNode(edge.getVEnd().getId());
//      
//      PointValues nSRest = nStart.getNodeValues(Node.RESTRAINTS);
//      PointValues nERest = nEnd.getNodeValues(Node.RESTRAINTS);
//      
//      boolean nodeRestraint = false;
//      if (nSRest != null && nERest != null) {
//        boolean auxStart = false;
//        List<Boolean> nSStatus = nSRest.getBooleanPointValue();
//        List<Boolean> nEStatus = nERest.getBooleanPointValue();
//        for (Boolean sStatus : nSStatus) {
//          if (sStatus) {
//            auxStart = true;
//          }
//        }
//        if (auxStart) {
//          for (Boolean eStatus : nEStatus) {
//            if (eStatus) {
//              nodeRestraint = true;
//            }
//          }
//        }
//      }
//      
//      // this face list must contain only one face, because the edge is a domain boundary
//      if (!nodeRestraint) {
//        List<Face> faceList = heds.getFaces(edge);
//        if (faceList.size() == 1) {
//          for (Face face : faceList) {
//            List<Vertex> vList = new ArrayList<>();
//            vList.add(edge.getVStart());
//            vList.add(edge.getVEnd());
//            face.setIValue(CoupledMeshfreeFemDataManager.VERTEX_MID_POINT, this.addVertexToMidPointOfEdge(edge, String.valueOf(auxId)));
//            face.setIValue(CoupledMeshfreeFemDataManager.VERTEX_END_POINTS, vList);
//            fList.add(face);
//            this.edgesSplitedList.add(edge);
//            auxId ++;
//            for (Vertex v : face.getVertices()) {
//              vertexList.add(v);
//            }
//            vertexList.add((Vertex) face.getIValue(CoupledMeshfreeFemDataManager.VERTEX_MID_POINT));
//          }
//        }
//      }
//    }
//    return fList;
//  }
  
  
  
//  private void updateEdgeList(Set<Edge> edgeList, LinkedList<Edge> edgeBoundaryList, HalfEdgeDataStructure heds) {
//    List<Edge> outerDomainEdgeList = ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getOuterDomainEdgeBoundaryList();
//    
//    
//    
//    edgeList.addAll(outerDomainEdgeList);
    
//    Set<Edge> aux = new HashSet<>();
//    for (Edge edge : edgeList) {
//      Vertex vStart = edge.getVStart();
//      List<Edge> eList =  heds.getEdges(vStart);
//      Vertex vEnd = edge.getVEnd();
//      List<Edge> auxEList =  heds.getEdges(vEnd);
//      
//      eList.addAll(auxEList);
//
//      for (Edge e : eList) {
//        for (Edge eBoundary : edgeBoundaryList) {
//          if (e.isSimilarTo(eBoundary)) {
//            if (eBoundary.isOuterEdge()) {
//              aux.add(e);
//            }
//          }
//        }
//      }
//    }
//    edgeList.addAll(aux);
//  }
  
  
//  public Vertex addVertexToMidPointOfEdge(Edge edge) {
//    return edge.getMidPoint();
//  }
  
  
  /**
   * This method create a new vertex on the mid point of the edge.
   * @param edge edge used to create a new vertex
   * @param id id to be used in a new vertex
   * @return a new vertex
   */
  private Vertex createVertexToMidPointOfEdge(Edge edge, String id) {
    int levelEdge = 0;
    int levelVertexS = (int) edge.getVStart().getValue(VERTEX_REFINED_LEVEL);
    int levelVertexE = (int) edge.getVEnd().getValue(VERTEX_REFINED_LEVEL);
    if (levelVertexS <= levelVertexE) {
      levelEdge = levelVertexS;
    } else {
      levelEdge = levelVertexE;
    }
    
    Vertex vertex = edge.getMidPoint(); 
    vertex.setId(id);
    vertex.setValue(VERTEX_REFINED_LEVEL, levelEdge);
    this.newVerticesList.add(vertex);
    edge.setValue(VERTEX_MID_POINT, vertex);
    return vertex;
  }

  /**
   * This method updates the face list including the new faces contained in the second list. 
   * @param faceList list to be updated
   * @param newFaceList list with new faces
   */
  private void updateFaceList(List<Face> faceList, List<Face> newFaceList) {
    Set<Face> auxNew = new HashSet<>(newFaceList);
    auxNew.removeAll(faceList);
    faceList.addAll(auxNew);
  }
  
  
//  private boolean isOuterDomain(Edge edge) {
//    boolean aux = false;
//    LinkedList<Edge> outerDomainEdgeBoundaryList = ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getOuterDomainEdgeBoundaryList();
//    Iterator<Edge> outerDomainEdgeBoundaryListIterator = outerDomainEdgeBoundaryList.iterator();
//    while (outerDomainEdgeBoundaryListIterator.hasNext() && !aux) {
//      Edge outerEdge = (Edge) outerDomainEdgeBoundaryListIterator.next();
//      if (outerEdge.isSimilarTo(edge)) {
//        aux = true;
//        edge.setOuterEdge(true);
//      }
//    }
//    return aux;
//  }
  
  

//  /**
//   * Find the edges located in the boundary of the meshfree region and fill the edge boundary list.  
//   * @param face for checking
//   */
//  private void findEdgeBoundaryMeshfreeRegion(Face face, LinkedList<Edge> edgeBoundaryList) {
//    Iterator<Loop> loopList = face.getLoopList().iterator();
//    while (loopList.hasNext()) {
//      Loop loop = (Loop) loopList.next();
//      Iterator<HalfEdge> heList = loop.getHalfEdgeList().iterator();
//      while (heList.hasNext()) {
//        HalfEdge halfEdge = (HalfEdge) heList.next();
//        if (!this.isInternalEdge(halfEdge.getEdge(), edgeBoundaryList)) {
//          edgeBoundaryList.add(halfEdge.getEdge());
//        }
//      }
//    }
//  }  

//  /**
//   * Check if the edge is inside the domain and remove it from the edge boundary list.
//   * @param e Edge for checking
//   * @return boolean
//   */
//  private boolean isInternalEdge(Edge e, LinkedList<Edge> edgeBoundaryList) {
//    boolean isInternalEdge = false;
//    Iterator<Edge> edgeList = edgeBoundaryList.iterator();
//    while (edgeList.hasNext() && !isInternalEdge) {
//      Edge edge = (Edge) edgeList.next();
//      isInternalEdge = edge.isSimilarTo(e);
//      if (isInternalEdge) {
//        edgeBoundaryList.remove(edge);
//      }
//    }
//    return isInternalEdge;
//  }
  

  /**
   * This method updates the edge boundary list including the new edges contained in the second list.
   * @param edgeBoundaryList list to be updated
   * @param edgesSplitedList list with new edges
   */
  private void editEdgeBoundaryList(LinkedList<Edge> edgeBoundaryList, List<Edge> edgesSplitedList) {
//    int n = edgeBoundaryList.size();
    if (edgeBoundaryList.size() > 0) {
      for (Edge edge : edgesSplitedList) {
        boolean aux = false;
        Iterator<Edge> edgeBoundaryListIterator = edgeBoundaryList.iterator();
        while (edgeBoundaryListIterator.hasNext() && !aux) {
          Edge edgeBoundary = (Edge) edgeBoundaryListIterator.next();
          if (edge.isSimilarTo(edgeBoundary)) {
            Vertex vertex = (Vertex) edgeBoundary.getValue(VERTEX_MID_POINT);
            Vertex vStart = edgeBoundary.getVStart();
            Vertex vEnd = edgeBoundary.getVEnd();
            Edge edgeA = new Edge(vStart.getId() + "-" + vertex.getId(), vStart, vertex);
            edgeA.setOuterEdge(true);
            edgeA.setTransitionEdge(false);
            Edge edgeB = new Edge(vertex.getId() + "-" + vEnd.getId(), vertex, vEnd);
            edgeB.setOuterEdge(true);
            edgeB.setTransitionEdge(false);
            edgeBoundaryList.remove(edgeBoundary);
            edgeBoundaryList.add(edgeA);
            edgeBoundaryList.add(edgeB);
            aux = true;
          }
        }
      }
    }
  }
  
  
//  /**
//   * This method creates the meshfree half-edge data structure.
//   */
//  private void createMeshfreeHalfedgeDataStructure(Integer key, HashSet<Vertex> vertexList, LinkedList<Edge> edgeBoundaryList, int numFaces) {
//    // Construct the half-edge data structure for the boundary
//    HalfEdgeDataStructure boundaryHE = new HalfEdgeDataStructure();
//    double largerBoundaryLength = largerBoundaryLength(edgeBoundaryList);
//    ConstructFace cf = new ConstructFace(boundaryHE);
//    cf.addFaceByEdges(edgeBoundaryList);
//    Boundary boundary = new Boundary(boundaryHE);
//    boundary.divideBoundary(largerBoundaryLength);
//    double tol = largerBoundaryLength * 0.000000001;
//    ConstrainedDelaunay delaunay = new ConstrainedDelaunay(new LinkedList<Vertex>(vertexList));
//    delaunay.setTolerance(tol);
//    delaunay.setInitialLabel(numFaces);
//    delaunay.compute();
//    
//    // Construct the half-edge data structure with all vertex
//    delaunay.applyBoundaryRestrictions(boundary);
//    ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getDomainTopologies().put(String.valueOf(key), delaunay.fillHalfEdge());
//  }
  
//  /**
//   * Calculates the larger boundary length.
//   * @return double larger boundary length
//   */
//  private double largerBoundaryLength(LinkedList<Edge> edgeBoundaryList) {
//    double lbl = 0.0;
//    for (Edge edge : edgeBoundaryList) {
//      double edgeLength = edge.getLength();
//      if (lbl < edgeLength) {
//        lbl = edgeLength;
//      }
//    }
//    return lbl;
//  }  
 
  
//  private void verifyBoundaryRegion (String key, LinkedList<Edge> edgeBoundaryList) {
//    LinkedList<Face> faceList = ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getDomainTopologies().get(key).getFacesList();
//    LinkedList<Edge> newEdgeBoundaryList = new LinkedList<>();
//    for (Face face : faceList) {
//      this.findEdgeBoundaryMeshfreeRegion(face, newEdgeBoundaryList);
//    }
//    
//    for (Edge oldEdge : edgeBoundaryList) {
//      boolean isEquals = false;
//      Iterator<Edge> newEdgeIterator = newEdgeBoundaryList.iterator();
//      while (newEdgeIterator.hasNext() && !isEquals) {
//        Edge newEdge = (Edge) newEdgeIterator.next();
//        if(oldEdge.isSimilarTo(newEdge)) {
//          isEquals = true;
//          newEdgeBoundaryList.remove(newEdge);
//        }
//      }
//    }
//  }
  
  
  /**
   * Set the attributes to new faces.
   * @param key map key referring to face list
   * @param fList face list
   */
  private void setNewFaceAttributes(Integer key, List<Face> fList) {
    Iterator<Face> faceIterator = ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getDomainTopologies().get(String.valueOf(key)).getFacesList().iterator(); 
    while (faceIterator.hasNext()) {
      Face face = (Face) faceIterator.next();
      Vertex centroid = ComputationalGeometry.barycentre(face.getVertices());
      for (int i = 0; i < fList.size(); i++) {
        Face replacedFace = fList.get(i);
        if (ComputationalGeometry.isPointInOrOnPolygon(centroid.getCoords(), replacedFace.faceToPolygon().getPointsList())) {
          face.setValues(replacedFace.getValues());
          face.setValue("AnalysisModel", ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getGlobalAnalysisModel());
          face.setValue("ShapeFunction", (MeshfreeShape) ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getShapeFunctions().get(0));
          Set<String> sfKey = ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getSupportNodesStrategiesList().keySet();
          face.setValue("SupportNodesScheme", (SupportNodesStrategy) ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getSupportNodesStrategy(sfKey.iterator().next()));
        }
      }
    }
  }  
  
  
  /**
   * This method creates and adds new nodes to the model based on a vertex list.
   * @param verticesList vertex list used to create the new nodes
   */
  private void createAndAddNewNodesToModel(List<Vertex> verticesList) {
    for (Vertex vertex : verticesList) {
      Node node = new MeshfreeNode();
      node.setPoint(vertex.getCoords());
      node.init(this.getModel().getGlobalAnalysisModel().getDofLabels());
      
      if (this.getModel().getGlobalAnalysisModel() instanceof PhaseFieldStaggeredAnalysisModel) {
        StringPointValues additionalDofs = ((PhaseFieldStaggeredAnalysisModel) this.getModel().getGlobalAnalysisModel()).getAdditionalDofLabels();
        node.initAdditional(additionalDofs);
      }

      int label = this.getModel().getNodesList().size() + 1;
      node.setLabel(String.valueOf(label));
      
      // Necessary when the analysis is performed using the influence domain
      if (! ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getInfluenceDomainsList().isEmpty()) {
        Set<String> keyList = ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getInfluenceDomainsList().keySet();
        for (String key : keyList) {
          InfluenceDomain id = ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getInfluenceDomainsList().get(key);
          if (id instanceof Radial) {
            node.setNodeValues("INFLUENCE_DOMAIN", id);
          }
        }
      }
      
      this.getModel().add(node);
      ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).addExtrapolateNodesList(node);
      
      vertex.setValue(MeshfreeModel.NODE, node); 
      
      ((MeshfreeNode) node).setVertex(vertex);
      
      this.newNodesList.add(node);
    }    
  }
  
  
//  
//  /**
//   * This method is responsible to create the integration domains.
//   */
//  private void createIntegrationDomains(Integer key) {
//    ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getIntegrationDomainStrategy().setDomainDataStructure(((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getDomainTopologies().get(String.valueOf(key)));
//    ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getIntegrationDomainStrategy().setModel(((CoupledSmoothedPimMeshfreeFemModel) this.getModel()));
//    ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getIntegrationDomainStrategy().generateIntegrationDomains();
//  }
  
  
  
  
  
}
