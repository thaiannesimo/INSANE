/**
 * 
 */

package br.ufmg.dees.insane.model.gfemmodel.discontinuity;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.GFemSolid;
import br.ufmg.dees.insane.geometry.surface3d.Facet;
import br.ufmg.dees.insane.geometry.surface3d.FacetEdge;
import br.ufmg.dees.insane.geometry.surface3d.Surface3d;
import br.ufmg.dees.insane.geometry.surface3d.Vertex;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.element.Tetrahedral;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.femmodel.shape.Tetra4;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.problemdriver.GFemPhysicallyNonLinear;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;

import vtk.vtkNativeLibrary;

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
    Shape shape = new Tetra4();
    ProblemDriver pd = new GFemPhysicallyNonLinear();
    Element element = new Tetrahedral();
    element.setShape(shape);
    element.setMyProblemDriver(pd);
    Element oldElm = element;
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
    final IPoint3d vCoords1 = new IPoint3d(0.0, 0.0, 0.0);
    final IPoint3d vCoords2 = new IPoint3d(1.0, 0.0, 0.0);
    final IPoint3d vCoords3 = new IPoint3d(0.0, 1.0, 0.0);
    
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
    
    double[] point1 = {0.50001, 0.50001, 0.0};
    double[] point2 = {0.4999, 0.4999, 0.0};
    double[] point3 = {0.5, 0.5, 0.0001};
    
    boolean result1 = facet1.pointLiesInsideMe(point1);
    System.out.println("Test1 : The point 1 is inside the facet1 = " + result1); 
    
    boolean result2 = facet1.pointLiesInsideMe(point2);
    System.out.println("Test2 : The point 2 is inside the facet1 = " + result2);
    
    boolean result3 = facet1.pointLiesInsideMe(point3);
    System.out.println("Test3 : The point 3 is inside the facet1 = " + result3);
  }

  /**
   * The main method of this class.
   * @param args the arguments
   */
  public static void main(String[] args) {
    // TODO Auto-generated method stub
    
    //testWriteTipNormalVectorsToVtkFile();

    // testIsInsideTetrahedron();
    
    testPointLiesInsideMe();
  }

}
