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
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;

/**
 * This class represents the mixed mode fracture test by Galvez et al., 1998.
 */
public class BEM_CSDA_ex06 extends BEMModelInstance {

  private static double dE = 38000.0;
  private static double dNu = 0.2;

  private static double ft = 3.0;
  private static double gf = 0.069;

  private static double d = 150.0;
  private static double w = 2.0;
  // private static double r = 40.0;
  // private static double s = 35.0;
  // private static double l = 2.0;
  private static double loadSize = 1.0;

  private static double t = 50.0;

  private static int neL01 = 2;
  private static int neL02 = 22;
  private static int neL03 = 15;
  private static int neL04 = 30;
  private static int neL05 = 10;
  private static int neL06 = 2;
  private static int neL07 = 45;
  private static int neH = 10;
  private static int neW = 1;
  private static int neA = 15;
  // private static int neInt = 1;
  private static int neLoad = 2;
  // private static int neCrackPath = 63;

  private static double l01 = 18.0;
  private static double h01 = 8.0;

  private static int neIntL1 = 9;
  private static int neIntH1 = 4;

  private static double l02 = 12.0;
  private static double h02 = 10.0;

  private static int neIntL2 = 6;
  private static int neIntH2 = 5;

  private static double l03 = 12.0;
  private static double h03 = 6.0;

  private static int neIntL3 = 6;
  private static int neIntH3 = 3;

  private static double l04 = 10.0;
  private static double h04 = 4.0;

  private static int neIntL4 = 5;
  private static int neIntH4 = 2;

  private static double l05 = 8.0;
  private static double h05 = 2.0;

  private static int neIntL5 = 4;
  private static int neIntH5 = 1;

  private static double l06 = 14.0;
  private static double h06 = 8.0;

  private static int neIntL6 = 7;
  private static int neIntH6 = 4;

  private static double p = 1000.0;

  private static Double[] dispCtrlParameters = new Double[] { 4., 1., -0.1 };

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
    GeometryCorner c02 = new GeometryCorner("c02", Mesh.BPV_FF, new IPoint3d((d / 4.0), 0.0));
    cornersGeometryI.add(c02);
    GeometryCorner c03 = new GeometryCorner("c03", Mesh.BPV_FT, new IPoint3d((7.0 * d / 4.0), 0.0));
    cornersGeometryI.add(c03);
    GeometryCorner c04 = new GeometryCorner("c04", Mesh.BPV_FF, new IPoint3d((9.0 * d / 4.0) - (w / 2.0), 0.0));
    cornersGeometryI.add(c04);
    GeometryCorner c05 = new GeometryCorner("c05", Mesh.BPV_FF, new IPoint3d((9.0 * d / 4.0) - (w / 2.0), (d / 2.0)));
    cornersGeometryI.add(c05);
    GeometryCorner c06 = new GeometryCorner("c06", Mesh.BPV_FF, new IPoint3d((9.0 * d / 4.0) + (w / 2.0), (d / 2.0)));
    cornersGeometryI.add(c06);
    GeometryCorner c07 = new GeometryCorner("c07", Mesh.BPV_FF, new IPoint3d((9.0 * d / 4.0) + (w / 2.0), 0.0));
    cornersGeometryI.add(c07);
    GeometryCorner c08 = new GeometryCorner("c08", Mesh.BPV_FF, new IPoint3d((13.0 * d / 4.0), 0.0));
    cornersGeometryI.add(c08);
    GeometryCorner c09 = new GeometryCorner("c09", Mesh.BPV_TT, new IPoint3d((17.0 * d / 4.0), 0.0));
    cornersGeometryI.add(c09);
    GeometryCorner c10 = new GeometryCorner("c10", Mesh.BPV_FF, new IPoint3d((18.0 * d / 4.0), 0.0));
    cornersGeometryI.add(c10);
    GeometryCorner c11 = new GeometryCorner("c11", Mesh.BPV_FF, new IPoint3d((18.0 * d / 4.0), d));
    cornersGeometryI.add(c11);
    GeometryCorner c12 = new GeometryCorner("c12", Mesh.BPV_FF, new IPoint3d((17.0 * d / 4.0), d));
    cornersGeometryI.add(c12);
    GeometryCorner c13 = new GeometryCorner("c13", Mesh.BPV_FF, new IPoint3d((13.0 * d / 4.0) + (loadSize / 2.0), d));
    cornersGeometryI.add(c13);
    GeometryCorner c14 = new GeometryCorner("c14", Mesh.BPV_FF, new IPoint3d((13.0 * d / 4.0) - (loadSize / 2.0), d));
    cornersGeometryI.add(c14);
    GeometryCorner c15 = new GeometryCorner("c15", Mesh.BPV_FF, new IPoint3d((7.0 * d / 4.0), d));
    cornersGeometryI.add(c15);
    GeometryCorner c16 = new GeometryCorner("c16", Mesh.BPV_FT, new IPoint3d((d / 4.0), d));
    cornersGeometryI.add(c16);
    GeometryCorner c17 = new GeometryCorner("c17", Mesh.BPV_FF, new IPoint3d(0.0, d));
    cornersGeometryI.add(c17);

    GeometryCorner c18 = new GeometryCorner("c18", new IPoint3d((9.0 * d / 4.0) + (w / 2.0), w + (d / 2.0)));
    cornersGeometryI.add(c18);
    GeometryCorner c19 = new GeometryCorner("c19", new IPoint3d((9.0 * d / 4.0) - (w / 2.0), w + (d / 2.0)));
    cornersGeometryI.add(c19);

