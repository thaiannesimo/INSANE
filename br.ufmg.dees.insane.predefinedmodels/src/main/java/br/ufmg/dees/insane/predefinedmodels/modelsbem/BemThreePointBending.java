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
import br.ufmg.dees.insane.model.bemmodel.element.Cell2DGeneration;
import br.ufmg.dees.insane.model.bemmodel.element.CellActivatorCriteria;
import br.ufmg.dees.insane.model.bemmodel.element.TriangularCell2DGeneration;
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

/** This class represents a three point bending of a Notched beam.
 *  Reference: Petersson, P. E., (1981), Crack growth and development
 *              of fracture zones in plain concrete and similar materials,
 *              Tech. Report, TVBM-1006, Division of Building Materials,
 *              Lund Institute of Technology, Lund, Sweden.
 * */
public class BemThreePointBending extends BemModelInstance {

  // ----------------------------------------------

  private static double dE = 30000.0;
  private static double dNu = 0.2;
  
  private static double ft = 3.33;
  private static double gf = 0.124;
  
  private static double chLength = 13.0;

  // ----------------------------------------------

  private static double l1 = 10.0;
  private static double l2 = 40.0;
  private static double l3 = 950.0;
  private static Double h1 = 100.0;
  private static Double h2 = 100.0;
  private static Double t = 50.0;

  private static double q = 1000.;
  
  //----------------------------------------------
  
  private static int neL1 = 1; //1
  private static int neL2 = 4; //4
  private static int neL3 = 25; //45
  private static int neH1 = 10; //10
  private static int neH2 = 10; //10
  
  //----------------------------------------------

  private static Double[] dispCtrlParameters = new Double[] { 9., 2., -1.0 };

  // ----------------------------------------------

  @Override
  public void setModelIdentification(BemModel model) {
    
    Double dl = l1 + l2 + l3;
    Double dh = h1 + h2;

    model.setLabel(
        model.getLabel() + "_" + "l" + dl.intValue() + "h" 
            + dh.intValue() + "a" + h1.intValue() + "t" + t.intValue());

    setFactorLessCode("" + neL1 + neL2 + neL3 + neH1 + neH2);

  }

