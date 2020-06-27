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

/** This class represents a four point bending problem of a beam with two notches.
 *  Reference: Bocca, P., Carpinteri, A. and Valente, S. (1990), Size effects in
 *              the mixed mode crack propagation: softening and snap-back analysis,
 *              Engineering Fracture Mechanics, 35, pp. 159-170.
 * */
public class BemCsdaBocca1990 extends BemModelInstance {

  private static double dE = 27000.0; //Elasticity modulus (in MPa)
 private static double dNu = 0.18;   //Poisson's ratio Original

  private static double ft = 2.0; //Tensile strength (in MPa)
  private static double gf = 0.1; //Fracture energy (in N/mm)

  private static double w = 10.0; //Initial notch width (in mm)
  private static double a = 40.0; //Initial notch length (in mm)
  
  private static double c = 160.0; //Distance between internal force and support (in mm)
  
  // Beam dimensions (in mm):
  private static double l = 800.0;
  private static double b = 200.0;
  private static double t = 100.0;
  
  // Initial notch tip dimensions (in mm):
//  private static double e1 = 3.0; //Original
//  private static double e2 = 3.0; //Original
//    private static double e = 2.0; 
  private static double e = 2.0; 
//  private static double e1 = 3.0;
//  private static double e2 = (-2*e1) + w;
  
  
//  private static double ld = 5.0; //Linear size for loads distribution
  private static double ld = 5.0; //Linear size for loads distribution
  
//  private static double ld2 = 1.08; //Linear size for loads distribution
//  private static double ld2 = 1.5; //Linear size for loads distribution
//  private static double ld2 = 1.2; //Linear size for loads distribution
//  private static double ld2 = 1.1; //Linear size for loads distribution
//  private static double ld2 = 1.0; //Linear size for loads distribution
//  private static double ld2 = 1.05; //Linear size for loads distribution
//  private static double ld2 = 1.082; //Linear size for loads distribution
//  private static double ld2 = 1.15; //Linear size for loads distribution
//  private static double ld2 = 1.0; //Linear size for loads distribution
//  private static double ld2 = 1.15; //Linear size for loads distribution
//  private static double ld2 = 1.14; //Linear size for loads distribution
//  private static double ld2 = 1.135; //Linear size for loads distribution
//  private static double ld2 = 1.1; //Linear size for loads distribution
//  private static double ld2 = 1.2; //Linear size for loads distribution
//  private static double ld2 = 1.15; //Linear size for loads distribution
//  private static double ld2 = 1.12; //Linear size for loads distribution
//  private static double ld2 = 1.118; //Linear size for loads distribution


  private static int ne01 = 20; //Number of elements between c01 and c02
  private static int ne02 = 20; //Number of elements between c02 and c03
  private static int ne03 = 10; //Number of elements between c03 and c04
  private static int ne04 = 10; //Number of elements between c07 and c08 (suggestion: equal ne03)
  private static int ne05 = 20; //Number of elements between c08 and c09 (suggestion: equal ne02)
  private static int ne06 = 20; //Number of elements between c09 and c10 (suggestion: equal ne01)
  private static int ne07 = 12; //Number of elements between c10 and c11
  private static int ne08 = 20; //Number of elements between c11 and c12 (suggestion: equal ne01)
  private static int ne09 = 20; //Number of elements between c14 and c15 (suggestion: equal ne02)
  private static int ne10 = 10; //Number of elements between c15 and c16 (suggestion: equal ne03)
  private static int ne11 = 10; //Number of elements between c19 and c20 (suggestion: equal ne03)
  private static int ne12 = 20; //Number of elements between c20 and c21 (suggestion: equal ne02)
  private static int ne13 = 20; //Number of elements between c21 and c22 (suggestion: equal ne01)
  private static int ne14 = 12; //Number of elements between c24 and c01 (suggestion: equal ne07)


