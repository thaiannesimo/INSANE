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
public class BEM_CSDA_ex06_b extends BEMModelInstance {

  private static double dE = 38000.0;
  private static double dNu = 0.2;

  private static double ft = 3.0;
  private static double gf = 0.069;

  private static double d = 150.0;
  private static double w = 2.0;
  private static double a = 1.0;
  private static double b = 1.0;
  private static double loadSize = 1.0;

  private static double t = 50.0;

  private static int neL01 = 8;
  private static int neL02 = 45;
  private static int neL03 = 15;
  private static int neL04 = 60;
  private static int neL05 = 8;
  private static int neL06 = 38;
  private static int neL07 = 30;
  private static int neL08 = 60;
  private static int neL09 = 8;
  private static int neH = 30;
  private static int neW = 1;
  private static int neA = 30;
  private static int neLoad = 1;

  // private static int neL01 = 12;
  // private static int neL02 = 67;
  // private static int neL03 = 22;
  // private static int neL04 = 90;
  // private static int neL05 = 12;
  // private static int neL06 = 57;
  // private static int neL07 = 45;
  // private static int neL08 = 90;
  // private static int neL09 = 12;
  // private static int neH = 45;
  // private static int neW = 1;
  // private static int neA = 45;
  // private static int neLoad = 1;

  // private static double intMeshH = 70.0;
  // private static double intMeshL = 38.0;
  // private static double incl = 2.0;

  // private static int neIntMeshH = 45;
  // private static int neIntMeshL = 19;

  private static double p = 1000.0;

  private static Double[] dispCtrlParameters = new Double[] { 15., 2., +1.0 };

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
    GeometryCorner c03 = new GeometryCorner("c03", Mesh.BPV_FF, new IPoint3d(((d / 4.0) + (b * 3.0 * d / 2.0)), 0.0));
    cornersGeometryI.add(c03);
    GeometryCorner c04 = new GeometryCorner("c04", Mesh.BPV_FF,
        new IPoint3d(((d / 4.0) + (b * 3.0 * d / 2.0) + (d / 2.0) - (w / 2.0)), 0.0));
    cornersGeometryI.add(c04);
    GeometryCorner c05 = new GeometryCorner("c05", Mesh.BPV_FF,
        new IPoint3d(((d / 4.0) + (b * 3.0 * d / 2.0) + (d / 2.0) - (w / 2.0)), (d / 2.0)));
    cornersGeometryI.add(c05);
    GeometryCorner c06 = new GeometryCorner("c06", Mesh.BPV_FF,
        new IPoint3d(((d / 4.0) + (b * 3.0 * d / 2.0) + (d / 2.0) + (w / 2.0)), (d / 2.0)));
    cornersGeometryI.add(c06);
    GeometryCorner c07 = new GeometryCorner("c07", Mesh.BPV_FF,
        new IPoint3d(((d / 4.0) + (b * 3.0 * d / 2.0) + (d / 2.0) + (w / 2.0)), 0.0));
    cornersGeometryI.add(c07);
    GeometryCorner c08 = new GeometryCorner("c08", Mesh.BPV_FF,
        new IPoint3d(((d / 4.0) + (b * 3.0 * d / 2.0) + (d / 2.0) + (2.0 * d)), 0.0));
    cornersGeometryI.add(c08);
    GeometryCorner c09 = new GeometryCorner("c09", Mesh.BPV_FF,
        new IPoint3d(((d / 4.0) + (b * 3.0 * d / 2.0) + (d / 2.0) + (2.0 * d) + (d / 4.0)), 0.0));
    cornersGeometryI.add(c09);
    GeometryCorner c10 = new GeometryCorner("c10", Mesh.BPV_FF,
        new IPoint3d(((d / 4.0) + (b * 3.0 * d / 2.0) + (d / 2.0) + (2.0 * d) + (d / 4.0)), d));
    cornersGeometryI.add(c10);
    GeometryCorner c11 = new GeometryCorner("c11", Mesh.BPV_FF,
        new IPoint3d(((0.75 * d) + (1.5 * b * d) + (a * d) + (0.5 * loadSize)), d));
    cornersGeometryI.add(c11);
    GeometryCorner c12 = new GeometryCorner("c12", Mesh.BPV_FF,
        new IPoint3d(((0.75 * d) + (1.5 * b * d) + (a * d)), d));
    cornersGeometryI.add(c12);
    GeometryCorner c13 = new GeometryCorner("c13", Mesh.BPV_FF,
        new IPoint3d(((0.75 * d) + (1.5 * b * d) + (a * d) - (0.5 * loadSize)), d));
    cornersGeometryI.add(c13);
    GeometryCorner c14 = new GeometryCorner("c14", Mesh.BPV_FF, new IPoint3d((0.75 * d) + (1.5 * b * d), d));
    cornersGeometryI.add(c14);
    GeometryCorner c15 = new GeometryCorner("c15", Mesh.BPV_FF, new IPoint3d((0.25 * d), d));
    cornersGeometryI.add(c15);
    GeometryCorner c16 = new GeometryCorner("c16", Mesh.BPV_FF, new IPoint3d(0.0, d));
    cornersGeometryI.add(c16);

