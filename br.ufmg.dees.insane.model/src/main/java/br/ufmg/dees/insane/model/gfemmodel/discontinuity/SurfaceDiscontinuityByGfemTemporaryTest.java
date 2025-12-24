/**
 * 
 */

package br.ufmg.dees.insane.model.gfemmodel.discontinuity;

import CGAL.Kernel.Point_3;
import CGAL.Kernel.Segment_3;
import CGAL.Kernel.Triangle_3;
import CGAL.Polyhedron_3.Polyhedron_3;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.GFemSolid;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.geometry.surface3d.Facet;
import br.ufmg.dees.insane.geometry.surface3d.FacetEdge;
import br.ufmg.dees.insane.geometry.surface3d.Surface3d;
import br.ufmg.dees.insane.geometry.surface3d.Vertex;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.CohesiveCrackConstitutiveModel3D;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.CohesiveCrackConstitutiveModelBilinear;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.materialmedia.material.ConcreteCohesiveCrack;
import br.ufmg.dees.insane.materialmedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.element.Tetrahedral;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.femmodel.shape.T3;
import br.ufmg.dees.insane.model.femmodel.shape.Tetra4;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.SurfaceDiscontinuityByGfem.PolygonSignedArea;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.problemdriver.GFemPhysicallyNonLinear;
import br.ufmg.dees.insane.model.gfemmodel.problemdriver.GFemPhysicallyNonLinearForCohesiveCrackSurface;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape3D;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.numericalintegration.IntegrationPoint;
import br.ufmg.dees.insane.util.numericalintegration.TriangularAreaGaussPoint;
import br.ufmg.dees.insane.util.numericalintegration.VolumeGaussPoint;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;
import java.util.Vector;

import vtk.vtkCell;
import vtk.vtkGenericDataObjectReader;
import vtk.vtkIdList;
import vtk.vtkNativeLibrary;
import vtk.vtkPoints;
import vtk.vtkTriangle;
import vtk.vtkUnstructuredGrid;
import vtk.vtkUnstructuredGridWriter;

/**
 * Temporary test.
 * @author Kelson Wolff
 * @since October, 2017
 *
 */
public class SurfaceDiscontinuityByGfemTemporaryTest {
  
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

  private static void testWriteTipNormalVectorsToVtkFile() { 
    SurfaceDiscontinuityByGfem sd = new SurfaceDiscontinuityByGfem();
    DiscontinuityGeometryHandler3D geoHand = new DiscontinuityGeometryHandler3D();
    String surfaceFile = "C:\\Users\\Kelson\\Desktop\\Insane\\Test orthonormal basis vectors\\VTKGEO2D4.vtk";
    geoHand.setSurface3d(surfaceFile); 
    sd.setGeometryHandler(geoHand); 
    Surface3d surfaceGeometry = geoHand.getSurface3d();
    sd.setSurfaceGeometry(surfaceGeometry);

    List<Vertex> vertices = surfaceGeometry.getMyVertices();
    ListIterator<Vertex> vts = vertices.listIterator();
    while (vts.hasNext()) {
      Vertex vt = vts.next();
      vt.setTipVertex(true);
    }
    sd.setSurfaceTip(vertices); 
    // computes normal vector at vertices belonging to the surface tip
    //surfaceGeometry.computeWeightedAveragingNormalVectors(vertices); 
    surfaceGeometry.computeOffsetQuadricNormalVectors(vertices);
    // computes tangent vector at vertices belonging to the surface tip
    surfaceGeometry.computeTangentVectors(vertices);
    // computes conormal vector at vertices belonging to the surface tip
    surfaceGeometry.computeConormalVectors(vertices);

    // define output filename 
    StringBuilder sbBaseFileName = new StringBuilder();
    sbBaseFileName.append("C:").append(File.separator).append("Users").append(File.separator).append("Kelson").append(File.separator).append("Desktop").append(File.separator);
    sbBaseFileName.append("Test orthonormal basis vectors").append(File.separator);
    File directory = new File(String.valueOf(sbBaseFileName));
    if (!directory.exists()) {
      directory.mkdir();
    }

    Facet facet = surfaceGeometry.getMyFacets().get(0);
    double sizeOfFacet = Math.sqrt(facet.getMyArea());
    double scale = 0.5 * sizeOfFacet;

    StringBuilder completeFilename1 = new StringBuilder(sbBaseFileName);
    completeFilename1.append("Normal_Vectors");
    completeFilename1.append(".vtk");

    // Test the writeTipNormalVectorsToVtkFile method
    sd.writeVertexNormalVectorsToVtkFile(completeFilename1.toString(), scale);

    StringBuilder completeFilename2 = new StringBuilder(sbBaseFileName);
    completeFilename2.append("Facets_Normal_Vectors");
    completeFilename2.append(".vtk");

    // Test the writeFacetsNormalVectorsToVtkFile method
    //sd.writeFacetsNormalVectorsToVtkFile(completeFilename2.toString(), scale);
  }
  
  private static Element getTetrahedron() {
    Shape newShape = new EnrichedShape3D();
    Shape shape = new Tetra4();
    newShape.setOriginalShape(shape);
    ProblemDriver pd = new GFemPhysicallyNonLinearForCohesiveCrackSurface();
    Element element = new Tetrahedral();
    element.setShape(newShape);
    element.setMyProblemDriver(pd);
    Element oldElm = element;
    oldElm.setShape(shape);
    element = new GFemElement();
    element.setParametricElm(oldElm);
    element.setLabel("E1");
    
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dx");
    spv.addPointValue("Dy");
    spv.addPointValue("Dz");
    BooleanPointValues bpv = new BooleanPointValues();
    bpv.addPointValue(false);
    bpv.addPointValue(false);
    bpv.addPointValue(false);
    
    Node node1 = new Node();
    node1.setLabel(Integer.toString(1));
    IPoint3d coord1 = new IPoint3d();
    coord1.setX(0.0);
    coord1.setY(0.0);
    coord1.setZ(0.0);
    node1.setPoint(coord1);
    node1.setNodeValues(Node.DOF_LABELS, spv);
    node1.setNodeValues(Node.RESTRAINTS, bpv);
    
    Node node2 = new Node();
    node2.setLabel(Integer.toString(2));
    IPoint3d coord2 = new IPoint3d();
    coord2.setX(1.0);
    coord2.setY(0.0);
    coord2.setZ(0.0);
    node2.setPoint(coord2);
    node2.setNodeValues(Node.DOF_LABELS, spv);
    node2.setNodeValues(Node.RESTRAINTS, bpv);
    
    Node node3 = new Node();
    node3.setLabel(Integer.toString(3));
    IPoint3d coord3 = new IPoint3d();
    coord3.setX(0.0);
    coord3.setY(1.0);
    coord3.setZ(0.0);
    node3.setPoint(coord3);
    node3.setNodeValues(Node.DOF_LABELS, spv);
    node3.setNodeValues(Node.RESTRAINTS, bpv);
    
    Node node4 = new Node();
    node4.setLabel(Integer.toString(4));
    IPoint3d coord4 = new IPoint3d();
    coord4.setX(0.0);
    coord4.setY(0.0);
    coord4.setZ(1.0);
    node4.setPoint(coord4);
    node4.setNodeValues(Node.DOF_LABELS, spv);
    node4.setNodeValues(Node.RESTRAINTS, bpv);

    element.addNode(node1);
    element.addNode(node2);
    element.addNode(node3);
    element.addNode(node4);
    
    int[] io = {1, 0, 0};
    ((ParametricElement) element).setIntegrationOrder(io);
    
    ConstitutiveModel cm = new LinearElasticConstModel();
    element.setConstitutiveModel(cm);
    
    Material mat = new LinearElasticIsotropic();
    mat.setMaterialValues(Material.ELASTICITY, 100000.0);
    mat.setMaterialValues(Material.POISSON, 0.45);
    
    Degeneration dg = new PrescribedDegeneration();
    ((PrescribedDegeneration) dg).setMaterial(mat);
    element.addDegeneration(dg);
    
    AnalysisModel am = new GFemSolid();
    element.setAnalysisModel(am);
    
    return element; 
  }
  
