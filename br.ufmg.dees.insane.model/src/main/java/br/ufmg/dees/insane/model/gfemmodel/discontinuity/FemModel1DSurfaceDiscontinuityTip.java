package br.ufmg.dees.insane.model.gfemmodel.discontinuity;

import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;

import br.ufmg.dees.insane.geometry.surface3d.FacetEdge;
import br.ufmg.dees.insane.geometry.surface3d.Vertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class representing a one dimensional finite element model for surface discontinuity crack tip computations.
 * This class represents a FEM model for 1D beam with flexural stiffness D on an elastic foundation of stiffness ks and is
 * used for crack propagation computations for an instance of class SurfaceDiscontinuityByGfem.
 * @author Kelson Wolff & Roque Pitangueira
 * @since April 2018
 */
public class FemModel1DSurfaceDiscontinuityTip {
  private List<FemModel1DElement> elements;
  private List<FemModel1DNode> nodes;
  private double initialBeta;
  
  public FemModel1DSurfaceDiscontinuityTip(double initialBeta) {
    super();
    this.elements = new ArrayList<FemModel1DElement>();
    this.nodes = new ArrayList<FemModel1DNode>();
    this.initialBeta = initialBeta;
  }
  
  /**
   * Initializes the parameters of the class FemModel1DSurfaceDiscontinuityTip
   * @param tipEdges the list of edges located at the tip of the surface discontinuity
   * @param tipVertices the list of vertices located at the tip of the surface discontinuity
   */
  public void init(List<FacetEdge> tipEdges, List<Vertex> tipVertices) {
    /*List<FacetEdge> unorderedEdges = new ArrayList<FacetEdge>();
    unorderedEdges.addAll(tipEdges);
    List<FacetEdge> orderedEdges = new ArrayList<FacetEdge>(tipEdges.size());
    List<Vertex> orderedVertices = new ArrayList<Vertex>();
    if (!tipEdges.isEmpty() && tipEdges.size() == 1) {
      Vertex refVtx = new Vertex();
      refVtx.setCoords(new IPoint3d(0.0, 0.0, 0.0));
      //orderedEdges.addAll(tipEdges);
      ListIterator<FacetEdge> unordEdges = unorderedEdges.listIterator();
      while (unordEdges.hasNext()) {
        FacetEdge tipEdge = unordEdges.next();
        List<Vertex> unorderedVertices = tipEdge.getMyVertices();
        Vertex nextVertex = null;
        double minorDist = Double.MAX_VALUE;
        while (unorderedVertices.size() > 0) {
          List<Vertex> unorderedVerticesCopy = new ArrayList<Vertex>();
          unorderedVerticesCopy.addAll(unorderedVertices);
          ListIterator<Vertex> unordVertices = unorderedVerticesCopy.listIterator();
          while (unordVertices.hasNext()) {
            Vertex unordVertex = unordVertices.next();
            if (refVtx.getCoords().distance(unordVertex.getCoords()) < minorDist) {
              minorDist = refVtx.getCoords().distance(unordVertex.getCoords());
              nextVertex = unordVertex;
            }
          }
          orderedVertices.add(nextVertex);
          unorderedVertices.remove(nextVertex);
          refVtx = nextVertex;
          minorDist = Double.MAX_VALUE;
        }
        if (tipEdge.getMyVertices().isEmpty()) {
          tipEdge.getMyVertices().addAll(orderedVertices);
        }
      }
    } else if (!tipEdges.isEmpty() && tipEdges.size() > 1) {
      ListIterator<FacetEdge> unordEdges = unorderedEdges.listIterator();
      while (unordEdges.hasNext()) {
        FacetEdge tipEdge = unordEdges.next();
        List<Vertex> verticesTipEdge = tipEdge.getMyVertices();
        if (verticesTipEdge.size() == 3) {
          Vertex v0 = verticesTipEdge.get(0);
          Vertex v1 = verticesTipEdge.get(1);
          Vertex v2 = verticesTipEdge.get(2);
          if (v0.getLabel() == 9999900 || v1.getLabel() == 9999900 || v2.getLabel() == 9999900) {
            if (v2.isOnBoundary()) {
              if (v0.isOutsideBoundaries()) {
                orderedVertices.add(v0);
                orderedVertices.add(v2);
                orderedVertices.add(v1);
              } else {
                orderedVertices.add(v1);
                orderedVertices.add(v2);
                orderedVertices.add(v0);
              }
            } else if (v0.isOnBoundary()) {
              if (v1.isOutsideBoundaries()) {
                orderedVertices.add(v1);
                orderedVertices.add(v0);
                orderedVertices.add(v2);
              } else {
                orderedVertices.add(v2);
                orderedVertices.add(v0);
                orderedVertices.add(v1);
              }
            } else if (v1.isOnBoundary()) {
              if (v0.isOutsideBoundaries()) {
                orderedVertices.add(v0);
                orderedVertices.add(v1);
                orderedVertices.add(v2);
              } else {
                orderedVertices.add(v2);
                orderedVertices.add(v1);
                orderedVertices.add(v0);
              }
            }
            orderedEdges.add(0, tipEdge);
          } 
        }
      }
      unorderedEdges.removeAll(orderedEdges);
      Vertex currentConnectionVertex = orderedVertices.get(2);
      int countEdges = 1;
      while (unorderedEdges.size() > 1) {
        unordEdges = unorderedEdges.listIterator();
        while (unordEdges.hasNext()) {
          FacetEdge tipEdge = unordEdges.next();
          List<Vertex> verticesTipEdge = tipEdge.getMyVertices();
          if (verticesTipEdge.size() == 2) {
            Vertex v0 = verticesTipEdge.get(0);
            Vertex v1 = verticesTipEdge.get(1);
            if (v0.equals(currentConnectionVertex) || v1.equals(currentConnectionVertex)) {
              orderedEdges.add(countEdges, tipEdge);
              if (v0.equals(currentConnectionVertex)) {
                orderedVertices.add(v1);
                currentConnectionVertex = v1;
              } else if (v1.equals(currentConnectionVertex)) {
                orderedVertices.add(v0);
                currentConnectionVertex = v0;
              }
              countEdges++;
            }
          }
        }
        unorderedEdges.removeAll(orderedEdges);
      }
      unordEdges = unorderedEdges.listIterator();
      while (unordEdges.hasNext()) {
        FacetEdge tipEdge = unordEdges.next();
        List<Vertex> verticesTipEdge = tipEdge.getMyVertices();
        if (verticesTipEdge.size() == 3) {
          Vertex v0 = verticesTipEdge.get(0);
          Vertex v1 = verticesTipEdge.get(1);
          Vertex v2 = verticesTipEdge.get(2);
          if (v0.getLabel() == 9999901 || v1.getLabel() == 9999901 || v2.getLabel() == 9999901) {
            if (v2.isOnBoundary()) {
              if (v0.isOutsideBoundaries()) {
                orderedVertices.add(v2);
                orderedVertices.add(v0);
              } else {
                orderedVertices.add(v2);
                orderedVertices.add(v1);
              }
            } else if (v0.isOnBoundary()) {
              if (v1.isOutsideBoundaries()) {
                orderedVertices.add(v0);
                orderedVertices.add(v1);
              } else {
                orderedVertices.add(v0);
                orderedVertices.add(v2);
              }
            } else if (v1.isOnBoundary()) {
              if (v0.isOutsideBoundaries()) {
                orderedVertices.add(v1);
                orderedVertices.add(v0);
              } else {
                orderedVertices.add(v1);
                orderedVertices.add(v2);
              }
            }
            orderedEdges.add(tipEdges.size() - 1, tipEdge);
          }
        }
      }
    }*/
    
    int nodeCounter = 0;
    ListIterator<Vertex> orderedVerticesIterator = tipVertices.listIterator();
    //ListIterator<Vertex> orderedVerticesIterator = orderedVertices.listIterator();
    while (orderedVerticesIterator.hasNext()) {
      Vertex orderedVertex = orderedVerticesIterator.next();
      if (!orderedVertex.isOutsideBoundaries()) {
        FemModel1DNode node = new FemModel1DNode();
        node.setLabel(nodeCounter);
        node.setVertex(orderedVertex);
        if (!this.nodes.contains(node)) {
          this.nodes.add(node);
          nodeCounter++;
        }
      }
    }
    int elmCounter = 0;
    ListIterator<FacetEdge> orderedEdgesIterator = tipEdges.listIterator();
    //ListIterator<FacetEdge> orderedEdgesIterator = orderedEdges.listIterator();
    while (orderedEdgesIterator.hasNext()) {
      FacetEdge orderedEdge = orderedEdgesIterator.next();
      int numberOfValidVertices = 0;
      ListIterator<Vertex> myVertices = orderedEdge.getMyVertices().listIterator();
      while (myVertices.hasNext()) {
        Vertex myVtx = myVertices.next();
        if (myVtx.isInsideBoundaries() || myVtx.isOnBoundary()) {
          numberOfValidVertices++;
        }
      }
      if (numberOfValidVertices > 1) {
        FemModel1DElement element = new FemModel1DElement();
        element.setLabel(elmCounter);
        element.setMyEdge(orderedEdge);
        this.elements.add(element);
        elmCounter++;
      }
    }
    ListIterator<FemModel1DElement> elms = this.elements.listIterator();
    while (elms.hasNext()) {
      FemModel1DElement elm = elms.next();
      ListIterator<FemModel1DNode> nodes = this.nodes.listIterator();
      while (nodes.hasNext()) {
        FemModel1DNode node = nodes.next();
        ListIterator<Vertex> vertices = elm.getMyEdge().getMyVertices().listIterator();
        while (vertices.hasNext()) {
          Vertex vtx = vertices.next();
          if (node.getVertex().equals(vtx)) {
            elm.addNode(node);
          }
        } 
      }
    }
  }
  
