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

import CGAL.Kernel.Point_3;
import CGAL.Kernel.Segment_3;
import br.ufmg.dees.insane.geometry.surface3d.Facet;
import br.ufmg.dees.insane.geometry.surface3d.Surface3d;
import br.ufmg.dees.insane.geometry.surface3d.Vertex;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.BranchEnrichment3D;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.SignEnrichment3D;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Vector;
import jeigen.DenseMatrix;
import vtk.vtkActor;
import vtk.vtkAppendPolyData;
import vtk.vtkArrowSource;
import vtk.vtkMath;
import vtk.vtkMatrix4x4;
import vtk.vtkPolyDataMapper;
import vtk.vtkPolyDataWriter;
import vtk.vtkRenderWindow;
import vtk.vtkRenderWindowInteractor;
import vtk.vtkRenderer;
import vtk.vtkTransform;
import vtk.vtkTransformPolyDataFilter;

import static jeigen.Shortcuts.eye;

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
  
  /** List of elements that interact with this discontinuity. */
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
   * The default constructor of class SurfaceDiscontinuityByGfem.
   */
  public SurfaceDiscontinuityByGfem() {
    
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
    this.buildCrack();
    this.buildSurfaceDiscontinuityTip();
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
    this.update();
  }
  
  /**
   * Builds the tip border of this surface discontinuity. Computes the orthonormal basis vectors
   * (normal, conormal and tangent vectors) for the vertices located at tip.
   */
  private void buildSurfaceDiscontinuityTip() {
    this.surfaceTip = new ArrayList<Vertex>();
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
  
  public void writeVertexTangentVectorsToVtkFile(String filename, double scale) {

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
  
  public void writeVertexConormalVectorsToVtkFile(String filename, double scale) {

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

  /**
   * Returns the list of vertices located at the tip of this surface discontinuity.
   * @return the surfaceTip
   */
  public List<Vertex> getSurfaceTip() {
    return surfaceTip;
  }

  /**
   * Sets the list of vertices located at the tip of this surface discontinuity.
   * @param surfaceTip the surfaceTip to set
   */
  public void setSurfaceTip(List<Vertex> surfaceTip) {
    this.surfaceTip = surfaceTip;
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
  
}