  private static void testIsInsideTetrahedron() {
    Element elm = getTetrahedron();
    SurfaceDiscontinuityByGfem sd = new SurfaceDiscontinuityByGfem();
    final double[] pt1 = {0.5, 0.5, 0.5};
    final double[] pt2 = {1.0, 1.0, 1.0};
    final double[] pt3 = {1.5, 1.5, 1.5};
    sd.isInsideTetrahedron(pt1, elm);

    // define output filename 
    StringBuilder sbBaseFileName = new StringBuilder();
    sbBaseFileName.append("C:").append(File.separator).append("Users").append(File.separator).append("Kelson").append(File.separator).append("Desktop").append(File.separator);
    sbBaseFileName.append("INSANE").append(File.separator).append("Test orthonormal basis vectors").append(File.separator);
    File directory = new File(String.valueOf(sbBaseFileName));
    if (!directory.exists()) {
      directory.mkdir();
    }
    
    StringBuilder completeFilename = new StringBuilder(sbBaseFileName);
    completeFilename.append("Points");
    completeFilename.append(".vtk");
    
    List<double[]> points = new ArrayList<double[]>();
    points.add(pt1);
    points.add(pt2);
    points.add(pt3);
    
    sd.writeVertexPointToVtkFile(completeFilename.toString(), points);
    
  }
  
  private static void testPointLiesInsideMe() {
    final IPoint3d vCoords1 = new IPoint3d(1.0, 0.0, 0.0);
    final IPoint3d vCoords2 = new IPoint3d(0.0, 1.0, 0.0);
    final IPoint3d vCoords3 = new IPoint3d(0.0, 0.0, 1.0);
    
    Vertex vtx1 = new Vertex();
    vtx1.setLabel(0);
    vtx1.setCoords(vCoords1);
    Vertex vtx2 = new Vertex();
    vtx2.setLabel(1);
    vtx2.setCoords(vCoords2);
    Vertex vtx3 = new Vertex();
    vtx3.setLabel(2);
    vtx3.setCoords(vCoords3);
    
    Facet facet1 = new Facet();
    facet1.setLabel(0);
    facet1.addVertex(vtx1);
    facet1.addVertex(vtx2);
    facet1.addVertex(vtx3);
    FacetEdge edge12 = new FacetEdge();
    edge12.addVertex(vtx1);
    edge12.addVertex(vtx2);
    FacetEdge edge23 = new FacetEdge();
    edge23.addVertex(vtx2);
    edge23.addVertex(vtx3);
    FacetEdge edge31 = new FacetEdge();
    edge31.addVertex(vtx3);
    edge31.addVertex(vtx1);
    facet1.addEdge(edge12);
    facet1.addEdge(edge23);
    facet1.addEdge(edge31);
    
    Point_3 pt1 = new Point_3();
    pt1.set_coordinates(facet1.getMyVertices().get(0).getCoords().getX(), facet1.getMyVertices().get(0).getCoords().getY(), facet1.getMyVertices().get(0).getCoords().getZ());
    Point_3 pt2 = new Point_3();
    pt2.set_coordinates(facet1.getMyVertices().get(1).getCoords().getX(), facet1.getMyVertices().get(1).getCoords().getY(), facet1.getMyVertices().get(1).getCoords().getZ());
    Point_3 pt3 = new Point_3();
    pt3.set_coordinates(facet1.getMyVertices().get(2).getCoords().getX(), facet1.getMyVertices().get(2).getCoords().getY(), facet1.getMyVertices().get(2).getCoords().getZ());
    Triangle_3 tri = new Triangle_3(pt1, pt2, pt3);
    
    double[] point1 = {0.5, 0, 0.5};
    Point_3 point1A = new Point_3(point1[0], point1[1], point1[2]);
    double[] point2 = {0, 0.5, 0.5};
    Point_3 point2A = new Point_3(point2[0], point2[1], point2[2]);
    double[] point3 = {0.25, 0.25, 0.5};
    Point_3 point3A = new Point_3(point3[0], point3[1], point3[2]);
    double[] point4 = {-1.0, 1.0, 1.0};
    Point_3 point4A = new Point_3(point4[0], point4[1], point4[2]);
    
    boolean result1 = facet1.pointLiesInsideMe(point1);
    System.out.println("Test1 : The point 1 is inside the facet1 = " + result1); 
    System.out.println("The distance between point 1 and facet1 = " + facet1.distanceFromMe(point1));
    
    boolean result2 = facet1.pointLiesInsideMe(point2);
    System.out.println("Test2 : The point 2 is inside the facet1 = " + result2);
    System.out.println("The distance between point 2 and facet1 = " + facet1.distanceFromMe(point2));
    
    boolean result3 = facet1.pointLiesInsideMe(point3);
    System.out.println("Test3 : The point 3 is inside the facet1 = " + result3);
    System.out.println("The distance between point 3 and facet1 = " + facet1.distanceFromMe(point3));
    
    boolean result4 = facet1.pointLiesInsideMe(point4);
    System.out.println("Test4 : The point 4 is inside the facet1 = " + result4);
    System.out.println("The distance between point 4 and facet1 = " + facet1.distanceFromMe(point4));
    
    System.out.println("////////////////////////////////////////////////////////");
    
    boolean result1A = tri.has_on(point1A);
    System.out.println("Test1A : The point 1A is inside the facet1 = " + result1A);
    System.out.println("The distance between point 1A and facet1 = " + facet1.distanceFromMe(point1));
    
    boolean result2A = tri.has_on(point2A);
    System.out.println("Test2A : The point 2A is inside the facet1 = " + result2A);
    System.out.println("The distance between point 2A and facet1 = " + facet1.distanceFromMe(point2));
    
    boolean result3A = tri.has_on(point3A);
    System.out.println("Test3A : The point 3A is inside the facet1 = " + result3A);
    System.out.println("The distance between point 3A and facet1 = " + facet1.distanceFromMe(point3));
    
    boolean result4A = tri.has_on(point4A);
    System.out.println("Test4A : The point 4A is inside the facet1 = " + result4A);
    System.out.println("The distance between point 4A and facet1 = " + facet1.distanceFromMe(point4));
    
    System.out.println("////////////////////////////////////////////////////////");
  }
  
