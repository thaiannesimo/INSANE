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

/** This class represents a beam, modeled by plane stress, for BEM analysis.  */
public class Bem2DBeam extends BemModelInstance {

  //----------------------------------------------
  // Material properties:

  private static double dE = 20000.0;
  private static double dNu = 0.2;
  private static double ft = 2.5;
  private static double gf = 0.065;
  private static double chLength = 20.;

  // ----------------------------------------------
  // Geometric parameters:

  private static double l = 700.;
  private static double h = 200.;
  private static double w = 100.;
  private static double t = 50.;
  
  //----------------------------------------------
  // Discretization parameters:

  private static int nl = (int) ((l - w) / w);
  private static int nh = (int) (2.0 * h / w);
  
  //----------------------------------------------
  // Load parameter:

  private static double q = 1000.;
  
  //----------------------------------------------
  // Control methods parameters for non-linear analysis:

  private static Double[] dispCtrlParameters = new Double[] { 8., 2., -1. };

  // ----------------------------------------------

  @Override
  public void setModelIdentification(BemModel model) {
    model.setLabel(model.getLabel());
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
  public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh,
      Integer discretizationFactor) {
    
    ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();

    GeometryCorner p01 = new GeometryCorner("p01", Mesh.BPV_FF, new IPoint3d(0.0, 0.0));
    GeometryCorner p02 = new GeometryCorner("p02", Mesh.BPV_FF, new IPoint3d(0.5 * (l - w), 0.0));
    GeometryCorner p03 = new GeometryCorner("p03", Mesh.BPV_FF, new IPoint3d(0.5 * l, 0.0));
    GeometryCorner p04 = new GeometryCorner("p04", Mesh.BPV_FF, new IPoint3d(l - 0.5 * (l - w), 0.0));
    GeometryCorner p05 = new GeometryCorner("p05", Mesh.BPV_FF, new IPoint3d(l, 0.0));
    GeometryCorner p06 = new GeometryCorner("p06", Mesh.BPV_FF, new IPoint3d(l, h));
    GeometryCorner p07 = new GeometryCorner("p07", Mesh.BPV_FF, new IPoint3d(l - 0.5 * (l - w), h));
    GeometryCorner p08 = new GeometryCorner("p08", Mesh.BPV_FF, new IPoint3d(0.5 * l, h));
    GeometryCorner p09 = new GeometryCorner("p09", Mesh.BPV_FF, new IPoint3d(0.5 * (l - w), h));
    GeometryCorner p10 = new GeometryCorner("p10", Mesh.BPV_FF, new IPoint3d(0.0, h));

    cornersGeometryI.add(p01);
    cornersGeometryI.add(p02);
    cornersGeometryI.add(p03);
    cornersGeometryI.add(p04);
    cornersGeometryI.add(p05);
    cornersGeometryI.add(p06);
    cornersGeometryI.add(p07);
    cornersGeometryI.add(p08);
    cornersGeometryI.add(p09);
    cornersGeometryI.add(p10);

    ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();

    GeometryEdge e12 = new GeometryLine("edge12", Mesh.BPV_FF, p01, p02, nl, Shapes.LINEAR);
    GeometryEdge e23 = new GeometryLine("edge23", Mesh.BPV_FF, p02, p03, 1, Shapes.LINEAR);
    GeometryEdge e34 = new GeometryLine("edge34", Mesh.BPV_FF, p03, p04, 1, Shapes.LINEAR);
    GeometryEdge e45 = new GeometryLine("edge45", Mesh.BPV_FF, p04, p05, nl, Shapes.LINEAR);
    GeometryEdge e56 = new GeometryLine("edge56", Mesh.BPV_FF, p05, p06, nh, Shapes.LINEAR);
    GeometryEdge e67 = new GeometryLine("edge67", Mesh.BPV_FF, p06, p07, nl, Shapes.LINEAR);
    GeometryEdge e78 = new GeometryLine("edge78", Mesh.BPV_FF, p07, p08, 1, Shapes.LINEAR);
    GeometryEdge e89 = new GeometryLine("edge89", Mesh.BPV_FF, p08, p09, 1, Shapes.LINEAR);
    GeometryEdge e910 = new GeometryLine("edge910", Mesh.BPV_FF, p09, p10, nl, Shapes.LINEAR);
    GeometryEdge e101 = new GeometryLine("edge101", Mesh.BPV_FF, p10, p01, nh, Shapes.LINEAR);
    GeometryEdge ie29 = new GeometryLine("iedge29", p02, p09, nh, Shapes.LINEAR);
    GeometryEdge ie38 = new GeometryLine("iedge38", p03, p08, nh, Shapes.LINEAR);
    GeometryEdge ie47 = new GeometryLine("iedge47", p04, p07, nh, Shapes.LINEAR);
    
    edgesGeometryI.add(e12);
    edgesGeometryI.add(e23);
    edgesGeometryI.add(e34);
    edgesGeometryI.add(e45);
    edgesGeometryI.add(e56);
    edgesGeometryI.add(e67);
    edgesGeometryI.add(e78);
    edgesGeometryI.add(e89);
    edgesGeometryI.add(e910);
    edgesGeometryI.add(e101);
    edgesGeometryI.add(ie29);
    edgesGeometryI.add(ie38);
    edgesGeometryI.add(ie47);
    
    ArrayList<GeometrySurface> surfacesGeometryI = new ArrayList<GeometrySurface>();

    GeometrySurface s1 = new GeometrySurface("s1", e12, ie29, e910, e101, +1, +1,+1, +1);
    GeometrySurface s2 = new GeometrySurface("s2", e23, ie38, e89, ie29, +1, +1, +1, -1);
    GeometrySurface s3 = new GeometrySurface("s3", e34, ie47, e78, ie38, +1, +1, +1, -1);
    GeometrySurface s4 = new GeometrySurface("s4", e45, e56, e67, ie47, +1, +1, +1, -1);
    
    surfacesGeometryI.add(s1);
    surfacesGeometryI.add(s2);
    surfacesGeometryI.add(s3);
    surfacesGeometryI.add(s4);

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

    double[] load1 = new double[] { 0.0, -1.0 * q / (l * t) };
    BemLoadings.applyConstantLoad(load1, 
        Geometry.getGeometryEdge("edge67", boundaryGeometry), model);
    BemLoadings.applyConstantLoad(load1, 
        Geometry.getGeometryEdge("edge78", boundaryGeometry), model);
    BemLoadings.applyConstantLoad(load1, 
        Geometry.getGeometryEdge("edge89", boundaryGeometry), model);
    BemLoadings.applyConstantLoad(load1, 
        Geometry.getGeometryEdge("edge910", boundaryGeometry), model);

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


