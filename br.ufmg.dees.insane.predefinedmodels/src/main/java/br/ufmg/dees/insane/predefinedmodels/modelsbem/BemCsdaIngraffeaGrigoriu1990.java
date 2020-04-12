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

import br.ufmg.dees.insane.analysismodel.BemPlaneStrain;
import br.ufmg.dees.insane.analysismodel.BemPlaneStress;
import br.ufmg.dees.insane.fundamentalsolution.Kelvin2DPlaneStrain;
import br.ufmg.dees.insane.fundamentalsolution.Kelvin2DPlaneStress;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.element.BemElementWithEmbeddedDiscont;
import br.ufmg.dees.insane.model.bemmodel.element.BemElementWithEmbeddedDiscontLinearDisplacements;
import br.ufmg.dees.insane.model.bemmodel.element.CellNewIncidenceGenerationCriteriaForConstantCell;
import br.ufmg.dees.insane.model.bemmodel.element.CellNewIncidencesGenerationCriteria;
import br.ufmg.dees.insane.model.bemmodel.element.CellWithEmbeddedDiscontinuityGenerationCriteria;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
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

/** This class represents a three point bending problem of a Notched beam.
 *  Reference: García-alvarez ....
 * */
public class BemCsdaIngraffeaGrigoriu1990 extends BemModelInstance {

// Wu 2018
  private static double dE = 3275.0;
  private static double dNu = 0.35;
  private static double ft = 17.23;
  private static double gf = 0.315;
  
//  private static double dE = 3102.0;
//  private static double dNu = 0.35;
//  private static double ft = 7.0;
//  private static double gf = 0.5;

  private static Double h = 203.2;
  private static Double l = 508.0;
  private static double s = 457.2;
  private static double a = 25.4; //101.6;//76.2;
  private static double d = 152.4;
  private static double w = 1.27; //Wu 2018
  private static double wL = 2.0; //Original
  private static double t = 12.7; //Wu 2018
  
//  private static double lc = 0.4; 
  
  private static double cellSize = w/2;//1.0; 
  
  private static double lx = 0.5; 
  private static double ly = 0.1; 
  
  private static double d0102 = l/2 - s/2;
  private static double d0203 = s/2 - d - w/2;
  private static double d0304 = a;
  private static double d0607 = d - w/2;
  private static double d0708 = s/2;
  private static double d0910 = h;
  private static double d1011 = l/2 - wL/2;
  private static double d1314 = s/2 - wL/2;
  
  private static int discFactor = 4;
  
  private static int neL0102 = 5;
  private static int neL0203 = (int) (discFactor*((neL0102/d0102)*d0203));
  private static int neL0304 = (int) (discFactor*((neL0102/d0102)*d0304));
  private static int neL0405 = 1;
  private static int neL0506 = neL0304;
  private static int neL0607 = (int) (discFactor*((neL0102/d0102)*d0607));
  private static int neL0708 = (int) ((neL0102/d0102)*d0708);
  private static int neL0809 = neL0102;
  private static int neL0910 = (int) ((neL0102/d0102)*d0910);
  private static int neL1011 = (int) ((neL0102/d0102)*d1011);
  private static int neL1112 = 1; 
  private static int neL1213 = 1;
  private static int neL1314 = (int) (discFactor*((neL0102/d0102)*d1314));
  private static int neL1415 = neL0102;
  private static int neL1501 = neL0910;

  private static double q = 1000.0;

//  private static Double[] dispCtrlParameters = new Double[] { 12., 2., -1.524 };
//    private static Double[] dispCtrlParameters = new Double[] { 6., 2., -1.6 };
//  private static Double[] dispCtrlParameters = new Double[] { 6., 2., -1.5 };
  private static Double[] dispCtrlParameters = new Double[] { 6., 1., +1.5 }; //Original
//  private static Double[] dispCtrlParameters = new Double[] { 8., 1., +1.5 }; //Test
  //private static Double[] dispCtrlParameters = new Double[] { 12., 2., -0.5 };