  private static void testPointLiesInsideMeOnPlane() {
    final IPoint3d vCoords1 = new IPoint3d(1.0, 0.0, 0.0);
    final IPoint3d vCoords2 = new IPoint3d(0.0, 1.0, 0.0);
    final IPoint3d vCoords3 = new IPoint3d(0.0, 0.0, 1.0);
    
    Vertex vtx1 = new Vertex();
    vtx1.setLabel(0);
    vtx1.setCoords(vCoords1);
    Vertex vtx2 = new Vertex();
    vtx2.setLabel(1);
    vtx2.setCoords(vCoords2);
    Vertex vtx3 = new Vertex();
    vtx3.setLabel(2);
    vtx3.setCoords(vCoords3);
    
    Facet facet1 = new Facet();
    facet1.setLabel(0);
    facet1.addVertex(vtx1);
    facet1.addVertex(vtx2);
    facet1.addVertex(vtx3);
    FacetEdge edge12 = new FacetEdge();
    edge12.addVertex(vtx1);
    edge12.addVertex(vtx2);
    FacetEdge edge23 = new FacetEdge();
    edge23.addVertex(vtx2);
    edge23.addVertex(vtx3);
    FacetEdge edge31 = new FacetEdge();
    edge31.addVertex(vtx3);
    edge31.addVertex(vtx1);
    facet1.addEdge(edge12);
    facet1.addEdge(edge23);
    facet1.addEdge(edge31);
    
    Point_3 pt1 = new Point_3();
    pt1.set_coordinates(facet1.getMyVertices().get(0).getCoords().getX(), facet1.getMyVertices().get(0).getCoords().getY(), facet1.getMyVertices().get(0).getCoords().getZ());
    Point_3 pt2 = new Point_3();
    pt2.set_coordinates(facet1.getMyVertices().get(1).getCoords().getX(), facet1.getMyVertices().get(1).getCoords().getY(), facet1.getMyVertices().get(1).getCoords().getZ());
    Point_3 pt3 = new Point_3();
    pt3.set_coordinates(facet1.getMyVertices().get(2).getCoords().getX(), facet1.getMyVertices().get(2).getCoords().getY(), facet1.getMyVertices().get(2).getCoords().getZ());
    Triangle_3 tri = new Triangle_3(pt1, pt2, pt3);
    
    double[] point1 = {0.5, 0, 0.5};
    Point_3 point1A = new Point_3(point1[0], point1[1], point1[2]);
    double[] point2 = {0, 0.5, 0.5};
    Point_3 point2A = new Point_3(point2[0], point2[1], point2[2]);
    double[] point3 = {0.25, 0.25, 0.0};
    Point_3 point3A = new Point_3(point3[0], point3[1], point3[2]);
    double[] point4 = {-1.0, 1.0, 1.0};
    Point_3 point4A = new Point_3(point4[0], point4[1], point4[2]);
    
    boolean result1 = facet1.pointLiesInsideMeOnPlane(point1);
    System.out.println("Test1 : The point 1 is inside the facet1 = " + result1); 
    System.out.println("The distance between point 1 and facet1 = " + facet1.distanceFromMe(point1));
    
    boolean result2 = facet1.pointLiesInsideMeOnPlane(point2);
    System.out.println("Test2 : The point 2 is inside the facet1 = " + result2);
    System.out.println("The distance between point 2 and facet1 = " + facet1.distanceFromMe(point2));
    
    boolean result3 = facet1.pointLiesInsideMeOnPlane(point3);
    System.out.println("Test3 : The point 3 is inside the facet1 = " + result3);
    System.out.println("The distance between point 3 and facet1 = " + facet1.distanceFromMe(point3));
    
    boolean result4 = facet1.pointLiesInsideMeOnPlane(point4);
    System.out.println("Test4 : The point 4 is inside the facet1 = " + result4);
    System.out.println("The distance between point 4 and facet1 = " + facet1.distanceFromMe(point4));
    
    System.out.println("////////////////////////////////////////////////////////");
    
    boolean result1A = tri.has_on(point1A);
    System.out.println("Test1A : The point 1A is inside the facet1 = " + result1A);
    System.out.println("The distance between point 1A and facet1 = " + facet1.distanceFromMe(point1));
    
    boolean result2A = tri.has_on(point2A);
    System.out.println("Test2A : The point 2A is inside the facet1 = " + result2A);
    System.out.println("The distance between point 2A and facet1 = " + facet1.distanceFromMe(point2));
    
    boolean result3A = tri.has_on(point3A);
    System.out.println("Test3A : The point 3A is inside the facet1 = " + result3A);
    System.out.println("The distance between point 3A and facet1 = " + facet1.distanceFromMe(point3));
    
    boolean result4A = tri.has_on(point4A);
    System.out.println("Test4A : The point 4A is inside the facet1 = " + result4A);
    System.out.println("The distance between point 4A and facet1 = " + facet1.distanceFromMe(point4));
    
    System.out.println("////////////////////////////////////////////////////////");
  }
  
