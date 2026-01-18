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

import br.ufmg.dees.insane.geometry.surface3d.Facet;
import br.ufmg.dees.insane.geometry.surface3d.FacetEdge;
import br.ufmg.dees.insane.geometry.surface3d.Surface3d;
import br.ufmg.dees.insane.geometry.surface3d.Vertex;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.io.BufferedInputStream;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.Vector;

import org.netlib.util.doubleW;

import CGAL.AABB_tree.AABB_tree_Polyhedron_3_Facet_handle;
import CGAL.AABB_tree.AABB_tree_Segment_3_soup;
import CGAL.AABB_tree.AABB_tree_Triangle_3_soup;
import CGAL.AABB_tree.Object;
import CGAL.AABB_tree.Object_and_Integer;
import CGAL.AABB_tree.Object_and_Polyhedron_3_Facet_handle;
import CGAL.AABB_tree.Point_and_Integer;
import CGAL.Advancing_front_surface_reconstruction.CGAL_Advancing_front_surface_reconstruction;
import CGAL.Kernel.Bounded_side;
import CGAL.Kernel.CGAL_Kernel;
import CGAL.Kernel.Point_3;
import CGAL.Kernel.Segment_3;
import CGAL.Kernel.Triangle_3;
import CGAL.Kernel.Vector_3;
import CGAL.Polygon_mesh_processing.CGAL_Polygon_mesh_processing;
import CGAL.Polygon_mesh_processing.Side_of_triangle_mesh;
import CGAL.Polyhedron_3.Polyhedron_3;
import CGAL.Polyhedron_3.Polyhedron_3_Facet_handle;
import CGAL.Polyhedron_3.Polyhedron_3_Facet_iterator;
import CGAL.Polyhedron_3.Polyhedron_3_Halfedge_around_facet_circulator;
import CGAL.Polyhedron_3.Polyhedron_3_Halfedge_handle;
import CGAL.Polyhedron_3.Polyhedron_3_Point_iterator;
import CGAL.Polyhedron_3.Polyhedron_3_Vertex_handle;
import hep.aida.tfloat.ref.FloatHistogram1D;
import vtk.vtkCellArray;
import vtk.vtkIdList;
import vtk.vtkNativeLibrary;
import vtk.vtkPoints;
import vtk.vtkPolyData;
import vtk.vtkPolyDataWriter;
import vtk.vtkTetra;
import vtk.vtkUnstructuredGrid;
import vtk.vtkUnstructuredGridReader;
import vtk.vtkUnstructuredGridWriter;

/**
 * The purpose of this class is handling the geometric computation of an 
 * explicit surface discontinuity which cuts a solid 3D mesh. The cut surface 
 * is composed by plane triangular elements.
 * @author Kelson Wolff & Roque Pitangueira
 * @since April, 2017
 * @see "http://journals.ub.uni-heidelberg.de/index.php/emcl-pp/article/view/17635"
 * @see "http://nbn-resolving.de/urn:nbn:de:bsz:16-emclpp-176351"
 *
 */
public class DiscontinuityGeometryHandler3D {

  private Vector<Integer> ConnectTetrahedron_t;
  private Vector<Point_3> m_objectPoints;
  private Vector<Vector<Integer>> m_objectConnectTetrahedra;
  private Vector<Integer> m_globalFaceIdHasNeighbourWithglobalFaceId;
  public Vector<Triangle_3> m_objectTriangles;
  public Vector<Triangle_3> m_cutTriangles;
  public Vector<Integer> m_pointIdsAbove;
  private Vector<Integer> m_objectSplitSegmentIds;
  public Vector<Integer> m_objectTriangleIdsThatIntersectWithCut;
  public Vector<Integer> m_objectTetrahedraIdsThatIntersectWithCut;
  private Vector<Integer> m_branchEnrichedObjectPoints;
  private Vector<Integer> m_signEnrichedObjectPoints;
  private Vector<Integer> m_blendBranchEnrichedObjectPoints;
  public int m_numberOfSignEnrichedNodes;
  public int m_numberOfBranchEnrichedNodes;
  public int m_numberOfBlendBranchEnrichedNodes;
  private Vector<Vector<Integer>> m_objectConnectTetrahedraWithEnrichedNodes;
  private Vector<Point_3> m_intersectionPoints;
  private Vector<Integer> m_intersectionPointInObjectTetrahedronId;
  public Vector<Integer> m_intersectionPointInObjectTriangleId;
  public Vector<Integer> m_intersectionPointInObjectSegmentId;
  public Vector<Integer> m_intersectionPointInCutTriangleId;
  public Vector<Integer> m_intersectionPointInCutSegmentId;
  private Vector<Integer> m_intersectionPointAbove;
  public Vector<Segment_3> m_cutBoundary;
  public Vector<Triangle_3> m_cutBoundaryTriangles;
  public Vector<Integer> m_cutBoundaryInObjectTetrahedronId;
  public Vector<IMatrix> m_cutBoundaryTransformationMatrices; 
  private Vector<Vector<Integer>> m_triangulationOfCutObjectTetrahedronFacesConnectTriangle;
  private Vector<Integer> m_TriangleOfTriangulationAbove;
  private Vector<Integer> m_TriangleOfTriangulationInObjectTriangleId;
  private Vector<Integer> m_TriangleOfTriangulationInObjectTetrahedronId;
  private Surface3d surface3d;
  public Map<Integer, List<double[]>> trianglesError1 = new HashMap<Integer, List<double[]>>();
  /*INTERNAL DATA*/
  // define properties of the tetrahedra and triangles
  private static int numberOfNodesTriangle = 3;
  private static int numberOfNodesTetrahedron = 4;
  private static int[][] nodesOnTriangleEdges = {{0, 1}, {1, 2}, {2, 0}};
  private static int[][] edgesOnTriangleNodes = {{0, 2}, {0, 1}, {1, 2}};
  /*SOLID DATA*/
  private int[][] objectConnectTetrahedra;
  private int numberOfObjectPoints;
  private int numberOfObjectTetrahedra;
  private AABB_tree_Triangle_3_soup objectAaBbTree;
  private int [][] objectConnectTriangle;
  private int [][] objectConnectSegment;
  private Vector<Triangle_3> objectTriangles;
  private Vector<Segment_3> objectSegments;
  /*CUT DATA*/
  public List<Point_3> cutPointsList;
  
  /** Number of additional  branch enriched layers to be applied on branch enrichment. */
  private int numAddBranchEnrLayers;
  
  /**
   * The parameter 1 used for assess the quality of the geometric interaction between the cut and the solid.
   * It is set to false if the computational geometry computations between the cut and the solid are fine and true if it isn't.
   */
  private boolean treatGeometry1;
  
  /**
   * The parameter 2 used for assess the quality of the geometric interaction between the cut and the solid.
   * It is set to false if the computational geometry computations between the cut and the solid are fine and true if it isn't.
   */
  private boolean treatGeometry2;
  
  /**
   * The CGAL AABB_Tree tool for geometric computations of the
   * Surface Discontinuity.
   */
  private AABB_tree_Triangle_3_soup cutAaBbTree;
  
  /**
   * The multiplication factor (+1.0) or (-1.0) associated to the CCW phi orientation in regard to the Above or below position of a point.
   */
  private double phiCCWAboveFactor;
 
  /* Load VTK shared libraries (.dll) on startup, print message if not found */
  static {        
    if (!vtkNativeLibrary.LoadAllNativeLibraries()) {
      for (vtkNativeLibrary lib : vtkNativeLibrary.values()) {
        if (!lib.IsLoaded()) {
          System.out.println(lib.GetLibraryName() + " not loaded"); 
        }
      }

      System.out.println("Make sure the search path is correct: ");
      System.out.println(System.getProperty("java.library.path"));
    }
    vtkNativeLibrary.DisableOutputWindow(null);
  }

  public DiscontinuityGeometryHandler3D() {
    
  }
  
  public DiscontinuityGeometryHandler3D(double[] globalCrackFrontNormalVector, double phiCCWAboveFactor) {
    this.surface3d = new Surface3d();
    this.surface3d.setLabel("crack surface");
    IVector globalNormalVector = new IVector(globalCrackFrontNormalVector);
    this.surface3d.setGlobalSurfaceNormalVector(globalNormalVector);
    this.phiCCWAboveFactor = phiCCWAboveFactor;
  }
  
  /**
   * Initializes the internal parameters of the solid in class DiscontinuityGeometryHandler3D.
   * @param solid the name of the vtk file containing the solid to be cut
   */
  public void initSolid(String solid) throws IOException {
    this.setTreatGeometry1(false);
    this.setTreatGeometry2(false);
    /*GET OBJECT*/
    // define the reader, the grid, the points and the array, to receive information read from the vtk file
    vtkUnstructuredGridReader reader = new vtkUnstructuredGridReader();
    reader.SetFileName(solid.toString());
    reader.Update();
    vtkUnstructuredGrid myGrid = reader.GetOutput();
    
    // get the connect of the tetrahedra grid
    int numberOfCells = myGrid.GetNumberOfCells();
    objectConnectTetrahedra = new int[numberOfCells][numberOfNodesTetrahedron];
    numberOfObjectPoints = myGrid.GetNumberOfPoints();
    vtkCellArray myArray = myGrid.GetCells();
    getTetConnectFromVtkCellArray(myArray, numberOfNodesTetrahedron, objectConnectTetrahedra, numberOfCells, numberOfObjectPoints);
    numberOfObjectTetrahedra = numberOfCells;

    // receive the points of the tetrahedra grid
    vtkPoints myPoints = myGrid.GetPoints();
    double[][] objectPointsDouble = new double [numberOfObjectPoints][3];
    getPointsFromVtkCellArray(numberOfObjectPoints, myPoints, 1, objectPointsDouble);

    // delete the reader that it can be used for the triangle grid (the cut)
    reader.Delete();

    final int[][] nodesOnTetrahedronFaces = {{1, 2, 3}, {0, 3, 2}, {0, 1, 3}, {0, 2, 1}};
    final int[][] nodesOnTetrahedronEdges = {{0, 1}, {1, 2}, {0, 2}, {1, 3}, {0, 3}, {2, 3}};
    
    // write the connect of the object in two different ways - as triangle connect and segment connect
    objectConnectTriangle = new int [numberOfObjectTetrahedra * 4][3];
    objectConnectSegment = new int[numberOfObjectTetrahedra * 6][2];
    getConnectTriangleOfConnectTet(numberOfObjectTetrahedra, objectConnectTetrahedra, nodesOnTetrahedronFaces, objectConnectTriangle);
    getConnectSegmentOfConnectTet(numberOfObjectTetrahedra, objectConnectTetrahedra, nodesOnTetrahedronEdges, objectConnectSegment);

    if (m_objectConnectTetrahedra == null) {
      m_objectConnectTetrahedra = new Vector<Vector<Integer>>();
    } else {
      if (!m_objectConnectTetrahedra.isEmpty()) {
        m_objectConnectTetrahedra.clear();
      }
    }
    
    for (int objectTetrahedronId = 0; objectTetrahedronId < numberOfObjectTetrahedra; objectTetrahedronId++) {
      ConnectTetrahedron_t = new Vector<Integer>();
      ConnectTetrahedron_t.add(objectConnectTetrahedra[objectTetrahedronId][0]);
      ConnectTetrahedron_t.add(objectConnectTetrahedra[objectTetrahedronId][1]);    
      ConnectTetrahedron_t.add(objectConnectTetrahedra[objectTetrahedronId][2]);       
      ConnectTetrahedron_t.add(objectConnectTetrahedra[objectTetrahedronId][3]);
      m_objectConnectTetrahedra.add(ConnectTetrahedron_t);
    }

    // check which faces have neighbours
    Vector<Vector<Integer>> allSortedFaces = new Vector<Vector<Integer>>();
    allSortedFaces.setSize(numberOfObjectTetrahedra * 4);
    if (m_globalFaceIdHasNeighbourWithglobalFaceId == null) {
      m_globalFaceIdHasNeighbourWithglobalFaceId = new Vector<Integer>();
    } else {
      m_globalFaceIdHasNeighbourWithglobalFaceId.clear();
    }
    m_globalFaceIdHasNeighbourWithglobalFaceId.setSize(numberOfObjectTetrahedra * 4);
    for (int globalFaceId = 0; globalFaceId < numberOfObjectTetrahedra * 4; globalFaceId++) {
      Vector<Integer> currentFace = new Vector<Integer>(3);
      for (int nodeId = 0; nodeId < numberOfNodesTriangle; nodeId++) {
        currentFace.add(objectConnectTriangle[globalFaceId][nodeId]);
      }
      Collections.sort(currentFace);
      allSortedFaces.add(globalFaceId, currentFace);
      m_globalFaceIdHasNeighbourWithglobalFaceId.set(globalFaceId, -1);
    }
    for (int globalFaceId = 0; globalFaceId < numberOfObjectTetrahedra * 4; globalFaceId++) {
      boolean neighbourNotAssigned = m_globalFaceIdHasNeighbourWithglobalFaceId.get(globalFaceId) == -1;
      int currentGlobalFaceId = globalFaceId + 1;
      while (neighbourNotAssigned && currentGlobalFaceId < (numberOfObjectTetrahedra * 4)) {
        if ((allSortedFaces.get(globalFaceId)).get(0) == (allSortedFaces.get(currentGlobalFaceId)).get(0)
            && (allSortedFaces.get(globalFaceId)).get(1) == (allSortedFaces.get(currentGlobalFaceId)).get(1)
            && (allSortedFaces.get(globalFaceId)).get(2) == (allSortedFaces.get(currentGlobalFaceId)).get(2)) {
          m_globalFaceIdHasNeighbourWithglobalFaceId.set(globalFaceId, currentGlobalFaceId);
          m_globalFaceIdHasNeighbourWithglobalFaceId.set(currentGlobalFaceId, globalFaceId);
          neighbourNotAssigned = false;
        }
        currentGlobalFaceId++;
      }
    }

    // write the object as triangles and segments instead of tetrahedra
    objectTriangles = new Vector<Triangle_3>();
    objectSegments = new Vector<Segment_3>();
    getTrianglesFromConnectTriangleAndPointsDouble(numberOfObjectTetrahedra * 4, objectConnectTriangle, objectPointsDouble, objectTriangles);
    getSegmentsFromConnectSegmentAndPointsDouble(numberOfObjectTetrahedra * 6, objectConnectSegment, objectPointsDouble, objectSegments);
    if (m_objectTriangles == null) {
      m_objectTriangles = new Vector<Triangle_3>();
    } else {
      m_objectTriangles.clear();
    }
    this.m_objectTriangles.addAll(objectTriangles);

    // constructs AABB tree
    if (objectAaBbTree == null) {
      objectAaBbTree = new AABB_tree_Triangle_3_soup(objectTriangles.iterator());
    } else {
      objectAaBbTree.clear();
      objectAaBbTree.rebuild(objectTriangles.iterator());
    }
    
  }
  
