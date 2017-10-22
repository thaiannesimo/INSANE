package br.ufmg.dees.insane.model.gfemmodel.discontinuity;

import java.io.File;
import java.util.List;
import java.util.ListIterator;

import org.junit.Test;

import br.ufmg.dees.insane.geometry.surface3d.Facet;
import br.ufmg.dees.insane.geometry.surface3d.Surface3d;
import br.ufmg.dees.insane.geometry.surface3d.Vertex;

public class SurfaceDiscontinuityByGfemTest {

  @Test
  public void testWriteTipNormalVectorsToVtkFile() { 
    /*SurfaceDiscontinuityByGfem sd = new SurfaceDiscontinuityByGfem();
    DiscontinuityGeometryHandler3D geoHand = new DiscontinuityGeometryHandler3D();
    String surfaceFile = "C:\\Users\\Kelson\\Desktop\\Test orthonormal basis vectors\\VTKGEO2D4.vtk";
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
*/  }

}
