package br.ufmg.dees.insane.predefinedmodels.modelsbem;

import java.util.ArrayList;

import br.ufmg.dees.insane.analysismodel.BemPlaneStrain;
import br.ufmg.dees.insane.analysismodel.BemPlaneStress;
import br.ufmg.dees.insane.fundamentalsolution.Kelvin2DPlaneStrain;
import br.ufmg.dees.insane.fundamentalsolution.Kelvin2DPlaneStress;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.element.Cell2DGeneration;
import br.ufmg.dees.insane.model.bemmodel.element.TriangularCell2DGeneration;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
import br.ufmg.dees.insane.predefinedmodels.geometry.Geometry;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryCircle;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryCorner;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryEdge;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryLine;
import br.ufmg.dees.insane.predefinedmodels.loadings.BemLoadings;
import br.ufmg.dees.insane.predefinedmodels.main.Solver;
import br.ufmg.dees.insane.predefinedmodels.meshing.LineMeshing;
import br.ufmg.dees.insane.predefinedmodels.meshing.Mesh;
import br.ufmg.dees.insane.predefinedmodels.meshing.Shapes;
import br.ufmg.dees.insane.predefinedmodels.meshing.StrayNodes;
import br.ufmg.dees.insane.predefinedmodels.meshingbem.BemMesh;
import br.ufmg.dees.insane.predefinedmodels.meshingbem.BemMesh2D;
import br.ufmg.dees.insane.predefinedmodels.selectors.IterativeStrategySelector;
import br.ufmg.dees.insane.predefinedmodels.selectors.MaterialSelector;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

public class BemCircularNotchedSpecimenDoubleSymmetry extends BemModelInstance{
  
  private static double a = 1.0;

  private static double dE = 210000.0;
  private static double dNu = 0.3;
  
  private static Double radius = 0.8;
  private static Double x1 = 4.5;
  private static Double x2 = 4.5;
  private static Double y1 = 18.0;
  
  private static double[] matVonParams0 = new double[] { 770, +0.000001 * dE };
  
  private static int numberElementsQuarterCircle = 10;
  private static int numberElementsBase = 12;
  private static int numberElementsHalfHeightRight = 12;
  private static int numberElementsHeightLeft = 12;
  private static int numberElementsMiniBase = 15;
  private static int numberElementsMicroBase = 15;
  
  @Override
  public void setModelIdentification(BemModel model) {

    model.setLabel(model.getLabel() + "_____" + "b" + x1.intValue() + "h" + y1.intValue() + "r" + getRadius().intValue());

    setFactorLessCode("" + numberElementsQuarterCircle + numberElementsBase + numberElementsHalfHeightRight + numberElementsHalfHeightRight + "Beta = ");

  }
  
  
  public void setUpModelParameters(BemModel model) {

    BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
    pd.setFundamentalSolution(new Kelvin2DPlaneStrain());
    model.setGlobalAnalysisModel(new BemPlaneStrain());
    model.setCellGenCrit(new TriangularCell2DGeneration(1.0));

    model.setLabel(this.getClass().getSimpleName());

  }
  
  @Override
  public boolean setUpMaterialParameters(BemModel model) {

    if (Solver.getMaterial().equals(MaterialSelector.M_LINEAR_ELASTIC_ISOTROPIC)) {
      model.getMaterialsList().get(0).setMaterialValues(Material.ELASTICITY, dE);
      model.getMaterialsList().get(0).setMaterialValues(Material.POISSON, dNu);
      return true;
    }

    if (Solver.getMaterial().equals(MaterialSelector.M_ELASTOPLASTIC_VON_MISES)) {
      MaterialSelector.setLinearVonMises(model, 0, dE, dNu, matVonParams0);
      return true;
    }

    return false;

  }
  