  /**
   * Initializes the surface cut parameters of class DiscontinuityGeometryHandler3D.
   * @param surface the name of the vtk file containing the cutter surface
   * @param numAddBranchEnrLayers Number of additional  branch enriched layers to be applied on branch enrichment
   * @param numberOfBranchFunctions the number of branch enriched functions
   */
  public void initCut(String surface, int numAddBranchEnrLayers, int numberOfBranchFunctions) throws IOException {
    
    this.setTreatGeometry1(false);
    this.setTreatGeometry2(false);
    
    this.numAddBranchEnrLayers = numAddBranchEnrLayers;
     
    /*GET CUT*/
    vtkUnstructuredGrid myGrid = null;
    vtkPoints myPoints = null;
    vtkCellArray myArray = null;
    // define the reader, the grid, the points and the array, to receive information read from the vtk file
    vtkUnstructuredGridReader reader2 = null;
    try {
      BufferedInputStream readerAux = new BufferedInputStream(new FileInputStream(surface.toString()));
      if (readerAux.available() > 0) {
        reader2 = new vtkUnstructuredGridReader();
        reader2.SetFileName(surface.toString());
        reader2.Update();
        myGrid = reader2.GetOutput();
        myPoints = myGrid.GetPoints();
        myArray = myGrid.GetCells();
      } else {
        try {
          readerAux.wait(1000);
          System.out.println("=== The surface discontinuity file reader was woken after sleeping for 1 second ===");
        } catch (InterruptedException ex) {
          System.out.println("Error reading the surface discontinuity from vtk file");
        }
      }
      readerAux.close();
    } catch (FileNotFoundException e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
    }
    
    // get the connect of the cut in triangles
    int numberOfCells = myGrid.GetNumberOfCells();
    int[][] cutConnectTriangle = new int[numberOfCells][3];
    int ncutPoints = 0;
    int numberOfCutPoints = getTriangleConnectFromVtkCellArray(myArray, numberOfNodesTriangle, cutConnectTriangle, numberOfCells, ncutPoints);
    
    // get the points of the cut
    Vector<Point_3> cutPoints = new Vector<Point_3>();
    double[][] cutGridPoints = new double[numberOfCutPoints][3];
    if (cutPointsList == null) {
      cutPointsList = new ArrayList<Point_3>();
    } else {
      cutPointsList.clear();
    }
    getPointsFromVtkCellArray(numberOfCutPoints, myPoints, 1, cutGridPoints, cutPoints); 

    // clean up
    reader2.Delete();

    // write the triangle connect of the cut as segment connect
    int numberOfCutTriangles = numberOfCells;
    int[][] cutConnectSegment = new int[numberOfCutTriangles * 3][2];
    getConnectSegmentOfConnectTriangle(numberOfCutTriangles, cutConnectTriangle, cutConnectSegment);
    
    // creates a surface3d geometry for computation of crack (cut) tip normal, conormal and tangent vectors at vertices of crack (cut) surface.
    if (this.getSurface3d() == null) {
      this.surface3d = new Surface3d();
      this.surface3d.setLabel("crack surface");
    } else {
      this.surface3d.getMyFacets().clear();
      this.surface3d.getMyVertices().clear();
      this.surface3d.getMyTip().clear();
    }
    for (int i = 0; i < numberOfCutPoints; i++) {
      double x = cutGridPoints[i][0];
      double y = cutGridPoints[i][1];
      double z = cutGridPoints[i][2];
      Vertex vertex = new Vertex();
      vertex.setLabel(i);
      vertex.setCoords(new IPoint3d(x, y, z));
      this.surface3d.addVertex(vertex); 
    }
    
    for (int i = 0; i < numberOfCutTriangles; i++) {
      Facet facet = new Facet();
      facet.setLabel(i);
      facet.setMySurface3d(this.surface3d);
      Vertex a = this.surface3d.getMyVertices().get(cutConnectTriangle[i][0]);
      Vertex b = this.surface3d.getMyVertices().get(cutConnectTriangle[i][1]);
      Vertex c = this.surface3d.getMyVertices().get(cutConnectTriangle[i][2]);
      facet.addVertex(a);
      facet.addVertex(b);
      facet.addVertex(c);
      FacetEdge edgeAb = new FacetEdge();
      edgeAb.addVertex(a);
      edgeAb.addVertex(b);
      FacetEdge edgeBc = new FacetEdge();
      edgeBc.addVertex(b);
      edgeBc.addVertex(c);
      FacetEdge edgeCa = new FacetEdge();
      edgeCa.addVertex(c);
      edgeCa.addVertex(a);
      facet.addEdge(edgeAb);
      facet.addEdge(edgeBc);
      facet.addEdge(edgeCa);
      this.surface3d.addFacet(facet); 
      if (!a.getFacetsIbelongTo().contains(facet)) {
        a.addFacetIbelongTo(facet); 
      }
      if (!b.getFacetsIbelongTo().contains(facet)) {
        b.addFacetIbelongTo(facet); 
      }
      if (!c.getFacetsIbelongTo().contains(facet)) {
        c.addFacetIbelongTo(facet); 
      }
    }

    // write the cut as a vector of Triangle
    Vector<Triangle_3> cutTriangles = new Vector<Triangle_3>();
    Vector<Segment_3> cutSegments = new Vector<Segment_3>();
    getTrianglesFromConnectTriangleAndPointsDouble(numberOfCutTriangles, cutConnectTriangle, cutGridPoints, cutTriangles);
    getSegmentsFromConnectSegmentAndPointsDouble(numberOfCutTriangles * 3, cutConnectSegment, cutGridPoints, cutSegments);
    if (m_cutTriangles == null) {
      m_cutTriangles = new Vector<Triangle_3>();
    } else {
      m_cutTriangles.clear();
    }
    m_cutTriangles.addAll(cutTriangles);

    // get the neighbors of the cut cells
    int[][] cutNeighbours = new int[numberOfCutTriangles][3];
    ListIterator<Segment_3> cutSegmentIterator1 = cutSegments.listIterator();
    int cutSegment1Id = 0;
    while (cutSegmentIterator1.hasNext()) {
      Segment_3 cutSegment1 = cutSegmentIterator1.next();
      int cutTriangle1Id = cutSegment1Id / 3;
      cutNeighbours[cutTriangle1Id][cutSegment1Id % 3] = -1;
      ListIterator<Segment_3> cutSegmentIterator2 = cutSegments.listIterator();
      int cutSegment2Id = 0;
      while (cutSegmentIterator2.hasNext()) {
        Segment_3 cutSegment2 = cutSegmentIterator2.next();
        int cutTriangle2Id = cutSegment2Id / 3;
        if ((cutSegment1.equals(cutSegment2) || (cutSegment1.opposite()).equals(cutSegment2)) && cutSegment1Id != cutSegment2Id) {
          cutNeighbours[cutTriangle1Id][cutSegment1Id % 3] = cutTriangle2Id;
        }
        cutSegment2Id++;
      }
      cutSegment1Id++;
    }

    // construct AABB tree for the cut
    if (this.cutAaBbTree == null) {
      cutAaBbTree = new AABB_tree_Triangle_3_soup(cutTriangles.iterator());
    } else {
      cutAaBbTree.clear();
      cutAaBbTree.rebuild(cutTriangles.iterator());
    }
    

    /*CHECK WHICH NODES ARE ABOVE*/
    int[] pointsAbove = new int[numberOfObjectPoints];
    if (m_pointIdsAbove == null) {
      m_pointIdsAbove = new Vector<Integer>();
    } else {
      m_pointIdsAbove.clear();
    }
    isPointAbove2(this.m_objectPoints, cutAaBbTree, cutTriangles, pointsAbove, this.m_pointIdsAbove);
    for (int nodeId = 0; nodeId < numberOfObjectPoints; nodeId++) {
      if (pointsAbove[nodeId] == -1) {
        System.out.println("WATCH OUT the node " + nodeId + " lies on cut - code can't handle that!");
      }
    }

    /*CHECK WHICH CELLS ARE CUT AND HOW THEY ARE CUT*/
    if (m_objectSplitSegmentIds == null) {
      m_objectSplitSegmentIds = new Vector<Integer>();
    } else {
      m_objectSplitSegmentIds.clear();
    }
    if (m_objectTriangleIdsThatIntersectWithCut == null) {
      m_objectTriangleIdsThatIntersectWithCut = new Vector<Integer>();
    } else {
      m_objectTriangleIdsThatIntersectWithCut.clear();
    }
    if (m_objectTetrahedraIdsThatIntersectWithCut == null) {
      m_objectTetrahedraIdsThatIntersectWithCut = new Vector<Integer>();
    } else {
      m_objectTetrahedraIdsThatIntersectWithCut.clear();
    }
    
    final int[][] edgesOnTetrahedronFaces = {{1, 5, 3}, {4, 5, 2}, {0, 3, 4}, {2, 1, 0}};

    int[][] objectSegmentIsSplit = new int[numberOfObjectTetrahedra][6];
    int[][] objectTriangleIsSeparated = new int[numberOfObjectTetrahedra][4];
    int[][] objectTrianglePartiallySeparated = new int[numberOfObjectTetrahedra][4];
    int[] objectTetrahedronIsSeparated = new int[numberOfObjectTetrahedra];
    int[] objectTetrahedronPartiallySeparated = new int[numberOfObjectTetrahedra];
    
    getInformationAboutPartialAndCompleteCut(objectSegments, cutAaBbTree, edgesOnTetrahedronFaces,
        objectSegmentIsSplit, this.m_objectSplitSegmentIds,
        objectTriangleIsSeparated, objectTrianglePartiallySeparated, this.m_objectTriangleIdsThatIntersectWithCut,
        objectTetrahedronIsSeparated, objectTetrahedronPartiallySeparated, this.m_objectTetrahedraIdsThatIntersectWithCut);
    if (this.treatGeometry2()) {
      return;
    }
    
    /*Get the object tetrahedron neighbors for each object tetrahedron*/
    List<List<Integer>> mObjectPointsTetrahedraIBelongToList = new ArrayList<List<Integer>>();
    for (int k = 0; k < m_objectPoints.size(); k++) {
      List<Integer> mObjectTetrahedraIBelongTo = new ArrayList<Integer>();
      for (int i = 0; i < m_objectConnectTetrahedra.size(); i++) {
        Vector<Integer> mObjectConnectTetrahedron = m_objectConnectTetrahedra.get(i);
        for (int j = 0; j < mObjectConnectTetrahedron.size(); j++) {
          if (!mObjectTetrahedraIBelongTo.contains(i) && mObjectConnectTetrahedron.get(j) == k) {
            mObjectTetrahedraIBelongTo.add(i);
          }
        }
      }
      mObjectPointsTetrahedraIBelongToList.add(mObjectTetrahedraIBelongTo);
    }
    List<List<Integer>> mObjectTetrahedraNeighbors1 = new ArrayList<List<Integer>>();
    for (int i = 0; i < numberOfObjectTetrahedra; i++) {
      List<Integer> neighbors = new ArrayList<Integer>();
      Vector<Integer> mObjectConnectTetrahedron = m_objectConnectTetrahedra.get(i);
      for (int j = 0; j < mObjectConnectTetrahedron.size(); j++) {
        int tetrahedronPointId = mObjectConnectTetrahedron.get(j);
        ListIterator<Integer> tetrahedraList = mObjectPointsTetrahedraIBelongToList.get(tetrahedronPointId).listIterator();
        while (tetrahedraList.hasNext()) {
          int neighborId = tetrahedraList.next();
          if (!neighbors.contains(neighborId)) {
            neighbors.add(neighborId);
          }
        }
      }
      if (neighbors.contains(i)) {
        neighbors.remove((Integer)i);
      }
      mObjectTetrahedraNeighbors1.add(neighbors);
    }
    /////////////////////////////////////////////////////////////////////////////////// 13/01/2018
    List<List<Integer>> mObjectTetrahedraNeighbors2 = new ArrayList<List<Integer>>();
    for (int i = 0; i < numberOfObjectTetrahedra; i++) {
      List<Integer> neighbors = new ArrayList<Integer>();
      ListIterator<Integer> layer1NeighborsIds = mObjectTetrahedraNeighbors1.get(i).listIterator();
      while (layer1NeighborsIds.hasNext()) {
        int layer1NeighborId = layer1NeighborsIds.next();
        Vector<Integer> mObjectConnectTetrahedron = m_objectConnectTetrahedra.get(layer1NeighborId);
        for (int j = 0; j < mObjectConnectTetrahedron.size(); j++) {
          int tetrahedronPointId = mObjectConnectTetrahedron.get(j);
          ListIterator<Integer> tetrahedraList = mObjectPointsTetrahedraIBelongToList.get(tetrahedronPointId).listIterator();
          while (tetrahedraList.hasNext()) {
            int neighborId = tetrahedraList.next();
            if (!neighbors.contains(neighborId)) {
              neighbors.add(neighborId);
            }
          }
        }
        if (neighbors.contains(i)) {
          neighbors.remove((Integer)i);
        }
      }
      mObjectTetrahedraNeighbors2.add(neighbors);
    }
    
    List<List<Integer>> mObjectTetrahedraNeighbors3 = new ArrayList<List<Integer>>();
    for (int i = 0; i < numberOfObjectTetrahedra; i++) {
      List<Integer> neighbors = new ArrayList<Integer>();
      ListIterator<Integer> layer2NeighborsIds = mObjectTetrahedraNeighbors2.get(i).listIterator();
      while (layer2NeighborsIds.hasNext()) {
        int layer2NeighborId = layer2NeighborsIds.next();
        Vector<Integer> mObjectConnectTetrahedron = m_objectConnectTetrahedra.get(layer2NeighborId);
        for (int j = 0; j < mObjectConnectTetrahedron.size(); j++) {
          int tetrahedronPointId = mObjectConnectTetrahedron.get(j);
          ListIterator<Integer> tetrahedraList = mObjectPointsTetrahedraIBelongToList.get(tetrahedronPointId).listIterator();
          while (tetrahedraList.hasNext()) {
            int neighborId = tetrahedraList.next();
            if (!neighbors.contains(neighborId)) {
              neighbors.add(neighborId);
            }
          }
        }
        if (neighbors.contains(i)) {
          neighbors.remove((Integer)i);
        }
      }
      mObjectTetrahedraNeighbors3.add(neighbors);
    }
    
    List<List<Integer>> mObjectTetrahedraNeighbors4 = new ArrayList<List<Integer>>();
    for (int i = 0; i < numberOfObjectTetrahedra; i++) {
      List<Integer> neighbors = new ArrayList<Integer>();
      ListIterator<Integer> layer3NeighborsIds = mObjectTetrahedraNeighbors3.get(i).listIterator();
      while (layer3NeighborsIds.hasNext()) {
        int layer3NeighborId = layer3NeighborsIds.next();
        Vector<Integer> mObjectConnectTetrahedron = m_objectConnectTetrahedra.get(layer3NeighborId);
        for (int j = 0; j < mObjectConnectTetrahedron.size(); j++) {
          int tetrahedronPointId = mObjectConnectTetrahedron.get(j);
          ListIterator<Integer> tetrahedraList = mObjectPointsTetrahedraIBelongToList.get(tetrahedronPointId).listIterator();
          while (tetrahedraList.hasNext()) {
            int neighborId = tetrahedraList.next();
            if (!neighbors.contains(neighborId)) {
              neighbors.add(neighborId);
            }
          }
        }
        if (neighbors.contains(i)) {
          neighbors.remove((Integer)i);
        }
      }
      mObjectTetrahedraNeighbors4.add(neighbors);
    }
    /////////////////////////////////////////////////////////////////////////////////// 13/01/2018
    /*CHECK HOW THE OBJECT POINTS ARE ENRICHED*/
    Boolean[] objectPointIsSignEnriched = new Boolean[numberOfObjectPoints];
    Boolean[] objectPointIsBranchEnriched = new Boolean[numberOfObjectPoints];
    Boolean[] objectPointIsBlendBranchEnriched = new Boolean[numberOfObjectPoints];
    if (m_branchEnrichedObjectPoints == null) {
      m_branchEnrichedObjectPoints = new Vector<Integer>();
    } else {
      m_branchEnrichedObjectPoints.clear();
    }
    if (m_signEnrichedObjectPoints == null) {
      m_signEnrichedObjectPoints = new Vector<Integer>();
    } else {
      m_signEnrichedObjectPoints.clear();
    }
    if (m_blendBranchEnrichedObjectPoints == null) {
      m_blendBranchEnrichedObjectPoints = new Vector<Integer>();
    } else {
      m_blendBranchEnrichedObjectPoints.clear();
    }
     
    for (int objectTetrahedronId = 0; objectTetrahedronId < numberOfObjectTetrahedra; objectTetrahedronId++) {
      for (int pointId = 0; pointId < 4; pointId++) {
        objectPointIsSignEnriched[objectConnectTetrahedra[objectTetrahedronId][pointId]] = false;
        objectPointIsBranchEnriched[objectConnectTetrahedra[objectTetrahedronId][pointId]] = false;
        objectPointIsBlendBranchEnriched[objectConnectTetrahedra[objectTetrahedronId][pointId]] = false;
      }
    }
    for (int objectTetrahedronId = 0; objectTetrahedronId < numberOfObjectTetrahedra; objectTetrahedronId++) {
      if (objectTetrahedronIsSeparated[objectTetrahedronId] != 0) {
        for (int pointId = 0; pointId < 4; pointId++) {
          objectPointIsSignEnriched[objectConnectTetrahedra[objectTetrahedronId][pointId]] = true;
        }
      } else if (objectTetrahedronPartiallySeparated[objectTetrahedronId] != 0) {
        for (int pointId = 0; pointId < 4; pointId++) {
          objectPointIsBranchEnriched[objectConnectTetrahedra[objectTetrahedronId][pointId]] = true;
        }
        /* Applies up to 4 new layers of branch enrichment to objectPointIsBranchEnriched */
        ListIterator<Integer> neighbors = null;
        switch (this.numAddBranchEnrLayers) {
          case 1: neighbors = mObjectTetrahedraNeighbors1.get(objectTetrahedronId).listIterator();
          break;
          case 2: neighbors = mObjectTetrahedraNeighbors2.get(objectTetrahedronId).listIterator();
          break;
          case 3: neighbors = mObjectTetrahedraNeighbors3.get(objectTetrahedronId).listIterator();
          break;
          case 4: neighbors = mObjectTetrahedraNeighbors4.get(objectTetrahedronId).listIterator();
          break;
          default: 
            break;
        }
        if (neighbors != null) {
          while (neighbors.hasNext()) {
            int objectTetrahedronNeighborId = neighbors.next();
            for (int pointId = 0; pointId < 4; pointId++) {
              objectPointIsBranchEnriched[objectConnectTetrahedra[objectTetrahedronNeighborId][pointId]] = true;
            }
          }
        }
      }
    }
    for (int objectPointId = 0; objectPointId < numberOfObjectPoints; objectPointId++) {
      if (objectPointIsBranchEnriched[objectPointId]) {
        objectPointIsSignEnriched[objectPointId] = false;
        this.m_branchEnrichedObjectPoints.add(objectPointId);
      }
    }
    for (int objectPointId = 0; objectPointId < numberOfObjectPoints; objectPointId++) {
      if (objectPointIsSignEnriched[objectPointId]) {
        this.m_signEnrichedObjectPoints.add(objectPointId);
      }
    }
    
    // Get the blending branch enriched object points
    List<Integer> allBranchEnrichedObjectPoints = new ArrayList<Integer>();
    for (int i = 0; i < this.m_branchEnrichedObjectPoints.size(); i++) {
      allBranchEnrichedObjectPoints.add(this.m_branchEnrichedObjectPoints.get(i));
    }
    ListIterator<Integer> branchEnrichedPoints = allBranchEnrichedObjectPoints.listIterator();
    while (branchEnrichedPoints.hasNext()) {
      int branchEnrichedPointId = branchEnrichedPoints.next();
      ListIterator<Integer> tetrahedronsIBelongTo = mObjectPointsTetrahedraIBelongToList.get(branchEnrichedPointId).listIterator();
      while (tetrahedronsIBelongTo.hasNext()) {
        int branchEnrichedTetrahedronId = tetrahedronsIBelongTo.next();
        Vector<Integer> branchEnrichedTetrahedronPoints = m_objectConnectTetrahedra.get(branchEnrichedTetrahedronId);
        for (int j = 0; j < branchEnrichedTetrahedronPoints.size(); j++) {
          int pointId = branchEnrichedTetrahedronPoints.get(j);
          if (/*objectPointIsSignEnriched[pointId] == false && */ objectPointIsBranchEnriched[pointId] == false) {
            objectPointIsBlendBranchEnriched[pointId] = true;
          }
        }
      }
    }
    for (int objectPointId = 0; objectPointId < numberOfObjectPoints; objectPointId++) {
      if (objectPointIsBlendBranchEnriched[objectPointId]) {
        this.m_blendBranchEnrichedObjectPoints.add(objectPointId);
      }
    }
    
    m_numberOfSignEnrichedNodes = m_signEnrichedObjectPoints.size();
    m_numberOfBranchEnrichedNodes = numberOfBranchFunctions * m_branchEnrichedObjectPoints.size();
    m_numberOfBlendBranchEnrichedNodes = numberOfBranchFunctions * m_blendBranchEnrichedObjectPoints.size();

    /* GET THE CONNECT WITH THE ENRICHED NODES*/
    if (m_objectConnectTetrahedraWithEnrichedNodes == null) {
      m_objectConnectTetrahedraWithEnrichedNodes = new Vector<Vector<Integer>>();
    } else {
      m_objectConnectTetrahedraWithEnrichedNodes.clear();
    }
    for (int objectTetrahedronId = 0; objectTetrahedronId < numberOfObjectTetrahedra; objectTetrahedronId++) {
      Vector<Integer> currentConnect = new Vector<Integer>();
      for (int nodeId = 0; nodeId < numberOfNodesTetrahedron; nodeId++) {
        currentConnect.add(objectConnectTetrahedra[objectTetrahedronId][nodeId]);
      }
      if (objectTetrahedronIsSeparated[objectTetrahedronId] != 0) {
        for (int nodeId = 0; nodeId < numberOfNodesTetrahedron; nodeId++) {
          int objectPointId = objectConnectTetrahedra[objectTetrahedronId][nodeId];
          if (objectPointIsSignEnriched[objectPointId]) {
            int id = getVectorIdOfIntEntry(objectPointId, m_signEnrichedObjectPoints, -1);
            currentConnect.add(id + numberOfObjectPoints);
          }
        }
      }
      for (int nodeId = 0; nodeId < numberOfNodesTetrahedron; nodeId++) {
        int objectPointId = objectConnectTetrahedra[objectTetrahedronId][nodeId];
        if (objectPointIsBranchEnriched[objectPointId]) {
          int id = getVectorIdOfIntEntry(objectPointId, m_branchEnrichedObjectPoints, -1);
          for (int asymptoticCrackTipFunctionNumber = 0; asymptoticCrackTipFunctionNumber < numberOfBranchFunctions; asymptoticCrackTipFunctionNumber++) {
            currentConnect.add(asymptoticCrackTipFunctionNumber + numberOfBranchFunctions * id + numberOfObjectPoints + m_numberOfSignEnrichedNodes);
          }
        }
      }
      m_objectConnectTetrahedraWithEnrichedNodes.add(currentConnect);
    }

    /*GET THE INTERSECTIONS OF THE CUT SEGMENTS WITH THE OBJECT TRIANGLES*/

    Vector<Integer> cutSegmentIdsThatIntersectWithObject = new Vector<Integer>();
    Vector<Integer> objectTetrahedronIdOfCutSegmentIdsThatIntersectWithObject = new Vector<Integer>();

    // put the vertexes of the object tetrahedra into the intersection points, such that we can use them for the triangulation later
    if (m_intersectionPoints == null) {
      m_intersectionPoints = new Vector<Point_3>();
    } else {
      m_intersectionPoints.clear();
    }
    if (m_intersectionPointInObjectTetrahedronId == null) {
      m_intersectionPointInObjectTetrahedronId = new Vector<Integer>();
    } else {
      m_intersectionPointInObjectTetrahedronId.clear();
    }
    if (m_intersectionPointInObjectTriangleId == null) {
      m_intersectionPointInObjectTriangleId = new Vector<Integer>();
    } else {
      m_intersectionPointInObjectTriangleId.clear();
    }
    if (m_intersectionPointInObjectSegmentId == null) {
      m_intersectionPointInObjectSegmentId = new Vector<Integer>();
    } else {
      m_intersectionPointInObjectSegmentId.clear();
    }
    if (m_intersectionPointInCutTriangleId == null) {
      m_intersectionPointInCutTriangleId = new Vector<Integer>();
    } else {
      m_intersectionPointInCutTriangleId.clear();
    }
    if (m_intersectionPointInCutSegmentId == null) {
      m_intersectionPointInCutSegmentId = new Vector<Integer>();
    } else {
      m_intersectionPointInCutSegmentId.clear();
    }
    if (m_intersectionPointAbove == null) {
      m_intersectionPointAbove = new Vector<Integer>();
    } else {
      m_intersectionPointAbove.clear();
    }
    for (int objectPointId = 0; objectPointId < numberOfObjectPoints; objectPointId++) {
      this.m_intersectionPoints.add(this.m_objectPoints.get(objectPointId));

      this.m_intersectionPointInObjectTetrahedronId.add(-1);
      this.m_intersectionPointInObjectTriangleId.add(-1);
      this.m_intersectionPointInObjectSegmentId.add(-1);
      this.m_intersectionPointInCutTriangleId.add(-1); 
      this.m_intersectionPointInCutSegmentId.add(-1);
      this.m_intersectionPointAbove.add(pointsAbove[objectPointId]);
    }

    ListIterator<Segment_3> cutSegmentIterator = cutSegments.listIterator();
    int cutSegmentId = 0;
    while (cutSegmentIterator.hasNext()) {
      Segment_3 cutCurrentSegment = cutSegmentIterator.next();
      int cutTriangleId = cutSegmentId / 3;

      if (objectAaBbTree.do_intersect(cutCurrentSegment)) {
        Vector<Object_and_Integer> intersectionsOfCutCurrentSegmentWithObjectTriangles = new Vector<Object_and_Integer>();
        objectAaBbTree.all_intersections(cutCurrentSegment, intersectionsOfCutCurrentSegmentWithObjectTriangles);

        ListIterator<Object_and_Integer> intersectionIterator = intersectionsOfCutCurrentSegmentWithObjectTriangles.listIterator();
        while (intersectionIterator.hasNext()) {
          Object_and_Integer currentIntersectionObjectAndPrimitiveId = intersectionIterator.next();
          Object currentIntersection = currentIntersectionObjectAndPrimitiveId.getFirst();


          if (currentIntersection.is_Point_3()) {
            Point_3 currentIntersectionPoint = currentIntersection.get_Point_3();
            int objectTrianglePrimitiveId = currentIntersectionObjectAndPrimitiveId.getSecond();

            Triangle_3 objectTriangle = objectTriangles.get(objectTrianglePrimitiveId);
            int objectTriangleId = objectTriangles.indexOf(objectTriangle);

            if ((objectTriangleIsSeparated[objectTriangleId / 4][objectTriangleId % 4] != 1) 
                && (objectTrianglePartiallySeparated[objectTriangleId / 4][objectTriangleId % 4] != 1)) {
              System.out.println("Object Triangle " + objectTriangleId
                  + " intersects with cut but none of its edges are split - Code will try handle this, consider to work with smaller tetrahedra.");
              System.out.println("The cut front will be updated in order to solve this issue. The cut front triangles will be larger at current step.");
              List<double[]> triangle = new ArrayList<double[]>();
              double[] coords0 = {objectTriangle.vertex(0).x(), objectTriangle.vertex(0).y(), objectTriangle.vertex(0).z()};
              double[] coords1 = {objectTriangle.vertex(1).x(), objectTriangle.vertex(1).y(), objectTriangle.vertex(1).z()};
              double[] coords2 = {objectTriangle.vertex(2).x(), objectTriangle.vertex(2).y(), objectTriangle.vertex(2).z()};
              triangle.add(coords0);
              triangle.add(coords1);
              triangle.add(coords2);
              this.trianglesError1.put(objectTriangleId, triangle);
              System.out.println("Vertex 0 coords: " + objectTriangle.vertex(0).x() + " " + objectTriangle.vertex(0).y() + " " + objectTriangle.vertex(0).z());
              System.out.println("Vertex 1 coords: " + objectTriangle.vertex(1).x() + " " + objectTriangle.vertex(1).y() + " " + objectTriangle.vertex(1).z());
              System.out.println("Vertex 2 coords: " + objectTriangle.vertex(2).x() + " " + objectTriangle.vertex(2).y() + " " + objectTriangle.vertex(2).z());
              this.setTreatGeometry1(true);
              return;
            }

            int objectTetrahedronId = objectTriangleId / 4;

            cutSegmentIdsThatIntersectWithObject.add(cutSegmentId);
            objectTetrahedronIdOfCutSegmentIdsThatIntersectWithObject.add(objectTetrahedronId);

            for (int above = 0; above < 2; above++) {
              this.m_intersectionPoints.add(currentIntersectionPoint);

              this.m_intersectionPointInObjectTetrahedronId.add(objectTetrahedronId);
              this.m_intersectionPointInObjectTriangleId.add(objectTriangleId);
              this.m_intersectionPointInObjectSegmentId.add(-1);
              this.m_intersectionPointInCutTriangleId.add(cutTriangleId);
              this.m_intersectionPointInCutSegmentId.add(cutSegmentId);
              if (this.phiCCWAboveFactor == -1) {
                int a = (int) (Math.pow(2.0, above) - (2.0 * above));
                this.m_intersectionPointAbove.add(a);
              } else {
                this.m_intersectionPointAbove.add(above);
              } 
            }
          }
        }
      }
      cutSegmentId++;
    }

    /*GET THE INTERSECTIONS OF THE OBJECT SEGMENTS WITH THE CUT TRIANGLES*/
    Vector<Vector<Integer>> cutTriangleSplitsObjectSegmentIds = new Vector<Vector<Integer>>(numberOfCutTriangles);
    for (int nbOfCutTrianglesCounter = 0; nbOfCutTrianglesCounter < numberOfCutTriangles; nbOfCutTrianglesCounter++) {
      cutTriangleSplitsObjectSegmentIds.add(nbOfCutTrianglesCounter, new Vector<Integer>());
    }

    // the following loop improves the speed by only running over split segments of the object
    ListIterator<Integer> objectSplitSegmentIterator = this.m_objectSplitSegmentIds.listIterator();
    while (objectSplitSegmentIterator.hasNext()) {
      int objectSegmentId = objectSplitSegmentIterator.next();
      Segment_3 objectCurrentSegment = objectSegments.get(objectSegmentId);

      if (cutAaBbTree.do_intersect(objectCurrentSegment)) {
        Vector<Object_and_Integer> intersectionsOfObjectCurrentSegmentWithCutTriangles = new Vector<Object_and_Integer>();
        cutAaBbTree.all_intersections(objectCurrentSegment, intersectionsOfObjectCurrentSegmentWithCutTriangles);

        ListIterator<Object_and_Integer> intersectionIterator = intersectionsOfObjectCurrentSegmentWithCutTriangles.listIterator();
        while (intersectionIterator.hasNext()) {
          Object_and_Integer currentIntersectionObjectAndPrimitiveId = intersectionIterator.next();
          Object currentIntersection = currentIntersectionObjectAndPrimitiveId.getFirst();

          if (currentIntersection.is_Point_3()) {
            Point_3 currentIntersectionPoint = currentIntersection.get_Point_3();
            int cutTrianglePrimitiveId = currentIntersectionObjectAndPrimitiveId.getSecond();

            Triangle_3 cutTriangle = cutTriangles.get(cutTrianglePrimitiveId);
            int cutTriangleId = cutTriangles.indexOf(cutTriangle);

            int objectTetrahedronId = objectSegmentId / 6;

            (cutTriangleSplitsObjectSegmentIds.get(cutTriangleId)).add(objectSegmentId);
            for (int above = 0; above < 2; above++) {
              this.m_intersectionPoints.add(currentIntersectionPoint);

              this.m_intersectionPointInObjectTetrahedronId.add(objectTetrahedronId);
              this.m_intersectionPointInObjectTriangleId.add(-1);
              this.m_intersectionPointInObjectSegmentId.add(objectSegmentId);
              this.m_intersectionPointInCutTriangleId.add(cutTriangleId);
              this.m_intersectionPointInCutSegmentId.add(-1);
              if (this.phiCCWAboveFactor == -1) {
                int a = (int) (Math.pow(2.0, above) - (2.0 * above));
                this.m_intersectionPointAbove.add(a);
              } else {
                this.m_intersectionPointAbove.add(above);
              }
            }
          }
        }
      }
    }

    /* GET CUT POINTS IN THE OBJECT*/

    Vector<Point_3> cutFront = new Vector<Point_3>();

    ListIterator<Point_3> cutPointsIterator = cutPoints.listIterator();
    int currentPointId = 0;
    while (cutPointsIterator.hasNext()) {
      Point_3 cutCurrentPoint = cutPointsIterator.next();

      int cutPointIsInObjectTetrahedronId = getTetrahedronThatSurroundsPoint(objectTriangles, cutCurrentPoint);

      // the following probably could be speeded up, by using another function in which we write the ids of the cuts that have a vertex with the current point id
      if (cutPointIsInObjectTetrahedronId != -1) {
        for (int cutTriangleId = 0; cutTriangleId < numberOfCutTriangles; cutTriangleId++) {
          for (int pointId = 0; pointId < 3; pointId++) {
            if (currentPointId == cutConnectTriangle[cutTriangleId][pointId]) {
              for (int above = 0; above < 2; above++) {
                this.m_intersectionPoints.add(cutCurrentPoint);

                this.m_intersectionPointInObjectTetrahedronId.add(cutPointIsInObjectTetrahedronId);
                this.m_intersectionPointInObjectTriangleId.add(-1);
                this.m_intersectionPointInObjectSegmentId.add(-1);
                this.m_intersectionPointInCutTriangleId.add(cutTriangleId);
                this.m_intersectionPointInCutSegmentId.add(-1);
                if (this.phiCCWAboveFactor == -1) {
                  int a = (int) (Math.pow(2.0, above) - (2.0 * above));
                  this.m_intersectionPointAbove.add(a);
                } else {
                  this.m_intersectionPointAbove.add(above);
                }
              }
              for (int currentPointIdEdgeId = 0; currentPointIdEdgeId < 2; currentPointIdEdgeId++) {
                if (cutNeighbours[cutTriangleId][edgesOnTriangleNodes[pointId][currentPointIdEdgeId]] == -1) {
                  cutFront.add(cutCurrentPoint);  // watch out - every node appears twice in the cut front
                }

                cutSegmentIdsThatIntersectWithObject.add(cutTriangleId * 3 + edgesOnTriangleNodes[pointId][currentPointIdEdgeId]);
                objectTetrahedronIdOfCutSegmentIdsThatIntersectWithObject.add(cutPointIsInObjectTetrahedronId);
              }
            }
          }
        }
      }
      currentPointId++;
    }

    /*GET THE PART OF THE CUT BOUNDARY WHICH IS IN THE CURRENT TETRAHEDRON*/

    if (m_cutBoundaryTransformationMatrices == null) {
      m_cutBoundaryTransformationMatrices = new Vector<IMatrix>();
    } else {
      m_cutBoundaryTransformationMatrices.clear();
    }
    if (m_cutBoundary == null) {
      m_cutBoundary = new Vector<Segment_3>();
    } else {
      m_cutBoundary.clear();
    }
    if (m_cutBoundaryTriangles == null) {
      m_cutBoundaryTriangles = new Vector<Triangle_3>();
    } else {
      m_cutBoundaryTriangles.clear();
    }
    if (m_cutBoundaryInObjectTetrahedronId == null) {
      m_cutBoundaryInObjectTetrahedronId = new Vector<Integer>();
    } else {
      m_cutBoundaryInObjectTetrahedronId.clear();
    }
    ListIterator<Integer> iterObjectTetrahedraIds = this.m_objectTetrahedraIdsThatIntersectWithCut.listIterator();
    int internalId = 0;
    while (iterObjectTetrahedraIds.hasNext()) {
      int objectTetrahedronId = iterObjectTetrahedraIds.next();

      if (objectTetrahedronPartiallySeparated[objectTetrahedronId] != 0) {
        Vector<Integer> ids = new Vector<Integer>();
        getVectorIdsOfIntEntry(objectTetrahedronId, objectTetrahedronIdOfCutSegmentIdsThatIntersectWithObject, ids);
        Vector<Integer> currentObjectTetrahedronIntersectsWithCutSegmentIds = new Vector<Integer>();
        ListIterator<Integer> iter = ids.listIterator();
        while (iter.hasNext()) {
          int currentId = iter.next();
          currentObjectTetrahedronIntersectsWithCutSegmentIds.add(cutSegmentIdsThatIntersectWithObject.get(currentId));
        }

        deleteMultipleInts(currentObjectTetrahedronIntersectsWithCutSegmentIds);
        ListIterator<Integer> iterCutSegmentId = currentObjectTetrahedronIntersectsWithCutSegmentIds.listIterator();
        while (iterCutSegmentId.hasNext()) {
          int globalCutSegmentId = iterCutSegmentId.next();
          int cutTriangleId = globalCutSegmentId / 3;
          int localSegmentId = globalCutSegmentId % 3;
          if (cutNeighbours[cutTriangleId][localSegmentId] == -1 && globalCutSegmentId != -1) {
            this.m_cutBoundary.add(cutSegments.get(globalCutSegmentId));
            this.m_cutBoundaryTriangles.add(cutTriangles.get(cutTriangleId));
            this.m_cutBoundaryInObjectTetrahedronId.add(objectTetrahedronId);
            IMatrix currentTransformationMatrix = new IMatrix(3, 3);
            int[] currentSegmentNodeIds = new int[2];
            currentSegmentNodeIds[0] = nodesOnTriangleEdges[localSegmentId][0];
            currentSegmentNodeIds[1] = nodesOnTriangleEdges[localSegmentId][1];
            Triangle_3 cutTriangleA = cutTriangles.get(cutTriangleId);
            getTransformationMatrixForOneElementOfCutboundary(currentSegmentNodeIds, cutTriangleA, currentTransformationMatrix);

            this.m_cutBoundaryTransformationMatrices.add(currentTransformationMatrix);
          }
        }
      }
      internalId = internalId + 1;
    }

    /* TRIANGULATION OF THE PARTS OF THE CUT THAT LIE IN EACH ELEMENT SEPARATELY
     * Inner triangulation - the triangles that lie in the cut - NEARLY DONE, has to be added to the element above and below */
    if (m_triangulationOfCutObjectTetrahedronFacesConnectTriangle == null) {
      m_triangulationOfCutObjectTetrahedronFacesConnectTriangle = new Vector<Vector<Integer>>();
    } else {
      m_triangulationOfCutObjectTetrahedronFacesConnectTriangle.clear();
    }
    if (m_TriangleOfTriangulationAbove == null) {
      m_TriangleOfTriangulationAbove = new Vector<Integer>();
    } else {
      m_TriangleOfTriangulationAbove.clear();
    }
    if (m_TriangleOfTriangulationInObjectTriangleId == null) {
      m_TriangleOfTriangulationInObjectTriangleId = new Vector<Integer>();
    } else {
      m_TriangleOfTriangulationInObjectTriangleId.clear();
    }
    if (m_TriangleOfTriangulationInObjectTetrahedronId == null) {
      m_TriangleOfTriangulationInObjectTetrahedronId = new Vector<Integer>();
    } else {
      m_TriangleOfTriangulationInObjectTetrahedronId.clear();
    }
    ListIterator<Integer> objectTetrahedraIdsThatIntersectWithCutIterator = this.m_objectTetrahedraIdsThatIntersectWithCut.listIterator();
    while (objectTetrahedraIdsThatIntersectWithCutIterator.hasNext()) {
      int objectTetrahedronId = objectTetrahedraIdsThatIntersectWithCutIterator.next();

      for (int cutTriangleId = 0; cutTriangleId < numberOfCutTriangles; cutTriangleId++) {
        for (int above = 0; above < 2; above++) {
          int isAbove;
          if (this.phiCCWAboveFactor == -1) {
            isAbove = (int) (Math.pow(2.0, above) - (2.0 * above));
          } else {
            isAbove = above;
          }
          Vector<Integer> ids = new Vector<Integer>();
          getVectorIdsOf6IntEntriesIn6Vectors(objectTetrahedronId, -2, -2, cutTriangleId, -2, isAbove,
              this.m_intersectionPointInObjectTetrahedronId, this.m_intersectionPointInObjectTriangleId, this.m_intersectionPointInObjectSegmentId,
              this.m_intersectionPointInCutTriangleId, this.m_intersectionPointInCutSegmentId,
              this.m_intersectionPointAbove, ids);
          Vector<Point_3> currentIntersectionPointsOfCutTriangleWithObjectTetrahedronId = new Vector<Point_3>();
          ListIterator<Integer> iter = ids.listIterator();
          while (iter.hasNext()) {
            int currentId = iter.next();
            currentIntersectionPointsOfCutTriangleWithObjectTetrahedronId.add(this.m_intersectionPoints.get(currentId));
          }

          int numberOfCurrentPoints = currentIntersectionPointsOfCutTriangleWithObjectTetrahedronId.size();

          Vector<Integer> idsSortedPoints = new Vector<Integer>();
          // if we have more than three points then we need to order them (counter) clockwise,
          // s.t. we can build the triangulation and s.t. the triangle normals point in the same direction like the normal of the cut triangle
          if (numberOfCurrentPoints > 3) {
            // push back the first point
            idsSortedPoints.add(ids.get(0));

            // choose the second point
            int chosenPointId = 0;
            Vector_3 cutNormal = new Vector_3();
            calculateNormalOfTriangle(cutTriangles.get(cutTriangleId), cutNormal);
            
            /////////////////////////////////////////////  18/04/2023
            /*IVector globalNormal = surface3d.getGlobalSurfaceNormalVector();
            IVector normalAux = new IVector(new IPoint3d(cutNormal.x(), cutNormal.y(), cutNormal.z()));
            if (globalNormal != null && normalAux.dot(globalNormal) < 0) {
              cutNormal.itimes(-1.0);
            } */
            /////////////////////////////////////////////
            
            
            for (int pointId1 = 1; pointId1 < numberOfCurrentPoints; pointId1++) {
              Point_3 pointA = currentIntersectionPointsOfCutTriangleWithObjectTetrahedronId.get(0);
              Point_3 pointB = currentIntersectionPointsOfCutTriangleWithObjectTetrahedronId.get(pointId1);
              Vector_3 v = pointB.minus(pointA);
              Vector_3 x = CGAL_Kernel.cross_product(v, cutNormal);
              int help = 0;
              for (int pointId2 = 1; pointId2 < numberOfCurrentPoints; pointId2++) {
                if (pointId1 != pointId2) {
                  Point_3 pointC = currentIntersectionPointsOfCutTriangleWithObjectTetrahedronId.get(0);
                  Point_3 pointD = currentIntersectionPointsOfCutTriangleWithObjectTetrahedronId.get(pointId2);
                  //Vector_3 w = currentIntersectionPointsOfCutTriangleWithObjectTetrahedronId[pointId2]-currentIntersectionPointsOfCutTriangleWithObjectTetrahedronId[0];
                  Vector_3 w = pointD.minus(pointC);
                  if (w.times(x) > 0) {
                    help += 1;
                  }
                }
              }
              if (help == (numberOfCurrentPoints - 2)) {
                chosenPointId = pointId1;
              }
            }
            idsSortedPoints.add(ids.get(chosenPointId));

            // use a set where the remaining points are saved
            Vector<Point_3> helpPoints = new Vector<Point_3>();
            Vector<Integer> helpIds = new Vector<Integer>();
            for (int pointId = 1; pointId < numberOfCurrentPoints; pointId++) {
              if (pointId != chosenPointId) {
                helpPoints.add(currentIntersectionPointsOfCutTriangleWithObjectTetrahedronId.get(pointId));
                helpIds.add(pointId);
              }
            }

            // attach the remaining points in clockwise order
            Point_3 ptA = currentIntersectionPointsOfCutTriangleWithObjectTetrahedronId.get(0);
            Point_3 ptB = currentIntersectionPointsOfCutTriangleWithObjectTetrahedronId.get(chosenPointId);
            Vector_3 v1 = ptB.minus(ptA);
            double lengthV1 = v1.squared_length();
            v1 = v1.div(Math.sqrt(lengthV1));

            Vector<Map<Double, Integer>> angles = new Vector<Map<Double, Integer>>();
            for (int pointId = 0; pointId < numberOfCurrentPoints - 2; pointId++) {
              Map<Double, Integer> currentAngleAndIndice = new LinkedHashMap<Double, Integer>();
              Point_3 ptC = currentIntersectionPointsOfCutTriangleWithObjectTetrahedronId.get(0);
              Point_3 ptD = helpPoints.get(pointId);
              Vector_3 v2 = ptD.minus(ptC);
              double lengthV2 = v2.squared_length();
              v2 = v2.div(Math.sqrt(lengthV2));
              currentAngleAndIndice.put(Math.acos(v2.times(v1)), pointId);
              angles.add(currentAngleAndIndice);
            }
            Collections.sort(angles, new br.ufmg.dees.insane.util.comparator.DoubleAndIntegerMapComparator());

            ListIterator<Map<Double, Integer>> it = angles.listIterator();
            while (it.hasNext()) {
              Map<Double, Integer> currentAngleAndIndice = it.next();
              Map.Entry<Double, Integer> entry = currentAngleAndIndice.entrySet().iterator().next();
              int id = entry.getValue();
              idsSortedPoints.add(ids.get(helpIds.get(id)));
            }
          } else { 
            for (int i = 0; i < ids.size(); i++) {
              idsSortedPoints.add(ids.get(i));
            }
          }

          // write the triangles in the structure
          for (int triangleId = 0; triangleId < numberOfCurrentPoints - 2; triangleId++) {
            Vector<Integer> currentConnectTriangleType = new Vector<Integer>();
            currentConnectTriangleType.add(idsSortedPoints.get(0));
            currentConnectTriangleType.add(idsSortedPoints.get(triangleId + 1));
            currentConnectTriangleType.add(idsSortedPoints.get(triangleId + 2));

            // check whether the normal of the triangle points in the same direction - if not, turn it around
            secureThatTriangleNormalOfConnectTriangleTypeGoesInSameDirectionLikeTheNormalOfTriangle(cutTriangles.get(cutTriangleId), this.m_intersectionPoints, currentConnectTriangleType);

            this.m_triangulationOfCutObjectTetrahedronFacesConnectTriangle.add(currentConnectTriangleType);
            this.m_TriangleOfTriangulationAbove.add(isAbove);
            this.m_TriangleOfTriangulationInObjectTriangleId.add(-1);
            this.m_TriangleOfTriangulationInObjectTetrahedronId.add(objectTetrahedronId);
          }
        }
      }
    }

    /* TRIANGULATION OF THE FACES OF THE OBJECT TETRAHEDRA */

    ListIterator<Integer> objectTriangleIdsThatIntersectWithCutIterator = this.m_objectTriangleIdsThatIntersectWithCut.listIterator();
    while (objectTriangleIdsThatIntersectWithCutIterator.hasNext()) {
      int objectTriangleId = objectTriangleIdsThatIntersectWithCutIterator.next();

      // check which nodes lie above (which is the second entry) and below (first entry)
      Vector<Vector<Integer>> objectCurrentPointIdsBelowAndAbove = new Vector<Vector<Integer>>(2);
      objectCurrentPointIdsBelowAndAbove.add(0, new Vector<Integer>());
      objectCurrentPointIdsBelowAndAbove.add(1, new Vector<Integer>());
      int numberOfNodesAbove = 0;
      for (int pointId = 0; pointId < 3; pointId++) {
        int currentVertexId = objectConnectTriangle[objectTriangleId][pointId];
        //objectCurrentPointIdsBelowAndAbove[pointsAbove[currentVertexId]].push_back(currentVertexId);
        (objectCurrentPointIdsBelowAndAbove.get(pointsAbove[currentVertexId])).add(currentVertexId);
        numberOfNodesAbove += pointsAbove[currentVertexId];
      }

      Vector<Vector<Integer>> objectSegmentIds = new Vector<Vector<Integer>>(numberOfCutTriangles);
      for (int counterOfCutTriangles = 0; counterOfCutTriangles < numberOfCutTriangles; counterOfCutTriangles++) {
        objectSegmentIds.add(new Vector<Integer>());
      }
      for (int cutTriangleId = 0; cutTriangleId < numberOfCutTriangles; cutTriangleId++) {
        // the following number are ALL split object segments, not only in the current object triangle
        int currentNumberOfSplitObjectSegments = (cutTriangleSplitsObjectSegmentIds.get(cutTriangleId)).size();

        // if there are split object segments, get the number and id of split object segments of the current object triangle
        if (currentNumberOfSplitObjectSegments != 0) {
          for (int edge = 0; edge < 3; edge++) {
            int currentObjectSegmentId = (objectTriangleId / 4) * 6 + edgesOnTetrahedronFaces[objectTriangleId % 4][edge];
            ListIterator<Integer> iter = (cutTriangleSplitsObjectSegmentIds.get(cutTriangleId)).listIterator();
            while (iter.hasNext()) {
              int intIndex = iter.next();
              if (currentObjectSegmentId == intIndex) {
                (objectSegmentIds.get(cutTriangleId)).add(currentObjectSegmentId);
              }
            }
          }
        }
      }

      // triangulate the completely cut triangles
      int objectTetrahedronId = objectTriangleId / 4;
      int objectLocalFaceId = objectTriangleId % 4;
      if (objectTriangleIsSeparated[objectTetrahedronId][objectLocalFaceId] == 1) {
        // this will be used if the a cut has two segments that intersect the object triangle
        Vector<Integer> currentObjectSegmentIds = new Vector<Integer>();
        int[][] useObjectSegment = new int[2][2];
        for (int i = 0; i < 2; i++) {
          for (int j = 0; j < 2; j++) {
            useObjectSegment[i][j] = (i + j) % 2;
          }
        }
        int useObjectSegmentId = 0;
        Vector<Integer> cutTriangleIdThatCutsObjectSegment = new Vector<Integer>();

        // if the triangle is separated, then it has at least two split segments
        // for each of those intersections with a segment of the object we add a triangle
        for (int cutTriangleId = 0; cutTriangleId < numberOfCutTriangles; cutTriangleId++) {
          for (int above = 0; above < 2; above++) {
            int isAbove;
            if (this.phiCCWAboveFactor == -1) {
              isAbove = (int) (Math.pow(2.0, above) - (2.0 * above));
            } else {
              isAbove = above;
            }
            int numberOfSplitEdgesByCut = (objectSegmentIds.get(cutTriangleId)).size();
            if (numberOfSplitEdgesByCut == 1) {
              int currentObjectSegmentId = (objectSegmentIds.get(cutTriangleId)).iterator().next();

              if (currentObjectSegmentIds.isEmpty() || currentObjectSegmentIds.lastElement() != currentObjectSegmentId) {
                currentObjectSegmentIds.add(currentObjectSegmentId);
              }
              if (isAbove == 0) {
                cutTriangleIdThatCutsObjectSegment.add(cutTriangleId);
              }

              Vector<Integer> ids = new Vector<Integer>();
              getVectorIdsOf6IntEntriesIn6Vectors(objectTetrahedronId, -1, currentObjectSegmentId, cutTriangleId, -1, isAbove,
                  this.m_intersectionPointInObjectTetrahedronId, this.m_intersectionPointInObjectTriangleId, this.m_intersectionPointInObjectSegmentId,
                  this.m_intersectionPointInCutTriangleId, this.m_intersectionPointInCutSegmentId,
                  this.m_intersectionPointAbove, ids);

              Vector<Integer> ids2 = new Vector<Integer>();
              getVectorIdsOf6IntEntriesIn6Vectors(-2, objectTriangleId, -1, cutTriangleId, -2, isAbove,
                  this.m_intersectionPointInObjectTetrahedronId, this.m_intersectionPointInObjectTriangleId, this.m_intersectionPointInObjectSegmentId,
                  this.m_intersectionPointInCutTriangleId, this.m_intersectionPointInCutSegmentId,
                  this.m_intersectionPointAbove, ids2);

              // get the triangles
              for (int pointId = 0; pointId < 2;pointId++) {
                int currentVertexId = objectConnectSegment[currentObjectSegmentId][pointId];
                int currentVertexIsAbove = pointsAbove[currentVertexId];

                if (isAbove == currentVertexIsAbove) {
                  // new version
                  Vector<Integer> currentConnectTriangleType = new Vector<Integer>();
                  currentConnectTriangleType.add(ids2.get(0));
                  currentConnectTriangleType.add(currentVertexId);
                  currentConnectTriangleType.add(ids.get(0));

                  // check whether the normal of the triangle points in the same direction - if not, turn it around
                  secureThatTriangleNormalOfConnectTriangleTypeGoesInSameDirectionLikeTheNormalOfTriangle(objectTriangles.get(objectTriangleId), 
                      this.m_intersectionPoints, currentConnectTriangleType);

                  this.m_triangulationOfCutObjectTetrahedronFacesConnectTriangle.add(currentConnectTriangleType);
                  this.m_TriangleOfTriangulationAbove.add(currentVertexIsAbove);
                  this.m_TriangleOfTriangulationInObjectTriangleId.add(objectTriangleId);
                  this.m_TriangleOfTriangulationInObjectTetrahedronId.add(objectTetrahedronId);
                }
              }
            }
            if (numberOfSplitEdgesByCut == 2) {
              if (currentObjectSegmentIds.isEmpty()) {
                currentObjectSegmentIds = objectSegmentIds.get(cutTriangleId);
              }
              Vector<Integer> ids = new Vector<Integer>();
              for (int localSegmentId = 0; localSegmentId < 2; localSegmentId++) {
                getVectorIdsOf6IntEntriesIn6Vectors(-2, -1, currentObjectSegmentIds.get(localSegmentId), cutTriangleId, -1, isAbove,
                    this.m_intersectionPointInObjectTetrahedronId, this.m_intersectionPointInObjectTriangleId, this.m_intersectionPointInObjectSegmentId,
                    this.m_intersectionPointInCutTriangleId, this.m_intersectionPointInCutSegmentId,
                    this.m_intersectionPointAbove, ids);
              }
              for (int pointId = 0; pointId < 2; pointId++) {
                int currentVertexId = objectConnectSegment[currentObjectSegmentIds.get(0)][pointId]; 
                int currentVertexIsAbove = pointsAbove[currentVertexId];

                if (isAbove == currentVertexIsAbove) {
                  // new, better, version
                  Vector<Integer> currentConnectTriangleType = new Vector<Integer>();
                  currentConnectTriangleType.add(ids.get(0));
                  currentConnectTriangleType.add(ids.get(1));
                  currentConnectTriangleType.add(currentVertexId);

                  // check whether the normal of the triangle points in the same direction - if not, turn it around
                  secureThatTriangleNormalOfConnectTriangleTypeGoesInSameDirectionLikeTheNormalOfTriangle(objectTriangles.get(objectTriangleId), 
                      this.m_intersectionPoints, currentConnectTriangleType);

                  this.m_triangulationOfCutObjectTetrahedronFacesConnectTriangle.add(currentConnectTriangleType);
                  this.m_TriangleOfTriangulationAbove.add(currentVertexIsAbove);
                  this.m_TriangleOfTriangulationInObjectTriangleId.add(objectTriangleId);
                  this.m_TriangleOfTriangulationInObjectTetrahedronId.add(objectTetrahedronId);
                }
              }

              if (isAbove == (numberOfNodesAbove - 1)) {
                Vector<Integer> ids2 = new Vector<Integer>();
                getVectorIdsOf6IntEntriesIn6Vectors(-2, -1, currentObjectSegmentIds.get(1), cutTriangleId, -1, isAbove, 
                    this.m_intersectionPointInObjectTetrahedronId, this.m_intersectionPointInObjectTriangleId, this.m_intersectionPointInObjectSegmentId,
                    this.m_intersectionPointInCutTriangleId, this.m_intersectionPointInCutSegmentId,
                    this.m_intersectionPointAbove, ids2);

                //int objectPointId0 = objectCurrentPointIdsBelowAndAbove.get(numberOfNodesAbove - 1).firstElement(); /* verificar!!! */
                //int objectPointId1 = objectCurrentPointIdsBelowAndAbove.get(numberOfNodesAbove - 1).firstElement() + 1; /* verificar!!! */

                ListIterator<Integer> nodesBelowIdIterator = objectCurrentPointIdsBelowAndAbove.get(numberOfNodesAbove - 1).listIterator();
                int objectPointId0 = nodesBelowIdIterator.next(); /* verificar!!! */
                int objectPointId1 = nodesBelowIdIterator.next(); /* verificar!!! */ 

                // new, better, version
                Vector<Integer> currentConnectTriangleType = new Vector<Integer>();
                currentConnectTriangleType.add(ids2.get(0));
                currentConnectTriangleType.add(objectPointId0);
                currentConnectTriangleType.add(objectPointId1);

                // check whether the normal of the triangle points in the same direction - if not, turn it around
                secureThatTriangleNormalOfConnectTriangleTypeGoesInSameDirectionLikeTheNormalOfTriangle(objectTriangles.get(objectTriangleId), 
                    this.m_intersectionPoints, currentConnectTriangleType);

                this.m_triangulationOfCutObjectTetrahedronFacesConnectTriangle.add(currentConnectTriangleType);
                this.m_TriangleOfTriangulationAbove.add(numberOfNodesAbove - 1);
                this.m_TriangleOfTriangulationInObjectTriangleId.add(objectTriangleId);
                this.m_TriangleOfTriangulationInObjectTetrahedronId.add(objectTetrahedronId);
              }
            }
          }
        }

        double[] area = new double[2];
        area[0] = 0;
        area[1] = 0;
        for (int temporaryTriangulationId = 0; temporaryTriangulationId < 2; temporaryTriangulationId++) {
          for (int cutTriangleId = 0; cutTriangleId < numberOfCutTriangles; cutTriangleId++) {
            Vector<Integer> ids = new Vector<Integer>();
            getVectorIdsOf6IntEntriesIn6Vectors(-2, objectTriangleId, -1, cutTriangleId, -2, numberOfNodesAbove - 1, 
                this.m_intersectionPointInObjectTetrahedronId, this.m_intersectionPointInObjectTriangleId, this.m_intersectionPointInObjectSegmentId,
                this.m_intersectionPointInCutTriangleId, this.m_intersectionPointInCutSegmentId,
                this.m_intersectionPointAbove, ids);

            int numberOfCurrentIntersectionPoints = ids.size();
            if (numberOfCurrentIntersectionPoints == 2) {
              int currentVertexId = -1;
              for (int pointId = 0; pointId < 2; pointId++) {
                int id = getVectorIdOfIntEntry(objectConnectSegment[currentObjectSegmentIds.get(useObjectSegment[temporaryTriangulationId][0])][pointId],
                    objectCurrentPointIdsBelowAndAbove.get(numberOfNodesAbove - 1), -1);
                if (id != -1) {
                  currentVertexId = objectConnectSegment[currentObjectSegmentIds.get(useObjectSegment[temporaryTriangulationId][0])][pointId];
                }
              }
              if (currentVertexId == -1) {
                System.out.println("ERROR - wrong thoughts!");
              }
              Triangle_3 currentTriangle = new Triangle_3(this.m_intersectionPoints.get(ids.get(0)),
                  this.m_intersectionPoints.get(ids.get(1)), this.m_objectPoints.get(currentVertexId));
              area[temporaryTriangulationId] += Math.sqrt(currentTriangle.squared_area());
            }
            if (cutTriangleIdThatCutsObjectSegment.size() == 2 && (numberOfNodesAbove == 1 || numberOfNodesAbove == 2)) {
              Vector<Integer> ids2 = new Vector<Integer>();
              getVectorIdsOf6IntEntriesIn6Vectors(-2, objectTriangleId, -1, cutTriangleIdThatCutsObjectSegment.get(useObjectSegment[temporaryTriangulationId][1]), -2, numberOfNodesAbove - 1,
                  this.m_intersectionPointInObjectTetrahedronId, this.m_intersectionPointInObjectTriangleId, this.m_intersectionPointInObjectSegmentId,
                  this.m_intersectionPointInCutTriangleId, this.m_intersectionPointInCutSegmentId,
                  this.m_intersectionPointAbove, ids2);

              Vector<Integer> currentPointIds = objectCurrentPointIdsBelowAndAbove.get(numberOfNodesAbove - 1);
              Triangle_3 currentTriangle = new Triangle_3(this.m_intersectionPoints.get(currentPointIds.get(0)),
                  this.m_intersectionPoints.get(currentPointIds.get(1)), this.m_intersectionPoints.get(ids2.get(0)));
              area[temporaryTriangulationId] += Math.sqrt(currentTriangle.squared_area());
            }
          }
        }

        if (area[1] < area[0]) {
          useObjectSegmentId = 1;
        }

        // get the triangulation which derives from cut triangles whos segments have two intersections with the object triangle
        for (int cutTriangleId = 0; cutTriangleId < numberOfCutTriangles; cutTriangleId++) {
          for (int above = 0; above < 2; above++) {
            int isAbove;
            if (this.phiCCWAboveFactor == -1) {
              isAbove = (int) (Math.pow(2.0, above) - (2.0 * above));
            } else {
              isAbove = above;
            }
            Vector<Integer> ids = new Vector<Integer>();
            getVectorIdsOf6IntEntriesIn6Vectors(-2, objectTriangleId, -1, cutTriangleId, -2, isAbove,
                this.m_intersectionPointInObjectTetrahedronId, this.m_intersectionPointInObjectTriangleId, this.m_intersectionPointInObjectSegmentId,
                this.m_intersectionPointInCutTriangleId, this.m_intersectionPointInCutSegmentId,
                this.m_intersectionPointAbove, ids);

            int numberOfCurrentIntersectionPoints = ids.size();
            if (numberOfCurrentIntersectionPoints == 2) {
              for (int pointId = 0; pointId < 2; pointId++) {
                int currentVertexId = objectConnectSegment[currentObjectSegmentIds.get(useObjectSegment[useObjectSegmentId][0])][pointId];
                int currentVertexIsAbove = pointsAbove[currentVertexId];

                if (isAbove == currentVertexIsAbove) {
                  // new, better, version
                  Vector<Integer> currentConnectTriangleType = new Vector<Integer>();
                  currentConnectTriangleType.add(ids.get(0));
                  currentConnectTriangleType.add(ids.get(1));
                  currentConnectTriangleType.add(currentVertexId);

                  // check whether the normal of the triangle points in the same direction - if not, turn it around
                  secureThatTriangleNormalOfConnectTriangleTypeGoesInSameDirectionLikeTheNormalOfTriangle(objectTriangles.get(objectTriangleId), 
                      this.m_intersectionPoints, currentConnectTriangleType);

                  this.m_triangulationOfCutObjectTetrahedronFacesConnectTriangle.add(currentConnectTriangleType);
                  this.m_TriangleOfTriangulationAbove.add(currentVertexIsAbove);
                  this.m_TriangleOfTriangulationInObjectTriangleId.add(objectTriangleId);
                  this.m_TriangleOfTriangulationInObjectTetrahedronId.add(objectTetrahedronId);
                }
              }
            }
          }
        }

        for (int above = 0; above < 2; above++) {
          int isAbove;
          if (this.phiCCWAboveFactor == -1) {
            isAbove = (int) (Math.pow(2.0, above) - (2.0 * above));
          } else {
            isAbove = above;
          }
          if (isAbove == numberOfNodesAbove - 1) {  //if(above == m_intersectionPointAbove[currentPointIds[0]])//
            if (cutTriangleIdThatCutsObjectSegment.size() == 2) {
              Vector<Integer> ids2 = new Vector<Integer>();
              getVectorIdsOf6IntEntriesIn6Vectors(-2, objectTriangleId, -1, cutTriangleIdThatCutsObjectSegment.get(useObjectSegment[useObjectSegmentId][1]), -2, isAbove,
                  this.m_intersectionPointInObjectTetrahedronId, this.m_intersectionPointInObjectTriangleId, this.m_intersectionPointInObjectSegmentId,
                  this.m_intersectionPointInCutTriangleId, this.m_intersectionPointInCutSegmentId,
                  this.m_intersectionPointAbove, ids2);

              Vector<Integer> currentPointIds = objectCurrentPointIdsBelowAndAbove.get(numberOfNodesAbove - 1);

              // new, better, version
              Vector<Integer> currentConnectTriangleType = new Vector<Integer>();
              currentConnectTriangleType.add(currentPointIds.get(0));
              currentConnectTriangleType.add(currentPointIds.get(1));
              currentConnectTriangleType.add(ids2.get(0));

              // check whether the normal of the triangle points in the same direction - if not, turn it around
              secureThatTriangleNormalOfConnectTriangleTypeGoesInSameDirectionLikeTheNormalOfTriangle(objectTriangles.get(objectTriangleId), 
                  this.m_intersectionPoints, currentConnectTriangleType);

              this.m_triangulationOfCutObjectTetrahedronFacesConnectTriangle.add(currentConnectTriangleType);
              this.m_TriangleOfTriangulationAbove.add(numberOfNodesAbove - 1);
              this.m_TriangleOfTriangulationInObjectTriangleId.add(objectTriangleId);
              this.m_TriangleOfTriangulationInObjectTetrahedronId.add(objectTetrahedronId);
            }
          }
        }
      }


      // triangulate the partially cut triangles
      if (objectTrianglePartiallySeparated[objectTetrahedronId][objectLocalFaceId] == 1) {
        // this will be used if the a cut has two segments that intersect the object triangle
        Vector<Integer> currentObjectSegmentIds = new Vector<Integer>();
        Vector<Integer> cutTriangleIdThatCutsObjectSegment;

        // if the triangle is separated, then it has at least two split segments
        // for each of those intersections with a segment of the object we add a triangle
        for (int cutTriangleId = 0; cutTriangleId < numberOfCutTriangles; cutTriangleId++) {
          for (int above = 0; above < 2; above++) {
            int isAbove;
            if (this.phiCCWAboveFactor == -1) {
              isAbove = (int) (Math.pow(2.0, above) - (2.0 * above));
            } else {
              isAbove = above;
            }
            int numberOfSplitEdgesByCut = (objectSegmentIds.get(cutTriangleId)).size();
            if (numberOfSplitEdgesByCut == 1) {
              currentObjectSegmentIds = objectSegmentIds.get(cutTriangleId);
              int currentObjectSegmentId = currentObjectSegmentIds.get(0);
              cutTriangleIdThatCutsObjectSegment = new Vector<Integer>();
              cutTriangleIdThatCutsObjectSegment.add(cutTriangleId);

              Vector<Integer> ids = new Vector<Integer>();
              getVectorIdsOf6IntEntriesIn6Vectors(objectTetrahedronId, -1, currentObjectSegmentId, cutTriangleId, -1, isAbove,
                  this.m_intersectionPointInObjectTetrahedronId, this.m_intersectionPointInObjectTriangleId, this.m_intersectionPointInObjectSegmentId,
                  this.m_intersectionPointInCutTriangleId, this.m_intersectionPointInCutSegmentId,
                  this.m_intersectionPointAbove, ids);

              Vector<Integer> ids2 = new Vector<Integer>();
              getVectorIdsOf6IntEntriesIn6Vectors(-2, objectTriangleId, -1, cutTriangleId, -2, isAbove,
                  this.m_intersectionPointInObjectTetrahedronId, this.m_intersectionPointInObjectTriangleId, this.m_intersectionPointInObjectSegmentId,
                  this.m_intersectionPointInCutTriangleId, this.m_intersectionPointInCutSegmentId,
                  this.m_intersectionPointAbove, ids2);

              // get the triangles
              for (int pointId = 0; pointId < 2; pointId++) {
                int currentVertexId = objectConnectSegment[currentObjectSegmentId][pointId];
                int currentVertexIsAbove = pointsAbove[currentVertexId];

                if (isAbove == currentVertexIsAbove) {
                  // new, better, version
                  Vector<Integer> currentConnectTriangleType = new Vector<Integer>();
                  currentConnectTriangleType.add(ids2.get(0));
                  currentConnectTriangleType.add(currentVertexId);
                  currentConnectTriangleType.add(ids.get(0));

                  // check whether the normal of the triangle points in the same direction - if not, turn it around
                  secureThatTriangleNormalOfConnectTriangleTypeGoesInSameDirectionLikeTheNormalOfTriangle(objectTriangles.get(objectTriangleId), 
                      this.m_intersectionPoints, currentConnectTriangleType);

                  this.m_triangulationOfCutObjectTetrahedronFacesConnectTriangle.add(currentConnectTriangleType);
                  this.m_TriangleOfTriangulationAbove.add(currentVertexIsAbove);
                  this.m_TriangleOfTriangulationInObjectTriangleId.add(objectTriangleId);
                  this.m_TriangleOfTriangulationInObjectTetrahedronId.add(objectTetrahedronId);
                }
              }
            }
          }
        }

        // get the triangulation which derives from cut triangles whos segments have two intersections with the object triangle
        for (int cutTriangleId = 0; cutTriangleId < numberOfCutTriangles; cutTriangleId++) {
          for (int above = 0; above < 2; above++) {
            int isAbove;
            if (this.phiCCWAboveFactor == -1) {
              isAbove = (int) (Math.pow(2.0, above) - (2.0 * above));
            } else {
              isAbove = above;
            }
            Vector<Integer> ids = new Vector<Integer>();
            getVectorIdsOf6IntEntriesIn6Vectors(-2, objectTriangleId, -1, cutTriangleId, -2, isAbove,
                this.m_intersectionPointInObjectTetrahedronId, this.m_intersectionPointInObjectTriangleId, this.m_intersectionPointInObjectSegmentId,
                this.m_intersectionPointInCutTriangleId, this.m_intersectionPointInCutSegmentId,
                this.m_intersectionPointAbove, ids);

            int numberOfCurrentIntersectionPoints = ids.size();
            if (numberOfCurrentIntersectionPoints == 2) {
              for (int pointId = 0; pointId < 2; pointId++) {
                int currentVertexId = objectConnectSegment[currentObjectSegmentIds.get(0)][pointId];
                int currentVertexIsAbove = pointsAbove[currentVertexId];

                if (isAbove == currentVertexIsAbove) {
                  // new, better, version
                  Vector<Integer> currentConnectTriangleType = new Vector<Integer>();
                  currentConnectTriangleType.add(ids.get(0));
                  currentConnectTriangleType.add(ids.get(1));
                  currentConnectTriangleType.add(currentVertexId);

                  // check whether the normal of the triangle points in the same direction - if not, turn it around
                  secureThatTriangleNormalOfConnectTriangleTypeGoesInSameDirectionLikeTheNormalOfTriangle(objectTriangles.get(objectTriangleId), 
                      this.m_intersectionPoints, currentConnectTriangleType);

                  this.m_triangulationOfCutObjectTetrahedronFacesConnectTriangle.add(currentConnectTriangleType);
                  this.m_TriangleOfTriangulationAbove.add(currentVertexIsAbove);
                  this.m_TriangleOfTriangulationInObjectTriangleId.add(objectTriangleId);
                  this.m_TriangleOfTriangulationInObjectTetrahedronId.add(objectTetrahedronId);
                }
              }
            }
          }
        }

        for (int cutTriangleId = 0; cutTriangleId < numberOfCutTriangles; cutTriangleId++) {
          for (int above = 0; above < 2; above++) {
            int isAbove;
            if (this.phiCCWAboveFactor == -1) {
              isAbove = (int) (Math.pow(2.0, above) - (2.0 * above));
            } else {
              isAbove = above;
            }
            int idFirstPoint = 0;
            boolean theCurrentCutIsAtTheCutFront = false;
            for (int edgeId = 0; edgeId < 3; edgeId++) {
              if (cutNeighbours[cutTriangleId][edgeId] == -1) {
                Vector<Integer> ids = new Vector<Integer>();
                getVectorIdsOf6IntEntriesIn6Vectors(-2, objectTriangleId, -1, -2, cutTriangleId * 3 + edgeId, isAbove,
                    this.m_intersectionPointInObjectTetrahedronId, this.m_intersectionPointInObjectTriangleId, this.m_intersectionPointInObjectSegmentId,
                    this.m_intersectionPointInCutTriangleId, this.m_intersectionPointInCutSegmentId,
                    this.m_intersectionPointAbove, ids);

                if (ids.size() > 0) {
                  idFirstPoint = ids.get(0);
                  theCurrentCutIsAtTheCutFront = true;
                  cutFront.add(this.m_intersectionPoints.get(ids.get(0)));  // watch out every node appears twice because of the above!
                }
              }
            }

            if (theCurrentCutIsAtTheCutFront) {
              int id1 = 0;

              for (int edgeId = 0; edgeId < 3; edgeId++) {
                for (int iter = 0; iter < this.m_objectSplitSegmentIds.size(); iter++) {
                  if (((objectTriangleId / 4) * 6 + edgesOnTetrahedronFaces[objectTriangleId % 4][edgeId]) == this.m_objectSplitSegmentIds.get(iter)) {
                    id1 = iter;
                  }
                }
              }

              int globalSegmentNumber = this.m_objectSplitSegmentIds.get(id1);
              int nodeId0 = objectConnectSegment[globalSegmentNumber][0];
              int nodeId1 = objectConnectSegment[globalSegmentNumber][1];

              int nodeIdSpecial = 0;
              for (int nodeId = 0; nodeId < 3; nodeId++) {
                if (nodeId0 != objectConnectTriangle[objectTriangleId][nodeId] && nodeId1 != objectConnectTriangle[objectTriangleId][nodeId]) {
                  nodeIdSpecial = objectConnectTriangle[objectTriangleId][nodeId];
                }
              }

              int currentVertexIsAbove = pointsAbove[nodeId0];

              if (isAbove == currentVertexIsAbove) {
                // new, better, version
                Vector<Integer> currentConnectTriangleType = new Vector<Integer>();
                currentConnectTriangleType.add(idFirstPoint);
                currentConnectTriangleType.add(nodeId0);
                currentConnectTriangleType.add(nodeIdSpecial);

                // check whether the normal of the triangle points in the same direction - if not, turn it around
                secureThatTriangleNormalOfConnectTriangleTypeGoesInSameDirectionLikeTheNormalOfTriangle(objectTriangles.get(objectTriangleId), 
                    this.m_intersectionPoints, currentConnectTriangleType);

                this.m_triangulationOfCutObjectTetrahedronFacesConnectTriangle.add(currentConnectTriangleType);
                this.m_TriangleOfTriangulationAbove.add(currentVertexIsAbove);
                this.m_TriangleOfTriangulationInObjectTriangleId.add(objectTriangleId);
                this.m_TriangleOfTriangulationInObjectTetrahedronId.add(objectTetrahedronId);
              }

              currentVertexIsAbove = pointsAbove[nodeId1];

              if (isAbove == currentVertexIsAbove) {
                // new, better, version
                Vector<Integer> currentConnectTriangleType2 = new Vector<Integer>();
                currentConnectTriangleType2.add(idFirstPoint);
                currentConnectTriangleType2.add(nodeId1);
                currentConnectTriangleType2.add(nodeIdSpecial);

                // check whether the normal of the triangle points in the same direction - if not, turn it around
                secureThatTriangleNormalOfConnectTriangleTypeGoesInSameDirectionLikeTheNormalOfTriangle(objectTriangles.get(objectTriangleId), 
                    this.m_intersectionPoints, currentConnectTriangleType2);

                this.m_triangulationOfCutObjectTetrahedronFacesConnectTriangle.add(currentConnectTriangleType2);
                this.m_TriangleOfTriangulationAbove.add(currentVertexIsAbove);
                this.m_TriangleOfTriangulationInObjectTriangleId.add(objectTriangleId);
                this.m_TriangleOfTriangulationInObjectTetrahedronId.add(objectTetrahedronId);
              }
            }
          }
        }
      }
    }
  }

