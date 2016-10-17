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
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.MazarsLemaitreMaterial;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawExponential;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
import br.ufmg.dees.insane.predefinedmodels.geometry.Geometry;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryCorner;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryEdge;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryLine;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometrySurface;
import br.ufmg.dees.insane.predefinedmodels.loadings.BEMLoadings;
import br.ufmg.dees.insane.predefinedmodels.main.Solver;
import br.ufmg.dees.insane.predefinedmodels.meshing.AreaMeshingLayer;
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
public class BEM_DamagedBeam extends BEMModelInstance {

  private static double dE = 20000.0;
  private static double dNu = 0.2;

  // ----------------------------------------------

  private static Double length = 2000.0;
  private static Double height = 300.0;

  private static Double q = 1.0;

  // ----------------------------------------------

  private static int nunFactorlessElementsL = 4;
  private static int nunFactorlessElementsH = 1;

  // ----------------------------------------------

  @Override
  public void setModelIdentification(BemModel model) {

    model.setLabel(model.getLabel() + "_" + "b" + length.intValue() + "h" + height.intValue());

    setFactorLessCode("" + nunFactorlessElementsL + nunFactorlessElementsH);

  }

  @Override
  public void setUpModelParameters(BemModel model) {

    BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
    pd.setFundamentalSolution(new Kelvin2DPlaneStress());
    model.setGlobalAnalysisModel(new BemPlaneStress());

    model.setLabel(this.getClass().getSimpleName());

  }

  @Override
  public boolean setUpMaterialParameters(BemModel model) {

    if (Solver.getMaterial().equals(MaterialSelector.M_LINEAR_ELASTIC_ISOTROPIC)) {
      model.getMaterialsList().get(0).setMaterialValues(Material.ELASTICITY, dE);
      model.getMaterialsList().get(0).setMaterialValues(Material.POISSON, dNu);
      return true;
    }

    if (Solver.getMaterial().equals(MaterialSelector.M_MAZARS_LEMAITRE)) {
      model.getMaterialsList().get(0).setMaterialValues(Material.ELASTICITY, dE);
      model.getMaterialsList().get(0).setMaterialValues(Material.POISSON, dNu);

      DamageLawExponential dLaw1 = new DamageLawExponential();
      dLaw1.setKappa(0.0001);
      dLaw1.setAlpha(1.0);
      dLaw1.setBetha(1790.0);
      ((MazarsLemaitreMaterial) model.getMaterialsList().get(0)).setDamageLaw(dLaw1);

      model.getMaterialsList().get(1).setMaterialValues(Material.ELASTICITY, dE);
      model.getMaterialsList().get(1).setMaterialValues(Material.POISSON, dNu);

      DamageLawExponential dLaw2 = new DamageLawExponential();
      dLaw2.setKappa(0.00008);
      dLaw2.setAlpha(1.0);
      dLaw2.setBetha(1790.0);
      ((MazarsLemaitreMaterial) model.getMaterialsList().get(1)).setDamageLaw(dLaw2);

      return true;
    }

    return false;

  }

