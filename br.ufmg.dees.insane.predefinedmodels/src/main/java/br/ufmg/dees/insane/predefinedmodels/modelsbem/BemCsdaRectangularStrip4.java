/*
 * INSANE - Interactive Structural Analysis Environment
 */

package br.ufmg.dees.insane.predefinedmodels.modelsbem;

import br.ufmg.dees.insane.analysismodel.BemPlaneStress;
import br.ufmg.dees.insane.fundamentalsolution.Kelvin2DPlaneStress;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.element.BemElementWithEmbeddedDiscont;
import br.ufmg.dees.insane.model.bemmodel.element.CellWithEmbeddedDiscontinuityGenerationCriteria;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.predefinedmodels.geometry.Geometry;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryCorner;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryEdge;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryLine;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometrySurface;
import br.ufmg.dees.insane.predefinedmodels.loadings.BemLoadings;
import br.ufmg.dees.insane.predefinedmodels.main.SolverPreDefinedModel;
import br.ufmg.dees.insane.predefinedmodels.meshing.LineMeshing;
import br.ufmg.dees.insane.predefinedmodels.meshing.Mesh;
import br.ufmg.dees.insane.predefinedmodels.meshing.Shapes;
import br.ufmg.dees.insane.predefinedmodels.meshing.StrayNodes;
import br.ufmg.dees.insane.predefinedmodels.meshingbem.BemMesh;
import br.ufmg.dees.insane.predefinedmodels.meshingbem.BemMesh2D;
import br.ufmg.dees.insane.predefinedmodels.modelsbem.BemRectangularStrip1.RectangularStripLoads;
import br.ufmg.dees.insane.predefinedmodels.selectors.IterativeStrategySelector;
import br.ufmg.dees.insane.predefinedmodels.selectors.MaterialSelector;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;

/** A class to represent a rectangular strip under traction and a cell with embedded discontinuity. */
public class BemCsdaRectangularStrip4 extends BemModelInstance {    

  private static double a = 1.0;

  private static double dE = 10.0 * a;   // 100.0 * a
  private static double dNu = 0.2;
    
  private static double ft = 2.0;   // 1.0
  private static double gf = 0.1;    // 0.02
  private static double chLength = 40.0;   // 400.0

  private static Double length = 10.0 * a;   // 1.0 * a
  private static Double height = 10.0 * a;   // 1.0 * a

  private static int nunFactorlessElementsL = 2;
  private static int nunFactorlessElementsH = 2;

  private static double q = 1.0 * a;

  private static double[] matVonParams0 = new double[] { 0.5 * a, -0.10 * dE };
  private static double[] matVonParams1 = new double[] { 0.5 * a, -0.09 * dE };

  private static double[] matMazParams0 = new double[] { 0.00011, 0.99, 1500.0 };
  private static double[] matMazParams1 = new double[] { 0.00008, 0.99, 1500.0 };
    
  private static double[] matSimoJuParams = new double[] { ft / Math.sqrt(dE), 1.0, chLength * ft / (gf * Math.sqrt(dE))};

  private static Double[] dispCtrlParameters = new Double[] { 2., 1., +0.1 * a };

  private static RectangularStripLoads load = RectangularStripLoads.UNIFORM_TRACTION_I;

    @Override
  public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh, Integer discretizationFactor) {

    // Instantiating geometry corners:

    ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();
    GeometryCorner ca = new GeometryCorner("a", Mesh.BPV_TT, new IPoint3d(0.0 * length, 0.0 * height));
    cornersGeometryI.add(ca);
    GeometryCorner cb = new GeometryCorner("b", Mesh.BPV_FT, new IPoint3d(1.0 * length, 0.0 * height));
    cornersGeometryI.add(cb);
    GeometryCorner cc = new GeometryCorner("c", Mesh.BPV_FF, new IPoint3d(1.0 * length, 1.0 * height));
    cornersGeometryI.add(cc);
    GeometryCorner cd = new GeometryCorner("d", Mesh.BPV_TF, new IPoint3d(0.0 * length, 1.0 * height));
    cornersGeometryI.add(cd);

    // Instantiating geometry edges:

    ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();

    GeometryEdge eda = new GeometryLine("edgeDA", Mesh.BPV_TF, cd, ca, nunFactorlessElementsL, Shapes.LINEAR);
    edgesGeometryI.add(eda);
    GeometryEdge eab = new GeometryLine("edgeAB", Mesh.BPV_FT, ca, cb, nunFactorlessElementsL, Shapes.LINEAR);
    edgesGeometryI.add(eab);
    GeometryEdge ebc = new GeometryLine("edgeBC", Mesh.BPV_FF, cb, cc, nunFactorlessElementsH, Shapes.LINEAR);
    edgesGeometryI.add(ebc);
    GeometryEdge ecd = new GeometryLine("edgeCD", Mesh.BPV_FF, cc, cd, nunFactorlessElementsH, Shapes.LINEAR);
    edgesGeometryI.add(ecd);

    // Instantiating geometry surfaces:

    ArrayList<GeometrySurface> surfacesGeometryI = new ArrayList<GeometrySurface>();
    GeometrySurface surface = new GeometrySurface("iSurfaceABCD", eab, ebc, ecd, eda, +1, +1, +1, +1);
    surfacesGeometryI.add(surface);

    // Instantiating geometry to mesh:

    BemMesh toMeshI = new BemMesh2D(model, discretizationFactor, cornersGeometryI, edgesGeometryI, surfacesGeometryI);
    bemMesh.add(toMeshI);

    }

    @Override
    public void setParticularBoundaryConditions(ArrayList<BemMesh> mesh) {
    }

    @Override
    public void setUpInternalControlNodesForTests(BemModel model) {

    }

