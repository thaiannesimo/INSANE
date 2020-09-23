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
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.coupledmodel.CoupledSmoothedPimMeshfreeFemModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.Triangular;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.CellBasedSmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.EdgeBasedSmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.NodeBasedSmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.NsPim2dStrategy;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

public class CoupledMeshfreeFemDataManager extends ModelDataManager {
  
  private HalfEdgeDataStructure boundaryHE;
  private HashMap<Integer, List<Face>> regions;
  private HashMap<String, Node> newNodesList;

  public CoupledMeshfreeFemDataManager() {
    this.regions  = new HashMap<Integer, List<Face>>();
    this.newNodesList = new HashMap<String, Node>();
  }
  
  public CoupledMeshfreeFemDataManager(Model model) {
    this.setModel(model);
    this.regions  = new HashMap<Integer, List<Face>>();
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
    //*************************** verificar se terei que mudar esta linha de posição ********************************
    ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getIntegrationDomains().clear();

    // put elements received from list in the appropriate region
    this.determineRegions(elem);
    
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
    
    while (elemIterator.hasNext()) {
      Element element = (Element) elemIterator.next();
      
      LinkedList<IPoint3d> pList = new LinkedList<IPoint3d>();
      for (int i = 0; i < element.getIncidence().size(); i++) {
        Node node = element.getIncidence().get(i).getNode();
        node.incrementRecurrenceNumber();
        pList.add(node.getPoint());
      }
      
      // tranform the integration point in a node
      this.transformIntegrationPointToNode(element);
      
      // extrapolate the previous variable to nodes
      this.extrapolateInternalVariablesToNodes(element);
      
      // get the face of the element and set the attributes
      Face f = ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getFemHeds().getFace(element.getLabel());
      if (f == null) {
        f = this.findFaceByPoints(((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getFemHeds(), pList);
      }
      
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
      
      // remove the element from the list
      ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getElementsList().remove(element);
    }
  }
  
  /**
   * Find the faces in a list that is adjacent to a specific face and inform what list these faces belong.
   * @param f specific face
   * @param fMap map with list of faces
   * @return ArrayList of integer that represent the key of HashMap fMap
   */
  private ArrayList<Integer> findAdjacentFaces(Face f, HashMap<Integer, List<Face>> fMap) {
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
  private void mergeRegions(Face f, ArrayList<Integer> fMapId, HashMap<Integer, List<Face>> regions) {
    HashMap<Integer, List<Face>> newRegions = new HashMap<Integer, List<Face>>();
    HashMap<Integer, HalfEdgeDataStructure> newHeds = new HashMap<Integer, HalfEdgeDataStructure>();
    //int auxRenumber = regions.size();
    List<Face> mergeList = new ArrayList<Face>();
    mergeList.add(f);
    Iterator<Integer> fMapIdIterator = fMapId.iterator();
    while (fMapIdIterator.hasNext()) {
      Integer mapId = (Integer) fMapIdIterator.next();
      for (Face face : regions.get(mapId)) {
        mergeList.add(face);
      }
      regions.remove(mapId);
      ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getMeshfreeHE().remove(mapId);
    }
    
    if (regions.size() == 0) {
      regions.put(1, mergeList);
    } else {
      int auxNewId = 1;
      newRegions = (HashMap<Integer, List<Face>>) regions.clone();
      newHeds = (HashMap<Integer, HalfEdgeDataStructure>) ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getMeshfreeHE().clone();
      regions.clear();
      ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getMeshfreeHE().clear();
      Set<Integer> keyList = newRegions.keySet();
      Iterator<Integer> keyListIterator = keyList.iterator();
      while (keyListIterator.hasNext()) {
        Integer key = (Integer) keyListIterator.next();
        regions.put(auxNewId, newRegions.get(key));
        ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getMeshfreeHE().put(String.valueOf(auxNewId), newHeds.get(key));
        auxNewId ++;
      }
      regions.put(auxNewId, mergeList);
    }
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
      numFaces += this.regions.get(key - 1).size();
    }
    this.createMeshfreeHalfedgeDataStructure(key, vertexList, edgeBoundaryList, numFaces);

    // face attibutes
    this.faceAttributes(key, replacedFaceList);
    
    // create the meshfree integration domains
    this.createIntegrationDomains(key);
    
    // initializes the integration domains
    ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).initIntegrationDomains();
    
    // set the internal variables to meshfree domain
    //this.setInternalVariablesToMeshfreeDomains();
    
    // initializes the support domains of the model at each integration point, and find their support nodes
    ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).initSupportDomains();
    
    // evaluates the shape functions at each integration points.
    ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).computeShapeFunctions();
    //((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).init();
    
