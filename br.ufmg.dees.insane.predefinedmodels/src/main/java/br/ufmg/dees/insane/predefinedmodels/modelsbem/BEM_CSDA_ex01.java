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

/**  */
public class BEM_CSDA_ex01 extends BEMModelInstance {

  private static double dE = 31000.0;
  private static double dNu = 0.2;

  private static double ft = 3.0;
  private static double gf = 0.05;

  private static Double l = 60.0;
  private static Double h = 120.0;
  private static double w = 2.0;
  private static double a = 10.0;
  private static double d = 15.0;
  private static double b = 1.0 * w;
  private static double t = 10.0;

  private static int neW = 1; // odd number expected.
  private static int neB = 1;
  private static int neA = 10;
  private static int neC = 35;
  private static int neL1 = 4;
  private static int neL2 = 2;
  private static int neH1 = 20;
  private static int neH2 = 18;
  private static int neH3 = 6;

  private static double force = 1000.0;

  private static Double[] dispCtrlParameters = new Double[] { 12., 2., 0.2 };

  // ---------------------------------------------------------------------------------------------------------------
  // ---------------------------------------------------------------------------------------------------------------
  // ---------------------------------------------------------------------------------------------------------------

  @Override
  public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh,
      Integer discretizationFactor) {

    // Instantiating geometry corners:

    ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();

    GeometryCorner c01 = new GeometryCorner("c01", Mesh.BPV_TT, new IPoint3d(-0.5 * l, 0.0));
    cornersGeometryI.add(c01);
    GeometryCorner c02 = new GeometryCorner("c02", Mesh.BPV_TT, new IPoint3d(+0.5 * l, 0.0));
    cornersGeometryI.add(c02);
    GeometryCorner c03 = new GeometryCorner("c03", Mesh.BPV_FF, new IPoint3d(+0.5 * l, 0.5 * (h - d - w) - b));
    cornersGeometryI.add(c03);
    GeometryCorner c04 = new GeometryCorner("c04", Mesh.BPV_FF, new IPoint3d(+0.5 * l, 0.5 * (h - d - w)));
    cornersGeometryI.add(c04);
    GeometryCorner c05 = new GeometryCorner("c05", Mesh.BPV_FF, new IPoint3d(+0.5 * l, 0.5 * (h - d + w)));
    cornersGeometryI.add(c05);
    GeometryCorner c06 = new GeometryCorner("c06", Mesh.BPV_FF, new IPoint3d(+0.5 * l, 0.5 * (h - d + w) + b));
    cornersGeometryI.add(c06);
    GeometryCorner c07 = new GeometryCorner("c07", Mesh.BPV_FF, new IPoint3d(+0.5 * l, 0.5 * (h + d - w)));
    cornersGeometryI.add(c07);
    GeometryCorner c08 = new GeometryCorner("c08", Mesh.BPV_FF, new IPoint3d(+0.5 * l - a, 0.5 * (h + d - w)));
    cornersGeometryI.add(c08);
    GeometryCorner c09 = new GeometryCorner("c09", Mesh.BPV_FF, new IPoint3d(+0.5 * l - a, 0.5 * (h + d + w)));
    cornersGeometryI.add(c09);
    GeometryCorner c10 = new GeometryCorner("c10", Mesh.BPV_FF, new IPoint3d(+0.5 * l, 0.5 * (h + d + w)));
    cornersGeometryI.add(c10);
    GeometryCorner c11 = new GeometryCorner("c11", Mesh.BPV_TF, new IPoint3d(+0.5 * l, h));
    cornersGeometryI.add(c11);
    GeometryCorner c12 = new GeometryCorner("c12", Mesh.BPV_FF, new IPoint3d(0.0, h));
    cornersGeometryI.add(c12);
    GeometryCorner c13 = new GeometryCorner("c13", Mesh.BPV_TF, new IPoint3d(-0.5 * l, h));
    cornersGeometryI.add(c13);
    GeometryCorner c14 = new GeometryCorner("c14", Mesh.BPV_FF, new IPoint3d(-0.5 * l, 0.5 * (h + d + w) + b));
    cornersGeometryI.add(c14);
    GeometryCorner c15 = new GeometryCorner("c15", Mesh.BPV_FF, new IPoint3d(-0.5 * l, 0.5 * (h + d + w)));
    cornersGeometryI.add(c15);
    GeometryCorner c16 = new GeometryCorner("c16", Mesh.BPV_FF, new IPoint3d(-0.5 * l, 0.5 * (h + d - w)));
    cornersGeometryI.add(c16);
    GeometryCorner c17 = new GeometryCorner("c17", Mesh.BPV_FF, new IPoint3d(-0.5 * l, 0.5 * (h + d - w) - b));
    cornersGeometryI.add(c17);
    GeometryCorner c18 = new GeometryCorner("c18", Mesh.BPV_FF, new IPoint3d(-0.5 * l, 0.5 * (h - d + w)));
    cornersGeometryI.add(c18);
    GeometryCorner c19 = new GeometryCorner("c19", Mesh.BPV_FF, new IPoint3d(-0.5 * l + a, 0.5 * (h - d + w)));
    cornersGeometryI.add(c19);
    GeometryCorner c20 = new GeometryCorner("c20", Mesh.BPV_FF, new IPoint3d(-0.5 * l + a, 0.5 * (h - d - w)));
    cornersGeometryI.add(c20);
    GeometryCorner c21 = new GeometryCorner("c21", Mesh.BPV_FF, new IPoint3d(-0.5 * l, 0.5 * (h - d - w)));
    cornersGeometryI.add(c21);

    GeometryCorner c22 = new GeometryCorner("c22", new IPoint3d(-0.5 * l + a, 0.5 * (h - d - w) - b));
    cornersGeometryI.add(c22);
    GeometryCorner c23 = new GeometryCorner("c23", new IPoint3d(-0.5 * l + a, 0.5 * (h - d + w) + b));
    cornersGeometryI.add(c23);
    GeometryCorner c24 = new GeometryCorner("c24", new IPoint3d(+0.5 * l - a, 0.5 * (h + d - w) - b));
    cornersGeometryI.add(c24);
    GeometryCorner c25 = new GeometryCorner("c25", new IPoint3d(+0.5 * l - a, 0.5 * (h + d + w) + b));
    cornersGeometryI.add(c25);

    // Instantiating geometry edges:

    ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();

    GeometryEdge edgeC01C02 = new GeometryLine("edgeC01C02", Mesh.BPV_TT, c01, c02, neL1, Shapes.LINEAR);
    edgesGeometryI.add(edgeC01C02);
    GeometryEdge edgeC02C03 = new GeometryLine("edgeC02C03", Mesh.BPV_FF, c02, c03, neH2, Shapes.LINEAR);
    edgesGeometryI.add(edgeC02C03);
    GeometryEdge edgeC03C04 = new GeometryLine("edgeC03C04", Mesh.BPV_FF, c03, c04, neB, Shapes.LINEAR);
    edgesGeometryI.add(edgeC03C04);
    GeometryEdge edgeC04C05 = new GeometryLine("edgeC04C05", Mesh.BPV_FF, c04, c05, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC04C05);
    GeometryEdge edgeC05C06 = new GeometryLine("edgeC05C06", Mesh.BPV_FF, c05, c06, neB, Shapes.LINEAR);
    edgesGeometryI.add(edgeC05C06);
    GeometryEdge edgeC06C07 = new GeometryLine("edgeC06C07", Mesh.BPV_FF, c06, c07, neH3, Shapes.LINEAR);
    edgesGeometryI.add(edgeC06C07);
    GeometryEdge edgeC07C08 = new GeometryLine("edgeC07C08", Mesh.BPV_FF, c07, c08, neA, Shapes.LINEAR);
    edgesGeometryI.add(edgeC07C08);
    GeometryEdge edgeC08C09 = new GeometryLine("edgeC08C09", Mesh.BPV_FF, c08, c09, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC08C09);
    GeometryEdge edgeC09C10 = new GeometryLine("edgeC09C10", Mesh.BPV_FF, c09, c10, neA, Shapes.LINEAR);
    edgesGeometryI.add(edgeC09C10);
    GeometryEdge edgeC10C11 = new GeometryLine("edgeC10C11", Mesh.BPV_FF, c10, c11, neH1, Shapes.LINEAR);
    edgesGeometryI.add(edgeC10C11);
    GeometryEdge edgeC11C12 = new GeometryLine("edgeC11C12", Mesh.BPV_FF, c11, c12, neL2, Shapes.LINEAR);
    edgesGeometryI.add(edgeC11C12);
    GeometryEdge edgeC12C13 = new GeometryLine("edgeC12C13", Mesh.BPV_FF, c12, c13, neL2, Shapes.LINEAR);
    edgesGeometryI.add(edgeC12C13);
    GeometryEdge edgeC13C14 = new GeometryLine("edgeC13C14", Mesh.BPV_FF, c13, c14, neH2, Shapes.LINEAR);
    edgesGeometryI.add(edgeC13C14);
    GeometryEdge edgeC14C15 = new GeometryLine("edgeC14C15", Mesh.BPV_FF, c14, c15, neB, Shapes.LINEAR);
    edgesGeometryI.add(edgeC14C15);
    GeometryEdge edgeC15C16 = new GeometryLine("edgeC15C16", Mesh.BPV_FF, c15, c16, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC15C16);
    GeometryEdge edgeC16C17 = new GeometryLine("edgeC16C17", Mesh.BPV_FF, c16, c17, neB, Shapes.LINEAR);
    edgesGeometryI.add(edgeC16C17);
    GeometryEdge edgeC17C18 = new GeometryLine("edgeC17C18", Mesh.BPV_FF, c17, c18, neH3, Shapes.LINEAR);
    edgesGeometryI.add(edgeC17C18);
    GeometryEdge edgeC18C19 = new GeometryLine("edgeC18C19", Mesh.BPV_FF, c18, c19, neA, Shapes.LINEAR);
    edgesGeometryI.add(edgeC18C19);
    GeometryEdge edgeC19C20 = new GeometryLine("edgeC19C20", Mesh.BPV_FF, c19, c20, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC19C20);
    GeometryEdge edgeC20C21 = new GeometryLine("edgeC20C21", Mesh.BPV_FF, c20, c21, neA, Shapes.LINEAR);
    edgesGeometryI.add(edgeC20C21);
    GeometryEdge edgeC21C01 = new GeometryLine("edgeC21C01", Mesh.BPV_FF, c21, c01, neH1, Shapes.LINEAR);
    edgesGeometryI.add(edgeC21C01);

    GeometryEdge edgeC22C03 = new GeometryLine("edgeC22C03", c22, c03, neC, Shapes.LINEAR);
    edgesGeometryI.add(edgeC22C03);
    GeometryEdge edgeC20C04 = new GeometryLine("edgeC20C04", c20, c04, neC, Shapes.LINEAR);
    edgesGeometryI.add(edgeC20C04);
    GeometryEdge edgeC19C05 = new GeometryLine("edgeC19C05", c19, c05, neC, Shapes.LINEAR);
    edgesGeometryI.add(edgeC19C05);
    GeometryEdge edgeC23C06 = new GeometryLine("edgeC23C06", c23, c06, neC, Shapes.LINEAR);
    edgesGeometryI.add(edgeC23C06);
    GeometryEdge edgeC17C24 = new GeometryLine("edgeC17C24", c17, c24, neC, Shapes.LINEAR);
    edgesGeometryI.add(edgeC17C24);
    GeometryEdge edgeC16C08 = new GeometryLine("edgeC16C08", c16, c08, neC, Shapes.LINEAR);
    edgesGeometryI.add(edgeC16C08);
    GeometryEdge edgeC15C09 = new GeometryLine("edgeC15C09", c15, c09, neC, Shapes.LINEAR);
    edgesGeometryI.add(edgeC15C09);
    GeometryEdge edgeC14C25 = new GeometryLine("edgeC14C25", c14, c25, neC, Shapes.LINEAR);
    edgesGeometryI.add(edgeC14C25);

    GeometryEdge edgeC22C20 = new GeometryLine("edgeC22C20", c22, c20, neB, Shapes.LINEAR);
    edgesGeometryI.add(edgeC22C20);
    GeometryEdge edgeC19C23 = new GeometryLine("edgeC19C23", c19, c23, neB, Shapes.LINEAR);
    edgesGeometryI.add(edgeC19C23);
    GeometryEdge edgeC24C08 = new GeometryLine("edgeC24C08", c24, c08, neB, Shapes.LINEAR);
    edgesGeometryI.add(edgeC24C08);
    GeometryEdge edgeC09C25 = new GeometryLine("edgeC09C25", c09, c25, neB, Shapes.LINEAR);
    edgesGeometryI.add(edgeC09C25);

    // Instantiating geometry surfaces:

    ArrayList<GeometrySurface> surfacesGeometryI = new ArrayList<GeometrySurface>();

    GeometrySurface sA = new GeometrySurface("sA", edgeC20C04, edgeC04C05, edgeC19C05, edgeC19C20, +1, +1, -1, +1);
    surfacesGeometryI.add(sA);
    GeometrySurface sB = new GeometrySurface("sB", edgeC16C08, edgeC08C09, edgeC15C09, edgeC15C16, +1, +1, -1, +1);
    surfacesGeometryI.add(sB);

    GeometrySurface sC = new GeometrySurface("sC", edgeC22C03, edgeC03C04, edgeC20C04, edgeC22C20, +1, +1, -1, -1);
    surfacesGeometryI.add(sC);
    GeometrySurface sD = new GeometrySurface("sD", edgeC19C05, edgeC05C06, edgeC23C06, edgeC19C23, +1, +1, -1, -1);
    surfacesGeometryI.add(sD);
    GeometrySurface sE = new GeometrySurface("sE", edgeC17C24, edgeC24C08, edgeC16C08, edgeC16C17, +1, +1, -1, +1);
    surfacesGeometryI.add(sE);
    GeometrySurface sF = new GeometrySurface("sF", edgeC15C09, edgeC09C25, edgeC14C25, edgeC14C15, +1, +1, -1, +1);
    surfacesGeometryI.add(sF);

    // Instantiating geometry to mesh:

    BemMesh toMeshI = new BemMesh2D(model, discretizationFactor, cornersGeometryI, edgesGeometryI, surfacesGeometryI);
    bemMesh.add(toMeshI);

  }

  @Override
  public void setParticularBoundaryConditions(ArrayList<BemMesh> mesh) {

    BemModel model = mesh.get(0).getModel();
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(-0.5 * l, h), Mesh.BPV_TF);
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(+0.5 * l, h), Mesh.BPV_TF);

  }

  @Override
  public void setUpLoadings(ArrayList<BemMesh> mesh) {

    // (* Force load. *)

    BemModel model = mesh.get(0).getModel();

    double q = force / (l * t);

    double[] dLoad = new double[] { 0.0, q };

    BEMLoadings.applyConstantLoad(dLoad, Geometry.getGeometryEdge("edgeC11C12", mesh.get(0).getEdgesGeometry()), model);
    BEMLoadings.applyConstantLoad(dLoad, Geometry.getGeometryEdge("edgeC12C13", mesh.get(0).getEdgesGeometry()), model);

    // -----------------------------------------------------------------------------------------------------------------------

    // (* Displacement load. It is necessary to set TRUE to displacement
    // restraints. *)

    // BemModel model = mesh.get(0).getModel();
    //
    // double displacement = 0.04;
    //
    // double[] dLoad = new double[] {0.0, +displacement};
    //
    // BEMLoadings.applyConstantDisp(dLoad,
    // Geometry.getGeometryEdge("edgeC11C12", mesh.get(0).getEdgesGeometry()),
    // model);
    // BEMLoadings.applyConstantDisp(dLoad,
    // Geometry.getGeometryEdge("edgeC12C13", mesh.get(0).getEdgesGeometry()),
    // model);

  }

  @Override
  public void activateParticularCells(BemModel model) {

    double tol = (w / neW) * 0.00001;

    double leftX1 = -0.5 * l + a - tol;
    double leftX2 = -0.5 * l + a + tol;
    double leftY1 = +0.5 * (h - d) - 0.5 * (w / neW) - tol;
    double leftY2 = +0.5 * (h - d) + 0.5 * (w / neW) + tol;

    double rightX1 = +0.5 * l - a - tol;
    double rightX2 = +0.5 * l - a + tol;
    double rightY1 = +0.5 * (h + d) - 0.5 * (w / neW) - tol;
    double rightY2 = +0.5 * (h + d) + 0.5 * (w / neW) + tol;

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
      double[] param2 = new double[] { (0.01 * ft / Math.sqrt(dE)), 0.0, gf };
      MaterialSelector.setExponentialForCSDASimoJu(model, 1, dE, dNu, param2);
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
