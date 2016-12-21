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
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
import br.ufmg.dees.insane.predefinedmodels.geometry.Geometry;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryCircle;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryCorner;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryEdge;
import br.ufmg.dees.insane.predefinedmodels.loadings.BemLoadings;
import br.ufmg.dees.insane.predefinedmodels.main.Solver;
import br.ufmg.dees.insane.predefinedmodels.meshing.Mesh;
import br.ufmg.dees.insane.predefinedmodels.meshing.Shapes;
import br.ufmg.dees.insane.predefinedmodels.meshingbem.BemMesh;
import br.ufmg.dees.insane.predefinedmodels.meshingbem.BemMesh2D;
import br.ufmg.dees.insane.predefinedmodels.selectors.MaterialSelector;
import br.ufmg.dees.insane.util.geometry.IPoint3d;


import java.util.ArrayList;

/** A class to represent an infinitely long circular cylinder for potential problems.
 *  Reference: C.A.Brebbia, J.C.F.Telles, L.C.Wrobel - 
 *  Boundary Element Techniques: Theory and Applications in Engineering (page 72) */

public class BemPotentialCylinder extends BemModelInstance {

  private static Double radius = 1.0;

  // ----------------------------------------------

  private static int nunFactorlessElementsR = 4;

  // ----------------------------------------------

  @Override
  public void setModelIdentification(BemModel model) {

    model.setLabel(
        model.getLabel() + "_" + "r" + radius.intValue());

    setFactorLessCode("" + nunFactorlessElementsR);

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

    IPoint3d center = new IPoint3d(0.0, 0.0);

    GeometryCorner ca = new GeometryCorner("a", Mesh.BPV_T, new IPoint3d(radius, 0.0));
    GeometryCorner cb = new GeometryCorner("b", Mesh.BPV_T, new IPoint3d(-1.0 * radius, 0.0));

    cornersGeometryI.add(ca);
    cornersGeometryI.add(cb);


    ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();

    edgesGeometryI.add(new GeometryCircle("A", Mesh.BPV_T, ca, cb, 
        radius, center, 0.0 , Math.PI, nunFactorlessElementsR, Shapes.LINEAR));
    edgesGeometryI.add(new GeometryCircle("B", Mesh.BPV_T, cb, ca, 
        radius, center, -1.0 * Math.PI, 0.0,
        nunFactorlessElementsR, Shapes.LINEAR));

    BemMesh boundaryI = new BemMesh2D(model, discretizationFactor, 
        cornersGeometryI, edgesGeometryI);

    // ------------------------------------

    bemMesh.add(boundaryI);

  }

  @Override
  public void setUpLoadings(ArrayList<BemMesh> bemMesh) {

    BemModel model = bemMesh.get(0).getModel();
    ArrayList<GeometryEdge> edgesGeometryI = bemMesh.get(0).getEdgesGeometry();

    // ------------------------------------

    double[] du1 = new double[] { 0.0 };
    double[] du2 = new double[] { 1.0 };
    BemLoadings.applyConstantDisp(du2, Geometry.getGeometryEdge("A", edgesGeometryI), model);
    BemLoadings.applyConstantDisp(du1, Geometry.getGeometryEdge("B", edgesGeometryI), model);
  }

  @Override
  public void setUpInternalPoints(BemModel model) {
    
    int nodesCount = 1;
    
    ArrayList<IPoint3d> internalPoints = new ArrayList<IPoint3d>();
    
    internalPoints.add(new IPoint3d(radius / 2.0, 0.0));


    for (IPoint3d p : internalPoints) {
      
      BemNode ip = new BemNode(p);
      ip.setLabel("IP" + nodesCount);
      ip.setInternal(true);
      ip.setDetached(true);
      model.add(ip);
      nodesCount++;
      
    }
    
  }

}