    //// GeometryCorner c18 = new GeometryCorner("c18", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + r, (d - s))); cornersGeometryI.add(c18);
    //// GeometryCorner c19 = new GeometryCorner("c19", new IPoint3d((9.0 * d /
    //// 4.0) - (w / 2.0) + r, (d - s))); cornersGeometryI.add(c19);
    //// GeometryCorner c20 = new GeometryCorner("c20", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l, (d / 2.0))); cornersGeometryI.add(c20);
    //// GeometryCorner c21 = new GeometryCorner("c21", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + r + l, (d - s))); cornersGeometryI.add(c21);
    //// GeometryCorner c22 = new GeometryCorner("c22", new IPoint3d((9.0 * d /
    //// 4.0) - (w / 2.0) - l, (d / 2.0))); cornersGeometryI.add(c22);
    //// GeometryCorner c23 = new GeometryCorner("c23", new IPoint3d((9.0 * d /
    //// 4.0) - (w / 2.0) + r - l, (d - s))); cornersGeometryI.add(c23);
    //
    // GeometryCorner c18 = new GeometryCorner("c18", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0), (d / 2.0) + w)); cornersGeometryI.add(c18);
    // GeometryCorner c19 = new GeometryCorner("c19", new IPoint3d((9.0 * d /
    //// 4.0) - (w / 2.0), (d / 2.0) + w)); cornersGeometryI.add(c19);
    // GeometryCorner c20 = new GeometryCorner("c20", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01, (d / 2.0))); cornersGeometryI.add(c20);
    // GeometryCorner c21 = new GeometryCorner("c21", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01, (d / 2.0) + w)); cornersGeometryI.add(c21);
    // GeometryCorner c22 = new GeometryCorner("c22", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + w, (d / 2.0) + w)); cornersGeometryI.add(c22);
    // GeometryCorner c23 = new GeometryCorner("c23", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01, (d / 2.0) + w + h01));
    //// cornersGeometryI.add(c23);
    // GeometryCorner c24 = new GeometryCorner("c24", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + w, (d / 2.0) + w + h01));
    //// cornersGeometryI.add(c24);
    // GeometryCorner c25 = new GeometryCorner("c25", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + w, (d / 2.0) + (2.0 * w) + h01));
    //// cornersGeometryI.add(c25);
    // GeometryCorner c26 = new GeometryCorner("c26", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01, (d / 2.0) + (2.0 * w) + h01));
    //// cornersGeometryI.add(c26);
    // GeometryCorner c27 = new GeometryCorner("c27", new IPoint3d((9.0 * d /
    //// 4.0) - (w / 2.0), (d / 2.0) + w + h01)); cornersGeometryI.add(c27);
    // GeometryCorner c28 = new GeometryCorner("c28", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0), (d / 2.0) + w + h01)); cornersGeometryI.add(c28);
    // GeometryCorner c29 = new GeometryCorner("c29", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0), (d / 2.0) + (2.0 * w) + h01));
    //// cornersGeometryI.add(c29);
    //
    // GeometryCorner c30 = new GeometryCorner("c30", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + w + l02, (d / 2.0) + w + h01));
    //// cornersGeometryI.add(c30);
    // GeometryCorner c31 = new GeometryCorner("c31", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + w + l02, (d / 2.0) + (2.0 * w) + h01));
    //// cornersGeometryI.add(c31);
    // GeometryCorner c32 = new GeometryCorner("c32", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + (2.0 * w) + l02, (d / 2.0) + (2.0 * w) +
    //// h01)); cornersGeometryI.add(c32);
    // GeometryCorner c33 = new GeometryCorner("c33", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + w + l02, (d / 2.0) + (2.0 * w) + h01 + h02));
    //// cornersGeometryI.add(c33);
    // GeometryCorner c34 = new GeometryCorner("c34", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + (2.0 * w) + l02, (d / 2.0) + (2.0 * w) + h01 +
    //// h02)); cornersGeometryI.add(c34);
    // GeometryCorner c35 = new GeometryCorner("c35", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + (2.0 * w) + l02, (d / 2.0) + (3.0 * w) + h01 +
    //// h02)); cornersGeometryI.add(c35);
    // GeometryCorner c36 = new GeometryCorner("c36", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + w + l02, (d / 2.0) + (3.0 * w) + h01 + h02));
    //// cornersGeometryI.add(c36);
    // GeometryCorner c37 = new GeometryCorner("c37", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01, (d / 2.0) + (2.0 * w) + h01 + h02));
    //// cornersGeometryI.add(c37);
    // GeometryCorner c38 = new GeometryCorner("c38", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + w, (d / 2.0) + (2.0 * w) + h01 + h02));
    //// cornersGeometryI.add(c38);
    // GeometryCorner c39 = new GeometryCorner("c39", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + w, (d / 2.0) + (3.0 * w) + h01 + h02));
    //// cornersGeometryI.add(c39);
    //
    // GeometryCorner c40 = new GeometryCorner("c40", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + (2.0 * w) + l02 + l03, (d / 2.0) + (2.0 * w) +
    //// h01 + h02)); cornersGeometryI.add(c40);
    // GeometryCorner c41 = new GeometryCorner("c41", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + (2.0 * w) + l02 + l03, (d / 2.0) + (3.0 * w) +
    //// h01 + h02)); cornersGeometryI.add(c41);
    // GeometryCorner c42 = new GeometryCorner("c42", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + (3.0 * w) + l02 + l03, (d / 2.0) + (3.0 * w) +
    //// h01 + h02)); cornersGeometryI.add(c42);
    // GeometryCorner c43 = new GeometryCorner("c43", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + (2.0 * w) + l02 + l03, (d / 2.0) + (3.0 * w) +
    //// h01 + h02 + h03)); cornersGeometryI.add(c43);
    // GeometryCorner c44 = new GeometryCorner("c44", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + (3.0 * w) + l02 + l03, (d / 2.0) + (3.0 * w) +
    //// h01 + h02 + h03)); cornersGeometryI.add(c44);
    // GeometryCorner c45 = new GeometryCorner("c45", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + (3.0 * w) + l02 + l03, (d / 2.0) + (4.0 * w) +
    //// h01 + h02 + h03)); cornersGeometryI.add(c45);
    // GeometryCorner c46 = new GeometryCorner("c46", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + (2.0 * w) + l02 + l03, (d / 2.0) + (4.0 * w) +
    //// h01 + h02 + h03)); cornersGeometryI.add(c46);
    // GeometryCorner c47 = new GeometryCorner("c47", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + w + l02, (d / 2.0) + (3.0 * w) + h01 + h02 +
    //// h03)); cornersGeometryI.add(c47);
    // GeometryCorner c48 = new GeometryCorner("c48", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + (2.0 * w) + l02, (d / 2.0) + (3.0 * w) + h01 +
    //// h02 + h03)); cornersGeometryI.add(c48);
    // GeometryCorner c49 = new GeometryCorner("c49", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + (2.0 * w) + l02, (d / 2.0) + (4.0 * w) + h01 +
    //// h02 + h03)); cornersGeometryI.add(c49);
    //
    // GeometryCorner c50 = new GeometryCorner("c50", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + (3.0 * w) + l02 + l03 + l04, (d / 2.0) + (3.0
    //// * w) + h01 + h02 + h03)); cornersGeometryI.add(c50);
    // GeometryCorner c51 = new GeometryCorner("c51", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + (3.0 * w) + l02 + l03 + l04, (d / 2.0) + (4.0
    //// * w) + h01 + h02 + h03)); cornersGeometryI.add(c51);
    // GeometryCorner c52 = new GeometryCorner("c52", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + (4.0 * w) + l02 + l03 + l04, (d / 2.0) + (4.0
    //// * w) + h01 + h02 + h03)); cornersGeometryI.add(c52);
    // GeometryCorner c53 = new GeometryCorner("c53", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + (3.0 * w) + l02 + l03 + l04, (d / 2.0) + (4.0
    //// * w) + h01 + h02 + h03 + h04)); cornersGeometryI.add(c53);
    // GeometryCorner c54 = new GeometryCorner("c54", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + (4.0 * w) + l02 + l03 + l04, (d / 2.0) + (4.0
    //// * w) + h01 + h02 + h03 + h04)); cornersGeometryI.add(c54);
    // GeometryCorner c55 = new GeometryCorner("c55", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + (4.0 * w) + l02 + l03 + l04, (d / 2.0) + (5.0
    //// * w) + h01 + h02 + h03 + h04)); cornersGeometryI.add(c55);
    // GeometryCorner c56 = new GeometryCorner("c56", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + (3.0 * w) + l02 + l03 + l04, (d / 2.0) + (5.0
    //// * w) + h01 + h02 + h03 + h04)); cornersGeometryI.add(c56);
    // GeometryCorner c57 = new GeometryCorner("c57", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + (2.0 * w) + l02 + l03, (d / 2.0) + (4.0 * w) +
    //// h01 + h02 + h03 + h04)); cornersGeometryI.add(c57);
    // GeometryCorner c58 = new GeometryCorner("c58", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + (3.0 * w) + l02 + l03, (d / 2.0) + (4.0 * w) +
    //// h01 + h02 + h03 + h04)); cornersGeometryI.add(c58);
    // GeometryCorner c59 = new GeometryCorner("c59", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + (3.0 * w) + l02 + l03, (d / 2.0) + (5.0 * w) +
    //// h01 + h02 + h03 + h04)); cornersGeometryI.add(c59);
    //
    // GeometryCorner c60 = new GeometryCorner("c60", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + (4.0 * w) + l02 + l03 + l04 + l05, (d / 2.0) +
    //// (4.0 * w) + h01 + h02 + h03 + h04)); cornersGeometryI.add(c60);
    // GeometryCorner c61 = new GeometryCorner("c61", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + (4.0 * w) + l02 + l03 + l04 + l05, (d / 2.0) +
    //// (5.0 * w) + h01 + h02 + h03 + h04)); cornersGeometryI.add(c61);
    // GeometryCorner c62 = new GeometryCorner("c62", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + (5.0 * w) + l02 + l03 + l04 + l05, (d / 2.0) +
    //// (5.0 * w) + h01 + h02 + h03 + h04)); cornersGeometryI.add(c62);
    // GeometryCorner c63 = new GeometryCorner("c63", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + (4.0 * w) + l02 + l03 + l04 + l05, (d / 2.0) +
    //// (5.0 * w) + h01 + h02 + h03 + h04 + h05)); cornersGeometryI.add(c63);
    // GeometryCorner c64 = new GeometryCorner("c64", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + (5.0 * w) + l02 + l03 + l04 + l05, (d / 2.0) +
    //// (5.0 * w) + h01 + h02 + h03 + h04 + h05)); cornersGeometryI.add(c64);
    // GeometryCorner c65 = new GeometryCorner("c65", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + (5.0 * w) + l02 + l03 + l04 + l05, (d / 2.0) +
    //// (6.0 * w) + h01 + h02 + h03 + h04 + h05)); cornersGeometryI.add(c65);
    // GeometryCorner c66 = new GeometryCorner("c66", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + (4.0 * w) + l02 + l03 + l04 + l05, (d / 2.0) +
    //// (6.0 * w) + h01 + h02 + h03 + h04 + h05)); cornersGeometryI.add(c66);
    // GeometryCorner c67 = new GeometryCorner("c67", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + (3.0 * w) + l02 + l03 + l04, (d / 2.0) + (5.0
    //// * w) + h01 + h02 + h03 + h04 + h05)); cornersGeometryI.add(c67);
    // GeometryCorner c68 = new GeometryCorner("c68", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + (4.0 * w) + l02 + l03 + l04, (d / 2.0) + (5.0
    //// * w) + h01 + h02 + h03 + h04 + h05)); cornersGeometryI.add(c68);
    // GeometryCorner c69 = new GeometryCorner("c69", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + (4.0 * w) + l02 + l03 + l04, (d / 2.0) + (6.0
    //// * w) + h01 + h02 + h03 + h04 + h05)); cornersGeometryI.add(c69);
    //
    // GeometryCorner c70 = new GeometryCorner("c70", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + (5.0 * w) + l02 + l03 + l04 + l05 + l06, (d /
    //// 2.0) + (5.0 * w) + h01 + h02 + h03 + h04 + h05));
    //// cornersGeometryI.add(c70);
    // GeometryCorner c71 = new GeometryCorner("c71", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + (5.0 * w) + l02 + l03 + l04 + l05 + l06, (d /
    //// 2.0) + (6.0 * w) + h01 + h02 + h03 + h04 + h05));
    //// cornersGeometryI.add(c71);
    // GeometryCorner c72 = new GeometryCorner("c72", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + (6.0 * w) + l02 + l03 + l04 + l05 + l06, (d /
    //// 2.0) + (6.0 * w) + h01 + h02 + h03 + h04 + h05));
    //// cornersGeometryI.add(c72);
    // GeometryCorner c73 = new GeometryCorner("c73", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + (5.0 * w) + l02 + l03 + l04 + l05 + l06, (d /
    //// 2.0) + (6.0 * w) + h01 + h02 + h03 + h04 + h05 + h06));
    //// cornersGeometryI.add(c73);
    // GeometryCorner c74 = new GeometryCorner("c74", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + (6.0 * w) + l02 + l03 + l04 + l05 + l06, (d /
    //// 2.0) + (6.0 * w) + h01 + h02 + h03 + h04 + h05 + h06));
    //// cornersGeometryI.add(c74);
    // GeometryCorner c75 = new GeometryCorner("c75", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + (6.0 * w) + l02 + l03 + l04 + l05 + l06, (d /
    //// 2.0) + (7.0 * w) + h01 + h02 + h03 + h04 + h05 + h06));
    //// cornersGeometryI.add(c75);
    // GeometryCorner c76 = new GeometryCorner("c76", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + (5.0 * w) + l02 + l03 + l04 + l05 + l06, (d /
    //// 2.0) + (7.0 * w) + h01 + h02 + h03 + h04 + h05 + h06));
    //// cornersGeometryI.add(c76);
    // GeometryCorner c77 = new GeometryCorner("c77", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + (4.0 * w) + l02 + l03 + l04 + l05, (d / 2.0) +
    //// (6.0 * w) + h01 + h02 + h03 + h04 + h05 + h06));
    //// cornersGeometryI.add(c77);
    // GeometryCorner c78 = new GeometryCorner("c78", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + (5.0 * w) + l02 + l03 + l04 + l05, (d / 2.0) +
    //// (6.0 * w) + h01 + h02 + h03 + h04 + h05 + h06));
    //// cornersGeometryI.add(c78);
    // GeometryCorner c79 = new GeometryCorner("c79", new IPoint3d((9.0 * d /
    //// 4.0) + (w / 2.0) + l01 + (5.0 * w) + l02 + l03 + l04 + l05, (d / 2.0) +
    //// (7.0 * w) + h01 + h02 + h03 + h04 + h05 + h06));
    //// cornersGeometryI.add(c79);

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
    GeometryEdge edgeC12C13 = new GeometryLine("edgeC12C13", Mesh.BPV_FF, c12, c13, neL05, Shapes.LINEAR);
    edgesGeometryI.add(edgeC12C13);
    GeometryEdge edgeC13C14 = new GeometryLine("edgeC13C14", Mesh.BPV_FF, c13, c14, neLoad, Shapes.LINEAR);
    edgesGeometryI.add(edgeC13C14);
    GeometryEdge edgeC14C15 = new GeometryLine("edgeC14C15", Mesh.BPV_FF, c14, c15, neL07, Shapes.LINEAR);
    edgesGeometryI.add(edgeC14C15);
    GeometryEdge edgeC15C16 = new GeometryLine("edgeC15C16", Mesh.BPV_FF, c15, c16, neL02, Shapes.LINEAR);
    edgesGeometryI.add(edgeC15C16);
    GeometryEdge edgeC16C17 = new GeometryLine("edgeC16C17", Mesh.BPV_FF, c16, c17, neL01, Shapes.LINEAR);
    edgesGeometryI.add(edgeC16C17);
    GeometryEdge edgeC17C01 = new GeometryLine("edgeC17C01", Mesh.BPV_FF, c17, c01, neH, Shapes.LINEAR);
    edgesGeometryI.add(edgeC17C01);