  // --------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------

  @Override
  public void setUpGeometryAndDiscretizationParameters(BemModel model, 
      ArrayList<BemMesh> bemMesh, Integer discretizationFactor) {

    // Instantiating geometry corners:

    ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();

    GeometryCorner c01 = new GeometryCorner("c01", Mesh.BPV_FF, new IPoint3d(-l/2, 0.0)); 
    cornersGeometryI.add(c01);
    
    GeometryCorner c02 = new GeometryCorner("c02", Mesh.BPV_FF, new IPoint3d(-s/2, 0.0));  
    cornersGeometryI.add(c02);
    
    GeometryCorner c03 = new GeometryCorner("c03", Mesh.BPV_FF, new IPoint3d(-d-w/2, 0.0)); 
    cornersGeometryI.add(c03);
    
    GeometryCorner c04 = new GeometryCorner("c04", Mesh.BPV_FF, new IPoint3d(-d-w/2, a)); 
    cornersGeometryI.add(c04);
    
    GeometryCorner c05 = new GeometryCorner("c05", Mesh.BPV_FF, new IPoint3d(-d+w/2, a)); 
    cornersGeometryI.add(c05);
    
//    GeometryCorner c04 = new GeometryCorner("c04", Mesh.BPV_FF, new IPoint3d(-d-w/2, a)); 
//    cornersGeometryI.add(c04);
//    
//    GeometryCorner c05 = new GeometryCorner("c05", Mesh.BPV_FF, new IPoint3d(-d+w/2, a)); 
//    cornersGeometryI.add(c05);
//    
//    
//    GeometryCorner c18 = new GeometryCorner("c18", Mesh.BPV_FF, new IPoint3d(-d-cellSize/2, a)); 
//    cornersGeometryI.add(c18);
//    
//    GeometryCorner c19 = new GeometryCorner("c19", Mesh.BPV_FF, new IPoint3d(-d+cellSize/2, a)); 
//    cornersGeometryI.add(c19);
    
    
    GeometryCorner c06 = new GeometryCorner("c06", Mesh.BPV_FF, new IPoint3d(-d+w/2, 0.0)); 
    cornersGeometryI.add(c06);
    
    GeometryCorner c07 = new GeometryCorner("c07", Mesh.BPV_FF, new IPoint3d(0.0, 0.0)); 
    cornersGeometryI.add(c07);
    
    GeometryCorner c08 = new GeometryCorner("c08", Mesh.BPV_FF, new IPoint3d(+s/2, 0.0)); 
    cornersGeometryI.add(c08);
    
    GeometryCorner c09 = new GeometryCorner("c09", Mesh.BPV_FF, new IPoint3d(+l/2, 0.0)); 
    cornersGeometryI.add(c09);
    
    GeometryCorner c10 = new GeometryCorner("c10", Mesh.BPV_FF, new IPoint3d(+l/2, h)); 
    cornersGeometryI.add(c10);
    
    GeometryCorner c11 = new GeometryCorner("c11", Mesh.BPV_FF, new IPoint3d(+wL/2, h)); 
    cornersGeometryI.add(c11);
    
    GeometryCorner c12 = new GeometryCorner("c12", Mesh.BPV_FF, new IPoint3d(0.0, h)); 
    cornersGeometryI.add(c12);
    
    GeometryCorner c13 = new GeometryCorner("c13", Mesh.BPV_FF, new IPoint3d(-wL/2, h)); 
    cornersGeometryI.add(c13);
    
    GeometryCorner c14 = new GeometryCorner("c14", Mesh.BPV_FF, new IPoint3d(-s/2, h)); 
    cornersGeometryI.add(c14);
    
    GeometryCorner c15 = new GeometryCorner("c15", Mesh.BPV_FF, new IPoint3d(-l/2, h)); 
    cornersGeometryI.add(c15);
    
    GeometryCorner c16 = new GeometryCorner("c16", new IPoint3d(-d+w/2, a+w)); 
    cornersGeometryI.add(c16);
    
    GeometryCorner c17 = new GeometryCorner("c17", new IPoint3d(-d-w/2, a+w)); 
    cornersGeometryI.add(c17);
    
//    GeometryCorner c16 = new GeometryCorner("c16", new IPoint3d(-d+cellSize/2, a+cellSize)); 
//    cornersGeometryI.add(c16);
//    
//    GeometryCorner c17 = new GeometryCorner("c17", new IPoint3d(-d-cellSize/2, a+cellSize)); 
//    cornersGeometryI.add(c17);

    // Instantiating geometry edges:

    ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();

    GeometryEdge edgeC01C02 = new GeometryLine("edgeC01C02", Mesh.BPV_FF, c01, c02, neL0102, 
        Shapes.LINEAR);
    edgesGeometryI.add(edgeC01C02);
    
    GeometryEdge edgeC02C03 = new GeometryLine("edgeC02C03", Mesh.BPV_FF, c02, c03, neL0203, 
        Shapes.LINEAR);
    edgesGeometryI.add(edgeC02C03);
    
    GeometryEdge edgeC03C04 = new GeometryLine("edgeC03C04", Mesh.BPV_FF, c03, c04, neL0304, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC03C04);
    
    GeometryEdge edgeC04C05 = new GeometryLine("edgeC04C05", Mesh.BPV_FF, c04, c05, neL0405, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC04C05);
    
//    GeometryEdge edgeC04C18 = new GeometryLine("edgeC04C18", Mesh.BPV_FF, c04, c18, 1, 
//        Shapes.LINEAR); 
//    edgesGeometryI.add(edgeC04C18);
//    
//    GeometryEdge edgeC18C19 = new GeometryLine("edgeC18C19", Mesh.BPV_FF, c18, c19, 1, 
//        Shapes.LINEAR); 
//    edgesGeometryI.add(edgeC18C19);
//    
//    GeometryEdge edgeC19C05 = new GeometryLine("edgeC19C05", Mesh.BPV_FF, c19, c05, 1, 
//        Shapes.LINEAR); 
//    edgesGeometryI.add(edgeC19C05);
    
    GeometryEdge edgeC05C06 = new GeometryLine("edgeC05C06", Mesh.BPV_FF, c05, c06, neL0506, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC05C06);
    
    GeometryEdge edgeC06C07 = new GeometryLine("edgeC06C07", Mesh.BPV_FF, c06, c07, neL0607, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC06C07);
    
    GeometryEdge edgeC07C08 = new GeometryLine("edgeC07C08", Mesh.BPV_FF, c07, c08, neL0708, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC07C08);
    
    GeometryEdge edgeC08C09 = new GeometryLine("edgeC08C09", Mesh.BPV_FF, c08, c09, neL0809, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC08C09);
    
    GeometryEdge edgeC09C10 = new GeometryLine("edgeC09C10", Mesh.BPV_FF, c09, c10, neL0910, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC09C10);
    
    GeometryEdge edgeC10C11 = new GeometryLine("edgeC10C11", Mesh.BPV_FF, c10, c11, neL1011, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC10C11);
    
    GeometryEdge edgeC11C12 = new GeometryLine("edgeC11C12", Mesh.BPV_FF, c11, c12, neL1112, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC11C12);
    
    GeometryEdge edgeC12C13 = new GeometryLine("edgeC12C13", Mesh.BPV_FF, c12, c13, neL1213, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC12C13);
    
    GeometryEdge edgeC13C14 = new GeometryLine("edgeC13C14", Mesh.BPV_FF, c13, c14, neL1314, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC13C14);
    
    GeometryEdge edgeC14C15 = new GeometryLine("edgeC14C15", Mesh.BPV_FF, c14, c15, neL1415, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC14C15);
    
    GeometryEdge edgeC15C01 = new GeometryLine("edgeC15C01", Mesh.BPV_FF, c15, c01, neL1501, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC15C01);
    
    GeometryEdge edgeC05C16 = new GeometryLine("edgeC05C16", c05, c16, 1, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC05C16);
    
    GeometryEdge edgeC16C17 = new GeometryLine("edgeC16C17", c16, c17, 1, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC16C17);
    
//    GeometryEdge edgeC17C04 = new GeometryLine("edgeC17C04", c17, c04, 1, 
//        Shapes.LINEAR); 
//    edgesGeometryI.add(edgeC17C04);
    
    GeometryEdge edgeC17C04 = new GeometryLine("edgeC17C04", c17, c04, 1, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC17C04);
    

    // Instantiating geometry surfaces:

    ArrayList<GeometrySurface> surfacesGeometryI = new ArrayList<GeometrySurface>();

    GeometrySurface surfA = new GeometrySurface("sA", 
        edgeC04C05, edgeC05C16, edgeC16C17, edgeC17C04, +1, +1, +1, +1);
    
//    GeometrySurface surfA = new GeometrySurface("sA", 
//        edgeC18C19, edgeC19C16, edgeC16C17, edgeC17C18, +1, +1, +1, +1);
    
    surfacesGeometryI.add(surfA);

    // Instantiating geometry to mesh:

    BemMesh toMeshI = new BemMesh2D(model, discretizationFactor, 
        cornersGeometryI, edgesGeometryI, surfacesGeometryI);
    
    bemMesh.add(toMeshI);

  }

