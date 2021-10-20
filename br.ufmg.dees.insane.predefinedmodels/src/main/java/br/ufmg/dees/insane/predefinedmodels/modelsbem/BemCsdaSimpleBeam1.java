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


/** This class represents a simple beam, modeled as plane stress, and cells with embedded discontinuity in a central strip. */
public class BemCsdaSimpleBeam1 extends BemModelInstance {

  private static double dE = 25000.0;   //30000.0
  private static double dNu = 0.2;
  private static double ft = 3.0; //3.33;
  private static double gf = 0.10; //0.124

  private static Double l = 1000.0;     // length
  private static Double h = 100.0;      // high
  private static double w = 4.0;        // strip width    5.0
  private static double t = 50.0;       // thickness
  private static double loadSize = 10.0; // load width

  private static int neH = 4;    
  private static int neL = 8; 
  private static int neLoad = 1;
  private static int nCells = 20;

  private static double q = 1000.0;
  //---------------------------------------------
  private static String nodeControl = "7";
  private static int directionControl = 2; 
  private static Double dispTotalFactor = -1.0;  //4
  //private static Double[] dispCtrlParameters = new Double[] { 14., 2., -2.0};

  @Override
  public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh, Integer discretizationFactor) {

    // Instantiating geometry corners:

    ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();

    GeometryCorner c01 = new GeometryCorner("c01", Mesh.BPV_FF, new IPoint3d(-0.5 * l, 0.0));
    GeometryCorner c02 = new GeometryCorner("c02", Mesh.BPV_FF, new IPoint3d(-0.5 * w, 0.0));
    GeometryCorner c03 = new GeometryCorner("c03", Mesh.BPV_FF, new IPoint3d(+0.5 * w, 0.0));
    GeometryCorner c04 = new GeometryCorner("c04", Mesh.BPV_FF, new IPoint3d(+0.5 * l, 0.0));
    cornersGeometryI.add(c01);
    cornersGeometryI.add(c02);
    cornersGeometryI.add(c03);
    cornersGeometryI.add(c04);
    GeometryCorner c05 = new GeometryCorner("c05", Mesh.BPV_FF, new IPoint3d(+0.5 * l, h));
    GeometryCorner c06 = new GeometryCorner("c06", Mesh.BPV_FF, new IPoint3d(+0.5 * loadSize, h));
    GeometryCorner c07 = new GeometryCorner("c07", Mesh.BPV_FF, new IPoint3d(0.0, h));
    GeometryCorner c08 = new GeometryCorner("c08", Mesh.BPV_FF, new IPoint3d(-0.5 * loadSize, h));
    GeometryCorner c09 = new GeometryCorner("c09", Mesh.BPV_FF, new IPoint3d(-0.5 * l, h));
    cornersGeometryI.add(c05);
    cornersGeometryI.add(c06);
    cornersGeometryI.add(c07);
    cornersGeometryI.add(c08);
    cornersGeometryI.add(c09);
    GeometryCorner c10 = new GeometryCorner("c10", new IPoint3d(+0.5 * w, h - w));
    GeometryCorner c11 = new GeometryCorner("c11", new IPoint3d(-0.5 * w, h - w));
    cornersGeometryI.add(c10);
    cornersGeometryI.add(c11);

    
    // Instantiating geometry edges:

    ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();

    GeometryEdge edgeC01C02 = new GeometryLine("edgeC01C02", Mesh.BPV_FF, c01, c02, neL, Shapes.LINEAR);
    GeometryEdge edgeC02C03 = new GeometryLine("edgeC02C03", Mesh.BPV_FF, c02, c03, 1, Shapes.LINEAR);
    GeometryEdge edgeC03C04 = new GeometryLine("edgeC03C04", Mesh.BPV_FF, c03, c04, neL, Shapes.LINEAR);
    GeometryEdge edgeC04C05 = new GeometryLine("edgeC04C05", Mesh.BPV_FF, c04, c05, neH, Shapes.LINEAR);
    GeometryEdge edgeC05C06 = new GeometryLine("edgeC05C06", Mesh.BPV_FF, c05, c06, neL, Shapes.LINEAR);
    GeometryEdge edgeC06C07 = new GeometryLine("edgeC06C07", Mesh.BPV_FF, c06, c07, neLoad, Shapes.LINEAR);
    GeometryEdge edgeC07C08 = new GeometryLine("edgeC07C08", Mesh.BPV_FF, c07, c08, neLoad, Shapes.LINEAR);
    GeometryEdge edgeC08C09 = new GeometryLine("edgeC08C09", Mesh.BPV_FF, c08, c09, neL, Shapes.LINEAR);
    GeometryEdge edgeC09C01 = new GeometryLine("edgeC09C01", Mesh.BPV_FF, c09, c01, neH, Shapes.LINEAR);
    edgesGeometryI.add(edgeC01C02);
    edgesGeometryI.add(edgeC02C03);
    edgesGeometryI.add(edgeC03C04);
    edgesGeometryI.add(edgeC04C05);
    edgesGeometryI.add(edgeC05C06);
    edgesGeometryI.add(edgeC06C07);
    edgesGeometryI.add(edgeC07C08);
    edgesGeometryI.add(edgeC08C09);
    edgesGeometryI.add(edgeC09C01);
    GeometryEdge edgeC03C10 = new GeometryLine("edgeC03C10", c03, c10, nCells, Shapes.LINEAR);
    GeometryEdge edgeC10C11 = new GeometryLine("edgeC10C11", c10, c11, 1, Shapes.LINEAR);
    GeometryEdge edgeC11C02 = new GeometryLine("edgeC11C02", c11, c02, nCells, Shapes.LINEAR);
    edgesGeometryI.add(edgeC03C10);
    edgesGeometryI.add(edgeC10C11);
    edgesGeometryI.add(edgeC11C02);

    
    // Instantiating geometry surfaces:

    ArrayList<GeometrySurface> surfacesGeometryI = new ArrayList<GeometrySurface>();
    GeometrySurface surfA = new GeometrySurface("sA", edgeC02C03, edgeC03C10, edgeC10C11, edgeC11C02, +1, +1, +1, +1);
    surfacesGeometryI.add(surfA);

    // Instantiating geometry to mesh:

    BemMesh toMeshI = new BemMesh2D(model, discretizationFactor, cornersGeometryI, edgesGeometryI, surfacesGeometryI);
    bemMesh.add(toMeshI);

  }

  
  @Override
  public void setParticularBoundaryConditions(ArrayList<BemMesh> mesh) {
    BemModel model = mesh.get(0).getModel();

    // simply supported beam
//    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(-0.5 * l, 0.0), Mesh.BPV_TT);
//    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(+0.5 * l, 0.0), Mesh.BPV_FT);
    
    // restrained faces
    BemMesh.setParticularNodeBoundaryConditionAlongArbitraryLine(model, new IPoint3d(-0.5 * l, 0.0), new IPoint3d(-0.5 * l, h), Mesh.BPV_TT);
    BemMesh.setParticularNodeBoundaryConditionAlongArbitraryLine(model, new IPoint3d(+0.5 * l, 0.0), new IPoint3d(+0.5 * l, h), Mesh.BPV_TT);
    
  }

  
  @Override
  public void setUpLoadings(ArrayList<BemMesh> bemMesh) {
    BemModel model = bemMesh.get(0).getModel();
    double force = q / (loadSize * t);
    double[] dload = new double[] { 0.0, -1.0 * force };
    BemLoadings.applyConstantLoad(dload, Geometry.getGeometryEdge("edgeC06C07", bemMesh.get(0).getEdgesGeometry()), model);
    BemLoadings.applyConstantLoad(dload, Geometry.getGeometryEdge("edgeC07C08", bemMesh.get(0).getEdgesGeometry()), model);
  }

  
  @Override
  public void setModelParticularBoundaryDiscontinuity(ArrayList<BemMesh> bemMesh) {

    ArrayList<GeometryEdge> edgesGeometryI = bemMesh.get(0).getEdgesGeometry();
    double lambda = SolverPreDefinedModel.getBoundaryLambda();
    
    // simply supported beam (discontinuity at support corner nodes and applied load boarders)
    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeC05C06", edgesGeometryI), 1., 1., lambda);
    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeC06C07", edgesGeometryI), lambda, 1., 1.);
    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeC07C08", edgesGeometryI), 1., 1., lambda);
    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeC08C09", edgesGeometryI), lambda, 1., 1.);
    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeC01C02", edgesGeometryI), lambda, 1., 1.);
    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeC03C04", edgesGeometryI), 1., 1., lambda);
    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeC04C05", edgesGeometryI), lambda, 1., 1.);
    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeC09C01", edgesGeometryI), 1., 1., lambda);

    // discontinuity at all corners and applied load boarders)
//    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeC05C06", edgesGeometryI), lambda, 1., lambda);
//    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeC06C07", edgesGeometryI), lambda, 1., 1.);
//    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeC07C08", edgesGeometryI), 1., 1., lambda);
//    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeC08C09", edgesGeometryI), lambda, 1., lambda);
//    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeC09C01", edgesGeometryI), lambda, 1., lambda);
//    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeC01C02", edgesGeometryI), lambda, 1., 1.);
//    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeC03C04", edgesGeometryI), 1., 1., lambda);
//    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("edgeC04C05", edgesGeometryI), lambda, 1., lambda);

  }
  
  
  @Override
  public void activateParticularCells(BemModel model) {
    double tol = w * 0.00001;
    double x1 = (-0.5 * w) - tol;
    double x2 = (+0.5 * w) + tol;
    double y1 = 0.0 - tol;
    double y2 = 0.0 + tol;

    for (int i = 0; i < model.getElementsList().size(); i++) {

      BemElement elem = (BemElement) model.getElementsList().get(i);

      if (elem.isInternal() && !elem.isActive()) {      // if (elem.isInternal()) {

        int count = 0;
        int lastInc = 0;

        for (int j = 0; j < elem.getIncidence().size(); j++) {
          IPoint3d pt = elem.getIncidence().get(j).getNode().getPoint();
          if (pt.getX() > x1 && pt.getX() < x2 && pt.getY() > y1 && pt.getY() < y2) {
            count++;
            lastInc = j;
          }
        }

        
        // ***********************************************************************temporário, para entrar em todas células
//        count = 2;
        // ***************************************************************************** apagar !
        
        
        if (count > 1) {

          elem.setActive(true);
          for (int j = 0; j < elem.getIncidence().size(); j++) {
            ((BemNode) elem.getIncidence().get(j).getNode()).setActive(true);
          }

          
          // trecho temporário, que arbitra face de início de descontinuidade no fundo de cada célula. Esse procedimento
          //  é útil para ativação da descontinuidade em várias céluas simultaneamente, sem o mecanismo de propagação. 
          //  Deve ser apagado, quando o tal mecanismo for implementado!
          // *****************************************************************************
//          if (elem instanceof BemElementWithEmbeddedDiscont) {
//            ArrayList<ElementNode> initDiscontEdge = new ArrayList<ElementNode>();
//            initDiscontEdge.add(elem.getIncidence().get(0));
//            initDiscontEdge.add(elem.getIncidence().get(1));
//            ((BemElementWithEmbeddedDiscont) elem).setGeomIncOfDiscontInitialEdge(initDiscontEdge);
//            ((BemElementWithEmbeddedDiscont) elem).setInitDiscontPos(0.5);
//          }  
          // ***************************************************************************** O trecho abaixo deve ser "descomentado"
          
          if (elem instanceof BemElementWithEmbeddedDiscont) {
            ArrayList<ElementNode> initDiscontEdge = new ArrayList<ElementNode>();
            if (lastInc == 0) {
              initDiscontEdge.add(elem.getIncidence().get(elem.getIncidence().size() - 1));
            } else {
              initDiscontEdge.add(elem.getIncidence().get(lastInc - 1));
            }
            initDiscontEdge.add(elem.getIncidence().get(lastInc));
            ((BemElementWithEmbeddedDiscont) elem).setGeomIncOfDiscontInitialEdge(initDiscontEdge);
            ((BemElementWithEmbeddedDiscont) elem).setInitDiscontPos(0.5);
          }
          
       // *****************************************************************************
          
        }
      }
    }
  }

  
  @Override
  public void setDifferentMaterialOnNodesDgn(BemModel model) {

  }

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
//    model.setCellGenCrit(new CellWithEmbeddedDiscontinuityGenerationCriteria());
  }

  @Override
  public boolean setUpMaterialParameters(BemModel model) {

    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_LINEAR_ELASTIC_ISOTROPIC)) {
      MaterialSelector.setLinearElastic(model, 0, dE, dNu);
      return true;
    }
    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_ELASTOPLASTIC_VON_MISES)) {
      double[] param = new double[] { 1e10, -0.10 * dE };
      MaterialSelector.setLinearVonMises(model, 0, dE, dNu, param);
      return true;
    }
    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_SIMO_JU)) {
      double[] param = new double[] { (ft / Math.sqrt(dE)), 0.999, 15.0 };
      MaterialSelector.setExponentialSimoJu(model, 0, dE, dNu, param);
      return true;
    }
    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_SIMO_JU_WITH_STRONG_DISCONT) || SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_OLIVER_WITH_STRONG_DISCONT)) {
      // params[0] = Gf, params[1] = ro, params[2] = k, params[3] = beta.
      // If sd = true, strong discontinuity regime directly begins after
      // the elastic regime and no bifurcation analysis is performed.
      boolean sd = true;
      double[] param = new double[] { gf, (ft / Math.sqrt(dE)), 0.01, 0.9 };
      MaterialSelector.setExponentialForCsdaSimoJu(model, 0, dE, dNu, param, sd);
      return true;
    }
    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_CARREIRA_CHU_BOONE_INGRAFFEA)) {
      double[] param = new double[] { gf, 40.0, 0.0, 10.0 * ft, ft, 0.0, 0.002 };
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
  
  
  
  
}     //.  end  BemCsdaSimpleBeam1