  private static void testPolygonSignedArea() {
    List<double[]> poly = new ArrayList<double[]>();
    poly.add(new double[]{0, 0, 0});
    poly.add(new double[]{10.0, 0, 0});
    poly.add(new double[]{10.0, 3.0, 4.0});
    poly.add(new double[]{0, 3.0, 4.0});
    
    List<double[]> polyTranslated = new ArrayList<double[]>();
    polyTranslated.add(new double[]{5.0, 5.0, 5.0});
    polyTranslated.add(new double[]{15.0, 5.0, 5.0});
    polyTranslated.add(new double[]{15.0, 8.0, 9.0});
    polyTranslated.add(new double[]{5.0, 8.0, 9.0});
    
    PolygonSignedArea a1 = new PolygonSignedArea();
    double area1 = a1.area(poly);
    
    PolygonSignedArea a2 = new PolygonSignedArea();
    double area2 = a2.area(polyTranslated);
    
    System.out.println("Area of polygon = " + area1);
    System.out.println("Area of polygon translated = " + area2);
  }
  
  private static void testSetPointsInAscendingOrder() {
    Point_3 point1 = new Point_3(1, 1, 1);
    Point_3 point2 = new Point_3(2, 2, 2);
    Point_3 point3 = new Point_3(3, 3, 3);
    List<Point_3> listOfPoints1 = new ArrayList<Point_3>();
    listOfPoints1.add(point3);
    listOfPoints1.add(point2);
    listOfPoints1.add(point1);
    
    List<Point_3> listOfPoints2 = new ArrayList<Point_3>();
    listOfPoints2.add(point2);
    listOfPoints2.add(point3);
    listOfPoints2.add(point1);
    
    List<Point_3> listOfPoints3 = new ArrayList<Point_3>();
    listOfPoints3.add(point1);
    listOfPoints3.add(point3);
    listOfPoints3.add(point2);
    
    List<Point_3> listOfPoints4 = new ArrayList<Point_3>();
    listOfPoints4.add(point1);
    listOfPoints4.add(point2);
    listOfPoints4.add(point3);
    
    SurfaceDiscontinuityByGfem sd = new SurfaceDiscontinuityByGfem();
    
    sd.setPointsInAscendingOrder(listOfPoints1);
    System.out.println("List of Points 1: ");
    ListIterator<Point_3> points = listOfPoints1.listIterator();
    while (points.hasNext()) {
      Point_3 point = points.next();
      System.out.println(point.x() + " " + point.y() + " " + point.z());
    }
    
    sd.setPointsInAscendingOrder(listOfPoints2);
    System.out.println("List of Points 2: ");
    points = listOfPoints2.listIterator();
    while (points.hasNext()) {
      Point_3 point = points.next();
      System.out.println(point.x() + " " + point.y() + " " + point.z());
    }
    
    sd.setPointsInAscendingOrder(listOfPoints3);
    System.out.println("List of Points 3: ");
    points = listOfPoints3.listIterator();
    while (points.hasNext()) {
      Point_3 point = points.next();
      System.out.println(point.x() + " " + point.y() + " " + point.z());
    }
    
    sd.setPointsInAscendingOrder(listOfPoints4);
    System.out.println("List of Points 4: ");
    points = listOfPoints4.listIterator();
    while (points.hasNext()) {
      Point_3 point = points.next();
      System.out.println(point.x() + " " + point.y() + " " + point.z());
    }
  }
  
  private static void testSetPointsInDescendingOrder() {
    Point_3 point1 = new Point_3(1, 1, 1);
    Point_3 point2 = new Point_3(2, 2, 2);
    Point_3 point3 = new Point_3(3, 3, 3);
    List<Point_3> listOfPoints1 = new ArrayList<Point_3>();
    listOfPoints1.add(point3);
    listOfPoints1.add(point2);
    listOfPoints1.add(point1);
    
    List<Point_3> listOfPoints2 = new ArrayList<Point_3>();
    listOfPoints2.add(point2);
    listOfPoints2.add(point3);
    listOfPoints2.add(point1);
    
    List<Point_3> listOfPoints3 = new ArrayList<Point_3>();
    listOfPoints3.add(point1);
    listOfPoints3.add(point3);
    listOfPoints3.add(point2);
    
    List<Point_3> listOfPoints4 = new ArrayList<Point_3>();
    listOfPoints4.add(point1);
    listOfPoints4.add(point2);
    listOfPoints4.add(point3);
    
    SurfaceDiscontinuityByGfem sd = new SurfaceDiscontinuityByGfem();
    
    sd.setPointsInDescendingOrder(listOfPoints1);
    System.out.println("List of Points 1: ");
    ListIterator<Point_3> points = listOfPoints1.listIterator();
    while (points.hasNext()) {
      Point_3 point = points.next();
      System.out.println(point.x() + " " + point.y() + " " + point.z());
    }
    
    sd.setPointsInDescendingOrder(listOfPoints2);
    System.out.println("List of Points 2: ");
    points = listOfPoints2.listIterator();
    while (points.hasNext()) {
      Point_3 point = points.next();
      System.out.println(point.x() + " " + point.y() + " " + point.z());
    }
    
    sd.setPointsInDescendingOrder(listOfPoints3);
    System.out.println("List of Points 3: ");
    points = listOfPoints3.listIterator();
    while (points.hasNext()) {
      Point_3 point = points.next();
      System.out.println(point.x() + " " + point.y() + " " + point.z());
    }
    
    sd.setPointsInDescendingOrder(listOfPoints4);
    System.out.println("List of Points 4: ");
    points = listOfPoints4.listIterator();
    while (points.hasNext()) {
      Point_3 point = points.next();
      System.out.println(point.x() + " " + point.y() + " " + point.z());
    }
  }
  
  private static void testGetSurfacePointsInsideElement(){
    Point_3 p1 = new Point_3(0.0, 0.0, 0.1);
    Point_3 p2 = new Point_3(0.5, 0.0, 0.1);
    Point_3 p3 = new Point_3(0.0, 0.5, 0.1);
    List<Point_3> pointsList = new ArrayList<Point_3>();
    pointsList.add(p1);
    pointsList.add(p2);
    pointsList.add(p3);
    DiscontinuityGeometryHandler3D geoHand = new DiscontinuityGeometryHandler3D();
    Polyhedron_3 meshSurface = geoHand.advancingFrontSurfaceReconstruction(pointsList);
    Element elm = getTetrahedron();
    List<Point_3> list = geoHand.getSurfacePointsInsideElement(elm, meshSurface);
    System.out.println(list);
  }
  