//  @Override
//  public void setModelParticularBoundaryDiscontinuity(ArrayList<BemMesh> bemMesh) {
//
//  }
  @Override
  public void setModelParticularBoundaryDiscontinuity(ArrayList<BemMesh> bemMesh) {

    ArrayList<GeometryEdge> edgesGeometryI = bemMesh.get(0).getEdgesGeometry();
    double lambda = SolverPreDefinedModel.getBoundaryLambda();
    
    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeAB", edgesGeometryI), 1., SolverPreDefinedModel.getBoundaryLambda(), SolverPreDefinedModel.getBoundaryLambda());
    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeBC", edgesGeometryI), SolverPreDefinedModel.getBoundaryLambda());
    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeCD", edgesGeometryI), SolverPreDefinedModel.getBoundaryLambda());
    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeDA", edgesGeometryI), SolverPreDefinedModel.getBoundaryLambda(), SolverPreDefinedModel.getBoundaryLambda(), 1.);

//    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeAB", edgesGeometryI), 1.0, 1.0, lambda);
//    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeBC", edgesGeometryI), SolverPreDefinedModel.getBoundaryLambda());
//    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeCD", edgesGeometryI), lambda, 1., 1.);
//    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeDA", edgesGeometryI), 1.);

  }

  @Override
  public void setUpLoadings(ArrayList<BemMesh> mesh) {

    BemModel model = mesh.get(0).getModel();

    switch (load) {

      case UNIFORM_TRACTION_I:

        double[] load1 = new double[] { q, 0.0 };
        BemLoadings.applyConstantLoad(load1, Geometry.getGeometryEdge("edgeBC", 
            mesh.get(0).getEdgesGeometry()), model);

        break;

      case UNIFORM_TRACTION_III:

        double[] load2 = new double[] { q, 2 * q, 0.0 };
        BemLoadings.applyConstantLoadOnDomain(load2, model, 
            BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD);

        break;

      default:
        System.out.print("\n Could not apply load. \n\n");
        throw new UnsupportedOperationException();
    }

  }

  @Override
  public void setDifferentMaterialOnNodesDgn(BemModel model) {

  }

  @Override
  public void activateParticularCells(BemModel model) {

    double tol = a * 0.001;

    double x1 = 0.0 - tol;
    double x2 = length + tol;
    double y1 = 0.0 - tol;
    double y2 = 0.0 + tol;
    
    for (int i = 0; i < model.getElementsList().size(); i++) {

      BemElement elem = (BemElement) model.getElementsList().get(i);

      if (elem.isInternal()) {                                                      //@ if (elem.isInternal() && !elem.isActive()) {

        int count = 0;
        int lastInc = 0;

        for (int j = 0; j < elem.getIncidence().size(); j++) {
          IPoint3d pt = elem.getIncidence().get(j).getNode().getPoint();
          if (pt.getX() > x1 && pt.getX() < x2 && pt.getY() > y1 && pt.getY() < y2) {
            count++;
            lastInc = j;
          }
        }

        if (count > 1) {

          elem.setActive(true);
          for (int j = 0; j < elem.getIncidence().size(); j++) {
            ((BemNode) elem.getIncidence().get(j).getNode()).setActive(true);
          }

          if (elem instanceof BemElementWithEmbeddedDiscont) {
            ArrayList<ElementNode> initDiscontEdge = new ArrayList<ElementNode>();   //@ alteração em relação às classes de referencia:
            if (lastInc == elem.getIncidence().size()) {                             //@  if (lastInc == 0) {
              initDiscontEdge.add(elem.getIncidence().get(lastInc));                 //@  initDiscontEdge.add(elem.getIncidence().get(elem.getIncidence().size() - 1));
              lastInc = 0;
            } else {
              initDiscontEdge.add(elem.getIncidence().get(lastInc - 1));
            }
            initDiscontEdge.add(elem.getIncidence().get(lastInc));
            ((BemElementWithEmbeddedDiscont) elem).setGeomIncOfDiscontInitialEdge(initDiscontEdge);
            ((BemElementWithEmbeddedDiscont) elem).setInitDiscontPos(0.5);
          }

        }

      }

    }  //@ end for (i): each element of model
    
  }

  
  @Override
  public void setModelIdentification(BemModel model) {

    model.setLabel(model.getLabel() + "_" + "b" + length.intValue() + "h" + height.intValue());
    setFactorLessCode("" + nunFactorlessElementsL + nunFactorlessElementsH);

  }

  @Override
  public void setUpModelParameters(BemModel model) {

    ((BemProblemDriver) model.getProblemDriver()).setFundamentalSolution(new Kelvin2DPlaneStress());
    model.setGlobalAnalysisModel(new BemPlaneStress());
    model.setLabel(this.getClass().getSimpleName());
    model.setCellGenCrit(new CellWithEmbeddedDiscontinuityGenerationCriteria());          //@  added for CSDA 19nov

  }

  @Override
  public boolean setUpMaterialParameters(BemModel model) {

    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_LINEAR_ELASTIC_ISOTROPIC)) {
      MaterialSelector.setLinearElastic(model, 0, dE, dNu);
      return true;
    }
    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_ELASTOPLASTIC_VON_MISES)) {
      MaterialSelector.setLinearVonMises(model, 0, dE, dNu, matVonParams0);
      MaterialSelector.setLinearVonMises(model, 1, dE, dNu, matVonParams1);
      return true;
    }
    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_MAZARS_LEMAITRE)) {
      MaterialSelector.setExponentialMazarsLemaitre(model, 0, dE, dNu, matMazParams0);
      MaterialSelector.setExponentialMazarsLemaitre(model, 1, dE, dNu, matMazParams1);
      return true;
    }
    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_MAZARS)) {
      MaterialSelector.setMazars(model, 0, dE, dNu, new double[] { 0.0001, 0.95, 10000.0, 1.0, 3000.0 });
      return true;
    }
    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_SIMO_JU) 
        || SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_OLIVER)) {
      MaterialSelector.setExponentialSimoJu(model, 0, dE, dNu, matSimoJuParams);
      return true;
    }
    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_CARREIRA_CHU_BOONE_INGRAFFEA)) {
      MaterialSelector.setCarreiaIngraffea(model, 0, dE, dNu, new double[] { 0.00002, 0.05, 0.05, 20.0, 2.0, 0.0, 0.02 });
      return true;
    }
    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_SIMO_JU_WITH_STRONG_DISCONT) 
        || SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_OLIVER_WITH_STRONG_DISCONT)) {
      // params[0] = Gf, params[1] = ro, params[2] = k, params[3] = beta.
      // If sd = true, strong discontinuity regime directly begins after the elastic regime and no bifurcation analysis is performed.
      boolean sd = true;
      double[] param = new double[] {gf, (ft / Math.sqrt(dE)), 0.01, 0.9};
      MaterialSelector.setExponentialForCsdaSimoJu(model, 0, dE, dNu, param, sd);
      return true;
    }

    return false;

  }

  @Override
  public boolean setIterativeStrategyParameters(StaticEquilibriumPath solution) {

    if (SolverPreDefinedModel.getIterativeStrategy().equals(IterativeStrategySelector.DISPLACEMENT_CONTROL)) {
      IterativeStrategySelector.setUpDisplacementControlIterativeStrategy(solution, dispCtrlParameters);
      return true;
    }
    if (SolverPreDefinedModel.getIterativeStrategy().equals(IterativeStrategySelector.STRAIN_CONTROL)) {
      double strainTotalFactor = 0.001;
      String nodeControl = "8E16";
      IVector vectorC = new IVector(new double[] { 1.0, 0.0, 0.0 });
      IterativeStrategySelector.setUpStrainControlIterativeStrategy(strainTotalFactor, nodeControl, vectorC, solution);
      return true;
    }

    if (SolverPreDefinedModel.getIterativeStrategy().equals(IterativeStrategySelector.GENERALIZED_DISPLACEMENT_CONTROL)) {
      double loadFactor = 19.1 * a; // 19.13425
      IterativeStrategySelector.setUplIterativeStrategy(loadFactor, solution);
      return true;
    }
    if (SolverPreDefinedModel.getIterativeStrategy().equals(IterativeStrategySelector.CYLINDRICAL_ARC_LENGTH_CONTROL)) {
      double loadFactor = 0.0217 * a;
      IterativeStrategySelector.setUplIterativeStrategy(loadFactor, solution);
      return true;
    }
    if (SolverPreDefinedModel.getIterativeStrategy().equals(IterativeStrategySelector.INITIAL_ORTHOGONAL_ARC_LENGTH_CONTROL)) {
      double loadFactor = 0.0188 * a;
      IterativeStrategySelector.setUplIterativeStrategy(loadFactor, solution);
      return true;
    }

    return false;

  }

 
}
