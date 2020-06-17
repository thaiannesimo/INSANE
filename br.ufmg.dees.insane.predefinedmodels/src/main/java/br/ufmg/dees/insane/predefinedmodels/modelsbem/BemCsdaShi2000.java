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

/** This class represents the problem of traction of double notched strip.
 *  Reference: Shi, c., van Dam, A. G., van Mier, J. G. M. and Sluys, L. J.
 *               Crack interaction in concrete. Materials for Buildings and
 *               Structures EUROMAT, Wittmann Ed., 6, 125-131, 2000.               
 *  See: Sancho, J. M., Planas, J., Galvez, J. C., Reyes, E., Cendon, D. A.
 *         An embedded cohesive crack model for finite element analysis of
 *         mixed mode fracture of concrete. Fatigue & Fracture Eng. Mat. Structu., 2006.
 * */
public class BemCsdaShi2000 extends BemModelInstance {

//Original
//private static double dE = 31000.0;
//private static double dNu = 0.2;
//
//private static double ft = 3.0;
//private static double gf = 0.05;
//Original

private static double dE = 24000.0;
private static double dNu = 0.2;

private static double ft = 2.4;
private static double gf = 0.059;

  private static double h = 120.0;
  private static double b = 60.0;
  private static double t = 10.0;
  private static double w = 2.0; //Original
  private static double cellSize = 1.5;
  private static double a = 10.0;
  private static double s = 15.0;
  
  private static int n = 8;
  
  private static double d = s + w + (n * w);

  private static double largeElemSize = 5.0;
  private static double smallElemSize = 1.0;
  
  private static int neBsup = (int) (0.5 * b / largeElemSize);
  private static int neA = (int) (a / smallElemSize);
  private static int neHcoarse = (int) (0.5 * (h - d) / largeElemSize);
  private static int neHref1 = (int) (0.5 * (d + s - w) / smallElemSize);
  private static int neHref2 = (int) (0.5 * (d - s - w) / smallElemSize);
  
  private static int neBinf = 4 * neBsup;
  private static int neW = 1;

  private static double p = 1000.0;

  private static Double[] dispCtrlParameters = new Double[] { 10., 2., +0.2 };

  // --------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------

