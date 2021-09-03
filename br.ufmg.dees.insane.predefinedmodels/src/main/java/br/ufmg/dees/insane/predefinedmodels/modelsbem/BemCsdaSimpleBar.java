package br.ufmg.dees.insane.predefinedmodels.modelsbem;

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

import br.ufmg.dees.insane.analysismodel.BemPlaneStress;
import br.ufmg.dees.insane.fundamentalsolution.Kelvin2DPlaneStress;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.element.BemElementWithEmbeddedDiscont;
import br.ufmg.dees.insane.model.bemmodel.element.CellActivatorCriteria;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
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
import br.ufmg.dees.insane.predefinedmodels.meshingbem.BemMesh;
import br.ufmg.dees.insane.predefinedmodels.meshingbem.BemMesh2D;
import br.ufmg.dees.insane.predefinedmodels.selectors.IterativeStrategySelector;
import br.ufmg.dees.insane.predefinedmodels.selectors.MaterialSelector;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;


/** This class represents a simple bar, modeled as plane stress, and cells with embedded discontinuity. 
 *  Left side has restrained displacement, and the load is applied at the right side. A central strip
 *   is discretized into cells */

public class BemCsdaSimpleBar extends BemModelInstance {

  private static double dE = 100.0; //25000.0
  private static double dNu = 0.0;  //0.2

  private static double ft = 1.0;  //3.0
  private static double gf = 0.02;   //0.50

  private static Double l = 1.0;            //300 comprimento
  private static Double h = 1.0;             //50 altura
  private static double w = 0.2;              //5 strip width
  private static double b = (l - w) / 4.0;    // distancia de pto de divisão até a strip
  private static double t = 1.0;             //25 espessura

  private static int neL = 4;   // num elem entre corner e 1a divisao
  private static int neB = 4;   // num elem entre 1a divisao e strip
  private static int neW = 1;   // num elem dentro da strip
  private static int neH = 4;   // num elem borda vertical
  private static int neHim = 6; // núm células

  private static double q = 1.0;
  // ----------------------------------------------
  private static boolean tensionLoad = true;
  private static Double f1 = q / (h * t);
  private static boolean shearLoad = false;
  private static Double f2 = q / (h * t);
  // ----------------------------------------------

  private static String nodeControl = "6E17";  // 6
  private static int directionControl = 1; 
  private static Double dispTotalFactor = +0.1; 
//  private static Double[] dispCtrlParameters = new Double[] { 5., 1., +1.0 };

  // ---------------------------------------------------------------------------------------------------------------

