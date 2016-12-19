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
import br.ufmg.dees.insane.model.bemmodel.element.CellActivatorCriteria;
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

/** This class represents a simple beam, modeled as plane stress, for BEM analysis.*/
public class BemSimpleBeam extends BemModelInstance {

  // ----------------------------------------------

  private static double dE = 30000.0;
  private static double dNu = 0.2;
  
  private static double ft = 3.33;
  private static double gf = 0.124;
  
  private static double chLength = 40.0;

  // ----------------------------------------------

  private static double w = 40.0;
  
  private static Double l = 440.0;
  private static Double h = 100.0;
  private static Double t = 50.0;

  private static double q = 1000.;
  
  //----------------------------------------------
  
  private static int neW = 1;
  private static int neL = 1;
  private static int neH = 2;
  
  //----------------------------------------------

  private static Double[] dispCtrlParameters = new Double[] { 8., 2., -0.1 };

  // ----------------------------------------------

  @Override
  public void setModelIdentification(BemModel model) {

    model.setLabel(
        model.getLabel() + "_" + "l" + l.intValue() + "h" 
            + h.intValue() + "t" + t.intValue());

    setFactorLessCode("" + neL + neH);

  }

  @Override
  public void setUpModelParameters(BemModel model) {

    BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
    pd.setFundamentalSolution(new Kelvin2DPlaneStress());
    model.setGlobalAnalysisModel(new BemPlaneStress());
    model.setCellGC(new CellActivatorCriteria());

    model.setLabel(this.getClass().getSimpleName());

  }

  @Override
  public boolean setUpMaterialParameters(BemModel model) {

    if (Solver.getMaterial().equals(MaterialSelector.M_LINEAR_ELASTIC_ISOTROPIC)) {
      MaterialSelector.setLinearElastic(model, 0, dE, dNu);
      return true;
    }
    if (Solver.getMaterial().equals(MaterialSelector.M_SIMO_JU) 
        || Solver.getMaterial().equals(MaterialSelector.M_OLIVER)) {
      double[] param = new double[] {(ft / Math.sqrt(dE)), 0.999, 
          chLength * ft / (gf * Math.sqrt(dE))};
      MaterialSelector.setExponentialSimoJu(model, 0, dE, dNu, param);
      return true;
    }
    return false;

  }