  @Override
  public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh, Integer discretizationFactor) {
    
    Integer sizeFactor = getSizeFactor();
    
    // ------------------------------------

    ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();
    
    GeometryCorner a = new GeometryCorner("a", Mesh.BPV_FF, new IPoint3d( 0.0            , getRadius() * 1));
    GeometryCorner b = new GeometryCorner("b", Mesh.BPV_FF, new IPoint3d( x1 * sizeFactor, getRadius() * 1));
    GeometryCorner c = new GeometryCorner("c", Mesh.BPV_FF, new IPoint3d( x1 * sizeFactor, y1 * sizeFactor));
    GeometryCorner d = new GeometryCorner("d", Mesh.BPV_TF, new IPoint3d(-x2 * sizeFactor, y1 * sizeFactor));
    GeometryCorner e = new GeometryCorner("e", Mesh.BPV_TT, new IPoint3d(-x2 * sizeFactor, -0.0));
    
    GeometryCorner f = new GeometryCorner("f", Mesh.BPV_FT, new IPoint3d(-getRadius() * 1, 0));
//    GeometryCorner g = new GeometryCorner("g", Mesh.BPV_FF, new IPoint3d( x1 * sizeFactor, -y1 * sizeFactor));
//    GeometryCorner h = new GeometryCorner("h", Mesh.BPV_FF, new IPoint3d( x1 * sizeFactor, -1 * getRadius() * 1));
//    GeometryCorner i = new GeometryCorner("i", Mesh.BPV_FF, new IPoint3d( 0.0            , -getRadius() * 1));
    
    cornersGeometryI.add(a);
    cornersGeometryI.add(b);
    cornersGeometryI.add(c);
    cornersGeometryI.add(d);
    cornersGeometryI.add(e);
    cornersGeometryI.add(f);
//    cornersGeometryI.add(g);
//    cornersGeometryI.add(h);
//    cornersGeometryI.add(i);
    
    ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();

    IPoint3d center = new IPoint3d(0.0, 0.0);
    
    edgesGeometryI.add(new GeometryLine("A", Mesh.BPV_FF, a, b, numberElementsMiniBase * sizeFactor, Shapes.LINEAR));
    edgesGeometryI.add(new GeometryLine("B", Mesh.BPV_FF, b, c, numberElementsHalfHeightRight * sizeFactor, Shapes.LINEAR));
    edgesGeometryI.add(new GeometryLine("C", Mesh.BPV_FF, c, d, numberElementsBase * sizeFactor, Shapes.LINEAR));
    edgesGeometryI.add(new GeometryLine("D", Mesh.BPV_TF, d, e, numberElementsHeightLeft * sizeFactor, Shapes.LINEAR));
    edgesGeometryI.add(new GeometryLine("E", Mesh.BPV_FT, e, f, numberElementsMicroBase * sizeFactor, Shapes.LINEAR));
//    edgesGeometryI.add(new GeometryLine("F", Mesh.BPV_FF, f, g, numberElementsBase * sizeFactor, Shapes.LINEAR));
//    edgesGeometryI.add(new GeometryLine("G", Mesh.BPV_FF, g, h, numberElementsHalfHeightRight * sizeFactor, Shapes.LINEAR));
//    edgesGeometryI.add(new GeometryLine("H", Mesh.BPV_FF, h, i, numberElementsMiniBase * sizeFactor, Shapes.LINEAR));
    edgesGeometryI.add(new GeometryCircle("F", Mesh.BPV_FF, f, a, -1 * getRadius(), center, 0, -Math.PI / 2.0, numberElementsQuarterCircle, Shapes.QUADRATIC));
    
    
    BemMesh boundaryI = new BemMesh2D(model, discretizationFactor, cornersGeometryI, edgesGeometryI);

    // ------------------------------------

    bemMesh.add(boundaryI);
  }
  
  
  @Override
  public void setUpLoadings(ArrayList<BemMesh> bemMesh) {

    BemModel model = bemMesh.get(0).getModel();
    ArrayList<GeometryEdge> boundaryGeometry = bemMesh.get(0).getEdgesGeometry();

    // ------------------------------------

    double[] dLoad1 = new double[] { 0.0,  385.0 };
    BemLoadings.applyConstantLoad(dLoad1, Geometry.getGeometryEdge("C", boundaryGeometry), model);

//    double[] dLoad2 = new double[] { 0.0, -385.0 };
//    BemLoadings.applyConstantLoad(dLoad2, Geometry.getGeometryEdge("F", boundaryGeometry), model);

    // ------------------------------------

  }
  
  //Não sei pra que serve
  @Override
  public void setUpInternalControlNodesForTests(BemModel model) {

    ArrayList<GeometryEdge> internalNodesGeometricElements = new ArrayList<GeometryEdge>();

    IPoint3d a = new IPoint3d(-1 * getRadius(), 0.0);
    IPoint3d b = new IPoint3d(-1 * x1, 0.0);

    double alpha = Math.PI / 4.0;
    IPoint3d r = new IPoint3d(-1 * getRadius() * Math.cos(alpha), getRadius() * Math.sin(alpha));
    IPoint3d s = new IPoint3d(-1 * 1.5 * getRadius() * Math.cos(alpha), 1.5 * getRadius() * Math.sin(alpha));

    internalNodesGeometricElements.add(new GeometryLine("K", a, b));
    internalNodesGeometricElements.add(new GeometryLine("T", r, s));

    StrayNodes.meshGeometricElementsForInternalControlPoints(3, 10, model, internalNodesGeometricElements);

  }
  
//Não sei pra que serve
  @Override
  public void setModelParticularBoundaryDiscontinuity(ArrayList<BemMesh> boundaryMesh) {

    ArrayList<GeometryEdge> edgesGeometryI = boundaryMesh.get(0).getEdgesGeometry();

    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("C", edgesGeometryI), 1.0, Solver.getBoundaryLambda(), 1.0);
    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("E", edgesGeometryI), 1.0, Solver.getBoundaryLambda(), 1.0);

  }

  @Override
  public void setParticularBoundaryConditions(ArrayList<BemMesh> boundaryMesh) {

    BemMesh boundaryI = boundaryMesh.get(0);
    BemModel model = boundaryI.getModel();
    Integer sizeFactor = getSizeFactor();

    IPoint3d p = new IPoint3d(-1 * x1 * sizeFactor, 0.0);
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, p, Mesh.BPV_TT);

  }
  
  @Override
  public boolean setIterativeStrategyParameters(StaticEquilibriumPath solution) {

    if (Solver.getIterativeStrategy().equals(IterativeStrategySelector.DISPLACEMENT_CONTROL)) {
      double dispTotalFactor = 47.70441488582542;
      String nodeControl = "4";
      int directionControl = 2;
      IterativeStrategySelector.setUpDisplacementControlIterativeStrategy(dispTotalFactor, nodeControl, directionControl, solution);
      return true;
    }

    return false;
  }

  @Override
  public boolean setIterativeStrategyElasticJumpStartParameters(StaticEquilibriumPath solution) {

    if (Solver.getIterativeStrategy().equals(IterativeStrategySelector.LOAD_CONTROL)) {
      double elasticLoadFactor = 0.45;
      IterativeStrategySelector.setUpJumpStartValue(elasticLoadFactor, solution);
      return true;
    }

    return false;
  }
  
  
  /**
   * Returns the radius.
   * @return the radius
   **/
  public static Double getRadius() {
    return radius;
  }

  /**
   * @param radius the radius to set.
   **/
  public static void setRadius(Double radius) {
   BemCircularNotchedSpecimenDoubleSymmetry.radius = radius;
  }
}
