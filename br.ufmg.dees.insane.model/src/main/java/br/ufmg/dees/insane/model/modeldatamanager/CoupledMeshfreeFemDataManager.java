/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */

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
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.influencedomain.InfluenceDomain;
import br.ufmg.dees.insane.model.meshfreemodel.influencedomain.Radial;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.CellBasedSmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.EdgeBasedSmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.NodeBasedSmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.model.meshfreemodel.shape.MeshfreeShape;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportNodesStrategy;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

public class CoupledMeshfreeFemDataManager extends ModelDataManager {
  
  private HalfEdgeDataStructure boundaryHE;
//  private HashMap<Integer, List<Face>> regions;
  private HashMap<Integer, ArrayList<Face>> regions;
//  private HashMap<String, Node> newNodesList;
  private HashMap<String, Node> newNodesList;
  private HashSet<Element> removedElementList;
  private HashSet<Element> complementaryList = new HashSet<Element>();
  private double initialSize = 0;
  private double angle = 120.0;

  public CoupledMeshfreeFemDataManager() {
//    this.regions  = new HashMap<Integer, List<Face>>();
    this.regions  = new HashMap<Integer, ArrayList<Face>>();
//    this.newNodesList = new HashMap<String, Node>();
    this.newNodesList = new HashMap<String, Node>();
  }
  
  public CoupledMeshfreeFemDataManager(Model model) {
    this.setModel(model);
//    this.regions  = new HashMap<Integer, List<Face>>();
    this.regions  = new HashMap<Integer, ArrayList<Face>>();
//    this.newNodesList = new HashMap<String, Node>();
    this.newNodesList = new HashMap<String, Node>();
  }
  
  @Override
  public void init() {
    // TODO Auto-generated method stub
  }
  
  /**
   * Recognize and update the model including the new meshfree regions.
   * @param elem HashSet of elements
   */
  public void modifyCoupledMeshfreeFemModel(HashSet<Element> elem) {
    
    this.removedElementList = elem;

    // put elements received from list in the appropriate region
    this.determineRegions(elem);
    
    // clear the integration domains
    ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getIntegrationDomains().clear();
    ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getIntegrationCellsVertices().clear();
    
    // set the meshfree regions
    for (int i = 1; i <= this.regions.size(); i++) {
      ArrayList<Face> faceList = (ArrayList<Face>) this.regions.get(i); 
      this.updateRegions(faceList, i);
    }
    
  }
  
