/**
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

package br.ufmg.dees.insane.model.gfemmodel.discontinuity;

import static jeigen.Shortcuts.eye;

import java.io.File;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.Set;
import java.util.Vector;

import CGAL.Kernel.Point_3;
import CGAL.Kernel.Segment_3;
import br.ufmg.dees.insane.geometry.surface3d.Facet;
import br.ufmg.dees.insane.geometry.surface3d.FacetEdge;
import br.ufmg.dees.insane.geometry.surface3d.Surface3d;
import br.ufmg.dees.insane.geometry.surface3d.Vertex;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.crackgrowth.sifcalculator.DisplacementCorrelationMethod;
import br.ufmg.dees.insane.model.gfemmodel.crackgrowth.sifcalculator.DisplacementCorrelationMethodLinearLeastSquare;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.BranchEnrichment3D;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.SignEnrichment3D;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.plotmodel.XYSeriesApplication;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;
import br.ufmg.dees.insane.util.stressintensityfactor.CompactTensionSpecimen;
import br.ufmg.dees.insane.util.stressintensityfactor.SingleEdgeNotchedTension;
import br.ufmg.dees.insane.util.stressintensityfactor.ThreePointBending;
import jeigen.DenseMatrix;
import vtk.vtkActor;
import vtk.vtkAppendPolyData;
import vtk.vtkArrowSource;
import vtk.vtkCellArray;
import vtk.vtkMath;
import vtk.vtkMatrix4x4;
import vtk.vtkPoints;
import vtk.vtkPolyData;
import vtk.vtkPolyDataMapper;
import vtk.vtkPolyDataWriter;
import vtk.vtkRenderWindow;
import vtk.vtkRenderWindowInteractor;
import vtk.vtkRenderer;
import vtk.vtkTransform;
import vtk.vtkTransformPolyDataFilter;

/**
 * A class that allows a surface discontinuity formed by triangles to cut a solid 3D mesh.
 * @author Kelson Wolff
 * @since April, 2017
 * @see http://journals.ub.uni-heidelberg.de/index.php/emcl-pp/article/view/17635
 * @see http://nbn-resolving.de/urn:nbn:de:bsz:16-emclpp-176351
 * @see Insane GitLab GFEM_3D branch
 */
public class SurfaceDiscontinuityByGfem {

  /** The label of this Discontinuity. */
  private String label;
  
  /** The path of the vtk file containing the solid. */
  private String solid;
  
  /** The path of the vtk file containing the surface discontinuity. */
  private String surface;
  
  /** The tool box for geometric handling between solid 3D mesh and surface discontinuity. */
  private DiscontinuityGeometryHandler3D geometryHandler;
  
  /** The sign enrichment. */
  private SignEnrichment3D signEnrichment = new SignEnrichment3D();
  
  /** The branch enrichment. */
  private BranchEnrichment3D branchEnrichment = new BranchEnrichment3D();
  
  /** The FEM Model. */
  private Model model;

  /** FEM Model's Elements list. */
  private ArrayList<Element> elements;
  
  /** List of elements that interact with this discontinuity. If the element is separated or 
   * partially separated by discontinuity, then it will be put into list. */
  private ArrayList<Element> elemDiscontinuity = new ArrayList<Element>();

  /** List of sign function enriched nodes to represent this discontinuity. */
  private ArrayList<Node> signFunctionEnrichedNodes = new ArrayList<Node>();
  
  /** List of branch function enriched nodes to represent this discontinuity. */
  private ArrayList<Node> branchFunctionEnrichedNodes = new ArrayList<Node>();
  
  /** Number of integration points to be applied over solid integral computations. */
  private int numberOfIntegrationPoints;
  
  /**
   * The 3D surface geometry of this surface discontinuity.
   */
  private Surface3d surfaceGeometry;
  
  /**
   * The list of vertices located at the tip of this surface discontinuity.
   */
  private List<Vertex> surfaceTip;
  
  /**
   * The list of the points used for DCM (Displacement Correlation Method) computations for 
   * each vertex located at the tip of this surface discontinuity.
   */
  private List<double[]> verticesDisplacementCorrelationMethodPoints;
  
  /**
   * The default constructor of class SurfaceDiscontinuityByGfem.
   */
  public SurfaceDiscontinuityByGfem() {
    
  }
  
  /**
   * The constructor of class SurfaceDiscontinuityByGfem.
   * @param label The label of this surface discontinuity
   * @param solid The path of the vtk file containing the solid
   * @param surface The path of the vtk file containing the surface discontinuity
   * @param crackTipVertices Provided vertices at surface discontinuity tip
   */
  public SurfaceDiscontinuityByGfem(String label, String solid, String surface, Model model, int numIntPoint, int[] crackTipVertices) {
    this.label = label;
    this.solid = solid;
    this.surface = surface;
    this.model = model;
    this.elements = model.getElementsList();
    this.numberOfIntegrationPoints = numIntPoint;
    this.geometryHandler = new DiscontinuityGeometryHandler3D();
    this.geometryHandler.init(this.solid, this.surface);
    this.surfaceGeometry = this.geometryHandler.getSurface3d();
    this.signEnrichment.setDiscontinuity(this);
    this.branchEnrichment.setDiscontinuity(this);
    this.verticesDisplacementCorrelationMethodPoints = new ArrayList<double[]>();
    this.buildCrack();
    this.buildSurfaceDiscontinuityTip(crackTipVertices);
  }
  
  /**
   * The constructor of class SurfaceDiscontinuityByGfem.
   * @param label The label of this surface discontinuity
   * @param solid The path of the vtk file containing the solid
   * @param surface The path of the vtk file containing the surface discontinuity
   */
  public SurfaceDiscontinuityByGfem(String label, String solid, String surface, Model model, int numIntPoint) {
    this.label = label;
    this.solid = solid;
    this.surface = surface;
    this.model = model;
    this.elements = model.getElementsList();
    this.numberOfIntegrationPoints = numIntPoint;
    this.geometryHandler = new DiscontinuityGeometryHandler3D();
    this.geometryHandler.init(this.solid, this.surface);
    this.surfaceGeometry = this.geometryHandler.getSurface3d();
    this.signEnrichment.setDiscontinuity(this);
    this.branchEnrichment.setDiscontinuity(this);
    this.verticesDisplacementCorrelationMethodPoints = new ArrayList<double[]>();
    this.buildCrack();
    this.buildSurfaceDiscontinuityTip(null);
  }
  
  /**
   * Builds a crack surface through the representation of an initial Discontinuity by the
   * nodal enrichment with discontinuous function.
   */
  private void buildCrack() {
    int numberOfSolidTetrahedra = this.geometryHandler.getM_objectConnectTetrahedra().size(); 
    for (int solidTetrahedronId = 0; solidTetrahedronId < numberOfSolidTetrahedra; solidTetrahedronId++) {
      Vector<IMatrix> pointsInCurrentTetrahedron = new Vector<IMatrix>();
      Vector<Integer> pointIds = new Vector<Integer>();
      Vector<Integer> pointIsAbove = new Vector<Integer>();
      Vector<Integer> signEnrichedVertexIds = new Vector<Integer>();
      Vector<Integer> branchEnrichedVertexIds = new Vector<Integer>();
      
      informationAboutPointsOnTetrahedron(solidTetrahedronId, pointIsAbove, signEnrichedVertexIds, branchEnrichedVertexIds, 
          pointIds, pointsInCurrentTetrahedron);
      
      Vector<IMatrix> tetrahedronConnectTriangle = new Vector<IMatrix>();
      Vector<Integer> triangleInFaceId = new Vector<Integer>();
      Vector<Integer> triangleAbove = new Vector<Integer>();
      getConnectTriangle(solidTetrahedronId, pointIds, pointIsAbove, tetrahedronConnectTriangle, triangleInFaceId, triangleAbove);
      
      Vector<Integer> connect = this.geometryHandler.getM_objectConnectTetrahedraWithEnrichedNodes().get(solidTetrahedronId);
      
      int[][] neighboursOfFaces = new int[4][2];
      for (int faceId = 0; faceId < 4; faceId++) {
        for (int i = 0; i < 2; i++) {
          neighboursOfFaces[faceId][i] = -1;
        }
        int currentNeighbourGlobalFaceId = this.geometryHandler.getM_globalFaceIdHasNeighbourWithglobalFaceId().get(solidTetrahedronId * 4 + faceId);
        if (currentNeighbourGlobalFaceId != -1) {
          neighboursOfFaces[faceId][0] = currentNeighbourGlobalFaceId / 4;
          neighboursOfFaces[faceId][1] = currentNeighbourGlobalFaceId % 4;
        }
      }
      
      Element currentTetrahedron = this.elements.get(solidTetrahedronId);
      this.initiateElement(currentTetrahedron, solidTetrahedronId, connect, neighboursOfFaces, pointsInCurrentTetrahedron, pointIsAbove, 
          signEnrichedVertexIds, branchEnrichedVertexIds, tetrahedronConnectTriangle, triangleInFaceId, triangleAbove);
      this.addNewIntegrationPointsToElement(currentTetrahedron);
      // If the currentTetrahedron is separated or partially separated by discontinuity, then the associated element will be put into elemDiscontinuity list.
      int separated = (int) currentTetrahedron.getElementValues("mTetrahedronIsSeparated");
      int partSeparated = (int) currentTetrahedron.getElementValues("mTetrahedronIsPartiallySeparated");
      if ((separated == 1 || partSeparated == 1) && !this.elemDiscontinuity.contains(currentTetrahedron)) {
        this.elemDiscontinuity.add(currentTetrahedron);
      }
    }
    this.enrichingNodes();
    ListIterator<Element> elms = this.elements.listIterator();
    while (elms.hasNext()) {
      Element elm = elms.next();
      ListIterator<ElementNode> nodes = elm.getIncidence().listIterator();
      Vector<Boolean> elementEnrichmentEquations = new Vector<Boolean>();
      Vector<String> elementEnrichmentLabels = new Vector<String>();
      while (nodes.hasNext()) {
        Node node = nodes.next().getNode();
        @SuppressWarnings("unchecked")
        List<Element> elementsIBelongTo = (List<Element>) node.getNodeValues().get("ELEMENTS_I_BELONG_TO");
        if (!elementsIBelongTo.contains(elm)) {
          elementsIBelongTo.add(elm);
        }
        StringPointValues dofLabels = (StringPointValues) node.getNodeValues(Node.DOF_LABELS);
        int numberOfStdDofs = 3;
        ListIterator<String> lbls = dofLabels.getStringPointValue().listIterator();
        int counter = 0;
        while (lbls.hasNext()) {
          if (counter < numberOfStdDofs) {
            elementEnrichmentEquations.addElement(false);
            counter++;
          } else {
            elementEnrichmentEquations.addElement(true);
          }
          String dofLabel = lbls.next();
          if (dofLabel.startsWith("D")) {
            elementEnrichmentLabels.addElement("std");
          } else {
            if (dofLabel.startsWith("Branch")) {
              elementEnrichmentLabels.addElement("Branch");
            }
            if (dofLabel.startsWith("Sign")) {
              elementEnrichmentLabels.addElement("Sign");
            }
          }
        }
      }
      boolean isEnriched = false;
      if (elementEnrichmentLabels.contains("Sign") || elementEnrichmentLabels.contains("Branch")) {
        isEnriched = true;
      }
      elm.getElementValues().put("ENRICHMENT_EQUATIONS", elementEnrichmentEquations);
      elm.getElementValues().put("ENRICHMENT_LABELS", elementEnrichmentLabels);
      elm.getElementValues().put("IS_ENRICHED", isEnriched);
    } 
    
    //this.update();
  }
  
  /**
   * Builds the tip border of this surface discontinuity. Computes the orthonormal basis vectors
   * (normal, conormal and tangent vectors) for the vertices located at tip.
   * @param crackTipVertices Provided vertices labels at surface discontinuity tip.
   */
  private void buildSurfaceDiscontinuityTip(int[] crackTipVertices) {
    this.surfaceTip = new ArrayList<Vertex>();
    if (crackTipVertices == null) {
      Vector<Segment_3> m_cutBoundary = this.geometryHandler.getM_cutBoundary();
      Iterator<Segment_3> tipSegments = m_cutBoundary.iterator();
      while (tipSegments.hasNext()) {
        Segment_3 segment = tipSegments.next();
        double x0 = segment.vertex(0).x();
        double y0 = segment.vertex(0).y();
        double z0 = segment.vertex(0).z();
        double x1 = segment.vertex(1).x();
        double y1 = segment.vertex(1).y();
        double z1 = segment.vertex(1).z();
        ListIterator<Vertex> vertices = this.surfaceGeometry.getMyVertices().listIterator();
        while (vertices.hasNext()) {
          Vertex vtx = vertices.next();
          double x = vtx.getCoords().getX();
          double y = vtx.getCoords().getY();
          double z = vtx.getCoords().getZ();
          if (x0 == x && y0 == y && z0 == z && !this.surfaceTip.contains(vtx)) {
            this.surfaceTip.add(vtx);
            vtx.setTipVertex(true);
          } else if (x1 == x && y1 == y && z1 == z && !this.surfaceTip.contains(vtx)) {
            this.surfaceTip.add(vtx);
            vtx.setTipVertex(true);
          }
        }
      }
    } else {
      List<Integer> providedTipVerticesLabels = new ArrayList<Integer>();
      for (int i = 0; i < crackTipVertices.length; i++) {
        providedTipVerticesLabels.add(crackTipVertices[i]);
      }
      ListIterator<Vertex> vertices = this.surfaceGeometry.getMyVertices().listIterator();
      while (vertices.hasNext()) {
        Vertex vtx = vertices.next();
        if (providedTipVerticesLabels.contains(vtx.getLabel())) {
          this.surfaceTip.add(vtx);
          vtx.setTipVertex(true);
        }
      }
    }
    // computes normal vector at vertices belonging to the surface tip
    this.surfaceGeometry.computeOffsetQuadricNormalVectors(this.surfaceTip); 
    // computes tangent vector at vertices belonging to the surface tip
    this.surfaceGeometry.computeTangentVectors(this.surfaceTip);
    // computes conormal vector at vertices belonging to the surface tip
    this.surfaceGeometry.computeConormalVectors(this.surfaceTip);
  }
  
  private void informationAboutPointsOnTetrahedron(int tetrahedronId, Vector<Integer> pointIsAbove, Vector<Integer> signEnrichedVertexIds, 
      Vector<Integer> branchEnrichedVertexIds, Vector<Integer> pointIds, Vector<IMatrix> points) {
    for (int localPointId = 0; localPointId < 4; localPointId++) {
      int currentPointId = (this.geometryHandler.getM_objectConnectTetrahedraWithEnrichedNodes().get(tetrahedronId)).get(localPointId);
      pointIds.add(currentPointId);
      int id = this.geometryHandler.getVectorIdOfIntEntry(currentPointId, this.geometryHandler.getM_signEnrichedObjectPoints(), -1);
      if (id != -1) {
        signEnrichedVertexIds.add(localPointId);
      }

      id = this.geometryHandler.getVectorIdOfIntEntry(currentPointId, this.geometryHandler.getM_branchEnrichedObjectPoints(), -1);
      if (id != -1) {
        branchEnrichedVertexIds.add(localPointId);
      }
    }
    this.geometryHandler.getVectorIdsOfIntEntry(tetrahedronId, this.geometryHandler.getM_intersectionPointInObjectTetrahedronId(), pointIds);
    ListIterator<Integer> iter = pointIds.listIterator();
    while (iter.hasNext()) {
      int currentId = iter.next();
      Point_3 currentPointCgal = this.geometryHandler.getM_intersectionPoints().get(currentId);
      IMatrix currentPoint = new IMatrix(3, 1);
      for (int i = 0; i < 3; i++) {
        double value = 0;
        if (i == 0) {
          value = currentPointCgal.x();
        }
        if (i == 1) {
          value = currentPointCgal.y();
        }
        if (i == 2) {
          value = currentPointCgal.z();
        }
        currentPoint.setElement(i, 0, value);
      }
      points.add(currentPoint);
      pointIsAbove.add(this.geometryHandler.getM_intersectionPointAbove().get(currentId));
    }
  }
  
  private void getConnectTriangle(int tetrahedronId, Vector<Integer> pointIds, Vector<Integer> pointIsAbove, Vector<IMatrix> connectTriangle, 
      Vector<Integer> triangleInFaceId, Vector<Integer> triangleAbove) {
    int[][] nodesOnTetrahedronFaces = {{1, 2, 3}, {0, 3, 2}, {0, 1, 3}, {0, 2, 1}};

    IMatrix currentConnectTriangle = null;
    for (int faceId = 0; faceId < 4; faceId++) {
      if (!faceIntersectsWithCut(tetrahedronId * 4 + faceId)) {
        currentConnectTriangle = new IMatrix(3, 1);
        for (int pointId = 0; pointId < 3; pointId++) {
          currentConnectTriangle.setElement(pointId, 0, nodesOnTetrahedronFaces[faceId][pointId]);
        }
        connectTriangle.add(currentConnectTriangle);
        triangleInFaceId.add(faceId);
        triangleAbove.add(pointIsAbove.get(nodesOnTetrahedronFaces[faceId][0]));//vertexIsAbove[nodesOnTetrahedronFaces[faceId][0]]
      }
    }

    Vector<Integer> triangleIds = new Vector<Integer>();
    this.geometryHandler.getVectorIdsOfIntEntry(tetrahedronId, this.geometryHandler.getM_TriangleOfTriangulationInObjectTetrahedronId(), triangleIds);
    ListIterator<Integer> iter = triangleIds.listIterator();
    while (iter.hasNext()) {
      currentConnectTriangle = new IMatrix(3, 1);
      int triangleId = iter.next();
      int idInMcutModelMintersectionPoints = this.geometryHandler.getM_triangulationOfCutObjectTetrahedronFacesConnectTriangle().get(triangleId).get(0);
      int idInPointsInCurrentTetrahedron = this.geometryHandler.getVectorIdOfIntEntry(idInMcutModelMintersectionPoints, pointIds, -1);
      currentConnectTriangle.setElement(0, 0, idInPointsInCurrentTetrahedron);
      idInMcutModelMintersectionPoints = this.geometryHandler.getM_triangulationOfCutObjectTetrahedronFacesConnectTriangle().get(triangleId).get(1);
      idInPointsInCurrentTetrahedron = this.geometryHandler.getVectorIdOfIntEntry(idInMcutModelMintersectionPoints, pointIds, -1);
      currentConnectTriangle.setElement(1, 0, idInPointsInCurrentTetrahedron);
      idInMcutModelMintersectionPoints = this.geometryHandler.getM_triangulationOfCutObjectTetrahedronFacesConnectTriangle().get(triangleId).get(2);
      idInPointsInCurrentTetrahedron = this.geometryHandler.getVectorIdOfIntEntry(idInMcutModelMintersectionPoints, pointIds, -1);
      currentConnectTriangle.setElement(2, 0, idInPointsInCurrentTetrahedron);

      connectTriangle.add(currentConnectTriangle);
      triangleInFaceId.add(this.geometryHandler.getM_TriangleOfTriangulationInObjectTriangleId().get(triangleId) % 4);
      triangleAbove.add(this.geometryHandler.getM_TriangleOfTriangulationAbove().get(triangleId));
    }
  }
  
  private boolean faceIntersectsWithCut(int globalFaceId) {
    int[][] edgesOnTetrahedronFaces = {{1, 5, 3}, {4, 5, 2}, {0, 3, 4}, {2, 1, 0}};

    for (int edgeId = 0; edgeId < 3; edgeId++) {
      int currentGlobalEdgeId = (globalFaceId / 4) * 6 + edgesOnTetrahedronFaces[globalFaceId % 4][edgeId];
      int id = this.geometryHandler.getVectorIdOfIntEntry(currentGlobalEdgeId, this.geometryHandler.getM_objectSplitSegmentIds(), -1);
      if (id != -1) {
        return true;
      }
    }
    return false;
  }
  
