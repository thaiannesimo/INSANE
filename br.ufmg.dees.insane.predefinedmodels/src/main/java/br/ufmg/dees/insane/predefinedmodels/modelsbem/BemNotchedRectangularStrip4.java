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

/** A class to represent a notched rectangular strip under traction. */
public class BemNotchedRectangularStrip4 extends BemModelInstance {

  // ----------------------------------------------

  private static double dE = 20000.0;
  private static double dNu = 0.2;
  
  private static double ft = 2.0;
  private static double gf = 0.1;
  private static double chLength = 10.0;

  private static Double length = 100.0;
  private static Double height = 100.0;  
  private static Double notch = 20.0;
  
  private static double width = 30.0;
  
  private static double refReg = 40.0;

  private static int neH = 5;
  private static int neL = 5;
  private static int neNotch = 1;
  private static int neRefReg = 2;

  private static Double[] dispCtrlParameters = new Double[] { 5., 2., +0.2};

  // -----------------------------------------------------------------------------------
  // -----------------------------------------------------------------------------------
  // -----------------------------------------------------------------------------------

  @Override
  public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh,
      Integer discretizationFactor) {
    
    // Instantiating geometry corners:

    ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();
    
    GeometryCorner c01 = new GeometryCorner("c01", Mesh.BPV_FF,  new IPoint3d(0.0, 0.0));
    cornersGeometryI.add(c01);
    
    GeometryCorner c02 = new GeometryCorner("c02", Mesh.BPV_FT, new IPoint3d(notch, 0.0));
    cornersGeometryI.add(c02);
    
    GeometryCorner c03 = new GeometryCorner("c03", Mesh.BPV_TT, new IPoint3d(length, 0.0));
    cornersGeometryI.add(c03);
    
    GeometryCorner c04 = new GeometryCorner("c04", Mesh.BPV_TF, new IPoint3d(length, refReg));
    cornersGeometryI.add(c04);
    
    GeometryCorner c05 = new GeometryCorner("c05", Mesh.BPV_TF, new IPoint3d(length, height));
    cornersGeometryI.add(c05);
    
    GeometryCorner c06 = new GeometryCorner("c06", Mesh.BPV_FF, new IPoint3d(notch, height));
    cornersGeometryI.add(c06);
    
    GeometryCorner c07 = new GeometryCorner("c07", Mesh.BPV_FF, new IPoint3d(0.0, height));
    cornersGeometryI.add(c07);
    
    GeometryCorner c08 = new GeometryCorner("c08", Mesh.BPV_FF, new IPoint3d(0.0, refReg));
    cornersGeometryI.add(c08);
    
    GeometryCorner c09 = new GeometryCorner("c09", new IPoint3d(notch, refReg));
    cornersGeometryI.add(c09);

    // Instantiating geometry edges:
    
    int neA = neL - neNotch;
    int neB = neH - neRefReg;

    ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();
    
    GeometryEdge e0102 = new GeometryLine("edge0102", Mesh.BPV_FF, c01, c02, neNotch, 
        Shapes.LINEAR);
    edgesGeometryI.add(e0102);
    
    GeometryEdge e0203 = new GeometryLine("edge0203", Mesh.BPV_FT, c02, c03, neA, 
        Shapes.LINEAR);
    edgesGeometryI.add(e0203);
    
    GeometryEdge e0304 = new GeometryLine("edge0304", Mesh.BPV_TF, c03, c04, neRefReg, 
        Shapes.LINEAR);
    edgesGeometryI.add(e0304);
    
    GeometryEdge e0405 = new GeometryLine("edge0405", Mesh.BPV_TF, c04, c05, neB, 
        Shapes.LINEAR);
    edgesGeometryI.add(e0405);
    
    GeometryEdge e0506 = new GeometryLine("edge0506", Mesh.BPV_FF, c05, c06, neA, 
        Shapes.LINEAR);
    edgesGeometryI.add(e0506);
    
    GeometryEdge e0607 = new GeometryLine("edge0607", Mesh.BPV_FF, c06, c07, neNotch, 
        Shapes.LINEAR);
    edgesGeometryI.add(e0607);
    
    GeometryEdge e0708 = new GeometryLine("edge0708", Mesh.BPV_FF, c07, c08, neB, 
        Shapes.LINEAR);
    edgesGeometryI.add(e0708);
    
    GeometryEdge e0801 = new GeometryLine("edge0801", Mesh.BPV_FF, c08, c01, neRefReg, 
        Shapes.LINEAR);
    edgesGeometryI.add(e0801);
    
    GeometryEdge e0809 = new GeometryLine("edge0809", c08, c09, neNotch, 
        Shapes.LINEAR);
    edgesGeometryI.add(e0809);
    
    GeometryEdge e0904 = new GeometryLine("edge0904", c09, c04, neA, Shapes.LINEAR);
    edgesGeometryI.add(e0904);
    
    GeometryEdge e0209 = new GeometryLine("edge0209", c02, c09, neRefReg, Shapes.LINEAR);
    edgesGeometryI.add(e0209);
    
    GeometryEdge e0906 = new GeometryLine("edge0906", c09, c06, neB, Shapes.LINEAR);
    edgesGeometryI.add(e0906);

    // Instantiating geometry surfaces:

    ArrayList<GeometrySurface> surfacesGeometryI = new ArrayList<GeometrySurface>();
    
    GeometrySurface surfA = new GeometrySurface("sA", e0102, e0209, e0809, e0801, +1, +1, -1, +1);
    surfacesGeometryI.add(surfA);
    
    GeometrySurface surfB = new GeometrySurface("sB", e0203, e0304, e0904, e0209, +1, +1, -1, -1);
    surfacesGeometryI.add(surfB);
    
    GeometrySurface surfC = new GeometrySurface("sC", e0904, e0405, e0506, e0906, +1, +1, +1, -1);
    surfacesGeometryI.add(surfC);
    
    GeometrySurface surfD = new GeometrySurface("sD", e0809, e0906, e0607, e0708, +1, +1, +1, +1);
    surfacesGeometryI.add(surfD);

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
    
    double[] load1 = new double[] { 0.0, 1000.0 / (length * width) };   
        
    BemLoadings.applyConstantLoad(load1, Geometry.getGeometryEdge("edge0506", 
        mesh.get(0).getEdgesGeometry()), model);
    BemLoadings.applyConstantLoad(load1, Geometry.getGeometryEdge("edge0607", 
        mesh.get(0).getEdgesGeometry()), model);
    
    // Displacement prescribed:
    
    //double[] disp1 = new double[] { 0.0, +0.1 };
    
    //BemLoadings.applyConstantDisp(disp1, Geometry.getGeometryEdge("edge0506", 
    //    mesh.get(0).getEdgesGeometry()), model);
    //BemLoadings.applyConstantDisp(disp1, Geometry.getGeometryEdge("edge0607", 
    //    mesh.get(0).getEdgesGeometry()), model);

  }

  //-----------------------------------------------------------------------------------
  //-----------------------------------------------------------------------------------
  //-----------------------------------------------------------------------------------

  @Override
  public void setModelIdentification(BemModel model) {

    model.setLabel(model.getLabel() + "_" + "L" + length.intValue() + "H" + height.intValue() 
        + "Notch" + notch.intValue());
    setFactorLessCode("" + neL + neH);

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
    
    if (Solver.getMaterial().equals(MaterialSelector.M_SIMO_JU) 
        || Solver.getMaterial().equals(MaterialSelector.M_OLIVER)) {
      double[] matParams = new double[] { ft / Math.sqrt(dE), 1.0, 
          chLength * ft / (gf * Math.sqrt(dE)) };
      MaterialSelector.setExponentialSimoJu(model, 0, dE, dNu, matParams);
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
