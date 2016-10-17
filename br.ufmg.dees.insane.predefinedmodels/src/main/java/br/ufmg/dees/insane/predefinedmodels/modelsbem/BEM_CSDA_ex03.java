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
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.predefinedmodels.geometry.Geometry;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryCorner;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryEdge;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryLine;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometrySurface;
import br.ufmg.dees.insane.predefinedmodels.loadings.BEMLoadings;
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

/** This class represents L panel by Winkler et al., 2004. */
public class BEM_CSDA_ex03 extends BEMModelInstance {

  private static double dE = 25850.0;
  private static double dNu = 0.18;

  private static double ft = 2.7;
  private static double fc = 31.0;
  private static double gf = 0.065;
  private static double chlen = 28.0;

  private static double t = 100.0;
  private static double l = 500.0;
  private static double h = 500.0;
  private static double loadPos = 40.0;
  private static double loadSize = 20.0;

  private static double w1 = 2.0;
  private static double w2 = 100.0;

  // private static double d1 = 2.0;
  private static double d2 = 2.0;
  private static double d3 = 20.0;

  private static double a1 = 50.0;
  private static double a2 = 48.0;

  private static double beSize = 60.0;

  private static int neA1 = 10;
  private static int neA2 = 10;
  private static int neW1 = 1;
  private static int neW2 = 50;
  // private static int neD1 = 1;
  private static int neD2 = 1;
  private static int neD3 = 10;
  private static int neLoad = 2;

  private static double force = 1000.0;

  private static Double[] dispCtrlParameters = new Double[] { 1., 2., +1.0 };

  // ---------------------------------------------------------------------------------------------------------------
  // ---------------------------------------------------------------------------------------------------------------
  // ---------------------------------------------------------------------------------------------------------------