  @Override
  public void setParticularBoundaryConditions(ArrayList<BemMesh> mesh) {

    BemModel model = mesh.get(0).getModel();
    
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(
        model, new IPoint3d(-s/2, 0.0), Mesh.BPV_TT);
    
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(
        model, new IPoint3d(+s/2, 0.0), Mesh.BPV_FT);

  }

  @Override
  public void setUpLoadings(ArrayList<BemMesh> mesh) {

    BemModel model = mesh.get(0).getModel();

    double force = q / (wL * t);
    double[] dload = new double[] {0.0, -1.0 * force};
    
    BemLoadings.applyConstantLoad(dload, 
        Geometry.getGeometryEdge("edgeC11C12", mesh.get(0).getEdgesGeometry()), model);
    BemLoadings.applyConstantLoad(dload, 
        Geometry.getGeometryEdge("edgeC12C13", mesh.get(0).getEdgesGeometry()), model);

  }

  @Override
  public void activateParticularCells(BemModel model) {

    double tol = 0.00001;

    double x1 = -d - w/2 - tol;
    double x2 = -d + w/2 + tol;
    double y1 = a - tol;
    double y2 = a + tol;
    
//    double x1 = -d - cellSize/2 - tol;
//    double x2 = -d + cellSize/2 + tol;
//    double y1 = a - tol;
//    double y2 = a + tol;

    for (int i = 0; i < model.getElementsList().size(); i++) {

      BemElement elem = (BemElement) model.getElementsList().get(i);

      if (elem.isInternal() && !elem.isActive()) {

        int count = 0;
        int lastInc = 0;

        for (int j = 0; j < elem.getIncidence().size(); j++) {
          IPoint3d pt = elem.getIncidence().get(j).getNode().getPoint();
          if (pt.getX() > x1 && pt.getX() < x2 && pt.getY() > y1 && pt.getY() < y2) {
            count++;
            lastInc = j;
          }
        }

        if (count > 1) {

          elem.setActive(true);
          for (int j = 0; j < elem.getIncidence().size(); j++) {
            ((BemNode) elem.getIncidence().get(j).getNode()).setActive(true);
          }

          if (elem instanceof BemElementWithEmbeddedDiscontLinearDisplacements) {
            ArrayList<ElementNode> initDiscontEdge = new ArrayList<ElementNode>();
            if (lastInc == 0) {
              initDiscontEdge.add(elem.getIncidence().get(elem.getIncidence().size() - 1));
            } else {
              initDiscontEdge.add(elem.getIncidence().get(lastInc - 1));
            }
            initDiscontEdge.add(elem.getIncidence().get(lastInc));
            ((BemElementWithEmbeddedDiscontLinearDisplacements) elem).setGeomIncOfDiscontInitialEdge(initDiscontEdge);
            ((BemElementWithEmbeddedDiscontLinearDisplacements) elem).setInitDiscontPos(0.55);
          }

        }

      }

    }

  }