  @SuppressWarnings("unchecked")
  private void initiateElement(Element elm, int solidTetrahedronId, Vector<Integer> connect, int[][] neighboursOfFaces, Vector<IMatrix> pointsInCurrentTetrahedron,
      Vector<Integer> pointIsAbove, Vector<Integer> signEnrichedVertexIds, Vector<Integer> branchEnrichedVertexIds, Vector<IMatrix> tetrahedronConnectTriangle,
      Vector<Integer> triangleInFaceId, Vector<Integer> triangleAbove) {
    
    elm.setElementValues("mSurfaceDiscontinuity", this);
        
    Integer mTetrahedronId = solidTetrahedronId;
    elm.setElementValues("mTetrahedronId", mTetrahedronId);
    Vector<Integer> mConnect = connect;
    elm.setElementValues("mConnect", mConnect);
    int[][] mNeighboursOfFaces = neighboursOfFaces;
    elm.setElementValues("mNeighboursOfFaces", mNeighboursOfFaces);
    
    Vector<Integer> mTriangleInFaceId = new Vector<Integer>();
    for (int faceId = 0; faceId < 4; faceId++) {
      for (int i = 0; i < 2; i++) { // i=0 is the element and i=1 is the local face Id
        mNeighboursOfFaces[faceId][i] = neighboursOfFaces[faceId][i];
      }
      mTriangleInFaceId.add(faceId);
    }
    elm.setElementValues("mTriangleInFaceId", mTriangleInFaceId);
    
    Vector<IMatrix> mPoints = pointsInCurrentTetrahedron;
    elm.setElementValues("mPoints", mPoints);
    
    Vector<IMatrix> mConnectTriangle = new Vector<IMatrix>(); // for the visualization
    int[][] nodesOnTetrahedronFaces = {{1, 2, 3}, {0, 3, 2}, {0, 1, 3}, {0, 2, 1}};
    for (int faceId = 0; faceId < 4; faceId++) {
      IMatrix currentConnectTriangle = new IMatrix(3, 1);
      for (int pointId = 0; pointId < 3; pointId++) {
        currentConnectTriangle.setElement(pointId, 0, nodesOnTetrahedronFaces[faceId][pointId]);
      }
      mConnectTriangle.add(currentConnectTriangle);
    }
    elm.setElementValues("mConnectTriangle", mConnectTriangle);
    
    Vector<Integer> mPointIsAbove = pointIsAbove;
    elm.setElementValues("mPointIsAbove", mPointIsAbove);
    
    Vector<Double> mPointsR = new Vector<Double>();
    Vector<Double> mPointsPhi = new Vector<Double>();
    int numberOfPointsIncludingTheCutPoints = mPoints.size();
    for (int j = 0; j < numberOfPointsIncludingTheCutPoints; j++) {
      mPointsR.add(0.0);
      mPointsPhi.add(0.0);
    }
    elm.setElementValues("mPointsR", mPointsR);
    elm.setElementValues("mPointsPhi", mPointsPhi);
    Vector<Vector<Double>> mShapeFunctions = new Vector<Vector<Double>>(); // here we calculate the shape function of all points
    mShapeFunctions.setSize(numberOfPointsIncludingTheCutPoints);
    elm.setElementValues("mShapeFunctions", mShapeFunctions);
    Vector<IMatrix> mPointsDisplaced = new Vector<IMatrix>();
    mPointsDisplaced.setSize(numberOfPointsIncludingTheCutPoints);
    elm.setElementValues("mPointsDisplaced", mPointsDisplaced);
    
    IMatrix mGlobalToLocal = new IMatrix(3, 3);
    getGlobalToLocal(mPoints, mGlobalToLocal);
    elm.setElementValues("mGlobalToLocal", mGlobalToLocal);
    
    int[] mEdgeIsSplit = new int[6];
    int[] mFaceIsSeparated = new int[4];
    int[] mFaceIsPartiallySeparated = new int[4];
    int mTetrahedronIsSeparated = 0;
    int mTetrahedronIsPartiallySeparated = 0;
    int[] mTetrahedronIsSeparatedAndPartiallySeparated = getInformationAboutPartialAndCompleteCut(mTetrahedronId, mEdgeIsSplit, mFaceIsSeparated, mFaceIsPartiallySeparated, 
        mTetrahedronIsSeparated, mTetrahedronIsPartiallySeparated);
    mTetrahedronIsSeparated = mTetrahedronIsSeparatedAndPartiallySeparated[0];
    mTetrahedronIsPartiallySeparated = mTetrahedronIsSeparatedAndPartiallySeparated[1];
    elm.setElementValues("mEdgeIsSplit", mEdgeIsSplit);
    elm.setElementValues("mFaceIsSeparated", mFaceIsSeparated);
    elm.setElementValues("mFaceIsPartiallySeparated", mFaceIsPartiallySeparated);
    elm.setElementValues("mTetrahedronIsSeparated", mTetrahedronIsSeparated);
    elm.setElementValues("mTetrahedronIsPartiallySeparated", mTetrahedronIsPartiallySeparated);
    
    Vector<Integer> mSignEnrichedVertexIds = new Vector<Integer>();
    Vector<Integer> mBranchEnrichedVertexIds = new Vector<Integer>();
    /*if (mTetrahedronIsSeparated == 1) {
      mSignEnrichedVertexIds = signEnrichedVertexIds;
    }*/  
    mSignEnrichedVertexIds = signEnrichedVertexIds; // Teste
    mBranchEnrichedVertexIds = branchEnrichedVertexIds;
    elm.setElementValues("mSignEnrichedVertexIds", mSignEnrichedVertexIds);
    elm.setElementValues("mBranchEnrichedVertexIds", mBranchEnrichedVertexIds);
    
    Integer mNumberOfElementNodes = 4 + mTetrahedronIsSeparated * signEnrichedVertexIds.size() + 4 * branchEnrichedVertexIds.size();
    elm.setElementValues("mNumberOfElementNodes", mNumberOfElementNodes);
    
    getShapeFunctionsOf_m_points(mPoints, mGlobalToLocal, mSignEnrichedVertexIds, mBranchEnrichedVertexIds, mPointIsAbove, mPointsR, mPointsPhi, mShapeFunctions);
    elm.setElementValues("mPointsR", mPointsR);
    elm.setElementValues("mPointsPhi", mPointsPhi);
    elm.setElementValues("mShapeFunctions", mShapeFunctions);
    
    mConnectTriangle = tetrahedronConnectTriangle;
    elm.setElementValues("mConnectTriangle", mConnectTriangle);
    mTriangleInFaceId = triangleInFaceId;
    elm.setElementValues("mTriangleInFaceId", mTriangleInFaceId);
    Vector<Integer> mTriangleAbove = triangleAbove;
    elm.setElementValues("mTriangleAbove", mTriangleAbove);

    // get the gauss integration points in the unit element
    Vector<IMatrix> mGaussIntPoints = new Vector<IMatrix>();
    Vector<Double> mGaussIntWeights = new Vector<Double>();
    getGaussIntegrationPoints(mGaussIntPoints, mGaussIntWeights);
    elm.setElementValues("mGaussIntPoints", mGaussIntPoints);
    elm.setElementValues("mGaussIntWeights", mGaussIntWeights);

    // get the integration points
    int mNumberOfIntegrationPoints = 0;
    int mNumberOfSegments = 0;
    int[] numberOfIPsAndSegs = getNumberOfEquallyDistributedIntegrationPoints(this.numberOfIntegrationPoints, mNumberOfIntegrationPoints, mNumberOfSegments);
    mNumberOfIntegrationPoints = numberOfIPsAndSegs[0];
    mNumberOfSegments = numberOfIPsAndSegs[1];
    elm.setElementValues("mNumberOfIntegrationPoints", mNumberOfIntegrationPoints);
    elm.setElementValues("mNumberOfSegments", mNumberOfSegments);
    getEquallyDistributedIntegrationPoints(mNumberOfSegments, elm);

    // get cgal representation of integration points
    Vector<Point_3> integrationPointsCgal = new Vector<Point_3>();
    ListIterator<IMatrix> iter = ((Vector<IMatrix>)elm.getElementValues("mGlobalIntegrationPoints")).listIterator();
    while (iter.hasNext()) {
      IMatrix currentPoint = iter.next();
      Point_3 currentPointCgal = new Point_3(currentPoint.getElement(0, 0), currentPoint.getElement(1, 0), currentPoint.getElement(2, 0));
      integrationPointsCgal.add(currentPointCgal);
    }

    // check whether integration points are above or below
    Vector<Integer> mIntegrationPointIsAbove = new Vector<Integer>();
    if (signEnrichedVertexIds.size() != 0) {
      this.geometryHandler.pointsAbove(integrationPointsCgal, mIntegrationPointIsAbove);
      for (int integrationPointId = 0; integrationPointId < mNumberOfIntegrationPoints; integrationPointId++) {
        if (mIntegrationPointIsAbove.get(integrationPointId) < -1) {
          System.out.println("WATCH OUT, in Element " +  mTetrahedronId + " the integration point with Id " + integrationPointId + " lies ON the cut!");
        }
      }
    }
    elm.setElementValues("mIntegrationPointIsAbove", mIntegrationPointIsAbove);

    // get the coordinates of the integration points in the (r,phi) coordinate system, 
    Vector<Double> mIntegrationPointR = new Vector<Double>();
    Vector<Double> mIntegrationPointPhi = new Vector<Double>();
    Vector<Double> mIntegrationPointXdependentOnCutFront = new Vector<Double>();
    Vector<Double> mIntegrationPointYdependentOnCutFront = new Vector<Double>();
    Vector<Integer> mIntegrationPointClosestToCutBoundaryElementId = new Vector<Integer>();
    if (mBranchEnrichedVertexIds.size() != 0) {
      mIntegrationPointR.setSize(mNumberOfIntegrationPoints);
      mIntegrationPointPhi.setSize(mNumberOfIntegrationPoints);
      mIntegrationPointXdependentOnCutFront.setSize(mNumberOfIntegrationPoints);
      mIntegrationPointYdependentOnCutFront.setSize(mNumberOfIntegrationPoints);
      mIntegrationPointClosestToCutBoundaryElementId.setSize(mNumberOfIntegrationPoints);

      this.geometryHandler.getR_Phi_XAndYOfPointsDependentOnCutFront(integrationPointsCgal,
          mIntegrationPointR, mIntegrationPointPhi,
          mIntegrationPointXdependentOnCutFront, mIntegrationPointYdependentOnCutFront,
          mIntegrationPointClosestToCutBoundaryElementId);
    }
    elm.setElementValues("mIntegrationPointR", mIntegrationPointR);
    elm.setElementValues("mIntegrationPointPhi", mIntegrationPointPhi);
    elm.setElementValues("mIntegrationPointXdependentOnCutFront", mIntegrationPointXdependentOnCutFront);
    elm.setElementValues("mIntegrationPointYdependentOnCutFront", mIntegrationPointYdependentOnCutFront);
    elm.setElementValues("mIntegrationPointClosestToCutBoundaryElementId", mIntegrationPointClosestToCutBoundaryElementId);
  }
  
  private int[] getInformationAboutPartialAndCompleteCut(Integer mTetrahedronId, int[] mEdgeIsSplit, int[] mFaceIsSeparated, int[] mFaceIsPartiallySeparated, 
      int mTetrahedronIsSeparated, int mTetrahedronIsPartiallySeparated) {
    int[][] edgesOnTetrahedronFaces = {{1, 5, 3}, {4, 5, 2}, {0, 3, 4}, {2, 1, 0}};

    for (int edgeId = 0; edgeId < 6; edgeId++) {
      int currentGlobalEdgeId = mTetrahedronId * 6 + edgeId;
      int id = this.geometryHandler.getVectorIdOfIntEntry(currentGlobalEdgeId, this.geometryHandler.getM_objectSplitSegmentIds(), 0);
      int idNotEqualToMinusOne = 0;
      if (id != -1) {
        idNotEqualToMinusOne = 1;
      }
      mEdgeIsSplit[edgeId] = (idNotEqualToMinusOne);
    }
    int helpEdge = 0;
    for (int edgeId = 0; edgeId < 6; edgeId++) {
      helpEdge += mEdgeIsSplit[edgeId];
    }
    if (helpEdge != 0) {
      int helpElement = 0;
      for (int faceId = 0; faceId < 4; faceId++) {
        int helpFace = 0;
        for (int edgeIdFace = 0; edgeIdFace < 3; edgeIdFace++) {
          helpFace += mEdgeIsSplit[edgesOnTetrahedronFaces[faceId][edgeIdFace]]; 
        }
        int helpFaceGreaterThanOne = 0;
        if (helpFace > 1) {
          helpFaceGreaterThanOne = 1;
        }
        int helpFaceEqualToOne = 0;
        if (helpFace == 1) {
          helpFaceEqualToOne = 1;
        }
        mFaceIsSeparated[faceId] = helpFaceGreaterThanOne;
        mFaceIsPartiallySeparated[faceId] = helpFaceEqualToOne;
        helpElement += mFaceIsSeparated[faceId];
      }
      int helpElementGreaterThanTwo = 0;
      if (helpElement > 2) {
        helpElementGreaterThanTwo = 1;
      }
      int helpElementLessThanThree = 0;
      if (helpElement < 3) {
        helpElementLessThanThree = 1;
      }
      mTetrahedronIsSeparated = helpElementGreaterThanTwo;
      mTetrahedronIsPartiallySeparated = helpElementLessThanThree;
    } else {
      mTetrahedronIsSeparated = 0;
      mTetrahedronIsPartiallySeparated = 0;
      for (int faceId = 0; faceId < 4; faceId++) {
        mFaceIsSeparated[faceId] = 0;
        mFaceIsPartiallySeparated[faceId] = 0;
      }
    }
    int[] mTetrahedronIsSeparatedAndPartiallySeparated = new int[2];
    mTetrahedronIsSeparatedAndPartiallySeparated[0] = mTetrahedronIsSeparated;
    mTetrahedronIsSeparatedAndPartiallySeparated[1] = mTetrahedronIsPartiallySeparated;
    return mTetrahedronIsSeparatedAndPartiallySeparated;
  } 
  
  private void getGaussIntegrationPoints(Vector<IMatrix> integrationPoints, Vector<Double> integrationWeights) {
    int numberOfIntegrationPointsTet = 1;
    // follows XFEMForceField<DataTypes>::InitializeIntegrationPointsAndWeights()
    double alpha1 = 0.58541020;
    double beta1 = 0.13819660;

    double alpha2 = 0.785714285714286;
    double beta2 = 0.071428571428571;

    double alpha3 = 0.399403576166799;
    double  beta3 = 0.100596423833201;

    double[] intPoints = new double[numberOfIntegrationPointsTet * 3];
    double[] intWeights = new double[numberOfIntegrationPointsTet];

    switch (numberOfIntegrationPointsTet) {
      case 1:
        intPoints[0] = 0.25;
        intPoints[1] = 0.25;
        intPoints[2] = 0.25;
        intWeights[0] = (double) 1.0;
        break;
      case 4:
        intPoints[0] = alpha1;
        intPoints[1] = beta1;
        intPoints[2] = beta1;
        intPoints[3] = beta1;
        intPoints[4] = alpha1;
        intPoints[5] = beta1;
        intPoints[6] = beta1;
        intPoints[7] = beta1;
        intPoints[8] = alpha1;
        intPoints[9] = beta1;
        intPoints[10] = beta1;
        intPoints[11] = beta1;
        intWeights[0] = 0.25;
        intWeights[1] = 0.25;
        intWeights[2] = 0.25;
        intWeights[3] = 0.25;
        break;
      case 5:
        intPoints[0] = 0.25;
        intPoints[1] = 0.25;
        intPoints[2] = 0.25;
        intPoints[3] = 0.5;
        intPoints[4] = 1.0 / 6.0;
        intPoints[5] = 1.0 / 6.0;
        intPoints[6] = 1.0 / 6.0;
        intPoints[7] = 0.5;
        intPoints[8] = 1.0 / 6.0;
        intPoints[9] = 1.0 / 6.0;
        intPoints[10] = 1.0 / 6.0;
        intPoints[11] = 0.5;
        intPoints[12] = 1.0 / 6.0;
        intPoints[13] = 1.0 / 6.0;
        intPoints[14] = 1.0 / 6.0;
        intWeights[0] = -0.8;
        intWeights[1] = 9.0 / 20.0;
        intWeights[2] = 9.0 / 20.0;
        intWeights[3] = 9.0 / 20.0;
        intWeights[4] = 9.0 / 20.0;
        break;
      case 11:
        intPoints[0] = 0.25;
        intPoints[1] = 0.25;
        intPoints[2] = 0.25;
        intPoints[3] = alpha2;
        intPoints[4] = beta2;
        intPoints[5] = beta2;
        intPoints[6] = beta2;
        intPoints[7] = alpha2;
        intPoints[8] = beta2;
        intPoints[9] = beta2;
        intPoints[10] = beta2;
        intPoints[11] = alpha2;
        intPoints[12] = beta2;
        intPoints[13] = beta2;
        intPoints[14] = beta2;
        intPoints[15] = alpha3;
        intPoints[16] = alpha3;
        intPoints[17] = beta3;
        intPoints[18] = alpha3;
        intPoints[19] = beta3;
        intPoints[20] = alpha3;
        intPoints[21] = alpha3;
        intPoints[22] = beta3;
        intPoints[23] = beta3;
        intPoints[24] = beta3;
        intPoints[25] = alpha3;
        intPoints[26] = alpha3;
        intPoints[27] = beta3;
        intPoints[28] = alpha3;
        intPoints[29] = beta3;
        intPoints[30] = beta3;
        intPoints[31] = beta3;
        intPoints[32] = alpha3;
        intWeights[0] = -0.013133333333336;
        intWeights[1] = 0.007622222222222;
        intWeights[2] = 0.007622222222222;
        intWeights[3] = 0.007622222222222;
        intWeights[4] = 0.007622222222222;
        intWeights[5] = 0.24888888888889;
        intWeights[6] = 0.24888888888889;
        intWeights[7] = 0.24888888888889;
        intWeights[8] = 0.24888888888889;
        intWeights[9] = 0.24888888888889;
        intWeights[10] = 0.24888888888889;
        break;
      default:
        break;
    }

    for (int intPointId = 0; intPointId < numberOfIntegrationPointsTet; intPointId++) {
      IMatrix currentintPointId = new IMatrix(3, 1);
      for (int i = 0; i < 3; i++) {
        currentintPointId.setElement(i, 0, intPoints[intPointId * 3 + i]);
      }
      integrationPoints.add(currentintPointId);
      integrationWeights.add(intWeights[intPointId]);
    }
  }
  
