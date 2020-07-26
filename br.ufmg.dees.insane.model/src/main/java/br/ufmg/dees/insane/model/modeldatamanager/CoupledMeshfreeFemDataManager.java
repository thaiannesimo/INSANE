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
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

public class CoupledMeshfreeFemDataManager extends ModelDataManager {
  
  private HashSet<Vertex> vertexList; // vertex list of meshfree region
  private LinkedList<Edge> edgeBoundaryList; // vertex list of meshfree region
  private HalfEdgeDataStructure boundaryHE;
  private HashMap<Integer, HalfEdgeDataStructure> meshfreeHE;

  public CoupledMeshfreeFemDataManager() {
    this.edgeBoundaryList = new LinkedList<Edge>();
    this.vertexList = new HashSet<Vertex>();
    this.meshfreeHE = new HashMap<Integer, HalfEdgeDataStructure>();
  }
  
  public CoupledMeshfreeFemDataManager(Model model) {
    this.setModel(model);
    this.edgeBoundaryList = new LinkedList<Edge>();
    this.vertexList = new HashSet<Vertex>();
    this.meshfreeHE = new HashMap<Integer, HalfEdgeDataStructure>();
  }
  
  @Override
  public void init() {
    // TODO Auto-generated method stub
  }
  
  public void determineRegions(ArrayList<Element> elem) {
    Iterator<Element> elemIterator = elem.iterator();
    HashMap<Integer, List<Face>> regions = new HashMap<Integer, List<Face>>();
    
    while (elemIterator.hasNext()) {
      Element element = (Element) elemIterator.next();
      LinkedList<IPoint3d> pList = new LinkedList<IPoint3d>();
      
      for (int i = 0; i < element.getIncidence().size(); i++) {
        pList.add(element.getIncidence().get(i).getNode().getPoint());
      }      
      
      // get the face of the element and set the attributes
      Face f = ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getFemHeds().getFace(element.getLabel());
      if (f == null) {
        f = this.findFaceByPoints(((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getFemHeds(), pList);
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
    }
  }
  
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
  
  
  private void mergeRegions(Face f, ArrayList<Integer> fMapId, HashMap<Integer, List<Face>> regions) {
    HashMap<Integer, List<Face>> newRegions = new HashMap<Integer, List<Face>>();
    int auxRenumber = regions.size();
    List<Face> mergeList = new ArrayList<Face>();
    mergeList.add(f);
    Iterator<Integer> fMapIdIterator = fMapId.iterator();
    while (fMapIdIterator.hasNext()) {
      Integer mapId = (Integer) fMapIdIterator.next();
      for (Face face : regions.get(mapId)) {
        mergeList.add(face);
      }
      regions.remove(mapId);
    }
    
    if (regions.size() == 0) {
      newRegions.put(1, mergeList);
    } else {
      int auxNewId = 1;
      for (int i = 1; i <= auxRenumber; i++) {
        if (!regions.get(i).isEmpty()) {
          newRegions.put(auxNewId, regions.get(i));
          auxNewId ++;
        }
      }
      newRegions.put(auxNewId, mergeList);
    }
  }
  
  
  public void modifyCoupledMeshfreeFemModel(ArrayList<Element> elem) {
    List<Face> replacedFaceList = new LinkedList<Face>();
    Iterator<Element> elemIterator = elem.iterator();
    while (elemIterator.hasNext()) {
      Element element = (Element) elemIterator.next();
      LinkedList<IPoint3d> pList = new LinkedList<IPoint3d>();
      
      for (int i = 0; i < element.getIncidence().size(); i++) {
        pList.add(element.getIncidence().get(i).getNode().getPoint());
      }      
      
      // get the face of the element and set the attributes
      Face f = ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getFemHeds().getFace(element.getLabel());
      if (f == null) {
        f = this.findFaceByPoints(((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getFemHeds(), pList);
      } 
      
      HashMap<String, Object> fAttributes = new HashMap<String, Object>();
      fAttributes.put("AnalysisModel", element.getAnalysisModel());
      fAttributes.put("ConstituiveModel", element.getConstitutiveModel());
      fAttributes.put("Degeneration", element.getDegenerations().get(0));
      f.setValues(fAttributes);      
      replacedFaceList.add(f);
      
      for (Vertex vertex : f.getVertices()) {
        this.vertexList.add(vertex);
      }
      
      this.findEdgeBoundaryMeshfreeRegion(f);
     
//      this.getModel().getElementsList().remove(element);
    }
    
    // create the meshfree heds
    this.createMeshfreeHalfedgeDataStructure();

    // face attibutes
    this.faceAttributes(replacedFaceList);
    
    // create the meshfree integration domains
    this.createIntegrationDomains();
    
  }

  /**
   * Finds the face through the coordinates of its vertices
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
   * This method creates the meshfree half-edge data structure 
   */
  public void createMeshfreeHalfedgeDataStructure() {
    // Construct the half-edge data structure for the boundary
    this.boundaryHE = new HalfEdgeDataStructure();
    double largerBoundaryLength = largerBoundaryLength();
    ConstructFace cf = new ConstructFace(this.boundaryHE);
    cf.addFaceByEdges(this.edgeBoundaryList);
    Boundary boundary = new Boundary(this.boundaryHE);
    boundary.divideBoundary(largerBoundaryLength);
    double tol = largerBoundaryLength * 0.000000001;
    ConstrainedDelaunay delaunay = new ConstrainedDelaunay(new LinkedList<Vertex>(this.vertexList));
    delaunay.setTolerance(tol);
    delaunay.compute();
    
    // Construct the half-edge data structure with all vertex
    delaunay.applyBoundaryRestrictions(boundary);
    ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).setDomainTopology(delaunay.fillHalfEdge());
  }
  
  private void faceAttributes(List<Face> fList) {
    Iterator<Face> faceIterator = ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getDomainTopology().getFacesList().iterator();
    while (faceIterator.hasNext()) {
      Face face = (Face) faceIterator.next();
      Vertex centroid = ComputationalGeometry.barycentre(face.getVertices());
      for (int i = 0; i < fList.size(); i++) {
        Face replacedFace = fList.get(i);
        if (ComputationalGeometry.isPointInPolygon(centroid.getCoords(), replacedFace.faceToPolygon().getPointsList())) {
          face.setValues(replacedFace.getValues());
          break;
        }
      }
    }
  }
  
  /**
   * This method is responsible to create the integration domains
   */
  public void createIntegrationDomains() {
    ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getIntegrationDomainStrategy().setDomainDataStructure(((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getDomainTopology());
    ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getIntegrationDomainStrategy().setModel(((CoupledSmoothedPimMeshfreeFemModel) this.getModel()));
    ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getIntegrationDomainStrategy().generateIntegrationDomains();
  }
  
  /**
   * Find the edges located in the boundary of the meshfree region and fill the edge boundary list  
   * @param face for checking
   */
  public void findEdgeBoundaryMeshfreeRegion(Face face) {
    Iterator<Loop> loopList = face.getLoopList().iterator();
    while (loopList.hasNext()) {
      Loop loop = (Loop) loopList.next();
      Iterator<HalfEdge> heList = loop.getHalfEdgeList().iterator();
      while (heList.hasNext()) {
        HalfEdge halfEdge = (HalfEdge) heList.next();
        if (!this.isInternalEdge(halfEdge.getEdge())) {
          this.edgeBoundaryList.add(halfEdge.getEdge());
        } 
      }
    }
  }

  /**
   * Check if the edge is inside the domain and remove it from the edge boundary list
   * @param e Edge for checking
   * @return boolean
   */
  private boolean isInternalEdge(Edge e) {
    boolean isInternalEdge = false;
    Iterator<Edge> edgeList = this.edgeBoundaryList.iterator();
    while (edgeList.hasNext() && !isInternalEdge) {
      Edge edge = (Edge) edgeList.next();
//      isInternalEdge = edge.getVEnd().getId().equals(e.getVEnd().getId()) && edge.getVStart().getId().equals(e.getVStart().getId())
//          || edge.getVStart().getId().equals(e.getVEnd().getId()) && edge.getVEnd().getId().equals(e.getVStart().getId());
      isInternalEdge = edge.isSimilarTo(e);
      if (isInternalEdge) {
        this.edgeBoundaryList.remove(edge);
      }
    }
    return isInternalEdge;
  }

  /**
   * Get the edge boundary list
   * @return LinkedList edge boundary list
   */
  public LinkedList<Edge> getEdgeBoundaryList() {
    return edgeBoundaryList;
  }

  /**
   * Set the edge boundary list
   * @param edgeBoundaryList list of edge in the boundary
   */
  public void setEdgeBoundaryList(LinkedList<Edge> edgeBoundaryList) {
    this.edgeBoundaryList = edgeBoundaryList;
  }
  
  /**
   * Calculates the larger boundary length
   * @return double larger boundary length
   */
  private double largerBoundaryLength() {
    double lbl = 0.0;
    for (Edge edge : this.edgeBoundaryList) {
      double edgeLength = edge.getLength();
      if (lbl < edgeLength) {
       lbl = edgeLength;
      }
    }
    return lbl;
  }
}