  @Override
  public void setDifferentMaterialOnNodesDgn(BemModel model) {

  }

  // --------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------

  @Override
  public void setModelIdentification(BemModel model) {

    model.setLabel(model.getLabel() + "_" + "l" + l.intValue() + "h" 
        + h.intValue() + "w" + (int) t + "a" + (int) a);
    setFactorLessCode("");

  }

  @Override
  public void setUpModelParameters(BemModel model) {

    ((BemProblemDriver) model.getProblemDriver()).setFundamentalSolution(new Kelvin2DPlaneStress());
    model.setGlobalAnalysisModel(new BemPlaneStress());
//    ((BemProblemDriver) model.getProblemDriver()).setFundamentalSolution(new Kelvin2DPlaneStrain());
//    model.setGlobalAnalysisModel(new BemPlaneStrain());
    model.setLabel(this.getClass().getSimpleName());
    model.setCellGC(new CellWithEmbeddedDiscontinuityGenerationCriteria());
    model.setCellNewIncidencesGC(new CellNewIncidencesGenerationCriteria());
    model.setCellNewIncidenceGCForConstantCell(new CellNewIncidenceGenerationCriteriaForConstantCell());

  }

  @Override
  public boolean setUpMaterialParameters(BemModel model) {

    if (Solver.getMaterial().equals(MaterialSelector.M_LINEAR_ELASTIC_ISOTROPIC)) {
      MaterialSelector.setLinearElastic(model, 0, dE, dNu);
      return true;
    }
    if (Solver.getMaterial().equals(MaterialSelector.M_ELASTOPLASTIC_VON_MISES)) {
      double[] param = new double[] { 1e10, -0.10 * dE };
      MaterialSelector.setLinearVonMises(model, 0, dE, dNu, param);
      return true;
    }
    if (Solver.getMaterial().equals(MaterialSelector.M_SIMO_JU)) {
      double[] param = new double[] {(ft / Math.sqrt(dE)), 0.999, 15.0};
      MaterialSelector.setExponentialSimoJu(model, 0, dE, dNu, param);
      return true;
    }
    if (Solver.getMaterial().equals(MaterialSelector.M_SIMO_JU_WITH_STRONG_DISCONT) 
        || Solver.getMaterial().equals(MaterialSelector.M_OLIVER_WITH_STRONG_DISCONT)) {
      // params[0] = Gf, params[1] = ro, params[2] = k, params[3] = beta.
      // If sd = true, strong discontinuity regime directly begins after 
      // the elastic regime and no bifurcation analysis is performed.
      boolean sd = true;
      double[] param = new double[] {gf, (ft / Math.sqrt(dE)), 0.01, 0.9};
      MaterialSelector.setExponentialForCsdaSimoJu(model, 0, dE, dNu, param, sd);
      return true;
    }
    if (Solver.getMaterial().equals(MaterialSelector.M_CARREIRA_CHU_BOONE_INGRAFFEA)) {
      double[] param = new double[] {gf, 40.0, 0.0, 10.0 * ft, ft, 0.0, 0.002};
      MaterialSelector.setCarreiaIngraffea(model, 0, dE, dNu, param);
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



