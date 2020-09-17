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
import br.ufmg.dees.insane.predefinedmodels.main.SolverPreDefinedModel;
import br.ufmg.dees.insane.predefinedmodels.meshing.Mesh;
import br.ufmg.dees.insane.predefinedmodels.meshing.Shapes;
import br.ufmg.dees.insane.predefinedmodels.meshingbem.BemMesh;
import br.ufmg.dees.insane.predefinedmodels.meshingbem.BemMesh2D;
import br.ufmg.dees.insane.predefinedmodels.selectors.IterativeStrategySelector;
import br.ufmg.dees.insane.predefinedmodels.selectors.MaterialSelector;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;

/** A class to represent a notched rectangular strip under traction. */
public class BemNotchedRectangularStrip4 extends BemModelInstance {

  // ----------------------------------------------

  private static double dE = 20000.0;
  private static double dNu = 0.2;
  
  private static double ft = 2.0;
  private static double gf = 0.1;
  private static double chLength = 10.0;

  private static Double length = 200.0;
  private static Double height = 100.0;  
 
  private static double width = 50.0;
  
  private static double notchRatio = 0.33;
  
  private static int neL = 30;
  private static int neNotch = 5;
  private static int neComp = 10;

  private static Double[] dispCtrlParameters = new Double[] { 2., 1., +0.8};

  // -----------------------------------------------------------------------------------
  // -----------------------------------------------------------------------------------
  // -----------------------------------------------------------------------------------