  private int[] getNumberOfEquallyDistributedIntegrationPoints(int numberOfIntegrationPointsWanted, int mNumberOfIntegrationPoints, int mNumberOfSegments) {
    /* since the integration points have a certain distribution over the
     * tetrahedron they can't be chosen arbitrarily; the functions determines
     * the smallest possible number of integration points more than
     * nIntPointsWanted, returns the actual number of integration points
     * nIntPoints and the number of segments in each direction for further
     * information I am refering to my Diploma thesis:
     * "Simulation beliebiger Schnitte in Weichgewebe mit der Extended
     * Finite Element Method" page 68; follows notes on page 102,103,211-215*/

    int numberOfIntegrationPointsTet = 1;

    // initialize the variables
    mNumberOfIntegrationPoints = 0;
    mNumberOfSegments = 0;

    // increase number of cubes until we receive more integration points than needed
    while (numberOfIntegrationPointsWanted >= mNumberOfIntegrationPoints) {
      mNumberOfSegments++;
      mNumberOfIntegrationPoints = ((((mNumberOfSegments - 2) + 3) * (mNumberOfSegments - 2) + 2) * (mNumberOfSegments - 2)
          + mNumberOfSegments * (mNumberOfSegments - 1) * 5 / 2
          + (mNumberOfSegments + 1) * mNumberOfSegments / 2)
          * numberOfIntegrationPointsTet;
    }
    int[] result = new int[2];
    result[0] = mNumberOfIntegrationPoints;
    result[1] = mNumberOfSegments;
    return result;
  }
  
  private void getEquallyDistributedIntegrationPoints(int mNumberOfSegments, Element elm) {
    // get the unit cube - [0,1]^3 - and the separation of the unit cube in tetrahedra
    int[][] tetrahedronConnectOfCube8 = {{0, 1, 3, 4}, {1, 2, 3, 4}, {3, 2, 7, 4}, {1, 4, 5, 2}, {5, 4, 7, 2}, {2, 6, 7, 5}};
    IMatrix coordsReferenceCube = new IMatrix(8, 3);

    for (int i = 0; i < 2; i++) {
      for (int j = 0; j < 2; j++) {
        for (int k = 0; k < 2; k++) {
          double value0 = 0;
          double value1 = 0;
          double value2 = 0;
          if (k != j) {
            value0 = 1;
          }
          if (j == 1) {
            value1 = 1;
          }
          if (i == 1) {
            value2 = 1;
          }

          coordsReferenceCube.setElement(i * 4 + j * 2 + k, 0, value0);
          coordsReferenceCube.setElement(i * 4 + j * 2 + k, 1, value1);
          coordsReferenceCube.setElement(i * 4 + j * 2 + k, 2, value2);
        }
      }
    }

    // calculation of the integration points ...
    int numberOfTetrahedra = 0;
    Vector<IMatrix> mLocalIntegrationPoints = new Vector<IMatrix>();
    Vector<IMatrix> mGlobalIntegrationPoints = new Vector<IMatrix>();
    Vector<Double> mIntegrationWeights = new Vector<Double>();

    for (int walkZ = 0; walkZ < mNumberOfSegments; walkZ++) {
      for (int walkY = 0; walkY < mNumberOfSegments - walkZ; walkY++) {
        // ... the points that come from the cubes
        for (int walkX = 0; walkX < mNumberOfSegments - walkY - walkZ; walkX++) {
          if (walkX < mNumberOfSegments - 2 - walkY - walkZ) {
            numberOfTetrahedra = 6;
          } else if (walkX == mNumberOfSegments - 2 - walkY - walkZ) {
            numberOfTetrahedra = 5;
          } else if (walkX == mNumberOfSegments - 1 - walkY - walkZ) {
            numberOfTetrahedra = 1;
          }

          getGlobalIntegrationPointsIn_Cube_CubeWithoutTet_Tet(walkX, walkY, walkZ, coordsReferenceCube, tetrahedronConnectOfCube8, numberOfTetrahedra, elm,
              mLocalIntegrationPoints, mGlobalIntegrationPoints, mIntegrationWeights);
        }
      }
    }
    elm.setElementValues("mLocalIntegrationPoints", mLocalIntegrationPoints);
    elm.setElementValues("mGlobalIntegrationPoints", mGlobalIntegrationPoints);
    elm.setElementValues("mIntegrationWeights", mIntegrationWeights);
  }
  
  @SuppressWarnings("unchecked")
  private void getGlobalIntegrationPointsIn_Cube_CubeWithoutTet_Tet(int walkX, int walkY, int walkZ, 
      IMatrix CoordsReferenceCube, int[][] tetrahedronConnectOfCube8, int numberOfTetrahedra, Element elm,
      Vector<IMatrix> mLocalIntegrationPoints, Vector<IMatrix> mGlobalIntegrationPoints, 
      Vector<Double> mIntegrationWeights) {
    int numberOfElementNodes = 4;
    int numberOfIntegrationPointsTet = 1;
    IMatrix currentCoords = new IMatrix(3, 1);
    IMatrix currentGaussIntegrationPoint = new IMatrix(3, 1);
    IMatrix currentLocalIntegrationPoint = new IMatrix(3, 1);
    IMatrix currentGlobalIntegrationPoint = new IMatrix(3, 1);
    
    currentCoords.setElement(0, 0, (double)walkX / (double)(int)elm.getElementValues("mNumberOfSegments"));
    currentCoords.setElement(1, 0, (double)walkY / (double)(int)elm.getElementValues("mNumberOfSegments"));
    currentCoords.setElement(2, 0, (double)walkZ / (double)(int)elm.getElementValues("mNumberOfSegments"));
    
    for (int tetrahedronNumberInCube = 0; tetrahedronNumberInCube < numberOfTetrahedra; tetrahedronNumberInCube++) {
      Vector<IMatrix> coordsCurrentTetrahedronInCube = new Vector<IMatrix>();
      for (int j = 0; j < numberOfElementNodes; j++) {
        IMatrix currentTetrahedronPoint = new IMatrix(3, 1);
        for (int i = 0; i < 3; i++) {
          currentTetrahedronPoint.setElement(i, 0, currentCoords.getElement(i, 0) 
              + CoordsReferenceCube.getElement(tetrahedronConnectOfCube8[tetrahedronNumberInCube][j], i) / (double)(int)elm.getElementValues("mNumberOfSegments"));
        }
        coordsCurrentTetrahedronInCube.add(currentTetrahedronPoint); 
      }
      for (int integrationPointNumberTet = 0; integrationPointNumberTet < numberOfIntegrationPointsTet; integrationPointNumberTet++) {
        currentGaussIntegrationPoint = ((Vector<IMatrix>)elm.getElementValues("mGaussIntPoints")).get(integrationPointNumberTet);
        transformLocalToGlobalCoordinatesByUsingLinearShapeFunctions(coordsCurrentTetrahedronInCube, currentGaussIntegrationPoint, currentLocalIntegrationPoint);
        mLocalIntegrationPoints.add(currentLocalIntegrationPoint);
        transformLocalToGlobalCoordinatesByUsingLinearShapeFunctions((Vector<IMatrix>)elm.getElementValues("mPoints"), currentLocalIntegrationPoint, currentGlobalIntegrationPoint);
        mGlobalIntegrationPoints.add(currentGlobalIntegrationPoint);
        mIntegrationWeights.add(((Vector<Double>)elm.getElementValues("mGaussIntWeights")).get(integrationPointNumberTet) / (double)(int)elm.getElementValues("mNumberOfIntegrationPoints"));
      }
    }
  }

  private void transformLocalToGlobalCoordinatesByUsingLinearShapeFunctions(Vector<IMatrix> TetCoords, IMatrix xi, IMatrix x) {
    Vector<Double> sF = new Vector<Double>();
    getShapeFunctionDependentOnLocalCoords(xi, sF);

    double[] aux = new double[3];

    int numberOfElementNodes = 4;

    for (int j = 0; j < 3; j++) {
      aux[j] = 0;
      for (int i = 0; i < numberOfElementNodes; i++) {
        aux[j] += sF.get(i) * (TetCoords.get(i)).getElement(j, 0);
      }
    }

    x.set(aux);
  }
  
  public void getShapeFunctionDependentOnLocalCoords(IMatrix xi, Vector<Double> ShapeFunction) {
    ShapeFunction.add(xi.getElement(0, 0));
    ShapeFunction.add(xi.getElement(1, 0));
    ShapeFunction.add(1 - xi.getElement(0, 0) - xi.getElement(1, 0) - xi.getElement(2, 0));
    ShapeFunction.add(xi.getElement(2, 0));
    
  }
  
  
  /**
   * Gets the shape functions for m_points.
   */
  private void getShapeFunctionsOf_m_points(Vector<IMatrix> mPoints, IMatrix mGlobalToLocal, Vector<Integer> mSignEnrichedVertexIds, Vector<Integer> mBranchEnrichedVertexIds, 
      Vector<Integer> mPointIsAbove, Vector<Double> mPointsR, Vector<Double> mPointsPhi, Vector<Vector<Double>> mShapeFunctions) {
    ListIterator<IMatrix> iter = mPoints.listIterator();
    int currentPointId = 0;
    while (iter.hasNext()) {
      IMatrix currentPoint = iter.next();
      
      Vector<Double> currentShapeFct = new Vector<Double>();
      getShapeFunction(currentPoint, currentShapeFct, mPoints, mGlobalToLocal);

      Vector<Double> helper = new Vector<Double>();
      getShapeFunction(currentPoint, helper, mPoints, mGlobalToLocal);
      getShapeFunctionSignEnrichedNode2(mPointIsAbove.get(currentPointId), helper, currentShapeFct, mSignEnrichedVertexIds, mPointIsAbove);

      Point_3 currentPointCgal = new Point_3(currentPoint.getElement(0, 0), currentPoint.getElement(1, 0), currentPoint.getElement(2, 0));
      if (currentPointId < 4 && mBranchEnrichedVertexIds.size() != 0) {
        HashMap<String, Double> rAndPhi = this.geometryHandler.getRAndPhiOfPointDependentOnCutFront(currentPointCgal, mPointsR.get(currentPointId), mPointsPhi.get(currentPointId));
        mPointsR.set(currentPointId, rAndPhi.get("r"));
        mPointsPhi.set(currentPointId, rAndPhi.get("phi"));
      } else if (mBranchEnrichedVertexIds.size() != 0) {
        mPointsR.set(currentPointId, this.geometryHandler.getROfPoint(currentPointCgal));
        mPointsPhi.set(currentPointId, Math.atan(1.0) * 4 * (mPointIsAbove.get(currentPointId) * 2 - 1)); //  atan(1.0)*4 = pi = 3.1415...
      }
      getShapeFunctionBranchEnrichedNode(mPointsR.get(currentPointId), mPointsPhi.get(currentPointId), helper, currentShapeFct, mBranchEnrichedVertexIds);
      mShapeFunctions.set(currentPointId, currentShapeFct);
      currentPointId++;
    }
  }
  
  public void getShapeFunction(IMatrix x, Vector<Double> ShapeFunction, Vector<IMatrix> mPoints, IMatrix mGlobalToLocal) {
    IMatrix xi = new IMatrix(3, 1);
    transformGlobalToLocalCoordinatesByUsingLinearShapeFunctions(x, xi, mPoints, mGlobalToLocal);
    getShapeFunctionDependentOnLocalCoords(xi, ShapeFunction);
  }
  
  private void transformGlobalToLocalCoordinatesByUsingLinearShapeFunctions(IMatrix x, IMatrix xi, Vector<IMatrix> mPoints, IMatrix mGlobalToLocal) {
    double[] a = new double[3];
    for (int i = 0; i < 3; i++) {
      a[i] = 0;
      for (int j = 0; j < 3; j++) {
        a[i] += mGlobalToLocal.getElement(i, j) * (x.getElement(j, 0) - (mPoints.get(2)).getElement(j, 0));
      }
    }
    for (int k = 0; k < 3; k++) {
      xi.setElement(k, 0, a[k]);
    }
  }
  
  private void getGlobalToLocal(Vector<IMatrix> mPoints, IMatrix mGlobalToLocal) {
    IMatrix inverseOfGlobalToLocal = new IMatrix(3, 3);
    for (int i = 0; i < 3; i++) {
      inverseOfGlobalToLocal.setElement(i, 0, (mPoints.get(0)).getElement(i, 0) - (mPoints.get(2)).getElement(i, 0));
      inverseOfGlobalToLocal.setElement(i, 1, (mPoints.get(1)).getElement(i, 0) - (mPoints.get(2)).getElement(i, 0));
      inverseOfGlobalToLocal.setElement(i, 2, (mPoints.get(3)).getElement(i, 0) - (mPoints.get(2)).getElement(i, 0));
    }
    DenseMatrix dm1 = new DenseMatrix(3, 3);
    for (int i = 0; i < 3; i++) {
      for (int j = 0; j < 3; j++) {
        dm1.set(i, j, inverseOfGlobalToLocal.getElement(i, j));
      }
    }
    DenseMatrix dm2 = eye(3);
    DenseMatrix inverseDenseMatrix = dm1.fullPivHouseholderQRSolve(dm2);
    IMatrix inverse = new IMatrix(3, 3);
    for (int i = 0; i < 3; i++) {
      for (int j = 0; j < 3; j++) {
        inverse.setElement(i, j, inverseDenseMatrix.get(i, j));
      }
    }
    
    mGlobalToLocal.set(inverse);
  }
  
  private void getShapeFunctionSignEnrichedNode2(int pointIsAbove, Vector<Double> ShapeFunctionIn, Vector<Double> ShapeFunctionOut, 
      Vector<Integer> mSignEnrichedVertexIds, Vector<Integer> mPointIsAbove) {
    ListIterator<Integer> iter = mSignEnrichedVertexIds.listIterator();
    while (iter.hasNext()) {
      int currentNodeId = iter.next();
      double currentShapeFctValue = (double) (pointIsAbove - mPointIsAbove.get(currentNodeId)) * ShapeFunctionIn.get(currentNodeId);
      ShapeFunctionOut.add(currentShapeFctValue);
    }
  }

  private void getShapeFunctionBranchEnrichedNode(double r, double phi, Vector<Double> ShapeFunctionIn, Vector<Double> ShapeFunctionOut, Vector<Integer> mBranchEnrichedVertexIds) {
    Vector<Double> currentActfs = new Vector<Double>();
    currentActfs.setSize(4);
    getAsymptoticCrackTipFunctions(r, phi, currentActfs);

    ListIterator<Integer> iter = mBranchEnrichedVertexIds.listIterator();
    while (iter.hasNext()) {
      int currentNodeId = iter.next();
      for (int actfNumber = 0; actfNumber < 4; actfNumber++) {
        double currentShapeFctValue = currentActfs.get(actfNumber) * ShapeFunctionIn.get(currentNodeId);
        ShapeFunctionOut.add(currentShapeFctValue);
      }
    }
  }

  private void getAsymptoticCrackTipFunctions(double r, double phi, Vector<Double> actfs) {
    actfs.setSize(4);
    actfs.set(0, Math.sqrt(r) * Math.sin(phi / 2));
    actfs.set(1, Math.sqrt(r) * Math.cos(phi / 2));
    actfs.set(2, Math.sqrt(r) * Math.sin(phi) * Math.sin(phi / 2));
    actfs.set(3, Math.sqrt(r) * Math.sin(phi) * Math.cos(phi / 2));
  }
  
  /**
   * Enriching the nodes to represent this surface discontinuity through GFEM.
   */
  @SuppressWarnings("unchecked")
  private void enrichingNodes() {
    
    ArrayList<Node> nodesToBeEnrichedWithSignFunction = new ArrayList<Node>();
    ArrayList<Node> nodesToBeEnrichedWithBranchFunction = new ArrayList<Node>();
    
    Vector<Integer> signEnrichedNodesIdsFromGeometry = this.geometryHandler.getM_signEnrichedObjectPoints();
    Vector<Integer> branchEnrichedNodesIdsFromGeometry = this.geometryHandler.getM_branchEnrichedObjectPoints();
    
    ListIterator<Node> nodesFromGfemModel = model.getNodesList().listIterator();
    while (nodesFromGfemModel.hasNext()) {
      Node nodeFromGfemModel = nodesFromGfemModel.next();
      ListIterator<Integer> signIterator = signEnrichedNodesIdsFromGeometry.listIterator();
      while (signIterator.hasNext()) {
        int signEnrichedNodeId = signIterator.next() + 1; 
        if (nodeFromGfemModel.getLabel().equals(Integer.toString(signEnrichedNodeId))) {
          nodesToBeEnrichedWithSignFunction.add(nodeFromGfemModel);
        }
      }
      ListIterator<Integer> branchIterator = branchEnrichedNodesIdsFromGeometry.listIterator();
      while (branchIterator.hasNext()) {
        int branchEnrichedNodeId = branchIterator.next() + 1;
        if (nodeFromGfemModel.getLabel().equals(Integer.toString(branchEnrichedNodeId))) {
          nodesToBeEnrichedWithBranchFunction.add(nodeFromGfemModel);
        }
      }
      List<Element> elementsIBelongTo = new ArrayList<Element>();
      nodeFromGfemModel.getNodeValues().put("ELEMENTS_I_BELONG_TO", elementsIBelongTo);
    }
    
    ArrayList<String> dofLabels = elements.get(0).getAnalysisModel().getDofLabels().getPointValue();
    ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();
    
    for (int i = 0; i < nodesToBeEnrichedWithSignFunction.size(); i++) {
      // Assigns enrichment.
      if (nodesToBeEnrichedWithSignFunction.get(i).nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {
        ((ArrayList<EnrichmentType>) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.ENRICHMENT_TYPE))
            .add(signEnrichment);
      } else {
        enrich.add(signEnrichment);
        nodesToBeEnrichedWithSignFunction.get(i).setNodeValues(Node.ENRICHMENT_TYPE, enrich);
      }

      // Includes DOFLabels relating to sign function enrichment.
      if (nodesToBeEnrichedWithSignFunction.get(i).nodeValuesContainsKey(Node.DOF_LABELS)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((StringPointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.DOF_LABELS))
              .addPointValue("SignFunction" + "-" + label + "-" + dofLabels.get(j));
        }
      } else {
        StringPointValues spvDofLabels = new StringPointValues();
        for (int j = 0; j < dofLabels.size(); j++) {
          spvDofLabels.addPointValue(dofLabels.get(j));
        }
        for (int j = 0; j < dofLabels.size(); j++) {
          spvDofLabels.addPointValue("SignFunction" + "-" + label + "-" + dofLabels.get(j));
        }
        nodesToBeEnrichedWithSignFunction.get(i).setNodeValues(Node.DOF_LABELS, spvDofLabels);
      }

      // Includes restraint relating to enrichment.
      if (nodesToBeEnrichedWithSignFunction.get(i).nodeValuesContainsKey(Node.RESTRAINTS)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((BooleanPointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.RESTRAINTS)).addPointValue(false);
          /*((BooleanPointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.RESTRAINTS))
              .addPointValue(((BooleanPointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.RESTRAINTS))
                  .getBooleanPointValue(j));*/
        }
      }

