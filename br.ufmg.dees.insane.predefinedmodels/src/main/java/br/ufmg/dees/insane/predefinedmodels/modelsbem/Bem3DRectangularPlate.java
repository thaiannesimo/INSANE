package br.ufmg.dees.insane.predefinedmodels.modelsbem;

import br.ufmg.dees.insane.analysismodel.BemSolidElasticity;
import br.ufmg.dees.insane.fundamentalsolution.Kelvin3D;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
import br.ufmg.dees.insane.predefinedmodels.geometry.Geometry;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryCorner;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryEdge;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryLine;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometrySurface;
import br.ufmg.dees.insane.predefinedmodels.loadings.BemLoadings;
import br.ufmg.dees.insane.predefinedmodels.main.Solver;
import br.ufmg.dees.insane.predefinedmodels.meshing.Mesh;
import br.ufmg.dees.insane.predefinedmodels.meshing.Shapes;
import br.ufmg.dees.insane.predefinedmodels.meshingbem.BemMesh;
import br.ufmg.dees.insane.predefinedmodels.meshingbem.BemMesh3D;
import br.ufmg.dees.insane.predefinedmodels.selectors.MaterialSelector;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;

/**
 * Class created to get familiarity with the INSANE-BEM.
 * plate restricted in the middle plane.
 * @author Alisson
 * @version 30jun20
 */
public class Bem3DRectangularPlate extends BemModelInstance {

  private static double w = 1.0;     // parametrization factor
  private static double dE = 100.0;    // elasticity modulus
  private static double dNu = 0.2;    // Poisson ration

  private static Double lengthx = 10.0 * w;     // dimensions
  private static Double lengthy = 10.0 * w;
  private static Double lengthz = 1.0 * w;

  private static Double q = 1.0;      // load

  private static int nunFactorlessElementsX = 5;    // discretization parameters                  
  private static int nunFactorlessElementsY = 5;
  private static int nunFactorlessElementsZ = 1;
  
  @Override
  public void setModelIdentification(BemModel model) {

    model.setLabel(model.getLabel() + "_" + "x" + lengthx.intValue() + "y" 
                                                  + lengthy.intValue() + "z" + lengthz.intValue());

    setFactorLessCode("" + nunFactorlessElementsX + nunFactorlessElementsY 
                                                                         + nunFactorlessElementsZ);
  }
  
  
  @Override
  public void setUpModelParameters(BemModel model) {

    BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();

    pd.setFundamentalSolution(new Kelvin3D());
    model.setGlobalAnalysisModel(new BemSolidElasticity());
    model.setLabel(this.getClass().getSimpleName());
  }
  
  
  @Override
  public boolean setUpMaterialParameters(BemModel model) {

    if (Solver.getMaterial().equals(MaterialSelector.M_LINEAR_ELASTIC_ISOTROPIC)) {
      model.getMaterialsList().get(0).setMaterialValues(Material.ELASTICITY, dE);
      model.getMaterialsList().get(0).setMaterialValues(Material.POISSON, dNu);
      return true;
    }
    return false;
  }
    

