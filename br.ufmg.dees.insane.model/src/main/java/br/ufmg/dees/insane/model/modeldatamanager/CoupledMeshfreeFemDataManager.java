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
import br.ufmg.dees.insane.model.datamodel.DataModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;

public class CoupledMeshfreeFemDataManager extends ModelDataManager {
  
  private HashSet<Vertex> vertexList; // vertex list of meshfree region
  private LinkedList<Edge> edgeBoundaryList; // vertex list of meshfree region
  private HalfEdgeDataStructure heTest;
  private HalfEdgeDataStructure boundaryHE;
  private DataModel dataModel;

  public CoupledMeshfreeFemDataManager() {
    this.edgeBoundaryList = new LinkedList<Edge>();
    this.vertexList = new HashSet<Vertex>();
    this.heTest = new HalfEdgeDataStructure();
    this.dataModel = new DataModel();
  }
  
  public CoupledMeshfreeFemDataManager(Model model) {
    this.setModel(model);
    this.edgeBoundaryList = new LinkedList<Edge>();
    this.vertexList = new HashSet<Vertex>();
    this.dataModel = new DataModel();
  }
  
  @Override
  public void init() {
    // TODO Auto-generated method stub
    
  }
  
  public void modifyCoupledMeshfreeFemModel(ArrayList<Element> elem) {
    
    Iterator<Element> elemIterator = elem.iterator();
    while (elemIterator.hasNext()) {
      Element element = (Element) elemIterator.next();
      
      // get the face of the element
      Face f = ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getFemHeds().getFace(element.getLabel());

      for (Vertex vertex : f.getVertices()) {
        this.vertexList.add(vertex);
      }
      
      this.findEdgeBoundaryMeshfreeRegion(f);
     
//      this.getModel().getElementsList().remove(element);
    }
    
    // create the meshfree heds
    this.createMeshfreeHalfedgeDataStructure();
    
    // start the data model to create the smoothed domains
    this.dataModel.getIntegrationDomainsStrategy().setDomainDataStructure(((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getDomainTopology());
    this.dataModel.getIntegrationDomainsStrategy().setModel(((CoupledSmoothedPimMeshfreeFemModel) this.getModel()));
    this.dataModel.getIntegrationDomainsStrategy().generateIntegrationDomains();
    
  }
  
  /**
   * This method creates the meshfree half-edge data structure 
   */
  public void createMeshfreeHalfedgeDataStructure() {
    // Construct the half-edge data structure for the boundary
    this.boundaryHE = new HalfEdgeDataStructure();
    double averageBoundaryLength = averageBoundaryLength();
    ConstructFace cf = new ConstructFace(this.boundaryHE);
    cf.addFaceByEdges(this.edgeBoundaryList);
    Boundary boundary = new Boundary(this.boundaryHE);
    boundary.divideBoundary(averageBoundaryLength);
    double tol = averageBoundaryLength * 0.000000001;
    ConstrainedDelaunay delaunay = new ConstrainedDelaunay(new LinkedList<Vertex>(this.vertexList));
    delaunay.setTolerance(tol);
    delaunay.compute();
    
    // Construct the half-edge data structure with all vertex
    delaunay.applyBoundaryRestrictions(boundary);
    this.heTest = delaunay.fillHalfEdge(); // **************** remover esta linha e descomentar a debaixo *****************
    //((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).setDomainTopology(delaunay.fillHalfEdge());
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
    
    // ************************** Remover daqui até *****************************
    for (Vertex vertex : face.getVertices()) {
      this.vertexList.add(vertex);
    }
    this.createMeshfreeHalfedgeDataStructure();
    // ************************** aqui após os testes ***************************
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
   * Calculates the avarege boundary length
   * @return double average boundary length
   */
  private double averageBoundaryLength() {
    double abl = 0.0;
    for (Edge edge : this.edgeBoundaryList) {
      abl = abl + edge.getLength();
    }
    return abl/this.edgeBoundaryList.size();
  }
}