  /**
   * Put elements received from list in the appropriate region.
   * @param elem ArrayList of elements that will be translate to meshfree region
   */
  private void determineRegions(HashSet<Element> elem) {
    Iterator<Element> elemIterator = elem.iterator();
    HalfEdgeDataStructure femHeds = ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getFemHeds();
    
    while (elemIterator.hasNext()) {
      Element element = (Element) elemIterator.next();
      
      LinkedList<IPoint3d> pList = new LinkedList<IPoint3d>();
      for (int i = 0; i < element.getIncidence().size(); i++) {
        Node node = element.getIncidence().get(i).getNode();
//        node.incrementRecurrenceNumber();
        pList.add(node.getPoint());
      }
      
      // tranform the integration point in a node
      this.transformIntegrationPointToNode(element);
      
//      // update recurrence number
//      this.updateRecurrenceNumber();
      
      // extrapolate the previous variable to nodes
//      this.extrapolatePreviousVariablesToNodes(element);
      
      // get the face of the element and set the attributes
//      Face f = ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getFemHeds().getFace(element.getLabel());
      Face f = femHeds.getFace(element.getLabel());
      if (f == null) {
//        f = this.findFaceByPoints(((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getFemHeds(), pList);
        f = this.findFaceByPoints(femHeds, pList);
      }
      
      this.setFaceAttributes(f, element);
      
//      // incluído 01/08/2020
//      HashMap<String, Object> fAttributes = new HashMap<String, Object>();
//      fAttributes.put("AnalysisModel", element.getAnalysisModel());
//      fAttributes.put("ConstituiveModel", element.getConstitutiveModel());
//      fAttributes.put("Degeneration", element.getDegenerations().get(0));
//      fAttributes.put(DataModel.SHAPE_FUNCTION, ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getShapeFunctions().get(0));
//      String keySupportNodesScheme = ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getSupportNodesStrategiesList().keySet().toArray()[0].toString();
//      fAttributes.put(DataModel.SUPPORT_NODES_SCHEME, ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getSupportNodesStrategiesList().get(keySupportNodesScheme));
//      f.setValues(fAttributes);      
      // ********
      
      if (regions.isEmpty()) {
        regions.put(1, new ArrayList<Face>());
        regions.get(1).add(f);
      } else {
        ArrayList<Integer> fMapId = findAdjacentFaces(f, regions); 
        if (fMapId.size() == 0) {
          regions.put(regions.size() + 1, new ArrayList<Face>());
          regions.get(regions.size()).add(f);
        } else if (fMapId.size() == 1) {
          regions.get(fMapId.get(0)).add(f);
        } else {
          this.mergeRegions(f, fMapId, regions);
        }
      }
      
      //*************************************comentado em 11/10/2020 para testar as transferência das variáveis de estado
      // remove the element from the list
//      ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getElementsList().remove(element);
      
      // remove the face from fem heds
//      ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getFemHeds().removeFace(f);
      femHeds.removeFace(f);
    }
    
    // verify for nonconformity shape of the regions
//    HashSet<Element> complementaryList = new HashSet<Element>();
    Set<Integer> regionsKey = this.regions.keySet();
    for (Integer key : regionsKey) {
      List<Face> facesList = this.regions.get(key);
      if (facesList.size() > 1) {
        Iterator<Face> facesListIterator = facesList.iterator();
        LinkedList<Edge> edgeBoundaryList = new LinkedList<Edge>();
        
        // find the boundary of the region
        while (facesListIterator.hasNext()) {
          Face face = (Face) facesListIterator.next();
          this.findEdgeBoundaryMeshfreeRegion(face, edgeBoundaryList);
        }

        LinkedList<Vertex> verticesList = this.sortTheVerticesCounterClockwise(edgeBoundaryList);
       
        int j = 0;
        int k = 0;
        for (int i = 0; i < verticesList.size(); i++) {
          j = i + 1;
          k = i - 1;
          if (i == 0) {
            k = verticesList.size() - 1;
          } else if (i == (verticesList.size() - 1)) {
            j = 0;
          }
          
          Vertex pointA = verticesList.get(i);
          Vertex pointB = verticesList.get(j);
          Vertex pointC = verticesList.get(k);
          
          boolean isBigger = this.angleIsBigger(pointA, pointB, pointC);
          if (!isBigger) {
            Edge edgeAB = femHeds.searchEdge(pointA, pointB, edgeBoundaryList);
            Edge edgeAC = femHeds.searchEdge(pointA, pointC, edgeBoundaryList);
            HashSet<Face> complementaryFace = this.getCommonFace(pointA, edgeAB, edgeAC);
            for (Face face : complementaryFace) {
              Element element = ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getElement(face.getId());
              complementaryList.add(element);
            }
          }
        }
      }      
    }
    
    if (this.complementaryList.size() > this.initialSize) {
      this.initialSize = this.complementaryList.size(); 
      this.determineRegions(complementaryList);
    }
    
    if (this.complementaryList.size() > 0) {
      ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).updateElementListAndNodesList(complementaryList);
      complementaryList.clear();
    }
  }
  
  /**
   * Find the faces in a list that is adjacent to a specific face and inform what list these faces belong.
   * @param f specific face
   * @param fMap map with list of faces
   * @return ArrayList of integer that represent the key of HashMap fMap
   */