      // Includes mass relating to enrichment, if the node requires this
      // information.
      if (nodesToBeEnrichedWithSignFunction.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_A)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_A)).addPointValue(0.0);
        }
      }

      // Includes damping relating to enrichment, if the node requires this
      // information.
      if (nodesToBeEnrichedWithSignFunction.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_B)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_B)).addPointValue(0.0);
        }
      }

      // Includes spring relating to enrichment, if the node requires this
      // information.
      if (nodesToBeEnrichedWithSignFunction.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_C)).addPointValue(0.0);
        }
      }

      // Includes pre state variable relating to enrichment, if the node
      // requires this information.
      if (nodesToBeEnrichedWithSignFunction.get(i).nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.PRE_STATE_VARIABLE))
              .addPointValue(0.0);
        }
      }

      // Includes element pre state variable relating to enrichment, if the node
      // requires this information.
      if (nodesToBeEnrichedWithSignFunction.get(i).nodeValuesContainsKey(ElementNode.ELEMENT_PRE_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(ElementNode.ELEMENT_PRE_STATE_VARIABLE))
              .addPointValue(0.0);
        }
      }

      // Includes pre derivede state variable relating to enrichment, if the
      // node requires this information.
      if (nodesToBeEnrichedWithSignFunction.get(i).nodeValuesContainsKey(Node.PRE_DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.PRE_DERIVED_STATE_VARIABLE))
              .addPointValue(0.0);
        }
      }

      // Includes state variable relating to enrichment, if the node requires
      // this information.
      if (nodesToBeEnrichedWithSignFunction.get(i).nodeValuesContainsKey(Node.STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      // Includes derived state variable relating to enrichment, if the node
      // requires this information.
      if (nodesToBeEnrichedWithSignFunction.get(i).nodeValuesContainsKey(Node.DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.DERIVED_STATE_VARIABLE))
              .addPointValue(0.0);
        }
      }

      // Includes second derived state variable relating to enrichment, if the
      // node requires this information.
      if (nodesToBeEnrichedWithSignFunction.get(i).nodeValuesContainsKey(Node.SECOND_DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE))
              .addPointValue(0.0);
        }
      }

      // Includes unknown dual variable relating to enrichment, if the node
      // requires this information.
      if (nodesToBeEnrichedWithSignFunction.get(i).nodeValuesContainsKey(Node.UNKNOWN_DUAL_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE))
              .addPointValue(0.0);
        }
      }

      // Includes nodal loads relating to enrichment, if the node requires this
      // information.
      for (int j = 0; j < model.getLoadingList().size(); j++) {
        if (model.getLoadingList().get(j).getNodalValues().containsKey(nodesToBeEnrichedWithSignFunction.get(i))) {
          for (int k = 0; k < dofLabels.size(); k++) {
            model.getLoadingList().get(j).getNodalValues().get(nodesToBeEnrichedWithSignFunction.get(i)).addPointValue(0.0);
          }
        }
      }
    }
    
    for (int i = 0; i < nodesToBeEnrichedWithBranchFunction.size(); i++) {
      // Assigns enrichment.
      if (nodesToBeEnrichedWithBranchFunction.get(i).nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {
        ((ArrayList<EnrichmentType>) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.ENRICHMENT_TYPE))
            .add(branchEnrichment);
      } else {
        enrich.add(branchEnrichment);
        nodesToBeEnrichedWithBranchFunction.get(i).setNodeValues(Node.ENRICHMENT_TYPE, enrich);
      }

      // Includes DOFLabels relating to branch function enrichment.
      if (nodesToBeEnrichedWithBranchFunction.get(i).nodeValuesContainsKey(Node.DOF_LABELS)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((StringPointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.DOF_LABELS))
              .addPointValue("BranchFunction1" + "-" + label + "-" + dofLabels.get(j));
          ((StringPointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.DOF_LABELS))
          .addPointValue("BranchFunction2" + "-" + label + "-" + dofLabels.get(j));
          ((StringPointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.DOF_LABELS))
          .addPointValue("BranchFunction3" + "-" + label + "-" + dofLabels.get(j));
          ((StringPointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.DOF_LABELS))
          .addPointValue("BranchFunction4" + "-" + label + "-" + dofLabels.get(j));
        }
      } else {
        StringPointValues spvDofLabels = new StringPointValues();
        for (int j = 0; j < dofLabels.size(); j++) {
          spvDofLabels.addPointValue(dofLabels.get(j));
        }
        for (int j = 0; j < dofLabels.size(); j++) {
          spvDofLabels.addPointValue("BranchFunction1" + "-" + label + "-" + dofLabels.get(j));
          spvDofLabels.addPointValue("BranchFunction2" + "-" + label + "-" + dofLabels.get(j));
          spvDofLabels.addPointValue("BranchFunction3" + "-" + label + "-" + dofLabels.get(j));
          spvDofLabels.addPointValue("BranchFunction4" + "-" + label + "-" + dofLabels.get(j));
        }
        nodesToBeEnrichedWithBranchFunction.get(i).setNodeValues(Node.DOF_LABELS, spvDofLabels);
      }

      // Includes restraint relating to enrichment.
      if (nodesToBeEnrichedWithBranchFunction.get(i).nodeValuesContainsKey(Node.RESTRAINTS)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((BooleanPointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.RESTRAINTS)).addPointValue(false);
          ((BooleanPointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.RESTRAINTS)).addPointValue(false);
          ((BooleanPointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.RESTRAINTS)).addPointValue(false);
          ((BooleanPointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.RESTRAINTS)).addPointValue(false);
          /*((BooleanPointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.RESTRAINTS))
              .addPointValue(((BooleanPointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.RESTRAINTS))
                  .getBooleanPointValue(j));*/
        }
      }

      // Includes mass relating to enrichment, if the node requires this
      // information.
      if (nodesToBeEnrichedWithBranchFunction.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_A)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_A)).addPointValue(0.0);
          ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_A)).addPointValue(0.0);
          ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_A)).addPointValue(0.0);
          ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_A)).addPointValue(0.0);
        }
      }

      // Includes damping relating to enrichment, if the node requires this
      // information.
      if (nodesToBeEnrichedWithBranchFunction.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_B)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_B)).addPointValue(0.0);
          ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_B)).addPointValue(0.0);
          ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_B)).addPointValue(0.0);
          ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_B)).addPointValue(0.0);
        }
      }

      // Includes spring relating to enrichment, if the node requires this
      // information.
      if (nodesToBeEnrichedWithBranchFunction.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_C)).addPointValue(0.0);
          ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_C)).addPointValue(0.0);
          ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_C)).addPointValue(0.0);
          ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_C)).addPointValue(0.0);
        }
      }

      // Includes pre state variable relating to enrichment, if the node
      // requires this information.
      if (nodesToBeEnrichedWithBranchFunction.get(i).nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.PRE_STATE_VARIABLE))
              .addPointValue(0.0);
          ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.PRE_STATE_VARIABLE))
          .addPointValue(0.0);
          ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.PRE_STATE_VARIABLE))
          .addPointValue(0.0);
          ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.PRE_STATE_VARIABLE))
          .addPointValue(0.0);
        }
      }

      // Includes element pre state variable relating to enrichment, if the node
      // requires this information.
      if (nodesToBeEnrichedWithBranchFunction.get(i).nodeValuesContainsKey(ElementNode.ELEMENT_PRE_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(ElementNode.ELEMENT_PRE_STATE_VARIABLE))
              .addPointValue(0.0);
          ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(ElementNode.ELEMENT_PRE_STATE_VARIABLE))
          .addPointValue(0.0);
          ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(ElementNode.ELEMENT_PRE_STATE_VARIABLE))
          .addPointValue(0.0);
          ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(ElementNode.ELEMENT_PRE_STATE_VARIABLE))
          .addPointValue(0.0);
        }
      }

      // Includes pre derivede state variable relating to enrichment, if the
      // node requires this information.
      if (nodesToBeEnrichedWithBranchFunction.get(i).nodeValuesContainsKey(Node.PRE_DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.PRE_DERIVED_STATE_VARIABLE))
              .addPointValue(0.0);
          ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.PRE_DERIVED_STATE_VARIABLE))
          .addPointValue(0.0);
          ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.PRE_DERIVED_STATE_VARIABLE))
          .addPointValue(0.0);
          ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.PRE_DERIVED_STATE_VARIABLE))
          .addPointValue(0.0);
        }
      }

      // Includes state variable relating to enrichment, if the node requires
      // this information.
      if (nodesToBeEnrichedWithBranchFunction.get(i).nodeValuesContainsKey(Node.STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.STATE_VARIABLE)).addPointValue(0.0);
          ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.STATE_VARIABLE)).addPointValue(0.0);
          ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.STATE_VARIABLE)).addPointValue(0.0);
          ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      // Includes derived state variable relating to enrichment, if the node
      // requires this information.
      if (nodesToBeEnrichedWithBranchFunction.get(i).nodeValuesContainsKey(Node.DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.DERIVED_STATE_VARIABLE))
              .addPointValue(0.0);
          ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.DERIVED_STATE_VARIABLE))
          .addPointValue(0.0);
          ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.DERIVED_STATE_VARIABLE))
          .addPointValue(0.0);
          ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.DERIVED_STATE_VARIABLE))
          .addPointValue(0.0);
        }
      }

      // Includes second derived state variable relating to enrichment, if the
      // node requires this information.
      if (nodesToBeEnrichedWithBranchFunction.get(i).nodeValuesContainsKey(Node.SECOND_DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE))
              .addPointValue(0.0);
          ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE))
          .addPointValue(0.0);
          ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE))
          .addPointValue(0.0);
          ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE))
          .addPointValue(0.0);
        }
      }

      // Includes unknown dual variable relating to enrichment, if the node
      // requires this information.
      if (nodesToBeEnrichedWithBranchFunction.get(i).nodeValuesContainsKey(Node.UNKNOWN_DUAL_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE))
              .addPointValue(0.0);
          ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE))
          .addPointValue(0.0);
          ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE))
          .addPointValue(0.0);
          ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE))
          .addPointValue(0.0);
        }
      }

      // Includes nodal loads relating to enrichment, if the node requires this
      // information.
      for (int j = 0; j < model.getLoadingList().size(); j++) {
        if (model.getLoadingList().get(j).getNodalValues().containsKey(nodesToBeEnrichedWithBranchFunction.get(i))) {
          for (int k = 0; k < dofLabels.size(); k++) {
            model.getLoadingList().get(j).getNodalValues().get(nodesToBeEnrichedWithBranchFunction.get(i)).addPointValue(0.0);
            model.getLoadingList().get(j).getNodalValues().get(nodesToBeEnrichedWithBranchFunction.get(i)).addPointValue(0.0);
            model.getLoadingList().get(j).getNodalValues().get(nodesToBeEnrichedWithBranchFunction.get(i)).addPointValue(0.0);
            model.getLoadingList().get(j).getNodalValues().get(nodesToBeEnrichedWithBranchFunction.get(i)).addPointValue(0.0);
          }
        }
      }
    }

    // Stores the nodes that were enriched with sign function.
    signFunctionEnrichedNodes.addAll(nodesToBeEnrichedWithSignFunction);

    if (!signFunctionEnrichedNodes.isEmpty()) {
      // Print the enriched nodes due to this discontinuity.
      System.out.println("\nSign Function Enriched nodes due to the surface discontinuity: " + label + ": \n");
      for (int i = 0; i < signFunctionEnrichedNodes.size(); i++) {
        System.out.println(signFunctionEnrichedNodes.get(i).getLabel());
      }
    }
    
    
    // Stores the nodes that were enriched with branch function.
    branchFunctionEnrichedNodes.addAll(nodesToBeEnrichedWithBranchFunction);
    
    if (!branchFunctionEnrichedNodes.isEmpty()) {
      // Print the enriched nodes due to this discontinuity.
      System.out.println("\nBranch Function Enriched nodes due to the surface discontinuity: " + label + ": \n");
      for (int i = 0; i < branchFunctionEnrichedNodes.size(); i++) {
        System.out.println(branchFunctionEnrichedNodes.get(i).getLabel());
      }
    }
  }
  
  /**
   * Updates the representation of this discontinuity due to the propagation.
   */
  public void update() {
    boolean propagation = true;
    while (propagation) {
      // verifies the propagation criteria
      // updates this.surface - the surface geometry
      // if propagation is false, exit this loop
      
      // Computation of SIFs
      List<Double[]> sIFsAtVertices = this.computeLinearLeastSquareSiFsAtNonPlanarSurfaceTip2();
      System.out.println("SIF's at surface discontinuity vertices:");
      DecimalFormat fmt = new DecimalFormat();
      fmt.applyPattern("0.00");
      ListIterator<Double[]> sIFsIt = sIFsAtVertices.listIterator();
      while (sIFsIt.hasNext()) {
        Double[] sIFs = sIFsIt.next();
        System.out.print("K_I = " + fmt.format(sIFs[0]) + " K_II = " + fmt.format(sIFs[1]) + " K_III = " + fmt.format(sIFs[2]));
        System.out.println();
      }
      ThreePointBending sifCalc1 = new ThreePointBending();
      double a1 = 0.5;
      double W1 = 1.0;
      double P = 2000.0;
      double L = 4.0;
      double b = 0.6;
      double sigma1 = (3.0 * P * L) / (2.0 * b * Math.pow(W1, 2.0));
      double analyticalKI1a = sifCalc1.getKIGuinea1998(a1, W1, P, L, b);
      double analyticalKI1b = sifCalc1.getKI(a1, W1, sigma1);
      System.out.println("K_I analítico TPB1 = " + analyticalKI1a); 
      System.out.println("K_I analítico TPB2 = " + analyticalKI1b);
      
      SingleEdgeNotchedTension sifCalc2 = new SingleEdgeNotchedTension();
      double a2 = 0.5;
      double W2 = 1.0;
      double sigma2 = 100.0;
      double analyticalKI2a = sifCalc2.getKI(a2, W2, sigma2);
      double analyticalKI2b = sifCalc2.getKI2(a2, W2, sigma2);
      System.out.println("K_I analítico SENT1 = " + analyticalKI2a);
      System.out.println("K_I analítico SENT2 = " + analyticalKI2b);
      
      CompactTensionSpecimen sifCalc3 = new CompactTensionSpecimen();
      double a3 = 10.0;
      double W3 = 20.0;
      double load = 2000.0;
      double thickness = 4.0;
      double sigma3 = load / (thickness * W3);
      double analyticalKI3a = sifCalc3.getKI(a3, W3, sigma3);
      double analyticalKI3b = sifCalc3.getKI(a3, W3, load, thickness);
      System.out.println("K_I analítico CTS1 = " + analyticalKI3a);
      System.out.println("K_I analítico CTS2 = " + analyticalKI3b);
      
      propagation = false;
    }
    // this.geometryHandler.init(this.solid, this.surface);
    // this.buildCrack();
    
  }
  
  /**
   * Adds new integration point to an Insane element due to surface discontinuity.
   * @param elm The Insane Element
   */
  @SuppressWarnings("unchecked")
  public void addNewIntegrationPointsToElement(Element elm) {
    Material mat = elm.getParametricElm().getDegenerations().get(0).getMaterial();
    elm.getParametricElm().getDegenerations().clear();
    int numberOfDgns = ((Vector<IMatrix>)elm.getElementValues("mGlobalIntegrationPoints")).size();
    int k = 1;
    for (int i = 0; i < numberOfDgns; i++) {
      Vector<IMatrix> localIntPoints = ((Vector<IMatrix>)elm.getElementValues("mLocalIntegrationPoints"));
      double csi1 = localIntPoints.get(i).getElement(0, 0);
      double csi2 = localIntPoints.get(i).getElement(1, 0);
      double csi3 = localIntPoints.get(i).getElement(2, 0);
      INaturalCoords nc = new INaturalCoords();
      nc.setCsi1(csi1);
      nc.setCsi2(csi2);
      nc.setCsi3(csi3);
      nc.setCsi4((1.0 - csi1 - csi2 - csi3));
      Representation representation = new Representation();
      representation.setNaturalcoords(nc);
      representation.setWeight(((Vector<Double>)elm.getElementValues("mIntegrationWeights")).get(i));
      representation.setAnalysisModel(elm.getAnalysisModel());
      representation.setCm(elm.getConstitutiveModel());
      /*double x = ((Vector<IMatrix>)elm.getElementValues("mGlobalIntegrationPoints")).get(i).getElement(0, 0);
      double y = ((Vector<IMatrix>)elm.getElementValues("mGlobalIntegrationPoints")).get(i).getElement(1, 0);
      double z = ((Vector<IMatrix>)elm.getElementValues("mGlobalIntegrationPoints")).get(i).getElement(2, 0);
      representation.setCartesianCoords(new IPoint3d(x, y, z));*/
      PrescribedDegeneration newDgn = new PrescribedDegeneration();
      newDgn.setRepresentation(representation);
      newDgn.setLabel("IP-" + k);
      newDgn.setMaterial(mat);
      elm.getParametricElm().getDegenerations().add(newDgn);
      k++;
    }
  }

  /**
   * Returns the geometryHandler.
   * @return the geometryHandler
   */
  public DiscontinuityGeometryHandler3D getGeometryHandler() {
    return geometryHandler;
  }
  
  /**
   * Sets the geometryHandler.
   * @param geometryHandler the geometryHandler to set
   */
  public void setGeometryHandler(DiscontinuityGeometryHandler3D geometryHandler) {
    this.geometryHandler = geometryHandler;
  }

  /**
   * @return the label.
   */
  public String getLabel() {
    return label;
  }
  
  public void getCellIdsForVtkOutput(int above, Vector<Integer> cellIds, Vector<Integer> mTriangleAbove, Vector<IMatrix> mConnectTriangle) {
    if (above == -1) {
      this.getCellIdsForVtkOutput(cellIds, mConnectTriangle);
    } else {
      this.geometryHandler.getVectorIdsOfIntEntry(above, mTriangleAbove, cellIds);
    }
  }
  
  public void getCellIdsForVtkOutput(Vector<Integer> cellIds, Vector<IMatrix> mConnectTriangle) {
    int numberOfElements = mConnectTriangle.size();
    for (int cellId = 0; cellId < numberOfElements; cellId++) {
      cellIds.add(cellId);
    }
  }
  
  public void writeVertexNormalVectorsToVtkFile(String filename, double scale) {
    
    vtkAppendPolyData appender = new vtkAppendPolyData();
    vtkPolyDataWriter writer = new vtkPolyDataWriter();
    writer.SetFileName(filename);
    
    // Create a renderer, render window, and interactor
    vtkRenderer renderer = new vtkRenderer();
    vtkRenderWindow renderWindow = new vtkRenderWindow();
    vtkRenderWindowInteractor renderWindowInteractor  = new vtkRenderWindowInteractor();
    
    ListIterator<Vertex> vertices = this.surfaceGeometry.getMyVertices().listIterator();
    while(vertices.hasNext()) {
      Vertex vertex = vertices.next();
      double[] p = vertex.getCoords().toVector().toDoubleArray();
      double[] n = vertex.getNormalVector().toDoubleArray();
      double[] t = vertex.getTangentVector().toDoubleArray();
      double[] c = vertex.getConormalVector().toDoubleArray();
      
      //Create an arrow.
        vtkArrowSource normalVector = new vtkArrowSource();
        
        // Generate a start point
        double[] startPoint = p;
        
        // Compute a basis
        double[] normalizedX = n;
        double[] normalizedY = t;
        double[] normalizedZ = c;
        
        // Create the direction cosine matrix
        vtkMatrix4x4 matrix = new vtkMatrix4x4();
        matrix.Identity();
        for (int i = 0; i < 3; i++) {
          matrix.SetElement(i, 0, normalizedX[i]);
          matrix.SetElement(i, 1, normalizedY[i]);
          matrix.SetElement(i, 2, normalizedZ[i]);
        }
        
        // Apply the transforms
        vtkTransform transform = new vtkTransform();
        transform.Translate(startPoint);
        transform.Concatenate(matrix);
        transform.Scale(scale, scale, scale);
        
        // Transform the polydata
        vtkTransformPolyDataFilter transformPD = new vtkTransformPolyDataFilter();
        transformPD.SetTransform(transform);
        transformPD.SetInputConnection(normalVector.GetOutputPort());
        transformPD.Update();
        
        //Create a mapper and actor for the arrow
        vtkPolyDataMapper mapper = new vtkPolyDataMapper();
        mapper.SetInputData(transformPD.GetOutput());
        vtkActor actor = new vtkActor();
        actor.SetMapper(mapper); 
        
        // Adds actor to renderer, render window, and interactor
        renderer.AddActor(actor);
        renderWindow.AddRenderer(renderer);
        renderWindowInteractor.SetRenderWindow(renderWindow);
        
        // Join actors  
        appender.AddInputData(transformPD.GetOutput());
        appender.Update();
        
        // Add the actors to the scene
        writer.SetInputData(appender.GetOutput());
        writer.Update();
        writer.Write();
    }
  }
  
  public void writeVertexTipNormalVectorsToVtkFile(String filename, double scale) {
    
    vtkAppendPolyData appender = new vtkAppendPolyData();
    vtkPolyDataWriter writer = new vtkPolyDataWriter();
    writer.SetFileName(filename);
    
    // Create a renderer, render window, and interactor
    vtkRenderer renderer = new vtkRenderer();
    vtkRenderWindow renderWindow = new vtkRenderWindow();
    vtkRenderWindowInteractor renderWindowInteractor  = new vtkRenderWindowInteractor();
    
    ListIterator<Vertex> tipVertices = this.surfaceTip.listIterator();
    while(tipVertices.hasNext()) {
      Vertex tipVertex = tipVertices.next();
      double[] p = tipVertex.getCoords().toVector().toDoubleArray();
      double[] n = tipVertex.getNormalVector().toDoubleArray();
      double[] t = tipVertex.getTangentVector().toDoubleArray();
      double[] c = tipVertex.getConormalVector().toDoubleArray();
      
      //Create an arrow.
        vtkArrowSource normalVector = new vtkArrowSource();
        
        // Generate a start point
        double[] startPoint = p;
        
        // Compute a basis
        double[] normalizedX = n;
        double[] normalizedY = t;
        double[] normalizedZ = c;
        
        // Create the direction cosine matrix
        vtkMatrix4x4 matrix = new vtkMatrix4x4();
        matrix.Identity();
        for (int i = 0; i < 3; i++) {
          matrix.SetElement(i, 0, normalizedX[i]);
          matrix.SetElement(i, 1, normalizedY[i]);
          matrix.SetElement(i, 2, normalizedZ[i]);
        }
        
        // Apply the transforms
        vtkTransform transform = new vtkTransform();
        transform.Translate(startPoint);
        transform.Concatenate(matrix);
        transform.Scale(scale, scale, scale);
        
        // Transform the polydata
        vtkTransformPolyDataFilter transformPD = new vtkTransformPolyDataFilter();
        transformPD.SetTransform(transform);
        transformPD.SetInputConnection(normalVector.GetOutputPort());
        transformPD.Update();
        
        //Create a mapper and actor for the arrow
        vtkPolyDataMapper mapper = new vtkPolyDataMapper();
        mapper.SetInputData(transformPD.GetOutput());
        vtkActor actor = new vtkActor();
        actor.SetMapper(mapper); 
        
        // Adds actor to renderer, render window, and interactor
        renderer.AddActor(actor);
        renderWindow.AddRenderer(renderer);
        renderWindowInteractor.SetRenderWindow(renderWindow);
        
        // Join actors  
        appender.AddInputData(transformPD.GetOutput());
        appender.Update();
        
        // Add the actors to the scene
        writer.SetInputData(appender.GetOutput());
        writer.Update();
        writer.Write();
    }
  }
  
  public void writeVertexTipTangentVectorsToVtkFile(String filename, double scale) {

    vtkAppendPolyData appender = new vtkAppendPolyData();
    vtkPolyDataWriter writer = new vtkPolyDataWriter();
    writer.SetFileName(filename);

    // Create a renderer, render window, and interactor
    vtkRenderer renderer = new vtkRenderer();
    vtkRenderWindow renderWindow = new vtkRenderWindow();
    vtkRenderWindowInteractor renderWindowInteractor  = new vtkRenderWindowInteractor();

    ListIterator<Vertex> tipVertices = this.surfaceTip.listIterator();
    while(tipVertices.hasNext()) {
      Vertex tipVertex = tipVertices.next();
      double[] p = tipVertex.getCoords().toVector().toDoubleArray();
      double[] n = tipVertex.getNormalVector().toDoubleArray();
      double[] t = tipVertex.getTangentVector().toDoubleArray();
      double[] c = tipVertex.getConormalVector().toDoubleArray();

      //Create an arrow.
      vtkArrowSource normalVector = new vtkArrowSource();

      // Generate a start point
      double[] startPoint = p;

      // Compute a basis
      double[] normalizedX = t;
      double[] normalizedY = c;
      double[] normalizedZ = n;

      // Create the direction cosine matrix
      vtkMatrix4x4 matrix = new vtkMatrix4x4();
      matrix.Identity();
      for (int i = 0; i < 3; i++) {
        matrix.SetElement(i, 0, normalizedX[i]);
        matrix.SetElement(i, 1, normalizedY[i]);
        matrix.SetElement(i, 2, normalizedZ[i]);
      }

      // Apply the transforms
      vtkTransform transform = new vtkTransform();
      transform.Translate(startPoint);
      transform.Concatenate(matrix);
      transform.Scale(scale, scale, scale);

      // Transform the polydata
      vtkTransformPolyDataFilter transformPD = new vtkTransformPolyDataFilter();
      transformPD.SetTransform(transform);
      transformPD.SetInputConnection(normalVector.GetOutputPort());
      transformPD.Update();

      //Create a mapper and actor for the arrow
      vtkPolyDataMapper mapper = new vtkPolyDataMapper();
      mapper.SetInputData(transformPD.GetOutput());
      vtkActor actor = new vtkActor();
      actor.SetMapper(mapper); 

      // Adds actor to renderer, render window, and interactor
      renderer.AddActor(actor);
      renderWindow.AddRenderer(renderer);
      renderWindowInteractor.SetRenderWindow(renderWindow);

      // Join actors  
      appender.AddInputData(transformPD.GetOutput());
      appender.Update();

      // Add the actors to the scene
      writer.SetInputData(appender.GetOutput());
      writer.Update();
      writer.Write();
    }
  }
  
  public void writeVertexTipConormalVectorsToVtkFile(String filename, double scale) {

    vtkAppendPolyData appender = new vtkAppendPolyData();
    vtkPolyDataWriter writer = new vtkPolyDataWriter();
    writer.SetFileName(filename);

    // Create a renderer, render window, and interactor
    vtkRenderer renderer = new vtkRenderer();
    vtkRenderWindow renderWindow = new vtkRenderWindow();
    vtkRenderWindowInteractor renderWindowInteractor  = new vtkRenderWindowInteractor();

    ListIterator<Vertex> tipVertices = this.surfaceTip.listIterator();
    while(tipVertices.hasNext()) {
      Vertex tipVertex = tipVertices.next();
      double[] p = tipVertex.getCoords().toVector().toDoubleArray();
      double[] n = tipVertex.getNormalVector().toDoubleArray();
      double[] t = tipVertex.getTangentVector().toDoubleArray();
      double[] c = tipVertex.getConormalVector().toDoubleArray();

      //Create an arrow.
      vtkArrowSource normalVector = new vtkArrowSource();

      // Generate a start point
      double[] startPoint = p;

      // Compute a basis
      double[] normalizedX = c;
      double[] normalizedY = n;
      double[] normalizedZ = t;

      // Create the direction cosine matrix
      vtkMatrix4x4 matrix = new vtkMatrix4x4();
      matrix.Identity();
      for (int i = 0; i < 3; i++) {
        matrix.SetElement(i, 0, normalizedX[i]);
        matrix.SetElement(i, 1, normalizedY[i]);
        matrix.SetElement(i, 2, normalizedZ[i]);
      }

      // Apply the transforms
      vtkTransform transform = new vtkTransform();
      transform.Translate(startPoint);
      transform.Concatenate(matrix);
      transform.Scale(scale, scale, scale);

      // Transform the polydata
      vtkTransformPolyDataFilter transformPD = new vtkTransformPolyDataFilter();
      transformPD.SetTransform(transform);
      transformPD.SetInputConnection(normalVector.GetOutputPort());
      transformPD.Update();

      //Create a mapper and actor for the arrow
      vtkPolyDataMapper mapper = new vtkPolyDataMapper();
      mapper.SetInputData(transformPD.GetOutput());
      vtkActor actor = new vtkActor();
      actor.SetMapper(mapper); 

      // Adds actor to renderer, render window, and interactor
      renderer.AddActor(actor);
      renderWindow.AddRenderer(renderer);
      renderWindowInteractor.SetRenderWindow(renderWindow);

      // Join actors  
      appender.AddInputData(transformPD.GetOutput());
      appender.Update();

      // Add the actors to the scene
      writer.SetInputData(appender.GetOutput());
      writer.Update();
      writer.Write();
    }
  }
  
  public void writeVertexNormalVectorsToVtkFile2(String filename, double scale) {

    vtkAppendPolyData appender = new vtkAppendPolyData();
    vtkPolyDataWriter writer = new vtkPolyDataWriter();
    writer.SetFileName(filename);

    // Create a renderer, render window, and interactor
    vtkRenderer renderer = new vtkRenderer();
    vtkRenderWindow renderWindow = new vtkRenderWindow();
    vtkRenderWindowInteractor renderWindowInteractor  = new vtkRenderWindowInteractor();

    ListIterator<Vertex> tipVertices = this.surfaceTip.listIterator();
    while(tipVertices.hasNext()) {
      Vertex tipVertex = tipVertices.next();
      double[] p = tipVertex.getCoords().toVector().toDoubleArray();
      double[] n = tipVertex.getNormalVector().toDoubleArray();

      //Create an arrow.
      vtkArrowSource normalVector = new vtkArrowSource();

      // Generate a start point
      double[] startPoint = p;

      // Compute a basis
      double[] normalizedX = n;
      double[] normalizedY = new double[3];
      double[] normalizedZ = new double[3];
      
      // The Z axis is an arbitrary vector cross X
      vtkMath math = new vtkMath();
      double[] arbitrary = new double[3];
      arbitrary[0] = math.Random(-10,10);
      arbitrary[1] = math.Random(-10,10);
      arbitrary[2] = math.Random(-10,10);
      math.Cross(normalizedX, arbitrary, normalizedZ);
      math.Normalize(normalizedZ);
      
      // The Y axis is Z cross X
      math.Cross(normalizedZ, normalizedX, normalizedY);

      // Create the direction cosine matrix
      vtkMatrix4x4 matrix = new vtkMatrix4x4();
      matrix.Identity();
      for (int i = 0; i < 3; i++) {
        matrix.SetElement(i, 0, normalizedX[i]);
        matrix.SetElement(i, 1, normalizedY[i]);
        matrix.SetElement(i, 2, normalizedZ[i]);
      }

      // Apply the transforms
      vtkTransform transform = new vtkTransform();
      transform.Translate(startPoint);
      transform.Concatenate(matrix);
      transform.Scale(scale, scale, scale);

      // Transform the polydata
      vtkTransformPolyDataFilter transformPD = new vtkTransformPolyDataFilter();
      transformPD.SetTransform(transform);
      transformPD.SetInputConnection(normalVector.GetOutputPort());
      transformPD.Update();

      //Create a mapper and actor for the arrow
      vtkPolyDataMapper mapper = new vtkPolyDataMapper();
      mapper.SetInputData(transformPD.GetOutput());
      vtkActor actor = new vtkActor();
      actor.SetMapper(mapper); 

      // Adds actor to renderer, render window, and interactor
      renderer.AddActor(actor);
      renderWindow.AddRenderer(renderer);
      renderWindowInteractor.SetRenderWindow(renderWindow);

      // Join actors  
      appender.AddInputData(transformPD.GetOutput());
      appender.Update();

      // Add the actors to the scene
      writer.SetInputData(appender.GetOutput());
      writer.Update();
      writer.Write();
    }
  }
  
  public void writeFacetsNormalVectorsToVtkFile(String filename, double scale) {

    vtkAppendPolyData appender = new vtkAppendPolyData();
    vtkPolyDataWriter writer = new vtkPolyDataWriter();
    writer.SetFileName(filename);

    // Create a renderer, render window, and interactor
    vtkRenderer renderer = new vtkRenderer();
    vtkRenderWindow renderWindow = new vtkRenderWindow();
    vtkRenderWindowInteractor renderWindowInteractor  = new vtkRenderWindowInteractor();

    ListIterator<Facet> facets = this.getSurfaceGeometry().getMyFacets().listIterator();
    while(facets.hasNext()) {
      Facet facet = facets.next();
      double[] p = facet.getMyCentroid().getCoords();
      double[] n = facet.getNormalVector().getVector();

      //Create an arrow.
      vtkArrowSource normalVector = new vtkArrowSource();

      // Generate a start point
      double[] startPoint = p;

      // Compute a basis
      double[] normalizedX = n;
      double[] normalizedY = new double[3];
      double[] normalizedZ = new double[3];
      
      // The Z axis is an arbitrary vector cross X
      vtkMath math = new vtkMath();
      double[] arbitrary = new double[3];
      arbitrary[0] = math.Random(-10,10);
      arbitrary[1] = math.Random(-10,10);
      arbitrary[2] = math.Random(-10,10);
      math.Cross(normalizedX, arbitrary, normalizedZ);
      math.Normalize(normalizedZ);
      
      // The Y axis is Z cross X
      math.Cross(normalizedZ, normalizedX, normalizedY);

      // Create the direction cosine matrix
      vtkMatrix4x4 matrix = new vtkMatrix4x4();
      matrix.Identity();
      for (int i = 0; i < 3; i++) {
        matrix.SetElement(i, 0, normalizedX[i]);
        matrix.SetElement(i, 1, normalizedY[i]);
        matrix.SetElement(i, 2, normalizedZ[i]);
      }

      // Apply the transforms
      vtkTransform transform = new vtkTransform();
      transform.Translate(startPoint);
      transform.Concatenate(matrix);
      transform.Scale(scale, scale, scale);

      // Transform the polydata
      vtkTransformPolyDataFilter transformPD = new vtkTransformPolyDataFilter();
      transformPD.SetTransform(transform);
      transformPD.SetInputConnection(normalVector.GetOutputPort());
      transformPD.Update();

      //Create a mapper and actor for the arrow
      vtkPolyDataMapper mapper = new vtkPolyDataMapper();
      mapper.SetInputData(transformPD.GetOutput());
      vtkActor actor = new vtkActor();
      actor.SetMapper(mapper); 

      // Adds actor to renderer, render window, and interactor
      renderer.AddActor(actor);
      renderWindow.AddRenderer(renderer);
      renderWindowInteractor.SetRenderWindow(renderWindow);

      // Join actors  
      appender.AddInputData(transformPD.GetOutput());
      appender.Update();

      // Add the actors to the scene
      writer.SetInputData(appender.GetOutput());
      writer.Update();
      writer.Write();
    }
  }
  
  public void writeVertexNormal3VectorsToVtkFile(String filename, double scale) {

    vtkAppendPolyData appender = new vtkAppendPolyData();
    vtkPolyDataWriter writer = new vtkPolyDataWriter();
    writer.SetFileName(filename);

    // Create a renderer, render window, and interactor
    vtkRenderer renderer = new vtkRenderer();
    vtkRenderWindow renderWindow = new vtkRenderWindow();
    vtkRenderWindowInteractor renderWindowInteractor  = new vtkRenderWindowInteractor();

    ListIterator<Vertex> tipVertices = this.surfaceTip.listIterator();
    while(tipVertices.hasNext()) {
      Vertex tipVertex = tipVertices.next();
      double[] p = tipVertex.getCoords().toVector().toDoubleArray();
      double[] n = tipVertex.getNormalVector().toDoubleArray();
      double[] t = tipVertex.getTangentVector().toDoubleArray();
      double[] c = tipVertex.getConormalVector().toDoubleArray();

      //Create 3 arrows.
      vtkArrowSource normalVector = new vtkArrowSource();
      vtkArrowSource tangentVector = new vtkArrowSource();
      vtkArrowSource conormalVector = new vtkArrowSource();

      // Generate a start point
      double[] startPoint = p;

      // Compute a basis
      double[] normalizedX = n;
      double[] normalizedY = t;
      double[] normalizedZ = c;

      // Create the direction cosine matrix
      vtkMatrix4x4 matrix1 = new vtkMatrix4x4();
      matrix1.Identity();
      for (int i = 0; i < 3; i++) {
        matrix1.SetElement(i, 0, normalizedX[i]);
        matrix1.SetElement(i, 1, normalizedY[i]);
        matrix1.SetElement(i, 2, normalizedZ[i]);
      }
      vtkMatrix4x4 matrix2 = new vtkMatrix4x4();
      matrix2.Identity();
      for (int i = 0; i < 3; i++) {
        matrix2.SetElement(i, 0, normalizedY[i]);
        matrix2.SetElement(i, 1, normalizedZ[i]);
        matrix2.SetElement(i, 2, normalizedX[i]);
      }
      vtkMatrix4x4 matrix3 = new vtkMatrix4x4();
      matrix3.Identity();
      for (int i = 0; i < 3; i++) {
        matrix3.SetElement(i, 0, normalizedZ[i]);
        matrix3.SetElement(i, 1, normalizedX[i]);
        matrix3.SetElement(i, 2, normalizedY[i]);
      }

      // Apply the transforms
      vtkTransform transform1 = new vtkTransform();
      transform1.Translate(startPoint);
      transform1.Concatenate(matrix1);
      transform1.Scale(scale, scale, scale);
      vtkTransform transform2 = new vtkTransform();
      transform2.Translate(startPoint);
      transform2.Concatenate(matrix2);
      transform2.Scale(scale, scale, scale);
      vtkTransform transform3 = new vtkTransform();
      transform3.Translate(startPoint);
      transform3.Concatenate(matrix3);
      transform3.Scale(scale, scale, scale);

      // Transform the polydata
      vtkTransformPolyDataFilter transformPD1 = new vtkTransformPolyDataFilter();
      transformPD1.SetTransform(transform1);
      transformPD1.SetInputConnection(normalVector.GetOutputPort());
      transformPD1.Update();
      vtkTransformPolyDataFilter transformPD2 = new vtkTransformPolyDataFilter();
      transformPD2.SetTransform(transform2);
      transformPD2.SetInputConnection(tangentVector.GetOutputPort());
      transformPD2.Update();
      vtkTransformPolyDataFilter transformPD3 = new vtkTransformPolyDataFilter();
      transformPD3.SetTransform(transform3);
      transformPD3.SetInputConnection(conormalVector.GetOutputPort());
      transformPD3.Update();

      //Create a mapper and actor for the arrow
      vtkPolyDataMapper mapper1 = new vtkPolyDataMapper();
      mapper1.SetInputData(transformPD1.GetOutput());
      vtkActor actor1 = new vtkActor();
      actor1.SetMapper(mapper1); 
      vtkPolyDataMapper mapper2 = new vtkPolyDataMapper();
      mapper2.SetInputData(transformPD2.GetOutput());
      vtkActor actor2 = new vtkActor();
      actor2.SetMapper(mapper2);
      vtkPolyDataMapper mapper3 = new vtkPolyDataMapper();
      mapper3.SetInputData(transformPD3.GetOutput());
      vtkActor actor3 = new vtkActor();
      actor3.SetMapper(mapper3);

      // Adds actor to renderer, render window, and interactor
      renderer.AddActor(actor1);
      renderer.AddActor(actor2);
      renderer.AddActor(actor3);
      renderWindow.AddRenderer(renderer);
      renderWindowInteractor.SetRenderWindow(renderWindow);

      // Join actors  
      appender.AddInputData(transformPD1.GetOutput());
      appender.AddInputData(transformPD2.GetOutput());
      appender.AddInputData(transformPD3.GetOutput());
      appender.Update();

      // Add the actors to the scene
      writer.SetInputData(appender.GetOutput());
      writer.Update();
      writer.Write();
    }
  }
  
  public void writeVertexPointToVtkFile(String filename, List<double[]> pointsList) {

    vtkPoints points = new vtkPoints();
    vtkCellArray vertices = new vtkCellArray();
    
    ListIterator<double[]> pointsIt = pointsList.listIterator();
    while(pointsIt.hasNext()) {
      // Generate a start point
      double[] startPoint = pointsIt.next();
      // Insert a point
      int id = points.InsertNextPoint(startPoint);
      vertices.InsertNextCell(1);
      vertices.InsertCellPoint(id);
    }
    vtkPolyData pointsPolydata  = new vtkPolyData();
    pointsPolydata.SetPoints(points);
    pointsPolydata.SetVerts(vertices);

    vtkPolyDataWriter writer = new vtkPolyDataWriter();
    writer.SetFileName(filename);
    writer.SetInputData(pointsPolydata);
    writer.Update();
    writer.Write();
  }

  /**
   * Returns the list of vertices located at the tip of this surface discontinuity.
   * @return the surfaceTip
   */
  public List<Vertex> getSurfaceTip() {
    return this.surfaceTip;
  }

  /**
   * Sets the list of vertices located at the tip of this surface discontinuity.
   * @param surfaceTip the surfaceTip to set
   */
  public void setSurfaceTip(List<Vertex> surfaceTip) {
    this.surfaceTip = surfaceTip;
  }

  /**
   * Returns the provided List of the points used for DCM (Displacement Correlation Method) computations for 
   * each vertex located at the tip of this surface discontinuity.
   * @return the provided List of the points used for DCM (Displacement Correlation Method) computations for 
   * each vertex located at the tip of this surface discontinuity.
   */
  public List<double[]> getVerticesDisplacementCorrelationMethodPoints() {
    return verticesDisplacementCorrelationMethodPoints;
  }
  
  /**
   * Sets the provided List of the points used for DCM (Displacement Correlation Method) computations for 
   * each vertex located at the tip of this surface discontinuity.
   * @param verticesDisplacementCorrelationMethodPoints the provided List to set
   */
  public void setVerticesDisplacementCorrelationMethodPoints(List<double[]> verticesDisplacementCorrelationMethodPoints) {
    this.verticesDisplacementCorrelationMethodPoints = verticesDisplacementCorrelationMethodPoints;
  }

  /**
   * Adds the provided point to the list of the points used for DCM (Displacement Correlation Method) computations for 
   * each vertex located at the tip of this surface discontinuity.
   * @param point The provided point to add
   */
  public void addVerticesDisplacementCorrelationMethodPoint(double[] point) {
    this.verticesDisplacementCorrelationMethodPoints.add(point);
  }

  /**
   * Returns the 3D surface geometry of this surface discontinuity.
   * @return the surfaceGeometry
   */
  public Surface3d getSurfaceGeometry() {
    return surfaceGeometry;
  }

  /**
   * Sets the 3D surface geometry of this surface discontinuity.
   * @param surfaceGeometry the surfaceGeometry to set
   */
  public void setSurfaceGeometry(Surface3d surfaceGeometry) {
    this.surfaceGeometry = surfaceGeometry;
  }

  /**
   * Returns the path of the vtk file containing the surface discontinuity
   * @return the surface discontinuity input file name
   */
  public String getSurface() {
    return surface;
  }
  
  /**
   * Computes the global displacement jump vector at provided point on surface discontinuity using the GXFEM approximation.
   * The displacement jump is computed as the enriched part of displacement approximation.
   * @param point The provided point on surface discontinuity.
   * @return The displacement jump vector at provided point.
   */
  public IVector getGlobalDisplacementJumpAt(double[] point) {
    Element elm = this.getElementWhereDisplacementJumpOccurs(point);
    GFemElement element = (GFemElement) elm;
    
    double[] naturalCoords = element.getNaturalCoords(new IPoint3d(point)).getCoords();
    
    //int pointIsAbove = this.getGeometryHandler().pointAbove(new Point_3(point[0], point[1], point[2]));
    
    IMatrix shape = ((EnrichedShape) element.getShape()).getShapeFunction(naturalCoords, element);
    IMatrix n = element.getAnalysisModel().getStateVariablesOperator(null, shape, null);

    IVector variables = new IVector(n.getNumCol());
    IVector stdVariables = new IVector(variables.getSize());
    IVector enrVariables = new IVector(variables.getSize());
    stdVariables.zero();
    enrVariables.zero();
    int cont = 0;
    for (int i = 0; i < element.getIncidence().size(); i++) {
      for (int j = 0; j < element.getIncidence().get(i).getNode().getNodeValues(Node.STATE_VARIABLE).getSize(); j++) {
        variables.addElement(cont, element.getIncidence().get(i).getNode().getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(j));
        String dofLabel = element.getIncidence().get(i).getNode().getNodeValues(Node.DOF_LABELS).getStringPointValue(j);
        if (dofLabel.startsWith("D")) {
          stdVariables.addElement(cont, element.getIncidence().get(i).getNode().getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(j));
        } else if (dofLabel.startsWith("Branch") || dofLabel.startsWith("Sign")) {
          enrVariables.addElement(cont, element.getIncidence().get(i).getNode().getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(j));
        }
        cont++;
      }
    }

    //IVector displacement = n.mul(variables);
    //IVector stdDisplacement = n.mul(stdVariables);
    IVector enrDisplacement = n.mul(enrVariables);
    
    /*System.out.println("///////////////////////////////////////////////////////////////////////////////////////// ");
    System.out.println("===> Total displacement at point " + point[0] + " "+ point[1] + " " + point[2] + " " + " = " + displacement.toString());
    System.out.println("Standard part of displacement at " + point[0] + " "+ point[1] + " " + point[2] + " " + " = " + stdDisplacement.toString());
    System.out.println("Enriched part of displacement at " + point[0] + " "+ point[1] + " " + point[2] + " " + " = " + enrDisplacement.toString());
    System.out.println("======> The displacement jump at " + point[0] + " "+ point[1] + " " + point[2] + " " + " = " + enrDisplacement.toString());
    System.out.println("======> The point is above crack " + " = " + pointIsAbove);
    System.out.println("///////////////////////////////////////////////////////////////////////////////////////// ");*/
    
    return enrDisplacement;
  }
  
  
  /**
   * Returns the element where the displacement jump occurs.
   * @param point The provided point inside element where the displacement jump occurs.
   * @return The element where the displacement jump occurs.
   */
  public Element getElementWhereDisplacementJumpOccurs(double[] point) {
    Element solutionElement = null;
    List<Element> potentialElements = new ArrayList<Element>();
    ListIterator<Element> elms = this.elemDiscontinuity.listIterator();
    while (elms.hasNext()) {
      Element elm = elms.next();
      List<Element> neighbors = this.getNeighborsOf(elm);
      potentialElements.addAll(neighbors);
      potentialElements.add(elm);
    }
    Set<Element> hs = new HashSet<Element>();
    hs.addAll(potentialElements);
    potentialElements.clear();
    potentialElements.addAll(hs);
    
    ListIterator<Element> potElms = potentialElements.listIterator();
    boolean stop = false;
    while (potElms.hasNext() && !stop) {
      Element elm = potElms.next();
      if (this.isInsideTetrahedron(point, elm) || this.isOnTetrahedronBoundaries(point, elm)) {
        int separated = (int) elm.getElementValues("mTetrahedronIsSeparated");
        int partSeparated = (int) elm.getElementValues("mTetrahedronIsPartiallySeparated");
        if (separated == 1 || partSeparated == 1) {
          solutionElement = elm;
          stop = true;
        } 
      }
    }
    return solutionElement;
  }
  
  
  
  /**
   * Returns the list of neighbors of provided element.
   * @param elm The provided element.
   * @return the List of neighbors of provided element.
   */
  public List<Element> getNeighborsOf(Element elm) {
    List<Element> neighbors = new ArrayList<Element>();
    ListIterator<ElementNode> nodes = elm.getIncidence().listIterator();
    while(nodes.hasNext()) {
      Node node = nodes.next().getNode();
      @SuppressWarnings("unchecked")
      List<Element> elmsList = ((List<Element>) node.getNodeValues().get("ELEMENTS_I_BELONG_TO"));
      ListIterator<Element> elms = elmsList.listIterator();
      while (elms.hasNext()) {
        Element elmNeighbor = elms.next();
        if (!neighbors.contains(elmNeighbor)) {
          neighbors.add(elmNeighbor);
        }
      }
    }
    if (neighbors.contains(elm)) {
      neighbors.remove(elm);
    }
    return neighbors;
  }
  
  /**
   * Test if the provided point is inside the provided tetrahedron.
   * @param point The provided point.
   * @param tetrahedron The provided tetrahedron.
   * @return True if the provided point is inside the provided tetrahedron and false if it isn't.
   */
  public boolean isInsideTetrahedron(double[] point, Element tetrahedron) {
    IMatrix jacobyMatrix = tetrahedron.getCartesianNodalCoordsMatrix();
    IVector vector = new IVector(4);
    vector.setAllElements(1.0); 
    IMatrix columnMatrix = new IMatrix(4, 1);
    columnMatrix.setColumn(0, vector);
    jacobyMatrix.followedByAtLeft(columnMatrix); 
    double j = jacobyMatrix.determinantLu();
    
    double x1 = tetrahedron.getIncidence().get(0).getNode().getX();
    double y1 = tetrahedron.getIncidence().get(0).getNode().getY();
    double z1 = tetrahedron.getIncidence().get(0).getNode().getZ();
    
    double x2 = tetrahedron.getIncidence().get(1).getNode().getX();
    double y2 = tetrahedron.getIncidence().get(1).getNode().getY();
    double z2 = tetrahedron.getIncidence().get(1).getNode().getZ();
    
    double x3 = tetrahedron.getIncidence().get(2).getNode().getX();
    double y3 = tetrahedron.getIncidence().get(2).getNode().getY();
    double z3 = tetrahedron.getIncidence().get(2).getNode().getZ();
    
    double x4 = tetrahedron.getIncidence().get(3).getNode().getX();
    double y4 = tetrahedron.getIncidence().get(3).getNode().getY();
    double z4 = tetrahedron.getIncidence().get(3).getNode().getZ();
    
    double[][] a1A = {{x2, y2, z2}, {x3, y3, z3}, {x4, y4, z4}};
    IMatrix a1M = new IMatrix(a1A);
    double a1 = (1 / j) * a1M.determinantLu();
    
    double[][] a2A = {{x1, y1, z1}, {x3, y3, z3}, {x4, y4, z4}};
    IMatrix a2M = new IMatrix(a2A);
    double a2 = (-1 / j) * a2M.determinantLu();
    
    double[][] a3A = {{x1, y1, z1}, {x2, y2, z2}, {x4, y4, z4}};
    IMatrix a3M = new IMatrix(a3A);
    double a3 = (1 / j) * a3M.determinantLu();
    
    double[][] a4A = {{x1, y1, z1}, {x2, y2, z2}, {x3, y3, z3}};
    IMatrix a4M = new IMatrix(a4A);
    double a4 = (-1 / j) * a4M.determinantLu();
    
    double[][] b1A = {{1, y2, z2}, {1, y3, z3}, {1, y4, z4}};
    IMatrix b1M = new IMatrix(b1A);
    double b1 = (-1 / j) * b1M.determinantLu();
    
    double[][] b2A = {{1, y1, z1}, {1, y3, z3}, {1, y4, z4}};
    IMatrix b2M = new IMatrix(b2A);
    double b2 = (1 / j) * b2M.determinantLu();
    
    double[][] b3A = {{1, y1, z1}, {1, y2, z2}, {1, y4, z4}};
    IMatrix b3M = new IMatrix(b3A);
    double b3 = (-1 / j) * b3M.determinantLu();
    
    double[][] b4A = {{1, y1, z1}, {1, y2, z2}, {1, y3, z3}};
    IMatrix b4M = new IMatrix(b4A);
    double b4 = (1 / j) * b4M.determinantLu();
    
    double[][] c1A = {{1, x2, z2}, {1, x3, z3}, {1, x4, z4}};
    IMatrix c1M = new IMatrix(c1A);
    double c1 = (1 / j) * c1M.determinantLu();
    
    double[][] c2A = {{1, x1, z1}, {1, x3, z3}, {1, x4, z4}};
    IMatrix c2M = new IMatrix(c2A);
    double c2 = (-1 / j) * c2M.determinantLu();
    
    double[][] c3A = {{1, x1, z1}, {1, x2, z2}, {1, x4, z4}};
    IMatrix c3M = new IMatrix(c3A);
    double c3 = (1 / j) * c3M.determinantLu();
    
    double[][] c4A = {{1, x1, z1}, {1, x2, z2}, {1, x3, z3}};
    IMatrix c4M = new IMatrix(c4A);
    double c4 = (-1 / j) * c4M.determinantLu();
    
    double[][] d1A = {{1, x2, y2}, {1, x3, y3}, {1, x4, y4}};
    IMatrix d1M = new IMatrix(d1A);
    double d1 = (-1 / j) * d1M.determinantLu();
    
    double[][] d2A = {{1, x1, y1}, {1, x3, y3}, {1, x4, y4}};
    IMatrix d2M = new IMatrix(d2A);
    double d2 = (1 / j) * d2M.determinantLu();
    
    double[][] d3A = {{1, x1, y1}, {1, x2, y2}, {1, x4, y4}};
    IMatrix d3M = new IMatrix(d3A);
    double d3 = (-1 / j) * d3M.determinantLu();
    
    double[][] d4A = {{1, x1, y1}, {1, x2, y2}, {1, x3, y3}};
    IMatrix d4M = new IMatrix(d4A);
    double d4 = (1 / j) * d4M.determinantLu();
    
    double x = point[0];
    double y = point[1];
    double z = point[2];
    
    double a = a1 + (b1 * x) + (c1 * y) + (d1 * z); 
    double b = a2 + (b2 * x) + (c2 * y) + (d2 * z);
    double c = a3 + (b3 * x) + (c3 * y) + (d3 * z);
    double d = a4 + (b4 * x) + (c4 * y) + (d4 * z);
    
    boolean isInside = false;
    
    if ((a >=0 && a <= 1) && (b >=0 && b <= 1) && (c >=0 && c <= 1) && (d >=0 && d <= 1)) {
      isInside = true;
    }
    
    return isInside;
  }
  
  /**
   * Test if the provided point is on the provided tetrahedron boundaries.
   * @param point The provided point.
   * @param tetrahedron The provided tetrahedron.
   * @return True if the provided point is on the provided tetrahedron boundaries and false if it isn't.
   */
  public boolean isOnTetrahedronBoundaries(double[] point, Element tetrahedron) {
    IPoint3d vCoords1 = tetrahedron.getIncidence().get(0).getNode().getPoint();
    IPoint3d vCoords2 = tetrahedron.getIncidence().get(1).getNode().getPoint();
    IPoint3d vCoords3 = tetrahedron.getIncidence().get(2).getNode().getPoint();
    IPoint3d vCoords4 = tetrahedron.getIncidence().get(3).getNode().getPoint();
    
    Vertex vtx1 = new Vertex();
    vtx1.setLabel(0);
    vtx1.setCoords(vCoords1);
    Vertex vtx2 = new Vertex();
    vtx2.setLabel(1);
    vtx2.setCoords(vCoords2);
    Vertex vtx3 = new Vertex();
    vtx3.setLabel(2);
    vtx3.setCoords(vCoords3);
    Vertex vtx4 = new Vertex();
    vtx4.setLabel(3);
    vtx4.setCoords(vCoords4);
    
    Facet facet1 = new Facet();
    facet1.setLabel(0);
    facet1.addVertex(vtx1);
    facet1.addVertex(vtx2);
    facet1.addVertex(vtx3);
    FacetEdge edge_12 = new FacetEdge();
    edge_12.addVertex(vtx1);
    edge_12.addVertex(vtx2);
    FacetEdge edge_23 = new FacetEdge();
    edge_23.addVertex(vtx2);
    edge_23.addVertex(vtx3);
    FacetEdge edge_31 = new FacetEdge();
    edge_31.addVertex(vtx3);
    edge_31.addVertex(vtx1);
    facet1.addEdge(edge_12);
    facet1.addEdge(edge_23);
    facet1.addEdge(edge_31);
    
    Facet facet2 = new Facet();
    facet2.setLabel(1);
    facet2.addVertex(vtx3);
    facet2.addVertex(vtx1);
    facet2.addVertex(vtx4);
    FacetEdge edge_14 = new FacetEdge();
    edge_14.addVertex(vtx1);
    edge_14.addVertex(vtx4);
    FacetEdge edge_43 = new FacetEdge();
    edge_43.addVertex(vtx4);
    edge_43.addVertex(vtx3);
    facet2.addEdge(edge_31);
    facet2.addEdge(edge_14);
    facet2.addEdge(edge_43);
    
    Facet facet3 = new Facet();
    facet3.setLabel(2);
    facet3.addVertex(vtx1);
    facet3.addVertex(vtx2);
    facet3.addVertex(vtx4);
    FacetEdge edge_24 = new FacetEdge();
    edge_24.addVertex(vtx2);
    edge_24.addVertex(vtx4);
    FacetEdge edge_41 = new FacetEdge();
    edge_41.addVertex(vtx4);
    edge_41.addVertex(vtx1);
    facet3.addEdge(edge_12);
    facet3.addEdge(edge_24);
    facet3.addEdge(edge_41);
    
    Facet facet4 = new Facet();
    facet4.setLabel(3);
    facet4.addVertex(vtx2);
    facet4.addVertex(vtx3);
    facet4.addVertex(vtx4);
    FacetEdge edge_34 = new FacetEdge();
    edge_34.addVertex(vtx3);
    edge_34.addVertex(vtx4);
    FacetEdge edge_42 = new FacetEdge();
    edge_42.addVertex(vtx4);
    edge_42.addVertex(vtx2);
    facet4.addEdge(edge_23);
    facet4.addEdge(edge_34);
    facet4.addEdge(edge_42);
    
    boolean result = false;
    if (facet1.pointLiesInsideMe(point) || facet2.pointLiesInsideMe(point) 
        || facet3.pointLiesInsideMe(point) || facet4.pointLiesInsideMe(point)) {
      result = true;
    }
    
    return result;
  }
  
  /**
   * Test if the provided point is inside this surface discontinuity.
   * @param point The provided point.
   * @return True if the provided point is inside this surface discontinuity and false if it isn't.
   */
  public boolean pointLiesInsideMe(double[] point) {
    boolean result = false;
    ListIterator<Facet> facets = this.getSurfaceGeometry().getMyFacets().listIterator();
    while (facets.hasNext() && !result) {
      Facet facet = facets.next();
      if (facet.pointLiesInsideMe(point)) {
        result = true;
      }
    }
    return result;
  }
  
  /**
   * Test if the provided point is inside the dominion (tetrahedral mesh).
   * @param point The provided point.
   * @return True if the provided point is inside the dominion (tetrahedral mesh) and false if it isn't.
   */
  public boolean pointLiesInsideDominion(double[] point) {
    boolean result = false;
    ListIterator<Element> elms = this.elemDiscontinuity.listIterator();
    while (elms.hasNext() && !result) {
      Element elm = elms.next();
      if (this.isInsideTetrahedron(point, elm) || this.isOnTetrahedronBoundaries(point, elm)) {
        result = true;
      }
    }
    return result;
  }
  
  /**
   * Returns the element of the solid mesh that owns the provided point.
   * @param point The provided point.
   * @return The element of the solid mesh that owns the provided point.
   */
  public Element getElementThatOwnsPoint(double[] point) {
    Element element = null;
    boolean findElement = false;
    ListIterator<Element> elms = this.elemDiscontinuity.listIterator();
    while (elms.hasNext() && !findElement) {
      Element elm = elms.next();
      if (this.isInsideTetrahedron(point, elm) || this.isOnTetrahedronBoundaries(point, elm)) {
        findElement = true;
        element = elm;
      }
    }
    return element;
  }
  
  /**
   * Test if the provided point is inside any facet that belongs to this surface discontinuity
   * and returns the facet that contains the provided point.
   * @param point The provided point.
   * @return The facet that contains the provided point.
   */
  public Facet getFacetThatContainsPoint(double[] point) {
    Facet result = null;
    ListIterator<Facet> facets = this.getSurfaceGeometry().getMyFacets().listIterator();
    while (facets.hasNext() && result == null) {
      Facet facet = facets.next();
      if (facet.pointLiesInsideMe(point)) {
        result = facet;
      }
    }
    return result;
  }
  
  public List<Double[]> computeSiFsAtSurfaceTip() {
    List<Double[]> sIFsAtVertices = new ArrayList<Double[]>();
    DisplacementCorrelationMethod dcm = new DisplacementCorrelationMethod();
    double nu = this.elemDiscontinuity.get(0).getDegenerations().get(0).getMaterial().getMaterialValues(Material.POISSON);
    double E = this.elemDiscontinuity.get(0).getDegenerations().get(0).getMaterial().getMaterialValues(Material.ELASTICITY);
    double kapa = 3.0 - (4.0 * nu);
    double G = (E) / (2.0 * (1.0 + nu));
    dcm.setG(G);
    dcm.setKapa(kapa);
    ListIterator<Vertex> vertices = this.getSurfaceTip().listIterator();
    while (vertices.hasNext()) {
      Vertex vertex = vertices.next();
      ListIterator<Facet> myFacets = vertex.getFacetsIbelongTo().listIterator();
      double sumLength = 0;
      while (myFacets.hasNext()) {
        Facet facet = myFacets.next();
        sumLength = sumLength + Math.sqrt(facet.getMyArea());
      }
      double length = sumLength / vertex.getFacetsIbelongTo().size();
      IVector pt = vertex.getCoords().toVector();
      double ra = 0.3 * length;
      double rb = 2.0 * ra;
      dcm.setRa(ra);
      dcm.setRb(rb);
      IVector pa = vertex.getConormalVector().scaleVector(-ra);
      IVector pb = vertex.getConormalVector().scaleVector(-rb);
      double[] pga = pt.add2(pa).toDoubleArray();
      IVector globalDispJumpRa = this.getGlobalDisplacementJumpAt(pga);
      double[] pgb = pt.add2(pb).toDoubleArray();
      IVector globalDispJumpRb = this.getGlobalDisplacementJumpAt(pgb);
      
      IMatrix rotation = new IMatrix(3, 3);
      rotation.setRow(0, vertex.getConormalVector().toDoubleArray());
      rotation.setRow(1, vertex.getNormalVector().toDoubleArray());
      rotation.setRow(2, vertex.getTangentVector().toDoubleArray());
      
      IVector localDispJumpRa = rotation.mul(globalDispJumpRa);
      IVector localDispJumpRb = rotation.mul(globalDispJumpRb);
      
      dcm.setU1ra(localDispJumpRa.getElement(0)); 
      dcm.setU2ra(localDispJumpRa.getElement(1));
      dcm.setU3ra(localDispJumpRa.getElement(2));
      
      dcm.setU1rb(localDispJumpRb.getElement(0)); 
      dcm.setU2rb(localDispJumpRb.getElement(1));
      dcm.setU3rb(localDispJumpRb.getElement(2));
      
      double K_I = dcm.getK_I();
      double K_II = dcm.getK_II();
      double K_III = dcm.getK_III();
      
      Double[] sIFs = new Double[3];
      sIFs[0] = K_I;
      sIFs[1] = K_II;
      sIFs[2] = K_III;
      sIFsAtVertices.add(sIFs);
    }
    return sIFsAtVertices;
  }
  
  public List<Double[]> computeLinearLeastSquareSiFsAtPlanarSurfaceTip() {
    List<Double[]> sIFsAtVertices = new ArrayList<Double[]>();
    DisplacementCorrelationMethodLinearLeastSquare dcm = new DisplacementCorrelationMethodLinearLeastSquare();
    double nu = this.elemDiscontinuity.get(0).getDegenerations().get(0).getMaterial().getMaterialValues(Material.POISSON);
    double E = this.elemDiscontinuity.get(0).getDegenerations().get(0).getMaterial().getMaterialValues(Material.ELASTICITY);
    double kapa = 3.0 - (4.0 * nu);
    double G = (E) / (2.0 * (1.0 + nu));
    dcm.setG(G);
    dcm.setKapa(kapa);
    ListIterator<Vertex> vertices = this.getSurfaceTip().listIterator();
    while (vertices.hasNext()) {
      /////////////////
      List<IPoint3d> dataPoints = new ArrayList<IPoint3d>();
      /////////////////
      Vertex vertex = vertices.next();
      ListIterator<Facet> myFacets = vertex.getFacetsIbelongTo().listIterator();
      double sumLength = 0;
      while (myFacets.hasNext()) {
        Facet facet = myFacets.next();
        sumLength = sumLength + Math.sqrt(facet.getMyArea());
      }
      double facetCharacteristicLength = sumLength / vertex.getFacetsIbelongTo().size();
      IVector pt = vertex.getCoords().toVector();
      double ra = 0.5 * facetCharacteristicLength;
      IVector pa = vertex.getConormalVector().scaleVector(-ra);
      double[] pga = pt.add2(pa).toDoubleArray();
      
      double tetraCharacteristicLength = 0;
      Element elmThatOwnsVertex = this.getElementThatOwnsPoint(vertex.getCoords().getCoords());
      if (elmThatOwnsVertex == null) {
        tetraCharacteristicLength = Math.pow(this.getVolumeOfTetra4(this.elements.get(0)), 1.0 / 3.0);
      } else {
        tetraCharacteristicLength = Math.pow(this.getVolumeOfTetra4(elmThatOwnsVertex), 1.0 / 3.0);
      }
      
      
      while (ra <= 2.5 * tetraCharacteristicLength && this.pointLiesInsideDominion(pga)) {
        
        dcm.addR(ra);

        IVector globalDispJumpRa = this.getGlobalDisplacementJumpAt(pga);

        Facet currentFacet = this.getFacetThatContainsPoint(pga);
        IVector currentFacetNormalVector = null;
        if (currentFacet != null) {
          currentFacetNormalVector = currentFacet.getNormalVector();
        } else {
          currentFacetNormalVector = vertex.getNormalVector();
        }

        if (globalDispJumpRa.dot(currentFacetNormalVector) < 0) {
          globalDispJumpRa.scale(-1);
        }
        
        IMatrix rotation = new IMatrix(3, 3);
        rotation.setRow(0, vertex.getConormalVector().toDoubleArray());
        rotation.setRow(1, vertex.getNormalVector().toDoubleArray());
        rotation.setRow(2, vertex.getTangentVector().toDoubleArray());
        
        IVector localDispJumpRa = rotation.mul(globalDispJumpRa);
        dcm.addU1r(localDispJumpRa.getElement(0));
        dcm.addU2r(localDispJumpRa.getElement(1));
        dcm.addU3r(localDispJumpRa.getElement(2));
        
        ////////////
        double y = Math.sqrt((2.0 * Math.PI) / ra) * ((G) / (kapa + 1.0)) * localDispJumpRa.getElement(1);
        double x = ra;
        IPoint3d dataPoint = new IPoint3d();
        dataPoint.setX(x);
        dataPoint.setY(y);
        dataPoints.add(dataPoint);
        ////////////
        
        ra = 1.1 * ra;
        pa = vertex.getConormalVector().scaleVector(-ra);
        pga = pt.add2(pa).toDoubleArray();
      }
      //////////////
      if (!dataPoints.isEmpty()) {
        this.writeDcmTipVertices(vertex, dataPoints);
      }
      //////////////
      dcm.computeSiFs();
      
      double K_I = dcm.getK_I();
      double K_II = dcm.getK_II();
      double K_III = dcm.getK_III();
      
      Double[] sIFs = new Double[3];
      sIFs[0] = K_I;
      sIFs[1] = K_II;
      sIFs[2] = K_III;
      sIFsAtVertices.add(sIFs);
      
    }
    
    return sIFsAtVertices;
  }
  
  public List<Double[]> computeLinearLeastSquareSiFsAtNonPlanarSurfaceTip() {
    List<Double[]> sIFsAtVertices = new ArrayList<Double[]>();
    DisplacementCorrelationMethodLinearLeastSquare dcm = new DisplacementCorrelationMethodLinearLeastSquare();
    double nu = this.elemDiscontinuity.get(0).getDegenerations().get(0).getMaterial().getMaterialValues(Material.POISSON);
    double E = this.elemDiscontinuity.get(0).getDegenerations().get(0).getMaterial().getMaterialValues(Material.ELASTICITY);
    double kapa = 3.0 - (4.0 * nu);
    double G = (E) / (2.0 * (1.0 + nu));
    dcm.setG(G);
    dcm.setKapa(kapa);
    ListIterator<Vertex> vertices = this.getSurfaceTip().listIterator();
    while (vertices.hasNext()) {
      /////////////////
      List<IPoint3d> dataPoints = new ArrayList<IPoint3d>();
      /////////////////
      Vertex vertex = vertices.next();
      
      double tetraCharacteristicLength = 0;
      Element elmThatOwnsVertex = this.getElementThatOwnsPoint(vertex.getCoords().getCoords());
      if (elmThatOwnsVertex == null) {
        tetraCharacteristicLength = Math.pow(this.getVolumeOfTetra4(this.elements.get(0)), 1.0 / 3.0);
      } else {
        tetraCharacteristicLength = Math.pow(this.getVolumeOfTetra4(elmThatOwnsVertex), 1.0 / 3.0);
      }
      
      List<Double> raList = new ArrayList<Double>();
      
      /*List<Facet> myFacetsWithNeighbors = new ArrayList<Facet>();
      ListIterator<Facet> myFacets = vertex.getFacetsIbelongTo().listIterator();
      while (myFacets.hasNext()) {
        Facet facet = myFacets.next();
        myFacetsWithNeighbors.add(facet);
        myFacetsWithNeighbors.addAll(facet.getMyNeighbors());
      }
      List<Facet> myFacetsWithNeighbors2 = new ArrayList<Facet>();
      ListIterator<Facet> myFacets2 = myFacetsWithNeighbors.listIterator();
      while (myFacets2.hasNext()) {
        Facet facet = myFacets2.next();
        myFacetsWithNeighbors2.add(facet);
        myFacetsWithNeighbors2.addAll(facet.getMyNeighbors());
      }
      List<Facet> myFacetsWithNeighbors3 = new ArrayList<Facet>();
      ListIterator<Facet> myFacets3 = myFacetsWithNeighbors2.listIterator();
      while (myFacets3.hasNext()) {
        Facet facet = myFacets3.next();
        myFacetsWithNeighbors3.add(facet);
        myFacetsWithNeighbors3.addAll(facet.getMyNeighbors());
      }
      Set<Facet> hs1 = new HashSet<Facet>(); 
      hs1.addAll(myFacetsWithNeighbors3);
      myFacetsWithNeighbors3.clear();
      myFacetsWithNeighbors3.addAll(hs1);
      
      ListIterator<Facet> facets = myFacetsWithNeighbors3.listIterator();*/
      ListIterator<Facet> facets = this.getSurfaceGeometry().getMyFacets().listIterator();
      while (facets.hasNext()) {
        Facet facet = facets.next();
        // Finds the intersection between two planes
        // Normal vector of plane 1: the tangent vector of vertex
        IVector n1 = vertex.getTangentVector();
        // Point on the plane 1: the vertex coordinates
        IPoint3d p1 = vertex.getCoords();
        // Normal vector of plane 2: the normal vector of facet
        IVector n2 = facet.getNormalVector();
        // Point on the plane 2: the centroid of the facet
        IPoint3d p2 = facet.getMyCentroid();
        // Plane's intersection normal vector
        IVector a_int = n1.cross(n2);
        IVector n_int = new IVector(3);
        n_int.normalize(a_int);
        
        // Creates a list of near intersection points between planes 1 and 2
        List<IPoint3d> nearIntersectionPoints = new ArrayList<IPoint3d>();
        nearIntersectionPoints.add(facet.getMyCentroid());
        ListIterator<Vertex> myVertices = facet.getMyVertices().listIterator();
        while (myVertices.hasNext()) {
          Vertex vtx = myVertices.next();
          nearIntersectionPoints.add(vtx.getCoords());
        }
        ListIterator<FacetEdge> myEdges = facet.getMyEdges().listIterator();
        while (myEdges.hasNext()) {
          FacetEdge edge = myEdges.next();
          nearIntersectionPoints.add(edge.getMyMidPoint());
        }
        // Creates a list of points located inside of the current facet and on the intersection of planes 1 and 2
        List<IPoint3d> insideFacetPoints = new ArrayList<IPoint3d>();
        ListIterator<IPoint3d> nearIntersectionPointsListIterator = nearIntersectionPoints.listIterator();
        while (nearIntersectionPointsListIterator.hasNext()) {
          IPoint3d nearPoint = nearIntersectionPointsListIterator.next();
          IPoint3d intersectionPoint = this.pointOnIntersectionOfTwoPlanes(p1, n1, p2, n2, nearPoint);
          double tolerance = 2.0E-4;
          if (facet.pointLiesInsideMe(intersectionPoint.getCoords())) {
            insideFacetPoints.add(intersectionPoint);
            double ra = p1.distance(intersectionPoint);
            if (ra > tolerance) {
              raList.add(ra);
            }
          }
        }
      }
      
      Set<Double> hs2 = new HashSet<Double>();
      hs2.addAll(raList);
      raList.clear();
      raList.addAll(hs2);
      Collections.sort(raList);
      if (raList.contains(new Double(0))) {
        raList.remove(0);
      }
      
      boolean stop = false;
      IVector pt = vertex.getCoords().toVector();
      ListIterator<Double> raListIterator = raList.listIterator();
      while (raListIterator.hasNext() && !stop) {
        double ra = raListIterator.next();
        IVector pa = vertex.getConormalVector().scaleVector(-ra);
        double[] pga = pt.add2(pa).toDoubleArray();
        
        if (ra <= 2.5 * tetraCharacteristicLength && this.pointLiesInsideDominion(pga)) {
          dcm.addR(ra);

          IVector globalDispJumpRa = this.getGlobalDisplacementJumpAt(pga);

          Facet currentFacet = this.getFacetThatContainsPoint(pga);
          IVector currentFacetNormalVector = null;
          if (currentFacet != null) {
            currentFacetNormalVector = currentFacet.getNormalVector();
          } else {
            currentFacetNormalVector = vertex.getNormalVector();
          }

          if (globalDispJumpRa.dot(currentFacetNormalVector) < 0) {
            globalDispJumpRa.scale(-1);
          }

          IMatrix rotation = new IMatrix(3, 3);
          rotation.setRow(0, vertex.getConormalVector().toDoubleArray());
          rotation.setRow(1, vertex.getNormalVector().toDoubleArray());
          rotation.setRow(2, vertex.getTangentVector().toDoubleArray());

          IVector localDispJumpRa = rotation.mul(globalDispJumpRa);
          dcm.addU1r(localDispJumpRa.getElement(0));
          dcm.addU2r(localDispJumpRa.getElement(1));
          dcm.addU3r(localDispJumpRa.getElement(2));

          ////////////
          double y = Math.sqrt((2.0 * Math.PI) / ra) * ((G) / (kapa + 1.0)) * localDispJumpRa.getElement(1);
          double x = ra;
          IPoint3d dataPoint = new IPoint3d();
          dataPoint.setX(x);
          dataPoint.setY(y);
          dataPoints.add(dataPoint);
          ////////////
        } else {
          stop = true;
        }
      }
      //////////////
      if (!dataPoints.isEmpty()) {
        this.writeDcmTipVertices(vertex, dataPoints);
      }
      //////////////
      dcm.computeSiFs();
      
      double K_I = dcm.getK_I();
      double K_II = dcm.getK_II();
      double K_III = dcm.getK_III();
      
      Double[] sIFs = new Double[3];
      sIFs[0] = K_I;
      sIFs[1] = K_II;
      sIFs[2] = K_III;
      sIFsAtVertices.add(sIFs);
    }
    
    return sIFsAtVertices;
  }
  
  public List<Double[]> computeLinearLeastSquareSiFsAtNonPlanarSurfaceTip1() {
    List<Double[]> sIFsAtVertices = new ArrayList<Double[]>();
    DisplacementCorrelationMethodLinearLeastSquare dcm = new DisplacementCorrelationMethodLinearLeastSquare();
    double nu = this.elemDiscontinuity.get(0).getDegenerations().get(0).getMaterial().getMaterialValues(Material.POISSON);
    double E = this.elemDiscontinuity.get(0).getDegenerations().get(0).getMaterial().getMaterialValues(Material.ELASTICITY);
    double kapa = 3.0 - (4.0 * nu);
    double G = (E) / (2.0 * (1.0 + nu));
    dcm.setG(G);
    dcm.setKapa(kapa);
    ListIterator<Vertex> vertices = this.getSurfaceTip().listIterator();
    while (vertices.hasNext()) {
      /////////////////
      List<IPoint3d> dataPoints = new ArrayList<IPoint3d>();
      /////////////////
      Vertex vertex = vertices.next();
      
      double tetraCharacteristicLength = 0;
      Element elmThatOwnsVertex = this.getElementThatOwnsPoint(vertex.getCoords().getCoords());
      if (elmThatOwnsVertex == null) {
        tetraCharacteristicLength = Math.pow(this.getVolumeOfTetra4(this.elements.get(0)), 1.0 / 3.0);
      } else {
        tetraCharacteristicLength = Math.pow(this.getVolumeOfTetra4(elmThatOwnsVertex), 1.0 / 3.0);
      }
      
      List<Double> raList = new ArrayList<Double>();
      Map<Double, IPoint3d> map = new HashMap<Double, IPoint3d>();
      
      //ListIterator<Facet> myFacets = vertex.getFacetsIbelongTo().listIterator();
      /*List<Facet> myFacetsWithNeighbors = new ArrayList<Facet>();
        while (myFacets.hasNext()) {
        Facet facet = myFacets.next();
        myFacetsWithNeighbors.add(facet);
        myFacetsWithNeighbors.addAll(facet.getMyNeighbors());
      }
      List<Facet> myFacetsWithNeighbors2 = new ArrayList<Facet>();
      ListIterator<Facet> myFacets2 = myFacetsWithNeighbors.listIterator();
      while (myFacets2.hasNext()) {
        Facet facet = myFacets2.next();
        myFacetsWithNeighbors2.add(facet);
        myFacetsWithNeighbors2.addAll(facet.getMyNeighbors());
      }
      List<Facet> myFacetsWithNeighbors3 = new ArrayList<Facet>();
      ListIterator<Facet> myFacets3 = myFacetsWithNeighbors2.listIterator();
      while (myFacets3.hasNext()) {
        Facet facet = myFacets3.next();
        myFacetsWithNeighbors3.add(facet);
        myFacetsWithNeighbors3.addAll(facet.getMyNeighbors());
      }
      Set<Facet> hs1 = new HashSet<Facet>(); 
      hs1.addAll(myFacetsWithNeighbors3);
      myFacetsWithNeighbors3.clear();
      myFacetsWithNeighbors3.addAll(hs1);*/
      
      //ListIterator<Facet> facets = myFacetsWithNeighbors3.listIterator();
      ListIterator<Facet> facets = this.getSurfaceGeometry().getMyFacets().listIterator();
      while (facets.hasNext()) {
        Facet facet = facets.next();
        // Finds the intersection between two planes
        // Normal vector of plane 1: the tangent vector of vertex
        IVector n1 = vertex.getTangentVector();
        // Point on the plane 1: the vertex coordinates
        IPoint3d p1 = vertex.getCoords();
        // Normal vector of plane 2: the normal vector of facet
        IVector n2 = facet.getNormalVector();
        // Point on the plane 2: the centroid of the facet
        IPoint3d p2 = facet.getMyCentroid();
        /*// Plane's intersection normal vector
        IVector a_int = n1.cross(n2);
        IVector n_int = new IVector(3);
        n_int.normalize(a_int);*/
        
        // Creates a list of near intersection points between planes 1 and 2
        List<IPoint3d> nearIntersectionPoints = new ArrayList<IPoint3d>();
        nearIntersectionPoints.add(facet.getMyCentroid());
        ListIterator<Vertex> myVertices = facet.getMyVertices().listIterator();
        while (myVertices.hasNext()) {
          Vertex vtx = myVertices.next();
          nearIntersectionPoints.add(vtx.getCoords());
        }
        ListIterator<FacetEdge> myEdges = facet.getMyEdges().listIterator();
        while (myEdges.hasNext()) {
          FacetEdge edge = myEdges.next();
          nearIntersectionPoints.add(edge.getMyMidPoint());
          nearIntersectionPoints.addAll(edge.getAlignedPointsOnMe(10));
        }
        // Creates a list of points located inside of the current facet and on the intersection of planes 1 and 2
        // Additionally the points will be inside the first layer of solid tetrahedrons.
        List<IPoint3d> insideFacetPoints = new ArrayList<IPoint3d>();
        ListIterator<IPoint3d> nearIntersectionPointsListIterator = nearIntersectionPoints.listIterator();
        while (nearIntersectionPointsListIterator.hasNext()) {
          IPoint3d nearPoint = nearIntersectionPointsListIterator.next();
          IPoint3d intersectionPoint = this.pointOnIntersectionOfTwoPlanes(p1, n1, p2, n2, nearPoint);
          double tolerance = 2.0E-4;
          if (facet.pointLiesInsideMe(intersectionPoint.getCoords()) 
              && (this.isInsideTetrahedron(intersectionPoint.getCoords(), elmThatOwnsVertex)
              || this.isOnTetrahedronBoundaries(intersectionPoint.getCoords(), elmThatOwnsVertex))) {
            insideFacetPoints.add(intersectionPoint);
            double ra = p1.distance(intersectionPoint);
            if (ra > tolerance) {
              raList.add(ra);
              map.put(ra, intersectionPoint);
            }
          }
        }
      }
      
      Set<Double> hs2 = new HashSet<Double>();
      hs2.addAll(raList);
      raList.clear();
      raList.addAll(hs2);
      Collections.sort(raList);
      if (raList.contains(new Double(0))) {
        raList.remove(0);
      }
      
      boolean stop = false;
      //IVector pt = vertex.getCoords().toVector();
      ListIterator<Double> raListIterator = raList.listIterator();
      while (raListIterator.hasNext() && !stop) {
        double ra = raListIterator.next();
        /*IVector pa = vertex.getConormalVector().scaleVector(-ra);
        double[] pga = pt.add2(pa).toDoubleArray();*/
        IPoint3d ptG = map.get(ra);
        double[] pga = ptG.getCoords();
        
        if (ra <= 2.5 * tetraCharacteristicLength && this.pointLiesInsideDominion(pga)) {
          dcm.addR(ra);
          
          this.addVerticesDisplacementCorrelationMethodPoint(pga); 

          IVector globalDispJumpRa = this.getGlobalDisplacementJumpAt(pga);

          Facet currentFacet = this.getFacetThatContainsPoint(pga);
          IVector currentFacetNormalVector = null;
          if (currentFacet != null) {
            currentFacetNormalVector = currentFacet.getNormalVector();
          } else {
            currentFacetNormalVector = vertex.getNormalVector();
          }

          if (globalDispJumpRa.dot(currentFacetNormalVector) < 0) {
            globalDispJumpRa.scale(-1);
          }

          IMatrix rotation = new IMatrix(3, 3);
          rotation.setRow(0, vertex.getConormalVector().toDoubleArray());
          rotation.setRow(1, vertex.getNormalVector().toDoubleArray());
          rotation.setRow(2, vertex.getTangentVector().toDoubleArray());

          IVector localDispJumpRa = rotation.mul(globalDispJumpRa);
          dcm.addU1r(localDispJumpRa.getElement(0));
          dcm.addU2r(localDispJumpRa.getElement(1));
          dcm.addU3r(localDispJumpRa.getElement(2));

          ////////////
          double y = Math.sqrt((2.0 * Math.PI) / ra) * ((G) / (kapa + 1.0)) * localDispJumpRa.getElement(1);
          double x = ra;
          IPoint3d dataPoint = new IPoint3d();
          dataPoint.setX(x);
          dataPoint.setY(y);
          dataPoints.add(dataPoint);
          ////////////
        } else {
          stop = true;
        }
      }
      //////////////
      if (!dataPoints.isEmpty()) {
        this.writeDcmTipVertices(vertex, dataPoints);
      }
      //////////////
      dcm.computeSiFs();
      
      double K_I = dcm.getK_I();
      double K_II = dcm.getK_II();
      double K_III = dcm.getK_III();
      
      Double[] sIFs = new Double[3];
      sIFs[0] = K_I;
      sIFs[1] = K_II;
      sIFs[2] = K_III;
      sIFsAtVertices.add(sIFs);
    }
    
    this.writeDcmPoints(this.getVerticesDisplacementCorrelationMethodPoints()); 
    
    return sIFsAtVertices;
  }
  
  public List<Double[]> computeLinearLeastSquareSiFsAtNonPlanarSurfaceTip2() {
    List<Double[]> sIFsAtVertices = new ArrayList<Double[]>();
    DisplacementCorrelationMethodLinearLeastSquare dcm = new DisplacementCorrelationMethodLinearLeastSquare();
    double nu = this.elemDiscontinuity.get(0).getDegenerations().get(0).getMaterial().getMaterialValues(Material.POISSON);
    double E = this.elemDiscontinuity.get(0).getDegenerations().get(0).getMaterial().getMaterialValues(Material.ELASTICITY);
    double kapa = 3.0 - (4.0 * nu);
    double G = (E) / (2.0 * (1.0 + nu));
    dcm.setG(G);
    dcm.setKapa(kapa);
    ListIterator<Vertex> vertices = this.getSurfaceTip().listIterator();
    while (vertices.hasNext()) {
      List<IPoint3d> dataPoints = new ArrayList<IPoint3d>();
      Vertex vertex = vertices.next();
      
      Element elmThatOwnsVertex = this.getElementThatOwnsPoint(vertex.getCoords().getCoords());
      
      List<Double> raList = new ArrayList<Double>();
      Map<Double, IPoint3d> map = new HashMap<Double, IPoint3d>();
      
      ListIterator<Facet> facets = this.getSurfaceGeometry().getMyFacets().listIterator();
      while (facets.hasNext()) {
        Facet facet = facets.next();
        // Finds the intersection between two planes
        // Normal vector of plane 1: the tangent vector of vertex
        IVector n1 = vertex.getTangentVector();
        // Point on the plane 1: the vertex coordinates
        IPoint3d p1 = vertex.getCoords();
        // Normal vector of plane 2: the normal vector of facet
        IVector n2 = facet.getNormalVector();
        // Point on the plane 2: the centroid of the facet
        IPoint3d p2 = facet.getMyCentroid();
        
        // Creates a list of near intersection points between planes 1 and 2
        List<IPoint3d> nearIntersectionPoints = new ArrayList<IPoint3d>();
        nearIntersectionPoints.add(facet.getMyCentroid());
        ListIterator<Vertex> myVertices = facet.getMyVertices().listIterator();
        while (myVertices.hasNext()) {
          Vertex vtx = myVertices.next();
          nearIntersectionPoints.add(vtx.getCoords());
        }
        ListIterator<FacetEdge> myEdges = facet.getMyEdges().listIterator();
        while (myEdges.hasNext()) {
          FacetEdge edge = myEdges.next();
          nearIntersectionPoints.add(edge.getMyMidPoint());
          nearIntersectionPoints.addAll(edge.getAlignedPointsOnMe(10));
        }
        // Creates a list of points located inside of the current facet and on the intersection of planes 1 and 2
        // Additionally the points will be inside the first layer of solid tetrahedrons.
        List<IPoint3d> insideFacetPoints = new ArrayList<IPoint3d>();
        ListIterator<IPoint3d> nearIntersectionPointsListIterator = nearIntersectionPoints.listIterator();
        while (nearIntersectionPointsListIterator.hasNext()) {
          IPoint3d nearPoint = nearIntersectionPointsListIterator.next();
          IPoint3d intersectionPoint = this.pointOnIntersectionOfTwoPlanes(p1, n1, p2, n2, nearPoint);
          double tolerance = 2.0E-4;
          if (facet.pointLiesInsideMe(intersectionPoint.getCoords())) {
            insideFacetPoints.add(intersectionPoint);
            double ra = p1.distance(intersectionPoint);
            if (ra > tolerance) {
              Double rA = new Double(ra); 
              raList.add(rA);
              map.put(rA, intersectionPoint);
            }
          }
        }
      }
      
      Set<Double> hs2 = new HashSet<Double>();
      hs2.addAll(raList);
      raList.clear();
      raList.addAll(hs2);
      Collections.sort(raList);
      if (raList.contains(new Double(0))) {
        raList.remove(0);
      }
      
      int solidEnrichedLayer = 0;
      Element oldElm = elmThatOwnsVertex;
      ListIterator<Double> raListIterator = raList.listIterator();
      while (raListIterator.hasNext()) {
        double ra = raListIterator.next();
        IPoint3d ptG = map.get(ra);
        double[] pga = ptG.getCoords();
        if (this.pointLiesInsideDominion(pga)) {
          Element currentElmThatHasPga = this.getElementThatOwnsPoint(pga);
          if (!currentElmThatHasPga.equals(oldElm)) {
            solidEnrichedLayer++;
            oldElm = currentElmThatHasPga;
          }
          if (solidEnrichedLayer >= 2 && solidEnrichedLayer <= 5) {
            dcm.addR(ra);
            
            this.addVerticesDisplacementCorrelationMethodPoint(pga); 

            IVector globalDispJumpRa = this.getGlobalDisplacementJumpAt(pga);

            Facet currentFacet = this.getFacetThatContainsPoint(pga);
            IVector currentFacetNormalVector = null;
            if (currentFacet != null) {
              currentFacetNormalVector = currentFacet.getNormalVector();
            } else {
              currentFacetNormalVector = vertex.getNormalVector();
            }

            if (globalDispJumpRa.dot(currentFacetNormalVector) < 0) {
              globalDispJumpRa.scale(-1);
            }

            IMatrix rotation = new IMatrix(3, 3);
            rotation.setRow(0, vertex.getConormalVector().toDoubleArray());
            rotation.setRow(1, vertex.getNormalVector().toDoubleArray());
            rotation.setRow(2, vertex.getTangentVector().toDoubleArray());

            IVector localDispJumpRa = rotation.mul(globalDispJumpRa);
            dcm.addU1r(localDispJumpRa.getElement(0));
            dcm.addU2r(localDispJumpRa.getElement(1));
            dcm.addU3r(localDispJumpRa.getElement(2));

            double y = Math.sqrt((2.0 * Math.PI) / ra) * ((G) / (kapa + 1.0)) * localDispJumpRa.getElement(1);
            double x = ra;
            IPoint3d dataPoint = new IPoint3d();
            dataPoint.setX(x);
            dataPoint.setY(y);
            dataPoints.add(dataPoint);
          }
        } 
      }
      
      if (!dataPoints.isEmpty()) {
        this.writeDcmTipVertices(vertex, dataPoints);
      }
     
      dcm.computeSiFs();
      
      double K_I = dcm.getK_I();
      double K_II = dcm.getK_II();
      double K_III = dcm.getK_III();
      
      Double[] sIFs = new Double[3];
      sIFs[0] = K_I;
      sIFs[1] = K_II;
      sIFs[2] = K_III;
      sIFsAtVertices.add(sIFs);
    }
    
    this.writeDcmPoints(this.getVerticesDisplacementCorrelationMethodPoints()); 
    
    return sIFsAtVertices;
  }
  
  /**
   * Returns the volume of a provided linear tetrahedron (four-nodes tetrahedron).
   * @param tetra4 The provided linear tetrahedron (four-nodes tetrahedron).
   * @return The volume of a provided linear tetrahedron (four-nodes tetrahedron).
   */
  public double getVolumeOfTetra4(Element tetra4) {
    GFemElement element = (GFemElement) tetra4;
    
    IMatrix nodesCoords = element.getCartesianNodalCoordsMatrix();
    double x1 = nodesCoords.getElement(0, 0);
    double y1 = nodesCoords.getElement(0, 1);
    double z1 = nodesCoords.getElement(0, 2);
    double x2 = nodesCoords.getElement(1, 0);
    double y2 = nodesCoords.getElement(1, 1);
    double z2 = nodesCoords.getElement(1, 2);
    double x3 = nodesCoords.getElement(2, 0);
    double y3 = nodesCoords.getElement(2, 1);
    double z3 = nodesCoords.getElement(2, 2);
    double x4 = nodesCoords.getElement(3, 0);
    double y4 = nodesCoords.getElement(3, 1);
    double z4 = nodesCoords.getElement(3, 2);
    
    IMatrix j = new IMatrix(4, 4);
    j.setElement(0, 0, 1.0);
    j.setElement(1, 0, x1);
    j.setElement(2, 0, y1);
    j.setElement(3, 0, z1);
    
    j.setElement(0, 1, 1.0);
    j.setElement(1, 1, x2);
    j.setElement(2, 1, y2);
    j.setElement(3, 1, z2);
    
    j.setElement(0, 2, 1.0);
    j.setElement(1, 2, x3);
    j.setElement(2, 2, y3);
    j.setElement(3, 2, z3);
    
    j.setElement(0, 3, 1.0);
    j.setElement(1, 3, x4);
    j.setElement(2, 3, y4);
    j.setElement(3, 3, z4);
    
    double volume = (1.0 / 6.0) * j.determinantLu(); 
    
    return volume;
  }
  
  private void writeDcmTipVertices(Vertex vtx, List<IPoint3d> dataPoints) {
      // define output filename
      StringBuilder sbBaseFileName = new StringBuilder();
      String initialPath = this.solid.substring(0, this.solid.length() - 11);
      sbBaseFileName.append(initialPath).append(File.separator).append("RESULTS").append(File.separator).append("DCM").append(File.separator);
      File directory = new File(String.valueOf(sbBaseFileName));
      if (!directory.exists()) {
        directory.mkdir();
      }
      StringBuilder completeFilename = new StringBuilder(sbBaseFileName);
      completeFilename.append("Vertex-");
      completeFilename.append(vtx.getLabel());
      completeFilename.append(".png");
      
      XYSeriesApplication demo = new XYSeriesApplication("DCM Plot");
      demo.saveChartAsPNG(completeFilename.toString(), "Vertex-" + vtx.getLabel(), "DCM data", dataPoints);
  }
  
  private void writeDcmPoints(List<double[]> points) { 
    // define output filename
    StringBuilder sbBaseFileName = new StringBuilder();
    String initialPath = this.solid.substring(0, this.solid.length() - 11);
    sbBaseFileName.append(initialPath).append(File.separator).append("RESULTS").append(File.separator).append("SURFACE_DISCONTINUITY").append(File.separator);
    File directory = new File(String.valueOf(sbBaseFileName));
    if (!directory.exists()) {
      directory.mkdir();
    }
    StringBuilder completeFilename = new StringBuilder(sbBaseFileName);
    completeFilename.append("Vertices_DCM_Points");
    completeFilename.append(".vtk");
    
    this.writeVertexPointToVtkFile(completeFilename.toString(), points);
  }
  
  /**
   * Computes the resultant point located on the intersection of two provided planes. The provided planes are
   * defined by a point and a normal. The resultant point will be as near as possible of the provided point p0.
   * @param p1 The point located on the provided plane 1
   * @param n1 The normal of the provided plane 1
   * @param p2 The point located on the provided plane 2
   * @param n2 The normal of the provided plane 2
   * @param p0 The provided point which is desired to be as near as possible of the resultant point.
   * @return The resultant point located on the intersection of two provided planes and near of the provided point p0.
   * @see http://tbirdal.blogspot.com.br/
   */
  public IPoint3d pointOnIntersectionOfTwoPlanes(IPoint3d p1, IVector n1, IPoint3d p2, IVector n2, IPoint3d p0) {
    //Test if the planes are parallel or coincident
    IVector n1Normalized = new IVector(3);
    n1Normalized.normalize(n1);
    IVector n2Normalized = new IVector(3);
    n2Normalized.normalize(n2);
    
    double a1 = n1Normalized.getElement(0);
    double b1 = n1Normalized.getElement(1);
    double c1 = n1Normalized.getElement(2);
    
    double a2 = n2Normalized.getElement(0);
    double b2 = n2Normalized.getElement(1);
    double c2 = n2Normalized.getElement(2);
    
    IPoint3d pointResultant = null;
    
    if (a1 == a2 && b1 == b2 && c1 == c2) {
      System.out.println("*** ERROR: The Planes are parallel or coincident!!! ***");
    } else {
      IMatrix m = new IMatrix(5,5);
      m.setZero();
      m.setElement(0, 0, 2.0);
      m.setElement(1, 1, 2.0);
      m.setElement(2, 2, 2.0);
      m.setElement(0, 3, n1.getElement(0));
      m.setElement(1, 3, n1.getElement(1));
      m.setElement(2, 3, n1.getElement(2));
      m.setElement(0, 4, n2.getElement(0));
      m.setElement(1, 4, n2.getElement(1));
      m.setElement(2, 4, n2.getElement(2));
      m.setElement(3, 0, n1.getElement(0));
      m.setElement(3, 1, n1.getElement(1));
      m.setElement(3, 2, n1.getElement(2));
      m.setElement(4, 0, n2.getElement(0));
      m.setElement(4, 1, n2.getElement(1));
      m.setElement(4, 2, n2.getElement(2));
      
      double v1 = 2.0 * p0.getX();
      double v2 = 2.0 * p0.getY();
      double v3 = 2.0 * p0.getZ();
      double v4 = p1.toVector().dot(n1);
      double v5 = p2.toVector().dot(n2);
      IVector v = new IVector(5);
      v.setElement(0, v1);
      v.setElement(1, v2);
      v.setElement(2, v3);
      v.setElement(3, v4);
      v.setElement(4, v5);
      
      LinearEquationSystems le = new LinearEquationSystems();
      le.setAMatrix(m);
      le.setBVector(v);
      le.croutSolver();
      IVector result = le.getXVector();
      
      pointResultant = new IPoint3d(result.getElement(0), result.getElement(1), result.getElement(2));
    }
    
    return pointResultant;
  }

  /**
   * Returns the List of branch function enriched nodes to represent this discontinuity.
   * @return The List of branch function enriched nodes to represent this discontinuity.
   */
  public ArrayList<Node> getBranchFunctionEnrichedNodes() {
    return branchFunctionEnrichedNodes;
  }

  /**
   * Returns the List of sign function enriched nodes to represent this discontinuity.
   * @return The List of sign function enriched nodes to represent this discontinuity.
   */
  public ArrayList<Node> getSignFunctionEnrichedNodes() {
    return signFunctionEnrichedNodes;
  }
  
}
