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

/** This class represents a four point bending problem of a Notched beam.
 *  Reference: Arrea, M. and Ingraffea, A. R., (1982), Mixed-mode crack
 *              propagation in mortar and concrete, Tech. Report, 81-13,
 *              Department of Structural Engineering, Cornell University,
 *              Ithaca, USA.
 * */
public class BemCsdaDoubleCantileverBeam extends BemModelInstance {

  private static double dE = 36500.0;
  private static double dNu = 0.18;

  private static double ft = 3.0;
  private static double gf = 0.003;

  private static double l1 = 400.0;
  private static double l2 = 200.0;
  private static double h = 7.0;
  private static double l3 = (l2/2)-h;
  private static double l = (2*h)/2;
  private static double s = h-(l/2);
  private static double a = 120.0;
  private static double w = 1.0;
  private static double t = 1000.0;
  
  private static int neL01 = 20;
  private static int neL02 = 10;
  private static int neL03 = 20;
  private static int neA = 80;
  private static int neW= 1;
  private static int neH= 1;
  private static int neS = 4;

  //private static int neL01 = 2;
  //private static int neL02 = 2;
  //private static int neL03 = 2;
  //private static int neA = 2;
  //private static int neW= 2;
 // private static int neH= 1;
  //private static int neS = 2;

  private static double p = 1000.0;

  private static Double[] dispCtrlParameters = new Double[] { 6., 2., +0.2 };

  // --------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------

  @Override
  public void setUpGeometryAndDiscretizationParameters(BemModel model, 
      ArrayList<BemMesh> bemMesh, Integer discretizationFactor) {

    // Instantiating geometry corners:

    ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();

    GeometryCorner c01 = new GeometryCorner("c01", Mesh.BPV_TT, 
        new IPoint3d(0.0, 0.0));
    cornersGeometryI.add(c01);
    
    GeometryCorner c02 = new GeometryCorner("c02", Mesh.BPV_TT, 
        new IPoint3d(w, 0.0)); 
    cornersGeometryI.add(c02);

    GeometryCorner c03 = new GeometryCorner("c03", Mesh.BPV_TT, 
        new IPoint3d(l1, 0.0)); 
    cornersGeometryI.add(c03);

    GeometryCorner c04 = new GeometryCorner("c04", Mesh.BPV_FF, 
        new IPoint3d(l1, l2)); 
    cornersGeometryI.add(c04);

    GeometryCorner c05 = new GeometryCorner("c05", Mesh.BPV_FF, 
        new IPoint3d(w, l2)); 
    cornersGeometryI.add(c05);

    GeometryCorner c06 = new GeometryCorner("c06", Mesh.BPV_FF, 
        new IPoint3d(0.0, l2)); 
    cornersGeometryI.add(c06);
    
    GeometryCorner c07 = new GeometryCorner("c07", Mesh.BPV_FF, 
        new IPoint3d(0.0, l3+(2*h))); 
    cornersGeometryI.add(c07);
    
    GeometryCorner c08 = new GeometryCorner("c08", Mesh.BPV_FF, 
        new IPoint3d(a-s, l3 + (2*h))); 
    cornersGeometryI.add(c08);

    GeometryCorner c09 = new GeometryCorner("c09", Mesh.BPV_FF, 
        new IPoint3d(a, l3+s+l)); 
    cornersGeometryI.add(c09);
    
    GeometryCorner c10 = new GeometryCorner("c10", Mesh.BPV_FF, 
        new IPoint3d(a, l3+s)); 
    cornersGeometryI.add(c10);
    
    GeometryCorner c11 = new GeometryCorner("c11", Mesh.BPV_FF, 
        new IPoint3d(a-s, l3)); 
    cornersGeometryI.add(c11);
    
    GeometryCorner c12 = new GeometryCorner("c12", Mesh.BPV_FF, 
        new IPoint3d(0.0, l3)); 
    cornersGeometryI.add(c12);
    
    
    
    GeometryCorner c13 = new GeometryCorner("c13", new IPoint3d(a+l, l3+s)); 
    cornersGeometryI.add(c13);
    
    GeometryCorner c14 = new GeometryCorner("c14", new IPoint3d(a+l, l3+s+l)); 
    cornersGeometryI.add(c14);

    // Instantiating geometry edges:

    ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();

    GeometryEdge edgeC01C02 = new GeometryLine("edgeC01C02", Mesh.BPV_TT, c01, c02, neW, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC01C02);
    
    GeometryEdge edgeC02C03 = new GeometryLine("edgeC02C03", Mesh.BPV_TT, c02, c03, neL01, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC02C03);
    
    GeometryEdge edgeC03C04 = new GeometryLine("edgeC03C04", Mesh.BPV_FF, c03, c04, neL02, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC03C04);
    
    GeometryEdge edgeC04C05 = new GeometryLine("edgeC04C05", Mesh.BPV_TT, c04, c05, neL01, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC04C05);
    
    GeometryEdge edgeC05C06 = new GeometryLine("edgeC05C06", Mesh.BPV_TT, c05, c06, neW, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC05C06);
    
    GeometryEdge edgeC06C07 = new GeometryLine("edgeC06C07", Mesh.BPV_FF, c06, c07, neL03, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC06C07);
    
    GeometryEdge edgeC07C08 = new GeometryLine("edgeC07C08", Mesh.BPV_FF, c07, c08, neA, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC07C08);
    
    GeometryEdge edgeC08C09 = new GeometryLine("edgeC08C09", Mesh.BPV_FF, c08, c09, neS, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC08C09);
    
    GeometryEdge edgeC09C10 = new GeometryLine("edgeC09C10", Mesh.BPV_FF, c09, c10, 1, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC09C10);
    
    GeometryEdge edgeC10C11 = new GeometryLine("edgeC10C11", Mesh.BPV_FF, c10, c11, neS, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC10C11);
    
    GeometryEdge edgeC11C12 = new GeometryLine("edgeC11C12", Mesh.BPV_FF, c11, c12, neA, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC11C12);
    
    GeometryEdge edgeC12C01 = new GeometryLine("edgeC12C01", Mesh.BPV_FF, c12, c01, neL03, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC12C01);
    
    
    GeometryEdge edgeC10C13 = new GeometryLine("edgeC10C13", c10, c13, 1, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC10C13);
    
    GeometryEdge edgeC13C14 = new GeometryLine("edgeC13C14", c13, c14, 1, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC13C14);
    
    GeometryEdge edgeC14C09 = new GeometryLine("edgeC14C09", c14, c09, 1, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC14C09);

    // Instantiating geometry surfaces:

    ArrayList<GeometrySurface> surfacesGeometryI = new ArrayList<GeometrySurface>();

    GeometrySurface surfA = new GeometrySurface("sA", 
        edgeC14C09, edgeC09C10, edgeC10C13, edgeC13C14, +1, +1, +1, +1); 
    surfacesGeometryI.add(surfA);

    // Instantiating geometry to mesh:

    BemMesh toMeshI = new BemMesh2D(model, discretizationFactor, 
        cornersGeometryI, edgesGeometryI, surfacesGeometryI);
    bemMesh.add(toMeshI);

  }

