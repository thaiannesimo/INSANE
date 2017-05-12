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
import br.ufmg.dees.insane.model.bemmodel.element.CellActivatorCriteria;
import br.ufmg.dees.insane.model.bemmodel.element.CellWithEmbeddedDiscontinuityGenerationCriteria;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
import br.ufmg.dees.insane.predefinedmodels.geometry.Geometry;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryCircle;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryCorner;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryEdge;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryLine;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometrySurface;
import br.ufmg.dees.insane.predefinedmodels.loadings.BemLoadings;
import br.ufmg.dees.insane.predefinedmodels.main.Solver;
import br.ufmg.dees.insane.predefinedmodels.meshing.Mesh;
import br.ufmg.dees.insane.predefinedmodels.meshing.Shapes;
import br.ufmg.dees.insane.predefinedmodels.meshing.StrayNodes;
import br.ufmg.dees.insane.predefinedmodels.meshingbem.BemMesh;
import br.ufmg.dees.insane.predefinedmodels.meshingbem.BemMesh2D;
import br.ufmg.dees.insane.predefinedmodels.selectors.IterativeStrategySelector;
import br.ufmg.dees.insane.predefinedmodels.selectors.MaterialSelector;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;

/**
 * A class representing a perforated strip.
 * Ref.: Aliabadi, M. H.; The Boundary Element Method - vol. 2
 *         Applications in Solids and Structures;
 *         John Wiley and Sons, 2002.
 *         Chapter 6 - page 254.
 */
public class BemPerfuratedStrip4 extends BemModelInstance {

  // ----------------------------------------------

  private static double dE = 70000.0;
  private static double dNu = 0.2;

  // ----------------------------------------------

  private static Double halfbase = 10.0;
  private static Double halfheight = 18.0;
  private static Double radius = 5.0;

  private static double q = 0.47 * 243.0;

  private static double[] matVonParams0 = new double[] { 243.0, +0.032 * dE };
  
  private static double[] matMazParams0 = new double[] { 0.00011, 0.99, 1500.0 };

  private static Double[] dispCtrlParameters = new Double[] { 5., 2., 0.051 };

  // ----------------------------------------------

  private static int numberElementsSemiCircle = 2;
  private static int numberElementsBase = 1;
  private static int numberElementsHalfHeightRight = 1;
  private static int numberElementsHalfHeightLeft = 1;

  // ----------------------------------------------

  @Override
  public void setModelIdentification(BemModel model) {

    model.setLabel(
        model.getLabel() + "_" + "b" + halfbase.intValue() + "h" 
            + halfheight.intValue() + "r" + radius.intValue());

    setFactorLessCode("" + numberElementsSemiCircle + numberElementsBase 
         + numberElementsHalfHeightRight + numberElementsHalfHeightLeft);

  }

  @Override
  public void setUpModelParameters(BemModel model) {

    BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
    pd.setFundamentalSolution(new Kelvin2DPlaneStress());
    model.setGlobalAnalysisModel(new BemPlaneStress());
    model.setCellGenCrit(new CellActivatorCriteria());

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
    if (Solver.getMaterial().equals(MaterialSelector.M_MAZARS_LEMAITRE)) {
      MaterialSelector.setExponentialMazarsLemaitre(model, 0, dE, dNu, matMazParams0);
      return true;
    }

    return false;

  }