  private static double p = 1000.0;

//   private static Double[] dispCtrlParameters = new Double[] { 13., 2., -0.13 };
  // private static Double[] dispCtrlParameters = new Double[] { 13., 2., -0.26 };
//   private static Double[] dispCtrlParameters = new Double[] { 3., 1., -0.13 };
//    private static Double[] dispCtrlParameters = new Double[] { 2., 1., -0.13 };

//  private static Double[] dispCtrlParameters = new Double[] { 1., 2., -0.2 };
//   private static Double[] dispCtrlParameters = new Double[] { 23., 2., -0.26 };
//  private static Double[] dispCtrlParameters = new Double[] { 24., 2., -0.26 };
//  private static Double[] dispCtrlParameters = new Double[] { 22., 2., -0.26 };
//private static Double[] dispCtrlParameters = new Double[] { 17., 2., -0.13 };
//  private static Double[] dispCtrlParameters = new Double[] { 7., 2., -0.13 };
//  private static Double[] dispCtrlParameters = new Double[] { 8., 2., -0.13 };
  
private static double ld2 = 1.08; //Linear size for loads distribution
//private static Double[] dispCtrlParameters = new Double[] { 2., 1., -0.1 };
//private static Double[] dispCtrlParameters = new Double[] { 2., 1., -0.13 };
//  private static Double[] dispCtrlParameters = new Double[] { 20., 1., -0.1 };
//  private static Double[] dispCtrlParameters = new Double[] { 8., 2., -0.13 };
  
private static Double[] dispCtrlParameters = new Double[] { 11., 1., -0.13 };
//private static Double[] dispCtrlParameters = new Double[] { 3., 1., -0.13 };

  // --------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------