    GeometryEdge edgeC06C18 = new GeometryLine("edgeC06C18", c06, c18, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC06C18);
    GeometryEdge edgeC18C19 = new GeometryLine("edgeC18C19", c18, c19, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC18C19);
    GeometryEdge edgeC19C05 = new GeometryLine("edgeC19C05", c19, c05, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC19C05);

    //// GeometryEdge edgeC06C18 = new GeometryLine("edgeC06C18", c06, c18,
    //// neCrackPath, Shapes.LINEAR); edgesGeometryI.add(edgeC06C18);
    //// GeometryEdge edgeC18C19 = new GeometryLine("edgeC18C19", c18, c19, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC18C19);
    //// GeometryEdge edgeC19C05 = new GeometryLine("edgeC19C05", c19, c05,
    //// neCrackPath, Shapes.LINEAR); edgesGeometryI.add(edgeC19C05);
    //// GeometryEdge edgeC06C20 = new GeometryLine("edgeC06C20", c06, c20,
    //// neInt, Shapes.LINEAR); edgesGeometryI.add(edgeC06C20);
    //// GeometryEdge edgeC20C21 = new GeometryLine("edgeC20C21", c20, c21,
    //// neCrackPath, Shapes.LINEAR); edgesGeometryI.add(edgeC20C21);
    //// GeometryEdge edgeC21C18 = new GeometryLine("edgeC21C18", c21, c18,
    //// neInt, Shapes.LINEAR); edgesGeometryI.add(edgeC21C18);
    //// GeometryEdge edgeC22C05 = new GeometryLine("edgeC22C05", c22, c05,
    //// neInt, Shapes.LINEAR); edgesGeometryI.add(edgeC22C05);
    //// GeometryEdge edgeC19C23 = new GeometryLine("edgeC19C23", c19, c23,
    //// neInt, Shapes.LINEAR); edgesGeometryI.add(edgeC19C23);
    //// GeometryEdge edgeC23C22 = new GeometryLine("edgeC23C22", c23, c22,
    //// neCrackPath, Shapes.LINEAR); edgesGeometryI.add(edgeC23C22);
    //
    // GeometryEdge edgeC06C18 = new GeometryLine("edgeC06C18", c06, c18, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC06C18);
    // GeometryEdge edgeC18C19 = new GeometryLine("edgeC18C19", c18, c19, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC18C19);
    // GeometryEdge edgeC19C05 = new GeometryLine("edgeC19C05", c19, c05, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC19C05);
    // GeometryEdge edgeC06C20 = new GeometryLine("edgeC06C20", c06, c20,
    //// neIntL1, Shapes.LINEAR); edgesGeometryI.add(edgeC06C20);
    // GeometryEdge edgeC20C21 = new GeometryLine("edgeC20C21", c20, c21, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC20C21);
    // GeometryEdge edgeC21C18 = new GeometryLine("edgeC21C18", c21, c18,
    //// neIntL1, Shapes.LINEAR); edgesGeometryI.add(edgeC21C18);
    // GeometryEdge edgeC18C28 = new GeometryLine("edgeC18C28", c18, c28,
    //// neIntH1, Shapes.LINEAR); edgesGeometryI.add(edgeC18C28);
    // GeometryEdge edgeC28C27 = new GeometryLine("edgeC28C27", c28, c27, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC28C27);
    // GeometryEdge edgeC27C19 = new GeometryLine("edgeC27C19", c27, c19,
    //// neIntH1, Shapes.LINEAR); edgesGeometryI.add(edgeC27C19);
    // GeometryEdge edgeC21C23 = new GeometryLine("edgeC21C23", c21, c23,
    //// neIntH1, Shapes.LINEAR); edgesGeometryI.add(edgeC21C23);
    // GeometryEdge edgeC23C28 = new GeometryLine("edgeC23C28", c23, c28,
    //// neIntL1, Shapes.LINEAR); edgesGeometryI.add(edgeC23C28);
    // GeometryEdge edgeC21C22 = new GeometryLine("edgeC21C22", c21, c22, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC21C22);
    // GeometryEdge edgeC22C24 = new GeometryLine("edgeC22C24", c22, c24,
    //// neIntH1, Shapes.LINEAR); edgesGeometryI.add(edgeC22C24);
    // GeometryEdge edgeC24C23 = new GeometryLine("edgeC24C23", c24, c23, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC24C23);
    // GeometryEdge edgeC23C26 = new GeometryLine("edgeC23C26", c23, c26, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC23C26);
    // GeometryEdge edgeC26C29 = new GeometryLine("edgeC26C29", c26, c29,
    //// neIntL1, Shapes.LINEAR); edgesGeometryI.add(edgeC26C29);
    // GeometryEdge edgeC29C28 = new GeometryLine("edgeC29C28", c29, c28, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC29C28);
    // GeometryEdge edgeC24C25 = new GeometryLine("edgeC24C25", c24, c25, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC24C25);
    // GeometryEdge edgeC25C26 = new GeometryLine("edgeC25C26", c25, c26, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC25C26);
    //
    // GeometryEdge edgeC24C30 = new GeometryLine("edgeC24C30", c24, c30,
    //// neIntL2, Shapes.LINEAR); edgesGeometryI.add(edgeC24C30);
    // GeometryEdge edgeC30C31 = new GeometryLine("edgeC30C31", c30, c31, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC30C31);
    // GeometryEdge edgeC31C25 = new GeometryLine("edgeC31C25", c31, c25,
    //// neIntL2, Shapes.LINEAR); edgesGeometryI.add(edgeC31C25);
    // GeometryEdge edgeC25C38 = new GeometryLine("edgeC25C38", c25, c38,
    //// neIntH2, Shapes.LINEAR); edgesGeometryI.add(edgeC25C38);
    // GeometryEdge edgeC38C37 = new GeometryLine("edgeC38C37", c38, c37, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC38C37);
    // GeometryEdge edgeC37C26 = new GeometryLine("edgeC37C26", c37, c26,
    //// neIntH2, Shapes.LINEAR); edgesGeometryI.add(edgeC37C26);
    // GeometryEdge edgeC31C33 = new GeometryLine("edgeC31C33", c31, c33,
    //// neIntH2, Shapes.LINEAR); edgesGeometryI.add(edgeC31C33);
    // GeometryEdge edgeC33C38 = new GeometryLine("edgeC33C38", c33, c38,
    //// neIntL2, Shapes.LINEAR); edgesGeometryI.add(edgeC33C38);
    // GeometryEdge edgeC31C32 = new GeometryLine("edgeC31C32", c31, c32, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC31C32);
    // GeometryEdge edgeC32C34 = new GeometryLine("edgeC32C34", c32, c34,
    //// neIntH2, Shapes.LINEAR); edgesGeometryI.add(edgeC32C34);
    // GeometryEdge edgeC34C33 = new GeometryLine("edgeC34C33", c34, c33, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC34C33);
    // GeometryEdge edgeC33C36 = new GeometryLine("edgeC33C36", c33, c36, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC33C36);
    // GeometryEdge edgeC36C39 = new GeometryLine("edgeC36C39", c36, c39,
    //// neIntL2, Shapes.LINEAR); edgesGeometryI.add(edgeC36C39);
    // GeometryEdge edgeC39C38 = new GeometryLine("edgeC39C38", c39, c38, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC39C38);
    // GeometryEdge edgeC34C35 = new GeometryLine("edgeC34C35", c34, c35, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC34C35);
    // GeometryEdge edgeC35C36 = new GeometryLine("edgeC35C36", c35, c36, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC35C36);
    //
    // GeometryEdge edgeC34C40 = new GeometryLine("edgeC34C40", c34, c40,
    //// neIntL3, Shapes.LINEAR); edgesGeometryI.add(edgeC34C40);
    // GeometryEdge edgeC40C41 = new GeometryLine("edgeC40C41", c40, c41, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC40C41);
    // GeometryEdge edgeC41C35 = new GeometryLine("edgeC41C35", c41, c35,
    //// neIntL3, Shapes.LINEAR); edgesGeometryI.add(edgeC41C35);
    // GeometryEdge edgeC35C48 = new GeometryLine("edgeC35C48", c35, c48,
    //// neIntH3, Shapes.LINEAR); edgesGeometryI.add(edgeC35C48);
    // GeometryEdge edgeC48C47 = new GeometryLine("edgeC48C47", c48, c47, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC48C47);
    // GeometryEdge edgeC47C36 = new GeometryLine("edgeC47C36", c47, c36,
    //// neIntH3, Shapes.LINEAR); edgesGeometryI.add(edgeC47C36);
    // GeometryEdge edgeC41C43 = new GeometryLine("edgeC41C43", c41, c43,
    //// neIntH3, Shapes.LINEAR); edgesGeometryI.add(edgeC41C43);
    // GeometryEdge edgeC43C48 = new GeometryLine("edgeC43C48", c43, c48,
    //// neIntL3, Shapes.LINEAR); edgesGeometryI.add(edgeC43C48);
    // GeometryEdge edgeC41C42 = new GeometryLine("edgeC41C42", c41, c42, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC41C42);
    // GeometryEdge edgeC42C44 = new GeometryLine("edgeC42C44", c42, c44,
    //// neIntH3, Shapes.LINEAR); edgesGeometryI.add(edgeC42C44);
    // GeometryEdge edgeC44C43 = new GeometryLine("edgeC44C43", c44, c43, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC44C43);
    // GeometryEdge edgeC43C46 = new GeometryLine("edgeC43C46", c43, c46, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC43C46);
    // GeometryEdge edgeC46C49 = new GeometryLine("edgeC46C49", c46, c49,
    //// neIntL3, Shapes.LINEAR); edgesGeometryI.add(edgeC46C49);
    // GeometryEdge edgeC49C48 = new GeometryLine("edgeC49C48", c49, c48, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC49C48);
    // GeometryEdge edgeC44C45 = new GeometryLine("edgeC44C45", c44, c45, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC44C45);
    // GeometryEdge edgeC45C46 = new GeometryLine("edgeC45C46", c45, c46, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC45C46);
    //
    // GeometryEdge edgeC44C50 = new GeometryLine("edgeC44C50", c44, c50,
    //// neIntL4, Shapes.LINEAR); edgesGeometryI.add(edgeC44C50);
    // GeometryEdge edgeC50C51 = new GeometryLine("edgeC50C51", c50, c51, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC50C51);
    // GeometryEdge edgeC51C45 = new GeometryLine("edgeC51C45", c51, c45,
    //// neIntL4, Shapes.LINEAR); edgesGeometryI.add(edgeC51C45);
    // GeometryEdge edgeC45C58 = new GeometryLine("edgeC45C58", c45, c58,
    //// neIntH4, Shapes.LINEAR); edgesGeometryI.add(edgeC45C58);
    // GeometryEdge edgeC58C57 = new GeometryLine("edgeC58C57", c58, c57, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC58C57);
    // GeometryEdge edgeC57C46 = new GeometryLine("edgeC57C46", c57, c46,
    //// neIntH4, Shapes.LINEAR); edgesGeometryI.add(edgeC57C46);
    // GeometryEdge edgeC51C53 = new GeometryLine("edgeC51C53", c51, c53,
    //// neIntH4, Shapes.LINEAR); edgesGeometryI.add(edgeC51C53);
    // GeometryEdge edgeC53C58 = new GeometryLine("edgeC53C58", c53, c58,
    //// neIntL4, Shapes.LINEAR); edgesGeometryI.add(edgeC53C58);
    // GeometryEdge edgeC51C52 = new GeometryLine("edgeC51C52", c51, c52, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC51C52);
    // GeometryEdge edgeC52C54 = new GeometryLine("edgeC52C54", c52, c54,
    //// neIntH4, Shapes.LINEAR); edgesGeometryI.add(edgeC52C54);
    // GeometryEdge edgeC54C53 = new GeometryLine("edgeC54C53", c54, c53, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC54C53);
    // GeometryEdge edgeC53C56 = new GeometryLine("edgeC53C56", c53, c56, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC53C56);
    // GeometryEdge edgeC56C59 = new GeometryLine("edgeC56C59", c56, c59,
    //// neIntL4, Shapes.LINEAR); edgesGeometryI.add(edgeC56C59);
    // GeometryEdge edgeC59C58 = new GeometryLine("edgeC59C58", c59, c58, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC59C58);
    // GeometryEdge edgeC54C55 = new GeometryLine("edgeC54C55", c54, c55, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC54C55);
    // GeometryEdge edgeC55C56 = new GeometryLine("edgeC55C56", c55, c56, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC55C56);
    //
    // GeometryEdge edgeC54C60 = new GeometryLine("edgeC54C60", c54, c60,
    //// neIntL5, Shapes.LINEAR); edgesGeometryI.add(edgeC54C60);
    // GeometryEdge edgeC60C61 = new GeometryLine("edgeC60C61", c60, c61, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC60C61);
    // GeometryEdge edgeC61C55 = new GeometryLine("edgeC61C55", c61, c55,
    //// neIntL5, Shapes.LINEAR); edgesGeometryI.add(edgeC61C55);
    // GeometryEdge edgeC55C68 = new GeometryLine("edgeC55C68", c55, c68,
    //// neIntH5, Shapes.LINEAR); edgesGeometryI.add(edgeC55C68);
    // GeometryEdge edgeC68C67 = new GeometryLine("edgeC68C67", c68, c67, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC68C67);
    // GeometryEdge edgeC67C56 = new GeometryLine("edgeC67C56", c67, c56,
    //// neIntH5, Shapes.LINEAR); edgesGeometryI.add(edgeC67C56);
    // GeometryEdge edgeC61C63 = new GeometryLine("edgeC61C63", c61, c63,
    //// neIntH5, Shapes.LINEAR); edgesGeometryI.add(edgeC61C63);
    // GeometryEdge edgeC63C68 = new GeometryLine("edgeC63C68", c63, c68,
    //// neIntL5, Shapes.LINEAR); edgesGeometryI.add(edgeC63C68);
    // GeometryEdge edgeC61C62 = new GeometryLine("edgeC61C62", c61, c62, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC61C62);
    // GeometryEdge edgeC62C64 = new GeometryLine("edgeC62C64", c62, c64,
    //// neIntH5, Shapes.LINEAR); edgesGeometryI.add(edgeC62C64);
    // GeometryEdge edgeC64C63 = new GeometryLine("edgeC64C63", c64, c63, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC64C63);
    // GeometryEdge edgeC63C66 = new GeometryLine("edgeC63C66", c63, c66, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC63C66);
    // GeometryEdge edgeC66C69 = new GeometryLine("edgeC66C69", c66, c69,
    //// neIntL5, Shapes.LINEAR); edgesGeometryI.add(edgeC66C69);
    // GeometryEdge edgeC69C68 = new GeometryLine("edgeC69C68", c69, c68, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC69C68);
    // GeometryEdge edgeC64C65 = new GeometryLine("edgeC64C65", c64, c65, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC64C65);
    // GeometryEdge edgeC65C66 = new GeometryLine("edgeC65C66", c65, c66, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC65C66);
    //
    // GeometryEdge edgeC64C70 = new GeometryLine("edgeC64C70", c64, c70,
    //// neIntL6, Shapes.LINEAR); edgesGeometryI.add(edgeC64C70);
    // GeometryEdge edgeC70C71 = new GeometryLine("edgeC70C71", c70, c71, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC70C71);
    // GeometryEdge edgeC71C65 = new GeometryLine("edgeC71C65", c71, c65,
    //// neIntL6, Shapes.LINEAR); edgesGeometryI.add(edgeC71C65);
    // GeometryEdge edgeC65C78 = new GeometryLine("edgeC65C78", c65, c78,
    //// neIntH6, Shapes.LINEAR); edgesGeometryI.add(edgeC65C78);
    // GeometryEdge edgeC78C77 = new GeometryLine("edgeC78C77", c78, c77, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC78C77);
    // GeometryEdge edgeC77C66 = new GeometryLine("edgeC77C66", c77, c66,
    //// neIntH6, Shapes.LINEAR); edgesGeometryI.add(edgeC77C66);
    // GeometryEdge edgeC71C73 = new GeometryLine("edgeC71C73", c71, c73,
    //// neIntH6, Shapes.LINEAR); edgesGeometryI.add(edgeC71C73);
    // GeometryEdge edgeC73C78 = new GeometryLine("edgeC73C78", c73, c78,
    //// neIntL6, Shapes.LINEAR); edgesGeometryI.add(edgeC73C78);
    // GeometryEdge edgeC71C72 = new GeometryLine("edgeC71C72", c71, c72, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC71C72);
    // GeometryEdge edgeC72C74 = new GeometryLine("edgeC72C74", c72, c74,
    //// neIntH6, Shapes.LINEAR); edgesGeometryI.add(edgeC72C74);
    // GeometryEdge edgeC74C73 = new GeometryLine("edgeC74C73", c74, c73, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC74C73);
    // GeometryEdge edgeC73C76 = new GeometryLine("edgeC73C76", c73, c76, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC73C76);
    // GeometryEdge edgeC76C79 = new GeometryLine("edgeC76C79", c76, c79,
    //// neIntL6, Shapes.LINEAR); edgesGeometryI.add(edgeC76C79);
    // GeometryEdge edgeC79C78 = new GeometryLine("edgeC79C78", c79, c78, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC79C78);
    // GeometryEdge edgeC74C75 = new GeometryLine("edgeC74C75", c74, c75, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC74C75);
    // GeometryEdge edgeC75C76 = new GeometryLine("edgeC75C76", c75, c76, neW,
    //// Shapes.LINEAR); edgesGeometryI.add(edgeC75C76);