  @Override
  public void setUpGeometryAndDiscretizationParameters(BemModel model, 
      ArrayList<BemMesh> bemMesh, Integer discretizationFactor) {

    // Instantiating geometry corners:

    ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();

    GeometryCorner c01 = new GeometryCorner("c01", Mesh.BPV_TT, new IPoint3d(0.0, 0.0));
    cornersGeometryI.add(c01);
    
    GeometryCorner c02 = new GeometryCorner("c02", Mesh.BPV_TT, new IPoint3d(b, 0.0)); 
    cornersGeometryI.add(c02);
    
    GeometryCorner c03 = new GeometryCorner("c03", Mesh.BPV_FF, new IPoint3d(b, 0.5 * (h - d))); 
    cornersGeometryI.add(c03);
    
    GeometryCorner c04 = new GeometryCorner("c04", Mesh.BPV_FF, new IPoint3d(b, 0.5 * (h + s - w))); 
    cornersGeometryI.add(c04);
    
    GeometryCorner c05 = new GeometryCorner("c05", Mesh.BPV_FF, new IPoint3d(b - a + (2 - cellSize)/2, 0.5 * (h + s - w))); 
    cornersGeometryI.add(c05);
    
    GeometryCorner c06 = new GeometryCorner("c06", Mesh.BPV_FF, new IPoint3d(b - a + (2 - cellSize)/2, 0.5 * (h + s + w))); 
    cornersGeometryI.add(c06);
    
    GeometryCorner c07 = new GeometryCorner("c07", Mesh.BPV_FF, new IPoint3d(b, 0.5 * (h + s + w))); 
    cornersGeometryI.add(c07);
    
    GeometryCorner c08 = new GeometryCorner("c08", Mesh.BPV_FF, new IPoint3d(b, 0.5 * (h + d))); 
    cornersGeometryI.add(c08);
    
    GeometryCorner c09 = new GeometryCorner("c09", Mesh.BPV_TT, new IPoint3d(b, h)); 
    cornersGeometryI.add(c09);
    
    GeometryCorner c10 = new GeometryCorner("c10", Mesh.BPV_TT, new IPoint3d(0.5 * b, h)); 
    cornersGeometryI.add(c10);
    
    GeometryCorner c11 = new GeometryCorner("c11", Mesh.BPV_TT, new IPoint3d(0.0, h)); 
    cornersGeometryI.add(c11);
    
    GeometryCorner c12 = new GeometryCorner("c12", Mesh.BPV_FF, new IPoint3d(0.0, 0.5 * (h + d))); 
    cornersGeometryI.add(c12);
    
    GeometryCorner c13 = new GeometryCorner("c13", Mesh.BPV_FF, new IPoint3d(0.0, 0.5 * (h - s + w))); 
    cornersGeometryI.add(c13);
    
    GeometryCorner c14 = new GeometryCorner("c14", Mesh.BPV_FF, new IPoint3d(a - (2 - cellSize)/2, 0.5 * (h - s + w))); 
    cornersGeometryI.add(c14);
    
    GeometryCorner c15 = new GeometryCorner("c15", Mesh.BPV_FF, new IPoint3d(a - (2 - cellSize)/2, 0.5 * (h - s - w))); 
    cornersGeometryI.add(c15);
    
    GeometryCorner c16 = new GeometryCorner("c16", Mesh.BPV_FF, new IPoint3d(0.0, 0.5 * (h - s - w))); 
    cornersGeometryI.add(c16);
    
    GeometryCorner c17 = new GeometryCorner("c17", Mesh.BPV_FF, new IPoint3d(0.0, 0.5 * (h - d))); 
    cornersGeometryI.add(c17);
    
    GeometryCorner c18 = new GeometryCorner("c18", new IPoint3d(b - a - cellSize, 0.5 * (h + s + cellSize))); 
    cornersGeometryI.add(c18);
    
    GeometryCorner c19 = new GeometryCorner("c19", new IPoint3d(b - a - cellSize, 0.5 * (h + s - cellSize))); 
    cornersGeometryI.add(c19);
    
    GeometryCorner c20 = new GeometryCorner("c20", new IPoint3d(a + cellSize, 0.5 * (h - s - cellSize))); 
    cornersGeometryI.add(c20);
    
    GeometryCorner c21 = new GeometryCorner("c21", new IPoint3d(a + cellSize, 0.5 * (h - s + cellSize))); 
    cornersGeometryI.add(c21);
    
  
    GeometryCorner c22 = new GeometryCorner("c22", Mesh.BPV_FF, new IPoint3d(b - a, 0.5 * (h + s - cellSize))); 
    cornersGeometryI.add(c22);
    
    GeometryCorner c23 = new GeometryCorner("c23", Mesh.BPV_FF, new IPoint3d(b - a, 0.5 * (h + s + cellSize))); 
    cornersGeometryI.add(c23);
    
    GeometryCorner c24 = new GeometryCorner("c24", Mesh.BPV_FF, new IPoint3d(a, 0.5 * (h - s + cellSize))); 
    cornersGeometryI.add(c24);
    
    GeometryCorner c25 = new GeometryCorner("c25", Mesh.BPV_FF, new IPoint3d(a, 0.5 * (h - s - cellSize))); 
    cornersGeometryI.add(c25);

    // Instantiating geometry edges:

    ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();

    GeometryEdge edgeC01C02 = new GeometryLine("edgeC01C02", Mesh.BPV_TT, c01, c02, neBinf, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC01C02);
    
    GeometryEdge edgeC02C03 = new GeometryLine("edgeC02C03", Mesh.BPV_FF, c02, c03, neHcoarse, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC02C03);
    
    GeometryEdge edgeC03C04 = new GeometryLine("edgeC03C04", Mesh.BPV_FF, c03, c04, neHref1, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC03C04);
    
    GeometryEdge edgeC04C05 = new GeometryLine("edgeC04C05", Mesh.BPV_FF, c04, c05, neA, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC04C05);
    
    
    GeometryEdge edgeC05C22 = new GeometryLine("edgeC05C22", Mesh.BPV_FF, c05, c22, neW, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC05C22);
    
    GeometryEdge edgeC22C23 = new GeometryLine("edgeC22C23", Mesh.BPV_FF, c22, c23, neW, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC22C23);
    
    GeometryEdge edgeC23C06 = new GeometryLine("edgeC23C06", Mesh.BPV_FF, c23, c06, neW, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC23C06);
    
    
    GeometryEdge edgeC06C07 = new GeometryLine("edgeC06C07", Mesh.BPV_FF, c06, c07, neA, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC06C07);
    
    GeometryEdge edgeC07C08 = new GeometryLine("edgeC07C08", Mesh.BPV_FF, c07, c08, neHref2, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC07C08);
    
    GeometryEdge edgeC08C09 = new GeometryLine("edgeC08C09", Mesh.BPV_FF, c08, c09, neHcoarse, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC08C09);
    
    GeometryEdge edgeC09C10 = new GeometryLine("edgeC09C10", Mesh.BPV_TT, c09, c10, neBsup, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC09C10);
    
    GeometryEdge edgeC10C11 = new GeometryLine("edgeC10C11", Mesh.BPV_TT, c10, c11, neBsup, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC10C11);

    GeometryEdge edgeC11C12 = new GeometryLine("edgeC11C12", Mesh.BPV_FF, c11, c12, neHcoarse, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC11C12);
    
    GeometryEdge edgeC12C13 = new GeometryLine("edgeC12C13", Mesh.BPV_FF, c12, c13, neHref1, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC12C13);
    
    GeometryEdge edgeC13C14 = new GeometryLine("edgeC13C14", Mesh.BPV_FF, c13, c14, neA, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC13C14);
    
    
    GeometryEdge edgeC14C24 = new GeometryLine("edgeC14C24", Mesh.BPV_FF, c14, c24, neW, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC14C24);
    
    GeometryEdge edgeC24C25 = new GeometryLine("edgeC24C25", Mesh.BPV_FF, c24, c25, neW, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC24C25);
    
    GeometryEdge edgeC25C15 = new GeometryLine("edgeC25C15", Mesh.BPV_FF, c25, c15, neW, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC25C15);
    
    
    GeometryEdge edgeC15C16 = new GeometryLine("edgeC15C16", Mesh.BPV_FF, c15, c16, neA, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC15C16);
    
    GeometryEdge edgeC16C17 = new GeometryLine("edgeC16C17", Mesh.BPV_FF, c16, c17, neHref2, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC16C17);
    
    GeometryEdge edgeC17C01 = new GeometryLine("edgeC17C01", Mesh.BPV_FF, c17, c01, neHcoarse, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC17C01);

    GeometryEdge edgeC23C18 = new GeometryLine("edgeC23C18", c23, c18, neW, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC23C18);
    
    GeometryEdge edgeC18C19 = new GeometryLine("edgeC18C19", c18, c19, neW, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC18C19);
    
    GeometryEdge edgeC19C22 = new GeometryLine("edgeC19C22", c19, c22, neW, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC19C22);
    
    
    GeometryEdge edgeC25C20 = new GeometryLine("edgeC25C20", c25, c20, neW, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC25C20);
    
    GeometryEdge edgeC20C21 = new GeometryLine("edgeC20C21", c20, c21, neW, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC20C21);
    
    GeometryEdge edgeC21C24 = new GeometryLine("edgeC21C24", c21, c24, neW, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC21C24);

    // Instantiating geometry surfaces:

    ArrayList<GeometrySurface> surfacesGeometryI = new ArrayList<GeometrySurface>();

    GeometrySurface surfA = new GeometrySurface("sA", edgeC19C22, edgeC22C23, edgeC23C18, edgeC18C19, +1, +1, +1, +1); 
    surfacesGeometryI.add(surfA);
    
    GeometrySurface surfB = new GeometrySurface("sB", edgeC21C24, edgeC24C25, edgeC25C20, edgeC20C21, +1, +1, +1, +1); 
    surfacesGeometryI.add(surfB);

    // Instantiating geometry to mesh:

    BemMesh toMeshI = new BemMesh2D(model, discretizationFactor, cornersGeometryI, edgesGeometryI, surfacesGeometryI);
    bemMesh.add(toMeshI);

  }

