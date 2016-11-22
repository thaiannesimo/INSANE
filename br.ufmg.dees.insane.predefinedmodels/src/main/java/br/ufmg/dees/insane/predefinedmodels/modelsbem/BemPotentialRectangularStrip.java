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

import br.ufmg.dees.insane.analysismodel.BemPlanePotential;
import br.ufmg.dees.insane.fundamentalsolution.Potential2D;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
import br.ufmg.dees.insane.predefinedmodels.geometry.Geometry;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryCorner;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryEdge;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryLine;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometrySurface;
import br.ufmg.dees.insane.predefinedmodels.loadings.BemLoadings;
import br.ufmg.dees.insane.predefinedmodels.main.Solver;
import br.ufmg.dees.insane.predefinedmodels.meshing.AreaMeshingLayer;
import br.ufmg.dees.insane.predefinedmodels.meshing.LineMeshing;
import br.ufmg.dees.insane.predefinedmodels.meshing.Mesh;
import br.ufmg.dees.insane.predefinedmodels.meshing.Shapes;
import br.ufmg.dees.insane.predefinedmodels.meshing.StrayNodes;
import br.ufmg.dees.insane.predefinedmodels.meshingbem.BemMesh;
import br.ufmg.dees.insane.predefinedmodels.meshingbem.BemMesh2D;
import br.ufmg.dees.insane.predefinedmodels.selectors.MaterialSelector;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;

/** A class represent a rectangular domain for potential problem. */
public class BemPotentialRectangularStrip extends BemModelInstance {

  private static Double length = 6.0;
  private static Double height = 6.0;

  // ----------------------------------------------

  private static int nunFactorlessElementsLength = 1;
  private static int nunFactorlessElementsHeight = 1;

  // ----------------------------------------------

  @Override
  public void setModelIdentification(BemModel model) {

    model.setLabel(model.getLabel() + "_" + "b" + length.intValue() + "h" + height.intValue());

    setFactorLessCode("" + nunFactorlessElementsLength + nunFactorlessElementsHeight);

  }

  @Override
  public void setUpModelParameters(BemModel model) {

    BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
    pd.setFundamentalSolution(new Potential2D());
    model.setGlobalAnalysisModel(new BemPlanePotential());

    model.setLabel(this.getClass().getSimpleName());

  }

  @Override
  public boolean setUpMaterialParameters(BemModel model) {

    if (Solver.getMaterial().equals(MaterialSelector.M_LINEAR_ELASTIC_ISOTROPIC)) {
      return true;
    }

    return false;

  }

