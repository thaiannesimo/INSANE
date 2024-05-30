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
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.influencedomain.InfluenceDomain;
import br.ufmg.dees.insane.model.meshfreemodel.influencedomain.Radial;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.model.meshfreemodel.shape.MeshfreeShape;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportNodesStrategy;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.map.IHashMap;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

/**
 * This class is responsible to modify the coupled meshfree-FEM models, 
 * it manages the meshfree regions and converts the FEM elements to integration domains.
 * 
 * @author Samir Silva Saliba
 * @since September 2019
 *
 */

public class CoupledMeshfreeFemModification extends CoupledMeshfreeFemDataManager {
  
  private boolean isFirst = true;
  private double angle = 120.0;
  
//  private HalfEdgeDataStructure boundaryHE;
//  private IHashMap<Integer, ArrayList<Face>> regions;
//  private IHashMap<String, Node> newNodesList;
//  private HashSet<Element> complementaryList = new HashSet<Element>();
//  private double angle = 120.0;
//  
//  private IHashMap<String, LinkedList<Edge>> edgeBoundary;
  
  
  /**
   * Constructor of this class.
   */
  public CoupledMeshfreeFemModification() {
//    super();
    this.regions = new IHashMap<Integer, ArrayList<Face>>();
    this.newNodesList = new IHashMap<String, Node>();
//    this.edgeBoundary = new IHashMap<>();
  }
  
  /**
   * Constructor of this class.
   * @param model CoupledSmoothedPimMeshfreeFemModel
   */
  public CoupledMeshfreeFemModification(Model model) {
//    super(model);
    this.setModel(model);
    this.regions = new IHashMap<Integer, ArrayList<Face>>();
    this.newNodesList = new IHashMap<String, Node>();
//    this.edgeBoundary = new IHashMap<>();
  }
  
