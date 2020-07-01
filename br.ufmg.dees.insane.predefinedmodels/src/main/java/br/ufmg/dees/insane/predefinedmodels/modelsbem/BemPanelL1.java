/*
 * INSANE - Interactive Structural Analysis Environment
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
 */

package br.ufmg.dees.insane.predefinedmodels.modelsbem;

import br.ufmg.dees.insane.analysismodel.BemPlaneStress;
import br.ufmg.dees.insane.fundamentalsolution.Kelvin2DPlaneStress;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.element.BemElementWithEmbeddedDiscont;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.predefinedmodels.geometry.Geometry;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryCorner;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryEdge;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryLine;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometrySurface;
import br.ufmg.dees.insane.predefinedmodels.loadings.BemLoadings;
import br.ufmg.dees.insane.predefinedmodels.main.Solver;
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

/**
 * Classe criada para familiarização com entrada de dados do INSANE-BEM.
 * Painel em forma de L, com dimensões quadradas.
 * @author Alisson
 * @version 30jun20
 */
public class BemPanelL1 extends BemModelInstance {

  private static double a = 1.0;

  private static double dE = 50000.0 * a;      //@ parâmetros elásticos
  private static double dNu = 0.2;

  private static Double horizontal = 2.0 * a;   //@ tamanho do painel
  private static Double vertical = 2.0 * a;

  private static int nunFactorlessElementsH = 4;
  private static int nunFactorlessElementsV = 4;

  private static double q = 10.0 * a;

  private static double[] matVonParams0 = new double[] { 0.5 * a, -0.10 * dE };
  private static double[] matVonParams1 = new double[] { 0.5 * a, -0.09 * dE };
  private static double[] matMazParams0 = new double[] { 0.00011, 0.99, 1500.0 };
  private static double[] matMazParams1 = new double[] { 0.00008, 0.99, 1500.0 };

  private static Double[] dispCtrlParameters = new Double[] { 2., 1., +0.001 * a };

//  private static String[] particElem = new String[] { "E5" };

//  private static int[][] initDiscontElemEdges = new int[][] { { 0, 1 } };

//  private static double[] initDiscontPositions = new double[] { 0.5 };

//@ excluir...private static RectangularStripLoads load = RectangularStripLoads.UNIFORM_TRACTION_I;

  
// ------------------------------------------------------------------------------------------------
// ------------------------------------------------------------------------------------------------

