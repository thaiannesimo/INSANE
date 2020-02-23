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

/** This class represents a four point bending problem of a Notched beam.
 *  Reference: Arrea, M. and Ingraffea, A. R., (1982), Mixed-mode crack
 *              propagation in mortar and concrete, Tech. Report, 81-13,
 *              Department of Structural Engineering, Cornell University,
 *              Ithaca, USA.
 * */
public class BemCsdaArreaIngraffea1982 extends BemModelInstance {

  private static double dE = 32000.0;
  private static double dNu = 0.18;

  private static double ft = 3.0;
  private static double gf = 0.1;

  private static double w = 5.0;
  private static double a = 82.0;
  private static double h = 306.0;
  private static double ls = 60.0;
  private static double hs = 30.0;
  private static double p1 = 5.0;
  private static double p2 = 5.0;
  private static double t = 155.0;
  private static double l1 = 203.0;
  private static double l2 = 397.0;
  private static double l3 = 61.0;
  private static double l4 = 61.0;
  private static double l5 = 397.0;
  private static double l6 = 203.0;
//  private static double lc = 0.8; Original
  private static double lc = 2.25;
  private static double aux = 0.25*w;
  
  private static int neL01 = 10;
  private static int neL02 = 80;
  private static int neL03 = 20;
  private static int neL04 = 20;
  private static int neL03b = 10;
  private static int neL04b = 10;
  private static int neL05 = 76;
  private static int neL06 = 10;
  private static int neH = 20;
  private static int neHs = 4;
  private static int neLs = 4;
  private static int neA = 38;
  private static int neW = 3;
  private static int neLc = 1;
  private static int neP1 = 1;
  private static int neP2 = 2;

  private static double p = 1000.0;

  private static Double[] dispCtrlParameters = new Double[] { 11., 2., -0.2 };

  // --------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------