  /**
   * Recognize and update the model including the new meshfree regions.
   * @param elem HashSet of elements
   */
  public void modifyCoupledMeshfreeFemModel(HashSet<Element> elem) {
    
    this.angle = 120.0;
    
    if (((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getDomainTopologies().size() != 0 ) {
      this.regions.clear();
      Set<String> keyList =  ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getDomainTopologies().keySet();
      for (String key : keyList) {
        ArrayList<Face> faceList = new ArrayList<>(((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getDomainTopologies().get(key).getFacesList());
        this.regions.put(Integer.valueOf(key), faceList);
      }
    }
    
    // put elements received from list in the appropriate region
    this.isFirst = true;
    this.determineRegions(elem);
    
    // set the meshfree regions
    CoupledMeshfreeFemDataManager.edgeBoundary.clear();
    ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getDomainTopologies().clear();
    for (int i = 1; i <= this.regions.size(); i++) {
      ArrayList<Face> faceList = (ArrayList<Face>) this.regions.get(i); 
      this.updateRegions(faceList, i);
      
      // create the meshfree integration domains
      this.createIntegrationDomains(i);
    }
    
//    ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getValues().put(CoupledSmoothedPimMeshfreeFemModel.EDGE_BOUNDARY, this.edgeBoundary);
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
        pList.add(node.getPoint());
      }
      
      // get the face of the element and set the attributes
      Face f = femHeds.getFace(element.getLabel());
      if (f == null) {
        f = this.findFaceByPoints(femHeds, pList);
      }

      // set the attributes from element to face
      this.setFaceAttributes(f, element);

      // convert the integration point in a node
      if (((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).isConvertIntegrationPoint()) {
        this.convertIntegrationPointToNode(element, f);
      }
      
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
      
      // remove the face from fem heds
      femHeds.removeFace(f);
    }
    
    HashSet<Element> currentComplementaryList = new HashSet<Element>();
    // verify for nonconformity shape of the regions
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
              currentComplementaryList.add(element);
              complementaryList.add(element);
            }
          }
        }
      }      
    }
    
    if (currentComplementaryList.size() > 0 && this.isFirst) {
      this.angle = 90.0;
      this.determineRegions(currentComplementaryList);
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
  private ArrayList<Integer> findAdjacentFaces(Face f, IHashMap<Integer, ArrayList<Face>> fMap) {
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
  private void mergeRegions(Face f, ArrayList<Integer> fMapId, IHashMap<Integer, ArrayList<Face>> regions) {
    IHashMap<Integer, ArrayList<Face>> newRegions = new IHashMap<Integer, ArrayList<Face>>();
    IHashMap<Integer, HalfEdgeDataStructure> newHeds = new IHashMap<Integer, HalfEdgeDataStructure>();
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
      newRegions =  (IHashMap<Integer, ArrayList<Face>>) regions.clone();
      newHeds = (IHashMap<Integer, HalfEdgeDataStructure>) ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getDomainTopologies().clone();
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

  /**
   * This method organize the vertices counterclockwise.
   * @param edgeBoundaryList edge boundary list
   * @return a list of the vertices
   */
  @SuppressWarnings("unchecked")
  private LinkedList<Vertex> sortTheVerticesCounterClockwise(LinkedList<Edge> edgeBoundaryList) {
    LinkedList<Edge> eList = (LinkedList<Edge>) edgeBoundaryList.clone();
    LinkedList<Edge> sortedEdgeList = new LinkedList<>();
    LinkedList<Vertex> vList = new LinkedList<Vertex>();
    boolean findVertex = false;
    Vertex firstVertex = this.getLowerLeftVertex(edgeBoundaryList);
    Vertex lastVertex = this.getRightVertex(firstVertex, edgeBoundaryList);
    vList.add(0, firstVertex);
    vList.add(1, lastVertex);
    Edge e = ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getFemHeds().searchEdge(firstVertex, lastVertex, edgeBoundaryList);
    sortedEdgeList.add(e);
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
          sortedEdgeList.add(edge);
          eList.remove(edge);
        } else {
          findVertex = lastVertex.getId().equals(edge.getVEnd().getId());  
          if (findVertex) {
            lastVertex = edge.getVStart();
            vList.add(vList.size(), lastVertex);
            sortedEdgeList.add(edge);
            eList.remove(edge);
          }
        }
      }
    }    
    
    sortedEdgeList.add(eList.getFirst());
    edgeBoundaryList.clear();
    for (Edge sortedEdge : sortedEdgeList) {
      edgeBoundaryList.add(sortedEdge);
    }
    
    return vList;
  }

  /**
   * This method returns the vertex located in the lower left position of the domain.
   * @param edgeBoundaryList edge boundary list
   * @return a vertex
   */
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
  
  /**
   * This method returns the rightmost vertex of the domain.
   * @param firstVertex initial vertex
   * @param edgeBoundaryList edge boundary list
   * @return a vertex
   */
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
   * Get the common faces to the edges.
   * @param pointA vertex common to the edges
   * @param edgeAB first edge
   * @param edgeAC second edge
   * @return list of the faces
   */
  private HashSet<Face> getCommonFace(Vertex pointA, Edge edgeAB, Edge edgeAC) {
    HashSet<Face> commonFaces = new HashSet<>();
//    ArrayList<String> aFacesId = pointA.getFacesId();
    ArrayList<String> aFacesId = ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getFemHeds().getVertex(pointA.getId()).getFacesId();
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
   * Find the boundary of region, create halfedge data structure and set the face attributes.
   * @param faceList ArrayList of faces that represent a new meshfree region
   * @param key key of the meshfree halfedge data structure
   */
  public void updateRegions(ArrayList<Face> faceList, Integer key) {
    List<Face> replacedFaceList = new LinkedList<Face>();
    Iterator<Face> faceListIterator = faceList.iterator();
    HashSet<Vertex> vertexList = new HashSet<Vertex>();
    LinkedList<Edge> edgeBoundaryList = new LinkedList<Edge>();
    
    while (faceListIterator.hasNext()) {
      Face f = (Face) faceListIterator.next();
      
      // add to vertex list the vertex from the face
      for (Vertex vertex : f.getVertices()) {
        vertex.setValue(MeshfreeModel.NODE, ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getNode(vertex.getId()));
        vertexList.add(vertex);
      }
      
      // verify if exist vertex inside the face and add it to the list of vertex
      if (f.getIValue(CoupledMeshfreeFemDataManager.VERTEX_CENTROID) != null) {
        vertexList.add((Vertex) f.getIValue(CoupledMeshfreeFemDataManager.VERTEX_CENTROID));
      }
      
//     this.updateVertexListWithNewNodes(vertexList, f.getId());
      
      this.findEdgeBoundaryMeshfreeRegion(f, edgeBoundaryList);
      replacedFaceList.add(f);
    }
    
    // add the level of refinement to vertex list
    for (Vertex vertex : vertexList) {
      if (vertex.getValue(CoupledMeshfreeFemDataManager.VERTEX_REFINED_LEVEL) == null) {
        vertex.getValues().put(VERTEX_REFINED_LEVEL, 0);
      }
    }
    
//    // sort the edges boundary in the counter clockwise order
//    LinkedList<Vertex> vl = this.sortTheVerticesCounterClockwise(edgeBoundaryList);
    
    CoupledMeshfreeFemDataManager.edgeBoundary.put(String.valueOf(key), edgeBoundaryList);
    
    // create the meshfree heds
    int numFaces = 0;
    if (key != 1) {
      for (int i = 1; i < key; i++) {
        numFaces += ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getDomainTopologies().get(String.valueOf(i)).getFacesList().size();
      } 
    }
    this.createMeshfreeHalfedgeDataStructure(key, vertexList, edgeBoundaryList, numFaces);

    // set face attributes to new faces created
    this.setNewFaceAttributes(key, replacedFaceList);
  }
  
  
  /**
   * This method converts the integration point of triangular element in a meshfree node.
   * @param element triangular element of the model that will be translate to meshfree region
   * @param pList list of points
   */
  private void convertIntegrationPointToNode(Element element, Face f) {
    Node node = new MeshfreeNode();
    node.setPoint(element.getDegenerations().get(0).getRepresentation().getCartesianCoords());
    node.init(this.getModel().getGlobalAnalysisModel().getDofLabels());

    if (this.getModel().getGlobalAnalysisModel() instanceof PhaseFieldStaggeredAnalysisModel) {
      StringPointValues additionalDofs = ((PhaseFieldStaggeredAnalysisModel) this.getModel().getGlobalAnalysisModel()).getAdditionalDofLabels();
      node.initAdditional(additionalDofs);
    }
    
    int label = this.getModel().getNodesList().size() + 1;
    node.setLabel(String.valueOf(label));
    node.setNodeValues(Node.PREVIOUS_VARIABLE, element.getDegenerations().get(0).getRepresentation().getPreviousVariables());
    node.setNodeValues(Node.CONSTITUTIVE_VARIABLE, element.getDegenerations().get(0).getRepresentation().getConstitutiveVariables());
    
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
    
    Vertex vertex = new Vertex(node.getLabel(), node.getPoint());
    vertex.setValue(MeshfreeModel.NODE, node); 
    f.setIValue(CoupledMeshfreeFemDataManager.VERTEX_CENTROID, vertex);     
    
    ((MeshfreeNode) node).setVertex(vertex);
    
    this.newNodesList.put(element.getLabel(), node);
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
  
//  /**
//   * This method add the new node into the vertex list to create the new half-edge data structure.
//   * @param vertexList list of vertex that will be used to create the meshfree half-edge data structure
//   * @param faceID id of face that contain the new node
//   */
//  private void updateVertexListWithNewNodes(HashSet<Vertex> vertexList, String faceID) {
//    Node node = this.newNodesList.get(faceID);
//    Vertex vertex = new Vertex(node.getLabel(), node.getPoint());
//    vertex.setValue(MeshfreeModel.NODE, node); 
//    vertexList.add(vertex);
//  }
  
  
//  /**
//   * This method creates the meshfree half-edge data structure.
//   */
//  private void createMeshfreeHalfedgeDataStructure(Integer key, HashSet<Vertex> vertexList, LinkedList<Edge> edgeBoundaryList, int numFaces) {
//    // Construct the half-edge data structure for the boundary
//    this.boundaryHE = new HalfEdgeDataStructure();
//    double largerBoundaryLength = largerBoundaryLength(edgeBoundaryList);
//    ConstructFace cf = new ConstructFace(this.boundaryHE);
//    cf.addFaceByEdges(edgeBoundaryList);
//    Boundary boundary = new Boundary(this.boundaryHE);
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
  
  /**
   * Set the attributes to the face based on a element.
   * @param face face to be set
   * @param element element that will provide the attributes 
   */
  private void setFaceAttributes(Face face, Element element) {
    HashMap<String, Object> values = new HashMap<>();
    values.put("ConstituiveModel", element.getConstitutiveModel());
    values.put("Degeneration", element.getDegenerations().get(0));
    face.setValues(values);
  }
  
  /**
   * Set the attributes to the new faces based on a model region.
   * @param key key of the meshfree halfedge data structure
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
//          face.setValue(MeshfreeModel.INTEGRATION_CELL_VERTEX, null);
          //break;
        }
      }
    }
  }
  
//  /**
//   * This method is responsible to create the integration domains.
//   */
//  private void createIntegrationDomains(Integer key) {
//    ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getIntegrationDomainStrategy().setDomainDataStructure(((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getDomainTopologies().get(String.valueOf(key)));
//    ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getIntegrationDomainStrategy().setModel(((CoupledSmoothedPimMeshfreeFemModel) this.getModel()));
//    ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getIntegrationDomainStrategy().generateIntegrationDomains();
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
//        Edge edge = halfEdge.getEdge();
//        edge.setOuterEdge(false);
//        if (!this.isInternalEdge(edge, edgeBoundaryList)) {
//          edge.setOuterEdge(true);
//          edgeBoundaryList.add(edge);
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
//

  /**
   * Get the new nodes list.
   * @return new nodes list
   */
  public IHashMap<String, Node> getNewNodesList() {
    return newNodesList;
  }

  /**
   * Set the new nodes list.
   * @param newNodesList new nodes list
   */
  public void setNewNodesList(IHashMap<String, Node> newNodesList) {
    this.newNodesList = newNodesList;
  }

//  public IHashMap<String, LinkedList<Edge>> getEdgeBoundary() {
//    return edgeBoundary;
//  }
  
  
}





