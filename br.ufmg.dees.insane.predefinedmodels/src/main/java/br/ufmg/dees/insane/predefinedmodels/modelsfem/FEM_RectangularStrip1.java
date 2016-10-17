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

package br.ufmg.dees.insane.predefinedmodels.modelsfem;

import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.predefinedmodels.geometry.Geometry;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryCorner;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryEdge;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryLine;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometrySurface;
import br.ufmg.dees.insane.predefinedmodels.loadings.FEMLoadings;
import br.ufmg.dees.insane.predefinedmodels.main.Solver;
import br.ufmg.dees.insane.predefinedmodels.meshing.Mesh;
import br.ufmg.dees.insane.predefinedmodels.meshing.Shapes;
import br.ufmg.dees.insane.predefinedmodels.meshingfem.FemMesh;
import br.ufmg.dees.insane.predefinedmodels.meshingfem.FemMesh2D;
import br.ufmg.dees.insane.predefinedmodels.modelsbem.BEM_RectangularStrip1.RectangularStripLoads;
import br.ufmg.dees.insane.predefinedmodels.selectors.IterativeStrategySelector;
import br.ufmg.dees.insane.predefinedmodels.selectors.MaterialSelector;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;

/**  */
public class FEM_RectangularStrip1 extends FEMModelInstance {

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

  private static RectangularStripLoads load = RectangularStripLoads.PURE_BENDING_I;

  // ---------------------------------------------------------------------------------------------------------------
  // ---------------------------------------------------------------------------------------------------------------
  // ---------------------------------------------------------------------------------------------------------------

  @Override
  public void setUpGeometryAndDiscretizationParameters(Model model, ArrayList<FemMesh> femMesh,
      Integer discretizationFactor) {

    // ---------------------------------------------------------------------------------------------------------------
    // The essential boundary conditions should not be changed here.
    // If there is an interest in running a similar problem with different
    // essential boundary conditions
    // it is recommended to duplicate this class and change the copy only.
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

    GeometryCorner i = new GeometryCorner("i", Mesh.BPV_FF, new IPoint3d(0.5 * length, 0.5 * height));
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

    GeometryEdge iEdgeHI = new GeometryLine("iEdgeHI", Mesh.BPV_FF, h, i, nunFactorlessElementsL, Shapes.LINEAR);
    edgesGeometryI.add(iEdgeHI);
    GeometryEdge iEdgeID = new GeometryLine("iEdgeID", Mesh.BPV_FF, i, d, nunFactorlessElementsL, Shapes.LINEAR);
    edgesGeometryI.add(iEdgeID);
    GeometryEdge iEdgeBI = new GeometryLine("iEdgeBI", Mesh.BPV_FF, b, i, nunFactorlessElementsH, Shapes.LINEAR);
    edgesGeometryI.add(iEdgeBI);
    GeometryEdge iEdgeIF = new GeometryLine("iEdgeIF", Mesh.BPV_FF, i, f, nunFactorlessElementsH, Shapes.LINEAR);
    edgesGeometryI.add(iEdgeIF);

    // Instantiating geometry surfaces:

    ArrayList<GeometrySurface> surfacesGeometryI = new ArrayList<GeometrySurface>();
    GeometrySurface iSurfaceABIH = new GeometrySurface("iSurfaceABIH", Mesh.BPV_FF, edgeAB, iEdgeBI, iEdgeHI, edgeHA,
        +1, +1, -1, +1);
    surfacesGeometryI.add(iSurfaceABIH);
    GeometrySurface iSurfaceBCDI = new GeometrySurface("iSurfaceBCDI", Mesh.BPV_FF, edgeBC, edgeCD, iEdgeID, iEdgeBI,
        +1, +1, -1, -1);
    surfacesGeometryI.add(iSurfaceBCDI);
    GeometrySurface iSurfaceHIFG = new GeometrySurface("iSurfaceHIFG", Mesh.BPV_FF, iEdgeHI, iEdgeIF, edgeFG, edgeGH,
        +1, +1, +1, +1);
    surfacesGeometryI.add(iSurfaceHIFG);
    GeometrySurface iSurfaceIDEF = new GeometrySurface("iSurfaceIDEF", Mesh.BPV_FF, iEdgeID, edgeDE, edgeEF, iEdgeIF,
        +1, +1, +1, -1);
    surfacesGeometryI.add(iSurfaceIDEF);

    // Instantiating geometry to mesh:

    FemMesh toMeshI = new FemMesh2D(model, discretizationFactor, cornersGeometryI, edgesGeometryI, surfacesGeometryI);
    femMesh.add(toMeshI);

  }

