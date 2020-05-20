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

/** This class represents the mixed mode fracture test by Galvez et al., 1998. */
public class BemCsdaGalvez1998 extends BemModelInstance {

  private static double dE = 38000.0;
  private static double dNu = 0.18;
  
  private static double ft = 3.0;
  private static double gf = 0.069;
  
  private static double l01 = 37.5;
  private static double l02 = 225.0;
  private static double l03 = 75.0;
  private static double l04 = 150.0;
  private static double l05 = 150.0;
  private static double l06 = 37.5;
  private static double h = 150.0;
  private static double w = 2.0;
  private static double cellSize = 0.5; // Test
  private static double a = 75.0;
  private static double loadSize = 0.003;
  //private static double lc = 0.3; // Force in 4 Points - Original
 // private static double lc = 0.6; // Force in 3 Points - Original
  private static double lc = 0.8; // Force in 3 Points - Test
  
  private static double lcAux = lc;
  
  private static double side = Math.sqrt((lc*lc) + (lcAux*lcAux));
  
  private static double theta = Math.atan(lcAux/lc);
  
  private static double lx = 0.95;//0.16;//0.95;//side * Math.cos(theta);
  private static double ly = 0.6;//0.1;//0.6;//side * Math.sin(theta);
  
  private static double t = 50.0;
  
  private static int neL01 = 10;
  private static int neL02 = 60;
  private static int neL03 = 30;
  private static int neL04 = 60;
  private static int neL05 = 40;
  private static int neL06 = 10;
  private static int neH = 40;
  private static int neW = 3;
  private static int neA = 50;
  private static int neLoad = 1;

  private static double p = 1000.0;
  
  //private static Double[] dispCtrlParameters = new Double[] { 20., 2., +0.8 };
  //private static Double[] dispCtrlParameters = new Double[] { 9., 1., -0.2 };
  //private static Double[] dispCtrlParameters = new Double[] { 16., 2., -0.8 };
  //private static Double[] dispCtrlParameters = new Double[] { 3., 1., -0.8 };
   //private static Double[] dispCtrlParameters = new Double[] { 4., 1., -0.5 };
  private static Double[] dispCtrlParameters = new Double[] { 9., 2., -0.2 };

  // ---------------------------------------------------------------------------------------------------------------
  // ---------------------------------------------------------------------------------------------------------------
  // ---------------------------------------------------------------------------------------------------------------