  private static void testGetCrackTipPointsInsideElement() {
    IPoint3d vCoords1 = new IPoint3d(1.0, 0.2, 0.1);
    IPoint3d vCoords2 = new IPoint3d(-1.0, 0.2, 0.1);
    IPoint3d vCoords3 = new IPoint3d(0.2, -1.0, 0.1);
    IPoint3d vCoords4 = new IPoint3d(0.2, 1.0, 0.1);
    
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
    
    FacetEdge edge12 = new FacetEdge();
    edge12.addVertex(vtx1);
    edge12.addVertex(vtx2);
    FacetEdge edge23 = new FacetEdge();
    edge23.addVertex(vtx3);
    edge23.addVertex(vtx4);
   
    List<FacetEdge> surfaceTip = new ArrayList<FacetEdge>();
    surfaceTip.add(edge12);
    surfaceTip.add(edge23);
    
    DiscontinuityGeometryHandler3D geoHand = new DiscontinuityGeometryHandler3D();
    Element elm = getTetrahedron();
    List<Point_3> list = geoHand.getCrackTipPointsInsideElement(elm, surfaceTip);
    System.out.println(list);
  }
  
  private static void purgeTrianglesAndWriteSurface() {
    //read all the data from the file
    String filenameIn = "C:\\Users\\Kelson\\Desktop\\STEP-029-GXFEM_Visualization.vtk";

    vtkGenericDataObjectReader reader = new vtkGenericDataObjectReader();
    reader.SetFileName(filenameIn);
    reader.Update();

    if(reader.IsFileUnstructuredGrid() == 1) {
      System.out.println("Input mesh is a unstructured grid");
      vtkUnstructuredGrid mesh = reader.GetUnstructuredGridOutput();
      int nOfInputPoints = mesh.GetNumberOfPoints();
      System.out.println("Input mesh has " + nOfInputPoints + " point(s)");
      int nOfInputCells = mesh.GetNumberOfCells();
      System.out.println("Input mesh has " + nOfInputCells + " cell(s)");

      vtkUnstructuredGrid grid = new vtkUnstructuredGrid();
      grid.Allocate(1, 1);
      
      int numberOfFaces = mesh.GetNumberOfCells();
      vtkPoints pointsMesh = mesh.GetPoints();
      for (int j = 0; j < numberOfFaces; j++) {
        vtkIdList faceIndex = new vtkIdList();
        mesh.GetCellPoints(j, faceIndex);
        vtkCell oldTri = mesh.GetCell(j);
        vtkTriangle newTri = new vtkTriangle();
        int numberOfExcludedPointsInAFace = 0;
        for (int k = 0; k < 3; k++) {
          int vertexIndex = faceIndex.GetId(k);
          double[] coordsOfAPoint = oldTri.GetPoints().GetPoint(k);
          if (coordsOfAPoint[0] >= -5.0 && coordsOfAPoint[0] <= 105.0
              && coordsOfAPoint[1] >= -15.0 && coordsOfAPoint[1] <= 5.0
              && coordsOfAPoint[2] >= -5.0 && coordsOfAPoint[2] <= 40.0) {
            numberOfExcludedPointsInAFace++;
          } 
          // Sets the id vtk triangles CCW 
          newTri.GetPointIds().SetId(k, vertexIndex);
        }
        if (numberOfExcludedPointsInAFace < 3) {
          grid.InsertNextCell(newTri.GetCellType(), newTri.GetPointIds());
        }
      }
      grid.SetPoints(pointsMesh);
      
      int nOfOutputPoints = grid.GetNumberOfPoints();
      System.out.println("Output mesh has " + nOfOutputPoints + " point(s)");
      int nOfOutputCells = grid.GetNumberOfCells();
      System.out.println("Output mesh has " + nOfOutputCells + " cell(s)");
      
      // Write file
      String filenameOut = "C:\\Users\\Kelson\\Desktop\\STEP-029-GXFEM_Visualization_Purged.vtk";
      File file = new File(filenameOut);
      if (file.exists()) {
        if (file.delete()) {
          System.out.println("File " + filenameOut + " was successfuly deleted");
        } else {
          System.out.println("File " + filenameOut + " wasn't deleted");
        }
      }
      vtkUnstructuredGridWriter writer = new vtkUnstructuredGridWriter();
      writer.SetFileName(filenameOut);
      writer.SetInputData(grid);
      writer.Update();
      writer.Write();
      System.out.println("The file " + filenameOut + " was created.");
    }
  }
  
  /**
   * Computes the transformation of the local coordinates of a Gauss Point in a child triangle to global coordinates of the child triangle.
   */
  private static void testGaussPointCoordsLocalToGlobalChildTriangle() {
    IMatrix crackCoords = new IMatrix(3, 3);
    crackCoords.setElement(0, 0, 0.0); // coordinates of first triangle's vertex
    crackCoords.setElement(0, 1, 0.0);
    crackCoords.setElement(0, 2, 0.5);
    crackCoords.setElement(1, 0, 5.0); // coordinates of second triangle's vertex
    crackCoords.setElement(1, 1, 0.0);
    crackCoords.setElement(1, 2, 5.0);
    crackCoords.setElement(2, 0, 0.0); // coordinates of third triangle's vertex
    crackCoords.setElement(2, 1, 5.0);
    crackCoords.setElement(2, 2, 5.0);

    // get the gauss point coordinates for a Triangular Area Gauss Point defined in global coordinate system
    Shape feInterpol = new T3();
    IntegrationPoint standardQuad = new TriangularAreaGaussPoint();
    int nPoints = 3;
    
    for (int gpIndex = 0; gpIndex < nPoints; gpIndex++) {
      List<Double> gpCoordsList = new ArrayList<Double>();
      for (int j = 0; j < 2; j++) {
        double gpCoord = standardQuad.getCoord(nPoints - 1, ((2 * gpIndex) + j));
        gpCoordsList.add(gpCoord);
      }
      //double gpWeight = standardQuad.getWeight(nPoints - 1, gpIndex);
     
      // transform this Gauss point to the global coord : \sum{N_i*x_i}
      double[] gpCoords = new double[2];
      for (int j = 0; j < 2; j++) {
        gpCoords[j] = gpCoordsList.get(j);
      }

      IVector ni = feInterpol.getShapeFunction(gpCoords, null);

      double xAux = 0.0;
      double yAux = 0.0;
      double zAux = 0.0;

      for (int k = 0; k < 3; k++) {
        double xCrackCoord = crackCoords.getElement(k, 0);
        double yCrackCoord = crackCoords.getElement(k, 1);
        double zCrackCoord = crackCoords.getElement(k, 2);
        xAux += ni.getElement(k) * xCrackCoord;
        yAux += ni.getElement(k) * yCrackCoord;
        zAux += ni.getElement(k) * zCrackCoord;
      }
      System.out.println("Gauss Point " + (gpIndex + 1) + " Global coords: " + xAux + ", " + yAux + ", " + zAux);
    }
    System.out.println();
  }
  
