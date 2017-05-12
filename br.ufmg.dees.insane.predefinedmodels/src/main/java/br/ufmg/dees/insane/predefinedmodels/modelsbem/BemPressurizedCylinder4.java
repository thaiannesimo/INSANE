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

import br.ufmg.dees.insane.analysismodel.BemPlaneStrain;
import br.ufmg.dees.insane.fundamentalsolution.Kelvin2DPlaneStrain;
import br.ufmg.dees.insane.materialmedia.material.ElastoPlasticMaterial;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.HardeningLawLinear;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.element.CellActivatorCriteria;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
import br.ufmg.dees.insane.predefinedmodels.geometry.Geometry;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryCircle;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryCorner;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryEdge;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryLine;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometrySurface;
import br.ufmg.dees.insane.predefinedmodels.loadings.BemLoadings;
import br.ufmg.dees.insane.predefinedmodels.main.Solver;
import br.ufmg.dees.insane.predefinedmodels.meshing.AreaMeshingLayer;
import br.ufmg.dees.insane.predefinedmodels.meshing.Mesh;
import br.ufmg.dees.insane.predefinedmodels.meshing.Shapes;
import br.ufmg.dees.insane.predefinedmodels.meshingbem.BemMesh;
import br.ufmg.dees.insane.predefinedmodels.meshingbem.BemMesh2D;
import br.ufmg.dees.insane.predefinedmodels.selectors.MaterialSelector;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;

/** A class representing a thick cylinder, modeled as plane strain, for BEM analysis. */
public class BemPressurizedCylinder4 extends BemModelInstance {

  private static double dE = 210000.0;
  private static double dNu = 0.3;

  // ----------------------------------------------

  private static Double innerRadius = 100.0;
  private static Double outerRadius = 200.0;

  // ----------------------------------------------

  private static int nunFactorlessElementsR = 1;
  private static int nunFactorlessElementsT = 2;

  // ----------------------------------------------

  @Override
  public void setModelIdentification(BemModel model) {

    model.setLabel(model.getLabel() + "_" + "r" + innerRadius.intValue() 
        + "r" + outerRadius.intValue());

    setFactorLessCode("" + nunFactorlessElementsR + nunFactorlessElementsT);

  }

  @Override
  public void setUpModelParameters(BemModel model) {

    BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
    pd.setFundamentalSolution(new Kelvin2DPlaneStrain());
    model.setGlobalAnalysisModel(new BemPlaneStrain());
    model.setCellGenCrit(new CellActivatorCriteria());

    model.setLabel(this.getClass().getSimpleName());

  }

  @Override
  public boolean setUpMaterialParameters(BemModel model) {

    if (Solver.getMaterial().equals(MaterialSelector.M_LINEAR_ELASTIC_ISOTROPIC)) {
      model.getMaterialsList().get(0).setMaterialValues(Material.ELASTICITY, dE);
      model.getMaterialsList().get(0).setMaterialValues(Material.POISSON, dNu);
      return true;
    }

    if (Solver.getMaterial().equals(MaterialSelector.M_ELASTOPLASTIC_VON_MISES)) {
      model.getMaterialsList().get(0).setMaterialValues(ElastoPlasticMaterial.ELASTICITY, dE);
      model.getMaterialsList().get(0).setMaterialValues(ElastoPlasticMaterial.POISSON, dNu);
      model.getMaterialsList().get(0).setMaterialValues(ElastoPlasticMaterial.YIELDING, 240);

      HardeningLawLinear vlinear = new HardeningLawLinear();
      vlinear.setInelaticModulus(1E-8 * dE);
      ((ElastoPlasticMaterial) model.getMaterialsList().get(0)).setInelasticLaw(vlinear);

      return true;
    }

    return false;

  }