  @Override
  public void setParticularBoundaryConditions(ArrayList<BemMesh> mesh) {

    BemModel model = mesh.get(0).getModel();
    
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, 
       new IPoint3d(0.0, 0.0), Mesh.BPV_TT);
    
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, 
        new IPoint3d(w, 0.0), Mesh.BPV_TT);
    
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, 
        new IPoint3d(l1, 0.0), Mesh.BPV_TT);
    
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, 
        new IPoint3d(l1, l2), Mesh.BPV_TT);
    
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, 
        new IPoint3d(w, l2), Mesh.BPV_TT);
    
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, 
        new IPoint3d(0.0, l2), Mesh.BPV_TT);

  }

  @Override
  public void setUpLoadings(ArrayList<BemMesh> mesh) {

    BemModel model = mesh.get(0).getModel();

   // double q1 = (1.0) * (p / (w * t));
   // double[] dload1 = new double[] {0.0, +1.0 * q1};
//
  //  BemLoadings.applyConstantLoad(dload1, Geometry.getGeometryEdge("edgeC05C06", 
     //   mesh.get(0).getEdgesGeometry()), model);
    
    //BemLoadings.applyConstantLoad(dload1, Geometry.getGeometryEdge("edgeC04C05", 
     //   mesh.get(0).getEdgesGeometry()), model);
    
    double[] dDisp1 = new double[] { 0.0, 0.05 };
    BemLoadings.applyConstantDisp(dDisp1, Geometry.getGeometryEdge("edgeC05C06", mesh.get(0).getEdgesGeometry()), model);
    BemLoadings.applyConstantDisp(dDisp1, Geometry.getGeometryEdge("edgeC04C05", mesh.get(0).getEdgesGeometry()), model);

  }

  @Override
  public void activateParticularCells(BemModel model) {

    double tol = (2*h) * 0.00001;

    double x1 = a - tol;
    double x2 = a + tol;
    double y1 = l3 + s - tol;
    double y2 = l3 + s +l + tol;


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

    model.setLabel(model.getLabel() + "_" + "L" + (int) (l1) 
        + "H" + (int) (l2) + "a" + (int) (a) + "w" + (int) (w));
    setFactorLessCode("");

  }

  @Override
  public void setUpModelParameters(BemModel model) {

    ((BemProblemDriver) model.getProblemDriver()).setFundamentalSolution(new Kelvin2DPlaneStress());
    model.setGlobalAnalysisModel(new BemPlaneStress());
    model.setLabel(this.getClass().getSimpleName());
    model.setCellGC(new CellWithEmbeddedDiscontinuityGenerationCriteria());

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
    if (Solver.getIterativeStrategy().equals(IterativeStrategySelector.ARC_LENGHT_CYLINDRICAL)) {
      double loadFactor = 400.0;
      IterativeStrategySelector.setUplIterativeStrategy(loadFactor, solution);
      return true;
    }
    if (Solver.getIterativeStrategy().equals(IterativeStrategySelector.STRAIN_CONTROL)) {
      double strainTotalFactor = 0.1;
      String nodeControl = "NE610";
      IVector matC = new IVector(new double[]{1.0, 1.0, 1.0});
      IterativeStrategySelector.setUpStrainControlIterativeStrategy(strainTotalFactor, 
          nodeControl, matC, solution);
      return true;
    }
    return false;

  }

}