  @Override
  public void setParticularBoundaryConditions(ArrayList<BemMesh> mesh) {
    
//    BemModel model = mesh.get(0).getModel();
//    
//    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, 
//        new IPoint3d(b, h), Mesh.BPV_TT);
//    
//    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, 
//        new IPoint3d(0.0, h), Mesh.BPV_TT);

  }

  @Override
  public void setUpLoadings(ArrayList<BemMesh> mesh) {

    BemModel model = mesh.get(0).getModel();

    // Traction prescribed:    
    //double q = p / (b * t);
    //double[] dload1 = new double[] {0.0, +1.0 * q};
    //BemLoadings.applyConstantLoad(dload1, Geometry.getGeometryEdge("edgeC09C10", mesh.get(0).getEdgesGeometry()), model);
    //BemLoadings.applyConstantLoad(dload1, Geometry.getGeometryEdge("edgeC10C11", mesh.get(0).getEdgesGeometry()), model);
    
    // Displacement prescribed:    
    double[] dDisp1 = new double[] { 0.0, 0.2 };
    BemLoadings.applyConstantDisp(dDisp1, Geometry.getGeometryEdge("edgeC09C10", mesh.get(0).getEdgesGeometry()), model);
    BemLoadings.applyConstantDisp(dDisp1, Geometry.getGeometryEdge("edgeC10C11", mesh.get(0).getEdgesGeometry()), model);

  }

  @Override
  public void activateParticularCells(BemModel model) {

    double tol = w * 0.00001;
    
    double x1 = a - tol;
    double x2 = a + tol;
    double y1 = 0.5 * (h - s - cellSize) - tol;
    double y2 = 0.5 * (h - s + cellSize)  + tol;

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
            ((BemElementWithEmbeddedDiscontLinearDisplacements) elem).setInitDiscontPos(0.5);
          }

        }

      }

    }
    
    x1 = b - a - tol;
    x2 = b - a + tol;
    y1 = 0.5 * (h + s - cellSize) - tol;
    y2 = 0.5 * (h + s + cellSize)  + tol;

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
            ((BemElementWithEmbeddedDiscontLinearDisplacements) elem).setInitDiscontPos(0.5);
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

    model.setLabel(model.getLabel() + "_" + "H" + (int) (h) + "B" + (int) (b) + "A" 
        + (int) (a) + "W" + (int) (w) + "S" + (int) (s));
    setFactorLessCode("");

  }

  @Override
  public void setUpModelParameters(BemModel model) {

    ((BemProblemDriver) model.getProblemDriver()).setFundamentalSolution(new Kelvin2DPlaneStress());
    model.setGlobalAnalysisModel(new BemPlaneStress());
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