  @Override
  public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh,
      Integer discretizationFactor) {

    if (halfheight > halfbase && numberElementsSemiCircle >= 2 
        && numberElementsSemiCircle % 2 == 0) {

      IPoint3d center = new IPoint3d(0.0, 0.0);

      ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();

      GeometryCorner ca = new GeometryCorner("a", Mesh.BPV_FT, new IPoint3d(radius, 0.0));
      GeometryCorner cb = new GeometryCorner("b", Mesh.BPV_FT, new IPoint3d(halfbase, 0.0));
      GeometryCorner cc = new GeometryCorner("c", Mesh.BPV_FF, new IPoint3d(halfbase, halfbase));
      GeometryCorner cd = new GeometryCorner("d", Mesh.BPV_FF, new IPoint3d(halfbase, halfheight));
      GeometryCorner ce = new GeometryCorner("e", Mesh.BPV_TF, new IPoint3d(0.0, halfheight));
      GeometryCorner cf = new GeometryCorner("f", Mesh.BPV_TF, new IPoint3d(0.0, halfbase));
      GeometryCorner cg = new GeometryCorner("g", Mesh.BPV_TF, new IPoint3d(0.0, radius));
      GeometryCorner ch = new GeometryCorner("h", Mesh.BPV_FF,
          new IPoint3d(radius * Math.cos(Math.PI / 4.0), radius * Math.sin(Math.PI / 4.0)));

      cornersGeometryI.add(ca);
      cornersGeometryI.add(cb);
      cornersGeometryI.add(cc);
      cornersGeometryI.add(cd);
      cornersGeometryI.add(ce);
      cornersGeometryI.add(cf);
      cornersGeometryI.add(cg);
      cornersGeometryI.add(ch);

      ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();

      GeometryEdge eab = new GeometryLine("eab", Mesh.BPV_FT, ca, cb, 
          numberElementsBase, Shapes.LINEAR);
      GeometryEdge ebc = new GeometryLine("ebc", Mesh.BPV_FF, cb, cc, 
          numberElementsSemiCircle / 2, Shapes.LINEAR);
      GeometryEdge ecd = new GeometryLine("ecd", Mesh.BPV_FF, cc, cd, 
          numberElementsHalfHeightRight, Shapes.LINEAR);
      GeometryEdge ede = new GeometryLine("ede", Mesh.BPV_FF, cd, ce, 
          numberElementsSemiCircle / 2, Shapes.LINEAR);
      GeometryEdge eef = new GeometryLine("eef", Mesh.BPV_TF, ce, cf, 
          numberElementsHalfHeightLeft, Shapes.LINEAR);
      GeometryEdge efg = new GeometryLine("efg", Mesh.BPV_TF, cf, cg, 
          numberElementsBase, Shapes.LINEAR);
      GeometryEdge egh = new GeometryCircle("egh", Mesh.BPV_FF, cg, ch, radius, center, 
          Math.PI / 2.0, Math.PI / 4.0, numberElementsSemiCircle / 2, Shapes.LINEAR);
      GeometryEdge eha = new GeometryCircle("eha", Mesh.BPV_FF, ch, ca, radius, center, 
          Math.PI / 4.0, 0.0, numberElementsSemiCircle / 2, Shapes.LINEAR);

      GeometryEdge iecf = new GeometryLine("edgeCF", cc, cf, 
          numberElementsSemiCircle / 2, Shapes.LINEAR);
      GeometryEdge iech = new GeometryLine("ech", cc, ch, 
          numberElementsBase, Shapes.LINEAR);

      edgesGeometryI.add(eab);
      edgesGeometryI.add(ebc);
      edgesGeometryI.add(ecd);
      edgesGeometryI.add(ede);
      edgesGeometryI.add(eef);
      edgesGeometryI.add(efg);
      edgesGeometryI.add(egh);
      edgesGeometryI.add(eha);

      edgesGeometryI.add(iecf);
      edgesGeometryI.add(iech);

      ArrayList<GeometrySurface> surfacesGeometryI = new ArrayList<GeometrySurface>();

      GeometrySurface internalFacehabc = new GeometrySurface("surfhabc", 
          eha, eab, ebc, iech, +1, +1, +1, +1);
      GeometrySurface internalFacecdef = new GeometrySurface("surfcdef", 
          ecd, ede, eef, iecf, +1, +1, +1, -1);
      GeometrySurface internalFacecfgh = new GeometrySurface("surfcfgh", 
          iecf, efg, egh, iech, +1, +1, +1, -1);

      surfacesGeometryI.add(internalFacehabc);
      surfacesGeometryI.add(internalFacecdef);
      surfacesGeometryI.add(internalFacecfgh);

      BemMesh boundaryI = new BemMesh2D(model, discretizationFactor, 
          cornersGeometryI, edgesGeometryI, surfacesGeometryI);

      // ------------------------------------

      bemMesh.add(boundaryI);

    }

  }

  @Override
  public void setUpLoadings(ArrayList<BemMesh> bemMesh) {

    BemModel model = bemMesh.get(0).getModel();
    ArrayList<GeometryEdge> boundaryGeometry = bemMesh.get(0).getEdgesGeometry();

    // ------------------------------------

    double[] dload1 = new double[] { 0.0, q };
    BemLoadings.applyConstantLoad(dload1, 
        Geometry.getGeometryEdge("ede", boundaryGeometry), model);

    // ------------------------------------

  }

  @Override
  public void setUpInternalControlNodesForTests(BemModel model) {

    ArrayList<GeometryEdge> internalNodesGeometricElements = new ArrayList<GeometryEdge>();

    double alpha = Math.PI / 4.0;
    IPoint3d rad = new IPoint3d(radius * Math.cos(alpha), radius * Math.sin(alpha));
    IPoint3d sec = new IPoint3d(2.5 * radius * Math.cos(alpha), 2.5 * radius * Math.sin(alpha));

    internalNodesGeometricElements.add(new GeometryLine("P", rad, sec));

    StrayNodes.meshGeometricElementsForInternalControlPoints(
        3, 10, model, internalNodesGeometricElements);

  }

  @Override
  public boolean setIterativeStrategyParameters(StaticEquilibriumPath solution) {

    if (Solver.getIterativeStrategy().equals(IterativeStrategySelector.DISPLACEMENT_CONTROL)) {
      IterativeStrategySelector
        .setUpDisplacementControlIterativeStrategy(solution, dispCtrlParameters);
      return true;
    }

    return false;

  }

  @Override
  public boolean setIterativeStrategyElasticJumpStartParameters(StaticEquilibriumPath solution) {

    if (Solver.getIterativeStrategy().equals(IterativeStrategySelector.LOAD_CONTROL)) {
      double elasticLoadFactor = 0.47;
      IterativeStrategySelector.setUpJumpStartValue(elasticLoadFactor, solution);
      return true;
    }

    return false;
  }

  // -------------------------------------------------------------------------------------------
  // -------------------------------------------------------------------------------------------
  // -------------------------------------------------------------------------------------------

  /**
   * @param pdE A double.
   * @param pdNu A double.
   * @param pmatvonParameters A double.
   * @param pmatmazParameters A double.
   */
  public static void setModelMaterialParameters(double pdE, double pdNu, double[] pmatvonParameters,
      double[] pmatmazParameters) {

    dE = pdE;
    dNu = pdNu;
    matVonParams0 = pmatvonParameters;
    matMazParams0 = pmatmazParameters;

  }

  /**
   * @param phalfbase A double.
   * @param phalfheight A double.
   * @param pradius A double.
   */
  public static void setModelDimensionsParameters(double phalfbase, 
      double phalfheight, double pradius) {

    halfbase = phalfbase;
    halfheight = phalfheight;
    radius = pradius;

  }

  /**
   * @param pnumberElementsSemiCircle A int.
   * @param pnumberElementsBase A int.
   * @param pnumberElementsHalfHeightRight A int.
   * @param pnumberElementsHalfHeightLeft A int.
   */
  public static void setModelDircretizationParameters(int pnumberElementsSemiCircle, 
      int pnumberElementsBase, int pnumberElementsHalfHeightRight, 
      int pnumberElementsHalfHeightLeft) {

    numberElementsSemiCircle = pnumberElementsSemiCircle;
    numberElementsBase = pnumberElementsBase;
    numberElementsHalfHeightRight = pnumberElementsHalfHeightRight;
    numberElementsHalfHeightLeft = pnumberElementsHalfHeightLeft;

  }

  /**
   * @param node A double.
   * @param direction A double.
   * @param value A double.
   */
  public static void setModelDispCtrlParameters(double node, double direction, double value) {

    dispCtrlParameters = new Double[] { node, direction, value };

  }

  /**
   * @param pq A double.
   */
  public static void setModelLoadParameters(double pq) {

    q = pq;

  }

}
