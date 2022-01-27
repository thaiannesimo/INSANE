package br.ufmg.dees.insane.model.gfemmodel.discontinuity;

import br.ufmg.dees.insane.geometry.surface3d.FacetEdge;
import br.ufmg.dees.insane.geometry.surface3d.Vertex;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;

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
  
  /**
   * The constructor with parameters of this FemModel1DSurfaceDiscontinuityTip class.
   * @param initialBeta the inital beta parameter
   */
  public FemModel1DSurfaceDiscontinuityTip(double initialBeta) {
    super();
    this.elements = new ArrayList<FemModel1DElement>();
    this.nodes = new ArrayList<FemModel1DNode>();
    this.initialBeta = initialBeta;
  }
  
  /**
   * Initializes the parameters of the class FemModel1DSurfaceDiscontinuityTip.
   * @param tipEdges the list of ordered edges located at the tip of the surface discontinuity
   * @param tipVertices the list of ordered vertices located at the tip of the surface discontinuity
   */
  public void init(List<FacetEdge> tipEdges, List<Vertex> tipVertices) { 
    int nodeCounter = 0;
    ListIterator<Vertex> orderedVerticesIterator = tipVertices.listIterator();
    while (orderedVerticesIterator.hasNext()) {
      Vertex orderedVertex = orderedVerticesIterator.next();
      FemModel1DNode node = new FemModel1DNode();
      node.setLabel(nodeCounter);
      node.setVertex(orderedVertex);
      if (!this.nodes.contains(node)) {
        this.nodes.add(node);
        nodeCounter++;
      }
    }
    int elmCounter = 0;
    int edgeCounter = 0;
    ListIterator<FacetEdge> orderedEdgesIterator = tipEdges.listIterator();
    while (orderedEdgesIterator.hasNext()) {
      FacetEdge orderedEdge = orderedEdgesIterator.next();
      int numberOfValidVertices = 0;
      ListIterator<Vertex> myVertices = orderedEdge.getMyVertices().listIterator();
      while (myVertices.hasNext()) {
        Vertex myVtx = myVertices.next();
        if (myVtx.isInsideBoundaries() || myVtx.isOnBoundary() || myVtx.isOutsideBoundaries()) {
          numberOfValidVertices++;
        }
      }
      if (numberOfValidVertices > 1) {
        for (int i = 0; i < numberOfValidVertices - 1; i++) {
          FemModel1DElement element = new FemModel1DElement();
          element.addNode(nodes.get(edgeCounter + i));
          element.addNode(nodes.get(edgeCounter + i + 1));
          List<Vertex> newVertices = new ArrayList<Vertex>();
          newVertices.add(nodes.get(edgeCounter + i).getVertex());
          newVertices.add(nodes.get(edgeCounter + i + 1).getVertex());
          element.setLabel(elmCounter);
          FacetEdge newEdge = new FacetEdge();
          newEdge.setMyVertices(newVertices);
          newEdge.setTipFacetEdge(orderedEdge.isTipFacetEdge());
          element.setMyEdge(newEdge);
          this.elements.add(element);
          elmCounter++;
        }
        edgeCounter++;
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
   * @param prescribedAdvance the prescribed crack front advance
   * @see MATTHIAS SCHÖLLMANN, HANS A. RICHARD, GUNTER KULLMER and MARKUS FULLAND, A new criterion for the prediction of crack development in multiaxially loaded structures, International Journal of Fracture 117: 129–141, 2002. 
   */
  public void solve(double prescribedAdvance) {
    IVector d = this.getUnknownDisplacements();
    double wMax = Double.NEGATIVE_INFINITY;
    for (int i = 0; i < d.getSize(); i++) {
      double w = d.getElement(i);
      if (Math.abs(w) > wMax) {
        wMax = Math.abs(w);
      }
    }
    double initialBeta = this.initialBeta;
    ListIterator<FemModel1DNode> nodes;
    double deltaAmin;
    if (prescribedAdvance == 0) {
      deltaAmin = Double.POSITIVE_INFINITY;
      nodes = this.nodes.listIterator();
      while (nodes.hasNext()) {
        FemModel1DNode node = nodes.next();
        Vertex vertex = node.getVertex();
        double deltaA = vertex.getPrescribedCrackFrontAdvance();
        if (deltaA < deltaAmin) {
          deltaAmin = deltaA;
        }
      }
    } else {
      deltaAmin = prescribedAdvance;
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
