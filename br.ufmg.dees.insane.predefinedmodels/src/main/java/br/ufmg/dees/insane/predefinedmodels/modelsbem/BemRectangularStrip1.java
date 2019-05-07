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
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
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
import br.ufmg.dees.insane.predefinedmodels.selectors.IterativeStrategySelector;
import br.ufmg.dees.insane.predefinedmodels.selectors.MaterialSelector;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;

/**
 * BemRectangularStrip1 class.
 **/
public class BemRectangularStrip1 extends BemModelInstance {

  private static double a = 1000.0;

  private static double dE = 1000.0 * a;
  private static double dNu = 0.2;

  private static Double length = 3.0 * a;
  private static Double height = 1.0 * a;

  private static int nunFactorlessElementsL = 3;
  private static int nunFactorlessElementsH = 1;

  private static double q = 1.0 * a;

  private static double[] matVonParams0 = new double[] { 0.75 * a, +0.10 * dE };
  private static double[] matVonParams1 = new double[] { 0.75 * a, -0.09 * dE };

  private static double[] matMazParams0 = new double[] { 0.00011, 0.99, 1500.0 };
  private static double[] matMazParams1 = new double[] { 0.00008, 0.99, 1500.0 };

  private static Double[] dispCtrlParameters = new Double[] { 2., 2., -0.0022 * a };

  private static RectangularStripLoads load = RectangularStripLoads.PURE_BENDING_III;

