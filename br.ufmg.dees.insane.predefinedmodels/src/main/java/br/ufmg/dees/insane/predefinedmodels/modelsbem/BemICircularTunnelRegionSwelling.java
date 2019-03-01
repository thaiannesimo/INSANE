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
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryCircle;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryCorner;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryEdge;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometrySurface;
import br.ufmg.dees.insane.predefinedmodels.loadings.BemLoadings;
import br.ufmg.dees.insane.predefinedmodels.main.SolverPreDefinedModel;
import br.ufmg.dees.insane.predefinedmodels.meshing.AreaMeshingLayer;
import br.ufmg.dees.insane.predefinedmodels.meshing.Mesh;
import br.ufmg.dees.insane.predefinedmodels.meshing.Shapes;
import br.ufmg.dees.insane.predefinedmodels.meshingbem.BemMesh;
import br.ufmg.dees.insane.predefinedmodels.meshingbem.BemMesh2D;
import br.ufmg.dees.insane.predefinedmodels.selectors.MaterialSelector;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;

/**
 * BemICircularTunnelRegionSwelling class.
 **/
public class BemICircularTunnelRegionSwelling extends BemModelInstance {

  private static double dE = 1000.0;
  private static double dNu = 0.0;

  private static Double radiusI = 1.0;
  private static Double radiusII = 1.0;

  private static Double lql = 2.0 * radiusI;
  private static Double hql = 0.5 * radiusI;

  private static int numberElementsRadius = 1;

  @Override
  public void setModelIdentification(BemModel model) {

    model.setLabel(model.getLabel() + "_" + "r" + radiusI.intValue() + "r" + radiusII.intValue());

    setFactorLessCode("" + numberElementsRadius);

  }

  @Override
  public void setUpModelParameters(BemModel model) {

    BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
    pd.setFundamentalSolution(new Kelvin2DPlaneStrain());
    model.setGlobalAnalysisModel(new BemPlaneStrain());

    model.setInfiniteDomain(true);

    model.setLabel(this.getClass().getSimpleName());

  }