//  private ArrayList<Integer> findAdjacentFaces(Face f, HashMap<Integer, List<Face>> fMap) {
  private ArrayList<Integer> findAdjacentFaces(Face f, HashMap<Integer, ArrayList<Face>> fMap) {
    boolean isAjacent = false;
    HashSet<Integer> fMapId = new HashSet<Integer>();
    for (int i = 1; i <= fMap.size(); i++) {
      List<Face> fList = (ArrayList<Face>) fMap.get(i); 
      Iterator<Face> fListIterator = fList.iterator();
      while (fListIterator.hasNext()) {
        isAjacent = false;
        Face face = (Face) fListIterator.next();
        Iterator<Loop> loopListIterator = face.getLoopList().iterator();
        while (loopListIterator.hasNext() && !isAjacent) {
          Loop loop = (Loop) loopListIterator.next();
          Iterator<HalfEdge> halfEdgesIterator = loop.getHalfEdgeList().iterator();
          while (halfEdgesIterator.hasNext() && !isAjacent) {
            HalfEdge halfEdge = (HalfEdge) halfEdgesIterator.next();
            Iterator<Loop> fLoopIterator = f.getLoopList().iterator();
            while (fLoopIterator.hasNext() && !isAjacent) {
              Loop fLoop = (Loop) fLoopIterator.next();
              Iterator<HalfEdge> fHalfEdgesIterator = fLoop.getHalfEdgeList().iterator();
              while (fHalfEdgesIterator.hasNext() && !isAjacent) {
                HalfEdge fHalfEdge = (HalfEdge) fHalfEdgesIterator.next();
                isAjacent = fHalfEdge.getEdge().isSimilarTo(halfEdge.getEdge()); 
                if (isAjacent) {
                  fMapId.add(i);
                }
              }
            }
          }
        }
      }
    }
    return new ArrayList<Integer>(fMapId);
  }
  
  /**
   * Merge regions that were separated.
   * @param f specific face
   * @param fMapId ArrayList with face id
   * @param regions HashMap with the regions
   */
  @SuppressWarnings("unchecked")