  @Override
  public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh,
      Integer discretizationFactor) {

    // ------------------------------------

    ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();
 
    GeometryCorner ca = new GeometryCorner("a", Mesh.BPV_FT, new IPoint3d(innerRadius, 0.0));
    GeometryCorner cb = new GeometryCorner("b", Mesh.BPV_FT, new IPoint3d(outerRadius, 0.0));
    GeometryCorner cc = new GeometryCorner("c", Mesh.BPV_TF, new IPoint3d(0.0, outerRadius));
    GeometryCorner cd = new GeometryCorner("d", Mesh.BPV_TF, new IPoint3d(0.0, innerRadius));

    cornersGeometryI.add(ca);
    cornersGeometryI.add(cb);
    cornersGeometryI.add(cc);
    cornersGeometryI.add(cd);

    ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();
    
    IPoint3d center = new IPoint3d(0.0, 0.0);

    edgesGeometryI.add(new GeometryLine("A", Mesh.BPV_FT, ca, cb, 
        nunFactorlessElementsR, Shapes.LINEAR));
    edgesGeometryI.add(new GeometryCircle("B", Mesh.BPV_FF, cb, cc, 
        outerRadius, center, 0.0, Math.PI / 2.0, nunFactorlessElementsT, Shapes.QUADRATIC));
    edgesGeometryI.add(new GeometryLine("C", Mesh.BPV_TF, cc, cd, 
        nunFactorlessElementsR, Shapes.LINEAR));
    edgesGeometryI.add(new GeometryCircle("D", Mesh.BPV_FF, cd, ca, 
        innerRadius, center, Math.PI / 2.0, 0.0, nunFactorlessElementsT, Shapes.QUADRATIC));

    BemMesh boundaryI = new BemMesh2D(model, discretizationFactor, 
        cornersGeometryI, edgesGeometryI);

    // ------------------------------------

    bemMesh.add(boundaryI);

  }

  @Override
  public void setUpLoadings(ArrayList<BemMesh> bemMesh) {

    BemModel model = bemMesh.get(0).getModel();

    // ------------------------------------

    double[] load = new double[] { 0.0, -180.0 };
    BemLoadings.applyConstantLoadOnEdgeLocalSystem(load,
        GeometryEdge.getGeometryEdge("D", bemMesh.get(0).getEdgesGeometry()), model);

    // ------------------------------------

    // double [] qLoad = new double[] { 1000.0, 1000.0, 0.0};
    // Loadings.intConstLoad(qLoad, model,
    // BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD);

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

    AreaMeshingLayer initialLayer = new AreaMeshingLayer(rd.getElementsList());
    AreaMeshingLayer rightLayer = new AreaMeshingLayer(ra.getElementsList());
    AreaMeshingLayer finalLayer = new AreaMeshingLayer(rb.getElementsList());
    AreaMeshingLayer leftLayer = new AreaMeshingLayer(rc.getElementsList());

    GeometrySurface faceA = new GeometrySurface("sA", 
        initialLayer, rightLayer, finalLayer, leftLayer, ra.getElementType());

    surfacesGeometryI.add(faceA);

    // ------------------------------------

  }

//  @Override
//  public void setUpInternalControlNodesForTests(BemModel model) {
//
//    ArrayList<GeometryEdge> internalNodesGeometricElements = new ArrayList<GeometryEdge>();
//
//    double alpha = Math.PI / 8.0;
//    IPoint3d ri = new IPoint3d(innerRadius * Math.cos(alpha), innerRadius * Math.sin(alpha));
//    IPoint3d rm = new IPoint3d(0.5 * (innerRadius + outerRadius) * Math.cos(alpha),
//        0.5 * (innerRadius + outerRadius) * Math.sin(alpha));
//    IPoint3d ro = new IPoint3d(outerRadius * Math.cos(alpha), outerRadius * Math.sin(alpha));
//
//    internalNodesGeometricElements.add(new GeometryLine("iI", ri, rm));
//    internalNodesGeometricElements.add(new GeometryLine("iO", ro, rm));
//
//    StrayNodes.meshGeometricElementsForInternalControlPointsEvenly(10, 
//        model, internalNodesGeometricElements);
//
//  }

}