  @Override
  public boolean setUpMaterialParameters(BemModel model) {

    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_LINEAR_ELASTIC_ISOTROPIC)) {
      model.getMaterialsList().get(0).setMaterialValues(Material.ELASTICITY, dE);
      model.getMaterialsList().get(0).setMaterialValues(Material.POISSON, dNu);
      return true;
    }

    return false;

  }

  @Override
  public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh, Integer discretizationFactor) {

    // ------------------------------------

    ArrayList<GeometryCorner> cornersGeometry1 = new ArrayList<GeometryCorner>();

    double cIx = 0.0;
    double cIy = -0.5 * hql - 2.0 * radiusI;

    GeometryCorner cn1 = new GeometryCorner("cnI", Mesh.BPV_FF, new IPoint3d(cIx, cIy + radiusI));
    GeometryCorner ce1 = new GeometryCorner("ceI", Mesh.BPV_FF, new IPoint3d(cIx + radiusI, cIy));
    GeometryCorner cs1 = new GeometryCorner("csI", Mesh.BPV_FF, new IPoint3d(cIx, cIy - radiusI));
    GeometryCorner cw1 = new GeometryCorner("cwI", Mesh.BPV_FF, new IPoint3d(cIx - radiusI, cIy));

    cornersGeometry1.add(cn1);
    cornersGeometry1.add(ce1);
    cornersGeometry1.add(cs1);
    cornersGeometry1.add(cw1);

    ArrayList<GeometryEdge> edgesGeometry1 = new ArrayList<GeometryEdge>();

    IPoint3d center1 = new IPoint3d(cIx, cIy);
    edgesGeometry1.add(new GeometryCircle("NE", Mesh.BPV_FF, cn1, ce1, radiusI, center1, +Math.PI / 2.0, 0.0, numberElementsRadius, Shapes.QUADRATIC));
    edgesGeometry1.add(new GeometryCircle("SE", Mesh.BPV_FF, ce1, cs1, radiusI, center1, 0.0, -Math.PI / 2.0, numberElementsRadius, Shapes.QUADRATIC));
    edgesGeometry1.add(new GeometryCircle("SW", Mesh.BPV_FF, cs1, cw1, radiusI, center1, -Math.PI / 2.0, -Math.PI, numberElementsRadius, Shapes.QUADRATIC));
    edgesGeometry1.add(new GeometryCircle("NW", Mesh.BPV_FF, cw1, cn1, radiusI, center1, Math.PI, Math.PI / 2.0, numberElementsRadius, Shapes.QUADRATIC));

    // ------------------------------------

    ArrayList<GeometryCorner> cornersGeometry2 = new ArrayList<GeometryCorner>();

    double cIIx = 0.0;
    double cIIy = +0.5 * hql + 2.0 * radiusII;

    GeometryCorner cn2 = new GeometryCorner("cnII", Mesh.BPV_FF, new IPoint3d(cIIx, cIIy + radiusII));
    GeometryCorner ce2 = new GeometryCorner("ceII", Mesh.BPV_FF, new IPoint3d(cIIx + radiusII, cIIy));
    GeometryCorner cs2 = new GeometryCorner("csII", Mesh.BPV_FF, new IPoint3d(cIIx, cIIy - radiusII));
    GeometryCorner cw2 = new GeometryCorner("cwII", Mesh.BPV_FF, new IPoint3d(cIIx - radiusII, cIIy));

    cornersGeometry2.add(cn2);
    cornersGeometry2.add(ce2);
    cornersGeometry2.add(cs2);
    cornersGeometry2.add(cw2);

    ArrayList<GeometryEdge> edgesGeometry2 = new ArrayList<GeometryEdge>();

    IPoint3d center2 = new IPoint3d(cIIx, cIIy);
    edgesGeometry2.add(new GeometryCircle("NE", Mesh.BPV_FF, cn2, ce2, radiusII, center2, +Math.PI / 2.0, 0.0, numberElementsRadius, Shapes.QUADRATIC));
    edgesGeometry2.add(new GeometryCircle("SE", Mesh.BPV_FF, ce2, cs2, radiusII, center2, 0.0, -Math.PI / 2.0, numberElementsRadius, Shapes.QUADRATIC));
    edgesGeometry2.add(new GeometryCircle("SW", Mesh.BPV_FF, cs2, cw2, radiusII, center2, -Math.PI / 2.0, -Math.PI, numberElementsRadius, Shapes.QUADRATIC));
    edgesGeometry2.add(new GeometryCircle("NW", Mesh.BPV_FF, cw2, cn2, radiusII, center2, Math.PI, Math.PI / 2.0, numberElementsRadius, Shapes.QUADRATIC));

    BemMesh boundary2 = new BemMesh2D(model, discretizationFactor, cornersGeometry2, edgesGeometry2);

    // ------------------------------------

    BemMesh boundary1 = new BemMesh2D(model, discretizationFactor, cornersGeometry1, edgesGeometry1);
    bemMesh.add(boundary1);
    bemMesh.add(boundary2);

  }

  @Override
  public void setUpLoadings(ArrayList<BemMesh> bemMesh) {

    BemModel model = bemMesh.get(0).getModel();

    // ------------------------------------

    double xCenterCoord = 0.0;
    double yCenterCoord = 0.0;

    double[] qlLoad = new double[] { 0.0, 0.1, 0.0 };
    double[][] qlLoads = new double[][] { qlLoad, qlLoad, qlLoad, qlLoad };

    IPoint3d qlp1 = new IPoint3d(xCenterCoord - lql / 2.0, yCenterCoord - hql / 2.0);
    IPoint3d qlp2 = new IPoint3d(xCenterCoord + lql / 2.0, yCenterCoord - hql / 2.0);
    IPoint3d qlp3 = new IPoint3d(xCenterCoord + lql / 2.0, yCenterCoord + hql / 2.0);
    IPoint3d qlp4 = new IPoint3d(xCenterCoord - lql / 2.0, yCenterCoord + hql / 2.0);
    IPoint3d[] qlCoords = new IPoint3d[] { qlp1, qlp2, qlp3, qlp4 };

    BemLoadings.intLoad(qlLoads, qlCoords, model, BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD, true);

    // ------------------------------------

  }

  @Override
  public void setUpDomainGeometryAndDiscretizationParameters(ArrayList<BemMesh> bemMesh) {

    ArrayList<GeometryEdge> edgesGeometry1 = bemMesh.get(0).getEdgesGeometry();
    ArrayList<GeometrySurface> surfacesGeometry1 = bemMesh.get(0).getSurfaceGeometry();

    // ------------------------------------

    double domainDiscretizationLength1 = 0.5 * radiusI;
    double lambdaFactorI = 0.9;

    AreaMeshingLayer initialLayer1 = new AreaMeshingLayer();
    initialLayer1.addNodesFromElements(edgesGeometry1);
    initialLayer1.setOpenSides(false);

    GeometrySurface face1A = new GeometrySurface("sI", initialLayer1, domainDiscretizationLength1, lambdaFactorI, edgesGeometry1.get(0).getElementType());

    surfacesGeometry1.add(face1A);

    // ------------------------------------

    double domainDiscretizationLength2 = 0.5 * radiusII;
    double lambdaFactor2 = 0.9;

    AreaMeshingLayer initialLayer2 = new AreaMeshingLayer();
    ArrayList<GeometryEdge> edgesGeometry2 = bemMesh.get(1).getEdgesGeometry();
    initialLayer2.addNodesFromElements(edgesGeometry2);
    initialLayer2.setOpenSides(false);

    GeometrySurface face2A = new GeometrySurface("sII", initialLayer2, domainDiscretizationLength2, lambdaFactor2, edgesGeometry2.get(0).getElementType());

    surfacesGeometry1.add(face2A);

    // ------------------------------------

  }

}