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
public class FEM_RectangularStrip2 extends FEMModelInstance {

  // ----------------------------------------------

  private static double a = 1000.0;

  private static double dE = 10.0 * a;
  private static double dNu = 0.2;

  private static Double length = 2.0 * a;
  private static Double height = 1.0 * a;

  private static int nunFactorlessElementsL = 2;
  private static int nunFactorlessElementsH = 1;

  private static double q = 1.0 * a;

  private static double[] matVonParams0 = new double[] { 0.5 * a, -0.10 * dE };
  private static double[] matVonParams1 = new double[] { 0.5 * a, -0.09 * dE };

  private static double[] matMazParams0 = new double[] { 0.00011, 0.99, 1500.0 };
  private static double[] matMazParams1 = new double[] { 0.00008, 0.99, 1500.0 };

  private static Double[] dispCtrlParameters = new Double[] { 2., 1., +0.006 * a };

  private static RectangularStripLoads load = RectangularStripLoads.UNIFORM_TRACTION_I;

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
    GeometryCorner a = new GeometryCorner("a", Mesh.BPV_TF, new IPoint3d(0.0 * length, 0.0 * height));
    cornersGeometryI.add(a);
    GeometryCorner b = new GeometryCorner("b", Mesh.BPV_FF, new IPoint3d(1.0 * length, 0.0 * height));
    cornersGeometryI.add(b);
    GeometryCorner c = new GeometryCorner("c", Mesh.BPV_FF, new IPoint3d(1.0 * length, 0.5 * height));
    cornersGeometryI.add(c);
    GeometryCorner d = new GeometryCorner("d", Mesh.BPV_FF, new IPoint3d(1.0 * length, 1.0 * height));
    cornersGeometryI.add(d);
    GeometryCorner e = new GeometryCorner("e", Mesh.BPV_TF, new IPoint3d(0.0 * length, 1.0 * height));
    cornersGeometryI.add(e);
    GeometryCorner f = new GeometryCorner("f", Mesh.BPV_TF, new IPoint3d(0.0 * length, 0.5 * height));
    cornersGeometryI.add(f);

    // Instantiating geometry edges:

    ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();
    GeometryEdge edgeEF = new GeometryLine("edgeEF", Mesh.BPV_TF, e, f, nunFactorlessElementsH, Shapes.LINEAR);
    edgesGeometryI.add(edgeEF);
    GeometryEdge edgeFA = new GeometryLine("edgeFA", Mesh.BPV_TF, f, a, nunFactorlessElementsH, Shapes.LINEAR);
    edgesGeometryI.add(edgeFA);
    GeometryEdge edgeAB = new GeometryLine("edgeAB", Mesh.BPV_FF, a, b, nunFactorlessElementsL, Shapes.LINEAR);
    edgesGeometryI.add(edgeAB);
    GeometryEdge edgeBC = new GeometryLine("edgeBC", Mesh.BPV_FF, b, c, nunFactorlessElementsH, Shapes.LINEAR);
    edgesGeometryI.add(edgeBC);
    GeometryEdge edgeCD = new GeometryLine("edgeCD", Mesh.BPV_FF, c, d, nunFactorlessElementsH, Shapes.LINEAR);
    edgesGeometryI.add(edgeCD);
    GeometryEdge edgeDE = new GeometryLine("edgeDE", Mesh.BPV_FF, d, e, nunFactorlessElementsL, Shapes.LINEAR);
    edgesGeometryI.add(edgeDE);

    GeometryEdge iEdgeFC = new GeometryLine("iEdgeFC", Mesh.BPV_FF, f, c, nunFactorlessElementsL, Shapes.LINEAR);
    edgesGeometryI.add(iEdgeFC);

    // Instantiating geometry surfaces:

    ArrayList<GeometrySurface> surfacesGeometryI = new ArrayList<GeometrySurface>();
    GeometrySurface iSurfaceABCF = new GeometrySurface("iSurfaceABCF", Mesh.BPV_FF, edgeAB, edgeBC, iEdgeFC, edgeFA, +1,
        +1, -1, +1);
    surfacesGeometryI.add(iSurfaceABCF);
    GeometrySurface iSurfaceFCDE = new GeometrySurface("iSurfaceFCDE", Mesh.BPV_FF, iEdgeFC, edgeCD, edgeDE, edgeEF, +1,
        +1, +1, +1);
    surfacesGeometryI.add(iSurfaceFCDE);

    // Instantiating geometry to mesh:

    FemMesh toMeshI = new FemMesh2D(model, discretizationFactor, cornersGeometryI, edgesGeometryI, surfacesGeometryI);
    femMesh.add(toMeshI);

  }

  @Override
  public void setParticularBoundaryConditions(ArrayList<FemMesh> mesh) {

    Model model = mesh.get(0).getModel();
    FemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(0.0 * length, 0.5 * height),
        Mesh.BPV_TT);

  }

  @Override
  public void setUpLoadings(ArrayList<FemMesh> mesh) {

    Model model = mesh.get(0).getModel();

    switch (load) {

    case UNIFORM_TRACTION_I: // Should not be altered.

      double[] dLoadUTp = new double[] { +q, 0.0 };

      FEMLoadings.applyConstantLoadOnEdge(dLoadUTp, Geometry.getGeometryEdge("edgeBC", mesh.get(0).getEdgesGeometry()),
          model);
      FEMLoadings.applyConstantLoadOnEdge(dLoadUTp, Geometry.getGeometryEdge("edgeCD", mesh.get(0).getEdgesGeometry()),
          model);

      break;

    case PURE_BENDING_I: // Should not be altered. ( Prescribed linear varying
                         // horizontal TRACTION along vertical boundaries. )

      double[] pbILoadPBp = new double[] { +q, 0. };
      double[] pbILoadPBn = new double[] { 0., 0. };
      double[] pbILoadPBm = new double[] { -q, 0. };

      FEMLoadings.applyLinearVaryingLoadOnEdge(pbILoadPBp, pbILoadPBn,
          Geometry.getGeometryEdge("edgeBC", mesh.get(0).getEdgesGeometry()), model);
      FEMLoadings.applyLinearVaryingLoadOnEdge(pbILoadPBn, pbILoadPBm,
          Geometry.getGeometryEdge("edgeCD", mesh.get(0).getEdgesGeometry()), model);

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
  public void setDifferentMaterial(Model model) {

    // double dx = 0.0323;
    //
    // double xi = (length / 2.0) - (length * dx);
    // double xf = (length / 2.0) + (length * dx);
    //
    // ListIterator<Node> nodesList = model.getNodesList().listIterator();
    // while (nodesList.hasNext()) {
    //
    // Node node = nodesList.next();
    //
    // if (node.getPoint().getX() > xi && node.getPoint().getX() < xf) {
    //
    // ArrayList<Element> ne = FemMesh.getNodeElements(model, node);
    //
    // for (Element e : ne) {
    //
    // if (model.getMaterialsList().get(1) != null) {
    //
    // PrescribedDegeneration dgn = new PrescribedDegeneration();
    // dgn.setOriginalLabel("PrescribedDegeneration");
    // dgn.setMaterial(model.getMaterialsList().get(1));
    // e.getDegenerations().clear();
    // e.addDegeneration(dgn);
    //
    // }
    //
    // }
    //
    // }
    //
    // }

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