  public Vector<Vector<Integer>> getM_objectConnectTetrahedra() {
    return m_objectConnectTetrahedra;
  }

  public void setM_objectConnectTetrahedra(Vector<Vector<Integer>> objectConnectTetrahedra) {
    this.m_objectConnectTetrahedra = objectConnectTetrahedra;
  }

  public Vector<Vector<Integer>> getM_objectConnectTetrahedraWithEnrichedNodes() {
    return m_objectConnectTetrahedraWithEnrichedNodes;
  }

  public void setM_objectConnectTetrahedraWithEnrichedNodes(
      Vector<Vector<Integer>> objectConnectTetrahedraWithEnrichedNodes) {
    this.m_objectConnectTetrahedraWithEnrichedNodes = objectConnectTetrahedraWithEnrichedNodes;
  }

  public Vector<Integer> getM_globalFaceIdHasNeighbourWithglobalFaceId() {
    return m_globalFaceIdHasNeighbourWithglobalFaceId;
  }

  public void setM_globalFaceIdHasNeighbourWithglobalFaceId(Vector<Integer> globalFaceIdHasNeighbourWithglobalFaceId) {
    this.m_globalFaceIdHasNeighbourWithglobalFaceId = globalFaceIdHasNeighbourWithglobalFaceId;
  }

