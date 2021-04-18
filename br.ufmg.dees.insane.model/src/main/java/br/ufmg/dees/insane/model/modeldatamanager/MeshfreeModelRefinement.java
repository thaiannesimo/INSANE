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

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

/**
 * This class refines the 2D meshfree models. 
 *  
 * @author Samir Silva Saliba
 * @since April 2021
 *
 */
public class MeshfreeModelRefinement extends ModelRefinement {
  
  private List<Node> newNodesList;
  private List<Vertex> newVerticesList;
  private List<Edge> edgesSplitedList;
  
  public MeshfreeModelRefinement(Model model) {
    this.setModel(model);
    this.newNodesList = new ArrayList<>();
    this.edgesSplitedList = new ArrayList<>();
  }
  
  
  @SuppressWarnings("unchecked")
  public void refineModelByListOfFaces(List<Face> faceList, String key) throws Exception {
    this.newVerticesList = new ArrayList<>();    
    
    // add new vertices on the faces from the list
    this.addVerticesMeshfreeRegion(faceList, key);

    // list of all faces of the domain topology number "key"
    List<Face> completeFaceList = ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getDomainTopologies().get(key).getFacesList();
    
    
    //IHashMap<String, LinkedList<Edge>> edgeBoundaryLists = (IHashMap<String, LinkedList<Edge>>) ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getValues().get(CoupledSmoothedPimMeshfreeFemModel.EDGE_BOUNDARY);
    //LinkedList<Edge> edgeBoundaryList = edgeBoundaryLists.get(key);
    
    // find boundary of the meshfree region
    LinkedList<Edge> edgeBoundaryList = new LinkedList<>();
    for (Face face : completeFaceList) {
      this.findEdgeBoundaryMeshfreeRegion(face, edgeBoundaryList);
    }
    
    
    this.editEdgeBoundaryList(edgeBoundaryList, edgesSplitedList);
    
    
    // create a new halfedge data structure
    this.createNewHalfEdgeDataStructure(completeFaceList, Integer.valueOf(key), edgeBoundaryList);
    
    // create and add the new nodes in the model
    this.createAndAddNewNodesToModel(newVerticesList);
    
    // create the integrations domains
    this.createIntegrationDomains(Integer.valueOf(key));
    
  }
  

  @SuppressWarnings("unchecked")
  public void addVerticesMeshfreeRegion(List<Face> faceList, String key) {
    int auxId = this.getModel().getNodesList().size() + 1;
    IHashMap<String, LinkedList<Edge>> edgeBoundaryLists = (IHashMap<String, LinkedList<Edge>>) ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getValues().get(CoupledSmoothedPimMeshfreeFemModel.EDGE_BOUNDARY);
    LinkedList<Edge> edgeBoundaryList = edgeBoundaryLists.get(key);
    Edge edge = null;
    if (faceList.size() > 3) {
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
            Iterator<Edge> edgeBoundaryListIterator = edgeBoundaryList.iterator();
            while (edgeBoundaryListIterator.hasNext() && !isOuter && !isTransition) {
              Edge edgeBoundary = (Edge) edgeBoundaryListIterator.next();
              if (e.isSimilarTo(edgeBoundary)) {
                int aux = ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getFemHeds().getFaces(edgeBoundary).size();
                if ( aux == 0) {
                  isOuter = true;
                  edge = e;
                } else {
                  isTransition = true;
                }
              }
            }
          }
        }
      
