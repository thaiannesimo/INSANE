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

package br.ufmg.dees.insane.geometry.surface3d;

import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;

/**
 * A class that defines a 3D surface geometry. A 3D surface is defined by a set of planar facets. 
 * A facet is defined by a set of straight facet edges and a straight facet edge is defined by a set of vertices.
 * This class deals only with triangular facets, composed by 3 vertices in a CCW (counterclockwise) orientation. 
 * @author Kelson Wolff & Roque Pitangueira
 * @since October, 2017
 *
 */
public class Surface3d {
  /**
   * The label of this 3D surface.
   */
  private String label;
  
  /**
   * The list of planar facets that belongs to this 3D surface.
   */
  private List<Facet> myFacets;
  
  /**
   * The list of vertices that belongs to this 3D surface.
   */
  private List<Vertex> myVertices;
  
  /**
   * The list of straight facet edges that belongs to the tip of this 3D surface.
   */
  private List<FacetEdge> myTip;
  
  /**
   * The reference vertex picked from the previous crack tip of this 3D surface.
   */
  private Vertex referenceVertexFromPreviousTip;
  
  /**
   * The global normal vector applied as a reference to this surface for cohesive crack computation.
   */
  private IVector globalSurfaceNormalVector;
  
  /**
   * The global normal vector applied as a reference to this surface for cohesive crack computation.
   */
  private IVector globalSurfaceConormalVector;

  /**
   * The default constructor of the Surface3d class.
   */
  public Surface3d() {
    this.myFacets = new ArrayList<Facet>();
    this.myVertices = new ArrayList<Vertex>();
    this.myTip = new ArrayList<FacetEdge>();
    this.referenceVertexFromPreviousTip = new Vertex();
  }

  /**
   * Returns the label of this 3D surface.
   * @return the label
   */
  public String getLabel() {
    return label;
  }

  /**
   * Sets the label of this 3D surface.
   * @param label the label to set
   */
  public void setLabel(String label) {
    this.label = label;
  }

  /**
   * Returns list of planar facets that belongs to this 3D surface.
   * @return the myFacets
   */
  public List<Facet> getMyFacets() {
    return this.myFacets;
  }

  /**
   * Sets the list of planar facets that belongs to this 3D surface.
   * @param myFacets the myFacets to set
   */
  public void setMyFacets(List<Facet> myFacets) {
    this.myFacets = myFacets;
  }
  
  /**
   * Adds a facet to the list of planar facets that belongs to this 3D surface.
   * @param facet The facet to add.
   */
  public void addFacet(Facet facet) {
    this.myFacets.add(facet);
  }
  
  /**
   * If the provided facet belongs to the list of facets of this Surface3d, removes the provided facet from the list of facets.
   * @param facet the provided facet to remove
   */
  public void removeFacet(Facet facet) {
    if (this.myFacets.contains(facet)) {
      this.myFacets.remove(facet);
    }
  }

  /**
   * Returns the list of vertices that belongs to this 3D surface.
   * @return the myVertices
   */
  public List<Vertex> getMyVertices() {
    return myVertices;
  }

  /**
   * Sets the list of vertices that belongs to this 3D surface.
   * @param myVertices the myVertices to set
   */
  public void setMyVertices(List<Vertex> myVertices) {
    this.myVertices = myVertices;
  }
  
  /**
   * Adds a vertex to the list of vertices that belongs to this 3D surface.
   * @param vertex The vertex to add.
   */
  public void addVertex(Vertex vertex) {
    vertex.setMySurface(this);
    this.myVertices.add(vertex);
  }

  /**
   * Returns the list of straight facet edges that belongs to the tip of this 3D surface.
   * @return the myTip
   */
  public List<FacetEdge> getMyTip() {
    return myTip;
  }

  /**
   * Sets the list of straight facet edges that belongs to the tip of this 3D surface.
   * @param myTip the myTip to set
   */
  public void setMyTip(List<FacetEdge> myTip) {
    this.myTip = myTip;
  }
  
  /**
   * Returns the list of facet edges that belongs to this 3D surface.
   * @return the list of facet edges that belongs to this 3D surface.
   */
  public List<FacetEdge> getMyFacetEdges() {
    List<FacetEdge> myFacetEdges = new ArrayList<FacetEdge>();
    ListIterator<Facet> myFacets = this.myFacets.listIterator();
    while (myFacets.hasNext()) {
      Facet facet = myFacets.next();
      ListIterator<FacetEdge> facetEdges = facet.getMyEdges().listIterator();
      while (facetEdges.hasNext()) {
        FacetEdge facetEdge = facetEdges.next();
        if (!myFacetEdges.contains(facetEdge)) {
          myFacetEdges.add(facetEdge);
        }
      }
    }
    return myFacetEdges;
  }