  public Vector<Integer> getM_signEnrichedObjectPoints() {
    return m_signEnrichedObjectPoints;
  }

  public void setM_signEnrichedObjectPoints(Vector<Integer> signEnrichedObjectPoints) {
    this.m_signEnrichedObjectPoints = signEnrichedObjectPoints;
  }

  public Vector<Integer> getM_branchEnrichedObjectPoints() {
    return m_branchEnrichedObjectPoints;
  }

  public void setM_branchEnrichedObjectPoints(Vector<Integer> branchEnrichedObjectPoints) {
    this.m_branchEnrichedObjectPoints = branchEnrichedObjectPoints;
  }

  /**
   * Returns the m_blendBranchEnrichedObjectPoints.
   * @return the m_blendBranchEnrichedObjectPoints
   */
  public Vector<Integer> getM_blendBranchEnrichedObjectPoints() {
    return m_blendBranchEnrichedObjectPoints;
  }

  /**
   * Sets the m_blendBranchEnrichedObjectPoints.
   * @param mBlendBranchEnrichedObjectPoints the m_blendBranchEnrichedObjectPoints to set
   */
  public void setM_blendBranchEnrichedObjectPoints(Vector<Integer> mBlendBranchEnrichedObjectPoints) {
    this.m_blendBranchEnrichedObjectPoints = mBlendBranchEnrichedObjectPoints;
  }

  public Vector<Integer> getM_intersectionPointInObjectTetrahedronId() {
    return m_intersectionPointInObjectTetrahedronId;
  }

  public void setM_intersectionPointInObjectTetrahedronId(Vector<Integer> intersectionPointInObjectTetrahedronId) {
    this.m_intersectionPointInObjectTetrahedronId = intersectionPointInObjectTetrahedronId;
  }

  public Vector<Point_3> getM_intersectionPoints() {
    return m_intersectionPoints;
  }

  public void setM_intersectionPoints(Vector<Point_3> intersectionPoints) {
    this.m_intersectionPoints = intersectionPoints;
  }

  public Vector<Integer> getM_intersectionPointAbove() {
    return m_intersectionPointAbove;
  }

  public void setM_intersectionPointAbove(Vector<Integer> intersectionPointAbove) {
    this.m_intersectionPointAbove = intersectionPointAbove;
  }

  public Vector<Integer> getM_TriangleOfTriangulationInObjectTetrahedronId() {
    return m_TriangleOfTriangulationInObjectTetrahedronId;
  }

  public void setM_TriangleOfTriangulationInObjectTetrahedronId(
      Vector<Integer> triangleOfTriangulationInObjectTetrahedronId) {
    this.m_TriangleOfTriangulationInObjectTetrahedronId = triangleOfTriangulationInObjectTetrahedronId;
  }

  public Vector<Vector<Integer>> getM_triangulationOfCutObjectTetrahedronFacesConnectTriangle() {
    return m_triangulationOfCutObjectTetrahedronFacesConnectTriangle;
  }

  public void setM_triangulationOfCutObjectTetrahedronFacesConnectTriangle(
      Vector<Vector<Integer>> triangulationOfCutObjectTetrahedronFacesConnectTriangle) {
    this.m_triangulationOfCutObjectTetrahedronFacesConnectTriangle = triangulationOfCutObjectTetrahedronFacesConnectTriangle;
  }

  public Vector<Integer> getM_TriangleOfTriangulationInObjectTriangleId() {
    return m_TriangleOfTriangulationInObjectTriangleId;
  }

  public void setM_TriangleOfTriangulationInObjectTriangleId(
      Vector<Integer> triangleOfTriangulationInObjectTriangleId) {
    this.m_TriangleOfTriangulationInObjectTriangleId = triangleOfTriangulationInObjectTriangleId;
  }

  public Vector<Integer> getM_TriangleOfTriangulationAbove() {
    return m_TriangleOfTriangulationAbove;
  }

  public void setM_TriangleOfTriangulationAbove(Vector<Integer> triangleOfTriangulationAbove) {
    this.m_TriangleOfTriangulationAbove = triangleOfTriangulationAbove;
  }

  public Vector<Integer> getM_objectSplitSegmentIds() {
    return m_objectSplitSegmentIds;
  }

  public void setM_objectSplitSegmentIds(Vector<Integer> objectSplitSegmentIds) {
    this.m_objectSplitSegmentIds = objectSplitSegmentIds;
  }

  public Vector<Point_3> getM_objectPoints() {
    return m_objectPoints;
  }

  public void setM_objectPoints(Vector<Point_3> objectPoints) {
    this.m_objectPoints = objectPoints;
  }

  private static void getTetConnectFromVtkCellArray(vtkCellArray myArray, int numberOfCellNodes, int[][] objectConnectTetrahedra, int numberOfCells, int numberOfObjectNodes) {
    vtkIdList currentElement = new vtkIdList(); 
    numberOfObjectNodes = 0;
    for (int elementId = 0; elementId < (numberOfCells * (numberOfCellNodes + 1)); elementId += (numberOfCellNodes + 1)) {
      myArray.GetCell(elementId, currentElement);
      for (int i = 0; i < numberOfCellNodes; i++) {
        objectConnectTetrahedra[(elementId / (numberOfCellNodes + 1))][i] = currentElement.GetId(i);
        if (numberOfObjectNodes < currentElement.GetId(i) + 1) {
          numberOfObjectNodes = currentElement.GetId(i) + 1;
        } 
      }
    }
  }

  private void getPointsFromVtkCellArray(int numberOfPoints, vtkPoints myPoints, double factor, double [][] pointsDouble) {
    if (m_objectPoints == null) {
      m_objectPoints = new Vector<Point_3>();
    } else {
      m_objectPoints.clear();
    }
    Point_3 pointT = null;
    double[] currentPointDouble = new double [3];
    for (int nodeId = 0; nodeId < numberOfPoints; nodeId++) {
      myPoints.GetPoint(nodeId, currentPointDouble);
      for (int i = 0; i < 3; i++) {
        currentPointDouble[i] = currentPointDouble[i] * factor; // this helps to visualize the points later as 3D glyphs in paraview
        pointsDouble[nodeId][i] = currentPointDouble[i];
      }
      pointT = new Point_3();
      pointT.set_coordinates(currentPointDouble[0], currentPointDouble[1], currentPointDouble[2]);
      m_objectPoints.add(pointT);
    }
  }
  
  private void getPointsFromVtkCellArray(int numberOfPoints, vtkPoints myPoints, double factor, double[][] cutGridPoints, Vector<Point_3> cutPoints) {
    double[] currentPointDouble = new double[3];
    for (int nodeId = 0; nodeId < numberOfPoints; nodeId++) {
      myPoints.GetPoint(nodeId, currentPointDouble);
      for (int i = 0; i < 3; i++) {
        currentPointDouble[i] = currentPointDouble[i] * factor; // this helps to visualize the points later as 3D glyphs in paraview
        cutGridPoints[nodeId][i] = currentPointDouble[i];
      }
      Point_3 point = new Point_3(currentPointDouble[0], currentPointDouble[1], currentPointDouble[2]);
      cutPoints.add(point);
      cutPointsList.add(point);
    }
  }

  private static void getConnectTriangleOfConnectTet(int numberOfCells, int[][] connectTetrahedra, int[][] nodesOnTetrahedronFaces, int[][] objectConnectTriangle) {
    for (int elementId = 0; elementId < numberOfCells; elementId++) {
      for (int faceId = 0; faceId < 4; faceId++) {
        for (int pointId = 0; pointId < 3; pointId++) {
          objectConnectTriangle[elementId * 4 + faceId][pointId] = connectTetrahedra[elementId][nodesOnTetrahedronFaces[faceId][pointId]];
        }
      }
    }
  }

  private static void getConnectSegmentOfConnectTet(int numberOfCells, int[][] connectTetrahedra, int[][] nodesOnTetrahedronEdges, int[][] objectConnectSegment) {
    int numberOfEdgeNodes = 2;
    int numberOfEdges = 6;
    for (int elementId = 0; elementId < numberOfCells; elementId++) {
      for (int edgeId = 0; edgeId < numberOfEdges; edgeId++) {
        for (int pointId = 0; pointId < numberOfEdgeNodes; pointId++) {
          objectConnectSegment[elementId * numberOfEdges + edgeId][pointId] = connectTetrahedra[elementId][nodesOnTetrahedronEdges[edgeId][pointId]];
        }
      }
    }
  }

  private static void getTrianglesFromConnectTriangleAndPointsDouble(int numberOfCells, int[][] ConnectTriangle, double[][] pointsDouble, Vector<Triangle_3> objectTriangles) {
    double [][] currentPointsDouble = new double[3][3];
    for (int cellId = 0; cellId < numberOfCells; cellId++) {
      for (int j = 0; j < 3; j++) {
        for (int i = 0; i < 3; i++) {
          currentPointsDouble[i][j] = pointsDouble[ConnectTriangle[cellId][j]][i];
        }
      }
      Point_3 point1 = new Point_3();
      point1.set_coordinates(currentPointsDouble[0][0], currentPointsDouble[1][0], currentPointsDouble[2][0]);
      Point_3 point2 = new Point_3();
      point2.set_coordinates(currentPointsDouble[0][1], currentPointsDouble[1][1], currentPointsDouble[2][1]);
      Point_3 point3 = new Point_3();
      point3.set_coordinates(currentPointsDouble[0][2], currentPointsDouble[1][2], currentPointsDouble[2][2]);
      Triangle_3 triangle = new Triangle_3(point1, point2, point3);
      objectTriangles.add(triangle);
    }
  }

  private static void getSegmentsFromConnectSegmentAndPointsDouble(int numberOfCells, int[][] ConnectSegment, double[][] pointsDouble, Vector<Segment_3> objectSegments) {
    double[][] currentPointsDouble = new double[3][2];
    for (int cellId = 0; cellId < numberOfCells; cellId++) {
      for (int j = 0; j < 2; j++) {
        for (int i = 0; i < 3; i++) {
          currentPointsDouble[i][j] = pointsDouble[ConnectSegment[cellId][j]][i];
        }
      }
      Point_3 point1 = new Point_3(currentPointsDouble[0][0], currentPointsDouble[1][0], currentPointsDouble[2][0]);
      Point_3 point2 = new Point_3(currentPointsDouble[0][1], currentPointsDouble[1][1], currentPointsDouble[2][1]);
      Segment_3 seg = new Segment_3(point1, point2);
      objectSegments.add(seg);
    }
  }

  private static int getTriangleConnectFromVtkCellArray(vtkCellArray myArray, int numberOfCellNodes, int[][] cutConnectTriangle, int numberOfCells, int numberOfCutPoints) {
    vtkIdList currentElement = new vtkIdList();  
    for (int elementId = 0; elementId < numberOfCells * (numberOfCellNodes + 1); elementId += (numberOfCellNodes + 1)) {
      myArray.GetCell(elementId, currentElement);
      for (int i = 0; i < numberOfCellNodes; i++) {
        cutConnectTriangle[(elementId / (numberOfCellNodes + 1))][i] = currentElement.GetId(i);
        if (numberOfCutPoints < currentElement.GetId(i) + 1) {
          numberOfCutPoints = currentElement.GetId(i) + 1;
        }
      }
    }
    return numberOfCutPoints;
  }

  private static void getConnectSegmentOfConnectTriangle(int numberOfCells, int[][] ConnectTriangle, int[][] cutConnectSegment) {
    int numberOfEdgeNodes = 2;
    int numberOfEdges = 3;
    int[][] nodesOnTriangleEdges = new int[3][2];
    nodesOnTriangleEdges[0][0] = 0;
    nodesOnTriangleEdges[0][1] = 1;
    nodesOnTriangleEdges[1][0] = 1;
    nodesOnTriangleEdges[1][1] = 2;
    nodesOnTriangleEdges[2][0] = 0;
    nodesOnTriangleEdges[2][1] = 2;
    for (int elementId = 0; elementId < numberOfCells; elementId++) {
      for (int edgeId = 0; edgeId < numberOfEdges; edgeId++) {
        for (int pointId = 0; pointId < numberOfEdgeNodes; pointId++) {
          cutConnectSegment[elementId * numberOfEdges + edgeId][pointId] = ConnectTriangle[elementId][nodesOnTriangleEdges[edgeId][pointId]];
        }
      }
    }
  }

