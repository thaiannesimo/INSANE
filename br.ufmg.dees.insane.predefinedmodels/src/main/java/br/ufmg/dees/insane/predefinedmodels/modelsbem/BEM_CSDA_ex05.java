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

/**
 * This class represents the four point bending by Arrea and Ingraffea, 1982.
 */
public class BEM_CSDA_ex05 extends BEMModelInstance {

  private static double dE = 32000.0;
  private static double dNu = 0.18;

  private static double ft = 3.5;
  private static double gf = 0.100;

  private static double pSize = 1.0;
  private static double w = 1.0;
  private static double l01 = 300.0;
  private static double l02 = 300.0;
  private static double l03 = 61.0 - 0.5 * w;
  private static double l04 = 100.0 - 0.5 * w;
  private static double l05 = 358.0;
  private static double l06 = 203.0;
  private static double l07 = 397.0 - 0.5 * pSize;
  private static double l08 = 122.0 - 0.5 * pSize;
  private static double l09 = 397.0 - 0.5 * pSize;
  private static double l10 = 203.0 - 0.5 * pSize;
  private static double h = 306.0;
  private static double a = 82.0;

  private static double lint = 80.0;
  private static double hint = 220.0;

  private static double t = 155.0;

  private static int neW = 1;
  private static int neL01 = 20;
  private static int neL02 = 30;
  private static int neL03 = 10;
  private static int neL04 = 10;
  private static int neL05 = 35;
  private static int neL06 = 15;
  private static int neL07 = 40;
  private static int neL08 = 20;
  private static int neL09 = 40;
  private static int neL10 = 15;
  private static int neH = 20;
  private static int neA = 15;
  private static int neP = 2;

  private static int nieL = 16;
  private static int nieH = 44;

  private static double q = 1000.0;

  private static Double[] dispCtrlParameters = new Double[] { 7., 2., -0.1 };

  // ---------------------------------------------------------------------------------------------------------------
  // ---------------------------------------------------------------------------------------------------------------
  // ---------------------------------------------------------------------------------------------------------------