    // GeometryCorner c17 = new GeometryCorner("c17", new IPoint3d(((d / 4.0) +
    // (b * 3.0 * d / 2.0) + (d / 2.0) + (w / 2.0)), ((d / 2.0) + intMeshH)));
    // cornersGeometryI.add(c17);
    // GeometryCorner c18 = new GeometryCorner("c18", new IPoint3d(((d / 4.0) +
    // (b * 3.0 * d / 2.0) + (d / 2.0) - (w / 2.0)), ((d / 2.0) + intMeshH)));
    // cornersGeometryI.add(c18);
    // GeometryCorner c19 = new GeometryCorner("c19", new IPoint3d(((d / 4.0) +
    // (b * 3.0 * d / 2.0) + (d / 2.0) + (w / 2.0) + intMeshL), (d / 2.0)));
    // cornersGeometryI.add(c19);
    // GeometryCorner c20 = new GeometryCorner("c20", new IPoint3d(((d / 4.0) +
    // (b * 3.0 * d / 2.0) + (d / 2.0) + (w / 2.0) + intMeshL), ((d / 2.0) +
    // intMeshH))); cornersGeometryI.add(c20);

    // GeometryCorner c17 = new GeometryCorner("c17", new IPoint3d(((d / 4.0) +
    // (b * 3.0 * d / 2.0) + (d / 2.0) + (w / 2.0) + (intMeshH / incl)), ((d /
    // 2.0) + intMeshH))); cornersGeometryI.add(c17);
    // GeometryCorner c18 = new GeometryCorner("c18", new IPoint3d(((d / 4.0) +
    // (b * 3.0 * d / 2.0) + (d / 2.0) - (w / 2.0) + (intMeshH / incl)), ((d /
    // 2.0) + intMeshH))); cornersGeometryI.add(c18);

    GeometryCorner c17 = new GeometryCorner("c17",
        new IPoint3d(((d / 4.0) + (b * 3.0 * d / 2.0) + (d / 2.0) + (w / 2.0) + 1.0), ((d / 2.0) + 2.0)));
    cornersGeometryI.add(c17);
    GeometryCorner c18 = new GeometryCorner("c18",
        new IPoint3d(((d / 4.0) + (b * 3.0 * d / 2.0) + (d / 2.0) - (w / 2.0) + 1.0), ((d / 2.0) + 2.0)));
    cornersGeometryI.add(c18);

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
    GeometryEdge edgeC09C10 = new GeometryLine("edgeC09C10", Mesh.BPV_FF, c09, c10, neH, Shapes.LINEAR);
    edgesGeometryI.add(edgeC09C10);
    GeometryEdge edgeC10C11 = new GeometryLine("edgeC10C11", Mesh.BPV_FF, c10, c11, neL06, Shapes.LINEAR);
    edgesGeometryI.add(edgeC10C11);
    GeometryEdge edgeC11C12 = new GeometryLine("edgeC11C12", Mesh.BPV_FF, c11, c12, neLoad, Shapes.LINEAR);
    edgesGeometryI.add(edgeC11C12);
    GeometryEdge edgeC12C13 = new GeometryLine("edgeC12C13", Mesh.BPV_FF, c12, c13, neLoad, Shapes.LINEAR);
    edgesGeometryI.add(edgeC12C13);
    GeometryEdge edgeC13C14 = new GeometryLine("edgeC13C14", Mesh.BPV_FF, c13, c14, neL07, Shapes.LINEAR);
    edgesGeometryI.add(edgeC13C14);
    GeometryEdge edgeC14C15 = new GeometryLine("edgeC14C15", Mesh.BPV_FF, c14, c15, neL08, Shapes.LINEAR);
    edgesGeometryI.add(edgeC14C15);
    GeometryEdge edgeC15C16 = new GeometryLine("edgeC15C16", Mesh.BPV_FF, c15, c16, neL09, Shapes.LINEAR);
    edgesGeometryI.add(edgeC15C16);
    GeometryEdge edgeC16C01 = new GeometryLine("edgeC16C01", Mesh.BPV_FF, c16, c01, neH, Shapes.LINEAR);
    edgesGeometryI.add(edgeC16C01);