  /**
   * Adds a facet edge to the list of straight facet edges that belongs to the tip of this 3D surface.
   * @param edge The facet edge to add.
   */
  public void addFacetEdgeToMyTip(FacetEdge edge) {
    this.myTip.add(edge);
  }
  
  /**
   * Computes the normal vectors for each vertex
   * belonging to the provided list of vertices.
   * @param vertices The provided list of vertices.
   */
  public void computeWeightedAveragingNormalVectors(List<Vertex> vertices) {
    ListIterator<Vertex> tipVertices = vertices.listIterator();
    while (tipVertices.hasNext()) {
      IVector dj = new IVector(3);
      dj.zero();
      double sumAreas = 0;
      Vertex vtx = tipVertices.next();
      ListIterator<Facet> facetsConnectedToVtx = vtx.getFacetsIbelongTo().listIterator();
      while (facetsConnectedToVtx.hasNext()) {
        Facet connectFacet =  facetsConnectedToVtx.next();
        double wi = connectFacet.getMyArea();
        IVector ni = connectFacet.getNormalVector();
        IVector aux = ni.scale2(wi);
        dj.add(aux);
        sumAreas = sumAreas + wi;
      }
      dj.scale(sumAreas);
      IVector nj = dj.scale2(1.0 / dj.norm());
      if (nj.dot(this.globalSurfaceNormalVector) < 0) {
        nj.negate();
      }
      vtx.setNormalVector(nj);
    }
  }
  
  /**
   * Computes the normal vectors for each vertex
   * belonging to the provided list of vertices.
   * @param vertices the provided list of vertices.
   */
  public void computeOffsetQuadricNormalVectors(List<Vertex> vertices) {
    ListIterator<Vertex> tipVertices = vertices.listIterator();
    while (tipVertices.hasNext()) {
      Vertex vtx = tipVertices.next();
      IMatrix matrixA = this.getMatrixA(vtx);
      IVector vectorB = this.getVectorB(vtx);
      IVector dj = new IVector(3); 
      Map<List<Double>, List<IVector>> eigenA = this.getEigenValuesOfMatrixANotSorted(matrixA);
      Iterator<List<Double>> lambdasList = eigenA.keySet().iterator();
      while (lambdasList.hasNext()) {
        List<Double> lambdas = lambdasList.next();
        List<IVector> eis = eigenA.get(lambdas);
        dj = this.getVectorD(lambdas, eis, vectorB);
      }
      IVector nj = dj.scale2(1.0 / dj.norm());
      
      if (nj.dot(this.globalSurfaceNormalVector) < 0) {
        nj.negate();
      }
      
      vtx.setNormalVector(nj);
    }
  }
  