  @Override
  public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh,
      Integer discretizationFactor) {

    // ------------------------------------

    ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();

    GeometryCorner ca = new GeometryCorner("a", Mesh.BPV_T, new IPoint3d(0.0, 0.0));
    GeometryCorner cb = new GeometryCorner("b", Mesh.BPV_T, new IPoint3d(length, 0.0));
    GeometryCorner cc = new GeometryCorner("c", Mesh.BPV_T, new IPoint3d(length, height));
    GeometryCorner cd = new GeometryCorner("d", Mesh.BPV_T, new IPoint3d(0.0, height));

    cornersGeometryI.add(ca);
    cornersGeometryI.add(cb);
    cornersGeometryI.add(cc);
    cornersGeometryI.add(cd);

    ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();

    edgesGeometryI.add(new GeometryLine("A", Mesh.BPV_F, ca, cb, 
        nunFactorlessElementsHeight, Shapes.LINEAR));
    
    edgesGeometryI.add(new GeometryLine("B", Mesh.BPV_T, cb, cc, 
        nunFactorlessElementsLength, Shapes.LINEAR));
    
    edgesGeometryI.add(new GeometryLine("C", Mesh.BPV_F, cc, cd, 
        nunFactorlessElementsHeight, Shapes.LINEAR));
    
    edgesGeometryI.add(new GeometryLine("D", Mesh.BPV_T, cd, ca, 
        nunFactorlessElementsLength, Shapes.LINEAR));

    BemMesh boundaryI = new BemMesh2D(model, discretizationFactor, 
        cornersGeometryI, edgesGeometryI);

    // ------------------------------------

    bemMesh.add(boundaryI);

  }

  @Override
  public void setModelParticularBoundaryDiscontinuity(ArrayList<BemMesh> boundaryMesh) {

    ArrayList<GeometryEdge> edgesGeometryI = boundaryMesh.get(0).getEdgesGeometry();

    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("B", edgesGeometryI), 1.0, 
        Solver.getBoundaryLambda(), 1.0);
    LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("D", edgesGeometryI), 1.0, 
        Solver.getBoundaryLambda(), 1.0);

  }

  @Override
  public void setUpLoadings(ArrayList<BemMesh> bemMesh) {

    BemModel model = bemMesh.get(0).getModel();
    ArrayList<GeometryEdge> edgesGeometryI = bemMesh.get(0).getEdgesGeometry();

    // ------------------------------------

    double[] dq = new double[] { 0.0 };
    double[] du = new double[] { 300.0 };
    BemLoadings.applyConstantLoad(dq, Geometry.getGeometryEdge("A", edgesGeometryI), model);
    BemLoadings.applyConstantDisp(dq, Geometry.getGeometryEdge("B", edgesGeometryI), model);
    BemLoadings.applyConstantLoad(dq, Geometry.getGeometryEdge("C", edgesGeometryI), model);
    BemLoadings.applyConstantDisp(du, Geometry.getGeometryEdge("D", edgesGeometryI), model);

    // ------------------------------------

  }

  @Override
  public void setUpDomainGeometryAndDiscretizationParameters(ArrayList<BemMesh> bemMesh) {

    ArrayList<GeometryEdge> edgesGeometryI = bemMesh.get(0).getEdgesGeometry();
    ArrayList<GeometrySurface> surfacesGeometryI = bemMesh.get(0).getSurfaceGeometry();

    // ------------------------------------

    GeometryEdge ra = Geometry.getGeometryEdge("A", edgesGeometryI);
    GeometryEdge rb = Geometry.getGeometryEdge("B", edgesGeometryI);
    GeometryEdge rc = Geometry.getGeometryEdge("C", edgesGeometryI);
    GeometryEdge rd = Geometry.getGeometryEdge("D", edgesGeometryI);

    AreaMeshingLayer initialLayer = new AreaMeshingLayer(ra.getElementsList());
    AreaMeshingLayer rightLayer = new AreaMeshingLayer(rb.getElementsList());
    AreaMeshingLayer finalLayer = new AreaMeshingLayer(rc.getElementsList());
    AreaMeshingLayer leftLayer = new AreaMeshingLayer(rd.getElementsList());

    GeometrySurface faceA = new GeometrySurface("sA", 
        initialLayer, rightLayer, finalLayer, leftLayer, ra.getElementType());

    surfacesGeometryI.add(faceA);

    // ------------------------------------

  }

  @Override
  public void setUpInternalControlNodesForTests(BemModel model) {

    ArrayList<GeometryEdge> internalNodesGeometricElements = new ArrayList<GeometryEdge>();

    IPoint3d al = new IPoint3d(0.0, height / 2.0);
    IPoint3d bm = new IPoint3d(length / 2.0, height / 2.0);
    IPoint3d ar = new IPoint3d(length, height / 2.0);

    IPoint3d rd = new IPoint3d(length / 2.0, 0.0);
    IPoint3d sm = new IPoint3d(length / 2.0, height / 2.0);
    IPoint3d ru = new IPoint3d(length / 2.0, height);

    internalNodesGeometricElements.add(new GeometryLine("HL", al, bm));
    internalNodesGeometricElements.add(new GeometryLine("HR", ar, bm));
    internalNodesGeometricElements.add(new GeometryLine("VD", rd, sm));
    internalNodesGeometricElements.add(new GeometryLine("VU", ru, sm));

    StrayNodes.meshGeometricElementsForInternalControlPoints(3, 10, 
        model, internalNodesGeometricElements);

  }

}
