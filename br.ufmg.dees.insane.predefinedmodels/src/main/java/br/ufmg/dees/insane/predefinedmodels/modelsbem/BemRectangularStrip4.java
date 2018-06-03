/*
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

package br.ufmg.dees.insane.predefinedmodels.modelsbem;

import br.ufmg.dees.insane.analysismodel.BemPlaneStress;
import br.ufmg.dees.insane.fundamentalsolution.Kelvin2DPlaneStress;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.element.BemElementWithEmbeddedDiscont;
import br.ufmg.dees.insane.model.bemmodel.element.BemElementWithEmbeddedDiscontLinearDisplacements;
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

/**  */
public class BemRectangularStrip4 extends BemModelInstance {

  // ----------------------------------------------

  private static double a = 1.0;

  private static double dE = 20000.0 * a;
  private static double dNu = 0.2;

  private static Double length = 1.0 * a;
  private static Double height = 1.0 * a;

  private static int nunFactorlessElementsL = 1;
  private static int nunFactorlessElementsH = 1;

  private static double q = 1.0 * a;

  private static double[] matVonParams0 = new double[] { 0.5 * a, -0.10 * dE };
  private static double[] matVonParams1 = new double[] { 0.5 * a, -0.09 * dE };

  private static double[] matMazParams0 = new double[] { 0.00011, 0.99, 1500.0 };
  private static double[] matMazParams1 = new double[] { 0.00008, 0.99, 1500.0 };

  private static Double[] dispCtrlParameters = new Double[] { 2., 1., +0.001 * a };

  private static String[] particElem = new String[] { "E5" };

  private static int[][] initDiscontElemEdges = new int[][] { { 0, 1 } };

  private static double[] initDiscontPositions = new double[] { 0.5 };

  private static RectangularStripLoads load = RectangularStripLoads.UNIFORM_TRACTION_I;

  // ---------------------------------------------------------------------------------------------------------------
  // ---------------------------------------------------------------------------------------------------------------
  // ---------------------------------------------------------------------------------------------------------------

