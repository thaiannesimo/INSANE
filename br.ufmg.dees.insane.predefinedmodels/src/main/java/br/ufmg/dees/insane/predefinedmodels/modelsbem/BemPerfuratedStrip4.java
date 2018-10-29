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

/**  */
public class BemPerfuratedStrip4 extends BemModelInstance {

  // ----------------------------------------------

  private static double dE = 20000.0;
  private static double dNu = 0.2;
  
  private static double ft = 2.0;
  private static double gf = 0.075;
  private static double chLength = 25.0;

  // ----------------------------------------------

  private static Double halfbase = 100.0;
  private static Double halfheight = 180.0;
  private static Double radius = 50.0;
  private static double width = 20.0;

  private static double q = 1000. / (halfbase * width);

  private static double[] matVonParams0 = new double[] { 0.75, +0.10 * dE };
  private static double[] matMazParams0 = new double[] { 0.00011, 0.99, 1500.0 };

  private static Double[] dispCtrlParameters = new Double[] { 5., 2., 0.2 };

  // ----------------------------------------------

  private static int numberElementsSemiCircle = 2;
  private static int numberElementsBase = 1;
  private static int numberElementsHalfHeightRight = 1;
  private static int numberElementsHalfHeightLeft = 1;

  // ----------------------------------------------

  @Override
  public void setModelIdentification(BemModel model) {

    model.setLabel(
        model.getLabel() + "_" + "b" + halfbase.intValue() + "h" + halfheight.intValue() + "r" + radius.intValue());

    setFactorLessCode("" + numberElementsSemiCircle + numberElementsBase + numberElementsHalfHeightRight
        + numberElementsHalfHeightLeft);

  }

  @Override
  public void setUpModelParameters(BemModel model) {

    BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
    pd.setFundamentalSolution(new Kelvin2DPlaneStress());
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
    if (Solver.getMaterial().equals(MaterialSelector.M_MAZARS_LEMAITRE)) {
      MaterialSelector.setExponentialMazarsLemaitre(model, 0, dE, dNu, matMazParams0);
      return true;
    }
    if (Solver.getMaterial().equals(MaterialSelector.M_SIMO_JU) 
        || Solver.getMaterial().equals(MaterialSelector.M_OLIVER)) {
      double[] matParams = new double[] { ft / Math.sqrt(dE), 1.0, 
          chLength * ft / (gf * Math.sqrt(dE)) };
      MaterialSelector.setExponentialSimoJu(model, 0, dE, dNu, matParams);
      return true;
    }

    return false;

  }