  @Override
  public void setUpGeometryAndDiscretizationParameters(BemModel model, 
      ArrayList<BemMesh> bemMesh, Integer discretizationFactor) {

    // Instantiating geometry corners:

    ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();

    GeometryCorner c01 = new GeometryCorner("c01", Mesh.BPV_FF, new IPoint3d(0.0, 0.0));
    cornersGeometryI.add(c01);
    
    GeometryCorner c02 = new GeometryCorner("c02", Mesh.BPV_FF, new IPoint3d(0.5 * (l - c), 0.0)); 
    cornersGeometryI.add(c02);
    
    GeometryCorner c03 = new GeometryCorner("c03", Mesh.BPV_FF, new IPoint3d(0.5 * (l - w), 0.0)); 
    cornersGeometryI.add(c03);
    
//    GeometryCorner c04 = new GeometryCorner("c04", Mesh.BPV_FF, new IPoint3d(0.5 * (l - w), a - e1)); 
//    cornersGeometryI.add(c04);
    GeometryCorner c04 = new GeometryCorner("c04", Mesh.BPV_FF, new IPoint3d(0.5 * (l - w), a - e)); 
    cornersGeometryI.add(c04);
    
//    GeometryCorner c05 = new GeometryCorner("c05", Mesh.BPV_FF, new IPoint3d(0.5 * (l - e2), a)); 
//    cornersGeometryI.add(c05);
    
    GeometryCorner c05 = new GeometryCorner("c05", Mesh.BPV_FF, new IPoint3d((0.5 * (l - w)) + e, a)); 
    cornersGeometryI.add(c05);
    
//    GeometryCorner c06 = new GeometryCorner("c06", Mesh.BPV_FF, new IPoint3d(0.5 * (l + e2), a)); 
//    cornersGeometryI.add(c06);
    GeometryCorner c06 = new GeometryCorner("c06", Mesh.BPV_FF, new IPoint3d((0.5 * (l + w)) - e, a)); 
    cornersGeometryI.add(c06);
    
//    GeometryCorner c07 = new GeometryCorner("c07", Mesh.BPV_FF, new IPoint3d(0.5 * (l + w), a - e1)); 
//    cornersGeometryI.add(c07);
    GeometryCorner c07 = new GeometryCorner("c07", Mesh.BPV_FF, new IPoint3d(0.5 * (l + w), a - e)); 
    cornersGeometryI.add(c07);
    
    GeometryCorner c08 = new GeometryCorner("c08", Mesh.BPV_FF, new IPoint3d(0.5 * (l + w), 0.0)); 
    cornersGeometryI.add(c08);
    
    GeometryCorner c09 = new GeometryCorner("c09", Mesh.BPV_FF, new IPoint3d(0.5 * (l + c), 0.0)); 
    cornersGeometryI.add(c09);
    
    GeometryCorner c10 = new GeometryCorner("c10", Mesh.BPV_FF, new IPoint3d(l, 0.0)); 
    cornersGeometryI.add(c10);
    
    GeometryCorner c11 = new GeometryCorner("c11", Mesh.BPV_FF, new IPoint3d(l, b)); 
    cornersGeometryI.add(c11);
    
    GeometryCorner c12 = new GeometryCorner("c12", Mesh.BPV_FF, new IPoint3d(0.5 * (l + c + ld), b)); 
    cornersGeometryI.add(c12);
    
    GeometryCorner c13 = new GeometryCorner("c13", Mesh.BPV_FF, new IPoint3d(0.5 * (l + c), b)); 
    cornersGeometryI.add(c13);
    
    GeometryCorner c14 = new GeometryCorner("c14", Mesh.BPV_FF, new IPoint3d(0.5 * (l + c - ld), b)); 
    cornersGeometryI.add(c14);
    
    GeometryCorner c15 = new GeometryCorner("c15", Mesh.BPV_FF, new IPoint3d(0.5 * (l + w), b)); 
    cornersGeometryI.add(c15);
    
//    GeometryCorner c16 = new GeometryCorner("c16", Mesh.BPV_FF, new IPoint3d(0.5 * (l + w), b - a + e1)); 
//    cornersGeometryI.add(c16);
    GeometryCorner c16 = new GeometryCorner("c16", Mesh.BPV_FF, new IPoint3d(0.5 * (l + w), b - a + e)); 
    cornersGeometryI.add(c16);
    
//    GeometryCorner c17 = new GeometryCorner("c17", Mesh.BPV_FF, new IPoint3d(0.5 * (l + e2), b - a)); 
//    cornersGeometryI.add(c17);
    GeometryCorner c17 = new GeometryCorner("c17", Mesh.BPV_FF, new IPoint3d((0.5 * (l + w)) - e, b - a)); 
    cornersGeometryI.add(c17);
    
//    GeometryCorner c18 = new GeometryCorner("c18", Mesh.BPV_FF, new IPoint3d(0.5 * (l - e2), b - a)); 
//    cornersGeometryI.add(c18);
    GeometryCorner c18 = new GeometryCorner("c18", Mesh.BPV_FF, new IPoint3d((0.5 * (l - w)) + e, b - a)); 
    cornersGeometryI.add(c18);
    
//    GeometryCorner c19 = new GeometryCorner("c19", Mesh.BPV_FF, new IPoint3d(0.5 * (l - w), b - a + e1)); 
//    cornersGeometryI.add(c19);
    GeometryCorner c19 = new GeometryCorner("c19", Mesh.BPV_FF, new IPoint3d(0.5 * (l - w), b - a + e)); 
    cornersGeometryI.add(c19);
    
    GeometryCorner c20 = new GeometryCorner("c20", Mesh.BPV_FF, new IPoint3d(0.5 * (l - w), b)); 
    cornersGeometryI.add(c20);
    
    GeometryCorner c21 = new GeometryCorner("c21", Mesh.BPV_FF, new IPoint3d(0.5 * (l - c), b)); 
    cornersGeometryI.add(c21);
    
    GeometryCorner c22 = new GeometryCorner("c22", Mesh.BPV_FF, new IPoint3d(ld2, b)); 
    cornersGeometryI.add(c22);
    
    GeometryCorner c23 = new GeometryCorner("c23", Mesh.BPV_FF, new IPoint3d(0.5 * ld2, b)); 
    cornersGeometryI.add(c23);
    
    GeometryCorner c24 = new GeometryCorner("c24", Mesh.BPV_FF, new IPoint3d(0.0, b)); 
    cornersGeometryI.add(c24);

//    GeometryCorner c25 = new GeometryCorner("c25", new IPoint3d((0.5 * (l + e2)) + e1, a + (0.5 * (w - e2)))); 
//    cornersGeometryI.add(c25);
    GeometryCorner c25 = new GeometryCorner("c25", new IPoint3d(0.5 * (l + w), a + e)); 
    cornersGeometryI.add(c25);
    
//    GeometryCorner c26 = new GeometryCorner("c26", new IPoint3d((0.5 * (l + w)) + e1, a - e1 + (0.5 * (w - e2)))); 
//    cornersGeometryI.add(c26);
    GeometryCorner c26 = new GeometryCorner("c26", new IPoint3d((0.5 * (l + w)) + e, a)); 
    cornersGeometryI.add(c26);
    
//    GeometryCorner c27 = new GeometryCorner("c27", new IPoint3d((0.5 * (l - w)) - e1, b - a + e1 - (0.5 * (w - e2)))); 
//    cornersGeometryI.add(c27);
    GeometryCorner c27 = new GeometryCorner("c27", new IPoint3d((0.5 * (l - w)) - e, b - a)); 
    cornersGeometryI.add(c27);
    
//    GeometryCorner c28 = new GeometryCorner("c28", new IPoint3d((0.5 * (l - e2)) - e1, b - a - (0.5 * (w - e2)))); 
//    cornersGeometryI.add(c28);
    GeometryCorner c28 = new GeometryCorner("c28", new IPoint3d((0.5 * (l - w)), b - a - e)); 
    cornersGeometryI.add(c28);


    // Instantiating geometry edges:

    ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();

    GeometryEdge edgeC01C02 = new GeometryLine("edgeC01C02", Mesh.BPV_FF, c01, c02, ne01, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC01C02);
    
    GeometryEdge edgeC02C03 = new GeometryLine("edgeC02C03", Mesh.BPV_FF, c02, c03, ne02, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC02C03);
    
    GeometryEdge edgeC03C04 = new GeometryLine("edgeC03C04", Mesh.BPV_FF, c03, c04, ne03, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC03C04);
    
    GeometryEdge edgeC04C05 = new GeometryLine("edgeC04C05", Mesh.BPV_FF, c04, c05, 1, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC04C05);
    
    GeometryEdge edgeC05C06 = new GeometryLine("edgeC05C06", Mesh.BPV_FF, c05, c06, 1, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC05C06);
    
    GeometryEdge edgeC06C07 = new GeometryLine("edgeC06C07", Mesh.BPV_FF, c06, c07, 1, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC06C07);
    
    GeometryEdge edgeC07C08 = new GeometryLine("edgeC07C08", Mesh.BPV_FF, c07, c08, ne04, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC07C08);
    
    GeometryEdge edgeC08C09 = new GeometryLine("edgeC08C09", Mesh.BPV_FF, c08, c09, ne05, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC08C09);
    
    GeometryEdge edgeC09C10 = new GeometryLine("edgeC09C10", Mesh.BPV_FF, c09, c10, ne06, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC09C10);
    
    GeometryEdge edgeC10C11 = new GeometryLine("edgeC10C11", Mesh.BPV_FF, c10, c11, ne07, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC10C11);
    
    GeometryEdge edgeC11C12 = new GeometryLine("edgeC11C12", Mesh.BPV_FF, c11, c12, ne08, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC11C12);
    
    GeometryEdge edgeC12C13 = new GeometryLine("edgeC12C13", Mesh.BPV_FF, c12, c13, 1, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC12C13);
    
    GeometryEdge edgeC13C14 = new GeometryLine("edgeC13C14", Mesh.BPV_FF, c13, c14, 1, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC13C14);
    
    GeometryEdge edgeC14C15 = new GeometryLine("edgeC14C15", Mesh.BPV_FF, c14, c15, ne09, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC14C15);
    
    GeometryEdge edgeC15C16 = new GeometryLine("edgeC15C16", Mesh.BPV_FF, c15, c16, ne10, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC15C16);
    
    GeometryEdge edgeC16C17 = new GeometryLine("edgeC16C17", Mesh.BPV_FF, c16, c17, 1, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC16C17);
    
    GeometryEdge edgeC17C18 = new GeometryLine("edgeC17C18", Mesh.BPV_FF, c17, c18, 1, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC17C18);
    
    GeometryEdge edgeC18C19 = new GeometryLine("edgeC18C19", Mesh.BPV_FF, c18, c19, 1, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC18C19);
    
    GeometryEdge edgeC19C20 = new GeometryLine("edgeC19C20", Mesh.BPV_FF, c19, c20, ne11, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC19C20);
    
    GeometryEdge edgeC20C21 = new GeometryLine("edgeC20C21", Mesh.BPV_FF, c20, c21, ne12, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC20C21);
    
    GeometryEdge edgeC21C22 = new GeometryLine("edgeC21C22", Mesh.BPV_FF, c21, c22, ne13, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC21C22);
    
    GeometryEdge edgeC22C23 = new GeometryLine("edgeC22C23", Mesh.BPV_FF, c22, c23, 1, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC22C23);
    
    GeometryEdge edgeC23C24 = new GeometryLine("edgeC23C24", Mesh.BPV_FF, c23, c24, 1, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC23C24);
    
    GeometryEdge edgeC24C01 = new GeometryLine("edgeC24C01", Mesh.BPV_FF, c24, c01, ne14, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC24C01);

    GeometryEdge edgeC07C26 = new GeometryLine("edgeC07C26", c07, c26, 1, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC07C26);
    
    GeometryEdge edgeC26C25 = new GeometryLine("edgeC26C25", c26, c25, 1, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC26C25);
    
    GeometryEdge edgeC25C06 = new GeometryLine("edgeC26C06", c25, c06, 1, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC25C06);
    
    GeometryEdge edgeC19C27 = new GeometryLine("edgeC19C27", c19, c27, 1, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC19C27);
    
    GeometryEdge edgeC27C28 = new GeometryLine("edgeC27C28", c27, c28, 1, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC27C28);
    
    GeometryEdge edgeC28C18 = new GeometryLine("edgeC28C18", c28, c18, 1, Shapes.LINEAR); 
    edgesGeometryI.add(edgeC28C18);

    // Instantiating geometry surfaces:

    ArrayList<GeometrySurface> surfacesGeometryI = new ArrayList<GeometrySurface>();

    GeometrySurface surfA = new GeometrySurface("sA", 
        edgeC06C07, edgeC07C26, edgeC26C25, edgeC25C06, +1, +1, +1, +1); 
    surfacesGeometryI.add(surfA);
    
    GeometrySurface surfB = new GeometrySurface("sB", 
        edgeC18C19, edgeC19C27, edgeC27C28, edgeC28C18, +1, +1, +1, +1); 
    surfacesGeometryI.add(surfB);

    // Instantiating geometry to mesh:

    BemMesh toMeshI = new BemMesh2D(model, discretizationFactor, 
        cornersGeometryI, edgesGeometryI, surfacesGeometryI);
    bemMesh.add(toMeshI);

  }