//  private void mergeRegions(Face f, ArrayList<Integer> fMapId, HashMap<Integer, List<Face>> regions) {
  private void mergeRegions(Face f, ArrayList<Integer> fMapId, HashMap<Integer, ArrayList<Face>> regions) {
    HashMap<Integer, ArrayList<Face>> newRegions = new HashMap<Integer, ArrayList<Face>>();
    HashMap<Integer, HalfEdgeDataStructure> newHeds = new HashMap<Integer, HalfEdgeDataStructure>();
    //int auxRenumber = regions.size();
    ArrayList<Face> mergeList = new ArrayList<Face>();
    mergeList.add(f);
    Iterator<Integer> fMapIdIterator = fMapId.iterator();
    while (fMapIdIterator.hasNext()) {
      Integer mapId = (Integer) fMapIdIterator.next();
      for (Face face : regions.get(mapId)) {
        mergeList.add(face);
      }
      regions.remove(mapId);
      ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getDomainTopologies().remove(String.valueOf(mapId));
    }
    
    if (regions.size() == 0) {
      regions.put(1, mergeList);
    } else {
      int auxNewId = 1;
      newRegions =  (HashMap<Integer, ArrayList<Face>>) regions.clone();
      newHeds = (HashMap<Integer, HalfEdgeDataStructure>) ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getDomainTopologies().clone();
      regions.clear();
      ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getDomainTopologies().clear();
      Set<Integer> keyList = newRegions.keySet();
      Iterator<Integer> keyListIterator = keyList.iterator();
      while (keyListIterator.hasNext()) {
        Integer key = (Integer) keyListIterator.next();
        regions.put(auxNewId, newRegions.get(key));
        ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getDomainTopologies().put(String.valueOf(auxNewId), newHeds.get(key));
        auxNewId ++;
      }
      regions.put(auxNewId, mergeList);
    }
  }
  
  
  @SuppressWarnings("unchecked")
  private LinkedList<Vertex> sortTheVerticesCounterClockwise(LinkedList<Edge> edgeBoundaryList) {
    LinkedList<Edge> eList = (LinkedList<Edge>) edgeBoundaryList.clone();
    LinkedList<Vertex> vList = new LinkedList<Vertex>();
    boolean findVertex = false;
    Vertex firstVertex = this.getLowerLeftVertex(edgeBoundaryList);
    Vertex lastVertex = this.getRightVertex(firstVertex, edgeBoundaryList);
    vList.add(0, firstVertex);
    vList.add(1, lastVertex);
    Edge e = ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getFemHeds().searchEdge(firstVertex, lastVertex, edgeBoundaryList);
    eList.remove(e);
    while (eList.size() != 1) {
      findVertex = false;
      Iterator<Edge> edgeList = eList.iterator();
      while (edgeList.hasNext() && !findVertex) {
        Edge edge = (Edge) edgeList.next();
        findVertex = lastVertex.getId().equals(edge.getVStart().getId());  
        if (findVertex) {
          lastVertex = edge.getVEnd();
          vList.add(vList.size(), lastVertex);
          eList.remove(edge);
        } else {
          findVertex = lastVertex.getId().equals(edge.getVEnd().getId());  
          if (findVertex) {
            lastVertex = edge.getVStart();
            vList.add(vList.size(), lastVertex);
            eList.remove(edge);
          }
        }
      }
    }    
    
    return vList;
  }
  
  
  private Vertex getLowerLeftVertex(LinkedList<Edge> edgeBoundaryList) {
    Vertex v = new Vertex();
    v = edgeBoundaryList.getFirst().getVStart();
    for (Edge edge : edgeBoundaryList) {
      IPoint3d pointA = edge.getVStart().getCoords();
      IPoint3d pointB = edge.getVEnd().getCoords();
      if (v.getCoords().getY() > pointA.getY()) {
        v = edge.getVStart();
      } else if (v.getCoords().getY() == pointA.getY()) {
        if (v.getCoords().getX() > pointA.getX()) {
          v = edge.getVStart();
        }
      } 
      
      if (v.getCoords().getY() > pointB.getY()) {
        v = edge.getVEnd();
      } else if (v.getCoords().getY() == pointB.getY()) {
        if (v.getCoords().getX() > pointB.getX()) {
          v = edge.getVEnd();
        }
      } 
    }
    
    return v;
  }
  
  
  private Vertex getRightVertex(Vertex firstVertex, LinkedList<Edge> edgeBoundaryList) {
    ArrayList<Vertex> vList = new ArrayList<>();
    Iterator<Edge> eListIterator = edgeBoundaryList.iterator();
    int numVertex = 0;
    while (eListIterator.hasNext() && numVertex < 2) {
      Edge edge = (Edge) eListIterator.next();
      if (edge.getVStart().isTheSame(firstVertex)) {
        vList.add(edge.getVEnd());
        numVertex++;
      } else if (edge.getVEnd().isTheSame(firstVertex)) {
        vList.add(edge.getVStart());
        numVertex++;
      }
    }
    
    if (vList.get(0).getCoords().getX() > vList.get(1).getCoords().getX()) {
      return vList.get(0);
    } else {
      return vList.get(1);
    }
  }
  
  
  /**
   * Verify if the angle between the vertex is bigger than reference angle.
   * @param a vertex common to the other two
   * @param b one vertex
   * @param c another vertex
   * @return a boolean
   */
  private boolean angleIsBigger(Vertex a, Vertex b, Vertex c) {
    IPoint3d vectorAB = new IPoint3d(b.getCoords().getX() - a.getCoords().getX(), b.getCoords().getY() - a.getCoords().getY());
    IPoint3d vectorAC = new IPoint3d(c.getCoords().getX() - a.getCoords().getX(), c.getCoords().getY() - a.getCoords().getY());

    double dot = vectorAB.getX()*vectorAC.getX() + vectorAB.getY()*vectorAC.getY();
    double det = vectorAC.getX()*vectorAB.getY() - vectorAC.getY()*vectorAB.getX(); 
    
    double theta = Math.atan2(det, dot);
    if (theta < 0) {
      theta += (Math.PI * 2.0);
    }
    
    return ((this.angle * Math.PI / 180) < theta);
  }
  
  /**
   * 
   * @param pointA
   * @param edgeAB
   * @param edgeAC
   * @return
   */
  private HashSet<Face> getCommonFace(Vertex pointA, Edge edgeAB, Edge edgeAC) {
    HashSet<Face> commonFaces = new HashSet<>();
    ArrayList<String> aFacesId = pointA.getFacesId();
    for (String faceId : aFacesId) {
      Face face = ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getFemHeds().getFace(faceId);
      if (face != null) {
        Iterator<Loop> loopIterator = face.getLoopList().iterator();
        while (loopIterator.hasNext()) {
          Loop loop = (Loop) loopIterator.next();
          Iterator<HalfEdge> heIterator =  loop.getHalfEdgeList().iterator();
          while (heIterator.hasNext()) {
            HalfEdge halfEdge = (HalfEdge) heIterator.next();
            if (halfEdge.getEdge().isSimilarTo(edgeAB) || halfEdge.getEdge().isSimilarTo(edgeAC)) {
              commonFaces.add(face);
            }
          }
        }
      }
    }
    return commonFaces;
  }
  
  
  /**
   * Find the boundary of region, create halfedge data structure, set the face attributes and create integration domains.
   * @param faceList ArrayList of faces that represent a new meshfree region
   */
  private void updateRegions(ArrayList<Face> faceList, Integer key) {
    List<Face> replacedFaceList = new LinkedList<Face>();
    Iterator<Face> faceListIterator = faceList.iterator();
    HashSet<Vertex> vertexList = new HashSet<Vertex>();
    LinkedList<Edge> edgeBoundaryList = new LinkedList<Edge>();
    while (faceListIterator.hasNext()) {
      Face f = (Face) faceListIterator.next();
      
      for (Vertex vertex : f.getVertices()) {
//        vertex.setValue(MeshfreeModel.NODE, ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getNode(((Node) vertex.getValue(MeshfreeModel.NODE)).getLabel()));
        vertex.setValue(MeshfreeModel.NODE, ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getNode(vertex.getId()));
        vertexList.add(vertex);
      }
      
     this.addNewVertex(vertexList, f.getId());
      
      this.findEdgeBoundaryMeshfreeRegion(f, edgeBoundaryList);
      replacedFaceList.add(f);
    }
    
    // create the meshfree heds
    int numFaces = 0;
    if (key != 1) {
      for (int i = 1; i < key; i++) {
        numFaces += ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getDomainTopologies().get(String.valueOf(i)).getFacesList().size();
      } 
    }
    this.createMeshfreeHalfedgeDataStructure(key, vertexList, edgeBoundaryList, numFaces);

    // face attibutes
    this.setNewFaceAttributes(key, replacedFaceList);
    
    // create the meshfree integration domains
    this.createIntegrationDomains(key);

    
    // transferido para o modelo
    
    /**
    // initializes the integration domains
    ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).initIntegrationDomains();
    
    // set the internal variables to meshfree domain
    //this.setInternalVariablesToMeshfreeDomains();
    
    // initializes the support domains of the model at each integration point, and find their support nodes
    ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).initSupportDomains();
    
    // evaluates the shape functions at each integration points.
    ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).computeShapeFunctions();
    //((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).init();
    
    this.setStateVariableToNewNodes();
    
    this.setInternalVariablesToMeshfreeDomains();
    */
  }
  
  
  /**
   * This method transform the integration point in a meshfree node.
   * @param element element of the model that will be translate to meshfree region
   * @param pList list of points
   */
  private void transformIntegrationPointToNode(Element element) {
    Node node = new MeshfreeNode();
    node.setPoint(element.getDegenerations().get(0).getRepresentation().getCartesianCoords());
    node.init(this.getModel().getGlobalAnalysisModel().getDofLabels());
    int label = this.getModel().getNodesList().size() + 1;
    node.setLabel(String.valueOf(label));
    node.setNodeValues(Node.PREVIOUS_VARIABLE, element.getDegenerations().get(0).getRepresentation().getPreviousVariables());
    node.setNodeValues(Node.CONSTITUTIVE_VARIABLE, element.getDegenerations().get(0).getRepresentation().getConstitutiveVariables());
//    Set<String> keyList = ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getSupportNodesStrategiesList().keySet();
//    for (String key : keyList) {
//      SupportNodesStrategy sns = ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getSupportNodesStrategiesList().get(key);
//      if (sns instanceof InfluenceDomainsStrategy) {
//        Radial r = new Radial();
//        r.setLabel(sns.getLabel());
//        r.setRadius(((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).);
//        node.setNodeValues("INFLUENCE_DOMAIN", new Radial());
//      }
//    }
    if (! ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getInfluenceDomainsList().isEmpty()) {
      Set<String> keyList = ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getInfluenceDomainsList().keySet();
      for (String key : keyList) {
        InfluenceDomain id = ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getInfluenceDomainsList().get(key);
        if (id instanceof Radial) {
          node.setNodeValues("INFLUENCE_DOMAIN", id);
        }
      }
    }
    
    
    ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).add(node);
