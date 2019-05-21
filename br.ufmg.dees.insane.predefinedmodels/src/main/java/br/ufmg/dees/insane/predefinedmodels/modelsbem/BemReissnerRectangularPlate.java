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

import br.ufmg.dees.insane.analysismodel.BemPlateReissnerMindlin;
import br.ufmg.dees.insane.fundamentalsolution.ReissnerMindlinPlate;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
import br.ufmg.dees.insane.predefinedmodels.geometry.Geometry;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryCorner;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryEdge;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryLine;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometrySurface;
import br.ufmg.dees.insane.predefinedmodels.loadings.BemLoadings;
import br.ufmg.dees.insane.predefinedmodels.main.SolverPreDefinedModel;
import br.ufmg.dees.insane.predefinedmodels.meshing.AreaMeshingLayer;
import br.ufmg.dees.insane.predefinedmodels.meshing.LineMeshing;
import br.ufmg.dees.insane.predefinedmodels.meshing.Mesh;
import br.ufmg.dees.insane.predefinedmodels.meshing.Shapes;
import br.ufmg.dees.insane.predefinedmodels.meshing.StrayNodes;
import br.ufmg.dees.insane.predefinedmodels.meshingbem.BemMesh;
import br.ufmg.dees.insane.predefinedmodels.meshingbem.BemMesh2D;
import br.ufmg.dees.insane.predefinedmodels.selectors.MaterialSelector;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;

/**
 * BemReissnerRectangularPlate class.
 **/
public class BemReissnerRectangularPlate extends BemModelInstance {

  private static double a = 100.0;

  private static double dE = 25000000.0;
  private static double dNu = 0.25;
  private static double thickness = 0.1 * a;

  // ----------------------------------------------

  private static Double length = 4.0 * a;
  private static Double height = 2.0 * a;

  // ----------------------------------------------

  private static int nunFactorlessElementsLength = 2;
  private static int nunFactorlessElementsHeight = 1;

  // ----------------------------------------------

  @Override
  public void setModelIdentification(BemModel model) {

    model.setLabel(model.getLabel() + "_" + "b" + length.intValue() + "h" + height.intValue());

    setFactorLessCode("" + nunFactorlessElementsLength + nunFactorlessElementsHeight);

  }

  @Override
  public void setUpModelParameters(BemModel model) {

    BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
    pd.setFundamentalSolution(new ReissnerMindlinPlate());
    model.setGlobalAnalysisModel(new BemPlateReissnerMindlin());

    model.setLabel(this.getClass().getSimpleName());

  }