  @Override
  public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh,
        Integer discretizationFactor) {

  // Instantiating geometry corners:
    ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();
    GeometryCorner a = new GeometryCorner("a", Mesh.BPV_TT, new IPoint3d(1.0 * horizontal, 0.0 * vertical));
    cornersGeometryI.add(a);
    GeometryCorner b = new GeometryCorner("b", Mesh.BPV_FT, new IPoint3d(2.0 * horizontal, 0.0 * vertical));
    cornersGeometryI.add(b);
    GeometryCorner c = new GeometryCorner("c", Mesh.BPV_FF, new IPoint3d(2.0 * horizontal, 2.0 * vertical));
    cornersGeometryI.add(c);
    GeometryCorner d = new GeometryCorner("d", Mesh.BPV_FF, new IPoint3d(0.0 * horizontal, 2.0 * vertical));
    cornersGeometryI.add(d);
    GeometryCorner e = new GeometryCorner("e", Mesh.BPV_FF, new IPoint3d(0.0 * horizontal, 1.0 * vertical));
    cornersGeometryI.add(e);
    GeometryCorner f = new GeometryCorner("f", Mesh.BPV_FF, new IPoint3d(1.0 * horizontal, 1.0 * vertical));
    cornersGeometryI.add(f);
      
  // Instantiating geometry edges:
    ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();
    GeometryEdge edgeAB = new GeometryLine("edgeAB", Mesh.BPV_FT, a, b, nunFactorlessElementsH, Shapes.LINEAR);
    edgesGeometryI.add(edgeAB);
    GeometryEdge edgeBC = new GeometryLine("edgeBC", Mesh.BPV_FF, b, c, 2*nunFactorlessElementsV, Shapes.LINEAR);
    edgesGeometryI.add(edgeBC);
    GeometryEdge edgeCD = new GeometryLine("edgeCD", Mesh.BPV_FF, c, d, 2*nunFactorlessElementsH, Shapes.LINEAR);
    edgesGeometryI.add(edgeCD);
    GeometryEdge edgeDE = new GeometryLine("edgeDE", Mesh.BPV_FF, d, e, nunFactorlessElementsV, Shapes.LINEAR);
    edgesGeometryI.add(edgeDE);
    GeometryEdge edgeEF = new GeometryLine("edgeEF", Mesh.BPV_FF, e, f, nunFactorlessElementsH, Shapes.LINEAR);
    edgesGeometryI.add(edgeEF);
    GeometryEdge edgeFA = new GeometryLine("edgeFA", Mesh.BPV_FF, f, a, nunFactorlessElementsV, Shapes.LINEAR);
    edgesGeometryI.add(edgeFA);
    GeometryEdge edgeCF = new GeometryLine("edgeCF", c, f, 1, Shapes.LINEAR);
    edgesGeometryI.add(edgeCF);

  // Instantiating geometry surfaces:      
    ArrayList<GeometrySurface> surfacesGeometryI = new ArrayList<GeometrySurface>();
    GeometrySurface iSurfaceABCF = new GeometrySurface("iSurfaceABCF", edgeAB, edgeBC, edgeCF,
                                                                           edgeFA, +1, +1, +1, +1);
    surfacesGeometryI.add(iSurfaceABCF);
    
//    GeometrySurface iSurfaceCDEF = new GeometrySurface("iSurfaceCDEF", edgeCD, edgeDE, edgeEF,
//        edgeCF, +1, +1, +1, -1);
//    surfacesGeometryI.add(iSurfaceCDEF);
    
  // Instantiating geometry to mesh:
    BemMesh toMeshI = new BemMesh2D(model, discretizationFactor, cornersGeometryI, edgesGeometryI, surfacesGeometryI);
    bemMesh.add(toMeshI);

    }  //-----------------------------------FIM  setUpGeometryAndDiscretizationParameters

    @Override
  public void setParticularBoundaryConditions(ArrayList<BemMesh> mesh) {
    }

    @Override
  public void setUpInternalControlNodesForTests(BemModel model) {

      // Should not be altered. Begin ----------------

      ArrayList<GeometryEdge> internalNodesGeometricElements = new ArrayList<GeometryEdge>();

      IPoint3d al = new IPoint3d(0.0 * horizontal, 0.5 * vertical);
      IPoint3d bm = new IPoint3d(0.5 * horizontal, 0.5 * vertical);
      IPoint3d ar = new IPoint3d(1.0 * horizontal, 0.5 * vertical);

      IPoint3d rd = new IPoint3d(0.5 * horizontal, 0.0 * vertical);
      IPoint3d sm = new IPoint3d(0.5 * horizontal, 0.5 * vertical);
      IPoint3d ru = new IPoint3d(0.5 * horizontal, 1.0 * vertical);

      internalNodesGeometricElements.add(new GeometryLine("HL", al, bm));
      internalNodesGeometricElements.add(new GeometryLine("HR", ar, bm));
      internalNodesGeometricElements.add(new GeometryLine("VD", rd, sm));
      internalNodesGeometricElements.add(new GeometryLine("VU", ru, sm));

      StrayNodes.meshGeometricElementsForInternalControlPoints(3, 10, model, internalNodesGeometricElements);

      // --------------------------------------- end.

    }

    @Override
  public void setModelParticularBoundaryDiscontinuity(ArrayList<BemMesh> bemMesh) {

      ArrayList<GeometryEdge> edgesGeometryI = bemMesh.get(0).getEdgesGeometry();
      LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeAB", edgesGeometryI), 1.,
          Solver.getBoundaryLambda(), Solver.getBoundaryLambda());
      LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeBC", edgesGeometryI), Solver.getBoundaryLambda());
      LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeCD", edgesGeometryI), Solver.getBoundaryLambda());
      LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeDA", edgesGeometryI), Solver.getBoundaryLambda(),
          Solver.getBoundaryLambda(), 1.);

    }
    
    @Override
    public void setUpLoadings(ArrayList<BemMesh> bemMesh) {

      BemModel model = bemMesh.get(0).getModel();
      ArrayList<GeometryEdge> edgesGeometryI = bemMesh.get(0).getEdgesGeometry();

      double[] dLoad = new double[] { 0.0, q };
      BemLoadings.applyConstantLoad(dLoad, Geometry.getGeometryEdge("edgeDE", edgesGeometryI), model);
    }
    