  @Override
  public void setUpGeometryAndDiscretizationParameters(BemModel model, 
      ArrayList<BemMesh> bemMesh, Integer discretizationFactor) {

    // Instantiating geometry corners:

    ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();

    GeometryCorner c01 = new GeometryCorner("c01", Mesh.BPV_FF, 
        new IPoint3d(0.0, 0.0));
    cornersGeometryI.add(c01);
    
    GeometryCorner c02 = new GeometryCorner("c02", Mesh.BPV_FF, 
        new IPoint3d(l1, 0.0)); 
    cornersGeometryI.add(c02);
    
    GeometryCorner c03 = new GeometryCorner("c03", Mesh.BPV_FF, 
        new IPoint3d(l1 + l2 - 0.5 * ls, 0.0)); 
    cornersGeometryI.add(c03);
    
    GeometryCorner c04 = new GeometryCorner("c04", Mesh.BPV_FF, 
        new IPoint3d(l1 + l2 - 0.5 * ls, -1.0 * hs)); 
    cornersGeometryI.add(c04);
    
    GeometryCorner c05 = new GeometryCorner("c05", Mesh.BPV_FF, 
        new IPoint3d(l1 + l2, -1.0 * hs)); 
    cornersGeometryI.add(c05);
    
    GeometryCorner c06 = new GeometryCorner("c06", Mesh.BPV_FF, 
        new IPoint3d(l1 + l2 + 0.5 * ls, -1.0 * hs)); 
    cornersGeometryI.add(c06);
    
    GeometryCorner c07 = new GeometryCorner("c07", Mesh.BPV_FF, 
        new IPoint3d(l1 + l2 + 0.5 * ls, 0.0)); 
    cornersGeometryI.add(c07);
    
    GeometryCorner c08 = new GeometryCorner("c08", Mesh.BPV_FF, 
        new IPoint3d(l1 + l2 + l3 - 0.5 * w, 0.0)); 
    cornersGeometryI.add(c08);
    
//    GeometryCorner c09 = new GeometryCorner("c09", Mesh.BPV_FF, 
//        new IPoint3d(l1 + l2 + l3 - 0.5 * w, a - lc)); 
//    cornersGeometryI.add(c09);
    
    GeometryCorner c09 = new GeometryCorner("c09", Mesh.BPV_FF, 
        new IPoint3d(l1 + l2 + l3 - 0.5 * w, a)); 
    cornersGeometryI.add(c09);
    
//    GeometryCorner c10 = new GeometryCorner("c10", Mesh.BPV_FF, 
//        new IPoint3d(l1 + l2 + l3 - 0.5 * w + lc, a)); 
//    cornersGeometryI.add(c10);
//    
//    GeometryCorner c11 = new GeometryCorner("c11", Mesh.BPV_FF, 
//        new IPoint3d(l1 + l2 + l3 + 0.5 * w - lc, a)); 
//    cornersGeometryI.add(c11);
    
    GeometryCorner c12 = new GeometryCorner("c12", Mesh.BPV_FF, 
        new IPoint3d(l1 + l2 + l3 + 0.5 * w, a)); 
    cornersGeometryI.add(c12);
    
    GeometryCorner c13 = new GeometryCorner("c13", Mesh.BPV_FF, 
        new IPoint3d(l1 + l2 + l3 + 0.5 * w, 0.0)); 
    cornersGeometryI.add(c13);
    
    GeometryCorner c14 = new GeometryCorner("c14", Mesh.BPV_FF, 
        new IPoint3d(l1 + l2 + l3 + l4, 0.0)); 
    cornersGeometryI.add(c14);
    
    GeometryCorner c15 = new GeometryCorner("c15", Mesh.BPV_FF, 
        new IPoint3d(l1 + l2 + l3 + l4 + l5, 0.0)); 
    cornersGeometryI.add(c15);
    
    GeometryCorner c16 = new GeometryCorner("c16", Mesh.BPV_FF, 
        new IPoint3d(l1 + l2 + l3 + l4 + l5 + l6, 0.0)); 
    cornersGeometryI.add(c16);
    
    GeometryCorner c17 = new GeometryCorner("c17", Mesh.BPV_FF, 
        new IPoint3d(l1 + l2 + l3 + l4 + l5 + l6, h)); 
    cornersGeometryI.add(c17);
    
    GeometryCorner c18 = new GeometryCorner("c18", Mesh.BPV_FF, 
        new IPoint3d(l1 + l2 + l3 + l4 + l5, h)); 
    cornersGeometryI.add(c18);
    
    GeometryCorner c19 = new GeometryCorner("c19", Mesh.BPV_FF, 
        new IPoint3d(l1 + l2 + l3 + l4 + 0.5 * ls, h)); 
    cornersGeometryI.add(c19);
    
    GeometryCorner c20 = new GeometryCorner("c20", Mesh.BPV_FF, 
        new IPoint3d(l1 + l2 + l3 + l4 + 0.5 * ls, h + hs)); 
    cornersGeometryI.add(c20);
    
    GeometryCorner c21 = new GeometryCorner("c21", Mesh.BPV_FF, 
        new IPoint3d(l1 + l2 + l3 + l4 + 0.5 * p1, h + hs)); 
    cornersGeometryI.add(c21);
    
    GeometryCorner c22 = new GeometryCorner("c22", Mesh.BPV_FF, 
        new IPoint3d(l1 + l2 + l3 + l4, h + hs)); 
    cornersGeometryI.add(c22);
    
    GeometryCorner c23 = new GeometryCorner("c23", Mesh.BPV_FF, 
        new IPoint3d(l1 + l2 + l3 + l4 - 0.5 * p1, h + hs)); 
    cornersGeometryI.add(c23);
    
    GeometryCorner c24 = new GeometryCorner("c24", Mesh.BPV_FF, 
        new IPoint3d(l1 + l2 + l3 + l4 - 0.5 * ls, h + hs)); 
    cornersGeometryI.add(c24);
    
    GeometryCorner c25 = new GeometryCorner("c25", Mesh.BPV_FF, 
        new IPoint3d(l1 + l2 + l3 + l4 - 0.5 * ls, h)); 
    cornersGeometryI.add(c25);
    
    GeometryCorner c26 = new GeometryCorner("c26", Mesh.BPV_FF, 
        new IPoint3d(l1 + l2 + l3, h)); 
    cornersGeometryI.add(c26);
    
    GeometryCorner c27 = new GeometryCorner("c27", Mesh.BPV_FF, 
        new IPoint3d(l1 + l2, h)); 
    cornersGeometryI.add(c27);
    
    GeometryCorner c28 = new GeometryCorner("c28", Mesh.BPV_FF, 
        new IPoint3d(l1 + 0.5 * p2, h)); 
    cornersGeometryI.add(c28);
    
    GeometryCorner c29 = new GeometryCorner("c29", Mesh.BPV_FF, 
        new IPoint3d(l1 - 0.5 * p2, h)); 
    cornersGeometryI.add(c29);
    
    GeometryCorner c30 = new GeometryCorner("c30", Mesh.BPV_FF, 
        new IPoint3d(0.0, h)); 
    cornersGeometryI.add(c30);

//    GeometryCorner c31 = new GeometryCorner("c31", new IPoint3d(l1 + l2 + l3 + 0.5 * w + lc, a)); 
//    cornersGeometryI.add(c31);
//    
//    GeometryCorner c32 = new GeometryCorner("c32", new IPoint3d(l1 + l2 + l3 + 0.5 * w, a + lc)); 
//    cornersGeometryI.add(c32);
    
    GeometryCorner c31 = new GeometryCorner("c31", new IPoint3d(l1 + l2 + l3 + 0.5*w + aux, a + aux)); 
    cornersGeometryI.add(c31);
    
    GeometryCorner c32 = new GeometryCorner("c32", new IPoint3d(l1 + l2 + l3 + aux, a + 0.5*w + aux)); 
    cornersGeometryI.add(c32);


    // Instantiating geometry edges:

    ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();

    GeometryEdge edgeC01C02 = new GeometryLine("edgeC01C02", Mesh.BPV_FF, c01, c02, neL01, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC01C02);
    
    GeometryEdge edgeC02C03 = new GeometryLine("edgeC02C03", Mesh.BPV_FF, c02, c03, neL02, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC02C03);
    
    GeometryEdge edgeC03C04 = new GeometryLine("edgeC03C04", Mesh.BPV_FF, c03, c04, neHs, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC03C04);
    
    GeometryEdge edgeC04C05 = new GeometryLine("edgeC04C05", Mesh.BPV_FF, c04, c05, neLs, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC04C05);
    
    GeometryEdge edgeC05C06 = new GeometryLine("edgeC05C06", Mesh.BPV_FF, c05, c06, neLs, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC05C06);
    
    GeometryEdge edgeC06C07 = new GeometryLine("edgeC06C07", Mesh.BPV_FF, c06, c07, neHs, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC06C07);
    
    GeometryEdge edgeC07C08 = new GeometryLine("edgeC07C08", Mesh.BPV_FF, c07, c08, neL03b, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC07C08);
    
    GeometryEdge edgeC08C09 = new GeometryLine("edgeC08C09", Mesh.BPV_FF, c08, c09, neA, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC08C09);
    
//    GeometryEdge edgeC09C10 = new GeometryLine("edgeC09C10", Mesh.BPV_FF, c09, c10, neLc, 
//        Shapes.LINEAR); 
//    edgesGeometryI.add(edgeC09C10);
//    
//    GeometryEdge edgeC10C11 = new GeometryLine("edgeC10C11", Mesh.BPV_FF, c10, c11, neW, 
//        Shapes.LINEAR); 
//    edgesGeometryI.add(edgeC10C11);
//    
//    GeometryEdge edgeC11C12 = new GeometryLine("edgeC11C12", Mesh.BPV_FF, c11, c12, neLc, 
//        Shapes.LINEAR); 
//    edgesGeometryI.add(edgeC11C12);
    
    GeometryEdge edgeC09C12 = new GeometryLine("edgeC09C12", Mesh.BPV_FF, c09, c12, 1, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC09C12);
    
    GeometryEdge edgeC12C13 = new GeometryLine("edgeC12C13", Mesh.BPV_FF, c12, c13, neA, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC12C13);
    
    GeometryEdge edgeC13C14 = new GeometryLine("edgeC13C14", Mesh.BPV_FF, c13, c14, neL04, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC13C14);
    
    GeometryEdge edgeC14C15 = new GeometryLine("edgeC14C15", Mesh.BPV_FF, c14, c15, neL05, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC14C15);
    
    GeometryEdge edgeC15C16 = new GeometryLine("edgeC15C16", Mesh.BPV_FF, c15, c16, neL06, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC15C16);
    
    GeometryEdge edgeC16C17 = new GeometryLine("edgeC16C17", Mesh.BPV_FF, c16, c17, neH, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC16C17);
    
    GeometryEdge edgeC17C18 = new GeometryLine("edgeC17C18", Mesh.BPV_FF, c17, c18, neL06, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC17C18);
    
    GeometryEdge edgeC18C19 = new GeometryLine("edgeC18C19", Mesh.BPV_FF, c18, c19, neL05, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC18C19);
    
    GeometryEdge edgeC19C20 = new GeometryLine("edgeC19C20", Mesh.BPV_FF, c19, c20, neHs, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC19C20);
    
    GeometryEdge edgeC20C21 = new GeometryLine("edgeC20C21", Mesh.BPV_FF, c20, c21, neLs, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC20C21);
    
    GeometryEdge edgeC21C22 = new GeometryLine("edgeC21C22", Mesh.BPV_FF, c21, c22, neP1, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC21C22);
    
    GeometryEdge edgeC22C23 = new GeometryLine("edgeC22C23", Mesh.BPV_FF, c22, c23, neP1, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC22C23);
    
    GeometryEdge edgeC23C24 = new GeometryLine("edgeC23C24", Mesh.BPV_FF, c23, c24, neLs, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC23C24);
    
    GeometryEdge edgeC24C25 = new GeometryLine("edgeC24C25", Mesh.BPV_FF, c24, c25, neHs, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC24C25);
    
    GeometryEdge edgeC25C26 = new GeometryLine("edgeC25C26", Mesh.BPV_FF, c25, c26, neL04b, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC25C26);
    
    GeometryEdge edgeC26C27 = new GeometryLine("edgeC26C27", Mesh.BPV_FF, c26, c27, neL03, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC26C27);
    
    GeometryEdge edgeC27C28 = new GeometryLine("edgeC27C28", Mesh.BPV_FF, c27, c28, neL02, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC27C28);
    
    GeometryEdge edgeC28C29 = new GeometryLine("edgeC28C29", Mesh.BPV_FF, c28, c29, neP2, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC28C29);
    
    GeometryEdge edgeC29C30 = new GeometryLine("edgeC29C30", Mesh.BPV_FF, c29, c30, neL01, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC29C30);
    
    GeometryEdge edgeC30C01 = new GeometryLine("edgeC30C01", Mesh.BPV_FF, c30, c01, neH, 
        Shapes.LINEAR); 
    edgesGeometryI.add(edgeC30C01);

    GeometryEdge edgeC12C31 = new GeometryLine("edgeC12C31", c12, c31, neLc, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC12C31);
    
    GeometryEdge edgeC31C32 = new GeometryLine("edgeC31C32", c31, c32, neLc, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC31C32);
    
    GeometryEdge edgeC32C09 = new GeometryLine("edgeC32C09", c32, c09, neLc, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC32C09);

    // Instantiating geometry surfaces:

    ArrayList<GeometrySurface> surfacesGeometryI = new ArrayList<GeometrySurface>();

    GeometrySurface surfA = new GeometrySurface("sA", 
        edgeC09C12, edgeC12C31, edgeC31C32, edgeC32C09, +1, +1, +1, +1); 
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
        new IPoint3d(l1 + l2 + l3 + l4 + l5, 0.0), Mesh.BPV_FT);
    
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, 
        new IPoint3d(l1 + l2, -1.0 * hs), Mesh.BPV_TT);

  }

  @Override
  public void setUpLoadings(ArrayList<BemMesh> mesh) {

    BemModel model = mesh.get(0).getModel();

    double q1 = (1.0) * (p / (p1 * t));
    double[] dload1 = new double[] {0.0, -1.0 * q1};
    BemLoadings.applyConstantLoad(dload1, Geometry.getGeometryEdge("edgeC21C22", 
        mesh.get(0).getEdgesGeometry()), model);
    BemLoadings.applyConstantLoad(dload1, Geometry.getGeometryEdge("edgeC22C23", 
        mesh.get(0).getEdgesGeometry()), model);

    double q2 = (0.13) * (p / (p2 * t));
    double[] dload2 = new double[] {0.0, -1.0 * q2};
    BemLoadings.applyConstantLoad(dload2, Geometry.getGeometryEdge("edgeC28C29", 
        mesh.get(0).getEdgesGeometry()), model);

  }

  @Override
  public void activateParticularCells(BemModel model) {

    double tol = lc * 0.00001;

    double x1 = l1 + l2 + l3 - (0.5 * w) - tol;
    double x2 = l1 + l2 + l3 + (0.5 * w) + tol;
    double y1 = a - tol;
    double y2 = a + tol;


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

    model.setLabel(model.getLabel() + "_" + "L" + (int) (l1 + l2 + l3 + l4 + l5 + l6) 
        + "H" + (int) (h) + "a" + (int) (a) + "w" + (int) (w));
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