    // Instantiating geometry surfaces:

    ArrayList<GeometrySurface> surfacesGeometryI = new ArrayList<GeometrySurface>();

    GeometrySurface sA1 = new GeometrySurface("sA1", edgeC05C06, edgeC06C18, edgeC18C19, edgeC19C05, +1, +1, +1, +1);
    surfacesGeometryI.add(sA1);

    //// GeometrySurface sA = new GeometrySurface("sA", edgeC05C06, edgeC06C18,
    //// edgeC18C19, edgeC19C05, +1, +1, +1, +1); surfacesGeometryI.add(sA);
    //// GeometrySurface sB = new GeometrySurface("sB", edgeC06C20, edgeC20C21,
    //// edgeC21C18, edgeC06C18, +1, +1, +1, -1); surfacesGeometryI.add(sB);
    //// GeometrySurface sC = new GeometrySurface("sC", edgeC22C05, edgeC19C05,
    //// edgeC19C23, edgeC23C22, +1, -1, +1, +1); surfacesGeometryI.add(sC);
    //
    // GeometrySurface sA1 = new GeometrySurface("sA1", edgeC05C06, edgeC06C18,
    //// edgeC18C19, edgeC19C05, +1, +1, +1, +1); surfacesGeometryI.add(sA1);
    // GeometrySurface sA2 = new GeometrySurface("sA2", edgeC06C20, edgeC20C21,
    //// edgeC21C18, edgeC06C18, +1, +1, +1, -1); surfacesGeometryI.add(sA2);
    // GeometrySurface sA3 = new GeometrySurface("sA3", edgeC21C18, edgeC21C23,
    //// edgeC23C28, edgeC18C28, -1, +1, +1, -1); surfacesGeometryI.add(sA3);
    // GeometrySurface sA4 = new GeometrySurface("sA4", edgeC23C28, edgeC23C26,
    //// edgeC26C29, edgeC29C28, -1, +1, +1, +1); surfacesGeometryI.add(sA4);
    // GeometrySurface sA5 = new GeometrySurface("sA5", edgeC24C23, edgeC24C25,
    //// edgeC25C26, edgeC23C26, -1, +1, +1, -1); surfacesGeometryI.add(sA5);
    //
    // GeometrySurface sB1 = new GeometrySurface("sB1", edgeC25C26, edgeC25C38,
    //// edgeC38C37, edgeC37C26, -1, +1, +1, +1); surfacesGeometryI.add(sB1);
    // GeometrySurface sB2 = new GeometrySurface("sB2", edgeC31C25, edgeC31C33,
    //// edgeC33C38, edgeC25C38, -1, +1, +1, -1); surfacesGeometryI.add(sB2);
    // GeometrySurface sB3 = new GeometrySurface("sB3", edgeC31C32, edgeC32C34,
    //// edgeC34C33, edgeC31C33, +1, +1, +1, -1); surfacesGeometryI.add(sB3);
    // GeometrySurface sB4 = new GeometrySurface("sB4", edgeC34C33, edgeC34C35,
    //// edgeC35C36, edgeC33C36, -1, +1, +1, -1); surfacesGeometryI.add(sB4);
    //
    // GeometrySurface sC1 = new GeometrySurface("sC1", edgeC34C40, edgeC40C41,
    //// edgeC41C35, edgeC34C35, +1, +1, +1, -1); surfacesGeometryI.add(sC1);
    // GeometrySurface sC2 = new GeometrySurface("sC2", edgeC41C35, edgeC41C43,
    //// edgeC43C48, edgeC35C48, -1, +1, +1, -1); surfacesGeometryI.add(sC2);
    // GeometrySurface sC3 = new GeometrySurface("sC3", edgeC41C42, edgeC42C44,
    //// edgeC44C43, edgeC41C43, +1, +1, +1, -1); surfacesGeometryI.add(sC3);
    // GeometrySurface sC4 = new GeometrySurface("sC4", edgeC44C43, edgeC44C45,
    //// edgeC45C46, edgeC43C46, -1, +1, +1, -1); surfacesGeometryI.add(sC4);
    //
    // GeometrySurface sD1 = new GeometrySurface("sD1", edgeC44C50, edgeC50C51,
    //// edgeC51C45, edgeC44C45, +1, +1, +1, -1); surfacesGeometryI.add(sD1);
    // GeometrySurface sD2 = new GeometrySurface("sD2", edgeC51C45, edgeC51C53,
    //// edgeC53C58, edgeC45C58, -1, +1, +1, -1); surfacesGeometryI.add(sD2);
    // GeometrySurface sD3 = new GeometrySurface("sD3", edgeC51C52, edgeC52C54,
    //// edgeC54C53, edgeC51C53, +1, +1, +1, -1); surfacesGeometryI.add(sD3);
    // GeometrySurface sD4 = new GeometrySurface("sD4", edgeC54C53, edgeC54C55,
    //// edgeC55C56, edgeC53C56, -1, +1, +1, -1); surfacesGeometryI.add(sD4);
    //
    // GeometrySurface sE1 = new GeometrySurface("sE1", edgeC54C60, edgeC60C61,
    //// edgeC61C55, edgeC54C55, +1, +1, +1, -1); surfacesGeometryI.add(sE1);
    // GeometrySurface sE2 = new GeometrySurface("sE2", edgeC61C55, edgeC61C63,
    //// edgeC63C68, edgeC55C68, -1, +1, +1, -1); surfacesGeometryI.add(sE2);
    // GeometrySurface sE3 = new GeometrySurface("sE3", edgeC61C62, edgeC62C64,
    //// edgeC64C63, edgeC61C63, +1, +1, +1, -1); surfacesGeometryI.add(sE3);
    // GeometrySurface sE4 = new GeometrySurface("sE4", edgeC64C63, edgeC64C65,
    //// edgeC65C66, edgeC63C66, -1, +1, +1, -1); surfacesGeometryI.add(sE4);
    //
    // GeometrySurface sF1 = new GeometrySurface("sF1", edgeC64C70, edgeC70C71,
    //// edgeC71C65, edgeC64C65, +1, +1, +1, -1); surfacesGeometryI.add(sF1);
    // GeometrySurface sF2 = new GeometrySurface("sF2", edgeC71C65, edgeC71C73,
    //// edgeC73C78, edgeC65C78, -1, +1, +1, -1); surfacesGeometryI.add(sF2);
    // GeometrySurface sF3 = new GeometrySurface("sF3", edgeC65C66, edgeC65C78,
    //// edgeC78C77, edgeC77C66, -1, +1, +1, +1); surfacesGeometryI.add(sF3);
    //// GeometrySurface sF4 = new GeometrySurface("sF4", edgeC64C63,
    //// edgeC64C65, edgeC65C66, edgeC63C66, -1, +1, +1, -1);
    //// surfacesGeometryI.add(sF4);