  private void isPointAbove(Vector<Point_3> points, AABB_tree_Triangle_3_soup cutAaBbTree, Vector<Triangle_3> cutTriangles, 
      int[] pointsAbove, Vector<Integer> pointIdsAbove) {
    ListIterator<Point_3> pointsIterator = points.listIterator();
    int objectPointId = 0;
    while (pointsIterator.hasNext()) {
      Point_3 currentPoint = pointsIterator.next();

      Point_and_Integer closestPointOnCutAndIdOfClosestTriangleOfCut = cutAaBbTree.closest_point_and_primitive(currentPoint);
      int primitiveIdOfClosestTriangleOfCut = closestPointOnCutAndIdOfClosestTriangleOfCut.getSecond(); // closest primitive id
      Point_3 closestPointOnCut = closestPointOnCutAndIdOfClosestTriangleOfCut.getFirst();

      Vector_3 currentNormal = new Vector_3();
      Triangle_3 currentTriangle = cutTriangles.get(primitiveIdOfClosestTriangleOfCut);
      calculateNormalOfTriangle(currentTriangle, currentNormal);
      /*double squaredLengthCurrentNormal = currentNormal.squared_length();
      Vector_3 currentNormalWithLengthOne = currentNormal.div(Math.sqrt(squaredLengthCurrentNormal)); */
      
      IVector globalNormal = surface3d.getGlobalSurfaceNormalVector();
      IVector normalAux = new IVector(new IPoint3d(currentNormal.x(), currentNormal.y(), currentNormal.z()));
      if (globalNormal != null && normalAux.dot(globalNormal) < 0) {
        currentNormal.itimes(-1.0);
      } 

      Vector_3 connectionVectorBetweenPointAndReferencePoint = currentPoint.minus(closestPointOnCut);
      pointsAbove[objectPointId] = 0;
      //double tolerance = 2e-008;
      if (currentNormal.times(connectionVectorBetweenPointAndReferencePoint) >= 0) {
        pointsAbove[objectPointId] = 1;
      } /* else if (Math.abs(currentNormal.times(connectionVectorBetweenPointAndReferencePoint)) < tolerance) {
        pointsAbove[objectPointId] = 1;
      }  */
      if (pointsAbove[objectPointId] == 1) {
        pointIdsAbove.add(objectPointId);
      } 
      //  -((currentNormal*connectionVectorBetweenPointAndReferencePoint)==0);
      objectPointId++;
    }
  }
  
  private void isPointAbove2(Vector<Point_3> points, AABB_tree_Triangle_3_soup cutAaBbTree, Vector<Triangle_3> cutTriangles, 
      int[] pointsAbove, Vector<Integer> pointIdsAbove) {
    ListIterator<Point_3> pointsIterator = points.listIterator();
    int objectPointId = 0;
    while (pointsIterator.hasNext()) {
      Point_3 currentPoint = pointsIterator.next(); 
      int result = pointAbove(currentPoint);
      pointsAbove[objectPointId] = result;
      if (pointsAbove[objectPointId] == 1) {
        pointIdsAbove.add(objectPointId);
      }
      objectPointId++;
    }
  }

  private static void calculateNormalOfTriangle(Triangle_3 triangle, Vector_3 normalOfTriangle) {
    Vector_3 vectorPoint0ToPoint1 = new Vector_3(triangle.vertex(0), triangle.vertex(1));
    Vector_3 vectorPoint1ToPoint2 = new Vector_3(triangle.vertex(1), triangle.vertex(2));

    Vector_3 aux = CGAL_Kernel.cross_product(vectorPoint0ToPoint1, vectorPoint1ToPoint2);
    double squaredLengthCurrentNormal = aux.squared_length();
    Vector_3 currentNormalWithLengthOne = aux.div(Math.sqrt(squaredLengthCurrentNormal));
    normalOfTriangle.set_coordinates(currentNormalWithLengthOne.x(), currentNormalWithLengthOne.y(), currentNormalWithLengthOne.z());
  }

  private void getInformationAboutPartialAndCompleteCut(Vector<Segment_3> segments, AABB_tree_Triangle_3_soup cutAaBbTree, int[][] edgesOnTetrahedronFaces,
      int[][] objectSegmentIsSplit, Vector<Integer> objectSplitSegmentIds, int[][] objectTriangleIsSeparated, int[][] objectTrianglePartiallySeparated,
      Vector<Integer> objectTriangleIdsThatIntersectWithCut,
      int[] objectTetrahedronIsSeparated, int[] objectTetrahedronPartiallySeparated,
      Vector<Integer> objectTetrahedraIdsThatIntersectWithCut) {
    ListIterator<Segment_3> segmentIterator = segments.listIterator();
    int globalEdgeId = 0;
    while (segmentIterator.hasNext()) {
      Segment_3 currentSegment = segmentIterator.next();
      int elementId = globalEdgeId / 6;
      if (cutAaBbTree.number_of_intersected_primitives(currentSegment) > 0) {

        objectSegmentIsSplit[elementId][globalEdgeId - elementId * 6] = 1;
      } else {
        objectSegmentIsSplit[elementId][globalEdgeId - elementId * 6] = 0;
      }
      if (cutAaBbTree.number_of_intersected_primitives(currentSegment) > 1) {
        System.out.println("ObjectSegmentId " + globalEdgeId + " is intersected " + cutAaBbTree.number_of_intersected_primitives(currentSegment) + " times, the programm can't handle that!!");
        System.out.println(currentSegment.point(0).toString());
        System.out.println(currentSegment.point(1).toString());
        System.out.println("The cut front will be updated in order to solve this issue. The number of vertices will be altered at current step.");
        this.setTreatGeometry2(true);
        break;
      }
      if (objectSegmentIsSplit[elementId][globalEdgeId - elementId * 6] != 0) {
        objectSplitSegmentIds.add(globalEdgeId);
      }

      if (((globalEdgeId - 5) % 6) == 0) { // every time when we checked six segments of an element, we check whether the object element and its faces are intersecting with the cut
        int helpEdge = 0;
        for (int edgeId = 0; edgeId < 6; edgeId++) {
          helpEdge += objectSegmentIsSplit[elementId][edgeId];
        }
        if (helpEdge != 0) {
          int helpElement = 0;
          for (int faceId = 0; faceId < 4; faceId++) {
            int helpFace = 0;
            for (int edgeIdFace = 0; edgeIdFace < 3; edgeIdFace++) {
              helpFace += objectSegmentIsSplit[elementId][edgesOnTetrahedronFaces[faceId][edgeIdFace]];
            }
            if (helpFace > 1) {
              objectTriangleIsSeparated[elementId][faceId] = 1;
            } else {
              objectTriangleIsSeparated[elementId][faceId] = 0;
            }
            if (helpFace > 0) {
              objectTriangleIdsThatIntersectWithCut.add(elementId * 4 + faceId);
            }
            if (helpFace == 1) {
              objectTrianglePartiallySeparated[elementId][faceId] = 1;
            } else {
              objectTrianglePartiallySeparated[elementId][faceId] = 0;
            }
            helpElement += objectTriangleIsSeparated[elementId][faceId];
          }
          if (helpElement > 2) {
            objectTetrahedronIsSeparated[elementId] = 1;
          } else {
            objectTetrahedronIsSeparated[elementId] = 0;
          }
          if (helpElement < 3) {
            objectTetrahedronPartiallySeparated[elementId] = 1;
          } else {
            objectTetrahedronPartiallySeparated[elementId] = 0;
          }
          objectTetrahedraIdsThatIntersectWithCut.add(elementId);
        } else {
          objectTetrahedronIsSeparated[elementId] = 0;
          objectTetrahedronPartiallySeparated[elementId] = 0;
          for (int faceId = 0; faceId < 4; faceId++) {
            objectTriangleIsSeparated[elementId][faceId] = 0;
            objectTrianglePartiallySeparated[elementId][faceId] = 0;
          }
        }
      }
      globalEdgeId++;
    }
  }

  /**
   * Asserts the id or position from provided vector.
   * @param entry The id or position to be asserted
   * @param vector The provided vector 
   * @param id The auxiliary id or position
   * @return The asserted id or position from provided vector
   */
  public int getVectorIdOfIntEntry(int entry, Vector<Integer> vector, int id) {
    int maxId = vector.size();
    id = -1; // this is for the case, that the entry is not in the Vector -> when we plug that id into the vector, we receive an error and can see what the reason is!
    for (int currentId = 0; currentId < maxId; currentId++) {
      if (entry == vector.get(currentId)) {
        id = currentId;
      }
    }
    return id;
  }

  private static int getTetrahedronThatSurroundsPoint(Vector<Triangle_3> objectTriangles, Point_3 point) {
    int helper;
    Triangle_3 objectCurrentTriangle;
    Vector_3 normalOfCurrentFace;
    Point_3 pointVertex;
    Vector_3 connectionVectorCutCurrentPointAndObjectCurrentTriangleVertex;
    double test;
    
    int pointIsInObjectTetrahedronId = -1;
    int numberOfObjectTriangles = objectTriangles.size();
    int numberOfObjectTetrahedra = numberOfObjectTriangles / 4;
    for (int objectTetrahedronId = 0; objectTetrahedronId < numberOfObjectTetrahedra; objectTetrahedronId++) {
      helper = 0;
      for (int faceId = 0; faceId < 4; faceId++) {
        objectCurrentTriangle = objectTriangles.get(objectTetrahedronId * 4 + faceId);
        normalOfCurrentFace = new Vector_3();
        calculateNormalOfTriangle(objectCurrentTriangle, normalOfCurrentFace);

        pointVertex = objectTriangles.get(objectTetrahedronId * 4 + faceId).vertex(0);
        connectionVectorCutCurrentPointAndObjectCurrentTriangleVertex = point.minus(pointVertex);

        test = normalOfCurrentFace.times(connectionVectorCutCurrentPointAndObjectCurrentTriangleVertex);
        if (test <= 0) {
          helper += 1;
        }
      }
      if (helper == 4) {
        pointIsInObjectTetrahedronId = objectTetrahedronId;
      }
    }
    return pointIsInObjectTetrahedronId;
  }

  /**
   * Asserts the id's or positions from provided vector.
   * @param entry The id or position to be asserted
   * @param vector The provided vector
   * @param ids The asserted id's or positions
   */
  public void getVectorIdsOfIntEntry(int entry, Vector<Integer> vector, Vector<Integer> ids) {
    int maxId = vector.size();
    for (int currentId = 0; currentId < maxId; currentId++) {
      if (entry == vector.get(currentId)) {
        ids.add(currentId);
      }
    }
  }

  /**
   * Sets the points located above the surface discontinuity in vector pointsAbove.
   * @param points all points
   * @param pointsAbove the points above surface discontinuity to set
   */
  public void pointsAbove(Vector<Point_3> points, Vector<Integer> pointsAbove) {
    cutAaBbTree.clear();
    cutAaBbTree.rebuild(m_cutTriangles.listIterator());
    ListIterator<Point_3> iter = points.listIterator();
    int currentPointId = 0;
    while (iter.hasNext()) {
      Point_3 currentPoint = iter.next();
      Point_and_Integer closestPointOnCutAndIdOfClosestTriangleOfCut = cutAaBbTree.closest_point_and_primitive(currentPoint);
      int primitiveIdOfClosestTriangleOfCut = closestPointOnCutAndIdOfClosestTriangleOfCut.getSecond(); // closest primitive id
      Point_3 closestPointOnCut = closestPointOnCutAndIdOfClosestTriangleOfCut.getFirst();
      Triangle_3 iteratorOfClosestTriangleOfCut = m_cutTriangles.elementAt(primitiveIdOfClosestTriangleOfCut);

      Vector_3 currentNormal = new Vector_3();
      Triangle_3 currentTriangle = iteratorOfClosestTriangleOfCut; //primitiveIdOfClosestTriangleOfCut;
      calculateNormalOfTriangle(currentTriangle, currentNormal);
      /*double squaredLengthCurrentNormal = currentNormal.squared_length();
      Vector_3 currentNormalWithLengthOne = currentNormal.div(Math.sqrt(squaredLengthCurrentNormal)); */
      
      IVector globalNormal = surface3d.getGlobalSurfaceNormalVector();
      IVector normalAux = new IVector(new IPoint3d(currentNormal.x(), currentNormal.y(), currentNormal.z()));
      if (globalNormal != null && normalAux.dot(globalNormal) < 0) {
        currentNormal.itimes(-1.0); 
      } 

      Vector_3 connectionVectorBetweenPointAndReferencePoint = currentPoint.minus(closestPointOnCut); //currentPoint-closestPointOnCut;
      int result = 0;
      //double tolerance = 2e-008;
      if (currentNormal.times(connectionVectorBetweenPointAndReferencePoint) >= 0) {
        result = 1;
      } /*else if (Math.abs(currentNormal.times(connectionVectorBetweenPointAndReferencePoint)) < tolerance) {
        result = 1;
      } */
      pointsAbove.add(result);
      currentPointId = currentPointId + 1;
    }
  }
  
  /**
   * Sets the points located above the surface discontinuity in vector pointsAbove.
   * @param points all points
   * @param pointsAbove the points above surface discontinuity to set
   */
  public void pointsAbove2(Vector<Point_3> points, Vector<Integer> pointsAbove) {
    ListIterator<Point_3> iter = points.listIterator();
    int currentPointId = 0;
    while (iter.hasNext()) {
      Point_3 currentPoint = iter.next();
      int result = pointAbove(currentPoint);
      pointsAbove.add(result);
      currentPointId = currentPointId + 1;
    }
  }

  /**
   * Sets the R_Phi_XAndYOfPointsDependentOnCutFront.
   * @param points the provided points
   * @param r the provided radius
   * @param phi the provided angle
   * @param x the provided x
   * @param y the provided y
   * @param idClosestCutBoundarySegment the idClosestCutBoundarySegment
   */
  public void getR_Phi_XAndYOfPointsDependentOnCutFront(Vector<Point_3> points, Vector<Double> r, Vector<Double> phi, 
      Vector<Double> x, Vector<Double> y, Vector<Integer> idClosestCutBoundarySegment) {

    ListIterator<Point_3> iter = points.listIterator();
    int currentPointId = 0;
    while (iter.hasNext()) {
      Point_3 point = iter.next();

      // we could also choose to check the distance to the tree that derives from the cut direction - maybe we even have
      // to build a triangle tree of all the triangles involved in the element
      AABB_tree_Segment_3_soup cutBoundaryAaBbTree = new AABB_tree_Segment_3_soup(m_cutBoundary.listIterator());
      Point_and_Integer closestPointToCutBoundaryAndIdOfClosestSegmentOfCutBoundary = cutBoundaryAaBbTree.closest_point_and_primitive(point);
      Point_3 closestPoint = closestPointToCutBoundaryAndIdOfClosestSegmentOfCutBoundary.getFirst();

      Vector_3 connectionVectorBetweenPointAndReferencePoint = point.minus(closestPoint);
      double squaredLengthOfVector = connectionVectorBetweenPointAndReferencePoint.squared_length();
      r.set(currentPointId, Math.sqrt(squaredLengthOfVector));

      int primitiveIdOfClosestSegmentOfCutBoundary = closestPointToCutBoundaryAndIdOfClosestSegmentOfCutBoundary.getSecond();
      Segment_3 iteratorOfClosestSegmentOfCutBoundary = m_cutBoundary.elementAt(primitiveIdOfClosestSegmentOfCutBoundary);
      int idOfClosestSegmentOfCutBoundary = m_cutBoundary.indexOf(iteratorOfClosestSegmentOfCutBoundary);

      idClosestCutBoundarySegment.set(currentPointId, idOfClosestSegmentOfCutBoundary);

      double currentX = 0;
      for (int i = 0; i < 3; i++) {
        currentX += connectionVectorBetweenPointAndReferencePoint.cartesian(i)
            // *(m_cutBoundaryTransformationMatrices[idOfClosestSegmentOfCutBoundary])[i][0];
            * (m_cutBoundaryTransformationMatrices.get(idOfClosestSegmentOfCutBoundary)).getElement(i, 0);
      }
      x.set(currentPointId, currentX);

      double currentY = 0;
      for (int i = 0; i < 3; i++) {
        currentY += connectionVectorBetweenPointAndReferencePoint.cartesian(i)
            // *(m_cutBoundaryTransformationMatrices[idOfClosestSegmentOfCutBoundary])[i][1];
            * (m_cutBoundaryTransformationMatrices.get(idOfClosestSegmentOfCutBoundary)).getElement(i, 1);
      }
      y.set(currentPointId, currentY);

      double curXLessThanZero = 0;
      if (currentX < 0) {
        curXLessThanZero = 1;
      }
      double curXGreaterThanZero = 0;
      if (currentX > 0) {
        curXGreaterThanZero = 1;
      }
      double curXEqualToZero = 0;
      if (currentX == 0) {
        curXEqualToZero = 1;
      }
      double curYLessThanZero = 0;
      if (currentY < 0) {
        curYLessThanZero = 1;
      }
      double curYGreaterThanZero = 0;
      if (currentY > 0) {
        curYGreaterThanZero = 1;
      }
      double curYEqualToZero = 0;
      if (currentY == 0) {
        curYEqualToZero = 1;
      }
      if (currentX != 0) {
        double auxV = (curXLessThanZero) * (Math.atan(currentY / currentX) + (-(curYLessThanZero) + (curYGreaterThanZero)
            + (curYEqualToZero) * (curXLessThanZero)) * Math.atan(1.0) * 4) + (curXGreaterThanZero) * Math.atan(currentY / currentX);
        double phiPositive = Math.abs(auxV) * this.phiCCWAboveFactor;
        if (pointAbove(point) == 1) {
          phi.set(currentPointId, phiPositive);
        } else {
          phi.set(currentPointId, -1.0 * phiPositive);
        } 
        //phi.set(currentPointId, auxV);
        
      } else {
        if (currentY != 0) {
          double auxW = (curXEqualToZero) * (((curYGreaterThanZero) - (curYLessThanZero)) * Math.atan(1.0) * 2);
          double phiPositive = Math.abs(auxW) * this.phiCCWAboveFactor;
          if (pointAbove(point) == 1) {
            phi.set(currentPointId, phiPositive);
          } else {
            phi.set(currentPointId, -1.0 * phiPositive);
          } 
          //phi.set(currentPointId, auxW);
        } else {
          phi.set(currentPointId, 0.0);
          //std::cerr << "There exist integration points that lie ON the cut front" << std::endl;
        }
      }
      currentPointId++;
    }
  }

  /**
   * Returns the RAndPhiOfPointDependentOnCutFront.
   * @param point the provided point
   * @param r the provided radius
   * @param phi the provided angle
   * @return the RAndPhiOfPointDependentOnCutFront
   */
  public HashMap<String, Double> getRAndPhiOfPointDependentOnCutFront(Point_3 point, double r, double phi) {
    // we could also choose to check the distance to the tree that derives from the cut direction - maybe we even have
    // to build a triangle tree of all the triangles involved in the element
    AABB_tree_Segment_3_soup cutBoundaryAaBbTree = new AABB_tree_Segment_3_soup(this.m_cutBoundary.listIterator());
    Point_and_Integer closestPointToCutBoundaryAndIdOfClosestSegmentOfCutBoundary = cutBoundaryAaBbTree.closest_point_and_primitive(point);
    Point_3 closestPoint = closestPointToCutBoundaryAndIdOfClosestSegmentOfCutBoundary.getFirst();

    Vector_3 connectionVectorBetweenPointAndReferencePoint = point.minus(closestPoint);
    double squaredLengthOfVector = connectionVectorBetweenPointAndReferencePoint.squared_length();
    r = Math.sqrt(squaredLengthOfVector);

    int primitiveIdOfClosestSegmentOfCutBoundary = closestPointToCutBoundaryAndIdOfClosestSegmentOfCutBoundary.getSecond();
    Segment_3 iteratorOfClosestSegmentOfCutBoundary = this.m_cutBoundary.elementAt(primitiveIdOfClosestSegmentOfCutBoundary);
    int idOfClosestSegmentOfCutBoundary = this.m_cutBoundary.indexOf(iteratorOfClosestSegmentOfCutBoundary);

    IMatrix currentTransformationMatrix = this.m_cutBoundaryTransformationMatrices.get(idOfClosestSegmentOfCutBoundary);
    double x = 0;
    for (int i = 0; i < 3; i++) {
      // x += connectionVectorBetweenPointAndReferencePoint[i]
      //   *(m_cutBoundaryTransformationMatrices[idOfClosestSegmentOfCutBoundary])[i][0];
      x += connectionVectorBetweenPointAndReferencePoint.cartesian(i) * currentTransformationMatrix.getElement(i, 0);
    }

    double y = 0;
    for (int i = 0; i < 3; i++) {
      // y += connectionVectorBetweenPointAndReferencePoint[i]
      //   *(m_cutBoundaryTransformationMatrices[idOfClosestSegmentOfCutBoundary])[i][1];
      y += connectionVectorBetweenPointAndReferencePoint.cartesian(i) * currentTransformationMatrix.getElement(i, 1);
    }

    double xLessThanZero = 0;
    if (x < 0) {
      xLessThanZero = 1;
    }
    double xGreaterThanZero = 0;
    if (x > 0) {
      xGreaterThanZero = 1;
    }
    double xEqualToZero = 0;
    if (x == 0) {
      xEqualToZero = 1;
    }
    double yLessThanZero = 0;
    if (y < 0) {
      yLessThanZero = 1;
    }
    double yGreaterThanZero = 0;
    if (y > 0) {
      yGreaterThanZero = 1;
    }
    double yEqualToZero = 0;
    if (y == 0) {
      yEqualToZero = 1;
    }
    if (x != 0) {
      phi = xLessThanZero * (Math.atan(y / x) + (-(yLessThanZero) + (yGreaterThanZero) + (yEqualToZero) * (xLessThanZero)) * Math.atan(1.0) * 4) + (xGreaterThanZero) * Math.atan(y / x); 
      //  atan(1.0)*4 = pi = 3.1415...                  
    } else {
      if (y != 0) {
        phi = xEqualToZero * (((yGreaterThanZero) - (yLessThanZero)) * Math.atan(1.0) * 2);
      } else {
        phi = 0;
        //std::cerr << "There exist integration points that lie ON the cut front" << std::endl;
      }
    }
    
    HashMap<String, Double> rAndPhi = new HashMap<String, Double>();
    rAndPhi.put("r", r);
    double phiPositive = Math.abs(phi) * this.phiCCWAboveFactor;
    if (pointAbove(point) == 1) {
      rAndPhi.put("phi", phiPositive);
    } else {
      rAndPhi.put("phi", -1.0 * phiPositive);
    } 
    //rAndPhi.put("phi", phi);
    
    return rAndPhi;
  }

  /**
   * Returns the radius of provided point.
   * @param point the provided point
   * @return the radius of provided point
   */
  public double getROfPoint(Point_3 point) {
    // we could also choose to check the distance to the tree that derives from the cut direction - maybe we even have
    // to build a triangle tree of all the triangles involved in the element
    AABB_tree_Segment_3_soup cutBoundaryAaBbTree = new AABB_tree_Segment_3_soup(m_cutBoundary.listIterator());
    Point_and_Integer closestPointToCutBoundaryAndIdOfClosestSegmentOfCutBoundary = cutBoundaryAaBbTree.closest_point_and_primitive(point);
    Point_3 closestPoint = closestPointToCutBoundaryAndIdOfClosestSegmentOfCutBoundary.getFirst();

    Vector_3 connectionVectorBetweenPointAndReferencePoint = point.minus(closestPoint);
    double squaredLengthOfVector = connectionVectorBetweenPointAndReferencePoint.squared_length();
    double r = Math.sqrt(squaredLengthOfVector);
    return r;
  }

  /**
   * Returns 1 if the provided point is above the surface discontinuity and 0 if it isn't.
   * @param point the provided point
   * @return 1 if the provided point is above the surface discontinuity and 0 if it isn't
   */
  public int pointAbove(Point_3 point) {
    cutAaBbTree.clear();
    cutAaBbTree.rebuild(m_cutTriangles.listIterator());
    Point_and_Integer closestPointOnCutAndIdOfClosestTriangleOfCut = cutAaBbTree.closest_point_and_primitive(point);
    int primitiveIdOfClosestTriangleOfCut = closestPointOnCutAndIdOfClosestTriangleOfCut.getSecond(); // closest primitive id
    Point_3 closestPointOnCut = closestPointOnCutAndIdOfClosestTriangleOfCut.getFirst();
    Triangle_3 iteratorOfClosestTriangleOfCut = m_cutTriangles.elementAt(primitiveIdOfClosestTriangleOfCut);

    Vector_3 currentNormal = new Vector_3();
    Triangle_3 currentTriangle = iteratorOfClosestTriangleOfCut;
    calculateNormalOfTriangle(currentTriangle, currentNormal);
    /*double squaredLengthCurrentNormal = currentNormal.squared_length();
    Vector_3 currentNormalWithLengthOne = currentNormal.div(Math.sqrt(squaredLengthCurrentNormal)); */
    
    IVector globalNormal = surface3d.getGlobalSurfaceNormalVector();
    IVector normalAux = new IVector(new IPoint3d(currentNormal.x(), currentNormal.y(), currentNormal.z()));
    if (globalNormal != null && normalAux.dot(globalNormal) < 0) {
      currentNormal.itimes(-1.0);
    } 

    Vector_3 connectionVectorBetweenPointAndReferencePoint = point.minus(closestPointOnCut);
    int result = 0;
    //double tolerance = 2e-008;
    if (currentNormal.times(connectionVectorBetweenPointAndReferencePoint) >= 0) {
      result = 1;
    } /*else if (Math.abs(currentNormal.times(connectionVectorBetweenPointAndReferencePoint)) < tolerance) {
      result = 1;
    } */
    return (result);
  }

  private static void deleteMultipleInts(Vector<Integer> ids) {
    Collections.sort(ids);

    Vector<Integer> temporaryIds = new Vector<Integer>();
    int lastId = ids.firstElement();
    temporaryIds.add(lastId);
    ListIterator<Integer> iter = ids.listIterator();
    while (iter.hasNext()) {
      int currentId = iter.next();
      if (currentId != lastId) {
        temporaryIds.add(currentId);
      }
      lastId = currentId;
    }

    ids.clear();
    ids.addAll(temporaryIds);
  }