//    node.incrementRecurrenceNumber();
//    node.setRecurrenceNumber(3);
    this.newNodesList.put(element.getLabel(), node);
  }
  
  
  /**
   * This method extrapolates the previous variables to nodes of elements. Currently, it is implemented only triangular element with one degeneration.
   * @param element element of the model that will be translate to meshfree region
   */
  private void extrapolatePreviousVariablesToNodes(Element element) {
    if (element.getIncidence().size() == 3 && element.getDegenerations().size() == 1) {
      HashMap<Object, Object> pvs = element.getDegenerations().get(0).getRepresentation().getPreviousVariables();
      HashMap<Object, Object> previousVariables;
      for (int k = 0; k < element.getIncidence().size(); k++) {
        Node node = element.getIncidence().get(k).getNode();
        int recNumber = node.getRecurrenceNumber();
        previousVariables = new HashMap<Object, Object>();
        HashMap<String, Object> nvs = node.getNodeValues();
        @SuppressWarnings("unchecked")
        HashMap<Object, Object> aux = (HashMap<Object, Object>) nvs.get(Node.PREVIOUS_VARIABLE);
        if (aux != null) {
          Set<Object> pvKeyList = aux.keySet();
          for (Object pvKey : pvKeyList) {
            Object pv = aux.get(pvKey);
            if (pv instanceof Double) {
              Double currentValue = (Double) pv;
              Double newValue = (Double) pvs.get(pvKey);
              previousVariables.put(pvKey, (currentValue * (recNumber - 1) + newValue) / recNumber);
            } else if (pv instanceof IVector) {
              IVector currentValue = (IVector) pv;
              IVector newValue = (IVector) pvs.get(pvKey);
              currentValue.scale((recNumber - 1));
              newValue.add(currentValue);
              newValue.scale((1.0 / recNumber));
              previousVariables.put(pvKey, newValue);
            } else if (pv instanceof IMatrix) {
              IMatrix currentValue = (IMatrix) pv;
              IMatrix newValue = (IMatrix) pvs.get(pvKey);
              currentValue.scale((recNumber - 1));
              newValue.add(currentValue);
              newValue.scale((1.0 / recNumber));
              previousVariables.put(pvKey, newValue);
            } else if (pv instanceof Tensor) {
              Tensor currentValue = (Tensor) pv;
              Tensor newValue = (Tensor) pvs.get(pvKey);
              currentValue.scale((recNumber - 1));
              newValue.add(currentValue);
              newValue.scale((1.0 / recNumber));
              previousVariables.put(pvKey, newValue);
            } else {
              previousVariables.put(pvKey, pv);
            }
          }
        } else {
          previousVariables = pvs;
        }
        node.setNodeValues(Node.PREVIOUS_VARIABLE, previousVariables);  
      }
    } else {
      System.out.println("Needed to implement for other configurations!");
    }
  }
  

  /**
   * Finds the face through the coordinates of its vertices.
   * @param heds half-edge data structure where there is the face 
   * @param pList List with the vertices coordinates
   * @return Face
   */
  private Face findFaceByPoints(HalfEdgeDataStructure heds, LinkedList<IPoint3d> pList) {
    Face f = new Face();
    LinkedList<Vertex> vList = new LinkedList<Vertex>();
    
    // find the vertices that represents these points
    for (IPoint3d iPoint3d : pList) {
      for (int i = 0; i < heds.getVerticesList().size(); i++) {
        if (heds.getVerticesList().get(i).getCoords().isTheSame(iPoint3d)) {
          vList.add(heds.getVerticesList().get(i));
          break;
        }
      }
    }

    // find the face
    for (int i = 0; i < heds.getFacesList().size(); i++) {
      if (heds.getFacesList().get(i).contains(vList.get(0)) && heds.getFacesList().get(i).contains(vList.get(1)) && heds.getFacesList().get(i).contains(vList.get(2))) {
        f = heds.getFacesList().get(i);
        break;
      }
    }
    return f;
  }
  
  /**
   * This method add the new node into the vertex list to create the new half-edge data structure.
   * @param vertexList list of vertex that will be used to create the meshfree half-edge data structure
   * @param faceID id of face that contain the new node
   */
  private void addNewVertex(HashSet<Vertex> vertexList, String faceID) {
    Node node = this.newNodesList.get(faceID);
    Vertex vertex = new Vertex(node.getLabel(), node.getPoint());
    vertex.setValue(MeshfreeModel.NODE, node); 
    vertexList.add(vertex);
  }
  
  
  /**
   * This method creates the meshfree half-edge data structure.
   */
  private void createMeshfreeHalfedgeDataStructure(Integer key, HashSet<Vertex> vertexList, LinkedList<Edge> edgeBoundaryList, int numFaces) {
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
    //((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).setDomainTopology(delaunay.fillHalfEdge());
    //this.meshfreeHE.put(key, delaunay.fillHalfEdge());
    ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getDomainTopologies().put(String.valueOf(key), delaunay.fillHalfEdge());
    
//    this.updateRecurrenceNumber(key);
  }
  
  