  @Override
  public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh,
      Integer discretizationFactor) {

    if (halfheight > halfbase && numberElementsSemiCircle >= 2 && numberElementsSemiCircle % 2 == 0) {

      IPoint3d center = new IPoint3d(0.0, 0.0);

      ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();

      GeometryCorner a = new GeometryCorner("a", Mesh.BPV_FT, new IPoint3d(radius, 0.0));
      GeometryCorner b = new GeometryCorner("b", Mesh.BPV_FT, new IPoint3d(halfbase, 0.0));
      GeometryCorner c = new GeometryCorner("c", Mesh.BPV_FF, new IPoint3d(halfbase, halfbase));
      GeometryCorner d = new GeometryCorner("d", Mesh.BPV_FF, new IPoint3d(halfbase, halfheight));
      GeometryCorner e = new GeometryCorner("e", Mesh.BPV_TF, new IPoint3d(0.0, halfheight));
      GeometryCorner f = new GeometryCorner("f", Mesh.BPV_TF, new IPoint3d(0.0, halfbase));
      GeometryCorner g = new GeometryCorner("g", Mesh.BPV_TF, new IPoint3d(0.0, radius));
      GeometryCorner h = new GeometryCorner("h", Mesh.BPV_FF,
          new IPoint3d(radius * Math.cos(Math.PI / 4.0), radius * Math.sin(Math.PI / 4.0)));

      cornersGeometryI.add(a);
      cornersGeometryI.add(b);
      cornersGeometryI.add(c);
      cornersGeometryI.add(d);
      cornersGeometryI.add(e);
      cornersGeometryI.add(f);
      cornersGeometryI.add(g);
      cornersGeometryI.add(h);

      ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();

      GeometryEdge edgeAB = new GeometryLine("edgeAB", Mesh.BPV_FT, a, b, numberElementsBase, Shapes.LINEAR);
      GeometryEdge edgeBC = new GeometryLine("edgeBC", Mesh.BPV_FF, b, c, numberElementsSemiCircle / 2, Shapes.LINEAR);
      GeometryEdge edgeCD = new GeometryLine("edgeCD", Mesh.BPV_FF, c, d, numberElementsHalfHeightRight, Shapes.LINEAR);
      GeometryEdge edgeDE = new GeometryLine("edgeDE", Mesh.BPV_FF, d, e, numberElementsSemiCircle / 2, Shapes.LINEAR);
      GeometryEdge edgeEF = new GeometryLine("edgeEF", Mesh.BPV_TF, e, f, numberElementsHalfHeightLeft, Shapes.LINEAR);
      GeometryEdge edgeFG = new GeometryLine("edgeFG", Mesh.BPV_TF, f, g, numberElementsBase, Shapes.LINEAR);
      GeometryEdge edgeGH = new GeometryCircle("edgeGH", Mesh.BPV_FF, g, h, radius, center, Math.PI / 2.0,
          Math.PI / 4.0, numberElementsSemiCircle / 2, Shapes.LINEAR);
      GeometryEdge edgeHA = new GeometryCircle("edgeHA", Mesh.BPV_FF, h, a, radius, center, Math.PI / 4.0, 0.0,
          numberElementsSemiCircle / 2, Shapes.LINEAR);

      //--------------------------------------------------------
      // For complete domain division by cells:
      GeometryEdge internalEdgeCF = new GeometryLine("edgeCF", c, f, numberElementsSemiCircle / 2, Shapes.LINEAR);
      //--------------------------------------------------------
      GeometryEdge internalEdgeCH = new GeometryLine("edgeCH", c, h, numberElementsBase, Shapes.LINEAR);
      

      edgesGeometryI.add(edgeAB);
      edgesGeometryI.add(edgeBC);
      edgesGeometryI.add(edgeCD);
      edgesGeometryI.add(edgeDE);
      edgesGeometryI.add(edgeEF);
      edgesGeometryI.add(edgeFG);
      edgesGeometryI.add(edgeGH);
      edgesGeometryI.add(edgeHA);

      //--------------------------------------------------------
      // For complete domain division by cells:
      edgesGeometryI.add(internalEdgeCF);
      //--------------------------------------------------------
      edgesGeometryI.add(internalEdgeCH);

      ArrayList<GeometrySurface> surfacesGeometryI = new ArrayList<GeometrySurface>();

      GeometrySurface internalFaceHABC = new GeometrySurface("faceHABC", edgeHA, edgeAB, edgeBC, internalEdgeCH, +1, +1,
          +1, +1);
      //--------------------------------------------------------
      // For complete domain division by cells:
      GeometrySurface internalFaceCDEF = new GeometrySurface("faceCDEF",
      edgeCD, edgeDE, edgeEF, internalEdgeCF, +1, +1, +1, -1);
      GeometrySurface internalFaceCFGH = new GeometrySurface("faceCFGH",
      internalEdgeCF, edgeFG, edgeGH, internalEdgeCH, +1, +1, +1, -1);
      //--------------------------------------------------------

      surfacesGeometryI.add(internalFaceHABC);
      //--------------------------------------------------------
      // For complete domain division by cells:
      surfacesGeometryI.add(internalFaceCDEF);
      surfacesGeometryI.add(internalFaceCFGH);
      //--------------------------------------------------------

      BemMesh boundaryI = new BemMesh2D(model, discretizationFactor, cornersGeometryI, edgesGeometryI,
          surfacesGeometryI);

      // ------------------------------------

      bemMesh.add(boundaryI);

    }

  }

  @Override
  public void setUpLoadings(ArrayList<BemMesh> bemMesh) {

    BemModel model = bemMesh.get(0).getModel();
    ArrayList<GeometryEdge> boundaryGeometry = bemMesh.get(0).getEdgesGeometry();

    // ------------------------------------

    double[] dLoad1 = new double[] { 0.0, q };
    BemLoadings.applyConstantLoad(dLoad1, Geometry.getGeometryEdge("edgeDE", boundaryGeometry), model);

    // ------------------------------------

  }

  @Override
  public void setUpInternalControlNodesForTests(BemModel model) {

    ArrayList<GeometryEdge> internalNodesGeometricElements = new ArrayList<GeometryEdge>();

    double alpha = Math.PI / 4.0;
    IPoint3d r = new IPoint3d(radius * Math.cos(alpha), radius * Math.sin(alpha));
    IPoint3d s = new IPoint3d(2.5 * radius * Math.cos(alpha), 2.5 * radius * Math.sin(alpha));

    internalNodesGeometricElements.add(new GeometryLine("P", r, s));

    StrayNodes.meshGeometricElementsForInternalControlPoints(3, 10, model, internalNodesGeometricElements);

  }

  @Override
  public boolean setIterativeStrategyParameters(StaticEquilibriumPath solution) {

    if (Solver.getIterativeStrategy().equals(IterativeStrategySelector.DISPLACEMENT_CONTROL)) {
      IterativeStrategySelector.setUpDisplacementControlIterativeStrategy(solution, dispCtrlParameters);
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

  // ---------------------------------------------------------------------------------------------------------------
  // ---------------------------------------------------------------------------------------------------------------
  // ---------------------------------------------------------------------------------------------------------------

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
   * @param plength A double.
   * @param pheight A double.
   */
  public static void setModelDimensionsParameters(double phalfbase, double phalfheight, double pradius) {

    halfbase = phalfbase;
    halfheight = phalfheight;
    radius = pradius;

  }

  /**
   * @param pnunFactorlessElementsL A int.
   * @param pnunFactorlessElementsH A int.
   */
  public static void setModelDircretizationParameters(int pnumberElementsSemiCircle, int pnumberElementsBase,
      int pnumberElementsHalfHeightRight, int pnumberElementsHalfHeightLeft) {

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
   * @param pload A Load.
   * @param pq A double.
   */
  public static void setModelLoadParameters(double pq) {

    q = pq;

  }

}