  @Override
  public void setParticularBoundaryConditions(ArrayList<BemMesh> mesh) {

    BemModel model = mesh.get(0).getModel();
    
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(0.5 * (l - c), 0.0), Mesh.BPV_FT);
    
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(l, 0.0), Mesh.BPV_TT);

  }

  @Override
  public void setUpLoadings(ArrayList<BemMesh> mesh) {

    BemModel model = mesh.get(0).getModel();

    double q1 = (1.0) * (p / (ld * t));
    double[] dload1 = new double[] {0.0, -1.0 * q1};
    BemLoadings.applyConstantLoad(dload1, Geometry.getGeometryEdge("edgeC12C13", mesh.get(0).getEdgesGeometry()), model);
    BemLoadings.applyConstantLoad(dload1, Geometry.getGeometryEdge("edgeC13C14", mesh.get(0).getEdgesGeometry()), model);

    double q2 = (c/l) * (p / (ld2 * t));
    double[] dload2 = new double[] {0.0, -1.0 * q2};
    BemLoadings.applyConstantLoad(dload2, Geometry.getGeometryEdge("edgeC22C23", mesh.get(0).getEdgesGeometry()), model);
    BemLoadings.applyConstantLoad(dload2, Geometry.getGeometryEdge("edgeC23C24", mesh.get(0).getEdgesGeometry()), model);

  }

  @Override
  public void activateParticularCells(BemModel model) {

    double tol = w * 0.00001;

//    double x1 = 0.5 * (l + e2) - tol;
//    double x2 = 0.5 * (l + w) + tol;
//    double y1 = a - e1 - tol;
//    double y2 = a + tol;
    double x1 = 0.5 * (l + w) - e - tol;
    double x2 = 0.5 * (l + w) + tol;
    double y1 = a - e - tol;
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
    
    
//    x1 = 0.5 * (l - w) - tol;
//    x2 = 0.5 * (l - e2) + tol;
//    y1 = b - a - tol;
//    y2 = b - a + e1 + tol;
    x1 = 0.5 * (l - w) - tol;
    x2 = 0.5 * (l - w) + e + tol;
    y1 = b - a - tol;
    y2 = b - a + e + tol;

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

    model.setLabel(model.getLabel() + "_" + "L" + (int) (l) + "B" + (int) (b));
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