  @Override
  public boolean setUpMaterialParameters(BemModel model) {

    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_LINEAR_ELASTIC_ISOTROPIC)) {
      model.getMaterialsList().get(0).setMaterialValues(Material.ELASTICITY, dE);
      model.getMaterialsList().get(0).setMaterialValues(Material.POISSON, dNu);
      model.getMaterialsList().get(0).setMaterialValues("THICKNESS", thickness);
      return true;
    }

    return false;

  }

  @Override
  public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh, Integer discretizationFactor) {

    // ------------------------------------

    ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();

    GeometryCorner a = new GeometryCorner("a", Mesh.BPV_TTT, new IPoint3d(0.0, 0.0));
    GeometryCorner b = new GeometryCorner("b", Mesh.BPV_FFF, new IPoint3d(length, 0.0));
    GeometryCorner c = new GeometryCorner("c", Mesh.BPV_FFF, new IPoint3d(length, height));
    GeometryCorner d = new GeometryCorner("d", Mesh.BPV_TTT, new IPoint3d(0.0, height));

    cornersGeometryI.add(a);
    cornersGeometryI.add(b);
    cornersGeometryI.add(c);
    cornersGeometryI.add(d);

    ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();

    edgesGeometryI.add(new GeometryLine("A", Mesh.BPV_TTT, d, a, nunFactorlessElementsHeight, Shapes.QUADRATIC));
    edgesGeometryI.add(new GeometryLine("B", Mesh.BPV_FFF, a, b, nunFactorlessElementsLength, Shapes.QUADRATIC));
    edgesGeometryI.add(new GeometryLine("C", Mesh.BPV_FFF, b, c, nunFactorlessElementsHeight, Shapes.QUADRATIC));
    edgesGeometryI.add(new GeometryLine("D", Mesh.BPV_FFF, c, d, nunFactorlessElementsLength, Shapes.QUADRATIC));

    BemMesh boundaryI = new BemMesh2D(model, discretizationFactor, cornersGeometryI, edgesGeometryI);

    // ------------------------------------

    bemMesh.add(boundaryI);

  }

  @Override
  public void setUpLoadings(ArrayList<BemMesh> bemMesh) {

    BemModel model = bemMesh.get(0).getModel();
    ArrayList<GeometryEdge> edgesGeometryI = bemMesh.get(0).getEdgesGeometry();

    // ------------------------------------

    double[] dLoad1 = new double[] { 0.0, 0.0, -a };
    BemLoadings.applyConstantLoad(dLoad1, Geometry.getGeometryEdge("C", edgesGeometryI), model);

    // ------------------------------------

    // double [] qLoad = new double[] { 0.0, 0.0, -a};
    // BEMLoadings.intConstLoad(qLoad, model,
    // BemElement.PRESCRIBED_DUAL_VARIABLE_FIELD);

  }

  @Override
  public void setUpDomainGeometryAndDiscretizationParameters(ArrayList<BemMesh> bemMesh) {

    ArrayList<GeometryEdge> edgesGeometryI = bemMesh.get(0).getEdgesGeometry();
    ArrayList<GeometrySurface> surfacesGeometryI = bemMesh.get(0).getSurfaceGeometry();

    // ------------------------------------

    GeometryEdge rA = Geometry.getGeometryEdge("A", edgesGeometryI);
    GeometryEdge rB = Geometry.getGeometryEdge("B", edgesGeometryI);
    GeometryEdge rC = Geometry.getGeometryEdge("C", edgesGeometryI);
    GeometryEdge rD = Geometry.getGeometryEdge("D", edgesGeometryI);

    AreaMeshingLayer initialLayer = new AreaMeshingLayer(rD.getElementsList());
    AreaMeshingLayer rightLayer = new AreaMeshingLayer(rA.getElementsList());
    AreaMeshingLayer finalLayer = new AreaMeshingLayer(rB.getElementsList());
    AreaMeshingLayer leftLayer = new AreaMeshingLayer(rC.getElementsList());

    GeometrySurface faceA = new GeometrySurface("sA", initialLayer, rightLayer, finalLayer, leftLayer, rA.getElementType());

    surfacesGeometryI.add(faceA);

    // ------------------------------------

  }

  @Override
  public void setUpInternalControlNodesForTests(BemModel model) {

    ArrayList<GeometryEdge> internalNodesGeometricElements = new ArrayList<GeometryEdge>();

    IPoint3d a = new IPoint3d(length / 2, height * 0.999999);
    IPoint3d b = new IPoint3d(length / 2, height / 2);
    IPoint3d c = new IPoint3d(length / 2, height * 0.000001);

    internalNodesGeometricElements.add(new GeometryLine("Vu", a, b));
    internalNodesGeometricElements.add(new GeometryLine("Vb", c, b));

    StrayNodes.meshGeometricElementsForInternalControlPoints(6, 8, model, internalNodesGeometricElements);

  }

  @Override
  public void setModelParticularBoundaryDiscontinuity(ArrayList<BemMesh> boundaryMesh) {

    ArrayList<GeometryEdge> edgesGeometryI = boundaryMesh.get(0).getEdgesGeometry();

    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("B", edgesGeometryI), 1.0, SolverPreDefinedModel.getBoundaryLambda(), SolverPreDefinedModel.getBoundaryLambda());
    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("C", edgesGeometryI), SolverPreDefinedModel.getBoundaryLambda());
    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("D", edgesGeometryI), SolverPreDefinedModel.getBoundaryLambda(), SolverPreDefinedModel.getBoundaryLambda(), 1.0);

  }

}