  @Override
  public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh,
      Integer discretizationFactor) {

    // ---------------------------------------------------------------------------------------------------------------
    // The essential boundary conditions should not be changed here.
    // If there is an interest in running a similar problem with different
    // essential boundary conditions
    // it is recommended to duplicate this class and change the copy only.
    // ---------------------------------------------------------------------------------------------------------------

    // Instantiating geometry corners:

    ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();
    GeometryCorner a = new GeometryCorner("a", Mesh.BPV_TT, new IPoint3d(0.0 * length, 0.0 * height));
    cornersGeometryI.add(a);
    GeometryCorner b = new GeometryCorner("b", Mesh.BPV_FT, new IPoint3d(1.0 * length, 0.0 * height));
    cornersGeometryI.add(b);
    GeometryCorner c = new GeometryCorner("c", Mesh.BPV_FF, new IPoint3d(1.0 * length, 1.0 * height));
    cornersGeometryI.add(c);
    GeometryCorner d = new GeometryCorner("d", Mesh.BPV_TF, new IPoint3d(0.0 * length, 1.0 * height));
    cornersGeometryI.add(d);

    // Instantiating geometry edges:

    ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();
    GeometryEdge edgeDA = new GeometryLine("edgeDA", Mesh.BPV_TF, d, a, nunFactorlessElementsL, Shapes.LINEAR);
    edgesGeometryI.add(edgeDA);
    GeometryEdge edgeAB = new GeometryLine("edgeAB", Mesh.BPV_FT, a, b, nunFactorlessElementsL, Shapes.LINEAR);
    edgesGeometryI.add(edgeAB);
    GeometryEdge edgeBC = new GeometryLine("edgeBC", Mesh.BPV_FF, b, c, nunFactorlessElementsH, Shapes.LINEAR);
    edgesGeometryI.add(edgeBC);
    GeometryEdge edgeCD = new GeometryLine("edgeCD", Mesh.BPV_FF, c, d, nunFactorlessElementsH, Shapes.LINEAR);
    edgesGeometryI.add(edgeCD);

    // Instantiating geometry surfaces:

    ArrayList<GeometrySurface> surfacesGeometryI = new ArrayList<GeometrySurface>();
    GeometrySurface iSurfaceABCD = new GeometrySurface("iSurfaceABCD", edgeAB, edgeBC, edgeCD, edgeDA, +1, +1, +1, +1);
    surfacesGeometryI.add(iSurfaceABCD);

    // Instantiating geometry to mesh:

    BemMesh toMeshI = new BemMesh2D(model, discretizationFactor, cornersGeometryI, edgesGeometryI, surfacesGeometryI);
    bemMesh.add(toMeshI);

  }

  @Override
  public void setParticularBoundaryConditions(ArrayList<BemMesh> mesh) {
  }

  @Override
  public void setUpInternalControlNodesForTests(BemModel model) {

    // Should not be altered. Begin ----------------

    ArrayList<GeometryEdge> internalNodesGeometricElements = new ArrayList<GeometryEdge>();

    IPoint3d al = new IPoint3d(0.0 * length, 0.5 * height);
    IPoint3d bm = new IPoint3d(0.5 * length, 0.5 * height);
    IPoint3d ar = new IPoint3d(1.0 * length, 0.5 * height);

    IPoint3d rd = new IPoint3d(0.5 * length, 0.0 * height);
    IPoint3d sm = new IPoint3d(0.5 * length, 0.5 * height);
    IPoint3d ru = new IPoint3d(0.5 * length, 1.0 * height);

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
  public void setUpLoadings(ArrayList<BemMesh> mesh) {

    BemModel model = mesh.get(0).getModel();

    switch (load) {

    case UNIFORM_TRACTION_I: // Should not be altered.

      double[] dLoad = new double[] { q, 0.0 };
      BemLoadings.applyConstantLoad(dLoad, Geometry.getGeometryEdge("edgeBC", mesh.get(0).getEdgesGeometry()), model);

      break;

    case UNIFORM_TRACTION_III: // Should not be altered.

      double[] qLoad = new double[] { q, 2 * q, 0.0 };
      BemLoadings.applyConstantLoadOnDomain(qLoad, model, BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD);

      break;

    case CUSTOMIZED: // Do all changes and tests in loading conditions here:

      // -----------------------------------------------------------------------------------

      double[] dDisp1 = new double[] { 2.0, 0.0 };
      BemLoadings.applyConstantDisp(dDisp1, Geometry.getGeometryEdge("edgeBC", mesh.get(0).getEdgesGeometry()), model);

      // -----------------------------------------------------------------------------------

      // double[] qLoad = new double[] { q, 2 * q, 0.0 };
      // BEMLoadings.intConstLoad(qLoad, model,
      // BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD);

      // -----------------------------------------------------------------------------------

      // double [] qLoad = new double[] { 1.0, -0.2, 0.0};
      // BEMLoadings.intConstLoad(qLoad, model,
      // BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD);

      // -----------------------------------------------------------------------------------

      // double [] qLoad = new double[] { 1E1 * q, 0.0};
      // BEMLoadings.intConstLoad(qLoad, model,
      // BemElement.PRESCRIBED_DUAL_VARIABLE_FIELD);

      // -----------------------------------------------------------------------------------

      // double xCenterCoord = 0.50 * length;
      // double yCenterCoord = 0.50 * height;
      //
      // Integer sizeFactor = this.getSizeFactor();
      //
      // double qp = 5.0e5;

      // (* Changing size 4Q internal cell. *)

      // double hql = 0.50 * length / sizeFactor.doubleValue();
      // double lql = 0.50 * height / sizeFactor.doubleValue();
      // double qql = qp / (lql * hql);
      //
      // double [] qlLoad = new double[] { +qql, 0.0 };
      // double [][] qlLoads = new double [][] { qlLoad, qlLoad, qlLoad, qlLoad
      // };
      //
      // IPoint3d qlp1 = new IPoint3d(xCenterCoord - lql / 2.0, yCenterCoord -
      // hql / 2.0);
      // IPoint3d qlp2 = new IPoint3d(xCenterCoord + lql / 2.0, yCenterCoord -
      // hql / 2.0);
      // IPoint3d qlp3 = new IPoint3d(xCenterCoord + lql / 2.0, yCenterCoord +
      // hql / 2.0);
      // IPoint3d qlp4 = new IPoint3d(xCenterCoord - lql / 2.0, yCenterCoord +
      // hql / 2.0);
      // IPoint3d[] qlCoords = new IPoint3d[] {qlp1, qlp2, qlp3, qlp4};
      //
      // Loadings.intLoad(qlLoads, qlCoords, model,
      // BemElement.PRESCRIBED_DUAL_VARIABLE_FIELD);

      // (* Equivalent limiting state: BU1 internal cell. *)

      // double [] pLoad = new double[] { qp, 0.0 };
      // double [][] pLoads = new double [][] {pLoad};
      //
      // IPoint3d p = new IPoint3d(xCenterCoord, yCenterCoord);
      // IPoint3d[] pCoords = new IPoint3d[] {p};
      // Loadings.intLoad(pLoads, pCoords, model,
      // BemElement.PRESCRIBED_DUAL_VARIABLE_FIELD);

      // -----------------------------------------------------------------------------------
      // -----------------------------------------------------------------------------------

      // model.setConstantDomainLoad(true);
      // model.setConstantDomainLoadValue(new IVector(new double[] { 1E1 * q,
      // 0.0}));

      // -----------------------------------------------------------------------------------

      break;

    default:
      System.out.print("\n Could not apply load. \n\n");
      throw new UnsupportedOperationException();
    }

  }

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

  @Override
  public void activateParticularCells(BemModel model) {

    for (int i = 0; i < particElem.length; i++) {

      BemElement be = model.getElementByLabel(particElem[i]);

      if (be.isInternal() && !be.isActive()) {

        be.setActive(true);

        if (be instanceof BemElementWithEmbeddedDiscontLinearDisplacements) {

          ArrayList<ElementNode> initDiscontEdge = new ArrayList<ElementNode>();
          initDiscontEdge.add(be.getIncidence().get(initDiscontElemEdges[i][0]));
          initDiscontEdge.add(be.getIncidence().get(initDiscontElemEdges[i][1]));
          ((BemElementWithEmbeddedDiscontLinearDisplacements) be).setGeomIncOfDiscontInitialEdge(initDiscontEdge);
          ((BemElementWithEmbeddedDiscontLinearDisplacements) be).setInitDiscontPos(initDiscontPositions[i]);

        }

      }

    }

  }

  // ---------------------------------------------------------------------------------------------------------------
  // ---------------------------------------------------------------------------------------------------------------
  // ---------------------------------------------------------------------------------------------------------------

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
//    if (Solver.getMaterial().equals(MaterialSelector.M_SIMO_JU_WITH_STRONG_DISCONT)) {
//      double dE = 37000.0;
//      double dNu = 0.2;
//      double ft = 3.0;
//      double gf = 0.069;
//      double[] param = new double[] { (ft / Math.sqrt(dE)), 0.0, gf };
//      MaterialSelector.setExponentialForCSDASimoJu(model, 0, dE, dNu, param);
//      return true;
//    }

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

  // ---------------------------------------------------------------------------------------------------------------
  // ---------------------------------------------------------------------------------------------------------------
  // ---------------------------------------------------------------------------------------------------------------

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
  public static void setModelDimensionsParameters(double plength, double pheight) {

    a = 1.0;
    length = plength;
    height = pheight;

  }

  /**
   * @param pnunFactorlessElementsL A int.
   * @param pnunFactorlessElementsH A int.
   */
  public static void setModelDircretizationParameters(int pnunFactorlessElementsL, int pnunFactorlessElementsH) {

    a = 1.0;
    nunFactorlessElementsL = pnunFactorlessElementsL;
    nunFactorlessElementsH = pnunFactorlessElementsH;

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
  public static void setModelLoadParameters(RectangularStripLoads pload, double pq) {

    a = 1.0;
    load = pload;
    q = pq;

  }

}
