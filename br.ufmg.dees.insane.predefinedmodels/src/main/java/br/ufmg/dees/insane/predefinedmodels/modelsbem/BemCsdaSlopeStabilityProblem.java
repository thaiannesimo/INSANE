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

/** This class represents a three point bending problem of a Notched beam.
 *  Reference: Petersson, P. E., (1981), Crack growth and development
 *              of fracture zones in plain concrete and similar materials,
 *              Tech. Report, TVBM-1006, Division of Building Materials,
 *              Lund Institute of Technology, Lund, Sweden.
 * */
public class BemCsdaSlopeStabilityProblem extends BemModelInstance {

  private static double sy = 0.01;
  private static double hardeningModulus = 0.0;
 private static double intrinsicHardeningModulus = -0.00033; // Mpa/m
//  
  private static double dE = 10.0;
  private static double dNu = 0.4;
  
//  private static double sy = 2.0;
//  private static double hardeningModulus = -2000.0;
//
//  private static double dE = 32000.0;
//  private static double dNu = 0.18;
  
  private static double gf = (-0.5*(sy*sy))/intrinsicHardeningModulus;
  private static double ft = 2.0;
  
  private static double l = 20000.0;
  private static double l1 = 10000.0;
  private static double l2 = 4000.0;
  private static double l3 = 6000.0;
  
  private static double h = 10000.0;
  private static double r = 1000.0;
  
  private static double hc = h/10;
  private static double wc = h/20;
  
  private static double w = l3/100;
  private static double wL = l2/100;
  
  private static IPoint3d p11 = new IPoint3d(l1,h); 
  private static IPoint3d p12 = new IPoint3d(hc+wc,hc+wc);
  private static IPoint3d p13 = new IPoint3d(hc,hc);
  private static IPoint3d p01 = new IPoint3d(0.0,0.0);
  
  private static double d1112 = p11.distance(p12);
  private static double d1301 = p13.distance(p01);
  
  private static int nL = 50;
  private static int nH =  (int) ((h/l) *nL);
  private static int nL3 = (int) ((l3/l) * nL);
  private static int nW = 1;
  private static int nR = (int) ((r/l) * nL);
  private static int nL2 = (int) ((l2/2 - wL/2)/l * nL);
  private static int nWL = 1;
  private static int nWC = 1;
  private static int nHC = (int) (d1301/l * nL);
  private static int nHAux = (int) ((d1112/l) * nL);

  private static double t = 1.0;

  private static double q = 1000.0;

  private static Double[] dispCtrlParameters = new Double[] { 8., 2., -300.0 };

  // --------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------