  @Override
  public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh, Integer discretizationFactor) {
    
    // Instantiating geometry corners:

    ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();
    
    GeometryCorner c01 = new GeometryCorner("c01", Mesh.BPV_FF, new IPoint3d(0.0, 0.0)); 
    cornersGeometryI.add(c01);
    
    GeometryCorner c02 = new GeometryCorner("c02", Mesh.BPV_FF, new IPoint3d(l01, 0.0)); 
    cornersGeometryI.add(c02);
    
    GeometryCorner c03 = new GeometryCorner("c03", Mesh.BPV_FF, new IPoint3d(l01 + l02, 0.0)); 
    cornersGeometryI.add(c03);
    
    GeometryCorner c04 = new GeometryCorner("c04", Mesh.BPV_FF, new IPoint3d(l01 + l02 + l03 - 0.5 * w, 0.0)); 
    cornersGeometryI.add(c04);
    
//    GeometryCorner c05 = new GeometryCorner("c05", Mesh.BPV_FF, new IPoint3d(l01 + l02 + l03 - 0.5 * w, a - ly)); 
//    cornersGeometryI.add(c05);
//    
//    GeometryCorner c06 = new GeometryCorner("c06", Mesh.BPV_FF, new IPoint3d(l01 + l02 + l03 - 0.5 * w + lx, a)); 
//    cornersGeometryI.add(c06);
    
    GeometryCorner c05 = new GeometryCorner("c05", Mesh.BPV_FF, new IPoint3d(l01 + l02 + l03 - 0.5 * w, a - lc)); 
    cornersGeometryI.add(c05);
    
    GeometryCorner c06 = new GeometryCorner("c06", Mesh.BPV_FF, new IPoint3d(l01 + l02 + l03 - 0.5 * w + lc, a)); 
    cornersGeometryI.add(c06);
    
    //Modificado
    
//  GeometryCorner c05 = new GeometryCorner("c05", Mesh.BPV_FF, new IPoint3d(l01 + l02 + l03 - 0.5 * w, a)); 
//  cornersGeometryI.add(c05);
//  
//  GeometryCorner c06 = new GeometryCorner("c06", Mesh.BPV_FF, new IPoint3d(l01 + l02 + l03 + 0.5 * w - cellSize, a)); 
//  cornersGeometryI.add(c06);
//  
//  GeometryCorner c07 = new GeometryCorner("c07", Mesh.BPV_FF, new IPoint3d(l01 + l02 + l03 + 0.5 * w, a)); 
//  cornersGeometryI.add(c07);
    
    //-----------------------------------------------
    
//    GeometryCorner c07 = new GeometryCorner("c07", Mesh.BPV_FF, new IPoint3d(l01 + l02 + l03 + 0.5 * w - lx, a)); 
//    cornersGeometryI.add(c07);
//    
//    GeometryCorner c08 = new GeometryCorner("c08", Mesh.BPV_FF, new IPoint3d(l01 + l02 + l03 + 0.5 * w, a - ly)); 
//    cornersGeometryI.add(c08);
    
    GeometryCorner c07 = new GeometryCorner("c07", Mesh.BPV_FF, new IPoint3d(l01 + l02 + l03 + 0.5 * w - lc, a)); 
    cornersGeometryI.add(c07);
    
    GeometryCorner c08 = new GeometryCorner("c08", Mesh.BPV_FF, new IPoint3d(l01 + l02 + l03 + 0.5 * w, a - lc)); 
    cornersGeometryI.add(c08);
    
    //Modificado
    
    
//  GeometryCorner c07 = new GeometryCorner("c07", Mesh.BPV_FF, new IPoint3d(l01 + l02 + l03 + 0.5 * cellSize, a)); 
//  cornersGeometryI.add(c07);
//
//  GeometryCorner c08 = new GeometryCorner("c08", Mesh.BPV_FF, new IPoint3d(l01 + l02 + l03 + 0.5 * w, a)); 
//  cornersGeometryI.add(c08);
    
    //-----------------------------------------------
    
    GeometryCorner c09 = new GeometryCorner("c09", Mesh.BPV_FF, new IPoint3d(l01 + l02 + l03 + 0.5 * w, 0.0)); 
    cornersGeometryI.add(c09);
    
    GeometryCorner c10 = new GeometryCorner("c10", Mesh.BPV_FF, new IPoint3d(l01 + l02 + l03 + l04, 0.0)); 
    cornersGeometryI.add(c10);
    
    GeometryCorner c11 = new GeometryCorner("c11", Mesh.BPV_FF, new IPoint3d(l01 + l02 + l03 + l04 + l05, 0.0)); 
    cornersGeometryI.add(c11);
    
    GeometryCorner c12 = new GeometryCorner("c12", Mesh.BPV_FF, new IPoint3d(l01 + l02 + l03 + l04 + l05 + l06, 0.0)); 
    cornersGeometryI.add(c12);
    
    GeometryCorner c13 = new GeometryCorner("c13", Mesh.BPV_FF, new IPoint3d(l01 + l02 + l03 + l04 + l05 + l06, h)); 
    cornersGeometryI.add(c13);
    
    GeometryCorner c14 = new GeometryCorner("c14", Mesh.BPV_FF, new IPoint3d(l01 + l02 + l03 + l04 + l05, h)); 
    cornersGeometryI.add(c14);
    
    GeometryCorner c15 = new GeometryCorner("c15", Mesh.BPV_FF, new IPoint3d(l01 + l02 + l03 + l04 + 0.5 * loadSize, h)); 
    cornersGeometryI.add(c15);
    
    GeometryCorner c16 = new GeometryCorner("c16", Mesh.BPV_FF, new IPoint3d(l01 + l02 + l03 + l04, h)); 
    cornersGeometryI.add(c16);
    
    GeometryCorner c17 = new GeometryCorner("c17", Mesh.BPV_FF, new IPoint3d(l01 + l02 + l03 + l04 - 0.5 * loadSize, h)); 
    cornersGeometryI.add(c17);
    
    GeometryCorner c18 = new GeometryCorner("c18", Mesh.BPV_FF, new IPoint3d(l01 + l02 + l03, h)); 
    cornersGeometryI.add(c18);
    
    GeometryCorner c19 = new GeometryCorner("c19", Mesh.BPV_FF, new IPoint3d(l01 + l02, h)); 
    cornersGeometryI.add(c19);
    
    GeometryCorner c20 = new GeometryCorner("c20", Mesh.BPV_FF, new IPoint3d(l01, h)); 
    cornersGeometryI.add(c20);
    
    GeometryCorner c21 = new GeometryCorner("c21", Mesh.BPV_FF, new IPoint3d(0.0, h)); 
    cornersGeometryI.add(c21);
    
//    GeometryCorner c22 = new GeometryCorner("c22", new IPoint3d(l01 + l02 + l03 + 0.5 * w + ly, a-ly+lx)); 
//    cornersGeometryI.add(c22);
//    
//    GeometryCorner c23 = new GeometryCorner("c23", new IPoint3d(l01 + l02 + l03 + 0.5 * w - lx + ly, a + lx)); 
//    cornersGeometryI.add(c23);

    GeometryCorner c22 = new GeometryCorner("c22", new IPoint3d(l01 + l02 + l03 + 0.5 * w + lc, a)); 
    cornersGeometryI.add(c22);
    
    GeometryCorner c23 = new GeometryCorner("c23", new IPoint3d(l01 + l02 + l03 + 0.5 * w, a + lc)); 
    cornersGeometryI.add(c23);
    
    //Modificado
    
//    GeometryCorner c22 = new GeometryCorner("c22", new IPoint3d(l01 + l02 + l03 + 0.5 * w, a + cellSize)); 
//    cornersGeometryI.add(c22);
//    
//    GeometryCorner c23 = new GeometryCorner("c23", new IPoint3d(l01 + l02 + l03 + 0.5 * w - cellSize, a + cellSize)); 
//    cornersGeometryI.add(c23);
    
    //-----------------------------------------------
    
    // Instantiating geometry edges:

    ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();

    GeometryEdge edgeC01C02 = new GeometryLine("edgeC01C02", Mesh.BPV_FF, c01, c02, neL01, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC01C02);
    
    GeometryEdge edgeC02C03 = new GeometryLine("edgeC02C03", Mesh.BPV_FF, c02, c03, neL02, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC02C03);
    
    GeometryEdge edgeC03C04 = new GeometryLine("edgeC03C04", Mesh.BPV_FF, c03, c04, neL03, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC03C04);
    
    GeometryEdge edgeC04C05 = new GeometryLine("edgeC04C05", Mesh.BPV_FF, c04, c05, neA, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC04C05);
    
    GeometryEdge edgeC05C06 = new GeometryLine("edgeC05C06", Mesh.BPV_FF, c05, c06, 1, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC05C06);
    
    GeometryEdge edgeC06C07 = new GeometryLine("edgeC06C07", Mesh.BPV_FF, c06, c07, neW, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC06C07);
    
    GeometryEdge edgeC07C08 = new GeometryLine("edgeC07C08", Mesh.BPV_FF, c07, c08, 1, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC07C08);
    
//  GeometryEdge edgeC05C06 = new GeometryLine("edgeC05C06", Mesh.BPV_FF, c05, c06, neW, Shapes.LINEAR); 
//  edgesGeometryI.add(edgeC05C06);
//  
//  GeometryEdge edgeC06C07 = new GeometryLine("edgeC06C07", Mesh.BPV_FF, c06, c07, 1, Shapes.LINEAR); 
//  edgesGeometryI.add(edgeC06C07);
//  
//  GeometryEdge edgeC07C09 = new GeometryLine("edgeC07C09", Mesh.BPV_FF, c07, c09, neA, Shapes.LINEAR); 
//  edgesGeometryI.add(edgeC07C09);
    
    
    GeometryEdge edgeC08C09 = new GeometryLine("edgeC08C09", Mesh.BPV_FF, c08, c09, neA, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC08C09);
    
    GeometryEdge edgeC09C10 = new GeometryLine("edgeC09C10", Mesh.BPV_FF, c09, c10, neL04, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC09C10);
    
    GeometryEdge edgeC10C11 = new GeometryLine("edgeC10C11", Mesh.BPV_FF, c10, c11, neL05, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC10C11);
    
    GeometryEdge edgeC11C12 = new GeometryLine("edgeC11C12", Mesh.BPV_FF, c11, c12, neL06, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC11C12);
    
    GeometryEdge edgeC12C13 = new GeometryLine("edgeC12C13", Mesh.BPV_FF, c12, c13, neH, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC12C13);
    
    GeometryEdge edgeC13C14 = new GeometryLine("edgeC13C14", Mesh.BPV_FF, c13, c14, neL06, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC13C14);
    
    GeometryEdge edgeC14C15 = new GeometryLine("edgeC14C15", Mesh.BPV_FF, c14, c15, neL05, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC14C15);
    
    GeometryEdge edgeC15C16 = new GeometryLine("edgeC15C16", Mesh.BPV_FF, c15, c16, neLoad, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC15C16);
    
    GeometryEdge edgeC16C17 = new GeometryLine("edgeC16C17", Mesh.BPV_FF, c16, c17, neLoad, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC16C17);
    
    GeometryEdge edgeC17C18 = new GeometryLine("edgeC17C18", Mesh.BPV_FF, c17, c18, neL04, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC17C18);
    
    GeometryEdge edgeC18C19 = new GeometryLine("edgeC18C19", Mesh.BPV_FF, c18, c19, neL03, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC18C19);
    
    GeometryEdge edgeC19C20 = new GeometryLine("edgeC19C20", Mesh.BPV_FF, c19, c20, neL02, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC19C20);
    
    GeometryEdge edgeC20C21 = new GeometryLine("edgeC20C21", Mesh.BPV_FF, c20, c21, neL01, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC20C21);
    
    GeometryEdge edgeC21C01 = new GeometryLine("edgeC21C01", Mesh.BPV_FF, c21, c01, neH, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC21C01);

    GeometryEdge edgeC08C22 = new GeometryLine("edgeC08C22", c08, c22, 1, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC08C22);
    
    GeometryEdge edgeC22C23 = new GeometryLine("edgeC22C23", c22, c23, 1, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC22C23);
    
    GeometryEdge edgeC23C07 = new GeometryLine("edgeC23C07", c23, c07, 1, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC23C07);
    
//  GeometryEdge edgeC07C22 = new GeometryLine("edgeC07C22", c07, c22, 1, Shapes.LINEAR); 
//  edgesGeometryI.add(edgeC07C22);
//  
//  GeometryEdge edgeC22C23 = new GeometryLine("edgeC22C23", c22, c23, 1, Shapes.LINEAR); 
//  edgesGeometryI.add(edgeC22C23);
//  
//  GeometryEdge edgeC23C06 = new GeometryLine("edgeC23C06", c23, c06, 1, Shapes.LINEAR); 
//  edgesGeometryI.add(edgeC23C06);
        
    // Instantiating geometry surfaces:

    ArrayList<GeometrySurface> surfacesGeometryI = new ArrayList<GeometrySurface>();

    GeometrySurface sA = new GeometrySurface("sA", edgeC07C08, edgeC08C22, edgeC22C23, edgeC23C07, +1, +1, +1, +1); 
    surfacesGeometryI.add(sA);
    
//    GeometrySurface sA = new GeometrySurface("sA", edgeC06C07, edgeC07C22, edgeC22C23, edgeC23C06, +1, +1, +1, +1); 
//    surfacesGeometryI.add(sA);

    // Instantiating geometry to mesh:

    BemMesh toMeshI = new BemMesh2D(model, discretizationFactor, cornersGeometryI, edgesGeometryI, surfacesGeometryI);
    bemMesh.add(toMeshI);

  }
  
  @Override
  public void setParticularBoundaryConditions(ArrayList<BemMesh> mesh) {

    BemModel model = mesh.get(0).getModel();
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(l01 + l02, 0.0), Mesh.BPV_FT);
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(l01 + l02 + l03 + l04 + l05, 0.0), Mesh.BPV_TT);
    //Next B.C. only for Type II experiments:
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(l01, h), Mesh.BPV_FT);

  }

  @Override
  public void setUpLoadings(ArrayList<BemMesh> mesh) {

    BemModel model = mesh.get(0).getModel();
    
    double q = p / (loadSize * t);

    double[] dLoad = new double[] {0.0, -1.0 * q};

    BemLoadings.applyConstantLoad(dLoad, Geometry.getGeometryEdge("edgeC15C16", mesh.get(0).getEdgesGeometry()), model);
    BemLoadings.applyConstantLoad(dLoad, Geometry.getGeometryEdge("edgeC16C17", mesh.get(0).getEdgesGeometry()), model);

  }
  
  @Override
  public void activateParticularCells(BemModel model) {
    
    double tol = lc * 0.00001;
    
//    double x1 = l01 + l02 + l03 + 0.5 * w - lx - tol;
//    double x2 = l01 + l02 + l03 + 0.5 * w + tol;
//    double y1 = a - ly - tol;
//    double y2 = a + tol;

    double x1 = l01 + l02 + l03 + 0.5 * w - lc - tol;
    double x2 = l01 + l02 + l03 + 0.5 * w + tol;
    double y1 = a - lc - tol;
    double y2 = a + tol;
    
//    double x1 = l01 + l02 + l03 + 0.5 * w - cellSize - tol;
//    double x2 = l01 + l02 + l03 + 0.5 * w + tol;
//    double y1 = a - tol;
//    double y2 = a + tol;
    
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

    model.setLabel(model.getLabel() + "_" + "L" + (int) (l01 + l02 + l03 + l04 + l05 + l06) + "H" + (int) h + "A" + (int) a + "W" + (int) w);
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




