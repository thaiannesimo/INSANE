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
import br.ufmg.dees.insane.predefinedmodels.loadings.FemLoadings;
import br.ufmg.dees.insane.predefinedmodels.main.Solver;
import br.ufmg.dees.insane.predefinedmodels.meshing.Mesh;
import br.ufmg.dees.insane.predefinedmodels.meshing.Shapes;
import br.ufmg.dees.insane.predefinedmodels.meshingfem.FemMesh;
import br.ufmg.dees.insane.predefinedmodels.meshingfem.FemMesh2D;
import br.ufmg.dees.insane.predefinedmodels.modelsbem.BemRectangularStrip1.RectangularStripLoads;
import br.ufmg.dees.insane.predefinedmodels.selectors.IterativeStrategySelector;
import br.ufmg.dees.insane.predefinedmodels.selectors.MaterialSelector;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;

/** A class to represent a rectangular strip under traction. */
public class FemRectangularStrip4 extends FemModelInstance {

  // ----------------------------------------------

  private static double a = 1.0;

  private static double dE = 20000.0 * a;
  private static double dNu = 0.2;
  
  private static double ft = 2.0;
  private static double gf = 0.1;
  private static double chLength = 40.0;

  private static Double length = 100.0 * a;
  private static Double height = 100.0 * a;

  private static int nunFactorlessElementsL = 1;
  private static int nunFactorlessElementsH = 1;

  private static double q = 1.0 * a;

  private static double[] matVonParams0 = new double[] { 2.0 * a, -0.10 * dE };
  private static double[] matVonParams1 = new double[] { 2.0 * a, -0.09 * dE };

  private static double[] matMazParams0 = new double[] { 0.00011, 0.99, 1500.0 };
  private static double[] matMazParams1 = new double[] { 0.00008, 0.99, 1500.0 };
  
  private static double[] matSimoJuParams = new double[] { ft / Math.sqrt(dE), 1.0, 
      chLength * ft / (gf * Math.sqrt(dE))};

  private static Double[] dispCtrlParameters = new Double[] { 2., 1., +0.3 * a };

  private static RectangularStripLoads load = RectangularStripLoads.UNIFORM_TRACTION_I;

  // -----------------------------------------------------------------------------------
  // -----------------------------------------------------------------------------------
  // -----------------------------------------------------------------------------------

  @Override
  public void setUpGeometryAndDiscretizationParameters(Model model, ArrayList<FemMesh> femMesh,
      Integer discretizationFactor) {

    // -----------------------------------------------------------------------------------
    // The essential boundary conditions should not be changed here.
    // If there is an interest in running a similar problem with different
    // essential boundary conditions
    // it is recommended to duplicate this class and change the copy only.
    // -----------------------------------------------------------------------------------

    // Instantiating geometry corners:

    ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();
    GeometryCorner ca = new GeometryCorner("a", Mesh.BPV_TT, 
        new IPoint3d(0.0 * length, 0.0 * height));
    cornersGeometryI.add(ca);
    GeometryCorner cb = new GeometryCorner("b", Mesh.BPV_FT, 
        new IPoint3d(1.0 * length, 0.0 * height));
    cornersGeometryI.add(cb);
    GeometryCorner cc = new GeometryCorner("c", Mesh.BPV_FF, 
        new IPoint3d(1.0 * length, 1.0 * height));
    cornersGeometryI.add(cc);
    GeometryCorner cd = new GeometryCorner("d", Mesh.BPV_TF, 
        new IPoint3d(0.0 * length, 1.0 * height));
    cornersGeometryI.add(cd);

    // Instantiating geometry edges:

    ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();
    GeometryEdge eda = new GeometryLine("edgeDA", Mesh.BPV_TF, cd, ca, 
        nunFactorlessElementsL, Shapes.LINEAR);
    edgesGeometryI.add(eda);
    GeometryEdge eab = new GeometryLine("edgeAB", Mesh.BPV_FT, ca, cb, 
        nunFactorlessElementsL, Shapes.LINEAR);
    edgesGeometryI.add(eab);
    GeometryEdge ebc = new GeometryLine("edgeBC", Mesh.BPV_FF, cb, cc, 
        nunFactorlessElementsH, Shapes.LINEAR);
    edgesGeometryI.add(ebc);
    GeometryEdge ecd = new GeometryLine("edgeCD", Mesh.BPV_FF, cc, cd, 
        nunFactorlessElementsH, Shapes.LINEAR);
    edgesGeometryI.add(ecd);

    // Instantiating geometry surfaces:

    ArrayList<GeometrySurface> surfacesGeometryI = new ArrayList<GeometrySurface>();
    GeometrySurface surface = new GeometrySurface("iSurfaceABCD", 
        eab, ebc, ecd, eda, +1, +1, +1, +1);
    surfacesGeometryI.add(surface);

    // Instantiating geometry to mesh:

    FemMesh toMeshI = new FemMesh2D(model, discretizationFactor, 
        cornersGeometryI, edgesGeometryI, surfacesGeometryI);
    femMesh.add(toMeshI);

  }

  @Override
  public void setParticularBoundaryConditions(ArrayList<FemMesh> mesh) {
  }

  @Override
  public void setUpLoadings(ArrayList<FemMesh> mesh) {

    Model model = mesh.get(0).getModel();

    switch (load) {

      case UNIFORM_TRACTION_I: // Should not be altered.

        double[] load1 = new double[] { q, 0.0 };
        FemLoadings.applyConstantLoadOnEdge(load1, Geometry.getGeometryEdge("edgeBC", 
            mesh.get(0).getEdgesGeometry()), model);

        break;

      case CUSTOMIZED: // Do all changes and tests in loading conditions here:

        // -----------------------------------------------------------------------------------

        break;

      default:
        System.out.print("\n Could not apply load. \n\n");
        throw new UnsupportedOperationException();
    }

  }

  @Override
  public void setDifferentMaterial(Model model) {

    // IPoint3d c = new IPoint3d(0.5 * length, 0.5 * height);
    // double radius = 0.25 * height;
    //
    // ListIterator<Node> nodesList = model.getNodesList().listIterator();
    // while (nodesList.hasNext()) {
    //
    // Node node = nodesList.next();
    //
    // if (node.getPoint().distance(c) < radius) {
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

  // -----------------------------------------------------------------------------------
  // -----------------------------------------------------------------------------------
  // -----------------------------------------------------------------------------------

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
    if (Solver.getMaterial().equals(MaterialSelector.M_SIMO_JU) 
        || Solver.getMaterial().equals(MaterialSelector.M_OLIVER)) {
      MaterialSelector.setExponentialSimoJu(model, 0, dE, dNu, matSimoJuParams);
      return true;
    }

    return false;

  }

  @Override
  public boolean setIterativeStrategyParameters(StaticEquilibriumPath solution) {

    if (Solver.getIterativeStrategy().equals(IterativeStrategySelector.DISPLACEMENT_CONTROL)) {
      IterativeStrategySelector
        .setUpDisplacementControlIterativeStrategy(solution, dispCtrlParameters);
      return true;
    }
    return false;

  }

}