  /**
   * Computes the inverse map of the global coordinates of a Gauss Point in a child triangle to local coordinates of the parent triangle.
   */
  private static void testInverseMapGaussPointCoordsGlobalToLocalParentTriangle() {
    // nodal coordinates of parent element
    double x1 = 0.0;
    double y1 = 0.0;
    double z1 = 0.0;
    
    double x2 = 10.0;
    double y2 = 0.0;
    double z2 = 2.0;
    
    double x3 = 0.0;
    double y3 = 10.0;
    double z3 = 4.0;
    
    // provided global coordinates of a Gauss Point in child triangle
    double x = 2.5;
    double y = 2.5;
    double z = 1.5;
    
    double A  = (x2-x1)*(y3-y1)-(x3-x1)*(y2-y1);
    double A1 = (x-x1)*(y3-y1)-(x3-x1)*(y-y1);
    double A2 = (x2-x1)*(y-y1)-(x-x1)*(y2-y1);

    double csi = A1 / A;
    double eta = A2 / A;
    
    System.out.println("Gauss Point in local coords of triangle: " + csi + ", " + eta);
    System.out.println();
  }
  
  /**
   * Computes the inverse map of the global coordinates of a Gauss Point in a child triangle to local coordinates of the parent tetrahedron.
   */
  private static void testInverseMapGaussPointCoordsGlobalToLocalParentTetrahedron() {
    // nodal coordinates of parent element
    double x1 = 0.0;
    double y1 = 0.0;
    double z1 = 0.0;
    double[] nd1 = new double[3];
    nd1[0] = x1;
    nd1[1] = y1;
    nd1[2] = z1;
    
    double x2 = 10.0;
    double y2 = 0.0;
    double z2 = 0.0;
    double[] nd2 = new double[3];
    nd2[0] = x2;
    nd2[1] = y2;
    nd2[2] = z2;
    
    double x3 = 0.0;
    double y3 = 10.0;
    double z3 = 0.0;
    double[] nd3 = new double[3];
    nd3[0] = x3;
    nd3[1] = y3;
    nd3[2] = z3;
    
    double x4 = 0.0;
    double y4 = 0.0;
    double z4 = 10.0;
    double[] nd4 = new double[3];
    nd4[0] = x4;
    nd4[1] = y4;
    nd4[2] = z4;
    
    // provided global coordinates of a Gauss Point in child triangle
    double x = 2.5;
    double y = 2.5;
    double z = 5.0;
    
    // transform the GP in global coordinates to local coordinates of parent tetrahedron (3D) element
    double[] newGlobalIntegrationPoint = new double[3];
    newGlobalIntegrationPoint[0] = x;
    newGlobalIntegrationPoint[1] = y;
    newGlobalIntegrationPoint[2] = z;
    
    IMatrix nodesCoords = new IMatrix(4, 3);
    nodesCoords.setRow(0, nd1);
    nodesCoords.setRow(1, nd2);
    nodesCoords.setRow(2, nd3);
    nodesCoords.setRow(3, nd4);
    Shape shape = new Tetra4();
    double[] newLocalIntegrationPoint = ((Tetra4) shape).cartesianCoordsToNaturalCoords(newGlobalIntegrationPoint, nodesCoords);
    
    double csi1 = newLocalIntegrationPoint[0];
    double csi2 = newLocalIntegrationPoint[1];
    double csi3 = newLocalIntegrationPoint[2];
    double csi4 = newLocalIntegrationPoint[3];
    
    System.out.println("Gauss Point in local coords of tetrahedron: " + csi1 + ", " + csi2 + ", " + csi3 + ", " + csi4);
  }
  
  private static void testGetLineAndPlaneIntersectionPoint() {
    // Plane
    Point_3 p = new Point_3(0, 0, 0);
    Point_3 q = new Point_3(1, 0, 0);
    Point_3 r = new Point_3(0, 1, 0);
    Triangle_3 triangle = new Triangle_3(p, q, r);
    Vector<Triangle_3> vecTriangles = new Vector<Triangle_3>();
    vecTriangles.add(triangle);
    
    // Line
    Point_3 a = new Point_3(0.2, 0.2, -1.0);
    Point_3 b = new Point_3(0.3, 0.35, 0.8);
    Segment_3 segment = new Segment_3(a, b);
    
    DiscontinuityGeometryHandler3D geoHand = new DiscontinuityGeometryHandler3D();
    Point_3 intersectionPoint = geoHand.getLineAndPlaneIntersectionPoint(segment, vecTriangles, a);
    System.out.println("Intersection point coords: " + intersectionPoint.x() + ", " + intersectionPoint.y() + ", " + intersectionPoint.z()); 
  }
  
  private static void testPointIsInsideCuboid() {
    DiscontinuityGeometryHandler3D geoHand = new DiscontinuityGeometryHandler3D();
    // vertices defining a cuboid region
    IPoint3d vtx1 = new IPoint3d(5.0,5.0,5.0);
    IPoint3d vtx2 = new IPoint3d(15.0,15.0,30.0);
    // Point to be tested if it is inside cuboid region
    IPoint3d point = new IPoint3d(6.0, 6.0, 29.0);
    // Test
    boolean result = geoHand.pointIsInsideCuboid(vtx1, vtx2, point);
    System.out.println("The point is inside cuboid? Answer: " + result);
  }
  
  private static void testGetNormalAndSlidingPartOfLocalDisplacementJumpVectorForCohesiveLaw() {
    //vector_u the provided crack opening vector at a integration point in crack surface
    IVector vector_u = new IVector(3);
    vector_u.setElement(0, 0.707106781185);
    vector_u.setElement(1, 0.707106781185);
    vector_u.setElement(2, 0);
    //vector_n_d the vector normal to the crack surface
    IVector vector_n_d1 = new IVector(3);
    vector_n_d1.setElement(0, -0.707106781185);
    vector_n_d1.setElement(1, 0.707106781185);
    vector_n_d1.setElement(2, 0);
    
    IVector vector_n_d2 = new IVector(3);
    vector_n_d2.setElement(0, 1.0);
    vector_n_d2.setElement(1, 0);
    vector_n_d2.setElement(2, 0);
    // the normal and sliding part of displacement jump in local coordinate system
    IVector vector_w_n_w_s1 = new IVector(2);
    IVector vector_w_n_w_s2 = new IVector(2);
    GFemPhysicallyNonLinearForCohesiveCrackSurface pD = new GFemPhysicallyNonLinearForCohesiveCrackSurface();
    vector_w_n_w_s1 = pD.getNormalAndSlidingPartOfLocalDisplacementJumpVectorForCohesiveLaw(vector_u, vector_n_d1);
    System.out.println("The normal and sliding part of displacemnt jump in local system is " + vector_w_n_w_s1.toString());
    vector_w_n_w_s2 = pD.getNormalAndSlidingPartOfLocalDisplacementJumpVectorForCohesiveLaw(vector_u, vector_n_d2);
    System.out.println("The normal and sliding part of displacemnt jump in local system is " + vector_w_n_w_s2.toString());
  }
  