  @Override
  public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh, Integer discretizationFactor) {

    // Instantiating geometry corners:

    ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();

    GeometryCorner c01 = new GeometryCorner("c01", Mesh.BPV_FF, new IPoint3d(0.0, 0.0)); cornersGeometryI.add(c01);
    GeometryCorner c02 = new GeometryCorner("c02", Mesh.BPV_FF, new IPoint3d(0.5 * (l - w) - b, 0.0)); cornersGeometryI.add(c02);
    GeometryCorner c03 = new GeometryCorner("c03", Mesh.BPV_FF, new IPoint3d(0.5 * (l - w), 0.0)); cornersGeometryI.add(c03);
    GeometryCorner c04 = new GeometryCorner("c04", Mesh.BPV_FF, new IPoint3d(0.5 * (l + w), 0.0)); cornersGeometryI.add(c04);
    GeometryCorner c05 = new GeometryCorner("c05", Mesh.BPV_FF, new IPoint3d(0.5 * (l + w) + b, 0.0)); cornersGeometryI.add(c05);
    GeometryCorner c06 = new GeometryCorner("c06", Mesh.BPV_FF, new IPoint3d(l, 0.0)); cornersGeometryI.add(c06);
    GeometryCorner c07 = new GeometryCorner("c07", Mesh.BPV_FF, new IPoint3d(l, h)); cornersGeometryI.add(c07);
    GeometryCorner c08 = new GeometryCorner("c08", Mesh.BPV_FF, new IPoint3d(0.5 * (l + w) + b, h)); cornersGeometryI.add(c08);
    GeometryCorner c09 = new GeometryCorner("c09", Mesh.BPV_FF, new IPoint3d(0.5 * (l + w), h)); cornersGeometryI.add(c09);
    GeometryCorner c10 = new GeometryCorner("c10", Mesh.BPV_FF, new IPoint3d(0.5 * (l - w), h)); cornersGeometryI.add(c10);
    GeometryCorner c11 = new GeometryCorner("c11", Mesh.BPV_FF, new IPoint3d(0.5 * (l - w) - b, h)); cornersGeometryI.add(c11);
    GeometryCorner c12 = new GeometryCorner("c12", Mesh.BPV_FF, new IPoint3d(0.0, h)); cornersGeometryI.add(c12);

    // Instantiating geometry edges:

    ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();

    GeometryEdge edgeC01C02 = new GeometryLine("edgeC01C02", Mesh.BPV_FF, c01, c02, neL, Shapes.LINEAR); edgesGeometryI.add(edgeC01C02);
    GeometryEdge edgeC02C03 = new GeometryLine("edgeC02C03", Mesh.BPV_FF, c02, c03, neB, Shapes.LINEAR); edgesGeometryI.add(edgeC02C03);
    GeometryEdge edgeC03C04 = new GeometryLine("edgeC03C04", Mesh.BPV_FF, c03, c04, neW, Shapes.LINEAR); edgesGeometryI.add(edgeC03C04);
    GeometryEdge edgeC04C05 = new GeometryLine("edgeC04C05", Mesh.BPV_FF, c04, c05, neB, Shapes.LINEAR); edgesGeometryI.add(edgeC04C05);
    GeometryEdge edgeC05C06 = new GeometryLine("edgeC05C06", Mesh.BPV_FF, c05, c06, neL, Shapes.LINEAR); edgesGeometryI.add(edgeC05C06);
    GeometryEdge edgeC06C07 = new GeometryLine("edgeC06C07", Mesh.BPV_FF, c06, c07, neH, Shapes.LINEAR); edgesGeometryI.add(edgeC06C07);
    GeometryEdge edgeC07C08 = new GeometryLine("edgeC07C08", Mesh.BPV_FF, c07, c08, neL, Shapes.LINEAR); edgesGeometryI.add(edgeC07C08);
    GeometryEdge edgeC08C09 = new GeometryLine("edgeC08C09", Mesh.BPV_FF, c08, c09, neB, Shapes.LINEAR); edgesGeometryI.add(edgeC08C09);
    GeometryEdge edgeC09C10 = new GeometryLine("edgeC09C10", Mesh.BPV_FF, c09, c10, neW, Shapes.LINEAR); edgesGeometryI.add(edgeC09C10);
    GeometryEdge edgeC10C11 = new GeometryLine("edgeC10C11", Mesh.BPV_FF, c10, c11, neB, Shapes.LINEAR); edgesGeometryI.add(edgeC10C11);
    GeometryEdge edgeC11C12 = new GeometryLine("edgeC11C12", Mesh.BPV_FF, c11, c12, neL, Shapes.LINEAR); edgesGeometryI.add(edgeC11C12);
    GeometryEdge edgeC12C01 = new GeometryLine("edgeC12C01", Mesh.BPV_TT, c12, c01, neH, Shapes.LINEAR); edgesGeometryI.add(edgeC12C01);

//    GeometryEdge edgeC02C11 = new GeometryLine("edgeC02C11", c02, c11, neHim, Shapes.LINEAR); edgesGeometryI.add(edgeC02C11);
    GeometryEdge edgeC03C10 = new GeometryLine("edgeC03C10", c03, c10, neHim, Shapes.LINEAR); edgesGeometryI.add(edgeC03C10);
    GeometryEdge edgeC04C09 = new GeometryLine("edgeC04C09", c04, c09, neHim, Shapes.LINEAR); edgesGeometryI.add(edgeC04C09);
//    GeometryEdge edgeC05C08 = new GeometryLine("edgeC05C08", c05, c08, neHim, Shapes.LINEAR); edgesGeometryI.add(edgeC05C08);

    // Instantiating geometry surfaces:

    ArrayList<GeometrySurface> surfacesGeometryI = new ArrayList<GeometrySurface>();

    //    GeometrySurface sA = new GeometrySurface("sA", edgeC02C03, edgeC03C10, edgeC10C11, edgeC02C11, +1, +1, +1, -1); surfacesGeometryI.add(sA);
    //    GeometrySurface sB = new GeometrySurface("sB", edgeC04C05, edgeC05C08, edgeC08C09, edgeC04C09, +1, +1, +1, -1); surfacesGeometryI.add(sB);
    GeometrySurface sC = new GeometrySurface("sC", edgeC03C04, edgeC04C09, edgeC09C10, edgeC03C10, +1, +1, +1, -1); surfacesGeometryI.add(sC);

    // Instantiating geometry to mesh:

    BemMesh toMeshI = new BemMesh2D(model, discretizationFactor, cornersGeometryI, edgesGeometryI, surfacesGeometryI);
    bemMesh.add(toMeshI);

  }

  @Override
  public void setParticularBoundaryConditions(ArrayList<BemMesh> mesh) {

    BemModel model = mesh.get(0).getModel();
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(0.0, 0.0), Mesh.BPV_TT);
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(0.0, h), Mesh.BPV_TT);
  }

 