  @Override
  public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh,
      Integer discretizationFactor) {

    // ------------------------------------

    ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();

    GeometryCorner a = new GeometryCorner("a", Mesh.BPV_FT, new IPoint3d(0.0, 0.0));
    GeometryCorner b = new GeometryCorner("b", Mesh.BPV_TT, new IPoint3d(length, 0.0));
    GeometryCorner c = new GeometryCorner("c", Mesh.BPV_FF, new IPoint3d(length, height));
    GeometryCorner d = new GeometryCorner("d", Mesh.BPV_FF, new IPoint3d(0.0, height));

    cornersGeometryI.add(a);
    cornersGeometryI.add(b);
    cornersGeometryI.add(c);
    cornersGeometryI.add(d);

    ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();

    edgesGeometryI.add(new GeometryLine("A", Mesh.BPV_FF, d, a, nunFactorlessElementsH, Shapes.LINEAR));
    edgesGeometryI.add(new GeometryLine("B", Mesh.BPV_FF, a, b, nunFactorlessElementsL, Shapes.LINEAR));
    edgesGeometryI.add(new GeometryLine("C", Mesh.BPV_FF, b, c, nunFactorlessElementsH, Shapes.LINEAR));
    edgesGeometryI.add(new GeometryLine("D", Mesh.BPV_FF, c, d, nunFactorlessElementsL, Shapes.LINEAR));

    BemMesh boundaryI = new BemMesh2D(model, discretizationFactor, cornersGeometryI, edgesGeometryI);

    // ------------------------------------

    bemMesh.add(boundaryI);

  }

  @Override
  public void setUpLoadings(ArrayList<BemMesh> bemMesh) {

    BemModel model = bemMesh.get(0).getModel();
    ArrayList<GeometryEdge> edgesGeometryI = bemMesh.get(0).getEdgesGeometry();

    // -----------------------------------------------------------------------------------

    double[] dLoad1 = new double[] { 0.0, -q };
    BEMLoadings.applyConstantLoad(dLoad1, Geometry.getGeometryEdge("D", edgesGeometryI), model);

    // -----------------------------------------------------------------------------------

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

    GeometrySurface faceA = new GeometrySurface("sA", initialLayer, rightLayer, finalLayer, leftLayer,
        rA.getElementType());

    surfacesGeometryI.add(faceA);

    // ------------------------------------

  }

  // @Override
  // public void setParticularBoundaryConditions(ArrayList<BemMesh>
  // boundaryMesh) {
  //
  // BemMesh boundaryI = boundaryMesh.get(0);
  // BemModel model = boundaryI.getModel();
  //
  // BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new
  // IPoint3d(length, 0.5 * height), Mesh.BPV_TT);
  // BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new
  // IPoint3d(0.0, 0.5 * height), Mesh.BPV_FT);
  //
  // }

  @Override
  public void setUpInternalControlNodesForTests(BemModel model) {

    ArrayList<GeometryEdge> internalNodesGeometricElements = new ArrayList<GeometryEdge>();

    IPoint3d al = new IPoint3d(0.0, height / 2.0);
    IPoint3d bm = new IPoint3d(length / 2.0, height / 2.0);
    IPoint3d ar = new IPoint3d(length, height / 2.0);

    IPoint3d rd = new IPoint3d(length / 2.0, 0.0);
    IPoint3d sm = new IPoint3d(length / 2.0, height / 2.0);
    IPoint3d ru = new IPoint3d(length / 2.0, height);

    internalNodesGeometricElements.add(new GeometryLine("HL", al, bm));
    internalNodesGeometricElements.add(new GeometryLine("HR", ar, bm));
    internalNodesGeometricElements.add(new GeometryLine("VD", rd, sm));
    internalNodesGeometricElements.add(new GeometryLine("VU", ru, sm));

    StrayNodes.meshGeometricElementsForInternalControlPoints(3, 10, model, internalNodesGeometricElements);
    // StrayNodes.meshGeometricElementsForInternalControlPointsEvenly(10, model,
    // internalNodesGeometricElements);

  }

  @Override
  public void setModelParticularBoundaryDiscontinuity(ArrayList<BemMesh> bemMesh) {

    ArrayList<GeometryEdge> edgesGeometryI = bemMesh.get(0).getEdgesGeometry();

    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("A", edgesGeometryI), Solver.getBoundaryLambda(),
        Solver.getBoundaryLambda(), 1.0);
    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("B", edgesGeometryI), 1.0, Solver.getBoundaryLambda(),
        Solver.getBoundaryLambda());
    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("C", edgesGeometryI), Solver.getBoundaryLambda());
    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("D", edgesGeometryI), Solver.getBoundaryLambda());

  }

  // @Override
  // public void setDifferentMaterialOnNodesDgn(BemModel model) {
  //
  // double dx = 0.08334;
  //
  // double xi = (length / 2.0) - (length * dx);
  // double xf = (length / 2.0) + (length * dx);
  //
  // double yi = -1.00000 * height;
  // double yf = +0.50001 * height;
  //
  // ListIterator<Node> nodesList = model.getNodesList().listIterator();
  // while (nodesList.hasNext()) {
  //
  // BemNode node = (BemNode) nodesList.next();
  //
  // if (node.getPoint().getX() > xi && node.getPoint().getX() < xf &&
  // node.getPoint().getY() > yi && node.getPoint().getY() < yf) {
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
  //
  // }

  @Override
  public boolean setIterativeStrategyParameters(StaticEquilibriumPath solution) {

    if (Solver.getIterativeStrategy().equals(IterativeStrategySelector.DISPLACEMENT_CONTROL)) {
      double dispTotalFactor = -1.5;
      String nodeControl = "15";
      int directionControl = 2;
      IterativeStrategySelector.setUpDisplacementControlIterativeStrategy(dispTotalFactor, nodeControl,
          directionControl, solution);
      return true;
    }

    // THE NEXT CONTROL METHODS NEED REVISION:

    // if
    // (Solver.getIterativeStrategy().equals(IterativeStrategySelector.STRAIN_CONTROL))
    // {
    // double strainTotalFactor = 0.001;
    // String nodeControl = "8E16";
    // IVector mC = new IVector(3);
    // mC.setElement(0, 1.0);
    // IterativeStrategySelector.setUpStrainControlIterativeStrategy(strainTotalFactor,
    // nodeControl, mC, solution);
    // return true;
    // }
    //
    // if
    // (Solver.getIterativeStrategy().equals(IterativeStrategySelector.DISPLACEMENT_GENERALIZED_CONTROL))
    // {
    // double loadFactor = 19.1; //19.13425
    // IterativeStrategySelector.setUplIterativeStrategy(loadFactor, solution);
    // return true;
    // }
    // if
    // (Solver.getIterativeStrategy().equals(IterativeStrategySelector.ARC_LENGHT_CYLINDRICAL))
    // {
    // double loadFactor = 0.0217;
    // IterativeStrategySelector.setUplIterativeStrategy(loadFactor, solution);
    // return true;
    // }
    // if
    // (Solver.getIterativeStrategy().equals(IterativeStrategySelector.ARC_LENGHT_INITIAL_ORTHOGONAL))
    // {
    // double loadFactor = 0.0188;
    // IterativeStrategySelector.setUplIterativeStrategy(loadFactor, solution);
    // return true;
    // }

    return false;
  }

}