  /**
   * Returns the global stiffness matrix for this 1D FEM model.
   * @return the global stiffness matrix for this 1D FEM model
   */
  private IMatrix getK() {
    IMatrix globalK = new IMatrix(this.nodes.size(), this.nodes.size());
    globalK.setZero();
    ListIterator<FemModel1DElement> elements = this.elements.listIterator();
    while (elements.hasNext()) {
      FemModel1DElement element = elements.next();
      IMatrix localK = element.getMyStiffnessMatrix();
      int initialPosition = element.getMyNodes().get(0).getLabel();
      int finalPosition = element.getMyNodes().get(1).getLabel();
      for (int i = initialPosition; i <= finalPosition; i++) {
        for (int j = initialPosition; j <= finalPosition; j++) {
          double aux = globalK.getElement(i, j);
          globalK.setElement(i, j, aux + localK.getElement(i - initialPosition, j - initialPosition));
        }
      }
    }
    return globalK;
  }
  
  /**
   * Returns the global force vector for this 1D FEM model.
   * @return the global force vector for this 1D FEM model
   */
  private IVector getF() {
    IVector globalF = new IVector(this.nodes.size());
    globalF.zero();
    ListIterator<FemModel1DElement> elements = this.elements.listIterator();
    while (elements.hasNext()) {
      FemModel1DElement element = elements.next();
      IVector localF = element.getMyForceVector();
      int initialPosition = element.getMyNodes().get(0).getLabel();
      int finalPosition = element.getMyNodes().get(1).getLabel();
      for (int i = initialPosition; i <= finalPosition; i++) {
          double aux = globalF.getElement(i);
          globalF.setElement(i, aux + localF.getElement(i - initialPosition));
      }
    }
    return globalF;
  }
  
