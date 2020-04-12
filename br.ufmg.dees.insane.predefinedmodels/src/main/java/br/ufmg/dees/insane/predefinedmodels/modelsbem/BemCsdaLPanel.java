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
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;

/** This class represents the plain concrete L-panel test by Winkler et al., 2004. */
public class BemCsdaLPanel extends BemModelInstance {

  private static double dE = 25850.0;
  private static double dNu = 0.18;
  
  private static double ft = 2.7;
  private static double gf = 0.065;
  
  private static double l = 500.0;
  private static double loadPos = 30.0;
  private static double loadSize = 20.0;
  //private static double lc = 0.5; // Original
  private static double lc = 2.0; // Test
  
  private static double t = 100.0;
  
  private static int neL = 100;
  private static int neLoad = 4;

  private static double p = 1000.0;

  private static Double[] dispCtrlParameters = new Double[] { 5., 2., +1.0 };

  // ---------------------------------------------------------------------------------------------------------------
  // ---------------------------------------------------------------------------------------------------------------
  // ---------------------------------------------------------------------------------------------------------------

  @Override
  public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh, Integer discretizationFactor) {
    
    // Instantiating geometry corners:

    ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();
    
    GeometryCorner c01 = new GeometryCorner("c01", Mesh.BPV_TT, new IPoint3d(0.5 * l, 0.0 * l)); cornersGeometryI.add(c01);
    GeometryCorner c02 = new GeometryCorner("c02", Mesh.BPV_TT, new IPoint3d(1.0 * l, 0.0 * l)); cornersGeometryI.add(c02);
    GeometryCorner c03 = new GeometryCorner("c03", Mesh.BPV_FF, new IPoint3d(1.0 * l, 1.0 * l)); cornersGeometryI.add(c03);
    GeometryCorner c04 = new GeometryCorner("c04", Mesh.BPV_FF, new IPoint3d(0.0 * l, 1.0 * l)); cornersGeometryI.add(c04);
    GeometryCorner c05 = new GeometryCorner("c05", Mesh.BPV_FF, new IPoint3d(0.0 * l, 0.5 * l)); cornersGeometryI.add(c05);
    GeometryCorner c06 = new GeometryCorner("c06", Mesh.BPV_FF, new IPoint3d(loadPos - (0.5 * loadSize), 0.5 * l)); cornersGeometryI.add(c06);
    GeometryCorner c07 = new GeometryCorner("c07", Mesh.BPV_FF, new IPoint3d(loadPos, 0.5 * l)); cornersGeometryI.add(c07);
    GeometryCorner c08 = new GeometryCorner("c08", Mesh.BPV_FF, new IPoint3d(loadPos + (0.5 * loadSize), 0.5 * l)); cornersGeometryI.add(c08);
    
    // ****************
    GeometryCorner c09 = new GeometryCorner("c09", Mesh.BPV_FF, new IPoint3d(0.5 * l - lc, 0.5 * l)); cornersGeometryI.add(c09);
    // ----------------
//    GeometryCorner c09 = new GeometryCorner("c09", Mesh.BPV_FF, new IPoint3d(0.5 * l - lc, 0.5 * l)); cornersGeometryI.add(c09);
    // ****************
    
    GeometryCorner c10 = new GeometryCorner("c10", Mesh.BPV_FF, new IPoint3d(0.5 * l, 0.5 * l - lc)); cornersGeometryI.add(c10);
    
    // ****************
    GeometryCorner c11 = new GeometryCorner("c11", new IPoint3d(0.5 * l + lc, 0.5 * l)); cornersGeometryI.add(c11);
    GeometryCorner c12 = new GeometryCorner("c12", new IPoint3d(0.5 * l, 0.5 * l + lc)); cornersGeometryI.add(c12);
    // ----------------
//    GeometryCorner c11 = new GeometryCorner("c11", new IPoint3d(0.5 * l + 0.1 * lc, 0.5 * l - lc + 0.0 * lc)); cornersGeometryI.add(c11);
//    GeometryCorner c12 = new GeometryCorner("c12", new IPoint3d(0.5 * l + 0.1 * lc, 0.5 * l + 0.5 * lc)); cornersGeometryI.add(c12);
    // ****************
    
    // Instantiating geometry edges:

    ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();

    GeometryEdge edgeC01C02 = new GeometryLine("edgeC01C02", Mesh.BPV_TT, c01, c02, 3, Shapes.LINEAR); edgesGeometryI.add(edgeC01C02);
    GeometryEdge edgeC02C03 = new GeometryLine("edgeC02C03", Mesh.BPV_FF, c02, c03, neL, Shapes.LINEAR); edgesGeometryI.add(edgeC02C03);
    GeometryEdge edgeC03C04 = new GeometryLine("edgeC03C04", Mesh.BPV_FF, c03, c04, neL, Shapes.LINEAR); edgesGeometryI.add(edgeC03C04);
    GeometryEdge edgeC04C05 = new GeometryLine("edgeC04C05", Mesh.BPV_FF, c04, c05, (int) (0.5 * neL), Shapes.LINEAR); edgesGeometryI.add(edgeC04C05);
    GeometryEdge edgeC05C06 = new GeometryLine("edgeC05C06", Mesh.BPV_FF, c05, c06, (int) ((loadPos - (0.5 * loadSize)) * neL / l), Shapes.LINEAR); edgesGeometryI.add(edgeC05C06);
    GeometryEdge edgeC06C07 = new GeometryLine("edgeC06C07", Mesh.BPV_FF, c06, c07, neLoad, Shapes.LINEAR); edgesGeometryI.add(edgeC06C07);
    GeometryEdge edgeC07C08 = new GeometryLine("edgeC07C08", Mesh.BPV_FF, c07, c08, neLoad, Shapes.LINEAR); edgesGeometryI.add(edgeC07C08);
    GeometryEdge edgeC08C09 = new GeometryLine("edgeC08C09", Mesh.BPV_FF, c08, c09, (int) (((0.5 * l) - (loadPos + 0.5 * loadSize + lc)) * neL / l), Shapes.LINEAR); edgesGeometryI.add(edgeC08C09);
    GeometryEdge edgeC09C10 = new GeometryLine("edgeC09C10", Mesh.BPV_FF, c09, c10, 1, Shapes.LINEAR); edgesGeometryI.add(edgeC09C10);
    GeometryEdge edgeC10C01 = new GeometryLine("edgeC10C01", Mesh.BPV_FF, c10, c01, (int) (0.5 * (l - lc) * neL / l), Shapes.LINEAR); edgesGeometryI.add(edgeC10C01);
    
    GeometryEdge edgeC10C11 = new GeometryLine("edgeC10C11", c10, c11, 1, Shapes.LINEAR); edgesGeometryI.add(edgeC10C11);
    GeometryEdge edgeC11C12 = new GeometryLine("edgeC11C12", c11, c12, 1, Shapes.LINEAR); edgesGeometryI.add(edgeC11C12);
    GeometryEdge edgeC12C09 = new GeometryLine("edgeC12C09", c12, c09, 1, Shapes.LINEAR); edgesGeometryI.add(edgeC12C09);
        
    // Instantiating geometry surfaces:

    ArrayList<GeometrySurface> surfacesGeometryI = new ArrayList<GeometrySurface>();
    
    GeometrySurface sA = new GeometrySurface("sA", edgeC09C10, edgeC10C11, edgeC11C12, edgeC12C09, +1, +1, +1, +1); surfacesGeometryI.add(sA);

    // Instantiating geometry to mesh:

    BemMesh toMeshI = new BemMesh2D(model, discretizationFactor, cornersGeometryI, edgesGeometryI, surfacesGeometryI);
    bemMesh.add(toMeshI);

  }
  
  @Override
  public void setParticularBoundaryConditions(ArrayList<BemMesh> mesh) {

  }

  @Override
  public void setUpLoadings(ArrayList<BemMesh> mesh) {

    // ****************
    BemModel model = mesh.get(0).getModel();      
    double q = p / (loadSize * t);    
    double[] dLoad = new double[] {0.0, +1.0 * q};    
    BemLoadings.applyConstantLoad(dLoad, Geometry.getGeometryEdge("edgeC06C07", mesh.get(0).getEdgesGeometry()), model);
    BemLoadings.applyConstantLoad(dLoad, Geometry.getGeometryEdge("edgeC07C08", mesh.get(0).getEdgesGeometry()), model);
    // ----------------
//    BemModel model = mesh.get(0).getModel();      
//    double q = p / (0.5 * l * t);   
//    double[] dLoad = new double[] {0.0, +1.0 * q};    
//    BEMLoadings.applyConstantLoad(dLoad, Geometry.getGeometryEdge("edgeC04C05", mesh.get(0).getEdgesGeometry()), model);
    // ****************

  }
  
  @Override
  public void activateParticularCells(BemModel model) {
    
    double tol = lc * 0.00001;
    
    // ****************
    double x1 = (0.5 * l) - lc - tol;
    double x2 = (0.5 * l) + tol;
    double y1 = (0.5 * l) - lc - tol;
    double y2 = (0.5 * l) + tol;
    // ----------------
//    double x1 = (0.5 * l) - tol;
//    double x2 = (0.5 * l) + tol;
//    double y1 = (0.5 * l) - lc - tol;
//    double y2 = (0.5 * l) + tol;
    
    // ****************

    
    for (int i = 0; i < model.getElementsList().size(); i++) {
      
      BemElement elem = (BemElement) model.getElementsList().get(i);
      
      if (elem.isInternal() && !elem.isActive()) {
        
        int count = 0;
        int lastInc = 0;
      
        for (int j = 0; j < elem.getIncidence().size(); j++) {          
          IPoint3d p = elem.getIncidence().get(j).getNode().getPoint();         
          if (p.getX() > x1 && p.getX() < x2 && p.getY() > y1 && p.getY() < y2) {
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
              ((BemElementWithEmbeddedDiscontLinearDisplacements) elem).setInitDiscontPos(0.5);            
          }
          
        }
        
      }
      
    }
    
  }
  
  @Override
  public void setDifferentMaterialOnNodesDgn(BemModel model) {
  
  }

  // ---------------------------------------------------------------------------------------------------------------
  // ---------------------------------------------------------------------------------------------------------------
  // ---------------------------------------------------------------------------------------------------------------

  @Override
  public void setModelIdentification(BemModel model) {

    model.setLabel(model.getLabel() + "_" + "L" + (int) (l));
    setFactorLessCode("");

  }

  @Override
  public void setUpModelParameters(BemModel model) {

    ((BemProblemDriver) model.getProblemDriver()).setFundamentalSolution(new Kelvin2DPlaneStress());
    model.setGlobalAnalysisModel(new BemPlaneStress());
    model.setLabel(this.getClass().getSimpleName());
    model.setCellGC(new CellWithEmbeddedDiscontinuityGenerationCriteria());
    model.setCellNewIncidencesGC(new CellNewIncidencesGenerationCriteria());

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
    if (Solver.getMaterial().equals(MaterialSelector.M_SIMO_JU_WITH_STRONG_DISCONT) || Solver.getMaterial().equals(MaterialSelector.M_OLIVER_WITH_STRONG_DISCONT)) {
      // params[0] = Gf, params[1] = ro, params[2] = k, params[3] = beta.
      // If sd = true, strong discontinuity regime directly begins after the elastic regime and no bifurcation analysis is performed.
      boolean sd = false;    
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
      IterativeStrategySelector.setUpDisplacementControlIterativeStrategy(solution, dispCtrlParameters);
      return true;
    }
    if (Solver.getIterativeStrategy().equals(IterativeStrategySelector.ARC_LENGHT_CYLINDRICAL)) {
      double loadFactor = 40.0;
      IterativeStrategySelector.setUplIterativeStrategy(loadFactor, solution);
      return true;
    }
    if (Solver.getIterativeStrategy().equals(IterativeStrategySelector.STRAIN_CONTROL)) {
      double strainTotalFactor = 0.001;
      String nodeControl = "NE216";
      IVector mC = new IVector(new double[]{1.0, 0.0, 0.0});
      IterativeStrategySelector.setUpStrainControlIterativeStrategy(strainTotalFactor, nodeControl, mC, solution);
      return true;
    }
    return false;

  }

}