  @Override
  public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh,
      Integer discretizationFactor) {
    
    // Instantiating geometry corners:
    
    double notchTip = height * (1.0 - notchRatio);

    ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();
    
    GeometryCorner c01 = new GeometryCorner("c01", Mesh.BPV_TT,  new IPoint3d(0.0, 0.0));
    cornersGeometryI.add(c01);
    
    GeometryCorner c02 = new GeometryCorner("c02", Mesh.BPV_FT, new IPoint3d(length, 0.0));
    cornersGeometryI.add(c02);
    
    GeometryCorner c03 = new GeometryCorner("c03", Mesh.BPV_FF, new IPoint3d(length, notchTip));
    cornersGeometryI.add(c03);
    
    GeometryCorner c04 = new GeometryCorner("c04", Mesh.BPV_FF, new IPoint3d(length, height));
    cornersGeometryI.add(c04);
    
    GeometryCorner c05 = new GeometryCorner("c05", Mesh.BPV_FF, new IPoint3d(0.0, height));
    cornersGeometryI.add(c05);
    
    GeometryCorner c06 = new GeometryCorner("c06", Mesh.BPV_TF, new IPoint3d(0.0, notchTip));
    cornersGeometryI.add(c06);

    // Instantiating geometry edges:

    ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();
    
    GeometryEdge e0102 = new GeometryLine("edge0102", Mesh.BPV_FT, c01, c02, neL, 
        Shapes.LINEAR);
    edgesGeometryI.add(e0102);
    
    GeometryEdge e0203 = new GeometryLine("edge0203", Mesh.BPV_FF, c02, c03, neComp, 
        Shapes.LINEAR);
    edgesGeometryI.add(e0203);
    
    GeometryEdge e0304 = new GeometryLine("edge0304", Mesh.BPV_FF, c03, c04, neNotch, 
        Shapes.LINEAR);
    edgesGeometryI.add(e0304);
    
    GeometryEdge e0405 = new GeometryLine("edge0405", Mesh.BPV_FF, c04, c05, neL, 
        Shapes.LINEAR);
    edgesGeometryI.add(e0405);
    
    GeometryEdge e0506 = new GeometryLine("edge0506", Mesh.BPV_FF, c05, c06, neNotch, 
        Shapes.LINEAR);
    edgesGeometryI.add(e0506);
    
    GeometryEdge e0601 = new GeometryLine("edge0607", Mesh.BPV_TF, c06, c01, neComp, 
        Shapes.LINEAR);
    edgesGeometryI.add(e0601);
    
    GeometryEdge e0603 = new GeometryLine("edge0603", c06, c03, neL, Shapes.LINEAR);
    edgesGeometryI.add(e0603);

    // Instantiating geometry surfaces:

    ArrayList<GeometrySurface> surfacesGeometryI = new ArrayList<GeometrySurface>();
    
    GeometrySurface surfA = new GeometrySurface("sA", e0102, e0203, e0603, e0601,
        +1, +1, -1, +1);
    surfacesGeometryI.add(surfA);
    
    GeometrySurface surfB = new GeometrySurface("sB", e0603, e0304, e0405, e0506,
        +1, +1, +1, +1);
    surfacesGeometryI.add(surfB);

    // Instantiating geometry to mesh:

    BemMesh toMeshI = new BemMesh2D(model, discretizationFactor, 
        cornersGeometryI, edgesGeometryI, surfacesGeometryI);
    bemMesh.add(toMeshI);

  }

  @Override
  public void setParticularBoundaryConditions(ArrayList<BemMesh> mesh) {
    
  }


  @Override
  public void setUpLoadings(ArrayList<BemMesh> mesh) {

    BemModel model = mesh.get(0).getModel();
    
    // Traction prescribed:
    
    double[] load1 = new double[] { 1000.0 / (height * width), 0.0 };   
        
    BemLoadings.applyConstantLoad(load1, Geometry.getGeometryEdge("edge0203", 
        mesh.get(0).getEdgesGeometry()), model);
    BemLoadings.applyConstantLoad(load1, Geometry.getGeometryEdge("edge0304", 
        mesh.get(0).getEdgesGeometry()), model);
    
    // Displacement prescribed:
    
    //double[] disp1 = new double[] { +1.0, +0.0 };
    
    //BemLoadings.applyConstantDisp(disp1, Geometry.getGeometryEdge("edge0203", 
    //    mesh.get(0).getEdgesGeometry()), model);
    //BemLoadings.applyConstantDisp(disp1, Geometry.getGeometryEdge("edge0304", 
    //    mesh.get(0).getEdgesGeometry()), model);

  }

  //-----------------------------------------------------------------------------------
  //-----------------------------------------------------------------------------------
  //-----------------------------------------------------------------------------------

  @Override
  public void setModelIdentification(BemModel model) {

    model.setLabel(model.getLabel() + "_" + "L" + length.intValue() + "H" + height.intValue());
    setFactorLessCode("");

  }

  @Override
  public void setUpModelParameters(BemModel model) {

    ((BemProblemDriver) model.getProblemDriver()).setFundamentalSolution(new Kelvin2DPlaneStress());
    model.setGlobalAnalysisModel(new BemPlaneStress());
    model.setLabel(this.getClass().getSimpleName());

  }

  @Override
  public boolean setUpMaterialParameters(BemModel model) {

    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_LINEAR_ELASTIC_ISOTROPIC)) {
      MaterialSelector.setLinearElastic(model, 0, dE, dNu);
      return true;
    }
    
    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_SIMO_JU) 
        || SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_OLIVER)) {
      double[] matParams = new double[] { ft / Math.sqrt(dE), 1.0, 
          chLength * ft / (gf * Math.sqrt(dE)) };
      MaterialSelector.setExponentialSimoJu(model, 0, dE, dNu, matParams);
      return true;
    }

    return false;

  }

  @Override
  public boolean setIterativeStrategyParameters(StaticEquilibriumPath solution) {

    if (SolverPreDefinedModel.getIterativeStrategy().equals(IterativeStrategySelector.DISPLACEMENT_CONTROL)) {
      IterativeStrategySelector
          .setUpDisplacementControlIterativeStrategy(solution, dispCtrlParameters);
      return true;
    }

    return false;

  }

}