    this.setInternalVariablesToMeshfreeDomains();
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
    ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).add(node);
    node.incrementRecurrenceNumber();
    this.newNodesList.put(element.getLabel(), node);
  }
  
  
  /**
   * This method extrapolates the previous variables to nodes of elements. Currently, it is implemented only triangular element with one degeneration.
   * @param element element of the model that will be translate to meshfree region
   */
  private void extrapolateInternalVariablesToNodes(Element element) {
    if (element.getIncidence().size() == 3 && element.getDegenerations().size() == 1) {
      HashMap<Object, Object> pvs = element.getDegenerations().get(0).getRepresentation().getPreviousVariables();
      HashMap<Object, Object> previousVariables;
      for (int k = 0; k < element.getIncidence().size(); k++) {
        Node node = element.getIncidence().get(k).getNode();
        int recNumber = node.getRecurrenceNumber();
        previousVariables = new HashMap<Object, Object>();
        HashMap<String, Object> nvs = node.getNodeValues();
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
//  private void extrapolateInternalVariablesToNodes(Element element) {
//    HashMap<String, Object> nodeValues = new HashMap<String, Object>();
//    ArrayList<INaturalCoords> ncList = new ArrayList<INaturalCoords>(); 
//    ArrayList<Representation> representationList = new ArrayList<Representation>();
//    
//    // fill the auxiliary lists with representations and its natural coordinates
//    int i = 0;
//    for (Degeneration dg : element.getDegenerations()) {
//      ncList.add(i, dg.getRepresentation().getNaturalcoords());
//      representationList.add(i, dg.getRepresentation());
//      i++;
//    }
//
//    // fill the map of nodal values
//    ArrayList<Double> values;
//    if (representationList.get(0) != null) {
//      HashMap<Object, Object> pvs = representationList.get(0).getPreviousVariables();
//      Set<Object> pvsList = pvs.keySet();
//      for (Object pvKey : pvsList) {
//        Object pv = pvs.get(pvKey);
//        int j = 0;
//        if (pv instanceof Double) {
//          values = new ArrayList<Double>();
//          values.add(j, ((Double) pv).doubleValue());
//          for (int k = 1; k < representationList.size(); k++) {
//            j++;
//            values.add(j, ((Double) representationList.get(k).getPreviousVariables(pvKey.toString())).doubleValue());
//          }
//          nodeValues.put(pvKey.toString(), element.extrapolatesToNodes(ncList, values));
//        } else if (pv instanceof IVector) {
//          ArrayList<IVector> matrixValues = new ArrayList<IVector>();
//          for (int k = 0; k < ((IVector) pv).getSize(); k++) {
//            values = new ArrayList<Double>();
//            values.add(j, ((IVector) pv).getElement(k));
//            for (int r = 1; r < representationList.size(); r++) {
//              j++;
//              values.add(j, ((IVector) representationList.get(r).getPreviousVariables(pvKey.toString())).getElement(k));
//            }
//            matrixValues.add(k, element.extrapolatesToNodes(ncList, values));
//          }
//          nodeValues.put(pvKey.toString(), matrixValues);
//        } else if (pv instanceof IMatrix) {
//          int count = 0;
//          ArrayList<IVector> matrixValues = new ArrayList<IVector>();
//          for (int k = 0; k < ((IMatrix) pv).getNumCol(); k++) {
//            for (int l = 0; l < ((IMatrix) pv).getNumRow(); l++) {
//              values = new ArrayList<Double>();
//              values.add(j, ((IMatrix) pv).getElement(k, l));
//              for (int r = 1; r < representationList.size(); r++) {
//                j++;
//                values.add(j, ((IMatrix) representationList.get(r).getPreviousVariables(pvKey.toString())).getElement(k, l));
//              }
//              matrixValues.add(count, element.extrapolatesToNodes(ncList, values));
//              count ++;
//            }
//          }
//          nodeValues.put(pvKey.toString(), matrixValues);
//        } else if (pv instanceof Tensor) {
//          
//        } else {
//          nodeValues.put(pvKey.toString(), pv);
//        }
//      }
//    }
//    
//    // set previous variables to node
//    HashMap<Object, Object> previousVariables;
//    for (int k = 0; k < element.getIncidence().size(); k++) {
//      Node node = element.getIncidence().get(k).getNode();
//      previousVariables = new HashMap<Object, Object>();
//      Set<String> nvList = nodeValues.keySet();
//      for (String nvKey : nvList) {
//        Object nv = nodeValues.get(nvKey);
//        HashMap<String, Object> nvs = node.getNodeValues();
//        HashMap<Object, Object> aux = (HashMap<Object, Object>) nvs.get(Node.PREVIOUS_VARIABLE);
//        if (nv instanceof IVector) {
//          Double value = ((IVector) nv).getElement(k);
//          if (aux != null) {
//            int recNumber = node.getRecurrenceNumber();
//            double aux1 = ((Double) aux.get(nvKey)).doubleValue();
//            double aux2 = value.doubleValue();
//            Double newValue = (aux1 * (recNumber - 1) + aux2) / recNumber;
//            previousVariables.put(nvKey, newValue);
//          } else {
//            previousVariables.put(nvKey, value);
//          }
//        } else {
//          previousVariables.put(nvKey, nv);
//        }
//      }
//      node.setNodeValues(Node.PREVIOUS_VARIABLE, previousVariables);
//    }
//  }
  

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
    ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getMeshfreeHE().put(String.valueOf(key), delaunay.fillHalfEdge());
  }
  
  private void faceAttributes(Integer key, List<Face> fList) {
    //Iterator<Face> faceIterator = ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getDomainTopology().getFacesList().iterator();
    Iterator<Face> faceIterator = ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getMeshfreeHE().get(String.valueOf(key)).getFacesList().iterator(); 
    while (faceIterator.hasNext()) {
      Face face = (Face) faceIterator.next();
      Vertex centroid = ComputationalGeometry.barycentre(face.getVertices());
      for (int i = 0; i < fList.size(); i++) {
        Face replacedFace = fList.get(i);
        if (ComputationalGeometry.isPointInOrOnPolygon(centroid.getCoords(), replacedFace.faceToPolygon().getPointsList())) {
          face.setValues(replacedFace.getValues());
          break;
        }
      }
    }
  }
  
  /**
   * This method is responsible to create the integration domains.
   */
  private void createIntegrationDomains(Integer key) {
    ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getIntegrationDomainStrategy().setDomainDataStructure(((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getMeshfreeHE().get(String.valueOf(key)));
    ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getIntegrationDomainStrategy().setModel(((CoupledSmoothedPimMeshfreeFemModel) this.getModel()));
    ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getIntegrationDomainStrategy().generateIntegrationDomains();
  }
  
  /**
   * This method set the internal variables to meshfree domains.
   */
  private void setInternalVariablesToMeshfreeDomains() {
    for (IntegrationDomain intDomain : ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getIntegrationDomains()) {
      if (intDomain instanceof NodeBasedSmoothingDomain) {
        Node nodeModel = ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getNode((((NodeBasedSmoothingDomain) intDomain).getNode()).getLabel());
        ((NodeBasedSmoothingDomain) intDomain).setNode((MeshfreeNode) nodeModel);
        ((NodeBasedSmoothingDomain) intDomain).getDg().getRepresentation().setPreviousVariables((HashMap<Object, Object>) (((NodeBasedSmoothingDomain) intDomain).getNode()).getNodeValues().get(Node.PREVIOUS_VARIABLE));
//      } else if (intDomain instanceof EdgeBasedSmoothingDomain) {
//        
//        
//        Iterator<String> hedsKeysIterator = ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getMeshfreeHE().keySet().iterator();
//        Edge edgeModel = null;
//        while (hedsKeysIterator.hasNext() && edgeModel == null) {
//          String hedsKey = (String) hedsKeysIterator.next();
//          edgeModel = ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getMeshfreeHE().get(hedsKey).getEdge((((EdgeBasedSmoothingDomain) intDomain).getEdge()).getId());
//        }
//        ((EdgeBasedSmoothingDomain) intDomain).setEdge(edgeModel);
//        
//        
//      } else if (intDomain instanceof CellBasedSmoothingDomain) {
//        
      }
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
  
}