  @Override
  public void setUpGeometryAndDiscretizationParameters(BemModel model, 
      ArrayList<BemMesh> bemMesh, Integer discretizationFactor) {

    // Instantiating geometry corners:

    ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();

    GeometryCorner c01 = new GeometryCorner("c01", Mesh.BPV_FT, new IPoint3d(0.0, 0.0)); 
    cornersGeometryI.add(c01);
    
    GeometryCorner c02 = new GeometryCorner("c02", Mesh.BPV_TT, new IPoint3d(l, 0.0)); 
    cornersGeometryI.add(c02);
    
    GeometryCorner c03 = new GeometryCorner("c03", Mesh.BPV_TF, new IPoint3d(l, h)); // a = 100.0; 73.235
    cornersGeometryI.add(c03);
    
    GeometryCorner c04 = new GeometryCorner("c04", Mesh.BPV_FF, new IPoint3d(l1+l2+w, h)); // a = 100.0; 78.131
    cornersGeometryI.add(c04);
    
    GeometryCorner c05 = new GeometryCorner("c05", Mesh.BPV_FF, new IPoint3d(l1+l2, h)); 
    cornersGeometryI.add(c05);
    
    GeometryCorner c06 = new GeometryCorner("c06", Mesh.BPV_FF, new IPoint3d(l1+l2, h+r)); 
    cornersGeometryI.add(c06);

    GeometryCorner c07 = new GeometryCorner("c07", Mesh.BPV_FF, new IPoint3d(l1+(l2/2)+(wL/2), h+r)); 
    cornersGeometryI.add(c07);
    
    GeometryCorner c08 = new GeometryCorner("c08", Mesh.BPV_FF, new IPoint3d(l1+(l2/2), h+r)); 
    cornersGeometryI.add(c08);
    
    GeometryCorner c09 = new GeometryCorner("c09", Mesh.BPV_FF, new IPoint3d(l1+(l2/2)-(wL/2), h+r)); 
    cornersGeometryI.add(c09);
    
    GeometryCorner c10 = new GeometryCorner("c10", Mesh.BPV_FF, new IPoint3d(l1, h+r)); 
    cornersGeometryI.add(c10);
    
    GeometryCorner c11 = new GeometryCorner("c11", Mesh.BPV_FF, new IPoint3d(l1, h)); 
    cornersGeometryI.add(c11);
    
    GeometryCorner c12 = new GeometryCorner("c12", Mesh.BPV_FF, new IPoint3d(hc+wc, hc+wc)); 
    cornersGeometryI.add(c12);
    
    GeometryCorner c13 = new GeometryCorner("c13", Mesh.BPV_FF, new IPoint3d(hc, hc)); 
    cornersGeometryI.add(c13);
    
    GeometryCorner c14 = new GeometryCorner("c14", new IPoint3d(l1+l2+w, h-w)); 
    cornersGeometryI.add(c14);
    
    GeometryCorner c15 = new GeometryCorner("c15", new IPoint3d(l1+l2, h-w)); 
    cornersGeometryI.add(c15);
    
    // Instantiating geometry edges:

    ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();

    GeometryEdge edgeC01C02 = new GeometryLine("edgeC01C02", Mesh.BPV_FT, c01, c02, nL, 
        Shapes.LINEAR);
    edgesGeometryI.add(edgeC01C02);
    
    GeometryEdge edgeC02C03 = new GeometryLine("edgeC02C03", Mesh.BPV_TF, c02, c03, nH, 
        Shapes.LINEAR);
    edgesGeometryI.add(edgeC02C03);
    
    GeometryEdge edgeC03C04 = new GeometryLine("edgeC03C04", Mesh.BPV_FF, c03, c04, nL3, 
        Shapes.LINEAR);
    edgesGeometryI.add(edgeC03C04);
    
    GeometryEdge edgeC04C05 = new GeometryLine("edgeC04C05", Mesh.BPV_FF, c04, c05, nW, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC04C05);
    
    GeometryEdge edgeC05C06 = new GeometryLine("edgeC05C06", Mesh.BPV_FF, c05, c06, nR, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC05C06);
    
    GeometryEdge edgeC06C07 = new GeometryLine("edgeC06C07", Mesh.BPV_FF, c06, c07, nL2, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC06C07);

    GeometryEdge edgeC07C08 = new GeometryLine("edgeC07C08", Mesh.BPV_FF, c07, c08, nWL, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC07C08);
    
    GeometryEdge edgeC08C09 = new GeometryLine("edgeC08C09", Mesh.BPV_FF, c08, c09, nWL, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC08C09);
    
    GeometryEdge edgeC09C10 = new GeometryLine("edgeC09C10", Mesh.BPV_FF, c09, c10, nL2, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC09C10);
    
    GeometryEdge edgeC10C11 = new GeometryLine("edgeC10C11", Mesh.BPV_FF, c10, c11, nR, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC10C11);
    
    GeometryEdge edgeC11C12 = new GeometryLine("edgeC11C12", Mesh.BPV_FF, c11, c12, nHAux, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC11C12);
    
    GeometryEdge edgeC12C13 = new GeometryLine("edgeC12C13", Mesh.BPV_FF, c12, c13, nWC, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC12C13);
    
    GeometryEdge edgeC13C01 = new GeometryLine("edgeeC13C01", Mesh.BPV_FF, c13, c01, nHC, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC13C01);
    
    GeometryEdge edgeC05C15 = new GeometryLine("edgeC05C15", c05, c15, 1, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC05C15);
    
    GeometryEdge edgeC15C14 = new GeometryLine("edgeC15C14", c15, c14, 1, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC15C14);
    
    GeometryEdge edgeC14C04 = new GeometryLine("edgeC14C04", c14, c04, 1, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC14C04);

    // Instantiating geometry surfaces:

    ArrayList<GeometrySurface> surfacesGeometryI = new ArrayList<GeometrySurface>();
 
//    GeometrySurface surfA = new GeometrySurface("sA", 
//        edgeC04C05, edgeC05C15, edgeC15C14, edgeC14C04, +1, +1, +1, +1);
    
    GeometrySurface surfA = new GeometrySurface("sA", 
         edgeC04C05, edgeC05C15, edgeC15C14, edgeC14C04, +1, +1, +1, +1);
    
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
        model, new IPoint3d(0.0, 0.0), Mesh.BPV_FT);
    
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(
        model, new IPoint3d(l, 0.0), Mesh.BPV_TT);
    
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(
        model, new IPoint3d(l, h), Mesh.BPV_TF);

  }

  @Override
  public void setUpLoadings(ArrayList<BemMesh> mesh) {

    BemModel model = mesh.get(0).getModel();

    double force = q / wL;
    double[] dload = new double[] {0.0, -1.0 * force};
    
    BemLoadings.applyConstantLoad(dload, 
        Geometry.getGeometryEdge("edgeC07C08", mesh.get(0).getEdgesGeometry()), model);
    
    BemLoadings.applyConstantLoad(dload, 
        Geometry.getGeometryEdge("edgeC08C09", mesh.get(0).getEdgesGeometry()), model);
    
//    BemModel model = mesh.get(0).getModel();

//    double[] dDisp1 = new double[] { 0.0, +0.06*l };
//    BemLoadings.applyConstantDisp(dDisp1, Geometry.getGeometryEdge("edgeC05C06", mesh.get(0).getEdgesGeometry()),
//        model);

  }

  @Override
  public void activateParticularCells(BemModel model) {

    double tol = 0.001;

    double x1 = l1 + l2 - tol;
    double x2 = l1 + l2 + w + tol;
    double y1 = h - tol;
    double y2 = h + tol;

    for (int i = 0; i < model.getElementsList().size(); i++) {

      BemElement elem = (BemElement) model.getElementsList().get(i);

      if (elem.isInternal()) {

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

    model.setLabel(model.getLabel() + "_" + "l" + (int) l1 + "h" 
        + (int) l1 + "w" + (int) t);
    setFactorLessCode("");

  }

  @Override
  public void setUpModelParameters(BemModel model) {

    //((BemProblemDriver) model.getProblemDriver()).setFundamentalSolution(new Kelvin2DPlaneStress());
    //model.setGlobalAnalysisModel(new BemPlaneStress());
    ((BemProblemDriver) model.getProblemDriver()).setFundamentalSolution(new Kelvin2DPlaneStrain());
    model.setGlobalAnalysisModel(new BemPlaneStrain());
    model.setLabel(this.getClass().getSimpleName());
    model.setCellGenCrit(new CellWithEmbeddedDiscontinuityGenerationCriteria());
    
  }

  @Override
  public boolean setUpMaterialParameters(BemModel model) {

    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_LINEAR_ELASTIC_ISOTROPIC)) {
      MaterialSelector.setLinearElastic(model, 0, dE, dNu);
      return true;
    }
    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_ELASTOPLASTIC_VON_MISES)) {
      double[] param = new double[] { sy, hardeningModulus };
      MaterialSelector.setLinearVonMises(model, 0, dE, dNu, param);
      return true;
    }
    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_ELASTOPLASTIC_VON_MISES_WITH_STRONG_DISCONT)) {
      boolean sd = false;
      double[] param = new double[] {sy, hardeningModulus, gf, 0.01, 0.5};
      MaterialSelector.setLinearForCsdaVonMises(model, 0, dE, dNu, param, sd);
      return true;
    }
    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_SIMO_JU)) {
      double[] param = new double[] {(ft / Math.sqrt(dE)), 0.999, 15.0};
      MaterialSelector.setExponentialSimoJu(model, 0, dE, dNu, param);
      return true;
    }
    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_SIMO_JU_WITH_STRONG_DISCONT) 
        || SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_OLIVER_WITH_STRONG_DISCONT)) {
      // params[0] = Gf, params[1] = ro, params[2] = k, params[3] = beta.
      // If sd = true, strong discontinuity regime directly begins after
      // the elastic regime and no bifurcation analysis is performed.
      boolean sd = false;
      double[] param = new double[] {gf, (ft / Math.sqrt(dE)), 0.01, 0.9};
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