  /**
   * Computes the tangent vectors for each vertex
   * belonging to the provided list of vertices.
   * @param vertices The provided list of vertices.
   */
  public void computeTangentVectors(List<Vertex> vertices) {
    ListIterator<Vertex> verticesIt = vertices.listIterator();
    while (verticesIt.hasNext()) {
      Vertex vtx = verticesIt.next();
      List<FacetEdge> vtxTipEdges = new ArrayList<FacetEdge>();
      List<FacetEdge> vtxNonTipEdges = new ArrayList<FacetEdge>();
      if (vtx.isTipVertex()) {
        ListIterator<Facet> facets = vtx.getFacetsIbelongTo().listIterator();
        while (facets.hasNext()) {
          Facet facet = facets.next();
          ListIterator<FacetEdge> edges = facet.getMyEdges().listIterator();
          while (edges.hasNext()) {
            FacetEdge edge = edges.next();
            int countTipVertices = 0;
            ListIterator<Vertex> verticesList = edge.getMyVertices().listIterator();
            while (verticesList.hasNext()) {
              Vertex vertex = verticesList.next();
              if (vertex.isTipVertex()) {
                countTipVertices++;
              }
            }
            if (countTipVertices == edge.getMyVertices().size()) {
              edge.setTipFacetEdge(true);
              vtxTipEdges.add(edge);
            }
          }
        }
      } else {
        ListIterator<Facet> facets = vtx.getFacetsIbelongTo().listIterator();
        while (facets.hasNext()) {
          Facet facet = facets.next();
          ListIterator<FacetEdge> edges = facet.getMyEdges().listIterator();
          while (edges.hasNext()) {
            FacetEdge edge = edges.next();
            ListIterator<Vertex> verticesList = edge.getMyVertices().listIterator();
            while (verticesList.hasNext()) {
              Vertex vertex = verticesList.next();
              if (vertex.getLabel() == vtx.getLabel() && !vtxNonTipEdges.contains(edge)) {
                vtxNonTipEdges.add(edge);
              }
            }
          }
        }
      }
      
      IVector nj = vtx.getNormalVector();
      IMatrix njT = nj.toMatrix().transpose3();
      IMatrix identity = new IMatrix(3, 3);
      identity.setIdentity();
      IMatrix outerProduct = nj.toMatrix().mul2(njT);
      IMatrix pj = identity.sub2(outerProduct);
      
      IVector t0 = null;
      if (!vtxTipEdges.isEmpty()) {
        if (vtxTipEdges.size() == 1) {
          t0 = vtxTipEdges.get(0).toVector();
        } else if (vtxTipEdges.size() >= 2) {
          IVector vj0 = vtxTipEdges.get(0).toVector();
          IVector vj1 = vtxTipEdges.get(1).toVector();
          t0 = vj0.add2(vj1);
        } 
        IVector t1 = pj.mul(t0);
        IVector tj = t1.scale2(-1.0 / t1.norm());
        vtx.setTangentVector(tj);
      }
      
      if (!vtxNonTipEdges.isEmpty()) {
        if (vtxNonTipEdges.size() == 1) {
          t0 = vtxNonTipEdges.get(0).toVector();
        } else if (vtxNonTipEdges.size() >= 2) {
          IVector vj0 = vtxNonTipEdges.get(0).toVector();
          IVector vj1 = vtxNonTipEdges.get(1).toVector();
          t0 = vj0.add2(vj1);
        } 
        IVector t1 = pj.mul(t0);
        IVector tj = t1.scale2(-1.0 / t1.norm());
        vtx.setTangentVector(tj);
      }
    }
  }
  
  /**
   * Computes the conormal vectors for each vertex
   * belonging to the provided list of vertices.
   * @param vertices The provided list of vertices.
   */
  public void computeConormalVectors(List<Vertex> vertices) {
    ListIterator<Vertex> tipVertices = vertices.listIterator();
    while (tipVertices.hasNext()) {
      Vertex vtx = tipVertices.next();
      IVector nj = vtx.getNormalVector();
      IVector tj = vtx.getTangentVector();
      IVector bj = nj.cross(tj);
      if (bj.dot(this.globalSurfaceConormalVector) < 0) {
        bj.negate();
        tj.negate();
        vtx.setTangentVector(tj);
      }
      vtx.setConormalVector(bj);
    }
  }
  
  private IMatrix getMatrixA(Vertex vtx) {
    IMatrix matrixA = new IMatrix(3, 3);
    matrixA.setZero();
    ListIterator<Facet> facetsConnectedToVtx = vtx.getFacetsIbelongTo().listIterator();
    while (facetsConnectedToVtx.hasNext()) {
      Facet connectFacet =  facetsConnectedToVtx.next();
      double wi = connectFacet.getMyArea();
      IVector ni = connectFacet.getNormalVector();
      IVector wini = ni.scale2(wi);
      IMatrix aux = wini.dyadic(ni);
      matrixA.add(matrixA, aux);
    }
    return matrixA;
  }
  
  private IVector getVectorB(Vertex vtx) {
    IVector vectorB = new IVector(3);
    vectorB.zero();
    ListIterator<Facet> facetsConnectedToVtx = vtx.getFacetsIbelongTo().listIterator();
    while (facetsConnectedToVtx.hasNext()) {
      Facet connectFacet =  facetsConnectedToVtx.next();
      double wi = connectFacet.getMyArea();
      IVector ni = connectFacet.getNormalVector();
      double di = -1.0 ;
      IVector aux = ni.scale2(wi * di);
      vectorB.add(aux); 
    }
    return vectorB;
  }
  