//  private void updateRecurrenceNumber(Integer key) {
//    LinkedList<Vertex> vertexList = ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getDomainTopologies().get(String.valueOf(key)).getVerticesList();
//    for (Vertex vertex : vertexList) {
//      Node node = ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getNode(vertex.getId());
//      node.setRecurrenceNumber(0);
//    }
//    LinkedList<Face> faceList = ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getDomainTopologies().get(String.valueOf(key)).getFacesList();
//    for (Face face : faceList) {
//      LinkedList<Loop> loopList = face.getLoopList();
//      for (Loop loop : loopList) {
//        List<HalfEdge> heList = loop.getHalfEdgeList();
//        for (HalfEdge he : heList) {
//          Node node = ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getNode(he.getId());
//          node.incrementRecurrenceNumber();
//        }
//      }
//          
//    }
//  }
  
  private void updateRecurrenceNumber() {
    Set<String> keyList = ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getDomainTopologies().keySet();
    Iterator<String> keyIterator = keyList.iterator();
    while (keyIterator.hasNext()) {
      String key = (String) keyIterator.next();
      LinkedList<Vertex> vertexList = ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getDomainTopologies().get(String.valueOf(key)).getVerticesList();
      for (Vertex vertex : vertexList) {
        Node node = ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getNode(vertex.getId());
        node.setRecurrenceNumber(0);
      }
    }
    
    while (keyIterator.hasNext()) {
      String key = (String) keyIterator.next();
      LinkedList<Face> faceList = ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getDomainTopologies().get(String.valueOf(key)).getFacesList();
      for (Face face : faceList) {
        LinkedList<Loop> loopList = face.getLoopList();
        for (Loop loop : loopList) {
          List<HalfEdge> heList = loop.getHalfEdgeList();
          for (HalfEdge he : heList) {
            Node node = ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getNode(he.getId());
            node.incrementRecurrenceNumber();
          }
        }
      }
    }
  }
  
  private void setFaceAttributes(Face face, Element element) {
    HashMap<String, Object> values = new HashMap<>();
    values.put("ConstituiveModel", element.getConstitutiveModel());
    values.put("Degeneration", element.getDegenerations().get(0));
    face.setValues(values);
  }
  
  private void setNewFaceAttributes(Integer key, List<Face> fList) {
    //Iterator<Face> faceIterator = ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getDomainTopology().getFacesList().iterator();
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
//          face.setValue(MeshfreeModel.INTEGRATION_CELL_VERTEX, null);
          //break;
        }
      }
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
  
  /**
   * This method set the state variable values to new nodes created in the center of mass of element
   * and remove it from the element list.
   */
  private void setStateVariableToNewNodes() {
    ArrayList<Node> newNodeList = new ArrayList<Node>();
    for (Element element : this.removedElementList) {
      Node node = this.newNodesList.get(element.getLabel());
      double svx = 0.0;
      double svy = 0.0;
      DoublePointValues doublePointValue = new DoublePointValues();
      for (ElementNode elemNode : element.getIncidence()) {
        DoublePointValues dpv = (DoublePointValues) elemNode.getNode().getNodeValues().get(Node.STATE_VARIABLE);
        svx += dpv.getDoublePointValue(0);
        svy += dpv.getDoublePointValue(1);
      }
      doublePointValue.addDoublePointValue(0, svx/3.0);
      doublePointValue.addDoublePointValue(1, svy/3.0);
      node.setNodeValues(Node.STATE_VARIABLE, doublePointValue);
      newNodeList.add(node);
      ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getElementsList().remove(element);
    }
    ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).setNewNodesList(newNodeList);
  }
  
  
  
  /**
   * This method set the internal variables to meshfree domains.
   */
  @SuppressWarnings("unchecked")
  private void setInternalVariablesToMeshfreeDomains() {
    for (IntegrationDomain intDomain : ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getIntegrationDomains()) {
      if (intDomain instanceof NodeBasedSmoothingDomain) {
        Node nodeModel = ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getNode((((NodeBasedSmoothingDomain) intDomain).getNode()).getLabel());
        ((NodeBasedSmoothingDomain) intDomain).setNode((MeshfreeNode) nodeModel);
        ((NodeBasedSmoothingDomain) intDomain).getDg().getRepresentation().setPreviousVariables((HashMap<Object, Object>) (((NodeBasedSmoothingDomain) intDomain).getNode()).getNodeValues().get(Node.PREVIOUS_VARIABLE));
      } else if (intDomain instanceof EdgeBasedSmoothingDomain) {
        System.out.println("Need to implement!!!");
      } else if (intDomain instanceof CellBasedSmoothingDomain) {
        // List of nodes of smoothing domain
/**        ArrayList<Node> nodeList = new ArrayList<Node>();
        
        // find nodes of smoothing domain
        Face face = ((CellBasedSmoothingDomain) intDomain).getFace();
        Iterator<Loop> loopList = face.getLoopList().iterator();
        while (loopList.hasNext()) {
          Loop loop = (Loop) loopList.next();
          Iterator<HalfEdge> heList = loop.getHalfEdgeList().iterator();
          while (heList.hasNext()) {
            HalfEdge halfEdge = (HalfEdge) heList.next();
            Vertex vertex = halfEdge.getVertex();
            Node node = ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getNode(vertex.getId());
            nodeList.add(node);
          }
        }
        
        // Hashmap to set the previous variable
        HashMap<Object, Object> previousVariable = new HashMap<Object, Object>();
        int num = nodeList.size();
        
        HashMap<String, Object> auxMap = (HashMap<String, Object>) nodeList.get(0).getNodeValues().get(Node.PREVIOUS_VARIABLE);  
        
        Set<String> keyList = auxMap.keySet();
        Iterator<String> keyIterator = keyList.iterator();
        while (keyIterator.hasNext()) {
          String key = (String) keyIterator.next();
          previousVariable.put(key, auxMap.get(key));
        }
          
        Set<Object> objList = previousVariable.keySet();
        Iterator<Object> objIterator = objList.iterator();
        while (objIterator.hasNext()) {
          Object key = (Object) objIterator.next();
          Object pv = previousVariable.get(key);
          if (pv instanceof Double) {
            Double currentValue = (Double) pv;
            for (int i = 1; i < num; i++) {
              HashMap<String, Object> auxValue = (HashMap<String, Object>) nodeList.get(i).getNodeValues().get(Node.PREVIOUS_VARIABLE);
              currentValue = currentValue + (Double) auxValue.get(key);
            }
            currentValue = currentValue / (num * 1.0);
            previousVariable.put(key, currentValue);
          }
        }
        
        
        ((CellBasedSmoothingDomain) intDomain).getDg().getRepresentation().setPreviousVariables(previousVariable);
*/    }
    }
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
      //isInternalEdge = edge.getVEnd().getId().equals(e.getVEnd().getId()) && edge.getVStart().getId().equals(e.getVStart().getId())
      //|| edge.getVStart().getId().equals(e.getVEnd().getId()) && edge.getVEnd().getId().equals(e.getVStart().getId());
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

  public HashMap<String, Node> getNewNodesList() {
    return newNodesList;
  }

  public void setNewNodesList(HashMap<String, Node> newNodesList) {
    this.newNodesList = newNodesList;
  }
  
  
  
}