  private static void testGetGlobalCohesiveForcesVector() {
   
    final IPoint3d vCoords1 = new IPoint3d(0.5, 0.5, 0.0);
    final IPoint3d vCoords2 = new IPoint3d(0.0, 0.5, 0.5);
    final IPoint3d vCoords3 = new IPoint3d(0.0, 0.5, 0.0);
    
    /*final IPoint3d vCoords1 = new IPoint3d(0.75, 0.25, 0.0);
    final IPoint3d vCoords2 = new IPoint3d(0.0, 0.25, 0.75);
    final IPoint3d vCoords3 = new IPoint3d(0.0, 0.25, 0.0); */
    
    Vertex vtx1 = new Vertex();
    vtx1.setLabel(0);
    vtx1.setCoords(vCoords1);
    Vertex vtx2 = new Vertex();
    vtx2.setLabel(1);
    vtx2.setCoords(vCoords2);
    Vertex vtx3 = new Vertex();
    vtx3.setLabel(2);
    vtx3.setCoords(vCoords3);
    
    Facet triangle = new Facet();
    triangle.setLabel(0);
    triangle.addVertex(vtx1);
    triangle.addVertex(vtx2);
    triangle.addVertex(vtx3);
    FacetEdge edge12 = new FacetEdge();
    edge12.addVertex(vtx1);
    edge12.addVertex(vtx2);
    FacetEdge edge23 = new FacetEdge();
    edge23.addVertex(vtx2);
    edge23.addVertex(vtx3);
    FacetEdge edge31 = new FacetEdge();
    edge31.addVertex(vtx3);
    edge31.addVertex(vtx1);
    triangle.addEdge(edge12);
    triangle.addEdge(edge23);
    triangle.addEdge(edge31);
    
    Surface3d surface = new Surface3d();
    IVector globalSurfaceConormalVector = new IVector(3);
    globalSurfaceConormalVector.setElement(0, 0.707106781185);
    globalSurfaceConormalVector.setElement(1, 0.0);
    globalSurfaceConormalVector.setElement(2, 0.707106781185); 
    /*globalSurfaceConormalVector.setElement(0, 0.577350269189);
    globalSurfaceConormalVector.setElement(1, -0.577350269189);
    globalSurfaceConormalVector.setElement(2, 0.577350269189); */
    surface.setGlobalSurfaceConormalVector(globalSurfaceConormalVector);
    
    IVector globalSurfaceNormalVector = new IVector(3);
    globalSurfaceNormalVector.setElement(0, 0.0);
    globalSurfaceNormalVector.setElement(1, 1.0);
    globalSurfaceNormalVector.setElement(2, 0.0); 
    /*globalSurfaceNormalVector.setElement(0, 0.577350269189);
    globalSurfaceNormalVector.setElement(1, 0.577350269189);
    globalSurfaceNormalVector.setElement(2, 0.577350269189); */
    surface.setGlobalSurfaceNormalVector(globalSurfaceNormalVector);
    
    triangle.setMySurface3d(surface);
    
    List<Degeneration> crackIntegrationPoints = new ArrayList<Degeneration>();
    Material mat = new ConcreteCohesiveCrack();
    mat.setMaterialValues(Material.ELASTICITY, 100.0);
    mat.setMaterialValues(Material.POISSON, 0.0);
    mat.setMaterialValues(Material.SHEAR_MODULUS, 50.0);
    mat.setMaterialValues(ConcreteCohesiveCrack.FRACTURE_ENERGY, 0.1);
    mat.setMaterialValues(ConcreteCohesiveCrack.TENSILE_STRENGTH, 1.0);
    mat.setMaterialValues(ConcreteCohesiveCrack.INITIAL_CRACK_SHEAR_STIFFNESS, 0.0);
    mat.setMaterialValues(ConcreteCohesiveCrack.INTERMEDIATE_CRACK_SHEAR_STIFFNESS, 0.0);
    mat.setMaterialValues(ConcreteCohesiveCrack.CRITICAL_OPENING, 0.0);
    AnalysisModel cohesiveCrackAnalysisModel = new PlaneStress();
    ConstitutiveModel cohesiveCrackConstitutiveModel = new CohesiveCrackConstitutiveModelBilinear();
   // ConstitutiveModel cohesiveCrackConstitutiveModel = new CohesiveCrackConstitutiveModel3D();
    SurfaceDiscontinuityByGfem sD = new SurfaceDiscontinuityByGfem();
    Element element = getTetrahedron();
    
    Representation representation = new Representation();
    triangle.computeMyLocalVectors();
    IntegrationPoint cohesiveCrack2DQuad = new TriangularAreaGaussPoint();
    IntegrationPoint cohesiveCrack3DQuad = new VolumeGaussPoint();
    int integrationOrder = 1;
    Shape feInterpol = new T3();
    sD.set2dIntegrationPointIn3dDomain(triangle, element, 0, representation, cohesiveCrack2DQuad, cohesiveCrack3DQuad, integrationOrder, feInterpol);
    representation.setAnalysisModel(cohesiveCrackAnalysisModel);
    representation.setCm(cohesiveCrackConstitutiveModel);
    PrescribedDegeneration cohesiveCrackIntegrationPoint = new PrescribedDegeneration();
    cohesiveCrackIntegrationPoint.setRepresentation(representation);
    cohesiveCrackIntegrationPoint.setLabel("Element-" + element.getLabel() + "-Crack_IP-" + 1);
    cohesiveCrackIntegrationPoint.setMaterial(mat);
    cohesiveCrackIntegrationPoint.init();
    // Setting of the triangular facet into the mesh free map of this integration point
    cohesiveCrackIntegrationPoint.addMeshFreeValue("DG_TRIANGULAR_FACET", triangle);
    Boolean b = false;
    cohesiveCrackIntegrationPoint.addMeshFreeValue("IS_TRACTION_FREE", b); 
    crackIntegrationPoints.add(cohesiveCrackIntegrationPoint);
    
    StringBuilder content = new StringBuilder();
    content.append("CRACK_SURFACE_IPs_OF_ELEMENT-").append("E1").append("-Step-").append("1").append("-loop-").append("1");
    String crackSurfaceIPsKey = new String(content.toString());
    ((GFemElement) element).addCohesiveCrackSurfaceIntegrationPoints(crackSurfaceIPsKey, crackIntegrationPoints);

    GFemPhysicallyNonLinearForCohesiveCrackSurface pD = new GFemPhysicallyNonLinearForCohesiveCrackSurface();
    Degeneration dg = crackIntegrationPoints.get(0);
    //vector_u the crack opening vector at a integration point in crack surface
    IVector vector_u = new IVector(3);
    vector_u.setElement(0, 0.0);
    vector_u.setElement(1, 0.01);
    vector_u.setElement(2, 0.0);
    //vector_n_d the vector normal to the crack surface
    IVector vector_n_d = triangle.getNormalVector();
    IVector vector = pD.getGlobalCohesiveForcesVector(vector_u, vector_n_d, dg);
    System.out.println("The global cohesive forces vector is " + vector.toString());
    IVector cohesiveF = null;
    try {
      cohesiveF = pD.getCohesiveFforTesting(element, vector_u);
    } catch (Exception e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
    }
    System.out.println("The final cohesive force vector is " + cohesiveF.toString());
    System.out.println("The sum of cohesive force vector is " + cohesiveF.sum());
    System.out.println("The integral area is " + triangle.getMyArea());
  }
  
