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
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryCircle;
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

/** This class represents the diametral compression test. */
public class BEM_CSDA_ex04 extends BEMModelInstance {

  private static double dE = 219273.6202;
  private static double dNu = 0.2;

  private static double ft = 21.22066;
  private static double gf = 0.05;

  private static double r = 7.5;
  private static double w = 0.5;
  private static double b = 0.5;
  private static double a = Math.PI / 30.0;
  private static double t = 30.0;

  private static double rMesh = 0.97 * r;
  private static double arcLoad = 0.06;

  private static int neR = 15;
  private static int neW = 1;
  private static int neB = 1;
  private static int neAngBound = 30;
  private static int neHorBound = 12;
  private static int neLoad = 2;

  private static double force = 15000.0;

  private static Double[] dispCtrlParameters = new Double[] { 6., 1., +0.01 };

  // ---------------------------------------------------------------------------------------------------------------
  // ---------------------------------------------------------------------------------------------------------------
  // ---------------------------------------------------------------------------------------------------------------

  @Override
  public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh,
      Integer discretizationFactor) {

    IPoint3d center = new IPoint3d(0.0, 0.0);

    double theta = Math.asin(0.5 * w / r);

    // Instantiating geometry corners:

    ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();

    GeometryCorner c01 = new GeometryCorner("c01", Mesh.BPV_TT, new IPoint3d(-1.0 * r, 0.0));
    cornersGeometryI.add(c01);
    GeometryCorner c02 = new GeometryCorner("c02", Mesh.BPV_FT, new IPoint3d(-0.5 * w - b, 0.0));
    cornersGeometryI.add(c02);
    GeometryCorner c03 = new GeometryCorner("c03", Mesh.BPV_FT, new IPoint3d(-0.5 * w, 0.0));
    cornersGeometryI.add(c03);
    GeometryCorner c04 = new GeometryCorner("c04", Mesh.BPV_FT, new IPoint3d(+0.5 * w, 0.0));
    cornersGeometryI.add(c04);
    GeometryCorner c05 = new GeometryCorner("c05", Mesh.BPV_FT, new IPoint3d(+0.5 * w + b, 0.0));
    cornersGeometryI.add(c05);
    GeometryCorner c06 = new GeometryCorner("c06", Mesh.BPV_FT, new IPoint3d(+1.0 * r, 0.0));
    cornersGeometryI.add(c06);
    GeometryCorner c07 = new GeometryCorner("c07", Mesh.BPV_FF,
        new IPoint3d(r * Math.cos(0.5 * Math.PI - a), r * Math.sin(0.5 * Math.PI - a)));
    cornersGeometryI.add(c07);
    GeometryCorner c08 = new GeometryCorner("c08", Mesh.BPV_FF,
        new IPoint3d(r * Math.cos(0.5 * (Math.PI - arcLoad)), r * Math.sin(0.5 * (Math.PI - arcLoad))));
    cornersGeometryI.add(c08);
    GeometryCorner c09 = new GeometryCorner("c09", Mesh.BPV_FF,
        new IPoint3d(r * Math.cos(0.5 * (Math.PI + arcLoad)), r * Math.sin(0.5 * (Math.PI + arcLoad))));
    cornersGeometryI.add(c09);
    GeometryCorner c10 = new GeometryCorner("c10", Mesh.BPV_FF,
        new IPoint3d(r * Math.cos(0.5 * Math.PI + a), r * Math.sin(0.5 * Math.PI - a)));
    cornersGeometryI.add(c10);

    GeometryCorner c11 = new GeometryCorner("c11",
        new IPoint3d(rMesh * Math.cos(0.5 * Math.PI - a), rMesh * Math.sin(0.5 * Math.PI - a)));
    cornersGeometryI.add(c11);
    GeometryCorner c12 = new GeometryCorner("c12",
        new IPoint3d(rMesh * Math.cos(0.5 * Math.PI - theta), rMesh * Math.sin(0.5 * Math.PI - theta)));
    cornersGeometryI.add(c12);
    GeometryCorner c13 = new GeometryCorner("c13",
        new IPoint3d(rMesh * Math.cos(0.5 * Math.PI + theta), rMesh * Math.sin(0.5 * Math.PI + theta)));
    cornersGeometryI.add(c13);
    GeometryCorner c14 = new GeometryCorner("c14",
        new IPoint3d(rMesh * Math.cos(0.5 * Math.PI + a), rMesh * Math.sin(0.5 * Math.PI - a)));
    cornersGeometryI.add(c14);

    // Instantiating geometry edges:

    ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();

    GeometryEdge edgeC01C02 = new GeometryLine("edgeC01C02", Mesh.BPV_FT, c01, c02, neHorBound, Shapes.LINEAR);
    edgesGeometryI.add(edgeC01C02);
    GeometryEdge edgeC02C03 = new GeometryLine("edgeC02C03", Mesh.BPV_FT, c02, c03, neB, Shapes.LINEAR);
    edgesGeometryI.add(edgeC02C03);
    GeometryEdge edgeC03C04 = new GeometryLine("edgeC03C04", Mesh.BPV_FT, c03, c04, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC03C04);
    GeometryEdge edgeC04C05 = new GeometryLine("edgeC04C05", Mesh.BPV_FT, c04, c05, neB, Shapes.LINEAR);
    edgesGeometryI.add(edgeC04C05);
    GeometryEdge edgeC05C06 = new GeometryLine("edgeC05C06", Mesh.BPV_FT, c05, c06, neHorBound, Shapes.LINEAR);
    edgesGeometryI.add(edgeC05C06);
    GeometryEdge edgeC06C07 = new GeometryCircle("edgeC06C07", Mesh.BPV_FF, c06, c07, r, center, 0.0, 0.5 * Math.PI - a,
        neAngBound, Shapes.LINEAR);
    edgesGeometryI.add(edgeC06C07);
    GeometryEdge edgeC07C08 = new GeometryCircle("edgeC07C08", Mesh.BPV_FF, c07, c08, r, center, 0.5 * Math.PI - a,
        0.5 * (Math.PI - arcLoad), neB, Shapes.LINEAR);
    edgesGeometryI.add(edgeC07C08);
    GeometryEdge edgeC08C09 = new GeometryCircle("edgeC08C09", Mesh.BPV_FF, c08, c09, r, center,
        0.5 * (Math.PI - arcLoad), 0.5 * (Math.PI + arcLoad), neLoad, Shapes.LINEAR);
    edgesGeometryI.add(edgeC08C09);
    GeometryEdge edgeC09C10 = new GeometryCircle("edgeC09C10", Mesh.BPV_FF, c09, c10, r, center,
        0.5 * (Math.PI + arcLoad), 0.5 * Math.PI + a, neB, Shapes.LINEAR);
    edgesGeometryI.add(edgeC09C10);
    GeometryEdge edgeC10C01 = new GeometryCircle("edgeC10C01", Mesh.BPV_FF, c10, c01, r, center, 0.5 * Math.PI + a,
        Math.PI, neAngBound, Shapes.LINEAR);
    edgesGeometryI.add(edgeC10C01);

    GeometryEdge edgeC02C14 = new GeometryLine("edgeC02C14", c02, c14, neR, Shapes.LINEAR);
    edgesGeometryI.add(edgeC02C14);
    GeometryEdge edgeC03C13 = new GeometryLine("edgeC03C13", c03, c13, neR, Shapes.LINEAR);
    edgesGeometryI.add(edgeC03C13);
    GeometryEdge edgeC04C12 = new GeometryLine("edgeC04C12", c04, c12, neR, Shapes.LINEAR);
    edgesGeometryI.add(edgeC04C12);
    GeometryEdge edgeC05C11 = new GeometryLine("edgeC05C11", c05, c11, neR, Shapes.LINEAR);
    edgesGeometryI.add(edgeC05C11);
    GeometryEdge edgeC11C12 = new GeometryCircle("edgeC11C12", c11, c12, rMesh, center, 0.5 * Math.PI - a,
        0.5 * Math.PI - theta, neB, Shapes.LINEAR);
    edgesGeometryI.add(edgeC11C12);
    GeometryEdge edgeC12C13 = new GeometryCircle("edgeC12C13", c12, c13, rMesh, center, 0.5 * Math.PI - theta,
        0.5 * Math.PI + theta, neW, Shapes.LINEAR);
    edgesGeometryI.add(edgeC12C13);
    GeometryEdge edgeC13C14 = new GeometryCircle("edgeC13C14", c13, c14, rMesh, center, 0.5 * Math.PI + theta,
        0.5 * Math.PI + a, neB, Shapes.LINEAR);
    edgesGeometryI.add(edgeC13C14);

    // Instantiating geometry surfaces:

    ArrayList<GeometrySurface> surfacesGeometryI = new ArrayList<GeometrySurface>();

    GeometrySurface sA = new GeometrySurface("sA", edgeC03C04, edgeC04C12, edgeC12C13, edgeC03C13, +1, +1, +1, -1);
    surfacesGeometryI.add(sA);
    GeometrySurface sB = new GeometrySurface("sB", edgeC02C03, edgeC03C13, edgeC13C14, edgeC02C14, +1, +1, +1, -1);
    surfacesGeometryI.add(sB);
    GeometrySurface sC = new GeometrySurface("sC", edgeC04C05, edgeC05C11, edgeC11C12, edgeC04C12, +1, +1, +1, -1);
    surfacesGeometryI.add(sC);

    // Instantiating geometry to mesh:

    BemMesh toMeshI = new BemMesh2D(model, discretizationFactor, cornersGeometryI, edgesGeometryI, surfacesGeometryI);
    bemMesh.add(toMeshI);

  }

  @Override
  public void setParticularBoundaryConditions(ArrayList<BemMesh> mesh) {

    BemModel model = mesh.get(0).getModel();
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(-1.0 * r, 0.0), Mesh.BPV_TT);

  }

  @Override
  public void setUpLoadings(ArrayList<BemMesh> mesh) {

    BemModel model = mesh.get(0).getModel();

    // double arc = 2.0 * Math.asin(0.5 * w / r) * r;

    double q = force / (arcLoad * r * t);

    double[] dLoad = new double[] { 0.0, -1.0 * q };

    BEMLoadings.applyConstantLoad(dLoad, Geometry.getGeometryEdge("edgeC08C09", mesh.get(0).getEdgesGeometry()), model);

  }

  @Override
  public void activateParticularCells(BemModel model) {

    double tol = w * 0.00001;

    double x1 = (-0.5 * (w / neW)) - tol;
    double x2 = (+0.5 * (w / neW)) + tol;
    double y1 = 0.0 - tol;
    double y2 = 0.0 + tol;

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

    model.setLabel(model.getLabel() + "_" + "r" + (int) r + "w" + (int) w);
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
    if (Solver.getMaterial().equals(MaterialSelector.M_SIMO_JU)
        || Solver.getMaterial().equals(MaterialSelector.M_OLIVER)) {
      double k = 20.0;
      double[] param = new double[] { (ft / Math.sqrt(dE)), 1.0, k * ft / (gf * Math.sqrt(dE)) };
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
    return false;

  }

}
