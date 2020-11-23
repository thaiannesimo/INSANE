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

/**  */

public class BEM_CSDA_ex01 extends BemModelInstance {

  private static double dE = 31000.0;
  private static double dNu = 0.2;

  private static double ft = 3.0;
  private static double gf = 0.05;

  private static Double l = 60.0;
  private static Double h = 120.0;
  private static double w = 2.0;
  private static double a = 10.0;
  private static double d = 15.0;
  private static double b = 3.0 * w;
  private static double t = 10.0;
  private static double def = 2.0;

  private static int factorDiscrHorEdges = 2;
  private static int factorDiscrVerEdges = 6;

  private static double q = 1000.0;

  private static Double[] dispCtrlParameters = new Double[] { 2., 2., 0.04 };

  private static double[] matVonParams0 = new double[] { 1e10, -0.10 * dE };

  // ---------------------------------------------------------------------------------------------------------------
  // ---------------------------------------------------------------------------------------------------------------
  // ---------------------------------------------------------------------------------------------------------------

  @Override
  public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh, Integer discretizationFactor) {

    // Instantiating geometry corners:

    ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();

    GeometryCorner cA = new GeometryCorner("cA", Mesh.BPV_TT, new IPoint3d(0.0, -0.5 * h)); cornersGeometryI.add(cA);
    GeometryCorner cB = new GeometryCorner("cB", Mesh.BPV_TF, new IPoint3d(0.0, +0.5 * h)); cornersGeometryI.add(cB);

    GeometryCorner c01 = new GeometryCorner("c01", Mesh.BPV_TT, new IPoint3d(-0.5 * l, -0.5 * h)); cornersGeometryI.add(c01);
    GeometryCorner c02 = new GeometryCorner("c02", Mesh.BPV_TT, new IPoint3d(+0.5 * l, -0.5 * h)); cornersGeometryI.add(c02);
    GeometryCorner c03 = new GeometryCorner("c03", Mesh.BPV_FF, new IPoint3d(+0.5 * l, -0.5 * (d + w) - b)); cornersGeometryI.add(c03);
    GeometryCorner c04 = new GeometryCorner("c04", Mesh.BPV_FF, new IPoint3d(+0.5 * l, -0.5 * (d + w))); cornersGeometryI.add(c04);
    GeometryCorner c05 = new GeometryCorner("c05", Mesh.BPV_FF, new IPoint3d(+0.5 * l, -0.5 * (d - w))); cornersGeometryI.add(c05);
    GeometryCorner c06 = new GeometryCorner("c06", Mesh.BPV_FF, new IPoint3d(+0.5 * l, +0.5 * (d - w))); cornersGeometryI.add(c06);
    GeometryCorner c07 = new GeometryCorner("c07", Mesh.BPV_FF, new IPoint3d(+0.5 * l - a, +0.5 * (d - w))); cornersGeometryI.add(c07);
    GeometryCorner c08 = new GeometryCorner("c08", Mesh.BPV_FF, new IPoint3d(+0.5 * l - a, +0.5 * (d + w))); cornersGeometryI.add(c08);
    GeometryCorner c09 = new GeometryCorner("c09", Mesh.BPV_FF, new IPoint3d(+0.5 * l, +0.5 * (d + w))); cornersGeometryI.add(c09);
    GeometryCorner c10 = new GeometryCorner("c10", Mesh.BPV_FF, new IPoint3d(+0.5 * l, +0.5 * (d + w) + b)); cornersGeometryI.add(c10);
    GeometryCorner c11 = new GeometryCorner("c11", Mesh.BPV_TF, new IPoint3d(+0.5 * l, +0.5 * h)); cornersGeometryI.add(c11);
    GeometryCorner c12 = new GeometryCorner("c12", Mesh.BPV_TF, new IPoint3d(-0.5 * l, +0.5 * h)); cornersGeometryI.add(c12);
    GeometryCorner c13 = new GeometryCorner("c13", Mesh.BPV_FF, new IPoint3d(-0.5 * l, +0.5 * (d + w) + b)); cornersGeometryI.add(c13);
    GeometryCorner c14 = new GeometryCorner("c14", Mesh.BPV_FF, new IPoint3d(-0.5 * l, +0.5 * (d + w))); cornersGeometryI.add(c14);
    GeometryCorner c15 = new GeometryCorner("c15", Mesh.BPV_FF, new IPoint3d(-0.5 * l, +0.5 * (d - w))); cornersGeometryI.add(c15);
    GeometryCorner c16 = new GeometryCorner("c16", Mesh.BPV_FF, new IPoint3d(-0.5 * l, -0.5 * (d - w))); cornersGeometryI.add(c16);
    GeometryCorner c17 = new GeometryCorner("c17", Mesh.BPV_FF, new IPoint3d(-0.5 * l + a, -0.5 * (d - w))); cornersGeometryI.add(c17);
    GeometryCorner c18 = new GeometryCorner("c18", Mesh.BPV_FF, new IPoint3d(-0.5 * l + a, -0.5 * (d + w))); cornersGeometryI.add(c18);
    GeometryCorner c19 = new GeometryCorner("c19", Mesh.BPV_FF, new IPoint3d(-0.5 * l, -0.5 * (d + w))); cornersGeometryI.add(c19);
    GeometryCorner c20 = new GeometryCorner("c20", Mesh.BPV_FF, new IPoint3d(-0.5 * l, -0.5 * (d + w) - b)); cornersGeometryI.add(c20);

    GeometryCorner c21 = new GeometryCorner("c21", new IPoint3d(-0.5 * l + a, -0.5 * (d + w) - b)); cornersGeometryI.add(c21);
    GeometryCorner c22 = new GeometryCorner("c22", new IPoint3d(+0.5 * l - a, -0.5 * (d + w) - b)); cornersGeometryI.add(c22);
    GeometryCorner c23 = new GeometryCorner("c23", new IPoint3d(+0.5 * l - a, -0.5 * (d + w))); cornersGeometryI.add(c23);
    GeometryCorner c24 = new GeometryCorner("c24", new IPoint3d(+0.5 * l - a, -0.5 * (d - w))); cornersGeometryI.add(c24);
    GeometryCorner c25 = new GeometryCorner("c25", new IPoint3d(-0.5 * l + a, +0.5 * (d - w))); cornersGeometryI.add(c25);
    GeometryCorner c26 = new GeometryCorner("c26", new IPoint3d(-0.5 * l + a, +0.5 * (d + w))); cornersGeometryI.add(c26);
    GeometryCorner c27 = new GeometryCorner("c27", new IPoint3d(-0.5 * l + a, +0.5 * (d + w) + b)); cornersGeometryI.add(c27);
    GeometryCorner c28 = new GeometryCorner("c28", new IPoint3d(+0.5 * l - a, +0.5 * (d + w) + b)); cornersGeometryI.add(c28);

    // Instantiating geometry edges:

    ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();

    GeometryEdge edgeC01CA = new GeometryLine("edgeC01CA", Mesh.BPV_TT, c01, cA, factorDiscrHorEdges, Shapes.LINEAR); edgesGeometryI.add(edgeC01CA);
    GeometryEdge edgeCAC02 = new GeometryLine("edgeCAC02", Mesh.BPV_TT, cA, c02, factorDiscrHorEdges, Shapes.LINEAR); edgesGeometryI.add(edgeCAC02);
    GeometryEdge edgeC02C03 = new GeometryLine("edgeC02C03", Mesh.BPV_FF, c02, c03, factorDiscrVerEdges, Shapes.LINEAR); edgesGeometryI.add(edgeC02C03);
    GeometryEdge edgeC03C04 = new GeometryLine("edgeC03C04", Mesh.BPV_FF, c03, c04, (int) (b / w), Shapes.LINEAR); edgesGeometryI.add(edgeC03C04);
    GeometryEdge edgeC04C05 = new GeometryLine("edgeC04C05", Mesh.BPV_FF, c04, c05, 1, Shapes.LINEAR); edgesGeometryI.add(edgeC04C05);
    GeometryEdge edgeC05C06 = new GeometryLine("edgeC05C06", Mesh.BPV_FF, c05, c06, (int) ((d - w) / w), Shapes.LINEAR); edgesGeometryI.add(edgeC05C06);
    GeometryEdge edgeC06C07 = new GeometryLine("edgeC06C07", Mesh.BPV_FF, c06, c07, (int) (def * a / w), Shapes.LINEAR); edgesGeometryI.add(edgeC06C07);
    GeometryEdge edgeC07C08 = new GeometryLine("edgeC07C08", Mesh.BPV_FF, c07, c08, 1, Shapes.LINEAR); edgesGeometryI.add(edgeC07C08);
    GeometryEdge edgeC08C09 = new GeometryLine("edgeC08C09", Mesh.BPV_FF, c08, c09, (int) (def * a / w), Shapes.LINEAR); edgesGeometryI.add(edgeC08C09);
    GeometryEdge edgeC09C10 = new GeometryLine("edgeC09C10", Mesh.BPV_FF, c09, c10, (int) (b / w), Shapes.LINEAR); edgesGeometryI.add(edgeC09C10);
    GeometryEdge edgeC10C11 = new GeometryLine("edgeC10C11", Mesh.BPV_FF, c10, c11, factorDiscrVerEdges, Shapes.LINEAR); edgesGeometryI.add(edgeC10C11);
    GeometryEdge edgeC11CB = new GeometryLine("edgeC11CB", Mesh.BPV_TF, c11, cB, factorDiscrHorEdges, Shapes.LINEAR); edgesGeometryI.add(edgeC11CB);
    GeometryEdge edgeCBC12 = new GeometryLine("edgeCBC12", Mesh.BPV_TF, cB, c12, factorDiscrHorEdges, Shapes.LINEAR); edgesGeometryI.add(edgeCBC12);
    GeometryEdge edgeC12C13 = new GeometryLine("edgeC12C13", Mesh.BPV_FF, c12, c13, factorDiscrVerEdges, Shapes.LINEAR); edgesGeometryI.add(edgeC12C13);
    GeometryEdge edgeC13C14 = new GeometryLine("edgeC13C14", Mesh.BPV_FF, c13, c14, (int) (b / w), Shapes.LINEAR); edgesGeometryI.add(edgeC13C14);
    GeometryEdge edgeC14C15 = new GeometryLine("edgeC14C15", Mesh.BPV_FF, c14, c15, 1, Shapes.LINEAR); edgesGeometryI.add(edgeC14C15);
    GeometryEdge edgeC15C16 = new GeometryLine("edgeC15C16", Mesh.BPV_FF, c15, c16, (int) ((d - w) / w), Shapes.LINEAR); edgesGeometryI.add(edgeC15C16);
    GeometryEdge edgeC16C17 = new GeometryLine("edgeC16C17", Mesh.BPV_FF, c16, c17, (int) (def * a / w), Shapes.LINEAR); edgesGeometryI.add(edgeC16C17);
    GeometryEdge edgeC17C18 = new GeometryLine("edgeC17C18", Mesh.BPV_FF, c17, c18, 1, Shapes.LINEAR); edgesGeometryI.add(edgeC17C18);
    GeometryEdge edgeC18C19 = new GeometryLine("edgeC18C19", Mesh.BPV_FF, c18, c19, (int) (def * a / w), Shapes.LINEAR); edgesGeometryI.add(edgeC18C19);
    GeometryEdge edgeC19C20 = new GeometryLine("edgeC19C20", Mesh.BPV_FF, c19, c20, (int) (b / w), Shapes.LINEAR); edgesGeometryI.add(edgeC19C20);
    GeometryEdge edgeC20C01 = new GeometryLine("edgeC20C01", Mesh.BPV_FF, c20, c01, factorDiscrVerEdges, Shapes.LINEAR); edgesGeometryI.add(edgeC20C01);

    GeometryEdge edgeC20C21 = new GeometryLine("edgeC20C21", c20, c21, (int) (def * a / w), Shapes.LINEAR); edgesGeometryI.add(edgeC20C21);
    GeometryEdge edgeC22C03 = new GeometryLine("edgeC22C03", c22, c03, (int) (def * a / w), Shapes.LINEAR); edgesGeometryI.add(edgeC22C03);
    GeometryEdge edgeC23C04 = new GeometryLine("edgeC23C04", c23, c04, (int) (def * a / w), Shapes.LINEAR); edgesGeometryI.add(edgeC23C04);
    GeometryEdge edgeC24C05 = new GeometryLine("edgeC24C05", c24, c05, (int) (def * a / w), Shapes.LINEAR); edgesGeometryI.add(edgeC24C05);
    GeometryEdge edgeC15C25 = new GeometryLine("edgeC15C25", c15, c25, (int) (def * a / w), Shapes.LINEAR); edgesGeometryI.add(edgeC15C25);
    GeometryEdge edgeC14C26 = new GeometryLine("edgeC14C26", c14, c26, (int) (def * a / w), Shapes.LINEAR); edgesGeometryI.add(edgeC14C26);
    GeometryEdge edgeC13C27 = new GeometryLine("edgeC13C27", c13, c27, (int) (def * a / w), Shapes.LINEAR); edgesGeometryI.add(edgeC13C27);
    GeometryEdge edgeC28C10 = new GeometryLine("edgeC28C10", c28, c10, (int) (def * a / w), Shapes.LINEAR); edgesGeometryI.add(edgeC28C10);
    GeometryEdge edgeC21C22 = new GeometryLine("edgeC21C22", c21, c22, (int) (def * (l - 2.0 * a) / w), Shapes.LINEAR); edgesGeometryI.add(edgeC21C22);
    GeometryEdge edgeC18C23 = new GeometryLine("edgeC18C23", c18, c23, (int) (def * (l - 2.0 * a) / w), Shapes.LINEAR); edgesGeometryI.add(edgeC18C23);
    GeometryEdge edgeC17C24 = new GeometryLine("edgeC17C24", c17, c24, (int) (def * (l - 2.0 * a) / w), Shapes.LINEAR); edgesGeometryI.add(edgeC17C24);
    GeometryEdge edgeC25C07 = new GeometryLine("edgeC25C07", c25, c07, (int) (def * (l - 2.0 * a) / w), Shapes.LINEAR); edgesGeometryI.add(edgeC25C07);
    GeometryEdge edgeC26C08 = new GeometryLine("edgeC26C08", c26, c08, (int) (def * (l - 2.0 * a) / w), Shapes.LINEAR); edgesGeometryI.add(edgeC26C08);
    GeometryEdge edgeC27C28 = new GeometryLine("edgeC27C28", c27, c28, (int) (def * (l - 2.0 * a) / w), Shapes.LINEAR); edgesGeometryI.add(edgeC27C28);
    GeometryEdge edgeC21C18 = new GeometryLine("edgeC21C18", c21, c18, (int) (b / w), Shapes.LINEAR); edgesGeometryI.add(edgeC21C18);
    GeometryEdge edgeC22C23 = new GeometryLine("edgeC22C23", c22, c23, (int) (b / w), Shapes.LINEAR); edgesGeometryI.add(edgeC22C23);
    GeometryEdge edgeC26C27 = new GeometryLine("edgeC26C27", c26, c27, (int) (b / w), Shapes.LINEAR); edgesGeometryI.add(edgeC26C27);
    GeometryEdge edgeC08C28 = new GeometryLine("edgeC08C28", c08, c28, (int) (b / w), Shapes.LINEAR); edgesGeometryI.add(edgeC08C28);
    GeometryEdge edgeC17C25 = new GeometryLine("edgeC17C25", c17, c25, (int) ((d - w) / w), Shapes.LINEAR); edgesGeometryI.add(edgeC17C25);
    GeometryEdge edgeC24C07 = new GeometryLine("edgeC24C07", c24, c07, (int) ((d - w) / w), Shapes.LINEAR); edgesGeometryI.add(edgeC24C07);
    GeometryEdge edgeC23C24 = new GeometryLine("edgeC23C24", c23, c24, 1, Shapes.LINEAR); edgesGeometryI.add(edgeC23C24);
    GeometryEdge edgeC25C26 = new GeometryLine("edgeC25C26", c25, c26, 1, Shapes.LINEAR); edgesGeometryI.add(edgeC25C26);

    // Instantiating geometry surfaces:

    ArrayList<GeometrySurface> surfacesGeometryI = new ArrayList<GeometrySurface>();

    GeometrySurface sA = new GeometrySurface("sA", edgeC20C21, edgeC21C18, edgeC18C19, edgeC19C20, +1, +1, +1, +1); surfacesGeometryI.add(sA);
    GeometrySurface sB = new GeometrySurface("sB", edgeC21C22, edgeC22C23, edgeC18C23, edgeC21C18, +1, +1, -1, -1); surfacesGeometryI.add(sB);
    GeometrySurface sC = new GeometrySurface("sC", edgeC22C03, edgeC03C04, edgeC23C04, edgeC22C23, +1, +1, -1, -1); surfacesGeometryI.add(sC);
    GeometrySurface sD = new GeometrySurface("sD", edgeC18C23, edgeC23C24, edgeC17C24, edgeC17C18, +1, +1, -1, +1); surfacesGeometryI.add(sD);
    GeometrySurface sE = new GeometrySurface("sE", edgeC23C04, edgeC04C05, edgeC24C05, edgeC23C24, +1, +1, -1, -1); surfacesGeometryI.add(sE);
    GeometrySurface sF = new GeometrySurface("sF", edgeC16C17, edgeC17C25, edgeC15C25, edgeC15C16, +1, +1, -1, +1); surfacesGeometryI.add(sF);
    GeometrySurface sG = new GeometrySurface("sG", edgeC17C24, edgeC24C07, edgeC25C07, edgeC17C25, +1, +1, -1, -1); surfacesGeometryI.add(sG);
    GeometrySurface sH = new GeometrySurface("sH", edgeC24C05, edgeC05C06, edgeC06C07, edgeC24C07, +1, +1, +1, -1); surfacesGeometryI.add(sH);
    GeometrySurface sI = new GeometrySurface("sI", edgeC15C25, edgeC25C26, edgeC14C26, edgeC14C15, +1, +1, -1, +1); surfacesGeometryI.add(sI);
    GeometrySurface sJ = new GeometrySurface("sJ", edgeC25C07, edgeC07C08, edgeC26C08, edgeC25C26, +1, +1, -1, -1); surfacesGeometryI.add(sJ);
    GeometrySurface sK = new GeometrySurface("sK", edgeC14C26, edgeC26C27, edgeC13C27, edgeC13C14, +1, +1, -1, +1); surfacesGeometryI.add(sK);
    GeometrySurface sL = new GeometrySurface("sL", edgeC26C08, edgeC08C28, edgeC27C28, edgeC26C27, +1, +1, -1, -1); surfacesGeometryI.add(sL);
    GeometrySurface sM = new GeometrySurface("sM", edgeC08C09, edgeC09C10, edgeC28C10, edgeC08C28, +1, +1, -1, -1); surfacesGeometryI.add(sM);

    // Instantiating geometry to mesh:

    BemMesh toMeshI = new BemMesh2D(model, discretizationFactor, cornersGeometryI, edgesGeometryI, surfacesGeometryI);
    bemMesh.add(toMeshI);

  }

  @Override
  public void setUpLoadings(ArrayList<BemMesh> mesh) {

    // (* Force load. *)

    BemModel model = mesh.get(0).getModel();

    double force = q / (l * t);

    double[] dLoad = new double[] {0.0, +force};

    BemLoadings.applyConstantLoad(dLoad, Geometry.getGeometryEdge("edgeC11CB", mesh.get(0).getEdgesGeometry()), model);
    BemLoadings.applyConstantLoad(dLoad, Geometry.getGeometryEdge("edgeCBC12", mesh.get(0).getEdgesGeometry()), model);

    // -----------------------------------------------------------------------------------------------------------------------

    // (* Displacement load. It is necessary to set TRUE to displacement restraints. *)

    //    BemModel model = mesh.get(0).getModel();
    //
    //    double displacement = 0.04;
    //
    //    double[] dLoad = new double[] {0.0, +displacement};
    //
    //    BEMLoadings.applyConstantDisp(dLoad, Geometry.getGeometryEdge("edgeC11CB", mesh.get(0).getEdgesGeometry()), model);
    //    BEMLoadings.applyConstantDisp(dLoad, Geometry.getGeometryEdge("edgeCBC12", mesh.get(0).getEdgesGeometry()), model);

  }

  @Override
  public void activateParticularCells(BemModel model) {

    double tol = w * 0.00001;

    double leftX1 = -0.5 * l + a - tol;
    double leftX2 = -0.5 * l + a + tol;
    double leftY1 = -0.5 * (d + w) - tol;
    double leftY2 = -0.5 * (d - w) + tol;

    double rightX1 = 0.5 * l - a - tol;
    double rightX2 = 0.5 * l - a + tol;
    double rightY1 = 0.5 * (d - w) - tol;
    double rightY2 = 0.5 * (d + w) + tol;

    for (int i = 0; i < model.getElementsList().size(); i++) {

      BemElement elem = (BemElement) model.getElementsList().get(i);

      if (elem.isInternal() && !elem.isActive()) {

        int countL = 0;
        int countR = 0;

        for (int j = 0; j < elem.getIncidence().size(); j++) {

          IPoint3d p = elem.getIncidence().get(j).getNode().getPoint();

          if (p.getX() > leftX1 && p.getX() < leftX2 && p.getY() > leftY1 && p.getY() < leftY2) {
            countL++;
          } else if (p.getX() > rightX1 && p.getX() < rightX2 && p.getY() > rightY1 && p.getY() < rightY2) {
            countR++;
          }
        }

        if (countL > 1 || countR > 1) {

          elem.setActive(true);
          for (int j = 0; j < elem.getIncidence().size(); j++) {
            ((BemNode) elem.getIncidence().get(j).getNode()).setActive(true);
          }

          if (elem instanceof BemElementWithEmbeddedDiscont) {

            if (countL > 1) {

              ArrayList<ElementNode> initDiscontEdge = new ArrayList<ElementNode>();
              initDiscontEdge.add(elem.getIncidence().get(elem.getIncidence().size() - 1));
              initDiscontEdge.add(elem.getIncidence().get(0));
              ((BemElementWithEmbeddedDiscont) elem).setGeomIncOfDiscontInitialEdge(initDiscontEdge);
              ((BemElementWithEmbeddedDiscont) elem).setInitDiscontPos(0.5);

            } else if (countR > 1) {

              ArrayList<ElementNode> initDiscontEdge = new ArrayList<ElementNode>();
              initDiscontEdge.add(elem.getIncidence().get(1));
              initDiscontEdge.add(elem.getIncidence().get(2));
              ((BemElementWithEmbeddedDiscont) elem).setGeomIncOfDiscontInitialEdge(initDiscontEdge);
              ((BemElementWithEmbeddedDiscont) elem).setInitDiscontPos(0.5);

            }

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

    model.setLabel(model.getLabel() + "_" + "l" + l.intValue() + "h" + h.intValue() + "w" + (int) w + "d" + (int) d);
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

    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_LINEAR_ELASTIC_ISOTROPIC)) {
      MaterialSelector.setLinearElastic(model, 0, dE, dNu);
      return true;
    }
    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_ELASTOPLASTIC_VON_MISES)) {
      MaterialSelector.setLinearVonMises(model, 0, dE, dNu, matVonParams0);
      return true;
    }
    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_SIMO_JU)) {
      double[] param = new double[] {(ft / Math.sqrt(dE)), 0.999, 15.0};
      MaterialSelector.setExponentialSimoJu(model, 0, dE, dNu, param);
      return true;
    }
    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_SIMO_JU_WITH_STRONG_DISCONT)) {
      // params[0] = Gf, params[1] = ro, params[2] = k, params[3] = beta.
      // If sd = true, strong discontinuity regime directly begins after the elastic regime and no bifurcation analysis is performed.
      boolean sd = true;
      double[] param = new double[] {gf, (ft / Math.sqrt(dE)), 0.01, 0.9};
      MaterialSelector.setExponentialForCsdaSimoJu(model, 0, dE, dNu, param, sd);
      return true;
    }

    return false;

  }

  @Override
  public boolean setIterativeStrategyParameters(StaticEquilibriumPath solution) {

    if (SolverPreDefinedModel.getIterativeStrategy().equals(IterativeStrategySelector.DISPLACEMENT_CONTROL)) {
      IterativeStrategySelector.setUpDisplacementControlIterativeStrategy(solution, dispCtrlParameters);
      return true;
    }
    return false;

  }


}