  private static void testGetMatrixConditionNumberJeigen() {
    System.out.println();
    IMatrix matrixA = new IMatrix(2,2);
    matrixA.setElement(0, 0, 2.0);
    matrixA.setElement(0, 1, 1.0);
    matrixA.setElement(1, 0, 1.0);
    matrixA.setElement(1, 1, 2.0);
    double cnA = matrixA.getMatrixConditionNumberJeigen();
    System.out.println("matrix A is " + matrixA.toString());
    System.out.println("The condition number of matrix A is " + cnA);
    System.out.println("=============================================================================");
    System.out.println();
    
    IMatrix matrixB = new IMatrix(2,2);
    matrixB.setElement(0, 0, 1.000001);
    matrixB.setElement(0, 1, 2.0);
    matrixB.setElement(1, 0, 1.0);
    matrixB.setElement(1, 1, 2.000001);
    double cnB = matrixB.getMatrixConditionNumberJeigen();
    System.out.println("matrix B is " + matrixB.toString());
    System.out.println("The condition number of matrix B is " + cnB);
    System.out.println("=============================================================================");
    System.out.println();
    
    IMatrix matrixC = new IMatrix(2,2);
    matrixC.setElement(0, 0, 4.1);
    matrixC.setElement(0, 1, 2.8);
    matrixC.setElement(1, 0, 9.7);
    matrixC.setElement(1, 1, 6.6);
    double cnC = matrixC.getMatrixConditionNumberJeigen();
    System.out.println("matrix C is " + matrixC.toString());
    System.out.println("The reference condition number of matrix C is 1.623E3");
    System.out.println("The computed condition number of matrix C is " + cnC);
    System.out.println("=============================================================================");
    System.out.println();
    
    IMatrix matrixD = new IMatrix(2,2);
    matrixD.setElement(0, 0, 1);
    matrixD.setElement(0, 1, 2);
    matrixD.setElement(1, 0, 3);
    matrixD.setElement(1, 1, 4);
    IMatrix matrixDscaled = matrixD.getScaledMatrix();
    double cnD = matrixD.getMatrixConditionNumberJeigen();
    double cnDn = matrixDscaled.getMatrixConditionNumberJeigen();
    System.out.println("Matrix D is " + matrixD.toString());
    System.out.println("Scaled matrix D is " + matrixDscaled.toString());
    System.out.println("The condition number of matrix D is " + cnD);
    System.out.println("The condition number of scaled matrix D is " + cnDn);
    System.out.println("=============================================================================");
    System.out.println();
    
    IMatrix matrixE = new IMatrix(4,4);
    matrixE.setElement(0, 0, 1.0000);
    matrixE.setElement(0, 1, 0.5000);
    matrixE.setElement(0, 2, 0.3333);
    matrixE.setElement(0, 3, 0.2500);
    
    matrixE.setElement(1, 0, 0.5000);
    matrixE.setElement(1, 1, 1.0000);
    matrixE.setElement(1, 2, 0.6667);
    matrixE.setElement(1, 3, 0.5000);
    
    matrixE.setElement(2, 0, 0.3333);
    matrixE.setElement(2, 1, 0.6667);
    matrixE.setElement(2, 2, 1.0000);
    matrixE.setElement(2, 3, 0.7500);
    
    matrixE.setElement(3, 0, 0.2500);
    matrixE.setElement(3, 1, 0.5000);
    matrixE.setElement(3, 2, 0.7500);
    matrixE.setElement(3, 3, 1.0000);
    
    IMatrix matrixEscaled = matrixE.getScaledMatrix();
    double cnE = matrixE.getMatrixConditionNumberJeigen();
    double cnEn = matrixE.getMatrixScaledConditionNumberJeigen();
    System.out.println("Matrix E is " + matrixE.toString());
    System.out.println("Scaled matrix E is " + matrixEscaled.toString());
    System.out.println("The condition number of matrix E is " + cnE);
    System.out.println("The condition number of scaled matrix E is " + cnEn);
    System.out.println("=============================================================================");
    System.out.println();
  }

  /**
   * The main method of this class.
   * @param args the arguments
   */
  public static void main(String[] args) {
    // TODO Auto-generated method stub
    
    //testWriteTipNormalVectorsToVtkFile();

    //testIsInsideTetrahedron();
    
    //testPointLiesInsideMe();
    
    //testPointLiesInsideMeOnPlane();
    
    //testPolygonSignedArea();
    
    //testSetPointsInAscendingOrder();
    
    //testSetPointsInDescendingOrder();
    
    //testGetSurfacePointsInsideElement();
    
    //testGetCrackTipPointsInsideElement();
    
    //purgeTrianglesAndWriteSurface();
    
    //testGaussPointCoordsLocalToGlobalChildTriangle();
    
    //testInverseMapGaussPointCoordsGlobalToLocalParentTriangle();
    
    //testInverseMapGaussPointCoordsGlobalToLocalParentTetrahedron();
    
    //testGetLineAndPlaneIntersectionPoint();
    
    //testPointIsInsideCuboid();
    
    //testGetNormalAndSlidingPartOfLocalDisplacementJumpVectorForCohesiveLaw();
    
    testGetGlobalCohesiveForcesVector();
    
    //testGetMatrixConditionNumberJeigen();
  }

}