  /**
   * Returns the unknown displacements for this 1D FEM model.
   * @return the unknown displacements for this 1D FEM model
   */
  private IVector getUnknownDisplacements() {
    IMatrix k = this.getK();
    IVector f = this.getF();
    IVector d = k.inverse().mul(f);
    return d;
  }
  
  /**
   * Solves the unknown vertical displacements of this 1D FEM model and sets these vertical displacements at the crack tip vertices. 
   * The unknown vertical displacement for each vertex located at the surface discontinuity tip is computed from the provided crack deflection angle psi,
   * according to Schöllmann criterion for the prediction of crack direction in 3D problem.
   * @see MATTHIAS SCHÖLLMANN, HANS A. RICHARD, GUNTER KULLMER and MARKUS FULLAND, A new criterion for the prediction of crack development in multiaxially loaded structures, International Journal of Fracture 117: 129–141, 2002. 
   */
  public void solve() {
    IVector d = this.getUnknownDisplacements();
    double wMax = Double.NEGATIVE_INFINITY;
    for (int i = 0; i < d.getSize(); i++) {
      double w = d.getElement(i);
      if (Math.abs(w) > wMax) {
        wMax = Math.abs(w);
      }
    }
    double initialBeta = this.initialBeta;
    double deltaAmin = Double.POSITIVE_INFINITY;
    
    ListIterator<FemModel1DNode> nodes = this.nodes.listIterator();
    while (nodes.hasNext()) {
      FemModel1DNode node = nodes.next();
      Vertex vertex = node.getVertex();
      double deltaA = vertex.getPrescribedCrackFrontAdvance();
      if (deltaA < deltaAmin) {
        deltaAmin = deltaA;
      }
    }
    
    int i = 0;
    nodes = this.nodes.listIterator();
    while (nodes.hasNext()) {
      FemModel1DNode node = nodes.next();
      Vertex vertex = node.getVertex();
      double finalW = (initialBeta * deltaAmin * d.getElement(i)) / wMax;
      vertex.setVerticalDisplacementW(finalW);
      i++;
    }
  }

  /**
   * Returns the list of FemModel1DElement of this FemModel1DSurfaceDiscontinuityTip instance.
   * @return the elements
   */
  public List<FemModel1DElement> getElements() {
    return elements;
  }

  /**
   * Returns the list of FemModel1DNode of this FemModel1DSurfaceDiscontinuityTip instance.
   * @return the nodes
   */
  public List<FemModel1DNode> getNodes() {
    return nodes;
  }
  
}