//  @Override
//  public void setUpLoadings(ArrayList<BemMesh> bemMesh) {
//    BemModel model = bemMesh.get(0).getModel();
//    ArrayList<GeometryEdge> boundaryGeometry = bemMesh.get(0).getEdgesGeometry();
//    double force = q / (w * t);
//    double[] dload = new double[] {0.0, -1.0 * force};
//    BemLoadings.applyConstantLoad(dload, Geometry.getGeometryEdge("edgeC09C10", boundaryGeometry), model);
//  }
  
  @Override
  public void setUpLoadings(ArrayList<BemMesh> bemMesh) {

    BemModel model = bemMesh.get(0).getModel();
    ArrayList<GeometryEdge> boundaryGeometry = bemMesh.get(0).getEdgesGeometry();

    if (tensionLoad) {
      double[] deadLoad1 = new double[] { f1, 0.0 };
      BemLoadings.applyConstantLoad(deadLoad1, Geometry.getGeometryEdge("edgeC06C07", boundaryGeometry), model);
    } else if (shearLoad) {
      double[] deadLoad2 = new double[] { 0.0, f2 };
      BemLoadings.applyConstantLoad(deadLoad2, Geometry.getGeometryEdge("edgeC06C07", boundaryGeometry), model);
    } else {
      System.out.println("\n\n @----> Load type error, on BemCsda3SimpleDBar ! \n\n");
    }
  }  // ------------------------ end setUpLoadings
  
  
  
  
  @Override
  public void activateParticularCells(BemModel model) {

    double tol = w * 0.0001;
    double x1 = 0.5 * (l - w) - tol;
    double x2 = 0.5 * (l + w) + tol;
    double y1 = 0.0 - tol;
    double y2 = 0.0 + tol;

    for (int i = 0; i < model.getElementsList().size(); i++) {

      BemElement elem = (BemElement) model.getElementsList().get(i);

      if (elem.isInternal()) {                                                      //@ if (elem.isInternal() && !elem.isActive()) {
        int count = 0;
        int lastInc = 0;
        for (int j = 0; j < elem.getIncidence().size(); j++) {
          IPoint3d p = elem.getIncidence().get(j).getNode().getPoint();
          if (p.getX() > x1 && p.getX() < x2 && p.getY() > y1 && p.getY() < y2) {
            count++;
            lastInc = j;
          }
        }
        

        // *********************************************temporário, para entrar em todas células
        count = 2;
        // **************************************************************************** a apagar!

        if (count > 1) {

          elem.setActive(true);
          for (int j = 0; j < elem.getIncidence().size(); j++) {
            ((BemNode) elem.getIncidence().get(j).getNode()).setActive(true);
          }

          // trecho temporário, que arbitra ponto de início de descontinuidade no fundo de cada célula. Esse procedimento
          //  é útil para uso de várias céluas simultaneamente, sem o mecanismo de propagação. 
          //  Deve ser apagado, quando tal mecanismo for implementado!
          // *****************************************************************************
          if (elem instanceof BemElementWithEmbeddedDiscont) {
            ArrayList<ElementNode> initDiscontEdge = new ArrayList<ElementNode>();
            initDiscontEdge.add(elem.getIncidence().get(0));
            initDiscontEdge.add(elem.getIncidence().get(1));
            ((BemElementWithEmbeddedDiscont) elem).setGeomIncOfDiscontInitialEdge(initDiscontEdge);
            ((BemElementWithEmbeddedDiscont) elem).setInitDiscontPos(0.5);
          }  
          // ******************************************************************* e o trecho abaixo deve ser "descomentado"
          
//          if (elem instanceof BemElementWithEmbeddedDiscont) {
//            ArrayList<ElementNode> initDiscontEdge = new ArrayList<ElementNode>();
//            if (lastInc == 0) {
//              initDiscontEdge.add(elem.getIncidence().get(elem.getIncidence().size() - 1));
//            } else {
//              initDiscontEdge.add(elem.getIncidence().get(lastInc - 1));
//            }
//            initDiscontEdge.add(elem.getIncidence().get(lastInc));
//            ((BemElementWithEmbeddedDiscont) elem).setGeomIncOfDiscontInitialEdge(initDiscontEdge);
//            ((BemElementWithEmbeddedDiscont) elem).setInitDiscontPos(0.5);
//          }
        }
      }
    }
  }

  @Override
  public void setDifferentMaterialOnNodesDgn(BemModel model) {

  }

  // ---------------------------------------------------------------------------------------------------------------

  @Override
  public void setModelIdentification(BemModel model) {

    model.setLabel(model.getLabel() + "_" + "l" + l.intValue() + "h" + h.intValue() + "w" + (int) w);
    setFactorLessCode("");

  }

  @Override
  public void setUpModelParameters(BemModel model) {

    ((BemProblemDriver) model.getProblemDriver()).setFundamentalSolution(new Kelvin2DPlaneStress());
    model.setGlobalAnalysisModel(new BemPlaneStress());
    model.setLabel(this.getClass().getSimpleName());
    model.setCellGenCrit(new CellActivatorCriteria());
  }

  @Override
  public boolean setUpMaterialParameters(BemModel model) {

    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_LINEAR_ELASTIC_ISOTROPIC)) {
      MaterialSelector.setLinearElastic(model, 0, dE, dNu);
      return true;
    }
    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_ELASTOPLASTIC_VON_MISES)) {
      double[] param = new double[] { 3.0, +0.10 * dE };
      MaterialSelector.setLinearVonMises(model, 0, dE, dNu, param);
      return true;
    }
    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_SIMO_JU) || SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_OLIVER)) {
      double[] param = new double[] {(ft / Math.sqrt(dE)), 1.0, ((ft / Math.sqrt(dE)) * 0.01 / gf)};
      MaterialSelector.setExponentialSimoJu(model, 0, dE, dNu, param);
      return true;
    }
    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_SIMO_JU_WITH_STRONG_DISCONT) || SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_OLIVER_WITH_STRONG_DISCONT)) {
      // params[0] = Gf, params[1] = ro, params[2] = k, params[3] = beta.
      // If sd = true, strong discontinuity regime directly begins after the elastic regime and no bifurcation analysis is performed.
      boolean sd = true;
      double[] param = new double[] {gf, (ft / Math.sqrt(dE)), 0.01, 0.9};    //  {gf, (ft / Math.sqrt(dE)), 0.01, 0.9}
      MaterialSelector.setExponentialForCsdaSimoJu(model, 0, dE, dNu, param, sd);
      return true;
    }
    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_CARREIRA_CHU_BOONE_INGRAFFEA)) {
      double[] param = new double[] {gf, 40.0, 0.0, 10.0 * ft, ft, 0.0, 0.002};
      MaterialSelector.setCarreiaIngraffea(model, 0, dE, dNu, param);
      return true;
    }
    return false;
  }

  