    // Instantiating geometry to mesh:

    BemMesh toMeshI = new BemMesh2D(model, discretizationFactor, cornersGeometryI, edgesGeometryI, surfacesGeometryI);
    bemMesh.add(toMeshI);

  }

  @Override
  public void setParticularBoundaryConditions(ArrayList<BemMesh> mesh) {

    BemModel model = mesh.get(0).getModel();
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d((7.0 * d / 4.0), 0.0), Mesh.BPV_FT);
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d((d / 4.0), d), Mesh.BPV_FT);
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d((17.0 * d / 4.0), 0.0), Mesh.BPV_TT);

  }

  @Override
  public void setUpLoadings(ArrayList<BemMesh> mesh) {

    BemModel model = mesh.get(0).getModel();

    double q = p / (loadSize * t);

    double[] dLoad = new double[] { 0.0, -1.0 * q };

    BEMLoadings.applyConstantLoad(dLoad, Geometry.getGeometryEdge("edgeC13C14", mesh.get(0).getEdgesGeometry()), model);

  }

  @Override
  public void activateParticularCells(BemModel model) {

    double tol = (w / neW) * 0.00001;

    double x1 = (9.0 * d / 4.0) - (w / (2.0 * neW)) - tol;
    double x2 = (9.0 * d / 4.0) + (w / (2.0 * neW)) + tol;
    double y1 = (d / 2.0) - tol;
    double y2 = (d / 2.0) + tol;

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

    model.setLabel(model.getLabel() + "_" + "D" + (int) d);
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
      // double[] notchParam = new double[] {0.01 * (ft / Math.sqrt(dE)), 0.0,
      // gf};
      // MaterialSelector.setExponentialForCSDASimoJu(model, 1, dE, dNu,
      // notchParam);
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
      double loadFactor = 40.0;
      IterativeStrategySelector.setUplIterativeStrategy(loadFactor, solution);
      return true;
    }
    if (Solver.getIterativeStrategy().equals(IterativeStrategySelector.STRAIN_CONTROL)) {
      double strainTotalFactor = 0.001;
      String nodeControl = "NE216";
      IVector mC = new IVector(new double[] { 1.0, 0.0, 0.0 });
      IterativeStrategySelector.setUpStrainControlIterativeStrategy(strainTotalFactor, nodeControl, mC, solution);
      return true;
    }
    return false;

  }

}