/*    @Override
    public void setUpLoadings(ArrayList<BemMesh> mesh) {

      BemModel model = mesh.get(0).getModel();

      switch (load) {
      case UNIFORM_TRACTION_I:
        double[] dLoad = new double[] { 0.0 , q };
        BemLoadings.applyConstantLoad(dLoad, Geometry.getGeometryEdge("edgeBC", mesh.get(0).getEdgesGeometry()), model);
        break;

      case CUSTOMIZED: // Do all changes and tests in loading conditions here:
        double[] dDisp1 = new double[] { 2.0, 0.0 };
        BemLoadings.applyConstantDisp(dDisp1, Geometry.getGeometryEdge("edgeBC", mesh.get(0).getEdgesGeometry()), model);
        break;

      default:
        System.out.print("\n Could not apply load. \n\n");
        throw new UnsupportedOperationException();
      }

    }
*/

    @Override
    public void setDifferentMaterialOnNodesDgn(BemModel model) {

      // IPoint3d c = new IPoint3d(0.5 * length, 0.5 * height);
      // double radius = 0.25 * height;
      //
      // ListIterator<Node> nodesList = model.getNodesList().listIterator();
      // while (nodesList.hasNext()) {
      //
      // BemNode node = (BemNode) nodesList.next();
      //
      // if (node.getPoint().distance(c) < radius) {
      //
      // if (model.getMaterialsList().get(1) != null) {
      //
      // AnalysisModel am = model.getGlobalAnalysisModel();
      // Material mat = model.getMaterialsList().get(1);
      //
      // PrescribedDegeneration dgn = new PrescribedDegeneration();
      // dgn.setOriginalLabel("PrescribedDegeneration");
      // dgn.setMaterial(mat);
      // Representation rep = new
      // Representation(model.getConstitutiveModelsList().get(0), am);
      // rep.init();
      // rep.setCartesianCoords(node.getPoint());
      // rep.getCm().init(rep.getPreviousVariables(),
      // rep.getConstitutiveVariables(), am, mat);
      // dgn.setRepresentation(rep);
      //
      // node.setDgn(dgn);
      //
      // }
      //
      // }
      //
      // }

    }