//  @Override
//  public boolean setIterativeStrategyParameters(StaticEquilibriumPath solution) {
//
//    if (SolverPreDefinedModel.getIterativeStrategy().equals(IterativeStrategySelector.DISPLACEMENT_CONTROL)) {
//      IterativeStrategySelector.setUpDisplacementControlIterativeStrategy(solution, dispCtrlParameters);
//      return true;
//    }
//    return false;
//  }
  
  @Override
  public boolean setIterativeStrategyParameters(StaticEquilibriumPath solution) {

    if (SolverPreDefinedModel.getIterativeStrategy().equals(IterativeStrategySelector.DISPLACEMENT_CONTROL)) {
      IterativeStrategySelector.setUpDisplacementControlIterativeStrategy(solution, nodeControl, directionControl, dispTotalFactor);
      return true;
    }
    return false;
  }

  @Override
  public void setModelParticularBoundaryDiscontinuity(ArrayList<BemMesh> bemMesh) {

    ArrayList<GeometryEdge> edgesGeometryI = bemMesh.get(0).getEdgesGeometry();
    double lambda = SolverPreDefinedModel.getBoundaryLambda();
    
//    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeAB", edgesGeometryI), 1., SolverPreDefinedModel.getBoundaryLambda(), SolverPreDefinedModel.getBoundaryLambda());
//    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeBC", edgesGeometryI), SolverPreDefinedModel.getBoundaryLambda());
//  LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeCD", edgesGeometryI), SolverPreDefinedModel.getBoundaryLambda());
//  LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeDA", edgesGeometryI), SolverPreDefinedModel.getBoundaryLambda(), SolverPreDefinedModel.getBoundaryLambda(), 1.);

    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeC12C01", edgesGeometryI), lambda);
    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeC06C07", edgesGeometryI), lambda);
    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeC01C02", edgesGeometryI), lambda, 1., 1.);
    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeC11C12", edgesGeometryI), 1., 1., lambda);
    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeC05C06", edgesGeometryI), 1., 1., lambda);
    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeC07C08", edgesGeometryI), lambda, 1., 1.);

  }
  
  
  
}