  private Map<List<Double>, List<IVector>> getEigenValuesOfMatrixA(IMatrix matrixA) {
    Map<Double, IVector> eigen = new HashMap<Double, IVector>();
    List<Double> eValues = new ArrayList<Double>();
    List<IVector> eVectors = new ArrayList<IVector>();
    IEigenvalueDecomposition eigenValues = new IEigenvalueDecomposition(matrixA);
    IMatrix eigenValuesOfMatrixA = eigenValues.getD();
    IMatrix eigenVectorsOfMatrixA = eigenValues.getV();
    for (int i = 0; i < eigenValuesOfMatrixA.getNumRow(); i++) {
      double lambdai = eigenValuesOfMatrixA.getElement(i, i);
      eValues.add(lambdai);
      IVector ei = eigenVectorsOfMatrixA.getColumn(i);
      eVectors.add(ei);
      eigen.put(lambdai, ei);
    }
    
    double maxVal = Double.MIN_VALUE;
    List<Double> eValuesDecreasing = new ArrayList<Double>();
    for (int i = 0; i < 3; i++) {
      for (int j = 0; j < eValues.size(); j++) {
        double eVal = eValues.get(j);
        if (eVal > maxVal) {
          maxVal = eVal;
        }
      }
      eValuesDecreasing.add(maxVal);
      eValues.remove(maxVal);
      maxVal = Double.MIN_VALUE;
    }
    
    Map<List<Double>, List<IVector>> eigenDecreasing = new LinkedHashMap<List<Double>, List<IVector>>();
    List<IVector> eVectorsDecreasing = new ArrayList<IVector>();
    ListIterator<Double> eValuesList = eValuesDecreasing.listIterator();
    while (eValuesList.hasNext()) {
      double lambda = eValuesList.next();
      IVector e = eigen.get(lambda);
      eVectorsDecreasing.add(e);
    }
    eigenDecreasing.put(eValuesDecreasing, eVectorsDecreasing);
    return eigenDecreasing;
  }
  
  private Map<List<Double>, List<IVector>> getEigenValuesOfMatrixASorted(IMatrix matrixA) {
    Map<Double, IVector> eigen = new HashMap<Double, IVector>();
    List<Double> eValues = new ArrayList<Double>();
    List<IVector> eVectors = new ArrayList<IVector>();
    IEigenvalueDecomposition eigenValues = new IEigenvalueDecomposition(matrixA);
    IMatrix eigenValuesOfMatrixA = eigenValues.getD();
    IMatrix eigenVectorsOfMatrixA = eigenValues.getV();
    for (int i = 0; i < eigenValuesOfMatrixA.getNumRow(); i++) {
      double lambdai = eigenValuesOfMatrixA.getElement(i, i);
      eValues.add(lambdai);
      IVector ei = eigenVectorsOfMatrixA.getColumn(i);
      eVectors.add(ei);
      eigen.put(lambdai, ei);
    }
    Collections.sort(eValues);
    Collections.reverse(eValues);
    Map<List<Double>, List<IVector>> eigenDecreasing = new LinkedHashMap<List<Double>, List<IVector>>();
    List<IVector> eVectorsDecreasing = new ArrayList<IVector>();
    ListIterator<Double> eValuesList = eValues.listIterator();
    while (eValuesList.hasNext()) {
      double lambda = eValuesList.next();
      IVector e = eigen.get(lambda);
      eVectorsDecreasing.add(e);
    }
    eigenDecreasing.put(eValues, eVectorsDecreasing);
    return eigenDecreasing;
  }
  
  private Map<List<Double>, List<IVector>> getEigenValuesOfMatrixANotSorted(IMatrix matrixA) {
    Map<Double, IVector> eigen = new HashMap<Double, IVector>();
    List<Double> eValues = new ArrayList<Double>();
    List<IVector> eVectors = new ArrayList<IVector>();
    IEigenvalueDecomposition eigenValues = new IEigenvalueDecomposition(matrixA);
    IMatrix eigenValuesOfMatrixA = eigenValues.getD();
    IMatrix eigenVectorsOfMatrixA = eigenValues.getV();
    for (int i = 0; i < eigenValuesOfMatrixA.getNumRow(); i++) {
      double lambdai = eigenValuesOfMatrixA.getElement(i, i);
      eValues.add(lambdai);
      IVector ei = eigenVectorsOfMatrixA.getColumn(i);
      eVectors.add(ei);
      eigen.put(lambdai, ei);
    }
    Map<List<Double>, List<IVector>> eigenMap = new LinkedHashMap<List<Double>, List<IVector>>();
    eigenMap.put(eValues, eVectors);
    return eigenMap;
  }
  