  private static void getTransformationMatrixForOneElementOfCutboundary(int[] cutBoundarySegmentNodeIdsOfCutBoundaryTriangle, 
      Triangle_3 cutBoundaryTriangle, IMatrix transformationMatrix) {
    // compare to the matlab code of Christoph Paulus, in which the coordinate system is mostly called a,b,c
    Vector_3 b = new Vector_3();
    calculateNormalOfTriangle(cutBoundaryTriangle, b);
    /*double squaredLengthOfVector = b.squared_length();
    double d1 = Math.sqrt(squaredLengthOfVector);
    b = b.div(d1); */

    Point_3 pointA = cutBoundaryTriangle.vertex(cutBoundarySegmentNodeIdsOfCutBoundaryTriangle[0]);
    Point_3 pointB = cutBoundaryTriangle.vertex(cutBoundarySegmentNodeIdsOfCutBoundaryTriangle[1]);
    Vector_3 c = pointA.minus(pointB);
    double squaredLengthOfVector = c.squared_length();
    double d2 = Math.sqrt(squaredLengthOfVector);
    c = c.div(d2);
    Vector_3 a = CGAL_Kernel.cross_product(b, c);
    int nodeIdThatIsNotInCutBoundary = 3 - (cutBoundarySegmentNodeIdsOfCutBoundaryTriangle[0] + cutBoundarySegmentNodeIdsOfCutBoundaryTriangle[1]);
    Point_3 pointC = cutBoundaryTriangle.vertex(nodeIdThatIsNotInCutBoundary);
    Point_3 pointD = cutBoundaryTriangle.vertex(cutBoundarySegmentNodeIdsOfCutBoundaryTriangle[0]);
    Vector_3 vectorFromPointInTriangleToPointOfSegment = pointD.minus(pointC);
    int test = 0;
    if (vectorFromPointInTriangleToPointOfSegment.times(a) > 0) {
      test = 1;
    }
    int aPointsInRightDirection = 2 * (test) - 1;
    if (aPointsInRightDirection == -1) {
      System.out.println("WATCH OUT: one of the cut triangles is not constructed in the way it is supposed to be!\n"
          + "For further information please contact Christoph Paulus\n");
    }
    for (int i = 0; i < 3; i++) {
      // transformationMatrix[i][0] = aPointsInRightDirection*a[i];
      // transformationMatrix[i][1] = b[i];
      // transformationMatrix[i][2] = aPointsInRightDirection*c[i];
      transformationMatrix.setElement(i, 0, aPointsInRightDirection * a.cartesian(i));
      transformationMatrix.setElement(i, 1, b.cartesian(i));
      transformationMatrix.setElement(i, 2, aPointsInRightDirection * c.cartesian(i));
    }
  }

  private static void getVectorIdsOf6IntEntriesIn6Vectors(int Entry0, int Entry1, int Entry2, int Entry3, int Entry4, int Entry5,
      Vector<Integer> Vector0, Vector<Integer> Vector1, Vector<Integer> Vector2, Vector<Integer> Vector3, Vector<Integer> Vector4, 
      Vector<Integer> Vector5, Vector<Integer> ids) {
    int maxId = Vector0.size();
    for (int currentId = 0; currentId < maxId; currentId++) {
      if ((Entry0 == Vector0.get(currentId) || Entry0 == -2) 
          && (Entry1 == Vector1.get(currentId)  || Entry1 == -2) 
          && (Entry2 == Vector2.get(currentId)  || Entry2 == -2) 
          && (Entry3 == Vector3.get(currentId)  || Entry3 == -2) 
          && (Entry4 == Vector4.get(currentId)  || Entry4 == -2) 
          && (Entry5 == Vector5.get(currentId)  || Entry5 == -2)) {
        ids.add(currentId);
      }
    }
  }

  private static boolean compare_DoubleAndInt(Map<Double, Integer> l, Map<Double, Integer> r) {
    Map.Entry<Double, Integer> entryL = l.entrySet().iterator().next();
    double doubleL = entryL.getKey();

    Map.Entry<Double, Integer> entryR = r.entrySet().iterator().next();
    double doubleR = entryR.getKey();

    return (doubleL < doubleR);
  }

  private static void secureThatTriangleNormalOfConnectTriangleTypeGoesInSameDirectionLikeTheNormalOfTriangle(Triangle_3 triangle1, 
      Vector<Point_3> points, Vector<Integer> currentConnectTriangle) {
    Vector_3 normalOfTriangle1 = new Vector_3();
    calculateNormalOfTriangle(triangle1, normalOfTriangle1);

    Triangle_3 triangle2 = new Triangle_3(points.get(currentConnectTriangle.get(0)),
        points.get(currentConnectTriangle.get(1)),
        points.get(currentConnectTriangle.get(2)));
    Vector_3 normalOfTriangle2 = new Vector_3();
    calculateNormalOfTriangle(triangle2, normalOfTriangle2);

    if (normalOfTriangle1.times(normalOfTriangle2) < 0) {
      int elm0 = currentConnectTriangle.get(0);
      int elm1 = currentConnectTriangle.get(2);
      int elm2 = currentConnectTriangle.get(1);
      currentConnectTriangle.clear();
      currentConnectTriangle.add(0, elm0);
      currentConnectTriangle.add(1, elm1);
      currentConnectTriangle.add(2, elm2);
    }
  }

  private static void outputFromVtkContainersToVtkFile(vtkPoints pointContainerTopoDebug, vtkCellArray cellContainerTopoDebug, int numberOfCellNodes, String filenameTopoDebug) {
    vtkUnstructuredGrid myGridTopoDebug = new vtkUnstructuredGrid();
    myGridTopoDebug.SetPoints(pointContainerTopoDebug);
    if (numberOfCellNodes == 3) {
      myGridTopoDebug.SetCells(vtk.CellType.TRIANGLE.GetId(), cellContainerTopoDebug);
    } else if (numberOfCellNodes == 2) {
      myGridTopoDebug.SetCells(vtk.CellType.LINE.GetId(), cellContainerTopoDebug);
    }

    vtkUnstructuredGridWriter writerTopoDebug = new vtkUnstructuredGridWriter();

    writerTopoDebug.SetInputData(myGridTopoDebug);
    writerTopoDebug.SetFileName(filenameTopoDebug);
    writerTopoDebug.Write();

    pointContainerTopoDebug.Delete();
    cellContainerTopoDebug.Delete();
    myGridTopoDebug.Delete();
    writerTopoDebug.Delete();
  }

  private static void outputFromTrianglesToVtkFile(Vector<Triangle_3> triangles, String filename) {
    int numberOfCellNodes = 3;
    int numberOfCells = triangles.size();
    Vector<Point_3> points = new Vector<Point_3>();
    trianglesToPoints(triangles, points);
    vtkPoints pointContainerVtk = new vtkPoints();
    pointsToVtkPointContainer(points, pointContainerVtk);
    vtkCellArray triangleContainerVtk = new vtkCellArray();
    cellsToVtkCellContainer(numberOfCells, numberOfCellNodes, triangleContainerVtk);

    outputFromVtkContainersToVtkFile(pointContainerVtk, triangleContainerVtk, numberOfCellNodes, filename);
  }

  private static void trianglesToPoints(Vector<Triangle_3> triangles, Vector<Point_3> points) {
    ListIterator<Triangle_3> triangleIterator = triangles.listIterator();
    while (triangleIterator.hasNext()) {
      Triangle_3 currentTriangle = triangleIterator.next();
      for (int pointId = 0; pointId < 3; pointId++) {
        Point_3 trianglePoint = currentTriangle.vertex(pointId);
        points.add(trianglePoint);
      }
    }
  }

  private static void pointsToVtkPointContainer(Vector<Point_3> points, vtkPoints pointContainerVtk) {
    ListIterator<Point_3> pointIterator = points.listIterator();
    while (pointIterator.hasNext()) {
      Point_3 currentPoint = pointIterator.next();
      double[] currentPointDouble = new double[3];
      currentPointDouble[0] = currentPoint.x();
      currentPointDouble[1] = currentPoint.y();
      currentPointDouble[2] = currentPoint.z();

      pointContainerVtk.InsertNextPoint(currentPointDouble);
    }
  }

  private static void cellsToVtkCellContainer(int numberOfCells, int numberOfCellNodes, vtkCellArray cellContainerVtk) {
    vtkIdList currentCell = new vtkIdList();
    currentCell.SetNumberOfIds(numberOfCellNodes);
    for (int cellId = 0; cellId < numberOfCells; cellId++) {
      for (int nodeId = 0; nodeId < numberOfCellNodes; nodeId++) {
        currentCell.SetId(nodeId, (cellId * numberOfCellNodes + nodeId));
      }

      cellContainerVtk.InsertNextCell(currentCell);
    }
  }

  private static void outputFromSegmentsToVtkFile(Vector<Segment_3> segments, String filename) {
    int numberOfCellNodes = 2;
    int numberOfCells = segments.size();
    Vector<Point_3> points = new Vector<Point_3>();
    segmentsToPoints(segments, points);
    vtkPoints pointContainerVtk = new vtkPoints();
    pointsToVtkPointContainer(points, pointContainerVtk);
    vtkCellArray lineContainerVtk = new vtkCellArray();
    cellsToVtkCellContainer(numberOfCells, numberOfCellNodes, lineContainerVtk);

    outputFromVtkContainersToVtkFile(pointContainerVtk, lineContainerVtk, numberOfCellNodes, filename);
  }

  private static void segmentsToPoints(Vector<Segment_3> segments, Vector<Point_3> points) {
    ListIterator<Segment_3> segmentIterator = segments.listIterator();
    while (segmentIterator.hasNext()) {
      Segment_3 currentSegment = segmentIterator.next();
      for (int pointId = 0; pointId < 2; pointId++) {
        Point_3 segmentPoint = currentSegment.vertex(pointId);
        points.add(segmentPoint);
      }
    }
  }

  private static void outputFromPointsToVtkFile(Vector<Point_3> points, String filenameTopoDebug) {
    vtkPoints pointContainerVtk = new vtkPoints();
    pointsToVtkPointContainer(points, pointContainerVtk);

    vtkPolyData myGridTopoDebug = new vtkPolyData();
    myGridTopoDebug.SetPoints(pointContainerVtk);

    vtkPolyDataWriter writerTopoDebug = new vtkPolyDataWriter();

    writerTopoDebug.SetInputData(myGridTopoDebug);
    writerTopoDebug.SetFileName(filenameTopoDebug);
    writerTopoDebug.Write();

    pointContainerVtk.Delete();
    myGridTopoDebug.Delete();
    writerTopoDebug.Delete();
  }

  private static void writeSubTetrahedronsToVtkFile(Vector<Point_3> pointsX, String filename) {
    vtkPoints points = new vtkPoints();
    points.SetNumberOfPoints(5);
    points.InsertPoint(0, 1.0, 0.0, 0.0);
    points.InsertPoint(1, 0.0, 1.0, 0.0);
    points.InsertPoint(2, 0.0, 0.0, 0.0);
    points.InsertPoint(3, 0.0, 0.0, 1.0);
    points.InsertPoint(4, 0.0, -1.0, 0.0);

    // tetrahedron1
    vtkTetra tetra1 = new vtkTetra();
    tetra1.GetPointIds().SetId(0, 0);
    tetra1.GetPointIds().SetId(1, 1);
    tetra1.GetPointIds().SetId(2, 2);
    tetra1.GetPointIds().SetId(3, 3);

    // tetrahedron2
    vtkTetra tetra2 = new vtkTetra();
    tetra2.GetPointIds().SetId(0, 4);
    tetra2.GetPointIds().SetId(1, 0);
    tetra2.GetPointIds().SetId(2, 2);
    tetra2.GetPointIds().SetId(3, 3);

    // Create grid1
    vtkUnstructuredGrid grid1 = new vtkUnstructuredGrid();
    grid1.Allocate(1, 1);
    grid1.InsertNextCell(tetra1.GetCellType(), tetra1.GetPointIds());
    grid1.InsertNextCell(tetra2.GetCellType(), tetra2.GetPointIds());
    grid1.SetPoints(points);

    // Write file
    vtkUnstructuredGridWriter writer1 = new vtkUnstructuredGridWriter();
    writer1.SetFileName("subTetrahedrons.vtk");
    writer1.SetInputData(grid1);
    writer1.Update();
    writer1.Write();
  }

  @Override 
  public String toString() { 
    StringBuffer stringBuffer = new StringBuffer(); 

    if (m_objectPoints.isEmpty()) {
      stringBuffer.append("There is no object tetrahedra points \n");
    } else {
      stringBuffer.append("Tetrahedra coordinate points: variable m_objectPoints \n");
      ListIterator<Point_3> iterator = m_objectPoints.listIterator();
      int counter1 = 0;
      int counter2 = 0;
      while (iterator.hasNext()) {
        Point_3 pointOfTetrahedron = iterator.next();
        stringBuffer.append(pointOfTetrahedron.toString() + " | ");
        if ((counter1 == 4 * counter2) && (counter1 != 0)) {
          counter2++;
          stringBuffer.append("\n");
        }
        counter1++;
      }
      stringBuffer.append("\n");
    }

    stringBuffer.append("\n");

    if (m_objectConnectTetrahedra.isEmpty()) {
      stringBuffer.append("There is no object tetrahedra point ids \n");
    } else {
      stringBuffer.append("Tetrahedra point ids: variable m_objectConnectTetrahedra \n");
      ListIterator<Vector<Integer>> iterator = m_objectConnectTetrahedra.listIterator();
      while (iterator.hasNext()) {
        Vector<Integer> pointIdsOfCurrentTetrahedron = iterator.next();
        stringBuffer.append(pointIdsOfCurrentTetrahedron.toString() + "\n");
      }
    }

    stringBuffer.append("\n");

    if (m_objectTriangles.isEmpty()) {
      stringBuffer.append("There is no triangles coordinates from object tetrahedra faces \n");
    } else {
      stringBuffer.append("Tetrahedra face triangles coordinates: variable m_objectTriangles \n");
      ListIterator<Triangle_3> iterator = m_objectTriangles.listIterator();
      while (iterator.hasNext()) {
        Triangle_3 facesOfTetrahedron = iterator.next();
        stringBuffer.append(facesOfTetrahedron.toString() + "\n");
      }
    }

    stringBuffer.append("\n");

    if (m_cutBoundaryTriangles.isEmpty()) {
      stringBuffer.append("There is no Tetrahedra Partially Separated \n");
    } else {
      stringBuffer.append("Tetrahedra Partially Separated: variable m_cutBoundaryTriangles \n");
      ListIterator<Triangle_3> iterator = m_cutBoundaryTriangles.listIterator();
      while (iterator.hasNext()) {
        Triangle_3 triangle = iterator.next();
        stringBuffer.append(triangle.toString() + "\n");
      }
    }

    stringBuffer.append("\n");

    if (m_triangulationOfCutObjectTetrahedronFacesConnectTriangle.isEmpty()) {
      stringBuffer.append("There is no triangulation \n");
    } else {
      stringBuffer.append("variable m_triangulationOfCutObjectTetrahedronFacesConnectTriangle \n");
      stringBuffer.append("Number of triangle points = " + (m_triangulationOfCutObjectTetrahedronFacesConnectTriangle.size()) + "\n");
      ListIterator<Vector<Integer>> iterator = m_triangulationOfCutObjectTetrahedronFacesConnectTriangle.listIterator();
      while (iterator.hasNext()) {
        Vector<Integer> triangle = iterator.next();
        stringBuffer.append(triangle.toString() + "\n");
      }
    }

    stringBuffer.append("\n");

    if (m_TriangleOfTriangulationAbove.isEmpty()) {
      stringBuffer.append("There is no triangulation Above \n");
    } else {
      stringBuffer.append("variable m_TriangleOfTriangulationAbove \n");
      stringBuffer.append("Number of Triangles = " + (m_TriangleOfTriangulationAbove.size() / 3) + "\n");
      ListIterator<Integer> iterator = m_TriangleOfTriangulationAbove.listIterator();
      while (iterator.hasNext()) {
        int triangle = iterator.next();
        stringBuffer.append(triangle + " ");
      }
      stringBuffer.append("\n");
    }

    stringBuffer.append("\n");

    if (m_intersectionPoints.isEmpty()) {
      stringBuffer.append("There is no intersection points between object and cut \n");
    } else {
      stringBuffer.append("variable m_intersectionPoints \n");
      stringBuffer.append("Number of intersection points = " + (m_intersectionPoints.size()) + "\n");
      ListIterator<Point_3> iterator = m_intersectionPoints.listIterator();
      while (iterator.hasNext()) {
        Point_3 point = iterator.next();
        stringBuffer.append(point.toString() + "\n");
      }
    }

    stringBuffer.append("\n");

    if (m_cutBoundary.isEmpty()) {
      stringBuffer.append("The cut boundary was not found... \n");
    } else {
      stringBuffer.append("variable m_cutBoundary \n");
      stringBuffer.append("Number of segments = " + (m_cutBoundary.size()) + "\n");
      ListIterator<Segment_3> iterator = m_cutBoundary.listIterator();
      while (iterator.hasNext()) {
        Segment_3 point = iterator.next();
        stringBuffer.append(point.toString() + "\n");
      }
    }

    stringBuffer.append("\n");

    if (m_objectConnectTetrahedraWithEnrichedNodes.isEmpty()) {
      stringBuffer.append("The m_objectConnectTetrahedraWithEnrichedNodes is empty... \n");
    } else {
      stringBuffer.append("variable m_objectConnectTetrahedraWithEnrichedNodes \n");
      ListIterator<Vector<Integer>> iterator = m_objectConnectTetrahedraWithEnrichedNodes.listIterator();
      while (iterator.hasNext()) {
        Vector<Integer> connect = iterator.next();
        stringBuffer.append(connect.toString() + "\n");
      }
    }

    return stringBuffer.toString(); 
  }

  // in order to check the convergence, this function need to be called
  private void pointsInObjectTetrahedronNumber(String refGridFilename, Vector<Integer> pointsReferenceSolutionInObjectTetrahedronId, 
      Vector<Integer> pointsReferenceSolutionAbove, Vector<Double> pointsReferenceSolutionR, 
      Vector<Double> pointsReferenceSolutionPhi) {

    // define the reader, the grid, the points and the array, to receive information read from the vtk file
    vtkUnstructuredGridReader reader = new vtkUnstructuredGridReader();
    reader.SetFileName(refGridFilename);
    reader.Update();
    vtkUnstructuredGrid myGrid = reader.GetOutput();
    vtkPoints myPoints = myGrid.GetPoints();
    vtkCellArray myArray = myGrid.GetCells();

    // get the connect of the tetrahedra grid
    int numberOfCells = myGrid.GetNumberOfCells();
    int numberOfPoints = myPoints.GetNumberOfPoints();
    Vector<Vector<Integer>> tetrahedraConnectedToPointId = new Vector<Vector<Integer>>();
    tetrahedraConnectedToPointId.setSize(numberOfPoints);
    int[][] objectConnectTetrahedra = new int [numberOfCells][4];
    vtkIdList currentElement = new vtkIdList();
    int numberOfCellNodes = 4;
    for (int elementId = 0; elementId < numberOfCells * (numberOfCellNodes + 1); elementId += (numberOfCellNodes + 1)) {
      myArray.GetCell(elementId, currentElement);
      for (int i = 0; i < numberOfCellNodes; i++) {
        int currentNodeId = (int) currentElement.GetId(i);
        objectConnectTetrahedra[(elementId / (numberOfCellNodes + 1))][i] = currentNodeId;
        tetrahedraConnectedToPointId.get(currentNodeId).add((int) elementId / (numberOfCellNodes + 1));
      }
    }

    Vector<Point_3> points = new Vector<Point_3>();
    points.setSize(numberOfPoints);
    pointsReferenceSolutionR.setSize(numberOfPoints);
    pointsReferenceSolutionPhi.setSize(numberOfPoints);

    double[] currentPointDouble = new double[3];
    for (int nodeId = 0; nodeId < numberOfPoints; nodeId++) {
      myPoints.GetPoint(nodeId, currentPointDouble);
      Point_3 currentPoint = new Point_3(currentPointDouble[0], currentPointDouble[1], currentPointDouble[2]);
      points.set(nodeId, currentPoint);
      HashMap<String, Double> rAndPhi = getRAndPhiOfPointDependentOnCutFront(currentPoint, pointsReferenceSolutionR.get(nodeId), pointsReferenceSolutionPhi.get(nodeId));
      pointsReferenceSolutionR.set(nodeId, rAndPhi.get("r"));
      pointsReferenceSolutionPhi.set(nodeId, rAndPhi.get("phi"));
    }


    pointsAbove2(points, pointsReferenceSolutionAbove);

    for (int pointId = 0; pointId < numberOfPoints; pointId++) {
      if (pointsReferenceSolutionAbove.get(pointId) < -1 && (points.get(pointId)).x() <= 0.015) {
        for (int i = 0; i < 4; i++) {
          int currentElementId = (tetrahedraConnectedToPointId.get(pointId)).get(0);
          int currentNodeId = objectConnectTetrahedra[currentElementId][i];
          int currentPointOfTetIsAbove = pointsReferenceSolutionAbove.get(currentNodeId);
          if (currentPointOfTetIsAbove > -1) {
            pointsReferenceSolutionAbove.set(pointId, currentPointOfTetIsAbove);
          }
        }
        pointsReferenceSolutionPhi.set(pointId, Math.atan(1.0) * 4 * (pointsReferenceSolutionAbove.get(pointId) * 2 - 1));
      } else if (pointsReferenceSolutionAbove.get(pointId) < -1) {
        int element = 0;
        if (pointsReferenceSolutionPhi.get(pointId) > 0) {
          element = 1;
        }
        pointsReferenceSolutionAbove.set(pointId, element);
      }
    }

    pointsReferenceSolutionInObjectTetrahedronId.setSize(numberOfPoints);
    for (int currentPointId = 0; currentPointId < numberOfPoints; currentPointId++) {
      Point_3 currentPoint = points.get(currentPointId);

      int currentPointIsInObjectTetrahedronId = getTetrahedronThatSurroundsPoint(this.m_objectTriangles, currentPoint);

      if (currentPointIsInObjectTetrahedronId < 0) {
        System.out.println("ERROR in DiscontinuityGeometryHandler3D, the node id " + currentPointId + " can't be related to a tetrahedron in the current object!");
      }
      if (pointsReferenceSolutionAbove.get(currentPointId) < -1) {
        System.out.println("ERROR in DiscontinuityGeometryHandler3D, the node " + currentPointId + " lies ON cut!");
      }
      pointsReferenceSolutionInObjectTetrahedronId.set(currentPointId, currentPointIsInObjectTetrahedronId);
    }
  }

  /**
   * Returns the m_cutBoundary tool for geometric computations of the
   * Surface Discontinuity.
   * @return the m_cutBoundary
   */
  public Vector<Segment_3> getM_cutBoundary() {
    return m_cutBoundary;
  }
  
  /**
   * Set the m_cutBoundary tool for geometric computations of the
   * Surface Discontinuity.
   * @param m_cutBoundary the m_cutBoundary to set
   */
  public void setM_cutBoundary(Vector<Segment_3> m_cutBoundary) {
    this.m_cutBoundary = m_cutBoundary;
  }

  /**
   * Returns the m_cutBoundaryTransformationMatrices tool for geometric computations of the
   * Surface Discontinuity.
   * @return the m_cutBoundaryTransformationMatrices
   */
  public Vector<IMatrix> getM_cutBoundaryTransformationMatrices() {
    return m_cutBoundaryTransformationMatrices;
  }
  
  /**
   * Loads the provided Surface3d from the provided list of Polyhedron_3.
   * @param surface the provided Surface3d to be loaded
   * @param poly the provided Polyhedron_3
   */
  public void loadSurface3dFromPolyhedronList(Surface3d surface, List<Polyhedron_3> polyList) {
    if (!surface.getMyVertices().isEmpty()) {
      surface.clearAll();
    }
    List<Point_3> points3FromPolyList = new ArrayList<Point_3>();
    ListIterator<Polyhedron_3> polyListIterator = polyList.listIterator();
    while (polyListIterator.hasNext()) {
      Polyhedron_3 poly = polyListIterator.next();
      Iterator<Polyhedron_3_Vertex_handle> itVtx = poly.vertices().iterator();
      while (itVtx.hasNext()) {
        Polyhedron_3_Vertex_handle vtx = itVtx.next();
        points3FromPolyList.add(vtx.point());
      }
    }

    double tolerance = 1.0e-12;
    this.removingDuplicatedPoints(points3FromPolyList, tolerance);
    
    HashMap<String, Integer> vIndex = new HashMap<String, Integer>();
    ListIterator<Point_3> points3ListIterator = points3FromPolyList.listIterator();
    Integer j = Integer.valueOf(0);
    while (points3ListIterator.hasNext()) {
      Point_3 point = points3ListIterator.next();
      double x = point.x();
      double y = point.y();
      double z = point.z();
      Vertex vertex = new Vertex();
      vertex.setLabel(j);
      vertex.setCoords(new IPoint3d(x, y, z));
      surface.addVertex(vertex);
      vIndex.put(point.toString(), j);
      j++;
    }
     
    polyListIterator = polyList.listIterator();
    while (polyListIterator.hasNext()) {
      Polyhedron_3 poly = polyListIterator.next();
      Iterator<Polyhedron_3_Facet_handle> itFacets = poly.facets().iterator();
      int i = 0;
      while (itFacets.hasNext()) {
        Polyhedron_3_Facet_handle facetP = itFacets.next();
        if (facetP.is_triangle()) {
          Polyhedron_3_Halfedge_around_facet_circulator halfEdges = facetP.facet_begin();
          Point_3 vtx0 = halfEdges.next().vertex().point();
          String vtx0Coords = vtx0.toString();
          int vtx0Number = vIndex.get(vtx0Coords);
          Point_3 vtx1 = halfEdges.next().vertex().point();
          String vtx1Coords = vtx1.toString();
          int vtx1Number = vIndex.get(vtx1Coords);
          Point_3 vtx2 = halfEdges.next().vertex().point();
          String vtx2Coords = vtx2.toString();
          int vtx2Number = vIndex.get(vtx2Coords);
          
          Facet facet = new Facet();
          facet.setLabel(i);
          facet.setMySurface3d(surface);
          Vertex a = surface.getMyVertices().get(vtx0Number);
          Vertex b = surface.getMyVertices().get(vtx1Number);
          Vertex c = surface.getMyVertices().get(vtx2Number);
          facet.addVertex(a);
          facet.addVertex(b);
          facet.addVertex(c);
          FacetEdge edgeAb = new FacetEdge();
          edgeAb.addVertex(a);
          edgeAb.addVertex(b);
          FacetEdge edgeBc = new FacetEdge();
          edgeBc.addVertex(b);
          edgeBc.addVertex(c);
          FacetEdge edgeCa = new FacetEdge();
          edgeCa.addVertex(c);
          edgeCa.addVertex(a);
          facet.addEdge(edgeAb);
          facet.addEdge(edgeBc);
          facet.addEdge(edgeCa);
          facet.computeNormalVector();
          surface.addFacet(facet); 
          if (!a.getFacetsIbelongTo().contains(facet)) {
            a.addFacetIbelongTo(facet); 
          }
          if (!b.getFacetsIbelongTo().contains(facet)) {
            b.addFacetIbelongTo(facet); 
          }
          if (!c.getFacetsIbelongTo().contains(facet)) {
            c.addFacetIbelongTo(facet); 
          }
          i++;
        } else {
          System.out.println("Not triangle");
        }
      }
    }  
    
  }
  