//    @Override
  /*  public void activateParticularCells(BemModel model) {

      for (int i = 0; i < particElem.length; i++) {

        BemElement be = model.getElementByLabel(particElem[i]);

        if (be.isInternal() && !be.isActive()) {

          be.setActive(true);

          if (be instanceof BemElementWithEmbeddedDiscont) {

            ArrayList<ElementNode> initDiscontEdge = new ArrayList<ElementNode>();
            initDiscontEdge.add(be.getIncidence().get(initDiscontElemEdges[i][0]));
            initDiscontEdge.add(be.getIncidence().get(initDiscontElemEdges[i][1]));
            ((BemElementWithEmbeddedDiscont) be).setGeomIncOfDiscontInitialEdge(initDiscontEdge);
            ((BemElementWithEmbeddedDiscont) be).setInitDiscontPos(initDiscontPositions[i]);
          }
        }
      }
    }*/

    // --------------------------------------------------------------------------------------------
    // --------------------------------------------------------------------------------------------
    // --------------------------------------------------------------------------------------------

  @Override
  public void setModelIdentification(BemModel model) {
    model.setLabel(model.getLabel() + "_" + "h" + horizontal.intValue() + "v"
                                                                            + vertical.intValue());
    setFactorLessCode("" + nunFactorlessElementsH + nunFactorlessElementsV);
  }

    @Override
    public void setUpModelParameters(BemModel model) {
      ((BemProblemDriver) model.getProblemDriver()).setFundamentalSolution(new Kelvin2DPlaneStress());
      model.setGlobalAnalysisModel(new BemPlaneStress());
      model.setLabel(this.getClass().getSimpleName());
    }

    @Override
    public boolean setUpMaterialParameters(BemModel model) {

      if (Solver.getMaterial().equals(MaterialSelector.M_LINEAR_ELASTIC_ISOTROPIC)) {
        MaterialSelector.setLinearElastic(model, 0, dE, dNu);
        return true;
      }
      if (Solver.getMaterial().equals(MaterialSelector.M_ELASTOPLASTIC_VON_MISES)) {
        MaterialSelector.setLinearVonMises(model, 0, dE, dNu, matVonParams0);
        MaterialSelector.setLinearVonMises(model, 1, dE, dNu, matVonParams1);
        return true;
      }
      if (Solver.getMaterial().equals(MaterialSelector.M_MAZARS_LEMAITRE)) {
        MaterialSelector.setExponentialMazarsLemaitre(model, 0, dE, dNu, matMazParams0);
        MaterialSelector.setExponentialMazarsLemaitre(model, 1, dE, dNu, matMazParams1);
        return true;
      }
      if (Solver.getMaterial().equals(MaterialSelector.M_MAZARS)) {
        MaterialSelector.setMazars(model, 0, dE, dNu, new double[] { 0.0001, 0.95, 10000.0, 1.0, 3000.0 });
        return true;
      }
      if (Solver.getMaterial().equals(MaterialSelector.M_SIMO_JU)) {
        MaterialSelector.setExponentialSimoJu(model, 0, dE, dNu, new double[] { 0.0145, 0.999, 15.0 });
        return true;
      }
      if (Solver.getMaterial().equals(MaterialSelector.M_CARREIRA_CHU_BOONE_INGRAFFEA)) {
        MaterialSelector.setCarreiaIngraffea(model, 0, dE, dNu,
            new double[] { 0.00002, 0.05, 0.05, 20.0, 2.0, 0.0, 0.02 });
        return true;
      }

      return false;

    }

    @Override
    public boolean setIterativeStrategyParameters(StaticEquilibriumPath solution) {

      if (Solver.getIterativeStrategy().equals(IterativeStrategySelector.DISPLACEMENT_CONTROL)) {
        IterativeStrategySelector.setUpDisplacementControlIterativeStrategy(solution, dispCtrlParameters);
        return true;
      }
      if (Solver.getIterativeStrategy().equals(IterativeStrategySelector.STRAIN_CONTROL)) {
        double strainTotalFactor = 0.001;
        String nodeControl = "8E16";
        IVector mC = new IVector(new double[] { 1.0, 0.0, 0.0 });
        IterativeStrategySelector.setUpStrainControlIterativeStrategy(strainTotalFactor, nodeControl, mC, solution);
        return true;
      }

      if (Solver.getIterativeStrategy().equals(IterativeStrategySelector.DISPLACEMENT_GENERALIZED_CONTROL)) {
        double loadFactor = 19.1 * a; // 19.13425
        IterativeStrategySelector.setUplIterativeStrategy(loadFactor, solution);
        return true;
      }
      if (Solver.getIterativeStrategy().equals(IterativeStrategySelector.ARC_LENGHT_CYLINDRICAL)) {
        double loadFactor = 0.0217 * a;
        IterativeStrategySelector.setUplIterativeStrategy(loadFactor, solution);
        return true;
      }
      if (Solver.getIterativeStrategy().equals(IterativeStrategySelector.ARC_LENGHT_INITIAL_ORTHOGONAL)) {
        double loadFactor = 0.0188 * a;
        IterativeStrategySelector.setUplIterativeStrategy(loadFactor, solution);
        return true;
      }

      return false;

    }

    // --------------------------------------------------------------------------------------------
    // --------------------------------------------------------------------------------------------
    // --------------------------------------------------------------------------------------------

    /**
     * @param pdE A double.
     * @param pdNu A double.
     * @param pmatvonParameters A double.
     */
    public static void setModelMaterialParameters(double pdE, double pdNu, double[] pmatvonParameters) {

      a = 1.0;
      dE = pdE;
      dNu = pdNu;
      matVonParams0 = pmatvonParameters;

    }

    /**
     * @param plength A double.
     * @param pheight A double.
     */
    public static void setModelDimensionsParameters(double pHorizontal, double pVertical) {
      a = 1.0;
      horizontal = pHorizontal;
      vertical = pVertical;
    }

    /**
     * @param pnunFactorlessElementsL A int.
     * @param pnunFactorlessElementsH A int.
     */
    public static void setModelDircretizationParameters(int pnunFactorlessElementsL, int pnunFactorlessElementsH) {
      a = 1.0;
      nunFactorlessElementsH = pnunFactorlessElementsL;
      nunFactorlessElementsV = pnunFactorlessElementsH;
    }

    /**
     * @param node A double.
     * @param direction A double.
     * @param value A double.
     */
  public static void setModelDispCtrlParameters(double node, double direction, double value) {

    dispCtrlParameters = new Double[] { node, direction, value };

  }

  /**
     * @param pload A Load.
     * @param pq A double.
  */
/*  public static void setModelLoadParameters(RectangularStripLoads pload, double pq) {
      a = 1.0;
      load = pload;
      q = pq;
    }
*/


  
}
//--------------------------------------------------------------------------- Fim classe BemPanelL1