  @Override
  public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh,
      Integer discretizationFactor) {

    // Instantiating geometry corners:

    ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();

    GeometryCorner c01 = new GeometryCorner("c01", Mesh.BPV_FF, new IPoint3d(0.0, 0.0));
    cornersGeometryI.add(c01);
    GeometryCorner c02 = new GeometryCorner("c02", Mesh.BPV_FF, new IPoint3d(l01, 0.0));
    cornersGeometryI.add(c02);
    GeometryCorner c03 = new GeometryCorner("c03", Mesh.BPV_FF, new IPoint3d(l01 + l02, 0.0));
    cornersGeometryI.add(c03);
    GeometryCorner c04 = new GeometryCorner("c04", Mesh.BPV_FF, new IPoint3d(l01 + l02 + l03, 0.0));
    cornersGeometryI.add(c04);
    GeometryCorner c05 = new GeometryCorner("c05", Mesh.BPV_FF, new IPoint3d(l01 + l02 + l03, a));
    cornersGeometryI.add(c05);
    GeometryCorner c06 = new GeometryCorner("c06", Mesh.BPV_FF, new IPoint3d(l01 + l02 + l03 + w, a));
    cornersGeometryI.add(c06);
    GeometryCorner c07 = new GeometryCorner("c07", Mesh.BPV_FF, new IPoint3d(l01 + l02 + l03 + w, 0.0));
    cornersGeometryI.add(c07);
    GeometryCorner c08 = new GeometryCorner("c08", Mesh.BPV_FF, new IPoint3d(l01 + l02 + l03 + w + l04, 0.0));
    cornersGeometryI.add(c08);
    GeometryCorner c09 = new GeometryCorner("c09", Mesh.BPV_FF, new IPoint3d(l01 + l02 + l03 + w + l04 + l05, 0.0));
    cornersGeometryI.add(c09);
    GeometryCorner c10 = new GeometryCorner("c10", Mesh.BPV_FF,
        new IPoint3d(l01 + l02 + l03 + w + l04 + l05 + l06, 0.0));
    cornersGeometryI.add(c10);
    GeometryCorner c11 = new GeometryCorner("c11", Mesh.BPV_FF,
        new IPoint3d(l10 + pSize + l09 + l08 + pSize + l07 + l06, h));
    cornersGeometryI.add(c11);
    GeometryCorner c12 = new GeometryCorner("c12", Mesh.BPV_FF, new IPoint3d(l10 + pSize + l09 + l08 + pSize + l07, h));
    cornersGeometryI.add(c12);
    GeometryCorner c13 = new GeometryCorner("c13", Mesh.BPV_FF, new IPoint3d(l10 + pSize + l09 + l08 + pSize, h));
    cornersGeometryI.add(c13);
    GeometryCorner c14 = new GeometryCorner("c14", Mesh.BPV_FF, new IPoint3d(l10 + pSize + l09 + l08, h));
    cornersGeometryI.add(c14);
    GeometryCorner c15 = new GeometryCorner("c15", Mesh.BPV_FF, new IPoint3d(l10 + pSize + l09, h));
    cornersGeometryI.add(c15);
    GeometryCorner c16 = new GeometryCorner("c16", Mesh.BPV_FF, new IPoint3d(l10 + pSize, h));
    cornersGeometryI.add(c16);
    GeometryCorner c17 = new GeometryCorner("c17", Mesh.BPV_FF, new IPoint3d(l10, h));
    cornersGeometryI.add(c17);
    GeometryCorner c18 = new GeometryCorner("c18", Mesh.BPV_FF, new IPoint3d(0.0, h));
    cornersGeometryI.add(c18);

    // GeometryCorner c19 = new GeometryCorner("c19", new IPoint3d(l01 + l02 +
    // l03 + w + lint, a)); cornersGeometryI.add(c19);
    // GeometryCorner c20 = new GeometryCorner("c20", new IPoint3d(l01 + l02 +
    // l03 + w + lint, a + w)); cornersGeometryI.add(c20);
    // GeometryCorner c21 = new GeometryCorner("c21", new IPoint3d(l01 + l02 +
    // l03 + w + lint, a + w + hint)); cornersGeometryI.add(c21);
    // GeometryCorner c22 = new GeometryCorner("c22", new IPoint3d(l01 + l02 +
    // l03 + w, a + w + hint)); cornersGeometryI.add(c22);
    // GeometryCorner c23 = new GeometryCorner("c23", new IPoint3d(l01 + l02 +
    // l03 + w, a + w)); cornersGeometryI.add(c23);
    // GeometryCorner c24 = new GeometryCorner("c24", new IPoint3d(l01 + l02 +
    // l03, a + w + hint)); cornersGeometryI.add(c24);
    // GeometryCorner c25 = new GeometryCorner("c25", new IPoint3d(l01 + l02 +
    // l03, a + w)); cornersGeometryI.add(c25);

    double x05 = l01 + l02 + l03;
    double y05 = a;
    double x06 = l01 + l02 + l03 + w;
    double y06 = a;

    double x026 = x06 + 0.0;
    double y026 = y06 + 1.0;
    double x027 = x05 + 0.0;
    double y027 = y05 + 1.0;

    GeometryCorner c026 = new GeometryCorner("c026", new IPoint3d(x026, y026));
    cornersGeometryI.add(c026);
    GeometryCorner c027 = new GeometryCorner("c027", new IPoint3d(x027, y027));
    cornersGeometryI.add(c027);

    double x028 = x06 + 1.0;
    double y028 = y06 + 0.0;
    double x029 = x026 + 1.0;
    double y029 = y026 + 0.0;

    GeometryCorner c028 = new GeometryCorner("c028", new IPoint3d(x028, y028));
    cornersGeometryI.add(c028);
    GeometryCorner c029 = new GeometryCorner("c029", new IPoint3d(x029, y029));
    cornersGeometryI.add(c029);

    double x030 = x029 + 0.0;
    double y030 = y029 + 1.0;
    double x031 = x026 + 0.0;
    double y031 = y026 + 1.0;

    GeometryCorner c030 = new GeometryCorner("c030", new IPoint3d(x030, y030));
    cornersGeometryI.add(c030);
    GeometryCorner c031 = new GeometryCorner("c031", new IPoint3d(x031, y031));
    cornersGeometryI.add(c031);

    double x032 = x029 + 1.0;
    double y032 = y029 + 0.0;
    double x033 = x030 + 1.0;
    double y033 = y030 + 0.0;

    GeometryCorner c032 = new GeometryCorner("c032", new IPoint3d(x032, y032));
    cornersGeometryI.add(c032);
    GeometryCorner c033 = new GeometryCorner("c033", new IPoint3d(x033, y033));
    cornersGeometryI.add(c033);

    double x034 = x032 + 1.0;
    double y034 = y032 + 0.0;
    double x035 = x033 + 1.0;
    double y035 = y033 + 0.0;

    GeometryCorner c034 = new GeometryCorner("c034", new IPoint3d(x034, y034));
    cornersGeometryI.add(c034);
    GeometryCorner c035 = new GeometryCorner("c035", new IPoint3d(x035, y035));
    cornersGeometryI.add(c035);

    double x036 = x035 + 0.0;
    double y036 = y035 + 1.0;
    double x037 = x033 + 0.0;
    double y037 = y033 + 1.0;

    GeometryCorner c036 = new GeometryCorner("c036", new IPoint3d(x036, y036));
    cornersGeometryI.add(c036);
    GeometryCorner c037 = new GeometryCorner("c037", new IPoint3d(x037, y037));
    cornersGeometryI.add(c037);

    double x038 = x035 + 1.0;
    double y038 = y035 + 0.0;
    double x039 = x036 + 1.0;
    double y039 = y036 + 0.0;

    GeometryCorner c038 = new GeometryCorner("c038", new IPoint3d(x038, y038));
    cornersGeometryI.add(c038);
    GeometryCorner c039 = new GeometryCorner("c039", new IPoint3d(x039, y039));
    cornersGeometryI.add(c039);

    double x040 = x038 + 1.0;
    double y040 = y038 + 0.0;
    double x041 = x039 + 1.0;
    double y041 = y039 + 0.0;

    GeometryCorner c040 = new GeometryCorner("c040", new IPoint3d(x040, y040));
    cornersGeometryI.add(c040);
    GeometryCorner c041 = new GeometryCorner("c041", new IPoint3d(x041, y041));
    cornersGeometryI.add(c041);

    double x042 = x041 + 0.0;
    double y042 = y041 + 1.0;
    double x043 = x039 + 0.0;
    double y043 = y039 + 1.0;

    GeometryCorner c042 = new GeometryCorner("c042", new IPoint3d(x042, y042));
    cornersGeometryI.add(c042);
    GeometryCorner c043 = new GeometryCorner("c043", new IPoint3d(x043, y043));
    cornersGeometryI.add(c043);

    double x044 = x041 + 1.0;
    double y044 = y041 + 0.0;
    double x045 = x042 + 1.0;
    double y045 = y042 + 0.0;

    GeometryCorner c044 = new GeometryCorner("c044", new IPoint3d(x044, y044));
    cornersGeometryI.add(c044);
    GeometryCorner c045 = new GeometryCorner("c045", new IPoint3d(x045, y045));
    cornersGeometryI.add(c045);

    double x046 = x045 + 0.0;
    double y046 = y045 + 1.0;
    double x047 = x042 + 0.0;
    double y047 = y042 + 1.0;

    GeometryCorner c046 = new GeometryCorner("c046", new IPoint3d(x046, y046));
    cornersGeometryI.add(c046);
    GeometryCorner c047 = new GeometryCorner("c047", new IPoint3d(x047, y047));
    cornersGeometryI.add(c047);

    double x048 = x045 + 1.0;
    double y048 = y045 + 0.0;
    double x049 = x046 + 1.0;
    double y049 = y046 + 0.0;

    GeometryCorner c048 = new GeometryCorner("c048", new IPoint3d(x048, y048));
    cornersGeometryI.add(c048);
    GeometryCorner c049 = new GeometryCorner("c049", new IPoint3d(x049, y049));
    cornersGeometryI.add(c049);

    double x050 = x049 + 0.0;
    double y050 = y049 + 1.0;
    double x051 = x046 + 0.0;
    double y051 = y046 + 1.0;

    GeometryCorner c050 = new GeometryCorner("c050", new IPoint3d(x050, y050));
    cornersGeometryI.add(c050);
    GeometryCorner c051 = new GeometryCorner("c051", new IPoint3d(x051, y051));
    cornersGeometryI.add(c051);

    double x052 = x049 + 1.0;
    double y052 = y049 + 0.0;
    double x053 = x050 + 1.0;
    double y053 = y050 + 0.0;

    GeometryCorner c052 = new GeometryCorner("c052", new IPoint3d(x052, y052));
    cornersGeometryI.add(c052);
    GeometryCorner c053 = new GeometryCorner("c053", new IPoint3d(x053, y053));
    cornersGeometryI.add(c053);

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
    GeometryEdge edgeC05C06 = new GeometryLine("edgeC05C06", Mesh.BPV_FF, c05, c06, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC05C06);
    GeometryEdge edgeC06C07 = new GeometryLine("edgeC06C07", Mesh.BPV_FF, c06, c07, neA, Shapes.LINEAR);
    edgesGeometryI.add(edgeC06C07);
    GeometryEdge edgeC07C08 = new GeometryLine("edgeC07C08", Mesh.BPV_FF, c07, c08, neL04, Shapes.LINEAR);
    edgesGeometryI.add(edgeC07C08);
    GeometryEdge edgeC08C09 = new GeometryLine("edgeC08C09", Mesh.BPV_FF, c08, c09, neL05, Shapes.LINEAR);
    edgesGeometryI.add(edgeC08C09);
    GeometryEdge edgeC09C10 = new GeometryLine("edgeC09C10", Mesh.BPV_FF, c09, c10, neL06, Shapes.LINEAR);
    edgesGeometryI.add(edgeC09C10);
    GeometryEdge edgeC10C11 = new GeometryLine("edgeC10C11", Mesh.BPV_FF, c10, c11, neH, Shapes.LINEAR);
    edgesGeometryI.add(edgeC10C11);
    GeometryEdge edgeC11C12 = new GeometryLine("edgeC11C12", Mesh.BPV_FF, c11, c12, neL06, Shapes.LINEAR);
    edgesGeometryI.add(edgeC11C12);
    GeometryEdge edgeC12C13 = new GeometryLine("edgeC12C13", Mesh.BPV_FF, c12, c13, neL07, Shapes.LINEAR);
    edgesGeometryI.add(edgeC12C13);
    GeometryEdge edgeC13C14 = new GeometryLine("edgeC13C14", Mesh.BPV_FF, c13, c14, neP, Shapes.LINEAR);
    edgesGeometryI.add(edgeC13C14);
    GeometryEdge edgeC14C15 = new GeometryLine("edgeC14C15", Mesh.BPV_FF, c14, c15, neL08, Shapes.LINEAR);
    edgesGeometryI.add(edgeC14C15);
    GeometryEdge edgeC15C16 = new GeometryLine("edgeC15C16", Mesh.BPV_FF, c15, c16, neL09, Shapes.LINEAR);
    edgesGeometryI.add(edgeC15C16);
    GeometryEdge edgeC16C17 = new GeometryLine("edgeC16C17", Mesh.BPV_FF, c16, c17, neP, Shapes.LINEAR);
    edgesGeometryI.add(edgeC16C17);
    GeometryEdge edgeC17C18 = new GeometryLine("edgeC17C18", Mesh.BPV_FF, c17, c18, neL10, Shapes.LINEAR);
    edgesGeometryI.add(edgeC17C18);
    GeometryEdge edgeC18C01 = new GeometryLine("edgeC18C01", Mesh.BPV_FF, c18, c01, neH, Shapes.LINEAR);
    edgesGeometryI.add(edgeC18C01);

    // GeometryEdge edgeC06C19 = new GeometryLine("edgeC06C19", c06, c19, nieL,
    // Shapes.LINEAR); edgesGeometryI.add(edgeC06C19);
    // GeometryEdge edgeC19C20 = new GeometryLine("edgeC19C20", c19, c20, neW,
    // Shapes.LINEAR); edgesGeometryI.add(edgeC19C20);
    // GeometryEdge edgeC20C21 = new GeometryLine("edgeC20C21", c20, c21, nieH,
    // Shapes.LINEAR); edgesGeometryI.add(edgeC20C21);
    // GeometryEdge edgeC21C22 = new GeometryLine("edgeC21C22", c21, c22, nieL,
    // Shapes.LINEAR); edgesGeometryI.add(edgeC21C22);
    // GeometryEdge edgeC22C24 = new GeometryLine("edgeC22C24", c22, c24, neW,
    // Shapes.LINEAR); edgesGeometryI.add(edgeC22C24);
    // GeometryEdge edgeC24C25 = new GeometryLine("edgeC24C25", c24, c25, nieH,
    // Shapes.LINEAR); edgesGeometryI.add(edgeC24C25);
    // GeometryEdge edgeC25C05 = new GeometryLine("edgeC25C05", c25, c05, neW,
    // Shapes.LINEAR); edgesGeometryI.add(edgeC25C05);
    // GeometryEdge edgeC20C23 = new GeometryLine("edgeC20C23", c20, c23, nieL,
    // Shapes.LINEAR); edgesGeometryI.add(edgeC20C23);
    // GeometryEdge edgeC23C06 = new GeometryLine("edgeC23C06", c23, c06, neW,
    // Shapes.LINEAR); edgesGeometryI.add(edgeC23C06);
    // GeometryEdge edgeC23C25 = new GeometryLine("edgeC23C25", c23, c25, neW,
    // Shapes.LINEAR); edgesGeometryI.add(edgeC23C25);
    // GeometryEdge edgeC22C23 = new GeometryLine("edgeC22C23", c22, c23, nieH,
    // Shapes.LINEAR); edgesGeometryI.add(edgeC22C23);

    GeometryEdge edgeC006C026 = new GeometryLine("edgeC006C026", c06, c026, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC006C026);
    GeometryEdge edgeC026C027 = new GeometryLine("edgeC026C027", c026, c027, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC026C027);
    GeometryEdge edgeC027C005 = new GeometryLine("edgeC027C005", c027, c05, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC027C005);

    GeometryEdge edgeC006C028 = new GeometryLine("edgeC006C028", c06, c028, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC006C028);
    GeometryEdge edgeC028C029 = new GeometryLine("edgeC028C029", c028, c029, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC028C029);
    GeometryEdge edgeC029C026 = new GeometryLine("edgeC029C026", c029, c026, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC029C026);

    GeometryEdge edgeC029C030 = new GeometryLine("edgeC029C030", c029, c030, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC029C030);
    GeometryEdge edgeC030C031 = new GeometryLine("edgeC030C031", c030, c031, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC030C031);
    GeometryEdge edgeC031C026 = new GeometryLine("edgeC031C026", c031, c026, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC031C026);

    GeometryEdge edgeC029C032 = new GeometryLine("edgeC029C032", c029, c032, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC029C032);
    GeometryEdge edgeC032C033 = new GeometryLine("edgeC032C033", c032, c033, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC032C033);
    GeometryEdge edgeC033C030 = new GeometryLine("edgeC033C030", c033, c030, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC033C030);

    GeometryEdge edgeC032C034 = new GeometryLine("edgeC032C034", c032, c034, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC032C034);
    GeometryEdge edgeC034C035 = new GeometryLine("edgeC034C035", c034, c035, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC034C035);
    GeometryEdge edgeC035C033 = new GeometryLine("edgeC035C033", c035, c033, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC035C033);

    GeometryEdge edgeC035C036 = new GeometryLine("edgeC035C036", c035, c036, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC035C036);
    GeometryEdge edgeC036C037 = new GeometryLine("edgeC036C037", c036, c037, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC036C037);
    GeometryEdge edgeC037C033 = new GeometryLine("edgeC037C033", c037, c033, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC037C033);

    GeometryEdge edgeC035C038 = new GeometryLine("edgeC035C038", c035, c038, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC035C038);
    GeometryEdge edgeC038C039 = new GeometryLine("edgeC038C039", c038, c039, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC038C039);
    GeometryEdge edgeC039C036 = new GeometryLine("edgeC039C036", c039, c036, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC039C036);

    GeometryEdge edgeC038C040 = new GeometryLine("edgeC038C040", c038, c040, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC038C040);
    GeometryEdge edgeC040C041 = new GeometryLine("edgeC040C041", c040, c041, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC040C041);
    GeometryEdge edgeC041C039 = new GeometryLine("edgeC041C039", c041, c039, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC041C039);

    GeometryEdge edgeC041C042 = new GeometryLine("edgeC041C042", c041, c042, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC041C042);
    GeometryEdge edgeC042C043 = new GeometryLine("edgeC042C043", c042, c043, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC042C043);
    GeometryEdge edgeC043C039 = new GeometryLine("edgeC043C039", c043, c039, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC043C039);

    GeometryEdge edgeC041C044 = new GeometryLine("edgeC041C044", c041, c044, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC041C044);
    GeometryEdge edgeC044C045 = new GeometryLine("edgeC044C045", c044, c045, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC044C045);
    GeometryEdge edgeC045C042 = new GeometryLine("edgeC045C042", c045, c042, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC045C042);

    GeometryEdge edgeC045C046 = new GeometryLine("edgeC045C046", c045, c046, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC045C046);
    GeometryEdge edgeC046C047 = new GeometryLine("edgeC046C047", c046, c047, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC046C047);
    GeometryEdge edgeC047C042 = new GeometryLine("edgeC047C042", c047, c042, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC047C042);

    GeometryEdge edgeC045C048 = new GeometryLine("edgeC045C048", c045, c048, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC045C048);
    GeometryEdge edgeC048C049 = new GeometryLine("edgeC048C049", c048, c049, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC048C049);
    GeometryEdge edgeC049C046 = new GeometryLine("edgeC049C046", c049, c046, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC049C046);

    GeometryEdge edgeC049C050 = new GeometryLine("edgeC049C050", c049, c050, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC049C050);
    GeometryEdge edgeC050C051 = new GeometryLine("edgeC050C051", c050, c051, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC050C051);
    GeometryEdge edgeC051C046 = new GeometryLine("edgeC051C046", c051, c046, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC051C046);

    GeometryEdge edgeC049C052 = new GeometryLine("edgeC049C052", c049, c052, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC049C052);
    GeometryEdge edgeC052C053 = new GeometryLine("edgeC052C053", c052, c053, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC052C053);
    GeometryEdge edgeC053C050 = new GeometryLine("edgeC053C050", c053, c050, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC053C050);

    // Instantiating geometry surfaces:

    ArrayList<GeometrySurface> surfacesGeometryI = new ArrayList<GeometrySurface>();

    // GeometrySurface sA = new GeometrySurface("sA", edgeC05C06, edgeC23C06,
    // edgeC23C25, edgeC25C05, +1, -1, +1, +1); surfacesGeometryI.add(sA);
    // GeometrySurface sB = new GeometrySurface("sB", edgeC20C23, edgeC20C21,
    // edgeC21C22, edgeC22C23, -1, +1, +1, +1); surfacesGeometryI.add(sB);
    // GeometrySurface sC = new GeometrySurface("sC", edgeC06C19, edgeC19C20,
    // edgeC20C23, edgeC23C06, +1, +1, +1, +1); surfacesGeometryI.add(sC);
    // GeometrySurface sD = new GeometrySurface("sD", edgeC23C25, edgeC22C23,
    // edgeC22C24, edgeC24C25, -1, -1, +1, +1); surfacesGeometryI.add(sD);

    GeometrySurface s001 = new GeometrySurface("s001", edgeC05C06, edgeC006C026, edgeC026C027, edgeC027C005, +1, +1, +1,
        +1);
    surfacesGeometryI.add(s001);
    GeometrySurface s002 = new GeometrySurface("s002", edgeC006C028, edgeC028C029, edgeC029C026, edgeC006C026, +1, +1,
        +1, -1);
    surfacesGeometryI.add(s002);
    GeometrySurface s003 = new GeometrySurface("s003", edgeC029C026, edgeC029C030, edgeC030C031, edgeC031C026, -1, +1,
        +1, +1);
    surfacesGeometryI.add(s003);
    GeometrySurface s004 = new GeometrySurface("s004", edgeC029C032, edgeC032C033, edgeC033C030, edgeC029C030, +1, +1,
        +1, -1);
    surfacesGeometryI.add(s004);
    GeometrySurface s005 = new GeometrySurface("s005", edgeC032C034, edgeC034C035, edgeC035C033, edgeC032C033, +1, +1,
        +1, -1);
    surfacesGeometryI.add(s005);
    GeometrySurface s006 = new GeometrySurface("s006", edgeC035C033, edgeC035C036, edgeC036C037, edgeC037C033, -1, +1,
        +1, +1);
    surfacesGeometryI.add(s006);
    GeometrySurface s007 = new GeometrySurface("s007", edgeC035C038, edgeC038C039, edgeC039C036, edgeC035C036, +1, +1,
        +1, -1);
    surfacesGeometryI.add(s007);
    GeometrySurface s008 = new GeometrySurface("s008", edgeC038C040, edgeC040C041, edgeC041C039, edgeC038C039, +1, +1,
        +1, -1);
    surfacesGeometryI.add(s008);
    GeometrySurface s009 = new GeometrySurface("s009", edgeC041C039, edgeC041C042, edgeC042C043, edgeC043C039, -1, +1,
        +1, +1);
    surfacesGeometryI.add(s009);
    GeometrySurface s010 = new GeometrySurface("s010", edgeC041C044, edgeC044C045, edgeC045C042, edgeC041C042, +1, +1,
        +1, -1);
    surfacesGeometryI.add(s010);
    GeometrySurface s011 = new GeometrySurface("s011", edgeC045C046, edgeC046C047, edgeC047C042, edgeC045C042, +1, +1,
        +1, -1);
    surfacesGeometryI.add(s011);
    GeometrySurface s012 = new GeometrySurface("s012", edgeC045C048, edgeC048C049, edgeC049C046, edgeC045C046, +1, +1,
        +1, -1);
    surfacesGeometryI.add(s012);
    GeometrySurface s013 = new GeometrySurface("s013", edgeC049C046, edgeC049C050, edgeC050C051, edgeC051C046, -1, +1,
        +1, +1);
    surfacesGeometryI.add(s013);
    GeometrySurface s014 = new GeometrySurface("s014", edgeC049C052, edgeC052C053, edgeC053C050, edgeC049C050, +1, +1,
        +1, -1);
    surfacesGeometryI.add(s014);

    // Instantiating geometry to mesh:

    BemMesh toMeshI = new BemMesh2D(model, discretizationFactor, cornersGeometryI, edgesGeometryI, surfacesGeometryI);
    bemMesh.add(toMeshI);

  }

  @Override
  public void setParticularBoundaryConditions(ArrayList<BemMesh> mesh) {

    BemModel model = mesh.get(0).getModel();
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(l01 + l02, 0.0), Mesh.BPV_TT);
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model,
        new IPoint3d(l01 + l02 + l03 + w + l04 + l05, 0.0), Mesh.BPV_FT);

  }

  @Override
  public void setUpLoadings(ArrayList<BemMesh> mesh) {

    BemModel model = mesh.get(0).getModel();

    double p = q / (pSize * t);

    double[] dLoad1 = new double[] { 0.0, -1.00 * p };
    double[] dLoad2 = new double[] { 0.0, -0.13 * p };

    BEMLoadings.applyConstantLoad(dLoad1, Geometry.getGeometryEdge("edgeC13C14", mesh.get(0).getEdgesGeometry()),
        model);
    BEMLoadings.applyConstantLoad(dLoad2, Geometry.getGeometryEdge("edgeC16C17", mesh.get(0).getEdgesGeometry()),
        model);

  }

  @Override
  public void activateParticularCells(BemModel model) {

    double tol = (w / neW) * 0.00001;

    double x1 = l01 + l02 + l03 + 0.5 * w - (0.5 * w / neW) - tol;
    double x2 = l01 + l02 + l03 + 0.5 * w + (0.5 * w / neW) + tol;
    double y1 = a - tol;
    double y2 = a + tol;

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

  // ---------------------------------------------------------------------------------------------------------------
  // ---------------------------------------------------------------------------------------------------------------
  // ---------------------------------------------------------------------------------------------------------------

  @Override
  public void setModelIdentification(BemModel model) {

    model.setLabel(model.getLabel() + "_" + "l" + (int) (l01 + l02 + l03 + w + l04 + l05 + l06) + "h" + (int) h + "w"
        + (int) w + "a" + (int) a);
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
    if (Solver.getMaterial().equals(MaterialSelector.M_SIMO_JU)) {
      double[] param = new double[] { (ft / Math.sqrt(dE)), 0.999, 15.0 };
      MaterialSelector.setExponentialSimoJu(model, 0, dE, dNu, param);
      return true;
    }
    if (Solver.getMaterial().equals(MaterialSelector.M_SIMO_JU_WITH_STRONG_DISCONT)
        || Solver.getMaterial().equals(MaterialSelector.M_OLIVER_WITH_STRONG_DISCONT)) {
      double[] param = new double[] { (ft / Math.sqrt(dE)), 0.0, gf };
      MaterialSelector.setExponentialForCSDASimoJu(model, 0, dE, dNu, param);
      double[] notchParam = new double[] { 0.01 * (ft / Math.sqrt(dE)), 0.0, gf };
      MaterialSelector.setExponentialForCSDASimoJu(model, 1, dE, dNu, notchParam);
      return true;
    }
    if (Solver.getMaterial().equals(MaterialSelector.M_CARREIRA_CHU_BOONE_INGRAFFEA)) {
      double[] param = new double[] { gf, 40.0, 0.0, 10.0 * ft, ft, 0.0, 0.002 };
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
      double loadFactor = 400.0;
      IterativeStrategySelector.setUplIterativeStrategy(loadFactor, solution);
      return true;
    }
    return false;

  }

}
