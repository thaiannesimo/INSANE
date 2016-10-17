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
import br.ufmg.dees.insane.predefinedmodels.loadings.BEMLoadings;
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

import java.util.ArrayList;

/**  */
public class BEM_RectangularStrip1 extends BEMModelInstance {

  // ----------------------------------------------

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

  // ---------------------------------------------------------------------------------------------------------------
  // ---------------------------------------------------------------------------------------------------------------
  // ---------------------------------------------------------------------------------------------------------------

  @Override
  public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh,
      Integer discretizationFactor) {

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
    GeometryEdge edgeGH = new GeometryLine("edgeGH", Mesh.BPV_FF, g, h, nunFactorlessElementsH, Shapes.LINEAR);
    edgesGeometryI.add(edgeGH);
    GeometryEdge edgeHA = new GeometryLine("edgeHA", Mesh.BPV_FF, h, a, nunFactorlessElementsH, Shapes.LINEAR);
    edgesGeometryI.add(edgeHA);
    GeometryEdge edgeAB = new GeometryLine("edgeAB", Mesh.BPV_FF, a, b, nunFactorlessElementsL, Shapes.LINEAR);
    edgesGeometryI.add(edgeAB);
    GeometryEdge edgeBC = new GeometryLine("edgeBC", Mesh.BPV_FF, b, c, nunFactorlessElementsL, Shapes.LINEAR);
    edgesGeometryI.add(edgeBC);
    GeometryEdge edgeCD = new GeometryLine("edgeCD", Mesh.BPV_FF, c, d, nunFactorlessElementsH, Shapes.LINEAR);
    edgesGeometryI.add(edgeCD);
    GeometryEdge edgeDE = new GeometryLine("edgeDE", Mesh.BPV_FF, d, e, nunFactorlessElementsH, Shapes.LINEAR);
    edgesGeometryI.add(edgeDE);
    GeometryEdge edgeEF = new GeometryLine("edgeEF", Mesh.BPV_FF, e, f, nunFactorlessElementsL, Shapes.LINEAR);
    edgesGeometryI.add(edgeEF);
    GeometryEdge edgeFG = new GeometryLine("edgeFG", Mesh.BPV_FF, f, g, nunFactorlessElementsL, Shapes.LINEAR);
    edgesGeometryI.add(edgeFG);

    GeometryEdge iEdgeHI = new GeometryLine("iEdgeHI", h, i, nunFactorlessElementsL, Shapes.LINEAR);
    edgesGeometryI.add(iEdgeHI);
    GeometryEdge iEdgeID = new GeometryLine("iEdgeID", i, d, nunFactorlessElementsL, Shapes.LINEAR);
    edgesGeometryI.add(iEdgeID);
    GeometryEdge iEdgeBI = new GeometryLine("iEdgeBI", b, i, nunFactorlessElementsH, Shapes.LINEAR);
    edgesGeometryI.add(iEdgeBI);
    GeometryEdge iEdgeIF = new GeometryLine("iEdgeIF", i, f, nunFactorlessElementsH, Shapes.LINEAR);
    edgesGeometryI.add(iEdgeIF);

    // Instantiating geometry surfaces:

    ArrayList<GeometrySurface> surfacesGeometryI = new ArrayList<GeometrySurface>();
    GeometrySurface iSurfaceABIH = new GeometrySurface("iSurfaceABIH", edgeAB, iEdgeBI, iEdgeHI, edgeHA, +1, +1, -1,
        +1);
    surfacesGeometryI.add(iSurfaceABIH);
    GeometrySurface iSurfaceBCDI = new GeometrySurface("iSurfaceBCDI", edgeBC, edgeCD, iEdgeID, iEdgeBI, +1, +1, -1,
        -1);
    surfacesGeometryI.add(iSurfaceBCDI);
    GeometrySurface iSurfaceHIFG = new GeometrySurface("iSurfaceHIFG", iEdgeHI, iEdgeIF, edgeFG, edgeGH, +1, +1, +1,
        +1);
    surfacesGeometryI.add(iSurfaceHIFG);
    GeometrySurface iSurfaceIDEF = new GeometrySurface("iSurfaceIDEF", iEdgeID, edgeDE, edgeEF, iEdgeIF, +1, +1, +1,
        -1);
    surfacesGeometryI.add(iSurfaceIDEF);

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
    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeAB", edgesGeometryI), Solver.getBoundaryLambda());
    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeBC", edgesGeometryI), Solver.getBoundaryLambda());
    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeCD", edgesGeometryI), Solver.getBoundaryLambda(),
        Solver.getBoundaryLambda(), 1.);
    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeDE", edgesGeometryI), 1.,
        Solver.getBoundaryLambda(), Solver.getBoundaryLambda());
    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeEF", edgesGeometryI), Solver.getBoundaryLambda());
    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeFG", edgesGeometryI), Solver.getBoundaryLambda());
    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeGH", edgesGeometryI), Solver.getBoundaryLambda(),
        Solver.getBoundaryLambda(), 1.);
    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeHA", edgesGeometryI), 1.,
        Solver.getBoundaryLambda(), Solver.getBoundaryLambda());

  }

  @Override
  public void setUpLoadings(ArrayList<BemMesh> mesh) {

    BemModel model = mesh.get(0).getModel();
    setLoadCode("" + load);

    switch (load) {

    case UNIFORM_TRACTION_I: // Should not be altered. ( Prescribed uniform
                             // horizontal TRACTION along vertical boundaries. )

      BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(0.0 * length, 0.5 * height),
          Mesh.BPV_TT);
      BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(1.0 * length, 0.5 * height),
          Mesh.BPV_FT);

      double[] utILoadpt = new double[] { +q, 0.0 };
      double[] utILoadnt = new double[] { -q, 0.0 };

      BEMLoadings.applyConstantLoad(utILoadnt, Geometry.getGeometryEdge("edgeGH", mesh.get(0).getEdgesGeometry()),
          model);
      BEMLoadings.applyConstantLoad(utILoadnt, Geometry.getGeometryEdge("edgeHA", mesh.get(0).getEdgesGeometry()),
          model);
      BEMLoadings.applyConstantLoad(utILoadpt, Geometry.getGeometryEdge("edgeCD", mesh.get(0).getEdgesGeometry()),
          model);
      BEMLoadings.applyConstantLoad(utILoadpt, Geometry.getGeometryEdge("edgeDE", mesh.get(0).getEdgesGeometry()),
          model);

      break;

    case UNIFORM_TRACTION_II: // Should not be altered. ( Prescribed uniform
                              // horizontal DISPLACEMENT along right vertical
                              // boundary. )

      BemMesh.setParticularNodeBoundaryConditionAlongGivenGeometry(
          Geometry.getGeometryEdge("edgeGH", mesh.get(0).getEdgesGeometry()), Mesh.BPV_TF);
      BemMesh.setParticularNodeBoundaryConditionAlongGivenGeometry(
          Geometry.getGeometryEdge("edgeHA", mesh.get(0).getEdgesGeometry()), Mesh.BPV_TF);
      BemMesh.setParticularNodeBoundaryConditionAlongGivenGeometry(
          Geometry.getGeometryEdge("edgeCD", mesh.get(0).getEdgesGeometry()), Mesh.BPV_TF);
      BemMesh.setParticularNodeBoundaryConditionAlongGivenGeometry(
          Geometry.getGeometryEdge("edgeDE", mesh.get(0).getEdgesGeometry()), Mesh.BPV_TF);
      BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(0.0 * length, 0.5 * height),
          Mesh.BPV_TT);
      BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(1.0 * length, 0.5 * height),
          Mesh.BPV_TT);

      double utIIdx = (length * q) / (dE);
      double[] utIILoadpd = new double[] { +utIIdx, 0.0 };

      BEMLoadings.applyConstantDisp(utIILoadpd, Geometry.getGeometryEdge("edgeCD", mesh.get(0).getEdgesGeometry()),
          model);
      BEMLoadings.applyConstantDisp(utIILoadpd, Geometry.getGeometryEdge("edgeDE", mesh.get(0).getEdgesGeometry()),
          model);

      break;

    case UNIFORM_TRACTION_III: // Should not be altered. ( Prescribed uniform
                               // horizontal STRESS FIELD in the whole domain. )

      BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(0.0 * length, 0.5 * height),
          Mesh.BPV_TT);
      BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(1.0 * length, 0.5 * height),
          Mesh.BPV_FT);

      double[] utIIILoads = new double[] { q, 0., 0. };

      BEMLoadings.applyConstantLoadOnDomain(utIIILoads, model, BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD);

      break;

    case UNIFORM_TRACTION_IV: // Should not be altered. ( Prescribed uniform
                              // horizontal STRAIN FIELD in the whole domain. )

      BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(0.0 * length, 0.5 * height),
          Mesh.BPV_TT);
      BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(1.0 * length, 0.5 * height),
          Mesh.BPV_FT);

      double[] utIVLoads = new double[] { q / dE, -(q * dNu) / dE, 0. };

      BEMLoadings.applyConstantLoadOnDomain(utIVLoads, model, BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD);

      break;

    case PURE_BENDING_I: // Should not be altered. ( Prescribed vertically
                         // linear varying TRACTION along vertical boundaries. )

      BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(0.0 * length, 0.5 * height),
          Mesh.BPV_TT);
      BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(1.0 * length, 0.5 * height),
          Mesh.BPV_TT);

      double[] pbILoadpt = new double[] { +q, 0. };
      double[] pbILoadzt = new double[] { 0., 0. };
      double[] pbILoadnt = new double[] { -q, 0. };

      BEMLoadings.applyLinearVaryingLoadOnEdge(pbILoadpt, pbILoadzt,
          Geometry.getGeometryEdge("edgeGH", mesh.get(0).getEdgesGeometry()), model);
      BEMLoadings.applyLinearVaryingLoadOnEdge(pbILoadzt, pbILoadnt,
          Geometry.getGeometryEdge("edgeHA", mesh.get(0).getEdgesGeometry()), model);
      BEMLoadings.applyLinearVaryingLoadOnEdge(pbILoadpt, pbILoadzt,
          Geometry.getGeometryEdge("edgeCD", mesh.get(0).getEdgesGeometry()), model);
      BEMLoadings.applyLinearVaryingLoadOnEdge(pbILoadzt, pbILoadnt,
          Geometry.getGeometryEdge("edgeDE", mesh.get(0).getEdgesGeometry()), model);

      break;

    case PURE_BENDING_II: // Should not be altered. ( Prescribed vertically
                          // linear varying DISPLACEMENT along vertical
                          // boundaries. )

      BemMesh.setParticularNodeBoundaryConditionAlongGivenGeometry(
          Geometry.getGeometryEdge("edgeGH", mesh.get(0).getEdgesGeometry()), Mesh.BPV_TF);
      BemMesh.setParticularNodeBoundaryConditionAlongGivenGeometry(
          Geometry.getGeometryEdge("edgeHA", mesh.get(0).getEdgesGeometry()), Mesh.BPV_TF);
      BemMesh.setParticularNodeBoundaryConditionAlongGivenGeometry(
          Geometry.getGeometryEdge("edgeCD", mesh.get(0).getEdgesGeometry()), Mesh.BPV_TF);
      BemMesh.setParticularNodeBoundaryConditionAlongGivenGeometry(
          Geometry.getGeometryEdge("edgeDE", mesh.get(0).getEdgesGeometry()), Mesh.BPV_TF);
      BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(0.0 * length, 0.5 * height),
          Mesh.BPV_TT);
      BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(1.0 * length, 0.5 * height),
          Mesh.BPV_TT);

      double pbIIdx = (length * q) / (2 * dE);
      double[] pbIILoadpd = new double[] { +pbIIdx, 0 };
      double[] pbIILoadzd = new double[] { 0., 0. };
      double[] pbIILoadnd = new double[] { -pbIIdx, 0. };

      BEMLoadings.applyLinearVaryingDisplacementOnEdge(pbIILoadpd, pbIILoadzd,
          Geometry.getGeometryEdge("edgeGH", mesh.get(0).getEdgesGeometry()), model);
      BEMLoadings.applyLinearVaryingDisplacementOnEdge(pbIILoadzd, pbIILoadnd,
          Geometry.getGeometryEdge("edgeHA", mesh.get(0).getEdgesGeometry()), model);
      BEMLoadings.applyLinearVaryingDisplacementOnEdge(pbIILoadpd, pbIILoadzd,
          Geometry.getGeometryEdge("edgeCD", mesh.get(0).getEdgesGeometry()), model);
      BEMLoadings.applyLinearVaryingDisplacementOnEdge(pbIILoadzd, pbIILoadnd,
          Geometry.getGeometryEdge("edgeDE", mesh.get(0).getEdgesGeometry()), model);

      break;

    case PURE_BENDING_III: // Should not be altered. ( Prescribed vertically
                           // linear varying STRESS FIELD in the whole domain. )

      BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(0.0 * length, 0.5 * height),
          Mesh.BPV_TT);
      BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(1.0 * length, 0.5 * height),
          Mesh.BPV_TT);

      double[] pbIIILoadsxv = new double[] { 0., 0., 0. };
      double[] pbIIILoadsyv = new double[] { -(2. * q) / height, 0., 0. };
      double[] pbIIILoadszv = new double[] { 0., 0., 0. };
      double[] pbIIILoadscc = new double[] { q, 0., 0. };

      BEMLoadings.applyLinearVaryingLoadOnDomain(pbIIILoadsxv, pbIIILoadsyv, pbIIILoadszv, pbIIILoadscc, model,
          BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD);

      break;

    case PURE_BENDING_IV: // Should not be altered. ( Prescribed vertically
                          // linear varying STRAIN FIELD in the whole domain. )

      BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(0.0 * length, 0.5 * height),
          Mesh.BPV_TT);
      BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(1.0 * length, 0.5 * height),
          Mesh.BPV_TT);

      double[] pbIVLoadsxv = new double[] { 0., 0., 0. };
      double[] pbIVLoadsyv = new double[] { -(2. * q) / (height * dE), +(2. * q * dNu) / (height * dE), 0. };
      double[] pbIVLoadszv = new double[] { 0., 0., 0. };
      double[] pbIVLoadscc = new double[] { q / dE, -(q * dNu) / dE, 0. };

      BEMLoadings.applyLinearVaryingLoadOnDomain(pbIVLoadsxv, pbIVLoadsyv, pbIVLoadszv, pbIVLoadscc, model,
          BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD);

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

  // ---------------------------------------------------------------------------------------------------------------
  // ---------------------------------------------------------------------------------------------------------------
  // ---------------------------------------------------------------------------------------------------------------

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

    return false;

  }

  @Override
  public boolean setIterativeStrategyParameters(StaticEquilibriumPath solution) {

    if (Solver.getIterativeStrategy().equals(IterativeStrategySelector.DISPLACEMENT_CONTROL)) {
      IterativeStrategySelector.setUpDisplacementControlIterativeStrategy(solution, dispCtrlParameters);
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

  // ---------------------------------------------------------------------------------------------------------------
  // General static method used in all RectangularStrip predefined models
  // classes.
  // ---------------------------------------------------------------------------------------------------------------

  /***/
  public static enum RectangularStripLoads {
    CUSTOMIZED, UNIFORM_TRACTION_I, UNIFORM_TRACTION_II, UNIFORM_TRACTION_III, UNIFORM_TRACTION_IV, PURE_BENDING_I, PURE_BENDING_II, PURE_BENDING_III, PURE_BENDING_IV;
  }

}