        if (!isOuter && !isTransition) {
          face.setIValue("VERTEX_CENTROID", this.addVertexToCentroidOfFace(face, String.valueOf(auxId)));
          auxId ++;
        }
//        else if (isOuter) {
//          face.setIValue("VERTEX_MID_POINT", this.addVertexToMidPointOfEdge(edge, String.valueOf(auxId)));
//          this.edgesSplitedList.add(edge);
//          auxId ++;
//        }
      }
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
      if (f.getIValue("VERTEX_CENTROID") != null) {
        vertexList.add((Vertex) f.getIValue("VERTEX_CENTROID"));
      } else if (f.getIValue("VERTEX_MID_POINT") != null) {
        vertexList.add((Vertex) f.getIValue("VERTEX_MID_POINT"));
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
  
  public Vertex addVertexToCentroidOfFace(Face face) {
    IPoint3d point = face.faceToPolygon().getCentroid();
    Vertex vertex = new Vertex();
    vertex.setCoords(point);
    return vertex;
  }

  public Vertex addVertexToCentroidOfFace(Face face, String id) {
    IPoint3d point = face.faceToPolygon().getCentroid();
    Vertex vertex = new Vertex(id, point);
    this.newVerticesList.add(vertex);
    return vertex;
  }

  public Vertex addVertexToMidPointOfEdge(Edge edge) {
    return edge.getMidPoint();
  }
  
  public Vertex addVertexToMidPointOfEdge(Edge edge, String id) {
    Vertex vertex = edge.getMidPoint(); 
    vertex.setId(id);
    this.newVerticesList.add(vertex);
    edge.setValue("VERTEX_MID_POINT", vertex);
    return vertex;
  }
  

  /**
   * Find the edges located in the boundary of the meshfree region and fill the edge boundary list.  
   * @param face for checking
   */
  private void findEdgeBoundaryMeshfreeRegion(Face face, LinkedList<Edge> edgeBoundaryList) {
    Iterator<Loop> loopList = face.getLoopList().iterator();
    while (loopList.hasNext()) {
      Loop loop = (Loop) loopList.next();
      Iterator<HalfEdge> heList = loop.getHalfEdgeList().iterator();
      while (heList.hasNext()) {
        HalfEdge halfEdge = (HalfEdge) heList.next();
        if (!this.isInternalEdge(halfEdge.getEdge(), edgeBoundaryList)) {
          edgeBoundaryList.add(halfEdge.getEdge());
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
  
  
  private void editEdgeBoundaryList(LinkedList<Edge> edgeBoundaryList, List<Edge> edgesSplitedList) {
    int n = edgeBoundaryList.size();
    if (edgeBoundaryList.size() > 0) {
      for (Edge edge : edgesSplitedList) {
        for (int i = 0; i < n; i++) {
          Edge edgeBoundary = edgeBoundaryList.get(i);
          if (edge.isSimilarTo(edgeBoundary)) {
            Vertex vertex = (Vertex) edgeBoundary.getValue("VERTEX_MID_POINT");
            Vertex vStart = edgeBoundary.getVStart();
            Vertex vEnd = edgeBoundary.getVEnd();
            Edge edgeA = new Edge(vStart.getId() + "-" + vertex.getId(), vStart, vertex);
            Edge edgeB = new Edge(vertex.getId() + "-" + vEnd.getId(), vertex, vEnd);
            edgeBoundaryList.remove(edgeBoundary);
            edgeBoundaryList.add(edgeA);
            edgeBoundaryList.add(edgeB);
          }
        }
      }
    }
  }
  
  
  /**
   * This method creates the meshfree half-edge data structure.
   */
  private void createMeshfreeHalfedgeDataStructure(Integer key, HashSet<Vertex> vertexList, LinkedList<Edge> edgeBoundaryList, int numFaces) {
    // Construct the half-edge data structure for the boundary
    HalfEdgeDataStructure boundaryHE = new HalfEdgeDataStructure();
    double largerBoundaryLength = largerBoundaryLength(edgeBoundaryList);
    ConstructFace cf = new ConstructFace(boundaryHE);
    cf.addFaceByEdges(edgeBoundaryList);
    Boundary boundary = new Boundary(boundaryHE);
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
   * Calculates the larger boundary length.
   * @return double larger boundary length
   */
  private double largerBoundaryLength(LinkedList<Edge> edgeBoundaryList) {
    double lbl = 0.0;
    for (Edge edge : edgeBoundaryList) {
      double edgeLength = edge.getLength();
      if (lbl < edgeLength) {
        lbl = edgeLength;
      }
    }
    return lbl;
  }  
 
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
  
  
  private void createAndAddNewNodesToModel(List<Vertex> verticesList) {
    for (Vertex vertex : verticesList) {
      Node node = new MeshfreeNode();
      node.setPoint(vertex.getCoords());
      node.init(this.getModel().getGlobalAnalysisModel().getDofLabels());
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
  
  
  
  /**
   * This method is responsible to create the integration domains.
   */
  private void createIntegrationDomains(Integer key) {
    ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getIntegrationDomainStrategy().setDomainDataStructure(((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getDomainTopologies().get(String.valueOf(key)));
    ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getIntegrationDomainStrategy().setModel(((CoupledSmoothedPimMeshfreeFemModel) this.getModel()));
    ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getIntegrationDomainStrategy().generateIntegrationDomains();
  }
  
  
}