  /**
   * Loads the provided Surface3d from the provided Polyhedron_3.
   * @param surface the provided Surface3d to be loaded
   * @param poly the provided Polyhedron_3
   */
  public void loadSurface3dFromPolyhedron(Surface3d surface, Polyhedron_3 poly) {
    if (!surface.getMyVertices().isEmpty()) {
      surface.clearAll();
    }
    
    HashMap<String, Integer> vIndex = new HashMap<String, Integer>();
    Iterator<Polyhedron_3_Vertex_handle> itVtx = poly.vertices().iterator();
    Integer j = Integer.valueOf(0);
    while (itVtx.hasNext()) {
      Polyhedron_3_Vertex_handle vtx = itVtx.next();
      double x = vtx.point().x();
      double y = vtx.point().y();
      double z = vtx.point().z();
      Vertex vertex = new Vertex();
      vertex.setLabel(j);
      vertex.setCoords(new IPoint3d(x, y, z));
      surface.addVertex(vertex);
      vIndex.put(vtx.point().toString(), j);
      j++;
    }
    
    Iterator<Polyhedron_3_Facet_handle> itFacets = poly.facets().iterator();
    int i = 0;
    while (itFacets.hasNext()) {
      Polyhedron_3_Facet_handle facetP = itFacets.next();
      if (facetP.is_triangle()) {
        Polyhedron_3_Halfedge_around_facet_circulator halfEdges = facetP.facet_begin();
        Point_3 vtx0 = halfEdges.next().vertex().point();
        String vtx0Coords = vtx0.toString();
        int vtx0Number = vIndex.get(vtx0Coords);
        Point_3 vtx1 = halfEdges.next().vertex().point();
        String vtx1Coords = vtx1.toString();
        int vtx1Number = vIndex.get(vtx1Coords);
        Point_3 vtx2 = halfEdges.next().vertex().point();
        String vtx2Coords = vtx2.toString();
        int vtx2Number = vIndex.get(vtx2Coords);
        
        Facet facet = new Facet();
        facet.setLabel(i);
        facet.setMySurface3d(surface);
        Vertex a = surface.getMyVertices().get(vtx0Number);
        Vertex b = surface.getMyVertices().get(vtx1Number);
        Vertex c = surface.getMyVertices().get(vtx2Number);
        facet.addVertex(a);
        facet.addVertex(b);
        facet.addVertex(c);
        FacetEdge edgeAb = new FacetEdge();
        edgeAb.addVertex(a);
        edgeAb.addVertex(b);
        FacetEdge edgeBc = new FacetEdge();
        edgeBc.addVertex(b);
        edgeBc.addVertex(c);
        FacetEdge edgeCa = new FacetEdge();
        edgeCa.addVertex(c);
        edgeCa.addVertex(a);
        facet.addEdge(edgeAb);
        facet.addEdge(edgeBc);
        facet.addEdge(edgeCa);
        facet.computeNormalVector();
        surface.addFacet(facet); 
        if (!a.getFacetsIbelongTo().contains(facet)) {
          a.addFacetIbelongTo(facet); 
        }
        if (!b.getFacetsIbelongTo().contains(facet)) {
          b.addFacetIbelongTo(facet); 
        }
        if (!c.getFacetsIbelongTo().contains(facet)) {
          c.addFacetIbelongTo(facet); 
        }
        i++;
      } else {
        System.out.println("Not triangle");
      }
    }
  }
  
  /**
   * Loads the provided Surface3d from the provided Polyhedron_3.
   * @param surface the provided Surface3d to be loaded
   * @param poly the provided Polyhedron_3
   * @param crackTipVertices the provided crack tip vertices
   */
  public void loadSurface3dFromPolyhedron(Surface3d surface, Polyhedron_3 poly, List<Vertex> crackTipVertices) {
    if (!surface.getMyVertices().isEmpty()) {
      surface.clearAll();
    }
    
    HashMap<String, Integer> vIndex = new HashMap<String, Integer>();
    Iterator<Polyhedron_3_Vertex_handle> itVtx = poly.vertices().iterator();
    Integer j = Integer.valueOf(0);
    while (itVtx.hasNext()) {
      Polyhedron_3_Vertex_handle vtx = itVtx.next();
      double x = vtx.point().x();
      double y = vtx.point().y();
      double z = vtx.point().z();
      Vertex vertex = new Vertex();
      vertex.setLabel(j);
      vertex.setCoords(new IPoint3d(x, y, z));
      surface.addVertex(vertex);
      vIndex.put(vtx.point().toString(), j);
      j++;
    }
    
    Iterator<Polyhedron_3_Facet_handle> itFacets = poly.facets().iterator();
    int i = 0;
    while (itFacets.hasNext()) {
      Polyhedron_3_Facet_handle facetP = itFacets.next();
      if (facetP.is_triangle()) {
        Polyhedron_3_Halfedge_around_facet_circulator halfEdges = facetP.facet_begin();
        Point_3 vtx0 = halfEdges.next().vertex().point();
        String vtx0Coords = vtx0.toString();
        int vtx0Number = vIndex.get(vtx0Coords);
        Point_3 vtx1 = halfEdges.next().vertex().point();
        String vtx1Coords = vtx1.toString();
        int vtx1Number = vIndex.get(vtx1Coords);
        Point_3 vtx2 = halfEdges.next().vertex().point();
        String vtx2Coords = vtx2.toString();
        int vtx2Number = vIndex.get(vtx2Coords);
        
        Facet facet = new Facet();
        facet.setLabel(i);
        facet.setMySurface3d(surface);
        Vertex a = surface.getMyVertices().get(vtx0Number);
        Vertex b = surface.getMyVertices().get(vtx1Number);
        Vertex c = surface.getMyVertices().get(vtx2Number);
        facet.addVertex(a);
        facet.addVertex(b);
        facet.addVertex(c);
        FacetEdge edgeAb = new FacetEdge();
        edgeAb.addVertex(a);
        edgeAb.addVertex(b);
        FacetEdge edgeBc = new FacetEdge();
        edgeBc.addVertex(b);
        edgeBc.addVertex(c);
        FacetEdge edgeCa = new FacetEdge();
        edgeCa.addVertex(c);
        edgeCa.addVertex(a);
        facet.addEdge(edgeAb);
        facet.addEdge(edgeBc);
        facet.addEdge(edgeCa);
        facet.computeNormalVector();
        surface.addFacet(facet); 
        if (!a.getFacetsIbelongTo().contains(facet)) {
          a.addFacetIbelongTo(facet); 
        }
        if (!b.getFacetsIbelongTo().contains(facet)) {
          b.addFacetIbelongTo(facet); 
        }
        if (!c.getFacetsIbelongTo().contains(facet)) {
          c.addFacetIbelongTo(facet); 
        }
        i++;
      } else {
        System.out.println("Not triangle");
      }
    }
    
    // computes normal vector at vertices belonging to the surface tip
    surface.computeOffsetQuadricNormalVectors(surface.getMyVertices()); 
    // computes tangent vector at vertices belonging to the surface tip
    surface.computeTangentVectors(surface.getMyVertices());
    // computes conormal vector at vertices belonging to the surface tip
    surface.computeConormalVectors(surface.getMyVertices());
    
    ListIterator<Vertex> surfaceVertices = surface.getMyVertices().listIterator();
    while (surfaceVertices.hasNext()) {
      Vertex surfaceVertex = surfaceVertices.next();
      ListIterator<Vertex> providedTipVertices = crackTipVertices.listIterator();
      boolean tipVertexWasFound = false;
      while (providedTipVertices.hasNext() && !tipVertexWasFound) {
        Vertex providedTipVertex = providedTipVertices.next();
        if (surfaceVertex.hasSameCoordinates(providedTipVertex) && !providedTipVertex.isOnBoundary() && !providedTipVertex.isOutsideBoundaries()) {
          surfaceVertex.setTipVertex(true);
          tipVertexWasFound = true;
        }
      }
    }
    
  }
  
  /**
   * Removes the imperfect triangles from the provided Surface3d.
   * @param surface the provided Surface3d
   * @param shapeQualityReference the shape quality reference used for the triangles
   * @param maxAngle the maximum angle allowed between normal Triangles vectors'
   * @param facetRef the triangular facet used as reference
   */
  public void purgeFaultyTrianglesFromSurface3d(Surface3d surface, double shapeQualityReference, double maxAngle, Facet facetRef) {
    IVector normalRef = new IVector(3);
    normalRef.zero();
    if (facetRef == null) {
      // try to find out the proper normal vector as initial reference
      facetRef = surface.getMyFacets().get(0);
      List<Facet> facets = new ArrayList<Facet>();
      facets.add(facetRef);
      facets.addAll(facetRef.getMyNeighbors());
      boolean find = false;
      ListIterator<Facet> facetsIt = facets.listIterator();
      while (facetsIt.hasNext() && !find) {
        Facet facet = facetsIt.next();
        if (!facet.isBoundaryFacet() && facet.getMyMeshShapeQualityParameter() >= 0.5) {
          normalRef = facet.getNormalVector();
          find = true;
        }
      }
    }
    ListIterator<Vertex> vertices = surface.getMyVertices().listIterator();
    while (vertices.hasNext()) {
      Vertex vertex = vertices.next();
      ListIterator<Facet> facets = vertex.getFacetsIbelongTo().listIterator();
      while (facets.hasNext()) {
        Facet facet = facets.next();
        boolean excludeFacet = false;
        // computes facet normal vector
        IVector normal = facet.getNormalVector();
        // computes facet shape quality
        double shapeQuality = facet.getMyMeshShapeQualityParameter();
        // computes angle between current facet normal vector and the reference normal vector
        double angle = 0;
        if (!normalRef.isZero(0.0001)) {
          double a = normalRef.norm();
          double b = normal.norm();
          if (a * b > 0) {
            double cosAngle = (normalRef.dot(normal)) / (a * b);
            double cosAngleRounded = round(cosAngle, 1);
            angle = Math.acos(cosAngleRounded);
            if (-0.00001 <= angle && angle <= 0.00001) {
              angle = 0;
            }
          }
        }  
        if (angle >= -0.00001 && angle <= maxAngle) {
          if (!facet.isBoundaryFacet() && shapeQuality >= 0.5) {
            normalRef.set(normal);
          }
        } else {
          excludeFacet = true;
        }
        if (shapeQuality < shapeQualityReference) {
          excludeFacet = true;
        }
        if (excludeFacet) {
          surface.removeFacet(facet);
        }
      }
    }
  }

  /**
   * Returns the 3D surface geometry.
   * @return the surface3d
   */
  public Surface3d getSurface3d() {
    return surface3d;
  }
  
  /**
   * Sets the 3D surface geometry.
   * @param surface The vtk file containing the surface geometry
   */
  public void setSurface3d(String surface) {
    // define the reader, the grid, the points and the array, to receive information read from the vtk file
    vtkUnstructuredGridReader reader2 = new vtkUnstructuredGridReader();
    reader2.SetFileName(surface);
    reader2.Update();
    vtkUnstructuredGrid myGrid = reader2.GetOutput();
    vtkPoints myPoints = myGrid.GetPoints();
    vtkCellArray myArray = myGrid.GetCells();

    // get the connect of the cut in triangles
    int numberOfNodesTriangle = 3;
    int numberOfCells = myGrid.GetNumberOfCells();
    int[][] cutConnectTriangle = new int[numberOfCells][3];
    int ncutPoints = 0;
    int numberOfCutPoints = getTriangleConnectFromVtkCellArray(myArray, numberOfNodesTriangle, cutConnectTriangle, numberOfCells, ncutPoints);
    int numberOfCutTriangles = numberOfCells;

    // get the points of the cut
    Vector<Point_3> cutPoints = new Vector<Point_3>();
    double[][] cutGridPoints = new double[numberOfCutPoints][3];
    getPointsFromVtkCellArray(numberOfCutPoints, myPoints, 1, cutGridPoints, cutPoints); 

    // clean up
    reader2.Delete();

    // write the triangle connect of the cut as segment connect
    int[][] cutConnectSegment = new int[numberOfCutTriangles * 3][2];
    getConnectSegmentOfConnectTriangle(numberOfCutTriangles, cutConnectTriangle, cutConnectSegment);
    
    // creates a surface3d geometry for computation of crack (cut) tip normal, conormal and tangent vectors at vertices of crack (cut) surface.
    this.surface3d = new Surface3d();
    this.surface3d.setLabel("crack surface");
    for (int i = 0; i < numberOfCutPoints; i++) {
      double x = cutGridPoints[i][0];
      double y = cutGridPoints[i][1];
      double z = cutGridPoints[i][2];
      Vertex vertex = new Vertex();
      vertex.setLabel(i);
      vertex.setCoords(new IPoint3d(x, y, z));
      this.surface3d.addVertex(vertex); 
    }
    
    for (int i = 0; i < numberOfCutTriangles; i++) {
      Facet facet = new Facet();
      facet.setLabel(i);
      facet.setMySurface3d(this.surface3d);
      Vertex a = this.surface3d.getMyVertices().get(cutConnectTriangle[i][0]);
      Vertex b = this.surface3d.getMyVertices().get(cutConnectTriangle[i][1]);
      Vertex c = this.surface3d.getMyVertices().get(cutConnectTriangle[i][2]);
      facet.addVertex(a);
      facet.addVertex(b);
      facet.addVertex(c);
      FacetEdge edgeAb = new FacetEdge();
      edgeAb.addVertex(a);
      edgeAb.addVertex(b);
      FacetEdge edgeBc = new FacetEdge();
      edgeBc.addVertex(b);
      edgeBc.addVertex(c);
      FacetEdge edgeCa = new FacetEdge();
      edgeCa.addVertex(c);
      edgeCa.addVertex(a);
      facet.addEdge(edgeAb);
      facet.addEdge(edgeBc);
      facet.addEdge(edgeCa);
      facet.computeNormalVector();
      this.surface3d.addFacet(facet); 
      if (!a.getFacetsIbelongTo().contains(facet)) {
        a.addFacetIbelongTo(facet); 
      }
      if (!b.getFacetsIbelongTo().contains(facet)) {
        b.addFacetIbelongTo(facet); 
      }
      if (!c.getFacetsIbelongTo().contains(facet)) {
        c.addFacetIbelongTo(facet); 
      }
    }
  }

  /**
   * Returns the m_objectTriangles tool for geometric computations of the
   * Surface Discontinuity.
   * @return the m_objectTriangles
   */
  public Vector<Triangle_3> getM_objectTriangles() {
    return m_objectTriangles;
  }

  /**
   * Returns the parameter 1 used for assess the quality of the geometric interaction between the cut and the solid.
   * Returns false if the computational geometry computations between the cut and the solid are fine and true if it isn't.
   * @return false if the computational geometry computations between the cut and the solid are fine and true if it isn't
   */
  public boolean treatGeometry1() {
    return treatGeometry1;
  }

  /**
   * Sets the parameter 1 used for assess the quality of the geometric interaction between the cut and the solid.
   * It is set to false if the computational geometry computations between the cut and the solid are fine and true if it isn't.
   * @param treatGeometry1 the treatGeometry1 to set
   */
  public void setTreatGeometry1(boolean treatGeometry1) {
    this.treatGeometry1 = treatGeometry1;
  }
  
  /**
   * Returns the parameter 2 used for assess the quality of the geometric interaction between the cut and the solid.
   * Returns false if the computational geometry computations between the cut and the solid are fine and true if it isn't.
   * @return false if the computational geometry computations between the cut and the solid are fine and true if it isn't
   */
  public boolean treatGeometry2() {
    return treatGeometry2;
  }

  /**
   * Sets the parameter 2 used for assess the quality of the geometric interaction between the cut and the solid.
   * It is set to false if the computational geometry computations between the cut and the solid are fine and true if it isn't.
   * @param treatGeometry2 the treatGeometry2 to set
   */
  public void setTreatGeometry2(boolean treatGeometry2) {
    this.treatGeometry2 = treatGeometry2;
  }
  
  /**
   * Returns the normal of a plane defined for the three provided points.
   * @param vtx0 the first provided point that defines a plane
   * @param vtx1 the second provided point that defines a plane
   * @param vtx2 the third provided point that defines a plane
   * @return the normal of a plane defined for the three provided points
   */
  public IVector triangleUnitNormal(Point_3 vtx0,  Point_3 vtx1, Point_3 vtx2) {
    double x1 = vtx1.x() - vtx0.x();
    double y1 = vtx1.y() - vtx0.y();
    double z1 = vtx1.z() - vtx0.z();
    IVector firstVector = new IVector(3);
    firstVector.setElement(0, x1);
    firstVector.setElement(1, y1);
    firstVector.setElement(2, z1);
    
    double x2 = vtx2.x() - vtx1.x();
    double y2 = vtx2.y() - vtx1.y();
    double z2 = vtx2.z() - vtx1.z();
    IVector secondVector = new IVector(3);
    secondVector.setElement(0, x2);
    secondVector.setElement(1, y2);
    secondVector.setElement(2, z2);
    
    IVector u1 = firstVector;
    IVector v1 = secondVector;
    IVector crossProduct1 = u1.cross(v1);
    double norm = crossProduct1.norm();
    IVector result = crossProduct1.scaleVector(1.0 / norm);
    return result;
  }
  
  private static double round(double value, int places) {
    if (places < 0) {
      throw new IllegalArgumentException();
    }

    BigDecimal bd = new BigDecimal(Double.toString(value));
    bd = bd.setScale(places, RoundingMode.HALF_UP);
    return bd.doubleValue();
  }
  
  /**
   * Generates a surface polyhedron 3D from a provided list of points.
   * @param points the provided list of points
   * @return a surface polyhedron 3D
   */
  public Polyhedron_3 advancingFrontSurfaceReconstruction(List<Point_3> points) {
    Polyhedron_3 poly = new Polyhedron_3();
    Iterator<Point_3> it = points.iterator();
    //CGAL_Advancing_front_surface_reconstruction.advancing_front_surface_reconstruction(it, poly, 5.0, 0.52);
    CGAL_Advancing_front_surface_reconstruction.advancing_front_surface_reconstruction(it, poly);
    return poly;
  }
  
  /**
   * Generates a surface polyhedron 3D from a provided list of vertices.
   * @param vertices the provided list of vertices
   * @return a surface polyhedron 3D
   */
  public Polyhedron_3 advancingFrontSurfaceReconstruction2(List<Vertex> vertices) {
    List<Point_3> points = new ArrayList<Point_3>();
    ListIterator<Vertex> verticesIt = vertices.listIterator();
    while(verticesIt.hasNext()) {
      Vertex vtx = verticesIt.next();
      Point_3 point = new Point_3(vtx.getCoords().getX(), vtx.getCoords().getY(), vtx.getCoords().getZ());
      points.add(point);
    }
    Polyhedron_3 poly = new Polyhedron_3();
    Iterator<Point_3> it = points.iterator();
    //CGAL_Advancing_front_surface_reconstruction.advancing_front_surface_reconstruction(it, poly, 5.0, 0.52);
    CGAL_Advancing_front_surface_reconstruction.advancing_front_surface_reconstruction(it, poly);
    return poly;
  }
  
  /**
   * Returns true if the provided point is inside the provided points defining a polygon and false if it isn't.
   * @param points the provided points defining a polygon
   * @param point the provided point to be tested if it lies inside of polygon
   * @return true if the provided point is inside the provided points defining a polygon and false if it isn't
   */
  public boolean pointIsInsidePolygon(List<Point_3> points, Point_3 point) {
    Polyhedron_3 polyhedron = advancingFrontSurfaceReconstruction(points);
    Side_of_triangle_mesh insideTester = new Side_of_triangle_mesh(polyhedron);
    Bounded_side bs = insideTester.bounded_side(point);
    boolean result = false;
    if (bs == Bounded_side.ON_BOUNDED_SIDE || bs == Bounded_side.ON_BOUNDARY) {
      result = true;
    }
    return result;
  }
  
  /**
   * Returns true if the provided point is inside the provided tetrahedron and false if it isn't.
   * @param tetrahedron the provided tetrahedron
   * @param point the provided point to be tested if it lies inside of polygon
   * @return true if the provided point is inside the provided tetrahedron and false if it isn't
   */
  public boolean pointIsInsideTetrahedron(Polyhedron_3 tetrahedron, Point_3 point) {
    Side_of_triangle_mesh insideTester = new Side_of_triangle_mesh(tetrahedron);
    Bounded_side bs = insideTester.bounded_side(point);
    boolean result = false;
    if (bs == Bounded_side.ON_BOUNDED_SIDE || bs == Bounded_side.ON_BOUNDARY) {
      result = true;
    }
    return result;
  }
  
  /**
   * Returns the centroid computed from the provided list of points.
   * @param listOfpoints the provided list of points
   * @return the centroid computed from the provided list of points
   */
  public Point_3 getCentroidOfPoints(List<Point_3> listOfpoints) {
    double x = 0;
    double y = 0;
    double z = 0;
    ListIterator<Point_3> points = listOfpoints.listIterator();
    while (points.hasNext()) {
      Point_3 point = points.next();
      x = x + point.x();
      y = y + point.y();
      z = z + point.z();
    }
    double xm = x / ((double) listOfpoints.size());
    double ym = y / ((double) listOfpoints.size());
    double zm = z / ((double) listOfpoints.size());
    double[] centroid = new double[3];
    centroid[0] = xm;
    centroid[1] = ym;
    centroid[2] = zm;
    return new Point_3(xm, ym, zm);
  }
  
  /**
   * Returns the facet of the provided surface 3D that is nearest to the provided point.
   * @param surface the provided surface 3D
   * @param point the provided point
   * @return the facet that is nearest to the provided point
   */
  public Facet getFacetNearestPoint(Surface3d surface, double[] point) {
    Facet result = null;
    double minorDist = Double.POSITIVE_INFINITY;
    ListIterator<Facet> facets = surface.getMyFacets().listIterator();
    while (facets.hasNext()) {
      Facet facet = facets.next();
      if (facet.distanceFromMe(point) < minorDist) {
        minorDist = facet.distanceFromMe(point);
        result = facet;
      }
    }
    return result;
  }
  
  /**
   * Returns a list of points composed by the intersection points between the provided tetrahedral element and the provided crack tip.
   * @param elm the provided tetrahedral element
   * @param surfaceTip the provided crack tip
   * @return a list of points composed by the intersection points between the provided tetrahedral element and the provided crack tip
   */
  public List<Point_3> getCrackTipPointsInsideElement(Element elm, List<FacetEdge> surfaceTip) {
    List<Point_3> resultList = new ArrayList<Point_3>();
    if (elm.getIncidence().size() == 4) {
      Point_3 p = new Point_3(elm.getIncidence().get(0).getX(), elm.getIncidence().get(0).getY(), elm.getIncidence().get(0).getZ());
      Point_3 q = new Point_3(elm.getIncidence().get(1).getX(), elm.getIncidence().get(1).getY(), elm.getIncidence().get(1).getZ());
      Point_3 r = new Point_3(elm.getIncidence().get(2).getX(), elm.getIncidence().get(2).getY(), elm.getIncidence().get(2).getZ());
      Point_3 s = new Point_3(elm.getIncidence().get(3).getX(), elm.getIncidence().get(3).getY(), elm.getIncidence().get(3).getZ());
      
      Polyhedron_3 tetrahedron = new Polyhedron_3() ;
      tetrahedron.make_tetrahedron(p, q, r, s);
      
      List<Point_3> elementAndSegmentTipIntersectionPoints = new ArrayList<Point_3>();
      List<Point_3> pointsFromSegmentTipInsideOfElement = new ArrayList<Point_3>();
      
      ListIterator<FacetEdge> edges = surfaceTip.listIterator();
      while(edges.hasNext()) {
        FacetEdge edge = edges.next();
        IPoint3d point1 = edge.getMyVertices().get(0).getCoords();
        Point_3 p1 = new Point_3(point1.getX(), point1.getY(), point1.getZ());
        IPoint3d point2 = edge.getMyVertices().get(1).getCoords();
        Point_3 p2 = new Point_3(point2.getX(), point2.getY(), point2.getZ());
        Segment_3 tipSegment = new Segment_3(p1, p2);
        if (this.pointIsInsideTetrahedron(tetrahedron, p1)) {
          pointsFromSegmentTipInsideOfElement.add(p1);
        }
        if (this.pointIsInsideTetrahedron(tetrahedron, p2)) {
          pointsFromSegmentTipInsideOfElement.add(p2);
        }
        // constructs AABB tree
        Iterator<Polyhedron_3_Facet_handle> tetrahedronFacetsIt = tetrahedron.facets();
        CGAL.AABB_tree.AABB_tree_Polyhedron_3_Facet_handle tree = new AABB_tree_Polyhedron_3_Facet_handle(tetrahedronFacetsIt);
        // Finds intersection points between the tetrahedron facets and the crack tip segment 
        if (tree.do_intersect(tipSegment)) {
          List<Object_and_Polyhedron_3_Facet_handle> intersectionsList = new ArrayList<Object_and_Polyhedron_3_Facet_handle>();
          tree.all_intersections(tipSegment, intersectionsList);
          ListIterator<Object_and_Polyhedron_3_Facet_handle> intersectionPoints = intersectionsList.listIterator();
          while (intersectionPoints.hasNext()) {
            Object_and_Polyhedron_3_Facet_handle intersectionPoint = intersectionPoints.next();
            if (intersectionPoint.getFirst().is_Point_3()) {
              Point_3 intPoint1 = intersectionPoint.getFirst().get_Point_3();
              elementAndSegmentTipIntersectionPoints.add(intPoint1);
            }
          }
        } 
      }
      //removingDuplicatedPoints(elementAndSegmentTipIntersectionPoints, 1.0e-6);
      //removingDuplicatedPoints(pointsFromSegmentTipInsideOfElement, 1.0e-6);
      /*if (elementAndSegmentTipIntersectionPoints.size() >= 2) {
        if (pointsFromSegmentTipInsideOfElement.size() == 0) {
          double x = (elementAndSegmentTipIntersectionPoints.get(0).x() + elementAndSegmentTipIntersectionPoints.get(1).x()) / 2;
          double y = (elementAndSegmentTipIntersectionPoints.get(0).y() + elementAndSegmentTipIntersectionPoints.get(1).y()) / 2;
          double z = (elementAndSegmentTipIntersectionPoints.get(0).z() + elementAndSegmentTipIntersectionPoints.get(1).z()) / 2;
          Point_3 midPoint = new Point_3(x, y, z);
          resultList.add(midPoint);
        } else {
          resultList.addAll(pointsFromSegmentTipInsideOfElement);
        }
      }*/
      resultList.addAll(elementAndSegmentTipIntersectionPoints);
      resultList.addAll(pointsFromSegmentTipInsideOfElement);
    }
    return resultList;
  }
  
