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
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryCorner;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryEdge;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryLine;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometrySurface;
import br.ufmg.dees.insane.predefinedmodels.loadings.BemLoadings;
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
 * A problem based on Winkler et al., 2004: Application of a constitutive model for concrete to the analysis
 * of a precast segmental tunnel lining - Int J for Num and Analytical Methods in Geomechanics, 28, pp. 797-819. 
 */
public class BemLPanel extends BemModelInstance {

  // ----------------------------------------------
  // Material properties:

  private static double dE = 25850.;
  private static double dNu = 0.18;
  private static double ft = 2.7;
  private static double gf = 0.065;
  private static double chLength = 16.;

  // ----------------------------------------------
  // Geometric parameters:

  private static double l = 250.;
  private static double w = 100.;
  
  //----------------------------------------------
  // Load parameter:

  private static double q = 1000.;

  //----------------------------------------------
  // Control methods parameters for non-linear analysis:

  private static Double[] dispCtrlParameters = new Double[] { 4., 2., 1. };

  // ----------------------------------------------
  // Discretization parameters:

  private static int numElemL = 1;

  // ----------------------------------------------

  @Override
  public void setModelIdentification(BemModel model) {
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

    ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();

    GeometryCorner a = new GeometryCorner("a", Mesh.BPV_TT, new IPoint3d(0.0, 0.0));
    GeometryCorner b = new GeometryCorner("b", Mesh.BPV_TT, new IPoint3d(l, 0.0));
    GeometryCorner c = new GeometryCorner("c", Mesh.BPV_FF, new IPoint3d(l, l));
    GeometryCorner d = new GeometryCorner("d", Mesh.BPV_FF, new IPoint3d(2. * l, l));
    GeometryCorner e = new GeometryCorner("e", Mesh.BPV_FF, new IPoint3d(2. * l, 2. * l));
    GeometryCorner f = new GeometryCorner("f", Mesh.BPV_FF, new IPoint3d(l, 2. * l));
    GeometryCorner g = new GeometryCorner("g", Mesh.BPV_FF, new IPoint3d(0.0, 2. * l));
    GeometryCorner h = new GeometryCorner("h", Mesh.BPV_FF, new IPoint3d(0.0, l));

    cornersGeometryI.add(a);
    cornersGeometryI.add(b);
    cornersGeometryI.add(c);
    cornersGeometryI.add(d);
    cornersGeometryI.add(e);
    cornersGeometryI.add(f);
    cornersGeometryI.add(g);
    cornersGeometryI.add(h);

    ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();

    GeometryEdge edgeAB = new GeometryLine("edgeAB", Mesh.BPV_TT, a, b, numElemL, Shapes.LINEAR);
    GeometryEdge edgeBC = new GeometryLine("edgeBC", Mesh.BPV_FF, b, c, numElemL, Shapes.LINEAR);
    GeometryEdge edgeCD = new GeometryLine("edgeCD", Mesh.BPV_FF, c, d, numElemL, Shapes.LINEAR);
    GeometryEdge edgeDE = new GeometryLine("edgeDE", Mesh.BPV_FF, d, e, numElemL, Shapes.LINEAR);
    GeometryEdge edgeEF = new GeometryLine("edgeEF", Mesh.BPV_FF, e, f, numElemL, Shapes.LINEAR);
    GeometryEdge edgeFG = new GeometryLine("edgeFG", Mesh.BPV_FF, f, g, numElemL, Shapes.LINEAR);
    GeometryEdge edgeGH = new GeometryLine("edgeGH", Mesh.BPV_FF, g, h, numElemL, Shapes.LINEAR);
    GeometryEdge edgeHA = new GeometryLine("edgeHA", Mesh.BPV_FF, h, a, numElemL, Shapes.LINEAR);

    GeometryEdge internalEdgeCH = new GeometryLine("edgeCH", c, h, numElemL, Shapes.LINEAR);
    GeometryEdge internalEdgeFC = new GeometryLine("edgeFC", f, c, numElemL, Shapes.LINEAR);

    edgesGeometryI.add(edgeAB);
    edgesGeometryI.add(edgeBC);
    edgesGeometryI.add(edgeCD);
    edgesGeometryI.add(edgeDE);
    edgesGeometryI.add(edgeEF);
    edgesGeometryI.add(edgeFG);
    edgesGeometryI.add(edgeGH);
    edgesGeometryI.add(edgeHA);

    edgesGeometryI.add(internalEdgeCH);
    edgesGeometryI.add(internalEdgeFC);

    ArrayList<GeometrySurface> surfacesGeometryI = new ArrayList<GeometrySurface>();

    GeometrySurface internalFaceABCH = new GeometrySurface("faceHABC", edgeAB, edgeBC, internalEdgeCH, edgeHA, +1, +1, +1, +1);
    GeometrySurface internalFaceCDEF = new GeometrySurface("faceCDEF", edgeCD, edgeDE, edgeEF, internalEdgeFC, +1, +1, +1, +1);
    GeometrySurface internalFaceHCFG = new GeometrySurface("faceHCFG", internalEdgeCH, internalEdgeFC, edgeFG, edgeGH, -1, -1, +1, +1);

      surfacesGeometryI.add(internalFaceABCH);
      surfacesGeometryI.add(internalFaceCDEF);
      surfacesGeometryI.add(internalFaceHCFG);

      BemMesh boundaryI = new BemMesh2D(model, discretizationFactor, cornersGeometryI, edgesGeometryI, surfacesGeometryI);

      // ------------------------------------

      bemMesh.add(boundaryI);

  }

  @Override
  public void setUpLoadings(ArrayList<BemMesh> bemMesh) {

    BemModel model = bemMesh.get(0).getModel();
    ArrayList<GeometryEdge> boundaryGeometry = bemMesh.get(0).getEdgesGeometry();

    // ------------------------------------

    double[] dLoad1 = new double[] { 0.0, q / (l * w) };
    BemLoadings.applyConstantLoad(dLoad1, Geometry.getGeometryEdge("edgeDE", boundaryGeometry), model);

    // ------------------------------------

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