  @Override
  public void setParticularBoundaryConditions(ArrayList<FemMesh> mesh) {

    Model model = mesh.get(0).getModel();
    FemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(1.0 * length, 0.5 * height),
        Mesh.BPV_FT);
    FemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(0.0 * length, 0.5 * height),
        Mesh.BPV_TT);

  }

  @Override
  public void setUpLoadings(ArrayList<FemMesh> mesh) {

    Model model = mesh.get(0).getModel();

    switch (load) {

    case UNIFORM_TRACTION_I: // Should not be altered.

      double[] dLoadUTp = new double[] { +q, 0.0 };
      double[] dLoadUTm = new double[] { -q, 0.0 };

      FEMLoadings.applyConstantLoadOnEdge(dLoadUTm, Geometry.getGeometryEdge("edgeGH", mesh.get(0).getEdgesGeometry()),
          model);
      FEMLoadings.applyConstantLoadOnEdge(dLoadUTm, Geometry.getGeometryEdge("edgeHA", mesh.get(0).getEdgesGeometry()),
          model);
      FEMLoadings.applyConstantLoadOnEdge(dLoadUTp, Geometry.getGeometryEdge("edgeCD", mesh.get(0).getEdgesGeometry()),
          model);
      FEMLoadings.applyConstantLoadOnEdge(dLoadUTp, Geometry.getGeometryEdge("edgeDE", mesh.get(0).getEdgesGeometry()),
          model);

      break;

    case PURE_BENDING_I: // Should not be altered. ( Prescribed linear varying
                         // horizontal TRACTION along vertical boundaries. )

      double[] pbILoadPBp = new double[] { +q, 0. };
      double[] pbILoadPBn = new double[] { 0., 0. };
      double[] pbILoadPBm = new double[] { -q, 0. };

      FEMLoadings.applyLinearVaryingLoadOnEdge(pbILoadPBp, pbILoadPBn,
          Geometry.getGeometryEdge("edgeGH", mesh.get(0).getEdgesGeometry()), model);
      FEMLoadings.applyLinearVaryingLoadOnEdge(pbILoadPBn, pbILoadPBm,
          Geometry.getGeometryEdge("edgeHA", mesh.get(0).getEdgesGeometry()), model);
      FEMLoadings.applyLinearVaryingLoadOnEdge(pbILoadPBp, pbILoadPBn,
          Geometry.getGeometryEdge("edgeCD", mesh.get(0).getEdgesGeometry()), model);
      FEMLoadings.applyLinearVaryingLoadOnEdge(pbILoadPBn, pbILoadPBm,
          Geometry.getGeometryEdge("edgeDE", mesh.get(0).getEdgesGeometry()), model);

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
  public void setModelIdentification(Model model) {

    model.setLabel(model.getLabel() + "_" + "b" + length.intValue() + "h" + height.intValue());
    setFactorLessCode("" + nunFactorlessElementsL + nunFactorlessElementsH);

  }

  @Override
  public void setUpModelParameters(Model model) {

    model.setGlobalAnalysisModel(new PlaneStress());
    model.setLabel(this.getClass().getSimpleName());

  }

  @Override
  public boolean setUpMaterialParameters(Model model) {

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

}