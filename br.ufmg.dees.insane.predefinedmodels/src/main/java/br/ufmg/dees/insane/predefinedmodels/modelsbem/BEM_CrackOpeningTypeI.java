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
public class BEM_CrackOpeningTypeI extends BEMModelInstance {

  private static double dE = 31000.0;
  private static double dNu = 0.2;

  private static double ft = 3.0;
  private static double gf = 0.08;

  private static double l = 120.0;
  private static double h = 60.0;
  private static double s = 10.0;
  private static double a = 30.0;

  private static int nunLessElemL = 41;
  private static int nunLessElemH = 3;
  private static int nunLessElemS = 1;
  private static int nunLessElemA = 1;

  private static double q = 1.0;

  private static Double[] dispCtrlParameters = new Double[] { 6., 2., 0.01 };

  private static double[] matVonParams0 = new double[] { 1000.0, +0.10 * dE };

  private static String[] particElem = new String[] { "E132" };

  private static int[][] initDiscontElemEdges = new int[][] { { 3, 0 } };

  private static double[] initDiscontPositions = new double[] { 0.5 };

  // ---------------------------------------------------------------------------------------------------------------
  // ---------------------------------------------------------------------------------------------------------------
  // ---------------------------------------------------------------------------------------------------------------

  @Override
  public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh,
      Integer discretizationFactor) {

    // Instantiating geometry corners:

    ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();

    GeometryCorner c1 = new GeometryCorner("c1", Mesh.BPV_FF, new IPoint3d(0.0 * l, -0.5 * h));
    cornersGeometryI.add(c1);
    GeometryCorner c2 = new GeometryCorner("c2", Mesh.BPV_TT, new IPoint3d(1.0 * l, -0.5 * h));
    cornersGeometryI.add(c2);
    GeometryCorner c3 = new GeometryCorner("c3", Mesh.BPV_TT, new IPoint3d(1.0 * l, +0.5 * h));
    cornersGeometryI.add(c3);
    GeometryCorner c4 = new GeometryCorner("c4", Mesh.BPV_FF, new IPoint3d(0.0 * l, +0.5 * h));
    cornersGeometryI.add(c4);

    GeometryCorner c5 = new GeometryCorner("c5", Mesh.BPV_FF, new IPoint3d(0.0 * l, +0.5 * s));
    cornersGeometryI.add(c5);
    GeometryCorner c6 = new GeometryCorner("c6", Mesh.BPV_FF, new IPoint3d(1.0 * a, +0.5 * s));
    cornersGeometryI.add(c6);
    GeometryCorner c7 = new GeometryCorner("c7", Mesh.BPV_FF, new IPoint3d(1.0 * a, -0.5 * s));
    cornersGeometryI.add(c7);
    GeometryCorner c8 = new GeometryCorner("c8", Mesh.BPV_FF, new IPoint3d(0.0 * l, -0.5 * s));
    cornersGeometryI.add(c8);

    GeometryCorner c9 = new GeometryCorner("c9", Mesh.BPV_FF, new IPoint3d(1.0 * a, -0.5 * h));
    cornersGeometryI.add(c9);
    GeometryCorner c10 = new GeometryCorner("c10", Mesh.BPV_TT, new IPoint3d(1.0 * l, -0.5 * s));
    cornersGeometryI.add(c10);
    GeometryCorner c11 = new GeometryCorner("c11", Mesh.BPV_TT, new IPoint3d(1.0 * l, +0.5 * s));
    cornersGeometryI.add(c11);
    GeometryCorner c12 = new GeometryCorner("c12", Mesh.BPV_FF, new IPoint3d(1.0 * a, +0.5 * h));
    cornersGeometryI.add(c12);

    // Instantiating geometry edges:

    ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();

    GeometryEdge edgeC1C9 = new GeometryLine("edgeC1C9", Mesh.BPV_FF, c1, c9, nunLessElemA, Shapes.LINEAR);
    edgesGeometryI.add(edgeC1C9);
    GeometryEdge edgeC9C2 = new GeometryLine("edgeC9C2", Mesh.BPV_FF, c9, c2, (nunLessElemL - nunLessElemA),
        Shapes.LINEAR);
    edgesGeometryI.add(edgeC9C2);
    GeometryEdge edgeC2C10 = new GeometryLine("edgeC2C10", Mesh.BPV_TT, c2, c10, (nunLessElemH - nunLessElemS) / 2,
        Shapes.LINEAR);
    edgesGeometryI.add(edgeC2C10);
    GeometryEdge edgeC10C11 = new GeometryLine("edgeC10C11", Mesh.BPV_TT, c10, c11, nunLessElemS, Shapes.LINEAR);
    edgesGeometryI.add(edgeC10C11);
    GeometryEdge edgeC11C3 = new GeometryLine("edgeC11C3", Mesh.BPV_TT, c11, c3, (nunLessElemH - nunLessElemS) / 2,
        Shapes.LINEAR);
    edgesGeometryI.add(edgeC11C3);
    GeometryEdge edgeC3C12 = new GeometryLine("edgeC3C12", Mesh.BPV_FF, c3, c12, (nunLessElemL - nunLessElemA),
        Shapes.LINEAR);
    edgesGeometryI.add(edgeC3C12);
    GeometryEdge edgeC12C4 = new GeometryLine("edgeC12C4", Mesh.BPV_FF, c12, c4, nunLessElemA, Shapes.LINEAR);
    edgesGeometryI.add(edgeC12C4);
    GeometryEdge edgeC4C5 = new GeometryLine("edgeC4C5", Mesh.BPV_FF, c4, c5, (nunLessElemH - nunLessElemS) / 2,
        Shapes.LINEAR);
    edgesGeometryI.add(edgeC4C5);
    GeometryEdge edgeC5C6 = new GeometryLine("edgeC5C6", Mesh.BPV_FF, c5, c6, nunLessElemA, Shapes.LINEAR);
    edgesGeometryI.add(edgeC5C6);
    GeometryEdge edgeC6C7 = new GeometryLine("edgeC6C7", Mesh.BPV_FF, c6, c7, nunLessElemS, Shapes.LINEAR);
    edgesGeometryI.add(edgeC6C7);
    GeometryEdge edgeC7C8 = new GeometryLine("edgeC7C8", Mesh.BPV_FF, c7, c8, nunLessElemA, Shapes.LINEAR);
    edgesGeometryI.add(edgeC7C8);
    GeometryEdge edgeC8C1 = new GeometryLine("edgeC8C1", Mesh.BPV_FF, c8, c1, (nunLessElemH - nunLessElemS) / 2,
        Shapes.LINEAR);
    edgesGeometryI.add(edgeC8C1);

    GeometryEdge edgeC9C7 = new GeometryLine("edgeC9C7", c9, c7, (nunLessElemH - nunLessElemS) / 2, Shapes.LINEAR);
    edgesGeometryI.add(edgeC9C7);
    GeometryEdge edgeC6C12 = new GeometryLine("edgeC6C12", c6, c12, (nunLessElemH - nunLessElemS) / 2, Shapes.LINEAR);
    edgesGeometryI.add(edgeC6C12);
    GeometryEdge edgeC7C10 = new GeometryLine("edgeC7C10", c7, c10, (nunLessElemL - nunLessElemA), Shapes.LINEAR);
    edgesGeometryI.add(edgeC7C10);
    GeometryEdge edgeC6C11 = new GeometryLine("edgeC6C11", c6, c11, (nunLessElemL - nunLessElemA), Shapes.LINEAR);
    edgesGeometryI.add(edgeC6C11);

    // Instantiating geometry surfaces:

    ArrayList<GeometrySurface> surfacesGeometryI = new ArrayList<GeometrySurface>();

    GeometrySurface iSurfaceA = new GeometrySurface("iSurfaceA", edgeC1C9, edgeC9C7, edgeC7C8, edgeC8C1, +1, +1, +1,
        +1);
    surfacesGeometryI.add(iSurfaceA);
    GeometrySurface iSurfaceB = new GeometrySurface("iSurfaceB", edgeC9C2, edgeC2C10, edgeC7C10, edgeC9C7, +1, +1, -1,
        -1);
    surfacesGeometryI.add(iSurfaceB);
    GeometrySurface iSurfaceC = new GeometrySurface("iSurfaceC", edgeC7C10, edgeC10C11, edgeC6C11, edgeC6C7, +1, +1, -1,
        +1);
    surfacesGeometryI.add(iSurfaceC);
    GeometrySurface iSurfaceD = new GeometrySurface("iSurfaceD", edgeC6C11, edgeC11C3, edgeC3C12, edgeC6C12, +1, +1, +1,
        -1);
    surfacesGeometryI.add(iSurfaceD);
    GeometrySurface iSurfaceE = new GeometrySurface("iSurfaceE", edgeC5C6, edgeC6C12, edgeC12C4, edgeC4C5, +1, +1, +1,
        +1);
    surfacesGeometryI.add(iSurfaceE);

    // Instantiating geometry to mesh:

    BemMesh toMeshI = new BemMesh2D(model, discretizationFactor, cornersGeometryI, edgesGeometryI, surfacesGeometryI);
    bemMesh.add(toMeshI);

  }

  @Override
  public void setUpLoadings(ArrayList<BemMesh> mesh) {

    BemModel model = mesh.get(0).getModel();

    BEMLoadings.applyConstantLoad(new double[] { 0.0, +q },
        Geometry.getGeometryEdge("edgeC4C5", mesh.get(0).getEdgesGeometry()), model);
    BEMLoadings.applyConstantLoad(new double[] { 0.0, -q },
        Geometry.getGeometryEdge("edgeC8C1", mesh.get(0).getEdgesGeometry()), model);

  }

  @Override
  public void activateParticularCells(BemModel model) {

    for (int i = 0; i < particElem.length; i++) {

      BemElement be = model.getElementByLabel(particElem[i]);

      if (be.isInternal() && !be.isActive()) {

        be.setActive(true);

        for (int j = 0; j < be.getIncidence().size(); j++) {
          ((BemNode) be.getIncidence().get(j).getNode()).setActive(true);
        }

        if (be instanceof BemElementWithEmbeddedDiscont) {

          ArrayList<ElementNode> initDiscontEdge = new ArrayList<ElementNode>();
          initDiscontEdge.add(be.getIncidence().get(initDiscontElemEdges[i][0]));
          initDiscontEdge.add(be.getIncidence().get(initDiscontElemEdges[i][1]));
          ((BemElementWithEmbeddedDiscont) be).setGeomIncOfDiscontInitialEdge(initDiscontEdge);
          ((BemElementWithEmbeddedDiscont) be).setInitDiscontPos(initDiscontPositions[i]);

        }

      }

    }

  }

  // ---------------------------------------------------------------------------------------------------------------
  // ---------------------------------------------------------------------------------------------------------------
  // ---------------------------------------------------------------------------------------------------------------

  @Override
  public void setModelIdentification(BemModel model) {

    model.setLabel(model.getLabel() + "_" + "b" + l + "h" + h + "s" + s + "a" + a);
    setFactorLessCode("" + nunLessElemL + nunLessElemH + nunLessElemS + nunLessElemA);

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
      MaterialSelector.setLinearVonMises(model, 0, dE, dNu, matVonParams0);
      return true;
    }
    if (Solver.getMaterial().equals(MaterialSelector.M_SIMO_JU_WITH_STRONG_DISCONT)) {
      double[] param = new double[] { (ft / Math.sqrt(dE)), 0.0, gf };
      MaterialSelector.setExponentialForCSDASimoJu(model, 0, dE, dNu, param);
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
