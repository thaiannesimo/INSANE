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
import br.ufmg.dees.insane.predefinedmodels.meshingbem.BemMesh2D;
import br.ufmg.dees.insane.predefinedmodels.selectors.IterativeStrategySelector;
import br.ufmg.dees.insane.predefinedmodels.selectors.MaterialSelector;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;

/**  */
public class BemSimpleTraction extends BemModelInstance {

  // ----------------------------------------------

  private static double a = 1.0;

  private static double dE = 20000.0 * a;
  private static double dNu = 0.2;

  private static Double length = 1.0 * a;
  private static Double height = 1.0 * a;

  private static int nunFactorlessElementsL = 1;
  private static int nunFactorlessElementsH = 1;

  private static double q = 1.0 * a;

  private static double[] matVonParams = new double[] { 0.5 * a, -0.10 * dE };

  private static Double[] dispCtrlParameters = new Double[] { 2., 1., +0.001 * a };

  // ---------------------------------------------------------------------------------------------------------------
  // ---------------------------------------------------------------------------------------------------------------
  // ---------------------------------------------------------------------------------------------------------------

  @Override
  public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh,
      Integer discretizationFactor) {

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
  public void setUpLoadings(ArrayList<BemMesh> mesh) {

    BemModel model = mesh.get(0).getModel();

    double[] dLoad = new double[] { q, 0.0 };
    BemLoadings.applyConstantLoad(dLoad, Geometry.getGeometryEdge("edgeBC", mesh.get(0).getEdgesGeometry()), model);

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
      MaterialSelector.setLinearVonMises(model, 0, dE, dNu, matVonParams);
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