  @Override
  public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh,
      Integer discretizationFactor) {

    ArrayList<GeometryCorner> cornersGeometry = new ArrayList<GeometryCorner>();

    GeometryCorner tp1 = new GeometryCorner("tp1", Mesh.BPV_FFF, 
                                                   new IPoint3d(0.0, 0.0, 0.5 * +lengthz));
    GeometryCorner mp1 = new GeometryCorner("mp1", Mesh.BPV_TTT, 
                                                   new IPoint3d(0.0, 0.0, 0.0));    
    GeometryCorner bp1 = new GeometryCorner("bp1", Mesh.BPV_FFF, 
                                                   new IPoint3d(0.0, 0.0, 0.5 * -lengthz));
    GeometryCorner tp2 = new GeometryCorner("tp2", Mesh.BPV_FFF, 
                                                   new IPoint3d(lengthx, 0.0, 0.5 * +lengthz));
    GeometryCorner mp2 = new GeometryCorner("mp2", Mesh.BPV_TTT, 
                                                   new IPoint3d(lengthx, 0.0, 0.0));
    GeometryCorner bp2 = new GeometryCorner("bp2", Mesh.BPV_FFF, 
                                                   new IPoint3d(lengthx, 0.0, 0.5 * -lengthz));
    GeometryCorner tp3 = new GeometryCorner("tp3", Mesh.BPV_FFF, 
                                                   new IPoint3d(lengthx, lengthy, 0.5 * +lengthz));
    GeometryCorner mp3 = new GeometryCorner("mp3", Mesh.BPV_TTT, 
                                                   new IPoint3d(lengthx, lengthy, 0.0));
    GeometryCorner bp3 = new GeometryCorner("bp3", Mesh.BPV_FFF, 
                                                   new IPoint3d(lengthx, lengthy, 0.5 * -lengthz));
    GeometryCorner tp4 = new GeometryCorner("tp4", Mesh.BPV_FFF, 
                                                   new IPoint3d(0.0, lengthy, 0.5 * +lengthz));
    GeometryCorner mp4 = new GeometryCorner("mp4", Mesh.BPV_TTT, 
                                                   new IPoint3d(0.0, lengthy, 0.0));
    GeometryCorner bp4 = new GeometryCorner("bp4", Mesh.BPV_FFF, 
                                                   new IPoint3d(0.0, lengthy, 0.5 * -lengthz));
    cornersGeometry.add(tp1);  cornersGeometry.add(mp1);  cornersGeometry.add(bp1);
    cornersGeometry.add(tp2);  cornersGeometry.add(mp2);  cornersGeometry.add(bp2);
    cornersGeometry.add(tp3);  cornersGeometry.add(mp3);  cornersGeometry.add(bp3);
    cornersGeometry.add(tp4);  cornersGeometry.add(mp4);  cornersGeometry.add(bp4);

    ArrayList<GeometryEdge> edgesGeometry = new ArrayList<GeometryEdge>();
    
    GeometryEdge tedge12 = new GeometryLine("tedge12", Mesh.BPV_FFF, tp1, tp2, 
                                                            nunFactorlessElementsX, Shapes.LINEAR);
    GeometryEdge tedge23 = new GeometryLine("tedge23", Mesh.BPV_FFF, tp2, tp3, 
                                                            nunFactorlessElementsY, Shapes.LINEAR);
    GeometryEdge tedge34 = new GeometryLine("tedge34", Mesh.BPV_FFF, tp3, tp4, 
                                                            nunFactorlessElementsX, Shapes.LINEAR);
    GeometryEdge tedge41 = new GeometryLine("tedge41", Mesh.BPV_FFF, tp4, tp1, 
                                                            nunFactorlessElementsY, Shapes.LINEAR);
    GeometryEdge medge12 = new GeometryLine("medge12", Mesh.BPV_TTT, mp1, mp2, 
                                                            nunFactorlessElementsX, Shapes.LINEAR);
    GeometryEdge medge23 = new GeometryLine("medge23", Mesh.BPV_TTT, mp2, mp3, 
                                                            nunFactorlessElementsY, Shapes.LINEAR);
    GeometryEdge medge34 = new GeometryLine("medge34", Mesh.BPV_TTT, mp3, mp4, 
                                                            nunFactorlessElementsX, Shapes.LINEAR);
    GeometryEdge medge41 = new GeometryLine("medge41", Mesh.BPV_TTT, mp4, mp1, 
                                                            nunFactorlessElementsY, Shapes.LINEAR);
    GeometryEdge bedge12 = new GeometryLine("bedge12", Mesh.BPV_FFF, bp1, bp2, 
                                                            nunFactorlessElementsX, Shapes.LINEAR);
    GeometryEdge bedge23 = new GeometryLine("bedge23", Mesh.BPV_FFF, bp2, bp3, 
                                                            nunFactorlessElementsY, Shapes.LINEAR);
    GeometryEdge bedge34 = new GeometryLine("bedge34", Mesh.BPV_FFF, bp3, bp4, 
                                                            nunFactorlessElementsX, Shapes.LINEAR);
    GeometryEdge bedge41 = new GeometryLine("bedge41", Mesh.BPV_FFF, bp4, bp1, 
                                                            nunFactorlessElementsY, Shapes.LINEAR);
    GeometryEdge sedge1b = new GeometryLine("sedge1b", Mesh.BPV_FFF, bp1, mp1, 
                                                            nunFactorlessElementsZ, Shapes.LINEAR);
    GeometryEdge sedge1t = new GeometryLine("sedge1t", Mesh.BPV_FFF, mp1, tp1, 
                                                            nunFactorlessElementsZ, Shapes.LINEAR);
    GeometryEdge sedge2b = new GeometryLine("sedge2b", Mesh.BPV_FFF, bp2, mp2, 
                                                            nunFactorlessElementsZ, Shapes.LINEAR);
    GeometryEdge sedge2t = new GeometryLine("sedge2t", Mesh.BPV_FFF, mp2, tp2, 
                                                            nunFactorlessElementsZ, Shapes.LINEAR);
    GeometryEdge sedge3b = new GeometryLine("sedge3b", Mesh.BPV_FFF, bp3, mp3, 
                                                            nunFactorlessElementsZ, Shapes.LINEAR);
    GeometryEdge sedge3t = new GeometryLine("sedge3t", Mesh.BPV_FFF, mp3, tp3, 
                                                            nunFactorlessElementsZ, Shapes.LINEAR);
    GeometryEdge sedge4b = new GeometryLine("sedge4b", Mesh.BPV_FFF, bp4, mp4, 
                                                            nunFactorlessElementsZ, Shapes.LINEAR);
    GeometryEdge sedge4t = new GeometryLine("sedge4t", Mesh.BPV_FFF, mp4, tp4, 
                                                            nunFactorlessElementsZ, Shapes.LINEAR);
    edgesGeometry.add(tedge12);    edgesGeometry.add(medge12);    edgesGeometry.add(bedge12);
    edgesGeometry.add(sedge1b);    edgesGeometry.add(sedge1t);
    edgesGeometry.add(tedge23);    edgesGeometry.add(medge23);    edgesGeometry.add(bedge23);
    edgesGeometry.add(sedge2b);    edgesGeometry.add(sedge2t);
    edgesGeometry.add(tedge34);    edgesGeometry.add(medge34);    edgesGeometry.add(bedge34);
    edgesGeometry.add(sedge3b);    edgesGeometry.add(sedge3t);
    edgesGeometry.add(tedge41);    edgesGeometry.add(medge41);    edgesGeometry.add(bedge41);
    edgesGeometry.add(sedge4b);    edgesGeometry.add(sedge4t);

    ArrayList<GeometrySurface> surfaceGeometry = new ArrayList<GeometrySurface>();
    
    GeometrySurface faceAb = new GeometrySurface("faceAb", Mesh.BPV_TTT, bedge12, sedge2b, medge12,
                                                                          sedge1b, +1, +1, -1, -1);
    GeometrySurface faceAt = new GeometrySurface("faceAt", Mesh.BPV_TTT, medge12, sedge2t, tedge12,
                                                                          sedge1t, +1, +1, -1, -1);
    GeometrySurface faceBb = new GeometrySurface("faceBb", Mesh.BPV_TTT, bedge23, sedge3b, medge23, 
                                                                          sedge2b, +1, +1, -1, -1);
    GeometrySurface faceBt = new GeometrySurface("faceBt", Mesh.BPV_TTT, medge23, sedge3t, tedge23, 
                                                                          sedge2t, +1, +1, -1, -1);
    GeometrySurface faceCb = new GeometrySurface("faceCb", Mesh.BPV_TTT, bedge34, sedge4b, medge34,
                                                                          sedge3b, +1, +1, -1, -1);
    GeometrySurface faceCt = new GeometrySurface("faceCt", Mesh.BPV_TTT, medge34, sedge4t, tedge34,
                                                                          sedge3t, +1, +1, -1, -1);
    GeometrySurface faceDb = new GeometrySurface("faceDb", Mesh.BPV_TTT, bedge41, sedge1b, medge41, 
                                                                          sedge4b, +1, +1, -1, -1);
    GeometrySurface faceDt = new GeometrySurface("faceDt", Mesh.BPV_TTT, medge41, sedge1t, tedge41, 
                                                                          sedge4t, +1, +1, -1, -1);

    GeometrySurface tfaceA = new GeometrySurface("tfaceA", Mesh.BPV_FFF, tedge41, tedge12, tedge23,
                                                                          tedge34, +1, +1, +1, +1);
    GeometrySurface bfaceA = new GeometrySurface("bfaceA", Mesh.BPV_FFF, bedge41, bedge34, bedge23,
                                                                          bedge12, -1, -1, -1, -1);
    surfaceGeometry.add(faceAb);      surfaceGeometry.add(faceAt);
    surfaceGeometry.add(faceBb);      surfaceGeometry.add(faceBt);
    surfaceGeometry.add(faceCb);      surfaceGeometry.add(faceCt);
    surfaceGeometry.add(faceDb);      surfaceGeometry.add(faceDt);
    surfaceGeometry.add(tfaceA);      surfaceGeometry.add(bfaceA);

    BemMesh boundaryI = new BemMesh3D(model, discretizationFactor, cornersGeometry, edgesGeometry,
                                                                                  surfaceGeometry);
    bemMesh.add(boundaryI);
  }
    
 
  @Override
  public void setUpLoadings(ArrayList<BemMesh> bemMesh) {

    BemModel model = bemMesh.get(0).getModel();
    ArrayList<GeometrySurface> surfaceGeometry = bemMesh.get(0).getSurfaceGeometry();

    double[] dLoad = new double[] { 0.0, 0.0, -q };
    BemLoadings.applyConstantLoad(dLoad, Geometry.getGeometrySurface("tfaceA", 
                                                                  surfaceGeometry), model);
  }
  
  
} //-------------------------------------------------------    FIM da classe Bem3DRectangularPlate