  private IVector getVectorD(List<Double> lambdas, List<IVector> eis, IVector vectorB) {
    List<Double> eValues = new ArrayList<Double>();
    eValues.addAll(lambdas);
    double maxVal = Double.MIN_VALUE;
    List<Double> lambdasDecreasing = new ArrayList<Double>();
    for (int i = 0; i < 3; i++) {
      for (int j = 0; j < eValues.size(); j++) {
        double eVal = eValues.get(j);
        if (eVal > maxVal) {
          maxVal = eVal;
        }
      }
      lambdasDecreasing.add(maxVal);
      eValues.remove(maxVal);
      maxVal = Double.MIN_VALUE;
    }
    IVector dj = new IVector(3);
    dj.zero();
    double lambda1 = lambdasDecreasing.get(0);
    double epsilon = 0.003;
    int index = 0;
    ListIterator<Double> lambdasList = lambdas.listIterator();
    while (lambdasList.hasNext()) {
      double lambdai = lambdasList.next();
      IVector ei = eis.get(index);
      if (Math.abs(lambdai) > (Math.abs(epsilon * lambda1))) {
        IVector aux = ei.scale2(-1.0 * ((ei.dot(vectorB)) / (lambdai))); 
        dj.add(aux);
      }
      index++;
    }
    return dj;
  }
  
  /**
   * Clears all the fields of this Surface3d instance.
   */
  public void clearAll() {
    this.myFacets.clear();
    this.myVertices.clear();
    this.myTip.clear();
  }
  
  /**
   * Finds the edges and facets that are located at the boundaries of this 3D surface.
   */
  public void setMyBoundaries() {
    ListIterator<Facet> facets = this.myFacets.listIterator();
    while (facets.hasNext()) {
      Facet facet = facets.next();
      facet.setBoundaryFacet(false);
      ListIterator<FacetEdge> edges = facet.getMyEdges().listIterator();
      while (edges.hasNext()) {
        FacetEdge edge = edges.next();
        int numberOfNeighborsThatContainsBothEdgeVertices = 0;
        ListIterator<Facet> neighbors = facet.getMyNeighbors().listIterator();
        while (neighbors.hasNext()) {
          Facet neighbor = neighbors.next();
          List<Vertex> edgeVertices = edge.getMyVertices();
          List<Vertex> neighborVertices = neighbor.getMyVertices();
          if (neighborVertices.containsAll(edgeVertices)) {
            numberOfNeighborsThatContainsBothEdgeVertices++;
          }
        }
        if (numberOfNeighborsThatContainsBothEdgeVertices == 1) {
          edge.setBoundaryFacetEdge(false);
        } else if (numberOfNeighborsThatContainsBothEdgeVertices == 0) {
          edge.setBoundaryFacetEdge(true);
          facet.setBoundaryFacet(true);
        }
      }
    }
  }

  /**
   * Return the reference vertex from previous tip.
   * @return the referenceVertexFromPreviousTip
   */
  public Vertex getReferenceVertexFromPreviousTip() {
    return referenceVertexFromPreviousTip;
  }

  /**
   * Set the reference vertex from previous tip.
   * @param referenceVertexFromPreviousTip the referenceVertexFromPreviousTip to set
   */
  public void setReferenceVertexFromPreviousTip(Vertex referenceVertexFromPreviousTip) {
    this.referenceVertexFromPreviousTip = referenceVertexFromPreviousTip;
  }

  /**
   * Return the global normal vector applied as a reference to this surface for cohesive crack computation.
   * @return the globalSurfaceNormalVector
   */
  public IVector getGlobalSurfaceNormalVector() {
    return globalSurfaceNormalVector;
  }

  /**
   * Set the global normal vector applied as a reference to this surface for cohesive crack computation.
   * @param globalSurfaceNormalVector the globalSurfaceNormalVector to set
   */
  public void setGlobalSurfaceNormalVector(IVector globalSurfaceNormalVector) {
    this.globalSurfaceNormalVector = globalSurfaceNormalVector;
  }

  /**
   * Return the global conormal vector applied as a reference to this surface for cohesive crack computation.
   * @return the globalSurfaceConormalVector
   */
  public IVector getGlobalSurfaceConormalVector() {
    return globalSurfaceConormalVector;
  }

  /**
   * Set the global conormal vector applied as a reference to this surface for cohesive crack computation.
   * @param globalSurfaceConormalVector the globalSurfaceConormalVector to set
   */
  public void setGlobalSurfaceConormalVector(IVector globalSurfaceConormalVector) {
    this.globalSurfaceConormalVector = globalSurfaceConormalVector;
  }
  
}