  @Override
  public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh, Integer discretizationFactor) {

    // ---------------------------------------------------------------------------------------------------------------
    // The geometry defined here should not be changed.
    // If needed, it is recommended to duplicate this class and change the copy
    // only.
    // ---------------------------------------------------------------------------------------------------------------

    // Instantiating geometry corners:

    ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();
    GeometryCorner a = new GeometryCorner("a", Mesh.BPV_FF, new IPoint3d(0.0 * length, 0.0 * height));
    cornersGeometryI.add(a);
    GeometryCorner b = new GeometryCorner("b", Mesh.BPV_FF, new IPoint3d(0.5 * length, 0.0 * height));
    cornersGeometryI.add(b);
    GeometryCorner c = new GeometryCorner("c", Mesh.BPV_FF, new IPoint3d(1.0 * length, 0.0 * height));
    cornersGeometryI.add(c);
    GeometryCorner d = new GeometryCorner("d", Mesh.BPV_FF, new IPoint3d(1.0 * length, 0.5 * height));
    cornersGeometryI.add(d);
    GeometryCorner e = new GeometryCorner("e", Mesh.BPV_FF, new IPoint3d(1.0 * length, 1.0 * height));
    cornersGeometryI.add(e);
    GeometryCorner f = new GeometryCorner("f", Mesh.BPV_FF, new IPoint3d(0.5 * length, 1.0 * height));
    cornersGeometryI.add(f);
    GeometryCorner g = new GeometryCorner("g", Mesh.BPV_FF, new IPoint3d(0.0 * length, 1.0 * height));
    cornersGeometryI.add(g);
    GeometryCorner h = new GeometryCorner("h", Mesh.BPV_FF, new IPoint3d(0.0 * length, 0.5 * height));
    cornersGeometryI.add(h);

    GeometryCorner i = new GeometryCorner("i", new IPoint3d(0.5 * length, 0.5 * height));
    cornersGeometryI.add(i);

    // Instantiating geometry edges:

    ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();
    GeometryEdge edgeGh = new GeometryLine("edgeGH", Mesh.BPV_FF, g, h, nunFactorlessElementsH, Shapes.LINEAR);
    edgesGeometryI.add(edgeGh);
    GeometryEdge edgeHa = new GeometryLine("edgeHA", Mesh.BPV_FF, h, a, nunFactorlessElementsH, Shapes.LINEAR);
    edgesGeometryI.add(edgeHa);
    GeometryEdge edgeAb = new GeometryLine("edgeAB", Mesh.BPV_FF, a, b, nunFactorlessElementsL, Shapes.LINEAR);
    edgesGeometryI.add(edgeAb);
    GeometryEdge edgeBc = new GeometryLine("edgeBC", Mesh.BPV_FF, b, c, nunFactorlessElementsL, Shapes.LINEAR);
    edgesGeometryI.add(edgeBc);
    GeometryEdge edgeCd = new GeometryLine("edgeCD", Mesh.BPV_FF, c, d, nunFactorlessElementsH, Shapes.LINEAR);
    edgesGeometryI.add(edgeCd);
    GeometryEdge edgeDe = new GeometryLine("edgeDE", Mesh.BPV_FF, d, e, nunFactorlessElementsH, Shapes.LINEAR);
    edgesGeometryI.add(edgeDe);
    GeometryEdge edgeEf = new GeometryLine("edgeEF", Mesh.BPV_FF, e, f, nunFactorlessElementsL, Shapes.LINEAR);
    edgesGeometryI.add(edgeEf);
    GeometryEdge edgeFg = new GeometryLine("edgeFG", Mesh.BPV_FF, f, g, nunFactorlessElementsL, Shapes.LINEAR);
    edgesGeometryI.add(edgeFg);

    GeometryEdge iEdgeHi = new GeometryLine("iEdgeHI", h, i, nunFactorlessElementsL, Shapes.LINEAR);
    edgesGeometryI.add(iEdgeHi);
    GeometryEdge iEdgeId = new GeometryLine("iEdgeID", i, d, nunFactorlessElementsL, Shapes.LINEAR);
    edgesGeometryI.add(iEdgeId);
    GeometryEdge iEdgeBi = new GeometryLine("iEdgeBI", b, i, nunFactorlessElementsH, Shapes.LINEAR);
    edgesGeometryI.add(iEdgeBi);
    GeometryEdge iEdgeIf = new GeometryLine("iEdgeIF", i, f, nunFactorlessElementsH, Shapes.LINEAR);
    edgesGeometryI.add(iEdgeIf);

    // Instantiating geometry surfaces:

    ArrayList<GeometrySurface> surfacesGeometryI = new ArrayList<GeometrySurface>();
    GeometrySurface iSurfaceAbih = new GeometrySurface("iSurfaceABIH", edgeAb, iEdgeBi, iEdgeHi, edgeHa, +1, +1, -1, +1);
    surfacesGeometryI.add(iSurfaceAbih);
    GeometrySurface iSurfaceBcdi = new GeometrySurface("iSurfaceBCDI", edgeBc, edgeCd, iEdgeId, iEdgeBi, +1, +1, -1, -1);
    surfacesGeometryI.add(iSurfaceBcdi);
    GeometrySurface iSurfaceHifg = new GeometrySurface("iSurfaceHIFG", iEdgeHi, iEdgeIf, edgeFg, edgeGh, +1, +1, +1, +1);
    surfacesGeometryI.add(iSurfaceHifg);
    GeometrySurface iSurfaceIdef = new GeometrySurface("iSurfaceIDEF", iEdgeId, edgeDe, edgeEf, iEdgeIf, +1, +1, +1, -1);
    surfacesGeometryI.add(iSurfaceIdef);

    // Instantiating geometry to mesh:

    BemMesh toMeshI = new BemMesh2D(model, discretizationFactor, cornersGeometryI, edgesGeometryI, surfacesGeometryI);
    bemMesh.add(toMeshI);

  }

  @Override
  public void setUpInternalControlNodesForTests(BemModel model) {

    ArrayList<GeometryEdge> internalNodesGeometricElements = new ArrayList<GeometryEdge>();

    IPoint3d p1 = new IPoint3d(0.25 * length, 0.5 * height);
    IPoint3d p2 = new IPoint3d(0.75 * length, 0.5 * height);

    internalNodesGeometricElements.add(new GeometryLine("HL", p1, p2));

    StrayNodes.meshGeometricElementsForInternalControlPointsEvenly(2, model, internalNodesGeometricElements);

  }

  @Override
  public void setModelParticularBoundaryDiscontinuity(ArrayList<BemMesh> bemMesh) {

    ArrayList<GeometryEdge> edgesGeometryI = bemMesh.get(0).getEdgesGeometry();
    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeAB", edgesGeometryI), SolverPreDefinedModel.getBoundaryLambda());
    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeBC", edgesGeometryI), SolverPreDefinedModel.getBoundaryLambda());
    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeCD", edgesGeometryI), SolverPreDefinedModel.getBoundaryLambda(), SolverPreDefinedModel.getBoundaryLambda(), 1.);
    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeDE", edgesGeometryI), 1., SolverPreDefinedModel.getBoundaryLambda(), SolverPreDefinedModel.getBoundaryLambda());
    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeEF", edgesGeometryI), SolverPreDefinedModel.getBoundaryLambda());
    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeFG", edgesGeometryI), SolverPreDefinedModel.getBoundaryLambda());
    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeGH", edgesGeometryI), SolverPreDefinedModel.getBoundaryLambda(), SolverPreDefinedModel.getBoundaryLambda(), 1.);
    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeHA", edgesGeometryI), 1., SolverPreDefinedModel.getBoundaryLambda(), SolverPreDefinedModel.getBoundaryLambda());

  }

  @Override
  public void setUpLoadings(ArrayList<BemMesh> mesh) {

    BemModel model = mesh.get(0).getModel();
    setLoadCode("" + load);

    switch (load) {

      case UNIFORM_TRACTION_I: // Should not be altered. ( Prescribed uniform horizontal TRACTION along vertical boundaries. )

        BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(0.0 * length, 0.5 * height), Mesh.BPV_TT);
        BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(1.0 * length, 0.5 * height), Mesh.BPV_FT);

        double[] ut1Loadpt = new double[] { +q, 0.0 };
        double[] ut1Loadnt = new double[] { -q, 0.0 };

        BemLoadings.applyConstantLoad(ut1Loadnt, Geometry.getGeometryEdge("edgeGH", mesh.get(0).getEdgesGeometry()), model);
        BemLoadings.applyConstantLoad(ut1Loadnt, Geometry.getGeometryEdge("edgeHA", mesh.get(0).getEdgesGeometry()), model);
        BemLoadings.applyConstantLoad(ut1Loadpt, Geometry.getGeometryEdge("edgeCD", mesh.get(0).getEdgesGeometry()), model);
        BemLoadings.applyConstantLoad(ut1Loadpt, Geometry.getGeometryEdge("edgeDE", mesh.get(0).getEdgesGeometry()), model);

        break;

      case UNIFORM_TRACTION_II: // Should not be altered. ( Prescribed uniform horizontal DISPLACEMENT along right vertical boundary. )

        BemMesh.setParticularNodeBoundaryConditionAlongGivenGeometry(Geometry.getGeometryEdge("edgeGH", mesh.get(0).getEdgesGeometry()), Mesh.BPV_TF);
        BemMesh.setParticularNodeBoundaryConditionAlongGivenGeometry(Geometry.getGeometryEdge("edgeHA", mesh.get(0).getEdgesGeometry()), Mesh.BPV_TF);
        BemMesh.setParticularNodeBoundaryConditionAlongGivenGeometry(Geometry.getGeometryEdge("edgeCD", mesh.get(0).getEdgesGeometry()), Mesh.BPV_TF);
        BemMesh.setParticularNodeBoundaryConditionAlongGivenGeometry(Geometry.getGeometryEdge("edgeDE", mesh.get(0).getEdgesGeometry()), Mesh.BPV_TF);
        BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(0.0 * length, 0.5 * height), Mesh.BPV_TT);
        BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(1.0 * length, 0.5 * height), Mesh.BPV_TT);

        double ut2dx = (length * q) / (dE);
        double[] ut2Loadpd = new double[] { +ut2dx, 0.0 };

        BemLoadings.applyConstantDisp(ut2Loadpd, Geometry.getGeometryEdge("edgeCD", mesh.get(0).getEdgesGeometry()), model);
        BemLoadings.applyConstantDisp(ut2Loadpd, Geometry.getGeometryEdge("edgeDE", mesh.get(0).getEdgesGeometry()), model);

        break;

      case UNIFORM_TRACTION_III: // Should not be altered. ( Prescribed uniform horizontal STRESS FIELD in the whole domain. )

        BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(0.0 * length, 0.5 * height), Mesh.BPV_TT);
        BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(1.0 * length, 0.5 * height), Mesh.BPV_FT);

        double[] ut3Loads = new double[] { q, 0., 0. };

        BemLoadings.applyConstantLoadOnDomain(ut3Loads, model, BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD);

        break;

      case UNIFORM_TRACTION_IV: // Should not be altered. ( Prescribed uniform horizontal STRAIN FIELD in the whole domain. )

        BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(0.0 * length, 0.5 * height), Mesh.BPV_TT);
        BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(1.0 * length, 0.5 * height), Mesh.BPV_FT);

        double[] ut4Loads = new double[] { q / dE, -(q * dNu) / dE, 0. };

        BemLoadings.applyConstantLoadOnDomain(ut4Loads, model, BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD);

        break;

      case PURE_BENDING_I: // Should not be altered. ( Prescribed vertically linear varying TRACTION along vertical boundaries. )

        BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(0.0 * length, 0.5 * height), Mesh.BPV_TT);
        BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(1.0 * length, 0.5 * height), Mesh.BPV_TT);

        double[] pb1Loadpt = new double[] { +q, 0. };
        double[] pb1Loadzt = new double[] { 0., 0. };
        double[] pb1Loadnt = new double[] { -q, 0. };

        BemLoadings.applyLinearVaryingLoadOnEdge(pb1Loadpt, pb1Loadzt, Geometry.getGeometryEdge("edgeGH", mesh.get(0).getEdgesGeometry()), model);
        BemLoadings.applyLinearVaryingLoadOnEdge(pb1Loadzt, pb1Loadnt, Geometry.getGeometryEdge("edgeHA", mesh.get(0).getEdgesGeometry()), model);
        BemLoadings.applyLinearVaryingLoadOnEdge(pb1Loadpt, pb1Loadzt, Geometry.getGeometryEdge("edgeCD", mesh.get(0).getEdgesGeometry()), model);
        BemLoadings.applyLinearVaryingLoadOnEdge(pb1Loadzt, pb1Loadnt, Geometry.getGeometryEdge("edgeDE", mesh.get(0).getEdgesGeometry()), model);

        break;

      case PURE_BENDING_II: // Should not be altered. ( Prescribed vertically linear varying DISPLACEMENT along vertical boundaries. )

        BemMesh.setParticularNodeBoundaryConditionAlongGivenGeometry(Geometry.getGeometryEdge("edgeGH", mesh.get(0).getEdgesGeometry()), Mesh.BPV_TF);
        BemMesh.setParticularNodeBoundaryConditionAlongGivenGeometry(Geometry.getGeometryEdge("edgeHA", mesh.get(0).getEdgesGeometry()), Mesh.BPV_TF);
        BemMesh.setParticularNodeBoundaryConditionAlongGivenGeometry(Geometry.getGeometryEdge("edgeCD", mesh.get(0).getEdgesGeometry()), Mesh.BPV_TF);
        BemMesh.setParticularNodeBoundaryConditionAlongGivenGeometry(Geometry.getGeometryEdge("edgeDE", mesh.get(0).getEdgesGeometry()), Mesh.BPV_TF);
        BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(0.0 * length, 0.5 * height), Mesh.BPV_TT);
        BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(1.0 * length, 0.5 * height), Mesh.BPV_TT);

        double pb2dx = (length * q) / (2 * dE);
        double[] pb2Loadpd = new double[] { +pb2dx, 0 };
        double[] pb2Loadzd = new double[] { 0., 0. };
        double[] pb2Loadnd = new double[] { -pb2dx, 0. };

        BemLoadings.applyLinearVaryingDisplacementOnEdge(pb2Loadpd, pb2Loadzd, Geometry.getGeometryEdge("edgeGH", mesh.get(0).getEdgesGeometry()), model);
        BemLoadings.applyLinearVaryingDisplacementOnEdge(pb2Loadzd, pb2Loadnd, Geometry.getGeometryEdge("edgeHA", mesh.get(0).getEdgesGeometry()), model);
        BemLoadings.applyLinearVaryingDisplacementOnEdge(pb2Loadpd, pb2Loadzd, Geometry.getGeometryEdge("edgeCD", mesh.get(0).getEdgesGeometry()), model);
        BemLoadings.applyLinearVaryingDisplacementOnEdge(pb2Loadzd, pb2Loadnd, Geometry.getGeometryEdge("edgeDE", mesh.get(0).getEdgesGeometry()), model);

        break;

      case PURE_BENDING_III: // Should not be altered. ( Prescribed vertically linear varying STRESS FIELD in the whole domain. )

        BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(0.0 * length, 0.5 * height), Mesh.BPV_TT);
        BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(1.0 * length, 0.5 * height), Mesh.BPV_TT);

        double[] pb3Loadsxv = new double[] { 0., 0., 0. };
        double[] pb3Loadsyv = new double[] { -(2. * q) / height, 0., 0. };
        double[] pb3Loadszv = new double[] { 0., 0., 0. };
        double[] pb3Loadscc = new double[] { q, 0., 0. };

        BemLoadings.applyLinearVaryingLoadOnDomain(pb3Loadsxv, pb3Loadsyv, pb3Loadszv, pb3Loadscc, model, BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD);

        break;

      case PURE_BENDING_IV: // Should not be altered. ( Prescribed vertically linear varying STRAIN FIELD in the whole domain. )

        BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(0.0 * length, 0.5 * height), Mesh.BPV_TT);
        BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(1.0 * length, 0.5 * height), Mesh.BPV_TT);

        double[] pb4Loadsxv = new double[] { 0., 0., 0. };
        double[] pb4Loadsyv = new double[] { -(2. * q) / (height * dE), +(2. * q * dNu) / (height * dE), 0. };
        double[] pb4Loadszv = new double[] { 0., 0., 0. };
        double[] pb4Loadscc = new double[] { q / dE, -(q * dNu) / dE, 0. };

        BemLoadings.applyLinearVaryingLoadOnDomain(pb4Loadsxv, pb4Loadsyv, pb4Loadszv, pb4Loadscc, model, BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD);

        break;

      case CUSTOMIZED: // Do all changes and tests in loading conditions here:

        // -----------------------------------------------------------------------------------
        // -----------------------------------------------------------------------------------

        break;

      default:
        System.out.print("\n Could not apply load. \n\n");
        throw new UnsupportedOperationException();
    }

  }

  @Override
  public void setModelIdentification(BemModel model) {

    model.setLabel(model.getLabel() + "_" + "b" + length.intValue() + "h" + height.intValue() + "_");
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

    return false;

  }

  @Override
  public boolean setIterativeStrategyParameters(StaticEquilibriumPath solution) {

    if (SolverPreDefinedModel.getIterativeStrategy().equals(IterativeStrategySelector.DISPLACEMENT_CONTROL)) {
      IterativeStrategySelector.setUpDisplacementControlIterativeStrategy(solution, dispCtrlParameters);
      return true;
    }

    return false;

  }

  /**
   * setModelMaterialParameters.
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
   * setModelDimensionsParameters.
   * @param plength A double.
   * @param pheight A double.
   */
  public static void setModelDimensionsParameters(double plength, double pheight) {

    a = 1.0;
    length = plength;
    height = pheight;

  }

  /**
   * setModelDircretizationParameters.
   * @param pnunFactorlessElementsL A int.
   * @param pnunFactorlessElementsH A int.
   */
  public static void setModelDircretizationParameters(int pnunFactorlessElementsL, int pnunFactorlessElementsH) {

    a = 1.0;
    nunFactorlessElementsL = pnunFactorlessElementsL;
    nunFactorlessElementsH = pnunFactorlessElementsH;

  }

  /**
   * setModelDispCtrlParameters.
   * @param node A double.
   * @param direction A double.
   * @param value A double.
   */
  public static void setModelDispCtrlParameters(double node, double direction, double value) {

    dispCtrlParameters = new Double[] { node, direction, value };

  }

  /**
   * setModelLoadParameters.
   * @param pload A Load.
   * @param pq A double.
   */
  public static void setModelLoadParameters(RectangularStripLoads pload, double pq) {

    a = 1.0;
    load = pload;
    q = pq;

  }

  // ---------------------------------------------------------------------------------------------------------------
  // General static method used in all RectangularStrip predefined models
  // classes.
  // ---------------------------------------------------------------------------------------------------------------

  /**
   * RectangularStripLoads.
   */
  public static enum RectangularStripLoads {
    CUSTOMIZED, UNIFORM_TRACTION_I, UNIFORM_TRACTION_II, UNIFORM_TRACTION_III, UNIFORM_TRACTION_IV, PURE_BENDING_I, PURE_BENDING_II, PURE_BENDING_III, PURE_BENDING_IV;
  }

}