  @Override
  public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh,
      Integer discretizationFactor) {

    // // Instantiating geometry corners:
    //
    // ArrayList<GeometryCorner> cornersGeometryI = new
    // ArrayList<GeometryCorner>();
    //
    // GeometryCorner c01 = new GeometryCorner("c01", Mesh.BPV_FF, new
    // IPoint3d(0.0, 0.5 * h)); cornersGeometryI.add(c01);
    // GeometryCorner l01 = new GeometryCorner("l01", Mesh.BPV_FF, new
    // IPoint3d(loadPos - 0.5 * loadSize, 0.5 * h)); cornersGeometryI.add(l01);
    // GeometryCorner l02 = new GeometryCorner("l02", Mesh.BPV_FF, new
    // IPoint3d(loadPos + 0.5 * loadSize, 0.5 * h)); cornersGeometryI.add(l02);
    // GeometryCorner c02 = new GeometryCorner("c02", Mesh.BPV_FF, new
    // IPoint3d(0.5 * l - d2 - a1, 0.5 * h)); cornersGeometryI.add(c02);
    // GeometryCorner c03 = new GeometryCorner("c03", Mesh.BPV_FF, new
    // IPoint3d(0.5 * l - d2, 0.5 * h)); cornersGeometryI.add(c03);
    // GeometryCorner c04 = new GeometryCorner("c04", Mesh.BPV_FF, new
    // IPoint3d(0.5 * l, 0.5 * h - d2)); cornersGeometryI.add(c04);
    // GeometryCorner c05 = new GeometryCorner("c05", Mesh.BPV_FF, new
    // IPoint3d(0.5 * l, 0.5 * h - d2 - d1)); cornersGeometryI.add(c05);
    // GeometryCorner c06 = new GeometryCorner("c06", Mesh.BPV_FF, new
    // IPoint3d(0.5 * l, 0.5 * h - d2 - d1 - a2)); cornersGeometryI.add(c06);
    // GeometryCorner c07 = new GeometryCorner("c07", Mesh.BPV_TT, new
    // IPoint3d(0.5 * l, 0.0)); cornersGeometryI.add(c07);
    // GeometryCorner c08 = new GeometryCorner("c08", Mesh.BPV_TT, new
    // IPoint3d(1.0 * l, 0.0)); cornersGeometryI.add(c08);
    // GeometryCorner c09 = new GeometryCorner("c09", Mesh.BPV_FF, new
    // IPoint3d(1.0 * l, 1.0 * h)); cornersGeometryI.add(c09);
    // GeometryCorner c10 = new GeometryCorner("c10", Mesh.BPV_FF, new
    // IPoint3d(0.0, 1.0 * h)); cornersGeometryI.add(c10);
    //
    // GeometryCorner c11 = new GeometryCorner("c11", new IPoint3d(0.5 * l + w1,
    // 0.5 * h - d2 - d1)); cornersGeometryI.add(c11);
    // GeometryCorner c12 = new GeometryCorner("c12", new IPoint3d(0.5 * l + w1
    // + w2, 0.5 * h - d2 - d1)); cornersGeometryI.add(c12);
    // GeometryCorner c13 = new GeometryCorner("c13", new IPoint3d(0.5 * l + w1,
    // 0.5 * h - d2)); cornersGeometryI.add(c13);
    // GeometryCorner c14 = new GeometryCorner("c14", new IPoint3d(0.5 * l + w1
    // + w2, 0.5 * h - d2)); cornersGeometryI.add(c14);
    // GeometryCorner c15 = new GeometryCorner("c15", new IPoint3d(0.5 * l + w1,
    // 0.5 * h)); cornersGeometryI.add(c15);
    // GeometryCorner c16 = new GeometryCorner("c16", new IPoint3d(0.5 * l + w1
    // + w2, 0.5 * h)); cornersGeometryI.add(c16);
    // GeometryCorner c17 = new GeometryCorner("c17", new IPoint3d(0.5 * l - d2,
    // 0.5 * h + d3)); cornersGeometryI.add(c17);
    // GeometryCorner c18 = new GeometryCorner("c18", new IPoint3d(0.5 * l + w1,
    // 0.5 * h + d3)); cornersGeometryI.add(c18);
    // GeometryCorner c19 = new GeometryCorner("c19", new IPoint3d(0.5 * l + w1
    // + w2, 0.5 * h + d3)); cornersGeometryI.add(c19);
    //
    // // Instantiating geometry edges:
    //
    // ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();
    //
    //// GeometryEdge edgeC01C02 = new GeometryLine("edgeC01C02", Mesh.BPV_FF,
    // c01, c02, (int) ((0.5 * l - d2 - a1) / beSize), Shapes.LINEAR);
    // edgesGeometryI.add(edgeC01C02);
    // GeometryEdge edgeC01L01 = new GeometryLine("edgeC01L01", Mesh.BPV_FF,
    // c01, l01, 1 + (int) ((loadPos - 0.5 * loadSize) / beSize),
    // Shapes.LINEAR); edgesGeometryI.add(edgeC01L01);
    // GeometryEdge edgeL01L02 = new GeometryLine("edgeL01L02", Mesh.BPV_FF,
    // l01, l02, neLoad, Shapes.LINEAR); edgesGeometryI.add(edgeL01L02);
    // GeometryEdge edgeL02C02 = new GeometryLine("edgeL02C02", Mesh.BPV_FF,
    // l02, c02, (int) ((0.5 * l - d2 - a1 - loadPos - 0.5 * loadSize) /
    // beSize), Shapes.LINEAR); edgesGeometryI.add(edgeL02C02);
    // GeometryEdge edgeC02C03 = new GeometryLine("edgeC02C03", Mesh.BPV_FF,
    // c02, c03, neA1, Shapes.LINEAR); edgesGeometryI.add(edgeC02C03);
    // GeometryEdge edgeC03C04 = new GeometryLine("edgeC03C04", Mesh.BPV_FF,
    // c03, c04, neD2, Shapes.LINEAR); edgesGeometryI.add(edgeC03C04);
    // GeometryEdge edgeC04C05 = new GeometryLine("edgeC04C05", Mesh.BPV_FF,
    // c04, c05, neD1, Shapes.LINEAR); edgesGeometryI.add(edgeC04C05);
    // GeometryEdge edgeC05C06 = new GeometryLine("edgeC05C06", Mesh.BPV_FF,
    // c05, c06, neA2, Shapes.LINEAR); edgesGeometryI.add(edgeC05C06);
    // GeometryEdge edgeC06C07 = new GeometryLine("edgeC06C07", Mesh.BPV_FF,
    // c06, c07, (int) ((0.5 * h - d2 - d1 - a2) / beSize), Shapes.LINEAR);
    // edgesGeometryI.add(edgeC06C07);
    // GeometryEdge edgeC07C08 = new GeometryLine("edgeC07C08", Mesh.BPV_TT,
    // c07, c08, (int) (0.5 * l / beSize), Shapes.LINEAR);
    // edgesGeometryI.add(edgeC07C08);
    // GeometryEdge edgeC08C09 = new GeometryLine("edgeC08C09", Mesh.BPV_FF,
    // c08, c09, (int) (h / beSize), Shapes.LINEAR);
    // edgesGeometryI.add(edgeC08C09);
    // GeometryEdge edgeC09C10 = new GeometryLine("edgeC09C10", Mesh.BPV_FF,
    // c09, c10, (int) (l / beSize), Shapes.LINEAR);
    // edgesGeometryI.add(edgeC09C10);
    // GeometryEdge edgeC10C01 = new GeometryLine("edgeC10C01", Mesh.BPV_FF,
    // c10, c01, (int) (0.5 * h / beSize), Shapes.LINEAR);
    // edgesGeometryI.add(edgeC10C01);
    //
    // GeometryEdge edgeC05C11 = new GeometryLine("edgeC05C11", c05, c11, neW1,
    // Shapes.LINEAR); edgesGeometryI.add(edgeC05C11);
    // GeometryEdge edgeC11C12 = new GeometryLine("edgeC11C12", c11, c12, neW2,
    // Shapes.LINEAR); edgesGeometryI.add(edgeC11C12);
    // GeometryEdge edgeC04C13 = new GeometryLine("edgeC04C13", c04, c13, neW1,
    // Shapes.LINEAR); edgesGeometryI.add(edgeC04C13);
    // GeometryEdge edgeC13C14 = new GeometryLine("edgeC13C14", c13, c14, neW2,
    // Shapes.LINEAR); edgesGeometryI.add(edgeC13C14);
    // GeometryEdge edgeC03C15 = new GeometryLine("edgeC03C15", c03, c15, neW1,
    // Shapes.LINEAR); edgesGeometryI.add(edgeC03C15);
    // GeometryEdge edgeC15C16 = new GeometryLine("edgeC15C16", c15, c16, neW2,
    // Shapes.LINEAR); edgesGeometryI.add(edgeC15C16);
    // GeometryEdge edgeC17C18 = new GeometryLine("edgeC17C18", c17, c18, neW1,
    // Shapes.LINEAR); edgesGeometryI.add(edgeC17C18);
    // GeometryEdge edgeC18C19 = new GeometryLine("edgeC18C19", c18, c19, neW2,
    // Shapes.LINEAR); edgesGeometryI.add(edgeC18C19);
    //
    // GeometryEdge edgeC12C14 = new GeometryLine("edgeC12C14", c12, c14, neD1,
    // Shapes.LINEAR); edgesGeometryI.add(edgeC12C14);
    // GeometryEdge edgeC14C16 = new GeometryLine("edgeC14C16", c14, c16, neD2,
    // Shapes.LINEAR); edgesGeometryI.add(edgeC14C16);
    // GeometryEdge edgeC16C19 = new GeometryLine("edgeC16C19", c16, c19, neD3,
    // Shapes.LINEAR); edgesGeometryI.add(edgeC16C19);
    // GeometryEdge edgeC11C13 = new GeometryLine("edgeC11C13", c11, c13, neD1,
    // Shapes.LINEAR); edgesGeometryI.add(edgeC11C13);
    // GeometryEdge edgeC13C15 = new GeometryLine("edgeC13C15", c13, c15, neD2,
    // Shapes.LINEAR); edgesGeometryI.add(edgeC13C15);
    // GeometryEdge edgeC15C18 = new GeometryLine("edgeC15C18", c15, c18, neD3,
    // Shapes.LINEAR); edgesGeometryI.add(edgeC15C18);
    // GeometryEdge edgeC03C17 = new GeometryLine("edgeC03C17", c03, c17, neD3,
    // Shapes.LINEAR); edgesGeometryI.add(edgeC03C17);
    //
    // // Instantiating geometry surfaces:
    //
    // ArrayList<GeometrySurface> surfacesGeometryI = new
    // ArrayList<GeometrySurface>();
    //
    // GeometrySurface sA = new GeometrySurface("sA", edgeC04C13, edgeC13C15,
    // edgeC03C15, edgeC03C04, +1, +1, -1, +1); surfacesGeometryI.add(sA);
    // GeometrySurface sB = new GeometrySurface("sB", edgeC13C14, edgeC14C16,
    // edgeC15C16, edgeC13C15, +1, +1, -1, -1); surfacesGeometryI.add(sB);
    // GeometrySurface sC = new GeometrySurface("sC", edgeC03C15, edgeC15C18,
    // edgeC17C18, edgeC03C17, +1, +1, -1, -1); surfacesGeometryI.add(sC);
    // GeometrySurface sD = new GeometrySurface("sD", edgeC15C16, edgeC16C19,
    // edgeC18C19, edgeC15C18, +1, +1, -1, -1); surfacesGeometryI.add(sD);
    // GeometrySurface sE = new GeometrySurface("sE", edgeC05C11, edgeC11C13,
    // edgeC04C13, edgeC04C05, +1, +1, -1, +1); surfacesGeometryI.add(sE);
    // GeometrySurface sF = new GeometrySurface("sF", edgeC11C12, edgeC12C14,
    // edgeC13C14, edgeC11C13, +1, +1, -1, -1); surfacesGeometryI.add(sF);
    //
    // // Instantiating geometry to mesh:
    //
    // BemMesh toMeshI = new BemMesh2D(model, discretizationFactor,
    // cornersGeometryI, edgesGeometryI, surfacesGeometryI);
    // bemMesh.add(toMeshI);

    // ---------------------------------------------------------------------------------------------------------------

    // Instantiating geometry corners:

    ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();

    GeometryCorner c01 = new GeometryCorner("c01", Mesh.BPV_FF, new IPoint3d(0.0, 0.5 * h));
    cornersGeometryI.add(c01);
    GeometryCorner l01 = new GeometryCorner("l01", Mesh.BPV_FF, new IPoint3d(loadPos - 0.5 * loadSize, 0.5 * h));
    cornersGeometryI.add(l01);
    GeometryCorner l02 = new GeometryCorner("l02", Mesh.BPV_FF, new IPoint3d(loadPos + 0.5 * loadSize, 0.5 * h));
    cornersGeometryI.add(l02);
    GeometryCorner c02 = new GeometryCorner("c02", Mesh.BPV_FF, new IPoint3d(0.5 * l - a1, 0.5 * h));
    cornersGeometryI.add(c02);
    GeometryCorner c03 = new GeometryCorner("c03", Mesh.BPV_FF, new IPoint3d(0.5 * l, 0.5 * h));
    cornersGeometryI.add(c03);
    GeometryCorner c04 = new GeometryCorner("c04", Mesh.BPV_FF, new IPoint3d(0.5 * l, 0.5 * h - d2));
    cornersGeometryI.add(c04);
    GeometryCorner c05 = new GeometryCorner("c05", Mesh.BPV_FF, new IPoint3d(0.5 * l, 0.5 * h - d2 - a2));
    cornersGeometryI.add(c05);
    GeometryCorner c06 = new GeometryCorner("c06", Mesh.BPV_TT, new IPoint3d(0.5 * l, 0.0));
    cornersGeometryI.add(c06);
    GeometryCorner c07 = new GeometryCorner("c07", Mesh.BPV_TT, new IPoint3d(1.0 * l, 0.0));
    cornersGeometryI.add(c07);
    GeometryCorner c08 = new GeometryCorner("c08", Mesh.BPV_FF, new IPoint3d(1.0 * l, 1.0 * h));
    cornersGeometryI.add(c08);
    GeometryCorner c09 = new GeometryCorner("c09", Mesh.BPV_FF, new IPoint3d(0.0, 1.0 * h));
    cornersGeometryI.add(c09);

    GeometryCorner c10 = new GeometryCorner("c10", new IPoint3d(0.5 * l + w1 + w2, 0.5 * h - d2));
    cornersGeometryI.add(c10);
    GeometryCorner c11 = new GeometryCorner("c11", new IPoint3d(0.5 * l + w1 + w2, 0.5 * h));
    cornersGeometryI.add(c11);
    GeometryCorner c12 = new GeometryCorner("c12", new IPoint3d(0.5 * l + w1 + w2, 0.5 * h + d3));
    cornersGeometryI.add(c12);
    GeometryCorner c13 = new GeometryCorner("c13", new IPoint3d(0.5 * l, 0.5 * h + d3));
    cornersGeometryI.add(c13);

    // Instantiating geometry edges:

    ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();

    GeometryEdge edgeC01L01 = new GeometryLine("edgeC01L01", Mesh.BPV_FF, c01, l01,
        1 + (int) ((loadPos - 0.5 * loadSize) / beSize), Shapes.LINEAR);
    edgesGeometryI.add(edgeC01L01);
    GeometryEdge edgeL01L02 = new GeometryLine("edgeL01L02", Mesh.BPV_FF, l01, l02, neLoad, Shapes.LINEAR);
    edgesGeometryI.add(edgeL01L02);
    GeometryEdge edgeL02C02 = new GeometryLine("edgeL02C02", Mesh.BPV_FF, l02, c02,
        (int) ((0.5 * l - d2 - a1 - loadPos - 0.5 * loadSize) / beSize), Shapes.LINEAR);
    edgesGeometryI.add(edgeL02C02);
    GeometryEdge edgeC02C03 = new GeometryLine("edgeC02C03", Mesh.BPV_FF, c02, c03, neA1, Shapes.LINEAR);
    edgesGeometryI.add(edgeC02C03);
    GeometryEdge edgeC03C04 = new GeometryLine("edgeC03C04", Mesh.BPV_FF, c03, c04, neD2, Shapes.LINEAR);
    edgesGeometryI.add(edgeC03C04);
    GeometryEdge edgeC04C05 = new GeometryLine("edgeC04C05", Mesh.BPV_FF, c04, c05, neA2, Shapes.LINEAR);
    edgesGeometryI.add(edgeC04C05);
    GeometryEdge edgeC05C06 = new GeometryLine("edgeC05C06", Mesh.BPV_FF, c05, c06,
        (int) ((0.5 * h - d2 - a2) / beSize), Shapes.LINEAR);
    edgesGeometryI.add(edgeC05C06);
    GeometryEdge edgeC06C07 = new GeometryLine("edgeC06C07", Mesh.BPV_TT, c06, c07, (int) (0.5 * l / beSize),
        Shapes.LINEAR);
    edgesGeometryI.add(edgeC06C07);
    GeometryEdge edgeC07C08 = new GeometryLine("edgeC07C08", Mesh.BPV_FF, c07, c08, (int) (h / beSize), Shapes.LINEAR);
    edgesGeometryI.add(edgeC07C08);
    GeometryEdge edgeC08C09 = new GeometryLine("edgeC08C09", Mesh.BPV_FF, c08, c09, (int) (l / beSize), Shapes.LINEAR);
    edgesGeometryI.add(edgeC08C09);
    GeometryEdge edgeC09C01 = new GeometryLine("edgeC09C01", Mesh.BPV_FF, c09, c01, (int) (0.5 * h / beSize),
        Shapes.LINEAR);
    edgesGeometryI.add(edgeC09C01);

    GeometryEdge edgeC04C10 = new GeometryLine("edgeC04C10", c04, c10, neW1 + neW2, Shapes.LINEAR);
    edgesGeometryI.add(edgeC04C10);
    GeometryEdge edgeC03C11 = new GeometryLine("edgeC03C11", c03, c11, neW1 + neW2, Shapes.LINEAR);
    edgesGeometryI.add(edgeC03C11);
    GeometryEdge edgeC13C12 = new GeometryLine("edgeC13C12", c13, c12, neW1 + neW2, Shapes.LINEAR);
    edgesGeometryI.add(edgeC13C12);

    GeometryEdge edgeC10C11 = new GeometryLine("edgeC10C11", c10, c11, neD2, Shapes.LINEAR);
    edgesGeometryI.add(edgeC10C11);
    GeometryEdge edgeC11C12 = new GeometryLine("edgeC11C12", c11, c12, neD3, Shapes.LINEAR);
    edgesGeometryI.add(edgeC11C12);
    GeometryEdge edgeC03C13 = new GeometryLine("edgeC03C13", c03, c13, neD3, Shapes.LINEAR);
    edgesGeometryI.add(edgeC03C13);

    // Instantiating geometry surfaces:

    ArrayList<GeometrySurface> surfacesGeometryI = new ArrayList<GeometrySurface>();

    GeometrySurface sA = new GeometrySurface("sA", edgeC04C10, edgeC10C11, edgeC03C11, edgeC03C04, +1, +1, -1, +1);
    surfacesGeometryI.add(sA);
    GeometrySurface sB = new GeometrySurface("sB", edgeC03C11, edgeC11C12, edgeC13C12, edgeC03C13, +1, +1, -1, -1);
    surfacesGeometryI.add(sB);

    // Instantiating geometry to mesh:

    BemMesh toMeshI = new BemMesh2D(model, discretizationFactor, cornersGeometryI, edgesGeometryI, surfacesGeometryI);
    bemMesh.add(toMeshI);

  }

  @Override
  public void setUpLoadings(ArrayList<BemMesh> mesh) {

    BemModel model = mesh.get(0).getModel();

    double q = force / (0.5 * h * t);

    double[] dLoad = new double[] { 0.0, +q };

    BEMLoadings.applyConstantLoad(dLoad, Geometry.getGeometryEdge("edgeC09C01", mesh.get(0).getEdgesGeometry()), model);

  }

  @Override
  public void activateParticularCells(BemModel model) {

    // double tol = d2 * 0.00001;
    //
    // double y1 = 0.5 * h - d2 - tol;
    // double y2 = 0.5 * h + tol;
    //
    // for (int i = 0; i < model.getElementsList().size(); i++) {
    //
    // BemElement elem = (BemElement) model.getElementsList().get(i);
    //
    // if (elem.isInternal() && !elem.isActive()) {
    //
    // int count = 0;
    // int[] initEdgeIncidences = {0, 0};
    //
    // for (int j = 0; j < elem.getIncidence().size(); j++) {
    // IPoint3d p = elem.getIncidence().get(j).getNode().getPoint();
    // double x1 = 0.5 * l - d2 + (0.5 * h - p.getY()) - tol;
    // double x2 = 0.5 * l - d2 + (0.5 * h - p.getY()) + tol;
    // if (p.getX() > x1 && p.getX() < x2 && p.getY() > y1 && p.getY() < y2) {
    // initEdgeIncidences[count] = j;
    // count++;
    // }
    // }
    //
    // if (count > 1) {
    //
    // elem.setActive(true);
    // for (int j = 0; j < elem.getIncidence().size(); j++) {
    // ((BemNode) elem.getIncidence().get(j).getNode()).setActive(true);
    // }
    //
    // if (elem instanceof BemElementWithEmbeddedDiscont) {
    // ArrayList<ElementNode> initDiscontEdge = new ArrayList<ElementNode>();
    // if (initEdgeIncidences[0] == 0 && initEdgeIncidences[1] ==
    // (elem.getIncidence().size() - 1)) {
    // initDiscontEdge.add(elem.getIncidence().get(initEdgeIncidences[1]));
    // initDiscontEdge.add(elem.getIncidence().get(initEdgeIncidences[0]));
    // } else {
    // initDiscontEdge.add(elem.getIncidence().get(initEdgeIncidences[0]));
    // initDiscontEdge.add(elem.getIncidence().get(initEdgeIncidences[1]));
    // }
    // ((BemElementWithEmbeddedDiscont)
    // elem).setGeomIncOfDiscontInitialEdge(initDiscontEdge);
    // ((BemElementWithEmbeddedDiscont) elem).setInitDiscontPos(0.5);
    // }
    //
    // }
    //
    // }
    //
    // }

    double tol = d2 * 0.00001;

    double y1 = 0.5 * h - (d2 / neD2) - tol;
    double y2 = 0.5 * h + tol;
    double x1 = 0.5 * l - tol;
    double x2 = 0.5 * l + tol;

    for (int i = 0; i < model.getElementsList().size(); i++) {

      BemElement elem = (BemElement) model.getElementsList().get(i);

      if (elem.isInternal() && !elem.isActive()) {

        int count = 0;
        int[] initEdgeIncidences = { 0, 0 };

        for (int j = 0; j < elem.getIncidence().size(); j++) {
          IPoint3d p = elem.getIncidence().get(j).getNode().getPoint();
          if (p.getX() > x1 && p.getX() < x2 && p.getY() > y1 && p.getY() < y2) {
            initEdgeIncidences[count] = j;
            count++;
          }
        }

        if (count > 1) {

          elem.setActive(true);
          for (int j = 0; j < elem.getIncidence().size(); j++) {
            ((BemNode) elem.getIncidence().get(j).getNode()).setActive(true);
          }

          if (elem instanceof BemElementWithEmbeddedDiscont) {
            ArrayList<ElementNode> initDiscontEdge = new ArrayList<ElementNode>();
            if (initEdgeIncidences[0] == 0 && initEdgeIncidences[1] == (elem.getIncidence().size() - 1)) {
              initDiscontEdge.add(elem.getIncidence().get(initEdgeIncidences[1]));
              initDiscontEdge.add(elem.getIncidence().get(initEdgeIncidences[0]));
            } else {
              initDiscontEdge.add(elem.getIncidence().get(initEdgeIncidences[0]));
              initDiscontEdge.add(elem.getIncidence().get(initEdgeIncidences[1]));
            }
            ((BemElementWithEmbeddedDiscont) elem).setGeomIncOfDiscontInitialEdge(initDiscontEdge);
            ((BemElementWithEmbeddedDiscont) elem).setInitDiscontPos(0.5);
          }

        }

      }

    }

  }

  // ---------------------------------------------------------------------------------------------------------------
  // ---------------------------------------------------------------------------------------------------------------
  // ---------------------------------------------------------------------------------------------------------------

  @Override
  public void setModelIdentification(BemModel model) {

    model.setLabel(model.getLabel() + "_" + "Corner" + (int) d2);
    setFactorLessCode("");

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
    if (Solver.getMaterial().equals(MaterialSelector.M_ELASTOPLASTIC_VON_MISES)) {
      double[] param = new double[] { 1e10, -0.10 * dE };
      MaterialSelector.setLinearVonMises(model, 0, dE, dNu, param);
      return true;
    }
    if (Solver.getMaterial().equals(MaterialSelector.M_SIMO_JU_WITH_STRONG_DISCONT)
        || Solver.getMaterial().equals(MaterialSelector.M_OLIVER_WITH_STRONG_DISCONT)) {
      double[] param = new double[] { (ft / Math.sqrt(dE)), 0.0, gf };
      MaterialSelector.setExponentialForCSDASimoJu(model, 0, dE, dNu, param);
      double[] param2 = new double[] { (0.01 * ft / Math.sqrt(dE)), 0.0, gf };
      MaterialSelector.setExponentialForCSDASimoJu(model, 1, dE, dNu, param2);
      return true;
    }
    if (Solver.getMaterial().equals(MaterialSelector.M_CARREIRA_CHU_BOONE_INGRAFFEA)) {
      double[] param = new double[] { gf, chlen, 0.0, fc, ft, 0.0, 0.002 };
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
    return false;

  }

}
