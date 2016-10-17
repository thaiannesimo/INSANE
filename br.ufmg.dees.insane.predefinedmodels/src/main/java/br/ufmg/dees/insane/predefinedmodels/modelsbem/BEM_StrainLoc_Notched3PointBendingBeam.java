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
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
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

/**  */
public class BEM_StrainLoc_Notched3PointBendingBeam extends BEMModelInstance {

  private static double dE = 30000.0;
  private static double dNu = 0.2;

  private static double ft = 3.33;
  private static double gf = 0.124;

  private static double l = 2000.0;
  private static double h = 200.0;
  private static double ld = 20.0;
  private static double hd = 100.0;
  private static double b = 20.0;
  private static double t = 50.0;

  // private static int neL = 40;
  // private static int neH = 10;
  private static int neL = 80;
  private static int neH = 20;
  private static int neLd = 2;
  private static int neHd = 10;
  private static int neB = 2;
  private static int neW = 10; // number of elements corresponding to (h - hd).

  private static double force = 1000.0;

  private static Double[] dispCtrlParameters = new Double[] { 11., 2., -1.0 };

  // ---------------------------------------------------------------------------------------------------------------
  // ---------------------------------------------------------------------------------------------------------------
  // ---------------------------------------------------------------------------------------------------------------

  @Override
  public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh,
      Integer discretizationFactor) {

    // Instantiating geometry corners:

    ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();

    GeometryCorner c01 = new GeometryCorner("c01", Mesh.BPV_FF, new IPoint3d(-0.5 * l, 0.0));
    cornersGeometryI.add(c01);
    GeometryCorner c02 = new GeometryCorner("c02", Mesh.BPV_FF, new IPoint3d(-0.5 * ld - b, 0.0));
    cornersGeometryI.add(c02);
    GeometryCorner c03 = new GeometryCorner("c03", Mesh.BPV_FF, new IPoint3d(-0.5 * ld, 0.0));
    cornersGeometryI.add(c03);
    GeometryCorner c04 = new GeometryCorner("c04", Mesh.BPV_FF, new IPoint3d(-0.5 * ld, hd));
    cornersGeometryI.add(c04);
    GeometryCorner c05 = new GeometryCorner("c05", Mesh.BPV_FF, new IPoint3d(+0.5 * ld, hd));
    cornersGeometryI.add(c05);
    GeometryCorner c06 = new GeometryCorner("c06", Mesh.BPV_FF, new IPoint3d(+0.5 * ld, 0.0));
    cornersGeometryI.add(c06);
    GeometryCorner c07 = new GeometryCorner("c07", Mesh.BPV_FF, new IPoint3d(+0.5 * ld + b, 0.0));
    cornersGeometryI.add(c07);
    GeometryCorner c08 = new GeometryCorner("c08", Mesh.BPV_FF, new IPoint3d(+0.5 * l, 0.0));
    cornersGeometryI.add(c08);
    GeometryCorner c09 = new GeometryCorner("c09", Mesh.BPV_FF, new IPoint3d(+0.5 * l, h));
    cornersGeometryI.add(c09);
    GeometryCorner c10 = new GeometryCorner("c10", Mesh.BPV_FF, new IPoint3d(+0.5 * ld + b, h));
    cornersGeometryI.add(c10);
    GeometryCorner c11 = new GeometryCorner("c11", Mesh.BPV_FF, new IPoint3d(+0.5 * ld, h));
    cornersGeometryI.add(c11);
    GeometryCorner c12 = new GeometryCorner("c12", Mesh.BPV_FF, new IPoint3d(-0.5 * ld, h));
    cornersGeometryI.add(c12);
    GeometryCorner c13 = new GeometryCorner("c13", Mesh.BPV_FF, new IPoint3d(-0.5 * ld - b, h));
    cornersGeometryI.add(c13);
    GeometryCorner c14 = new GeometryCorner("c14", Mesh.BPV_FF, new IPoint3d(-0.5 * l, h));
    cornersGeometryI.add(c14);

    GeometryCorner c15 = new GeometryCorner("c15", new IPoint3d(-0.5 * ld - b, hd));
    cornersGeometryI.add(c15);
    GeometryCorner c16 = new GeometryCorner("c16", new IPoint3d(+0.5 * ld + b, hd));
    cornersGeometryI.add(c16);

    // Instantiating geometry edges:

    ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();

    GeometryEdge edgeC01C02 = new GeometryLine("edgeC01C02", Mesh.BPV_FF, c01, c02, neL, Shapes.LINEAR);
    edgesGeometryI.add(edgeC01C02);
    GeometryEdge edgeC02C03 = new GeometryLine("edgeC02C03", Mesh.BPV_FF, c02, c03, neB, Shapes.LINEAR);
    edgesGeometryI.add(edgeC02C03);
    GeometryEdge edgeC03C04 = new GeometryLine("edgeC03C04", Mesh.BPV_FF, c03, c04, neHd, Shapes.LINEAR);
    edgesGeometryI.add(edgeC03C04);
    GeometryEdge edgeC04C05 = new GeometryLine("edgeC04C05", Mesh.BPV_FF, c04, c05, neLd, Shapes.LINEAR);
    edgesGeometryI.add(edgeC04C05);
    GeometryEdge edgeC05C06 = new GeometryLine("edgeC05C06", Mesh.BPV_FF, c05, c06, neHd, Shapes.LINEAR);
    edgesGeometryI.add(edgeC05C06);
    GeometryEdge edgeC06C07 = new GeometryLine("edgeC06C07", Mesh.BPV_FF, c06, c07, neB, Shapes.LINEAR);
    edgesGeometryI.add(edgeC06C07);
    GeometryEdge edgeC07C08 = new GeometryLine("edgeC07C08", Mesh.BPV_FF, c07, c08, neL, Shapes.LINEAR);
    edgesGeometryI.add(edgeC07C08);
    GeometryEdge edgeC08C09 = new GeometryLine("edgeC08C09", Mesh.BPV_FF, c08, c09, neH, Shapes.LINEAR);
    edgesGeometryI.add(edgeC08C09);
    GeometryEdge edgeC09C10 = new GeometryLine("edgeC09C10", Mesh.BPV_FF, c09, c10, neL, Shapes.LINEAR);
    edgesGeometryI.add(edgeC09C10);
    GeometryEdge edgeC10C11 = new GeometryLine("edgeC10C11", Mesh.BPV_FF, c10, c11, neB, Shapes.LINEAR);
    edgesGeometryI.add(edgeC10C11);
    GeometryEdge edgeC11C12 = new GeometryLine("edgeC11C12", Mesh.BPV_FF, c11, c12, neLd, Shapes.LINEAR);
    edgesGeometryI.add(edgeC11C12);
    GeometryEdge edgeC12C13 = new GeometryLine("edgeC12C13", Mesh.BPV_FF, c12, c13, neB, Shapes.LINEAR);
    edgesGeometryI.add(edgeC12C13);
    GeometryEdge edgeC13C14 = new GeometryLine("edgeC13C14", Mesh.BPV_FF, c13, c14, neL, Shapes.LINEAR);
    edgesGeometryI.add(edgeC13C14);
    GeometryEdge edgeC14C01 = new GeometryLine("edgeC14C01", Mesh.BPV_FF, c14, c01, neH, Shapes.LINEAR);
    edgesGeometryI.add(edgeC14C01);

    GeometryEdge edgeC07C16 = new GeometryLine("edgeC07C16", c07, c16, neHd, Shapes.LINEAR);
    edgesGeometryI.add(edgeC07C16);
    GeometryEdge edgeC16C10 = new GeometryLine("edgeC16C10", c16, c10, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC16C10);
    GeometryEdge edgeC05C11 = new GeometryLine("edgeC05C11", c05, c11, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC05C11);
    GeometryEdge edgeC04C12 = new GeometryLine("edgeC04C12", c04, c12, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC04C12);
    GeometryEdge edgeC02C15 = new GeometryLine("edgeC02C15", c02, c15, neHd, Shapes.LINEAR);
    edgesGeometryI.add(edgeC02C15);
    GeometryEdge edgeC15C13 = new GeometryLine("edgeC15C13", c15, c13, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC15C13);
    GeometryEdge edgeC15C04 = new GeometryLine("edgeC15C04", c15, c04, neB, Shapes.LINEAR);
    edgesGeometryI.add(edgeC15C04);
    GeometryEdge edgeC05C16 = new GeometryLine("edgeC05C16", c05, c16, neB, Shapes.LINEAR);
    edgesGeometryI.add(edgeC05C16);

    // Instantiating geometry surfaces:

    ArrayList<GeometrySurface> surfacesGeometryI = new ArrayList<GeometrySurface>();

    GeometrySurface sA = new GeometrySurface("sA", edgeC04C05, edgeC05C11, edgeC11C12, edgeC04C12, +1, +1, +1, -1);
    surfacesGeometryI.add(sA);
    GeometrySurface sB = new GeometrySurface("sB", edgeC05C16, edgeC16C10, edgeC10C11, edgeC05C11, +1, +1, +1, -1);
    surfacesGeometryI.add(sB);
    GeometrySurface sC = new GeometrySurface("sC", edgeC15C04, edgeC04C12, edgeC12C13, edgeC15C13, +1, +1, +1, -1);
    surfacesGeometryI.add(sC);
    GeometrySurface sD = new GeometrySurface("sD", edgeC06C07, edgeC07C16, edgeC05C16, edgeC05C06, +1, +1, -1, +1);
    surfacesGeometryI.add(sD);
    GeometrySurface sE = new GeometrySurface("sE", edgeC02C03, edgeC03C04, edgeC15C04, edgeC02C15, +1, +1, -1, -1);
    surfacesGeometryI.add(sE);

    // Instantiating geometry to mesh:

    BemMesh toMeshI = new BemMesh2D(model, discretizationFactor, cornersGeometryI, edgesGeometryI, surfacesGeometryI);
    bemMesh.add(toMeshI);

  }

  @Override
  public void setParticularBoundaryConditions(ArrayList<BemMesh> mesh) {

    BemModel model = mesh.get(0).getModel();
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(-0.5 * l, 0.0), Mesh.BPV_TT);
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(+0.5 * l, 0.0), Mesh.BPV_FT);

  }

  @Override
  public void setUpLoadings(ArrayList<BemMesh> mesh) {

    // (* Force load. *)

    BemModel model = mesh.get(0).getModel();

    double q = force / (ld * t);

    double[] dLoad = new double[] { 0.0, -1.0 * q };

    BEMLoadings.applyConstantLoad(dLoad, Geometry.getGeometryEdge("edgeC11C12", mesh.get(0).getEdgesGeometry()), model);

  }

  @Override
  public void activateParticularCells(BemModel model) {

    double tol = ld * 0.000001;

    double x1 = -0.5 * (ld / neLd) - tol;
    double x2 = +0.5 * (ld / neLd) + tol;
    double y1 = hd - tol;
    double y2 = hd + tol;

    for (int i = 0; i < model.getElementsList().size(); i++) {

      BemElement elem = (BemElement) model.getElementsList().get(i);

      if (elem.isInternal() && !elem.isActive()) {

        int count = 0;

        for (int j = 0; j < elem.getIncidence().size(); j++) {
          IPoint3d p = elem.getIncidence().get(j).getNode().getPoint();
          if (p.getX() > x1 && p.getX() < x2 && p.getY() > y1 && p.getY() < y2) {
            count++;
          }
        }

        if (count > 1) {

          elem.setActive(true);
          for (int j = 0; j < elem.getIncidence().size(); j++) {
            ((BemNode) elem.getIncidence().get(j).getNode()).setActive(true);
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

    model.setLabel(model.getLabel() + "_" + "l" + (int) (2 * l) + "h" + (int) h + "ld" + (int) ld + "hd" + (int) hd);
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
      double[] param = new double[] { 1e10, +0.10 * dE };
      MaterialSelector.setLinearVonMises(model, 0, dE, dNu, param);
      return true;
    }
    if (Solver.getMaterial().equals(MaterialSelector.M_SIMO_JU)
        || Solver.getMaterial().equals(MaterialSelector.M_OLIVER)) {
      double k = 30.0;
      double[] param = new double[] { (ft / Math.sqrt(dE)), 1.0, k * ft / (gf * Math.sqrt(dE)) };
      MaterialSelector.setExponentialSimoJu(model, 0, dE, dNu, param);
      return true;
    }
    if (Solver.getMaterial().equals(MaterialSelector.M_SIMO_JU_WITH_STRONG_DISCONT)
        || Solver.getMaterial().equals(MaterialSelector.M_OLIVER_WITH_STRONG_DISCONT)) {
      double[] param = new double[] { (ft / Math.sqrt(dE)), 0.0, gf };
      MaterialSelector.setExponentialForCSDASimoJu(model, 0, dE, dNu, param);
      double[] notchParam = new double[] { 1e+10 * (ft / Math.sqrt(dE)), 0.0, gf };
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
      double loadFactor = 4.0;
      IterativeStrategySelector.setUplIterativeStrategy(loadFactor, solution);
      return true;
    }
    if (Solver.getIterativeStrategy().equals(IterativeStrategySelector.STRAIN_CONTROL)) {
      double strainTotalFactor = 0.006;
      String nodeControl = "NE197";
      IVector mC = new IVector(new double[] { 1.0, 0.0, 0.0 });
      IterativeStrategySelector.setUpStrainControlIterativeStrategy(strainTotalFactor, nodeControl, mC, solution);
      return true;
    }
    return false;

  }

}