  @Override
  public void setUpModelParameters(BemModel model) {

    BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
    pd.setFundamentalSolution(new Kelvin2DPlaneStress());
    model.setGlobalAnalysisModel(new BemPlaneStress());
    model.setCellGenCrit(new TriangularCell2DGeneration(1.0));
//    model.setCellGenCrit(new CellActivatorCriteria());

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
      double ro = (ft / Math.sqrt(dE));
      double beta = chLength * ro / gf;
      double[] param = new double[] {ro, 1.0, beta};
      MaterialSelector.setExponentialSimoJu(model, 0, dE, dNu, param);
      return true;
    }
    return false;

  }

  @Override
  public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh,
      Integer discretizationFactor) {

    // Instantiating geometry corners:

    ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();

    GeometryCorner c01 = new GeometryCorner("c01", Mesh.BPV_FF, new IPoint3d(0.0, 0.0)); 
    cornersGeometryI.add(c01);
    
    GeometryCorner c02 = new GeometryCorner("c02", Mesh.BPV_FF, new IPoint3d(l1, 0.0)); 
    cornersGeometryI.add(c02);
    
    GeometryCorner c03 = new GeometryCorner("c03", Mesh.BPV_FF, new IPoint3d(l1 + l2, 0.0)); 
    cornersGeometryI.add(c03);
    
    GeometryCorner c04 = new GeometryCorner("c04", Mesh.BPV_FF, new IPoint3d(l1 + l2 + l3, 0.0)); 
    cornersGeometryI.add(c04);
    
    GeometryCorner c05 = new GeometryCorner("c05", Mesh.BPV_FF, new IPoint3d(l1 + l2 + l3, h1)); 
    cornersGeometryI.add(c05);
    
    GeometryCorner c06 = new GeometryCorner("c06", Mesh.BPV_FF, 
        new IPoint3d(l1 + l2 + l3, h1 + h2)); 
    cornersGeometryI.add(c06);
    
    GeometryCorner c07 = new GeometryCorner("c07", Mesh.BPV_FF, new IPoint3d(l1 + l2, h1 + h2)); 
    cornersGeometryI.add(c07);
    
    GeometryCorner c08 = new GeometryCorner("c08", Mesh.BPV_FF, new IPoint3d(l1, h1 + h2)); 
    cornersGeometryI.add(c08);
    
    GeometryCorner c09 = new GeometryCorner("c09", Mesh.BPV_TF, new IPoint3d(0.0, h1 + h2)); 
    cornersGeometryI.add(c09);
    
    GeometryCorner c10 = new GeometryCorner("c10", Mesh.BPV_TF, new IPoint3d(0.0, h1)); 
    cornersGeometryI.add(c10);
    
    GeometryCorner c11 = new GeometryCorner("c11", new IPoint3d(l1, h1)); 
    cornersGeometryI.add(c11);
    
    GeometryCorner c12 = new GeometryCorner("c12", new IPoint3d(l1 + l2, h1)); 
    cornersGeometryI.add(c12);
    
    // Instantiating geometry edges:

    ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();

    GeometryEdge edgeC01C02 = new GeometryLine("edgeC01C02", Mesh.BPV_FF, c01, c02, neL1, 
        Shapes.LINEAR);
    edgesGeometryI.add(edgeC01C02);
    
    GeometryEdge edgeC02C03 = new GeometryLine("edgeC02C03", Mesh.BPV_FF, c02, c03, neL2, 
        Shapes.LINEAR);
    edgesGeometryI.add(edgeC02C03);
    
    GeometryEdge edgeC03C04 = new GeometryLine("edgeC03C04", Mesh.BPV_FF, c03, c04, neL3, 
        Shapes.LINEAR);
    edgesGeometryI.add(edgeC03C04);
    
    GeometryEdge edgeC04C05 = new GeometryLine("edgeC04C05", Mesh.BPV_FF, c04, c05, neH1, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC04C05);
    
    GeometryEdge edgeC05C06 = new GeometryLine("edgeC05C06", Mesh.BPV_FF, c05, c06, neH2, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC05C06);
    
    GeometryEdge edgeC06C07 = new GeometryLine("edgeC06C07", Mesh.BPV_FF, c06, c07, neL3, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC06C07);
    
    GeometryEdge edgeC07C08 = new GeometryLine("edgeC07C08", Mesh.BPV_FF, c07, c08, neL2, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC07C08);
    
    GeometryEdge edgeC08C09 = new GeometryLine("edgeC08C09", Mesh.BPV_FF, c08, c09, neL1, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC08C09);
    
    GeometryEdge edgeC09C10 = new GeometryLine("edgeC09C10", Mesh.BPV_TF, c09, c10, neH2, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC09C10);
    
    GeometryEdge edgeC10C01 = new GeometryLine("edgeC10C01", Mesh.BPV_FF, c10, c01, neH1, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC10C01);
    
    GeometryEdge edgeC10C11 = new GeometryLine("edgeC10C11", c10, c11, neL1, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC10C11);
    
    GeometryEdge edgeC11C12 = new GeometryLine("edgeC11C12", c11, c12, neL2, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC11C12);
    
    GeometryEdge edgeC12C05 = new GeometryLine("edgeC12C05", c12, c05, neL3, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC12C05);
    
    GeometryEdge edgeC02C11 = new GeometryLine("edgeC02C11", c02, c11, neH1, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC02C11);
    
    GeometryEdge edgeC11C08 = new GeometryLine("edgeC11C08", c11, c08, neH2, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC11C08);
    
    GeometryEdge edgeC03C12 = new GeometryLine("edgeC03C12", c03, c12, neH1, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC03C12);
    
    GeometryEdge edgeC12C07 = new GeometryLine("edgeC12C07", c12, c07, neH2, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC12C07);
    
    // Instantiating geometry surfaces:
    
    ArrayList<GeometrySurface> surfacesGeometryI = new ArrayList<GeometrySurface>();

    GeometrySurface internalFaceA = new GeometrySurface("surfaceA", 
        edgeC01C02, edgeC02C11, edgeC10C11, edgeC10C01, +1, +1, -1, +1);

    GeometrySurface internalFaceB = new GeometrySurface("surfacefB", 
        edgeC10C11, edgeC11C08, edgeC08C09, edgeC09C10, +1, +1, +1, +1);
    
    GeometrySurface internalFaceC = new GeometrySurface("surfaceC", 
        edgeC02C03, edgeC03C12, edgeC11C12, edgeC02C11, +1, +1, -1, -1);
    
    GeometrySurface internalFaceD = new GeometrySurface("surfaceD", 
        edgeC11C12, edgeC12C07, edgeC07C08, edgeC11C08, +1, +1, +1, -1);
    
    GeometrySurface internalFaceE = new GeometrySurface("surfaceE", 
        edgeC03C04, edgeC04C05, edgeC12C05, edgeC03C12, +1, +1, -1, -1);
    
    GeometrySurface internalFaceF = new GeometrySurface("surfaceF", 
        edgeC12C05, edgeC05C06, edgeC06C07, edgeC12C07, +1, +1, +1, -1);

    surfacesGeometryI.add(internalFaceA);
    surfacesGeometryI.add(internalFaceB);
    surfacesGeometryI.add(internalFaceC);
    surfacesGeometryI.add(internalFaceD);
    surfacesGeometryI.add(internalFaceE);
    surfacesGeometryI.add(internalFaceF);

    BemMesh boundaryI = new BemMesh2D(model, discretizationFactor, 
        cornersGeometryI, edgesGeometryI, surfacesGeometryI);

    // ------------------------------------

    bemMesh.add(boundaryI);

  }

  @Override
  public void setParticularBoundaryConditions(ArrayList<BemMesh> mesh) {

    BemModel model = mesh.get(0).getModel();
    
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(
        model, new IPoint3d(l1 + l2 + l3, 0.0), Mesh.BPV_FT);

  }
  
  @Override
  public void setUpLoadings(ArrayList<BemMesh> bemMesh) {

    BemModel model = bemMesh.get(0).getModel();
    ArrayList<GeometryEdge> boundaryGeometry = bemMesh.get(0).getEdgesGeometry();

    // ------------------------------------
    
    double force = q / (2.0 * l1 * t);
    double[] dload = new double[] {0.0, -1.0 * force};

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