  @Override
  public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh,
      Integer discretizationFactor) {

    // Instantiating geometry corners:
    
    double lb = 0.5 * (l - w);

    ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();

    GeometryCorner c01 = new GeometryCorner("c01", Mesh.BPV_FF, new IPoint3d(0.0, 0.0)); 
    cornersGeometryI.add(c01);
    
    GeometryCorner c02 = new GeometryCorner("c02", Mesh.BPV_FF, new IPoint3d(lb, 0.0)); 
    cornersGeometryI.add(c02);
    
    GeometryCorner c03 = new GeometryCorner("c03", Mesh.BPV_FF, new IPoint3d(0.5 * l, 0.0)); 
    cornersGeometryI.add(c03);
    
    GeometryCorner c04 = new GeometryCorner("c04", Mesh.BPV_FF, new IPoint3d(l - lb, 0.0)); 
    cornersGeometryI.add(c04);
    
    GeometryCorner c05 = new GeometryCorner("c05", Mesh.BPV_FF, new IPoint3d(l, 0.0)); 
    cornersGeometryI.add(c05);
    
    GeometryCorner c06 = new GeometryCorner("c06", Mesh.BPV_FF, new IPoint3d(l, h)); 
    cornersGeometryI.add(c06);
    
    GeometryCorner c07 = new GeometryCorner("c07", Mesh.BPV_FF, new IPoint3d(l - lb, h)); 
    cornersGeometryI.add(c07);
    
    GeometryCorner c08 = new GeometryCorner("c08", Mesh.BPV_FF, new IPoint3d(0.5 * l, h)); 
    cornersGeometryI.add(c08);
    
    GeometryCorner c09 = new GeometryCorner("c09", Mesh.BPV_FF, new IPoint3d(lb, h)); 
    cornersGeometryI.add(c09);
    
    GeometryCorner c10 = new GeometryCorner("c10", Mesh.BPV_FF, new IPoint3d(0.0, h)); 
    cornersGeometryI.add(c10);
       
    // Instantiating geometry edges:

    ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();

    GeometryEdge edgeC01C02 = new GeometryLine("edgeC01C02", Mesh.BPV_FF, c01, c02, neL, 
        Shapes.LINEAR);
    edgesGeometryI.add(edgeC01C02);
    
    GeometryEdge edgeC02C03 = new GeometryLine("edgeC02C03", Mesh.BPV_FF, c02, c03, neW, 
        Shapes.LINEAR);
    edgesGeometryI.add(edgeC02C03);
    
    GeometryEdge edgeC03C04 = new GeometryLine("edgeC03C04", Mesh.BPV_FF, c03, c04, neW, 
        Shapes.LINEAR);
    edgesGeometryI.add(edgeC03C04);
    
    GeometryEdge edgeC04C05 = new GeometryLine("edgeC04C05", Mesh.BPV_FF, c04, c05, neL, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC04C05);
    
    GeometryEdge edgeC05C06 = new GeometryLine("edgeC05C06", Mesh.BPV_FF, c05, c06, neH, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC05C06);
    
    GeometryEdge edgeC06C07 = new GeometryLine("edgeC06C07", Mesh.BPV_FF, c06, c07, neL, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC06C07);
    
    GeometryEdge edgeC07C08 = new GeometryLine("edgeC07C08", Mesh.BPV_FF, c07, c08, neW, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC07C08);
    
    GeometryEdge edgeC08C09 = new GeometryLine("edgeC08C09", Mesh.BPV_FF, c08, c09, neW, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC08C09);
    
    GeometryEdge edgeC09C10 = new GeometryLine("edgeC09C10", Mesh.BPV_FF, c09, c10, neL, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC09C10);
    
    GeometryEdge edgeC10C01 = new GeometryLine("edgeC10C01", Mesh.BPV_FF, c10, c01, neH, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC10C01);
    
    GeometryEdge edgeC02C09 = new GeometryLine("edgeC02C09", c02, c09, neH, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC02C09);
    
    GeometryEdge edgeC03C08 = new GeometryLine("edgeC03C08", c03, c08, neH, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC03C08);
    
    GeometryEdge edgeC04C07 = new GeometryLine("edgeC04C07", c04, c07, neH, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC04C07);
       
    // Instantiating geometry surfaces:
    
    ArrayList<GeometrySurface> surfacesGeometryI = new ArrayList<GeometrySurface>();

    //GeometrySurface internalFaceA = new GeometrySurface("surfacefA", 
    //    edgeC01C02, edgeC02C09, edgeC09C10, edgeC10C01, +1, +1, +1, +1);
    
    GeometrySurface internalFaceB = new GeometrySurface("surfaceB", 
        edgeC02C03, edgeC03C08, edgeC08C09, edgeC02C09, +1, +1, +1, -1);

    GeometrySurface internalFaceC = new GeometrySurface("surfacefC", 
        edgeC03C04, edgeC04C07, edgeC07C08, edgeC03C08, +1, +1, +1, -1);
    
    //GeometrySurface internalFaceD = new GeometrySurface("surfacefD", 
    //    edgeC04C05, edgeC05C06, edgeC06C07, edgeC04C07, +1, +1, +1, -1);

    //surfacesGeometryI.add(internalFaceA);
    surfacesGeometryI.add(internalFaceB);
    surfacesGeometryI.add(internalFaceC);
    //surfacesGeometryI.add(internalFaceD);

    BemMesh boundaryI = new BemMesh2D(model, discretizationFactor, 
        cornersGeometryI, edgesGeometryI, surfacesGeometryI);

    // ------------------------------------

    bemMesh.add(boundaryI);

  }

  @Override
  public void setParticularBoundaryConditions(ArrayList<BemMesh> mesh) {

    BemModel model = mesh.get(0).getModel();
    
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(
        model, new IPoint3d(0.0, 0.0), Mesh.BPV_TT);
    
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(
        model, new IPoint3d(l, 0.0), Mesh.BPV_FT);

  }
  
  @Override
  public void setUpLoadings(ArrayList<BemMesh> bemMesh) {

    BemModel model = bemMesh.get(0).getModel();
    ArrayList<GeometryEdge> boundaryGeometry = bemMesh.get(0).getEdgesGeometry();

    // ------------------------------------
    
    double force = q / (w * t);
    double[] dload = new double[] {0.0, -1.0 * force};
    
    BemLoadings.applyConstantLoad(dload, 
        Geometry.getGeometryEdge("edgeC07C08", boundaryGeometry), model);
    
    BemLoadings.applyConstantLoad(dload, 
        Geometry.getGeometryEdge("edgeC08C09", boundaryGeometry), model);

    // ------------------------------------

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