    // GeometryEdge edgeC06C17 = new GeometryLine("edgeC06C17", c06, c17,
    // neIntMeshH, Shapes.LINEAR); edgesGeometryI.add(edgeC06C17);
    // GeometryEdge edgeC17C18 = new GeometryLine("edgeC17C18", c17, c18, neW,
    // Shapes.LINEAR); edgesGeometryI.add(edgeC17C18);
    // GeometryEdge edgeC18C05 = new GeometryLine("edgeC18C05", c18, c05,
    // neIntMeshH, Shapes.LINEAR); edgesGeometryI.add(edgeC18C05);

    // GeometryEdge edgeC06C19 = new GeometryLine("edgeC06C19", c06, c19,
    // neIntMeshL, Shapes.LINEAR); edgesGeometryI.add(edgeC06C19);
    // GeometryEdge edgeC19C20 = new GeometryLine("edgeC19C20", c19, c20,
    // neIntMeshH, Shapes.LINEAR); edgesGeometryI.add(edgeC19C20);
    // GeometryEdge edgeC20C17 = new GeometryLine("edgeC20C17", c20, c17,
    // neIntMeshL, Shapes.LINEAR); edgesGeometryI.add(edgeC20C17);

    GeometryEdge edgeC06C17 = new GeometryLine("edgeC06C17", c06, c17, 1, Shapes.LINEAR);
    edgesGeometryI.add(edgeC06C17);
    GeometryEdge edgeC17C18 = new GeometryLine("edgeC17C18", c17, c18, 1, Shapes.LINEAR);
    edgesGeometryI.add(edgeC17C18);
    GeometryEdge edgeC18C05 = new GeometryLine("edgeC18C05", c18, c05, 1, Shapes.LINEAR);
    edgesGeometryI.add(edgeC18C05);

    // Instantiating geometry surfaces:

    ArrayList<GeometrySurface> surfacesGeometryI = new ArrayList<GeometrySurface>();

    GeometrySurface sA = new GeometrySurface("sA", edgeC05C06, edgeC06C17, edgeC17C18, edgeC18C05, +1, +1, +1, +1);
    surfacesGeometryI.add(sA);
    // GeometrySurface sB = new GeometrySurface("sB", edgeC06C19, edgeC19C20,
    // edgeC20C17, edgeC06C17, +1, +1, +1, -1); surfacesGeometryI.add(sB);

    // Instantiating geometry to mesh:

    BemMesh toMeshI = new BemMesh2D(model, discretizationFactor, cornersGeometryI, edgesGeometryI, surfacesGeometryI);
    bemMesh.add(toMeshI);

  }

  @Override
  public void setParticularBoundaryConditions(ArrayList<BemMesh> mesh) {

    BemModel model = mesh.get(0).getModel();
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model,
        new IPoint3d(((d / 4.0) + (b * 3.0 * d / 2.0)), 0.0), Mesh.BPV_FT);
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model,
        new IPoint3d(((d / 4.0) + (b * 3.0 * d / 2.0) + (d / 2.0) + (2.0 * d)), 0.0), Mesh.BPV_TT);

  }

  @Override
  public void setUpLoadings(ArrayList<BemMesh> mesh) {

    BemModel model = mesh.get(0).getModel();

    double q = p / (loadSize * t);

    double[] dLoad = new double[] { 0.0, -1.0 * q };

    BEMLoadings.applyConstantLoad(dLoad, Geometry.getGeometryEdge("edgeC11C12", mesh.get(0).getEdgesGeometry()), model);
    BEMLoadings.applyConstantLoad(dLoad, Geometry.getGeometryEdge("edgeC12C13", mesh.get(0).getEdgesGeometry()), model);

  }

  @Override
  public void activateParticularCells(BemModel model) {

    double tol = (w / neW) * 0.00001;

    double x1 = (0.75 * d) + (1.5 * b * d) - (w / (2.0 * neW)) - tol;
    double x2 = (0.75 * d) + (1.5 * b * d) + (w / (2.0 * neW)) + tol;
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