  /**
   * Verifies if the provided point is inside the provided tetrahedral element. 
   * @param point The provided point
   * @param elm The provided element
   * @return true if the provided point is inside the provided tetrahedral element and false if it isn't.
   */
  public boolean pointsInsideElement(Point_3 point, Element elm) {
    boolean result = false;
    if (elm.getIncidence().size() == 4) {
      Point_3 p = new Point_3(elm.getIncidence().get(0).getX(), elm.getIncidence().get(0).getY(), elm.getIncidence().get(0).getZ());
      Point_3 q = new Point_3(elm.getIncidence().get(1).getX(), elm.getIncidence().get(1).getY(), elm.getIncidence().get(1).getZ());
      Point_3 r = new Point_3(elm.getIncidence().get(2).getX(), elm.getIncidence().get(2).getY(), elm.getIncidence().get(2).getZ());
      Point_3 s = new Point_3(elm.getIncidence().get(3).getX(), elm.getIncidence().get(3).getY(), elm.getIncidence().get(3).getZ());
      Polyhedron_3 tetrahedron = new Polyhedron_3() ;
      tetrahedron.make_tetrahedron(p, q, r, s);
      if (this.pointIsInsideTetrahedron(tetrahedron, point)) {
        result = true;
      } 
    }
    return result;
  }
  
  /**
   * Returns a list of points composed by the intersection points between the provided tetrahedral element and the provided mesh surface.
   * @param elm the provided tetrahedral element
   * @param meshSurface the provided mesh surface
   * @return a list of points composed by the intersection points between the provided tetrahedral element and the provided mesh surface
   */
  public List<Point_3> getSurfacePointsInsideElement(Element elm, Polyhedron_3 meshSurface) {
    List<Point_3> resultList = new ArrayList<Point_3>();
    if (elm.getIncidence().size() == 4) {
      Point_3 p = new Point_3(elm.getIncidence().get(0).getX(), elm.getIncidence().get(0).getY(), elm.getIncidence().get(0).getZ());
      Point_3 q = new Point_3(elm.getIncidence().get(1).getX(), elm.getIncidence().get(1).getY(), elm.getIncidence().get(1).getZ());
      Point_3 r = new Point_3(elm.getIncidence().get(2).getX(), elm.getIncidence().get(2).getY(), elm.getIncidence().get(2).getZ());
      Point_3 s = new Point_3(elm.getIncidence().get(3).getX(), elm.getIncidence().get(3).getY(), elm.getIncidence().get(3).getZ());
      
      Polyhedron_3 tetrahedron = new Polyhedron_3() ;
      tetrahedron.make_tetrahedron(p, q, r, s);
      
      List<Point_3> elementAndSurfaceIntersectionPoints = new ArrayList<Point_3>();
      List<Point_3> pointsFromSurfaceInsideOfElement = new ArrayList<Point_3>();
      
      // constructs AABB tree 1
      Iterator<Polyhedron_3_Facet_handle> meshSurfaceFacetsIt = meshSurface.facets();
      CGAL.AABB_tree.AABB_tree_Polyhedron_3_Facet_handle tree1 = new AABB_tree_Polyhedron_3_Facet_handle(meshSurfaceFacetsIt);
      // Finds intersection points between the crack surface facets and the tetrahedron segments
      Polyhedron_3_Facet_iterator tetrahedronFacets = tetrahedron.facets();
      while (tetrahedronFacets.hasNext()) {
        Polyhedron_3_Facet_handle facet = tetrahedronFacets.next();
        if (facet.is_triangle()) {
          Vector<Point_3> facetPoints = new Vector<Point_3>(3);
          Polyhedron_3_Halfedge_handle h = facet.halfedge();
          do {
            Point_3 facetPoint = h.vertex().point();
            facetPoints.add(facetPoint);
            h = h.next();
          } while (h.not_equals(facet.halfedge()));
          Segment_3 facetEdge1 = new Segment_3(facetPoints.get(0), facetPoints.get(1));
          Segment_3 facetEdge2 = new Segment_3(facetPoints.get(1), facetPoints.get(2));
          Segment_3 facetEdge3 = new Segment_3(facetPoints.get(2), facetPoints.get(0));
          Vector<Segment_3> facetEdges = new Vector<Segment_3>(3);
          facetEdges.add(facetEdge1);
          facetEdges.add(facetEdge2);
          facetEdges.add(facetEdge3);
          for (Segment_3 facetEdge:facetEdges) {
            if (tree1.do_intersect(facetEdge)) {
              List<Object_and_Polyhedron_3_Facet_handle> intersectionsList = new ArrayList<Object_and_Polyhedron_3_Facet_handle>();
              tree1.all_intersections(facetEdge, intersectionsList);
              ListIterator<Object_and_Polyhedron_3_Facet_handle> intersectionPoints = intersectionsList.listIterator();
              while (intersectionPoints.hasNext()) {
                Object_and_Polyhedron_3_Facet_handle intersectionPoint = intersectionPoints.next();
                if (intersectionPoint.getFirst().is_Point_3()) {
                  Point_3 point = intersectionPoint.getFirst().get_Point_3();
                  elementAndSurfaceIntersectionPoints.add(point);
                }
              }
            }
          }
        } else {
          System.out.println("The facet from tetrahedron " + elm.getLabel() + " is quad ? " + facet.is_quad());
        }
      }
      
      // constructs AABB tree 2
      Iterator<Polyhedron_3_Facet_handle> tetrahedronFacetsIt = tetrahedron.facets();
      CGAL.AABB_tree.AABB_tree_Polyhedron_3_Facet_handle tree2 = new AABB_tree_Polyhedron_3_Facet_handle(tetrahedronFacetsIt);
      // Finds intersection points between the tetrahedron facets and the crack surface segments
      Polyhedron_3_Facet_iterator surfaceFacets = meshSurface.facets();
      while (surfaceFacets.hasNext()) {
        Polyhedron_3_Facet_handle facet = surfaceFacets.next();
        if (facet.is_triangle()) {
          Vector<Point_3> facetPoints = new Vector<Point_3>(3);
          Polyhedron_3_Halfedge_handle h = facet.halfedge();
          do {
            Point_3 facetPoint = h.vertex().point();
            facetPoints.add(facetPoint);
            h = h.next();
          } while (h.not_equals(facet.halfedge()));
          Segment_3 facetEdge1 = new Segment_3(facetPoints.get(0), facetPoints.get(1));
          Segment_3 facetEdge2 = new Segment_3(facetPoints.get(1), facetPoints.get(2));
          Segment_3 facetEdge3 = new Segment_3(facetPoints.get(2), facetPoints.get(0));
          Vector<Segment_3> facetEdges = new Vector<Segment_3>(3);
          facetEdges.add(facetEdge1);
          facetEdges.add(facetEdge2);
          facetEdges.add(facetEdge3);
          for (Segment_3 facetEdge:facetEdges) {
            if (tree2.do_intersect(facetEdge)) {
              List<Object_and_Polyhedron_3_Facet_handle> intersectionsList = new ArrayList<Object_and_Polyhedron_3_Facet_handle>();
              tree2.all_intersections(facetEdge, intersectionsList);
              ListIterator<Object_and_Polyhedron_3_Facet_handle> intersectionPoints = intersectionsList.listIterator();
              while (intersectionPoints.hasNext()) {
                Object_and_Polyhedron_3_Facet_handle intersectionPoint = intersectionPoints.next();
                if (intersectionPoint.getFirst().is_Point_3()) {
                  Point_3 point = intersectionPoint.getFirst().get_Point_3();
                  elementAndSurfaceIntersectionPoints.add(point);
                }
              }
            }
          }
        } else {
          System.out.println("The surface facet inside element " + elm.getLabel() + " is quad ? " + facet.is_quad());
        }
      }
      Polyhedron_3_Point_iterator points = meshSurface.points();
      while (points.hasNext()) {
        Point_3 point = points.next();
        if (this.pointIsInsideTetrahedron(tetrahedron, point)) {
          pointsFromSurfaceInsideOfElement.add(point.clone());
        }
      }
      resultList.addAll(elementAndSurfaceIntersectionPoints);
      resultList.addAll(pointsFromSurfaceInsideOfElement);
      removingDuplicatedPoints(resultList, 1.0e-8);
    }
    return resultList;
  }
  
  /**
   * Removes the duplicated points from the provided list of points.
   * @param list the provided list of points
   * @param tolerance the provided tolerance 
   */
  public void removingDuplicatedPoints(List<Point_3> list, double tolerance) {
    List<Point_3> listRef = new ArrayList<Point_3>();
    listRef.addAll(list);
    ListIterator<Point_3> it = list.listIterator(); 
    List<Point_3> listFinal = new ArrayList<Point_3>();
    listFinal.addAll(list);
    List<Point_3> surfacePointsToBeRemoved = new ArrayList<Point_3>();
    while (it.hasNext()) {
      Point_3 p = it.next();
      ListIterator<Point_3> itRef = listRef.listIterator();
      while (itRef.hasNext()) {
        Point_3 pRef = itRef.next();
        if (p.hashCode() != pRef.hashCode() && Math.abs(pRef.x() - p.x()) < tolerance 
            && Math.abs(pRef.y() - p.y()) < tolerance && Math.abs(pRef.z() - p.z()) < tolerance) {
          listFinal.remove(p);
          surfacePointsToBeRemoved.add(p);
        }
      }
      listRef.removeAll(surfacePointsToBeRemoved);
    }
    list.clear();
    list.addAll(listFinal);
  }
  
  public void fillHolesInSurface(Polyhedron_3 meshSurface) {
    // Incrementally fill the holes
    int nbHoles = 0;
    for (Polyhedron_3_Halfedge_handle h : meshSurface.halfedges()) {
      if (h.is_border()) {
        Vector<Polyhedron_3_Facet_handle>  patchFacets = new Vector<Polyhedron_3_Facet_handle>();
        Vector<Polyhedron_3_Vertex_handle> patchVertices = new Vector<Polyhedron_3_Vertex_handle>();
        //CGAL_Polygon_mesh_processing.triangulate_refine_and_fair_hole(crack, h, patchFacets, patchVertices);
        CGAL_Polygon_mesh_processing.triangulate_and_refine_hole(meshSurface, h, patchFacets, patchVertices);

        System.out.println(" Number of facets in constructed patch: " + patchFacets.size());
        System.out.println(" Number of vertices in constructed patch: " + patchVertices.size());
        nbHoles++;
      }
    }
    System.out.println(nbHoles + " holes have been filled");
  }
  
  /**
   * Do the remeshing of the provided mesh.
   * @param mesh the provided mesh
   * @param targetEdgeLength the target edge length used for remeshing
   * @param nbIter the number of iterations
   */
  public void isotropicRemeshing(Polyhedron_3 mesh, double targetEdgeLength, int nbIter) { 
    /*System.out.print("Split border...");
    Vector<CGAL.Polyhedron_3.Polyhedron_3_Halfedge_handle> border = new Vector<CGAL.Polyhedron_3.Polyhedron_3_Halfedge_handle>();
    CGAL.Polygon_mesh_processing.CGAL_Polygon_mesh_processing.border_halfedges(mesh.facets().iterator(), mesh, border);
    System.out.println("Number of constrained border edges : " + border.size());
    CGAL.Polygon_mesh_processing.CGAL_Polygon_mesh_processing.split_long_edges(border.iterator(), targetEdgeLength, mesh);
    System.out.println(" done."); 
    System.out.println("Start remeshing of " + " (" + mesh.size_of_facets() + " faces)..."); 
    CGAL.Polygon_mesh_processing.CGAL_Polygon_mesh_processing.isotropic_remeshing(mesh.facets().iterator(), targetEdgeLength, mesh, nbIter, border.iterator(), true);*/
    CGAL.Polygon_mesh_processing.CGAL_Polygon_mesh_processing.isotropic_remeshing(mesh.facets().iterator(), targetEdgeLength, mesh, nbIter);
    //System.out.println("Remeshing done.");  
  }
  
  /**
   * Returns the point of the provided list of vertices nearest from provided reference point.
   * @param providedPoint the provided point
   * @param listOfPoints the provided list of points
   * @return the point of the provided list of points nearest from provided point
   */
  public Point_3 getPointNearestFromProvidedPoint(Point_3 providedPoint, List<Point_3> listOfPoints) {
    double minDist = Double.MAX_VALUE;
    Point_3 result = null;
    if (listOfPoints.size() >= 1) {
      ListIterator<Point_3> points = listOfPoints.listIterator();
      while (points.hasNext()) {
        Point_3 point = points.next();
        double currentDist = CGAL.Kernel.CGAL_Kernel.squared_distance(providedPoint, point);
        if (currentDist < minDist) {
          result = point;
          minDist = currentDist;
        }
      }
    }
    return result;
  }
  
  public Point_3 getLineAndPlaneIntersectionPoint(Segment_3 segment, Vector<Triangle_3> triangles, Point_3 refPoint) {
    AABB_tree_Triangle_3_soup lineAndPlaneAaBbTree = new AABB_tree_Triangle_3_soup(triangles.iterator());
    Point_3 intersectionPoint = null;
    List<Point_3> intersectionPointList = new ArrayList<Point_3>();
    if (lineAndPlaneAaBbTree.do_intersect(segment)) {
      Vector<Object_and_Integer> intersectionsOfCutCurrentSegmentWithObjectTriangles = new Vector<Object_and_Integer>();
      lineAndPlaneAaBbTree.all_intersections(segment, intersectionsOfCutCurrentSegmentWithObjectTriangles);

      ListIterator<Object_and_Integer> intersectionIterator = intersectionsOfCutCurrentSegmentWithObjectTriangles.listIterator();
      while (intersectionIterator.hasNext()) {
        Object_and_Integer currentIntersectionObjectAndPrimitiveId = intersectionIterator.next();
        Object currentIntersection = currentIntersectionObjectAndPrimitiveId.getFirst();

        if (currentIntersection.is_Point_3()) {
          Point_3 currentIntersectionPoint = currentIntersection.get_Point_3();
          intersectionPointList.add(currentIntersectionPoint);
        }
      }  
    }
    if (intersectionPointList.size() == 1) {
      intersectionPoint = intersectionPointList.get(0);
    } else {
      double tolerance = 1.0e-6;
      this.removingDuplicatedPoints(intersectionPointList, tolerance);
      intersectionPoint = this.getPointNearestFromProvidedPoint(refPoint, intersectionPointList);
    }
    return intersectionPoint;
  }
  
  public List<Point_3> getLineAndPlaneIntersectionPoints(Segment_3 segment, Vector<Triangle_3> triangles) {
    List<Point_3> intersectionPointsList = new ArrayList<Point_3>();
    AABB_tree_Triangle_3_soup lineAndPlaneAaBbTree = new AABB_tree_Triangle_3_soup(triangles.iterator());
    Point_3 intersectionPoint = null;
    if (lineAndPlaneAaBbTree.do_intersect(segment)) {
      Vector<Object_and_Integer> intersectionsOfCutCurrentSegmentWithObjectTriangles = new Vector<Object_and_Integer>();
      lineAndPlaneAaBbTree.all_intersections(segment, intersectionsOfCutCurrentSegmentWithObjectTriangles);

      ListIterator<Object_and_Integer> intersectionIterator = intersectionsOfCutCurrentSegmentWithObjectTriangles.listIterator();
      while (intersectionIterator.hasNext()) {
        Object_and_Integer currentIntersectionObjectAndPrimitiveId = intersectionIterator.next();
        Object currentIntersection = currentIntersectionObjectAndPrimitiveId.getFirst();

        if (currentIntersection.is_Point_3()) {
          intersectionPoint = currentIntersection.get_Point_3();
          intersectionPointsList.add(intersectionPoint);
        }
      }  
    }
    return intersectionPointsList;
  }
  
  public boolean pointIsAbovePlane(double px, double py, double pz, double[] p, double[] m) {
    double planeEq = m[0] * (px - p[0]) + m[1] * (py - p[1]) + m[2] * (pz - p[2]);
    if (planeEq > 0) {
      return true;
    } else {
      return false;
    }
  }
  
  /**
   * Test if a provided point in inside the provided sphere.
   * @param point the provided point
   * @param spherecenter the center of the provided sphere
   * @param sphereRadius the radius of the provided sphere
   * @return true if the provided point is inside the provided sphere and false if it isn't
   */
  public boolean pointIsInsideSphere(IPoint3d point, IPoint3d spherecenter, double sphereRadius) {
    double x1 = Math.pow((point.getX() - spherecenter.getX()), 2); 
    double y1 = Math.pow((point.getY() - spherecenter.getY()), 2); 
    double z1 = Math.pow((point.getZ() - spherecenter.getZ()), 2);
    return ((x1 + y1 + z1) <= Math.pow(sphereRadius, 2));
  }
  
  /**
   * Returns true if the provided point is inside the provided 4 planes and false if it isn't.
   * @param pointPlane1 the point of plane 1
   * @param normalPlane1 the vector normal to plane 1
   * @param pointPlane2 the point of plane 2
   * @param normalPlane2 the vector normal to plane 2
   * @param pointPlane3 the point of plane 3
   * @param normalPlane3 the vector normal to plane 3
   * @param pointPlane4 the point of plane 4
   * @param normalPlane4 the vector normal to plane 4
   * @param point the provided point to be tested if it lies inside of region formed by the 4 planes
   * @return true if the provided point is inside the provided 4 planes and false if it isn't
   */
  public boolean pointIsInside4Planes(IPoint3d pointPlane1, IVector normalPlane1, IPoint3d pointPlane2, IVector normalPlane2,
      IPoint3d pointPlane3, IVector normalPlane3, IPoint3d pointPlane4, IVector normalPlane4, IPoint3d point) {
    boolean result = false;
    // point
    double px = point.getX();
    double py = point.getY();
    double pz = point.getZ();
    //plane 1
    double[] p1 = pointPlane1.getCoords();
    double[] m1 = normalPlane1.getVector();
    //plane 2
    double[] p2 = pointPlane2.getCoords();
    double[] m2 = normalPlane2.getVector();
    //plane 3
    double[] p3 = pointPlane3.getCoords();
    double[] m3 = normalPlane3.getVector();
    //plane 4
    double[] p4 = pointPlane4.getCoords();
    double[] m4 = normalPlane4.getVector();
    if (!this.pointIsAbovePlane(px, py, pz, p1, m1) && !this.pointIsAbovePlane(px, py, pz, p2, m2) && 
        !this.pointIsAbovePlane(px, py, pz, p3, m3) && !this.pointIsAbovePlane(px, py, pz, p4, m4)) {
      result = true;
    }
    return result;
  }
  
  /**
   * Returns true if the provided point is inside the provided 6 planes and false if it isn't.
   * @param pointPlane1 the point of plane 1
   * @param normalPlane1 the vector normal to plane 1
   * @param pointPlane2 the point of plane 2
   * @param normalPlane2 the vector normal to plane 2
   * @param pointPlane3 the point of plane 3
   * @param normalPlane3 the vector normal to plane 3
   * @param pointPlane4 the point of plane 4
   * @param normalPlane4 the vector normal to plane 4
   * @param pointPlane5 the point of plane 5
   * @param normalPlane5 the vector normal to plane 5
   * @param pointPlane6 the point of plane 6
   * @param normalPlane6 the vector normal to plane 6
   * @param point the provided point to be tested if it lies inside of region formed by the 4 planes
   * @return true if the provided point is inside the provided 4 planes and false if it isn't
   */
  private boolean pointIsInside6Planes(IPoint3d pointPlane1, IVector normalPlane1, IPoint3d pointPlane2, IVector normalPlane2,
      IPoint3d pointPlane3, IVector normalPlane3, IPoint3d pointPlane4, IVector normalPlane4,
      IPoint3d pointPlane5, IVector normalPlane5, IPoint3d pointPlane6, IVector normalPlane6, IPoint3d point) {
    boolean result = false;
    // point
    double px = point.getX();
    double py = point.getY();
    double pz = point.getZ();
    //plane 1
    double[] p1 = pointPlane1.getCoords();
    double[] m1 = normalPlane1.getVector();
    //plane 2
    double[] p2 = pointPlane2.getCoords();
    double[] m2 = normalPlane2.getVector();
    //plane 3
    double[] p3 = pointPlane3.getCoords();
    double[] m3 = normalPlane3.getVector();
    //plane 4
    double[] p4 = pointPlane4.getCoords();
    double[] m4 = normalPlane4.getVector();
    //plane 5
    double[] p5 = pointPlane5.getCoords();
    double[] m5 = normalPlane5.getVector();
    //plane 6
    double[] p6 = pointPlane6.getCoords();
    double[] m6 = normalPlane6.getVector();
    if (this.pointIsAbovePlane(px, py, pz, p1, m1) && this.pointIsAbovePlane(px, py, pz, p2, m2) &&
        this.pointIsAbovePlane(px, py, pz, p3, m3) && this.pointIsAbovePlane(px, py, pz, p4, m4) &&
        this.pointIsAbovePlane(px, py, pz, p5, m5) && this.pointIsAbovePlane(px, py, pz, p6, m6)) {
      result = true;
    }
    return result;
  }
  
  /**
   * Returns true if the provided point is inside the provided cuboid and false if it isn't.
   * @param vertex1 the first vertex of the cuboid
   * @param vertex2 the second vertex of the cuboid
   * @param point the provided point to be tested if it lies inside of cuboid region 
   * @return true if the provided point is inside the provided cuboid region and false if it isn't
   */
  public boolean pointIsInsideCuboid(IPoint3d vertex1, IPoint3d vertex2, IPoint3d point) {
    double a1 = vertex2.getX() - vertex1.getX();
    double a2 = vertex2.getY() - vertex1.getY();
    double a3 = vertex2.getZ() - vertex1.getZ();
    
    IVector nX = new IVector(3);
    nX.setElement(0, 1.0);
    nX.setElement(1, 0.0);
    nX.setElement(2, 0.0);
    IVector nY = new IVector(3);
    nY.setElement(0, 0.0);
    nY.setElement(1, 1.0);
    nY.setElement(2, 0.0);
    IVector nZ = new IVector(3);
    nZ.setElement(0, 0.0);
    nZ.setElement(1, 0.0);
    nZ.setElement(2, 1.0);
    
    if (a1 < 0 && a2 < 0 && a3 < 0) {
      nX.negate();
      nY.negate();
      nZ.negate();
      a1 = Math.abs(a1);
      a2 = Math.abs(a2);
      a3 = Math.abs(a3);
    }
    
    IVector vtx1 = new IVector(vertex1);
    IVector vecPx = vtx1.add2(nX.scale2(a1 / 2));
    IVector vecPxz = vecPx.add2(nZ.scale2(a3 / 2));
    IVector vecPxy = vecPx.add2(nY.scale2(a2 / 2));
    IVector vecPy = vtx1.add2(nY.scale2(a2 / 2));
    IVector vecPyz = vecPy.add2(nZ.scale2(a3 / 2));
    
    IPoint3d pointPlane1 = new IPoint3d(vecPxy.getVector());
    IVector normalPlane1 = nZ;
    
    IPoint3d pointPlane2 = new IPoint3d(vecPxz.getVector());
    IVector normalPlane2 = nY;
    
    IPoint3d pointPlane3 = new IPoint3d(vecPyz.getVector());
    IVector normalPlane3 = nX;
    
    IVector vecPxyz = vecPxy.add2(nZ.scale2(a3));
    IPoint3d pointPlane4 = new IPoint3d(vecPxyz.getVector());
    IVector normalPlane4 = nZ.scale2(-1.0);
    
    IVector vecPxzy = vecPxz.add2(nY.scale2(a2));
    IPoint3d pointPlane5 = new IPoint3d(vecPxzy.getVector());
    IVector normalPlane5 = nY.scale2(-1.0);
    
    IVector vecPyzx = vecPyz.add2(nX.scale2(a1));
    IPoint3d pointPlane6 = new IPoint3d(vecPyzx.getVector());
    IVector normalPlane6 = nX.scale2(-1.0);
    
    boolean result = this.pointIsInside6Planes(pointPlane1, normalPlane1, pointPlane2, normalPlane2, pointPlane3, normalPlane3, pointPlane4, normalPlane4, pointPlane5, normalPlane5, pointPlane6, normalPlane6, point);
    return result;
  }
  
}


